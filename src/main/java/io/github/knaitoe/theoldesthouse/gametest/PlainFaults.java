package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * 0.4.836 (docs/PLAIN_FAULTS_0_4_836.md): mistakes in the building itself, looked for in every place that is built (BuiltPlacesTests). Four
 * rules go for them all: the floor of a doorway is not a block of the wall it is cut in; a flight of stairs rises the way it faces and ends
 * level with where it leads; a lectern with a book on it does not turn its back to whoever comes in; and the two halves of a bathtub are
 * put together at their open ends. After those, spots of single places that had been wrong and that no rule would find.
 */
final class PlainFaults {
    private PlainFaults(){}

    private static final String BACK="a lectern with its back to whoever comes in",TUB="half a bathtub open to the room";
    private static final String STEP="a wall's own block for the floor of a doorway",SILL="what the wall stands on for the floor of an opening",DOWN="stairs that face down their own flight",SHORT="a last step a whole block high",ON_END="a beam of logs that stand on end",UNHUNG="a piece that hangs on a wall with no wall behind it",WOOL="squares of the game's own wool for a rug",HOLE="a square hole in a rug";
    /** Doorsteps, sills and thresholds that are meant to be of the wall, by their block; and where one is meant to climb. */
    private static final Map<String,Set<String>> MEANT=Map.ofEntries(
            // Ashlar blocks set in a floor of flags; the flags before a manor's door; a threshold of stone in a hedge, at a pump room, in a garden wall,
            // under the door of a fieldstone cottage.
            Map.entry("BORRASCA",Set.of("cobblestone")),
            Map.entry("STONE_BEND",Set.of("hall_stone_ashlar")),Map.entry("STONE_GALLERY",Set.of("hall_stone_ashlar")),Map.entry("STONE_LANDING",Set.of("hall_stone_ashlar")),Map.entry("SPHINX_STAIR",Set.of("sphinx_ashlar")),
            Map.entry("BLY_ROUTE",Set.of("manor")),Map.entry("LAST_CROSSING",Set.of("stone_bricks")),Map.entry("PLACE_FOR_YOU",Set.of("mossy_stone_bricks","pfy_tile")),
            // The rim of a tank under the door out; a pocket of air in a shaft's wall.
            // And the bed of the flooded passage, under the floor whose flags it is laid with.
            Map.entry("FLOODED_PASSAGE",Set.of("hall_stone_flags","hall_stone_flags_worn")),
            Map.entry("HEADER_TANK",Set.of("tank_brick")),Map.entry("HEADER_TANKS",Set.of("tank_brick")),Map.entry("RISING_STAIR",Set.of("trial_rising_wall")),
            // A plank before a gate, and a plank and a stone under the two doors that open on a trodden path; window sills one can get up on; a recess in a wall; the ward's ivory tiles; the station's dock.
            Map.entry("YARD_REUNION",Set.of("spruce_planks")),Map.entry("GOATMAN",Set.of("spruce_planks")),Map.entry("THE_DRAWING",Set.of("mossy_stone_bricks")),Map.entry("YARD_TURNAROUND",Set.of("spruce_planks")),Map.entry("SECOND_PERSON",Set.of("sp_kitchen","sp_paper")),
            Map.entry("SERVICE_LIFT",Set.of("puzzle_shell_plaster")),Map.entry("WHALE",Set.of("institute_fixture")),Map.entry("STARWARD",Set.of("tether_station")),
            // The way over the furniture has a jump in it; and the brake stands on the landing beside the last tread.
            Map.entry("FEET_UP",Set.of(SHORT)),Map.entry("TRUANT_LIFT",Set.of(SHORT)));

    /** The same for wider and lined openings: the stone or slab a building stands on, under its outer doors; two fireplaces' beds; a floor of tiles in two colors; rock. */
    private static final Map<String,Set<String>> STEPS=Map.ofEntries(
            Map.entry("BORRASCA",Set.of("stone_bricks")),Map.entry("ELK_LOT",Set.of("cobblestone")),Map.entry("BARN_WELL",Set.of("cobblestone")),Map.entry("WAY_OUT",Set.of("cobblestone")),
            Map.entry("ZAMPANO_COURTYARD",Set.of("stone_bricks")),Map.entry("HOTEL_GROUNDS",Set.of("stone_bricks")),Map.entry("THE_LIST",Set.of("list_slab")),Map.entry("THREE_VAULTS",Set.of("hall_stone_ashlar")),
            // The dining room's own boards run on under its door, with a rug let into them a block behind it.
            Map.entry("STAIR_DINING",Set.of("household_dark_boards")),
            Map.entry("SEANCE",Set.of("polished_andesite")),Map.entry("FLOORBOARDS",Set.of("brown_terracotta")),Map.entry("QUIET_SUNROOM",Set.of("terracotta")),Map.entry("PITT",Set.of("pitt_limestone")));

    /** Nobody comes into these two by a door: whoever is taken there finds themselves in the passenger's seat of a car. */
    private static final Set<String> SEATED=Set.of("STAIR_CAR","STAIR_DRIVE");

    /** Before a place's way on, at its last paper and its first, and before each of its doors: from the way in, nobody comes to what a story opens only later. */
    static List<BlockPos> elsewhere(BlockPos b,LabyrinthPlace place){
        var ends=new ArrayList<BlockPos>();var on=OnwardDoors.lower(b,place);if(on!=null)ends.add(on);
        if(LiteraryRooms.isLiterary(place)){ends.add(b.offset(LiteraryRooms.ending(place)));ends.add(b.offset(LiteraryRooms.source(place)));}
        for(var spec:place.doors())ends.add(b.offset(spec.rel()));
        var out=new ArrayList<BlockPos>();for(var at:ends){out.add(at);for(var d:Direction.Plane.HORIZONTAL)out.add(at.relative(d));}
        return out;
    }

