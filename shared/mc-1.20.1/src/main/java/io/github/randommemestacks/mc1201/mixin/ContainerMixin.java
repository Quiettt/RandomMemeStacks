package io.github.randommemestacks.mc1201.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Container.class)
public interface ContainerMixin {
    /**
     * @author RandomMemeStacks
     * @reason Lift vanilla 64 container stack limit in 1.20.1 while keeping single-item containers at 1.
     */
    @Overwrite
    default int getMaxStackSize() {
        return Math.max(64, ConfigManager.get().absoluteMaxStack);
    }
}
