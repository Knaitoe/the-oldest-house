package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): a community social club late in the evening, and what is
 * behind it.
 * <p>
 * The reader comes up the House's corridor into a little lobby and through double doors into the hall: twenty-five blocks across and
 * twenty-three deep, seven high: a dining room, a painted wainscot and its rail under a papered wall and a cornice, a pressed-tin ceiling
 * crossed by dark beams, parquet underfoot, pendants over the tables and lamps and pictures on the walls, a stand with the bookings on it
 * inside the doors and the chalked menu beside them. The stage is at the far (north) end with a speaker at each side of it, the polished
 * dance floor in front of it, the bar down the west side with its bottles behind it, the tables laid with cloths and their chairs to the
 * south and east, planters and trellis screening the east tables, a coat alcove in the south-west corner, and the kitchen in the
 * south-east corner behind its own wall: quarry tile, a counter, a sink and a range. The kitchen's service door, in the east wall, has the evening's delivery crates stacked in front of it.
 * <p>
 * Outside the east wall is the back lot, where the onward door is, and past the back lot's broken fence, where a car park would be, the
 * woods: tall, dark and close, going back further than can be seen. The section of the east wall behind the east tables is the breach
 * wall: studwork and plaster, the one part of the shell that can be gone through. Positions are relative to the place's base: x east,
 * z south, the floor at y -1.
 * <p>
 * Every destructible thing belongs to a group, fixed here; what is broken is kept by the group's number, so the room can be put back and
 * a reloaded room knows what is broken.
 */
public final class ClubSite {
    private ClubSite(){}
    public static final int WEST=-14,EAST=42,NORTH=-30,SOUTH=2,BOTTOM=-2,TOP=14;
    /** The hall's inside: x -12 to 12, z -26 to -4, y 0 to 6. Its shell is one block out, the back lot's wall is the second block of the east wall. */
    public static final int X0=-12,X1=12,Z0=-26,Z1=-4,HIGH=7;
    /** The back lot, and the woods' edge (the fence) past it, and how far into the woods anyone can go. */
    public static final int LOT_X0=15,LOT_X1=18,FENCE_X=19,WOODS_END=34;
    /** The breach wall: two blocks thick (x 13 and 14), z -22 to -19, four high. */
    public static final int BREACH_Z0=-22,BREACH_Z1=-19,BREACH_HIGH=4;
    /** The service door, in the kitchen's east wall. */
    public static final BlockPos SERVICE_DOOR=new BlockPos(13,0,-7);
    /** The House's door is the way back; the onward door is at the south end of the back lot. The menu card on the lobby wall (the source);
     *  the account, on the back lot's wall by the onward door (the end). */
    public static final BlockPos ONWARD=new BlockPos(16,0,1),SOURCE=new BlockPos(-2,1,-2),ENDING=new BlockPos(15,1,0);
    /** Daniel and Ruth's table and its two chairs: his (west, where his jacket goes) and hers. */
    public static final BlockPos TABLE=new BlockPos(2,0,-10),HIS_CHAIR=new BlockPos(1,0,-10),HER_CHAIR=new BlockPos(3,0,-10);
    /** The pans on the kitchen counter, for a noise. */
    public static final BlockPos[] PANS={new BlockPos(8,0,-10),new BlockPos(10,0,-10)};
    /** The delivery crates in front of the service door; where a crate dragged aside is put. */
    public static final BlockPos[] CRATES={new BlockPos(12,0,-7),new BlockPos(11,0,-7),new BlockPos(12,0,-8),new BlockPos(12,0,-6)};
    public static final BlockPos[] ASIDE={new BlockPos(7,0,-5),new BlockPos(8,0,-5),new BlockPos(9,0,-5),new BlockPos(10,0,-5)};
    /** The coat hooks in the alcove. */
    public static final BlockPos HOOKS=new BlockPos(-11,1,-4);
    /** Where his jacket can be left on the floor: by his chair when it is broken under it, and where he went through the wall. */
    public static final BlockPos COAT_DROP=new BlockPos(0,0,-10),BREACH_DROP=new BlockPos(12,0,-20);

    /** In the hall (or its lobby, or the kitchen): the room the evening happens in. */
    public static boolean inHall(Vec3 r){return r.x>=X0&&r.x<X1+1&&r.z>=Z0&&r.z<Z1+1&&r.y>-1&&r.y<HIGH;}
    public static boolean inLobby(Vec3 r){return r.x>=-2&&r.x<3&&r.z>=-3&&r.z<0.5;}
    public static boolean inKitchen(Vec3 r){return r.x>=6&&r.x<X1+1&&r.z>=-10&&r.z<Z1+1;}
    /** Out on the back lot or past it: out of the hall by the service door or the breach. */
    public static boolean outside(Vec3 r){return r.x>=13.5&&r.z>=NORTH&&r.z<SOUTH;}
    public static boolean inWoods(Vec3 r){return r.x>=FENCE_X;}

