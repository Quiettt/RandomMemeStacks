package io.github.randommemestacks.mc1201.mixin;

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
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Scales and formats large stack counts (114514, 325, 67, 1.9M) cleanly inside 16x16 slots in MC 1.20.1
 * while preserving vanilla durability bar & cooldown rendering.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    @Final
    private PoseStack pose;

    @Shadow
    public abstract int drawString(Font font, String text, int x, int y, int color, boolean dropShadow);

    @Redirect(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"
            )
    )
    private int rms$renderScaledCount(
            GuiGraphics graphics,
            Font font,
            String vanillaText,
            int vanillaX,
            int vanillaY,
            int color,
            boolean shadow,
            Font origFont,
            ItemStack stack,
            int slotX,
            int slotY,
            String countOverride
    ) {
        if (!ConfigManager.get().enabled || countOverride != null || stack == null || stack.getCount() <= 99) {
            return graphics.drawString(font, vanillaText, vanillaX, vanillaY, color, shadow);
        }
        StackCountFormatter.FormattedCount formatted = StackCountFormatter.formatForSlot(
                stack.getCount(),
                ConfigManager.get().display
        );
        if (formatted.text.isEmpty() || formatted.scale >= 0.99f) {
            return graphics.drawString(font, vanillaText, vanillaX, vanillaY, color, shadow);
        }
        this.pose.pushPose();
        this.pose.translate(slotX + 17.0f, slotY + 17.0f, 0.0f);
        this.pose.scale(formatted.scale, formatted.scale, 1.0f);
        int res = graphics.drawString(font, formatted.text, -font.width(formatted.text), -8, color, shadow);
        this.pose.popPose();
        return res;
    }
}
