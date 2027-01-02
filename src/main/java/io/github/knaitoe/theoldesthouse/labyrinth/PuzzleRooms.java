package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.UUID;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * 0.4.199: what the puzzle rooms share. The owner: "a story, some wandering, then a place where the player can stop and work
 * something out. Solving one should make the House feel briefly understandable." Five families (0.4.230 added the air, 0.4.231 doors held open), each an early room that
 * teaches one household mechanism and a deep room that combines it across spaces: Borrowed Light and the lamp rooms, the
 * Service Lift and the twin lifts, the Turning Landing and the turning stair, the drying room and the vent rooms,
 * the cloakroom and the sprung rooms. 0.4.245: the airing rooms build on two deep rooms at once, the vent rooms' air and the sprung
 * rooms' held doors, and are offered only once both are solved.
 *
 * One rhythm for all of them, so they stay rare: a reader is offered a puzzle only after resolving a story since their last
 * puzzle and walking a few halls past it; the offer is shared among the puzzles they could have, never more than one room's
 * worth. Early rooms come from the third crossing and never in the stone; a deep room only once its family's early room is
 * solved, and only from the strange depths. Solved, any of them is now and then just a pleasant room on the way.
 *
 * Nothing in them counts down, hurts, or is used up; a solved room stays solved, for everyone. None is a story: nothing here
 * counts toward the Witness.
 */
