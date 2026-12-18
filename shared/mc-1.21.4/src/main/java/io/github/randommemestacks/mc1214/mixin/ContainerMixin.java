package io.github.randommemestacks.mc1214.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Container.class)
public interface ContainerMixin {
    /**
     * @author RandomMemeStacks
     * @reason Lift vanilla 99 container stack cap to configured absoluteMaxStack.
     */
    @Overwrite
    default int getMaxStackSize() {
        return Math.max(99, ConfigManager.get().absoluteMaxStack);
    }
}
