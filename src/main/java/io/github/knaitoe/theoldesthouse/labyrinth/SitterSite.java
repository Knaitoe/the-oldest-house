package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/**
 * He Did It (HeDidIt, docs/HE_DID_IT_0_4_819.md): the family's house, on three floors. All positions are relative to the place's base,
 * the floor under the front door (the House's door); north is negative z.
 * <ul>
 * <li><b>Ground floor</b> (standing at y 0): the front hall running north from the door, the hall table with the parents' note on it
 * and the table where the account is left, the door on beside the front door; the kitchen to the west through its door (the table,
 * Bea's chair, his chair at the end facing the kitchen door, a chair for each sitter, the sink, the fridge with her drawing); the
 * sitting room to the east (the sofa, a lamp); the stairs up beyond the sitting room, the cupboard under them (its door in the sitting
 * room's north wall); the cellar door at the hall's north end.</li>
 * <li><b>Upstairs</b> (standing at y 5): the landing along the top of the stairs (the laundry basket, the landing light, a window at
 * its west end), the bathroom (the bath), Bea's room (her bed, her lamp, the wardrobe), its door at the head of the stairs.</li>
 * <li><b>The cellar</b> (standing at y -5), down a narrow stair from the cellar door: the blanket chest under a bare bulb.</li>
 * </ul>
 */
