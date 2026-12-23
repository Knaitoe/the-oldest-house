package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.Kind;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

import static net.minecraft.core.Direction.*;

/**
 * 0.4.828 (the owner: "With the camp - do you see how much unused space the architecture has? There should be bunk beds and more camp
 * paraphernalia"): what fills Camp Wanaki. Each cabin is fifteen by thirteen blocks inside and held two cots; now it sleeps the campers
 * its letters speak of, in two-tier bunks along both walls, with something in the middle of the floor and its own banner over it, and is
 * one cabin and no other: Dana's with the stove, the waterfront's, Pat's on inspection day, the crafts cabin, Ray's, and Cabin Six,
 * packed to go home but for one bunk. The mess hall has its kitchen and
 * its photographs, and outside stand the wash trough, the archery range, the canoe rack, the clothesline and the latrine that Molly's
 * letter names. docs/CAMP_BLOOD_CABINS_0_4_828.md has the plans.
 * <p>
 * What may not be built over: two ways round whatever stands in the middle of a cabin, for a reader with the director behind them; the
 * place he inspects it from (CampSession); an open side to every bunk, for lying down under it; and the carved planks, the notice, the
 * first-aid box and J.'s paper, which are read.
 */
final class CampCabins {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** Pat's journal lies on the floor beside the bunk it was written under; Dana's and Ray's are on their crates. */
    static final BlockPos PATS_JOURNAL=new BlockPos(-26,0,-89);
    private CampCabins(){}

