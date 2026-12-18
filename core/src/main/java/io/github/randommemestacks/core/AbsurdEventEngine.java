package io.github.randommemestacks.core;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Pure-Java decision engine for all fun / absurd meme-number easter eggs across the game:
 * milestone celebrations, meme combat crits, zero-lag single-entity meme drop jackpots,
 * meme XP bonuses, meme food calories, daily lucky numbers, and funny death scores.
 */
public final class AbsurdEventEngine {
    private static final double[] MEME_CRIT_DAMAGES = {6.7, 3.25, 11.4514, 23.3, 42.0, 67.0, 69.0};
    private static final int[] MEME_XP_BONUSES = {67, 114, 233, 325, 404, 520, 666, 777, 888, 1024};
    private static final int[] MEME_FOOD_CALORIES = {67, 233, 325, 520, 996, 2077, 114514};

    private AbsurdEventEngine() {
    }

    public static final class MemeCritRoll {
        public final float damage;
        public final String displayNumber;
        public final boolean oneShot;
        public final String labelZh;
        public final String labelEn;

        public MemeCritRoll(float damage, String displayNumber, boolean oneShot, String labelZh, String labelEn) {
            this.damage = damage;
            this.displayNumber = displayNumber;
            this.oneShot = oneShot;
            this.labelZh = labelZh;
            this.labelEn = labelEn;
        }
    }

    public static final class MemeDropRoll {
        public final int count;
        public final MemeNumberEntry entry;

        public MemeDropRoll(int count, MemeNumberEntry entry) {
            this.count = count;
            this.entry = entry;
        }
    }

    public static final class MemeFoodRoll {
        public final int calories;
        public final int extraNutrition;
        public final float extraSaturation;
        public final String messageZh;
        public final String messageEn;

        public MemeFoodRoll(int calories, int extraNutrition, float extraSaturation, String messageZh, String messageEn) {
            this.calories = calories;
            this.extraNutrition = extraNutrition;
            this.extraSaturation = extraSaturation;
            this.messageZh = messageZh;
            this.messageEn = messageEn;
        }
    }

    /**
     * Checks whether the stack's actual count just landed on an enabled meme number!
     */
    public static MemeNumberEntry checkStackCountMilestone(RandomStackConfig cfg, int newCount) {
        if (cfg == null || !cfg.enabled || !cfg.absurdFeatures.enabled || !cfg.absurdFeatures.enableMilestoneCelebrations) {
            return null;
        }
        if (newCount <= 1 || newCount == 64) {
            return null;
        }
        MemeNumberEntry entry = cfg.findEntryByValue(newCount);
        if (entry != null && entry.enabled) {
            return entry;
        }
        return null;
    }

    /**
     * Rolls an absurd meme combat crit when hitting an entity.
     */
    public static MemeCritRoll rollMemeCrit(RandomStackConfig cfg, boolean isBoss, Random random) {
        if (cfg == null || !cfg.enabled || !cfg.absurdFeatures.enabled) {
            return null;
        }
        if (isBoss && !cfg.absurdFeatures.memeCritAffectsBosses) {
            return null;
        }
        if (cfg.absurdFeatures.memeOneShotCritChance > 0.0
                && random.nextDouble() < cfg.absurdFeatures.memeOneShotCritChance) {
            return new MemeCritRoll(114514.0f, "114514", true, "究极恶臭一击", "ULTIMATE 114514 MEME BONK");
        }
        if (cfg.absurdFeatures.memeCritChance > 0.0
                && random.nextDouble() < cfg.absurdFeatures.memeCritChance) {
            double dmg = MEME_CRIT_DAMAGES[random.nextInt(MEME_CRIT_DAMAGES.length)];
            String disp = (dmg == Math.floor(dmg)) ? String.valueOf((int) dmg) : String.valueOf(dmg);
            String labelZh = dmg == 67.0 || dmg == 6.7 ? "Six Seven 暴击"
                    : dmg == 3.25 ? "325 精准玄学"
                    : dmg == 11.4514 ? "微醺恶臭打击"
                    : "无厘头梗数暴击";
            String labelEn = dmg == 67.0 || dmg == 6.7 ? "Six Seven Crit"
                    : dmg == 3.25 ? "325 Lucky Crit"
                    : dmg == 11.4514 ? "11.4514 Meme Strike"
                    : "Absurd Meme Crit";
            return new MemeCritRoll((float) dmg, disp, false, labelZh, labelEn);
        }
        return null;
    }

