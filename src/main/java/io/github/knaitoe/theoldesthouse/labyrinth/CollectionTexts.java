package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 0.4.809, The Night Collection (NightCollection, docs/NIGHT_COLLECTION_0_4_809.md): the notice, what the street says, the account. */
public final class CollectionTexts {
    private CollectionTexts(){}
    /** The door's line in the House: nothing in it names the truck. */
    public static final String HINT="Somebody wants the bins brought in. They are up at five.";

    /** The first paper: the council's notice, cable-tied to the first lamp post. */
    public static ItemStack source(){
        return HouseWriting.book("A notice","The council",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "WASTE COLLECTION\n\nCollections on this street now take place at night.\n\nPlease leave your bin by your porch."),
            HouseWriting.page(HouseWriting.WritingStyle.PLAIN,"Bulky items may be left beside it.\n\nDo not approach the vehicle while it is working.")));
    }

    // ------------------------------------------------------------------------------------------------ number 4
    public static final String UPSTAIRS="Upstairs at number 4";
    public static final String VOICE="Excuse me. Yes, you. When that lot's been, would you bring the bins back in? They leave them out every week. I'm up at five.";
    public static final String ALL_RIGHT="All right.",WHICH="Which ones?",WALK_ON="Walk on.";
    public static final String THANKS="Thank you.",WHICH_ONES="Five, six and seven. Theirs never get put back. I'm up at five.";
    public static final String SHUTS="The window shuts.",LIT="Upstairs at number 4, a light goes on, and off again.";

    // ------------------------------------------------------------------------------------------------ the street
    public static final String MIND="Mind your back.";
    public static final String HANDLE="You take the bin by its handle.",SET_DOWN="You set the bin down in its place by the porch.",
        NOT_HERE="This bin goes by the porch it came from.",BIN_STAYS="The bin is full. The truck has not been yet.",
        LATCH="The panel has a latch.",NOT_NOW="Somebody is coming back down the path.",DARK="Behind the panel it is dark. A light in there shows nothing.",
        REACH="You reach in. There is something in there: a hand, or a collar, or a sleeve. You cannot properly see it.",
        PULL="Pull.",LET_GO="Let go.",OUT="Something comes out past you, into the dark of the street.",STAYS="You let go. It stays where it is.",
        ONCE="Nothing in there comes to your hand now.",GONE="The panel is not where your hand was. Nothing comes.",SHUT_ALREADY="The window is shut. Nobody is there to answer.",STOPPED="The truck does not move on. The collectors stand by the cab. The engine runs.",
        NOTICE="WASTE COLLECTION. Collections on this street now take place at night.",
        NO_ANSWER="Nothing inside the truck answers.",ALL_ON="Every porch light on the street comes on at once.",
        KNOCK="You knock. Upstairs, a light goes off.",KNOCK_NOBODY="You knock. Nobody comes.",KNOCK_FOUR="You knock. From the window upstairs: \"Not you. The bins.\"";
    /** A look at each house's thing put out, number 1 to number 7. */
    public static final String[] LOOKS={
        "The bag is knotted shut. Something in it is soft.",
        "The microwave's door is cracked across. There is a plate still inside.",
        "The carpet is rolled tight and tied with string. It still smells of somebody's house.",
        "The lamp's shade is crooked. The bulb is still in it.",
        "The car seat's straps are still buckled.",
        "A box of plates, each one wrapped in newspaper.",
        "The heater's cord is wound around it. It is still warm."};
    /** What answers each house from inside the truck when the hopper closes, number 1 to number 7. */
    public static final String[] ANSWERS={
        "Inside the truck, somebody coughs.",
        "Behind the second panel, a dog scratches to be let in.",
        "Inside the truck, quietly: \"Is my porch light still on?\"",
        "Inside the truck, a kettle clicks off.",
        "A child's voice, inside the truck: \"Is it morning?\"",
        "Inside the truck, a cat cries at a door.",
        "Inside the truck, somebody says, \"Thank you.\""};
    /** What a reader is left holding from what they pulled out at each house. */
    public static final String[] KEPT={"A slipper","A dog's lead","A slipper","A mug","A child's mitten","A cat's collar","A mug"};

    // ------------------------------------------------------------------------------------------------ the account
    public static final String FAVOR="done_the_favor",LET_OUT="let_something_out",WALKED="walked_away";
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add("It was a dark street with something put out on every porch. A refuse truck was working its way down it.");
        switch(own.getString("Answered")){
            case "yes"->out.add("At number 4 a window opened upstairs, and someone asked me to bring the bins back in after the truck had been. I said I would.");
            case "which"->out.add("At number 4 a window opened upstairs, and someone asked me to bring the bins back in. I asked which ones. Five, six and seven.");
            case "no"->out.add("At number 4 a window opened upstairs, and someone asked me to bring the bins back in. I walked on.");
            default->{if(own.getBoolean("Asked"))out.add("At number 4 a window opened upstairs, and someone asked me to bring the bins back in. I didn't answer before it shut.");
                else if(own.getBoolean("StreetAsked"))out.add("Somebody at number 4 had asked for the bins to be brought back in.");}
        }
        // The round as this reader saw it: only stops they saw end, and the bins left at the curb from number 5 on.
        int rounds=own.getInt("Rounds");
        if((rounds&0b1110000)!=0)out.add("The collectors put each empty bin back by its porch, until number 5. After that they left them at the curb. They still closed every gate with both hands.");
        else if(rounds!=0)out.add("The collectors put each empty bin back by its porch and closed the gate after them, carefully, with both hands, and checked the latch. Every time.");
        int bins=own.getInt("Bins");
        if(bins==1)out.add("I wheeled one bin back up its path.");
        else if(bins>1)out.add("I wheeled "+bins+" bins back up their paths.");
        if(own.getBoolean("Heard"))out.add("Each time the hopper closed, something inside the truck answered the house.");
        if(own.getInt("Opened")>0)out.add("While the collectors were up a path, I opened a panel on the truck. It was dark in there.");
        if(own.getBoolean("Seen"))out.add(own.getInt("Opened")>0?"One of them came back and shut the panel I had left open. He looked at me for a full second.":"One of them came back and shut a panel somebody had left open. He looked at me for a full second.");
        int pulled=own.getInt("Pulled"),lights=own.getInt("Lights");String truck=own.getString("TruckWas");
        switch(own.getString("Outcome")){
            case FAVOR->out.add("The three bins were back. Upstairs at number 4 a light went on, and off again, and I left by the alley.");
            case LET_OUT->{out.add(pulled==1?"I reached in and pulled, and something went out past me into the dark of the street.":"I reached in and pulled "+pulled+" times, and each time something went out past me into the dark of the street.");
                if(lights>0)out.add(lights==1?"A porch light that had gone out came back on.":lights+" porch lights that had gone out came back on.");
                // 0.4.826: the truck and the collectors as this reader left them (NightCollection.truckWas, afterHalt).
                if(truck.equals("working"))out.add("I left by the alley while the truck was still working.");
                else out.add("The truck did not move on after that. The collectors stood by the cab"+switch(own.getInt("SawTurn")){case 2->", and the engine ran. After a while every porch light on the street came on at once, and they both turned around.";
                    case 1->", and the engine ran.";default->", not looking, and the engine ran.";});}
            default->out.add(switch(truck){case "gone"->"I left by the alley after the truck had gone.";case "stopped"->"The truck had stopped, and did not move on. I left by the alley.";default->"I left by the alley while the truck was still working.";});
        }
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.NIGHT_COLLECTION),name,pages(out));
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
