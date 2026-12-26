package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.Kind;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.812, Starward (Starward, docs/STARWARD_0_4_812.md): the course. A small dock with the House's door in its south wall at (0, 0, +1)
 * and an open hatch in its north wall; outside, a run of plates, beams and panels north through the void to a finish deck, built from
 * the station's own parts (TetherBlock); 0.4.813, in the course's own surfaces ({@link #surface}) and dock. Four checkpoints with a clip on each; three pads of wreckage that drift side to side.
 * The gaps are set by the suit's weight (Starward.GRAVITY, Starward.JUMP): {@link #reach} says how far a jump carries.
 */
public final class StarwardCourse {
    private StarwardCourse(){}
    /** The place's extent, as LabyrinthPlace gives it. */
    public static final int WEST=-24,EAST=24,NORTH=-184,BOTTOM=-24,TOP=24,SOUTH=2;

    /** A pad: the top of its plates at y, from x0 to x1 and from its north edge zN to its south edge zS, both included. */
    public record Pad(int x0,int x1,int zN,int zS,int y){
        public boolean holds(Vec3 r){return r.x>=x0-.3&&r.x<=x1+1.3&&r.z>=zN-.3&&r.z<=zS+1.3&&r.y>=y+.5&&r.y<=y+3;}
        public Pad withX(int x){return new Pad(x,x+(x1-x0),zN,zS,y);}
        public Vec3 middle(){return new Vec3((x0+x1+1)/2.0,y+1,(zN+zS+1)/2.0);}
    }
    /** The ledge outside the dock's hatch, where every run starts. */
    public static final Pad START=new Pad(-2,2,-9,-6,-1);
    /** How far past the ledge's far edge a reader can be for their going off it to start the clock. */
    public static final double START_BAND=8;
    /** The four checkpoints, each with a clip on its east edge. */
    public static final List<Pad> CHECKPOINTS=List.of(new Pad(-2,2,-41,-38,1),new Pad(-1,3,-69,-66,2),new Pad(-2,2,-99,-96,2),new Pad(-2,2,-137,-134,7));
    /** The finish deck, and the bulkhead north of it with the onward door. */
    public static final Pad FINISH=new Pad(-3,3,-176,-170,6);
    public static final int BULKHEAD_Z=-177;
    public static final BlockPos ONWARD=new BlockPos(0,7,BULKHEAD_Z);
    /** The clip on the finish deck that takes a reader back to the start for another run, and the one on the ledge that starts a run
     * over. */
    public static final BlockPos AGAIN_CLIP=new BlockPos(-3,7,-173),RESTART_CLIP=new BlockPos(-2,0,-7);
    /** The course card on the dock's west wall, one block in from it as Tether's checklist is: the rules and the board. */
    public static final BlockPos CARD=new BlockPos(-2,1,-2);
    /** The dock's two handholds, on its east wall. */
    public static final List<BlockPos> HANDHOLDS=List.of(new BlockPos(2,2,-1),new BlockPos(2,2,-3));
    /** The dock: its room inside the walls, and its open hatch north onto the start ledge. */
    public static final BlockPos HATCH=new BlockPos(0,0,-5);
    /** Below this, relative to the course, a reader has fallen off it and the line takes them back; sooner, once they are
     * {@link #DROP} blocks below the last pad they stood on. */
    public static final double FALLEN=-10,DROP=5;

    /** The three pads of wreckage: z, 2 deep, at y 2; each drifts from x -4 to x 2 (its west edge) and back, a block every
     * {@link #DRIFT_TICKS}. */
    public static final int[] DRIFTING_Z={-76,-83,-90};
    public static final int DRIFTING_Y=2,DRIFT_WEST=-4,DRIFT_SPAN=6,DRIFT_TICKS=16;
    private static final int[] DRIFT_PHASE={0,4,8};
    /** The west edge of drifting pad i at a game time. */
    public static int driftX(int i,long time){
        int step=(int)Math.floorMod(time/DRIFT_TICKS+DRIFT_PHASE[i],2L*DRIFT_SPAN);
        return DRIFT_WEST+(step<=DRIFT_SPAN?step:2*DRIFT_SPAN-step);
    }
    public static Pad drifting(int i,long time){int x=driftX(i,time);return new Pad(x,x+1,DRIFTING_Z[i]-1,DRIFTING_Z[i],DRIFTING_Y);}

    /** Every pad in the order a run meets them, the drifting ones where they are at {@code time}. */
    public static List<Pad> pads(long time){
        return List.of(START,
            new Pad(-1,0,-15,-14,-1),new Pad(1,2,-21,-20,0),new Pad(-2,-1,-27,-26,1),new Pad(0,1,-33,-32,1),
            CHECKPOINTS.get(0),
            new Pad(0,0,-52,-46,1),new Pad(1,1,-60,-53,2),                                                // the bent girder
            CHECKPOINTS.get(1),
            drifting(0,time),drifting(1,time),drifting(2,time),
            CHECKPOINTS.get(2),
            new Pad(-1,1,-105,-104,3),new Pad(-1,1,-111,-110,4),new Pad(-1,1,-117,-116,5),new Pad(-1,1,-123,-122,6),new Pad(-1,1,-129,-128,7), // the panels
            CHECKPOINTS.get(3),
            new Pad(-1,0,-145,-144,7),new Pad(0,1,-153,-152,6),new Pad(-1,0,-162,-161,6),              // the long leaps
            FINISH);
    }
    /** The clip on checkpoint i: on its east edge, a block above its plates, halfway along. */
    public static BlockPos clip(int i){var c=CHECKPOINTS.get(i);return new BlockPos(c.x1(),c.y()+1,(c.zN()+c.zS())/2);}
    /** Where a reader is set down at checkpoint i (0 the start, 1 to 4 the checkpoints, past them the finish deck). */
    public static Vec3 spawn(int checkpoint){return (checkpoint<=0?START:checkpoint>CHECKPOINTS.size()?FINISH:CHECKPOINTS.get(checkpoint-1)).middle();}

    /**
     * How far, edge of the feet to edge of the feet, a jump in the suit carries a reader before their feet come down to {@code dh}
     * above where they left: the jump's push and the world's pull as the suit weighs them, the air's drag, and running or not.
     */
    public static double reach(double dh,boolean sprint){
        double gravity=.08*(1+Starward.GRAVITY),vy=.42*(1+Starward.JUMP),h=sprint?.48:.216,push=sprint?.026:.02,y=0,x=0;
        for(int t=0;t<400;t++){y+=vy;x+=h;vy=(vy-gravity)*.98;h=h*.91+push;if(vy<0&&y<=dh)return x;}
        return 0;
    }
    /** The highest a jump in the suit lifts a reader's feet. */
    public static double peak(){
        double gravity=.08*(1+Starward.GRAVITY),vy=.42*(1+Starward.JUMP),y=0,top=0;
        for(int t=0;t<400&&vy>0;t++){y+=vy;vy=(vy-gravity)*.98;top=Math.max(top,y);}
        return top;
    }
    /** The nearest distance across the void between two pads, seen from above. */
    public static double gap(Pad a,Pad b){
        double dx=Math.max(0,Math.max(a.x0()-(b.x1()+1),b.x0()-(a.x1()+1))),dz=Math.max(0,Math.max(a.zN()-(b.zS()+1),b.zN()-(a.zS()+1)));
        return Math.sqrt(dx*dx+dz*dz);
    }

    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,FLAGS);}
    private static BlockState of(Kind k,Direction f){return TetherBlock.of(k,f);}
    private static BlockState mat(String name){return TetherRegistry.starward(name).defaultBlockState();}
    /** 0.4.813: the bent girder's two beams, and the run of solar panels, by the z they span. */
    public static final int GIRDER_NORTH=-60,GIRDER_SOUTH=-46,PANELS_NORTH=-129,PANELS_SOUTH=-104;
    /** Drifting pad i's own wreckage. */
    public static Block wreckage(int i){return TetherRegistry.starward("wreckage_"+(i+1));}
    /** The light at a checkpoint's and the finish deck's corners. */
    public static Block beacon(){return TetherRegistry.starward("beacon");}
    /**
     * 0.4.813 (tools/draw_starward_art.py): what a pad's block at (x, z) is made of: launch plates from the ledge to the first
     * checkpoint, the girder, each drifting pad its own wreckage, the solar panels two by two, the checkpoints' grating with its number
     * in the middle, the finish deck's grating with the finish line along its south edge, and grating on the long leaps. The plates
     * and the grating vary by a hash of where they are.
     */
    public static BlockState surface(Pad p,int x,int z){
        int v=1+(int)Math.floorMod(net.minecraft.util.Mth.getSeed(x,p.y(),z),3);
        if(isDrifting(p))for(int i=0;i<DRIFTING_Z.length;i++)if(p.zS()==DRIFTING_Z[i])return wreckage(i).defaultBlockState();
        int c=CHECKPOINTS.indexOf(p);
        if(c>=0&&x==(p.x0()+p.x1())/2&&z==(p.zN()+p.zS())/2)return mat("checkpoint_"+(c+1));
        if(p.equals(FINISH)&&z==FINISH.zS())return mat("finish_band");
        if(c<0&&!p.equals(FINISH)&&p.zN()>=GIRDER_NORTH&&p.zS()<=GIRDER_SOUTH)return mat("girder");
        if(p.zN()>=PANELS_NORTH&&p.zS()<=PANELS_SOUTH)return mat("solar_"+TetherSite.piece(x-p.x0(),z-p.zN()).getSerializedName());
        if(p.zN()>CHECKPOINTS.get(0).zN())return mat("launch_"+v);
        return mat("grate_"+v);
    }

    /** The course, whole, in the void. The House's door and the onward door are set into it afterward. */
    public static void build(ServerLevel l,BlockPos b){
        NovelRooms.box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,Blocks.AIR.defaultBlockState());
        // The dock: a room five by five, its hatch north standing open. 0.4.813: its own panels, the course map stenciled on the east
        // wall, a mat floor with the start line before the hatch, a suit locker; outside, its own hull plates two by two.
        // 0.4.838: behind the House's door a passage of the same panels, shut at its far end; the hall one came from is laid in it as far as it is seen (OwnEntrance).
        dock(l,b,-2,1,OwnEntrance.DEPTH+2);dock(l,b,-1,-5,1);
        TetherSite.hatch(l,b.offset(HATCH),true);
        set(l,b,CARD.getX(),CARD.getY(),CARD.getZ(),of(Kind.COURSE_CARD,Direction.EAST));
        set(l,b,0,3,-2,of(Kind.LAMP,Direction.NORTH));
        set(l,b,0,2,-4,of(Kind.DOCK_SIGN,Direction.SOUTH));set(l,b,0,3,-4,of(Kind.START_LIGHT,Direction.SOUTH));
        for(int y=5;y<=6;y++)set(l,b,0,y,-2,of(Kind.DOCK_MAST,Direction.NORTH));
        for(var at:HANDHOLDS)set(l,b,at.getX(),at.getY(),at.getZ(),of(Kind.HANDHOLD,Direction.WEST));
        for(var p:pads(l.getGameTime()))if(!isDrifting(p))pad(l,b,p);
        for(int i=0;i<DRIFTING_Z.length;i++)pad(l,b,drifting(i,l.getGameTime()));
        // A clip on each checkpoint, a light at its corners to find it by, and the clip on the finish deck for another run.
        for(int i=0;i<CHECKPOINTS.size();i++){
            var c=CHECKPOINTS.get(i);var at=clip(i);set(l,b,at.getX(),at.getY(),at.getZ(),of(Kind.CLIP,Direction.WEST));
            for(int x:new int[]{c.x0(),c.x1()})for(int z:new int[]{c.zN(),c.zS()})set(l,b,x,c.y(),z,beacon().defaultBlockState());
        }
        set(l,b,AGAIN_CLIP.getX(),AGAIN_CLIP.getY(),AGAIN_CLIP.getZ(),of(Kind.CLIP,Direction.EAST));
        set(l,b,RESTART_CLIP.getX(),RESTART_CLIP.getY(),RESTART_CLIP.getZ(),of(Kind.CLIP,Direction.EAST));
        for(int x:new int[]{FINISH.x0(),FINISH.x1()})for(int z:new int[]{FINISH.zN(),FINISH.zS()})set(l,b,x,FINISH.y(),z,beacon().defaultBlockState());
        // The bulkhead over the finish deck, the onward door in its middle.
        for(int x=-3;x<=3;x++)for(int y=FINISH.y();y<=FINISH.y()+4;y++){
            if(x==ONWARD.getX()&&(y==ONWARD.getY()||y==ONWARD.getY()+1))continue;
            set(l,b,x,y,BULKHEAD_Z,mat("bulkhead_"+TetherSite.piece(x+3,FINISH.y()+4-y).getSerializedName()));
        }
    }
    /** A room of the dock's panels, seven wide, from its floor at {@code foot} to its ceiling at y 4 and from z0 to z1. */
    private static void dock(ServerLevel l,BlockPos b,int foot,int z0,int z1){
        for(int x=-3;x<=3;x++)for(int y=foot;y<=4;y++)for(int z=z0;z<=z1;z++){
            boolean wx=x==-3||x==3,wy=y==foot||y==4,wz=z==z0||z==z1;if(!wx&&!wy&&!wz)continue;
            var piece=TetherSite.shellPiece(x,y,z,-3,3,foot,4,z0,z1);
            if(!wy&&wx&&wz){set(l,b,x,y,z,mat("dock_hull_"+piece.getSerializedName()));continue;}
            boolean map=x==3&&(y==1||y==2)&&(z==-1||z==-2),locker=x==-3&&(y==0||y==1)&&z==-4;
            set(l,b,x,y,z,TetherBlock.of(wy?(y==foot?(z==-4?Kind.DOCK_START:Kind.DOCK_FLOOR):Kind.DOCK_CEILING):map?Kind.DOCK_MAP:locker?Kind.SUIT_LOCKER:Kind.DOCK_WALL,
                wy?Direction.NORTH:x==-3?Direction.EAST:x==3?Direction.WEST:z==z1?Direction.NORTH:Direction.SOUTH,piece));
        }
    }
    private static boolean isDrifting(Pad p){for(int z:DRIFTING_Z)if(p.zS()==z&&p.y()==DRIFTING_Y&&p.zN()==z-1&&p.x1()-p.x0()==1)return true;return false;}
    static void pad(ServerLevel l,BlockPos b,Pad p){for(int x=p.x0();x<=p.x1();x++)for(int z=p.zN();z<=p.zS();z++)set(l,b,x,p.y(),z,surface(p,x,z));}
    /** The lane a drifting pad runs in, cleared. */
    static void clearLane(ServerLevel l,BlockPos b,int i){
        for(int x=DRIFT_WEST;x<=DRIFT_WEST+DRIFT_SPAN+1;x++)for(int z=DRIFTING_Z[i]-1;z<=DRIFTING_Z[i];z++)
            l.setBlock(b.offset(x,DRIFTING_Y,z),Blocks.AIR.defaultBlockState(),FLAGS);
    }
    /** A drifting pad set where it is, at run time (not through BuildBlocks: the course is already built). */
    static void placeDrifting(ServerLevel l,BlockPos b,Pad p){
        for(int x=p.x0();x<=p.x1();x++)for(int z=p.zN();z<=p.zS();z++)l.setBlock(b.offset(x,p.y(),z),surface(p,x,z),FLAGS);
    }

    /** The base of the course the camera stands in, worked out from the House's origin as the client has it; null anywhere else. */
    public static @Nullable BlockPos baseAt(BlockPos origin,BlockPos at){
        var o=SceneInstances.originAt(origin,at);
        return LabyrinthPlaces.placeAt(o,at)==LabyrinthPlace.STARWARD?LabyrinthPlaces.base(o,LabyrinthPlace.STARWARD):null;
    }
}
