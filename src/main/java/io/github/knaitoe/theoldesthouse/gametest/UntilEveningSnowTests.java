package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** 0.4.795, Until Evening: the snow past the cut (LowrySnow). Each step is a block's walk in a tick, as a reader walking would make it. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningSnowTests {
    private UntilEveningSnowTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_snow_place") public static void place(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_back") public static void back(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_light") public static void light(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_lie") public static void lie(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_return") public static void ret(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_dawn") public static void dawn(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_own") public static void own(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_left") public static void left(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_catch") public static void catchAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_bus") public static void bus(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_old") public static void old(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_seen_home") public static void seenHome(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_snow_seen_coach") public static void seenCoach(ServerLevel l){UntilEveningTests.close();}

    /** One step of a block's walk, from where they stand. */
    static void step(ServerPlayer p,double dx,double dz){p.teleportTo(p.serverLevel(),p.getX()+dx,p.getY(),p.getZ()+dz,java.util.Set.of(),p.getYRot(),p.getXRot());}
    /** Where a reader stands, from the base. */
    static Vec3 rel(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(P);return p.position().subtract(b.getX(),b.getY(),b.getZ());}
    static boolean inField(LiteraryTests.Fixture f,ServerPlayer p){var at=rel(f,p);var w=LowrySite.WHITE;return at.x>=w.minX()&&at.x<w.maxX()+1&&at.z>=w.minZ()&&at.z<w.maxZ()+1;}
    /** Day 2, the reader just past the cut's bend, and in the snow. */
    static GameTestSequence pastTheBend(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        var in=c.length==1?UntilEveningPeopleTests.inside(h,f,c,name):UntilEveningPeopleTests.insideAll(h,f,c,name);
        return in.thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),1))
            .thenIdle(2)
            .thenExecute(()->UntilEveningStaffTests.at(f,c[0],-20.5,-195.5))
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"in the snow"));
    }

    /** Sixty steps west from the bend: still in the field, moved back across it, the walk counted, the light still behind them. */
    @GameTest(template="empty",batch="until_evening_snow_place",timeoutTicks=6000)
    public static void theWhiteIsWalkedInPlace(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        pastTheBend(h,f,c,"snowplace")
            .thenExecuteFor(60,()->step(c[0],-1,0))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);double w=LowrySnow.walked(b,p.getUUID());
                h.assertTrue(inField(f,p),"in the field: "+rel(f,p));
                h.assertTrue(w>=58&&w<=61,"walked about sixty: "+w);
                h.assertTrue(LowrySnow.offset(b,p.getUUID())[0]<=-32,"moved back across it: "+LowrySnow.offset(b,p.getUUID())[0]);
                h.assertFalse(LowrySnow.lost(b,p.getUUID()),"the light still behind them");
                h.assertTrue(UntilEvening.onRoll(b,p.getUUID())&&!f.own(p,P).contains(LowryOut.ENDING),"still in the stay");})
            .thenSucceed();
    }

    /** Thirty west, then back east: the field gives them back to the cut, and past the bend they are out of the snow, still on the roll. */
    @GameTest(template="empty",batch="until_evening_snow_back",timeoutTicks=6000)
    public static void turningBackFindsTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        pastTheBend(h,f,c,"snowback")
            .thenExecuteFor(30,()->step(c[0],-1,0))
            .thenIdle(1)
            .thenExecute(()->h.assertTrue(LowrySnow.offset(f.base(P),c[0].getUUID())[0]!=0,"moved back across the field"))
            .thenExecuteFor(35,()->step(c[0],1,0))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);var at=rel(f,p);
                h.assertTrue(Math.abs(at.x+15.5)<.01&&Math.abs(at.z+195.5)<.01,"back in the cut, short of the bend: "+at);
                h.assertFalse(LowrySnow.in(b,p.getUUID()),"out of the snow");
                h.assertTrue(UntilEvening.onRoll(b,p.getUUID())&&!f.own(p,P).contains(LowryOut.ENDING),"still in the stay, no ending");})
            .thenSucceed();
    }

    /** A hundred and ten west: the light is gone; a hundred back east and they are still in the field, with no way back. */
    @GameTest(template="empty",batch="until_evening_snow_light",timeoutTicks=6000)
    public static void pastTheLightNoWayBack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        pastTheBend(h,f,c,"snowlight")
            .thenExecuteFor(110,()->step(c[0],-1,0))
            .thenIdle(1)
            .thenExecute(()->h.assertTrue(LowrySnow.lost(f.base(P),c[0].getUUID()),"the light gone"))
            .thenExecuteFor(100,()->step(c[0],1,0))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);
                h.assertTrue(inField(f,p),"still in the field: "+rel(f,p));
                h.assertTrue(LowrySnow.in(b,p.getUUID())&&LowrySnow.lost(b,p.getUUID()),"in the snow, the light gone");
                h.assertFalse(f.own(p,P).contains(LowryOut.ENDING),"no ending yet");})
            .thenSucceed();
    }

    /** Two hundred and sixty west: they lie down, and the House has them: walked into the snow, the story finished, the stub and a quarter
     * theirs, the account's line and the Witness line; the other reader keeps that they went down the cut. */
    @GameTest(template="empty",batch="until_evening_snow_lie",timeoutTicks=8000)
    public static void lyingDownEndsIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];
        UntilEveningPeopleTests.insideAll(h,f,c,"snowlie")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),1))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];back[0]=UntilEveningTests.sendable(f,p);var own=f.own(p,P);
                LowryThings.lend(p,LowryThings.quarters(2),own.getLong("LowryRun"),own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                UntilEveningStaffTests.at(f,p,-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"in the snow"))
            .thenExecuteFor(260,()->step(c[0],-1,0))
            .thenExecute(()->h.assertTrue(c[0].getForcedPose()==net.minecraft.world.entity.Pose.SWIMMING,"lying in the snow"))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);var b=f.base(P);
                h.assertFalse(LiteraryVignettes.inside(p,P),"out of the place");
                h.assertTrue(own.getString(LowryOut.ENDING).equals(LowrySnow.ENDING),"walked into the snow: "+own.getString(LowryOut.ENDING));
                h.assertTrue(own.getBoolean("Completed")&&own.getInt("SnowDay")==2,"finished, on day 2: "+own.getInt("SnowDay"));
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.UNTIL_EVENING),"the Witness line");
                h.assertTrue(UntilEveningOutTests.count(p,LowryRegistry.STUB.get(),false)==1,"the stub");
                h.assertTrue(UntilEveningOutTests.count(p,LowryRegistry.QUARTER.get(),false)==1&&!UntilEveningOutTests.anyLent(p),"a quarter theirs, nothing lent");
                h.assertTrue(p.getForcedPose()==null,"up again");
                h.assertTrue(LowryAccount.lines(own).stream().anyMatch(s->s.contains("lay down in the snow")),"the account says so: "+LowryAccount.lines(own));
                h.assertTrue(LowryAccount.witness(own,"").contains("snow"),"the Witness line says so");
                h.assertFalse(UntilEvening.onRoll(b,p.getUUID()),"off the roll");
                var q=c[1];
                h.assertTrue(f.own(q,P).getCompound("WentDown").getInt(p.getGameProfile().getName())==2,"the other keeps it: "+f.own(q,P).getCompound("WentDown"));
                h.assertTrue(UntilEvening.running(b)&&UntilEvening.onRoll(b,q.getUUID()),"the other's stay goes on");})
            .thenSucceed();
    }

    /** One who logs out in the white comes back where they stood, the stay let go from memory meanwhile, and the snow goes on from where it
     * was. */
    @GameTest(template="empty",batch="until_evening_snow_return",timeoutTicks=6000)
    public static void comesBackToTheSnow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var at=new Vec3[1];var off=new int[1];
        pastTheBend(h,f,c,"snowreturn")
            .thenExecuteFor(40,()->step(c[0],-1,0))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);at[0]=p.position();off[0]=LowrySnow.offset(b,p.getUUID())[0];
                h.assertTrue(off[0]!=0,"moved back across the field");
                UntilEveningOutTests.logOut(p);UntilEvening.forget(f.level(P),b);h.assertFalse(UntilEvening.running(b),"let go from memory");})
            .thenIdle(20)
            .thenExecute(()->{var p=c[0];var b=f.base(P);if(!f.level(P).players().contains(p))f.level(P).players().add(p);
                var own=f.own(p,P);UntilEvening.arrive(p,b,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);double w=LowrySnow.walked(b,p.getUUID());
                h.assertTrue(p.position().distanceTo(at[0])<.01,"where they stood: "+p.position()+" "+at[0]);
                h.assertTrue(w>=38&&w<=41&&LowrySnow.offset(b,p.getUUID())[0]==off[0],"the walk and the offset kept: "+w+" "+LowrySnow.offset(b,p.getUUID())[0]);})
            .thenExecuteFor(10,()->step(c[0],-1,0))
            .thenIdle(2)
            .thenExecute(()->{double w=LowrySnow.walked(f.base(P),c[0].getUUID());h.assertTrue(w>=48&&w<=51&&inField(f,c[0]),"and goes on: "+w);})
            .thenSucceed();
    }

    /** The night and the dawn leave a reader in the snow where they are, and the snow goes on. */
    @GameTest(template="empty",batch="until_evening_snow_dawn",timeoutTicks=6000)
    public static void theDawnLeavesThemInTheSnow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var at=new Vec3[1];
        pastTheBend(h,f,c,"snowdawn")
            .thenExecuteFor(30,()->step(c[0],-1,0))
            .thenIdle(2)
            .thenExecute(()->{at[0]=c[0].position();UntilEvening.dawnNow(f.level(P),f.base(P));})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);
                h.assertTrue(UntilEvening.day(b)==2,"the next day: "+UntilEvening.day(b));
                h.assertTrue(p.position().distanceTo(at[0])<.01&&!p.isSleeping(),"still where they stood: "+p.position()+" "+at[0]);
                h.assertTrue(LowrySnow.in(b,p.getUUID()),"in the snow");})
            .thenExecuteFor(10,()->step(c[0],-1,0))
            .thenIdle(2)
            .thenExecute(()->{double w=LowrySnow.walked(f.base(P),c[0].getUUID());h.assertTrue(w>=38&&w<=41,"and goes on: "+w);})
            .thenSucceed();
    }

    /** Two readers: one moved back across the field and the other at the terminal do not see each other; walked back to the cut, they
     * do. */
    @GameTest(template="empty",batch="until_evening_snow_own",timeoutTicks=6000)
    public static void eachWalksTheirOwnWhite(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        pastTheBend(h,f,c,"snowown")
            .thenExecuteFor(30,()->step(c[0],-1,0))
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);var a=c[0].getUUID();var o=c[1].getUUID();
                h.assertTrue(LowrySnow.hides(b,a,o)&&LowrySnow.hides(b,o,a),"each hidden from the other");})
            .thenExecuteFor(30,()->step(c[0],1,0))
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);var a=c[0].getUUID();var o=c[1].getUUID();
                h.assertTrue(LowrySnow.offset(b,a)[0]==0,"the offset walked back");
                h.assertFalse(LowrySnow.hides(b,a,o)||LowrySnow.hides(b,o,a),"each sees the other again");})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ the final review of part 6
    /** A reader in the snow is not one the camp can settle on. */
    @GameTest(template="empty",batch="until_evening_snow_left",timeoutTicks=6000)
    public static void theSnowIsNotSettledOn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        pastTheBend(h,f,c,"snowleft")
            .thenExecute(()->h.assertFalse(LowryPick.candidate(f.base(P),c[0]),"not to be settled on"))
            .thenSucceed();
    }
    /** A reader who struck one of Gil's camp and ran into the white: Cope does not bring them back out of it. */
    @GameTest(template="empty",batch="until_evening_snow_catch",timeoutTicks=6000)
    public static void copeDoesNotFollowIntoTheWhite(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gil=LowryPeople.GIL;
        UntilEveningBlowsTests.nearOther(h,f,c,"snowcatch",gil)
            .thenExecute(()->{UntilEveningBlowsTests.blow(f,c[0],gil);UntilEveningStaffTests.at(f,c[0],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"in the snow"))
            .thenIdle(200)
            .thenExecute(()->{h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"still in the snow");
                h.assertTrue(LowryBeat.beatings(f.base(P))==0,"Cope let them go");h.assertTrue(c[0].getForcedPose()==null,"not held down");})
            .thenSucceed();
    }
    /** Day 19: one reader aboard B, the other in the snow: B goes without them, and they are left in the white. */
    @GameTest(template="empty",batch="until_evening_snow_bus",timeoutTicks=16000)
    public static void theBusDoesNotWaitForTheSnow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningOutTests.atTheDoors(h,f,c,"snowbus")
            .thenExecute(()->{UntilEveningOutTests.aboardB(f,c[0],0);UntilEveningStaffTests.at(f,c[1],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[1].getUUID()),"in the snow"))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.OUT,"on the road out"))
            .thenIdle(40)
            .thenExecute(()->{var o=f.base(P).offset(LowrySite.R);
                h.assertTrue(LowryCoach.aboard(o,c[0].position()),"the one aboard rides out");
                h.assertTrue(LowrySnow.in(f.base(P),c[1].getUUID())&&!LowryCoach.aboard(o,c[1].position()),"the other left in the white");})
            .thenSucceed();
    }
    /** A copy built before 0.4.795, the field still solid drift: a reader arriving has it carved. */
    @GameTest(template="empty",batch="until_evening_snow_old",timeoutTicks=4000)
    public static void anOldCopyGetsItsField(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"snowold")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var w=LowrySite.WHITE;
                for(int x=w.minX();x<=w.maxX();x++)for(int y=w.minY();y<=w.maxY();y++)for(int z=w.minZ();z<=w.maxZ();z++)l.setBlock(b.offset(x,y,z),net.minecraft.world.level.block.Blocks.SNOW_BLOCK.defaultBlockState(),2);
                UntilEvening.arrive(c[0],b,f.own(c[0],P));
                for(var at:new int[][]{{w.minX(),w.minY(),w.minZ()},{w.maxX(),w.maxY(),w.maxZ()},{(w.minX()+w.maxX())/2,1,(w.minZ()+w.maxZ())/2}})
                    h.assertTrue(l.getBlockState(b.offset(at[0],at[1],at[2])).isAir(),"the field carved at "+java.util.Arrays.toString(at));})
            .thenSucceed();
    }
    // ------------------------------------------------------------------------------------------------ 0.4.826: seen again, once home
    /** Whom the last word of the snow sent to a reader since the last look tells them not to see; null if none was sent. */
    static java.util.List<java.util.UUID> told(ServerPlayer p){
        NativeTestPlayers.flush(p);java.util.List<java.util.UUID> out=null;
        for(var k:NativeTestPlayers.packets(p))if(k instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket c&&c.payload() instanceof io.github.knaitoe.theoldesthouse.network.LowrySnowPayload s)out=s.hide();
        return out;
    }
    /** Two past the light; one lies down and is taken home while the other walks on: at home they are told to see everyone. */
    @GameTest(template="empty",batch="until_evening_snow_seen_home",timeoutTicks=8000)
    public static void homeFromTheSnowTheySeeEveryone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];
        pastTheBend(h,f,c,"snowseenhome")
            .thenExecute(()->{back[0]=UntilEveningTests.sendable(f,c[0]);UntilEveningStaffTests.at(f,c[1],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[1].getUUID()),"the second in the snow"))
            .thenExecuteFor(150,()->{step(c[0],-1,0);step(c[1],-1,0);})
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowrySnow.lost(b,c[0].getUUID())&&LowrySnow.lost(b,c[1].getUUID()),"the light gone for both");
                h.assertTrue(LowrySnow.hides(b,c[0].getUUID(),c[1].getUUID()),"each alone in the white");told(c[0]);})
            .thenExecuteFor(110,()->step(c[0],-1,0))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);var last=told(c[0]);
                h.assertTrue(LowrySnow.in(b,c[1].getUUID())&&LowrySnow.lost(b,c[1].getUUID()),"the second still in the white");
                h.assertTrue(last!=null&&last.isEmpty(),"told at the last to see everyone: "+last);
                h.assertFalse(LowrySnow.hides(b,c[0].getUUID(),c[1].getUUID()),"nobody hidden from one who is home");})
            .thenSucceed();
    }
    /** One rides out while the other is still in the white: in the hall they are told to see everyone. */
    @GameTest(template="empty",batch="until_evening_snow_seen_coach",timeoutTicks=20000)
    public static void homeByTheCoachTheySeeEveryone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];
        UntilEveningOutTests.atTheDoors(h,f,c,"snowseencoach")
            .thenExecute(()->{back[0]=UntilEveningTests.sendable(f,c[0]);UntilEveningStaffTests.at(f,c[1],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[1].getUUID()),"in the snow"))
            .thenExecuteFor(40,()->step(c[1],-1,0))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(LowrySnow.hides(f.base(P),c[0].getUUID(),c[1].getUUID()),"not seen from the terminal");told(c[0]);UntilEveningOutTests.aboardB(f,c[0],0);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);var last=told(c[0]);h.assertTrue(LowrySnow.in(b,c[1].getUUID()),"the second still in the white");
                h.assertTrue(last!=null&&last.isEmpty(),"told at the last to see everyone: "+last);
                h.assertFalse(LowrySnow.hides(b,c[0].getUUID(),c[1].getUUID()),"nobody hidden from one who is home");})
            .thenSucceed();
    }
}
