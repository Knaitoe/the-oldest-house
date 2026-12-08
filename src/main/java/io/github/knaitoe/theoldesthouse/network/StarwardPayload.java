package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.812, Starward (docs/STARWARD_0_4_812.md): who holds the course's record and their time, for a reader's client to write in the
 * sky. Sent to each reader on the course when it changes and when they come onto it; "" for no record yet.
 */
public record StarwardPayload(String name,int ticks) implements CustomPacketPayload {
    public static final StarwardPayload NONE=new StarwardPayload("",0);
    public static final Type<StarwardPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"starward_record"));
    public static final StreamCodec<ByteBuf,StarwardPayload> STREAM_CODEC=StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,StarwardPayload::name,ByteBufCodecs.VAR_INT,StarwardPayload::ticks,StarwardPayload::new);
    @Override public Type<StarwardPayload> type(){return TYPE;}
}
