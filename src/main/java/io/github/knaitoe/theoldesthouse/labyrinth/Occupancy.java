package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Before a scene puts something solid where somebody might be: a door shutting, a carriage built, furniture lodging, a truck parked,
 * a cage put back. Anybody alive in the way (a reader, a companion, one of the scene's people) and the change waits; nobody is ever
 * moved or shut in to make room for it.
 */
public final class Occupancy {
    private Occupancy(){}
    /** Somebody alive and solid in this space. */
    public static boolean anyone(ServerLevel l,AABB box){
        return !l.getEntitiesOfClass(LivingEntity.class,box,e->e.isAlive()&&!e.isSpectator()&&!(e instanceof ArmorStand)).isEmpty();
    }
    /** Somebody in this block's cell. */
    public static boolean anyone(ServerLevel l,BlockPos at){return anyone(l,new AABB(at));}
    /** Somebody in any of these cells. */
    public static boolean anyone(ServerLevel l,Iterable<BlockPos> cells){for(var c:cells)if(anyone(l,c))return true;return false;}
    /** Whether this block, put here, would close on somebody: its collision shape against every body near it. */
    public static boolean traps(ServerLevel l,BlockPos at,BlockState s){
        var shape=s.getCollisionShape(l,at);if(shape.isEmpty())return false;
        for(var box:shape.toAabbs())if(anyone(l,box.move(at).deflate(1e-3)))return true;
        return false;
    }
    /** The block put here unless it would close on somebody; true when it was put. */
    public static boolean set(ServerLevel l,BlockPos at,BlockState s,int flags){if(traps(l,at,s))return false;l.setBlock(at,s,flags);return true;}
}
