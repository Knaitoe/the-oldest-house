package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import io.github.knaitoe.theoldesthouse.labyrinth.HollowayStanding.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.HollowayStanding.Tier;

/**
 * 0.4.820, Holloway in the corridors ({@link HallWalkers}): the surveyor who stayed to keep the camp, out checking doors.
 * <p>
 * He goes from door to door, stopping at each, and counts under his breath. Once he has seen a reader he does not turn his back on
 * them again: he faces them while he works, and he leaves the corridor backing out. "Stay where I can see your hands." A reader who
 * shows him both hands empty, and keeps them so a moment, is told, quietly, for them alone, which of their own doors here he would
 * not take and why, and what is keeping behind them; then "Go on." A reader who comes at him with something in their hand is told
 * once to keep back, and then he is going. A thief from his camp is not warned of anything: he lifts the crossbow and says so. One
 * who ran from his hunt as well gets a bolt into the wall beside them, which is all the warning they will have from him.
 * Struck, he puts a bolt past whoever did it and goes.
 */
public final class HollowayHalls {
    private HollowayHalls(){}
    static final String KEY="holloway_hall";
    /** How long he looks over each door, and how often he counts aloud. */
    static final int CHECK=50,COUNT_EVERY=160;
    /** Aiming, for a reader he does not trust: the reaching arm (the stranger's held-out hand). */
    public static final int AIM=4;

