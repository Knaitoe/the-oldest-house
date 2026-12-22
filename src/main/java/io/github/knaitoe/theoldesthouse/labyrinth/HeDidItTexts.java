package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * He Did It (HeDidIt, docs/HE_DID_IT_0_4_819.md): the parents' note, what Bea says, what the house answers, the account. Every line is
 * written; nobody in it has a voice.
 */
public final class HeDidItTexts {
    private HeDidItTexts(){}
    /** The door's line in the House. */
    public static final String HINT="Sitter wanted, one evening. She's no trouble.";

    /** The first paper: the parents' note on the hall table, there from the start. With one sitter it says "you". */
    public static ItemStack source(){return source(false);}
    public static ItemStack source(boolean alone){
        var hand=HouseWriting.WritingStyle.PLAIN;
        return HouseWriting.book("A note on the hall table","Mom and Dad",List.of(
            HouseWriting.page(hand,"Thanks for coming at such short notice.\n\nShe's fed, if she tells you otherwise. Bed by eight. Her bath is upstairs, her blanket is in the chest in the cellar, and the storybook is wherever she left it."),
            HouseWriting.page(hand,"She has been excited all week.\n\n"+(alone?"She says you are bringing a friend.":"She says one of you is bringing a friend."))));
    }

    // ------------------------------------------------------------------------------------------------ Bea
    public static final String ASK_PLACE="Can you lay a place for him? At the end. And nobody sit in his chair.",
        NAG_PLACE="His place isn't laid.",
        MILK="He did it.",
        HIS_CHAIR="He says he doesn't mind. He's sitting on you.",
        HE_DID_IT="He did it.",
        THANKS="Thank you.",
        WONT_LIKE="He won't like that.",
        ANSWER_HOW="(Say yes or no to her in chat, or take her hand. Crouch to refuse.)",
        HIDING="He's hiding. You have to find him. I'll count.",
        HIDING_ALREADY="He's hiding. You have to find him.",
        COUNT_DONE="Ready or not.",
        HIDE_HINT="He likes small places.",
        FOUND="You found him. He's not very good at hiding. Bedtime.",
        NOT_FOUND="You never found him. He won. Bedtime.",
        EVERYONE="Everyone has to come. He wants to say goodnight to everyone.",
        GOODNIGHT="He says goodnight.",
        ONE_AT_A_TIME="He wants to say goodbye. One at a time.",
        HOME_SOON="It's eight. Her parents will be back soon.",
        BATH_TIME="Bath time. You come and sit with me.",
        ALL_DONE="That's everything. Can we do my bath now?";
    /** What she asks for, by request: dessert first, no bath, the landing light, staying up, one more story. */
    public static final String[] ASKS={"Can I have dessert first? Before supper?","I don't need a bath tonight. Do I?","Will you leave the landing light on? He doesn't like the dark.","Can I stay up past eight? Just tonight?","One more story. Please?"};
    /** What a yes gets, by request. */
    public static final String[] GOT={"She eats her dessert first, very slowly.","She looks pleased with herself.","She says he'll be glad.","She says he can stay up too, then.","You read the story again. She mouths the words."};
    /** The chores, in the order they are given out: the bath, the dishes, the blanket, the storybook. */
    public static final String[] CHORE={"Can you run my bath? It's upstairs.","Can you do the dishes? Mom says.","My blanket's in the chest in the cellar. Can you get it?","Can you find my storybook? It's in the living room."};
    /** A sitter's chore, done by somebody else. */
    public static final String[] CHORE_DONE={"The bath is run.","The plates are washed and stacked.","Her blanket is out of the chest.","The storybook has turned up."};
    /** Where she says he is, for a sitter by themselves: always with somebody else. */
    public static String elsewhere(String other,String room){return "He's helping "+other+" in the "+room+".";}
    public static final String NEXT_TO_ME="He's sitting next to me. Look.",
        UPSTAIRS="He's hiding upstairs. I heard him.";
    /** The errands of the evening's third part, by sitter: the bath with her, the blanket back, the plates away, the cushions. */
    public static final String[] ERRAND={"Can you sit with me while I'm in the bath?","Can you put my blanket back in the chest?","Can you put the plates away?","Can you tidy the cushions in the living room?"};
    public static final String[] ERRAND_DONE={"She splashes. Bubbles go over the side.","You put the blanket back in the chest.","You put the plates away.","You plump the cushions and set them straight."};

