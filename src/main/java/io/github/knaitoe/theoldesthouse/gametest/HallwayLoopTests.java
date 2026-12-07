package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.800, the owner's playtest notes: "There are far too many hallways looping back onto themselves." The halls a reader has just passed
 * are not dealt again while there are others, the doors of one hall lead into different halls, and fewer doors fold back.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class HallwayLoopTests {
    private HallwayLoopTests(){}

    private static UUID deepReader(LabyrinthData data,int depth){
        var id=UUID.randomUUID();
        for(int d=0;d<depth;d++)data.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(d,64,0),0F,true));
        return id;
    }
    private static List<LabyrinthPlace> halls(LabyrinthData data,UUID id){
        int depth=data.returnDepth(id);
        return LabyrinthDealer.grayAvailable(data,id).stream().filter(LabyrinthPacing::ordinary).filter(LabyrinthDealer::onward)
            .filter(p->p!=LabyrinthPlace.JUNCTION&&LabyrinthDealer.grayWeight(data,id,p,depth)>0).toList();
    }

    /** Deep in, from an ordinary hall: no door leads into any of the three halls passed before it, and no two of its doors into one hall. */
    @GameTest(template="empty",batch="hallway_loops")
    public static void hallsDoNotComeRoundAgain(GameTestHelper h){
        var data=LabyrinthData.get(h.getLevel().getServer());var random=RandomSource.create(8000L);int n=300;
        int round=0,twice=0,dealt=0;
        for(int i=0;i<n;i++){
            var id=deepReader(data,LabyrinthPacing.DEEP_DEPTH+2);var pool=new ArrayList<>(halls(data,id));
            h.assertTrue(pool.size()>=8,"enough halls to deal from: "+pool.size());
            var road=new ArrayList<LabyrinthPlace>();
            while(road.size()<4){var p=pool.remove(random.nextInt(pool.size()));road.add(p);data.visit(id,p);}
            var here=road.get(3);var passed=road.subList(0,3);
            var doors=new ArrayList<LabyrinthData.Door>();
            for(int j=0;j<3;j++)doors.add(new LabyrinthData.Door("loop800_"+id+"_"+j,HouseDimensions.INTERIOR,new BlockPos(j,64,0),Direction.NORTH,LabyrinthData.DEALT,false));
            LabyrinthDealer.deal(data,id,doors,here,random);
            var seen=new HashSet<LabyrinthPlace>();
            for(var door:doors){var dl=data.deal(id,door);var p=dl==null?null:LabyrinthPlace.byId(dl.place());
                if(p==null||!LabyrinthPacing.ordinary(p))continue;dealt++;
                if(passed.contains(p))round++;
                if(!seen.add(p))twice++;}
        }
        h.assertTrue(dealt>n,"ordinary halls were dealt: "+dealt);
        h.assertTrue(round==0,"no door leads back into one of the last halls passed: "+round+" of "+dealt);
        h.assertTrue(twice==0,"no two doors of a hall lead into the same hall: "+twice+" of "+dealt);
        h.succeed();
    }

    /** The rule for any way on: the last four places a reader was in are kept back while two others can be dealt; with fewer, only the
     * one just left, as before. */
    @GameTest(template="empty",batch="hallway_loops")
    public static void theLastFourAreKeptBack(GameTestHelper h){
        var data=LabyrinthData.get(h.getLevel().getServer());var id=deepReader(data,LabyrinthPacing.DEEP_DEPTH+2);var all=halls(data,id);
        h.assertTrue(all.size()>=7,"enough halls: "+all.size());
        for(int k=0;k<4;k++)data.visit(id,all.get(k));
        var gray=new ArrayList<>(all.subList(0,7));LabyrinthDealer.unrepeated(gray,data,id);
        h.assertTrue(gray.equals(all.subList(4,7)),"the last four kept back: "+gray);
        var few=new ArrayList<>(all.subList(0,5));LabyrinthDealer.unrepeated(few,data,id);
        h.assertTrue(few.size()==4&&!few.contains(all.get(2)),"with only one other, only the one just left: "+few);
        h.succeed();
    }

    /** Fewer doors fold back: about one ordinary door in ten deep in. */
    @GameTest(template="empty",batch="hallway_loops")
    public static void fewerDoorsFold(GameTestHelper h){
        h.assertTrue(Folds.FOLD_IN>=10,"one door in ten or fewer: "+Folds.FOLD_IN);
        h.succeed();
    }
}
