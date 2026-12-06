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
 * each change of leg, when the door shuts, on arrival and on logging back in. 0.4.772: and the stay's day (an index into the board's
 * days), whether it is the day's evening (the hum drops), and the game time the loudspeaker last began to speak (-1 if it has not); sent
 * again when the evening comes, at each dawn and when the loudspeaker speaks. 0.4.775: and whether this reader is keeping a watch night,
 * when their lights stay low (LowryWatch); sent as the night comes and as they lie down. 0.4.777: and whether the bay doors are open on day 19
 * (LowryLast), when coach B's engine runs; sent as they open. */
public record LowryRidePayload(BlockPos coachOrigin,int leg,long legStart,long doorShutAt,int day,boolean evening,long spokeAt,boolean watch,boolean doors) implements CustomPacketPayload {
    public static final Type<LowryRidePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_ride"));
    public static final StreamCodec<ByteBuf,LowryRidePayload> STREAM_CODEC=StreamCodec.of((buf,p)->{
            BlockPos.STREAM_CODEC.encode(buf,p.coachOrigin());ByteBufCodecs.VAR_INT.encode(buf,p.leg());ByteBufCodecs.VAR_LONG.encode(buf,p.legStart());
            ByteBufCodecs.VAR_LONG.encode(buf,p.doorShutAt());ByteBufCodecs.VAR_INT.encode(buf,p.day());ByteBufCodecs.BOOL.encode(buf,p.evening());ByteBufCodecs.VAR_LONG.encode(buf,p.spokeAt());ByteBufCodecs.BOOL.encode(buf,p.watch());ByteBufCodecs.BOOL.encode(buf,p.doors());},
        buf->new LowryRidePayload(BlockPos.STREAM_CODEC.decode(buf),ByteBufCodecs.VAR_INT.decode(buf),ByteBufCodecs.VAR_LONG.decode(buf),ByteBufCodecs.VAR_LONG.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),ByteBufCodecs.BOOL.decode(buf),ByteBufCodecs.VAR_LONG.decode(buf),ByteBufCodecs.BOOL.decode(buf),ByteBufCodecs.BOOL.decode(buf)));
    @Override public Type<LowryRidePayload> type(){return TYPE;}
}
