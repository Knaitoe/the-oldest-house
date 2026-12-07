package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 0.4.795, Until Evening: a reader's walk in the snow past the cut (LowrySnow): the copy's base, how far the field has moved them back
 * across it (their offset, so the cut's mouth is where it truly is), how far they have walked (-1 when they are not in the snow), whether
 * the terminal's light is gone, whether they are lying down, and the other readers they are not to see. Sent as they come into the snow
 * and leave it, at each move back across the field, twice a second while they are in it, and whenever whom they see changes. */
public record LowrySnowPayload(BlockPos base,int offX,int offZ,float walked,boolean lost,boolean lying,List<UUID> hide) implements CustomPacketPayload {
    public static final Type<LowrySnowPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_snow"));
    private static final StreamCodec<ByteBuf,List<UUID>> IDS=UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list(64));
    public static final StreamCodec<ByteBuf,LowrySnowPayload> STREAM_CODEC=StreamCodec.of((buf,p)->{
            BlockPos.STREAM_CODEC.encode(buf,p.base());ByteBufCodecs.VAR_INT.encode(buf,p.offX());ByteBufCodecs.VAR_INT.encode(buf,p.offZ());
            ByteBufCodecs.FLOAT.encode(buf,p.walked());ByteBufCodecs.BOOL.encode(buf,p.lost());ByteBufCodecs.BOOL.encode(buf,p.lying());IDS.encode(buf,p.hide());},
        buf->new LowrySnowPayload(BlockPos.STREAM_CODEC.decode(buf),ByteBufCodecs.VAR_INT.decode(buf),ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.FLOAT.decode(buf),ByteBufCodecs.BOOL.decode(buf),ByteBufCodecs.BOOL.decode(buf),IDS.decode(buf)));
    /** Whether the reader is in the snow. */
    public boolean in(){return walked>=0;}
    @Override public Type<LowrySnowPayload> type(){return TYPE;}
}
