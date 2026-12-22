package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): Daniel, the whole evening, as one body. He is a man in a pale
 * shirt, dark trousers and a jacket; then, over thirty seconds, he changes; then he is the thing he changed into. There is no swap: the
 * client draws one rig (DanielModel) whose parts grow, stretch and give way with {@link #change()}, so whatever is on screen is the man
 * in the middle of becoming it.
 * <p>
 * The server owns everything: his form, how far the change has gone, what he is doing (his act), and, as the beast, what he is after.
 * What he is after, his strikes and his recoveries are kept on him (GoodNightBeast decides them), so a reloaded room carries on where it
 * was. He cannot be hurt as a man or while he changes; as the beast he can be, and killed. When he is killed he does not vanish: he lies
 * where he fell.
 */
public final class DanielEntity extends PathfinderMob {
    public static final int HUMAN=0,CHANGING=1,BEAST=2,DEAD=3;
    /** What he is doing, as a man: */
    public static final int IDLE=0,LAUGH=1,DRINK=2,DANCE=3,PARTNER=4,SWEAT=5,CATCH=6,BRACE=7,BACK=8,SIT=9;
    /** changing: */
    public static final int CHANGE=10;
    public static final int COAT_OFF=11,RISE=12,RISE_TICKS=8;
    /** and as the beast. */
    public static final int STAND=20,PROWL=21,STALK=22,WINDUP=23,CHARGE_RUN=24,LUNGE=25,SWEEP=26,TEAR=27,RECOGNIZE=28,WHIMPER=29,STAGGER=30,
        DANCE_STEP=31,RUN=32,HANDLE=33,LIE=34,EXAMINE=35,
    /** Rid of the man's face, which came through the change whole and sits on his muzzle: flung off with a whip of the head, to lie
     *  where it lands; or the head tipped back and the face snapped down. */
        UNMASK_SLING=36,UNMASK_SWALLOW=37,
    /** Stopped to listen, its head turning; its head low, looking behind something. */
        LISTEN=38,SNIFF=39,
    /** His first breath, hard and then easy; surprised at what he broke; reaching for Ruth; looking at his hand after. */
        BREATHE=40,STRENGTH=41,REACH=42,DISTRESS=43,
    /** 0.4.813 (owner: "he should be fast, agile. he should stalk and pounce, jump around"): gathered to spring and in the air; a hop
     *  aside, out of the line someone is looking along; the fast low run on all fours when he has the scent. */
        POUNCE=44,HOP=45,LOPE=46,
    /** December 12 (the owner: "Daniel should temporarily idle at a corpse, consuming it"): down on his haunches over someone he has
     *  killed, the hands pinning them, the head going down into them, worrying, wrenching back with a mouthful, and chewing. */
        FEED=47;
    /** The ticks into each unmasking at which the face leaves him: the server lets it go then, and the model stops drawing it then. */
    public static final int SLING_AT=10,SWALLOW_AT=16;
    public static final float HEALTH=120;
    private static final EntityDataAccessor<Long> VOICE=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> VOICE_AT=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FORM=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.INT),
        PROGRESS=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.INT),ACT=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.INT),
        ACT_AGE=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> JACKET=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.BOOLEAN),
        HOLDING=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.BOOLEAN),
        MASK=SynchedEntityData.defineId(DanielEntity.class,EntityDataSerializers.BOOLEAN);

    // ------------------------------------------------------------------------------------------------ what he is after (GoodNightBeast)
    /** The beast's state and how long it has been in it, its target, where it last heard something, its charge, its strike and whom
     *  that strike has hit, and when it may next stop for someone it knows. */
    public int mind,mindTicks,frustration,recognizeCooldown,aggression;
    public @Nullable UUID target;public Vec3 heard=Vec3.ZERO;public int heardTicks;public Vec3 charge=Vec3.ZERO;
    public int strike;public final Set<UUID> struck=new HashSet<>();public final Set<UUID> hurtBy=new HashSet<>();
    public Vec3 lastPos=Vec3.ZERO;public int stuck;
    /** The trail of whoever is bleeding, as it was laid (GoodNightBeast.Scent): it follows where they went, not where they are. Where it
     *  last heard something, and the cover near there still to be searched. Not kept through a save: a reloaded beast starts fresh. */
    public final java.util.List<GoodNightBeast.Scent> trail=new java.util.ArrayList<>();
    public Vec3 searchFrom=Vec3.ZERO;public final java.util.List<Integer> searchLeft=new java.util.ArrayList<>();

    public DanielEntity(EntityType<? extends DanielEntity> type,Level level){super(type,level);setPersistenceRequired();setCanPickUpLoot(false);}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HEALTH).add(Attributes.ARMOR,4)
        .add(Attributes.MOVEMENT_SPEED,.3).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.6).add(Attributes.STEP_HEIGHT,1.1);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(FORM,HUMAN);b.define(PROGRESS,0);b.define(ACT,IDLE);b.define(ACT_AGE,0);b.define(JACKET,true);b.define(HOLDING,false);b.define(MASK,false);b.define(VOICE,0L);b.define(VOICE_AT,0);}
    /** Daniel has his own moving jaw. Give it the same rhythm as the people he answers. */
    public void speaks(String line,int turn){
        if(form()!=HUMAN)return;
        entityData.set(VOICE,SpeechRhythm.cue(line,turn));
        entityData.set(VOICE_AT,(int)level().getGameTime());
    }
    public float speech(float partial){
        if(form()!=HUMAN||!isAlive())return 0;
        long cue=entityData.get(VOICE);
        int age=(int)level().getGameTime()-entityData.get(VOICE_AT);
        return SpeechRhythm.opening(cue,SpeechRhythm.duration(cue)-age,partial,getId());
    }
    public int form(){return entityData.get(FORM);}
    public void form(int f){if(form()!=f){entityData.set(VOICE,0L);entityData.set(FORM,f);refreshDimensions();}}
    /** How far the change has gone, 0 (a man) to 1 (the beast). */
    public float change(){return entityData.get(PROGRESS)/1000F;}
    public void change(float c){int v=Math.round(Math.max(0,Math.min(1,c))*1000);if(v!=entityData.get(PROGRESS)){int before=stage(entityData.get(PROGRESS));entityData.set(PROGRESS,v);if(stage(v)!=before)refreshDimensions();}}
    private static int stage(int progress){return progress<450?0:progress<800?1:2;}
    public int act(){return entityData.get(ACT);}
    /** A new act starts its clock again; the same act carries on. */
    public void act(int a){if(act()!=a){entityData.set(ACT,a);entityData.set(ACT_AGE,(int)level().getGameTime());}}
    /** How long he has been at his act, in ticks, by the world's clock: the same on the server and every client, whenever they joined. */
    public int actAge(){return Math.max(0,(int)level().getGameTime()-entityData.get(ACT_AGE));}
    /** 0.4.826: how far he is up out of his crouch for someone he knew, so many ticks into it (DanielModel). He comes up as he looks at them,
     *  and is up already when he begins to whimper: he dropped back into it as the sound came, and rose again. */
    public static float softened(int act,float t){if(act==WHIMPER)return 1;float k=Math.max(0,Math.min(1,t/25F));return k*k*(3-2*k);}
    public boolean jacket(){return entityData.get(JACKET);}public void jacket(boolean on){entityData.set(JACKET,on);}
    /** Carrying his jacket in one hand, as the beast, having picked it up. */
    public boolean holding(){return entityData.get(HOLDING);}public void holding(boolean on){entityData.set(HOLDING,on);}
    /** The man's face still on him, from the start of the change until he is rid of it. */
    public boolean masked(){return entityData.get(MASK);}public void mask(boolean on){entityData.set(MASK,on);}
    public boolean beast(){return form()==BEAST;}
    public boolean dead(){return form()==DEAD;}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(FORM.equals(key)||PROGRESS.equals(key))refreshDimensions();}
    /** His body: a man's; through the change it grows and hunches; the beast, broad and tall even bent over; lying where he fell. */
    @Override public EntityDimensions getDefaultDimensions(Pose pose){
        int f=form();if(f==DEAD)return EntityDimensions.scalable(1.6F,.7F).withEyeHeight(.5F);
        int s=f==HUMAN?0:f==BEAST?2:stage(entityData.get(PROGRESS));
        return switch(s){case 0->EntityDimensions.scalable(.6F,1.85F).withEyeHeight(1.62F);case 1->EntityDimensions.scalable(.9F,2F).withEyeHeight(1.7F);default->EntityDimensions.scalable(1.2F,2.3F).withEyeHeight(1.95F);};
    }
    @Override public Component getName(){return hasCustomName()?super.getName():Component.literal("Daniel");}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean canBeLeashed(){return false;}
    @Override public boolean isPushable(){return beast();}
    @Override protected void doPush(Entity other){if(beast())super.doPush(other);}
    @Override public boolean canBeCollidedWith(){return dead()?false:super.canBeCollidedWith();}
    @Override public boolean isPickable(){return true;}
    /** A man cannot be hurt here, nor anyone halfway through becoming something else; the beast can, and killed. */
    @Override public boolean hurt(DamageSource source,float amount){
        if(level().isClientSide)return false;
        if(dead()||!beast()){if(source.getEntity() instanceof ServerPlayer p&&form()==HUMAN)GoodNightOut.shoved(p,this);return false;}
        if(source.getEntity() instanceof ServerPlayer p){if(GoodNightBeast.outOfReach(this,p))return false;hurtBy.add(p.getUUID());}
        // The blow lands as any blow does, through his armor and the moment after the last one; if what gets through is enough, die()
        // lays him down where he is (GoodNightBeast.killed) instead of taking him away.
        boolean hit=super.hurt(source,amount);if(hit&&!dead())GoodNightBeast.hurt(this,source,amount);return hit;
    }
    @Override public void die(DamageSource source){if(!level().isClientSide&&!dead()){setHealth(1);GoodNightBeast.killed(this,source);}}
    @Override protected boolean shouldDropLoot(){return false;}
    @Override protected InteractionResult mobInteract(Player who,InteractionHand hand){
        if(hand==InteractionHand.MAIN_HAND&&who instanceof ServerPlayer p){GoodNightOut.touchDaniel(p,this);}
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public void tick(){
        super.tick();
        if(dead()){setDeltaMovement(getDeltaMovement().multiply(0,1,0));getNavigation().stop();}
        if(!level().isClientSide)GoodNightOut.daniel(this);
    }
    @Override public void addAdditionalSaveData(CompoundTag t){
        super.addAdditionalSaveData(t);t.putInt("Form",form());t.putInt("Progress",entityData.get(PROGRESS));t.putInt("Act",act());t.putInt("ActAge",actAge());t.putBoolean("Jacket",jacket());t.putBoolean("Holding",holding());t.putBoolean("Mask",masked());
        t.putInt("Mind",mind);t.putInt("MindTicks",mindTicks);t.putInt("Frustration",frustration);t.putInt("RecognizeCooldown",recognizeCooldown);t.putInt("Aggression",aggression);
        if(target!=null)t.putUUID("Target",target);t.putDouble("HeardX",heard.x);t.putDouble("HeardZ",heard.z);t.putInt("HeardTicks",heardTicks);
        t.putDouble("ChargeX",charge.x);t.putDouble("ChargeZ",charge.z);t.putInt("Strike",strike);
        var hit=new ListTag();for(var u:struck)hit.add(NbtUtils.createUUID(u));t.put("Struck",hit);
        var by=new ListTag();for(var u:hurtBy)by.add(NbtUtils.createUUID(u));t.put("HurtBy",by);
    }
    @Override public void readAdditionalSaveData(CompoundTag t){
        super.readAdditionalSaveData(t);entityData.set(FORM,t.getInt("Form"));entityData.set(PROGRESS,t.getInt("Progress"));entityData.set(ACT,t.getInt("Act"));entityData.set(ACT_AGE,(int)level().getGameTime()-t.getInt("ActAge"));
        entityData.set(JACKET,!t.contains("Jacket")||t.getBoolean("Jacket"));entityData.set(HOLDING,t.getBoolean("Holding"));entityData.set(MASK,t.getBoolean("Mask"));
        mind=t.getInt("Mind");mindTicks=t.getInt("MindTicks");frustration=t.getInt("Frustration");recognizeCooldown=t.getInt("RecognizeCooldown");aggression=t.getInt("Aggression");
        target=t.hasUUID("Target")?t.getUUID("Target"):null;heard=new Vec3(t.getDouble("HeardX"),0,t.getDouble("HeardZ"));heardTicks=t.getInt("HeardTicks");
        charge=new Vec3(t.getDouble("ChargeX"),0,t.getDouble("ChargeZ"));strike=t.getInt("Strike");
        struck.clear();for(var e:t.getList("Struck",Tag.TAG_INT_ARRAY))struck.add(NbtUtils.loadUUID(e));
        hurtBy.clear();for(var e:t.getList("HurtBy",Tag.TAG_INT_ARRAY))hurtBy.add(NbtUtils.loadUUID(e));
        refreshDimensions();
    }
}
