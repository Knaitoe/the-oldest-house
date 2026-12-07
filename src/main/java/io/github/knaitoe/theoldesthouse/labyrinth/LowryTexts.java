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
    /** 0.4.776: Gil's lines from day 7, by how he came out of the beating: beaten, or stopped by a reader (Run.gilHurt 2). */
    private static final String[][] GIL_HURT={{"It's my ribs. I can breathe if I don't breathe deep.","I didn't take anything. I'd have said."},{"Every time I move, it's the ribs.","Marnie wants me to eat. I can't keep it down."},{"Somebody brought me something to eat. I won't forget it.","The ribs are mending. Slow."},{"I can sit up now. I couldn't, for a while.","My brother would have come for us, if he knew."}},
        GIL_STOPPED={{"Somebody stood up for me that night. I won't forget that.","They stopped. I didn't think they'd stop."},{"It's not so bad. A few bruises. It could have been worse.","Corliss won't look at me now. That's fine by me."},{"They're in the back now, Corliss. Let them have it.","I'm all right. Honest. Save it for somebody who needs it."},{"We'll get out of here. I believe that.","When the road opens, I'm walking to my brother's. All of us are."}};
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
    },{
        {"Six pages now. She'll think I've lost my mind, a letter this long.","I tell her about the snow. I don't tell her where I am."},
        {"Two each. I count it out every morning, and I count it again at night.","Rudd's people keep saying their box is short. They keep looking at the front rows."},
        {"The ridge again. I've drawn it a hundred times now.","Want to see it? It's not finished. It never is."},
        {"Corliss is short a few things, and they've decided it was the front rows. Watch.","Somebody's getting it tonight. Mark me."},
        {"He sleeps most of the day now. I let him.","When he sleeps, he doesn't ask."},
        {"Is it evening yet?","Mom says evening. Which one?"},
        {"Machines are open. Every bus has its box. Simple.","Somebody's been in ours. I'll find out who."},
        {"Hollis says a camp's only as good as its box.","Hollis counts ours twice a day. He says somebody's been at it."},
        {"No.","Move."},
        {"My brother's place has a woodstove. I keep thinking about that stove.","He doesn't know we're coming. I was going to surprise him."},
        {"Dad keeps saying his brother will have work. His brother doesn't know we exist.","Dad gave his gloves to Lyle. He thinks I didn't see."},
        {"Found an outlet behind the machines. Dead.","My phone's at one percent forever now. I still check it."},
        {"Corliss has been counting their box out loud. Somebody's going to pay for it.","We keep to ourselves. It's how you get through."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    },{
        {"She was nine when I left. I keep writing to a girl of nine.","Her mother sent a picture, years back. I didn't open it for a week."},
        {"Daniel eats first. Then his mother. Then the rest of us. That's the order.","If it's short, it's short at my end. Don't argue with me."},
        {"Marisol's laugh carries across a whole parking lot.","She's probably called every station on the line by now."},
        {"Cards keep your hands busy. Hands busy, you don't think about your stomach.","I'll cut anybody. I always win. Don't ask me how."},
        {"He asks when the bus is coming. I say evening.","He asked if we were going to eat today. I said yes."},
        {"I dreamed about pancakes. With the syrup in the little square things.","Do you have anything? I'm only asking."},
        {"Got a coat off a man for a packet of crackers. Trade is good.","Anybody wants to trade, I'm open. Fair prices."},
        {"Hollis says to stay out of it, so I stay out of it.","Hollis says what happened to that man was his own doing."},
        {"Back.","Sit."},
        null,
        {"I keep wanting a cigarette. I quit. I keep quitting.","Don't let me start again. Even if I ask."},
        {"I know that whole book by heart now. I could say it to you.","The ending's wrong. I keep rewriting it in my head."},
        {"We could put the two boxes together.","There's four of us and six of you. It would last the same, and nobody would have to watch."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    },{
        {"It's in my chest now. It sits there like a stone.","Don't give me yours. I mean it. I've had my years."},
        {"One each now. Half what it was.","I've stopped writing the count down. I know it."},
        {"Put your hand on the staff door. Go on. It's warm.","I know a way to get warm. Never mind."},
        {"The box is lighter every morning than it ought to be. Funny, that.","Somebody's in it at night. Don't look at me."},
        {"He's quiet now. He doesn't ask anymore.","I sing to him. He used to tell me to stop."},
        {"Is it night again already?","Why is it always dark?"},
        {"There's a room in back. The heat's still on in there.","Keys and doors. It all comes down to who has the key."},
        {"There's a room back there. Hollis has been in it. He says it's warm.","Don't tell anybody about the room."},
        {"Warm.","Door."},
        null,
        {"That man who walked out. Somebody would have heard by now, if he made it.","The cut goes somewhere. Everything goes somewhere."},
        {"Is the phone still working? The one by the window?","I'd call my friend Danny. He'd laugh at me."},
        {"Ruth used to braid my hair on the bus. Hours of it.","Three of us now. Three's still a camp."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    },{
        {"I write smaller now, to make the paper last.","I've got to the part where I say I'm sorry. It takes a lot of paper."},
        {"Mine goes to Walt. He doesn't know. Don't tell him.","I'm not hungry. That's not true. But it's how I say it."},
        {"Marisol and I met on a bus like this one. Snowed in two days.","She doesn't make signs. I made that up. She's never met a bus in her life."},
        {"Corliss moved in back. Kettle, couch, the works.","Smell that? That's them. Something hot."},
        {"I give him mine. He thinks it's extra.","His hands are cold all the time."},
        {"I'm cold.","Are you going to stay?"},
        {"There's a table in here. There's room at it, for the right people.","Everybody's welcome who brings something."},
        {"It's warm in here. You forget.","There's a kettle. It still works."},
        {"Inside.","Out."},
        null,
        {"If I went now, I'd be somewhere by dark.","Lyle says don't. Lyle doesn't get a vote."},
        {"They've got the back rooms now. I saw a kettle.","The door's broken. Anybody could go in. Nobody does."},
        {"They broke the staff door this morning. Nobody stopped them.","It's warm in there, I hear. I'd rather be cold with my own."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    },{
        {"It's finished. I read it over twice.","It's warmer by the fire, they say. I'll stay where I am."},
        {"Burn what you've got. Paper first. Then whatever's left.","Whoever's smallest sits nearest the fire."},
        {"There's nobody at the station. There never was.","Marisol. I like saying her name. That's all she is."},
        {"Count heads. Go on. I did.","It's down to whoever's stubborn. I'm stubborn."},
        {"I keep him inside my coat.","He said thank you this morning. I hadn't given him anything."},
        {"Is it evening now?","I can see the fire from here."},
        {"Let's all stay friends.","Nobody has to go cold. That's all I'm saying."},
        {"Hollis says it's every bus for itself now. He always said that.","Hollis doesn't sleep anymore. He sits by the door."},
        {"Cold.","Go."},
        null,
        {"I'm still here. I said I'd go, and I'm still here.","Lyle keeps the fire going. He's good at it."},
        {"The bin takes paper best. I've been tearing up anything.","Do you hear that? The wind's changed."},
        {"If I go, my people will know what to do.","I've told them what I want. They know."},
        {""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""},{""}
    }};
    /** Who among them has words of their own: the thirteen named. */
    public static boolean named(int who){return who>=0&&who<=LowryPeople.ADA;}
    /** A named person's {@code heard}-th line on day index {@code day}; nothing for anyone the table has no row for (Lonnie, after it). */
    public static String said(int day,int who,int heard){
        var row=SAID[Math.max(0,Math.min(DAYS-1,day))];if(who<0||who>=row.length||row[who]==null)return "";
        var lines=row[who];return lines[Math.max(0,Math.min(heard,lines.length-1))];
    }
    static{for(int day=3;day<DAYS;day++)SAID[day][LowryPeople.GIL]=GIL_HURT[day-3];}
    /** 0.4.776: Gil's {@code heard}-th line on day index {@code day}: from day 7 (index 3), by whether a reader stopped his beating. */
    public static String gil(boolean stopped,int day,int heard){
        if(day<3)return said(day,LowryPeople.GIL,heard);
        var lines=(stopped?GIL_STOPPED:GIL_HURT)[Math.min(day,DAYS-1)-3];return lines[Math.max(0,Math.min(heard,lines.length-1))];
    }
    /** 0.4.776: the line on the day of a death, for the room, or null; and who says it, the first of them living (LowryDeaths). Walt's is
     * part 7's. */
    public static @javax.annotation.Nullable String died(int who){return switch(who){
        case LowryPeople.ODILE->"Odile's gone. Every morning she gave me hers. Every morning.";
        case LowryPeople.TRAN->"Mrs. Tran went in the night. Somebody has to tell the boy.";
        case LowryPeople.DANIEL->"Daniel went in the night. He's still in his chair.";
        case LowryPeople.GANNETT_B->"We carried Ruth out to the cut. The cold, in the night.";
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
    /** 0.4.776: Mrs. Tran's lines once the boy is gone, in turn, in place of her day's. */
    public static final String[] TRAN_ALONE={"I keep his coat folded on his chair.","It's quiet. I keep listening for him anyway."};
    /** The crowd's lines by day, one a visit, from a pool. */
    private static final String[][] CROWD={
        {"Did they say evening? Evening when?","My sister's going to kill me.","There's no signal. Is there signal for you?","They'll plow by morning. They always do.","Is that clock right?"},
        {"We're the Corliss bus, I guess. That's what they're calling it.","Somebody said the road's open past Corliss. Somebody always says that.","I slept in that chair. I don't recommend it.","Our machine's got crackers and that's it.","Keep the kids away from the doors."},
        {"They broke the machines open. Somebody had a crowbar.","Two each. Two each, for a grown man.","I heard somebody crying in the night. Nobody said anything.","Keep your things where you can see them.","Four days. I keep thinking it's three."},
        {"A week. A week in a bus station.","They beat that man up front. For what?","Don't go near their box. Just don't.","I keep hearing a bus. There's no bus.","My feet haven't been warm in days."},
        {"Somebody died back there. In the night.","One a day now. One thing.","The cold comes up through the floor.","I don't talk about food anymore. It doesn't help.","Did you hear a knock last night?"},
        {"They broke down the staff door this morning.","You can smell their kettle from here.","Don't look at them. They're not looking at us.","I gave up on the board.","My sister would know what to do. She always does."},
        {"The lights went in the night. All of them.","Feed the fire. Anything that burns.","I burned my book. I'd read it anyway.","Is that snow or ash?","Nobody's talking now."}};
    public static String crowd(int day,int who,int heard){var pool=CROWD[Math.max(0,Math.min(DAYS-1,day))];return pool[Math.floorMod(who*3+heard,pool.length)];}
    /** The driver: at the wheel, and when the coach stands at the kiosk. Asleep, he says nothing. */
    public static final String DRIVER_MOVING="Sit down, please, while we're moving.",
        DRIVER_CALL="Last stop before Lowry. Anybody wants anything, now's the time.",
        DRIVER_WAITING="I'm not going anywhere without you. Go on.";
    public static final String ASLEEP="Asleep.";
    /** 0.4.788, the camp (LowryHours): what one of the six says as they die in the waking day, by who (Benny, Walt and Ro do not die so);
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
    static String thief(int saw,int thief){return saw<0||saw>=THIEF.length||THIEF[saw].isEmpty()?"":String.format(THIEF[saw],NAMES[thief]);}
    /** 0.4.793: one of the six names a reader they caught taking, aloud to the room (%s is the reader's name). */
    static final String[] NAMED={"%s. Put it back. Everybody saw that.","Look, everyone. %s is stealing from us.","Hey! Hey! %s's a thief!",
        "%s's taking. Everybody see that?","Thief. %s is a thief.","Mom, %s took something."};
    static String named(int who,String reader){return who<0||who>=NAMED.length?"":String.format(NAMED[who],reader);}
    /** What a reader caught at stage 1 feels: a shove. */
    public static final String SHOVED="A hand in your chest shoves you back.";
    /** 0.4.793, robbing anyone (LowryPockets): nothing to take; what was taken; a coat from the dead; a coat put on one of the six. */
    public static final String POCKETS_EMPTY="There's nothing on them to take.",NOTHING_MORE="There's nothing more on them.",COAT_THANKS="Oh. Thank you.";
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
    /** 0.4.795: a blow on one of the other camps: they call Cope; he answers the reader, who is told; the driver, the clerk and Lonnie. */
    public static final String CALL_COPE="Cope!",COPE_ANSWER="Nobody hits anybody in here but me.",
        COPE_BEATEN="Cope puts you on the floor where you stood, and leaves you there.",BLOW_HEY="Hey! Cut that out.",
        READER_DOWN="You go down on the floor, and stay there a while.";
    public static final String DANIEL_CRY="Mom!",TRAN_FOR_HIM="Don't you touch him.",BLOWS_DOWN="Enough. Please. Enough.",
        BENNY_CALLS="Ro! Get over here.",HIT_BACK="Try that again.",TRAN_BACK="Keep your hands to yourself.";
    public static final String[] WALT_PLEAS={"Please. I'm sick, can't you see that?","Not in front of the boy.","What did I ever do to you?"},
        ODILE_PLEAS={"Stop it. Stop.","Whatever you want, take it.","Please. We're all cold."};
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
   
    },{
        new Room(LowryPeople.RUDD,"Every bus has its own box now. Nobody touches another bus's box. Understood?",""),
        new Room(LowryPeople.ODILE,"Two each. Daniel, you first.",""),
        new Room(LowryPeople.GIL,"I haven't been near your box, Rudd.",""),
        new Room(LowryPeople.CORLISS_A,"Somebody's been at our box. I counted.",""),
        new Room(LowryPeople.RO,"Here we go.",""),
        new Room(LowryPeople.ADA,"Keep your heads down tonight.","")
    },{
        new Room(LowryPeople.WALT,"Somebody get Gil some water.",""),
        new Room(LowryPeople.MARNIE,"Dad, lie still.",""),
        new Room(LowryPeople.RUDD,"Trade's open. Anybody, any time. Fair prices.",""),
        new Room(LowryPeople.ODILE,"Daniel first. Then you, Mrs. Tran.",""),
        new Room(LowryPeople.DENA,"Hollis, come sit down.",""),
        new Room(LowryPeople.LYLE,"The phone ate my last quarter.","")
    },{
        new Room(LowryPeople.GANNETT_A,"Somebody should keep Ruth's coat. She'd want it used.",""),
        new Room(LowryPeople.RO,"Somebody was up last night. I heard a door.",""),
        new Room(LowryPeople.ODILE,"One each now. I'm sorry. One each.",""),
        new Room(LowryPeople.RUDD,"There's heat in back. Some of us know how to get it.",""),
        new Room(LowryPeople.WALT,"Close the gap at the end there. The draft comes right through.","")
    },{
        new Room(LowryPeople.ADA,"They broke the staff door. Did anybody see?",""),
        new Room(LowryPeople.LYLE,"The door's just hanging there.",""),
        new Room(LowryPeople.ODILE,"Don't go in there. Don't give them anything.",""),
        new Room(LowryPeople.RO,"Smell that? They've got a kettle.",""),
        new Room(LowryPeople.WALT,"Leave them be.","")
    },{
        new Room(LowryPeople.RO,"The lights went at two. I was awake.",""),
        new Room(LowryPeople.LYLE,"Somebody cleared the shelf in back. Every book. For the fire.",""),
        new Room(LowryPeople.ODILE,"Everybody close in. Closer.",""),
        new Room(LowryPeople.ADA,"Keep the fire small. Make it last.",""),
        new Room(LowryPeople.WALT,"Don't let that fire go out.","")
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
