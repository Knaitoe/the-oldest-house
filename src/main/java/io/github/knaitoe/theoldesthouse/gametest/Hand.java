package io.github.knaitoe.theoldesthouse.gametest;

import java.util.function.Predicate;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * 0.4.851: a reader's own hand. It takes hold of what their look meets first, no farther off than a player reaches, and the click goes the way a player's does, so that whatever stands in between has it
 * instead. A case that presses the block it names says nothing about whether anybody could: the first partition of the Folded Rooms was pressed behind the reader's back, and in play
 * nobody ever got past it (docs/FAR_DOORS_0_4_851.md).
 */
final class Hand {
    private static final int GRAIN=8;
    private Hand(){}
    /** Turns the reader, from where they stand, until their look meets this block first, and says where; null if no look does that {@code how} lets pass (it is asked with the way they look). */
    static BlockHitResult aim(ServerPlayer p,BlockPos at,Predicate<Vec3> how){return aim(p,at,how,hit->true);}
    /** And with {@code where} asked of the spot on the block that it meets. */
    static BlockHitResult aim(ServerPlayer p,BlockPos at,Predicate<Vec3> how,Predicate<BlockHitResult> where){
        var l=p.serverLevel();var eye=p.getEyePosition();double reach=p.blockInteractionRange();
        for(var box:l.getBlockState(at).getShape(l,at,CollisionContext.of(p)).toAabbs())for(int i=0;i<=GRAIN;i++)for(int j=0;j<=GRAIN;j++)for(int side=0;side<6;side++){
            double u=.02+.96*i/GRAIN,v=.02+.96*j/GRAIN,w=side%2==0?.01:.99;double x=side<2?w:u,y=side<2?u:side<4?w:v,z=side<4?v:w;
            var look=new Vec3(at.getX()+box.minX+x*box.getXsize(),at.getY()+box.minY+y*box.getYsize(),at.getZ()+box.minZ+z*box.getZsize()).subtract(eye);
            if(look.lengthSqr()<1e-6||!how.test(look.normalize()))continue;
            var hit=l.clip(new ClipContext(eye,eye.add(look.normalize().scale(reach)),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
            if(hit.getType()==HitResult.Type.BLOCK&&hit.getBlockPos().equals(at)&&where.test(hit)){p.lookAt(EntityAnchorArgument.Anchor.EYES,hit.getLocation());return hit;}
        }
        return null;
    }
    /** Whether they can take hold of this block from where they stand. */
    static boolean reaches(ServerPlayer p,BlockPos at){return aim(p,at,look->true)!=null;}
    /** Their hand on this block, or the case fails. */
    static void on(GameTestHelper h,ServerPlayer p,BlockPos at,String what){on(h,p,at,look->true,what);}
    /** Their hand on this block, with a look that {@code how} lets pass, or the case fails. */
    static void on(GameTestHelper h,ServerPlayer p,BlockPos at,Predicate<Vec3> how,String what){on(h,p,at,how,hit->true,what);}
    /** Their hand on that part of this block that {@code where} lets pass, or the case fails. */
    static void on(GameTestHelper h,ServerPlayer p,BlockPos at,Predicate<Vec3> how,Predicate<BlockHitResult> where,String what){
        var hit=aim(p,at,how,where);h.assertTrue(hit!=null,what+": from where they stand no look of theirs meets it");
        p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
    }
}
