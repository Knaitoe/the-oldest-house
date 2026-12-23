package io.github.knaitoe.theoldesthouse.network;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
/**
 * 0.4.829: a player strikes the ball: after which stroke, how long into it, and where they were looking, as far past the net and as far across the table;
 * a drive or a plain stroke. Whether they could have is the server's to say.
 */
public record TableTennisStrokePayload(BlockPos table,int serial,float time,float depth,float across,boolean drive) implements CustomPacketPayload {
    public static final Type<TableTennisStrokePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"table_tennis_stroke"));
    public static final StreamCodec<ByteBuf,TableTennisStrokePayload> STREAM_CODEC=StreamCodec.composite(BlockPos.STREAM_CODEC,TableTennisStrokePayload::table,ByteBufCodecs.VAR_INT,TableTennisStrokePayload::serial,
        ByteBufCodecs.FLOAT,TableTennisStrokePayload::time,ByteBufCodecs.FLOAT,TableTennisStrokePayload::depth,ByteBufCodecs.FLOAT,TableTennisStrokePayload::across,ByteBufCodecs.BOOL,TableTennisStrokePayload::drive,TableTennisStrokePayload::new);
    @Override public Type<TableTennisStrokePayload> type(){return TYPE;}
}
