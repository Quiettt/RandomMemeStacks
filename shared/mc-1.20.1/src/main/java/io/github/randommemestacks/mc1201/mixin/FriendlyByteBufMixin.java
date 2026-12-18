package io.github.randommemestacks.mc1201.mixin;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * MC 1.20.1 network sync fix for item counts > 127 (like 325, 114514, 1919810):
 * Uses -128 sentinel + VarInt when count > 127 while staying 100% vanilla wire-compatible for <= 127.
 */
@Mixin(FriendlyByteBuf.class)
public abstract class FriendlyByteBufMixin {
    @Shadow
    public abstract FriendlyByteBuf writeVarInt(int value);

    @Shadow
    public abstract int readVarInt();

    @Shadow
    public abstract ByteBuf writeByte(int value);

    @Shadow
    public abstract byte readByte();

    @Redirect(
            method = { "writeItem", "writeItemStack" },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeByte(I)Lio/netty/buffer/ByteBuf;"),
            require = 0
    )
    private ByteBuf rms$writeBigItemCount(FriendlyByteBuf buf, int count) {
        if (count > 127 || count < 0) {
            buf.writeByte(-128);
            buf.writeVarInt(count);
            return buf;
        }
        return buf.writeByte(count);
    }

    @Redirect(
            method = "readItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;readByte()B")
    )
    private byte rms$readBigItemCountSentinel(FriendlyByteBuf buf) {
        // Handled cleanly via int count override below — keep readByte for <=127, store sentinel
        byte raw = buf.readByte();
        if (raw == -128) {
            rms$pendingBigCount.set(buf.readVarInt());
            return 1;
        }
        rms$pendingBigCount.remove();
        return raw;
    }

    private static final ThreadLocal<Integer> rms$pendingBigCount = new ThreadLocal<>();

    @org.spongepowered.asm.mixin.injection.Inject(
            method = "readItem",
            at = @At("RETURN")
    )
    private void rms$applyPendingBigCount(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.item.ItemStack> cir) {
        Integer big = rms$pendingBigCount.get();
        if (big != null) {
            rms$pendingBigCount.remove();
            net.minecraft.world.item.ItemStack stack = cir.getReturnValue();
            if (stack != null && !stack.isEmpty()) {
                stack.setCount(big);
            }
        }
    }
}
