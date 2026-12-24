package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.ShelfFilmPayload;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.831: the films from the closed shop's shelves as they play (docs/WORK_PRINT_0_4_203.md, "The films on the shelves"), on the set in its back room and on one that somebody
 * has cut for their own home. A film runs by the world's clock from the moment its tape went in: whoever is near sees and hears the same moment of it, and whoever comes later
 * comes in the middle. The server knows which set plays what, sounds the film from there and puts the set out at the end; the pictures are made on each player's own side
 * (client/ShelfFilmClient). Nothing of it is saved, and nothing can be lost by it, since the case stays in the hand.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class ShelfFilms {
    private ShelfFilms(){}
    /** How far off a playing set is told of. */
    public static final double NEAR=48;
    /** How often a playing set asks whether it still plays (WorkPrintBlock.tick). */
    static final int ASKS=60;
    private static final class Playing {
        final ShelfFilm film;final long start;final int rest;int heard=-1;final Set<UUID> told=new HashSet<>();
        Playing(ShelfFilm film,long start,int rest){this.film=film;this.start=start;this.rest=rest;}
    }
    private static final Map<GlobalPos,Playing> SETS=new HashMap<>();
    private static GlobalPos key(Level l,BlockPos set){return GlobalPos.of(l.dimension(),set.immutable());}
    /** The film whose case this is, or null. */
    public static @Nullable ShelfFilm film(ItemStack s){return s.getItem() instanceof VideoCaseItem c?c.film:null;}
    /** What a set plays, or null. */
    public static @Nullable ShelfFilm on(Level l,BlockPos set){var v=SETS.get(key(l,set));return v==null?null:v.film;}
    /** How far into its film a set is, in ticks; -1 when none is on. */
    public static int at(ServerLevel l,BlockPos set){var v=SETS.get(key(l,set));return v==null?-1:(int)(l.getGameTime()-v.start);}

    /** A tape goes in, and whatever was on goes out for it. */
    static void play(ServerLevel l,BlockPos set,ShelfFilm film){
        var before=SETS.get(key(l,set));int rest=before!=null?before.rest:Math.min(1,l.getBlockState(set).getValue(WorkPrintBlock.STAGE));
        var v=new Playing(film,l.getGameTime(),rest);SETS.put(key(l,set),v);WorkPrint.stage(l,set,2);
        WorkPrint.sound(l,set,WorkPrintRegistry.INSERT.get(),.8F,1F);
        l.scheduleTick(set.immutable(),WorkPrintRegistry.FITTING.get(),ASKS);tell(l,set,v);
    }
    /** The tape comes out before its end. Whether there was one. */
    static boolean stop(ServerLevel l,BlockPos set){
        var v=SETS.remove(key(l,set));if(v==null)return false;
        over(l,set,v);return true;
    }
    private static void over(ServerLevel l,BlockPos set,Playing v){
        for(var p:l.players())if(v.told.contains(p.getUUID()))HousePackets.send(p,ShelfFilmPayload.of(set,null,0));
        if(Chunks.here(l,set)&&WorkPrintBlock.is(l.getBlockState(set),WorkPrintBlock.Kind.CRT)){WorkPrint.stage(l,set,v.rest);WorkPrint.sound(l,set,WorkPrintRegistry.EJECT.get(),.7F,1F);}
    }
    /** Whoever is near and has not been told yet; whoever has gone is told anew when they come back. */
    private static void tell(ServerLevel l,BlockPos set,Playing v){
        var near=new HashSet<UUID>();
        for(var p:l.players())if(p.distanceToSqr(Vec3.atCenterOf(set))<NEAR*NEAR){near.add(p.getUUID());if(v.told.add(p.getUUID()))HousePackets.send(p,ShelfFilmPayload.of(set,v.film,v.start));}
        v.told.retainAll(near);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(SETS.isEmpty())return;var s=e.getServer();
        for(var it=SETS.entrySet().iterator();it.hasNext();){
            var entry=it.next();var l=s.getLevel(entry.getKey().dimension());var set=entry.getKey().pos();var v=entry.getValue();
            // Taken down, or the ground it stood on let go.
            if(l==null||!Chunks.here(l,set)||!WorkPrintBlock.is(l.getBlockState(set),WorkPrintBlock.Kind.CRT)){it.remove();if(l!=null)over(l,set,v);continue;}
            int now=(int)(l.getGameTime()-v.start);
            for(var cue:v.film.cues)if(cue.at()>v.heard&&cue.at()<=now)l.playSound(null,set,cue.sound(),SoundSource.RECORDS,cue.volume(),cue.pitch());
            v.heard=now;
            if(now>=v.film.length()){it.remove();over(l,set,v);}else if(s.getTickCount()%20==0)tell(l,set,v);
        }
    }
    /** Whoever comes back into the game has forgotten what was on. */
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)for(var v:SETS.values())v.told.remove(p.getUUID());}
    /** When the server stops (LiteraryVignettes.stopped). */
    public static void clearAll(){SETS.clear();}
}
