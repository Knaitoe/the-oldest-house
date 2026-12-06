package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.777, Until Evening, part 7 (docs/UNTIL_EVENING_0_4_777.md): day 19.
 *
 * At its dawn the quiet camp is gone and the poor camp is down to Lyle (LowryDeaths). Ashby's bin is the only one lit (LowryFire). The
 * staff door is shut, fast to the waiting room and open from inside (LowryStaff), with smoke at its foot on the waiting room side. Behind
 * it the break room holds a camp grill and a stockpot on the counter by the kettle, coats and shoes in a pile in the corner by the
 * lockers, and the couch made up as a bed. Nothing there is named for what it is.
 */
public final class LowryLast {
    private LowryLast(){}
    /** How often the smoke rises at the staff door's foot, and how often the room is looked at again. */
    static final int SMOKE_EVERY=10,KEEP_EVERY=20;

    /** At the dawn into day 19, after the deaths, the staff door and the bins: the break room as day 19 has it. */
    static void dawn(ServerLevel l,UntilEvening.Run r){if(r.day>=UntilEvening.LAST)keep(l,r);}
    /** Each tick of day 19 (UntilEvening's days): smoke at the shut door's foot until the doors open; the room kept as day 19 has it. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.day<UntilEvening.LAST||!r.bayDown)return;
        if(r.tick%KEEP_EVERY==11)keep(l,r);
        if(r.tick%SMOKE_EVERY==0&&r.doorsAt<0&&!in.isEmpty()){
            var at=r.base.offset(LowrySite.STAFF_DOOR);
            if(l.isLoaded(at)&&!LowryStaff.open(l,r))l.sendParticles(ParticleTypes.SMOKE,at.getX()+1.05,at.getY()+.05,at.getZ()+.5,3,.02,.02,.3,.005);
        }
    }
    /** The break room on day 19: the grill and the stockpot on the counter, the coat pile by the lockers, the couch made up. */
    static void keep(ServerLevel l,UntilEvening.Run r){
        put(l,r,LowrySite.GRILL,LowryBlock.of(LowryBlock.Kind.GRILL,Direction.SOUTH,0));
        put(l,r,LowrySite.STOCKPOT,LowryBlock.of(LowryBlock.Kind.STOCKPOT,Direction.SOUTH,0));
        put(l,r,LowrySite.COAT_PILE,LowryBlock.of(LowryBlock.Kind.COAT_PILE,Direction.EAST,0));
        for(int x=0;x<2;x++)put(l,r,LowrySite.COUCH.east(x),LowryBlock.of(LowryBlock.Kind.COUCH,Direction.NORTH,1));
    }
    private static void put(ServerLevel l,UntilEvening.Run r,BlockPos at,BlockState s){
        var c=r.base.offset(at);if(l.isLoaded(c)&&!l.getBlockState(c).equals(s))l.setBlock(c,s,Block.UPDATE_CLIENTS);
    }
}
