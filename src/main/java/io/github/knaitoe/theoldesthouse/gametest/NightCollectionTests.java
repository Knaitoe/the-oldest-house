package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.VignetteDetailBlock;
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
 * 0.4.809, The Night Collection (docs/NIGHT_COLLECTION_0_4_809.md, from docs/superpowers/specs/2026-12-07-three-vignettes-design.md):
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
    @GameTest(template="empty",batch="collection_built",timeoutTicks=2000)
    public static void theStreetIsBuiltWithEverythingPutOut(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            for(var n:List.of(CollectionSite.SOURCE,CollectionSite.ENDING))h.assertTrue(at(f,n).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.VIGNETTE_DETAIL.get())&&at(f,n).getValue(VignetteDetailBlock.KIND)==VignetteDetailBlock.Kind.NOTICE_BOARD,"a notice at "+n);
            h.assertTrue(at(f,new BlockPos(0,-1,-4)).is(Blocks.POLISHED_BLACKSTONE)&&at(f,new BlockPos(0,-1,-6)).is(Blocks.POLISHED_BLACKSTONE),"the road, up to the kerb");
            h.assertTrue(at(f,new BlockPos(0,-1,CollectionSite.KERB)).is(Blocks.POLISHED_ANDESITE)&&at(f,new BlockPos(0,-1,-8)).is(Blocks.SMOOTH_STONE),"the kerb and the pavement");
            for(int k=0;k<CollectionSite.HOUSES;k++){
                h.assertTrue(bin(f,CollectionSite.binHome(k))&&CollectionBlock.is(at(f,CollectionSite.itemHome(k)),CollectionBlock.PUT_OUT[k]),"number "+(k+1)+"'s bin and "+CollectionBlock.PUT_OUT[k]+" by the porch");
                h.assertTrue(at(f,CollectionSite.gate(k)).getBlock() instanceof FenceGateBlock&&!gateOpen(f,k),"number "+(k+1)+"'s gate shut");
                h.assertTrue(light(f,k)==1,"number "+(k+1)+"'s porch light on");
                h.assertTrue(at(f,CollectionSite.kerbSpot(k)).isAir(),"nothing at number "+(k+1)+"'s kerb");
            }
            h.assertTrue(CollectionBlock.stage(at(f,CollectionSite.WINDOW))==0,"number 4's window dark");
            h.assertTrue(at(f,CollectionSite.ONWARD.below()).is(Blocks.COBBLESTONE)||!at(f,CollectionSite.ONWARD.below()).isAir(),"the alley underfoot");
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
    @GameTest(template="empty",batch="collection_window",timeoutTicks=2000)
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
                var account=text(CollectionTexts.account("collection_asked",f.own(p[0],P)));h.assertTrue(account.contains("Five, six and seven"),"the account: "+account);}));
    }

    /** Numbers 5, 6 and 7's bins wheeled back up their paths: number 4's light goes on and off, and the alley is done_the_favor. */
    @GameTest(template="empty",batch="collection_favor",timeoutTicks=2000)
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
    @GameTest(template="empty",batch="collection_walked",timeoutTicks=2000)
    public static void walkingAwayIsEachReadersOwn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("collection_walk",P);p[1]=f.player("collection_stay",P);alley(p[0]);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(NightCollection.WALKED),"walked away");
                h.assertFalse(f.own(p[1],P).getBoolean("Ready"),"the other is still on the street");
                h.assertTrue(text(CollectionTexts.account("collection_walk",own)).contains("while the truck was still working"),"the account");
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
    @GameTest(template="empty",batch="collection_pending",timeoutTicks=2000)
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
}
