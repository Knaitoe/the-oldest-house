package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): the menu card, what is said in the club, the receipt, the account. */
public final class GoodNightTexts {
    private GoodNightTexts(){}
    /** The door's line in the House: nothing in it says what happens. */
    public static final String HINT="Somebody is having the best night of his life.";
    public static final String DANIEL="Daniel",RUTH="Ruth",BAR="The bartender",GUEST="A guest";

    /** The first paper: the club's card in its frame on the lobby wall. */
    public static ItemStack source(){
        return HouseWriting.book("A card in a frame","The committee",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "SOCIAL CLUB\n\nDance night every Friday, eight till late.\n\nBar closes at eleven.\n\nMembers and guests.\n\nPlease collect your coats from the alcove.")));
    }
    /** The one note: on the back of an old receipt, in the inside pocket of Daniel's jacket. */
    public static final String RECEIPT_TITLE="A receipt";
    public static ItemStack receipt(){
        return HouseWriting.book(RECEIPT_TITLE,DANIEL,List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "Ruth,\n\nBooked us a table for Saturday. Told Martin I wasn't coming in. He can figure it out himself for once."),
            HouseWriting.page(HouseWriting.WritingStyle.PLAIN,"Wear that green dress if you still have it.\n\nI know we haven't been much fun lately. I've been thinking about that.\n\nLove you.\n\nD.")));
    }
    public static final String COAT_NAME="Daniel's jacket";

    // ------------------------------------------------------------------------------------------------ the evening
    /** On the dance floor, early in the evening, heard by anyone near. */
    public static final String[][] FLOOR={{RUTH,"You dance exactly like your father."},{DANIEL,"That's a horrible thing to say to somebody."},{RUTH,"You married me."},
        {DANIEL,"Worst thing I ever did. Do it again tomorrow."}};
    /** Dancing again, when the music has got louder. */
    public static final String[][] GOOD={{DANIEL,"Christ, I feel good."},{RUTH,"You've had enough."},{DANIEL,"No, sweetheart. I mean I feel good. I haven't felt like this since I was nineteen."},
        {RUTH,"Danny, you're squeezing my hand. Stop squeezing my hand."}};
    public static final String HOT="Is it hot in here? It's hot in here.",COUNTING="Eighty, ninety, a pound...",SHORT="He's sixty pence short. The till.",HOW="How did you hear that from over there?",
        CAUGHT="Good catch.",BACK="Don't touch my back. Ruth, please. Something's wrong with my back.",FINE="Ruth. Ruth, I'm fine, I'm...",LOOK="Danny? Danny, look at me.",
        AMBULANCE="Somebody ring an ambulance.",CALM="Easy, Danny. Easy now, son.",CALLS="Danny!",COAT_LINE="Your coat's still here.",DANNY="Danny?",LEAVE_HIM="Leave him be a minute.";
    public static final String WARNING="Something in the room has stopped being a man.";

    /** Daniel, before. */
    public static final String D_HELLO="Come and sit down, come on. We're celebrating.",D_WHAT="What are you celebrating?",D_NOTHING="Nothing. That's the best kind.",
        D_DRINK="Have a drink with us.",D_BOUGHT="Get them whatever they're having. On me.",D_DANCE="Dance?",D_FEET="Not with me, I've got two left feet. Ask Ruth, she's the dancer.",
        D_LEAVE="Leave them to it.",D_SHOVED="Steady on.",D_HOT="Not now, sorry. I'm... it's warm, isn't it.";
    /** Ruth, before. */
    public static final String R_HELLO="Don't mind him. He's had a good week.",R_DANCE="Dance with me?",R_YES="Go on, then. Mind my feet.",R_TURN="After this one, love. Don't go anywhere.",TOO_LATE="Nobody is there to hear it now.",R_LONG="How long have you been married?",
        R_YEARS="Thirty-one years in May. He still can't dance.",R_NIGHT="Goodnight.",R_WATCH="Mind her feet! She bites.",R_WORRY="I don't know what's got into him tonight.";
    /** The bartender. */
    public static final String B_HELLO="Last orders were twenty minutes ago. Go on, then. What'll it be?",B_BITTER="A half of bitter.",B_LEMONADE="A lemonade.",B_NOTHING="Nothing, thanks.",
        B_BACK="Back door's blocked, the delivery's in front of it. Front door's open, love.";
    public static final String BITTER="A half of bitter",LEMONADE="A lemonade";

    // ------------------------------------------------------------------------------------------------ hands
    public static final String CRATE="You drag the crates aside. It is loud.",CRATES_CLEAR="The service door is clear.",PANS="The pans go over with a crash.",
        JACKET="You take the jacket off the back of the chair. There is something in the inside pocket.",JACKET_FLOOR="You pick the jacket up off the floor. There is something in the inside pocket.",
        TURN_TABLE="You turn the table over on its side.",HELP="You get an arm round them.",LET_GO="You let go.",HANDED="Ruth takes the coat. She holds it against her.",
        SEAT="You sit down.",BUSY="Not now.";
    public static final String R_COME="Ruth. Come with me.",B_COME="Can you stand? Lean on me.";

    // ------------------------------------------------------------------------------------------------ the account
    public static final String HELPED="helped",KILLED="killed",SAW="saw_him_go",GOT_OUT="got_out",EARLY="left_early";
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add("It was a social club, late. The bar was closing. A man called Daniel was laughing too loudly and dancing badly with his wife.");
        if(own.getBoolean("Drank"))out.add("I had a drink there.");
        if(own.getBoolean("Danced"))out.add("I danced with Ruth. He watched us and laughed.");
        else if(own.getBoolean("Talked"))out.add("I talked to them. They had been married thirty-one years.");
        if(own.getBoolean("SawChange")){
            out.add("He said he felt good. He said he hadn't felt like that since he was nineteen.");
            out.add("Then he asked her not to touch his back. He laughed while it happened. Nobody turned the lights off. I saw all of it.");
        }
        if(own.getBoolean("SawRampage"))out.add("After that it was not a man in the room. It broke the tables and the speakers, and the music stopped one speaker at a time.");
        if(own.getBoolean("Recognized"))out.add("Once it stopped and looked at someone as if it knew them.");
        if(own.getBoolean("Read"))out.add("There was a receipt in his jacket. He had booked them a table for Saturday.");
        switch(own.getString("Outcome")){
            case HELPED->out.add(own.getBoolean("SavedRuth")&&own.getBoolean("SavedBar")?"I got Ruth out, and the bartender.":own.getBoolean("SavedRuth")?"I got Ruth out.":"I got the bartender out. He could hardly stand.");
            case KILLED->out.add("We killed it. It lay on the dance floor. Ruth sat down on the floor next to it.");
            case SAW->out.add(own.getBoolean("RuthCoat")?"It went through the wall into the woods, and it ran like he had danced. Ruth stood in the hole it left. \"Danny?\" she said. \"Your coat's still here.\"":"It went through the wall into the woods, and it ran like he had danced. I heard the branches breaking for a long time.");
            case EARLY->out.add("I left before the evening was over.");
            default->out.add("I got out.");
        }
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.GOOD_NIGHT_OUT),name,pages(out));
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
