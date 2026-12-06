package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 0.4.780, the Tether Clip (docs/TETHER_0_4_780.md): given on waking from Tether (Tether.wake), its reader's own keepsake. Wound, it
 * is ready to catch a fall; spent, it waits for the House's next day, and shows it: dull, the gate open, the line paid out
 * (tools/draw_tether_art.py, client.TetherClient's "spent").
 */
public final class TetherClipItem extends Item {
    static final String SPENT="TetherClipSpent";
    public TetherClipItem(){super(new Item.Properties().stacksTo(1));}
    /** Whether this clip has caught a fall and not yet been wound again. */
    public static boolean spent(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return d!=null&&d.copyTag().getBoolean(SPENT);}
    /** Spends the clip, or winds it again. */
    public static void spend(ItemStack s,boolean spent){CustomData.update(DataComponents.CUSTOM_DATA,s,t->{if(spent)t.putBoolean(SPENT,true);else t.remove(SPENT);});}
}
