package io.github.randommemestacks.mc12111.mixin;

import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Widens vanilla DataComponents.MAX_STACK_SIZE codec range from 1..99 to 1..1,000,000,000
 * so rolled caps like 114514, 325, and 1919810 serialize cleanly to world saves and packets.
 */
@Mixin(DataComponents.class)
public abstract class DataComponentsMixin {
    @ModifyConstant(method = { "lambda$static$1", "method_58570" }, constant = @Constant(intValue = 99), require = 0)
    private static int rms$widenMaxStackComponentCodec(int vanillaMax) {
        return 1_000_000_000;
    }
}
