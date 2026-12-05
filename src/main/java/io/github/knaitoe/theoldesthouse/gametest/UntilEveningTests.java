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
    // Each test that keeps the shared fixture has a batch of its own, as Pinehook's do: tests in one batch run side by side.
    @AfterBatch(batch="until_evening_a_reader_arrives_inside_the_place") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_coach_is_walkable_and_shut") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_rear_doors_look_the_same") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_bay_coaches_are_shells_only") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_terminal_is_built_whole") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_every_way_through_is_open_and_every_other_shut") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_windows_are_drifted") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_bounds_reach_everything") public static void done7(ServerLevel l){close();}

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
    @GameTest(template="empty",batch="until_evening_a_reader_arrives_inside_the_place",timeoutTicks=8000)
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
    @GameTest(template="empty",batch="until_evening_the_coach_is_walkable_and_shut",timeoutTicks=8000)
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
    @GameTest(template="empty",batch="until_evening_the_rear_doors_look_the_same",timeoutTicks=8000)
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
    @GameTest(template="empty",batch="until_evening_the_bay_coaches_are_shells_only",timeoutTicks=8000)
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

    private static boolean clear(ServerLevel l,BlockPos at){return l.getBlockState(at).getCollisionShape(l,at).isEmpty();}
    /** A cell a body can stand in: feet and head clear, something under the feet. */
    private static boolean stand(ServerLevel l,BlockPos at){return clear(l,at)&&clear(l,at.above())&&solid(l,at.below());}
    private static boolean inPlace(BlockPos rel){return rel.getX()>=LowrySite.WEST&&rel.getX()<=LowrySite.EAST&&rel.getY()>=LowrySite.BOTTOM&&rel.getY()<=LowrySite.TOP&&rel.getZ()>=LowrySite.NORTH&&rel.getZ()<=LowrySite.SOUTH;}
    /** Every cell a reader can walk to from {@code from} (relative to the base): a step up of one where there is room to jump, a drop
     * of up to three, never out of the place. */
    private static Set<BlockPos> walk(ServerLevel l,BlockPos b,BlockPos from){
        var start=b.offset(from);var seen=new HashSet<BlockPos>(List.of(start));var todo=new ArrayDeque<BlockPos>(List.of(start));
        while(!todo.isEmpty()){
            var at=todo.poll();
            for(var d:Direction.Plane.HORIZONTAL){
                var side=at.relative(d);
                if(clear(l,side)&&clear(l,side.above())){
                    for(int dy=0;dy>=-3;dy--){var to=side.above(dy);if(!clear(l,to))break;if(solid(l,to.below())){if(inPlace(to.subtract(b))&&seen.add(to))todo.add(to);break;}}
                }else if(clear(l,at.above(2))&&stand(l,side.above())&&inPlace(side.above().subtract(b))&&seen.add(side.above()))todo.add(side.above());
            }
        }
        return seen;
    }
    private static boolean in(BlockPos rel,net.minecraft.world.level.levelgen.structure.BoundingBox box){return box.isInside(rel);}

    /** Lowry Transfer as the layout puts it: four whole machines, the board on day 1 and the clock, two phones (one dead), the ticket
     * window's shutter and bell over its counter, the staff door an iron door and shut, the break room's and the office's things, four bay
     * doors up, both front leaves shut, the kiosk's counter and sign, and LOWRY TRANSFER over the canopy. */
    @GameTest(template="empty",batch="until_evening_the_terminal_is_built_whole",timeoutTicks=8000)
    public static void theTerminalIsBuiltWhole(GameTestHelper h){
        built(h,(f,l)->{
            var b=f.base(P);
            java.util.function.BiPredicate<BlockPos,LowryBlock.Kind> is=(at,k)->LowryBlock.is(l.getBlockState(b.offset(at)),k);
            java.util.function.ToIntFunction<BlockPos> stage=at->LowryBlock.stage(l.getBlockState(b.offset(at)));
            h.assertTrue(LowrySite.MACHINES.size()==4,"four machines");
            for(int i=0;i<4;i++){
                var m=LowrySite.MACHINES.get(i);
                h.assertTrue(is.test(m,LowryBlock.Kind.MACHINE)&&stage.applyAsInt(m)==0&&is.test(m.above(),LowryBlock.Kind.MACHINE_TOP)&&stage.applyAsInt(m.above())==0,"a whole machine at "+m);
                h.assertTrue(l.getBlockState(b.offset(m)).getValue(LowryBlock.FACING)==LowrySite.MACHINE_FACING.get(i),"the machine at "+m+" faces "+LowrySite.MACHINE_FACING.get(i));
                var wall=b.offset(m).relative(LowrySite.MACHINE_FACING.get(i).getOpposite());h.assertTrue(l.getBlockState(wall).is(net.minecraft.world.level.block.Blocks.BRICKS),"the machine at "+m+" stands against a wall");
            }
            h.assertTrue(LowrySite.BOARD_DAY.equals(new BlockPos(4,3,-179)),"the day cell is the lower row's last");
            for(int x=-4;x<=4;x++)for(int y=3;y<=4;y++){
                var at=new BlockPos(x,y,-179);
                if(at.equals(LowrySite.BOARD_DAY))h.assertTrue(is.test(at,LowryBlock.Kind.BOARD_DAY_A)&&stage.applyAsInt(at)==0,"the day cell reads 1");
                else h.assertTrue(is.test(at,LowryBlock.Kind.BOARD),"a board flap at "+at);
                h.assertTrue(l.getBlockState(b.offset(at)).getValue(LowryBlock.FACING)==Direction.SOUTH,"the board faces the room at "+at);
            }
            h.assertTrue(is.test(LowrySite.CLOCK,LowryBlock.Kind.CLOCK),"the clock");
            h.assertTrue(LowrySite.PHONES.size()==2&&is.test(LowrySite.PHONES.get(0),LowryBlock.Kind.PHONE)&&stage.applyAsInt(LowrySite.PHONES.get(0))==0&&is.test(LowrySite.PHONES.get(1),LowryBlock.Kind.PHONE)&&stage.applyAsInt(LowrySite.PHONES.get(1))==1,"two phones, the second dead");
            h.assertTrue(is.test(LowrySite.SHUTTER,LowryBlock.Kind.SHUTTER)&&is.test(LowrySite.BELL,LowryBlock.Kind.BELL)&&is.test(LowrySite.ENDING,LowryBlock.Kind.KIOSK_COUNTER)&&is.test(LowrySite.BELL.below(),LowryBlock.Kind.KIOSK_COUNTER),"the ticket window: shutter, counter, bell");
            var staff=l.getBlockState(b.offset(LowrySite.STAFF_DOOR));var staffTop=l.getBlockState(b.offset(LowrySite.STAFF_DOOR).above());
            h.assertTrue(staff.is(net.minecraft.world.level.block.Blocks.IRON_DOOR)&&staffTop.is(net.minecraft.world.level.block.Blocks.IRON_DOOR)&&!staff.getValue(net.minecraft.world.level.block.DoorBlock.OPEN),"the staff door is an iron door, shut");
            var found=new EnumMap<LowryBlock.Kind,Integer>(LowryBlock.Kind.class);var where=new EnumMap<LowryBlock.Kind,BlockPos>(LowryBlock.Kind.class);
            for(var at:BlockPos.betweenClosed(b.offset(LowrySite.WEST,LowrySite.BOTTOM,LowrySite.NORTH),b.offset(LowrySite.EAST,LowrySite.TOP,LowrySite.SOUTH))){var s=l.getBlockState(at);if(s.is(LowryRegistry.FITTING.get())){found.merge(s.getValue(LowryBlock.KIND),1,Integer::sum);where.put(s.getValue(LowryBlock.KIND),at.subtract(b).immutable());}}
            for(var k:List.of(LowryBlock.Kind.LOCKERS,LowryBlock.Kind.COUCH,LowryBlock.Kind.PAPERBACKS,LowryBlock.Kind.KETTLE))
                h.assertTrue(found.containsKey(k)&&in(where.get(k),LowrySite.BREAK_ROOM),k+" in the break room: "+where.get(k));
            for(var k:List.of(LowryBlock.Kind.ROUTE_MAP,LowryBlock.Kind.PAPERS,LowryBlock.Kind.MIC))
                h.assertTrue(found.getOrDefault(k,0)==1&&in(where.get(k),LowrySite.OFFICE),k+" once, in the office: "+where.get(k));
            h.assertTrue(is.test(LowrySite.SOURCE,LowryBlock.Kind.PAPERS),"the passenger lists are the source");
            h.assertTrue(LowrySite.BAY_DOORS.size()==4&&LowrySite.BAY_DOORS.contains(LowrySite.READERS_BAY_DOOR),"four bay doors, one of them in front of B");
            h.assertTrue(LowrySite.READERS_BAY_DOOR.getX()<=LowrySite.B.getX()&&LowrySite.B.getX()<=LowrySite.READERS_BAY_DOOR.getX()+2,"the reader's bay door is centred on B");
            for(var d:LowrySite.BAY_DOORS)for(int x=0;x<3;x++){
                var low=d.offset(x,0,0);
                h.assertTrue(clear(l,b.offset(low))&&is.test(low.above(),LowryBlock.Kind.BAY_DOOR)&&stage.applyAsInt(low.above())==0,"bay door "+d+" is up at "+low);
            }
            for(var leaf:List.of(LowrySite.FRONT_LEAF,LowrySite.FRONT_LEAF.west()))
                h.assertTrue(is.test(leaf,LowryBlock.Kind.FRONT_LEAF)&&stage.applyAsInt(leaf)==0&&is.test(leaf.above(),LowryBlock.Kind.FRONT_LEAF_TOP)&&stage.applyAsInt(leaf.above())==0,"the front leaf at "+leaf+" is shut");
            h.assertTrue(is.test(LowrySite.KIOSK_COFFEE,LowryBlock.Kind.KIOSK_COFFEE)&&is.test(LowrySite.KIOSK_REGISTER,LowryBlock.Kind.KIOSK_REGISTER)&&is.test(LowrySite.KIOSK_CANDY,LowryBlock.Kind.KIOSK_CANDY)&&is.test(LowrySite.KIOSK_SIGN,LowryBlock.Kind.KIOSK_SIGN),"the kiosk's coffee, register, candy and lit sign");
            int sign=0;for(var at:BlockPos.betweenClosed(b.offset(LowrySite.SIGN).offset(-4,0,0),b.offset(LowrySite.SIGN).offset(4,0,0)))if(BoardSignBlock.is(l.getBlockState(at),BoardSigns.Sign.LOWRY))sign++;
            h.assertTrue(sign==BoardSigns.Sign.LOWRY.pieces(),"LOWRY TRANSFER stands whole over the canopy: "+sign);
            h.assertTrue(is.test(LowrySite.SIGN.below(),LowryBlock.Kind.CANOPY),"on the canopy");
        });
    }

    /** From B's step down: the bay door in front of it, the waiting room, and, once the leaf is opened, the cut to its end. Never into the
     * break room past the shut staff door, the ticket office, coach R or K, or out of the place; from K's step down, never past the kiosk
     * lot's banks. */
    @GameTest(template="empty",batch="until_evening_every_way_through_is_open_and_every_other_shut",timeoutTicks=8000)
    public static void everyWayThroughIsOpenAndEveryOtherShut(GameTestHelper h){
        built(h,(f,l)->{
            var b=f.base(P);var from=LowrySite.B.offset(LowryCoach.STEP_OUT);
            var bay=walk(l,b,from);
            h.assertTrue(bay.contains(b.offset(LowrySite.READERS_BAY_DOOR)),"from B's step down through the bay door in front of it");
            h.assertTrue(bay.contains(b.offset(LowrySite.ENDING).west()),"to the ticket window's counter");
            h.assertFalse(bay.contains(b.offset(LowrySite.CUT_END)),"not out the front while the leaf is shut");
            for(var at:bay){var rel=at.subtract(b);
                h.assertFalse(in(rel,LowrySite.BREAK_ROOM)||in(rel,LowrySite.OFFICE),"not into the break room with the staff door shut: "+rel);
                h.assertFalse(in(rel,LowrySite.TICKET_OFFICE),"not into the ticket office: "+rel);
                for(var c:new BlockPos[]{LowrySite.R,LowrySite.K})h.assertFalse(LowryCoach.aboard(b.offset(c),net.minecraft.world.phys.Vec3.atBottomCenterOf(at).add(0,.1,0)),"not aboard "+c+" from the bay: "+rel);
            }
            var leaf=b.offset(LowrySite.FRONT_LEAF);var shut=l.getBlockState(leaf);var shutTop=l.getBlockState(leaf.above());
            l.setBlock(leaf,LowryBlock.of(LowryBlock.Kind.FRONT_LEAF,Direction.SOUTH,1),2);l.setBlock(leaf.above(),LowryBlock.of(LowryBlock.Kind.FRONT_LEAF_TOP,Direction.SOUTH,1),2);
            var out=walk(l,b,from);
            l.setBlock(leaf,shut,2);l.setBlock(leaf.above(),shutTop,2);
            h.assertTrue(out.contains(b.offset(LowrySite.CUT_END)),"through the opened leaf and down the cut to its end");
            var lot=walk(l,b,LowrySite.K.offset(LowryCoach.STEP_OUT));
            h.assertTrue(lot.contains(b.offset(LowrySite.KIOSK_REGISTER).west()),"from K's step down to the kiosk's register");
            for(var at:lot){var rel=at.subtract(b);
                h.assertTrue(in(rel,LowrySite.KIOSK_LOT),"inside the kiosk lot's banks: "+rel);
                h.assertFalse(LowryCoach.aboard(b.offset(LowrySite.K),net.minecraft.world.phys.Vec3.atBottomCenterOf(at).add(0,.1,0)),"not back aboard K with its door shut: "+rel);
            }
        });
    }

    /** Every high window has snow packed against it outside, two blocks deep. */
    @GameTest(template="empty",batch="until_evening_the_windows_are_drifted",timeoutTicks=8000)
    public static void theWindowsAreDrifted(GameTestHelper h){
        built(h,(f,l)->{
            var b=f.base(P);int glass=0;
            for(var at:BlockPos.betweenClosed(b.offset(LowrySite.WEST,LowrySite.BOTTOM,LowrySite.NORTH),b.offset(LowrySite.EAST,LowrySite.TOP,LowrySite.SOUTH))){
                var s=l.getBlockState(at);if(!LowryBlock.is(s,LowryBlock.Kind.DRIFTED_GLASS))continue;glass++;
                var out=s.getValue(LowryBlock.FACING).getOpposite();
                for(int d=1;d<=2;d++)h.assertTrue(l.getBlockState(at.relative(out,d)).is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK),"snow outside the window at "+at.subtract(b)+", "+d+" out");
                h.assertTrue(at.getY()-b.getY()>=2&&at.getY()-b.getY()<=3,"a high window: "+at.subtract(b));
            }
            h.assertTrue(glass==16,"eight high windows, two panes each: "+glass);
        });
    }

    /** The place's bounds hold the cut's end, the office's far corner, the kiosk lot's corners and R's rear door. */
    @GameTest(template="empty",batch="until_evening_bounds_reach_everything",timeoutTicks=8000)
    public static void boundsReachEverything(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var box=IndianLakeRooms.bounds(b,P);var place=LabyrinthPlaces.placeBounds(f.origin,P);
        var lot=LowrySite.KIOSK_LOT;
        for(var at:List.of(LowrySite.CUT_END,new BlockPos(LowrySite.OFFICE.minX(),0,LowrySite.OFFICE.minZ()),new BlockPos(lot.minX()-1,-1,lot.minZ()-1),new BlockPos(lot.maxX()+1,-1,lot.minZ()-1),
                new BlockPos(lot.minX()-1,-1,lot.maxZ()+1),new BlockPos(lot.maxX()+1,-1,lot.maxZ()+1),LowryCoach.REAR)){
            h.assertTrue(box.contains(net.minecraft.world.phys.Vec3.atCenterOf(b.offset(at))),"the place's bounds hold "+at);
            h.assertTrue(place.isInside(b.offset(at)),"the place's slot bounds hold "+at);
        }
        close();h.succeed();
    }
}
