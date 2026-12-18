package io.github.randommemestacks.mc26.mixin;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc26.MemeStackHelper;
import io.github.randommemestacks.mc26.SplitContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tracks right-click stack splitting (for optional split-reroll of max stack cap)
 * and supports optional cross-cap manual merging when configured.
 */
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Shadow
    public abstract ItemStack getCarried();

    @Shadow
    public abstract Slot getSlot(int index);

    @Inject(method = "doClick", at = @At("HEAD"))
    private void rms$enterClick(int slotIndex, int button, ContainerInput input, Player player, CallbackInfo ci) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        if (input == ContainerInput.PICKUP && button == 1) {
            SplitContext.enterSplit(player);
        }
        if (ConfigManager.get().enabled && slotIndex >= 0) {
            try {
                Slot slot = this.getSlot(slotIndex);
                if (slot != null) {
                    if (ConfigManager.get().inventory.lockCapPerItemForDuration) {
                        ItemStack carried = this.getCarried();
                        if (!carried.isEmpty()) {
                            MemeStackHelper.ensureRolled(carried, player);
                        }
                        if (slot.hasItem() && slot.mayPickup(player)) {
                            MemeStackHelper.ensureRolled(slot.getItem(), player);
                        }
                    } else if (ConfigManager.get().inventory.allowCrossCapManualMerge
                            && input == ContainerInput.PICKUP
                            && button == 0) {
                        ItemStack carried = this.getCarried();
                        if (!carried.isEmpty() && slot.mayPlace(carried)) {
                            ItemStack target = slot.getItem();
                            if (!target.isEmpty()
                                    && !ItemStack.isSameItemSameComponents(carried, target)
                                    && MemeStackHelper.isSameBaseItemIgnoringRms(carried, target)
                                    && target.getCount() < target.getMaxStackSize()) {
                                MemeStackHelper.copyCapMetadata(target, carried);
                            }
                        }
                    }
                }
            } catch (IndexOutOfBoundsException ignored) {
            }
        }
    }

    @Inject(method = "doClick", at = @At("RETURN"))
    private void rms$exitClick(int slotIndex, int button, ContainerInput input, Player player, CallbackInfo ci) {
        SplitContext.exitSplit();
        if (player != null && !player.level().isClientSide() && slotIndex >= 0) {
            try {
                Slot slot = this.getSlot(slotIndex);
                if (slot != null && slot.hasItem()) {
                    ItemStack stack = slot.getItem();
                    if (ConfigManager.get().inventory.lockCapPerItemForDuration
                            || (!MemeStackHelper.isRolled(stack) && ConfigManager.get().inventory.rerollOnLoot)) {
                        MemeStackHelper.ensureRolled(stack, player);
                    }
                    MemeStackHelper.checkAndCelebrateMilestone(player, stack);
                }
            } catch (IndexOutOfBoundsException ignored) {
            }
        }
    }
}
