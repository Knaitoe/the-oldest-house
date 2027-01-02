package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.830, the Winchester house with friends in it: one bell for everybody inside, tonight's plan for whoever puts a hand on it, a spot by the front door for each of those the thirteenth
 * stroke comes upon, and a way up again for whoever has come away from the last room too soon. The house itself, its robes, its strokes and its carpenters are played in
 * VignetteAnimationTests.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class WinchesterTests {
    private WinchesterTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.WINCHESTER;
    private static final BlockPos ROBE=new BlockPos(-8,2,-49);
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static int plans(ServerPlayer p){int n=0;for(var s:p.getInventory().items)if(s.getHoverName().getString().equals("Tonight's plan"))n+=s.getCount();return n;}
    private static String said(ServerPlayer p){NativeTestPlayers.flush(p);return String.join(" ",NativeTestPlayers.messages(p));}
    private static boolean struck(LiteraryTests.Fixture f,ServerPlayer p){return f.own(p,P).getBoolean("InRun");}
    private static boolean built(LiteraryTests.Fixture f,WinchesterHouse.Stage s){return WinchesterHouse.built(f.in,f.base(P),s);}
    private static void save(LiteraryTests.Fixture f,ServerPlayer p,CompoundTag own){LiteraryVignettes.save(f.data(),p.getUUID(),P,own);}
    /** In a robe, with a hand on the bell. */
    private static void rings(LiteraryTests.Fixture f,ServerPlayer p){f.click(p,P,ROBE);f.click(p,P,WinchesterHouse.TABLE);}
    /** Standing there with their back to the house. */
    private static void away(LiteraryTests.Fixture f,ServerPlayer p,double x,double y,double z,float yaw){f.at(p,P,x,y,z);p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(0);}

    /** One bell begins the night for everybody in the house. Whoever stood at the table had heard it "somewhere in the house", and whoever had not rung it was never told the way up. */
    @GameTest(template="empty",batch="winchester_bell",timeoutTicks=2400)
    public static void oneBellIsForEverybodyInTheHouse(GameTestHelper h){
        var f=fixture(h);var rings=f.player("winchester_rings",P);var beside=f.player("winchester_beside",P);var hall=f.player("winchester_hall",P);
        h.startSequence()
            .thenExecute(()->{f.at(beside,P,2.5,0,-50.5);f.at(hall,P,.5,0,-6.5);f.click(rings,P,ROBE);for(var p:List.of(rings,beside,hall))said(p);
                f.click(rings,P,WinchesterHouse.TABLE);
                h.assertTrue(struck(f,rings)&&struck(f,beside)&&struck(f,hall),"the clock strikes for all three of them");
                var near=said(beside);var far=said(hall);
                h.assertTrue(near.contains("The bell rings once")&&!near.contains("Somewhere in the house"),"at the table they hear it there: "+near);
                h.assertTrue(far.contains("Somewhere in the house a bell rings"),"in the hall they hear it somewhere in the house: "+far);
                h.assertTrue(plans(rings)==1&&plans(beside)==0,"the one who rang it has tonight's plan");
                f.click(beside,P,WinchesterHouse.TABLE);var bare=said(beside);h.assertTrue(plans(beside)==0&&bare.contains("The bell will not sound"),"it does not sound for a friend in their own clothes either: "+bare);
                rings(f,beside);var robed=said(beside);h.assertTrue(plans(beside)==1&&robed.contains("already striking"),"in a robe, with a hand on it, they have the plan as well: "+robed);
                f.click(beside,P,WinchesterHouse.TABLE);f.click(rings,P,WinchesterHouse.TABLE);h.assertTrue(plans(beside)==1&&plans(rings)==1,"one each");})
            .thenIdle(40)
            .thenExecute(()->{var late=f.player("winchester_late",P);h.assertTrue(!struck(f,late),"whoever comes in later has a night of their own to ring for");
                rings(f,late);
                h.assertTrue(struck(f,late)&&f.own(late,P).getLong("RunAt")>f.own(rings,P).getLong("RunAt")&&f.own(rings,P).getInt("Nights")==1,"with thirteen strokes of its own, and nobody else's begins again");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="winchester_bell") public static void bellDone(ServerLevel l){close();}

    /** The thirteenth stroke comes for all of them at once, as the one bell did. They had woken by the front door in one another's place. */
    @GameTest(template="empty",batch="winchester_wake",timeoutTicks=2400)
    public static void eachWakesInASpotOfTheirOwn(GameTestHelper h){
        var f=fixture(h);var all=new ArrayList<ServerPlayer>();for(int i=0;i<WinchesterHouse.PARTY;i++)all.add(f.player("winchester_wakes_"+i,P));
        h.startSequence()
            .thenExecute(()->{rings(f,all.getFirst());
                for(var p:all){f.at(p,P,-27.5+2*all.indexOf(p),0,-14.5);var own=f.own(p,P);own.putLong("RunAt",own.getLong("RunAt")-(long)WinchesterHouse.STRIKES*WinchesterHouse.STRIKE_EVERY);save(f,p,own);}})
            .thenWaitUntil(()->{for(var p:all)h.assertTrue(f.own(p,P).getInt("Walled")==1,"the thirteenth stroke has come for "+p.getGameProfile().getName());})
            .thenExecute(()->{var door=Vec3.atBottomCenterOf(f.base(P).offset(WinchesterHouse.WAKE));
                for(var p:all){h.assertTrue(p.position().distanceTo(door)<3&&f.in.noCollision(p),"by the front door, on a clear floor: "+p.position().subtract(Vec3.atLowerCornerOf(f.base(P))));
                    for(var q:all)if(q!=p)h.assertTrue(p.position().distanceTo(q.position())>=.9,"and nobody in anybody else's place: "+p.position().subtract(q.position()));}})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="winchester_wake") public static void wakeDone(ServerLevel l){close();}

    /** Whoever comes in while the clock strikes and goes up after the others is in that night with them. They had come into the last room behind their friends, and there was nothing in it for them. */
    @GameTest(template="empty",batch="winchester_after",timeoutTicks=2400)
    public static void whoeverGoesUpAfterThemIsInTheirNight(GameTestHelper h){
        var f=fixture(h);var ahead=f.player("winchester_ahead",P);var late=new ServerPlayer[1];
        h.startSequence()
            .thenExecute(()->{rings(f,ahead);away(f,ahead,-27.5,1,-24.5,180);var own=f.own(ahead,P);own.putLong("RunAt",own.getLong("RunAt")-6L*WinchesterHouse.STRIKE_EVERY);save(f,ahead,own);})
            .thenWaitUntil(()->h.assertTrue(f.own(ahead,P).getInt("Strikes")>=7,"six or seven strokes have sounded"))
            .thenExecute(()->late[0]=f.player("winchester_behind",P)).thenIdle(15)
            .thenExecute(()->{h.assertTrue(!struck(f,late[0]),"in the hall they are in no night yet");said(late[0]);away(f,late[0],-27.5,1,-21.5,180);})
            .thenWaitUntil(()->h.assertTrue(struck(f,late[0]),"on the stair behind the brass thirteen the clock strikes for them too"))
            .thenExecute(()->{NativeTestPlayers.flush(late[0]);long chimes=NativeTestPlayers.sounds(late[0]).stream().filter(s->s.getSound().value()==LiteraryRegistry.WINCHESTER_CHIME.get()).count();
                h.assertTrue(f.own(late[0],P).getLong("RunAt")==f.own(ahead,P).getLong("RunAt")&&chimes<=1,"it is the same night, from the stroke it has come to: "+chimes);
                away(f,ahead,22.5,7,-66.5,180);away(f,late[0],20.5,7,-66.5,180);})
            .thenWaitUntil(()->h.assertTrue(f.own(ahead,P).getBoolean("Ready")&&f.own(late[0],P).getBoolean("Ready"),"and the last room is theirs as well"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="winchester_after") public static void afterDone(ServerLevel l){close();}

    /** It had been said of everybody that they had climbed the stair before the reader, or were still on the lower flights: also of whoever stood beside them at the desk. */
    @GameTest(template="empty",batch="winchester_last_room",timeoutTicks=2400)
    public static void theAccountKnowsWhoWasInTheLastRoom(GameTestHelper h){
        var f=fixture(h);var first=f.player("winchester_first",P);var second=f.player("winchester_second",P);var below=f.player("winchester_below",P);
        h.startSequence()
            .thenExecute(()->{rings(f,first);f.at(second,P,.5,0,-14.5);f.at(below,P,.5,0,-6.5);away(f,first,22.5,7,-66.5,180);})
            .thenWaitUntil(()->h.assertTrue(f.own(first,P).getBoolean("Ready"),"the first of them is in the last room"))
            .thenExecute(()->away(f,second,20.5,7,-66.5,180))
            .thenWaitUntil(()->h.assertTrue(f.own(second,P).getBoolean("Ready"),"and so is the second"))
            .thenExecute(()->{var company=SharedVignettes.together(P);var not=below.getGameProfile().getName();
                for(var p:List.of(first,second)){var with=(p==first?second:first).getGameProfile().getName();String outcome=f.own(p,P).getString("Outcome");
                    for(boolean before:new boolean[]{true,false}){var line=company.coda(f.data(),p.getUUID(),outcome,before?List.of(with):List.of(),before?List.of(not):List.of(with,not));
                        h.assertTrue(line.contains(with+" was in the last room with me")&&!line.contains("before me"),"whoever was in the last room with them: "+line);
                        h.assertTrue(line.contains(not+" was still")&&!line.contains(not+" was in the last room"),"and whoever was not: "+line);}}})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="winchester_last_room") public static void lastRoomDone(ServerLevel l){close();}

    /**
     * The last ledger answers the one in the hall, and sends whoever has not read that one down for it. The boards had been taken up behind them, the bell was quiet, and there was no way up
     * again: not then, and not on any later visit.
     */
    @GameTest(template="empty",batch="winchester_back_up",timeoutTicks=2400)
    public static void whoeverHasToGoDownForTheFirstLedgerCanComeUpAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("winchester_unread",P);var b=f.base(P);
        h.startSequence()
            .thenExecute(()->{rings(f,p);away(f,p,22.5,7,-66.5,180);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready")&&!f.own(p,P).getBoolean("Read_Source"),"in the last room before the thirteenth stroke, with the ledger in the hall unread"))
            .thenExecute(()->away(f,p,-19.5,0,-14.5,0))
            .thenWaitUntil(()->h.assertTrue(built(f,WinchesterHouse.Stage.DOOR13),"down for the first ledger: the wall behind the brass thirteen is open to them again"))
            .thenExecute(()->{said(p);f.click(p,P,WinchesterHouse.TABLE);var bell=said(p);h.assertTrue(!struck(f,p)&&!bell.contains("The plans are done"),"no clock strikes for it, and the bell does not say that they are done: "+bell);
                away(f,p,-15.5,WinchesterHouse.laneFloor(6),-25.5,0);})
            .thenWaitUntil(()->h.assertTrue(built(f,WinchesterHouse.Stage.HATCH),"the hatch is cut over the stair"))
            .thenExecute(()->{var nothing=b.offset(WinchesterHouse.NOTHING_DOOR);f.in.setBlock(nothing,f.in.getBlockState(nothing).setValue(DoorBlock.OPEN,true),2);away(f,p,12.5,7,-25.5,90);})
            .thenWaitUntil(()->h.assertTrue(built(f,WinchesterHouse.Stage.BOARDS1),"boards are laid from the door that opens on nothing"))
            .thenExecute(()->away(f,p,20.5,7,-25.5,90))
            .thenWaitUntil(()->h.assertTrue(built(f,WinchesterHouse.Stage.BOARDS2),"and on"))
            .thenExecute(()->away(f,p,22.5,7,-37.5,0))
            .thenWaitUntil(()->h.assertTrue(built(f,WinchesterHouse.Stage.BOARDS3),"to the last room's door"))
            .thenExecute(()->h.assertTrue(!struck(f,p)&&f.own(p,P).getInt("Walled")==0&&f.own(p,P).getInt("Nights")==1,"and nobody has walled them in for it"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="winchester_back_up") public static void backUpDone(ServerLevel l){close();}

    /** Whoever is done with the house and has come down the stair with the last of their friends gone from it is let out behind the brass thirteen. */
    @GameTest(template="empty",batch="winchester_shut_in",timeoutTicks=2400)
    public static void nobodyIsShutInOnTheStair(GameTestHelper h){
        var f=fixture(h);var done=f.player("winchester_done",P);
        h.startSequence()
            .thenExecute(()->{var own=f.own(done,P);own.putBoolean("Ready",true);own.putBoolean("Completed",true);save(f,done,own);away(f,done,-21.5,WinchesterHouse.laneFloor(3),-25.5,180);})
            .thenWaitUntil(()->h.assertTrue(built(f,WinchesterHouse.Stage.DOOR13),"the wall behind the brass thirteen opens for whoever is on the stair"))
            .thenExecute(()->away(f,done,-19.5,0,-14.5,0))
            .thenWaitUntil(()->h.assertTrue(!built(f,WinchesterHouse.Stage.DOOR13),"and stands there again when they are out"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="winchester_shut_in") public static void shutInDone(ServerLevel l){close();}

    /**
     * 0.4.850: from the bell to the last room before the thirteenth stroke, by a body that has to fit ({@link Afoot}), upright all the way (docs/HATCHES_0_4_850.md). The cases that play this night set their reader down
     * beyond each piece of the way as it was built, and none had ever gone it.
     */
    @GameTest(template="empty",batch="winchester_way_up",timeoutTicks=6000)
    public static void theWayUpIsWalkedUprightBeforeTheThirteenthStroke(GameTestHelper h){
        var f=fixture(h);var p=f.player("winchester_walks",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->{f.at(p,P,.5,0,-50.5);rings(f,p);h.assertTrue(struck(f,p),"the clock has begun to strike");});
        seq=up(h,f,p,seq,"to the door with the brass thirteen",-27.5,0,-15.5,WinchesterHouse.Stage.DOOR13,null);
        seq=up(h,f,p,seq,"in by it and up the seven flights",-15.5,3.5,-29.5,WinchesterHouse.Stage.HATCH,null);
        seq=up(h,f,p,seq,"up through the ceiling, and over the joists to the door that opens on nothing",12.5,7,-25.5,WinchesterHouse.Stage.BOARDS1,()->{
            var door=b.offset(WinchesterHouse.NOTHING_DOOR);f.in.setBlock(door,f.in.getBlockState(door).setValue(DoorBlock.OPEN,true),2);});
        seq=up(h,f,p,seq,"out on the first boards",20.5,7,-25.5,WinchesterHouse.Stage.BOARDS2,null);
        seq=up(h,f,p,seq,"along the court",22.5,7,-37.5,WinchesterHouse.Stage.BOARDS3,null);
        Afoot.walk(h,seq,"to the last room",()->new Afoot(p,b).find(22.5,7,-61.5))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready"),"the last room is theirs"))
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("Walled")==0&&f.own(p,P).getInt("Strikes")<WinchesterHouse.STRIKES,"before the thirteenth stroke: "+f.own(p,P).getInt("Strikes")))
            .thenIdle(1).thenSucceed();
    }
    /** Walks there, and turns around until the carpenters have built what comes next: they do it where nobody is looking. */
    private static GameTestSequence up(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p,GameTestSequence seq,String what,double x,double y,double z,WinchesterHouse.Stage next,Runnable there){
        return Afoot.walk(h,seq,what,()->new Afoot(p,f.base(P)).find(x,y,z))
            .thenExecute(()->{if(there!=null)there.run();p.setYRot(p.getYRot()+180);p.setYHeadRot(p.getYRot());p.setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(built(f,next),"the carpenters have done their part: "+next));
    }
    @AfterBatch(batch="winchester_way_up") public static void wayUpDone(ServerLevel l){close();}
    /** 0.4.854: the carpenters take the boards over the court up again behind whoever has gone across, and the string that reader had laid on them stayed in the air, seven blocks over the court, where nobody can take it down. */
    @GameTest(template="empty",batch="winchester_string",timeoutTicks=2400)
    public static void noStringHangsOverTheCourtOnceTheBoardsAreGone(GameTestHelper h){
        var f=fixture(h);var p=f.player("winchester_string",P);var b=f.base(P);var l=f.in;
        java.util.function.IntSupplier strung=()->{int n=0;for(var at:BlockPos.betweenClosed(b.offset(22,7,-58),b.offset(23,7,-28)))if(l.getBlockState(at).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.TRAIL_LINE.get()))n++;return n;};
        h.startSequence()
            .thenExecute(()->{rings(f,p);for(var s:List.of(WinchesterHouse.Stage.BOARDS1,WinchesterHouse.Stage.BOARDS2,WinchesterHouse.Stage.BOARDS3))WinchesterHouse.build(l,b,s);
                p.getInventory().add(new net.minecraft.world.item.ItemStack(LabyrinthRegistry.TRAIL_SPOOL.get()));away(f,p,22.5,7,-41.5,180);NavigationAids.toggle(p);})
            .thenExecuteFor(90,()->Leap.keys(p,180,p.getZ()>b.getZ()-57.5,false))
            .thenExecute(()->{h.assertTrue(strung.getAsInt()>=14&&built(f,WinchesterHouse.Stage.BOARDS3),"their string lies along the boards: "+strung.getAsInt());NavigationAids.toggle(p);away(f,p,22.5,7,-63.5,180);})
            .thenWaitUntil(()->{Leap.keys(p,180,false,false);h.assertTrue(!built(f,WinchesterHouse.Stage.BOARDS2)&&!built(f,WinchesterHouse.Stage.BOARDS3),"behind them the boards are taken up again");})
            .thenExecuteFor(25,()->Leap.keys(p,180,false,false))
            .thenExecute(()->h.assertTrue(strung.getAsInt()==0,"pieces of string in the air over the court: "+strung.getAsInt())).thenSucceed();
    }
    @AfterBatch(batch="winchester_string") public static void noStringHangsOverTheCourtOnceTheBoardsAreGoneDone(ServerLevel l){close();}
}