    static void step(ServerLevel l,LiteraryActor a,HallWalkers.Walk w,List<ServerPlayer> readers){
        long now=l.getGameTime();var data=LabyrinthData.get(l.getServer());
        // Who he sees now, each as far off as their own standing and depth say: the deeper and the worse, the farther.
        var inSight=new ArrayList<ServerPlayer>();
        // Come up close behind him while he was busy with a door or with someone else: he turns on them. Whether he was busy is
        // settled before this look, so two readers he takes in at once are taken in alike, whatever order the House lists them in.
        boolean busy=!w.seen.isEmpty()||now-w.born>20;
        for(var p:readers){var u=p.getUUID();
            if(!sees(a,w,p,data))continue;
            inSight.add(p);w.sawAt.put(u,now);w.seenAt.put(u,p.position());w.lastAt=p.position();
            if(w.seen.contains(u))continue;
            double near=HollowayStanding.tooClose(data.returnDepth(u))+2;
            w.seen.add(u);
            if(busy&&behind(a,p)&&p.distanceToSqr(a)<=near*near&&HollowayStanding.note(w,data,u,Kind.BEHIND))a.say(who(data,p),HollowayHallTexts.BEHIND);
            greet(a,w,p,data);
        }
        // 0.4.824, design 7.4: he watches only who he can see. One who has gone behind a shut door, a hood or the stone is not
        // watched, counted or aimed at; he stands with the crossbow on where he last had them, and in the end he backs out.
        if(inSight.isEmpty()){
            if(w.seen.isEmpty()||w.lastAt==null){patrol(l,a,w,now);return;}
            a.gesture(AIM);Truant.face(a,lostAt(w,data,now).add(0,1.5,0));
            if(done(w,data,readers,now)&&now-w.stageAt>60)HallWalkers.leave(l,a,w,readers);
            return;
        }
        // Seen: he faces them from now on.
        HallWalkers.faceNearest(a,inSight);
        // A bad reader in his sight: the crossbow is on them, everyone seen with them is marked for it, and nobody is told anything.
        ServerPlayer bad=null;
        for(var p:inSight)if(HollowayStanding.bad(HollowayStanding.standing(w,data,p.getUUID()))&&(bad==null||p.distanceToSqr(a)<bad.distanceToSqr(a)))bad=p;
        if(bad!=null){a.gesture(AIM);
            for(var group:groups(inSight)){
                for(var p:group){var u=p.getUUID();
                    for(var q:group)if(q!=p&&HollowayStanding.bad(HollowayStanding.standing(w,data,q.getUUID()))){
                        if(HollowayStanding.note(w,data,u,Kind.COMPANY)&&w.noted.add("said/company"))a.say(who(data,p),HollowayHallTexts.COMPANY);
                        break;}}}
            int depth=data.returnDepth(bad.getUUID());double close=HollowayStanding.tooClose(depth);
            if(bad.distanceToSqr(a)<close*close){
                if(depth>=HollowayStanding.WOUND_FROM&&HollowayStanding.tier(HollowayStanding.standing(w,data,bad.getUUID()))==Tier.HOSTILE)wound(a,bad,data);
                HallWalkers.leave(l,a,w,readers);}
            return;}
        boolean aim=false;
        for(var p:inSight){var u=p.getUUID();
            if(w.warned.contains(u))continue;
            int standing=HollowayStanding.standing(w,data,u);if(HollowayStanding.bad(standing))continue;
            var tier=HollowayStanding.tier(standing);int depth=data.returnDepth(u);
            // Wary of them, or far down whoever they are, the crossbow stays up until he has seen their hands long enough.
            if(tier==Tier.WARY||tier==Tier.HOSTILE||depth>=HollowayStanding.AIM_FROM)aim=true;
            if(empty(p)){int n=w.hands.merge(u,1,Integer::sum);if(n>=HollowayStanding.hands(depth,tier)){warn(a,w,p,data);continue;}}
            else{w.hands.remove(u);aim=true;double close=HollowayStanding.tooClose(depth);
                if(inSight.contains(p)&&p.distanceToSqr(a)<close*close){
                    if(w.pushes.merge(u,1,Integer::sum)==1){HollowayStanding.note(w,data,u,Kind.CLOSE);a.say(who(data,p),HollowayHallTexts.KEEP_BACK);}
                    else if(w.pushes.get(u)>HollowayStanding.fuse(depth)){HallWalkers.leave(l,a,w,readers);return;}
                }}}
        a.gesture(aim?AIM:0);
        // Everyone he has seen has been told what he had to tell, or will not be, or has gone from his sight: he backs out.
        if(done(w,data,readers,now)&&now-w.stageAt>60)HallWalkers.leave(l,a,w,readers);
    }
    /**
     * 0.4.824: where the crossbow goes when he has nobody in his sight: where he lost the reader he lost last of those he is not
     * through with (not yet told what he had to tell, and lost within {@link #LOST}), one he holds a grudge against before one he
     * does not; failing any, where he last had anyone.
     */
    static Vec3 lostAt(HallWalkers.Walk w,LabyrinthData data,long now){
        Vec3 at=null;long when=Long.MIN_VALUE;boolean worse=false;
        for(var e:w.sawAt.entrySet()){var u=e.getKey();long t=e.getValue();var where=w.seenAt.get(u);
            if(where==null||w.warned.contains(u)||now-t>LOST)continue;
            boolean bad=HollowayStanding.bad(HollowayStanding.standing(w,data,u));
            if(t>when||t==when&&bad&&!worse){at=where;when=t;worse=bad;}}
        return at!=null?at:w.lastAt;
    }
    /** How long a reader he has seen must be out of his sight before he stops waiting for them. */
    public static final int LOST=100;
    /**
     * Whether he is through here: every reader in the corridor has been told what he had to tell, or will not be, or he has not
     * had them in his sight for a while (never, or not for {@link #LOST} ticks).
     */
    static boolean done(HallWalkers.Walk w,LabyrinthData data,List<ServerPlayer> readers,long now){
        for(var p:readers){var u=p.getUUID();
            if(w.warned.contains(u)||HollowayStanding.bad(HollowayStanding.standing(w,data,u)))continue;
            var at=w.sawAt.get(u);if(at==null||now-at>LOST)continue;
            return false;}
        return true;
    }
    /** How near readers have to be to one another to be seen together. */
    static final double COMPANY=8;
    /** The readers he sees, in groups: two within {@link #COMPANY} of each other are in one, and so is anyone near either. */
    static List<List<ServerPlayer>> groups(List<ServerPlayer> seen){
        var out=new ArrayList<List<ServerPlayer>>();var left=new ArrayList<>(seen);
        while(!left.isEmpty()){
            var group=new ArrayList<ServerPlayer>();group.add(left.remove(0));
            for(int i=0;i<group.size();i++){var p=group.get(i);
                for(var it=left.iterator();it.hasNext();){var q=it.next();if(q.distanceToSqr(p)<=COMPANY*COMPANY){group.add(q);it.remove();}}}
            out.add(group);
        }
        return out;
    }
    /**
     * Whether he sees a reader now: as far off as their standing and depth say, and nothing between them (a shut cupboard door, a
     * porter's hood and the stone of a niche are something), and not lying hidden where he has not yet seen them.
     */
    static boolean sees(LiteraryActor a,HallWalkers.Walk w,ServerPlayer p,LabyrinthData data){
        var u=p.getUUID();double far=HollowayStanding.sight(data.returnDepth(u),HollowayStanding.tier(HollowayStanding.standing(w,data,u)));
        return p.distanceToSqr(a)<=far*far&&HallWalkers.sees(a,w,p);
    }
    /** Whether a reader is behind him: on the far side of the way he is facing. */
    static boolean behind(LiteraryActor a,ServerPlayer p){
        double yaw=Math.toRadians(a.getYRot());var d=p.position().subtract(a.position());
        return -Math.sin(yaw)*d.x+Math.cos(yaw)*d.z<0;
    }
    static boolean empty(ServerPlayer p){return p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty();}
    static String who(LabyrinthData data,ServerPlayer p){return LabyrinthDealer.metHolloway(data,p.getUUID())?"Holloway":"The man with the crossbow";}

