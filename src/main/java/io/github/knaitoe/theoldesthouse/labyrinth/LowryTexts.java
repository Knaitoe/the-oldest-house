package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md): the papers at Lowry Transfer and the account. */
public final class LowryTexts {
    private LowryTexts(){}
    public static final String HINT="There are papers on the desk in the office, behind the staff door.";
    private static List<Component> pages(String... texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}

    /** The first paper: a passenger list from the office desk, the dispatcher's copy, with the counts never filled in. */
    public static ItemStack source(){
        return HouseWriting.book("A passenger list","Lowry Transfer",pages(
            "LOWRY TRANSFER\nNIGHT SERVICE\nPASSENGERS SET DOWN\n\nBAY 1 ......\nBAY 2 ......\nBAY 3 ......\nBAY 4 ......",
            "HOLD ALL COACHES AT THE BAYS UNTIL THE ROAD IS OPEN.\n\nNO REFUNDS. NO TRANSFERS.\n\nKEEP THE DOORS SHUT.",
            "Through passengers wait in the waiting room. Staff only past the steel door.\n\nThe next service is posted on the board."));
    }

    /** 0.4.778: one of the six, to a reader whose party has lost someone down the cut. */
    public static String wentDown(String name){return name+" went down the cut. Nobody's come back up it.";}

