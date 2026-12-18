package io.github.randommemestacks.mc12111;

import io.github.randommemestacks.core.AbsurdEventEngine;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.ItemCapLockManager;
import io.github.randommemestacks.core.MemeNumberEntry;
import io.github.randommemestacks.core.MemeTier;
import io.github.randommemestacks.core.RandomStackConfig;
import io.github.randommemestacks.core.StackCapRoller;
import io.github.randommemestacks.core.StackCountFormatter;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Core Minecraft 26.x bridge managing per-stack random max stack sizes via vanilla
 * DataComponents.MAX_STACK_SIZE + DataComponents.CUSTOM_DATA (zero custom registry pollution!).
 */
public final class MemeStackHelper {
    public static final String ROOT_TAG = "random_meme_stacks";
    public static final String KEY_ROLLED = "rolled";
    public static final String KEY_CAP = "cap";
    public static final String KEY_WILD = "wild";

    private static final Map<UUID, Long> MILESTONE_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RARE_ANNOUNCE_COOLDOWNS = new ConcurrentHashMap<>();

    private MemeStackHelper() {
    }

    public static String getItemId(ItemStack stack) {
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key != null ? key.toString() : "minecraft:air";
    }

    public static int getVanillaDefaultMaxStack(ItemStack stack) {
        return Math.max(1, stack.getItem().getDefaultMaxStackSize());
    }

