package io.github.randommemestacks.mc1214.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.StackCountFormatter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales and formats large stack counts (114514, 325, 67, 1.9M) cleanly inside 16x16 slots in MC 1.21.2–1.21.4.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    @Final
    private PoseStack pose;

    @Shadow
    public abstract int drawString(Font font, String text, int x, int y, int color, boolean dropShadow);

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
        this.pose.pushPose();
        this.pose.translate(x + 17.0f, y + 17.0f, 200.0f);
        this.pose.scale(formatted.scale, formatted.scale, 1.0f);
        this.drawString(font, formatted.text, -font.width(formatted.text), -8, 0xFFFFFF, true);
        this.pose.popPose();
        ci.cancel();
    }
}
