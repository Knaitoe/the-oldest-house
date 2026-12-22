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
    /** December 12: what the guests who stayed cry out when he comes near them. */
    public static final String[] GUEST_CRIES={"Oh God. Oh God.","Somebody help us!","Get away from me!","Please. Please, no."};
    /** What each of the seven guests says before the turn, a line at a time: the two at the next table, the one at the end of the bar,
     *  the couple who dance, the regular, and the man alone. */
    public static final String[][] GUEST_LINES={
        {"We're off in a minute. Lovely evening.","Have you met Danny? Everyone's met Danny tonight."},
        {"Don't let him buy you a Grey Wolf. Actually, do.","He's been like this all night. Good for him."},
        {"Just the one, then home.","Goodnight, love."},
        {"Look at Danny go. He dances like a shopping cart with a bad wheel.","Don't tell him I said so. We're not much better."},
        {"That's the happiest I've seen him in months.","Come on, the song's nearly over."},
        {"Danny's been off work all week. Doesn't look ill to me.","Same again, if he's still buying."},
        {"I'm waiting for someone. They said eight.","No, sit wherever you like. They're not coming."}};
    /** Someone dead: nothing more from them. */
    public static final String NOTHING_TO_SAY="There is nothing to say to them now.";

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
            HouseWriting.page(HouseWriting.WritingStyle.PLAIN,"Wear that dress, the one from our anniversary, if you still have it.\n\nI know we haven't been much fun lately. I've been thinking about that.\n\nLove you.\n\nD.")));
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
    /** December 15: the middle of the evening. The bell behind the bar, and Daniel's toast. */
    public static final String B_BELL="Drink up, everybody! Bar's closing!",D_TOAST="To Ruth! Thirty-one years, and she still puts up with me. And to all of you!";
    /** December 15: a dance with Ruth, as it goes. */
    public static final String DANCE_STEPS="Step, and back, and round. She leads.",R_MID="You're better at this than he is. Don't tell him.",DANCE_TURN="She turns under your arm and laughs.";
    /** December 15: while he changes, and just after, Ruth will not be led away from him. */
    public static final String R_STAYS="She won't leave him.";

    /** Daniel, before. */
    public static final String D_HELLO="Come and sit down, come on. We're celebrating.",D_WHAT="What are you celebrating?",D_NOTHING="Nothing. That's the best kind.",
        D_DRINK="Have a drink with us.",D_BOUGHT="Get them a Grey Wolf. My idea, that one. On me.",D_DANCE="Dance?",D_FEET="Not with me, I've got two left feet. Ask Ruth, she's the dancer.",
        D_LEAVE="Leave them to it.",D_SHOVED="Steady on.",D_HOT="Not now, sorry. I'm... it's warm, isn't it.";
    /** Ruth, before. */
    public static final String R_STILL="You're dancing with me now, love.",
        R_BOOKED="I've promised the next one, love.",R_LATE="I'll check on Danny after this one, love.";
    public static final String R_HELLO="Don't mind him. He's had a good week.",R_DANCE="Dance with me?",R_YES="Go on, then. Mind my feet.",R_TURN="After this one, love. Don't go anywhere.",TOO_LATE="Nobody is there to hear it now.",R_LONG="How long have you been married?",
        R_YEARS="Thirty-one years in May. He still can't dance.",R_NIGHT="Goodnight.",R_WATCH="Mind her feet! She bites.",R_WORRY="I don't know what's got into him tonight.";
    /** The bartender. */
    public static final String B_HELLO="Last orders were twenty minutes ago. Go on, then. What'll it be?",B_BITTER="A half of bitter.",B_LEMONADE="A lemonade.",B_NOTHING="Nothing, thanks.",
        B_BACK="Back door's blocked, the delivery's in front of it. Front door's open, love.",B_CLEAR="Back door's clear now, somebody's shifted the delivery. Front door's open too, love.",
        B_RED="A glass of red.",B_GIN="A gin and tonic.",B_WOLF="A Grey Wolf? What's that?",
        // The owner, December 8: "one on the house, paid for by the beast before he transforms, make at least one wolf-themed cocktail".
        B_WOLF_IS="Daniel's idea. Gin, blackberry, lemon, an egg white shaken through till it froths. He named it. Says it's for a good night.",
        B_TAB="Put your money away. Daniel's got a tab behind the bar for the whole room tonight. One each, he said.",
        B_HAD="You've had yours, love. Daniel's tab runs to one each, and last orders went twenty minutes ago.",
        B_SHAKE="He shakes it hard, longer than you'd think, and strains it into a coupe. It comes out cloudy and dull, like dishwater. Like an old dog.";
    public static final String BITTER="A half of bitter",LEMONADE="A lemonade",RED="A glass of red",GIN="A gin and tonic",GREY_WOLF="A Grey Wolf";
    /** What each drink is, written under its name. */
    public static java.util.List<String> about(String drink){return switch(drink){
        case BITTER->java.util.List.of("Flat and cold enough.");
        case LEMONADE->java.util.List.of("Sweet, from the gun, too much ice.");
        case RED->java.util.List.of("The house red. It has been open since Wednesday.");
        case GIN->java.util.List.of("A slice of lemon going soft in it.");
        case GREY_WOLF->java.util.List.of("Gin, blackberry, lemon, egg white.","The house's own: Daniel named it.","On Daniel's tab.");
        default->java.util.List.of();};}

    // ------------------------------------------------------------------------------------------------ hands
    public static final String CRATE="You drag the crates aside. It is loud.",CRATES_CLEAR="The service door is clear.",PANS="The pans go over with a crash.",
        JACKET="You take the jacket off the back of the chair. There is something in the inside pocket.",JACKET_FLOOR="You pick the jacket up off the floor. There is something in the inside pocket.",
        TURN_TABLE="You turn the table over on its side.",HELP="You get an arm round them.",LET_GO="You let go.",HANDED="Ruth takes the coat. She holds it against her.",
        SEAT="You sit down.",BUSY="Not now.";
    /** 0.4.826: a chair whose owner is only up dancing. */
    public static final String TAKEN="Somebody else's chair.";
    /** December 15: his jacket laid over him, by Ruth or by the reader, and what she says. */
    public static final String HANDED_OVER="Ruth takes the coat. She lays it over him.",LAID="You lay his jacket over him.",R_OVER="He always felt the cold.",BODY="It does not move.";
    /** December 15: what a reader can look at. The bookings by the doors, the chalked menu, the hooks in the alcove, the glasses. */
    public static final String BOOKINGS="The bookings book, open at this week. Friday: the darts club, a table for eight. Saturday, pressed hard in pen: Daniel + Ruth, 8:00, the table by the window.",
        MENU="Chalked on the board: soup of the day, scampi and fries, chicken in a basket. Under it, in capitals: KITCHEN CLOSED.",
        HOOK_COAT="Somebody else's coat. A bus ticket in the pocket. You hang it back up.",HOOK_BARE="Empty hooks. Most people have gone home.",
        GLASSES="Clean glasses, upside down, still warm from the washer.";
    /** December 15: a reader out of its reach, in the lobby or on the lot, cannot hurt it while it hunts. */
    public static final String OUT_OF_REACH="It is out of reach.";
    public static final String R_COME="Ruth. Come with me.",B_COME="Can you stand? Lean on me.";

    // ------------------------------------------------------------------------------------------------ the account
    public static final String HELPED="helped",KILLED="killed",SAW="saw_him_go",GOT_OUT="got_out",EARLY="left_early";
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();boolean late=own.getInt("MetPhase")>=GoodNightOut.TRANSFORM;
        out.add("It was a social club, late. The bar was closing. "+(late?"It had already started when I came in.":"A man called Daniel was laughing too loudly and dancing badly with his wife."));
        if(own.getBoolean("Wolf"))out.add("Daniel bought me a drink. A Grey Wolf, he called it; he had named it himself, and he was proud of it.");
        else if(own.getBoolean("OnDaniel"))out.add("I had a drink there. Daniel paid for it.");
        else if(own.getBoolean("Drank"))out.add("I had a drink there.");
        if(own.getBoolean("Danced"))out.add("I danced with Ruth. He watched us and laughed.");
        else if(own.getBoolean("Talked"))out.add("I talked to them."+(own.getBoolean("Years")?" They had been married thirty-one years.":""));
        if(own.getBoolean("SawChange")){
            if(own.getBoolean("Good"))out.add("He said he felt good. He said he hadn't felt like that since he was nineteen.");
            out.add((own.getBoolean("Back")?"Then he asked her not to touch his back.":late?"There was a man down by the stage, changing.":"Then he changed.")+" He laughed while it happened. Nobody turned the lights off."+(own.getInt("ChangeSeen")==255?" I saw all of it.":""));
        }
        if(own.getBoolean("SawRampage"))out.add((late&&!own.getBoolean("SawChange")?"It was not a man in the room.":"After that it was not a man in the room.")+broke(own));
        if(own.getBoolean("Recognized"))out.add("Once it stopped and looked at someone as if it knew them.");
        if(own.getBoolean("SawReach"))out.add("He came to Ruth slowly and put his hand out to her, and she let him, and then she didn't.");
        if(own.getBoolean("SawGuestDie"))out.add("It killed one of the guests who had hidden. Then it stayed down over them, eating.");
        if(own.getBoolean("SawBarDie"))out.add("It killed the bartender. I saw it.");
        if(own.getBoolean("SawRuthDie"))out.add("It killed Ruth. I saw it.");
        if(own.getBoolean("Read"))out.add("There was a receipt in his jacket. He had booked them a table for Saturday.");
        // 0.4.826: whoever saw it go down says so, whatever their own ending is. Nobody gets Ruth away from him after that, so it comes after
        // getting somebody out, and before anything else.
        String outcome=own.getString("Outcome"),died=own.contains("FellIn")&&!outcome.equals(KILLED)?killed(own):"";boolean helped=outcome.equals(HELPED);
        if(!died.isEmpty()&&!helped)out.add(died);
        switch(outcome){
            case HELPED->out.add(own.getBoolean("SavedRuth")&&own.getBoolean("SavedBar")?"I got Ruth out, and the bartender.":own.getBoolean("SavedRuth")?"I got Ruth out.":"I got the bartender out. He could hardly stand.");
            case KILLED->out.add(killed(own));
            case SAW->out.add(own.getBoolean("RuthCoat")?"It went through the wall into the woods, and it ran like he had danced. Ruth stood in the hole it left. \"Danny?\" she said. \"Your coat's still here.\"":"It went through the wall into the woods, and it ran like he had danced. I heard the branches breaking for a long time.");
            case EARLY->out.add("I left before the evening was over.");
            default->out.add("I got out.");
        }
        if(!died.isEmpty()&&helped)out.add(died);
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.GOOD_NIGHT_OUT),name,pages(out));
    }
    /** 0.4.826: what they saw it break, and the speakers they heard it silence, and no more than that. */
    private static String broke(CompoundTag own){
        int tables=own.getInt("Broke"),speakers=own.getInt("Speakers");if(tables==0&&speakers==0)return "";
        return " It broke "+(tables==0?"":tables==1?"a table":"the tables")+(tables>0&&speakers>0?" and ":"")+(speakers==0?"":speakers==1?"one of the speakers":"the speakers, and the music stopped one speaker at a time")+".";
    }
    /** December 15: who killed it, where it lay, and Ruth beside it only if she lived. */
    static String killed(CompoundTag own){
        String fell=own.getString("FellIn");
        String where=switch(fell){case "floor"->" It lay on the dance floor.";case "bar"->" It lay against the bar.";case "kitchen"->" It lay on the kitchen floor.";
            case "lot"->" It lay outside, by the hole in the wall.";case "room"->" It lay among the tables.";default->" It lay where it fell.";};
        String ruth=!own.getBoolean("RuthLived")?"":fell.equals("lot")?" Ruth sat down on the ground next to it.":" Ruth sat down on the floor next to it.";
        String coat=own.getBoolean("CoatOver")?" His jacket was over him.":"";
        return (!own.getString("Outcome").equals(KILLED)&&!own.getBoolean("Fought")?"Somebody killed it.":own.getBoolean("Together")?"We killed it.":"I killed it.")+where+ruth+coat;
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