    public static boolean isRolled(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            return false;
        }
        CompoundTag root = data.copyTag();
        if (!root.contains(ROOT_TAG)) {
            return false;
        }
        CompoundTag rms = root.getCompoundOrEmpty(ROOT_TAG);
        return rms.getBooleanOr(KEY_ROLLED, false);
    }

    public static int getRolledCap(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 1;
        }
        return Math.max(1, stack.getMaxStackSize());
    }

    public static boolean isWildRoll(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            return false;
        }
        CompoundTag rms = data.copyTag().getCompoundOrEmpty(ROOT_TAG);
        return rms.getBooleanOr(KEY_WILD, false);
    }

    public static StackCapRoller.RollResult ensureRolled(ItemStack stack, Player player) {
        if (stack == null || stack.isEmpty() || (player instanceof ServerPlayer sp && sp.connection == null)) {
            return null;
        }
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled) {
            return null;
        }
        String itemId = getItemId(stack);
        int vanillaMax = getVanillaDefaultMaxStack(stack);
        if (!StackCapRoller.isItemEligible(cfg, itemId, vanillaMax)) {
            return null;
        }
        if (cfg.inventory.lockCapPerItemForDuration) {
            double luck = player != null ? player.getLuck() : 0.0;
            UUID uuid = player != null ? player.getUUID() : null;
            ItemCapLockManager.ActiveItemCap active = ItemCapLockManager.getOrRoll(cfg, itemId, vanillaMax, luck, uuid);
            int targetCap = active.rollResult.maxStack;
            int safeCap = Math.max(targetCap, stack.getCount());
            boolean wild = active.rollResult.wildRoll;
            if (!isRolled(stack) || getRolledCap(stack) != safeCap || isWildRoll(stack) != wild) {
                applyExactCap(stack, safeCap, wild);
            }
            if (active.freshlyRolled) {
                if (player instanceof ServerPlayer serverPlayer && cfg.display.announceRareRolls && active.rollResult.tier.isRare()) {
                    announceRareRoll(serverPlayer, stack, active.rollResult);
                }
                if (cfg.inventory.syncInventoryStacksToActiveCap && player != null) {
                    syncInventoryForItem(player.getInventory(), itemId, targetCap, wild);
                }
            }
            return active.rollResult;
        }
        if (isRolled(stack)) {
            return null;
        }
        return rollAndApply(stack, player, false);
    }

    public static StackCapRoller.RollResult rollAndApply(ItemStack stack, Player player, boolean announceAlwaysIfRare) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        RandomStackConfig cfg = ConfigManager.get();
        String itemId = getItemId(stack);
        int vanillaMax = getVanillaDefaultMaxStack(stack);
        double luck = player != null ? player.getLuck() : 0.0;
        UUID uuid = player != null ? player.getUUID() : null;

        StackCapRoller.RollResult result;
        if (cfg.inventory.lockCapPerItemForDuration) {
            ItemCapLockManager.ActiveItemCap active = ItemCapLockManager.forceReroll(cfg, itemId, vanillaMax, luck, uuid);
            result = active.rollResult;
            int targetCap = result.maxStack;
            applyExactCap(stack, Math.max(targetCap, stack.getCount()), result.wildRoll);
            if (cfg.inventory.syncInventoryStacksToActiveCap && player != null) {
                syncInventoryForItem(player.getInventory(), itemId, targetCap, result.wildRoll);
            }
        } else {
            result = StackCapRoller.roll(cfg, itemId, vanillaMax, luck, uuid);
            applyExactCap(stack, result.maxStack, result.wildRoll);
        }

        if (player instanceof ServerPlayer serverPlayer && cfg.display.announceRareRolls
                && (result.tier.isRare() || announceAlwaysIfRare && result.tier.getRank() >= MemeTier.SR.getRank())) {
            announceRareRoll(serverPlayer, stack, result);
        }
        return result;
    }

    public static int setAndLockItemCap(ItemStack stack, Player player, int cap) {
        if (stack == null || stack.isEmpty()) {
            return Math.max(1, cap);
        }
        RandomStackConfig cfg = ConfigManager.get();
        String itemId = getItemId(stack);
        if (cfg.inventory.lockCapPerItemForDuration) {
            ItemCapLockManager.ActiveItemCap pinned = ItemCapLockManager.forceSet(cfg, itemId, cap);
            int targetCap = pinned.rollResult.maxStack;
            applyExactCap(stack, Math.max(targetCap, stack.getCount()), false);
            if (cfg.inventory.syncInventoryStacksToActiveCap && player != null) {
                syncInventoryForItem(player.getInventory(), itemId, targetCap, false);
            }
            return targetCap;
        }
        int clamped = StackCapRoller.clampCap(cfg, cap);
        applyExactCap(stack, clamped, false);
        return clamped;
    }

    public static void syncInventoryForItem(Inventory inventory, String itemId, int targetCap, boolean wild) {
        if (inventory == null || itemId == null) {
            return;
        }
        boolean changed = false;
        int totalSlots = inventory.getContainerSize();
        for (int i = 0; i < totalSlots; i++) {
            ItemStack existing = inventory.getItem(i);
            if (existing.isEmpty() || !itemId.equals(getItemId(existing))) {
                continue;
            }
            int safeCap = Math.max(targetCap, existing.getCount());
            if (!isRolled(existing) || getRolledCap(existing) != safeCap || isWildRoll(existing) != wild) {
                applyExactCap(existing, safeCap, wild);
                changed = true;
            }
        }
        if (changed) {
            inventory.setChanged();
        }
    }

    public static void syncEntireInventory(Inventory inventory, Player player) {
        if (inventory == null || player == null) {
            return;
        }
        int totalSlots = inventory.getContainerSize();
        for (int i = 0; i < totalSlots; i++) {
            ItemStack existing = inventory.getItem(i);
            if (!existing.isEmpty()) {
                ensureRolled(existing, player);
            }
        }
        inventory.setChanged();
    }

    public static void applyExactCap(ItemStack stack, int cap, boolean wild) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        int clamped = StackCapRoller.clampCap(ConfigManager.get(), cap);
        stack.set(DataComponents.MAX_STACK_SIZE, clamped);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag rms = new CompoundTag();
            rms.putBoolean(KEY_ROLLED, true);
            rms.putInt(KEY_CAP, clamped);
            rms.putBoolean(KEY_WILD, wild);
            tag.put(ROOT_TAG, rms);
        });
    }

    public static void copyCapMetadata(ItemStack source, ItemStack target) {
        if (source == null || source.isEmpty() || target == null || target.isEmpty()) {
            return;
        }
        if (isRolled(source)) {
            applyExactCap(target, getRolledCap(source), isWildRoll(source));
        }
    }

    /**
     * Checks whether two stacks represent the exact same item ignoring our random-cap components.
     */
    public static boolean isSameBaseItemIgnoringRms(ItemStack a, ItemStack b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return false;
        }
        if (!ItemStack.isSameItem(a, b)) {
            return false;
        }
        DataComponentMap mapA = a.getComponents();
        DataComponentMap mapB = b.getComponents();
        for (DataComponentType<?> type : mapA.keySet()) {
            if (type == DataComponents.MAX_STACK_SIZE || type == DataComponents.CUSTOM_DATA) {
                continue;
            }
            if (!Objects.equals(mapA.get(type), mapB.get(type))) {
                return false;
            }
        }
        for (DataComponentType<?> type : mapB.keySet()) {
            if (type == DataComponents.MAX_STACK_SIZE || type == DataComponents.CUSTOM_DATA) {
                continue;
            }
            if (!mapA.has(type)) {
                return false;
            }
        }
        return Objects.equals(stripRmsTag(a), stripRmsTag(b));
    }

    private static CompoundTag stripRmsTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            return null;
        }
        CompoundTag copy = data.copyTag();
        copy.remove(ROOT_TAG);
        return copy.isEmpty() ? null : copy;
    }

    /**
     * Handles smart multi-cap pickup / inventory addition so a single inventory can hold
     * multiple different random max stack sizes of the same item while remaining fun and playable.
     */
    public static boolean handleSmartInventoryAdd(Inventory inventory, ItemStack incoming) {
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled || incoming == null || incoming.isEmpty() || inventory == null) {
            return false;
        }
        Player player = inventory.player;
        if (player == null || player.level().isClientSide() || (player instanceof ServerPlayer sp && sp.connection == null)) {
            return false;
        }
        String itemId = getItemId(incoming);
        int vanillaMax = getVanillaDefaultMaxStack(incoming);
        if (!StackCapRoller.isItemEligible(cfg, itemId, vanillaMax)) {
            return false;
        }

        if (cfg.inventory.lockCapPerItemForDuration) {
            StackCapRoller.RollResult active = ensureRolled(incoming, player);
            int targetCap = active != null ? active.maxStack : getRolledCap(incoming);
            boolean wild = active != null ? active.wildRoll : isWildRoll(incoming);
            if (cfg.inventory.syncInventoryStacksToActiveCap) {
                syncInventoryForItem(inventory, itemId, targetCap, wild);
            }
            for (int i = 0; i < Math.min(36, inventory.getContainerSize()); i++) {
                ItemStack existing = inventory.getItem(i);
                if (!existing.isEmpty() && isSameBaseItemIgnoringRms(existing, incoming)) {
                    int space = existing.getMaxStackSize() - existing.getCount();
                    if (space > 0) {
                        int toMove = Math.min(space, incoming.getCount());
                        existing.grow(toMove);
                        incoming.shrink(toMove);
                        inventory.setChanged();
                        checkAndCelebrateMilestone(player, existing);
                        if (incoming.isEmpty()) {
                            return true;
                        }
                    }
                }
            }
            while (!incoming.isEmpty()) {
                int empty = findEmptyMainSlot(inventory);
                if (empty < 0) {
                    break;
                }
                int put = Math.min(targetCap, incoming.getCount());
                ItemStack placed = incoming.copyWithCount(put);
                applyExactCap(placed, targetCap, wild);
                inventory.setItem(empty, placed);
                incoming.shrink(put);
                checkAndCelebrateMilestone(player, placed);
            }
            return incoming.isEmpty();
        }

        boolean alreadyRolled = isRolled(incoming);
        boolean wantDistinctRoll = cfg.inventory.allowDifferentCapsInSameInventory
                && !alreadyRolled
                && hasEmptyMainSlot(inventory)
                && ThreadLocalRandom.current().nextDouble() < cfg.inventory.pickupNewCapRollChance;

        if (!alreadyRolled && cfg.inventory.smartMergeOnPickup && !wantDistinctRoll) {
            // Try filling any existing compatible non-full stack first!
            for (int i = 0; i < Math.min(36, inventory.getContainerSize()); i++) {
                ItemStack existing = inventory.getItem(i);
                if (existing.isEmpty()) {
                    continue;
                }
                if (!isSameBaseItemIgnoringRms(existing, incoming)) {
                    continue;
                }
                if (!isRolled(existing)) {
                    ensureRolled(existing, player);
                }
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space <= 0) {
                    continue;
                }
                int toMove = Math.min(space, incoming.getCount());
                existing.grow(toMove);
                incoming.shrink(toMove);
                inventory.setChanged();
                checkAndCelebrateMilestone(player, existing);
                if (incoming.isEmpty()) {
                    return true;
                }
            }
        }

        // If incoming is still non-empty (either fresh roll, overflow from full stack, or already rolled):
        if (!isRolled(incoming)) {
            ensureRolled(incoming, player);
        }

        // First try matching exact cap stacks
        for (int i = 0; i < Math.min(36, inventory.getContainerSize()); i++) {
            ItemStack existing = inventory.getItem(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, incoming)) {
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    int toMove = Math.min(space, incoming.getCount());
                    existing.grow(toMove);
                    incoming.shrink(toMove);
                    inventory.setChanged();
                    checkAndCelebrateMilestone(player, existing);
                    if (incoming.isEmpty()) {
                        return true;
                    }
                }
            }
        }

        // Place into an empty slot (splitting overflow into new randomly-capped stacks!)
        while (!incoming.isEmpty()) {
            int empty = findEmptyMainSlot(inventory);
            if (empty < 0) {
                break;
            }
            if (!isRolled(incoming)) {
                ensureRolled(incoming, player);
            }
            int cap = incoming.getMaxStackSize();
            int put = Math.min(cap, incoming.getCount());
            ItemStack placed = incoming.copyWithCount(put);
            inventory.setItem(empty, placed);
            incoming.shrink(put);
            checkAndCelebrateMilestone(player, placed);
            if (!incoming.isEmpty() && cfg.inventory.allowDifferentCapsInSameInventory) {
                // Overflow into the next slot gets a BRAND NEW random max stack size!
                rollAndApply(incoming, player, false);
            }
        }

        // Last-resort fallback if inventory has no empty slots: merge into any compatible non-full stack
        if (!incoming.isEmpty() && cfg.inventory.smartMergeOnPickup) {
            for (int i = 0; i < Math.min(36, inventory.getContainerSize()); i++) {
                ItemStack existing = inventory.getItem(i);
                if (!existing.isEmpty() && isSameBaseItemIgnoringRms(existing, incoming)) {
                    int space = existing.getMaxStackSize() - existing.getCount();
                    if (space > 0) {
                        int toMove = Math.min(space, incoming.getCount());
                        existing.grow(toMove);
                        incoming.shrink(toMove);
                        inventory.setChanged();
                        checkAndCelebrateMilestone(player, existing);
                        if (incoming.isEmpty()) {
                            return true;
                        }
                    }
                }
            }
        }

        return incoming.isEmpty();
    }

    private static boolean hasEmptyMainSlot(Inventory inv) {
        return findEmptyMainSlot(inv) >= 0;
    }

    private static int findEmptyMainSlot(Inventory inv) {
        int limit = Math.min(36, inv.getContainerSize());
        for (int i = 0; i < limit; i++) {
            if (inv.getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public static void announceRareRoll(ServerPlayer player, ItemStack stack, StackCapRoller.RollResult result) {
        if (player == null || player.connection == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long prev = RARE_ANNOUNCE_COOLDOWNS.get(player.getUUID());
        if (prev != null && now - prev < 1500L) {
            return;
        }
        RARE_ANNOUNCE_COOLDOWNS.put(player.getUUID(), now);

        boolean zh = isChineseLanguage();
        String label = result.getLabel(zh);
        String countText = StackCountFormatter.formatWithCommas(result.maxStack);
        Component msg = Component.literal(
                zh
                        ? "✨ [" + result.tier.getCode() + "] 你的 " + stack.getHoverName().getString()
                        + " 觉醒了 " + countText + " 堆叠上限 [" + label + "]！"
                        : "✨ [" + result.tier.getCode() + "] Your " + stack.getHoverName().getString()
                        + " rolled " + countText + " max stack [" + label + "]!"
        ).withStyle(Style.EMPTY.withColor(result.colorRgb).withBold(true));
        player.displayClientMessage(msg, true);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                result.tier == MemeTier.UR ? SoundEvents.PLAYER_LEVELUP : SoundEvents.FIREWORK_ROCKET_TWINKLE,
                SoundSource.PLAYERS,
                0.7f,
                result.tier == MemeTier.UR ? 1.25f : 1.1f
        );
    }

    public static void checkAndCelebrateMilestone(Player player, ItemStack stack) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.connection == null || stack == null || stack.isEmpty()) {
            return;
        }
        RandomStackConfig cfg = ConfigManager.get();
        MemeNumberEntry milestone = AbsurdEventEngine.checkStackCountMilestone(cfg, stack.getCount());
        if (milestone == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long prev = MILESTONE_COOLDOWNS.get(serverPlayer.getUUID());
        if (prev != null && now - prev < 2500L) {
            return;
        }
        MILESTONE_COOLDOWNS.put(serverPlayer.getUUID(), now);

        boolean zh = isChineseLanguage();
        String label = milestone.getLabel(zh);
        Component toast = Component.literal(
                zh
                        ? "🎉 触发梗数彩蛋！你的 " + stack.getHoverName().getString()
                        + " 数量正好达到了 " + milestone.value + " [" + label + "]！"
                        : "🎉 Meme Milestone! Your " + stack.getHoverName().getString()
                        + " hit exactly " + milestone.value + " [" + label + "]!"
        ).withStyle(Style.EMPTY.withColor(milestone.parsedColorRgb()).withBold(true));
        serverPlayer.displayClientMessage(toast, true);
        serverPlayer.level().playSound(
                null,
                serverPlayer.getX(),
                serverPlayer.getY(),
                serverPlayer.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS,
                0.8f,
                1.35f
        );

        if (cfg.absurdFeatures.enableMilestoneBuffs) {
            applyFunnyMilestoneBuff(serverPlayer, milestone.effectTag);
        }
    }

    public static void applyFunnyMilestoneBuff(ServerPlayer player, String tag) {
        if (tag == null || "none".equals(tag)) {
            return;
        }
        switch (tag) {
            case "stink" -> {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 1, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, true));
            }
            case "sixseven" -> player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 100, 1, false, true));
            case "325" -> player.addEffect(new MobEffectInstance(MobEffects.LUCK, 160, 1, false, true));
            case "404" -> player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, true));
            case "996" -> player.addEffect(new MobEffectInstance(MobEffects.HASTE, 120, 1, false, true));
            case "jackpot", "over9000", "cyber" -> {
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 120, 0, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 0, false, true));
            }
            default -> {
            }
        }
    }

    public static void appendTooltip(ItemStack stack, List<Component> lines) {
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled || !cfg.display.showTooltip || stack == null || stack.isEmpty()) {
            return;
        }
        boolean rolled = isRolled(stack);
        if (!rolled) {
            String itemId = getItemId(stack);
            if (!StackCapRoller.isItemEligible(cfg, itemId, getVanillaDefaultMaxStack(stack))) {
                return;
            }
            boolean zh = isChineseLanguage();
            String hint;
            if (cfg.inventory.lockCapPerItemForDuration) {
                String dur = ItemCapLockManager.formatDuration(
                        cfg.inventory.capLockDurationSeconds <= 0 ? -1L : cfg.inventory.capLockDurationSeconds, zh);
                hint = zh
                        ? "🎲 最大堆叠上限: 待抽取 (同种物品锁定 " + dur + ")"
                        : "🎲 Max Stack Cap: Unrolled (locked per item: " + dur + ")";
            } else {
                hint = zh
                        ? "🎲 最大堆叠上限: 待抽取 (进入背包/拆分时随机决定)"
                        : "🎲 Max Stack Cap: Unrolled (randomizes on pickup/split)";
            }
            lines.add(Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            return;
        }

        int cap = getRolledCap(stack);
        StackCapRoller.RollResult desc = StackCapRoller.describeValue(cfg, cap, isWildRoll(stack), false);
        boolean zh = isChineseLanguage();
        String capStr = StackCountFormatter.formatWithCommas(cap);
        String label = desc.getLabel(zh);

        MutableComponent header = Component.literal(
                (zh ? "⚡ 最大堆叠上限: " : "⚡ Max Stack Cap: ") + capStr + " "
        ).withStyle(Style.EMPTY.withColor(desc.colorRgb).withBold(true))
                .append(Component.literal("[" + label + "] (" + desc.tier.getCode() + ")")
                        .withStyle(Style.EMPTY.withColor(desc.colorRgb).withBold(false)));
        lines.add(header);

        if (cfg.display.showProgressBarInTooltip && stack.getCount() > 1) {
            String bar = StackCountFormatter.buildProgressBar(stack.getCount(), cap, 10);
            lines.add(Component.literal(
                    "  " + bar + " (" + StackCountFormatter.formatWithCommas(stack.getCount()) + " / " + capStr + ")"
            ).withStyle(ChatFormatting.GRAY));
        }

        if (cfg.inventory.lockCapPerItemForDuration && cfg.display.showLockTimerInTooltip) {
            ItemCapLockManager.ActiveItemCap active = ItemCapLockManager.peekActive(getItemId(stack));
            if (active != null) {
                long rem = active.remainingSeconds(System.currentTimeMillis());
                String remText = ItemCapLockManager.formatDuration(rem, zh);
                lines.add(Component.literal(
                        rem < 0L
                                ? (zh ? "  ⏳ 本次会话内该物品上限保持不变" : "  ⏳ Cap locked for this item all session")
                                : (zh ? "  ⏳ 该物品上限锁定剩余: " + remText + " (到期后重随)"
                                        : "  ⏳ Item cap locked: " + remText + " left (rotates on expiry)")
                ).withStyle(ChatFormatting.AQUA));
            }
        }

        if (cfg.display.showFlavorInTooltip) {
            String flavor = desc.getFlavor(zh);
            if (flavor != null && !flavor.isBlank()) {
                lines.add(Component.literal("  \"" + flavor + "\"")
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            }
        }
    }

    public static boolean isChineseLanguage() {
        String pref = ConfigManager.get().display.language;
        if (pref != null) {
            String lower = pref.trim().toLowerCase(Locale.ROOT);
            if (lower.startsWith("zh")) {
                return true;
            }
            if (lower.startsWith("en")) {
                return false;
            }
        }
        return true;
    }
}
