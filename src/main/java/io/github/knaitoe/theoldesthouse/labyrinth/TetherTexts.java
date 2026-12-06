package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** 0.4.779, Tether (docs/TETHER_0_4_779.md): the one paper in the station, the checklist on the module's wall by the airlock. */
public final class TetherTexts {
    private TetherTexts(){}
    /** The door's line in the House: the builder's, plain, and nothing in it names where the door goes. */
    public static final String HINT="There is a checklist on the wall by the hatch. Read it before you go through.";

    /** The first paper: the laminated checklist, eight lines in capitals, the last one underlined in grease pencil. */
    public static ItemStack source(){
        return HouseWriting.book("A checklist","Airlock",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "EVA\n\n1. Clip on.\n2. Check the line.\n3. Check your air.\n4. Check the seal.\n5. Open the outer hatch.\n6. Hand over hand.\n7. Do not unclip.\n8. Come back the way you went.")));
    }
}
