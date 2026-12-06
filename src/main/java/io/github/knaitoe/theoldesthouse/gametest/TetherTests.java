package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.779, Tether, part 1 (docs/TETHER_0_4_779.md, from docs/superpowers/specs/2026-12-06-tether-design.md): the station built whole in
 * the void, a reader coming in through a hallway door into the module in the suit, low gravity, nothing that hurts, and the airlock
 * that commits them. Not dealt in this part.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_tether") @PrefixGameTestTemplate(false)
public final class TetherTests {
    private TetherTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.TETHER;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+TetherSite.WEST,b.getY()+TetherSite.BOTTOM,b.getZ()+TetherSite.NORTH,b.getX()+TetherSite.EAST+1,b.getY()+TetherSite.TOP+1,b.getZ()+TetherSite.SOUTH+1);}
    private static boolean kind(LiteraryTests.Fixture f,BlockPos rel,TetherBlock.Kind k){return TetherBlock.is(f.level(P).getBlockState(f.base(P).offset(rel)),k);}
    private static boolean kind(LiteraryTests.Fixture f,int x,int y,int z,TetherBlock.Kind k){return kind(f,new BlockPos(x,y,z),k);}
    /** Holds the station's chunks, builds it, and runs {@code then} once it stands. */
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,Runnable then){
        var l=f.level(P);
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the station is resident"))
            .thenExecute(()->{f.build(P);OnwardDoors.install(l,f.base(P),P);then.run();}).thenSucceed();
    }
    @AfterBatch(batch="tether") public static void done(ServerLevel l){close();}

    /** The place is in the House's lists: a one-shot story outside, each reader in a copy of their own, its paper and end, its door,
     * miniature and name on the stair, and not dealt at any depth. */
    @GameTest(template="empty",batch="tether",timeoutTicks=2000)
    public static void placeIsWiredAndNotDealt(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("tether")==P&&P.slot()==262,"the id names the place, slot 262");
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story outside");
        h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==0,"each reader their own copy");
        h.assertTrue(LiteraryRooms.source(P).equals(TetherSite.CHECKLIST)&&LiteraryRooms.ending(P).equals(TetherSite.ENDING),"its paper and its end");
        var text=String.join(" ",LiteraryTexts.source(P).get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());
        h.assertTrue(text.contains("Do not unclip")&&text.contains("Hand over hand"),"the checklist's lines");
        h.assertTrue(LiteraryTexts.hint(P)!=null&&!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("space"),"a hint that does not name space");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<12;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertTrue(d.returnDepth(id)>=Tether.DEPTH,"the reader is deep enough");
        h.assertFalse(Tether.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt in part 1, at any depth");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.TETHER,"its own door");
        h.assertTrue(MiniatureNotes.flavour(P).contains("thimble"),"its miniature");
        h.assertTrue(StaircaseProse.place("tether").equals("the station above the Earth"),"its name on the stair");
        var b=f.base(P);
        h.assertTrue(SceneClock.time(SceneClock.at(f.origin,b,NovelRooms.dimension(P)),0,13000)==4000,"the sun full on it, and still");
        close();h.succeed();
    }

    /** The station, whole: the module closed round its door, its viewport and its inner hatch; the checklist; the airlock and its two
     * hatches; the hull and its rail the whole way; the bulkhead at the far end with the onward door in it, and the other clip. */
    @GameTest(template="empty",batch="tether",timeoutTicks=4000)
    public static void theStationIsBuiltWhole(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var l=f.level(P);var b=f.base(P);
            h.assertTrue(l.getBlockState(b.offset(0,0,1)).getBlock() instanceof DoorBlock,"the House's door in the module's south wall");
            for(int y=1;y<=2;y++)for(int z=-3;z<=-2;z++)h.assertTrue(kind(f,3,y,z,TetherBlock.Kind.VIEWPORT),"the viewport at 3,"+y+","+z);
            h.assertTrue(kind(f,TetherSite.CHECKLIST,TetherBlock.Kind.CHECKLIST),"the checklist by the airlock");
            for(var hatch:List.of(TetherSite.INNER_HATCH,TetherSite.OUTER_HATCH))
                h.assertTrue(kind(f,hatch,TetherBlock.Kind.HATCH)&&kind(f,hatch.above(),TetherBlock.Kind.HATCH_TOP),"a hatch, shut, at "+hatch.toShortString());
            var station=TetherRegistry.STATION.get();
            for(int x=-3;x<=3;x++)for(int y=-1;y<=4;y++)for(int z=-9;z<=1;z++){
                boolean shell=x==-3||x==3||y==-1||y==4||z==-9||z==1;if(!shell)continue;
                boolean door=x==0&&z==1&&(y==0||y==1),window=x==3&&(y==1||y==2)&&(z==-2||z==-3),hatch=x==0&&z==-9&&(y==0||y==1);
                if(door||window)continue;
                h.assertTrue(l.getBlockState(b.offset(x,y,z)).is(station)||hatch,"the module is closed at "+x+","+y+","+z);
            }
            for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++){
                boolean front=x==-2||x==2||y==-1||y==3;if(front)h.assertTrue(l.getBlockState(b.offset(x,y,-13)).is(station),"the airlock is closed at "+x+","+y+",-13");
            }
            for(int z:new int[]{TetherSite.HULL_SOUTH,-74,TetherSite.HULL_NORTH})for(int x=TetherSite.HULL_WEST;x<=TetherSite.HULL_EAST;x++)
                h.assertTrue(kind(f,x,-1,z,TetherBlock.Kind.PLATE),"a hull plate at "+x+",-1,"+z);
            for(int z:new int[]{TetherSite.HULL_SOUTH,-74,TetherSite.HULL_NORTH+1})h.assertTrue(kind(f,TetherSite.RAIL_X,0,z,TetherBlock.Kind.RAIL),"the rail at z "+z);
            h.assertTrue(kind(f,TetherSite.SECOND_CLIP,TetherBlock.Kind.CLIP),"the other clip on the rail by the far hatch");
            for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++)if(!(x==0&&(y==0||y==1)))h.assertTrue(kind(f,x,y,TetherSite.FAR_HATCH.getZ(),TetherBlock.Kind.BULKHEAD),"the bulkhead at "+x+","+y);
            var far=b.offset(TetherSite.FAR_HATCH);
            h.assertTrue(b.offset(TetherSite.FAR_HATCH).equals(OnwardDoors.lower(b,P))&&l.getBlockState(far).getBlock() instanceof DoorBlock,"the far hatch is the way on, set in the bulkhead");
            h.assertTrue(l.getBlockState(b.offset(0,3,-2)).getLightEmission(l,b.offset(0,3,-2))>=10,"the module is lit");
        });
    }

    /** Nothing under the station or round it: below the hull and beside it there is only the void, the whole way along. */
    @GameTest(template="empty",batch="tether",timeoutTicks=4000)
    public static void theStationStandsInTheVoid(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var l=f.level(P);var b=f.base(P);
            for(int z=TetherSite.HULL_SOUTH;z>=TetherSite.HULL_NORTH;z-=8){
                for(int y=-2;y>=TetherSite.BOTTOM;y--)for(int x=-3;x<=3;x++)h.assertTrue(l.getBlockState(b.offset(x,y,z)).isAir(),"the void under the hull at "+x+","+y+","+z);
                for(int y=-1;y<=TetherSite.TOP;y++)for(int x:new int[]{-4,4,TetherSite.WEST,TetherSite.EAST})h.assertTrue(l.getBlockState(b.offset(x,y,z)).isAir(),"the void beside the hull at "+x+","+y+","+z);
                for(int y=1;y<=TetherSite.TOP;y++)h.assertTrue(l.getBlockState(b.offset(0,y,z)).isAir(),"nothing over the hull at 0,"+y+","+z);
            }
            for(var at:List.of(new BlockPos(0,-2,-4),new BlockPos(5,1,-4),new BlockPos(-5,1,-4),new BlockPos(0,6,-4),new BlockPos(0,0,-140)))
                h.assertTrue(l.getBlockState(b.offset(at)).isAir(),"the void round the station at "+at.toShortString());
        });
    }
}
