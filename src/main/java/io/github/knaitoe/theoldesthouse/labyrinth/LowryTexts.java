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

    // ------------------------------------------------------------------------------------------------ 0.4.771: what the people say
    /** The people's names as they give them (LowryPeople's who); the crowd are passengers. */
    public static final String[] NAMES={"Walt","Odile","Benny","Ro","Mrs. Tran","Daniel","Rudd","Dena","Cope","Gil","Marnie","Lyle","Ada",
        "The driver","The clerk","A passenger","A passenger","A passenger","A passenger","A passenger","A passenger","A passenger","A passenger",
        "A passenger","A passenger"};
    /** How many of the stay's days have lines of their own so far; a later day says the last of them. */
    public static final int DAYS=2;
    /** Each named person's lines, by day and who: one a visit, in turn, the last said again. */
    private static final String[][][] SAID={{
        {"Walt Mercer. I'd shake your hand, but I've had this cold since the Dakotas.","I'm going to see my daughter. She doesn't know I'm coming. I'm writing ahead, so I don't lose my nerve at the door.","Millwright, thirty-one years. Retired now, which mostly means I sit."},
        {"Odile. I'm in nursing school, so if anybody faints, I'm the closest thing you've got.","My mom's holding dinner. She'll hold it all night if she has to."},
        {"It's a ridge back home. I can never get the left side right.","Marisol will be at the station with a sign. She makes one every time, like I'd miss her."},
        {"Ro. Just Ro.","Where from? The bus.","You play? Peanut shells. I'm not a monster."},
        {"He's been awake since we got on. Maybe now he'll sleep."},
        {"Is this where we're going?","Is it still night?"},
        {"Hollis Rudd. Hell of a night to be anywhere.","Just my things. Never mind the sack."},
        {"We're going to be here a while, aren't we."},
        {"Cope."},
        {"Gil Pruett. That's my girl Marnie, and Lyle. We're headed to my brother's. He's got work for me."},
        {"Dad thinks his brother's going to be glad to see us."},
        {"Is there an outlet anywhere? My phone's been dead since the kiosk."},
        {"Ada. We came in on the late one."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    },{
        {"Second page. I've started the first line four times.","They're saying camps now. By bus. Like we're a school trip.","It's nothing. It was nothing in October too."},
        {"Thirty-eight things in our machine. I counted twice.","Somebody ought to write down what we've got. I guess that's me."},
        {"Same ridge. You're going to see a lot of it.","If they said evening, they meant evening somewhere."},
        {"Everybody's picking a wall like it's church. Fine. This one's ours.","The guy with the sack has been round every wall today. He's counting."},
        {"We're with you, I think. The Ashby bus."},
        {"A man gave me a candy bar. He had a whole row."},
        {"Way I see it, every bus looks after its own. Nothing personal.","Let's all stay friends. That's all I'm saying."},
        {"Hollis says we keep to our own wall. Makes sense to me."},
        {"Hollis says."},
        {"Sumner Falls bus, I guess that makes us. Our machine was half empty when we got here."},
        {"Ours has soda and gum. That's about it."},
        {"A guy walked out the front this morning. Down that path in the snow."},
        {"We keep to ourselves back here. It's worked so far."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    }};
    /** Who among them has words of their own: the thirteen named. */
    public static boolean named(int who){return who>=0&&who<=LowryPeople.ADA;}
    /** A named person's {@code heard}-th line on day index {@code day}. */
    public static String said(int day,int who,int heard){var lines=SAID[Math.max(0,Math.min(DAYS-1,day))][who];return lines[Math.max(0,Math.min(heard,lines.length-1))];}
    /** The crowd's lines by day, one a visit, from a pool. */
    private static final String[][] CROWD={
        {"Did they say evening? Evening when?","My sister's going to kill me.","There's no signal. Is there signal for you?","They'll plow by morning. They always do.","Is that clock right?"},
        {"We're the Corliss bus, I guess. That's what they're calling it.","Somebody said the road's open past Corliss. Somebody always says that.","I slept in that chair. I don't recommend it.","Our machine's got crackers and that's it.","Keep the kids away from the doors."}};
    public static String crowd(int day,int who,int heard){var pool=CROWD[Math.max(0,Math.min(DAYS-1,day))];return pool[Math.floorMod(who*3+heard,pool.length)];}
    /** The driver: at the wheel, and when the coach stands at the kiosk. Asleep, he says nothing. */
    public static final String DRIVER_MOVING="Sit down, please, while we're moving.",
        DRIVER_CALL="Last stop before Lowry. Anybody wants anything, now's the time.",
        DRIVER_WAITING="I'm not going anywhere without you. Go on.";
    public static final String ASLEEP="Asleep.";
    /** 0.4.772: a hand on another camp's chairs from day 2, and on chairs somebody is in. */
    public static String notYours(LowryPeople.Camp camp){return "Those chairs are "+switch(camp){case CORLISS->"Corliss";case SUMNER_FALLS->"Sumner Falls";default->"Gannett";}+"'s.";}
    public static final String TAKEN="Somebody is there.";
    /** 0.4.774: the camp's box, as its chest is titled. */
    public static final String BOX_TITLE="The box";
    /** 0.4.774: a reader's share, put in their hands as they wake. */
    public static final String SHARE="Odile has left your share beside you.";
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
        BEAT_ENOUGH="That's enough.",BEAT_STOPPED="All right. All right. Let's all stay friends.",BEAT_PLEASE="Please.",RO_NIGHT="Go back to sleep.";
    /** Short of a call's quarters. */
    public static String callShort(int n){return n==1?"It takes a quarter.":"It takes "+n+" quarters now.";}
    /** The kiosk's clerk, in turn. */
    public static final String[] CLERK={"Exact change if you can manage it.","Roads are closed past Lowry. They'll have you in by midnight."};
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
        new Room(LowryPeople.GIL,"Lyle, leave the phone alone. It won't charge from you looking at it.",""),
        new Room(LowryPeople.ODILE,"Does anybody know if that clock's right?",""),
        new Room(LowryPeople.RO,"Anybody want to play? Peanut shells. Nobody? Fine.",""),
        new Room(LowryPeople.MARNIE,"Dad, sit down. You're wearing a hole in the floor.",""),
        new Room(LowryPeople.ADA,"The board hasn't changed since we came in.",""),
        new Room(LowryPeople.CORLISS_B,"Did they say evening? Evening when?","")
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
    }};
    /** The room's talk on a day; nothing on the days after day 2 yet (their talk is part 6's), so day 2's is never said again. */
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
    public static @javax.annotation.Nullable String speaker(int day){return day>=0&&day<SPEAKER.length?SPEAKER[day]:null;}

    /** The account so far: the coach in, the kiosk, and whether the reader stepped down at the bay. */
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add("I rode a night coach through a snowstorm. I had a ticket with my name on it, marked ONE WAY, and the line where it should have said where to was rubbed away.");
        out.add(switch(own.getString("Kiosk")){
            case "COFFEE"->"At the last stop, a kiosk lit up in the snow, I bought a coffee with the change I was given.";
            case "CANDY"->"At the last stop, a kiosk lit up in the snow, I bought a candy bar with the change I was given.";
            case "NOTHING"->"At the last stop, a kiosk lit up in the snow, I bought nothing and kept the change.";
            default->"The coach stopped once, at a kiosk lit up in the snow. I did not get off.";});
        out.add(own.getLong("Committed")!=0?"At Lowry Transfer I stepped down onto the bay, and the coach door shut behind me.":"I went back up the aisle and out the way I came in, before the coach pulled in.");
        return HouseWriting.book("The account: Lowry Transfer",name,pages(String.join("\n\n",out)));
    }
}
