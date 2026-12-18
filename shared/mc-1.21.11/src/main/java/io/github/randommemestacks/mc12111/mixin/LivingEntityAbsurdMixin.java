package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.AbsurdEventEngine;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Adds two delightfully absurd meme-number easter eggs on LivingEntity:
 * 1) Meme Combat Crits (6.7 / 3.25 / 11.4514 / 67 / ultra-rare 114514 bonk)
 * 2) Absurd Food Calorie Bursts when eating!
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityAbsurdMixin {
    @Shadow
    public abstract ItemStack getUseItem();

    @Shadow
    public abstract float getMaxHealth();

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float rms$maybeTriggerMemeCrit(float originalAmount, ServerLevel level, DamageSource source) {
        if (originalAmount <= 0.0f || source == null) {
            return originalAmount;
        }
        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker.connection == null) {
            return originalAmount;
        }
        LivingEntity target = (LivingEntity) (Object) this;
        if (target == attacker) {
            return originalAmount;
        }
        boolean isBoss = this.getMaxHealth() >= 150.0f;
        AbsurdEventEngine.MemeCritRoll crit = AbsurdEventEngine.rollMemeCrit(
                ConfigManager.get(),
                isBoss,
                ThreadLocalRandom.current()
        );
        if (crit == null) {
            return originalAmount;
        }
        boolean zh = MemeStackHelper.isChineseLanguage();
        String label = zh ? crit.labelZh : crit.labelEn;
        Component msg = Component.literal(
                zh
                        ? "💥 [" + label + "] 你对 " + target.getDisplayName().getString() + " 打出了 " + crit.displayNumber + " 点梗数伤害！"
                        : "💥 [" + label + "] Dealt " + crit.displayNumber + " meme damage to " + target.getDisplayName().getString() + "!"
        ).withStyle(crit.oneShot ? ChatFormatting.GOLD : ChatFormatting.YELLOW, ChatFormatting.BOLD);
        attacker.displayClientMessage(msg, true);
        level.playSound(
                null,
                target.getX(),
                target.getY(),
                target.getZ(),
                crit.oneShot ? SoundEvents.PLAYER_LEVELUP : SoundEvents.FIREWORK_ROCKET_TWINKLE,
                SoundSource.PLAYERS,
                0.8f,
                crit.oneShot ? 0.8f : 1.4f
        );
        return crit.damage;
    }

    @Inject(method = "completeUsingItem", at = @At("HEAD"), require = 0)
    private void rms$maybeTriggerMemeFoodBurst(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayer player) || player.connection == null) {
            return;
        }
        ItemStack useItem = this.getUseItem();
        if (useItem == null || useItem.isEmpty() || !useItem.has(DataComponents.FOOD)) {
            return;
        }
        AbsurdEventEngine.MemeFoodRoll food = AbsurdEventEngine.rollMemeFoodBurst(
                ConfigManager.get(),
                ThreadLocalRandom.current()
        );
        if (food == null) {
            return;
        }
        player.getFoodData().eat(food.extraNutrition, food.extraSaturation);
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 0, false, true));
        boolean zh = MemeStackHelper.isChineseLanguage();
        player.displayClientMessage(Component.literal(zh ? food.messageZh : food.messageEn)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }
}
