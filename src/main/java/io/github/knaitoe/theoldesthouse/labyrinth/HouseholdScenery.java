package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdCarBlock.Kind.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdFittingBlock.Kind.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdOutsideBlock.Kind.*;

/**
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): what the household's thirteen scenes have in common. The walls of its house with their paper and
 * windows, the passage behind a room's door, Mara's car, and what lies around it all: a brick street in front, a yard and the backs of the
 * next street behind. Everything is laid into the scene's own template (StaircaseLeakRooms.Plan), relative to the room's one door, and what is
 * outside comes first: the room's walls go over it.
 */
final class HouseholdScenery {
    private HouseholdScenery(){}
    /** The hour outside: the sky's color, and by day the light. */
    enum Hour {
        NIGHT("night"),DAWN("dawn"),DAY("overcast");
        final String sky;
        Hour(String sky){this.sky=sky;}
    }

    static BlockState mat(String name){return HouseholdRoomsRegistry.mat(name);}
    static BlockState paper(HouseholdPaperBlock.Course course){return StaircaseLeakRegistry.WALLPAPER.get().defaultBlockState().setValue(HouseholdPaperBlock.COURSE,course);}
    static BlockState light(int level){return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,level);}
    static BlockState furniture(HouseholdFurnitureBlock.Kind kind,Direction facing){return HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState().setValue(HouseholdFurnitureBlock.KIND,kind).setValue(HouseholdFurnitureBlock.FACING,facing);}
    static BlockState thing(StaircaseLeakProps.Kind kind,Direction facing){return StaircaseLeakProps.state(kind).setValue(BlockStateProperties.HORIZONTAL_FACING,facing);}
    static BlockState fitting(HouseholdFittingBlock.Kind kind,Direction facing){return HouseholdFittingBlock.of(kind,facing);}
    static BlockState outside(HouseholdOutsideBlock.Kind kind,Direction facing){return HouseholdOutsideBlock.of(kind,facing);}

    // ------------------------------------------------------------------------------------------------ the house
    /** A room between its side walls at x -side and side, its back wall and the wall with the door at z 0; `foot` is the walls' lowest course. */
    static void shell(StaircaseLeakRooms.Plan p,int side,int back,BlockState floor,BlockState foot){
        p.box(-side,-1,back,side,-1,0,floor);p.box(-side,4,back,side,4,0,mat("ceiling"));walls(p,-side,back,side,0,4,foot);p.door(0,0,HouseholdRoomsRegistry.DOOR.get());
    }
    /** Four papered walls, `high` courses of them from the floor up. */
    static void walls(StaircaseLeakRooms.Plan p,int x0,int z0,int x1,int z1,int high,BlockState foot){
        for(int y=0;y<high;y++){
            var wall=y==0?foot:paper(y==high-1?HouseholdPaperBlock.Course.HEAD:HouseholdPaperBlock.Course.MIDDLE);
            p.box(x0,y,z0,x1,y,z0,wall);p.box(x0,y,z1,x1,y,z1,wall);p.box(x0,y,z0,x0,y,z1,wall);p.box(x1,y,z0,x1,y,z1,wall);
        }
    }
    /** What one sees through a room's own door: a piece of the passage, downstairs with the coats on their pegs. Whoever steps out into it has left. */
    static void passage(StaircaseLeakRooms.Plan p,boolean upstairs){
        p.box(-3,-1,1,3,-1,5,mat("boards"));p.box(-3,3,1,3,3,5,mat("ceiling"));walls(p,-3,0,3,5,3,paper(HouseholdPaperBlock.Course.FOOT));p.box(-2,0,1,2,2,4,Blocks.AIR.defaultBlockState());
        p.put(0,1,4,fitting(upstairs?SAMPLER:COAT_PEGS,Direction.NORTH));p.put(upstairs?-2:2,0,4,fitting(upstairs?LINEN_BIN:PLANT_STAND,Direction.NORTH));p.prop(0,2,3,StaircaseLeakProps.Kind.LIGHT);
    }
    /** A sash window two high in a wall, from its left end as somebody in the room sees it. */
    static void window(StaircaseLeakRooms.Plan p,Direction intoRoom,int x,int y,int z,int wide,HouseholdWindowBlock.Curtain curtain){
        var right=intoRoom.getCounterClockWise();
        for(int i=0;i<wide;i++)for(int up=0;up<2;up++){
            var part=HouseholdWindowBlock.Part.valueOf((up==0?"LOW_":"HIGH_")+(i==0?"LEFT":i==wide-1?"RIGHT":"MIDDLE"));
            p.put(x+right.getStepX()*i,y+up,z+right.getStepZ()*i,HouseholdWindowBlock.of(part,curtain,intoRoom));
        }
    }
    /** A rug let into the floor, level with it: chairs are pushed about on it, and a sheet is shaken out. */
    static void rug(StaircaseLeakRooms.Plan p,WovenRugBlock.Weave weave,int x0,int z0,int x1,int z1){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)p.put(x,-1,z,WovenRugFloorBlock.piece(weave,x,z,x0,z0,x1,z1));
    }
    /** The kitchen's units along a wall behind them, from the lowest x on. */
    static void units(StaircaseLeakRooms.Plan p,int x,int z,Direction facing,HouseholdFittingBlock.Kind... row){
        for(int i=0;i<row.length;i++)p.put(x+i,0,z,fitting(row[i],facing));
    }

    // ------------------------------------------------------------------------------------------------ outside
    /** The sky closes everything in at the scene's own edges, from z0 to z1. Before sunrise it is paler and warmer just over the roofs to the north. */
    static void sky(StaircaseLeakRooms.Plan p,Hour hour,int z0,int z1){
        var s=mat(hour.sky);p.box(-12,-3,z0,-12,8,z1,s);p.box(12,-3,z0,12,8,z1,s);p.box(-12,-3,z0,12,8,z0,s);p.box(-12,-3,z1,12,8,z1,s);p.box(-12,8,z0,12,8,z1,s);p.box(-12,-3,z0,12,-3,z1,s);
        if(hour==Hour.DAWN)p.box(-11,6,z0,11,6,z0,mat("dawn_low"));
    }
    /** What one lamp in the middle does not reach: a low light before each of a room's four corners, where nothing stands. */
    static void corners(StaircaseLeakRooms.Plan p,int side,int back){for(int x:new int[]{2-side,side-2})for(int z:new int[]{back+2,-2})p.fill(x,2,z,light(10));}
    /** Daylight without a sun: a row of light under the clouds, over everything open. */
    static void daylight(StaircaseLeakRooms.Plan p,int x0,int y,int z0,int x1,int z1){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)p.fill(x,y,z,light(15));
    }
    /**
     * A row of brick houses along a street or a yard, six blocks each. Its front stands at `plane` and looks toward `facing`; `from` to `to`
     * runs along it. Two rows of windows, one of them lit here and there, front doors if it is the front, and a slate roof `rows` deep.
     */
    static void terrace(StaircaseLeakRooms.Plan p,Direction facing,int plane,int base,int from,int to,boolean front,int rows,int lit){
        boolean alongX=facing.getAxis()==Direction.Axis.Z;var left=facing.getClockWise();boolean leftHigh=(alongX?left.getStepX():left.getStepZ())>0;
        var brick=mat("brick");var roof=HouseholdRoomsRegistry.SLATE_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING,facing.getOpposite());
        for(int i=from;i<=to;i++){
            int house=Math.floorDiv(i-from,6),at=Math.floorMod(i-from,6);
            for(int y=base;y<=base+5;y++){
                var s=brick;int up=y-base;boolean low=up==1||up==4,high=up==2||up==5;
                if((at==3||at==4)&&(low||high)&&i-at+4<=to){
                    boolean leftHalf=at==4==leftHigh,shines=Math.floorMod(house*2+(up>2?1:0)+lit,5)==0;
                    s=HouseholdTerraceBlock.of(HouseholdTerraceBlock.Kind.valueOf((shines?"LIT_":"DARK_")+(low?"LOW_":"HIGH_")+(leftHalf?"LEFT":"RIGHT")),facing);
                }else if(front&&at==1&&up<2)s=HouseholdTerraceBlock.of(up==0?HouseholdTerraceBlock.Kind.DOOR_LOW:HouseholdTerraceBlock.Kind.DOOR_HIGH,facing);
                set(p,facing,plane,i,y,0,s);
            }
            for(int d=0;d<rows;d++){for(int y=base;y<base+6+d;y++)if(d>0)set(p,facing,plane,i,y,d,y<base+6?brick:mat("slates"));set(p,facing,plane,i,base+6+d,d,roof);}
            if(at!=5||i==to)continue;
            // Between two houses stands the chimney they share, and at the back the drainpipe runs down.
            set(p,facing,plane,i,base+5+rows,rows-1,brick);set(p,facing,plane,i,base+6+rows,rows-1,outside(CHIMNEY,facing));
            if(!front)drainpipe(p,facing,plane,i,base);
        }
    }
    /** A drainpipe on a wall at `plane`, from the drain up to the gutter, six blocks. */
    private static void drainpipe(StaircaseLeakRooms.Plan p,Direction facing,int plane,int i,int base){
        for(int up=0;up<6;up++)set(p,facing,plane,i,base+up,-1,outside(up==0?DRAINPIPE_LOW:up==5?DRAINPIPE_TOP:DRAINPIPE,facing));
    }
    private static void set(StaircaseLeakRooms.Plan p,Direction facing,int plane,int i,int y,int deep,BlockState s){
        if(facing.getAxis()==Direction.Axis.Z)p.put(i,y,plane-facing.getStepZ()*deep,s);else p.put(plane-facing.getStepX()*deep,y,i,s);
    }
    /** Behind the yards runs a lane, two steps lower, and across it stand the backs of the next street. */
    static void lane(StaircaseLeakRooms.Plan p){p.box(-11,-3,-18,11,-3,-15,mat("paving"));terrace(p,Direction.SOUTH,-17,-2,-11,11,false,2,1);}
    /**
     * What lies behind the house, from its back wall on: the yard with its washing line between two brick walls, a board fence, the lane, and
     * the backs of the next street. A room upstairs looks down on it.
     */
    static void yard(StaircaseLeakRooms.Plan p,int back,boolean upstairs,Hour hour,boolean washing){
        int y=upstairs?-2:0;var south=Direction.SOUTH;
        sky(p,hour,-19,back);if(!upstairs)p.box(-11,-3,-14,11,-2,back-1,Blocks.DIRT.defaultBlockState());p.box(-11,y-1,-14,11,y-1,back-1,Blocks.GRASS_BLOCK.defaultBlockState());p.box(-5,y-1,back-2,5,y-1,back-1,mat("paving"));lane(p);
        p.box(-11,y,-14,11,y,-14,outside(FENCE,south));for(int x:new int[]{-6,6})p.box(x,y,-14,x,y+1,back-1,mat("brick"));
        line(p,-5,5,y,-11);if(washing)for(int x:new int[]{-3,0,1})p.put(x,y+1,-11,thing(StaircaseLeakProps.Kind.LINE_SHIRT,south));
        p.put(-5,y,-13,outside(DUSTBIN,south));p.put(5,y,-13,outside(COAL_BUNKER,south));for(int x:new int[]{-2,0,2})p.put(x,y,-13,outside(BEANS,south));p.put(9,y,-13,outside(DUSTBIN,south));p.put(-9,y,-12,outside(BEANS,south));
    }
    /** A washing line at height y + 1 between two posts. */
    static void line(StaircaseLeakRooms.Plan p,int x0,int x1,int y,int z){
        for(int x:new int[]{x0,x1}){p.put(x,y,z,outside(LINE_POST_LOW,Direction.SOUTH));p.put(x,y+1,z,outside(LINE_POST_TOP,Direction.SOUTH));}
        p.box(x0+1,y+1,z,x1-1,y+1,z,outside(LINE_ROPE,Direction.SOUTH));
    }
    /** An iron street lamp, four blocks high. */
    static void lamp(StaircaseLeakRooms.Plan p,int x,int y,int z,Direction facing){
        p.put(x,y,z,outside(LAMP_FOOT,facing));p.box(x,y+1,z,x,y+2,z,outside(LAMP_POST,facing));p.put(x,y+3,z,outside(LAMP_HEAD,facing));
    }
    /** The street before the front door: flagstones, the stump of the pear tree whose roots lifted them, a lamp, the road, and the houses across it. */
    static void street(StaircaseLeakRooms.Plan p){
        sky(p,Hour.NIGHT,0,11);p.box(-11,-1,1,11,-1,2,mat("paving"));p.box(-11,-1,3,11,-1,3,mat("curb"));p.box(-11,-1,4,11,-1,8,mat("road"));p.box(-11,-1,9,11,-1,9,mat("curb"));
        p.box(-11,-1,10,11,-1,10,mat("brick"));terrace(p,Direction.NORTH,10,0,-11,11,true,1,2);
        lamp(p,-3,0,3,Direction.SOUTH);p.put(-5,0,2,outside(STUMP,Direction.SOUTH));p.put(-4,0,2,outside(PAVING_LIFTED,Direction.SOUTH));p.put(1,0,1,outside(MILK_BOTTLES,Direction.SOUTH));p.put(0,0,1,WovenRugBlock.mat(WovenRugBlock.Weave.HOUSEHOLD));
    }
    /** The street before a front room whose window looks north; it lies a step lower than the floor. */
    static void front(StaircaseLeakRooms.Plan p,int back){
        sky(p,Hour.NIGHT,-19,back);p.box(-11,-2,back-2,11,-2,back-1,mat("paving"));p.box(-11,-2,back-3,11,-2,back-3,mat("curb"));p.box(-11,-2,-16,11,-2,back-4,mat("road"));p.box(-11,-2,-17,11,-2,-17,mat("curb"));
        p.box(-11,-2,-18,11,-2,-18,mat("brick"));terrace(p,Direction.SOUTH,-18,-1,-11,11,true,1,3);lamp(p,-5,-1,back-3,Direction.SOUTH);
    }
    /** The same street with Mara's car in the middle of the scene, parked along the curb: houses down both sides and across both ends. */
    static void along(StaircaseLeakRooms.Plan p){
        sky(p,Hour.NIGHT,-20,11);p.box(-11,-1,-19,11,-1,10,mat("paving"));p.box(-7,-1,-17,2,-1,8,mat("road"));for(int x:new int[]{-8,3})p.box(x,-1,-17,x,-1,8,mat("curb"));for(int z:new int[]{-18,9})p.box(-8,-1,z,3,-1,z,mat("curb"));
        terrace(p,Direction.WEST,7,0,-19,10,true,1,3);terrace(p,Direction.EAST,-11,0,-19,10,true,1,1);terrace(p,Direction.SOUTH,-19,0,-10,6,true,1,4);terrace(p,Direction.NORTH,10,0,-10,6,true,1,0);
        lamp(p,3,0,-7,Direction.WEST);lamp(p,-8,0,-13,Direction.EAST);lamp(p,3,0,6,Direction.WEST);p.put(5,0,-3,outside(STUMP,Direction.WEST));p.put(5,0,-2,outside(PAVING_LIFTED,Direction.WEST));
    }

    // ------------------------------------------------------------------------------------------------ the car
    /** Mara's car from its nose to its tail, a row a line, from the driver's side to the passenger's; nothing where a thing of the household's stands. */
    private static final HouseholdCarBlock.Kind[][] BODY={
        {NOSE_LEFT,NOSE_LAMP_LEFT,NOSE_GRILLE,NOSE_LAMP_RIGHT,NOSE_RIGHT},{WING_LEFT,BONNET_LEFT,BONNET,BONNET_RIGHT,WING_RIGHT},{DOOR_FRONT_LEFT,PEDALS,CONSOLE,null,DOOR_FRONT_RIGHT},
        {DOOR_LEFT,null,null,null,DOOR_RIGHT},{SIDE_LEFT,REAR_SEAT_LEFT,REAR_SEAT,REAR_SEAT_RIGHT,SIDE_RIGHT},{TAIL_LEFT,BOOT_LEFT,BOOT,BOOT_RIGHT,TAIL_RIGHT}},
        GLASS={{},{PILLAR_FRONT_LEFT,SCREEN_LEFT,SCREEN,SCREEN_RIGHT,PILLAR_FRONT_RIGHT},{GLASS_FRONT_LEFT,null,null,null,GLASS_FRONT_RIGHT},{GLASS_LEFT,null,null,null,GLASS_RIGHT},
        {GLASS_REAR_LEFT,null,null,null,GLASS_REAR_RIGHT},{PILLAR_REAR_LEFT,REAR_SCREEN_LEFT,REAR_SCREEN,REAR_SCREEN_RIGHT,PILLAR_REAR_RIGHT}},
        TOP={{},{ROOF_FRONT_LEFT,ROOF_FRONT,ROOF_FRONT_MIRROR,ROOF_FRONT,ROOF_FRONT_RIGHT},{ROOF_LEFT,ROOF,ROOF,ROOF,ROOF_RIGHT},{ROOF_LEFT,ROOF,ROOF_LAMP,ROOF,ROOF_RIGHT},{ROOF_LEFT,ROOF,ROOF,ROOF,ROOF_RIGHT},
        {ROOF_BACK_LEFT,ROOF_BACK,ROOF_BACK,ROOF_BACK,ROOF_BACK_RIGHT}};
    /** The car stands with the middle of its front seats at x, z, its nose toward `nose`, with its seats, lever, wheel and radio in it. */
    static void car(StaircaseLeakRooms.Plan p,int x,int z,Direction nose){
        var layers=new HouseholdCarBlock.Kind[][][]{BODY,GLASS,TOP};var back=nose.getOpposite();
        for(int y=0;y<3;y++)for(int row=0;row<6;row++)for(int side=0;side<layers[y][row].length;side++)if(layers[y][row][side]!=null)part(p,x,z,nose,side-2,y,row-3,HouseholdCarBlock.of(layers[y][row][side],nose));
        for(int side=-1;side<2;side++)for(int row=-1;row<2;row++){part(p,x,z,nose,side,-1,row,HouseholdCarBlock.of(FLOOR,nose));part(p,x,z,nose,side,-2,row,Blocks.DIRT.defaultBlockState());}
        for(int side=-1;side<2;side+=2)part(p,x,z,nose,side,0,0,thing(StaircaseLeakProps.Kind.CAR_SEAT,nose));
        part(p,x,z,nose,0,0,0,thing(StaircaseLeakProps.Kind.HANDBRAKE_DOWN,back));part(p,x,z,nose,-1,1,-1,thing(StaircaseLeakProps.Kind.CAR_WHEEL,back));part(p,x,z,nose,0,1,-1,thing(StaircaseLeakProps.Kind.RADIO_OFF,back));
    }
    /** The same car with its passenger door open. */
    static void doorOpen(StaircaseLeakRooms.Plan p,int x,int z,Direction nose){
        part(p,x,z,nose,2,0,-1,HouseholdCarBlock.of(SILL_FRONT_RIGHT,nose));part(p,x,z,nose,2,0,0,HouseholdCarBlock.of(SILL_RIGHT,nose));for(int along=-1;along<1;along++)part(p,x,z,nose,2,1,along,Blocks.AIR.defaultBlockState());
        part(p,x,z,nose,3,0,-1,HouseholdCarBlock.of(DOOR_OPEN_LOW,nose));part(p,x,z,nose,3,1,-1,HouseholdCarBlock.of(DOOR_OPEN_HIGH,nose));
    }
    /** The cell `side` to the passenger's side and `along` toward the tail, in a car whose nose points toward `nose`. */
    static void part(StaircaseLeakRooms.Plan p,int x,int z,Direction nose,int side,int y,int along,BlockState s){
        var right=nose.getClockWise();p.put(x+right.getStepX()*side-nose.getStepX()*along,y,z+right.getStepZ()*side-nose.getStepZ()*along,s);
    }
}
