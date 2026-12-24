package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 0.4.818, food goes off in the House (docs/FOOD_GOES_OFF_0_4_818.md). The owner: "food should decay while in the player's inventory,
 * only inside of the house. This means that a player can't stack 9000 food and stay in perpetually."
 * <ul>
 * <li>Food a reader carries, from anywhere but the House itself, keeps {@link #LIFE} ticks (twenty minutes, one of the game's days)
 * once it is inside the House: in their pack, their hand, their crafting grid, held on the cursor, or packed in a box or bundle they
 * carry. Out of the House, and while they are logged out (0.4.830), the clock stops and keeps what was left; back inside it runs on.</li>
 * <li>The clock is the game's own tick count (the overworld's, which every dimension shares), the same for every reader, so food handed over, dropped or put in
 * a chest inside the House goes on going off at the same pace. A reader's fresh food joins the same kind they already carry while that
 * is still fresh, so it stacks; the clocks are rounded to {@link #BUCKET} ticks for the same reason.</li>
 * <li>Food that goes off becomes {@link #SPOILED}: "Spoiled Bread", "Spoiled Cooked Beef". It cannot be eaten, cooked or crafted, so
 * nothing brings it back; it can still rot down in a composter.</li>
 * <li>The House's own food (this mod's) is left alone: the scenes that hand it out already ration it (the camp's hunger and box, the
 * dinners), and their stories count on it keeping as long as they say. Creative and spectating readers are left alone too.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class FoodGoesOff {
    /** How long food keeps inside the House: twenty minutes. How finely the clocks are rounded, so food picked up together stacks. How often a reader's food is looked at. */
    public static final int LIFE=24000,BUCKET=200,SWEEP=20;
    public static final String AT=TheOldestHouse.MOD_ID+":goes_off_at",KEEPS=TheOldestHouse.MOD_ID+":keeps_for",WAS=TheOldestHouse.MOD_ID+":was";
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    public static final DeferredItem<SpoiledFoodItem> SPOILED=ITEMS.registerItem("spoiled_food",SpoiledFoodItem::new,new Item.Properties());
    private FoodGoesOff(){}
    public static void register(IEventBus bus){ITEMS.register(bus);}

    /** The game tick at which this food goes off, while it is in the House. */
    public static @Nullable Long at(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return d!=null&&d.contains(AT)?d.copyTag().getLong(AT):null;}
    /** How many ticks this food has left, kept while it is out of the House. */
    public static @Nullable Long keeps(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return d!=null&&d.contains(KEEPS)?d.copyTag().getLong(KEEPS):null;}
    public static boolean goneOff(ItemStack s){return s.is(SPOILED.get());}
    /** What spoiled food was. */
    public static Item was(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);if(d==null)return Items.AIR;var id=ResourceLocation.tryParse(d.copyTag().getString(WAS));return id==null?Items.AIR:BuiltInRegistries.ITEM.get(id);}
    public static void setAt(ItemStack s,long tick){CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.remove(KEEPS);t.putLong(AT,tick);});}
    static void setKeeps(ItemStack s,long ticks){CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.remove(AT);t.putLong(KEEPS,ticks);});}

    /** A copy without the clock: the same food, however far gone it is. */
    public static ItemStack withoutClock(ItemStack s){
        var out=s.copy();var d=out.get(DataComponents.CUSTOM_DATA);if(d==null||!d.contains(AT)&&!d.contains(KEEPS))return out;
        var t=d.copyTag();t.remove(AT);t.remove(KEEPS);if(t.isEmpty())out.remove(DataComponents.CUSTOM_DATA);else out.set(DataComponents.CUSTOM_DATA,CustomData.of(t));return out;
    }
    /**
     * 0.4.826: a copy to tell a thing by, as it was before the House had its clock on any of it: its own clock off, and of the food packed
     * in it, as deep as {@link #tend} looks, only what it was before it went off and how much there is.
     */
    public static ItemStack asBrought(ItemStack s){return asBrought(s,0);}
    private static ItemStack asBrought(ItemStack s,int depth){
        if(depth>0&&(goneOff(s)||goes(s)))return new ItemStack(goneOff(s)?was(s):s.getItem(),s.getCount());
        var out=withoutClock(s);if(depth>=2)return out;
        var box=out.get(DataComponents.CONTAINER);
        if(box!=null){var items=NonNullList.withSize(box.getSlots(),ItemStack.EMPTY);box.copyInto(items);items.replaceAll(in->asBrought(in,depth+1));out.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(items));}
        var bundle=out.get(DataComponents.BUNDLE_CONTENTS);
        if(bundle!=null&&!bundle.isEmpty())out.set(DataComponents.BUNDLE_CONTENTS,new BundleContents(bundle.itemCopyStream().map(in->asBrought(in,depth+1)).toList()));
        return out;
    }
    /** Food this keeps a clock on: edible, and not the House's own. */
    public static boolean goes(ItemStack s){return !s.isEmpty()&&s.has(DataComponents.FOOD)&&!TheOldestHouse.MOD_ID.equals(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace());}
    static long down(long t){return Math.floorDiv(t,BUCKET)*BUCKET;}
    /** How far gone food with this many ticks left is: 0 fresh, 1 a little old, 2 starting to turn. */
    public static int stage(long left){return left>LIFE*2/3?0:left>LIFE/3?1:2;}

    /** The spoiled form of this food, as many as there were. */
    static ItemStack spoil(ItemStack s){
        var out=new ItemStack(SPOILED.get(),s.getCount());var was=BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        CustomData.update(DataComponents.CUSTOM_DATA,out,t->t.putString(WAS,was));return out;
    }

    /** Each reader's food is looked at once a second, readers spread across the second by their id. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        long n=e.getServer().getTickCount();
        for(var p:e.getServer().getPlayerList().getPlayers()){
            if(Math.floorMod(n+p.getUUID().hashCode(),SWEEP)!=0||!p.isAlive()||p.isCreative()||p.isSpectator())continue;
            sweep(p,HouseDimensions.isHouseDimension(p.level().dimension()),e.getServer().overworld().getGameTime());
        }
    }

    /**
     * 0.4.830: it stands still too for a reader who is logged out inside. On a server the world's clock runs on without them, and
     * everything they had with them had gone off by the time they were back. This comes before the game saves them.
     */
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator())sweep(p,false,p.server.overworld().getGameTime());
    }

    /** What one look at a reader's food found: the kinds that went off, the kinds starting to turn. */
    private static final class Seen{final Set<String> off=new LinkedHashSet<>(),turning=new LinkedHashSet<>();boolean changed;}

    static void sweep(ServerPlayer p,boolean inside,long now){
        var seen=new Seen();var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.isEmpty())continue;
            boolean fresh=inside&&goes(s)&&at(s)==null&&keeps(s)==null;
            var out=tend(s,inside,now,seen,0);if(out!=s)inv.setItem(i,out);
            if(fresh&&out==s)joinOlder(inv,i,now);
        }
        var grid=p.inventoryMenu.getCraftSlots();
        for(int i=0;i<grid.getContainerSize();i++){var s=grid.getItem(i);if(s.isEmpty())continue;var out=tend(s,inside,now,seen,0);if(out!=s)grid.setItem(i,out);}
        var carried=p.containerMenu.getCarried();if(!carried.isEmpty()){var out=tend(carried,inside,now,seen,0);if(out!=carried)p.containerMenu.setCarried(out);}
        if(seen.changed){inv.setChanged();p.inventoryMenu.broadcastChanges();p.containerMenu.broadcastChanges();}
        if(!seen.off.isEmpty()){
            p.displayClientMessage(Component.literal(seen.off.size()>2?"Some of the food you're carrying has gone off.":"Your "+String.join(" and ",seen.off)+(seen.off.size()==1&&!plural(seen.off.iterator().next())?" has":" have")+" gone off."),true);
            p.playNotifySound(SoundEvents.SLIME_SQUISH_SMALL,SoundSource.PLAYERS,.5F,.6F);
        }else if(!seen.turning.isEmpty())p.displayClientMessage(Component.literal("Your "+seen.turning.iterator().next()+(seen.turning.size()>1?" and the rest":"")+" smells like it's starting to turn."),true);
    }
    private static boolean plural(String name){return name.endsWith("s")||name.endsWith("berries");}
    private static String name(ItemStack s){return s.getHoverName().getString().toLowerCase(Locale.ROOT);}

    /** One stack looked at: its clock started, stopped, run on or run out. Returns the stack itself, changed in place, or what replaces it. */
    static ItemStack tend(ItemStack s,boolean inside,long now,Seen seen,int depth){
        if(depth<2){
            var box=s.get(DataComponents.CONTAINER);
            if(box!=null){var items=NonNullList.withSize(box.getSlots(),ItemStack.EMPTY);box.copyInto(items);boolean any=false;
                for(int i=0;i<items.size();i++){var in=items.get(i);if(in.isEmpty())continue;var before=in.copy();var out=tend(in,inside,now,seen,depth+1);items.set(i,out);if(!ItemStack.matches(before,out))any=true;}
                if(any){s.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(items));seen.changed=true;}return s;}
            var bundle=s.get(DataComponents.BUNDLE_CONTENTS);
            if(bundle!=null&&!bundle.isEmpty()){var items=new ArrayList<ItemStack>();boolean any=false;
                for(var in:bundle.itemsCopy()){var before=in.copy();var out=tend(in,inside,now,seen,depth+1);items.add(out);if(!ItemStack.matches(before,out))any=true;}
                if(any){s.set(DataComponents.BUNDLE_CONTENTS,new BundleContents(items));seen.changed=true;}return s;}
        }
        if(!goes(s))return s;
        var at=at(s);var keeps=keeps(s);
        if(inside){
            if(at==null){at=down(now+(keeps!=null?keeps:LIFE));setAt(s,at);seen.changed=true;}
            if(at<=now){seen.off.add(name(s));seen.changed=true;return spoil(s);}
            if(stage(at-now)==2&&stage(at-now+SWEEP)<2)seen.turning.add(name(s));
        }else if(at!=null){
            long left=down(at-now);if(left<=0){seen.off.add(name(s));seen.changed=true;return spoil(s);}
            setKeeps(s,left);seen.changed=true;
        }
        return s;
    }

    /** Food just brought out or picked up in the House takes the clock of the same kind already carried, while that is still fresh, and stacks with it. */
    static void joinOlder(net.minecraft.world.entity.player.Inventory inv,int slot,long now){
        var s=inv.getItem(slot);var mine=at(s);if(mine==null)return;Long best=null;
        for(int j=0;j<inv.getContainerSize();j++){if(j==slot)continue;var o=inv.getItem(j);if(!o.is(s.getItem()))continue;var t=at(o);
            if(t==null||t>mine||stage(t-now)!=0)continue;if(best==null||t<best)best=t;}
        if(best==null)return;setAt(s,best);
        for(int j=0;j<inv.getContainerSize()&&!s.isEmpty();j++){if(j==slot)continue;var o=inv.getItem(j);
            if(!ItemStack.isSameItemSameComponents(o,s))continue;int room=o.getMaxStackSize()-o.getCount();if(room<=0)continue;int move=Math.min(room,s.getCount());o.grow(move);s.shrink(move);}
        if(s.isEmpty())inv.setItem(slot,ItemStack.EMPTY);
    }
}
