package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.816, Seen's keepsake (EndingKeepsakes): the lead-lined mirror fragment. Held up to the eye in its keeper's own world, it throws a
 * beam of noon {@link #REACH} blocks along their look, however deep they are:
 * <ul>
 * <li>where the beam ends it is as light as day, for as long as it rests there;</li>
 * <li>crops, saplings, stems, berries and nether wart in the beam, or beside where it ends, grow as in open noon sun;</li>
 * <li>the game's own undead caught in it catch fire and scramble back away from it.</li>
 * </ul>
 * The cost is on the keeper's own side (EndingKeepsakeClient): while they look through it they cast no shadow, and anyone or any pet
 * they look at through it looks back at a point a yard to their left.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class PocketSilver {
    public static final double REACH=12,WIDTH=1.5;
    /** Every fourth tick a pulse; at each, a growing thing in the beam has one chance in {@link #GROW} to grow a stage. */
    public static final int PULSE=4,GROW=3,BURN=5,LIGHT_TICKS=10;
    private static final Map<GlobalPos,Long> LIGHTS=new HashMap<>();
    private PocketSilver(){}

    /** The glass: held up like a spyglass for as long as the use is held. */
    public static final class Glass extends Item {
        public Glass(Properties p){super(p);}
        @Override public int getUseDuration(ItemStack s,LivingEntity e){return 72000;}
        @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.SPYGLASS;}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){p.startUsingItem(hand);return InteractionResultHolder.consume(p.getItemInHand(hand));}
        @Override public void onUseTick(Level level,LivingEntity e,ItemStack s,int left){
            if(e instanceof ServerPlayer p&&(getUseDuration(s,e)-left)%PULSE==0&&EndingKeepsakes.mine(s,p,EndingKeepsakes.Kind.SILVER))beam(p);
        }
    }
    /** Whether this player is looking through their own fragment now; read on either side. */
    public static boolean peering(Player p){return p.isUsingItem()&&EndingKeepsakes.mine(p.getUseItem(),p,EndingKeepsakes.Kind.SILVER);}

    /** One pulse of the beam from the keeper's eye. Nothing in the House, nor in a neighbour's world. */
    public static void beam(ServerPlayer p){
        if(!HouseDimensions.ownWorld(p.level()))return;ServerLevel level=p.serverLevel();
        Vec3 eye=p.getEyePosition(),look=p.getViewVector(1),end=eye.add(look.scale(REACH));
        var hit=level.clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        Vec3 stop=hit.getType()==HitResult.Type.MISS?end:hit.getLocation();double length=stop.distanceTo(eye);
        // Light where it rests: the first open cell back along it from what it hits (a crop or a flower stands in the cell itself).
        // 0.4.826: a light somebody else has hung is not open to it: it was taken for the beam's own, and put out after it.
        for(double back=.3;back<=2.5&&back<length;back+=.5){BlockPos lit=BlockPos.containing(stop.subtract(look.scale(back)));var there=level.getBlockState(lit);
            if(there.isAir())level.setBlock(lit,Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,15),3);else if(!lit(level,lit))continue;
            if(level.getBlockState(lit).is(Blocks.LIGHT)){LIGHTS.put(GlobalPos.of(level.dimension(),lit.immutable()),level.getGameTime()+LIGHT_TICKS);break;}}
        // Growing things along it and about where it ends.
        var seen=new HashSet<BlockPos>();
        for(double d=.5;d<=length+.5;d+=.5){BlockPos at=BlockPos.containing(eye.add(look.scale(Math.min(d,length+.2))));seen.add(at);seen.add(at.below());}
        BlockPos rest=BlockPos.containing(stop);for(BlockPos at:BlockPos.betweenClosed(rest.offset(-1,-1,-1),rest.offset(1,1,1)))seen.add(at.immutable());
        for(BlockPos at:seen)if(p.getRandom().nextInt(GROW)==0)grow(level,at);
        // The undead in it.
        var box=new AABB(eye,stop).inflate(WIDTH);
        for(Mob mob:level.getEntitiesOfClass(Mob.class,box,m->m.isAlive()&&m.getType().is(EntityTypeTags.UNDEAD)&&vanilla(m))){
            Vec3 c=mob.getBoundingBox().getCenter();double along=c.subtract(eye).dot(look);if(along<0||along>length+1)continue;
            if(c.distanceTo(eye.add(look.scale(along)))>WIDTH+mob.getBbWidth()/2)continue;
            mob.igniteForSeconds(BURN);mob.setTarget(null);
            Vec3 away=new Vec3(c.x-p.getX(),0,c.z-p.getZ());if(away.lengthSqr()<1e-4)away=new Vec3(look.x,0,look.z);away=away.normalize();
            mob.setDeltaMovement(mob.getDeltaMovement().add(away.x*.35,.1,away.z*.35));mob.hurtMarked=true;
            if(mob instanceof PathfinderMob runner)runner.getNavigation().moveTo(c.x+away.x*8,c.y,c.z+away.z*8,1.4);
        }
    }
    /** As a random tick in open noon would: crops and stems a stage, saplings toward a tree, and the rest by their own tick. */
    static void grow(ServerLevel level,BlockPos at){
        BlockState s=level.getBlockState(at);Block b=s.getBlock();
        if(b instanceof CropBlock crop){if(!crop.isMaxAge(s))level.setBlock(at,crop.getStateForAge(crop.getAge(s)+1),2);}
        else if(b instanceof SaplingBlock sapling)sapling.advanceTree(level,at,s,level.random);
        else if(b instanceof StemBlock||b instanceof NetherWartBlock||b instanceof SweetBerryBushBlock||b instanceof CocoaBlock||b instanceof BambooSaplingBlock||b instanceof SugarCaneBlock||b instanceof CactusBlock)
            s.randomTick(level,at,level.random);
        else if(b instanceof BonemealableBlock&&s.is(net.minecraft.tags.BlockTags.SAPLINGS))s.randomTick(level,at,level.random);
    }
    static boolean vanilla(Mob m){return BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getNamespace().equals("minecraft");}

    /** The light goes when the beam has left it; in ground that has been let go of, when that is loaded again, or as the world is closed. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!LIGHTS.isEmpty())out(e.getServer(),false);}
    @SubscribeEvent public static void stopping(ServerStoppingEvent e){out(e.getServer(),true);}
    static void out(MinecraftServer server,boolean all){
        for(var it=LIGHTS.entrySet().iterator();it.hasNext();){var en=it.next();ServerLevel level=server.getLevel(en.getKey().dimension());
            if(level==null){it.remove();continue;}if(!all&&level.getGameTime()<en.getValue())continue;
            BlockPos at=en.getKey().pos();if(!all&&!Chunks.here(level,at))continue;
            if(level.getBlockState(at).is(Blocks.LIGHT))level.setBlock(at,Blocks.AIR.defaultBlockState(),3);it.remove();}
    }
    public static boolean lit(ServerLevel level,BlockPos at){return LIGHTS.containsKey(GlobalPos.of(level.dimension(),at));}
}