    /**
     * Rolls a zero-lag meme drop jackpot (single stacked drop with meme count <= memeDropMaxCount).
     */
    public static MemeDropRoll rollMemeDropJackpot(RandomStackConfig cfg, Random random) {
        if (cfg == null || !cfg.enabled || !cfg.absurdFeatures.enabled) {
            return null;
        }
        if (cfg.absurdFeatures.memeDropJackpotChance <= 0.0
                || random.nextDouble() >= cfg.absurdFeatures.memeDropJackpotChance) {
            return null;
        }
        int maxAllowed = Math.max(2, cfg.absurdFeatures.memeDropMaxCount);
        List<MemeNumberEntry> pool = new ArrayList<>();
        for (MemeNumberEntry e : cfg.memeNumbers) {
            if (e != null && e.enabled && e.value >= 2 && e.value <= maxAllowed && e.value != 64) {
                pool.add(e);
            }
        }
        if (pool.isEmpty()) {
            return new MemeDropRoll(Math.min(67, maxAllowed), cfg.findEntryByValue(67));
        }
        double totalWeight = 0.0;
        for (MemeNumberEntry e : pool) {
            totalWeight += Math.max(0.1, e.weight);
        }
        double cursor = random.nextDouble() * totalWeight;
        MemeNumberEntry chosen = pool.get(pool.size() - 1);
        for (MemeNumberEntry e : pool) {
            cursor -= Math.max(0.1, e.weight);
            if (cursor <= 0.0) {
                chosen = e;
                break;
            }
        }
        return new MemeDropRoll(chosen.value, chosen);
    }

    /**
     * Rolls a random meme XP bonus, or returns 0 if not triggered.
     */
    public static int rollMemeXpBonus(RandomStackConfig cfg, Random random) {
        if (cfg == null || !cfg.enabled || !cfg.absurdFeatures.enabled) {
            return 0;
        }
        if (cfg.absurdFeatures.memeXpBonusChance <= 0.0
                || random.nextDouble() >= cfg.absurdFeatures.memeXpBonusChance) {
            return 0;
        }
        return MEME_XP_BONUSES[random.nextInt(MEME_XP_BONUSES.length)];
    }

    /**
     * Rolls an absurd meme food calorie burst when finishing eating.
     */
    public static MemeFoodRoll rollMemeFoodBurst(RandomStackConfig cfg, Random random) {
        if (cfg == null || !cfg.enabled || !cfg.absurdFeatures.enabled) {
            return null;
        }
        if (cfg.absurdFeatures.memeFoodBurstChance <= 0.0
                || random.nextDouble() >= cfg.absurdFeatures.memeFoodBurstChance) {
            return null;
        }
        int cal = MEME_FOOD_CALORIES[random.nextInt(MEME_FOOD_CALORIES.length)];
        String zh = "🍔 离谱热量暴击！你刚刚摄入了 " + cal + " 大卡！";
        String en = "🍔 Absurd Calorie Crit! You just consumed " + cal + " kcal!";
        return new MemeFoodRoll(cal, 4, 4.0f, zh, en);
    }

    /**
     * Deterministic daily lucky meme number per player per calendar day!
     */
    public static MemeNumberEntry getDailyLuckyNumber(RandomStackConfig cfg, UUID playerUuid) {
        if (cfg == null || cfg.memeNumbers == null || cfg.memeNumbers.isEmpty()) {
            return new MemeNumberEntry(114514, 1.0, "恶臭之力", "114514", "", "", "SSR", "#FFD700", "stink");
        }
        List<MemeNumberEntry> enabled = new ArrayList<>();
        for (MemeNumberEntry e : cfg.memeNumbers) {
            if (e != null && e.enabled) {
                enabled.add(e);
            }
        }
        if (enabled.isEmpty()) {
            return cfg.memeNumbers.get(0);
        }
        long seed = LocalDate.now().toEpochDay() * 31L
                + (playerUuid != null ? playerUuid.getMostSignificantBits() ^ playerUuid.getLeastSignificantBits() : 114514L);
        Random r = new Random(seed);
        return enabled.get(r.nextInt(enabled.size()));
    }

    /**
     * Generates a funny death rating string using configured meme numbers.
     */
    public static String formatDeathMemeRating(RandomStackConfig cfg, boolean chinese, Random random) {
        int[] scores = {67, 325, 250, 404, 233, 666, 996, 114514};
        int score = scores[random.nextInt(scores.length)];
        int denom = score == 114514 ? 1919810 : 114514;
        if (chinese) {
            return "💀 本次生存离谱评分：" + score + " / " + denom + "（下次再接再厉！）";
        }
        return "💀 Absurd Survival Score: " + score + " / " + denom + " (Better luck next respawn!)";
    }
}
