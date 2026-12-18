package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.ConfigManager;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Lifts the default Container.getMaxStackSize() limit (99) while preserving
 * all container subclasses that explicitly override getMaxStackSize() to 1 (e.g. Armor, Brewing, Jukebox).
 */
@Mixin(Container.class)
public interface ContainerMixin {
    /**
     * @author RandomMemeStacks
     * @reason Lift vanilla 99 container stack limit to configured absoluteMaxStack.
     */
    @Overwrite
    default int getMaxStackSize() {
        return Math.max(99, ConfigManager.get().absoluteMaxStack);
    }
}
