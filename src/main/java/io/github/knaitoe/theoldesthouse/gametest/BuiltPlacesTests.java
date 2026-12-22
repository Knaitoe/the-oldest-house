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
 * has everything in it that its builder means it to have.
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
        h.onEachTick(()->{
            var place=places.peek();
            if(place==null){
                store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);
                if(looked[0]!=all)h.fail("Only "+looked[0]+" of "+all+" places were built");
                if(!wrong.isEmpty())h.fail(wrong.size()+" things are wrong with built places: "+String.join("; ",wrong));
                h.succeed();return;
            }
            ServerLevel l=NovelRooms.outside(place)?out:in;var source=l.getChunkSource();var base=LabyrinthPlaces.base(origin,place);var ground=LabyrinthBuilder.ground(origin,place);
            if(held.isEmpty())for(var box:ground)for(int x=box[0]>>4;x<=box[1]>>4;x++)for(int z=box[2]>>4;z<=box[3]>>4;z++){var c=new ChunkPos(x,z);if(held.add(c))source.addRegionTicket(HELD,c,1,c);}
            if(!LabyrinthBuilder.groundHere(l,origin,place))return;
            var own=LabyrinthPlaces.reach(origin,place);
            boolean planned=LabyrinthBuilder.planned(place);
            if(planned||SceneInstances.copyable(place))asPlanned(l,base,planned?place+"":"a copy of "+place,own,held,()->{LabyrinthBuilder.prefillGameTest(l,origin,place);StaceyCover.forget(l,base,place);},
                    ()->{if(planned)LabyrinthBuilder.author(server,l,base,place);else SceneInstances.author(server,l,base,place);},wrong);
            clear(l,own,held);
            // Counted from here, not from before the clearing: a hook with its rope on looks forty-one blocks along when it is taken down.
            var before=here(l,ground);
            if(LabyrinthBuilder.buildOne(server,place))looked[0]++;
            var made=states(l,held);
            var past=new ArrayList<String>();for(long c:here(l,ground))if(!before.contains(c))past.add("["+(ChunkPos.getX(c)*16-base.getX())+","+(ChunkPos.getZ(c)*16-base.getZ())+"]");
            if(!past.isEmpty())wrong.add(place+" went on to "+past.size()+" chunks it had not asked for: "+String.join(" ",past.subList(0,Math.min(6,past.size()))));
            look(l,base,place+"",own,held,wrong);leftAlone(l,base,place+"",own,held,made,wrong);
            for(var c:held)source.removeRegionTicket(HELD,c,1,c);
            held.clear();places.remove();
        });
    }
    /** The rooms each reader has to themselves are built from plans as well, on ground of their own (HouseReadSites, SiloSites, BackseatSites, BorrascaSites). */
    @GameTest(template="empty",batch="built_places_5",timeoutTicks=400000) public static void everyRoomOfAReadersOwnKeepsThePlainRules(GameTestHelper h){
        record Site(String name,boolean outside,Function<BlockPos,net.minecraft.world.phys.AABB> bounds,BiConsumer<ServerLevel,BlockPos> author){}
        var server=h.getLevel().getServer();var sites=new ArrayDeque<Site>();var owner=new UUID(0,826);
        for(var room:HouseReadSites.Room.values())sites.add(new Site(room.name(),room.dimension()==HouseDimensions.OUTSIDE,b->HouseReadRooms.bounds(b,room),(l,b)->HouseReadRooms.build(l,b,room,owner)));
        sites.add(new Site("SILO",true,SiloRooms::bounds,SiloRooms::build));sites.add(new Site("BACKSEAT",true,BackseatRooms::bounds,BackseatRooms::build));sites.add(new Site("BORRASCA",true,BorrascaSites::bounds,BorrascaRooms::build));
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
            clear(l,own,held);BuildBlocks.whole(l,()->site.author().accept(l,b));var made=states(l,held);
            look(l,b,site.name(),own,held,wrong);leftAlone(l,b,site.name(),own,held,made,wrong);
            for(var c:held)source.removeRegionTicket(HELD,c,1,c);
            held.clear();sites.remove();at[0]++;
        });
    }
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
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(s->rules(s.getBlock())||paired(s)))continue;
                int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);if(s.isAir())continue;at.set(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    if(paired(s)&&!otherHalf(l,at,s))add(found,"half of",s,at,b);
                    else if(rules(s.getBlock())&&!s.canSurvive(l,at)&&!meant(s))add(found,"on "+BuiltInRegistries.BLOCK.getKey(l.getBlockState(at.below()).getBlock()).getPath()+" cannot stand:",s,at,b);
                }
            }
        }
        found.forEach((what,where)->wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(3,where.size())))));
    }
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
     * things are missing or wrong. Only a fence, a wall or a pane may stand otherwise: a plan joins them all once it has run. And what is
     * handed out once in a world may lie in the first of the two.
     */
    private static void asPlanned(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,Runnable ground,Runnable author,List<String> wrong){
        ground.run();BuildBlocks.whole(l,author);var made=states(l,chunks);var filled=filled(l,chunks);
        clear(l,own,chunks);ground.run();author.run();
        changed(l,b,place,own,chunks,made,"is not in the plan:",(before,after)->!before.is(after.getBlock())||!BuildBlocks.joins(before),wrong);
        var found=new TreeMap<String,List<String>>();
        filled(l,chunks).forEach((at,holds)->{if(own.isInside(at)&&filled.containsKey(at)&&!NbtUtils.compareNbt(holds,filled.get(at),true))found.computeIfAbsent(BuiltInRegistries.BLOCK.getKey(l.getBlockState(at).getBlock()).getPath(),k->new ArrayList<>()).add(rel(at,b));});
        found.forEach((what,where)->wrong.add(place+" "+where.size()+" hold other things than the plan gives them: "+what+" "+String.join(" ",where.subList(0,Math.min(3,where.size())))));
    }
    /** Bare again, as the House's own ground is before it builds there. Only what is held is touched: clearing must ask for no ground of its own. */
    private static void clear(ServerLevel l,BoundingBox own,Set<ChunkPos> chunks){
        for(var e:l.getEntities((net.minecraft.world.entity.Entity)null,net.minecraft.world.phys.AABB.of(own),e->!(e instanceof net.minecraft.world.entity.player.Player)))e.discard();
        BuildBlocks.whole(l,()->{for(var c:chunks){
            int x0=Math.max(own.minX(),c.getMinBlockX()),x1=Math.min(own.maxX(),c.getMaxBlockX()),z0=Math.max(own.minZ(),c.getMinBlockZ()),z1=Math.min(own.maxZ(),c.getMaxBlockZ());
            if(x0<=x1&&z0<=z1)BuildBlocks.box(l,new BlockPos(x0,own.minY(),z0),new BlockPos(x1,own.maxY(),z1),Blocks.AIR.defaultBlockState(),18);
        }});
    }
    /** What every block entity on this ground holds. */
    private static Map<BlockPos,CompoundTag> filled(ServerLevel l,Set<ChunkPos> chunks){
        var out=new HashMap<BlockPos,CompoundTag>();
        for(var c:chunks){var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk!=null)chunk.getBlockEntities().forEach((at,holder)->{var holds=holder.saveWithoutMetadata(l.registryAccess());for(var key:Set.copyOf(holds.getAllKeys()))if(holds.get(key) instanceof ListTag list&&list.isEmpty())holds.remove(key);out.put(at.immutable(),holds);});}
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
