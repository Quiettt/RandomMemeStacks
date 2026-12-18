package io.github.randommemestacks.mc1211.mixin;

import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(DataComponents.class)
public abstract class DataComponentsMixin {
    @ModifyArg(
            method = { "lambda$static$1", "method_58570" },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ExtraCodecs;intRange(II)Lcom/mojang/serialization/Codec;"),
            index = 1,
            require = 0
    )
    private static int rms$widenMaxStackComponentCodec(int currentMax) {
        return Math.max(currentMax, 1_000_000_000);
    }
}
