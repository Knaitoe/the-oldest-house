package io.github.knaitoe.theoldesthouse.network;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
/** December 12: a reader with an arm round someone in the club used an empty hand on nothing; the server has them let go
 *  (GoodNightPeople.letGo). A use on a block, an item or anyone else is seen on the server without this. */
public record GoodNightLetGoPayload() implements CustomPacketPayload {
    public static final GoodNightLetGoPayload INSTANCE=new GoodNightLetGoPayload();
    public static final Type<GoodNightLetGoPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"good_night_let_go"));
    public static final StreamCodec<ByteBuf,GoodNightLetGoPayload> STREAM_CODEC=StreamCodec.unit(INSTANCE);
    @Override public Type<GoodNightLetGoPayload> type(){return TYPE;}
}
