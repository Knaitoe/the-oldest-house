package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/** A move of one square, or a clockwise turn when the two positions coincide. */
public record FurnitureSlidePayload(BlockPos from,BlockPos to) implements CustomPacketPayload {
    public static final Type<FurnitureSlidePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"furniture_slide"));
    public static final StreamCodec<FriendlyByteBuf,FurnitureSlidePayload> STREAM_CODEC=StreamCodec.composite(
        BlockPos.STREAM_CODEC,FurnitureSlidePayload::from,BlockPos.STREAM_CODEC,FurnitureSlidePayload::to,FurnitureSlidePayload::new);
    @Override public Type<FurnitureSlidePayload> type(){return TYPE;}
    public static void moved(ServerLevel l,BlockPos from,BlockPos to){
        var packet=new FurnitureSlidePayload(from.immutable(),to.immutable());
        for(var p:l.players())if(p.distanceToSqr(to.getCenter())<32*32)HousePackets.send(p,packet);
    }
}
