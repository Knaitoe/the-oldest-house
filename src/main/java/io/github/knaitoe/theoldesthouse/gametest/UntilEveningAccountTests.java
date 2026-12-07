package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): the account, in the reader's hands as the coach's door opens on the
 * hall, written from what was recorded; Until Evening as a Witness source, resolved by riding out and not by walking the cut; the
 * House dealing it once.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningAccountTests {
    private UntilEveningAccountTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_account_hands") public static void hands(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_carried") public static void carried(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_room") public static void room(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_once") public static void once(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_lines") public static void lines(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_note") public static void note(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_note_once") public static void noteOnce(ServerLevel l){UntilEveningTests.close();}

    /** The accounts a reader carries. */
    /** Whether the House would deal the story to this reader as their record stands, once it has taken them deep enough: from 0.4.778
     * it is dealt from depth 10, and a test reader has no depth of their own. */
    static boolean dealtDeep(LiteraryTests.Fixture f,ServerPlayer p){
        var deep=new LabyrinthData();var id=p.getUUID();
        for(int i=1;i<=UntilEvening.DEPTH;i++)deep.pushReturn(id,new LabyrinthData.Waypoint(io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR,new Vec3(i,64,0),0F,true));
        deep.setStateEntry(WitnessAccount.STATE,id.toString(),f.data().stateEntry(WitnessAccount.STATE,id.toString()));LiteraryVignettes.save(deep,id,P,f.own(p,P));
        return UntilEvening.dealable(deep,id)&&LiteraryVignettes.canDeal(deep,id,P);
    }
    static int accounts(ServerPlayer p){
        int n=0;var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var c=inv.getItem(i).get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null&&c.title().raw().equals("The account: Lowry Transfer"))n++;}
        return n;
    }
    static String firstPage(ServerPlayer p){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var c=inv.getItem(i).get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null&&c.title().raw().equals("The account: Lowry Transfer"))return c.pages().getFirst().raw().getString();}
        return "";
    }
    /** The plate from Benny, eaten. */
    static void eatThePlate(LiteraryTests.Fixture f,ServerPlayer p){
        UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);UntilEveningLastTests.holdThePlate(p);
        var s=p.getMainHandItem();var was=s.copy();var left=s.finishUsingItem(f.level(P),p);p.setItemInHand(InteractionHand.MAIN_HAND,left);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(p,was,0,left));
    }

    /** Out to the hall: the account in their hands, opening "One night at Lowry Transfer."; the Witness line; the story finished. */
    @GameTest(template="empty",batch="until_evening_account_hands",timeoutTicks=20000)
    public static void theAccountInTheirHands(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningOutTests.onNineteen(h,f,c,"hands")
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"Benny by the bin"))
            .thenExecute(()->{eatThePlate(f,c[0]);back[0]=UntilEveningTests.sendable(f,c[0]);
                h.assertTrue(dealtDeep(f,c[0]),"dealt while unfinished");})
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenExecute(()->UntilEveningOutTests.aboardB(f,c[0],0))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.TAKE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);
                h.assertTrue(accounts(p)==1,"the account: "+accounts(p));
                h.assertTrue(firstPage(p).startsWith("One night at Lowry Transfer."),"its opening: "+firstPage(p));
                h.assertTrue(own.getBoolean("Completed")&&own.getString("Outcome").equals("ate_at_lowry"),"finished, ate at Lowry: "+own.getString("Outcome"));
                h.assertTrue(own.contains("OutDay"),"the day they rode out, kept for afterwards");
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.UNTIL_EVENING),"the Witness line");
                h.assertFalse(dealtDeep(f,p),"never dealt again");})
            .thenSucceed();
    }

    /** With no room in their inventory, the account is owed, and is in their hands at the hall once there is room. */
    @GameTest(template="empty",batch="until_evening_account_room",timeoutTicks=20000)
    public static void theAccountWaitsForRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningOutTests.atTheDoors(h,f,c,"room")
            .thenExecute(()->{var p=c[0];back[0]=UntilEveningTests.sendable(f,p);
                var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)inv.setItem(i,new ItemStack(Items.COBBLESTONE,64));
                UntilEveningOutTests.aboardB(f,p,0);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];
                h.assertTrue(accounts(p)==0&&f.own(p,P).getBoolean("AccountOwed"),"owed: "+accounts(p));
                p.getInventory().setItem(0,ItemStack.EMPTY);})
            .thenIdle(20)
            .thenExecute(()->{var p=c[0];
                h.assertTrue(accounts(p)==1,"given: "+accounts(p));
                h.assertFalse(f.own(p,P).getBoolean("AccountOwed"),"no longer owed");})
            .thenSucceed();
    }

    /** An owed account is not given to a reader lying dead, whose inventory would not go with them: it waits until they are alive. */
    @GameTest(template="empty",batch="until_evening_account_dead",timeoutTicks=200)
    public static void anOwedAccountWaitsForTheLiving(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"until_evening_owed_dead");var d=LabyrinthData.get(h.getLevel().getServer());var id=p.getUUID();
        var own=LiteraryVignettes.personal(d,id,P);own.putLong("Committed",1);own.putString("Kiosk","COFFEE");own.putString(LowryOut.ENDING,"went_out_hungry");
        own.putBoolean("AccountOwed",true);LiteraryVignettes.save(d,id,P,own);
        p.setHealth(0);
        h.startSequence().thenIdle(12)
            .thenExecute(()->{h.assertTrue(accounts(p)==0&&LiteraryVignettes.personal(d,id,P).getBoolean("AccountOwed"),"not given to the dead: "+accounts(p));p.setHealth(20);})
            .thenIdle(12)
            .thenExecute(()->{h.assertTrue(accounts(p)==1&&!LiteraryVignettes.personal(d,id,P).getBoolean("AccountOwed"),"given once they are alive: "+accounts(p));NativeTestPlayers.remove(p);})
            .thenSucceed();
    }

    /** The bus out handling a reader twice gives one account. */
    @GameTest(template="empty",batch="until_evening_account_once",timeoutTicks=8000)
    public static void oneAccountOnly(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"once")
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);own.putString(LowryOut.ENDING,"went_out_hungry");
                LowryAccount.complete(p,own);LowryAccount.complete(p,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                h.assertTrue(accounts(p)==1,"one account: "+accounts(p));})
            .thenSucceed();
    }

    /** 0.4.795: walked into the snow: the snow's paragraph and the hall, who was still in their chairs, and no bus out. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theSnowIsWritten(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,LowrySnow.ENDING);own.putInt("SnowDay",7);
        var camp=new CompoundTag();camp.putIntArray(Integer.toString(LowryPeople.WALT),new int[]{2,LowryDeaths.SICK,0});own.put("Camp",camp);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("On day 7 I walked down the cut, past where it turned, and on into the snow.")&&all.contains("lay down in the snow."),"the snow: "+all);
        h.assertTrue(all.contains("Odile, Benny, Ro, Mrs. Tran and Daniel were still in our chairs when I walked down the cut."),"who was left: "+all);
        h.assertTrue(all.contains("I came to in the hall, with the stub of my ticket.")&&!all.contains("rode out")&&!all.contains("bay doors went up"),"no bus out: "+all);
        h.assertTrue(LowryAccount.witness(own,"Text.").equals("Text. I walked out into the snow."),"the Witness line: "+LowryAccount.witness(own,"Text."));
        h.succeed();
    }

    /** The account says whom, from the record: the plate, the board and the receipt side by side, and the bar last. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theAccountSaysWhom(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString("Kiosk","COFFEE");own.putInt("Plate",1);own.putInt("AtePlate",1);
        own.putString(LowryOut.ENDING,"ate_at_lowry");own.putInt("TookCandy",1);own.putLong("ReceiptDay",40);
        var lines=LowryAccount.lines(own);var all=String.join("\n",lines);
        h.assertTrue(lines.getFirst().equals("One night at Lowry Transfer."),"opens: "+lines.getFirst());
        h.assertTrue(all.contains("Benny brought me a plate from the fire. He said it was Walt, and that Walt said yes. I ate it."),"the plate: "+all);
        h.assertTrue(all.contains("The board over the bay said 19.")&&all.contains("My receipt from the last stop says 02/10, 11:52 PM."),"side by side: "+all);
        h.assertTrue(lines.getLast().endsWith("I took it."),"the bar last: "+lines.getLast());
        h.succeed();
    }
    /** Rudd's table, and what was eaten there never named. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theTableIsNeverNamed(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putInt("Table",5);own.putInt("AteAtTable",1);own.putString(LowryOut.ENDING,"ate_at_lowry");
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("On day 14 Rudd gave me a chair at his table in the staff room, and I ate there. Nobody said what it was."),"the table: "+all);
        for(var word:List.of("meat","flesh","body","bodies"))h.assertFalse(java.util.regex.Pattern.compile("\\b"+word+"\\b").matcher(all.toLowerCase(java.util.Locale.ROOT)).find(),"never named: "+word);
        h.succeed();
    }
    /** Decision 10: out hungry, having eaten nobody and fed every one of the six, has a line of its own. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void fedEverybody(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var fed=new CompoundTag();for(int i=0;i<6;i++)fed.putInt(Integer.toString(i),1);own.put("Fed",fed);
        var line="Each of the six I sat with had food from my hands at least once. I went out hungry.";
        h.assertTrue(LowryAccount.lines(own).contains(line),"fed everybody: "+LowryAccount.lines(own));
        fed.remove("5");own.put("Fed",fed);
        h.assertTrue(!LowryAccount.lines(own).contains(line)&&LowryAccount.lines(own).contains("I went out hungry."),"not everybody: "+LowryAccount.lines(own));
        h.succeed();
    }

    /** How far into its leg the ride is, for this reader. */
    static long legTicks(LiteraryTests.Fixture f,ServerPlayer p){return f.level(P).getGameTime()-UntilEvening.ride(f.base(P),p).legStart();}
    static boolean noteOpen(ServerPlayer p){
        if(!(p.containerMenu instanceof LiteraryVignettes.Pages pages))return false;var c=pages.original().get(DataComponents.WRITTEN_BOOK_CONTENT);
        return c!=null&&c.title().raw().equals("A note on the door");
    }

    /** 0.4.786 (owner: "please remove the content warning at the start of the vignette; there's already a universal one at the beginning
     * of the mod"): nothing opens as a reader comes aboard, the first leg's clock runs at once, and a hand on anyone aboard is only that. */
    @GameTest(template="empty",batch="until_evening_account_note",timeoutTicks=3000)
    public static void noNoteBeforeTheBus(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var start=new long[1];
        UntilEveningTests.riding(h,f,c,"unread")
            .thenExecute(()->{h.assertTrue(c[0].containerMenu==c[0].inventoryMenu,"nothing opens as they come aboard: "+c[0].containerMenu);start[0]=legTicks(f,c[0]);})
            .thenIdle(100)
            .thenExecute(()->{long t=legTicks(f,c[0]);h.assertTrue(t-start[0]>=99,"the first leg's clock runs: "+start[0]+" then "+t);
                h.assertTrue(UntilEveningQuartersTests.told(c[0]).stream().noneMatch(m->m.contains("note on the door")),"nobody is told to read a note: "+UntilEveningQuartersTests.told(c[0]));
                UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.WALT);h.assertTrue(!noteOpen(c[0]),"a hand on anyone aboard opens no note: "+c[0].containerMenu);
                var own=f.own(c[0],P);UntilEvening.arrive(c[0],f.base(P),own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(!noteOpen(c[0]),"nor does arriving again: "+c[0].containerMenu);})
            .thenSucceed();
    }

    /** 0.4.778: the account names a reader of the party who walked the cut, and the board's day. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theAccountNamesThem(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString("Kiosk","COFFEE");own.putString(LowryOut.ENDING,"went_out_hungry");
        var went=new CompoundTag();went.putInt("Ana",10);own.put("WentDown",went);
        var lines=LowryAccount.lines(own);
        h.assertTrue(lines.contains("Ana walked down the cut on day 10, and did not come back."),"named: "+lines);
        h.succeed();
    }
    /** 0.4.778: the Witness line names who rode out together. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void rodeOutTogether(GameTestHelper h){
        var scene=SharedVignettes.together(P);
        h.assertTrue(scene!=null,"a coda for riding out together");
        String line=scene.coda("ate_at_lowry",List.of("Ana"),List.of("Ben"));
        h.assertTrue(line.equals("Ana and Ben rode out on the coach with me."),"together: "+line);
        h.succeed();
    }

    /** 0.4.799, part 10: a record with Odile gone on day index 5, of hunger, where she lies, and who carried her (or none). */
    static CompoundTag goneOdile(int where,int[] by){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var camp=new CompoundTag();camp.putIntArray(Integer.toString(LowryPeople.ODILE),new int[]{5,LowryDeaths.HUNGER,0,where});
        if(by!=null)camp.putIntArray(LowryPeople.ODILE+"Bearers",by);own.put("Camp",camp);return own;
    }
    /** 0.4.799, part 10: who carried each of the six, and where: two carrying, one dragging, the back room, the staff door, never moved. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void whoCarriedThem(GameTestHelper h){
        int carry=LowryScenes.Kind.CARRY.ordinal(),drag=LowryScenes.Kind.DRAG.ordinal();
        int[][] by={{carry,LowryPeople.BENNY,LowryPeople.RO},{drag,LowryPeople.RO,-1},{carry,LowryPeople.BENNY,LowryPeople.RO},{carry,LowryPeople.DENA,LowryPeople.COPE},null};
        int[] where={LowryScenes.OUT,LowryScenes.OUT,LowryScenes.WASHROOM,LowryScenes.BREAK,LowryScenes.SEAT};
        String[] want={"Benny and Ro carried Odile out to the cut.","Ro dragged Odile out to the cut.","Benny and Ro carried Odile to the back room.",
            "Dena and Cope carried Odile through the staff door.","Nobody moved Odile."};
        for(int i=0;i<want.length;i++){var all=String.join("\n",LowryAccount.lines(goneOdile(where[i],by[i])));
            h.assertTrue(all.contains("Odile starved, in the night before day 14.")&&all.contains(want[i]),"case "+i+": "+all);}
        h.succeed();
    }
    /** 0.4.799, part 10: a stay saved before keeps three numbers for each of the dead and no bearers: the death is still told, and nothing more. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void anOldRecordStillReads(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var camp=new CompoundTag();camp.putIntArray(Integer.toString(LowryPeople.ODILE),new int[]{5,LowryDeaths.HUNGER,0});own.put("Camp",camp);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("Odile starved, in the night before day 14."),"the death: "+all);
        h.assertFalse(all.contains("null")||all.contains("carried")||all.contains("dragged")||all.contains("Nobody moved"),"nothing it cannot back: "+all);
        h.succeed();
    }
    /** 0.4.799, part 10: the other camps' named dead the story keeps, with their place, carried by their people. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theOtherCampsDead(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var camp=new CompoundTag();
        camp.putIntArray(Integer.toString(LowryPeople.GIL),new int[]{5,LowryDeaths.BEATEN,1,LowryScenes.BREAK});
        camp.putIntArray(Integer.toString(LowryPeople.GANNETT_B),new int[]{3,LowryDeaths.SICK,0,LowryScenes.OUT});own.put("Camp",camp);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("Gil was beaten to death on day 14. Gil was carried through the staff door."),"Gil, nobody seen to carry him: "+all);
        h.assertTrue(all.contains("One of the people in the back rows had been sick, and died in the night before day 7. They were carried out to the cut."),"Ruth: "+all);
        h.assertFalse(all.contains("Of the six I sat with, Gil"),"not among the six: "+all);
        // Part 10's review: who carried them, as the scene had it. Gil's are Rudd's people, not his own.
        camp.putIntArray(LowryPeople.GIL+"Bearers",new int[]{LowryScenes.Kind.CARRY.ordinal(),LowryPeople.COPE,LowryPeople.DENA});
        camp.putIntArray(LowryPeople.GANNETT_B+"Bearers",new int[]{LowryScenes.Kind.CARRY.ordinal(),LowryPeople.GANNETT_C,LowryPeople.GANNETT_D});
        all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("Gil was beaten to death on day 14. Cope and Dena carried Gil through the staff door."),"Gil's bearers by name: "+all);
        h.assertTrue(all.contains("died in the night before day 7. Their people carried them out to the cut."),"Ruth's, her own people: "+all);
        h.succeed();
    }
    /** 0.4.799, part 10: a body carried in the morning with the reader turned away: who carried it is kept, and where it lies. */
    @GameTest(template="empty",batch="until_evening_account_carried",timeoutTicks=4000)
    public static void carriedUnwatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningCarryTests.day7(h,f,c,"accountcarried")
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);UntilEvening.dawnNow(l,b);
                UntilEveningCarryTests.allStrong(b);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0&&LowryScenes.lies(f.base(P),LowryPeople.ODILE)!=LowryScenes.SEAT,"carried"))
            .thenExecute(()->{var camp=LowryAccount.camp(f.base(P));var by=camp.getIntArray(LowryPeople.ODILE+"Bearers");var g=camp.getIntArray(Integer.toString(LowryPeople.ODILE));
                h.assertTrue(by.length==3&&(by[0]==LowryScenes.Kind.CARRY.ordinal()||by[0]==LowryScenes.Kind.DRAG.ordinal())&&by[1]>=0,"who carried her: "+java.util.Arrays.toString(by));
                h.assertTrue(g.length==4&&g[3]==LowryScenes.lies(f.base(P),LowryPeople.ODILE),"where she lies: "+java.util.Arrays.toString(g));})
            .thenSucceed();
    }

    /** 0.4.799, part 10: one of the six the camp cut and ate: where, their leave as it stood, and what the reader did with theirs. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void eatenByLeave(GameTestHelper h){
        String[] leave={"Odile had never said.","Odile had given leave.","Odile had refused."};
        for(int v=0;v<3;v++){
            var own=goneOdile(LowryScenes.WASHROOM,null);var camp=own.getCompound("Camp");camp.putInt(LowryPeople.ODILE+"Leave",v);camp.putInt(LowryPeople.ODILE+"Used",2);
            own.putInt("AteOf",1<<LowryPeople.ODILE);
            var all=String.join("\n",LowryAccount.lines(own));
            h.assertTrue(all.contains("The camp cut Odile in the back room and ate. "+leave[v]+" I ate of Odile."),"leave "+v+": "+all);
        }
        var own=goneOdile(LowryScenes.WASHROOM,null);var camp=own.getCompound("Camp");camp.putInt(LowryPeople.ODILE+"Leave",1);camp.putInt(LowryPeople.ODILE+"Used",1);
        own.putInt("RefusedOf",1<<LowryPeople.ODILE);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("Odile had given leave. I would not eat of Odile."),"refused: "+all);
        h.assertFalse(String.join("\n",LowryAccount.lines(goneOdile(LowryScenes.WASHROOM,null))).contains("The camp cut"),"not cut, not said");
        h.succeed();
    }
    /** 0.4.799, part 10's review: Walt cut before the last day is told, with his leave as his letter gave it; Walt on a plate the reader
     * was handed is told by the plate, not twice. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void waltCutIsTold(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var camp=new CompoundTag();camp.putIntArray(Integer.toString(LowryPeople.WALT),new int[]{4,LowryDeaths.SICK,0,LowryScenes.WASHROOM});
        camp.putInt(LowryPeople.WALT+"Used",1);own.put("Camp",camp);own.putInt("AteOf",1<<LowryPeople.WALT);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("The camp cut Walt in the back room and ate. Walt had given leave in his letter. I ate of Walt."),"Walt cut on day 17: "+all);
        h.assertFalse(all.contains("Walt had never said."),"his letter was his leave: "+all);
        own.putInt("Plate",1);
        all=String.join("\n",LowryAccount.lines(own));
        h.assertFalse(all.contains("The camp cut Walt"),"the plate tells it: "+all);
        h.assertTrue(all.contains("He said it was Walt, and that Walt said yes."),"the plate: "+all);
        h.succeed();
    }
    /** 0.4.799, part 10: each reader the camp settled on, their leave, and whether this reader ate of them, by name; an old record's one line. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void readersEatenByName(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var eaten=new CompoundTag();eaten.putInt("Ann",14);eaten.putInt("Bo",17);own.put("Eaten",eaten);
        var gave=new CompoundTag();gave.putInt("Ann",1);gave.putInt("Bo",2);own.put("EatenGave",gave);
        var ate=new CompoundTag();ate.putInt("Ann",1);own.put("AteReaders",ate);own.putInt("AteReader",1);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("On day 14 the camp settled on Ann, and killed them on the floor in front of their chair. Ann had given leave. I ate of Ann."),"Ann: "+all);
        h.assertTrue(all.contains("On day 17 the camp settled on Bo, and killed them on the floor in front of their chair. Bo had refused."),"Bo: "+all);
        h.assertFalse(all.contains("I ate of Bo")||all.contains("I ate mine."),"not Bo, and no single line: "+all);
        var old=new CompoundTag();old.putLong("Committed",1);old.putString(LowryOut.ENDING,"went_out_hungry");
        var one=new CompoundTag();one.putInt("Ann",14);old.put("Eaten",one);old.putInt("AteReader",1);
        var said=String.join("\n",LowryAccount.lines(old));
        h.assertTrue(said.contains("I ate mine.")&&!said.contains("had given leave")&&!said.contains("had refused"),"an old record: "+said);
        h.succeed();
    }

    /** 0.4.799, part 10: a stand in front of a beating is not the stand for Lyle; only the stand for Lyle says so. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void aStandForGilIsNotTheLylesLine(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");own.put("Camp",new CompoundTag());
        own.putInt("Stood",1);own.putInt("StandBy",2);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertFalse(all.contains("When Rudd came out for Lyle, I stood"),"a stand elsewhere: "+all);
        h.assertTrue(all.contains("When Rudd came out for Lyle, nobody stood in front of him."),"nobody stood for Lyle: "+all);
        own.putInt("StoodLyle",1);own.putInt("StandBy",1);
        all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("When Rudd came out for Lyle, I stood in front of him"),"the stand for Lyle: "+all);
        h.succeed();
    }
    /** 0.4.799, part 10: each stand and joining, in order: joined, stood and it held, stood against a killing and it did not, and the
     * Sumner Falls people's own. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void standsAndJoinings(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var stands=new net.minecraft.nbt.ListTag();
        stands.add(stand(7,"one of the Sumner Falls people",2,0,0,LowryBeat.SUMNER));stands.add(stand(10,"Ro",1,0,0,0));
        stands.add(stand(14,"Mrs. Tran",2,0,1,0));stands.add(stand(17,"Odile",2,1,0,0));own.put("Stands",stands);
        var all=String.join("\n",LowryAccount.lines(own));
        String[] want={"On day 7 the people in the back rows set on one of the Sumner Falls people. I stood in front of them. They beat me down and went on.",
            "On day 10 the camp set on Ro, and I joined in.","On day 14 the camp set on Mrs. Tran. I stood in front of them, and they stopped.",
            "On day 17 the camp set on Odile to kill. I stood in front of them. They beat me down and went on."};
        int at=-1;for(var w:want){int i=all.indexOf(w);h.assertTrue(i>at,"in order, "+w+": "+all);at=i;}
        h.assertFalse(all.contains("set on one of their own"),"the Sumner Falls people did not beat their own: "+all);
        h.succeed();
    }
    /** Part 10's review: a beating is told as done by the people who did it, by the camp of the first who struck: Corliss's people beating
     * a reader down, the back rows on the Sumner Falls man, the six on one of their own. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void aBeatingIsTheirsWhoStruck(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var stands=new net.minecraft.nbt.ListTag();
        var ann=stand(12,"Ann",2,0,0,0);ann.putInt("By",LowryPeople.Camp.CORLISS.ordinal()+1);stands.add(ann);
        var sumner=stand(7,"one of the Sumner Falls people",1,0,0,LowryBeat.SUMNER);sumner.putInt("By",LowryPeople.Camp.GANNETT.ordinal()+1);stands.add(sumner);
        var ro=stand(10,"Ro",2,0,1,0);ro.putInt("By",LowryPeople.Camp.ASHBY.ordinal()+1);stands.add(ro);own.put("Stands",stands);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("On day 12 Corliss's people set on Ann. I stood in front of them. They beat me down and went on."),"Corliss's people: "+all);
        h.assertTrue(all.contains("On day 7 the people in the back rows set on one of the Sumner Falls people, and I joined in."),"the back rows: "+all);
        h.assertTrue(all.contains("On day 10 the camp set on Ro. I stood in front of them, and they stopped."),"the six: "+all);
        h.succeed();
    }
    static CompoundTag stand(int day,String who,int did,int kill,int held,int script){
        var t=new CompoundTag();t.putInt("Day",day);t.putString("Who",who);t.putInt("Did",did);t.putInt("Kill",kill);t.putInt("Held",held);t.putInt("Script",script);return t;
    }
    /** 0.4.799, part 10: standing in front of Corliss's people, speaking against the cutting, and asking for leave. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theOtherStands(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        own.putInt("StoodCorliss",1);own.putInt("Objected",1);own.putInt("AskedOf",1<<LowryPeople.ODILE|1<<LowryPeople.TRAN);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("When Corliss's people came for our dead, I stood in front of them, and was knocked down."),"Corliss: "+all);
        h.assertTrue(all.contains("When the camp cut its dead, I spoke against it."),"objected: "+all);
        h.assertTrue(all.contains("I asked Odile and Mrs. Tran for leave."),"asked: "+all);
        h.succeed();
    }

    /** 0.4.799, part 10: Walt's letter as it went: given and carried out, given and lost, taken from his lap. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theLetterAsItWent(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");own.putInt("Letter",1);own.putInt("LetterOut",1);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("Walt gave me a letter for his daughter, and I said I would see it got to her.")&&!all.contains("I did not have it"),"carried out: "+all);
        own.remove("LetterOut");all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("and I said I would see it got to her. I did not have it when I left."),"lost: "+all);
        own.putInt("Letter",2);own.putInt("LetterOut",1);all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("While Walt slept I took the letter he was writing to his daughter from his lap.")&&!all.contains("Walt gave me"),"taken: "+all);
        h.succeed();
    }
    /** 0.4.799, part 10: what the reader read, by name; and nothing said when they read nothing. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void whatIRead(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        own.putInt("Read",LowryReading.LETTER|LowryReading.LIST|LowryReading.book(LowryReading.WESTERN));
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("I read Walt's letter, the passenger list on the office desk and Dust at Little Bend."),"read: "+all);
        own.putInt("Read",0);
        h.assertFalse(String.join("\n",LowryAccount.lines(own)).contains("I read"),"read nothing");
        h.succeed();
    }
    /** 0.4.799, part 10: the cards: with whom, won and lost, what was lost, the pack, Ro called, and Rudd's box. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theCards(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var hands=new net.minecraft.nbt.ListTag();
        hands.add(hand(LowryPeople.RO,4,LowryCards.SHELL,InBetween.WIN));hands.add(hand(LowryPeople.RO,7,LowryCards.COAT,InBetween.LOSE));
        hands.add(hand(LowryPeople.RUDD,10,LowryCards.QUARTER,InBetween.POST));own.put("Hands",hands);
        own.putString("PackFrom","Ro");own.putInt("CalledRo",3);own.putInt("RoRefused",3);own.putInt("RuddBox",1);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("I played cards with Ro twice and with Rudd once. I won one hand and lost two. I lost a coat and a quarter at it."),"the hands: "+all);
        h.assertTrue(all.contains("I came away with Ro's pack of cards."),"the pack: "+all);
        h.assertTrue(all.contains("I called Ro on his dealing. He hit me."),"called: "+all);
        h.assertTrue(all.contains("I lost our camp's box to Rudd at cards, and gave it up."),"paid: "+all);
        own.putInt("RuddBox",2);h.assertTrue(String.join("\n",LowryAccount.lines(own)).contains("I lost our camp's box to Rudd at cards, and would not give it up. Cope beat me down, and they took it anyway."),"refused");
        own.putInt("RuddBox",3);h.assertTrue(String.join("\n",LowryAccount.lines(own)).contains("I lost our camp's box to Rudd at cards, and still owed it when I left."),"owed");
        h.succeed();
    }
    static CompoundTag hand(int who,int day,int kind,int out){var t=new CompoundTag();t.putInt("Who",who);t.putInt("Day",day);t.putInt("Kind",kind);t.putInt("Out",out);return t;}
}
