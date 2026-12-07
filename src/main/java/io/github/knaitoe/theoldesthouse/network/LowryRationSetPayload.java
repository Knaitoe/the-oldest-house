package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 0.4.788, Until Evening, the camp (labyrinth.LowryRation.set): the shares a reader set in the ration panel, for the day it was shown on,
 * by the panel's ids. */
public record LowryRationSetPayload(int day,int[] ids,int[] shares) implements CustomPacketPayload {
    public static final Type<LowryRationSetPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_ration_set"));
    public static final StreamCodec<ByteBuf,LowryRationSetPayload> STREAM_CODEC=StreamCodec.of((buf,p)->{
            ByteBufCodecs.VAR_INT.encode(buf,p.day());LowryRationPayload.ints(buf,p.ids());LowryRationPayload.ints(buf,p.shares());},
        buf->new LowryRationSetPayload(ByteBufCodecs.VAR_INT.decode(buf),LowryRationPayload.ints(buf),LowryRationPayload.ints(buf)));
    @Override public Type<LowryRationSetPayload> type(){return TYPE;}
}
