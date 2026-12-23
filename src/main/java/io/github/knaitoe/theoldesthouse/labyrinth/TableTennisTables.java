package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.labyrinth.TableTennis.*;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.TableTennisPayload;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): table tennis as it is played at a table in the world. Two players, one at each end, each with a paddle the
 * table lends them ({@link LentThings}); one alone can only serve. A player says where and when they struck and the server says whether they could
 * have: it knows the ball's whole way from the stroke before ({@link Flight}) and so does everyone near, who are sent each stroke as it is made and
 * see the same ball. Whoever uses a table that is taken puts their name down for the next game: the winner stays on.
 *
 * <p>Nothing of a game outlasts the server: a table is only a table.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class TableTennisTables {
    private TableTennisTables(){}
    /** How far from the middle a player may go and keep their end. */
    public static final double AWAY=7;
    /** Between a point and the next serve; and how late a claim may be, at least and at most. */
    public static final int PAUSE=24,SLACK=4,MOST=10;
    static final String ON="You're on. Take the paddle at the free end.";

    public static final class Table extends PairGame {
        public final Direction facing;
        /** The game on, or the last one until the next is begun; none until two have played here. */
        public @Nullable Score score;
        /** Who serves first in the next game. */
        public int first;
        public @Nullable Flight flight;public int serial;long since,ready;
        Table(GlobalPos at,Direction facing){super(at);this.facing=facing;}
        @Override public Vec3 middle(){return TableTennisBlock.middle(at.pos(),facing);}
        @Override double away(){return AWAY;}
        /** Whose hand the ball is in, or -1 while it is in play or nobody is here. */
        public int hand(){
            if(flight!=null)return -1;
            if(pair())return score==null||score.winner>=0?first:score.server();
            return who[0]!=null?0:who[1]!=null?1:-1;
        }
        /** When the stroke being played was made. */
        public long since(){return since;}
        Vec3 of(Vec3 world){return TableTennisBlock.toTable(at.pos(),facing,world);}
        CompoundTag info(long now){
            var t=players();
            if(score!=null){t.putIntArray("Points",score.points.clone());t.putInt("Winner",score.winner);}
            t.putInt("Hand",hand());t.putInt("Serial",serial);t.putInt("Ready",(int)Math.max(0,ready-now));
            if(flight!=null){t.put("Flight",flight.save());t.putInt("Age",(int)(now-since));}
            return t;
        }
    }
    static final Map<GlobalPos,Table> TABLES=new HashMap<>();
    public static @Nullable Table at(ServerLevel l,BlockPos anchor){return TABLES.get(GlobalPos.of(l.dimension(),anchor));}
    private static void cue(ServerPlayer p,String line){PairGame.cue(p,line);}

    /** A player uses a table: they take the end they stand at, or put their name down, or, crouching, put their paddle down. */
    public static void use(ServerPlayer p,BlockPos anchor){
        var l=p.serverLevel();var s=l.getBlockState(anchor);if(!TableTennisBlock.is(s)||p.isSpectator())return;
        var facing=s.getValue(TableTennisBlock.FACING);
        var t=TABLES.computeIfAbsent(GlobalPos.of(l.dimension(),anchor.immutable()),k->new Table(k,facing));
        int mine=t.placeOf(p.getUUID());
        if(mine>=0){
            if(p.isShiftKeyDown()){leave(l,t,mine);knock(l,t);cue(p,"You put the paddle down.");}
            else if(!t.holds(p))lend(p,t,mine);
            else cue(p,!t.pair()?"It takes two. The other end is free.":t.score==null?t.names[t.first]+" serves.":t.score.call()+".");
            sync(l,t);return;
        }
        if(t.pair()){t.list(p);return;}
        var held=t.heldFor(p);if(held!=null){if(!t.waiting.containsKey(p.getUUID()))t.waiting.put(p.getUUID(),PairGame.name(p));cue(p,held+" is next.");return;}
        int end=t.of(p.position()).x<0?0:1;
        if(t.who[end]!=null){cue(p,"This end is "+t.names[end]+"'s. The other one is free.");return;}
        if(!lend(p,t,end))return;
        t.sit(p,end);t.flight=null;t.ready=l.getGameTime()+PAUSE;t.touched=l.getGameTime();
        knock(l,t);if(t.taught.add(p.getUUID()))p.displayClientMessage(how(),false);t.sheet(p);
        if(t.pair()){
            // Whoever was here first serves; after a game, whoever lost it, or the one come in their place.
            if(t.score==null||t.score.winner<0){t.score=null;t.first=1-end;}
            t.call(l,t.names[0]+" and "+t.names[1]+". "+t.names[t.first]+" serves.");
        }else cue(p,"You take a paddle. It takes two: the other end is free.");
        sync(l,t);
    }
    private static void knock(ServerLevel l,Table t){var m=t.middle();l.playSound(null,m.x,m.y+TableTennis.TOP,m.z,CampGamesRegistry.TENNIS_PADDLE.get(),SoundSource.BLOCKS,.7F,.95F+l.random.nextFloat()*.1F);}
    /** Told once in a sitting to whoever takes a paddle, in the names their own keys have. */
    static Component how(){
        return Component.literal("Look where the ball should land. ").append(Component.keybind("key.use")).append(" plays it once it has bounced, ").append(Component.keybind("key.attack")).append(" drives it.").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC);
    }
    private static boolean lend(ServerPlayer p,Table t,int end){
        if(LentThings.hand(p,LentThings.mark(new ItemStack(end==0?CampGamesRegistry.PADDLE_RED.get():CampGamesRegistry.PADDLE_BLACK.get()),t.at,t.sitting,end)))return true;
        cue(p,"Your hands are full. Make room for a paddle.");return false;
    }
    /** Whether a paddle may stay where it is: one a table lent to this player, who is still at it. */
    public static boolean keeps(ServerPlayer p,ItemStack s){
        if(!LentThings.lent(s))return true;
        for(var t:TABLES.values())if(LentThings.from(s,t.at,t.sitting))return t.placeOf(p.getUUID())==LentThings.place(s)&&t.near(p);
        return false;
    }

    // ---------------------------------------------------------------------------------------------------------------------- the ball
    /** How much later than they struck it a player's word may reach the server. */
    static double slack(@Nullable ServerPlayer p){return p==null||p.connection==null?SLACK:Math.min(MOST,SLACK+Math.ceil(p.connection.latency()/50.0));}
    /**
     * A player strikes: the serve, if the ball is in their hand, or the ball the other sent them. {@code serial} is the last stroke they know of and
     * {@code time} how long that one had been under way for them. Refused, they are told how things stand and nothing has happened.
     */
    public static boolean stroke(ServerPlayer p,BlockPos anchor,int serial,double time,double depth,double across,boolean drive){
        var l=p.serverLevel();var t=at(l,anchor);if(t==null)return false;
        int end=t.placeOf(p.getUUID());
        if(end<0||serial!=t.serial||!Double.isFinite(time)||!Double.isFinite(depth)||!Double.isFinite(across)||!t.near(p)||!LentThings.from(p.getMainHandItem(),t.at,t.sitting))return refuse(p,t,serial);
        var me=t.of(p.position());double stand=end==0?-me.x:me.x;if(stand<.3||Math.abs(me.y)>1.6)return refuse(p,t,serial);
        long now=l.getGameTime();var kind=drive?Kind.DRIVE:Kind.PUSH;Flight next;
        if(t.flight==null){
            if(t.hand()!=end||now<t.ready)return refuse(p,t,serial);
            if(stand>4||Math.abs(me.z)>2.6){cue(p,"Come up to the table to serve.");return refuse(p,t,serial);}
            if(t.pair()&&(t.score==null||t.score.winner>=0))t.score=new Score(end);
            next=TableTennis.serve(serial+1,end,depth,across,kind,me.z);
            CarcassHunt.noise(p,anchor);
        }else{
            var f=t.flight;double age=now-t.since;
            // Their clock may run a little ahead when the server is slow, and behind by what their words are on the way.
            if(f.from==end||time>age+3||time<age-slack(p)||!f.hittable(time))return refuse(p,t,serial);
            var ball=f.at(time);double stretch=Math.hypot(ball.x-me.x,ball.z-me.z);
            if(stretch>TableTennis.REACH+.4||ball.y-me.y<TableTennis.LOW-.1||ball.y-me.y>TableTennis.HIGH+.1)return refuse(p,t,serial);
            next=TableTennis.strike(f,time,depth,across,kind,stand,Math.min(stretch,TableTennis.REACH));
        }
        t.serial=next.serial;t.flight=next;t.since=now;t.touched=now;sync(l,t);return true;
    }
    private static boolean refuse(ServerPlayer p,Table t,int serial){
        var info=t.info(p.serverLevel().getGameTime());info.putInt("Refused",serial);HousePackets.send(p,new TableTennisPayload(t.at.pos(),info));return false;
    }
    /** The ball in play, one tick on: whose point it is, once that is plain. */
    private static void play(ServerLevel l,Table t,long now){
        var f=t.flight;if(f==null)return;double age=now-t.since;
        if(!t.pair()){
            // Alone there is nobody to send it back. It is fetched, and may be served again.
            if(age>=Math.max(f.dead,f.endAt)+20){t.flight=null;t.ready=now;sync(l,t);}
            return;
        }
        switch(f.end){
            case LET->{if(age>=f.open+10){t.flight=null;t.ready=now+PAUSE/2;t.call(l,"Off the net. "+t.names[f.from]+" serves again.");sync(l,t);}}
            case IN->{if(age>=f.dead+slack(t.player(l.getServer(),1-f.from)))point(l,t,f.from,now);}
            default->{if(age>=f.endAt+4)point(l,t,1-f.from,now);}
        }
    }
    private static void point(ServerLevel l,Table t,int end,long now){
        if(t.score==null)return;t.score.point(end);t.flight=null;t.ready=now+PAUSE;
        if(t.score.winner<0){t.call(l,t.score.call()+". "+t.names[t.score.server()]+" serves.");sync(l,t);return;}
        int lost=1-end;t.first=lost;
        t.call(l,"Game to "+t.names[end]+", "+t.score.points[end]+"-"+t.score.points[lost]+".");
        if(t.next(l,ON)){var loser=t.player(l.getServer(),lost);stand(l,t,lost);if(loser!=null)cue(loser,"Game to "+t.names[end]+". "+t.waiting.get(t.called)+" is next.");}
        sync(l,t);
    }

    // ------------------------------------------------------------------------------------------------------------------ coming and going
    private static void stand(ServerLevel l,Table t,int end){
        var p=t.player(l.getServer(),end);if(p!=null)t.take(p);
        t.who[end]=null;t.names[end]="";t.flight=null;
    }
    /** A player goes from their end. What was being played is not played out. */
    static void leave(ServerLevel l,Table t,int end){
        String name=t.names[end];boolean pair=t.pair(),on=t.score!=null&&t.score.winner<0&&t.score.begun();
        stand(l,t,end);if(on)t.score=null;t.ready=l.getGameTime();
        if(pair){t.first=1-end;var other=t.player(l.getServer(),1-end);if(other!=null)cue(other,name+(on?" has put the paddle down. Nobody's game.":" has put the paddle down."));}
        t.next(l,ON);
    }
    static void sync(ServerLevel l,Table t){
        var payload=new TableTennisPayload(t.at.pos(),t.info(l.getGameTime()));
        for(var p:l.players())if(p.position().distanceToSqr(t.middle())<PairGame.WATCH*PairGame.WATCH)HousePackets.send(p,payload);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();
        for(var it=TABLES.values().iterator();it.hasNext();){
            var t=it.next();var l=s.getLevel(t.at.dimension());
            var b=l==null||!Chunks.here(l,t.at.pos())?null:l.getBlockState(t.at.pos());
            if(b==null||!TableTennisBlock.is(b)||b.getValue(TableTennisBlock.FACING)!=t.facing){t.takeAll(s);it.remove();continue;}
            long now=l.getGameTime();play(l,t,now);
            if(s.getTickCount()%10!=0)continue;
            boolean changed=false;
            for(int i=0;i<2;i++)if(t.gone(s,i)){leave(l,t,i);changed=true;}
            if(t.idle(now)){for(int i=0;i<2;i++)if(t.who[i]!=null){var p=t.player(s,i);leave(l,t,i);if(p!=null)cue(p,PairGame.IDLE_LINE);}changed=true;}
            t.hurry(l,ON);t.sheets(l,CampPlanItem.Plan.TABLE_TENNIS);
            // Now and then all of it is sent again, for whoever has just walked up.
            if(changed||s.getTickCount()%100==0)sync(l,t);
            if(t.nobody()){sync(l,t);it.remove();}
        }
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent e){for(var t:TABLES.values())t.takeAll(e.getServer());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){TABLES.clear();}
    /** Puts every table away with what it lent. */
    public static void clearAll(MinecraftServer s){for(var t:TABLES.values())t.takeAll(s);TABLES.clear();}
}
