package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** Small native porcelain fixtures and a glazed awning sash. */
public final class TrailerFixtureBlock extends Block {
    public enum Kind { TOILET,SINK,WINDOW,COOLER,WHEEL }
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN=BlockStateProperties.OPEN,FILLED=BooleanProperty.create("filled");
    private final Kind kind;
    public TrailerFixtureBlock(Kind kind,BlockBehaviour.Properties properties){
        super(properties);this.kind=kind;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(OPEN,false).setValue(FILLED,false));
    }
    @Override protected MapCodec<? extends Block> codec(){return simpleCodec(p->new TrailerFixtureBlock(kind,p));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,OPEN,FILLED);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private static final double[][] BASIN={{3,8,3,13,12,13},{2,9,4,14,12,13},{2,9,13,14,13,15},{2,9,15,14,14,15.5},{7,13,13,9,15,15},{7,14,9,9,15,13},{7,13,9,9,14,10},{3,13,13,5,14,15},{11,13,13,13,14,15},{7,3,7,9,8,9},{7,3,9,9,5,11},{7,3,11,9,7,13},{7,5,13,9,7,15.5}},
        BOWL={{5,0,5,11,1,14},{6,1,6,10,4,13},{5,4,4,11,6,13},{4,6,3,12,8,12},{5,6,10,11,8,14},{4,8,2,12,9,3},{3,8,3,13,9,12},{4,8,12,12,15,15},{3,15,11,13,16,15},{8,13,11,11,14,12}};
    private VoxelShape shapeBuilt0767(BlockState s){
        if(kind==Kind.COOLER)return box(1,0,1,15,14,15);
        if(kind==Kind.WHEEL)return s.getValue(FACING).getAxis()==Direction.Axis.X?Shapes.or(box(5,0,4,11,16,12),box(5,4,0,11,12,16)):Shapes.or(box(4,0,5,12,16,11),box(0,4,5,16,12,11));
        if(kind==Kind.WINDOW){
            if(s.getValue(OPEN))return s.getValue(FACING).getAxis()==Direction.Axis.X?
                Shapes.or(box(7,0,0,9,16,1),box(7,0,15,9,16,16),box(7,0,1,9,2,15),box(7,15,1,9,16,15)):
                Shapes.or(box(0,0,7,1,16,9),box(15,0,7,16,16,9),box(1,0,7,15,2,9),box(1,15,7,15,16,9));
            return s.getValue(FACING).getAxis()==Direction.Axis.X?box(7,0,0,9,16,16):box(0,0,7,16,16,9);
        }
        // 0.4.843: the basin on its bracket with its trap under it, and the bowl with its seat, its tank and its lid.
        VoxelShape out=Shapes.empty();for(var b:kind==Kind.TOILET?BOWL:BASIN)out=Shapes.or(out,MarshBlock.turned(s.getValue(FACING),b[0],b[1],b[2],b[3],b[4],b[5]));return out.optimize();
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        if(kind==Kind.WINDOW&&s.getValue(OPEN))return Shapes.empty();return getShape(s,l,at,c);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos at,Player p,BlockHitResult hit){
        if(kind==Kind.WHEEL)return InteractionResult.PASS;
        if(kind==Kind.COOLER)return InteractionResult.sidedSuccess(l.isClientSide);
        if(!l.isClientSide){
            if(kind==Kind.WINDOW)l.setBlock(at,s.cycle(OPEN),Block.UPDATE_ALL);
            else if(kind==Kind.SINK)l.setBlock(at,s.cycle(FILLED),Block.UPDATE_ALL);
            l.playSound(null,at,kind==Kind.WINDOW?SoundEvents.WOODEN_TRAPDOOR_CLOSE:SoundEvents.BUCKET_EMPTY,SoundSource.BLOCKS,.45F,kind==Kind.TOILET?.75F:1F);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
