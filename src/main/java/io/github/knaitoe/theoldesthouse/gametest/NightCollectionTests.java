package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.809, The Night Collection (docs/NIGHT_COLLECTION_0_4_809.md, from docs/design/specs/2026-12-07-three-vignettes-design.md):
 * the street built with every bin and thing put out by its porch; a stop's round, the gate opened and shut and the bin back by the porch
 * at numbers 1 to 4 and left at the kerb at 5 to 7, the porch light going out when something answers; number 4's window asking only the
 * first reader; the three bins brought back and the alley; "Mind your back"; a panel opened while both collectors are up the path, the
 * stare, the pull, the truck stopped for good; walking away; two readers.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration")
@PrefixGameTestTemplate(false)
public final class NightCollectionTests {
    private NightCollectionTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.NIGHT_COLLECTION;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+CollectionSite.WEST,b.getY()+CollectionSite.BOTTOM,b.getZ()+CollectionSite.NORTH,b.getX()+CollectionSite.EAST+1,b.getY()+CollectionSite.TOP+1,b.getZ()+CollectionSite.SOUTH+1);}
    private static net.minecraft.world.level.block.state.BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.level(P).getBlockState(f.base(P).offset(rel));}
    private static net.minecraft.world.level.block.Block mat(String name){return OrdinaryHallRegistry.collectionMaterial(name);}
    private static boolean bin(LiteraryTests.Fixture f,BlockPos rel){return CollectionBlock.is(at(f,rel),CollectionBlock.Kind.BIN);}
    private static boolean gateOpen(LiteraryTests.Fixture f,int k){var s=at(f,CollectionSite.gate(k));return s.getBlock() instanceof FenceGateBlock&&s.getValue(FenceGateBlock.OPEN);}
    private static int light(LiteraryTests.Fixture f,int k){return CollectionBlock.stage(at(f,CollectionSite.porchLight(k)));}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the street is resident"))
            .thenExecute(()->f.build(P))).thenSucceed();
    }
    private static net.minecraft.nbt.CompoundTag world(LiteraryTests.Fixture f){return NightCollection.world(f.in.getServer());}
    /** The truck put on its way to a stop, a step short of it. */
    private static GameTestSequence toStop(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence s,int k){
        return s.thenExecute(()->NightCollection.edit(f.in.getServer(),t->{t.putInt("Stop",k);t.putBoolean("AtStop",false);t.putBoolean("Going",true);t.putDouble("Nose",CollectionSite.stopNose(k)+NightCollection.DRIVE/2);}))
            .thenWaitUntil(()->{var t=world(f);h.assertTrue(t.getBoolean("AtStop")&&t.getInt("Stop")==k,"the truck at number "+(k+1));});
    }
    private static GameTestSequence clock(LiteraryTests.Fixture f,GameTestSequence s,double c){return s.thenExecute(()->NightCollection.edit(f.in.getServer(),t->t.putDouble("Clock",c)));}
    /** The stop gone through to its end and the truck off toward the next. */
    private static GameTestSequence finish(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence s,int k){
        return s.thenExecute(()->NightCollection.hurry(f.in.getServer())).thenWaitUntil(()->{var t=world(f);h.assertTrue(t.getInt("Stop")==k+1&&!t.getBoolean("AtStop"),"the truck gone on from number "+(k+1));});
    }
    private static void stand(ServerPlayer p,double x,double y,double z){var b=LiteraryVignettes.base(p,P);p.teleportTo(p.serverLevel(),b.getX()+x,b.getY()+y,b.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);}
    private static boolean hand(ServerPlayer p,BlockPos rel){var at=LiteraryVignettes.base(p,P).offset(rel);var e=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.UP,at,false));NeoForge.EVENT_BUS.post(e);return e.isCanceled();}
    private static String text(ItemStack book){return String.join(" ",book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}
    /** What a reader has been shown since the last look, chat and action bar; the held-back packets let out first. */
    private static List<String> shown(ServerPlayer p){p.connection.resumeFlushing();return NativeTestPlayers.messages(p);}
    /** On the pavement a few steps east of a house's path: near enough to hear the hopper, out of the collectors' way. */
    private static void watch(ServerPlayer p,int k){stand(p,CollectionSite.path(k)+5.5,0,-8.5);}
    private static void alley(ServerPlayer p){stand(p,CollectionSite.ALLEY_X0+1.5,0,-20.5);}

    @AfterBatch(batch="collection_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="collection_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="collection_stop") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="collection_kerb") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="collection_window") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="collection_favor") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="collection_mind") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="collection_panel") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="collection_walked") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="collection_two_panel") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="collection_bound") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="collection_parked") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="collection_pending") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="collection_two_openers") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="collection_patience") public static void done14(ServerLevel l){close();}
    @AfterBatch(batch="collection_clock") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="collection_enclosed") public static void done16(ServerLevel l){close();}
    @AfterBatch(batch="collection_alley_glance") public static void done17(ServerLevel l){close();}
    @AfterBatch(batch="collection_early_pull") public static void done18(ServerLevel l){close();}
    @AfterBatch(batch="collection_ahead") public static void done19(ServerLevel l){close();}
    @AfterBatch(batch="collection_step_aside") public static void done20(ServerLevel l){close();}
    @AfterBatch(batch="collection_hands") public static void done21(ServerLevel l){close();}
    @AfterBatch(batch="collection_halted") public static void done22(ServerLevel l){close();}
    @AfterBatch(batch="collection_materials") public static void done23(ServerLevel l){close();}

    /** The place, its notice and its account, its door, and the depth and the yard it is dealt from. */
    @GameTest(template="empty",batch="collection_wired",timeoutTicks=400)
    public static void placeIsWiredAndDealtFromDepthSixAfterTheYard(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("night_collection")==P&&LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story");
        h.assertTrue(LiteraryRooms.source(P).equals(CollectionSite.SOURCE)&&LiteraryRooms.ending(P).equals(CollectionSite.ENDING),"the notice on the first lamp, the account in the alley");
        var notice=text(LiteraryTexts.source(P));
        h.assertTrue(notice.contains("WASTE COLLECTION")&&notice.contains("at night"),"the notice: "+notice);
        h.assertTrue(!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("truck"),"a hint that does not name the truck");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<8;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertFalse(NightCollection.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt deep down to a reader who never crossed the yard");
        var shallow=UUID.randomUUID();for(int i=0;i<5;i++)d.pushReturn(shallow,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        d.visit(shallow,YardCrossings.ORDINARY.get(0));d.visit(id,YardCrossings.ORDINARY.get(0));
        h.assertFalse(NightCollection.dealable(d,shallow),"not dealt at depth five");
        h.assertTrue(NightCollection.dealable(d,id),"dealt from depth six to a reader who has crossed the yard");
        h.assertTrue(WitnessAccount.Story.of("night_collection")==WitnessAccount.Story.NIGHT_COLLECTION&&WitnessAccount.Story.NIGHT_COLLECTION.kind.equals("understanding"),"a Witness source of the understanding kind");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.NIGHT_COLLECTION,"its own door");
        h.succeed();
    }

    /** The street: road, kerb, pavement, seven houses with their gates shut, a bin and a thing put out by every porch, every porch light on. */
    @GameTest(template="empty",batch="collection_built",timeoutTicks=2400)
    public static void theStreetIsBuiltWithEverythingPutOut(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            h.assertTrue(CollectionBlock.is(at(f,CollectionSite.SOURCE),CollectionBlock.Kind.CABLE_TIE_NOTICE)&&CollectionBlock.is(at(f,CollectionSite.ENDING),CollectionBlock.Kind.WALL_NOTICE),"the notice on the lamp, the account on the alley wall");
            h.assertTrue(at(f,new BlockPos(0,-1,-4)).is(mat("tarmac"))&&at(f,new BlockPos(0,-1,-6)).is(mat("tarmac_line")),"the road, up to the curb");
            h.assertTrue(at(f,new BlockPos(0,-1,CollectionSite.KERB)).is(mat("kerb"))&&at(f,new BlockPos(0,-1,-8)).is(mat("paving")),"the curb and the pavement");
            for(int k=0;k<CollectionSite.HOUSES;k++){
                h.assertTrue(bin(f,CollectionSite.binHome(k))&&CollectionBlock.is(at(f,CollectionSite.itemHome(k)),CollectionBlock.PUT_OUT[k]),"number "+(k+1)+"'s bin and "+CollectionBlock.PUT_OUT[k]+" by the porch");
                h.assertTrue(at(f,CollectionSite.gate(k)).getBlock() instanceof FenceGateBlock&&!gateOpen(f,k),"number "+(k+1)+"'s gate shut");
                h.assertTrue(light(f,k)==1,"number "+(k+1)+"'s porch light on");
                h.assertTrue(at(f,CollectionSite.kerbSpot(k)).isAir(),"nothing at number "+(k+1)+"'s kerb");
            }
            h.assertTrue(CollectionBlock.stage(at(f,CollectionSite.WINDOW))==0,"number 4's window dark");
            h.assertTrue(at(f,CollectionSite.ONWARD.below()).is(mat("alley_setts")),"the alley underfoot");
        }));
    }

    /**
     * Number 1: the gate opened, the bin taken and tipped, the thing put out thrown in, and when the hopper shuts something answers and the
     * porch light goes out; the bin goes back by the porch and the gate is shut after them.
     */
    @GameTest(template="empty",batch="collection_stop",timeoutTicks=3000)
    public static void aStopsRoundPutsTheBinBackAndShutsTheGate(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_round",P);watch(p[0],0);}),0);
            q=clock(f,q,NightCollection.when(0,NightCollection.OPEN)+1).thenIdle(3).thenExecute(()->h.assertTrue(gateOpen(f,0),"the gate open"));
            q=clock(f,q,NightCollection.when(0,NightCollection.TAKE_BIN)+1).thenIdle(3).thenExecute(()->h.assertFalse(bin(f,CollectionSite.binHome(0)),"the bin taken"));
            q=clock(f,q,NightCollection.when(0,NightCollection.HOPPER)+1).thenIdle(3).thenExecute(()->{
                h.assertTrue(light(f,0)==0,"the porch light gone out");h.assertTrue(f.own(p[0],P).getBoolean("Heard"),"they heard it answer");
                h.assertTrue(at(f,CollectionSite.itemHome(0)).isAir(),"the bag thrown in");});
            return finish(h,f,q,0).thenExecute(()->{h.assertTrue(bin(f,CollectionSite.binHome(0))&&at(f,CollectionSite.kerbSpot(0)).isAir(),"the bin back by the porch");
                h.assertTrue((f.own(p[0],P).getInt("Rounds")&1)!=0,"they saw the stop end");
                h.assertFalse(gateOpen(f,0),"the gate shut after them");
                for(var c:CollectionSite.footprint(0))h.assertFalse(at(f,c).is(Blocks.BARRIER),"the truck's stand cleared at "+c);});});
    }

    /** At numbers 5 to 7 the empty bin is left at the kerb. */
    @GameTest(template="empty",batch="collection_kerb",timeoutTicks=3000)
    public static void theLastThreeBinsAreLeftAtTheKerb(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        h.assertTrue(!NightCollection.kerb(3)&&NightCollection.kerb(4)&&NightCollection.kerb(6),"numbers 5, 6 and 7");
        built(h,f,s->finish(h,f,toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_kerb",P);watch(p[0],4);}),4),4)
            .thenExecute(()->{h.assertTrue(bin(f,CollectionSite.kerbSpot(4))&&!bin(f,CollectionSite.binHome(4)),"number 5's bin left at the kerb");
                h.assertTrue((world(f).getInt("Kerb")&(1<<4))!=0,"remembered as left");h.assertFalse(gateOpen(f,4),"the gate still shut after them");}));
    }

    /** The first reader along number 4's pavement is asked from the window; nobody after them is. */
    @GameTest(template="empty",batch="collection_window",timeoutTicks=2400)
    public static void numberFoursWindowAsksOnlyTheFirstReader(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_asked",P);p[1]=f.player("collection_after",P);stand(p[0],CollectionSite.path(3)+3.5,0,-8.5);}).thenIdle(3)
            .thenExecute(()->{var t=world(f);h.assertTrue(t.getBoolean("Asked")&&t.getString("AskedBy").equals(p[0].getStringUUID()),"asked from the window");
                h.assertTrue(CollectionBlock.stage(at(f,CollectionSite.WINDOW))==2,"the sash up");h.assertTrue(f.own(p[0],P).getBoolean("Asked"),"they were asked");
                h.assertTrue(Talk.waiting(p[0],NightCollection.WINDOW_TALK),"they can answer");
                Talk.choose(p[0],CollectionTexts.WHICH);
                h.assertTrue(f.own(p[0],P).getString("Answered").equals("which")&&CollectionBlock.stage(at(f,CollectionSite.WINDOW))==0,"asked which ones, and the window shut");
                watch(p[0],0);stand(p[1],CollectionSite.path(3)+2.5,0,-8.5);}).thenIdle(3)
            .thenExecute(()->{h.assertFalse(f.own(p[1],P).getBoolean("Asked")||Talk.waiting(p[1],NightCollection.WINDOW_TALK),"nobody asks the second reader");
                var account=text(CollectionTexts.account("collection_asked",f.own(p[0],P)));h.assertTrue(account.contains("Five, six and seven"),"the account: "+account);
                alley(p[1]);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[1],P);h.assertTrue(own.getBoolean("StreetAsked"),"the second reader knows somebody was asked");
                var account=text(CollectionTexts.account("collection_after",own));h.assertTrue(account.contains("Somebody at number 4 had asked"),"the second reader's account: "+account);}));
    }

    /** Numbers 5, 6 and 7's bins wheeled back up their paths: number 4's light goes on and off, and the alley is done_the_favor. */
    @GameTest(template="empty",batch="collection_favor",timeoutTicks=2400)
    public static void theThreeBinsBroughtBackAreTheFavor(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->{var q=s.thenExecute(()->{p[0]=f.player("collection_favor",P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));
                for(int k=4;k<7;k++){f.level(P).setBlock(f.base(P).offset(CollectionSite.binHome(k)),Blocks.AIR.defaultBlockState(),3);
                    f.level(P).setBlock(f.base(P).offset(CollectionSite.kerbSpot(k)),CollectionBlock.of(CollectionBlock.Kind.BIN,Direction.SOUTH),3);}});
            for(int k=4;k<7;k++){int n=k;
                q=q.thenExecute(()->{stand(p[0],CollectionSite.path(n)-1.5,0,-8.5);h.assertTrue(hand(p[0],CollectionSite.kerbSpot(n)),"a hand on number "+(n+1)+"'s bin");
                    h.assertTrue(at(f,CollectionSite.kerbSpot(n)).isAir(),"the bin lifted from the kerb");stand(p[0],CollectionSite.path(n)-1.5,0,-13.5);})
                    .thenIdle(2).thenExecute(()->{h.assertTrue(hand(p[0],CollectionSite.binHome(n).below()),"set down");h.assertTrue(bin(f,CollectionSite.binHome(n)),"number "+(n+1)+"'s bin back by its porch");});}
            return q.thenExecute(()->{h.assertTrue(world(f).getBoolean("Favor")&&CollectionBlock.stage(at(f,CollectionSite.WINDOW))==1,"number 4's light on");
                    h.assertTrue(f.own(p[0],P).getInt("Bins")==3,"three bins");alley(p[0]);}).thenIdle(3)
                .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(NightCollection.FAVOR),"done the favor");
                    h.assertTrue(text(CollectionTexts.account("collection_favor",own)).contains("The three bins were back"),"the account");})
                .thenIdle(70).thenExecute(()->h.assertTrue(CollectionBlock.stage(at(f,CollectionSite.WINDOW))==0,"and off again"));});
    }

    /** A reader in a walking collector's way: "Mind your back," and the round waits until they move. */
    @GameTest(template="empty",batch="collection_mind",timeoutTicks=3000)
    public static void aReaderInTheWayIsToldToMindTheirBack(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_mind",P);stand(p[0],CollectionSite.path(0)+.5,0,-8.5);}),0)
            .thenIdle(20).thenExecute(()->{var t=world(f);h.assertTrue(t.getBoolean("Waiting")&&t.getDouble("Clock")<5,"the round waits: "+t.getDouble("Clock"));
                var minded=t.getList("Minded",Tag.TAG_STRING);h.assertTrue(minded.size()==1&&minded.getString(0).equals(p[0].getStringUUID()),"told once");
                watch(p[0],0);}).thenIdle(20)
            .thenExecute(()->{var t=world(f);h.assertTrue(!t.getBoolean("Waiting")&&t.getDouble("Clock")>10,"and goes on: "+t.getDouble("Clock"));}));
    }

    /**
     * While both collectors are up the path a panel opens on the dark; a reader pulls and something goes past them. The collector coming
     * back shuts the panel and looks at them; the stop goes slowly after; at its end the truck does not move on; the alley is
     * let_something_out.
     */
    @GameTest(template="empty",batch="collection_panel",timeoutTicks=4000)
    public static void aPanelOpenedAndSomethingPulledOutStopsTheTruck(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        double up=NightCollection.bothUp(0);
        h.assertTrue(up>0&&NightCollection.bothUpFor(0)>=40,"a time when both are up the path, two seconds or more: "+up+" for "+NightCollection.bothUpFor(0));
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_panel",P);watch(p[0],0);}),0).thenExecute(()->stand(p[0],CollectionSite.panel(0,0).getX()+.5,0,-7.5));
            q=q.thenExecute(()->{h.assertTrue(hand(p[0],CollectionSite.panel(0,0)),"a hand on the panel");h.assertTrue((world(f).getInt("Panels")&1)==0,"latched while they are out on the pavement");});
            q=clock(f,q,up+1).thenIdle(1).thenExecute(()->{
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0)),"a hand on the panel");
                h.assertTrue(CollectionBlock.stage(at(f,CollectionSite.panel(0,0)))==1&&f.own(p[0],P).getInt("Opened")==1,"open on the dark: clock "+world(f).getDouble("Clock")+" waiting "+world(f).getBoolean("Waiting")+" at "+Arrays.toString(NightCollection.collectorsAt(f.in.getServer()))+" panels "+world(f).getInt("Panels")+" block "+at(f,CollectionSite.panel(0,0)));
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&Talk.waiting(p[0],NightCollection.PANEL_TALK),"a hand in the dark, and a choice");
                Talk.choose(p[0],CollectionTexts.PULL);
                var own=f.own(p[0],P);h.assertTrue(own.getInt("Pulled")==1&&world(f).getBoolean("Halt"),"pulled, and the truck will stop");
                h.assertTrue(p[0].getInventory().items.stream().anyMatch(i->i.has(DataComponents.CUSTOM_NAME)&&i.getHoverName().getString().equals(CollectionTexts.KEPT[0])),"left holding "+CollectionTexts.KEPT[0]);
                NightCollection.pull(p[0],0);h.assertTrue(f.own(p[0],P).getInt("Pulled")==1,"nothing more from the same panel");});
            q=q.thenWaitUntil(()->h.assertTrue(world(f).getInt("Stare")>0,"a collector comes back"))
                .thenExecute(()->{h.assertTrue(CollectionBlock.stage(at(f,CollectionSite.panel(0,0)))==0,"and shuts it");h.assertTrue(f.own(p[0],P).getBoolean("Seen"),"and looks at them");
                    h.assertTrue(world(f).getBoolean("SlowNext"),"the next stop slow");});
            return q.thenExecute(()->NightCollection.hurry(f.in.getServer())).thenWaitUntil(()->h.assertTrue(world(f).getBoolean("Halted"),"the truck stopped for good"))
                .thenExecute(()->NightCollection.hurry(f.in.getServer())).thenIdle(20)
                .thenExecute(()->{var t=world(f);h.assertTrue(t.getInt("Stop")==0&&t.getBoolean("Halted"),"it does not move on");alley(p[0]);}).thenIdle(3)
                .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(NightCollection.LET_OUT),"let something out");
                    var account=text(CollectionTexts.account("collection_panel",own));h.assertTrue(account.contains("something went out past me")&&account.contains("did not move on"),"the account: "+account);});});
    }

    /** Into the alley with nothing done: walked_away, for that reader only; another who brought the bins back has the favor. */
    @GameTest(template="empty",batch="collection_walked",timeoutTicks=2400)
    public static void walkingAwayIsEachReadersOwn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_walk",P);p[1]=f.player("collection_stay",P);alley(p[0]);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(NightCollection.WALKED),"walked away");
                h.assertFalse(f.own(p[1],P).getBoolean("Ready"),"the other is still on the street");
                h.assertTrue(text(CollectionTexts.account("collection_walk",own)).contains("while the truck was still working"),"the account");
                f.click(p[0],P,CollectionSite.ENDING);h.assertTrue(f.own(p[0],P).contains("Original_Ending"),"and they read it");
                NightCollection.edit(f.in.getServer(),t->t.putBoolean("Favor",true));alley(p[1]);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[1],P).getString("Outcome").equals(NightCollection.FAVOR),"the other has the favor");
                h.assertTrue(f.own(p[0],P).getString("Outcome").equals(NightCollection.WALKED),"and the first still walked away");}));
    }

    /**
     * Two readers at a panel: the one who opened it is the one the collector looks at, even with the other nearer him; the other's
     * account does not say they left it open. Pulling after the first has, nothing comes to the second's hand.
     */
    @GameTest(template="empty",batch="collection_two_panel",timeoutTicks=4000)
    public static void theCollectorLooksAtWhoeverOpenedThePanel(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};double up=NightCollection.bothUp(0);
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_opener",P);p[1]=f.player("collection_bystander",P);watch(p[0],0);watch(p[1],0);}),0)
                .thenExecute(()->stand(p[0],CollectionSite.panel(0,0).getX()+.5,0,-7.5));
            q=clock(f,q,up+1).thenIdle(1).thenExecute(()->{
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&CollectionBlock.stage(at(f,CollectionSite.panel(0,0)))==1,"the first reader opens it");
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&Talk.waiting(p[0],NightCollection.PANEL_TALK),"and reaches in");
                stand(p[1],CollectionSite.panel(0,0).getX()+.5,0,-7.5);
                h.assertTrue(hand(p[1],CollectionSite.panel(0,0))&&Talk.waiting(p[1],NightCollection.PANEL_TALK),"the second reaches in too");
                Talk.choose(p[0],CollectionTexts.PULL);Talk.choose(p[1],CollectionTexts.PULL);
                h.assertTrue(f.own(p[0],P).getInt("Pulled")==1&&f.own(p[1],P).getInt("Pulled")==0,"only the first pull brings anything");
                // The second stands near the gate, out of the collectors' way; the opener is further back along the pavement.
                stand(p[1],CollectionSite.path(0)+4,0,-8.5);stand(p[0],CollectionSite.path(0)+9,0,-8.5);});
            return q.thenWaitUntil(()->h.assertTrue(world(f).getInt("Stare")>0,"a collector comes back"))
                .thenExecute(()->{var t=world(f);h.assertTrue(t.getString("StareAt").equals(p[0].getStringUUID()),"he looks at the one who opened it");
                    h.assertTrue(f.own(p[0],P).getBoolean("Seen")&&!f.own(p[1],P).getBoolean("Seen"),"only they were seen");
                    var own=f.own(p[1],P);own.putBoolean("Seen",true);
                    h.assertTrue(text(CollectionTexts.account("collection_bystander",own)).contains("a panel somebody had left open"),"a reader who never opened it is not said to have");});});
    }

    /**
     * A reply belongs to the panel it was offered at: walked away from, or shut and opened again by someone else meanwhile, a late
     * "Pull" brings nothing out and does not stop the truck.
     */
    @GameTest(template="empty",batch="collection_bound",timeoutTicks=4000)
    public static void aLatePullAtAPanelNoLongerInReachBringsNothing(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};double up=NightCollection.bothUp(0);
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_late",P);p[1]=f.player("collection_other",P);watch(p[0],0);watch(p[1],0);}),0)
                .thenExecute(()->stand(p[0],CollectionSite.panel(0,0).getX()+.5,0,-7.5));
            return clock(f,q,up+1).thenIdle(1).thenExecute(()->{
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&hand(p[0],CollectionSite.panel(0,0))&&Talk.waiting(p[0],NightCollection.PANEL_TALK),"open, and a hand in");
                stand(p[0],CollectionSite.path(0)+14,0,-8.5);Talk.choose(p[0],CollectionTexts.PULL);
                h.assertTrue(f.own(p[0],P).getInt("Pulled")==0&&!world(f).getBoolean("Halt"),"pulled from up the street: nothing");
                stand(p[0],CollectionSite.panel(0,0).getX()+.5,0,-7.5);
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&Talk.waiting(p[0],NightCollection.PANEL_TALK),"back, and a hand in again");
                NightCollection.edit(f.in.getServer(),t->NightCollection.shutPanels(f.level(P),f.base(P),t,0));
                stand(p[1],CollectionSite.panel(0,0).getX()+.5,0,-7.5);
                h.assertTrue(hand(p[1],CollectionSite.panel(0,0))&&CollectionBlock.stage(at(f,CollectionSite.panel(0,0)))==1,"shut, and opened again by the other");
                Talk.choose(p[0],CollectionTexts.PULL);
                h.assertTrue(f.own(p[0],P).getInt("Pulled")==0&&!world(f).getBoolean("Halt"),"the first reader's old reply brings nothing");});});
    }

    /** The truck does not park on anyone: with a reader where it stands at a stop, it waits by the kerb until they step out. */
    @GameTest(template="empty",batch="collection_parked",timeoutTicks=3000)
    public static void theTruckDoesNotParkOnAnyone(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};BlockPos[] cell={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_road",P);
                for(var c:CollectionSite.footprint(0))if(!CollectionSite.panel(0,0).equals(c)&&!CollectionSite.panel(0,1).equals(c)&&(cell[0]==null||c.getY()<cell[0].getY()))cell[0]=c;
                stand(p[0],cell[0].getX()+.5,cell[0].getY(),cell[0].getZ()+.5);p[0].setNoGravity(true);
                NightCollection.edit(f.in.getServer(),t->{t.putInt("Stop",0);t.putBoolean("AtStop",false);t.putBoolean("Going",true);t.putDouble("Nose",CollectionSite.stopNose(0)+NightCollection.DRIVE/2);});})
            .thenIdle(60)
            .thenExecute(()->{h.assertTrue(!world(f).getBoolean("AtStop")&&!at(f,cell[0]).is(net.minecraft.world.level.block.Blocks.BARRIER),"it does not park on them: stop "+world(f).getInt("Stop")+" at "+world(f).getBoolean("AtStop")+" nose "+world(f).getDouble("Nose"));
                stand(p[0],CollectionSite.path(0)+5.5,0,-8.5);})
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("AtStop")&&world(f).getInt("Stop")==0,"it parks once they are out of the way: stop "+world(f).getInt("Stop")))
            .thenExecute(()->{for(var c:CollectionSite.footprint(0))h.assertTrue(at(f,c).is(net.minecraft.world.level.block.Blocks.BARRIER)||CollectionBlock.is(at(f,c),CollectionBlock.Kind.PANEL),"the whole truck is solid: "+c);}));
    }

    /**
     * An evening left long enough is put back whole or not at all: with the street not loaded, its record is kept and marked rather than
     * wiped over things still standing; with a reader back and the street loaded, it is put back first and they arrive on a fresh one.
     */
    @GameTest(template="empty",batch="collection_pending",timeoutTicks=2400)
    public static void anEveningThatCannotBePutBackYetWaitsToBe(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{
            var far=new AABB(29_000_000,0,29_000_000,29_000_040,10,29_000_040);var t=new net.minecraft.nbt.CompoundTag();t.putInt("Stop",3);boolean[] ran={false};
            h.assertTrue(!SceneReset.ready(f.level(P),far)&&!SceneReset.due(f.level(P),far,t,()->ran[0]=true)&&!ran[0]&&SceneReset.pending(t)&&t.getInt("Stop")==3,"not loaded: kept, and marked");
            h.assertTrue(SceneReset.ready(f.level(P),box(f)),"the street is loaded");
            p[0]=f.player("collection_back",P);watch(p[0],0);
            NightCollection.edit(f.in.getServer(),w->{w.putInt("Stop",3);w.putDouble("Nose",-40);w.putBoolean("Gone",true);w.putBoolean(SceneReset.PENDING,true);});
            NightCollection.step(f.in.getServer(),1);
            var w=world(f);
            h.assertTrue(!SceneReset.pending(w)&&w.getInt("Stop")==0&&!w.getBoolean("Gone")&&w.getDouble("Nose")==CollectionSite.START_NOSE&&w.getLong("Base")==f.base(P).asLong(),
                "put back, and the reader on a fresh evening: "+w);}));
    }
    /** Two readers open the two panels: the collector who comes back looks at whoever opened the panel on his side, and only their
     *  account says he looked at them; each says they opened a panel. */
    @GameTest(template="empty",batch="collection_two_openers",timeoutTicks=4000)
    public static void eachPanelKeepsWhoOpenedIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};double up=NightCollection.bothUp(0);
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_left",P);p[1]=f.player("collection_right",P);watch(p[0],0);watch(p[1],0);}),0);
            q=clock(f,q,up+1).thenIdle(1).thenExecute(()->{
                for(int w=0;w<2;w++){stand(p[w],CollectionSite.panel(0,w).getX()+.5,0,-7.5);
                    h.assertTrue(hand(p[w],CollectionSite.panel(0,w))&&CollectionBlock.stage(at(f,CollectionSite.panel(0,w)))==1,"reader "+w+" opens panel "+w);}
                watch(p[0],0);watch(p[1],0);stand(p[1],CollectionSite.path(0)+7.5,0,-8.5);});
            return q.thenWaitUntil(()->h.assertTrue(world(f).getInt("Stare")>0,"a collector comes back"))
                .thenExecute(()->{var t=world(f);int who=t.getInt("StareBy");var opener=p[who];var other=p[1-who];
                    h.assertTrue(t.getString("StareAt").equals(opener.getStringUUID()),"collector "+who+" looks at who opened the panel on his side");
                    h.assertTrue(f.own(opener,P).getBoolean("Seen")&&!f.own(other,P).getBoolean("Seen"),"only they were seen");
                    var mine=text(CollectionTexts.account(opener.getGameProfile().getName(),f.own(opener,P)));var theirs=text(CollectionTexts.account(other.getGameProfile().getName(),f.own(other,P)));
                    h.assertTrue(mine.contains("shut the panel I had left open"),"the one looked at: "+mine);
                    h.assertTrue(theirs.contains("I opened a panel")&&!theirs.contains("looked at me"),"the other opener: "+theirs);});});
    }

    /** A reader who stays in a collector's way is not waited on for ever: after a while he goes round them, and the stop goes on to its end. */
    @GameTest(template="empty",batch="collection_patience",timeoutTicks=4000)
    public static void aReaderInTheWayCannotHoldTheEveningUp(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_stands",P);stand(p[0],CollectionSite.path(0)+.5,0,-8.5);p[0].setNoGravity(true);}),0)
            .thenIdle(20).thenExecute(()->h.assertTrue(world(f).getBoolean("Waiting"),"he waits at first"))
            .thenIdle(NightCollection.PATIENCE+40).thenExecute(()->{var t=world(f);h.assertTrue(t.getDouble("Clock")>10,"and then goes round them: "+t.getDouble("Clock"));})
            .thenWaitUntil(()->h.assertTrue(world(f).getInt("Stop")==1,"the stop goes on to its end")));
    }

    /** NC-05, "vary timing of voices and panel responses": the first stop answers at once, so the street is learned; after that, each
     * stop keeps its own pause between the hopper shutting and what answers, and the porch light goes off with the answer, not before. */
    @GameTest(template="empty",batch="collection_rhythm",timeoutTicks=4000)
    public static void eachStopAnswersInItsOwnTime(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int k=3;
        h.assertTrue(NightCollection.ANSWER_AFTER[0]==0&&NightCollection.PANEL_AFTER[0]==0,"the first stop answers at once");
        h.assertTrue(java.util.Arrays.stream(NightCollection.ANSWER_AFTER).distinct().count()>=5&&java.util.Arrays.stream(NightCollection.PANEL_AFTER).distinct().count()>=5,"and the stops are not all alike");
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_rhythm",P);watch(p[0],k);}),k);
            q=clock(f,q,NightCollection.when(k,NightCollection.HOPPER)+1).thenIdle(3).thenExecute(()->{
                h.assertTrue(light(f,k)!=0&&!f.own(p[0],P).getBoolean("Heard"),"the hopper shut, and nothing yet");});
            q=q.thenIdle(NightCollection.ANSWER_AFTER[k]+2).thenExecute(()->{
                h.assertTrue(light(f,k)==0&&f.own(p[0],P).getBoolean("Heard"),"then it answers, and the light goes off");});
            return finish(h,f,q,k);});
    }

    /** NC-05: behind a panel at a later stop the dark comes first, and what answers comes after its own pause, to the reader who opened
     * it; a panel shut before then says nothing more. */
    @GameTest(template="empty",batch="collection_panel_rhythm",timeoutTicks=4000)
    public static void aPanelAnswersInItsOwnTime(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int k=3;double up=NightCollection.bothUp(k);
        h.assertTrue(up>0&&NightCollection.bothUpFor(k)>NightCollection.PANEL_AFTER[k]+10,"time to hear it before they come back");
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_panel_rhythm",P);watch(p[0],k);}),k)
                .thenExecute(()->stand(p[0],CollectionSite.panel(k,0).getX()+.5,0,-7.5));
            q=clock(f,q,up+1).thenIdle(1).thenExecute(()->{
                h.assertTrue(hand(p[0],CollectionSite.panel(k,0))&&CollectionBlock.stage(at(f,CollectionSite.panel(k,0)))==1,"open on the dark");
                h.assertTrue(f.own(p[0],P).getInt("PanelAnswers")==0,"and nothing yet");});
            q=q.thenIdle(NightCollection.PANEL_AFTER[k]+3).thenExecute(()->h.assertTrue(f.own(p[0],P).getInt("PanelAnswers")==1,"then it answers the one who opened it"));
            return finish(h,f,q,k);});
    }
    @AfterBatch(batch="collection_rhythm") public static void rhythmDone(ServerLevel l){close();}
    @AfterBatch(batch="collection_panel_rhythm") public static void panelRhythmDone(ServerLevel l){close();}

    @AfterBatch(batch="collection_truck_recovery") public static void truckRecoveryDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="collection_truck_recovery",timeoutTicks=3000)
    public static void aParkedTruckRecoversWithoutDuplicateDisplays(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] expected={0};
        built(h,f,s->toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_truck_recovery",P);watch(p[0],0);}),0)
            .thenWaitUntil(()->h.assertTrue(world(f).getList("Truck",Tag.TAG_STRING).size()>2,"truck exists"))
            .thenExecute(()->{var l=f.level(P);var ids=world(f).getList("Truck",Tag.TAG_STRING);expected[0]=ids.size();
                var part=l.getEntity(UUID.fromString(ids.getString(0)));h.assertTrue(part!=null,"first part exists");part.discard();})
            .thenWaitUntil(()->{var l=f.level(P);var ids=world(f).getList("Truck",Tag.TAG_STRING);
                h.assertTrue(ids.size()==expected[0],"complete display list");
                for(int i=0;i<ids.size();i++)h.assertTrue(l.getEntity(UUID.fromString(ids.getString(i)))!=null,"display "+i+" present");
                var all=l.getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class,box(f),e->e.getTags().contains("night_collection"));
                h.assertTrue(all.size()==expected[0],"no surviving duplicate parts: "+all.size()+" expected "+expected[0]);}));
    }
    @AfterBatch(batch="collection_reset_ticket") public static void ticketDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="collection_reset_ticket",timeoutTicks=3000)
    public static void aPendingResetCanLoadItsMissingChunk(GameTestHelper h){
        var f=fixture(h);var l=f.level(P);var far=new AABB(28_999_984,80,28_999_984,28_999_985,81,28_999_985);
        var t=new net.minecraft.nbt.CompoundTag();boolean[] ran={false};
        h.startSequence().thenExecute(()->{t.putInt("Stop",4);h.assertTrue(!SceneReset.due(l,far,t,()->ran[0]=true)&&SceneReset.pending(t)&&!ran[0],"unloaded chunk defers reset");})
            .thenWaitUntil(()->h.assertTrue(SceneReset.readyForReaders(l,far),"return tickets make the missing chunk resident"))
            .thenExecute(()->h.assertTrue(SceneReset.due(l,far,t,()->ran[0]=true)&&ran[0]&&t.getInt("Stop")==4,"reset can now run against its preserved record"))
            .thenSucceed();
    }

    /** The street is night whatever the world's own hour: sodium lamps, porch lights and lit windows are never seen in daylight. */
    @GameTest(template="empty",batch="collection_clock",timeoutTicks=2400)
    public static void theStreetIsAlwaysAtNight(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{var b=f.base(P);
            h.assertTrue(SceneClock.at(f.origin,b.offset(-40,0,-8),NovelRooms.dimension(P))==9,"midnight on the street: "+SceneClock.at(f.origin,b.offset(-40,0,-8),NovelRooms.dimension(P)));
            h.assertTrue(SceneClock.time(9,0,6000)==18000,"and midnight is midnight");}));
    }

    /** The corner past number 1 is a wall and a grassed court, not a pit; the site's edges are shut, so nobody walks off into nothing. */
    @GameTest(template="empty",batch="collection_enclosed",timeoutTicks=2400)
    public static void theCornerIsWalledAndTheEdgesAreShut(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            for(int x=CollectionSite.LOT_X0;x<=3;x++)for(int y=0;y<=1;y++){var c=new BlockPos(x,y,CollectionSite.FRONT_WALL);
                h.assertFalse(at(f,c).getCollisionShape(f.level(P),f.base(P).offset(c)).isEmpty(),"a wall along the pavement at "+c);}
            h.assertFalse(at(f,new BlockPos(0,-1,-20)).isAir(),"ground in the court past number 1");
            h.assertTrue(at(f,new BlockPos(-50,0,CollectionSite.NORTH)).is(Blocks.BARRIER)&&at(f,new BlockPos(CollectionSite.WEST,0,-20)).is(Blocks.BARRIER)
                &&at(f,new BlockPos(CollectionSite.EAST,8,-20)).is(Blocks.BARRIER),"the site's edges shut");
            h.assertFalse(at(f,new BlockPos(CollectionSite.EAST,3,-20)).is(Blocks.BLACK_CONCRETE),"no flat black wall at the turning head");}));
    }

    /**
     * A look down the alley settles nothing: a reader who steps in early and comes back out still has the ending of what they do after,
     * until they have read the account; from then on it is kept as they read it.
     */
    @GameTest(template="empty",batch="collection_alley_glance",timeoutTicks=2400)
    public static void aLookDownTheAlleyDoesNotSettleTheEnding(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_glance",P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));alley(p[0]);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(NightCollection.WALKED),"a look down the alley");
                watch(p[0],6);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Favor",true));}).thenIdle(3)
            .thenExecute(()->alley(p[0])).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getString("Outcome").equals(NightCollection.FAVOR),"back in the alley with the bins back: "+own.getString("Outcome"));
                h.assertTrue(text(CollectionTexts.account("collection_glance",own)).contains("The three bins were back"),"the account tells it");
                f.click(p[0],P,CollectionSite.ENDING);h.assertTrue(f.own(p[0],P).contains("Original_Ending"),"the account read");
                var after=f.own(p[0],P);after.putInt("Pulled",1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,after);alley(p[0]);}).thenIdle(3)
            .thenExecute(()->h.assertTrue(f.own(p[0],P).getString("Outcome").equals(NightCollection.FAVOR),"and kept as it was read")));
    }

    /**
     * Something let out before the hopper shuts: the house's porch light stays on and nothing inside answers for it. Behind the panel
     * the answer is told as what is heard, not in quotation marks, and the hopper does not tell it again.
     */
    @GameTest(template="empty",batch="collection_early_pull",timeoutTicks=4000)
    public static void somethingLetOutBeforeTheHopperLeavesTheLightOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double up=NightCollection.bothUp(0);
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_early",P);watch(p[0],0);}),0).thenExecute(()->stand(p[0],CollectionSite.panel(0,0).getX()+.5,0,-7.5));
            q=clock(f,q,up+1).thenIdle(1).thenExecute(()->{shown(p[0]);
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&CollectionBlock.stage(at(f,CollectionSite.panel(0,0)))==1,"open on the dark");
                var heard=shown(p[0]);
                h.assertTrue(heard.contains(CollectionTexts.ANSWERS[0])&&heard.stream().noneMatch(m->m.startsWith("\"")&&m.contains(CollectionTexts.ANSWERS[0])),"heard, not said: "+heard);
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&Talk.waiting(p[0],NightCollection.PANEL_TALK),"a hand in");
                Talk.choose(p[0],CollectionTexts.PULL);h.assertTrue(f.own(p[0],P).getInt("Pulled")==1&&light(f,0)==1,"let out, the light on");
                h.assertTrue(world(f).getDouble("Clock")<NightCollection.when(0,NightCollection.HOPPER),"before the hopper has shut");
                watch(p[0],0);});
            q=clock(f,q,NightCollection.when(0,NightCollection.HOPPER)+1).thenIdle(NightCollection.STARE+8);
            return q.thenExecute(()->{h.assertTrue(world(f).getInt("Fired")>0&&world(f).getDouble("Clock")>NightCollection.when(0,NightCollection.HOPPER),"the hopper has shut");
                h.assertTrue(light(f,0)==1,"the porch light stays on");h.assertTrue((world(f).getInt("Answered")&1)==0,"nothing answered for the house");
                var heard=shown(p[0]);h.assertTrue(heard.contains(CollectionTexts.NO_ANSWER)&&!heard.contains(CollectionTexts.ANSWERS[0]),"nothing inside answers: "+heard);});});
    }

    /** The truck does not drive into a reader on the road: it waits short of them, and past the collectors' patience goes on round them. */
    @GameTest(template="empty",batch="collection_ahead",timeoutTicks=3000)
    public static void theTruckWaitsShortOfAReaderOnTheRoad(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double x=CollectionSite.stopNose(0)+3.5;
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_in_road",P);stand(p[0],x,0,-4.5);p[0].setNoGravity(true);
                NightCollection.edit(f.in.getServer(),t->{t.putInt("Stop",0);t.putBoolean("AtStop",false);t.putBoolean("Going",true);t.putDouble("Nose",CollectionSite.stopNose(0)+6);});})
            .thenIdle(80)
            .thenExecute(()->{var t=world(f);h.assertTrue(!t.getBoolean("AtStop")&&t.getDouble("Nose")>x+.3,"it waits short of them: nose "+t.getDouble("Nose"));})
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("AtStop"),"past its patience it goes on to the stop"))
            .thenExecute(()->{var c=BlockPos.containing(x,0,-4.5);h.assertFalse(at(f,c).is(Blocks.BARRIER),"and nobody is shut in where they stand");
                h.assertTrue(wayOut(f,x,-4.5),"nor walled in there: they can walk off the road");}));
    }

    /** A collector going round a reader in the gateway steps where there is room, never into the garden wall beside it. */
    @GameTest(template="empty",batch="collection_step_aside",timeoutTicks=3000)
    public static void aCollectorGoingRoundAReaderNeverStepsIntoAWall(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double[] c={-1};
        for(double t=NightCollection.when(0,NightCollection.OPEN);t<NightCollection.when(0,NightCollection.TAKE_BIN)&&c[0]<0;t+=1){var r=NightCollection.collectorsAt(0,t)[0];if(r.z<-9.2&&r.z>-9.7)c[0]=t;}
        h.assertTrue(c[0]>0,"a time he is in the gateway");
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_gateway",P);watch(p[0],0);}),0);
            // The reader steps into the gateway beside him, a little to the east: the old step aside was always west, into the wall.
            q=clock(f,q,c[0]).thenExecute(()->{var r=NightCollection.collectorsAt(0,world(f).getDouble("Clock"))[0];stand(p[0],r.x+.3,0,r.z);p[0].setNoGravity(true);}).thenIdle(5);
            return q.thenExecute(()->{var b=f.base(P);var l=f.level(P);
                var first=l.getEntitiesOfClass(LiteraryActor.class,box(f),a->a.phase()==NightCollection.FIRST);h.assertTrue(first.size()==1,"the first collector");
                var at=BlockPos.containing(first.get(0).position());
                h.assertTrue(l.getBlockState(at).getCollisionShape(l,at).isEmpty()&&l.getBlockState(at.above()).getCollisionShape(l,at.above()).isEmpty(),
                    "he stands where there is room: "+at.subtract(b)+" "+l.getBlockState(at));});});
    }

    /** Things a reader will try: a full bin by its porch, each thing put out, a front door, a panel while a collector is coming back. */
    @GameTest(template="empty",batch="collection_hands",timeoutTicks=3000)
    public static void theStreetAnswersAHand(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double[] back={-1};
        for(double t=NightCollection.bothUp(0);t<NightCollection.end(0)&&back[0]<0;t+=1){var r=NightCollection.collectorsAt(0,t);
            if(NightCollection.comingBack(0,t)&&(r[0].z>=CollectionSite.FRONT_WALL||r[1].z>=CollectionSite.FRONT_WALL))back[0]=t;}
        h.assertTrue(back[0]>0,"a time one of them is coming back down a path");
        built(h,f,s->{var q=s.thenExecute(()->{p[0]=f.player("collection_hands",P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));
                stand(p[0],CollectionSite.path(3)+.5,0,-12.5);shown(p[0]);
                h.assertTrue(hand(p[0],CollectionSite.binHome(3))&&shown(p[0]).contains(CollectionTexts.BIN_STAYS),"a full bin, the truck not been");
                stand(p[0],CollectionSite.path(1)+.5,0,-12.5);shown(p[0]);
                h.assertTrue(hand(p[0],CollectionSite.itemHome(1))&&shown(p[0]).contains(CollectionTexts.LOOKS[1]),"a look at the microwave");
                stand(p[0],CollectionSite.path(2)+.5,0,-14.5);shown(p[0]);
                h.assertTrue(hand(p[0],CollectionSite.door(2))&&shown(p[0]).contains(CollectionTexts.KNOCK_NOBODY),"a knock at number 3, where no light is on upstairs");});
            q=toStop(h,f,q.thenExecute(()->{watch(p[0],0);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",true));}),0);
            return q.thenExecute(()->{NightCollection.edit(f.in.getServer(),t->t.putDouble("Clock",back[0]));stand(p[0],CollectionSite.panel(0,0).getX()+.5,0,-7.5);shown(p[0]);
                h.assertTrue(hand(p[0],CollectionSite.panel(0,0))&&(world(f).getInt("Panels")&1)==0,"the panel stays shut");
                var heard=shown(p[0]);h.assertTrue(heard.contains(CollectionTexts.NOT_NOW),"somebody coming back: "+heard);});});
    }

    /** A truck stopped for good: after a while every porch light on the street comes on at once. */
    @GameTest(template="empty",batch="collection_halted",timeoutTicks=2400)
    public static void aStoppedTruckLightsEveryPorch(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_halted",P);watch(p[0],2);
                for(int k=0;k<3;k++)CollectionSite.porchLight(f.level(P),f.base(P),k,false);
                NightCollection.edit(f.in.getServer(),t->{t.putInt("Stop",2);t.putBoolean("AtStop",true);t.putBoolean("Halted",true);t.putDouble("Nose",CollectionSite.stopNose(2));t.putInt("HaltedFor",NightCollection.ALL_LIGHTS-3);});})
            .thenIdle(6)
            .thenExecute(()->{for(int k=0;k<CollectionSite.HOUSES;k++)h.assertTrue(light(f,k)==1,"number "+(k+1)+"'s porch light on");}));
    }

    /** The account tells only what the reader saw: the round as far as they watched it, and number 4's question as it came to them. */
    @GameTest(template="empty",batch="collection_account",timeoutTicks=100)
    public static void theAccountTellsWhatTheReaderSaw(GameTestHelper h){
        var none=new net.minecraft.nbt.CompoundTag();none.putString("Outcome",NightCollection.WALKED);
        var nothing=text(CollectionTexts.account("collection_none",none));
        h.assertFalse(nothing.contains("put each empty bin back"),"no round they never saw: "+nothing);
        var early=none.copy();early.putInt("Rounds",1);
        h.assertTrue(text(CollectionTexts.account("collection_early",early)).contains("Every time"),"the round, at the first stop");
        var late=none.copy();late.putInt("Rounds",1|(1<<4));var lateText=text(CollectionTexts.account("collection_late",late));
        h.assertTrue(lateText.contains("left them at the curb")&&!lateText.contains("Every time"),"the bins left out from number 5: "+lateText);
        var silent=none.copy();silent.putBoolean("Asked",true);
        h.assertTrue(text(CollectionTexts.account("collection_silent",silent)).contains("I didn't answer before it shut"),"asked, and never answered");
        var other=none.copy();other.putBoolean("StreetAsked",true);
        h.assertTrue(text(CollectionTexts.account("collection_other",other)).contains("Somebody at number 4 had asked"),"somebody else was asked");
        h.assertFalse(nothing.contains("number 4"),"nobody asked, nothing said");
        h.assertTrue(CollectionTexts.KEPT[5].contains("cat")&&CollectionTexts.ANSWERS[5].contains("cat"),"number 6's keepsake matches its answer");
        h.assertFalse(CollectionTexts.BIN_STAYS.contains("kerb"),"American spelling");
        h.succeed();
    }

    /**
     * The street is built of its own things: four families of house front with no two neighbours alike, pitched slate and tile, its own
     * doors, numbers, sashes, lamps, notices, curb and setts, a truck of its own parts and keepsakes of their own; and none of the vanilla
     * stand-ins it was first built from are left anywhere on it.
     */
    @GameTest(template="empty",batch="collection_materials",timeoutTicks=2400)
    public static void theStreetIsBuiltOfItsOwnMaterials(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            for(int k=0;k<CollectionSite.HOUSES;k++){int px=CollectionSite.path(k);var front=at(f,new BlockPos(px-2,3,CollectionSite.FRONT));
                h.assertTrue(front.is(mat(CollectionSite.FRONTS[CollectionSite.FAMILY[k]])),"number "+(k+1)+"'s front: "+front);
                if(k>0)h.assertFalse(front.getBlock()==at(f,new BlockPos(CollectionSite.path(k-1)-2,3,CollectionSite.FRONT)).getBlock(),"number "+(k+1)+" unlike its neighbour");
                h.assertTrue(CollectionBlock.is(at(f,CollectionSite.door(k)),CollectionSite.DOORS[k])&&CollectionBlock.stage(at(f,CollectionSite.door(k).above()))==1,"number "+(k+1)+"'s own front door");
                h.assertTrue(CollectionBlock.is(at(f,CollectionSite.number(k)),CollectionBlock.Kind.valueOf("NUMBER_"+(k+1))),"number "+(k+1)+" by its door");
                h.assertTrue(at(f,CollectionSite.gate(k)).is(OrdinaryHallRegistry.GARDEN_GATE.get()),"number "+(k+1)+"'s own gate");
                h.assertTrue(at(f,new BlockPos(px,CollectionSite.EAVES,CollectionSite.FRONT)).is((CollectionSite.tiled(k)?OrdinaryHallRegistry.ROOF_TILE_STAIRS:OrdinaryHallRegistry.SLATE_STAIRS).get()),"number "+(k+1)+"'s pitched roof");
                // 0.4.846: the porch is five wide; laid with the path's own tile, the path's two borders had run across it five times.
                for(int z=CollectionSite.PORCH+1;z<CollectionSite.FRONT_WALL;z++)h.assertTrue(at(f,new BlockPos(px,-1,z)).is(mat("path_tiles")),"number "+(k+1)+"'s tiled path, a border down each side: "+at(f,new BlockPos(px,-1,z)));
                for(int x=px-2;x<=px+2;x++)for(int z=CollectionSite.PORCH-1;z<=CollectionSite.PORCH;z++)h.assertTrue(at(f,new BlockPos(x,-1,z)).is(mat("porch_tiles")),"number "+(k+1)+"'s porch, one checker without the path's borders: "+at(f,new BlockPos(x,-1,z)));}
            h.assertTrue(CollectionBlock.is(at(f,new BlockPos(CollectionSite.path(0)-3,1,CollectionSite.FRONT)),CollectionBlock.Kind.SASH_LOWER)&&CollectionBlock.is(at(f,new BlockPos(CollectionSite.path(0)-3,2,CollectionSite.FRONT)),CollectionBlock.Kind.SASH_UPPER),"a sash window two blocks high");
            h.assertTrue(CollectionBlock.is(at(f,new BlockPos(CollectionSite.LAMPS[1],4,CollectionSite.KERB)),CollectionBlock.Kind.LAMP_HEAD)&&CollectionBlock.is(at(f,new BlockPos(CollectionSite.LAMPS[1],2,CollectionSite.KERB)),CollectionBlock.Kind.LAMP_POST),"a sodium lamp on its column");
            h.assertTrue(CollectionBlock.is(at(f,CollectionSite.BULKHEAD_A),CollectionBlock.Kind.BULKHEAD)&&at(f,CollectionSite.BULKHEAD_A.west()).is(mat("brick_red")),"the alley's bulkhead on its wall");
            h.assertTrue(at(f,new BlockPos(-21,-1,CollectionSite.ROAD_Z1)).is(mat("gully"))&&at(f,new BlockPos(-96,7,-4)).is(mat("ballast"))&&at(f,new BlockPos(-98,1,-5)).is(mat("arch_fade")),"a gully, the railway on the bridge, the fade into the dark");
            h.assertTrue(NightCollection.truckLooks().stream().allMatch(CollectionBlock::is),"the truck is its own parts");
            for(int k=0;k<CollectionSite.HOUSES;k++){var thing=NightCollection.keepsake(k);h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(thing.getItem()).getNamespace().equals(TheOldestHouse.MOD_ID),"a keepsake of its own: "+thing);}
            h.assertTrue(NightCollection.keepsake(5).is(OrdinaryHallRegistry.COLLAR.get()),"number 6's cat's collar");
            var old=List.of(Blocks.BRICKS,Blocks.BRICK_WALL,Blocks.POLISHED_BLACKSTONE,Blocks.SMOOTH_STONE,Blocks.POLISHED_ANDESITE,Blocks.TERRACOTTA,Blocks.COBBLESTONE,
                Blocks.DEEPSLATE_TILES,Blocks.DEEPSLATE_BRICKS,Blocks.BLACK_CONCRETE,Blocks.ANDESITE_WALL,Blocks.OCHRE_FROGLIGHT,Blocks.IRON_DOOR,Blocks.SPRUCE_SLAB,
                Blocks.SPRUCE_FENCE,Blocks.OAK_FENCE_GATE,Blocks.DARK_OAK_LEAVES,io.github.knaitoe.theoldesthouse.house.HouseBlocks.VIGNETTE_DETAIL.get());
            var b=f.base(P);var l=f.level(P);
            for(int x=CollectionSite.WEST;x<=CollectionSite.EAST;x++)for(int y=-1;y<=CollectionSite.TOP;y++)for(int z=CollectionSite.NORTH;z<=0;z++){var st=l.getBlockState(b.offset(x,y,z));
                h.assertFalse(old.contains(st.getBlock()),"a stand-in left at "+new BlockPos(x,y,z)+": "+st);}
        }));
    }

    @AfterBatch(batch="collection_walled_in") public static void done24(ServerLevel l){close();}
    @AfterBatch(batch="collection_lamp_post") public static void done25(ServerLevel l){close();}
    @AfterBatch(batch="collection_inside_truck") public static void done26(ServerLevel l){close();}
    @AfterBatch(batch="collection_bin_reload") public static void done27(ServerLevel l){close();}
    @AfterBatch(batch="collection_truck_gone") public static void done28(ServerLevel l){close();}
    @AfterBatch(batch="collection_turned") public static void done29(ServerLevel l){close();}
    @AfterBatch(batch="collection_knock") public static void done30(ServerLevel l){close();}
    @AfterBatch(batch="collection_next_evening") public static void done31(ServerLevel l){close();}

    /** Whether somebody at a point of the road can walk off it: through cells open at their feet and at their head, to the middle of the road or the pavement. */
    private static boolean wayOut(LiteraryTests.Fixture f,double x,double z){
        var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();next.add(BlockPos.containing(x,0,z));
        while(!next.isEmpty()){var c=next.poll();if(!seen.add(c))continue;if(c.getZ()>=CollectionSite.TRUCK_S||c.getZ()<=CollectionSite.KERB)return true;
            for(var d:Direction.Plane.HORIZONTAL){var n=c.relative(d);if(clear(f,n)&&clear(f,n.above()))next.add(n);}}
        return false;
    }
    private static Vec3 from(LiteraryTests.Fixture f,ServerPlayer p){return p.position().subtract(Vec3.atLowerCornerOf(f.base(P)));}
    private static boolean clear(LiteraryTests.Fixture f,BlockPos rel){var at=f.base(P).offset(rel);return f.level(P).getBlockState(at).getCollisionShape(f.level(P),at).isEmpty();}
    /** A reader at the first panel with both collectors up number 1's path, who opens it and pulls; the truck then stopped for good. */
    private static GameTestSequence pulled(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence s,ServerPlayer[] who,int i){
        var q=clock(f,s.thenExecute(()->stand(who[i],CollectionSite.panel(0,0).getX()+.5,0,-7.5)),NightCollection.bothUp(0)+1).thenIdle(1);
        return q.thenExecute(()->{h.assertTrue(hand(who[i],CollectionSite.panel(0,0))&&hand(who[i],CollectionSite.panel(0,0))&&Talk.waiting(who[i],NightCollection.PANEL_TALK),"a hand in the dark");
                Talk.choose(who[i],CollectionTexts.PULL);h.assertTrue(f.own(who[i],P).getInt("Pulled")==1,"something let out");watch(who[i],0);NightCollection.hurry(f.in.getServer());})
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("Halted"),"the truck stopped for good"));
    }

    /**
     * 0.4.826. The truck parks round a reader who stays in the middle of the road, and somebody pulls something out at that stop: the truck
     * never moves on, and the reader it parked round can still walk out from under it. Their way out is filled once they have.
     */
    @GameTest(template="empty",batch="collection_walled_in",timeoutTicks=4000)
    public static void aReaderTheTruckParkedRoundCanWalkOutThoughItNeverMovesOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};double x=CollectionSite.stopNose(0)+3.5;
        built(h,f,s->{var q=s.thenExecute(()->{p[0]=f.player("collection_walled_in",P);p[1]=f.player("collection_walled_in_friend",P);stand(p[0],x,0,-4.5);p[0].setNoGravity(true);watch(p[1],0);
                NightCollection.edit(f.in.getServer(),t->{t.putInt("Stop",0);t.putBoolean("AtStop",false);t.putBoolean("Going",true);t.putDouble("Nose",CollectionSite.stopNose(0)+NightCollection.DRIVE/2);});})
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("AtStop"),"past its patience it parks"))
            .thenExecute(()->h.assertTrue(wayOut(f,x,-4.5),"a way out from the middle of the road, the truck parked round them"));
            q=pulled(h,f,q,p,1);
            return q.thenExecute(()->{h.assertTrue(wayOut(f,x,-4.5),"a way out from under a truck that never moves on");
                    p[0].move(net.minecraft.world.entity.MoverType.SELF,new Vec3(0,0,1.9));var r=from(f,p[0]);h.assertTrue(r.z>CollectionSite.TRUCK_S+.2,"they walk out onto the road: "+r);})
                .thenIdle(3)
                .thenExecute(()->{for(var c:CollectionSite.footprint(0))h.assertFalse(clear(f,c),"the truck solid again behind them: "+c);
                    h.assertTrue(CollectionBlock.is(at(f,CollectionSite.panel(0,0)),CollectionBlock.Kind.PANEL)&&CollectionBlock.is(at(f,CollectionSite.panel(0,1)),CollectionBlock.Kind.PANEL),"both its panels there");});});
    }

    /** 0.4.826. A reader against a lamp post at the curb when the truck parks round them: the post shuts the pavement side, and the road side stays open. */
    @GameTest(template="empty",batch="collection_lamp_post",timeoutTicks=3000)
    public static void aReaderBetweenTheTruckAndALampPostHasAWayOut(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_lamp_post",P);stand(p[0],CollectionSite.LAMPS[1]+.5,0,-5.5);p[0].setNoGravity(true);}),1)
            .thenExecute(()->h.assertTrue(wayOut(f,CollectionSite.LAMPS[1]+.5,-5.5),"a way out past the lamp post")));
    }

    /** 0.4.826. A reader who logged off on the road, and comes back to find the truck standing there: they can walk out of it. */
    @GameTest(template="empty",batch="collection_inside_truck",timeoutTicks=3000)
    public static void aReaderWhoComesBackInsideTheTruckHasAWayOut(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};var id=UUID.randomUUID();double x=CollectionSite.stopNose(0)+3.5;
        built(h,f,s->toStop(h,f,s.thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"collection_in_truck",id);f.players.add(p[0]);f.arrive(p[0],P);p[1]=f.player("collection_in_truck_2",P);watch(p[1],0);
                NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));stand(p[0],x,0,-4.5);f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);}),0)
            .thenExecute(()->{for(var c:CollectionSite.footprint(0))h.assertFalse(clear(f,c),"the truck stands where nobody is: "+c);
                p[0]=NativeTestPlayers.survival(h,"collection_in_truck",id);f.players.add(p[0]);p[0].setNoGravity(true);})
            .thenIdle(3)
            .thenExecute(()->{var r=from(f,p[0]);h.assertTrue(r.distanceTo(new Vec3(x,0,-4.5))<1.5,"back where they stood: "+r);h.assertTrue(wayOut(f,r.x,r.z),"a way out of the truck");}));
    }

    /** 0.4.826. A reader who logs off with a bin in hand, and comes back once the street's things have been let go and read in again, has the one bin. */
    @GameTest(template="empty",batch="collection_bin_reload",timeoutTicks=6000)
    public static void aReaderWhoComesBackWithABinInHandHasOnlyTheOne(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var id=UUID.randomUUID();BlockPos[] stood={null};
        java.util.function.IntSupplier bins=()->{var truck=world(f).getList("Truck",Tag.TAG_STRING);var own=new HashSet<String>();for(int i=0;i<truck.size();i++)own.add(truck.getString(i));
            return (int)f.level(P).getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class,box(f),d->d.getTags().contains("night_collection")&&!own.contains(d.getStringUUID())).size();};
        built(h,f,s->s.thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"collection_bin_reload",id);f.players.add(p[0]);f.arrive(p[0],P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));
                int k=4;var b=f.base(P);f.level(P).setBlock(b.offset(CollectionSite.binHome(k)),Blocks.AIR.defaultBlockState(),3);f.level(P).setBlock(b.offset(CollectionSite.kerbSpot(k)),CollectionBlock.of(CollectionBlock.Kind.BIN,Direction.SOUTH),3);
                stand(p[0],CollectionSite.path(k)-1.5,0,-8.5);h.assertTrue(hand(p[0],CollectionSite.kerbSpot(k)),"a bin by its handle");})
            .thenIdle(5)
            .thenExecute(()->{h.assertTrue(bins.getAsInt()==1,"one bin in hand: "+bins.getAsInt());stood[0]=p[0].blockPosition();f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);
                // Back before the street has waited its two minutes: the test's ticks run ahead of the clock.
                NightCollection.edit(f.in.getServer(),t->t.putInt("Empty",-200000));f.chunks.close();})
            .thenWaitUntil(()->{java.util.concurrent.locks.LockSupport.parkNanos(2_000_000);h.assertFalse(f.level(P).areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(stood[0])),"the street's things let go");})
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"collection_bin_reload",id);f.players.add(p[0]);f.chunks.hold(f.level(P),box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.level(P).areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(stood[0])),"the street read in again"))
            .thenIdle(10)
            .thenExecute(()->h.assertTrue(bins.getAsInt()==1,"the one bin, in their hands: "+bins.getAsInt())));
    }

    /** 0.4.826. The account says what the truck was doing when the reader left: once it had gone under the arch, it was not still working. */
    @GameTest(template="empty",batch="collection_truck_gone",timeoutTicks=3000)
    public static void anAccountOfLeavingAfterTheTruckDoesNotHaveItWorking(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_gone",P);p[1]=f.player("collection_gone_early",P);watch(p[0],0);watch(p[1],0);}),0)
            .thenExecute(()->alley(p[1])).thenIdle(3)
            .thenExecute(()->{var early=text(CollectionTexts.account("collection_gone_early",f.own(p[1],P)));h.assertTrue(early.contains("while the truck was still working"),"left with it working: "+early);
                // All seven stops done, and the truck driving off.
                NightCollection.edit(f.in.getServer(),t->{t.putBoolean("AtStop",false);t.putBoolean("Going",true);t.putInt("Stop",CollectionSite.HOUSES);t.putDouble("Nose",CollectionSite.GONE_NOSE+NightCollection.DRIVE/2);});})
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("Gone"),"the truck gone under the arch")).thenExecute(()->alley(p[0])).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getString("Outcome").equals(NightCollection.WALKED),"nothing let out, no bins brought back");
                var gone=text(CollectionTexts.account("collection_gone",f.own(p[0],P)));h.assertFalse(gone.contains("still working"),"the truck had gone: "+gone);}));
    }

    /**
     * 0.4.826. A reader who let something out, and stayed until the collectors had turned round to them, does not write that they were not
     * looking; nor does the friend beside them, who let nothing out, write that the truck was still working.
     */
    @GameTest(template="empty",batch="collection_turned",timeoutTicks=3000)
    public static void anAccountOfTheStoppedTruckTellsThatTheyTurned(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->{var q=toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_turned",P);p[1]=f.player("collection_turned_friend",P);watch(p[0],0);watch(p[1],0);}),0);
            q=pulled(h,f,q,p,0).thenExecute(()->NightCollection.edit(f.in.getServer(),t->t.putInt("HaltedFor",NightCollection.ALL_LIGHTS+NightCollection.TURN-3))).thenIdle(8);
            return q.thenExecute(()->{for(var a:f.level(P).getEntitiesOfClass(LiteraryActor.class,box(f),NightCollection::is)){var to=p[0].position().subtract(a.position());
                        h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees((float)(Math.atan2(to.z,to.x)*180/Math.PI)-90-a.getYRot()))<60,"turned to the readers");}
                    alley(p[0]);alley(p[1]);}).thenIdle(3)
                .thenExecute(()->{var told=text(CollectionTexts.account("collection_turned",f.own(p[0],P)));h.assertTrue(f.own(p[0],P).getString("Outcome").equals(NightCollection.LET_OUT),"they let something out");
                    var friend=text(CollectionTexts.account("collection_turned_friend",f.own(p[1],P)));h.assertTrue(f.own(p[1],P).getString("Outcome").equals(NightCollection.WALKED),"the friend let nothing out");
                    h.assertTrue(!told.contains("not looking")&&!friend.contains("still working"),"they had turned round and looked, and the truck had stopped: "+told+" / "+friend);});});
    }

    /** 0.4.826. A knock where a light is on upstairs puts it out; a second knock there, or one where none was on, says nothing of a light. */
    @GameTest(template="empty",batch="collection_knock",timeoutTicks=2400)
    public static void aKnockPutsOutALightThatWasOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var pane=new BlockPos(CollectionSite.path(0),5,CollectionSite.FRONT);
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_knock",P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));
                h.assertTrue(CollectionBlock.stage(at(f,pane))>0&&CollectionBlock.stage(at(f,pane.above()))>0,"a light on upstairs at number 1");
                stand(p[0],CollectionSite.path(0)+.5,0,-14.5);shown(p[0]);h.assertTrue(hand(p[0],CollectionSite.door(0)),"a knock at number 1");
                var heard=shown(p[0]);h.assertTrue(heard.contains(CollectionTexts.KNOCK),"a light goes off: "+heard);
                h.assertTrue(CollectionBlock.stage(at(f,pane))==0&&CollectionBlock.stage(at(f,pane.above()))==0,"and it is off");
                h.assertTrue(hand(p[0],CollectionSite.door(0)),"a second knock");heard=shown(p[0]);h.assertTrue(!heard.isEmpty()&&heard.stream().noneMatch(m->m.contains("light")),"there is no light there to go off again: "+heard);
                stand(p[0],CollectionSite.path(2)+.5,0,-14.5);shown(p[0]);h.assertTrue(hand(p[0],CollectionSite.door(2)),"a knock at number 3");
                heard=shown(p[0]);h.assertTrue(!heard.isEmpty()&&heard.stream().noneMatch(m->m.contains("light")),"none was on at number 3: "+heard);
                NightCollection.reset(f.level(P),f.base(P),world(f));
                h.assertTrue(CollectionBlock.stage(at(f,pane))>0&&CollectionBlock.stage(at(f,pane.above()))>0,"on again when the street is put back");}));
    }

    /** 0.4.826. Something pulled out on one evening is not what the next evening's ending tells: the street put back, the bins brought home, it is the favor. */
    @GameTest(template="empty",batch="collection_next_evening",timeoutTicks=4000)
    public static void anEarlierEveningDoesNotSettleTheNext(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->{var q=pulled(h,f,toStop(h,f,s.thenExecute(()->{p[0]=f.player("collection_next_evening",P);watch(p[0],0);}),0),p,0)
                .thenExecute(()->{f.leave(p[0]);for(int i=0;i<=NightCollection.RESET;i++)NightCollection.step(f.in.getServer(),i);h.assertFalse(world(f).contains("Base"),"the street put back");
                    f.arrive(p[0],P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));
                    for(int k=4;k<=6;k++){f.level(P).setBlock(f.base(P).offset(CollectionSite.binHome(k)),Blocks.AIR.defaultBlockState(),3);f.level(P).setBlock(f.base(P).offset(CollectionSite.kerbSpot(k)),CollectionBlock.of(CollectionBlock.Kind.BIN,Direction.SOUTH),3);}});
            for(int k=4;k<=6;k++){int n=k;q=q.thenExecute(()->{stand(p[0],CollectionSite.path(n)-1.5,0,-8.5);h.assertTrue(hand(p[0],CollectionSite.kerbSpot(n)),"the bin at number "+(n+1));stand(p[0],CollectionSite.path(n)-1.5,0,-13.5);})
                .thenIdle(2).thenExecute(()->h.assertTrue(hand(p[0],CollectionSite.binHome(n).below()),"set down at number "+(n+1)));}
            return q.thenExecute(()->{h.assertTrue(world(f).getBoolean("Favor"),"the three bins home");alley(p[0]);}).thenIdle(3)
                .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(NightCollection.FAVOR),"the favor, this evening: "+own.getString("Outcome"));
                    h.assertTrue(own.getInt("Bins")==3&&own.getInt("Opened")==0,"only what they did tonight: "+own.getInt("Bins")+" bins, "+own.getInt("Opened")+" panels");});});
    }
    /** 0.4.852: a string on number five's place for its bin does not keep the bin from being brought back. */
    @GameTest(template="empty",batch="collection_left",timeoutTicks=3000)
    public static void aBinIsSetDownOverAString(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_after",P);NightCollection.edit(f.in.getServer(),t->t.putBoolean("Going",false));var l=f.level(P);var home=f.base(P).offset(CollectionSite.binHome(4));
                l.setBlock(home,Blocks.AIR.defaultBlockState(),3);l.setBlock(f.base(P).offset(CollectionSite.kerbSpot(4)),CollectionBlock.of(CollectionBlock.Kind.BIN,Direction.SOUTH),3);
                h.assertTrue(NavigationAids.placeChalk(l,home,Direction.UP,Direction.NORTH),"somebody has drawn where the bin goes");
                stand(p[0],CollectionSite.path(4)-1.5,0,-8.5);h.assertTrue(hand(p[0],CollectionSite.kerbSpot(4)),"a hand on the bin at the curb");stand(p[0],CollectionSite.path(4)-1.5,0,-13.5);})
            .thenIdle(2).thenExecute(()->{hand(p[0],CollectionSite.binHome(4).below());h.assertTrue(bin(f,CollectionSite.binHome(4)),"set down by its porch: "+at(f,CollectionSite.binHome(4)));}));
    }
    @AfterBatch(batch="collection_left") public static void aBinIsSetDownOverAStringDone(ServerLevel l){close();}
}
