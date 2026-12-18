package io.github.randommemestacks.mc1211.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
