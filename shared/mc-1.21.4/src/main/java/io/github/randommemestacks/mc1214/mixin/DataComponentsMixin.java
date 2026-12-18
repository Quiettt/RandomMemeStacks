package io.github.randommemestacks.mc1214.mixin;

import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(DataComponents.class)
public abstract class DataComponentsMixin {
    @ModifyConstant(method = { "lambda$static$1", "method_58570" }, constant = @Constant(intValue = 99), require = 0)
    private static int rms$widenMaxStackComponentCodec(int vanillaMax) {
        return 1_000_000_000;
    }
}
