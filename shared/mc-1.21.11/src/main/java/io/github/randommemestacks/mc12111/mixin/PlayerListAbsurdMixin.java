package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.AbsurdEventEngine;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.MemeNumberEntry;
import io.github.randommemestacks.core.RandomStackConfig;
import io.github.randommemestacks.core.StackCountFormatter;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Greets players on world join with their deterministic Daily Lucky Meme Stack Number!
 */
@Mixin(PlayerList.class)
public abstract class PlayerListAbsurdMixin {
    @Inject(method = "placeNewPlayer", at = @At("TAIL"), require = 0)
    private void rms$greetWithDailyLuckyNumber(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled || !cfg.absurdFeatures.enabled || !cfg.absurdFeatures.enableJoinLuckyNumber || player == null) {
            return;
        }
        MemeNumberEntry lucky = AbsurdEventEngine.getDailyLuckyNumber(cfg, player.getUUID());
        boolean zh = MemeStackHelper.isChineseLanguage();
        String text = zh
                ? "🎲 [随机梗数堆叠] 今日幸运堆叠数: " + StackCountFormatter.formatWithCommas(lucky.value)
                + " [" + lucky.getLabel(true) + "] (" + lucky.tier + ") — 输入 /rms help 查看指令"
                : "🎲 [Random Meme Stacks] Today's Lucky Stack Number: " + StackCountFormatter.formatWithCommas(lucky.value)
                + " [" + lucky.getLabel(false) + "] (" + lucky.tier + ") — Use /rms help";
        player.sendSystemMessage(Component.literal(text).withStyle(Style.EMPTY.withColor(lucky.parsedColorRgb())));
    }
}
