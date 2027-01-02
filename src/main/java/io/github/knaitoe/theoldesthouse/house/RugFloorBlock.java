package io.github.knaitoe.theoldesthouse.house;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
/** A continuous thin rug over its floor, including the floor beneath furniture legs. */
public final class RugFloorBlock extends Block {
    public static final MapCodec<RugFloorBlock> CODEC=simpleCodec(RugFloorBlock::new);
    /**
     * STUDIO is the slate one again, let into Usher's black boards: they are the ceiling of the vault below (0.4.845). The last two carry the
     * rug of the manor's study on under what stands on it, in either of its colorings (0.4.850).
     */
    public enum Tone implements StringRepresentable{GRAY,BROWN,RED,SLATE,STUDIO,STUDY_AUTHORED,STUDY_SHIFTED;public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}}
    public enum Rim implements StringRepresentable{CENTER,NORTH,SOUTH,EAST,WEST,NORTH_EAST,NORTH_WEST,SOUTH_EAST,SOUTH_WEST;public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        /** The piece at x,z of a rug that covers x0,z0 to x1,z1. */
        public static Rim at(int x,int z,int x0,int z0,int x1,int z1){
            String ns=z==z0?"north":z==z1?"south":"",ew=x==x0?"west":x==x1?"east":"";
            return ns.isEmpty()?(ew.isEmpty()?CENTER:valueOf(ew.toUpperCase(java.util.Locale.ROOT))):valueOf((ns+(ew.isEmpty()?"":"_"+ew)).toUpperCase(java.util.Locale.ROOT));
        }
        /** The same piece of the rug once the whole rug is turned. */
        public Rim turned(Rotation by){
            var at=BlockPos.ZERO;for(var side:Direction.Plane.HORIZONTAL)if(java.util.List.of(name().split("_")).contains(side.name()))at=at.relative(by.rotate(side));
            return at(at.getX(),at.getZ(),-1,-1,1,1);
        }
    }
    public static final EnumProperty<Tone> TONE=EnumProperty.create("tone",Tone.class);public static final EnumProperty<Rim> RIM=EnumProperty.create("rim",Rim.class);
    public RugFloorBlock(BlockBehaviour.Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(TONE,Tone.GRAY).setValue(RIM,Rim.CENTER).setValue(LaidBlock.LAID,Direction.NORTH));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(TONE,RIM,LaidBlock.LAID);}
    /** 0.4.855: RIM stays the sides its border runs along, and the rug keeps the way it was laid: its ends are woven otherwise than its sides. */
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(RIM,s.getValue(RIM).turned(r)).setValue(LaidBlock.LAID,r.rotate(s.getValue(LaidBlock.LAID)));}
    /** 0.4.841: one rug let into the floor at height y, from corner to corner, its border along its own edges. */
    public static void lay(java.util.function.BiConsumer<BlockPos,BlockState> set,int x0,int y,int z0,int x1,int z1,Tone tone){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)set.accept(new BlockPos(x,y,z),HouseBlocks.RUG_FLOOR.get().defaultBlockState().setValue(TONE,tone).setValue(RIM,Rim.at(x,z,x0,z0,x1,z1)));
    }
    public static void patch(ServerLevel level,BlockPos b,int x0,int x1,int z0,int z1,Block edge,Block centre){
        Tone tone=centre==Blocks.RED_CARPET?Tone.RED:edge==Blocks.BLACK_CARPET?Tone.SLATE:edge==Blocks.BROWN_CARPET?Tone.BROWN:Tone.GRAY;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
            var floor=b.offset(x,-1,z);var old=level.getBlockState(floor);if(level.getBlockEntity(floor)!=null)continue;
            if(!old.is(BlockTags.PLANKS)&&!old.is(Blocks.SMOOTH_STONE)&&!old.is(Blocks.STONE)&&!old.is(Blocks.STONE_BRICKS)&&!old.is(HouseBlocks.RUG_FLOOR.get()))continue;
            Rim rim=Rim.at(x,z,x0,z0,x1,z1);
            level.setBlock(floor,HouseBlocks.RUG_FLOOR.get().defaultBlockState().setValue(TONE,tone).setValue(RIM,rim),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            var at=floor.above();if(level.getBlockState(at).is(edge)||level.getBlockState(at).is(centre))level.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