public final class PuzzleRooms {
    public enum Family {LIGHT,LIFT,LANDING,AIR,HOLD,FOLD,WINCH,LINE,POWER,WATER,TENSION,SURVEY,RESONANCE,CLOCKWORK,COLD,FEET}
    public enum Puzzle {
        BORROWED_LIGHT(LabyrinthPlace.BORROWED_LIGHT,Family.LIGHT,false,"The door has no handle on this side. The sun beside it is cold."),
        SERVICE_LIFT(LabyrinthPlace.SERVICE_LIFT,Family.LIFT,false,null),
        TURNING_LANDING(LabyrinthPlace.TURNING_LANDING,Family.LANDING,false,null),
        LAMP_ROOMS(LabyrinthPlace.LAMP_ROOMS,Family.LIGHT,true,"The door has no handle on this side. The sun beside it is cold."),
        TWIN_LIFT(LabyrinthPlace.TWIN_LIFT,Family.LIFT,true,null),
        TURNING_STAIR(LabyrinthPlace.TURNING_STAIR,Family.LANDING,true,null),
        // 0.4.230: the House's air (DraftRooms).
        DRAFT_ROOM(LabyrinthPlace.DRAFT_ROOM,Family.AIR,false,"The door is stuck in its frame. It gives a little and settles back, as if it wanted pushing harder than you can."),
        VENT_ROOMS(LabyrinthPlace.VENT_ROOMS,Family.AIR,true,"The door has no handle on this side. Cold air comes around its edges."),
        // 0.4.231: doors that shut themselves, held (TraceRooms, Wedges).
        PROPPED_DOOR(LabyrinthPlace.PROPPED_DOOR,Family.HOLD,false,"The door has no handle on this side. It gives only while the way behind you stands open."),
        SPRUNG_ROOMS(LabyrinthPlace.SPRUNG_ROOMS,Family.HOLD,true,"The door has no handle on this side. It gives only while the way behind you stands open, all of it."),
        // 0.4.245: the two together (docs/AIRING_ROOMS_0_4_245.md): doors held open by the wedge and a dragged chair, and the air they let through. Built on both deep rooms.
        AIRING_ROOMS(LabyrinthPlace.AIRING_ROOMS,Family.AIR,true,"The door has no handle on this side. Cold air comes around its edges.",LabyrinthPlace.VENT_ROOMS,LabyrinthPlace.SPRUNG_ROOMS),
        // 0.4.250: partitions on floor and ceiling tracks (FoldingRooms, docs/FOLDING_ROOMS_0_4_250.md). The far doors are ordinary doors: only the partitions are in the way.
        FOLDING_ROOM(LabyrinthPlace.FOLDING_ROOM,Family.FOLD,false,null),
        FOLDED_ROOMS(LabyrinthPlace.FOLDED_ROOMS,Family.FOLD,true,null),
        // 0.4.251: the window cleaner (WindowCleaner, docs/WINDOW_CLEANER_0_4_251.md), an encounter with no deep room. The far door is
        // behind a staff door the reader cannot open; the cleaner leaves both standing open.
        WINDOW_CLEANER(LabyrinthPlace.WINDOW_CLEANER,Family.WINCH,false,null),
        // 0.4.252: the night operator (NightOperator, docs/NIGHT_OPERATOR_0_4_252.md), an encounter with no deep room.
        NIGHT_OPERATOR(LabyrinthPlace.NIGHT_OPERATOR,Family.LINE,false,"The door has no handle on this side."),
        // 0.4.254: the fuse board (FuseRooms, docs/FUSE_BOARD_0_4_254.md). The far doors are ordinary doors: the shutters are what wait.
        FUSE_ROOM(LabyrinthPlace.FUSE_ROOM,Family.POWER,false,null),
        FUSE_ROOMS(LabyrinthPlace.FUSE_ROOMS,Family.POWER,true,null),
        // 0.4.256: the header tank (HeaderTanks, docs/HEADER_TANK_0_4_256.md), early and deep. The far doors wait for the platform (HeaderTanks.apart).
        HEADER_TANK(LabyrinthPlace.HEADER_TANK,Family.WATER,false,null),
        HEADER_TANKS(LabyrinthPlace.HEADER_TANKS,Family.WATER,true,null),
        // 0.4.306: the tension room (TensionRooms), and 0.4.313 the deep ones (DeepTensionRooms, docs/CABLE_AND_YARD_0_4_313.md). The pit is what waits; 0.4.855: and the door over it, which a hand got to from down there.
        TENSION_ROOM(LabyrinthPlace.TENSION_ROOM,Family.TENSION,false,HeaderTanks.NO_FLOOR),
        TENSION_ROOMS(LabyrinthPlace.TENSION_ROOMS,Family.TENSION,true,HeaderTanks.NO_FLOOR),
        // 0.4.360: the resonant pipes (ResonantPipes, docs/RESONANT_PIPES_0_4_360.md), early and deep. The far door is what waits: its catch is wired to the reeds.
        RESONANT_PIPE(LabyrinthPlace.RESONANT_PIPE,Family.RESONANCE,false,"The door won't give. A catch holds it, wired to the reeds beside it."),
        RESONANT_PIPES(LabyrinthPlace.RESONANT_PIPES,Family.RESONANCE,true,"The door won't give. A catch holds it, wired to the three reeds beside it."),
        // 0.4.361: the settling floor (SettlingFloor, docs/SETTLING_FLOOR_0_4_361.md), the owner's hazard with nothing in it that hurts: built on the air and the traces. The far door waits behind a panel in plaster.
        SETTLING_FLOOR(LabyrinthPlace.SETTLING_FLOOR,Family.AIR,true,"The door has no handle on this side.",LabyrinthPlace.DRAFT_ROOM,LabyrinthPlace.PROPPED_DOOR),
        // 0.4.362: the clockwork attic (Clockwork, docs/CLOCKWORK_ATTIC_0_4_362.md), early and deep. The far doors are ordinary doors, up in the lofts: the ladders are what wait.
        CLOCKWORK_ATTIC(LabyrinthPlace.CLOCKWORK_ATTIC,Family.CLOCKWORK,false,null),
        CLOCKWORK_ATTICS(LabyrinthPlace.CLOCKWORK_ATTICS,Family.CLOCKWORK,true,null),
        // 0.4.363: the cold pantry (ColdPantry, docs/COLD_PANTRY_0_4_363.md), the owner's temperature hazard with nothing in it that hurts. The far door waits frozen until the room has once been warm.
        COLD_PANTRY(LabyrinthPlace.COLD_PANTRY,Family.COLD,false,"The door is frozen fast in its frame. Frost stands thick on the handle."),
        YARD_SURVEY(LabyrinthPlace.YARD_SURVEY,Family.SURVEY,false,null),
        // 0.4.345: the Stock Gate (YardStock, docs/YARD_STOCK_0_4_345.md), reading the yard from above to set its gates from below. The far gate is ordinary: the herd is what waits.
        YARD_STOCK(LabyrinthPlace.YARD_STOCK,Family.SURVEY,true,null),
        // 0.4.358: the Survey Stakes' deeper variant (YardFields.surveyDeep, docs/YARD_FINISHING_0_4_358.md): the stakes line up with a fence that has no gate. The far gate is ordinary: the fence is what waits.
        YARD_SURVEY_DEEP(LabyrinthPlace.YARD_SURVEY_DEEP,Family.SURVEY,true,null),
        // 0.4.383: Feet Up's house later (FeetUpRooms.buildLater, docs/FEET_UP_LATER_0_4_383.md): built on the house where the floor
        // was lava, which is a story, not a puzzle; its attic marks it solved (FeetUp.finish). Offered only to a reader who has
        // been up there themselves (weight).
        FEET_UP_LATER(LabyrinthPlace.FEET_UP_LATER,Family.FEET,true,null,LabyrinthPlace.FEET_UP);
        public final LabyrinthPlace place;public final Family family;public final boolean deep;
        /** What the far door says while the room is unsolved, if the far door itself is what waits. */
        @Nullable final String held;
        /** 0.4.245: the rooms that must be solved first, when not just its family's early room: what it builds on. */
        final List<LabyrinthPlace> after;
        Puzzle(LabyrinthPlace place,Family family,boolean deep,@Nullable String held,LabyrinthPlace... after){this.place=place;this.family=family;this.deep=deep;this.held=held;this.after=List.of(after);}
        /** What must be solved before this room is offered: its family's early room, or (for a room built on others) those rooms. */
        public List<LabyrinthPlace> builtOn(){return !deep?List.of():after.isEmpty()?List.of(early().place):after;}
        public static @Nullable Puzzle of(LabyrinthPlace place){for(var q:values())if(q.place==place)return q;return null;}
        public Puzzle early(){for(var q:values())if(q.family==family&&!q.deep)return q;return this;}
    }
    public static final String STATE="puzzle_rooms_0199";
    /** The shared offer, the occasional return to a solved room, and the halls between. */
    public static final int OFFER=40,REVISIT=1,AFTER=3,AGAIN=6;
    private PuzzleRooms(){}

