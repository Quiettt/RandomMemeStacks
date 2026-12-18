package io.github.randommemestacks.mc12111.mixin;

import io.github.randommemestacks.core.AbsurdEventEngine;
import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.core.StackCapRoller;
import io.github.randommemestacks.mc12111.MemeStackHelper;
import io.github.randommemestacks.mc12111.SplitContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Zero-lag Meme Block Drop Jackpot: when mining a stackable block, small configurable chance
 * to spawn ONE single stacked ItemEntity containing a meme number of blocks (e.g. 67 or 325)!
 */
@Mixin(Block.class)
public abstract class BlockDropAbsurdMixin {
    @Inject(
            method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("TAIL"),
            require = 0
    )
    private static void rms$maybeMemeDropJackpot(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockEntity blockEntity,
            Entity breaker,
            ItemStack tool,
            CallbackInfo ci
    ) {
        if (SplitContext.isInMemeDrop() || !(level instanceof ServerLevel serverLevel) || !(breaker instanceof ServerPlayer player) || player.connection == null) {
            return;
        }
        AbsurdEventEngine.MemeDropRoll jackpot = AbsurdEventEngine.rollMemeDropJackpot(
                ConfigManager.get(),
                ThreadLocalRandom.current()
        );
        if (jackpot == null) {
            return;
        }
        List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, blockEntity, breaker, tool);
        if (drops.isEmpty()) {
            return;
        }
        ItemStack primary = drops.get(0);
        if (primary.isEmpty() || !StackCapRoller.isItemEligible(
                ConfigManager.get(),
                MemeStackHelper.getItemId(primary),
                MemeStackHelper.getVanillaDefaultMaxStack(primary))) {
            return;
        }

        SplitContext.setInMemeDrop(true);
        try {
            int extraCount = Math.max(1, jackpot.count - primary.getCount());
            ItemStack superDrop = primary.copyWithCount(extraCount);
            if (ConfigManager.get().inventory.lockCapPerItemForDuration) {
                MemeStackHelper.ensureRolled(superDrop, player);
            } else {
                MemeStackHelper.applyExactCap(superDrop, Math.max(jackpot.count, MemeStackHelper.getRolledCap(superDrop)), false);
            }
            Block.popResource(level, pos, superDrop);

            boolean zh = MemeStackHelper.isChineseLanguage();
            String label = jackpot.entry != null ? jackpot.entry.getLabel(zh) : String.valueOf(jackpot.count);
            player.displayClientMessage(Component.literal(
                    zh
                            ? "🎰 玄学挖掘爆率！单次爆出 " + jackpot.count + " 个 " + superDrop.getHoverName().getString() + " [" + label + "]！"
                            : "🎰 Jackpot Drop! Mined " + jackpot.count + "x " + superDrop.getHoverName().getString() + " [" + label + "]!"
            ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            serverLevel.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7f, 1.3f);
        } finally {
            SplitContext.setInMemeDrop(false);
        }
    }
}
