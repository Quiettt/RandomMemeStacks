package io.github.randommemestacks.mc1201.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Container.class)
public interface ContainerMixin {
    /**
     * @author RandomMemeStacks
     * @reason Forge 1.20.1 uses Mixin 0.8.5 which does not support interface injectors;
     *         lift vanilla 64 container limit when enabled while keeping single-item containers at 1.
     */
    @Overwrite
    default int getMaxStackSize() {
        return ConfigManager.get().enabled ? Math.max(64, ConfigManager.get().absoluteMaxStack) : 64;
    }
}
