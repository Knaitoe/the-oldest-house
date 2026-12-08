package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.802, the Soft Landing (docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md, the owner: "A corridor carpeted over
 * missing floorboards. Carpet depresses underfoot; loose edges reveal the gap. Players test footing with dropped objects and cross
 * using the surviving joists. A fall leads into a cramped maintenance route rather than an automatic death.").
 *
 * <p>The corridor is five wide (x -2 to 2) and carpeted wall to wall. Over the middle stretch, z {@link #BAND_NEAR} to {@link #BAND_FAR},
 * the boards are gone: only the joists in {@link #JOISTS} are left under the carpet, two lines that bend as they go (one of them
 * stops short) and a few ends. On a joist the carpet holds. Anywhere else it sinks a sixteenth under a reader and, {@link #GIVE} ticks
 * later, tears; a reader running onto it goes through at once.
 *
 * <p>To read it: something dropped on the carpet over nothing sinks and leaves a dimple for good, but does not tear it; and the carpet's
 * edge along either wall lifts (right-click), turning back its row to show joist or nothing for {@link #LIFT} ticks.
 *
 * <p>A reader who goes through drops four blocks into the crawlway under the corridor (half a heart, never the last): two high, lit by
 * one caged lamp. It runs on north to a ladder up through a hatch beside the far door. Torn carpet stays torn until the hall is rebuilt.
 */
public final class SoftLanding {
    private SoftLanding(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.SOFT_LANDING;
    public static final int WEST=-2,EAST=2,NEAR=-1,FAR=-32,BAND_NEAR=-9,BAND_FAR=-24,CRAWL_FEET=-4,HATCH_Z=-29,GIVE=10,LIFT=100;
    /** The joists left in the band: two bending lines (the second stops short at z -20) and four ends that go nowhere. */
    public static final Set<Long> JOISTS=new HashSet<>();
    static{
        int[][] a={{0,-9},{0,-10},{0,-11},{-1,-11},{-1,-12},{-1,-13},{-1,-14},{-2,-14},{-2,-15},{-2,-16},{-2,-17},{-1,-17},{-1,-18},{-1,-19},
                   {0,-19},{0,-20},{0,-21},{1,-21},{1,-22},{1,-23},{1,-24}};
        int[][] b={{2,-9},{2,-10},{2,-11},{2,-12},{1,-12},{1,-13},{1,-14},{1,-15},{2,-15},{2,-16},{2,-17},{2,-18},{1,-18},{1,-19},{1,-20}};
        int[][] ends={{-2,-9},{-2,-10},{0,-16},{2,-22},{2,-23},{-2,-22}};
        for(var set:new int[][][]{a,b,ends})for(var c:set)JOISTS.add(key(c[0],c[1]));
    }
    static long key(int x,int z){return BlockPos.asLong(x,0,z);}
    /** Whether the carpet at (x, z) has a joist or the old boards under it. */
    public static boolean held(int x,int z){return z>BAND_NEAR||z<BAND_FAR||JOISTS.contains(key(x,z));}

    public static void build(ServerLevel l,BlockPos b){
        var boards=HallwayVariants.boards();var stone=HallwayVariants.stone();var ceiling=net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState();
        var r=PLACE.room();HallwayVariants.box(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0,stone);
        HallwayVariants.box(l,b,WEST,0,FAR,EAST,2,NEAR,HallwayVariants.air());HallwayVariants.box(l,b,WEST,3,FAR,EAST,3,NEAR,ceiling);
        HallwayVariants.box(l,b,-1,0,FAR-1,1,2,FAR-1,HallwayVariants.air());
        // The floor: boards, and under the band only the joists; the carpet over all of it.
        for(int z=NEAR;z>=FAR;z--)for(int x=WEST;x<=EAST;x++){
            HallwayVariants.set(l,b,x,-2,z,held(x,z)?boards:HallwayVariants.air());
            var wall=x==WEST?Direction.WEST:x==EAST?Direction.EAST:z%2==0?Direction.WEST:Direction.EAST;
            HallwayVariants.set(l,b,x,-1,z,SoftCarpetBlock.of(SoftCarpetBlock.Lay.FLAT,wall));
        }
        // The crawlway: under the band, two high, then a tunnel north along x 2 to the ladder and the hatch.
        HallwayVariants.box(l,b,WEST,CRAWL_FEET,BAND_FAR,EAST,CRAWL_FEET+1,BAND_NEAR,HallwayVariants.air());
        HallwayVariants.box(l,b,WEST,CRAWL_FEET-1,BAND_FAR,EAST,CRAWL_FEET-1,BAND_NEAR,HallRegistry.stone("flags_worn").defaultBlockState());
        HallwayVariants.box(l,b,EAST,CRAWL_FEET,HATCH_Z,EAST,CRAWL_FEET+1,BAND_FAR-1,HallwayVariants.air());
        HallwayVariants.box(l,b,EAST,CRAWL_FEET-1,HATCH_Z,EAST,CRAWL_FEET-1,BAND_FAR-1,HallRegistry.stone("flags_worn").defaultBlockState());
        var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);
        for(int y=CRAWL_FEET;y<=-2;y++)HallwayVariants.set(l,b,EAST,y,HATCH_Z,ladder);
        HallwayVariants.set(l,b,EAST,-1,HATCH_Z,Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,Direction.SOUTH)
                .setValue(TrapDoorBlock.HALF,Half.TOP).setValue(TrapDoorBlock.OPEN,true));
        HallwayVariants.set(l,b,-3,CRAWL_FEET+1,-16,TrialBlock.of(TrialBlock.Kind.STILL_LAMP,1));
        for(int z=BAND_NEAR;z>=BAND_FAR;z-=3)HallwayVariants.set(l,b,-3,CRAWL_FEET+1,z,Blocks.CHAIN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.ChainBlock.AXIS,Direction.Axis.Z));
        // One bare bulb at each end of the corridor, and one over the band.
        for(int z:new int[]{-4,-16,-28})HallwayVariants.set(l,b,0,3,z,TrialBlock.of(TrialBlock.Kind.STILL_LAMP,1));
    }

    /** Every tick with somebody in the hall: carpet sags and gives under readers over nothing, and dimples under things dropped there. */
    public static void tick(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        for(var p:readers){
            // A fall costs half a heart at most, and never the last.
            if(p.getY()<b.getY()-.5&&p.getHealth()<=1.5F)p.fallDistance=0;
            if(!p.onGround()||p.getAbilities().flying)continue;
            int x=p.getBlockX()-b.getX(),z=p.getBlockZ()-b.getZ(),y=(int)Math.floor(p.getY()+.2)-b.getY();
            if(y!=0||x<WEST||x>EAST||held(x,z))continue;
            var at=b.offset(x,-1,z);var s=l.getBlockState(at);if(!SoftCarpetBlock.is(s))continue;
            var lay=s.getValue(SoftCarpetBlock.LAY);
            if(p.isSprinting()){l.setBlock(at,Blocks.AIR.defaultBlockState(),3);l.playSound(null,at,SoundEvents.WOOL_BREAK,SoundSource.BLOCKS,1F,.5F);continue;}
            if(lay==SoftCarpetBlock.Lay.FLAT||lay==SoftCarpetBlock.Lay.DIMPLED){
                l.setBlock(at,s.setValue(SoftCarpetBlock.LAY,SoftCarpetBlock.Lay.SAG),3);l.scheduleTick(at,s.getBlock(),GIVE);
                l.playSound(null,at,SoundEvents.WOOL_STEP,SoundSource.BLOCKS,.9F,.5F);
                l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.BROWN_WOOL.defaultBlockState()),at.getX()+.5,at.getY()+1.02,at.getZ()+.5,6,.3,0,.3,.01);
            }
        }
        var box=new AABB(b.getX()+WEST,b.getY()-1,b.getZ()+BAND_FAR,b.getX()+EAST+1,b.getY()+2,b.getZ()+BAND_NEAR+1);
        for(var item:l.getEntitiesOfClass(ItemEntity.class,box)){
            if(!item.onGround())continue;
            int x=item.getBlockX()-b.getX(),z=item.getBlockZ()-b.getZ();if(held(x,z))continue;
            var at=b.offset(x,-1,z);var s=l.getBlockState(at);
            if(SoftCarpetBlock.is(s)&&s.getValue(SoftCarpetBlock.LAY)==SoftCarpetBlock.Lay.FLAT){
                l.setBlock(at,s.setValue(SoftCarpetBlock.LAY,SoftCarpetBlock.Lay.DIMPLED),3);
                l.playSound(null,at,SoundEvents.WOOL_STEP,SoundSource.BLOCKS,.6F,.45F);
            }
        }
    }

    /** A right-click on the carpet: its edge along a wall lifts and turns back the whole row. Returns whether it was an edge. */
    public static boolean lift(ServerLevel l,BlockPos at){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return false;
        var b=LabyrinthPlaces.base(origin,PLACE);if(b==null)return false;
        int x=at.getX()-b.getX(),z=at.getZ()-b.getZ();if(at.getY()-b.getY()!=-1||x!=WEST&&x!=EAST||z>NEAR||z<FAR)return false;
        // Anybody standing on the row holds it down: no hand turns the carpet out from under another reader or a companion.
        if(Occupancy.anyone(l,new AABB(b.getX()+WEST,b.getY()-1,b.getZ()+z,b.getX()+EAST+1,b.getY()+2,b.getZ()+z+1))){
            l.playSound(null,at,SoundEvents.WOOL_STEP,SoundSource.BLOCKS,.6F,.5F);return true;}
        boolean any=false;
        for(int cx=WEST;cx<=EAST;cx++){
            var c=b.offset(cx,-1,z);var s=l.getBlockState(c);
            if(!SoftCarpetBlock.is(s))continue;var was=s.getValue(SoftCarpetBlock.LAY);
            if(was!=SoftCarpetBlock.Lay.FLAT&&was!=SoftCarpetBlock.Lay.DIMPLED)continue;
            var lay=cx==x?SoftCarpetBlock.Lay.ROLLED:SoftCarpetBlock.Lay.LIFTED;
            l.setBlock(c,s.setValue(SoftCarpetBlock.LAY,lay).setValue(SoftCarpetBlock.FACING,x==WEST?Direction.WEST:Direction.EAST),3);
            l.scheduleTick(c,s.getBlock(),LIFT);any=true;
        }
        if(any)l.playSound(null,at,SoundEvents.WOOL_HIT,SoundSource.BLOCKS,.8F,.6F);
        return any;
    }

    /** Whether the joists make a way across the band: a reader can step from the boards before it to the boards after it on them alone. */
    public static boolean crossable(){
        var seen=new HashSet<Long>();var todo=new ArrayDeque<int[]>();
        for(int x=WEST;x<=EAST;x++){todo.add(new int[]{x,BAND_NEAR+1});seen.add(key(x,BAND_NEAR+1));}
        while(!todo.isEmpty()){
            var c=todo.poll();if(c[1]<BAND_FAR)return true;
            for(var d:Direction.Plane.HORIZONTAL){int nx=c[0]+d.getStepX(),nz=c[1]+d.getStepZ();
                if(nx<WEST||nx>EAST||nz>BAND_NEAR+1||!held(nx,nz)||!seen.add(key(nx,nz)))continue;todo.add(new int[]{nx,nz});}
        }
        return false;
    }
}
