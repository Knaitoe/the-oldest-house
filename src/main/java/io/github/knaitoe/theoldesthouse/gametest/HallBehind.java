package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.ElkCarcassMap;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthDoors;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.OnwardDoors;
import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * 0.4.838 (docs/ARRIVAL_HOUSES_0_4_838.md): whoever comes out of doors by one of the House's doors has the hall they left laid behind them. Nothing of
 * it may be seen from outside but what stands in the open door: here a hall fifteen wide, eight high and seventeen long is laid, all of gold and empty,
 * the widest there is, and all the air round it is walked through, in halves of a block, for a roof of slabs is as tight as one of whole blocks.
 */
final class HallBehind {
    private HallBehind(){}
    /** The hall of gold, its door at {@code hall}, looking south. */
    static void build(ServerLevel l,BlockPos hall){
        for(var at:BlockPos.betweenClosed(hall.offset(-7,-1,0),hall.offset(7,7,16))){
            var r=at.subtract(hall);boolean shell=Math.abs(r.getX())==7||r.getY()==-1||r.getY()==7||r.getZ()==0||r.getZ()==16;
            l.setBlock(at,(shell?Blocks.GOLD_BLOCK:Blocks.AIR).defaultBlockState(),2);
        }
        for(var half:DoubleBlockHalf.values())l.setBlock(half==DoubleBlockHalf.LOWER?hall:hall.above(),Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF,half),18);
    }
    /** Where nobody is ever outside: the silo is seen from within only, and in the two rooms that stand in for a copy of somebody's home nobody is at all. */
    private static final Set<LabyrinthPlace> NOBODY_OUTSIDE=EnumSet.of(LabyrinthPlace.SILO,LabyrinthPlace.FAMILY_COPY,LabyrinthPlace.OLD_CABIN);
    /**
     * Lays it behind the place's own door and says what can be seen of it from outside; whether whoever looks back sees less of it than most doors show, for
     * they stand in the side of a passage; whether the place's own way on, where that stands beside the door, is gone; and whether one can walk out at all.
     */
    static void look(ServerLevel l,BlockPos b,LabyrinthPlace place,BlockPos hall,List<String> wrong){
        if(NOBODY_OUTSIDE.contains(place))return;
        var entry=LabyrinthData.get(l.getServer()).door(place.entryDoorId());if(entry==null||!entry.dimension.equals(l.dimension()))return;
        var from=new LabyrinthData.Door("hall_behind",l.dimension(),hall,Direction.SOUTH,LabyrinthData.toPlace(place),true);
        var in=LabyrinthPlaces.localVestibule();var before=new HashMap<BlockPos,BlockState>();
        for(var at:BlockPos.betweenClosed(b.offset(in.minX(),in.minY(),in.minZ()),b.offset(in.maxX(),in.maxY(),in.maxZ())))before.put(at.immutable(),l.getBlockState(at));
        for(var way:List.of(new BlockPos(0,0,0),new BlockPos(0,1,0),new BlockPos(0,0,-1),new BlockPos(0,1,-1)))if(!l.getBlockState(b.offset(way)).getCollisionShape(l,b.offset(way)).isEmpty())
            wrong.add(place+": the way out of its door is shut at ["+way.toShortString()+"] by "+l.getBlockState(b.offset(way)).getBlock());
        boolean ownWay=LabyrinthDoors.layBehind(l,from,l,entry,place,null)>=0;
        if(!ownWay&&l.getBlockState(b.offset(0,-1,3)).is(Blocks.GOLD_BLOCK)){
            // The yacht's upper deck lies three courses over its door.
            var filled=BlockPos.betweenClosedStream(b.offset(-6,0,2),b.offset(6,place==LabyrinthPlace.ELK_CARCASSES?ElkCarcassMap.ARRIVAL_TOP:4,8)).filter(at->!l.getBlockState(at).isAir()).map(at->at.subtract(b)).toList();
            if(!filled.isEmpty())wrong.add(place+": "+filled.size()+" cells of the hall one looks back on are filled, the first ["+filled.getFirst().toShortString()+"] with "+l.getBlockState(b.offset(filled.getFirst())).getBlock());
        }
        var on=OnwardDoors.lower(b,place);if(on!=null&&before.containsKey(on)&&!l.getBlockState(on).is(before.get(on).getBlock()))wrong.add(place+": its way on is gone after an arrival: "+l.getBlockState(on));
        var seen=new LinkedHashSet<BlockPos>();
        var round=new BoundingBox(b.getX()-13,b.getY()-1,b.getZ()-4,b.getX()+13,b.getY()+16,b.getZ()+23);
        // Two steps to a block; from the four sides and the top of the ground looked at.
        int w=2*round.getXSpan(),t=2*round.getYSpan(),d=2*round.getZSpan();var closed=new int[round.getXSpan()][round.getYSpan()][round.getZSpan()];
        for(int x=0;x<w/2;x++)for(int y=0;y<t/2;y++)for(int z=0;z<d/2;z++)closed[x][y][z]=closed(l,new BlockPos(round.minX()+x,round.minY()+y,round.minZ()+z));
        var reached=new BitSet(w*t*d);var next=new ArrayDeque<int[]>();
        for(int x=0;x<w;x++)for(int y=0;y<t;y++)for(int z=0;z<d;z++)if(x==0||x==w-1||y==t-1||z==0||z==d-1)next.add(new int[]{x,y,z});
        while(!next.isEmpty()){
            var c=next.poll();if(c[0]<0||c[1]<0||c[2]<0||c[0]>=w||c[1]>=t||c[2]>=d)continue;
            var at=new BlockPos(round.minX()+c[0]/2,round.minY()+c[1]/2,round.minZ()+c[2]/2);
            var was=before.get(at);if(was!=null&&!(l.getBlockState(at).getBlock() instanceof DoorBlock)&&l.getBlockState(at)!=was)seen.add(at.subtract(b));
            if((closed[c[0]/2][c[1]/2][c[2]/2]>>(c[0]%2+2*(c[1]%2)+4*(c[2]%2))&1)==1)continue;
            int n=(c[0]*t+c[1])*d+c[2];if(reached.get(n))continue;reached.set(n);
            // One leaf block lets one see through it; two of them, one behind the other, do not.
            boolean leaves=l.getBlockState(at).is(BlockTags.LEAVES);
            for(var to:Direction.values()){
                int x=c[0]+to.getStepX(),y=c[1]+to.getStepY(),z=c[2]+to.getStepZ();
                if(leaves&&(x>>1!=c[0]/2||y>>1!=c[1]/2||z>>1!=c[2]/2)&&l.getBlockState(new BlockPos(round.minX()+(x>>1),round.minY()+(y>>1),round.minZ()+(z>>1))).is(BlockTags.LEAVES))continue;
                next.add(new int[]{x,y,z});
            }
        }
        var cells=List.copyOf(seen);
        if(cells.isEmpty())return;
        int front=(int)cells.stream().filter(c->c.getZ()==1).count(),sides=(int)cells.stream().filter(c->c.getZ()>1&&Math.abs(c.getX())==7).count(),top=(int)cells.stream().filter(c->c.getY()==7).count();
        wrong.add(place+": "+cells.size()+" blocks of the hall somebody came from are seen from outside ("+front+" in front, "+sides+" at its sides, "+top+" on top), the first at ["+cells.stream().limit(4).map(BlockPos::toShortString).reduce((x,y)->x+"] ["+y).orElse("")+"]");
    }
    private static final Map<BlockState,Integer> CLOSED=new HashMap<>();
    /** Which of the eight parts of a block's cell nothing is seen through: x, y and z of the part are its bits 0, 1 and 2. */
    private static int closed(ServerLevel l,BlockPos at){
        var s=l.getBlockState(at);if(s.getBlock() instanceof DoorBlock||s.isSolidRender(l,at))return 255;if(!s.canOcclude())return DrawnShapes.closed(s);
        return CLOSED.computeIfAbsent(s,k->{
            var shape=k.getOcclusionShape(l,at);int all=0;
            // A trodden path is a sixteenth lower than a block, and nothing is seen past it.
            for(int i=0;i<8;i++){double x=i%2*.4+.1,y=i/2%2*.4+.1,z=i/4*.4+.1;if(!Shapes.joinIsNotEmpty(Shapes.box(x,y,z,x+.4,y+.4,z+.4),shape,BooleanOp.ONLY_FIRST))all|=1<<i;}
            return all;
        });
    }
}
