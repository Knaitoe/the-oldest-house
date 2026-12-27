package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdFittingBlock.Kind.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdOutsideBlock.Kind.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdScenery.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeakProps.Kind.*;

/**
 * 0.4.214: the household's rooms behind its doors, built into the leak engine's pocket template. Coordinates are relative to the slot's
 * base: the room's one working door is at (0,0,0) in its south wall, as in every leak room, and walking out of it ends the visit.
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): built anew of the household's own things, each with what lies around it (HouseholdScenery).
 */
public final class StaircaseHouseholdRooms {
    private StaircaseHouseholdRooms(){}

    // ------------------------------------------------------------------------------------------------ Sunday lunch
    /** The six household places (south row then north row), each laid on its own table cell, and the visitor's at the east end. */
    public static final BlockPos[] PLACES={new BlockPos(-1,0,-4),new BlockPos(0,0,-4),new BlockPos(1,0,-4),new BlockPos(-1,0,-5),new BlockPos(0,0,-5),new BlockPos(1,0,-5)};
    public static final BlockPos VISITOR=new BlockPos(2,0,-4),BREAD=new BlockPos(2,0,-5);
    /** The chair at each place, in the same order, and the seventh chair against the east wall, and where it is pulled up to. */
    public static final BlockPos[] CHAIRS={new BlockPos(-1,0,-3),new BlockPos(0,0,-3),new BlockPos(1,0,-3),new BlockPos(-1,0,-6),new BlockPos(0,0,-6),new BlockPos(1,0,-6)};
    public static final BlockPos SEVENTH=new BlockPos(4,0,-5),SEVENTH_UP=new BlockPos(3,0,-4);
    public static final BlockPos SIDEBOARD=new BlockPos(-4,0,-4),CUPBOARD=new BlockPos(4,1,-7),VASE=new BlockPos(4,1,-2);
    public static final BlockPos[] HATCH={new BlockPos(-1,1,-9),new BlockPos(0,1,-9),new BlockPos(1,1,-9)};
    /** A chair pushed back from the table stands one block further from it. */
    public static BlockPos pushedBack(BlockPos chair){return chair.offset(0,0,chair.getZ()==-3?1:-1);}
    public static Direction chairFacing(BlockPos chair){return chair.getZ()==-3||chair.getZ()==-2?Direction.NORTH:Direction.SOUTH;}
    public static BlockState chair(Direction facing){return HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState().setValue(HouseholdFurnitureBlock.KIND,HouseholdFurnitureBlock.Kind.CANE_CHAIR).setValue(HouseholdFurnitureBlock.FACING,facing);}

    // ------------------------------------------------------------------------------------------------ Fresh sheets
    public static final BlockPos BED_FOOT=new BlockPos(-3,0,-7),BED_HEAD=new BlockPos(-3,0,-8),AIRING_LOW_AT=new BlockPos(3,0,-7),AIRING_HIGH_AT=new BlockPos(3,1,-7),
        BASKET=new BlockPos(2,0,-2),FOLD=new BlockPos(0,0,-4),SOCK=new BlockPos(-2,0,-6);
    // ------------------------------------------------------------------------------------------------ Mending day
    public static final BlockPos LAMP_CLOSE=new BlockPos(1,0,-7),LAMP_ASIDE=new BlockPos(3,0,-8),COAT=new BlockPos(1,0,-8),SEWING=new BlockPos(2,0,-8),TIN=new BlockPos(-2,1,-8),ARMCHAIR=new BlockPos(-1,0,-8);
    // ------------------------------------------------------------------------------------------------ First light
    public static final BlockPos KETTLE=new BlockPos(-1,1,-8),FIRST_CUP=new BlockPos(-3,1,-8),SECOND_CUP=new BlockPos(-2,1,-8),POTATO=new BlockPos(-4,1,-6),SUPPER=new BlockPos(0,1,-8),
        SLEEPER=new BlockPos(4,0,-4),SETTEE=new BlockPos(4,0,-3),SIDE=new BlockPos(4,0,-5);