    /** One cabin, measured from the middle of its floor: u runs from the far wall (-7) to the wall its door is in (7), on whichever side of the road it stands. */
    private record Cabin(ServerLevel l,BlockPos b,int cx,int cz,boolean west,int number){
        BlockPos rel(int u,int y,int z){return new BlockPos(cx+(west?u:-u),y,cz+z);}
        Direction to(Direction f){return west||f.getAxis()==Axis.Z?f:f.getOpposite();}
        void put(int u,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(rel(u,y,z)),s,F);}
        void fit(int u,int y,int z,Kind kind,Direction facing,int stage){fit(u,y,z,kind,facing,stage,false);}
        void fit(int u,int y,int z,Kind kind,Direction facing,int stage,boolean on){put(u,y,z,CampFittingBlock.of(kind,to(facing),stage,on));}
        void old(int u,int y,int z,CampDecorBlock.Kind kind,Direction facing){put(u,y,z,CampDecorBlock.of(kind,to(facing),number));}
        /** A two-tier bunk with its head at the north wall (side -1) or the south, its ladder on the side toward the middle of the cabin's end, a bedding to each tier. */
        void bunk(int u,int side,int low,int top){bunk(u,side,low,false,top,false);}
        void bunk(int u,int side,int low,boolean lowOn,int top,boolean topOn){
            var pillow=side<0?NORTH:SOUTH;int head=side*6,foot=side*5,ladder=u<0?1:-1;
            fit(u,0,head,Kind.LOW_HEAD,pillow,low,lowOn);fit(u,0,foot,Kind.LOW_FOOT,pillow,low,lowOn);
            fit(u,1,head,Kind.TOP_HEAD,pillow,top,topOn);fit(u,1,foot,Kind.TOP_FOOT,pillow,top,topOn);
            for(int y=0;y<2;y++)fit(u+ladder,y,foot,Kind.LADDER,ladder>0?EAST:WEST,y);}
        void trunk(int u,int side,int stage){fit(u,0,side*4,Kind.TRUNK,side<0?SOUTH:NORTH,stage);}
        /** The three footlockers before a pair of bunks (the pair's first column is the lower one): the fourth stood where the way in to the ladders is, and went under a bed. */
        void trunks(int u,int side,int a,int b,int c){int far=u+3,between=u<0?u+2:u+1;trunk(u,side,a);trunk(between,side,b);trunk(far,side,c);}
        /** A counselor's own cot, as the camp has always had them, with the footlocker at its end. */
        void cot(int u,int side,int trunk){var pillow=side<0?NORTH:SOUTH;old(u,0,side*6,CampDecorBlock.Kind.BED_HEAD,pillow);old(u,0,side*5,CampDecorBlock.Kind.BED_FOOT,pillow);trunk(u,side,trunk);}
        /** A long piece along the cabin: a table or a bench of as many cells as it needs, its ends only at its ends. */
        void row(Kind kind,int u0,int u1,int y,int z,boolean on){int a=rel(u0,y,z).getX(),c=rel(u1,y,z).getX(),lo=Math.min(a,c),hi=Math.max(a,c);
            for(int x=lo;x<=hi;x++)BuildBlocks.set(l,b.offset(x,y,cz+z),CampFittingBlock.of(kind,NORTH,part(x,lo,hi),on),F);}
        /** The same across the cabin. */
        void across(Kind kind,int u,int y,int z0,int z1){for(int z=z0;z<=z1;z++)put(u,y,z,CampFittingBlock.of(kind,EAST,part(z,z0,z1)));}
        private static int part(int i,int lo,int hi){return lo==hi?3:i==lo?0:i==hi?2:1;}
        /** Cubbies along the north or south wall, from u0 on, one load to a cell; the last of a row closes it off. */
        void cubbies(int u0,int z,Direction facing,int... loads){for(int i=0;i<loads.length;i++){int u=u0+i;boolean lowest=west?i==0:i==loads.length-1,highest=west?i==loads.length-1:i==0;
            put(u,0,z,CampFittingBlock.of(Kind.CUBBY,facing,loads[i],facing==SOUTH?lowest:highest));}}
        /** Cubbies along an end wall, from the north. */
        void cubbiesAcross(int u,int z0,Direction facing,int... loads){var f=to(facing);for(int i=0;i<loads.length;i++)put(u,0,z0+i,CampFittingBlock.of(Kind.CUBBY,f,loads[i],f==EAST?i==loads.length-1:i==0));}
        void rug(int u0,int z0){int lo=Math.min(rel(u0,0,0).getX(),rel(u0+2,0,0).getX());for(int dx=0;dx<3;dx++)for(int dz=0;dz<2;dz++)BuildBlocks.set(l,b.offset(lo+dx,0,cz+z0+dz),CampFittingBlock.of(Kind.RUG,NORTH,dx+3*dz),F);}
        /** A blanket hung two high round a counselor's corner, three cells of it. */
        void screen(int u,int z0){for(int z=z0;z<z0+3;z++)for(int y=0;y<2;y++)fit(u,y,z,Kind.SCREEN,EAST,y);}
        /** The ping-pong table, three cells by two. */
        void pingpong(int u0,int z0){int lo=Math.min(rel(u0,0,0).getX(),rel(u0+2,0,0).getX());for(int dx=0;dx<3;dx++)for(int dz=0;dz<2;dz++)BuildBlocks.set(l,b.offset(lo+dx,0,cz+z0+dz),CampFittingBlock.of(Kind.PINGPONG,NORTH,dx+3*dz),F);}
        /** The cabin's own banner, high on the wall one sees from the door: three cells of it, read from the left. */
        void banner(){var f=to(EAST);int left=f==EAST?1:-1;put(-7,3,left,CampFittingBlock.of(Kind.BANNER_A,f,number));put(-7,3,0,CampFittingBlock.of(Kind.BANNER_B,f,number));put(-7,3,-left,CampFittingBlock.of(Kind.BANNER_C,f,number));}
        /** A canoe of five cells along the cabin: both ends, both shoulders and the middle. */
        void canoe(int u0,int y,int z,boolean keelUp){int[] part={0,1,2,1,0};for(int i=0;i<5;i++)fit(u0+i,y,z,Kind.CANOE,i<3?WEST:EAST,part[i],keelUp);}
        /** A line strung from wall to wall: across the cabin at this u, one load to a cell from the north, or along it at this z. */
        void lineAcross(int u,int... loads){for(int i=0;i<loads.length;i++)fit(u,3,i-6,Kind.LINE,EAST,loads[i]);}
        void lineAlong(int z,int... loads){for(int i=0;i<15;i++)fit(i-7,3,z,Kind.LINE,NORTH,loads[i%loads.length]);}
        /** Paper moths and stars on a string, cut out on a wet afternoon. */
        void paperLine(int z){for(int i=0;i<15;i++)fit(i-7,3,z,Kind.LINE,NORTH,i%3==2?1:0,true);}
        /** The timbers under the ceiling, in line with the posts in the walls. */
        void beams(){for(int x:new int[]{-6,-1,4})for(int z=-6;z<=6;z++)BuildBlocks.set(l,b.offset(cx+x,4,cz+z),CampFittingBlock.of(Kind.BEAM,EAST),F);}
        /** The wood stove against the chimney outside, its pipe, the wood for it and the broom. */
        void stove(boolean lit){fit(0,0,6,Kind.STOVE,NORTH,0,lit);fit(0,1,6,Kind.PIPE,NORTH,0);fit(0,2,6,Kind.PIPE,NORTH,0);fit(0,3,6,Kind.PIPE,NORTH,1);}
        /** Pegs by the door with what is taken off there, and the bench for taking off boots. */
        void doorway(int[] pegs,int[] shoes){for(int i=0;i<2;i++){fit(7,1,i-2,Kind.PEGS,WEST,pegs[i]);if(shoes[i]>=0)fit(7,0,i-2,Kind.SHOES,WEST,shoes[i]);}}
    }

    static void build(ServerLevel l,BlockPos b){
        windows(l,b);
        dana(new Cabin(l,b,-20,-26,true,0));waterfront(new Cabin(l,b,-20,-57,true,1));pat(new Cabin(l,b,-20,-83,true,2));
        crafts(new Cabin(l,b,20,-26,false,3));ray(new Cabin(l,b,20,-57,false,4));six(new Cabin(l,b,20,-83,false,5));
        messHall(l,b);grounds(l,b);
    }

    /** Cabin One, the Owls: Dana's, with the stove, the long table J.'s paper lies on, a ping-pong table and a week's chores on the wheel. */
    private static void dana(Cabin c){
        c.beams();c.banner();
        // Behind the blanket: the cot, a lamp left burning, the crate the journal is on.
        c.cot(-7,-1,1);c.screen(-4,-6);c.put(-6,0,-6,CampSessionBlock.of(CampSessionBlock.Kind.JOURNAL,SOUTH));
        c.row(Kind.TABLE,-5,-5,0,-6,false);c.fit(-5,1,-6,Kind.LAMP,SOUTH,0,true);c.fit(-5,0,-5,Kind.STOOL,NORTH,0);
        c.fit(-7,2,-6,Kind.SHELF,SOUTH,0);c.fit(-6,2,-6,Kind.PENNANT,SOUTH,0);c.fit(-5,2,-6,Kind.POSTER,SOUTH,4);
        c.fit(-7,1,-3,Kind.PEGS,EAST,5);c.fit(-7,0,-3,Kind.SHOES,EAST,0);c.fit(-7,0,-2,Kind.GUITAR,EAST,0);c.fit(-7,1,-2,Kind.PENNANT,EAST,3);
        c.cubbiesAcross(-7,-1,EAST,0,1,2);c.fit(-7,1,-1,Kind.POSTER,EAST,0);c.fit(-7,1,0,Kind.WHEEL,EAST,0);c.fit(-7,1,1,Kind.POSTER,EAST,2);c.cubbiesAcross(-7,2,EAST,5,5);
        c.cubbies(-2,-6,SOUTH,0,1,0,2,1);
        c.bunk(4,-1,2,0);c.bunk(7,-1,0,2);c.bunk(-7,1,0,2);c.bunk(-4,1,2,0);c.bunk(4,1,0,0);c.bunk(7,1,2,2);
        c.trunks(4,-1,2,3,0);c.trunks(-7,1,3,5,1);c.trunks(4,1,4,0,2);
        c.fit(5,0,-6,Kind.SHOES,SOUTH,1);c.fit(5,1,-6,Kind.PENNANT,SOUTH,1);c.fit(7,2,-6,Kind.POSTER,SOUTH,4);c.fit(5,0,6,Kind.BAGS,NORTH,1);c.fit(-5,0,6,Kind.SHOES,NORTH,5);c.fit(-5,1,6,Kind.PENNANT,NORTH,2);c.fit(7,2,6,Kind.POSTER,NORTH,4);
        // In the middle: the chairs brought in off the porch when it rained, and the ping-pong table.
        c.rug(-3,-2);c.fit(-4,0,-2,Kind.CHAIR,EAST,2);c.fit(0,0,-1,Kind.CHAIR,WEST,1);c.pingpong(2,-2);
        c.stove(false);c.fit(-1,0,6,Kind.WOODBOX,NORTH,0);c.fit(1,0,6,Kind.BROOM,NORTH,0);
        c.row(Kind.TABLE,-2,2,0,3,false);c.row(Kind.BENCH,-2,2,0,2,false);c.row(Kind.BENCH,-2,2,0,4,false);c.fit(-4,0,3,Kind.CHAIR,EAST,3);c.fit(4,0,3,Kind.CHAIR,WEST,4);
        c.fit(-2,1,3,Kind.GAMES,NORTH,4);c.fit(-1,1,3,Kind.GAMES,NORTH,0);c.fit(1,1,3,Kind.GAMES,SOUTH,1);c.fit(2,1,3,Kind.GAMES,NORTH,2);
        c.doorway(new int[]{0,1},new int[]{1,3});c.across(Kind.BENCH,7,0,2,3);c.lineAlong(-4,4);
    }

    /** Cabin Two, the Otters: the waterfront's. One canoe is keel up on its horses to be painted, another hangs from the timbers, and one tag on the board has not been turned back. */
    private static void waterfront(Cabin c){
        c.beams();c.banner();
        c.bunk(-7,-1,0,2);c.bunk(-4,-1,3,0);c.bunk(4,-1,0,3);c.bunk(7,-1,2,0);c.bunk(-7,1,2,0);c.bunk(-4,1,0,3);c.bunk(4,1,0,0);c.bunk(7,1,3,2);
        c.trunks(-7,-1,1,2,3);c.trunks(4,-1,0,5,2);c.trunks(-7,1,4,0,1);c.trunks(4,1,1,3,4);
        c.fit(-5,0,-6,Kind.BAGS,SOUTH,0);c.fit(-5,1,-6,Kind.PENNANT,SOUTH,4);c.fit(5,0,-6,Kind.SHOES,SOUTH,2);c.fit(5,1,-6,Kind.PENNANT,SOUTH,5);c.fit(5,0,6,Kind.BAGS,NORTH,5);c.fit(-5,0,6,Kind.SHOES,NORTH,3);c.fit(-7,2,-6,Kind.POSTER,SOUTH,4);c.fit(-5,1,6,Kind.PENNANT,NORTH,1);
        c.cubbies(-2,-6,SOUTH,2,0,2,1,2);
        c.fit(-7,1,-3,Kind.VESTS,EAST,0);c.fit(-7,1,-2,Kind.VESTS,EAST,0);c.fit(-7,0,-3,Kind.BAGS,EAST,1);
        c.cubbiesAcross(-7,-1,EAST,2,1,2);c.fit(-7,1,-1,Kind.POSTER,EAST,0);c.fit(-7,1,0,Kind.TAGS,EAST,0);c.fit(-7,1,1,Kind.POSTER,EAST,3);c.cubbiesAcross(-7,2,EAST,5,2);
        c.canoe(-3,0,-2,true);c.fit(-3,0,-1,Kind.CRAFT,NORTH,0);c.fit(-1,0,-1,Kind.STOOL,NORTH,0);c.canoe(-3,3,5,false);
        // The bench for splicing and patching, and the table where they learn their knots.
        c.row(Kind.TABLE,-4,0,0,2,false);c.row(Kind.BENCH,-4,0,0,3,false);c.fit(-4,1,2,Kind.LAMP,NORTH,0);c.fit(-2,1,2,Kind.CRAFT,NORTH,0);c.fit(-1,1,2,Kind.CRAFT,NORTH,5);
        c.row(Kind.TABLE,3,5,0,-1,false);c.row(Kind.BENCH,3,5,0,0,false);c.fit(3,1,-1,Kind.CRAFT,NORTH,5);c.fit(5,1,-1,Kind.GAMES,NORTH,1);
        c.fit(-2,1,6,Kind.PADDLES,NORTH,0);c.old(-1,1,6,CampDecorBlock.Kind.RING,NORTH);c.old(0,1,6,CampDecorBlock.Kind.OAR,NORTH);c.fit(1,1,6,Kind.SPORTS,NORTH,2);
        c.fit(-2,0,6,Kind.SHOES,NORTH,3);c.fit(-1,0,6,Kind.SHOES,NORTH,2);c.fit(0,0,6,Kind.SHOES,NORTH,5);
        c.doorway(new int[]{2,2},new int[]{5,2});c.across(Kind.BENCH,7,0,2,3);c.lineAcross(2,0,1,3,1,0,3,1,0,3,1,1,3,0);
    }

    /** Cabin Three, the Pines: Pat's, on inspection day. Every blanket is square and every lid is down, and the journal is on the floor beside the one blanket that is not tucked in. */
    private static void pat(Cabin c){
        c.beams();c.banner();
        for(int u:new int[]{-7,-4,4,7})c.bunk(u,-1,1,u==-7,1,false);for(int u:new int[]{4,7})c.bunk(u,1,1,1);
        c.trunks(-7,-1,0,0,0);c.trunks(4,-1,0,0,0);c.trunks(4,1,0,0,0);
        c.fit(-6,0,-6,Kind.NOTEBOOK,EAST,0);
        c.cubbies(-2,-6,SOUTH,3,3,3,3,3);c.row(Kind.BENCH,-2,2,0,-4,false);c.cubbiesAcross(-7,-1,EAST,3,3,3);
        c.fit(-7,1,-1,Kind.POSTER,EAST,0);c.fit(-7,1,0,Kind.CHART,EAST,0);c.fit(-7,1,1,Kind.POSTER,EAST,2);c.cubbiesAcross(-7,3,EAST,5);
        c.cot(-7,1,0);c.screen(-4,4);c.row(Kind.TABLE,-5,-5,0,6,false);c.fit(-5,1,6,Kind.LAMP,NORTH,0);c.fit(-5,0,5,Kind.STOOL,SOUTH,0);
        c.fit(-7,2,6,Kind.SHELF,NORTH,0);c.fit(-6,1,6,Kind.PEGS,NORTH,5);c.fit(-6,0,6,Kind.SHOES,NORTH,0);c.fit(-5,2,6,Kind.POSTER,NORTH,4);
        for(int u=-3;u<=1;u++){c.fit(u,1,6,Kind.PEGS,NORTH,0);c.fit(u,0,6,Kind.SHOES,NORTH,0);c.fit(u,3,6,Kind.SHELF,NORTH,2);}
        c.row(Kind.BENCH,-2,2,0,4,false);
        c.row(Kind.TABLE,-5,3,0,0,false);c.row(Kind.BENCH,-5,3,0,-1,false);c.row(Kind.BENCH,-5,3,0,1,false);c.fit(0,1,0,Kind.LAMP,NORTH,0);
        c.fit(7,0,-2,Kind.BROOM,WEST,2);c.fit(7,0,-1,Kind.BROOM,WEST,1);c.across(Kind.BENCH,7,0,2,3);
    }

    /** Cabin Four, the Foxes: crafts, where the east row goes after inspection. The stove is lit, and the shirts on the line have dried stiff. */
    private static void crafts(Cabin c){
        c.beams();c.banner();
        c.bunk(4,-1,0,0);c.bunk(7,-1,2,3);c.bunk(4,1,4,2);c.bunk(7,1,0,2);c.trunks(4,-1,2,1,4);c.trunks(4,1,3,5,1);
        c.fit(5,0,-6,Kind.BAGS,SOUTH,5);c.fit(5,1,-6,Kind.PENNANT,SOUTH,2);c.fit(5,0,6,Kind.SHOES,NORTH,1);c.fit(5,1,6,Kind.PENNANT,NORTH,4);
        // The long wall of supplies.
        c.cubbies(-7,-6,SOUTH,5,5,2,5,5,5,1,5,5,0);
        for(int u=-7;u<=-3;u++)c.fit(u,1,-6,Kind.SHELF,SOUTH,u==-6||u==-3?5:4);for(int u=-6;u<=-4;u++)c.fit(u,2,-6,Kind.SHELF,SOUTH,u==-5?4:5);
        for(int z:new int[]{-2,2}){c.row(Kind.TABLE,-5,-1,0,z,true);c.row(Kind.BENCH,-5,-1,0,z-1,false);c.row(Kind.BENCH,-5,-1,0,z+1,false);}
        c.fit(-5,1,-2,Kind.CRAFT,NORTH,1);c.fit(-4,1,-2,Kind.CRAFT,SOUTH,0);c.fit(-3,1,-2,Kind.CRAFT,SOUTH,2);c.fit(-2,1,-2,Kind.CRAFT,NORTH,3);c.fit(-1,1,-2,Kind.CRAFT,NORTH,0);
        c.fit(-5,1,2,Kind.NATURE,NORTH,4);c.fit(-4,1,2,Kind.CRAFT,NORTH,5);c.fit(-3,1,2,Kind.GAMES,NORTH,3);c.fit(-2,1,2,Kind.NATURE,NORTH,1);c.fit(-1,1,2,Kind.CRAFT,NORTH,4);
        // Whoever was painting, four of them, by the door for the light.
        c.fit(2,0,-2,Kind.EASEL,EAST,0);c.fit(5,0,-2,Kind.EASEL,EAST,1);c.fit(2,0,2,Kind.EASEL,EAST,4);c.fit(5,0,2,Kind.EASEL,EAST,3);c.fit(3,0,-2,Kind.STOOL,WEST,0);c.fit(3,0,2,Kind.STOOL,WEST,0);
        // Everybody's hand, with a name under it, and the big one.
        for(int y=1;y<=2;y++)for(int z=-1;z<=1;z++)c.fit(-7,y,z,Kind.PRINTS,EAST,y==1&&z==0?2:Math.floorMod(y+z,2));
        c.cubbiesAcross(-7,-1,EAST,5,1,5);c.fit(-7,0,3,Kind.BAGS,EAST,5);c.fit(-7,0,-3,Kind.EASEL,EAST,2);c.fit(-7,0,2,Kind.EASEL,EAST,5);
        c.row(Kind.TABLE,-6,-6,0,6,true);c.fit(-6,1,6,Kind.CRAFT,NORTH,4);c.fit(-6,0,5,Kind.STOOL,SOUTH,0);c.fit(-7,0,6,Kind.WOODBOX,NORTH,0);c.fit(-4,1,6,Kind.SHELF,NORTH,5);c.fit(-4,0,6,Kind.BAGS,NORTH,4);c.fit(-6,2,6,Kind.PENNANT,NORTH,0);c.fit(-5,1,6,Kind.SHELF,NORTH,4);
        c.stove(true);c.fit(1,0,6,Kind.WOODBOX,NORTH,0);c.fit(-1,0,6,Kind.BROOM,NORTH,0);
        c.doorway(new int[]{3,2},new int[]{1,0});c.cubbiesAcross(7,2,WEST,1,5);c.lineAcross(3,0,5,5,5,0,5,5,0,5,5,5,5,0);
    }

    /** Cabin Five, the Moths: Ray's, for whoever is homesick. Jars and stones on one table, cocoa and a radio on the other, books in between. */
    private static void ray(Cabin c){
        c.beams();c.banner();
        c.cot(7,-1,0);c.screen(4,-6);c.put(6,0,-6,CampSessionBlock.of(CampSessionBlock.Kind.JOURNAL,SOUTH));
        c.row(Kind.TABLE,5,5,0,-6,false);c.fit(5,1,-6,Kind.LAMP,SOUTH,0,true);c.fit(5,0,-5,Kind.STOOL,NORTH,0);
        c.fit(7,2,-6,Kind.SHELF,SOUTH,1);c.fit(6,2,-6,Kind.POSTER,SOUTH,0);c.fit(5,2,-6,Kind.PENNANT,SOUTH,5);c.fit(7,1,-3,Kind.PEGS,WEST,5);c.fit(7,0,-3,Kind.SHOES,WEST,0);
        c.bunk(-7,-1,3,0);c.bunk(-4,-1,2,3);c.bunk(-7,1,0,2);c.bunk(-4,1,4,3);c.bunk(4,1,2,0);c.bunk(7,1,3,2);
        c.trunks(-7,-1,3,0,4);c.trunks(-7,1,2,4,1);c.trunks(4,1,0,2,3);
        c.fit(-5,0,-6,Kind.SHOES,SOUTH,1);c.fit(-5,1,-6,Kind.PENNANT,SOUTH,0);c.fit(-7,2,-6,Kind.POSTER,SOUTH,4);c.fit(-5,0,6,Kind.BAGS,NORTH,0);c.fit(-5,1,6,Kind.PENNANT,NORTH,3);c.fit(5,0,6,Kind.SHOES,NORTH,5);c.fit(5,1,6,Kind.PENNANT,NORTH,1);c.fit(-4,2,6,Kind.POSTER,NORTH,4);
        c.cubbies(-2,-6,SOUTH,1,0,2,1,0);c.fit(-1,1,-6,Kind.NATURE,SOUTH,3);
        // What they found, on a table everybody can stand round.
        c.row(Kind.TABLE,-3,0,0,-2,false);int[] found={0,2,5,4};for(int i=0;i<4;i++)c.fit(i-3,1,-2,Kind.NATURE,i%2==0?NORTH:SOUTH,found[i]);
        for(int[] q:new int[][]{{-2,-3},{0,-3},{-3,-1},{-1,-1}})c.fit(q[0],0,q[1],Kind.STOOL,NORTH,0);
        // The lending library, back to back in the middle of the floor.
        c.cubbies(2,-2,NORTH,1,1,0);c.cubbies(2,-1,SOUTH,1,2,1);c.fit(2,1,-2,Kind.GAMES,NORTH,2);c.fit(4,1,-2,Kind.NATURE,NORTH,1);c.fit(3,1,-1,Kind.GAMES,SOUTH,3);
        c.rug(-4,1);c.fit(-5,0,1,Kind.CHAIR,EAST,0);c.fit(-1,0,2,Kind.CHAIR,WEST,2);
        c.row(Kind.TABLE,1,3,0,2,false);for(int[] q:new int[][]{{1,1},{3,1},{1,3},{2,3}})c.fit(q[0],0,q[1],Kind.STOOL,NORTH,0);
        c.fit(1,1,2,Kind.GAMES,NORTH,1);c.fit(2,1,2,Kind.GAMES,NORTH,5);c.fit(3,1,2,Kind.TRANSISTOR,NORTH,0);
        c.cubbiesAcross(-7,-1,EAST,1,0,2);for(int i=0;i<3;i++)c.fit(-7,1,i-1,Kind.SPORTS,EAST,i);c.fit(-7,0,3,Kind.BAGS,EAST,1);
        c.row(Kind.BENCH,-1,1,0,6,false);c.fit(0,2,6,Kind.SHELF,NORTH,2);c.fit(-1,2,6,Kind.PENNANT,NORTH,5);c.fit(1,2,6,Kind.PENNANT,NORTH,4);c.fit(0,1,6,Kind.POSTER,NORTH,4);
        c.doorway(new int[]{0,3},new int[]{1,5});c.cubbiesAcross(7,2,WEST,0,5);c.paperLine(-4);
    }

    /** Cabin Six: stripped for the end of the session, the benches up on the table and the luggage in two lines for the bus, a bag for every bed but one. That bed is still made. */
    private static void six(Cabin c){
        c.beams();c.banner();
        for(int side:new int[]{-1,1})for(int u:new int[]{-7,-4,4,7}){boolean his=u==-7&&side<0;c.bunk(u,side,his?4:5,!his,5,true);}
        c.trunk(-7,-1,5);c.trunk(-4,-1,0);c.trunk(4,1,2);c.fit(-6,0,-6,Kind.SHOES,SOUTH,4);
        c.cubbies(-2,-6,SOUTH,4,4,4,4,4);c.cubbiesAcross(-7,-1,EAST,4,4,4);
        c.fit(-7,1,-1,Kind.PEGS,EAST,4);c.fit(-7,1,0,Kind.WHEEL,EAST,4);c.fit(-7,1,1,Kind.PEGS,EAST,4);
        int[] first={2,1,3,0,2,3,1,2},second={3,2,0,1,-1,2,3,0};for(int i=0;i<8;i++){c.fit(i-3,0,-2,Kind.BAGS,SOUTH,first[i]);if(second[i]>=0)c.fit(i-3,0,0,Kind.BAGS,NORTH,second[i]);}
        c.row(Kind.TABLE,-3,2,0,3,false);c.row(Kind.BENCH,-3,2,1,3,true);c.fit(0,0,6,Kind.BROOM,NORTH,1);c.fit(-2,0,5,Kind.BAGS,NORTH,4);c.fit(-1,0,5,Kind.BAGS,NORTH,4);c.fit(1,0,5,Kind.BAGS,NORTH,5);
        c.doorway(new int[]{4,4},new int[]{-1,-1});c.fit(7,1,2,Kind.PEGS,WEST,4);
    }

    /** Every window's surround: the wall's own boards, with a painted casing round the panes inside and out. A block's width of raw timber had stood there. And the wall posts run up to the ceiling. */
    private static void windows(ServerLevel l,BlockPos b){
        for(int[] w:new int[][]{{-20,-33,0},{-20,-64,1},{-20,-90,2},{20,-33,3},{20,-64,4},{20,-90,5},{8,-74,-1}}){boolean hall=w[2]<0;
            for(int dx=-2;dx<=2;dx++)for(int y=1;y<=4;y++){boolean side=Math.abs(dx)==2,end=y==1||y==4;if(!side&&!end)continue;
                at(l,b,w[0]+dx,y,w[1],side&&end?hall?Blocks.SPRUCE_PLANKS.defaultBlockState():CampDecorBlock.of(CampDecorBlock.Kind.WALL,NORTH,w[2])
                        :CampFittingBlock.of(Kind.CASING,NORTH,side?(dx<0?0:2)+y-2:y==1?4:5,hall));}}
        for(int cx:new int[]{-20,20})for(int cz:new int[]{-26,-57,-83})for(int x:new int[]{cx-8,cx+8})for(int dz:new int[]{-5,0,5})at(l,b,x,4,cz+dz,Blocks.STRIPPED_DARK_OAK_LOG);
        // The mess hall's too, and one board from the floor to the eaves: a strip of darker planks had run along the foot of its long walls, broken by every post.
        for(int x:new int[]{5,11})for(int z=-73;z<=-67;z++){boolean post=z==-72||z==-67;if(post)at(l,b,x,4,z,Blocks.STRIPPED_DARK_OAK_LOG);if(x==11||z<-71||z>-69)at(l,b,x,0,z,post?Blocks.STRIPPED_DARK_OAK_LOG:Blocks.SPRUCE_PLANKS);}
    }

    private static void at(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void at(ServerLevel l,BlockPos b,int x,int y,int z,Block s){at(l,b,x,y,z,s.defaultBlockState());}
    private static void at(ServerLevel l,BlockPos b,int x,int y,int z,Kind kind,Direction facing,int stage){at(l,b,x,y,z,CampFittingBlock.of(kind,facing,stage));}

    /** The mess hall: one long table and its bench, the kitchen along the wall across from them, and every session there has been, by year. */
    private static void messHall(ServerLevel l,BlockPos b){
        for(int z=-72;z<=-68;z++){int part=z==-72?0:z==-68?2:1;at(l,b,8,0,z,Kind.TABLE,EAST,part);at(l,b,7,0,z,Kind.BENCH,EAST,part);}
        at(l,b,8,1,-71,Kind.MEAL,WEST,0);at(l,b,8,1,-69,Kind.MEAL,WEST,2);at(l,b,8,1,-68,Kind.MEAL,WEST,4);
        at(l,b,10,0,-72,Kind.COUNTER,WEST,1);at(l,b,10,0,-71,Kind.RANGE,WEST,0);at(l,b,10,0,-70,Kind.COUNTER,WEST,0);at(l,b,10,0,-69,Kind.COUNTER,WEST,2);at(l,b,10,0,-68,Kind.COUNTER,WEST,3);at(l,b,10,0,-67,Kind.WOODBOX,WEST,0);
        for(int z=-70;z<=-68;z++)at(l,b,10,2,z,Kind.SHELF,WEST,z==-69?5:3);
        // The range's pipe goes up through the ceiling; on the roof it stands in a square of brick.
        for(int y=1;y<=4;y++)at(l,b,10,y,-71,Kind.PIPE,WEST,0);
        at(l,b,10,6,-71,Blocks.BRICKS);at(l,b,10,7,-71,Blocks.BRICKS);at(l,b,10,8,-71,Kind.PIPE,WEST,0);
        int[][] years={{-73,2},{-72,2},{-68,2},{-67,2},{-68,1},{-67,1}};for(int i=0;i<years.length;i++)at(l,b,6,years[i][1],years[i][0],Kind.PHOTOS,EAST,i);
        at(l,b,6,1,-73,Kind.POSTER,EAST,2);at(l,b,6,1,-72,Kind.WHEEL,EAST,1);
        // The post that its window cuts short leaves no stump under it.
        at(l,b,7,0,-74,Blocks.SPRUCE_PLANKS);
        at(l,b,9,1,-67,Kind.MAIL,NORTH,0);at(l,b,8,1,-67,Kind.CHART,NORTH,0);at(l,b,8,2,-67,Kind.PENNANT,NORTH,0);at(l,b,9,2,-67,Kind.PENNANT,NORTH,3);
    }

    /** Everything a camp has out of doors. */
    private static void grounds(ServerLevel l,BlockPos b){
        // Sand trodden from the road to every door.
        for(int z:new int[]{-26,-57,-83})for(int x=3;x<=8;x++)for(int side:new int[]{-1,1})for(int dz=0;dz<=1;dz++)at(l,b,side*x,-1,z-dz,Blocks.SAND);
        for(int x=3;x<=4;x++)for(int z=-71;z<=-70;z++)at(l,b,x,-1,z,Blocks.SAND);
        for(int x=-9;x<=-3;x++)at(l,b,x,-1,-41,Blocks.SAND);
        for(int x=3;x<=10;x++)at(l,b,x,-1,-95,Blocks.SAND);at(l,b,10,-1,-96,Blocks.SAND);at(l,b,9,-1,-96,Blocks.SAND);
        // On the porches: what is not wanted indoors.
        porch(l,b,-20,-26,Kind.SHOES,3,0,1);porch(l,b,-20,-57,Kind.PADDLES,0,1,-1);porch(l,b,-20,-57,Kind.SHOES,2,0,1);porch(l,b,-20,-83,Kind.SHOES,0,0,1);
        porch(l,b,20,-26,Kind.WOODBOX,0,0,-1);porch(l,b,20,-57,Kind.SPORTS,0,1,-1);porch(l,b,20,-57,Kind.SHOES,1,0,1);porch(l,b,20,-83,Kind.BAGS,2,0,2);
        int[] paint={2,4,0,1,3};int n=0;for(int x:new int[]{-20,20})for(int z:new int[]{-26,-57,-83})if(n<5)porch(l,b,x,z,Kind.CHAIR,paint[n++],0,2);
        for(int dz=-1;dz<=1;dz++){at(l,b,-9,2,-57+dz,Kind.LINE,EAST,dz==0?3:1);at(l,b,9,2,-57+dz,Kind.LINE,EAST,dz==0?1:2);}
        // The wash trough, between the first two cabins of the west row.
        for(int i=0;i<3;i++){at(l,b,-10,0,-42+i,Kind.TROUGH,EAST,i);at(l,b,-10,-1,-42+i,Blocks.GRAVEL);at(l,b,-9,-1,-42+i,Blocks.GRAVEL);}
        // The archery range beyond it: three butts before a bank of hay, and the line nobody may stand past.
        for(int z=-46;z<=-38;z++){at(l,b,-25,0,z,Blocks.HAY_BLOCK);at(l,b,-13,-1,z,Blocks.SAND);}
        for(int i=0;i<3;i++){int z=-45+3*i;at(l,b,-25,1,z,Blocks.HAY_BLOCK);at(l,b,-24,0,z,Kind.TARGET,EAST,new int[]{2,5,0}[i]);}
        for(int z=-47;z<=-45;z++)at(l,b,-12,0,z,Kind.BENCH,EAST,z==-47?0:z==-45?2:1);
        // Two canoes keel up on their sawhorses, behind the waterfront's cabin.
        for(int z:new int[]{-73,-70})for(int i=0;i<5;i++)at(l,b,-22+i,0,z,CampFittingBlock.of(Kind.CANOE,i<3?WEST:EAST,new int[]{0,1,2,1,0}[i],true));
        // The picnic table.
        for(int x=11;x<=13;x++)for(int z=-42;z<=-40;z++)at(l,b,x,0,z,z==-41?Kind.TABLE:Kind.BENCH,NORTH,x-11);
        // The clothesline by the picnic table, on two posts.
        for(int z:new int[]{-44,-37})for(int y=0;y<=1;y++)at(l,b,15,y,z,Blocks.SPRUCE_FENCE);int[] hung={1,3,2,1,5,3};for(int i=0;i<6;i++)at(l,b,15,1,-43+i,Kind.LINE,EAST,hung[i]);
        // The ring of stones round the fire: a side to each way, and a corner between two.
        Direction[] ring={NORTH,EAST,SOUTH,WEST};for(var way:ring){var left=way.getCounterClockWise();at(l,b,6+way.getStepX(),0,-45+way.getStepZ(),Kind.FIRESTONE,way,0);
            at(l,b,6+way.getStepX()+left.getStepX(),0,-45+way.getStepZ()+left.getStepZ(),Kind.FIRESTONE,way,1);}
        // At the fire: peeled sticks in their bucket, and wood cut for a longer session than this one was.
        at(l,b,4,0,-48,Kind.STICKS,SOUTH,0);var log=Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Axis.Z);for(int x=9;x<=11;x++)at(l,b,x,0,-49,log);for(int x=9;x<=10;x++)at(l,b,x,1,-49,log);
        at(l,b,10,0,-43,Kind.CHAIR,WEST,3);at(l,b,10,0,-46,Kind.CHAIR,WEST,1);
        latrine(l,b);
    }
    /** Something left on a porch, against the wall, so many blocks south of its door. */
    private static void porch(ServerLevel l,BlockPos b,int cx,int cz,Kind kind,int stage,int y,int south){boolean west=cx<0;at(l,b,cx+(west?9:-9),y,cz+south,kind,west?EAST:WEST,stage);}

    /**
     * The latrine, by the road's end. Molly's letter: "A boy from Cabin Six didn't come back from the latrine." Three boards of its back
     * wall have been pushed out from the inside: his way out, and a second one for a reader.
     */
    private static void latrine(ServerLevel l,BlockPos b){
        int x0=11,x1=17,z0=-99,z1=-94;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){at(l,b,x,-1,z,Blocks.SPRUCE_PLANKS);boolean wall=x==x0||x==x1||z==z0||z==z1,corner=(x==x0||x==x1)&&(z==z0||z==z1);
            for(int y=0;y<=2;y++)at(l,b,x,y,z,corner?Blocks.STRIPPED_SPRUCE_LOG:wall?Blocks.SPRUCE_PLANKS:Blocks.AIR);}
        // A lean-to roof, higher over the door than at the back, with the light coming in under it.
        for(int x=x0-1;x<=x1+1;x++)for(int z=z0-1;z<=z1+1;z++)at(l,b,x,3,z,Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM));
        for(int y=0;y<=1;y++)at(l,b,x0,y,-96,Blocks.AIR);NovelRooms.door(l,b.offset(x0,0,-96),WEST,Blocks.SPRUCE_DOOR,true);
        for(int x=13;x<=15;x++)at(l,b,x,0,-98,Kind.PRIVY,SOUTH,0);at(l,b,16,1,-98,Kind.POSTER,SOUTH,5);at(l,b,12,0,-98,Kind.BROOM,SOUTH,2);at(l,b,13,1,-95,Kind.WHEEL,NORTH,4);
        at(l,b,14,2,-96,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        for(int y=0;y<=1;y++)at(l,b,x1,y,-96,Blocks.AIR);at(l,b,x1+1,0,-96,Kind.BOARDS,EAST,0);
        for(int z=-97;z<=-95;z++)at(l,b,x1+1,-1,z,Blocks.COARSE_DIRT);
    }
    /** What a summer's feet keep bare: the ways from the road to every door, the ring round the fire, and the ground about the picnic table. */
    static boolean trodden(int x,int z){
        if(Math.abs(x)>2&&Math.abs(x)<=10)for(int door:new int[]{-26,-57,-83})if(z==door||z==door-1)return true;
        for(var t:TRODDEN)if(x>=t[0]&&x<=t[1]&&z>=t[2]&&z<=t[3])return true;return false;}
    private static final List<int[]> TRODDEN=List.of(new int[]{4,8,-47,-43},new int[]{10,14,-43,-39},new int[]{3,4,-71,-70},new int[]{-9,-3,-41,-41},new int[]{3,10,-96,-95});
    /** Where no tree may stand, beyond the cabins' own clearings: the mess hall and everything {@link #grounds} sets out. */
    static boolean cleared(int x,int z){for(var c:CLEARINGS)if(x>=c[0]&&x<=c[1]&&z>=c[2]&&z<=c[3])return true;return false;}
    private static final List<int[]> CLEARINGS=List.of(new int[]{2,14,-77,-63},new int[]{-26,-3,-48,-36},new int[]{-24,-9,-75,-68},new int[]{8,21,-101,-92});
}
