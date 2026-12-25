package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.MotherCollection;
import io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.4.255, the hall drawers (docs/HALL_DRAWERS_0_4_255.md), the owner's rule of 2 November: the House takes from a reader everything
 * they carry in that it did not provide, that is not eaten or drunk, and that is not a light it can work with (a torch, a lantern, a
 * candle), so nothing brought from outside can be built with or used to get round its rooms. It keeps them for the reader in a chest
 * of drawers in the Navidsons' front hall, just inside the front door.
 * <p>
 * The House never marks or changes an item, but for the clock it keeps on food carried in (FoodGoesOff). It keeps four lists for
 * each reader:
 * <ul>
 * <li><b>The drawer.</b> What it took, exactly as it was.</li>
 * <li><b>Loose.</b> The reader's own things taken back out of the drawer and still inside the manor, in hand or put down. Carried past
 * the manor into the rest of the House, they go back to the drawer. 0.4.834: what is packed in a box or a bundle is on it by itself as
 * well, and so is what a reader makes in the manor of things that are on it; and a thing something has been done to there is still the one
 * that is on it ({@link #kin}).</li>
 * <li><b>Given.</b> 0.4.834: what the House gave the reader that is in the manor now, in hand or put down, so that nothing of it is taken
 * for a like thing of their own.</li>
 * <li><b>Carried out.</b> Things the House gave the reader that they carried out into the world, so they come back in with them, however
 * long they were away (the last 256 stacks).</li>
 * </ul>
 * Where a reader is: outside (not in any of the House's dimensions), in the manor (the Navidsons' rooms) or beyond it (the hallway, the
 * rooms and everything after). Crossing from outside to inside, the House takes what it did not provide; crossing from the manor beyond,
 * it takes back the reader's own things taken out of the drawer; going out, it notes what of its own the reader carries. A reader it has
 * not seen before is taken to be where they stand. Creative and spectating players are left alone.
 * <p>
 * Allowed in: the mod's own items; any item carrying custom data with something in it besides the House's own stamps (only the House
 * makes those in ordinary play; a neighbour keeps to its own data components, docs/NEIGHBOURS.md R7); food and drink (not chorus fruit,
 * which moves the eater); torches, soul torches, lanterns, soul lanterns and candles. The stamps (a weapon's identity and the mark of a
 * copy, the Mother's marks of who carried a thing and since when) are written on outside things too, so they let nothing in, except
 * that the reader's favourite weapon, the one the finale would arm them with, passes the hall as their own (the owner, 17
 * November: "Yes, to favorite weapon").
 * <p>
 * 0.4.704 (docs/FAVORITE_ITEM_0_4_704.md; the owner: "items should only be lost on entering the impossible hallway. Not the house
 * itself", and "the player needs a way to secure their 'favorite' item to slay the Minotaur with"): the House takes nothing at the
 * front door. What a reader carries in from outside is theirs to hold in the manor (loose) and goes to the drawer only when they
 * cross from the manor into the rest of the House. Beside the drawers stands a hall stand (STAND) that keeps one thing for each
 * reader, and arrows with a bow or crossbow; at the bottom of the great staircase, when the cell opens, it is in their hand and it is
 * what wounds (handOver). Each reader sees only their own thing on the stand.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class HouseKeeping extends SavedData {
    public static final String DATA_NAME="the_oldest_house_keeping";
    public static final Factory<HouseKeeping> FACTORY=new Factory<>(HouseKeeping::new,HouseKeeping::load);
    /** The chest of drawers in the front hall, against its west wall two blocks in from the front door, relative to the manor's origin. */
    public static final BlockPos DRAWERS=new BlockPos(HouseLayout.HALL_MIN_X,1,HouseLayout.FRONT_DOOR_Z+2);
    /** 0.4.704: the hall stand, just inside the front door, in the corner beside the drawers. (Further in, the great room's double
     * doorway opens off the same wall, and the builder clears the cells in front of every doorway.) */
    public static final BlockPos STAND=new BlockPos(HouseLayout.HALL_MIN_X,1,HouseLayout.FRONT_DOOR_Z+1);
    /** 0.4.704: what the House says, in grey on the action bar. Every one is new in 0.4.704 except CROSSED, reworded from 0.4.255. */
    public static final String ENTERED="What you brought in goes no further than the end of the hall. The hall stand keeps one thing for you.",
        CROSSED="Not past the hall: the House has put your own things away in the chest of drawers by the front door.",
        ANOTHERS="Not past the hall: somebody brought that in from outside. The House has put it away in the chest of drawers by the front door.",
        STAND_EMPTY="The hall stand is empty. One thing left on it goes with you to the last door.",
        STAND_LEFT="You leave the %s on the hall stand. It will be in your hand at the last door.",
        STAND_SWAPPED="You take back the %s and leave the %s on the hall stand.",
        STAND_TAKEN="You take the %s back off the hall stand.",
        STAND_ARROWS="You put the arrows in with the %s.",
        HANDED="The %s from the hall stand is in your hand.";
    /** Stacks to a page of the drawer: a chest's six rows. */
    public static final int SHOWN=54;
    /** How many of a reader's taken stacks the House remembers the slots of (0.4.267); the oldest are forgotten first. */
    static final int HOMES=256;
    /** The drawer's buttons (0.4.267), sent as vanilla menu-button clicks. */
    public static final int RETRIEVE=0,PREVIOUS=1,NEXT=2;
    /** How many stacks of its own things the House remembers a reader having carried out; the oldest are forgotten first. */
    static final int CARRIED_LIMIT=256;
    public enum Where{OUTSIDE,MANOR,BEYOND}

    /** One reader's lists, and where the House last saw them. */
    public static final class Keep {
        public final List<ItemStack> drawer=new ArrayList<>(),loose=new ArrayList<>(),carried=new ArrayList<>(),given=new ArrayList<>();
        /** 0.4.267: where in the reader's inventory each thing was when the House took it, newest first, so it can go back there. */
        public final List<Home> homes=new ArrayList<>();
        @Nullable public Where where;
        /** 0.4.704: the one thing on the hall stand, and the arrows that go with a bow or crossbow there. */
        public ItemStack kept=ItemStack.EMPTY,quiver=ItemStack.EMPTY;
    }
    /** A slot something was taken from (0.4.267): which thing, which inventory slot, and how many of it are still to go back there. */
    public static final class Home {
        public final ItemStack like;public final int slot;public int count;
        Home(ItemStack like,int slot,int count){this.like=like.copyWithCount(1);this.slot=slot;this.count=count;}
    }
    private final Map<UUID,Keep> keeps=new HashMap<>();
    public static HouseKeeping get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FACTORY,DATA_NAME);}
    public Keep keep(UUID id){return keeps.computeIfAbsent(id,k->new Keep());}
    public static Keep of(ServerPlayer p){return get(p.server).keep(p.getUUID());}
    /** Forgets a reader entirely (tests). */
    public void forget(UUID id){keeps.remove(id);setDirty();}

    // ------------------------------------------------------------------ what the House allows
    /**
     * The House's own stamps, which it writes on outside things as well as its own: a weapon's identity and the mark of a House copy
     * ({@link WeaponHistory}), the Mother's marks of who has carried a thing and since when ({@link MotherCollection}), and the clock
     * on food carried in from outside ({@link FoodGoesOff}). Alone they do not make a thing House-made.
     */
    static final Set<String> STAMPS=Set.of(WeaponHistory.ORIGINAL,WeaponHistory.COPY,MotherCollection.CARRIER,MotherCollection.CARRIED,FoodGoesOff.AT,FoodGoesOff.KEEPS);
    /**
     * The House's own things: its own items, and anything carrying custom data with something in it besides the House's stamps. What the
     * House tells a neighbour as {@code house_made} (docs/NEIGHBOURS.md, R7).
     */
    public static boolean houseMade(ItemStack s){
        if(s.isEmpty())return false;
        if(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals(TheOldestHouse.MOD_ID))return true;
        var data=s.get(DataComponents.CUSTOM_DATA);if(data==null||data.isEmpty())return false;
        for(String key:data.copyTag().getAllKeys())if(!STAMPS.contains(key))return true;
        return false;
    }
    /**
     * The reader's favourite weapon, the stamped thing the finale would arm them with ({@link WeaponHistory#favorite}): the one stamped
     * thing that passes the drawers, and only while it is the favourite.
     */
    public static boolean favourite(ServerPlayer p,ItemStack s){UUID id=WeaponHistory.identity(s);return id!=null&&id.equals(WeaponHistory.favorite(p));}
    /** Whether this reader may carry this past the House's doors: what anyone may, or their favourite weapon. */
    public static boolean passes(ServerPlayer p,ItemStack s){return allowed(s)||favourite(p,s);}
    /** Whether a reader may carry this past the House's doors: its own, House-made, eaten or drunk, or a light. */
    public static boolean allowed(ItemStack s){
        if(s.isEmpty())return true;
        if(houseMade(s))return true;
        if(s.is(Items.CHORUS_FRUIT))return false;
        if(s.has(DataComponents.FOOD))return true;
        if(s.is(Items.POTION)||s.is(Items.MILK_BUCKET)||s.is(Items.HONEY_BOTTLE)||s.is(Items.OMINOUS_BOTTLE))return true;
        return s.is(Items.TORCH)||s.is(Items.SOUL_TORCH)||s.is(Items.LANTERN)||s.is(Items.SOUL_LANTERN)||s.is(ItemTags.CANDLES);
    }
    /**
     * The same thing, wear aside and whatever the House has stamped on it since: a sword a little more worn is still the reader's sword,
     * and so is one the Mother has marked as carried, or one that has gained an identity by being used since it was listed. Two weapons
     * that both carry an identity are the same only if it is the same one, and a House copy is never the thing it copies. 0.4.826: a box
     * is still the reader's box when the food in it has started to go off, or has gone off (FoodGoesOff).
     */
    public static boolean same(ItemStack a,ItemStack b){
        if(a.getItem()!=b.getItem())return false;
        boolean known=identified(a)&&identified(b);
        return ItemStack.isSameItemSameComponents(bare(a,known),bare(b,known));
    }
    /** The same thing, and either both or neither carrying an identity: the likeness the House looks for first. */
    static boolean exactly(ItemStack a,ItemStack b){return identified(a)==identified(b)&&same(a,b);}
    private static boolean identified(ItemStack s){var data=s.get(DataComponents.CUSTOM_DATA);return data!=null&&data.copyTag().hasUUID(WeaponHistory.ORIGINAL);}
    /** One of a thing without its wear, the clocks on food or the Mother's marks, and without its identity unless {@code known}. */
    private static ItemStack bare(ItemStack s,boolean known){
        var x=FoodGoesOff.asBrought(s.copyWithCount(1));x.remove(DataComponents.DAMAGE);
        var data=x.get(DataComponents.CUSTOM_DATA);if(data==null)return x;
        var tag=data.copyTag();tag.remove(MotherCollection.CARRIER);tag.remove(MotherCollection.CARRIED);if(!known)tag.remove(WeaponHistory.ORIGINAL);
        if(tag.isEmpty())x.remove(DataComponents.CUSTOM_DATA);else x.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        return x;
    }
    /**
     * 0.4.834: the same kind of thing, whatever has been done to it since: a crossbow loaded, a sword given a name, a coat dyed, a box
     * repacked, a bucket filled. Books and maps are what is written in them, two weapons with an identity are the same only if it is the
     * same one, and a House copy is never the thing it copies.
     */
    public static boolean kin(ItemStack a,ItemStack b){
        if(a.getItem()!=b.getItem()&&!(pail(a)&&pail(b))||a.is(Items.WRITTEN_BOOK)||a.is(Items.FILLED_MAP)||copied(a)||copied(b))return false;
        return !identified(a)||!identified(b)||Objects.equals(WeaponHistory.identity(a),WeaponHistory.identity(b));
    }
    private static boolean pail(ItemStack s){return s.getItem() instanceof BucketItem||s.getItem() instanceof SolidBucketItem;}
    private static boolean copied(ItemStack s){var data=s.get(DataComponents.CUSTOM_DATA);return data!=null&&data.copyTag().getBoolean(WeaponHistory.COPY);}
    /** How like an entry a thing has to be to be the one that was put on a list. The likest are looked for first. */
    private enum Like{
        EXACTLY,SAME,KIN;
        boolean of(ItemStack a,ItemStack b){return switch(this){case EXACTLY->exactly(a,b);case SAME->same(a,b);case KIN->kin(a,b);};}
    }
    /** Takes up to {@code count} of {@code s} off a list, and says how many it found. */
    static int take(List<ItemStack> list,ItemStack s,int count){return take(list,s,count,Like.SAME);}
    private static int take(List<ItemStack> list,ItemStack s,int count,Like like){
        int found=0;
        for(var it=list.iterator();it.hasNext()&&found<count;){var e=it.next();if(!like.of(e,s))continue;int n=Math.min(e.getCount(),count-found);e.shrink(n);found+=n;if(e.isEmpty())it.remove();}
        return found;
    }
    /** 0.4.834: what is packed in a box or a bundle. */
    private static List<ItemStack> packed(ItemStack s){
        var out=new ArrayList<ItemStack>();
        var box=s.get(DataComponents.CONTAINER);if(box!=null)box.nonEmptyItemsCopy().forEach(out::add);
        var bundle=s.get(DataComponents.BUNDLE_CONTENTS);if(bundle!=null)bundle.itemsCopy().forEach(out::add);
        return out;
    }
    /** 0.4.834: notes a thing as given by the House and in the manor. The oldest are forgotten first, as with what was carried out. */
    private static void gave(Keep keep,ItemStack s){add(keep.given,s);while(keep.given.size()>CARRIED_LIMIT)keep.given.remove(0);}
    /** 0.4.834: notes a thing as the reader's own and in the manor, and each thing packed in it by itself, for it is theirs once it is taken out. */
    private static void loosen(Keep keep,ItemStack s){add(keep.loose,s);for(var in:packed(s))if(!allowed(in))loosen(keep,in);}
    /** 0.4.834: strikes up to {@code count} of a thing off a list of a reader's own, the likest entry first, and what is packed in it. Says how many there were. */
    private static int strike(List<ItemStack> loose,ItemStack s,int count){
        int found=0;for(var like:Like.values())found+=take(loose,s,count-found,like);
        if(found>0)for(var in:packed(s))strike(loose,in,in.getCount());
        return found;
    }
    /** How much of each thing a reader has on them the House gave them, and how much of it is their own. */
    private record Sorted(Map<ItemStack,Integer> ours,Map<ItemStack,Integer> own){
        int ours(ItemStack s){return ours.getOrDefault(s,0);}
        int own(ItemStack s){return own.getOrDefault(s,0);}
        int rest(ItemStack s){return s.getCount()-ours(s)-own(s);}
    }
    /**
     * Tells what a reader has on them apart by the two lists, leaving aside what {@code past} lets by: first what is exactly like an entry of
     * either, then, of what is left, the same thing whatever has been stamped on it since, and last (0.4.834) whatever is of the same kind.
     * So an outside sword with no identity yet does not take the entry of a listed sword that has one while that sword is there for it.
     * Boxes go before everything else, for what is still packed in one is not what the reader has in hand. What is found is taken off its list.
     */
    private static Sorted sort(ServerPlayer p,List<ItemStack> given,List<ItemStack> loose,java.util.function.Predicate<ItemStack> past,Like... likes){
        var out=new Sorted(new IdentityHashMap<>(),new IdentityHashMap<>());
        for(boolean boxes:new boolean[]{true,false})for(var like:likes)for(boolean theirs:new boolean[]{false,true})for(var c:pockets(p))for(int i=0;i<c.getContainerSize();i++){
            var s=c.getItem(i);if(past.test(s))continue;var in=packed(s);if(in.isEmpty()==boxes)continue;
            int n=take(theirs?loose:given,s,out.rest(s),like);if(n<=0)continue;
            (theirs?out.own:out.ours).merge(s,n,Integer::sum);if(theirs)for(var x:in)strike(loose,x,x.getCount());
        }
        return out;
    }
    /** Adds to a list, topping up stacks of the same thing first. */
    static void add(List<ItemStack> list,ItemStack s){
        var left=s.copy();
        for(var e:list){if(left.isEmpty())return;if(ItemStack.isSameItemSameComponents(e,left)&&e.getCount()<e.getMaxStackSize()){int n=Math.min(left.getCount(),e.getMaxStackSize()-e.getCount());e.grow(n);left.shrink(n);}}
        while(!left.isEmpty()){list.add(left.split(Math.min(left.getCount(),left.getMaxStackSize())));}
    }
    /** Every slot a reader carries things in: the inventory, armour and off hand, the two-by-two crafting grid and the cursor. */
    static List<Container> pockets(ServerPlayer p){
        var cursor=new SimpleContainer(1){
            @Override public ItemStack getItem(int i){return p.containerMenu.getCarried();}
            @Override public void setItem(int i,ItemStack s){p.containerMenu.setCarried(s);}
        };
        return List.of(p.getInventory(),p.inventoryMenu.getCraftSlots(),cursor);
    }

    // ------------------------------------------------------------------ the two pieces in the front hall
    /**
     * 0.4.826: whether this is one of the two pieces the hall keeps readers' things in, the chest of drawers or the stand beside it, on
     * either side of the mirror. Nothing breaks them, moves them or burns them: with either gone, every reader's things in it are out of
     * reach for good, and nothing in the House makes another.
     */
    public static boolean isOfTheHall(BlockPos origin,BlockPos pos){return pos.equals(origin.offset(DRAWERS))||pos.equals(origin.offset(STAND));}
    /** Sets either piece back where it stands if it is not there, as in a manor that lost one before 0.4.826; what stands in its place is dropped. */
    static void keepsTheHall(MinecraftServer server){
        var origin=HouseSavedData.get(server).houseOrigin();if(origin==null)return;
        for(var level:new ServerLevel[]{server.getLevel(HouseDimensions.INTERIOR),server.overworld()}){if(level==null)continue;
            stands(level,origin.offset(DRAWERS),HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS);stands(level,origin.offset(STAND),HouseholdFurnitureBlock.Kind.HALL_STAND);}
    }
    private static void stands(ServerLevel level,BlockPos at,HouseholdFurnitureBlock.Kind kind){
        if(!Chunks.here(level,at))return;
        var there=level.getBlockState(at);
        if(there.getBlock() instanceof HouseholdFurnitureBlock&&there.getValue(HouseholdFurnitureBlock.KIND)==kind)return;
        if(!there.isAir())level.destroyBlock(at,true);
        level.setBlock(at,HouseholdFurnitureBlock.state(kind,Direction.EAST),Block.UPDATE_ALL);
    }

    // ------------------------------------------------------------------ crossing the House's doors
    /**
     * Where a reader is, as the drawers in the hall count it. 0.4.826: the manor is also its doorstep and its yard as they lie inside the
     * House, the room between rooms, and the end of a hall that has grown a step longer. A reader crosses each of those for a tick or
     * more on the way in, at the front door or on their way through the manor, and until now had their things put away there and then,
     * before they had been anywhere near the way on: the rule of 2 November is that it happens where the manor ends.
     */
    public static Where where(ServerPlayer p){
        var dimension=p.level().dimension();
        if(!HouseDimensions.isHouseDimension(dimension))return Where.OUTSIDE;
        return HouseDays.isInManor(p)||dimension.equals(HouseDimensions.BETWEEN)||dimension.equals(HouseDimensions.INTERIOR)&&aboutTheManor(p)?Where.MANOR:Where.BEYOND;
    }
    /** How far above and below the manor the ground round it still counts as its yard. */
    private static final int YARD_REACH=8;
    private static boolean aboutTheManor(ServerPlayer p){
        var data=HouseSavedData.get(p.server);var origin=data.houseOrigin();if(origin==null)return false;
        double x=p.getX(),y=p.getY(),z=p.getZ();
        if(HouseBetweenRoom.isInPocket(origin,x,y,z)||HouseShifts.isInDeepenedHall(origin,x,y,z))return true;
        var at=p.blockPosition();int up=at.getY()-origin.getY();
        if(up<HouseLayout.MIN_Y-YARD_REACH||up>HouseLayout.MAX_Y+YARD_REACH||!HouseDimensionMirror.isNearHouse(origin,at,HouseDimensionMirror.VIEW_RADIUS))return false;
        if(data.isImpossibleDoorRevealed()&&HouseImpossibleHallway.isInsideWalkableVolume(origin,x,y,z))return false;
        return !LabyrinthPlaces.isInStack(origin,at)&&!FinaleArchitecture.contains(origin,at);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.level().isClientSide())return;
        var mode=p.gameMode.getGameModeForPlayer();if(mode==GameType.CREATIVE||mode==GameType.SPECTATOR)return;
        var now=where(p);update(p,now);
        // 0.4.704: the thing on the hall stand is put back for a reader in the manor, after a restart or once the hall has loaded.
        if(now==Where.MANOR&&p.tickCount%20==0){keepsTheHall(p.server);HallStandDisplay.show(p);}
        if(now==Where.OUTSIDE&&p.isAlive()&&p.tickCount%40==0)handBack(p);
    }
    /**
     * 0.4.767: a reader the House is closed to gets their own things back. What a reader carried in goes to the chest of drawers
     * when they cross the hall, and the drawers open only to a hand in the front hall. Every ending puts the reader outside
     * straight from where it ends, never back through the hall, and then keeps them out of every House dimension; the escape
     * also takes the House away for everybody. So at every ending the reader was told their own things were still in the
     * drawers and could never go and get them, the Witness ending's "Your belongings." notwithstanding. Once a reader is
     * outside and the House is shut to them (their story is over, or it has collapsed), the drawer, the thing on the hall
     * stand and its arrows come to them: into their pack while there is room, and the rest at their feet, where it does not
     * despawn and only they can pick it up. 0.4.768: not to a reader who died in the finale ({@link #givesBack}).
     */
    /**
     * 0.4.768, the owner: "The house should keep a dead reader's things." Whether a reader outside the House gets their own
     * things back from it. One who witnessed or escaped does, and so does anybody still living once the House has collapsed,
     * since nobody can go back for them. One who died in the finale does not, in the cell or put out of it, and not when the
     * House goes either: what they left in the drawers and on the hall stand stays with it, as what they carried went to the
     * Mother.
     */
    public static boolean givesBack(io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase phase,boolean collapsed){
        var died=phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.LOCKED_OUT||phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.IMPRISONED;
        if(died)return false;
        return collapsed||phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.WITNESSED||phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.ESCAPED;
    }
    public static void handBack(ServerPlayer p){
        var data=get(p.server);var keep=data.keep(p.getUUID());
        if(keep.drawer.isEmpty()&&keep.kept.isEmpty()&&keep.quiver.isEmpty())return;
        if(!givesBack(io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.phase(p.server,p.getUUID()),HouseSavedData.get(p.server).isCollapsed()))return;
        var theirs=new ArrayList<>(keep.drawer);if(!keep.kept.isEmpty())theirs.add(keep.kept);if(!keep.quiver.isEmpty())theirs.add(keep.quiver);
        keep.drawer.clear();keep.homes.clear();keep.kept=ItemStack.EMPTY;keep.quiver=ItemStack.EMPTY;data.setDirty();
        boolean atFeet=false;
        for(var stack:theirs){
            var s=stack.copy();p.getInventory().add(s);if(s.isEmpty())continue;
            var e=new net.minecraft.world.entity.item.ItemEntity(p.serverLevel(),p.getX(),p.getY()+.2,p.getZ(),s);
            e.setNoPickUpDelay();e.setUnlimitedLifetime();e.setTarget(p.getUUID());p.serverLevel().addFreshEntity(e);atFeet=true;
        }
        p.inventoryMenu.broadcastChanges();
        say(p,atFeet?"Your own things from the chest of drawers are with you again. What you had no room for is at your feet.":"Your own things from the chest of drawers are with you again.");
    }
    /** The reader is now {@code now}: whatever crossing that is, the House does its part. */
    public static void update(ServerPlayer p,Where now){
        var data=get(p.server);var keep=data.keep(p.getUUID());var was=keep.where;if(was==now)return;
        farChest(p,keep);keep.where=now;data.setDirty();
        if(was==null)return;
        // 0.4.704: in from outside the reader keeps everything in the manor; straight past it (a door that opens beyond), both at once.
        if(was==Where.OUTSIDE){enter(p,data,keep);if(now==Where.BEYOND)cross(p,data,keep);}
        else if(now==Where.OUTSIDE){if(was==Where.BEYOND)back(p,keep);leave(p,data,keep);}
        else if(was==Where.MANOR&&now==Where.BEYOND)cross(p,data,keep);
        else if(was==Where.BEYOND)back(p,keep);
    }
    /** 0.4.834: back from beyond the hall. The reader's own things stayed behind, all but the weapon that went along (cross), so whatever else they carry the House gave them there. */
    private static void back(ServerPlayer p,Keep keep){
        for(var c:pockets(p))for(int i=0;i<c.getContainerSize();i++){var s=c.getItem(i);if(!allowed(s)&&!(identified(s)&&keep.loose.stream().anyMatch(x->identified(x)&&kin(x,s))))gave(keep,s);}
    }
    /**
     * In from outside (0.4.704): nothing is taken at the front door. What the House did not provide is the reader's own to hold in the
     * manor (loose), and the House says once where it stops; what the House gave them earlier comes back in as its own (matched exactly
     * first, then by what it is under the House's stamps, docs/NEIGHBOURS.md R7).
     */
    static void enter(ServerPlayer p,HouseKeeping data,Keep keep){
        int own=0;var sorted=sort(p,keep.carried,List.of(),HouseKeeping::allowed,Like.EXACTLY,Like.SAME);
        for(var c:pockets(p))for(int i=0;i<c.getContainerSize();i++){
            var s=c.getItem(i);if(allowed(s))continue;
            int ours=sorted.ours(s),theirs=s.getCount()-ours;if(ours>0)gave(keep,s.copyWithCount(ours));
            if(theirs>0){loosen(keep,s.copyWithCount(theirs));own+=theirs;}
        }
        if(own>0){data.setDirty();say(p,ENTERED);}
    }
    /**
     * From the manor into the rest of the House: the reader's own things go to the drawer (0.4.704: this is where the House takes what
     * was carried in from outside, and remembers the slot each came from, as the front door did before), but their favourite weapon,
     * which passes as their own (docs/NEIGHBOURS.md R7). 0.4.834: and so does what somebody else brought in and left about in the manor.
     */
    static void cross(ServerPlayer p,HouseKeeping data,Keep keep){
        int own=0,others=0;var sorted=sort(p,keep.given,keep.loose,s->passes(p,s),Like.values());
        for(var c:pockets(p))for(int i=0;i<c.getContainerSize();i++){
            var s=c.getItem(i);
            // The favorite goes along, and is noted as it is now: it is the reader's own when they come back with it, whatever they fight with by then.
            if(passes(p,s)){if(!allowed(s)&&strike(keep.loose,s,s.getCount())>0)add(keep.loose,s);continue;}
            int another=leftAbout(p,data,s,sorted.rest(s)),away=sorted.own(s)+another;if(away<=0)continue;
            add(keep.drawer,s.copyWithCount(away));if(c==p.getInventory())keep.homes.add(0,new Home(s,i,away));
            var left=s.copyWithCount(s.getCount()-away);c.setItem(i,left.isEmpty()?ItemStack.EMPTY:left);own+=sorted.own(s);others+=another;
        }
        while(keep.homes.size()>HOMES)keep.homes.remove(keep.homes.size()-1);
        if(own+others>0){data.setDirty();p.inventoryMenu.broadcastChanges();
            say(p,own>0?CROSSED:ANOTHERS);
            p.playNotifySound(SoundEvents.CHISELED_BOOKSHELF_INSERT,SoundSource.PLAYERS,.8F,.8F);}
    }
    /**
     * 0.4.834: how much, up to {@code count}, of a thing that is neither this reader's nor the House's somebody else brought in from outside
     * and left about in the manor. It is struck off their list, for it is in this reader's drawer from now on. What they have on them does
     * not lie about, and of somebody who is away nobody can tell which it is.
     */
    private static int leftAbout(ServerPlayer p,HouseKeeping data,ItemStack s,int count){
        int found=0;
        for(var en:data.keeps.entrySet()){
            if(found>=count)break;
            var keep=en.getValue();var other=keep.loose.isEmpty()?null:p.server.getPlayerList().getPlayer(en.getKey());if(other==null||other==p)continue;
            var about=copies(keep.loose);
            if(keep.where==Where.MANOR)sort(other,copies(keep.given),about,HouseKeeping::allowed,Like.values());
            else if(keep.where==Where.BEYOND)sort(other,List.of(),about,x->!identified(x),Like.EXACTLY);
            int n=strike(about,s,count-found);if(n>0){strike(keep.loose,s,n);found+=n;}
        }
        return found;
    }
    private static List<ItemStack> copies(List<ItemStack> list){var out=new ArrayList<ItemStack>();for(var s:list)out.add(s.copy());return out;}
    /** Out into the world: the reader's own things go with them; what the House gave them is noted, so it comes back in with them. */
    static void leave(ServerPlayer p,HouseKeeping data,Keep keep){
        var sorted=sort(p,keep.given,keep.loose,HouseKeeping::allowed,Like.values());
        for(var c:pockets(p))for(int i=0;i<c.getContainerSize();i++){
            var s=c.getItem(i);if(allowed(s))continue;
            int own=sorted.own(s)+leftAbout(p,data,s,sorted.rest(s));if(s.getCount()>own)add(keep.carried,s.copyWithCount(s.getCount()-own));
        }
        while(keep.carried.size()>CARRIED_LIMIT)keep.carried.remove(0);
        data.setDirty();
        if(!keep.drawer.isEmpty())say(p,"Your own things are still in the chest of drawers in the Navidsons' front hall.");
    }

    // ------------------------------------------------------------------ the drawers
    @SubscribeEvent public static void use(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator())return;
        if(!p.level().dimension().equals(HouseDimensions.INTERIOR))return;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return;
        var s=p.level().getBlockState(e.getPos());if(!s.is(HouseBlocks.HOUSEHOLD_FURNITURE.get()))return;
        var kind=s.getValue(HouseholdFurnitureBlock.KIND);
        if(e.getPos().equals(origin.offset(STAND))&&kind==HouseholdFurnitureBlock.Kind.HALL_STAND){
            e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
            if(e.getHand()==InteractionHand.MAIN_HAND)stand(p,e.getPos());
            return;
        }
        if(!e.getPos().equals(origin.offset(DRAWERS))||kind!=HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS)return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(e.getHand()==InteractionHand.MAIN_HAND)open(p,e.getPos());
    }

    // ------------------------------------------------------------------ the hall stand (0.4.704)
    /** Arrows go in with a bow or a crossbow left on the stand. */
    static boolean quivered(ItemStack kept){return kept.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem;}
    /** A thing's name as said in a line: its own name if it has been given one, else the game's, as a word in a sentence. */
    public static String name(ItemStack s){
        var n=s.getHoverName().getString();return s.has(DataComponents.CUSTOM_NAME)?n:n.toLowerCase(Locale.ROOT);
    }
    /**
     * A hand on the hall stand. Holding something: one of it goes on the stand (what was there comes back first); arrows go in with a
     * bow or crossbow already there. Empty-handed: what is on it comes back. The reader's own things are loose while they hold them in
     * the manor and struck off it while they stand on the stand, so the drawer and the stand never count one thing twice.
     */
    public static void stand(ServerPlayer p,BlockPos at){
        var data=get(p.server);var keep=data.keep(p.getUUID());var held=p.getMainHandItem();
        if(!held.isEmpty()&&held.is(ItemTags.ARROWS)&&quivered(keep.kept)){
            var arrows=held.copy();held.setCount(0);
            if(!keep.quiver.isEmpty())giveBack(p,keep,keep.quiver);
            keep.quiver=arrows;if(!allowed(arrows))strike(keep.loose,arrows,arrows.getCount());
            say(p,String.format(Locale.ROOT,STAND_ARROWS,name(keep.kept)));
        }else if(held.isEmpty()){
            if(keep.kept.isEmpty()){say(p,STAND_EMPTY);return;}
            var back=keep.kept;keep.kept=ItemStack.EMPTY;
            say(p,String.format(Locale.ROOT,STAND_TAKEN,name(back)));
            giveBack(p,keep,back);
            if(!keep.quiver.isEmpty()){var q=keep.quiver;keep.quiver=ItemStack.EMPTY;giveBack(p,keep,q);}
        }else{
            var one=held.split(1);if(!allowed(one))strike(keep.loose,one,1);
            var old=keep.kept;var oldQuiver=keep.quiver;keep.kept=one;keep.quiver=ItemStack.EMPTY;
            if(old.isEmpty())say(p,String.format(Locale.ROOT,STAND_LEFT,name(one)));
            else{say(p,String.format(Locale.ROOT,STAND_SWAPPED,name(old),name(one)));giveBack(p,keep,old);}
            if(!oldQuiver.isEmpty())giveBack(p,keep,oldQuiver);
        }
        data.setDirty();p.inventoryMenu.broadcastChanges();
        p.serverLevel().playSound(null,at,SoundEvents.CHISELED_BOOKSHELF_INSERT,SoundSource.BLOCKS,.5F,1.2F);
        HallStandDisplay.show(p);
    }
    /** Back into the reader's hand if it is empty, else their pockets, else at their feet; their own again, loose in the manor. */
    static void giveBack(ServerPlayer p,Keep keep,ItemStack s){
        if(s.isEmpty())return;
        if(!allowed(s))loosen(keep,s.copy());
        if(p.getMainHandItem().isEmpty())p.setItemInHand(InteractionHand.MAIN_HAND,s);
        else if(!p.getInventory().add(s))p.drop(s,false);
    }
    /**
     * At the cell door (0.4.704, FinaleController.start): the thing on the hall stand, and its arrows, come to the reader's hand. It
     * is made theirs to wound with whatever it is (WeaponHistory.keepsake), so it is the one the Minotaur answers to. Empty if
     * nothing was left on the stand.
     */
    public static ItemStack handOver(ServerPlayer p){
        var data=get(p.server);var keep=data.keep(p.getUUID());if(keep.kept.isEmpty())return ItemStack.EMPTY;
        var thing=keep.kept;var quiver=keep.quiver;keep.kept=ItemStack.EMPTY;keep.quiver=ItemStack.EMPTY;data.setDirty();
        io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.keepsake(p,thing);
        var given=thing.copy();
        if(p.getMainHandItem().isEmpty())p.setItemInHand(InteractionHand.MAIN_HAND,thing);
        else if(!p.getInventory().add(thing)){var held=p.getMainHandItem();p.setItemInHand(InteractionHand.MAIN_HAND,thing);if(!p.getInventory().add(held))p.drop(held,false);}
        if(!quiver.isEmpty()&&!p.getInventory().add(quiver))p.drop(quiver,false);
        p.inventoryMenu.broadcastChanges();say(p,String.format(Locale.ROOT,HANDED,name(given)));
        HallStandDisplay.show(p);
        return given;
    }
    /** Opens the reader's own drawer: only their things, and only theirs to take. */
    public static void open(ServerPlayer p,BlockPos at){
        var view=new View(p,at);
        p.openMenu(new SimpleMenuProvider((id,inv,pl)->new Drawer(id,inv,view),Component.literal("Kept for you")));
        view.tell();
        p.playNotifySound(SoundEvents.CHISELED_BOOKSHELF_PICKUP,SoundSource.BLOCKS,.7F,.9F);
    }
    /**
     * The drawer's six rows (0.4.267), with three buttons beside them on the reader's screen: take everything back, and turn the
     * drawer's pages. The buttons arrive as vanilla menu-button clicks, so nothing but the drawer's own reader can press them.
     */
    public static final class Drawer extends ChestMenu {
        private final View view;
        Drawer(int id,Inventory inv,View view){super(MenuType.GENERIC_9x6,id,inv,view,6);this.view=view;}
        public View view(){return view;}
        @Override public boolean clickMenuButton(Player p,int button){
            // The button packet is handled only while the menu is still valid for its player (vanilla checks it first).
            if(!(p instanceof ServerPlayer reader)||reader!=view.reader)return false;
            switch(button){
                case RETRIEVE->retrieve(reader,view);
                case PREVIOUS->view.turn(-1);
                case NEXT->view.turn(1);
                default->{return false;}
            }
            broadcastChanges();return true;
        }
    }
    /**
     * Everything in the drawer back into the reader's pockets (0.4.267, the owner: "Add 'retrieve belongings', restore equipment to its
     * previous slots where possible"). Each thing goes back to the slot it was taken from if that slot is empty, or holds the same thing
     * with room (armour only to its own place); then to the inventory's free room; what still will not fit stays in the drawer. What
     * comes out is loose, as if taken by hand. True if the drawer is empty after.
     */
    public static boolean retrieve(ServerPlayer p,@Nullable View view){
        var data=get(p.server);var keep=data.keep(p.getUUID());var inv=p.getInventory();int moved=0;
        var left=new ArrayList<ItemStack>();
        for(var stack:keep.drawer){
            var s=stack.copy();
            for(var home:keep.homes){
                if(s.isEmpty())break;if(home.count<=0||!same(home.like,s)||!fits(p,home.slot,s))continue;
                var there=inv.getItem(home.slot);int room;
                if(there.isEmpty())room=s.getMaxStackSize();
                else if(ItemStack.isSameItemSameComponents(there,s))room=there.getMaxStackSize()-there.getCount();
                else continue;
                int n=Math.min(Math.min(room,home.count),s.getCount());if(n<=0)continue;
                if(there.isEmpty())inv.setItem(home.slot,s.copyWithCount(n));else there.grow(n);
                s.shrink(n);home.count-=n;moved+=n;if(!allowed(stack))loosen(keep,stack.copyWithCount(n));
            }
            if(!s.isEmpty()){int before=s.getCount();inv.add(s);int n=before-s.getCount();if(n>0){moved+=n;if(!allowed(stack))loosen(keep,stack.copyWithCount(n));}}
            if(!s.isEmpty())left.add(s);
        }
        keep.drawer.clear();keep.drawer.addAll(left);keep.homes.removeIf(h->h.count<=0);data.setDirty();
        p.inventoryMenu.broadcastChanges();if(view!=null)view.refresh();
        if(moved>0){
            say(p,left.isEmpty()?"Your things are back where you carried them.":"What would not fit is still in the drawer.");
            p.playNotifySound(SoundEvents.CHISELED_BOOKSHELF_PICKUP_ENCHANTED,SoundSource.BLOCKS,.7F,.9F);
        }else if(!left.isEmpty())say(p,"There is no room on you for any of it.");
        return left.isEmpty();
    }
    /** Whether a thing may go back into an inventory slot: anything to the pockets and the off hand, armour only to its own place. */
    static boolean fits(ServerPlayer p,int slot,ItemStack s){
        if(slot<0||slot>=p.getInventory().getContainerSize())return false;
        if(slot>=Inventory.INVENTORY_SIZE&&slot<Inventory.INVENTORY_SIZE+4){var to=p.getEquipmentSlotForItem(s);return to.getType()==EquipmentSlot.Type.HUMANOID_ARMOR&&to.getIndex()==slot-Inventory.INVENTORY_SIZE;}
        return true;
    }
    /**
     * A reader's drawer as a chest's six rows. Every change is written straight back: what leaves the drawer is noted as loose (if the
     * House would not have let it in), and what is put back is struck off the loose list. A drawer of more than six rows turns in pages
     * of six (0.4.267); the pages before and after the open one are kept as they are.
     */
    public static final class View extends SimpleContainer {
        private final ServerPlayer reader;private final BlockPos at;private final HouseKeeping data;private final Keep keep;
        private final List<ItemStack> before=new ArrayList<>(),after=new ArrayList<>();private List<ItemStack> last;private int page;
        View(ServerPlayer reader,BlockPos at){
            super(SHOWN);this.reader=reader;this.at=at;data=get(reader.server);keep=data.keep(reader.getUUID());
            refresh();
        }
        /** The open page (from 0) and how many there are. */
        public int page(){return page;}
        public int pages(){return Math.max(1,(keep.drawer.size()+SHOWN-1)/SHOWN);}
        /** Lays the open page out again from the drawer as it stands, without counting that as the reader's doing. */
        void refresh(){
            last=null;page=Math.max(0,Math.min(page,pages()-1));before.clear();after.clear();
            for(int i=0;i<SHOWN;i++)super.setItem(i,ItemStack.EMPTY);
            for(int i=0;i<keep.drawer.size();i++){var s=keep.drawer.get(i).copy();int k=i-page*SHOWN;if(k<0)before.add(s);else if(k<SHOWN)super.setItem(k,s);else after.add(s);}
            last=snapshot();tell();
        }
        void turn(int by){int next=Math.max(0,Math.min(page+by,pages()-1));if(next==page)return;page=next;refresh();reader.playNotifySound(SoundEvents.CHISELED_BOOKSHELF_PICKUP,SoundSource.BLOCKS,.4F,1.2F);}
        /** Tells the reader's screen which page is open, how many there are and how many stacks the drawer holds. */
        void tell(){if(reader.containerMenu instanceof Drawer d&&d.view==this)io.github.knaitoe.theoldesthouse.network.HousePackets.send(reader,new io.github.knaitoe.theoldesthouse.network.KeptStatePayload(d.containerId,page,pages(),keep.drawer.size()));}
        private List<ItemStack> snapshot(){var out=new ArrayList<ItemStack>();for(int i=0;i<getContainerSize();i++)if(!getItem(i).isEmpty())out.add(getItem(i).copy());return out;}
        @Override public void setChanged(){
            super.setChanged();if(last==null)return;var now=snapshot();
            for(var s:merge(last)){int after=count(now,s);if(after<s.getCount()&&!allowed(s))loosen(keep,s.copyWithCount(s.getCount()-after));}
            for(var s:merge(now)){int before=count(last,s);if(s.getCount()>before)strike(keep.loose,s,s.getCount()-before);}
            keep.drawer.clear();for(var s:before)keep.drawer.add(s.copy());for(var s:now)keep.drawer.add(s.copy());for(var s:after)keep.drawer.add(s.copy());
            last=now;data.setDirty();tell();
        }
        private static List<ItemStack> merge(List<ItemStack> list){var out=new ArrayList<ItemStack>();for(var s:list){boolean found=false;for(var o:out)if(same(o,s)){o.grow(s.getCount());found=true;break;}if(!found)out.add(s.copyWithCount(s.getCount()));}return out;}
        private static int count(List<ItemStack> list,ItemStack s){int n=0;for(var o:list)if(same(o,s))n+=o.getCount();return n;}
        @Override public boolean stillValid(Player p){return p==reader&&p.level().dimension().equals(HouseDimensions.INTERIOR)&&p.distanceToSqr(at.getCenter())<=64;}
        @Override public void stopOpen(Player p){p.level().playSound(null,at,SoundEvents.CHISELED_BOOKSHELF_INSERT,SoundSource.BLOCKS,.6F,.8F);}
    }

    // ------------------------------------------------------------------ things set down in the manor
    /**
     * Own things dropped in the manor, by item entity, with whose they are: picked up past the hall, they go back to that drawer. The
     * reader's favourite weapon is followed too: picked up past the hall by its own reader while it is still their favourite, it stays
     * with them as their own; picked up by anybody else, or once it is no longer the favourite, it is like their other things.
     */
    private static final String SET_DOWN="HouseSetDownBy";
    /**
     * 0.4.767: whose it is goes with the dropped thing itself and is saved with it. It was kept in memory by the item's id, so
     * after a restart the thing was nobody's: picked up, it was no longer counted among its reader's own, and the hall let it
     * past; picked up beyond the hall by somebody else, it was theirs.
     */
    public static void clearAll(){FAR_CHEST.clear();}
    @SubscribeEvent public static void tossed(ItemTossEvent e){
        if(!(e.getPlayer() instanceof ServerPlayer p)||p.level().isClientSide())return;
        var s=e.getEntity().getItem();if(allowed(s)||where(p)!=Where.MANOR)return;
        var keep=of(p);int ours=take(copies(keep.given),s,s.getCount());if(strike(keep.loose,s,s.getCount()-ours)<=0)return;
        get(p.server).setDirty();e.getEntity().getPersistentData().putUUID(SET_DOWN,p.getUUID());
    }
    @SubscribeEvent public static void pickup(ItemEntityPickupEvent.Pre e){
        if(!(e.getPlayer() instanceof ServerPlayer p)||p.level().isClientSide())return;
        var item=e.getItemEntity();var marked=item.getPersistentData();if(!marked.hasUUID(SET_DOWN))return;var owner=marked.getUUID(SET_DOWN);
        var data=get(p.server);
        if(where(p)==Where.BEYOND&&!(owner.equals(p.getUUID())&&favourite(p,item.getItem()))){
            e.setCanPickup(TriState.FALSE);add(data.keep(owner).drawer,item.getItem());item.discard();marked.remove(SET_DOWN);data.setDirty();
            say(p,"The House takes it back to the chest of drawers in the front hall.");return;
        }
        marked.remove(SET_DOWN);loosen(data.keep(p.getUUID()),item.getItem());data.setDirty();
    }

    // ------------------------------------------------------------------ a chest that opens outside
    /** 0.4.834: what was in the ender chest a reader in the manor has open, when they opened it. */
    private static final Map<UUID,List<ItemStack>> FAR_CHEST=new HashMap<>();
    @SubscribeEvent public static void opened(PlayerContainerEvent.Open e){
        if(e.getEntity() instanceof ServerPlayer p&&counted(p)&&e.getContainer() instanceof ChestMenu menu&&menu.getContainer()==p.getEnderChestInventory())FAR_CHEST.put(p.getUUID(),inFarChest(p));
    }
    @SubscribeEvent public static void closed(PlayerContainerEvent.Close e){if(e.getEntity() instanceof ServerPlayer p)farChest(p,of(p));}
    private static List<ItemStack> inFarChest(ServerPlayer p){return View.merge(p.getEnderChestInventory().getItems().stream().filter(s->!s.isEmpty()).toList());}
    /**
     * 0.4.834: what a reader has taken out of an ender chest in the manor came from outside past the front door, and is theirs. What they
     * have laid in it has gone out into the world that way, and is noted as if they had carried it ({@link #leave}).
     */
    private static void farChest(ServerPlayer p,Keep keep){
        var was=FAR_CHEST.remove(p.getUUID());if(was==null)return;var now=inFarChest(p);
        for(var s:was){int out=s.getCount()-View.count(now,s);if(out>0&&!allowed(s))loosen(keep,s.copyWithCount(out));}
        for(var s:now){int in=s.getCount()-View.count(was,s);if(in<=0||allowed(s))continue;int ours=take(keep.given,s,in),own=strike(keep.loose,s,in-ours);if(in>own)add(keep.carried,s.copyWithCount(in-own));}
        get(p.server).setDirty();
    }

    // ------------------------------------------------------------------ things made in the manor
    /** Whether the House keeps count of this reader's things now: in the manor, and not in a mode that is left alone. */
    private static boolean counted(ServerPlayer p){var mode=p.gameMode.getGameModeForPlayer();return mode!=GameType.CREATIVE&&mode!=GameType.SPECTATOR&&of(p).where==Where.MANOR;}
    /** 0.4.834: what a reader makes in the manor of anything of their own is theirs, and what it was made of is gone. Made of the House's things it is the House's. */
    @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!counted(p))return;
        var keep=of(p);boolean own=false,ours=false;
        for(int i=0;i<e.getInventory().getContainerSize();i++){
            var s=e.getInventory().getItem(i);if(allowed(s))continue;
            if(take(keep.given,s,1)>0){ours=true;continue;}
            if(strike(keep.loose,s,1)<=0)continue;
            own=true;
        }
        var made=e.getCrafting();if(allowed(made))return;
        if(own)loosen(keep,made.copy());else if(ours)gave(keep,made);
        get(p.server).setDirty();
    }
    /** 0.4.834: and what they take out of a furnace there. */
    @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!counted(p)||allowed(e.getSmelting()))return;
        loosen(of(p),e.getSmelting().copy());get(p.server).setDirty();
    }
    /** On the action bar, as the House's other lines are. */
    static void say(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}

    // ------------------------------------------------------------------ saving
    private static ListTag write(List<ItemStack> list,HolderLookup.Provider r){var out=new ListTag();for(var s:list)if(!s.isEmpty())out.add(s.save(r));return out;}
    private static void read(ListTag tag,List<ItemStack> into,HolderLookup.Provider r){for(int i=0;i<tag.size();i++){var s=ItemStack.parseOptional(r,tag.getCompound(i));if(!s.isEmpty())into.add(s);}}
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider r){
        var all=new CompoundTag();
        for(var en:keeps.entrySet()){var k=en.getValue();var t=new CompoundTag();
            t.put("Drawer",write(k.drawer,r));t.put("Loose",write(k.loose,r));t.put("Carried",write(k.carried,r));t.put("Given",write(k.given,r));if(k.where!=null)t.putString("Where",k.where.name());
            if(!k.kept.isEmpty())t.put("Kept",k.kept.save(r));if(!k.quiver.isEmpty())t.put("Quiver",k.quiver.save(r));
            var homes=new ListTag();for(var h:k.homes){if(h.count<=0)continue;var e=new CompoundTag();e.put("Item",h.like.save(r));e.putInt("Slot",h.slot);e.putInt("Count",h.count);homes.add(e);}t.put("Homes",homes);
            all.put(en.getKey().toString(),t);}
        tag.put("Readers",all);return tag;
    }
    public static HouseKeeping load(CompoundTag tag,HolderLookup.Provider r){
        var data=new HouseKeeping();var all=tag.getCompound("Readers");
        for(var key:all.getAllKeys()){UUID id;try{id=UUID.fromString(key);}catch(IllegalArgumentException ex){continue;}
            var t=all.getCompound(key);var k=data.keep(id);
            read(t.getList("Drawer",Tag.TAG_COMPOUND),k.drawer,r);read(t.getList("Loose",Tag.TAG_COMPOUND),k.loose,r);read(t.getList("Carried",Tag.TAG_COMPOUND),k.carried,r);read(t.getList("Given",Tag.TAG_COMPOUND),k.given,r);
            if(t.contains("Where"))try{k.where=Where.valueOf(t.getString("Where"));}catch(IllegalArgumentException ex){k.where=null;}
            k.kept=ItemStack.parseOptional(r,t.getCompound("Kept"));k.quiver=ItemStack.parseOptional(r,t.getCompound("Quiver"));
            var homes=t.getList("Homes",Tag.TAG_COMPOUND);for(int i=0;i<homes.size();i++){var e=homes.getCompound(i);var like=ItemStack.parseOptional(r,e.getCompound("Item"));if(!like.isEmpty()&&e.getInt("Count")>0)k.homes.add(new Home(like,e.getInt("Slot"),e.getInt("Count")));}}
        return data;
    }
}
