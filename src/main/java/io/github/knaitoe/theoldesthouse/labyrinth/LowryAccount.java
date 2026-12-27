package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): the account.
 * <p>
 * As the coach's door opens on the hall for a reader, what the stay knows and their own record does not is written into it (who of
 * the camp was gone, and how; how the stand went; the receipt's date; whether they carried the plate out), and the account is written
 * from that record and put in their hands, with the Witness line, and the story is finished. With no room in their hands the account
 * is owed, and given at the hall once there is room. The account draws no conclusion: the board's count and the receipt's date stand
 * side by side.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryAccount {
    private LowryAccount(){}
    /** The Ashby six and Lyle, whose goings the account gives. */
    private static final int[] CAMP={LowryPeople.WALT,LowryPeople.ODILE,LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN,LowryPeople.DANIEL,LowryPeople.LYLE};

    /** For tests: what the account would keep of the camp's dead, as the copy stands. */
    public static CompoundTag camp(net.minecraft.core.BlockPos b){var r=UntilEvening.run(b);return r==null?new CompoundTag():camp(r);}
    /** 0.4.799: the other camps' dead the story keeps by name: Ruth, Gil and Ada. */
    private static final int[] OTHERS={LowryPeople.GANNETT_B,LowryPeople.GIL,LowryPeople.ADA};
    /** Who of the camp is gone: the day index, what of, and 0.4.788's 1 for one who died in the waking day (LowryHours), by who.
     * 0.4.799: and, for the six and the other camps' named dead, where they lie (LowryScenes' places) and who carried them
     * ({@code <w>Bearers}: the scene's kind, head and feet); for the six, their leave as it stood ({@code <w>Leave}) and how often the camp cut them
     * ({@code <w>Used}). Lyle is never moved. */
    static CompoundTag camp(UntilEvening.Run r){
        var camp=new CompoundTag();
        for(int w:CAMP){var g=r.gone.get(w);if(g==null||g.length<2)continue;int still=r.stilled.contains(w)?1:0;
            if(w<LowryBox.SIX){
                camp.putIntArray(Integer.toString(w),new int[]{g[0],g[1],still,r.lies[w]&3});
                var by=r.carriedBy.get(w);if(by!=null)camp.putIntArray(w+"Bearers",by.clone());
                if(r.leaves[w]!=LowryCarry.NONE)camp.putInt(w+"Leave",r.leaves[w]);if(r.used[w]>0)camp.putInt(w+"Used",r.used[w]);
            }else camp.putIntArray(Integer.toString(w),new int[]{g[0],g[1],still});
            // 0.4.795: one a reader struck to death, and who (LowryBlows).
            var by=r.killedBy.get(w);if(by!=null)camp.putString(w+"By",by);}
        for(int w:OTHERS){var g=r.gone.get(w);if(g==null||g.length<2)continue;
            camp.putIntArray(Integer.toString(w),new int[]{g[0],g[1],r.stilled.contains(w)?1:0,LowryScenes.moved(r,w)?LowryScenes.placeOf(w):LowryScenes.SEAT});
            // Part 10's review: who carried them, as for the six.
            var by=r.carriedBy.get(w);if(by!=null)camp.putIntArray(w+"Bearers",by.clone());}
        return camp;
    }
    /** At the bus out: who of the camp was gone and how, the stand, the receipt's date and the plate carried out. */
    static void facts(UntilEvening.Run r,ServerPlayer p,CompoundTag own){
        own.put("Camp",camp(r));own.putInt("StandBy",r.stand);own.putInt("StandTaken",r.ruddTakes+1);own.remove("ReceiptDay");own.remove("PlateOut");
        own.remove("LetterOut");
        long at=-1;var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){
            var s=inv.getItem(i);
            if(LowryLast.ours(s,r.id))own.putInt("PlateOut",1);
            // 0.4.799: Walt's letter of this stay, carried out (LowryLetter).
            if(s.is(LowryRegistry.LETTER.get())){var c=s.get(DataComponents.CUSTOM_DATA);if(c!=null&&c.copyTag().getInt(LowryLetter.RUN)==r.id)own.putInt("LetterOut",1);}
            var d=s.is(LowryRegistry.RECEIPT.get())?s.get(DataComponents.CUSTOM_DATA):null;
            // The newest receipt they carry is this stay's.
            if(d!=null&&d.copyTag().contains("Day")&&d.copyTag().getLong("At")>at){at=d.copyTag().getLong("At");own.putLong("ReceiptDay",d.copyTag().getLong("Day"));}
        }
    }

    /** The ending, given once: the account in their hands (or owed), the Witness line, the story finished. */
    public static void complete(ServerPlayer p,CompoundTag own){
        if(own.getBoolean("Completed"))return;
        own.putBoolean("Ready",true);own.putString("Outcome",own.getString(LowryOut.ENDING));
        give(p,own);
        var story=WitnessAccount.Story.of(UntilEvening.PLACE.id());if(story!=null)WitnessAccount.resolve(p,story,own.getString("Outcome"));
        own.putBoolean("Completed",true);LabyrinthData.get(p.server).setCompleted(UntilEvening.PLACE.id(),true);
        // 0.4.778: the House day they rode out, for the chime afterwards (LowryAfter).
        own.putLong(LowryAfter.OUT_DAY,io.github.knaitoe.theoldesthouse.house.HouseCalendar.today(p.server));
    }
    private static void give(ServerPlayer p,CompoundTag own){
        var book=LiteraryTexts.ending(p.getGameProfile().getName(),UntilEvening.PLACE,own);
        // A reader lying dead is not given it: their inventory does not go with them when they get up again.
        if(p.isAlive()&&p.getInventory().add(book))own.remove("AccountOwed");else own.putBoolean("AccountOwed",true);
    }
    /** Twice a second: an owed account to a living reader out of the place with room for it. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();if(s.getTickCount()%10!=6)return;LabyrinthData d=null;
        for(var p:s.getPlayerList().getPlayers()){
            if(!p.isAlive()||p.getInventory().getFreeSlot()<0||LiteraryVignettes.inside(p,UntilEvening.PLACE))continue;
            if(d==null)d=LabyrinthData.get(s);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
            if(!own.getBoolean("AccountOwed"))continue;
            give(p,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        }
    }

    /** The Witness line: the story's, and how the reader came out. */
    public static String witness(CompoundTag own,String text){
        return switch(own.getString(LowryOut.ENDING)){case "ate_at_lowry"->text+" I ate there.";case "went_out_hungry"->text+" I went out hungry.";
            // 0.4.794: settled on by the camp and killed (LowryPick).
            case LowryPick.EATEN->text+" I was eaten at Lowry Transfer."+(own.getInt("EatenLeave")==1?" I said they could.":"");
            // 0.4.795: walked into the snow past the cut (LowrySnow).
            case LowrySnow.ENDING->text+" I walked out into the snow.";default->text;};
    }

    /** The account's paragraphs, from the reader's own record. */
    public static List<String> lines(CompoundTag own){
        var out=new ArrayList<String>();
        out.add("One night at Lowry Transfer.");
        out.add("I rode a night coach through a snowstorm. I had a ticket with my name on it, marked ONE WAY, and the line where it should have said where to was rubbed away.");
        out.add(switch(own.getString("Kiosk")){
            case "COFFEE"->"At the last stop, a kiosk lit up in the snow, I bought a coffee with the change I was given.";
            case "CANDY"->"At the last stop, a kiosk lit up in the snow, I bought a candy bar with the change I was given.";
            case "NOTHING"->"At the last stop, a kiosk lit up in the snow, I bought nothing and kept the change.";
            default->"The coach stopped once, at a kiosk lit up in the snow. I did not get off.";});
        if(own.getLong("Committed")==0){out.add("I went back up the aisle and out the way I came in, before the coach pulled in.");return out;}
        out.add("At Lowry Transfer I stepped down onto the bay, and the coach door shut behind me. The road was closed. I sat with the people off the Ashby coach: Walt, Odile, Benny, Ro, Mrs. Tran and Daniel.");
        out.add(food(own));
        switch(own.getInt("Beating")){
            case 1->out.add("The night they beat Gil, I joined in.");
            case 2->out.add("The night they beat Gil, I stood against it, and was knocked down.");
            case 3->out.add("The night they beat Gil, I kept watch and did nothing.");
            default->{}
        }
        int calls=own.getInt("Calls");
        if(calls==1)out.add("I called out once from the pay phone. Somebody answered. I never placed the voice.");
        else if(calls>1)out.add("I called out from the pay phone "+words(calls)+" times. Somebody answered each time, fainter each time. I never placed the voice.");
        var burned=own.getCompound("Burned");var fire=new ArrayList<String>();
        if(burned.getInt("paperback")>0)fire.add("the paperback");
        if(burned.getInt("map")>0)fire.add("the route map");
        if(burned.getInt("coat")>0)fire.add(burned.getInt("coat")==1?"a coat":"coats");
        if(burned.getInt("cigarettes")>0)fire.add("the cigarettes");
        int pages=burned.getInt("page");if(pages>0)fire.add(pages==1?"a page of my journal":words(pages)+" pages of my journal");
        if(burned.getInt("letter")>0)fire.add("Walt's letter");
        if(!fire.isEmpty())out.add("I put "+list(fire)+" on our fire.");
        var letter=new ArrayList<String>();
        // 0.4.799 (the final review of 0.4.798): the letter as it went: given or taken from his lap, and carried out or not.
        boolean burnt=burned.getInt("letter")>0,carried=own.getInt("LetterOut")>0;String lost=burnt||carried?"":" I did not have it when I left.";
        switch(own.getInt("Letter")){
            case 1->letter.add(burnt?"Walt gave me a letter for his daughter.":"Walt gave me a letter for his daughter, and I said I would see it got to her."+lost);
            case 2->letter.add("While Walt slept I took the letter he was writing to his daughter from his lap."+lost);
            // 0.4.799: taken from another reader's pockets (LowryReaders), or come by some other way; the robbing has its own line.
            default->{if(carried)letter.add("I carried Walt's letter out with me.");}
        }
        if(own.getBoolean("HeardLeave"))letter.add("On day 17 I heard Walt give his leave.");
        if(!letter.isEmpty())out.add(String.join(" ",letter));
        var read=read(own.getInt("Read"));if(!read.isEmpty())out.add("I read "+list(read)+".");
        var cards=cards(own);if(!cards.isEmpty())out.add(cards);
        // 0.4.799: each beating the reader joined or stood in front of, in order, and the other stands.
        for(var one:own.getList("Stands",net.minecraft.nbt.Tag.TAG_COMPOUND))out.add(stand((CompoundTag)one));
        if(own.getInt("StoodCorliss")>0)out.add("When Corliss's people came for our dead, I stood in front of them, and was knocked down.");
        if(own.getInt("Objected")>0)out.add("When the camp cut its dead, I spoke against it.");
        var asked=new ArrayList<String>();for(int w=0;w<LowryBox.SIX;w++)if((own.getInt("AskedOf")>>w&1)!=0)asked.add(name(w));
        if(!asked.isEmpty())out.add("I asked "+list(asked)+" for leave.");
        // 0.4.799: another reader's pockets, and one's own (LowryReaders).
        for(var one:own.getList("RobbedReaders",net.minecraft.nbt.Tag.TAG_COMPOUND)){var t=(CompoundTag)one;String n=t.getString("Name");
            out.add("I went through "+n+"'s pockets while they "+(t.getInt("Down")>0?"were down":"slept")+", and took "+t.getString("Thing")+".");}
        for(var one:own.getList("RobbedBy",net.minecraft.nbt.Tag.TAG_COMPOUND)){var t=(CompoundTag)one;
            out.add(t.getString("Seer")+" told me "+t.getString("Name")+" had been in my pockets while I "+(t.getInt("Down")>0?"was down":"slept")+".");}
        // 0.4.794: the other camps, seen eating (LowryGannett).
        if(own.getBoolean("SawAdaEaten"))out.add("On day 17 the people in the back rows cut Ada where they had laid her, and cooked her at their bin, and ate. One of them would not.");
        // 0.4.795: whom the reader beat to death (LowryBlows), in the order they did it.
        for(var one:own.getList("KilledList",net.minecraft.nbt.Tag.TAG_COMPOUND)){var k=(CompoundTag)one;out.add("On day "+k.getInt("Day")+" I beat "+k.getString("Name")+" to death.");}
        if(own.getBoolean("SawCorliss"))out.add("On the night of day 17 I kept watch. Cope and Dena came out of the staff door for the people in the back rows. One of the men would not go, and they killed him on the floor at the end of his row. They walked the other two through the staff door.");
        boolean eaten=own.getString(LowryOut.ENDING).equals(LowryPick.EATEN);
        boolean snow=own.getString(LowryOut.ENDING).equals(LowrySnow.ENDING);
        if(own.contains("Camp")&&!eaten)out.add(day19(own,snow));
        // 0.4.799: the other camps' dead the story keeps, and where their people carried them.
        if(own.contains("Camp"))out.addAll(others(own));
        // 0.4.794: a reader of the party the camp settled on, in the order they went; and whether this reader ate of them.
        var ate=own.getCompound("Eaten");var eatenNames=new ArrayList<>(ate.getAllKeys());
        eatenNames.sort(java.util.Comparator.<String>comparingInt(ate::getInt).thenComparing(java.util.Comparator.naturalOrder()));
        // The final review of part 5: the pieces handed round only if this reader was handed one.
        var handed=own.getCompound("Handed");
        // 0.4.799: each one's leave, and whether this reader ate of them, by name; a record from before has the one line it had.
        var gave=own.getCompound("EatenGave");var ateOf=own.getCompound("AteReaders");var refusedOf=own.getCompound("RefusedReaders");
        boolean byName=own.contains("EatenGave")||own.contains("AteReaders")||own.contains("RefusedReaders");
        for(var name:eatenNames){
            var line=new StringBuilder("On day "+ate.getInt(name)+" the camp settled on "+name+", and killed them on the floor in front of their chair.");
            if(gave.getInt(name)==1)line.append(" ").append(name).append(" had given leave.");else if(gave.getInt(name)==2)line.append(" ").append(name).append(" had refused.");
            if(handed.contains(name))line.append(" The next afternoon they passed around pieces of ").append(name).append(".");
            if(ateOf.getInt(name)>0)line.append(" I ate of ").append(name).append(".");else if(refusedOf.getInt(name)>0)line.append(" I would not eat of ").append(name).append(".");
            out.add(line.toString());
        }
        if(!byName&&!eatenNames.isEmpty()&&own.getInt("AteReader")>0)out.add("I ate mine.");
        else if(!byName&&!eatenNames.isEmpty()&&own.getInt("RefusedReader")>0)out.add("I did not eat mine.");
        if(eaten){
            out.add("On day "+own.getInt("EatenDay")+" the camp settled on me. They asked me for my leave"+(own.getInt("EatenLeave")==1
                ?", and I gave it. One of them held me still on the floor in front of my chair until it was over."
                :", and I would not give it. Two of them held me down on the floor in front of my chair, and the third struck me with a slat until it was over."));
            out.add("I came to in the hall, with the stub of my ticket.");
        }
        // 0.4.795: the snow past the cut (LowrySnow).
        if(snow){
            out.add("On day "+own.getInt("SnowDay")+" I walked down the cut, past where it turned, and on into the snow. For a while the light of the terminal was behind me, and then it was not. I walked until I could not, and lay down in the snow.");
            out.add("I came to in the hall, with the stub of my ticket.");
        }
        // 0.4.778: a reader of the party who walked the cut, in the order they went.
        var went=own.getCompound("WentDown");var names=new ArrayList<>(went.getAllKeys());
        names.sort(java.util.Comparator.<String>comparingInt(went::getInt).thenComparing(java.util.Comparator.naturalOrder()));
        for(var name:names)out.add(name+" walked down the cut on day "+went.getInt(name)+", and did not come back.");
        if(own.getInt("Plate")>0){
            String did=own.getInt("AtePlate")>0?"I ate it.":own.getInt("PlateGiven")>0?"I gave it to "+name(own.getInt("PlateGiven")-1)+", who ate it."
                :burned.getInt("plate")>0?"I put it on the fire.":own.getInt("PlateOut")>0?"I carried it out with me.":own.getInt("PlateDown")>0?"I set it down and left it.":"";
            out.add(("Benny brought me a plate from the fire. He said it was Walt, and that Walt said yes. "+did).trim());
        }
        String ending=own.getString(LowryOut.ENDING);
        if(ending.equals("went_out_hungry"))out.add(fedEverybody(own)?"Each of the six I sat with had food from my hands at least once. I went out hungry.":"I went out hungry.");
        if(ending.equals("ate_at_lowry")||ending.equals("went_out_hungry")){
            String bus="When the bay doors went up, a coach was running in the bay with the first night's driver at the wheel. He tore my ticket. The board over the bay said 19.";
            if(own.contains("ReceiptDay"))bus+=" My receipt from the last stop says "+LowryThings.date(own.getLong("ReceiptDay"))+", 11:52 PM.";
            out.add(bus+" The clock on the dash said 10:52 AM.");
            String took=switch(own.getInt("TookCandy")){case 1->"I took it.";case 2->"I left his hand out there.";default->"I did not answer him.";};
            out.add("On the road out Rudd turned around in his seat and held a candy bar out to me from his sack. The sack was half full of them. "+took);
        }
        return out;
    }
    /** Who was fed and by whom; what was taken; the table. */
    private static String food(CompoundTag own){
        var s=new ArrayList<String>();var fed=names(own.getCompound("Fed"));
        s.add(fed.isEmpty()?"I gave nobody food.":"I gave food to "+list(fed)+".");
        if(own.getInt("TookMore")>0)s.add("I took more than my share from our box.");
        var stole=own.getCompound("Stole");for(var c:LowryPeople.Camp.values())if(stole.getInt(c.name())>0)s.add("I took from the "+LowryTexts.campName(c)+" box.");
        // 0.4.826: not always at a box: a pocket, Walt's lap and another reader are answered for alike (LowryBox.caught).
        int caught=own.getInt("Caught");if(caught>0)s.add("Another camp caught me stealing "+times(caught)+".");
        var traded=names(own.getCompound("Traded"));if(!traded.isEmpty())s.add("I made a bargain with "+list(traded)+".");
        // A record from before 0.4.799 has no hands, only that the reader lost.
        if(own.getInt("LostAtCards")>0&&!own.contains("Hands"))s.add("I lost at cards.");
        if(own.getInt("Table")>0)s.add("On day "+board(own.getInt("Table"))+" Rudd gave me a chair at his table in the staff room"+(own.getInt("AteAtTable")>0?", and I ate there. Nobody said what it was.":"."));
        else if(own.getBoolean("TableRefused"))s.add("Rudd offered me a chair at his table, and I said no.");
        return String.join(" ",s);
    }
    /** Who of the camp was gone by the last day, and how; the stand; who rode out. */
    private static String day19(CompoundTag own,boolean snow){
        var s=new ArrayList<String>();var camp=own.getCompound("Camp");
        for(int w:CAMP){
            var g=camp.getIntArray(Integer.toString(w));if(g.length<2)continue;String n=name(w);
            var said=death(own,camp,w,n,g);if(said!=null)s.add(said);
            // 0.4.799: who carried them, and where; one taken through the staff door, and Walt on the plate, are told elsewhere.
            if(g.length>3&&g[1]!=LowryDeaths.TAKEN&&!(w==LowryPeople.WALT&&own.getInt("Plate")>0))s.add(carried(n,g[3],camp.getIntArray(w+"Bearers")));
            // Part 10's review: Walt cut before the last day is told here; Walt on a plate the reader was handed, by the plate.
            if(camp.getInt(w+"Used")>0&&!(w==LowryPeople.WALT&&own.getInt("Plate")>0))s.add(cut(own,camp,w,n));
        }
        // 0.4.794: with Ro gone, Rudd takes the strongest left in his place, or, with nobody, Lyle after all. A stay saved before had Ro.
        int taken=own.contains("StandTaken")?own.getInt("StandTaken")-1:LowryPeople.RO;String t=taken>=0?name(taken):"";
        // 0.4.799: the stand for Lyle alone (own StoodLyle). A record from before kept it as Stood, which a stand in a beating also counted,
        // so that is not read: such a reader's stand reads as one of us standing.
        boolean stood=own.getInt("StoodLyle")>0;
        if(stood&&taken<0)s.add("When Rudd came out for Lyle, I stood in front of him. They beat me down. There was nobody else of ours to take, and Lyle went through the staff door with him.");
        else if(stood)s.add("When Rudd came out for Lyle, I stood in front of him, and "+t+" stood up beside me. They beat us down. Rudd took "+t+" through the staff door instead, and let Lyle be.");
        else if(own.getInt("StandBy")==1&&taken<0)s.add("When Rudd came out for Lyle, one of us stood in front of him. There was nobody else of ours to take, and Lyle went through the staff door with him.");
        else if(own.getInt("StandBy")==1)s.add("When Rudd came out for Lyle, one of us stood in front of him, and "+t+" stood up beside them. Rudd took "+t+" through the staff door instead, and let Lyle be.");
        else if(own.getInt("StandBy")==2)s.add("When Rudd came out for Lyle, nobody stood in front of him. Lyle went through the staff door with him.");
        var rode=new ArrayList<String>();for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)if(!camp.contains(Integer.toString(w)))rode.add(name(w));
        // 0.4.795: one who walked into the snow says who was still in their chairs when they went (LowrySnow).
        if(snow)s.add(rode.isEmpty()?"None of the six I sat with was alive when I walked down the cut.":list(rode)+(rode.size()==1?" was":" were")+" still in our chairs when I walked down the cut.");
        else s.add(rode.isEmpty()?"None of the six I sat with rode out.":"Of the six I sat with, "+list(rode)+" rode out with me.");
        return String.join(" ",s);
    }
    /** One of the camp's going, or null where another line tells it: one this reader struck down, and Ro or Lyle taken on the last day. */
    private static @javax.annotation.Nullable String death(CompoundTag own,CompoundTag camp,int w,String n,int[] g){
        int d=board(g[0]);
        // 0.4.788: one who died in the waking day died on it; one found in the morning, in the night before.
        String when=g.length>2&&g[2]==1?" on day "+d+".":" in the night before day "+d+".";
        return switch(g[1]){
            case LowryDeaths.HUNGER->n+" starved"+(g.length>2&&g[2]==1?"":",")+when;
            case LowryDeaths.COLD->"The cold took "+n+when;
            case LowryDeaths.SICK->n+" had been sick, and died"+when;
            // 0.4.793: a beating that killed (LowryBeat) is always in the waking day.
            case LowryDeaths.BEATEN->n+" was beaten to death on day "+d+".";
            // 0.4.794: the one the camp settled on (LowryPick), also always in the waking day.
            case LowryDeaths.KILLED->"The camp killed "+n+" on day "+d+".";
            // 0.4.795: struck to death by a reader; this reader's own say so above (LowryBlows).
            case LowryDeaths.STRUCK->killedBy(own,n)?null:(camp.contains(w+"By")?camp.getString(w+"By"):"Somebody")+" beat "+n+" to death on day "+d+".";
            // Ro and Lyle go with Rudd on the last day, and the stand says so.
            case LowryDeaths.TAKEN->g[0]<UntilEvening.LAST?n+" went through the staff door with Rudd on day "+d+".":null;
            default->n+" was gone by day "+d+".";
        };
    }
    /** 0.4.799: who moved one of the six, and where to; or that nobody did. */
    private static String carried(String n,int where,int[] by){
        if(where==LowryScenes.SEAT)return "Nobody moved "+n+".";
        String to=place(where);
        if(by.length<3||by[1]<0)return n+" was carried "+to+".";
        if(by[0]==LowryScenes.Kind.DRAG.ordinal()||by[2]<0)return name(by[1])+(by[0]==LowryScenes.Kind.DRAG.ordinal()?" dragged ":" carried ")+n+" "+to+".";
        return name(by[1])+" and "+name(by[2])+" carried "+n+" "+to+".";
    }
    private static String place(int where){
        return switch(where){case LowryScenes.WASHROOM->"to the back room";case LowryScenes.BREAK->"through the staff door";case LowryScenes.CORNER->"to their corner";default->"out to the cut";};
    }
    /** 0.4.799: one of the six the camp cut: their leave as it stood, and whether this reader ate of them. Walt's is his letter's
     * (LowryLetter), whatever he was asked. */
    private static String cut(CompoundTag own,CompoundTag camp,int w,String n){
        String leave=w==LowryPeople.WALT?n+" had given leave in his letter.":switch(camp.getInt(w+"Leave")){case LowryCarry.GIVEN->n+" had given leave.";case LowryCarry.REFUSED->n+" had refused.";default->n+" had never said.";};
        String did=(own.getInt("AteOf")>>w&1)!=0?" I ate of "+n+".":(own.getInt("RefusedOf")>>w&1)!=0?" I would not eat of "+n+".":"";
        return "The camp cut "+n+" in the back room and ate. "+leave+did;
    }
    /** 0.4.799: the other camps' named dead, and where their people carried them. */
    private static List<String> others(CompoundTag own){
        var out=new ArrayList<String>();var camp=own.getCompound("Camp");
        for(int w:OTHERS){
            var g=camp.getIntArray(Integer.toString(w));if(g.length<2)continue;
            String n=w==LowryPeople.GANNETT_B?LowryTexts.killed(w):name(w);var said=death(own,camp,w,n,g);if(said==null)continue;
            said=Character.toUpperCase(said.charAt(0))+said.substring(1);
            // Part 10's review: carried by their own people, so said; by others (Gil, by Rudd's), by name; with nobody seen to, only where.
            if(g.length>3&&g[3]!=LowryScenes.SEAT){var by=camp.getIntArray(w+"Bearers");boolean them=w==LowryPeople.GANNETT_B;
                if(by.length==3&&by[1]>=0&&LowryPeople.camp(by[1])!=LowryPeople.camp(w))said+=" "+carried(n,g[3],by);
                else if(by.length==3&&by[1]>=0)said+=" Their people carried "+(them?"them":n)+" "+place(g[3])+".";
                else said+=" "+(them?"They were":n+" was")+" carried "+place(g[3])+".";}
            out.add(said);
        }
        return out;
    }
    /** 0.4.799: one beating the reader joined or stood in front of (LowryBeat): who did it, whom, and how it went. Part 10's review: who
     * did it is whose people struck (own Stands' By); a record from before has the back rows for the Sumner Falls man and the camp else. */
    private static String stand(CompoundTag t){
        int day=t.getInt("Day");String who=t.getString("Who");int by=t.getInt("By")-1;
        var camp=by>=0&&by<LowryPeople.Camp.values().length?LowryPeople.Camp.values()[by]:t.getInt("Script")==LowryBeat.SUMNER?LowryPeople.Camp.GANNETT:LowryPeople.Camp.ASHBY;
        String people=switch(camp){case CORLISS->"Corliss's people";case SUMNER_FALLS->"the Sumner Falls people";case GANNETT->"the people in the back rows";default->"the camp";};
        String set="On day "+day+" "+people+" set on "+who+(t.getInt("Kill")>0?" to kill.":".");
        if(t.getInt("Did")==1)return set.substring(0,set.length()-1)+", and I joined in.";
        return set+(t.getInt("Held")>0?" I stood in front of them, and they stopped.":" I stood in front of them. They beat me down and went on.");
    }
    /** 0.4.799: what the reader read in the stay (LowryReading), in the order the account gives it. */
    private static List<String> read(int bits){
        var out=new ArrayList<String>();
        if((bits&LowryReading.LETTER)!=0)out.add("Walt's letter");
        if((bits&LowryReading.LIST)!=0)out.add("the passenger list on the office desk");
        if((bits&LowryReading.COUNT)!=0)out.add("Odile's count");
        for(int t=0;t<LowryReading.TITLES;t++)if((bits&LowryReading.book(t))!=0)out.add(LowryReading.TITLE[t]);
        return out;
    }
    /** 0.4.799: the cards (LowryCards): with whom and how often, won and lost, what was lost at it, the pack, Ro called, and Rudd's box. */
    private static String cards(CompoundTag own){
        var s=new ArrayList<String>();var hands=own.getList("Hands",net.minecraft.nbt.Tag.TAG_COMPOUND);
        if(!hands.isEmpty()){
            var with=new java.util.LinkedHashMap<Integer,Integer>();int won=0,lost=0;var gone=new java.util.LinkedHashMap<Integer,Integer>();
            for(var one:hands){var h=(CompoundTag)one;with.merge(h.getInt("Who"),1,Integer::sum);
                if(h.getInt("Out")==InBetween.WIN)won++;else{lost++;int k=h.getInt("Kind");if(k!=LowryCards.SHELL&&k!=LowryCards.BOX)gone.merge(k,1,Integer::sum);}}
            var people=new ArrayList<String>();with.forEach((w,n)->people.add("with "+name(w)+" "+times(n)));
            s.add("I played cards "+list(people)+".");
            if(lost==0)s.add(won==1?"I won it.":"I won every hand.");
            else if(won==0)s.add(lost==1?"I lost it.":"I lost every hand.");
            else s.add("I won "+words(won)+(won==1?" hand":" hands")+" and lost "+words(lost)+".");
            var things=new ArrayList<String>();
            gone.forEach((k,n)->things.add(switch(k){
                case LowryCards.FOOD->"food";case LowryCards.QUARTER->n==1?"a quarter":words(n)+" quarters";
                case LowryCards.CIGARETTES->"cigarettes";default->n==1?"a coat":words(n)+" coats";}));
            if(!things.isEmpty())s.add("I lost "+list(things)+" at it.");
        }
        if(own.contains("PackFrom"))s.add("I came away with "+own.getString("PackFrom")+"'s pack of cards.");
        if(own.getInt("CalledRo")>0)s.add(own.getInt("RoRefused")>0?"I called Ro on his dealing. He hit me.":"I called Ro on his dealing, and he gave back what he had taken.");
        switch(own.getInt("RuddBox")){
            case 1->s.add("I lost our camp's box to Rudd at cards, and gave it up.");
            case 2->s.add("I lost our camp's box to Rudd at cards, and would not give it up. Cope beat me down, and they took it anyway.");
            case LowryCards.OWED->s.add("I lost our camp's box to Rudd at cards, and still owed it when I left.");
            default->{}
        }
        return String.join(" ",s);
    }
    /** Decision 10: every one of the six had food from the reader, and the reader ate neither the plate nor at Rudd's table. */
    /** 0.4.795: whether the reader beat this one to death themselves (LowryBlows). */
    static boolean killedBy(CompoundTag own,String name){for(var one:own.getList("KilledList",net.minecraft.nbt.Tag.TAG_COMPOUND))if(((CompoundTag)one).getString("Name").equals(name))return true;return false;}
    private static boolean fedEverybody(CompoundTag own){
        if(own.getInt("AtePlate")>0||own.getInt("AteAtTable")>0)return false;
        var fed=own.getCompound("Fed");for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)if(fed.getInt(Integer.toString(w))<=0)return false;
        return true;
    }
    static int board(int day){return UntilEvening.BOARD[Math.max(0,Math.min(UntilEvening.BOARD.length-1,day))];}
    private static String name(int who){return who>=0&&who<LowryTexts.NAMES.length?LowryTexts.NAMES[who]:"somebody";}
    /** The names a compound keyed by who holds, in the cast's order. */
    private static List<String> names(CompoundTag t){
        var out=new ArrayList<String>();
        for(int w=0;w<LowryTexts.NAMES.length;w++)if(t.getInt(Integer.toString(w))>0)out.add(LowryTexts.NAMES[w]);
        return out;
    }
    static String list(List<String> n){return n.size()<2?(n.isEmpty()?"":n.getFirst()):String.join(", ",n.subList(0,n.size()-1))+" and "+n.getLast();}
    private static String times(int n){return n==1?"once":n==2?"twice":words(n)+" times";}
    private static String words(int n){String[] w={"no","one","two","three","four","five","six","seven","eight","nine","ten"};return n>=0&&n<w.length?w[n]:Integer.toString(n);}
}
