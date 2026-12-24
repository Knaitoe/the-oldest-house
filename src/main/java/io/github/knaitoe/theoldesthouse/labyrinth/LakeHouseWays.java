package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.830: the drowned house as somebody swimming finds it, from the water before its front door to the eaves and down to the pool: which of its
 * cells have room for a swimmer, and the way from any of them to any other. Tess used to look for her way five hundred cells round her at most,
 * which is not as far as the pool is from the study. A cell is looked at the first time it is asked for and remembered a while, so that a way
 * costs next to nothing; the wardrobe in the study moving makes her look at all of it again.
 */
final class LakeHouseWays {
    /** What is remembered, from the scene's base: the house, and in front of it as far as the garden's wall. */
    private static final int X0=-8,X1=8,Y0=LakeHouse.MIN_Y+1,Y1=LakeHouse.EAVES+10,Z0=LakeHouse.HZ_BACK+1,Z1=LakeHouse.HZ_FRONT+3;
    private static final int W=X1-X0+1,D=Z1-Z0+1,H=Y1-Y0+1,STILL_SO=400;
    private static final int[][] SIDES={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    private static final byte SHUT=1,ROOM=2;
    /** Half as wide as a swimmer, and as high: a hair less, so that one lying against a wall is not in it. */
    private static final double SIDE=.29,HIGH=.58;
    private static final Map<LiteraryActor,LakeHouseWays> KNOWN=new WeakHashMap<>();

    private final BlockPos base;private final long since;private final boolean opened;private final byte[] cells=new byte[W*D*H],walls=new byte[W*D*H];
    private LakeHouseWays(BlockPos base,long since,boolean opened){this.base=base;this.since=since;this.opened=opened;}
    private static LakeHouseWays of(LiteraryActor a,ServerLevel l,BlockPos b){
        var known=KNOWN.get(a);long now=l.getGameTime();boolean opened=LakeHouseInterior.opened(l,b);
        if(known==null||!known.base.equals(b)||known.opened!=opened||now-known.since>STILL_SO||now<known.since)KNOWN.put(a,known=new LakeHouseWays(b,now,opened));
        return known;
    }
    private static int cell(double x,double y,double z){
        int cx=(int)Math.floor(x)-X0,cy=(int)Math.floor(y)-Y0,cz=(int)Math.floor(z)-Z0;
        return cx<0||cx>=W||cy<0||cy>=H||cz<0||cz>=D?-1:(cy*D+cz)*W+cx;
    }
    private static Vec3 middle(int cell){return new Vec3(cell%W+X0+.5,cell/(W*D)+Y0+.2,cell/W%D+Z0+.5);}
    private static int beside(int cell,int[] side){int x=cell%W+side[0],z=cell/W%D+side[2],y=cell/(W*D)+side[1];return x<0||x>=W||y<0||y>=H||z<0||z>=D?-1:(y*D+z)*W+x;}
    private boolean room(ServerLevel l,int cell){
        if(cell<0)return false;
        if(cells[cell]==0){
            var r=middle(cell);var at=base.offset((int)Math.floor(r.x),(int)Math.floor(r.y),(int)Math.floor(r.z));if(!Chunks.column(l,at))return false;
            cells[cell]=l.getFluidState(at).is(FluidTags.WATER)&&l.noCollision(null,new AABB(at.getX()+.2,at.getY()+.2,at.getZ()+.2,at.getX()+.8,at.getY()+.8,at.getZ()+.8))?ROOM:SHUT;
        }
        return cells[cell]==ROOM;
    }
    /** How many of a cell's six sides are shut. */
    private int walls(ServerLevel l,int cell){
        if(walls[cell]==0){byte n=1;for(var side:SIDES)if(!room(l,beside(cell,side)))n++;walls[cell]=n;}
        return walls[cell]-1;
    }
    private static int apart(int a,int b){return Math.abs(a%W-b%W)+Math.abs(a/(W*D)-b/(W*D))+Math.abs(a/W%D-b/W%D);}
    /** Whether a swimmer can go from one point to another in a straight line; what they lie half in as they start holds them for no more than half a block. */
    private boolean straight(ServerLevel l,Vec3 from,Vec3 to){
        var way=to.subtract(from);double length=way.length();int steps=Math.max(1,(int)Math.ceil(length/.2));
        for(int i=1;i<=steps;i++){
            var at=from.add(way.scale(i/(double)steps));boolean starting=length*i/steps<.5;
            for(int sx=-1;sx<=1;sx+=2)for(int sz=-1;sz<=1;sz+=2)for(int sy=0;sy<=1;sy++){
                double x=at.x+sx*SIDE,y=at.y+.01+sy*HIGH,z=at.z+sz*SIDE;
                if(!room(l,cell(x,y,z))&&!(starting&&Math.abs(x-from.x)<.8&&Math.abs(z-from.z)<.8&&Math.abs(y-from.y)<1))return false;
            }
        }
        return true;
    }
    /** The cell with room in it nearest a point, no farther off than a block or two; −1 if there is none. */
    private int nearest(ServerLevel l,Vec3 at){
        int best=-1;double nearest=Double.MAX_VALUE;
        for(int dx=-2;dx<=2;dx++)for(int dy=-2;dy<=2;dy++)for(int dz=-2;dz<=2;dz++){
            int c=cell(at.x+dx,at.y+.3+dy,at.z+dz);if(c<0)continue;double d=middle(c).distanceToSqr(at);
            if(d<nearest&&room(l,c)){nearest=d;best=c;}
        }
        return best;
    }
    /**
     * The turns of the way from where she is to a place, both from the scene's base, the last of them the place itself or the nearest she can lie to
     * it; null if either is nowhere near the house, or no way leads there. She swims in the middle of the rooms rather than along their walls.
     */
    static @Nullable List<Vec3> way(LiteraryActor a,BlockPos b,Vec3 from,Vec3 to){
        if(!(a.level() instanceof ServerLevel l)||cell(from.x,from.y+.3,from.z)<0||cell(to.x,to.y+.3,to.z)<0)return null;
        var ways=of(a,l,b);if(ways.straight(l,from,to))return List.of(to);
        int start=ways.nearest(l,from),goal=ways.nearest(l,to);if(start<0||goal<0)return null;
        int[] cost=new int[W*D*H],before=new int[W*D*H];Arrays.fill(cost,Integer.MAX_VALUE);cost[start]=0;before[start]=-1;
        var open=new PriorityQueue<long[]>(Comparator.comparingLong(n->n[0]));open.add(new long[]{0,start,0});
        while(!open.isEmpty()){
            var node=open.remove();int at=(int)node[1];if(node[2]>cost[at])continue;if(at==goal)break;
            for(var side:SIDES){
                int next=beside(at,side);if(!ways.room(l,next))continue;
                int c=cost[at]+4+ways.walls(l,next);if(c<cost[next]){cost[next]=c;before[next]=at;open.add(new long[]{c+4L*apart(next,goal),next,c});}
            }
        }
        if(cost[goal]==Integer.MAX_VALUE)return null;
        var cells=new ArrayList<Vec3>();for(int c=goal;c>=0;c=before[c])cells.add(middle(c));Collections.reverse(cells);
        // Drawn tight as far as she comes before she looks again: to the farthest place on the way that can be swum to in a straight line, and on from there.
        var turns=new ArrayList<Vec3>();var at=from;int i=0;
        while(i<cells.size()&&turns.size()<3){
            int far=i;for(int j=Math.min(cells.size()-1,i+24);j>i;j--)if(ways.straight(l,at,cells.get(j))){far=j;break;}
            at=cells.get(far);turns.add(at);i=far+1;
        }
        turns.addAll(cells.subList(i,cells.size()));
        if(ways.straight(l,turns.getLast(),to))turns.add(to);
        return turns;
    }
    /** How long a way is, from a point along its turns. */
    static double length(Vec3 from,List<Vec3> turns){double sum=0;for(var t:turns){sum+=t.distanceTo(from);from=t;}return sum;}
}