    /** What goes for every place, looked at from wherever one can walk to from {@code wayIn}, where whoever comes in stands, and from where else one may come to stand. */
    static void rules(ServerLevel l,BlockPos b,String place,BlockPos wayIn,BoundingBox own,Set<ChunkPos> chunks,List<BlockPos> elsewhere,List<String> wrong){
        var from=new ArrayList<>(List.of(wayIn,b,b.offset(0,0,-1),b.offset(0,0,-2)));
        var found=new TreeMap<String,List<String>>();var meant=MEANT.getOrDefault(place,Set.of());
        // 0.4.850: from where whoever comes in stands. This had begun a step and two steps inside as well, and so beyond the rock that stood right behind the Preserved Cave's door.
        var walk=OnFoot.from(l,own,wayIn);
        if(walk.reached().stream().filter(spot->spot.z()<b.getZ()).count()<4){
            if(!SEATED.contains(place))wrong.add(place+": nobody gets into it from its door");
            walk=OnFoot.from(l,own,from.toArray(new BlockPos[0]));
        }
        stands(l,b,own,chunks,walk,found);beams(l,b,own,chunks,found);wool(l,b,own,chunks,found);holes(l,b,own,chunks,found);
        HallFaults.rules(l,b,place,own,chunks,wrong);
        if(!elsewhere.isEmpty()){from.addAll(elsewhere);walk=OnFoot.from(l,own,from.toArray(new BlockPos[0]));}
        var seen=new HashSet<BlockPos>();var stood=new HashSet<BlockPos>();
        for(var spot:walk.reached()){
            var under=BlockPos.containing(spot.x()+.5,spot.y()-.02,spot.z()+.5);stood.add(under);
            var at=BlockPos.containing(spot.x()+.5,spot.y()+.01,spot.z()+.5);if(!walk.carried(spot)||!under.equals(at.below())||!whole(l,under)||!seen.add(at))continue;
            var laid=l.getBlockState(under);if(ground(laid)||meant.contains(id(laid)))continue;
            for(var in:List.of(Direction.NORTH,Direction.EAST)){
                boolean wall=true,same=false;
                for(var side:List.of(in.getClockWise(),in.getCounterClockWise()))for(int y=0;y<=1;y++){
                    var beside=at.relative(side).above(y);var s=l.getBlockState(beside);wall&=whole(l,beside)||s.getBlock() instanceof DoorBlock;same|=s.is(laid.getBlock());}
                if(wall&&same&&!l.getBlockState(under.relative(in)).is(laid.getBlock())&&!l.getBlockState(under.relative(in.getOpposite())).is(laid.getBlock()))found.computeIfAbsent(STEP+", "+id(laid),k->new ArrayList<>()).add(rel(at,b));
                // A board across a doorway is a threshold.
                else if(!laid.is(BlockTags.PLANKS)&&!STEPS.getOrDefault(place,Set.of()).contains(id(laid))&&opening(l,at,in,laid.getBlock()))found.computeIfAbsent(SILL+", "+id(laid),k->new ArrayList<>()).add(rel(at,b));
            }
        }
        for(var at:stood){
            var s=l.getBlockState(at);if(!(s.getBlock() instanceof StairBlock)||s.getValue(StairBlock.HALF)!=Half.BOTTOM)continue;
            var rises=s.getValue(StairBlock.FACING);var next=at.relative(rises).above();
            if(tread(l,at.relative(rises.getOpposite()).above(),rises)&&!tread(l,next,rises)&&free(l,at.above()))found.computeIfAbsent(DOWN,k->new ArrayList<>()).add(rel(at,b));
            if(!meant.contains(SHORT)&&tread(l,at.relative(rises.getOpposite()).below(),rises)&&whole(l,at.relative(rises))&&whole(l,next)&&free(l,next.above())&&free(l,next.above(2))&&free(l,at.above(3)))found.computeIfAbsent(SHORT,k->new ArrayList<>()).add(rel(at,b));
        }
        found.forEach((what,where)->wrong.add(place+" has "+what+": "+where.size()+" "+String.join(" ",where.subList(0,Math.min(6,where.size())))));
    }

    /**
     * The same for an opening of up to five blocks in a wall one or two thick, and for one whose jambs are lined with another block than the
     * wall is made of: under it lies what the wall beside it stands on, and there is another floor before it and behind.
     */
    private static boolean opening(ServerLevel l,BlockPos at,Direction in,Block laid){
        int wide=1;
        for(var side:List.of(in.getClockWise(),in.getCounterClockWise())){
            int k=1;while(k<=5&&!jamb(l,at.relative(side,k)))k++;
            if(k>5||!l.getBlockState(at.relative(side,k).below()).is(laid))return false;wide+=k-1;
        }
        var under=at.below();int on=1,back=1;while(on<=2&&l.getBlockState(under.relative(in,on)).is(laid))on++;while(back<=2&&l.getBlockState(under.relative(in.getOpposite(),back)).is(laid))back++;
        if(wide>5||on+back>3||!whole(l,under.relative(in,on))||!whole(l,under.relative(in.getOpposite(),back)))return false;
        for(int y=2;y<=5;y++)if(whole(l,at.above(y)))return !whole(l,at.above(y).relative(in,on))||!whole(l,at.above(y).relative(in.getOpposite(),back));
        return false;
    }
    private static boolean jamb(ServerLevel l,BlockPos at){return whole(l,at)&&whole(l,at.above());}

