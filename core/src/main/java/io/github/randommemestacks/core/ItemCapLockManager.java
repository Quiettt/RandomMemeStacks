package io.github.randommemestacks.core;

import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Keeps a single unified random max stack size per item type for a configurable time window
 * (e.g. 600s / 10 minutes), so one item never splits into many different caps in the inventory,
 * while different item types each roll their own independent random meme caps and rotate on expiry.
 */
public final class ItemCapLockManager {
    private static final Map<String, ActiveItemCap> ACTIVE_CAPS = new ConcurrentHashMap<>();

    private ItemCapLockManager() {
    }

    public static final class ActiveItemCap {
        public final String itemId;
        public final StackCapRoller.RollResult rollResult;
        public final long rolledAtMillis;
        /** Long.MAX_VALUE means locked for the entire session (duration == 0). */
        public final long expiresAtMillis;
        /** True only on the call that created or rotated this active cap binding. */
        public final boolean freshlyRolled;

        public ActiveItemCap(
                String itemId,
                StackCapRoller.RollResult rollResult,
                long rolledAtMillis,
                long expiresAtMillis,
                boolean freshlyRolled
        ) {
            this.itemId = itemId;
            this.rollResult = rollResult;
            this.rolledAtMillis = rolledAtMillis;
            this.expiresAtMillis = expiresAtMillis;
            this.freshlyRolled = freshlyRolled;
        }

        public ActiveItemCap asExisting() {
            if (!freshlyRolled) {
                return this;
            }
            return new ActiveItemCap(itemId, rollResult, rolledAtMillis, expiresAtMillis, false);
        }

        public boolean isExpired(long nowMillis) {
            return expiresAtMillis != Long.MAX_VALUE && nowMillis >= expiresAtMillis;
        }

        /** Returns remaining whole seconds, or -1 if locked indefinitely for this session. */
        public long remainingSeconds(long nowMillis) {
            if (expiresAtMillis == Long.MAX_VALUE) {
                return -1L;
            }
            long remMs = expiresAtMillis - nowMillis;
            if (remMs <= 0L) {
                return 0L;
            }
            return (remMs + 999L) / 1000L;
        }
    }

    public static ActiveItemCap getOrRoll(
            RandomStackConfig cfg,
            String itemId,
            int vanillaMaxStack,
            double playerLuck,
            UUID playerUuid
    ) {
        return getOrRoll(cfg, itemId, vanillaMaxStack, playerLuck, playerUuid, System.currentTimeMillis(), ThreadLocalRandom.current());
    }

    public static ActiveItemCap getOrRoll(
            RandomStackConfig cfg,
            String itemId,
            int vanillaMaxStack,
            double playerLuck,
            UUID playerUuid,
            long nowMillis,
            Random random
    ) {
        if (cfg == null || itemId == null) {
            StackCapRoller.RollResult fallback = StackCapRoller.describeValue(cfg, Math.max(1, vanillaMaxStack), false, true);
            return new ActiveItemCap(itemId == null ? "minecraft:air" : itemId, fallback, nowMillis, Long.MAX_VALUE, false);
        }

        // Fixed per-item overrides always win immediately
        RandomStackConfig.ItemOverride override = cfg.itemFilter != null && cfg.itemFilter.perItemOverrides != null
                ? cfg.itemFilter.perItemOverrides.get(itemId)
                : null;
        if (override != null && override.fixedCap > 0) {
            int fixed = StackCapRoller.clampCap(cfg, override.fixedCap);
            StackCapRoller.RollResult res = StackCapRoller.describeValue(cfg, fixed, false, false);
            ActiveItemCap binding = new ActiveItemCap(itemId, res, nowMillis, Long.MAX_VALUE, false);
            ACTIVE_CAPS.put(itemId, binding);
            return binding;
        }

        ActiveItemCap existing = ACTIVE_CAPS.get(itemId);
        if (existing != null && !existing.isExpired(nowMillis)) {
            int clamped = StackCapRoller.clampCap(cfg, existing.rollResult.maxStack);
            if (clamped == existing.rollResult.maxStack) {
                return existing.asExisting();
            }
        }

        StackCapRoller.RollResult rolled = StackCapRoller.roll(cfg, itemId, vanillaMaxStack, playerLuck, playerUuid, random);
        long expiresAt = computeExpiry(cfg, nowMillis);
        ActiveItemCap fresh = new ActiveItemCap(itemId, rolled, nowMillis, expiresAt, true);
        ACTIVE_CAPS.put(itemId, fresh.asExisting());
        return fresh;
    }

