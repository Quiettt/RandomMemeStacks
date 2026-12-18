package io.github.randommemestacks.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Full user-editable JSON configuration for Random Meme Stacks.
 * Saved to config/random_meme_stacks.json and hot-reloadable via /randomstack reload.
 */
public class RandomStackConfig {
    public String _readme = "Random Meme Stacks 配置文件 - 可直接编辑数字列表、权重概率与各种无厘头彩蛋，游戏内输入 /randomstack reload (或 /rms reload) 即可热重载！";
    public String _configVersion = "1.1.0";

    public boolean enabled = true;
    public int absoluteMinStack = 1;
    public int absoluteMaxStack = 10_000_000;

    public ProbabilitySettings probabilities = new ProbabilitySettings();
    public InventorySettings inventory = new InventorySettings();
    public ItemFilterSettings itemFilter = new ItemFilterSettings();
    public DisplaySettings display = new DisplaySettings();
    public AbsurdFeaturesSettings absurdFeatures = new AbsurdFeaturesSettings();
    public List<MemeNumberEntry> memeNumbers = createDefaultMemeNumbers();

    public static class ProbabilitySettings {
        public String _hint = "rollChance=触发随机堆叠上限的总概率(0~1)；tierWeightMultipliers 可一键调高/调低各稀有度出货率；wildRandom 可按概率生成区间内任意纯随机数字";
        public double rollChance = 1.0;
        public double globalCapMultiplier = 1.0;
        public boolean usePlayerLuck = true;
        public double luckInfluence = 0.25;
        public int pityRollsForRare = 15;
        public boolean enableWildRandom = true;
        public double wildRandomChance = 0.15;
        public int wildRandomMin = 2;
        public int wildRandomMax = 114514;
        /** Supported values: "LOG_UNIFORM" (great spread across 2..6 digits) or "UNIFORM" */
        public String wildDistribution = "LOG_UNIFORM";
        public Map<String, Double> tierWeightMultipliers = createDefaultTierMultipliers();

        private static Map<String, Double> createDefaultTierMultipliers() {
            Map<String, Double> map = new LinkedHashMap<>();
            map.put("N", 1.0);
            map.put("R", 1.0);
            map.put("SR", 1.0);
            map.put("SSR", 1.0);
            map.put("UR", 1.0);
            return map;
        }
    }

    public static class InventorySettings {
        public String _hint = "默认开启按物品定时锁定：同一种物品在 capLockDurationSeconds 秒内保持同一随机堆叠上限，不会在物品栏分裂成多个不同上限；不同物品各自拥有独立随机上限，到期后自动刷新。设为 0 表示本次会话内固定不变。";
        public boolean lockCapPerItemForDuration = true;
        public int capLockDurationSeconds = 600;
        public boolean syncInventoryStacksToActiveCap = true;
        public boolean allowDifferentCapsInSameInventory = false;
        public boolean smartMergeOnPickup = true;
        public double pickupNewCapRollChance = 0.0;
        public boolean rerollOnSplit = false;
        public double rerollOnSplitChance = 0.0;
        public boolean rerollOnCraft = true;
        public boolean rerollOnLoot = true;
        public boolean rerollOnCreativeOrGive = true;
        public boolean allowCrossCapManualMerge = true;
        public boolean preserveCapOnDrop = true;
    }

    public static class ItemFilterSettings {
        public String _hint = "支持精确物品ID与通配符 * (例如 minecraft:*shulker_box)；将 affectUnstackable 设为 true 可让剑/稿/图腾也能堆叠到 114514！";
        public boolean affectStackable64 = true;
        public boolean affectStackable16 = true;
        public boolean affectUnstackable = false;
        public boolean whitelistOnly = false;
        public List<String> whitelist = new ArrayList<>();
        public List<String> blacklist = createDefaultBlacklist();
        public Map<String, ItemOverride> perItemOverrides = new LinkedHashMap<>();

        private static List<String> createDefaultBlacklist() {
            List<String> list = new ArrayList<>();
            list.add("minecraft:*shulker_box");
            list.add("minecraft:bundle");
            list.add("minecraft:*_bundle");
            return list;
        }
    }

    public static class ItemOverride {
        public boolean enabled = true;
        /** If > 0, pins this item to a fixed cap instead of rolling. */
        public int fixedCap = 0;
        /** Multiplier applied on top of rolled cap for this item. */
        public double capMultiplier = 1.0;
        /** Optional restricted list of allowed meme values for this item. */
        public List<Integer> allowedValues = new ArrayList<>();
    }

