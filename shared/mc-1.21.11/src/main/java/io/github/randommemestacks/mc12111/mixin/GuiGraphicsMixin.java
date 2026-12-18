package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.StackCountFormatter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales and formats large stack counts (114514, 325, 67, 1.9M) cleanly inside 16x16 slots in MC 1.21.6–1.21.11.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    public abstract Matrix3x2fStack pose();

    @Shadow
    public abstract void drawString(Font font, String text, int x, int y, int color, boolean dropShadow);

    @Inject(method = "renderItemCount", at = @At("HEAD"), cancellable = true, require = 0)
    private void rms$renderScaledItemCount(Font font, ItemStack stack, int x, int y, String countOverride, CallbackInfo ci) {
        if (!ConfigManager.get().enabled || countOverride != null || stack == null || stack.getCount() <= 99) {
            return;
        }
        StackCountFormatter.FormattedCount formatted = StackCountFormatter.formatForSlot(
                stack.getCount(),
                ConfigManager.get().display
        );
        if (formatted.text.isEmpty() || formatted.scale >= 0.99f) {
            return;
        }
        Matrix3x2fStack pose = this.pose();
        pose.pushMatrix();
        pose.translate(x + 17.0f, y + 17.0f);
        pose.scale(formatted.scale, formatted.scale);
        this.drawString(font, formatted.text, -font.width(formatted.text), -8, 0xFFFFFFFF, true);
        pose.popMatrix();
        ci.cancel();
    }
}
