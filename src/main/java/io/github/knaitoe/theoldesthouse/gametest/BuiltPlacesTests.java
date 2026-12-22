package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: plain rules that every built place keeps, whichever story it holds (docs/PROJECT_REVIEW_2026_12_22.md). Each place is built
 * once, in turn, on the ground the House asks for before it builds there, and looked over from end to end:
 * nothing of it is written on ground that was not asked for; nothing that comes in two halves has only one; and nothing stands or hangs
 * where the game itself says it could not, since the first thing to touch it would knock it off.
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
            var before=here(l,ground);
            if(LabyrinthBuilder.buildOne(server,place))looked[0]++;
            var past=new ArrayList<String>();for(long c:here(l,ground))if(!before.contains(c))past.add("["+(ChunkPos.getX(c)*16-base.getX())+","+(ChunkPos.getZ(c)*16-base.getZ())+"]");
            if(!past.isEmpty())wrong.add(place+" went on to "+past.size()+" chunks it had not asked for: "+String.join(" ",past.subList(0,Math.min(6,past.size()))));
            var own=LabyrinthPlaces.reach(origin,place);look(l,base,place,own,held,wrong);leftAlone(l,base,place,own,held,wrong);
            for(var c:held)source.removeRegionTicket(HELD,c,1,c);
            held.clear();places.remove();
        });
    }
    /** The chunks that are there now, as far round a place's ground as anything of it could reach. */
    private static Set<Long> here(ServerLevel l,List<int[]> ground){
        var out=new HashSet<Long>();
        for(var box:ground)for(int x=(box[0]>>4)-14;x<=(box[1]>>4)+14;x++)for(int z=(box[2]>>4)-14;z<=(box[3]>>4)+14;z++)if(l.getChunkSource().getChunkNow(x,z)!=null)out.add(ChunkPos.asLong(x,z));
        return out;
    }
    /** Looks over what is the place's own: others stand over and under it on the same ground. */
    private static void look(ServerLevel l,BlockPos b,LabyrinthPlace place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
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
    private static void leftAlone(ServerLevel l,BlockPos b,LabyrinthPlace place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var was=new HashMap<Long,net.minecraft.world.level.chunk.PalettedContainer<BlockState>[]>();var at=new BlockPos.MutableBlockPos();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            @SuppressWarnings("unchecked") var copy=(net.minecraft.world.level.chunk.PalettedContainer<BlockState>[])new net.minecraft.world.level.chunk.PalettedContainer[chunk.getSectionsCount()];
            for(int i=0;i<copy.length;i++)if(!chunk.getSection(i).hasOnlyAir())copy[i]=chunk.getSection(i).getStates().copy();
            was.put(c.toLong(),copy);
        }
        for(var c:chunks){var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk!=null)l.tickChunk(chunk,6*4096);}
        var found=new TreeMap<String,List<String>>();
        for(var c:chunks){
            var copy=was.get(c.toLong());if(copy==null)continue;var chunk=l.getChunkSource().getChunkNow(c.x,c.z);
            for(int i=0;i<copy.length;i++){
                var now=chunk.getSection(i);if(copy[i]==null&&now.hasOnlyAir())continue;int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var before=copy[i]==null?Blocks.AIR.defaultBlockState():copy[i].get(x,y,z);var after=now.getBlockState(x,y,z);if(before==after||before.is(after.getBlock())&&BuiltInRegistries.BLOCK.getKey(before.getBlock()).getNamespace().equals(TheOldestHouse.MOD_ID))continue;
                    at.set(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);
                    found.computeIfAbsent("turned by itself: "+BuiltInRegistries.BLOCK.getKey(before.getBlock()).getPath()+" to "+BuiltInRegistries.BLOCK.getKey(after.getBlock()).getPath(),k->new ArrayList<>()).add("["+(at.getX()-b.getX())+","+(at.getY()-b.getY())+","+(at.getZ()-b.getZ())+"]");
                }
            }
        }
        found.forEach((what,where)->wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(3,where.size())))));
    }
    private static void add(Map<String,List<String>> found,String what,BlockState s,BlockPos at,BlockPos b){
        found.computeIfAbsent(what+" "+BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(),k->new ArrayList<>()).add("["+(at.getX()-b.getX())+","+(at.getY()-b.getY())+","+(at.getZ()-b.getZ())+"]");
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