    public static class DisplaySettings {
        public String _hint = "countDisplayMode 支持 AUTO_SCALE(自动缩放到格子内完整显示114514)、ABBREVIATE(缩写如114.5k)、VANILLA；language 支持 auto/zh_cn/en_us";
        public String countDisplayMode = "AUTO_SCALE";
        public int abbreviateAbove = 999_999;
        public boolean showTooltip = true;
        public boolean showLockTimerInTooltip = true;
        public boolean showFlavorInTooltip = true;
        public boolean showProgressBarInTooltip = true;
        public boolean announceRareRolls = true;
        public String language = "auto";
    }

    public static class AbsurdFeaturesSettings {
        public String _hint = "各种好玩又无厘头的数字彩蛋！每一项都可以单独开关或调节触发概率";
        public boolean enabled = true;
        public boolean enableMilestoneCelebrations = true;
        public boolean enableMilestoneBuffs = true;
        public double memeDropJackpotChance = 0.03;
        public int memeDropMaxCount = 325;
        public double memeCritChance = 0.08;
        public double memeOneShotCritChance = 0.002;
        public boolean memeCritAffectsBosses = false;
        public double memeXpBonusChance = 0.12;
        public double memeFoodBurstChance = 0.10;
        public boolean enableJoinLuckyNumber = true;
        public boolean enableDeathMemeRating = true;
    }

