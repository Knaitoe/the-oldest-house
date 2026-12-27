package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DoorBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.845: whoever stands in a room sees that room's own paper on every wall of it. Most inner walls are one block thick and had been one block of one paper, so
 * one of the two rooms wore the other's.
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OwnPaperTests {
    private OwnPaperTests(){}
    private static final BlockPos ORIGIN=new BlockPos(333000,80,61000);
    /** A room: the cells of its air, and what its walls may wear in the lowest course, in the highest and between; a stairwell also shows the floors' edges. */
    private record Room(String name,int x0,int y0,int z0,int x1,int y1,int z1,List<String> low,List<String> between,List<String> high,Direction side){
        boolean holds(BlockPos at){return at.getX()>=x0&&at.getX()<=x1&&at.getY()>=y0&&at.getY()<=y1&&at.getZ()>=z0&&at.getZ()<=z1;}
        List<String> at(int y){return y==y0?low:y==y1?high:between;}
    }
    private static Room room(String name,int x0,int y0,int z0,int x1,int y1,int z1,String... papers){var all=List.of(papers);return new Room(name,x0,y0,z0,x1,y1,z1,all,all,all,null);}
    /** What is seen from there to one side only. */
    private static Room toward(Direction side,Room r){return new Room(r.name(),r.x0(),r.y0(),r.z0(),r.x1(),r.y1(),r.z1(),r.low(),r.between(),r.high(),side);}
    /** The three courses, and what may stand among any of them: posts, lintels, beams. */
    private static Room courses(String name,int x0,int y0,int z0,int x1,int y1,int z1,String low,String between,String high,String... among){
        return new Room(name,x0,y0,z0,x1,y1,z1,with(low,among),with(between,among),with(high,among),null);
    }
    private static List<String> with(String paper,String... among){var all=new ArrayList<String>(List.of(among));all.addFirst(paper);return all;}
    /** The game's own blocks by the picture a wall of two papers shows of them. */
    private static final Map<String,String> GAMES=Map.of("minecraft:bricks","minecraft:block/bricks","minecraft:smooth_stone","minecraft:block/smooth_stone","minecraft:smooth_sandstone","minecraft:block/sandstone_top",
        "minecraft:chiseled_sandstone","minecraft:block/chiseled_sandstone","minecraft:white_terracotta","minecraft:block/white_terracotta","minecraft:light_blue_terracotta","minecraft:block/light_blue_terracotta",
        "minecraft:yellow_terracotta","minecraft:block/yellow_terracotta","minecraft:light_gray_terracotta","minecraft:block/light_gray_terracotta");
    /** What a paper shows on a side. A block that comes in kinds has the kind in brackets, one of the game's own its prefix. */
    private static List<String> pictures(String paper,Direction side){
        int kind=paper.indexOf('[');var id=ResourceLocation.parse((paper.contains(":")?"":TheOldestHouse.MOD_ID+":")+(kind<0?paper:paper.substring(0,kind)));
        if(!BuiltInRegistries.BLOCK.containsKey(id))throw new IllegalArgumentException(paper);
        var state=BuiltInRegistries.BLOCK.get(id).defaultBlockState();
        if(kind>=0)try{state=BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(),id+paper.substring(kind),false).blockState();}catch(CommandSyntaxException e){throw new IllegalArgumentException(paper,e);}
        var shown=DrawnShapes.face(state,side);return GAMES.containsKey(paper)?List.of(shown,GAMES.get(paper)):List.of(shown);
    }
    private static void look(GameTestHelper h,LabyrinthPlace place,Room... rooms){look(h,place,(l,b)->LiteraryRooms.build(l,b,place),rooms);}
    private static void look(GameTestHelper h,LabyrinthPlace place,BiConsumer<ServerLevel,BlockPos> build,Room... rooms){
        var l=HouseTestLevel.get(h.getLevel().getServer(),NovelRooms.outside(place)?HouseDimensions.OUTSIDE:HouseDimensions.INTERIOR);
        var b=LabyrinthPlaces.base(ORIGIN,place);BuildBlocks.whole(l,()->build.accept(l,b));
        var wrong=new TreeMap<String,Integer>();var first=new HashMap<String,String>();var doors=new LinkedHashSet<BlockPos>();
        for(var room:rooms){
            int seen=0;Iterable<Direction> ways=room.side()==null?Direction.Plane.HORIZONTAL:List.of(room.side());
            for(var in:BlockPos.betweenClosed(room.x0(),room.y0(),room.z0(),room.x1(),room.y1(),room.z1()))for(var d:ways){
                var wall=in.relative(d);if(room.holds(wall)||l.getBlockState(b.offset(in)).isSolidRender(l,b.offset(in)))continue;
                var s=l.getBlockState(b.offset(wall));if(!s.isSolidRender(l,b.offset(wall)))continue;
                seen++;var shown=DrawnShapes.face(s,d.getOpposite());
                if(room.at(in.getY()).stream().anyMatch(paper->pictures(paper,d.getOpposite()).contains(shown)))continue;
                var fault=room.name()+" shows "+shown.substring(shown.lastIndexOf('/')+1);wrong.merge(fault,1,Integer::sum);first.putIfAbsent(fault,wall.toShortString());
            }
            h.assertTrue(seen>5,place+": "+room.name()+" has walls to look at ("+seen+")");
            for(var at:BlockPos.betweenClosed(room.x0()-1,room.y0(),room.z0()-1,room.x1()+1,room.y1(),room.z1()+1))if(l.getBlockState(b.offset(at)).getBlock() instanceof DoorBlock)doors.add(at.immutable());
        }
        // A shut door hangs on the far side of its opening from where it faces, so whoever stands on that side sees into the doorway: it is lined with that room's paper.
        for(var at:doors){
            var f=l.getBlockState(b.offset(at)).getValue(DoorBlock.FACING);
            for(var d:List.of(f.getClockWise(),f.getCounterClockWise(),Direction.UP)){
                var wall=at.relative(d);var s=l.getBlockState(b.offset(wall));var from=(d==Direction.UP?wall:at).relative(f);
                var room=Arrays.stream(rooms).filter(r->r.side()==null&&r.holds(from)).findFirst().orElse(null);if(room==null||!s.isSolidRender(l,b.offset(wall)))continue;
                var shown=DrawnShapes.face(s,d.getOpposite());if(room.at(from.getY()).stream().anyMatch(paper->pictures(paper,d.getOpposite()).contains(shown)))continue;
                var fault=room.name()+" sees a doorway lined with "+shown.substring(shown.lastIndexOf('/')+1);wrong.merge(fault,1,Integer::sum);first.putIfAbsent(fault,wall.toShortString());
            }
        }
        var told=new ArrayList<String>();wrong.forEach((fault,n)->told.add(fault+" "+n+" times, first at "+first.get(fault)));
        h.assertTrue(told.isEmpty(),place+": a wall shows a room the next room's paper: "+String.join("; ",told));h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=400)
    public static void theRepairVisitsRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.REPAIR_VISIT,
        room("the front room",-5,0,-7,1,2,-1,"repair_paper","repair_boards"),room("the nook",2,0,-7,3,2,-6,"repair_paper","repair_boards"),room("the kitchen",-5,0,-14,3,2,-9,"repair_kitchen_paper"),
        room("the stair",2,0,-5,3,6,-1,"repair_paper","repair_plaster"),room("the landing",2,4,-14,3,6,-6,"repair_paper"),courses("the front bedroom",-5,4,-7,0,6,-1,"repair_bedroom_foot","repair_bedroom_paper","repair_bedroom_paper"),
        room("the bathroom",-2,4,-11,0,6,-9,"repair_bath_tile"),room("the box room",-5,4,-14,0,6,-13,"repair_bedroom_paper"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void heDidItsRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.HE_DID_IT,
        courses("the hall",-1,0,-12,1,2,-1,"hdi_hall_skirting","hdi_hall_paper","hdi_hall_rail"),courses("the kitchen",-9,0,-12,-3,2,-2,"hdi_kitchen_tile","hdi_kitchen_tile_top","hdi_kitchen_paint"),
        courses("the living room",3,0,-8,9,2,-2,"hdi_sitting_skirting","hdi_sitting_paper","hdi_sitting_paper"),courses("the landing",-9,5,-12,9,7,-10,"hdi_hall_skirting","hdi_hall_paper","hdi_hall_rail"),
        courses("the stair and the cupboard under it",2,0,-11,7,2,-10,"hdi_hall_skirting","hdi_hall_paper","hdi_hall_paper"),room("the stair, past the hall's ceiling",2,3,-11,7,3,-10,"hdi_hall_paper","hdi_ceiling"),
        courses("the bathroom",-9,5,-8,-4,7,-2,"hdi_bath_tile","hdi_bath_border","hdi_bath_paint"),courses("the child's room",0,5,-8,8,7,-2,"hdi_bedroom_skirting","hdi_bedroom_paper","hdi_bedroom_paper"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void missingSleepsRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.MISSING_SLEEP,
        courses("the child's room",-8,5,-28,-4,9,-12,"uncanny_home_wainscot","uncanny_home_child_paper","uncanny_home_child_paper"),
        courses("the hall upstairs",-2,5,-28,3,9,-11,"uncanny_home_wainscot","uncanny_home_hall_paper","uncanny_home_hall_paper"),
        courses("the parents' room",5,5,-28,8,9,-11,"uncanny_home_wainscot","uncanny_home_parents_paper","uncanny_home_parents_paper"),
        room("the bathroom",6,5,-8,8,9,-2,"uncanny_home_bath_tile"),
        courses("the landing",-8,5,-10,3,9,-2,"uncanny_home_wainscot","uncanny_home_hall_paper","uncanny_home_hall_paper"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void secondPersonsRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.SECOND_PERSON,
        room("the sitting room",-7,5,-19,2,7,-14,"sp_paper"),room("the hall",1,5,-30,2,7,-20,"sp_paper"),room("the kitchen",-7,5,-23,-1,7,-21,"sp_kitchen"),
        room("the bathroom",-3,5,-27,-1,7,-25,"sp_tile"),room("the bedroom",-7,5,-27,-5,7,-25,"sp_paper"),room("the passage",-5,5,-30,-1,7,-29,"sp_paper"),
        room("the airing cupboard",-7,5,-30,-7,7,-29,"sp_paper"),
        room("the stair hall",4,0,-15,7,8,-13,"sp_brick","minecraft:spruce_planks"),room("the stair",4,0,-20,5,8,-16,"sp_brick","minecraft:spruce_planks"),room("the landing",4,5,-30,7,8,-21,"sp_brick"),
        room("the launderette",-8,0,-20,2,2,-13,"sp_brick","sp_shopfront"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void aPlaceForYousRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.PLACE_FOR_YOU,
        room("the hall",-2,0,-27,2,3,-13,"pfy_paper"),room("the sitting room",-8,0,-20,-4,3,-13,"pfy_stripe"),room("the back room",-8,0,-27,-4,3,-22,"pfy_paper"),
        room("the kitchen",4,0,-22,8,3,-13,"pfy_paper"),room("the bathroom",4,0,-27,8,3,-24,"pfy_tile"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void vacantPossessionsRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.VACANT_POSSESSION,
        room("the living room",-2,0,-11,7,3,-6,"vacant_wallpaper"),room("the bedroom",-2,0,-17,7,3,-13,"vacant_wallpaper"),
        room("the landing",-3,0,-3,2,3,-1,"vacant_plaster"),room("the stair",-5,-5,-6,-4,3,-1,"vacant_plaster","vacant_stair_carpet"),room("the hall",-5,-5,-8,6,-2,-6,"vacant_plaster"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void aLittleLongersRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.LITTLE_LONGER,
        room("the corridor",-1,0,-6,1,3,-1,"longer_corridor"),room("the shop",-6,0,-18,6,3,-8,"longer_plaster","longer_shopfront"),
        // The stairs go up through a floor and through the roof, and past their edges.
        room("the stair",1,0,-9,6,9,-8,"longer_plaster","longer_paper","longer_ceiling","longer_flatboards"),room("the stair to the roof",-6,6,-17,-5,11,-12,"longer_paper","longer_ceiling","longer_flatboards"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void theSeancesRoomsWearOnePaper(GameTestHelper h){look(h,LabyrinthPlace.SEANCE,(l,b)->ClassicsRooms.build(l,b,LabyrinthPlace.SEANCE),
        courses("the landing",-3,0,-6,3,4,-1,"seance_wainscot","seance_wallpaper","seance_wallpaper",OAK_POST,OAK_BOARDS),
        courses("the parlor",-10,0,-21,10,6,-8,"seance_wainscot","seance_wallpaper","minecraft:dark_oak_planks",OAK_POST,OAK_BOARDS,"minecraft:polished_blackstone_bricks"),
        courses("the room behind it to the west",-10,0,-31,-1,6,-23,"seance_wainscot","seance_wallpaper","minecraft:dark_oak_planks",OAK_POST,OAK_BOARDS),
        courses("the room behind it to the east",1,0,-31,10,6,-23,"seance_wainscot","seance_wallpaper","minecraft:dark_oak_planks",OAK_POST,OAK_BOARDS),
        toward(Direction.EAST,courses("the wall between those two, from the west",-1,0,-31,-1,6,-23,"seance_wainscot","seance_wallpaper","minecraft:dark_oak_planks")),
        toward(Direction.WEST,courses("the wall between those two, from the east",1,0,-31,1,6,-23,"seance_wainscot","seance_wallpaper","minecraft:dark_oak_planks")));}
    private static final String OAK_POST="minecraft:stripped_dark_oak_log",OAK_BOARDS="minecraft:dark_oak_planks";

    @GameTest(template="empty",timeoutTicks=400)
    public static void theLandingBeforeTheYellowPaperHasItsOwnWalls(GameTestHelper h){look(h,LabyrinthPlace.WALLPAPER_NURSERY,(l,b)->ClassicsRooms.build(l,b,LabyrinthPlace.WALLPAPER_NURSERY),
        courses("the landing",-3,0,-5,3,4,-1,"minecraft:stripped_birch_wood","minecraft:smooth_sandstone","minecraft:smooth_sandstone",DOOR_POST,DOOR_BEAM),
        courses("the nursery",-8,0,-27,8,5,-7,"minecraft:stripped_birch_wood","nursery_wallpaper","nursery_wallpaper",OAK_POST,OAK_BOARDS,DOOR_POST,DOOR_BEAM));}
    private static final String DOOR_POST="minecraft:stripped_oak_log",DOOR_BEAM="minecraft:oak_planks";

    @GameTest(template="empty",timeoutTicks=400)
    public static void theAiringRoomsWearTheirOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.AIRING_ROOMS,DraftRooms::buildAiring,
        room("the first room's paneling",-4,0,-8,4,1,-1,"trace_panel"),room("the first room",-4,2,-8,4,5,-1,"trace_paper"),
        room("the wide room's paneling",-11,0,-18,11,1,-10,"trace_panel"),room("the wide room",-11,2,-18,11,5,-10,"trace_paper"),room("the third room",2,0,-27,9,5,-20,"draft_plaster"),
        room("the passage behind it",11,0,-27,11,1,-24,"draft_plaster"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void theVentRoomsArePlasterAllRound(GameTestHelper h){look(h,LabyrinthPlace.VENT_ROOMS,DraftRooms::buildVents,
        room("the first room",-4,0,-8,4,5,-1,"draft_plaster"),room("the second room",-11,0,-18,11,5,-10,"draft_plaster"),room("the third room",2,0,-27,9,5,-20,"draft_plaster"),
        room("the passage behind it",11,0,-27,11,1,-24,"draft_plaster"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void theWindowCleanersRoomsWearTheirOwnWalls(GameTestHelper h){look(h,LabyrinthPlace.WINDOW_CLEANER,WindowCleaner::build,
        room("the corridor",-1,0,-13,1,2,-1,"draft_plaster"),room("the stair",2,0,-13,12,12,-12,"draft_plaster"),room("the top landing",13,11,-13,14,13,-11,"draft_plaster"),
        room("the plant room",9,11,-9,13,16,-3,"minecraft:smooth_stone"),room("the lobby",15,11,-7,16,13,-5,"draft_plaster"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void theManorsWingsArePaperedToTheGlasshouse(GameTestHelper h){look(h,LabyrinthPlace.BLY_ROUTE,
        room("the west wing's paneling",-12,0,-34,-5,1,-34,"manor[kind=wainscot]"),room("the west wing",-12,2,-34,-5,3,-34,"manor[kind=damask]",CLOSET),room("the west wing's cornice",-12,4,-34,-5,4,-34,"manor[kind=cornice]"),
        room("the east wing's paneling",5,0,-34,12,1,-34,"manor[kind=wainscot]"),room("the east wing",5,2,-34,12,3,-34,"manor[kind=damask]",CLOSET),room("the east wing's cornice",5,4,-34,12,4,-34,"manor[kind=cornice]"),
        toward(Direction.EAST,room("the side of the west wing's linen closet",-9,0,-33,-9,3,-29,CLOSET)),toward(Direction.SOUTH,room("the back of the west wing's linen closet",-8,0,-34,-4,3,-34,CLOSET)),
        toward(Direction.WEST,room("the side of the east wing's linen closet",9,0,-33,9,3,-29,CLOSET)),toward(Direction.SOUTH,room("the back of the east wing's linen closet",4,0,-34,8,3,-34,CLOSET)),
        room("the glasshouse",-11,0,-52,11,6,-36,"minecraft:bricks","minecraft:quartz_pillar","minecraft:quartz_block"));}
    /** The linen closets in the wings are boarded, up to a row above the paneling. */
    private static final String CLOSET="manor[kind=wainscot]";

    @GameTest(template="empty",timeoutTicks=400)
    public static void thePoolsTilesStayInItsHall(GameTestHelper h){look(h,LabyrinthPlace.LAST_SWIMMER,
        room("the lobby",-4,0,-5,4,3,-1,"swimmer_blockwork"),room("the office",-11,0,-8,-6,3,-1,"swimmer_blockwork"),room("the corridor of lockers",-4,0,-8,4,2,-7,"swimmer_blockwork"),
        room("the hall",-14,0,-44,14,7,-10,"swimmer_wall_tile","swimmer_wall_band"));}

    /** What the opening of a window shows on a side of it, from where one can look into it. */
    @GameTest(template="empty",timeoutTicks=400)
    public static void windowsAreLinedAndNothingStandsBeforeThem(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(var place:List.of(LabyrinthPlace.LITTLE_LONGER,LabyrinthPlace.SECOND_PERSON,LabyrinthPlace.THREE_FINGERS)){
            var l=HouseTestLevel.get(h.getLevel().getServer(),NovelRooms.outside(place)?HouseDimensions.OUTSIDE:HouseDimensions.INTERIOR);
            var b=LabyrinthPlaces.base(ORIGIN,place);BuildBlocks.whole(l,()->LiteraryRooms.build(l,b,place));
            if(place==LabyrinthPlace.LITTLE_LONGER){
                int panes=0;
                for(int x=-7;x<=7;x++)for(int y=LongerSite.UP;y<=LongerSite.UP+3;y++){
                    var at=b.offset(x,y,-19);if(l.getBlockState(at).isSolidRender(l,at))continue;panes++;
                    for(var d:List.of(Direction.EAST,Direction.WEST,Direction.UP,Direction.DOWN)){var s=l.getBlockState(at.relative(d));if(s.isSolidRender(l,at.relative(d))&&!DrawnShapes.face(s,d.getOpposite()).endsWith("longer_brick"))wrong.add(place+": the window over the street is lined with "+DrawnShapes.face(s,d.getOpposite())+" at "+at.relative(d).subtract(b).toShortString());}
                }
                h.assertTrue(panes>1,"the flat has a window over the street ("+panes+")");
            }else if(place==LabyrinthPlace.SECOND_PERSON){
                var over=new BlockPos(-8,SecondPersonSite.UP+3,-22);if(!DrawnShapes.face(l.getBlockState(b.offset(over)),Direction.DOWN).endsWith("sp_kitchen"))wrong.add(place+": over the kitchen window is "+DrawnShapes.face(l.getBlockState(b.offset(over)),Direction.DOWN));
            }else for(int y=1;y<=2;y++){
                h.assertTrue(l.getBlockState(b.offset(9,y,-2)).is(net.minecraft.world.level.block.Blocks.GLASS_PANE),"the cottage's kitchen has its window");
                if(!l.getBlockState(b.offset(8,y,-2)).isAir())wrong.add(place+": before the kitchen window stands "+l.getBlockState(b.offset(8,y,-2)));
            }
        }
        h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));h.succeed();
    }

    /** What play builds a place with, for the places that are not a story's rooms alone. */
    private static BiConsumer<ServerLevel,BlockPos> author(GameTestHelper h,LabyrinthPlace place){return (l,b)->LabyrinthBuilder.author(h.getLevel().getServer(),l,b,place);}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theHotelsRoom217WearsItsOwnPaper(GameTestHelper h){look(h,LabyrinthPlace.HOTEL,author(h,LabyrinthPlace.HOTEL),
        courses("room 217",-27,6,-22,-18,8,-16,"hotel_wainscot","stanley[kind=rose]","stanley[kind=rose]","stanley[kind=window_low,facing=east]","stanley[kind=window_high,facing=east]"),
        courses("room 217, beside its bathroom",-21,6,-26,-18,8,-23,"hotel_wainscot","stanley[kind=rose]","stanley[kind=rose]"),
        room("its bathroom",-27,6,-26,-23,8,-24,"stanley[kind=white_tile]","stanley[kind=window_low,facing=east]","stanley[kind=window_high,facing=east]"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theOldMansFlatIsPlasteredTowardTheStreetToo(GameTestHelper h){look(h,LabyrinthPlace.ZAMPANO_COURTYARD,author(h,LabyrinthPlace.ZAMPANO_COURTYARD),
        toward(Direction.SOUTH,room("the kitchen",-11,0,-20,-3,3,-20,"collapse_plaster","zampano_paneling","sealed_window")),toward(Direction.SOUTH,room("the hall",-1,0,-20,1,3,-20,"collapse_plaster","zampano_paneling")),
        toward(Direction.SOUTH,room("the front room",3,0,-20,11,3,-20,"collapse_plaster","zampano_paneling","sealed_window")),
        toward(Direction.NORTH,room("the courtyard",-10,0,-18,10,3,-18,"minecraft:white_terracotta","minecraft:smooth_sandstone","minecraft:chiseled_sandstone","sealed_window")));}

    /** The paneling had been a trapdoor stood up before the wall in each cell that had nothing else in it, and a cell holds one: in a corner one of its two walls stayed bare. */
    @GameTest(template="empty",timeoutTicks=600)
    public static void theOldMansFlatIsPaneledIntoEveryCorner(GameTestHelper h){look(h,LabyrinthPlace.ZAMPANO_COURTYARD,author(h,LabyrinthPlace.ZAMPANO_COURTYARD),
        room("the kitchen",-11,0,-25,-3,0,-20,"zampano_paneling"),room("the hall",-1,0,-37,1,0,-20,"zampano_paneling"),room("the front room",3,0,-28,11,0,-20,"zampano_paneling"),
        room("the bedroom",3,0,-38,11,0,-30,"zampano_paneling"),room("the study",-11,0,-38,-3,0,-32,"zampano_paneling"),room("the study beside the bathroom",-11,0,-31,-8,0,-27,"zampano_paneling"),
        room("the bathroom",-6,0,-30,-3,0,-27,"zampano_paneling"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theListsHousesWearTheirOwnWalls(GameTestHelper h){look(h,LabyrinthPlace.THE_LIST,
        room("the front room",0,0,-16,11,2,-12,"list_paneling"),room("the hall",-11,0,-10,11,2,-9,"list_drywall"),room("the bathroom",-4,0,-16,-2,2,-12,"list_drywall"),room("the parents' room",-11,0,-16,-6,2,-12,"list_drywall"),
        room("Amber's den",-10,0,-84,-3,2,-80,"list_paneling"),room("Amber's front hall",-1,0,-84,1,2,-80,"list_drywall"),room("Amber's kitchen",-10,0,-88,-3,2,-86,"list_drywall"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void ushersTapestryStaysInTheHallAndItsVaultIsStone(GameTestHelper h){look(h,LabyrinthPlace.USHER,
        toward(Direction.NORTH,room("the hall, to the north",-10,0,-21,10,8,-21,"usher[kind=tapestry]")),toward(Direction.WEST,room("the hall, to the west",-10,0,-21,-10,8,-14,"usher[kind=tapestry]")),
        toward(Direction.EAST,room("the hall, to the east",10,0,-21,10,8,-14,"usher[kind=tapestry]")),room("the studio",-10,0,-34,10,8,-23,"usher[kind=stone]"),
        toward(Direction.EAST,room("the west gallery",-12,0,-34,-12,3,-14,"usher[kind=stone]")),toward(Direction.WEST,room("the east gallery",12,0,-34,12,3,-14,"usher[kind=stone]")),
        room("the vault",-6,-3,-34,8,-2,-24,"usher[kind=vault]"),toward(Direction.UP,room("the vault, overhead",-6,-2,-34,8,-2,-24,"usher[kind=floor]")));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theBlueRoomsPaperStaysBehindItsDoor(GameTestHelper h){look(h,LabyrinthPlace.WINCHESTER,
        toward(Direction.NORTH,room("the red passage",-1,0,-43,1,5,-43,"winchester_wallpaper")),room("the Blue Room",-8,0,-58,8,5,-45,"winchester_seance_paper"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theWaxworksOfficeWallStaysOutOfTheGallery(GameTestHelper h){look(h,LabyrinthPlace.WAXWORKS,
        courses("the gallery's south side",-16,0,-21,16,2,-19,"waxworks_panel","waxworks_panel","waxworks_paper"),room("the office",-5,0,-17,5,2,-11,"waxworks_block"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theLastSetOfDeadAirIsHungWithVelvetAllRound(GameTestHelper h){look(h,LabyrinthPlace.DEAD_AIR,
        toward(Direction.NORTH,room("the stage, to the north",4,0,-27,9,3,-27,"dead_air_velvet")),toward(Direction.EAST,room("the stage, to the east",9,0,-27,9,3,-21,"dead_air_velvet")),
        toward(Direction.SOUTH,room("the stage, to the south",4,0,-21,9,3,-21,"dead_air_velvet")),toward(Direction.SOUTH,room("the marsh before it",3,0,-29,9,3,-29,"dead_air_mud")));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theStraightHallsPlasterRunsPastTheLaundry(GameTestHelper h){look(h,LabyrinthPlace.STRAIGHT_HALL,(l,b)->LabyrinthHalls.build(l,b,LabyrinthPlace.STRAIGHT_HALL),
        toward(Direction.EAST,courses("the passage",1,0,-31,1,2,-26,"hall_skirting","hall_plaster","hall_rail","hall_plaster_cracked")),
        toward(Direction.EAST,room("the passage under its ceiling",1,3,-31,1,3,-26,"hall_plaster","hall_plaster_cracked","hall_plaster_stained")),room("the laundry",3,0,-30,6,3,-27,"minecraft:light_blue_terracotta"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theBentHallsWallsRunPastItsRooms(GameTestHelper h){look(h,LabyrinthPlace.BENT_HALL,(l,b)->LabyrinthHalls.build(l,b,LabyrinthPlace.BENT_HALL),
        toward(Direction.EAST,courses("the passage beside the dining nook",1,0,-15,1,3,-10,"hall_skirting","minecraft:light_gray_terracotta","minecraft:light_gray_terracotta")),room("the dining nook",3,0,-14,6,3,-11,"minecraft:yellow_terracotta"),
        toward(Direction.EAST,courses("the passage beside the bedroom",-14,0,-30,-14,3,-24,"hall_skirting","minecraft:light_gray_terracotta","minecraft:light_gray_terracotta")),room("the bedroom",-12,0,-29,-9,3,-25,"minecraft:light_gray_terracotta"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theCrossingsPlasterRunsPastTheDiningNook(GameTestHelper h){look(h,LabyrinthPlace.CROSS_HALL,(l,b)->LabyrinthHalls.build(l,b,LabyrinthPlace.CROSS_HALL),
        toward(Direction.NORTH,courses("the passage",5,0,-16,10,3,-16,"hall_skirting","hall_plaster","hall_rail","hall_plaster_cracked")),
        toward(Direction.NORTH,room("the passage under its ceiling",5,4,-16,10,4,-16,"hall_plaster","hall_plaster_cracked","hall_plaster_stained")),room("the dining nook",6,0,-21,9,3,-18,"minecraft:yellow_terracotta"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theBoardsOverTheWindowCleanersRoomsArePlasteredBeneath(GameTestHelper h){look(h,LabyrinthPlace.WINDOW_CLEANER,WindowCleaner::build,
        toward(Direction.UP,room("the corridor",-1,2,-13,1,2,-1,"draft_plaster")),toward(Direction.UP,room("the first of the rooms without a door",-1,6,-8,1,6,-4,"draft_plaster")),
        toward(Direction.UP,room("the second",-1,10,-8,1,10,-4,"draft_plaster")),toward(Direction.UP,room("the third",-1,14,-8,1,14,-4,"draft_plaster")),
        room("the first of them",-1,4,-8,1,6,-4,"draft_plaster"),room("the second",-1,8,-8,1,10,-4,"draft_plaster"),room("the third",-1,12,-8,1,14,-4,"draft_plaster"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theSteelPassagesAreSteelAtBothEnds(GameTestHelper h){look(h,LabyrinthPlace.NOT_YET,
        room("the passage in",-2,0,-8,2,3,-1,"kept_casing"),room("the little room at the far end",-2,0,-65,2,3,-64,"kept_casing"),
        toward(Direction.SOUTH,courses("the clinic before the passage",-6,0,-10,6,3,-10,"not_yet_dado","not_yet_wall","not_yet_wall")),toward(Direction.NORTH,courses("the clinic at its far end",-6,0,-62,6,3,-62,"not_yet_dado","not_yet_wall","not_yet_wall")));}

    /** The far door slides in the middle of its wall, so each of the two rooms sees half of what lines the doorway. It is a steel door in a steel frame. */
    @GameTest(template="empty",timeoutTicks=600)
    public static void theFarDoorHasASteelFrame(GameTestHelper h){
        var place=LabyrinthPlace.NOT_YET;var l=HouseTestLevel.get(h.getLevel().getServer());var b=LabyrinthPlaces.base(ORIGIN,place);BuildBlocks.whole(l,()->LiteraryRooms.build(l,b,place));
        var wrong=new ArrayList<String>();
        for(var half:List.of(NotYetSite.FAR_DOOR,NotYetSite.FAR_DOOR.above()))for(var d:half.equals(NotYetSite.FAR_DOOR)?List.of(Direction.EAST,Direction.WEST):List.of(Direction.EAST,Direction.WEST,Direction.UP)){
            var wall=half.relative(d);var shown=DrawnShapes.face(l.getBlockState(b.offset(wall)),d.getOpposite());if(!pictures("kept_casing",d.getOpposite()).contains(shown))wrong.add(wall.toShortString()+" "+shown);
        }
        h.assertTrue(wrong.isEmpty(),"the far door's opening is lined with the clinic's paint: "+wrong);h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=600)
    public static void theWireRoomIsSteelTowardTheHallToo(GameTestHelper h){look(h,LabyrinthPlace.KEPT,
        toward(Direction.NORTH,room("the wire room",-8,0,-69,8,5,-69,"kept_casing")),toward(Direction.SOUTH,room("the hall",-11,1,-71,11,5,-71,"kept_flock")));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void thePaintedHouseIsBareBoardsOutside(GameTestHelper h){look(h,LabyrinthPlace.PAINTED_INTERIOR,
        courses("the front parlor",-7,0,-14,7,4,-8,"uncanny_dark_wood","uncanny_parlor_paper","uncanny_parlor_paper"),courses("the back parlor",-7,0,-27,7,4,-16,"uncanny_dark_wood","uncanny_parlor_paper","uncanny_parlor_paper"),
        room("the workroom",9,0,-13,11,2,-9,"uncanny_parlor_paper"),toward(Direction.WEST,room("the passage dug beside the house",9,0,-24,9,2,-14,"uncanny_dark_wood")),
        toward(Direction.NORTH,room("the tunnel before its door",-1,0,-6,1,2,-6,"uncanny_dark_wood")));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theLaterHousesLowRoomsArePaperedToTheFloor(GameTestHelper h){look(h,LabyrinthPlace.FEET_UP_LATER,(l,b)->{
        NovelRooms.box(l,b,-11,-1,1,11,4,1,net.minecraft.world.level.block.Blocks.WHITE_TERRACOTTA.defaultBlockState());FeetUpRooms.buildLaterPlace(l,b);}, // the filling every indoor place is carved out of
        toward(Direction.SOUTH,room("the room to the west",-10,-1,0,-4,2,0,"feet_up_paper")),toward(Direction.SOUTH,room("the room to the east",4,-1,0,10,2,0,"feet_up_paper")));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theGuesthousesCorridorKeepsItsPaperRoundTheCorner(GameTestHelper h){look(h,LabyrinthPlace.OFF_SEASON,
        courses("the corridor",-9,0,-9,9,2,-7,"off_season_dado","off_season_paper","off_season_paper"),courses("the hall",-3,0,-6,3,2,-1,"off_season_dado","off_season_hall_paper","off_season_hall_paper"));}

    @GameTest(template="empty",timeoutTicks=600)
    public static void thePassageBehindTheLodgingIsLathAroundItsCorners(GameTestHelper h){
        java.util.function.Function<Direction,Room> along=side->{
            var lath=new String[]{"lodging_lath","lodging_wall[facing="+side+",pair=daniel_lath,part=low]","lodging_wall[facing="+side+",pair=daniel_lath,part=mid]"};
            return toward(side,side==Direction.SOUTH?courses("the passage behind",-14,0,-30,14,3,-30,lath[0],lath[0],lath[0],lath):room("the passage to the "+side.getOpposite(),side==Direction.EAST?-15:15,0,-30,side==Direction.EAST?-15:15,3,-26,lath));};
        look(h,LabyrinthPlace.ONES_INSIDE,along.apply(Direction.SOUTH),along.apply(Direction.EAST),along.apply(Direction.WEST),upstairs(along.apply(Direction.SOUTH)),upstairs(along.apply(Direction.EAST)),upstairs(along.apply(Direction.WEST)));}
    private static Room upstairs(Room r){return new Room(r.name()+", upstairs",r.x0(),5,r.z0(),r.x1(),8,r.z1(),r.low(),r.between(),r.high(),r.side());}

    @GameTest(template="empty",timeoutTicks=600)
    public static void theBedroomsWindowAtDevilsRockIsPinkOnBothSides(GameTestHelper h){look(h,LabyrinthPlace.DEVILS_ROCK,
        room("the bedroom and its window",4,0,-23,13,3,-21,"minecraft:pink_terracotta"));}

    @GameTest(template="empty",timeoutTicks=400)
    public static void theCottagesParlorIsPaperedAllAround(GameTestHelper h){look(h,LabyrinthPlace.THREE_FINGERS,
        courses("the parlor",-8,0,-16,8,4,-5,"cottage[kind=wainscot]","cottage[kind=wallpaper]",OAK_POST,OAK_POST,"minecraft:bricks"),
        courses("the kitchen",-8,0,-3,8,4,-1,"cottage[kind=whitewash]","cottage[kind=whitewash]",OAK_POST,OAK_POST));}
}
