package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID + "_doors")
@PrefixGameTestTemplate(false)
public final class HallwayCarveTests {
    private record Held(ServerLevel level, ChunkPos chunk, BlockPos key) {}
    private static final List<Held> held = new ArrayList<>();
    private static BuildBlocks.Plan plan;
    private static ServerPlayer player;
    private static HouseSavedData oldHouse;
    private static LabyrinthData oldLab;

    private static void hold(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        var r = place.room();
        for (int x = (base.getX()+r.minX()-10)>>4; x <= (base.getX()+r.maxX()+10)>>4; x++)
            for (int z = (base.getZ()+r.minZ()-10)>>4; z <= (base.getZ()+22)>>4; z++) {
                var chunk = new ChunkPos(x,z);
                level.getChunkSource().addRegionTicket(TicketType.PORTAL,chunk,3,base);
                level.getChunk(x,z); held.add(new Held(level,chunk,base));
            }
    }

    private static void cleanup(ServerLevel level) {
        if (player != null) { NativeTestPlayers.remove(player); player = null; }
        if (oldHouse != null) {
            level.getServer().overworld().getDataStorage().set("the_oldest_house",oldHouse);
            level.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",oldLab);
            oldHouse = null; oldLab = null;
        }
        for (Held ticket : held)
            ticket.level.getChunkSource().removeRegionTicket(TicketType.PORTAL,ticket.chunk,3,ticket.key);
        held.clear(); plan = null;
        HouseTransitionEvents.clearAll(); LabyrinthBuilder.clearAll();
        HouseChunkKeeper.release(level.getServer());
    }