    public static List<MemeNumberEntry> createDefaultMemeNumbers() {
        List<MemeNumberEntry> list = new ArrayList<>();
        // === User's signature headline meme numbers (high visibility & tuned weights) ===
        list.add(new MemeNumberEntry(114514, 14.0, "恶臭之力", "The Stinky Number", "哼哼啊啊啊啊啊！这堆叠有味道", "A deeply fragrant stack capacity", "SSR", "#FFD700", "stink"));
        list.add(new MemeNumberEntry(67, 26.0, "Six Seven / 67梗", "Six Seven", "6~7~ 莫名其妙就被洗脑了", "Six-seveeeen!", "SR", "#55FFFF", "sixseven"));
        list.add(new MemeNumberEntry(325, 22.0, "325玄学常数", "325 Lucky Constant", "神秘数字 325 正在注视着你的背包", "The mysterious 325 smiles upon you", "SR", "#55FF55", "325"));

        // === Curated Chinese & Global Internet / Gaming / Geek Meme Numbers ===
        list.add(new MemeNumberEntry(64, 12.0, "原版老实人", "Vanilla Classic", "在一群离谱数字里显得格外格格不入", "Suspiciously normal in this mod", "N", "#FFFFFF", "none"));
        list.add(new MemeNumberEntry(42, 14.0, "宇宙终极答案", "Answer to Everything", "生命、宇宙以及任何堆叠的终极答案", "Life, the Universe, and Stacking", "R", "#55CCFF", "cosmic"));
        list.add(new MemeNumberEntry(69, 14.0, "Nice", "Nice", "懂得都懂，微笑就完事了", "Nice.", "R", "#FF77CC", "nice"));
        list.add(new MemeNumberEntry(99, 10.0, "1.21原版天花板", "Almost 100", "差一点就凑整，专治强迫症", "Just one shy of perfection", "N", "#CCCCCC", "none"));
        list.add(new MemeNumberEntry(100, 10.0, "百分百纯度", "100% Pure", "考试满分，堆叠满分", "Full marks!", "N", "#FFFFFF", "none"));
        list.add(new MemeNumberEntry(128, 12.0, "双倍原版", "Double Stack", "一组不够？那就来两组！", "Twice the vanilla comfort", "N", "#88FF88", "none"));
        list.add(new MemeNumberEntry(233, 18.0, "23333大笑", "233 LOL", "哈哈哈这个物品栏笑死我了", "Laughter echoes through your hotbar", "R", "#FFFF55", "laugh"));
        list.add(new MemeNumberEntry(250, 14.0, "二百五", "250 Goofball", "你背包里这格有点不太聪明的亚子", "Certified goofy stack slot", "R", "#FF6666", "goof"));
        list.add(new MemeNumberEntry(256, 12.0, "一字节溢出", "1 Byte Cap", "8位无符号整数的尊严", "An 8-bit classic", "R", "#66FFFF", "geek"));
        list.add(new MemeNumberEntry(404, 16.0, "Not Found", "404 Not Found", "警告：该物品的堆叠上限未找到", "Error 404: Stack Limit Not Found", "SR", "#FF5555", "404"));
        list.add(new MemeNumberEntry(420, 13.0, "灵魂飘逸", "Blaze It", "松弛感拉满的神秘堆叠", "Extremely chill inventory vibes", "R", "#55FF77", "chill"));
        list.add(new MemeNumberEntry(512, 10.0, "半K内存", "Half KB", "程序员看了直呼舒适", "Clean power of two", "R", "#66DDFF", "geek"));
        list.add(new MemeNumberEntry(520, 15.0, "我爱你", "520 Love", "这组方块正在对你疯狂表白", "This stack loves you", "SR", "#FF88BB", "love"));
        list.add(new MemeNumberEntry(666, 16.0, "老铁666", "Triple Sixes", "这波操作简直 666 啊老铁", "Absolute pro gamer stack", "SR", "#FFAA00", "jackpot"));
        list.add(new MemeNumberEntry(777, 15.0, "头奖 Jackpot", "Lucky 777", "叮叮叮！背包老虎机中大奖了！", "DING DING DING! Jackpot!", "SR", "#FFD700", "jackpot"));
        list.add(new MemeNumberEntry(888, 15.0, "发发发暴富", "Triple Eight", "恭喜发财，方块拿来！", "Maximum prosperity stack", "SR", "#FFCC00", "jackpot"));
        list.add(new MemeNumberEntry(996, 14.0, "福报加班", "996 Grind", "早九晚九一周六天，挖矿也是福报", "Work 9-9-6 mining cobblestone", "SR", "#CC2222", "996"));
        list.add(new MemeNumberEntry(999, 10.0, "差一破千", "999 Limit", "RPG伤害上限既视感", "Classic JRPG damage cap", "SR", "#FFEE55", "none"));
        list.add(new MemeNumberEntry(1024, 14.0, "程序员节 / 1KB", "1024 Programmer Day", "写 Bug 与修 Bug 之间的完美平衡", "1 KiB of pure block storage", "SR", "#00FF88", "geek"));
        list.add(new MemeNumberEntry(1314, 11.0, "一生一世", "1314 Forever", "和这组泥土绑定一生一世", "Bound together forever", "SR", "#FF99DD", "love"));
        list.add(new MemeNumberEntry(1337, 12.0, "Leet 黑客", "1337 Hacker", "黑客帝国指定专用物品栏", "Elite haxor stack limit", "SR", "#33FF55", "geek"));
        list.add(new MemeNumberEntry(2077, 10.0, "赛博朋克", "Cyberpunk 2077", "醒醒武士，我们还有一背包方块要烧", "Wake up samurai, we have blocks to stack", "SSR", "#FCE300", "cyber"));
        list.add(new MemeNumberEntry(2333, 11.0, "哈哈哈停不下来", "2333 HAHAHA", "笑声已经溢出屏幕了", "Uncontrollable laughter", "SR", "#FFFF44", "laugh"));
        list.add(new MemeNumberEntry(4399, 10.0, "童年小游戏", "4399 Nostalgia", "双人森林冰火人 DNA 动了", "Childhood flash-game energy", "SSR", "#FF8800", "nostalgia"));
        list.add(new MemeNumberEntry(6480, 9.0, "一单648", "Whale 6480", "氪金大佬的钞能力堆叠", "Maximum gacha whale energy", "SSR", "#FFD700", "jackpot"));
        list.add(new MemeNumberEntry(8848, 9.0, "珠峰钛金", "Everest 8848", "钛金物品栏，成功人士的选择", "Peak altitude stacking", "SSR", "#FFAA22", "peak"));
        list.add(new MemeNumberEntry(9001, 9.0, "战斗力破九千", "IT'S OVER 9000!", "战力探测器当场炸裂！", "Scouter shattered instantly!", "SSR", "#FF6600", "over9000"));
        list.add(new MemeNumberEntry(10086, 8.0, "移动客服", "10086 Hotline", "您好，您的话费（方块）余额充足", "Customer service is on the line", "SSR", "#33AAFF", "phone"));
        list.add(new MemeNumberEntry(31415, 8.0, "圆周率派 π", "Pi 31415", "无限不循环的离谱堆叠美学", "Irrationally awesome stack cap", "SSR", "#CC88FF", "cosmic"));
        list.add(new MemeNumberEntry(65535, 8.0, "16位满溢", "UINT16 MAX", "再多一个就要整数回绕啦！", "Maximum 16-bit unsigned glory", "SSR", "#00FFFF", "geek"));
        list.add(new MemeNumberEntry(999999, 4.0, "百万差一", "999,999 Tease", "就差 1 个到一百万，气不气？", "One away from a million!", "UR", "#FF00FF", "jackpot"));
        list.add(new MemeNumberEntry(1919810, 4.0, "究极恶臭", "Ultimate 1919810", "传说级上限！全服都能闻到的史诗神抽", "Mythic-tier ultimate meme stack!", "UR", "#FF3366", "stink"));
        return list;
    }

