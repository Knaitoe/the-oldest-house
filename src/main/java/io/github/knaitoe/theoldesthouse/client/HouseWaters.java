package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadLakeside;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSites;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.SceneInstances;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;

/**
 * 0.4.830: the color of the water in the House's outdoor places. They all stand in one biome, whose water is the game's bright blue. That is the sea's:
 * it was the same for a lake among pines, for the murky one behind it, and for a marsh.
 */
public final class HouseWaters {
    /** The game's own color. */
    public static final int OWN=-1;
    /** The clear lake, over sand; the third lake, brown-green with what has rotted in it; standing water in a marsh; and a lake at night, in the rain. */
    private static final int CLEAR=0x4F86A0,MURKY=0x566B45,MARSH=0x5F7352,DUSK=0x3A5663;
    private record Spot(@Nullable LabyrinthPlace place,int z){}
    private record Known(BlockPos origin,Map<Long,Spot> spots){}
    /** What has been worked out for the House as it is known to stand. One that stands nowhere is told to a client as one at the world's middle: what this begins with has to hold spots as well. */
    private static volatile Known known=new Known(BlockPos.ZERO,new ConcurrentHashMap<>());
    private HouseWaters(){}

    /** The color of water at {@code z} blocks from a place's base, or {@link #OWN}. */
    public static int color(@Nullable LabyrinthPlace place,int z){
        if(place==LabyrinthPlace.LAKE_HOUSE||place==LabyrinthPlace.LAKE_HOUSE_EMPTY){
            // One runs into the other through the culvert, in the dark under the drive.
            float in=Mth.clamp((LakeHouse.COVER_SOUTH-z)/(float)(LakeHouse.COVER_SOUTH-LakeHouse.COVER_NORTH),0,1);
            return FastColor.ARGB32.lerp(in,CLEAR|0xFF000000,MURKY|0xFF000000)&0xFFFFFF;
        }
        return place==LabyrinthPlace.MARSH_SUPPER?MARSH:OWN;
    }
    /** The color of the water in a cell of the world the reader is in, or {@link #OWN}. Asked by the threads that build what is drawn: what a chunk belongs to is worked out once. */
    public static int at(BlockPos pos){
        var level=Minecraft.getInstance().level;if(level==null||!HouseSightlineState.hasOrigin())return OWN;
        return HouseDimensions.OUTSIDE.equals(level.dimension())?at(HouseSightlineState.origin(),pos):HouseDimensions.INTERIOR.equals(level.dimension())?inside(HouseSightlineState.origin(),pos):OWN;
    }
    /** 0.4.842: of all the water there is among the rooms, the lake at the boat shelter has a color of its own, that of a dark evening. Every reader has a row of rooms, and so a lake. */
    public static int inside(BlockPos origin,BlockPos pos){
        int x=pos.getX()-origin.getX()-8192,z=pos.getZ()-origin.getZ()+HouseReadSites.Room.SHELTER.offsetZ;if(x<HouseReadLakeside.WEST||z<HouseReadLakeside.FAR||z>HouseReadLakeside.NEAR)return OWN;
        return Math.abs(Math.floorMod(x+2048,4096)-2048)<=HouseReadLakeside.EAST?DUSK:OWN;
    }
    /** The same for a House that stands at {@code origin}. */
    public static int at(BlockPos origin,BlockPos pos){
        var k=known;if(!k.origin().equals(origin))known=k=new Known(origin,new ConcurrentHashMap<>());
        var spot=k.spots().computeIfAbsent(ChunkPos.asLong(pos),key->{
            var place=LabyrinthPlaces.placeAt(origin,pos);return place==null?new Spot(null,0):new Spot(place,LabyrinthPlaces.base(SceneInstances.originAt(origin,pos),place).getZ());
        });
        return color(spot.place(),pos.getZ()-spot.z());
    }
}
