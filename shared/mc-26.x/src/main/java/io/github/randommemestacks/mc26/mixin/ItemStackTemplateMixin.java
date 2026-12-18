package io.github.randommemestacks.mc26.mixin;

import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Widens ItemStackTemplate count codec from 99 to 1,000,000,000 in MC 26.4+.
 */
@Mixin(ItemStackTemplate.class)
public abstract class ItemStackTemplateMixin {
    @ModifyConstant(method = "lambda$static$0", constant = @Constant(intValue = 99), require = 0)
    private static int rms$widenTemplateCountCodec(int vanillaMax) {
        return 1_000_000_000;
    }
}
