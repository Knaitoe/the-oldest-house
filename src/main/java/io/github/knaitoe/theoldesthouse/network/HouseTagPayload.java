package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.784: a hand on the knock hall's collar tag. {@code here} is the name of one of the reader's own named pets in this world, or
 * empty; the client puts the tag's line together from its own reader of this computer's saves first. Nothing goes the other way.
 */
public record HouseTagPayload(String here) implements CustomPacketPayload {
    public static final Type<HouseTagPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"collar_tag"));
    public static final StreamCodec<FriendlyByteBuf,HouseTagPayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.stringUtf8(64),HouseTagPayload::here,HouseTagPayload::new);
    @Override public Type<HouseTagPayload> type(){return TYPE;}
}
