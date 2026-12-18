package io.github.randommemestacks.mc12111;

import net.minecraft.world.entity.player.Player;

/**
 * Thread-local context tracking intentional player inventory splits and preventing re-entrant loops.
 */
public final class SplitContext {
    private static final ThreadLocal<Player> SPLIT_PLAYER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> IN_SMART_ADD = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_MEME_XP = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_MEME_DROP = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SplitContext() {
    }

    public static void enterSplit(Player player) {
        SPLIT_PLAYER.set(player);
    }

    public static void exitSplit() {
        SPLIT_PLAYER.remove();
    }

    public static Player currentSplitPlayer() {
        return SPLIT_PLAYER.get();
    }

    public static boolean isInSmartAdd() {
        return Boolean.TRUE.equals(IN_SMART_ADD.get());
    }

    public static void setInSmartAdd(boolean value) {
        if (value) {
            IN_SMART_ADD.set(Boolean.TRUE);
        } else {
            IN_SMART_ADD.remove();
        }
    }

    public static boolean isInMemeXp() {
        return Boolean.TRUE.equals(IN_MEME_XP.get());
    }

    public static void setInMemeXp(boolean value) {
        if (value) {
            IN_MEME_XP.set(Boolean.TRUE);
        } else {
            IN_MEME_XP.remove();
        }
    }

    public static boolean isInMemeDrop() {
        return Boolean.TRUE.equals(IN_MEME_DROP.get());
    }

    public static void setInMemeDrop(boolean value) {
        if (value) {
            IN_MEME_DROP.set(Boolean.TRUE);
        } else {
            IN_MEME_DROP.remove();
        }
    }
}
