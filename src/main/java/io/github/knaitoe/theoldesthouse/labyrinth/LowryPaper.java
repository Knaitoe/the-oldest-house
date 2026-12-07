package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 0.4.798, Until Evening, the camp, part 9 (LowryReading): a paper a reader holds, a paperback or Walt's letter. Used in hand it opens on
 * the House's lectern view (NativeItemReader), wherever the reader is; read inside the stay, the stay keeps that it was read. A paper with
 * no pages (one saved before 0.4.798) does nothing, as before.
 */
public final class LowryPaper extends Item {
    public LowryPaper(Properties p){super(p);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(!stack.has(DataComponents.WRITTEN_BOOK_CONTENT))return InteractionResultHolder.pass(stack);
        if(player instanceof ServerPlayer p){NativeItemReader.open(p,stack,hand);LowryReading.read(p,LowryReading.bit(stack));}
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }
}
