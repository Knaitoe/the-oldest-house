package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** 0.4.779, Tether (docs/TETHER_0_4_779.md): the one paper in the station, the checklist on the module's wall by the airlock. */
public final class TetherTexts {
    private TetherTexts(){}
    /** 0.4.811: in the airlock, before the outer hatch will open; and once they have clipped on. */
    public static final String CLIP_ON="Clip on. The ring is on the post beside you. The outer hatch won't open until your line is fast.",
        CLIPPED="Your line clicks onto the ring. The outer hatch begins to cycle.";
    /** 0.4.811: what a reader is told as they come to the far hatch, where the walk ends and the second line is. It unsettles rather
     * than instructs; and a hand on the line waits until they have looked where it goes. */
    public static final String FAR_HATCH="The far hatch is sealed. Someone else's line is clipped to the rail beside it, running out into the dark.",
        LOOK="The line runs taut out into the dark. Look where it goes.";
    /** The checklist's steps, done by hand in the airlock: a tug on the line at the ring, a hand on a hatch's seal. */
    public static final String TUG="You tug the line. It holds.",SEAL="You run a glove along the seal. It holds.";
    /** The door's line in the House: the builder's, plain, and nothing in it names where the door goes. */
    public static final String HINT="There is a checklist on the wall by the hatch. Read it before you go through.";

    /** The first paper: the laminated checklist, eight lines in capitals, the last one underlined in grease pencil. */
    public static ItemStack source(){
        return HouseWriting.book("A checklist","Airlock",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "EVA\n\n1. Clip on.\n2. Check the line.\n3. Check your air.\n4. Check the seal.\n5. Open the outer hatch.\n6. Hand over hand to the far hatch.\n7. Do not unclip. Take the second line there.\n8. Come back the way you went.")));
    }
}
