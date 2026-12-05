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
