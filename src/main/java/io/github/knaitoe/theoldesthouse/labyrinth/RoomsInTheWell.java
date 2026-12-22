package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.SeatEntity;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.826: the rooms that stood in the great staircase's well (docs/PROJECT_REVIEW_2026_12_22.md). At ten heights of the manor in every
 * twenty-four a column of the stack holds only eight slots, and the séance, the nursery, the blind stretch and the hotel came to stand 480
 * blocks east, in the west half of the well. Whichever was carved later cut into the other: the hotel shut forty of the stair's treads, and
 * the stair opened the other three. Whoever came into one of them was taken for a reader on the stair and put at the head of it.
 * <p>
 * They stand in the northern rows now ({@link LabyrinthPlaces}). A world saved before that lets go of them once, so that the builder carves
 * them where they belong like any room the layout lacks, with their people; what each reader has done there is kept. Then the well is laid
 * again where they stood, from its own plan, before anybody is led to the stair.
 */
final class RoomsInTheWell {
    /** The last layout that had them there. */
    private static final int LAST=155;
    /** {@code Origin}: the manor whose rooms have been let go. {@code Cursor}: how far the well has been laid again, while it has not been in full. */
    private static final String STATE="rooms_in_the_well_0826";
    private static final TicketType<ChunkPos> TICKET=TicketType.create(TheOldestHouse.MOD_ID+"_well",Comparator.comparingLong(ChunkPos::toLong));
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE,NEAR=24;
    private static final long SLICE=6_000_000L;
    private static LabyrinthData asked;private static BlockPos askedFor;private static Laying laying;

    private RoomsInTheWell(){}

    /** The rooms this manor's older layouts had in the well; none at most heights. */
    static List<LabyrinthPlace> of(BlockPos manor){return Arrays.stream(LabyrinthPlace.values()).filter(p->LabyrinthPlaces.formerSlot(manor,p)!=null).toList();}

    /** Once for a world saved with them there: they are forgotten, to be carved where they belong, and the well is marked to be laid again. */
    static void leave(MinecraftServer server){
        var data=LabyrinthData.get(server);var manor=HouseSavedData.get(server).houseOrigin();
        if(manor==null||data==asked&&manor.equals(askedFor))return;
        asked=data;askedFor=manor.immutable();
        var state=data.state(STATE);if(state.contains("Origin")&&state.getLong("Origin")==manor.asLong())return;
        var rooms=of(manor);if(rooms.isEmpty()||!saved(data,manor))return;
        state=new CompoundTag();state.putLong("Origin",manor.asLong());state.putInt("Cursor",0);data.setState(STATE,state);
        var level=server.getLevel(HouseDimensions.INTERIOR);
        for(var place:rooms){
            if(stands(data.door(place.entryDoorId()),manor,place))continue;
            for(var spec:place.doors())data.removeDoor(place.doorId(spec));
            strike(data,LabyrinthBuilder.CARVED,"Places",place);strike(data,LabyrinthBuilder.PROGRESS,"Built",place);
            ScenePolish.forget(server,manor,place);if(level!=null)VignetteArchitecture.forget(level,manor,place);
            if(place==LabyrinthPlace.SEANCE)ClassicsVignettes.moved(data,0);
            if(place==LabyrinthPlace.HOTEL)HotelVignette.moved(data);
        }
        SceneInstances.remake(server,data,LabyrinthPlace.SEANCE);
        // Nobody's way back leads into the well.
        var left=rooms.stream().map(place->AABB.of(LabyrinthPlaces.formerSlot(manor,place))).toList();
        data.dropReturns(w->w.dimension().equals(HouseDimensions.INTERIOR)&&left.stream().anyMatch(box->box.contains(w.pos())));
        TheOldestHouse.LOGGER.info("{} stood in the great staircase's well: carved again where they belong, and the well laid again.",rooms.stream().map(LabyrinthPlace::id).toList());
    }
    /** Whether an earlier version carved anything for this manor: its whole layout, or as much of one as its readers had come to. */
    private static boolean saved(LabyrinthData data,BlockPos manor){
        if(data.builtVersion()>0&&data.builtVersion()<=LAST&&manor.equals(data.builtOrigin()))return true;
        var progress=data.state(LabyrinthBuilder.PROGRESS);
        return progress.getLong("Origin")==manor.asLong()&&progress.getInt("Version")<=LAST&&!progress.getList("Built",Tag.TAG_STRING).isEmpty();
    }
    /** Whether a room's door is in the room as this layout has it. */
    static boolean stands(@Nullable LabyrinthData.Door entry,BlockPos manor,LabyrinthPlace place){return entry!=null&&LabyrinthPlaces.placeBounds(manor,place).isInside(entry.lower);}
    private static void strike(LabyrinthData data,String record,String list,LabyrinthPlace place){
        var all=data.state(record);var left=new ListTag();for(var id:all.getList(list,Tag.TAG_STRING))if(!id.getAsString().equals(place.id()))left.add(id);
        if(left.size()<all.getList(list,Tag.TAG_STRING).size()){all.put(list,left);data.setState(record,all);}
    }

