package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures any slot with a vanilla 64 or 99 cap can hold stacks up to their rolled cap (e.g. 114514),
 * without breaking single-item restricted slots (limit <= 1).
 */
@Mixin(Slot.class)
public abstract class SlotMixin {
    @Shadow
    public abstract int getMaxStackSize();

    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true, require = 0)
    private void rms$respectStackCap(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!ConfigManager.get().enabled || stack == null || stack.isEmpty()) {
            return;
        }
        int slotCap = this.getMaxStackSize();
        if (slotCap <= 1) {
            return;
        }
        int stackCap = stack.getMaxStackSize();
        int current = cir.getReturnValueI();
        if ((slotCap == 64 || slotCap == 99) && stackCap > current) {
            cir.setReturnValue(stackCap);
        }
    }
}
