package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 0.4.808, The Other Platform (OtherPlatform, docs/OTHER_PLATFORM_0_4_808.md): the notice, what the station answers, the account. */
public final class PlatformTexts {
    private PlatformTexts(){}
    /** The door's line in the House: nothing in it names a train. */
    public static final String HINT="Somebody is waiting on the other side. Mind the gap.";

    /** The first paper: a notice on a stand on the near platform, in the line's own lettering. */
    public static ItemStack source(){
        return HouseWriting.book("A notice","The line",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "NOTICE TO PASSENGERS\n\nThere is no way across at this station except through the train.\n\nThe exit is on the far platform."),
            HouseWriting.page(HouseWriting.WritingStyle.PLAIN,"Keep back from the edge.\n\nDo not walk on the line.\n\nStand clear of the doors.")));
    }

    // ------------------------------------------------------------------------------------------------ the station
    public static final String COMING="Air pushes out of the tunnel. Something is coming.",IN="The train stops between the platforms. Some of its doors are open.",
        WAITS="The lamp in the tunnel stays where it is. Something is on the line.",
        GOES_DARK="The lights in one of the carriages go out.",LIGHTS_BACK="The lights come back on in every carriage.",LOCKED="The end door is locked.",SHUT="The door is shut. There is no handle on this side.",
        FELL="You step out into nothing and land on the track bed. The rails are dead.",TOO_HIGH="The platform edge is above your head. There is nothing to hold.",
        LADDER="A ladder, at the end of the platform.",HOLDING="It is holding the door open. It is looking at the platform, not at you.",
        LET_GO="Behind you, the door it was holding slides shut.",THROUGH="You go through, past it. Then you are at the foot of the exit stairs, and it is not anywhere.",
        YOU_HOLD="You hold the door.",HELD_FOR_YOU="Someone is holding the door.",TIMETABLE="A timetable. Every train on it is this one.",
        NO_FIGURE="Under the broken light, someone is standing very still.",GATE="The gate to the exit stairs.",
        // 0.4.815
        MIRROR="Across the line, it is standing where you are standing. When you stop, it has already stopped.",
        LOOKS="It has turned round. It is looking at you now, with your face.",
        BEHIND="Across the line, where you came down, it is standing, watching you go.";

    // ------------------------------------------------------------------------------------------------ the account
    public static final String LET="let_it_hold_the_door",LONG="went_the_long_way",HELD="held_it_for_someone";
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add(own.getBoolean("Far")?"I came down a different stair, onto the far platform, under a light that kept going out. Across the line, on the near platform, somebody stood very still."
            :own.getBoolean("Mirrored")?"I came down onto an empty platform. Across the line, under a light that kept going out, somebody stood where I stood. When I moved, they moved. Every time I looked away, they were nearer the edge."
            :"I came down onto an empty platform. Across the line, under a light that kept going out, somebody stood very still, and moved about on their own.");
        out.add("A train came in and stopped between us. Its lights went out a carriage at a time, each one nearer the carriage I was in, and every time they did, the doors changed.");
        int falls=own.getInt("Falls");
        if(falls==1)out.add("Once I went out of a door that opened onto the track, and had to walk round in the dark to the ladder.");
        else if(falls>1)out.add(falls+" times I went out of a door that opened onto the track, and walked round in the dark to the ladder.");
        String helper=own.getString("Helper");
        switch(own.getString("Outcome")){
            case LET->out.add(helper.isEmpty()?"In the carriage I was in, it was holding the door I needed, half in the doorway, facing the platform."
                    +(own.getBoolean("Looked")?" I waited, and it turned round and looked at me with my own face.":"")
                    +" I let it. I went past it, and it was gone."+(own.getBoolean("LookedBack")?" For a moment I was back in the carriage, looking out through that door at myself on the other side, and then it shut.":"")
                :helper+" was holding the door I needed, half in the doorway, facing the platform. I let them. I went past them and was across.");
            case HELD->out.add("I held a door open for "+own.getString("HeldFor")+", and they went through it past me.");
            default->out.add(own.getBoolean("Offered")?"It held a door open for me. I did not go through it. I went back along the train and found another door, and when I looked back, the door it had held was shut."
                    +(own.getBoolean("SawBehind")?" Across the line, where I had come down, it was standing, watching me go.":"")
                :"I found my own way through the train. I never saw it close to.");
        }
        out.add(own.getBoolean("Far")?"I came out on the near platform, where I had seen somebody standing.":"I came out on the far platform, by the exit stairs.");
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.OTHER_PLATFORM),name,pages(out));
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
