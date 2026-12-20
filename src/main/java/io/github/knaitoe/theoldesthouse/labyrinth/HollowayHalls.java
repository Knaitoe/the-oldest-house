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
    static final int AIM=4;

    static void step(ServerLevel l,LiteraryActor a,HallWalkers.Walk w,List<ServerPlayer> readers){
        long now=l.getGameTime();var data=LabyrinthData.get(l.getServer());
        // Who he has seen: anyone close enough who can see him and whom he can see.
        ServerPlayer watching=null;
        for(var p:readers){boolean sees=p.distanceToSqr(a)<=HallWalkers.HOLLOWAY_SEES*HallWalkers.HOLLOWAY_SEES&&p.hasLineOfSight(a);
            if(sees&&w.seen.add(p.getUUID()))greet(a,w,p,data);
            if(w.seen.contains(p.getUUID())&&(watching==null||p.distanceToSqr(a)<watching.distanceToSqr(a)))watching=p;}
        if(watching==null){patrol(l,a,w,now);return;}
        // Seen: he faces them from now on.
        HallWalkers.faceNearest(a,readers.stream().filter(p->w.seen.contains(p.getUUID())).toList());
        var own=HollowayVignette.personal(data,watching.getUUID());
        if(own.getBoolean("Looted")){a.gesture(AIM);
            if(watching.distanceToSqr(a)<HallWalkers.TOO_CLOSE*HallWalkers.TOO_CLOSE)HallWalkers.leave(l,a,w,readers);
            return;}
        boolean anyFull=false;
        for(var p:readers){if(!w.seen.contains(p.getUUID())||w.warned.contains(p.getUUID())||HollowayVignette.personal(data,p.getUUID()).getBoolean("Looted"))continue;
            if(empty(p)){int n=w.hands.merge(p.getUUID(),1,Integer::sum);if(n>=HallWalkers.HANDS)warn(a,w,p,data);}
            else{w.hands.remove(p.getUUID());anyFull=true;
                if(p.distanceToSqr(a)<HallWalkers.TOO_CLOSE*HallWalkers.TOO_CLOSE){
                    if(w.pushes.merge(p.getUUID(),1,Integer::sum)==1)a.say(who(data,p),HollowayHallTexts.KEEP_BACK);
                    else if(w.pushes.get(p.getUUID())>40){HallWalkers.leave(l,a,w,readers);return;}
                }}}
        a.gesture(anyFull?AIM:0);
        // Everyone he has seen has been told what he had to tell, or has gone: he backs out.
        boolean done=true;for(var p:readers)if(!w.warned.contains(p.getUUID())&&!HollowayVignette.personal(data,p.getUUID()).getBoolean("Looted"))done=false;
        if(done&&now-w.stageAt>60)HallWalkers.leave(l,a,w,readers);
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

    /** Seen for the first time: what he says depends on what he knows of them. */
    static void greet(LiteraryActor a,HallWalkers.Walk w,ServerPlayer p,LabyrinthData data){
        var own=HollowayVignette.personal(data,p.getUUID());String who=who(data,p);
        w.stageAt=a.level().getGameTime();
        if(own.getBoolean("Looted")){a.gesture(AIM);a.say(who,HollowayHallTexts.THIEF);
            if(own.getBoolean("Run")||own.getBoolean("Escaped"))bolt(a,p);
            return;}
        a.say(who,own.getBoolean("Honest0505")?HollowayHallTexts.HONEST:HollowayHallTexts.HANDS);
    }
    /** Hands shown: their own doors here, what is behind the dangerous ones, and what is following them. For them alone. */
    static void warn(LiteraryActor a,HallWalkers.Walk w,ServerPlayer p,LabyrinthData data){
        w.warned.add(p.getUUID());w.stageAt=a.level().getGameTime();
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
        Map<String,List<HallWalkers.Danger>> by=new LinkedHashMap<>();
        for(var door:LabyrinthDealer.dealtDoors(data,place)){var d=HallWalkers.danger(HallWalkers.dealt(data,p.getUUID(),door));if(d==null)continue;
            by.computeIfAbsent(where(p,door.lower),k->new ArrayList<>()).add(d);}
        for(var e:by.entrySet())out.add(HollowayHallTexts.door(e.getKey(),e.getValue().size()>1,e.getValue().get(0)));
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
        if(HollowayVignette.personal(data,p.getUUID()).getBoolean("Looted")){a.say(who(data,p),HollowayHallTexts.NOT_YOU);return;}
        if(w.warned.contains(p.getUUID())){a.say(who(data,p),HollowayHallTexts.ALREADY);return;}
        if(empty(p))warn(a,w,p,data);else a.say(who(data,p),HollowayHallTexts.HANDS_AGAIN);
    }
    /** Struck: a bolt past the one who did it, and he is going. */
    public static void struck(ServerPlayer p,LiteraryActor a){
        var w=HallWalkers.walkOf(a);if(w==null||!(a.level() instanceof ServerLevel l))return;
        a.gesture(AIM);a.say(who(LabyrinthData.get(p.server),p),HollowayHallTexts.STRUCK);bolt(a,p);HallWalkers.leave(l,a,w,HallWalkers.readers(l.getServer(),w.place));
    }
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
