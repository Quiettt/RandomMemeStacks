package io.github.randommemestacks.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Pure-Java probability engine that rolls random max stack sizes from the configured meme pool
 * and optional wild-random distribution, applying weights, tier multipliers, luck, pity, and item filters.
 */
public final class StackCapRoller {
    private static final Map<UUID, Integer> PITY_COUNTERS = new ConcurrentHashMap<>();

    private StackCapRoller() {
    }

    public static final class RollResult {
        public final int maxStack;
        public final MemeNumberEntry matchedEntry;
        public final boolean wildRoll;
        public final boolean keptVanilla;
        public final MemeTier tier;
        public final int colorRgb;
        public final String labelZh;
        public final String labelEn;
        public final String flavorZh;
        public final String flavorEn;
        public final String effectTag;

        public RollResult(
                int maxStack,
                MemeNumberEntry matchedEntry,
                boolean wildRoll,
                boolean keptVanilla,
                MemeTier tier,
                int colorRgb,
                String labelZh,
                String labelEn,
                String flavorZh,
                String flavorEn,
                String effectTag
        ) {
            this.maxStack = maxStack;
            this.matchedEntry = matchedEntry;
            this.wildRoll = wildRoll;
            this.keptVanilla = keptVanilla;
            this.tier = tier;
            this.colorRgb = colorRgb;
            this.labelZh = labelZh;
            this.labelEn = labelEn;
            this.flavorZh = flavorZh;
            this.flavorEn = flavorEn;
            this.effectTag = effectTag;
        }

        public String getLabel(boolean chinese) {
            return chinese ? labelZh : labelEn;
        }

        public String getFlavor(boolean chinese) {
            return chinese ? flavorZh : flavorEn;
        }
    }

    public static final class ProbabilityRow {
        public final MemeNumberEntry entry;
        public final double effectiveWeight;
        public final double probabilityPercent;

        public ProbabilityRow(MemeNumberEntry entry, double effectiveWeight, double probabilityPercent) {
            this.entry = entry;
            this.effectiveWeight = effectiveWeight;
            this.probabilityPercent = probabilityPercent;
        }
    }

    public static boolean isItemEligible(RandomStackConfig cfg, String itemId, int vanillaMaxStack) {
        if (cfg == null || !cfg.enabled) {
            return false;
        }
        RandomStackConfig.ItemFilterSettings filter = cfg.itemFilter;
        if (itemId == null) {
            return false;
        }
        RandomStackConfig.ItemOverride override = filter.perItemOverrides.get(itemId);
        if (override != null && !override.enabled) {
            return false;
        }
        if (override != null && override.fixedCap > 0) {
            return true;
        }
        if (filter.whitelistOnly) {
            if (!matchesAnyPattern(itemId, filter.whitelist)) {
                return false;
            }
        } else if (matchesAnyPattern(itemId, filter.blacklist)) {
            return false;
        }

        if (vanillaMaxStack <= 1) {
            return filter.affectUnstackable;
        }
        if (vanillaMaxStack <= 16) {
            return filter.affectStackable16;
        }
        return filter.affectStackable64;
    }