    @AfterBatch(batch="door_boundary") public static void boundaryDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_winchester") public static void winchesterDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_rabbit") public static void rabbitDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_bar") public static void barDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_grass") public static void grassDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_way_out") public static void wayOutDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_finish") public static void finishDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_cut_short") public static void cutShortDone(ServerLevel level) { if(kept!=null)kept.close(); kept=null; cleanup(level); }
    @AfterBatch(batch="door_cut_people") public static void cutPeopleDone(ServerLevel level) {
        if(asTheyCome!=null)net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(asTheyCome); asTheyCome=null; if(kept!=null)kept.close(); kept=null; cleanup(level);
    }
    /** Whoever comes into a room while a case is on; the case says what is done about it. */
    private static java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> asTheyCome;
    @AfterBatch(batch="door_maze") public static void mazeDone(ServerLevel level) { cleanup(level); }
    @AfterBatch(batch="door_chalk") public static void chalkDone(ServerLevel level) { cleanup(level); }
    private static NativeTestChunks kept;

    /** The record of a building that is through with every place but one. */
    private static net.minecraft.nbt.CompoundTag allBut(BlockPos origin, LabyrinthPlace one) {
        var progress=new net.minecraft.nbt.CompoundTag(); var built=new net.minecraft.nbt.ListTag();
        for(var place:LabyrinthPlace.values())if(place.slot()>=0&&place!=one)built.add(net.minecraft.nbt.StringTag.valueOf(place.id()));
        progress.putLong("Origin",origin.asLong()); progress.putInt("Version",LabyrinthBuilder.VERSION); progress.put("Built",built);
        return progress;
    }

    /** A manor at `origin` all of whose places stand but one, as a restart finds it: that one is what the House builds next. */
    private static void allButOne(net.minecraft.server.MinecraftServer server, BlockPos origin, LabyrinthPlace one) {
        HouseTestLevel.get(server,HouseDimensions.INTERIOR); HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        oldHouse=HouseSavedData.get(server); oldLab=LabyrinthData.get(server);
        var house=new HouseSavedData(); house.markSpawned(origin); house.markInteriorInitialized();
        var data=new LabyrinthData(); data.setState(LabyrinthBuilder.PROGRESS,allBut(origin,one));
        server.overworld().getDataStorage().set("the_oldest_house",house);
        server.overworld().getDataStorage().set("the_oldest_house_labyrinth",data);
        LabyrinthBuilder.clearAll();
    }

    /**
     * 0.4.835: the countryside of The Way Out is some 360,000 blocks of land and half as many of woods, and it was laid in one tick: a second here,
     * five on a slower machine, in which nobody in that world could move. It grows a little at a time now, and is all there when it is done.
     */
    @GameTest(template="empty",batch="door_way_out",timeoutTicks=24000)
    public static void theWayOutGrowsALittleAtATime(GameTestHelper h) {
        var server=h.getLevel().getServer(); var place=LabyrinthPlace.WAY_OUT; var origin=new BlockPos(113000,80,113000); allButOne(server,origin,place);
        var level=HouseTestLevel.get(server,HouseDimensions.OUTSIDE); var base=LabyrinthPlaces.base(origin,place);
        var land=new ArrayList<BlockPos>(); int wide=WayOutRooms.WALK+WayOutRooms.BEYOND;
        for(int x=-wide;x<=wide;x+=4)for(int z=WayOutRooms.WALK_FAR-WayOutRooms.BEYOND;z<=WayOutRooms.WALK_BACK+WayOutRooms.BEYOND;z+=4)land.add(base.offset(x,WayOutRooms.height(x,z)-5,z));
        int[] lies={0,0,0}; h.assertTrue(land.size()>4000,"looked at in "+land.size()+" spots");
        h.onEachTick(()->{
            boolean done=LabyrinthBuilder.ensureBuilt(server);
            int now=0; for(var at:land)if(Chunks.here(level,at)&&level.getBlockState(at).is(Blocks.STONE))now++;
            lies[1]=Math.max(lies[1],now-lies[0]); lies[0]=now; lies[2]=Math.max(lies[2],now);
            if(!done)return; // By now the ground has been let go, and is not there to be looked at any more.
            h.assertTrue(lies[2]==land.size(),"the land lay in every one of "+land.size()+" spots looked at, not in "+lies[2]);
            h.assertTrue(level.getBlockState(base.offset(0,0,1)).getBlock() instanceof DoorBlock,"with the door that leads into it: "+level.getBlockState(base.offset(0,0,1)));
            h.assertTrue(lies[1]*20<=land.size(),"and at most a twentieth of it came in any one tick: "+lies[1]+" of "+land.size());
            h.succeed();
        });
    }

    /**
     * 0.4.835: a place goes up over many ticks, and the server may stop between two of them. The next start builds it from the beginning. What had
     * been stood there by then comes back with its ground, and goes before the second building begins, or it would be there twice. In a place that
     * stood already, and was being carved again by an operator's wish, whatever is there is left alone: it may be a reader's.
     */
    @GameTest(template="empty",batch="door_cut_short",timeoutTicks=24000)
    public static void aPlaceAStopCutShortIsBuiltAgainAndHoldsNothingTwice(GameTestHelper h) {
        var server=h.getLevel().getServer(); var place=LabyrinthPlace.WINCHESTER; var origin=new BlockPos(115000,80,115000); allButOne(server,origin,place);
        var level=HouseTestLevel.get(server,NovelRooms.dimension(place)); var base=LabyrinthPlaces.base(origin,place);
        kept=new NativeTestChunks(); kept.hold(level,net.minecraft.world.phys.AABB.of(LabyrinthPlaces.slotBounds(origin,place)));
        var stood=new net.minecraft.world.entity.decoration.ArmorStand[1]; int[] part={0}; var floor=new net.minecraft.world.level.block.state.BlockState[1];
        Runnable stand=()->{stood[0]=new net.minecraft.world.entity.decoration.ArmorStand(level,base.getX()+.5,base.getY(),base.getZ()-4.5); stood[0].setNoGravity(true); h.assertTrue(level.addFreshEntity(stood[0]),"something stands there");};
        h.onEachTick(()->{
            if(!kept.ready())return;
            boolean done=LabyrinthBuilder.ensureBuilt(server); boolean atWork=LabyrinthBuilder.describePending().contains("(recorded)");
            switch(part[0]){
                case 0->{
                    h.assertTrue(!done,"it is not built without having been seen half done"); if(!atWork)return;
                    stand.run(); LabyrinthBuilder.clearAll(); part[0]++; // The server stops, and starts again.
                }
                case 1->{
                    if(!done)return;
                    h.assertTrue(stood[0].isRemoved(),"what the first building had stood there is gone from the second");
                    h.assertTrue(LabyrinthData.get(server).door(place.entryDoorId())!=null,"and the place stands, with its doors");
                    // Now it is carved again while the House stands, and the server stops half-way through that.
                    var progress=allBut(origin,place); progress.putString("Begun",place.id());
                    LabyrinthData.get(server).setState(LabyrinthBuilder.PROGRESS,progress); LabyrinthBuilder.clearAll();
                    floor[0]=level.getBlockState(base.offset(0,-1,-4)); h.assertTrue(!floor[0].isAir()&&!floor[0].is(Blocks.WHITE_TERRACOTTA),"there is a floor: "+floor[0]);
                    level.setBlock(base.offset(0,-1,-4),Blocks.WHITE_TERRACOTTA.defaultBlockState(),2); stand.run(); part[0]++;
                }
                case 2->{
                    if(!done)return;
                    h.assertTrue(level.getBlockState(base.offset(0,-1,-4))==floor[0],"that one is finished too, not left as the stop found it: "+level.getBlockState(base.offset(0,-1,-4)));
                    h.assertTrue(!stood[0].isRemoved(),"and nothing in it that was there before is taken away");
                    h.succeed();
                }
            }
        });
    }

    /**
     * 0.4.835: many a story makes its people once, writes down that it has, and never makes others. When a stop cuts the building short after that, the
     * half-built place is cleared, and with the note left standing Harrigan's study would have stood empty for good: he and the two telephones had been
     * in it. So what a building has written down is noted with it, saved with it, and taken back before it begins again.
     */
    @GameTest(template="empty",batch="door_cut_people",timeoutTicks=24000)
    public static void whoeverABuildingHadMadeWhenItWasCutShortIsMadeAgain(GameTestHelper h) {
        var server=h.getLevel().getServer(); var place=LabyrinthPlace.HARRIGAN; var origin=new BlockPos(117000,80,117000); allButOne(server,origin,place);
        var level=HouseTestLevel.get(server,NovelRooms.dimension(place)); var slot=net.minecraft.world.phys.AABB.of(LabyrinthPlaces.slotBounds(origin,place));
        kept=new NativeTestChunks(); kept.hold(level,slot);
        java.util.function.Supplier<List<String>> study=()->level.getEntities((net.minecraft.world.entity.Entity)null,slot,e->e instanceof LiteraryActor||e instanceof net.minecraft.world.entity.decoration.ItemFrame).stream()
                .map(e->e instanceof net.minecraft.world.entity.decoration.ItemFrame frame?frame.getItem().getItem().toString():"somebody").sorted().toList();
        var first=new ArrayList<String>();
        // 0.4.838: the slice in which they are made is used up by them. A quick machine had been through with the rest of the study in the same tick,
        // and there was nothing left to be cut short.
        long slice=java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(20);
        asTheyCome=event->{if(event.getLevel()==level&&slot.contains(event.getEntity().position()))for(long from=System.nanoTime();System.nanoTime()-from<slice;)Thread.onSpinWait();};
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class,asTheyCome);
        h.onEachTick(()->{
            if(!kept.ready())return;
            boolean done=LabyrinthBuilder.ensureBuilt(server);
            if(first.isEmpty()){
                h.assertTrue(!done,"it is not built without having been seen half done"); first.addAll(study.get()); if(first.isEmpty())return;
                h.assertTrue(first.size()==3&&first.contains("somebody"),"Harrigan and the two telephones are in the study: "+first);
                // The server stops, and starts again with what it has saved.
                LabyrinthBuilder.clearAll();
                server.overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.FACTORY.deserializer().apply(LabyrinthData.get(server).save(new net.minecraft.nbt.CompoundTag(),server.registryAccess()),server.registryAccess()));
                return;
            }
            if(!done)return;
            h.assertTrue(study.get().equals(first),"they are in it again, once each: "+study.get()+", and were "+first);
            h.succeed();
        });
    }

    /**
     * 0.4.835: the explorer's arrow on a hall's floor goes into the same list as the chalk of the readers. A hall that is built again, because a stop cut its
     * first building short, takes back what that building had written down and nothing else: what a reader drew meanwhile is still theirs to rub out.
     */
    @GameTest(template="empty",batch="door_chalk",timeoutTicks=2400)
    public static void aHallThatIsBuiltAgainForgetsNoReadersChalk(GameTestHelper h) {
        var server=h.getLevel().getServer(); var origin=new BlockPos(118000,80,118000); var place=LabyrinthPlace.BENT_HALL; allButOne(server,origin,place);
        var level=HouseTestLevel.get(server,HouseDimensions.INTERIOR); var base=LabyrinthPlaces.base(origin,place); hold(level,base,place);
        var data=LabyrinthData.get(server); var before=new net.minecraft.nbt.CompoundTag(); var slot=LabyrinthPlaces.slotBounds(origin,place);
        player=NativeTestPlayers.survival(h,"hall_chalk"); player.teleportTo(level,base.getX()+.5,base.getY(),base.getZ()+3.5,180,0); // The vestibule before its door.
        java.util.function.IntSupplier arrows=()->(int)data.state("navigation_marks").getList("Marks",10).stream().filter(mark->slot.isInside(BlockPos.of(((net.minecraft.nbt.CompoundTag)mark).getLong("Pos")))).count();
        data.noting(before,()->LabyrinthBuilder.buildOne(server,place)); int drawn=arrows.getAsInt();
        h.assertTrue(drawn>0,"the explorer has left an arrow in the hall");
        var theirs=player.blockPosition().above(40); // High over the hall, where nothing of it is.
        NavigationAids.remember(level,theirs,player.getUUID(),true);
        LabyrinthBuilder.sweep(level,base,place,slot,before); LabyrinthBuilder.buildOne(server,place);
        h.assertTrue(NavigationAids.erase(player,theirs),"the mark a reader drew while the hall was being built is still theirs to rub out");
        h.assertTrue(arrows.getAsInt()==drawn,"and the explorer's stand in the list once: "+arrows.getAsInt()+", and were "+drawn); h.succeed();
    }

    /** 0.4.835: a maze is laid from a plan now like most of the House, and the corners where its walls end are furnished once the plan has run. */
    @GameTest(template="empty",batch="door_maze",timeoutTicks=2400)
    public static void theCornersOfAMazeAreFurnished(GameTestHelper h) {
        var server=h.getLevel().getServer(); var origin=new BlockPos(116000,80,116000); allButOne(server,origin,LabyrinthPlace.GRAY_CORRIDOR);
        var level=HouseTestLevel.get(server,HouseDimensions.INTERIOR); int corners=0;
        for(var maze:List.of(LabyrinthPlace.GRAY_CORRIDOR,LabyrinthPlace.FOLDED_MAZE,LabyrinthPlace.DEEP_MAZE,LabyrinthPlace.ABYSS_MAZE)){
            var base=LabyrinthPlaces.base(origin,maze); hold(level,base,maze); h.assertTrue(LabyrinthBuilder.buildOne(server,maze),maze+" is built");
            for(var corner:LabyrinthDomestic.mazeFragments(maze,LabyrinthMaze.layout(server,maze))){
                var at=switch(corner.room()){case DINING->corner.back(); case LAUNDRY->corner.back().relative(corner.into().getCounterClockWise()); default->null;};
                if(at==null)continue;
                corners++; var stands=level.getBlockState(base.offset(at));
                h.assertTrue(stands.getBlock() instanceof HouseholdFurnitureBlock,"in "+maze+" the "+corner.room()+" has more than planks for furniture: "+stands);
            }
        }
        h.assertTrue(corners>0,"some corner of the four mazes is a laundry or has a table"); h.succeed();
    }

    private static List<net.minecraft.world.level.block.state.BlockState> states(ServerLevel level, BlockPos low, BlockPos high) {
        var out=new ArrayList<net.minecraft.world.level.block.state.BlockState>(); for(var at:BlockPos.betweenClosed(low,high))out.add(level.getBlockState(at)); return out;
    }
    /** How many blocks of the two are not the same, and what the first few of them are. */
    private static String apart(List<net.minecraft.world.level.block.state.BlockState> one, List<net.minecraft.world.level.block.state.BlockState> two) {
        var differ=java.util.stream.IntStream.range(0,one.size()).filter(i->one.get(i)!=two.get(i)).boxed().toList();
        return differ.isEmpty()?"none":differ.size()+" ("+String.join("; ",differ.stream().limit(3).map(i->one.get(i)+" and "+two.get(i)).toList())+")";
    }

    /**
     * 0.4.835: what goes over a scene once its builder is through with it (its lamps, whatever would fall, the woods at its edge, what grows, the
     * furniture of its rooms) had all come in the one tick after its last slice, up to half a second of it. It is written down now like the scene
     * itself, which changes nothing yet, runs in slices, and leaves what it left when it was done at once.
     */
    @GameTest(template="empty",batch="door_finish",timeoutTicks=2400)
    public static void theFinishingPassesAreWrittenDownLikeTheSceneItself(GameTestHelper h) {
        var server=h.getLevel().getServer(); var origin=new BlockPos(114000,80,114000); allButOne(server,origin,LabyrinthPlace.WAY_OUT);
        for(var place:List.of(LabyrinthPlace.HILL_NURSERY,LabyrinthPlace.HOLY_RABBIT)){
            var level=HouseTestLevel.get(server,NovelRooms.dimension(place)); var base=LabyrinthPlaces.base(origin,place); hold(level,base,place);
            var r=place.room(); var low=base.offset(r.minX()-14,r.minY()-6,r.minZ()-14); var high=base.offset(r.maxX()+14,r.maxY()+14,r.maxZ()+20);
            Runnable author=()->{
                for(var body:level.getEntities((net.minecraft.world.entity.Entity)null,net.minecraft.world.phys.AABB.encapsulatingFullBlocks(low,high)))body.discard();
                BuildBlocks.whole(level,()->BuildBlocks.box(level,low,high,Blocks.AIR.defaultBlockState(),18));
                LabyrinthBuilder.prefillGameTest(level,origin,place); ScenePolish.forget(server,origin,place);
                BuildBlocks.whole(level,()->LabyrinthBuilder.author(server,level,base,place));
            };
            author.run(); ScenePolish.polishOnce(level,origin,place); var once=states(level,low,high);
            author.run(); var bare=states(level,low,high); h.assertTrue(!bare.equals(once),place+" has something done to it");
            BuildBlocks.record(level,()->ScenePolish.apply(level,base,place));
            var early=apart(bare,states(level,low,high)); h.assertTrue(early.equals("none"),"writing down what goes over "+place+" changes nothing of it yet: "+early);
            plan=BuildBlocks.record(level,()->ScenePolish.polishOnce(level,origin,place));
            early=apart(bare,states(level,low,high)); h.assertTrue(early.equals("none"),"nor does all that comes after its builder: "+early);
            int slices=1; while(!plan.tick())slices++;
            h.assertTrue(slices>1,place+" is not finished in one slice");
            var end=apart(once,states(level,low,high)); h.assertTrue(end.equals("none"),place+" stands as it does when all is done at once: "+end);
            h.assertTrue(SceneCraft.done(server,origin,place),place+" is known to be composed");
        }
        h.succeed();
    }

    /**
     * 0.4.586 (owner: "grass isn't rendering/behaving correctly in the in-the-tall grass vignette"): the county road built as the
     * House builds it, from a recorded plan in slices. The field's stems used to be written into the level while the plan was
     * still being recorded, and the plan's clearing of the place then took them out, leaving a lawn with tufts on the old fence
     * posts. The story's own cases build the road directly and never saw it.
     */
    @GameTest(template="empty",batch="door_grass",timeoutTicks=2400)
    public static void slicedFieldKeepsItsGrass(GameTestHelper h) {
        var level=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.OUTSIDE);
        var base=new BlockPos(112000,80,112000); var place=LabyrinthPlace.TALL_GRASS; hold(level,base,place);
        plan=BuildBlocks.record(level,()->LiteraryRooms.build(level,base,place));
        h.assertTrue(!YardBlock.is(level.getBlockState(base.offset(10,0,-40)),YardBlock.Kind.GRASS),"recording the road writes nothing into the level, the grass included");
        h.onEachTick(()->{
            boolean done=plan.tick(); h.assertTrue(plan.lastVisits()<=BuildBlocks.MAX_VISITS,"every slice has a hard position limit");
            if (!done) return;
            // Past the old fence line the field is close: every column stands three high, all the way across and all the way in.
            int columns=0,standing=0;
            for(int z=TallGrassSite.FENCE_Z-1;z>=TallGrassSite.GRASS_N;z--)for(int x=TallGrassSite.FIELD_W;x<=TallGrassSite.FIELD_E;x++){
                if(TallGrassSite.heart(x,z))continue;columns++;boolean whole=true;
                for(int y=0;y<3;y++)whole&=YardBlock.is(level.getBlockState(base.offset(x,y,z)),YardBlock.Kind.GRASS)&&level.getBlockState(base.offset(x,y,z)).getValue(YardBlock.STAGE)==y;
                if(whole)standing++;}
            h.assertTrue(columns>8000&&standing==columns,"the field stands in the finished place: "+standing+" of "+columns+" columns three high");
            // The first rows are thin, so the road shows back through them; they are not bare.
            int first=0;for(int x=TallGrassSite.FIELD_W;x<=TallGrassSite.FIELD_E;x++)for(int z=TallGrassSite.GRASS_S;z>TallGrassSite.FIRST_ROWS;z--)if(YardBlock.is(level.getBlockState(base.offset(x,0,z)),YardBlock.Kind.GRASS))first++;
            h.assertTrue(first>100&&first<(TallGrassSite.FIELD_E-TallGrassSite.FIELD_W+1)*(TallGrassSite.GRASS_S-TallGrassSite.FIRST_ROWS),"the first rows are thin and not bare: "+first+" stems");
            h.assertTrue(YardBlock.is(level.getBlockState(base.offset(TallGrassSite.HEART)),YardBlock.Kind.CAP)&&YardBlock.is(level.getBlockState(base.offset(TallGrassSite.HEART.getX()+2,0,TallGrassSite.HEART.getZ())),YardBlock.Kind.TRAMPLED),"the heart is trampled round the cap");
            h.assertTrue(YardBlock.is(level.getBlockState(base.offset(TallGrassSite.WAGON_NOSE_X,0,TallGrassSite.WAGON_Z1)),YardBlock.Kind.NOSE),"the wagon is on the shoulder");
            h.succeed();
        });
    }

    /**
     * 0.4.441 (owner: the pool table "is not physically in last_orders"): the bar built as the House builds it, from a recorded plan
     * in slices. The table used to be written into the level while the plan was still being recorded, and the plan's clearing of the
     * room then took it out; the literary fixtures build rooms directly and never saw it.
     */
    @GameTest(template="empty",batch="door_bar",timeoutTicks=2400)
    public static void slicedBarKeepsItsPoolTable(GameTestHelper h) {
        var level=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);
        var base=new BlockPos(111000,200,111000); var place=LabyrinthPlace.LAST_ORDERS; hold(level,base,place);
        var foot=base.offset(LastOrdersSite.TABLE); var head=foot.north();
        plan=BuildBlocks.record(level,()->LiteraryRooms.build(level,base,place));
        h.assertTrue(!PoolTableBlock.is(level.getBlockState(foot)),"recording the bar writes nothing into the level, the table included");
        h.onEachTick(()->{
            boolean done=plan.tick(); h.assertTrue(plan.lastVisits()<=BuildBlocks.MAX_VISITS,"every slice has a hard position limit");
            if (!done) return;
            h.assertTrue(PoolTableBlock.is(level.getBlockState(foot))&&PoolTableBlock.is(level.getBlockState(head)),
                    "the pool table stands whole in the finished bar: "+level.getBlockState(foot)+" / "+level.getBlockState(head));
            h.assertTrue(level.getBlockEntity(foot) instanceof PoolTableBlockEntity,"the table's foot keeps its frame");
            h.assertTrue(DartboardBlock.is(level.getBlockState(base.offset(LastOrdersSite.BOARD))),"the dartboard is on its wall");
            // 0.4.450: the league slate's squares keep what is chalked in them, and the booths their numbers, built in slices.
            for(var square:LastOrdersSite.LEAGUE)h.assertTrue(BarSlateBlock.is(level.getBlockState(base.offset(square)))&&level.getBlockEntity(base.offset(square)) instanceof BarSlateEntity,"a square of the league slate at "+square);
            for(int i=0;i<LastOrdersSite.BOOTHS.length;i++){var post=level.getBlockState(base.offset(-9,1,LastOrdersSite.BOOTHS[i]+2));
                h.assertTrue(BarBoothBlock.is(post,BarBoothBlock.Kind.POST)&&post.getValue(BarBoothBlock.NUMBER)==i+1,"booth "+(i+1)+"'s post: "+post);}
            h.succeed();
        });
    }

    /**
     * 0.4.767: a cursor saved against another plan (an earlier version of the scene, with other commands) used to throw out of
     * the server tick when the build resumed, and again on every restart. It now leaves the plan at its first command.
     */
    @GameTest(template="empty",batch="door_boundary",timeoutTicks=100)
    public static void aCursorSavedAgainstAnotherPlanStartsTheBuildOverInsteadOfStoppingTheServer(GameTestHelper h) {
        var level=h.getLevel();var at=h.absolutePos(new BlockPos(1,2,1));var stone=Blocks.STONE.defaultBlockState();var air=Blocks.AIR.defaultBlockState();
        Runnable three=()->{for(int y=0;y<3;y++)BuildBlocks.set(level,at.above(y),stone,3);};
        for(int y=0;y<3;y++)level.setBlock(at.above(y),air,3);
        var fits=new net.minecraft.nbt.CompoundTag();fits.putInt("Count",3);fits.putInt("Cursor",2);
        var kept=BuildBlocks.record(level,three);
        h.assertTrue(kept.resume(fits)&&kept.tick(),"a cursor that fits its plan is taken up");
        h.assertTrue(level.getBlockState(at).isAir()&&level.getBlockState(at.above()).isAir()&&level.getBlockState(at.above(2)).is(Blocks.STONE),"and only the commands after it run");
        level.setBlock(at.above(2),air,3);
        for(var bad:List.of(new int[]{2,1},new int[]{3,4},new int[]{3,-1})){
            var saved=new net.minecraft.nbt.CompoundTag();saved.putInt("Count",bad[0]);saved.putInt("Cursor",bad[1]);
            var fresh=BuildBlocks.record(level,three);
            h.assertTrue(!fresh.resume(saved),"a cursor at "+bad[1]+" of "+bad[0]+" commands does not fit a plan of three");
            h.assertTrue(fresh.tick()&&level.getBlockState(at).is(Blocks.STONE)&&level.getBlockState(at.above()).is(Blocks.STONE)&&level.getBlockState(at.above(2)).is(Blocks.STONE),"and the build starts over from its first command");
            for(int y=0;y<3;y++)level.setBlock(at.above(y),air,3);
        }
        h.succeed();
    }

    /**
     * 0.4.835: a scene in parts is worked out piece by piece, and a piece may go by what the ones before it drew by chance. Nobody knows that any more
     * after a stop. Taken up where it stood, the second piece here would come out as the first had; so the plan is gone through from the beginning.
     */
    @GameTest(template="empty",batch="door_boundary",timeoutTicks=100)
    public static void aSceneInPartsIsGoneThroughFromTheBeginningAfterAStop(GameTestHelper h) {
        var level=h.getLevel();var at=h.absolutePos(new BlockPos(1,2,1));var kinds=List.of(Blocks.STONE,Blocks.DIRT,Blocks.OAK_PLANKS,Blocks.BRICKS,Blocks.GLASS);
        java.util.function.Supplier<BuildBlocks.Plan> scene=()->{
            var chance=new java.util.Random(1);
            return BuildBlocks.record(level,()->BuildBlocks.parts(level,0,2,1,y->BuildBlocks.set(level,at.above(y),kinds.get(chance.nextInt(kinds.size())).defaultBlockState(),3)));
        };
        java.util.function.Supplier<List<net.minecraft.world.level.block.Block>> stands=()->java.util.stream.IntStream.range(0,3).mapToObj(y->level.getBlockState(at.above(y)).getBlock()).toList();
        h.assertTrue(scene.get().tick(),"the scene is laid without a stop");var whole=stands.get();
        h.assertTrue(whole.stream().distinct().count()==3&&!whole.contains(Blocks.AIR),"each of its pieces came out otherwise: "+whole);
        for(int y=1;y<3;y++)level.setBlock(at.above(y),Blocks.AIR.defaultBlockState(),3);
        var again=scene.get();var left=again.checkpoint();left.putInt("Cursor",1); // The server had stopped after the first of the three.
        boolean taken=again.resume(left);
        h.assertTrue(again.tick()&&stands.get().equals(whole),"after a stop it comes out as it would have without one: "+stands.get()+", not "+whole);
        h.assertTrue(!taken,"and whoever builds it is told that it starts over");
        for(int y=0;y<3;y++)level.setBlock(at.above(y),Blocks.AIR.defaultBlockState(),3);
        h.succeed();
    }

    @GameTest(template="empty",batch="door_boundary",timeoutTicks=100)
    public static void actualWaitingPlayerAtTheFarDoorNeverStartsAnOverworldBreach(GameTestHelper h) {
        var server=h.getLevel().getServer(); var level=HouseTestLevel.get(server,HouseDimensions.INTERIOR);
        var origin=new BlockPos(106000,80,106000); oldHouse=HouseSavedData.get(server); oldLab=LabyrinthData.get(server);
        var house=new HouseSavedData(); house.markSpawned(origin); house.markImpossibleDoorRevealed();
        server.overworld().getDataStorage().set("the_oldest_house",house);
        server.overworld().getDataStorage().set("the_oldest_house_labyrinth",new LabyrinthData());
        var at=new Vec3(origin.getX()+HouseLayout.AXIS_X+.5,origin.getY()+1,
                origin.getZ()+HouseImpossibleHallway.END_Z_OFFSET+.51);
        var block=BlockPos.containing(at); level.getChunkAt(block);
        level.setBlock(block.below(),Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
        player=NativeTestPlayers.survival(h,"waiting_at_far_door");
        player.teleportTo(level,at.x,at.y,at.z,0,0); player.setNoGravity(true); player.setDeltaMovement(Vec3.ZERO);
        for (int i=0;i<3;i++) HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(player.serverLevel()==level && HouseTransitionEvents.pendingPhase(player)==null,
                "a native player pressed into the closed door stays inside without scheduling BREACH");
        h.assertTrue(!LabyrinthBuilder.ensureBuilt(server) && LabyrinthBuilder.isCarving(),
                "the fresh world schedules construction and leaves its waiting player in the hallway");
        h.assertTrue(HouseTransitionEvents.pendingPhase(player)==null && player.position().distanceToSqr(at)<.001,
                "scheduling an unfinished carve creates neither a teleport nor an Overworld transition");
        h.succeed();
    }

    @GameTest(template="empty",batch="door_winchester",timeoutTicks=2400)
    public static void slicedWinchesterRetainsItsNativeStairsDoorAndOriginalPaper(GameTestHelper h) {
        var level=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);
        var base=new BlockPos(107000,200,107000); var place=LabyrinthPlace.WINCHESTER; hold(level,base,place);
        plan=BuildBlocks.record(level,()->LiteraryRooms.build(level,base,place));
        h.assertTrue(level.getBlockState(base.offset(LiteraryRooms.source(place))).isAir(),
                "authoring commands does not synchronously construct the scene or its native paper");
        h.assertTrue(!plan.tick() && plan.lastVisits()<=BuildBlocks.MAX_VISITS,
                "the large mansion cannot be placed in one construction tick");
        h.onEachTick(()->{
            boolean done=plan.tick(); h.assertTrue(plan.lastVisits()<=BuildBlocks.MAX_VISITS,"every slice has a hard position limit");
            if (!done) return;
            var note=level.getBlockEntity(base.offset(LiteraryRooms.source(place)));
            h.assertTrue(note instanceof LecternBlockEntity desk && !desk.getBook().isEmpty(),"the authored original is on its native lectern");
            h.assertTrue(level.getBlockState(base.offset(0,0,1)).getBlock() instanceof DoorBlock,"the finished entrance is a real native door");
            h.assertTrue(level.getBlockState(base.offset(WinchesterHouse.laneX(0),WinchesterHouse.laneY(0),-25)).is(Blocks.OAK_SLAB)
                    && level.getBlockState(base.offset(WinchesterHouse.laneX(6),WinchesterHouse.laneY(6),-25)).is(Blocks.OAK_SLAB),"the first and last flights of the switchback staircase survive ordered slicing");
            h.succeed();
        });
    }

    @GameTest(template="empty",batch="door_rabbit",timeoutTicks=2400)
    public static void slicedRabbitKeepsThePhysicalTrenchAndDiscoveryWriting(GameTestHelper h) {
        var level=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.OUTSIDE);
        var base=new BlockPos(109000,80,109000); var place=LabyrinthPlace.HOLY_RABBIT; hold(level,base,place);
        plan=BuildBlocks.record(level,()->LiteraryRooms.build(level,base,place));
        h.assertTrue(!plan.tick(),"the outdoor forest is paced as well as interior terracotta");
        h.onEachTick(()->{
            boolean done=plan.tick(); h.assertTrue(plan.lastVisits()<=BuildBlocks.MAX_VISITS,"outdoor construction respects the same hard limit");
            if (!done) return;
            h.assertTrue(level.getBlockState(base.offset(0,0,-80)).isAir()
                    && level.getBlockState(base.offset(0,-1,-80)).is(LiteraryRegistry.DRAG_SNOW.get())
                    && level.getBlockState(base.offset(2,1,-80)).is(Blocks.SNOW_BLOCK),"the deep trench remains supported and enclosed by real drifts");
            h.assertTrue(level.getBlockState(base.offset(0,2,-25)).is(LiteraryRegistry.CARVED_TRUNK.get()),"the custom trunk remains integrated into the authored tree");
            h.assertTrue(level.getBlockEntity(base.offset(LiteraryRooms.source(place))) instanceof LecternBlockEntity desk
                    && !desk.getBook().isEmpty(),"sliced outdoor construction includes the original discovery notes");
            h.succeed();
        });
    }
}
