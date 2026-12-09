package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.811 (the owner: "Furniture in moving day should be able to be physically dragged through the house. A second or third player
 * should be able to help the first player. I'm not sure why it shrinks like this in the truck."): a piece of the tenant's furniture
 * while someone has hold of it, out in the world at its own size. It is pulled along the floor ahead of whoever lifted it, turning as
 * they turn, catching on walls and door frames, and going up and down the stair a tread at a time; when others take hold of it too it
 * travels between them all. Anyone else in the flat takes hold of it, or lets go, by using it; its carrier sets it down by using it in
 * the van, or where it stood. It is never saved: a flat that empties puts it back where it stood (VacantPossession).
 */
public class VacantPiece extends Entity {
    private static final EntityDataAccessor<Byte> KIND=SynchedEntityData.defineId(VacantPiece.class,EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> FACING=SynchedEntityData.defineId(VacantPiece.class,EntityDataSerializers.BYTE);
    /** How far ahead of its carrier it is held, how fast it can be pulled, and how far it can fall behind before it comes free. */
    public static final double AHEAD=1.35,AHEAD_LONG=1.9,PULL=.42,SNAG=4.5;
    @Nullable UUID carrier;@Nullable BlockPos base;float turn;int stuck;
    /** Where its carrier has walked lately: caught on a corner, it is pulled along the way they went. */
    private final java.util.ArrayDeque<Vec3> trail=new java.util.ArrayDeque<>();
    /** How long it may be caught before it comes free, and how many of its carrier's steps it remembers. */
    public static final int FREE=30,STEPS=48;
    public VacantPiece(EntityType<? extends VacantPiece> type,Level level){super(type,level);}

    /** A piece just lifted, where it stood, held by the one who lifted it. */
    public static VacantPiece lift(ServerLevel l,BlockPos b,VacantSite.Piece piece,ServerPlayer by){
        var e=new VacantPiece(VacantRegistry.PIECE_ENTITY.get(),l);
        e.entityData.set(KIND,(byte)piece.kind().ordinal());e.entityData.set(FACING,(byte)piece.facing().get2DDataValue());
        var at=Vec3.atBottomCenterOf(b.offset(piece.at()));
        if(piece.kind()==VacantBlock.Kind.BED){var n=piece.facing().getNormal();at=at.add(n.getX()*.5,0,n.getZ()*.5);}
        float yaw=piece.facing().toYRot();
        e.moveTo(at.x,at.y,at.z,yaw,0);e.carrier=by.getUUID();e.base=b.immutable();e.turn=Mth.wrapDegrees(yaw-by.getYRot());
        l.addFreshEntity(e);
        return e;
    }
    /** Takes the piece a carrier had hold of out of the world: it has gone into the van, back where it stood, or back to the flat. */
    public static void gone(ServerLevel l,BlockPos b,VacantBlock.Kind kind){
        for(var e:l.getEntitiesOfClass(VacantPiece.class,new AABB(b.offset(-8,-9,-20)).minmax(new AABB(b.offset(20,10,2))),e->e.kind()==kind&&b.equals(e.base)))e.discard();
    }
    @Nullable public static VacantPiece of(ServerLevel l,BlockPos b,VacantBlock.Kind kind){
        for(var e:l.getEntitiesOfClass(VacantPiece.class,new AABB(b.offset(-8,-9,-20)).minmax(new AABB(b.offset(20,10,2))),e->e.kind()==kind&&b.equals(e.base)))return e;
        return null;
    }

    public VacantBlock.Kind kind(){return VacantBlock.Kind.values()[Mth.clamp(entityData.get(KIND),0,VacantBlock.Kind.values().length-1)];}
    public Direction facing(){return Direction.from2DDataValue(entityData.get(FACING));}
    @Nullable public UUID carrier(){return carrier;}
    @Nullable public BlockPos base(){return base;}
    public VacantSite.Piece piece(){return VacantSite.piece(kind());}
    /** Where it is, in the flat's own frame. */
    public BlockPos cell(){return base==null?blockPosition():BlockPos.containing(getX()-base.getX(),getY()+.1-base.getY(),getZ()-base.getZ());}

    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(KIND,(byte)0);b.define(FACING,(byte)0);}
    @Override public float maxUpStep(){return 1.05F;}

    @Override public void tick(){
        super.tick();
        if(level().isClientSide)return;
        var l=(ServerLevel)level();
        var flat=base==null?null:VacantPossession.flat(base);
        if(flat==null||carrier==null||!carrier.equals(flat.carried.get(kind()))){discard();return;}
        if(!(l.getPlayerByUUID(carrier) instanceof ServerPlayer c)){discard();return;}
        // Ahead of its carrier, or between everyone who has hold of it.
        var hold=hold(c,kind());
        var helpers=VacantPossession.helpers(base,carrier);
        if(!helpers.isEmpty()){
            double x=hold.x,z=hold.z;int n=1;
            for(var id:helpers)if(l.getPlayerByUUID(id) instanceof ServerPlayer h){var w=h.position();x+=w.x;z+=w.z;n++;}
            hold=new Vec3((hold.x+x/n)/2,hold.y,(hold.z+z/n)/2);
        }
        if(trail.isEmpty()||trail.peekLast().distanceToSqr(c.position())>.09){trail.addLast(c.position());if(trail.size()>STEPS)trail.removeFirst();}
        // Forget breadcrumbs behind a piece that has already reached its carrier; otherwise an old corner can pull it backward.
        if(stuck<4&&position().distanceToSqr(c.position())<6){while(trail.size()>1)trail.removeFirst();}
        // Caught: along the carrier's own steps, the oldest first, each dropped as it is reached.
        if(stuck>=4){
            while(!trail.isEmpty()&&horizontal(trail.peekFirst())<.36)trail.removeFirst();
            if(!trail.isEmpty())hold=trail.peekFirst();
        }
        var to=new Vec3(hold.x-getX(),0,hold.z-getZ());double len=to.length();
        if(len>PULL)to=to.scale(PULL/len);
        double fall=onGround()?-.04:Math.max(-.6,getDeltaMovement().y-.08);
        var was=position();
        move(MoverType.SELF,new Vec3(to.x,fall,to.z));
        setDeltaMovement(getX()-was.x,onGround()?0:fall,getZ()-was.z);
        double moved=Math.hypot(getX()-was.x,getZ()-was.z),wanted=Math.min(len,PULL);
        if(wanted>.1&&moved<wanted*.25)stuck++;else if(position().distanceToSqr(c.position())<6)stuck=0;
        // Never teleport across a wall. Discard stale waypoints, then let normal collision-aware movement retry.
        if(stuck>=FREE){
            // Look for an actually reachable recent point. Never teleport to it.
            while(trail.size()>1&&!clearToward(l,trail.peekFirst()))trail.removeFirst();
            if(!trail.isEmpty()&&horizontal(trail.peekFirst())<.16)trail.removeFirst();
            stuck=4;
        }
        float want=c.getYRot()+turn,yaw=getYRot();
        setYRot(yaw+Mth.clamp(Mth.wrapDegrees(want-yaw),-12,12));
    }
    private boolean clearToward(ServerLevel l,Vec3 at){
        var diff=at.subtract(position()).multiply(1,0,1);double len=diff.length();
        if(len<.01)return true;
        for(double n=.15;n<len;n+=.15)if(!l.noCollision(this,getBoundingBox().move(diff.scale(n/len))))return false;
        return l.noCollision(this,getBoundingBox().move(diff));
    }
    private double horizontal(Vec3 at){double dx=at.x-getX(),dz=at.z-getZ();return dx*dx+dz*dz;}
    /** The point ahead of the carrier, at their feet, where what they have hold of is pulled towards. */
    static Vec3 hold(Player c,VacantBlock.Kind kind){
        float yaw=c.getYRot()*Mth.DEG_TO_RAD;double d=kind==VacantBlock.Kind.BED||kind==VacantBlock.Kind.RUG?AHEAD_LONG:AHEAD;
        return c.position().add(-Mth.sin(yaw)*d,0,Mth.cos(yaw)*d);
    }

    @Override public InteractionResult interact(Player p,InteractionHand hand){
        if(hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
        if(level().isClientSide)return InteractionResult.SUCCESS;
        return p instanceof ServerPlayer sp&&VacantPossession.used(sp,this)?InteractionResult.CONSUME:InteractionResult.PASS;
    }
    @Override public boolean hurt(DamageSource source,float amount){return false;}
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean shouldBeSaved(){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag t){}
    @Override protected void addAdditionalSaveData(CompoundTag t){}
}
