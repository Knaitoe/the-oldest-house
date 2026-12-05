package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.770, Until Evening, part 1 (docs/UNTIL_EVENING_0_4_770.md, from docs/UNTIL_EVENING_PROPOSAL.md): Lowry Transfer built whole and
 * empty, the night coach ride in with its stop at the kiosk, and the step down at the bay. Not dealt in this part.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningTests {
    private UntilEveningTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);UntilEvening.clearAll();return active;}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()-49,b.getY()-5,b.getZ()-201,b.getX()+25,b.getY()+18,b.getZ()+2);}
    private static void close(){if(active!=null){active.close();active=null;}UntilEvening.clearAll();}
    @AfterBatch(batch="until_evening") public static void done(ServerLevel l){close();}

    /** The place is in the House's lists: its id and slot, outside, a story place, kept by copy for one to six, at midnight, and not dealt. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=8000)
    public static void placeIsWiredAndNotDealt(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("until_evening")==P,"the id names the place");
        h.assertTrue(P.slot()==261,"slot 261");
        h.assertTrue(LiteraryRooms.outside(P),"outside");
        h.assertTrue(LiteraryRooms.isLiterary(P),"a story place");
        h.assertTrue(SceneInstances.copyable(P),"kept by copy");
        h.assertTrue(UntilEvening.MIN_PARTY==1&&UntilEvening.MAX_PARTY==6&&SceneInstances.party(P)==6,"a party of one to six");
        h.assertFalse(UntilEvening.dealable(f.data(),UUID.randomUUID()),"not dealt in part 1");
        var b=f.base(P);
        h.assertTrue(SceneClock.time(SceneClock.at(f.origin,b,NovelRooms.dimension(P)),0,6000)==18000,"midnight");
        close();h.succeed();
    }

    /** A reader sent in stands inside the place, on something solid. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=8000)
    public static void aReaderArrivesInsideThePlace(GameTestHelper h){
        var f=fixture(h);var l=f.level(P);
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{
                var p=f.player("rider",P);var b=f.base(P);
                h.assertTrue(IndianLakeRooms.bounds(b,P).contains(p.position()),"inside the place");
                h.assertTrue(p.getY()>=b.getY(),"at the floor or above");
                h.assertFalse(l.getBlockState(b.offset(0,-1,-3)).isAir(),"something solid underfoot");
                h.assertTrue(UntilEvening.running(b),"the place is running once a reader is in");
                h.assertTrue(UntilEvening.places(b).contains(p.getUUID()),"the copy keeps the reader's place");
            })
            .thenIdle(40)
            .thenExecute(()->{var p=f.players.get(0);h.assertTrue(LiteraryVignettes.current(p)==P&&UntilEvening.running(f.base(P)),"two seconds on, the reader is still in and the place still running");})
            .thenSucceed();
    }

    /** How many stages each fitting has, its light, and which have no collision (in the stages given, or in all). */
    private static final Map<LowryBlock.Kind,Integer> STAGES=new EnumMap<>(LowryBlock.Kind.class);
    static{
        for(var k:LowryBlock.Kind.values())STAGES.put(k,1);
        for(var k:List.of(LowryBlock.Kind.FRONT_DOOR,LowryBlock.Kind.FRONT_DOOR_TOP,LowryBlock.Kind.PHONE,LowryBlock.Kind.BIN,LowryBlock.Kind.BAY_DOOR,LowryBlock.Kind.FRONT_LEAF,LowryBlock.Kind.FRONT_LEAF_TOP))STAGES.put(k,2);
        for(var k:List.of(LowryBlock.Kind.MACHINE,LowryBlock.Kind.MACHINE_TOP))STAGES.put(k,3);
        for(var k:List.of(LowryBlock.Kind.BOARD_DAY_A,LowryBlock.Kind.BOARD_DAY_B))STAGES.put(k,4);
    }
    private static int light(LowryBlock.Kind k){return switch(k){case ROOF_LIGHT->9;case CEILING_LIGHT->13;case KIOSK_SIGN->15;case CLOCK->4;case MACHINE,MACHINE_TOP->7;default->0;};}
    private static boolean passable(LowryBlock.Kind k,int stage){return switch(k){
        case ROOF_LIGHT,CLOCK,PHONE,BELL,CEILING_LIGHT,ROUTE_MAP,KIOSK_SIGN,SNOW_POLE->true;
        case FRONT_DOOR,FRONT_DOOR_TOP,FRONT_LEAF,FRONT_LEAF_TOP->stage==1;
        case BAY_DOOR->stage==0;
        default->false;};}

    /** Every fitting, in every stage it has, places, is drawn, gives its light, and stops a body or not as it should; the things carried are drawn too. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=200)
    public static void everyFittingHasItsShapeAndLight(GameTestHelper h){
        var at=new BlockPos(1,2,1);
        for(var k:LowryBlock.Kind.values()){
            h.assertTrue(LowryBlock.stages(k)==STAGES.get(k),k+" has "+STAGES.get(k)+" stages, not "+LowryBlock.stages(k));
            for(int stage=0;stage<STAGES.get(k);stage++){
                var s=LowryBlock.of(k,Direction.NORTH,stage);
                h.setBlock(at,s);var placed=h.getBlockState(at);
                h.assertTrue(LowryBlock.is(placed,k)&&LowryBlock.stage(placed)==stage,k+" "+stage+" places");
                var name=k.getSerializedName()+"_"+stage;
                h.assertTrue(TheOldestHouse.class.getResource("/assets/the_oldest_house/models/block/lowry/"+name+".json")!=null,name+" is drawn");
                h.assertTrue(placed.getLightEmission()==light(k),name+" gives light "+light(k)+", not "+placed.getLightEmission());
                h.assertTrue(placed.getCollisionShape(h.getLevel(),h.absolutePos(at)).isEmpty()==passable(k,stage),name+(passable(k,stage)?" lets a body through":" stops a body"));
            }
        }
        for(var item:List.of(LowryRegistry.TICKET,LowryRegistry.QUARTER,LowryRegistry.RECEIPT,LowryRegistry.COFFEE,LowryRegistry.CANDY)){
            var id=BuiltInRegistries.ITEM.getKey(item.get()).getPath();
            h.assertTrue(TheOldestHouse.class.getResource("/assets/the_oldest_house/models/item/"+id+".json")!=null,id+" is drawn");
        }
        h.succeed();
    }

    private static final BlockPos[] EXTERIORS={new BlockPos(-14,0,-133),new BlockPos(-5,0,-133),new BlockPos(13,0,-133)};
    /** Lowry built and resident, then the checks. */
    private static void built(GameTestHelper h,java.util.function.BiConsumer<LiteraryTests.Fixture,ServerLevel> check){
        var f=fixture(h);var l=f.level(P);
        h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->check.accept(f,l)).thenSucceed();
    }
    private static boolean solid(ServerLevel l,BlockPos at){return !l.getBlockState(at).getCollisionShape(l,at).isEmpty();}

    /** In each of the three still coaches: the aisle clear two high, forty-eight seats facing the front, the front door shut, and no gap in the shell. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=8000)
    public static void theCoachIsWalkableAndShut(GameTestHelper h){
        built(h,(f,l)->{
            var b=f.base(P);
            for(var c:new BlockPos[]{LowrySite.R,LowrySite.K,LowrySite.B}){
                var o=b.offset(c);
                for(int z=0;z>=-14;z--)for(int y=0;y<=1;y++)h.assertFalse(solid(l,o.offset(0,y,z)),c+": the aisle is clear at z "+z+", y "+y);
                int seats=0;
                for(int x=-2;x<=2;x++)for(int z=-15;z<=0;z++){var s=l.getBlockState(o.offset(x,0,z));if(LowryBlock.is(s,LowryBlock.Kind.SEAT)&&s.getValue(LowryBlock.FACING)==Direction.NORTH)seats++;}
                h.assertTrue(seats==48,c+": forty-eight seats facing the front, not "+seats);
                h.assertTrue(LowryBlock.is(l.getBlockState(o.offset(LowryCoach.FRONT_DOOR)),LowryBlock.Kind.FRONT_DOOR)&&LowryBlock.stage(l.getBlockState(o.offset(LowryCoach.FRONT_DOOR)))==0,c+": the front door is shut");
                for(int y=0;y<=2;y++){
                    for(int z=-16;z<=1;z++)for(int x:new int[]{-3,3}){
                        var at=new BlockPos(x,y,z);
                        h.assertTrue(solid(l,o.offset(at)),c+": the side wall is solid at "+at);
                    }
                    for(int x=-2;x<=2;x++){
                        h.assertTrue(solid(l,o.offset(x,y,-16)),c+": the front wall is solid at x "+x+", y "+y);
                        if(x!=0||y==2)h.assertTrue(solid(l,o.offset(x,y,1)),c+": the rear wall is solid at x "+x+", y "+y);
                    }
                }
                for(int x=-3;x<=3;x++)for(int z=-16;z<=1;z++)h.assertTrue(solid(l,o.offset(x,3,z)),c+": the roof is whole at "+x+", "+z);
                h.assertTrue(LowryCoach.aboard(o,o.offset(0,0,-5).getCenter())&&!LowryCoach.aboard(o,o.offset(0,0,4).getCenter()),c+": aboard means inside the coach");
            }
        });
    }

    /** The coach's rear door looks the same in all three: the House's spruce door in R, and a fitting drawn from the game's spruce door in K and B. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=8000)
    public static void theRearDoorsLookTheSame(GameTestHelper h){
        built(h,(f,l)->{
            var b=f.base(P);
            var real=l.getBlockState(b.offset(LowryCoach.REAR));
            h.assertTrue(real.is(net.minecraft.world.level.block.Blocks.SPRUCE_DOOR)&&real.getValue(net.minecraft.world.level.block.DoorBlock.FACING)==Direction.SOUTH,"R's rear door is the House's spruce door");
            for(var c:new BlockPos[]{LowrySite.K,LowrySite.B}){
                var o=b.offset(c);
                h.assertTrue(LowryBlock.is(l.getBlockState(o.offset(LowryCoach.REAR)),LowryBlock.Kind.REAR_DOOR)&&LowryBlock.is(l.getBlockState(o.offset(LowryCoach.REAR).above()),LowryBlock.Kind.REAR_DOOR_TOP),c+": the rear door is the drawn spruce door");
                h.assertTrue(l.getBlockState(o.offset(LowryCoach.REAR)).getValue(LowryBlock.FACING)==Direction.SOUTH,c+": facing the way R's does");
            }
            for(var half:new String[]{"bottom","top"}){
                try(var in=TheOldestHouse.class.getResourceAsStream("/assets/the_oldest_house/models/block/lowry/rear_door"+(half.equals("top")?"_top":"")+"_0.json")){
                    var json=new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
                    h.assertTrue(json.contains("minecraft:block/door_"+half+"_left")&&json.contains("minecraft:block/spruce_door_bottom")&&json.contains("minecraft:block/spruce_door_top"),"the "+half+" half is the game's spruce door, hinge left");
                }catch(java.io.IOException e){throw new IllegalStateException(e);}
            }
        });
    }

    /** The three coaches parked in the bay are shells: nothing inside a body could get into, and no door. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=8000)
    public static void theBayCoachesAreShellsOnly(GameTestHelper h){
        built(h,(f,l)->{
            var b=f.base(P);
            for(var c:EXTERIORS){
                var o=b.offset(c);
                for(int x=-2;x<=2;x++)for(int y=0;y<=2;y++)for(int z=-15;z<=0;z++)h.assertTrue(solid(l,o.offset(x,y,z)),c+": solid inside at "+x+","+y+","+z);
                h.assertTrue(LowryBlock.is(l.getBlockState(o.offset(LowryCoach.REAR)),LowryBlock.Kind.SHELL)&&LowryBlock.is(l.getBlockState(o.offset(LowryCoach.FRONT_DOOR)),LowryBlock.Kind.SHELL),c+": its doors are shell");
                h.assertTrue(LowryBlock.is(l.getBlockState(o.offset(0,0,-16)),LowryBlock.Kind.SHELL_FRONT),c+": its front faces the terminal");
            }
        });
    }
}