    public static ActiveItemCap forceReroll(
            RandomStackConfig cfg,
            String itemId,
            int vanillaMaxStack,
            double playerLuck,
            UUID playerUuid
    ) {
        return forceReroll(cfg, itemId, vanillaMaxStack, playerLuck, playerUuid, System.currentTimeMillis(), ThreadLocalRandom.current());
    }

    public static ActiveItemCap forceReroll(
            RandomStackConfig cfg,
            String itemId,
            int vanillaMaxStack,
            double playerLuck,
            UUID playerUuid,
            long nowMillis,
            Random random
    ) {
        StackCapRoller.RollResult rolled = StackCapRoller.roll(cfg, itemId, vanillaMaxStack, playerLuck, playerUuid, random);
        long expiresAt = computeExpiry(cfg, nowMillis);
        ActiveItemCap fresh = new ActiveItemCap(itemId, rolled, nowMillis, expiresAt, true);
        if (itemId != null) {
            ACTIVE_CAPS.put(itemId, fresh.asExisting());
        }
        return fresh;
    }

    public static ActiveItemCap forceSet(RandomStackConfig cfg, String itemId, int exactCap) {
        return forceSet(cfg, itemId, exactCap, System.currentTimeMillis());
    }

    public static ActiveItemCap forceSet(RandomStackConfig cfg, String itemId, int exactCap, long nowMillis) {
        int clamped = StackCapRoller.clampCap(cfg, exactCap);
        StackCapRoller.RollResult res = StackCapRoller.describeValue(cfg, clamped, false, false);
        long expiresAt = computeExpiry(cfg, nowMillis);
        ActiveItemCap fresh = new ActiveItemCap(itemId, res, nowMillis, expiresAt, true);
        if (itemId != null) {
            ACTIVE_CAPS.put(itemId, fresh.asExisting());
        }
        return fresh;
    }

    public static ActiveItemCap peekActive(String itemId) {
        return peekActive(itemId, System.currentTimeMillis());
    }

    public static ActiveItemCap peekActive(String itemId, long nowMillis) {
        if (itemId == null) {
            return null;
        }
        ActiveItemCap existing = ACTIVE_CAPS.get(itemId);
        if (existing == null || existing.isExpired(nowMillis)) {
            return null;
        }
        return existing;
    }

    public static int rotateAll() {
        int count = ACTIVE_CAPS.size();
        ACTIVE_CAPS.clear();
        return count;
    }

    public static boolean rotateItem(String itemId) {
        return itemId != null && ACTIVE_CAPS.remove(itemId) != null;
    }

    public static int activeLockCount() {
        return ACTIVE_CAPS.size();
    }

    private static long computeExpiry(RandomStackConfig cfg, long nowMillis) {
        int durationSec = (cfg != null && cfg.inventory != null) ? cfg.inventory.capLockDurationSeconds : 600;
        if (durationSec <= 0) {
            return Long.MAX_VALUE;
        }
        return nowMillis + durationSec * 1000L;
    }

    public static String formatDuration(long totalSeconds, boolean chinese) {
        if (totalSeconds < 0L) {
            return chinese ? "本次会话永久锁定" : "Session-locked";
        }
        if (totalSeconds < 60L) {
            return totalSeconds + (chinese ? "秒" : "s");
        }
        long hours = totalSeconds / 3600L;
        long mins = (totalSeconds % 3600L) / 60L;
        long secs = totalSeconds % 60L;
        if (hours > 0L) {
            return chinese
                    ? String.format(Locale.US, "%d小时%02d分", hours, mins)
                    : String.format(Locale.US, "%dh %02dm", hours, mins);
        }
        return String.format(Locale.US, "%02d:%02d", mins, secs);
    }
}
