package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: plain rules that every built place keeps, whichever story it holds (docs/PROJECT_REVIEW_2026_12_22.md). Each place is built
 * once, in turn, on the ground the House asks for before it builds there, and looked over from end to end:
 * nothing of it is written on ground that was not asked for; nothing that comes in two halves has only one; nothing stands or hangs
 * where the game itself says it could not, since the first thing to touch it would knock it off; and a place that is built from a plan
 * has everything in it that its builder means it to have. 0.4.836: nor is there a mistake in the building itself (PlainFaults).
 * 0.4.839: nor is a door walled up, or a sign cleared away, by what is laid after it (LaidOver).
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_places") @PrefixGameTestTemplate(false)
public final class BuiltPlacesTests {
    private static final TicketType<ChunkPos> HELD=TicketType.create("the_oldest_house_built_places",Comparator.comparingLong(ChunkPos::toLong));
    private static final int PARTS=4;

    @GameTest(template="empty",batch="built_places_1",timeoutTicks=400000) public static void everyPlaceKeepsThePlainRulesOne(GameTestHelper h){walk(h,0);}
    @GameTest(template="empty",batch="built_places_2",timeoutTicks=400000) public static void everyPlaceKeepsThePlainRulesTwo(GameTestHelper h){walk(h,1);}
    @GameTest(template="empty",batch="built_places_3",timeoutTicks=400000) public static void everyPlaceKeepsThePlainRulesThree(GameTestHelper h){walk(h,2);}
    @GameTest(template="empty",batch="built_places_4",timeoutTicks=400000) public static void everyPlaceKeepsThePlainRulesFour(GameTestHelper h){walk(h,3);}

