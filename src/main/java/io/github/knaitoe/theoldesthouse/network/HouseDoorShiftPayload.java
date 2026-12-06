package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.783: a shut door (its lower half at {@code door}) shifts a little in its frame, as if someone sat against it on the other side
 * had moved: the client draws it giving a fraction and settling back. The block itself never changes.
 */
public record HouseDoorShiftPayload(BlockPos door) implements CustomPacketPayload {
    public static final Type<HouseDoorShiftPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"door_shift"));
    public static final StreamCodec<FriendlyByteBuf,HouseDoorShiftPayload> STREAM_CODEC=StreamCodec.composite(BlockPos.STREAM_CODEC,HouseDoorShiftPayload::door,HouseDoorShiftPayload::new);
    @Override public Type<HouseDoorShiftPayload> type(){return TYPE;}
}
