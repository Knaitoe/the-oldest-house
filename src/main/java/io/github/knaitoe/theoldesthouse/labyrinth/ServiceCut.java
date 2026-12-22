package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.BlockHitResult;

/** One two-block maintenance passage across a real partition. Never changes a dealt door or fold. */
public final class ServiceCut {
    private ServiceCut(){}
    public record Cut(BlockPos latch,BlockPos back,int saved){}
    private static final Map<MazeLayout,Optional<Cut>> CACHE=new WeakHashMap<>();
    private static Map<MazeLayout.Cell,Integer> distances(MazeLayout m,MazeLayout.Cell start){
        var q=new ArrayDeque<MazeLayout.Cell>();
        var d=new HashMap<MazeLayout.Cell,Integer>();
        q.add(start);d.put(start,0);
        while(!q.isEmpty()){
            var at=q.remove();
            for(var next:m.graph().get(at))if(d.putIfAbsent(next,d.get(at)+1)==null)q.add(next);
        }
        return d;
    }
    public static Optional<Cut> plan(LabyrinthPlace place,MazeLayout m){
        return CACHE.computeIfAbsent(m,ignored->{
            var start=distances(m,m.start());var end=distances(m,m.goal());
            var fragments=LabyrinthDomestic.mazeFragments(place,m);
            Cut best=null;
            for(var a:m.graph().keySet())for(var dir:List.of(Direction.NORTH,Direction.EAST)){
                var b=new MazeLayout.Cell(a.x()+dir.getStepX(),a.row()-dir.getStepZ());
                if(!start.containsKey(b)||m.graph().get(a).contains(b))continue;
                var near=start.get(a)<start.get(b)?a:b;
                var far=near.equals(a)?b:a;
                int saved=start.get(m.goal())-start.get(near)-1-end.get(far);
                if(saved<2||best!=null&&saved<=best.saved())continue;
                var one=m.node(a).relative(dir,2);var two=one.relative(dir);
                if(m.floor().contains(one)||m.floor().contains(two)||LabyrinthMaze.nearFold(m,one)||LabyrinthMaze.nearFold(m,two))continue;
                if(fragments.stream().anyMatch(f->f.back().distManhattan(one)<=2||f.back().distManhattan(two)<=2))continue;
                best=far.equals(a)?new Cut(one,two,saved):new Cut(two,one,saved);
            }
            return Optional.ofNullable(best);
        });
    }
    private static final Block[] TILES={Blocks.BLUE_TERRACOTTA,Blocks.GREEN_TERRACOTTA,Blocks.YELLOW_TERRACOTTA,Blocks.RED_TERRACOTTA};
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static final Map<ServerLevel,Set<BlockPos>> DONE=new WeakHashMap<>();
    static void upgrade(ServerLevel l,BlockPos base,LabyrinthPlace place,MazeLayout m){
        var done=DONE.computeIfAbsent(l,key->new HashSet<>());
        if(done.contains(base))return;
        for(var c:m.graph().keySet())if(!Chunks.column(l,base.offset(m.node(c))))return;
        install(l,base,place,m);
        done.add(base.immutable());
    }
    static void install(ServerLevel l,BlockPos base,LabyrinthPlace place,MazeLayout m){
        for(var entry:m.graph().entrySet()){
            if(entry.getValue().size()<3)continue;
            var c=entry.getKey();var center=base.offset(m.node(c)).below();
            var tile=TILES[Math.floorMod(c.x()+3*c.row(),4)];
            for(var d:Direction.Plane.HORIZONTAL){
                var at=center.relative(d);
                if(entry.getValue().contains(new MazeLayout.Cell(c.x()+d.getStepX(),c.row()-d.getStepZ()))
                        &&Chunks.column(l,at)&&l.getBlockState(at).is(Blocks.SMOOTH_STONE))l.setBlock(at,tile.defaultBlockState(),FLAGS);
            }
        }
        var cut=plan(place,m).orElse(null);if(cut==null)return;
        var data=LabyrinthData.get(l.getServer());
        var state=data.state(place.id());
        var latch=base.offset(cut.latch());var back=base.offset(cut.back());
        for(var at:List.of(latch,back,latch.above(),back.above()))
            if(!Chunks.column(l,at)||!l.getBlockState(at).is(Blocks.LIGHT_GRAY_TERRACOTTA))return;
        if(state.getBoolean("ServiceOpen")&&state.getLong("ServiceLatch")==cut.latch().asLong()){
            clear(l,latch,back);return;
        }
        l.setBlock(latch,Blocks.CUT_COPPER.defaultBlockState(),FLAGS);
        l.setBlock(latch.above(),Blocks.CHISELED_COPPER.defaultBlockState(),FLAGS);
        for(var at:List.of(back,back.above()))l.setBlock(at,Blocks.POLISHED_ANDESITE.defaultBlockState(),FLAGS);
    }
    private static void clear(ServerLevel l,BlockPos latch,BlockPos back){
        for(var at:List.of(latch,back,latch.above(),back.above()))l.setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS);
    }
    public static boolean handle(ServerPlayer p,BlockHitResult hit){
        var l=p.serverLevel();var at=hit.getBlockPos();
        if(l.dimension()!=HouseDimensions.INTERIOR||p.isSpectator()||!p.isAlive()||!p.getMainHandItem().isEmpty()||p.distanceToSqr(at.getCenter())>16)return false;
        var block=l.getBlockState(at);
        if(DomesticDuct.use(p,hit))return true;
        if(!block.is(Blocks.CUT_COPPER)&&!block.is(Blocks.CHISELED_COPPER)&&!block.is(Blocks.POLISHED_ANDESITE))return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        var place=LabyrinthPlaces.placeAt(origin,at);if(!LabyrinthMaze.isMaze(place))return false;
        var base=LabyrinthPlaces.base(origin,place);
        var cut=plan(place,LabyrinthMaze.layout(p.server,place)).orElse(null);if(cut==null)return false;
        var latch=base.offset(cut.latch());var back=base.offset(cut.back());
        if(at.equals(back)||at.equals(back.above())){
            PuzzleRooms.say(p,"The hinges are on the other side.");return true;
        }
        if(!at.equals(latch)&&!at.equals(latch.above()))return false;
        var dir=Direction.fromDelta(latch.getX()-back.getX(),0,latch.getZ()-back.getZ());
        if(hit.getDirection()!=dir||p.blockPosition().distManhattan(latch)>=p.blockPosition().distManhattan(back))return false;
        if(!l.getBlockState(latch).is(Blocks.CUT_COPPER)||!l.getBlockState(latch.above()).is(Blocks.CHISELED_COPPER)
            ||!l.getBlockState(back).is(Blocks.POLISHED_ANDESITE)||!l.getBlockState(back.above()).is(Blocks.POLISHED_ANDESITE))return false;
        clear(l,latch,back);
        var data=LabyrinthData.get(p.server);var state=data.state(place.id());
        state.putBoolean("ServiceOpen",true);state.putLong("ServiceLatch",cut.latch().asLong());data.setState(place.id(),state);
        l.playSound(null,latch,SoundEvents.IRON_TRAPDOOR_OPEN,SoundSource.BLOCKS,.8F,.65F);
        return true;
    }
}
