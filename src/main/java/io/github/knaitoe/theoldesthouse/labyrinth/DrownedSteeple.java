package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * 0.4.769 (the owner: "can we improve the texture of the steeple? in all relevant maps? make it more obviously a church?"): the
 * drowned church of Indian Lake, one building wherever the lake is shown. A square tower of deepslate brick; a belfry with a
 * pointed arch in each face, shuttered with louvers below its head and lit from inside; a spire of slate tiles, its middle course
 * open on four sides with the bell hung in it; a pale stone cross at the top, lit as if by the moon. In Proofrock and the Shallows
 * the tower stands out of the lake to the foot of its belfry. On the phone's lake the water is higher, at the louvers: the arches'
 * heads, the spire, the bell and the cross stand above it. Where the lake bed allows, the ridge of the nave's roof runs south from
 * the tower under the water, a window lit in its gable. The louvers close the tower: nobody climbs in from the lake, and in
 * Proofrock the air inside it is reached only from the church below, as it was.
 */
public final class DrownedSteeple {
    /** Rows over the belfry's lowest: the eaves, the open course the bell hangs in, the cap, and the cross's foot, bar and top. */
    public static final int EAVES=2,BELL=3,CAP=4,FOOT=5,BAR=6,TOP=7;
    /** What a cell of the church is. */
    enum Part{BRICK,ARCH,LOUVER,OPEN,TILE,EAVE,BELL,POST,BAR,ARM,GLOW,MOON,GLASS}
    /** A cell, at its offset from the tower's axis: what it is, a facing (Minecraft's 2D order: south, west, north, east) and whether it is the corner of a ring. A louver faces out of the tower, its boards against the inner side of the arch. */
    interface Put{void at(int x,int y,int z,Part part,int facing,boolean corner);}
    private DrownedSteeple(){}

