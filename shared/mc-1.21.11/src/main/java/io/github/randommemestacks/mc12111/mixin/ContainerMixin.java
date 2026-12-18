package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lifts the default Container.getMaxStackSize() limit (99) without @Overwrite,
 * preserving container subclasses and other stack-modifying mods cleanly.
 */
@Mixin(Container.class)
public interface ContainerMixin {
    @Inject(method = "getMaxStackSize()I", at = @At("RETURN"), cancellable = true, require = 0)
    private void rms$liftContainerMaxStack(CallbackInfoReturnable<Integer> cir) {
        if (!ConfigManager.get().enabled) {
            return;
        }
        int current = cir.getReturnValueI();
        if (current >= 64) {
            cir.setReturnValue(Math.max(current, ConfigManager.get().absoluteMaxStack));
        }
    }
}
