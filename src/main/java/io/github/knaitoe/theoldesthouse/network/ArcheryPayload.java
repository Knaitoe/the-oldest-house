package io.github.knaitoe.theoldesthouse.network;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
/** 0.4.829: an archery target as it stands, sent to everyone near enough to watch: who has its bows, whose arrow it is and the score (ArcheryRanges.Range). */
public record ArcheryPayload(BlockPos target,CompoundTag info) implements CustomPacketPayload {
    public static final Type<ArcheryPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"archery"));
    public static final StreamCodec<ByteBuf,ArcheryPayload> STREAM_CODEC=StreamCodec.composite(BlockPos.STREAM_CODEC,ArcheryPayload::target,ByteBufCodecs.COMPOUND_TAG,ArcheryPayload::info,ArcheryPayload::new);
    @Override public Type<ArcheryPayload> type(){return TYPE;}
}
