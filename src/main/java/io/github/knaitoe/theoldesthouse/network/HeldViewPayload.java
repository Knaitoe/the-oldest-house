package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A view held away from the reader's body: for {@code ticks} their camera hangs at (x, y, z), turned to {@code yaw} and {@code pitch},
 * with their own body drawn where it is and nothing of the screen's furniture drawn. Nought ticks ends it. Off Season (0.4.814) looks
 * straight down from over the reader's bed; The Other Platform looks back out of the carriage at the reader who went through.
 */
public record HeldViewPayload(double x,double y,double z,float yaw,float pitch,int ticks) implements CustomPacketPayload {
    public static final Type<HeldViewPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"held_view"));
    public static final StreamCodec<ByteBuf,HeldViewPayload> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.DOUBLE,HeldViewPayload::x,ByteBufCodecs.DOUBLE,HeldViewPayload::y,ByteBufCodecs.DOUBLE,HeldViewPayload::z,
        ByteBufCodecs.FLOAT,HeldViewPayload::yaw,ByteBufCodecs.FLOAT,HeldViewPayload::pitch,ByteBufCodecs.VAR_INT,HeldViewPayload::ticks,HeldViewPayload::new);
    @Override public Type<HeldViewPayload> type(){return TYPE;}
}