    private static void walk(GameTestHelper h,int part){
        var server=h.getLevel().getServer();var in=HouseTestLevel.get(server,HouseDimensions.INTERIOR);var out=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var store=server.overworld().getDataStorage();var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);
        var origin=new BlockPos(230000,80,230000);var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
        store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());LabyrinthData.get(server).setBuilt(LabyrinthBuilder.VERSION,origin);
        // -Dthe_oldest_house.builtPlaces=THE_LIST,WAY_OUT looks at those alone, for whoever is mending one.
        var only=Set.of(System.getProperty("the_oldest_house.builtPlaces","").split(","));
        var places=new ArrayDeque<LabyrinthPlace>();for(var place:LabyrinthPlace.values())if(place.ordinal()%PARTS==part&&LabyrinthPlaces.base(origin,place)!=null&&(only.contains("")||only.contains(place.name())))places.add(place);
        int all=places.size();var wrong=new ArrayList<String>();var held=new LinkedHashSet<ChunkPos>();int[] looked={0};
        // A hall to come from, far from every place, for as long as this goes on (HallBehind).
        var walker=NativeTestPlayers.survival(h,"built_places_"+part);
        var hall=origin.offset(-2048,0,-2048);var hallGround=new ArrayList<ChunkPos>();for(int x=hall.getX()-8>>4;x<=hall.getX()+8>>4;x++)for(int z=hall.getZ()-1>>4;z<=hall.getZ()+17>>4;z++)hallGround.add(new ChunkPos(x,z));
        for(var c:hallGround)out.getChunkSource().addRegionTicket(HELD,c,1,c);boolean[] hallStands={false};
        h.onEachTick(()->{
            if(!hallStands[0]){for(var c:hallGround)if(out.getChunkSource().getChunkNow(c.x,c.z)==null)return;HallBehind.build(out,hall);hallStands[0]=true;}
            var place=places.peek();
            if(place==null){
                store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);NativeTestPlayers.remove(walker);
                for(var c:hallGround)out.getChunkSource().removeRegionTicket(HELD,c,1,c);
                if(looked[0]!=all)h.fail("Only "+looked[0]+" of "+all+" places were built");
                if(!wrong.isEmpty())h.fail(wrong.size()+" things are wrong with built places: "+String.join("; ",wrong));
                h.succeed();return;
            }
            ServerLevel l=NovelRooms.outside(place)?out:in;var source=l.getChunkSource();var base=LabyrinthPlaces.base(origin,place);var ground=LabyrinthBuilder.ground(origin,place);
            if(held.isEmpty())for(var box:ground)for(int x=box[0]>>4;x<=box[1]>>4;x++)for(int z=box[2]>>4;z<=box[3]>>4;z++){var c=new ChunkPos(x,z);if(held.add(c))source.addRegionTicket(HELD,c,1,c);}
            if(!LabyrinthBuilder.groundHere(l,origin,place))return;
            // A chunk's people come some ticks after its blocks, and the last pass of dressing is left out until they are here.
            for(var c:held)if(!l.areEntitiesLoaded(c.toLong()))return;
            var own=box(origin,place);
            // The bed of a lake out of doors may lie under the box the place is looked up in. Whatever a story's own clock laid there while the ground was still coming is no part of what is looked at.
            var ground0=NovelRooms.outside(place)?new BoundingBox(own.minX(),own.minY()-8,own.minZ(),own.maxX(),own.maxY(),own.maxZ()):own;
            boolean planned=LabyrinthBuilder.planned(place);
            clear(l,ground0,held);again(server,l,base,place,own,held,LabyrinthPlaces.slotBounds(origin,place),wrong);
            if(planned||SceneInstances.copyable(place))asPlanned(l,base,planned?place+"":"a copy of "+place,own,held,()->{LabyrinthBuilder.prefillGameTest(l,origin,place);StaceyCover.forget(l,base,place);},
                    ()->LabyrinthBuilder.author(server,l,base,place),wrong);
            clear(l,own,held);LaidOver.look(l,base,place+"",()->LabyrinthBuilder.buildOne(server,place),wrong);
            clear(l,own,held);
            // Counted from here, not from before the clearing: a hook with its rope on looks forty-one blocks along when it is taken down.
            var before=here(l,ground);
            if(LabyrinthBuilder.buildOne(server,place))looked[0]++;
            var made=states(l,held);
            var past=new ArrayList<String>();for(long c:here(l,ground))if(!before.contains(c))past.add("["+(ChunkPos.getX(c)*16-base.getX())+","+(ChunkPos.getZ(c)*16-base.getZ())+"]");
            if(!past.isEmpty())wrong.add(place+" went on to "+past.size()+" chunks it had not asked for: "+String.join(" ",past.subList(0,Math.min(6,past.size()))));
            look(l,base,place+"",own,held,wrong);stays(l,base,place+"",ground0,held,wrong);furnished(l,base,place+"",!NovelRooms.outside(place),own,held,wrong);hangs(l,base,place+"",own,held,wrong);borne(l,base,place+"",own,held,wrong);
            if(!NovelRooms.outside(place)){
                Runnable author=planned?()->LabyrinthBuilder.author(server,l,base,place):null;var rock=rock(l,place,own,author);
                bare(l,base,place,own,author,wrong);for(var at:rock)l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            }
            if(!elsewhere(place))PlainFaults.rules(l,base,place+"",base.offset(0,0,1),own,held,PlainFaults.elsewhere(base,place),wrong);
            PlainFaults.look(l,origin,base,place,wrong);
            if(NovelRooms.outside(place))OpenLand.look(l,base,place+"",own,wrong);
            // After whatever is asked of it as it was built: hours of chance ticks put out the tubes that flicker in the hospital's ceilings.
            leftAlone(l,base,place+"",own,held,made,wrong);
            // Last, for it lays a hall over what stands behind the door.
            if(NovelRooms.outside(place)){WayBack.look(walker,l,origin,base,place,wrong);HallBehind.look(l,base,place,hall,wrong);}
            for(var c:held)source.removeRegionTicket(HELD,c,1,c);
            held.clear();places.remove();
        });
    }
    /** The rooms each reader has to themselves are built from plans as well, on ground of their own (HouseReadSites, SiloSites, BackseatSites, BorrascaSites). */
    @GameTest(template="empty",batch="built_places_5",timeoutTicks=400000) public static void everyRoomOfAReadersOwnKeepsThePlainRules(GameTestHelper h){
        record Site(String name,boolean outside,Function<BlockPos,net.minecraft.world.phys.AABB> bounds,Function<BlockPos,BlockPos> in,BiConsumer<ServerLevel,BlockPos> author){}
        var server=h.getLevel().getServer();var sites=new ArrayDeque<Site>();var owner=new UUID(0,826);
        for(var room:HouseReadSites.Room.values())sites.add(new Site(room.name(),room.dimension()==HouseDimensions.OUTSIDE,b->HouseReadRooms.bounds(b,room),b->b.offset(HouseReadRooms.entry(room)),(l,b)->HouseReadRooms.build(l,b,room,owner)));
        Function<BlockPos,BlockPos> door=b->b.offset(0,0,1);
        sites.add(new Site("SILO",true,SiloRooms::bounds,door,SiloRooms::build));sites.add(new Site("BACKSEAT",true,BackseatRooms::bounds,door,BackseatRooms::build));sites.add(new Site("BORRASCA",true,BorrascaSites::bounds,door,BorrascaRooms::build));
        // 0.4.848: the scenes off the great staircase are every reader's own as well; they are laid from a template, cell by cell (StaircaseLeakRooms).
        for(var kind:StaircaseLeakRooms.Kind.values())sites.add(new Site("STAIR_"+kind,false,StaircaseLeakRooms::bounds,b->BlockPos.containing(StaircaseLeakRooms.spawn(b,kind)),(l,b)->{var made=StaircaseLeakRooms.authored(kind,new int[0]);for(int i=0;i<StaircaseLeakRooms.CELLS;i++)l.setBlock(StaircaseLeakRooms.position(b,i),made.state(i),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);}));
        var only=Set.of(System.getProperty("the_oldest_house.builtPlaces","").split(","));if(!only.contains(""))sites.removeIf(site->!only.contains(site.name()));
        var wrong=new ArrayList<String>();var held=new LinkedHashSet<ChunkPos>();int[] at={0};
        h.onEachTick(()->{
            var site=sites.peek();
            if(site==null){if(!wrong.isEmpty())h.fail(wrong.size()+" things are wrong with readers' own rooms: "+String.join("; ",wrong));h.succeed();return;}
            var l=HouseTestLevel.get(server,site.outside()?HouseDimensions.OUTSIDE:HouseDimensions.INTERIOR);var source=l.getChunkSource();
            var b=new BlockPos(260000+at[0]*4096,80,260000);var area=site.bounds().apply(b);var own=new BoundingBox((int)area.minX,(int)area.minY,(int)area.minZ,(int)area.maxX-1,(int)area.maxY-1,(int)area.maxZ-1);
            if(held.isEmpty())for(int x=own.minX()-2>>4;x<=own.maxX()+2>>4;x++)for(int z=own.minZ()-2>>4;z<=own.maxZ()+2>>4;z++){var c=new ChunkPos(x,z);if(held.add(c))source.addRegionTicket(HELD,c,1,c);}
            if(held.stream().anyMatch(c->source.getChunkNow(c.x,c.z)==null||!l.areEntitiesLoaded(c.toLong())))return;
            asPlanned(l,b,site.name(),own,held,()->{},()->site.author().accept(l,b),wrong);
            clear(l,own,held);LaidOver.look(l,b,site.name(),()->BuildBlocks.whole(l,()->site.author().accept(l,b)),wrong);
            clear(l,own,held);BuildBlocks.whole(l,()->site.author().accept(l,b));var made=states(l,held);
            // Whoever leaves while theirs is being built finds it gone through again from the beginning, over what stands there by then.
            var stood=bodies(l,own);var filled=filled(l,held);LabyrinthBuilder.sweep(l,area);BuildBlocks.whole(l,()->site.author().accept(l,b));var now=bodies(l,own);
            if(!now.equals(stood))wrong.add(site.name()+" held "+stood+", and gone through a second time "+now);
            holdOther(l,b,site.name(),own,held,filled,"hold other things when it is gone through a second time",wrong);
            look(l,b,site.name(),own,held,wrong);stays(l,b,site.name(),own,held,wrong);furnished(l,b,site.name(),!site.outside(),own,held,wrong);hangs(l,b,site.name(),own,held,wrong);borne(l,b,site.name(),own,held,wrong);
            PlainFaults.rules(l,b,site.name(),site.in().apply(b),own,held,List.of(),wrong);
            if(site.outside())OpenLand.look(l,b,site.name(),own,wrong);
            for(var room:HouseReadSites.Room.values())if(room.name().equals(site.name()))RoomEnds.look(l,b,room,own,wrong);
            leftAlone(l,b,site.name(),own,held,made,wrong);
            for(var c:held)source.removeRegionTicket(HELD,c,1,c);
            held.clear();sites.remove();at[0]++;
        });
    }
    /** The box a place is looked at in: the one it is looked up in, or its own where it stands at a height of its own, outside its slot. */
    private static BoundingBox box(BlockPos origin,LabyrinthPlace place){
        var reach=LabyrinthPlaces.reach(origin,place);
        return elsewhere(place)||reach.isInside(LabyrinthPlaces.base(origin,place))?reach:LabyrinthPlaces.placeBounds(origin,place).inflatedBy(8);
    }
    /** What every reader has a place of their own for (the case above): nothing is built in the first of these, and nobody ever comes there. */
    private static boolean elsewhere(LabyrinthPlace place){return HouseReadSites.kind(place)!=null||place==LabyrinthPlace.BORRASCA;}
    /** The chunks that are there now, as far round a place's ground as anything of it could reach. */
    private static Set<Long> here(ServerLevel l,List<int[]> ground){
        var out=new HashSet<Long>();
        for(var box:ground)for(int x=(box[0]>>4)-14;x<=(box[1]>>4)+14;x++)for(int z=(box[2]>>4)-14;z<=(box[3]>>4)+14;z++)if(l.getChunkSource().getChunkNow(x,z)!=null)out.add(ChunkPos.asLong(x,z));
        return out;
    }
    /** Looks over what is the place's own: others stand over and under it on the same ground. */
    private static void look(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var found=new TreeMap<String,List<String>>();var at=new BlockPos.MutableBlockPos();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->rules(s.getBlock())||paired(s)||s.is(Blocks.IRON_BARS)))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);if(s.isAir())continue;at.set(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    if(paired(s)&&!otherHalf(l,at,s))add(found,"half of",s,at,b);
                    else if(s.is(Blocks.IRON_BARS)&&loose(l,at,s))add(found,"beside another and not joined to it:",s,at,b);
                    else if(rules(s.getBlock())&&!s.canSurvive(l,at)&&!meant(s))add(found,"on "+BuiltInRegistries.BLOCK.getKey(l.getBlockState(at.below()).getBlock()).getPath()+" cannot stand:",s,at,b);
                }
            }
        }
        found.forEach((what,where)->wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(3,where.size())))));
    }
    /**
     * 0.4.835: what is laid stays where it was laid. Sand and gravel with nothing under them fall as soon as the water beside them moves: three
     * lakes had lost their beds that way and poured after them into the void, through some thousands of holes. So nothing that falls lies on air, and
     * the game's own water is let go here: what stands still has a bed and banks, and what runs neither runs on nor runs dry. Over still water it may
     * run, as a stream does at each step of its bed: it goes no farther than that.
     */
    private static void stays(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var found=new TreeMap<String,List<String>>();var wet=new ArrayList<BlockPos>();var at=new BlockPos.MutableBlockPos();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->s.getBlock() instanceof FallingBlock||!s.getFluidState().isEmpty()))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);at.set(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    if(s.getBlock() instanceof FallingBlock&&FallingBlock.isFree(l.getBlockState(at.below())))add(found,"with nothing under it:",s,at,b);
                    if(!s.getFluidState().isEmpty())wet.add(at.immutable());
                }
            }
        }
        for(var one:wet){
            var round=new ArrayList<BlockPos>(List.of(one,one.below()));for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)round.add(one.relative(d));
            var was=round.stream().map(l::getBlockState).toList();if(was.stream().allMatch(s->s.is(Blocks.WATER)&&s.getFluidState().isSource()))continue;
            l.getFluidState(one).tick(l,one);
            for(int i=0;i<round.size();i++){
                var now=l.getBlockState(round.get(i));if(now==was.get(i))continue;
                if(now.is(was.get(i).getBlock())&&now.hasProperty(BlockStateProperties.WATERLOGGED))add(found,"stands dry in the water:",now,round.get(i),b);
                else if(i<2||!l.getFluidState(round.get(i).below()).isSource())add(found,i==0?"does not stay:":i==1?"runs out below:":"runs out at its side:",was.getFirst(),one,b);
                l.setBlock(round.get(i),was.get(i),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            }
        }
        found.forEach((what,where)->{if(!meant(place,what))wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(SHOWN,where.size()))));});
    }
    /**
     * 0.4.827: bars in a row are a fence or a grille, each joined to the next. Left as they were placed they stood as single posts that a
     * reader could walk between: round Dead Air's marsh, along the landing of the crossing, across the cemetery's front.
     */
    private static boolean loose(ServerLevel l,BlockPos at,BlockState s){
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)if(l.getBlockState(at.relative(d)).is(Blocks.IRON_BARS)&&!s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)))return true;
        return false;
    }
    /**
     * 0.4.827: a room is furnished as somebody would have left it. The owner saw the elk fan's curtains hung on a blank wall, a block out
     * from it, and no rule here had looked. So: every piece is near something that holds it, by way of other pieces if need be; a curtain
     * hangs at a window or an opening; what is made to stand against a wall has something behind it; what has feet of its own stands on a
     * floor and not on a table; a fire indoors is not laid on boards or carpet; and nobody has to climb over furniture to go through a door.
     */
    static void furnished(ServerLevel l,BlockPos b,String place,boolean indoors,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var pieces=pieces(l,own,chunks);var held=held(l,pieces,NEAR);
        var found=new TreeMap<String,List<String>>();
        pieces.forEach((at,s)->{
            if(ours(s)&&!held.contains(at)&&!boxes(l,at,s).isEmpty())found.computeIfAbsent("hung on nothing: "+piece(s),k->new ArrayList<>()).add(rel(at,b));
            if(curtain(s)){var back=thinSide(l,at,s);if(back!=null&&!atOpening(l,pieces,at,back))found.computeIfAbsent("over a blank wall: "+piece(s),k->new ArrayList<>()).add(rel(at,b));}
            if(backed(s)&&l.getBlockState(at.relative(s.getValue(HorizontalDirectionalBlock.FACING).getOpposite())).getCollisionShape(l,at.relative(s.getValue(HorizontalDirectionalBlock.FACING).getOpposite())).isEmpty())
                found.computeIfAbsent("with nothing behind it: "+piece(s),k->new ArrayList<>()).add(rel(at,b));
            // A clock on the glass of a window, a coat on nothing.
            if(hung(s)){var side=s.getValue(HorizontalDirectionalBlock.FACING);var to=at.relative(side.getOpposite());var wall=l.getBlockState(to);if(glass(wall)||!wall.isFaceSturdy(l,to,side))found.computeIfAbsent("with no wall behind it: "+piece(s),k->new ArrayList<>()).add(rel(at,b));}
            // A dining chair with its back to the table it stands at.
            if(chair(s)&&table(l.getBlockState(at.relative(s.getValue(HorizontalDirectionalBlock.FACING).getOpposite())))&&!table(l.getBlockState(at.relative(s.getValue(HorizontalDirectionalBlock.FACING)))))found.computeIfAbsent("with its back to the table: "+piece(s),k->new ArrayList<>()).add(rel(at,b));
            var under=l.getBlockState(at.below());
            if(footed(s)&&ours(under)&&!whole(l,under)&&under.getCollisionShape(l,at.below()).max(net.minecraft.core.Direction.Axis.Y)>.3&&!FLOORS.matcher(piece(under)).find())
                found.computeIfAbsent("stood on top of "+piece(under)+": "+piece(s),k->new ArrayList<>()).add(rel(at,b));
            if(indoors&&s.getBlock() instanceof CampfireBlock&&s.getValue(CampfireBlock.LIT)&&burns(l.getBlockState(at.below())))found.computeIfAbsent("burning on boards: "+piece(s),k->new ArrayList<>()).add(rel(at,b));
            if(s.getBlock() instanceof DoorBlock&&s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER)for(var d:new net.minecraft.core.Direction[]{s.getValue(DoorBlock.FACING),s.getValue(DoorBlock.FACING).getOpposite()})for(int y=0;y<2;y++){
                var o=pieces.get(at.relative(d).above(y));if(o!=null&&!(o.getBlock() instanceof DoorBlock)&&o.getCollisionShape(l,at.relative(d).above(y)).max(net.minecraft.core.Direction.Axis.Y)>.51)found.computeIfAbsent("in a doorway: "+piece(o),k->new ArrayList<>()).add(rel(at.relative(d).above(y),b));
            }
        });
        found.forEach((what,where)->{if(!meant(place,what))wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(4,where.size()))));});
    }
    /**
     * 0.4.827: nothing a reader sees hangs in the air by itself. The owner saw a breaker box over its post, chains beside their masts and a
     * shelf over its log; a bandstand's roof hung a whole block over its posts, and a lookout's rail outside its catwalk.
     */
    private static void hangs(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var found=new TreeMap<String,List<String>>();
        for(var island:islands(l,b,own,chunks,NEAR)){
            // What reaches the edge of the place's own ground is cut there, or goes on: a tree's last leaves, a lamp under the next floor.
            var box=island.box.moved(b.getX(),b.getY(),b.getZ());
            if(box.minX()<=own.minX()||box.maxX()>=own.maxX()||box.minY()<=own.minY()||box.maxY()>=own.maxY()||box.minZ()<=own.minZ()||box.maxZ()>=own.maxZ())continue;
            found.computeIfAbsent("in the air by itself: "+String.join(", ",island.kinds.keySet()),k->new ArrayList<>()).add("["+island.box.minX()+","+island.box.minY()+","+island.box.minZ()+(island.size>1?" to "+island.box.maxX()+","+island.box.maxY()+","+island.box.maxZ():"")+"]");
        }
        found.forEach((what,where)->{if(!meant(place,what))wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(4,where.size()))));});
    }
    /** How far a piece may be from what bears it and still be seen to rest on it, to lean against it or to hang from it. */
    private static final double UNDER=2.6/16,BESIDE=1.1/16,SPECK=.4/16;
    /** How one box stands to another: how far it is over it, beside it and under it, or no way at all where they only pass at a corner. */
    private static void gaps(net.minecraft.world.phys.AABB a,net.minecraft.world.phys.AABB o,double[] least){
        double x=Math.min(a.maxX,o.maxX)-Math.max(a.minX,o.minX),y=Math.min(a.maxY,o.maxY)-Math.max(a.minY,o.minY),z=Math.min(a.maxZ,o.maxZ)-Math.max(a.minZ,o.minZ);
        if(x>SPECK&&z>SPECK){if(y>SPECK)least[1]=0;else if(a.minY>=o.maxY-SPECK)least[0]=Math.min(least[0],Math.max(0,-y));else least[2]=Math.min(least[2],Math.max(0,-y));}
        else if(y>SPECK&&(x>SPECK||z>SPECK))least[1]=Math.min(least[1],Math.max(0,-Math.min(x,z)));
        // Edge to edge, as one course of a roof lies against the next.
        else if(y>-SPECK&&x>-SPECK&&z>-SPECK&&Math.max(x,z)>=.5)least[1]=0;
    }
    private static boolean bears(double[] gap){return gap[0]<=UNDER||gap[1]<=BESIDE||gap[2]<=BESIDE;}
    /**
     * 0.4.828: near is not enough. What stands rests on something, what leans touches what it leans against, and what hangs touches what it
     * hangs from, by way of other pieces if need be: a lamp stood on one length of post that stood on air, a stone tip hung from the tip
     * over it. And what is laid down lies on something: a tape deck lay eleven pixels over its case with one edge to the wall. A piece is
     * taken as it is drawn, for its outline may touch the floor where the thing itself does not.
     */
    private static void borne(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var pieces=pieces(l,own,chunks);var seen=new HashMap<BlockPos,List<net.minecraft.world.phys.AABB>>();
        Function<BlockPos,List<net.minecraft.world.phys.AABB>> drawn=p->seen.computeIfAbsent(p.immutable(),k->drawn(l,k,l.getBlockState(k)));
        BiFunction<BlockPos,BlockPos,double[]> gap=(p,o)->{var least=new double[]{9,9,9};for(var one:drawn.apply(p))for(var two:drawn.apply(o))gaps(one,two,least);return least;};
        Predicate<BlockPos> firm=o->{var s=l.getBlockState(o);return !s.isAir()&&(!pieces.containsKey(o)||!s.getFluidState().isEmpty());};
        // Much of it is drawn past the cell it stands in, a long arm or a whole windmill: so it is known in every cell that it reaches, and what bears it is looked for round all of it.
        var into=new HashMap<BlockPos,List<BlockPos>>();
        for(var p:pieces.keySet())for(var cell:cells(drawn.apply(p),0))if(!cell.equals(p))into.computeIfAbsent(cell,k->new ArrayList<>()).add(p);
        Function<BlockPos,Set<BlockPos>> about=p->{var out=new LinkedHashSet<BlockPos>();for(var cell:cells(drawn.apply(p),UNDER)){out.add(cell);out.addAll(into.getOrDefault(cell,List.of()));}out.remove(p);return out;};
        var held=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();
        for(var p:pieces.keySet())for(var o:about.apply(p))if(firm.test(o)&&bears(gap.apply(p,o))){held.add(p);next.add(p);break;}
        while(!next.isEmpty()){var p=next.poll();for(var o:about.apply(p))if(pieces.containsKey(o)&&!held.contains(o)&&bears(gap.apply(o,p))){held.add(o);next.add(o);}}
        var found=new TreeMap<String,List<String>>();
        pieces.forEach((p,s)->{
            if(drawn.apply(p).isEmpty())return;
            // A curtain has a rule of its own: that it hangs at a window or a doorway, from the wall over it.
            if(!held.contains(p)){if(!reaches(s)&&!curtain(s))found.computeIfAbsent(AIRY+": "+piece(s),k->new ArrayList<>()).add(rel(p,b));return;}
            if(!laid(s))return;
            var least=new double[]{9,9,9};
            for(var o:about.apply(p))if(firm.test(o)||held.contains(o)){var one=gap.apply(p,o);for(int i=0;i<3;i++)least[i]=Math.min(least[i],one[i]);}
            var box=drawn.apply(p).stream().reduce(net.minecraft.world.phys.AABB::minmax).get();
            if(least[0]>UNDER&&least[2]>BESIDE&&box.getXsize()>=.5&&box.getZsize()>=.5)found.computeIfAbsent(LAID+": "+piece(s),k->new ArrayList<>()).add(rel(p,b));
        });
        found.forEach((what,where)->{if(!meant(place,what))wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(SHOWN,where.size()))));});
    }
    /** How many cells a find names: every one of them when somebody asks about a few places. */
    private static final int SHOWN=System.getProperty("the_oldest_house.builtPlaces","").isBlank()?4:200;
    /** The cells these boxes lie in, each box taken so much larger all round. */
    private static Set<BlockPos> cells(List<net.minecraft.world.phys.AABB> boxes,double more){
        var out=new LinkedHashSet<BlockPos>();double edge=more-1e-6;
        for(var box:boxes)for(var at:BlockPos.betweenClosed(net.minecraft.util.Mth.floor(box.minX-edge),net.minecraft.util.Mth.floor(box.minY-edge),net.minecraft.util.Mth.floor(box.minZ-edge),net.minecraft.util.Mth.floor(box.maxX+edge),net.minecraft.util.Mth.floor(box.maxY+edge),net.minecraft.util.Mth.floor(box.maxZ+edge)))out.add(at.immutable());
        return out;
    }
    /** What there is to see in a cell, where it stands: the parts of its model, or its outline where the game itself draws it. */
    private static List<net.minecraft.world.phys.AABB> drawn(ServerLevel l,BlockPos at,BlockState s){
        if(s.isAir()||s.is(Blocks.LIGHT)||s.is(Blocks.BARRIER)||s.is(Blocks.STRUCTURE_VOID))return List.of();
        if(!s.getFluidState().isEmpty())return List.of(new net.minecraft.world.phys.AABB(at));
        var parts=DrawnShapes.of(s);if(parts.isPresent())return parts.get().stream().map(one->one.move(at)).toList();
        var shape=s.getShape(l,at);
        // The hook a hanging lantern hangs by is not in its outline.
        if(s.getBlock() instanceof LanternBlock&&s.getValue(LanternBlock.HANGING))shape=net.minecraft.world.phys.shapes.Shapes.or(shape,Block.box(7,10,7,9,16,9));
        return shape.isEmpty()?List.of():shape.move(at.getX(),at.getY(),at.getZ()).toAabbs();
    }
    /** What a hand has put down somewhere: furniture, and the small things on it. The middle of a long table or bench goes on from the legs of its ends. */
    private static boolean laid(BlockState s){
        var name=BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        return Set.of("scene_detail","vignette_detail","vignette_handling","vignette_interior","literary_prop","household_furniture").contains(name)&&!piece(s).contains("table_top")&&!piece(s).contains("bench_middle")&&!piece(s).contains("bench_edge")&&!strapped(s);
    }
    /** The camera on the trail is strapped round a trunk. */
    private static boolean strapped(BlockState s){
        return s.is(LiteraryRegistry.PROP.get())&&s.getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.CAMERA&&s.getValue(LiteraryPropBlock.STAGE)>=LiteraryPropBlock.STRAPPED;
    }
    private static boolean glass(BlockState s){return s.getBlock() instanceof TransparentBlock||s.getBlock() instanceof IronBarsBlock||BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().contains("glass");}
    /** What hangs flat on a wall. */
    private static boolean hung(BlockState s){
        return s.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.SCENE_DETAIL.get())&&switch(s.getValue(io.github.knaitoe.theoldesthouse.house.SceneDetailBlock.KIND)){case CLOCK,FRAME,COAT->true;default->false;};
    }
    private static boolean chair(BlockState s){
        return s.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get())&&s.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND)==io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.CANE_CHAIR;
    }
    private static boolean table(BlockState s){var name=piece(s);return ours(s)&&name.contains("table")&&!name.contains("bedside");}
    private static boolean meant(String place,String what){return MEANT.getOrDefault(place,Set.of()).stream().anyMatch(what::startsWith);}
    /**
     * 0.4.827: the ground an indoor place is cut from is filled with plain clay first, and nobody sees that clay. It had stood for a sky over
     * the yard behind the motion light and over the roof of the inn on the mill road, and lined the well in the Mother's floor. What a
     * builder sets itself is its own, clay or not (0.4.836: but no place that writes straight into the world uses any, and there all of it is
     * looked at: it had stood in the corners of the hall of the two lifts). What it leaves is looked for from wherever a reader can walk to: each face from every so
     * many of those spots, the same ones whatever furniture a room was given, so that what is found once is found every time.
     */
    private static void bare(ServerLevel l,BlockPos b,LabyrinthPlace place,BoundingBox own,@org.jetbrains.annotations.Nullable Runnable author,List<String> wrong){
        record Face(BlockPos clay,net.minecraft.core.Direction side){}
        var plan=author==null?null:BuildBlocks.foreseen(l,author);var faces=new ArrayList<Face>();
        // Past the wall behind the way in begins the hall a reader comes from; where that door stands open, the stub of it can be seen here.
        int behind=place.doors().stream().filter(d->d.name().equals("entry")&&d.facing()==net.minecraft.core.Direction.SOUTH).mapToInt(d->b.getZ()+d.rel().getZ()).findFirst().orElse(Integer.MAX_VALUE);
        for(var at:BlockPos.betweenClosed(own.minX()-1,own.minY()-1,own.minZ()-1,own.maxX()+1,own.maxY()+1,own.maxZ()+1)){
            if(at.getZ()>behind||!l.getBlockState(at).is(Blocks.WHITE_TERRACOTTA)||plan!=null&&plan.plannedState(at)!=null)continue;
            for(var d:net.minecraft.core.Direction.values()){var front=at.relative(d);if(own.isInside(front)&&!l.getBlockState(front).isSolidRender(l,front))faces.add(new Face(at.immutable(),d));}
        }
        if(faces.isEmpty())return;
        // The House's own doors are clicked and lead somewhere else. Behind the way in stands a copy of wherever the reader came from.
        var shut=new HashSet<BlockPos>();for(var door:place.doors()){shut.add(b.offset(door.rel()));shut.add(b.offset(door.rel()).above());}
        var stands=walked(l,b,own,shut);
        // The hollow between a room's walls and the ground is no part of the air a reader stands in, and its filling is never in sight.
        var air=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();for(var stand:stands)if(air.add(stand.above()))next.add(stand.above());
        while(!next.isEmpty()){
            var at=next.poll();
            for(var d:net.minecraft.core.Direction.values()){var to=at.relative(d);if(own.isInside(to)&&!shut.contains(to)&&!l.getBlockState(to).isSolidRender(l,to)&&air.add(to))next.add(to);}
        }
        faces.removeIf(face->!air.contains(face.clay().relative(face.side())));if(faces.isEmpty())return;
        var seen=new ArrayList<String>();int looked=0,some=Integer.highestOneBit(Math.max(1,faces.size()/500)),few=Integer.highestOneBit(Math.max(1,stands.size()/90));
        for(var face:faces){
            if((mixed(face.clay().relative(face.side(),2),b)&some-1)!=0)continue;
            var side=face.side();looked++;
            var to=face.clay().getCenter().add(side.getStepX()*.52,side.getStepY()*.52,side.getStepZ()*.52);
            for(var stand:stands){
                if((mixed(face.clay(),stand)&few-1)!=0)continue;
                var eye=stand.getBottomCenter().add(0,1.62,0);var way=eye.subtract(to);
                if(way.x*side.getStepX()+way.y*side.getStepY()+way.z*side.getStepZ()<=.05||way.lengthSqr()>64*64)continue;
                if(l.clip(new net.minecraft.world.level.ClipContext(eye,to,net.minecraft.world.level.ClipContext.Block.VISUAL,net.minecraft.world.level.ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty())).getType()!=net.minecraft.world.phys.HitResult.Type.MISS||ribbed(l,eye,to))continue;
                seen.add(rel(face.clay(),b)+" from "+rel(stand,b));break;
            }
        }
        if(!seen.isEmpty()&&!meant(place+"",BARE))wrong.add(place+" "+BARE+": "+seen.size()+" of "+looked+" faces of it, "+String.join(", ",seen.subList(0,Math.min(4,seen.size()))));
    }
    /** The Whalestoe's windows have ribbed glass, drawn without a gap in it: what lies behind such a pane is seen by nobody. */
    private static boolean ribbed(ServerLevel l,net.minecraft.world.phys.Vec3 eye,net.minecraft.world.phys.Vec3 to){
        return net.minecraft.world.level.BlockGetter.traverseBlocks(eye,to,l,(level,at)->level.getBlockState(at).is(NovelRegistry.WARD_GLASS.get())?Boolean.TRUE:null,level->Boolean.FALSE);
    }
    /**
     * 0.4.846: the ground around a few rooms is never filled in: they stand in whatever it holds there, stone and ore. Clay stands in for that here, so that
     * nobody gets to see any of it either. The windows of the night ward had looked straight out on it.
     */
    private static List<BlockPos> rock(ServerLevel l,LabyrinthPlace place,BoundingBox own,@org.jetbrains.annotations.Nullable Runnable author){
        if(author==null||!NovelVignettes.isNovel(place))return List.of();
        var plan=BuildBlocks.foreseen(l,author);var out=new ArrayList<BlockPos>();
        for(var at:BlockPos.betweenClosed(own.minX()-1,own.minY()-1,own.minZ()-1,own.maxX()+1,own.maxY()+1,own.maxZ()+1))if(plan.plannedState(at)==null&&l.getBlockState(at).isAir()){
            l.setBlock(at,Blocks.WHITE_TERRACOTTA.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);out.add(at.immutable());}
        return out;
    }
    /** Two cells, stirred into a number that goes with them alone. */
    private static int mixed(BlockPos one,BlockPos other){long n=(one.asLong()*31+other.asLong())*0x9E3779B97F4A7C15L;return (int)(n>>>40);}
    /** Wherever a reader can walk to from the way in: a block up, any way down, up a ladder, and through a door. */
    private static List<BlockPos> walked(ServerLevel l,BlockPos b,BoundingBox own,Set<BlockPos> shut){
        var seen=new LinkedHashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();seen.add(b);next.add(b);
        while(!next.isEmpty()){
            var at=next.poll();
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int up=open(l,at.above(2))?1:0;;up--){
                var to=at.relative(d).above(up);if(!own.isInside(to)||shut.contains(to))break;
                if(!low(l,to)||!open(l,to.above())){if(up==1)continue;break;}
                if(low(l,to.below()))continue;
                if(seen.add(to))next.add(to);break;
            }
            if(l.getBlockState(at).is(net.minecraft.tags.BlockTags.CLIMBABLE)&&open(l,at.above())&&own.isInside(at.above())&&seen.add(at.above()))next.add(at.above());
        }
        return List.copyOf(seen);
    }
    private static boolean low(ServerLevel l,BlockPos at){return open(l,at)||l.getBlockState(at).getCollisionShape(l,at).max(net.minecraft.core.Direction.Axis.Y)<=.6;}
    private static boolean open(ServerLevel l,BlockPos at){var s=l.getBlockState(at);return s.getBlock() instanceof DoorBlock||s.getBlock() instanceof FenceGateBlock||s.getCollisionShape(l,at).isEmpty();}
    private static final String BARE="the bare filling of the ground shows",AIR="in the air by itself",NOTHING="hung on nothing",AIRY="with nothing that bears it",LAID="laid down on nothing",SHEETS="draft_fitting/sheet",SEAM="over a blank wall: draft_fitting/curtain";
    /** Where a room is meant to break a rule, and which; or where a piece is drawn beyond its outline, up to what holds it. */
    private static final Map<String,Set<String>> MEANT=Map.ofEntries(
            // The way through this house goes over its furniture, piece on piece; and when a reader comes again its floors are gone from under it.
            Map.entry("FEET_UP",Set.of(NOTHING,AIR,"stood on top of","with nothing behind it")),Map.entry("FEET_UP_LATER",Set.of(NOTHING,AIR,AIRY,LAID,"stood on top of","with nothing behind it")),
            // "Dark draperies hung upon the walls."
            Map.entry("USHER",Set.of("over a blank wall")),
            // A stair that winds down with nothing under it, and one that is broken off.
            Map.entry("SPIRAL_WALKWAY",Set.of(AIR)),Map.entry("FRACTURED_WALKWAY",Set.of(AIR,AIRY+": stone_brick_stairs")),
            // Out past the station there is nothing to stand on.
            Map.entry("STARWARD",Set.of(AIR)),
            // On the fourth night each of the towers has lost its legs.
            Map.entry("WHISTLERS",Set.of(AIR+": lookout_",AIRY+": iron_bars")),
            // A sheet is drawn up to its line, a block over its cell; and one curtain is pulled flat over the seam the draft comes through.
            Map.entry("DRAFT_ROOM",Set.of(NOTHING+": "+SHEETS,AIR+": "+SHEETS)),Map.entry("SETTLING_FLOOR",Set.of(NOTHING+": "+SHEETS,AIR+": "+SHEETS)),
            Map.entry("AIRING_ROOMS",Set.of(NOTHING+": "+SHEETS,AIR+": "+SHEETS,SEAM)),Map.entry("VENT_ROOMS",Set.of(NOTHING+": "+SHEETS,AIR+": "+SHEETS,SEAM)),
            Map.entry("LAUNDRY_HALL",Set.of(AIR+": hall_sheet/")),
            // The shutter fills its opening, level with the wall, and the lamp stands behind it.
            Map.entry("BORROWED_LIGHT",Set.of(NOTHING+": borrowed_light/shutter",AIR+": borrowed_light/shutter")),Map.entry("LAMP_ROOMS",Set.of(NOTHING+": borrowed_light/shutter",AIR+": borrowed_light/shutter")),
            // The rail each cot's curtain runs on goes back to the wall, three cells of it with the curtain bunched at the first.
            Map.entry("NOT_YET",Set.of(NOTHING+": not_yet_fitting/curtain",AIR+": not_yet_fitting/curtain")),
            // The columns' heads are drawn up into the canopy out of the cell below it; and washing hangs on its line between two posts.
            Map.entry("FALLOW",Set.of(NOTHING+": fallow_fitting/canopy",AIR+": fallow_fitting/canopy",NOTHING+": fallow_fitting/trailer",AIR+": fallow_fitting/trailer")),
            // The gauge is on the boiler's front, which is drawn two blocks high.
            Map.entry("HOTEL",Set.of(NOTHING+": hotel_prop/gauge",AIR+": hotel_prop/gauge")),
            // The slide goes down a block and along a block at a time: its lengths meet corner to corner.
            Map.entry("LAST_SEEN",Set.of(NOTHING+": last_seen_fitting/play")),
            // Goalposts, a windmill, two pumps and the mesquite are each drawn whole from the cell they stand in, larger than a cell.
            Map.entry("THE_LIST",Set.of(NOTHING+": list_fitting/field",NOTHING+": list_fitting/mesquite",NOTHING+": list_fitting/poster",NOTHING+": list_fitting/windmill",NOTHING+": list_machine",
                    AIR+": list_fitting/field",AIR+": list_fitting/mesquite",AIR+": list_fitting/windmill",AIR+": list_machine")),
            // The hollow is "a course of floating ground, high and low, over nothing": its turf, lids and stones hang there. The monkey
            // bars run between their ends, and every row of the bleachers between its frames.
            Map.entry("BIKE_NIGHT",Set.of(AIR+": calder_",AIR+": dirt",NOTHING+": calder_coffin_lid",NOTHING+": calder_grave_turf_slab",NOTHING+": calder_stone_step",NOTHING+": calder_play/rungs",NOTHING+": calder_town/bleacher",AIRY+": calder_coffin_lid")),
            // Switched to a drain, the hallway has water running in along both its walls; and the ditch runs high as far as the culvert and thins out past it.
            Map.entry("DEAD_AIR",Set.of("runs out at its side")),Map.entry("DEER_ROAD",Set.of("runs out at its side")),
            // The car's door stands open on its hinges, which are drawn four pixels inside the next cell.
            Map.entry("STAIR_LAYBY",Set.of(AIRY+": household_car/door_open")),Map.entry("STAIR_REPAIR",Set.of(AIRY+": household_car/door_open")),
            // The door behind the wall opens on a room smaller than the door.
            Map.entry("CORNER_HOUSE",Set.of("in a doorway: smooth_quartz_slab")),
            // The linen closet is all shelves behind its door, and the folding room folds across its own.
            Map.entry("GHOSTS_SET",Set.of("in a doorway: barrett_home/linen_shelves")),Map.entry("FOLDING_ROOM",Set.of("in a doorway: fold_fitting/panel")),
            // The room upstairs hangs through its floor: a hole under every piece of it.
            Map.entry("ROOM_ABOVE",Set.of(NOTHING,AIR,AIRY,LAID)),
            // The chain from the pull runs along under the ceiling to the lamp, and the ferry's cable over its rollers and out to its anchor.
            Map.entry("MOTION_LIGHT",Set.of(AIRY+": chain")),Map.entry("LAST_CROSSING",Set.of(AIRY+": chain")),
            // The copper pipes under the joists, from wall to wall.
            Map.entry("YARD_JOISTS",Set.of(AIRY+": lightning_rod")),
            // The mound of them in the cave, with room under it for a body: each is drawn larger than its block, over the edge of the ones it lies on.
            Map.entry("ELK_CARCASSES",Set.of(AIRY+": literary_prop/carcass",LAID+": literary_prop/carcass")),
            // One handrail in three lengths, each a step above the last: the newel at its foot bears it, and the lengths meet corner to corner.
            Map.entry("LITTLE_LONGER",Set.of(NOTHING+": longer_fitting/rail")),
            // Two rooms off this hall are only to be looked into: an unseen stop stands in each of their doorways.
            Map.entry("FURTHER_DOWN",Set.of("in a doorway: read_fitting/threshold")),
            // The way out behind the depot is "roofed low enough that an adult must crouch", from the one iron door to the other.
            // Behind the houses a washing line is strung from post to post.
            Map.entry("BORRASCA",Set.of("in a doorway: smooth_stone_slab",AIRY+": tripwire")),
            // One hanger left on the rail, which is a cell and a half over the cell it is kept in.
            Map.entry("SECOND_PERSON",Set.of(NOTHING+": read_fitting/empty_hanger",AIR+": read_fitting/empty_hanger")));
    /** Drawn beyond the cell they stand in, up to what holds them, or strung from one support to the next. */
    private static final List<String> REACHING=List.of(
            // Strung: the wires between their poles, a string of bulbs, the long roller of the pool's cover, the lift's cables, a chain across a gate.
            "list_fitting/pole","fallow_fitting/pole","fallow_fitting/lift","costume_prop/bulbs","swimmer_fitting/reel","truant_fitting/stock_chain",
            // Drawn whole from the one cell they stand in: a row of stands, a water tower's legs, a score board, a tree, a trailer, a panel out in space.
            "list_fitting/stands","list_fitting/tower","list_fitting/score","list_fitting/mesquite","list_fitting/poster","fallow_fitting/trailer","tether_fitting/radiator",
            // Over their cell or beside it, up to the line, the beam, the frame or the gantry that has them.
            "hall_sheet/","borrowed_light/shutter","clockwork_fitting/catch","lookout_fitting/crank_hook","crossing_fitting/hook","crossing_fitting/run","left_right_fitting/sign_",
            "uncanny_fitting/courtyard_pendulum","uncanny_fitting/floodlight","uncanny_fitting/pull_chain","uncanny_fitting/stoplight");
    private static boolean reaches(BlockState s){var name=piece(s);return REACHING.stream().anyMatch(name::startsWith);}
    /** Whatever stands on this ground and is not a whole block. */
    static Map<BlockPos,BlockState> pieces(ServerLevel l,BoundingBox own,Set<ChunkPos> chunks){
        var pieces=new LinkedHashMap<BlockPos,BlockState>();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->!s.isAir()&&!whole(l,s)))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);if(!s.isAir()&&!whole(l,s))pieces.put(new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z),s);
                }
            }
        }
        return pieces;
    }
    /** What a wall, a floor or a ceiling holds, and on to whatever that holds in its turn. */
    static Set<BlockPos> held(ServerLevel l,Map<BlockPos,BlockState> pieces,double near){
        var held=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();
        pieces.forEach((at,s)->{for(var d:net.minecraft.core.Direction.values()){var o=l.getBlockState(at.relative(d));if(!o.getFluidState().isEmpty()||!o.isAir()&&whole(l,o)&&touch(l,at,s,at.relative(d),o,near)){held.add(at);next.add(at);return;}}});
        while(!next.isEmpty()){var at=next.poll();var s=pieces.get(at);for(var d:net.minecraft.core.Direction.values()){var to=at.relative(d);var o=pieces.get(to);if(o!=null&&!held.contains(to)&&touch(l,at,s,to,o,near)){held.add(to);next.add(to);}}}
        return held;
    }
    /** A mass of blocks by itself: how many, the cells they lie between, and what they are, the most of it first. */
    record Island(int size,BoundingBox box,Map<String,Integer> kinds){}
    /**
     * What hangs in the air: every mass of blocks that nothing joins to the rest, whole blocks and pieces alike. Last Seen's bandstand had
     * its roof a block over its posts, and the rule for pieces could not see it: each piece lay against the next, up to the tiles, and
     * the tiles against nothing. Whole blocks join over an edge or a corner too, as a tree's boughs do; a piece joins what it is near.
     */
    static List<Island> islands(ServerLevel l,BlockPos b,BoundingBox own,Set<ChunkPos> chunks,double near){
        int cx0=Integer.MAX_VALUE,cz0=Integer.MAX_VALUE,cx1=Integer.MIN_VALUE,cz1=Integer.MIN_VALUE;
        for(var c:chunks){cx0=Math.min(cx0,c.x);cx1=Math.max(cx1,c.x);cz0=Math.min(cz0,c.z);cz1=Math.max(cz1,c.z);}
        int x0=cx0<<4,z0=cz0<<4,y0=own.minY(),wide=(cx1-cx0+1)<<4,deep=(cz1-cz0+1)<<4,high=own.maxY()-y0+1;
        var left=new BitSet(wide*deep*high);var wet=new BitSet(wide*deep*high);var small=new HashMap<Integer,BlockState>();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir())continue;int from=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-from);y<=Math.min(15,own.maxY()-from);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);if(s.isAir()||s.is(Blocks.LIGHT)||s.is(Blocks.BARRIER)||s.is(Blocks.STRUCTURE_VOID))continue;
                    int at=((from+y-y0)*deep+(c.getMinBlockZ()+z-z0))*wide+c.getMinBlockX()+x-x0;
                    if(!s.getFluidState().isEmpty()){left.set(at);wet.set(at);continue;}
                    // A mark on a wall, or an edge nobody sees, has no outline and is not looked for.
                    if(!whole(l,s)){if(s.getShape(l,BlockPos.ZERO).isEmpty())continue;small.put(at,s);}
                    left.set(at);
                }
            }
        }
        var found=new ArrayList<Island>();int[] queue=new int[1<<16];
        for(int start=left.nextSetBit(0);start>=0;start=left.nextSetBit(start)){
            int head=0,tail=0,size=0;int[] low={wide,high,deep},top={-1,-1,-1};var kinds=new HashMap<String,Integer>();queue[tail++]=start;left.clear(start);
            while(head<tail){
                int at=queue[head++],x=at%wide,z=at/wide%deep,y=at/wide/deep;size++;var s=small.get(at);
                low[0]=Math.min(low[0],x);low[1]=Math.min(low[1],y);low[2]=Math.min(low[2],z);top[0]=Math.max(top[0],x);top[1]=Math.max(top[1],y);top[2]=Math.max(top[2],z);
                if(size<=4000)kinds.merge(piece(s!=null?s:l.getBlockState(new BlockPos(x0+x,y0+y,z0+z))),1,Integer::sum);
                for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){
                    int nx=x+dx,ny=y+dy,nz=z+dz;if(nx<0||ny<0||nz<0||nx>=wide||ny>=high||nz>=deep)continue;
                    int to=(ny*deep+nz)*wide+nx;if(!left.get(to))continue;var o=small.get(to);
                    // Water bears what floats on it.
                    if(wet.get(at)||wet.get(to)){if(Math.abs(dx)+Math.abs(dy)+Math.abs(dz)!=1)continue;}
                    else if(s!=null||o!=null){
                        var one=new BlockPos(x0+x,y0+y,z0+z);var two=new BlockPos(x0+nx,y0+ny,z0+nz);boolean beside=Math.abs(dx)+Math.abs(dy)+Math.abs(dz)==1;
                        if(!touch(l,one,s!=null?s:l.getBlockState(one),two,o!=null?o:l.getBlockState(two),beside?near:1.2/16))continue;
                    }
                    left.clear(to);if(tail==queue.length){System.arraycopy(queue,head,queue=new int[Math.max(queue.length,(tail-head)*2)],0,tail-head);tail-=head;head=0;}
                    queue[tail++]=to;
                }
            }
            var most=new LinkedHashMap<String,Integer>();kinds.entrySet().stream().sorted((k,o)->o.getValue()-k.getValue()).limit(6).forEach(k->most.put(k.getKey(),k.getValue()));
            found.add(new Island(size,new BoundingBox(x0+low[0]-b.getX(),y0+low[1]-b.getY(),z0+low[2]-b.getZ(),x0+top[0]-b.getX(),y0+top[1]-b.getY(),z0+top[2]-b.getZ()),most));
        }
        found.sort((k,o)->o.size-k.size);if(!found.isEmpty())found.remove(0);
        return found;
    }
    private static final Map<BlockState,Boolean> WHOLE=new IdentityHashMap<>();
    /** A whole block by its outline: a wall, a floor, a ceiling, or something as big. */
    private static boolean whole(ServerLevel l,BlockState s){return WHOLE.computeIfAbsent(s,k->k.getFluidState().isEmpty()&&Block.isShapeFullBlock(k.getShape(l,BlockPos.ZERO)));}
    private static List<net.minecraft.world.phys.AABB> boxes(ServerLevel l,BlockPos at,BlockState s){var out=s.getShape(l,at).toAabbs();return out;}
    /** Half a block: near enough that a hook, a bracket or a short chain explains it. */
    static final double NEAR=7.9/16;
    /** Whether two neighbors are so near each other. */
    private static boolean touch(ServerLevel l,BlockPos a,BlockState s,BlockPos b,BlockState o,double near){
        var there=boxes(l,b,o);
        for(var one:boxes(l,a,s)){var about=one.move(a).inflate(near);for(var two:there)if(about.intersects(two.move(b)))return true;}
        return false;
    }
    private static String piece(BlockState s){
        var name=BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        for(var p:s.getProperties())if(p.getName().equals("kind")||p.getName().equals("part"))name+="/"+s.getValue(p).toString().toLowerCase(Locale.ROOT);
        return name;
    }
    private static boolean curtain(BlockState s){var name=piece(s);return ours(s)&&(name.contains("curtain")||name.contains("drape"))&&!name.contains("shower")&&!name.contains("bath")&&!name.contains("ward");}
    /** Which side of its cell a thin upright piece lies flat against. */
    private static net.minecraft.core.Direction thinSide(ServerLevel l,BlockPos at,BlockState s){
        var shape=s.getShape(l,at);if(shape.isEmpty())return null;var box=shape.bounds();
        if(box.getZsize()<=.32)return box.minZ<=.1?net.minecraft.core.Direction.NORTH:box.maxZ>=.9?net.minecraft.core.Direction.SOUTH:null;
        if(box.getXsize()<=.32)return box.minX<=.1?net.minecraft.core.Direction.WEST:box.maxX>=.9?net.minecraft.core.Direction.EAST:null;
        return null;
    }
    /** Whether a curtain, or one it hangs with, is in front of a window or an opening, or beside one. */
    private static boolean atOpening(ServerLevel l,Map<BlockPos,BlockState> pieces,BlockPos from,net.minecraft.core.Direction back){
        var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>(List.of(from));
        while(!next.isEmpty()&&seen.size()<400){var at=next.poll();if(!seen.add(at))continue;
            for(int i=-1;i<=1;i++){var behind=at.relative(back).relative(back.getClockWise(),i);var s=l.getBlockState(behind);if(!s.canOcclude()||piece(s).contains("window"))return true;}
            for(var d:net.minecraft.core.Direction.values()){var o=pieces.get(at.relative(d));if(o!=null&&curtain(o))next.add(at.relative(d));}
        }
        return false;
    }
    /** What is made to stand with its back to a wall. */
    private static boolean backed(BlockState s){
        return s.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get())&&switch(s.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND)){
            case CHEST_OF_DRAWERS,HALL_STAND,RADIATOR,WASHING_MACHINE,PAY_PHONE->true;default->false;};
    }
    /** What has feet or a post of its own and stands on a floor. */
    private static boolean footed(BlockState s){
        if(s.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get()))return true;
        return s.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.VIGNETTE_DETAIL.get())&&switch(s.getValue(io.github.knaitoe.theoldesthouse.house.VignetteDetailBlock.KIND)){
            case NOTICE_BOARD,MAP_BOARD,BOOK_TRAY->true;default->false;};
    }
    private static final java.util.regex.Pattern FLOORS=java.util.regex.Pattern.compile("slab|stair|step|deck|floor|board|plank|path|rug|carpet|mat|dock|platform|stage|curb|snow|ice|soil|ground");
    private static boolean burns(BlockState s){return s.is(net.minecraft.tags.BlockTags.PLANKS)||s.is(net.minecraft.tags.BlockTags.WOOL)||s.is(net.minecraft.tags.BlockTags.WOOL_CARPETS)||s.is(net.minecraft.tags.BlockTags.LOGS);}
    /**
     * The game wears at any ground a reader stays near: it dries tilled earth, melts snow and ice by a lamp, spreads grass and vines,
     * ripens what is planted. Seven minutes of that by the game's own hand, about six turns for every block, and the place is as it was
     * built: only the House's own things (a ward lamp that drops out) may have moved by themselves.
     */
    private static void leftAlone(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,Map<Long,PalettedContainer<BlockState>[]> made,List<String> wrong){
        for(var c:chunks){var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk!=null)l.tickChunk(chunk,6*4096);}
        changed(l,b,place,own,chunks,made,"turned by itself:",(before,after)->!before.is(after.getBlock())||!ours(before),wrong);
    }
    /**
     * Most places are built from a plan, a slice a tick, and so is every further copy of a story and every room a reader has to themselves:
     * the builder runs once and only says what to set. Built in one go on the same ground, the place comes out the same. What a builder
     * writes to the level itself the plan clears away, and what it reads there is the ground from before the House, so in play those
     * things are missing or wrong. Only a fence, a wall, a pane or a bar may stand otherwise: a plan joins them all once it has run. And what is
     * handed out once in a world may lie in the first of the two.
     */
    private static void asPlanned(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,Runnable ground,Runnable author,List<String> wrong){
        clear(l,own,chunks);ground.run();BuildBlocks.whole(l,author);var made=states(l,chunks);var filled=filled(l,chunks);
        clear(l,own,chunks);ground.run();author.run();
        changed(l,b,place,own,chunks,made,"is not in the plan:",(before,after)->!before.is(after.getBlock())||!before.is(Blocks.IRON_BARS)&&!BuildBlocks.joins(before),wrong);
        holdOther(l,b,place,own,chunks,filled,"hold other things than the plan gives them",wrong);
    }
    /** What stands where it stood and holds something it did not hold before. */
    private static void holdOther(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,Map<BlockPos,CompoundTag> before,String how,List<String> wrong){
        var found=new TreeMap<String,List<String>>();
        filled(l,chunks).forEach((at,holds)->{if(own.isInside(at)&&before.containsKey(at)&&!NbtUtils.compareNbt(holds,before.get(at),true))found.computeIfAbsent(BuiltInRegistries.BLOCK.getKey(l.getBlockState(at).getBlock()).getPath(),k->new ArrayList<>()).add(rel(at,b));});
        found.forEach((what,where)->wrong.add(place+" "+where.size()+" "+how+": "+what+" "+String.join(" ",where.subList(0,Math.min(3,where.size())))));
    }
    /**
     * 0.4.835: a building that a server stop cuts short is swept (LabyrinthBuilder.sweep) and gone through again from the beginning, over what
     * stands there by then. It comes to the same place: its people and its frames once each, nothing spilled on the floor, and the same in every
     * drawer. What the first building wrote down is taken back for it: a story that has noted that it made its people, or stocked its desks, does it
     * no second time. This is the first thing done with a place, while its story has nothing written down yet. What a builder draws by chance is
     * drawn alike both times. Whether a mushroom stays goes by the light, which comes in its own time.
     */
    private static void again(net.minecraft.server.MinecraftServer server,ServerLevel l,BlockPos b,LabyrinthPlace place,BoundingBox own,Set<ChunkPos> chunks,BoundingBox slot,List<String> wrong){
        var data=LabyrinthData.get(server);var before=new CompoundTag();
        l.getRandom().setSeed(place.ordinal());data.noting(before,()->LabyrinthBuilder.buildOne(server,place));var made=states(l,chunks);var stood=bodies(l,own);var filled=filled(l,chunks);
        // The doors come last of all, so a place whose building was cut short has none.
        data.removeDoor(place.entryDoorId());LabyrinthBuilder.sweep(l,b,place,slot,before);l.getRandom().setSeed(place.ordinal());LabyrinthBuilder.buildOne(server,place);var now=bodies(l,own);
        if(!now.equals(stood))wrong.add(place+" held "+stood+", and once a stop had cut its building short and it was built again "+now);
        holdOther(l,b,place+"",own,chunks,filled,"hold other things once a stop has cut the building short",wrong);
        // And nothing less: what a story puts into a drawer once must be in it after all.
        var after=filled(l,chunks);var empty=filled.keySet().stream().filter(at->own.isInside(at)&&after.containsKey(at)&&!NbtUtils.compareNbt(filled.get(at),after.get(at),true)).map(at->rel(at,b)+" "+BuiltInRegistries.BLOCK.getKey(l.getBlockState(at).getBlock()).getPath()).toList();
        if(!empty.isEmpty())wrong.add(place+" "+empty.size()+" hold less once a stop has cut the building short: "+String.join(" ",empty.subList(0,Math.min(6,empty.size()))));
        changed(l,b,place+"",own,chunks,made,"is otherwise once a stop has cut the building short:",(first,second)->!first.is(second.getBlock())&&first.getFluidState().isEmpty()&&second.getFluidState().isEmpty()&&!(first.getBlock() instanceof MushroomBlock)&&!(second.getBlock() instanceof MushroomBlock),wrong);
    }
    /** Who and what stands, lies or hangs on this ground besides its blocks: so many of each kind. (What falls out of a lectern without a book is nothing, and gone when it is first looked at.) */
    private static Map<String,Integer> bodies(ServerLevel l,BoundingBox own){
        var out=new TreeMap<String,Integer>();
        for(var e:l.getEntities((net.minecraft.world.entity.Entity)null,net.minecraft.world.phys.AABB.of(own),e->!(e instanceof net.minecraft.world.entity.player.Player)&&!(e instanceof net.minecraft.world.entity.item.ItemEntity lies&&lies.getItem().isEmpty())))
            out.merge(e instanceof net.minecraft.world.entity.item.ItemEntity lies?"loose "+BuiltInRegistries.ITEM.getKey(lies.getItem().getItem()).getPath():BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(),1,Integer::sum);
        return out;
    }
    /** Bare again, as the House's own ground is before it builds there. Only what is held is touched: clearing must ask for no ground of its own. */
    private static void clear(ServerLevel l,BoundingBox own,Set<ChunkPos> chunks){
        for(var e:l.getEntities((net.minecraft.world.entity.Entity)null,net.minecraft.world.phys.AABB.of(own),e->!(e instanceof net.minecraft.world.entity.player.Player)))e.discard();
        BuildBlocks.whole(l,()->{for(var c:chunks){
            int x0=Math.max(own.minX(),c.getMinBlockX()),x1=Math.min(own.maxX(),c.getMaxBlockX()),z0=Math.max(own.minZ(),c.getMinBlockZ()),z1=Math.min(own.maxZ(),c.getMaxBlockZ());
            if(x0<=x1&&z0<=z1)BuildBlocks.box(l,new BlockPos(x0,own.minY(),z0),new BlockPos(x1,own.maxY(),z1),Blocks.AIR.defaultBlockState(),18);
        }});
        for(var spilled:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,net.minecraft.world.phys.AABB.of(own)))spilled.discard();
    }
    /** What every block entity on this ground holds, but for the mark that each paper filed in the archive has for itself: that is another one every time. */
    private static Map<BlockPos,CompoundTag> filled(ServerLevel l,Set<ChunkPos> chunks){
        var out=new HashMap<BlockPos,CompoundTag>();
        for(var c:chunks){var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk!=null)chunk.getBlockEntities().forEach((at,holder)->{var holds=holder.saveWithoutMetadata(l.registryAccess());for(var key:Set.copyOf(holds.getAllKeys()))if(holds.get(key) instanceof ListTag list&&list.isEmpty())holds.remove(key);
            for(var item:holds.getList("Items",Tag.TAG_COMPOUND))((CompoundTag)item).getCompound("components").getCompound("minecraft:custom_data").remove("ArchivePaper133");out.put(at.immutable(),holds);});}
        return out;
    }
    /** Every block on this ground, as it is now. */
    private static Map<Long,PalettedContainer<BlockState>[]> states(ServerLevel l,Set<ChunkPos> chunks){
        var out=new HashMap<Long,PalettedContainer<BlockState>[]>();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            @SuppressWarnings("unchecked") var copy=(PalettedContainer<BlockState>[])new PalettedContainer[chunk.getSectionsCount()];
            for(int i=0;i<copy.length;i++)if(!chunk.getSection(i).hasOnlyAir())copy[i]=chunk.getSection(i).getStates().copy();
            out.put(c.toLong(),copy);
        }
        return out;
    }
    /** What is no longer as it was, and matters: so many of each kind, and where the first of them are. */
    private static void changed(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,Map<Long,PalettedContainer<BlockState>[]> was,String what,BiPredicate<BlockState,BlockState> matters,List<String> wrong){
        var found=new TreeMap<String,List<String>>();
        for(var c:chunks){
            var copy=was.get(c.toLong());if(copy==null)continue;var chunk=l.getChunkSource().getChunkNow(c.x,c.z);
            for(int i=0;i<copy.length;i++){
                var now=chunk.getSection(i);if(copy[i]==null&&now.hasOnlyAir())continue;int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var before=copy[i]==null?Blocks.AIR.defaultBlockState():copy[i].get(x,y,z);var after=now.getBlockState(x,y,z);if(before==after||!matters.test(before,after))continue;
                    var from=BuiltInRegistries.BLOCK.getKey(before.getBlock()).getPath();var to=BuiltInRegistries.BLOCK.getKey(after.getBlock()).getPath();
                    found.computeIfAbsent(from.equals(to)?from+" otherwise":from+" to "+to,k->new ArrayList<>()).add(rel(new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z),b));
                }
            }
        }
        found.forEach((kind,where)->wrong.add(place+" "+where.size()+" "+what+" "+kind+" "+String.join(" ",where.subList(0,Math.min(3,where.size())))));
    }
    private static boolean ours(BlockState s){return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals(TheOldestHouse.MOD_ID);}
    private static String rel(BlockPos at,BlockPos b){return "["+(at.getX()-b.getX())+","+(at.getY()-b.getY())+","+(at.getZ()-b.getZ())+"]";}
    private static void add(Map<String,List<String>> found,String what,BlockState s,BlockPos at,BlockPos b){
        found.computeIfAbsent(what+" "+BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(),k->new ArrayList<>()).add(rel(at,b));
    }
    private static boolean paired(BlockState s){return s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)||s.hasProperty(BlockStateProperties.BED_PART);}
    private static boolean otherHalf(ServerLevel l,BlockPos at,BlockState s){
        if(s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)){
            var half=s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);var o=l.getBlockState(half==DoubleBlockHalf.UPPER?at.below():at.above());
            return o.is(s.getBlock())&&o.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)!=half;
        }
        var part=s.getValue(BlockStateProperties.BED_PART);var way=s.getValue(HorizontalDirectionalBlock.FACING);
        var o=l.getBlockState(at.relative(part==BedPart.HEAD?way.getOpposite():way));return o.is(s.getBlock())&&o.getValue(BlockStateProperties.BED_PART)!=part;
    }
    /**
     * Put on purpose where they could not come to be by themselves, and nothing is lost if they ever give way. A trodden path runs on under
     * what was built over it, and tilled earth under the House's own corn: both would only go to plain earth that nobody sees. A
     * mushroom minds the light, which has not settled yet when a place is looked over.
     */
    private static boolean meant(BlockState s){return s.is(Blocks.DIRT_PATH)||s.is(Blocks.FARMLAND)||s.is(Blocks.BROWN_MUSHROOM)||s.is(Blocks.RED_MUSHROOM);}
    private static final Map<Block,Boolean> RULES=new IdentityHashMap<>();
    /** Whether a block has a rule of its own about where it can stand. */
    private static boolean rules(Block block){
        return RULES.computeIfAbsent(block,k->{
            for(Class<?> c=k.getClass();c!=null&&c!=BlockBehaviour.class;c=c.getSuperclass())
                try{c.getDeclaredMethod("canSurvive",BlockState.class,LevelReader.class,BlockPos.class);return true;}catch(NoSuchMethodException next){}
            return false;});
    }
}
