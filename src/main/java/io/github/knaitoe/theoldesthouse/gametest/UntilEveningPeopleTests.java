package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.771, Until Evening, part 2 (docs/UNTIL_EVENING_0_4_771.md): the people of Lowry Transfer, where they are by leg and day, what they
 * say, and the man who walks out down the cut on day 2.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningPeopleTests {
    private UntilEveningPeopleTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_people_faces") public static void faces(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_ride") public static void ride(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_day_one") public static void dayOne(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_doubled") public static void doubled(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_let_go") public static void letGo(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_watched") public static void watched(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_go_in") public static void goIn(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_doors_wait") public static void doorsWait(ServerLevel l){UntilEveningTests.close();}

    static LowryPeople.State state(LiteraryTests.Fixture f){return UntilEvening.people(f.base(P));}
    /** Whether {@code who} is at their spot in the copy's present state, seated where it is a seat. */
    static boolean placed(LiteraryTests.Fixture f,int who){
        var l=f.level(P);var b=f.base(P);var a=LowryPeople.find(l,b,who);var s=state(f);if(a==null||s==null)return false;
        var spot=LowryPeople.spot(s,who);if(spot==null)return false;
        return a.position().distanceToSqr(spot.at().add(b.getX(),b.getY(),b.getZ()))<.04;
    }
    static boolean in(LiteraryTests.Fixture f,int who,BlockPos coach){var a=LowryPeople.find(f.level(P),f.base(P),who);return a!=null&&LowryCoach.aboard(f.base(P).offset(coach),a.position());}
    static boolean terminal(int who){return LowryPeople.camp(who)!=LowryPeople.Camp.ASHBY&&LowryPeople.camp(who)!=LowryPeople.Camp.NONE;}
    static long count(LiteraryTests.Fixture f,int who){return f.level(P).getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(f.base(P),P),a->LowryPeople.is(a)&&(who<0||LowryPeople.who(a)==who)).size();}
    /** Puts a reader stepped down into the waiting room, facing the bay doors' backs, and waits for the doors to come down. */
    static GameTestSequence inside(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningTests.atBay(h,f,c,prefix)
            .thenExecute(()->UntilEveningTests.stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;var b=f.base(P);c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);});
    }

    /** Every one of Lowry's people has a painted sheet, and sits in a chair row at its seat's height facing the row's way, and in a coach
     * seat a pixel higher. */
    @GameTest(template="empty",batch="until_evening_people_faces",timeoutTicks=8000)
    public static void everyoneOfLowryHasAFaceAndASeat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var l=f.level(P);
        h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,UntilEveningTests.box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{
                var b=f.base(P);
                for(int who=0;who<LowryPeople.CAST;who++){
                    var skin=LowryPeople.skin(LowryPeople.FIRST+who);
                    h.assertTrue(UntilEveningPeopleTests.class.getResource("/assets/the_oldest_house/textures/entity/literary_"+skin+".png")!=null,"a sheet for "+skin);
                }
                h.assertTrue(LowryPeople.size(LowryPeople.FIRST+LowryPeople.DANIEL)<.7&&LowryPeople.size(LowryPeople.FIRST+LowryPeople.LYLE)<1,"the boy and the fifteen-year-old are smaller");
                var a=LiteraryRegistry.ACTOR.get().create(l);a.bind(P,null);a.appearance(LiteraryActor.STRANGER,LowryPeople.FIRST+LowryPeople.WALT);
                var chair=b.offset(-12,0,-165);a.moveTo(chair.getX()+.5,chair.getY(),chair.getZ()+.27,90,0);l.addFreshEntity(a);
                var seat=ActorSeat.of(a);
                h.assertTrue(seat!=null&&seat.seatHeight()==6&&seat.facing()==Direction.EAST,"a chair row seats them at six pixels facing its way: "+seat);
                var coach=b.offset(LowrySite.R).offset(-2,0,-5);a.moveTo(coach.getX()+.5,coach.getY(),coach.getZ()+.5,180,0);
                seat=ActorSeat.of(a);
                h.assertTrue(seat!=null&&seat.seatHeight()==7&&seat.facing()==Direction.NORTH,"a coach seat seats them at seven pixels facing the front: "+seat);
                a.discard();
            })
            .thenExecute(UntilEveningTests::close).thenSucceed();
    }

    /** The Ashby six ride with the reader, seated, with the driver at the wheel: in R on the road, in K at the kiosk, in R again and in B
     * in the bay. The clerk keeps the kiosk. */
    @GameTest(template="empty",batch="until_evening_people_ride",timeoutTicks=4000)
    public static void theBusmatesRideWithThem(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"bus")
            .thenWaitUntil(()->{for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++)h.assertTrue(in(f,who,LowrySite.R)&&placed(f,who),"aboard R: "+who);
                h.assertTrue(in(f,LowryPeople.DRIVER,LowrySite.R)&&placed(f,LowryPeople.DRIVER),"the driver at R's wheel");h.assertTrue(placed(f,LowryPeople.CLERK),"the clerk at the kiosk");})
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.WALT);h.assertTrue(ActorSeat.of(a)!=null,"seated");UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->{h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk");for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++)h.assertTrue(in(f,who,LowrySite.K),"aboard K: "+who);h.assertTrue(in(f,LowryPeople.DRIVER,LowrySite.K),"the driver in K");})
            .thenExecute(()->h.assertTrue(count(f,LowryPeople.WALT)==1,"one Walt"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS))
            .thenWaitUntil(()->{h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.TO_LOWRY,"on to Lowry");for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++)h.assertTrue(in(f,who,LowrySite.R),"aboard R again: "+who);})
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS))
            .thenWaitUntil(()->{h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_BAY,"in the bay");for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++)h.assertTrue(in(f,who,LowrySite.B)||state(f).off(),"aboard B: "+who);
                h.assertTrue(in(f,LowryPeople.DRIVER,LowrySite.B),"the driver in B");h.assertTrue(placed(f,LowryPeople.CLERK),"the clerk still at the kiosk");})
            .thenSucceed();
    }

    /** With the reader in the waiting room and nobody looking at the chairs, the other three coaches' people sit where day 1 has them. */
    @GameTest(template="empty",batch="until_evening_people_day_one",timeoutTicks=4000)
    public static void theRoomIsFullOnDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        inside(h,f,c,"room")
            .thenWaitUntil(()->{for(int who=0;who<LowryPeople.CAST;who++)if(terminal(who)){h.assertTrue(placed(f,who),"at their day-1 seat: "+who);h.assertTrue(ActorSeat.of(LowryPeople.find(f.level(P),f.base(P),who))!=null,"seated: "+who);}})
            .thenSucceed();
    }

    /** A second Rudd, as a restart or a reused copy could leave, is let go: one of each person. */
    @GameTest(template="empty",batch="until_evening_people_doubled",timeoutTicks=4000)
    public static void nobodyIsDoubled(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"twice")
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.RUDD),"Rudd is there"))
            .thenExecute(()->{var b=f.base(P);var spot=LowryPeople.spot(state(f),LowryPeople.RUDD);var at=spot.at().add(b.getX(),b.getY(),b.getZ());
                var a=LiteraryRegistry.ACTOR.get().create(l);a.bind(P,null);a.appearance(LiteraryActor.STRANGER,LowryPeople.FIRST+LowryPeople.RUDD);a.moveTo(at.x,at.y,at.z,0,0);l.addFreshEntity(a);
                h.assertTrue(count(f,LowryPeople.RUDD)==2,"two for a moment");})
            .thenIdle(30)
            .thenExecute(()->{h.assertTrue(count(f,LowryPeople.RUDD)==1,"one Rudd");for(int who=0;who<LowryPeople.CAST;who++)h.assertTrue(count(f,who)<=1,"no one doubled: "+who);})
            .thenSucceed();
    }

    /** A copy let go during the ride is let go with its people. */
    @GameTest(template="empty",batch="until_evening_people_let_go",timeoutTicks=4000)
    public static void aLetGoCopyHasNoPeople(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"gone")
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.WALT)&&placed(f,LowryPeople.ADA),"people in the copy"))
            .thenExecute(()->{UntilEvening.resetNow(l,f.base(P));h.assertTrue(count(f,-1)==0,"nobody of Lowry is left in the copy");})
            .thenSucceed();
    }

    /** Someone off their spot is not moved while a reader looks at them; once the reader looks away, they are back in their seat. */
    @GameTest(template="empty",batch="until_evening_people_watched",timeoutTicks=4000)
    public static void nobodyMovesWhileWatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var off=new Vec3[1];
        inside(h,f,c,"look")
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.ADA),"Ada is there"))
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ADA);var b=f.base(P);
                // Ada stood in the aisle in front of the reader, the reader looking straight at her.
                a.moveTo(b.getX()+4.5,b.getY(),b.getZ()-162.5,0,0);off[0]=a.position();
                c[0].teleportTo(l,b.getX()+4.5,b.getY(),b.getZ()-158.5,java.util.Set.of(),180,0);})
            .thenIdle(45)
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ADA);h.assertTrue(a!=null&&a.position().distanceToSqr(off[0])<.01,"not moved while watched");
                var b=f.base(P);c[0].teleportTo(l,b.getX()+4.5,b.getY(),b.getZ()-158.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.ADA),"back in her seat once nobody looks"))
            .thenSucceed();
    }

    /** Once B's door is open in the bay, the busmates go in to their day-1 seats while nobody is looking; the driver stays asleep at
     * B's wheel. */
    @GameTest(template="empty",batch="until_evening_people_go_in",timeoutTicks=4000)
    public static void theBusmatesGoInAtTheBay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.atBay(h,f,c,"off")
            .thenExecute(()->{var out=LowrySite.B.offset(LowryCoach.STEP_OUT);var b=f.base(P);c[0].teleportTo(l,b.getX()+out.getX()+.5,b.getY()+out.getY(),b.getZ()+out.getZ()+.5,java.util.Set.of(),180,0);})
            .thenWaitUntil(()->{for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++){h.assertTrue(placed(f,who)&&!in(f,who,LowrySite.B),"gone in to their seat: "+who);}})
            .thenExecute(()->{h.assertTrue(in(f,LowryPeople.DRIVER,LowrySite.B),"the driver still in B");
                var d=LowryPeople.find(l,f.base(P),LowryPeople.DRIVER);h.assertTrue(d.gesture()==LowryPeople.DOZE,"asleep at the wheel");})
            .thenSucceed();
    }

    /** The bay doors do not roll down on a busmate still aboard B: with the reader in the waiting room looking at the seat Walt is going
     * to, Walt cannot go in and the doors stay up; once the reader looks away he goes in and the doors come down. */
    @GameTest(template="empty",batch="until_evening_people_doors_wait",timeoutTicks=4000)
    public static void theBayDoorsWaitForTheBusmates(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.atBay(h,f,c,"wait")
            .thenExecute(()->UntilEveningTests.stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var b=f.base(P);var a=LowryPeople.find(l,b,LowryPeople.WALT);var o=b.offset(LowrySite.B);
                a.moveTo(o.getX()-1.5,o.getY(),o.getZ()-4.5,180,0);
                var in=LowrySite.INSIDE_BAY_DOOR;c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),180,0);})
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(in(f,LowryPeople.WALT,LowrySite.B),"Walt is still aboard");
                for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))!=1,"the bay doors wait: "+d);
                var in=LowrySite.INSIDE_BAY_DOOR;c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);})
            .thenExecute(()->h.assertTrue(!in(f,LowryPeople.WALT,LowrySite.B),"Walt went in before the doors came down"))
            .thenSucceed();
    }
}
