package io.github.knaitoe.theoldesthouse.network;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
/**
 * 0.4.829: a table tennis table as it stands, sent to everyone near enough to watch: who is at each end, the score, whose hand the ball is in, or the
 * stroke it is flying from and for how long it has been (TableTennisTables.Table, TableTennis.Flight).
 */
public record TableTennisPayload(BlockPos table,CompoundTag info) implements CustomPacketPayload {
    public static final Type<TableTennisPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"table_tennis"));
    public static final StreamCodec<ByteBuf,TableTennisPayload> STREAM_CODEC=StreamCodec.composite(BlockPos.STREAM_CODEC,TableTennisPayload::table,ByteBufCodecs.COMPOUND_TAG,TableTennisPayload::info,TableTennisPayload::new);
    @Override public Type<TableTennisPayload> type(){return TYPE;}
}
