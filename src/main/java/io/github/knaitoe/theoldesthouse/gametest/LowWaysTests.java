package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.849, the low ways (docs/ON_FOOT_0_4_849.md). In nine stories a reader goes a stretch flat. Seven of them had told the reader's own game nothing of it, and there a player stands up again
 * at the end of every tick. The Pitt's, the trail's and the Closing Hall's stretch are walked in those stories' own cases; here are the other four, gone by a body that has to fit ({@link Afoot}),
 * and back again where the story lets a reader back. Each asks at its end whether the reader's own game was told all the while.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class LowWaysTests {
    private LowWaysTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}Kept.clearAll();DeadAirGame.clearAll();}
    private static BoundingBox box(BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1){return new BoundingBox(b.getX()+x0,b.getY()+y0,b.getZ()+z0,b.getX()+x1,b.getY()+y1,b.getZ()+z1);}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place,int x0,int y0,int z0,int x1,int y1,int z1){var b=f.base(place);f.chunks.hold(f.level(place),new AABB(b.getX()+x0,b.getY()+y0,b.getZ()+z0,b.getX()+x1,b.getY()+y1,b.getZ()+z1));}

    /** Mapping the Interior: in under the house by the loose panel in its skirt, between the piers, down the slope and along the tunnel. */
    @GameTest(template="empty",batch="low_mapping",timeoutTicks=9000)
    public static void outToTheLoosePanelUnderTheHouseAndAlongTheTunnelAndBack(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.MAPPING_INTERIOR;var p=f.player("low_mapping",place);var b=f.base(place);
        var seq=h.startSequence().thenExecute(()->hold(f,place,-16,-8,-70,26,10,2))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(p,place).getInt("WokeVisit201")==1,"their first night begins at the front window"));
        seq=Afoot.walk(h,seq,"from the front window out of the house and around to the loose panel",()->new Afoot(p,b).find(12.5,0,-15.5));
        seq=seq.thenExecute(()->{var at=b.offset(MappingHouse.PANEL);h.assertTrue(standsUp(p.serverLevel().getBlockState(at)),"it stands in the skirt");
            p.gameMode.useItemOn(p,p.serverLevel(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.EAST,at,false));
            h.assertTrue(!standsUp(p.serverLevel().getBlockState(at)),"and a hand pushes it down");});
        seq=Afoot.walk(h,seq,"in under the floor, down the slope and along the tunnel",()->new Afoot(p,b).stooped(9.2,0,-15.5).to(9.2,0,-17.5).to(5,0,-17.5).to(5,0,-21.2).to(5,-2,-26).to(5,-2,-60));
        seq=Afoot.walk(h,seq,"back to the panel and out, without stooping: the story lets go of them in the gap itself, which is a block high",()->new Afoot(p,b).to(5,-2,-26).to(5,0,-21.2).to(5,0,-17.5).to(9.2,0,-17.5).to(9.2,0,-15.5).to(12.5,0,-15.5));
        seq.thenExecute(()->{Afoot.told(p);Afoot.nobodyLiesInTheOpen(h,p,b,box(b,-16,-8,-70,25,9,1),()->MappingHouse.crawling(p,b));}).thenSucceed();
    }
    /** A trapdoor in a wall stands upright when the game calls it open, and lies on the ground when it calls it shut. */
    private static boolean standsUp(BlockState s){return s.getBlock() instanceof TrapDoorBlock&&s.getValue(TrapDoorBlock.OPEN);}
    @AfterBatch(batch="low_mapping") public static void mappingDone(ServerLevel l){close();}

    /** The child's room: under the bed, through the crawlspace into the basement, and up the ladder by the hatch. There is no other way back. */
    @GameTest(template="empty",batch="low_child",timeoutTicks=9000)
    public static void underTheBedThroughTheCrawlspaceAndUpByTheHatch(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.CHILD_ROOM;var p=f.player("low_child",place);var b=f.base(place);var l=f.level(place);
        var seq=h.startSequence().thenExecute(()->hold(f,place,-13,-6,-26,13,8,2)).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&p.getScale()<.6F,"a child's height"))
            .thenExecute(()->Afoot.nobodyLiesInTheOpen(h,p,b,box(b,-13,-6,-26,12,7,1),()->ChildRoom.crawling(p,b)))
            .thenExecute(()->{f.click(p,place,ChildRoom.BED_FOOT);var gap=l.getBlockState(b.offset(ChildRoom.GAP));h.assertTrue(gap.getBlock() instanceof TrapDoorBlock&&gap.getValue(TrapDoorBlock.OPEN),"the bed is pushed off the gap in the floor: "+gap);});
        seq=Afoot.walk(h,seq,"down the gap where the bed stood",()->new Afoot(p,b).to(.5,0,-21.5).to(.5,-2,-22.5));
        seq=Afoot.walk(h,seq,"through the crawlspace and down into the basement",()->new Afoot(p,b).to(6.5,-2,-22.5).to(6.5,-2,-16.5).to(6.5,-4,-14.5).to(6.5,-4,-11.5));
        seq=Afoot.walk(h,seq,"to the ladder",()->new Afoot(p,b).to(4.5,-4,-5.5).to(4.5,-4,-3.5));
        seq=seq.thenExecute(()->{var at=b.offset(ChildRoom.HATCH);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.DOWN,at,false)));
            h.assertTrue(l.getBlockState(at).getValue(TrapDoorBlock.OPEN),"from below the hatch opens");});
        seq=Afoot.walk(h,seq,"up through the hatch into the room again",()->new Afoot(p,b).to(4.5,0,-3.5).to(4.5,0,-5.5));
        seq.thenExecute(()->Afoot.told(p)).thenSucceed();
    }
    @AfterBatch(batch="low_child") public static void childDone(ServerLevel l){close();}

    /** The dead air: under the tall one's arms and back at no more than a player's pace, while it stands still. */
    @GameTest(template="empty",batch="low_dead_air",timeoutTicks=2400)
    public static void underTheTallOnesArmsAndBackWhileTheAirIsDead(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.DEAD_AIR;var p=f.player("low_dead_air",place);var b=f.base(place);
        java.util.function.IntSupplier dead=()->DeadAirGame.set(f.in.getServer()).getInt("Dead");
        var seq=h.startSequence().thenExecute(()->hold(f,place,-30,-30,-75,30,30,5)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the set is resident"))
            .thenExecute(()->{f.click(p,place,DeadAirSet.RECEIVER);f.click(p,place,DeadAirSet.LEVER);h.assertTrue(dead.getAsInt()>0,"the air goes dead, and the tall one stops");f.at(p,place,1.5,0,-17.5);});
        seq=Afoot.walk(h,seq,"under its arms",()->new Afoot(p,b).atAPlayersPace().to(1.5,0,-19.1).stooped(1.5,0,-21.9).to(1.5,0,-24.5));
        seq=Afoot.walk(h,seq,"and back",()->new Afoot(p,b).atAPlayersPace().to(1.5,0,-21.9).stooped(1.5,0,-19.1).to(1.5,0,-17.5));
        seq.thenExecute(()->{h.assertTrue(dead.getAsInt()>0,"there and back before the picture returns");Afoot.told(p);}).thenSucceed();
    }
    @AfterBatch(batch="low_dead_air") public static void deadAirDone(ServerLevel l){close();}

    /** The Kept: the one crawl under the wire, there and back. */
    @GameTest(template="empty",batch="low_kept",timeoutTicks=6000)
    public static void theOneCrawlUnderTheWireAndBack(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.KEPT;var p=f.player("low_kept",place);var b=f.base(place);
        var seq=h.startSequence().thenExecute(()->hold(f,place,-23,-3,-99,23,11,12)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the machine is resident")).thenExecute(()->f.at(p,place,.5,0,-49.5));
        seq=Afoot.walk(h,seq,"under the wire to the hall of chairs",()->new Afoot(p,b).to(.5,0,-52.5).to(.5,0,-56.5).to(2.5,0,-56.5).to(2.5,0,-60.5).to(-.5,0,-60.5).to(-.5,0,-66.5).to(-.5,0,-68.5));
        seq=Afoot.walk(h,seq,"and back",()->new Afoot(p,b).to(-.5,0,-66.5).to(-.5,0,-60.5).to(2.5,0,-60.5).to(2.5,0,-56.5).to(.5,0,-56.5).to(.5,0,-52.5).to(.5,0,-49.5));
        seq.thenExecute(()->Afoot.told(p)).thenSucceed();
    }
    @AfterBatch(batch="low_kept") public static void keptDone(ServerLevel l){close();}

    /** The walking body also looks over homes that are only planned yet ({@code FamilyPlan}), which are no level: there too a ladder goes on through a trapdoor that stands open over it. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void aLadderInAPlannedHomeGoesOnThroughAnOpenTrapdoor(GameTestHelper h){
        var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);var lid=Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,Direction.SOUTH).setValue(TrapDoorBlock.OPEN,true);
        for(boolean open:new boolean[]{true,false}){
            var plan=new BlockGetter(){
                // A shaft in the rock, one cell wide: a ladder up it, a trapdoor half-way, and a ledge around its head.
                @Override public BlockState getBlockState(BlockPos at){
                    if(at.getY()>8)return Blocks.AIR.defaultBlockState();if(at.getX()!=0||at.getZ()!=0||at.getY()<1)return Blocks.STONE.defaultBlockState();
                    return at.getY()==4?lid.setValue(TrapDoorBlock.OPEN,open):ladder;}
                @Override public FluidState getFluidState(BlockPos at){return getBlockState(at).getFluidState();}
                @Override public BlockEntity getBlockEntity(BlockPos at){return null;}
                @Override public int getHeight(){return 64;}
                @Override public int getMinBuildHeight(){return -16;}
            };
            climbs(h,plan,BlockPos.ZERO,open);
        }
        h.succeed();
    }
    /** And in the world up a ladder of a story's own, if that one says so of an open trapdoor over it. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void aLadderOfAStorysOwnGoesOnThroughAnOpenTrapdoor(GameTestHelper h){
        var l=h.getLevel();var b=h.absolutePos(BlockPos.ZERO).above(2);var lid=Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,Direction.SOUTH);
        try{
            for(boolean open:new boolean[]{true,false}){
                for(var at:BlockPos.betweenClosed(b.offset(-1,0,-1),b.offset(1,8,1))){
                    boolean shaft=at.getX()==b.getX()&&at.getZ()==b.getZ()&&at.getY()>b.getY();
                    l.setBlock(at,!shaft?Blocks.STONE.defaultBlockState():at.getY()==b.getY()+4?lid.setValue(TrapDoorBlock.OPEN,open):PittClimbBlock.of(PittClimbBlock.Kind.LADDER,Direction.SOUTH),Block.UPDATE_CLIENTS);
                }
                climbs(h,l,b,open);
            }
        }finally{for(var at:BlockPos.betweenClosed(b.offset(-1,0,-1),b.offset(1,8,1)))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
        h.succeed();
    }
    private static void climbs(GameTestHelper h,BlockGetter where,BlockPos b,boolean open){
        var up=OnFoot.from(where,box(b,-1,0,-1,1,14,1),b.above()).reached().stream().mapToDouble(s->s.y()-b.getY()).max().orElse(-1);
        h.assertTrue(open?up>=9:up<5,"with the trapdoor "+(open?"open one climbs out at the top":"shut one does not")+": as high as "+up);
    }
}
