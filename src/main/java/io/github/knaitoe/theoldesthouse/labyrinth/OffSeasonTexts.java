package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 0.4.814, Off Season (OffSeason, docs/OFF_SEASON_0_4_814.md): the last lodger's diary, what Gull House answers, Mrs. Penrose, the account. */
public final class OffSeasonTexts {
    private OffSeasonTexts(){}
    /** The door's line in the House: nothing in it names a bed. */
    public static final String HINT="Rooms by the week, out of season. Sea views.";

    /** The first paper: the diary the last lodger left behind, on the hall table. */
    public static ItemStack source(){
        var hand=HouseWriting.WritingStyle.FORMAL;
        return HouseWriting.book("A diary","Mr. Hollis",List.of(
            HouseWriting.page(hand,"October 2.\n\nArrived. The only guest. Mrs. Penrose has given me the room at the end with two beds, \"in case\". The sea is right under the window. I have not slept so well in years."),
            HouseWriting.page(hand,"October 4.\n\nWoke with a weight on my chest, as if someone had sat on me all night. Tired all day. The glass of milk by the bed was empty in the morning. I am sure I did not drink it."),
            HouseWriting.page(hand,"October 5.\n\nThe spare bed was turned down when I came up, and the sheet on the floor beside it. Mrs. Penrose says she makes it every morning. Somebody has lain in it."),
            HouseWriting.page(hand,"October 6.\n\nIn the top drawer, a little bronze whistle, very old, with letters cut along it: QUIS EST ISTE QUI VENIT. I blew it. A long, thin note, and the wind came in at the window all at once."),
            HouseWriting.page(hand,"October 7.\n\nIt came the night I blew it, whatever I did. The nights I left the milk out, it drank that instead of me. The night I pulled the spare bed bare it had nowhere to lie, and let me be."),
            HouseWriting.page(hand,"October 8.\n\nI am so tired. If I could only be rid of the whistle. Tonight I dreamed I was up by the ceiling, looking down at myself asleep, and it was")));
    }

    // ------------------------------------------------------------------------------------------------ the house
    public static final String ROOM_A="Mrs. Penrose has put you in the room on the left, off the corridor.",
        ROOM_B="Mrs. Penrose has put you in the room on the right, off the corridor.",
        NOT_YOURS="This is not your room.",
        BED="You get into bed. The sea goes on under the window.",
        TOO_SOON="You are not tired yet. Somebody is still moving about the house.",
        SLEPT="You have slept enough here.",
        STRIP="You pull the sheets and the bedspread off the spare bed, and the pillowcase. It is down to the bare mattress now.",
        BARE="The spare bed is down to the bare mattress.",
        DRINK="You drink the milk. It is cold.",
        SPILT="The glass is on its side. The milk has run across the top and over the edge, onto the floor.",
        EMPTY_GLASS="The glass is empty. There is a film of milk dried down its sides.",
        LAMP="A bedside lamp.",
        DRAWER="In the top drawer, under the paper lining, a little bronze whistle, crusted at the joins. Letters are cut along it.",
        EMPTY_DRAWER="The drawer is empty, but for its paper lining.",
        WINDOW="The beach, and the sea breaking in the dark. Nobody on the sand.",
        THROWN="You throw the whistle out of the window as hard as you can. You do not hear it land.",
        WASHSTAND="The water in the jug is very cold.",
        SHEET="The spare bed's sheet, in a heap on the floor.",
        NOT_YOUR_BILL="Somebody else's bill. Yours will be here in the morning.",
        BLOWN="You blow it. A long, thin note, further off than it ought to be. The wind comes in at the window all at once.",
        BLOWN_AWAY="You blow it. A long, thin note. Nothing answers here.",
        CALLED_SEEN="When you look straight at the spare bed, there is nobody on it.";
    public static final String QUIET="You sleep, and wake in the morning, rested. The sea is quiet.",
        STRIPPED_QUIET="You wake in the morning, rested. The spare bed is made up again. Nobody came in.",
        MILK_GONE="You wake in the morning, rested. The glass of milk by the bed is empty. You did not drink it.",
        WATCH_HEARD="In the other room, a bed creaks, as if someone heavy has sat on it.",
        SPARED="Someone is shaking you awake.",
        SHAKEN="Someone shakes you. You are awake in the dark room.",
        WOKE_THEM="You shake them awake.",
        CANT_WAKE="They are deep asleep. You cannot wake them yet.",
        WENT_OUT="You come to in the House, very cold.",
        BILL="Mrs. Penrose has left your bill on the hall table.";

    // ------------------------------------------------------------------------------------------------ Mrs. Penrose
    /** Her first word of the evening. */
    public static final String EVENING="There you are. You'll have the sea all to yourself this time of year. I've put a glass of milk by your bed; I do that for every guest. Your bill will be on the hall table in the morning.";
    public static final String MILK="I'll take a glass of milk up for you. Some people like one by the bed.",
        MILK_AGAIN="Knocked it over? Never mind, dear, it happens in that room. I'll take you up another.",
        MILK_THERE="There's a glass by your bed already, dear.",
        LAST_GUEST="The gentleman before you? Mr. Hollis. He left in a hurry, and left his things. I keep meaning to send them on.",
        BED_MADE="I make both beds every morning. People like a choice.",
        DONE="Take care now. We open again in the spring.";

    // ------------------------------------------------------------------------------------------------ the account
    public static final String THREW="threw_the_whistle_into_the_sea",NEVER="never_let_it_feed",WOKEN="woken_in_time";
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add("I took a room at Gull House out of season"+(own.getBoolean("Company")||!own.getString("WokenBy").isEmpty()||!own.getString("Woke").isEmpty()?"":", the only guest")+". There were two beds in it, and the sea was under the window.");
        if(own.getInt("Signs")>=3)out.add("All evening there was somebody else in the room. I heard the door go behind me, and steps, and the other bed take a weight, and whenever I turned around there was nobody.");
        if(own.getBoolean("Spilt"))out.add(own.getBoolean("MilkSaved")?"Something knocked the glass of milk over while my back was turned. I asked Mrs. Penrose for another.":"Something knocked the glass of milk over by my bed.");
        if(own.getBoolean("MilkSaved"))out.add("The glass of milk I left by the bed was empty in the morning. I had not drunk it.");
        if(own.getBoolean("StrippedNight"))out.add("I pulled the spare bed bare so that nothing could lie in it.");
        if(own.getBoolean("Blew"))out.add("I found a whistle in the drawer and blew it, and that night it came whatever I did.");
        if(!own.getString("WokenBy").isEmpty())out.add(own.getString("WokenBy")+" shook me awake when I was somewhere up by the ceiling, looking down at myself.");
        if(!own.getString("Woke").isEmpty())out.add("I shook "+own.getString("Woke")+" awake when something was sitting on them.");
        switch(own.getString("Outcome")){
            case THREW->out.add("I threw the whistle out of the window into the sea, and after that I slept, and nothing came.");
            case NEVER->out.add("It came in the night and found nothing it wanted. In the morning I paid my bill and left.");
            case WOKEN->out.add("In the morning the sheet of the spare bed was on the floor. I paid my bill and left, and I did not sleep again until I was home.");
            default->out.add("In the morning I paid my bill and left.");
        }
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.OFF_SEASON),name,pages(out));
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
