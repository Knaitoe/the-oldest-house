package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md): what a reader is handed on the ride in. Their ticket, with their name on it and
 * where to rubbed out; at the kiosk, two dollars of change in quarters less whatever they bought, and the receipt. All of it is lent: it
 * carries the run it was lent in (custom data {@link #LENT}), it cannot be dropped, a reader who dies keeps it, and it stays behind when
 * they leave the place. A reader with no room is owed it, and given it when there is room.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryThings {
    private LowryThings(){}
    /** The custom data a lent thing carries: the run it was lent in. */
    public static final String LENT="Lowry";
    /** Where a reader's own record keeps what they are owed. */
    static final String OWED="LowryOwed";
    /** What a reader bought at the kiosk. */
    public enum Purchase{COFFEE,CANDY,NOTHING}
    private static final int[] MONTH={31,28,31,30,31,30,31,31,30,31,30,31};

    private static Component plain(String s){return Component.literal(s).withStyle(st->st.withItalic(false));}
    static ItemStack named(Item item,int n,String name,String... lore){
        var s=new ItemStack(item,n);s.set(DataComponents.CUSTOM_NAME,plain(name));
        if(lore.length>0)s.set(DataComponents.LORE,new ItemLore(Arrays.stream(lore).map(LowryThings::plain).toList()));
        return s;
    }
    /** The reader's ticket: one way, their name, and the place it goes to rubbed out. */
    public static ItemStack ticket(ServerPlayer p){return named(LowryRegistry.TICKET.get(),1,"Ticket","ONE WAY",p.getGameProfile().getName(),"TO: ░░░░░░░");}
    /** 0.4.777: the ticket as the driver tears it on the bus out, the reader's own: one way, their name, torn. */
    public static ItemStack stub(ServerPlayer p){return named(LowryRegistry.STUB.get(),1,"Ticket stub","ONE WAY",p.getGameProfile().getName(),"TORN");}
    /** 0.4.777: the driver tears a reader's ticket of this run, and a stub of their own is in its place. True if they had it on them. */
    static boolean tear(ServerPlayer p,long run){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryRegistry.TICKET.get())&&lentIn(s)==run){inv.setItem(i,stub(p));inv.setChanged();return true;}}
        return false;
    }
    /** 0.4.777: a reader's receipt of this run is theirs now, no longer lent. */
    static void keepReceipt(ServerPlayer p,long run){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryRegistry.RECEIPT.get())&&lentIn(s)==run)CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.remove(LENT));}
        inv.setChanged();
    }
    public static ItemStack quarters(int n){return named(LowryRegistry.QUARTER.get(),n,"Quarter");}
    /** What the kiosk sells. */
    public static ItemStack bought(Purchase what){return what==Purchase.COFFEE?named(LowryRegistry.COFFEE.get(),1,"Coffee"):named(LowryRegistry.CANDY.get(),1,"Candy bar");}
    /** A day's date on the receipt, MM/DD, on a year with no leap day (day 0 is 01/01). */
    public static String date(long day){int d=(int)Math.floorMod(day,365L),m=0;while(d>=MONTH[m]){d-=MONTH[m];m++;}return String.format(Locale.ROOT,"%02d/%02d",m+1,d+1);}
    /** The kiosk's receipt: the overworld's day, the hour, what was bought; the day and the game time kept for the bus out (part 7). */
    public static ItemStack receipt(Purchase what,long overworldDay,long at){
        var s=named(LowryRegistry.RECEIPT.get(),1,"Receipt","LAST STOP",date(overworldDay)+"  11:52 PM",
            switch(what){case COFFEE->"COFFEE        .50";case CANDY->"CANDY BAR     .50";case NOTHING->"NO SALE";},"THANK YOU");
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.putLong("Day",overworldDay);t.putLong("At",at);});
        return s;
    }

    /** 0.4.774: what the terminal holds, the four kinds the machines held, each with the name it carries. */
    public enum Food{
        CRACKERS("Crackers"),NUTS("Peanuts"),CANDY("Candy bar"),SODA("Soda");
        private final String label;
        Food(String label){this.label=label;}
        public String label(){return label;}
        public Item item(){return switch(this){case CRACKERS->LowryRegistry.CRACKERS.get();case NUTS->LowryRegistry.NUTS.get();case CANDY->LowryRegistry.CANDY.get();case SODA->LowryRegistry.SODA.get();};}
    }
    /** 0.4.775: the things Sumner Falls trades, each with the name it carries. */
    public enum Keep{
        COAT("Coat"),CIGARETTES("Cigarettes"),PAPERBACK("Paperback"),
        /** 0.4.776: the staff door's key, and the office's route map. */
        KEY("Key"),ROUTE_MAP("Route map");
        private final String label;
        Keep(String label){this.label=label;}
        public String label(){return label;}
        public Item item(){return switch(this){case COAT->LowryRegistry.COAT.get();case CIGARETTES->LowryRegistry.CIGARETTES.get();case PAPERBACK->LowryRegistry.PAPERBACK.get();case KEY->LowryRegistry.KEY.get();case ROUTE_MAP->LowryRegistry.ROUTE_MAP.get();};}
    }
    public static ItemStack keep(Keep k){return named(k.item(),1,k.label());}
    /** 0.4.775: how many things of the terminal's food lent in this run a reader carries. */
    static int food(ServerPlayer p,long run){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(LowryHunger.terminalFood(s,run))n+=s.getCount();}return n;}
    /** 0.4.775: takes {@code n} things of the terminal's food of this run from what a reader carries, or nothing if they have fewer; what was
     * taken, one to a stack, or an empty list. */
    static List<ItemStack> takeFood(ServerPlayer p,long run,int n){
        var out=new ArrayList<ItemStack>();if(n<=0||food(p,run)<n)return out;
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize()&&out.size()<n;i++){var s=inv.getItem(i);while(LowryHunger.terminalFood(s,run)&&!s.isEmpty()&&out.size()<n)out.add(s.split(1));if(s.isEmpty())inv.setItem(i,ItemStack.EMPTY);}
        inv.setChanged();return out;
    }
    /** {@code n} of a kind of the terminal's food, named plainly. */
    public static ItemStack food(Food f,int n){return named(f.item(),n,f.label());}
    /** The run a thing was lent in, or 0. */
    public static long lentIn(ItemStack s){var d=s.isEmpty()?null:s.get(DataComponents.CUSTOM_DATA);return d==null?0:d.copyTag().getLong(LENT);}
    public static boolean lent(ItemStack s){var d=s.isEmpty()?null:s.get(DataComponents.CUSTOM_DATA);return d!=null&&d.copyTag().contains(LENT);}
    /** Whether a reader carries, or is owed, something of this kind lent in this run. */
    public static boolean has(ServerPlayer p,Item item,long run,CompoundTag own){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(item)&&lentIn(s)==run)return true;}
        var owed=own.getList(OWED,Tag.TAG_COMPOUND);
        for(int i=0;i<owed.size();i++){var s=ItemStack.parseOptional(p.registryAccess(),owed.getCompound(i));if(s.is(item)&&lentIn(s)==run)return true;}
        return false;
    }
    /** 0.4.775: how many of a kind lent in this run a reader carries. */
    static int count(ServerPlayer p,Item item,long run){
        int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(item)&&lentIn(s)==run)n+=s.getCount();}return n;
    }
    /** 0.4.775: takes {@code n} of a kind lent in this run from what a reader carries, or nothing if they have fewer. True when taken. */
    static boolean spend(ServerPlayer p,Item item,long run,int n){
        if(n<0||count(p,item,run)<n)return false;
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize()&&n>0;i++){var s=inv.getItem(i);if(s.is(item)&&lentIn(s)==run){int k=Math.min(n,s.getCount());s.shrink(k);n-=k;if(s.isEmpty())inv.setItem(i,ItemStack.EMPTY);}}
        inv.setChanged();return true;
    }
    /** Lends a thing: marked with the run; the ticket to an empty hand, anything else to the inventory, and what will not fit owed in the
     * reader's own record (which the caller saves). */
    public static void lend(ServerPlayer p,ItemStack s,long run,CompoundTag own){
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putLong(LENT,run));
        if(s.is(LowryRegistry.TICKET.get())&&p.getMainHandItem().isEmpty()){p.setItemInHand(InteractionHand.MAIN_HAND,s);return;}
        p.getInventory().add(s);
        if(!s.isEmpty())owe(p,s,own);
    }
    private static void owe(ServerPlayer p,ItemStack s,CompoundTag own){
        var owed=own.getList(OWED,Tag.TAG_COMPOUND);owed.add(s.save(p.registryAccess()));own.put(OWED,owed);
    }
    /** Takes back every lent thing a reader carries. */
    static void reclaim(ServerPlayer p){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(lent(inv.getItem(i)))inv.setItem(i,ItemStack.EMPTY);
        if(lent(p.containerMenu.getCarried()))p.containerMenu.setCarried(ItemStack.EMPTY);
    }
    private static boolean carries(ServerPlayer p){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(lent(inv.getItem(i)))return true;
        return lent(p.containerMenu.getCarried());
    }
    /** Whether a reader stands in a copy of the place they are reading. */
    static boolean inside(ServerPlayer p){
        if(LiteraryVignettes.current(p)!=UntilEvening.PLACE)return false;var b=LiteraryVignettes.base(p,UntilEvening.PLACE);
        return b!=null&&p.level().dimension().equals(NovelRooms.dimension(UntilEvening.PLACE))&&IndianLakeRooms.bounds(b,UntilEvening.PLACE).contains(p.position());
    }

    /** Whether a reader's body is in a copy of the place, alive or not (at death, {@link #inside} is false: a dead reader takes part in
     * nothing). */
    static boolean within(ServerPlayer p){
        if(!p.level().dimension().equals(NovelRooms.dimension(UntilEvening.PLACE)))return false;
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);return b!=null&&IndianLakeRooms.bounds(b,UntilEvening.PLACE).contains(p.position());
    }

    /** Every ten ticks: what is owed to a reader inside, once there is room, if it was lent in their run; every lent thing back from a
     * living reader outside. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var server=e.getServer();if(server.getTickCount()%10!=4)return;
        for(var p:server.getPlayerList().getPlayers()){
            if(!inside(p)){if(p.isAlive()&&carries(p))reclaim(p);continue;}
            if(p.getInventory().getFreeSlot()<0)continue;
            var d=LabyrinthData.get(server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
            var owed=own.getList(OWED,Tag.TAG_COMPOUND);if(owed.isEmpty())continue;
            long run=own.getLong("LowryRun");var left=new ListTag();
            for(int i=0;i<owed.size();i++){
                var s=ItemStack.parseOptional(p.registryAccess(),owed.getCompound(i));
                if(s.isEmpty()||lentIn(s)!=run)continue;
                p.getInventory().add(s);if(!s.isEmpty())left.add(s.save(p.registryAccess()));
            }
            if(left.isEmpty())own.remove(OWED);else own.put(OWED,left);
            LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        }
    }
    /** Dropped, a lent thing stays with the reader. */
    @SubscribeEvent public static void toss(ItemTossEvent e){
        var s=e.getEntity().getItem();
        // 0.4.777: Benny's plate, the reader's own, is set down where it is dropped (LowryLast).
        if(LowryLast.plate(s)){if(e.getPlayer() instanceof ServerPlayer p&&inside(p))LowryLast.setDown(p,s);return;}
        // 0.4.788: the count passes from hand to hand (LowryCount).
        if(s.is(LowryRegistry.COUNT.get()))return;
        // 0.4.794: a piece of the camp's dead set down is refused, and gone (LowryMeal).
        if(LowryMeal.meat(s)&&lent(s)){e.setCanceled(true);if(e.getPlayer() instanceof ServerPlayer p&&inside(p))LowryMeal.refused(p,s);return;}
        if(!lent(s))return;
        e.setCanceled(true);
        if(!(e.getPlayer() instanceof ServerPlayer p)||!inside(p))return;
        var back=s.copy();p.getInventory().add(back);
        if(!back.isEmpty()){var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);owe(p,back,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);}
    }
    /** A reader who dies in the place is owed every lent thing they carry, before any drop or keepsake is made of their inventory, and is
     * handed it back when they stand in the place again in the same run. */
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void died(LivingDeathEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!within(p))return;
        var kept=new ArrayList<ItemStack>();var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++)if(lent(inv.getItem(i))){kept.add(inv.getItem(i));inv.setItem(i,ItemStack.EMPTY);}
        if(lent(p.containerMenu.getCarried())){kept.add(p.containerMenu.getCarried());p.containerMenu.setCarried(ItemStack.EMPTY);}
        if(kept.isEmpty())return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        for(var s:kept)owe(p,s,own);
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
    }
    /** And should any reach the drops after all, none falls: inside the place it is owed. */
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void drops(LivingDropsEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var kept=new ArrayList<ItemStack>();
        e.getDrops().removeIf(i->{if(!lent(i.getItem()))return false;kept.add(i.getItem().copy());return true;});
        if(kept.isEmpty()||!within(p))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        for(var s:kept)owe(p,s,own);
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
    }
}
