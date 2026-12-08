package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.780, a Tether reader's own state, for their client to draw and play (docs/TETHER_0_4_780.md): the beat, whether they are
 * committed, whether their line is clipped on (0.4.811), how long the reel has run (-1 off it), and the suit's wearer as an encoded PortraitProfile ("" when there is none). It
 * is sent to that reader alone when any of it changes and once after they come back into the game, and once as (0, false, -1, "")
 * when they leave the station. It carries no authority: the record on the server is the story.
 */
public record TetherPayload(int beat,boolean committed,boolean clipped,int reelTicks,String suit) implements CustomPacketPayload {
    public static final TetherPayload NONE=new TetherPayload(0,false,false,-1,"");
    public static final Type<TetherPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether_state"));
    public static final StreamCodec<ByteBuf,TetherPayload> STREAM_CODEC=StreamCodec.composite(
            ByteBufCodecs.VAR_INT,TetherPayload::beat,ByteBufCodecs.BOOL,TetherPayload::committed,ByteBufCodecs.BOOL,TetherPayload::clipped,
            ByteBufCodecs.VAR_INT,TetherPayload::reelTicks,ByteBufCodecs.STRING_UTF8,TetherPayload::suit,TetherPayload::new);
    @Override public Type<TetherPayload> type(){return TYPE;}
}
