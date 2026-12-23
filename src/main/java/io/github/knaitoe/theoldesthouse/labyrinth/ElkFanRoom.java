package io.github.knaitoe.theoldesthouse.labyrinth;

import static net.minecraft.core.Direction.*;

import io.github.knaitoe.theoldesthouse.house.*;
import java.util.LinkedHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The living room of the elk and the fan, built whole here since 0.4.827 (docs/FAN_ROOM_0_4_827.md). It was a plain shell that three passes
 * dressed one after another, each blind to the last: so there came to be curtains on a wall with no window in it, a strip of paper by
 * itself, a fire on the boards and no chimney.
 *
 * Cells are counted from the room's base. The reader comes in at the south, by a short front hall. The fan hangs over the middle of the
 * carpet and the old folding ladder stands under it. To the east is the chimney breast with a sofa drawn up to the fire: the blade throws
 * whoever stood under it too long that way, down onto the hearth. To the west are the tenant's chair, and their notebook on a table by the
 * window. The way on is in the north wall, at the end of a short passage.
 */
public final class ElkFanRoom {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private static final BlockState AIR=Blocks.AIR.defaultBlockState();
    /** The walls' courses from the floor up: of the living room, and of the hall and the passage, which are lower. */
    private static final String[] HIGH={"baseboard","paper","paper","paper","paper","rail","plaster","cornice"},LOW={"baseboard","paper","rail"};
    private ElkFanRoom(){}

    public static void build(ServerLevel l,BlockPos b){
        var r=LabyrinthPlace.ELK_FAN.room();fill(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),r.maxZ(),LabyrinthBuilder.SOLID);
        shell(l,b,-1,1,-6,-1,LOW);shell(l,b,3,5,-27,-26,LOW);shell(l,b,-8,8,-24,-8,HIGH);opening(l,b,-1,1,-7,NORTH);opening(l,b,3,5,-25,SOUTH);
        for(int x=-4;x<=4;x++)for(int z=-22;z<=-12;z++)put(l,b,x,-1,z,ElkFanBlock.Carpet.at(x,z,-4,-22,4,-12));
        window(l,b,new BlockPos(-5,1,-25),SOUTH);window(l,b,new BlockPos(-9,1,-9),EAST);fireplace(l,b);

        // Under the fan: the ladder, and the tools on a table brought up beside it.
        LiteraryRooms.prop(l,b,LiteraryRooms.FAN,LiteraryPropBlock.Kind.FAN,SOUTH);frame(b).forEach((at,s)->BuildBlocks.set(l,at,s,F));
        on(l,b,HouseholdFurnitureBlock.Kind.FORMICA_TABLE,SOUTH,SceneHuntReview.TOOLS,VignetteDetailBlock.state(VignetteDetailBlock.Kind.TOOL_TRAY,SOUTH));
        put(l,b,-8,2,-16,VignetteDetailBlock.state(VignetteDetailBlock.Kind.REPAIR_DIAGRAM,EAST));

        // By the west window: the notebook, a lamp at the wall behind it, a stool to either side.
        on(l,b,HouseholdFurnitureBlock.Kind.FORMICA_TABLE,EAST,LiteraryRooms.source(LabyrinthPlace.ELK_FAN),VignetteDetailBlock.state(VignetteDetailBlock.Kind.FIELD_NOTEBOOK,SOUTH));
        lamp(l,b,-8,-13,EAST);furniture(l,b,-7,-12,HouseholdFurnitureBlock.Kind.KITCHEN_STOOL,NORTH);furniture(l,b,-7,-14,HouseholdFurnitureBlock.Kind.KITCHEN_STOOL,SOUTH);

        // The tenant's chair, a lamp at its arm, a bookcase in the corner behind.
        furniture(l,b,-8,-20,HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,EAST);cushion(l,b,-8,-20,EAST);lamp(l,b,-8,-21,EAST);detail(l,b,-8,2,-20,SceneDetailBlock.Kind.FRAME,EAST);
        fill(l,b,-8,0,-24,-8,1,-23,Blocks.BOOKSHELF.defaultBlockState());detail(l,b,-8,2,-24,SceneDetailBlock.Kind.VASE,EAST);detail(l,b,-8,2,-23,SceneDetailBlock.Kind.BOOKS,EAST);

