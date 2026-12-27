package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import static io.github.knaitoe.theoldesthouse.labyrinth.GhostsSetBlock.Kind.*;

/** The Barretts' home where the days are filmed: downstairs, landing, two bedrooms and a basement; BarrettHome makes the rest of the house (0.4.121, condensed in 0.4.174). */
public final class GhostsSetRooms {
    /** The column the stair's banister stands in: the treads' open (east) edge. */
    public static final int STAIR_RAIL_X=-1;
    public static final BlockPos TABLE=new BlockPos(0,0,-19),MARJORIE_ROOM=new BlockPos(-7,5,-24),
            MERRY_ROOM=new BlockPos(7,5,-23),BASEMENT=new BlockPos(7,-4,-18),MONITOR_AT=new BlockPos(8,0,-11),MARJORIE_NIGHTSTAND=new BlockPos(-4,5,-25),EXORCISM_DESK=new BlockPos(-3,5,-22);
    /** Where the plates stand on the table, from the first cell to the last: what is on them changes with the day, and client/GhostsTakeClient has these cells drawn anew. */
    public static final BlockPos PLATES=new BlockPos(0,1,-20),PLATES_END=new BlockPos(1,1,-18);
    /** 0.4.326 (owner: "drawer should not begin opened. Should also be rotated and placed against wall"): Marjorie's desk stands against
     *  her room's east wall under her pinboard, its drawer facing the bed. */
    public static final Direction EXORCISM_FACING=Direction.WEST;
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private GhostsSetRooms() {}
    static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    static void fill(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){BuildBlocks.box(l,b.offset(x0,y0,z0),b.offset(x1,y1,z1),s,F);}
    static void prop(ServerLevel l,BlockPos b,int x,int y,int z,GhostsSetBlock.Kind k,Direction f) { set(l,b,x,y,z,k==CASE?LiteraryRegistry.GHOST_CASE.get().defaultBlockState().setValue(GhostsCaseBlock.FACING,f):GhostsSetBlock.of(k,f)); }
    private static void furniture(ServerLevel l,BlockPos b,int x,int y,int z,HouseholdFurnitureBlock.Kind k,Direction f) {set(l,b,x,y,z,HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState().setValue(HouseholdFurnitureBlock.KIND,k).setValue(HouseholdFurnitureBlock.FACING,f));}
    private static void literary(ServerLevel l,BlockPos b,BlockPos rel,LiteraryPropBlock.Kind k,Direction f){set(l,b,rel.getX(),rel.getY(),rel.getZ(),LiteraryRegistry.PROP.get().defaultBlockState().setValue(LiteraryPropBlock.KIND,k).setValue(LiteraryPropBlock.FACING,f));}
    private static void door(ServerLevel l,BlockPos b,int x,int y,int z,Direction f){var state=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,f).setValue(DoorBlock.OPEN,true);set(l,b,x,y,z,state);set(l,b,x,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));}
    public static void build(ServerLevel l,BlockPos b) {
        // 0.4.174 (owner: "condense house - make it into a appropriately smaller, more lived in structure"): one family
        // house twenty-one blocks across and twenty-five deep, two storeys over a basement. Painted walls; the old
        // wallpaper was the production's.
        var wall=BarrettHomeBlock.of(BarrettHomeBlock.Kind.PAINT); var floor=GhostsSetBlock.of(FLOOR,Direction.NORTH); var air=Blocks.AIR.defaultBlockState();
        var storey=BarrettHomeBlock.of(BarrettHomeBlock.Kind.STOREY);
        fill(l,b,-11,-1,-26,11,-1,0,floor);fill(l,b,-11,10,-26,11,11,0,GhostsSetBlock.of(CEILING,Direction.NORTH));
        for(int y=0;y<=9;y++) {
            fill(l,b,-11,y,-26,11,y,-26,wall);fill(l,b,-11,y,0,11,y,0,wall);
            fill(l,b,-11,y,-26,-11,y,0,wall);fill(l,b,11,y,-26,11,y,0,wall);
        }
        // One floor between the storeys, open over the hall: the stair climbs through a two-storey foyer to the landing.
        fill(l,b,-10,4,-25,10,4,-1,storey);fill(l,b,-3,4,-8,3,4,-1,air);
        // Downstairs the front room, the hall and the den are along the front; behind them the open kitchen and dining room,
        // and the utility strip with the basement stair. The family's ordinary door joins the hall to the dining room.
        fill(l,b,-4,0,-11,-4,3,-1,wall);fill(l,b,-4,0,-10,-4,2,-9,air);
        fill(l,b,4,0,-11,4,3,-1,wall);fill(l,b,4,0,-3,4,2,-2,air);
        fill(l,b,-10,0,-12,10,3,-12,wall);door(l,b,0,0,-12,Direction.SOUTH);fill(l,b,-7,0,-12,-6,2,-12,air);door(l,b,6,0,-12,Direction.SOUTH);
        fill(l,b,5,0,-25,5,3,-13,wall);fill(l,b,5,0,-14,5,2,-13,air);
        // Upstairs: John and Sarah's room and the bathroom along the front, the landing and its corridor, then the girls'
        // rooms and their bathroom between them at the back.
        fill(l,b,-4,5,-10,-4,9,-1,wall);fill(l,b,4,5,-10,4,9,-1,wall);
        fill(l,b,-10,5,-11,-4,9,-11,wall);fill(l,b,4,5,-11,10,9,-11,wall);door(l,b,-7,5,-11,Direction.NORTH);door(l,b,7,5,-11,Direction.NORTH);
        fill(l,b,-10,5,-14,10,9,-14,wall);door(l,b,-6,5,-14,Direction.SOUTH);door(l,b,0,5,-14,Direction.SOUTH);door(l,b,6,5,-14,Direction.SOUTH);
        fill(l,b,-2,5,-25,-2,9,-15,wall);fill(l,b,3,5,-25,3,9,-15,wall);
        // The plaster Marjorie's climb on day three cracks, in her room's west wall.
        prop(l,b,-11,7,-24,PLASTER,Direction.EAST);
        // Five broad, backed treads against the front room's wall rise to the landing; the entrance and its approach stay clear.
        for(int i=0;i<5;i++)for(int x=-3;x<=-1;x++) {
            fill(l,b,x,-1,-4-i,x,i-1,-4-i,floor);
            set(l,b,x,i,-4-i,GhostsSetBlock.of(STAIR,Direction.NORTH));
        }
        // The banister stands on the treads' open edge and turns at a newel into the landing's banister (0.4.201).
        for(int i=0;i<5;i++)prop(l,b,STAIR_RAIL_X,i+1,-4-i,i==4?STAIR_RAIL_TOP:STAIR_RAIL,Direction.NORTH);
        // The landing's banister over the foyer, where the day-six leap is filmed; the stair's head is kept clear.
        for(int x=0;x<=3;x++)prop(l,b,x,5,-9,RAIL,Direction.EAST);
        for(int[] at:new int[][]{{-8,3,-23},{2,3,-24},{-8,9,-23},{-8,9,-17},{8,9,-23},{8,9,-17}})prop(l,b,at[0],at[1],at[2],LAMP,Direction.NORTH);
        // One two-by-three table, four corner legs, and chairs close enough to eat.
        for(int x=0;x<=1;x++)for(int z=-20;z<=-18;z++)set(l,b,x,0,z,tableState(x,z));
        for(int x=PLATES.getX();x<=PLATES_END.getX();x++)for(int z=PLATES.getZ();z<=PLATES_END.getZ();z+=2)prop(l,b,x,PLATES.getY(),z,x==1&&z==-20?PLAIN_PLATE:PLATE,Direction.NORTH);
        for(int x:new int[]{-1,2})for(int z:new int[]{-20,-18})prop(l,b,x,0,z,CHAIR,x<0?Direction.EAST:Direction.WEST);
        // The kitchen along the back wall, either side of the back door.
        for(int x=-9;x<=-4;x++)prop(l,b,x,0,-25,x==-7?SINK:x==-5?COOKER:COUNTER,Direction.SOUTH);
        prop(l,b,-9,1,-25,JUG,Direction.SOUTH);prop(l,b,-4,1,-25,BOOKS_COOK,Direction.SOUTH);
        // 0.4.202: the day-one interviews are shot in the living room now, its two armchairs facing each other (BarrettHome).
        // Distinct, lived-in bedrooms rather than a bed on the stage: books, the borrowed hat, a jug trap and the sisters' pictures.
        prop(l,b,-7,5,-24,BED_HEAD,Direction.NORTH);prop(l,b,-7,5,-23,BED_FOOT,Direction.NORTH);
        prop(l,b,9,5,-25,BED_HEAD,Direction.NORTH);prop(l,b,9,5,-24,BED_FOOT,Direction.NORTH);
        // 0.4.220: bedroom furniture rather than kitchen counters, a chest of drawers and a nightstand at the bed's head.
        furniture(l,b,-10,5,-25,HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.SOUTH);prop(l,b,-10,6,-25,BOOKS_PAPERBACK,Direction.SOUTH);
        furniture(l,b,MARJORIE_NIGHTSTAND.getX(),MARJORIE_NIGHTSTAND.getY(),MARJORIE_NIGHTSTAND.getZ(),HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.SOUTH);prop(l,b,MARJORIE_NIGHTSTAND.getX(),MARJORIE_NIGHTSTAND.getY()+1,MARJORIE_NIGHTSTAND.getZ(),HAT,Direction.SOUTH);
        var desk=EXORCISM_DESK;prop(l,b,desk.getX(),desk.getY(),desk.getZ(),WRITING_DESK,EXORCISM_FACING);
        furniture(l,b,6,5,-25,HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.SOUTH);prop(l,b,6,6,-25,BOOKS_PICTURE,Direction.SOUTH);prop(l,b,4,6,-21,DRAWING,Direction.EAST);
        // 0.4.220 (owner: "what even is that"): the heavy jug stood in the wall over Merry's door, a hole through to the corridor;
        // it is on top of her bookshelf by the door now, where it could fall.
        prop(l,b,4,6,-17,JUG,Direction.EAST);prop(l,b,9,5,-17,BOOKS_LIBRARY,Direction.NORTH);
        // Basement beneath the dining room and the utility strip, reached by an enclosed stair at the strip's front.
        fill(l,b,3,-5,-26,11,-5,-13,GhostsSetBlock.of(TILE,Direction.NORTH));
        for(int y=-4;y<=-2;y++) {
            fill(l,b,3,y,-26,11,y,-26,GhostsSetBlock.of(PANEL,Direction.NORTH));
            fill(l,b,3,y,-13,11,y,-13,GhostsSetBlock.of(PANEL,Direction.NORTH));
            fill(l,b,3,y,-26,3,y,-13,GhostsSetBlock.of(PANEL,Direction.NORTH));
            fill(l,b,11,y,-26,11,y,-13,GhostsSetBlock.of(PANEL,Direction.NORTH));
        }
        fill(l,b,4,-4,-25,10,-2,-14,air);
        for(int i=0;i<4;i++)for(int x=7;x<=9;x++) {
            set(l,b,x,-1,-14-i,air);
            set(l,b,x,-1-i,-14-i,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
        }
        // 0.4.199 (owner: "remove the banisters atop the basement drop so the room behind is actually accessible"): the
        // stairwell is open, with the strip's floor either side of it, so the washer and the shelves behind it can be reached.
        prop(l,b,4,-2,-24,LAMP,Direction.SOUTH);prop(l,b,10,-4,-24,CASE,Direction.WEST);
        prop(l,b,5,-4,-25,BOOKS,Direction.SOUTH);
        // Production equipment is kept against supported surfaces, leaving the rooms useful to a moving camera operator.
        // 0.4.220 (owner: "something should be on the monitor"): the crew's field monitor shows the camera's live picture.
        prop(l,b,8,0,-11,COUNTER,Direction.NORTH);set(l,b,8,1,-11,BarrettHomeBlock.of(BarrettHomeBlock.Kind.FIELD_MONITOR,Direction.SOUTH));prop(l,b,9,0,-11,CASE,Direction.SOUTH);
        prop(l,b,6,0,-1,CASE,Direction.NORTH);prop(l,b,5,0,-9,CAMERA,Direction.EAST);
        literary(l,b,LiteraryRooms.BOOTH,LiteraryPropBlock.Kind.RECEIVER,Direction.WEST);
        for(var at:new BlockPos[]{new BlockPos(-10,0,-13),new BlockPos(4,0,-25)})literary(l,b,at,LiteraryPropBlock.Kind.LIGHT_STAND,Direction.SOUTH);
        BarrettHome.build(l,b);
        BuildBlocks.after(l,()->{var data=LabyrinthData.get(l.getServer());GhostsSet.markBuilt(data,b);});
    }
    public static net.minecraft.world.level.block.state.BlockState tableState(int x,int z){
        if(x==0&&z==-20)return GhostsSetBlock.of(BOLTS,Direction.NORTH);
        if(z==-19)return GhostsSetBlock.of(GhostsSetBlock.Kind.TABLE,Direction.NORTH);
        return GhostsSetBlock.of(TABLE_LEG,z==-20?Direction.EAST:x==0?Direction.WEST:Direction.SOUTH);
    }
}
