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
    /** Who of the camp is gone: the day index, what of, and 0.4.788's 1 for one who died in the waking day (LowryHours), by who. */
    static CompoundTag camp(UntilEvening.Run r){
        var camp=new CompoundTag();
        for(int w:CAMP){var g=r.gone.get(w);if(g!=null&&g.length>=2)camp.putIntArray(Integer.toString(w),new int[]{g[0],g[1],r.stilled.contains(w)?1:0});
            // 0.4.795: one a reader struck to death, and who (LowryBlows).
            var by=r.killedBy.get(w);if(by!=null)camp.putString(w+"By",by);}
        return camp;
    }
    /** At the bus out: who of the camp was gone and how, the stand, the receipt's date and the plate carried out. */
    static void facts(UntilEvening.Run r,ServerPlayer p,CompoundTag own){
        own.put("Camp",camp(r));own.putInt("StandBy",r.stand);own.putInt("StandTaken",r.ruddTakes+1);own.remove("ReceiptDay");own.remove("PlateOut");
        long at=-1;var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){
            var s=inv.getItem(i);
            if(LowryLast.ours(s,r.id))own.putInt("PlateOut",1);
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
        if(own.getInt("Letter")>0)letter.add(burned.getInt("letter")>0?"Walt gave me a letter for his daughter.":"Walt gave me a letter for his daughter, and I said I would see it got to her.");
        if(own.getBoolean("HeardLeave"))letter.add("On day 17 I heard Walt give his leave.");
        if(!letter.isEmpty())out.add(String.join(" ",letter));
        // 0.4.794: the other camps, seen eating (LowryGannett).
        if(own.getBoolean("SawAdaEaten"))out.add("On day 17 the people in the back rows cut Ada where they had laid her, and cooked her at their bin, and ate. One of them would not.");
        // 0.4.795: whom the reader beat to death (LowryBlows), in the order they did it.
        for(var one:own.getList("KilledList",net.minecraft.nbt.Tag.TAG_COMPOUND)){var k=(CompoundTag)one;out.add("On day "+k.getInt("Day")+" I beat "+k.getString("Name")+" to death.");}
        if(own.getBoolean("SawCorliss"))out.add("On the night of day 17 I kept watch. Cope and Dena came out of the staff door for the people in the back rows. One of the men would not go, and they killed him on the floor at the end of his row. They walked the other two through the staff door.");
        boolean eaten=own.getString(LowryOut.ENDING).equals(LowryPick.EATEN);
        boolean snow=own.getString(LowryOut.ENDING).equals(LowrySnow.ENDING);
        if(own.contains("Camp")&&!eaten)out.add(day19(own,snow));
        // 0.4.794: a reader of the party the camp settled on, in the order they went; and whether this reader ate of them.
        var ate=own.getCompound("Eaten");var eatenNames=new ArrayList<>(ate.getAllKeys());
        eatenNames.sort(java.util.Comparator.<String>comparingInt(ate::getInt).thenComparing(java.util.Comparator.naturalOrder()));
        // The final review of part 5: the pieces handed round only if this reader was handed one.
        var handed=own.getCompound("Handed");
        for(var name:eatenNames)out.add("On day "+ate.getInt(name)+" the camp settled on "+name+", and killed them on the floor in front of their chair."+(handed.contains(name)?" The next afternoon they handed round pieces of "+name+".":""));
        if(!eatenNames.isEmpty()&&own.getInt("AteReader")>0)out.add("I ate mine.");
        else if(!eatenNames.isEmpty()&&own.getInt("RefusedReader")>0)out.add("I did not eat mine.");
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
            out.add("On the road out Rudd turned round in his seat and held a candy bar out to me from his sack. The sack was half full of them. "+took);
        }
        return out;
    }
    /** Who was fed and by whom; what was taken; the table. */
    private static String food(CompoundTag own){
        var s=new ArrayList<String>();var fed=names(own.getCompound("Fed"));
        s.add(fed.isEmpty()?"I gave nobody food.":"I gave food to "+list(fed)+".");
        if(own.getInt("TookMore")>0)s.add("I took more than my share from our box.");
        var stole=own.getCompound("Stole");for(var c:LowryPeople.Camp.values())if(stole.getInt(c.name())>0)s.add("I took from the "+LowryTexts.campName(c)+" box.");
        int caught=own.getInt("Caught");if(caught>0)s.add("I was caught at another camp's box "+times(caught)+".");
        var traded=names(own.getCompound("Traded"));if(!traded.isEmpty())s.add("I made a bargain with "+list(traded)+".");
        if(own.getInt("LostAtCards")>0)s.add("I lost at cards.");
        if(own.getInt("Table")>0)s.add("On day "+board(own.getInt("Table"))+" Rudd gave me a chair at his table in the staff room"+(own.getInt("AteAtTable")>0?", and I ate there. Nobody said what it was.":"."));
        else if(own.getBoolean("TableRefused"))s.add("Rudd offered me a chair at his table, and I said no.");
        return String.join(" ",s);
    }
    /** Who of the camp was gone by the last day, and how; the stand; who rode out. */
    private static String day19(CompoundTag own,boolean snow){
        var s=new ArrayList<String>();var camp=own.getCompound("Camp");
        for(int w:CAMP){
            var g=camp.getIntArray(Integer.toString(w));if(g.length<2)continue;String n=name(w);int d=board(g[0]);
            // 0.4.788: one who died in the waking day died on it; one found in the morning, in the night before.
            String when=g.length>2&&g[2]==1?" on day "+d+".":" in the night before day "+d+".";
            switch(g[1]){
                case LowryDeaths.HUNGER->s.add(n+" starved"+(g.length>2&&g[2]==1?"":",")+when);
                case LowryDeaths.COLD->s.add("The cold took "+n+when);
                case LowryDeaths.SICK->s.add(n+" had been sick, and died"+when);
                // 0.4.793: a beating that killed (LowryBeat) is always in the waking day.
                case LowryDeaths.BEATEN->s.add(n+" was beaten to death on day "+d+".");
                // 0.4.794: the one the camp settled on (LowryPick), also always in the waking day.
                case LowryDeaths.KILLED->s.add("The camp killed "+n+" on day "+d+".");
                // 0.4.795: struck to death by a reader; this reader's own say so above (LowryBlows).
                case LowryDeaths.STRUCK->{if(!LowryAccount.killedBy(own,n))s.add((camp.contains(w+"By")?camp.getString(w+"By"):"Somebody")+" beat "+n+" to death on day "+d+".");}
                // Ro and Lyle go with Rudd on the last day, and the stand says so.
                case LowryDeaths.TAKEN->{if(g[0]<UntilEvening.LAST)s.add(n+" went through the staff door with Rudd on day "+d+".");}
                default->s.add(n+" was gone by day "+d+".");
            }
        }
        // 0.4.794: with Ro gone, Rudd takes the strongest left in his place, or, with nobody, Lyle after all. A stay saved before had Ro.
        int taken=own.contains("StandTaken")?own.getInt("StandTaken")-1:LowryPeople.RO;String t=taken>=0?name(taken):"";
        if(own.getInt("Stood")>0&&taken<0)s.add("When Rudd came out for Lyle, I stood in front of him. They beat me down. There was nobody else of ours to take, and Lyle went through the staff door with him.");
        else if(own.getInt("Stood")>0)s.add("When Rudd came out for Lyle, I stood in front of him, and "+t+" stood up beside me. They beat us down. Rudd took "+t+" through the staff door instead, and let Lyle be.");
        else if(own.getInt("StandBy")==1&&taken<0)s.add("When Rudd came out for Lyle, one of us stood in front of him. There was nobody else of ours to take, and Lyle went through the staff door with him.");
        else if(own.getInt("StandBy")==1)s.add("When Rudd came out for Lyle, one of us stood in front of him, and "+t+" stood up beside them. Rudd took "+t+" through the staff door instead, and let Lyle be.");
        else if(own.getInt("StandBy")==2)s.add("When Rudd came out for Lyle, nobody stood in front of him. Lyle went through the staff door with him.");
        var rode=new ArrayList<String>();for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)if(!camp.contains(Integer.toString(w)))rode.add(name(w));
        // 0.4.795: one who walked into the snow says who was still in their chairs when they went (LowrySnow).
        if(snow)s.add(rode.isEmpty()?"None of the six I sat with was alive when I walked down the cut.":list(rode)+(rode.size()==1?" was":" were")+" still in our chairs when I walked down the cut.");
        else s.add(rode.isEmpty()?"None of the six I sat with rode out.":"Of the six I sat with, "+list(rode)+" rode out with me.");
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