    // ------------------------------------------------------------------------------------------------ The long way home
    public static final BlockPos HANDBRAKE=new BlockPos(0,0,0),WINDSCREEN=new BlockPos(1,1,-2),MAP=new BlockPos(1,1,-1),RADIO_AT=new BlockPos(0,1,-1),PASSENGER=new BlockPos(1,0,0);
    // ------------------------------------------------------------------------------------------------ Washing day
    public static final BlockPos[] LINE={new BlockPos(-3,1,-6),new BlockPos(-2,1,-6),new BlockPos(-1,1,-6),new BlockPos(0,1,-6),new BlockPos(1,1,-6),new BlockPos(2,1,-6)};
    public static final BlockPos WASHING=new BlockPos(2,0,-2),BLANKET=new BlockPos(-2,0,-1),HORSE=new BlockPos(3,0,-1);
    // ------------------------------------------------------------------------------------------------ The lay-by
    public static final BlockPos LAYBY_CAR=new BlockPos(0,0,-5),SANDWICH_AT=new BlockPos(1,1,-8),COFFEE_AT=new BlockPos(-1,1,-8),BELL_AT=new BlockPos(-2,1,-5),WHEEL_AT=new BlockPos(-1,1,-6),SEAT_AT=new BlockPos(1,0,-5);
    // ------------------------------------------------------------------------------------------------ The last landing
    public static final BlockPos CUPS=new BlockPos(-2,0,-4),SPOONS=new BlockPos(-1,0,-4),CAMP_LAMP_AT=new BlockPos(2,0,-3),CANDLE_AT=new BlockPos(1,0,-5),TINS=new BlockPos(0,0,-6),LIST=new BlockPos(-3,0,-6),COAT_SEAT=new BlockPos(3,0,-7),ROLL=new BlockPos(-3,0,-2);

    public static Vec3 spawn(BlockPos base,StaircaseLeakRooms.Kind kind){return new Vec3(base.getX()+.5,base.getY(),base.getZ()-1.5);}
    /** The room's walking space; outside it (through the door) the visit ends. */
    public static boolean inside(BlockPos base,StaircaseLeakRooms.Kind kind,Vec3 p){
        double x=p.x-base.getX(),y=p.y-base.getY(),z=p.z-base.getZ();
        return switch(kind){
            case YARD->x>-4.7&&x<5.7&&z>-10.8&&z<.5&&y>=-.5&&y<4.5;
            case LAYBY->x>-6.7&&x<7.7&&z>-10.8&&z<.5&&y>=-.5&&y<4.5;
            default->x>-4.7&&x<5.7&&z>-8.8&&z<.5&&y>=-.5&&y<4.5;
        };
    }
    static void authored(StaircaseLeakRooms.Kind kind,StaircaseLeakRooms.Plan p){
        switch(kind){
            case DINING->dining(p);
            case BEDROOM->bedroom(p);
            case MENDING->mending(p);
            case DAWN->dawn(p);
            case DRIVE->drive(p);
            case YARD->yard(p);
            case LAYBY->layby(p);
            case LANDING->landing(p);
            default->{}
        }
    }

    private static void put(StaircaseLeakRooms.Plan p,BlockPos at,StaircaseLeakProps.Kind kind,Direction facing){p.put(at.getX(),at.getY(),at.getZ(),thing(kind,facing));}
    /** Nine blocks by eight, papered. */
    private static void room(StaircaseLeakRooms.Plan p,String floor,boolean upstairs){passage(p,upstairs);shell(p,5,-9,mat(floor),paper(HouseholdPaperBlock.Course.FOOT));}