    public void sanitize() {
        if (absoluteMinStack < 1) {
            absoluteMinStack = 1;
        }
        if (absoluteMaxStack < absoluteMinStack) {
            absoluteMaxStack = Math.max(absoluteMinStack, 10_000_000);
        }
        if (absoluteMaxStack > 1_000_000_000) {
            absoluteMaxStack = 1_000_000_000;
        }
        if (probabilities == null) {
            probabilities = new ProbabilitySettings();
        }
        probabilities.rollChance = clamp01(probabilities.rollChance);
        probabilities.wildRandomChance = clamp01(probabilities.wildRandomChance);
        if (probabilities.globalCapMultiplier <= 0.0) {
            probabilities.globalCapMultiplier = 1.0;
        }
        if (probabilities.wildRandomMin < 1) {
            probabilities.wildRandomMin = 1;
        }
        if (probabilities.wildRandomMax < probabilities.wildRandomMin) {
            probabilities.wildRandomMax = Math.max(probabilities.wildRandomMin, 114514);
        }
        if (probabilities.tierWeightMultipliers == null) {
            probabilities.tierWeightMultipliers = new ProbabilitySettings().tierWeightMultipliers;
        }
        if (inventory == null) {
            inventory = new InventorySettings();
        }
        // One-time migration from 1.0.0 -> 1.1.0: switch to unified timed per-item cap locking by default
        if (_configVersion == null || "1.0.0".equals(_configVersion)) {
            inventory.lockCapPerItemForDuration = true;
            if (inventory.capLockDurationSeconds <= 0) {
                inventory.capLockDurationSeconds = 600;
            }
            inventory.syncInventoryStacksToActiveCap = true;
            inventory.allowDifferentCapsInSameInventory = false;
            inventory.pickupNewCapRollChance = 0.0;
            inventory.rerollOnSplit = false;
            inventory.rerollOnSplitChance = 0.0;
            inventory.allowCrossCapManualMerge = true;
            inventory._hint = new InventorySettings()._hint;
            _configVersion = "1.1.0";
        }
        if (inventory.capLockDurationSeconds < 0) {
            inventory.capLockDurationSeconds = 0;
        }
        inventory.pickupNewCapRollChance = clamp01(inventory.pickupNewCapRollChance);
        inventory.rerollOnSplitChance = clamp01(inventory.rerollOnSplitChance);
        if (itemFilter == null) {
            itemFilter = new ItemFilterSettings();
        }
        if (itemFilter.whitelist == null) {
            itemFilter.whitelist = new ArrayList<>();
        }
        if (itemFilter.blacklist == null) {
            itemFilter.blacklist = new ArrayList<>();
        }
        if (itemFilter.perItemOverrides == null) {
            itemFilter.perItemOverrides = new LinkedHashMap<>();
        }
        if (display == null) {
            display = new DisplaySettings();
        }
        if (absurdFeatures == null) {
            absurdFeatures = new AbsurdFeaturesSettings();
        }
        absurdFeatures.memeDropJackpotChance = clamp01(absurdFeatures.memeDropJackpotChance);
        absurdFeatures.memeCritChance = clamp01(absurdFeatures.memeCritChance);
        absurdFeatures.memeOneShotCritChance = clamp01(absurdFeatures.memeOneShotCritChance);
        absurdFeatures.memeXpBonusChance = clamp01(absurdFeatures.memeXpBonusChance);
        absurdFeatures.memeFoodBurstChance = clamp01(absurdFeatures.memeFoodBurstChance);
        if (absurdFeatures.memeDropMaxCount < 1) {
            absurdFeatures.memeDropMaxCount = 325;
        }
        if (memeNumbers == null || memeNumbers.isEmpty()) {
            memeNumbers = createDefaultMemeNumbers();
        }
    }

    private static double clamp01(double v) {
        if (Double.isNaN(v)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, v));
    }

    public MemeNumberEntry findEntryByValue(int value) {
        if (memeNumbers == null) {
            return null;
        }
        for (MemeNumberEntry entry : memeNumbers) {
            if (entry != null && entry.value == value) {
                return entry;
            }
        }
        return null;
    }
}
