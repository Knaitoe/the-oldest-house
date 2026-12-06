package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.774, Until Evening, part 4 (docs/UNTIL_EVENING_0_4_774.md): the reader's camp's box. On day 4 every machine is broken open and
 * counted, and the camp's share goes into a carton under its chairs (LowrySite.BOX): forty things, each a real item lent in the run. Anyone
 * in the camp can open it; two readers in it at once see the same things, and it takes nothing but the terminal's own food of this run.
 * It is kept with the stay.
 */
public final class LowryBox {
    private LowryBox(){}
    /** What the camp's machine held, by kind (LowryThings.Food): twelve crackers, twelve packets of peanuts, six candy bars, ten sodas. */
    public static final int[] STOCK={12,12,6,10};

    /** The camp's box: twenty-seven slots, for the terminal's own food lent in this run and nothing else. */
    public static final class Stock extends SimpleContainer {
        final long run;
        Stock(long run){super(27);this.run=run;}
        @Override public boolean canPlaceItem(int slot,ItemStack s){return LowryHunger.terminalFood(s,run);}
    }
    /** How many of a kind a container holds. */
    public static int count(Container c,LowryThings.Food f){int n=0;for(int i=0;i<c.getContainerSize();i++){var s=c.getItem(i);if(s.is(f.item()))n+=s.getCount();}return n;}
    /** How many things a container holds, of every kind. */
    public static int count(Container c){int n=0;for(var f:LowryThings.Food.values())n+=count(c,f);return n;}
    /** One thing from the kind there is most of (ties go crackers, peanuts, candy, soda), taken out; nothing if the box is empty. */
    public static ItemStack take(Container c){
        LowryThings.Food best=null;int most=0;
        for(var f:LowryThings.Food.values()){int n=count(c,f);if(n>most){most=n;best=f;}}
        if(best==null)return ItemStack.EMPTY;
        for(int i=c.getContainerSize()-1;i>=0;i--)if(c.getItem(i).is(best.item()))return c.removeItem(i,1);
        return ItemStack.EMPTY;
    }
    /** For tests: a copy's box, or null before day 4 or if it is not running. */
    public static @Nullable Container box(BlockPos b){var r=UntilEvening.run(b);return r==null?null:r.box;}
    static ItemStack lent(ItemStack s,long run){CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putLong(LowryThings.LENT,run));return s;}

    /** From the dawn into day 4: the box filled from the machine, once, and set in its cell, and every machine broken open. Called again
     * whenever the stay is past day 4, so a stay brought back or a copy built again has them as they were. */
    static void breakOpen(ServerLevel l,UntilEvening.Run r){
        if(r.box==null){
            r.box=new Stock(r.id);var kinds=LowryThings.Food.values();
            for(int i=0;i<kinds.length;i++)r.box.addItem(lent(LowryThings.food(kinds[i],STOCK[i]),r.id));
        }
        var at=r.base.offset(LowrySite.BOX);if(!l.isLoaded(at))return;
        var want=LowryBlock.of(LowryBlock.Kind.BOX,Direction.EAST,0);
        if(!l.getBlockState(at).equals(want))l.setBlock(at,want,Block.UPDATE_CLIENTS);
        for(var m:LowrySite.MACHINES)for(var c:new BlockPos[]{r.base.offset(m),r.base.offset(m).above()}){
            var s=l.getBlockState(c);if(LowryBlock.stage(s)==0)l.setBlock(c,s.setValue(LowryBlock.STAGE,1),Block.UPDATE_CLIENTS);
        }
    }
    /** For the next party: no box, and the machines whole. */
    static void tidy(ServerLevel l,BlockPos b){
        var at=b.offset(LowrySite.BOX);if(l.isLoaded(at)&&LowryBlock.is(l.getBlockState(at),LowryBlock.Kind.BOX))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
        for(var m:LowrySite.MACHINES)for(var c:new BlockPos[]{b.offset(m),b.offset(m).above()}){
            if(!l.isLoaded(c))continue;var s=l.getBlockState(c);if(LowryBlock.stage(s)>0)l.setBlock(c,s.setValue(LowryBlock.STAGE,0),Block.UPDATE_CLIENTS);
        }
    }
    /** A hand on the box opens it, as a chest of three rows titled "The box". */
    static boolean open(ServerPlayer p,UntilEvening.Run r){
        if(r.box==null)return false;
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new Menu(id,inv,r),Component.literal(LowryTexts.BOX_TITLE)));
        return true;
    }

    /** The box open: its twenty-seven slots, which take only what the box takes, over the reader's own inventory, laid out as a chest of
     * three rows (the client draws it as one). */
    static class Menu extends AbstractContainerMenu {
        final UntilEvening.Run run;final Stock box;
        Menu(int id,Inventory inv,UntilEvening.Run r){
            super(MenuType.GENERIC_9x3,id);run=r;box=r.box;box.startOpen(inv.player);
            for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(box,col+row*9,8+col*18,18+row*18){
                @Override public boolean mayPlace(ItemStack s){return box.canPlaceItem(getContainerSlot(),s);}
            });
            for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,col+row*9+9,8+col*18,85+row*18));
            for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,143));
        }
        @Override public ItemStack quickMoveStack(Player p,int i){
            var slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;
            var s=slot.getItem();var was=s.copy();
            if(i<27){if(!moveItemStackTo(s,27,63,true))return ItemStack.EMPTY;}
            else if(!moveItemStackTo(s,0,27,false))return ItemStack.EMPTY;
            if(s.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
            return was;
        }
        @Override public boolean stillValid(Player p){return UntilEvening.run(run.base)==run&&p.isAlive()&&p.distanceToSqr(Vec3.atCenterOf(run.base.offset(LowrySite.BOX)))<64;}
        @Override public void removed(Player p){super.removed(p);box.stopOpen(p);}
    }
}
