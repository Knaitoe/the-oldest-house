package io.github.knaitoe.theoldesthouse.labyrinth;
import java.util.*;
import io.github.knaitoe.theoldesthouse.labyrinth.CampDecorBlock.Kind;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
/** The six cabins' weathered walls and floors, the lantern each has over its middle, and what hangs by every door. What fills them is {@link CampCabins}'. */
public final class CampBloodDecor {
    private static Map<BlockPos,BlockState> plan;
    private CampBloodDecor(){}
    public static Map<BlockPos,BlockState> cells(){if(plan!=null)return plan;var cells=new LinkedHashMap<BlockPos,BlockState>();int cabin=0;
        for(int x:new int[]{-20,20})for(int z:new int[]{-26,-57,-83}){int variant=cabin++;
            for(int xx=x-8;xx<=x+8;xx++)for(int zz=z-7;zz<=z+7;zz++)cells.put(new BlockPos(xx,-1,zz),CampDecorBlock.of(Kind.FLOOR,Direction.NORTH,variant));
            for(int y=0;y<5;y++){
                for(int xx=x-8;xx<=x+8;xx++)for(int zz:new int[]{z-7,z+7})cells.put(new BlockPos(xx,y,zz),CampDecorBlock.of(Kind.WALL,Direction.NORTH,variant));
                for(int zz=z-6;zz<=z+6;zz++)for(int xx:new int[]{x-8,x+8})cells.put(new BlockPos(xx,y,zz),CampDecorBlock.of(Kind.WALL,Direction.NORTH,variant));
            }
            cells.put(new BlockPos(x+7,1,z+3),CampDecorBlock.of(Kind.NOTICE,Direction.WEST,variant));
            cells.put(new BlockPos(x-7,1,z+3),CampDecorBlock.of(Kind.FIRST_AID,Direction.EAST,variant));
            cells.put(new BlockPos(x+(x<0?7:-7),2,z),CampDecorBlock.of(Kind.SIGN,x<0?Direction.WEST:Direction.EAST,variant));
            cells.put(new BlockPos(x,3,z),CampDecorBlock.of(Kind.LANTERN,Direction.NORTH,variant));
        }plan=Collections.unmodifiableMap(cells);return plan;
    }
    /** 0.4.828: the boards run down to the floor on all four sides. Two of them had a course of stone at their foot, and the post cut short by the window left its stump. */
    private static boolean replaceable(BlockState old,BlockState next,BlockPos rel){
        var kind=next.getValue(CampDecorBlock.KIND);boolean foot=rel.getY()==0&&(old.is(Blocks.DARK_OAK_PLANKS)||old.is(Blocks.STRIPPED_DARK_OAK_LOG)&&Math.abs(Math.abs(rel.getX())-20)<=2&&(rel.getZ()==-33||rel.getZ()==-64||rel.getZ()==-90));
        return kind==Kind.WALL?foot||old.is(Blocks.SPRUCE_PLANKS):kind==Kind.FLOOR?old.is(Blocks.SPRUCE_PLANKS):kind==Kind.LANTERN?old.is(Blocks.LANTERN):old.isAir();
    }
    /** Queued after the original structure: keep doors, windows, papers and finite supplies exactly where they are. */
    public static void build(ServerLevel l,BlockPos b){for(var entry:cells().entrySet()){var at=b.offset(entry.getKey());if(replaceable(BuildBlocks.state(l,at),entry.getValue(),entry.getKey()))
        BuildBlocks.set(l,at,entry.getValue(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS);}}
}
