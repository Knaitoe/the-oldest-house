package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 0.4.797, cards (labyrinth.CardTables.act): what a seat did at a table: stake (arg: which), pass, again, call it, get up, sit in, or no
 * thanks. */
public record CardActionPayload(int table,int action,int arg) implements CustomPacketPayload {
    public static final Type<CardActionPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"card_action"));
    public static final StreamCodec<ByteBuf,CardActionPayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,CardActionPayload::table,
        ByteBufCodecs.VAR_INT,CardActionPayload::action,ByteBufCodecs.VAR_INT,CardActionPayload::arg,CardActionPayload::new);
    @Override public Type<CardActionPayload> type(){return TYPE;}
}
