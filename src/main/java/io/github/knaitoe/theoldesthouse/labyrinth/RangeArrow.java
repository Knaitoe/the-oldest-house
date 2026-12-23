package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.829: an arrow of an archery range, blunt, with its archer's color on the feathers. It stands where it lands until its end has been counted
 * ({@link ArcheryRanges}). It does nobody any harm, nobody picks it up, and it is not kept when the world is saved.
 */
public final class RangeArrow extends AbstractArrow {
    private static final EntityDataAccessor<Integer> PLACE=SynchedEntityData.defineId(RangeArrow.class,EntityDataSerializers.INT);
    /** How long one may fly before it counts as wide. Its range keeps that time and not the arrow: one that has left the ground that ticks does not. */
    public static final int FLIGHT=80;
    @Nullable BlockPos target;long sitting;private long loosed;private boolean down;
    public RangeArrow(EntityType<? extends RangeArrow> type,Level l){super(type,l);pickup=Pickup.DISALLOWED;setBaseDamage(0);}
    RangeArrow(Level l,@Nullable LivingEntity archer,Vec3 from,BlockPos target,long sitting,int place){
        this(CampGamesRegistry.ARROW.get(),l);setPos(from.x,from.y,from.z);if(archer!=null)setOwner(archer);
        this.target=target.immutable();this.sitting=sitting;loosed=l.getGameTime();entityData.set(PLACE,place);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PLACE,0);}
    /** Which of the two loosed it, for the color of its feathers. */
    public int place(){return entityData.get(PLACE);}
    @Override protected ItemStack getDefaultPickupItem(){return new ItemStack(Items.ARROW);}
    @Override protected SoundEvent getDefaultHitGroundSoundEvent(){return CampGamesRegistry.ARROW_WIDE.get();}
    @Override public void tick(){
        super.tick();if(level().isClientSide)return;
        if(!ArcheryRanges.knows(this))discard();
    }
    boolean lost(long now){return isRemoved()||now-loosed>FLIGHT;}
    @Override protected void onHitBlock(BlockHitResult hit){
        var ring=ArcheryGame.Ring.MISS;double distance=0;var s=level().getBlockState(hit.getBlockPos());boolean straw=ArcheryTargetBlock.is(s);
        if(straw&&hit.getDirection()==s.getValue(ArcheryTargetBlock.FACING)&&ArcheryTargetBlock.foot(s,hit.getBlockPos()).equals(target)){
            var at=ArcheryTargetBlock.onFace(target,s.getValue(ArcheryTargetBlock.FACING),hit.getLocation());ring=ArcheryGame.ring(at[0],at[1]);distance=Math.hypot(at[0],at[1]);
        }
        setSoundEvent(straw?CampGamesRegistry.ARROW_STRAW.get():CampGamesRegistry.ARROW_WIDE.get());
        super.onHitBlock(hit);
        if(!level().isClientSide)land(ring,distance);
    }
    /** It flies by any player in the way, whatever the server says of players harming each other: nobody spoils a match, or is hurt, by standing there. */
    @Override protected boolean canHitEntity(Entity e){return !(e instanceof Player)&&super.canHitEntity(e);}
    /** The game looks for where an arrow's way goes into a body. One that has walked up to the arrow between two ticks has it inside already, and is struck as well. */
    @Override protected @Nullable EntityHitResult findHitEntity(Vec3 from,Vec3 to){
        for(var e:level().getEntities(this,getBoundingBox().inflate(1),this::canHitEntity))if(e.getBoundingBox().inflate(.3).contains(from))return new EntityHitResult(e);
        return super.findHitEntity(from,to);
    }
    @Override protected void onHitEntity(EntityHitResult hit){
        // It drops away from any creature it strikes and counts for nothing. The camp's own man is another matter.
        setDeltaMovement(getDeltaMovement().scale(-.1));
        if(level().isClientSide)return;
        if(hit.getEntity() instanceof LiteraryActor a&&getOwner() instanceof net.minecraft.server.level.ServerPlayer p)CarcassHunt.arrow(a,p);
        land(ArcheryGame.Ring.MISS,0);
    }
    private void land(ArcheryGame.Ring ring,double distance){if(down)return;down=true;ArcheryRanges.landed(this,ring,distance);}
    @Override public boolean shouldBeSaved(){return false;}
}
