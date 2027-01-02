package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.*;

/** 0.4.801, the Delivery Passage: the cages pushed and pulled, every way out reachable, the room, and the cages put back. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class DeliveryPassageTests {
    private DeliveryPassageTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.DELIVERY_PASSAGE;
    private static Fixture active;
    private static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel level;final BlockPos origin=new BlockPos(132000,80,132000),base;
        final HouseSavedData oldHouse;final LabyrinthData oldData;final NativeTestChunks chunks=new NativeTestChunks();final List<ServerPlayer> readers=new ArrayList<>();
        Fixture(GameTestHelper h){
            this.h=h;var server=h.getLevel().getServer();level=HouseTestLevel.get(server,NovelRooms.dimension(P));
            oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
            var store=server.overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
            base=LabyrinthPlaces.base(origin,P);var r=P.room();
            chunks.hold(level,new AABB(base.getX()+r.minX()-2,base.getY()+r.minY()-2,base.getZ()+r.minZ()-2,base.getX()+r.maxX()+3,base.getY()+r.maxY()+3,base.getZ()+18));
            active=this;
        }
        void build(){HallwayVariants.build(level,base,P);OnwardDoors.install(level,base,P);LabyrinthData.get(level.getServer()).setBuilt(LabyrinthBuilder.VERSION,origin);LabyrinthData.get(level.getServer()).setReady(P.id(),true);}
        ServerPlayer reader(String name,double x,double z){var p=NativeTestPlayers.survival(h,name);readers.add(p);p.teleportTo(level,base.getX()+x,base.getY(),base.getZ()+z,180,0);p.setNoGravity(true);return p;}
        BlockPos at(int x,int y,int z){return base.offset(x,y,z);}
        void ready(Runnable r){h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"the hall's chunks are resident")).thenExecute(r).thenSucceed();}
        @Override public void close(){for(var p:readers)NativeTestPlayers.remove(p);chunks.close();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);}
    }
    private static void close(){if(active!=null){active.close();active=null;}}
    private static boolean cage(Fixture f,int x,int z){var s=f.level.getBlockState(f.at(x,0,z));return DeliveryCageBlock.is(s)&&s.getValue(DeliveryCageBlock.HALF)==DoubleBlockHalf.LOWER&&DeliveryCageBlock.is(f.level.getBlockState(f.at(x,1,z)));}

    /** "Moving one cage opens the route but blocks a different doorway": from the start nothing is open, and every way out can be got to. */
    @GameTest(template="empty",batch="delivery_rules")
    public static void everyWayOutCanBeReached(GameTestHelper h){
        var start=new HashSet<DeliveryPassage.Cell>();for(var c:DeliveryPassage.START_CAGES)start.add(c.cell());
        var reach=DeliveryPassage.reach(start,DeliveryPassage.START);
        for(var way:List.of(DeliveryPassage.WEST_WAY,DeliveryPassage.EAST_WAY,DeliveryPassage.ROOM_WAY)){
            h.assertTrue(!reach.contains(way),"the cages stand between the way in and "+way);
            h.assertTrue(DeliveryPassage.solvable(start,way,400000),"pushing and pulling, a reader gets to "+way);
        }
        // Each side passage is shut off by a cage standing in front of it.
        var west=new HashSet<DeliveryPassage.Cell>();west.add(new DeliveryPassage.Cell(-1,DeliveryPassage.WEST_Z));
        h.assertTrue(!DeliveryPassage.reach(west,new DeliveryPassage.Cell(-1,DeliveryPassage.WEST_Z+1)).contains(DeliveryPassage.WEST_WAY)&&DeliveryPassage.reach(Set.of(),new DeliveryPassage.Cell(-1,DeliveryPassage.WEST_Z+1)).contains(DeliveryPassage.WEST_WAY),"a cage in front of the west passage shuts it");
        h.succeed();
    }

    /** Right-clicked, a cage goes a block away; crouching, a block nearer; never into another cage, a wall or a reader. */
    @GameTest(template="empty",batch="delivery_cages",timeoutTicks=2400)
    public static void cagesArePushedAndPulled(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();
            h.assertTrue(cage(f,-1,-5)&&cage(f,0,-5),"the first row stands across the corridor");
            var p=f.reader("cage_pusher",-.5,-3.5);
            DeliveryPassage.handle(f.level,f.at(-1,1,-5),p);
            h.assertTrue(!cage(f,-1,-5)&&cage(f,-1,-6),"pushed from the south by its top, it goes a block north, both halves");
            p.teleportTo(f.level,f.base.getX()-.5,f.base.getY(),f.base.getZ()-7.5,0,0);p.setShiftKeyDown(true);
            DeliveryPassage.handle(f.level,f.at(-1,0,-6),p);
            h.assertTrue(!cage(f,-1,-6)&&cage(f,-1,-7),"pulled from two blocks north, it comes a block towards the reader");
            DeliveryPassage.handle(f.level,f.at(-1,0,-7),p);
            h.assertTrue(cage(f,-1,-7),"pulled into the cell the reader stands in, it does not move");
            p.setShiftKeyDown(false);p.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()-11.5,180,0);
            DeliveryPassage.handle(f.level,f.at(0,0,-13),p);
            h.assertTrue(!cage(f,0,-13)&&cage(f,0,-14),"pushed from the south, the second row's east cage goes on north");
            var q=f.reader("cage_blocked",-.5,-11.5);
            DeliveryPassage.handle(f.level,f.at(-1,0,-13),q);
            h.assertTrue(cage(f,-1,-13)&&cage(f,-1,-14),"a cage with another behind it does not move");
            q.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()-12.5,90,0);
            DeliveryPassage.handle(f.level,f.at(-1,0,-13),q);
            h.assertTrue(cage(f,-1,-13),"nor into the wall");
            var r=f.reader("cage_in_the_way",-.5,-7.5);
            p.teleportTo(f.level,f.base.getX()-.5,f.base.getY(),f.base.getZ()-5.5,180,0);
            DeliveryPassage.handle(f.level,f.at(-1,0,-7),p);
            h.assertTrue(cage(f,-1,-7),"nor into a reader standing where it would go");
        });
    }
    @AfterBatch(batch="delivery_cages") public static void cagesDone(ServerLevel l){close();}

    /**
     * 0.4.826: a crouched reader pulls a cage with whatever they are carrying. The game keeps a crouched hand off a block while there is
     * anything in either hand, so a reader with a torch, or with a shield on the other arm, could push a cage and never pull one, and
     * nothing told them so.
     */
    @GameTest(template="empty",batch="delivery_hands",timeoutTicks=2400)
    public static void aCageIsPulledWhateverIsInTheHands(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();
            var p=f.reader("cage_torch",-.5,-2.5);p.setShiftKeyDown(true);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));
            click(f,p,-1,-5);h.assertTrue(cage(f,-1,-4)&&!cage(f,-1,-5),"with a torch in hand, the cage comes a block nearer: "+DeliveryPassage.cages(f.level,f.base));
            var q=f.reader("cage_shield",.5,-2.5);q.setShiftKeyDown(true);q.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.SHIELD));
            click(f,q,0,-5);h.assertTrue(cage(f,0,-4)&&!cage(f,0,-5),"and with a shield on the other arm: "+DeliveryPassage.cages(f.level,f.base));
        });
    }
    /** A right click as the game sends it: the main hand first, then the other hand if that did nothing. */
    private static void click(Fixture f,ServerPlayer p,int x,int z){
        var at=f.at(x,0,z);var hit=new BlockHitResult(at.getCenter().add(0,0,.5),Direction.SOUTH,at,false);
        for(var hand:InteractionHand.values())if(p.gameMode.useItemOn(p,f.level,p.getItemInHand(hand),hand,hit).consumesAction())return;
    }
    @AfterBatch(batch="delivery_hands") public static void handsDone(ServerLevel l){close();}

    /** "Behind the last cage is a room already furnished with the objects pictured on the boxes." */
    @GameTest(template="empty",batch="delivery_room",timeoutTicks=2400)
    public static void theRoomHasWhatTheBoxesSay(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();
            var r=P.room();var found=new HashSet<String>();
            for(int x=r.minX();x<=r.maxX();x++)for(int y=0;y<=2;y++)for(int z=DeliveryPassage.ROOM_NEAR;z>=r.minZ();z--){
                var s=f.level.getBlockState(f.at(x,y,z));
                if(s.getBlock() instanceof HouseholdFurnitureBlock&&s.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR)found.add("armchair");
                if(s.getBlock() instanceof VacantBlock&&s.getValue(VacantBlock.KIND)==VacantBlock.Kind.LAMP)found.add("lamp");
                if(s.getBlock() instanceof DeliveryRugBlock)found.add("rug");
                if(s.getBlock() instanceof PlaceForYouBlock&&s.getValue(PlaceForYouBlock.KIND)==PlaceForYouBlock.Kind.KETTLE)found.add("kettle");
                if(s.getBlock() instanceof FeetUpBlock&&s.getValue(FeetUpBlock.KIND)==FeetUpBlock.Kind.FLOOR_LAMP)found.add("standard_lamp");
                if(s.getBlock() instanceof HouseReadPropBlock&&s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.WALL_CLOCK)found.add("clock");
            }
            for(var picture:DeliveryCageBlock.Picture.values())h.assertTrue(found.contains(picture.getSerializedName()),"the room has the "+picture.getSerializedName()+" pictured on a box: "+found);
            // DP-04: already lived in. A book left face down on the armchair's seat and a throw over its back, under the lamp; built
            // twice, still one of each; nothing in the way of the route.
            HallwayVariants.build(f.level,f.base,P);
            var chair=f.at(-3,0,-31);var near=new AABB(chair).inflate(1.2);
            var lived=f.level.getEntities((net.minecraft.world.entity.Entity)null,near,e->e.getTags().contains(DeliveryPassage.LIVED_TAG));
            h.assertTrue(lived.size()==2,"a book on the seat and a throw over the back, once: "+lived.size());
            h.assertTrue(lived.stream().allMatch(e->e instanceof net.minecraft.world.entity.Display),"seen, not stood on");
            h.assertTrue(f.level.getBlockState(f.at(-4,1,-33)).getBlock() instanceof VacantBlock,"the lamp beside it");
            // The owner, December 8: "the items in the pushing boxes hallway are floating above their tables.... the rug is fucked
            // up and i assume that podium is not intended to be empty?"
            for(var on:new int[][]{{-4,-33},{3,-29}}){var under=f.at(on[0],0,on[1]);
                double top=f.level.getBlockState(under).getShape(f.level,under).max(net.minecraft.core.Direction.Axis.Y);
                h.assertTrue(top>=1-1e-6,"what stands on the table at "+on[0]+","+on[1]+" stands on its top, not over it: "+top);}
            var shade=f.level.getBlockState(f.at(3,1,-33));
            h.assertTrue(shade.getBlock() instanceof FeetUpBlock&&shade.getValue(FeetUpBlock.KIND)==FeetUpBlock.Kind.FLOOR_LAMP&&shade.getValue(FeetUpBlock.STAGE)>=1,"the standard lamp stands whole, its shade on its stem: "+shade);
            var cells=new HashSet<Integer>();
            for(int x=-2;x<=1;x++)for(int z=-30;z>=-33;z--){var rug=f.level.getBlockState(f.at(x,0,z));
                h.assertTrue(rug.getBlock() instanceof DeliveryRugBlock,"the rug lies at "+x+","+z+": "+rug);cells.add(rug.getValue(DeliveryRugBlock.CELL));
                h.assertTrue(rug.getValue(DeliveryRugBlock.CELL)==DeliveryRugBlock.cell(x+2,-30-z).getValue(DeliveryRugBlock.CELL),"its own share of the rug at "+x+","+z);}
            h.assertTrue(cells.size()==DeliveryRugBlock.WIDE*DeliveryRugBlock.DEEP,"one rug, each block its own share of it, not sixteen little rugs: "+cells.size());
            for(var door:P.doors())if(!door.name().equals("entry"))h.assertTrue(f.level.getBlockState(f.base.offset(door.rel())).getBlock() instanceof DoorBlock,"a door stands at "+door.name());
        });
    }
    @AfterBatch(batch="delivery_room") public static void roomDone(ServerLevel l){close();}

    /** DP-03, "give cages physical weight": a moved cage stands in its new cell at once, so its collision is the same for everyone, and
     * is seen rolling there from the old one over a quarter of a second; pushed again before it arrives, it is not doubled, and once
     * it has arrived it is the cage again and nothing is left behind. */
    @GameTest(template="empty",batch="delivery_roll",timeoutTicks=2400)
    public static void aCageIsSeenToRollIntoPlace(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();var server=f.level.getServer();int before=DeliveryPassage.cages(f.level,f.base).size();
            var p=f.reader("cage_roller",-.5,-3.5);DeliveryPassage.handle(f.level,f.at(-1,0,-5),p);
            h.assertTrue(cage(f,-1,-6)&&!cage(f,-1,-5),"it stands in its new cell at once");
            h.assertTrue(f.level.getBlockState(f.at(-1,0,-6)).getValue(DeliveryCageBlock.ROLLING)&&f.level.getBlockState(f.at(-1,1,-6)).getValue(DeliveryCageBlock.ROLLING),"while it is seen to roll there");
            var area=new AABB(f.at(-3,-1,-10)).inflate(6);
            java.util.function.Supplier<Integer> rolls=()->f.level.getEntities((net.minecraft.world.entity.Entity)null,area,e->e.getTags().contains(DeliveryPassage.ROLL_TAG)).size();
            h.assertTrue(rolls.get()==2,"the cage, top and bottom, seen in the old cell: "+rolls.get());
            p.teleportTo(f.level,f.base.getX()-.5,f.base.getY(),f.base.getZ()-4.5,180,0);
            DeliveryPassage.handle(f.level,f.at(-1,0,-6),p);
            h.assertTrue(cage(f,-1,-7)&&!cage(f,-1,-6)&&DeliveryPassage.cages(f.level,f.base).size()==before,"pushed again at once, it moves on and is not doubled");
            h.assertTrue(rolls.get()==2,"and only one cage is seen rolling: "+rolls.get());
            for(int i=0;i<DeliveryPassage.ROLL+1;i++)DeliveryPassage.roll(server);
            h.assertTrue(!f.level.getBlockState(f.at(-1,0,-7)).getValue(DeliveryCageBlock.ROLLING)&&!f.level.getBlockState(f.at(-1,1,-7)).getValue(DeliveryCageBlock.ROLLING),"arrived, it is the cage again");
            // The owner: "the boxes also flicker when interacted with". What slid over stays until the cage is surely drawn again.
            h.assertTrue(rolls.get()==2,"the cage is drawn again before what slid over is taken away, never neither: "+rolls.get());
            for(int i=0;i<DeliveryPassage.OVERLAP;i++)DeliveryPassage.roll(server);
            h.assertTrue(rolls.get()==0,"and then nothing is left of the roll: "+rolls.get());
        });
    }
    @AfterBatch(batch="delivery_roll") public static void rollDone(ServerLevel l){close();}

    /** 0.4.826: a cage pushed within a quarter of a second of leaving the game was rolled on by the next world opened, which asked the
     * closed one for its blocks and waited for ever. What another server left rolling is let go; its own hall mends itself. */
    @GameTest(template="empty",batch="delivery_roll_left",timeoutTicks=2400)
    public static void aCageLeftRollingIsNotRolledOnByAnotherServer(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();var p=f.reader("cage_leaver",-.5,-3.5);DeliveryPassage.handle(f.level,f.at(-1,0,-5),p);
            h.assertTrue(f.level.getBlockState(f.at(-1,0,-6)).getValue(DeliveryCageBlock.ROLLING),"seen to roll");
            DeliveryPassage.roll(null);
            // With nothing rolling, the hall's own look round clears what slid and draws the cage again.
            DeliveryPassage.idle(f.level.getServer());
            int left=f.level.getEntities((net.minecraft.world.entity.Entity)null,new AABB(f.at(-3,-1,-10)).inflate(6),e->e.getTags().contains(DeliveryPassage.ROLL_TAG)).size();
            h.assertTrue(left==0&&!f.level.getBlockState(f.at(-1,0,-6)).getValue(DeliveryCageBlock.ROLLING)&&cage(f,-1,-6),"let go by a server it is not on: "+left+" still sliding");
        });
    }
    @AfterBatch(batch="delivery_roll_left") public static void rollLeftDone(ServerLevel l){close();}

    /** The cages go back where they started once nobody has been in the hall for a minute, and not while somebody is. */
    @GameTest(template="empty",batch="delivery_reset",timeoutTicks=2400)
    public static void anEmptyHallPutsItsCagesBack(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();var server=f.level.getServer();
            var p=f.reader("cage_mover",-.5,-3.5);DeliveryPassage.handle(f.level,f.at(-1,0,-5),p);
            h.assertTrue(cage(f,-1,-6),"moved");
            for(int i=0;i<DeliveryPassage.AWAY/20+2;i++)DeliveryPassage.idle(server);
            h.assertTrue(cage(f,-1,-6),"with a reader in the hall, the cages stay as they were left");
            p.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()+30,0,0);
            for(int i=0;i<DeliveryPassage.AWAY/20-2;i++)DeliveryPassage.idle(server);
            h.assertTrue(cage(f,-1,-6),"not before a minute");
            for(int i=0;i<3;i++)DeliveryPassage.idle(server);
            h.assertTrue(cage(f,-1,-5)&&!cage(f,-1,-6),"after a minute of nobody, back where it started");
        });
    }
    @AfterBatch(batch="delivery_reset") public static void resetDone(ServerLevel l){close();}

    /** The reset never writes over what was left in the hall: with something dropped where a cage starts, it waits, and the thing is
     * still there; picked up, the cages go back. */
    @GameTest(template="empty",batch="delivery_kept",timeoutTicks=2400)
    public static void theResetWaitsForWhatIsLeftInTheWay(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();var server=f.level.getServer();
            var p=f.reader("cage_leaver",-.5,-3.5);DeliveryPassage.handle(f.level,f.at(-1,0,-5),p);
            h.assertTrue(cage(f,-1,-6),"moved");
            var at=f.at(-1,0,-5);var thing=new net.minecraft.world.entity.item.ItemEntity(f.level,at.getX()+.5,at.getY()+.1,at.getZ()+.5,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COMPASS));
            thing.setNoGravity(true);thing.setDeltaMovement(0,0,0);thing.setPickUpDelay(32767);
            h.assertTrue(f.level.addFreshEntity(thing),"something dropped where the cage started");
            p.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()+30,0,0);
            for(int i=0;i<DeliveryPassage.AWAY/20+4;i++)DeliveryPassage.idle(server);
            h.assertTrue(cage(f,-1,-6)&&!cage(f,-1,-5)&&thing.isAlive(),"the cages wait, and it is still there");
            thing.discard();
            for(int i=0;i<2;i++)DeliveryPassage.idle(server);
            h.assertTrue(cage(f,-1,-5)&&!cage(f,-1,-6),"picked up, the cages go back");
        });
    }
    @AfterBatch(batch="delivery_kept") public static void keptDone(ServerLevel l){close();}

    /**
     * Nobody is shut in by somebody else: with readers coming from any door at once (the way in, either side passage, the room), after
     * any push or pull any of them can make, everywhere somebody could have been standing still leads to a door, at once or in a few
     * pushes and pulls of their own.
     */
    @GameTest(template="empty",batch="delivery_rules",timeoutTicks=2000)
    public static void everyArrangementTwoReadersCanMakeLeavesAWayOut(GameTestHelper h){
        var doors=List.of(DeliveryPassage.START,DeliveryPassage.WEST_WAY,DeliveryPassage.EAST_WAY,DeliveryPassage.ROOM_WAY);
        var start=new HashSet<DeliveryPassage.Cell>();for(var c:DeliveryPassage.START_CAGES)start.add(c.cell());
        var seen=new HashSet<Set<DeliveryPassage.Cell>>();var todo=new ArrayDeque<Set<DeliveryPassage.Cell>>();seen.add(start);todo.add(start);
        int stuck=0,moves=0;String example=null;
        while(!todo.isEmpty()&&seen.size()<20000){
            var cages=todo.poll();
            var stood=new HashSet<DeliveryPassage.Cell>();for(var d:doors)stood.addAll(DeliveryPassage.reach(cages,d));
            for(var c:cages)for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
                var to=c.step(d);if(!DeliveryPassage.track(to)||cages.contains(to))continue;
                if(!stood.contains(c.step(d.getOpposite()))&&!stood.contains(to.step(d)))continue;
                var next=new HashSet<>(cages);next.remove(c);next.add(to);moves++;
                var checked=new HashSet<DeliveryPassage.Cell>();
                for(var x:stood){if(next.contains(x)||checked.contains(x))continue;var pocket=DeliveryPassage.reach(next,x);checked.addAll(pocket);
                    boolean out=false;for(var door:doors)if(pocket.contains(door)){out=true;break;}
                    for(var door:doors)if(!out&&DeliveryPassage.within(next,x,door,3))out=true;
                    if(!out){stuck++;if(example==null)example="moving "+c+" to "+to+" from "+cages+" shuts in "+x;}}
                if(seen.add(next))todo.add(next);
            }
        }
        h.assertTrue(stuck==0,stuck+" moves of "+moves+" shut somebody in, e.g. "+example);
        h.succeed();
    }
    /** 0.4.852: a string on the cages' track stops none of them, and does not keep them from being put back. */
    @GameTest(template="empty",batch="delivery_left",timeoutTicks=2400)
    public static void aStringOnTheTrackStopsNoCage(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();h.assertTrue(cage(f,-1,-5)&&NavigationAids.placeLine(f.level,f.at(-1,0,-6)),"a string lies behind the first cage");
            var p=f.reader("cage_after",-.5,-3.5);DeliveryPassage.handle(f.level,f.at(-1,1,-5),p);h.assertTrue(!cage(f,-1,-5)&&cage(f,-1,-6),"it goes a block north over it");
            h.assertTrue(NavigationAids.placeLine(f.level,f.at(-1,0,-5)),"and a string where it stood");p.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()+.5,0,0);
            f.level.getEntities((net.minecraft.world.entity.Entity)null,new AABB(f.at(-1,0,-5)).expandTowards(0,1,0),e->true).forEach(net.minecraft.world.entity.Entity::discard);
            h.assertTrue(DeliveryPassage.canReset(f.level,f.base),"the empty hall can put its cages back");
        });
    }
    @AfterBatch(batch="delivery_left") public static void aStringOnTheTrackStopsNoCageDone(ServerLevel l){close();}
    /** What this reader draws on both halves of a cage, on that side of it. */
    private static void draws(Fixture f,ServerPlayer q,double x,double z,int cx,int cz,Direction side){
        q.teleportTo(f.level,f.base.getX()+x,f.base.getY(),f.base.getZ()+z,0,0);q.setShiftKeyDown(false);q.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LabyrinthRegistry.CHALK.get()));
        for(int y=0;y<=1;y++){Hand.on(f.h,q,f.at(cx,y,cz),look->true,hit->hit.getDirection()==side,"a cage, to draw on it");f.h.assertTrue(f.level.getBlockState(f.at(cx,y,cz).relative(side)).is(HouseBlocks.CHALK_MARK.get()),"drawn on the cage on "+cx+" "+cz+", half "+y);}
        q.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()+.5,0,0);
    }
    /** From there, a hand on that cage, by way of whatever somebody else has drawn on the side toward them; the cell it has gone to then. */
    private static void rolls(Fixture f,ServerPlayer p,double x,double z,boolean pull,int cx,int cz,int tx,int tz,String what){
        p.teleportTo(f.level,f.base.getX()+x,f.base.getY(),f.base.getZ()+z,0,0);p.setShiftKeyDown(pull);BlockPos at=null;
        for(var side:Direction.Plane.HORIZONTAL){var s=f.level.getBlockState(f.at(cx,1,cz).relative(side));if(s.is(HouseBlocks.CHALK_MARK.get())&&s.getValue(ChalkMarkBlock.FACE)==side)at=f.at(cx,1,cz).relative(side);}
        Hand.on(f.h,p,at==null?f.at(cx,1,cz):at,what);p.setShiftKeyDown(false);f.h.assertTrue(cage(f,tx,tz)&&!cage(f,cx,cz),what+": "+DeliveryPassage.cages(f.level,f.base));
    }
    /** The chalk marks in the hall with nothing behind them. */
    private static List<String> hanging(Fixture f){
        var out=new ArrayList<String>();for(var at:BlockPos.betweenClosed(f.at(-7,-1,-28),f.at(7,3,1))){var s=f.level.getBlockState(at);if(s.is(HouseBlocks.CHALK_MARK.get())&&f.level.getBlockState(at.relative(s.getValue(ChalkMarkBlock.FACE).getOpposite())).isAir())out.add(at.subtract(f.base).toShortString());}
        return out;
    }
    /** 0.4.854: an arrow somebody has drawn on a cage is gone once the cage rolls on. It had stayed in the air where the cage had stood, over the whole of the way to it, and no hand but that of whoever drew it got the cage any farther. */
    @GameTest(template="empty",batch="delivery_drawn",timeoutTicks=2400)
    public static void anArrowOnACageIsInNobodysWayOnceItRolls(GameTestHelper h){
        var f=new Fixture(h);
        f.ready(()->{
            f.build();var q=f.reader("cage_draws",.5,.5);var p=f.reader("cage_rolls",-.5,-2.5);draws(f,q,-.5,-3.2,-1,-5,Direction.SOUTH);
            rolls(f,p,-.5,-2.5,false,-1,-5,-1,-6,"a hand on the arrow is a hand on the cage");rolls(f,p,-.5,-2.5,false,-1,-6,-1,-7,"and from the same spot they push it on");
            h.assertTrue(hanging(f).isEmpty(),"nothing is left in the air: "+hanging(f));
        });
    }
    @AfterBatch(batch="delivery_drawn") public static void anArrowOnACageIsInNobodysWayOnceItRollsDone(ServerLevel l){close();}
    /** 0.4.854: a cage with an arrow on it, pushed on into a side passage, can be pulled out again by anybody. The arrow had stayed in the mouth of the passage, and whoever looked in for the cage had it under their hand instead. */
    @GameTest(template="empty",batch="delivery_drawn_passage",timeoutTicks=2400)
    public static void aCageComesOutOfASidePassageAgainWhateverWasDrawnOnIt(GameTestHelper h){
        var f=new Fixture(h);int z=DeliveryPassage.WEST_Z;
        f.ready(()->{
            f.build();var q=f.reader("cage_draws",.5,.5);var p=f.reader("cage_pulls",-.5,-2.5);
            for(int at=-5;at>z;at--)rolls(f,p,-.5,at+2.5,false,-1,at,-1,at-1,"up the corridor to the side passage");
            rolls(f,p,.5,z+.5,false,-1,z,-2,z,"into its mouth");draws(f,q,.5,z+.5,-2,z,Direction.EAST);
            rolls(f,p,.5,z+.5,false,-2,z,-3,z,"and, with an arrow on it, farther in");rolls(f,p,.5,z+.5,true,-3,z,-2,z,"crouched, they pull it out again");
            h.assertTrue(hanging(f).isEmpty(),"nothing is left in the air: "+hanging(f));
        });
    }
    @AfterBatch(batch="delivery_drawn_passage") public static void aCageComesOutOfASidePassageAgainWhateverWasDrawnOnItDone(ServerLevel l){close();}
    /** 0.4.854: nor does anything hang in the hall once its cages have been put back; and what hangs there from before is gone a second after somebody has come into it. */
    @GameTest(template="empty",batch="delivery_drawn_reset",timeoutTicks=2400)
    public static void noArrowHangsWhereACageHasBeen(GameTestHelper h){
        var f=new Fixture(h);var wrong=new ArrayList<String>();var back=new ServerPlayer[1];var kept=List.of(f.at(0,0,-9),f.at(-1,1,-8),f.at(-1,0,-4));var faces=List.of(Direction.UP,Direction.EAST,Direction.SOUTH);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall's chunks are resident")).thenExecute(()->{
            f.build();var server=f.level.getServer();var q=f.reader("cage_draws",.5,.5);var p=back[0]=f.reader("cage_leaves",-.5,-2.5);
            rolls(f,p,-.5,-2.5,false,-1,-5,-1,-6,"pushed on");rolls(f,p,-.5,-3.5,false,-1,-6,-1,-7,"and on");draws(f,q,-.5,-4.5,-1,-7,Direction.SOUTH);
            for(var one:List.of(p,q))one.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()+30,0,0);
            for(int i=0;i<DeliveryPassage.AWAY/20+4;i++)DeliveryPassage.idle(server);
            h.assertTrue(cage(f,-1,-5)&&!cage(f,-1,-7),"a minute after everybody has gone the cages are back");if(!hanging(f).isEmpty())wrong.add("where a cage was put back from: "+hanging(f));
            for(var at:BlockPos.betweenClosed(f.at(-1,0,-10),f.at(0,2,-6)))f.level.setBlock(at,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
            var mark=HouseBlocks.CHALK_MARK.get().defaultBlockState();f.level.setBlock(f.at(0,1,-8),mark.setValue(ChalkMarkBlock.FACE,Direction.NORTH),3);f.level.setBlock(f.at(-1,2,-9),mark,3);
            for(int i=0;i<3;i++)h.assertTrue(NavigationAids.placeChalk(f.level,kept.get(i),faces.get(i),Direction.EAST),"and arrows on the floor, on a wall and on a cage");
            p.teleportTo(f.level,f.base.getX()+.5,f.base.getY(),f.base.getZ()-1.5,0,0);
        }).thenExecuteFor(25,()->Leap.keys(back[0],180,false,false)).thenExecute(()->{
            if(!hanging(f).isEmpty())wrong.add("left from before: "+hanging(f));for(var at:kept)if(!f.level.getBlockState(at).is(HouseBlocks.CHALK_MARK.get()))wrong.add("an arrow on something that stands there is gone: "+at.subtract(f.base));
            h.assertTrue(wrong.isEmpty(),"arrows in the air, "+String.join("; ",wrong));
        }).thenSucceed();
    }
    @AfterBatch(batch="delivery_drawn_reset") public static void noArrowHangsWhereACageHasBeenDone(ServerLevel l){close();}
}
