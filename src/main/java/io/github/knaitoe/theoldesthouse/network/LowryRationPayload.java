package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 0.4.788, Until Evening, the camp (labyrinth.LowryRation): the morning's ration panel, for the reader at the camp's box. The day index,
 * a row for each person (their name, how they are, and their id: 0 to 5 for the six, 100 and a roll index for a reader), the shares to
 * start from, and how many things the box holds. */
public record LowryRationPayload(int day,List<String> names,List<String> words,int[] ids,int[] shares,int box) implements CustomPacketPayload {
    public static final Type<LowryRationPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_ration"));
    /** The most rows a panel holds: the six and a full coach of readers. */
    public static final int ROWS=64;
    static final StreamCodec<ByteBuf,List<String>> STRINGS=ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(ROWS));
    public static final StreamCodec<ByteBuf,LowryRationPayload> STREAM_CODEC=StreamCodec.of((buf,p)->{
            ByteBufCodecs.VAR_INT.encode(buf,p.day());STRINGS.encode(buf,p.names());STRINGS.encode(buf,p.words());
            ints(buf,p.ids());ints(buf,p.shares());ByteBufCodecs.VAR_INT.encode(buf,p.box());},
        buf->new LowryRationPayload(ByteBufCodecs.VAR_INT.decode(buf),STRINGS.decode(buf),STRINGS.decode(buf),ints(buf),ints(buf),ByteBufCodecs.VAR_INT.decode(buf)));
    @Override public Type<LowryRationPayload> type(){return TYPE;}

    static void ints(ByteBuf buf,int[] v){ByteBufCodecs.VAR_INT.encode(buf,v.length);for(int i:v)ByteBufCodecs.VAR_INT.encode(buf,i);}
    /** An array of at most {@link #ROWS}, refused beyond it. */
    static int[] ints(ByteBuf buf){
        int n=ByteBufCodecs.VAR_INT.decode(buf);if(n<0||n>ROWS)throw new DecoderException("too many rows: "+n);
        var v=new int[n];for(int i=0;i<n;i++)v[i]=ByteBufCodecs.VAR_INT.decode(buf);return v;
    }
}