    /**
     * Sunday lunch (sheets: The good cups, The towel rail, The table, Sunday lunch). A paneled dining room on a wet afternoon: the serving
     * hatch through to the kitchen, where the stove is on, a table of six with a seventh chair against the wall, the sideboard with the
     * cutlery, the cupboard with the good cups, and the flowers under the window, which looks on the way along the side of the house.
     */
    private static void dining(StaircaseLeakRooms.Plan p){
        var south=Direction.SOUTH;var east=Direction.EAST;var west=Direction.WEST;sky(p,Hour.DAY,-17,6);
        // The way along the side of the house, between it and the next one's wall.
        p.box(5,-1,-16,11,-1,5,mat("paving"));p.box(9,0,-16,9,3,5,mat("brick"));p.box(4,-1,1,5,4,5,mat("brick"));p.box(6,0,-9,8,0,-9,outside(FENCE,south));p.box(6,0,3,8,0,3,outside(FENCE,Direction.NORTH));p.put(8,0,-1,outside(PLANT_POT,west));p.put(8,0,-7,outside(DUSTBIN,west));
        for(int y=0;y<4;y++)p.put(8,y,-4,outside(y==0?DRAINPIPE_LOW:y==3?DRAINPIPE_TOP:DRAINPIPE,west));daylight(p,6,1,-8,8,2);daylight(p,6,5,-8,8,2);
        // The kitchen behind the hatch, with a window of its own.
        p.box(-4,-1,-16,4,-1,-14,mat("paving"));p.box(-4,0,-16,4,0,-16,outside(FENCE,south));daylight(p,-4,1,-15,4,-14);p.box(-4,-1,-13,4,-1,-10,mat("lino"));p.box(-4,4,-13,4,4,-10,mat("ceiling"));walls(p,-4,-13,4,-9,4,mat("tiles"));p.box(-4,1,-13,4,1,-13,mat("tiles"));
        window(p,south,-2,1,-13,2,HouseholdWindowBlock.Curtain.CHECK);units(p,-3,-12,south,BASE_DOORS,BASE_SINK,BASE_DRAWERS,BASE_DOORS,COOKER,BASE_DOORS,BASE_DRAWERS);
        p.prop(-2,1,-12,SINK_FULL);p.prop(1,1,-12,KETTLE_ON);p.prop(1,2,-12,SMALL_LIGHT);p.put(2,2,-12,fitting(SHELF_PLATES,south));p.put(3,2,-12,fitting(SHELF_JARS,south));
        passage(p,false);shell(p,5,-9,mat("dark_boards"),mat("wainscot"));rug(p,WovenRugBlock.Weave.LUNCH,-3,-7,3,-2);window(p,west,5,1,-3,2,HouseholdWindowBlock.Curtain.ROSE);
        for(int i=0;i<3;i++){var at=HATCH[i];put(p,at,HATCH_EMPTY,south);p.put(at.getX(),2,at.getZ(),fitting(new HouseholdFittingBlock.Kind[]{HATCH_LEFT,HATCH_MIDDLE,HATCH_RIGHT}[i],south));}
        // The table: six places on six cells, the visitor's end and the bread board's end. The rug is let into the floor, so the chairs stand level on it.
        for(int i=0;i<PLACES.length;i++)put(p,PLACES[i],PLACE_BARE,i<3?south:Direction.NORTH);
        put(p,VISITOR,TABLE_END,east);put(p,BREAD,BREAD_BOARD,east);
        for(var c:CHAIRS)p.put(c.getX(),0,c.getZ(),chair(chairFacing(c)));
        p.put(SEVENTH.getX(),0,SEVENTH.getZ(),chair(west));
        // The sideboard with the cutlery under two pictures; the good cups on the chest of drawers; the flowers under the window.
        put(p,SIDEBOARD,SIDEBOARD_SHUT,east);p.put(-4,0,-5,thing(SIDEBOARD_SHUT,east));p.put(-4,2,-4,fitting(FRAME_HILLS,east));p.put(-4,2,-5,fitting(FRAME_SHIP,east));p.prop(-4,2,-8,CLOCK);
        p.put(4,0,-7,furniture(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,west));put(p,CUPBOARD,CUPBOARD_CUPS,west);p.put(4,0,-2,furniture(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,west));put(p,VASE,VASE_FLOWERS,west);
        p.put(-4,0,-1,fitting(PLANT_STAND,Direction.NORTH));p.prop(0,3,-4,LIGHT);corners(p,5,-9);
    }
    /**
     * Fresh sheets (sheets: The airing cupboard, Fresh sheets, The basket, Lost and found). The back bedroom over the yard, at night: the
     * bed stripped against the north wall, the airing cupboard built into the corner, the basket of warm washing by the door, and a
     * rag rug in the middle where a sheet can be shaken out and folded between two people.
     */
    private static void bedroom(StaircaseLeakRooms.Plan p){
        HouseholdScenery.yard(p,-9,true,Hour.NIGHT,false);room(p,"boards",true);window(p,Direction.SOUTH,0,1,-9,2,HouseholdWindowBlock.Curtain.ROSE);rug(p,WovenRugBlock.Weave.RAG,-1,-5,1,-3);
        put(p,BED_FOOT,BED_FOOT_BARE,Direction.NORTH);put(p,BED_HEAD,BED_HEAD_BARE,Direction.NORTH);p.put(-4,0,-8,furniture(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.SOUTH));p.prop(-4,1,-8,CANDLE);
        // The airing cupboard's two doors in their painted boards, from the floor to the ceiling.
        p.box(3,0,-8,4,3,-6,mat("cupboard"));put(p,AIRING_LOW_AT,AIRING_LOW,Direction.WEST);put(p,AIRING_HIGH_AT,AIRING_HIGH,Direction.WEST);
        put(p,BASKET,BASKET_FULL,Direction.NORTH);put(p,FOLD,FOLD_EMPTY,Direction.SOUTH);p.prop(0,3,-4,LIGHT);
        p.put(4,0,-3,furniture(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.WEST));p.put(4,2,-3,fitting(FRAME_SHIP,Direction.WEST));p.put(-4,0,-4,fitting(WARDROBE_LOW,Direction.EAST));p.put(-4,1,-4,fitting(WARDROBE_HIGH,Direction.EAST));
        p.put(-4,0,-2,StaircaseHouseholdRooms.chair(Direction.EAST));p.put(-4,2,-2,fitting(SAMPLER,Direction.EAST));p.put(2,0,-8,fitting(LINEN_BIN,Direction.SOUTH));corners(p,5,-9);
    }
    /**
     * Mending day (sheets: Thursday, The hem, Mending day, The small tin, The window latch). The front room by the lamp, in the evening: Ruth's
     * armchair, the little table with the biscuit tin of buttons, the blue coat laid over the sewing table with the sewing box beside
     * it, and the standing lamp drawn up too close, so it throws a shadow over the work. A fire is lit; the window looks on the street.
     */
    private static void mending(StaircaseLeakRooms.Plan p){
        front(p,-9);room(p,"boards",false);window(p,Direction.SOUTH,-3,1,-9,2,HouseholdWindowBlock.Curtain.RED);rug(p,WovenRugBlock.Weave.HEARTH,-2,-7,2,-3);p.prop(4,2,-8,CLOCK);
        p.put(ARMCHAIR.getX(),0,ARMCHAIR.getZ(),furniture(HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,Direction.SOUTH));p.put(-2,0,-8,furniture(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.SOUTH));put(p,TIN,BUTTON_TIN,Direction.SOUTH);
        put(p,COAT,COAT_SLEEVE,Direction.SOUTH);put(p,SEWING,SEWING_BOX,Direction.SOUTH);put(p,LAMP_CLOSE,LAMP_STAND,Direction.SOUTH);p.put(0,0,-8,furniture(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.SOUTH));p.prop(0,1,-8,TEACUP_FULL);
        p.put(4,0,-4,fitting(HEARTH_LIT,Direction.WEST));p.put(4,0,-3,fitting(COAL_SCUTTLE,Direction.WEST));p.put(4,2,-4,fitting(FRAME_HILLS,Direction.WEST));
        p.put(-4,0,-3,furniture(HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,Direction.EAST));p.put(-4,0,-2,furniture(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.EAST));p.put(-4,1,-2,thing(CUP_CREAM,Direction.EAST));
        p.put(-4,2,-3,fitting(SAMPLER,Direction.EAST));p.put(-4,1,-6,fitting(SHELF_BOOKS,Direction.EAST));p.put(-4,0,-8,fitting(PLANT_STAND,Direction.SOUTH));p.put(-2,1,-1,fitting(COAT_PEGS,Direction.NORTH));p.put(-3,2,-7,light(11));p.put(-3,2,-2,light(11));p.put(3,2,-2,light(10));
    }
    /**
     * First light (sheets: Breakfast, For tomorrow, The sink, The loaf, The saucepan). The kitchen before dawn, the counter along the
     * north wall with the stove, the kettle, two cups under the window, the potatoes and Bell's plate; through the open half of the room, the
     * settee with somebody asleep on it under a blanket that rises and falls, a small table by its head and a glass on its side before it.
     */
    private static void dawn(StaircaseLeakRooms.Plan p){
        var south=Direction.SOUTH;HouseholdScenery.yard(p,-9,false,Hour.DAWN,false);room(p,"boards",false);p.box(-4,-1,-8,1,-1,-1,mat("lino"));window(p,south,-3,1,-9,2,HouseholdWindowBlock.Curtain.CHECK);
        for(int x:new int[]{-5,-4,-1,0})p.put(x,1,-9,mat("tiles"));p.box(-5,1,-8,-5,1,-6,mat("tiles"));
        // The wall between the kitchen and the settee, which stops short, and the beam that goes on over the opening.
        for(int y=0;y<4;y++)p.box(1,y,-8,1,y,-6,paper(y==0?HouseholdPaperBlock.Course.FOOT:y==3?HouseholdPaperBlock.Course.HEAD:HouseholdPaperBlock.Course.MIDDLE));p.box(1,3,-5,1,3,-1,mat("cupboard"));
        units(p,-4,-8,south,BASE_DOORS,BASE_DOORS,BASE_DRAWERS,COOKER,BASE_DOORS);p.put(-4,0,-7,fitting(BASE_DOORS,Direction.EAST));p.put(-4,0,-6,fitting(BASE_DRAWERS,Direction.EAST));p.put(0,2,-8,fitting(SHELF_JARS,south));
        p.put(-4,0,-4,fitting(LARDER_LOW,Direction.EAST));p.put(-4,1,-4,fitting(LARDER_HIGH,Direction.EAST));p.put(-2,0,-3,fitting(TABLE,south));p.prop(-2,1,-3,BREAD_BAG);p.put(-3,0,-3,chair(Direction.EAST));p.put(-1,0,-3,chair(Direction.WEST));p.put(-3,1,-1,fitting(COAT_PEGS,Direction.NORTH));
        put(p,KETTLE,KETTLE_COLD,south);put(p,FIRST_CUP,TEACUP_EMPTY,south);put(p,SECOND_CUP,TEACUP_EMPTY,south);put(p,POTATO,POTATOES,Direction.EAST);put(p,SUPPER,SUPPER_PLATE,south);
        rug(p,WovenRugBlock.Weave.HEARTH,2,-6,3,-2);put(p,SETTEE,SETTEE_FEET,Direction.WEST);put(p,SLEEPER,SLEEPER_IN,Direction.WEST);put(p,SIDE,SIDE_EMPTY,Direction.WEST);p.put(3,0,-5,fitting(GLASS_FALLEN,Direction.WEST));
        p.put(3,0,-8,furniture(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,south));p.put(3,2,-8,fitting(FRAME_SHIP,south));p.put(4,2,-3,fitting(FRAME_HILLS,Direction.WEST));p.prop(2,2,-8,SMALL_LIGHT);p.put(-2,3,-7,light(11));p.put(-2,2,-2,light(10));p.put(3,2,-3,light(10));p.put(3,2,-7,light(9));
    }
    /**
     * The long way home (sheets: On the way home, At the lights, The turn, The bend by the school, The handbrake). The passenger seat
     * of the small car on the road at night: what goes by, the lamps and the white lines, comes from StaircaseHouseholdChores.driveTick. All that
     * stands here is the same along the whole road. The driver's seat is empty, its belt fastened.
     */
    private static void drive(StaircaseLeakRooms.Plan p){
        sky(p,Hour.NIGHT,-20,11);p.box(-11,-1,-19,11,-1,10,Blocks.GRASS_BLOCK.defaultBlockState());p.box(-7,-1,-19,3,-1,10,mat("road"));for(int x:new int[]{-10,6}){p.box(x,0,-19,x,0,10,mat("brick"));p.box(x,1,-19,x,1,10,HEDGE);}
        car(p,0,0,Direction.NORTH);put(p,RADIO_AT,RADIO,Direction.SOUTH);p.prop(1,0,-1,BREAD_BAG);p.prop(-1,1,0,BELT);put(p,MAP,ROAD_MAP,Direction.SOUTH);put(p,WINDSCREEN,WINDSCREEN_FOGGED,Direction.NORTH);p.put(0,1,0,light(6));for(int x:new int[]{-1,1})p.put(x,0,-5,light(11));
    }
    private static final BlockState HEDGE=Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
    /**
     * Washing day (sheets: After the rain, The blanket, A stubborn stain, The clothes horse). The back yard behind the kitchen on a gray day: the
     * washing line between two posts, the basket of wet washing, the blanket folded on the back step and the clothes horse by the door.
     */
    private static void yard(StaircaseLeakRooms.Plan p){
        var north=Direction.NORTH;var south=Direction.SOUTH;var east=Direction.EAST;var west=Direction.WEST;
        sky(p,Hour.DAY,-19,11);lane(p);p.box(-11,-3,-14,11,-2,-1,Blocks.DIRT.defaultBlockState());p.box(-11,-1,-14,11,-1,-1,Blocks.GRASS_BLOCK.defaultBlockState());p.box(-4,-1,-2,5,-1,-1,mat("paving"));p.box(-2,-1,-1,1,-1,-1,mat("curb"));p.box(0,-1,-10,0,-1,-3,mat("paving"));
        // The backs of the row the house stands in; next door somebody is baking. Behind its own window and door lies the kitchen.
        terrace(p,north,0,0,-12,11,false,1,4);p.box(-12,-3,0,-12,8,4,mat("overcast"));for(int x:new int[]{-11,5})p.box(x,-1,1,x+6,5,1,mat("brick"));for(int y=0;y<6;y++)p.put(-1,y,-1,Blocks.AIR.defaultBlockState());
        p.box(-5,-1,0,4,-1,5,mat("lino"));p.box(-5,3,1,4,3,5,mat("ceiling"));p.box(-4,0,1,3,2,4,Blocks.AIR.defaultBlockState());for(int y=0;y<3;y++){var wall=paper(y==0?HouseholdPaperBlock.Course.FOOT:y==2?HouseholdPaperBlock.Course.HEAD:HouseholdPaperBlock.Course.MIDDLE);p.box(-5,y,1,-5,y,5,wall);p.box(4,y,1,4,y,5,wall);p.box(-5,y,5,4,y,5,wall);}
        units(p,-4,4,north,BASE_DOORS,COOKER,BASE_DRAWERS,BASE_DOORS);p.put(-3,1,4,thing(KETTLE_ON,north));p.put(-1,1,4,fitting(SHELF_PLATES,north));p.put(1,0,4,fitting(LARDER_LOW,north));p.put(1,1,4,fitting(LARDER_HIGH,north));p.prop(-1,2,2,LIGHT);
        window(p,south,-3,1,0,2,HouseholdWindowBlock.Curtain.CHECK);p.door(0,0,HouseholdRoomsRegistry.DOOR.get());
        // The yard between its two brick walls, with the fence at its far end.
        for(int x:new int[]{-5,6})p.box(x,0,-11,x,1,-1,mat("brick"));p.box(-11,0,-11,-6,0,-11,outside(FENCE,south));p.box(-4,0,-11,5,0,-11,outside(FENCE,south));p.box(7,0,-11,11,0,-11,outside(FENCE,south));
        for(int x:new int[]{-4,3}){p.put(x,0,-6,outside(LINE_POST_LOW,south));p.put(x,1,-6,outside(LINE_POST_TOP,south));}for(var at:LINE)put(p,at,LINE_EMPTY,south);
        put(p,WASHING,WET_BASKET,south);put(p,BLANKET,BLANKET_FOLDED,south);put(p,HORSE,CLOTHES_HORSE,west);
        p.put(-4,0,-1,outside(DUSTBIN,north));p.put(1,0,-1,outside(BUCKET_MOP,north));p.put(5,0,-4,outside(COAL_BUNKER,west));for(int x:new int[]{-3,-1,1})p.put(x,0,-10,outside(BEANS,south));p.put(-4,0,-3,outside(PLANT_POT,east));p.put(9,0,-9,outside(BEANS,south));p.put(-8,0,-7,outside(DUSTBIN,south));
        daylight(p,-11,1,-14,11,-1);daylight(p,-11,5,-16,11,-1);daylight(p,-11,1,-16,11,-15);
    }
    /**
     * The lay-by (sheets: A longer way, The queue, The petrol station, The lay-by). A gravel lay-by off a country road in the drizzle:
     * the car pulled in with its passenger door open and Bell asleep against its far window, sandwiches and two coffees on the bonnet,
     * hedges along the road and a gate to a field.
     */
    private static void layby(StaircaseLeakRooms.Plan p){
        var south=Direction.SOUTH;var west=Direction.WEST;
        sky(p,Hour.DAY,-20,11);p.box(-11,-1,-19,11,-1,10,Blocks.GRASS_BLOCK.defaultBlockState());p.box(-11,-1,-15,11,-1,-11,mat("road"));p.box(-7,-2,-10,7,-2,0,Blocks.DIRT.defaultBlockState());p.box(-7,-1,-10,7,-1,0,Blocks.GRAVEL.defaultBlockState());for(int x=-10;x<=11;x+=3)p.put(x,0,-13,outside(ROAD_DASH,south));
        // The hedges, higher than a reader's eyes everywhere and in long runs a block higher still.
        int[] tall={2,2,1,1,1,1,1,1,1,1,1,1,2,2,2,2,1,1,1,1,1,2,2};
        for(int x=-11;x<=11;x++){p.box(x,0,-18,x,tall[x+11],-17,HEDGE);p.box(x,0,1,x,tall[11-x],2,HEDGE);}
        for(int z=-9;z<=0;z++){p.box(-8,0,z,-8,z<-4?1:2,z,HEDGE);p.box(8,0,z,8,z<-6?2:1,z,HEDGE);}
        p.box(-3,0,-18,-2,3,-17,Blocks.AIR.defaultBlockState());p.put(-3,0,-17,outside(FIELD_GATE_LEFT,south));p.put(-2,0,-17,outside(FIELD_GATE_RIGHT,south));
        for(int[] at:new int[][]{{7,-18},{-9,-18},{-5,4},{9,5}})tree(p,at[0],at[1]);
        p.put(6,0,-9,outside(SIGN_POST,west));p.put(6,1,-9,outside(SIGN_LAYBY,west));p.put(6,0,-2,outside(LITTER_BIN,west));
        int x=LAYBY_CAR.getX(),z=LAYBY_CAR.getZ();var nose=Direction.NORTH;car(p,x,z,nose);doorOpen(p,x,z,nose);
        put(p,BELL_AT,BELL_WINDOW,nose);put(p,SANDWICH_AT,SANDWICHES,south);put(p,COFFEE_AT,COFFEES,south);
        daylight(p,-11,1,-19,11,10);daylight(p,-11,5,-19,11,10);
    }
    /** A young oak in a hedge. */
    private static void tree(StaircaseLeakRooms.Plan p,int x,int z){
        for(int y=3;y<7;y++)for(int dx=-2;dx<3;dx++)for(int dz=-2;dz<3;dz++)if(Math.abs(dx)+Math.abs(dz)<(y==3||y==5?3:y==4?4:2)&&(Math.abs(dx)<2||Math.abs(dz)<2))p.fill(x+dx,y,z+dz,HEDGE);
        p.box(x,0,z,x,4,z,Blocks.OAK_LOG.defaultBlockState());
    }
    /**
     * The last landing (sheets: The landing, Our supper, and the rest of the stair sheets). A piece of the great staircase's own stone
     * in a low light, with the household's camp: the cups and spoons, the lamp, the last candle and the warm knife, three tins, the
     * morning list on a bag, a washing line between two brackets with a space in the middle, a coat spread on the seat by the wall.
     */
    private static void landing(StaircaseLeakRooms.Plan p){
        var stone=HouseBlocks.STAIRCASE_STONE.get().defaultBlockState();var dark=Blocks.DEEPSLATE_TILES.defaultBlockState();
        p.box(-12,-3,-20,12,8,11,Blocks.AIR.defaultBlockState());p.box(-12,-3,-20,12,-3,11,dark);p.box(-12,-2,-20,-12,8,11,dark);p.box(12,-2,-20,12,8,11,dark);p.box(-12,-2,-20,12,8,-20,dark);p.box(-12,-2,11,12,8,11,dark);p.box(-12,8,-20,12,8,11,dark);
        p.box(-5,-1,-9,5,-1,1,stone);p.box(-5,-2,-9,5,-2,1,stone);
        var bars=Blocks.IRON_BARS.defaultBlockState();p.box(-5,0,-9,-5,0,-1,bars.setValue(IronBarsBlock.NORTH,true).setValue(IronBarsBlock.SOUTH,true));p.box(5,0,-9,5,0,-1,bars.setValue(IronBarsBlock.NORTH,true).setValue(IronBarsBlock.SOUTH,true));
        p.put(-5,0,0,bars.setValue(IronBarsBlock.NORTH,true).setValue(IronBarsBlock.EAST,true));p.put(5,0,0,bars.setValue(IronBarsBlock.NORTH,true).setValue(IronBarsBlock.WEST,true));
        p.box(-5,0,-9,5,3,-9,dark);p.box(-5,4,-9,5,4,-9,Blocks.CHISELED_DEEPSLATE.defaultBlockState());
        p.door(0,0,Blocks.OAK_DOOR);p.box(-1,0,0,-1,1,0,dark);p.box(1,0,0,1,1,0,dark);p.box(-1,2,0,1,2,0,dark);
        p.box(-4,0,0,-2,0,0,bars.setValue(IronBarsBlock.EAST,true).setValue(IronBarsBlock.WEST,true));p.box(2,0,0,4,0,0,bars.setValue(IronBarsBlock.EAST,true).setValue(IronBarsBlock.WEST,true));
        put(p,CUPS,CAMP_CUPS,Direction.SOUTH);put(p,SPOONS,CAMP_SPOONS,Direction.SOUTH);put(p,CAMP_LAMP_AT,CAMP_LAMP,Direction.WEST);put(p,CANDLE_AT,CAMP_CANDLE,Direction.SOUTH);
        put(p,TINS,CAMP_TINS,Direction.SOUTH);put(p,LIST,CAMP_LIST,Direction.EAST);put(p,COAT_SEAT,CAMP_COAT,Direction.WEST);put(p,ROLL,CAMP_ROLL,Direction.SOUTH);
        p.put(-2,2,-8,outside(CAMP_BRACKET_LEFT,Direction.SOUTH));p.put(0,2,-8,outside(CAMP_ROPE,Direction.SOUTH));p.put(2,2,-8,outside(CAMP_BRACKET_RIGHT,Direction.SOUTH));
        put(p,new BlockPos(-1,2,-8),CAMP_LINE,Direction.SOUTH);put(p,new BlockPos(1,2,-8),CAMP_LINE,Direction.SOUTH);
        // An even, low light over the camp, which the lamp outshines once it is turned up.
        for(int[] at:new int[][]{{-2,-2},{2,-2},{-2,-6},{2,-6},{0,-4}})p.put(at[0],2,at[1],light(12));
    }

}
