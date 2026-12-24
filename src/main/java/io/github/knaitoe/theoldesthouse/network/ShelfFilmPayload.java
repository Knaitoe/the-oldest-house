package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import io.netty.buffer.ByteBuf;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.831: a set near a player plays one of the films from the shop's shelves ({@code film} is its number in {@link ShelfFilm}, or -1 for none any more) since a tick of
 * the level's clock. Whoever comes later is told the same beginning, and sees the film from where it is.
 */
public record ShelfFilmPayload(BlockPos set,int film,long start) implements CustomPacketPayload {
    public static final Type<ShelfFilmPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"shelf_film"));
    public static final StreamCodec<ByteBuf,ShelfFilmPayload> STREAM_CODEC=StreamCodec.composite(BlockPos.STREAM_CODEC,ShelfFilmPayload::set,ByteBufCodecs.VAR_INT,ShelfFilmPayload::film,ByteBufCodecs.VAR_LONG,ShelfFilmPayload::start,ShelfFilmPayload::new);
    public static ShelfFilmPayload of(BlockPos set,@Nullable ShelfFilm film,long start){return new ShelfFilmPayload(set,film==null?-1:film.ordinal(),start);}
    /** The film, or null when there is none any more. */
    @Nullable public ShelfFilm reel(){return film<0||film>=ShelfFilm.values().length?null:ShelfFilm.values()[film];}
    @Override public Type<ShelfFilmPayload> type(){return TYPE;}
}
