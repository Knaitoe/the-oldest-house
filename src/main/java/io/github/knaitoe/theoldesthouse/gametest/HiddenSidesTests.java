package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.843: a side of a block is not drawn where the block beside it hides it, and the game goes by what that block says of itself, not by how it is drawn. The
 * Whalestoe's filing cabinets were drawn again on feet, their sides a little in from the edges of the cell, and went on saying that they fill it: there was a
 * black slit in the floor at their feet, and between two of them a strip of nothing.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_pieces") @PrefixGameTestTemplate(false)
public final class HiddenSidesTests {
    private HiddenSidesTests(){}
    /**
     * What may hide more than it covers: a window or a door let into a front, which is open to whoever stands before it and to its own other half. And the stages
     * two kinds of fitting share with others of their block and are never laid in.
     */
    private static boolean let(String id,BlockState s){
        if(id.equals("house_front")||id.equals("polaroid_front"))return true;
        var stage=s.getProperties().stream().filter(p->p.getName().equals("stage")).findFirst();var kind=s.getProperties().stream().filter(p->p.getName().equals("kind")).findFirst();
        if(stage.isEmpty()||kind.isEmpty())return false;
        return s.getValue(stage.get()).equals(3)&&(id.equals("trial_fitting")&&s.getValue(kind.get()).toString().equalsIgnoreCase("RISING_TREAD")||id.equals("settling_fitting")&&s.getValue(kind.get()).toString().toUpperCase(Locale.ROOT).startsWith("PANEL"));
    }
    private static double volume(VoxelShape shape){double sum=0;for(var a:shape.toAabbs())sum+=a.getXsize()*a.getYsize()*a.getZsize();return sum;}
    private static AABB cut(AABB one){return new AABB(Math.max(0,one.minX),Math.max(0,one.minY),Math.max(0,one.minZ),Math.min(1,one.maxX),Math.min(1,one.maxY),Math.min(1,one.maxZ));}
    private static String told(BlockState s){return s.getProperties().stream().map(p->p.getName()+"="+s.getValue(p)).reduce((a,b)->a+","+b).orElse("");}

    @GameTest(template="empty",timeoutTicks=400) public static void noPieceHidesASideThatItDoesNotCover(GameTestHelper h){
        int asked=0;var wrong=new TreeMap<String,String>();
        for(var block:BuiltInRegistries.BLOCK){
            var id=BuiltInRegistries.BLOCK.getKey(block);if(!id.getNamespace().equals(TheOldestHouse.MOD_ID))continue;
            for(var s:block.getStateDefinition().getPossibleStates()){
                if(!s.canOcclude()||let(id.getPath(),s))continue;var drawn=DrawnShapes.of(s);if(drawn.isEmpty())continue;asked++;
                for(var d:Direction.values()){
                    var hides=s.getFaceOcclusionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,d);if(hides.isEmpty())continue;
                    // What it draws in the plane of that side, as deep as the cell, for the side's own shape is given so.
                    VoxelShape covers=Shapes.empty();
                    for(var one:drawn.get()){
                        double gap=switch(d){case DOWN->one.minY;case UP->1-one.maxY;case NORTH->one.minZ;case SOUTH->1-one.maxZ;case WEST->one.minX;case EAST->1-one.maxX;};
                        if(gap>.51/16)continue;
                        var in=cut(one);var axis=d.getAxis();
                        var through=new AABB(axis==Direction.Axis.X?0:in.minX,axis==Direction.Axis.Y?0:in.minY,axis==Direction.Axis.Z?0:in.minZ,axis==Direction.Axis.X?1:in.maxX,axis==Direction.Axis.Y?1:in.maxY,axis==Direction.Axis.Z?1:in.maxZ);
                        if(through.getXsize()>0&&through.getYsize()>0&&through.getZsize()>0)covers=Shapes.or(covers,Shapes.create(through));
                    }
                    double open=volume(Shapes.joinUnoptimized(hides,covers,BooleanOp.ONLY_FIRST));
                    if(open>.01)wrong.putIfAbsent(id.getPath(),told(s)+" hides "+Math.round(open*100)+" hundredths of what stands "+d+" of it and draws nothing there");
                }
            }
        }
        h.assertTrue(asked>5000,"the blocks that hide something and have a drawing of their own were asked: "+asked);
        h.assertTrue(wrong.isEmpty(),wrong.size()+": "+wrong);h.succeed();
    }

    /** And a stair is drawn where it is walked on: every way it can lie, straight and round each kind of corner. (The chair in the trailer is a stair to the game and a chair to everybody else.) */
    @GameTest(template="empty",timeoutTicks=400) public static void everyStairIsDrawnAsItIsWalkedOn(GameTestHelper h){
        int asked=0;var wrong=new TreeMap<String,Set<String>>();
        for(var block:BuiltInRegistries.BLOCK){
            var id=BuiltInRegistries.BLOCK.getKey(block);if(!id.getNamespace().equals(TheOldestHouse.MOD_ID)||!(block instanceof StairBlock)||id.getPath().equals("trailer_chair"))continue;
            for(var s:block.getStateDefinition().getPossibleStates()){
                if(s.getValue(StairBlock.WATERLOGGED))continue;var drawn=DrawnShapes.of(s);if(drawn.isEmpty())continue;asked++;
                VoxelShape seen=Shapes.empty();for(var one:drawn.get()){var in=cut(one);if(in.getXsize()>0&&in.getYsize()>0&&in.getZsize()>0)seen=Shapes.or(seen,Shapes.create(in));}
                double bare=volume(Shapes.joinUnoptimized(s.getShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO),seen,BooleanOp.ONLY_FIRST));
                if(bare>.1)wrong.computeIfAbsent(id.getPath(),k->new TreeSet<>()).add(s.getValue(StairBlock.HALF)+" "+s.getValue(StairBlock.SHAPE));
            }
        }
        h.assertTrue(asked>150,"the stairs of the House's own were asked: "+asked);
        h.assertTrue(wrong.isEmpty(),"stairs with nothing drawn where a foot stands on them: "+wrong);h.succeed();
    }
}
