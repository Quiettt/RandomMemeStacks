package io.github.randommemestacks.core;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats large stack counts (like 114514, 67, 325, 1919810) cleanly for 16x16 inventory slots
 * and rich tooltips.
 */
public final class StackCountFormatter {
    private static final DecimalFormat ONE_DEC = new DecimalFormat("0.#");

    private StackCountFormatter() {
    }

    public static final class FormattedCount {
        public final String text;
        public final float scale;

        public FormattedCount(String text, float scale) {
            this.text = text;
            this.scale = scale;
        }
    }

    public static FormattedCount formatForSlot(int count, RandomStackConfig.DisplaySettings display) {
        if (count <= 1) {
            return new FormattedCount("", 1.0f);
        }
        String mode = display != null && display.countDisplayMode != null
                ? display.countDisplayMode.trim().toUpperCase(Locale.ROOT)
                : "AUTO_SCALE";
        int abbreviateAbove = display != null ? display.abbreviateAbove : 999_999;

        if ("VANILLA".equals(mode)) {
            return new FormattedCount(String.valueOf(count), 1.0f);
        }

        String text;
        if ("ABBREVIATE".equals(mode) && count >= 1_000) {
            text = abbreviate(count);
        } else if (count > abbreviateAbove) {
            text = abbreviate(count);
        } else {
            text = String.valueOf(count);
        }

        float scale = computeScaleForLength(text.length());
        return new FormattedCount(text, scale);
    }

    public static String abbreviate(int count) {
        if (count >= 1_000_000_000) {
            return ONE_DEC.format(count / 1_000_000_000.0) + "B";
        }
        if (count >= 1_000_000) {
            return ONE_DEC.format(count / 1_000_000.0) + "M";
        }
        if (count >= 10_000) {
            return ONE_DEC.format(count / 1_000.0) + "k";
        }
        if (count >= 1_000) {
            return ONE_DEC.format(count / 1_000.0) + "k";
        }
        return String.valueOf(count);
    }

    public static float computeScaleForLength(int charLen) {
        if (charLen <= 2) {
            return 1.0f;
        }
        if (charLen == 3) {
            return 0.84f;
        }
        if (charLen == 4) {
            return 0.68f;
        }
        if (charLen == 5) {
            return 0.56f;
        }
        if (charLen == 6) {
            return 0.48f;
        }
        return 0.42f;
    }

    public static String formatWithCommas(int number) {
        return NumberFormat.getIntegerInstance(Locale.US).format(number);
    }

    public static String buildProgressBar(int current, int max, int segments) {
        if (max <= 0) {
            return "";
        }
        double ratio = Math.max(0.0, Math.min(1.0, (double) current / (double) max));
        int filled = (int) Math.round(ratio * segments);
        StringBuilder sb = new StringBuilder(segments + 12);
        sb.append('[');
        for (int i = 0; i < segments; i++) {
            sb.append(i < filled ? '█' : '░');
        }
        sb.append("] ");
        double pct = ratio * 100.0;
        if (pct < 0.1 && current > 0) {
            sb.append("<0.1%");
        } else {
            sb.append(String.format(Locale.US, "%.1f%%", pct));
        }
        return sb.toString();
    }
}
