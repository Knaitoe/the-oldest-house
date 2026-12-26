package io.github.knaitoe.theoldesthouse.gametest;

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
    private static final String STEP="a wall's own block for the floor of a doorway",SILL="what the wall stands on for the floor of an opening",DOWN="stairs that face down their own flight",SHORT="a last step a whole block high";
    /** Doorsteps, sills and thresholds that are meant to be of the wall, by their block; and where one is meant to climb. */
    private static final Map<String,Set<String>> MEANT=Map.ofEntries(
            // Ashlar blocks set in a floor of flags; the flags before a manor's door; a threshold of stone in a hedge, at a pump room, in a garden wall,
            // under the door of a fieldstone cottage.
            Map.entry("BORRASCA",Set.of("cobblestone")),
            Map.entry("STONE_BEND",Set.of("hall_stone_ashlar")),Map.entry("STONE_GALLERY",Set.of("hall_stone_ashlar")),Map.entry("STONE_LANDING",Set.of("hall_stone_ashlar")),Map.entry("SPHINX_STAIR",Set.of("sphinx_ashlar")),
            Map.entry("BLY_ROUTE",Set.of("manor")),Map.entry("LAST_CROSSING",Set.of("stone_bricks")),Map.entry("PLACE_FOR_YOU",Set.of("mossy_stone_bricks")),
            // The rim of a tank under the door out; a pocket of air in a shaft's wall.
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
            Map.entry("SEANCE",Set.of("polished_andesite")),Map.entry("FLOORBOARDS",Set.of("brown_terracotta")),Map.entry("QUIET_SUNROOM",Set.of("terracotta")),Map.entry("PITT",Set.of("pitt_limestone")));

    /** Before a place's way on, at its last paper and its first, and before each of its doors: from the way in, nobody comes to what a story opens only later. */
    static List<BlockPos> elsewhere(BlockPos b,LabyrinthPlace place){
        var ends=new ArrayList<BlockPos>();var on=OnwardDoors.lower(b,place);if(on!=null)ends.add(on);
        if(LiteraryRooms.isLiterary(place)){ends.add(b.offset(LiteraryRooms.ending(place)));ends.add(b.offset(LiteraryRooms.source(place)));}
        for(var spec:place.doors())ends.add(b.offset(spec.rel()));
        var out=new ArrayList<BlockPos>();for(var at:ends){out.add(at);for(var d:Direction.Plane.HORIZONTAL)out.add(at.relative(d));}
        return out;
    }

    /** What goes for every place, looked at from wherever one can walk to from the way in, and from where else one may come to stand. */
    static void rules(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,List<BlockPos> elsewhere,List<String> wrong){
        var from=new ArrayList<>(List.of(b.offset(0,0,1),b,b.offset(0,0,-1),b.offset(0,0,-2)));
        var walk=OnFoot.from(l,own,from.toArray(new BlockPos[0]));var found=new TreeMap<String,List<String>>();var meant=MEANT.getOrDefault(place,Set.of());
        if(walk.reached().size()<4)wrong.add(place+": nobody gets into it from its door");
        stands(l,b,own,chunks,walk,found);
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
                    if(part!=HouseReadPropBlock.Part.TUB_HEAD&&part!=HouseReadPropBlock.Part.TUB_FOOT)continue;boolean head=part==HouseReadPropBlock.Part.TUB_HEAD;
                    var other=l.getBlockState(at.relative(head?faces.getClockWise():faces.getCounterClockWise()));
                    if(!(other.getBlock() instanceof HouseReadPropBlock)||other.getValue(HouseReadPropBlock.PART)!=(head?HouseReadPropBlock.Part.TUB_FOOT:HouseReadPropBlock.Part.TUB_HEAD)||other.getValue(HorizontalDirectionalBlock.FACING)!=faces)
                        found.computeIfAbsent(TUB,k->new ArrayList<>()).add(rel(at,b));
                }
            }
        }
    }
    /** When somebody first stands there on the lectern's own floor or a step lower; whoever has got up on a rail beside it does not count. */
    private static int first(Map<BlockPos,Integer> when,BlockPos at){int first=Integer.MAX_VALUE;for(int y=-1;y<=0;y++)first=Math.min(first,when.getOrDefault(at.above(y),Integer.MAX_VALUE));return first;}

    /** Spots of single places. */
    static void look(ServerLevel l,BlockPos origin,BlockPos b,LabyrinthPlace place,List<String> wrong){
        var here=new Here(l,b,place,wrong);
        switch(place){
            // Walls inside the hazard rooms that stopped a block or two short of the ceiling, and a maze one could walk round.
            case UNWATCHED_MAZE->{here.filled("nothing but wall round the maze",-15,0,-33,-13,4,-2);here.filled("nothing but wall round the maze",13,0,-33,15,4,-2);here.filled("the maze's walls up to its ceiling",-12,4,-27,12,4,-3);}
            case HEAVY_AND_LIGHT->here.filled("the wall between the heavy room and the light one",-6,3,-22,6,top(place),-22);
            case NESTED_ROOMS->{for(int z:new int[]{-9,-18,-27,-39})here.filled("the wall between two parlors",-6,3,z,6,top(place),z);}
            case DUPLICATE_ROOMS->{for(int z:new int[]{-16,-30})here.filled("the wall between two of the rooms",-6,3,z,6,top(place),z);}
            case RECEDING_HALL->here.filled("the ceiling down to the end that recedes",-2,4,-65,2,4,-1);
            case LAST_SCONCE->here.filled("the pier down the middle",-1,0,-25,1,top(place),-12);
            case RETURN_AIR->{for(int[] at:new int[][]{{-3,-9},{3,-17},{-3,-25}})here.filled("the wall across from a vent",at[0],0,at[1]-2,at[0],3,at[1]+2);}
            case SETTLING_CELLAR->{for(int[] at:new int[][]{{1,-6},{-1,-15},{1,-24}})here.filled("a wall of the cellar",Math.min(0,at[0]*5),0,at[1],Math.max(0,at[0]*5),3,at[1]);}
            // A rail of single posts along a loft, and paneling that stopped a step short of a door.
            case CLOCKWORK_ATTIC->{here.filled("the rail along the loft",-4,5,-20,-1,5,-20);here.filled("the rail along the loft",1,5,-20,4,5,-20);}
            case CLOCKWORK_ATTICS->{here.filled("the rail along the loft",-3,5,-26,1,5,-26);here.filled("the rail along the loft",3,5,-26,7,5,-26);}
            case CRIMSON_HALL->{for(int z:new int[]{-43,0})here.is("the wall's foot beside a door",Blocks.DARK_OAK_PLANKS,1,0,z);}
            case MINIATURES->{for(int x:new int[]{-1,1})here.is("the wall's foot beside a door",Blocks.OAK_PLANKS,x,0,0);for(int z:new int[]{-29,-26,-25})here.is("the wall's foot beside a door",Blocks.OAK_PLANKS,14,0,z);}
            case FLOORBOARDS->{for(int x:new int[]{-1,1})here.is("the wall's foot beside a door",Blocks.DARK_OAK_PLANKS,x,0,-10);}
            case HIDE_AND_CLAP->{for(int x:new int[]{-1,1})here.is("the wall's foot beside a door",Blocks.BIRCH_PLANKS,x,0,-13);}
            // Land that ended against the sky.
            case PELL_HOUSE->{
                for(int x:new int[]{PellSite.WEST,PellSite.EAST})here.filled("a fence at the end of the land",x,0,PellSite.NORTH,x,1,0);
                here.filled("a fence at the end of the land",PellSite.WEST,0,PellSite.NORTH,PellSite.EAST,1,PellSite.NORTH);
                here.filled("a fence at the end of the land",PellSite.WEST,0,0,-10,1,0);here.filled("a fence at the end of the land",10,0,0,PellSite.EAST,1,0);}
            case GROWING_THINGS->{for(int x:new int[]{GrowingThingsSite.WEST,GrowingThingsSite.EAST}){here.filled("a garage across the alley",x,0,GrowingThingsSite.ALLEY_N,x,3,0);here.filled("a house across the street",x,0,-56,x,8,-49);here.filled("boards along the lawn",x,0,-29,x,1,-5);for(int z:new int[]{-51,-54})for(int y:new int[]{2,6})here.is("a dark room behind the end house's window",Blocks.BLACK_CONCRETE,x+Integer.signum(x),y,z);}}
            case LAST_CROSSING->{for(int x:new int[]{LastCrossingSite.WEST,LastCrossingSite.EAST})here.filled("a hedge along the bank",x,0,LastCrossingSite.NORTH,x,1,1);here.filled("a hedge behind the shed",LastCrossingSite.WEST,0,1,-9,1,1);}
            case WHISTLERS->{for(int x:new int[]{-40,40})here.filled("young spruce where the clearing ends",x,0,-72,x,2,0);here.filled("young spruce where the clearing ends",-40,0,-72,40,2,-72);for(int side:new int[]{-1,1})here.filled("young spruce where the clearing ends",Math.min(side*8,side*40),0,0,Math.max(side*8,side*40),2,0);}
            case MOVIE_NIGHT->{for(int x:new int[]{-35,35})here.filled("a dune and pines at the side of the beach",x,0,-11,x,3,0);for(int side:new int[]{-1,1})here.filled("a dune and pines behind the beach",Math.min(side*8,side*35),0,0,Math.max(side*8,side*35),2,0);}
            case THE_DRAWING->{for(int side:new int[]{-1,1})here.filled("woods on the door's side too",Math.min(side*5,side*30),0,0,Math.max(side*5,side*30),2,0);}
            case PLAIN->here.open("the ravine across the far end",-20,-3,-68,20,2,-65);
            // Things that hung from nothing, stood on nothing or were put together wrong.
            case ELK_CARCASSES->{for(int x:new int[]{44,47,50}){here.is("a culvert pipe",Blocks.LIGHT_GRAY_CONCRETE,x,3,-125);here.open("the fence along the trench",x,4,-128,x,4,-128);}}
            case MARSH_SUPPER->here.is("the foot of the chimney",Blocks.BRICKS,MarshSupperSite.HOUSE_W-1,0,-66);
            case POLAROID_TRAIL->{here.filled("the lobby's ceiling",-14,7,-71,14,7,-63);var post=PolaroidSite.TAG1.north();if(!whole(l,b.offset(post)))here.wrong("the post the first tag is tied to",post);}
            case TED_CAVER->{for(int y=-3;y<=3;y++)here.is("the safety chain",Blocks.CHAIN,1,y,-11);here.filled("the rock it hangs from",1,4,-11,1,4,-11);}
            case THE_LIST->here.is("nothing across the bedroom's east window",Blocks.AIR,11,1,-4);
            // Behind the gate that is shut until the story opens it, where the rule above never comes.
            case OTHER_PLATFORM->{for(int x=0;x<=1;x++)here.is("the last tread of the stair out",PlatformRegistry.STAIR_TREAD.get(),x,5,-22);}
            case TRUANT_LIFT->{for(int x=-1;x<=0;x++)here.is("the last tread before the lift's landing",Blocks.POLISHED_ANDESITE_STAIRS,x,7,-9);}
            // Floors another room's wall or ceiling had been laid into.
            case HILL_NURSERY->{for(int x=-2;x<=2;x++)here.is("the corridor's floor before the way on",Blocks.DARK_OAK_PLANKS,x,-1,-42);here.is("the floor under the way on",Blocks.DARK_OAK_PLANKS,0,-1,-43);}
            case DARK_SPIRAL->{var ring=DarkHalls.ring();for(int s=0;s<=DarkHalls.SPIRAL_STEPS;s++){var c=ring.get(s%ring.size());here.is("the spiral's floor",DarkHallRegistry.material("floor"),c.getX(),DarkHalls.spiralHeight(s)-1,c.getZ());}}
            case SECOND_PERSON->{here.open("past the end of the landing",6,SecondPersonSite.UP,-15,7,SecondPersonSite.UP,-15);here.is("the end of the landing's rail",Blocks.SPRUCE_FENCE,7,SecondPersonSite.UP,-16);}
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
                var low=l.getBlockState(b.offset(at.below()));if(!NotYetBlock.is(low,NotYetBlock.Kind.CURTAIN)||low.getValue(NotYetBlock.STAGE)!=2)here.wrong("the lower half of a curtain",at.below());}}
            case REPLACEMENT->{var cat=l.getBlockState(b.offset(-5,1,-54));if(!ReplacementBlock.is(cat,ReplacementBlock.Kind.CAT)||cat.getValue(ReplacementBlock.STAGE)!=1)here.wrong("the cat down on the sofa's seat",new BlockPos(-5,1,-54));}
            case STARWARD->{for(int y=0;y<=1;y++){var at=StarwardCourse.HATCH.above(y);var half=l.getBlockState(b.offset(at));
                if(!TetherBlock.is(half,TetherBlock.Kind.HATCH_OPEN)||half.getValue(TetherBlock.PIECE)!=(y==0?TetherBlock.Piece.LOWER_LEFT:TetherBlock.Piece.UPPER_LEFT))here.wrong("one frame round the whole of the open hatch",at);}}
            default->{}
        }
        if(place==LabyrinthPlace.GOOD_NIGHT_OUT&&SceneClock.at(origin,b,l.dimension())!=9)wrong.add(place+": it is not night over the lot and the woods");
    }
    private static int top(LabyrinthPlace place){return HazardMaps.underCeiling(place);}

    /** One place, and what is said of it. */
    private record Here(ServerLevel l,BlockPos b,LabyrinthPlace place,List<String> wrong){
        void wrong(String what,BlockPos rel){wrong.add(place+": "+what+" at "+rel.toShortString()+" is "+l.getBlockState(b.offset(rel)));}
        void is(String what,Block block,int x,int y,int z){if(!l.getBlockState(b.offset(x,y,z)).is(block))wrong(what,new BlockPos(x,y,z));}
        /** No way through anywhere in it. */
        void filled(String what,int x0,int y0,int z0,int x1,int y1,int z1){only(what,"is open",false,x0,y0,z0,x1,y1,z1);}
        /** Nothing in the way anywhere in it. */
        void open(String what,int x0,int y0,int z0,int x1,int y1,int z1){only(what,"is not open",true,x0,y0,z0,x1,y1,z1);}
        private void only(String what,String not,boolean open,int x0,int y0,int z0,int x1,int y1,int z1){
            int n=0;BlockPos first=null;
            for(var at:BlockPos.betweenClosed(x0,y0,z0,x1,y1,z1))if(free(l,b.offset(at))!=open){n++;if(first==null)first=at.immutable();}
            if(n>0)wrong.add(place+": "+what+" "+not+" in "+n+" cells, the first "+first.toShortString()+" "+l.getBlockState(b.offset(first)));
        }
    }
    /** Ground that lies as it fell. */
    private static boolean ground(BlockState s){return s.is(BlockTags.DIRT)||s.is(BlockTags.SAND)||s.is(BlockTags.LEAVES)||s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(BlockTags.SNOW)||s.is(Blocks.MOSSY_COBBLESTONE);}
    private static boolean tread(ServerLevel l,BlockPos at,Direction rises){var s=l.getBlockState(at);return s.getBlock() instanceof StairBlock&&s.getValue(StairBlock.HALF)==Half.BOTTOM&&s.getValue(StairBlock.FACING)==rises;}
    private static boolean free(ServerLevel l,BlockPos at){return l.getBlockState(at).getCollisionShape(l,at).isEmpty();}
    private static boolean whole(ServerLevel l,BlockPos at){return Block.isShapeFullBlock(l.getBlockState(at).getCollisionShape(l,at));}
    private static String id(BlockState s){return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();}
    private static String rel(BlockPos at,BlockPos b){return "["+at.subtract(b).toShortString()+"]";}
}
