package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.labyrinth.ArcheryGame.Ring;
import io.github.knaitoe.theoldesthouse.network.ArcheryPayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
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
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): archery as it is shot at a target in the world. Two archers, each with one of the target's bows, loose an
 * arrow each in turn ({@link ArcheryGame}); one alone can practice. The first arrow of a match is loosed from wherever its archer stands, no nearer
 * than {@link #NEAREST}, and that is the line: the other may not step over it. Everyone near sees the arrows fly and the score on the slate, and
 * whoever uses a target that is taken puts their name down for the next match.
 *
 * <p>The range's arrows do no harm and are nobody's to keep. Nothing of a match outlasts the server.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class ArcheryRanges {
    private ArcheryRanges(){}
    /** How far from the target an archer may go and keep the bow, the least they must stand back, and how much of a step over the line is let go. */
    public static final double AWAY=40,NEAREST=8,GRACE=.6;
    /** After an arrow, and after an end, before the next; and how many arrows one who practices leaves in the straw. */
    public static final int PAUSE=12,COUNT=60,LEFT=6;
    static final String ON="You're on. Take the free bow from the target.";

    public static final class Range extends PairGame {
        public final Direction facing;public @Nullable ArcheryGame game;public int first;
        /** How far back the match is shot from. */
        public double line;
        /** Loosed and not yet down, and standing in the straw. */
        final List<RangeArrow> flying=new ArrayList<>(),standing=new ArrayList<>();
        long ready;boolean count;
        Range(GlobalPos at,Direction facing){super(at);this.facing=facing;}
        @Override public Vec3 middle(){return ArcheryTargetBlock.middle(at.pos(),facing);}
        @Override double away(){return AWAY;}
        public int arrows(){return standing.size();}
        /** Whose arrow it is, or -1 while nobody may loose one. One alone may always. */
        public int turn(){return pair()?game==null||game.winner>=0?first:game.turn():who[0]!=null?0:who[1]!=null?1:-1;}
        boolean open(int place,long now){return place>=0&&place==turn()&&flying.isEmpty()&&now>=ready;}
        CompoundTag info(){
            var t=players();t.putInt("Turn",turn());
            if(game!=null){t.putIntArray("Total",game.total.clone());t.putIntArray("Shot",game.shot.clone());t.putInt("Winner",game.winner);t.putBoolean("Level",game.level());}
            return t;
        }
    }
    static final Map<GlobalPos,Range> RANGES=new HashMap<>();
    public static @Nullable Range at(ServerLevel l,BlockPos foot){return RANGES.get(GlobalPos.of(l.dimension(),foot));}
    private static void cue(ServerPlayer p,String line){PairGame.cue(p,line);}

    /** A player uses a target: they take a bow from it, or put their name down, or, crouching, hang their bow up again. */
    public static void use(ServerPlayer p,BlockPos foot){
        var l=p.serverLevel();var s=l.getBlockState(foot);if(!ArcheryTargetBlock.is(s)||p.isSpectator())return;
        var facing=s.getValue(ArcheryTargetBlock.FACING);
        var r=RANGES.computeIfAbsent(GlobalPos.of(l.dimension(),foot.immutable()),k->new Range(k,facing));
        int mine=r.placeOf(p.getUUID());
        if(mine>=0){
            if(p.isShiftKeyDown()){leave(l,r,mine);cue(p,"You hang the bow up again.");}
            else if(!r.holds(p))lend(p,r,mine);
            else cue(p,!r.pair()?"It takes two for a match. The other bow is free.":r.names[r.turn()]+"'s arrow.");
            sync(l,r);return;
        }
        if(r.pair()){r.list(p);return;}
        var held=r.heldFor(p);if(held!=null){r.waiting.putIfAbsent(p.getUUID(),PairGame.name(p));cue(p,held+" is next.");return;}
        int place=r.who[0]==null?0:1;
        if(!lend(p,r,place))return;
        r.sit(p,place);r.ready=l.getGameTime()+PAUSE;pull(l,r);r.touched=l.getGameTime();
        if(r.taught.add(p.getUUID()))p.displayClientMessage(how(),false);r.sheet(p);
        if(r.pair()){
            // Whoever was here first looses first; after a match, whoever lost it, or the one come in their place.
            if(r.game==null||r.game.winner<0)r.first=1-place;
            r.game=null;r.call(l,r.names[0]+" and "+r.names[1]+". "+r.names[r.first]+"'s arrow.");
        }else cue(p,"You take a bow. It takes two for a match: the other is free.");
        sync(l,r);
    }
    /** Told once in a sitting to whoever takes a bow, in the names their own keys have. */
    static Component how(){
        return Component.literal("Go back to the line. Hold ").append(Component.keybind("key.use")).append(" to draw and let go to loose. Aim a little high; crouching steadies it.").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC);
    }
    private static boolean lend(ServerPlayer p,Range r,int place){
        if(LentThings.hand(p,LentThings.mark(new ItemStack(place==0?CampGamesRegistry.BOW_RED.get():CampGamesRegistry.BOW_BLUE.get()),r.at,r.sitting,place)))return true;
        cue(p,"Your hands are full. Make room for a bow.");return false;
    }
    private static @Nullable Range of(ItemStack s){for(var r:RANGES.values())if(LentThings.from(s,r.at,r.sitting))return r;return null;}
    /** Whether a bow may stay where it is: one a target lent to this player, who is still at it. */
    public static boolean keeps(ServerPlayer p,ItemStack s){
        if(!LentThings.lent(s))return true;
        var r=of(s);return r!=null&&r.placeOf(p.getUUID())==LentThings.place(s)&&r.near(p);
    }
    /** Said to one who draws out of turn. */
    static void hold(ServerPlayer p,ItemStack s){
        var r=of(s);if(r==null)return;int mine=r.placeOf(p.getUUID());
        if(mine>=0&&mine!=r.turn())cue(p,"It's "+r.names[r.turn()]+"'s arrow.");
    }

    // -------------------------------------------------------------------------------------------------------------------- the arrows
    /** An archer lets go of the string. The arrow flies where they were looking, as the bow had wandered by then (RangeBowItem). */
    static void loose(ServerPlayer p,ItemStack s,int held){
        var r=of(s);if(r==null)return;var l=p.serverLevel();int mine=r.placeOf(p.getUUID());float pull=RangeBowItem.pull(held);
        if(mine<0||!r.near(p)||pull<.1F)return;
        if(!r.open(mine,l.getGameTime())){hold(p,s);return;}
        double back=ArcheryTargetBlock.before(r.at.pos(),r.facing,p.position());
        if(back<NEAREST){cue(p,"Stand back from the target. Eight blocks, at least.");return;}
        boolean match=r.pair();
        if(match&&r.game!=null&&r.game.winner<0&&r.game.begun()&&back<r.line-GRACE){cue(p,"You're over the line. "+r.names[r.first]+" shot from farther back.");return;}
        if(match&&(r.game==null||r.game.winner>=0)){r.game=new ArcheryGame(r.first);clear(r);}
        if(match&&!r.game.begun())r.line=back;
        var sway=RangeBowItem.sway(held,p.isShiftKeyDown(),RangeBowItem.phase(p.getUUID(),held(r,mine)));
        var dir=Vec3.directionFromRotation((float)(p.getXRot()+sway[1]),(float)(p.getYRot()+sway[0]));
        shoot(l,r,p,p.getEyePosition().add(0,-.1,0),dir.scale(pull*RangeBowItem.SPEED),mine);
        r.touched=l.getGameTime();sync(l,r);
    }
    /** Which of their own arrows an archer is on, for how their aim wanders. */
    static int held(Range r,int place){return r.game==null||r.game.winner>=0?0:r.game.shot[place];}
    static RangeArrow shoot(ServerLevel l,Range r,@Nullable ServerPlayer p,Vec3 from,Vec3 way,int place){
        var a=new RangeArrow(l,p,from,r.at.pos(),r.sitting,place);a.shoot(way.x,way.y,way.z,(float)way.length(),0);
        r.flying.add(a);l.addFreshEntity(a);
        l.playSound(null,from.x,from.y,from.z,CampGamesRegistry.BOW_LOOSE.get(),SoundSource.PLAYERS,.8F,.95F+l.random.nextFloat()*.1F);return a;
    }
    /** Whether an arrow still belongs to a sitting at its target (one that does not is gone). */
    static boolean knows(RangeArrow a){var r=a.target==null?null:RANGES.get(GlobalPos.of(a.level().dimension(),a.target));return r!=null&&r.sitting==a.sitting;}
    /** An arrow has come down: in the face, in the straw or wide of it. */
    static void landed(RangeArrow a,Ring ring,double distance){
        if(!(a.level() instanceof ServerLevel l)||a.target==null)return;var r=at(l,a.target);if(r==null||!r.flying.remove(a))return;
        r.standing.add(a);r.ready=l.getGameTime()+PAUSE;int who=a.place();
        if(!r.pair()||r.game==null){
            r.call(l,ring.line());while(r.standing.size()>LEFT)r.standing.remove(0).discard();
            sync(l,r);return;
        }
        var g=r.game;boolean extra=g.level();g.arrow(ring,distance);
        String line=r.names[who]+": "+(ring==Ring.MISS?"wide":ring.called.toLowerCase(Locale.ROOT)+(extra?"":", "+ring.counts))+". ";
        if(g.winner>=0){over(l,r,line);return;}
        if(g.level()&&!extra)line+="Level at "+g.total[0]+". One more each, nearest the middle.";
        else if(!extra)line+=r.names[0]+" "+g.total[0]+", "+r.names[1]+" "+g.total[1]+".";
        else if(g.next()==0)line+="No nearer. Again.";
        r.call(l,line);
        // The end is counted before its arrows are drawn.
        if(g.next()==0){r.count=true;r.ready=l.getGameTime()+COUNT;}
        sync(l,r);
    }
    private static void over(ServerLevel l,Range r,String line){
        var g=r.game;int won=g.winner,lost=1-won;r.first=lost;r.count=true;r.ready=l.getGameTime()+COUNT;
        r.call(l,line+r.names[won]+" has it, "+(g.total[0]==g.total[1]?"nearest the middle.":g.total[won]+" to "+g.total[lost]+"."));
        if(r.next(l,ON)){var loser=r.player(l.getServer(),lost);stand(l,r,lost);if(loser!=null)cue(loser,r.names[won]+" has it. "+r.waiting.get(r.called)+" is next.");}
        sync(l,r);
    }
    /** The arrows are pulled out of the straw, for everyone near to hear. */
    private static void pull(ServerLevel l,Range r){
        if(!r.standing.isEmpty()){var m=r.middle();l.playSound(null,m.x,m.y,m.z,CampGamesRegistry.ARROWS_PULLED.get(),SoundSource.BLOCKS,.8F,.95F+l.random.nextFloat()*.1F);}clear(r);
    }
    private static void clear(Range r){for(var a:r.flying)a.discard();for(var a:r.standing)a.discard();r.flying.clear();r.standing.clear();r.count=false;}

    // ---------------------------------------------------------------------------------------------------------------- coming and going
    private static void stand(ServerLevel l,Range r,int place){var p=r.player(l.getServer(),place);if(p!=null)r.take(p);r.who[place]=null;r.names[place]="";}
    /** An archer goes. What was being shot is not shot out. */
    static void leave(ServerLevel l,Range r,int place){
        String name=r.names[place];boolean pair=r.pair(),on=r.game!=null&&r.game.winner<0&&r.game.begun();
        stand(l,r,place);if(r.game!=null&&r.game.winner<0)r.game=null;clear(r);r.ready=l.getGameTime();
        if(pair){r.first=1-place;var other=r.player(l.getServer(),1-place);if(other!=null)cue(other,name+(on?" has hung the bow up. Nobody's match.":" has hung the bow up."));}
        r.next(l,ON);
    }
    static void sync(ServerLevel l,Range r){
        turns(l,r);var payload=new ArcheryPayload(r.at.pos(),r.info());
        for(var p:l.players())if(p.position().distanceToSqr(r.middle())<PairGame.WATCH*PairGame.WATCH)HousePackets.send(p,payload);
    }
    /** Each bow knows whether it may be drawn, so that its archer's own screen does too. */
    private static void turns(ServerLevel l,Range r){
        long now=l.getGameTime();
        for(int i=0;i<2;i++){var p=r.player(l.getServer(),i);if(p==null)continue;boolean open=r.open(i,now);
            for(var s:p.getInventory().items)if(LentThings.from(s,r.at,r.sitting))LentThings.free(s,open);
            for(var s:p.getInventory().offhand)if(LentThings.from(s,r.at,r.sitting))LentThings.free(s,open);}
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();
        for(var it=RANGES.values().iterator();it.hasNext();){
            var r=it.next();var l=s.getLevel(r.at.dimension());
            var b=l==null||!Chunks.here(l,r.at.pos())?null:l.getBlockState(r.at.pos());
            if(b==null||!ArcheryTargetBlock.is(b)||b.getValue(ArcheryTargetBlock.FACING)!=r.facing){r.takeAll(s);clear(r);it.remove();continue;}
            long now=l.getGameTime();
            // One that went out of the world on its way, or on and on, is wide like any other.
            for(var a:List.copyOf(r.flying))if(a.lost(now)){a.discard();landed(a,Ring.MISS,0);}
            if(r.count&&now>=r.ready)pull(l,r);
            turns(l,r);
            if(s.getTickCount()%10!=0)continue;
            boolean changed=false;
            for(int i=0;i<2;i++)if(r.gone(s,i)){leave(l,r,i);changed=true;}
            if(r.idle(now)){for(int i=0;i<2;i++)if(r.who[i]!=null){var p=r.player(s,i);leave(l,r,i);if(p!=null)cue(p,PairGame.IDLE_LINE);}changed=true;}
            r.hurry(l,ON);r.sheets(l,CampPlanItem.Plan.ARCHERY);
            if(changed||s.getTickCount()%100==0)sync(l,r);
            if(r.nobody()){clear(r);sync(l,r);it.remove();}
        }
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent e){for(var r:RANGES.values())r.takeAll(e.getServer());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){RANGES.clear();}
    /** Puts every target away with what it lent. */
    public static void clearAll(MinecraftServer s){for(var r:RANGES.values()){r.takeAll(s);clear(r);}RANGES.clear();}
}
