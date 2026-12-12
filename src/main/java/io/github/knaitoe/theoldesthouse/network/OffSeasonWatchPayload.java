package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.814, Off Season (labyrinth.OffSeason, docs/OFF_SEASON_0_4_814.md): the view from above. For {@code ticks} the reader's camera
 * hangs at (x, y, z) over their own bed, looking straight down, turned to {@code yaw}; nothing of the screen's furniture is drawn.
 * Nought ticks ends it.
 */
public record OffSeasonWatchPayload(double x,double y,double z,float yaw,int ticks) implements CustomPacketPayload {
    public static final Type<OffSeasonWatchPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"off_season_watch"));
    public static final StreamCodec<ByteBuf,OffSeasonWatchPayload> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.DOUBLE,OffSeasonWatchPayload::x,ByteBufCodecs.DOUBLE,OffSeasonWatchPayload::y,ByteBufCodecs.DOUBLE,OffSeasonWatchPayload::z,
        ByteBufCodecs.FLOAT,OffSeasonWatchPayload::yaw,ByteBufCodecs.VAR_INT,OffSeasonWatchPayload::ticks,OffSeasonWatchPayload::new);
    @Override public Type<OffSeasonWatchPayload> type(){return TYPE;}
}