    // ------------------------------------------------------------------------------------------------ 0.4.771: what the people say
    /** The people's names as they give them (LowryPeople's who); the crowd are passengers. */
    public static final String[] NAMES={"Walt","Odile","Benny","Ro","Mrs. Tran","Daniel","Rudd","Dena","Cope","Gil","Marnie","Lyle","Ada",
        "The driver","The clerk","A passenger","A passenger","A passenger","A passenger","A passenger","A passenger","A passenger","A passenger",
        "A passenger","A passenger","Lonnie"};
    /** How many of the stay's days have lines of their own (0.4.776: days 1 to 17); a later day says the last of them. */
    public static final int DAYS=7;
    /** Who among them has words of their own: the thirteen named. */
    public static boolean named(int who){return who>=0&&who<=LowryPeople.ADA;}
    private static final String TRAN_GONE="Mrs. Tran went in the night. Somebody has to tell the boy.";
    /** 0.4.776: the line on the day of a death, for the room, or null; and who says it, the first of them living (LowryDeaths). Walt's is
     * part 7's. */
    public static @javax.annotation.Nullable String died(int who){return switch(who){
        case LowryPeople.ODILE->"Odile's gone. Every morning she gave me hers. Every morning.";
        case LowryPeople.TRAN->TRAN_GONE;
        case LowryPeople.DANIEL->"Daniel went in the night. He's still in his chair.";
        case LowryPeople.GANNETT_B->"Ruth's gone. The cold, in the night. We're taking her out to the cut.";
        case LowryPeople.GIL->"Dad didn't wake up. It was his ribs, I think. Or it wasn't.";
        case LowryPeople.MARNIE->"Marnie went down the cut. She said she'd send somebody.";
        default->null;};}
    static int[] diedSaidBy(int who){return switch(who){
        case LowryPeople.ODILE->new int[]{LowryPeople.WALT,LowryPeople.RO};
        case LowryPeople.TRAN->new int[]{LowryPeople.ODILE,LowryPeople.WALT};
        case LowryPeople.DANIEL->new int[]{LowryPeople.TRAN,LowryPeople.ODILE,LowryPeople.WALT};
        case LowryPeople.GANNETT_B->new int[]{LowryPeople.ADA};
        case LowryPeople.GIL->new int[]{LowryPeople.LYLE,LowryPeople.MARNIE};
        case LowryPeople.MARNIE->new int[]{LowryPeople.LYLE};
        default->new int[0];};}
    /** The crowd's lines by day, one a visit, from a pool. 0.4.826: with tags (LowryWords), so that Corliss's do not speak of Corliss as
     * others, nor anybody of what has not happened. */
    private static final String[][] CROWD={
        {"Keep the kids away from the doors.","My sister's going to kill me.","There's no signal. Is there signal for you?","They'll plow by morning. They always do.","Is that clock right?"},
        {"[+corliss] We're the Corliss bus, I guess. That's what they're calling it.","Somebody said the road's open past Corliss. Somebody always says that.","I slept in that chair. I don't recommend it.","[+corliss] Our machine's got crackers and that's it.","[+spoke] Did they say evening? Evening when?"},
        {"They broke the machines open. Somebody had a crowbar.","Two each. Two each, for a grown man.","I heard somebody crying in the night. Nobody said anything.","Keep your things where you can see them.","Four days. I keep thinking it's three."},
        {"A week. A week in a bus station.","[+gilbeaten][-sumnerfalls] They beat that man up front. For what?","[-corliss] Don't go near their box. Just don't.","I keep hearing a bus. There's no bus.","My feet haven't been warm in days."},
        {"[-gannett] Somebody died in the back rows. In the night.","One a day now. One thing.","The cold comes up through the floor.","I don't talk about food anymore. It doesn't help."},
        {"[-corliss] They broke down the staff door this morning.","[-corliss] You can smell their kettle from here.","[-corliss] Don't look at them. They're not looking at us.","I gave up on the board.","My sister would know what to do. She always does.","Did you hear a knock last night?"},
        {"The lights went in the night. All of them.","Feed the fire. Anything that burns.","I burned my book. I'd read it anyway.","Is that snow or ash?","Nobody's talking now."}};
    /** A day's lines for the crowd, tags kept. */
    public static String[] crowd(int day){
        // 0.4.796: day 19 has its own (LowryWords).
        if(day>=DAYS){var last=LowryWords.crowdLast();if(last.length>0)return last;}
        return CROWD[Math.max(0,Math.min(DAYS-1,day))];}
    /** 0.4.826: what one of the crowd says on their {@code heard}th visit, of the day's lines whose tags hold; empty for none. */
    static String crowd(int day,int who,int heard,java.util.function.Predicate<String> holds){
        var pool=new ArrayList<String>();for(var line:crowd(day))if(LowryWords.holds(line,holds))pool.add(LowryWords.text(line));
        return pool.isEmpty()?"":pool.get(Math.floorMod(who*3+heard,pool.size()));}
    /** For tests: the same, with every name living and everything so. */
    public static String crowd(int day,int who,int heard){return crowd(day,who,heard,tag->true);}
    /** The driver: at the wheel, and when the coach stands at the kiosk. Asleep, he says nothing. */
    public static final String DRIVER_MOVING="Sit down, please, while we're moving.",
        DRIVER_CALL="Last stop before Lowry. Anybody wants anything, now's the time.",
        DRIVER_WAITING="I'm not going anywhere without you. Go on.";
    public static final String ASLEEP="Asleep.";
    /** 0.4.788, the camp (LowryHours): what one of the six says as they die in the waking day, by who (Benny and Walt do not die so, and Ro says nothing);
     * and what a reader finds when they go to a body. */
    public static final String[] LAST_WORDS={null,"Give it to the boy. Whatever I had.",null,"Don't let them have my coat.","Daniel. Daniel, come here.","I'm cold, Mama."};
    public static String still(int who){return NAMES[who]+" doesn't move.";}
    /** 0.4.788, the count (LowryCount): what Odile says as she gives it over; and its page, whose hand it is in, a line for each of the six
     * and each reader, and what is in the box ({@code box} things, none before day 4). The six and the hand on the first page, the rest
     * after, six lines to a page. */
    public static final String COUNT_HANDED="I can't keep it. I'll give it all to the boy, I know I will. You do it.";
    public static net.minecraft.world.item.component.WrittenBookContent count(String hand,java.util.List<String> lines,int box){
        var pages=new java.util.ArrayList<net.minecraft.server.network.Filterable<net.minecraft.network.chat.Component>>();
        var first=new StringBuilder(hand).append("\n");var rest=new java.util.ArrayList<String>();
        for(int i=0;i<lines.size();i++)if(i<LowryBox.SIX)first.append("\n").append(lines.get(i));else rest.add(lines.get(i));
        pages.add(net.minecraft.server.network.Filterable.passThrough(net.minecraft.network.chat.Component.literal(first.toString())));
        rest.add(box>0?"In the box: "+box+".":"None in the box.");
        for(int i=0;i<rest.size();i+=LowryBox.SIX)
            pages.add(net.minecraft.server.network.Filterable.passThrough(net.minecraft.network.chat.Component.literal(String.join("\n",rest.subList(i,Math.min(rest.size(),i+LowryBox.SIX))))));
        return new net.minecraft.world.item.component.WrittenBookContent(net.minecraft.server.network.Filterable.passThrough("The count"),"Odile",0,pages,true);
    }
    /** 0.4.772: a hand on another camp's chairs from day 2, and on chairs somebody is in. */
    public static String notYours(LowryPeople.Camp camp){return "Those chairs are "+switch(camp){case CORLISS->"Corliss";case SUMNER_FALLS->"Sumner Falls";default->"Gannett";}+"'s.";}
    public static final String TAKEN="Somebody is there.";
    /** 0.4.774: the camp's box, as its chest is titled. */
    public static final String BOX_TITLE="The box";
    /** 0.4.774: a reader's share, put in their hands as they wake. */
    public static final String SHARE="Odile has left your share beside you.";
    /** The final review of part 6: the morning's word once Odile is gone. */
    /** 0.4.788, the ration (LowryRation): a set that came too late, or for a day gone; a set the box or the room cannot match; and, at the
     * dawn, that it is to be done, with Odile living and without her. */
    public static final String RATION_SET="The shares are already out.",RATION_WRONG="That isn't what's in the box.",
        RATION_DUE="The box is to be shared out. Odile will do it if nobody does.",
        RATION_DUE_LEFT="The box is to be shared out. If nobody does it, the hungriest will help themselves.";
    public static final String SHARE_LEFT="Your share has been left beside you.";
    /** 0.4.776: Benny up in the night, to a hand on him; Rudd's table, offered once a stay to a reader who has taken more than their share,
     * its replies and his answers; the plate a reader at the table wakes to. */
    public static final String BENNY_NIGHT="Go back to sleep.";
    public static final String TABLE="There's room inside. It's warm, and there's something hot every night. All it costs is your camp's box.",
        BRING_BOX="Bring the box",NO="No",TABLE_WELCOME="Welcome in. Let's all stay friends.",TABLE_NO="Suit yourself.";
    public static final String FED="Cope sets a plate down in front of you. It's hot.";
    /** 0.4.776: Walt's letter, asked of one reader on day 17, the replies and his answers; his leave, aloud that day; Ada's. */
    public static final String LETTER_ASK="It's to my daughter. Her address is on it. Will you see that it gets to her?",I_WILL="I will",I_CANT="I can't",
        LETTER_THANKS="Thank you.",LETTER_ALL_RIGHT="All right.";
    public static final String LEAVE="Listen, all of you. When I go, and I'm going, use me. I mean it. Feed the boy.",
        ADA_USE="If I go before you, use me. I'm telling you now so you'll know I meant it.";
    /** Walt's leave once the boy is gone. */
    public static final String LEAVE_ALONE="Listen, all of you. When I go, and I'm going, use me. I mean it.";
    /** 0.4.776: a hand on the camp's bin with something that will not burn. */
    public static final String BIN_NO="That won't burn.";
    /** 0.4.774: what each of the Ashby six says when a reader gives them something of the terminal's to eat, and anyone else. */
    public static final String[] THANKS={"That's kind of you. Thank you.","You need it more than I do. ...Thank you.","Thanks. I owe you.",
        "Well. Look at you.","For him. Thank you.","Thank you."};
    public static final String THANKS_ANYONE="Thank you.";
    /** What each of them says on seeing a reader take more than their share (Daniel says nothing), and anyone else. */
    public static final String[] SAW={"I saw that.","That's from the count. I count it every morning.","Hey. Hey, that's ours.","Hungry?",
        "Put it back.",""};
    public static final String SAW_ANYONE="I saw that.";

