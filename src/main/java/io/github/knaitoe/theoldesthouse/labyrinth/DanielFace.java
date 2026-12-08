package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 0.4.810, A Good Night Out: what Daniel leaves behind him in blood. The owner, of his face: "Have the flesh of the face sit atop the
 * beast like a mask then he either snaps his face and slings the face-mask to the floor or against a wall, or tilts his head up and
 * snaps the face-mask down his gullet"; and then: "Add blood effects too".
 * <p>
 * Two kinds. FACE is the man's face as the beast flings it off (GoodNightBeast.unmask): it flies, turning over and trailing blood, until
 * it meets a floor, a wall or a ceiling, and there it sticks, flat against it, in a splash of its own blood, and stays. POOL is blood
 * alone, lying where he changed: what came off him. Both are the server's (where it flies, where it sticks and which way round), so every
 * reader sees the same face in the same place; GoodNightClientEvents draws them. They are the club's: a club that is reset or gone
 * takes them with it (GoodNightOut.keep).
 */
public final class DanielFace extends Entity {
    public static final int FACE=0,POOL=1;
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(DanielFace.class,EntityDataSerializers.INT),
        STUCK=SynchedEntityData.defineId(DanielFace.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ROLL=SynchedEntityData.defineId(DanielFace.class,EntityDataSerializers.FLOAT);
    /** Blood, dark and fresh: the mist off it, and the drops that fall. */
    public static final DustParticleOptions MIST=new DustParticleOptions(new Vector3f(.42F,.02F,.03F),1.6F),SPOT=new DustParticleOptions(new Vector3f(.3F,.01F,.02F),1.1F);
    public static final BlockParticleOption DROPS=new BlockParticleOption(ParticleTypes.BLOCK,Blocks.NETHER_WART_BLOCK.defaultBlockState());

    public DanielFace(EntityType<? extends DanielFace> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(KIND,FACE);b.define(STUCK,-1);b.define(ROLL,0F);}
    public int kind(){return entityData.get(KIND);}public void kind(int k){entityData.set(KIND,k);}
    /** The face of the block it is stuck to, as the direction out of that face; null while it flies. */
    public Direction stuck(){int s=entityData.get(STUCK);return s<0?null:Direction.from3DDataValue(s);}
    public void stick(Direction out,float roll){entityData.set(STUCK,out.get3DDataValue());entityData.set(ROLL,roll);}
    /** How it lies turned on what it is stuck to, in degrees. */
    public float roll(){return entityData.get(ROLL);}

    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel l))return;
        if(tickCount%40==0&&!GoodNightOut.keep(this)){discard();return;}
        if(stuck()!=null)return;
        // In the air: it falls as it goes, and trails blood.
        var v=getDeltaMovement().add(0,-.05,0).scale(.985);var from=position();var to=from.add(v);
        var hit=l.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        if(hit.getType()==HitResult.Type.BLOCK){
            var out=hit.getDirection();var at=hit.getLocation().add(out.getStepX()*.03,out.getStepY()*.03,out.getStepZ()*.03);
            setPos(at);setDeltaMovement(Vec3.ZERO);stick(out,random.nextFloat()*360);
            l.sendParticles(MIST,at.x,at.y,at.z,24,.25,.25,.25,.05);l.sendParticles(DROPS,at.x,at.y,at.z,14,.2,.2,.2,.1);
            l.playSound(null,at.x,at.y,at.z,SoundEvents.SLIME_SQUISH,SoundSource.HOSTILE,1.2F,.55F);
            return;
        }
        setPos(to);setDeltaMovement(v);
        l.sendParticles(MIST,to.x,to.y,to.z,3,.06,.06,.06,0);if(tickCount%2==0)l.sendParticles(DROPS,to.x,to.y,to.z,1,.04,.04,.04,0);
        if(tickCount>200)discard();
    }
    /** It lies wherever it is: drawn while any of it, its blood too, could be on screen. */
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(1);}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean isPushedByFluid(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public boolean hurt(DamageSource source,float amount){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag t){entityData.set(KIND,t.getInt("Kind"));entityData.set(STUCK,t.contains("Stuck")?t.getInt("Stuck"):-1);entityData.set(ROLL,t.getFloat("Roll"));}
    @Override protected void addAdditionalSaveData(CompoundTag t){t.putInt("Kind",kind());t.putInt("Stuck",entityData.get(STUCK));t.putFloat("Roll",roll());}
}
