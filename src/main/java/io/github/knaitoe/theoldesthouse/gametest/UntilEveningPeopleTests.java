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
 * say, and the passenger who walks out down the cut on day 2.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningPeopleTests {
    private UntilEveningPeopleTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_people_faces") public static void faces(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_turned_away") public static void turnedAway(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_back_to_the_cut") public static void backToTheCut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_new_ride") public static void newRide(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_ride") public static void ride(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_day_one") public static void dayOne(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_doubled") public static void doubled(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_let_go") public static void letGo(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_watched") public static void watched(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_go_in") public static void goIn(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_doors_wait") public static void doorsWait(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_left_aboard") public static void leftAboard(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_words") public static void words(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_rudd") public static void rudd(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_ada") public static void ada(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_room") public static void room(ServerLevel l){LiteraryActor.SAID.remove(ROOM_HEARD);UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_driver") public static void driver(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_walker") public static void walker(ServerLevel l){if(walking!=null){walking.close();walking=null;}UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_leaves_wait") public static void leavesWait(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_day_two") public static void dayTwo(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_kept") public static void kept(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_all_days") public static void allDays(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_gil_remembers") public static void gilRemembers(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_people_not_theirs") public static void notTheirs(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();UntilEveningTests.close();}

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
    /** Every reader stepped down and set just inside the bay doors, side by side, facing the doors' backs, and the doors down. */
    static GameTestSequence insideAll(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningTests.atBay(h,f,c,prefix)
            .thenExecute(()->{for(var p:c)UntilEveningTests.stepDown(f,p);})
            .thenWaitUntil(()->{for(var p:c)h.assertTrue(UntilEvening.locked(p),"stepped down: "+p.getGameProfile().getName());})
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;var b=f.base(P);for(int i=0;i<c.length;i++)c[i].teleportTo(l,b.getX()+in.getX()+.5+i,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);});
    }
    /** The reader goes up to {@code who} and speaks to them, as a click would. */
    static LiteraryActor talkTo(LiteraryTests.Fixture f,ServerPlayer p,int who){
        var l=f.level(P);var a=LowryPeople.find(l,f.base(P),who);
        p.teleportTo(l,a.getX()+(a.getX()-f.base(P).getX()<0?1:-1),a.getY(),a.getZ(),java.util.Set.of(),0,0);LiteraryVignettes.talk(p,a);return a;
    }
    static int candy(ServerPlayer p){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.CANDY.get())&&LowryThings.lent(inv.getItem(i)))n+=inv.getItem(i).getCount();return n;}
    /** Every line of the room's talk said aloud, counted, for the room test. */
    static final java.util.Map<String,Integer> ROOM_SAID=new java.util.concurrent.ConcurrentHashMap<>();
    static final java.util.function.BiConsumer<LiteraryActor,String> ROOM_HEARD=(a,t)->{if(LowryPeople.is(a))ROOM_SAID.merge(t,1,Integer::sum);};
    static boolean journal(ServerPlayer p,String text,String where){
        var all=TalkHistory.conversations(p.server,p.getUUID());
        for(int i=0;i<all.size();i++){var t=all.getCompound(i);if(!t.getString("Where").equals(where))continue;var lines=t.getList("Lines",net.minecraft.nbt.Tag.TAG_COMPOUND);
            for(int k=0;k<lines.size();k++)if(lines.getCompound(k).getString("T").equals(text))return true;}
        return false;
    }

    /** Puts a reader stepped down into the waiting room, facing the bay doors' backs, and waits for the doors to come down. */
    static GameTestSequence inside(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningTests.atBay(h,f,c,prefix)
            .thenExecute(()->UntilEveningTests.stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;var b=f.base(P);c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);});
    }

    /**
     * 0.4.786 (owner: "two npcs positioned oddly in whitefall vignette", "more oddly seated npcs"): a chair row's seats are each narrower
     * than a body, so nobody sits in the seat beside another. On the ride in and on each day of the stay, morning and evening, everyone
     * is at least nine tenths of a block from everyone else.
     */
    @GameTest(template="empty",batch="until_evening_people_apart",timeoutTicks=200)
    public static void nobodySitsInsideAnother(GameTestHelper h){
        var states=new java.util.ArrayList<LowryPeople.State>();
        states.add(new LowryPeople.State(LowryRide.Leg.TO_KIOSK,false,0,false,false,0L,false,0L,0,LowryPeople.ALL_WELL,0L,0L,0L,0L,0));
        // 0.4.792: Lonnie across the aisle from Odile, then over the boy with Benny up, on the road and at the kiosk; and off on the lot.
        for(int lonnie:new int[]{LowryLonnie.UP|(-1+2)<<4|6<<8,LowryLonnie.BOY})for(var leg:new LowryRide.Leg[]{LowryRide.Leg.TO_KIOSK,LowryRide.Leg.AT_KIOSK})
            states.add(new LowryPeople.State(leg,false,0,false,false,0L,false,0L,0,LowryPeople.ALL_WELL,0L,0L,0L,0L,lonnie));
        states.add(new LowryPeople.State(LowryRide.Leg.AT_KIOSK,false,0,false,false,0L,false,0L,0,LowryPeople.ALL_WELL,0L,0L,0L,0L,LowryLonnie.OFF));
        for(int day=0;day<=UntilEvening.LAST;day++)for(boolean evening:new boolean[]{false,true})for(boolean walked:new boolean[]{false,true})
            states.add(new LowryPeople.State(LowryRide.Leg.AT_BAY,true,day,walked,evening,0L,false,0L,0,LowryPeople.ALL_WELL,0L,0L,0L,0L,0));
        for(var s:states)for(int a=0;a<LowryPeople.CAST;a++)for(int b=a+1;b<LowryPeople.CAST;b++){
            var sa=LowryPeople.spot(s,a);var sb=LowryPeople.spot(s,b);if(sa==null||sb==null)continue;
            double dx=sa.at().x-sb.at().x,dz=sa.at().z-sb.at().z,apart=Math.sqrt(dx*dx+dz*dz);
            h.assertTrue(apart>=.9,"on "+s+", "+LowryTexts.NAMES[a]+" ("+a+") and "+LowryTexts.NAMES[b]+" ("+b+") are "+String.format("%.2f",apart)+" apart at "+sa.at()+" and "+sb.at());
        }
        h.succeed();
    }
    /** 0.4.826: from day 2 the chairs each of the first five readers wakes across, the head's and the body's, are nobody else's. */
    @GameTest(template="empty",batch="until_evening_people_own_chairs",timeoutTicks=200)
    public static void theReadersChairsAreTheirs(GameTestHelper h){
        for(int day=1;day<=UntilEvening.LAST;day++)for(boolean evening:new boolean[]{false,true}){
            var s=new LowryPeople.State(LowryRide.Leg.AT_BAY,true,day,true,evening,0L,false,0L,0,LowryPeople.ALL_WELL,0L,0L,0L,0L,0);
            for(int who=0;who<LowryPeople.CAST;who++){
                var spot=LowryPeople.spot(s,who);if(spot==null)continue;var at=BlockPos.containing(spot.at());
                for(int i=0;i<5;i++)for(int k=0;k<2;k++)
                    h.assertFalse(at.getX()==UntilEvening.OWN[i][0]&&at.getZ()==UntilEvening.OWN[i][1]+k,"reader "+(i+1)+"'s own chair on day "+UntilEvening.BOARD[day]+" is "+LowryTexts.NAMES[who]+"'s: "+at);
            }
        }
        h.succeed();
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

    /** Review Focus 3: the bay doors do not wait for ever on a busmate a reader keeps watching. After a while they come down with Walt still
     * aboard; once nobody watches his seat he is in it, and B is empty. */
    @GameTest(template="empty",batch="until_evening_people_left_aboard",timeoutTicks=4000)
    public static void aBusmateLeftAboardGoesInBehindTheDoors(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.atBay(h,f,c,"left")
            .thenExecute(()->UntilEveningTests.stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var b=f.base(P);var a=LowryPeople.find(l,b,LowryPeople.WALT);var o=b.offset(LowrySite.B);
                a.moveTo(o.getX()-1.5,o.getY(),o.getZ()-4.5,180,0);
                var in=LowrySite.INSIDE_BAY_DOOR;c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),180,0);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"the bay doors come down after a while: "+d);})
            .thenExecute(()->{h.assertTrue(in(f,LowryPeople.WALT,LowrySite.B),"with Walt still aboard, watched");
                var b=f.base(P);var in=LowrySite.INSIDE_BAY_DOOR;c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.WALT)&&!in(f,LowryPeople.WALT,LowrySite.B),"Walt goes in once nobody watches"))
            .thenExecute(()->h.assertFalse(LowryPeople.aboard(l,f.base(P),LowrySite.B),"nobody is left in B"))
            .thenSucceed();
    }

    /** Day 2 with nobody looking: everyone sits by their own bus's wall, the driver has gone, and the board shows the second day. */
    @GameTest(template="empty",batch="until_evening_people_day_two",timeoutTicks=4000)
    public static void dayTwoTheCampsForm(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"camps")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),1);h.assertTrue(UntilEvening.day(f.base(P))==1&&state(f).day()==1,"day 2");})
            .thenWaitUntil(()->{for(int who=0;who<LowryPeople.CAST;who++){
                    if(who==LowryPeople.DRIVER||who==LowryPeople.LONNIE){h.assertTrue(count(f,who)==0,"the driver and Lonnie are gone: "+who);continue;}
                    h.assertTrue(placed(f,who),"at their day-2 seat: "+who);}})
            .thenExecute(()->{var s=l.getBlockState(f.base(P).offset(LowrySite.BOARD_DAY));
                h.assertTrue(LowryBlock.is(s,LowryBlock.Kind.BOARD_DAY_A)&&LowryBlock.stage(s)==1,"the board shows the second day: "+s);
                for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++)h.assertTrue(LowryPeople.spot(state(f),who).at().x<-11,"the Ashby people by the west wall: "+who);})
            .thenSucceed();
    }

    /** Review Focus 4: a stay whose bay doors are down is kept for its party. With its only reader gone a while, the copy is let go from
     * memory but not reset: the saved stay keeps its day and its doors, and the reader who comes back is put in the waiting room on the
     * same day with the same people where that day has them. */
    @GameTest(template="empty",batch="until_evening_people_kept",timeoutTicks=4000)
    public static void aStayIsKeptWhenEveryoneLeaves(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var name=new String[1];var id=new java.util.UUID[1];var out=new long[1];
        inside(h,f,c,"kept")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),1))
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.RUDD)&&placed(f,LowryPeople.ADA),"day 2 has its people"))
            .thenExecute(()->{name[0]=c[0].getGameProfile().getName();id[0]=c[0].getUUID();f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);out[0]=h.getTick();})
            .thenWaitUntil(()->h.assertFalse(UntilEvening.running(f.base(P)),"let go from memory, nobody in it"))
            .thenExecute(()->{
                h.assertTrue(h.getTick()-out[0]>=150,"not at once");
                var saved=f.data().state("until_evening_ride").getCompound(Long.toString(f.base(P).asLong()));
                h.assertTrue(saved.getInt("Day")==1&&saved.getBoolean("BayDown"),"the saved stay keeps its day and its doors: "+saved);
                h.assertTrue(UntilEvening.places(l.getServer(),f.base(P)).contains(id[0])&&!UntilEvening.places(f.base(P)).contains(id[0]),"and the copy keeps the reader's place");
                var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"the bay doors are still down: "+d);
                var again=NativeTestPlayers.survival(h,name[0],id[0]);f.players.add(again);f.arrive(again,P);c[0]=again;})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(UntilEvening.running(b)&&UntilEvening.day(b)==1,"the same stay, on day 2: "+UntilEvening.day(b));
                h.assertTrue(LowrySite.WAITING_ROOM.move(Vec3.atLowerCornerOf(b)).contains(c[0].position()),"back in the waiting room: "+c[0].position().subtract(Vec3.atLowerCornerOf(b)));
                h.assertTrue(UntilEvening.locked(c[0]),"still held");
                for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"the bay doors are still down: "+d);
                for(int who=0;who<LowryPeople.CAST;who++)if(who!=LowryPeople.DRIVER&&who!=LowryPeople.LONNIE)h.assertTrue(placed(f,who),"where day 2 has them: "+who);
                h.assertTrue(count(f,-1)==LowryPeople.CAST-2,"and nobody more: "+count(f,-1));})
            .thenSucceed();
    }

    /** Review Focus 4: a copy whose stay has begun is never handed to another party, even with all of its own party away: to anyone else
     * it is full, and a reader from outside is given another copy (here, with no more to be had, none). */
    @GameTest(template="empty",batch="until_evening_people_not_theirs",timeoutTicks=4000)
    public static void aKeptStayIsNotAnotherPartys(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var server=l.getServer();var other=new ServerPlayer[1];
        inside(h,f,c,"theirs")
            .thenExecute(()->{
                h.assertTrue(f.base(P).equals(SceneInstances.base(server,P,0)),"the fixture's copy is the first");
                SceneInstances.fixtureCap(0);
                other[0]=NativeTestPlayers.survival(h,"until_evening_outsider");f.players.add(other[0]);
                other[0].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);other[0].setNoGravity(true);
                f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);})
            .thenIdle(5)
            .thenExecute(()->{
                h.assertTrue(SceneInstances.held(server,P,0,other[0].getUUID())>=UntilEvening.MAX_PARTY,"full to anyone outside the party: "+SceneInstances.held(server,P,0,other[0].getUUID()));
                var e=SceneInstances.enter(other[0],P);h.assertTrue(e.copy()!=0,"the outsider is not sent into it: "+e);})
            .thenSucceed();
    }

    /** Each named person has their own words on day 1 and on day 2, said to the reader who goes to them, and one of the crowd says one of
     * the crowd's. */
    @GameTest(template="empty",batch="until_evening_people_words",timeoutTicks=4000)
    public static void eachOfThemHasTheirOwnWords(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"words")
            .thenWaitUntil(()->{for(int who=LowryPeople.WALT;who<=LowryPeople.ADA;who++)h.assertTrue(LowryPeople.find(l,f.base(P),who)!=null,"there: "+who);})
            .thenExecute(()->{
                // 0.4.796: each from their own pools (LowryWords), the arrival's opener first.
                for(int who=LowryPeople.WALT;who<=LowryPeople.ADA;who++){var a=talkTo(f,c[0],who);var line=word(who,0);
                    h.assertTrue(!line.isEmpty()&&a.saidWithin(line,5),"day 1, "+LowryTexts.NAMES[who]+": "+line);}
                var a=talkTo(f,c[0],LowryPeople.CORLISS_A);h.assertTrue(a.saidWithin(LowryTexts.crowd(0,LowryPeople.CORLISS_A,0),5),"one of the crowd");
                a=talkTo(f,c[0],LowryPeople.WALT);h.assertTrue(a.saidWithin(word(LowryPeople.WALT,1),5),"Walt's second line the second time: "+a.lastSaid());
                UntilEvening.toDay(l,f.base(P),1);
                for(int who=LowryPeople.WALT;who<=LowryPeople.ADA;who++){if(who==LowryPeople.RUDD||who==LowryPeople.ADA)continue;
                    // 0.4.775: Sumner Falls's three first offer their trade (LowryTrade); their day's line comes the next time.
                    if(who==LowryPeople.GIL||who==LowryPeople.MARNIE||who==LowryPeople.LYLE){talkTo(f,c[0],who);Talk.close(c[0]);}
                    a=talkTo(f,c[0],who);var line=a.lastSaid();
                    h.assertTrue(theirs(who,line)&&!line.equals(word(who,0)),"day 2, "+LowryTexts.NAMES[who]+": "+line);}
            })
            .thenSucceed();
    }

    /** Review Focus 5: Rudd's bar on day 2 is each reader's own to take or leave. The first reader takes it and carries it, lent; the
     * second says no and has none; going back to him, the first hears his day's line and is not offered another. */
    @GameTest(template="empty",batch="until_evening_people_rudd",timeoutTicks=4000)
    public static void ruddOffersACandyBarOnDayTwo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        insideAll(h,f,c,"rudd")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),1);int before=candy(c[0]);
                var a=talkTo(f,c[0],LowryPeople.RUDD);
                h.assertTrue(a.saidWithin(LowryTexts.RUDD_OFFER,5),"he holds out a bar");
                h.assertTrue(Talk.replies(c[0]).equals(java.util.List.of(LowryTexts.TAKE_IT,LowryTexts.NO_THANKS)),"take it or leave it: "+Talk.replies(c[0]));
                h.assertTrue(Talk.choose(c[0],LowryTexts.TAKE_IT),"taken");
                h.assertTrue(candy(c[0])==before+1,"the first reader carries it, lent");
                h.assertTrue(f.own(c[0],P).getString("RuddDay2").equals("took"),"taken, for the first");
                h.assertTrue(a.saidWithin(LowryTexts.RUDD_TOOK,5),"and he says so");
                int theirs=candy(c[1]);talkTo(f,c[1],LowryPeople.RUDD);
                h.assertTrue(Talk.choose(c[1],LowryTexts.NO_THANKS),"refused");
                h.assertTrue(candy(c[1])==theirs&&f.own(c[1],P).getString("RuddDay2").equals("left"),"the second has none, and left it");
                a=talkTo(f,c[0],LowryPeople.RUDD);
                h.assertTrue(a.saidWithin(word(LowryPeople.RUDD,0),5),"the first, back again, hears his own line: "+a.lastSaid());
                h.assertTrue(candy(c[0])==before+1,"and is not given another");})
            .thenSucceed();
    }

    /** Ada warns a reader the first time they go to her on day 2: before the passenger has walked out, about the sack. Once only. */
    @GameTest(template="empty",batch="until_evening_people_ada",timeoutTicks=4000)
    public static void adaWarnsOnDayTwo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"ada")
            .thenExecute(()->{
                var a=talkTo(f,c[0],LowryPeople.ADA);h.assertTrue(a.saidWithin(word(LowryPeople.ADA,0),5),"day 1, no warning");
                UntilEvening.toDay(l,f.base(P),1);
                a=talkTo(f,c[0],LowryPeople.ADA);h.assertTrue(a.saidWithin(LowryTexts.ADA_SACK,5),"day 2, the warning");
                a=talkTo(f,c[0],LowryPeople.ADA);h.assertTrue(a.saidWithin(word(LowryPeople.ADA,1),5),"then her own line: "+a.lastSaid());})
            .thenSucceed();
    }

    /** Review Focus 5: the room talks among itself once for everyone, not once per reader: the day's first line is said once, by its
     * speaker, and kept in both readers' journals under Lowry Transfer, day 1. */
    @GameTest(template="empty",batch="until_evening_people_room",timeoutTicks=4000)
    public static void theRoomTalksOncePerLine(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var first=LowryTexts.room(0)[0];
        ROOM_SAID.clear();LiteraryActor.SAID.remove(ROOM_HEARD);LiteraryActor.SAID.add(ROOM_HEARD);
        insideAll(h,f,c,"room")
            .thenWaitUntil(()->h.assertTrue(ROOM_SAID.getOrDefault(first.text(),0)>=1,"the room's first line is said"))
            .thenIdle(60)
            .thenExecute(()->{
                h.assertTrue(ROOM_SAID.get(first.text())==1,"once: "+ROOM_SAID.get(first.text()));
                for(var p:c)h.assertTrue(journal(p,first.text(),"Lowry Transfer, day 1"),"in "+p.getGameProfile().getName()+"'s journal: "+TalkHistory.conversations(p.server,p.getUUID()));
                LiteraryActor.SAID.remove(ROOM_HEARD);})
            .thenSucceed();
    }

    /** The driver: at the wheel he asks a reader to sit; as K's door opens he calls the last stop; asleep at B's wheel he says nothing. */
    @GameTest(template="empty",batch="until_evening_people_driver",timeoutTicks=4000)
    public static void theDriverCallsTheLastStop(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"driver")
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.DRIVER),"at the wheel"))
            .thenExecute(()->{var a=talkTo(f,c[0],LowryPeople.DRIVER);h.assertTrue(a.saidWithin(LowryTexts.DRIVER_MOVING,5),"sit down, please");
                UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.frontOpen(l,f.base(P).offset(LowrySite.K)),"K's door opens"))
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.DRIVER);h.assertTrue(a.saidWithin(LowryTexts.DRIVER_CALL,40),"he calls the last stop");
                h.assertTrue(journal(c[0],LowryTexts.DRIVER_CALL,"the night coach to Lowry Transfer"),"kept in the journal, on the coach");
                a=talkTo(f,c[0],LowryPeople.DRIVER);h.assertTrue(a.saidWithin(LowryTexts.DRIVER_WAITING,5),"he waits for them");})
            .thenSucceed();
    }

    static CastConduct walking;
    /** On day 2, half a minute in, one of the Gannett bus stands up and walks out: up the aisle, through the front leaf, which opens for him
     * and shuts behind him, and down the cut and round its bend, where he is gone once nobody can see him. He is never back, the stay keeps
     * that he went, and Ada's warning is the one about the cut. He walks like anyone: no jump, no step through a wall. */
    @GameTest(template="empty",batch="until_evening_people_walker",timeoutTicks=6000)
    public static void somebodyWalksOutDownTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var passed=new boolean[1];var leafOpened=new boolean[1];
        inside(h,f,c,"cut")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),1);
                walking=new CastConduct(h,l,UntilEveningTests.box(f),()->java.util.List.of(c[0])).exempt(a->!LowryPeople.is(a)||LowryPeople.who(a)!=LowryPeople.WALKER);})
            .thenWaitUntil(()->h.assertTrue(placed(f,LowryPeople.WALKER),"he sits with the Gannett bus"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),600))
            .thenWaitUntil(()->{var b=f.base(P);var a=LowryPeople.find(l,b,LowryPeople.WALKER);
                leafOpened[0]|=LowryBlock.stage(l.getBlockState(b.offset(LowrySite.FRONT_LEAF)))==1;
                if(a!=null&&a.getZ()<b.getZ()-181)passed[0]=true;
                h.assertTrue(passed[0],"he goes out through the front leaf");})
            .thenWaitUntil(()->{var b=f.base(P);
                h.assertTrue(state(f).walked(),"he is gone down the cut");
                h.assertTrue(count(f,LowryPeople.WALKER)==0,"nobody of him is left");
                h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(LowrySite.FRONT_LEAF)))==0&&LowryBlock.stage(l.getBlockState(b.offset(LowrySite.FRONT_LEAF).west()))==0,"the leaves are shut behind him");})
            .thenIdle(60)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(leafOpened[0],"the leaf opened for him");
                h.assertTrue(count(f,LowryPeople.WALKER)==0,"and he is not brought back");
                var saved=f.data().state("until_evening_ride").getCompound(Long.toString(b.asLong()));
                h.assertTrue(saved.getBoolean("Walked"),"the stay keeps that he went: "+saved);
                var faults=walking.faults();walking.close();walking=null;
                h.assertTrue(faults.isEmpty(),"he walks like anyone: "+faults);
                var a=talkTo(f,c[0],LowryPeople.ADA);h.assertTrue(a.saidWithin(LowryTexts.ADA_GONE,5),"Ada's warning is about the cut");})
            .thenSucceed();
    }

    /** A reader who follows him out into the cut is not shut out: the leaves stay open while they are out there, after he has gone, and
     * shut once they are back inside. */
    @GameTest(template="empty",batch="until_evening_people_leaves_wait",timeoutTicks=6000)
    public static void theLeavesWaitForAReaderInTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"follow")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),1);UntilEvening.skip(l,f.base(P),600);})
            .thenWaitUntil(()->h.assertTrue(LowryBlock.stage(l.getBlockState(f.base(P).offset(LowrySite.FRONT_LEAF)))==1,"the leaf opens for the walker"))
            .thenExecute(()->{var b=f.base(P);c[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-183.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(state(f).walked(),"the walker has gone"))
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(LowrySite.FRONT_LEAF)))==1,"the leaves wait for the reader out in the cut");
                c[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-175.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(LowryBlock.stage(l.getBlockState(f.base(P).offset(LowrySite.FRONT_LEAF)))==0,"and shut once they are back in"))
            .thenSucceed();
    }

    /** A reader who comes back to their old copy after it was given to another party, whose stay there has begun, is turned away: not put
     * on the roll, not put aboard, and the stay is left as it was. */
    @GameTest(template="empty",batch="until_evening_people_turned_away",timeoutTicks=4000)
    public static void aReaderComingBackToAnotherPartysStayIsTurnedAway(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var other=new ServerPlayer[1];
        inside(h,f,c,"turned")
            .thenExecute(()->{
                var b=f.base(P);UntilEvening.toDay(l,b,1);
                other[0]=NativeTestPlayers.survival(h,"until_evening_comer");f.players.add(other[0]);
                var at=other[0].position();
                UntilEvening.arrive(other[0],b,new net.minecraft.nbt.CompoundTag());
                h.assertFalse(UntilEvening.places(b).contains(other[0].getUUID()),"not put on the roll");
                h.assertTrue(UntilEvening.turnedAway(other[0].getUUID()),"turned away");
                h.assertTrue(other[0].position().distanceToSqr(at)<.01,"not put aboard: "+other[0].position());
                h.assertTrue(state(f).day()==1,"the stay keeps its day: "+state(f).day());
                for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"the bay doors stay down: "+d);
                h.assertTrue(UntilEvening.places(b).contains(c[0].getUUID()),"the party's reader is still on the roll");})
            .thenSucceed();
    }

    /** After the walker has gone, a reader who finds themselves out in the cut with the leaves shut (as after logging out there) has them
     * open again, and they shut once the reader is back in. */
    @GameTest(template="empty",batch="until_evening_people_back_to_the_cut",timeoutTicks=8000)
    public static void theLeavesOpenAgainForAReaderInTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"backcut")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),1);UntilEvening.skip(l,f.base(P),600);})
            .thenWaitUntil(()->h.assertTrue(LowryBlock.stage(l.getBlockState(f.base(P).offset(LowrySite.FRONT_LEAF)))==1,"the leaf opens for the walker"))
            .thenExecute(()->{var b=f.base(P);c[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-183.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(state(f).walked(),"the walker has gone"))
            .thenExecute(()->{var b=f.base(P);c[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-175.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(LowryBlock.stage(l.getBlockState(f.base(P).offset(LowrySite.FRONT_LEAF)))==0,"shut once the reader is back in"))
            .thenExecute(()->{var b=f.base(P);c[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-186.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(LowryBlock.stage(l.getBlockState(f.base(P).offset(LowrySite.FRONT_LEAF)))==1,"open again for the reader out in the cut"))
            .thenSucceed();
    }

    /** A new ride forgets what the reader heard and was offered on an old one, and the old one's day. */
    @GameTest(template="empty",batch="until_evening_people_new_ride",timeoutTicks=4000)
    public static void aNewRideForgetsTheOldTalk(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        inside(h,f,c,"newride")
            .thenExecute(()->{
                var own=new net.minecraft.nbt.CompoundTag();own.putLong("LowryRun",-7);own.putInt("Heard3D1",2);own.putInt("Heard12D0",1);
                own.putBoolean("RuddDay2",true);own.putBoolean("AdaDay2",true);own.putInt("LowryDay",5);own.putInt("Visit",3);
                UntilEvening.arrive(c[0],f.base(P),own);
                for(var k:new String[]{"Heard3D1","Heard12D0","RuddDay2","AdaDay2"})h.assertFalse(own.contains(k),"forgotten: "+k);
                // The old ride's day is forgotten; once the bay doors are down the reader is stamped with this stay's day (0.4.772).
                h.assertTrue(own.getInt("LowryDay")==state(f).day(),"the old day is forgotten: "+own.getInt("LowryDay"));
                h.assertTrue(own.getInt("Visit")==3,"what is not the ride's is kept");})
            .thenSucceed();
    }

    /** 0.4.796: the {@code n}th arrival line of one of the named (LowryWords). */
    static String word(int who,int n){return UntilEveningWordsTests.nth(LowryWords.pool(who,LowryWords.Stretch.ARRIVAL,"general"),n);}
    /** 0.4.796: whether a line is one of a named person's arrival lines. */
    static boolean theirs(int who,String line){
        if(line.isEmpty())return false;
        for(var k:LowryWords.POOLS)for(var x:LowryWords.pool(who,LowryWords.Stretch.ARRIVAL,k))if(LowryWords.text(x).equals(line))return true;
        return false;
    }
    /** 0.4.776: every one of the thirteen named has words of their own from day 4 on (0.4.796: their pools, UntilEveningWordsTests); the
     * room has four to six lines a day of its old talk; and Gil's two sets differ. */
    @GameTest(template="empty",batch="until_evening_people_all_days")
    public static void everyDayHasItsOwnWords(GameTestHelper h){
        h.assertTrue(LowryTexts.DAYS==7,"seven days of words: "+LowryTexts.DAYS);
        for(int who=0;who<=LowryPeople.ADA;who++)for(var st:new LowryWords.Stretch[]{LowryWords.Stretch.COUNTING,LowryWords.Stretch.HUNGER,LowryWords.Stretch.END})
            h.assertTrue(LowryWords.pool(who,st,"general").length>=2,LowryTexts.NAMES[who]+" has words in "+st.key);
        for(int day=2;day<=6;day++){var room=LowryTexts.room(day);h.assertTrue(room.length>=4&&room.length<=6,"the room's talk on day index "+day+": "+room.length);}
        for(var st:new LowryWords.Stretch[]{LowryWords.Stretch.COUNTING,LowryWords.Stretch.HUNGER,LowryWords.Stretch.END}){
            var hurt=java.util.List.of(LowryWords.pool(LowryPeople.GIL,st,"general"));
            for(var t:LowryWords.pool(LowryPeople.GIL,st,"stopped"))h.assertFalse(hurt.contains(t),"Gil's two sets differ in "+st.key+": "+t);
        }
        h.succeed();
    }

    /** 0.4.776: from day 7, Gil's lines go by how he came out of the beating: stopped by a reader, or beaten. */
    @GameTest(template="empty",batch="until_evening_people_gil_remembers",timeoutTicks=4000)
    public static void gilRemembers(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        inside(h,f,c,"gilremembers")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),3);LowryPeople.settle(l,f.base(P),UntilEvening.people(f.base(P)));})
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);UntilEveningTradeTests.emptyHand(p);
                LowryWatch.gilHurt(b,2);
                talkTo(f,p,LowryPeople.GIL);
                h.assertTrue(Talk.choose(p,LowryTexts.NOT_NOW),"the coat's offer put off: "+Talk.replies(p));
                var gil=talkTo(f,p,LowryPeople.GIL);
                var stopped=UntilEveningWordsTests.nth(LowryWords.pool(LowryPeople.GIL,LowryWords.Stretch.COUNTING,"stopped"),0);
                h.assertTrue(gil.saidWithin(stopped,40),"somebody stood up for him: "+gil.lastSaid());
                LowryWatch.gilHurt(b,1);
                gil=talkTo(f,p,LowryPeople.GIL);
                var hurt=UntilEveningWordsTests.nth(LowryWords.pool(LowryPeople.GIL,LowryWords.Stretch.COUNTING,"general"),0);
                h.assertTrue(gil.saidWithin(hurt,40),"his ribs: "+gil.lastSaid());})
            .thenSucceed();
    }
}