    public static boolean is(@Nullable LabyrinthPlace place){return place!=null&&Puzzle.of(place)!=null;}
    public static boolean solved(LabyrinthData data,LabyrinthPlace place){return data.state(STATE).getCompound("Solved").getBoolean(place.id());}
    public static boolean solved(MinecraftServer server,LabyrinthPlace place){return solved(LabyrinthData.get(server),place);}
    public static void markSolved(LabyrinthData data,LabyrinthPlace place){var all=data.state(STATE);var solved=all.getCompound("Solved");solved.putBoolean(place.id(),true);all.put("Solved",solved);data.setState(STATE,all);}
    /** Records a room solved for good and tells whoever is in it. Returns whether it was solved just now. */
    public static boolean solve(ServerLevel l,LabyrinthPlace place,String line){
        var data=LabyrinthData.get(l.getServer());if(solved(data,place))return false;markSolved(data,place);
        for(var p:l.players())if(at(p)==place)say(p,line);
        return true;
    }

    // ------------------------------------------------------------------ pacing
    private static CompoundTag own(LabyrinthData data,UUID reader){return data.stateEntry(STATE,reader.toString());}
    /** Whether this puzzle can be had at this depth at all: early rooms before the stone, deep ones from the strange depths once what they build on is solved. */
    static boolean open(LabyrinthData data,Puzzle q,int depth){
        if(depth<AFTER)return false;
        if(q.deep?depth<LabyrinthPacing.STRANGE_DEPTH:depth>=LabyrinthPacing.STONE_DEPTH)return false;
        for(var first:q.builtOn())if(!solved(data,first))return false;
        return true;
    }
    /** A reader's weight for a puzzle room among the gray places. */
    public static int weight(LabyrinthData data,UUID reader,LabyrinthPlace place,int depth){
        var q=Puzzle.of(place);if(q==null||!open(data,q,depth))return 0;
        if(place==LabyrinthPlace.FEET_UP_LATER&&!FeetUp.finished(data,reader))return 0;
        var own=own(data,reader);
        // 0.4.826: the halls they have crossed since the last. It was how much deeper they stood, which they may never do again.
        int since=own.getInt("Visits")==0?depth:own.getInt("Halls");
        if(solved(data,place))return since>=AGAIN?REVISIT:0;
        if(WitnessAccount.count(data,reader)<=own.getInt("Stories")||since<AFTER)return 0;
        int eligible=0;for(var other:Puzzle.values())if(!solved(data,other.place)&&open(data,other,depth))eligible++;
        return Math.max(1,OFFER/Math.max(1,eligible));
    }
    /** A reader arriving anywhere by a door. In any puzzle room the rhythm starts again from here; anywhere else is one more hall since. */
    public static void arrived(ServerPlayer p,LabyrinthPlace place){
        if(p.isSpectator())return;var data=LabyrinthData.get(p.server);var own=own(data,p.getUUID());
        if(!is(place)){
            if(own.getInt("Visits")==0||own.getInt("Halls")>=AGAIN)return;
            own.putInt("Halls",own.getInt("Halls")+1);
        }else{
            own.putInt("Visits",own.getInt("Visits")+1);own.putInt("Stories",WitnessAccount.count(data,p.getUUID()));own.putInt("Halls",0);own.remove("Depth");
            var seen=own.getCompound("Seen");seen.putBoolean(place.id(),true);own.put("Seen",seen);
        }
        data.setStateEntry(STATE,p.getUUID().toString(),own);
    }

