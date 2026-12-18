package io.github.randommemestacks.mc1201.mixin;

import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MC 1.20.1 network sync fix for item counts > 127 (like 325, 114514, 1919810):
 * Uses -128 sentinel + VarInt when count > 127 while staying 100% vanilla wire-compatible for <= 127,
 * implemented without @Redirect for broad mod compatibility (PacketFixer, Krypton, Stacc, etc.).
 */
@Mixin(FriendlyByteBuf.class)
public abstract class FriendlyByteBufMixin {
    @Shadow
    public abstract FriendlyByteBuf writeVarInt(int value);

    @Shadow
    public abstract int readVarInt();

    @Unique
    private int rms$pendingBigWriteCount = Integer.MIN_VALUE;

    @ModifyArg(
            method = "writeItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeByte(I)Lio/netty/buffer/ByteBuf;"),
            index = 0,
            require = 0
    )
    private int rms$encodeBigCountSentinel(int count) {
        return rms$handleWriteCount(count);
    }

    @ModifyArg(
            method = "writeItemStack(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/network/FriendlyByteBuf;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeByte(I)Lio/netty/buffer/ByteBuf;", remap = false),
            index = 0,
            remap = false,
            require = 0
    )
    private int rms$encodeBigCountSentinelForge(int count) {
        return rms$handleWriteCount(count);
    }

    @Unique
    private int rms$handleWriteCount(int count) {
        if (count > 127 || count < 0) {
            this.rms$pendingBigWriteCount = count;
            return -128;
        }
        this.rms$pendingBigWriteCount = Integer.MIN_VALUE;
        return count;
    }

    @Inject(
            method = "writeItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/FriendlyByteBuf;writeByte(I)Lio/netty/buffer/ByteBuf;",
                    shift = At.Shift.AFTER
            ),
            require = 0
    )
    private void rms$appendBigCountVarInt(CallbackInfoReturnable<FriendlyByteBuf> cir) {
        rms$flushPendingWriteCount();
    }

    @Inject(
            method = "writeItemStack(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/network/FriendlyByteBuf;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/FriendlyByteBuf;writeByte(I)Lio/netty/buffer/ByteBuf;",
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private void rms$appendBigCountVarIntForge(CallbackInfoReturnable<FriendlyByteBuf> cir) {
        rms$flushPendingWriteCount();
    }

    @Unique
    private void rms$flushPendingWriteCount() {
        int pending = this.rms$pendingBigWriteCount;
        if (pending != Integer.MIN_VALUE) {
            this.rms$pendingBigWriteCount = Integer.MIN_VALUE;
            this.writeVarInt(pending);
        }
    }

    @Inject(method = "writeItem", at = @At("RETURN"), require = 0)
    private void rms$clearPendingWriteCount(CallbackInfoReturnable<FriendlyByteBuf> cir) {
        this.rms$pendingBigWriteCount = Integer.MIN_VALUE;
    }

    @Inject(
            method = "writeItemStack(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/network/FriendlyByteBuf;",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private void rms$clearPendingWriteCountForge(CallbackInfoReturnable<FriendlyByteBuf> cir) {
        this.rms$pendingBigWriteCount = Integer.MIN_VALUE;
    }

    @ModifyVariable(
            method = "readItem",
            at = @At("STORE"),
            ordinal = 0,
            require = 0
    )
    private int rms$readBigItemCount(int count) {
        return count == -128 ? this.readVarInt() : count;
    }
}
