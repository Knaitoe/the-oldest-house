package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.OnFoot;
import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.854: every spot somebody can quit at in a place that is one set for everybody. Whoever quits comes back to where they stood, among the blocks as they are by then, and by then it may stand as a friend's visit has it.
 * The spots of all the states of a place are listed first; then somebody is put on each of them in every state, as if they had come back in that moment, and the place looks at them once. Nobody may be left where no way
 * leads home, nobody moved who has one, and whoever is moved stands on the near side.
 */
final class WhereTheyQuit {
    /** A state the place can stand in: its name, what brings it about, and whether it has come about. */
    record State(String name,Runnable make,BooleanSupplier stands){}
    /** Where in a cell they stand: in its middle, or as near to a side of it as they get. */
    private static final double[] IN={0,-.49,.49};
    private final GameTestHelper h;private final ServerPlayer p;private final BlockPos b;private final double high;
    private final Map<Vec3,String> spots=new LinkedHashMap<>();private final Map<String,List<String>> wrong=new TreeMap<>();

    /** {@code high}: how high a body is there; .6 where one crawls. */
    WhereTheyQuit(GameTestHelper h,ServerPlayer p,BlockPos b,double high){this.h=h;this.p=p;this.b=b;this.high=high;}

    /** The floors of the cells somebody gets to on foot. */
    static List<Vec3> floors(OnFoot way){return way.reached().stream().map(s->new Vec3(s.x()+.5,s.y(),s.z()+.5)).toList();}
    /** The cells of those one gets home from again. */
    static Set<BlockPos> ways(OnFoot way){var out=new HashSet<BlockPos>();for(var s:way.thereAndBack())out.add(cell(new Vec3(s.x()+.5,s.y(),s.z()+.5)));return out;}
    static BlockPos cell(Vec3 at){return BlockPos.containing(at.x,at.y+.2,at.z);}

    /**
     * @param floors where one can stand as the place is now, each in the middle of its cell
     * @param ways the cells one gets home from as it is now
     * @param near where whoever is moved is set down
     * @param chosen the spots, from the place's own corner, that it may move somebody from although they have a way home
     * @param look the place's own tick, seeing them for the first time
     */
    GameTestSequence everywhere(GameTestSequence seq,List<State> states,Supplier<List<Vec3>> floors,Supplier<Set<BlockPos>> ways,Vec3 near,Predicate<Vec3> chosen,Runnable look){
        p.setInvulnerable(true);
        for(var s:states)seq=at(seq,s,()->{for(var mid:floors.get())for(double x:IN)for(double z:IN){var at=mid.add(x,0,z);if(!spots.containsKey(at)&&fits(at))spots.put(at,s.name);}});
        for(var s:states)seq=at(seq,s,()->{
            var home=ways.get();
            for(var e:spots.entrySet()){
                var at=e.getKey();p.moveTo(at.x,at.y,at.z);p.setDeltaMovement(Vec3.ZERO);look.run();NativeTestPlayers.packets(p);
                boolean moved=p.position().distanceToSqr(at)>1e-6,free=home.contains(cell(at));
                boolean far=moved&&p.position().distanceToSqr(near)>1e-6;String to=far?" to "+rel(p.position()):"";
                String what=far?"moved to somewhere else":moved?free&&!chosen.test(at.subtract(Vec3.atLowerCornerOf(b)))?"moved, with a way home":null:free||walksTo(at,home)?null:"left there, with no way home";
                if(what!=null)wrong.computeIfAbsent("quit in "+e.getValue()+", back in "+s.name+", "+what,k->new ArrayList<>()).add(rel(at)+to);
            }
        });
        return seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),"wherever somebody quits there is a way home for them when they come back ("+spots.size()+" spots): "+said()));
    }
    private GameTestSequence at(GameTestSequence seq,State s,Runnable then){
        // In a tick in which nothing walks in any of the places.
        return seq.thenExecute(s.make).thenWaitUntil(()->h.assertTrue(s.stands.getAsBoolean()&&p.server.getTickCount()%4==2,"it stands: "+s.name)).thenExecute(then);
    }
    private boolean fits(Vec3 at){return p.serverLevel().noCollision(null,new AABB(at.x-.3,at.y,at.z-.3,at.x+.3,at.y+high,at.z+.3).deflate(1e-3));}
    /** Whoever stands in something they were set into can step out of it, which the cells do not tell: with the keys held one way, and the jump. */
    private boolean walksTo(Vec3 at,Set<BlockPos> home){
        try{
            for(int yaw=0;yaw<360;yaw+=45){
                p.moveTo(at.x,at.y,at.z);p.setDeltaMovement(Vec3.ZERO);
                for(int i=0;i<50;i++){Leap.keys(p,yaw,true,true);if(p.onGround()&&home.contains(cell(p.position()))&&p.serverLevel().noCollision(p))return true;}
            }
            return false;
        }finally{p.setNoGravity(true);p.zza=0;p.setJumping(false);p.resetFallDistance();}
    }
    private String rel(Vec3 at){return String.format(Locale.ROOT,"(%.2f %.2f %.2f)",at.x-b.getX(),at.y-b.getY(),at.z-b.getZ());}
    private String said(){var out=new ArrayList<String>();wrong.forEach((k,v)->out.add(k+": "+v.size()+" "+String.join(" ",v.subList(0,Math.min(3,v.size())))));return out.size()+" kinds, "+String.join("; ",out.subList(0,Math.min(40,out.size())));}
}
