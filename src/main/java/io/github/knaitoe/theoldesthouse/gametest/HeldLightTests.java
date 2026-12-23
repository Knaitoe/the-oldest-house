package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.HeldLightBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HeldLights;
import io.github.knaitoe.theoldesthouse.labyrinth.HeldLights.Holder;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.830: the lights that move with somebody (HeldLights): hung in open cells only, one to a holder, and never left behind. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class HeldLightTests {
    /** A little over one of a light's own checks. */
    private static final int CHECKED=HeldLightBlock.CHECK+6;
    private static NativeTestChunks far;

    /** Two cells side by side with stone round them: the first in air, the second in still water. */
    private static BlockPos cells(ServerLevel l,BlockPos air){
        for(var at:BlockPos.betweenClosed(air.offset(-1,-1,-1),air.offset(3,1,1)))l.setBlock(at,Blocks.STONE.defaultBlockState(),3);
        l.setBlock(air,Blocks.AIR.defaultBlockState(),3);l.setBlock(air.east(2),Blocks.WATER.defaultBlockState(),3);return air.east(2);
    }
    private static BlockState stray(int level,boolean wet){return LiteraryRegistry.HELD_LIGHT.get().defaultBlockState().setValue(HeldLightBlock.LEVEL,level).setValue(HeldLightBlock.WATERLOGGED,wet);}
    private static int shines(ServerLevel l,BlockPos at){return l.getBlockState(at).getLightEmission(l,at);}
    private static boolean still(ServerLevel l,BlockPos at){var s=l.getBlockState(at);return s.is(Blocks.WATER)&&s.getFluidState().isSource();}

    /** As a server that fell over leaves them: the lights are in the world, and nobody holds them. */
    @GameTest(template="empty",batch="held_light",timeoutTicks=400)
    public static void aLightNobodyHoldsGoesOutByItself(GameTestHelper h){
        var l=h.getLevel();var air=h.absolutePos(new BlockPos(1,1,1));var wet=cells(l,air);
        l.setBlock(air,stray(11,false),Block.UPDATE_CLIENTS);l.setBlock(wet,stray(13,true),Block.UPDATE_CLIENTS);
        h.assertTrue(shines(l,air)==11&&shines(l,wet)==13&&l.getFluidState(wet).isSource(),"both lit, one of them in the water");
        h.startSequence().thenIdle(CHECKED).thenExecute(()->h.assertTrue(l.getBlockState(air).isAir()&&still(l,wet),"out by themselves, with the air and the water as they were: "+l.getBlockState(air)+", "+l.getBlockState(wet)))
            .thenIdle(1).thenSucceed();
    }
    /** Two readers' flashlights on one spot: as bright as the brighter, and dark only when both have gone. */
    @GameTest(template="empty",batch="held_light",timeoutTicks=400)
    public static void twoInOneCellKeepItLitUntilBothHaveGone(GameTestHelper h){
        var l=h.getLevel();var s=l.getServer();var air=h.absolutePos(new BlockPos(1,1,1));var wet=cells(l,air);
        var dim=new Holder("held_two",air,0);var bright=new Holder("held_two",air,1);
        for(var cell:new BlockPos[]{air,wet}){
            h.assertTrue(HeldLights.hang(l,dim,cell,9)&&shines(l,cell)==9,"one light");
            h.assertTrue(HeldLights.hang(l,bright,cell,14)&&shines(l,cell)==14,"a second, brighter");
            HeldLights.out(s,bright);h.assertTrue(shines(l,cell)==9,"the brighter gone, the other is there yet: "+l.getBlockState(cell));
            h.assertTrue(HeldLights.hang(l,bright,cell,14)&&shines(l,cell)==14,"and back");
            HeldLights.out(s,dim);h.assertTrue(shines(l,cell)==14&&cell.equals(HeldLights.of(bright))&&HeldLights.of(dim)==null,"the dimmer gone, the brighter stays");
            HeldLights.out(s,bright);
        }
        h.assertTrue(l.getBlockState(air).isAir()&&still(l,wet),"dark once both have gone: "+l.getBlockState(air)+", "+l.getBlockState(wet));
        // One that is held is there as long as it is, and it is one: moved, it leaves nothing.
        HeldLights.hang(l,dim,air,9);
        h.startSequence().thenIdle(3*CHECKED).thenExecute(()->{
            h.assertTrue(shines(l,air)==9,"held, it does not go out by itself: "+l.getBlockState(air));
            h.assertTrue(HeldLights.hang(l,dim,wet,9)&&shines(l,wet)==9&&l.getBlockState(air).isAir(),"moved into the water, it has left the air");
            HeldLights.out(s,dim);h.assertTrue(still(l,wet),"and out, the water");
        }).thenIdle(1).thenSucceed();
    }
    /** A flashlight pointed at something takes nothing's place: what stands in a cell keeps it, and the light hangs before it. */
    @GameTest(template="empty",batch="held_light",timeoutTicks=400)
    public static void aLightHangsBeforeWhatStandsInItsWayAndNeverInItsPlace(GameTestHelper h){
        var l=h.getLevel();var s=l.getServer();var at=h.absolutePos(new BlockPos(0,1,0));var hand=new Holder("held_before",at);
        for(var cell:BlockPos.betweenClosed(at.offset(-1,-1,-1),at.offset(6,3,1)))l.setBlock(cell,(cell.getY()<at.getY()?Blocks.GRASS_BLOCK:Blocks.AIR).defaultBlockState(),3);
        var lamp=Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,7);
        BlockState[] there={Blocks.SHORT_GRASS.defaultBlockState(),Blocks.POPPY.defaultBlockState(),Blocks.SNOW.defaultBlockState(),lamp,Blocks.TORCH.defaultBlockState(),Blocks.WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,3)};
        for(var what:there){
            var cell=at.offset(4,0,0);l.setBlock(cell,what,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            h.assertTrue(HeldLights.hang(l,hand,at,12),"lit before it");
            h.assertFalse(HeldLights.hang(l,hand,cell,12),"not in the place of "+what);
            h.assertTrue(l.getBlockState(cell)==what&&HeldLights.of(hand)==null&&l.getBlockState(at).isAir(),"it stands as it did, and the light is out: "+l.getBlockState(cell));
            var eye=Vec3.atCenterOf(at);var stop=Vec3.atCenterOf(cell).add(.4,0,0);
            h.assertTrue(cell.west().equals(HeldLights.back(l,eye,stop,.3)),"back along the beam, the next open cell: "+HeldLights.back(l,eye,stop,.3)+" before "+what);
            l.setBlock(cell,Blocks.AIR.defaultBlockState(),3);
        }
        // Against a wall before one's nose there is no cell before it but one's own; and with the head in a hedge, none.
        l.setBlock(at.east(),Blocks.STONE.defaultBlockState(),3);
        h.assertTrue(at.equals(HeldLights.back(l,Vec3.atCenterOf(at),Vec3.atCenterOf(at).add(.5,0,0),.6)),"a wall before one's eyes: "+HeldLights.back(l,Vec3.atCenterOf(at),Vec3.atCenterOf(at).add(.5,0,0),.6));
        l.setBlock(at,Blocks.SHORT_GRASS.defaultBlockState(),3);
        h.assertTrue(HeldLights.back(l,Vec3.atCenterOf(at),Vec3.atCenterOf(at).add(.5,0,0),.6)==null,"and nowhere to hang it");
        HeldLights.out(s,hand);h.succeed();
    }
    /** Whoever leaves the game takes theirs along, whatever story it was from; nobody else's goes with it. */
    @GameTest(template="empty",batch="held_light",timeoutTicks=400)
    public static void whoeverLeavesTheGameTakesTheirLightAlong(GameTestHelper h){
        var l=h.getLevel();var air=h.absolutePos(new BlockPos(1,1,1));var wet=cells(l,air);var p=NativeTestPlayers.survival(h,"held_leaver");var id=p.getUUID();
        var theirs=new Holder("held_leaving",id);var another=new Holder("held_leaving",java.util.UUID.randomUUID());
        h.assertTrue(HeldLights.hang(l,theirs,wet,12)&&HeldLights.hang(l,another,air,12),"two lights");
        NativeTestPlayers.remove(p);
        var gone=still(l,wet)&&HeldLights.of(theirs)==null;var stays=shines(l,air)==12;HeldLights.out(l.getServer(),another);
        h.assertTrue(gone&&stays,"theirs is out and the other's is not: "+l.getBlockState(wet)+", "+stays);h.succeed();
    }

    /** As the server stops, before it saves for the last time, every one of them is out of the world. */
    @GameTest(template="empty",batch="held_light_stop",timeoutTicks=400)
    public static void aStopPutsThemAllOut(GameTestHelper h){
        var l=h.getLevel();var air=h.absolutePos(new BlockPos(1,1,1));var wet=cells(l,air);
        h.assertTrue(HeldLights.hang(l,new Holder("held_stop","a"),air,11)&&HeldLights.hang(l,new Holder("held_stop","b"),wet,15),"two lights");
        HeldLights.stopping(new ServerStoppingEvent(l.getServer()));
        h.assertTrue(l.getBlockState(air).isAir()&&still(l,wet)&&HeldLights.of(new Holder("held_stop","a"))==null,"out, both of them: "+l.getBlockState(air)+", "+l.getBlockState(wet));h.succeed();
    }

    /**
     * The manor stands twice, and what is inside it is shown on the outside (HouseDimensionMirror). A bulb hung in a room has its copy in
     * the window, which nobody holds: it must not go out while the bulb burns, and must once that is out.
     */
    @GameTest(template="empty",batch="held_light_manor",timeoutTicks=2400)
    public static void theCopyInTheManorsWindowBurnsAsLongAsTheBulbInside(GameTestHelper h){
        var l=h.getLevel();var inside=HouseTestLevel.get(l.getServer(),HouseDimensions.INTERIOR);var at=new BlockPos(h.absolutePos(BlockPos.ZERO).getX(),120,h.absolutePos(BlockPos.ZERO).getZ());
        var bulb=new Holder("held_manor",at);far=new NativeTestChunks();far.hold(inside,new AABB(at).inflate(1));far.hold(l,new AABB(at).inflate(1));
        h.startSequence().thenWaitUntil(()->h.assertTrue(far.ready()&&far.ticking(),"both grounds are there"))
            .thenExecute(()->{
                inside.setBlock(at,Blocks.AIR.defaultBlockState(),3);l.setBlock(at,Blocks.AIR.defaultBlockState(),3);
                h.assertTrue(HeldLights.hang(inside,bulb,at,12),"a bulb hung in the room");l.setBlock(at,inside.getBlockState(at),Block.UPDATE_CLIENTS);})
            .thenIdle(3*CHECKED).thenExecute(()->h.assertTrue(shines(l,at)==12&&shines(inside,at)==12,"it burns, and so does its copy: "+inside.getBlockState(at)+", "+l.getBlockState(at)))
            .thenIdle(1).thenExecute(()->HeldLights.out(l.getServer(),bulb))
            .thenIdle(CHECKED).thenExecute(()->h.assertTrue(inside.getBlockState(at).isAir()&&l.getBlockState(at).isAir(),"out, and its copy with it: "+inside.getBlockState(at)+", "+l.getBlockState(at)))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="held_light_manor") public static void manorDone(ServerLevel l){if(far!=null){far.close();far=null;}}
}
