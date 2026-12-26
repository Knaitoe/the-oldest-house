package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.839: the Stanley's laundry (docs/UNFINISHED_CORNERS_0_4_839.md), drawn by tools/draw_hotel_laundry.py: the ironer, three cells from the left of whoever stands
 * before it, the double tub, the carts, and what hangs on the line across the room, which gives way to whoever walks through it. A line runs across the way it faces.
 */
public final class HotelLaundryBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HotelLaundryBlock> CODEC=simpleCodec(HotelLaundryBlock::new);
    public enum Kind implements StringRepresentable {
        IRONER_L,IRONER_M,IRONER_R,TUB_L,TUB_R,CART,CART_EMPTY,LINE,SHEET,SHEET_LOW,TOWEL;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
        boolean hung(){return ordinal()>=LINE.ordinal();}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public HotelLaundryBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.IRONER_L).setValue(FACING,Direction.NORTH));}
    public static BlockState of(Kind kind,Direction facing){return HotelRegistry.LAUNDRY.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case IRONER_L->PolaroidBlock.box(f,0,0,2.5,15,14,14);
            case IRONER_M->PolaroidBlock.box(f,0,0,0,16,14,14);
            case IRONER_R->PolaroidBlock.box(f,1,0,2.5,16,14,14);
            case TUB_L->PolaroidBlock.box(f,0,0,2,15,16,16);
            case TUB_R->PolaroidBlock.box(f,1,0,2,16,16,16);
            case CART,CART_EMPTY->Block.box(.5,0,.5,15.5,14,15.5);
            case LINE->PolaroidBlock.box(f,0,13,7,16,16,9);
            case SHEET->PolaroidBlock.box(f,0,0,7,16,16,9);
            case SHEET_LOW->PolaroidBlock.box(f,0,3,7,16,16,9);
            case TOWEL->PolaroidBlock.box(f,3,0,7,13,16,9);
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return s.getValue(KIND).hung()?Shapes.empty():getShape(s,l,p,c);}
}
