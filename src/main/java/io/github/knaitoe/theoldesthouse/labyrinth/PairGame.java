package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): what the camp's two games have in common, table tennis ({@link TableTennisTables}) and archery
 * ({@link ArcheryRanges}). Two places, each with whoever has it; a list of who is next, on which anyone puts their own name who finds both taken; and
 * a place held for a little while for the one whose turn it is.
 */
abstract class PairGame {
    /** Who is sent the game, who is told how it goes, and for how long a place is held for the next in turn. */
    static final double WATCH=48,TOLD=24;static final int HELD=400;
    /** With others waiting, nobody keeps both places for longer than this without playing. */
    static final int IDLE=2400;static final String IDLE_LINE="Nobody is playing. The next in turn may have a place.";
    long touched;
    public final GlobalPos at;
    /** Tells this sitting from any before it at the same spot, for what is lent out ({@link LentThings}). */
    public final long sitting;
    public final UUID[] who=new UUID[2];public final String[] names={"",""};
    public final LinkedHashMap<UUID,String> waiting=new LinkedHashMap<>();
    public @Nullable UUID called;private long until;
    /** Who has been told how it is played, since this sitting began. */
    final Set<UUID> taught=new HashSet<>();
    /** When whoever took something up hears where the sheet of it hangs, if this is one of the camp's: after they have read how it is played, not on top of it. */
    static final int SHEET=220;private final Map<UUID,Long> sheet=new HashMap<>();
    PairGame(GlobalPos at){this.at=at;sitting=at.pos().asLong()*31+System.nanoTime();}
    /** Where it is played, and how near a player must stay to keep their place. */
    abstract Vec3 middle();
    abstract double away();

    public int placeOf(UUID id){return id.equals(who[0])?0:id.equals(who[1])?1:-1;}
    public boolean pair(){return who[0]!=null&&who[1]!=null;}
    boolean nobody(){return who[0]==null&&who[1]==null&&waiting.isEmpty();}
    @Nullable ServerPlayer player(MinecraftServer s,int place){return who[place]==null?null:s.getPlayerList().getPlayer(who[place]);}
    void sit(ServerPlayer p,int place){who[place]=p.getUUID();names[place]=name(p);waiting.remove(p.getUUID());if(p.getUUID().equals(called))called=null;}
    boolean holds(ServerPlayer p){return LentThings.holds(p,at,sitting);}
    void take(ServerPlayer p){LentThings.take(p,at,sitting);}
    void takeAll(MinecraftServer s){for(int i=0;i<2;i++){var p=player(s,i);if(p!=null)take(p);}}
    boolean near(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&p.level().dimension().equals(at.dimension())&&p.position().distanceToSqr(middle())<=away()*away();}
    /** Whoever has a place and has gone from the game, or no longer has what it lent them. */
    boolean gone(MinecraftServer s,int place){if(who[place]==null)return false;var p=player(s,place);return p==null||!near(p)||!holds(p);}
    boolean idle(long now){return pair()&&!waiting.isEmpty()&&now-touched>IDLE;}
    /** Whose turn it is to take the free place, if it is not this player's. */
    @Nullable String heldFor(ServerPlayer p){return called==null||called.equals(p.getUUID())?null:waiting.get(called);}

    /** A player puts their name down, or takes it off again. */
    void list(ServerPlayer p){
        if(waiting.remove(p.getUUID())!=null){if(p.getUUID().equals(called))called=null;cue(p,"You take your name off again.");return;}
        String before=null;for(var n:waiting.values())before=n;
        waiting.put(p.getUUID(),name(p));cue(p,before==null?"There's a game on. You're down for the next.":"There's a game on. You're down after "+before+".");
    }
    void sheet(ServerPlayer p){sheet.put(p.getUUID(),p.serverLevel().getGameTime()+SHEET);}
    void sheets(ServerLevel l,CampPlanItem.Plan plan){
        for(var it=sheet.entrySet().iterator();it.hasNext();){
            var e=it.next();if(l.getGameTime()<e.getValue())continue;it.remove();
            var p=l.getServer().getPlayerList().getPlayer(e.getKey());if(p!=null&&p.level()==l)CampGames.told(p,plan);
        }
    }
    /** Calls the next on the list who is still about, and holds a place for them. False if nobody is waiting. */
    boolean next(ServerLevel l,String line){
        called=null;
        for(var it=waiting.keySet().iterator();it.hasNext();){
            var id=it.next();var p=l.getServer().getPlayerList().getPlayer(id);
            if(p==null||p.level()!=l||p.position().distanceToSqr(middle())>WATCH*WATCH){it.remove();continue;}
            called=id;until=l.getGameTime()+HELD;cue(p,line);return true;
        }
        return false;
    }
    /** One who was called and did not come loses their turn to the one after them. */
    void hurry(ServerLevel l,String line){
        if(called==null)return;var p=l.getServer().getPlayerList().getPlayer(called);
        if(waiting.containsKey(called)&&l.getGameTime()<until&&p!=null&&p.level()==l)return;
        waiting.remove(called);if(pair())called=null;else next(l,line);
    }
    CompoundTag players(){var t=new CompoundTag();for(int i=0;i<2;i++)if(who[i]!=null){t.putUUID("Who"+i,who[i]);t.putString("Name"+i,names[i]);}return t;}

    static String name(ServerPlayer p){return p.getGameProfile().getName();}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    /** Said to everyone near, players and watchers alike. */
    void call(ServerLevel l,String line){for(var p:l.players())if(p.position().distanceToSqr(middle())<TOLD*TOLD)cue(p,line);}
}