    // ------------------------------------------------------------------------------------------------ the groups
    public enum Kind{TABLE,CHAIR,SPEAKER,PARTITION,CRATE,STAGE,BREACH,PANS,DOOR,BAR}
    /** A destructible group: what it is and its cells; its first cell is where it stands on the floor. */
    public record Group(Kind kind,List<BlockPos> cells,Direction facing){public BlockPos at(){return cells.get(0);}
        public Vec3 centre(){double x=0,z=0;for(var c:cells){x+=c.getX()+.5;z+=c.getZ()+.5;}return new Vec3(x/cells.size(),0,z/cells.size());}}
    public static final List<Group> GROUPS=new ArrayList<>();
    /** The speakers' groups, in order: stage left, stage right, east wall, by the alcove. */
    public static final int[] SPEAKERS=new int[4];
    public static int TABLE_GROUP,HIS_CHAIR_GROUP,BREACH_GROUP,STAGE_GROUP,DOOR_GROUP;
    /** The bar, in four runs along the west side, each with the glasses standing on it (the owner, December 8: "Daniel should be able
     *  to break the bar itself too"). */
    public static final List<Integer> BAR_GROUPS=new ArrayList<>();
    static final int[][] BAR_RUNS={{-21,-19},{-18,-16},{-15,-13},{-12,-11}};
    static final BlockPos[] BAR_GLASSES={new BlockPos(-9,1,-18),new BlockPos(-9,1,-13)};
    /** The kitchen's door, in its wall of partitions. */
    public static final BlockPos KITCHEN_DOOR_CELL=new BlockPos(5,0,-6);
    public static final List<Integer> CRATE_GROUPS=new ArrayList<>();
    /** The tables and their chairs: table, then each chair and the way it faces. */
    static final int[][] TABLES={{2,-10},{-3,-10},{-3,-7},{2,-7},{9,-21},{9,-17},{9,-13}};
    private static int add(Kind k,Direction f,BlockPos... cells){GROUPS.add(new Group(k,List.of(cells),f));return GROUPS.size()-1;}
    static{
        for(int[] t:TABLES){int x=t[0],z=t[1];int g=add(Kind.TABLE,Direction.NORTH,new BlockPos(x,0,z));if(x==2&&z==-10)TABLE_GROUP=g;
            if(x==9&&z==-21){add(Kind.CHAIR,Direction.SOUTH,new BlockPos(x,0,z-1));add(Kind.CHAIR,Direction.NORTH,new BlockPos(x,0,z+1));}
            else{int c=add(Kind.CHAIR,Direction.EAST,new BlockPos(x-1,0,z));if(x==2&&z==-10)HIS_CHAIR_GROUP=c;add(Kind.CHAIR,Direction.WEST,new BlockPos(x+1,0,z));}}
        SPEAKERS[0]=add(Kind.SPEAKER,Direction.SOUTH,new BlockPos(-10,0,-25),new BlockPos(-10,1,-25));
        SPEAKERS[1]=add(Kind.SPEAKER,Direction.SOUTH,new BlockPos(10,0,-25),new BlockPos(10,1,-25));
        SPEAKERS[2]=add(Kind.SPEAKER,Direction.WEST,new BlockPos(12,0,-16),new BlockPos(12,1,-16));
        SPEAKERS[3]=add(Kind.SPEAKER,Direction.EAST,new BlockPos(-12,0,-8),new BlockPos(-12,1,-8));
        // The partitions screening the east tables, and the kitchen's wall of them; each column three high.
        for(int z:new int[]{-21,-20,-19,-15,-14,-13})add(Kind.PARTITION,Direction.EAST,new BlockPos(7,0,z),new BlockPos(7,1,z),new BlockPos(7,2,z));
        for(int z=-10;z<=-4;z++)if(z!=-6)add(Kind.PARTITION,Direction.EAST,new BlockPos(5,0,z),new BlockPos(5,1,z),new BlockPos(5,2,z));
        for(int x=6;x<=12;x++)add(Kind.PARTITION,Direction.SOUTH,new BlockPos(x,0,-11),new BlockPos(x,1,-11),new BlockPos(x,2,-11));
        // The crate against the service door has a second one stacked on it: two high, it is a wall of crates, not a step to climb.
        for(int i=0;i<CRATES.length;i++)CRATE_GROUPS.add(i==0?add(Kind.CRATE,Direction.NORTH,CRATES[i],CRATES[i].above()):add(Kind.CRATE,Direction.NORTH,CRATES[i]));
        STAGE_GROUP=add(Kind.STAGE,Direction.SOUTH,new BlockPos(-1,0,-23),new BlockPos(0,0,-23),new BlockPos(1,0,-23));
        for(var p:PANS)add(Kind.PANS,Direction.SOUTH,p);
        var breach=new ArrayList<BlockPos>();for(int x=13;x<=14;x++)for(int z=BREACH_Z0;z<=BREACH_Z1;z++)for(int y=0;y<BREACH_HIGH;y++)breach.add(new BlockPos(x,y,z));
        DOOR_GROUP=add(Kind.DOOR,Direction.EAST,KITCHEN_DOOR_CELL,KITCHEN_DOOR_CELL.above(),KITCHEN_DOOR_CELL.above(2));
        BREACH_GROUP=add(Kind.BREACH,Direction.WEST,breach.toArray(BlockPos[]::new));
        // Last, so a room saved before the bar could break keeps its other groups' places.
        for(int[] run:BAR_RUNS){var cells=new ArrayList<BlockPos>();for(int z=run[1];z>=run[0];z--)cells.add(new BlockPos(-9,0,z));
            for(var gl:BAR_GLASSES)if(gl.getZ()>=run[0]&&gl.getZ()<=run[1])cells.add(gl);BAR_GROUPS.add(add(Kind.BAR,Direction.EAST,cells.toArray(BlockPos[]::new)));}
    }
    /** The group a cell belongs to, or -1. */
    public static int group(BlockPos rel){for(int g=0;g<GROUPS.size();g++)if(GROUPS.get(g).cells().contains(rel))return g;return -1;}
    /** The group standing at a cell on the floor (its first cell), or -1. */
    public static int at(BlockPos rel){for(int g=0;g<GROUPS.size();g++)if(GROUPS.get(g).at().equals(rel))return g;return -1;}