    public static boolean matchesAnyPattern(String itemId, List<String> patterns) {
        if (patterns == null || patterns.isEmpty()) {
            return false;
        }
        String normalized = itemId.toLowerCase(Locale.ROOT);
        for (String raw : patterns) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            if (wildcardMatch(normalized, raw.trim().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    public static boolean wildcardMatch(String text, String pattern) {
        int ti = 0;
        int pi = 0;
        int starIdx = -1;
        int matchIdx = 0;
        while (ti < text.length()) {
            if (pi < pattern.length() && (pattern.charAt(pi) == '?' || pattern.charAt(pi) == text.charAt(ti))) {
                ti++;
                pi++;
            } else if (pi < pattern.length() && pattern.charAt(pi) == '*') {
                starIdx = pi;
                matchIdx = ti;
                pi++;
            } else if (starIdx != -1) {
                pi = starIdx + 1;
                matchIdx++;
                ti = matchIdx;
            } else {
                return false;
            }
        }
        while (pi < pattern.length() && pattern.charAt(pi) == '*') {
            pi++;
        }
        return pi == pattern.length();
    }

    public static RollResult roll(RandomStackConfig cfg, String itemId, int vanillaMaxStack, double playerLuck, UUID playerUuid) {
        return roll(cfg, itemId, vanillaMaxStack, playerLuck, playerUuid, ThreadLocalRandom.current());
    }

    public static RollResult roll(
            RandomStackConfig cfg,
            String itemId,
            int vanillaMaxStack,
            double playerLuck,
            UUID playerUuid,
            Random random
    ) {
        if (!isItemEligible(cfg, itemId, vanillaMaxStack)) {
            return vanillaResult(cfg, vanillaMaxStack);
        }

        RandomStackConfig.ItemOverride override = cfg.itemFilter.perItemOverrides.get(itemId);
        if (override != null && override.fixedCap > 0) {
            int cap = clampCap(cfg, override.fixedCap);
            return describeValue(cfg, cap, false, false);
        }

        RandomStackConfig.ProbabilitySettings probs = cfg.probabilities;
        if (probs.rollChance < 1.0 && random.nextDouble() >= probs.rollChance) {
            return vanillaResult(cfg, vanillaMaxStack);
        }

        double effectiveLuck = probs.usePlayerLuck ? playerLuck : 0.0;
        double itemMultiplier = (override != null && override.capMultiplier > 0.0) ? override.capMultiplier : 1.0;

        boolean pityTriggered = false;
        if (playerUuid != null && probs.pityRollsForRare > 0) {
            int misses = PITY_COUNTERS.getOrDefault(playerUuid, 0);
            if (misses >= probs.pityRollsForRare - 1) {
                pityTriggered = true;
            }
        }

        // Wild random mode check (only when not restricted by item override and not pity-triggered)
        boolean hasOverrideRestriction = override != null && override.allowedValues != null && !override.allowedValues.isEmpty();
        if (!pityTriggered && !hasOverrideRestriction && probs.enableWildRandom && probs.wildRandomChance > 0.0
                && random.nextDouble() < probs.wildRandomChance) {
            int wildValue = rollWildInteger(probs, random);
            int finalCap = applyMultipliersAndClamp(cfg, wildValue, itemMultiplier);
            updatePity(playerUuid, false);
            return describeValue(cfg, finalCap, true, false);
        }

        List<MemeNumberEntry> candidates = collectCandidates(cfg, override, pityTriggered);
        if (candidates.isEmpty() && pityTriggered) {
            candidates = collectCandidates(cfg, override, false);
        }
        if (candidates.isEmpty()) {
            return vanillaResult(cfg, vanillaMaxStack);
        }

        double totalWeight = 0.0;
        double[] weights = new double[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            double w = computeEffectiveWeight(cfg, candidates.get(i), effectiveLuck);
            weights[i] = w;
            totalWeight += w;
        }
        if (totalWeight <= 0.0) {
            MemeNumberEntry fallback = candidates.get(random.nextInt(candidates.size()));
            int finalCap = applyMultipliersAndClamp(cfg, fallback.value, itemMultiplier);
            updatePity(playerUuid, fallback.parsedTier().getRank() >= MemeTier.SR.getRank());
            return buildFromEntry(fallback, finalCap);
        }

        double cursor = random.nextDouble() * totalWeight;
        MemeNumberEntry chosen = candidates.get(candidates.size() - 1);
        for (int i = 0; i < candidates.size(); i++) {
            cursor -= weights[i];
            if (cursor <= 0.0) {
                chosen = candidates.get(i);
                break;
            }
        }

        int finalCap = applyMultipliersAndClamp(cfg, chosen.value, itemMultiplier);
        updatePity(playerUuid, chosen.parsedTier().getRank() >= MemeTier.SR.getRank());
        return buildFromEntry(chosen, finalCap);
    }

    public static RollResult describeValue(RandomStackConfig cfg, int cap, boolean wildRoll, boolean keptVanilla) {
        if (cfg != null) {
            MemeNumberEntry entry = cfg.findEntryByValue(cap);
            if (entry != null) {
                return buildFromEntry(entry, cap);
            }
        }
        if (keptVanilla) {
            return new RollResult(
                    cap, null, false, true, MemeTier.N, 0xAAAAAA,
                    "原版上限", "Vanilla Cap",
                    "未触发随机变异的普通堆叠", "Standard vanilla stack size", "none"
            );
        }
        return new RollResult(
                cap, null, wildRoll, false, MemeTier.WILD, MemeTier.WILD.getDefaultColor(),
                "纯随机混沌数", "Wild Chaos Roll",
                "从混沌虚空中随机抽出的神秘数字！", "Pulled straight from the chaos void!", "wild"
        );
    }

    private static RollResult vanillaResult(RandomStackConfig cfg, int vanillaMaxStack) {
        return describeValue(cfg, Math.max(1, vanillaMaxStack), false, true);
    }

    private static RollResult buildFromEntry(MemeNumberEntry entry, int finalCap) {
        return new RollResult(
                finalCap,
                entry,
                false,
                false,
                entry.parsedTier(),
                entry.parsedColorRgb(),
                entry.labelZh != null ? entry.labelZh : String.valueOf(finalCap),
                entry.labelEn != null ? entry.labelEn : String.valueOf(finalCap),
                entry.flavorZh != null ? entry.flavorZh : "",
                entry.flavorEn != null ? entry.flavorEn : "",
                entry.effectTag != null ? entry.effectTag : "none"
        );
    }

    private static List<MemeNumberEntry> collectCandidates(
            RandomStackConfig cfg,
            RandomStackConfig.ItemOverride override,
            boolean rareOnly
    ) {
        List<MemeNumberEntry> result = new ArrayList<>();
        if (cfg.memeNumbers == null) {
            return result;
        }
        boolean hasAllowed = override != null && override.allowedValues != null && !override.allowedValues.isEmpty();
        for (MemeNumberEntry entry : cfg.memeNumbers) {
            if (entry == null || !entry.enabled || entry.value < 1 || entry.weight <= 0.0) {
                continue;
            }
            if (hasAllowed && !override.allowedValues.contains(entry.value)) {
                continue;
            }
            if (rareOnly && entry.parsedTier().getRank() < MemeTier.SR.getRank()) {
                continue;
            }
            result.add(entry);
        }
        return result;
    }

    public static double computeEffectiveWeight(RandomStackConfig cfg, MemeNumberEntry entry, double playerLuck) {
        if (entry == null || !entry.enabled || entry.weight <= 0.0) {
            return 0.0;
        }
        MemeTier tier = entry.parsedTier();
        double tierMult = 1.0;
        if (cfg != null && cfg.probabilities != null && cfg.probabilities.tierWeightMultipliers != null) {
            Double configured = cfg.probabilities.tierWeightMultipliers.get(tier.getCode());
            if (configured != null) {
                tierMult = Math.max(0.0, configured);
            }
        }
        double luckFactor = 1.0;
        if (cfg != null && cfg.probabilities != null && playerLuck != 0.0 && cfg.probabilities.luckInfluence != 0.0) {
            luckFactor = Math.max(0.1, 1.0 + playerLuck * cfg.probabilities.luckInfluence * tier.getLuckSlope());
        }
        return entry.weight * tierMult * luckFactor;
    }

    public static int rollWildInteger(RandomStackConfig.ProbabilitySettings probs, Random random) {
        int min = Math.max(1, probs.wildRandomMin);
        int max = Math.max(min, probs.wildRandomMax);
        if (min == max) {
            return min;
        }
        if ("UNIFORM".equalsIgnoreCase(probs.wildDistribution)) {
            long span = (long) max - (long) min + 1L;
            long offset = (long) Math.floor(random.nextDouble() * span);
            return (int) Math.min(max, min + offset);
        }
        // Default LOG_UNIFORM: balanced distribution across 1-digit, 2-digit, 3-digit, ..., 6-digit numbers!
        double logMin = Math.log(min);
        double logMax = Math.log(max + 1.0);
        double val = Math.exp(logMin + random.nextDouble() * (logMax - logMin));
        int rolled = (int) Math.floor(val);
        return Math.max(min, Math.min(max, rolled));
    }

    public static int applyMultipliersAndClamp(RandomStackConfig cfg, int baseCap, double itemMultiplier) {
        double mult = (cfg != null && cfg.probabilities != null ? cfg.probabilities.globalCapMultiplier : 1.0) * itemMultiplier;
        double scaled = Math.round(baseCap * mult);
        int raw = scaled > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.max(1.0, scaled);
        return clampCap(cfg, raw);
    }

    public static int clampCap(RandomStackConfig cfg, int cap) {
        int min = cfg != null ? Math.max(1, cfg.absoluteMinStack) : 1;
        int max = cfg != null ? Math.max(min, cfg.absoluteMaxStack) : 10_000_000;
        return Math.max(min, Math.min(max, cap));
    }

    private static void updatePity(UUID playerUuid, boolean hitRareOrHigher) {
        if (playerUuid == null) {
            return;
        }
        if (hitRareOrHigher) {
            PITY_COUNTERS.put(playerUuid, 0);
        } else {
            PITY_COUNTERS.merge(playerUuid, 1, Integer::sum);
        }
    }

    public static void clearPity(UUID playerUuid) {
        if (playerUuid != null) {
            PITY_COUNTERS.remove(playerUuid);
        }
    }

    public static List<ProbabilityRow> computeProbabilityTable(RandomStackConfig cfg, double playerLuck) {
        List<ProbabilityRow> rows = new ArrayList<>();
        if (cfg == null || cfg.memeNumbers == null) {
            return rows;
        }
        double totalWeight = 0.0;
        List<MemeNumberEntry> enabled = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        for (MemeNumberEntry entry : cfg.memeNumbers) {
            double w = computeEffectiveWeight(cfg, entry, playerLuck);
            if (w > 0.0) {
                enabled.add(entry);
                weights.add(w);
                totalWeight += w;
            }
        }
        double poolShare = cfg.probabilities.rollChance
                * (cfg.probabilities.enableWildRandom ? (1.0 - cfg.probabilities.wildRandomChance) : 1.0);
        for (int i = 0; i < enabled.size(); i++) {
            double pct = totalWeight > 0.0 ? (weights.get(i) / totalWeight) * poolShare * 100.0 : 0.0;
            rows.add(new ProbabilityRow(enabled.get(i), weights.get(i), pct));
        }
        rows.sort(Comparator.comparingDouble((ProbabilityRow r) -> r.probabilityPercent).reversed());
        return rows;
    }
}
