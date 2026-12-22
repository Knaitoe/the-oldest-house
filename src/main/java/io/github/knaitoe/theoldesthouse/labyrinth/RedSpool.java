package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.4.816, Surrender's keepsake (EndingKeepsakes): the spool of floorboard twine. Used on a chest, a barrel, an ender chest or any other
 * container in the reader's own world, it ties a line between them and it. When the reader dies anywhere in their own world with the
 * spool on them, or with the spool left in that container, everything they carried goes along the line into it, in the order it was
 * carried, instead of onto the ground; what will not fit stays where they fell.
 *
 * <p>The House keeps a finder's fee: one of the things that can wear comes back worn by a tenth more, and its name struck through in
 * red (EndingKeepsakeClient), as if someone else held it in the dark; and the first time the reader opens that container afterwards,
 * their eyes are held at a crawl's height for three seconds.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class RedSpool {
    public static final String STATE="red_spool_0816",HELD="HeldInTheDark";
    public static final double FEE=.1;
    public static final int CRAWL_TICKS=60;
    private RedSpool(){}

    /** Ties the reader's own spool, in their hand, to the container at {@code pos}. */
    public static boolean bind(ServerPlayer p,BlockPos pos){
        if(!holding(p)||!HouseDimensions.ownWorld(p.level()))return false;var level=p.serverLevel();
        boolean ender=level.getBlockState(pos).getBlock() instanceof EnderChestBlock;
        if(!ender&&box(level,pos)==null)return false;
        var data=LabyrinthData.get(p.server);var own=new CompoundTag();
        own.putString("Dim",level.dimension().location().toString());own.putLong("Pos",pos.asLong());own.putBoolean("Ender",ender);
        data.setStateEntry(STATE,p.getStringUUID(),own);
        level.playSound(null,pos,SoundEvents.LEASH_KNOT_PLACE,SoundSource.PLAYERS,.5F,.6F);
        p.displayClientMessage(Component.literal("You tie the twine off. It runs from your pocket to the "+(ender?"ender chest":"box")+", and then you cannot see it."),true);
        return true;
    }
    static boolean holding(ServerPlayer p){return EndingKeepsakes.mine(p.getMainHandItem(),p,EndingKeepsakes.Kind.SPOOL)||EndingKeepsakes.mine(p.getOffhandItem(),p,EndingKeepsakes.Kind.SPOOL);}
    public static boolean bound(ServerPlayer p){return LabyrinthData.get(p.server).stateEntry(STATE,p.getStringUUID()).contains("Pos");}
    /** The container the line is tied to, loading its chunk if it must; null if it is gone. */
    static Container tied(ServerPlayer p,CompoundTag own){
        if(!own.contains("Pos"))return null;if(own.getBoolean("Ender"))return p.getEnderChestInventory();
        ServerLevel level=p.server.getLevel(ResourceKey.create(Registries.DIMENSION,ResourceLocation.parse(own.getString("Dim"))));if(level==null)return null;
        BlockPos pos=BlockPos.of(own.getLong("Pos"));level.getChunkAt(pos);return box(level,pos);
    }
    /**
     * The container at {@code pos}, or null. 0.4.826: never a block that only lends the game a slot to put things in, as a composter does:
     * whatever goes into that slot is eaten, and with it went a dead reader's armor, tools and full boxes.
     */
    static @Nullable Container box(ServerLevel level,BlockPos pos){return level.getBlockState(pos).getBlock() instanceof WorldlyContainerHolder?null:HopperBlockEntity.getContainerAt(level,pos);}
    static boolean holds(Container c,ServerPlayer p){for(int i=0;i<c.getContainerSize();i++)if(EndingKeepsakes.mine(c.getItem(i),p,EndingKeepsakes.Kind.SPOOL))return true;return false;}

    @SubscribeEvent public static void use(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(EndingKeepsakes.mine(p.getItemInHand(e.getHand()),p,EndingKeepsakes.Kind.SPOOL)&&bind(p,e.getPos())){e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);return;}
        opened(p,e.getPos());
    }
    /** Opening the tied container for the first time since the line carried their things in: the fee's crawl. */
    public static boolean opened(ServerPlayer p,BlockPos pos){
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(STATE,p.getStringUUID());if(!own.getBoolean("Owed"))return false;
        boolean ender=own.getBoolean("Ender");
        if(ender?!(p.level().getBlockState(pos).getBlock() instanceof EnderChestBlock):!(own.getLong("Pos")==pos.asLong()&&p.level().dimension().location().toString().equals(own.getString("Dim"))))return false;
        own.remove("Owed");data.setStateEntry(STATE,p.getStringUUID(),own);EndingKeepsakes.crawl(p,CRAWL_TICKS);return true;
    }

    /** Dying in their own world with the line tied: their things go along it. */
    @SubscribeEvent(priority=EventPriority.LOW) public static void drops(LivingDropsEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!HouseDimensions.ownWorld(p.level()))return;
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(STATE,p.getStringUUID());if(!own.contains("Pos"))return;
        boolean carried=false;for(ItemEntity drop:e.getDrops())if(EndingKeepsakes.mine(drop.getItem(),p,EndingKeepsakes.Kind.SPOOL))carried=true;
        var box=tied(p,own);
        if(box==null){if(carried)p.displayClientMessage(Component.literal("The twine went slack. Whatever it was tied to is gone."),false);return;}
        if(!carried&&!holds(box,p))return;
        // The fee: one thing that can wear, chosen before it goes in.
        var wearable=new ArrayList<ItemStack>();for(ItemEntity drop:e.getDrops())if(drop.getItem().isDamageableItem())wearable.add(drop.getItem());
        if(!wearable.isEmpty()){var s=wearable.get(p.getRandom().nextInt(wearable.size()));int max=s.getMaxDamage();
            s.setDamageValue(Math.min(max-1,s.getDamageValue()+Math.max(1,(int)Math.ceil(max*FEE))));CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putBoolean(HELD,true));}
        boolean any=false;
        for(var it=e.getDrops().iterator();it.hasNext();){var drop=it.next();var rest=put(box,drop.getItem());if(rest.isEmpty()){it.remove();any=true;}else{if(rest.getCount()!=drop.getItem().getCount())any=true;drop.setItem(rest);}}
        box.setChanged();
        if(any){own.putBoolean("Owed",true);data.setStateEntry(STATE,p.getStringUUID(),own);
            p.displayClientMessage(Component.literal("The red line jerks taut, and everything you were carrying goes along it under the floor."),false);}
    }
    /** Puts as much of {@code s} into {@code c} as fits, filling like stacks first, and returns what is left. */
    static ItemStack put(Container c,ItemStack s){
        s=s.copy();
        for(int i=0;i<c.getContainerSize()&&!s.isEmpty();i++){var in=c.getItem(i);
            if(!in.isEmpty()&&ItemStack.isSameItemSameComponents(in,s)){int room=Math.min(c.getMaxStackSize(),in.getMaxStackSize())-in.getCount();if(room>0){int n=Math.min(room,s.getCount());in.grow(n);s.shrink(n);c.setItem(i,in);}}}
        for(int i=0;i<c.getContainerSize()&&!s.isEmpty();i++)if(c.getItem(i).isEmpty()&&c.canPlaceItem(i,s)){int n=Math.min(s.getCount(),Math.min(c.getMaxStackSize(),s.getMaxStackSize()));c.setItem(i,s.split(n));}
        return s;
    }
    static boolean sameLevel(Level a,CompoundTag own){return a.dimension().location().toString().equals(own.getString("Dim"));}
}