    // ------------------------------------------------------------------------------------------------ building
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** The shell's fill, unseen: every face of it that shows is the club's brick or its own panelling. */
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),PLASTER=Blocks.WHITE_TERRACOTTA.defaultBlockState(),SOIL=Blocks.DIRT.defaultBlockState();
    /** The floors: parquet in the dining room, quarry tile in the kitchen. */
    private static BlockState floor(){return ClubBlock.of(ClubBlock.Kind.FLOOR,Direction.NORTH,0,1);}
    private static BlockState tile(){return ClubBlock.of(ClubBlock.Kind.FLOOR,Direction.NORTH,0,0);}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}
    /** The wall's course at a height: the wainscot, its rail, the paper, the paper under the cornice. */
    static int course(int y){return y<=0?0:y==1?1:y>=HIGH-1?3:2;}
    /** The wall's course at a cell, its paper aged one of four ways by where it is (a picture's ghost, a seam, a tide-line). */
    static int paper(int course,BlockPos c){return course>=2?course+4*var(c):course;}
    static int paper(BlockPos c){return paper(course(c.getY()),c);}
    private static BlockState panel(Direction f,int x,int y,int z){return ClubBlock.of(ClubBlock.Kind.PANEL,f,0,paper(new BlockPos(x,y,z)));}
    /** The club's brick outside, facing out: its damp course at the foot, the coping along the top (y {@link #HIGH}+1). */
    static BlockState brick(BlockPos c,Direction f){int y=c.getY(),v=var(c);return ClubBlock.of(ClubBlock.Kind.BRICK,f,0,y<=0?4+v%2:y>HIGH?6+v%2:v);}
    private static BlockState brick(int x,int y,int z,Direction f){return brick(new BlockPos(x,y,z),f);}
    private static BlockState yard(Direction f,int var){return ClubBlock.of(ClubBlock.Kind.YARD,f,0,var);}
    /** The back bar's shelves (the owner, December 8: "please don't loop the liquor cabinet"): the cupboards along the floor, twelve
     *  shelves of bottles in the middle, every one its own (eight on the lower shelf, four over them), and the rest bare. */
    static int shelf(int z,int y){if(y==0)return 0;if(y==1&&z>=-20&&z<=-13)return z+21;if(y==2&&z>=-19&&z<=-16)return z+28;return 13;}
    private static BlockState fit(ClubBlock.Kind k,Direction f,int var){return ClubBlock.of(k,f,0,var);}
    /** Which way a thing at a cell is dressed or broke: fixed by where it stands, so a room put back and broken again is the same room,
     *  and the pieces near each other differ. */
    /** Which of a surface's four drawings a cell takes: a mixed hash of the cell, so no row or column settles into two of them. */
    public static int var(BlockPos c){int h=c.getX()*73856093^c.getY()*19349663^c.getZ()*83492791;h^=h>>>13;h*=0x5bd1e995;h^=h>>>15;return Math.floorMod(h,4);}
    /** The east tables' screens are planters and trellis; the kitchen's partitions are its wall. */
    static boolean screen(Group gr){return gr.kind()==Kind.PARTITION&&gr.at().getX()==7;}

    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,AIR);
        box(l,b,WEST,BOTTOM,NORTH,EAST,-1,SOUTH,SOIL);
        // The shell, a dining room's (the owner, December 8: "make the restaurant look overall more like a restaurant"): a painted
        // wainscot with its rail, papered above, a cornice under a pressed-tin ceiling crossed by dark beams; parquet underfoot; lit by
        // pendants over the tables and the floor and by lamps on the walls. A plain shell outside it keeps the weather's light out.
        box(l,b,X0-2,-1,Z0-2,X1+2,HIGH+1,Z1+1,PLASTER);box(l,b,X0,0,Z0,X1,HIGH-1,Z1,AIR);
        box(l,b,X0,-1,Z0,X1,-1,Z1,floor());
        for(int x=X0;x<=X1;x++)for(int z=Z0;z<=Z1;z++)set(l,b,x,HIGH,z,fit(ClubBlock.Kind.CEILING,Direction.NORTH,Math.floorMod(z,4)==0?1:0));
        for(int y=0;y<HIGH;y++){
            for(int x=X0;x<=X1;x++){set(l,b,x,y,Z0-1,panel(Direction.SOUTH,x,y,Z0-1));set(l,b,x,y,Z1+1,panel(Direction.NORTH,x,y,Z1+1));}
            for(int z=Z0;z<=Z1;z++){set(l,b,X0-1,y,z,panel(Direction.EAST,X0-1,y,z));set(l,b,X1+1,y,z,panel(Direction.WEST,X1+1,y,z));}
        }
        // The review of December 15: the club's own brick outside, every face of the shell, the damp course at its foot and the coping
        // along the roof line; the east face, which the back lot sees, carried the lot's length (finding 1's gaps closed with it).
        for(int y=0;y<=HIGH+1;y++){for(int z=Z0-2;z<=Z1+1;z++)set(l,b,X0-2,y,z,brick(X0-2,y,z,Direction.WEST));for(int x=X0-2;x<=X1+2;x++)set(l,b,x,y,Z0-2,brick(x,y,Z0-2,Direction.NORTH));
            for(int z=NORTH;z<SOUTH;z++)set(l,b,X1+2,y,z,brick(X1+2,y,z,Direction.EAST));}
        for(int x=X0-1;x<=X1+1;x++){set(l,b,x,HIGH+1,Z1+1,brick(x,HIGH+1,Z1+1,Direction.SOUTH));for(int z=Z0-1;z<=Z1;z++)set(l,b,x,HIGH+1,z,ClubBlock.of(ClubBlock.Kind.BRICK,Direction.NORTH,0,var(new BlockPos(x,HIGH+1,z))));}
        // Down the east face: two drainpipes, the toilets' lit windows behind the stage end, the kitchen's extractor, the sign and the lintel
        // over the back door.
        for(int z:new int[]{-25,-13}){set(l,b,X1+2,0,z,fit(ClubBlock.Kind.BRICK,Direction.EAST,10));for(int y=1;y<=6;y++)set(l,b,X1+2,y,z,fit(ClubBlock.Kind.BRICK,Direction.EAST,8));set(l,b,X1+2,HIGH,z,fit(ClubBlock.Kind.BRICK,Direction.EAST,9));}
        for(int z:new int[]{-27,-26})set(l,b,X1+2,2,z,fit(ClubBlock.Kind.BRICK,Direction.EAST,11));
        set(l,b,X1+2,3,-9,fit(ClubBlock.Kind.BRICK,Direction.EAST,12));
        set(l,b,X1+2,3,-7,fit(ClubBlock.Kind.BRICK,Direction.EAST,13));set(l,b,X1+2,3,-8,fit(ClubBlock.Kind.BRICK,Direction.EAST,14));set(l,b,X1+2,2,-7,fit(ClubBlock.Kind.BRICK,Direction.EAST,15));
        // The pendants: over every table, and in two rows over the dance floor and the bar.
        for(int[] t:TABLES)set(l,b,t[0],HIGH,t[1],fit(ClubBlock.Kind.CEILING,Direction.NORTH,2));
        for(int x:new int[]{-4,4})for(int z:new int[]{-21,-15})set(l,b,x,HIGH,z,fit(ClubBlock.Kind.CEILING,Direction.NORTH,2));
        for(int z:new int[]{-19,-13})set(l,b,-10,HIGH,z,fit(ClubBlock.Kind.CEILING,Direction.NORTH,2));
        set(l,b,9,HIGH,-7,fit(ClubBlock.Kind.CEILING,Direction.NORTH,2));
        // The mirror ball over the dance floor.
        set(l,b,0,HIGH,-18,fit(ClubBlock.Kind.CEILING,Direction.NORTH,3));
        // The lamps on the walls, and the pictures between them; the chalked menu by the doors.
        for(int x:new int[]{-5,5})set(l,b,x,3,Z0,fit(ClubBlock.Kind.SCONCE,Direction.SOUTH,0));
        for(int z:new int[]{-24,-6})set(l,b,X0,2,z,fit(ClubBlock.Kind.SCONCE,Direction.EAST,0));
        for(int z:new int[]{-24,-14})set(l,b,X1,2,z,fit(ClubBlock.Kind.SCONCE,Direction.WEST,0));
        for(int x:new int[]{-8,3})set(l,b,x,2,Z1,fit(ClubBlock.Kind.SCONCE,Direction.NORTH,0));
        set(l,b,X0,2,-9,fit(ClubBlock.Kind.MENU,Direction.EAST,1));set(l,b,X1,2,-12,fit(ClubBlock.Kind.MENU,Direction.WEST,2));
        set(l,b,-5,2,Z1,fit(ClubBlock.Kind.MENU,Direction.NORTH,3));set(l,b,-3,2,Z1,fit(ClubBlock.Kind.MENU,Direction.NORTH,0));
        // The stand by the doors with the bookings on it.
        set(l,b,2,0,Z1,fit(ClubBlock.Kind.HOST,Direction.SOUTH,0));
        // The dance floor, polished boards.
        box(l,b,-6,-1,-22,6,-1,-14,fit(ClubBlock.Kind.FLOOR,Direction.NORTH,2));
        // The stage, a step up at the north end.
        for(int x=-8;x<=8;x++)for(int z=Z0;z<=-23;z++)set(l,b,x,0,z,fit(ClubBlock.Kind.STAGE_EDGE,Direction.SOUTH,var(new BlockPos(x,0,z))));
        // The band's things on it: the tinsel curtain hung along the back wall (its rail at the top), the drum kit, the amp, the mic stand.
        for(int x=-8;x<=8;x++)for(int y=1;y<=4;y++)if(!(y==3&&(x==-5||x==5)))set(l,b,x,y,Z0,fit(ClubBlock.Kind.BAND,Direction.SOUTH,(y==4?0:1)+2*(var(new BlockPos(x,y,Z0))%2)));
        set(l,b,2,1,-25,fit(ClubBlock.Kind.BAND,Direction.SOUTH,6));set(l,b,3,1,-25,fit(ClubBlock.Kind.BAND,Direction.SOUTH,7));
        set(l,b,-4,1,-25,fit(ClubBlock.Kind.BAND,Direction.SOUTH,5));set(l,b,0,1,-24,fit(ClubBlock.Kind.BAND,Direction.SOUTH,4));
        // The bar down the west side, the shelves behind it.
        for(int z=-21;z<=-11;z++)set(l,b,-9,0,z,ClubBlock.of(ClubBlock.Kind.BAR,Direction.EAST));
        for(int z=-21;z<=-11;z++)for(int y=0;y<=2;y++)set(l,b,X0,y,z,fit(ClubBlock.Kind.SHELF,Direction.EAST,shelf(z,y)));for(int z=-21;z<=-11;z+=3)set(l,b,X0,3,z,ClubBlock.of(ClubBlock.Kind.GLASSES,Direction.EAST));
        set(l,b,-9,1,-18,ClubBlock.of(ClubBlock.Kind.GLASSES,Direction.EAST));set(l,b,-9,1,-13,ClubBlock.of(ClubBlock.Kind.GLASSES,Direction.EAST));
        // The coat alcove's hooks.
        set(l,b,HOOKS,ClubBlock.of(ClubBlock.Kind.HOOKS,Direction.NORTH));set(l,b,HOOKS.east(),ClubBlock.of(ClubBlock.Kind.HOOKS,Direction.NORTH,1));
        // The kitchen: tiled, a sink and the counter with the pans on it, the range under its hood, steel shelving, a prep table, the pass
        // by the door, the service door behind its crates.
        box(l,b,6,-1,-10,X1,-1,Z1,tile());box(l,b,6,0,-10,X1,0,-10,fit(ClubBlock.Kind.COUNTER,Direction.SOUTH,0));set(l,b,7,0,-10,fit(ClubBlock.Kind.KITCHEN,Direction.SOUTH,0));
        set(l,b,12,0,-10,fit(ClubBlock.Kind.STOVE,Direction.SOUTH,0));set(l,b,12,2,-10,fit(ClubBlock.Kind.KITCHEN,Direction.SOUTH,3));for(int y=3;y<HIGH;y++)set(l,b,12,y,-10,fit(ClubBlock.Kind.KITCHEN,Direction.SOUTH,6));
        set(l,b,12,0,-9,fit(ClubBlock.Kind.KITCHEN,Direction.WEST,1));set(l,b,12,1,-9,fit(ClubBlock.Kind.KITCHEN,Direction.WEST,2));
        set(l,b,8,0,-9,fit(ClubBlock.Kind.KITCHEN,Direction.NORTH,4));set(l,b,PASS,pass());
        // The kitchen's wall above its partitions, to the ceiling, and the corner where its two runs meet.
        for(int y=0;y<HIGH;y++){if(y>=3){for(int z=-10;z<=-4;z++)set(l,b,5,y,z,fit(ClubBlock.Kind.PARTITION,Direction.EAST,paper(new BlockPos(5,y,z))));
            for(int x=6;x<=X1;x++)set(l,b,x,y,-11,fit(ClubBlock.Kind.PARTITION,Direction.SOUTH,paper(new BlockPos(x,y,-11))));}
            set(l,b,5,y,-11,fit(ClubBlock.Kind.PARTITION,Direction.EAST,paper(new BlockPos(5,y,-11))));}
        // The kitchen's own outside walls, tiled on its side; the south one is the club's brick on the outside.
        for(int y=0;y<HIGH;y++){for(int z=-10;z<=Z1;z++)set(l,b,X1+1,y,z,fit(ClubBlock.Kind.PARTITION,Direction.WEST,course(y)));
            for(int x=6;x<=X1;x++)set(l,b,x,y,Z1+1,fit(ClubBlock.Kind.OUTWALL,Direction.NORTH,course(y)+4*var(new BlockPos(x,y,Z1+1))));}
        // The service door, the club's steel fire door, its push bar to the kitchen (GoodNightOut.swing opens and shuts it).
        set(l,b,SERVICE_DOOR,fit(ClubBlock.Kind.DOOR,Direction.WEST,2));set(l,b,SERVICE_DOOR.above(),fit(ClubBlock.Kind.DOOR,Direction.WEST,3));
        set(l,b,SERVICE_DOOR.east(),AIR);set(l,b,SERVICE_DOOR.east().above(),AIR);box(l,b,13,-1,-7,14,-1,-7,tile());
        // The lobby and the hall's double doorway.
        box(l,b,-3,-1,-3,3,4,0,PLASTER);box(l,b,-2,0,-2,2,3,-1,AIR);box(l,b,-2,-1,-2,2,-1,-1,fit(ClubBlock.Kind.FLOOR,Direction.NORTH,3));
        // The cell the House's door opens into.
        box(l,b,0,0,0,0,1,0,AIR);set(l,b,0,-1,0,floor());
        box(l,b,-1,0,-3,1,2,-3,AIR);box(l,b,-1,-1,-3,1,-1,-3,fit(ClubBlock.Kind.FLOOR,Direction.NORTH,3));
        // The hall's side of the doorway wall is panelled like the rest of the room, the lobby's side plaster.
        for(int x=-3;x<=3;x++)for(int y=0;y<=4;y++)if(x<-1||x>1||y>2)set(l,b,x,y,-3,panel(Direction.NORTH,x,y,-3));
        // The lobby inside: the same panelling, a cornice under its tin ceiling, the House's door in the middle of its south wall.
        for(int y=0;y<=3;y++){int c=y==3?3:course(y);
            for(int x=-2;x<=2;x++)if(x!=0||y>1)set(l,b,x,y,0,ClubBlock.of(ClubBlock.Kind.PANEL,Direction.NORTH,0,paper(c,new BlockPos(x,y,0))));
            for(int z=-2;z<=-1;z++){set(l,b,-3,y,z,ClubBlock.of(ClubBlock.Kind.PANEL,Direction.EAST,0,paper(c,new BlockPos(-3,y,z))));set(l,b,3,y,z,ClubBlock.of(ClubBlock.Kind.PANEL,Direction.WEST,0,paper(c,new BlockPos(3,y,z))));}}
        for(int x=-2;x<=2;x++)for(int z=-2;z<=-1;z++)set(l,b,x,4,z,fit(ClubBlock.Kind.CEILING,Direction.NORTH,0));
        // The club's own card (finding 14) where the reader comes in, the bar's price card beside it.
        set(l,b,SOURCE,ClubBlock.of(ClubBlock.Kind.CARD,Direction.EAST,0,1));set(l,b,SOURCE.south(),ClubBlock.of(ClubBlock.Kind.CARD,Direction.EAST,0,0));
        // The back lot: tarmac along the east wall, a bay line painted by the fence; its walls of older stock brick, the south one with the
        // onward door and the account by it; the caged lamp over the back door, the bins and the empties against the fence; the broken
        // fence. December 15: the club's brick face (above) runs the lot's length, so nothing opens onto the bare ground north of the hall
        // or the yard behind the kitchen.
        for(int x=LOT_X0;x<=LOT_X1;x++)for(int z=NORTH;z<SOUTH;z++)set(l,b,x,-1,z,x==LOT_X1?yard(Direction.EAST,2):yard(Direction.NORTH,new int[]{0,1,3,0}[var(new BlockPos(x,-1,z))]));
        for(int x=LOT_X0-1;x<=LOT_X1+1;x++)for(int y=0;y<=4;y++){if(x>LOT_X0-1)set(l,b,x,y,NORTH,yard(Direction.SOUTH,y==4?7:4+var(new BlockPos(x,y,NORTH))%3));
            set(l,b,x,y,SOUTH-1,yard(Direction.NORTH,y==4?7:4+var(new BlockPos(x,y,SOUTH-1))%3));}
        set(l,b,LOT_X0,3,-6,yard(Direction.EAST,8));
        set(l,b,LOT_X1,0,-5,yard(Direction.WEST,9));set(l,b,LOT_X1,0,-4,yard(Direction.WEST,10));set(l,b,LOT_X1,0,-6,yard(Direction.WEST,11));set(l,b,LOT_X1,1,-6,yard(Direction.WEST,11));
        // The club's own paper on its own walls (the owner, 8 December, of a notice board on a post that stood off the bricks: "not an
        // appropriate item for this vignette"): the bar's price card on the lobby wall, and the dance-night poster pasted to the lot's wall.
        set(l,b,ENDING,ClubBlock.of(ClubBlock.Kind.POSTER,Direction.NORTH));
        // The fence, chain-link on concrete posts two high: a post alone at each end of the breach in it, the panels by it leaning out, two
        // trodden flat in the gap.
        for(int z=NORTH+1;z<=0;z++){int foot=fence(z);if(foot<0)continue;set(l,b,FENCE_X,0,z,ClubBlock.of(ClubBlock.Kind.FENCE,Direction.EAST,0,foot));
            if(foot!=4)set(l,b,FENCE_X,1,z,ClubBlock.of(ClubBlock.Kind.FENCE,Direction.EAST,0,foot+1));}
        woods(l,b);
        put(l,b);
    }
    /** The fence's foot at a place along it, or -1 where it is gone: standing, leaning by the breach (2), flat in it (4), a post alone at
     *  each end of it (5). */
    static int fence(int z){if(z==BREACH_Z0-2||z==BREACH_Z1+2)return 5;if(z==BREACH_Z0||z==BREACH_Z0+1)return 4;if(z>=BREACH_Z0-1&&z<=BREACH_Z1+1)return -1;
        return z>=BREACH_Z0-4&&z<=BREACH_Z1+4?2:0;}
    /** The woods where a car park would be: tall dark trunks close together on moss and needles, going back into the dark. Nobody goes
     *  further in than {@link #WOODS_END}: the trees close up and the dark behind them is a wall. */
    /** 0.4.839: how high the painted trunks stand along the woods' three far sides. They had ended in one straight line against the sky. */
    static int crown(int at){return 9+(int)(LakeHouseShore.drift(at,0,4,8590)*4.99);}
    static void woods(ServerLevel l,BlockPos b){
        var r=new java.util.Random(810);
        for(int x=FENCE_X;x<=EAST;x++)for(int z=NORTH;z<SOUTH;z++)set(l,b,x,-1,z,(Landscapes.patch(x,z,.33,8424)?Blocks.MOSS_BLOCK:Blocks.PODZOL).defaultBlockState());
        for(int x=FENCE_X+2;x<=EAST-1;x+=2)for(int z=NORTH+1;z<SOUTH-1;z+=2){
            double near=(x-FENCE_X)/(double)(EAST-FENCE_X);if(r.nextDouble()>.28+near*.6)continue;
            int tx=x+r.nextInt(2),tz=z+r.nextInt(2);if(tz>=BREACH_Z0-2&&tz<=BREACH_Z1+2&&tx<FENCE_X+8)continue;
            var log=(r.nextBoolean()?Blocks.SPRUCE_LOG:Blocks.DARK_OAK_LOG).defaultBlockState();int h=9+r.nextInt(4);
            box(l,b,tx,0,tz,tx,h,tz,log);
            // 0.4.827: a crown stops at the last column of the woods. Leaves past it were left hanging when their trees went behind the dark.
            box(l,b,tx-1,h-3,tz-1,Math.min(EAST,tx+1),h,tz+1,Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true));
        }
        for(int z=NORTH;z<SOUTH;z++)for(int y=0;y<=TOP;y++)set(l,b,WOODS_END,y,z,Blocks.BARRIER.defaultBlockState());
        box(l,b,WOODS_END+2,0,NORTH,EAST,TOP,SOUTH-1,AIR);
        // Where the woods close up: trunks behind trunks into the dark, at the far end and along both sides.
        for(int y=0;y<=TOP;y++){for(int z=NORTH+1;z<SOUTH-1;z++)set(l,b,WOODS_END+1,y,z,y>crown(z)?AIR:yard(Direction.WEST,12+var(new BlockPos(WOODS_END+1,y,z))));
            for(int x=FENCE_X;x<=WOODS_END+1;x++)if(x>FENCE_X||y>4){set(l,b,x,y,NORTH,y>crown(x)?AIR:yard(Direction.SOUTH,12+var(new BlockPos(x,y,NORTH))));set(l,b,x,y,SOUTH-1,y>crown(x+40)?AIR:yard(Direction.NORTH,12+var(new BlockPos(x,y,SOUTH-1))));}}
        // Boughs before them, down to different heights, and one block over the top of the paint wherever it ends.
        var leaves=Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
        for(int z=NORTH+1;z<SOUTH-1;z++)for(int y=low(z);y<=crown(z)+1;y++)set(l,b,WOODS_END,y,z,leaves);
        for(int x=FENCE_X+1;x<WOODS_END;x++){
            for(int y=low(x+80);y<=crown(x)+1;y++)Landscapes.leaf(l,b.offset(x,y,NORTH+1),leaves,F);
            for(int y=low(x+120);y<=crown(x+40)+1;y++)Landscapes.leaf(l,b.offset(x,y,SOUTH-2),leaves,F);
        }
    }
    private static int low(int at){return 7+(int)(LakeHouseShore.drift(at,0,3,8592)*2.99);}
    /** Everything in its place for the evening: every group whole, the chairs empty, the crates stacked, the breach wall standing. */
    public static void put(ServerLevel l,BlockPos b){for(int g=0;g<GROUPS.size();g++)restore(l,b,g);
        // December 15: the coats back on the hook the guests emptied, and no jacket left on the floor from an evening before.
        set(l,b,HOOKS,ClubBlock.of(ClubBlock.Kind.HOOKS,Direction.NORTH));set(l,b,SERVICE_DOOR,fit(ClubBlock.Kind.DOOR,Direction.WEST,2));set(l,b,SERVICE_DOOR.above(),fit(ClubBlock.Kind.DOOR,Direction.WEST,3));
        for(int x=X0;x<=LOT_X1;x++)for(int z=Z0;z<=Z1;z++)if(ClubBlock.is(l.getBlockState(b.offset(x,0,z)),ClubBlock.Kind.COAT))set(l,b,x,0,z,AIR);}
    /** The kitchen's pass with its order tickets, and the partition it hangs on (0.4.836: it goes and comes back with that one). */
    static final BlockPos PASS=new BlockPos(6,1,-5);
    private static BlockState pass(){return fit(ClubBlock.Kind.KITCHEN,Direction.EAST,5);}
    private static boolean holdsPass(Group g){return g.kind()==Kind.PARTITION&&g.cells().contains(PASS.west());}
    /** A group put back whole. */
    public static void restore(ServerLevel l,BlockPos b,int g){
        var gr=GROUPS.get(g);
        switch(gr.kind()){
            case TABLE->set(l,b,gr.at(),ClubBlock.of(ClubBlock.Kind.TABLE,gr.facing(),0,var(gr.at())));
            case CHAIR->set(l,b,gr.at(),ClubBlock.of(ClubBlock.Kind.CHAIR,gr.facing()));
            case SPEAKER->{for(var c:gr.cells())set(l,b,c,ClubBlock.of(ClubBlock.Kind.SPEAKER,gr.facing(),0,c.getY()>gr.at().getY()?1:0));}
            case PARTITION->{for(var c:gr.cells()){int y=c.getY()-gr.at().getY();
                set(l,b,c,screen(gr)?y<2?ClubBlock.of(ClubBlock.Kind.SCREEN,gr.facing(),0,y):AIR:ClubBlock.of(ClubBlock.Kind.PARTITION,gr.facing(),0,paper(c)));}}
            case CRATE->{for(var c:gr.cells())set(l,b,c,ClubBlock.of(ClubBlock.Kind.CRATE,gr.facing(),0,var(c)));}
            case STAGE->{for(var c:gr.cells())set(l,b,c,ClubBlock.of(ClubBlock.Kind.STAGE_EDGE,gr.facing(),0,var(c)));}
            case PANS->set(l,b,gr.at(),ClubBlock.of(ClubBlock.Kind.PANS,gr.facing()));
            case BAR->{for(var c:gr.cells())set(l,b,c,c.getY()==0?ClubBlock.of(ClubBlock.Kind.BAR,gr.facing()):ClubBlock.of(ClubBlock.Kind.GLASSES,gr.facing()));}
            case BREACH->{for(var c:gr.cells())set(l,b,c,c.getX()==13?ClubBlock.of(ClubBlock.Kind.WALL,Direction.WEST,0,paper(c)):brick(c,Direction.EAST));}
            case DOOR->{set(l,b,gr.at(),fit(ClubBlock.Kind.DOOR,Direction.EAST,0));set(l,b,gr.at().above(),fit(ClubBlock.Kind.DOOR,Direction.EAST,1));set(l,b,gr.at().above(2),ClubBlock.of(ClubBlock.Kind.PARTITION,Direction.EAST,0,paper(gr.at().above(2))));}
        }
        if(gr.kind()==Kind.CRATE)for(var a:ASIDE)set(l,b,a,AIR);
        if(holdsPass(gr))set(l,b,PASS,pass());
    }
    /** A group broken: what is left of it lies low, and nothing of it stands in anyone's way (the speakers stand, smashed in). */
    public static void breakGroup(ServerLevel l,BlockPos b,int g){
        var gr=GROUPS.get(g);var bottom=gr.at();int v=var(bottom);
        if(holdsPass(gr))set(l,b,PASS,AIR);
        switch(gr.kind()){
            case TABLE->set(l,b,bottom,ClubBlock.of(ClubBlock.Kind.TABLE,gr.facing(),2,v));
            case CHAIR->set(l,b,bottom,ClubBlock.of(ClubBlock.Kind.CHAIR,gr.facing(),3,v));
            // 0.4.846: the horn is in the upper half and the cone in the lower, smashed as well as whole.
            case SPEAKER->{for(var c:gr.cells())set(l,b,c,ClubBlock.of(ClubBlock.Kind.SPEAKER,gr.facing(),1,c.getY()>bottom.getY()?1+v/2*2:2));}
            case PARTITION->{set(l,b,bottom,ClubBlock.of(screen(gr)?ClubBlock.Kind.SCREEN:ClubBlock.Kind.PARTITION,gr.facing(),1,v));for(var c:gr.cells())if(!c.equals(bottom))set(l,b,c,AIR);}
            case CRATE->{set(l,b,bottom,ClubBlock.of(ClubBlock.Kind.CRATE,gr.facing(),1,v));for(var c:gr.cells())if(!c.equals(bottom))set(l,b,c,AIR);}
            case STAGE->{for(var c:gr.cells())set(l,b,c,ClubBlock.of(ClubBlock.Kind.STAGE_EDGE,gr.facing(),1,var(c)));}
            case PANS->set(l,b,bottom,ClubBlock.of(ClubBlock.Kind.PANS,gr.facing(),1));
            case BAR->{for(var c:gr.cells())set(l,b,c,c.getY()==0?ClubBlock.of(ClubBlock.Kind.BAR,gr.facing(),1,var(c)):AIR);}
            case BREACH->{for(var c:gr.cells())set(l,b,c,c.getY()==0?ClubBlock.of(ClubBlock.Kind.WALL,Direction.WEST,1,var(c)):AIR);}
            case DOOR->{set(l,b,gr.at(),ClubBlock.of(ClubBlock.Kind.DOOR,Direction.EAST,2,0));set(l,b,gr.at().above(),ClubBlock.of(ClubBlock.Kind.DOOR,Direction.EAST,2,1));set(l,b,gr.at().above(2),AIR);}
        }
        // 0.4.854: what readers had drawn on it is not left standing where it was whole.
        for(var c:gr.cells())NavigationAids.wipe(l,b.offset(c));if(holdsPass(gr))NavigationAids.wipe(l,b.offset(PASS));
    }
    /** A table turned over on its side as cover, its top toward the given side. */
    public static void overturn(ServerLevel l,BlockPos b,int g,Direction toward){set(l,b,GROUPS.get(g).at(),ClubBlock.of(ClubBlock.Kind.TABLE,toward,1,var(GROUPS.get(g).at())));NavigationAids.wipe(l,b.offset(GROUPS.get(g).at()));}

    // ------------------------------------------------------------------------------------------------ the ways across the room
    /** The points people walk between: the open floor, the bar's gap, the doors, the kitchen, the back lot. */
    public static final Vec3 LOBBY=new Vec3(.5,0,-1.5),DOORS=new Vec3(.5,0,-3.5),FLOOR_MID=new Vec3(.5,0,-18),FLOOR_W=new Vec3(-5,0,-18),FLOOR_E=new Vec3(5.5,0,-18),
        BY_TABLE=new Vec3(2.5,0,-11.5),AISLE=new Vec3(.5,0,-12.5),SOUTH_AISLE=new Vec3(.5,0,-5),BAR_GAP=new Vec3(-8.5,0,-9.5),BEHIND_BAR=new Vec3(-10.5,0,-16),BAR_END=new Vec3(-10.5,0,-10),
        WEST_AISLE=new Vec3(-5.5,0,-12.5),ALCOVE=new Vec3(-10.5,0,-5.5),KITCHEN_DOOR=new Vec3(4.5,0,-5.5),KITCHEN_IN=new Vec3(6.5,0,-5.5),KITCHEN=new Vec3(9,0,-7.5),SERVICE_IN=new Vec3(12.5,0,-6.5),
        SERVICE_OUT=new Vec3(15.5,0,-6.5),EAST_TABLES=new Vec3(10.5,0,-17.5),BREACH_IN=new Vec3(11.5,0,-20.5),BREACH_OUT=new Vec3(16,0,-20.5),LOT_SOUTH=new Vec3(16.5,0,-1.5),
        STAGE_FRONT=new Vec3(.5,0,-22),EAST_GAP=new Vec3(7.5,0,-17.5);
    public static final Vec3[] NODES={LOBBY,DOORS,FLOOR_MID,FLOOR_W,FLOOR_E,BY_TABLE,AISLE,SOUTH_AISLE,WEST_AISLE,BAR_GAP,BEHIND_BAR,BAR_END,ALCOVE,KITCHEN_DOOR,KITCHEN_IN,KITCHEN,SERVICE_IN,
        SERVICE_OUT,EAST_TABLES,BREACH_IN,BREACH_OUT,LOT_SOUTH,STAGE_FRONT,EAST_GAP};
}
