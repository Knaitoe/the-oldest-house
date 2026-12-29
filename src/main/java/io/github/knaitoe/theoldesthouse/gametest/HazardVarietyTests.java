package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.HazardViewPayload;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/** Real blocks, cameras, vibration sensors, living attributes, collision and SavedData; no simulated replacement engine. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class HazardVarietyTests {
    private static Fixture active;
    private static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel level;final BlockPos origin=new BlockPos(92000,80,92000);final HouseSavedData house;final LabyrinthData data;
        final NativeTestChunks chunks=new NativeTestChunks();final List<ServerPlayer> players=new ArrayList<>();final Set<LabyrinthPlace> built=new HashSet<>();
        Fixture(GameTestHelper h){this.h=h;level=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);house=HouseSavedData.get(level.getServer());data=LabyrinthData.get(level.getServer());var ownHouse=new HouseSavedData();ownHouse.markSpawned(origin);ownHouse.markInteriorInitialized();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",ownHouse);store.set("the_oldest_house_labyrinth",new LabyrinthData());d().setBuilt(LabyrinthBuilder.VERSION,origin);active=this;}
        LabyrinthData d(){return LabyrinthData.get(level.getServer());}BlockPos base(LabyrinthPlace p){return LabyrinthPlaces.base(origin,p);}
        void build(LabyrinthPlace p){if(built.contains(p))return;var b=base(p);h.assertTrue(b!=null,"appended native slot fits: "+p);built.add(p);var bounds=LabyrinthPlaces.placeBounds(origin,p);chunks.hold(level,new AABB(bounds.minX(),bounds.minY(),bounds.minZ(),bounds.maxX()+1,bounds.maxY()+1,bounds.maxZ()+1));HazardMaps.build(level,b,p);LabyrinthBuilder.registerDoors(d(),p,b);d().setReady(p.id(),true);}
        ServerPlayer player(String name,LabyrinthPlace p){build(p);var reader=NativeTestPlayers.survival(h,name);players.add(reader);at(reader,p,.5,0,-2.5);reader.setNoGravity(true);HazardVariety.onArrive(reader,p);return reader;}
        void at(ServerPlayer p,LabyrinthPlace place,double x,double y,double z){var b=base(place);p.teleportTo(level,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);}
        LabyrinthData.Door door(LabyrinthPlace p,int index){return d().door(p.doorId(p.doors().get(index+1)));}
        CompoundTag room(LabyrinthPlace p){return d().stateEntry(HazardVariety.ROOMS,Long.toString(base(p).asLong()));}
        CompoundTag own(ServerPlayer p,LabyrinthPlace place){return d().stateEntry(HazardVariety.READERS,p.getUUID()+":"+place.id());}
        void ready(Runnable then){h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"hazard chunks and native entity sections are resident")).thenExecute(then);}
        void body(BlockPos b,double x,double y,double z,double scale,String why){var at=Vec3.atLowerCornerOf(b).add(x,y,z);h.assertTrue(level.noCollision(null,new AABB(at.x-.3*scale,at.y+.005,at.z-.3*scale,at.x+.3*scale,at.y+1.8*scale,at.z+.3*scale)),why+" clears a native body");}
        void walkCountingStair(){var b=base(LabyrinthPlace.COUNTING_STAIR);double previous=0;for(int n=0;n<=172;n++){double z=b.getZ()-2.5-n*.25,feet=Double.NaN;for(double y=previous;y<=Math.min(14,previous+.5);y+=.5){double at=b.getY()+y,x=b.getX()+.5;var body=new AABB(x-.3,at+.005,z-.3,x+.3,at+1.8,z+.3);var support=new AABB(x-.29,at-.1,z-.29,x+.29,at,z+.29);if(level.noCollision(null,body)&&!level.noCollision(null,support)){feet=y;break;}}h.assertTrue(Double.isFinite(feet),"each counting-stair tread supports a native reader within normal step height at "+n);previous=feet;}h.assertTrue(previous==14,"the native walking route reaches the seventh landing");}
        @Override public void close(){for(var p:players){HazardVariety.clear(p);NativeTestPlayers.remove(p);}for(var place:built)if(base(place)!=null)for(var e:level.getEntitiesOfClass(Entity.class,new AABB(base(place)).inflate(70)))if(!(e instanceof ServerPlayer))e.discard();chunks.close();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",data);}
    }
    private static void close(){if(active!=null){active.close();active=null;}}
    private static void depth(LabyrinthData d,UUID id,int n){for(int i=0;i<n;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(0,80,i*4),0,true));}
    @GameTest(template="empty") public static void siblingSelectionIsRouteStableAndNeverRewritesAnExistingMap(GameTestHelper h){var d=new LabyrinthData();var seen=new HashSet<LabyrinthPlace>();for(int route=0;route<128;route++){var a=HazardVariety.routeVariant(LabyrinthPlace.FLOODED_PASSAGE,route,d);seen.add(a);h.assertTrue(a==HazardVariety.routeVariant(LabyrinthPlace.FLOODED_PASSAGE,route,d),"a shared route chooses the same sibling");}h.assertTrue(seen.equals(Set.of(LabyrinthPlace.FLOODED_PASSAGE,LabyrinthPlace.BENT_CISTERN)),"both layouts are dealt without adding a second family weight");
        var id=UUID.randomUUID();LabyrinthBuilder.registerDoors(d,LabyrinthPlace.CROSS_HALL,new BlockPos(0,80,0));var door=d.door(LabyrinthPlace.CROSS_HALL.doorId(LabyrinthPlace.CROSS_HALL.doors().get(1)));d.deal(id,door,LabyrinthPlace.FLOODED_PASSAGE.id(),false);var before=d.deal(id,door);HazardVariety.routeVariant(LabyrinthPlace.FLOODED_PASSAGE,3,d);h.assertTrue(d.deal(id,door).equals(before),"layout choices leave already discovered links exact");h.succeed();}
    /** 0.4.835: the cistern stood full to the ceiling at both its ends too, and ran out over the floors there to the doors. */
    @GameTest(template="empty",batch="hazard_cistern",timeoutTicks=2400) public static void theCisternEndsInAPoolInADryFloorAndIsSwumFromDoorToDoor(GameTestHelper h){
        var f=new Fixture(h);var p=LabyrinthPlace.BENT_CISTERN;f.build(p);f.ready(()->{var b=f.base(p);
            for(int z:new int[]{-5,-37})for(int x=-1;x<=2;x++)for(int y=-1;y<=2;y++){var s=f.level.getBlockState(b.offset(x,y,z));
                h.assertTrue(y>=0?s.isAir():s.is(Blocks.WATER)==(x==0||x==1),"a pool two across lies in the floor at either end: "+x+","+y+","+z+" "+s);}
            for(var at:BlockPos.betweenClosed(b.offset(-1,0,-40),b.offset(2,2,-38)))h.assertTrue(f.level.getFluidState(at).isEmpty(),"the far room is dry: "+at.subtract(b));
            for(var at:BlockPos.betweenClosed(b.offset(-10,0,-1),b.offset(10,6,-1))){int x=at.getX()-b.getX(),y=at.getY()-b.getY();if(x<-1||x>2||y>2)h.assertTrue(!f.level.getBlockState(at).isAir(),"behind the door there is one way on, and no slot along the wall: "+at.subtract(b));}
            var ways=OnFoot.from(f.level,LabyrinthPlaces.placeBounds(f.origin,p),b.offset(0,0,-2));var back=ways.thereAndBack();
            h.assertTrue(back.stream().anyMatch(s->s.z()==b.getZ()-40&&s.y()==b.getY()),"one gets from the near door to the far one through the water, and back again");
            for(var pocket:HazardMaps.airPockets())h.assertTrue(back.stream().anyMatch(s->s.x()==b.getX()+pocket.getX()&&s.z()==b.getZ()+pocket.getZ()&&s.y()>=b.getY()+1),"and up for air in the vault at "+pocket);
            h.succeed();});
    }
    @AfterBatch(batch="hazard_cistern") public static void cisternDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_layout",timeoutTicks=400) public static void nativeLayoutsHaveVaultsSensorsSupportedRecoveryAndSmallDoors(GameTestHelper h){var f=new Fixture(h);for(var p:LabyrinthPlace.values())if(HazardVariety.added(p))f.build(p);
        for(var p:LabyrinthPlace.values())if(HazardVariety.added(p)){var b=f.base(p);f.body(b,.5,0,-2.5,1,p.id()+" entrance");h.assertTrue(f.level.getBlockState(b.offset(0,0,1)).getBlock() instanceof DoorBlock,"native retreat door stands in "+p);}
        for(var pocket:HazardMaps.airPockets()){var b=f.base(LabyrinthPlace.BENT_CISTERN);h.assertTrue(f.level.getBlockState(b.offset(pocket).above(2)).isAir()&&f.level.getBlockState(b.offset(pocket).above()).is(Blocks.WATER),"each cistern vault has breathable air above its swim channel");}
        for(var sensor:HazardMaps.sensors(f.base(LabyrinthPlace.QUIET_HALL)))h.assertTrue(f.level.getBlockState(sensor).is(Blocks.SCULK_SENSOR)&&HazardBlock.is(f.level.getBlockState(sensor.above()),HazardBlock.Kind.SCULK_BOARDS),"real native sensors sit under the boards");
        for(var p:List.of(LabyrinthPlace.HEAVY_AND_LIGHT,LabyrinthPlace.TURNING_GRAVITY,LabyrinthPlace.SPIRAL_WALKWAY)){var b=f.base(p);int ladders=0;var r=p.room();for(var at:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),0)))if(f.level.getBlockState(at).is(Blocks.LADDER)){h.assertTrue(f.level.getBlockState(at).canSurvive(f.level,at),"every recovery ladder has real support: "+p+" "+at.subtract(b));ladders++;}h.assertTrue(ladders>=6,"recovery ladders exist in "+p);}
        // 0.4.308: the spiral walkway's two recovery ladders, at z -24: each climbs from the pit floor to its own walk's height (3 east, 6 west) and no further, and steps off onto that walk.
        {var b=f.base(LabyrinthPlace.SPIRAL_WALKWAY);h.assertTrue(HazardMaps.spiralLadderTop(11)==3&&HazardMaps.spiralLadderTop(-11)==6,"the walks pass the ladders at heights 3 and 6");
            for(int x:new int[]{-11,11}){int top=HazardMaps.spiralLadderTop(x),z=HazardMaps.SPIRAL_LADDER_Z;
                for(int y=-3;y<top;y++)h.assertTrue(f.level.getBlockState(b.offset(x,y,z)).is(Blocks.LADDER),"an unbroken ladder from the pit floor at x "+x+" y "+y);
                // A climber's feet rise one block past the top rung: the last rung a block below the walk brings them off level with it, not above.
                h.assertTrue(!f.level.getBlockState(b.offset(x,top,z)).is(Blocks.LADDER)&&!f.level.getBlockState(b.offset(x,top+1,z)).is(Blocks.LADDER),"the ladder at x "+x+" stops at its walk's height");
                int walk=x<0?-10:10;h.assertTrue(!f.level.getBlockState(b.offset(walk,top-1,z)).isAir()&&f.level.getBlockState(b.offset(walk,top,z)).isAir()&&f.level.getBlockState(b.offset(walk,top+1,z)).isAir(),"its top steps off onto the walk at x "+walk+" height "+top);
                f.body(b,walk+.5,top,z+.5,1,"a reader stepping off the ladder onto the walk at x "+walk);
                f.body(b,x+.5,-3,z+.5,1,"a reader at the foot of the ladder at x "+x);}
            for(int z:new int[]{-9,-19,-27})for(int x:new int[]{-11,11})h.assertTrue(!f.level.getBlockState(b.offset(x,0,z)).is(Blocks.LADDER),"the old ladders that ran past their walks are gone: "+x+","+z);}
        f.walkCountingStair();
        var b=f.base(LabyrinthPlace.NESTED_ROOMS);f.body(b,.5,0,-17.5,.5,"second parlour arch");f.body(b,.5,0,-26.5,.34,"smaller third parlour arch");h.assertTrue(!f.level.noCollision(null,new AABB(b.getX()+.35,b.getY(),b.getZ()-26.65,b.getX()+.65,b.getY()+.9,b.getZ()-26.35)),"the third arch is too small for the previous half-size body");f.body(b,.5,0,-38.5,.34,"skirting exit");h.assertTrue(!f.level.noCollision(null,new AABB(b.getX()+.2,b.getY(),b.getZ()-38.8,b.getX()+.8,b.getY()+1.8,b.getZ()-38.2)),"a full-sized reader cannot bypass the skirting gap");h.succeed();}
    @AfterBatch(batch="hazard_layout") public static void layoutDone(ServerLevel l){close();}
    /**
     * 0.4.323 (owner, November 5: "this room is unpassable, if a player falls. the manipulated gravity is great, but it binds a player
     * to the ladders"): a reader on a recovery ladder is not pulled, and the walk itself still pulls outward.
     */
    /**
     * 0.4.375 (docs/TEXTURE_PASS_PAINT_0_4_375.md): the five quiet and threshold halls wear their own linoleum, paint and panelling,
     * with no vanilla shell left on any face a room shows, and the watched threshold's door, moving on, leaves the painted wall behind.
     */
    @GameTest(template="empty",batch="hazard_paint",timeoutTicks=2400) public static void quietAndThresholdHallsWearTheirOwnPaint(GameTestHelper h){var f=new Fixture(h);active=f;
        var halls=List.of(LabyrinthPlace.LAST_SCONCE,LabyrinthPlace.WATCHED_THRESHOLD,LabyrinthPlace.MIRROR_HALL,LabyrinthPlace.QUIET_HALL,LabyrinthPlace.BLIND_STRETCH);
        for(var p:halls){if(p!=LabyrinthPlace.BLIND_STRETCH){f.build(p);continue;}var bounds=LabyrinthPlaces.placeBounds(f.origin,p);f.chunks.hold(f.level,new AABB(bounds.minX(),bounds.minY(),bounds.minZ(),bounds.maxX()+1,bounds.maxY()+1,bounds.maxZ()+1));
            // The blind stretch's turns are carved out of the slot's own fill, which the House lays before building it.
            var bb=f.base(p);var r=p.room();for(var at:BlockPos.betweenClosed(bb.offset(r.minX()-1,r.minY()-1,r.minZ()-1),bb.offset(r.maxX()+1,r.maxY()+1,r.maxZ())))f.level.setBlock(at,Blocks.WHITE_TERRACOTTA.defaultBlockState(),2);
            BlindStretch.build(f.level,bb);}
        f.ready(()->{
            for(var p:halls){var b=f.base(p);var box=p.room();var shell=PaintFinish.shellOf(p);int lino=0,worn=0,foot=0,wall=0,marked=0,ceiling=0,bare=0;BlockPos firstBare=null;
                for(var at:BlockPos.betweenClosed(b.offset(box.minX(),box.minY(),box.minZ()),b.offset(box.maxX(),box.maxY(),box.maxZ()))){var s=f.level.getBlockState(at);
                    if(s.is(HallRegistry.paint("lino_worn"))){lino++;worn++;}else if(s.is(HallRegistry.paint("lino")))lino++;
                    else if(s.is(HallRegistry.paint("dado"))||s.is(HallRegistry.paint("panel_low")))foot++;
                    else if(s.is(HallRegistry.paint("wall_marked"))){wall++;marked++;}else if(s.is(HallRegistry.paint("wall"))||s.is(HallRegistry.paint("panel")))wall++;
                    else if(s.is(HallRegistry.paint("ceiling")))ceiling++;
                    if(!s.isAir())continue;
                    for(var side:Direction.values()){var n=at.relative(side);if(n.getX()<b.getX()+box.minX()||n.getX()>b.getX()+box.maxX()||n.getZ()<b.getZ()+box.minZ()||n.getZ()>b.getZ()+box.maxZ())continue;if(shell.contains(f.level.getBlockState(n).getBlock())||f.level.getBlockState(n).is(Blocks.SMOOTH_STONE)){bare++;if(firstBare==null)firstBare=n.subtract(b);}}}
                boolean quiet=p==LabyrinthPlace.QUIET_HALL;
                h.assertTrue((lino>8||quiet&&lino>0)&&(worn>0||quiet)&&foot>10&&wall>30&&ceiling>20&&bare==0,p.id()+" wears its own paint: lino "+lino+" (worn "+worn+"), foot "+foot+", wall "+wall+" (marked "+marked+"), ceiling "+ceiling+", vanilla faces showing "+bare+(firstBare==null?"":" (first at "+firstBare.toShortString()+")"));}
            // The watched threshold's door moves on, and the wall it leaves behind is the painted wall, not terracotta.
            var place=LabyrinthPlace.WATCHED_THRESHOLD;var b=f.base(place);var w=f.room(place);int from=w.getInt("DoorIndex"),to=(from+1)%3;var old=b.offset(place.doors().get(from+1).rel());
            h.assertTrue(HazardVariety.moveThreshold(f.level,b,w,to),"the unwatched door moves through the painted wall");
            h.assertTrue(f.level.getBlockState(old).is(HallRegistry.paint("dado"))&&PaintFinish.is(f.level.getBlockState(old.above()))&&f.level.getBlockState(b.offset(place.doors().get(to+1).rel())).getBlock() instanceof DoorBlock,"it leaves the dado and the plaster behind it: "+f.level.getBlockState(old)+" / "+f.level.getBlockState(old.above()));
            h.succeed();});
    }
    @AfterBatch(batch="hazard_paint") public static void paintDone(ServerLevel level){close();}
    /** 0.4.839: the House's first eight halls of the kind had stood in plain gray boxes. Six are painted now and two are of stone, and so are the walls that move in them. */
    @GameTest(template="empty",batch="hazard_first",timeoutTicks=4800) public static void theFirstEightAreFinishedAndSoAreTheWallsThatMoveInThem(GameTestHelper h){
        var f=new Fixture(h);active=f;var server=f.level.getServer();
        var halls=List.of(LabyrinthPlace.FLOODED_PASSAGE,LabyrinthPlace.FRACTURED_WALKWAY,LabyrinthPlace.COMPRESSION_PASSAGE,LabyrinthPlace.FALSE_DISTANCE,LabyrinthPlace.LIGHT_SINK,LabyrinthPlace.MOVING_THRESHOLD,LabyrinthPlace.DUPLICATE_PASSAGE,LabyrinthPlace.GRAVITY_DRIFT);
        var plain=Set.of(Blocks.LIGHT_GRAY_TERRACOTTA,Blocks.GRAY_TERRACOTTA,Blocks.WHITE_TERRACOTTA,Blocks.SMOOTH_STONE,Blocks.STONE,Blocks.STONE_BRICKS,Blocks.MOSSY_STONE_BRICKS,Blocks.POLISHED_ANDESITE);
        for(var p:halls){f.built.add(p);var r=LabyrinthPlaces.placeBounds(f.origin,p);f.chunks.hold(f.level,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+2,r.maxZ()+1));}
        var p=NativeTestPlayers.survival(h,"first_hazards");f.players.add(p);p.setNoGravity(true);
        var door=f.base(LabyrinthPlace.MOVING_THRESHOLD);var squeeze=f.base(LabyrinthPlace.COMPRESSION_PASSAGE);var far=f.base(LabyrinthPlace.FALSE_DISTANCE);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the eight halls are resident"))
            .thenExecute(()->{var bare=new ArrayList<String>();
                for(var place:halls){h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds "+place);var b=f.base(place);var r=place.room();
                    for(var at:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),-1))){var s=f.level.getBlockState(at);if(!s.isAir()&&!s.is(Blocks.WATER))continue;
                        for(var side:Direction.values()){var n=at.relative(side);if(n.getZ()<=b.getZ()&&plain.contains(f.level.getBlockState(n).getBlock())){bare.add(place.id()+" "+n.subtract(b).toShortString()+" "+f.level.getBlockState(n).getBlock().getDescriptionId());}}}}
                h.assertTrue(bare.isEmpty(),bare.size()+" plain faces are left: "+bare.stream().distinct().limit(8).toList());
                for(int x:new int[]{-2,2})for(int y=0;y<=3;y++)for(int z=-31;z<=-19;z++)h.assertTrue(f.level.getBlockState(far.offset(x,y,z)).equals(f.level.getBlockState(far.offset(x,y,z+18))),"the false distance looks the same eighteen blocks on, at "+x+","+y+","+z);
            }).thenIdle(1)
            // Nobody looks at the door at the end of the room, nor at the one it goes to.
            .thenExecute(()->f.at(p,LabyrinthPlace.MOVING_THRESHOLD,.5,0,-2.5))
            .thenWaitUntil(()->h.assertTrue(!(f.level.getBlockState(door.offset(0,0,-15)).getBlock() instanceof DoorBlock),"the door moves while nobody looks"))
            .thenExecute(()->h.assertTrue(f.level.getBlockState(door.offset(0,0,-15)).is(HallRegistry.paint("dado"))&&PaintFinish.is(f.level.getBlockState(door.offset(0,1,-15))),"and leaves the painted wall behind: "+f.level.getBlockState(door.offset(0,0,-15)))).thenIdle(1)
            .thenExecute(()->f.at(p,LabyrinthPlace.COMPRESSION_PASSAGE,.5,0,-8.5))
            .thenWaitUntil(()->h.assertTrue(!f.level.getBlockState(squeeze.offset(1,1,-14)).isAir()&&!f.level.getBlockState(squeeze.offset(-2,1,-14)).isAir(),"the walls close in"))
            .thenExecute(()->{for(int x:new int[]{-2,-1,1,2})for(int y=0;y<=2;y++){var s=f.level.getBlockState(squeeze.offset(x,y,-14));h.assertTrue(y==0?s.is(HallRegistry.paint("dado")):PaintFinish.is(s),"what closes in is the same wall: "+x+","+y+" "+s);}}).thenIdle(1)
            .thenExecute(()->f.at(p,LabyrinthPlace.FALSE_DISTANCE,.8,0,-24.3))
            .thenWaitUntil(()->h.assertTrue(p.getZ()>far.getZ()-20,"the far door is farther off again"))
            .thenExecute(()->h.assertTrue(Math.abs(p.getZ()-(far.getZ()-6.3))<.01&&Math.abs(p.getX()-(far.getX()+.8))<.01,"by eighteen blocks, and not to one side: "+p.position().subtract(Vec3.atLowerCornerOf(far)))).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="hazard_first") public static void firstDone(ServerLevel level){close();}
    /** 0.4.836: whoever walked down it lost a quarter of their pace to it: every pull had taken the step they were making. */
    @GameTest(template="empty",batch="hazard_drift",timeoutTicks=2400) public static void theHallThatPullsSidewaysLeavesAReaderTheirOwnSteps(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.GRAVITY_DRIFT;f.built.add(place);var hall=LabyrinthPlaces.placeBounds(f.origin,place);var p=NativeTestPlayers.survival(h,"drift_walker");f.players.add(p);
        f.chunks.hold(f.level,new AABB(hall.minX(),hall.minY(),hall.minZ(),hall.maxX()+1,hall.maxY()+1,hall.maxZ()+1));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(f.level.getServer(),place),"the House builds the hall");f.at(p,place,.5,0,-12.5);Carried.told(p);}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(p.getDeltaMovement().x<0,"it pulls to one side: "+p.getDeltaMovement()))
            .thenExecute(()->Carried.byTheirOwnSteps(h,p,"the pull")).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="hazard_drift") public static void driftDone(ServerLevel l){close();}
    /**
     * 0.4.851: that hall draws whoever stands still into the trench along its west side. Both its ladders hang there on the wall it draws them to, and the floor is a leap away from the head of either, over an empty cell: a leap the pull takes
     * hold of too. Nobody on foot got out, and since the hall leaves a reader three hearts nothing else would have ended it. A landing at the head of each ladder leads over to the floor, also in a hall that stood before.
     */
    @GameTest(template="empty",batch="hazard_trench",timeoutTicks=6000)
    public static void whoeverIsDrawnIntoTheTrenchClimbsBackOntoTheFloor(GameTestHelper h){
        var f=leaning(h);var place=LabyrinthPlace.GRAVITY_DRIFT;var b=f.base(place);var p=NativeTestPlayers.survival(h,"trench_reader");f.players.add(p);int[] ticks={0};boolean[] over={false};
        java.util.function.Supplier<String> where=()->p.position().subtract(Vec3.atLowerCornerOf(b))+", "+p.getHealth()+" of health";
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident")).thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(f.level.getServer(),place),"the House builds the hall");
            for(int ladder:TRENCH_LADDERS)h.assertTrue(f.level.getBlockState(b.offset(-2,-1,ladder)).equals(f.level.getBlockState(b.offset(-1,-1,ladder))),"with the landings in it, of the same floor: "+f.level.getBlockState(b.offset(-2,-1,ladder)));});
        for(boolean before:new boolean[]{false,true})for(int ladder:TRENCH_LADDERS)
            seq=seq.thenExecute(()->{if(before)withoutLandings(f);ticks[0]=0;over[0]=false;unshielded(p);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(6);f.at(p,place,.5,0,ladder+2.5);})
                // They stand in the middle and do nothing.
                .thenWaitUntil(()->{p.setNoGravity(false);p.zza=0;p.setJumping(false);p.doTick();h.assertTrue(p.onGround()&&p.getY()<b.getY()-3.9,"it draws them into the trench: "+where.get());})
                // Hungry, and so at a walk: along the wall to the ladder, up it, and from its head over to the floor, with a jump where nothing is underfoot. Whoever falls again tries again.
                .thenWaitUntil(()->{var at=p.position().subtract(Vec3.atLowerCornerOf(b));double along=at.z-ladder-.5;over[0]=at.y>-.05||over[0]&&at.y>-3.9;
                    if(!(p.onGround()&&at.y>-.05&&at.x>-1.3)){
                        if(over[0])keys(p,-90,p.onGround()&&f.level.getBlockState(b.offset(-2,-1,ladder)).isAir());else keys(p,Math.abs(along)>.15?along>0?180:0:90);
                        h.assertTrue(++ticks[0]>600,"at the ladder at "+ladder+(before?" of a hall from before":"")+": "+where.get());}})
                .thenExecute(()->h.assertTrue(p.onGround()&&p.getY()>b.getY()-.05&&p.getX()-b.getX()>-1.3,"by the ladder at "+ladder+(before?" of a hall from before":"")+" they are back on the floor, and not in the trench still after "+ticks[0]+" ticks: "+where.get()))
                .thenExecute(()->p.teleportTo(f.level,b.getX()+.5,b.getY()+100,b.getZ()+.5,0,0)).thenIdle(2);
        seq.thenSucceed();
    }
    @AfterBatch(batch="hazard_trench") public static void trenchDone(ServerLevel l){close();}
    /** 0.4.851: in a hall from before, the landings wait for whoever is in their place, and what a reader has hung there drops into the trench or goes with it. */
    @GameTest(template="empty",batch="hazard_landings",timeoutTicks=2400)
    public static void theTrenchsLandingsComeIntoNobodyAndTheTorchThereDrops(GameTestHelper h){
        var f=leaning(h);var place=LabyrinthPlace.GRAVITY_DRIFT;var b=f.base(place);var server=f.level.getServer();var p=NativeTestPlayers.survival(h,"landing_torch");f.players.add(p);var friend=NativeTestPlayers.survival(h,"landing_friend");f.players.add(friend);
        var near=new BlockPos(-2,-1,TRENCH_LADDERS[0]);var far=new BlockPos(-2,-1,TRENCH_LADDERS[1]);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds the hall");withoutLandings(f);
                p.setNoGravity(true);f.at(p,place,-2.5,-4,near.getZ()+.5);friend.setNoGravity(true);f.at(friend,place,-1.5,-1.5,far.getZ()+.5);
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));Hand.on(h,p,b.offset(near.east()),look->true,hit->hit.getDirection()==Direction.WEST,"the side of the floor, over the trench");
                h.assertTrue(LabyrinthLighting.isPortableLight(f.level.getBlockState(b.offset(near)))&&p.getUUID().equals(PlacedLights.setter(server,b.offset(near))),"a torch of theirs hangs there");
                h.assertTrue(NavigationAids.placeChalk(f.level,b.offset(far),Direction.WEST,Direction.NORTH),"and a mark at the other");})
            .thenIdle(30).thenExecute(()->{var wrong=new ArrayList<String>();
                if(!f.level.getBlockState(b.offset(near)).equals(f.level.getBlockState(b.offset(near.east()))))wrong.add("where nobody is, the floor goes on to the ladder's head: "+f.level.getBlockState(b.offset(near)));
                int lie=f.level.getEntitiesOfClass(ItemEntity.class,new AABB(b.offset(near)).inflate(2,5,3),e->e.getItem().is(Items.TORCH)).stream().mapToInt(e->e.getItem().getCount()).sum()+p.getInventory().countItem(Items.TORCH);
                if(lie!=1||PlacedLights.setter(server,b.offset(near))!=null)wrong.add("their torch has dropped: "+lie+", on record "+PlacedLights.setter(server,b.offset(near)));
                if(f.level.getBlockState(b.offset(far)).isCollisionShapeFullBlock(f.level,b.offset(far)))wrong.add("where somebody is, it waits");
                h.assertTrue(wrong.isEmpty(),wrong.toString());f.at(friend,place,2.5,0,-2.5);})
            .thenWaitUntil(()->h.assertTrue(f.level.getBlockState(b.offset(far)).equals(f.level.getBlockState(b.offset(far.east()))),"and it is there once they have gone: "+f.level.getBlockState(b.offset(far))))
            .thenExecute(()->{var r=place.room();var walk=OnFoot.from(f.level,net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ())),b.offset(0,0,-2));
                var down=walk.reached().stream().filter(s->s.y()<b.getY()-3).toList();var stay=new ArrayList<>(down);stay.removeAll(walk.thereAndBack());
                h.assertTrue(down.size()>30&&stay.isEmpty(),"of "+down.size()+" spots in the trench none is without a way back: "+stay.size());}).thenSucceed();
    }
    @AfterBatch(batch="hazard_landings") public static void landingsDone(ServerLevel l){close();}
    private static final int[] TRENCH_LADDERS={-10,-20};
    /** The hall that pulls sideways, with its ground held; it is still to be built. */
    private static Fixture leaning(GameTestHelper h){
        var f=new Fixture(h);active=f;var place=LabyrinthPlace.GRAVITY_DRIFT;f.built.add(place);var r=LabyrinthPlaces.placeBounds(f.origin,place);f.chunks.hold(f.level,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+2,r.maxZ()+1));return f;
    }
    /** As a House before 0.4.851 built it. */
    private static void withoutLandings(Fixture f){for(int z:TRENCH_LADDERS)f.level.setBlock(f.base(LabyrinthPlace.GRAVITY_DRIFT).offset(-2,-1,z),Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);}
    /** 0.4.836: the draft over the middle of the net stopped every jump dead in the air. It is there to pull a careless one down (docs/DESIGN_PROPOSALS_NEXT.md). */
    @GameTest(template="empty",batch="hazard_light",timeoutTicks=2400) public static void theDraftOverTheNetPullsDownAndLeavesAJumpItsWay(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.HEAVY_AND_LIGHT;var p=f.player("light_jumper",place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident"))
            .thenExecute(()->{f.at(p,place,.5,2,-30.5);Carried.told(p);})
            .thenWaitUntil(()->h.assertTrue(p.getDeltaMovement().y<-.04,"over the middle it draws them down: "+p.getDeltaMovement()))
            .thenExecute(()->Carried.byTheirOwnSteps(h,p,"the draft over the net")).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="hazard_light") public static void lightDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_spiral",timeoutTicks=2400) public static void spiralClimbersAreNotPulledButTheWalkStillPulls(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.SPIRAL_WALKWAY;var p=f.player("spiral_climber",place);var b=f.base(place);int z=HazardMaps.SPIRAL_LADDER_Z;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.room(place).getLong("Clock")>20,"the walkway's own clock runs"))
            .thenExecute(()->{f.at(p,place,11.5,1,z+.5);h.assertTrue(p.onClimbable(),"the reader is on the east recovery ladder, inside the pull's band");})
            .thenExecuteFor(30,()->{p.moveTo(b.getX()+11.5,b.getY()+1,b.getZ()+z+.5);h.assertTrue(Math.abs(p.getDeltaMovement().x)<1e-6&&Math.abs(p.getDeltaMovement().z)<1e-6,"a climber is not pressed into the wall or along it: "+p.getDeltaMovement());})
            .thenExecute(()->f.at(p,place,9.5,2,-14.5))
            .thenWaitUntil(()->{p.moveTo(b.getX()+9.5,b.getY()+2,b.getZ()-14.5);h.assertTrue(p.getDeltaMovement().x>0,"off the ladder, the walk still pulls outward: "+p.getDeltaMovement());})
            .thenExecute(()->Carried.byTheirOwnSteps(h,p,"the pull of the walk")).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="hazard_spiral") public static void spiralDone(ServerLevel l){close();}
    /** 0.4.851: nor does the hall whose pull turns take hold of whoever is on one of its ladders. In the quarter that draws toward the far end, a reader who only walked up them was carried off sideways, and down into the trench again. Its floors pull as before. */
    @GameTest(template="empty",batch="hazard_turning",timeoutTicks=4800) public static void climbersInTheTurningHallAreNotPulledButItsFloorsStillPull(GameTestHelper h){
        var f=new Fixture(h);active=f;var place=LabyrinthPlace.TURNING_GRAVITY;var p=f.player("turning_climber",place);var b=f.base(place);int[] ticks={0};
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.room(place).getLong("Clock")>0,"the hall's own clock runs"));
        for(int quarter=0;quarter<4;quarter++)for(int side:new int[]{-1,1})for(int z:new int[]{-7,-23}){int from=400*quarter;
            seq=seq.thenExecute(()->{var room=f.room(place);room.putLong("Clock",from);f.d().setStateEntry(HazardVariety.ROOMS,Long.toString(b.asLong()),room);ticks[0]=0;unshielded(p);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(6);f.at(p,place,side<0?-9.5:10.5,-2,z+.5);})
                .thenWaitUntil(()->{keys(p,side<0?90:-90);h.assertTrue(p.getY()-b.getY()>.9||++ticks[0]>100,"up the ladder");})
                .thenExecute(()->h.assertTrue(p.getY()-b.getY()>.9,"with the forward key alone a reader is up the ladder at "+(side<0?-11:11)+", "+z+" in the quarter from "+from+": "+p.position().subtract(Vec3.atLowerCornerOf(b))));}
        seq.thenExecute(()->f.at(p,place,.5,0,-13.5))
            .thenWaitUntil(()->{p.moveTo(b.getX()+.5,b.getY(),b.getZ()-13.5);h.assertTrue(p.getDeltaMovement().horizontalDistance()>1e-3,"on the ledges it still pulls: "+p.getDeltaMovement());})
            .thenExecute(()->Carried.byTheirOwnSteps(h,p,"the turning pull")).thenSucceed();
    }
    @AfterBatch(batch="hazard_turning") public static void turningDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_camera",timeoutTicks=2400) public static void spectatorAndBorrowedCameraPinTheDoorAndBodiesGuardItsDestination(GameTestHelper h){var f=new Fixture(h);var p=f.player("hazard_camera",LabyrinthPlace.WATCHED_THRESHOLD);var b=f.base(LabyrinthPlace.WATCHED_THRESHOLD);p.setGameMode(GameType.SPECTATOR);final boolean[] checked={false};h.onEachTick(()->{if(checked[0]||!f.chunks.ready())return;checked[0]=true;f.at(p,LabyrinthPlace.WATCHED_THRESHOLD,.5,0,-18);p.lookAt(EntityAnchorArgument.Anchor.EYES,b.offset(0,1,-23).getCenter());var w=f.room(LabyrinthPlace.WATCHED_THRESHOLD);h.assertTrue(HazardVariety.watched(f.level,b.offset(0,1,-23))&&!HazardVariety.moveThreshold(f.level,b,w,1),"a spectator watching the actual door pins it");
        p.setYRot(0);p.setXRot(-90);h.assertTrue(HazardVariety.moveThreshold(f.level,b,w,1),"an unwatched empty native door can move");
        f.at(p,LabyrinthPlace.WATCHED_THRESHOLD,-7,0,-12);p.lookAt(EntityAnchorArgument.Anchor.EYES,b.offset(-11,1,-12).getCenter());h.assertTrue(!HazardVariety.moveThreshold(f.level,b,w,2),"a second wall can be pinned too");p.setYRot(0);p.setXRot(0);var camera=EntityType.ARMOR_STAND.create(f.level);camera.moveTo(b.getX()-7,b.getY(),b.getZ()-12,90,0);h.assertTrue(f.level.addFreshEntity(camera),"the borrowed camera has a native tracked body");f.at(p,LabyrinthPlace.WATCHED_THRESHOLD,0,0,-10);p.setCamera(camera);h.assertTrue(HazardVariety.watched(f.level,b.offset(-11,1,-12)),"the borrowed native camera pins the wall even while its owner looks away");p.setCamera(p);p.setYRot(0);p.setXRot(-90);camera.discard();var item=new ItemEntity(f.level,b.getX()+11.3,b.getY()+.2,b.getZ()-11.7,new ItemStack(Items.PAPER));h.assertTrue(f.level.addFreshEntity(item)&&f.level.getEntitiesOfClass(ItemEntity.class,new AABB(b.offset(11,0,-12)).inflate(.12)).contains(item),"the native dropped item is visible in a fully loaded entity chunk");h.assertTrue(!HazardVariety.moveThreshold(f.level,b,w,2),"native dropped objects also prevent a wall closing over them");item.discard();h.succeed();});}
    @AfterBatch(batch="hazard_camera") public static void cameraDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_maze",timeoutTicks=200) public static void nativePanelsCarryChalkAndAllThirtySixCellsKeepAnExitPath(GameTestHelper h){var f=new Fixture(h);f.build(LabyrinthPlace.UNWATCHED_MAZE);var b=f.base(LabyrinthPlace.UNWATCHED_MAZE);long mask=HazardMaze.initialMask(b.asLong());boolean moved=false;
        for(int source=0;source<60&&!moved;source++){if((mask&(1L<<source))!=0)continue;var a=HazardMaze.EDGES.get(source);if(a.centre().getZ()>-10)continue;var face=a.east()?Direction.EAST:Direction.SOUTH;var mark=b.offset(a.centre()).relative(face);if(!f.level.getBlockState(mark).isAir())continue;var chalk=HouseBlocks.CHALK_MARK.get().defaultBlockState().setValue(ChalkMarkBlock.FACE,face).setValue(ChalkMarkBlock.ARROW,Direction.NORTH);f.level.setBlock(mark,chalk,3);
            for(int target:HazardMaze.path(mask,a.a(),a.b())){if(HazardMaze.EDGES.get(target).east()!=a.east())continue;long next=HazardMaze.exchange(f.level,b,mask,source,target);if(next==mask)continue;var dest=b.offset(HazardMaze.EDGES.get(target).centre()).relative(face);h.assertTrue(f.level.getBlockState(dest).equals(chalk)&&f.level.getBlockState(mark).isAir(),"native chalk moves with its panel and keeps its arrow");h.assertTrue(HazardMaze.connected(next),"every reader's cell still connects to the exit after the exchange");mask=next;moved=true;break;}if(!moved)f.level.setBlock(mark,Blocks.AIR.defaultBlockState(),3);}
        h.assertTrue(moved,"a complete native panel exchange occurred");for(int n=0;n<36;n++)h.assertTrue(n==33||!HazardMaze.path(mask,n,33).isEmpty(),"the exit is reachable from cell "+n);h.succeed();}
    @AfterBatch(batch="hazard_maze") public static void mazeDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_cold",timeoutTicks=2400) public static void coldUsesNativeFrostPeersSlowItHeatThawsAndDamageStopsAtThreeHearts(GameTestHelper h){var f=new Fixture(h);var solo=f.player("cold_solo",LabyrinthPlace.COLD_STORE);var a=f.player("cold_pair_a",LabyrinthPlace.COLD_STORE);var peer=f.player("cold_pair_b",LabyrinthPlace.COLD_STORE);
        // 0.4.165: the frost is measured from the moment the cold store's native sections are loaded (run 1330 timed it from a still-loading room).
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the cold store's native sections are loaded")).thenExecute(()->{f.at(solo,LabyrinthPlace.COLD_STORE,0,0,-10);f.at(a,LabyrinthPlace.COLD_STORE,0,0,-26);f.at(peer,LabyrinthPlace.COLD_STORE,1,0,-26);for(var r:List.of(solo,a,peer))r.setTicksFrozen(0);})
            .thenIdle(110).thenExecute(()->{h.assertTrue(solo.getTicksFrozen()>a.getTicksFrozen()*1.6&&a.getTicksFrozen()>25,"native freezing is halved with another reader nearby: "+solo.getTicksFrozen()+" alone, "+a.getTicksFrozen()+" together");solo.setHealth(7);solo.hurt(solo.damageSources().freeze(),20);h.assertTrue(solo.getHealth()>=6,"even a large native freezing hit stops at three hearts");f.at(solo,LabyrinthPlace.COLD_STORE,0,0,-13);})
            .thenIdle(35).thenExecute(()->{h.assertTrue(solo.getTicksFrozen()==0,"the authored heat lamp thaws native frost");h.assertTrue(!HazardVariety.compressorOpen(399)&&HazardVariety.compressorOpen(400)&&HazardVariety.compressorOpen(599)&&!HazardVariety.compressorOpen(600),"the compressor latch is open for exactly ten occupied seconds");}).thenSucceed();}
    @AfterBatch(batch="hazard_cold") public static void coldDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_attributes",timeoutTicks=2400) public static void nativeGravityJumpAndFallModifiersCleanUpWithoutRemovingAnotherModsEffects(GameTestHelper h){var f=new Fixture(h);var p=f.player("heavy_reader",LabyrinthPlace.HEAVY_AND_LIGHT);var foreign=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("fixture","foreign_scale");p.getAttribute(Attributes.SCALE).addTransientModifier(new AttributeModifier(foreign,.1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        f.ready(()->{
        h.runAfterDelay(25,()->{h.assertTrue(p.getAttribute(Attributes.GRAVITY).getModifier(HazardVariety.GRAVITY)!=null&&p.getAttributeValue(Attributes.GRAVITY)>.15&&p.getAttributeValue(Attributes.JUMP_STRENGTH)<.3,"the heavy room changes actual native attributes");f.at(p,LabyrinthPlace.HEAVY_AND_LIGHT,0,0,-38);});h.runAfterDelay(40,()->{h.assertTrue(p.getAttributeValue(Attributes.GRAVITY)<.04&&p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER)==0,"the light room has actual low gravity and safe fall damage");HazardVariety.logout(new PlayerEvent.PlayerLoggedOutEvent(p));for(var pair:List.of(Map.entry(Attributes.GRAVITY,HazardVariety.GRAVITY),Map.entry(Attributes.JUMP_STRENGTH,HazardVariety.JUMP),Map.entry(Attributes.FALL_DAMAGE_MULTIPLIER,HazardVariety.FALL)))h.assertTrue(p.getAttribute(pair.getKey()).getModifier(pair.getValue())==null,"logout removes every owned movement modifier");h.assertTrue(p.getAttribute(Attributes.SCALE).getModifier(foreign)!=null,"unrelated modifiers retain their identity");h.succeed();});});}
    @AfterBatch(batch="hazard_attributes") public static void attributesDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_nested",timeoutTicks=2400) public static void shrinkingFitsTheNativeSkirtingGapThenRestoresOverThreeSeconds(GameTestHelper h){var f=new Fixture(h);var p=f.player("nested_reader",LabyrinthPlace.NESTED_ROOMS);f.at(p,LabyrinthPlace.NESTED_ROOMS,.5,0,-36);
        f.ready(()->{
        h.runAfterDelay(25,()->{h.assertTrue(Math.abs(p.getAttributeValue(Attributes.SCALE)-.34)<.001,"fourth parlour has native one-third scale");f.body(f.base(LabyrinthPlace.NESTED_ROOMS),.5,0,-38.5,.34,"actual shrunken reader exit");p.teleportTo(p.server.overworld(),0,90,0,0,0);p.hasChangedDimension();HazardVariety.onArrive(p,LabyrinthPlace.JUNCTION);});h.runAfterDelay(45,()->h.assertTrue(p.getAttributeValue(Attributes.SCALE)>.34&&p.getAttributeValue(Attributes.SCALE)<1,"leaving restores scale gradually"));h.runAfterDelay(95,()->{h.assertTrue(p.getAttribute(Attributes.SCALE).getModifier(HazardVariety.SCALE)==null&&p.getAttributeValue(Attributes.SCALE)==1,"the scale lease is completely removed after three seconds");h.succeed();});});}
    @AfterBatch(batch="hazard_nested") public static void nestedDone(ServerLevel l){close();}
    /** 0.4.259 (owner: "even shrunk down, a player is still too small to enter this place"): a reader walks the whole way, door, two arches and the skirting gap, with ordinary steps, gravity and collision, getting smaller as they go. */
    @GameTest(template="empty",batch="hazard_nested_walk",timeoutTicks=2400) public static void aReaderWalksThroughEveryParlourAndOutUnderTheSkirting(GameTestHelper h){
        var f=new Fixture(h);var p=f.player("nested_walker",LabyrinthPlace.NESTED_ROOMS);var b=f.base(LabyrinthPlace.NESTED_ROOMS);int[] stuck={0};double[] best={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the parlours are resident")).thenExecute(()->{f.at(p,LabyrinthPlace.NESTED_ROOMS,.5,0,-2.5);p.setNoGravity(false);})
            .thenWaitUntil(()->{
                var aim=new Vec3(b.getX()+.5,p.getY(),b.getZ()-41.5).subtract(p.position());var step=aim.multiply(1,0,1).normalize().scale(.12);
                double vertical=p.onGround()?0:(p.getDeltaMovement().y-.08)*.98;var v=new Vec3(step.x,vertical,step.z);p.setDeltaMovement(v);p.move(MoverType.SELF,v);if(p.verticalCollision)p.setDeltaMovement(step.x,0,step.z);
                double z=p.getZ()-b.getZ();if(z<best[0]-.01){best[0]=z;stuck[0]=0;}else stuck[0]++;
                h.assertTrue(stuck[0]<100,"stuck at depth "+String.format("%.2f",z)+" at scale "+String.format("%.2f",p.getAttributeValue(Attributes.SCALE)));
                h.assertTrue(z<-40,"walking in: depth "+String.format("%.2f",z)+" at scale "+String.format("%.2f",p.getAttributeValue(Attributes.SCALE)));})
            .thenSucceed();}
    @AfterBatch(batch="hazard_nested_walk") public static void nestedWalkDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_count",timeoutTicks=2400) public static void onlyTheSeventhActualOrderedLandingOpensAndPeersKeepTheirOwnCount(GameTestHelper h){var f=new Fixture(h);var p=f.player("stairs_counter",LabyrinthPlace.COUNTING_STAIR);var peer=f.player("stairs_peer",LabyrinthPlace.COUNTING_STAIR);var place=LabyrinthPlace.COUNTING_STAIR;int stack=f.d().returnDepth(p.getUUID());
        f.ready(()->{
        for(int i=1;i<=7;i++){final int landing=i;h.runAfterDelay(15+i*20,()->{var at=HazardMaps.landing(landing);f.at(p,place,.5,at.getY(),at.getZ());});}
        h.runAfterDelay(190,()->{h.assertTrue(f.own(p,place).getInt("Landings")==7&&f.own(peer,place).getInt("Landings")==0,"only actual personal landings are counted");h.assertTrue(!HazardVariety.blocksDoor(p,f.door(place,6)),"the personally counted seventh door is real");h.assertTrue(HazardVariety.blocksDoor(peer,f.door(place,6)),"another reader cannot borrow the count");h.assertTrue(f.d().returnDepth(p.getUUID())==stack,"loop gates never change the route stack");for(int i=1;i<=7;i++)h.assertTrue(HazardBlock.is(f.level.getBlockState(f.base(place).offset(5,i*2+1,-4-i*6)),HazardBlock.Kind.NUMBER_FOUR),"all seven physical plaques read four");h.succeed();});});}
    @AfterBatch(batch="hazard_count") public static void countDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_duplicates",timeoutTicks=100) public static void theRoomMissingItsClockAloneHasARealDoorAndWrongDoorsKeepTheMap(GameTestHelper h){var f=new Fixture(h);var p=f.player("duplicate_reader",LabyrinthPlace.DUPLICATE_ROOMS);var place=LabyrinthPlace.DUPLICATE_ROOMS;var b=f.base(place);int missing=HazardMaps.missingRoom(b),stack=f.d().returnDepth(p.getUUID());for(int i=0;i<3;i++){h.assertTrue(f.level.getBlockState(b.offset(6,0,-13-i*14)).isAir()==(i==missing),"only one otherwise identical room omits its clock");h.assertTrue(HazardVariety.blocksDoor(p,f.door(place,i))==(i!=missing),"the missing detail selects the physical room's true door");}h.assertTrue(f.d().returnDepth(p.getUUID())==stack,"wrong doors keep every saved return exact");h.succeed();}
    @AfterBatch(batch="hazard_duplicates") public static void duplicatesDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_mirror",timeoutTicks=100) public static void mirrorIsRecipientPrivateAndTheWrongDoorOnlyLoopsThatReader(GameTestHelper h){var f=new Fixture(h);var p=f.player("mirror_a",LabyrinthPlace.MIRROR_HALL);var peer=f.player("mirror_b",LabyrinthPlace.MIRROR_HALL);f.at(p,LabyrinthPlace.MIRROR_HALL,0,0,-36);f.at(peer,LabyrinthPlace.MIRROR_HALL,2,0,-35);h.runAfterDelay(30,()->{int real=f.own(p,LabyrinthPlace.MIRROR_HALL).getInt("MirrorDoor");var before=peer.position();h.assertTrue(HazardVariety.blocksDoor(p,f.door(LabyrinthPlace.MIRROR_HALL,(real+1)%3))&&peer.position().equals(before),"a false mirror door moves only its reader");h.assertTrue(!HazardVariety.blocksDoor(p,f.door(LabyrinthPlace.MIRROR_HALL,real)),"the reflection's selected door is real");h.assertTrue(f.level.getEntitiesOfClass(NovelActor.class,new AABB(f.base(LabyrinthPlace.MIRROR_HALL)).inflate(60)).isEmpty(),"no server-side reflection leaks to other clients");h.succeed();});}
    @AfterBatch(batch="hazard_mirror") public static void mirrorDone(ServerLevel l){close();}
    /**
     * 0.4.592, the owner's playtest: "reflection isn't rendered properly in reflection room". The hall's wall is one true mirror now,
     * hung from one block, with nothing built behind it. What the server keeps of it is how late the glass runs for each reader, by
     * their own visit, and where they are shown standing once they are near the doors. What the glass draws is the client's: the
     * two-client look in the notes.
     */
    @GameTest(template="empty",batch="hazard_mirror_glass",timeoutTicks=2400) public static void theMirrorHallsWallIsOneGlassAndRunsLateByEachReadersOwnVisit(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.MIRROR_HALL;var p=f.player("glass_reader",place);var peer=f.player("glass_peer",place);var b=f.base(place);var room=place.room();
        final long[] began={0};final int[] door={0};
        f.ready(()->{
            int carried=0;
            for(int z=room.minZ()+1;z<=-1;z++)for(int y=0;y<room.maxY();y++){var at=b.offset(HazardMaps.MIRROR_X,y,z);var s=f.level.getBlockState(at);
                h.assertTrue(HazardBlock.is(s,HazardBlock.Kind.MIRROR_GLASS),"the whole wall is glass, floor to ceiling and end to end: "+at.subtract(b));
                boolean carries=HazardBlock.mirrorAnchor(s);if(carries)carried++;
                h.assertTrue(carries==(f.level.getBlockEntity(at) instanceof HazardBlock.MirrorWall),"only the block that carries the glass has a glass to draw: "+at.subtract(b));}
            h.assertTrue(carried==1&&HazardBlock.mirrorAnchor(f.level.getBlockState(b.offset(HazardMaps.MIRROR_X,0,-1))),"one block carries the glass: the lowest, at the entrance end");
            for(int x=room.minX();x<HazardMaps.MIRROR_X;x++)for(int y=0;y<room.maxY();y++)for(int z=room.minZ();z<=0;z++){var s=f.level.getBlockState(b.offset(x,y,z));
                h.assertTrue(!(s.getBlock() instanceof DoorBlock)&&!(s.getBlock() instanceof StairBlock)&&!HazardBlock.is(s,HazardBlock.Kind.HEAT_LAMP),"nothing is set out behind the glass: no second hall's doors, lamps or seats: "+new BlockPos(x,y,z)+" "+s);}
            int near=0;for(int z=room.minZ()+1;z<=-1;z++)if(HazardBlock.is(f.level.getBlockState(b.offset(HazardMaps.MIRROR_LAMP_X,HazardMaps.underCeiling(place),z)),HazardBlock.Kind.HEAT_LAMP))near++;
            h.assertTrue(near==4,"a row of lamps hangs by the glass, so a reader who walks up to it is lit in it: "+near);
            // A visit begins here, whatever the fixture's own arrival and the wait for the hall's chunks cost.
            HazardVariety.onArrive(p,place);HazardVariety.onArrive(peer,place);NativeTestPlayers.packets(p);NativeTestPlayers.packets(peer);
            began[0]=h.getTick();door[0]=f.own(p,place).getInt("MirrorDoor");
            h.startSequence()
                .thenWaitUntil(()->{var view=glass(p);h.assertTrue(view!=null,"the hall tells its reader's own client how late their glass runs");
                    h.assertTrue(view.getInt("Delay")==HazardVariety.MIRROR_NEAR&&!view.getBoolean("Answer"),"a reader new to the hall is a second behind in its glass, and nowhere near a door: "+view);
                    h.assertTrue(!view.contains("Yaw")&&!view.contains("Stride"),"nothing of where the reader was is sent: their own client keeps it: "+view);})
                .thenExecute(()->f.at(p,place,.5,0,-36))
                .thenWaitUntil(()->{var view=glass(p);h.assertTrue(view!=null&&view.getBoolean("Answer"),"near the hall's end the glass shows the reader standing at a door");
                    var real=f.door(place,door[0]);
                    h.assertTrue(view.getDouble("X")==real.lower.getX()+.5&&view.getDouble("Y")==b.getY()&&view.getDouble("Z")==real.lower.getZ()+3,"they stand three blocks in front of the door that is really theirs: "+view+" door "+real.lower);
                    h.assertTrue(HazardVariety.mirrorAnswer(b,door[0]).equals(new Vec3(view.getDouble("X"),view.getDouble("Y"),view.getDouble("Z")))&&!HazardVariety.blocksDoor(p,real),"and that door lets them through");
                    var other=glass(peer);h.assertTrue(other==null||!other.getBoolean("Answer"),"a reader still at the entrance is not shown a door because another is near one: "+other);})
                .thenExecute(()->f.at(p,place,.5,0,-10))
                .thenWaitUntil(()->{var view=glass(p);h.assertTrue(view!=null&&!view.getBoolean("Answer"),"walking back up the hall, the reader is in the glass as they were again");})
                .thenWaitUntil(()->{var view=glass(p);h.assertTrue(view!=null&&view.getInt("Delay")==HazardVariety.MIRROR_FAR,"twelve seconds into the visit the glass falls two seconds behind");
                    long took=h.getTick()-began[0];h.assertTrue(took>=HazardVariety.MIRROR_TURN&&took<=HazardVariety.MIRROR_TURN+20,"by this reader's own visit, not the hall's age: "+took+" ticks");})
                // The hall's own clock is far past twelve seconds by now. A reader who comes in again starts a second behind again.
                .thenExecute(()->{h.assertTrue(f.room(place).getLong("Clock")>=HazardVariety.MIRROR_TURN,"the hall itself is older than twelve seconds: "+f.room(place).getLong("Clock"));HazardVariety.onArrive(p,place);f.at(p,place,.5,0,-2.5);NativeTestPlayers.packets(p);})
                .thenWaitUntil(()->{var view=glass(p);h.assertTrue(view!=null,"the hall speaks to a reader who has come in again");
                    h.assertTrue(view.getInt("Delay")==HazardVariety.MIRROR_NEAR,"each visit begins a second behind, however old the hall is: "+view);})
                .thenSucceed();
        });}
    /** What the mirror hall has last told this reader's client about its glass, of everything sent since this was last asked. */
    private static CompoundTag glass(ServerPlayer p){CompoundTag last=null;for(var packet:NativeTestPlayers.packets(p))if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket custom&&custom.payload() instanceof HazardViewPayload view&&view.mode()==1)last=view.view();return last;}
    @AfterBatch(batch="hazard_mirror_glass") public static void mirrorGlassDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_quiet",timeoutTicks=650) public static void realSculkVibrationsFillASharedMeterAndTheHarmlessSweepReturnsEveryPassedReader(GameTestHelper h){var f=new Fixture(h);var p=f.player("quiet_noisy",LabyrinthPlace.QUIET_HALL);var peer=f.player("quiet_peer",LabyrinthPlace.QUIET_HALL);f.at(p,LabyrinthPlace.QUIET_HALL,.5,0,-33);f.at(peer,LabyrinthPlace.QUIET_HALL,2,0,-30);var before=p.getHealth();
        for(int n=0;n<6;n++)h.runAfterDelay(25+n*50,()->f.level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.STEP,p.position(),net.minecraft.world.level.gameevent.GameEvent.Context.of(p)));
        h.runAfterDelay(370,()->{h.assertTrue(f.room(LabyrinthPlace.QUIET_HALL).getInt("Generation")>0,"real sensor activations start a shared sweep");h.assertTrue(p.getZ()-f.base(LabyrinthPlace.QUIET_HALL).getZ()>-4&&peer.getZ()-f.base(LabyrinthPlace.QUIET_HALL).getZ()>-4,"the harmless native walker has passed and returned both readers");h.assertTrue(p.getHealth()==before,"the walker never attacks or damages readers");h.succeed();});}
    @AfterBatch(batch="hazard_quiet") public static void quietDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_listing",timeoutTicks=2400) public static void nativeListingSlidesDroppedItemsAndCrouchingOrHoldingTheRailStopsTheReader(GameTestHelper h){var f=new Fixture(h);var p=f.player("ship_reader",LabyrinthPlace.LISTING_HALL);f.at(p,LabyrinthPlace.LISTING_HALL,0,0,-18);p.setShiftKeyDown(true);var b=f.base(LabyrinthPlace.LISTING_HALL);final ItemEntity[] dropped={null};
        // The list is a sine on the hall's own occupied clock (a 600-tick swing), which starts once its chunks and entity sections are loaded
        // and may already be partway through a swing; drop the item early in a rising half, so it is still rising when the drift is measured.
        h.startSequence().thenWaitUntil(()->{long swing=Math.floorMod(f.room(LabyrinthPlace.LISTING_HALL).getLong("Clock"),600);h.assertTrue(swing>=20&&swing<=150,"wait for the listing hall's clock to start a rising swing: "+swing);}).thenExecute(()->{dropped[0]=new ItemEntity(f.level,b.getX()+.5,b.getY()+1,b.getZ()-18.5,new ItemStack(Items.PAPER));dropped[0].setNoGravity(true);dropped[0].setDeltaMovement(Vec3.ZERO);dropped[0].setPickUpDelay(100);h.assertTrue(f.level.addFreshEntity(dropped[0]),"a real dropped item registers in the occupied corridor");var item=dropped[0];
        h.runAfterDelay(55,()->{h.assertTrue(item.getX()>b.getX()+.6,"native dropped items drift with the listing corridor");h.assertTrue(Math.abs(p.getDeltaMovement().x)<.01,"crouching holds the reader against the list");p.setShiftKeyDown(false);var at=b.offset(2,0,-18);f.at(p,LabyrinthPlace.LISTING_HALL,1.5,0,-18);HazardVariety.rail(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.WEST,at,false)));});
        h.runAfterDelay(70,()->{h.assertTrue(Math.abs(p.getDeltaMovement().x)<.01,"a native rail interaction holds footing");h.succeed();});});}
    @AfterBatch(batch="hazard_listing") public static void listingDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_listing_grip",timeoutTicks=2400)
    public static void aListingHallRailHoldsOnlyItsReaderWithinReachWhileItStillStands(GameTestHelper h){railAnchor(h,LabyrinthPlace.LISTING_HALL);}
    @AfterBatch(batch="hazard_listing_grip") public static void listingGripDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_gravity_grip",timeoutTicks=2400)
    public static void aTurningGravityRailAlsoLetsGoWhenItsReaderWalksAway(GameTestHelper h){railAnchor(h,LabyrinthPlace.TURNING_GRAVITY);}
    @AfterBatch(batch="hazard_gravity_grip") public static void gravityGripDone(ServerLevel l){close();}
    private static void railAnchor(GameTestHelper h,LabyrinthPlace place){
        var f=new Fixture(h);var p=f.player("rail_reader",place);var peer=f.player("rail_peer",place);var b=f.base(place);var l=f.level;
        boolean listing=place==LabyrinthPlace.LISTING_HALL;
        var at=b.offset(listing?2:11,0,listing?-18:-6);double nearX=listing?1.5:10.5,farX=nearX-3,z=listing?-18:-5.5;
        f.at(p,place,nearX,0,z);f.at(peer,place,farX,0,z);
        final long[] heldAt={0};
        Runnable grip=()->{var event=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.WEST,at,false));HazardVariety.rail(event);h.assertTrue(event.isCanceled(),"the actual nearby rail accepts the reader's hand");heldAt[0]=h.getTick();};
        h.startSequence().thenWaitUntil(()->{long clock=f.room(place).getLong("Clock");h.assertTrue(clock>=40&&clock<=140,"a loaded room's first sustained pull: "+clock);})
            .thenExecute(()->{p.setDeltaMovement(Vec3.ZERO);peer.setDeltaMovement(Vec3.ZERO);grip.run();})
            .thenIdle(10).thenExecute(()->{
                h.assertTrue(Math.abs(p.getDeltaMovement().x)<.01&&peer.getDeltaMovement().x>.01,"holding the rail secures only that reader, not their peer");
                f.at(p,place,farX,0,z);
            }).thenWaitUntil(()->h.assertTrue(p.getDeltaMovement().x>.01,"walking beyond reach releases the grip before its forty-tick lease expires"))
            .thenExecute(()->{h.assertTrue(h.getTick()-heldAt[0]<40,"walking away must release the grip before ordinary expiry");f.at(p,place,nearX,0,z);})
            .thenWaitUntil(()->h.assertTrue(p.getDeltaMovement().x>.01,"returning within reach still requires taking hold again"))
            .thenExecute(()->{h.assertTrue(h.getTick()-heldAt[0]<40,"a released grip cannot silently return within the old lease");f.at(p,place,nearX,0,z);grip.run();})
            .thenIdle(5).thenExecute(()->{
                h.assertTrue(Math.abs(p.getDeltaMovement().x)<.01,"the same real rail can be gripped again");
                l.setBlock(at,Blocks.AIR.defaultBlockState(),2);
            }).thenWaitUntil(()->h.assertTrue(p.getDeltaMovement().x>.01,"a removed rail no longer holds the reader"))
            .thenExecute(()->{h.assertTrue(h.getTick()-heldAt[0]<40,"removing the rail must release the grip before ordinary expiry");p.setShiftKeyDown(true);p.setDeltaMovement(Vec3.ZERO);})
            .thenIdle(5).thenExecute(()->h.assertTrue(Math.abs(p.getDeltaMovement().x)<.01,"crouching remains an independent way to secure footing"))
            .thenSucceed();
    }
    @GameTest(template="empty",batch="hazard_receding",timeoutTicks=2400) public static void backingAwayBringsTheActualDoorIntoReachWithoutChangingItsSavedDeal(GameTestHelper h){var f=new Fixture(h);var p=f.player("receding_reader",LabyrinthPlace.RECEDING_HALL);var b=f.base(LabyrinthPlace.RECEDING_HALL);f.at(p,LabyrinthPlace.RECEDING_HALL,.5,0,-10);var door=f.door(LabyrinthPlace.RECEDING_HALL,0);f.d().deal(p.getUUID(),door,LabyrinthPlace.JUNCTION.id(),false);var saved=f.d().deal(p.getUUID(),door);final int[] phase={1},away={-34};
        f.ready(()->{
        p.setYRot(180);h.onEachTick(()->{if(phase[0]==2&&p.position().distanceTo(f.door(LabyrinthPlace.RECEDING_HALL,0).lower.getCenter())<3.1)phase[0]=0;if(phase[0]>0)p.moveTo(p.getX(),p.getY(),p.getZ()+(phase[0]==1?-.08:.08));});
        h.runAfterDelay(65,()->{away[0]=f.room(LabyrinthPlace.RECEDING_HALL).getInt("DoorZ");h.assertTrue(away[0]<-34,"walking at the far door physically recedes it");phase[0]=2;p.setYRot(180);});
        h.runAfterDelay(195,()->{phase[0]=0;var current=f.door(LabyrinthPlace.RECEDING_HALL,0);h.assertTrue(current.lower.getZ()-b.getZ()>away[0]&&p.position().distanceTo(current.lower.getCenter())<4.5,"walking backwards brings the real door close enough to use");h.assertTrue(f.level.getBlockState(current.lower).getBlock() instanceof DoorBlock&&saved.equals(f.d().deal(p.getUUID(),current)),"the physical moving door keeps its stable saved destination");h.succeed();});});}
    @AfterBatch(batch="hazard_receding") public static void recedingDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_sconce",timeoutTicks=2400) public static void theOnlySconceFollowsTheWarmTorchWhileColdPortableLightsDie(GameTestHelper h){var f=new Fixture(h);var p=f.player("sconce_reader",LabyrinthPlace.LAST_SCONCE);var b=f.base(LabyrinthPlace.LAST_SCONCE);var warm=b.offset(8,0,-34);var cold=b.offset(-8,0,-34);var ceiling=b.offset(-8,4,-1);f.level.setBlock(warm,Blocks.TORCH.defaultBlockState(),3);f.level.setBlock(cold,Blocks.SOUL_TORCH.defaultBlockState(),3);
        f.ready(()->{
        h.runAfterDelay(180,()->{h.assertTrue(f.level.getBlockState(warm).is(Blocks.TORCH)&&f.level.getBlockState(cold).isAir(),"the far wall's warm anchor survives while the cold portable flame expires");h.assertTrue(HazardBlock.is(f.level.getBlockState(b.offset(8,2,-34)),HazardBlock.Kind.SCONCE)&&f.level.getBlockState(b.offset(-8,2,-7)).isAir(),"the one native sconce follows a warm flame at the room's far edge");f.level.setBlock(ceiling,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),3);});
        h.runAfterDelay(350,()->{h.assertTrue(f.level.getBlockState(ceiling).is(Blocks.LANTERN)&&f.level.getBlockState(warm).isAir(),"the stronger ceiling lantern becomes the anchor and the weaker torch expires");h.assertTrue(HazardBlock.is(f.level.getBlockState(b.offset(-8,2,-1)),HazardBlock.Kind.SCONCE)&&f.level.getBlockState(b.offset(8,2,-34)).isAir(),"the sconce reaches the ceiling anchor at the entrance edge");f.level.setBlock(ceiling,Blocks.AIR.defaultBlockState(),3);f.level.setBlock(cold,Blocks.SOUL_TORCH.defaultBlockState(),3);});
        h.runAfterDelay(520,()->{h.assertTrue(f.level.getBlockState(cold).isAir()&&HazardBlock.is(f.level.getBlockState(b.offset(-8,2,-1)),HazardBlock.Kind.SCONCE),"cold flames also expire when there is no warm anchor, leaving the one sconce");h.succeed();});});}
    @AfterBatch(batch="hazard_sconce") public static void sconceDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="hazard_pressure",timeoutTicks=2400) public static void cornerPressureCostsHealthButNeverClosesOnAReaderOrTakesTheirLastThreeHearts(GameTestHelper h){var f=new Fixture(h);var p=f.player("pressure_reader",LabyrinthPlace.CORNER_PRESSURE);var b=f.base(LabyrinthPlace.CORNER_PRESSURE);f.at(p,LabyrinthPlace.CORNER_PRESSURE,1.15,0,-11.5);p.setHealth(10);h.onEachTick(()->p.moveTo(b.getX()+1.15,b.getY(),b.getZ()-11.5));
        // 0.4.836: what hurts them comes with a jolt of the game's own; every other time the walls press, it is added to their own step.
        int[] pressed={0,0};h.onEachTick(()->{boolean hurt=p.hurtMarked;var told=Carried.told(p);if(!told.added().isEmpty()&&!hurt&&told.whole()==0)pressed[0]++;});
        h.runAfterDelay(200,()->{h.assertTrue(p.getHealth()<10&&p.getHealth()>=6,"native compression retains its health cost and three-heart floor");h.assertTrue(pressed[0]>0,"the walls press whoever stands between them along, and leave them their own steps");h.assertTrue(f.level.getBlockState(b.offset(1,0,-12)).isAir()&&f.level.noCollision(p,p.getBoundingBox()),"the closing native cells remain clear around an occupied reader");for(var at:HazardMaps.pressureRoute())f.body(b,at.getX()+.5,0,at.getZ()+.5,1,"the retreat lane around the corner after compression at "+at);h.succeed();});}
    @AfterBatch(batch="hazard_pressure") public static void pressureDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="return_air",timeoutTicks=2400)
    public static void returnAirPullsAnExposedReaderWhileASecondBraces(GameTestHelper h){
        var f=new Fixture(h);
        var place=LabyrinthPlace.RETURN_AIR;
        var reader=f.player("air_exposed",place);
        var peer=f.player("air_braced",place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"return air is loaded"))
                .thenExecute(()->{
                    f.at(reader,place,.5,0,-8.5);
                    f.at(peer,place,1.5,0,-8.5);
                    peer.setShiftKeyDown(true);
                })
                .thenWaitUntil(()->h.assertTrue(reader.getDeltaMovement().x>.1,"the open floor pulls toward the first grille"))
                .thenExecute(()->Carried.byTheirOwnSteps(h,reader,"the draft")).thenIdle(1)
                .thenExecute(()->h.assertTrue(Math.abs(peer.getDeltaMovement().x)<.01&&reader.getHealth()==20,
                        "crouching anchors the peer and the draft costs ground"))
                .thenSucceed();
    }
    @AfterBatch(batch="return_air") public static void returnAirDone(ServerLevel level){close();}

    @GameTest(template="empty",batch="settling_cellar",timeoutTicks=2400)
    public static void sharedWearOpensOnlyTheLoadedFloorPanel(GameTestHelper h){
        var f=new Fixture(h);
        var place=LabyrinthPlace.SETTLING_CELLAR;
        var reader=f.player("cellar_runner",place);
        var peer=f.player("cellar_bank",place);
        var base=f.base(place);
        var seam=base.offset(1,-1,-8);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the settling cellar is loaded"))
                .thenExecute(()->{
                    f.at(reader,place,1.5,0,-8.5);
                    reader.setSprinting(true);
                    f.at(peer,place,4.5,0,-8.5);
                })
                .thenWaitUntil(()->h.assertTrue(f.level.getBlockState(seam).isAir(),"a loaded panel gives way"))
                .thenExecute(()->{
                    h.assertTrue(f.level.getBlockState(base.offset(-1,-1,-8)).is(Blocks.CRACKED_STONE_BRICKS)
                            &&f.level.getBlockState(base.offset(0,-1,-8)).is(Blocks.STRIPPED_DARK_OAK_WOOD)
                            &&f.level.getBlockState(base.offset(4,-1,-8)).is(Blocks.DARK_OAK_PLANKS),
                            "the facing panel, joist and bank stay in place for everyone");
                    f.body(base,1.5,-4,-8.5,1,"the bottom of the catch bay");
                }).thenSucceed();
    }
    @AfterBatch(batch="settling_cellar") public static void settlingCellarDone(ServerLevel level){close();}

    /**
     * 0.4.385, the still light (docs/STILL_LIGHT_0_4_385.md): the room is built as its plan says; its lamps come up only while a
     * reader holds still and go out a breath after they move; in the dark a dusty board gives way under a moving reader and the
     * worn way never does; a friend holding still lights the room for someone walking; the board is back once nobody is there; and
     * a torch will not stay alight, though anything else may be set down.
     */
    @GameTest(template="empty",batch="still_light",timeoutTicks=2400)
    public static void theStillLightLightsForStillnessAndItsDustyBoardsGiveInTheDark(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.STILL_LIGHT;var walker=f.player("still_walker",place);var b=f.base(place);
        final ServerPlayer[] friend={null};final int[] step={0};
        java.util.function.BiConsumer<ServerPlayer,double[]> hold=(p,at)->{f.at(p,place,at[0],0,at[1]);p.setOnGround(true);};
        java.util.function.BiConsumer<Integer,Integer> walk=(x,z)->{f.at(walker,place,x+.5+(step[0]++%2==0?.2:-.2),0,z+.5);walker.setOnGround(true);};
        java.util.function.IntPredicate lamps=stage->TrialRooms.LAMP_Z.stream().allMatch(z->TrialBlock.is(f.level.getBlockState(b.offset(0,3,z)),TrialBlock.Kind.STILL_LAMP,stage));
        java.util.function.IntSupplier gone=()->{int n=0;for(int z=TrialRooms.FIELD_FAR;z<=TrialRooms.FIELD_NEAR;z++)for(int x=-TrialRooms.HALF;x<=TrialRooms.HALF;x++)if(TrialBlock.is(f.level.getBlockState(b.offset(x,-1,z)),TrialBlock.Kind.STILL_BOARD,1))n++;return n;};
        var board=b.offset(-4,-1,-10);var held=b.offset(-4,-1,-20);var landing=new double[]{.5,-1.5};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the still light is loaded"))
                .thenExecute(()->{
                    for(int z=TrialRooms.FIELD_FAR;z<=TrialRooms.FIELD_NEAR;z++)for(int x=-TrialRooms.HALF;x<=TrialRooms.HALF;x++){
                        var s=f.level.getBlockState(b.offset(x,-1,z));
                        if(TrialRooms.stairWell(x,z))h.assertTrue(s.isAir(),"the well over the steps is open at "+x+","+z);
                        else if(TrialRooms.onWay(x,z))h.assertTrue(s.is(TrialRegistry.material("still_path")),"the worn way at "+x+","+z);
                        else h.assertTrue(TrialBlock.is(s,TrialBlock.Kind.STILL_BOARD,0),"a dusty board at "+x+","+z);
                        if(!TrialRooms.stairWell(x,z))f.body(b,x+.5,-3,z+.5,1,"standing room in the trough under "+x+","+z);
                    }
                    var way=TrialRooms.wayInOrder();
                    h.assertTrue(way.getFirst().getZ()==TrialRooms.FIELD_NEAR&&way.getLast().getZ()==TrialRooms.FIELD_FAR,"the way runs from the entry landing to the far one");
                    for(int i=1;i<way.size();i++)h.assertTrue(way.get(i).distManhattan(way.get(i-1))==1,"the way is one unbroken walk at "+way.get(i));
                    f.body(b,3.5,-2,-3.5,1,"the first step up out of the trough");f.body(b,3.5,-1,-2.5,1,"the second step up");
                    f.body(b,3.5,0,-1.5,1,"the entry landing above the steps");f.body(b,.5,0,-42.5,1,"the far landing");
                    // 0.4.403: and a way up against each side wall partway down, so a reader who falls can climb back out where they are.
                    f.body(b,4.5,-2,-16.5,1,"the east way up's first step");f.body(b,4.5,-1,-15.5,1,"its second step, under its hole");
                    f.body(b,-3.5,-2,-28.5,1,"the west way up's first step");f.body(b,-3.5,-1,-27.5,1,"its second step, under its hole");
                    h.assertTrue(TrialRooms.stairWell(4,-16)&&TrialRooms.stairWell(-4,-28)&&f.level.getBlockState(b.offset(4,-3,-18)).is(Blocks.LIGHT),"each way up shows a faint glow at its foot");
                    h.assertTrue(f.level.getBlockState(b.offset(0,0,TrialRooms.FAR_WALL)).getBlock() instanceof DoorBlock,"the far door stands in the end wall");
                    for(int z:TrialRooms.LAMP_Z)h.assertTrue(TrialBlock.is(f.level.getBlockState(b.offset(0,3,z)),TrialBlock.Kind.STILL_LAMP,0)
                            &&TrialRegistry.isMaterial(f.level.getBlockState(b.offset(0,4,z))),"a dark lamp hangs from the ceiling at "+z);
                    h.assertTrue(TrialMarks.kind(place)==place&&HazardVariety.tier(place)==1&&LabyrinthPacing.physicalTrial(place),"a first-tier physical trial, and a mark of its own");
                    hold.accept(walker,landing);
                })
                .thenExecuteFor(TrialRooms.STILL+4,()->hold.accept(walker,landing))
                .thenWaitUntil(()->{h.assertTrue(lamps.test(1),"holding still brings every lamp up");
                    h.assertTrue(f.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,b.offset(-4,0,-20))>=8,"and the middle of the room can be seen");})
                .thenExecuteFor(TrialRooms.FADE+TrialRooms.GIVE+4,()->walk.accept(-4,-10))
                .thenExecute(()->{
                    h.assertTrue(lamps.test(0),"moving puts the lamps out a breath later");
                    h.assertTrue(TrialBlock.is(f.level.getBlockState(board),TrialBlock.Kind.STILL_BOARD,1)&&gone.getAsInt()==1,"the dusty board under a reader in the dark gives way, and only that one");
                    f.body(b,-3.5,-3,-9.5,1,"the trough the reader falls into");
                })
                .thenExecuteFor(12,()->walk.accept(2,-10))
                .thenExecute(()->{
                    h.assertTrue(gone.getAsInt()==1&&f.level.getBlockState(b.offset(2,-1,-10)).is(TrialRegistry.material("still_path")),"the worn way holds in the dark");
                    friend[0]=f.player("still_friend",place);hold.accept(friend[0],landing);hold.accept(walker,new double[]{2.5,-9.5});
                })
                .thenExecuteFor(TrialRooms.STILL+2,()->{hold.accept(friend[0],landing);hold.accept(walker,new double[]{2.5,-9.5});})
                .thenExecute(()->h.assertTrue(lamps.test(1),"the lamps are up"))
                .thenExecuteFor(20,()->{hold.accept(friend[0],landing);walk.accept(-4,-20);})
                .thenExecute(()->{
                    h.assertTrue(lamps.test(1)&&TrialBlock.is(f.level.getBlockState(held),TrialBlock.Kind.STILL_BOARD,0),"while a friend holds still, a dusty board holds for someone walking on it");
                    hold.accept(walker,landing);
                })
                .thenWaitUntil(()->h.assertTrue(gone.getAsInt()==0,"the board that gave is back once nobody is where it was"))
                .thenExecute(()->{
                    var at=b.offset(1,0,-1);
                    // The House lets a reader set a torch down almost anywhere (LabyrinthLighting); here it goes out.
                    h.assertTrue(LabyrinthLighting.allowsPlacing(f.level,at,Blocks.TORCH.defaultBlockState()),"the House's own rule would let a torch be set down here");
                    f.level.setBlock(at,Blocks.TORCH.defaultBlockState(),3);
                    var torch=new net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent(net.neoforged.neoforge.common.util.BlockSnapshot.create(f.level.dimension(),f.level,at),Blocks.AIR.defaultBlockState(),walker);
                    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(torch);
                    f.level.setBlock(at,Blocks.AIR.defaultBlockState(),3);
                    h.assertTrue(torch.isCanceled(),"but a torch will not stay alight in the still light");
                }).thenSucceed();
    }
    @AfterBatch(batch="still_light") public static void stillLightDone(ServerLevel level){close();}

    /**
     * 0.4.386, the soft floor (docs/SOFT_FLOOR_0_4_386.md): the room is built as its plan says, with beams to crouch under and
     * half-walls to wind past; a square under a reader who stands still sinks a little, then more, and gives way at two seconds; a
     * reader who keeps walking never sinks one past its first stage; two on one square sink it twice as fast; and every square is
     * back once nobody is on it.
     */
    @GameTest(template="empty",batch="soft_floor",timeoutTicks=2400)
    public static void theSoftFloorGivesUnderAPauseAndHoldsAReaderWhoKeepsMoving(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.SOFT_FLOOR;var b=f.base(place);
        java.util.function.BiConsumer<ServerPlayer,double[]> hold=(p,at)->{f.at(p,place,at[0],0,at[1]);p.setOnGround(true);};
        var landing=new double[]{.5,-1.5};var still=b.offset(-2,-1,-6);var shared=b.offset(1,-1,-20);
        final ServerPlayer[] who=new ServerPlayer[4];final long[] at={0};final double[] walked={-5.5};
        for(int i=0;i<4;i++)who[i]=f.player("soft_reader_"+i,place);
        java.util.function.Function<BlockPos,Integer> stageAt=pos->{var s=f.level.getBlockState(pos);return TrialBlock.is(s,TrialBlock.Kind.SOFT_PLATE)?s.getValue(TrialBlock.STAGE):-1;};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the soft floor is loaded"))
                .thenExecute(()->{
                    for(var p:who)hold.accept(p,landing);
                    for(int z=TrialRooms.SOFT_FAR;z<=TrialRooms.SOFT_NEAR;z++)for(int x=-TrialRooms.SOFT_HALF;x<=TrialRooms.SOFT_HALF;x++){
                        var s=f.level.getBlockState(b.offset(x,-1,z));
                        if(TrialRooms.softWell(x,z))h.assertTrue(s.isAir(),"the well over the steps is open at "+x+","+z);
                        else if(TrialRooms.halfWall(x,z))h.assertTrue(s.is(TrialRegistry.material("soft_wall"))&&f.level.getBlockState(b.offset(x,3,z)).is(TrialRegistry.material("soft_wall")),"a half-wall stands at "+x+","+z);
                        else h.assertTrue(TrialBlock.is(s,TrialBlock.Kind.SOFT_PLATE,0),"a firm square at "+x+","+z);
                        if(!TrialRooms.softWell(x,z))f.body(b,x+.5,-3,z+.5,1,"standing room in the passage under "+x+","+z);
                    }
                    // 0.4.403: a way up against each side wall partway down the passage.
                    f.body(b,3.5,-2,-19.5,1,"the east way up's first step");f.body(b,3.5,-1,-18.5,1,"its second step, under its hole");
                    f.body(b,-2.5,-2,-31.5,1,"the west way up's first step");f.body(b,-2.5,-1,-30.5,1,"its second step, under its hole");
                    for(int z:TrialRooms.BEAM_Z)for(int x=-TrialRooms.SOFT_HALF;x<=TrialRooms.SOFT_HALF;x++){
                        h.assertTrue(TrialBlock.is(f.level.getBlockState(b.offset(x,1,z)),TrialBlock.Kind.SOFT_BEAM),"a beam across the room at "+x+","+z);
                        f.body(b,x+.5,0,z+.5,1.5/1.8,"room to crouch under the beam at "+x+","+z);
                        h.assertTrue(!f.level.noCollision(null,new AABB(b.getX()+x+.2,b.getY()+.005,b.getZ()+z+.2,b.getX()+x+.8,b.getY()+1.8,b.getZ()+z+.8)),"but not to walk upright under it at "+x+","+z);
                    }
                    f.body(b,2.5,0,-15.5,1,"the way past the first half-wall");f.body(b,-1.5,0,-27.5,1,"the way past the second, on the other side");
                    f.body(b,2.5,-2,-3.5,1,"the first step up out of the passage");f.body(b,2.5,-1,-2.5,1,"the second step up");f.body(b,.5,0,-40.5,1,"the far landing");
                    h.assertTrue(f.level.getBlockState(b.offset(0,0,TrialRooms.SOFT_FAR_WALL)).getBlock() instanceof DoorBlock,"the far door stands in the end wall");
                    for(int z:TrialRooms.SOFT_LAMP_Z)h.assertTrue(TrialBlock.is(f.level.getBlockState(b.offset(0,3,z)),TrialBlock.Kind.STILL_LAMP,1)&&TrialRegistry.isMaterial(f.level.getBlockState(b.offset(0,4,z))),"a lit lamp hangs from the ceiling at "+z);
                    h.assertTrue(TrialMarks.kind(place)==place&&HazardVariety.tier(place)==1&&LabyrinthPacing.physicalTrial(place),"a first-tier physical trial, and a mark of its own");
                    hold.accept(who[0],new double[]{-1.5,-5.5});at[0]=h.getTick();
                })
                .thenExecuteFor(TrialRooms.SINK-4,()->{})
                .thenExecute(()->h.assertTrue(stageAt.apply(still)==0,"a moment's standing does nothing yet"))
                .thenWaitUntil(()->h.assertTrue(stageAt.apply(still)==1,"the square sinks a little"))
                .thenWaitUntil(()->h.assertTrue(stageAt.apply(still)==2,"then more"))
                .thenWaitUntil(()->h.assertTrue(stageAt.apply(still)==3,"then gives way"))
                .thenExecute(()->{long took=h.getTick()-at[0];
                    h.assertTrue(took>=TrialRooms.DROP-2&&took<=TrialRooms.DROP+6,"at two seconds' standing ("+took+" ticks)");
                    f.body(b,-1.5,-3,-5.5,1,"the passage the reader drops into");hold.accept(who[0],landing);})
                .thenExecuteFor(32,()->{walked[0]-=.22;hold.accept(who[1],new double[]{2.5,walked[0]});})
                .thenExecute(()->{
                    for(int z=-6;z>=-12;z--){int st=stageAt.apply(b.offset(2,-1,z));h.assertTrue(st>=0&&st<=1,"a reader who keeps walking never sinks a square past its first stage (z "+z+": "+st+")");}
                    hold.accept(who[1],landing);hold.accept(who[2],new double[]{1.5,-19.5});hold.accept(who[3],new double[]{1.4,-19.6});at[0]=h.getTick();
                })
                .thenWaitUntil(()->h.assertTrue(stageAt.apply(shared)==3,"two on one square sink it through"))
                .thenExecute(()->{long took=h.getTick()-at[0];
                    h.assertTrue(took<=TrialRooms.DROP/2+6,"twice as fast ("+took+" ticks)");
                    hold.accept(who[2],landing);hold.accept(who[3],landing);})
                .thenWaitUntil(()->{for(int z=TrialRooms.SOFT_FAR;z<=TrialRooms.SOFT_NEAR;z++)for(int x=-TrialRooms.SOFT_HALF;x<=TrialRooms.SOFT_HALF;x++){
                    int st=stageAt.apply(b.offset(x,-1,z));h.assertTrue(st<=0,"every square is back once nobody is on it ("+x+","+z+": "+st+")");}})
                .thenSucceed();
    }
    @AfterBatch(batch="soft_floor") public static void softFloorDone(ServerLevel level){close();}

    /**
     * 0.4.851: whoever has gone through the floor of the still light or the soft floor gets up out of there on their own feet, by each of the ways up (docs/PLAYTEST_NOTES_0_4_403.md): the two abreast beside the entry, and the one
     * against either side wall. Where one has to jump for the first step, a block high, a board or a square had lain two blocks over their feet, and there was no room to. A room built before that is rid of those as soon as nobody is on them.
     */
    @GameTest(template="empty",batch="trial_ways_up",timeoutTicks=2400)
    public static void whoeverGoesThroughAFloorClimbsOutAgainByEveryWayUp(GameTestHelper h){
        var f=new Fixture(h);var kinds=Map.of(LabyrinthPlace.STILL_LIGHT,TrialBlock.Kind.STILL_BOARD,LabyrinthPlace.SOFT_FLOOR,TrialBlock.Kind.SOFT_PLATE);
        // Where one stands before the first step of each.
        var feet=Map.of(LabyrinthPlace.STILL_LIGHT,List.of(new BlockPos(3,-3,-5),new BlockPos(4,-3,-5),new BlockPos(4,-3,-18),new BlockPos(-4,-3,-30)),
                LabyrinthPlace.SOFT_FLOOR,List.of(new BlockPos(2,-3,-5),new BlockPos(3,-3,-5),new BlockPos(3,-3,-21),new BlockPos(-3,-3,-33)));
        var places=List.of(LabyrinthPlace.STILL_LIGHT,LabyrinthPlace.SOFT_FLOOR);var readers=new HashMap<LabyrinthPlace,ServerPlayer>();for(var place:places)readers.put(place,f.player("under_"+place.id(),place));
        // A friend on the landing who holds still, and the lamps are up: the boards beside the steps bear.
        var friend=f.player("still_above",LabyrinthPlace.STILL_LIGHT);f.at(friend,LabyrinthPlace.STILL_LIGHT,.5,0,-1.5);friend.setOnGround(true);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&TrialBlock.is(f.level.getBlockState(f.base(LabyrinthPlace.STILL_LIGHT).offset(0,3,-2)),TrialBlock.Kind.STILL_LAMP,1),"both rooms are loaded, and the still light is lit"));
        for(var place:places){
            var b=f.base(place);var p=readers.get(place);var kind=kinds.get(place);var stood=feet.get(place).get(2);
            for(var foot:feet.get(place))seq=Afoot.walk(h,seq,"up out of "+place.id()+" from "+foot.toShortString(),()->{
                double x=foot.getX()+.5,z=foot.getZ()+.5;f.at(p,place,x,-3,z-3);return new Afoot(p,b).to(x,-3,z).to(x,-2,z+1).to(x,-1,z+2).to(x,0,z+3);});
            seq=seq.thenExecute(()->{for(var foot:feet.get(place))f.level.setBlock(b.offset(foot).above(2),TrialBlock.of(kind),3);f.at(p,place,stood.getX()+.5,0,stood.getZ()+.5);p.setOnGround(true);})
                .thenWaitUntil(()->{for(var foot:feet.get(place))h.assertTrue(foot.equals(stood)||f.level.getBlockState(b.offset(foot).above(2)).isAir(),"in "+place.id()+" the way up is opened over "+foot.toShortString());})
                .thenExecute(()->{h.assertTrue(TrialBlock.is(f.level.getBlockState(b.offset(stood).above(2)),kind),"but not under whoever stands there");f.at(p,place,.5,0,-1.5);})
                .thenWaitUntil(()->h.assertTrue(f.level.getBlockState(b.offset(stood).above(2)).isAir(),"and there too once they have gone"));
        }
        seq.thenSucceed();
    }
    @AfterBatch(batch="trial_ways_up") public static void trialWaysUpDone(ServerLevel level){close();}

    /** Where one stands under each room before the first step against either side wall: one of them is a third of the way down it, the other two thirds. */
    private static final Map<LabyrinthPlace,List<BlockPos>> SIDES=Map.of(LabyrinthPlace.STILL_LIGHT,List.of(new BlockPos(4,-3,-18),new BlockPos(-4,-3,-30)),LabyrinthPlace.SOFT_FLOOR,List.of(new BlockPos(3,-3,-21),new BlockPos(-3,-3,-33)));
    /** The cells of the steps there: one block high, then two. */
    private static List<BlockPos> steps(BlockPos foot){return List.of(foot.south(),foot.south(2),foot.south(2).above());}
    /** The cells of the floor over that way up. */
    private static List<BlockPos> over(BlockPos foot){return List.of(foot.above(2),foot.south().above(2),foot.south(2).above(2));}
    /** The foot of the stair beside the entry, which was always there; the glow at it came with the other two. */
    private static BlockPos entryFoot(LabyrinthPlace place){return new BlockPos(place==LabyrinthPlace.STILL_LIGHT?4:3,-3,-5);}
    /** The room as it was built before 0.4.403: bare trough along both side walls, and the whole floor over it. */
    private static void beforeTheSideSteps(Fixture f,LabyrinthPlace place){
        var b=f.base(place);f.level.setBlock(b.offset(entryFoot(place)),Blocks.AIR.defaultBlockState(),18);var board=TrialBlock.of(place==LabyrinthPlace.STILL_LIGHT?TrialBlock.Kind.STILL_BOARD:TrialBlock.Kind.SOFT_PLATE);
        for(var foot:SIDES.get(place)){f.level.setBlock(b.offset(foot),Blocks.AIR.defaultBlockState(),18);for(var at:steps(foot))f.level.setBlock(b.offset(at),Blocks.AIR.defaultBlockState(),18);for(var at:over(foot))f.level.setBlock(b.offset(at),board,18);}
    }
    private static boolean stepped(Fixture f,LabyrinthPlace place,BlockPos foot){var b=f.base(place);return steps(foot).stream().allMatch(at->f.level.getBlockState(b.offset(at)).isCollisionShapeFullBlock(f.level,b.offset(at)));}
    private static boolean opened(Fixture f,LabyrinthPlace place,BlockPos foot){var b=f.base(place);return over(foot).stream().allMatch(at->f.level.getBlockState(b.offset(at)).isAir());}

    /**
     * 0.4.851: the steps against the side walls, the holes over them and the glow at their foot came with 0.4.403. A room from before that has none of the three, and the holes over where the steps would be are only two more to fall through.
     * It is given its steps first, once nobody stands where they go, and the hole when they are there.
     */
    @GameTest(template="empty",batch="trial_ways_old",timeoutTicks=2400)
    public static void aFallingRoomFromBeforeItsSideStepsIsGivenThemAndThenTheHolesOverThem(GameTestHelper h){
        var f=new Fixture(h);active=f;var places=List.of(LabyrinthPlace.STILL_LIGHT,LabyrinthPlace.SOFT_FLOOR);var readers=new HashMap<LabyrinthPlace,ServerPlayer>();for(var place:places)readers.put(place,f.player("older_"+place.id(),place));
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both rooms are loaded")).thenExecute(()->{
                // Somebody has fallen, and stands where the second step at the first wall goes.
                for(var place:places){beforeTheSideSteps(f,place);var foot=SIDES.get(place).getFirst();f.at(readers.get(place),place,foot.getX()+.5,-3,foot.getZ()+2.5);}})
            .thenIdle(150).thenExecute(()->{var wrong=new ArrayList<String>();
                for(var place:places){var sides=SIDES.get(place);
                    if(!stepped(f,place,sides.get(1))||!opened(f,place,sides.get(1)))wrong.add("in "+place.id()+", at the wall nobody is at, "+(opened(f,place,sides.get(1))?"the floor is open":"the floor is shut")+(stepped(f,place,sides.get(1))?" over the steps":" and there are no steps"));
                    var reader=readers.get(place);if(opened(f,place,sides.get(0))||stepped(f,place,sides.get(0))||!f.level.noCollision(reader))wrong.add("in "+place.id()+", where somebody stands in the way of the steps, "+(opened(f,place,sides.get(0))?"the floor is opened over none":"they are laid on them"));
                    f.at(reader,place,.5,-3,-25.5);}
                h.assertTrue(wrong.isEmpty(),wrong.toString());})
            .thenWaitUntil(()->{for(var place:places){var foot=SIDES.get(place).getFirst();h.assertTrue(stepped(f,place,foot)&&opened(f,place,foot),"in "+place.id()+" the other way up is there once they have gone");h.assertTrue(f.level.getBlockState(f.base(place).offset(foot)).is(Blocks.LIGHT),"with the glow at its foot");
                    h.assertTrue(f.level.getBlockState(f.base(place).offset(entryFoot(place))).is(Blocks.LIGHT),"and one at the foot of the stair by the entry, which had been dark: "+place.id());}});
        for(var place:places)for(var foot:SIDES.get(place)){var p=readers.get(place);var b=f.base(place);seq=Afoot.walk(h,seq,"up out of an older "+place.id()+" from "+foot.toShortString(),()->{
            double x=foot.getX()+.5,z=foot.getZ()+.5;f.at(p,place,x,-3,z-3);return new Afoot(p,b).to(x,-3,z).to(x,-2,z+1).to(x,-1,z+2).to(x,0,z+3);});}
        seq.thenSucceed();
    }
    @AfterBatch(batch="trial_ways_old") public static void trialWaysOldDone(ServerLevel level){close();}

    /**
     * 0.4.851: what a reader has left in the soft floor where its steps come and its boards go. A torch drops where it stood, whether it is down as theirs or was there before lights were put down as anybody's (0.4.588), and a mark on a board
     * or a string over it goes with the board; they had been left hanging in the air, or were gone. (In the still light no flame stays.)
     */
    @GameTest(template="empty",batch="trial_torches",timeoutTicks=2400)
    public static void aReadersTorchesDropWhereAnOlderFallingRoomIsOpened(GameTestHelper h){
        var f=new Fixture(h);active=f;var place=LabyrinthPlace.SOFT_FLOOR;var server=f.level.getServer();var below=f.player("torches_below",place);var above=f.player("torches_above",place);var b=f.base(place);var foot=SIDES.get(place).getFirst();
        var step=foot.south();var next=foot.south(2);var board=foot.south().above(3);var mark=foot.south(2).above(3);var line=foot.above(3);
        java.util.function.BiConsumer<ServerPlayer,BlockPos> set=(p,at)->{p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));Hand.on(h,p,b.offset(at.below()),look->true,hit->hit.getDirection()==Direction.UP,"what is under "+at.toShortString());
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);h.assertTrue(f.level.getBlockState(b.offset(at)).is(Blocks.TORCH)&&p.getUUID().equals(PlacedLights.setter(server,b.offset(at))),"a torch of theirs at "+at.toShortString());};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is loaded")).thenExecute(()->{
                beforeTheSideSteps(f,place);f.at(below,place,1.6,-3,-20.5);f.at(above,place,1.3,0,-20.5);
                set.accept(below,step);set.accept(below,next);PlacedLights.forget(server,b.offset(next));set.accept(above,board);h.assertTrue(NavigationAids.placeChalk(f.level,b.offset(mark),Direction.UP,Direction.NORTH),"a mark on a board");h.assertTrue(NavigationAids.placeLine(f.level,b.offset(line)),"a string over the third");
                f.at(below,place,.5,-3,-30.5);f.at(above,place,.5,0,-1.5);})
            .thenWaitUntil(()->h.assertTrue(opened(f,place,foot),"the floor is opened over the steps"))
            .thenIdle(5).thenExecute(()->{var wrong=new ArrayList<String>();
                int lie=f.level.getEntitiesOfClass(ItemEntity.class,new AABB(b.offset(foot)).inflate(5),e->e.getItem().is(Items.TORCH)).stream().mapToInt(e->e.getItem().getCount()).sum();if(lie!=3)wrong.add(lie+" of their three torches lie there");
                if(!f.level.getBlockState(b.offset(board)).isAir())wrong.add("the torch that stood on the boards hangs in the air");
                if(!f.level.getBlockState(b.offset(mark)).isAir())wrong.add("the mark on them does");
                if(!f.level.getBlockState(b.offset(line)).isAir())wrong.add("the string over them does");
                for(var at:List.of(step,next))if(PlacedLights.setter(server,b.offset(at))!=null)wrong.add("the step at "+at.toShortString()+" is down as a light of theirs");
                h.assertTrue(wrong.isEmpty(),wrong.toString());}).thenSucceed();
    }
    @AfterBatch(batch="trial_torches") public static void trialTorchesDone(ServerLevel level){close();}

    /**
     * 0.4.851: "Each costs something: breath, health, light, time, orientation or confidence, but never a life outright" (docs/DESIGN_PROPOSALS_NEXT.md, of the House's first eight halls of the kind). The sixteen made after them leave a reader
     * three hearts, whatever the hall does. These eight had not been held to it: whoever ran out of breath in the flooded passage drowned there.
     */
    @GameTest(template="empty",batch="hazard_hearts",timeoutTicks=2400)
    public static void theFirstHallsOfTheKindLeaveAReaderThreeHeartsAsTheLaterOnesDo(GameTestHelper h){
        var f=new Fixture(h);active=f;var passage=LabyrinthPlace.FLOODED_PASSAGE;f.built.add(passage);var r=LabyrinthPlaces.placeBounds(f.origin,passage);f.chunks.hold(f.level,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+2,r.maxZ()+1));
        var p=NativeTestPlayers.survival(h,"hearts_reader");f.players.add(p);int[] ticks={0},leg={0};var b=f.base(passage);var way=List.of(new Vec3(3.5,0,-8.5),new Vec3(6.5,0,-8.5),new Vec3(6.5,0,-15.6));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the flooded passage is resident"))
            .thenExecute(()->{var wrong=new ArrayList<String>();unshielded(p);
                for(var place:List.of(passage,LabyrinthPlace.FRACTURED_WALKWAY,LabyrinthPlace.COMPRESSION_PASSAGE,LabyrinthPlace.FALSE_DISTANCE,LabyrinthPlace.LIGHT_SINK,LabyrinthPlace.MOVING_THRESHOLD,LabyrinthPlace.DUPLICATE_PASSAGE,LabyrinthPlace.GRAVITY_DRIFT)){
                    f.at(p,place,.5,0,-5.5);var by=p.damageSources();
                    for(var cost:List.of(by.drown(),by.fall(),by.inWall())){p.setHealth(9);p.invulnerableTime=0;p.hurt(cost,5);if(p.getHealth()!=6)wrong.add(place.id()+", "+cost.type().msgId()+": "+p.getHealth());}}
                h.assertTrue(wrong.isEmpty(),"a hit of five leaves a reader who had nine with six: "+wrong);})
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(f.level.getServer(),passage),"the House builds the passage");
                // Hungry, and so without the long stroke, and lost halfway between two of the places with air.
                f.at(p,passage,3.5,-1,-15.5);p.setHealth(9);p.getFoodData().setFoodLevel(6);p.getFoodData().setSaturation(0);})
            .thenWaitUntil(()->{p.setNoGravity(false);if(p.isAlive())p.doTick();h.assertTrue(++ticks[0]>560,"the breath runs out");})
            .thenExecute(()->h.assertTrue(p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&p.getAirSupply()<=0&&p.getHealth()==6,"whoever has run out of breath down there is alive with three hearts: "+p.getHealth()+", breath "+p.getAirSupply()))
            // By their own strokes round the next turn of the way, and up where the vault over it has air.
            .thenWaitUntil(()->{var to=way.get(Math.min(leg[0],2));double dx=b.getX()+to.x-p.getX(),dz=b.getZ()+to.z-p.getZ();boolean there=Math.hypot(dx,dz)<.25;if(there&&leg[0]<2)leg[0]++;
                p.setYRot((float)Math.toDegrees(Math.atan2(-dx,dz)));p.setYHeadRot(p.getYRot());p.zza=there?0:1;p.setJumping(there&&leg[0]==2);p.doTick();
                h.assertTrue(p.isAlive()&&leg[0]==2&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&p.getAirSupply()>0,"and swims on to the next place with air: "+p.position().subtract(Vec3.atLowerCornerOf(b))+", "+p.getHealth()+" of health");}).thenSucceed();
    }
    /**
     * 0.4.851: the walls of the passage that narrows close in two steps, and neither closes a cell somebody stands in. Whoever was still over at the side when the second came had it shut between them and the middle, and stood in a closet
     * one block wide for as long as anybody was in the passage. Now that the hall leaves a reader three hearts, not even their life would have let them out.
     */
    @GameTest(template="empty",batch="hazard_squeeze",timeoutTicks=2400)
    public static void whoeverIsOverAtTheSideAsTheWallsCloseGetsBackToTheMiddleAndOn(GameTestHelper h){
        var f=closing(h);var place=LabyrinthPlace.COMPRESSION_PASSAGE;var p=NativeTestPlayers.survival(h,"squeezed_reader");f.players.add(p);var b=f.base(place);int[] ticks={0};
        java.util.function.Supplier<String> where=()->p.position().subtract(Vec3.atLowerCornerOf(b))+", "+p.getHealth()+" of health";
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passage is resident"));
        for(int side:new int[]{-1,1})
            seq=seq.thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(f.level.getServer(),place),"the House builds the passage");unshielded(p);p.setHealth(p.getMaxHealth());ticks[0]=0;f.at(p,place,.5+side*2,0,-10.5);})
                // They keep to the side, whatever the walls do, until both have been in for five seconds.
                .thenWaitUntil(()->{keys(p,-90*side);h.assertTrue(LabyrinthHazards.compressionStage()==2&&++ticks[0]>100,"both walls close");})
                .thenExecute(()->h.assertTrue(p.isAlive()&&Math.abs(p.getX()-b.getX()-.5)>1,"they are at the side still: "+where.get()))
                .thenExecute(()->ticks[0]=0)
                .thenWaitUntil(()->{keys(p,90*side);h.assertTrue(Math.abs(p.getX()-b.getX()-.5)<.25,"back in the middle: "+where.get());})
                .thenWaitUntil(()->{keys(p,180);h.assertTrue(p.getZ()-b.getZ()<-25.5,"and on to the far end: "+where.get());})
                .thenExecute(()->p.teleportTo(f.level,b.getX()+.5,b.getY()+100,b.getZ()+.5,0,0)).thenIdle(2);
        seq.thenSucceed();
    }
    @AfterBatch(batch="hazard_squeeze") public static void squeezeDone(ServerLevel level){close();}
    /** 0.4.851: and so does whoever's game stops while they are over there, and who is back when the walls have come in over the spot, for a friend is still in the passage. */
    @GameTest(template="empty",batch="hazard_squeeze_back",timeoutTicks=2400)
    public static void whoeverIsBackWhereTheWallsHaveClosedGetsToTheMiddleAndOn(GameTestHelper h){
        var f=closing(h);var place=LabyrinthPlace.COMPRESSION_PASSAGE;var b=f.base(place);var id=UUID.randomUUID();var friend=NativeTestPlayers.survival(h,"squeeze_friend");f.players.add(friend);ServerPlayer[] p={null};
        java.util.function.Supplier<String> where=()->p[0].position().subtract(Vec3.atLowerCornerOf(b))+", "+p[0].getHealth()+" of health";
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passage is resident"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(f.level.getServer(),place),"the House builds the passage");f.at(friend,place,.5,0,-2.5);friend.setNoGravity(true);
                p[0]=NativeTestPlayers.survival(h,"squeeze_back",id);f.players.add(p[0]);f.at(p[0],place,2.5,0,-10.5);})
            .thenIdle(10).thenExecute(()->{h.assertTrue(LabyrinthHazards.compressionStage()==0,"the walls have not come yet");f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);})
            .thenWaitUntil(()->{for(int x=1;x<=2;x++)for(int y=0;y<=1;y++)h.assertTrue(!f.level.getBlockState(b.offset(x,y,-11)).isAir(),"the walls close where they stood");})
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"squeeze_back",id);f.players.add(p[0]);unshielded(p[0]);h.assertTrue(p[0].serverLevel()==f.level&&Math.abs(p[0].getX()-b.getX()-2.5)<.1,"they are back where they stood: "+where.get());})
            .thenWaitUntil(()->{keys(p[0],90);h.assertTrue(Math.abs(p[0].getX()-b.getX()-.5)<.25,"out to the middle: "+where.get());})
            .thenWaitUntil(()->{keys(p[0],180);h.assertTrue(p[0].getZ()-b.getZ()<-25.5,"and on to the far end: "+where.get());}).thenSucceed();
    }
    @AfterBatch(batch="hazard_squeeze_back") public static void squeezeBackDone(ServerLevel level){close();}
    /** 0.4.851: a torch of a reader's that stands where the walls come, or hangs on them, drops into the middle: it had been gone with them, or left hanging in the air once they were back. And what was drawn on them goes. */
    @GameTest(template="empty",batch="hazard_squeeze_torches",timeoutTicks=2400)
    public static void aReadersTorchesDropIntoTheMiddleAsTheWallsComeAndGo(GameTestHelper h){
        var f=closing(h);var place=LabyrinthPlace.COMPRESSION_PASSAGE;var b=f.base(place);var p=NativeTestPlayers.survival(h,"squeeze_torches");f.players.add(p);var server=f.level.getServer();
        var outer=new BlockPos(-2,1,-10);var ground=new BlockPos(1,0,-12);var between=new BlockPos(1,1,-10);var inner=new BlockPos(0,1,-10);var mark=new BlockPos(0,1,-9);
        java.util.function.BiConsumer<BlockPos,Direction> hang=(at,face)->{p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));Hand.on(h,p,b.offset(at.relative(face.getOpposite())),look->true,hit->hit.getDirection()==face,"what holds the torch at "+at.toShortString());
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);h.assertTrue(LabyrinthLighting.isPortableLight(f.level.getBlockState(b.offset(at)))&&p.getUUID().equals(PlacedLights.setter(server,b.offset(at))),"a torch of theirs at "+at.toShortString());};
        // What lies in the passage, in none of its walls, or has been picked up. (A torch may roll to where a wall comes next, and is pushed out from under it.)
        java.util.function.IntSupplier dropped=()->f.level.getEntitiesOfClass(ItemEntity.class,AABB.encapsulatingFullBlocks(b.offset(-2,0,-16),b.offset(2,2,-6)),e->e.getItem().is(Items.TORCH)&&f.level.getBlockState(e.blockPosition()).isAir()).stream().mapToInt(e->e.getItem().getCount()).sum()+p.getInventory().countItem(Items.TORCH);
        java.util.function.IntPredicate in=x->!f.level.getBlockState(b.offset(x,1,-10)).isAir()&&!LabyrinthLighting.isPortableLight(f.level.getBlockState(b.offset(x,1,-10)));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passage is resident"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds the passage");f.at(p,place,.5,0,-9.5);p.setNoGravity(true);hang.accept(outer,Direction.EAST);hang.accept(ground,Direction.UP);})
            .thenWaitUntil(()->h.assertTrue(in.test(-2)&&in.test(2),"the first walls close"))
            .thenWaitUntil(()->h.assertTrue(dropped.getAsInt()==1,"the torch on the wall there has dropped into the middle: "+dropped.getAsInt()))
            .thenExecute(()->{h.assertTrue(LabyrinthHazards.compressionStage()==1,"and the second have not come yet");hang.accept(between,Direction.WEST);})
            .thenWaitUntil(()->h.assertTrue(in.test(-1)&&in.test(1),"and the second"))
            .thenWaitUntil(()->h.assertTrue(dropped.getAsInt()==3,"so have the one on the ground and the one on the wall that closed first: "+dropped.getAsInt()))
            .thenExecute(()->{hang.accept(inner,Direction.WEST);
                h.assertTrue(NavigationAids.placeChalk(f.level,b.offset(mark),Direction.EAST,Direction.NORTH),"a mark on the wall across from it");p.teleportTo(f.level,b.getX()+.5,b.getY()+100,b.getZ()+.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(LabyrinthHazards.compressionStage()==0&&f.level.getBlockState(b.offset(-1,1,-9)).isAir(),"the walls go back when nobody is there"))
            .thenWaitUntil(()->h.assertTrue(dropped.getAsInt()==4&&f.level.getBlockState(b.offset(inner)).isAir(),"the torch that hung on them has dropped too: "+dropped.getAsInt()+", "+f.level.getBlockState(b.offset(inner))))
            .thenExecute(()->{h.assertTrue(f.level.getBlockState(b.offset(mark)).isAir(),"and the mark on them hangs in the air no more than it does");
                for(var at:List.of(outer,ground,between,inner))h.assertTrue(PlacedLights.setter(server,b.offset(at))==null,"none is down as standing there: "+at.toShortString());}).thenSucceed();
    }
    @AfterBatch(batch="hazard_squeeze_torches") public static void squeezeTorchesDone(ServerLevel level){close();}
    /** 0.4.851: a lantern in their row, beside the lane or in it, keeps nobody over at the side as the walls close: they step over it, for the way to the middle stays open as high as the room. */
    @GameTest(template="empty",batch="hazard_squeeze_lantern",timeoutTicks=9000)
    public static void aLanternInTheirRowShutsNobodyInBetweenTheWalls(GameTestHelper h){
        var f=closing(h);var place=LabyrinthPlace.COMPRESSION_PASSAGE;var p=NativeTestPlayers.survival(h,"lantern_reader");f.players.add(p);var b=f.base(place);int[] ticks={0};
        java.util.function.Supplier<String> where=()->p.position().subtract(Vec3.atLowerCornerOf(b))+", "+p.getHealth()+" of health";
        record Spot(BlockPos lantern,double x,int side){}
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passage is resident"));
        for(var spot:List.of(new Spot(new BlockPos(1,0,-11),2.5,1),new Spot(new BlockPos(-1,0,-20),-1.5,-1),new Spot(new BlockPos(0,0,-9),1.5,1),new Spot(new BlockPos(0,0,-9),2.5,1),new Spot(new BlockPos(1,0,-5),2.5,1),new Spot(new BlockPos(1,0,-24),2.5,1)))
            seq=seq.thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(f.level.getServer(),place),"the House builds the passage");unshielded(p);p.setHealth(p.getMaxHealth());ticks[0]=0;
                    f.level.setBlock(b.offset(spot.lantern),Blocks.SOUL_LANTERN.defaultBlockState(),Block.UPDATE_CLIENTS);f.at(p,place,spot.x,0,spot.lantern.getZ()+.5);})
                .thenWaitUntil(()->{keys(p,-90*spot.side);h.assertTrue(LabyrinthHazards.compressionStage()==2&&++ticks[0]>40,"both walls close");})
                .thenExecute(()->{h.assertTrue(p.isAlive()&&Math.abs(p.getX()-b.getX()-.5)>.6,"they are at the side still, the lantern at "+spot.lantern.toShortString()+": "+where.get());ticks[0]=0;})
                .thenWaitUntil(()->{keys(p,90*spot.side);h.assertTrue(Math.abs(p.getX()-b.getX()-.5)<.25||++ticks[0]>300,"to the middle");})
                .thenExecute(()->h.assertTrue(Math.abs(p.getX()-b.getX()-.5)<.25,"with the lantern at "+spot.lantern.toShortString()+" they are back in the middle: "+where.get()))
                .thenWaitUntil(()->{keys(p,180);h.assertTrue(p.getZ()-b.getZ()<-25.5,"and on to the far end: "+where.get());})
                .thenExecute(()->p.teleportTo(f.level,b.getX()+.5,b.getY()+100,b.getZ()+.5,0,0)).thenIdle(2);
        seq.thenSucceed();
    }
    @AfterBatch(batch="hazard_squeeze_lantern") public static void squeezeLanternDone(ServerLevel level){close();}
    /** 0.4.851: the walls have two ends and a top as well, and nothing is left hanging where those were. And a lantern of the House's own is none that a reader has lost: the walls close over it and it stands there when they are back. */
    @GameTest(template="empty",batch="hazard_squeeze_ends",timeoutTicks=2400)
    public static void nothingHangsWhereTheWallsEndedAndTheHousesOwnLanternStays(GameTestHelper h){
        var f=closing(h);var place=LabyrinthPlace.COMPRESSION_PASSAGE;var b=f.base(place);var p=NativeTestPlayers.survival(h,"squeeze_ends");f.players.add(p);var server=f.level.getServer();
        var south=new BlockPos(-1,1,-4);var north=new BlockPos(1,1,-25);var top=new BlockPos(1,3,-12);var mark=new BlockPos(1,1,-4);var own=new BlockPos(1,0,-15);
        java.util.function.BiConsumer<BlockPos,Direction> hang=(at,face)->{p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));Hand.on(h,p,b.offset(at.relative(face.getOpposite())),look->true,hit->hit.getDirection()==face,"what holds the torch at "+at.toShortString());
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);h.assertTrue(LabyrinthLighting.isPortableLight(f.level.getBlockState(b.offset(at)))&&p.getUUID().equals(PlacedLights.setter(server,b.offset(at))),"a torch of theirs at "+at.toShortString());};
        java.util.function.ToIntFunction<Item> lie=item->f.level.getEntitiesOfClass(ItemEntity.class,AABB.encapsulatingFullBlocks(b.offset(-3,0,-28),b.offset(3,4,0)),e->e.getItem().is(item)).stream().mapToInt(e->e.getItem().getCount()).sum()+p.getInventory().countItem(item);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passage is resident"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds the passage");for(var e:f.level.getEntitiesOfClass(ItemEntity.class,new AABB(b).inflate(40)))e.discard();
                f.level.setBlock(b.offset(own),Blocks.SOUL_LANTERN.defaultBlockState(),Block.UPDATE_CLIENTS);p.setNoGravity(true);f.at(p,place,.5,0,-6.5);})
            .thenWaitUntil(()->h.assertTrue(LabyrinthHazards.compressionStage()==2&&!f.level.getBlockState(b.offset(1,1,-15)).isAir(),"both walls close"))
            .thenExecute(()->{var wrong=new ArrayList<String>();
                if(!f.level.getBlockState(b.offset(own)).is(Blocks.SOUL_LANTERN)||lie.applyAsInt(Items.SOUL_LANTERN)!=0)wrong.add("the House's own lantern stays where it stood: "+f.level.getBlockState(b.offset(own))+", lying about "+lie.applyAsInt(Items.SOUL_LANTERN));
                f.at(p,place,.5,0,-2.5);hang.accept(south,Direction.SOUTH);h.assertTrue(NavigationAids.placeChalk(f.level,b.offset(mark),Direction.SOUTH,Direction.EAST),"a mark beside it");
                f.at(p,place,.5,0,-26.5);hang.accept(north,Direction.NORTH);f.at(p,place,.5,2,-12.5);hang.accept(top,Direction.UP);
                h.assertTrue(wrong.isEmpty(),wrong.toString());p.teleportTo(f.level,b.getX()+.5,b.getY()+100,b.getZ()+.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(LabyrinthHazards.compressionStage()==0&&f.level.getBlockState(b.offset(-1,1,-9)).isAir(),"the walls go back when nobody is there"))
            .thenIdle(5).thenExecute(()->{var wrong=new ArrayList<String>();
                for(var at:List.of(south,north,top,mark))if(!f.level.getBlockState(b.offset(at)).isAir())wrong.add("what hung at "+at.toShortString()+" hangs in the air: "+f.level.getBlockState(b.offset(at)));
                if(lie.applyAsInt(Items.TORCH)!=3)wrong.add("of their three torches "+lie.applyAsInt(Items.TORCH)+" lie there");
                if(!f.level.getBlockState(b.offset(own)).is(Blocks.SOUL_LANTERN))wrong.add("the House's own lantern has gone with the walls");
                h.assertTrue(wrong.isEmpty(),wrong.toString());}).thenSucceed();
    }
    @AfterBatch(batch="hazard_squeeze_ends") public static void squeezeEndsDone(ServerLevel level){close();}
    /** The passage whose walls close, with its ground held; it is still to be built. */
    private static Fixture closing(GameTestHelper h){
        var f=new Fixture(h);active=f;var place=LabyrinthPlace.COMPRESSION_PASSAGE;f.built.add(place);var r=LabyrinthPlaces.placeBounds(f.origin,place);f.chunks.hold(f.level,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+2,r.maxZ()+1));return f;
    }
    /** One tick of a reader's own game, walking the way they face. */
    private static void keys(ServerPlayer p,float yaw){keys(p,yaw,false);}
    private static void keys(ServerPlayer p,float yaw,boolean jump){p.setNoGravity(false);p.setYRot(yaw);p.setYHeadRot(yaw);p.zza=1;p.xxa=0;p.setJumping(jump);p.doTick();}
    /** Without the three seconds of grace the game gives whoever has just come into a world. */
    private static void unshielded(ServerPlayer p){try{var field=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");field.setAccessible(true);field.setInt(p,0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
    @AfterBatch(batch="hazard_hearts") public static void heartsDone(ServerLevel level){close();}

    /**
     * 0.4.387, the rising stair (docs/RISING_STAIR_0_4_387.md): the shaft is built as its plan says, every tread a walkable half
     * step above the last and each gap a single stride; the water rises a layer every RISE ticks while anyone is in the shaft,
     * closing over the treads; a reader out of air under it is back on the landing; the pockets keep their air when the shaft is
     * full; and the water goes down once nobody is in the shaft.
     * 0.4.599 (owner: "this hazard map is impossible to pass."): a stride over a gap is half a block up like any other step, and
     * straight; a reader on the shaft floor brings no water, and one on the treads has HEAD_START ticks before it comes, each time
     * the shaft has drained; the undertow is a lease to the reader's own client, and the server never moves a reader in the water.
     */
    @GameTest(template="empty",batch="rising_stair",timeoutTicks=2400)
    public static void theRisingStairFloodsBehindAClimberAndPutsTheDrownedBackOnTheLanding(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.RISING_STAIR;var climber=f.player("rising_climber",place);var b=f.base(place);
        java.util.function.BiConsumer<ServerPlayer,double[]> hold=(p,at)->{f.at(p,place,at[0],0,at[1]);p.setOnGround(true);};
        var landing=new double[]{.5,-1.5};var floor=new double[]{-.5,-6.5};
        Runnable onFirst=()->{var first=TrialRooms.tread(0);f.at(climber,place,first.getX()+.5,TrialRooms.treadTop2(0)/2.0,first.getZ()+.5);climber.setOnGround(true);};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rising stair is loaded"))
                .thenExecute(()->{
                    int last=-1;
                    for(int i=0;i<TrialRooms.TREADS;i++){var at=TrialRooms.tread(i);var s=f.level.getBlockState(b.offset(at));
                        if(TrialRooms.GAPS.contains(i)){h.assertTrue(s.isAir()&&!TrialRooms.GAPS.contains(i+1),"a single stride's gap at tread "+i);continue;}
                        h.assertTrue(TrialBlock.is(s,TrialBlock.Kind.RISING_TREAD,TrialRooms.halfTread(i)?1:0),"tread "+i+" stands at "+at);
                        f.body(b,at.getX()+.5,TrialRooms.treadTop2(i)/2.0,at.getZ()+.5,1,"headroom over tread "+i);
                        if(last>=0){var from=TrialRooms.ring(last);var to=TrialRooms.ring(i);int dx=Math.abs(to[0]-from[0]),dz=Math.abs(to[1]-from[1]);
                            h.assertTrue(TrialRooms.treadTop2(i)-TrialRooms.treadTop2(last)==1,"tread "+i+" is half a block above tread "+last+", a gap between them or not");
                            h.assertTrue(dx+dz==i-last&&i-last<=2&&(i-last==1||dx==0||dz==0),"tread "+i+" is a step on from tread "+last+", or one straight stride");}
                        last=i;
                    }
                    h.assertTrue(TrialRooms.treadTop2(TrialRooms.TREADS-1)==2*(TrialRooms.HEAD+1)&&!TrialRooms.GAPS.contains(TrialRooms.TREADS-1),"the last tread is level with the landing at the head");
                    for(int x=TrialRooms.HEAD_WEST;x<=TrialRooms.HEAD_EAST;x++)for(int z=TrialRooms.SHAFT_FAR;z<=TrialRooms.SHAFT_FAR+1;z++)h.assertTrue(f.level.getBlockState(b.offset(x,TrialRooms.HEAD,z)).is(TrialRegistry.material("rising_landing")),"the landing at the head at "+x+","+z);
                    h.assertTrue(TrialRooms.tread(TrialRooms.TREADS-1).west().equals(new BlockPos(TrialRooms.HEAD_EAST,TrialRooms.HEAD,TrialRooms.SHAFT_FAR)),"the last tread stands against the landing at the head");
                    f.body(b,1.5,TrialRooms.HEAD+1,-11.5,1,"standing room on the landing at the head");
                    for(int x=TrialRooms.HEAD_WEST;x<=TrialRooms.HEAD_EAST;x++)for(int y=TrialRooms.HEAD+1;y<=TrialRooms.SHAFT_TOP;y++)h.assertTrue(f.level.getBlockState(b.offset(x,y,TrialRooms.SHAFT_FAR)).isAir(),"three clear blocks over the landing at the head at "+x+","+y);
                    h.assertTrue(f.level.getBlockState(b.offset(1,TrialRooms.HEAD+1,-13)).getBlock() instanceof DoorBlock&&f.level.getBlockState(b.offset(0,0,-3)).getBlock() instanceof DoorBlock,"the far door at the head, and a door between the landing at the foot and the shaft");
                    h.assertTrue(place.doors().get(1).rel().equals(new BlockPos(1,TrialRooms.HEAD+1,-13)),"the far door is the room's way on");
                    // 0.4.599: the whole room stands inside the slot it is carved in, the landing at the head and the far door with it.
                    var slot=LabyrinthPlaces.slotBounds(f.origin,place);var room=place.room();
                    h.assertTrue(b.getY()+room.minY()>=slot.minY()&&b.getY()+room.maxY()<=slot.maxY()&&room.maxY()==TrialRooms.SHAFT_TOP+1,"the room, floor to vault, lies in its own slot: rows "+(b.getY()+room.minY())+" to "+(b.getY()+room.maxY())+" of "+slot.minY()+" to "+slot.maxY());
                    for(var at:List.of(new BlockPos(1,TrialRooms.HEAD+1,-11),new BlockPos(1,TrialRooms.HEAD+2,-13),new BlockPos(0,TrialRooms.SHAFT_TOP,-8)))h.assertTrue(LabyrinthPlaces.placeAt(f.origin,b.offset(at))==place,"a reader at "+at+" is in this room, not the one over it");
                    f.body(b,.5,0,-1.5,1,"the landing at the foot");f.body(b,-.5,0,-6.5,1,"the shaft floor");
                    for(var door:List.of(TrialRooms.POCKET_LOW,TrialRooms.POCKET_HIGH)){
                        for(var at:TrialRooms.pocketWater(door))h.assertTrue(f.level.getBlockState(b.offset(at)).isAir(),"a pocket's way in at "+at);
                        var top=TrialRooms.pocketAir(door);
                        for(var at:top){h.assertTrue(f.level.getBlockState(b.offset(at)).isAir(),"a pocket's air at "+at);
                            for(var d:List.of(net.minecraft.core.Direction.NORTH,net.minecraft.core.Direction.SOUTH,net.minecraft.core.Direction.EAST,net.minecraft.core.Direction.WEST))
                                h.assertTrue(!f.level.getBlockState(b.offset(at).relative(d)).isAir(),"the pocket is closed round its air at "+at+" "+d);}
                        h.assertTrue(!f.level.getBlockState(b.offset(top.getLast()).above()).isAir(),"and over it");
                    }
                    h.assertTrue(f.level.getBlockState(b.offset(TrialRooms.tread(8))).getValue(TrialBlock.KIND)==TrialBlock.Kind.RISING_TREAD&&TrialRooms.tread(8).above().east().equals(TrialRooms.POCKET_LOW)
                            &&f.level.getBlockState(b.offset(TrialRooms.tread(24))).getValue(TrialBlock.KIND)==TrialBlock.Kind.RISING_TREAD&&TrialRooms.tread(24).above().west().equals(TrialRooms.POCKET_HIGH),"each pocket opens off a tread, a step to the side");
                    h.assertTrue(TrialRooms.inShaft(-.5,-6.5)&&TrialRooms.inShaft(4.9,-8.5)&&!TrialRooms.inShaft(5.5,-8.5)&&!TrialRooms.inShaft(-4.5,-6.5)&&!TrialRooms.inShaft(.5,-1.5),"the undertow is in the shaft: not in a pocket's doorway, and not on the landing at the foot");
                    for(int y:List.of(2,8,14,20))h.assertTrue(f.level.getBlockState(b.offset(5,y,-11)).getLightEmission()>0,"a lit window at "+y);
                    h.assertTrue(TrialRooms.water(f.level,b)==0&&TrialMarks.kind(place)==place&&HazardVariety.tier(place)==2&&LabyrinthPacing.physicalTrial(place),"dry to begin with; a second-tier physical trial, and a mark of its own");
                    hold.accept(climber,floor);
                })
                .thenExecuteFor(TrialRooms.RISE*2+3,()->{})
                .thenExecute(()->{h.assertTrue(TrialRooms.water(f.level,b)==0,"a reader standing on the shaft floor brings no water");onFirst.run();})
                .thenExecuteFor(TrialRooms.HEAD_START-4,()->{})
                .thenExecute(()->{h.assertTrue(TrialRooms.water(f.level,b)==0,"with a reader on the treads, the water waits "+TrialRooms.HEAD_START+" ticks");NativeTestPlayers.packets(climber);})
                .thenExecuteFor(TrialRooms.RISE*3+7,()->{})
                .thenExecute(()->{int w=TrialRooms.water(f.level,b);
                    h.assertTrue(w>=3&&w<=5,"then it rises a layer every "+TrialRooms.RISE+" ticks ("+w+")");
                    h.assertTrue(f.level.getBlockState(b.offset(TrialRooms.tread(0))).getValue(TrialBlock.WATERLOGGED)&&f.level.getBlockState(b.offset(TrialRooms.tread(1))).getValue(TrialBlock.WATERLOGGED),"and closes over the treads");
                    h.assertTrue(f.level.getFluidState(climber.blockPosition()).is(net.minecraft.tags.FluidTags.WATER),"the reader on the first tread is standing in it");
                    boolean lease=false,moved=false;
                    for(var packet:NativeTestPlayers.packets(climber)){
                        if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket custom&&custom.payload() instanceof HazardViewPayload view&&view.mode()==3&&view.base().equals(b)&&view.view().getFloat("Pull")==TrialRooms.PULL)lease=true;
                        if(packet instanceof net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket motion&&motion.getId()==climber.getId())moved=true;
                    }
                    h.assertTrue(lease,"its undertow is the reader's own client's: the stair's lease, with the pull");
                    h.assertTrue(!moved&&!climber.hurtMarked&&climber.getDeltaMovement().y>=0,"and the server never moves a reader in the water itself, which took their walking with it");
                    climber.setAirSupply(0);
                })
                .thenWaitUntil(()->h.assertTrue(climber.getZ()-b.getZ()>-2.5&&climber.getAirSupply()==climber.getMaxAirSupply(),"out of air under the water, the reader is back on the landing at the foot"))
                .thenWaitUntil(()->h.assertTrue(TrialRooms.water(f.level,b)==0&&!f.level.getBlockState(b.offset(TrialRooms.tread(0))).getValue(TrialBlock.WATERLOGGED),"once nobody is in the shaft the water goes down"))
                .thenExecuteFor(3,()->{})
                .thenExecute(onFirst)
                .thenExecuteFor(TrialRooms.HEAD_START-4,()->{})
                .thenExecute(()->{h.assertTrue(TrialRooms.water(f.level,b)==0,"dry again, whoever climbs next has the same wait");hold.accept(climber,landing);})
                .thenExecuteFor(TrialRooms.RISE+8,()->{})
                .thenExecute(()->h.assertTrue(TrialRooms.water(f.level,b)==0,"and none comes for a reader who stepped off before it did"))
                .thenExecute(()->{
                    TrialRooms.flood(f.level,b,TrialRooms.LAYERS);
                    h.assertTrue(TrialRooms.water(f.level,b)==TrialRooms.LAYERS&&!f.level.getFluidState(b.offset(1,TrialRooms.HEAD+1,-11)).is(net.minecraft.tags.FluidTags.WATER)&&!f.level.getFluidState(b.offset(TrialRooms.tread(TrialRooms.TREADS-1))).is(net.minecraft.tags.FluidTags.WATER),"full, the water stops short of the last tread and the landing at the head");
                })
                .thenExecuteFor(6,()->{})
                .thenExecute(()->{for(var door:List.of(TrialRooms.POCKET_LOW,TrialRooms.POCKET_HIGH)){
                        for(var at:TrialRooms.pocketWater(door))h.assertTrue(f.level.getBlockState(b.offset(at)).is(Blocks.WATER),"the water fills a pocket's way in at "+at);
                        for(var at:TrialRooms.pocketAir(door))h.assertTrue(f.level.getBlockState(b.offset(at)).isAir(),"but not the air above it at "+at);}})
                .thenWaitUntil(()->h.assertTrue(TrialRooms.water(f.level,b)==0,"and drains again with nobody in the shaft"))
                .thenExecute(()->{var at=Vec3.atLowerCornerOf(b);var t=TrialRooms.tread(20);
                    h.assertTrue(TrialRooms.onStair(b,at.add(-.5,0,-6.5))&&TrialRooms.onStair(b,at.add(t.getX()+.5,TrialRooms.treadTop2(20)/2.0,t.getZ()+.5)),"the shaft floor and the treads are the stair");
                    h.assertTrue(!TrialRooms.onStair(b,at.add(6.5,4,-8.5))&&!TrialRooms.onStair(b,at.add(1.5,TrialRooms.HEAD+1,-11.5))&&!TrialRooms.onStair(b,at.add(.5,0,-1.5)),"a pocket, the landing at the head and the landing at the foot are not");
                    f.at(climber,LabyrinthPlace.SOFT_FLOOR,.5,0,-1.5);
                    TrialRooms.flood(f.level,b,TrialRooms.LAYERS);
                })
                .thenExecuteFor(10,()->{})
                .thenExecute(()->{h.assertTrue(TrialRooms.water(f.level,b)==TrialRooms.LAYERS,"with nobody in the room, nothing in it changes");hold.accept(climber,landing);})
                .thenExecuteFor(2,()->{})
                .thenExecute(()->{h.assertTrue(TrialRooms.water(f.level,b)==0,"coming back to it, the shaft is as dry as before anyone came");
                    f.at(climber,place,6.5,4,-8.5);climber.setOnGround(true);TrialRooms.flood(f.level,b,10);})
                .thenExecuteFor(3,()->{})
                .thenExecute(()->h.assertTrue(TrialRooms.water(f.level,b)==10&&f.level.getBlockState(b.offset(6,4,-9)).is(Blocks.WATER)&&f.level.getBlockState(b.offset(6,6,-9)).isAir(),"the water stands in the pocket's way in, under its air"))
                .thenWaitUntil(()->h.assertTrue(TrialRooms.water(f.level,b)==0,"with its only reader in a pocket, the water goes down"))
                .thenSucceed();
    }
    @AfterBatch(batch="rising_stair") public static void risingStairDone(ServerLevel level){close();}

    /**
     * 0.4.599: the rising stair with a real body on it, moved the way a reader's own client moves one: turned toward the next
     * tread with forward held, the jump key at a gap, then the game's own player tick (ServerPlayer.doTick: the water it stands
     * in, the jump, the walk, the step up); and after each tick the undertow, by the one rule the client applies
     * (TrialRooms.pulled). It is not a client: the lease that tells a client to apply the rule is checked in the case above.
     * The climb: in by the door at the foot, round all thirty-eight treads and over the six gaps to the landing at the head, with
     * dry feet and the water below. Then what the room's notes promise a reader the water catches: under two blocks of it they
     * walk up the treads and out, and jump the first gap; in the shaft's water nobody rises, whatever they hold; in a pocket
     * they do, and breathe; with water over their feet a gap cannot be crossed; and under it they walk down and out by the door
     * at the foot.
     */
    @GameTest(template="empty",batch="rising_climb",timeoutTicks=3000)
    public static void aBodyClimbsTheRisingStairAndOneTheWaterCatchesHasItsWaysOut(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.RISING_STAIR;var p=f.player("rising_body",place);var b=f.base(place);
        var water=net.minecraft.tags.FluidTags.WATER;var inner=b.offset(0,0,-3);
        var route=new ArrayList<Integer>();for(int i=0;i<TrialRooms.TREADS;i++)if(!TrialRooms.GAPS.contains(i))route.add(i);
        int[] phase={0},reached={-2},ticks={0},held={0},leg={0},high={0};boolean[] wet={false},under={false},crossed={false};double[] peak={0},lead={99};
        java.util.function.Supplier<Vec3> rel=()->p.position().subtract(b.getX(),b.getY(),b.getZ());
        java.util.function.BiFunction<Double,Double,Double> far=(x,z)->{var r=rel.get();return Math.hypot(x-r.x,z-r.z);};
        interface Step{void go(double x,double z,boolean jump);}
        // One tick of the body toward a place in the room, the jump key held or not; then the undertow as its client would apply it.
        Step step=(x,z,jump)->{
            var r=rel.get();double dx=x-r.x,dz=z-r.z;boolean go=dx*dx+dz*dz>.0004;
            if(go){p.setYRot((float)(Math.atan2(-dx,dz)*180/Math.PI));p.setYHeadRot(p.getYRot());}
            p.setXRot(0);p.xxa=0;p.zza=go?1:0;p.setJumping(jump);p.doTick();
            r=rel.get();p.setDeltaMovement(TrialRooms.pulled(r.x,r.z,p.isInWater(),p.getDeltaMovement(),TrialRooms.PULL));
            if(f.level.getFluidState(p.blockPosition()).is(water))wet[0]=true;if(p.isEyeInFluid(water))under[0]=true;
            peak[0]=Math.max(peak[0],rel.get().y);ticks[0]++;
            // How high the water has come, and how far above it the body's feet are once there is water.
            int w=TrialRooms.water(f.level,b);high[0]=Math.max(high[0],w);if(w>0)lead[0]=Math.min(lead[0],rel.get().y-w);
        };
        // Toward the next tread on the stair, with the jump key where the next one stands across a gap.
        Runnable next=()->{
            int n=route.get(reached[0]+1);var cell=TrialRooms.ring(n);double x=cell[0]+.5,z=cell[1]+.5,d=far.apply(x,z);
            boolean stride=reached[0]>=0&&n-route.get(reached[0])==2;
            step.go(x,z,stride&&p.onGround()&&d<=1.85&&d>=1.2);
            if(far.apply(x,z)<.3&&p.onGround()&&Math.abs(rel.get().y-TrialRooms.treadTop2(n)/2.0)<.02)reached[0]++;
        };
        double[][] out={{.5,-6.5},{.5,-3.5},{.5,-1.5}};
        h.onEachTick(()->{switch(phase[0]){
            case 1->{ // the climb: through the door, then tread by tread, then onto the landing at the head
                if(reached[0]==-2){step.go(.5,-3.5,false);if(far.apply(.5,-3.5)<.3)reached[0]=-1;}
                else if(reached[0]==route.size()-1){step.go(1.5,-11.5,false);if(far.apply(1.5,-11.5)<.3&&p.onGround())phase[0]=2;}
                else next.run();
            }
            case 3->{next.run();if(reached[0]>=0&&route.get(reached[0])==8)phase[0]=4;} // up from under the water, and over the first gap
            case 5,7->{var r=rel.get();step.go(r.x,r.z,true);if(++held[0]>=40)phase[0]++;} // standing, the jump key held
            case 9->{step.go(4.5,-7.5,true);var r=rel.get();if(far.apply(4.5,-7.5)<.5&&r.y>=3.4)crossed[0]=true;if(++held[0]>=80)phase[0]=10;} // at a gap, under water
            case 11->{step.go(out[leg[0]][0],out[leg[0]][1],false);if(far.apply(out[leg[0]][0],out[leg[0]][1])<.3&&++leg[0]==out.length)phase[0]=12;} // down and out
            default->{}
        }});
        Runnable fresh=()->{ticks[0]=0;held[0]=0;wet[0]=false;under[0]=false;peak[0]=-99;p.setDeltaMovement(Vec3.ZERO);p.setJumping(false);p.zza=0;};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rising stair is loaded"))
                .thenExecute(()->{
                    p.setNoGravity(false);f.at(p,place,.5,0,-1.5);p.setYRot(180);
                    p.gameMode.useItemOn(p,f.level,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(inner.getCenter(),Direction.SOUTH,inner,false));
                    h.assertTrue(f.level.getBlockState(inner).getValue(DoorBlock.OPEN),"the door between the landing at the foot and the shaft opens to a hand");
                    fresh.run();phase[0]=1;
                })
                .thenWaitUntil(()->h.assertTrue(phase[0]==2,"the body climbs: at tread "+(reached[0]<0?reached[0]:route.get(reached[0]))+" of "+(TrialRooms.TREADS-1)+", "+rel.get()+", after "+ticks[0]+" ticks, the water at "+TrialRooms.water(f.level,b)))
                .thenExecute(()->{var r=rel.get();int w=TrialRooms.water(f.level,b);
                    h.assertTrue(Math.abs(r.y-(TrialRooms.HEAD+1))<.02&&!TrialRooms.onStair(b,p.position())&&p.position().distanceTo(Vec3.atBottomCenterOf(b.offset(1,TrialRooms.HEAD+1,-13)))<3,"it stands on the landing at the head, within reach of the far door: "+r);
                    h.assertTrue(LabyrinthPlaces.placeAt(f.origin,p.blockPosition())==place,"and is still in this room there");
                    h.assertTrue(!wet[0]&&high[0]>=4&&lead[0]>=4,"with dry feet the whole way: the water came up "+high[0]+" blocks behind it and was never nearer its feet than "+lead[0]+" (the water at "+w+" now, after "+ticks[0]+" ticks)");
                    h.assertTrue(ticks[0]<=500&&p.getHealth()==p.getMaxHealth(),"in "+ticks[0]+" ticks, unhurt");
                })
                .thenWaitUntil(()->h.assertTrue(TrialRooms.water(f.level,b)==0,"with the body at the head the shaft drains (the water at "+TrialRooms.water(f.level,b)+", the body at "+rel.get()+")"))
                .thenExecuteFor(3,()->{})
                // Caught at the foot: two blocks of water over the floor, and up the treads under it.
                .thenExecute(()->{f.at(p,place,.5,0,-4.5);TrialRooms.flood(f.level,b,2);fresh.run();reached[0]=-1;phase[0]=3;})
                .thenWaitUntil(()->h.assertTrue(phase[0]==4,"under two blocks of water the body walks up the treads: at tread "+(reached[0]<0?reached[0]:route.get(reached[0]))+", "+rel.get()+", after "+ticks[0]+" ticks, the water at "+TrialRooms.water(f.level,b)))
                .thenExecute(()->{
                    h.assertTrue(under[0]&&!f.level.getFluidState(p.blockPosition()).is(water)&&p.getAirSupply()>0,"it went under, walked out of the water on the treads and jumped the first gap, with air to spare ("+p.getAirSupply()+")");
                    // In the shaft's water nobody goes up.
                    f.at(p,place,-1.5,0,-7.5);TrialRooms.flood(f.level,b,8);fresh.run();phase[0]=5;
                })
                .thenWaitUntil(()->h.assertTrue(phase[0]==6,"the jump key is held in the shaft's water"))
                .thenExecute(()->{
                    h.assertTrue(under[0]&&peak[0]<.05,"on the shaft floor under the water, a body holding the jump key does not rise (highest "+peak[0]+")");
                    // In a pocket they do, and breathe.
                    f.at(p,place,6.5,4,-8.5);TrialRooms.flood(f.level,b,TrialRooms.LAYERS);fresh.run();phase[0]=7;
                })
                .thenWaitUntil(()->h.assertTrue(phase[0]==8,"the jump key is held in a pocket"))
                .thenExecute(()->{
                    h.assertTrue(f.level.getFluidState(b.offset(6,5,-9)).is(water),"the pocket's way in is still under water");
                    h.assertTrue(under[0]&&rel.get().y>4.6&&!p.isEyeInFluid(water),"in a pocket the same body comes up into its air ("+rel.get().y+")");
                    // With water over its feet a gap cannot be crossed.
                    f.at(p,place,4.5,3,-5.5);TrialRooms.flood(f.level,b,5);fresh.run();phase[0]=9;
                })
                .thenWaitUntil(()->h.assertTrue(phase[0]==10,"the body tries the first gap under water"))
                .thenExecute(()->{
                    h.assertTrue(!crossed[0]&&rel.get().y<2.5,"under the water a gap is not crossed: the body goes down where the tread is missing ("+rel.get()+")");
                    if(!f.level.getBlockState(inner).getValue(DoorBlock.OPEN))p.gameMode.useItemOn(p,f.level,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(inner.getCenter(),Direction.SOUTH,inner,false));
                    held[0]=0;leg[0]=0;phase[0]=11;
                })
                .thenWaitUntil(()->h.assertTrue(phase[0]==12,"under the water the body walks back to the door at the foot: "+rel.get()+", leg "+leg[0]))
                .thenExecute(()->{var r=rel.get();
                    h.assertTrue(r.z>-2&&Math.abs(r.y)<.02&&p.getAirSupply()>0&&!f.level.getFluidState(p.blockPosition()).is(water)&&!f.level.getFluidState(p.blockPosition().above()).is(water),"and out onto the dry landing, with air left ("+p.getAirSupply()+")");
                })
                .thenWaitUntil(()->h.assertTrue(TrialRooms.water(f.level,b)==0,"and with nobody left on the stair the water goes down"))
                .thenSucceed();
    }
    @AfterBatch(batch="rising_climb") public static void risingClimbDone(ServerLevel level){close();}
    /**
     * 0.4.851: the two steps before the last gap but one stand so high that the water never comes over a reader's head there. It kept anybody from jumping on all the same, and since somebody was on the stair it never went down: waiting, which is right in the pockets,
     * was in vain, and the shaft stayed full for everybody else.
     */
    @GameTest(template="empty",batch="rising_high",timeoutTicks=3000)
    public static void whoeverStandsOverTheHighestWaterHasItGoDownAgain(GameTestHelper h){
        var f=new Fixture(h);active=f;var place=LabyrinthPlace.RISING_STAIR;var p=f.player("rising_high",place);var b=f.base(place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.room(place).getLong("Clock")>0,"the rising stair is loaded"));
        for(int i:new int[]{36,37}){var cell=TrialRooms.ring(i);double top=TrialRooms.treadTop2(i)/2.0;
            seq=seq.thenExecute(()->{TrialRooms.flood(f.level,b,TrialRooms.LAYERS);p.setNoGravity(true);f.at(p,place,cell[0]+.5,top,cell[1]+.5);
                    h.assertTrue(TrialRooms.water(f.level,b)==TrialRooms.LAYERS&&TrialRooms.onStair(b,p.position())&&top<TrialRooms.LAYERS&&!f.level.getFluidState(BlockPos.containing(p.getEyePosition())).is(net.minecraft.tags.FluidTags.WATER),"at its highest it stands around whoever is on step "+i+", and not over their head: "+top+", eyes at "+(p.getEyeY()-b.getY()));})
                .thenIdle(20+TrialRooms.LAYERS*TrialRooms.DRAIN+20)
                .thenExecute(()->h.assertTrue(TrialRooms.water(f.level,b)==0,"it goes down under whoever waits on step "+i+": "+TrialRooms.water(f.level,b)+" of "+TrialRooms.LAYERS+" layers are left"));}
        // One step farther down it is over their head, and stays as long as they do.
        seq.thenExecute(()->{var cell=TrialRooms.ring(35);TrialRooms.flood(f.level,b,TrialRooms.LAYERS);f.at(p,place,cell[0]+.5,TrialRooms.treadTop2(35)/2.0,cell[1]+.5);})
            .thenIdle(60).thenExecute(()->h.assertTrue(TrialRooms.water(f.level,b)==TrialRooms.LAYERS&&f.level.getFluidState(BlockPos.containing(p.getEyePosition())).is(net.minecraft.tags.FluidTags.WATER),"over the head of whoever is on the step before, it stays: "+TrialRooms.water(f.level,b))).thenSucceed();
    }
    @AfterBatch(batch="rising_high") public static void risingHighDone(ServerLevel level){close();}

    /**
     * 0.4.599: an interior room stands in the slot it is carved in. The slots of a column stand one on another, each filled solid
     * before its room is carved; a room taller or deeper than its slot lies partly in the slot of the room over or under it, and
     * whichever of the two is carved second takes those rows. The rising stair lost its head that way, and ten rooms reached one
     * to four rows below their slots: the cistern hall, the fuse rooms, the gravity drift, both header tanks, the shelter, the
     * last swimmer's pool, the layered man's cellar, the Truant's ledge and the vacant flat. Each now stands on the row it needs
     * (LabyrinthPlaces.floorInSlot), and the ones that fitted stand where they did.
     */
    @GameTest(template="empty") public static void everyInteriorRoomStandsInTheSlotItIsCarvedIn(GameTestHelper h){
        var origin=new BlockPos(92000,80,92000);var out=new TreeMap<String,String>();
        for(var place:LabyrinthPlace.values()){
            // 0.4.842: a reader's own quiet rooms are not carved in slots. Each of them stands at an address of its own (HouseReadSites.base).
            if(place.room()==null||NovelRooms.outside(place)||NovelVignettes.isNovel(place)||LabyrinthMaze.isMaze(place)||HouseReadSites.kind(place)!=null)continue;
            var bounds=LabyrinthPlaces.placeBounds(origin,place);var slot=LabyrinthPlaces.slotBounds(origin,place);if(bounds==null||slot==null)continue;
            int below=slot.minY()-bounds.minY(),above=bounds.maxY()-slot.maxY();
            if(below>0||above>0)out.put(place.id(),(below>0?below+" below":"")+(below>0&&above>0?", ":"")+(above>0?above+" above":""));
        }
        h.assertTrue(out.isEmpty(),"every interior room stands in its own slot: "+out);
        // And the rule moved only the rooms that needed it: an ordinary hall's floor is on the fifth row of its slot as it was.
        for(var place:List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.GRAY_CORRIDOR,LabyrinthPlace.SOFT_FLOOR,LabyrinthPlace.STILL_LIGHT))
            h.assertTrue(LabyrinthPlaces.base(origin,place).getY()-LabyrinthPlaces.slotBounds(origin,place).minY()==5,place.id()+" stands on the fifth row of its slot");
        h.assertTrue(LabyrinthPlaces.base(origin,LabyrinthPlace.RISING_STAIR).getY()-LabyrinthPlaces.slotBounds(origin,LabyrinthPlace.RISING_STAIR).minY()==1,"the rising stair stands on the first");
        h.succeed();
    }

    /**
     * 0.4.388, the hall of many lengths (docs/MANY_LENGTHS_0_4_388.md): five lengths, each the same block for block as the next,
     * lit and walkable to the far door; a reader who walks the whole way is never moved back; one who sprints or jumps through a
     * middle length walks it again, one length back and facing the same way; nobody is moved back while someone else can see it;
     * the first and last lengths are free.
     */
    @GameTest(template="empty",batch="many_lengths",timeoutTicks=2400)
    public static void theHallOfManyLengthsSendsBackAReaderWhoHurries(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.MANY_LENGTHS;var walker=f.player("lengths_walker",place);var runner=f.player("lengths_runner",place);var b=f.base(place);
        var route=new ArrayList<Vec3>();
        for(int k=0;k<TrialRooms.LENGTHS;k++){var o=TrialRooms.lengthOrigin(k);
            for(double z=o.getZ()+.5;z>=o.getZ()-9.5;z-=.5)route.add(new Vec3(o.getX()+.5,0,z));
            for(double x=o.getX()+1;x<=o.getX()+3.5;x+=.5)route.add(new Vec3(x,0,o.getZ()-9.5));
            for(double z=o.getZ()-10;z>=o.getZ()-(k==TrialRooms.LENGTHS-1?10.5:11.5);z-=.5)route.add(new Vec3(o.getX()+3.5,0,z));}
        var step=new int[]{0};
        java.util.function.BiConsumer<ServerPlayer,BlockPos> at=(p,rel)->{f.at(p,place,rel.getX()+.5,0,rel.getZ()+.5);p.setOnGround(true);};
        java.util.function.Function<Integer,BlockPos> start=k->TrialRooms.lengthOrigin(k);
        java.util.function.Function<Integer,BlockPos> mid=k->TrialRooms.lengthOrigin(k).offset(0,0,-4);
        java.util.function.Function<Integer,BlockPos> bend=k->TrialRooms.lengthOrigin(k).offset(3,0,-10);
        var mark=new double[3];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall of many lengths is loaded"))
                .thenExecute(()->{
                    // The lengths a reader can be moved between (1 and 2, 2 and 3, 3 and 4) are the same; the first has the entry behind it and is never landed in.
                    for(int k=TrialRooms.FIRST_FOLD-1;k<TrialRooms.LAST_FOLD;k++){var o=TrialRooms.lengthOrigin(k);var n=TrialRooms.lengthOrigin(k+1);
                        for(int x=-2;x<=5;x++)for(int y=-1;y<=3;y++)for(int z=0;z>=-11;z--){var a=f.level.getBlockState(b.offset(o).offset(x,y,z));var c=f.level.getBlockState(b.offset(n).offset(x,y,z));
                            h.assertTrue(a==c,"length "+k+" and length "+(k+1)+" are the same at "+x+","+y+","+z+": "+a+" / "+c);}}
                    for(int k=0;k<TrialRooms.LENGTHS;k++){var o=TrialRooms.lengthOrigin(k);
                        f.body(b,o.getX()+.5,0,o.getZ()-4.5,1,"the straight of length "+k);f.body(b,o.getX()+3.5,0,o.getZ()-9.5,1,"the bend of length "+k);
                        h.assertTrue(f.level.getBlockState(b.offset(o).offset(0,2,-4)).getLightEmission()>0,"a lit lamp over length "+k);}
                    var door=TrialRooms.lengthsDoor();
                    h.assertTrue(f.level.getBlockState(b.offset(door)).getBlock() instanceof DoorBlock,"the far door round the last bend");f.body(b,door.getX()+.5,0,door.getZ()+1.5,1,"the way to the far door");
                    h.assertTrue(TrialMarks.kind(place)==place&&HazardVariety.tier(place)==2&&LabyrinthPacing.physicalTrial(place),"a second-tier physical trial, and a mark of its own");
                    f.at(runner,place,.5,0,400);
                })
                .thenExecuteFor(route.size(),()->{var v=route.get(Math.min(step[0],route.size()-1));step[0]++;f.at(walker,place,v.x,0,v.z);walker.setOnGround(true);})
                .thenIdle(3)
                .thenExecute(()->{h.assertTrue(TrialRooms.folds(walker)==0&&walker.getZ()-b.getZ()<TrialRooms.lengthOrigin(TrialRooms.LENGTHS-1).getZ()-9,"walking, a reader crosses every length once ("+TrialRooms.folds(walker)+" moved back)");
                    f.at(walker,place,.5,0,400);at.accept(runner,mid.apply(1));})
                .thenIdle(2).thenExecute(()->runner.setSprinting(true))
                .thenIdle(2).thenExecute(()->at.accept(runner,bend.apply(1)))
                .thenIdle(2).thenExecute(()->{mark[0]=runner.getYRot();at.accept(runner,start.apply(2));})
                .thenIdle(2).thenExecute(()->{var back=start.apply(1);
                    h.assertTrue(TrialRooms.folds(runner)==1&&Math.abs(runner.getX()-b.getX()-(back.getX()+.5))<.01&&Math.abs(runner.getZ()-b.getZ()-(back.getZ()+.5))<.01&&runner.getYRot()==(float)mark[0],
                            "sprinting through the second length, the reader is back at its start, one length back and facing the same way ("+runner.position().subtract(Vec3.atLowerCornerOf(b))+")");
                    runner.setSprinting(false);at.accept(runner,mid.apply(0));})
                .thenIdle(2).thenExecute(()->at.accept(runner,mid.apply(1)))
                .thenIdle(2).thenExecute(()->at.accept(runner,bend.apply(1)))
                .thenIdle(2).thenExecute(()->at.accept(runner,start.apply(2)))
                .thenIdle(2).thenExecute(()->{h.assertTrue(TrialRooms.folds(runner)==1&&TrialRooms.lengthOf(b,runner.getZ())==2,"walking it again, the reader goes on");runner.awardStat(net.minecraft.stats.Stats.JUMP);})
                .thenIdle(2).thenExecute(()->at.accept(runner,bend.apply(2)))
                .thenIdle(2).thenExecute(()->at.accept(runner,start.apply(3)))
                .thenIdle(2).thenExecute(()->{h.assertTrue(TrialRooms.folds(runner)==2&&TrialRooms.lengthOf(b,runner.getZ())==2,"a jump in a length counts as hurrying it");
                    at.accept(runner,mid.apply(2));runner.setSprinting(true);})
                .thenIdle(2).thenExecute(()->{runner.setSprinting(false);at.accept(runner,bend.apply(2));
                    f.at(walker,place,bend.apply(2).getX()+.5,0,bend.apply(2).getZ()+.5);walker.setYRot(180);walker.setYHeadRot(180);walker.setXRot(0);})
                .thenIdle(2).thenExecute(()->at.accept(runner,start.apply(3).offset(0,0,-1)))
                .thenExecuteFor(6,()->{})
                .thenExecute(()->{h.assertTrue(TrialRooms.folds(runner)==2&&TrialRooms.lengthOf(b,runner.getZ())==3,"while someone else watches, nobody is moved back");
                    walker.setYRot(-90);walker.setYHeadRot(-90);})
                .thenIdle(3)
                .thenExecute(()->{h.assertTrue(TrialRooms.folds(runner)==3&&TrialRooms.lengthOf(b,runner.getZ())==2,"once nobody sees it, the move back owed is made");
                    f.at(walker,place,.5,0,400);at.accept(runner,bend.apply(-1));runner.setSprinting(true);})
                .thenIdle(2).thenExecute(()->at.accept(runner,mid.apply(0)))
                .thenIdle(2).thenExecute(()->at.accept(runner,bend.apply(0)))
                .thenIdle(2).thenExecute(()->at.accept(runner,start.apply(1)))
                .thenIdle(2).thenExecute(()->{h.assertTrue(TrialRooms.folds(runner)==3&&TrialRooms.lengthOf(b,runner.getZ())==1,"the first length is free");
                    runner.setSprinting(false);at.accept(runner,mid.apply(3));})
                .thenIdle(2).thenExecute(()->at.accept(runner,bend.apply(3)))
                .thenIdle(2).thenExecute(()->at.accept(runner,start.apply(4)))
                .thenIdle(2).thenExecute(()->{runner.setSprinting(true);at.accept(runner,mid.apply(4));})
                .thenIdle(2).thenExecute(()->at.accept(runner,bend.apply(4)))
                .thenIdle(2).thenExecute(()->{var door=TrialRooms.lengthsDoor();at.accept(runner,door.offset(0,0,1));})
                .thenIdle(2).thenExecute(()->h.assertTrue(TrialRooms.folds(runner)==3&&runner.getZ()-b.getZ()<TrialRooms.lengthsDoor().getZ()+2.1,"and so is the last: the reader reaches the far door"))
                .thenSucceed();
    }
    @AfterBatch(batch="many_lengths") public static void manyLengthsDone(ServerLevel level){close();}

    /**
     * 0.4.389, the door that follows (docs/FOLLOWING_DOOR_0_4_389.md): nine framed doors in three walls with a passage behind
     * every one to the far door, two tall mirrors facing into the room; exactly one door stands open and never one a reader in
     * the room can see; turning to it shuts it and opens another out of sight; a reader standing in the doorway keeps it open
     * against anyone's look; a reader through into the passage no longer counts.
     */
    @GameTest(template="empty",batch="following_door",timeoutTicks=2400)
    public static void theDoorThatFollowsIsNeverWhereAnyoneIsLooking(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.FOLLOWING_DOOR;var reader=f.player("following_reader",place);var friend=f.player("following_friend",place);var b=f.base(place);
        var doors=TrialRooms.DOORWAYS;
        java.util.function.Supplier<Integer> open=()->{int found=-1,count=0;for(int i=0;i<doors.size();i++)if(f.level.getBlockState(b.offset(doors.get(i))).isAir()){found=i;count++;}return count>1?-2:found;};
        java.util.function.BiConsumer<ServerPlayer,Vec3> look=(p,target)->{var to=target.subtract(p.getEyePosition());float yaw=(float)Math.toDegrees(Math.atan2(-to.x,to.z));p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(0);};
        java.util.function.BiConsumer<ServerPlayer,Float> face=(p,yaw)->{p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(0);};
        var was=new int[2];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the door that follows is loaded"))
                .thenExecute(()->{
                    for(var d:doors){var side=TrialRooms.into(d).getClockWise();var trim=TrialRegistry.material("follow_trim");
                        h.assertTrue(f.level.getBlockState(b.offset(d).above(2)).is(trim)&&f.level.getBlockState(b.offset(d).relative(side)).is(trim)&&f.level.getBlockState(b.offset(d).relative(side.getOpposite()).above()).is(trim),"a frame round the door at "+d);
                        var behind=d.relative(TrialRooms.into(d).getOpposite());f.body(b,behind.getX()+.5,0,behind.getZ()+.5,1,"the passage behind the door at "+d);
                        var front=d.relative(TrialRooms.into(d));f.body(b,front.getX()+.5,0,front.getZ()+.5,1,"room in front of the door at "+d);}
                    for(int z=-1;z>=-13;z--){f.body(b,-6.5,0,z+.5,1,"the west passage at "+z);f.body(b,7.5,0,z+.5,1,"the east passage at "+z);}
                    for(int x=-7;x<=7;x++)f.body(b,x+.5,0,-12.5,1,"the north passage at "+x);
                    h.assertTrue(f.level.getBlockState(b.offset(0,0,-14)).getBlock() instanceof DoorBlock,"the far door, off the passage");
                    for(int x:new int[]{-3,3}){var low=f.level.getBlockState(b.offset(x,1,-1));var high=f.level.getBlockState(b.offset(x,2,-1));
                        h.assertTrue(low.is(TrialRegistry.MIRROR.get())&&low.getValue(TrialMirrorBlock.FACING)==Direction.NORTH&&!low.getValue(TrialMirrorBlock.UPPER)&&high.is(TrialRegistry.MIRROR.get())&&high.getValue(TrialMirrorBlock.UPPER)
                            &&f.level.getBlockEntity(b.offset(x,1,-1)) instanceof TrialMirrorBlock.Glass,"a tall mirror on the entry wall at "+x+", facing into the room");}
                    h.assertTrue(f.level.getBlockState(b.offset(0,3,-6)).getLightEmission()>0,"the room is lit");
                    h.assertTrue(TrialMarks.kind(place)==place&&HazardVariety.tier(place)==2&&LabyrinthPacing.physicalTrial(place),"a second-tier physical trial, and a mark of its own");
                    f.at(friend,place,.5,0,400);
                    f.at(reader,place,.5,0,-6.5);reader.setOnGround(true);face.accept(reader,180f);
                })
                .thenIdle(3)
                .thenExecute(()->{int o=open.get();h.assertTrue(o>=0,"exactly one door stands open ("+o+")");
                    h.assertTrue(!TrialRooms.doorwaySeen(f.level,List.of(reader),b,doors.get(o)),"and not one the reader can see");was[0]=o;
                    look.accept(reader,TrialRooms.doorwayFront(b,doors.get(o),1));})
                .thenIdle(2)
                .thenExecute(()->{int o=open.get();
                    h.assertTrue(o>=0&&o!=was[0]&&TrialBlock.is(f.level.getBlockState(b.offset(doors.get(was[0]))),TrialBlock.Kind.FOLLOW_PANEL),"turning to it, it is shut and another stands open ("+was[0]+" to "+o+")");
                    h.assertTrue(!TrialRooms.doorwaySeen(f.level,List.of(reader),b,doors.get(o)),"one the reader can't see");was[0]=o;
                    look.accept(reader,TrialRooms.doorwayFront(b,doors.get(o),1));})
                .thenIdle(2)
                .thenExecute(()->{int o=open.get();h.assertTrue(o>=0&&o!=was[0]&&!TrialRooms.doorwaySeen(f.level,List.of(reader),b,doors.get(o)),"and again: it is always behind");
                    // Backing into it: the reader stands in the doorway, the friend in the room looks straight at it.
                    var d=doors.get(o);was[0]=o;f.at(reader,place,d.getX()+.5,0,d.getZ()+.5);reader.setOnGround(true);
                    var front=d.relative(TrialRooms.into(d),3);f.at(friend,place,front.getX()+.5,0,front.getZ()+.5);friend.setOnGround(true);look.accept(friend,TrialRooms.doorwayFront(b,d,1));})
                .thenIdle(3)
                .thenExecute(()->{h.assertTrue(open.get()==was[0],"nobody's look shuts a door with someone standing in it");
                    var behind=doors.get(was[0]).relative(TrialRooms.into(doors.get(was[0])).getOpposite());
                    h.assertTrue(!TrialRooms.inFollowRoom(b,Vec3.atLowerCornerOf(b.offset(behind)).add(.5,1.6,.5)),"the passage behind the doors is not the room");
                    f.at(reader,place,behind.getX()+.5,0,behind.getZ()+.5);reader.setOnGround(true);})
                .thenIdle(3)
                .thenExecute(()->{int o=open.get();h.assertTrue(o>=0&&o!=was[0]&&!TrialRooms.doorwaySeen(f.level,List.of(friend),b,doors.get(o)),"once it is empty, the friend's look shuts it, and another opens out of the friend's sight");})
                .thenSucceed();
    }
    @AfterBatch(batch="following_door") public static void followingDoorDone(ServerLevel level){close();}

    /**
     * 0.4.588 (owner: "users should be able to remove player-placed torches/lights from the house"). In a gray corridor a reader
     * sets a torch down by the game's own placement and the House keeps it as theirs. The House moves it while nobody looks, and
     * where it now stands another reader takes it up by the game's own mining and is given the torch. A lamp the House stood
     * there itself does not give, nor does the floor; a light the House has taken without breaking is forgotten, so a lamp of
     * the House's stood in its place is not a reader's.
     */
    @GameTest(template="empty",batch="placed_lights",timeoutTicks=2400) public static void aLightAReaderSetDownCanBeTakenUpAgainAndTheHousesOwnCannot(GameTestHelper h){
        var f=new Fixture(h);var place=LabyrinthPlace.GRAY_CORRIDOR;var server=f.level.getServer();var b=f.base(place);h.assertTrue(b!=null,"the corridor's slot fits");
        f.built.add(place);var bounds=LabyrinthPlaces.placeBounds(f.origin,place);f.chunks.hold(f.level,new AABB(bounds.minX(),bounds.minY(),bounds.minZ(),bounds.maxX()+1,bounds.maxY()+1,bounds.maxZ()+1));
        f.ready(()->{
            var plan=LabyrinthMaze.layout(server,place);LabyrinthMaze.build(f.level,b,place,plan);
            var p=NativeTestPlayers.survival(h,"lights_setter");var peer=NativeTestPlayers.survival(h,"lights_peer");f.players.add(p);f.players.add(peer);
            // Both stand at the door with their backs to the corridor, so nothing down it is watched.
            for(var q:List.of(p,peer)){f.at(q,place,.5,0,-1.5);q.setNoGravity(true);}
            var floor=plan.floor().stream().filter(c->!LabyrinthMaze.nearFold(plan,c)&&c.getZ()<=-18).map(b::offset)
                .filter(c->f.level.getBlockState(c).isAir()&&f.level.getBlockState(c.above()).isAir()&&f.level.getBlockState(c.below()).isCollisionShapeFullBlock(f.level,c.below()))
                .sorted(Comparator.<BlockPos>comparingInt(c->c.getZ()).thenComparingInt(c->c.getX())).toList();
            h.assertTrue(floor.size()>=2,"the corridor has open floor far from its door: "+floor.size());
            var first=floor.get(0);var own=floor.get(floor.size()-1);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH,2));
            h.assertTrue(setDown(p,first.below())&&f.level.getBlockState(first).is(Blocks.TORCH)&&p.getMainHandItem().getCount()==1,"the game's own placement sets a torch on the corridor's floor");
            h.assertTrue(p.getUUID().equals(PlacedLights.setter(server,first))&&PlacedLights.count(server)==1,"and the House keeps it as a light that reader set down");
            h.assertTrue(!p.gameMode.destroyBlock(first.below())&&!f.level.getBlockState(first.below()).isAir(),"the floor under it does not give");
            h.assertTrue(LabyrinthLighting.rearrangeOne(f.level,f.origin,place,p)&&f.level.getBlockState(first).isAir(),"the House moves the torch while nobody looks");
            BlockPos found=null;for(var c:BlockPos.betweenClosed(bounds.minX(),bounds.minY(),bounds.minZ(),bounds.maxX(),bounds.maxY(),bounds.maxZ()))if(f.level.getBlockState(c).is(Blocks.TORCH))found=c.immutable();
            var at=found;h.assertTrue(at!=null&&!at.equals(first),"and stands it somewhere else");
            h.assertTrue(PlacedLights.setter(server,first)==null&&p.getUUID().equals(PlacedLights.setter(server,at)),"where it is still that reader's to take up");
            h.assertTrue(peer.gameMode.destroyBlock(at)&&f.level.getBlockState(at).isAir()&&PlacedLights.setter(server,at)==null&&PlacedLights.count(server)==0,"another reader takes it up by the game's own mining, and the House forgets it");
            h.assertTrue(f.level.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(2)).stream().anyMatch(e->e.getItem().is(Items.TORCH)),"and is given the torch");
            f.level.setBlock(own,Blocks.SOUL_LANTERN.defaultBlockState(),3);
            h.assertTrue(!peer.gameMode.destroyBlock(own)&&f.level.getBlockState(own).is(Blocks.SOUL_LANTERN),"a lamp the House stood there itself does not give");
            f.level.setBlock(own,Blocks.AIR.defaultBlockState(),3);
            h.assertTrue(setDown(p,own.below())&&f.level.getBlockState(own).is(Blocks.TORCH)&&PlacedLights.count(server)==1,"a second torch is kept as the first was");
            f.level.setBlock(own,Blocks.AIR.defaultBlockState(),3);PlacedLights.prune(server);
            h.assertTrue(PlacedLights.count(server)==0,"a light the House has taken without breaking is forgotten");
            f.level.setBlock(own,Blocks.SOUL_LANTERN.defaultBlockState(),3);
            h.assertTrue(!p.gameMode.destroyBlock(own)&&f.level.getBlockState(own).is(Blocks.SOUL_LANTERN),"so a lamp of the House's stood in its place is not a reader's");
            f.level.getEntitiesOfClass(ItemEntity.class,new AABB(b).inflate(40)).forEach(Entity::discard);
            h.succeed();
        });
    }
    /** Sets what the reader holds on top of this block, as a right-click on its upper face does. */
    private static boolean setDown(ServerPlayer p,BlockPos support){
        var hit=new BlockHitResult(support.getCenter().add(0,.5,0),Direction.UP,support,false);
        return p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,hit).consumesAction();
    }
    @AfterBatch(batch="placed_lights") public static void placedLightsDone(ServerLevel level){close();}
}
