package io.github.randommemestacks.mc12111.mixin;

import com.mojang.serialization.DataResult;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.RandomStackConfig;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import io.github.randommemestacks.mc12111.SplitContext;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Widens ItemStack count serialization above 99, allows stackable tools when configured,
 * hooks split/craft rolling, and appends colorful meme-stack tooltips.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @ModifyArg(
            method = { "lambda$static$1", "lambda$static$2", "lambda$static$3", "method_57371" },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ExtraCodecs;intRange(II)Lcom/mojang/serialization/Codec;"),
            index = 1,
            require = 0
    )
    private static int rms$widenCountCodec(int currentMax) {
        return Math.max(currentMax, 1_000_000_000);
    }

    @Inject(method = "validateComponents", at = @At("RETURN"), cancellable = true, require = 0)
    private static void rms$allowStackableToolsWhenEnabled(DataComponentMap components, CallbackInfoReturnable<DataResult<?>> cir) {
        RandomStackConfig cfg = ConfigManager.get();
        if (cfg.enabled && cfg.itemFilter.affectUnstackable) {
            DataResult<?> result = cir.getReturnValue();
            if (result != null && result.isError()) {
                cir.setReturnValue(DataResult.success(com.mojang.datafixers.util.Unit.INSTANCE));
            }
        }
    }

    @Inject(method = "onCraftedBy", at = @At("TAIL"))
    private void rms$rollOnCrafted(Player player, int amount, CallbackInfo ci) {
        RandomStackConfig cfg = ConfigManager.get();
        if (!cfg.enabled || !cfg.inventory.rerollOnCraft || player == null || player.level().isClientSide()) {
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
        if (splitter == null || splitter.level().isClientSide()) {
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
    private void rms$appendMemeTooltip(
            Item.TooltipContext context,
            Player player,
            TooltipFlag flag,
            CallbackInfoReturnable<List<Component>> cir
    ) {
        List<Component> lines = cir.getReturnValue();
        if (lines != null) {
            try {
                MemeStackHelper.appendTooltip((ItemStack) (Object) this, lines);
            } catch (UnsupportedOperationException ignored) {
            }
        }
    }
}