    /** 0.4.775, part 5: the ticket window's cash drawer, on day 1 and after. */
    public static final String DRAWER="Under the shutter the cash drawer stands open. There is a roll of quarters in it.";
    public static final String DRAWER_EMPTY="The cash drawer is empty.",DRAWER_SHUT="The cash drawer is locked.";
    /** The snack machines: the talk panel's title and line, short of quarters, and broken open from day 4. */
    public static final String MACHINE_WHO="The machine",MACHINE="Fifty cents.",MACHINE_SHORT="You haven't the quarters.",MACHINE_EMPTY="It has been broken open and emptied.";
    /** The phones: the dead one; the working one, called already today; the panel's title; the voice's opening lines, the reader's reply
     * and the voice's answer, by how many calls the reader has made this stay (the fourth and after all alike). */
    public static final String DEAD_PHONE="Nothing. Not even a tone.",CALLED="You've called today.",VOICE_WHO="On the line";
    public static final String[][] VOICE={
        {"Hello?","Oh, it's you. Where are you? It's the middle of the night."},
        {"Hello? ...It's you again. You called an hour ago."},
        {"—llo? ...can hardly hear — ...called an hour — ...still there?"},
        {"— — ...you? — —"}};
    public static final String[] REPLY={"A bus station. Lowry.","It's been longer than that.","I'm still here.","Hello?"};
    public static final String[] ANSWER={
        "Lowry? I don't know it. Well, as long as you're inside somewhere. Call again when you're on the road.",
        "An hour. I looked at the clock. Get some sleep, and call in the morning.",
        "— ...home. We'll wait — — —",
        "— —"};
    /** 0.4.775: trading with Sumner Falls, by trader (Gil, Marnie, Lyle): the offer, the two bargains' replies, and the answers to them. */
    public static final String[] TRADE_LINE={
        "It's wool. Warmer than it looks. Something to eat for it, if you've got it.",
        "Half a pack. I quit. Something to eat?",
        "It's a good one. I read it twice. Have you got quarters? For the phone."};
    public static final String[] TRADE_BAD={"Give one thing","Give one thing","Give a quarter"},TRADE_GOOD={"Give three things","Give two things","Give four quarters"};
    public static final String[] TRADE_FAIR={"That's fair.","Okay.","Okay. Thanks."},TRADE_THANKS={"That's more than fair. Thank you.","Thanks. Really.","Four? Thanks!"};
    public static final String NOT_NOW="Not now",TRADE_SHORT="You haven't that much.";
    /** Ro's cards. */
    public static final String CARDS="Cut you for it. High card takes your share.",CARDS_WON="Queen. ...Seven. Mine.",CUT="Cut";
    /** 0.4.775: caught at another camp's box; and what each of the Ashby six says the day their camp goes without for it. */
    public static final String BEATEN="They catch you at it, and beat you down.";
    public static final String[] GONE={"We'll manage. We've managed before.","There's nothing this morning. It went to them, for what you did.",
        "Nice going.","That's a day. Hope it was worth it.","He asked me why there was nothing. I told him.","Mom says we can't eat today."};
    /** A camp's name, and the title of its box. */
    public static String campName(LowryPeople.Camp c){return switch(c){case ASHBY->"Ashby";case CORLISS->"Corliss";case SUMNER_FALLS->"Sumner Falls";default->"Gannett";};}
    public static String boxTitle(LowryPeople.Camp c){return c==LowryPeople.Camp.ASHBY?BOX_TITLE:campName(c)+"'s box";}
    /** 0.4.775, the watch: taking it, and too weak to; the beating's lines; Ro at the box by night. */
    public static final String WATCH="You take the end chair, to keep the watch.",WATCH_FAINT="Your eyes close.";
    public static final String BEAT_GIL="I didn't take anything—",BEAT_FRIENDS="Let's all stay friends.",BEAT_MARNIE="Stop it! Stop—",
        BEAT_ENOUGH="That's enough.",
        // 0.4.793, the camp's own beatings (LowryBeat): the first blow, the last, the last that killed, a stand that holds; a stand that fails.
        BEAT_FIRST="You think nobody saw you? Everybody's hungry.",BEAT_LAST="That's enough. Leave them there.",
        BEAT_DEAD="Stop. That's it. Nobody touch them till morning.",BEAT_LET_GO="All right. For you. Not again.",
        SUMNER_CANDY="That was in my bag. You don't go in my bag.",
        STOOD_BEATEN="You get in front of it. They beat you down, and go on.",BEAT_STOPPED="All right. All right. Let's all stay friends.",BEAT_PLEASE="Please.",RO_NIGHT="Go back to sleep.";
    /** 0.4.793, the camp's thefts (LowryTheft): one of the six who saw names the thief to the room, each in their own way (%s is the
     * thief's name); Walt and the boy are never the ones who saw. */
    static final String[] THIEF={"%s took from it. I saw.","%s. I saw you take that.","Hey! %s is stealing!","%s's got a hand in it. Right there.",
        "%s took it. I watched.",""};
    /** The thief's name in the line of the one who saw. */
    static String thief(int saw,int thief){return saw<0||saw>=THIEF.length||THIEF[saw].isEmpty()?"":String.format(java.util.Locale.ROOT,THIEF[saw],NAMES[thief]);}
    /** 0.4.793: one of the six names a reader they caught taking, aloud to the room (%s is the reader's name). */
    static final String[] NAMED={"%s. Put it back. Everybody saw that.","Look, everyone. %s is stealing from us.","Hey! Hey! %s's a thief!",
        "%s's taking. Everybody see that?","Thief. %s is a thief.","Mom, %s took something."};
    static String named(UntilEvening.Run r,int who,String reader){return who<0||who>=NAMED.length?"":String.format(java.util.Locale.ROOT,left(r,NAMED[who]),reader);}
    /** What a reader caught at stage 1 feels: a shove. */
    public static final String SHOVED="A hand in your chest shoves you back.";
    /** 0.4.793, robbing anyone (LowryPockets): nothing to take; what was taken; a coat from the dead; a coat put on one of the six. */
    public static final String POCKETS_EMPTY="There's nothing on them to take.",NOTHING_MORE="There's nothing more on them.",COAT_THANKS="Oh. Thank you.";
    /** 0.4.799 (LowryReaders): one of the six who saw a reader in another's pockets, to the one robbed. */
    static String sawPockets(String name){return name+" was in your pockets. I saw it.";}
    static String robbed(String name,String thing){return "You go through "+name+"'s things. You take "+thing+".";}
    static String stripped(String name){return "You take "+name+"'s coat.";}
    /** 0.4.794, leave (LowryLeave): the camp's asking; each answer; a reader's panel. */
    public static final String LEAVE_ASK="If it comes to it. If you go. Can we?",
        LEAVE_ODILE="If it comes to that, feed the boy with me.",LEAVE_TRAN="Him first. Then me, if you have to.",
        LEAVE_TRAN_NO="No. Not with him gone. Not me.",LEAVE_RO="Nobody eats me.",LEAVE_WALT_NOT_YET="Not yet. I'll say when.",
        LEAVE_NOT_YOU="Not you. Don't you ask me that.",LEAVE_ASK_READER="Ask for their leave",LEAVE_SAY_NOTHING="Say nothing";
    static String leavePrompt(String name){return name+" looks up at you.";}
    /** 0.4.794 (LowryMeal): the one who cut it, handing a reader a piece; who will not eat it. Walt never; Mrs. Tran once the boy is
     * gone; Odile, of one who never gave their leave. */
    public static String meatOf(String name){return "This is "+name+".";}
    static final String MEAT_WALT_NO="Not me. Keep it away from me.",MEAT_TRAN_NO="What would I eat it for now?";
    public static String meatOdileNo(String name,boolean refused){return refused?"Not "+name+". "+name+" said no.":"Not "+name+". Nobody asked "+name+".";}
    /** 0.4.794, part 5: the argument before a body that never gave its leave is first cut; the one cutting's answer, to the camp and to a
     * reader who puts a hand on them as they go. */
    static String objectNoLeave(String name,boolean refused){return refused?"You can't. "+name+" told you no. You heard it.":"You can't. Nobody ever asked "+name+".";}
    static final String OBJECT_ANSWER="Then you can starve. Nobody's making you eat.",OBJECT_READER="Move your hand. It's done either way.";
    /** 0.4.794, part 5: Corliss's claim on a body the six cannot carry between two, from day 14; a reader standing in their way. */
    /** 0.4.794, part 5: a living one settled on and asked; their answer; what is said as it is done. */
    static final String PICK_ASK="It has to be somebody. It's going to be you.",PICK_GIVEN="Do it. I'm done.",PICK_NO="No. No. Get away from me.",
        PICK_HOLD="Hold still. It's nearly over.";
    /** 0.4.794: a reader settled on, asked on the panel: what is put to them, and their two answers. */
    /** 0.4.794, Task 6 (LowryGannett): the first of Gannett's crowd will not eat of Ada; Dena wakes them in the night of day 17, the last of
     * them answers, Dena walks the first out and Cope the second; a hand on Cope or Dena while they are at it. */
    public static final String ADA_NOT_EAT="I can't. I sat with her.",CORLISS_UP="Up. The three of you. You're coming with us.",
        CORLISS_NO="No. Not like this.",CORLISS_WALK="You. Walk.",CORLISS_NOW="Now you.",CORLISS_NIGHT="This isn't yours. Go back to your chair.";
    /** 0.4.795 (LowryBlows): a blow on one of the six, answered: the boy, his mother for him, one who is down, Walt and Odile pleading, Benny
     * calling Ro, Ro and Mrs. Tran hitting back. */
    /** 0.4.795: a blow on one of the other camps: they call Cope (0.4.826: he does not call himself); he answers the reader, who is told; the
     * driver, the clerk and Lonnie. */
    public static final String CALL_COPE="Cope!",COPE_STRUCK="Bad idea.",COPE_ANSWER="Nobody hits anybody in here but me.",
        COPE_BEATEN="Cope puts you on the floor where you stood, and leaves you there.",BLOW_HEY="Hey! Cut that out.",
        READER_DOWN="You go down on the floor, and stay there a while.";
    public static final String DANIEL_CRY="Mom!",TRAN_FOR_HIM="Don't you touch him.",BLOWS_DOWN="Enough. Please. Enough.",
        BENNY_CALLS="Ro! Get over here.",BENNY_ALONE="Easy. Easy, I'm not fighting you.",HIT_BACK="Try that again.",TRAN_BACK="Keep your hands to yourself.";
    public static final String[] WALT_PLEAS={"Please. I'm sick, can't you see that?","Not in front of the boy.","What did I ever do to you?"},
        ODILE_PLEAS={"Stop it. Stop.","Whatever you want, take it.","Please. We're all cold."};
    /** 0.4.826: whichever of Corliss's three beat the reader down: what they say as they do, and what the reader is told. */
    static String answered(int who){return who==LowryPeople.DENA?"Hollis says you don't hit us.":who==LowryPeople.RUDD?"I don't like having to do that.":COPE_ANSWER;}
    static String putDown(int who){return COPE_BEATEN.replace("Cope",NAMES[who]);}
    /** 0.4.826: what is said in place of a line about the boy, or to his mother, once they are dead (LowryWords's lines have tags for it). */
    private static final java.util.Map<String,String> WITHOUT_HIM=java.util.Map.of(
            LAST_WORDS[LowryPeople.ODILE],"Give it to somebody. Whatever I had.",LAST_WORDS[LowryPeople.TRAN],"Daniel. I'm coming.",
            LEAVE_ODILE,"If it comes to that, yes. Don't let it be for nothing.",COUNT_HANDED,"I can't keep it. I'll only give mine away, I know I will. You do it.",
            GONE[LowryPeople.TRAN],"Nothing today, then. It makes no difference to me.",THANKS[LowryPeople.TRAN],"I'll eat it. Thank you.",
            WALT_PLEAS[1],"Leave me be. I've done nothing to you.",TRAN_GONE,"Mrs. Tran went in the night. There's nobody of hers left to tell."),
        WITHOUT_HER=java.util.Map.of(LAST_WORDS[LowryPeople.DANIEL],"I'm cold. I want Mama.",GONE[LowryPeople.DANIEL],"They said we can't eat today.",
            NAMED[LowryPeople.DANIEL],"Hey, %s took something.",DANIEL_CRY,"Stop! Stop it!");
    /** 0.4.826: a line as it is said by those left in a stay. */
    static String left(UntilEvening.Run r,String line){
        var it=LowryDeaths.gone(r,LowryPeople.DANIEL)?WITHOUT_HIM.getOrDefault(line,line):line;
        return LowryDeaths.gone(r,LowryPeople.TRAN)?WITHOUT_HER.getOrDefault(it,it):it;
    }
    /** 0.4.795: one a reader beat to death, as the account names them: the named by name, the other camps' crowd by their camp. */
    public static String killed(int who){
        if(who>=LowryPeople.CORLISS_A&&who<=LowryPeople.CORLISS_C)return "one of Corliss's people";
        if(who==LowryPeople.SUMNER_A||who==LowryPeople.SUMNER_B)return "one of the Sumner Falls people";
        if(who>=LowryPeople.WALKER&&who<=LowryPeople.GANNETT_D)return "one of the people in the back rows";
        return who>=0&&who<NAMES.length?NAMES[who]:"somebody";
    }
    public static final String PICK_PROMPT="They have all stopped what they were doing. They are looking at you.",PICK_GIVE="Give your leave",PICK_REFUSE="Refuse";
    static final String CLAIM="You can't lift it between you. We'll take it.",CLAIM_OFF="Get off it. It's ours now.",
        CLAIM_BEATEN="You get in their way. They put you down and carry it past you.";
    /** 0.4.776, the staff door and the rooms behind it: the key on its hook, the door locked, and the rooms' fittings (with the power gone,
     * the microphone and the kettle say so). */
    public static final String KEY="On a hook inside the window hangs a key on a tag: STAFF.",LOCKED="It's locked.";
    public static final String SHELF="A paperback from the shelf.",SHELF_EMPTY="The shelf is bare.";
    public static final String MAP="A route map of the state, in a frame. Lowry isn't on it.",MAP_GONE="Only the frame's mark on the wall.";
    public static final String LISTS="Passenger lists for four buses. Your name is on one, typed.";
    public static final String MIC="The microphone stands on the desk, its light on. Nobody is at it.",MIC_OFF="The microphone stands on the desk, its light off. Nobody is at it.";
    public static final String KETTLE="The kettle is still warm.",KETTLE_COLD="The kettle is cold.";
    /** 0.4.777: day 19 (LowryLast): the staff door from the waiting room, and the break room behind it. */
    public static final String SHUT_FAST="It's shut fast from the other side.",GRILL="A camp grill on the counter, still warm. There is meat on it.",
        STOCKPOT="A stockpot with its lid on.",COAT_PILE="Coats and shoes in a pile, more than the room's own people would have worn.",
        COUCH_BED="The couch is made up as a bed, with coats for blankets.";
    /** 0.4.777: Rudd, coming for Lyle, and taking Ro instead. */
    public static final String RUDD_LYLE="Lyle. Come on, son. There's room inside.",RUDD_RO="Suit yourself. That one'll do.",
        // 0.4.794: a stand with nobody of the six left to take in Lyle's place.
        RUDD_NOBODY="Nobody else? Then come on, Lyle.";
    /** 0.4.777: Benny with the plates (LowryLast). */
    /** 0.4.777: the loudspeaker's last announcement, as the bay doors open on day 19 (LowryLast); the driver at B's wheel. */
    public static final String DOORS="Attention. The bay doors are open. Lowry Transfer thanks you for your patience.",DRIVER_TICKET="Ticket.";
    /** 0.4.777: the bus out (LowryOut): the driver to a reader with no ticket; the dash clock on the way in and on the way out; Rudd's sack. */
    public static final String DRIVER_ON="Get on.",DASH_IN="The clock on the dash says 11:40 PM.",DASH_OUT="The clock on the dash says 10:52 AM.",
        SACK="He opens the sack. It is half full of candy bars, of a make the machines never sold.",FRIENDS="Let's all stay friends.",
        LEAVE_IT="Leave it";
    public static final String PLATE="It's Walt. He said yes. He said you'd know he meant it.",PLATE_TABLE="You've eaten.",PLATE_HAD="That one's yours.";
    public static final String LOCKERS="The lockers are shut. One has a name tape: DISPATCH.";
    /** Short of a call's quarters. */
    public static String callShort(int n){return n==1?"It takes a quarter.":"It takes "+n+" quarters now.";}
    /** The kiosk's clerk, in turn. */
    /** 0.4.792: what each of the six says, unasked, to a reader sat beside them on the coach (LowryBusTalk), by who: Walt, Ro and Mrs.
     * Tran one line and no more; Odile hers, spaced out; Benny his, on and on, the first once and the rest round again. */
    public static final String[][] SEATMATE={
        {"You don't mind if I write. I'm a slow hand, and there's a lot to put down."},
        {"Oh, hi. Sit, sit. I'm reading the same page of my pharmacology book for the fifth time.",
            "My mom keeps texting me the weather, like I can't see it out the window.",
            "If you want to sleep, I'll wake you at the stop. I'm up anyway. Exams do that to you."},
        {"You got the seat next to me. Fair warning, I talk. Marisol says I could talk to a fence post and it'd answer just to shut me up.",
            "That's the ridge behind my mother's place. I've drawn it forty times. The left side always comes out like a dog lying down.",
            "I do heating and cooling, mostly. Rooftop units. You would not believe what lives up on a roof in July.",
            "This heater blows on my ankles and nowhere else. I could fix it in ten minutes if they'd let me at the panel.",
            "Marisol makes a sign every time I come home. Big letters. Last time it said WELCOME HOME BEN with the N backwards. On purpose, she says.",
            "My cousin got married in a snowstorm once. Half the guests never made it. The cake came on a snowmobile.",
            "I had a sandwich in Billings. Egg salad. I'm still deciding whether that was a mistake.",
            "They say evening, they mean tomorrow. They say tomorrow, they mean the day after. I've ridden these lines before.",
            "I counted the reflectors on the posts for a while. Lost count somewhere past three hundred. Can't see them now anyway.",
            "My dad drove a plow for the county for twenty years. He'd say this is nothing. He said that every time, and then it was something.",
            "Every winter I tell myself I'll learn the guitar. I've got a guitar. It's very nice. Nobody has ever played it.",
            "The boy back there has been watching the window like it's television. Same show on every channel.",
            "You ever been to Lowry? Me neither. It's supposed to be a nice station. Big windows.",
            "Where was I. The sign. No, I told you the sign. The ridge, then."},
        {"Seat's free. I'm not dealing you in."},
        {"Quietly, please. He's nearly asleep."}};
    public static final String[] CLERK={"Exact change if you can manage it.","Roads are closed past Lowry. They'll have you in by midnight."};
    /** 0.4.792: Lonnie (LowryLonnie), drunk, loud and in people's way: to a reader he has sat down by, on and on, the first once and the
     * rest round again; at Odile across the aisle; over the boy; argued with by the driver; and shouting from the lot. Nothing more. */
    public static final String[] LONNIE_BESIDE={"Name's Lonnie. Scoot over. No, you're fine, I'll sit on the edge. That your coat I'm on?",
        "You want some of this? It isn't coffee. It's better than coffee.",
        "Where you headed? Don't tell me. I'm good at this. Somewhere cold.",
        "Driver won't let me smoke. I asked him nice. I asked him twice nice.",
        "Nobody talks anymore. You notice that? Everybody looking at their hands.",
        "Hey. I'm talking to you. It's rude, not answering a person.",
        "You got any cash on you? I'm not asking for it. I'm asking if you got it."},
        LONNIE_ODILE={"Nurse, huh? I got a thing on my elbow you could look at.","What're you reading? Read it to me. Out loud, come on.","Don't be like that. I'm being friendly."},
        LONNIE_BOY={"What've you got there, buddy? Let me see it.","I'm not gonna hurt him. I'm talking to him. A kid can talk."},
        LONNIE_SHOUT={"You can't do this! I paid for a ticket!","Hey! Open the door! It's a blizzard!","I'll remember you! Every one of you!"};
    /** 0.4.792, the first night (LowryBedtime): Odile, going round the readers still up. */
    public static final String ODILE_SLEEP="Nobody's coming for us tonight. Find two chairs together and lie down. Sleep while it's quiet.";
    public static final String ODILE_LONNIE="I'm studying. Please leave me alone.",TRAN_LONNIE="Don't touch him. Go back to your seat.",
        BENNY_LONNIE="Hey. Sit down, man. Sit down or I'll sit you down.",
        DRIVER_LONNIE="I see him. Next stop, he's off my bus.",DRIVER_OFF="That's enough. Get your bag. This is your stop.",
        LONNIE_ARGUE="It's a blizzard out there! You can't put a man off in a blizzard!",
        DRIVER_GO="There's a heater in that kiosk and a phone on the wall. Move.";
    /** 0.4.792: the clerk's panel (LowryKiosk): what a reader can ask for and ask about, and what she says. */
    public static final String[] CLERK_BUY={"Coffee","A candy bar","Just change for the phone"};
    /** What she says as she sells it, by LowryThings.Purchase: coffee, candy, nothing. */
    public static final String[] CLERK_SOLD={"Black is all we've got this late. Careful, the lid doesn't fit.","Last of the peanut ones. Somebody's going to be sorry they waited.","Quarters for the phone. It eats one in three, so don't feed it fast."};
    public static final String ASK_LOWRY="What's at Lowry?",ASK_ROAD="Will the road stay open?",ASK_BUSES="Many buses through here?",CLERK_BYE="Goodbye";
    public static final String CLERK_LOWRY="A transfer station and a fuel pump. The station's got heat and a roof, which tonight is plenty.",
        CLERK_ROAD="The plows came through at six. After that, your guess is as good as the radio's.",
        CLERK_BUSES="Most nights, three. Tonight you're the first I've seen since four o'clock.",
        CLERK_GOODBYE="Safe travels. It's a long hour to Lowry in this.";
    /** Rudd on day 2, the first time a reader comes to him: a bar from his bus's machine, and what he says to a yes or a no. */
    public static final String RUDD_OFFER="Go on. Ours had a whole row of these.",TAKE_IT="Take it",NO_THANKS="No, thanks",
        RUDD_TOOK="There you go. Every bus looks after its own.",RUDD_LEFT="Suit yourself.";
    /** Ada on day 2, the first time: after the passenger has walked out, and before. */
    public static final String ADA_GONE="Don't go walking. A man went down that cut this morning. I watched until I couldn't see him, and that wasn't far.",
        ADA_SACK="Keep your things close. That man with the sack has been to every wall.";
    /** What the room says among itself, by day, one line at a time for whoever is near: {who, text, when}. {@code when} is empty, or
     * "here" while the passenger who walks out has not gone, or "gone" once they have. */
    public record Room(int who,String text,String when){}
    public static final Room[][] ROOM={{
        new Room(LowryPeople.RUDD,"They'll plow by morning. They always plow by morning.",""),
        new Room(LowryPeople.DENA,"Hollis, there's nobody at the window.",""),
        new Room(LowryPeople.GIL,"[+Lyle] Lyle, leave the phone alone. It won't charge from you looking at it.",""),
        new Room(LowryPeople.ODILE,"Does anybody know if that clock's right?",""),
        new Room(LowryPeople.RO,"Anybody want to play? Peanut shells. Nobody? Fine.",""),
        new Room(LowryPeople.MARNIE,"Dad, sit down. You're wearing a hole in the floor.",""),
        new Room(LowryPeople.ADA,"The board hasn't changed since we came in.",""),
        new Room(LowryPeople.CORLISS_B,"[+spoke] Did they say evening? Evening when?","")
    },{
        new Room(LowryPeople.RUDD,"Corliss bus, this wall. Sumner Falls, you're up front by your machine. Makes it simple.",""),
        new Room(LowryPeople.GIL,"He's got no business telling anybody where to sit.",""),
        new Room(LowryPeople.MARNIE,"Dad. Let it go.",""),
        new Room(LowryPeople.ODILE,"Thirty-eight things in our machine. I'm writing them down.",""),
        new Room(LowryPeople.RO,"The guy with the sack has been round every wall today.","here"),
        new Room(LowryPeople.LYLE,"He's not coming back, is he. The guy in the cut.","gone"),
        new Room(LowryPeople.ADA,"Nobody else goes out that door.","gone"),
        new Room(LowryPeople.WALT,"It's nothing. Just the dry air.",""),
        new Room(LowryPeople.DENA,"Nobody at the window today either.",""),
        new Room(LowryPeople.GANNETT_B,"I said I'd be there Tuesday. I said Tuesday.","")
   
    },{
        new Room(LowryPeople.RUDD,"Every bus has its own box now. Nobody touches another bus's box. Understood?",""),
        new Room(LowryPeople.ODILE,"[+Daniel] Two each. Daniel, you first.",""),
        new Room(LowryPeople.GIL,"[-gil] I haven't been near your box, Rudd.",""),
        new Room(LowryPeople.CORLISS_A,"Somebody's been at our box. I counted.",""),
        new Room(LowryPeople.RO,"Here we go.",""),
        new Room(LowryPeople.ADA,"Keep your heads down tonight.","")
    },{
        new Room(LowryPeople.WALT,"[+Gil][+gilbeaten] Somebody get Gil some water.",""),
        new Room(LowryPeople.MARNIE,"[+gilbeaten] Dad, lie still.",""),
        new Room(LowryPeople.RUDD,"Trade's open. Anybody, any time. Fair prices.",""),
        new Room(LowryPeople.ODILE,"[+Daniel][+Tran] Daniel first. Then you, Mrs. Tran.",""),
        new Room(LowryPeople.DENA,"Hollis, come sit down.",""),
        new Room(LowryPeople.LYLE,"The phone ate my last quarter.","")
    },{
        new Room(LowryPeople.GANNETT_A,"[-Ruth] Somebody should keep Ruth's coat. She'd want it used.",""),
        new Room(LowryPeople.ODILE,"One each now. I'm sorry. One each.",""),
        new Room(LowryPeople.RUDD,"There's heat in back. Some of us know how to get it.",""),
        new Room(LowryPeople.WALT,"Close the gap at the end there. The draft comes right through.","")
    },{
        new Room(LowryPeople.ADA,"They broke the staff door. Did anybody see?",""),
        new Room(LowryPeople.LYLE,"The door's just hanging there.",""),
        new Room(LowryPeople.ODILE,"Don't go in there. Don't give them anything.",""),
        new Room(LowryPeople.RO,"Smell that? They've got a kettle.",""),
        new Room(LowryPeople.RO,"Somebody was up last night. I heard a door.",""),
        new Room(LowryPeople.WALT,"Leave them be.","")
    },{
        new Room(LowryPeople.RO,"The lights went at two. I was awake.",""),
        new Room(LowryPeople.LYLE,"Somebody cleared the shelf in back. Every book. For the fire.",""),
        new Room(LowryPeople.ODILE,"Everybody close in. Closer.",""),
        new Room(LowryPeople.ADA,"Keep the fire small. Make it last.",""),
        new Room(LowryPeople.WALT,"[+fire] Don't let that fire go out.","")
    }};
    /** The room's talk on a day, days 1 to 17 (0.4.776); nothing on day 19 (part 7's), so day 17's is never said again. */
    public static Room[] room(int day){return day>=0&&day<DAYS?ROOM[day]:new Room[0];}

