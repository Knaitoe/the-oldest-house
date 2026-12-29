package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.810, A Good Night Out (GoodNightOut): the thing Daniel became, and what it does with the room.
 * <p>
 * It is not a monster in a corridor. It is an animal that has just found out how strong it is, in a room full of furniture, and it does
 * not stay still. It goes after what it can see, then what it can hear, then the smell of whoever is bleeding. It winds up and charges
 * through whatever is between it and what it wants, and a charge that meets the wall leaves it staggering; close up, it lunges. When it
 * cannot reach what it wants it tears at what is near. Now and then it stops, for Ruth, for someone holding or wearing his jacket, or for
 * someone who sat and drank with him, and looks at them as if it knew them, and makes a small noise, and goes on.
 * <p>
 * It never goes for a companion animal. It never leaves the hall until it goes through the east wall, and then it does not come back.
 */
public final class GoodNightBeast {
    private GoodNightBeast(){}
    /** What it is doing. */
    public static final int PROWL=0,STALK=1,WINDUP=2,CHARGE=3,LUNGE=4,RECOVER=5,TEAR=6,RECOGNIZE=7,HANDLE=8,STAGGER=9,LISTEN=10,SEARCH=11,POUNCE=12,HOP=13,
        /** December 12: over someone it has killed, for a while, before it hunts again. */ FEED=14;
    public static final int LISTEN_LEN=40,LOOK_LEN=18;
    /** How far it hears feet: running; walking on the boards; walking on something soft. Crouched, nobody is heard. And something
     *  thrown, landing. */
    public static final double STEPS_HARD=7,STEPS_SOFT=3,THROWN=18;
    /** How far it follows a trail of blood, how often a bleeding person leaves a mark of it, and how long a mark lasts. */
    public static final double SCENT=24;public static final int SCENT_EVERY=10,SCENT_LASTS=600;
    /** A mark of blood left where someone bleeding was. */
    public record Scent(Vec3 at,long time,UUID who){}
    public static final int WINDUP_LEN=18,CHARGE_LEN=22,LUNGE_LEN=12,RECOVER_LEN=14,STAGGER_LEN=44,TEAR_LEN=26,RECOGNIZE_LEN=70,HANDLE_LEN=36,COOLDOWN=500;
    public static final double CHARGE_SPEED=.62,SIGHT=20,QUIET_SIGHT=9,HEARING=14;
    public static final float CHARGE_HIT=9,LUNGE_HIT=7,POUNCE_HIT=8;
    /** The pounce: how long he gathers, how far it reaches, and how long he may be in the air before he lands anyway. */
    public static final int GATHER=7,FLIGHT=16,HOP_LEN=9;public static final double POUNCE_NEAR=3.2,POUNCE_FAR=8.5,SPRING=.95,SPRING_UP=.48;

