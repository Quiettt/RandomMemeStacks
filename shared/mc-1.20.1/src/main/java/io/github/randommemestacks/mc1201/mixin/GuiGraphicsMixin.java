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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales and formats large stack counts (114514, 325, 67, 1.9M) cleanly inside 16x16 slots in MC 1.20.1
 * without @Redirect so it stays compatible with HUD/GUI mods (ImmediatelyFast, Sodium, EMI/JEI/REI, etc.).
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    @Final
    private PoseStack pose;

    @Shadow
    public abstract int drawString(Font font, String text, int x, int y, int color, boolean dropShadow);

    @Unique
    private StackCountFormatter.FormattedCount rms$pendingFormatted;

    @Inject(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At("HEAD"),
            require = 0
    )
    private void rms$prepareScaledCount(Font font, ItemStack stack, int slotX, int slotY, String countOverride, CallbackInfo ci) {
        this.rms$pendingFormatted = null;
        if (!ConfigManager.get().enabled || countOverride != null || stack == null || stack.getCount() <= 99) {
            return;
        }
        StackCountFormatter.FormattedCount formatted = StackCountFormatter.formatForSlot(
                stack.getCount(),
                ConfigManager.get().display
        );
        if (!formatted.text.isEmpty() && formatted.scale < 0.99f) {
            this.rms$pendingFormatted = formatted;
        }
    }

    @ModifyArg(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"
            ),
            index = 1,
            require = 0
    )
    private String rms$suppressVanillaCountText(String vanillaText) {
        return this.rms$pendingFormatted != null ? "" : vanillaText;
    }

    @Inject(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I",
                    shift = At.Shift.AFTER
            ),
            require = 0
    )
    private void rms$drawScaledCount(Font font, ItemStack stack, int slotX, int slotY, String countOverride, CallbackInfo ci) {
        StackCountFormatter.FormattedCount formatted = this.rms$pendingFormatted;
        if (formatted == null) {
            return;
        }
        this.rms$pendingFormatted = null;
        this.pose.pushPose();
        this.pose.translate(slotX + 17.0f, slotY + 17.0f, 0.0f);
        this.pose.scale(formatted.scale, formatted.scale, 1.0f);
        this.drawString(font, formatted.text, -font.width(formatted.text), -8, 0xFFFFFF, true);
        this.pose.popPose();
    }

    @Inject(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At("RETURN"),
            require = 0
    )
    private void rms$cleanupScaledCount(Font font, ItemStack stack, int slotX, int slotY, String countOverride, CallbackInfo ci) {
        this.rms$pendingFormatted = null;
    }
}
