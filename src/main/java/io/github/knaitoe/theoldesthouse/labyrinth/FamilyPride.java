package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.Tags;

/**
 * 0.4.834: what the family is proud of when they show a reader round the copy of that reader's home: whatever has been changed at home since. Each
 * of the three looks round the room they stand in, as it was the night it was copied and as it is now in the reader's own world, and the window
 * that was taken out, or the wall, or the door, is what they say they have kept.
 */
final class FamilyPride {
    /** What is not there any more, and at the end what was not there then. What comes first here is shown before the rest. */
    enum Kind{WINDOW,WALL,DOOR,THING,ROOM}
    /** Something that is different now, in a cell counted from the place's base. */
    record Change(Kind kind,BlockPos at){}
    /** In the reader's own record, until they come in again. */
    static final String KEY="Since0834";
    /** How far one of them looks, in blocks. */
    private static final int FAR=7;
    private static final TicketType<BlockPos> LOOK=TicketType.create(TheOldestHouse.MOD_ID+"_family_pride",Vec3i::compareTo,100);
    private FamilyPride(){}

    /**
     * Whether it is known what has changed; the first time it is asked on a visit the reader's own home is looked at, once its ground is there.
     * {@code people} is where each of them stands, from the place's base.
     */
    static boolean known(ServerPlayer p,CompoundTag own,BlockPos b,FamilyHouse house,List<Vec3> people){
        if(own.contains(KEY))return true;
        var home=p.server.overworld();var bed=LiteraryCopies.bed(p);var taken=LiteraryCopies.taken(p);var changes=new CompoundTag();
        if(bed!=null&&taken!=null){
            boolean there=true;var chunks=new HashSet<ChunkPos>();
            for(var feet:people)for(int x=-1;x<=1;x+=2)for(int z=-1;z<=1;z+=2)chunks.add(new ChunkPos(bed.offset(house.home(BlockPos.containing(feet).offset(x*(FAR+1),0,z*(FAR+1))))));
            for(var chunk:chunks){home.getChunkSource().addRegionTicket(LOOK,chunk,0,bed);there&=Chunks.chunk(home,chunk.x,chunk.z);}
            if(!there)return false;var found=new ArrayList<Change>();
            for(int who=0;who<people.size();who++){var change=look(p.serverLevel(),b,house,taken,home,bed,people,who,found);if(change==null)continue;found.add(change);var t=new CompoundTag();t.putString("Kind",change.kind.name());t.putLong("At",change.at.asLong());changes.put(Integer.toString(who),t);}
        }
        own.put(KEY,changes);return true;
    }
    /** What this one of them shows, if anything there has changed. */
    static @Nullable Change of(CompoundTag own,int who){
        var all=own.getCompound(KEY);if(!all.contains(Integer.toString(who),Tag.TAG_COMPOUND))return null;var t=all.getCompound(Integer.toString(who));
        return Arrays.stream(Kind.values()).filter(k->k.name().equals(t.getString("Kind"))).findFirst().map(k->new Change(k,BlockPos.of(t.getLong("At")))).orElse(null);
    }

    /**
     * The first kind of change there is to be seen from where one of them stands, and the nearest of it; their front door before all else. Nothing
     * that another of them stands nearer to, or shows already.
     */
    private static @Nullable Change look(ServerLevel l,BlockPos b,FamilyHouse house,RoomSnapshot taken,ServerLevel home,BlockPos bed,List<Vec3> people,int who,List<Change> others){
        var feet=people.get(who);int floor=Mth.floor(feet.y+.49);var eye=feet.add(b.getX(),b.getY()+1.5,b.getZ());var foot=BlockPos.containing(feet.x,floor,feet.z);
        // Out in the open a hill that was dug away, or a tree, never was a wall.
        boolean roof=l.getHeight(Heightmap.Types.MOTION_BLOCKING,b.getX()+foot.getX(),b.getZ()+foot.getZ())>b.getY()+floor+1;Change best=null;double least=Double.MAX_VALUE;
        for(var at:BlockPos.betweenClosed(foot.offset(-FAR,0,-FAR),foot.offset(FAR,3,FAR))){
            if(others.stream().anyMatch(o->o.at.closerThan(at,2.5)))continue;var cell=house.home(at);var was=taken.stateAt(cell);if(was==null)continue;
            var here=l.getBlockState(b.offset(at));if(!here.is(was.getBlock())&&!here.is(LiteraryRegistry.FROZEN.get()))continue;
            var kind=kind(taken,home,bed,cell,was,at.getY()==floor);if(kind==null||kind==Kind.WALL&&!roof)continue;
            var middle=Vec3.atBottomCenterOf(at);double far=middle.distanceToSqr(feet);if(people.stream().anyMatch(other->Math.abs(other.y-feet.y)<2.5&&middle.distanceToSqr(other)<far-.01))continue;
            double cost=house.leaves().contains(at)?-1:kind.ordinal()*1000+far;if(cost<least&&sees(l,eye,b.offset(at))){best=new Change(kind,at.immutable());least=cost;}
        }
        return best;
    }
    private static @Nullable Kind kind(RoomSnapshot taken,ServerLevel home,BlockPos bed,BlockPos cell,BlockState was,boolean onFloor){
        var at=bed.offset(cell);if(home.isOutsideBuildHeight(at))return null;var now=home.getBlockState(at);
        if(glass(was))return glass(now)?null:Kind.WINDOW;
        if(was.getBlock() instanceof DoorBlock)return now.is(was.getBlock())?null:Kind.DOOR;
        if(was.hasBlockEntity()||was.is(Blocks.CRAFTING_TABLE)||was.is(Tags.Blocks.BOOKSHELVES))return now.is(was.getBlock())?null:Kind.THING;
        if(was.isAir())return onFloor&&now.getCollisionShape(home,at).max(Direction.Axis.Y)>=.5?Kind.ROOM:null;
        // Of a wall it takes two blocks, one over the other, for somebody to go through; or a window that has been put in it.
        return whole(was)&&(glass(now)||opened(taken,home,bed,cell)&&(opened(taken,home,bed,cell.above())||opened(taken,home,bed,cell.below())))?Kind.WALL:null;
    }
    private static boolean opened(RoomSnapshot taken,ServerLevel home,BlockPos bed,BlockPos cell){
        var was=taken.stateAt(cell);var at=bed.offset(cell);if(was==null||!whole(was)||home.isOutsideBuildHeight(at))return false;var now=home.getBlockState(at);return now.getBlock() instanceof DoorBlock||now.getCollisionShape(home,at).isEmpty();
    }
    private static boolean glass(BlockState s){return s.is(Tags.Blocks.GLASS_BLOCKS)||s.is(Tags.Blocks.GLASS_PANES);}
    private static boolean whole(BlockState s){return s.canOcclude()&&s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);}
    /** Whether they see one of its sides that are turned to them: what stands in a wall is hidden by the wall for whoever looks for its middle from beside it. */
    private static boolean sees(ServerLevel l,Vec3 eye,BlockPos at){
        var middle=at.getCenter();
        for(var side:Direction.values()){
            var face=middle.relative(side,.49);if(eye.subtract(face).dot(Vec3.atLowerCornerOf(side.getNormal()))<=0)continue;
            var hit=l.clip(new ClipContext(eye,face,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()));if(hit.getType()==HitResult.Type.MISS||hit.getBlockPos().equals(at))return true;
        }
        return false;
    }
}