    // ------------------------------------------------------------------------------------------------ things broken
    /** A group of the club's things broken, with the noise and the splinters, for everyone near. A smashed speaker plays nothing more;
     *  his chair broken with the jacket over it leaves the jacket on the floor. */
    public static boolean smash(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,int g){
        if(g<0||GoodNightOut.broken(t,g))return false;var gr=ClubSite.GROUPS.get(g);
        if(gr.kind()==ClubSite.Kind.CRATE&&GoodNightOut.groupStage(t,g)>=2)return false;
        ClubSite.breakGroup(l,b,g);GoodNightOut.groupStage(t,g,gr.kind()==ClubSite.Kind.TABLE?2:1);
        var at=new Vec3(b.getX()+gr.centre().x,b.getY()+.8,b.getZ()+gr.centre().z);
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.DARK_OAK_PLANKS.defaultBlockState()),at.x,at.y,at.z,24,.5,.5,.5,.18);
        GoodNightOut.sound(group,at,GoodNightRegistry.SMASH.get(),1.1F,.85F+l.random.nextFloat()*.3F);
        if(gr.kind()==ClubSite.Kind.SPEAKER){GoodNightOut.sound(group,at,GoodNightRegistry.SPEAKER.get(),1.2F,1F);GoodNightOut.speakerGone(t,group,g);}
        if(gr.kind()==ClubSite.Kind.SPEAKER||gr.kind()==ClubSite.Kind.TABLE)GoodNightOut.broke(group,b,at,gr.kind()==ClubSite.Kind.SPEAKER);
        if(g==ClubSite.HIS_CHAIR_GROUP&&"chair".equals(t.getString("Coat"))){
            var drop=ClubSite.COAT_DROP;if(NavigationAids.isClear(l.getBlockState(b.offset(drop))))l.setBlock(b.offset(drop),ClubBlock.of(ClubBlock.Kind.COAT,Direction.NORTH),3);
            t.putString("Coat","floor");t.putLong("CoatAt",drop.asLong());}
        if(gr.kind()==ClubSite.Kind.DOOR)GoodNightOut.sound(group,at,SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,1F,.8F);
        // The bar: the glasses standing on it go with it.
        if(gr.kind()==ClubSite.Kind.BAR){GoodNightOut.sound(group,at,SoundEvents.GLASS_BREAK,1.1F,.8F+l.random.nextFloat()*.3F);
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.GLASS.defaultBlockState()),at.x,at.y+.4,at.z,18,.6,.4,1.2,.15);}
        return true;
    }
    /** The nearest group still whole within reach of a point, of the kinds that can be broken by hand, or -1. */
    static int nearestWhole(CompoundTag t,Vec3 r,double reach,boolean speakersOnly){
        int best=-1;double far=reach;
        for(int g=0;g<ClubSite.GROUPS.size();g++){var gr=ClubSite.GROUPS.get(g);var k=gr.kind();
            if(k==ClubSite.Kind.BREACH||k==ClubSite.Kind.STAGE||k==ClubSite.Kind.CRATE||k==ClubSite.Kind.PANS)continue;if(speakersOnly&&k!=ClubSite.Kind.SPEAKER)continue;
            if(GoodNightOut.broken(t,g))continue;var c=gr.centre();double d=Math.hypot(c.x-r.x,c.z-r.z);if(d<far){far=d;best=g;}}
        return best;
    }

    // ------------------------------------------------------------------------------------------------ the joy
    /** Just changed: it looks at its hands, roars, takes a step of the dance it was doing, and then runs through the furniture. It hurts
     *  nobody yet; whoever is in its way is knocked aside. */
    /** The euphoria's beats, by its clock: his first breath, his hands, the roar and the dance, Ruth. */
    public static final int BREATH_AT=60,HANDS_AT=110,ROAR_AT=170,REACH_AT=250;
    /** Ruth: how long he may take to come to her; how long his hand is out before it is too close; how long he looks at it after. */
    static final int REACH_WALK=160,REACH_HOLD=40,DISTRESS_LEN=50,STRENGTH_LEN=30;
    /** His breathing, a pattern that comes round every cycle: two short pulls and a long breath out. */
    public static final int BREATH_CYCLE=60;
    /** The pitch of his breath at this tick of the cycle, or 0 for none. */
    public static float breath(int c){return switch(Math.floorMod(c,BREATH_CYCLE)){case 0->1.1F;case 7->1.18F;case 15->.78F;default->0F;};}
    /** Ruth's reach under way and not yet over: the euphoria waits for it. */
    public static boolean reaching(CompoundTag t){return t.contains("ReachAt")&&!t.getBoolean("Reached");}

    static void euphoria(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        if(d==null)return;var r=GoodNightOut.rel(d,b);
        if(c<BREATH_AT){d.getNavigation().stop();if(!unmask(l,b,t,group,d))d.act(DanielEntity.EXAMINE);return;}
        if(d.masked())letGo(l,b,t,group,d,SWALLOW);
        if(c<HANDS_AT){
            // His first breath in this body: dragged in and fought for, then easier, then taken for the pleasure of it.
            d.getNavigation().stop();d.act(DanielEntity.BREATHE);int k=c-BREATH_AT;var at=d.position().add(0,1.9,0);
            if(k==2)GoodNightOut.sound(group,at,GoodNightRegistry.BREATH.get(),1.7F,.62F);
            if(k==14)GoodNightOut.sound(group,at,GoodNightRegistry.BREATH.get(),1.6F,.68F);
            if(k==28)GoodNightOut.sound(group,at,GoodNightRegistry.BREATH.get(),1.3F,.95F);
            if(k==42)GoodNightOut.sound(group,at,GoodNightRegistry.BREATH.get(),1.2F,1.2F);
            return;}
        if(c<ROAR_AT){d.getNavigation().stop();d.act(DanielEntity.EXAMINE);return;}
        if(c==ROAR_AT){d.act(DanielEntity.STAND);GoodNightOut.sound(group,d.position().add(0,2,0),GoodNightRegistry.ROAR.get(),2F,1F);for(var q:group)if(ClubSite.inHall(GoodNightOut.rel(q,b))&&q.hasLineOfSight(d))GoodNightOut.cue(q,GoodNightTexts.WARNING);return;}
        if(c<REACH_AT){d.getNavigation().stop();d.act(DanielEntity.DANCE_STEP);return;}
        if(!t.getBoolean("Reached")&&reach(l,b,t,group,d,c))return;
        if(t.contains("SurpriseAt")&&c-t.getInt("SurpriseAt")<STRENGTH_LEN){d.getNavigation().stop();d.setDeltaMovement(Vec3.ZERO);d.act(DanielEntity.STRENGTH);return;}
        if(d.mind!=CHARGE){
            // Its next thing to run through: the nearest whole table, chair or partition it is not already beside.
            int best=-1;double far=1e9;
            for(int g=0;g<ClubSite.GROUPS.size();g++){var k=ClubSite.GROUPS.get(g).kind();if(k!=ClubSite.Kind.TABLE&&k!=ClubSite.Kind.CHAIR&&k!=ClubSite.Kind.PARTITION)continue;
                if(GoodNightOut.broken(t,g))continue;var cc=ClubSite.GROUPS.get(g).centre();double dd=Math.hypot(cc.x-r.x,cc.z-r.z);if(dd>2&&dd<far){far=dd;best=g;}}
            if(best<0){d.act(DanielEntity.STAND);return;}
            var to=ClubSite.GROUPS.get(best).centre();start(d,new Vec3(to.x-r.x,0,to.z-r.z));
        }
        int was=brokenCount(t);
        if(!chargeStep(l,b,t,group,d,false)){d.mind=PROWL;d.mindTicks=0;}
        // The first thing he breaks, he stops over: it came apart more easily than he knew it would.
        if(!t.getBoolean("Surprised")&&brokenCount(t)>was){t.putBoolean("Surprised",true);t.putInt("SurpriseAt",c);d.mind=PROWL;d.mindTicks=0;d.setDeltaMovement(Vec3.ZERO);d.act(DanielEntity.STRENGTH);}
    }
    static int brokenCount(CompoundTag t){int n=0;for(int g=0;g<ClubSite.GROUPS.size();g++)if(GoodNightOut.broken(t,g))n++;return n;}

    /**
     * Ruth, if she is near him when he has done dancing and has not left him: he comes to her slowly and puts his hand out, and she lets
     * him. It comes too close, the claws on it; she pulls back from it, and he looks at his hand. True while it is going on.
     */
    static boolean reach(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,int c){
        var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);
        if(ruth==null||GoodNightPeople.state(t,GoodNightPeople.RUTH)!=GoodNightPeople.EVENING){t.putBoolean("Reached",true);return false;}
        var r=GoodNightOut.rel(d,b);var rr=GoodNightPeople.rel(ruth,b);
        if(!t.contains("ReachAt")){
            if(ruth.distanceTo(d)>14||c>REACH_AT+REACH_WALK){t.putBoolean("Reached",true);return false;}
            GoodNightPeople.face(ruth,b,r);ruth.gesture(GoodNightPeople.STAND);
            if(ruth.distanceTo(d)>2.1){d.act(DanielEntity.RECOGNIZE);GoodNightOut.moveDaniel(d,b,rr,.45);return true;}
            d.getNavigation().stop();d.setDeltaMovement(Vec3.ZERO);face(d,ruth.position());t.putInt("ReachAt",c);d.act(DanielEntity.REACH);
            for(var q:group)if(q.distanceTo(d)<24&&q.hasLineOfSight(d)){var own=GoodNightOut.own(q);own.putBoolean("SawReach",true);GoodNightOut.save(q,own);}
            return true;}
        int k=c-t.getInt("ReachAt");
        if(k<REACH_HOLD){d.getNavigation().stop();face(d,ruth.position());d.act(DanielEntity.REACH);GoodNightPeople.face(ruth,b,r);ruth.gesture(GoodNightPeople.REACH);return true;}
        if(k==REACH_HOLD){
            // Too close: she pulls back from his hand, a few steps, and stops there, still looking at him.
            var away=new Vec3(rr.x-r.x,0,rr.z-r.z);away=away.lengthSqr()<1e-4?new Vec3(0,0,1):away.normalize();var to=rr.add(away.scale(2.6));
            t.putDouble("PullX",to.x);t.putDouble("PullZ",to.z);
            d.act(DanielEntity.DISTRESS);}
        if(k<REACH_HOLD+DISTRESS_LEN){
            d.getNavigation().stop();d.act(DanielEntity.DISTRESS);
            if(k==REACH_HOLD+10)GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.WHIMPER.get(),.8F,1.15F);
            var to=new Vec3(t.getDouble("PullX"),0,t.getDouble("PullZ"));
            if(GoodNightPeople.walk(l,b,ruth,to,GoodNightPeople.HURRY,GoodNightPeople.STAND))GoodNightPeople.face(ruth,b,r);
            return true;}
        t.putBoolean("Reached",true);return false;
    }

    // ------------------------------------------------------------------------------------------------ the face
    /** How he is rid of the man's face, chosen when the change ends and kept in the record as Unmask. */
    public static final int SLING=1,SWALLOW=2;
    /**
     * Rid of the man's face, which came through the change whole and sits on his muzzle (DanielModel.mask): flung off with a whip of
     * the head (DanielEntity.UNMASK_SLING), or the head tipped back and the face snapped down (UNMASK_SWALLOW). True while he is at it.
     * The face leaves him at the act's own tick, by his clock, so a Daniel brought back mid-way starts it again.
     */
    static boolean unmask(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d){
        int way=t.getInt("Unmask");if(way==0)return false;
        int act=way==SLING?DanielEntity.UNMASK_SLING:DanielEntity.UNMASK_SWALLOW,at=way==SLING?DanielEntity.SLING_AT:DanielEntity.SWALLOW_AT;
        if(d.masked()){if(d.act()!=act)d.act(act);if(d.actAge()>=at)letGo(l,b,t,group,d,way);return true;}
        return d.act()==act&&d.actAge()<at+26;
    }
    /** The face leaves him: thrown, it flies off to his left as the head whips round and lies where it lands (DanielFace); swallowed,
     *  the jaws snap shut on it. Blood either way. */
    static void letGo(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,int way){
        d.mask(false);t.putBoolean("Unmasked",true);
        double yaw=Math.toRadians(d.getYRot());var ahead=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));var head=d.position().add(ahead.scale(.6)).add(0,2.35,0);
        if(way==SLING){
            var left=new Vec3(ahead.z,0,-ahead.x);var face=GoodNightRegistry.FACE.get().create(l);
            if(face!=null){face.kind(DanielFace.FACE);face.moveTo(head.x,head.y,head.z,0,0);face.setDeltaMovement(left.scale(.5).add(ahead.scale(.22)).add(0,.2,0));l.addFreshEntity(face);}
            l.sendParticles(DanielFace.MIST,head.x,head.y,head.z,30,.3,.2,.3,.08);l.sendParticles(DanielFace.DROPS,head.x,head.y,head.z,18,.25,.2,.25,.15);
            GoodNightOut.sound(group,head,SoundEvents.SLIME_BLOCK_BREAK,1.4F,.5F);GoodNightOut.sound(group,head,GoodNightRegistry.SNARL.get(),1.2F,.9F);
        }else{
            l.sendParticles(DanielFace.MIST,head.x,head.y-.3,head.z,22,.2,.25,.2,.03);l.sendParticles(DanielFace.DROPS,head.x,head.y-.3,head.z,10,.15,.1,.15,.05);
            GoodNightOut.sound(group,head,SoundEvents.EVOKER_FANGS_ATTACK,1.3F,.7F);GoodNightOut.sound(group,head,SoundEvents.GENERIC_EAT,1.2F,.55F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the hunt
    /** Someone it might go after: a reader in the hall (never in the lobby, never outside), or Ruth or the bartender while they are in the room. */
    record Prey(@Nullable ServerPlayer reader,@Nullable LiteraryActor actor,int phase){
        Entity entity(){return reader!=null?reader:actor;}
        UUID id(){return entity().getUUID();}
    }
    static List<Prey> prey(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        var out=new ArrayList<Prey>();
        for(var q:group){if(q.isCreative()||!q.isAlive())continue;var r=GoodNightOut.rel(q,b);if(ClubSite.inHall(r)&&!ClubSite.inLobby(r))out.add(new Prey(q,null,0));}
        for(int phase:new int[]{GoodNightPeople.RUTH,GoodNightPeople.BARMAN}){int s=GoodNightPeople.state(t,phase);if(s==GoodNightPeople.DEAD||s==GoodNightPeople.GONE||s==GoodNightPeople.OUT)continue;
            var a=GoodNightPeople.find(l,b,phase);if(a!=null&&ClubSite.inHall(GoodNightPeople.rel(a,b)))out.add(new Prey(null,a,phase));}
        // The guests who stayed, while they are in the room and alive.
        for(int phase:GoodNightPeople.STAYING){if(!GoodNightPeople.stayed(t,phase))continue;
            var a=GoodNightPeople.find(l,b,phase);if(a!=null){var ar=GoodNightPeople.rel(a,b);if(ClubSite.inHall(ar)&&!ClubSite.inLobby(ar))out.add(new Prey(null,a,phase));}}
        return out;
    }
    /** Where it can see: ahead of it, out to SIGHT (QUIET_SIGHT for someone crouched); at the edges of its eye, only near, or someone
     *  running; behind it, nothing it is not touching. Someone can get behind it while it is looking the other way. */
    static final double AHEAD=Math.cos(Math.toRadians(65)),EDGE_OF_EYE=Math.cos(Math.toRadians(110));
    static boolean sees(DanielEntity d,Entity e){
        boolean quiet=e instanceof ServerPlayer p&&p.isCrouching();double dist=d.distanceTo(e);
        if(dist>=(quiet?QUIET_SIGHT:SIGHT)||!(quiet?low(d,e):d.hasLineOfSight(e)))return false;
        if(dist<1.6)return true;
        var look=Vec3.directionFromRotation(0,d.getYHeadRot());var to=e.position().subtract(d.position()).multiply(1,0,1);if(to.lengthSqr()<1e-4)return true;
        double dot=look.dot(to.normalize());
        if(dot>=AHEAD)return true;
        return dot>=EDGE_OF_EYE&&(dist<(quiet?3:7)||e.isSprinting());
    }
    /** 0.4.826: whether it can see down to someone crouched, to the middle of them and not only the top of their head: a table turned over
     *  on its side, or the bar, hides whoever is down behind it. */
    private static boolean low(DanielEntity d,Entity e){
        return d.level().clip(new net.minecraft.world.level.ClipContext(d.getEyePosition(),e.position().add(0,.5,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,d)).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }
    /** Bleeding: a reader below half their health, or the bartender after the bar, leaves a trail it can follow (Scent). */
    static boolean bleeding(CompoundTag t,Prey p){return p.reader()!=null?p.reader().getHealth()<p.reader().getMaxHealth()*.5F:GoodNightPeople.rec(t,p.phase()).getBoolean("Hurt");}
    /** Who to go after: someone it sees, nearest first, readers before Ruth and the bartender, and the one it was already after unless
     *  someone else is much nearer. */
    static @Nullable Prey choose(DanielEntity d,CompoundTag t,List<Prey> all){
        Prey best=null;double score=1e9;
        for(var p:all){var e=p.entity();if(!sees(d,e))continue;
            // Ruth and the bartender come after a reader; a guest who stayed is as likely as anyone, and a cornered one likelier.
            double s=d.distanceTo(e)+(p.actor()!=null?(GoodNightPeople.guest(p.phase())?-1:6):0)-(p.id().equals(d.target)?4:0);
            if(p.actor()!=null&&p.phase()==GoodNightPeople.RUTH&&d.recognizeCooldown==0)continue;
            if(s<score){score=s;best=p;}}
        return best;
    }
    static @Nullable Prey find(List<Prey> all,@Nullable UUID id){if(id==null)return null;for(var p:all)if(p.id().equals(id))return p;return null;}
    static void mind(DanielEntity d,int m){d.mind=m;d.mindTicks=0;}
    static void face(DanielEntity d,Vec3 at){float y=(float)(Math.atan2(at.z-d.getZ(),at.x-d.getX())*180/Math.PI)-90;d.setYRot(y);d.setYBodyRot(y);d.setYHeadRot(y);}
    /** Whether someone near it is someone it knew: Ruth; a reader holding or wearing his jacket; a reader who sat with him and has not
     *  hurt it. */
    static @Nullable Entity known(ServerLevel l,BlockPos b,CompoundTag t,DanielEntity d,List<ServerPlayer> group){
        var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);
        if(ruth!=null&&GoodNightPeople.alive(t,GoodNightPeople.RUTH)&&GoodNightPeople.state(t,GoodNightPeople.RUTH)!=GoodNightPeople.OUT&&d.distanceTo(ruth)<5&&d.hasLineOfSight(ruth))return ruth;
        for(var q:group){if(!q.isAlive()||q.isCreative())continue;double near=d.distanceTo(q);
            if(GoodNightOut.withCoat(q)&&near<6&&d.hasLineOfSight(q))return q;
            if(GoodNightOut.familiar(t,q.getUUID())&&!d.hurtBy.contains(q.getUUID())&&near<4&&d.hasLineOfSight(q))return q;}
        return null;
    }

    static void rampage(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,int c){
        var r=GoodNightOut.rel(d,b);d.mindTicks++;if(d.recognizeCooldown>0)d.recognizeCooldown--;if(d.heardTicks>0)d.heardTicks--;
        keepInside(d,b);
        var all=prey(l,b,t,group);t.putInt("Prey",all.size());
        listen(l,b,t,group,d);lay(l,b,t,d,all);
        // His breathing, the same two short pulls and long breath out each time, carrying through the walls.
        float bp=breath(c);if(bp>0)GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.BREATH.get(),bp<1?1.9F:1.5F,bp);
        switch(d.mind){
            case WINDUP->{var p=find(all,d.target);if(p!=null)face(d,p.entity().position());d.act(DanielEntity.WINDUP);d.getNavigation().stop();
                if(d.mindTicks==2)GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.SNARL.get(),1.3F,.9F);
                if(d.mindTicks>=WINDUP_LEN){if(p==null){mind(d,PROWL);return;}var to=p.entity().position();start(d,new Vec3(to.x-d.getX(),0,to.z-d.getZ()));}
                return;}
            case CHARGE->{if(!chargeStep(l,b,t,group,d,true)&&d.mind==CHARGE){mind(d,RECOVER);}return;}
            case LUNGE->{var p=find(all,d.target);d.act(DanielEntity.LUNGE);d.getNavigation().stop();if(p!=null)face(d,p.entity().position());
                if(d.mindTicks==6&&p!=null&&d.distanceTo(p.entity())<3.2&&d.hasLineOfSight(p.entity()))hit(l,b,t,group,d,p,LUNGE_HIT);
                if(d.mindTicks>=LUNGE_LEN)mind(d,RECOVER);return;}
            case POUNCE->{if(pounce(l,b,t,group,d,find(all,d.target)))return;if(d.mind==POUNCE)mind(d,RECOVER);return;}
            case FEED->{var body=new Vec3(t.getDouble("FedX"),0,t.getDouble("FedZ"));var at=new Vec3(b.getX()+body.x,d.getY(),b.getZ()+body.z);
                // To the body if the blow left it out of reach, then down over it.
                if(!GoodNightOut.near(d,b,body,1.3)&&d.mindTicks<40){d.act(DanielEntity.LOPE);GoodNightOut.moveDaniel(d,b,body,1.1);return;}
                d.act(DanielEntity.FEED);d.getNavigation().stop();d.setDeltaMovement(Vec3.ZERO);face(d,at);
                if(!t.getBoolean("FedPool")){t.putBoolean("FedPool",true);GoodNightOut.blood(l,at,DanielFace.POOL);}
                int bite=d.mindTicks%44;
                if(bite==27){GoodNightOut.sound(group,at.add(0,.5,0),SoundEvents.GENERIC_EAT,1.2F,.55F);var mouth=d.getEyePosition().add(d.getLookAngle().scale(.5));
                    l.sendParticles(DanielFace.DROPS,mouth.x,mouth.y-.3,mouth.z,8,.12,.1,.12,.06);l.sendParticles(DanielFace.MIST,at.x,at.y+.4,at.z,6,.2,.15,.2,.03);}
                if(bite>=31&&bite%4==0)GoodNightOut.sound(group,d.getEyePosition(),SoundEvents.GENERIC_EAT,.7F,.5F+l.random.nextFloat()*.1F);
                // Noise does not bring it up from them; only being hurt does.
                if(d.mindTicks>=FEED_LEN||d.getLastHurtByMob()!=null&&d.tickCount-d.getLastHurtByMobTimestamp()<3){d.heardTicks=0;d.target=null;mind(d,PROWL);}return;}
            case HOP->{d.act(DanielEntity.HOP);var p=find(all,d.target);if(p!=null)face(d,p.entity().position());if(d.mindTicks>=HOP_LEN&&d.onGround())mind(d,STALK);return;}
            case RECOVER->{d.act(DanielEntity.STAND);d.getNavigation().stop();if(d.mindTicks>=RECOVER_LEN)mind(d,STALK);return;}
            case STAGGER->{d.act(DanielEntity.STAGGER);d.getNavigation().stop();if(d.mindTicks>=STAGGER_LEN)mind(d,STALK);return;}
            case TEAR->{d.act(DanielEntity.TEAR);d.getNavigation().stop();int g=t.getInt("Tearing");if(g>=0&&g<ClubSite.GROUPS.size())face(d,new Vec3(b.getX()+ClubSite.GROUPS.get(g).centre().x,d.getY(),b.getZ()+ClubSite.GROUPS.get(g).centre().z));
                if(d.mindTicks>=TEAR_LEN){smash(l,b,t,group,g);d.frustration=0;mind(d,PROWL);}return;}
            case HANDLE->{d.act(DanielEntity.HANDLE);d.getNavigation().stop();face(d,new Vec3(b.getX()+ClubSite.KITCHEN_DOOR_CELL.getX()+.5,d.getY(),b.getZ()+ClubSite.KITCHEN_DOOR_CELL.getZ()+.5));
                if(d.mindTicks%12==1)GoodNightOut.sound(group,Vec3.atCenterOf(b.offset(ClubSite.KITCHEN_DOOR_CELL)),SoundEvents.WOODEN_DOOR_CLOSE,.8F,.7F);
                if(d.mindTicks>=HANDLE_LEN){smash(l,b,t,group,ClubSite.DOOR_GROUP);mind(d,STALK);}return;}
            case RECOGNIZE->{d.act(d.mindTicks>=RECOGNIZE_LEN/2?DanielEntity.WHIMPER:DanielEntity.RECOGNIZE);d.getNavigation().stop();var who=known(l,b,t,d,group);if(who!=null)face(d,who.position());
                if(d.mindTicks==RECOGNIZE_LEN/2){GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.WHIMPER.get(),1F,1F);d.act(DanielEntity.WHIMPER);
                    for(var q:group)if(q.distanceTo(d)<16&&q.hasLineOfSight(d)){var own=GoodNightOut.own(q);if(!own.getBoolean("Recognized")){own.putBoolean("Recognized",true);GoodNightOut.save(q,own);}}}
                if(d.mindTicks>=RECOGNIZE_LEN){d.recognizeCooldown=COOLDOWN;d.target=null;mind(d,PROWL);}return;}
            default->{}
        }
        // Prowling or stalking: is someone it knew in front of it?
        if(d.recognizeCooldown==0){var who=known(l,b,t,d,group);if(who!=null){mind(d,RECOGNIZE);d.target=null;return;}}
        // His jacket on the floor, in front of it: it stops and picks it up, and carries it.
        if("floor".equals(t.getString("Coat"))&&!d.holding()&&t.contains("CoatAt")){var at=BlockPos.of(t.getLong("CoatAt"));
            if(Math.hypot(at.getX()+.5-r.x,at.getZ()+.5-r.z)<1.8&&ClubBlock.is(l.getBlockState(b.offset(at)),ClubBlock.Kind.COAT)){l.setBlock(b.offset(at),Blocks.AIR.defaultBlockState(),3);d.holding(true);t.putString("Coat","his");
                d.recognizeCooldown=0;mind(d,RECOGNIZE);return;}}
        var p=choose(d,t,all);
        if(p!=null){d.target=p.id();var e=p.entity();var er=e.position().subtract(b.getX(),b.getY(),b.getZ());double near=d.distanceTo(e);boolean seen=sees(d,e);if(d.mind!=STALK)mind(d,STALK);
            d.heard=new Vec3(er.x,0,er.z);d.heardTicks=Math.max(d.heardTicks,40);
            // Behind the kitchen door: it tries the handle, then tears it out.
            if(ClubSite.inKitchen(er)&&!ClubSite.inKitchen(r)&&!GoodNightOut.broken(t,ClubSite.DOOR_GROUP)){
                if(GoodNightOut.near(d,b,ClubSite.KITCHEN_DOOR,1.6)){mind(d,HANDLE);return;}
                d.act(DanielEntity.PROWL);GoodNightOut.moveDaniel(d,b,ClubSite.KITCHEN_DOOR,1.15);frustrated(l,b,t,d,r,ClubSite.KITCHEN_DOOR);return;}
            // Behind the bar: it does not go round to the gap, it comes over the bar and tears it up to get at them.
            if(behindBar(er)&&!behindBar(r)){int run=barRun(t,er);if(run>=0){var at=ClubSite.GROUPS.get(run).centre();
                if(Math.hypot(at.x+1-r.x,at.z-r.z)<2.4){t.putInt("Tearing",run);mind(d,TEAR);return;}
                d.act(DanielEntity.LOPE);GoodNightOut.moveDaniel(d,b,new Vec3(at.x+1.2,0,at.z),1.4);return;}}
            if(seen&&near<2.6){mind(d,LUNGE);return;}
            // In the open: across the room it may gather itself and charge; nearer, it is likelier to spring at them.
            if(seen&&near>=5&&near<14&&d.mindTicks>8&&l.random.nextInt(near>=POUNCE_FAR?4:7)==0){mind(d,WINDUP);return;}
            if(seen&&near>=POUNCE_NEAR&&near<POUNCE_FAR&&d.mindTicks>10&&d.onGround()&&l.random.nextInt(3)==0){mind(d,POUNCE);d.getNavigation().stop();return;}
            // Watched as it comes: it will not come straight down the line someone is looking along, but hops aside and comes on.
            if(seen&&near>=4&&near<12&&d.mindTicks>8&&d.onGround()&&watching(e,d)&&l.random.nextInt(18)==0){hop(l,d,e,group);return;}
            // In sight of them, it comes on low and deliberate, to spring or to charge; out of sight, it runs to them on all fours.
            d.act(seen?DanielEntity.STALK:DanielEntity.LOPE);d.getNavigation().moveTo(e,seen?1.15:1.6);frustrated(l,b,t,d,r,er);return;
        }
        d.target=null;
        // Something heard: it goes to see; there, it stops and listens, then looks behind what is near.
        if(d.heardTicks>0){if(d.mind==LISTEN||d.mind==SEARCH)mind(d,PROWL);d.act(DanielEntity.PROWL);GoodNightOut.moveDaniel(d,b,d.heard,1.05);
            if(GoodNightOut.near(d,b,d.heard,1.2)){d.heardTicks=0;d.searchFrom=d.heard;mind(d,LISTEN);}frustrated(l,b,t,d,r,d.heard);return;}
        if(d.mind==LISTEN){listening(l,b,t,group,d);return;}
        if(d.mind==SEARCH){searching(l,b,t,group,d,r);return;}
        // Blood: it follows the trail, mark by mark, where they went.
        var s=scent(d,b,r);
        if(s!=null){d.act(DanielEntity.PROWL);GoodNightOut.moveDaniel(d,b,s.at(),1.1);
            // A mark it cannot get to (under the bar, on the far side of something) is left; it goes on to the next.
            if(!GoodNightOut.near(d,b,s.at(),1.3)&&d.getNavigation().isDone()&&d.onGround()){if(++d.stuck>=20){d.trail.remove(s);d.stuck=0;}return;}d.stuck=0;
            if(GoodNightOut.near(d,b,s.at(),1.3)){d.trail.removeIf(o->o.who().equals(s.who())&&o.time()<=s.time());if(l.random.nextInt(3)==0)GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.BREATH.get(),.7F,1.3F);}
            frustrated(l,b,t,d,r,s.at());return;}
        // Nothing: it goes for the music.
        int speaker=nearestWhole(t,r,60,true);
        if(speaker>=0){var at=ClubSite.GROUPS.get(speaker).centre();if(GoodNightOut.near(d,b,at,2.2)){t.putInt("Tearing",speaker);mind(d,TEAR);return;}
            d.act(DanielEntity.PROWL);GoodNightOut.moveDaniel(d,b,at,1);frustrated(l,b,t,d,r,at);return;}
        // And when the music is gone, it wanders, looking about it.
        if(d.getNavigation().isDone()){var to=ClubSite.NODES[l.random.nextInt(ClubSite.NODES.length)];if(ClubSite.inHall(to)&&!ClubSite.inLobby(to))GoodNightOut.moveDaniel(d,b,to,.9);}
        d.act(DanielEntity.PROWL);if(l.getGameTime()%70<20)lookAbout(d,l.getGameTime()%140<70?55:-55);
    }
    /** Not getting anywhere: after three seconds it tears at what is between it and what it wants, or else at whatever is nearest; with
     *  nothing near, it gives up on what it was after. */
    static void frustrated(ServerLevel l,BlockPos b,CompoundTag t,DanielEntity d,Vec3 r,Vec3 goal){
        if(d.lastPos.distanceTo(d.position())<.04&&!d.getNavigation().isDone()||d.getNavigation().isStuck())d.frustration++;else d.frustration=Math.max(0,d.frustration-1);
        d.lastPos=d.position();
        if(d.frustration>=60){int g=inTheWay(t,r,goal);if(g<0)g=nearestWhole(t,r,3.5,false);d.frustration=0;if(g>=0){t.putInt("Tearing",g);mind(d,TEAR);}else{d.target=null;d.heardTicks=0;d.getNavigation().stop();}}
    }
    /** The first thing that can be broken on the straight line from where it is toward what it wants, within a few steps, or -1. */
    public static int inTheWay(CompoundTag t,Vec3 from,Vec3 to){
        var dir=new Vec3(to.x-from.x,0,to.z-from.z);double len=Math.min(4.5,dir.length());if(len<.3)return -1;dir=dir.normalize();
        for(double s=.3;s<=len;s+=.25){var at=from.add(dir.scale(s));
            for(int y=0;y<=1;y++){int g=ClubSite.group(BlockPos.containing(at.x,y,at.z));if(g<0)continue;var k=ClubSite.GROUPS.get(g).kind();
                if(k==ClubSite.Kind.BREACH||k==ClubSite.Kind.STAGE||k==ClubSite.Kind.CRATE||k==ClubSite.Kind.PANS||GoodNightOut.broken(t,g))continue;return g;}}
        return -1;
    }

    // ------------------------------------------------------------------------------------------------ its ears and its nose
    /** Feet it can hear, and things thrown that land: running anywhere in the hall within HEARING; walking, near, louder on boards and
     *  stone than on anything soft; crouched, nothing. Something thrown is heard where it comes down. */
    static final java.util.Map<UUID,Vec3> FEET=new java.util.HashMap<>();
    static void listen(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d){
        FEET.keySet().removeIf(id->group.stream().noneMatch(q->q.getUUID().equals(id)));
        for(var q:group){var at=q.position();var was=FEET.put(q.getUUID(),at);var qr=GoodNightOut.rel(q,b);if(!ClubSite.inHall(qr)||ClubSite.inLobby(qr)||q.isCreative())continue;
            double moved=was==null||was.distanceToSqr(at)>4?0:Math.hypot(at.x-was.x,at.z-was.z),near=d.distanceTo(q);double reach=0;
            if(q.isSprinting())reach=HEARING;else if(moved>.08&&!q.isCrouching()&&q.onGround()){var under=l.getBlockState(q.getOnPos());var st=under.getSoundType(l,q.getOnPos(),q);
                reach=st==net.minecraft.world.level.block.SoundType.WOOL||st==net.minecraft.world.level.block.SoundType.MOSS_CARPET?STEPS_SOFT:STEPS_HARD;}
            if(reach>0&&near<reach){d.heard=new Vec3(qr.x,0,qr.z);d.heardTicks=80;}}
        for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,GoodNightOut.area(b))){
            if(!e.onGround()||e.getPersistentData().getBoolean("GoodNightLanded"))continue;e.getPersistentData().putBoolean("GoodNightLanded",true);
            var er=GoodNightOut.rel(e,b);if(e.getAge()<200&&ClubSite.inHall(er)&&d.distanceTo(e)<THROWN){d.heard=new Vec3(er.x,0,er.z);d.heardTicks=120;}}
    }
    /** Whoever is bleeding leaves a mark where they are, every so often; marks go stale. */
    static void lay(ServerLevel l,BlockPos b,CompoundTag t,DanielEntity d,List<Prey> all){
        long now=l.getGameTime();d.trail.removeIf(s->now-s.time()>SCENT_LASTS);
        if(now%SCENT_EVERY!=0)return;
        for(var p:all)if(bleeding(t,p)){var pr=GoodNightOut.rel(p.entity(),b);d.trail.add(new Scent(new Vec3(pr.x,0,pr.z),now,p.id()));}
        while(d.trail.size()>80)d.trail.remove(0);
    }
    /** The mark of blood nearest it within reach of its nose, or null. */
    static @Nullable Scent scent(DanielEntity d,BlockPos b,Vec3 r){
        Scent best=null;double far=SCENT;
        for(var s:d.trail){double dd=Math.hypot(s.at().x-r.x,s.at().z-r.z);if(dd<far){far=dd;best=s;}}
        return best;
    }
    /** Turning its head to look off to one side of where it is going. */
    static void lookAbout(DanielEntity d,float by){double a=Math.toRadians(d.getYRot()+by);d.getLookControl().setLookAt(d.getX()-Math.sin(a)*4,d.getEyeY(),d.getZ()+Math.cos(a)*4,40,30);}
    /** At the place it heard something: still, its head going one way and the other. Then it looks behind the cover near there. */
    static void listening(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d){
        d.getNavigation().stop();d.act(DanielEntity.LISTEN);lookAbout(d,d.mindTicks<LISTEN_LEN/2?70:-70);
        if(d.mindTicks==8)GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.BREATH.get(),.8F,1.25F);
        if(d.mindTicks>=LISTEN_LEN){d.searchLeft.clear();var from=d.searchFrom;
            var near=new ArrayList<Integer>();for(int g=0;g<ClubSite.GROUPS.size();g++){var k=ClubSite.GROUPS.get(g).kind();if(k!=ClubSite.Kind.TABLE&&k!=ClubSite.Kind.PARTITION)continue;
                var c=ClubSite.GROUPS.get(g).centre();if(Math.hypot(c.x-from.x,c.z-from.z)<7&&!(k==ClubSite.Kind.PARTITION&&GoodNightOut.broken(t,g)))near.add(g);}
            near.sort(java.util.Comparator.comparingDouble(g->{var c=ClubSite.GROUPS.get(g).centre();return Math.hypot(c.x-from.x,c.z-from.z);}));
            for(int i=0;i<Math.min(2,near.size());i++)d.searchLeft.add(near.get(i));
            mind(d,d.searchLeft.isEmpty()?PROWL:SEARCH);}
    }
    /** Round each piece of cover in turn, its head down, and a look behind it. */
    static void searching(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,Vec3 r){
        if(d.searchLeft.isEmpty()){mind(d,PROWL);return;}
        var c=ClubSite.GROUPS.get(d.searchLeft.get(0)).centre();var spot=new Vec3(c.x,0,c.z);
        if(!GoodNightOut.near(d,b,spot,1.8)){d.act(DanielEntity.PROWL);GoodNightOut.moveDaniel(d,b,spot,.95);frustrated(l,b,t,d,r,spot);if(d.mindTicks>200){d.searchLeft.remove(0);d.mindTicks=0;}return;}
        d.getNavigation().stop();d.act(DanielEntity.SNIFF);lookAbout(d,(d.mindTicks/6)%2==0?40:-40);
        if(d.mindTicks%LOOK_LEN==0){d.searchLeft.remove(0);d.mindTicks=0;}
    }
    /** It does not leave the hall (not into the lobby, not through the service door) until it goes through the wall. */
    static void keepInside(DanielEntity d,BlockPos b){
        var r=GoodNightOut.rel(d,b);double x=Math.max(ClubSite.X0+.6,Math.min(ClubSite.X1+.4,r.x)),z=Math.max(ClubSite.Z0+.6,Math.min(ClubSite.Z1+.4,r.z));
        if(x!=r.x||z!=r.z){d.setPos(b.getX()+x,d.getY(),b.getZ()+z);d.getNavigation().stop();}
    }

    /** Behind the bar: between it and the back bar's shelves. */
    static boolean behindBar(Vec3 r){return r.x<-9&&r.x>=ClubSite.X0&&r.z>=-21.5&&r.z<-10.5;}
    /** The run of the bar still whole that is nearest someone behind it, or -1. */
    static int barRun(CompoundTag t,Vec3 r){int best=-1;double far=99;for(int g:ClubSite.BAR_GROUPS){if(GoodNightOut.broken(t,g))continue;double dz=Math.abs(ClubSite.GROUPS.get(g).centre().z-r.z);if(dz<far){far=dz;best=g;}}return best;}

    // ------------------------------------------------------------------------------------------------ the pounce
    /** One tick of a pounce: crouched and still, the eyes on them; then off the floor at them, the arms out; struck if it comes down on
     *  them. False when it is over. The world's own physics carries him: every reader sees the one leap. */
    static boolean pounce(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,@Nullable Prey p){
        d.act(DanielEntity.POUNCE);d.getNavigation().stop();
        if(d.mindTicks<GATHER){if(p==null)return false;face(d,p.entity().position());d.setDeltaMovement(0,d.getDeltaMovement().y,0);return true;}
        if(d.mindTicks==GATHER){if(p==null)return false;var to=p.entity().position().subtract(d.position()).multiply(1,0,1);double far=to.length();if(far<1e-3)return false;
            // Aimed a little short of where they stand, so it lands on them and not beyond.
            double reach=Math.min(SPRING,.2+far*.11);var dir=to.normalize();d.charge=dir;d.strike++;d.struck.clear();
            d.setDeltaMovement(dir.x*reach,SPRING_UP,dir.z*reach);d.hasImpulse=true;face(d,d.position().add(dir));
            GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.SNARL.get(),1.2F,1.15F);return true;}
        // In the air: whoever it passes through is struck once.
        var dir=d.charge;if(!d.onGround()&&d.mindTicks<GATHER+FLIGHT){var v=d.getDeltaMovement();double hv=Math.hypot(v.x,v.z);
            if(hv<.3)d.setDeltaMovement(dir.x*.3,v.y,dir.z*.3);}
        for(var q:prey(l,b,t,group)){var e=q.entity();if(d.struck.contains(q.id())||!canStrike(d,e,1.9))continue;d.struck.add(q.id());hit(l,b,t,group,d,q,POUNCE_HIT);}
        keepInside(d,b);
        return !(d.mindTicks>GATHER+2&&d.onGround())&&d.mindTicks<GATHER+FLIGHT;
    }
    /** A hop to one side, across the line from the one it is after. */
    /** A dodge answers an actual look, not merely being close to someone. */
    static boolean watching(Entity e,DanielEntity d){var to=d.getEyePosition().subtract(e.getEyePosition());return to.lengthSqr()>1e-4&&e.getLookAngle().dot(to.normalize())>.85&&(!(e instanceof net.minecraft.world.entity.LivingEntity living)||living.hasLineOfSight(d));}
    static void hop(ServerLevel l,DanielEntity d,Entity e,List<ServerPlayer> group){
        var to=e.position().subtract(d.position()).multiply(1,0,1);if(to.lengthSqr()<1e-4)return;to=to.normalize();
        var side=new Vec3(-to.z,0,to.x).scale(l.random.nextBoolean()?1:-1);var v=side.scale(.55).add(to.scale(.18));
        mind(d,HOP);d.getNavigation().stop();d.setDeltaMovement(v.x,.36,v.z);d.hasImpulse=true;face(d,e.position());
    }

    // ------------------------------------------------------------------------------------------------ the charge
    static void start(DanielEntity d,Vec3 toward){
        var dir=toward.lengthSqr()<1e-4?Vec3.directionFromRotation(0,d.getYRot()):toward.normalize();d.charge=dir;d.strike++;d.struck.clear();mind(d,CHARGE);d.act(DanielEntity.CHARGE_RUN);d.getNavigation().stop();
        face(d,d.position().add(dir));
    }
    /** One tick of a charge: straight on, breaking what it runs into; striking each person in its way once (or, in its joy, only knocking
     *  them aside); stopping against the wall, staggered. False when the charge is over. */
    static boolean chargeStep(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,boolean hunting){
        d.act(DanielEntity.CHARGE_RUN);var dir=d.charge;
        if(d.mindTicks>=CHARGE_LEN){d.setDeltaMovement(Vec3.ZERO);return false;}
        d.mindTicks++;
        // Whatever is just ahead of it, broken.
        boolean broke=false;var ahead=d.position().add(dir.scale(.9));
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)for(int y=0;y<=1;y++){
            var cell=BlockPos.containing(ahead.x+dx*.5,d.getY()+y,ahead.z+dz*.5).subtract(b);int g=ClubSite.group(cell);
            if(g>=0){var k=ClubSite.GROUPS.get(g).kind();if(k!=ClubSite.Kind.BREACH&&k!=ClubSite.Kind.CRATE&&smash(l,b,t,group,g))broke=true;}}
        var before=d.position();
        d.setDeltaMovement(dir.x*CHARGE_SPEED,d.getDeltaMovement().y,dir.z*CHARGE_SPEED);d.move(net.minecraft.world.entity.MoverType.SELF,d.getDeltaMovement());
        keepInside(d,b);
        // People in its way.
        for(var p:prey(l,b,t,group)){var e=p.entity();if(d.struck.contains(p.id())||!canStrike(d,e,1.6))continue;d.struck.add(p.id());
            if(hunting)hit(l,b,t,group,d,p,CHARGE_HIT);else knock(e,d,.8);}
        if(d.position().distanceTo(before)<.15&&!broke&&d.mindTicks>2){
            GoodNightOut.sound(group,d.position().add(0,1,0),SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,1F,.6F);d.setDeltaMovement(Vec3.ZERO);
            if(hunting)mind(d,STAGGER);return false;}
        return true;
    }
    /** Contact range alone is not enough: an intact wall protects the person beyond it. */
    public static boolean canStrike(DanielEntity d,Entity e,double reach){return e.isAlive()&&e.level()==d.level()&&e.distanceTo(d)<=reach&&d.hasLineOfSight(e);}
    static void knock(Entity e,DanielEntity d,double strength){
        var away=e.position().subtract(d.position()).multiply(1,0,1);if(away.lengthSqr()<1e-4)away=d.charge;away=away.normalize();
        if(e instanceof ServerPlayer p){p.knockback(strength,-away.x,-away.z);p.hurtMarked=true;}
    }
    /** Struck: a reader is hurt and thrown; Ruth or the bartender are hurt, and a second blow kills them. */
    static void hit(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,DanielEntity d,Prey p,float damage){
        GoodNightOut.sound(group,d.position().add(0,1.5,0),GoodNightRegistry.SNARL.get(),1.2F,1.1F);
        if(p.reader()!=null){p.reader().hurt(l.damageSources().mobAttack(d),damage);knock(p.reader(),d,1.3);return;}
        if(p.actor()!=null){GoodNightPeople.struck(l,b,t,p.phase(),p.actor(),group);
            // A guest it has killed holds it there a while: the time a reader has to get away.
            // December 12: Ruth or the bartender, when it is the blow that kills them, the same.
            if(GoodNightPeople.state(t,p.phase())==GoodNightPeople.DEAD){var at=GoodNightPeople.rel(p.actor(),b);t.putDouble("FedX",at.x);t.putDouble("FedZ",at.z);t.remove("FedPool");d.setDeltaMovement(Vec3.ZERO);mind(d,FEED);}}
    }
    /** How long it stays over a guest it has killed, in ticks. */
    public static final int FEED_LEN=140;

    // ------------------------------------------------------------------------------------------------ the wall
    /** Long enough: two to three minutes; sooner when there is nobody left in the room for it, or when it is badly hurt. */
    static boolean breachDue(CompoundTag t,DanielEntity d,int c){
        if(t.getBoolean("Killed"))return false;
        if(c>=GoodNightOut.RAMPAGE_MAX)return true;
        if(c>=GoodNightOut.RAMPAGE_MIN&&d.mind!=CHARGE&&d.mind!=LUNGE&&d.mind!=POUNCE&&d.mind!=HOP)return true;
        if(c>=600&&t.getInt("Prey")==0&&d.mind==PROWL)return true;
        return c>=1200&&d.getHealth()<d.getMaxHealth()*.3F&&d.mind!=CHARGE;
    }
    static final Vec3 EDGE=new Vec3(18.2,0,-20.5),DEEP=new Vec3(30.5,0,-20.5);
    /** Through the east wall; to the fence at the edge of the trees, where it stops and looks; then into the trees, and gone. */
    static void breach(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        if(d==null){if(t.getBoolean("Gone")||c>40){t.putBoolean("Gone",true);GoodNightOut.next(t,GoodNightOut.AFTER);}return;}
        if(d.dead())return;
        var r=GoodNightOut.rel(d,b);int stage=t.getInt("BreachStage");
        switch(stage){
            case 0->{d.act(DanielEntity.CHARGE_RUN);GoodNightOut.moveDaniel(d,b,ClubSite.BREACH_IN,1.3);if(r.x<ClubSite.X1+1)keepInside(d,b);
                if(GoodNightOut.near(d,b,ClubSite.BREACH_IN,1.6)||c>300){if(c>300)d.setPos(b.getX()+ClubSite.BREACH_IN.x,d.getY(),b.getZ()+ClubSite.BREACH_IN.z);t.putInt("BreachStage",1);t.putInt("BreachAt",c);}}
            case 1->{d.getNavigation().stop();face(d,new Vec3(b.getX()+16,d.getY(),b.getZ()-20.5));d.act(DanielEntity.WINDUP);
                if(c-t.getInt("BreachAt")>=WINDUP_LEN){smash(l,b,t,group,ClubSite.BREACH_GROUP);t.putBoolean("Breached",true);
                    var at=new Vec3(b.getX()+13.5,b.getY()+1.5,b.getZ()-20.5);l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.BRICKS.defaultBlockState()),at.x,at.y,at.z,60,.6,1,1.2,.2);
                    GoodNightOut.sound(group,at,SoundEvents.GENERIC_EXPLODE.value(),.9F,.7F);GoodNightOut.stopMusic(group,false);
                    // The jacket it was carrying, dropped where it went through.
                    if(d.holding()){d.holding(false);var drop=ClubSite.BREACH_DROP;if(NavigationAids.isClear(l.getBlockState(b.offset(drop)))){l.setBlock(b.offset(drop),ClubBlock.of(ClubBlock.Kind.COAT,Direction.EAST),3);t.putString("Coat","floor");t.putLong("CoatAt",drop.asLong());}}
                    t.putInt("BreachStage",2);t.putInt("BreachAt",c);}}
            case 2->{d.act(DanielEntity.RUN);pant(group,d,c);move(d,b,EDGE,.32);if(GoodNightOut.near(d,b,EDGE,.8)||c-t.getInt("BreachAt")>160){t.putInt("BreachStage",3);t.putInt("BreachAt",c);}}
            case 3->{d.getNavigation().stop();d.setDeltaMovement(Vec3.ZERO);face(d,new Vec3(b.getX()+DEEP.x,d.getY(),b.getZ()+DEEP.z));d.act(DanielEntity.STAND);
                if(c-t.getInt("BreachAt")==30)GoodNightOut.sound(group,d.position().add(0,2,0),GoodNightRegistry.BREATH.get(),1F,.8F);
                if(c-t.getInt("BreachAt")>=80){t.putInt("BreachStage",4);t.putInt("BreachAt",c);GoodNightOut.sound(group,d.position(),GoodNightRegistry.WOODS.get(),1.4F,1F);}}
            default->{d.act(DanielEntity.RUN);pant(group,d,c);move(d,b,DEEP,.42);
                if(GoodNightOut.near(d,b,DEEP,1.2)||c-t.getInt("BreachAt")>120){d.discard();t.putBoolean("Gone",true);t.putString("Daniel","");GoodNightOut.next(t,GoodNightOut.AFTER);}}
        }
    }
    /** Out in the open and glad of it: quick, open-mouthed breaths as he runs. */
    static void pant(List<ServerPlayer> group,DanielEntity d,int c){if(c%9==0)GoodNightOut.sound(group,d.position().add(0,1.8,0),GoodNightRegistry.BREATH.get(),1.3F,1.45F+(c%18==0?.08F:0F));}
    /** Straight there, on its own feet: outside, through rubble, the fence gap and between the trees. */
    static void move(DanielEntity d,BlockPos b,Vec3 to,double speed){
        var r=GoodNightOut.rel(d,b);var dir=new Vec3(to.x-r.x,0,to.z-r.z);if(dir.lengthSqr()<.01)return;dir=dir.normalize();
        face(d,d.position().add(dir));d.getNavigation().stop();d.setDeltaMovement(dir.x*speed,d.getDeltaMovement().y,dir.z*speed);
    }

    // ------------------------------------------------------------------------------------------------ hurt, and killed
    /** Hurt by someone: it turns on them, seen or not, and makes for where they did it from. */
    static void hurt(DanielEntity d,DamageSource source,float amount){
        if(!(source.getEntity() instanceof ServerPlayer p))return;
        // 0.4.826: struck out of looking at someone it knew, it has done with looking for a while; it went straight back to it, and could be
        // killed where it stood.
        if(d.mind==RECOGNIZE)d.recognizeCooldown=COOLDOWN;
        if(d.level() instanceof ServerLevel l){var t=GoodNightOut.world(l.getServer());if(t.contains("Base")){var r=GoodNightOut.rel(p,BlockPos.of(t.getLong("Base")));d.heard=new Vec3(r.x,0,r.z);d.heardTicks=120;}}
        // A rush, a spring, or the moment after one, it finishes first.
        d.aggression++;if(switch(d.mind){case PROWL,STALK,RECOGNIZE,LISTEN,SEARCH,TEAR,HANDLE,FEED->true;default->false;}){d.target=p.getUUID();mind(d,STALK);d.mindTicks=21;d.getNavigation().stop();face(d,p.position());}
        if(d.level() instanceof ServerLevel l&&l.random.nextInt(2)==0)d.playSound(GoodNightRegistry.SNARL.get(),1.2F,1.2F);
    }
    /** Killed: it goes down where it is and lies there. The music, what is left of it, stops. */
    static void killed(DanielEntity d,DamageSource source){
        if(!(d.level() instanceof ServerLevel l)||d.dead())return;
        if(source.getEntity() instanceof ServerPlayer p)d.hurtBy.add(p.getUUID());
        boolean carrying=d.holding();
        d.form(DanielEntity.DEAD);d.act(DanielEntity.LIE);d.holding(false);d.getNavigation().stop();d.setDeltaMovement(Vec3.ZERO);d.setHealth(1);d.mind=PROWL;d.target=null;
        d.playSound(GoodNightRegistry.WHIMPER.get(),1.4F,.7F);
        var t=GoodNightOut.world(l.getServer());if(!t.contains("Base"))return;var b=BlockPos.of(t.getLong("Base"));
        var group=GoodNightOut.group(l.getServer(),b);
        GoodNightOut.stopMusic(group,false);GoodNightOut.stopMusic(group,true);
        var r=GoodNightOut.rel(d,b);t.putString("FellIn",fellIn(r));
        // December 15: the jacket it was carrying stays where it lies, not lost with it.
        if(carrying)for(var cell:new BlockPos[]{BlockPos.containing(r.x,0,r.z),BlockPos.containing(r.x+1,0,r.z),BlockPos.containing(r.x-1,0,r.z),BlockPos.containing(r.x,0,r.z+1),BlockPos.containing(r.x,0,r.z-1)})
            if(NavigationAids.isClear(l.getBlockState(b.offset(cell)))){l.setBlock(b.offset(cell),ClubBlock.of(ClubBlock.Kind.COAT,Direction.NORTH),3);t.putString("Coat","floor");t.putLong("CoatAt",cell.asLong());break;}
        t.putBoolean("Killed",true);t.putFloat("DHealth",1);if(t.getInt("Phase")<GoodNightOut.AFTER)GoodNightOut.next(t,GoodNightOut.AFTER);
        GoodNightOut.world(l.getServer(),t);
    }
    /** Where it fell, for the account: on the dance floor, at the bar, in the kitchen, out on the lot, or among the tables. */
    static String fellIn(Vec3 r){
        if(ClubSite.outside(r))return "lot";if(ClubSite.inKitchen(r))return "kitchen";
        if(r.x<-8&&r.z>=-22&&r.z<-10)return "bar";if(r.x>=-6&&r.x<7&&r.z>=-22&&r.z<-13)return "floor";return "room";
    }
    /** December 15: while it hunts, a reader who is not in the hall with it (in the lobby or out on the lot) cannot hurt it from there:
     *  where it cannot reach them is no place to wear it down from. True, with a word to them, when the blow does nothing. */
    static boolean outOfReach(DanielEntity d,ServerPlayer p){
        if(!(d.level() instanceof ServerLevel l))return false;var t=GoodNightOut.world(l.getServer());
        if(!t.contains("Base")||t.getInt("Phase")>=GoodNightOut.BREACH)return false;
        var r=GoodNightOut.rel(p,BlockPos.of(t.getLong("Base")));if(ClubSite.inHall(r)&&!ClubSite.inLobby(r))return false;
        GoodNightOut.cue(p,GoodNightTexts.OUT_OF_REACH);return true;
    }
}
