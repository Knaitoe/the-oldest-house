package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 0.4.811, Pinehook: the hour over the lake for this reader's weekend, from late afternoon to first light. */
public record PinehookTimePayload(long time) implements CustomPacketPayload {
    public static final Type<PinehookTimePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"pinehook_time"));
    public static final StreamCodec<FriendlyByteBuf,PinehookTimePayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_LONG,PinehookTimePayload::time,PinehookTimePayload::new);
    @Override public Type<PinehookTimePayload> type(){return TYPE;}
}
