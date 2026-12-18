package io.github.randommemestacks.core;

/**
 * One configurable entry in the meme max-stack pool.
 */
public class MemeNumberEntry {
    public int value = 64;
    public double weight = 10.0;
    public String labelZh = "原版经典";
    public String labelEn = "Vanilla Classic";
    public String flavorZh = "朴实无华的堆叠上限";
    public String flavorEn = "A humble classic stack cap";
    public String tier = "N";
    public String color = "#FFFFFF";
    public boolean enabled = true;
    public String effectTag = "none";

    public MemeNumberEntry() {
    }

    public MemeNumberEntry(
            int value,
            double weight,
            String labelZh,
            String labelEn,
            String flavorZh,
            String flavorEn,
            String tier,
            String color,
            String effectTag
    ) {
        this.value = value;
        this.weight = weight;
        this.labelZh = labelZh;
        this.labelEn = labelEn;
        this.flavorZh = flavorZh;
        this.flavorEn = flavorEn;
        this.tier = tier;
        this.color = color;
        this.enabled = true;
        this.effectTag = effectTag;
    }

    public MemeTier parsedTier() {
        return MemeTier.fromString(tier);
    }

    public int parsedColorRgb() {
        if (color == null || color.isBlank()) {
            return parsedTier().getDefaultColor();
        }
        String clean = color.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        } else if (clean.startsWith("0x") || clean.startsWith("0X")) {
            clean = clean.substring(2);
        }
        try {
            return Integer.parseInt(clean, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return parsedTier().getDefaultColor();
        }
    }

    public String getLabel(boolean chinese) {
        if (chinese && labelZh != null && !labelZh.isBlank()) {
            return labelZh;
        }
        if (labelEn != null && !labelEn.isBlank()) {
            return labelEn;
        }
        return labelZh != null ? labelZh : String.valueOf(value);
    }

    public String getFlavor(boolean chinese) {
        if (chinese && flavorZh != null && !flavorZh.isBlank()) {
            return flavorZh;
        }
        if (flavorEn != null && !flavorEn.isBlank()) {
            return flavorEn;
        }
        return flavorZh != null ? flavorZh : "";
    }
}