    // ------------------------------------------------------------------------------------------------ the house
    public static final String LAID="You lay a place at the end of the table: a plate, a cup, a spoon.",
        PLATE_FULL="A full plate. Nobody has touched it.",
        PLATE_HALF="Half of what was on his plate is gone.",
        PLATE_EMPTY="His plate is empty, but for crumbs.",
        HER_PLACE="Her place. Her cup is on its side.",
        TABLE="The kitchen table.",
        CHAIR="A kitchen chair.",
        HIS_CHAIR_SEEN="His chair. Her drawing of him is taped to the back.",
        BATH_RUN="You turn the taps on. The bath starts to fill.",
        BATH_FULL="The bath is full, and warm.",
        BATH_EMPTY="The bath is empty. Somebody has pulled the plug.",
        SINK_DIRTY="Dirty plates in the sink.",
        WASHED="You wash the plates and stack them.",
        TAP_ON="The tap is running.",
        TAP_OFF="You turn the tap off.",
        SINK_CLEAN="The sink is clean.",
        CHEST_SHUT="A blanket chest.",
        CHEST_OPEN="Her blanket is folded inside.",
        TOOK_BLANKET="You take her blanket out of the chest.",
        CHEST_EMPTY="The chest is empty.",
        PUT_BACK="You fold the blanket back into the chest.",
        STILL_THERE="Her blanket is still in the chest. You shut the lid on it.",
        LAUNDRY="The laundry basket.",
        LAUNDRY_TIPPED="Somebody has tipped the laundry out across the landing. You pick it up.",
        SOFA="The sofa.",
        BOOK_UNDER="There is something under the cushion: her storybook.",
        LAMP_ON="You switch the lamp back on.",
        LAMP="A lamp.",
        BULB_ON="You pull the cord. The bulb comes on.",
        BULB="A bare bulb on a cord.",
        BOLTED="It won't open. It's bolted from the other side.",
        UNBOLTED="Something slides back on the other side of the door.",
        FRIDGE="The fridge. Her drawing is stuck on it with a magnet: him, big and round, holding hands with some people.",
        FRIDGE_SCRIBBLED="Her drawing on the fridge. One of the people in it has been scribbled out, hard, in crayon, over and over.",
        WARDROBE_EMPTY="Her clothes. Nobody in it.",
        CUPBOARD_EMPTY="Coats and a vacuum. Nobody under the stairs.",
        NOBODY_HERE="Nobody here.",
        BED="Her bed. The covers have cartoon foxes on them.",
        NOTE_HELD="Nothing on this end of the table yet.",
        NOT_YOURS="A page from her drawing pad, with somebody else's name on it.",
        HELD_OPEN="The door stays open behind you.",
        MOVED="Something you put down is on his chair now.";

    // ------------------------------------------------------------------------------------------------ bedtime
    /** What he has to say about a sitter, from the game's own record of them, kind or unkind. */
    public static String remark(String name,int deaths,String killer,boolean unkind){return remark(name,deaths,killer,deaths,unkind);}
    /** 0.4.826: {@code by} of the deaths were that killer's. "Mostly", and being best at it, are for more than half of them. */
    public static String remark(String name,int deaths,String killer,int by,boolean unkind){
        if(deaths<=0)return unkind?"He says nothing has got "+name+" yet. He says he hasn't been able to.":"He says "+name+" has never died. Not once. He thinks that's clever.";
        String times=deaths==1?"once":deaths+" times";
        if(killer.isEmpty())return unkind?"He says "+name+" has died "+times+". He says it was their own fault.":"He says "+name+" has died "+times+". He says that's all right.";
        boolean most=by*2>deaths;String to="to "+(killer.matches("[aeiou].*")?"an ":"a ")+killer;
        if(unkind)return "He says "+name+" has died "+times+". He says "+(most?"the "+killer+" was best at it.":"it was their own fault.");
        return "He says "+name+" has died "+times+", "+(deaths==1?to:most?"mostly "+to:(by==1?"once ":by+" of them ")+to)+". He says he'd have helped.";
    }

    // ------------------------------------------------------------------------------------------------ the account
    public static final String GAVE_IN="let_her_have_her_way",HELD="kept_to_the_note";
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add("I babysat a little girl called Bea for an evening. Her parents left a note on the hall table.");
        // 0.4.826: a sitter who came in after supper was not at it.
        out.add("She had a friend nobody else could see. "+(own.getInt("Joined")>HeDidIt.SUPPER?"":"She had a place laid for him at supper, and his plate was empty by the end. ")+"Whatever went wrong, she said he did it.");
        if(own.getBoolean("CaughtHer"))out.add("I caught her at it, through a doorway. She looked straight at me and said he did it.");
        int yes=own.getInt("Yes"),no=own.getInt("No");
        if(yes+no>0)out.add("She asked me for things all evening. I said yes "+(yes==1?"once":yes+" times")+" and no "+(no==1?"once":no+" times")+".");
        // 0.4.826: only what was done to them.
        if(own.getInt("Nuisances")>0)out.add("After I said no, things went wrong for me when I was by myself: my work undone"+(own.getBoolean("LightOut")?", the light out":"")+(own.getBoolean("ThingsMoved")?", my things moved":"")+(own.getBoolean("ShutIn")?", the door shut on me":"")+". She was never anywhere near.");
        if(own.getBoolean("Bolted"))out.add("A door bolted behind me, from the other side, while she was nowhere near the door.");
        int seen=own.getInt("Sightings");if(seen>0)out.add("I saw someone in the house"+(seen==1?" once,":seen==2?" twice,":", a few times,")+" when I was alone. I thought it was her.");
        if(own.getBoolean("Looked"))out.add("When we played hide and seek, I found him. Big round head, long arms. He looked like her drawing on the fridge.");
        if(own.getBoolean("LeftLook"))out.add("On my way out, he was sitting in his chair at the kitchen table.");
        out.add(GAVE_IN.equals(own.getString("Outcome"))?"I let her have her way, mostly. She drew me holding his hand.":"I kept to the note, mostly. Bed by eight.");
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.HE_DID_IT),name,pages(out));
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
