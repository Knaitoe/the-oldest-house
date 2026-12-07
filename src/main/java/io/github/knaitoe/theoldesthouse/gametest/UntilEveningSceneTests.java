package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.HashSet;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.789, Until Evening, the camp, part 2 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-2.md): how the camp is shown.
 * The poses and what is held in them; how each of the six sits by how they are; where a body lies; the scenes that carry and drag; blood.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningSceneTests {
    private UntilEveningSceneTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_scene_slat") public static void slat(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_across") public static void across(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_shiver") public static void shiver(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_eat") public static void eat(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_empty_lap") public static void emptyLap(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_washroom") public static void washroom(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_out") public static void out(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_cut") public static void cut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_every_body") public static void everyBody(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_lies_kept") public static void liesKept(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_carry") public static void carry(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_carry_out") public static void carryOut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_unwatched") public static void unwatched(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_two") public static void two(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_night") public static void night(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_forgotten") public static void forgotten(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_stuck") public static void stuck(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_doorway") public static void doorway(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_drag") public static void drag(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_back_night") public static void backNight(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_bearer_falls") public static void bearerFalls(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_adrift") public static void adrift(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_laid_out") public static void laidOut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_dead_see") public static void deadSee(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_blood") public static void blood(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_blood_dries") public static void bloodDries(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_scene_blood_cleared") public static void bloodCleared(ServerLevel l){UntilEveningTests.close();}
    /** The reader in the middle of the waiting room, looking west at the Ashby wall. */
    static void watching(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(P);p.teleportTo(f.level(P),b.getX()+2.5,b.getY(),b.getZ()-167.5,java.util.Set.of(),90,0);}
    /** The reader just inside the bay door, facing it, with the whole room at their back. */
    static void facingTheBayDoor(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(P);var in=LowrySite.INSIDE_BAY_DOOR;p.teleportTo(f.level(P),b.getX()+in.getX()+.5,b.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);}
    static net.minecraft.world.phys.Vec3 at(ServerLevel l,net.minecraft.core.BlockPos b,int who){var a=LowryPeople.find(l,b,who);return a==null?null:a.position().subtract(b.getX(),b.getY(),b.getZ());}
    static boolean leaves(ServerLevel l,net.minecraft.core.BlockPos b){return LowryBlock.stage(l.getBlockState(b.offset(LowrySite.FRONT_LEAF)))==1;}
    /** Day 7, the six in their seats, and Odile dead in hers. */
    static GameTestSequence aBody(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int... more){
        var l=f.level(P);
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);for(int w:more)LowryDeaths.fall(b,w,LowryDeaths.HUNGER);});
    }
    static final net.minecraft.world.level.levelgen.structure.BoundingBox BACK_ROOM=LowrySite.WASHROOMS.get(1);
    static boolean inBackRoom(net.minecraft.world.phys.Vec3 local){return BACK_ROOM.isInside(net.minecraft.core.BlockPos.containing(local));}
    /** One of the six dead where they sit, and the readers turned away from them. */
    static void dead(LiteraryTests.Fixture f,ServerPlayer p,int... who){
        var l=f.level(P);var b=f.base(P);
        for(int w:who){LowryDeaths.fall(b,w,LowryDeaths.HUNGER);var a=LowryPeople.find(l,b,w);if(a!=null)away(p,a);}
    }

    /** The reader turned to face away from one of Lowry's people, so that they can be moved unseen. */
    static void away(ServerPlayer p,LiteraryActor a){
        float yaw=(float)(Math.toDegrees(Math.atan2(p.getZ()-a.getZ(),p.getX()-a.getX()))-90);
        p.teleportTo(p.serverLevel(),p.getX(),p.getY(),p.getZ(),java.util.Set.of(),yaw,0);
    }
    /** The state as it would be with all of the six well and nobody eating. */
    static LowryPeople.State well(LowryPeople.State s){return new LowryPeople.State(s.leg(),s.off(),s.day(),s.walked(),s.evening(),s.gone(),s.doors(),s.bodies(),s.thin(),LowryPeople.ALL_WELL,0L,s.lies(),s.cut(),s.moved(),s.lonnie());}
    static int gesture(ServerLevel l,net.minecraft.core.BlockPos b,int who){var a=LowryPeople.find(l,b,who);return a==null?-1:a.gesture();}

    /** The camp's new poses are each their own gesture, none taken from those before, and the ones on the floor say so. */
    @GameTest(template="empty",batch="until_evening_scene_poses")
    public static void everyPoseIsItsOwn(GameTestHelper h){
        int[] poses={LowryPeople.EAT,LowryPeople.SHIVER,LowryPeople.ACROSS,LowryPeople.FLOOR,LowryPeople.BEAR_HEAD,LowryPeople.BEAR_FEET,LowryPeople.BORNE,
            LowryPeople.DRAG,LowryPeople.DRAGGED,LowryPeople.PIN,LowryPeople.PINNED,LowryPeople.SLAT,LowryPeople.KNEEL,LowryPeople.COOK,LowryPeople.CUT,
            LowryPeople.CRADLE,LowryPeople.REACH,LowryPeople.SLEEP,LowryPeople.BUNK};
        var seen=new HashSet<Integer>();
        for(int g:poses){h.assertTrue(g>LowryPeople.DEAD&&g<64,"a new gesture, in range: "+g);h.assertTrue(seen.add(g),"its own: "+g);}
        h.assertTrue(seen.size()==19,"nineteen");
        h.assertTrue(LowryPeople.offSeat(LowryPeople.SLEEP)&&!LowryPeople.offSeat(LowryPeople.BUNK),"asleep on the floor off the seat, across the seats on it");
        for(int g=0;g<64;g++)h.assertTrue(LowryPeople.asleep(g)==(g==LowryPeople.DOZE||g==LowryPeople.SLEEP||g==LowryPeople.BUNK),"asleep or not: "+g);
        h.assertTrue(LowryPeople.offSeat(LowryPeople.CRADLE)&&LowryPeople.offSeat(LowryPeople.REACH),"both off the seat");
        var floor=java.util.Set.of(LowryPeople.FLOOR,LowryPeople.DRAGGED,LowryPeople.PINNED,LowryPeople.CUT,LowryPeople.DOWN);
        for(int g=0;g<64;g++)h.assertTrue(LowryPeople.lying(g)==floor.contains(g),"on the floor or not: "+g);
        h.succeed();
    }
    /** Eating, the six hold what they eat: Daniel a candy bar, the rest crackers; striking, a slat; sitting, nothing. */
    @GameTest(template="empty",batch="until_evening_scene_held")
    public static void whatIsHeld(GameTestHelper h){
        h.assertTrue(LowryPeople.held(LowryPeople.WALT,LowryPeople.EAT).is(LowryRegistry.CRACKERS.get()),"Walt, crackers");
        h.assertTrue(LowryPeople.held(LowryPeople.DANIEL,LowryPeople.EAT).is(LowryRegistry.CANDY.get()),"Daniel, a candy bar");
        h.assertTrue(LowryPeople.held(LowryPeople.RO,LowryPeople.SLAT).is(LowryRegistry.SLAT.get()),"Ro, a slat");
        h.assertTrue(LowryPeople.held(LowryPeople.RO,LowryPeople.SIT).isEmpty(),"sitting, nothing");
        h.assertTrue(LowryPeople.held(LowryPeople.RO,LowryPeople.CUT).isEmpty(),"a body, nothing");
        h.succeed();
    }
    /** A cut body of the six is drawn from its own sheet, which is in the mod's art; anyone else, or the six otherwise, as before. */
    @GameTest(template="empty",batch="until_evening_scene_cut_drawn")
    public static void theCutAreDrawnCut(GameTestHelper h){
        int odile=LowryPeople.FIRST+LowryPeople.ODILE;
        h.assertTrue("lowry_odile_cut".equals(LowryPeople.dressed(odile,LowryPeople.CUT,0)),"cut: "+LowryPeople.dressed(odile,LowryPeople.CUT,0));
        h.assertTrue("lowry_odile_thin".equals(LowryPeople.dressed(odile,LowryPeople.SIT,2)),"thin as before");
        h.assertTrue(LowryPeople.dressed(odile,LowryPeople.SIT,0)==null,"her own as before");
        h.assertTrue(LowryPeople.dressed(LowryPeople.FIRST+LowryPeople.RUDD,LowryPeople.CUT,0)==null,"none for Rudd");
        for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++){
            var name=LowryPeople.dressed(LowryPeople.FIRST+w,LowryPeople.CUT,0);
            h.assertTrue(name!=null&&LowryPeople.class.getResource("/assets/the_oldest_house/textures/entity/literary_"+name+".png")!=null,"a sheet for "+name);
        }
        h.succeed();
    }
    /** A chair's slat burns in the camp's bin as anything else that will burn. */
    @GameTest(template="empty",batch="until_evening_scene_slat",timeoutTicks=4000)
    public static void aSlatBurns(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"scene_slat")
            .thenExecute(()->{var b=f.base(P);LowryFire.heat(b,0);
                UntilEveningFireTests.holding(c[0],new ItemStack(LowryRegistry.SLAT.get()));
                h.assertTrue(UntilEveningFireTests.use(f,c[0],UntilEveningFireTests.ours(f)),"burned");
                h.assertTrue(LowryFire.heat(b)==LowryCamp.HEAT_PER,"lit by it: "+LowryFire.heat(b));
                h.assertTrue(c[0].getMainHandItem().isEmpty(),"gone into the fire");})
            .thenSucceed();
    }

    /** The weak of the six lie curled across their own chair's two seats by day, and in no one else's: Ro, at five of food on day 7. */
    @GameTest(template="empty",batch="until_evening_scene_across",timeoutTicks=4000)
    public static void theWeakLieAcross(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneacross")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO),"Ro in his seat"))
            .thenExecute(()->{var b=f.base(P);LowryBox.need(b,LowryPeople.RO,5);
                var s=UntilEvening.people(b);var spot=LowryPeople.spot(s,LowryPeople.RO);var seat=LowryPeople.spot(well(s),LowryPeople.RO);
                h.assertTrue(spot.gesture()==LowryPeople.ACROSS,"across: "+spot.gesture());
                h.assertTrue(Math.floor(spot.at().x)==Math.floor(seat.at().x)&&Math.floor(spot.at().z)==Math.floor(seat.at().z),"in his own chair: "+spot.at()+" "+seat.at());
                h.assertTrue(Math.abs(spot.at().x%1)==.5&&Math.abs(spot.at().z%1)==.5,"at its middle: "+spot.at());
                for(int w=0;w<LowryPeople.CAST;w++){var o=w==LowryPeople.RO?null:LowryPeople.spot(s,w);
                    if(o!=null)h.assertFalse(Math.floor(o.at().x)==Math.floor(spot.at().x)&&Math.floor(o.at().z)==Math.floor(spot.at().z)&&Math.abs(o.at().y-spot.at().y)<1,"nobody else in it: "+w);}
                away(c[0],LowryPeople.find(l,b,LowryPeople.RO));})
            .thenWaitUntil(()->h.assertTrue(gesture(l,f.base(P),LowryPeople.RO)==LowryPeople.ACROSS&&UntilEveningPeopleTests.placed(f,LowryPeople.RO),"Ro lies across"))
            .thenSucceed();
    }
    /** The failing of the six shiver by day, and go on shivering in the evening while the rest doze. */
    @GameTest(template="empty",batch="until_evening_scene_shiver",timeoutTicks=4000)
    public static void theFailingShiver(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneshiver")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.TRAN),"Mrs. Tran in her seat"))
            .thenExecute(()->{var b=f.base(P);LowryHours.warmth(b,LowryPeople.TRAN,2);
                h.assertTrue(LowryPeople.spot(UntilEvening.people(b),LowryPeople.TRAN).gesture()==LowryPeople.SHIVER,"shivering");})
            .thenWaitUntil(()->h.assertTrue(gesture(l,f.base(P),LowryPeople.TRAN)==LowryPeople.SHIVER,"she shivers"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH))
            .thenWaitUntil(()->h.assertTrue(LowryHours.quarter(f.base(P))==LowryCamp.QUARTERS,"the day's hours stepped"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(UntilEvening.evening(b),"evening");LowryHours.warmth(b,LowryPeople.TRAN,2);
                var s=UntilEvening.people(b);
                h.assertTrue(LowryPeople.spot(s,LowryPeople.TRAN).gesture()==LowryPeople.SHIVER,"shivering in the evening");
                h.assertTrue(LowryPeople.asleep(LowryPeople.spot(s,LowryPeople.DANIEL).gesture()),"the rest sleep");})
            .thenSucceed();
    }
    /** At midday the six eat with it in their hands, Daniel a candy bar and Walt crackers, and after a while sit as before, hands empty. */
    @GameTest(template="empty",batch="until_evening_scene_eat",timeoutTicks=4000)
    public static void theyEatWithItInHand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneeat")
            .thenExecute(()->{UntilEveningCampTests.toFour(f,c);LowryRation.setOut(l,f.base(P));})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.DANIEL)&&UntilEveningPeopleTests.placed(f,LowryPeople.WALT),"in their seats"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryBox.EAT_AT))
            .thenWaitUntil(()->{var b=f.base(P);var d=LowryPeople.find(l,b,LowryPeople.DANIEL);var w=LowryPeople.find(l,b,LowryPeople.WALT);
                h.assertTrue(d.gesture()==LowryPeople.EAT&&d.getMainHandItem().is(LowryRegistry.CANDY.get()),"Daniel eats a candy bar");
                h.assertTrue(w.gesture()==LowryPeople.EAT&&w.getMainHandItem().is(LowryRegistry.CRACKERS.get()),"Walt eats crackers");})
            .thenWaitUntil(()->{var b=f.base(P);var d=LowryPeople.find(l,b,LowryPeople.DANIEL);var w=LowryPeople.find(l,b,LowryPeople.WALT);
                h.assertTrue(d.gesture()==LowryPeople.SIT&&d.getMainHandItem().isEmpty(),"Daniel done: "+d.gesture());
                h.assertTrue(w.gesture()==LowryPeople.PAD&&w.getMainHandItem().isEmpty(),"Walt done: "+w.gesture());})
            .thenSucceed();
    }
    /** One with nothing in their lap at midday does not eat: Odile, whose share is in Walt's. */
    @GameTest(template="empty",batch="until_evening_scene_empty_lap",timeoutTicks=4000)
    public static void nobodyEatsWithAnEmptyLap(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneemptylap")
            .thenExecute(()->{UntilEveningCampTests.toFour(f,c);LowryRation.setOut(l,f.base(P));
                h.assertTrue(LowryBox.share(f.base(P),LowryPeople.ODILE).isEmpty(),"nothing in her lap");})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE)&&UntilEveningPeopleTests.placed(f,LowryPeople.DANIEL),"in their seats"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryBox.EAT_AT))
            .thenWaitUntil(()->h.assertTrue(gesture(l,f.base(P),LowryPeople.DANIEL)==LowryPeople.EAT,"Daniel eats"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(gesture(l,b,LowryPeople.ODILE)!=LowryPeople.EAT,"Odile does not");
                h.assertTrue((UntilEvening.people(b).eating()>>>LowryPeople.ODILE&1L)==0,"not among the eating");})
            .thenSucceed();
    }

    /** A body laid in the back room lies on its floor, there and not in its seat. */
    @GameTest(template="empty",batch="until_evening_scene_washroom",timeoutTicks=4000)
    public static void aBodyInTheWashroomLiesOnItsFloor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"scenewashroom")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her seat"))
            .thenExecute(()->{var b=f.base(P);dead(f,c[0],LowryPeople.ODILE);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.ODILE);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.FLOOR&&inBackRoom(spot.at()),"on the back room's floor: "+spot);})
            .thenWaitUntil(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);var b=f.base(P);
                h.assertTrue(a!=null&&a.gesture()==LowryPeople.FLOOR&&inBackRoom(a.position().subtract(b.getX(),b.getY(),b.getZ())),"her body lies there");})
            .thenSucceed();
    }
    /** A body put out lies in the cut through the drift, outside the front door. */
    @GameTest(template="empty",batch="until_evening_scene_out",timeoutTicks=4000)
    public static void aBodyOutLiesInTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneout")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.TRAN),"Mrs. Tran in her seat"))
            .thenExecute(()->{var b=f.base(P);dead(f,c[0],LowryPeople.TRAN);LowryScenes.lay(b,LowryPeople.TRAN,LowryScenes.OUT);
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.TRAN);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.FLOOR,"lying: "+spot);
                var at=spot.at();h.assertTrue(Math.floor(at.x)==LowrySite.FRONT_LEAF.getX()&&at.z<LowrySite.FRONT_LEAF.getZ()-2&&at.z>LowrySite.CUT_END.getZ(),"in the cut: "+at);
                h.assertTrue(l.getBlockState(b.offset(net.minecraft.core.BlockPos.containing(at))).isAir(),"in its open way");})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.TRAN)&&gesture(l,f.base(P),LowryPeople.TRAN)==LowryPeople.FLOOR,"her body lies out there"))
            .thenSucceed();
    }
    /** A cut body lies CUT, and is drawn from its cut sheet. */
    @GameTest(template="empty",batch="until_evening_scene_cut",timeoutTicks=4000)
    public static void aCutBodyIsDrawnCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"scenecut")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her seat"))
            .thenExecute(()->{var b=f.base(P);dead(f,c[0],LowryPeople.ODILE);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);LowryScenes.cut(b,LowryPeople.ODILE);
                h.assertTrue(LowryPeople.spot(UntilEvening.people(b),LowryPeople.ODILE).gesture()==LowryPeople.CUT,"cut");})
            .thenWaitUntil(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);
                h.assertTrue(a!=null&&a.gesture()==LowryPeople.CUT&&UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"her body lies cut");
                h.assertTrue("lowry_odile_cut".equals(LowryPeople.dressed(a.phase(),a.gesture(),a.marks())),"drawn cut");})
            .thenSucceed();
    }
    /** Every one of the six laid in the back room has a place of their own, the whole body on its floor, in no wall and in no one else. */
    @GameTest(template="empty",batch="until_evening_scene_every_body",timeoutTicks=4000)
    public static void theWashroomHoldsEveryBody(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneeverybody")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,3);
                for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++){LowryDeaths.fall(b,w,LowryDeaths.HUNGER);LowryScenes.lay(b,w,LowryScenes.WASHROOM);}
                var s=UntilEvening.people(b);var spots=new java.util.ArrayList<LowryPeople.Spot>();
                for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++){
                    var spot=LowryPeople.spot(s,w);h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.FLOOR,"lying: "+w);
                    var along=net.minecraft.world.phys.Vec3.directionFromRotation(0,spot.yaw());
                    for(double d:new double[]{-.9,0,.9}){var at=spot.at().add(along.scale(d));
                        h.assertTrue(inBackRoom(at),"in the room: "+w+" "+at);
                        var cell=b.offset(net.minecraft.core.BlockPos.containing(at));
                        h.assertTrue(l.getBlockState(cell).isAir()&&!l.getBlockState(cell.below()).isAir(),"on its floor, in no wall: "+w+" "+at);}
                    for(var o:spots)h.assertTrue(o.at().distanceTo(spot.at())>=.9,"apart: "+w+" "+spot.at()+" "+o.at());
                    spots.add(spot);
                }
                // The way in from the door is clear for the first four.
                var door=new net.minecraft.world.phys.Vec3(17.5,0,-162.5);
                for(int i=0;i<4;i++)h.assertTrue(spots.get(i).at().distanceTo(door)>=1.5,"the doorway clear: "+i);})
            .thenSucceed();
    }
    /** Where the bodies lie, and which are cut, is kept with the stay. */
    @GameTest(template="empty",batch="until_evening_scene_lies_kept",timeoutTicks=4000)
    public static void whereTheyLieIsKept(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneslieskept")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,3);
                LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);LowryDeaths.fall(b,LowryPeople.TRAN,LowryDeaths.COLD);
                LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);LowryScenes.cut(b,LowryPeople.ODILE);LowryScenes.lay(b,LowryPeople.TRAN,LowryScenes.OUT);
                var before=UntilEvening.people(b);
                UntilEvening.forget(l,b);var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                var after=UntilEvening.people(b);
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM&&LowryScenes.lies(b,LowryPeople.TRAN)==LowryScenes.OUT,"where they lie");
                h.assertTrue(LowryScenes.wasCut(b,LowryPeople.ODILE)&&!LowryScenes.wasCut(b,LowryPeople.TRAN),"which is cut");
                h.assertTrue(after.lies()==before.lies()&&after.cut()==before.cut(),"the same places");})
            .thenSucceed();
    }

    /** Watched, Benny and Ro gather at Odile's body, lift it and carry it between them, raised, to the back room; she ends on its floor,
     * the door shut behind them, and they go back to their seats. */
    @GameTest(template="empty",batch="until_evening_scene_carry",timeoutTicks=6000)
    public static void theyCarryABodyToTheWashroom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenecarry")
            .thenExecute(()->{watching(f,c[0]);h.assertTrue(LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM),"queued");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.CARRY,"carrying"))
            .thenIdle(30)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(gesture(l,b,LowryPeople.RO)==LowryPeople.BEAR_HEAD&&gesture(l,b,LowryPeople.BENNY)==LowryPeople.BEAR_FEET&&gesture(l,b,LowryPeople.ODILE)==LowryPeople.BORNE,"borne");
                var mid=at(l,b,LowryPeople.RO).add(at(l,b,LowryPeople.BENNY)).scale(.5);var body=at(l,b,LowryPeople.ODILE);
                h.assertTrue(body.subtract(mid).horizontalDistance()<.6,"between them: "+body+" "+mid);
                h.assertTrue(Math.abs(body.y-mid.y-LowryPeople.BORNE_Y)<.15,"raised: "+body.y+" "+mid.y);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.DOOR&&LowrySite.washroomOpen(l,f.base(P)),"the door opened as they reach it"))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenWaitUntil(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM,"laid in the back room");
                h.assertTrue(gesture(l,b,LowryPeople.ODILE)==LowryPeople.FLOOR&&inBackRoom(at(l,b,LowryPeople.ODILE)),"on its floor: "+at(l,b,LowryPeople.ODILE));
                h.assertFalse(LowrySite.washroomOpen(l,b),"the door shut");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO)&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"back in their seats");})
            .thenSucceed();
    }
    /** Carried out in a stay as it is played (the passenger long gone, so the leaves answer to readers out in the cut), the front leaves
     * open as they reach them and stay open while they go through, then shut after; the body lies in the cut. */
    @GameTest(template="empty",batch="until_evening_scene_carry_out",timeoutTicks=6000)
    public static void carriedOutToTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenecarryout")
            .thenExecute(()->{var b=f.base(P);UntilEvening.walkedOut(l,b);watching(f,c[0]);h.assertFalse(leaves(l,b),"the leaves shut");
                h.assertTrue(LowryScenes.carry(b,LowryPeople.ODILE,LowryPeople.RO,LowryPeople.WALT,LowryScenes.OUT),"queued");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.DOOR&&leaves(l,f.base(P)),"the leaves opened as they reach them"))
            .thenIdle(5)
            .thenExecute(()->h.assertTrue(leaves(l,f.base(P)),"still open while they wait at them"))
            .thenWaitUntil(()->{var w=at(l,f.base(P),LowryPeople.WALT);h.assertTrue(w!=null&&w.z<LowrySite.FRONT_LEAF.getZ()-1,"the one leading through: "+w);})
            .thenExecute(()->h.assertTrue(leaves(l,f.base(P)),"open while the rest come through"))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenWaitUntil(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.OUT,"put out");
                var a=at(l,b,LowryPeople.ODILE);h.assertTrue(a.z<LowrySite.FRONT_LEAF.getZ()-1&&gesture(l,b,LowryPeople.ODILE)==LowryPeople.FLOOR,"in the cut: "+a);
                h.assertFalse(leaves(l,b),"the leaves shut after");})
            .thenSucceed();
    }
    /** With no reader to see any of it, the outcome simply happens, at once. */
    @GameTest(template="empty",batch="until_evening_scene_unwatched",timeoutTicks=4000)
    public static void unwatchedItSimplyHappens(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);long[] when={0};
        aBody(h,f,c,"sceneunwatched")
            .thenExecute(()->{facingTheBayDoor(f,c[0]);})
            .thenIdle(2)
            .thenExecute(()->{when[0]=l.getGameTime();h.assertTrue(LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM),"queued");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(l.getGameTime()-when[0]<=3,"at once: "+(l.getGameTime()-when[0]));
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM&&inBackRoom(at(l,b,LowryPeople.ODILE)),"laid in the back room");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO)&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"nobody moved");})
            .thenSucceed();
    }
    /** Two scenes that share a person never run together: the second waits for the first, and both bodies end in places of their own. */
    @GameTest(template="empty",batch="until_evening_scene_two",timeoutTicks=8000)
    public static void twoScenesNeverShareAPerson(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenetwo",LowryPeople.TRAN)
            .thenExecute(()->{var b=f.base(P);watching(f,c[0]);
                h.assertTrue(LowryScenes.carry(b,LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM),"the first");
                h.assertTrue(LowryScenes.carry(b,LowryPeople.TRAN,LowryPeople.RO,LowryPeople.WALT,LowryScenes.WASHROOM),"the second");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.CARRY,"the first carrying"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.scenes(b)==2&&LowryScenes.started(b)==1,"only one running: "+LowryScenes.started(b));
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.WALT)&&UntilEveningPeopleTests.placed(f,LowryPeople.TRAN),"Walt waits in his seat by her");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"both done"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM&&LowryScenes.lies(b,LowryPeople.TRAN)==LowryScenes.WASHROOM,"both there");
                var s=UntilEvening.people(b);h.assertTrue(LowryPeople.spot(s,LowryPeople.ODILE).at().distanceTo(LowryPeople.spot(s,LowryPeople.TRAN).at())>=.9,"apart");})
            .thenSucceed();
    }
    /** The night coming finishes a scene at once: the body where it was going, the door shut, the bearers free. */
    @GameTest(template="empty",batch="until_evening_scene_night",timeoutTicks=6000)
    public static void theNightFinishesAScene(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenenight")
            .thenExecute(()->{watching(f,c[0]);LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))>=LowryScenes.CARRY,"under way"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.nightNow(l,b);
                h.assertTrue(LowryScenes.scenes(b)==0,"finished");
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM,"laid in the back room");
                h.assertTrue(gesture(l,b,LowryPeople.ODILE)==LowryPeople.FLOOR&&inBackRoom(at(l,b,LowryPeople.ODILE)),"on its floor: "+at(l,b,LowryPeople.ODILE));
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO)&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"the bearers in their seats");
                h.assertFalse(LowrySite.washroomOpen(l,b),"the door shut");})
            .thenSucceed();
    }
    /** The night coming while the bearers walk back from the body: they are in their seats at once, and the body stays laid. */
    @GameTest(template="empty",batch="until_evening_scene_back_night",timeoutTicks=6000)
    public static void theNightSeatsTheBearersOnTheWayBack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenebacknight")
            .thenExecute(()->{watching(f,c[0]);LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.BACK,"walking back"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.nightNow(l,b);
                h.assertTrue(LowryScenes.scenes(b)==0,"finished");
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM&&inBackRoom(at(l,b,LowryPeople.ODILE)),"laid in the back room");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO)&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"the bearers in their seats: "+at(l,b,LowryPeople.RO)+" "+at(l,b,LowryPeople.BENNY));})
            .thenSucceed();
    }
    /** A bearer who dies while carrying ends the scene at once: the body where it was going, the dead one where the dead sit, the other
     * in their seat. */
    @GameTest(template="empty",batch="until_evening_scene_bearer_falls",timeoutTicks=6000)
    public static void aBearerWhoFallsEndsTheScene(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenefalls")
            .thenExecute(()->{watching(f,c[0]);LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.CARRY,"carrying"))
            .thenExecute(()->LowryDeaths.fall(f.base(P),LowryPeople.RO,LowryDeaths.HUNGER))
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.scenes(b)==0,"ended at once");
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM&&gesture(l,b,LowryPeople.ODILE)==LowryPeople.FLOOR&&inBackRoom(at(l,b,LowryPeople.ODILE)),"laid in the back room: "+at(l,b,LowryPeople.ODILE));
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO)&&gesture(l,b,LowryPeople.RO)==LowryPeople.DEAD,"the one who fell, where the dead sit: "+gesture(l,b,LowryPeople.RO));
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"the other in his seat");})
            .thenSucceed();
    }
    /** A body left held up in the air, and a bearer bent over it (a scene finished while nobody was loaded there), are laid where they
     * belong at once, seen or not. */
    @GameTest(template="empty",batch="until_evening_scene_adrift",timeoutTicks=4000)
    public static void aBodyLeftInTheAirIsLaidAtOnce(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"sceneadrift")
            .thenExecute(()->{var b=f.base(P);watching(f,c[0]);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);
                var o=LowryPeople.find(l,b,LowryPeople.ODILE);o.setNoGravity(true);o.moveTo(b.getX()+.5,b.getY()+LowryPeople.BORNE_Y,b.getZ()-167.5,90,0);o.gesture(LowryPeople.BORNE);
                var r=LowryPeople.find(l,b,LowryPeople.RO);r.moveTo(b.getX()+.5,b.getY(),b.getZ()-168.6,0,0);r.gesture(LowryPeople.BEAR_HEAD);})
            .thenIdle(45)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(gesture(l,b,LowryPeople.ODILE)==LowryPeople.FLOOR&&inBackRoom(at(l,b,LowryPeople.ODILE)),"laid in the back room, though seen: "+at(l,b,LowryPeople.ODILE));
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO)&&gesture(l,b,LowryPeople.RO)!=LowryPeople.BEAR_HEAD,"the bearer in his seat: "+at(l,b,LowryPeople.RO));})
            .thenSucceed();
    }
    /** A body already laid in the back room or out in the cut is not moved again. */
    @GameTest(template="empty",batch="until_evening_scene_laid_out",timeoutTicks=4000)
    public static void aBodyLaidOutIsNotMovedAgain(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        aBody(h,f,c,"scenelaidout",LowryPeople.TRAN)
            .thenExecute(()->{var b=f.base(P);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);LowryScenes.lay(b,LowryPeople.TRAN,LowryScenes.OUT);
                h.assertFalse(LowryScenes.carry(b,LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.OUT),"not carried out of the back room");
                h.assertFalse(LowryScenes.drag(b,LowryPeople.ODILE,LowryPeople.RO,LowryScenes.OUT),"nor dragged");
                h.assertFalse(LowryScenes.carry(b,LowryPeople.TRAN,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM),"not brought in from the cut");
                h.assertTrue(LowryScenes.scenes(b)==0,"nothing queued");})
            .thenSucceed();
    }
    /** A body, however it lies, sees nothing: one laid on the back room's floor facing a reader does not see them take anything. */
    @GameTest(template="empty",batch="until_evening_scene_dead_see",timeoutTicks=4000)
    public static void theDeadSeeNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenedeadsee")
            .thenExecute(()->{facingTheBayDoor(f,c[0]);LowryScenes.lay(f.base(P),LowryPeople.ODILE,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(gesture(l,b,LowryPeople.ODILE)==LowryPeople.FLOOR&&inBackRoom(at(l,b,LowryPeople.ODILE)),"laid in the back room");})
            .thenExecute(()->{var b=f.base(P);var o=at(l,b,LowryPeople.ODILE);
                c[0].teleportTo(l,b.getX()+o.x-2.5,b.getY(),b.getZ()+o.z,java.util.Set.of(),-90,0);
                var a=LowryPeople.find(l,b,LowryPeople.ODILE);a.setYHeadRot(90);
                int w=LowryPeople.seenBy(l,b,c[0]);h.assertTrue(w!=LowryPeople.ODILE,"the dead see nothing: "+w);})
            .thenSucceed();
    }
    /** A copy let go from memory with a scene under way comes back with it finished. */
    @GameTest(template="empty",batch="until_evening_scene_forgotten",timeoutTicks=6000)
    public static void aForgottenCopyFinishesItsScene(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"sceneforgotten")
            .thenExecute(()->{watching(f,c[0]);LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))>=LowryScenes.LIFT,"under way"))
            .thenExecute(()->{var b=f.base(P);
                UntilEvening.forget(l,b);var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(LowryScenes.scenes(b)==0,"finished");
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.WASHROOM,"laid in the back room");})
            .thenSucceed();
    }
    /** A bearer who cannot get where a leg takes them (Benny boxed in at his seat) is set at its end once it has run too long. */
    @GameTest(template="empty",batch="until_evening_scene_stuck",timeoutTicks=8000)
    public static void aStuckLegIsSetAtItsEnd(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);long[] when={0};
        aBody(h,f,c,"scenestuck")
            .thenExecute(()->{var b=f.base(P);var benny=LowryPeople.find(l,b,LowryPeople.BENNY).blockPosition();
                for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int y=0;y<=2;y++){var at=benny.relative(d).above(y);if(y>0||l.getBlockState(at).isAir())l.setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState());}
                watching(f,c[0]);when[0]=l.getGameTime();LowryScenes.carry(b,LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))>=LowryScenes.LIFT,"past gathering"))
            .thenExecute(()->h.assertTrue(l.getGameTime()-when[0]<=LowryScenes.LEG_LONGEST+40,"set at its end in time: "+(l.getGameTime()-when[0])))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenExecute(()->h.assertTrue(LowryScenes.lies(f.base(P),LowryPeople.ODILE)==LowryScenes.WASHROOM,"laid in the back room"))
            .thenSucceed();
    }
    /** The back room's door waits for its doorway to be clear: a reader standing in it keeps it open. */
    @GameTest(template="empty",batch="until_evening_scene_doorway",timeoutTicks=6000)
    public static void theDoorWaitsForTheDoorway(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenedoorway")
            .thenExecute(()->{watching(f,c[0]);LowryScenes.carry(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryPeople.BENNY,LowryScenes.WASHROOM);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.SET_DOWN||LowryScenes.beat(f.base(P))==LowryScenes.BACK,"setting her down"))
            .thenExecute(()->{var b=f.base(P);var d=LowrySite.BACK_ROOM_DOOR;c[0].teleportTo(l,b.getX()+d.getX()+.5,b.getY(),b.getZ()+d.getZ()+.5,java.util.Set.of(),90,0);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(LowrySite.washroomOpen(l,f.base(P)),"held open"))
            .thenExecute(()->watching(f,c[0]))
            .thenWaitUntil(()->h.assertFalse(LowrySite.washroomOpen(l,f.base(P)),"shut once clear"))
            .thenSucceed();
    }
    /** Dragged, the body stays on the floor behind the one dragging it, and ends in the back room. */
    @GameTest(template="empty",batch="until_evening_scene_drag",timeoutTicks=6000)
    public static void aDraggedBodyStaysOnTheFloor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        aBody(h,f,c,"scenedrag")
            .thenExecute(()->{watching(f,c[0]);h.assertTrue(LowryScenes.drag(f.base(P),LowryPeople.ODILE,LowryPeople.RO,LowryScenes.WASHROOM),"queued");
                h.assertFalse(LowryScenes.drag(f.base(P),LowryPeople.ODILE,LowryPeople.ODILE,LowryScenes.WASHROOM),"not by herself");
                h.assertFalse(LowryScenes.drag(f.base(P),LowryPeople.TRAN,LowryPeople.RO,LowryScenes.WASHROOM),"not dead");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.CARRY,"dragging"))
            .thenIdle(30)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(gesture(l,b,LowryPeople.RO)==LowryPeople.DRAG&&gesture(l,b,LowryPeople.ODILE)==LowryPeople.DRAGGED,"dragged");
                var by=at(l,b,LowryPeople.RO);var body=at(l,b,LowryPeople.ODILE);
                h.assertTrue(Math.abs(body.y-by.y)<.3,"on the floor: "+body.y+" "+by.y);
                h.assertTrue(Math.abs(body.subtract(by).horizontalDistance()-LowryPeople.DRAG_GAP)<.5,"behind: "+body.subtract(by).horizontalDistance());})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.lies(f.base(P),LowryPeople.ODILE)==LowryScenes.WASHROOM&&gesture(l,f.base(P),LowryPeople.ODILE)==LowryPeople.FLOOR,"on the back room's floor"))
            .thenSucceed();
    }

    /** A cell of the back room's floor, clear of its cauldron. */
    static final net.minecraft.core.BlockPos BLOOD_AT=new net.minecraft.core.BlockPos(20,0,-163);
    static boolean blood(ServerLevel l,net.minecraft.core.BlockPos b,net.minecraft.core.BlockPos at,int stage){var s=l.getBlockState(b.offset(at));return LowryBlock.is(s,LowryBlock.Kind.BLOOD)&&LowryBlock.stage(s)==stage;}
    /** Blood set on the back room's floor lies there fresh, a skin on the tiles a body walks through; none is set where something stands. */
    @GameTest(template="empty",batch="until_evening_scene_blood",timeoutTicks=4000)
    public static void bloodLiesOnTheTiles(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneblood")
            .thenExecute(()->{var b=f.base(P);LowryScenes.blood(l,b,BLOOD_AT);
                h.assertTrue(blood(l,b,BLOOD_AT,0),"fresh blood on the tiles: "+l.getBlockState(b.offset(BLOOD_AT)));
                h.assertTrue(l.getBlockState(b.offset(BLOOD_AT)).getCollisionShape(l,b.offset(BLOOD_AT)).isEmpty(),"walked through");
                var cauldron=new net.minecraft.core.BlockPos(23,0,-163);LowryScenes.blood(l,b,cauldron);
                h.assertTrue(l.getBlockState(b.offset(cauldron)).is(net.minecraft.world.level.block.Blocks.CAULDRON),"the cauldron stands");})
            .thenSucceed();
    }
    /** By the next morning it has dried, and it is kept with the stay: a copy forgotten and come back to still has it, and dries it. */
    @GameTest(template="empty",batch="until_evening_scene_blood_dries",timeoutTicks=4000)
    public static void itDriesByMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"sceneblooddries")
            .thenExecute(()->{var b=f.base(P);LowryScenes.blood(l,b,BLOOD_AT);
                UntilEvening.forget(l,b);var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(blood(l,b,BLOOD_AT,0),"still fresh");
                UntilEvening.dawnNow(l,b);
                h.assertTrue(blood(l,b,BLOOD_AT,1),"dried by morning: "+l.getBlockState(b.offset(BLOOD_AT)));})
            .thenSucceed();
    }
    /** The copy put back for the next party takes it up. */
    @GameTest(template="empty",batch="until_evening_scene_blood_cleared",timeoutTicks=4000)
    public static void theCopyClearsIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"scenebloodcleared")
            .thenExecute(()->{var b=f.base(P);LowryScenes.blood(l,b,BLOOD_AT);h.assertTrue(blood(l,b,BLOOD_AT,0),"set");
                UntilEvening.resetNow(l,b);
                h.assertTrue(l.getBlockState(b.offset(BLOOD_AT)).isAir(),"none left: "+l.getBlockState(b.offset(BLOOD_AT)));})
            .thenSucceed();
    }

    /** 0.4.791: the boy carried out in his mother's arms: she holds him across them, up off the floor and close in front of her, and once
     * he is laid in the cut she is back in her seat. */
    @GameTest(template="empty",batch="until_evening_scene_cradle",timeoutTicks=6000)
    public static void aChildIsCarriedInArms(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"scenecradle")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);UntilEvening.walkedOut(l,b);LowryDeaths.fall(b,LowryPeople.DANIEL,LowryDeaths.HUNGER);watching(f,c[0]);
                h.assertFalse(LowryScenes.cradle(b,LowryPeople.ODILE,LowryPeople.TRAN,LowryScenes.OUT),"only a child is carried in the arms");
                h.assertTrue(LowryScenes.cradle(b,LowryPeople.DANIEL,LowryPeople.TRAN,LowryScenes.OUT),"queued");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.CARRY,"carrying"))
            .thenIdle(10)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(gesture(l,b,LowryPeople.TRAN)==LowryPeople.CRADLE&&gesture(l,b,LowryPeople.DANIEL)==LowryPeople.BORNE,"in her arms: "+gesture(l,b,LowryPeople.TRAN)+"/"+gesture(l,b,LowryPeople.DANIEL));
                var her=at(l,b,LowryPeople.TRAN);var him=at(l,b,LowryPeople.DANIEL);double across=Math.hypot(him.x-her.x,him.z-her.z);
                h.assertTrue(Math.abs(him.y-her.y-LowryPeople.CRADLE_Y)<=.15,"held up: "+(him.y-her.y));
                h.assertTrue(across<=LowryPeople.CRADLE_OUT+.3,"close in front of her: "+across);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"done"))
            .thenWaitUntil(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.lies(b,LowryPeople.DANIEL)==LowryScenes.OUT&&gesture(l,b,LowryPeople.DANIEL)==LowryPeople.FLOOR,"laid in the cut");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.TRAN),"she is back in her seat");})
            .thenSucceed();
    }
    @AfterBatch(batch="until_evening_scene_cradle") public static void cradle(ServerLevel l){UntilEveningTests.close();}
}
