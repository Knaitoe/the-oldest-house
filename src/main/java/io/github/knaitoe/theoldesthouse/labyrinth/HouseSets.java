package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.house.NoteSurfaceBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 0.4.824, House hands (docs/design/specs/2026-12-20-house-hands-design.md 7.3; the content design, 4.4 to 4.8): the halls'
 * own pieces, where each place keeps them. The plan is authored, not rolled: a fixed list a place, held by a test to the rules
 * below, so a hall dressed in a new world and a hall settled into a standing one agree to the cell.
 *
 * <p>A piece goes in only where the builder left its cells as the plan expects (air with a floor under it; for a loose stone, the
 * hall's own wall stone), once: as the builder finishes the place ({@link #fresh}), or, in a world built before this, by one quiet
 * pass that waits until nobody is near ({@link #settle}). A cell that is not as expected keeps what is there, and the piece is not
 * tried again.
 */
public final class HouseSets {
    private HouseSets(){}
    public static final String STATE="house_sets_0824";

    /** One piece: its kind, its cell (a two-cell piece by its lower cell), the way its front faces, and its place in the plan. */
    public record Piece(Kind kind,BlockPos rel,Direction facing,int set){
        /** The floor cell the piece is worked from: its own, the one under the coats, the one before a loose stone. */
        public BlockPos foot(){
            if(kind.coats())return rel.below();
            if(kind==Kind.LOOSE_STONE)return rel.relative(facing).below();
            return rel;
        }
        /** Whether it stands on the floor and takes its cell; the wall pieces do not. */
        public boolean floor(){return !kind.wall();}
        public BlockState state(){return HallFurnitureBlock.state(kind,facing,set);}
        @Override public String toString(){return kind.name()+" at "+rel.toShortString()+" facing "+facing.getName();}
    }

    // ------------------------------------------------------------------ the plans
    private static final Map<LabyrinthPlace,List<Piece>> PLANS=new EnumMap<>(LabyrinthPlace.class);
    private static Piece p(Kind k,int x,int y,int z,Direction f){return new Piece(k,new BlockPos(x,y,z),f,0);}
    private static void put(LabyrinthPlace place,Piece... pieces){
        var list=new ArrayList<Piece>();for(int i=0;i<pieces.length;i++)list.add(new Piece(pieces[i].kind(),pieces[i].rel(),pieces[i].facing(),i));
        PLANS.put(place,List.copyOf(list));
    }
    static{
        var N=Direction.NORTH;var S=Direction.SOUTH;var E=Direction.EAST;var W=Direction.WEST;
        // The hub: the cabinet against the north wall, the bench one push from it under the sealed window (content design 4.4).
        put(LabyrinthPlace.JUNCTION,p(Kind.HALL_CABINET,4,0,-12,S),p(Kind.SHOE_BENCH,4,0,-10,W));
        // The first halls: one hall thing each, so the corridor itself has a hand.
        put(LabyrinthPlace.STRAIGHT_HALL,p(Kind.HALL_TABLE,2,0,-22,W));
        put(LabyrinthPlace.BENT_HALL,p(Kind.COAT_RAIL,1,1,-19,W));
        put(LabyrinthPlace.CROSS_HALL,p(Kind.UMBRELLA_STAND,3,0,-12,W));
        // The domestic halls: what a hall of a home holds on the way in. Two pushes bring a bench under a hat shelf.
        put(LabyrinthPlace.ALCOVE_HALL,p(Kind.COAT_HOOKS,4,1,-17,W),p(Kind.SHOE_BENCH,4,0,-19,W),p(Kind.UMBRELLA_STAND,4,0,-14,W),p(Kind.HALL_TABLE,-3,0,-31,E));
        put(LabyrinthPlace.OFFSET_HALL,p(Kind.HALL_TABLE,8,0,-25,W),p(Kind.PORTER_CHAIR,3,0,-32,E));
        // The landing's arrivals stand along its west wall, with the cabinet, so the one bench reaches both high shelves.
        put(LabyrinthPlace.SERVICE_LANDING,p(Kind.HALL_CABINET,-8,0,-10,E),p(Kind.SHOE_BENCH,-8,0,-13,E),p(Kind.COAT_HOOKS,-8,1,-19,E),p(Kind.UMBRELLA_STAND,-8,0,-21,E));
        put(LabyrinthPlace.JOGGED_HALL,p(Kind.HALL_TABLE,3,0,-29,W));
        // The coats face a reader arriving at the fork: pockets only.
        put(LabyrinthPlace.FORKED_HALL,p(Kind.COAT_RAIL,0,1,-19,S),p(Kind.PORTER_CHAIR,-11,0,-24,E));
        put(LabyrinthPlace.PILLAR_HALL,p(Kind.HALL_TABLE,-2,0,-12,E),p(Kind.PORTER_CHAIR,2,0,-30,W));
        put(LabyrinthPlace.ZIGZAG_HALL,p(Kind.HALL_TABLE,9,0,-21,W));
        put(LabyrinthPlace.VAULTED_HALL,p(Kind.COAT_HOOKS,3,1,-31,W),p(Kind.SHOE_BENCH,3,0,-33,W),p(Kind.UMBRELLA_STAND,3,0,-29,W),p(Kind.HALL_TABLE,-3,0,-34,E),p(Kind.PORTER_CHAIR,-3,0,-14,E));
        // The stone halls: only what the stone has, and one cache of what somebody carried in and left.
        put(LabyrinthPlace.STONE_LANDING,p(Kind.SUPPLY_CRATE,10,0,-9,W),p(Kind.PACK_FRAME,9,0,-8,N),p(Kind.LOOSE_STONE,-11,1,-10,E),p(Kind.SLAB,-10,0,-20,E));
        put(LabyrinthPlace.STONE_ARCADE,p(Kind.SUPPLY_CRATE,4,0,-17,W),p(Kind.PACK_FRAME,-4,0,-33,E),p(Kind.LOOSE_STONE,5,1,-26,W),p(Kind.SLAB,-4,0,-10,E));
        put(LabyrinthPlace.STONE_GALLERY,p(Kind.PACK_FRAME,3,0,-31,W),p(Kind.LOOSE_STONE,-4,1,-32,E),p(Kind.SLAB,-3,0,-8,E));
        put(LabyrinthPlace.STONE_CROSSING,p(Kind.SUPPLY_CRATE,-4,0,-7,E),p(Kind.LOOSE_STONE,12,1,-22,W),p(Kind.SLAB,-11,0,-22,E));
        put(LabyrinthPlace.STONE_BEND,p(Kind.SUPPLY_CRATE,2,0,-20,W),p(Kind.LOOSE_STONE,-12,1,-28,E),p(Kind.SLAB,-7,0,-30,W));
        // All stair: loose stones only, at the foot of it.
        put(LabyrinthPlace.STONE_DESCENT,p(Kind.LOOSE_STONE,3,-3,-21,W),p(Kind.LOOSE_STONE,-3,-3,-27,E));
        // The themed halls, each along its own theme: the cistern's chain on the walk's edge, over the water; steps in the stacks.
        put(LabyrinthPlace.CISTERN_HALL,p(Kind.CISTERN_CHAIN,-1,0,-13,W));
        put(LabyrinthPlace.STACKS_HALL,p(Kind.LIBRARY_STEPS,3,0,-13,W));
        // The hallway variants: the domestic set in the plaster ones, the stone set in the ashlar ones, on the stair a rail of
        // coats and what stands in the rooms behind it, and the coats alone under the lintels.
        put(LabyrinthPlace.PARALLEL_PASSAGE,p(Kind.COAT_HOOKS,-3,1,-22,E),p(Kind.SHOE_BENCH,-3,0,-24,E),p(Kind.UMBRELLA_STAND,-3,0,-20,E));
        put(LabyrinthPlace.BACK_STAIR,p(Kind.COAT_RAIL,-2,1,-10,E),p(Kind.HALL_CABINET,1,0,-23,S),p(Kind.SHOE_BENCH,-2,0,-21,E),p(Kind.PORTER_CHAIR,5,0,-20,W));
        put(LabyrinthPlace.CROSSED_GALLERIES,p(Kind.LOOSE_STONE,-3,1,-21,E),p(Kind.SLAB,2,0,-24,W));
        put(LabyrinthPlace.THREE_VAULTS,p(Kind.LOOSE_STONE,-7,1,-8,E),p(Kind.SLAB,6,0,-10,W),p(Kind.SUPPLY_CRATE,6,0,-24,W));
        put(LabyrinthPlace.DIVIDING_WALL,p(Kind.COAT_HOOKS,-10,1,-14,E),p(Kind.SHOE_BENCH,-10,0,-16,E),p(Kind.UMBRELLA_STAND,-10,0,-12,E),p(Kind.PORTER_CHAIR,10,0,-30,W));
        put(LabyrinthPlace.LOW_LINTELS,p(Kind.COAT_RAIL,-7,1,-17,E));
    }
    // ------------------------------------------------------------------ cuts in a hall's own wall (slice 6: cover for everyone)
    /** A cut in the wall: a linen cupboard behind its own door in a domestic hall; a bare niche in a stone one (design 7.4). */
    public enum Cut{CUPBOARD,NICHE}
    /** A cut one cell wide and two high into a hall's own wall: its lower cell, and the way from the hall into it. */
    public record Recess(Cut cut,BlockPos rel,Direction facing){
        /** The hall's cell in front of it, where a reader steps in from. */
        public BlockPos front(){return rel.relative(facing.getOpposite());}
        @Override public String toString(){return cut.name()+" at "+rel.toShortString()+" facing "+facing.getName();}
    }
    private static final Map<LabyrinthPlace,Recess> RECESSES=new EnumMap<>(LabyrinthPlace.class);
    private static void cut(LabyrinthPlace place,Cut cut,int x,int y,int z,Direction facing){RECESSES.put(place,new Recess(cut,new BlockPos(x,y,z),facing));}
    static{
        var N=Direction.NORTH;var E=Direction.EAST;var W=Direction.WEST;
        // A linen cupboard in eight domestic halls, along a straight run of wall, away from the hall's own pieces: room for one
        // reader standing, behind a door that shuts (design 7.4).
        cut(LabyrinthPlace.STRAIGHT_HALL,Cut.CUPBOARD,-2,0,-28,W);
        cut(LabyrinthPlace.BENT_HALL,Cut.CUPBOARD,-2,0,-12,W);
        cut(LabyrinthPlace.CROSS_HALL,Cut.CUPBOARD,-2,0,-25,W);
        cut(LabyrinthPlace.ALCOVE_HALL,Cut.CUPBOARD,2,0,-25,E);
        cut(LabyrinthPlace.SERVICE_LANDING,Cut.CUPBOARD,9,0,-19,E);
        cut(LabyrinthPlace.JOGGED_HALL,Cut.CUPBOARD,-2,0,-20,W);
        cut(LabyrinthPlace.ZIGZAG_HALL,Cut.CUPBOARD,2,0,-36,E);
        cut(LabyrinthPlace.PARALLEL_PASSAGE,Cut.CUPBOARD,4,0,-28,E);
        // A niche in every stone hall: one cell deep, two high, no door. Out of every line along the hall, in plain sight of
        // anyone who walks past it.
        cut(LabyrinthPlace.STONE_LANDING,Cut.NICHE,11,0,-21,E);
        cut(LabyrinthPlace.STONE_ARCADE,Cut.NICHE,-5,0,-18,W);
        cut(LabyrinthPlace.STONE_GALLERY,Cut.NICHE,4,0,-18,E);
        cut(LabyrinthPlace.STONE_CROSSING,Cut.NICHE,6,0,-18,N);
        cut(LabyrinthPlace.STONE_BEND,Cut.NICHE,-3,0,-10,W);
        cut(LabyrinthPlace.STONE_DESCENT,Cut.NICHE,3,-4,-17,E);
        cut(LabyrinthPlace.CROSSED_GALLERIES,Cut.NICHE,3,0,-9,E);
        cut(LabyrinthPlace.THREE_VAULTS,Cut.NICHE,-7,0,-30,W);
    }
    /** A place's cut, if it has one: one at most. */
    public static @Nullable Recess recess(LabyrinthPlace place){return RECESSES.get(place);}
    /** The piece a top half belongs to. */
    public static Kind lower(Kind k){return k==Kind.HALL_CABINET_TOP?Kind.HALL_CABINET:k==Kind.PORTER_CHAIR_TOP?Kind.PORTER_CHAIR:k;}
    /** A place's pieces, in their order (the order is each piece's SET). */
    public static List<Piece> plan(LabyrinthPlace place){return PLANS.getOrDefault(place,List.of());}
    /** Every place with pieces or a cut. */
    public static Set<LabyrinthPlace> places(){var out=EnumSet.noneOf(LabyrinthPlace.class);out.addAll(PLANS.keySet());out.addAll(RECESSES.keySet());return out;}
    /**
     * Whether a piece has a high shelf a reader must stand on something to reach: the cabinet's top, and the hat shelf over coats on
     * hooks. Coats hang on hooks under a shelf only where the place has something to stand on; elsewhere (the forked hall, the bent
     * one and the lintels), and on the back stair, they hang from a plain peg rail and are pockets only (content design 4.5).
     */
    public static boolean high(LabyrinthPlace place,Piece q){return q.kind()==Kind.HALL_CABINET||q.kind()==Kind.COAT_HOOKS;}

    // ------------------------------------------------------------------ putting them in
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /**
     * As the builder finishes a place: every piece whose cells are as the plan expects. Returns how many stand. The place is marked
     * done, so the pass for older worlds ({@link #settle}) never runs there and puts a piece back beside one a reader has moved.
     */
    public static int fresh(ServerLevel l,BlockPos base,LabyrinthPlace place){
        var r=recess(place);if(r!=null&&fits(l,base,place,r))carve(l,base,r);
        int n=0;for(var piece:plan(place))if(fits(l,base,piece)){set(l,base,piece);n++;}
        if(PLANS.containsKey(place)||RECESSES.containsKey(place))mark(l.getServer(),place);
        return n;
    }
    /** Whether a cut's two cells are still the builder's own wall, closed round, with a floor under them and the hall open in front. */
    public static boolean fits(ServerLevel l,BlockPos base,LabyrinthPlace place,Recess r){
        for(var q:shell(r))if(!place.room().isInside(q)||!solid(l,base.offset(q)))return false;
        var at=base.offset(r.rel());var front=base.offset(r.front());
        return place.room().isInside(r.rel().above())&&solid(l,at)&&solid(l,at.above())&&free(l,front)&&free(l,front.above());
    }
    /** What closes a cut round: the floor under it, the cell over it, the two behind it and the two at either side. */
    private static List<BlockPos> shell(Recess r){
        var rel=r.rel();var f=r.facing();var cw=f.getClockWise();var ccw=f.getCounterClockWise();
        return List.of(rel.below(),rel.above(2),rel.relative(f),rel.above().relative(f),rel.relative(cw),rel.above().relative(cw),rel.relative(ccw),rel.above().relative(ccw));
    }
    /** The cupboard's door, shut, its front flush with the hall wall; or the niche's two cells emptied. */
    private static void carve(ServerLevel l,BlockPos base,Recess r){
        var at=base.offset(r.rel());
        // Its back is of the hall's own wall: one block behind that there is only the filling of the ground.
        var beside=at.relative(r.facing().getClockWise());
        for(int y=0;y<=1;y++)l.setBlock(at.above(y).relative(r.facing()),l.getBlockState(beside.above(y)),FLAGS);
        if(r.cut()==Cut.CUPBOARD){LabyrinthBuilder.placeDoor(l,at,r.facing(),OrdinaryHallRegistry.CUPBOARD_DOOR.get());LabyrinthBuilder.sill(l,at,r.facing().getOpposite());return;}
        l.setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS);l.setBlock(at.above(),Blocks.AIR.defaultBlockState(),FLAGS);
    }
    /** A whole block that hides what is behind it: not glass, a window, a door, a hatch or a piece. */
    private static boolean solid(ServerLevel l,BlockPos at){
        var s=l.getBlockState(at);
        return s.isCollisionShapeFullBlock(l,at)&&s.canOcclude()&&!s.is(HallRegistry.surface("window_lower"))&&!s.is(HallRegistry.surface("window_upper"))&&!(s.getBlock() instanceof DoorBlock)&&!(s.getBlock() instanceof TrapDoorBlock)&&!s.hasBlockEntity()&&!HallFurnitureBlock.is(s);
    }
    /** Whether the cells a piece takes are as the builder left them for it. */
    public static boolean fits(ServerLevel l,BlockPos base,Piece piece){
        var at=base.offset(piece.rel());
        if(piece.kind()==Kind.LOOSE_STONE)return wallStone(l.getBlockState(at))&&l.getBlockEntity(at)==null&&free(l,base.offset(piece.foot()).above());
        if(!free(l,at))return false;
        if(piece.kind().coats())return sturdy(l,base.offset(piece.foot()).below());
        if(!sturdy(l,at.below()))return false;
        return !piece.kind().tall()||free(l,at.above());
    }
    private static boolean free(ServerLevel l,BlockPos at){return l.getBlockState(at).isAir()&&l.getBlockEntity(at)==null;}
    private static boolean sturdy(ServerLevel l,BlockPos at){return l.getBlockState(at).isFaceSturdy(l,at,Direction.UP);}
    /** The stone halls' own wall stone, plain or weathered: the only stone a loose stone is put in place of. */
    public static boolean wallStone(BlockState s){return s.is(HallRegistry.stone("ashlar"))||s.is(HallRegistry.stone("ashlar_weathered"));}
    private static void set(ServerLevel l,BlockPos base,Piece piece){
        var at=base.offset(piece.rel());l.setBlock(at,piece.state(),FLAGS);
        if(piece.kind().tall())l.setBlock(at.above(),HallFurnitureBlock.state(piece.kind()==Kind.HALL_CABINET?Kind.HALL_CABINET_TOP:Kind.PORTER_CHAIR_TOP,piece.facing(),piece.set()),FLAGS);
    }
    /**
     * A world built before the halls had pieces: one place at a time, only a place that is built, registered and not being carved,
     * and only while nobody is in it or near enough to see it change (the pass {@link DomesticContinuity#tick} trusts). Each place
     * is tried once and marked, whatever went in: no later retry can put a piece back over something a reader has moved there.
     */
    public static void settle(MinecraftServer s){
        if(s instanceof net.minecraft.gametest.framework.GameTestServer||LabyrinthBuilder.isCarving())return;
        var origin=HouseSavedData.get(s).houseOrigin();var d=LabyrinthData.get(s);if(origin==null||!origin.equals(d.builtOrigin()))return;
        var l=s.getLevel(HouseDimensions.INTERIOR);if(l==null)return;
        for(var place:places()){
            if(settled(s,place)||d.door(place.entryDoorId())==null||!LabyrinthBuilder.isPlaceReady(d,place))continue;
            var b=LabyrinthPlaces.base(origin,place);if(b==null||!SceneVacancy.ready(l,HallChanges.area(b,place),48))continue;
            settleOne(l,b,place);return;
        }
    }
    /** Whether a place has had its pieces put in, by the builder or by the pass above: once, for good. */
    public static boolean settled(MinecraftServer s,LabyrinthPlace place){return LabyrinthData.get(s).state(STATE).getBoolean(place.id());}
    /** The pass above for one place, with nobody near: its pieces put in, unless they have been already. Returns whether it ran. */
    public static boolean settleOne(ServerLevel l,BlockPos base,LabyrinthPlace place){
        if(settled(l.getServer(),place))return false;
        fresh(l,base,place);return true;
    }
    private static void mark(MinecraftServer s,LabyrinthPlace place){var d=LabyrinthData.get(s);var state=d.state(STATE);state.putBoolean(place.id(),true);d.setState(STATE,state);}

    // ------------------------------------------------------------------ the rules a plan is held to (content design 4.4)
    /** What the rules read of a finished place: its walked floor (base-relative) and the doors in it that are not the place's own. */
    public record Survey(ServerLevel l,BlockPos base,LabyrinthPlace place,Set<BlockPos> floor,List<BlockPos> doors){}
    /** Reads a finished place, its planned pieces' cells counted open, as the builder left them. */
    public static Survey survey(ServerLevel l,BlockPos base,LabyrinthPlace place){
        var open=new HashSet<BlockPos>();for(var q:plan(place))if(q.floor()){open.add(q.rel());if(q.kind().tall())open.add(q.rel().above());}
        var doors=new ArrayList<BlockPos>();var box=place.room();
        for(var at:BlockPos.betweenClosed(base.offset(box.minX(),box.minY(),box.minZ()),base.offset(box.maxX(),box.maxY(),box.maxZ()))){
            var s=l.getBlockState(at);
            if(s.getBlock() instanceof DoorBlock&&!(s.getBlock() instanceof CupboardDoorBlock)&&s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER)doors.add(at.subtract(base));
        }
        return new Survey(l,base,place,walk(l,base,place,open),doors);
    }
    /**
     * The floor a reader can walk in a finished place, base-relative: from just inside the entry, a cell at a time on the level or a
     * step up or down, through doors, over anything without a body, never onto a piece; the given cells count as open.
     */
    public static Set<BlockPos> walk(ServerLevel l,BlockPos base,LabyrinthPlace place,Set<BlockPos> open){
        var box=place.room();var seen=new HashSet<BlockPos>();var queue=new ArrayDeque<BlockPos>();var start=new BlockPos(0,0,-1);
        seen.add(start);queue.add(start);
        while(!queue.isEmpty()){
            var at=queue.poll();
            for(var side:Direction.Plane.HORIZONTAL)for(int dy=-1;dy<=1;dy++){
                var next=at.relative(side).above(dy);
                if(seen.contains(next)||!box.isInside(next))continue;
                if(!passable(l,base,next,open)||!passable(l,base,next.above(),open))continue;
                if(dy==1&&!passable(l,base,at.above(2),open))continue;
                // A planned piece's cell is open to walk through, never stood on.
                var under=base.offset(next.below());if(open.contains(next.below())||l.getBlockState(under).getCollisionShape(l,under).isEmpty())continue;
                seen.add(next);queue.add(next);
            }
        }
        return seen;
    }
    private static boolean passable(ServerLevel l,BlockPos base,BlockPos rel,Set<BlockPos> open){
        if(open.contains(rel))return true;var at=base.offset(rel);var s=l.getBlockState(at);
        return s.getCollisionShape(l,at).isEmpty()||s.getBlock() instanceof DoorBlock&&!(s.getBlock() instanceof CupboardDoorBlock);
    }
    /** Why a piece may not stand where it is, or null: the rules of the content design's 4.4, against the place as the builder left it. */
    public static @Nullable String why(Survey c,Piece piece){
        var l=c.l();var base=c.base();var place=c.place();var foot=piece.foot();var rel=piece.rel();var face=piece.facing();var back=face.getOpposite();
        if(!place.room().isInside(rel))return "outside the room";
        if(!c.floor().contains(foot))return "not on the walked floor";
        switch(piece.kind()){
            case LOOSE_STONE->{var st=own(c,rel);if(!wallStone(st)&&!HallFurnitureBlock.is(st,Kind.LOOSE_STONE)&&!HallFurnitureBlock.is(st,Kind.LOOSE_STONE_DRAWN))return "not the hall's own stone";}
            case CISTERN_CHAIN->{var over=foot.relative(face);if(c.floor().contains(over)||!own(c,over).getCollisionShape(l,base.offset(over)).isEmpty())return "not over an open edge";
                var drop=own(c,over.below());if(!drop.getCollisionShape(l,base.offset(over.below())).isEmpty())return "nothing below the edge for the chain";}
            default->{
                if(!clear(c,rel))return "its cell is taken";
                if(!wall(c,rel.relative(back)))return "no wall behind it";
                if(piece.kind().tall()&&(!clear(c,rel.above())||!wall(c,rel.above().relative(back))))return "no room or no wall for its top";
            }
        }
        for(var d:place.doors())if(manhattan(d.rel(),foot)<4)return "within four of the "+d.name()+" door";
        for(var d:c.doors())if(manhattan(d,foot)<4)return "within four of the door at "+d.toShortString();
        if(Math.abs(foot.getX())<=1&&foot.getZ()>=-3)return "on the entry's way in";
        if(place==LabyrinthPlace.JUNCTION&&chebyshev(foot,new BlockPos(0,0,-9))<=1)return "where a reader wakes";
        var owned=owned(c,foot);if(owned!=null)return owned;
        if(piece.kind()!=Kind.CISTERN_CHAIN)for(int k=1;k<=(piece.kind()==Kind.LOOSE_STONE?1:2);k++)if(!c.floor().contains(foot.relative(face,k)))return "no room before it";
        for(int dy=1;dy<=6;dy++){var s=own(c,foot.above(dy));if(s.is(Blocks.LANTERN)||s.is(Blocks.CHAIN)||s.getBlock() instanceof NoteSurfaceBlock||s.getBlock() instanceof HallChangeBlock)return "under a lamp or a paper";}
        for(var side:Direction.Plane.HORIZONTAL)if(HouseSitting.isSeat(own(c,foot.relative(side))))return "beside a seat";
        return null;
    }
    /** What another of the House's systems keeps: a hall's own change, a home's pieces and its opening, a fragment of a room. */
    private static @Nullable String owned(Survey c,BlockPos foot){
        var place=c.place();
        if(HallChanges.PLACES.contains(place)&&chebyshev(HallChanges.position(c.base(),place).subtract(c.base()),foot)<=2)return "by the hall's own change";
        for(var d:DomesticDisturbances.candidates(c.l(),c.base(),place))if(chebyshev(d.at(),foot)<=1)return "where a home's piece may fall";
        for(var h:DomesticLives.HOMES)if(h.hall()==place){
            if(foot.getX()>=h.x0()-1&&foot.getX()<=h.x1()+1&&foot.getZ()>=h.z0()-1&&foot.getZ()<=h.z1()+1)return "in a home";
            if(chebyshev(h.opening(),foot)<=2)return "by a home's opening";
        }
        if(DomesticHallUpgrade.inFragment(place,foot))return "in a fragment";
        return null;
    }
    private static BlockState own(Survey c,BlockPos rel){return c.l().getBlockState(c.base().offset(rel));}
    /** A cell the builder left empty, or one of the plan's own pieces. */
    private static boolean clear(Survey c,BlockPos rel){var s=own(c,rel);return s.isAir()||HallFurnitureBlock.is(s);}
    /** A wall a piece stands against: a whole block that hides what is behind it, not glass, a window, a door or a hatch. */
    private static boolean wall(Survey c,BlockPos rel){return solid(c.l(),c.base().offset(rel));}
    /**
     * Why a cut may not be where it is, or null: two cells of the hall's own wall, closed round by it, opening off the walked floor, and
     * kept from the doors, the way in and what other systems keep, as a piece is.
     */
    public static @Nullable String why(Survey c,Recess r){
        var place=c.place();var front=r.front();
        for(var q:shell(r))if(!place.room().isInside(q)||!wall(c,q))return "not closed round by the hall's own wall";
        for(var q:List.of(r.rel(),r.rel().above()))if(!place.room().isInside(q)||!cutCell(c,r,q))return "not cut from the hall's own wall";
        if(!c.floor().contains(front)||!own(c,front.above()).isAir())return "not off the walked floor";
        for(var d:place.doors())if(manhattan(d.rel(),front)<4)return "within four of the "+d.name()+" door";
        for(var d:c.doors())if(manhattan(d,front)<4)return "within four of the door at "+d.toShortString();
        if(Math.abs(front.getX())<=1&&front.getZ()>=-3)return "on the entry's way in";
        if(place==LabyrinthPlace.JUNCTION&&chebyshev(front,new BlockPos(0,0,-9))<=1)return "where a reader wakes";
        var owned=owned(c,front);if(owned==null)owned=owned(c,r.rel());
        return owned;
    }
    /** A cut's cell as the builder left it, or as the cut made it. */
    private static boolean cutCell(Survey c,Recess r,BlockPos q){var s=own(c,q);return wall(c,q)||(r.cut()==Cut.CUPBOARD?s.getBlock() instanceof CupboardDoorBlock:s.isAir());}
    public static int manhattan(BlockPos a,BlockPos b){return Math.abs(a.getX()-b.getX())+Math.abs(a.getZ()-b.getZ());}
    public static int chebyshev(BlockPos a,BlockPos b){return Math.max(Math.abs(a.getX()-b.getX()),Math.abs(a.getZ()-b.getZ()));}

    /** Everywhere a piece of this kind could stand in a finished place by the rules, for authoring a plan. */
    public static List<Piece> candidates(Survey c,Kind k){
        var out=new ArrayList<Piece>();
        for(var f:c.floor())for(var d:Direction.Plane.HORIZONTAL){
            var q=switch(k){case COAT_HOOKS,COAT_RAIL->new Piece(k,f.above(),d,0);case LOOSE_STONE->new Piece(k,f.above().relative(d.getOpposite()),d,0);default->new Piece(k,f,d,0);};
            if(why(c,q)==null)out.add(q);
        }
        out.sort(java.util.Comparator.comparingInt((Piece q)->q.rel().getZ()).reversed().thenComparingInt(q->q.rel().getX()));
        return out;
    }

    /** Everywhere a cut could be made in a finished place by the rules, clear of the plan's pieces, for authoring. */
    public static List<Recess> candidates(Survey c,Cut cut){
        var out=new ArrayList<Recess>();
        for(var f:c.floor())for(var d:Direction.Plane.HORIZONTAL){
            var r=new Recess(cut,f.relative(d),d);
            if(why(c,r)==null&&plan(c.place()).stream().noneMatch(q->manhattan(q.foot(),r.rel())<=2))out.add(r);
        }
        out.sort(java.util.Comparator.comparingInt((Recess q)->q.rel().getZ()).reversed().thenComparingInt(q->q.rel().getX()));
        return out;
    }

    /** Everything wrong with a finished place's pieces, read after the builder put them in; empty when the plan keeps every rule. */
    public static List<String> problems(ServerLevel l,BlockPos base,LabyrinthPlace place){
        var out=new ArrayList<String>();var plan=plan(place);var c=survey(l,base,place);
        for(var q:plan){
            var s=l.getBlockState(base.offset(q.rel()));
            if(!s.equals(q.state()))out.add(q+" does not stand (the cell holds "+s+")");
            else if(q.kind().tall()&&!HallFurnitureBlock.is(l.getBlockState(base.offset(q.rel().above()))))out.add(q+" stands without its top");
            var why=why(c,q);if(why!=null)out.add(q+": "+why);
        }
        long floors=plan.stream().filter(Piece::floor).count();
        if(floors>4||plan.size()-floors>2+(plan.stream().filter(q->q.kind()==Kind.LOOSE_STONE).count()>0?1:0))out.add("more pieces than a hall holds");
        for(var q:plan)if(high(place,q)&&plan.stream().noneMatch(r->r.kind().standOn()>0&&manhattan(r.foot(),q.foot())>=2&&manhattan(r.foot(),q.foot())<=6))
            out.add(q+": nothing to stand on two to six cells from its high shelf");
        for(var a:plan)for(var b:plan)if(a.set()<b.set()&&a.floor()&&b.floor()&&a.facing()==b.facing().getOpposite()&&chebyshev(a.foot(),b.foot())<3)
            out.add(a+" and "+b+" narrow a passage from both sides");
        // Nothing cut off: with the pieces in, every door's way on and every other cell of the floor is still walked to.
        var after=walk(l,base,place,Set.of());var taken=new HashSet<BlockPos>();for(var q:plan)if(q.floor())taken.add(q.rel());
        for(var cell:c.floor())if(!taken.contains(cell)&&!after.contains(cell)){out.add("the pieces cut off "+cell.toShortString());break;}
        for(var d:place.doors())if(!d.name().equals("entry")&&!after.contains(d.rel().relative(d.facing())))out.add("the way on to the "+d.name()+" door is cut off");
        // The cut: made, by the rules, and nothing of the plan within two of it, as a hand's drag is kept off (HouseHands.kept).
        var r=recess(place);
        if(r!=null){
            var s=l.getBlockState(base.offset(r.rel()));
            if(r.cut()==Cut.CUPBOARD?!(s.getBlock() instanceof CupboardDoorBlock):!s.isAir())out.add(r+" is not cut (the cell holds "+s+")");
            var why=why(c,r);if(why!=null)out.add(r+": "+why);
            for(var q:plan)if(manhattan(q.foot(),r.rel())<=2)out.add(q+" stands in the way of the "+r);
        }
        return out;
    }
}
