package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.797, cards (labyrinth.CardTables): one seat's view of a card table. Which table, its phase (asked to sit, two cards up, the third
 * shown, or closed), its title and who deals, whose hand it is and whether it is this seat's to play, the three cards (-1 for one not
 * shown), what this seat may stake, the last thing said, whether they may call the dealing, their shells, the pot and the seats (-1 and
 * empty where there are none), the snow: its seed (0 for none) and how long the game has gone; and the surface it is played on, the block
 * under the players (the owner, December 7: "it should render what's under them"), as its state's id.
 */
public record CardTablePayload(int table,int phase,String title,String dealer,String whose,boolean mine,int a,int b,int c,List<String> stakes,
        String said,boolean canCall,int shells,int pot,String seats,long snow,int age,int surface) implements CustomPacketPayload {
    public static final Type<CardTablePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"card_table"));
    /** The most stakes a seat is offered. */
    public static final int STAKES=8;
    static final StreamCodec<ByteBuf,String> TEXT=ByteBufCodecs.stringUtf8(512);
    static final StreamCodec<ByteBuf,List<String>> LIST=ByteBufCodecs.stringUtf8(64).apply(ByteBufCodecs.list(STAKES));
    public static final StreamCodec<ByteBuf,CardTablePayload> STREAM_CODEC=StreamCodec.of((buf,p)->{
            ByteBufCodecs.VAR_INT.encode(buf,p.table());ByteBufCodecs.VAR_INT.encode(buf,p.phase());TEXT.encode(buf,p.title());TEXT.encode(buf,p.dealer());
            TEXT.encode(buf,p.whose());ByteBufCodecs.BOOL.encode(buf,p.mine());
            ByteBufCodecs.INT.encode(buf,p.a());ByteBufCodecs.INT.encode(buf,p.b());ByteBufCodecs.INT.encode(buf,p.c());
            LIST.encode(buf,p.stakes());TEXT.encode(buf,p.said());ByteBufCodecs.BOOL.encode(buf,p.canCall());
            ByteBufCodecs.INT.encode(buf,p.shells());ByteBufCodecs.INT.encode(buf,p.pot());TEXT.encode(buf,p.seats());
            ByteBufCodecs.VAR_LONG.encode(buf,p.snow());ByteBufCodecs.VAR_INT.encode(buf,p.age());ByteBufCodecs.VAR_INT.encode(buf,p.surface());},
        buf->new CardTablePayload(ByteBufCodecs.VAR_INT.decode(buf),ByteBufCodecs.VAR_INT.decode(buf),TEXT.decode(buf),TEXT.decode(buf),
            TEXT.decode(buf),ByteBufCodecs.BOOL.decode(buf),ByteBufCodecs.INT.decode(buf),ByteBufCodecs.INT.decode(buf),ByteBufCodecs.INT.decode(buf),
            LIST.decode(buf),TEXT.decode(buf),ByteBufCodecs.BOOL.decode(buf),ByteBufCodecs.INT.decode(buf),ByteBufCodecs.INT.decode(buf),TEXT.decode(buf),
            ByteBufCodecs.VAR_LONG.decode(buf),ByteBufCodecs.VAR_INT.decode(buf),ByteBufCodecs.VAR_INT.decode(buf)));
    @Override public Type<CardTablePayload> type(){return TYPE;}
}
