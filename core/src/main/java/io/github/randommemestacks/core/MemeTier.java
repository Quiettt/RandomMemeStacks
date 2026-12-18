package io.github.randommemestacks.core;

import java.util.Locale;

/**
 * Rarity tier for rolled meme max-stack numbers.
 */
public enum MemeTier {
    N("N", 0, 0xFFFFFF, 0.0),
    R("R", 1, 0x55FFFF, 0.2),
    SR("SR", 2, 0xFFAA00, 0.5),
    SSR("SSR", 3, 0xFFD700, 1.0),
    UR("UR", 4, 0xFF3366, 1.8),
    WILD("WILD", 2, 0xCC88FF, 0.3);

    private final String code;
    private final int rank;
    private final int defaultColor;
    private final double luckSlope;

    MemeTier(String code, int rank, int defaultColor, double luckSlope) {
        this.code = code;
        this.rank = rank;
        this.defaultColor = defaultColor;
        this.luckSlope = luckSlope;
    }

    public String getCode() {
        return code;
    }

    public int getRank() {
        return rank;
    }

    public int getDefaultColor() {
        return defaultColor;
    }

    public double getLuckSlope() {
        return luckSlope;
    }

    public boolean isRare() {
        return this == SSR || this == UR;
    }

    public static MemeTier fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return N;
        }
        try {
            return MemeTier.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return N;
        }
    }
}
