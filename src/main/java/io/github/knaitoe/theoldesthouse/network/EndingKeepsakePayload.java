package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.816, the finale's keepsakes (EndingKeepsakes), to their keeper's own screen only: {@link #DEADENED} with 1 while the fuse deadens
 * them and 0 when it stops; {@link #CRAWL} with the ticks their eyes are held at a crawl's height (the twine's fee).
 * 0.4.830: {@link #LIE} with the ticks they lie asleep in the People Lights house, and 0 when they wake (client.PeopleLightsSleep).
 */
public record EndingKeepsakePayload(int what,int value) implements CustomPacketPayload {
    public static final int DEADENED=0,CRAWL=1,LIE=2;
    public static final Type<EndingKeepsakePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"ending_keepsake"));
    public static final StreamCodec<ByteBuf,EndingKeepsakePayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,EndingKeepsakePayload::what,ByteBufCodecs.VAR_INT,EndingKeepsakePayload::value,EndingKeepsakePayload::new);
    @Override public Type<EndingKeepsakePayload> type(){return TYPE;}
}