    /** 0.4.772, part 3: the loudspeaker, once a day, by the stay's day index: wrong each time, and by more. Nothing on 14 and 17; the last
     * announcement is part 7's. */
    public static final String SPEAKER_WHO="The loudspeaker";
    static final String[] SPEAKER={
        "Attention, please. All departures are held for the weather. We expect the road to open by this evening. Please stay inside the terminal.",
        "Attention, please. The road is expected to open by tomorrow evening. Please stay inside the terminal.",
        "Attention, please. The road will be closed a few days. Please stay inside the terminal.",
        "Attention, please. It will be a few days more. Please stay inside the terminal.",
        "Attention, please. The road is now expected to be closed ten or twelve days. Please stay inside the terminal."};
    /** What the loudspeaker says on a day, or null if it says nothing. */
    public static @javax.annotation.Nullable String speaker(int day){return day==UntilEvening.LAST?DOORS:day>=0&&day<SPEAKER.length?SPEAKER[day]:null;}

    /** The account (0.4.778, LowryAccount): what the reader did and what the stay knew, from their own record. */
    public static ItemStack account(String name,CompoundTag own){
        return HouseWriting.book(LiteraryTexts.accountTitle(UntilEvening.PLACE),name,pages(String.join("\n\n",LowryAccount.lines(own))));
    }
}
