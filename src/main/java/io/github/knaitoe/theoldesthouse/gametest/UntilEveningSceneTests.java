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
    static LowryPeople.State well(LowryPeople.State s){return new LowryPeople.State(s.leg(),s.off(),s.day(),s.walked(),s.evening(),s.gone(),s.doors(),s.bodies(),s.thin(),LowryPeople.ALL_WELL,0L,s.lies(),s.cut());}
    static int gesture(ServerLevel l,net.minecraft.core.BlockPos b,int who){var a=LowryPeople.find(l,b,who);return a==null?-1:a.gesture();}

    /** The camp's new poses are each their own gesture, none taken from those before, and the ones on the floor say so. */
    @GameTest(template="empty",batch="until_evening_scene_poses")
    public static void everyPoseIsItsOwn(GameTestHelper h){
        int[] poses={LowryPeople.EAT,LowryPeople.SHIVER,LowryPeople.ACROSS,LowryPeople.FLOOR,LowryPeople.BEAR_HEAD,LowryPeople.BEAR_FEET,LowryPeople.BORNE,
            LowryPeople.DRAG,LowryPeople.DRAGGED,LowryPeople.PIN,LowryPeople.PINNED,LowryPeople.SLAT,LowryPeople.KNEEL,LowryPeople.COOK,LowryPeople.CUT};
        var seen=new HashSet<Integer>();
        for(int g:poses){h.assertTrue(g>LowryPeople.DEAD&&g<64,"a new gesture, in range: "+g);h.assertTrue(seen.add(g),"its own: "+g);}
        h.assertTrue(seen.size()==15,"fifteen");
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
                h.assertTrue(LowryPeople.spot(s,LowryPeople.DANIEL).gesture()==LowryPeople.DOZE,"the rest doze");})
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
}
