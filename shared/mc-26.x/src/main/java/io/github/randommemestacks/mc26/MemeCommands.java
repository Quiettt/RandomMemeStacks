package io.github.randommemestacks.mc26;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.randommemestacks.core.ConfigCommandLogic;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.ItemCapLockManager;
import io.github.randommemestacks.core.RandomStackConfig;
import io.github.randommemestacks.core.StackCapRoller;
import io.github.randommemestacks.core.StackCountFormatter;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Shared Brigadier command suite (/randomstack and /rms) for MC 26.x.
 */
public final class MemeCommands {
    private MemeCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(buildRoot("randomstack"));
        dispatcher.register(buildRoot("rms"));
    }

    private static Predicate<CommandSourceStack> requireAdmin() {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<Integer> intArg(int min, int max) {
        try {
            Class<?> cls = Class.forName("net.minecraft.commands.arguments.IntegerArgument");
            return (ArgumentType<Integer>) cls.getMethod("integer", int.class, int.class).invoke(null, min, max);
        } catch (ReflectiveOperationException ignored) {
            return IntegerArgumentType.integer(min, max);
        }
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<Double> doubleArg(double min, double max) {
        try {
            Class<?> cls = Class.forName("net.minecraft.commands.arguments.DoubleArgument");
            return (ArgumentType<Double>) cls.getMethod("doubleArg", double.class, double.class).invoke(null, min, max);
        } catch (ReflectiveOperationException ignored) {
            return DoubleArgumentType.doubleArg(min, max);
        }
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<String> wordArg() {
        try {
            Class<?> cls = Class.forName("net.minecraft.commands.arguments.StringArgument");
            return (ArgumentType<String>) cls.getMethod("word").invoke(null);
        } catch (ReflectiveOperationException ignored) {
            return StringArgumentType.word();
        }
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<String> greedyStringArg() {
        try {
            Class<?> cls = Class.forName("net.minecraft.commands.arguments.StringArgument");
            return (ArgumentType<String>) cls.getMethod("greedyString").invoke(null);
        } catch (ReflectiveOperationException ignored) {
            return StringArgumentType.greedyString();
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildRoot(String rootName) {
        return Commands.literal(rootName)
                .executes(ctx -> sendHelp(ctx.getSource()))
                .then(Commands.literal("help").executes(ctx -> sendHelp(ctx.getSource())))
                .then(Commands.literal("info").executes(ctx -> showHeldInfo(ctx.getSource())))
                .then(Commands.literal("list").executes(ctx -> listPool(ctx.getSource())))
                .then(Commands.literal("reroll")
                        .executes(ctx -> rerollHeld(ctx.getSource())))
                .then(Commands.literal("set")
                        .requires(requireAdmin())
                        .then(Commands.argument("cap", intArg(1, 100_000_000))
                                .executes(ctx -> setHeldCap(ctx.getSource(), ctx.getArgument("cap", Integer.class)))))
                .then(Commands.literal("fill")
                        .requires(requireAdmin())
                        .executes(ctx -> fillHeld(ctx.getSource())))
                .then(Commands.literal("test")
                        .requires(requireAdmin())
                        .executes(ctx -> spawnMultiCapTest(ctx.getSource())))
                .then(Commands.literal("reload")
                        .requires(requireAdmin())
                        .executes(ctx -> {
                            ConfigManager.reload();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "✅ 已热重载 Random Meme Stacks 配置文件！当前共有 "
                                            + ConfigManager.get().memeNumbers.size() + " 个梗数。"
                            ).withStyle(ChatFormatting.GREEN), true);
                            return 1;
                        }))
                .then(Commands.literal("add")
                        .requires(requireAdmin())
                        .then(Commands.argument("value", intArg(1, 100_000_000))
                                .then(Commands.argument("weight", doubleArg(0.01, 100000.0))
                                        .then(Commands.argument("tier", wordArg())
                                                .then(Commands.argument("label", greedyStringArg())
                                                        .executes(ctx -> {
                                                            String msg = ConfigCommandLogic.addOrUpdateMemeNumber(
                                                                    ctx.getArgument("value", Integer.class),
                                                                    ctx.getArgument("weight", Double.class),
                                                                    ctx.getArgument("label", String.class),
                                                                    ctx.getArgument("tier", String.class)
                                                            );
                                                            ctx.getSource().sendSuccess(() -> Component.literal("✅ " + msg).withStyle(ChatFormatting.GOLD), true);
                                                            return 1;
                                                        }))))))
                .then(Commands.literal("remove")
                        .requires(requireAdmin())
                        .then(Commands.argument("value", intArg(1, 100_000_000))
                                .executes(ctx -> {
                                    String msg = ConfigCommandLogic.removeMemeNumber(ctx.getArgument("value", Integer.class));
                                    ctx.getSource().sendSuccess(() -> Component.literal("🗑 " + msg).withStyle(ChatFormatting.YELLOW), true);
                                    return 1;
                                })))
                .then(Commands.literal("chance")
                        .requires(requireAdmin())
                        .then(Commands.argument("probability", doubleArg(0.0, 1.0))
                                .executes(ctx -> {
                                    String msg = ConfigCommandLogic.setRollChance(ctx.getArgument("probability", Double.class));
                                    ctx.getSource().sendSuccess(() -> Component.literal("🎯 " + msg).withStyle(ChatFormatting.AQUA), true);
                                    return 1;
                                })))
                .then(Commands.literal("tier")
                        .requires(requireAdmin())
                        .then(Commands.argument("tier", wordArg())
                                .then(Commands.argument("multiplier", doubleArg(0.0, 1000.0))
                                        .executes(ctx -> {
                                            String msg = ConfigCommandLogic.setTierMultiplier(
                                                    ctx.getArgument("tier", String.class),
                                                    ctx.getArgument("multiplier", Double.class)
                                            );
                                            ctx.getSource().sendSuccess(() -> Component.literal("⚖ " + msg).withStyle(ChatFormatting.AQUA), true);
                                            return 1;
                                        }))))
                .then(Commands.literal("toggle")
                        .requires(requireAdmin())
                        .then(Commands.argument("feature", wordArg())
                                .executes(ctx -> {
                                    String msg = ConfigCommandLogic.toggleFeature(ctx.getArgument("feature", String.class));
                                    ctx.getSource().sendSuccess(() -> Component.literal("⚙ " + msg).withStyle(ChatFormatting.LIGHT_PURPLE), true);
                                    return 1;
                                })))
                .then(Commands.literal("duration")
                        .requires(requireAdmin())
                        .then(Commands.argument("seconds", intArg(0, 86400))
                                .executes(ctx -> {
                                    String msg = ConfigCommandLogic.setCapLockDuration(ctx.getArgument("seconds", Integer.class));
                                    ctx.getSource().sendSuccess(() -> Component.literal("⏳ " + msg).withStyle(ChatFormatting.AQUA), true);
                                    return 1;
                                })))
                .then(Commands.literal("rotate")
                        .requires(requireAdmin())
                        .executes(ctx -> {
                            String msg = ConfigCommandLogic.rotateAllItemCaps();
                            ServerPlayer player = ctx.getSource().getPlayer();
                            if (player != null) {
                                MemeStackHelper.syncEntireInventory(player.getInventory(), player);
                            }
                            ctx.getSource().sendSuccess(() -> Component.literal("🔄 " + msg).withStyle(ChatFormatting.GOLD), true);
                            return 1;
                        }));
    }

    private static int sendHelp(CommandSourceStack src) {
        src.sendSuccess(() -> Component.literal("=== 🎲 Random Meme Stacks 指令指南 (/rms) ===").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        src.sendSuccess(() -> Component.literal("/rms info - 查看手持物品的当前随机堆叠上限、梗标签与锁定剩余时间").withStyle(ChatFormatting.YELLOW), false);
        src.sendSuccess(() -> Component.literal("/rms reroll - 重新抽卡！刷新该物品类型的统一堆叠上限并重置锁定计时").withStyle(ChatFormatting.YELLOW), false);
        src.sendSuccess(() -> Component.literal("/rms list - 查看所有梗数及其当前实时出货概率(%)").withStyle(ChatFormatting.YELLOW), false);
        src.sendSuccess(() -> Component.literal("/rms duration <秒> / rotate - 设置单种物品上限锁定时长(0=本次会话不变)或立即轮换").withStyle(ChatFormatting.AQUA), false);
        src.sendSuccess(() -> Component.literal("/rms test - 一键向背包发放 5 种不同上限(114514/67/325/随机)的测试物品").withStyle(ChatFormatting.AQUA), false);
        src.sendSuccess(() -> Component.literal("/rms set <数字> / fill - 锁定手持物品上限或直接填满整组").withStyle(ChatFormatting.AQUA), false);
        src.sendSuccess(() -> Component.literal("/rms add <数字> <权重> <N|R|SR|SSR|UR> <标签> - 在线添加新梗数").withStyle(ChatFormatting.GREEN), false);
        src.sendSuccess(() -> Component.literal("/rms remove <数字> | chance <0~1> | tier <稀有度> <倍率> | toggle <功能> | reload").withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int showHeldInfo(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("该指令需要玩家执行。"));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            src.sendFailure(Component.literal("请先在主手拿一个物品！"));
            return 0;
        }
        int cap = MemeStackHelper.getRolledCap(held);
        StackCapRoller.RollResult desc = StackCapRoller.describeValue(ConfigManager.get(), cap, MemeStackHelper.isWildRoll(held), !MemeStackHelper.isRolled(held));
        String timerSuffix = "";
        if (ConfigManager.get().inventory.lockCapPerItemForDuration) {
            ItemCapLockManager.ActiveItemCap active = ItemCapLockManager.peekActive(MemeStackHelper.getItemId(held));
            if (active != null) {
                long rem = active.remainingSeconds(System.currentTimeMillis());
                timerSuffix = " | 锁定: " + ItemCapLockManager.formatDuration(rem, true);
            }
        }
        final String suffix = timerSuffix;
        src.sendSuccess(() -> Component.literal(
                "📦 物品: " + held.getHoverName().getString()
                        + " | 数量: " + StackCountFormatter.formatWithCommas(held.getCount())
                        + " / " + StackCountFormatter.formatWithCommas(cap)
                        + " [" + desc.getLabel(true) + " | " + desc.tier.getCode() + "]" + suffix
        ).withStyle(Style.EMPTY.withColor(desc.colorRgb)), false);
        return 1;
    }

    private static int rerollHeld(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("该指令需要玩家执行。"));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            src.sendFailure(Component.literal("请先在主手拿一个物品！"));
            return 0;
        }
        StackCapRoller.RollResult res = MemeStackHelper.rollAndApply(held, player, true);
        if (res != null) {
            if (!ConfigManager.get().inventory.lockCapPerItemForDuration && held.getCount() > res.maxStack) {
                held.setCount(res.maxStack);
            }
            src.sendSuccess(() -> Component.literal(
                    "🎰 抽卡成功！新的堆叠上限: " + StackCountFormatter.formatWithCommas(res.maxStack)
                            + " [" + res.getLabel(true) + "] (" + res.tier.getCode() + ")"
            ).withStyle(Style.EMPTY.withColor(res.colorRgb).withBold(true)), false);
        }
        return 1;
    }

    private static int setHeldCap(CommandSourceStack src, int cap) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("该指令需要玩家执行。"));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            src.sendFailure(Component.literal("请先在主手拿一个物品！"));
            return 0;
        }
        int applied = MemeStackHelper.setAndLockItemCap(held, player, cap);
        src.sendSuccess(() -> Component.literal(
                "⚡ 已将 " + held.getHoverName().getString() + " 的最高堆叠数设置为 " + StackCountFormatter.formatWithCommas(applied)
        ).withStyle(ChatFormatting.GOLD), false);
        return 1;
    }

    private static int fillHeld(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("该指令需要玩家执行。"));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            src.sendFailure(Component.literal("请先在主手拿一个物品！"));
            return 0;
        }
        if (!MemeStackHelper.isRolled(held)) {
            MemeStackHelper.ensureRolled(held, player);
        }
        int cap = held.getMaxStackSize();
        held.setCount(cap);
        MemeStackHelper.checkAndCelebrateMilestone(player, held);
        src.sendSuccess(() -> Component.literal(
                "🔥 已将手持物品直接填满至 " + StackCountFormatter.formatWithCommas(cap) + " 个！"
        ).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int spawnMultiCapTest(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("该指令需要玩家执行。"));
            return 0;
        }
        if (ConfigManager.get().inventory.lockCapPerItemForDuration) {
            ItemStack[] fixedItems = {
                    new ItemStack(Items.COBBLESTONE, 114514),
                    new ItemStack(Items.DIRT, 67),
                    new ItemStack(Items.OAK_PLANKS, 325)
            };
            int[] demoCaps = {114514, 67, 325};
            for (int i = 0; i < fixedItems.length; i++) {
                MemeStackHelper.setAndLockItemCap(fixedItems[i], player, demoCaps[i]);
                player.getInventory().add(fixedItems[i]);
            }
            ItemStack[] randomItems = {new ItemStack(Items.STONE, 16), new ItemStack(Items.SAND, 16)};
            for (ItemStack s : randomItems) {
                MemeStackHelper.rollAndApply(s, player, false);
                player.getInventory().add(s);
            }
            src.sendSuccess(() -> Component.literal(
                    "🎉 已发放 5 种不同堆叠上限的测试物品（圆石=114514、泥土=67、橡木板=325，以及石头/沙子各随机上限）！"
            ).withStyle(ChatFormatting.GOLD), false);
            return 1;
        }
        ItemStack template = player.getMainHandItem().isEmpty() ? new ItemStack(Items.COBBLESTONE) : player.getMainHandItem().copyWithCount(1);
        int[] demoCaps = {114514, 67, 325};
        int[] demoCounts = {114514, 67, 325};
        for (int i = 0; i < demoCaps.length; i++) {
            ItemStack s = template.copyWithCount(demoCounts[i]);
            MemeStackHelper.applyExactCap(s, demoCaps[i], false);
            player.getInventory().add(s);
        }
        for (int i = 0; i < 2; i++) {
            ItemStack s = template.copyWithCount(16);
            MemeStackHelper.rollAndApply(s, player, false);
            player.getInventory().add(s);
        }
        src.sendSuccess(() -> Component.literal(
                "🎉 已在你的物品栏中生成 5 组不同堆叠上限的 " + template.getHoverName().getString()
                        + "（包含 114514、67、325 以及 2 组随机抽卡上限）！"
        ).withStyle(ChatFormatting.GOLD), false);
        return 1;
    }

    private static int listPool(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        double luck = player != null ? player.getLuck() : 0.0;
        RandomStackConfig cfg = ConfigManager.get();
        List<StackCapRoller.ProbabilityRow> rows = ConfigCommandLogic.getFormattedPool(luck);
        src.sendSuccess(() -> Component.literal(
                String.format(Locale.US, "=== 🎲 梗数概率表 (共 %d 项 | 总触发 %.0f%% | 纯随机 %.0f%%) ===",
                        rows.size(),
                        cfg.probabilities.rollChance * 100.0,
                        cfg.probabilities.enableWildRandom ? cfg.probabilities.wildRandomChance * 100.0 : 0.0)
        ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        int shown = 0;
        for (StackCapRoller.ProbabilityRow row : rows) {
            if (shown++ >= 20) {
                src.sendSuccess(() -> Component.literal("... 更多条目请查看 config/random_meme_stacks.json").withStyle(ChatFormatting.GRAY), false);
                break;
            }
            src.sendSuccess(() -> Component.literal(
                    String.format(Locale.US, "  %s [%s] (%s) — 权重 %.1f → %.2f%%",
                            StackCountFormatter.formatWithCommas(row.entry.value),
                            row.entry.getLabel(true),
                            row.entry.tier,
                            row.effectiveWeight,
                            row.probabilityPercent)
            ).withStyle(Style.EMPTY.withColor(row.entry.parsedColorRgb())), false);
        }
        return 1;
    }
}
