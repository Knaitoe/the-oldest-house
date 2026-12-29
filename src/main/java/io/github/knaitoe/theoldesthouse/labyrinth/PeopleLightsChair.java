package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.817, After the People Lights Have Gone Off (docs/PEOPLE_LIGHTS_0_4_817.md): the spare wheelchair, ridden. A reader who sits in
 * the chair block at the stair head rides this in its place and steers it by walking: the input the client sends while riding moves
 * the chair along the rider's view at walking pace, with the wheels' sound for the floor under it. Bound to its house, it never
 * leaves the study's floor and never rolls past the lip of the stair on its own; only {@link #push} takes it toward the edge, a
 * block short of over, and {@link #haulBack} brings it a block back. Standing up puts the chair block down where it stands.
 * 0.4.826: the forward key held against the lip is a push, once a second; it was a right click, which nothing suggests and which an empty
 * hand never sent.
 */
public final class PeopleLightsChair extends Entity {
    private static final EntityDataAccessor<BlockPos> BASE=SynchedEntityData.defineId(PeopleLightsChair.class,EntityDataSerializers.BLOCK_POS);
    /** Blocks per tick when walked, and the lip: the chair stops this far short of the stair's top step on its own, and is pushed no further than this. */
    public static final double PACE=.08,LIP_Z=-11.6,PUSHED_Z=-10.9;
    /** Ticks the key is held against the lip for each push. */
    public static final int PUSH_EVERY=20;
    private int pushes,rolling,held;private boolean hauled;
    public PeopleLightsChair(EntityType<? extends PeopleLightsChair> type,Level level){super(type,level);setNoGravity(true);noPhysics=true;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(BASE,BlockPos.ZERO);}
    /** The house this chair belongs to. */
    public void bind(BlockPos base){entityData.set(BASE,base.immutable());}
    public BlockPos base(){return entityData.get(BASE);}
    public int pushes(){return pushes;}
    private Vec3 rel(Vec3 at){var b=base();return at.subtract(b.getX(),b.getY(),b.getZ());}
    private static boolean inLipColumn(Vec3 r){return r.x>=-4.6&&r.x<-1.4;}
    /** At the lip of the stair: in its column, at the edge the walk stops at. Only here does a push rock the chair. */
    public boolean atLip(){var r=rel(position());return inLipColumn(r)&&r.z>=LIP_Z-.05;}
    /** Floor under all four corners of the seat: the chair never hangs over the well, the stair or the rail's end. */
    private boolean grounded(Vec3 target){for(double dx:new double[]{-.3,.3})for(double dz:new double[]{-.3,.3}){var at=BlockPos.containing(target.x+dx,target.y-.5,target.z+dz);if(level().getBlockState(at).getCollisionShape(level(),at).isEmpty())return false;}return true;}
    /** The chair block goes down where the chair stopped, facing the way it faced, if that cell is free with a floor under it; otherwise back at its spot by the stair head. */
    private void putDown(){
        if(!(level() instanceof ServerLevel l))return;var at=blockPosition();var below=at.below();
        if((l.getBlockState(at).isAir()||l.getBlockState(at).canBeReplaced())&&!l.getBlockState(below).getCollisionShape(l,below).isEmpty()){l.setBlock(at,PeopleLightsBlock.of(PeopleLightsBlock.Kind.CHAIR,Direction.fromYRot(getYRot())),3);return;}
        var spare=base().offset(PeopleLightsSite.SPARE_CHAIR);if(NavigationAids.isClear(l.getBlockState(spare)))l.setBlock(spare,PeopleLightsBlock.of(PeopleLightsBlock.Kind.CHAIR,Direction.SOUTH),3);
    }

    /** A reader sits in the chair block at a spot: the block goes, the chair stands in its place facing a way, and the reader rides it. Null, and nothing changes, if no chair stands there. */
    @Nullable public static PeopleLightsChair sit(ServerPlayer p,BlockPos b,BlockPos at,Direction facing){
        var l=p.serverLevel();var pos=b.offset(at);
        if(!PeopleLightsBlock.is(l.getBlockState(pos),PeopleLightsBlock.Kind.CHAIR))return null;
        var chair=PeopleLightsRegistry.CHAIR.get().create(l);if(chair==null)return null;
        l.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
        chair.bind(b);var center=Vec3.atBottomCenterOf(pos);chair.moveTo(center.x,center.y,center.z,facing.toYRot(),0);chair.setYRot(facing.toYRot());chair.yRotO=chair.getYRot();
        l.addFreshEntity(chair);p.startRiding(chair,true);
        return chair;
    }
    /** The rider gets up: the chair block stands where the chair stopped, facing the way it faced. */
    public void stand(ServerPlayer p){
        if(p.getVehicle()==this)p.stopRiding();ejectPassengers();putDown();discard();
    }
    /** A push toward the stair, from the lip's column only: so far along the way the chair faces, never past the lip's limit, never off the floor. */
    public void push(double blocks){
        if(!inLipColumn(rel(position())))return;
        var yaw=Math.toRadians(getYRot());var along=new Vec3(-Math.sin(yaw),0,Math.cos(yaw)).scale(blocks);
        var target=position().add(along);var r=rel(target);if(!inLipColumn(r))return;
        if(r.z>PUSHED_Z)target=new Vec3(target.x,target.y,base().getZ()+PUSHED_Z);
        if(PeopleLightsSite.onStudy(rel(target))&&grounded(target)&&level().noCollision(this,getBoundingBox().move(target.subtract(position())))){setPos(target);pushes++;}
    }
    /** Something hauls the chair a block back, north, away from the edge. */
    public void haulBack(){var target=position().add(0,0,-1);if(PeopleLightsSite.onStudy(rel(target))&&grounded(target))setPos(target);pushes=0;hauled=true;}

    @Override public void tick(){
        super.tick();
        if(level().isClientSide)return;
        if(!(getFirstPassenger() instanceof ServerPlayer rider)){if(tickCount>40&&getPassengers().isEmpty()){putDown();discard();}return;}
        setYRot(rider.getYRot());
        float forward=rider.zza,strafe=rider.xxa;
        // Hauled back, it goes nowhere until he has let go of the key.
        if(forward<.01F)hauled=false;else if(hauled)return;
        if(forward>.01F&&atLip()&&Math.abs(net.minecraft.util.Mth.wrapDegrees(getYRot()-Direction.SOUTH.toYRot()))<=45){if(++held>=PUSH_EVERY){held=0;PeopleLights.rock(rider,this);}return;}
        held=0;
        if(Math.abs(forward)<.01F&&Math.abs(strafe)<.01F)return;
        var input=new Vec3(strafe,0,forward).normalize().scale(PACE).yRot((float)-Math.toRadians(getYRot()));
        var moved=roll(input)||roll(new Vec3(input.x,0,0))||roll(new Vec3(0,0,input.z));
        if(moved&&!atLip())pushes=0;
        if(moved&&++rolling%10==0&&level() instanceof ServerLevel l){
            var floor=PeopleLightsSite.floor(l,base(),rel(position()));
            var sound=switch(floor){case TILE->PeopleLightsRegistry.WHEELS_TILE.get();case WOOD->PeopleLightsRegistry.WHEELS_WOOD.get();case KITCHEN->PeopleLightsRegistry.WHEELS_KITCHEN.get();default->PeopleLightsRegistry.WHEELS_RUNNER.get();};
            l.playSound(null,getX(),getY(),getZ(),sound,SoundSource.NEUTRAL,floor==PeopleLightsSite.Floor.OTHER||floor==PeopleLightsSite.Floor.RUNNER?.25F:.8F,1F);
        }
    }
    private static boolean pastLip(Vec3 r){return inLipColumn(r)&&r.z>LIP_Z+.001;}
    /** One step of walking the chair, if the step keeps it on the study's floor, short of the lip and clear of the walls. 0.4.826: from past the lip it can be rolled back or along; pushed there, or sat in again there, it could not be moved at all. */
    private boolean roll(Vec3 delta){
        if(delta.lengthSqr()<1e-8)return false;
        var target=position().add(delta);var now=rel(position());var r=rel(target);
        if(PeopleLightsSite.onStudy(now)&&!PeopleLightsSite.onStudy(r))return false;
        if(pastLip(now)){if(delta.z>0)return false;}
        else if(pastLip(r)){if(!inLipColumn(now)&&r.z>LIP_Z+.3)return false;target=new Vec3(target.x,target.y,base().getZ()+LIP_Z);}
        if(!grounded(target)||!level().noCollision(this,getBoundingBox().move(target.subtract(position()))))return false;
        setPos(target);return true;
    }
    @Override protected boolean canAddPassenger(Entity e){return getPassengers().isEmpty();}
    @Override protected Vec3 getPassengerAttachmentPoint(Entity e,EntityDimensions d,float scale){return new Vec3(0,.5,0);}
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger){return Vec3.atBottomCenterOf(blockPosition().north());}
    /** 0.4.826: under its own rider's hand wherever they look, and nobody else's: with nothing found under it, an empty hand sends no click at all. */
    @Override public boolean isPickable(){return getFirstPassenger() instanceof net.minecraft.world.entity.player.Player p&&(!level().isClientSide||p.isLocalPlayer());}
    @Override public float getPickRadius(){return 1;}
    @Override public boolean isAttackable(){return false;}
    /** The push itself is the server's (PeopleLights.rockChair); here the click is answered, so that what is in the hand is not used as well. */
    @Override public InteractionResult interact(net.minecraft.world.entity.player.Player p,net.minecraft.world.InteractionHand hand){return p.getVehicle()==this?InteractionResult.sidedSuccess(level().isClientSide):InteractionResult.PASS;}
    @Override protected void readAdditionalSaveData(CompoundTag t){entityData.set(BASE,BlockPos.of(t.getLong("Base")));}
    @Override protected void addAdditionalSaveData(CompoundTag t){t.putLong("Base",base().asLong());}
}
