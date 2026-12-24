package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.203, Work print: the closed video shop, played through its own controller with real readers in it. The card has the
 * reader's name; the tape watched through starts a seven-day count the phone keeps; a dubbed copy watched by another reader
 * passes the count on; the last scene shot on the set and spliced in finishes the film; a count that runs out takes the reader
 * from an ordinary hall onto the set.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class WorkPrintTests {
    private WorkPrintTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.WORK_PRINT;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}

    private static int slot(ServerPlayer p,Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))return i;return -1;}
    /** Takes the first stack of an item into the main hand. */
    private static void hold(GameTestHelper h,ServerPlayer p,Item item){int i=slot(p,item);h.assertTrue(i>=0,"the reader carries "+item);var inv=p.getInventory();if(i==inv.selected)return;
        var stack=inv.getItem(i).copy();inv.setItem(i,ItemStack.EMPTY);var old=p.getMainHandItem().copy();p.setItemInHand(InteractionHand.MAIN_HAND,stack);if(!old.isEmpty())inv.add(old);}
    /** A reader whose count is already running: watched once, on the House day before today. */
    private static void counting(LiteraryTests.Fixture f,ServerPlayer p,int daysAgo){
        var own=f.own(p,P);own.putInt("Viewings",1);own.putLong("FirstDay",HouseCalendar.today(f.in.getServer())-daysAgo);own.putInt("Visit",1);own.putInt("Beat",1);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
    }
    /** Watches the playing tape through: the reader's eyes stay on it, and the rest of it runs at once. */
    private static void runOut(ServerPlayer p){WorkPrint.fastForward(p,WorkPrint.REEL_TICKS);}
    /** What a fitting of the shop shows. */
    private static int stage(LiteraryTests.Fixture f,BlockPos rel){return f.in.getBlockState(f.base(P).offset(rel)).getValue(WorkPrintBlock.STAGE);}
    /** In the back room with their backs to the shop, where nobody has an eye on the mannequin or the tripod. */
    private static void turnedAway(LiteraryTests.Fixture f,ServerPlayer... readers){double x=-.5;for(var p:readers){f.at(p,P,x,0,-18.5);p.setYRot(180);p.setYHeadRot(180);p.setXRot(0);x+=1;}}
    private static int count(ServerPlayer p,Item item){return p.getInventory().countItem(item);}
    private static String said(ServerPlayer p){NativeTestPlayers.flush(p);return String.join(" / ",NativeTestPlayers.messages(p));}

    @GameTest(template="empty",batch="work_print_card",timeoutTicks=400)
    public static void theShopIsALiterarySurvivalSourceAndTheRentalCardHasTheReadersOwnName(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_card",P);var l=f.in;var b=f.base(P);
        h.assertTrue(LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT&&WitnessAccount.Story.of(P.id())==WitnessAccount.Story.WORK_PRINT&&WitnessAccount.Story.WORK_PRINT.kind.equals("survival"),"a literary survival source over several visits");
        h.assertTrue(LiteraryRooms.source(P).equals(WorkPrintShop.CARD)&&LiteraryRooms.ending(P).equals(WorkPrintShop.LEDGER),"the rental card is the source and the returns ledger the account");
        h.assertTrue(WorkPrintBlock.is(l.getBlockState(b.offset(WorkPrintShop.CARD)),WorkPrintBlock.Kind.CARD)&&WorkPrintBlock.is(l.getBlockState(b.offset(WorkPrintShop.RETURNS)),WorkPrintBlock.Kind.RETURNS)
            &&l.getBlockState(b.offset(WorkPrintShop.CRT)).getValue(WorkPrintBlock.STAGE)==1&&l.getBlockState(b.offset(WorkPrintShop.MANNEQUIN)).getValue(WorkPrintBlock.STAGE)==0,"the card on the counter, the bin by the door, the set showing snow and the costume on its mannequin");
        h.assertTrue(WorkPrintBlock.is(l.getBlockState(b.offset(WorkPrintShop.MARK)),WorkPrintBlock.Kind.MARK)&&WorkPrintBlock.is(l.getBlockState(b.offset(WorkPrintShop.TRIPOD)),WorkPrintBlock.Kind.TRIPOD),"the set's mark and the camera on its tripod");
        f.source(p,P);
        var original=ItemStack.parseOptional(l.registryAccess(),f.own(p,P).getCompound("Original_Source"));var book=original.get(DataComponents.WRITTEN_BOOK_CONTENT);
        h.assertTrue(book!=null&&book.pages().stream().anyMatch(page->page.raw().getString().contains("work_print_card")),"the borrower's line has the reader's own name on it");
        h.assertTrue(f.own(p,P).getBoolean("Read_Source")&&!WorkPrint.running(f.own(p,P)),"reading the card starts nothing; the tape does");
        h.succeed();
    }
    @AfterBatch(batch="work_print_card") public static void cardDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="work_print_tape",timeoutTicks=2400)
    public static void watchingTheTapeThroughStartsTheSevenDayCountAndThePhoneCountsIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_tape",P);
        h.startSequence()
            .thenExecute(()->{f.click(p,P,WorkPrintShop.RETURNS);h.assertTrue(slot(p,WorkPrintRegistry.TAPE.get())>=0,"the tape is in the returns bin");
                hold(h,p,WorkPrintRegistry.TAPE.get());f.click(p,P,WorkPrintShop.CART);h.assertTrue(WorkPrint.viewing(p.getUUID()),"in the deck, it plays on the set in the back room");
                h.assertTrue(f.in.getBlockState(f.base(P).offset(WorkPrintShop.CRT)).getValue(WorkPrintBlock.STAGE)==2,"the screen is playing");f.look(p,f.base(P).offset(WorkPrintShop.CRT));runOut(p);})
            .thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(p.getUUID()),"the tape runs to its end"))
            .thenExecute(()->{var own=f.own(p,P);long today=HouseCalendar.today(f.in.getServer());
                h.assertTrue(own.getInt("Viewings")==1&&own.getLong("FirstDay")==today&&WorkPrint.running(own)&&WorkPrint.left(own,today)==7,"watched through, the count starts at seven");
                h.assertTrue(own.getBoolean("Ringing")&&f.in.getBlockState(f.base(P).offset(WorkPrintShop.PHONE)).getValue(WorkPrintBlock.STAGE)==1,"and the shop's phone rings");
                h.assertTrue(slot(p,WorkPrintRegistry.TAPE.get())>=0,"the tape comes back out of the deck");
                h.assertTrue(LabyrinthDealer.dealWeight(f.data(),p.getUUID(),P)==LabyrinthDealer.UNFINISHED_WEIGHT*3,"while the count runs the shop comes back far more often");
                f.click(p,P,WorkPrintShop.PHONE);own=f.own(p,P);
                h.assertTrue(own.getInt("Calls")==1&&own.getLong("LastCall")==today&&!own.getBoolean("Ringing"),"picked up, the line gives only the count");})
            .thenSucceed();
    }
    @AfterBatch(batch="work_print_tape") public static void tapeDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="work_print_dub",timeoutTicks=2400)
    public static void aCopyDubbedOnTheTwoDecksAndWatchedByAnotherReaderPassesTheCountOn(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_dubber",P);var c=f.player("work_print_viewer",P);
        h.startSequence()
            .thenExecute(()->{counting(f,a,1);f.click(a,P,WorkPrintShop.RETURNS);f.click(a,P,WorkPrintShop.BLANKS);
                hold(h,a,WorkPrintRegistry.BLANK.get());f.click(a,P,WorkPrintShop.CART);h.assertTrue(f.own(a,P).getBoolean("DeckB"),"a blank goes into the second deck");
                hold(h,a,WorkPrintRegistry.TAPE.get());f.click(a,P,WorkPrintShop.CART);h.assertTrue(WorkPrint.viewing(a.getUUID())&&f.in.getBlockState(f.base(P).offset(WorkPrintShop.CART)).getValue(WorkPrintBlock.STAGE)==3,"the tape in the first deck dubs");runOut(a);})
            .thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(a.getUUID())&&slot(a,WorkPrintRegistry.COPY.get())>=0,"the second deck gives a copy"))
            .thenExecute(()->{h.assertTrue(WorkPrint.running(f.own(a,P)),"making a copy is not passing it on");
                int i=slot(a,WorkPrintRegistry.COPY.get());var copy=a.getInventory().getItem(i).copy();a.getInventory().setItem(i,ItemStack.EMPTY);c.setItemInHand(InteractionHand.MAIN_HAND,copy);
                f.click(c,P,WorkPrintShop.CART);h.assertTrue(WorkPrint.viewing(c.getUUID()),"the other reader plays the copy");runOut(c);})
            .thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(c.getUUID()),"the copy runs to its end"))
            .thenExecute(()->{var mine=f.own(a,P);var theirs=f.own(c,P);
                h.assertTrue(mine.getBoolean("CountDone")&&mine.getBoolean("Ready")&&mine.getString("Outcome").equals("passed_it_on")&&mine.getString("PassedTo").equals("work_print_viewer"),"the count is the viewer's now; the account is ready for the one who passed it on");
                h.assertTrue(WorkPrint.running(theirs)&&theirs.getInt("Viewings")==1,"and the viewer's count has begun");
                h.assertTrue(slot(a,WorkPrintRegistry.COSTUME.get())>=0,"the costume is the dubber's to keep");})
            .thenSucceed();
    }
    @AfterBatch(batch="work_print_dub") public static void dubDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="work_print_turn",timeoutTicks=2400)
    public static void theTurnShotOnTheSetAndSplicedInFinishesTheFilmAndTheLedgerResolvesIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_turn",P);var b=f.base(P);
        Runnable onMark=()->{var at=Vec3.atBottomCenterOf(b.offset(WorkPrintShop.MARK));p.moveTo(at.x,at.y,at.z,180,0);p.setYHeadRot(180);p.setDeltaMovement(Vec3.ZERO);};
        h.startSequence()
            .thenExecute(()->{counting(f,p,2);f.source(p,P);f.click(p,P,WorkPrintShop.MANNEQUIN);h.assertTrue(slot(p,WorkPrintRegistry.COSTUME.get())>=0,"the costume comes down off the mannequin");
                int i=slot(p,WorkPrintRegistry.COSTUME.get());var suit=p.getInventory().getItem(i).copy();p.getInventory().setItem(i,ItemStack.EMPTY);p.setItemSlot(EquipmentSlot.CHEST,suit);
                h.assertTrue(WorkPrint.wearing(p),"and it is worn");onMark.run();})
            .thenIdle(70)
            .thenExecute(()->{h.assertTrue(WorkPrint.unseen(p),"still in the costume, nothing that hunts by sight takes the wearer for prey");
                h.assertTrue(!f.own(p,P).getBoolean("SceneShot"),"held with the back to the camera, it has not turned yet");p.setYRot(0);p.setYHeadRot(0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("SceneShot")&&slot(p,WorkPrintRegistry.SCENE.get())>=0&&f.own(p,P).getByteArray("SceneFrame").length==WorkPrint.FW*WorkPrint.FH,"it turns round, and the tripod's camera has the shot"))
            .thenExecute(()->{int middle=f.own(p,P).getByteArray("SceneFrame")[WorkPrint.FW/2+WorkPrint.FH/2*WorkPrint.FW]&255;h.assertTrue(middle==14||middle==38,"with whoever turned round in the middle of it, and nothing of the camera itself: "+middle);})
            .thenExecute(()->{hold(h,p,WorkPrintRegistry.SCENE.get());f.click(p,P,WorkPrintShop.SPLICER);h.assertTrue(f.own(p,P).getBoolean("Spliced"),"88 is spliced into the work print");
                f.click(p,P,WorkPrintShop.FLATBED);h.assertTrue(WorkPrint.viewing(p.getUUID()),"the whole film runs on the flatbed");runOut(p);})
            .thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(p.getUUID()),"to the end of 88"))
            .thenExecute(()->{var own=f.own(p,P);
                h.assertTrue(own.getBoolean("CountDone")&&own.getBoolean("Ready")&&own.getString("Outcome").equals("finished_the_film"),"the count stops and the account is ready");
                h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WORK_PRINT),"nothing resolves until the ledger is read");
                f.read(p,P,WorkPrintShop.LEDGER);
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WORK_PRINT)&&f.own(p,P).getBoolean("Completed"),"reading the ledger resolves the film for this reader");})
            .thenSucceed();
    }
    @AfterBatch(batch="work_print_turn") public static void turnDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="work_print_lapse",timeoutTicks=2400)
    public static void aCountThatRunsOutTakesTheReaderFromAnOrdinaryHallOntoTheSet(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_lapse",P);var b=f.base(P);
        h.startSequence()
            .thenExecute(()->{counting(f,p,WorkPrint.DAYS);var hall=LabyrinthPlaces.base(f.origin,LabyrinthPlace.STRAIGHT_HALL);p.teleportTo(f.in,hall.getX()+.5,hall.getY(),hall.getZ()-3.5,180,0);p.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Lapsed"),"seven days out, in an ordinary hall, the film takes them"))
            .thenExecute(()->{var own=f.own(p,P);var taken=Vec3.atBottomCenterOf(b.offset(WorkPrintShop.TAKEN));
                h.assertTrue(own.getBoolean("Haunted")&&!own.getBoolean("CountDone"),"it follows them until they stop it properly");
                h.assertTrue(p.position().distanceTo(taken)<1.5,"they come to on the set, at the far end of its hallway: "+p.position().subtract(Vec3.atLowerCornerOf(b)));})
            .thenSucceed();
    }
    @AfterBatch(batch="work_print_lapse") public static void lapseDone(ServerLevel l){close();}

    /** 0.4.830: the film takes a reader onto the set of the shop they keep. It took everybody to the first shop, which is somebody else's. */
    @GameTest(template="empty",batch="work_print_lapse_copy",timeoutTicks=2400)
    public static void aReaderWhoKeepsASecondShopIsTakenOntoItsSet(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_second",P);var server=f.in.getServer();
        // A second shop stands, and it is this reader's.
        var scene=f.data().stateEntry(SceneInstances.STATE,P.id());scene.putInt("Copies",1);var second=new CompoundTag();second.putBoolean("Built",true);scene.put("C1",second);
        var kept=new CompoundTag();kept.putInt(p.getUUID().toString(),1);scene.put("Kept",kept);scene.putBoolean("Settled",true);f.data().setStateEntry(SceneInstances.STATE,P.id(),scene);SceneInstances.clear();
        var own=SceneInstances.base(server,P,1);f.chunks.hold(f.level(P),new AABB(own.offset(WorkPrintShop.TAKEN)).inflate(8));
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the second shop's ground"))
            .thenExecute(()->{counting(f,p,WorkPrint.DAYS);var hall=LabyrinthPlaces.base(f.origin,LabyrinthPlace.STRAIGHT_HALL);p.teleportTo(f.in,hall.getX()+.5,hall.getY(),hall.getZ()-3.5,180,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Lapsed"),"seven days out, in an ordinary hall, the film takes them"))
            .thenExecute(()->h.assertTrue(p.position().distanceTo(Vec3.atBottomCenterOf(own.offset(WorkPrintShop.TAKEN)))<1.5,
                "onto the set of the shop they keep, not of the first: "+p.position().subtract(Vec3.atLowerCornerOf(own))+" from their own"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_lapse_copy") public static void lapseCopyDone(ServerLevel l){SceneInstances.clear();close();}

    // ------------------------------------------------------------------------------------------------ 0.4.830: up to four in one shop
    /** There was one suit for everybody: whoever came second found the mannequin bare until the shop had stood empty. And a suit that was lost had been the last. */
    @GameTest(template="empty",batch="work_print_suits",timeoutTicks=2400)
    public static void theSuitHangsThereAgainForWhoeverHasNoneYet(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_first",P);var c=f.player("work_print_next",P);var suit=WorkPrintRegistry.COSTUME.get();
        h.startSequence()
            .thenExecute(()->{f.click(a,P,WorkPrintShop.MANNEQUIN);h.assertTrue(count(a,suit)==1&&stage(f,WorkPrintShop.MANNEQUIN)==1,"one of them takes the suit down");said(c);
                f.click(c,P,WorkPrintShop.MANNEQUIN);h.assertTrue(count(c,suit)==0,"there is nothing on it for the other one now");var line=said(c);h.assertTrue(!line.contains("NOT FOR HIRE"),"and nobody reads them the tag of a suit that is not there: "+line);
                turnedAway(f,a,c);})
            .thenIdle(45)
            .thenExecute(()->{h.assertTrue(stage(f,WorkPrintShop.MANNEQUIN)==0,"with nobody looking the mannequin is dressed again");
                f.click(c,P,WorkPrintShop.MANNEQUIN);h.assertTrue(count(c,suit)==1,"and the other one has one of their own");turnedAway(f,a,c);})
            .thenIdle(45)
            .thenExecute(()->{h.assertTrue(stage(f,WorkPrintShop.MANNEQUIN)==1,"everybody has one: it stays bare");
                f.click(a,P,WorkPrintShop.MANNEQUIN);h.assertTrue(count(a,suit)==1,"nobody is given two");
                a.getInventory().clearContent();turnedAway(f,a,c);})
            .thenIdle(45)
            .thenExecute(()->{f.click(a,P,WorkPrintShop.MANNEQUIN);h.assertTrue(count(a,suit)==1,"whoever has lost theirs finds it where it hung");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_suits") public static void suitsDone(ServerLevel l){close();}

    /** The House's camera is taken from whoever carries it out of the shop, and it went back on its tripod only when everybody had left. */
    @GameTest(template="empty",batch="work_print_camera",timeoutTicks=2400)
    public static void theCameraAFriendWentOffWithIsOnItsTripodAgain(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_carrier",P);var c=f.player("work_print_stays",P);var camera=WorkPrintRegistry.CAMERA_ITEM.get();
        h.startSequence()
            .thenExecute(()->{f.click(a,P,WorkPrintShop.TRIPOD);h.assertTrue(count(a,camera)==1&&stage(f,WorkPrintShop.TRIPOD)==2,"one of them lifts the camera off");turnedAway(f,a,c);})
            .thenIdle(45)
            .thenExecute(()->{h.assertTrue(stage(f,WorkPrintShop.TRIPOD)==2,"while somebody in the shop has it the tripod is empty");f.leave(a);})
            .thenIdle(45)
            .thenExecute(()->h.assertTrue(count(a,camera)==0&&stage(f,WorkPrintShop.TRIPOD)==0,"gone with a friend, it is on its tripod again for whoever is still there: "+count(a,camera)+", "+stage(f,WorkPrintShop.TRIPOD)))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_camera") public static void cameraDone(ServerLevel l){close();}

    /** It films whoever stands on the mark in the suit. When they had left the game from there its light burned on, on an empty set. */
    @GameTest(template="empty",batch="work_print_light",timeoutTicks=2400)
    public static void theCamerasLightGoesOutWithWhoeverItWasFilming(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_filmed",P);f.player("work_print_watches",P);
        h.startSequence()
            .thenExecute(()->{a.setItemSlot(EquipmentSlot.CHEST,new ItemStack(WorkPrintRegistry.COSTUME.get()));var mark=Vec3.atBottomCenterOf(f.base(P).offset(WorkPrintShop.MARK));a.moveTo(mark.x,mark.y,mark.z,180,0);a.setYHeadRot(180);a.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->h.assertTrue(stage(f,WorkPrintShop.TRIPOD)==1,"on the mark, in the suit, they are being filmed"))
            .thenExecute(()->{NativeTestPlayers.remove(a);f.players.remove(a);}).thenIdle(45)
            .thenExecute(()->h.assertTrue(stage(f,WorkPrintShop.TRIPOD)==0,"nobody is on the mark, and the light is out"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_light") public static void lightDone(ServerLevel l){close();}

    /** The tape and the blank were in the decks and nowhere else: whoever left the game in the middle of it lost both, and there are three blanks. */
    @GameTest(template="empty",batch="work_print_quit",timeoutTicks=2400)
    public static void whatIsInTheDecksGoesWithWhoeverLeavesTheGame(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_quits",P);
        f.click(a,P,WorkPrintShop.RETURNS);f.click(a,P,WorkPrintShop.BLANKS);hold(h,a,WorkPrintRegistry.BLANK.get());f.click(a,P,WorkPrintShop.CART);hold(h,a,WorkPrintRegistry.TAPE.get());f.click(a,P,WorkPrintShop.CART);
        h.assertTrue(WorkPrint.viewing(a.getUUID())&&count(a,WorkPrintRegistry.TAPE.get())==0&&count(a,WorkPrintRegistry.BLANK.get())==0,"the tape and the blank are in the decks, and it dubs");
        // The game tells of it before the pack is written down (PlayerList.remove).
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(a));
        h.assertTrue(count(a,WorkPrintRegistry.TAPE.get())==1&&count(a,WorkPrintRegistry.BLANK.get())==1,"both are in the pack they come back with: "+count(a,WorkPrintRegistry.TAPE.get())+", "+count(a,WorkPrintRegistry.BLANK.get()));
        h.assertTrue(!WorkPrint.viewing(a.getUUID())&&!f.own(a,P).getBoolean("DeckB"),"and nothing is playing any more");
        h.succeed();
    }
    @AfterBatch(batch="work_print_quit") public static void quitDone(ServerLevel l){close();}

    /** What the shop kept in mind outlived the world it was in: a tape that was playing came out of the deck in the next one, into the pack of whoever was playing there. */
    @GameTest(template="empty",batch="work_print_stop",timeoutTicks=2400)
    public static void nothingGoesOnPlayingInTheWorldOpenedNext(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_stop",P);
        f.click(a,P,WorkPrintShop.RETURNS);hold(h,a,WorkPrintRegistry.TAPE.get());f.click(a,P,WorkPrintShop.CART);h.assertTrue(WorkPrint.viewing(a.getUUID()),"the tape is playing");
        LiteraryVignettes.stopped();h.assertTrue(!WorkPrint.viewing(a.getUUID()),"when the world is closed it stops");h.succeed();
    }
    @AfterBatch(batch="work_print_stop") public static void stopDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="work_print_still",timeoutTicks=2400)
    public static void whoeverStandsStillInTheSuitIsUnseenInTheWorldOpenedNextToo(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_still",P);p.setItemSlot(EquipmentSlot.CHEST,new ItemStack(WorkPrintRegistry.COSTUME.get()));
        try(var up=new Uptime(f.in.getServer())){
            up.tick(50,WorkPrint::tick);h.assertTrue(WorkPrint.unseen(p),"standing still in the suit, nothing that hunts by sight takes them for prey");
            LiteraryVignettes.stopped();up.restarted();up.tick(50,WorkPrint::tick);
            h.assertTrue(WorkPrint.unseen(p),"nor in the world opened next, where the server counts its ticks from the beginning");
        }
        h.succeed();
    }
    @AfterBatch(batch="work_print_still") public static void stillDone(ServerLevel l){close();}

    /** One phone, and a count for each of them: the first to pick up had stopped it for everybody, and it rang at whoever had nothing to do with it as if it were theirs. */
    @GameTest(template="empty",batch="work_print_phone",timeoutTicks=2400)
    public static void thePhoneRingsOnForWhoeverHasNotAnsweredIt(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_answers",P);var c=f.player("work_print_waits",P);var d=f.player("work_print_no_count",P);
        for(var p:new ServerPlayer[]{a,c}){counting(f,p,2);var own=f.own(p,P);own.putLong("LastCall",HouseCalendar.today(f.in.getServer())-1);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);f.arrive(p,P);}
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(f.own(a,P).getBoolean("Ringing")&&f.own(c,P).getBoolean("Ringing"),"it rings for both of them when they come in"))
            .thenExecute(()->{said(d);f.click(d,P,WorkPrintShop.PHONE);var line=said(d);h.assertTrue(!line.contains("dial tone"),"whoever it is not ringing for does not hear a dial tone in a phone that rings: "+line);
                h.assertTrue(stage(f,WorkPrintShop.PHONE)==1,"and it goes on");
                f.click(a,P,WorkPrintShop.PHONE);h.assertTrue(f.own(a,P).getInt("Calls")==1,"the first has their number");h.assertTrue(stage(f,WorkPrintShop.PHONE)==1,"and it rings on for the second");})
            .thenIdle(25)
            .thenExecute(()->{h.assertTrue(stage(f,WorkPrintShop.PHONE)==1&&f.own(c,P).getBoolean("Ringing"),"a second later too");
                f.click(c,P,WorkPrintShop.PHONE);h.assertTrue(f.own(c,P).getInt("Calls")==1&&stage(f,WorkPrintShop.PHONE)==0,"until they have picked up");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_phone") public static void phoneDone(ServerLevel l){close();}

    /** After a tape it had been heard once and never again, unless the tape had happened to run out on the shop's own beat. */
    @GameTest(template="empty",batch="work_print_rings",timeoutTicks=2400)
    public static void afterATapeThePhoneGoesOnRinging(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_rings",P);var l=f.level(P);
        h.startSequence()
            .thenExecute(()->{f.click(p,P,WorkPrintShop.RETURNS);hold(h,p,WorkPrintRegistry.TAPE.get());f.click(p,P,WorkPrintShop.CART);f.look(p,f.base(P).offset(WorkPrintShop.CRT));runOut(p);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ringing"),"the phone rings when the tape has run out"))
            .thenExecute(()->{var own=f.own(p,P);own.putLong("RangAt",l.getGameTime()-l.getServer().getTickCount()%20-7);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);NativeTestPlayers.flush(p);NativeTestPlayers.sounds(p);})
            .thenIdle(95)
            .thenExecute(()->{NativeTestPlayers.flush(p);long rings=NativeTestPlayers.sounds(p).stream().filter(s->s.getSound().value()==WorkPrintRegistry.RING.get()).count();
                h.assertTrue(rings>=2&&f.own(p,P).getBoolean("Ringing"),"and it goes on ringing until it is picked up: "+rings);})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_rings") public static void ringsDone(ServerLevel l){close();}

    /** The decks are the shop's, and what is in them is each reader's own: a friend's tape that has run to its end does not take the blank out of the deck beside it. */
    @GameTest(template="empty",batch="work_print_decks",timeoutTicks=2400)
    public static void aBlankIsStillInItsDeckWhenAFriendsTapeHasRun(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_blank",P);var c=f.player("work_print_plays",P);
        h.startSequence()
            .thenExecute(()->{f.click(a,P,WorkPrintShop.BLANKS);hold(h,a,WorkPrintRegistry.BLANK.get());f.click(a,P,WorkPrintShop.CART);h.assertTrue(stage(f,WorkPrintShop.CART)==2,"one of them puts a blank into the second deck");
                f.click(c,P,WorkPrintShop.RETURNS);hold(h,c,WorkPrintRegistry.TAPE.get());f.click(c,P,WorkPrintShop.CART);h.assertTrue(WorkPrint.viewing(c.getUUID())&&stage(f,WorkPrintShop.CART)==1,"the other one plays their tape");
                f.look(c,f.base(P).offset(WorkPrintShop.CRT));runOut(c);})
            .thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(c.getUUID()),"it runs to its end"))
            .thenExecute(()->h.assertTrue(f.own(a,P).getBoolean("DeckB")&&stage(f,WorkPrintShop.CART)==2&&stage(f,WorkPrintShop.CRT)==1,"the blank is where it was, and can be seen there: "+stage(f,WorkPrintShop.CART)))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_decks") public static void decksDone(ServerLevel l){close();}

    /**
     * One in the suit and one behind the camera: the film is both of theirs. The one behind it had read in the ledger that they had worn the suit and their friend had held the
     * camera, and each had to run the whole film again alone, with the other one standing in front of a dark screen.
     */
    @GameTest(template="empty",batch="work_print_two",timeoutTicks=2400)
    public static void theFilmTwoOfThemMadeIsSeenAndSignedForByBoth(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_suit",P);var c=f.player("work_print_lens",P);var b=f.base(P);var camera=WorkPrintRegistry.CAMERA_ITEM.get();int[] held={0};
        Runnable film=()->{c.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,a.getEyePosition());camera.onUseTick(f.in,c,c.getMainHandItem(),camera.getUseDuration(c.getMainHandItem(),c)-held[0]++);};
        h.startSequence()
            .thenExecute(()->{counting(f,a,2);counting(f,c,2);f.click(c,P,WorkPrintShop.TRIPOD);hold(h,c,camera);
                a.setItemSlot(EquipmentSlot.CHEST,new ItemStack(WorkPrintRegistry.COSTUME.get()));
                var mark=Vec3.atBottomCenterOf(b.offset(WorkPrintShop.MARK));a.moveTo(mark.x,mark.y,mark.z,180,0);a.setYHeadRot(180);a.setDeltaMovement(Vec3.ZERO);
                f.at(c,P,WorkPrintShop.TRIPOD.getX()+.5,0,WorkPrintShop.TRIPOD.getZ()-.5);})
            .thenExecuteFor(80,film)
            .thenExecute(()->{h.assertTrue(!f.own(a,P).getBoolean("SceneShot"),"with their back to it, it has not turned yet");a.setYRot(0);a.setYHeadRot(0);})
            .thenExecuteFor(8,film)
            .thenExecute(()->{h.assertTrue(count(a,WorkPrintRegistry.SCENE.get())==1&&count(c,WorkPrintRegistry.SCENE.get())==1&&f.own(a,P).getString("Partner").equals("work_print_lens")&&f.own(c,P).getString("Partner").equals("work_print_suit"),
                    "it turns round, and the friend's camera has the shot, for both of them");
                hold(h,a,WorkPrintRegistry.SCENE.get());f.click(a,P,WorkPrintShop.SPLICER);f.at(c,P,-8.5,0,-20.5);f.click(a,P,WorkPrintShop.FLATBED);
                h.assertTrue(WorkPrint.viewing(a.getUUID()),"one of them runs the whole film");h.assertTrue(WorkPrint.viewing(c.getUUID()),"and the friend who made it with them sees it too");
                for(var p:new ServerPlayer[]{a,c}){f.look(p,b.offset(WorkPrintShop.FLATBED));runOut(p);}})
            .thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(a.getUUID())&&!WorkPrint.viewing(c.getUUID()),"to the end of 88"))
            .thenExecute(()->{for(var p:new ServerPlayer[]{a,c})h.assertTrue(f.own(p,P).getBoolean("Ready")&&f.own(p,P).getString("Outcome").equals("finished_the_film"),"the count has stopped for "+p.getGameProfile().getName());
                String mine=WorkPrintTexts.accountText("work_print_suit",f.own(a,P)),theirs=WorkPrintTexts.accountText("work_print_lens",f.own(c,P));
                h.assertTrue(mine.contains("Wore the suit")&&mine.contains("work_print_lens held the camera"),"the ledger has who wore the suit: "+mine);
                h.assertTrue(!theirs.contains("Wore the suit")&&!theirs.contains("work_print_suit held the camera")&&theirs.contains("work_print_suit wore the suit"),"and who held the camera: "+theirs);
                String coda=SharedVignettes.together(P).coda(f.data(),c.getUUID(),"finished_the_film",java.util.List.of("work_print_suit"),java.util.List.of());
                h.assertTrue(coda.contains("work_print_suit")&&coda.contains("the suit")&&coda.contains("I "),"and so has the account they give of it afterward: "+coda);})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_two") public static void twoDone(ServerLevel l){close();}

    /** The suit hung knee-high beside the counter and the camera stood lower than the eye it films with. They are as tall as whoever uses them now, and a hand on the upper half of either is a hand on it. */
    @GameTest(template="empty",batch="work_print_tall",timeoutTicks=2400)
    public static void aHandOnTheUpperHalfIsAHandOnTheWholeOfIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_tall",P);var b=f.base(P);var suit=WorkPrintShop.MANNEQUIN;var tripod=WorkPrintShop.TRIPOD;var flatbed=WorkPrintShop.FLATBED;var camera=WorkPrintRegistry.CAMERA_ITEM.get();
        java.util.function.ToDoubleFunction<BlockPos> top=at->{var over=b.offset(at).above();var s=f.in.getBlockState(over).getShape(f.in,over);return s.isEmpty()?0:s.bounds().maxY;};
        h.startSequence()
            .thenExecute(()->{for(var at:new BlockPos[]{suit,tripod,flatbed})h.assertTrue(WorkPrintBlock.upper(f.in.getBlockState(b.offset(at).above()))&&top.applyAsDouble(at)>.6,"it reaches into the cell over it: "+f.in.getBlockState(b.offset(at).above()));
                f.click(p,P,flatbed.above());var line=said(p);h.assertTrue(line.contains("It ends at 87."),"a hand on the flatbed's screen is a hand on the flatbed: "+line);
                f.click(p,P,suit.above());h.assertTrue(count(p,WorkPrintRegistry.COSTUME.get())==1&&stage(f,suit)==1&&WorkPrintBlock.upper(f.in.getBlockState(b.offset(suit).above())),"taken hold of by the hood it comes down off its form: "+said(p));
                f.click(p,P,tripod.above());h.assertTrue(count(p,camera)==1&&stage(f,tripod)==2,"and the camera is lifted off by its upper half: "+said(p));
                h.assertTrue(top.applyAsDouble(tripod)<.4,"with only the tripod's head left there to take hold of: "+top.applyAsDouble(tripod));
                hold(h,p,camera);f.click(p,P,tripod.above());h.assertTrue(count(p,camera)==0&&stage(f,tripod)==0,"and goes back on the same way: "+said(p));
                // A shop of an older world has nothing over them.
                for(var at:new BlockPos[]{suit,tripod,flatbed})f.in.setBlockAndUpdate(b.offset(at).above(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());f.at(p,P,0,0,-3);})
            .thenIdle(45)
            .thenExecute(()->{for(var at:new BlockPos[]{suit,tripod,flatbed})h.assertTrue(WorkPrintBlock.upper(f.in.getBlockState(b.offset(at).above())),"in a shop built before they stand up too, once somebody is there: "+f.in.getBlockState(b.offset(at).above()));})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_tall") public static void tallDone(ServerLevel l){close();}

    /** What a wall shows to the room it is looked at from; null for a door. */
    private static String lining(net.minecraft.world.level.block.state.BlockState s,Direction room){
        if(s.getBlock() instanceof DoorBlock)return null;
        for(var name:WorkPrintRegistry.MATERIAL_NAMES)if(s.is(WorkPrintRegistry.material(name)))return name;
        if(!WorkPrintBlock.is(s,WorkPrintBlock.Kind.FLAT)||s.getValue(WorkPrintBlock.STAGE)<2)return s.toString();
        return s.getValue(WorkPrintBlock.FACING)!=room?"wall":s.getValue(WorkPrintBlock.STAGE)==2?"pegboard":"foam";
    }
    /** The walls two rooms share had been the shop's panels on both sides: the edit bay's pegboard and the booth's foam stopped partway. And a run of bare wall stood between the two middle racks. */
    @GameTest(template="empty",batch="work_print_walls",timeoutTicks=400)
    public static void eachRoomIsLinedWithItsOwnWallsAndNoWallStandsBetweenTheRacks(GameTestHelper h){
        var f=fixture(h);f.build(P);var b=f.base(P);var l=f.in;var wrong=new java.util.TreeSet<String>();
        record Room(String name,int x0,int x1,int z0,int z1,String north,String south,String east,String west){}
        for(var r:new Room[]{new Room("the edit bay",-16,-6,-26,-15,"pegboard","pegboard","pegboard","pegboard"),new Room("the sound booth",6,10,-19,-15,"foam","foam","foam","foam"),
            new Room("the back room",-4,4,-22,-15,"wall","wall","wall","wall"),new Room("the shop",-7,7,-13,-1,"wall","wall","wall","wall"),new Room("the set",-16,-4,-40,-28,"concrete","pegboard","concrete","concrete")})for(int y=0;y<4;y++){
            for(int x=r.x0;x<=r.x1;x++)for(var side:new Direction[]{Direction.NORTH,Direction.SOUTH}){var at=new BlockPos(x,y,side==Direction.NORTH?r.z0-1:r.z1+1);if(x==0&&at.getZ()==0&&y<2)continue; // the shop's own front door
                var shown=lining(l.getBlockState(b.offset(at)),side.getOpposite());if(shown!=null&&!shown.equals(side==Direction.NORTH?r.north:r.south))wrong.add(r.name+" "+side+" "+at.toShortString()+" "+shown);}
            for(int z=r.z0;z<=r.z1;z++)for(var side:new Direction[]{Direction.EAST,Direction.WEST}){var at=new BlockPos(side==Direction.WEST?r.x0-1:r.x1+1,y,z);
                var shown=lining(l.getBlockState(b.offset(at)),side.getOpposite());if(shown!=null&&!shown.equals(side==Direction.EAST?r.east:r.west))wrong.add(r.name+" "+side+" "+at.toShortString()+" "+shown);}
        }
        h.assertTrue(wrong.isEmpty(),"every wall is lined to its end, for the room it is seen from: "+wrong.size()+" are not, "+wrong.stream().limit(4).toList());
        for(var at:new BlockPos[]{new BlockPos(-3,-1,-14),new BlockPos(-5,-1,-19),new BlockPos(5,-1,-17),new BlockPos(-10,-1,-27)}){
            var under=lining(l.getBlockState(b.offset(at)),Direction.UP);h.assertTrue(l.getBlockState(b.offset(at).above()).getBlock() instanceof DoorBlock&&("concrete".equals(under)||"carpet".equals(under)),"there is a floor under the door, not a wall: "+at.toShortString()+" "+under);}
        for(int z=-4;z>=-7;z--){var s=l.getBlockState(b.offset(0,0,z));h.assertTrue(WorkPrintBlock.is(s,WorkPrintBlock.Kind.SHELF)&&s.getValue(WorkPrintBlock.STAGE)==3,"the two middle racks stand back to back on a frame of their own: "+s);
            if(z==-4||z==-7)h.assertTrue(s.getValue(WorkPrintBlock.FACING)==(z==-4?Direction.SOUTH:Direction.NORTH),"which shows its end to whoever comes along the aisle: "+s);}
        h.succeed();
    }
    @AfterBatch(batch="work_print_walls") public static void wallsDone(ServerLevel l){close();}

    /** The shelves of an older shop, its bare wall between the racks, its walls without their linings and its empty corners. */
    private static void old(ServerLevel l,BlockPos b){
        var wall=WorkPrintRegistry.material("wall").defaultBlockState();
        for(int z=-2;z>=-8;z--)for(int y=0;y<=1;y++){l.setBlockAndUpdate(b.offset(-7,y,z),WorkPrintBlock.of(WorkPrintBlock.Kind.SHELF,Direction.EAST,0));l.setBlockAndUpdate(b.offset(7,y,z),WorkPrintBlock.of(WorkPrintBlock.Kind.SHELF,Direction.WEST,0));}
        for(int z=-4;z>=-7;z--)l.setBlockAndUpdate(b.offset(0,0,z),wall);for(int z=-18;z<=-15;z++)l.setBlockAndUpdate(b.offset(-5,0,z),wall);l.setBlockAndUpdate(b.offset(4,0,-20),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }
    private static boolean furnished(ServerLevel l,BlockPos b){
        return WorkPrintBlock.is(l.getBlockState(b.offset(7,0,-2)),WorkPrintBlock.Kind.SHELF_NEW)&&WorkPrintBlock.is(l.getBlockState(b.offset(-7,1,-8)),WorkPrintBlock.Kind.SHELF_CULT)&&WorkPrintBlock.is(l.getBlockState(b.offset(0,0,-5)),WorkPrintBlock.Kind.SHELF)
            &&WorkPrintBlock.is(l.getBlockState(b.offset(-5,0,-16)),WorkPrintBlock.Kind.FLAT)&&WorkPrintBlock.is(l.getBlockState(b.offset(4,0,-20)),WorkPrintBlock.Kind.RACK);
    }
    /** A world that has its shop already gets the new one when nobody is in it to see that. */
    @GameTest(template="empty",batch="work_print_older",timeoutTicks=2400)
    public static void aShopOfAnOlderWorldIsFurnishedAnewForWhoeverComesInFirst(GameTestHelper h){
        var f=fixture(h);f.build(P);var l=f.in;var b=f.base(P);h.assertTrue(furnished(l,b),"a new shop is built so");
        // The way on is hung in the set's far wall after the shop is built.
        OnwardDoors.install(l,b,P);var on=b.offset(WorkPrintShop.EXIT_X,0,WorkPrintShop.EXIT_Z);var door=l.getBlockState(on);h.assertTrue(door.getBlock() instanceof DoorBlock,"the way on is there: "+door);
        old(l,b);var p=f.player("work_print_first",P);h.assertTrue(l.getBlockState(on)==door,"and stays there: "+l.getBlockState(on));
        h.assertTrue(furnished(l,b)&&l.getBlockState(b.offset(-3,0,-14)).getBlock() instanceof DoorBlock&&l.getBlockState(b.offset(WorkPrintShop.CRT)).getValue(WorkPrintBlock.STAGE)==1,"an older one is furnished anew as the first reader comes in, its doors and its set where they were");
        old(l,b);f.player("work_print_second",P);h.assertTrue(!furnished(l,b),"and never round somebody who stands in it");
        h.succeed();
    }
    @AfterBatch(batch="work_print_older") public static void olderDone(ServerLevel l){close();}

    /** After hours nothing is lit before the counter but the boxes over the shelves, and by them every shelf can be read. */
    @GameTest(template="empty",batch="work_print_lit",timeoutTicks=4800)
    public static void whatStandsOnTheShelvesCanBeMadeOut(GameTestHelper h){
        var f=fixture(h);f.player("work_print_reads",P);var l=f.in;var b=f.base(P);
        h.startSequence().thenWaitUntil(()->{
            for(var at:BlockPos.betweenClosed(b.offset(-7,0,-8),b.offset(7,1,-2))){var s=l.getBlockState(at);if(VideoCases.on(s).isEmpty())continue;var before=at.relative(s.getValue(WorkPrintBlock.FACING)).immutable();if(!l.getBlockState(before).isAir())continue;
                int light=NativeTestChunks.blockLight(l,before,6);h.assertTrue(light>=6,"the shelf at "+at.subtract(b).toShortString()+" has "+light+" of light before it");}
        }).thenSucceed();
    }
    @AfterBatch(batch="work_print_lit") public static void litDone(ServerLevel l){close();}

    /** Every case on the shelves is a film with a name, and a hand on it reads what it is: what is drawn there, not what stands beside it. */
    @GameTest(template="empty",batch="work_print_cases",timeoutTicks=2400)
    public static void aHandOnACaseReadsWhatItIs(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_browses",P);var l=f.in;var b=f.base(P);var found=new java.util.TreeSet<String>();int shelves=0,gaps=0;said(p);
        for(var at:BlockPos.betweenClosed(b.offset(-7,0,-8),b.offset(7,1,-2))){
            var s=l.getBlockState(at);var row=VideoCases.on(s);if(row.isEmpty())continue;var side=s.getValue(WorkPrintBlock.FACING);if(!l.getBlockState(at.relative(side)).isAir())continue;shelves++;
            p.moveTo(at.getX()+.5+side.getStepX()*1.5,b.getY(),at.getZ()+.5+side.getStepZ()*1.5);
            for(int i=0;i<row.size();i++){
                NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at.immutable(),
                    new net.minecraft.world.phys.BlockHitResult(VideoCases.middle(s,i).add(at.getX(),at.getY(),at.getZ()),side,at.immutable(),false)));
                var line=said(p);var film=row.get(i);if(film==null){gaps++;h.assertTrue(line.isEmpty(),"where nothing stands there is nothing to read: "+line);continue;}
                h.assertTrue(line.contains(film.name().toUpperCase(java.util.Locale.ROOT))&&line.contains(film.line()),"the case at "+at.subtract(b).toShortString()+", "+i+", is "+film.name()+": "+line);found.add(film.id());
            }
        }
        h.assertTrue(shelves==38&&gaps>0,"both walls, both sides of the middle racks and their two ends: "+shelves+", with gaps "+gaps);
        h.assertTrue(found.size()==VideoCases.titles().size()&&found.size()>=36,"every film the shop has is somewhere on its shelves: "+found.size()+" of "+VideoCases.titles().size());
        h.succeed();
    }
    @AfterBatch(batch="work_print_cases") public static void casesDone(ServerLevel l){close();}

    /** 0.4.831: each of the posters is for a film that somebody can put on here, and a hand on it says which; with the three on the lit stand, all six are to be seen by whoever looks round. */
    @GameTest(template="empty",batch="work_print_posters",timeoutTicks=2400)
    public static void thePostersAreForFilmsThatCanBeSeenHere(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_posters",P);var l=f.in;var b=f.base(P);var shown=new java.util.TreeSet<String>();said(p);
        for(var at:new BlockPos[]{b.offset(-5,1,-1),b.offset(5,1,-1),b.offset(-7,1,-10),b.offset(7,1,-10)}){
            var side=l.getBlockState(at).getValue(WorkPrintBlock.FACING);p.moveTo(at.getX()+.5+side.getStepX()*1.5,b.getY(),at.getZ()+.5+side.getStepZ()*1.5);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p,net.minecraft.world.InteractionHand.MAIN_HAND,at,new net.minecraft.world.phys.BlockHitResult(at.getCenter(),side,at,false)));
            var line=said(p);String one=null;for(var film:ShelfFilm.values()){var t=VideoCases.title(film);if(line.contains(t.name().toUpperCase(java.util.Locale.ROOT))&&line.contains(t.line()))one=film.key;}
            h.assertTrue(one!=null,"the poster at "+at.subtract(b).toShortString()+" says what it is for: "+line);shown.add(one);
        }
        h.assertTrue(shown.size()==4,"four films: "+shown);
        for(var title:VideoCases.on(WorkPrintBlock.of(WorkPrintBlock.Kind.SHELF,Direction.NORTH,3)))if(title!=null)shown.add(title.id());
        for(var film:ShelfFilm.values())h.assertTrue(shown.contains(film.key),film.key+" is on a poster or on the stand: "+shown);
        h.succeed();
    }
    @AfterBatch(batch="work_print_posters") public static void postersDone(ServerLevel l){close();}

    /** Four chairs before the set, for four readers, and each can be sat on. */
    @GameTest(template="empty",batch="work_print_chairs",timeoutTicks=2400)
    public static void fourReadersCanSitDownBeforeTheSet(GameTestHelper h){
        var f=fixture(h);int x=0;var seats=new int[]{-2,-1,1,2};
        for(var name:new String[]{"work_print_sits_a","work_print_sits_b","work_print_sits_c","work_print_sits_d"}){
            var p=f.player(name,P);var chair=f.base(P).offset(seats[x++],0,-18);p.moveTo(chair.getX()+.5,chair.getY(),chair.getZ()+1.5,35,0);
            h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(p,chair)&&p.isPassenger()&&Math.abs(net.minecraft.util.Mth.wrapDegrees(p.getYRot()-180))<1,"a chair each, turned to the set: "+name+" "+p.getYRot());
        }
        h.succeed();
    }
    @AfterBatch(batch="work_print_chairs") public static void chairsDone(ServerLevel l){close();}

    /** 0.4.831: what is written under a picture could not be read from where the chairs of 0.4.830 stand. A shop that has them gets them nearer, while nobody is in that room. */
    @GameTest(template="empty",batch="work_print_chairs_up",timeoutTicks=2400)
    public static void theChairsOfAnEarlierShopAreBroughtNearerToTheSet(GameTestHelper h){
        var f=fixture(h);var p=f.player("work_print_early",P);var l=f.in;var b=f.base(P);var seats=new int[]{-2,-1,1,2};
        java.util.function.IntFunction<Integer> row=z->{int n=0;for(int x:seats)if(WorkPrintBlock.is(l.getBlockState(b.offset(x,0,z)),WorkPrintBlock.Kind.CHAIR))n++;return n;};
        h.startSequence().thenExecute(()->{
            f.at(p,P,.5,0,-15.5);for(int x:seats){l.setBlockAndUpdate(b.offset(x,0,-18),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(b.offset(x,0,-17),WorkPrintBlock.of(WorkPrintBlock.Kind.CHAIR,Direction.NORTH));}
        }).thenIdle(45).thenExecute(()->{h.assertTrue(row.apply(-17)==4&&row.apply(-18)==0,"not before the eyes of somebody who stands behind them");f.at(p,P,.5,0,-3);})
            .thenIdle(45).thenExecute(()->h.assertTrue(row.apply(-17)==0&&row.apply(-18)==4,"all four, once they have gone out into the shop: "+row.apply(-17)+", "+row.apply(-18))).thenSucceed();
    }
    @AfterBatch(batch="work_print_chairs_up") public static void chairsUpDone(ServerLevel l){close();}

    /** Over the counter only its upper half can be seen, and the suit had come back onto its form for whoever stood looking at it. */
    @GameTest(template="empty",batch="work_print_seen",timeoutTicks=2400)
    public static void theSuitIsNotHungBackBeforeAnybodysEyes(GameTestHelper h){
        var f=fixture(h);var a=f.player("work_print_took",P);var c=f.player("work_print_watches",P);var at=WorkPrintShop.MANNEQUIN;
        h.startSequence()
            .thenExecute(()->{f.click(a,P,at);h.assertTrue(stage(f,at)==1,"one of them takes the suit");turnedAway(f,a);f.at(c,P,-4.5,0,-8.5);f.look(c,f.base(P).offset(at.above()));})
            .thenIdle(45)
            .thenExecute(()->{h.assertTrue(stage(f,at)==1,"while a friend looks at the bare form over the counter it stays bare");turnedAway(f,c);})
            .thenIdle(45)
            .thenExecute(()->h.assertTrue(stage(f,at)==0,"and when nobody looks, one hangs there for them"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="work_print_seen") public static void seenDone(ServerLevel l){close();}
}
