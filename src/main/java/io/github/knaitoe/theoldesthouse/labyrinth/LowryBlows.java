package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.YardCrawlPayload;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 0.4.795, Until Evening, the camp, part 6 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-6.md): a blow. Everyone at
 * Lowry can be hit, and nobody has a health bar.
 * <ul>
 * <li>Every blow a reader lands on one of Lowry's people comes here (LiteraryActor.hurt), and nowhere else: inside Lowry the House's
 * courtesy count does not run, and no number of blows sends the reader back to it. One blow counts for each striker each {@link #GAP}.</li>
 * <li>A blow is heard and seen where it lands. What the one struck and the rest of the six think of the reader falls for it.</li>
 * <li>{@link #DOWN_AT} blows put one of the six down where they sit (LowryBeat's {@code downed}, until the dawn); {@link #KILL_AT} more,
 * while they are down, kill them ({@link LowryDeaths#STRUCK}), and they lie where they fell until they are carried. The weak and worse
 * go down sooner and die sooner. Benny, and Walt before the night after day 17, go down and stay down until the dawn (builder's call
 * 1). One in a scene takes the blow, but is downed only once they are out of it, and killed only by a blow then. 0.4.826: on a coach, and
 * until the readers are off it at the bay, a blow is felt and answered and counts for nothing.</li>
 * <li>They answer by temperament: Walt and Odile plead; Benny calls Ro; Ro and Mrs. Tran hit back. Daniel is not hurt: he cries out and
 * runs to his mother, and stands with his face to her a while (the owner's answer 1), and Mrs. Tran hits back for him.</li>
 * <li>Task 3: the game's own blows between two readers in the stay are held at down (builder's call 13): no harm, and {@link #DOWN_AT}
 * put the one struck on the floor where they are for {@link #READER_DOWN_FOR}, and nobody strikes from the floor. The six think less of
 * the one who struck.</li>
 * <li>A reader who kills one of the six has it kept as their own ({@code Killed}, {@code KilledList}), and the camp keeps who did it.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryBlows {
    private LowryBlows(){}
    /** Blows that put one down, and more while they are down that kill; fewer for the weak and worse; ticks between two blows of one striker
     * that both count. */
    public static final int DOWN_AT=4,WEAK_DOWN=2,KILL_AT=5,WEAK_KILL=3,GAP=10;
    /** How long the boy hides by his mother after a blow, and the longest his run to her may take. */
    public static final int HIDE_FOR=400,RUN_LONGEST=80;
    /** How long a reader put down by another reader lies there. */
    public static final int READER_DOWN_FOR=200;
    /** 0.4.826: one put down who is this far from where they fell did not crawl there: the stay has moved them. */
    private static final double MOVED=8;
    /** What the one struck thinks of the reader for each blow, and each other living one of the six; what a hit back costs the reader's bar. */
    static final int STRUCK=-2,SAW=-1,HIT_BACK_COST=1;
    /** In {@code Run.struck}: the other camps' people down by who in the low bits, and those of their crowd a reader killed this many above. */
    static final int DEAD=32;

    private static boolean six(int w){return w>=0&&w<LowryBox.SIX;}
    /** Weak or worse, by how they are now. */
    static boolean weak(UntilEvening.Run r,int w){return six(w)&&LowryCamp.state(r.need[w],r.warmth[w])<=LowryCamp.WEAK;}
    /** Able to answer with their hands: living, not down, not dying, and weak or better. */
    private static boolean able(UntilEvening.Run r,int w){
        return six(w)&&!LowryDeaths.gone(r,w)&&!r.dying.containsKey(w)&&(r.downed>>>w&1)==0&&LowryCamp.state(r.need[w],r.warmth[w])>=LowryCamp.WEAK;
    }
    /** 0.4.826: whether a blow counts: only at the bay, once the readers are off the coach. Before it, and on the road out, nobody is put
     * down or killed by one, nor sent across the terminal: they keep their seats. */
    private static boolean counts(UntilEvening.Run r){return r.bayDown&&r.leg==LowryRide.Leg.AT_BAY;}
    /** Whether one of Lowry's people is in a scene under way, and so is not downed or killed by a blow until they are out of it. */
    static boolean inScene(UntilEvening.Run r,int w){
        return LowryScenes.busy(r,w)||LowryBeat.busy(r,w)||LowryMeal.busy(r,w)||LowryGannett.busy(r,w)||LowryWatch.busy(r,w)||LowryLast.busy(r,w);
    }

    /** A reader's blow on one of Lowry's people. True when it was taken here (always, for one of them). */
    public static boolean struck(ServerPlayer p,LiteraryActor a){
        if(!LowryPeople.is(a))return false;
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);var r=b==null?null:UntilEvening.run(b);if(r==null)return true;
        var l=p.serverLevel();int who=LowryPeople.who(a);
        if(who<0||who>=LowryPeople.CAST||LowryPeople.find(l,r.base,who)!=a||LowryDeaths.gone(r,who))return true;
        var id=p.getUUID();Long last=r.hitAt.get(id);
        if(last!=null&&r.now-last<GAP||onTheFloor(r,id))return true;
        r.hitAt.put(id,r.now);
        l.getChunkSource().broadcast(a,new ClientboundHurtAnimationPacket(a));
        l.playSound(null,a.getX(),a.getY(),a.getZ(),LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);
        if(!six(who)){other(l,r,p,a,who);UntilEvening.save(l,r);return true;}
        LowryRegard.change(r,id,who,STRUCK);
        for(int w=0;w<LowryBox.SIX;w++)if(w!=who&&!LowryDeaths.gone(r,w))LowryRegard.change(r,id,w,SAW);
        if(who==LowryPeople.DANIEL){if(counts(r))hide(r);say(l,r,a,LowryTexts.left(r,LowryTexts.DANIEL_CRY));hitBack(l,r,p,LowryPeople.TRAN,LowryTexts.TRAN_FOR_HIM);UntilEvening.save(l,r);return true;}
        if(!counts(r)){answer(l,r,p,a,who);UntilEvening.save(l,r);return true;}
        r.hits[who]++;int down=weak(r,who)?WEAK_DOWN:DOWN_AT,kill=down+(weak(r,who)?WEAK_KILL:KILL_AT);
        if(inScene(r,who)){if(r.hits[who]>=down)r.downAfter|=1<<who;}
        else{
            if(r.hits[who]>=kill&&LowryBeat.killable(r,who)){killed(l,r,p,who);UntilEvening.save(l,r);return true;}
            if(r.hits[who]>=down&&(r.downed>>>who&1)==0){r.downed|=1<<who;home(l,r,who);say(l,r,a,LowryTexts.BLOWS_DOWN);UntilEvening.save(l,r);return true;}
        }
        if((r.downed>>>who&1)!=0){say(l,r,a,LowryTexts.BLOWS_DOWN);UntilEvening.save(l,r);return true;}
        answer(l,r,p,a,who);
        UntilEvening.save(l,r);return true;
    }

    /** How one of the six answers a blow, by temperament. */
    private static void answer(ServerLevel l,UntilEvening.Run r,ServerPlayer p,LiteraryActor a,int who){
        switch(who){
            case LowryPeople.WALT->say(l,r,a,LowryTexts.left(r,pick(l,LowryTexts.WALT_PLEAS)));
            case LowryPeople.ODILE->say(l,r,a,pick(l,LowryTexts.ODILE_PLEAS));
            // 0.4.826: he calls nobody who cannot come.
            case LowryPeople.BENNY->{say(l,r,a,able(r,LowryPeople.RO)&&!inScene(r,LowryPeople.RO)?LowryTexts.BENNY_CALLS:LowryTexts.BENNY_ALONE);hitBack(l,r,p,LowryPeople.RO,LowryTexts.HIT_BACK);}
            case LowryPeople.RO->hitBack(l,r,p,LowryPeople.RO,LowryTexts.HIT_BACK);
            case LowryPeople.TRAN->hitBack(l,r,p,LowryPeople.TRAN,LowryTexts.TRAN_BACK);
            default->{}
        }
    }
    /** {@code by} hits the reader back, if they are able and not in a scene: a blow on the reader, knocked back a step, their bar a little
     * lower (never below one), and said to them. */
    static void hitBack(ServerLevel l,UntilEvening.Run r,ServerPlayer p,int by,String line){
        if(!able(r,by)||inScene(r,by))return;var a=LowryPeople.find(l,r.base,by);if(a==null)return;
        p.knockback(.5,a.getX()-p.getX(),a.getZ()-p.getZ());p.hurtMarked=true;
        l.getChunkSource().broadcastAndSend(p,new ClientboundHurtAnimationPacket(p));
        l.playSound(null,p.getX(),p.getY(),p.getZ(),LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);
        int g=LowryHunger.gauge(p);if(g>1)LowryHunger.gauge(p,Math.max(1,g-HIT_BACK_COST));
        a.sayTo(p,LowryTexts.NAMES[by],line);a.speaks(line);
    }
    /** One of the six struck to death by a reader: they lie where they fell (LowryBeat's {@code fell}); the camp keeps who did it, and the
     * reader keeps it as their own. */
    private static void killed(ServerLevel l,UntilEvening.Run r,ServerPlayer p,int who){
        r.dying.remove(who);r.dyingOf.remove(who);LowryDeaths.fall(r,who,LowryDeaths.STRUCK);r.share.get(who).clear();r.stilled.add(who);
        r.fell|=1<<who;r.downed&=~(1<<who);
        String name=p.getGameProfile().getName();r.killedBy.put(who,name);
        var d=LabyrinthData.get(l.getServer());var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        kept(own,who,r.day);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        home(l,r,who);
    }
    /** The reader's own: one more killed, and who, on which day of the board, in the order they did it. */
    static void kept(CompoundTag own,int who,int day){
        // The final review of part 6: one of the six only; one of another camp's crowd is kept in the list, not counted as the camp's.
        if(six(who))own.putInt("Killed",own.getInt("Killed")+1);
        var list=own.getList("KilledList",net.minecraft.nbt.Tag.TAG_COMPOUND);var one=new CompoundTag();one.putString("Name",LowryTexts.killed(who));one.putInt("Day",LowryAccount.board(day));
        list.add(one);own.put("KilledList",list);
    }
    /** The other camps' named people (builder's call 1), and the one who walks out on day 2: they go down and get up again. */
    static boolean named(int w){
        return w>=LowryPeople.RUDD&&w<=LowryPeople.ADA||w==LowryPeople.GANNETT_B||w==LowryPeople.WALKER||w==LowryPeople.DRIVER||w==LowryPeople.CLERK||w==LowryPeople.LONNIE;
    }
    /** Corliss's three, fed and strong: a blow does not put them down. */
    private static boolean corliss(int w){return w==LowryPeople.RUDD||w==LowryPeople.DENA||w==LowryPeople.COPE;}
    /**
     * Task 2: a blow on one not of the six. The driver, the clerk and Lonnie have no camp at the terminal: a blow is only a blow, as it is
     * on anyone where it does not count (0.4.826). Anyone else goes down at {@link #DOWN_AT} and is up at the dawn, and the unnamed among
     * them die at {@link #KILL_AT} more, lying on the floor in front of their chair until the dawn. Their camp answers: in the waking day,
     * Cope (or Dena, or Rudd) beats the reader down.
     */
    private static void other(ServerLevel l,UntilEvening.Run r,ServerPlayer p,LiteraryActor a,int who){
        if(!counts(r)||who==LowryPeople.DRIVER||who==LowryPeople.CLERK||who==LowryPeople.LONNIE){say(l,r,a,LowryTexts.BLOW_HEY);return;}
        r.hits[who]++;
        boolean down=(r.struck>>>who&1L)!=0;
        if(!corliss(who)&&!inScene(r,who)){
            if(down&&r.hits[who]>=DOWN_AT+KILL_AT&&!named(who)&&LowryBeat.killable(r,who)){crowdKilled(l,r,p,who);answered(l,r,p);return;}
            if(!down&&r.hits[who]>=DOWN_AT){r.struck|=1L<<who;down=true;home(l,r,who);}
        }
        say(l,r,a,down?LowryTexts.BLOWS_DOWN:who==LowryPeople.COPE?LowryTexts.COPE_STRUCK:LowryTexts.CALL_COPE);
        answered(l,r,p);
    }
    /** One of the other camps' crowd struck to death: they lie on the floor in front of their chair until the dawn. */
    private static void crowdKilled(ServerLevel l,UntilEvening.Run r,ServerPlayer p,int who){
        LowryDeaths.struck(r,who);r.struck=r.struck&~(1L<<who)|1L<<(who+DEAD);r.killedBy.put(who,p.getGameProfile().getName());
        var d=LabyrinthData.get(l.getServer());var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        kept(own,who,r.day);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        home(l,r,who);
    }
    /** Their camp answers, in the terminal in the waking day: Cope, or Dena, or Rudd, whoever is free, beats the reader down where they
     * stood when they struck. One answer at a time. 0.4.826: on what was under their feet, though they struck in a jump. */
    private static void answered(ServerLevel l,UntilEvening.Run r,ServerPlayer p){
        if(!r.bayDown||r.nightAt>=0||r.leg!=LowryRide.Leg.AT_BAY)return;
        for(var s:r.beatings)if(p.getUUID().equals(s.reader))return;
        var feet=p.position().add(0,.1,0);var under=l.clip(new ClipContext(feet,feet.add(0,-4,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        var at=new Vec3(p.getX()-r.base.getX(),under.getType()==HitResult.Type.MISS?0:under.getLocation().y-r.base.getY(),p.getZ()-r.base.getZ());
        for(int by:new int[]{LowryPeople.COPE,LowryPeople.DENA,LowryPeople.RUDD})
            if(!inScene(r,by)&&LowryBeat.beatDown(r,p.getUUID(),at,p.getYRot(),new int[]{by}))return;
    }
    /** Where one of the other camps' people lies down, or dead: on the floor in front of their chair, along their row. */
    static LowryPeople.Spot downAt(int[] c,int gesture){var f=LowryPeople.rowFacing(c[0],c[1]);return new LowryPeople.Spot(LowryPeople.front(c),f.getClockWise().toYRot(),gesture);}
    /** For tests: the floor in front of one's chair from day 2 (from the copy's base), or null for one without one. */
    public static @Nullable Vec3 frontOf(int who){var c=LowryPeople.cell(1,who);return c==null?null:LowryPeople.front(c);}
    /** For tests: whether one of the other camps' people is down until the dawn (or lies dead there). */
    public static boolean down(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&who>=0&&who<LowryPeople.CAST&&(r.struck>>>who&1L|r.struck>>>(who+DEAD)&1L)!=0;}

    /** The boy runs to his mother, or to Odile with her gone, or stays in his seat with both gone, and hides his face a while. */
    private static void hide(UntilEvening.Run r){r.hideAt=r.now;}
    /** Whether the boy is hiding his face by his mother after a blow, and whether he is still running to her. */
    static boolean hiding(UntilEvening.Run r){return r.hideAt>=0&&r.now-r.hideAt<HIDE_FOR;}
    public static boolean hiding(BlockPos b){var r=UntilEvening.run(b);return r!=null&&hiding(r);}
    static boolean busy(UntilEvening.Run r,int who){return who==LowryPeople.DANIEL&&r.hideAt>=0&&r.now-r.hideAt<RUN_LONGEST&&!r.ranTo;}
    /** Where the boy hides: standing in front of his mother's chair, or Odile's, his face to her; null with both gone. */
    static @Nullable LowryPeople.Spot hideAt(LowryPeople.State s){
        int day=s.day();
        for(int w:new int[]{LowryPeople.TRAN,LowryPeople.ODILE}){
            if((s.gone()>>>w&1L)!=0)continue;var c=LowryPeople.cell(day==0?0:1,w);if(c==null)continue;
            var f=LowryPeople.rowFacing(c[0],c[1]);var at=LowryPeople.front(c);
            return new LowryPeople.Spot(at,f.getOpposite().toYRot(),LowryPeople.STAND);
        }
        return null;
    }
    /** Each tick: readers down from another's blows; and the boy's run to his mother. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        readers(l,r);pending(l,r);
        if(r.hideAt<0)return;
        if(!hiding(r)){r.hideAt=-1;r.ranTo=false;return;}
        if(r.ranTo)return;
        var a=LowryPeople.find(l,r.base,LowryPeople.DANIEL);var to=hideAt(UntilEvening.state(r));
        if(a==null||to==null){r.ranTo=true;return;}
        var at=to.at().add(r.base.getX(),r.base.getY(),r.base.getZ());
        if(r.now-r.hideAt>=RUN_LONGEST||walk(a,at)){LowryPeople.pose(l,r.base,LowryPeople.DANIEL,at,to.yaw(),to.gesture());r.ranTo=true;}
    }
    private static boolean walk(LiteraryActor a,Vec3 to){a.setNoGravity(false);LowryPeople.hold(a,LowryPeople.STAND);return SceneFootpaths.walk(a,to,LowryPeople.PACE*1.6);}
    /** The final review of part 6: one of the six struck past down while in a scene goes down once they are out of it. Struck past dead,
     * they go down too; the next blow kills. 0.4.826: only by a blow that landed in one: two blows taken while well put nobody on the floor
     * later in the day, grown weak, with nobody near. */
    static void pending(ServerLevel l,UntilEvening.Run r){
        for(int w=0;w<LowryBox.SIX&&r.downAfter!=0;w++){
            if((r.downAfter>>>w&1)==0||inScene(r,w))continue;r.downAfter&=~(1<<w);
            if(LowryDeaths.gone(r,w)||r.dying.containsKey(w)||(r.downed>>>w&1)!=0)continue;
            r.downed|=1<<w;home(l,r,w);var a=LowryPeople.find(l,r.base,w);if(a!=null)say(l,r,a,LowryTexts.BLOWS_DOWN);UntilEvening.save(l,r);
        }
    }
    /** At the dawn: the counts of blows begin again, the boy is back in his seat, the other camps' people are up, and their dead are gone.
     * 0.4.826: a reader down from another's blows is let up, in their chair, at the next tick. */
    static void dawn(UntilEvening.Run r){
        Arrays.fill(r.hits,0);r.downAfter=0;r.hitAt.clear();r.hideAt=-1;r.ranTo=false;r.struck=0;r.readerHits.clear();r.readerDown.replaceAll((id,at)->r.now-READER_DOWN_FOR);
    }

    /** One of the six where the state now puts them. */
    private static void home(ServerLevel l,UntilEvening.Run r,int w){
        var spot=LowryPeople.spot(UntilEvening.state(r),w);
        if(spot!=null)LowryPeople.pose(l,r.base,w,spot.at().add(r.base.getX(),r.base.getY(),r.base.getZ()),spot.yaw(),spot.gesture());
    }
    private static String pick(ServerLevel l,String[] lines){return lines[l.random.nextInt(lines.length)];}
    private static void say(ServerLevel l,UntilEvening.Run r,LiteraryActor a,String line){
        int who=LowryPeople.who(a);if(LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }

    // ------------------------------------------------------------------------------------------------ Task 3: readers' fights
    /** The game's own blow from one reader on another, both in the same stay: no harm done, and counted as a blow. */
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){
        if(!(e.getEntity() instanceof ServerPlayer q)||!(e.getSource().getEntity() instanceof ServerPlayer p)||p==q)return;
        var b=LiteraryVignettes.base(q,UntilEvening.PLACE);if(b==null||!b.equals(LiteraryVignettes.base(p,UntilEvening.PLACE)))return;
        var r=UntilEvening.run(b);if(r==null)return;
        // The final review of part 6: two readers both in the stay, on its roll, in one level; anyone else's blow lands as anywhere.
        if(p.level()!=q.level()||!LiteraryVignettes.inside(p,UntilEvening.PLACE)||!LiteraryVignettes.inside(q,UntilEvening.PLACE)
            ||!r.roll.contains(p.getUUID())||!r.roll.contains(q.getUUID()))return;
        e.setCanceled(true);
        readerStruck(p,q,r);
    }
    /** One reader's blow on another: heard and seen; the six think less of the one who struck; {@link #DOWN_AT} put them down. */
    private static void readerStruck(ServerPlayer p,ServerPlayer q,UntilEvening.Run r){
        var l=q.serverLevel();Long last=r.hitAt.get(p.getUUID());if(last!=null&&r.now-last<GAP||onTheFloor(r,p.getUUID()))return;r.hitAt.put(p.getUUID(),r.now);
        l.getChunkSource().broadcastAndSend(q,new ClientboundHurtAnimationPacket(q));
        l.playSound(null,q.getX(),q.getY(),q.getZ(),LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);
        q.knockback(.4,p.getX()-q.getX(),p.getZ()-q.getZ());q.hurtMarked=true;
        for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))LowryRegard.change(r,p.getUUID(),w,SAW);
        int n=r.readerHits.merge(q.getUUID(),1,Integer::sum);
        if(n>=DOWN_AT&&!r.readerDown.containsKey(q.getUUID())){
            r.readerHits.remove(q.getUUID());down(r,q);
            q.displayClientMessage(Component.literal(LowryTexts.READER_DOWN),true);
        }
        UntilEvening.save(l,r);
    }
    /** 0.4.826: whether a reader lies on the floor, put down by another or pinned there in a beating: nobody strikes from it. */
    private static boolean onTheFloor(UntilEvening.Run r,UUID id){return r.readerDown.containsKey(id)||LowryBeat.pins(r,id);}
    /** A reader put down where they are. */
    private static void down(UntilEvening.Run r,ServerPlayer q){
        if(q.isSleeping())q.stopSleeping();lay(r,q);r.readerDown.put(q.getUUID(),r.now);r.readerAt.put(q.getUUID(),q.position());
    }
    /** 0.4.826: a reader lying on the floor, for everyone else and on their own screen, which works out its own pose: told as they go down,
     * and twice a second while they lie there (YardCrawlClient lets them up if it is not). */
    static void lay(UntilEvening.Run r,ServerPlayer p){
        boolean told=p.getForcedPose()==Pose.SWIMMING;if(p.isPassenger())p.stopRiding();
        p.setDeltaMovement(Vec3.ZERO);p.setForcedPose(Pose.SWIMMING);if(!told||r.tick%10==0)HousePackets.send(p,new YardCrawlPayload(true));
    }
    /** 0.4.826: a reader let up, on their own screen too. */
    static void up(ServerPlayer p){if(p.getForcedPose()!=Pose.SWIMMING)return;p.setForcedPose(null);HousePackets.send(p,new YardCrawlPayload(false));}
    /** 0.4.826: a reader let up and no longer down from another's blows, before the House takes them out of the stay. */
    static void letUp(UntilEvening.Run r,ServerPlayer p){r.readerDown.remove(p.getUUID());r.readerAt.remove(p.getUUID());up(p);}
    /** Each tick: a reader put down by another stays on the floor until {@link #READER_DOWN_FOR} is up, and is let up. 0.4.826: they are held
     * where they fell, or where the stay has put them since (another coach, the floor of a beating); asleep, dead or out of the copy they
     * are let up at once. */
    static void readers(ServerLevel l,UntilEvening.Run r){
        if(r.readerDown.isEmpty())return;var in=UntilEvening.readers(l,r.base);
        for(var id:List.copyOf(r.readerDown.keySet())){
            var q=l.getServer().getPlayerList().getPlayer(id);boolean pinned=LowryBeat.pins(r,id);
            if(q==null||r.now-r.readerDown.get(id)>=READER_DOWN_FOR||!in.contains(q)||!q.isAlive()||q.isSleeping()){
                r.readerDown.remove(id);r.readerAt.remove(id);if(q!=null&&!pinned)up(q);continue;
            }
            lay(r,q);var at=r.readerAt.get(id);double off=at==null?MOVED:at.subtract(q.position()).horizontalDistance();
            if(pinned||off>=MOVED)r.readerAt.put(id,q.position());
            else if(off>.2)q.teleportTo(l,at.x,q.getY(),at.z,EnumSet.of(RelativeMovement.X_ROT,RelativeMovement.Y_ROT),q.getYRot(),q.getXRot());
        }
    }
    /** For tests: a reader put down as another reader's blows would put them. */
    public static void putDown(BlockPos b,ServerPlayer q){var r=UntilEvening.run(b);if(r!=null)down(r,q);}
    /** For tests: whether a reader lies down from another reader's blows. */
    public static boolean readerDown(BlockPos b,UUID id){var r=UntilEvening.run(b);return r!=null&&r.readerDown.containsKey(id);}

    /** For tests: the blows one of Lowry's people has taken since the dawn, and who killed one of the six (null if nobody did). */
    public static int hits(BlockPos b,int who){var r=UntilEvening.run(b);return r==null||who<0||who>=LowryPeople.CAST?-1:r.hits[who];}
    public static @Nullable String killer(BlockPos b,int who){var r=UntilEvening.run(b);return r==null?null:r.killedBy.get(who);}

    /** With the stay's run: who killed whom, and the other camps' people down until the dawn. The blows and the boy's hiding are not kept. */
    static void save(UntilEvening.Run r,CompoundTag t){
        var k=new CompoundTag();for(var e:r.killedBy.entrySet())k.putString(Integer.toString(e.getKey()),e.getValue());t.put("KilledBy",k);t.putLong("Struck",r.struck);
    }
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.killedBy.clear();var k=t.getCompound("KilledBy");r.struck=t.getLong("Struck");
        for(var key:k.getAllKeys())try{r.killedBy.put(Integer.parseInt(key),k.getString(key));}catch(NumberFormatException e){}
    }
}
