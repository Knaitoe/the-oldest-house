package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.774, Until Evening, part 4 (docs/UNTIL_EVENING_0_4_774.md): the reader's own food bar is the gauge at Lowry Transfer.
 * <ul>
 * <li>Snapshot: the bar as the reader stepped onto the coach, kept in their own record ({@link #FOOD}) until it is put back.</li>
 * <li>Taken over at the bay: the stay's gauge ({@link #GAUGE}) is the bar then, and from the bay doors' coming down it is pressed onto the
 * bar every tick, with nothing to spare (no saturation, no exhaustion), so the bar moves only as the stay moves it.</li>
 * <li>It falls {@link #FALL} for every day the stay moves on, charged as the reader wakes; it rises only by what the terminal holds.</li>
 * <li>It never kills: no starving damage in the place, and at nothing a slow walk and the view's edges closing in (the client's).</li>
 * <li>Put back exactly as it was, however the reader leaves.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryHunger {
    private LowryHunger(){}
    /** How far the gauge falls for each day the stay moves on, and how high it goes. */
    public static final int FALL=4,MAX=20;
    /** In the reader's own record: the bar as they boarded, the stay's gauge, and the day index it was last charged for. */
    public static final String FOOD="LowryFood",GAUGE="LowryGauge",CHARGED="LowryCharged";
    /** The slow walk at nothing. */
    static final ResourceLocation FAINT=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_faint");
    /** Readers known to hold a snapshot not yet put back; filled as a snapshot is taken and as a reader logs in. Their own record is the
     * truth; this only spares asking it of everyone. */
    private static final Set<UUID> HELD=new HashSet<>();

    /** The bar as the reader boards a new ride, unless a snapshot from an earlier ride was never put back (that one is still the bar they
     * had outside). A new ride's gauge is its own. */
    static void snapshot(ServerPlayer p,CompoundTag own){
        own.remove(GAUGE);own.remove(CHARGED);hold(p,own);
    }
    /** The bar as it is now, kept to be put back, if nothing is kept yet. */
    private static void hold(ServerPlayer p,CompoundTag own){
        if(!own.contains(FOOD)){var t=new CompoundTag();p.getFoodData().addAdditionalSaveData(t);own.put(FOOD,t);}
        HELD.add(p.getUUID());
    }
    /** At the bay: the stay's gauge is the reader's bar now, charged from this day. */
    static void takeOver(ServerPlayer p,CompoundTag own,int day){
        hold(p,own);own.putInt(GAUGE,Math.max(0,Math.min(MAX,p.getFoodData().getFoodLevel())));own.putInt(CHARGED,day);
    }
    /** The fall for every day the stay has moved on since the gauge was last charged; never below nothing. */
    static void charge(CompoundTag own,int day){
        if(!own.contains(GAUGE))return;int from=own.getInt(CHARGED);if(day<=from)return;
        own.putInt(GAUGE,Math.max(0,own.getInt(GAUGE)-FALL*(day-from)));own.putInt(CHARGED,day);
    }
    /** The reader's gauge at Lowry, or -1 if they have none. */
    public static int gauge(ServerPlayer p){var own=own(p);return own.contains(GAUGE)?own.getInt(GAUGE):-1;}
    /** For tests: sets the reader's gauge, and their bar with it. */
    public static void gauge(ServerPlayer p,int g){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        own.putInt(GAUGE,Math.max(0,Math.min(MAX,g)));LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);p.getFoodData().setFoodLevel(own.getInt(GAUGE));
    }
    private static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),UntilEvening.PLACE);}

    /** What the terminal holds: the kiosk's coffee and candy bar and (0.4.774) the machines' crackers, peanuts and soda. */
    static List<Item> foods(){return List.of(LowryRegistry.COFFEE.get(),LowryRegistry.CANDY.get(),LowryRegistry.CRACKERS.get(),LowryRegistry.NUTS.get(),LowryRegistry.SODA.get());}
    /** Whether a thing is the terminal's own food, lent in this run. */
    public static boolean terminalFood(ItemStack s,long run){
        if(s.isEmpty()||run==0||LowryThings.lentIn(s)!=run)return false;
        for(var i:foods())if(s.is(i))return true;
        return false;
    }
    /** Eaten in the terminal: what the terminal holds raises the gauge by its nourishment, to the most there is; anything else does
     * nothing, and the next tick presses the gauge back onto the bar. */
    public static void ate(ServerPlayer p,ItemStack s){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if(!own.contains(GAUGE))return;
        // 0.4.777: Benny's plate fills them (LowryLast).
        if(LowryLast.ate(p,s,own)){LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);return;}
        // 0.4.794: a piece of the camp's dead, handed out at the afternoon meal, fills them as it filled the camp (LowryMeal).
        if(LowryMeal.meat(s)&&LowryThings.lentIn(s)==own.getLong("LowryRun")&&own.getLong("LowryRun")!=0){
            own.putInt(GAUGE,Math.min(MAX,own.getInt(GAUGE)+LowryMeal.MEAT));LowryMeal.ate(own,s);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            p.getFoodData().setFoodLevel(own.getInt(GAUGE));return;
        }
        if(!terminalFood(s,own.getLong("LowryRun")))return;
        var food=s.get(DataComponents.FOOD);int n=food==null?0:food.nutrition();
        own.putInt(GAUGE,Math.min(MAX,own.getInt(GAUGE)+n));LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        p.getFoodData().setFoodLevel(own.getInt(GAUGE));
    }
    /**
     * Every tick, for the readers of a copy whose bay doors are down: each one stepped down and alive has their gauge pressed onto their
     * bar with nothing to spare. One with no gauge yet (a stay begun before 0.4.774) is taken over now; one with no snapshot (back in the
     * stay after leaving it) has their bar kept again first.
     */
    static void press(UntilEvening.Run r,List<ServerPlayer> in){
        LabyrinthData d=null;
        for(var p:in){
            if(!r.committed.contains(p.getUUID())||!p.isAlive())continue;
            if(d==null)d=LabyrinthData.get(p.server);
            var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
            if(!own.contains(GAUGE)||!own.contains(FOOD)){
                if(own.contains(GAUGE))hold(p,own);else takeOver(p,own,r.day);
                LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            }
            int g=own.getInt(GAUGE);var f=p.getFoodData();
            if(f.getFoodLevel()!=g)f.setFoodLevel(g);
            if(f.getSaturationLevel()!=0)f.setSaturation(0);
            f.setExhaustion(0);
            faint(p,g<=0);
        }
    }
    /** Whether the reader walks slowly, at nothing. */
    public static boolean faint(ServerPlayer p){var a=p.getAttribute(Attributes.MOVEMENT_SPEED);return a!=null&&a.hasModifier(FAINT);}
    private static void faint(ServerPlayer p,boolean on){
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a==null)return;boolean has=a.hasModifier(FAINT);
        if(on&&!has)a.addTransientModifier(new AttributeModifier(FAINT,-.35,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else if(!on&&has)a.removeModifier(FAINT);
    }
    /** The bar put back exactly as it was when the reader boarded, and the slow walk taken off. The stay's gauge is kept with the stay:
     * a reader who goes back into it finds it where it was, and a new ride forgets it (the caller saves {@code own}). */
    static void putBack(ServerPlayer p,CompoundTag own){
        HELD.remove(p.getUUID());faint(p,false);
        if(!own.contains(FOOD))return;
        p.getFoodData().readAdditionalSaveData(own.getCompound(FOOD));own.remove(FOOD);
        p.connection.send(new ClientboundSetHealthPacket(p.getHealth(),p.getFoodData().getFoodLevel(),p.getFoodData().getSaturationLevel()));
    }
    /** A living reader who holds a snapshot and is not in the place has their bar put back. */
    private static void outside(ServerPlayer p){
        if(!HELD.contains(p.getUUID())||!p.isAlive()||LowryThings.inside(p))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        boolean had=own.contains(FOOD);putBack(p,own);
        if(had)LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(HELD.isEmpty()||e.getServer().getTickCount()%20!=11)return;
        for(var p:e.getServer().getPlayerList().getPlayers())outside(p);
    }
    @SubscribeEvent public static void changed(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)outside(p);}
    @SubscribeEvent public static void respawned(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)outside(p);}
    /** After a restart nothing is known to be held: a reader's own record says so as they log in. */
    @SubscribeEvent public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&own(p).contains(FOOD)){HELD.add(p.getUUID());outside(p);}
    }
    @SubscribeEvent public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e){HELD.remove(e.getEntity().getUUID());}
    /** Eating in the place. */
    @SubscribeEvent public static void eaten(LivingEntityUseItemEvent.Finish e){
        if(e.getEntity() instanceof ServerPlayer p&&LowryThings.inside(p))ate(p,e.getItem());
    }
    /** Hunger never hurts anyone in the place. */
    @SubscribeEvent public static void starving(LivingIncomingDamageEvent e){
        if(e.getSource().is(DamageTypes.STARVE)&&e.getEntity() instanceof ServerPlayer p&&LowryThings.within(p))e.setCanceled(true);
    }
}
