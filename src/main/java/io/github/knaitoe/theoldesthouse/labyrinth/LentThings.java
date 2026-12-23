package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 0.4.829: what a game hands out and takes back, a paddle or the range's bow. Each is marked with the table or target it belongs to, the
 * sitting it was handed out for and the place it plays from. It is never anyone's own: once its holder has gone from the game it is gone from
 * their pack ({@link PaddleItem}, {@link RangeBowItem}), and dropped, or left by a death, it is not there at all. (The bar's darts keep the
 * same rule for themselves, {@link DartBoards}.)
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LentThings {
    private LentThings(){}
    static final String LENT="Lent";
    static ItemStack mark(ItemStack s,GlobalPos at,long sitting,int place){
        var t=new CompoundTag();t.putLong("At",at.pos().asLong());t.putString("Dim",at.dimension().location().toString());t.putLong("Sitting",sitting);t.putInt("Place",place);
        var all=new CompoundTag();all.put(LENT,t);s.set(DataComponents.CUSTOM_DATA,CustomData.of(all));return s;
    }
    static @Nullable CompoundTag tag(ItemStack s){
        var d=s.get(DataComponents.CUSTOM_DATA);if(d==null||!d.contains(LENT))return null;return d.copyTag().getCompound(LENT);
    }
    public static boolean lent(ItemStack s){return tag(s)!=null;}
    /** True for something handed out by this game, for this sitting of it. */
    static boolean from(ItemStack s,GlobalPos at,long sitting){
        var t=tag(s);return t!=null&&t.getLong("At")==at.pos().asLong()&&t.getString("Dim").equals(at.dimension().location().toString())&&t.getLong("Sitting")==sitting;
    }
    /** Whether it is its holder's turn to use it, as the thing itself has been told, so that their own screen knows too. */
    public static boolean free(ItemStack s){var t=tag(s);return t!=null&&t.getBoolean("Free");}
    static void free(ItemStack s,boolean may){
        var t=tag(s);if(t==null||t.getBoolean("Free")==may)return;t.putBoolean("Free",may);
        var all=new CompoundTag();all.put(LENT,t);s.set(DataComponents.CUSTOM_DATA,CustomData.of(all));
    }
    static int place(ItemStack s){var t=tag(s);return t==null?-1:t.getInt("Place");}
    /** Where a lent thing belongs, as the client may read it. */
    public static @Nullable net.minecraft.core.BlockPos home(ItemStack s){var t=tag(s);return t==null?null:net.minecraft.core.BlockPos.of(t.getLong("At"));}

    /** Puts a lent thing in someone's hand: the one they have free, or a free place in their hotbar, which is then the one they hold. */
    static boolean hand(ServerPlayer p,ItemStack s){
        if(p.getMainHandItem().isEmpty()){p.setItemInHand(InteractionHand.MAIN_HAND,s);return true;}
        var inv=p.getInventory();
        for(int i=0;i<Inventory.getSelectionSize();i++)if(inv.items.get(i).isEmpty()){
            inv.items.set(i,s);inv.selected=i;if(p.connection!=null)p.connection.send(new ClientboundSetCarriedItemPacket(i));return true;
        }
        return false;
    }
    static boolean holds(ServerPlayer p,GlobalPos at,long sitting){
        for(var s:p.getInventory().items)if(from(s,at,sitting))return true;
        for(var s:p.getInventory().offhand)if(from(s,at,sitting))return true;
        return from(p.containerMenu.getCarried(),at,sitting);
    }
    static void take(ServerPlayer p,GlobalPos at,long sitting){
        for(var s:p.getInventory().items)if(from(s,at,sitting))s.setCount(0);
        for(var s:p.getInventory().offhand)if(from(s,at,sitting))s.setCount(0);
        if(from(p.containerMenu.getCarried(),at,sitting))p.containerMenu.setCarried(ItemStack.EMPTY);
    }
    @SubscribeEvent public static void dropped(EntityJoinLevelEvent e){
        if(e.getEntity() instanceof ItemEntity item&&lent(item.getItem()))e.setCanceled(true);
    }
}
