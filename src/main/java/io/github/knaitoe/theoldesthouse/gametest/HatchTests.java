package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.850, ladders that ended a block under the floor they lead up to (docs/HATCHES_0_4_850.md). A player hangs no higher than a hand's breadth over the last thing they can climb. Out of the yacht's two hatches and
 * the one under Borrasca's depot there was a way only for whoever faced the very wall the ladder hangs on, stood on its top edge and jumped. The body that goes here is the game's own, with the keys held down.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class HatchTests {
    private HatchTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}

    /**
     * Whether the game itself brings somebody from there up over an edge at this height, with the key for forward held, and the one for jumping too if they press it: out of the column they climb in, and on their feet.
     */
    static boolean getsOut(ServerPlayer p,Vec3 from,double floor,Direction way,boolean jump){
        p.moveTo(from.x,from.y,from.z,way.toYRot(),0);p.setDeltaMovement(Vec3.ZERO);p.setNoGravity(false);p.setShiftKeyDown(false);p.setSprinting(false);p.setPose(Pose.STANDING);p.fallDistance=0;
        for(int tick=0;tick<240;tick++){
            p.setYRot(way.toYRot());p.setYHeadRot(way.toYRot());p.xxa=0;p.zza=1;p.setJumping(jump);p.doTick();
            if(p.onGround()&&p.getY()>floor-.01&&Math.max(Math.abs(p.getX()-from.x),Math.abs(p.getZ()-from.z))>.6)return true;
        }
        return false;
    }
    /** Up this ladder and out with the one key everybody holds on a ladder: facing it all the way from its foot, and from within its opening whichever way they turn, wherever there is room to step off. */
    static void leadsOut(GameTestHelper h,ServerPlayer p,BlockPos foot,double floor,String what){
        var l=p.serverLevel();int ways=0;var opening=new Vec3(foot.getX()+.5,floor-1,foot.getZ()+.5);
        h.assertTrue(getsOut(p,Vec3.atBottomCenterOf(foot),floor,l.getBlockState(foot).getValue(LadderBlock.FACING).getOpposite(),false),what+": whoever climbs it from its foot, facing it, comes out at its head");
        for(var way:Direction.Plane.HORIZONTAL){
            var beside=new Vec3(foot.getX()+.5+way.getStepX(),floor,foot.getZ()+.5+way.getStepZ());
            if(!l.noCollision(p,p.getDimensions(Pose.STANDING).makeBoundingBox(beside).deflate(1e-7)))continue;
            ways++;h.assertTrue(getsOut(p,opening,floor,way,false),what+": whoever turns "+way+" in the opening comes out on that side");
        }
        h.assertTrue(ways>0,what+": there is somewhere to step off it");
    }

    @GameTest(template="empty",batch="hatch_yacht",timeoutTicks=6000)
    public static void bothOfTheYachtsLaddersLeadOutOnItsDeck(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.ELK_CARCASSES;var p=f.player("hatch_yacht",place);var b=f.base(place);
        h.startSequence().thenExecute(()->f.chunks.hold(f.level(place),new AABB(b).inflate(20,10,48)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the yacht is there"))
            .thenExecute(()->{leadsOut(h,p,b.offset(6,0,-6),b.getY()+4,"the ladder aft");leadsOut(h,p,b.offset(0,0,-34),b.getY()+4,"the ladder in the crew's quarters");})
            .thenSucceed();
    }
    @AfterBatch(batch="hatch_yacht") public static void yachtDone(ServerLevel l){close();}

    /** A yacht that was already standing has its two top rungs as soon as somebody is aboard. */
    @GameTest(template="empty",batch="hatch_yacht_old",timeoutTicks=6000)
    public static void aYachtFromBeforeThenIsGivenItsTopRungs(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.ELK_CARCASSES;var p=f.player("hatch_yacht_old",place);var b=f.base(place);var l=f.level(place);var rungs=List.of(b.offset(6,3,-6),b.offset(ElkCarcassMap.HATCH));
        h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b).inflate(20,10,48)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the yacht is there"))
            .thenExecute(()->{for(var at:rungs)l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);f.at(p,place,2.5,0,-28.5);})
            .thenWaitUntil(()->{for(var at:rungs)h.assertTrue(l.getBlockState(at).is(Blocks.LADDER)&&l.getBlockState(at).getValue(LadderBlock.FACING)==l.getBlockState(at.below()).getValue(LadderBlock.FACING),"a rung in the opening at "+at.subtract(b).toShortString()+": "+l.getBlockState(at));})
            .thenSucceed();
    }
    @AfterBatch(batch="hatch_yacht_old") public static void oldYachtDone(ServerLevel l){close();}

    /** What one goes up in: water, a rope with nothing to stand on, a ladder. */
    private enum Up {WATER,ROPE,LADDER}
    /**
     * The walking body of the building rules ({@link OnFoot}) gets over an edge at the head of a shaft where the game lets a player over it, and nowhere else. It had been let up more than a block over the last rung, and so it had
     * found nothing wrong with the ladders above. Four heights of the edge, four sides, three ways up.
     */
    @GameTest(template="empty",batch="hatch_bodies",timeoutTicks=2400)
    public static void outOfWaterAndUpARopeOrALadderTheWalkingBodyComesAsFarAsTheGames(GameTestHelper h){
        var f=fixture(h);var p=NativeTestPlayers.survival(h,"hatch_bodies");var l=h.getLevel();var foot=h.absolutePos(new BlockPos(3,30,3));
        h.startSequence().thenExecute(()->{
            var wrong=new ArrayList<String>();int over=0,not=0;
            try{
                p.teleportTo(l,foot.getX()+.5,foot.getY(),foot.getZ()+.5,0,0);
                for(var up:Up.values())for(double edge:new double[]{.125,.375,.75,1}){
                    shaft(l,foot,up,edge);double floor=foot.getY()+4+edge;var within=new BoundingBox(foot.getX()-1,foot.getY(),foot.getZ()-1,foot.getX()+1,foot.getY()+9,foot.getZ()+1);
                    var reached=OnFoot.from(l,within,foot).reached();
                    for(var way:Direction.Plane.HORIZONTAL){
                        boolean body=reached.stream().anyMatch(s->s.x()==foot.getX()+way.getStepX()&&s.z()==foot.getZ()+way.getStepZ()&&Math.abs(s.y()-floor)<.03);
                        boolean game=getsOut(p,Vec3.atBottomCenterOf(foot),floor,way,false)||getsOut(p,Vec3.atBottomCenterOf(foot),floor,way,true);
                        if(game)over++;else not++;if(body!=game)wrong.add(up+", an edge "+edge+" up, "+way+": the game says "+game+", the walking body "+body);
                    }
                }
            }finally{for(var at:BlockPos.betweenClosed(foot.offset(-3,-2,-3),foot.offset(3,10,3)))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);NativeTestPlayers.remove(p);}
            h.assertTrue(over>=12&&not>=12,"some of the edges are gone over and some are not: "+over+" and "+not);
            h.assertTrue(wrong.isEmpty(),wrong.size()+" of "+(over+not)+": "+String.join("; ",wrong));
        }).thenSucceed();
    }
    /** A shaft a block wide with four cells to climb, its wall on the north side bearing the ladder; an edge on each of its four sides that much over the last of them, each shut off from the others. */
    private static void shaft(ServerLevel l,BlockPos foot,Up up,double edge){
        int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
        for(var at:BlockPos.betweenClosed(foot.offset(-2,-1,-2),foot.offset(2,8,2))){
            int x=at.getX()-foot.getX(),y=at.getY()-foot.getY(),z=at.getZ()-foot.getZ();boolean column=x==0&&z==0,rim=Math.abs(x)+Math.abs(z)==1;
            BlockState s=Blocks.STONE.defaultBlockState();
            if(column&&y>=0)s=y>3?Blocks.AIR.defaultBlockState():switch(up){case WATER->Blocks.WATER.defaultBlockState();case ROPE->Blocks.VINE.defaultBlockState().setValue(VineBlock.UP,true);case LADDER->Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);};
            else if(rim&&y>=4)s=y>4?Blocks.AIR.defaultBlockState():edge==1?s:Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,(int)(edge*8)+1);
            l.setBlock(at,s,flags);
        }
    }
    @AfterBatch(batch="hatch_bodies") public static void bodiesDone(ServerLevel l){close();}
}
