package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.781, a save by the Tether Clip, for the saved reader's own client (docs/TETHER_0_4_781.md, labyrinth.TetherClip.save): whether
 * their line is left taut for a moment (about one save in four outside the House; never inside) and whether the dark blinks over the
 * pull (outside; inside, the House's own fade is the dark). Sent to that reader alone. It carries no authority.
 */
public record TetherClipPayload(boolean taut,boolean blink) implements CustomPacketPayload {
    public static final Type<TetherClipPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether_clip"));
    public static final StreamCodec<ByteBuf,TetherClipPayload> STREAM_CODEC=StreamCodec.composite(
            ByteBufCodecs.BOOL,TetherClipPayload::taut,ByteBufCodecs.BOOL,TetherClipPayload::blink,TetherClipPayload::new);
    @Override public Type<TetherClipPayload> type(){return TYPE;}
}
