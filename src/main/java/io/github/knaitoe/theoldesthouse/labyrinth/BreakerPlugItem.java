package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** 0.4.816: the burnt fuse. Used on the side of a wall, it is mounted there like a small switch (BreakerPlugBlock). */
public final class BreakerPlugItem extends Item {
    public BreakerPlugItem(Properties p){super(p);}
    @Override public InteractionResult useOn(UseOnContext c){
        var face=c.getClickedFace();var level=c.getLevel();var at=c.getClickedPos().relative(face);
        if(!BreakerPlugBlock.mount(level,at,face,c.getItemInHand()))return InteractionResult.PASS;
        level.playSound(null,at,net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_OFF,net.minecraft.sounds.SoundSource.BLOCKS,.6F,.6F);
        if(c.getPlayer()==null||!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
