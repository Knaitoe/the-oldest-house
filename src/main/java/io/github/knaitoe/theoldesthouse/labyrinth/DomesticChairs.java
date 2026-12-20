package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

/** Ordinary furniture inside the four unoccupied homes. Scene seats stay under their scripts. */
public final class DomesticChairs {
    private DomesticChairs(){}
    static final String TOLD="chairs_told:";
    public static final String HINT="It is light enough to drag. A hand on it brings it toward you. Crouched, a low grip pushes it away and a grip on the back turns it.",
        HINT_TABLE="There is room under a table for someone crouched at its edge. The furniture round it can be dragged.";
    private static boolean movable(BlockState s){
        return s.getBlock() instanceof HouseholdFurnitureBlock && switch(s.getValue(HouseholdFurnitureBlock.KIND)){
            case CANE_CHAIR,KITCHEN_STOOL,GREEN_ARMCHAIR,FLORAL_ARMCHAIR,FORMICA_TABLE -> true;
            default -> false;
        };
    }
    private static boolean inside(DomesticLives.Home h,BlockPos r){
        return r.getY()==0&&r.getX()>h.x0()&&r.getX()<h.x1()&&r.getZ()>h.z0()&&r.getZ()<h.z1();
    }
    private static boolean table(BlockState s){
        return s.getBlock() instanceof HouseholdFurnitureBlock&&s.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.FORMICA_TABLE;
    }
    private static boolean joinedExcept(ServerLevel l,BlockPos at,BlockPos except){
        for(var d:Direction.Plane.HORIZONTAL)if(!at.relative(d).equals(except)&&table(l.getBlockState(at.relative(d))))return true;
        return false;
    }
    /** Same hand positions as the trace rooms. A backless stool is pulled by its edge. */
    public static boolean handle(ServerPlayer p,BlockHitResult hit){
        var l=p.serverLevel();var at=hit.getBlockPos();var s=l.getBlockState(at);
        if(!movable(s)||p.isSpectator()||p.isPassenger()||!p.isAlive()||l.dimension()!=HouseDimensions.INTERIOR
            ||p.distanceToSqr(at.getCenter())>16||!p.getMainHandItem().isEmpty())return false;
        // A low grip lets a reader put a chair back under the table without getting behind it.
        boolean table=table(s);
        boolean push=p.isShiftKeyDown()&&(table||hit.getLocation().y-at.getY()<7/16.);
        boolean turn=p.isShiftKeyDown()&&!push;
        boolean stool=s.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.KITCHEN_STOOL;
        if(!turn&&!push&&!table&&(stool?hit.getDirection()==Direction.UP:TraceBlock.onSeat(at,hit)))return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        for(var h:DomesticLives.HOMES){
            var b=LabyrinthPlaces.base(origin,h.hall());
            if(b==null||!inside(h,at.subtract(b)))continue;
            var data=LabyrinthData.get(p.server);var tag=data.state(DomesticLives.STATE);var key=DomesticLives.key(b,h);
            if(!tag.getBoolean(key)||tag.contains(key+":join"))return false;
            if(table&&p.isShiftKeyDown()&&hit.getLocation().y-at.getY()<.88&&p.onGround()&&p.getForcedPose()==null){
                // Enter from an adjacent open square. Vanilla keeps the reader low until they crawl clear.
                var step=hit.getDirection();
                if(!step.getAxis().isHorizontal()||!p.blockPosition().equals(at.relative(step))
                        ||Occupancy.anyone(l,at)||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP))return true;
                var center=Vec3.atBottomCenterOf(at);
                var body=net.minecraft.world.entity.Pose.SWIMMING;
                if(!l.noCollision(p,new AABB(center.x-.3,center.y,center.z-.3,center.x+.3,center.y+.6,center.z+.3)))return true;
                p.setPose(body);
                p.teleportTo(l,center.x,center.y,center.z,p.getYRot(),0);
                return true;
            }
            // 0.4.166: the first time a hand goes on any of it, the reader is told what a hand can do. Once each, for good.
            if(!tag.getBoolean(TOLD+p.getUUID())){
                tag.putBoolean(TOLD+p.getUUID(),true);data.setState(DomesticLives.STATE,tag);
                p.displayClientMessage(net.minecraft.network.chat.Component.literal(table?HINT_TABLE:HINT).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),false);
            }
            // Only the students' table stands alone. The family has a joined table and
            // the grandmother's table must remain under its original recipe on a rebuild.
            if(table&&(!h.id().equals("students")||joinedExcept(l,at,at)))return false;
            if(TraceRooms.seated(l,at)||Occupancy.anyone(l,at)||!l.isEmptyBlock(at.above())){
                PuzzleRooms.say(p,"Something's in the way.");return true;
            }
            double dx=p.getX()-at.getX()-.5,dz=p.getZ()-at.getZ()-.5;
            var dir=Math.abs(dx)>=Math.abs(dz)?(dx>0?Direction.EAST:Direction.WEST):(dz>0?Direction.SOUTH:Direction.NORTH);
            var to=turn?at:at.relative(push?dir.getOpposite():dir);
            if(!turn&&(!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP)||!inside(h,to.subtract(b))||!clear(l,to)||TraceRooms.seated(l,to)
                    ||Occupancy.anyone(l,to)||(table&&joinedExcept(l,to,at))||!route(l,b,h,at,to))){
                PuzzleRooms.say(p,"There's no room to move it that way.");return true;
            }
            var next=turn?s.setValue(HouseholdFurnitureBlock.FACING,s.getValue(HouseholdFurnitureBlock.FACING).getClockWise()):s;
            int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
            if(!l.setBlock(to,next,flags))return true;
            if(!turn&&!l.setBlock(at,Blocks.AIR.defaultBlockState(),flags)){
                l.setBlock(to,Blocks.AIR.defaultBlockState(),flags);return true;
            }
            if(!turn)HouseCarry.scrape(p,to,table||s.getValue(HouseholdFurnitureBlock.KIND).name().endsWith("ARMCHAIR"));
            io.github.knaitoe.theoldesthouse.network.FurnitureSlidePayload.moved(l,at,to);
            // Save only edited cells. A freshly rebuilt hall can replay these without replacing a note or appliance.
            var edits=tag.getCompound(key+":chairs");
            if(!turn)edits.putString(Long.toString(at.subtract(b).asLong()),"empty");
            edits.putString(Long.toString(to.subtract(b).asLong()),next.getValue(HouseholdFurnitureBlock.KIND).name()+"/"+next.getValue(HouseholdFurnitureBlock.FACING).getName());
            tag.put(key+":chairs",edits);data.setState(DomesticLives.STATE,tag);
            l.playSound(null,at,turn?SoundEvents.WOOD_HIT:SoundEvents.WOOD_STEP,SoundSource.BLOCKS,table?1F:.75F,table ? .5F : .6F);
            if(!turn)l.playSound(null,to,SoundEvents.WOOD_PLACE,SoundSource.BLOCKS,.5F,.65F);
            return true;
        }
        return false;
    }
    static BlockState restored(CompoundTag edits,DomesticLives.Edit edit){
        var original=edit.next();var at=edit.at();
        if(at.getY()!=0||(!original.isAir()&&!movable(original))||edits.isEmpty())return original;
        String saved=edits.getString(Long.toString(at.asLong()));
        if(saved.equals("empty"))return Blocks.AIR.defaultBlockState();
        int i=saved.indexOf('/');if(i<=0)return original;
        var dir=Direction.byName(saved.substring(i+1));if(dir==null||!dir.getAxis().isHorizontal())return original;
        for(var kind:HouseholdFurnitureBlock.Kind.values())if(kind.name().equals(saved.substring(0,i))){
            var result=HouseholdFurnitureBlock.state(kind,dir);if(movable(result))return result;
        }
        return original;
    }
    private static boolean clear(ServerLevel l,BlockPos at){
        return l.hasChunkAt(at)&&l.isEmptyBlock(at)&&l.isEmptyBlock(at.above())
            &&l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP);
    }
    /** Removing a walkable square must leave all its neighbors connected. The old chair
     * square becomes walkable. Stay within this home and keep its two entrance squares clear. */
    private static boolean route(ServerLevel l,BlockPos b,DomesticLives.Home h,BlockPos from,BlockPos to){
        if(DomesticDuct.mouth(h,to.subtract(b))||DomesticSearch.reserved(h,to.subtract(b)))return false;
        var entrance=b.offset(h.opening());
        if(to.distManhattan(entrance)<=1||to.distManhattan(entrance.relative(h.id().equals("grandmother")?Direction.WEST:Direction.NORTH))<=1)return false;
        var exits=new HashSet<BlockPos>();
        for(var d:Direction.Plane.HORIZONTAL){
            var n=to.relative(d);if(!n.equals(from)&&inside(h,n.subtract(b))&&clear(l,n))exits.add(n);
        }
        if(exits.isEmpty())return false;
        var seen=new HashSet<BlockPos>();var queue=new ArrayDeque<BlockPos>();
        seen.add(to);seen.add(from);queue.add(from);
        while(!queue.isEmpty()){
            var at=queue.removeFirst();
            for(var d:Direction.Plane.HORIZONTAL){
                var n=at.relative(d);
                if(!seen.add(n)||!inside(h,n.subtract(b))||!clear(l,n))continue;
                if(exits.remove(n)&&exits.isEmpty())return true;
                queue.addLast(n);
            }
        }
        return false;
    }
}
