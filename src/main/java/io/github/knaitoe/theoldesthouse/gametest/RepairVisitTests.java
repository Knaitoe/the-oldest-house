package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.RepairBlock.Kind;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.807, the Repair Visit (docs/REPAIR_VISIT_0_4_807.md, from docs/design/specs/2026-12-07-three-vignettes-design.md): the row
 * house built whole; the first reader in the repair person and the next a helper; every repair moving the water on and dinner ahead of
 * it; the swollen doors; the stopcock ending it for everyone inside, and the towel wrung overhead; a reader who leaves by the front door
 * with the water running; the account.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration")
@PrefixGameTestTemplate(false)
public final class RepairVisitTests {
    private RepairVisitTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.REPAIR_VISIT;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+RepairSite.WEST,b.getY()+RepairSite.BOTTOM,b.getZ()+RepairSite.NORTH,b.getX()+RepairSite.EAST+1,b.getY()+RepairSite.TOP+1,b.getZ()+RepairSite.SOUTH+1);}
    private static net.minecraft.world.level.block.state.BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.level(P).getBlockState(f.base(P).offset(rel));}
    private static boolean kind(LiteraryTests.Fixture f,BlockPos rel,Kind k){return RepairBlock.is(at(f,rel),k);}
    private static int stage(LiteraryTests.Fixture f,BlockPos rel){return RepairBlock.stage(at(f,rel));}
    /** Holds the house's chunks, builds it, and runs the rest of the case once it stands. */
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
            .thenExecute(()->f.build(P))).thenSucceed();
    }
    /** The reader stood at a place in the house, relative to its base. */
    private static void stand(ServerPlayer p,double x,double y,double z){var b=LiteraryVignettes.base(p,P);p.teleportTo(p.serverLevel(),b.getX()+x,b.getY()+y,b.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);}
    /** A hand on something of the house's, from where the reader stands; true when the house took it. */
    private static boolean hand(ServerPlayer p,BlockPos rel){var at=LiteraryVignettes.base(p,P).offset(rel);var e=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.UP,at,false));NeoForge.EVENT_BUS.post(e);return e.isCanceled();}
    private static boolean hit(ServerPlayer p,BlockPos rel){var e=new PlayerInteractEvent.LeftClickBlock(p,LiteraryVignettes.base(p,P).offset(rel),Direction.UP,PlayerInteractEvent.LeftClickBlock.Action.START);NeoForge.EVENT_BUS.post(e);return e.isCanceled();}
    private static CompoundTagView world(LiteraryTests.Fixture f){return new CompoundTagView(RepairVisit.world(f.in.getServer()));}
    private record CompoundTagView(net.minecraft.nbt.CompoundTag t){int water(){return RepairVisit.water(t);}int dinner(){return RepairVisit.dinner(t);}boolean off(){return RepairVisit.off(t);}List<String> repairs(){return RepairVisit.repairs(t);}}
    private static String text(ItemStack book){return String.join(" ",book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}
    private static void dinnerArrives(LiteraryTests.Fixture f){RepairVisit.arrive(f.level(P),f.base(P),f.in.getServer());}
    private static boolean holds(ServerPlayer p,String name){for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(s.has(DataComponents.CUSTOM_NAME)&&s.getHoverName().getString().equals(name))return true;}return false;}

    @AfterBatch(batch="repair_visit_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_repair_person_and_helper") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_every_repair_moves_the_water") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_doors_stick") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_stopcock") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_kept_mending") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_beats") public static void beatsDone(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_after_off") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_heard") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_carry") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_towels") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_hall") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_late") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_late_company") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_nothing_leaves") public static void done14(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_ways") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_front_room") public static void done16(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_own_house") public static void done17(ServerLevel l){close();}

    /** The place, its paper and its end, its door, and the depth it is dealt from. */
    @GameTest(template="empty",batch="repair_visit_wired",timeoutTicks=400)
    public static void placeIsWiredAndDealtFromDepthFour(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("repair_visit")==P&&LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story");
        h.assertTrue(LiteraryRooms.source(P).equals(RepairSite.DOORMAT)&&LiteraryRooms.ending(P).equals(RepairSite.HALL_STAND),"the job sheet on the mat, the account on the hall stand");
        var sheet=text(LiteraryTexts.source(P));
        h.assertTrue(sheet.contains("31 Weir Terrace")&&!sheet.toLowerCase(Locale.ROOT).contains("stopcock")&&!sheet.toLowerCase(Locale.ROOT).contains("coal hole"),"the job sheet names the house, and not where the real job is");
        h.assertTrue(LiteraryTexts.hint(P)!=null&&!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("water"),"a hint that does not name the water");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<3;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertFalse(RepairVisit.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt at depth three");
        d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(40,64,0),0F,true));
        h.assertTrue(RepairVisit.dealable(d,id),"dealt from depth four");
        h.assertTrue(WitnessAccount.Story.of("repair_visit")==WitnessAccount.Story.REPAIR_VISIT&&WitnessAccount.Story.REPAIR_VISIT.kind.equals("understanding"),"a Witness source of the understanding kind");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.REPAIR_VISIT,"its own door");
        h.succeed();
    }

    /** The house as nobody has touched it: the tap running, the board down, the stopcock open, dinner and the pan on the kitchen table. */
    @GameTest(template="empty",batch="repair_visit_built",timeoutTicks=2400)
    public static void theHouseIsBuiltWhole(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            h.assertTrue(kind(f,RepairSite.DOORMAT,Kind.DOORMAT)&&kind(f,RepairSite.HALL_STAND,Kind.HALL_STAND),"the mat and the hall stand");
            h.assertTrue(kind(f,RepairSite.TAP,Kind.TAP)&&stage(f,RepairSite.TAP)==0,"the bathroom tap running");
            h.assertTrue(kind(f,RepairSite.SKIRTING,Kind.STAIN_D1)&&stage(f,RepairSite.SKIRTING)==0,"the skirting board on, its cell the wall's");
            h.assertTrue(kind(f,RepairSite.BOARD,Kind.BOARD)&&stage(f,RepairSite.BOARD)==0,"the runner down at the stair head");
            h.assertTrue(kind(f,RepairSite.STOPCOCK,Kind.STOPCOCK)&&stage(f,RepairSite.STOPCOCK)==0,"the stopcock open under the front step");
            h.assertTrue(kind(f,RepairSite.TABLE,Kind.TABLE)&&stage(f,RepairSite.TABLE)==3,"dinner and the pan on the kitchen table");
            h.assertTrue(kind(f,RepairSite.BROOM,Kind.BROOM)&&stage(f,RepairSite.BROOM)==0,"the broom against the kitchen wall");
            for(int i=0;i<RepairSite.SAG.size();i++)h.assertTrue(kind(f,RepairSite.SAG.get(i),RepairSite.SAG_KINDS.get(i))&&stage(f,RepairSite.SAG.get(i))==0,"the front room ceiling flat at "+RepairSite.SAG.get(i));
            for(var c:RepairSite.DOORS)h.assertTrue(at(f,c).getBlock() instanceof DoorBlock&&!at(f,c).getValue(DoorBlock.OPEN),"a shut door at "+c);
            h.assertTrue(at(f,RepairSite.HATCH).getBlock() instanceof TrapDoorBlock,"the coal hole's hatch in the yard");
            for(int n=1;n<=RepairSite.CRAWL.x1()-RepairSite.CRAWL.x0();n++)h.assertTrue(at(f,new BlockPos(RepairSite.CRAWL.x0()+n,-3,-2)).isAir(),"the crawl space open under the front room");
        }));
    }

    /** The first reader in is the repair person; the next is a helper. The resident moves the chair and gives each a towel. */
    @GameTest(template="empty",batch="repair_visit_repair_person_and_helper",timeoutTicks=2400)
    public static void theFirstInIsTheRepairPersonAndTheNextAHelper(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_first",P);p[1]=f.player("repair_second",P);
                h.assertFalse(f.own(p[0],P).getBoolean("Helper"),"the first in is the repair person");
                h.assertTrue(f.own(p[1],P).getBoolean("Helper"),"the next is the helper");
                h.assertTrue(holds(p[0],"A tea towel")&&holds(p[1],"A tea towel"),"each has a towel in their hands");
                h.assertTrue(at(f,RepairSite.CHAIR).isAir()&&kind(f,RepairSite.CHAIR_MOVED,Kind.KITCHEN_CHAIR),"the chair moved out of the way");})
            .thenWaitUntil(()->h.assertTrue(RepairVisit.find(f.level(P),f.base(P))!=null,"the resident is in the house")));
    }

    /**
     * Every repair moves the water on: the tap to the bedroom wall, the wrapped pipe to the stairs, the valve hit to the front room
     * ceiling, the ceiling burst to the landing; and dinner keeps ahead of it, from the kitchen to the bed.
     */
    @GameTest(template="empty",batch="repair_visit_every_repair_moves_the_water",timeoutTicks=3000)
    public static void everyRepairMovesTheWaterOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_mender",P);
                h.assertTrue(world(f).water()==0&&world(f).dinner()==0,"water through the kitchen ceiling, dinner in the kitchen");
                stand(p[0],-.5,4,-9.5);h.assertTrue(hand(p[0],RepairSite.TAP),"the tap is the house's");
                h.assertTrue(stage(f,RepairSite.TAP)==1&&world(f).water()==1&&world(f).repairs().equals(List.of("tap")),"the tap off, and the water in the bedroom wall");
                dinnerArrives(f);
                h.assertTrue(world(f).dinner()==1&&stage(f,RepairSite.LOW_TABLE)==1&&stage(f,RepairSite.TABLE)==2,"dinner carried to the front room, the pan left");
                ItemStack towel=ItemStack.EMPTY;for(int i=0;i<p[0].getInventory().getContainerSize();i++)if(p[0].getInventory().getItem(i).getHoverName().getString().equals("A tea towel")){towel=p[0].getInventory().getItem(i).copy();p[0].getInventory().setItem(i,ItemStack.EMPTY);}
                h.assertFalse(towel.isEmpty(),"the towel the resident gave");
                stand(p[0],-1.5,4,-6.5);hand(p[0],RepairSite.SKIRTING);
                h.assertTrue(stage(f,RepairSite.SKIRTING)==1&&world(f).water()==1,"the skirting off over the split");
                hand(p[0],RepairSite.SKIRTING);h.assertTrue(world(f).water()==1,"a bare hand does not stop the split");
                p[0].setItemInHand(InteractionHand.MAIN_HAND,towel);
                hand(p[0],RepairSite.SKIRTING);
                h.assertTrue(stage(f,RepairSite.SKIRTING)==2&&world(f).water()==2&&p[0].getMainHandItem().isEmpty(),"the split wrapped in the towel, the water on the stairs");
                h.assertTrue(at(f,new BlockPos(2,1,-3)).is(OrdinaryHallRegistry.REPAIR_TREADS_WET.get()),"the stair carpet soaked");
                stand(p[0],2.5,4,-7.5);hit(p[0],RepairSite.BOARD);h.assertTrue(world(f).water()==2,"the valve is under the runner");
                hand(p[0],RepairSite.BOARD);h.assertTrue(stage(f,RepairSite.BOARD)==1,"the runner lifted over the valve");
                hand(p[0],RepairSite.BOARD);h.assertTrue(world(f).water()==2,"the valve does not turn by hand");
                h.assertTrue(hit(p[0],RepairSite.BOARD),"the valve hit");
                h.assertTrue(stage(f,RepairSite.BOARD)==2&&world(f).water()==3,"the valve turned, the water in the front room ceiling");
                h.assertTrue(kind(f,RepairSite.LOW_CEILING.get(0),Kind.LOW_PLASTER)&&at(f,new BlockPos(2,1,-3)).is(OrdinaryHallRegistry.REPAIR_TREADS.get()),"the landing's plaster down low, and the stair dry again");
                dinnerArrives(f);
                h.assertTrue(world(f).dinner()==2&&kind(f,RepairSite.LANDING_TRAY,Kind.TRAY),"dinner on a tray on the landing");
                stand(p[0],-1.5,0,-3.5);p[0].setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);hand(p[0],RepairSite.SAG.get(0));
                h.assertTrue(world(f).water()==3&&stage(f,RepairSite.SAG.get(0))<3,"a hand cannot reach the ceiling");
                p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));hand(p[0],RepairSite.SAG.get(0));
                h.assertTrue(world(f).water()==4&&stage(f,RepairSite.SAG.get(0))==3,"something long bursts it, and the water comes through the landing ceiling");
                for(var c:RepairSite.frontFloor())h.assertTrue(kind(f,c,Kind.PUDDLE)?stage(f,c)==2:!at(f,c).isAir(),"the front room ankle deep round the furniture, at "+c);
                h.assertTrue(kind(f,new BlockPos(-2,0,-4),Kind.FALLEN_PLASTER)&&stage(f,new BlockPos(-2,0,-4))==2,"the plaster down in a heap under the burst");
                dinnerArrives(f);
                h.assertTrue(world(f).dinner()==3&&kind(f,RepairSite.BED_TRAY,Kind.TRAY)&&stage(f,RepairSite.BED_TRAY)==1,"dinner on the bed in the front bedroom");
                h.assertTrue(world(f).repairs().equals(List.of("tap","pipe","valve","ceiling")),"the repairs in their order");
                h.assertFalse(f.own(p[0],P).getBoolean("Ready"),"none of it is the end");
                RepairVisit.reset(f.level(P),f.base(P));
                h.assertTrue(stage(f,RepairSite.TAP)==0&&kind(f,RepairSite.SKIRTING,Kind.STAIN_D1)&&stage(f,RepairSite.SKIRTING)==0&&stage(f,RepairSite.BOARD)==0&&stage(f,RepairSite.SAG.get(0))==0&&!kind(f,RepairSite.frontFloor().get(0),Kind.PUDDLE)&&at(f,RepairSite.FALLEN.get(2)).isAir(),"the house put back as it was");}));
    }

    /** From the second leak the doors have swollen: the first try only moves one in its frame, the next opens it. */
    @GameTest(template="empty",batch="repair_visit_doors_stick",timeoutTicks=2400)
    public static void theSwollenDoorsStick(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_door",P);stand(p[0],-.5,0,-6.5);
                h.assertFalse(hand(p[0],RepairSite.KITCHEN_DOOR),"a dry house's doors open");
                RepairVisit.edit(f.in.getServer(),t->t.putInt("Water",2));
                h.assertTrue(hand(p[0],RepairSite.KITCHEN_DOOR),"the swollen door sticks");
                h.assertFalse(hand(p[0],RepairSite.KITCHEN_DOOR),"the next try opens it");
                h.assertTrue(hand(p[0],RepairSite.KITCHEN_DOOR.above()),"the door's top half sticks as the bottom does, again");}));
    }

    /**
     * Four turns of the stopcock under the front step stop the water everywhere at once, and every reader in the house has their ending,
     * the turner named in each account; then, overhead, the towel is wrung twice and once more.
     */
    @GameTest(template="empty",batch="repair_visit_stopcock",timeoutTicks=3000)
    public static void theStopcockEndsItForEveryoneInside(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_turner",P);p[1]=f.player("repair_helper",P);
                stand(p[1],-2.5,0,-11.5);stand(p[0],-.5,4,-9.5);hand(p[0],RepairSite.TAP);dinnerArrives(f);
                stand(p[0],.5,-3,-2.5);
                for(int i=1;i<RepairVisit.TURNS;i++){hand(p[0],RepairSite.STOPCOCK);h.assertFalse(world(f).off(),"turn "+i+" is not the last");}
                hand(p[0],RepairSite.STOPCOCK);
                h.assertTrue(world(f).off()&&stage(f,RepairSite.STOPCOCK)==3,"off at the main");
                for(var q:p){var own=f.own(q,P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(RepairVisit.TURNED)&&own.getString("Turner").equals("repair_turner"),"every reader inside has the ending: "+q.getGameProfile().getName());}
                int was=world(f).water();RepairVisit.spread(f.level(P),f.base(P),RepairVisit.world(f.in.getServer()));h.assertTrue(world(f).water()==was,"the water goes nowhere now");
                var mine=text(RepairTexts.account("repair_turner",f.own(p[0],P)));
                h.assertTrue(mine.contains("took me for the repair person")&&mine.contains("I turned off the tap")&&mine.contains("I went down the coal hole"),"the turner's account: "+mine);
                var theirs=text(RepairTexts.account("repair_helper",f.own(p[1],P)));
                h.assertTrue(theirs.contains("took me for the helper")&&theirs.contains("repair_turner went down the coal hole")&&theirs.contains("Dinner was last served in the front room"),"the helper's account: "+theirs);})
            .thenIdle(RepairVisit.WRING[RepairVisit.WRING.length-1]+5)
            .thenExecute(()->{for(var q:p)h.assertTrue(f.own(q,P).getInt("Wrung")==3,"the towel wrung overhead, twice and once more, for "+q.getGameProfile().getName());}));
    }

    /** A reader who has been further in, with a repair made, who goes out of the front door with the water still running: kept mending. */
    @GameTest(template="empty",batch="repair_visit_kept_mending",timeoutTicks=2400)
    public static void leavingWithTheWaterRunningKeptMending(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_leaver",P);stand(p[0],.5,0,-.8);})
            .thenIdle(12).thenExecute(()->{h.assertFalse(f.own(p[0],P).getBoolean("Ready"),"just in at the door is not leaving");stand(p[0],-2.5,0,-11.5);})
            .thenIdle(12).thenExecute(()->{stand(p[0],-.5,4,-9.5);hand(p[0],RepairSite.TAP);stand(p[0],.5,0,.3);})
            .thenIdle(12).thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(RepairVisit.KEPT),"out of the front door with the water running");
                var account=text(RepairTexts.account("repair_leaver",own));
                h.assertTrue(account.contains("I turned off the tap")&&account.contains("I left by the front door with the water still running"),"the account: "+account);}));
    }
    /** With the water off at the main the doors go back to opening first time, and nothing starts the leaks again, a reload included. */
    @GameTest(template="empty",batch="repair_visit_after_off",timeoutTicks=2400)
    public static void afterTheMainTheHouseSettles(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_settled",P);stand(p[0],-.5,0,-6.5);
                RepairVisit.edit(f.in.getServer(),t->{t.putInt("Water",2);t.putBoolean("Off",true);});
                h.assertFalse(hand(p[0],RepairSite.KITCHEN_DOOR),"the water off, the door opens at the first try");
                var before=RepairVisit.world(f.in.getServer()).copy();
                RepairVisit.clearAll();
                for(int i=0;i<RepairVisit.SPREAD+5;i++)RepairVisit.step(f.in.getServer(),i);
                var after=RepairVisit.world(f.in.getServer());
                h.assertTrue(RepairVisit.water(after)==RepairVisit.water(before)&&after.getInt("Spread")==before.getInt("Spread"),"no leak starts again after a reload");}));
    }

    /** The ending comes with the last turn; the towel wrung overhead is in the account only as far as a reader stayed to hear it. */
    @GameTest(template="empty",batch="repair_visit_heard",timeoutTicks=3000)
    public static void theAccountHoldsOnlyWhatWasHeard(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_stayer",P);p[1]=f.player("repair_goer",P);
                stand(p[1],-2.5,0,-11.5);stand(p[0],.5,-3,-2.5);
                for(int i=0;i<RepairVisit.TURNS;i++)hand(p[0],RepairSite.STOPCOCK);
                h.assertTrue(world(f).off(),"off at the main");
                f.leave(p[1]);})
            .thenIdle(RepairVisit.WRING[0]+3)
            .thenExecute(()->{var mid=text(RepairTexts.account("repair_stayer",f.own(p[0],P)));
                h.assertTrue(mid.contains("someone wrung out a towel")&&!mid.contains("twice"),"read after the first, the account holds the first: "+mid);})
            .thenIdle(RepairVisit.WRING[RepairVisit.WRING.length-1]+5)
            .thenExecute(()->{
                var stayer=f.own(p[0],P);var goer=f.own(p[1],P);
                h.assertTrue(stayer.getBoolean("Ready")&&goer.getBoolean("Ready")&&goer.getString("Outcome").equals(RepairVisit.TURNED),"both have their ending");
                h.assertTrue(stayer.getInt("Wrung")==3&&goer.getInt("Wrung")==0,"heard by the one who stayed only: "+stayer.getInt("Wrung")+" "+goer.getInt("Wrung"));
                var mine=text(RepairTexts.account("repair_stayer",stayer));var theirs=text(RepairTexts.account("repair_goer",goer));
                h.assertTrue(mine.contains("twice, and then once more"),"the stayer's account: "+mine);
                h.assertTrue(theirs.contains("The water stopped everywhere at once")&&!theirs.contains("wrung"),"the goer's account: "+theirs);}));
    }

    /** Carrying dinner the resident goes round nobody and through no shut door: they wait for a reader in the way, open a door, and
     * if the way stays blocked they go round another way; dinner is set out once, where it goes. */
    @GameTest(template="empty",batch="repair_visit_carry",timeoutTicks=3000)
    public static void dinnerIsCarriedRoundPeopleAndThroughDoors(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_tapper",P);p[1]=f.player("repair_in_the_way",P);
                stand(p[1],-.5,0,-6.5);p[1].setNoGravity(true);
                stand(p[0],-.5,4,-9.5);hand(p[0],RepairSite.TAP);
                h.assertTrue(RepairVisit.world(f.in.getServer()).getInt("Carry")>0,"dinner taken up");
                var a=RepairVisit.find(f.level(P),f.base(P));h.assertTrue(a==null||!a.getMainHandItem().isEmpty(),"dinner in their hands");})
            .thenExecuteFor(150,()->{var a=RepairVisit.find(f.level(P),f.base(P));if(a==null)return;
                h.assertTrue(!a.getBoundingBox().intersects(p[1].getBoundingBox()),"never walked into the reader in the way");
                var feet=f.level(P).getBlockState(a.blockPosition());
                h.assertTrue(!(feet.getBlock() instanceof DoorBlock)||feet.getValue(DoorBlock.OPEN),"never through a shut door");})
            .thenExecute(()->h.assertTrue(world(f).dinner()==0,"still waiting for the way to clear"))
            .thenWaitUntil(()->h.assertTrue(world(f).dinner()==1,"gone round, dinner reaches the front room"))
            .thenExecute(()->{
                h.assertTrue(stage(f,RepairSite.LOW_TABLE)==1&&RepairVisit.world(f.in.getServer()).getInt("Carry")==0,"set out once, on the low table");
                var a=RepairVisit.find(f.level(P),f.base(P));h.assertTrue(a!=null&&!a.getBoundingBox().intersects(p[1].getBoundingBox()),"standing clear of the reader");
                h.assertTrue(a.getMainHandItem().isEmpty()&&!a.isNoGravity(),"set down, and on their feet");}));
    }

    /** The towels can all go and the house can still be mended: the resident has another, and a bit of carpet does as well; the
     * stopcock never needs one. */
    @GameTest(template="empty",batch="repair_visit_towels",timeoutTicks=2400)
    public static void aLostTowelIsNotTheEnd(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_towelless",P);
                p[0].getInventory().clearContent();h.assertFalse(holds(p[0],"A tea towel"),"every towel gone");
                stand(p[0],-.5,4,-9.5);hand(p[0],RepairSite.TAP);dinnerArrives(f);
                stand(p[0],-1.5,4,-6.5);hand(p[0],RepairSite.SKIRTING);
                hand(p[0],RepairSite.SKIRTING);h.assertTrue(world(f).water()==1,"nothing to wrap it in");
                var own=f.own(p[0],P);RepairVisit.talk(p[0],RepairVisit.find(f.level(P),f.base(P)),own);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);
                h.assertTrue(holds(p[0],"A tea towel"),"the resident has another");
                var again=f.own(p[0],P);RepairVisit.talk(p[0],RepairVisit.find(f.level(P),f.base(P)),again);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,again);
                int n=0;for(int i=0;i<p[0].getInventory().getContainerSize();i++){var it=p[0].getInventory().getItem(i);if(it.getHoverName().getString().equals("A tea towel"))n+=it.getCount();}
                h.assertTrue(n==1,"one at a time, while one is held: "+n);
                int given=1;for(int i=0;i<6;i++){p[0].getInventory().clearContent();var o=f.own(p[0],P);RepairVisit.talk(p[0],null,o);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,o);if(holds(p[0],"A tea towel"))given++;}
                h.assertTrue(given==RepairVisit.SPARES,"the drawer is not bottomless: "+given);
                p[0].getInventory().clearContent();p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.GREEN_CARPET));
                hand(p[0],RepairSite.SKIRTING);
                h.assertTrue(world(f).water()==2&&stage(f,RepairSite.SKIRTING)==2,"a bit of carpet wraps the split as well");}));
    }

    /** RV-05, "ordinary irritation about wallpaper, dinner or wet napkins; a small act of straightening the table": every so often,
     * while nothing is being carried, the resident says something about their own house to whoever is near and straightens the table;
     * what they say follows how the evening is going, and it never holds up a repair or touches one. */
    @GameTest(template="empty",batch="repair_visit_beats",timeoutTicks=3000)
    public static void theResidentKeepsHouseBetweenTheRepairs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};int[] before={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_near",P);p[1]=f.player("repair_far",P);
                var r=RepairSite.RESIDENT[0];stand(p[0],r.getX()+1.5,r.getY(),r.getZ()+2.5);stand(p[1],.5,4,-12.5);
                for(var q:p)q.setNoGravity(true);
                h.assertTrue(!RepairTexts.beat(0,0,false,0).isEmpty()&&RepairTexts.BEATS_WET.stream().noneMatch(RepairTexts.beat(0,0,false,0)::equals)
                    &&RepairTexts.BEATS_WET.contains(RepairTexts.beat(0,2,false,0)),"the napkins only once there is water");
                h.assertTrue(RepairTexts.BEATS_DINNER.contains(RepairTexts.beat(1,0,false,2)),"and dinner going cold once it has been moved");
                before[0]=RepairVisit.repairs(RepairVisit.world(f.in.getServer())).size();})
            .thenIdle(RepairVisit.BEAT+5)
            .thenExecute(()->{var t=RepairVisit.world(f.in.getServer());
                h.assertTrue(t.getInt("Beats")>=1,"a beat at home: "+t.getInt("Beats"));
                h.assertTrue(f.own(p[0],P).getInt("Beats")>=1&&f.own(p[1],P).getInt("Beats")==0,"heard by the reader near them, not upstairs");
                h.assertTrue(RepairVisit.repairs(t).size()==before[0]&&t.getInt("Carry")==0,"nothing done to the repairs");}));
    }

    /** The stair comes down into the hall just inside the front door; coming down it and crossing the hall, or the front room, is not
     * leaving. Only the doorway itself is. */
    @GameTest(template="empty",batch="repair_visit_hall",timeoutTicks=2400)
    public static void comingDownTheStairAndAcrossTheHallIsNotLeaving(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_crosser",P);stand(p[0],-.5,4,-9.5);hand(p[0],RepairSite.TAP);})
            .thenIdle(12).thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("In")&&world(f).water()==1,"upstairs is further in, and a repair made");stand(p[0],2.5,0,-.7);})
            .thenIdle(12).thenExecute(()->stand(p[0],.5,0,-.7))
            .thenIdle(12).thenExecute(()->stand(p[0],-.5,0,-.7))
            .thenIdle(12).thenExecute(()->{h.assertFalse(f.own(p[0],P).getBoolean("Ready"),"off the stair and across the hall is not out of the door");stand(p[0],-2.5,0,-5.5);})
            .thenIdle(12).thenExecute(()->{h.assertFalse(f.own(p[0],P).getBoolean("Ready"),"nor is the front room");stand(p[0],.5,0,.3);})
            .thenIdle(3).thenExecute(()->h.assertTrue(f.own(p[0],P).getString("Outcome").equals(RepairVisit.KEPT),"the doorway itself is leaving")));
    }

    /** A reader in the front room only, who never went further in, does not keep mending by stepping out, whoever made the repair. */
    @GameTest(template="empty",batch="repair_visit_front_room",timeoutTicks=2400)
    public static void theFrontRoomIsNotFurtherIn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_front",P);stand(p[0],-2.5,0,-4.5);RepairVisit.edit(f.in.getServer(),t->{var l=new net.minecraft.nbt.ListTag();l.add(net.minecraft.nbt.StringTag.valueOf("tap|someone"));t.put("Repairs",l);t.putInt("Water",1);});})
            .thenIdle(12).thenExecute(()->{h.assertFalse(f.own(p[0],P).getBoolean("In"),"deep in the front room is not further in");stand(p[0],.5,0,.3);})
            .thenIdle(3).thenExecute(()->h.assertFalse(f.own(p[0],P).getBoolean("Ready"),"out of the door from the front room only")));
    }

    /** With nobody left inside a house that is off at the main, the next reader finds it put back: the water running, and them the
     * repair person, not somebody's helper. */
    @GameTest(template="empty",batch="repair_visit_late",timeoutTicks=3000)
    public static void aReaderOnTheirOwnAfterTheMainFindsTheWaterRunning(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_early",P);stand(p[0],.5,-3,-2.5);
                for(int i=0;i<RepairVisit.TURNS;i++)hand(p[0],RepairSite.STOPCOCK);
                h.assertTrue(world(f).off()&&f.own(p[0],P).getBoolean("Ready"),"off at the main, and the first reader's ending");
                f.leave(p[0]);p[1]=f.player("repair_late",P);})
            .thenWaitUntil(()->h.assertTrue(!world(f).off()&&world(f).water()==0&&stage(f,RepairSite.STOPCOCK)==0,"the house put back for the reader on their own"))
            .thenExecute(()->{var own=f.own(p[1],P);
                h.assertTrue(own.getBoolean("Met")&&!own.getBoolean("Helper")&&!own.getBoolean("Ready"),"on their own they are the repair person, with the job to do");
                h.assertTrue(RepairVisit.world(f.in.getServer()).getString("Repairer").equals(p[1].getStringUUID()),"the repair person now");}));
    }

    /** A reader who comes in after the main was turned, while somebody is still inside, has their ending at the stopcock; then dinner
     * can be sat down to where it was laid, the resident is downstairs, and the account says so. */
    @GameTest(template="empty",batch="repair_visit_late_company",timeoutTicks=3000)
    public static void aReaderInAfterTheMainWithOthersStillThereHasTheirEnding(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_stays",P);stand(p[0],.5,-3,-2.5);
                for(int i=0;i<RepairVisit.TURNS;i++)hand(p[0],RepairSite.STOPCOCK);
                p[1]=f.player("repair_after",P);
                h.assertTrue(world(f).off(),"still off, with somebody inside");
                h.assertTrue(f.own(p[1],P).getBoolean("Helper")&&!f.own(p[1],P).getBoolean("Ready"),"the helper, come in after");
                stand(p[1],.5,-3,-2.5);hand(p[1],RepairSite.STOPCOCK);
                var own=f.own(p[1],P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(RepairVisit.TURNED)&&own.getString("Turner").equals("repair_stays"),"a hand on the stopcock gives them their ending");
                stand(p[1],-.5,0,-9.5);h.assertTrue(hand(p[1],RepairSite.TABLE),"dinner, where it was laid");
                var account=text(RepairTexts.account("repair_after",f.own(p[1],P)));
                h.assertTrue(f.own(p[1],P).getBoolean("Ate")&&account.contains("repair_stays went down the coal hole")&&account.contains("I sat down to it"),"the account: "+account);})
            .thenWaitUntil(()->{var a=RepairVisit.find(f.level(P),f.base(P));h.assertTrue(a!=null&&a.blockPosition().equals(f.base(P).offset(RepairSite.RESIDENT[1])),"the resident downstairs in the front room");}));
    }

    /** The house's things answer a hand; a towel hangs on the hooks; and nothing of the house's goes out with a reader. */
    @GameTest(template="empty",batch="repair_visit_nothing_leaves",timeoutTicks=2400)
    public static void nothingOfTheHouseLeavesWithAReader(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_goer",P);
                p[0].getInventory().clearContent();stand(p[0],.5,0,-2.5);
                h.assertTrue(hand(p[0],RepairSite.HOOKS)&&holds(p[0],"A tea towel"),"a towel from among the coats");
                stand(p[0],-2.5,0,-12.5);h.assertTrue(hand(p[0],RepairSite.SINK)&&hand(p[0],RepairSite.STOVE),"the sink and the stove answer");
                stand(p[0],-3.5,4,-4.5);h.assertTrue(hand(p[0],RepairSite.DRESSER)&&hand(p[0],RepairSite.BED_HEAD),"the dresser and the bed answer");
                LiteraryVignettes.give(p[0],RepairVisit.broom());h.assertTrue(holds(p[0],"A broom"),"the broom in hand");
                RepairVisit.depart(p[0]);
                h.assertFalse(holds(p[0],"A tea towel")||holds(p[0],"A broom"),"the towel and the broom stay in the house");}));
    }

    /** 0.4.849: the plaster over the hall came down to a block and a half over the stair's second tread: nobody got upstairs, where three of the four repairs are. */
    @GameTest(template="empty",batch="repair_visit_on_foot",timeoutTicks=9000)
    public static void everyRepairIsComeToOnFoot(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->{
            var seq=s.thenExecute(()->{
                // Then as a house stands that an older version built.
                var over=new ArrayList<String>();var wall=new BlockPos(1,4,-2);var worn=at(f,wall);f.level(P).setBlockAndUpdate(f.base(P).offset(wall),RepairSite.mat("bedroom_foot"));
                for(int x=2;x<=3;x++)for(int y=3;y<=4;y++){if(!at(f,new BlockPos(x,y,-2)).isAir())over.add(x+","+y);f.level(P).setBlockAndUpdate(f.base(P).offset(x,y,-2),RepairSite.mat(y==3?"plaster":"paper"));}
                p[0]=f.player("repair_on_foot",P);stand(p[0],.5,0,-1.5);h.assertTrue(over.isEmpty(),"nothing is built over the stair: "+over);
                for(int x=2;x<=3;x++)for(int y=3;y<=4;y++)h.assertTrue(at(f,new BlockPos(x,y,-2)).isAir(),"an older house's plaster is taken down when somebody comes in: "+x+","+y);
                h.assertTrue(at(f,wall).equals(worn)&&worn.getBlock() instanceof LinedWallBlock,"and the wall beside it shows the stair the stair's paper: "+at(f,wall)+", in a new house "+worn);
                // And once more, for whoever saved the game in such a house and comes back to it there.
                for(int x=2;x<=3;x++)f.level(P).setBlockAndUpdate(f.base(P).offset(x,3,-2),RepairSite.mat("plaster"));})
                .thenWaitUntil(()->{for(int x=2;x<=3;x++)h.assertTrue(at(f,new BlockPos(x,3,-2)).isAir(),"it is taken down while somebody is in the house too");});
            seq=Afoot.walk(h,seq,"up the stair to the tap in the bathroom",()->new Afoot(p[0],f.base(P)).find(2.5,4,-7.5).find(-.5,4,-9.5));
            seq=Afoot.walk(h,seq,"to the baseboard in the front bedroom",()->new Afoot(p[0],f.base(P)).find(-1.5,4,-5.5));
            seq=Afoot.walk(h,seq,"down again to the front room and through the kitchen to the yard",()->new Afoot(p[0],f.base(P)).find(2.5,4,-7.5).find(-1.5,0,-2.5).find(.5,0,-9.5).find(.5,0,-18.5));
            double x=RepairSite.HATCH.getX()+.5,z=RepairSite.HATCH.getZ()+.5;
            seq=Afoot.walk(h,seq,"to the coal hole",()->new Afoot(p[0],f.base(P)).find(x,0,z-1)).thenExecute(()->{var plate=f.base(P).offset(RepairSite.HATCH);
                p[0].gameMode.useItemOn(p[0],p[0].serverLevel(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(plate.getCenter(),Direction.UP,plate,false));
                h.assertTrue(at(f,RepairSite.HATCH).getValue(TrapDoorBlock.OPEN),"a hand lifts its plate");});
            seq=Afoot.walk(h,seq,"down it and under the floor to the stopcock",()->new Afoot(p[0],f.base(P)).to(x,-3,z).stooped(x,-3,z+2).stooped(.5,-3,-2.5));
            return Afoot.walk(h,seq,"and up again into the yard",()->new Afoot(p[0],f.base(P)).stooped(x,-3,z+2).stooped(x,-3,z).to(x,0,z).to(x,0,z-1.5));
        });
    }
    @AfterBatch(batch="repair_visit_on_foot") public static void onFootDone(ServerLevel l){close();}

    /** The resident's ways with dinner go through nothing solid: round the kitchen table and its chair and the low table, through the
     * doors, and up the stair tread by tread. */
    @GameTest(template="empty",batch="repair_visit_ways",timeoutTicks=2400)
    public static void theWaysWithDinnerGoThroughNothing(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_watcher",P);stand(p[0],-4.5,4,-12.5);
                var l=f.level(P);var b=f.base(P);RepairSite.lowCeiling(l,b,true);
                for(var d:RepairSite.DOORS){var at=b.offset(d);var st=l.getBlockState(at);if(st.getBlock() instanceof DoorBlock door)door.setOpen(null,l,st,at,true);}
                for(int k=0;k<RepairSite.CARRY.length;k++){var path=RepairSite.CARRY[k];
                    for(int i=1;i<path.length;i++)for(int n=0;n<=20;n++){var feet=path[i-1].lerp(path[i],n/20.0);
                        for(double up:new double[]{.1,1}){var at=new Vec3(b.getX()+feet.x,b.getY()+feet.y+up,b.getZ()+feet.z);
                            h.assertTrue(clear(l,at),"way "+k+" goes through something solid at "+feet+" +"+up+": "+l.getBlockState(BlockPos.containing(at)));}}}}));
    }
    /** The row house is its own: its paper, tiles, boards, linoleum, carpets, plaster, brick and flags, its doors, plate, lamps and stair, its
     * furniture, the one stain and the one bulge, and the backs across the yards; nothing of the cold room's or a stand-in left anywhere in it. */
    @GameTest(template="empty",batch="repair_visit_own_house",timeoutTicks=2400)
    public static void theHouseIsItsOwn(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            java.util.function.BiPredicate<BlockPos,String> mat=(c,n)->at(f,c).is(OrdinaryHallRegistry.repairMaterial(n));
            h.assertTrue(mat.test(new BlockPos(-6,1,-4),"paper")&&mat.test(new BlockPos(-6,1,-12),"kitchen_paper")&&mat.test(new BlockPos(-6,5,-3),"bedroom_paper")&&mat.test(new BlockPos(-3,5,-10),"bath_tile"),"each room hung with its own paper, the bathroom tiled");
            h.assertTrue(mat.test(new BlockPos(-1,-1,-3),"boards")&&mat.test(new BlockPos(-2,-1,-11),"lino")&&mat.test(new BlockPos(-1,3,-3),"bedroom_floor")&&mat.test(new BlockPos(-1,3,-10),"bath_floor")&&mat.test(new BlockPos(2,3,-10),"landing_floor")&&mat.test(new BlockPos(-1,7,-3),"plaster"),"its floors, and its ceilings");
            h.assertTrue(at(f,new BlockPos(-1,4,-3)).isAir(),"the bedroom's carpet is its floor, not laid on it");
            h.assertTrue(mat.test(new BlockPos(1,1,-16),"brick")&&mat.test(new BlockPos(0,-1,-20),"flags")&&mat.test(new BlockPos(0,-4,-5),"crawl_earth")&&mat.test(new BlockPos(-6,5,-20),"far_wall")&&mat.test(new BlockPos(-6,8,-20),"far_roof")&&mat.test(new BlockPos(0,9,-5),"night"),"its brick, its yard, its clay and the backs across the yards");
            h.assertTrue(at(f,RepairSite.KITCHEN_DOOR).is(OrdinaryHallRegistry.REPAIR_DOOR.get())&&at(f,RepairSite.BACK_DOOR).is(OrdinaryHallRegistry.REPAIR_BACK_DOOR.get())&&at(f,RepairSite.PRIVY).is(OrdinaryHallRegistry.REPAIR_PRIVY_DOOR.get())
                &&at(f,RepairSite.HATCH).is(OrdinaryHallRegistry.REPAIR_COAL_PLATE.get())&&at(f,new BlockPos(2,0,-2)).is(OrdinaryHallRegistry.REPAIR_TREADS.get()),"its doors, the coal hole's plate and the carpeted stair");
            h.assertTrue(at(f,new BlockPos(-4,2,-2)).is(OrdinaryHallRegistry.REPAIR_LAMP.get())&&at(f,new BlockPos(-4,2,-17)).is(OrdinaryHallRegistry.REPAIR_YARD_LIGHT.get())&&at(f,RepairSite.GRATING).is(OrdinaryHallRegistry.REPAIR_GRATING.get())&&at(f,new BlockPos(1,-3,-1)).isAir(),"its lamps, the yard's light and the step's grating, which lights the stopcock");
            h.assertTrue(kind(f,RepairSite.STOVE,Kind.COOKER)&&kind(f,RepairSite.SINK,Kind.SINK)&&kind(f,RepairSite.CHAIR,Kind.KITCHEN_CHAIR)&&kind(f,RepairSite.BED_HEAD,Kind.BED)&&kind(f,RepairSite.DRESSER,Kind.DRAWERS)
                &&kind(f,RepairSite.HOOKS,Kind.COAT_STAND)&&kind(f,RepairSite.BIN,Kind.DUSTBIN)&&kind(f,new BlockPos(0,-2,-4),Kind.JOIST)&&kind(f,new BlockPos(-5,-3,-9),Kind.PIPE)&&kind(f,RepairSite.LOW_TABLE,Kind.LOW_TABLE),"its own furniture");
            h.assertTrue(kind(f,new BlockPos(-5,4,-8),Kind.STAIN_A1)&&kind(f,new BlockPos(0,6,-8),Kind.STAIN_F3)&&at(f,new BlockPos(0,6,-8)).getValue(RepairBlock.FACING)==Direction.SOUTH,"the wall one stain, cell by cell, facing into the bedroom");
            var b=f.base(P);var l=f.level(P);var cold=new ArrayList<net.minecraft.world.level.block.Block>();for(var n:ColdRegistry.MATERIAL_NAMES)cold.add(ColdRegistry.material(n));
            cold.addAll(List.of(ColdRegistry.TREADS.get(),net.minecraft.world.level.block.Blocks.OAK_DOOR,net.minecraft.world.level.block.Blocks.BROWN_CARPET,net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CARPET,
                net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR,net.minecraft.world.level.block.Blocks.SPRUCE_SLAB,net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB,net.minecraft.world.level.block.Blocks.COARSE_DIRT,
                net.minecraft.world.level.block.Blocks.CHAIN,net.minecraft.world.level.block.Blocks.LANTERN,net.minecraft.world.level.block.Blocks.COMPOSTER,net.minecraft.world.level.block.Blocks.BLACK_CONCRETE));
            for(int x=RepairSite.WEST;x<=RepairSite.EAST;x++)for(int y=RepairSite.BOTTOM;y<=RepairSite.TOP;y++)for(int z=RepairSite.NORTH;z<=RepairSite.SOUTH;z++){
                var st=l.getBlockState(b.offset(x,y,z));
                h.assertTrue(!(st.getBlock() instanceof ColdBlock)&&!cold.contains(st.getBlock()),"nothing borrowed left at "+x+","+y+","+z+": "+st);}
        }));
    }
    private static boolean clear(ServerLevel l,Vec3 at){
        var pos=BlockPos.containing(at);
        for(var box:l.getBlockState(pos).getCollisionShape(l,pos).toAabbs())if(box.move(pos.getX(),pos.getY(),pos.getZ()).contains(at))return false;
        return true;
    }

    @AfterBatch(batch="repair_visit_logged_off") public static void done18(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_looked_out") public static void done19(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_coming_in") public static void done20(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_broom_back") public static void done21(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_struck_out") public static void done22(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_own_cloth") public static void done23(ServerLevel l){close();}
    @AfterBatch(batch="repair_visit_next_evening") public static void done24(ServerLevel l){close();}

    /** What a reader has been shown since the last look, chat and action bar; the held-back packets let out first. */
    private static List<String> shown(ServerPlayer p){p.connection.resumeFlushing();return NativeTestPlayers.messages(p);}

    /** 0.4.826. A reader who logged off in the house, and comes back after it was put back with its ground still loaded by a friend: the visit begins again. */
    @GameTest(template="empty",batch="repair_visit_logged_off",timeoutTicks=3000)
    public static void aReaderBackInAHousePutBackMeanwhileFindsItGoingOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var id=UUID.randomUUID();
        built(h,f,s->s.thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"repair_logged_off",id);f.players.add(p[0]);f.arrive(p[0],P);stand(p[0],-2.5,0,-11.5);})
            .thenWaitUntil(()->h.assertTrue(RepairVisit.find(f.level(P),f.base(P))!=null,"the resident in the house"))
            .thenExecute(()->{f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);
                for(int i=0;i<=RepairVisit.RESET;i++)RepairVisit.step(f.in.getServer(),i);
                h.assertTrue(!RepairVisit.world(f.in.getServer()).contains("Base")&&RepairVisit.find(f.level(P),f.base(P))==null,"two minutes empty, the house is put back and nobody is in it");
                p[0]=NativeTestPlayers.survival(h,"repair_logged_off",id);f.players.add(p[0]);})
            .thenIdle(5).thenExecute(()->h.assertTrue(LiteraryVignettes.inside(p[0],P),"back where they were, inside it"))
            .thenWaitUntil(()->{h.assertTrue(RepairVisit.world(f.in.getServer()).contains("Base"),"the house goes on round the reader who came back");
                h.assertTrue(RepairVisit.find(f.level(P),f.base(P))!=null,"the resident in it again");}));
    }

    /**
     * 0.4.826. Looking out of the front door after a repair settles nothing for a reader who goes back in: with the water then off at the
     * main, that is the ending of everyone in the house, but for one who has read their account.
     */
    @GameTest(template="empty",batch="repair_visit_looked_out",timeoutTicks=3000)
    public static void aLookOutOfTheDoorDoesNotSettleTheEnding(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};
        built(h,f,s->s.thenExecute(()->{for(int i=0;i<3;i++){p[i]=f.player("repair_look_"+i,P);stand(p[i],-2.5+i*.7,0,-11.5);}})
            .thenIdle(12).thenExecute(()->{stand(p[0],-.5,4,-9.5);h.assertTrue(hand(p[0],RepairSite.TAP),"the tap mended");for(var q:p)stand(q,.5,0,.3);})
            .thenIdle(3).thenExecute(()->{for(var q:p)h.assertTrue(f.own(q,P).getString("Outcome").equals(RepairVisit.KEPT),"out in the doorway with the water running");
                stand(p[2],-1.5,0,-2.5);hand(p[2],RepairSite.HALL_STAND);h.assertTrue(f.own(p[2],P).contains("Original_Ending"),"the third reads their account");p[2].closeContainer();
                // Back in: another repair, and then the real job.
                stand(p[1],-1.5,4,-6.5);p[1].setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);hand(p[1],RepairSite.SKIRTING);p[1].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WHITE_WOOL));hand(p[1],RepairSite.SKIRTING);
                h.assertTrue(world(f).repairs().size()==2,"the pipe wrapped: "+world(f).repairs());
                stand(p[0],.5,-3,-2.5);for(int i=0;i<RepairVisit.TURNS;i++)hand(p[0],RepairSite.STOPCOCK);h.assertTrue(world(f).off(),"off at the main");
                for(int i=0;i<2;i++){var own=f.own(p[i],P);var told=text(RepairTexts.account("repair_look_"+i,own));
                    h.assertTrue(own.getString("Outcome").equals(RepairVisit.TURNED)&&own.getString("Turner").equals("repair_look_0"),"the water went off with them in the house: "+own.getString("Outcome"));
                    h.assertTrue(own.getList("Repairs",net.minecraft.nbt.Tag.TAG_STRING).size()==2&&!told.contains("with the water still running"),"and the account has the later repair and the stopcock: "+told);}
                h.assertTrue(f.own(p[2],P).getString("Outcome").equals(RepairVisit.KEPT),"an account that has been read stays as it was read");}));
    }

    /** 0.4.826. A reader who had been further in on an earlier visit, coming in at the front door with a friend's repair standing, is not leaving. */
    @GameTest(template="empty",batch="repair_visit_coming_in",timeoutTicks=2400)
    public static void comingInAtTheFrontDoorIsNotLeaving(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_again",P);p[1]=f.player("repair_again_friend",P);stand(p[0],-2.5,0,-11.5);})
            .thenIdle(12).thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("In"),"further in than the front room");f.leave(p[0]);stand(p[1],-.5,4,-9.5);h.assertTrue(hand(p[1],RepairSite.TAP),"the friend mends the tap");})
            .thenIdle(3).thenExecute(()->{f.arrive(p[0],P);stand(p[0],.5,0,.3);})
            .thenIdle(5).thenExecute(()->h.assertFalse(f.own(p[0],P).getBoolean("Ready"),"in at the door again, with the visit to come")));
    }

    /** 0.4.826. The broom taken out of its corner and off with a reader who leaves: it is back in the corner for whoever is still inside. */
    @GameTest(template="empty",batch="repair_visit_broom_back",timeoutTicks=2400)
    public static void theBroomIsBackInItsCornerWhenItsReaderHasGone(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_broom",P);p[1]=f.player("repair_broom_friend",P);stand(p[1],-2.5,0,-4.5);stand(p[0],1.5,0,-9.5);
                h.assertTrue(hand(p[0],RepairSite.BROOM)&&holds(p[0],"A broom")&&stage(f,RepairSite.BROOM)==1,"the broom out of its corner");})
            .thenIdle(45).thenExecute(()->{h.assertTrue(stage(f,RepairSite.BROOM)==1&&holds(p[0],"A broom"),"one broom, while they have it");RepairVisit.depart(p[0]);f.leave(p[0]);})
            .thenIdle(45).thenExecute(()->{h.assertFalse(holds(p[0],"A broom"),"it stays in the house");h.assertTrue(stage(f,RepairSite.BROOM)==0,"and stands in its corner again");
                stand(p[1],1.5,0,-9.5);h.assertTrue(hand(p[1],RepairSite.BROOM)&&holds(p[1],"A broom"),"for the one still inside to take");}));
    }

    /** 0.4.826. A reader sent out of the house for striking the resident, by no door, leaves its towel and its broom in it like anybody else. */
    @GameTest(template="empty",batch="repair_visit_struck_out",timeoutTicks=2400)
    public static void nothingOfTheHouseLeavesWithAReaderSentOut(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        Runnable strike=()->{var a=RepairVisit.find(f.level(P),f.base(P));p[0].moveTo(a.position().add(0,0,1));p[0].attack(a);};
        built(h,f,s->{var q=s.thenExecute(()->{p[0]=f.player("repair_struck_out",P);stand(p[0],1.5,0,-9.5);h.assertTrue(hand(p[0],RepairSite.BROOM)&&holds(p[0],"A broom")&&holds(p[0],"A tea towel"),"the house's broom and towel in their hands");})
                .thenWaitUntil(()->h.assertTrue(RepairVisit.find(f.level(P),f.base(P))!=null,"the resident in the house"));
            for(int i=0;i<4;i++)q=q.thenExecute(strike).thenIdle(12);
            return q.thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Interrupted"),"four blows end the visit");
                    // The way out it takes needs the junction, which this world may not have dealt yet; the reader is put out as it puts them.
                    if(LiteraryVignettes.inside(p[0],P))f.leave(p[0]);})
                .thenIdle(5).thenExecute(()->h.assertFalse(holds(p[0],"A tea towel")||holds(p[0],"A broom"),"out of the house, with nothing of it in their hands"));});
    }

    /** 0.4.826. A split wrapped in a reader's own cloth is not wrapped in the towel, on a second look or in the account. */
    @GameTest(template="empty",batch="repair_visit_own_cloth",timeoutTicks=2400)
    public static void aPipeWrappedInTheirOwnClothIsNotInTheTowel(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_cloth",P);p[0].getInventory().clearContent();stand(p[0],-.5,4,-9.5);hand(p[0],RepairSite.TAP);
                stand(p[0],-1.5,4,-6.5);hand(p[0],RepairSite.SKIRTING);p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WHITE_CARPET));hand(p[0],RepairSite.SKIRTING);
                h.assertTrue(stage(f,RepairSite.SKIRTING)==2&&world(f).water()==2,"a bit of carpet does");
                shown(p[0]);hand(p[0],RepairSite.SKIRTING);var look=shown(p[0]);h.assertTrue(!look.isEmpty()&&look.stream().noneMatch(m->m.contains("towel")),"a second look at the pipe: "+look);
                stand(p[0],.5,-3,-2.5);for(int i=0;i<RepairVisit.TURNS;i++)hand(p[0],RepairSite.STOPCOCK);
                var told=text(RepairTexts.account("repair_cloth",f.own(p[0],P)));h.assertTrue(told.contains("split pipe")&&!told.contains("towel"),"the account of it: "+told);}));
    }

    /**
     * 0.4.826. Another evening in the house begins again for a reader who has no ending yet: somebody's helper once, on their own now they
     * are the repair person, greeted at the door and given a towel.
     */
    @GameTest(template="empty",batch="repair_visit_next_evening",timeoutTicks=2400)
    public static void anotherEveningBeginsAgain(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_evening_friend",P);p[1]=f.player("repair_evening",P);h.assertTrue(f.own(p[1],P).getBoolean("Helper"),"somebody's helper, this evening");
                for(var q:p){RepairVisit.depart(q);f.leave(q);}
                for(int i=0;i<=RepairVisit.RESET;i++)RepairVisit.step(f.in.getServer(),i);h.assertFalse(RepairVisit.world(f.in.getServer()).contains("Base"),"the house put back");
                shown(p[1]);f.arrive(p[1],P);var heard=shown(p[1]);
                h.assertTrue(heard.stream().anyMatch(m->m.contains(RepairTexts.WELCOME))&&!f.own(p[1],P).getBoolean("Helper"),"alone the next evening, they are the repair person: "+heard);
                h.assertTrue(holds(p[1],"A tea towel"),"with a towel in their hands");}));
    }
    /** 0.4.854: the water and the plaster come down over a string and an arrow on the floor. Both had kept their own square dry, and an arrow on the wall by the lowest treads was rubbed out every other second. */
    @GameTest(template="empty",batch="repair_visit_left",timeoutTicks=3000)
    public static void theWaterComesOverWhatReadersHaveLeft(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var wall=new BlockPos(3,3,-2);
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("repair_strung",P);var l=f.level(P);var b=f.base(P);
                h.assertTrue(NavigationAids.placeChalk(l,b.offset(wall),Direction.WEST,Direction.NORTH),"an arrow on the wall by the stair");})
            .thenIdle(45).thenExecute(()->{var l=f.level(P);var b=f.base(P);var mark=io.github.knaitoe.theoldesthouse.house.HouseBlocks.CHALK_MARK.get();var wrong=new ArrayList<String>();
                if(!at(f,wall).is(mark))wrong.add("the arrow by the stair is rubbed out");
                var t=RepairVisit.world(f.in.getServer());t.putInt("Water",3);LiteraryVignettes.shared(f.data(),P,t);var left=new ArrayList<BlockPos>();
                for(var c:List.of(RepairSite.FALLEN.get(1),RepairSite.FALLEN.get(3))){h.assertTrue(at(f,c).isAir()&&NavigationAids.placeLine(l,b.offset(c)),"a string on the front room's floor at "+c);left.add(c);}
                for(var c:RepairSite.frontFloor())if(left.size()<4&&at(f,c).isAir()&&!RepairSite.FALLEN.contains(c)&&NavigationAids.placeChalk(l,b.offset(c),Direction.UP,Direction.WEST))left.add(c);h.assertTrue(left.size()==4,"and two arrows on it");
                stand(p[0],-1.5,0,-3.5);p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));hand(p[0],RepairSite.SAG.get(0));h.assertTrue(world(f).water()==4,"the ceiling bursts");
                for(var c:left)if(!kind(f,c,RepairSite.FALLEN.contains(c)?Kind.FALLEN_PLASTER:Kind.PUDDLE))wrong.add("dry at "+c+": "+at(f,c));
                h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));}));
    }
    @AfterBatch(batch="repair_visit_left") public static void theWaterComesOverWhatReadersHaveLeftDone(ServerLevel l){close();}
}