public final class SitterSite {
    private SitterSite(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    public static final int WEST=-11,EAST=11,NORTH=-24,BOTTOM=-7,TOP=10,SOUTH=0;
    /** An area of the house: its air from (x0,y0,z0) to (x1,y1,z1), standing on y0. */
    public record Area(int x0,int y0,int z0,int x1,int y1,int z1){
        public boolean contains(Vec3 r){return r.x>=x0&&r.x<x1+1&&r.z>=z0&&r.z<z1+1&&r.y>y0-.5&&r.y<y1+1;}
        public Vec3 middle(){return new Vec3((x0+x1+1)/2.0,y0,(z0+z1+1)/2.0);}
    }
    /** The rooms, in the order a point is looked for in them (the cupboard before the stairs over it, the stairs before the landing). */
    public enum Room {
        CUPBOARD(new Area(5,0,-11,7,1,-10)),STAIRS(new Area(2,0,-11,7,7,-10)),CELLAR(new Area(-4,-5,-22,4,-3,-18)),CELLAR_STAIRS(new Area(0,-4,-17,0,2,-13)),
        HALL(new Area(-1,0,-12,1,2,-1)),KITCHEN(new Area(-9,0,-12,-3,2,-2)),SITTING(new Area(3,0,-8,9,2,-2)),
        LANDING(new Area(-9,5,-12,9,7,-10)),BATHROOM(new Area(-9,5,-8,-4,7,-2)),BEDROOM(new Area(0,5,-8,8,7,-2));
        public final Area area;Room(Area a){area=a;}
        /** The cellar stairs are the cellar's, for who is where. */
        public Room counted(){return this==CELLAR_STAIRS?CELLAR:this;}
    }
    public static @Nullable Room roomAt(Vec3 r){for(var room:Room.values())if(room.area.contains(r))return room.counted();return null;}
    public static boolean inside(Vec3 r){return roomAt(r)!=null;}

    // ------------------------------------------------------------------------------------------------ where things are
    /** The parents' note on the hall table by the door (the first paper); the page from Bea's drawing pad beside it (the account). */
    public static final BlockPos SOURCE=new BlockPos(1,0,-2),ENDING=new BlockPos(1,0,-3);
    /** The door on, in the front wall beside the front door, facing into the hall. */
    public static final BlockPos ONWARD=new BlockPos(-1,0,0);
    /** The kitchen table, its three cells west to east: his place at the end, Bea's, and one more laid. */
    public static final BlockPos HIS_PLACE=new BlockPos(-7,0,-6),HER_PLACE=new BlockPos(-6,0,-6),THIRD_PLACE=new BlockPos(-5,0,-6);
    /** His chair at the west end of the table, facing the kitchen door; Bea's on the south side by her place. */
    public static final BlockPos HIS_CHAIR=new BlockPos(-8,0,-6),HER_CHAIR=new BlockPos(-6,0,-5);
    /** A chair for each sitter. */
    public static final List<BlockPos> CHAIRS=List.of(new BlockPos(-5,0,-5),new BlockPos(-6,0,-7),new BlockPos(-5,0,-7),new BlockPos(-7,0,-7));
    public static final BlockPos SINK=new BlockPos(-9,0,-11),FRIDGE=new BlockPos(-9,0,-3),FRIDGE_TOP=FRIDGE.above();
    public static final BlockPos SOFA_LEFT=new BlockPos(9,0,-6),SOFA_RIGHT=new BlockPos(9,0,-5),SITTING_LAMP=new BlockPos(9,0,-8);
    public static final BlockPos BATH_TAP=new BlockPos(-8,5,-3),BATH_FOOT=new BlockPos(-7,5,-3);
    public static final BlockPos BED_HEAD=new BlockPos(8,5,-3),BED_FOOT=new BlockPos(7,5,-3),BED_LAMP=new BlockPos(8,5,-5);
    public static final BlockPos WARDROBE=new BlockPos(1,5,-2),WARDROBE_TOP=WARDROBE.above();
    public static final BlockPos LAUNDRY=new BlockPos(-8,5,-12),CHEST=new BlockPos(3,-5,-21);
    /** The bare bulbs: the hall's two, the kitchen's over the table, the bathroom's, the landing light, the cellar's. */
    public static final BlockPos HALL_BULB=new BlockPos(0,2,-4),HALL_BULB_2=new BlockPos(0,2,-10),KITCHEN_BULB=new BlockPos(-6,2,-9),BATH_BULB=new BlockPos(-6,7,-5),
        LANDING_LIGHT=new BlockPos(0,7,-11),CELLAR_BULB=new BlockPos(0,-3,-20);
    /** The doors, each hung in its doorway and facing the side it is come at from, opening away from it. */
    public enum Door {
        KITCHEN(new BlockPos(-2,0,-6),Direction.EAST,Room.KITCHEN),SITTING(new BlockPos(2,0,-5),Direction.WEST,Room.SITTING),CELLAR(new BlockPos(0,0,-13),Direction.SOUTH,Room.CELLAR),
        CUPBOARD(new BlockPos(6,0,-9),Direction.SOUTH,Room.CUPBOARD),BATHROOM(new BlockPos(-6,5,-9),Direction.NORTH,Room.BATHROOM),BEDROOM(new BlockPos(8,5,-9),Direction.NORTH,Room.BEDROOM);
        public final BlockPos at;public final Direction facing;public final Room room;Door(BlockPos at,Direction f,Room r){this.at=at;facing=f;room=r;}
        public static @Nullable Door of(Room r){for(var d:values())if(d.room==r)return d;return null;}
        public static @Nullable Door at(BlockPos rel){for(var d:values())if(d.at.equals(rel)||d.at.above().equals(rel))return d;return null;}
    }
    /** The lamp or bulb that lights a room, where it has one. */
    public static @Nullable BlockPos light(Room r){
        return switch(r){case KITCHEN->KITCHEN_BULB;case SITTING->SITTING_LAMP;case HALL->HALL_BULB;case BATHROOM->BATH_BULB;case BEDROOM->BED_LAMP;case LANDING->LANDING_LIGHT;case CELLAR->CELLAR_BULB;default->null;};
    }
    /** Where Bea counts for hide and seek, in the middle of the hall; where she stands at a doorway; her bed; her place at supper. */
    public static final Vec3 COUNTING=new Vec3(0,0,-7.5),SUPPER=new Vec3(-5.5,0,-4.5);

    // ------------------------------------------------------------------------------------------------ building
    static BlockState mat(String name){return ColdSite.mat(name);}
    static BlockState fit(HeDidItBlock.Kind kind,Direction facing,int stage){return HeDidItBlock.of(kind,facing,stage);}
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),NIGHT=Blocks.BLACK_CONCRETE.defaultBlockState(),FOOTING=Blocks.STONE_BRICKS.defaultBlockState(),
        PANE=Blocks.GLASS_PANE.defaultBlockState(),RAIL=Blocks.DARK_OAK_FENCE.defaultBlockState();
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}
    private static void room(ServerLevel l,BlockPos b,Area a,BlockState floor){box(l,b,a.x0(),a.y0(),a.z0(),a.x1(),a.y1(),a.z1(),AIR);box(l,b,a.x0(),a.y0()-1,a.z0(),a.x1(),a.y0()-1,a.z1(),floor);}

    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,NIGHT);
        // The house: its footing, papered walls, boards and plaster; then every room carved out of it.
        box(l,b,-10,BOTTOM+1,-23,10,-1,-1,FOOTING);
        box(l,b,-10,-1,-13,10,8,0,mat("paper"));
        box(l,b,-10,3,-13,10,4,-1,mat("plaster"));box(l,b,-10,8,-13,10,8,-1,mat("plaster"));
        room(l,b,Room.HALL.area,mat("boards"));room(l,b,Room.KITCHEN.area,mat("lino"));room(l,b,Room.SITTING.area,mat("boards"));
        room(l,b,Room.LANDING.area,mat("runner"));room(l,b,Room.BATHROOM.area,mat("lino"));room(l,b,Room.BEDROOM.area,mat("boards"));
        box(l,b,-5,-6,-23,5,-2,-17,mat("render"));room(l,b,Room.CELLAR.area,mat("flags"));
        // The stairs up, rising east beyond the sitting room, open from the hall; the cupboard under their top half.
        box(l,b,2,0,-11,7,7,-10,AIR);box(l,b,2,-1,-11,2,-1,-10,mat("boards"));
        for(int i=0;i<5;i++){int x=3+i;
            var step=ColdRegistry.TREADS.get().defaultBlockState().setValue(StairBlock.FACING,Direction.EAST);
            for(int z=-11;z<=-10;z++){set(l,b,x,i,z,step);if(i>0&&x<5)box(l,b,x,0,z,x,i-1,z,FOOTING);if(x>=5&&i>2)box(l,b,x,2,z,x,i-1,z,FOOTING);}
        }
        box(l,b,5,0,-11,7,1,-10,AIR);box(l,b,5,-1,-11,7,-1,-10,mat("boards"));box(l,b,8,0,-11,8,3,-10,mat("paper"));
        box(l,b,8,4,-11,9,4,-10,mat("runner"));
        // A banister down the open side of the landing, and along the stairwell where the landing looks down more than a step.
        set(l,b,2,5,-10,RAIL.setValue(CrossCollisionBlock.NORTH,true));set(l,b,2,5,-11,RAIL.setValue(CrossCollisionBlock.SOUTH,true).setValue(CrossCollisionBlock.EAST,true));
        for(int x=3;x<=5;x++)set(l,b,x,5,-11,RAIL.setValue(CrossCollisionBlock.WEST,true).setValue(CrossCollisionBlock.EAST,x<5));
        // The cellar stair, narrow, under the cellar door.
        for(int i=0;i<5;i++){int z=-14-i,y=-1-i;
            set(l,b,0,y,z,ColdRegistry.STEPS.get().defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));box(l,b,0,y+1,z,0,y+3,z,AIR);}
        // The landing window, looking out on nothing.
        set(l,b,-10,5,-11,PANE);set(l,b,-10,6,-11,PANE);
        furnish(l,b);
        for(var d:Door.values())door(l,b,d,false,false);
    }
    /** Everything as it is when the sitters arrive. */
    public static void furnish(ServerLevel l,BlockPos b){
        set(l,b,SOURCE,fit(HeDidItBlock.Kind.HALL_TABLE,Direction.WEST,1));
        set(l,b,ENDING,fit(HeDidItBlock.Kind.HALL_TABLE,Direction.WEST,0));
        set(l,b,HIS_PLACE,fit(HeDidItBlock.Kind.FRIENDS_PLACE,Direction.EAST,0));
        set(l,b,HER_PLACE,fit(HeDidItBlock.Kind.TABLE,Direction.SOUTH,1));set(l,b,THIRD_PLACE,fit(HeDidItBlock.Kind.TABLE,Direction.NORTH,1));
        set(l,b,HIS_CHAIR,fit(HeDidItBlock.Kind.CHAIR,Direction.EAST,2));set(l,b,HER_CHAIR,fit(HeDidItBlock.Kind.CHAIR,Direction.NORTH,1));
        for(var c:CHAIRS)set(l,b,c,fit(HeDidItBlock.Kind.CHAIR,c.getZ()>-6?Direction.NORTH:Direction.SOUTH,0));
        set(l,b,SINK,fit(HeDidItBlock.Kind.SINK,Direction.EAST,1));
        set(l,b,FRIDGE,fit(HeDidItBlock.Kind.FRIDGE,Direction.EAST,0));set(l,b,FRIDGE_TOP,fit(HeDidItBlock.Kind.FRIDGE,Direction.EAST,1));
        set(l,b,SOFA_LEFT,fit(HeDidItBlock.Kind.SOFA,Direction.WEST,0));set(l,b,SOFA_RIGHT,fit(HeDidItBlock.Kind.SOFA,Direction.WEST,1));
        set(l,b,SITTING_LAMP,fit(HeDidItBlock.Kind.LAMP,Direction.WEST,0));
        set(l,b,BATH_TAP,fit(HeDidItBlock.Kind.BATH,Direction.EAST,0));set(l,b,BATH_FOOT,fit(HeDidItBlock.Kind.BATH,Direction.EAST,1));
        set(l,b,BED_HEAD,fit(HeDidItBlock.Kind.KID_BED,Direction.WEST,0));set(l,b,BED_FOOT,fit(HeDidItBlock.Kind.KID_BED,Direction.WEST,1));
        set(l,b,BED_LAMP,fit(HeDidItBlock.Kind.LAMP,Direction.WEST,0));
        set(l,b,WARDROBE,fit(HeDidItBlock.Kind.WARDROBE,Direction.NORTH,0));set(l,b,WARDROBE_TOP,fit(HeDidItBlock.Kind.WARDROBE,Direction.NORTH,1));
        set(l,b,LAUNDRY,fit(HeDidItBlock.Kind.LAUNDRY,Direction.SOUTH,0));
        set(l,b,CHEST,fit(HeDidItBlock.Kind.CHEST,Direction.WEST,0));
        for(var bulb:new BlockPos[]{HALL_BULB,HALL_BULB_2,KITCHEN_BULB,BATH_BULB,LANDING_LIGHT,CELLAR_BULB})set(l,b,bulb,fit(HeDidItBlock.Kind.BULB,Direction.NORTH,0));
    }
    /** A fitting's stage changed where it stands, if it is that kind of fitting. */
    public static void stage(ServerLevel l,BlockPos b,BlockPos at,int stage){var s=l.getBlockState(b.offset(at));if(HeDidItBlock.is(s)&&s.getValue(HeDidItBlock.STAGE)!=stage)set(l,b,at,s.setValue(HeDidItBlock.STAGE,stage));}
    public static int stage(ServerLevel l,BlockPos b,BlockPos at){return HeDidItBlock.stage(l.getBlockState(b.offset(at)));}
    /** A light on or out. */
    public static void lit(ServerLevel l,BlockPos b,BlockPos at,boolean on){stage(l,b,at,on?0:1);}
    /** A door, open or shut; a bolted door is shut and stays so. */
    public static void door(ServerLevel l,BlockPos b,Door d,boolean open,boolean keepIfSame){
        var at=b.offset(d.at);var now=l.getBlockState(at);
        if(keepIfSame&&now.getBlock() instanceof DoorBlock&&now.getValue(DoorBlock.OPEN)==open)return;
        var s=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,d.facing).setValue(DoorBlock.OPEN,open).setValue(DoorBlock.HINGE,DoorHingeSide.LEFT);
        set(l,b,d.at,s.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));set(l,b,d.at.above(),s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    public static boolean open(ServerLevel l,BlockPos b,Door d){var s=l.getBlockState(b.offset(d.at));return !(s.getBlock() instanceof DoorBlock)||s.getValue(DoorBlock.OPEN);}
}
