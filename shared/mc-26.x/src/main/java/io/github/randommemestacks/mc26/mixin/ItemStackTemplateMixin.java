package io.github.randommemestacks.mc26.mixin;

import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Widens ItemStackTemplate count codec from 99 to 1,000,000,000 in MC 26.x
 * via @ModifyArg (chainable and conflict-free with @ModifyConstant mods).
 */
@Mixin(ItemStackTemplate.class)
public abstract class ItemStackTemplateMixin {
    @ModifyArg(
            method = "lambda$static$0",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ExtraCodecs;intRange(II)Lcom/mojang/serialization/Codec;"),
            index = 1,
            require = 0
    )
    private static int rms$widenTemplateCountCodec(int currentMax) {
        return Math.max(currentMax, 1_000_000_000);
    }
}
