package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

/** Ordinary furniture inside the four unoccupied homes. Scene seats stay under their scripts. */
public final class DomesticChairs {
    private DomesticChairs(){}
    static final String TOLD="chairs_told:";
    public static final String HINT="It is light enough to drag. A hand on it brings it toward you. Crouched, a low grip pushes it away and a grip on the back turns it.",
        HINT_TABLE="There is room under a table for someone crouched at its edge. The furniture round it can be dragged.";
    /** 0.4.824, the halls' own pieces: told once, by what the hand found; a piece that stays put says so. */
    /** 0.4.824: what a reader is told when a piece will not move for somebody, or will not turn without swinging into somebody. */
    public static final String IN_THE_WAY="Something's in the way.",NO_TURN="There's no room to turn it.";
    public static final String LIGHT="It is light enough to drag.",HEAVY="It is heavy, but it moves.",
        UNDER="There is room under a table for someone crouched at its edge.",UNDER_SLAB="There is room under the slab for someone crouched at its edge.",
        STAYS="It does not move for one pair of hands.";
    static boolean movable(BlockState s){
        if(HallFurnitureBlock.is(s))return s.getValue(HallFurnitureBlock.KIND).moves!=HallFurnitureBlock.Moves.FIXED;
        if(OrdinaryHallBlock.is(s,OrdinaryHallBlock.Kind.STOOL))return true;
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
    /**
     * Same hand positions as the trace rooms. A backless stool is pulled by its edge.
     * <p>
     * 0.4.824: the same hands answer in the House's plain places and in the manor ({@link HouseHands}), never in a story, a strip or
     * a copy. There a piece is never put within two steps of a door or on the way in ({@link HouseHands#kept}), any table that stands
     * on its own moves, and nothing is kept for a rebuild: the pieces simply stand where they were left.
     */
    public static boolean handle(ServerPlayer p,BlockHitResult hit){
        var l=p.serverLevel();var at=hit.getBlockPos();var s=l.getBlockState(at);
        if(HallFurnitureBlock.is(s))return hall(p,hit,at,s);
        if(OrdinaryHallBlock.is(s,OrdinaryHallBlock.Kind.STOOL))return stool(p,hit,at,s);
        if(!movable(s)||p.isSpectator()||p.isPassenger()||!p.isAlive()||!HouseDimensions.isHouseDimension(l.dimension())
            ||p.distanceToSqr(at.getCenter())>16||!p.getMainHandItem().isEmpty())return false;
        // A low grip lets a reader put a chair back under the table without getting behind it.
        boolean table=table(s);
        boolean push=p.isShiftKeyDown()&&(table||hit.getLocation().y-at.getY()<7/16.);
        boolean turn=p.isShiftKeyDown()&&!push;
        boolean stool=s.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.KITCHEN_STOOL;
        if(!turn&&!push&&!table&&(stool?hit.getDirection()==Direction.UP:TraceBlock.onSeat(at,hit)))return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        if(l.dimension()==HouseDimensions.INTERIOR)for(var h:DomesticLives.HOMES){
            var b=LabyrinthPlaces.base(origin,h.hall());
            if(b==null||!inside(h,at.subtract(b)))continue;
            var data=LabyrinthData.get(p.server);var tag=data.state(DomesticLives.STATE);var key=DomesticLives.key(b,h);
            if(!tag.getBoolean(key)||tag.contains(key+":join"))return false;
            if(crawl(p,hit,at,table))return true;
            // 0.4.824: the first time a hand goes on any of it, the reader is told what a hand can do. Once each, for good.
            if(!tag.getBoolean(TOLD+p.getUUID())){
                tag.putBoolean(TOLD+p.getUUID(),true);data.setState(DomesticLives.STATE,tag);
                if(!HouseHands.told(data,p.getUUID(),HouseHands.FURNITURE)){say(p,table);if(table)HouseHands.mark(p,HouseHands.UNDER);}
            }
            HouseHands.mark(p,HouseHands.FURNITURE);
            // Only the students' table stands alone. The family has a joined table and
            // the grandmother's table must remain under its original recipe on a rebuild.
            if(table&&(!h.id().equals("students")||joinedExcept(l,at,at)))return false;
            var to=new BlockPos[1];var entrance=b.offset(h.opening());
            var next=move(p,at,s,table,push,turn,q->inside(h,q.subtract(b)),
                q->!DomesticDuct.mouth(h,q.subtract(b))&&!DomesticSearch.reserved(h,q.subtract(b))&&q.distManhattan(entrance)>1
                    &&q.distManhattan(entrance.relative(h.id().equals("grandmother")?Direction.WEST:Direction.NORTH))>1,to);
            if(next==null)return true;
            // Save only edited cells. A freshly rebuilt hall can replay these without replacing a note or appliance.
            var edits=tag.getCompound(key+":chairs");
            if(!turn)edits.putString(Long.toString(at.subtract(b).asLong()),"empty");
            edits.putString(Long.toString(to[0].subtract(b).asLong()),next.getValue(HouseholdFurnitureBlock.KIND).name()+"/"+next.getValue(HouseholdFurnitureBlock.FACING).getName());
            tag.put(key+":chairs",edits);data.setState(DomesticLives.STATE,tag);
            return true;
        }
        // 0.4.824: the House's plain places and the manor.
        if(!HouseHands.works(p,at))return false;
        var place=HouseHands.plain(l,at);int y=at.getY();
        Predicate<BlockPos> in=place!=null?q->q.getY()==y&&HouseHands.plain(l,q)==place:q->q.getY()==y&&HouseGround.manor(l,q);
        if(crawl(p,hit,at,table))return true;
        var data=LabyrinthData.get(p.server);
        if(!HouseHands.told(data,p.getUUID(),HouseHands.FURNITURE)){
            if(data.state(DomesticLives.STATE).getBoolean(TOLD+p.getUUID()))HouseHands.mark(p,HouseHands.FURNITURE);
            else if(HouseHands.tell(p,HouseHands.FURNITURE,table?HINT_TABLE:HINT)&&table)HouseHands.mark(p,HouseHands.UNDER);
        }
        if(table&&joinedExcept(l,at,at))return false;
        move(p,at,s,table,push,turn,in,q->!HouseHands.kept(l,q),new BlockPos[1]);
        return true;
    }
    /**
     * 0.4.824, the halls' own pieces ({@link HallFurnitureBlock}), on plain ground only. The same hands as a chair: the ends move, the
     * top sits, a crouched hand pushes low and turns high. The front of a piece is its drawers' ({@link HouseDrawers}, asked first).
     * A table or slab takes a crouched reader under it. The porter's chair only turns, both halves together, and never to face a
     * wall. A piece that does not move says so. Nothing is saved: a piece stands where it was left. A piece is never put inside one
     * of the four homes, whose saved furniture knows only its own kinds.
     */
    private static boolean hall(ServerPlayer p,BlockHitResult hit,BlockPos at,BlockState s){
        var l=p.serverLevel();
        if(p.isSpectator()||p.isPassenger()||!p.isAlive()||p.distanceToSqr(at.getCenter())>16||!p.getMainHandItem().isEmpty()||!HouseHands.works(p,at))return false;
        var kind=s.getValue(HallFurnitureBlock.KIND);var face=hit.getDirection();boolean crouched=p.isShiftKeyDown();
        if(kind==HallFurnitureBlock.Kind.PORTER_CHAIR||kind==HallFurnitureBlock.Kind.PORTER_CHAIR_TOP){
            if(!crouched)return false;
            turnTall(p,HallFurnitureBlock.foot(s,at));return true;
        }
        if(kind.under()){
            if(crouched){
                // A table from any side, low; the slab only from its open ends, where a hand on its end or its top lands, at any height.
                Direction side=null;
                if(kind!=HallFurnitureBlock.Kind.SLAB){if(face.getAxis().isHorizontal()&&hit.getLocation().y-at.getY()<.88)side=face;}
                else{var axis=s.getValue(HallFurnitureBlock.FACING).getAxis();
                    if(face.getAxis()==axis)side=face;
                    else if(face==Direction.UP)for(var d:Direction.Plane.HORIZONTAL)if(d.getAxis()==axis&&p.blockPosition().equals(at.relative(d)))side=d;}
                if(side!=null&&under(p,at,side))return true;
            }
            HouseHands.tell(p,HouseHands.UNDER,kind==HallFurnitureBlock.Kind.SLAB?UNDER_SLAB:UNDER);
        }
        if(kind.moves==HallFurnitureBlock.Moves.FIXED){
            if(!face.getAxis().isHorizontal())return false;
            PuzzleRooms.say(p,STAYS);return true;
        }
        // A bench is sat on from the top, as a chair is.
        if(!crouched&&face==Direction.UP&&kind.seatHeight>0)return false;
        HouseHands.tell(p,HouseHands.FURNITURE,kind.moves==HallFurnitureBlock.Moves.HEAVY?HEAVY:LIGHT);
        boolean push=crouched&&hit.getLocation().y-at.getY()<7/16.,turn=crouched&&!push;
        var place=HouseHands.plain(l,at);int y=at.getY();
        Predicate<BlockPos> in=place!=null?q->q.getY()==y&&HouseHands.plain(l,q)==place:q->q.getY()==y&&HouseGround.manor(l,q);
        move(p,at,s,false,push,turn,in,q->!HouseHands.kept(l,q)&&!home(p,q),new BlockPos[1]);
        return true;
    }
    /**
     * 0.4.824 (content lines 53 and 54): the laundry's stool, kept to reach the lines, on plain ground only. The hands of any light
     * piece: drawn toward the reader, a crouched hand low pushes it away and high turns it, and it is never put where a reader could
     * not have put a chair. Told once that it is light. Nobody sits on it; it is stood on.
     */
    private static boolean stool(ServerPlayer p,BlockHitResult hit,BlockPos at,BlockState s){
        var l=p.serverLevel();
        if(p.isSpectator()||p.isPassenger()||!p.isAlive()||p.distanceToSqr(at.getCenter())>16||!p.getMainHandItem().isEmpty()||!HouseHands.works(p,at))return false;
        HouseHands.tell(p,HouseHands.FURNITURE,LIGHT);
        boolean crouched=p.isShiftKeyDown(),push=crouched&&hit.getLocation().y-at.getY()<7/16.,turn=crouched&&!push;
        var place=HouseHands.plain(l,at);int y=at.getY();
        Predicate<BlockPos> in=place!=null?q->q.getY()==y&&HouseHands.plain(l,q)==place:q->q.getY()==y&&HouseGround.manor(l,q);
        move(p,at,s,false,push,turn,in,q->!HouseHands.kept(l,q)&&!home(p,q),new BlockPos[1]);
        return true;
    }
    /**
     * 0.4.824, design 5.4 (the owner: "No to permanent barricades"): one of the House's own, held against a piece that moves, puts it
     * a cell aside: to one side of the way he was going, else the other, else on ahead, wherever a reader could have put it (on the
     * same plain ground, never by a door, into one of the four homes, onto anybody or across the only way through). A piece somebody
     * is on, in or under stays. Heard as a drag is. Returns where it went, or null.
     */
    static @Nullable BlockPos shove(ServerLevel l,LivingEntity walker,BlockPos at,Direction ahead){
        var s=l.getBlockState(at);var place=HouseHands.plain(l,at);
        if(!movable(s)||place==null||home(l.getServer(),at)||TraceRooms.seated(l,at)||!headroom(l,at.above())
                ||somebody(l,at,walker))return null;
        int y=at.getY();Predicate<BlockPos> in=q->q.getY()==y&&HouseHands.plain(l,q)==place;
        for(var d:new Direction[]{ahead.getClockWise(),ahead.getCounterClockWise(),ahead}){
            var to=at.relative(d);
            if(!in.test(to)||!clear(l,to)||Occupancy.anyone(l,to)||TraceRooms.seated(l,to)||HouseHands.kept(l,to)||home(l.getServer(),to)
                    ||table(s)&&joinedExcept(l,to,at)||!route(l,in,at,to))continue;
            int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
            if(!l.setBlock(to,s,flags))continue;
            if(!l.setBlock(at,Blocks.AIR.defaultBlockState(),flags)){l.setBlock(to,Blocks.AIR.defaultBlockState(),flags);return null;}
            io.github.knaitoe.theoldesthouse.network.FurnitureSlidePayload.moved(l,at,to);
            boolean heavy=heavy(s);
            l.playSound(null,to,SoundEvents.WOODEN_TRAPDOOR_CLOSE,SoundSource.BLOCKS,heavy?.95F:.48F,heavy?.52F:.75F);
            l.playSound(null,at,SoundEvents.WOOD_STEP,SoundSource.BLOCKS,.75F,.6F);
            return to;
        }
        return null;
    }
    /** Whether a cell is inside one of the four homes, whose furniture is saved by kind and replayed on a rebuild. */
    private static boolean home(ServerPlayer p,BlockPos q){return home(p.server,q);}
    private static boolean home(net.minecraft.server.MinecraftServer server,BlockPos q){
        var origin=HouseSavedData.get(server).houseOrigin();if(origin==null)return true;
        for(var h:DomesticLives.HOMES){var b=LabyrinthPlaces.base(origin,h.hall());if(b!=null&&inside(h,q.subtract(b)))return true;}
        return false;
    }
    /** The porter's chair turns a quarter where it stands, both halves, to the next way its open front does not meet a wall. */
    private static void turnTall(ServerPlayer p,BlockPos foot){
        var l=p.serverLevel();var s=l.getBlockState(foot);var top=l.getBlockState(foot.above());
        if(!HallFurnitureBlock.is(s,HallFurnitureBlock.Kind.PORTER_CHAIR)||!HallFurnitureBlock.is(top,HallFurnitureBlock.Kind.PORTER_CHAIR_TOP))return;
        if(TraceRooms.seated(l,foot)||inTheWay(l,foot,s,p)||inTheWay(l,foot.above(),top,p)){PuzzleRooms.say(p,IN_THE_WAY);return;}
        var facing=s.getValue(HallFurnitureBlock.FACING);
        for(int i=0;i<3;i++){
            facing=facing.getClockWise();var front=foot.relative(facing);
            if(!open(l,front)||!open(l,front.above()))continue;
            var turned=s.setValue(HallFurnitureBlock.FACING,facing);var turnedTop=top.setValue(HallFurnitureBlock.FACING,facing);
            // Never swung into a reader standing against it.
            if(Occupancy.traps(l,foot,turned)||Occupancy.traps(l,foot.above(),turnedTop))continue;
            int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
            l.setBlock(foot,turned,flags);l.setBlock(foot.above(),turnedTop,flags);
            // Turned where it stands, it is quiet, as every turn is: nobody in the halls hears it.
            l.playSound(null,foot,SoundEvents.WOOD_HIT,SoundSource.BLOCKS,.9F,.5F);
            return;
        }
        PuzzleRooms.say(p,NO_TURN);
    }
    /**
     * 0.4.824: whether a piece's cell keeps it where it is. Anybody else in the cell does, as before. The reader moving it does only
     * from on top of it or under it: a reader pressed against a small piece stands partly in its cell, beside its body, and a piece
     * pushed or dragged away from them cannot close on them (a turn is asked separately, against its turned body).
     */
    private static boolean inTheWay(ServerLevel l,BlockPos at,BlockState s,ServerPlayer p){
        var cell=new AABB(at);
        if(somebody(l,at,p))return true;
        var body=p.getBoundingBox();if(!body.intersects(cell.expandTowards(0,.01,0)))return false;
        for(var box:s.getCollisionShape(l,at).toAabbs()){var b=box.move(at);
            if(b.minX+1e-3<body.maxX&&b.maxX-1e-3>body.minX&&b.minZ+1e-3<body.maxZ&&b.maxZ-1e-3>body.minZ)return true;}
        return false;
    }
    /**
     * Anybody but this one in a piece's cell, or up on it: a body standing on a table's top has its feet on the top of the cell and
     * no lower, so the cell is reached a hair above its top (0.4.824's review).
     */
    private static boolean somebody(ServerLevel l,BlockPos at,@Nullable Entity except){
        return !l.getEntitiesOfClass(LivingEntity.class,new AABB(at).expandTowards(0,.01,0),e->e!=except&&e.isAlive()&&!e.isSpectator()&&!(e instanceof ArmorStand)).isEmpty();
    }
    private static boolean open(ServerLevel l,BlockPos at){return Chunks.column(l,at)&&l.getBlockState(at).getCollisionShape(l,at).isEmpty();}
    /** A cell a piece may stand under or be moved under: air, or a hall's coats on the wall, which nothing walks into. */
    private static boolean headroom(ServerLevel l,BlockPos at){
        var k=HallFurnitureBlock.kind(l.getBlockState(at));
        return l.isEmptyBlock(at)||k!=null&&k.coats();
    }
    private static void say(ServerPlayer p,boolean table){
        p.displayClientMessage(net.minecraft.network.chat.Component.literal(table?HINT_TABLE:HINT).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),false);
    }
    /** Crouched, a hand low on a table's edge from the square beside it: the reader is put under it, and vanilla keeps them low until they crawl clear. */
    private static boolean crawl(ServerPlayer p,BlockHitResult hit,BlockPos at,boolean table){
        if(!table||!p.isShiftKeyDown()||hit.getLocation().y-at.getY()>=.88)return false;
        return under(p,at,hit.getDirection());
    }
    /**
     * A crouched reader standing in the square on {@code side} of a table or slab is put under it, if there is room; handled either
     * way once they are crouched, on their feet and not held in a pose.
     */
    private static boolean under(ServerPlayer p,BlockPos at,Direction side){
        if(!p.isShiftKeyDown()||!p.onGround()||p.getForcedPose()!=null)return false;
        var l=p.serverLevel();var step=side;
        if(!step.getAxis().isHorizontal()||!p.blockPosition().equals(at.relative(step))
                ||Occupancy.anyone(l,at)||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP))return true;
        var center=Vec3.atBottomCenterOf(at);
        if(!l.noCollision(p,new AABB(center.x-.3,center.y,center.z-.3,center.x+.3,center.y+.6,center.z+.3)))return true;
        p.setPose(net.minecraft.world.entity.Pose.SWIMMING);
        p.teleportTo(l,center.x,center.y,center.z,p.getYRot(),0);
        return true;
    }
    /**
     * Moves a piece one square, or turns it where it stands: within {@code in}, never into a square {@code allowed} refuses, never
     * cutting a way through ({@link #route}). Returns the piece as it now stands and puts where in {@code to}; null if nothing moved.
     */
    private static BlockState move(ServerPlayer p,BlockPos at,BlockState s,boolean table,boolean push,boolean turn,Predicate<BlockPos> in,Predicate<BlockPos> allowed,BlockPos[] moved){
        var l=p.serverLevel();
        if(TraceRooms.seated(l,at)||inTheWay(l,at,s,p)||!headroom(l,at.above())){
            PuzzleRooms.say(p,IN_THE_WAY);return null;
        }
        double dx=p.getX()-at.getX()-.5,dz=p.getZ()-at.getZ()-.5;
        var dir=Math.abs(dx)>=Math.abs(dz)?(dx>0?Direction.EAST:Direction.WEST):(dz>0?Direction.SOUTH:Direction.NORTH);
        var to=turn?at:at.relative(push?dir.getOpposite():dir);
        if(!turn&&(!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP)||!in.test(to)||!clear(l,to)||TraceRooms.seated(l,to)
                ||Occupancy.anyone(l,to)||(table&&joinedExcept(l,to,at))||!allowed.test(to)||!route(l,in,at,to))){
            PuzzleRooms.say(p,"There's no room to move it that way.");return null;
        }
        var next=turn?s.setValue(HorizontalDirectionalBlock.FACING,s.getValue(HorizontalDirectionalBlock.FACING).getClockWise()):s;
        // A turn that would swing the piece into somebody standing against it, the reader turning it included, does not happen.
        if(turn&&Occupancy.traps(l,at,next)){PuzzleRooms.say(p,NO_TURN);return null;}
        int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
        if(!l.setBlock(to,next,flags))return null;
        if(!turn&&!l.setBlock(at,Blocks.AIR.defaultBlockState(),flags)){
            l.setBlock(to,Blocks.AIR.defaultBlockState(),flags);return null;
        }
        if(!turn)HouseCarry.scrape(p,to,heavy(s));
        io.github.knaitoe.theoldesthouse.network.FurnitureSlidePayload.moved(l,at,to);
        l.playSound(null,at,turn?SoundEvents.WOOD_HIT:SoundEvents.WOOD_STEP,SoundSource.BLOCKS,table?1F:.75F,table ? .5F : .6F);
        if(!turn)l.playSound(null,to,SoundEvents.WOOD_PLACE,SoundSource.BLOCKS,.5F,.65F);
        moved[0]=to;return next;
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
    private static boolean heavy(BlockState s){
        if(HallFurnitureBlock.is(s))return s.getValue(HallFurnitureBlock.KIND).moves==HallFurnitureBlock.Moves.HEAVY;
        if(!(s.getBlock() instanceof HouseholdFurnitureBlock))return false;
        return table(s)||s.getValue(HouseholdFurnitureBlock.KIND).name().endsWith("ARMCHAIR");
    }
    private static boolean clear(ServerLevel l,BlockPos at){
        return Chunks.column(l,at)&&l.isEmptyBlock(at)&&headroom(l,at.above())
            &&l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP);
    }
    /** Removing a walkable square must leave all its neighbors connected. The old chair square becomes walkable. Stay within
     * {@code in}. A square is walkable when nothing solid stands in it at the feet or the head (a rug or a little dust is no wall). */
    private static boolean route(ServerLevel l,Predicate<BlockPos> in,BlockPos from,BlockPos to){
        var exits=new HashSet<BlockPos>();
        for(var d:Direction.Plane.HORIZONTAL){
            var n=to.relative(d);if(!n.equals(from)&&in.test(n)&&walkable(l,n))exits.add(n);
        }
        if(exits.isEmpty())return false;
        var seen=new HashSet<BlockPos>();var queue=new ArrayDeque<BlockPos>();
        seen.add(to);seen.add(from);queue.add(from);
        while(!queue.isEmpty()){
            var at=queue.removeFirst();
            for(var d:Direction.Plane.HORIZONTAL){
                var n=at.relative(d);
                if(!seen.add(n)||!in.test(n)||!walkable(l,n))continue;
                if(exits.remove(n)&&exits.isEmpty())return true;
                queue.addLast(n);
            }
        }
        return false;
    }
    private static boolean walkable(ServerLevel l,BlockPos at){
        if(!Chunks.column(l,at)||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP))return false;
        for(int y=0;y<2;y++){var c=at.above(y);var shape=l.getBlockState(c).getCollisionShape(l,c);if(!shape.isEmpty()&&shape.max(Direction.Axis.Y)>.1875)return false;}
        return true;
    }
}