        // Along the north wall: drawers between the window and the passage, a second bookcase beyond it.
        on(l,b,HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,SOUTH,new BlockPos(-1,1,-24),VignetteDetailBlock.state(VignetteDetailBlock.Kind.RECORDER,SOUTH));
        on(l,b,HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,SOUTH,new BlockPos(0,1,-24),SceneDetailBlock.state(SceneDetailBlock.Kind.TABLE_LAMP,SOUTH));detail(l,b,-1,2,-24,SceneDetailBlock.Kind.FRAME,SOUTH);
        fill(l,b,7,0,-24,8,1,-24,Blocks.BOOKSHELF.defaultBlockState());detail(l,b,7,2,-24,SceneDetailBlock.Kind.FILE_TRAY,SOUTH);detail(l,b,8,2,-24,SceneDetailBlock.Kind.CROCK,SOUTH);

        // Two chairs with a lamp between them, south of the chimney; and the hall.
        for(int z:new int[]{-12,-10}){furniture(l,b,8,z,HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,WEST);cushion(l,b,8,z,WEST);}
        lamp(l,b,8,-11,WEST);detail(l,b,5,2,-8,SceneDetailBlock.Kind.FRAME,NORTH);
        detail(l,b,-1,1,-4,SceneDetailBlock.Kind.COAT,EAST);detail(l,b,-1,1,-3,SceneDetailBlock.Kind.COAT,EAST);detail(l,b,-1,0,-4,SceneDetailBlock.Kind.SHOES,EAST);
        put(l,b,1,1,-4,ElkFanBlock.of(ElkFanBlock.Kind.SCONCE,WEST,0));put(l,b,3,1,-26,ElkFanBlock.of(ElkFanBlock.Kind.SCONCE,EAST,0));
        BuildBlocks.after(l,()->ElkFanSequence.markDressed(l,b));
    }

    /** One room: the air in it, boards under it, a ceiling over it, and round it four walls laid in their courses. */
    private static void shell(ServerLevel l,BlockPos b,int x0,int x1,int z0,int z1,String[] courses){
        int top=courses.length;fill(l,b,x0-1,-1,z0-1,x1+1,-1,z1+1,ElkFanRegistry.state("boards"));fill(l,b,x0-1,top,z0-1,x1+1,top,z1+1,ElkFanRegistry.state("ceiling"));
        for(int y=0;y<top;y++)fill(l,b,x0-1,y,z0-1,x1+1,y,z1+1,ElkFanRegistry.state(courses[y]));
        fill(l,b,x0,0,z0,x1,top-1,z1,AIR);
    }
    /** A way through the living room's south or north wall, as high as what lies behind it, cased on the room's side. {@code in} is the way into the room. */
    private static void opening(ServerLevel l,BlockPos b,int x0,int x1,int z,Direction in){
        fill(l,b,x0,0,z,x1,LOW.length-1,z,AIR);int at=z+in.getStepZ(),left=in==NORTH?x1+1:x0-1,right=in==NORTH?x0-1:x1+1;
        for(int y=0;y<LOW.length;y++){put(l,b,left,y,at,ElkFanBlock.of(ElkFanBlock.Kind.CASING,in,0));put(l,b,right,y,at,ElkFanBlock.of(ElkFanBlock.Kind.CASING,in,1));}
        put(l,b,left,LOW.length,at,ElkFanBlock.of(ElkFanBlock.Kind.CASING,in,2));put(l,b,right,LOW.length,at,ElkFanBlock.of(ElkFanBlock.Kind.CASING,in,4));
        for(int x=x0;x<=x1;x++)put(l,b,x,LOW.length,at,ElkFanBlock.of(ElkFanBlock.Kind.CASING,in,3));
    }
    /** A pair of sash windows with their curtains drawn back, the rod over them and a radiator under each. {@code foot} is the left one's lowest cell, in the wall, as one looks at it. */
    private static void window(ServerLevel l,BlockPos b,BlockPos foot,Direction in){
        var along=in.getOpposite().getClockWise();
        for(int side=0;side<2;side++){var pane=foot.relative(along,side);var front=pane.relative(in);var cloth=front.relative(along,side==0?-1:1);
            for(int y=0;y<3;y++)put(l,b,pane.getX(),1+y,pane.getZ(),ElkFanBlock.of(ElkFanBlock.Kind.WINDOW,in,3*side+y));
            furniture(l,b,front.getX(),front.getZ(),HouseholdFurnitureBlock.Kind.RADIATOR,in);put(l,b,front.getX(),4,front.getZ(),ElkFanBlock.of(ElkFanBlock.Kind.ROD,in,0));
            for(int y=0;y<=4;y++)put(l,b,cloth.getX(),y,cloth.getZ(),ElkFanBlock.of(ElkFanBlock.Kind.CURTAIN,in,3*side+(y==0?0:y==4?2:1)));
        }
    }
    /** The chimney breast in the east wall, its firebox and hearth, the shelf and what stands on it, and the sofa drawn up to it. */
    private static void fireplace(ServerLevel l,BlockPos b){
        var soot=ElkFanRegistry.state("soot_brick");fill(l,b,9,-1,-21,10,2,-17,soot);fill(l,b,8,-1,-21,8,-1,-17,soot);fill(l,b,8,0,-21,8,HIGH.length-1,-17,ElkFanRegistry.state("brick"));
        fill(l,b,8,0,-20,9,1,-18,AIR);fill(l,b,7,-1,-21,7,-1,-17,ElkFanRegistry.state("tile"));put(l,b,9,0,-19,ElkFanBlock.of(ElkFanBlock.Kind.GRATE,WEST,0));
        for(int z=-21;z<=-17;z++)put(l,b,7,2,z,ElkFanBlock.of(ElkFanBlock.Kind.MANTEL,WEST,z==-21?0:z==-17?2:1));
        put(l,b,7,3,-21,Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES,2).setValue(CandleBlock.LIT,true));detail(l,b,7,3,-17,SceneDetailBlock.Kind.VASE,WEST);detail(l,b,7,4,-19,SceneDetailBlock.Kind.CLOCK,WEST);
        for(int z=-20;z<=-18;z++)furniture(l,b,4,z,HouseholdFurnitureBlock.Kind.BLUE_SOFA,EAST);
        cushion(l,b,4,-20,EAST);cushion(l,b,4,-18,EAST);furniture(l,b,5,-18,HouseholdFurnitureBlock.Kind.FOOTSTOOL,EAST);
    }
    private static void put(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void fill(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++)put(l,b,x,y,z,s);}
    private static void furniture(ServerLevel l,BlockPos b,int x,int z,HouseholdFurnitureBlock.Kind kind,Direction facing){put(l,b,x,0,z,HouseholdFurnitureBlock.state(kind,facing));}
    private static void detail(ServerLevel l,BlockPos b,int x,int y,int z,SceneDetailBlock.Kind kind,Direction facing){put(l,b,x,y,z,SceneDetailBlock.state(kind,facing));}
    private static void cushion(ServerLevel l,BlockPos b,int x,int z,Direction facing){put(l,b,x,1,z,VignetteDetailBlock.state(VignetteDetailBlock.Kind.CUSHION,facing));}
    /** A thing and the piece of furniture it lies on. */
    private static void on(ServerLevel l,BlockPos b,HouseholdFurnitureBlock.Kind kind,Direction facing,BlockPos at,BlockState thing){furniture(l,b,at.getX(),at.getZ(),kind,facing);put(l,b,at.getX(),at.getY(),at.getZ(),thing);}
    private static void lamp(ServerLevel l,BlockPos b,int x,int z,Direction facing){on(l,b,HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,facing,new BlockPos(x,1,z),SceneDetailBlock.state(SceneDetailBlock.Kind.TABLE_LAMP,facing));}

    /** The folding ladder's cells, where it stands. */
    public static java.util.Map<BlockPos,BlockState> frame(BlockPos b){
        var cells=new LinkedHashMap<BlockPos,BlockState>();
        for(int part=0;part<30;part++)if(FanLadderGeometry.BOXES[part].length>0)
            cells.put(b.offset(0,part/5,-17+part%5-2),FanLadderBlock.part(part));
        return cells;
    }
    public static boolean standing(ServerLevel l,BlockPos b){return frame(b).entrySet().stream().allMatch(e->l.getBlockState(e.getKey()).equals(e.getValue()));}
    public static boolean onLadder(net.minecraft.server.level.ServerPlayer p,BlockPos b){
        return p.getY()>=b.getY()+4.5&&p.getY()<b.getY()+6&&Math.abs(p.getX()-b.getX()-.5)<1.2
                &&Math.abs(p.getZ()-b.getZ()+16.5)<1.2&&standing(p.serverLevel(),b);
    }
}
