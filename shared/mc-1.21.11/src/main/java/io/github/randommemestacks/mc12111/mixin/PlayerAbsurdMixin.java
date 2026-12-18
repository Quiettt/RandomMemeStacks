package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.AbsurdEventEngine;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import io.github.randommemestacks.mc12111.SplitContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Adds absurd meme XP bonus bursts (+67, +114, +233, +325, +666...) when gaining XP!
 */
@Mixin(Player.class)
public abstract class PlayerAbsurdMixin {
    @Inject(method = "giveExperiencePoints", at = @At("TAIL"), require = 0)
    private void rms$maybeMemeXpBonus(int amount, CallbackInfo ci) {
        if (amount <= 0 || SplitContext.isInMemeXp()) {
            return;
        }
        Player self = (Player) (Object) this;
        if (!(self instanceof ServerPlayer serverPlayer) || serverPlayer.connection == null) {
            return;
        }
        int bonus = AbsurdEventEngine.rollMemeXpBonus(ConfigManager.get(), ThreadLocalRandom.current());
        if (bonus <= 0) {
            return;
        }
        SplitContext.setInMemeXp(true);
        try {
            serverPlayer.giveExperiencePoints(bonus);
            boolean zh = MemeStackHelper.isChineseLanguage();
            serverPlayer.displayClientMessage(Component.literal(
                    zh ? "✨ 玄学经验暴击！额外获得 +" + bonus + " 点梗数经验！"
                            : "✨ Absurd XP Bonus! Gained +" + bonus + " extra meme XP!"
            ).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), true);
        } finally {
            SplitContext.setInMemeXp(false);
        }
    }
}