    /** Whether the well still has something of theirs in it: nobody is led to the stair until it has not. */
    static boolean waiting(LabyrinthData data){return data.stateKeys(STATE).contains("Cursor");}

    /** The well as it is being laid again: the boxes the rooms stood in, and what the stair's plan has there. */
    private static final class Laying{
        final LabyrinthData data;final ServerLevel level;final BlockPos manor;final List<BoundingBox> boxes=new ArrayList<>();final Set<ChunkPos> chunks=new LinkedHashSet<>();
        @Nullable Map<BlockPos,BlockState> plan;boolean emptied;
        Laying(LabyrinthData data,ServerLevel level,BlockPos manor){
            this.data=data;this.level=level;this.manor=manor.immutable();for(var place:of(manor))boxes.add(LabyrinthPlaces.formerSlot(manor,place));
            for(var box:boxes)for(int x=box.minX()>>4;x<=box.maxX()>>4;x++)for(int z=box.minZ()>>4;z<=box.maxZ()>>4;z++)chunks.add(new ChunkPos(x,z));
            for(var c:chunks)level.getChunkSource().addRegionTicket(TICKET,c,1,c);
        }
        boolean here(){for(var c:chunks)if(level.getChunkSource().getChunkNow(c.x,c.z)==null||!level.areEntitiesLoaded(c.toLong()))return false;return true;}
        void release(){for(var c:chunks)level.getChunkSource().removeRegionTicket(TICKET,c,1,c);}
    }
    /**
     * Lays the well again where the rooms stood, a slice a tick, while no reader is near enough to see it change. True when there is nothing
     * (more) to lay. What the plan leaves open is opened, and nothing of the rooms' spills: their cupboards are cleared before they go. What
     * is a reader's own, or the stair's, stays.
     */
    static boolean cleared(ServerLevel level,LabyrinthData data,BlockPos manor){
        if(!waiting(data))return true;
        if(laying==null||laying.data!=data||laying.level!=level||!laying.manor.equals(manor)){release();laying=new Laying(data,level,manor);}
        var j=laying;if(!j.here())return false;
        if(level.players().stream().anyMatch(p->p.isAlive()&&!p.isSpectator()&&j.boxes.stream().anyMatch(box->AABB.of(box).inflate(NEAR).contains(p.position()))))return false;
        if(!j.emptied){j.emptied=true;for(var box:j.boxes)level.getEntities((Entity)null,AABB.of(box),RoomsInTheWell::theirs).forEach(Entity::discard);}
        if(j.plan==null){
            j.plan=new HashMap<>();for(var placement:FinaleArchitecture.plan(manor))if(j.boxes.stream().anyMatch(box->box.isInside(placement.pos())))j.plan.put(placement.pos(),placement.block());
            return false;
        }
        var state=data.state(STATE);int cursor=state.getInt("Cursor"),first=0;long until=System.nanoTime()+SLICE;
        var fires=Set.copyOf(StaircaseFire.braziers(manor));var at=new BlockPos.MutableBlockPos();
        for(var box:j.boxes){
            int width=box.getXSpan(),depth=box.getZSpan(),size=width*depth*box.getYSpan();
            for(;cursor<first+size;cursor++){
                if((cursor&63)==0&&System.nanoTime()>until){state.putInt("Cursor",cursor);data.setState(STATE,state);return false;}
                int n=cursor-first;at.set(box.minX()+n%width,box.maxY()-n/(width*depth),box.minZ()+n/width%depth);
                var is=level.getBlockState(at);var planned=j.plan.getOrDefault(at,Blocks.AIR.defaultBlockState());
                // A camp's hearth is set on the finished stair, and may be burning.
                if(is==planned||is.is(Blocks.CAMPFIRE)&&fires.contains(at))continue;
                if(is.hasBlockEntity())level.removeBlockEntity(at);
                level.setBlock(at,planned,FLAGS);
            }
            first+=size;
        }
        // The hearths the rooms were carved over are set again, and no door in the stair's wall puts back what a room had there.
        StaircaseFire.dressAgain(data,manor);
        for(var key:data.stateKeys(StaircaseHousehold.DOORS))if(j.boxes.stream().anyMatch(box->box.isInside(BlockPos.of(Long.parseLong(key)))))data.setStateEntry(StaircaseHousehold.DOORS,key,new CompoundTag());
        state.remove("Cursor");data.setState(STATE,state);release();
        TheOldestHouse.LOGGER.info("The great staircase's well is laid again where rooms stood in it: {} blocks looked over.",first);
        return true;
    }
    /** The people the four rooms made for themselves, their chairs, what one of them was saying, and the hose. */
    private static boolean theirs(Entity e){
        return e instanceof SeanceActor||e instanceof HotelActor||e instanceof HotelHose||e.getTags().contains("SeanceSpeech")||e instanceof SeatEntity&&e.getPassengers().stream().allMatch(RoomsInTheWell::theirs);
    }

    private static void release(){if(laying!=null)laying.release();laying=null;}
    static void clear(){release();asked=null;askedFor=null;}
}
