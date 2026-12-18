package io.github.randommemestacks.core;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Shared command mutations and query formatting used by /randomstack (/rms) across all MC versions.
 */
public final class ConfigCommandLogic {
    private ConfigCommandLogic() {
    }

    public static String addOrUpdateMemeNumber(int value, double weight, String label, String tierCode) {
        RandomStackConfig cfg = ConfigManager.get();
        int clamped = StackCapRoller.clampCap(cfg, value);
        double safeWeight = Math.max(0.01, weight);
        MemeTier tier = MemeTier.fromString(tierCode);
        String hex = String.format("#%06X", tier.getDefaultColor());

        MemeNumberEntry existing = cfg.findEntryByValue(clamped);
        if (existing != null) {
            existing.weight = safeWeight;
            existing.labelZh = label;
            existing.labelEn = label;
            existing.tier = tier.getCode();
            existing.enabled = true;
            ConfigManager.save();
            return "已更新梗数 " + clamped + " [" + label + "] (权重=" + safeWeight + ", 稀有度=" + tier.getCode() + ")";
        }

        MemeNumberEntry added = new MemeNumberEntry(
                clamped,
                safeWeight,
                label,
                label,
                "玩家自定义添加的专属梗数！",
                "Custom meme stack number added in-game!",
                tier.getCode(),
                hex,
                "none"
        );
        cfg.memeNumbers.add(added);
        ConfigManager.save();
        return "已新增梗数 " + clamped + " [" + label + "] (权重=" + safeWeight + ", 稀有度=" + tier.getCode() + ") 并写入配置文件！";
    }

    public static String removeMemeNumber(int value) {
        RandomStackConfig cfg = ConfigManager.get();
        Iterator<MemeNumberEntry> it = cfg.memeNumbers.iterator();
        while (it.hasNext()) {
            MemeNumberEntry e = it.next();
            if (e != null && e.value == value) {
                it.remove();
                ConfigManager.save();
                return "已从随机池移除数字 " + value + " 并保存配置。";
            }
        }
        return "未在随机池中找到数字 " + value + "。";
    }

    public static String setRollChance(double chance) {
        RandomStackConfig cfg = ConfigManager.get();
        cfg.probabilities.rollChance = Math.max(0.0, Math.min(1.0, chance));
        ConfigManager.save();
        return String.format(Locale.US, "已将随机堆叠触发总概率设置为 %.1f%%", cfg.probabilities.rollChance * 100.0);
    }

    public static String setCapLockDuration(int seconds) {
        RandomStackConfig cfg = ConfigManager.get();
        cfg.inventory.capLockDurationSeconds = Math.max(0, seconds);
        cfg.inventory.lockCapPerItemForDuration = true;
        ConfigManager.save();
        if (cfg.inventory.capLockDurationSeconds == 0) {
            return "已将单种物品堆叠锁定时长设置为 0 秒（本次会话内固定不变，直到 /rms rotate 或 /rms reroll）！";
        }
        return "已将单种物品堆叠锁定时长设置为 " + cfg.inventory.capLockDurationSeconds + " 秒（"
                + ItemCapLockManager.formatDuration(cfg.inventory.capLockDurationSeconds, true) + "）！";
    }

    public static String rotateAllItemCaps() {
        int cleared = ItemCapLockManager.rotateAll();
        return "已重置 " + cleared + " 种物品的堆叠锁定计时器！下次拾取或点击物品时将重新抽取新的随机上限。";
    }

    public static String setTierMultiplier(String tierCode, double multiplier) {
        RandomStackConfig cfg = ConfigManager.get();
        MemeTier tier = MemeTier.fromString(tierCode);
        double safe = Math.max(0.0, multiplier);
        cfg.probabilities.tierWeightMultipliers.put(tier.getCode(), safe);
        ConfigManager.save();
        return String.format(Locale.US, "已将稀有度 [%s] 权重倍率设置为 %.2fx", tier.getCode(), safe);
    }

    public static String toggleFeature(String featureName) {
        RandomStackConfig cfg = ConfigManager.get();
        String key = featureName == null ? "" : featureName.trim().toLowerCase(Locale.ROOT);
        boolean newState;
        String desc;
        switch (key) {
            case "master":
            case "enabled":
                cfg.enabled = !cfg.enabled;
                newState = cfg.enabled;
                desc = "模组总开关";
                break;
            case "wild":
            case "wildrandom":
                cfg.probabilities.enableWildRandom = !cfg.probabilities.enableWildRandom;
                newState = cfg.probabilities.enableWildRandom;
                desc = "纯随机混沌数字模式";
                break;
            case "lock":
            case "itemlock":
            case "timedlock":
                cfg.inventory.lockCapPerItemForDuration = !cfg.inventory.lockCapPerItemForDuration;
                newState = cfg.inventory.lockCapPerItemForDuration;
                desc = "同种物品定时统一堆叠上限";
                break;
            case "split":
            case "rerollonsplit":
                cfg.inventory.rerollOnSplit = !cfg.inventory.rerollOnSplit;
                newState = cfg.inventory.rerollOnSplit;
                desc = "右键拆分重随上限";
                break;
            case "crosscapmerge":
                cfg.inventory.allowCrossCapManualMerge = !cfg.inventory.allowCrossCapManualMerge;
                newState = cfg.inventory.allowCrossCapManualMerge;
                desc = "允许手动合并不同上限物品";
                break;
            case "unstackable":
            case "unstackables":
                cfg.itemFilter.affectUnstackable = !cfg.itemFilter.affectUnstackable;
                newState = cfg.itemFilter.affectUnstackable;
                desc = "允许不可堆叠物品(剑/镐/图腾)随机堆叠";
                break;
            case "absurd":
                cfg.absurdFeatures.enabled = !cfg.absurdFeatures.enabled;
                newState = cfg.absurdFeatures.enabled;
                desc = "无厘头彩蛋总开关";
                break;
            case "milestone":
                cfg.absurdFeatures.enableMilestoneCelebrations = !cfg.absurdFeatures.enableMilestoneCelebrations;
                newState = cfg.absurdFeatures.enableMilestoneCelebrations;
                desc = "梗数里程碑庆祝彩蛋";
                break;
            case "crit":
            case "memecrit":
                cfg.absurdFeatures.memeCritChance = cfg.absurdFeatures.memeCritChance > 0.0 ? 0.0 : 0.08;
                newState = cfg.absurdFeatures.memeCritChance > 0.0;
                desc = "无厘头梗数伤害暴击";
                break;
            case "drop":
            case "memedrop":
                cfg.absurdFeatures.memeDropJackpotChance = cfg.absurdFeatures.memeDropJackpotChance > 0.0 ? 0.0 : 0.03;
                newState = cfg.absurdFeatures.memeDropJackpotChance > 0.0;
                desc = "玄学挖掘梗数爆率";
                break;
            case "xp":
            case "memexp":
                cfg.absurdFeatures.memeXpBonusChance = cfg.absurdFeatures.memeXpBonusChance > 0.0 ? 0.0 : 0.12;
                newState = cfg.absurdFeatures.memeXpBonusChance > 0.0;
                desc = "玄学经验球彩蛋";
                break;
            default:
                return "未知开关名: " + featureName + "。可用项: master, lock, wild, split, crosscapmerge, unstackables, absurd, milestone, crit, drop, xp";
        }
        ConfigManager.save();
        return desc + " 已" + (newState ? "开启 (ON)" : "关闭 (OFF)") + "！";
    }

    public static List<StackCapRoller.ProbabilityRow> getFormattedPool(double luck) {
        return StackCapRoller.computeProbabilityTable(ConfigManager.get(), luck);
    }
}