    /** From door to door: walks to the next, looks it over, counts, and goes on. */
    static void patrol(ServerLevel l,LiteraryActor a,HallWalkers.Walk w,long now){
        if(HallWalkers.listening(w,now)){
            // He leaves the door he was counting and comes as near the sound as the corridor lets him, and stands facing it.
            a.gesture(0);Truant.walkClear(a,w.noise,HallWalkers.WALK*1.2);Truant.face(a,w.noise.add(0,1,0));
            if(!w.noiseSaid){w.noiseSaid=true;a.say(HollowayHallTexts.SCRAPE);}
            return;
        }
        var doors=doors(l,w);if(doors.isEmpty()){a.gesture(0);return;}
        var door=doors.get(w.patrol%doors.size());var at=HallWalkers.front(l,door);if(at==null){w.patrol++;return;}
        if(a.position().distanceToSqr(at)>.09){a.gesture(0);Truant.walkClear(a,at,HallWalkers.WALK);Truant.face(a,at);
            if(++w.checking>400){w.checking=0;w.patrol++;}return;}
        Truant.face(a,Vec3.atCenterOf(door.lower).add(0,.5,0));
        if(++w.checking>=CHECK){w.checking=0;w.patrol++;}
        if((now-w.born)%COUNT_EVERY==0)a.say(HollowayHallTexts.count(w.patrol+(int)(now/COUNT_EVERY)));
    }
    static List<LabyrinthData.Door> doors(ServerLevel l,HallWalkers.Walk w){
        var data=LabyrinthData.get(l.getServer());var out=new ArrayList<LabyrinthData.Door>();
        for(var spec:w.place.doors()){var d=data.door(w.place.doorId(spec));if(d!=null)out.add(d);}
        return out;
    }

