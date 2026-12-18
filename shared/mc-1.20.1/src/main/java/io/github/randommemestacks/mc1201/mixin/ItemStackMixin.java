package io.github.randommemestacks.mc1201.mixin;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.RandomStackConfig;
import io.github.randommemestacks.mc1201.MemeStackHelper;
import io.github.randommemestacks.mc1201.SplitContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * MC 1.20.1 ItemStack mixin:
 * - Returns per-stack rolled max stack size from NBT
 * - Bypasses vanilla signed byte (127) count cap on NBT save/load using int tag "rms_count"
 * - Hooks craft/split rolling and appends colored meme tooltips
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    private int count;

    @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
    private void rms$getPerStackMaxSize(CallbackInfoReturnable<Integer> cir) {
        if (!ConfigManager.get().enabled) {
            return;
        }
        int stored = MemeStackHelper.getStoredCapOrZero((ItemStack) (Object) this);
        if (stored > 0) {
            cir.setReturnValue(stored);
        }
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void rms$saveBigCount(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (this.count > 127) {
            tag.putByte("Count", (byte) 127);
            tag.putInt(MemeStackHelper.KEY_BIG_COUNT, this.count);
        }
    }

    @Inject(method = "<init>(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"))
    private void rms$loadBigCount(CompoundTag tag, CallbackInfo ci) {
        if (tag != null && tag.contains(MemeStackHelper.KEY_BIG_COUNT)) {
            int big = tag.getInt(MemeStackHelper.KEY_BIG_COUNT);
            if (big > 0) {
                this.count = big;
            }
        }
    }

    @Inject(method = "onCraftedBy", at = @At("TAIL"))
    private void rms$rollOnCrafted(Level level, Player player, int amount, CallbackInfo ci) {
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled || !cfg.inventory.rerollOnCraft || player == null || level.isClientSide) {
            return;
        }
        ItemStack self = (ItemStack) (Object) this;
        if (!self.isEmpty() && (cfg.inventory.lockCapPerItemForDuration || !MemeStackHelper.isRolled(self))) {
            MemeStackHelper.ensureRolled(self, player);
        }
    }

    @Inject(method = "split", at = @At("RETURN"))
    private void rms$maybeRerollOnPlayerSplit(int amount, CallbackInfoReturnable<ItemStack> cir) {
        Player splitter = SplitContext.currentSplitPlayer();
        if (splitter == null || splitter.level().isClientSide) {
            return;
        }
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled) {
            return;
        }
        ItemStack splitHalf = cir.getReturnValue();
        if (splitHalf == null || splitHalf.isEmpty()) {
            return;
        }
        if (cfg.inventory.lockCapPerItemForDuration) {
            MemeStackHelper.ensureRolled(splitHalf, splitter);
            return;
        }
        if (!cfg.inventory.allowDifferentCapsInSameInventory || !cfg.inventory.rerollOnSplit) {
            return;
        }
        if (ThreadLocalRandom.current().nextDouble() < cfg.inventory.rerollOnSplitChance) {
            MemeStackHelper.rollAndApply(splitHalf, splitter, false);
        }
    }

    @Inject(method = "getTooltipLines", at = @At("RETURN"), require = 0)
    private void rms$appendMemeTooltip(Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> cir) {
        List<Component> lines = cir.getReturnValue();
        if (lines != null) {
            try {
                MemeStackHelper.appendTooltip((ItemStack) (Object) this, lines);
            } catch (UnsupportedOperationException ignored) {
            }
        }
    }
}
