package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 0.4.770, Until Evening: where the night coach's ride stands for this reader (UntilEvening): the coach the ride is in, by its origin,
 * the leg (LowryRide.Leg's ordinal), the game time the leg began, and when K's door shut (-1 while it is open or not yet shut). Sent at
 * each change of leg, when the door shuts, on arrival and on logging back in. */
public record LowryRidePayload(BlockPos coachOrigin,int leg,long legStart,long doorShutAt) implements CustomPacketPayload {
    public static final Type<LowryRidePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_ride"));
    public static final StreamCodec<ByteBuf,LowryRidePayload> STREAM_CODEC=StreamCodec.composite(
        BlockPos.STREAM_CODEC,LowryRidePayload::coachOrigin,ByteBufCodecs.VAR_INT,LowryRidePayload::leg,
        ByteBufCodecs.VAR_LONG,LowryRidePayload::legStart,ByteBufCodecs.VAR_LONG,LowryRidePayload::doorShutAt,LowryRidePayload::new);
    @Override public Type<LowryRidePayload> type(){return TYPE;}
}
