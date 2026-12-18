package io.github.randommemestacks.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CoreEngineTest {

    @Test
    void defaultPoolContainsRequiredMemeNumbers() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.sanitize();
        assertNotNull(cfg.findEntryByValue(114514), "Must include 114514");
        assertNotNull(cfg.findEntryByValue(67), "Must include 67");
        assertNotNull(cfg.findEntryByValue(325), "Must include 325");
        assertNotNull(cfg.findEntryByValue(1919810), "Must include 1919810");
        assertNotNull(cfg.findEntryByValue(404), "Must include 404");
        assertNotNull(cfg.findEntryByValue(996), "Must include 996");
        assertTrue(cfg.memeNumbers.size() >= 30, "Should include a rich curated meme pool");
    }

    @Test
    void weightedDistributionMatchesConfiguredProbabilities() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.probabilities.enableWildRandom = false;
        cfg.probabilities.pityRollsForRare = 0;
        cfg.memeNumbers = List.of(
                new MemeNumberEntry(114514, 10.0, "恶臭", "114514", "", "", "SSR", "#FFD700", "stink"),
                new MemeNumberEntry(67, 60.0, "67", "67", "", "", "SR", "#55FFFF", "sixseven"),
                new MemeNumberEntry(325, 30.0, "325", "325", "", "", "SR", "#55FF55", "325")
        );
        cfg.sanitize();

        Random rng = new Random(114514L);
        Map<Integer, Integer> counts = new HashMap<>();
        int total = 50_000;
        for (int i = 0; i < total; i++) {
            StackCapRoller.RollResult r = StackCapRoller.roll(cfg, "minecraft:cobblestone", 64, 0.0, null, rng);
            counts.merge(r.maxStack, 1, Integer::sum);
        }

        double p114514 = counts.getOrDefault(114514, 0) / (double) total;
        double p67 = counts.getOrDefault(67, 0) / (double) total;
        double p325 = counts.getOrDefault(325, 0) / (double) total;

        assertEquals(0.10, p114514, 0.015, "114514 should roll ~10%");
        assertEquals(0.60, p67, 0.015, "67 should roll ~60%");
        assertEquals(0.30, p325, 0.015, "325 should roll ~30%");
    }

    @Test
    void tierMultipliersAndLuckBoostRareRates() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.probabilities.enableWildRandom = false;
        cfg.probabilities.pityRollsForRare = 0;
        cfg.probabilities.tierWeightMultipliers.put("SSR", 5.0);
        cfg.sanitize();

        List<StackCapRoller.ProbabilityRow> base = StackCapRoller.computeProbabilityTable(cfg, 0.0);
        List<StackCapRoller.ProbabilityRow> lucky = StackCapRoller.computeProbabilityTable(cfg, 5.0);

        double baseSsr = base.stream().filter(r -> r.entry.value == 114514).findFirst().orElseThrow().probabilityPercent;
        double luckySsr = lucky.stream().filter(r -> r.entry.value == 114514).findFirst().orElseThrow().probabilityPercent;
        assertTrue(luckySsr > baseSsr, "Higher player luck should boost SSR probability");
    }

    @Test
    void wildRandomProducesDiverseNumbersAcrossRange() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.probabilities.enableWildRandom = true;
        cfg.probabilities.wildRandomChance = 1.0;
        cfg.probabilities.wildRandomMin = 2;
        cfg.probabilities.wildRandomMax = 114514;
        cfg.probabilities.pityRollsForRare = 0;
        cfg.sanitize();

        Random rng = new Random(325L);
        Set<Integer> distinct = new HashSet<>();
        boolean sawSmall = false;
        boolean sawMedium = false;
        boolean sawLarge = false;
        for (int i = 0; i < 2000; i++) {
            int val = StackCapRoller.roll(cfg, "minecraft:dirt", 64, 0.0, null, rng).maxStack;
            assertTrue(val >= 2 && val <= 114514);
            distinct.add(val);
            if (val < 100) sawSmall = true;
            if (val >= 100 && val < 10000) sawMedium = true;
            if (val >= 10000) sawLarge = true;
        }
        assertTrue(distinct.size() > 500, "Wild random should generate many distinct caps");
        assertTrue(sawSmall && sawMedium && sawLarge, "LOG_UNIFORM should span small, medium, and giant numbers");
    }

    @Test
    void pityGuaranteesRareRoll() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.probabilities.enableWildRandom = false;
        cfg.probabilities.pityRollsForRare = 3;
        cfg.memeNumbers = List.of(
                new MemeNumberEntry(64, 999999.0, "N", "N", "", "", "N", "#FFFFFF", "none"),
                new MemeNumberEntry(114514, 0.0001, "SSR", "SSR", "", "", "SSR", "#FFD700", "stink")
        );
        cfg.sanitize();

        UUID player = UUID.randomUUID();
        StackCapRoller.clearPity(player);
        Random rng = new Random(67L);
        boolean hitRareWithin3 = false;
        for (int i = 0; i < 3; i++) {
            StackCapRoller.RollResult r = StackCapRoller.roll(cfg, "minecraft:stone", 64, 0.0, player, rng);
            if (r.maxStack == 114514) {
                hitRareWithin3 = true;
            }
        }
        assertTrue(hitRareWithin3, "Pity counter must guarantee SR/SSR/UR on the 3rd roll");
    }

    @Test
    void itemFilteringWildcardsAndOverridesWork() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.sanitize();

        assertTrue(StackCapRoller.isItemEligible(cfg, "minecraft:cobblestone", 64));
        assertTrue(StackCapRoller.isItemEligible(cfg, "minecraft:ender_pearl", 16));
        assertFalse(StackCapRoller.isItemEligible(cfg, "minecraft:diamond_sword", 1));
        assertFalse(StackCapRoller.isItemEligible(cfg, "minecraft:red_shulker_box", 64));

        cfg.itemFilter.affectUnstackable = true;
        assertTrue(StackCapRoller.isItemEligible(cfg, "minecraft:diamond_sword", 1));

        RandomStackConfig.ItemOverride ov = new RandomStackConfig.ItemOverride();
        ov.fixedCap = 114514;
        cfg.itemFilter.perItemOverrides.put("minecraft:sponge", ov);
        StackCapRoller.RollResult res = StackCapRoller.roll(cfg, "minecraft:sponge", 64, 0.0, null, new Random(1L));
        assertEquals(114514, res.maxStack);
    }

    @Test
    void configPersistenceAndCommandMutationsRoundTrip(@TempDir Path tempDir) throws Exception {
        ConfigManager.init(tempDir);
        Path jsonFile = tempDir.resolve(ConfigManager.CONFIG_FILE_NAME);
        assertTrue(Files.exists(jsonFile), "Config JSON should be auto-created");

        String msg = ConfigCommandLogic.addOrUpdateMemeNumber(514114, 12.5, "反转恶臭", "SSR");
        assertTrue(msg.contains("514114"));
        ConfigCommandLogic.setRollChance(0.75);
        ConfigCommandLogic.toggleFeature("unstackables");

        ConfigManager.reload();
        RandomStackConfig reloaded = ConfigManager.get();
        assertNotNull(reloaded.findEntryByValue(514114));
        assertEquals(0.75, reloaded.probabilities.rollChance, 1e-6);
        assertTrue(reloaded.itemFilter.affectUnstackable);

        ConfigCommandLogic.removeMemeNumber(514114);
        ConfigManager.reload();
        assertNull(ConfigManager.get().findEntryByValue(514114));
    }

    @Test
    void countFormatterHandlesSmallAndGiantCountsCleanly() {
        RandomStackConfig.DisplaySettings display = new RandomStackConfig.DisplaySettings();
        StackCountFormatter.FormattedCount c67 = StackCountFormatter.formatForSlot(67, display);
        assertEquals("67", c67.text);
        assertEquals(1.0f, c67.scale, 1e-5f);

        StackCountFormatter.FormattedCount c325 = StackCountFormatter.formatForSlot(325, display);
        assertEquals("325", c325.text);
        assertTrue(c325.scale < 1.0f);

        StackCountFormatter.FormattedCount c114514 = StackCountFormatter.formatForSlot(114514, display);
        assertEquals("114514", c114514.text);
        assertTrue(c114514.scale <= 0.50f);

        StackCountFormatter.FormattedCount c1919810 = StackCountFormatter.formatForSlot(1919810, display);
        assertEquals("1.9M", c1919810.text);

        display.countDisplayMode = "ABBREVIATE";
        assertEquals("114.5k", StackCountFormatter.formatForSlot(114514, display).text);
    }

    @Test
    void absurdEventEngineTriggersMilestonesCritsAndDropsSafely() {
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.sanitize();

        assertNotNull(AbsurdEventEngine.checkStackCountMilestone(cfg, 67));
        assertNotNull(AbsurdEventEngine.checkStackCountMilestone(cfg, 325));
        assertNotNull(AbsurdEventEngine.checkStackCountMilestone(cfg, 114514));
        assertNull(AbsurdEventEngine.checkStackCountMilestone(cfg, 64));

        cfg.absurdFeatures.memeCritChance = 1.0;
        cfg.absurdFeatures.memeOneShotCritChance = 0.0;
        assertNull(AbsurdEventEngine.rollMemeCrit(cfg, true, new Random(1L)), "Boss protection should block meme crits by default");
        AbsurdEventEngine.MemeCritRoll crit = AbsurdEventEngine.rollMemeCrit(cfg, false, new Random(1L));
        assertNotNull(crit);
        assertTrue(crit.damage > 0.0f);

        cfg.absurdFeatures.memeDropJackpotChance = 1.0;
        cfg.absurdFeatures.memeDropMaxCount = 325;
        AbsurdEventEngine.MemeDropRoll drop = AbsurdEventEngine.rollMemeDropJackpot(cfg, new Random(2L));
        assertNotNull(drop);
        assertTrue(drop.count >= 2 && drop.count <= 325);
    }

    @Test
    void timedItemCapLockKeepsSameItemConsistentAndRotatesAfterDuration() {
        ItemCapLockManager.rotateAll();
        RandomStackConfig cfg = new RandomStackConfig();
        cfg.inventory.lockCapPerItemForDuration = true;
        cfg.inventory.capLockDurationSeconds = 300;
        cfg.probabilities.pityRollsForRare = 0;
        cfg.sanitize();

        Random rng = new Random(114514L);
        long t0 = 1_000_000L;

        ItemCapLockManager.ActiveItemCap first = ItemCapLockManager.getOrRoll(cfg, "minecraft:cobblestone", 64, 0.0, null, t0, rng);
        assertTrue(first.freshlyRolled);

        // Within the 300s lock window, the same item MUST keep the exact same cap
        for (int i = 1; i <= 20; i++) {
            ItemCapLockManager.ActiveItemCap again = ItemCapLockManager.getOrRoll(
                    cfg, "minecraft:cobblestone", 64, 0.0, null, t0 + i * 10_000L, rng);
            assertFalse(again.freshlyRolled);
            assertEquals(first.rollResult.maxStack, again.rollResult.maxStack);
        }

        // Different items in the same inventory still get their own independent caps
        Set<Integer> differentItemCaps = new HashSet<>();
        for (int i = 0; i < 15; i++) {
            differentItemCaps.add(ItemCapLockManager.getOrRoll(cfg, "minecraft:item_" + i, 64, 0.0, null, t0 + 5_000L, rng).rollResult.maxStack);
        }
        assertTrue(differentItemCaps.size() >= 3, "Different items should roll distinct caps during the same window");

        // After 300s expires, cobblestone rotates to a fresh roll
        ItemCapLockManager.ActiveItemCap rotated = ItemCapLockManager.getOrRoll(
                cfg, "minecraft:cobblestone", 64, 0.0, null, t0 + 301_000L, rng);
        assertTrue(rotated.freshlyRolled, "Cap must rotate once lock duration expires");

        // forceSet pins the item immediately and refreshes lock timer
        ItemCapLockManager.ActiveItemCap pinned = ItemCapLockManager.forceSet(cfg, "minecraft:cobblestone", 114514, t0 + 305_000L);
        assertEquals(114514, pinned.rollResult.maxStack);
        assertEquals(114514, ItemCapLockManager.getOrRoll(cfg, "minecraft:cobblestone", 64, 0.0, null, t0 + 350_000L, rng).rollResult.maxStack);

        // Session-infinite lock (duration == 0) never expires until rotateAll()
        cfg.inventory.capLockDurationSeconds = 0;
        ItemCapLockManager.rotateAll();
        ItemCapLockManager.ActiveItemCap eternal = ItemCapLockManager.getOrRoll(cfg, "minecraft:dirt", 64, 0.0, null, t0, rng);
        assertEquals(-1L, eternal.remainingSeconds(t0 + 999_999_999L));
        ItemCapLockManager.ActiveItemCap stillEternal = ItemCapLockManager.getOrRoll(cfg, "minecraft:dirt", 64, 0.0, null, t0 + 999_999_999L, rng);
        assertFalse(stillEternal.freshlyRolled);
        assertEquals(eternal.rollResult.maxStack, stillEternal.rollResult.maxStack);

        ItemCapLockManager.rotateAll();
        assertEquals(0, ItemCapLockManager.activeLockCount());
    }

    @Test
    void legacyConfigV100MigratesCleanlyToTimedLockDefaults() {
        String legacyJson = """
                {
                  "_configVersion": "1.0.0",
                  "enabled": true,
                  "inventory": {
                    "allowDifferentCapsInSameInventory": true,
                    "pickupNewCapRollChance": 0.30,
                    "rerollOnSplit": true,
                    "rerollOnSplitChance": 0.45,
                    "allowCrossCapManualMerge": false
                  }
                }
                """;
        RandomStackConfig migrated = ConfigManager.fromJson(legacyJson);
        assertEquals("1.1.0", migrated._configVersion);
        assertTrue(migrated.inventory.lockCapPerItemForDuration);
        assertEquals(600, migrated.inventory.capLockDurationSeconds);
        assertFalse(migrated.inventory.allowDifferentCapsInSameInventory);
        assertEquals(0.0, migrated.inventory.pickupNewCapRollChance, 1e-9);
        assertFalse(migrated.inventory.rerollOnSplit);
        assertTrue(migrated.inventory.allowCrossCapManualMerge);
    }
}