    // ------------------------------------------------------------------ the rooms
    /** Which puzzle room a player stands in, if any. */
    public static @Nullable LabyrinthPlace at(ServerPlayer p){
        var origin=HouseSavedData.get(p.server).houseOrigin();
        if(origin==null||!HouseDimensions.isHouseDimension(p.level().dimension()))return null;
        // 0.4.826: three of them stand in the open air, not among the rooms.
        var place=LabyrinthPlaces.placeAt(origin,p.blockPosition());return is(place)&&p.level().dimension().equals(NovelRooms.dimension(place))?place:null;
    }
    public static @Nullable BlockPos base(MinecraftServer server,LabyrinthPlace place){var origin=HouseSavedData.get(server).houseOrigin();return origin==null?null:LabyrinthPlaces.base(origin,place);}
    /** The far door, before its room is solved, when the far door itself is what waits. */
    public static boolean holds(ServerPlayer p,LabyrinthData.Door door){
        for(var q:Puzzle.values())if(q.held!=null&&door.id.equals(q.place.id()+"/far")&&!solved(p.server,q.place)){say(p,q.held);return true;}
        return FoldingRooms.across(p,door)||HeaderTanks.apart(p,door);
    }
    public static BlockPos farDoor(LabyrinthPlace place){return place.doors().stream().filter(d->d.name().equals("far")).findFirst().orElseThrow().rel();}
    /** A far door with no handle on this side: iron, shut, then opened for good. */
    static void ironDoor(ServerLevel l,BlockPos b,LabyrinthPlace place,boolean open){
        var lower=b.offset(farDoor(place));
        var door=Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH).setValue(DoorBlock.HINGE,DoorHingeSide.LEFT).setValue(DoorBlock.OPEN,open);
        l.setBlock(lower,door.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER),FLAGS);
        l.setBlock(lower.above(),door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),FLAGS);
    }
    static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** A room's shell: its walls, floor and ceiling, everything inside it air (and water below {@code waterTop}, if any). */
    static void shell(ServerLevel l,BlockPos b,BoundingBox box,BlockState wall,BlockState floor,BlockState ceiling){
        for(int x=box.minX();x<=box.maxX();x++)for(int z=box.minZ();z<=box.maxZ();z++)for(int y=box.minY();y<=box.maxY();y++){
            boolean inside=x>box.minX()&&x<box.maxX()&&z>box.minZ();
            l.setBlock(b.offset(x,y,z),!inside?wall:y==box.minY()?floor:y==box.maxY()?ceiling:Blocks.AIR.defaultBlockState(),FLAGS);
        }
        front(l,b,box,wall);
    }
    /** The wall behind the way in ({@link LabyrinthBuilder#entrance}) is fifteen wide and nine high. A room that is wider or higher gets the rest of it here. */
    static void front(ServerLevel l,BlockPos b,BoundingBox box,BlockState wall){
        var way=LabyrinthPlaces.localVestibule();int z=box.maxZ()+1;
        for(int x=box.minX();x<=box.maxX();x++)for(int y=box.minY();y<=box.maxY();y++)if(!way.isInside(new BlockPos(x,y,z)))l.setBlock(b.offset(x,y,z),wall,FLAGS);
    }
    static void fill(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){
        for(int x=Math.min(x0,x1);x<=Math.max(x0,x1);x++)for(int y=Math.min(y0,y1);y<=Math.max(y0,y1);y++)for(int z=Math.min(z0,z1);z<=Math.max(z0,z1);z++)l.setBlock(b.offset(x,y,z),s,FLAGS);
    }
    public static void say(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}

    /** A reader's hand on one of the puzzle fittings: handed to the room it is in. */
    public static boolean use(ServerPlayer p,BlockPos pos,BlockState s,double height){
        if(p.isSpectator())return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        var place=LabyrinthPlaces.placeAt(origin,pos);if(place==null)return false;
        var b=LabyrinthPlaces.base(origin,place);var l=p.serverLevel();
        return switch(place){
            case SERVICE_LIFT->ServiceLift.use(p,l,b,pos,s);
            case TURNING_LANDING,TURNING_STAIR->TurningLandings.use(p,l,b,place,pos,s);
            case TWIN_LIFT->TwinLift.use(p,l,b,pos,s);
            default->false;
        };
    }
}
