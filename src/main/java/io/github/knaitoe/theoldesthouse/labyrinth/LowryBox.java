package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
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
 * It is kept with the stay. Each morning Odile sets out a share for everyone from it, the boy first and her own to Walt, and at midday the
 * camp eats. A reader can give a person something to eat, or take a person's share, or take more from the box; what they take, and whether
 * anyone saw, is recorded.
 */
public final class LowryBox {
    private LowryBox(){}
    /** What the camp's machine held, by kind (LowryThings.Food): twelve crackers, twelve packets of peanuts, six candy bars, ten sodas. */
    public static final int[] STOCK={12,12,6,10};
    /** How far into the day everyone eats the share set out that morning. */
    public static final int EAT_AT=2400;
    /** On the item displays that show a person's share in their lap; each also carries this followed by whose it is. */
    public static final String SHARE_TAG="LowryShare";
    /** How many of the Ashby six there are: their indexes in LowryPeople are 0 to 5. */
    static final int SIX=6;
    /** Where a person's own gauge starts. */
    static final int NEED=16;
    /** The Ashby camp's machine, by its index in LowrySite.MACHINES. */
    static final int ASHBY_MACHINE=2;
    /** 0.4.775: each camp's machine, by camp (LowryPeople.Camp's order), and how many people each camp feeds from its box. */
    static final int[] MACHINE_OF={ASHBY_MACHINE,1,3,0},MEMBERS={SIX,6,5,4};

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
    /** For tests: one of the Ashby six's own gauge, or -1. */
    public static int need(BlockPos b,int who){var r=UntilEvening.run(b);return r==null||who<0||who>=SIX?-1:r.need[who];}
    /** For tests: sets one of the Ashby six's own gauge. */
    public static void need(BlockPos b,int who,int n){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<SIX)r.need[who]=Math.max(0,Math.min(LowryHunger.MAX,n));}
    /** For tests: what is in one of the Ashby six's lap, copied. */
    public static List<ItemStack> share(BlockPos b,int who){
        var r=UntilEvening.run(b);if(r==null||who<0||who>=SIX)return List.of();
        var out=new ArrayList<ItemStack>();for(var s:r.share.get(who))out.add(s.copy());return out;
    }
    /** For tests: a copy's box, or null before day 4 or if it is not running. */
    public static @Nullable Container box(BlockPos b){var r=UntilEvening.run(b);return r==null?null:r.box;}
    /** For tests: a camp's box (0.4.775), or null before day 4 or if the copy is not running. */
    public static @Nullable Container box(BlockPos b,LowryPeople.Camp c){var r=UntilEvening.run(b);return r==null?null:stock(r,c);}
    static @Nullable Stock stock(UntilEvening.Run r,LowryPeople.Camp c){return c==LowryPeople.Camp.ASHBY?r.box:c.ordinal()<r.others.length?r.others[c.ordinal()]:null;}
    /** For tests: whether a reader is caught and down until the dawn. */
    public static boolean down(BlockPos b,UUID id){var r=UntilEvening.run(b);return r!=null&&r.down.contains(id);}
    static ItemStack lent(ItemStack s,long run){CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putLong(LowryThings.LENT,run));return s;}

    /** From the dawn into day 4: the box filled from the camp's machine (0.4.775: what is left in it), once, and set in its cell, and every machine broken open. Called again
     * whenever the stay is past day 4, so a stay brought back or a copy built again has them as they were. */
    static void breakOpen(ServerLevel l,UntilEvening.Run r){
        var kinds0=LowryThings.Food.values();
        for(var c:LowryPeople.Camp.values()){
            if(c==LowryPeople.Camp.ASHBY||c==LowryPeople.Camp.NONE||r.others[c.ordinal()]!=null)continue;
            var box=new Stock(r.id);var left=r.stock[MACHINE_OF[c.ordinal()]];
            for(int i=0;i<kinds0.length;i++)if(left[i]>0)box.addItem(lent(LowryThings.food(kinds0[i],left[i]),r.id));
            r.others[c.ordinal()]=box;
        }
        for(int i=1;i<LowrySite.BOXES.size();i++){
            var cell=r.base.offset(LowrySite.BOXES.get(i));if(!Chunks.here(l,cell))continue;
            var one=LowryBlock.of(LowryBlock.Kind.BOX,LowrySite.BOX_FACING.get(i),0);if(!l.getBlockState(cell).equals(one))l.setBlock(cell,one,Block.UPDATE_CLIENTS);
        }
        if(r.box==null){
            r.box=new Stock(r.id);var kinds=LowryThings.Food.values();
            var left=r.stock[ASHBY_MACHINE];
            for(int i=0;i<kinds.length;i++)if(left[i]>0)r.box.addItem(lent(LowryThings.food(kinds[i],left[i]),r.id));
        }
        var at=r.base.offset(LowrySite.BOX);if(!Chunks.here(l,at))return;
        var want=LowryBlock.of(LowryBlock.Kind.BOX,Direction.EAST,0);
        if(!l.getBlockState(at).equals(want))l.setBlock(at,want,Block.UPDATE_CLIENTS);
        for(var m:LowrySite.MACHINES)for(var c:new BlockPos[]{r.base.offset(m),r.base.offset(m).above()}){
            var s=l.getBlockState(c);if(LowryBlock.stage(s)==0)l.setBlock(c,s.setValue(LowryBlock.STAGE,1),Block.UPDATE_CLIENTS);
        }
    }
    /** 0.4.775: at each dawn after the one that filled them, each other camp eats a share from its own box for each of its people. */
    static void eatOthers(UntilEvening.Run r){
        int n=r.day<4?2:1;
        for(var c:LowryPeople.Camp.values()){
            if(c==LowryPeople.Camp.ASHBY||c==LowryPeople.Camp.NONE)continue;var box=r.others[c.ordinal()];if(box==null)continue;
            for(int i=0;i<n*LowryDeaths.living(r,c,MEMBERS[c.ordinal()]);i++)if(take(box).isEmpty())break;
        }
    }
    /** 0.4.775: a reader caught at another camp's box ({@code w}, who saw, as LowryPeople.seenBy gives it): beaten down where they stand,
     * told so, and laid across their own chair in the dark until the dawn; own "Caught" counts it, and the camp is owed a morning's ration.
     * On day 19 they are beaten and no more. */
    static void caught(ServerPlayer p,UntilEvening.Run r,LowryPeople.Camp c,int w){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        own.putInt("Caught",own.getInt("Caught")+1);LowryPeople.witnessed(p,r.base,own,w);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        // The final review of part 5: day 19 has no night to be held down until, and no morning to be owed.
        boolean held=r.day<UntilEvening.LAST;if(held){r.owed.add(c);r.down.add(p.getUUID());}
        for(int i=0;i<3;i++)r.blows.add(new long[]{r.now+i*9,p.blockPosition().asLong()});blows(p.serverLevel(),r);
        p.displayClientMessage(Component.literal(LowryTexts.BEATEN),true);
        if(held&&!p.hasDisconnected())UntilEvening.down(p.serverLevel(),r,p);
        UntilEvening.save(p.serverLevel(),r);
    }
    /** The final review of part 5: who sees a reader at another camp's box. By night from day 4 that camp keeps a sentry by it, its first
     * living person in cast order; otherwise as LowryPeople.seenBy gives it. */
    static int sees(ServerPlayer p,UntilEvening.Run r,LowryPeople.Camp c){
        if(r.nightAt>=0&&r.day>=2)for(int w=0;w<LowryPeople.CAST;w++)if(LowryPeople.camp(w)==c&&!LowryDeaths.gone(r,w))return w;
        return LowryPeople.seenBy(p.serverLevel(),r.base,p);
    }
    /** Whether a sight at another camp's box is a catch: only one of Lowry's people not of Ashby catches a reader; a fellow reader, or one
     * of the reader's own camp, only sees. */
    static boolean catches(int w){return w>=0&&LowryPeople.camp(w)!=LowryPeople.Camp.ASHBY;}
    /** The blows due by now, heard where they land. */
    static void blows(ServerLevel l,UntilEvening.Run r){
        for(var it=r.blows.iterator();it.hasNext();){var b=it.next();if(r.now<b[0])continue;it.remove();l.playSound(null,BlockPos.of(b[1]),LowryRegistry.BLOW.get(),net.minecraft.sounds.SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);}
    }
    /** 0.4.775: a morning owed for a theft, at the dawn into days 4 to 17: nothing is set out, and the camp's day, its living and its
     * {@code readers} readers, goes from its box to the camp stolen from. True when the morning was owed. */
    static boolean owe(UntilEvening.Run r,int readers){
        if(r.box==null||r.day<2||r.day>=UntilEvening.LAST||r.owed.isEmpty())return false;
        int n=r.day<4?2:1;var to=stock(r,r.owed.remove(0));
        for(int i=0;i<n*(LowryDeaths.living(r,LowryPeople.Camp.ASHBY,SIX)+readers);i++){var s=take(r.box);if(s.isEmpty())break;if(to!=null)to.addItem(s);}
        r.hungry=r.day;return true;
    }
    /**
     * The morning ration as Odile sets it out, on days 4 to 17 (indexes 2 to 6): two things each on days 4 and 7, one from day 10. Shares
     * are filled in turn, each thing from the kind there is most of: Daniel, Mrs. Tran, Walt, the readers there (by the roll), Benny, Ro, and
     * Odile last, whose share is set in Walt's lap. A share the box cannot fill is short, or missing. Returns the readers' shares, for the
     * caller to put in their hands. 0.4.788: no longer at the dawn, but when no reader has set it (LowryRation).
     */
    static Map<UUID,List<ItemStack>> ration(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> woken){
        var got=new LinkedHashMap<UUID,List<ItemStack>>();
        if(r.box==null||r.day<2||r.day>=UntilEvening.LAST)return got;
        int n=r.day<4?2:1;
        // 0.4.776: the dead get no share (LowryDeaths).
        fill(r,LowryPeople.DANIEL,n);fill(r,LowryPeople.TRAN,n);fill(r,LowryPeople.WALT,n);
        for(var p:woken){var mine=new ArrayList<ItemStack>();for(int i=0;i<n;i++){var s=take(r.box);if(s.isEmpty())break;mine.add(s);}got.put(p.getUUID(),mine);}
        fill(r,LowryPeople.BENNY,n);fill(r,LowryPeople.RO,n);
        // Odile's own share goes to Walt, while she lives.
        if(!LowryDeaths.gone(r,LowryPeople.ODILE))fill(r,LowryPeople.WALT,n);
        shares(l,r);
        return got;
    }
    /** 0.4.788 (LowryRation): without Odile, a morning nobody set: the living six, hungriest first (cast order between equals), take one
     * thing each in turn, {@code n} times round, while the box lasts. */
    static void hungriest(UntilEvening.Run r,int n){
        if(r.box==null)return;
        var order=new ArrayList<Integer>();for(int w=0;w<SIX;w++)if(!LowryDeaths.gone(r,w))order.add(w);
        order.sort(java.util.Comparator.comparingInt(w->r.need[w]));
        for(int k=0;k<n;k++)for(int w:order){var s=take(r.box);if(s.isEmpty())return;r.share.get(w).add(s);}
    }
    private static void fill(UntilEvening.Run r,int who,int n){
        if(LowryDeaths.gone(r,who))return;
        for(int i=0;i<n;i++){var s=take(r.box);if(s.isEmpty())return;r.share.get(who).add(s);}
    }
    /** One of the Ashby six eats what is in their lap: their gauge rises by its nourishment, to the most there is, and the lap is empty.
     * 0.4.788: not one of the dying, who is past eating (LowryHours). */
    static void eat(UntilEvening.Run r,int who){
        var lap=r.share.get(who);if(lap.isEmpty()||r.dying.containsKey(who))return;
        int n=0;for(var s:lap){var food=s.get(DataComponents.FOOD);if(food!=null)n+=food.nutrition()*s.getCount();}
        r.need[who]=Math.min(LowryHunger.MAX,r.need[who]+n);lap.clear();
    }
    /** Every lap holding a share shows it, and no other: a display each, made where it is missing and let go where the lap is empty; 0.4.826:
     * or is not there any more, so nothing is left in the air over an empty chair. */
    static void shares(ServerLevel l,UntilEvening.Run r){
        var have=new Display.ItemDisplay[SIX];var st=UntilEvening.state(r);
        for(var d:l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(r.base,UntilEvening.PLACE),d->d.getTags().contains(SHARE_TAG))){
            int w=whose(d);var at=w<0?null:lap(r,st,w);
            if(at==null||have[w]!=null||d.position().distanceToSqr(at)>.01)d.discard();else have[w]=d;
        }
        for(int w=0;w<SIX;w++){
            var at=have[w]!=null?null:lap(r,st,w);if(at==null||!Chunks.here(l,BlockPos.containing(at)))continue;
            var d=EntityType.ITEM_DISPLAY.create(l);if(d==null)continue;
            var t=d.saveWithoutId(new CompoundTag());
            t.put("item",r.share.get(w).get(0).copyWithCount(1).save(l.registryAccess()));t.putString("item_display","fixed");
            var tr=new CompoundTag();tr.put("scale",floats(.38f,.38f,.38f));tr.put("translation",floats(0,0,0));tr.put("left_rotation",floats(0,0,0,1));tr.put("right_rotation",floats(0,0,0,1));
            t.put("transformation",tr);d.load(t);d.moveTo(at.x,at.y,at.z,LowryPeople.spot(st,w).yaw(),-90);
            d.addTag(SHARE_TAG);d.addTag(SHARE_TAG+w);l.addFreshEntity(d);
        }
    }
    /** How far above a seat's foot a lap is. */
    private static final double LAP=.62;
    /** 0.4.826: where the share of one of the six shows, in their lap as they sit or lie across their chair now; null with none, or with
     * them out of the chair: beaten down, run to hide, asleep on the floor, or up in a scene. */
    private static @Nullable Vec3 lap(UntilEvening.Run r,LowryPeople.State st,int w){
        if(r.share.get(w).isEmpty()||LowryBlows.inScene(r,w))return null;
        var spot=LowryPeople.spot(st,w);var c=LowryPeople.cell(r.day,w);
        if(spot==null||c==null||Math.floor(spot.at().x)!=c[0]||Math.floor(spot.at().z)!=c[1])return null;
        double yaw=Math.toRadians(spot.yaw());return spot.at().add(r.base.getX()-Math.sin(yaw)*.22,r.base.getY()+LAP,r.base.getZ()+Math.cos(yaw)*.22);
    }
    private static int whose(Display.ItemDisplay d){for(int w=0;w<SIX;w++)if(d.getTags().contains(SHARE_TAG+w))return w;return -1;}
    private static ListTag floats(float... v){var list=new ListTag();for(float f:v)list.add(FloatTag.valueOf(f));return list;}

    /**
     * A reader holding something of the terminal's puts one into a person's hand. One of the Ashby six eats it at once (their gauge rises
     * by its nourishment, to the most there is); anyone else's is recorded only. Either way they thank the reader, and own "Fed" counts
     * it by who. False if the reader's hand holds nothing of the terminal's.
     */
    static boolean give(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        var hand=p.getMainHandItem();if(!LowryHunger.terminalFood(hand,r.id))return false;
        int who=LowryPeople.who(a);var one=hand.split(1);
        if(who>=0&&who<SIX){var food=one.get(DataComponents.FOOD);r.need[who]=Math.min(LowryHunger.MAX,r.need[who]+(food==null?0:food.nutrition()));}
        // 0.4.788: fed, they think better of the reader (LowryRegard).
        LowryRegard.change(r,p.getUUID(),who,LowryCamp.GIVEN);
        if(who>=0&&who<r.given.length)r.given[who]++;UntilEvening.save(p.serverLevel(),r);
        count(own,"Fed",who);
        var line=LowryPeople.ashby(who)?LowryTexts.left(r,LowryTexts.THANKS[who]):LowryTexts.THANKS_ANYONE;
        a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
        return true;
    }
    /** A reader stooping to one of the Ashby six's laps takes the share in it into their own hands; own "TookFrom" counts it by who, and
     * whoever sees it is recorded. False if the lap is empty or the person is not one of the six. */
    static boolean takeFrom(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a);if(who<0||who>=SIX||r.share.get(who).isEmpty())return false;
        var lap=r.share.get(who);for(var s:lap)LowryThings.lend(p,s.copy(),r.id,own);lap.clear();
        count(own,"TookFrom",who);
        // 0.4.793: seen by one of the six, punished by the camp's stage (LowryTheft).
        int saw=LowryPeople.seenBy(p.serverLevel(),r.base,p);LowryPeople.witnessed(p,r.base,own,saw);
        // 0.4.788: and robbed, worse (LowryRegard).
        LowryRegard.change(r,p.getUUID(),who,LowryCamp.ROBBED);
        if(LowryPeople.ashby(saw))LowryTheft.caught(p,r,saw,own);
        shares(p.serverLevel(),r);UntilEvening.save(p.serverLevel(),r);
        return true;
    }
    private static void count(CompoundTag own,String key,int who){var t=own.getCompound(key);var k=Integer.toString(who);t.putInt(k,t.getInt(k)+1);own.put(key,t);}
    /** The box closed: what the reader's own hands moved out of it, less what they put in. More out than in was taken from the box (own
     * "TookMore"), and seen if anyone saw them at a moment of taking ({@code saw}, a seenBy result, or -1); more in was put back, and is
     * not recorded. (The final review of part 4: what reaches their inventory by other ways while the box is open is not counted.) */
    static void closed(ServerPlayer p,UntilEvening.Run r,int net,int saw){closed(p,r,LowryPeople.Camp.ASHBY,net,saw);}
    /** 0.4.775: another camp's box closed: more out than in was stolen (own "Stole", by the camp's name); if one of the other camps saw
     * them take, they are caught, and what they took goes back into that box. */
    static void closed(ServerPlayer p,UntilEvening.Run r,LowryPeople.Camp c,int net,int saw){
        if(net<=0)return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        // 0.4.826: a beating writes what it costs into the record itself (LowryHunger.gauge), so only what is changed here is laid over it.
        if(c==LowryPeople.Camp.ASHBY){var before=own.copy();own.putInt("TookMore",own.getInt("TookMore")+net);LowryPeople.witnessed(p,r.base,own,saw);if(LowryPeople.ashby(saw))LowryTheft.caught(p,r,saw,own);LiteraryVignettes.saveOver(d,p.getUUID(),UntilEvening.PLACE,before,own);return;}
        var stole=own.getCompound("Stole");stole.putInt(c.name(),stole.getInt(c.name())+net);own.put("Stole",stole);
        // Seen by a fellow reader or one of their own, it is seen, and no more (the final review of part 5).
        if(saw!=-1&&!catches(saw))LowryPeople.witnessed(p,r.base,own,saw,false);
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        if(catches(saw)){var box=stock(r,c);for(var s:LowryThings.takeFood(p,r.id,Math.min(net,LowryThings.food(p,r.id))))if(box!=null)box.addItem(s);caught(p,r,c,saw);}
    }

    /** For the next party: no box, and the machines whole. */
    static void tidy(ServerLevel l,BlockPos b){
        for(var d:l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(b,UntilEvening.PLACE),d->d.getTags().contains(SHARE_TAG)))d.discard();
        for(var cell:LowrySite.BOXES){var at=b.offset(cell);if(Chunks.here(l,at)&&LowryBlock.is(l.getBlockState(at),LowryBlock.Kind.BOX))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
        for(var m:LowrySite.MACHINES)for(var c:new BlockPos[]{b.offset(m),b.offset(m).above()}){
            if(!Chunks.here(l,c))continue;var s=l.getBlockState(c);if(LowryBlock.stage(s)>0)l.setBlock(c,s.setValue(LowryBlock.STAGE,0),Block.UPDATE_CLIENTS);
        }
    }
    /** A hand on the box opens it, as a chest of three rows titled "The box". */
    static boolean open(ServerPlayer p,UntilEvening.Run r){return open(p,r,LowryPeople.Camp.ASHBY);}
    /** 0.4.775: a hand on any camp's box. Another camp's, if one of the other camps sees the reader, is caught at instead, and opens
     * nothing. 0.4.788: the camp's own, while the morning's ration is still to be set, shows the ration instead (LowryRation). */
    static boolean open(ServerPlayer p,UntilEvening.Run r,LowryPeople.Camp c){
        var box=stock(r,c);if(box==null)return false;
        if(c==LowryPeople.Camp.ASHBY&&LowryRation.open(p,r))return true;
        if(c!=LowryPeople.Camp.ASHBY){int w=sees(p,r,c);if(catches(w)){caught(p,r,c,w);return true;}}
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new Menu(id,inv,r,c,box),Component.literal(LowryTexts.boxTitle(c))));
        return true;
    }

    /** The box open: its twenty-seven slots, which take only what the box takes, over the reader's own inventory, laid out as a chest of
     * three rows (the client draws it as one). */
    static class Menu extends AbstractContainerMenu {
        final UntilEvening.Run run;final Stock box;final LowryPeople.Camp camp;
        /** What this reader's own clicks have moved out of the box, less what they moved in; and who first saw them take, or -1 (at another
         * camp's box, who first caught them, if anyone did). */
        int net,saw=-1;
        Menu(int id,Inventory inv,UntilEvening.Run r,LowryPeople.Camp c,Stock stock){
            super(MenuType.GENERIC_9x3,id);run=r;box=stock;camp=c;box.startOpen(inv.player);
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
        @Override public boolean stillValid(Player p){return UntilEvening.run(run.base)==run&&p.isAlive()&&p.distanceToSqr(Vec3.atCenterOf(run.base.offset(LowrySite.BOXES.get(camp.ordinal()))))<64;}
        /** Every click, drag, quick move, swap or throw goes through here: the box's count before and after is what this reader moved. */
        @Override public void clicked(int slot,int button,ClickType type,Player p){
            int before=count(box);super.clicked(slot,button,type,p);int after=count(box);
            if(after<before&&p instanceof ServerPlayer sp){
                if(camp==LowryPeople.Camp.ASHBY){if(saw==-1)saw=LowryPeople.seenBy(sp.serverLevel(),run.base,sp);}
                // At another camp's box a sight that catches outranks one that only sees.
                else if(!catches(saw)){int w=sees(sp,run,camp);if(w!=-1)saw=w;}
            }
            net+=before-after;
        }
        @Override public void removed(Player p){
            if(p instanceof ServerPlayer sp)closed(sp,run,camp,net,saw);
            super.removed(p);box.stopOpen(p);
        }
    }
}
