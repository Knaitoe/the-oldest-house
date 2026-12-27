package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** 0.4.841: how the people of the stories get up from a seat, go round one, and sit down in one: the walking they all share (labyrinth.SceneFootpaths). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class SceneFootpathsTests {
    private SceneFootpathsTests(){}
    private static NativeTestChunks held;
    private static void close(){if(held!=null){held.close();held=null;}}
    @AfterBatch(batch="footpaths_up") public static void upDone(ServerLevel l){close();}
    @AfterBatch(batch="footpaths_round") public static void roundDone(ServerLevel l){close();}
    @AfterBatch(batch="footpaths_down") public static void downDone(ServerLevel l){close();}
    @AfterBatch(batch="footpaths_edge") public static void edgeDone(ServerLevel l){close();}

    /** A floor nine blocks square with walls round it, and a body of the stories' own on it. */
    private static final class Floor {
        final ServerLevel l;final BlockPos middle;final LiteraryActor body;
        Floor(GameTestHelper h,int n){
            l=h.getLevel();middle=h.absolutePos(BlockPos.ZERO).offset(2600+n*40,30,200);held=new NativeTestChunks();held.hold(l,new AABB(middle).inflate(8));
            body=LiteraryRegistry.ACTOR.get().create(l);bare();
        }
        void bare(){for(var at:BlockPos.betweenClosed(middle.offset(-5,-1,-5),middle.offset(5,3,5))){var r=at.subtract(middle);l.setBlock(at,(r.getY()<0||Math.max(Math.abs(r.getX()),Math.abs(r.getZ()))==5?Blocks.SMOOTH_STONE:Blocks.AIR).defaultBlockState(),18);}}
        void carpets(){for(var at:BlockPos.betweenClosed(middle.offset(-4,0,-4),middle.offset(4,0,4)))l.setBlock(at,Blocks.GRAY_CARPET.defaultBlockState(),18);}
        Vec3 at(double x,double z){return Vec3.atBottomCenterOf(middle).add(x,0,z);}
        void stand(Vec3 at,float yaw){body.moveTo(at.x,at.y,at.z,yaw,0);body.setYBodyRot(yaw);body.setYHeadRot(yaw);body.setDeltaMovement(Vec3.ZERO);}
        /** Walks there. How high over the floor the body came, what of the furniture beside its own seat it went through, and whether it arrived. */
        String walk(Vec3 to,BlockPos seat){
            double rose=0;var through=new TreeSet<String>();
            for(int step=0;step<160;step++){
                boolean there=SceneFootpaths.walk(body,to,.12);rose=Math.max(rose,body.getY()-middle.getY());
                for(var shape:l.getBlockCollisions(body,body.getBoundingBox().deflate(.02))){var cell=BlockPos.containing(shape.bounds().getCenter());if(!cell.equals(seat)&&shape.max(Direction.Axis.Y)>cell.getY()+.1)through.add(name(l.getBlockState(cell)));}
                if(there)return rose>.1||!through.isEmpty()?String.format(Locale.ROOT,"rose %.2f",rose)+(through.isEmpty()?"":" and went through "+through):null;
            }
            return "did not come there, "+body.position().subtract(Vec3.atBottomCenterOf(middle))+String.format(Locale.ROOT,", rose %.2f",rose);
        }
    }
    private static String name(BlockState s){var out=new StringBuilder(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath());for(var p:s.getProperties())if(p.getName().equals("kind")||p.getName().equals("part"))out.append(' ').append(s.getValue(p));return out.toString();}
    private static DirectionProperty facing(BlockState s){for(var p:s.getProperties())if(p instanceof DirectionProperty d&&d.getName().equals("facing"))return d;return null;}

    /** One of each kind of seat the stories' people can be put in, as the House's own blocks have them, facing north. */
    private static List<BlockState> seats(Floor f){
        var out=new TreeMap<String,BlockState>();f.stand(f.at(0,0),0);
        for(var block:BuiltInRegistries.BLOCK){
            if(!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(TheOldestHouse.MOD_ID))continue;
            for(var s:block.getStateDefinition().getPossibleStates()){
                var way=facing(s);if(way==null||s.getValue(way)!=Direction.NORTH||s.getCollisionShape(f.l,f.middle).isEmpty())continue;
                f.l.setBlock(f.middle,s,18);var seat=ActorSeat.of(f.body);if(seat!=null&&seat.facing()==Direction.NORTH)out.putIfAbsent(name(s)+" "+seat.seatHeight(),s);
            }
        }
        f.bare();return List.copyOf(out.values());
    }

    /**
     * Alex rose from the sofa in the flat, up onto its back, and glided off it in the pose of somebody sitting. Whoever is sitting is inside the
     * seat's own shape, and was moved straight toward where they were going, up over whatever of it stood in the way. They get up by the
     * front, or beside it where a table stands close before it, and never higher than the floor.
     */
    @GameTest(template="empty",batch="footpaths_up",timeoutTicks=2400)
    public static void whoeverGetsUpGoesRoundTheirSeatAndNotOverIt(GameTestHelper h){
        var f=new Floor(h,0);var faults=new TreeMap<String,List<String>>();int[] walks={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(held.ready(),"the floor is there")).thenExecute(()->{
            var seats=seats(f);h.assertTrue(seats.size()>=20,"the seats the stories use are found: "+seats.stream().map(SceneFootpathsTests::name).toList());
            var table=HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FORMICA_TABLE,Direction.NORTH);
            for(var north:seats)for(var way:Direction.Plane.HORIZONTAL)for(int around=0;around<4;around++){
                // Alone; with a table close before it; with a table before it and another of its kind on either side; alone among carpets.
                var s=north.setValue(facing(north),way);f.bare();if(around==3)f.carpets();f.l.setBlock(f.middle,s,18);
                if(around>0&&around<3)f.l.setBlock(f.middle.relative(way),table,18);if(around==2)for(var side:List.of(way.getClockWise(),way.getCounterClockWise()))f.l.setBlock(f.middle.relative(side),s,18);
                for(var toward:Direction.Plane.HORIZONTAL){
                    f.stand(f.at(0,0),way.toYRot());h.assertTrue(ActorSeat.of(f.body)!=null,"somebody sits in "+name(s));walks[0]++;
                    var fault=f.walk(f.at(toward.getStepX()*3,toward.getStepZ()*3),f.middle);
                    if(fault!=null)faults.computeIfAbsent(name(s),k->new ArrayList<>()).add((around==0?"":around==1?"at a table, ":around==2?"in a row, ":"among carpets, ")+"facing "+way+" to the "+toward+": "+fault);
                }
            }
            int all=faults.values().stream().mapToInt(List::size).sum();var said=new ArrayList<String>();faults.forEach((k,v)->said.add(k+" "+v.size()+" times, "+v.get(0)));
            h.assertTrue(faults.isEmpty(),all+" of "+walks[0]+" times somebody got up over furniture: "+String.join("; ",said));
        }).thenSucceed();
    }

    /** A row of chairs stands across the room: whoever goes to the other side goes round its end, and does not climb over the seats. */
    @GameTest(template="empty",batch="footpaths_round",timeoutTicks=2400)
    public static void nobodyClimbsOverARowOfSeats(GameTestHelper h){
        var f=new Floor(h,1);var faults=new ArrayList<String>();
        h.startSequence().thenWaitUntil(()->h.assertTrue(held.ready(),"the floor is there")).thenExecute(()->{
            for(var s:seats(f)){
                f.bare();for(int x=-4;x<=2;x++)f.l.setBlock(f.middle.offset(x,0,0),s,18);
                f.stand(f.at(-1,2),180);var fault=f.walk(f.at(-1,-2),null);if(fault!=null)faults.add(name(s)+": "+fault);
            }
            h.assertTrue(faults.isEmpty(),faults.size()+" kinds of seat are walked over: "+String.join("; ",faults));
        }).thenSucceed();
    }

    /**
     * June, led by the hand, had been left standing by the window seat at the Pells': the way she followed went over its edge, where nobody can
     * stand without climbing on it, and she waited half a block short of that for good. Whoever is sent to the edge of a seat stops beside it, on
     * the floor, and has arrived.
     */
    @GameTest(template="empty",batch="footpaths_edge",timeoutTicks=2400)
    public static void whoeverIsSentToTheEdgeOfASeatStopsBesideIt(GameTestHelper h){
        var f=new Floor(h,3);var faults=new TreeMap<String,List<String>>();int[] walks={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(held.ready(),"the floor is there")).thenExecute(()->{
            for(var s:seats(f)){
                f.bare();f.l.setBlock(f.middle,s,18);double top=s.getCollisionShape(f.l,f.middle).max(Direction.Axis.Y);
                for(var side:Direction.Plane.HORIZONTAL)for(var from:Direction.Plane.HORIZONTAL)for(int way=0;way<(top<=.6?3:1);way++){
                    // To its edge; to its edge as somebody up on it stands there; and to the middle of it, up on it.
                    double out=way<2?.65:0;f.stand(f.at(from.getStepX()*3,from.getStepZ()*3),0);walks[0]++;var goal=f.at(side.getStepX()*out,side.getStepZ()*out).add(0,way>0?top:0,0);
                    var fault=f.walk(goal,null);double off=Math.hypot(f.body.getX()-goal.x,f.body.getZ()-goal.z);if(fault==null&&off>(way<2?.6:1))fault=String.format(Locale.ROOT,"stops %.2f from it",off);
                    if(fault!=null)faults.computeIfAbsent(name(s),k->new ArrayList<>()).add((way<2?"to its "+side+" side":"to the middle")+" from the "+from+(way>0?", as if up on it":"")+": "+fault);
                }
            }
            int all=faults.values().stream().mapToInt(List::size).sum();var said=new ArrayList<String>();faults.forEach((k,v)->said.add(k+" "+v.size()+" times, "+v.get(0)));
            h.assertTrue(faults.isEmpty(),all+" of "+walks[0]+" times nobody arrived at a seat's edge: "+String.join("; ",said));
        }).thenSucceed();
    }

    /** Whoever is sent to a seat goes round to its front and sits down in it. They had stood on its back, or before it for good. */
    @GameTest(template="empty",batch="footpaths_down",timeoutTicks=2400)
    public static void whoeverIsSentToASeatSitsDownInIt(GameTestHelper h){
        var f=new Floor(h,2);var faults=new TreeMap<String,List<String>>();int[] walks={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(held.ready(),"the floor is there")).thenExecute(()->{
            for(var s:seats(f))for(boolean carpets:new boolean[]{false,true}){
                f.bare();if(carpets)f.carpets();f.l.setBlock(f.middle,s,18);
                for(var from:Direction.Plane.HORIZONTAL){
                    f.stand(f.at(from.getStepX()*3+.4,from.getStepZ()*3).add(0,carpets?.0625:0,0),0);walks[0]++;
                    var fault=f.walk(f.at(0,0),f.middle);if(fault==null&&ActorSeat.of(f.body)==null)fault="stands in it";
                    if(fault!=null)faults.computeIfAbsent(name(s),k->new ArrayList<>()).add((carpets?"among carpets, ":"")+"from the "+from+": "+fault);
                }
            }
            int all=faults.values().stream().mapToInt(List::size).sum();var said=new ArrayList<String>();faults.forEach((k,v)->said.add(k+" "+v.size()+" times, "+v.get(0)));
            h.assertTrue(faults.isEmpty(),all+" of "+walks[0]+" times nobody sat down: "+String.join("; ",said));
        }).thenSucceed();
    }
}
