package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.CardActionPayload;
import io.github.knaitoe.theoldesthouse.network.CardTablePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.797, cards (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md): the tables where In-Between ({@link InBetween}) is
 * played, on the server. A table is a dealer's, with a {@link Host} who deals to one reader at a time (a second may watch), or players',
 * dealt from a pack, with up to four seats round a pot of shells. Each seat and watcher is sent its own view ({@link CardTablePayload});
 * the screen answers with what they did ({@link CardActionPayload}). The stake is settled in the same act as the third card is turned, so
 * nothing is held between. A seat who goes more than six blocks from where they sat, dies, turns spectator or logs out is got up; a hand
 * of theirs not yet turned is void and moves nothing. No table is needed: the cards are played on whatever is under the players (the
 * owner, December 7), and the screen shows it. One game in eight, snow settles over the game on the screen.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class CardTables {
    private CardTables(){}
    /** One game in this many snows; how long into a game before it starts; how long until it is deepest. */
    public static final int SNOW_CHANCE=8,SNOW_AFTER=600,SNOW_FULL=6000;
    /** What a seat does (CardActionPayload.action). */
    public static final int STAKE=0,PASS=1,AGAIN=2,CALL=3,LEAVE=4,SIT=5,NO=6;
    /** A view's phase: closed, asked to sit, two cards up, the third shown, waiting for a second seat. */
    public static final int CLOSED=-1,ASKED=0,UP=1,SHOWN=2,WAIT=3;
    /** How far a seat may go from where they sat. */
    public static final double REACH=6;
    /** Players' tables: the most seats, the shells each starts with, how long a shown hand stays before the turn passes, how long one asked
     * has to answer. */
    public static final int SEATS=4,SHELLS=20,SHOWN_FOR=60,ASK_FOR=600;
    static final int[] AMOUNTS={1,2,5};

    /** A dealer of a place: who they are, what a reader may stake with them, and what moves when a hand is won or lost. */
    public interface Host {
        /** The table's name on the screen. */
        String title();
        /** Who deals, by name. */
        String dealer();
        /** Whether they can still deal: alive, about, and the place still going. */
        boolean valid();
        /** What the reader may stake now, as the buttons read; empty when they have nothing the dealer will take. */
        List<String> stakes(Table t,ServerPlayer p);
        /** The third card for a staked hand. */
        default int third(Table t,ServerPlayer p,String stake){return t.deck.draw();}
        /** What moves when a staked hand comes out so; what is said. */
        String settle(Table t,ServerPlayer p,String stake,int outcome);
        /** What is said when the reader passes. */
        default String passed(Table t,ServerPlayer p){return "Pass.";}
        /** The dealer's own hand after the reader's, against what the reader staked (none for a pass); what is said, or nothing. */
        default String own(Table t,ServerPlayer p,@Nullable String stake){return "";}
        /** Whether the reader is offered Call it. */
        default boolean canCall(Table t,ServerPlayer p){return false;}
        /** The reader calls the dealing; what is said. The host closes the table itself if it comes to that. */
        default String call(Table t,ServerPlayer p){return "";}
        /** A reader got up, or was got up; {@code hands} is how many they played. */
        default void left(Table t,ServerPlayer p,int hands){}
        /** What the dealer says as two new cards go up, or nothing. */
        default String dealt(Table t,ServerPlayer p){return "";}
        /** What a second reader is told who comes to the table while it is taken. */
        default String busy(String reader){return dealer()+" is dealing to "+reader+".";}
    }

    public static final class Table {
        public final int id;@Nullable final String key;public final ServerLevel level;@Nullable public final Host host;final String title;
        /** The seats in turn order; a dealer's table has one. */
        public final List<UUID> seats=new ArrayList<>();
        /** Who watches a dealer's table. */
        public final Set<UUID> watchers=new LinkedHashSet<>();
        /** Players asked to a players' table, and when. */
        final Map<UUID,Long> asked=new LinkedHashMap<>();
        final Map<UUID,Vec3> at=new HashMap<>();final Map<UUID,String> names=new HashMap<>();final Map<UUID,List<String>> offered=new HashMap<>();
        /** A players' table's shells, by seat, and its pot. */
        public final Map<UUID,Integer> shells=new HashMap<>();public int pot;
        public int turn,a=-1,b=-1,c=-1,phase=UP;
        public final InBetween.Deck deck;
        /** The snow's seed, 0 for none. */
        public final long snow;
        final long opened;long shownAt;
        /** The block the cards are played on, as its state's id: under the middle of the seats. */
        public int surface;
        /** What was last said at the table. */
        public String said="";
        /** The next third card's outcome (InBetween.WIN, LOSE or POST), -1 for the deck's own: set by a host that means a hand to go so. */
        public int force=-1;
        /** How many hands each seat has played here. */
        public final Map<UUID,Integer> hands=new HashMap<>();
        /** Whether a dealer plays a hand of his own after each of the reader's; tests turn it off to see one hand alone. */
        public boolean dealerPlays=true;
        Table(@Nullable String key,ServerLevel level,@Nullable Host host,String title){
            this.id=next++;this.key=key;this.level=level;this.host=host;this.title=title;
            this.deck=new InBetween.Deck(level.random.nextLong());long seed=level.random.nextLong();this.snow=snows(seed)?seed:0;this.opened=level.getGameTime();
        }
        @Nullable public UUID turnId(){return seats.isEmpty()?null:seats.get(Math.floorMod(turn,seats.size()));}
        public int age(){return (int)Math.min(Integer.MAX_VALUE,level.getGameTime()-opened);}
        public boolean players(){return host==null;}
        public int played(UUID id){return hands.getOrDefault(id,0);}
        String name(@Nullable UUID id){return id==null?"":names.getOrDefault(id,"");}
    }

    static final Map<Integer,Table> TABLES=new LinkedHashMap<>();static final Map<String,Table> BY_KEY=new HashMap<>();static final Map<UUID,Table> SEATED=new HashMap<>();
    static int next=1;

    static long mix(long z){z=(z^(z>>>30))*0xbf58476d1ce4e5b9L;z=(z^(z>>>27))*0x94d049bb133111ebL;return z^(z>>>31);}
    /** Whether a game of this seed snows: one in {@link #SNOW_CHANCE}. */
    public static boolean snows(long seed){return seed!=0&&Long.remainderUnsigned(mix(seed),SNOW_CHANCE)==0;}

    /** The table a player sits at or watches. */
    @Nullable public static Table at(UUID p){return SEATED.get(p);}
    /** A dealer's table by its key. */
    @Nullable public static Table keyed(String key){return BY_KEY.get(key);}
    @Nullable public static Table table(int id){return TABLES.get(id);}
    /** Whether a table is still open. */
    public static boolean open(Table t){return TABLES.containsKey(t.id);}

    /**
     * A reader comes to a dealer's table: it opens for them with two cards up, or, if another reader is at it, they are told so and watch.
     * A reader at another table is got up from it first.
     */
    public static Table deal(ServerPlayer p,String key,Host host){
        var t=BY_KEY.get(key);
        if(t!=null&&!t.host.valid()){close(t,"");t=null;}
        if(t!=null){
            if(t.seats.contains(p.getUUID())||t.watchers.contains(p.getUUID())){send(t,p);return t;}
            var was=SEATED.get(p.getUUID());if(was!=null)leave(was,p.getUUID());
            t.watchers.add(p.getUUID());seat(t,p);t.said=host.busy(t.name(t.turnId()));sendAll(t);return t;
        }
        var was=SEATED.get(p.getUUID());if(was!=null)leave(was,p.getUUID());
        t=new Table(key,p.serverLevel(),host,host.title());TABLES.put(t.id,t);BY_KEY.put(key,t);
        t.seats.add(p.getUUID());seat(t,p);up(t);t.said=host.dealt(t,p);if(TABLES.containsKey(t.id))sendAll(t);return t;
    }

    static void seat(Table t,ServerPlayer p){
        SEATED.put(p.getUUID(),t);t.at.put(p.getUUID(),p.position());t.names.put(p.getUUID(),p.getGameProfile().getName());
        if(!t.watchers.contains(p.getUUID())){var at=new ArrayList<Vec3>();for(var id:t.seats){var v=t.at.get(id);if(v!=null)at.add(v);}t.surface=surface(t.level,at);}
    }
    /**
     * What the cards are played on: under the middle of {@code at}, the first block with a top to it (a floor, the ground, snow, a rug),
     * passing over a chair or seat the players sit in; the first that is not air if none has.
     */
    public static int surface(ServerLevel l,List<Vec3> at){
        if(at.isEmpty())return Block.getId(Blocks.AIR.defaultBlockState());
        double x=0,y=0,z=0;for(var v:at){x+=v.x;y+=v.y;z+=v.z;}x/=at.size();y/=at.size();z/=at.size();
        var start=BlockPos.containing(x,y-.01,z);BlockPos first=null;
        for(int i=0;i<5;i++){var p=start.below(i);var s=l.getBlockState(p);if(s.isAir())continue;if(first==null)first=p;
            if(s.is(BlockTags.WOOL_CARPETS)||s.is(Blocks.SNOW)||s.isFaceSturdy(l,p,Direction.UP))return Block.getId(s);}
        return Block.getId(first==null?Blocks.AIR.defaultBlockState():l.getBlockState(first));
    }

    /** Two cards up with room between them, the third face down. */
    static void up(Table t){var two=t.deck.two();t.a=two[0];t.b=two[1];t.c=-1;t.phase=UP;}

    /** What a seat did. Anything not theirs to do now is let be, and their view sent again. */
    public static void act(ServerPlayer p,CardActionPayload a){
        var t=TABLES.get(a.table());var id=p.getUUID();
        if(t==null||SEATED.get(id)!=t&&!t.asked.containsKey(id)){HousePackets.send(p,closed(a.table(),""));return;}
        switch(a.action()){
            case STAKE->stake(t,p,a.arg());
            case PASS->pass(t,p);
            case AGAIN->again(t,p);
            case CALL->{if(t.host!=null&&t.host.canCall(t,p)){t.said=t.host.call(t,p);if(TABLES.containsKey(t.id))sendAll(t);}}
            case LEAVE->{if(t.asked.containsKey(id))declined(t,id);else leave(t,id);}
            case SIT->sitIn(t,p);
            case NO->declined(t,id);
            default->{}
        }
        if(TABLES.containsKey(t.id)&&(SEATED.get(id)==t||t.asked.containsKey(id)))send(t,p);
    }

    static boolean theirs(Table t,ServerPlayer p){return t.phase==UP&&p.getUUID().equals(t.turnId())&&(t.host!=null||t.seats.size()>=2);}

    static void stake(Table t,ServerPlayer p,int i){
        if(!theirs(t,p))return;var offer=t.offered.get(p.getUUID());if(offer==null||i<0||i>=offer.size())return;
        String stake=offer.get(i);var id=p.getUUID();
        int c=t.force>=0?t.deck.pick(t.a,t.b,t.force):t.host!=null?t.host.third(t,p,stake):t.deck.draw();t.force=-1;
        int out=InBetween.outcome(t.a,t.b,c);t.c=c;t.phase=SHOWN;t.shownAt=t.level.getGameTime();t.hands.merge(id,1,Integer::sum);
        if(t.host!=null){
            String said=t.host.settle(t,p,stake,out);String own=t.dealerPlays?t.host.own(t,p,stake):"";t.said=own.isEmpty()?said:said+" "+own;
        }else{
            int amount=amount(stake),has=t.shells.getOrDefault(id,0);amount=Math.min(amount,Math.min(has,t.pot));
            String who=t.name(id),cards=InBetween.name(t.a)+" and "+InBetween.name(t.b)+": "+InBetween.name(c);
            if(out==InBetween.WIN){t.shells.put(id,has+amount);t.pot-=amount;t.said=who+" stakes "+amount+" on "+cards+". They take "+amount+".";}
            else if(out==InBetween.POST){int pay=Math.min(has,amount*2);t.shells.put(id,has-pay);t.pot+=pay;t.said=who+" stakes "+amount+" on "+cards+". The post. They pay "+pay+".";}
            else{t.shells.put(id,has-amount);t.pot+=amount;t.said=who+" stakes "+amount+" on "+cards+". They pay "+amount+".";}
        }
        sendAll(t);
    }

    static void pass(Table t,ServerPlayer p){
        if(!theirs(t,p))return;
        if(t.host!=null){
            t.hands.merge(p.getUUID(),1,Integer::sum);
            String said=t.host.passed(t,p),own=t.dealerPlays&&TABLES.containsKey(t.id)?t.host.own(t,p,null):"";t.said=own.isEmpty()?said:said+" "+own;t.phase=SHOWN;t.shownAt=t.level.getGameTime();sendAll(t);
        }else{t.said=t.name(p.getUUID())+" passes.";turn(t);}
    }

    static void again(Table t,ServerPlayer p){
        if(t.phase!=SHOWN||!t.seats.contains(p.getUUID()))return;
        if(t.host!=null){if(t.seats.get(0).equals(p.getUUID())){up(t);t.said=t.host.dealt(t,p);if(TABLES.containsKey(t.id))sendAll(t);}}else turn(t);
    }

    /** A players' table: the next seat with shells gets two cards; an empty pot is put in again by everyone; one seat holding every
     * shell starts a new game. */
    static void turn(Table t){
        if(t.seats.size()<2){t.phase=WAIT;sendAll(t);return;}
        int with=0;UUID last=null;for(var s:t.seats)if(t.shells.getOrDefault(s,0)>0){with++;last=s;}
        if(with<2){
            if(last!=null)t.said=t.name(last)+" has every shell. A new game.";
            for(var s:t.seats)t.shells.put(s,SHELLS);t.pot=0;with=t.seats.size();
        }
        if(t.pot<=0){for(var s:t.seats){int h=t.shells.getOrDefault(s,0);if(h>0){t.shells.put(s,h-1);t.pot++;}}t.said=(t.said.isEmpty()?"":t.said+" ")+"Everyone puts one in.";}
        for(int i=0;i<t.seats.size();i++){t.turn=Math.floorMod(t.turn+1,t.seats.size());if(t.shells.getOrDefault(t.turnId(),0)>0)break;}
        up(t);sendAll(t);
    }

    static int amount(String label){var w=label.trim().split(" ");try{return Integer.parseInt(w[w.length-1]);}catch(NumberFormatException e){return 0;}}

    /** What a seat may stake now. */
    static List<String> offer(Table t,ServerPlayer p){
        if(t.host!=null)return t.host.stakes(t,p);
        int most=Math.min(t.shells.getOrDefault(p.getUUID(),0),t.pot);var out=new ArrayList<String>();
        for(int v:AMOUNTS)if(v<=most)out.add("Stake "+v);
        if(most>0&&most!=1&&most!=2&&most!=5)out.add("Stake all "+most);
        return out;
    }

    /** Gets a seat or watcher up. A dealer's reader going closes the table; a players' table left with one seat and nobody asked closes. */
    public static void leave(Table t,UUID id){
        boolean seat=t.seats.contains(id);var p=t.level.getServer().getPlayerList().getPlayer(id);
        int turnAt=t.seats.indexOf(id),turn=Math.floorMod(t.turn,Math.max(1,t.seats.size()));
        t.seats.remove(id);t.watchers.remove(id);t.asked.remove(id);t.offered.remove(id);t.at.remove(id);if(SEATED.get(id)==t)SEATED.remove(id);
        if(p!=null)HousePackets.send(p,closed(t.id,""));
        if(t.host!=null){
            if(seat){if(p!=null)t.host.left(t,p,t.played(id));close(t,"");}
            return;
        }
        t.shells.remove(id);
        if(t.seats.size()<2&&t.asked.isEmpty()){close(t,t.seats.isEmpty()?"":t.name(id)+" gets up. Not enough at the table.");return;}
        if(t.seats.size()<2){t.phase=WAIT;sendAll(t);return;}
        if(turnAt>=0&&turnAt<turn)t.turn=turn-1;
        if(turnAt==turn){t.turn=turnAt-1;t.said=t.name(id)+" gets up.";turn(t);}else{t.said=t.name(id)+" gets up.";sendAll(t);}
    }

    /** Closes a table: every seat, watcher and one asked is told, with {@code why} on their screen's way out. */
    public static void close(Table t,String why){
        if(TABLES.remove(t.id)==null)return;if(t.key!=null)BY_KEY.remove(t.key,t);
        var everyone=new LinkedHashSet<UUID>(t.seats);everyone.addAll(t.watchers);everyone.addAll(t.asked.keySet());
        for(var id:everyone){if(SEATED.get(id)==t)SEATED.remove(id);var p=t.level.getServer().getPlayerList().getPlayer(id);if(p!=null)HousePackets.send(p,closed(t.id,why));}
        t.seats.clear();t.watchers.clear();t.asked.clear();
    }

    // ---- players' tables ----

    /**
     * A pack is dealt to another player: the holder sits (at a table of theirs, or one opened now) and the other is asked. What the holder
     * is told where it cannot be (the other at a table, too far, the seats full); empty when the other is asked.
     */
    public static String invite(ServerPlayer holder,ServerPlayer other,String title){
        if(other==holder)return "Nobody to deal to.";
        var mine=SEATED.get(holder.getUUID());
        if(mine!=null&&(mine.host!=null||!mine.seats.isEmpty()&&!mine.seats.get(0).equals(holder.getUUID())))return "You're at a table already.";
        if(SEATED.containsKey(other.getUUID())||askedAnywhere(other.getUUID()))return other.getGameProfile().getName()+" is at a table already.";
        if(other.level()!=holder.level()||other.distanceTo(holder)>4||!other.isAlive()||other.isSpectator())return "Nobody to deal to.";
        var t=mine;
        if(t==null){
            t=new Table(null,holder.serverLevel(),null,title);TABLES.put(t.id,t);t.seats.add(holder.getUUID());seat(t,holder);t.shells.put(holder.getUUID(),SHELLS);t.phase=WAIT;
        }
        if(t.seats.size()+t.asked.size()>=SEATS)return "The table is full.";
        t.asked.put(other.getUUID(),t.level.getGameTime());t.names.put(other.getUUID(),other.getGameProfile().getName());
        sendAll(t);return "";
    }

    static boolean askedAnywhere(UUID id){for(var t:TABLES.values())if(t.asked.containsKey(id))return true;return false;}

    static void sitIn(Table t,ServerPlayer p){
        var id=p.getUUID();if(!t.asked.containsKey(id))return;t.asked.remove(id);
        if(t.seats.size()>=SEATS||SEATED.containsKey(id)){HousePackets.send(p,closed(t.id,"The table is full."));if(t.seats.size()<2&&t.asked.isEmpty())close(t,"");return;}
        t.seats.add(id);seat(t,p);t.shells.put(id,SHELLS);t.said=t.name(id)+" sits in.";
        if(t.seats.size()==2&&(t.phase==WAIT||t.a<0)){t.turn=-1;t.pot=0;turn(t);}else sendAll(t);
    }

    static void declined(Table t,UUID id){
        if(t.asked.remove(id)==null)return;var p=t.level.getServer().getPlayerList().getPlayer(id);if(p!=null)HousePackets.send(p,closed(t.id,""));
        String who=t.name(id);
        if(t.seats.size()<2&&t.asked.isEmpty()){close(t,who+": no thanks.");return;}
        t.said=who+": no thanks.";sendAll(t);
    }

    // ---- views ----

    static CardTablePayload closed(int table,String why){return new CardTablePayload(table,CLOSED,"","","",false,-1,-1,-1,List.of(),why,false,0,0,"",0,0,0);}

    /** What one player at a table, or asked to it, sees. */
    public static CardTablePayload view(Table t,ServerPlayer p){
        var id=p.getUUID();String dealer=t.host==null?"":t.host.dealer();
        if(t.asked.containsKey(id)){var holder=t.seats.isEmpty()?"":t.name(t.seats.get(0));
            return new CardTablePayload(t.id,ASKED,t.title,dealer,holder,false,-1,-1,-1,List.of(),holder+" deals you in.",false,0,0,seats(t),t.snow,t.age(),t.surface);}
        int phase=t.host==null&&t.seats.size()<2?WAIT:t.phase;
        boolean mine=phase==UP&&id.equals(t.turnId())&&t.seats.contains(id);
        List<String> stakes=mine?offer(t,p):List.of();if(stakes.size()>CardTablePayload.STAKES)stakes=stakes.subList(0,CardTablePayload.STAKES);t.offered.put(id,stakes);
        String said=phase==WAIT?waiting(t):t.said;
        boolean call=t.host!=null&&(t.seats.contains(id)||t.watchers.contains(id))&&t.host.canCall(t,p);
        int a=phase==WAIT?-1:t.a,b=phase==WAIT?-1:t.b,c=phase==WAIT?-1:t.c;
        return new CardTablePayload(t.id,phase,t.title,dealer,t.name(t.turnId()),mine,a,b,c,stakes,said,call,t.host==null?t.shells.getOrDefault(id,0):0,t.pot,seats(t),t.snow,t.age(),t.surface);
    }

    static String waiting(Table t){var n=new ArrayList<String>();for(var id:t.asked.keySet())n.add(t.name(id));return n.isEmpty()?"Waiting for someone to sit in.":"Waiting on "+String.join(", ",n)+".";}

    /** Who sits at a players' table, with their shells; who watches a dealer's. */
    static String seats(Table t){
        var out=new ArrayList<String>();
        if(t.host==null)for(var id:t.seats)out.add(t.name(id)+" "+t.shells.getOrDefault(id,0));
        else for(var id:t.watchers)out.add(t.name(id));
        return t.host==null?String.join("  ·  ",out):out.isEmpty()?"":"Watching: "+String.join(", ",out);
    }

    public static void send(Table t,ServerPlayer p){HousePackets.send(p,view(t,p));}
    static void sendAll(Table t){
        var everyone=new LinkedHashSet<UUID>(t.seats);everyone.addAll(t.watchers);everyone.addAll(t.asked.keySet());
        for(var id:everyone){var p=t.level.getServer().getPlayerList().getPlayer(id);if(p!=null)send(t,p);}
    }

    // ---- the tick ----

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(e.getServer().getTickCount()%5==0)tick(e.getServer());}
    public static void tick(MinecraftServer s){
        for(var t:List.copyOf(TABLES.values())){
            if(t.host!=null&&!t.host.valid()){close(t,t.host.dealer()+" puts the cards away.");continue;}
            var everyone=new ArrayList<UUID>(t.seats);everyone.addAll(t.watchers);
            for(var id:everyone){if(!TABLES.containsKey(t.id))break;var p=s.getPlayerList().getPlayer(id);if(p==null||gone(t,p))leave(t,id);}
            if(!TABLES.containsKey(t.id))continue;
            for(var id:List.copyOf(t.asked.keySet())){var p=s.getPlayerList().getPlayer(id);var holder=t.seats.isEmpty()?null:s.getPlayerList().getPlayer(t.seats.get(0));
                if(p==null||holder==null||p.level()!=holder.level()||p.distanceTo(holder)>REACH||t.level.getGameTime()-t.asked.get(id)>ASK_FOR)declined(t,id);if(!TABLES.containsKey(t.id))break;}
            if(TABLES.containsKey(t.id)&&t.host==null&&t.phase==SHOWN&&t.level.getGameTime()-t.shownAt>=SHOWN_FOR)turn(t);
        }
    }

    /** Whether a seat has gone from the table: dead, a spectator, in another level, or more than six blocks from where they sat. */
    static boolean gone(Table t,ServerPlayer p){var at=t.at.get(p.getUUID());return !p.isAlive()||p.isSpectator()||p.level()!=t.level||at==null||p.position().distanceTo(at)>REACH;}

    @SubscribeEvent public static void stopped(ServerStoppedEvent e){TABLES.clear();BY_KEY.clear();SEATED.clear();}
}