    /** The tower about its axis, from its belfry's lowest row (0) up to the cross; {@code foot} (zero or below) is its shaft's lowest row. */
    static void tower(Put p,int foot){
        for(int y=foot;y<=CAP;y++)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            int ax=Math.abs(x),az=Math.abs(z),r=Math.max(ax,az);boolean corner=ax==az&&r>0;
            if(y<0)p.at(x,y,z,r==2?Part.BRICK:Part.OPEN,0,false);
            else if(y<EAVES){
                // Corner piers; between them on each face an arch three wide, pointed by the stairs at its head, louvered below it.
                if(r<2)p.at(x,y,z,y==0&&r==0?Part.GLOW:Part.OPEN,0,false);
                else if(corner)p.at(x,y,z,Part.BRICK,0,false);
                else if(y==0)p.at(x,y,z,Part.LOUVER,ax==2?(x<0?1:3):(z<0?2:0),false);
                else{int along=ax==2?z:x;p.at(x,y,z,along!=0?Part.ARCH:Part.OPEN,ax==2?(z<0?2:0):(x<0?1:3),false);}
            }
            else if(y==EAVES)p.at(x,y,z,r==2?Part.EAVE:r==1?Part.TILE:Part.OPEN,inward(x,z),corner);
            else if(r<2)p.at(x,y,z,y==BELL?(r==0?Part.BELL:corner?Part.TILE:Part.OPEN):r==0?Part.TILE:Part.EAVE,inward(x,z),corner);
        }
        p.at(0,FOOT,0,Part.POST,0,false);p.at(0,BAR,0,Part.BAR,0,false);p.at(0,TOP,0,Part.POST,0,false);
        p.at(-1,BAR,0,Part.ARM,3,false);p.at(1,BAR,0,Part.ARM,1,false);p.at(0,BAR,1,Part.MOON,0,false);
    }
    /** The nave's roof, south of the tower for {@code length} rows: eaves on the lake bed (row 0), the ridge on row 1, a window in the gable lit from inside. */
    static void nave(Put p,int length){
        for(int k=1;k<=length;k++){int z=2+k;boolean gable=k==length;
            for(int x=-2;x<=2;x++){int ax=Math.abs(x);
                p.at(x,0,z,ax==2?Part.EAVE:gable?(x==0?Part.GLASS:Part.BRICK):k==length-1&&x==0?Part.GLOW:Part.OPEN,inward(x,0),false);
                if(ax<2)p.at(x,1,z,ax==1?Part.EAVE:gable?Part.GLASS:Part.TILE,inward(x,0),false);
            }
        }
    }
    /** A roof ring's stair faces the axis, its high side inward; a corner, an outer corner, faces it on both sides. */
    private static int inward(int x,int z){
        if(x!=0&&z!=0)return x<0?(z<0?0:3):(z<0?1:2);
        return z<0?0:z>0?2:x<0?3:1;
    }

    /** Builds the tower with its belfry's lowest row at {@code at}, the axis through it; cells at or under {@code water} are wet. */
    public static void build(BlockPos at,int foot,int water,BiConsumer<BlockPos,BlockState> set){
        tower((x,y,z,part,facing,corner)->set.accept(at.offset(x,y,z),state(part,facing,corner,at.getY()+y<=water)),foot);
    }
    /** Builds the nave's roof south of a tower whose axis passes through {@code at}, its eaves on {@code at}'s row. */
    public static void nave(BlockPos at,int length,int water,BiConsumer<BlockPos,BlockState> set){
        nave((x,y,z,part,facing,corner)->set.accept(at.offset(x,y,z),state(part,facing,corner,at.getY()+y<=water)),length);
    }
    /**
     * For the tests: the cells of the steeple at {@code at}, from its belfry to its cross, that are not what they were built as (a
     * louver must also stand open); "" when it stands whole. Its cross must also be clear of the water.
     */
    public static String missing(BlockGetter level,BlockPos at,int water){
        var out=new StringBuilder();
        tower((x,y,z,part,facing,corner)->{BlockPos p=at.offset(x,y,z);BlockState s=level.getBlockState(p);
            if(!s.is(state(part,facing,corner,p.getY()<=water).getBlock())||part==Part.LOUVER&&!s.getValue(TrapDoorBlock.OPEN))out.append(part).append(" at ").append(x).append(',').append(y).append(',').append(z).append(" is ").append(s).append("; ");},0);
        if(at.getY()+FOOT<=water||!level.getFluidState(at.above(FOOT)).isEmpty())out.append("the cross is in the water; ");
        return out.toString();
    }
    static BlockState state(Part part,int facing,boolean corner,boolean wet){
        Direction to=Direction.from2DDataValue(facing);
        return switch(part){
            case BRICK->Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            case TILE->Blocks.DEEPSLATE_TILES.defaultBlockState();
            case OPEN->(wet?Blocks.WATER:Blocks.AIR).defaultBlockState();
            case LOUVER->Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,to).setValue(TrapDoorBlock.OPEN,true).setValue(TrapDoorBlock.HALF,Half.TOP).setValue(TrapDoorBlock.WATERLOGGED,wet);
            case ARCH->Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,to).setValue(StairBlock.HALF,Half.TOP).setValue(StairBlock.WATERLOGGED,wet);
            case EAVE->Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,to).setValue(StairBlock.SHAPE,corner?StairsShape.OUTER_LEFT:StairsShape.STRAIGHT).setValue(StairBlock.WATERLOGGED,wet);
            case BELL->Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT,BellAttachType.CEILING).setValue(BellBlock.FACING,Direction.NORTH);
            case POST->wall(null);
            case BAR->wall(null).setValue(WallBlock.EAST_WALL,WallSide.LOW).setValue(WallBlock.WEST_WALL,WallSide.LOW);
            case ARM->wall(to);
            case GLOW->Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,7).setValue(LightBlock.WATERLOGGED,wet);
            case MOON->Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,6).setValue(LightBlock.WATERLOGGED,wet);
            case GLASS->Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        };
    }
    /** A pale stone wall post of the cross, joined toward {@code joined} when it is an arm. */
    private static BlockState wall(Direction joined){
        var state=Blocks.DIORITE_WALL.defaultBlockState().setValue(WallBlock.UP,true);
        if(joined==null)return state;
        return state.setValue(switch(joined){case NORTH->WallBlock.NORTH_WALL;case SOUTH->WallBlock.SOUTH_WALL;case EAST->WallBlock.EAST_WALL;default->WallBlock.WEST_WALL;},WallSide.LOW);
    }
}
