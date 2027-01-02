package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.826: the few things a shared story cannot go on without: a paper to dry, a key, a pickaxe. Each lay in its place once for the whole
 * world, and nothing like it can be brought (the drawers at the hall take it), so one reader who carried it off, burned it or dropped it
 * down a hole ended the story for everybody after them. While its story still needs it and it is nowhere in the place any more, it is
 * found again where it was found first. One more of it, carried away to somebody's shelf, does no harm.
 */
final class StoryThings {
    private StoryThings(){}

    /** Whether a reader has it on them: in the pack or either hand, on the cursor, or laid out in the little crafting square. */
    static boolean carries(ServerPlayer p,Predicate<ItemStack> thing){
        return p.getInventory().contains(thing)||thing.test(p.containerMenu.getCarried())||p.inventoryMenu.getCraftSlots().hasAnyMatching(thing);
    }
    /** 0.4.854: every one of it that a reader has on them is gone. Whether they had any. */
    static boolean take(ServerPlayer p,Predicate<ItemStack> thing){
        boolean had=false;
        for(var held:List.<Container>of(p.getInventory(),p.inventoryMenu.getCraftSlots()))for(int i=0;i<held.getContainerSize();i++)if(thing.test(held.getItem(i))){held.setItem(i,ItemStack.EMPTY);had=true;}
        if(thing.test(p.containerMenu.getCarried())){p.containerMenu.setCarried(ItemStack.EMPTY);had=true;}
        return had;
    }
    /** Whether it is anywhere in the place: on a reader there, on the ground, or in anything there that holds things. */
    static boolean there(ServerLevel l,AABB place,Predicate<ItemStack> thing){
        for(var p:l.players())if(place.contains(p.position())&&carries(p,thing))return true;
        return count(l,place,thing)>0;
    }
    /** How many of it are in the place, on the readers there, on the ground, and in anything there that holds things. */
    static int count(ServerLevel l,AABB place,Predicate<ItemStack> thing){
        int n=0;
        for(var p:l.players())if(place.contains(p.position())){n+=in(p.getInventory(),thing)+in(p.inventoryMenu.getCraftSlots(),thing);var held=p.containerMenu.getCarried();if(thing.test(held))n+=held.getCount();}
        for(var e:l.getEntitiesOfClass(ItemEntity.class,place,e->e.isAlive()&&thing.test(e.getItem())))n+=e.getItem().getCount();
        for(int x=(int)Math.floor(place.minX)>>4;x<=(int)Math.floor(place.maxX)>>4;x++)for(int z=(int)Math.floor(place.minZ)>>4;z<=(int)Math.floor(place.maxZ)>>4;z++){
            var chunk=l.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
            for(var held:chunk.getBlockEntities().values())if(held instanceof Container c&&place.contains(held.getBlockPos().getCenter()))n+=in(c,thing);
        }
        return n;
    }
    private static int in(Container c,Predicate<ItemStack> thing){int n=0;for(int i=0;i<c.getContainerSize();i++)if(thing.test(c.getItem(i)))n+=c.getItem(i).getCount();return n;}
    /** Into the first empty place of whatever stands there, or on top of it when it is full: nothing a reader has put in is moved. */
    static void putBack(ServerLevel l,BlockPos at,ItemStack thing){
        if(l.getBlockEntity(at) instanceof Container box)for(int i=0;i<box.getContainerSize();i++)if(box.getItem(i).isEmpty()){box.setItem(i,thing);box.setChanged();return;}
        Containers.dropItemStack(l,at.getX()+.5,at.getY()+1,at.getZ()+.5,thing);
    }
}
