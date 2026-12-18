package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.AbsurdEventEngine;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.RandomStackConfig;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Displays a hilarious meme survival score (e.g. 67 / 114514) on player death!
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerAbsurdMixin {
    @Inject(method = "die", at = @At("TAIL"), require = 0)
    private void rms$sendMemeDeathScore(DamageSource source, CallbackInfo ci) {
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled || !cfg.absurdFeatures.enabled || !cfg.absurdFeatures.enableDeathMemeRating) {
            return;
        }
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.connection == null) {
            return;
        }
        boolean zh = MemeStackHelper.isChineseLanguage();
        String msg = AbsurdEventEngine.formatDeathMemeRating(cfg, zh, ThreadLocalRandom.current());
        player.sendSystemMessage(Component.literal(msg).withStyle(ChatFormatting.YELLOW));
    }
}
