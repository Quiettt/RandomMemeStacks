package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import io.github.randommemestacks.mc12111.SplitContext;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts player inventory pickups and slot placements so newly arriving items
 * roll random max stack caps and allow multiple different caps in the same inventory!
 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow
    @Final
    public Player player;

    @Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void rms$smartMultiCapAdd(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot != -1 || SplitContext.isInSmartAdd()) {
            return;
        }
        if (!ConfigManager.get().enabled || stack == null || stack.isEmpty() || this.player == null || this.player.level().isClientSide()) {
            return;
        }
        SplitContext.setInSmartAdd(true);
        try {
            boolean handled = MemeStackHelper.handleSmartInventoryAdd((Inventory) (Object) this, stack);
            if (handled) {
                cir.setReturnValue(true);
            }
        } finally {
            SplitContext.setInSmartAdd(false);
        }
    }

    @Inject(method = "setItem", at = @At("HEAD"))
    private void rms$rollOnInventorySet(int slot, ItemStack stack, CallbackInfo ci) {
        if (SplitContext.isInSmartAdd() || stack == null || stack.isEmpty() || this.player == null || this.player.level().isClientSide()) {
            return;
        }
        if (!ConfigManager.get().enabled || !ConfigManager.get().inventory.rerollOnCreativeOrGive) {
            return;
        }
        if (ConfigManager.get().inventory.lockCapPerItemForDuration || !MemeStackHelper.isRolled(stack)) {
            MemeStackHelper.ensureRolled(stack, this.player);
        }
    }
}