    private static void stands(ServerLevel l,BlockPos b,BoundingBox own,Set<ChunkPos> chunks,OnFoot walk,Map<String,List<String>> found){
        // Which cell is come to when: the nearer to the door, the sooner.
        var when=new HashMap<BlockPos,Integer>();for(var spot:walk.reached())if(walk.carried(spot))when.putIfAbsent(BlockPos.containing(spot.x()+.5,spot.y()+.3,spot.z()+.5),when.size());
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->s.is(Blocks.LECTERN)||s.getBlock() instanceof HouseReadPropBlock))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);var at=new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    if(s.is(Blocks.LECTERN)&&s.getValue(LecternBlock.HAS_BOOK)){
                        int front=first(when,at.relative(s.getValue(LecternBlock.FACING))),back=first(when,at.relative(s.getValue(LecternBlock.FACING).getOpposite()));
                        if(back<front)found.computeIfAbsent(BACK,k->new ArrayList<>()).add(rel(at,b));
                    }
                    if(!(s.getBlock() instanceof HouseReadPropBlock))continue;var part=s.getValue(HouseReadPropBlock.PART);var faces=s.getValue(HorizontalDirectionalBlock.FACING);
                    if(HouseReadAudit.onNothing(l,at,s))found.computeIfAbsent(UNHUNG+", "+part.getSerializedName(),k->new ArrayList<>()).add(rel(at,b));
                    if(part!=HouseReadPropBlock.Part.TUB_HEAD&&part!=HouseReadPropBlock.Part.TUB_FOOT)continue;boolean head=part==HouseReadPropBlock.Part.TUB_HEAD;
                    var other=l.getBlockState(at.relative(head?faces.getClockWise():faces.getCounterClockWise()));
                    if(!(other.getBlock() instanceof HouseReadPropBlock)||other.getValue(HouseReadPropBlock.PART)!=(head?HouseReadPropBlock.Part.TUB_FOOT:HouseReadPropBlock.Part.TUB_HEAD)||other.getValue(HorizontalDirectionalBlock.FACING)!=faces)
                        found.computeIfAbsent(TUB,k->new ArrayList<>()).add(rel(at,b));
                }
            }
        }
    }
    /** 0.4.845: the logs of a beam lie along it. In five places they had stood on end, and a beam was a row of sawn-off posts with their rings to the floor. */
    private static void beams(ServerLevel l,BlockPos b,BoundingBox own,Set<ChunkPos> chunks,Map<String,List<String>> found){
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(PlainFaults::onEnd))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);var at=new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    // What stands behind the way in is laid anew at every arrival.
                    if(!onEnd(s)||!own.isInside(at)||at.getZ()>b.getZ())continue;
                    for(var along:List.of(Direction.EAST,Direction.SOUTH))if(over(l,at,s)&&over(l,at.relative(along),s)&&over(l,at.relative(along.getOpposite()),s)){found.computeIfAbsent(ON_END+", "+id(s),k->new ArrayList<>()).add(rel(at,b));break;}
                }
            }
        }
    }
    /** 0.4.846: a rug is woven as one, with its border where it ends: no squares of the game's own wool lie side by side on a floor. */
    private static void wool(ServerLevel l,BlockPos b,BoundingBox own,Set<ChunkPos> chunks,Map<String,List<String>> found){
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->s.getBlock() instanceof WoolCarpetBlock))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);var at=new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    if(s.getBlock() instanceof WoolCarpetBlock&&own.isInside(at))found.computeIfAbsent(WOOL+", "+id(s),k->new ArrayList<>()).add(rel(at,b));
                }
            }
        }
    }
    /** 0.4.846: and it goes on under whatever stands on it. The cell of a chair or a table on legs had been a square hole in the rug, down to the boards. */
    private static void holes(ServerLevel l,BlockPos b,BoundingBox own,Set<ChunkPos> chunks,Map<String,List<String>> found){
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->s.getBlock() instanceof WovenRugBlock))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);var at=new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);if(!(s.getBlock() instanceof WovenRugBlock)||!own.isInside(at))continue;
                    for(var d:Direction.Plane.HORIZONTAL){
                        // Where the rug ends it has its border; whatever covers a whole cell of the floor hides what lies there.
                        var next=at.relative(d);var on=l.getBlockState(next);var under=l.getBlockState(next.below());
                        if(s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d))||on.getBlock() instanceof WovenRugBlock&&on.getValue(WovenRugBlock.WEAVE)==s.getValue(WovenRugBlock.WEAVE)
                            ||under.getBlock() instanceof WovenRugFloorBlock&&under.getValue(WovenRugFloorBlock.WEAVE)==s.getValue(WovenRugBlock.WEAVE)||Block.isFaceFull(on.getShape(l,next),Direction.DOWN))continue;
                        var cells=found.computeIfAbsent(HOLE+", under "+id(on),k->new ArrayList<>());if(!cells.contains(rel(next,b)))cells.add(rel(next,b));
                    }
                }
            }
        }
    }
    /** A log that stands upright; the kinds with bark all round look the same whichever way they lie. */
    private static boolean onEnd(BlockState s){return s.is(BlockTags.LOGS)&&s.hasProperty(RotatedPillarBlock.AXIS)&&s.getValue(RotatedPillarBlock.AXIS)==Direction.Axis.Y&&!id(s).matches(".*_(wood|hyphae)");}
    private static boolean over(ServerLevel l,BlockPos at,BlockState s){return l.getBlockState(at)==s&&l.getBlockState(at.below()).isAir();}
    /** When somebody first stands there on the lectern's own floor or a step lower; whoever has got up on a rail beside it does not count. */
    private static int first(Map<BlockPos,Integer> when,BlockPos at){int first=Integer.MAX_VALUE;for(int y=-1;y<=0;y++)first=Math.min(first,when.getOrDefault(at.above(y),Integer.MAX_VALUE));return first;}

    /** 0.4.840: the parlors' walls had been one piece with a whole little wall drawn into it, and stood in stripes from the floor up and over the ceiling. */
    private static void parlor(Here here,int x,int y,int z){here.reads("one course of paneling along the floor","hazard_piece","kind=parlour_wall,stage=1",x,y,z);here.reads("and paper over it","hazard_piece","kind=parlour_wall,stage=0",x,y+1,z);}
    private static void lined(Here here,LabyrinthPlace place){here.reads("a ceiling of its own","hazard_piece","kind=parlor_ceiling,stage=0",3,top(place)+1,-5);here.reads("a floor of boards","hazard_piece","kind=parlor_floor,stage=0",5,-1,-5);}
    /** Spots of single places. */
    static void look(ServerLevel l,BlockPos origin,BlockPos b,LabyrinthPlace place,List<String> wrong){
        var here=new Here(l,b,place,wrong);
        switch(place){
            // Walls inside the hazard rooms that stopped a block or two short of the ceiling, and a maze one could walk round.
            case UNWATCHED_MAZE->{here.filled("nothing but wall round the maze",-15,0,-33,-13,4,-2);here.filled("nothing but wall round the maze",13,0,-33,15,4,-2);here.filled("the maze's walls up to its ceiling",-12,4,-27,12,4,-3);}
            case HEAVY_AND_LIGHT->here.filled("the wall between the heavy room and the light one",-6,3,-22,6,top(place),-22);
            case NESTED_ROOMS->{for(int z:new int[]{-9,-18,-27,-39}){here.filled("the wall between two parlors",-6,3,z,6,top(place),z);parlor(here,3,0,z);}parlor(here,-7,0,-5);parlor(here,7,0,-33);parlor(here,-3,0,0);parlor(here,3,0,-43);lined(here,place);}
            case DUPLICATE_ROOMS->{for(int z:new int[]{-16,-30}){here.filled("the wall between two of the rooms",-6,3,z,6,top(place),z);parlor(here,4,0,z);}parlor(here,-7,0,-9);parlor(here,-3,0,-43);lined(here,place);}
            // And up the counting stair each landing has the same course beside its door.
            case COUNTING_STAIR->{parlor(here,-6,0,-9);parlor(here,-3,0,-47);for(int i=1;i<=7;i++)parlor(here,6,i*2,-4-i*6);lined(here,place);}
            // The boards show where the floor listens.
            case QUIET_HALL->{for(int z=-5;z>=-37;z-=4)here.reads("the boards over a listening spot","hazard_piece","kind=sculk_boards,stage=1",0,-1,z);here.reads("the boards beside it","hazard_piece","kind=sculk_boards,stage=0",1,-1,-5);
                here.reads("a lamp before the far door","hazard_piece","kind=heat_lamp,stage=0",0,top(place),-41);}
            case RECEDING_HALL->here.filled("the ceiling down to the end that recedes",-2,4,-65,2,4,-1);
            case LAST_SCONCE->here.filled("the pier down the middle",-1,0,-25,1,top(place),-12);
            case RETURN_AIR->{for(int[] at:new int[][]{{-3,-9},{3,-17},{-3,-25}})here.filled("the wall across from a vent",at[0],0,at[1]-2,at[0],3,at[1]+2);}
            case SETTLING_CELLAR->{for(int[] at:new int[][]{{1,-6},{-1,-15},{1,-24}})here.filled("a wall of the cellar",Math.min(0,at[0]*5),0,at[1],Math.max(0,at[0]*5),3,at[1]);}
            // A rail of single posts along a loft, and paneling that stopped a step short of a door.
            case CLOCKWORK_ATTIC->{here.filled("the rail along the loft",-4,5,-20,-1,5,-20);here.filled("the rail along the loft",1,5,-20,4,5,-20);}
            case CLOCKWORK_ATTICS->{here.filled("the rail along the loft",-3,5,-26,1,5,-26);here.filled("the rail along the loft",3,5,-26,7,5,-26);}
            case CRIMSON_HALL->{for(int z:new int[]{-43,0})here.is("the wall's foot beside a door",Blocks.DARK_OAK_PLANKS,1,0,z);}
            case MINIATURES->{for(int x:new int[]{-1,1})here.is("the wall's foot beside a door",Blocks.OAK_PLANKS,x,0,0);for(int z:new int[]{-29,-26,-25})here.is("the wall's foot beside a door",Blocks.OAK_PLANKS,14,0,z);
                for(int x=-8;x<=8;x++)for(int y=2;y<=4;y++)here.reads("the garden past the workshop's window","vignette_interior","kind=workshop_panes",x,y,-30);
                here.reads("the middle of one long bench","vignette_interior","kind=bench_middle",-10,0,-10);here.reads("the middle of one long bench","vignette_interior","kind=bench_edge",-7,0,-8);}
            case FLOORBOARDS->{for(int x:new int[]{-1,1})here.is("the wall's foot beside a door",Blocks.DARK_OAK_PLANKS,x,0,-10);}
            case HIDE_AND_CLAP->{for(int x:new int[]{-1,1})here.is("the wall's foot beside a door",Blocks.BIRCH_PLANKS,x,0,-13);}
            // Land that ended against the sky.
            case PELL_HOUSE->{
                for(int x:new int[]{PellSite.WEST,PellSite.EAST})here.filled("a fence at the end of the land",x,0,PellSite.NORTH,x,1,0);
                here.filled("a fence at the end of the land",PellSite.WEST,0,PellSite.NORTH,PellSite.EAST,1,PellSite.NORTH);
                here.filled("a fence at the end of the land",PellSite.WEST,0,0,-10,1,0);here.filled("a fence at the end of the land",10,0,0,PellSite.EAST,1,0);}
            case GROWING_THINGS->{for(int x:new int[]{2,6})if(!(l.getBlockState(b.offset(x,6,-43)).getBlock() instanceof DoorBlock))here.wrong(x==2?"a door from the landing to the parents' room":"a door from the landing to a bathroom",new BlockPos(x,6,-43));
                for(int x:new int[]{GrowingThingsSite.WEST,GrowingThingsSite.EAST}){here.filled("a garage across the alley",x,0,GrowingThingsSite.ALLEY_N,x,3,0);here.filled("a house across the street",x,0,-56,x,8,-49);here.filled("boards along the lawn",x,0,-29,x,1,-5);for(int z:new int[]{-51,-54})for(int y:new int[]{2,6})here.is("a dark room behind the end house's window",Blocks.BLACK_CONCRETE,x+Integer.signum(x),y,z);}}
            case LAST_CROSSING->{for(int x:new int[]{LastCrossingSite.WEST,LastCrossingSite.EAST})here.filled("a hedge along the bank",x,0,LastCrossingSite.NORTH,x,1,1);here.filled("a hedge behind the shed",LastCrossingSite.WEST,0,1,-9,1,1);}
            case WHISTLERS->{for(int x:new int[]{-40,40})here.filled("young spruce where the clearing ends",x,0,-72,x,2,0);here.filled("young spruce where the clearing ends",-40,0,-72,40,2,-72);for(int side:new int[]{-1,1})here.filled("young spruce where the clearing ends",Math.min(side*8,side*40),0,0,Math.max(side*8,side*40),2,0);}
            case MOVIE_NIGHT->{for(int x:new int[]{-35,35})here.filled("a dune and pines at the side of the beach",x,0,-11,x,3,0);for(int side:new int[]{-1,1})here.filled("a dune and pines behind the beach",Math.min(side*8,side*35),0,0,Math.max(side*8,side*35),2,0);}
            case THE_DRAWING->{for(int side:new int[]{-1,1})here.filled("woods on the door's side too",Math.min(side*5,side*30),0,0,Math.max(side*5,side*30),2,0);}
            case PLAIN->{here.open("the ravine across the far end",-20,-3,-68,20,2,-65);
                var feet=new TreeSet<Integer>();for(int z=-50;z<=-20;z++)for(int x=18;x<=24;x++)if(whole(l,b.offset(-x,0,z))){feet.add(x);break;}if(feet.size()<2)here.wrong("a dune that does not end in one straight line, and it does at "+feet,new BlockPos(-22,0,-35));}
            // Things that hung from nothing, stood on nothing or were put together wrong.
            case ELK_CARCASSES->{for(int x:new int[]{45,48})for(int z:new int[]{-126,-124})here.is("the stack of culvert pipe",LiteraryRegistry.SITE_MACHINE.get(),x,3,z);here.open("the fence along the trench",44,4,-128,50,4,-128);}
            case MARSH_SUPPER->{here.is("the foot of the chimney",Blocks.BRICKS,MarshSupperSite.HOUSE_W-1,0,-66);
                for(int z=-73;z<=-70;z++){here.reads("paper on the inside of an outer wall","marsh_lined","facing=east",MarshSupperSite.HOUSE_W,4,z);here.reads("paper on the inside of an outer wall","marsh_lined","facing=west",MarshSupperSite.HOUSE_E,4,z);}}
            case POLAROID_TRAIL->{here.filled("the lobby's ceiling",-14,7,-71,14,7,-63);var post=PolaroidSite.TAG1.north();if(!whole(l,b.offset(post)))here.wrong("the post the first tag is tied to",post);
                for(int x:new int[]{-1,1})here.reads("a door in the cinema's front","polaroid_front","kind=door",x,3,-62);for(int x=-4;x<=4;x++)here.reads("the sidewalk before the cinema","polaroid_sidewalk","",x,2,-61);}
            case TED_CAVER->{for(int y=-3;y<=3;y++)here.is("the safety chain",Blocks.CHAIN,1,y,-11);here.filled("the rock it hangs from",1,4,-11,1,4,-11);}
            case THE_LIST->{here.is("nothing across the bedroom's east window",Blocks.AIR,11,1,-4);
                for(int x:new int[]{TheListSite.GIN_W,TheListSite.GIN_E})here.none("a single sheet gone to rust high in the gin's wall","list_rusted",x,1,TheListSite.GIN_N,x,TheListSite.GIN_TOP-1,TheListSite.GIN_S);
                for(int z:new int[]{TheListSite.GIN_N,TheListSite.GIN_S})here.none("a single sheet gone to rust high in the gin's wall","list_rusted",TheListSite.GIN_W,1,z,TheListSite.GIN_E,TheListSite.GIN_TOP-1,z);
                for(int x:new int[]{-10,-9,-4,-3})for(int y=0;y<=1;y++)here.reads("the video store's own goods in its window","list_fitting","kind=front,stage=6",x,y,TheListSite.MAIN_FRONT_N);}
            // 0.4.840: courses and rails that went round three walls and not the one with the door, frost in single squares, and snow drifted up to a line.
            case LAUNDRY_HALL->{for(int x:new int[]{-2,-1,1,2})here.reads("the tarred course beside the door","hall_laundry_wall_low","",x,0,0);}
            case BEDROOM_HALL->{for(int x:new int[]{-1,1})here.reads("the dado beside the door","hall_bedroom_dado","",x,0,0);}
            case SETTLING_FLOOR->{for(int x=-3;x<=3;x++)for(int z:new int[]{0,-28}){here.is("the rail across the end of the gallery",Blocks.DARK_OAK_PLANKS,x,2,z);
                if(x!=0)here.reads("the baseboard across the end of the gallery","settling_fitting",z==0?"facing=north,kind=skirting":"facing=south,kind=skirting",x,0,z);}}
            case WINTER_LAKE->{var line=new TreeMap<Integer,Integer>();
                for(int x=-22;x<=22;x++){int z=WinterLake.NEAR;while(z>WinterLake.FAR&&WinterPropBlock.kind(l.getBlockState(b.offset(x,-1,z)))==WinterPropBlock.Kind.SNOW_ICE)z--;line.merge(z,1,Integer::sum);}
                line.forEach((z,n)->{if(n>12)here.wrong("snow that ends in a line along the shore, "+n+" blocks of 45",new BlockPos(0,-1,z));});}
            // Behind the gate that is shut until the story opens it, where the rule above never comes.
            case OTHER_PLATFORM->{for(int x=0;x<=1;x++)here.is("the last tread of the stair out",PlatformRegistry.STAIR_TREAD.get(),x,5,-22);}
            case TRUANT_LIFT->{for(int x=-1;x<=0;x++)here.is("the last tread before the lift's landing",Blocks.POLISHED_ANDESITE_STAIRS,x,7,-9);}
            // Floors another room's wall or ceiling had been laid into.
            case HILL_NURSERY->{for(int x=-2;x<=2;x++)here.is("the corridor's floor before the way on",Blocks.DARK_OAK_PLANKS,x,-1,-42);here.is("the floor under the way on",Blocks.DARK_OAK_PLANKS,0,-1,-43);}
            case DARK_SPIRAL->{var ring=DarkHalls.ring();for(int s=0;s<=DarkHalls.SPIRAL_STEPS;s++){var c=ring.get(s%ring.size());here.is("the spiral's floor",DarkHallRegistry.material("floor"),c.getX(),DarkHalls.spiralHeight(s)-1,c.getZ());}}
            case SECOND_PERSON->{here.open("past the end of the landing",6,SecondPersonSite.UP,-15,7,SecondPersonSite.UP,-15);here.is("the end of the landing's rail",Blocks.SPRUCE_FENCE,7,SecondPersonSite.UP,-16);
                for(int z=-30;z<=-14;z++)if(z<-28||z>-26)here.reads("the wall between the flat and the stair, papered on the flat's side","sp_party","",3,SecondPersonSite.UP+2,z); // Around its door: OwnPaperTests.
                for(int x=4;x<=7;x++)for(int z=-30;z<=-13;z++)here.reads("the ceiling over the stair and the landing","sp_ceiling","",x,9,z);}
            case YARD_REUNION->{for(int x:new int[]{-5,-4,4,5})for(int y=1;y<=2;y++)here.is("a window on the porch",Blocks.BLACK_STAINED_GLASS,x,y,1);}
            case TALL_GRASS->{if(l.getBlockState(b.offset(TallGrassSite.NOTICE)).getValue(HorizontalDirectionalBlock.FACING)!=Direction.SOUTH)here.wrong("the notice turned to the road",TallGrassSite.NOTICE);
                for(int x:new int[]{TallGrassSite.FIELD_W-1,TallGrassSite.FIELD_E+1})here.filled("the end of the ditch",x,-1,TallGrassSite.DITCH_N,x,-1,TallGrassSite.DITCH_S);}
            case SLEEPING_KING->{for(int i=-1;i<=1;i++)for(int y=1;y<=2;y++)if(l.getBlockState(b.offset(i,y,-12)).getValue(KingBlock.STAGE)!=(y==1?1:4)-i)here.wrong("the frame round the looking-glass",new BlockPos(i,y,-12));
                // 0.4.837: from here on, things that are only right the right way round.
                for(int x:new int[]{KingSite.CAR_WEST+2,KingSite.CAR_EAST-2})for(int z:new int[]{KingSite.CAR_NORTH-1,KingSite.CAR_SOUTH+1}){var wheel=l.getBlockState(b.offset(x,0,z));
                    if(!KingBlock.is(wheel,KingBlock.Kind.WHEEL)||wheel.getValue(KingBlock.FACING)!=(z<KingSite.CAR_NORTH?Direction.NORTH:Direction.SOUTH))here.wrong("a wheel with its back to the carriage",new BlockPos(x,0,z));}}
            case TWIN_LIFT->{
                var boards=PuzzleRegistry.shell("boards").getBlock();here.is("the floor before the west lift",boards,-5,-1,-8);
                for(int z=-11;z<=-9;z++){here.is("the walkway at the west lift",boards,-3,4,z);here.is("the walkway at the east lift",boards,3,4,z);}
                for(int x=4;x<=6;x++)here.is("the gallery at the east lift",boards,x,9,-12);
            }
            case COLD_ROOM->here.is("the runner on the landing",ColdRegistry.material("runner"),-1,4,-9);
            case FALLOW->{here.is("the floor in the trailer's door",FallowRegistry.material("lino"),FallowSite.TRAILER_DOOR.getX(),0,FallowSite.TRAILER_DOOR.getZ());
                for(int x:new int[]{-18,-11}){var post=l.getBlockState(b.offset(x,0,-3));
                    if(!FallowBlock.is(post,FallowBlock.Kind.TRAILER)||post.getValue(FallowBlock.FACING)!=(x==-18?Direction.EAST:Direction.WEST))here.wrong("a post with its lines toward the washing",new BlockPos(x,0,-3));}}
            case NOT_YET->{for(var at:BlockPos.betweenClosed(-NotYetSite.WARD_HALF,1,NotYetSite.WARD_N,NotYetSite.WARD_HALF,1,NotYetSite.WARD_S)){var top=l.getBlockState(b.offset(at));if(!NotYetBlock.is(top,NotYetBlock.Kind.CURTAIN)||top.getValue(NotYetBlock.STAGE)!=1)continue;
                var low=l.getBlockState(b.offset(at.below()));if(!NotYetBlock.is(low,NotYetBlock.Kind.CURTAIN)||low.getValue(NotYetBlock.STAGE)!=2)here.wrong("the lower half of a curtain",at.below());}
                int foot=NotYetSite.SHAFT_FLOOR+1;
                for(int x=NotYetSite.HATCH_W;x<=NotYetSite.HATCH_E;x++)for(int z:new int[]{NotYetSite.HATCH_N-1,NotYetSite.HATCH_S+1})here.reads("frost round the foot of the shaft","kept_casing_frosted","",x,foot,z);
                here.none("one square of rime in the shaft's wall","kept_rime",NotYetSite.HATCH_W-1,foot,NotYetSite.HATCH_N-1,NotYetSite.HATCH_E+1,-2,NotYetSite.HATCH_S+1);}
            // 0.4.839 (docs/UNFINISHED_CORNERS_0_4_839.md): corners that had been left as they were first set down.
            case WHEEL->{here.reads("the mobile over the crib, a block off the wall","life_stage","kind=mobile_big",-23,4,-17);for(int z=-6;z<=-1;z++){here.is("the one runner down the middle of the hall",HouseBlocks.LIFE_HALL_RUNNER.get(),0,-1,z);for(int x:new int[]{-1,1})here.is("the boards beside the runner",Blocks.OAK_PLANKS,x,-1,z);}
                for(int x:new int[]{-1,1})for(int y=0;y<=2;y++)here.is("the front door's casing",OrdinaryHallRegistry.CASING.get(),x,y,-7);}
            case USHER->{for(int[] at:new int[][]{{-15,0,-2,5},{14,0,-3,6},{-10,-3,-9,8},{11,-3,-6,7},{-7,-3,-7,6},{15,-3,-10,9}}){
                    here.reads("the foot of a dead tree, its roots out over the ground","usher_tree","kind=foot",at[0],at[1],at[2]);here.reads("the broken top of a dead tree","usher_tree","kind=top",at[0],at[1]+at[3],at[2]);
                    if(!whole(l,b.offset(at[0],at[1]-1,at[2])))here.wrong("ground under a dead tree",new BlockPos(at[0],at[1]-1,at[2]));
                    if(at[1]<0)for(int y=-3;y<=-1;y++)here.reads("water round what stands in the tarn","usher_tree","waterlogged=true",at[0],y,at[2]);}
                here.reads("the stump the account is laid on","usher_tree","kind=stump",6,0,-2);}
            case HOLY_RABBIT->{var middles=new TreeSet<Integer>();
                for(int z=-118;z<=-38;z++){int wide=0,x0=99;for(int x=-6;x<=6;x++)if((free(l,b.offset(x,0,z))||l.getBlockState(b.offset(x,0,z)).is(Blocks.SNOW))&&free(l,b.offset(x,1,z))){wide++;x0=Math.min(x0,x);}
                    if(wide!=3){here.wrong("one trench three wide through the deep snow, and it is "+wide+" wide",new BlockPos(0,0,z));break;}
                    middles.add(x0+1);here.reads("the furrow down the middle of the trench","father_drag_snow","",x0+1,-1,z);
                    boolean lid=false;for(int y=2;y<=12;y++)lid|=l.getBlockState(b.offset(x0+1,y,z)).is(BlockTags.SNOW);if(lid){here.wrong("a trench open to the sky, and there is snow over it",new BlockPos(x0+1,2,z));break;}}
                if(middles.size()<3)here.wrong("a trench that winds, and it runs dead straight",new BlockPos(0,0,-78));}
            case ZAMPANO_COURTYARD->{here.reads("the chair in the old man's bedroom, its back to the wall","household_furniture","facing=north",10,0,-30);here.reads("the footstool before his armchair","household_furniture","kind=footstool",8,0,-25);}
            case PEOPLE_LIGHTS->{for(int x=9;x<=14;x++)here.reads("the gate across the end of the drive","people_fitting","kind=drive_gate",x,-1,-1);}
            case STATE_ROUTE->{var tops=new TreeSet<Integer>();for(int x=-40;x<=-6;x++)for(int y=9;y>=0;y--)if(l.getBlockState(b.offset(x,y,-1)).is(BlockTags.LEAVES)){tops.add(y);break;}if(tops.size()<3)here.wrong("a hedge that has grown, and it is clipped to "+tops,new BlockPos(-20,4,-1));}
            case LEFT_RIGHT->{here.filled("the wood between the two branches",0,0,-57,0,1,-37);int gaps=0;for(int z=-52;z<=-40;z++)for(int x:new int[]{-2,2})if(free(l,b.offset(x,0,z))&&free(l,b.offset(x,1,z)))gaps++;
                if(gaps<8)here.wrong("a wood one can see into, and it has "+gaps+" gaps at its edge",new BlockPos(2,0,-46));}
            case HOTEL->{here.reads("the laundry's two tubs","hotel_laundry","kind=tub_l",23,0,-50);here.reads("the laundry's two tubs","hotel_laundry","kind=tub_r",24,0,-50);here.reads("the ironer","hotel_laundry","kind=ironer_m",21,0,-43);for(int z=-50;z<=-43;z++)here.reads("the line of washing","hotel_laundry","",17,2,z);}
            case VACANT_POSSESSION->{for(int x=11;x<=15;x++)here.is("boards across the arch at one end of the street",Blocks.SPRUCE_PLANKS,x,VacantSite.GROUND,-19);for(int x=11;x<=14;x++)here.reads("the yard's gates at the other","house_front","kind=leaf",x,VacantSite.GROUND,0);}
            case KAREN_ROOM->{for(int[] at:new int[][]{{-8,-17},{-8,-1},{8,-1}})here.reads("the paneling carried round a corner of the room","vignette_interior","kind=panel_corner",at[0],0,at[1]);}
            case WHALE->here.reads("the letter slot's sign, on the wall over it","institute_sign","kind=mail",5,2,-8);
            case ELK_LOT->here.unlike("a shelf behind the bar",-31,1,-29,-19,2,-29);
            case LAST_ORDERS->here.unlike("a shelf behind the bar",LastOrdersSite.BACK_X,1,LastOrdersSite.COUNTER_N,LastOrdersSite.BACK_X,2,LastOrdersSite.COUNTER_S);
            case REPLACEMENT->{var cat=l.getBlockState(b.offset(-5,1,-54));if(!ReplacementBlock.is(cat,ReplacementBlock.Kind.CAT)||cat.getValue(ReplacementBlock.STAGE)!=1)here.wrong("the cat down on the sofa's seat",new BlockPos(-5,1,-54));}
            case STARWARD->{for(int y=0;y<=1;y++){var at=StarwardCourse.HATCH.above(y);var half=l.getBlockState(b.offset(at));
                if(!TetherBlock.is(half,TetherBlock.Kind.HATCH_OPEN)||half.getValue(TetherBlock.PIECE)!=(y==0?TetherBlock.Piece.LOWER_LEFT:TetherBlock.Piece.UPPER_LEFT))here.wrong("one frame round the whole of the open hatch",at);}}
            default->{}
        }
        if(place==LabyrinthPlace.GOOD_NIGHT_OUT&&SceneClock.at(origin,b,l.dimension())!=9)wrong.add(place+": it is not night over the lot and the woods");
        HallFaults.look(here);
    }

    static int top(LabyrinthPlace place){return HazardMaps.underCeiling(place);}

    /** One place, and what is said of it. */
    record Here(ServerLevel l,BlockPos b,LabyrinthPlace place,List<String> wrong){
        void wrong(String what,BlockPos rel){wrong.add(place+": "+what+" at "+rel.toShortString()+" is "+l.getBlockState(b.offset(rel)));}
        void is(String what,Block block,int x,int y,int z){if(!l.getBlockState(b.offset(x,y,z)).is(block))wrong(what,new BlockPos(x,y,z));}
        /** A block by its name, and one of its properties as it is written out. */
        void reads(String what,String block,String with,int x,int y,int z){var s=l.getBlockState(b.offset(x,y,z));if(!id(s).equals(block)||!s.toString().contains(with))wrong(what,new BlockPos(x,y,z));}
        /** What stands here is not the same as what stands beside it or over it; the panes of one long mirror are. */
        void unlike(String what,int x0,int y0,int z0,int x1,int y1,int z1){
            for(var at:BlockPos.betweenClosed(x0,y0,z0,x1,y1,z1))for(var next:List.of(at.east(),at.south(),at.above())){
                var s=l.getBlockState(b.offset(at));if(next.getX()<=x1&&next.getY()<=y1&&next.getZ()<=z1&&s==l.getBlockState(b.offset(next))&&!s.toString().contains("kind=mirror"))wrong(what+" that is not like the one beside it",at.immutable());}
        }
        /** No way through anywhere in it. */
        void filled(String what,int x0,int y0,int z0,int x1,int y1,int z1){only(what,"is open",false,x0,y0,z0,x1,y1,z1);}
        /** No block of this name anywhere in it. */
        void none(String what,String block,int x0,int y0,int z0,int x1,int y1,int z1){
            int n=0;BlockPos first=null;
            for(var at:BlockPos.betweenClosed(x0,y0,z0,x1,y1,z1))if(id(l.getBlockState(b.offset(at))).equals(block)){n++;if(first==null)first=at.immutable();}
            if(n>0)wrong.add(place+": "+what+" in "+n+" cells, the first "+first.toShortString());
        }
        /** Nothing in the way anywhere in it. */
        void open(String what,int x0,int y0,int z0,int x1,int y1,int z1){only(what,"is not open",true,x0,y0,z0,x1,y1,z1);}
        private void only(String what,String not,boolean open,int x0,int y0,int z0,int x1,int y1,int z1){
            int n=0;BlockPos first=null;
            for(var at:BlockPos.betweenClosed(x0,y0,z0,x1,y1,z1))if(free(l,b.offset(at))!=open){n++;if(first==null)first=at.immutable();}
            if(n>0)wrong.add(place+": "+what+" "+not+" in "+n+" cells, the first "+first.toShortString()+" "+l.getBlockState(b.offset(first)));
        }
    }
    /** Ground that lies as it fell. */
    private static boolean ground(BlockState s){return s.is(BlockTags.DIRT)||s.is(BlockTags.SAND)||s.is(BlockTags.LEAVES)||s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(BlockTags.SNOW)||s.is(Blocks.GRAVEL)||s.is(Blocks.MOSSY_COBBLESTONE);}
    private static boolean tread(ServerLevel l,BlockPos at,Direction rises){var s=l.getBlockState(at);return s.getBlock() instanceof StairBlock&&s.getValue(StairBlock.HALF)==Half.BOTTOM&&s.getValue(StairBlock.FACING)==rises;}
    static boolean free(ServerLevel l,BlockPos at){return l.getBlockState(at).getCollisionShape(l,at).isEmpty();}
    static boolean whole(ServerLevel l,BlockPos at){return Block.isShapeFullBlock(l.getBlockState(at).getCollisionShape(l,at));}
    static String id(BlockState s){return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();}
    private static String rel(BlockPos at,BlockPos b){return "["+at.subtract(b).toShortString()+"]";}
}
