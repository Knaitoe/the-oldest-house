package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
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
    static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);UntilEvening.clearAll();return active;}
    static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()-49,b.getY()-5,b.getZ()-201,b.getX()+25,b.getY()+18,b.getZ()+2);}
    /** 0.4.813: the waking day taken on past the last of its events (the latest comes at 5400), so lying down sleeps rather than
     *  bringing one on (LowryDay); for the tests about sleep itself. */
    static void late(net.minecraft.server.level.ServerLevel l,net.minecraft.core.BlockPos b){int t=UntilEvening.DAY_LENGTH-400-UntilEvening.dayTime(b);if(t>0)UntilEvening.skip(l,b,t);}
    static void close(){if(active!=null){active.close();active=null;}UntilEvening.clearAll();}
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
    @AfterBatch(batch="until_evening_the_coach_stops_at_the_kiosk") public static void ride0(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_coach_waits_at_the_kiosk") public static void ride1(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_logs_out_and_back_aboard") public static void ride2(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_a_late_reader_boards") public static void ride3(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_ticket") public static void lent0(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_last_stop") public static void lent1(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_owed_not_dropped") public static void lent2(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_lent_things_come_back") public static void lent3(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_stepping_down") public static void bay0(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_one_down_one_aboard") public static void bay1(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_leaving_before_the_bay") public static void bay2(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_the_bay_doors_come_down") public static void bay3(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_committed_come_back") public static void bay4(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_died_owed") public static void lent4(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_not_shut_in") public static void bay5(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_gone_does_not_hold") public static void bay6(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_left_by_the_door") public static void leftByTheDoor(ServerLevel l){close();}
    @AfterBatch(batch="until_evening_gone_and_back") public static void goneAndBack(ServerLevel l){close();}

    /** The place is in the House's lists: its id and slot, outside, a story place, kept by copy for one to six, at midnight, and (0.4.778) dealt. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=8000)
    public static void placeIsWiredAndDealt(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("until_evening")==P,"the id names the place");
        h.assertTrue(P.slot()==261,"slot 261");
        h.assertTrue(LiteraryRooms.outside(P),"outside");
        h.assertTrue(LiteraryRooms.isLiterary(P),"a story place");
        h.assertTrue(SceneInstances.copyable(P),"kept by copy");
        h.assertTrue(UntilEvening.MIN_PARTY==1&&UntilEvening.MAX_PARTY==6&&SceneInstances.party(P)==6,"a party of one to six");
        h.assertTrue(UntilEvening.DEPTH==10&&!UntilEvening.dealable(f.data(),UUID.randomUUID())&&!UntilEvening.dealable(UntilEvening.DEPTH-1)&&UntilEvening.dealable(UntilEvening.DEPTH),"dealt from part 8 (0.4.778), never before depth 10");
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
        for(var k:List.of(LowryBlock.Kind.FRONT_DOOR,LowryBlock.Kind.FRONT_DOOR_TOP,LowryBlock.Kind.PHONE,LowryBlock.Kind.BAY_DOOR,LowryBlock.Kind.FRONT_LEAF,LowryBlock.Kind.FRONT_LEAF_TOP,LowryBlock.Kind.CEILING_LIGHT,LowryBlock.Kind.COUCH,LowryBlock.Kind.SEAT,LowryBlock.Kind.DASH_CLOCK))STAGES.put(k,2);
        // 0.4.788: a bin cold, lit, and in embers.
        for(var k:List.of(LowryBlock.Kind.MACHINE,LowryBlock.Kind.MACHINE_TOP,LowryBlock.Kind.BIN))STAGES.put(k,3);
        // 0.4.789: blood fresh, and dried.
        STAGES.put(LowryBlock.Kind.BLOOD,2);
        // 0.4.794: the grill, and the grill with meat on it.
        STAGES.put(LowryBlock.Kind.GRILL,2);
        for(var k:List.of(LowryBlock.Kind.BOARD_DAY_A,LowryBlock.Kind.BOARD_DAY_B))STAGES.put(k,4);
    }
    /** 0.4.776: an unlit ceiling light, a broken machine and a cold bin give none; a lit bin does; 0.4.788: a bin in embers, a little. */
    private static int light(LowryBlock.Kind k,int stage){return switch(k){case ROOF_LIGHT->9;case CEILING_LIGHT->stage==0?13:0;case KIOSK_SIGN->15;case CLOCK->4;
        case MACHINE,MACHINE_TOP->stage==0?7:0;case BIN->stage==1?14:stage==2?6:0;default->0;};}
    private static boolean passable(LowryBlock.Kind k,int stage){return switch(k){
        case ROOF_LIGHT,CLOCK,PHONE,BELL,CEILING_LIGHT,ROUTE_MAP,KIOSK_SIGN,SNOW_POLE,DASH_CLOCK,BLOOD->true;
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
                h.assertTrue(placed.getLightEmission()==light(k,stage),name+" gives light "+light(k,stage)+", not "+placed.getLightEmission());
                h.assertTrue(placed.getCollisionShape(h.getLevel(),h.absolutePos(at)).isEmpty()==passable(k,stage),name+(passable(k,stage)?" lets a body through":" stops a body"));
            }
        }
        for(var item:List.of(LowryRegistry.TICKET,LowryRegistry.QUARTER,LowryRegistry.RECEIPT,LowryRegistry.COFFEE,LowryRegistry.CANDY,LowryRegistry.CUP)){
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
            h.assertTrue(LowrySite.READERS_BAY_DOOR.getX()<=LowrySite.B.getX()&&LowrySite.B.getX()<=LowrySite.READERS_BAY_DOOR.getX()+2,"the reader's bay door is centered on B");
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

    /** The ride's timeline: cruising, slowing to the kiosk, pulling away, the white-out at each change, and when each leg ends. */
    @GameTest(template="empty",batch="until_evening",timeoutTicks=100)
    public static void theRideTimelineHolds(GameTestHelper h){
        h.assertTrue(LowryRide.Leg.TO_KIOSK.coach()=='R'&&LowryRide.Leg.AT_KIOSK.coach()=='K'&&LowryRide.Leg.TO_LOWRY.coach()=='R'&&LowryRide.Leg.AT_BAY.coach()=='B',"each leg's coach");
        h.assertTrue(LowryRide.speed(LowryRide.Leg.TO_KIOSK,0)==LowryRide.CRUISE,"cruising from the start");
        h.assertTrue(LowryRide.speed(LowryRide.Leg.TO_KIOSK,2399)<0.01,"all but stopped at the kiosk: "+LowryRide.speed(LowryRide.Leg.TO_KIOSK,2399));
        h.assertTrue(LowryRide.speed(LowryRide.Leg.TO_LOWRY,0)==0,"pulling away from rest");
        h.assertTrue(LowryRide.speed(LowryRide.Leg.TO_LOWRY,600)==LowryRide.CRUISE&&LowryRide.speed(LowryRide.Leg.AT_KIOSK,50)==0&&LowryRide.speed(LowryRide.Leg.AT_BAY,50)==0,"cruising between, still when stopped");
        for(var leg:List.of(LowryRide.Leg.TO_KIOSK,LowryRide.Leg.TO_LOWRY)){
            int end=leg==LowryRide.Leg.TO_KIOSK?LowryRide.TO_KIOSK_TICKS:LowryRide.TO_LOWRY_TICKS;double sum=0;
            for(int i=0;i<end;i++){h.assertTrue(Math.abs(LowryRide.distance(leg,i)-sum)<1e-6,leg+": the distance is the sum of the speeds at "+i);sum+=LowryRide.speed(leg,i);}
            h.assertTrue(Math.abs(LowryRide.distance(leg,end)-sum)<1e-6,leg+": the whole distance");
        }
        h.assertTrue(LowryRide.whiteout(LowryRide.Leg.TO_KIOSK,2340,-1)==0&&LowryRide.whiteout(LowryRide.Leg.TO_KIOSK,2400,-1)==1,"the white-out rises over the last three seconds to the kiosk");
        h.assertTrue(LowryRide.whiteout(LowryRide.Leg.AT_KIOSK,0,-1)==1&&LowryRide.whiteout(LowryRide.Leg.AT_KIOSK,80,-1)==0,"and clears at the kiosk");
        h.assertTrue(LowryRide.whiteout(LowryRide.Leg.AT_KIOSK,900,LowryRide.LEAVE_AFTER_DOOR_SHUT)==0&&LowryRide.whiteout(LowryRide.Leg.AT_KIOSK,900,LowryRide.LEAVE_AFTER_DOOR_SHUT+LowryRide.WHITEOUT_TICKS)==1,"and rises again once the door has been shut a while");
        h.assertTrue(LowryRide.whiteout(LowryRide.Leg.TO_LOWRY,0,-1)==1&&LowryRide.whiteout(LowryRide.Leg.TO_LOWRY,600,-1)==0&&LowryRide.whiteout(LowryRide.Leg.TO_LOWRY,1200,-1)==1&&LowryRide.whiteout(LowryRide.Leg.AT_BAY,0,-1)==1&&LowryRide.whiteout(LowryRide.Leg.AT_BAY,80,-1)==0,"clearing after the kiosk, rising to Lowry, clearing in the bay");
        h.assertTrue(LowryRide.ends(LowryRide.Leg.TO_KIOSK,2400,-1)&&!LowryRide.ends(LowryRide.Leg.TO_KIOSK,2399,-1)&&LowryRide.ends(LowryRide.Leg.TO_LOWRY,1200,-1)&&!LowryRide.ends(LowryRide.Leg.TO_LOWRY,1199,-1),"the drives end on time");
        h.assertTrue(LowryRide.ends(LowryRide.Leg.AT_KIOSK,9999,100)&&!LowryRide.ends(LowryRide.Leg.AT_KIOSK,9999,99)&&!LowryRide.ends(LowryRide.Leg.AT_KIOSK,9999,-1),"the kiosk stop ends once the white-out after the door is full, never while the door is open");
        // 0.4.777: the bay ends only once B's door has shut behind everyone on day 19 (LowryOut), as the kiosk stop does; the road out never.
        h.assertTrue(!LowryRide.ends(LowryRide.Leg.AT_BAY,1_000_000,-1)&&!LowryRide.ends(LowryRide.Leg.AT_BAY,1_000_000,99)&&LowryRide.ends(LowryRide.Leg.AT_BAY,0,100),"the bay ends only once the white-out after B's door is full");
        h.assertFalse(LowryRide.ends(LowryRide.Leg.OUT,1_000_000,1_000_000),"the road out never ends");
        h.assertTrue(LowryRide.speed(LowryRide.Leg.OUT,0)==0&&LowryRide.speed(LowryRide.Leg.OUT,5000)==LowryRide.CRUISE&&Math.abs(LowryRide.distance(LowryRide.Leg.OUT,5000)-LowryRide.distance(LowryRide.Leg.OUT,4999)-LowryRide.CRUISE)<1e-9,"the road out pulls away and goes on at speed");
        h.succeed();
    }

    private static Vec3 rel(ServerPlayer p,BlockPos o){return p.position().subtract(Vec3.atLowerCornerOf(o));}
    static boolean frontOpen(ServerLevel l,BlockPos o){return LowryBlock.stage(l.getBlockState(o.offset(LowryCoach.FRONT_DOOR)))==1;}
    static boolean aboard(LiteraryTests.Fixture f,ServerPlayer p,BlockPos coach){return LowryCoach.aboard(f.base(P).offset(coach),p.position());}
    static LowryRide.Leg leg(LiteraryTests.Fixture f){return UntilEvening.leg(f.base(P));}
    /** Lowry built and resident, and readers in it, the ride begun. */
    static GameTestSequence riding(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{for(int i=0;i<c.length;i++)c[i]=f.player(prefix+i,P);})
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.TO_KIOSK,"the ride begins"));
    }

    /** The coach runs to the kiosk and stops; the reader is aboard K where they stood in R, facing the same way; K's door opens, and
     * shuts once the stop has been long enough; the coach goes on, and stops in the bay, where B's door opens. */
    @GameTest(template="empty",batch="until_evening_the_coach_stops_at_the_kiosk",timeoutTicks=3000)
    public static void theCoachStopsAtTheKioskAndGoesOnToLowry(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var before=new Vec3[1];var yaw=new float[1];var shutAt=new long[1];
        riding(h,f,c,"rider")
            .thenExecute(()->{var b=f.base(P);f.at(c[0],P,1.5,0,-6);c[0].setYRot(37F);c[0].setYHeadRot(37F);before[0]=rel(c[0],b.offset(LowrySite.R));yaw[0]=c[0].getYRot();UntilEvening.skip(l,b,LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK,"the coach stops at the kiosk"))
            .thenExecute(()->{var k=f.base(P).offset(LowrySite.K);
                h.assertTrue(rel(c[0],k).distanceTo(before[0])<0.01,"aboard K where they stood in R: "+rel(c[0],k)+", not "+before[0]);
                h.assertTrue(Math.abs(c[0].getYRot()-yaw[0])<0.01,"facing the same way: "+c[0].getYRot());
                h.assertFalse(frontOpen(l,k),"the door shut as the coach draws up");})
            .thenWaitUntil(()->h.assertTrue(frontOpen(l,f.base(P).offset(LowrySite.K)),"K's door opens"))
            .thenExecute(()->{int t=UntilEvening.legTime(f.base(P));h.assertTrue(t>=LowryRide.DOOR_OPENS_AT&&t<=LowryRide.DOOR_OPENS_AT+3,"five seconds into the stop: "+t);
                h.assertTrue(aboard(f,c[0],LowrySite.K),"the reader stays aboard");
                UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS);})
            .thenWaitUntil(()->h.assertFalse(frontOpen(l,f.base(P).offset(LowrySite.K)),"the stop long enough and everyone aboard, the door shuts"))
            .thenExecute(()->shutAt[0]=h.getTick())
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.TO_LOWRY,"the coach goes on"))
            .thenExecute(()->{long waited=h.getTick()-shutAt[0];h.assertTrue(waited>=LowryRide.LEAVE_AFTER_DOOR_SHUT+LowryRide.WHITEOUT_TICKS-2&&waited<=LowryRide.LEAVE_AFTER_DOOR_SHUT+LowryRide.WHITEOUT_TICKS+2,"five seconds after the door: "+waited);
                h.assertTrue(aboard(f,c[0],LowrySite.R)&&!aboard(f,c[0],LowrySite.K),"aboard R again");
                UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS);})
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_BAY,"the coach stops in the bay"))
            .thenExecute(()->{h.assertTrue(aboard(f,c[0],LowrySite.B),"aboard B");h.assertFalse(frontOpen(l,f.base(P).offset(LowrySite.B)),"B's door shut as it draws in");})
            .thenWaitUntil(()->h.assertTrue(frontOpen(l,f.base(P).offset(LowrySite.B)),"B's door opens"))
            .thenSucceed();
    }

    /** Two readers; one steps out to the kiosk. The door stays open while they are out, however long; it shuts as soon as they are back
     * aboard, and both ride on. */
    @GameTest(template="empty",batch="until_evening_the_coach_waits_at_the_kiosk",timeoutTicks=3000)
    public static void theCoachWaitsForAReaderAtTheKiosk(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        riding(h,f,c,"wait")
            // Lonnie already off: this is the reader's wait alone (UntilEveningBusTests has the door held for him).
            .thenExecute(()->{LowryLonnie.stage(f.base(P),LowryLonnie.OFF);UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK&&frontOpen(l,f.base(P).offset(LowrySite.K)),"stopped at the kiosk with the door open"))
            .thenExecute(()->{var out=LowrySite.K.offset(LowryCoach.STEP_OUT);f.at(c[1],P,out.getX()+.5,out.getY(),out.getZ()+.5);UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS+1200);})
            .thenIdle(40)
            .thenExecute(()->{h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK&&frontOpen(l,f.base(P).offset(LowrySite.K)),"the coach waits for the reader outside");
                f.at(c[1],P,LowrySite.K.getX()+.5,0,LowrySite.K.getZ()-5);})
            .thenIdle(2)
            .thenExecute(()->h.assertFalse(frontOpen(l,f.base(P).offset(LowrySite.K)),"the door shuts once they are back aboard"))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.TO_LOWRY,"the coach goes on"))
            .thenExecute(()->{for(var p:c)h.assertTrue(aboard(f,p,LowrySite.R),p.getGameProfile().getName()+" rides on");})
            .thenSucceed();
    }

    /** A reader who logs out on the road and logs back in (the login itself, not a new arrival) is put back aboard the coach the ride
     * is in, where they stood. */
    @GameTest(template="empty",batch="until_evening_logs_out_and_back_aboard",timeoutTicks=3000)
    public static void aReaderWhoLogsOutIsPutBackAboard(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var name=new String[1];var id=new UUID[1];
        riding(h,f,c,"gone")
            .thenExecute(()->f.at(c[0],P,1.5,0,-6))
            .thenIdle(3)
            .thenExecute(()->{name[0]=c[0].getGameProfile().getName();id[0]=c[0].getUUID();f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK,"the ride goes on to the kiosk"))
            .thenExecute(()->{var back=NativeTestPlayers.survival(h,name[0],id[0]);f.players.add(back);f.at(back,P,1.5,0,-6);c[0]=back;
                UntilEvening.loggedIn(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(back));})
            .thenExecute(()->{var at=rel(c[0],f.base(P).offset(LowrySite.K));h.assertTrue(at.distanceTo(new Vec3(1.5,0,-6))<0.01,"back aboard K where they stood in R: "+at);})
            .thenSucceed();
    }

    /** A reader who comes in while the coach is stopped at the kiosk boards the coach there, not the one on the road. */
    @GameTest(template="empty",batch="until_evening_a_late_reader_boards",timeoutTicks=3000)
    public static void aLateReaderBoardsTheCoachTheRideIsIn(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        riding(h,f,c,"first")
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK,"stopped at the kiosk"))
            .thenExecute(()->{var late=f.player("late",P);h.assertTrue(aboard(f,late,LowrySite.K)&&!aboard(f,late,LowrySite.R),"the late reader stands in K: "+rel(late,f.base(P)));
                h.assertTrue(UntilEvening.places(f.base(P)).size()==2,"a place for each");})
            .thenSucceed();
    }

    private static int count(ServerPlayer p,net.minecraft.world.item.Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}
    private static net.minecraft.world.item.ItemStack find(ServerPlayer p,net.minecraft.world.item.Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))return inv.getItem(i);return net.minecraft.world.item.ItemStack.EMPTY;}
    private static List<String> lore(net.minecraft.world.item.ItemStack s){var l=s.get(net.minecraft.core.component.DataComponents.LORE);return l==null?List.of():l.lines().stream().map(c->c.getString()).toList();}
    private static net.minecraft.nbt.CompoundTag custom(net.minecraft.world.item.ItemStack s){return s.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();}
    private static boolean use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos at){var b=f.base(P);return UntilEvening.use(p,b.offset(at),f.level(P).getBlockState(b.offset(at)));}
    private static int lentCarried(ServerPlayer p){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryThings.lent(inv.getItem(i)))n++;return n;}

    /** On arrival the reader holds their own ticket: ONE WAY, their name, and where to rubbed out. Coming in again gives no second one. */
    @GameTest(template="empty",batch="until_evening_ticket",timeoutTicks=3000)
    public static void aReaderHoldsTheirOwnTicket(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];
        riding(h,f,c,"ticket")
            .thenExecute(()->{var s=c[0].getMainHandItem();
                h.assertTrue(s.is(LowryRegistry.TICKET.get()),"the ticket in hand: "+s);
                var lines=lore(s);
                h.assertTrue(lines.contains("ONE WAY")&&lines.contains(c[0].getGameProfile().getName())&&lines.contains("TO: ░░░░░░░"),"one way, their name, and where to rubbed out: "+lines);
                h.assertTrue(s.getHoverName().getString().equals("Ticket")&&LowryThings.lent(s),"called a ticket, and lent");
                f.arrive(c[0],P);
                h.assertTrue(count(c[0],LowryRegistry.TICKET.get())==1,"coming in again gives no second ticket");})
            .thenSucceed();
    }

    /** The kiosk sells each reader one thing: a coffee, six quarters and the receipt, dated; a second go gives nothing; another reader who
     * buys nothing gets eight quarters and NO SALE. */
    @GameTest(template="empty",batch="until_evening_the_last_stop",timeoutTicks=3000)
    public static void theLastStopSellsOneThing(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];
        riding(h,f,c,"kiosk")
            .thenExecute(()->{
                h.assertTrue(LowryThings.date(0).equals("01/01")&&LowryThings.date(31).equals("02/01")&&LowryThings.date(364).equals("12/31")&&LowryThings.date(365).equals("01/01"),"the receipt's date runs on a year without a leap day");
                long day=io.github.knaitoe.theoldesthouse.house.HouseCalendar.today(f.level(P).getServer());
                h.assertTrue(use(f,c[0],LowrySite.KIOSK_COFFEE),"the coffee bought");
                h.assertTrue(count(c[0],LowryRegistry.COFFEE.get())==1&&count(c[0],LowryRegistry.QUARTER.get())==6&&count(c[0],LowryRegistry.RECEIPT.get())==1,"a coffee, six quarters and the receipt");
                var r=find(c[0],LowryRegistry.RECEIPT.get());var lines=lore(r);
                h.assertTrue(lines.equals(List.of("LAST STOP",LowryThings.date(day)+"  11:52 PM","COFFEE        .50","THANK YOU")),"the receipt: "+lines);
                h.assertTrue(custom(r).getLong("Day")==day&&custom(r).contains("At"),"dated the day it is, as the House counts them, and the hour kept");
                h.assertTrue(f.own(c[0],P).getString("Kiosk").equals("COFFEE"),"the purchase kept");
                h.assertTrue(LowryThings.lent(find(c[0],LowryRegistry.COFFEE.get()))&&LowryThings.lent(find(c[0],LowryRegistry.QUARTER.get()))&&LowryThings.lent(r),"all of it lent");
                h.assertTrue(use(f,c[0],LowrySite.KIOSK_CANDY)&&count(c[0],LowryRegistry.CANDY.get())==0&&count(c[0],LowryRegistry.QUARTER.get())==6&&count(c[0],LowryRegistry.RECEIPT.get())==1,"a second go at the rack gives nothing");
                h.assertTrue(use(f,c[1],LowrySite.KIOSK_REGISTER),"the other reader at the register");
                h.assertTrue(count(c[1],LowryRegistry.QUARTER.get())==8&&count(c[1],LowryRegistry.COFFEE.get())+count(c[1],LowryRegistry.CANDY.get())==0&&lore(find(c[1],LowryRegistry.RECEIPT.get())).contains("NO SALE"),"eight quarters and NO SALE");})
            .thenSucceed();
    }

    /** A reader with no room for what they are handed is owed it: nothing falls to the ground, and it comes once there is room. */
    @GameTest(template="empty",batch="until_evening_owed_not_dropped",timeoutTicks=3000)
    public static void aFullInventoryIsOwedNotDropped(GameTestHelper h){
        var f=fixture(h);var l=f.level(P);var p=new ServerPlayer[1];
        h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"full");var inv=p[0].getInventory();
                for(int i=0;i<36;i++)inv.setItem(i,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE,64));
                p[0].setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE,64));
                f.players.add(p[0]);f.arrive(p[0],P);
                h.assertTrue(use(f,p[0],LowrySite.KIOSK_CANDY),"a candy bar bought with no room to carry it");
                var near=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p[0].getBoundingBox().inflate(8));
                h.assertTrue(near.isEmpty(),"nothing dropped: "+near);
                h.assertTrue(lentCarried(p[0])==0,"nothing carried yet");
                for(int i=0;i<4;i++)inv.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);})
            .thenIdle(20)
            .thenExecute(()->{
                h.assertTrue(count(p[0],LowryRegistry.TICKET.get())==1&&count(p[0],LowryRegistry.CANDY.get())==1&&count(p[0],LowryRegistry.QUARTER.get())==6&&count(p[0],LowryRegistry.RECEIPT.get())==1,"what was owed is carried now");
                h.assertTrue(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p[0].getBoundingBox().inflate(8)).isEmpty(),"and still nothing on the ground");})
            .thenSucceed();
    }

    /** What is lent stays lent: a tossed receipt comes back, a reader who dies drops none of it, and a reader who walks out into the
     * House carries none of it. */
    @GameTest(template="empty",batch="until_evening_lent_things_come_back",timeoutTicks=3000)
    public static void lentThingsComeBack(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);var at=new BlockPos[1];
        riding(h,f,c,"lent")
            .thenExecute(()->{
                h.assertTrue(use(f,c[0],LowrySite.KIOSK_REGISTER)&&use(f,c[1],LowrySite.KIOSK_REGISTER),"both at the register");
                var inv=c[0].getInventory();int slot=-1;for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.RECEIPT.get()))slot=i;
                var receipt=inv.removeItemNoUpdate(slot);c[0].drop(receipt,true);
                h.assertTrue(count(c[0],LowryRegistry.RECEIPT.get())==1,"the tossed receipt is back");
                h.assertTrue(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,c[0].getBoundingBox().inflate(8)).isEmpty(),"none on the ground");
                at[0]=c[1].blockPosition();c[1].kill();})
            .thenIdle(2)
            .thenExecute(()->{
                var dropped=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(at[0]).inflate(8),e->LowryThings.lent(e.getItem()));
                h.assertTrue(dropped.isEmpty(),"a reader who dies drops none of the lent things: "+dropped);
                h.assertTrue(lentCarried(c[0])==3,"ticket, quarters and receipt carried");
                f.leave(c[0]);})
            .thenIdle(25)
            .thenExecute(()->h.assertTrue(lentCarried(c[0])==0,"out in the House, they carry none of it"))
            .thenSucceed();
    }

    /** The readers ridden through the kiosk stop and on to the bay, where B's door has opened. */
    static GameTestSequence atBay(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return riding(h,f,c,prefix)
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.TO_LOWRY,"on to Lowry"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_BAY&&frontOpen(l,f.base(P).offset(LowrySite.B)),"in the bay with B's door open"));
    }
    static void stepDown(LiteraryTests.Fixture f,ServerPlayer p){var out=LowrySite.B.offset(LowryCoach.STEP_OUT);f.at(p,P,out.getX()+.5,out.getY(),out.getZ()+.5);}
    /** Where the House takes a reader back to: the fixture's corner, as a plain spot on their return stack. */
    static Vec3 sendable(LiteraryTests.Fixture f,ServerPlayer p){
        var home=new Vec3(f.origin.getX()+.5,f.origin.getY(),f.origin.getZ()-3);
        f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(f.in.dimension(),home,180F));
        return home;
    }
    static boolean home(ServerPlayer p,Vec3 home){return !LabyrinthDoors.isBusy(p)&&p.level()==home(p)&&p.position().distanceTo(home)<1.5;}
    private static net.minecraft.world.level.Level home(ServerPlayer p){return p.server.getLevel(io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR);}

    /** Stepped down onto the bay, a reader is held: R's door does not let them go, B's rear door only rattles, and B's door shuts. */
    @GameTest(template="empty",batch="until_evening_stepping_down",timeoutTicks=3000)
    public static void steppingDownIsForGood(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        atBay(h,f,c,"down")
            .thenExecute(()->{h.assertFalse(UntilEvening.locked(c[0]),"aboard, nothing holds them");stepDown(f,c[0]);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down onto the bay, the reader is held"))
            .thenExecute(()->{
                h.assertTrue(LiteraryVignettes.retreatLocked(c[0]),"R's door is held shut for them");
                h.assertTrue(f.own(c[0],P).getLong("Committed")==f.own(c[0],P).getLong("LowryRun"),"committed to this run");
                var at=c[0].position();NativeTestPlayers.flush(c[0]);NativeTestPlayers.packets(c[0]);
                h.assertTrue(use(f,c[0],LowrySite.B.offset(LowryCoach.REAR)),"B's rear door answers");
                h.assertFalse(LabyrinthDoors.isBusy(c[0]),"and takes them nowhere");
                h.assertTrue(c[0].position().distanceTo(at)<0.01,"they stay where they are");
                NativeTestPlayers.flush(c[0]);var heard=NativeTestPlayers.packets(c[0]);
                h.assertTrue(heard.stream().anyMatch(k->k instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket m&&m.overlay()&&m.content().getString().equals("It does not open from this side.")),"\"It does not open from this side.\"");
                h.assertTrue(heard.stream().anyMatch(k->k instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket s&&s.getSound().value()==net.minecraft.sounds.SoundEvents.CHEST_LOCKED),"the door rattles");})
            .thenWaitUntil(()->h.assertFalse(frontOpen(l,f.base(P).offset(LowrySite.B)),"B's door shuts behind them"))
            .thenSucceed();
    }

    /** Review Focus 4: one stepped down, one still aboard. The one down is held; the one aboard is not, keeps B's door open, and can go
     * back the way they came; once they have, the door shuts. */
    @GameTest(template="empty",batch="until_evening_one_down_one_aboard",timeoutTicks=3000)
    public static void oneDownOneAboard(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);var back=new Vec3[1];
        atBay(h,f,c,"pair")
            .thenExecute(()->stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"the one down is held"))
            .thenIdle(5)
            .thenExecute(()->{
                h.assertFalse(UntilEvening.locked(c[1]),"the one aboard is not");
                h.assertTrue(frontOpen(l,f.base(P).offset(LowrySite.B)),"B's door stays open for the one aboard");
                back[0]=sendable(f,c[1]);
                h.assertTrue(use(f,c[1],LowrySite.B.offset(LowryCoach.REAR)),"B's rear door answers");})
            .thenWaitUntil(()->h.assertTrue(home(c[1],back[0]),"the one aboard is back in the House: "+c[1].position()))
            .thenIdle(12)
            .thenExecute(()->{
                h.assertTrue(lentCarried(c[1])==0,"with none of the lent things");
                h.assertTrue(UntilEvening.places(f.base(P)).equals(Set.of(c[0].getUUID())),"the copy keeps a place only for the one in the bay");})
            .thenWaitUntil(()->h.assertFalse(frontOpen(l,f.base(P).offset(LowrySite.B)),"then B's door shuts"))
            .thenSucceed();
    }

    /** Before the bay the way back is open: K's rear door takes the reader home, the empty copy is let go, and coming in again starts a
     * new ride, with nothing of the old one: no old things, a ticket of its own, and the kiosk selling again. */
    @GameTest(template="empty",batch="until_evening_leaving_before_the_bay",timeoutTicks=3000)
    public static void leavingBeforeTheBayIsAllowed(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var back=new Vec3[1];var first=new long[1];var out=new long[1];
        riding(h,f,c,"early")
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenExecute(()->{
                h.assertFalse(UntilEvening.locked(c[0]),"nothing holds them yet");
                h.assertTrue(use(f,c[0],LowrySite.KIOSK_COFFEE)&&f.own(c[0],P).getString("Kiosk").equals("COFFEE"),"a coffee bought before leaving");
                first[0]=f.own(c[0],P).getLong("LowryRun");back[0]=sendable(f,c[0]);
                h.assertTrue(use(f,c[0],LowrySite.K.offset(LowryCoach.REAR).above()),"K's rear door answers, either half");})
            .thenWaitUntil(()->h.assertTrue(home(c[0],back[0]),"back in the House: "+c[0].position()))
            .thenExecute(()->{out[0]=h.getTick();h.assertTrue(UntilEvening.running(f.base(P)),"the copy is kept a while");})
            .thenWaitUntil(()->h.assertFalse(UntilEvening.running(f.base(P)),"then let go, nobody in it"))
            .thenExecute(()->{
                h.assertTrue(h.getTick()-out[0]>=150,"not at once: "+(h.getTick()-out[0]));
                var own=f.own(c[0],P);LowryThings.lend(c[0],LowryThings.quarters(6),first[0],own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                f.arrive(c[0],P);
                h.assertTrue(count(c[0],LowryRegistry.QUARTER.get())==0&&count(c[0],LowryRegistry.TICKET.get())==1,"nothing of the old ride is carried into the new, and one ticket");
                h.assertTrue(f.own(c[0],P).getString("Kiosk").isEmpty()&&!f.own(c[0],P).contains("LowryOwed"),"the old ride's purchase is not theirs on the new one");
                h.assertTrue(use(f,c[0],LowrySite.KIOSK_REGISTER)&&count(c[0],LowryRegistry.QUARTER.get())==8,"the kiosk sells to them again");
                h.assertTrue(leg(f)==LowryRide.Leg.TO_KIOSK&&UntilEvening.legTime(f.base(P))<5,"coming in again starts a new ride: "+leg(f)+" "+UntilEvening.legTime(f.base(P)));
                h.assertTrue(f.own(c[0],P).getLong("LowryRun")!=first[0],"a new run");
                h.assertTrue(aboard(f,c[0],LowrySite.R),"aboard R");})
            .thenSucceed();
    }

    /** The bay doors stay up while a reader is out in the bay, and roll down once every reader stepped down is in the waiting room. */
    @GameTest(template="empty",batch="until_evening_the_bay_doors_come_down",timeoutTicks=3000)
    public static void theBayDoorsComeDownBehindThem(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        atBay(h,f,c,"inside")
            .thenExecute(()->stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);
                for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d).above()))==0&&clear(l,b.offset(d)),"bay door "+d+" stays up while the reader is out in the bay");
                var in=LowrySite.INSIDE_BAY_DOOR;h.assertTrue(stand(l,b.offset(in))&&LowrySite.WAITING_ROOM.contains(Vec3.atBottomCenterOf(in)),"a body can stand just inside the readers' bay door");
                f.at(c[0],P,in.getX()+.5,in.getY(),in.getZ()+.5);})
            .thenWaitUntil(()->{var b=f.base(P);
                for(var d:LowrySite.BAY_DOORS)for(int x=0;x<3;x++)for(int y=0;y<2;y++){var at=b.offset(d).offset(x,y,0);var s=l.getBlockState(at);
                    h.assertTrue(LowryBlock.is(s,LowryBlock.Kind.BAY_DOOR)&&LowryBlock.stage(s)==1,"bay door down at "+d.offset(x,y,0));
                    h.assertTrue(solid(l,at),"and solid at "+d.offset(x,y,0));}})
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"and stays down: "+d);})
            .thenSucceed();
    }

    /** A reader who stepped down and comes back in is never put back aboard: in the bay still, held, and B's door stays shut. */
    @GameTest(template="empty",batch="until_evening_committed_come_back",timeoutTicks=3000)
    public static void aCommittedReaderIsNeverPutBackAboard(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var name=new String[1];var id=new UUID[1];
        atBay(h,f,c,"back")
            .thenExecute(()->stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{name[0]=c[0].getGameProfile().getName();id[0]=c[0].getUUID();f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);})
            .thenIdle(5)
            .thenExecute(()->{var again=NativeTestPlayers.survival(h,name[0],id[0]);f.players.add(again);f.arrive(again,P);c[0]=again;})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);
                for(var coach:new BlockPos[]{LowrySite.R,LowrySite.K,LowrySite.B})h.assertFalse(aboard(f,c[0],coach),"not aboard "+coach+": "+rel(c[0],b));
                h.assertTrue(LowrySite.BAY.move(Vec3.atLowerCornerOf(b)).contains(c[0].position()),"back in the bay: "+rel(c[0],b));
                h.assertTrue(UntilEvening.locked(c[0]),"still held");
                h.assertFalse(frontOpen(l,b.offset(LowrySite.B)),"and B's door stays shut");})
            .thenSucceed();
    }

    /** Review Focus 5: a reader who dies inside drops none of the lent things, and none is lost: it is owed to them, and handed back
     * once they stand in the place again. */
    @GameTest(template="empty",batch="until_evening_died_owed",timeoutTicks=3000)
    public static void aReaderWhoDiesIsOwedTheirThings(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var at=new BlockPos[1];
        riding(h,f,c,"died")
            .thenExecute(()->{h.assertTrue(use(f,c[0],LowrySite.KIOSK_REGISTER)&&lentCarried(c[0])==3,"ticket, quarters and receipt carried");at[0]=c[0].blockPosition();c[0].kill();})
            .thenIdle(2)
            .thenExecute(()->{
                h.assertTrue(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(at[0]).inflate(8),e->LowryThings.lent(e.getItem())).isEmpty(),"none of it on the ground");
                var owed=f.own(c[0],P).getList("LowryOwed",net.minecraft.nbt.Tag.TAG_COMPOUND);
                h.assertTrue(owed.size()==3,"all three owed to them: "+owed);
                c[0].setHealth(20F);})
            .thenIdle(25)
            .thenExecute(()->{
                h.assertTrue(count(c[0],LowryRegistry.TICKET.get())==1&&count(c[0],LowryRegistry.QUARTER.get())==8&&count(c[0],LowryRegistry.RECEIPT.get())==1,"handed back in the place: ticket, quarters and receipt");
                h.assertFalse(f.own(c[0],P).contains("LowryOwed"),"and nothing owed now");})
            .thenSucceed();
    }

    /** Review Focus 4: a reader who has stepped down and climbs back into B is not shut in: B's door stays open while they are in it, even
     * once every reader has stepped down, and shuts when they are out. */
    @GameTest(template="empty",batch="until_evening_not_shut_in",timeoutTicks=3000)
    public static void aCommittedReaderIsNotShutInB(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        atBay(h,f,c,"climb")
            .thenExecute(()->stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"the first is down"))
            .thenExecute(()->{var b=LowrySite.B;f.at(c[0],P,b.getX()+1.5,b.getY(),b.getZ()-6);stepDown(f,c[1]);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[1]),"the second is down"))
            .thenIdle(10)
            .thenExecute(()->{h.assertTrue(aboard(f,c[0],LowrySite.B),"the first is back in B");
                h.assertTrue(frontOpen(l,f.base(P).offset(LowrySite.B)),"B's door stays open while a reader is in it");
                stepDown(f,c[0]);})
            .thenWaitUntil(()->h.assertFalse(frontOpen(l,f.base(P).offset(LowrySite.B)),"and shuts once they are out"))
            .thenSucceed();
    }

    /** The bay doors do not wait for a reader who is gone: with one of two logged out, the other, stepped down and in the waiting room,
     * has the doors come down behind them. */
    @GameTest(template="empty",batch="until_evening_gone_does_not_hold",timeoutTicks=3000)
    public static void theBayDoorsDoNotWaitForAReaderWhoIsGone(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        atBay(h,f,c,"gone")
            .thenExecute(()->{f.players.remove(c[1]);NativeTestPlayers.remove(c[1]);stepDown(f,c[0]);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;f.at(c[0],P,in.getX()+.5,in.getY(),in.getZ()+.5);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);})
            .thenSucceed();
    }
    // ------------------------------------------------------------------------------------------------ 0.4.826: whose stay it is
    /** Two set out; one goes back out through the coach's own door on the way, and the other stays to the end and rides out: the stay ends with
     * them, and the friend who left finds a coach setting out, not the end of someone else's road. */
    @GameTest(template="empty",batch="until_evening_left_by_the_door",timeoutTicks=20000)
    public static void aFriendWhoLeftDoesNotKeepTheStay(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);var back=new Vec3[1];
        riding(h,f,c,"left")
            .thenExecute(()->{f.leave(c[1]);UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.TO_LOWRY,"on to Lowry"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS))
            .thenWaitUntil(()->h.assertTrue(leg(f)==LowryRide.Leg.AT_BAY&&frontOpen(l,f.base(P).offset(LowrySite.B)),"in the bay, B's door open"))
            .thenExecute(()->stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;f.at(c[0],P,in.getX()+.5,in.getY(),in.getZ()+.5);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);})
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),6);UntilEvening.dawnNow(l,f.base(P));})
            .thenIdle(2)
            .thenExecute(()->{UntilEveningStaffTests.byTheDoor(f,c[0]);UntilEveningLastTests.nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenExecute(()->{back[0]=sendable(f,c[0]);UntilEveningOutTests.aboardB(f,c[0],0);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(home(c[0],back[0]),"home"))
            .thenIdle(5)
            .thenExecute(()->{f.arrive(c[1],P);h.assertTrue(leg(f)==LowryRide.Leg.TO_KIOSK&&aboard(f,c[1],LowrySite.R),"the friend begins a ride of their own: "+leg(f));
                h.assertTrue(UntilEvening.places(f.base(P)).equals(Set.of(c[1].getUUID())),"a party of their own: "+UntilEvening.places(f.base(P)));})
            .thenSucceed();
    }
    /** Two ride in; one drops out aboard, the other steps down and the bay doors shut behind them; the one who dropped out comes back: the
     * night still comes for the reader inside, and the other is no part of it: they are to go back the way they came. */
    @GameTest(template="empty",batch="until_evening_gone_and_back",timeoutTicks=8000)
    public static void comingBackAfterTheBayDoorsDoesNotHoldTheNight(GameTestHelper h){
        var f=fixture(h);var c=new ServerPlayer[2];var l=f.level(P);var name=new String[1];var id=new UUID[1];var away=new boolean[1];
        atBay(h,f,c,"goneback")
            .thenExecute(()->{name[0]=c[1].getGameProfile().getName();id[0]=c[1].getUUID();f.players.remove(c[1]);NativeTestPlayers.remove(c[1]);stepDown(f,c[0]);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;f.at(c[0],P,in.getX()+.5,in.getY(),in.getZ()+.5);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);})
            .thenExecute(()->{var again=NativeTestPlayers.survival(h,name[0],id[0]);f.players.add(again);c[1]=again;f.arrive(again,P);away[0]=UntilEvening.turnedAway(id[0]);
                late(l,f.base(P));h.assertTrue(UntilEveningDaysTests.use(f,c[0],-14,-169),"lying down");})
            .thenIdle(UntilEvening.SETTLE+20)
            .thenExecute(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night comes for the one inside"))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.day(f.base(P))==1,"and the next day"))
            .thenIdle(5)
            .thenExecute(()->{h.assertFalse(c[1].isSleeping(),"the other is not laid across a chair");h.assertFalse(UntilEvening.onRoll(f.base(P),c[1].getUUID()),"and is no part of the stay");
                h.assertTrue(away[0],"and was to go back the way they came");})
            .thenSucceed();
    }
}
