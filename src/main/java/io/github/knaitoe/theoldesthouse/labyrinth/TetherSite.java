package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.Piece;

/**
 * 0.4.779, Tether (docs/TETHER_0_4_779.md): the station, in the void of the House's outside dimension. The House's door is in the
 * module's south wall at (0, 0, +1); the module runs north from it to the airlock, and the hull runs north from the airlock's outer
 * hatch to the far hatch, 120 blocks of it, with the handrail along its west edge (and, from 0.4.787, its east edge). Behind the far
 * hatch's bulkhead is a closed node. Nothing is under it or around it.
 */
public final class TetherSite {
    private TetherSite(){}
    /** The place's extent, as LabyrinthPlace gives it. */
    public static final int WEST=-24,EAST=24,NORTH=-150,BOTTOM=-24,TOP=16,SOUTH=2;
    /** The module's room, inside its walls. */
    public static final int MODULE_WEST=-2,MODULE_EAST=2,MODULE_FLOOR=0,MODULE_TOP=3,MODULE_SOUTH=0,MODULE_NORTH=-8;
    /** The checklist on the module's west wall, by the airlock: the story's paper. */
    public static final BlockPos CHECKLIST=new BlockPos(-2,1,-7);
    /** The viewport in the module's east wall: two blocks wide, two high. */
    public static final BlockPos VIEWPORT_LOW=new BlockPos(3,1,-3),VIEWPORT_HIGH=new BlockPos(3,2,-2);
    /** The airlock: its inner hatch in the module's north wall, its chamber, and its outer hatch. */
    public static final BlockPos INNER_HATCH=new BlockPos(0,0,-9),OUTER_HATCH=new BlockPos(0,0,-13);
    public static final int CHAMBER_NORTH=-12,CHAMBER_SOUTH=-10;
    /** 0.4.811: the ring on its post by the airlock's west wall that a reader clips their own line to before the outer hatch will open (the owner:
     *  "ensure the player can actually manually connect it at the start"). */
    public static final BlockPos AIRLOCK_CLIP=new BlockPos(-1,0,-11);
    /** The hull plates (y -1, x -2..2) and the handrail along their west edge (x -2, y 0), from the outer hatch to the far hatch.
     * 0.4.787 (the owner: "there's also not a railing to the right?"): a handrail along their east edge too (x 2, y 0). */
    public static final int HULL_SOUTH=-14,HULL_NORTH=-134,HULL_WEST=-2,HULL_EAST=2,RAIL_X=-2,RAIL_EAST_X=2;
    /** The hatch at the hull's far end, in a bulkhead, and the other clip on the rail beside it. */
    public static final BlockPos FAR_HATCH=new BlockPos(0,0,-135),SECOND_CLIP=new BlockPos(-2,0,-134);
    /** Where a reader stands with a hand on the second line: on the rail beside the second clip, where the line runs out toward the gap
     * clear of the bulkhead. */
    public static final BlockPos HOLD_AT=new BlockPos(-2,0,-133);
    /** A committed reader on the walk whose feet are this far north, or farther, has reached the far hatch. */
    public static final int WALK_ENDS_Z=-132;
    /** The story's end: the far hatch, where the second tether is. */
    public static final BlockPos ENDING=FAR_HATCH;
    /** A committed reader this far north on the walk sees something come loose from the hull (Tether's washer), half way along. */
    public static final int WASHER_Z=-74;
    /** The node behind the far hatch's bulkhead, so the hatch leads into something: as wide and tall as the bulkhead, to this far north. */
    public static final int NODE_NORTH=-141;

    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,FLAGS);}
    private static void set(ServerLevel l,BlockPos b,BlockPos rel,BlockState s){BuildBlocks.set(l,b.offset(rel),s,FLAGS);}
    private static BlockState of(Kind k,Direction f){return TetherBlock.of(k,f);}
    /**
     * 0.4.787: the piece of a plate two blocks by two a block shows, from how many blocks it is across its face from the left edge
     * where the plates begin and how many down from the top, both as the face is seen.
     */
    static Piece piece(int across,int down){return Piece.of(Math.floorMod(across,2)==0,Math.floorMod(down,2)==0);}
    /** The hull's plates, two by two either side of a middle row of single plates, so both its edges are framed. */
    static Piece hullPiece(int x,int z){return x==0?Piece.WHOLE:piece(x<0?x-HULL_WEST:x-1,z-HULL_NORTH);}
    /** 0.4.813: the frame number stamped on the middle row's plate at z, every ten blocks out from the airlock (F 10 to F 120); 0 for none. */
    public static int frame(int z){int n=HULL_SOUTH-z;return n>=10&&n<=120&&n%10==0?n:0;}
    /**
     * 0.4.813: a hull plate as it is laid: down the middle a plate worn by boots, or one stamped with its frame number; either side,
     * each plate two by two plain, scuffed or pitted by a hash of where it is, and now and then stenciled NO STEP.
     */
    public static BlockState hull(int x,int z){
        if(x==0)return frame(z)>0?TetherRegistry.material("frame_"+frame(z)).defaultBlockState():TetherBlock.of(Kind.PLATE_TREAD,Direction.NORTH);
        int h=(int)Math.floorMod(net.minecraft.util.Mth.getSeed(x<0?-1:1,0,Math.floorDiv(z-HULL_NORTH,2)),45);
        var k=h<3?Kind.PLATE_NO_STEP:h%3==0?Kind.PLATE:h%3==1?Kind.PLATE_SCUFFED:Kind.PLATE_PITTED;
        return TetherBlock.of(k,Direction.NORTH,hullPiece(x,z));
    }
    /** A part set into the module's shell, showing the shell's own piece of plate outside. */
    private static BlockState wall(int x,int y,int z,Kind k,Direction f){return TetherBlock.of(k,f,shellPiece(x,y,z,-3,3,-1,4,-9,1));}

    /** The station, whole, in the void. The House's door and the onward door are set into it afterward, where it leaves them room. */
    public static void build(ServerLevel l,BlockPos b){
        NovelRooms.box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,Blocks.AIR.defaultBlockState());
        // 0.4.837: the dock behind the hatch one comes in by, shut at its far end; the hall one came from is laid in it as far as it is seen (OwnEntrance).
        shell(l,b,-3,3,-2,4,1,OwnEntrance.DEPTH+2);
        shell(l,b,-2,2,-1,3,-13,-9);                                     // the airlock
        shell(l,b,-3,3,-1,4,-9,1);                                       // the module, whose north wall the airlock shares
        for(int y=1;y<=2;y++)for(int z=-3;z<=-2;z++)set(l,b,3,y,z,of(Kind.VIEWPORT,Direction.WEST));
        // 0.4.813: the rack by rows (drawers, the patch panel, the screen); a crew locker and the galley in the walls; the collar the
        // House's door is bolted into; the deck's foot-restraint bars before the rack and the galley.
        for(int y=0;y<=2;y++)for(int z=-7;z<=-5;z++)set(l,b,3,y,z,wall(3,y,z,y==0?Kind.RACK:y==1?Kind.RACK_PATCH:Kind.RACK_SCREEN,Direction.WEST));
        for(int y=0;y<=1;y++)for(int z=-6;z<=-5;z++)set(l,b,-3,y,z,wall(-3,y,z,Kind.LOCKER,Direction.EAST));
        set(l,b,3,1,-4,wall(3,1,-4,Kind.GALLEY,Direction.WEST));
        for(int y=0;y<=1;y++)for(int x:new int[]{-1,1})set(l,b,x,y,1,wall(x,y,1,Kind.COLLAR_SIDE,Direction.NORTH));
        set(l,b,0,2,1,wall(0,2,1,Kind.COLLAR_TOP,Direction.NORTH));
        for(int x=1;x<=2;x++)for(int z=-7;z<=-4;z++)set(l,b,x,-1,z,wall(x,-1,z,Kind.DECK_BAR,Direction.NORTH));
        set(l,b,CHECKLIST,of(Kind.CHECKLIST,Direction.EAST));
        // 0.4.813: someone has been living here: the sleeping bag tethered upright, a photo beside it, stowage, nets, the wall screen,
        // the laptop on its arm by the viewport, a cable run along the ceiling's edge; in the airlock, the suit hooks and the gauge.
        for(int y=0;y<=2;y++)set(l,b,-2,y,-1,of(y==2?Kind.SLEEP_BAG_TOP:Kind.SLEEP_BAG,Direction.EAST));
        set(l,b,-2,1,-2,of(Kind.PHOTO,Direction.EAST));
        set(l,b,-2,3,-3,of(Kind.STOWAGE,Direction.EAST));set(l,b,-2,2,-6,of(Kind.STOWAGE,Direction.EAST));
        set(l,b,2,2,-8,of(Kind.STOW_NET,Direction.WEST));set(l,b,-2,0,-3,of(Kind.STOW_NET,Direction.EAST));
        set(l,b,-2,2,-5,of(Kind.SCREEN,Direction.EAST));set(l,b,2,1,-4,of(Kind.LAPTOP,Direction.WEST));
        for(int z=-1;z>=-8;z--)if(z!=-3)set(l,b,-2,3,z,of(Kind.CABLE,Direction.EAST));
        set(l,b,1,1,-12,of(Kind.SUIT_HOOK,Direction.WEST));set(l,b,-1,1,-10,of(Kind.GAUGE,Direction.EAST));
        for(int z:new int[]{-2,-4})set(l,b,-2,2,z,of(Kind.HANDHOLD,Direction.EAST));
        set(l,b,2,2,-1,of(Kind.HANDHOLD,Direction.WEST));
        set(l,b,0,3,-2,of(Kind.LAMP,Direction.NORTH));set(l,b,0,3,-6,of(Kind.LAMP,Direction.NORTH));set(l,b,0,2,-11,of(Kind.LAMP,Direction.NORTH));
        hatch(l,b.offset(INNER_HATCH),false);hatch(l,b.offset(OUTER_HATCH),false);
        set(l,b,AIRLOCK_CLIP,of(Kind.CLIP,Direction.EAST));
        // The hull's plates, seen from above with north at the top: two by two from the far end, either side of a middle row of
        // single plates. The second line's clip on the west rail; the east rail runs on plain.
        for(int z=HULL_SOUTH;z>=HULL_NORTH;z--){
            for(int x=HULL_WEST;x<=HULL_EAST;x++){set(l,b,x,-1,z,hull(x,z));set(l,b,x,-2,z,of(Kind.TRUSS,Direction.NORTH));}
            set(l,b,RAIL_X,0,z,of(z==SECOND_CLIP.getZ()?Kind.CLIP:Kind.RAIL,Direction.EAST));
            set(l,b,RAIL_EAST_X,0,z,of(Kind.RAIL,Direction.WEST));
        }
        // The node behind the bulkhead, closed, so nothing seen from the drift is a wall standing alone; 0.4.813, in its own quilted
        // blanket, with a solar wing off either side, low, under the line and the drift.
        for(int x=HULL_WEST;x<=HULL_EAST;x++)for(int y=-1;y<=3;y++)for(int z=NODE_NORTH;z<FAR_HATCH.getZ();z++)
            if(x==HULL_WEST||x==HULL_EAST||y==-1||y==3||z==NODE_NORTH)set(l,b,x,y,z,TetherBlock.of(Kind.NODE,Direction.NORTH,shellPiece(x,y,z,HULL_WEST,HULL_EAST,-1,3,NODE_NORTH,FAR_HATCH.getZ())));
        for(int x=3;x<=8;x++)for(int z=NODE_NORTH;z<=NODE_NORTH+5;z++){
            set(l,b,x,0,z,TetherBlock.of(Kind.SOLAR,Direction.NORTH,piece(x-3,z-NODE_NORTH)));set(l,b,-x,0,z,TetherBlock.of(Kind.SOLAR,Direction.NORTH,piece(8-x,z-NODE_NORTH)));
        }
        // 0.4.813: the outside: a radiator wing off the module's west side, a mast on the module's roof and the node's, and the
        // navigation lights at their roofs' corners.
        for(int y=0;y<=3;y++)for(int z=-7;z<=-2;z++)set(l,b,-4,y,z,TetherBlock.of(Kind.RADIATOR,Direction.EAST,piece(z+7,3-y)));
        mast(l,b,4,-5);mast(l,b,3,-138);
        for(int x:new int[]{-3,3})for(int z:new int[]{1,-9})set(l,b,x,5,z,of(Kind.NAV_LIGHT,Direction.NORTH));
        for(int x:new int[]{HULL_WEST,HULL_EAST})for(int z:new int[]{FAR_HATCH.getZ(),NODE_NORTH})set(l,b,x,4,z,of(Kind.NAV_LIGHT,Direction.NORTH));
        // The bulkhead, seen from the hull: a plate two wide either side of the hatch and a column of single plates over it, the
        // stripes only along the foot of the row at the hull's height.
        for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++){
            if(x==FAR_HATCH.getX()&&(y==0||y==1)){set(l,b,x,y,FAR_HATCH.getZ(),Blocks.AIR.defaultBlockState());continue;}
            var piece=x==FAR_HATCH.getX()?Piece.WHOLE:piece(x<0?x+2:x-1,3-y);
            set(l,b,x,y,FAR_HATCH.getZ(),TetherBlock.of(y==0?Kind.BULKHEAD_FOOT:Kind.BULKHEAD,Direction.SOUTH,piece));
        }
    }
    /** An antenna mast standing two blocks on a roof whose top is at y, the dish on its top. */
    private static void mast(ServerLevel l,BlockPos b,int y,int z){set(l,b,0,y+1,z,of(Kind.ANTENNA,Direction.NORTH));set(l,b,0,y+2,z,of(Kind.ANTENNA,Direction.NORTH));set(l,b,0,y+3,z,of(Kind.ANTENNA_TOP,Direction.NORTH));}
    /** A box's walls, deck and ceiling, one block thick, each turned to show the room's side inward; its edges are hull plate. */
    private static void shell(ServerLevel l,BlockPos b,int x0,int x1,int y0,int y1,int z0,int z1){
        for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++){
            boolean wx=x==x0||x==x1,wy=y==y0||y==y1,wz=z==z0||z==z1;
            int faces=(wx?1:0)+(wy?1:0)+(wz?1:0);if(faces==0)continue;
            BlockState s=faces>1&&!wy?of(Kind.PLATE,Direction.NORTH)
                :y==y0?of(Kind.DECK,Direction.NORTH):y==y1?of(Kind.CEILING,Direction.NORTH)
                :x==x0?of(Kind.PANEL,Direction.EAST):x==x1?of(Kind.PANEL,Direction.WEST):z==z1?of(Kind.PANEL,Direction.NORTH):of(Kind.PANEL,Direction.SOUTH);
            set(l,b,x,y,z,s.setValue(TetherBlock.PIECE,shellPiece(x,y,z,x0,x1,y0,y1,z0,z1)));
        }
    }
    /**
     * 0.4.787: the piece of a hull plate a block of a box's shell shows, laid on the face it is on as that face is seen from outside: a
     * wall's from the top of the box down (an end wall's faces first, as the hull is seen from it); the deck's and the ceiling's
     * blocks between the walls from the west and the north.
     */
    static Piece shellPiece(int x,int y,int z,int x0,int x1,int y0,int y1,int z0,int z1){
        if(z==z0||z==z1)return piece(z==z1?x-x0:x1-x,y1-y);   // seen from the south, left to right is east; from the north, west
        if(x==x0||x==x1)return piece(x==x1?z1-z:z-z0,y1-y);   // seen from the east, left to right is north; from the west, south
        return piece(x-x0,z-z0);
    }
    /** A hatch, shut (its two halves) or standing open (its frame alone, passed through; 0.4.837: one frame round both halves, and no bar across the middle). */
    public static void hatch(ServerLevel l,BlockPos at,boolean open){
        BuildBlocks.set(l,at,open?TetherBlock.of(Kind.HATCH_OPEN,Direction.NORTH,Piece.LOWER_LEFT):of(Kind.HATCH,Direction.NORTH),FLAGS);
        BuildBlocks.set(l,at.above(),open?TetherBlock.of(Kind.HATCH_OPEN,Direction.NORTH,Piece.UPPER_LEFT):of(Kind.HATCH_TOP,Direction.NORTH),FLAGS);
    }
    /** The base of the station the camera stands in, whichever copy that is, worked out from the House's origin as the client has it;
     * null anywhere else. */
    public static @javax.annotation.Nullable BlockPos baseAt(BlockPos origin,BlockPos at){
        var o=SceneInstances.originAt(origin,at);
        return LabyrinthPlaces.placeAt(o,at)==LabyrinthPlace.TETHER?LabyrinthPlaces.base(o,LabyrinthPlace.TETHER):null;
    }
}
