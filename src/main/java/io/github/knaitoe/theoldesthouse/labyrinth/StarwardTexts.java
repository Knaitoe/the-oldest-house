package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** 0.4.812, Starward (docs/STARWARD_0_4_812.md): the course card and what the course says to a reader. */
public final class StarwardTexts {
    private StarwardTexts(){}
    /** The door's line in the House. */
    public static final String HINT="Same suit, no line to haul on. Run it as fast as you like.";
    public static final String WELCOME="The suit again, and no line to haul on this time, only a reel at each checkpoint. Out through the hatch, along the course to the deck at the far end. The clock starts when you leave the ledge.";
    public static final String RULES_1="STARWARD\n1. The clock starts when you step off the ledge.\n2. Visit every lit pad in order to rank. Clip on to save your place (optional). A fall costs time."; 
    public static final String RULES_2="3. The wreckage drifts. Time your jump.\n4. Run to jump farther.\n5. Finish on the far deck. Its clip returns you to the start.\n6. The clip on the ledge starts you over."; 
    public static final String RULES=RULES_1+"\n"+RULES_2;
    public static final String FELL="The reel snaps tight and draws you back.";
    public static final String ALREADY="You're already clipped on here.";
    public static final String AGAIN="Back on the ledge. The clock starts when you step off.";

    /** The card on the dock's wall, as a paper to carry: the rules. */
    public static ItemStack source(){
        return HouseWriting.book("The course card","Starward",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,RULES_1),HouseWriting.page(HouseWriting.WritingStyle.PLAIN,RULES_2)));
    }
    /** A time in ticks as minutes, seconds and tenths: 1:04.3. */
    public static String time(int ticks){int tenths=ticks/2;return (tenths/600)+":"+String.format(java.util.Locale.ROOT,"%02d",(tenths/10)%60)+"."+(tenths%10);}
    public static String clipped(int n,int of){return n==of?"Clipped on at the last checkpoint. Only the long leaps are left.":"Clipped on. Checkpoint "+n+" of "+of+".";}
    public static String running(int ticks,int checkpoint,int of,boolean unclipped){
        return time(ticks)+(checkpoint<=0?"   from the ledge":"   checkpoint "+checkpoint+" of "+of)+(unclipped?"   (clip on here to keep your place)":"");
    }
    /** Under the time in the middle of the screen at the finish: the place on the board, the reader's best, or a practice run. */
    public static String subtitle(boolean ranked,boolean best,int bestTicks,int place){
        return !ranked?"Practice run":place>0?"Number "+place+" on the board":best?"Your best yet":"Your best is "+time(bestTicks);
    }
    public static String finished(int ticks,boolean best,int bestTicks,int place){
        String out="Finished in "+time(ticks)+"."+(best?" Your best yet!":" Your best is "+time(bestTicks)+".");
        return place>0?out+" That's number "+place+" on the board.":out;
    }
    public static String other(String name,int ticks,int place){return name+" finished in "+time(ticks)+(place>0?", number "+place+" on the board.":".");}
    public static String yourBest(int ticks,int runs){return "Your best: "+time(ticks)+" ("+runs+(runs==1?" run)":" runs)");}
    public static String board(List<Starward.Time> times){
        if(times.isEmpty())return "THE BOARD\nNo times yet. Be the first.";
        var out=new StringBuilder("THE BOARD");
        for(int i=0;i<times.size();i++)out.append("\n").append(i+1).append(". ").append(times.get(i).name()).append("  ").append(time(times.get(i).ticks()));
        return out.toString();
    }
}