    /** Seen for the first time: what he says depends on what he holds against them, and on his camp's record of them. */
    static void greet(LiteraryActor a,HallWalkers.Walk w,ServerPlayer p,LabyrinthData data){
        var u=p.getUUID();var own=HollowayVignette.personal(data,u);String who=who(data,p);
        var tier=HollowayStanding.tier(HollowayStanding.standing(w,data,u));
        w.stageAt=a.level().getGameTime();
        if(own.getBoolean("Looted")){a.gesture(AIM);a.say(who,HollowayHallTexts.THIEF);
            if(tier==Tier.HOSTILE)bolt(a,p);
            return;}
        var grudge=grudge(data,u,own);
        switch(tier){
            case HOSTILE->{a.gesture(AIM);a.say(who,HollowayHallTexts.HOSTILE+(grudge==null?"":" "+grudge));bolt(a,p);}
            case WARY->{a.gesture(AIM);a.say(who,HollowayHallTexts.WARY+(grudge==null?"":" "+grudge));}
            case TRUSTED->a.say(who,HollowayHallTexts.TRUSTED);
            default->a.say(who,own.getBoolean("Honest0505")?HollowayHallTexts.HONEST:HollowayHallTexts.HANDS);
        }
    }
    /** The worst thing he holds against a reader, in his words: from his own count of them, else from his camp's. */
    static @javax.annotation.Nullable String grudge(LabyrinthData data,UUID who,net.minecraft.nbt.CompoundTag camp){
        var worst=HollowayStanding.worst(data,who);if(worst!=null)return HollowayHallTexts.worst(worst);
        if(camp.getBoolean("Looted"))return HollowayHallTexts.TOOK;
        if(camp.getBoolean("Run")||camp.getBoolean("Escaped"))return HollowayHallTexts.RAN;
        return null;
    }
    /** Hands shown: their own doors here, what is behind the dangerous ones, and what is following them. For them alone. */
    static void warn(LiteraryActor a,HallWalkers.Walk w,ServerPlayer p,LabyrinthData data){
        w.warned.add(p.getUUID());w.stageAt=a.level().getGameTime();HollowayStanding.note(w,data,p.getUUID(),Kind.SHOWN);
        var lines=warnings(p,w.place,data);String who=who(data,p);
        Talk.begin(p,KEY,who,a);
        for(var line:lines)Talk.line(p,who,line);
        Talk.line(p,who,HollowayHallTexts.GO_ON);
        Talk.ask(p,Talk.reply("Why tell me?",q->{Talk.line(q,who,HollowayHallTexts.WHY);Talk.end(q);}),Talk.reply("Nod.",Talk::close));
        a.say(who,HollowayHallTexts.LOWERED);
        a.level().playSound(null,a.blockPosition(),SoundEvents.CROSSBOW_LOADING_END.value(),SoundSource.NEUTRAL,.4F,.8F);
    }
    /** Public for tests: what he would tell this reader in this corridor. */
    public static List<String> warnings(ServerPlayer p,LabyrinthPlace place,LabyrinthData data){
        var out=new ArrayList<String>();
        // By which way they are, and what is behind them. 0.4.826: doors the same way with different things behind them are a line each.
        Map<String,Map<HallWalkers.Danger,Integer>> by=new LinkedHashMap<>();
        for(var door:LabyrinthDealer.dealtDoors(data,place)){var d=HallWalkers.danger(HallWalkers.dealt(data,p.getUUID(),door));if(d==null)continue;
            by.computeIfAbsent(where(p,door.lower),k->new LinkedHashMap<>()).merge(d,1,Integer::sum);}
        for(var way:by.entrySet()){boolean first=true;
            for(var d:way.getValue().entrySet()){boolean several=d.getValue()>1;out.add(first?HollowayHallTexts.door(way.getKey(),several,d.getKey()):HollowayHallTexts.other(way.getKey(),several,d.getKey()));first=false;}}
        if(MotherCollection.get(p.server).debt(p.getUUID())!=null)out.add(HollowayHallTexts.FOLLOWED);
        var truant=Truant.record(p.server,p.getUUID());
        if(truant.getInt("HarmAt")>0)out.add(HollowayHallTexts.LAMP_MAN_HURT);
        else if(truant.getInt("Meetings")>0)out.add(HollowayHallTexts.LAMP_MAN);
        if(out.isEmpty())out.add(HollowayHallTexts.NOTHING);
        return out;
    }
    /** Where a door is from where the reader stands and faces: ahead, behind, on their left or right. */
    static String where(ServerPlayer p,BlockPos door){
        var d=Vec3.atCenterOf(door).subtract(p.position());double yaw=Math.toRadians(p.getYRot());
        double fwd=-Math.sin(yaw)*d.x+Math.cos(yaw)*d.z,right=-Math.cos(yaw)*d.x-Math.sin(yaw)*d.z;
        if(Math.abs(fwd)>=Math.abs(right))return fwd>=0?"ahead of you":"behind you";
        return right>=0?"on your right":"on your left";
    }
    /** Right-clicked: hands empty, he tells them now; otherwise he wants to see them. */
    public static void talk(ServerPlayer p,LiteraryActor a){
        var w=HallWalkers.walkOf(a);if(w==null||w.leaving||p.distanceToSqr(a)>36)return;var data=LabyrinthData.get(p.server);
        if(w.seen.add(p.getUUID())){greet(a,w,p,data);return;}
        if(HollowayStanding.bad(HollowayStanding.standing(w,data,p.getUUID()))){a.say(who(data,p),HollowayHallTexts.NOT_YOU);return;}
        if(w.warned.contains(p.getUUID())){a.say(who(data,p),HollowayHallTexts.ALREADY);return;}
        if(empty(p))warn(a,w,p,data);
        else{HollowayStanding.note(w,data,p.getUUID(),Kind.REFUSED);a.say(who(data,p),HollowayHallTexts.HANDS_AGAIN);}
    }
    /**
     * Struck, or shot at: it goes on their record, a bolt goes past them, and he is going. Once: another while he goes changes nothing.
     * By someone he cannot see, nothing goes on anyone's record and no bolt goes anyone's way: the crossbow comes up, and he goes.
     */
    public static void struck(ServerPlayer p,LiteraryActor a,boolean shot){
        var w=HallWalkers.walkOf(a);if(w==null||w.leaving||!(a.level() instanceof ServerLevel l))return;var data=LabyrinthData.get(p.server);
        if(!sees(a,w,p,data)){a.gesture(AIM);HallWalkers.leave(l,a,w,HallWalkers.readers(l.getServer(),w.place));return;}
        HollowayStanding.note(w,data,p.getUUID(),shot?Kind.SHOT:Kind.STRUCK);
        a.gesture(AIM);a.say(who(data,p),HollowayHallTexts.STRUCK);bolt(a,p);HallWalkers.leave(l,a,w,HallWalkers.readers(l.getServer(),w.place));
    }
    /** A noise made in front of him by a reader he can see, close: once a walk, he tells them to keep it down. */
    static void heardInSight(LiteraryActor a,HallWalkers.Walk w,ServerPlayer p){
        if(!w.seen.contains(p.getUUID())||p.distanceToSqr(a)>COMPANY*COMPANY)return;var data=LabyrinthData.get(p.server);
        if(HollowayStanding.note(w,data,p.getUUID(),Kind.HEARD))a.say(who(data,p),HollowayHallTexts.QUIET);
    }
    /** Backing out, and a reader he can see keeps on his heels: once a walk, he tells them to stop. */
    static void followed(LiteraryActor a,HallWalkers.Walk w,List<ServerPlayer> readers,long now){
        if(now-w.leavingAt<=20)return;var data=LabyrinthData.get(a.getServer());
        for(var p:readers)if(w.seen.contains(p.getUUID())&&p.distanceToSqr(a)<=9&&HallWalkers.sees(a,w,p)&&HollowayStanding.note(w,data,p.getUUID(),Kind.FOLLOWED))a.say(who(data,p),HollowayHallTexts.FOLLOW);
    }
    /** Far down, a hostile reader too close: the bolt is not wide this time. */
    static void wound(LiteraryActor a,ServerPlayer p,LabyrinthData data){
        if(!(a.level() instanceof ServerLevel l))return;
        a.gesture(AIM);a.say(who(data,p),HollowayHallTexts.WOUND);
        var from=a.getEyePosition().add(a.getLookAngle().scale(.6));var v=p.position().add(0,p.getBbHeight()*.5,0).subtract(from).normalize();
        var arrow=new Arrow(l,from.x,from.y,from.z,new ItemStack(Items.ARROW),new ItemStack(Items.CROSSBOW));
        arrow.setOwner(a);arrow.pickup=AbstractArrow.Pickup.DISALLOWED;arrow.setBaseDamage(0);arrow.shoot(v.x,v.y,v.z,2.4F,0);
        // The harm is the bolt's, dealt as it leaves the crossbow at this range, so it never rests on the arrow's flight.
        p.hurt(l.damageSources().arrow(arrow,a),WOUND);
        l.addFreshEntity(arrow);l.playSound(null,a.blockPosition(),SoundEvents.CROSSBOW_SHOOT,SoundSource.HOSTILE,1,1);
    }
    /** What his bolt does, far down, to a hostile reader too close. */
    static final float WOUND=4F;
    /** A bolt into the wall beside them: aimed a little wide, and it does no harm. */
    static void bolt(LiteraryActor a,ServerPlayer p){
        if(!(a.level() instanceof ServerLevel l))return;
        var from=a.getEyePosition().add(a.getLookAngle().scale(.6));
        var side=p.getEyePosition().subtract(from).cross(new Vec3(0,1,0));side=side.lengthSqr()<1e-4?new Vec3(1,0,0):side.normalize();
        var to=p.getEyePosition().add(side.scale(1.4)).add(0,.3,0);var v=to.subtract(from).normalize();
        var arrow=new Arrow(l,from.x,from.y,from.z,new ItemStack(Items.ARROW),new ItemStack(Items.CROSSBOW));
        arrow.setOwner(a);arrow.pickup=AbstractArrow.Pickup.DISALLOWED;arrow.setBaseDamage(0);arrow.shoot(v.x,v.y,v.z,2.4F,0);
        l.addFreshEntity(arrow);l.playSound(null,a.blockPosition(),SoundEvents.CROSSBOW_SHOOT,SoundSource.HOSTILE,1,1);
    }
}
