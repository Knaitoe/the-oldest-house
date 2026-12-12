package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.network.EndingKeepsakePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.4.816 (docs/ENDING_KEEPSAKES_0_4_816.md): what each of the finale's three endings leaves its reader to carry out into their own
 * world. Each is given once, to that reader alone, the first time they stand outside the House after the ending is theirs, and works
 * only for them and only in their own world (never the House, nor a neighbour's world: HouseDimensions.ownWorld).
 * <ul>
 * <li><b>Severance</b> (locked out): the burnt fuse. Held in either hand, or mounted on a wall within {@link #FUSE_REACH} blocks, it
 * erases every vibration its keeper makes, and monsters notice them at a quarter of the distance. The cost: the keeper's own hearing is
 * deadened (EndingKeepsakeClient), and they cannot hear what is coming for them.</li>
 * <li><b>Surrender</b> (the wound): the spool of floorboard twine (RedSpool).</li>
 * <li><b>Seen</b> (the Witness): the lead-lined mirror fragment (PocketSilver).</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class EndingKeepsakes {
    public static final String STATE="ending_keepsakes_0816",KEY="EndingKeepsake";
    public static final double FUSE_REACH=16;
    /** A monster's sixteen blocks of notice drawn down to four. */
    public static final double FUSE_SEEN=.25;
    private static final Map<UUID,Boolean> DEADENED=new HashMap<>();
    private static final Map<UUID,Integer> CRAWL=new HashMap<>();
    private EndingKeepsakes(){}

    public enum Kind {
        FUSE("breaker_plug",FinaleProgress.Phase.LOCKED_OUT,"Severance",
            "The current didn't fail; somebody yanked the lever off the board. Carry the cold plug with you, and the world forgets you make a sound when you move across the floor."),
        SPOOL("red_spool",FinaleProgress.Phase.ESCAPED,"Surrender",
            "You can wander as far past the fence line as you want. The joists know what you're carrying, and when you fall, they never have to pull hard to reel your things back under the floor."),
        SILVER("pocket_silver",FinaleProgress.Phase.WITNESSED,"Seen",
            "Glass doesn't care what you tell your friends. Hold the silver up to the dark, and it will pull noon down through sixty feet of stone just to show you what was waiting in the corner.");
        public final String id,ending,inscription;public final FinaleProgress.Phase phase;
        Kind(String id,FinaleProgress.Phase phase,String ending,String inscription){this.id=id;this.phase=phase;this.ending=ending;this.inscription=inscription;}
        public Item item(){return switch(this){case FUSE->EndingKeepsakeRegistry.FUSE.get();case SPOOL->EndingKeepsakeRegistry.SPOOL.get();case SILVER->EndingKeepsakeRegistry.SILVER.get();};}
        public static Kind of(FinaleProgress.Phase phase){for(var k:values())if(k.phase==phase)return k;return null;}
    }

    // ------------------------------------------------------------------ giving

    /** The keepsake marked as this reader's own, with its inscription under its name. */
    public static ItemStack own(ServerPlayer p,Kind k){
        var s=new ItemStack(k.item());CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.putUUID(LiteraryVignettes.OWNER,p.getUUID());t.putString(KEY,k.id);});
        for(String line:wrap(k.inscription,44))Keepsakes.lore(s,line);return s;
    }
    static List<String> wrap(String text,int width){
        var out=new ArrayList<String>();var line=new StringBuilder();
        for(String word:text.split(" ")){if(line.length()>0&&line.length()+1+word.length()>width){out.add(line.toString());line.setLength(0);}if(line.length()>0)line.append(' ');line.append(word);}
        if(line.length()>0)out.add(line.toString());return out;
    }
    public static boolean given(ServerPlayer p,Kind k){return LabyrinthData.get(p.server).stateEntry(STATE,p.getStringUUID()).getBoolean(k.id);}
    /** Gives the reader their ending's keepsake if it is due: their ending is recorded, it is not given yet, and they are out in their own world. */
    public static boolean check(ServerPlayer p){
        var k=Kind.of(FinaleProgress.phase(p.server,p.getUUID()));if(k==null||!p.isAlive()||!HouseDimensions.ownWorld(p.level()))return false;
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(STATE,p.getStringUUID());if(own.getBoolean(k.id))return false;
        own.putBoolean(k.id,true);data.setStateEntry(STATE,p.getStringUUID(),own);
        LiteraryVignettes.give(p,own(p,k));
        p.displayClientMessage(Component.literal(switch(k){
            case FUSE->"There is something cold in your pocket. A fuse, its ceramic gone green at the contacts.";
            case SPOOL->"There is something in your pocket. A spool of red twine, greasy with chalk.";
            case SILVER->"There is something in your pocket. A sliver of old glass, backed with lead.";
        }),false);
        return true;
    }

    // ------------------------------------------------------------------ whose it is

    /** This reader's own keepsake of that kind; read on either side. */
    public static boolean mine(ItemStack s,Player p,Kind k){
        if(s.isEmpty()||!s.is(k.item()))return false;var data=s.get(DataComponents.CUSTOM_DATA);if(data==null)return false;var t=data.copyTag();
        return t.hasUUID(LiteraryVignettes.OWNER)&&t.getUUID(LiteraryVignettes.OWNER).equals(p.getUUID());
    }
    public static boolean carries(Player p,Kind k){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(mine(inv.getItem(i),p,k))return true;return false;}
    static UUID owner(ItemStack s){var data=s.get(DataComponents.CUSTOM_DATA);if(data==null)return null;var t=data.copyTag();return t.hasUUID(LiteraryVignettes.OWNER)?t.getUUID(LiteraryVignettes.OWNER):null;}

    // ------------------------------------------------------------------ the fuse

    /** Whether the fuse deadens this reader now: in their own world, holding their own fuse, or near one of theirs on a wall. */
    public static boolean deadened(Player p){
        if(!HouseDimensions.ownWorld(p.level())||p.isSpectator())return false;
        if(mine(p.getMainHandItem(),p,Kind.FUSE)||mine(p.getOffhandItem(),p,Kind.FUSE))return true;
        var mounted=BreakerPlugBlockEntity.MOUNTED.get(p.level().dimension());if(mounted==null||mounted.isEmpty())return false;
        for(BlockPos pos:mounted)if(pos.distToCenterSqr(p.position())<=FUSE_REACH*FUSE_REACH&&p.level().getBlockEntity(pos) instanceof BreakerPlugBlockEntity plug&&p.getUUID().equals(owner(plug.fuse())))return true;
        return false;
    }
    /** Nothing they do makes a vibration: no step, no block broken or placed, no door, no splash, nothing a sensor or a warden can feel. */
    @SubscribeEvent public static void vibration(VanillaGameEvent e){
        if(e.getCause() instanceof ServerPlayer p&&deadened(p))e.setCanceled(true);
    }
    /** Monsters notice them at a quarter of the distance: four blocks for one that would see them at sixteen. */
    @SubscribeEvent public static void seen(LivingEvent.LivingVisibilityEvent e){
        if(e.getEntity() instanceof Player p&&e.getLookingEntity() instanceof Enemy&&deadened(p))e.modifyVisibility(FUSE_SEEN);
    }

    // ------------------------------------------------------------------ each reader's state, to their own screen

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        Integer crawl=CRAWL.get(p.getUUID());
        if(crawl!=null){if(crawl<=1||!p.isAlive()){CRAWL.remove(p.getUUID());if(p.getForcedPose()==Pose.SWIMMING){p.setForcedPose(null);p.refreshDimensions();}}else CRAWL.put(p.getUUID(),crawl-1);}
        if(p.tickCount%10!=0)return;
        if(p.tickCount%20==0)check(p);
        boolean now=deadened(p);Boolean was=DEADENED.get(p.getUUID());
        if(was==null||was!=now){DEADENED.put(p.getUUID(),now);HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.DEADENED,now?1:0));}
    }
    /** Their eyes held at a crawl's height, on the server and on their own screen, for {@code ticks}. */
    public static void crawl(ServerPlayer p,int ticks){
        if(p.getForcedPose()==null||p.getForcedPose()==Pose.SWIMMING){p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);p.refreshDimensions();CRAWL.put(p.getUUID(),ticks);}
        HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.CRAWL,ticks));
    }
    public static boolean crawling(ServerPlayer p){return CRAWL.containsKey(p.getUUID());}
    @SubscribeEvent public static void left(PlayerEvent.PlayerLoggedOutEvent e){DEADENED.remove(e.getEntity().getUUID());CRAWL.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void moved(PlayerEvent.PlayerChangedDimensionEvent e){DEADENED.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void respawned(PlayerEvent.PlayerRespawnEvent e){DEADENED.remove(e.getEntity().getUUID());}
}
