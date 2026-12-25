package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.Carry;
import io.github.knaitoe.theoldesthouse.network.CarryPayload;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.836: what a wind does to the step a reader is making (labyrinth.Carry). Their own client works it out by the same rule, from what it is sent. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class CarryTests {
    /** On the ground a step adds .098 a tick when walking, and .546 of the speed is left for the next. */
    private static final double STEP=.098,KEPT=.546;
    /** What two hundred ticks of it make of somebody's motion, who keeps so much of their speed from one tick to the next. */
    private static Vec3 moved(CarryPayload wind,int every,Vec3 step,double up,double kept){
        var motion=new Vec3(0,up,0);
        for(int t=0;t<200;t++){
            if(t%every==0)motion=Carry.carried(motion,wind.way(),wind.push(),wind.least(),wind.most());
            motion=motion.add(step);if(t<199)motion=new Vec3(motion.x*kept,motion.y,motion.z*kept);
        }
        return motion;
    }
    @GameTest(template="empty") public static void aWindDrivesAReaderAndLeavesThemTheirOwnSteps(GameTestHelper h){
        double pace=Carry.pace(.06,1),walk=STEP/(1-KEPT);
        var p=NativeTestPlayers.survival(h,"carry_wind");Carried.told(p);Carry.wind(p,new Vec3(0,0,.06),1);var told=Carried.told(p);
        try{Carried.byTheirOwnSteps(h,p,told,"a wind");}finally{NativeTestPlayers.remove(p);}
        var gust=told.added().getFirst();var stands=moved(gust,1,Vec3.ZERO,0,KEPT);h.assertTrue(Math.abs(stands.z-pace)<1e-6&&stands.x==0,"whoever stands in it is driven along: "+stands);
        var across=moved(gust,1,new Vec3(STEP,0,0),.42,KEPT);
        h.assertTrue(Math.abs(across.x-walk)<1e-6&&Math.abs(across.z-pace)<1e-6,"whoever walks across it goes on at their own pace, and is driven besides: "+across+", a walk is "+walk);
        h.assertTrue(across.y==.42,"and it holds nobody down who jumps: "+across.y);
        var against=moved(gust,1,new Vec3(0,0,-STEP),0,KEPT);h.assertTrue(against.z>0&&against.z<pace,"against it a walk is not enough: "+against);
        var along=moved(gust,1,new Vec3(0,0,STEP),0,KEPT);h.assertTrue(along.z>walk,"with it at their back they go faster than they walk: "+along+", a walk is "+walk);
        var aloft=moved(gust,1,Vec3.ZERO,0,.91);h.assertTrue(aloft.z>pace&&aloft.z<=pace*2+1e-6,"in the air, where nothing holds them, it carries them further, and does not blow them away: "+aloft);
        h.assertTrue(Carry.carried(new Vec3(0,0,.6),new Vec3(0,0,1),.06,pace,pace*2).z==.6,"and somebody faster than the wind is not slowed by it");
        h.succeed();
    }
}
