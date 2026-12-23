package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): an archery target, a straw butt on its stand, two blocks high, looking the way of {@link #FACING}. Its
 * face is a block across, painted in the five colors, with its middle where the two halves meet; a slate over it takes the score. Using it lends
 * one of the range's bows ({@link ArcheryRanges}). Anyone's own arrow in it is told its color.
 */
public final class ArcheryTargetBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<ArcheryTargetBlock> CODEC=simpleCodec(ArcheryTargetBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** How far the face stands from the front of its cell, and how high its middle is, in pixels. */
    static final double FRONT=5,MIDDLE=16;
    public ArcheryTargetBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(HALF,DoubleBlockHalf.LOWER));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,HALF);}
    public static boolean is(BlockState s){return s.is(CampGamesRegistry.TARGET.get());}
    static boolean lower(BlockState s){return s.getValue(HALF)==DoubleBlockHalf.LOWER;}
    /** The half that keeps the target's game. */
    public static BlockPos foot(BlockState s,BlockPos pos){return lower(s)?pos:pos.below();}
    /** The middle of the face. */
    public static Vec3 middle(BlockPos foot,Direction facing){double out=.5-FRONT/16;return new Vec3(foot.getX()+.5+facing.getStepX()*out,foot.getY()+MIDDLE/16,foot.getZ()+.5+facing.getStepZ()*out);}
    /** Where on the face a place is, in pixels from its middle: to the right as the archer sees it, and up. */
    public static double[] onFace(BlockPos foot,Direction facing,Vec3 at){
        var d=at.subtract(middle(foot,facing));var right=facing.getCounterClockWise();return new double[]{(d.x*right.getStepX()+d.z*right.getStepZ())*16,d.y*16};
    }
    /** How far in front of the face someone stands. */
    static double before(BlockPos foot,Direction facing,Vec3 at){var d=at.subtract(middle(foot,facing));return d.x*facing.getStepX()+d.z*facing.getStepZ();}
    public static BlockState half(Direction facing,DoubleBlockHalf half){return CampGamesRegistry.TARGET.get().defaultBlockState().setValue(FACING,facing).setValue(HALF,half);}
    /** Sets a target up, for the builders: through {@link BuildBlocks}, so that a recorded plan holds it. */
    public static void place(ServerLevel l,BlockPos foot,Direction facing){
        BuildBlocks.set(l,foot,half(facing,DoubleBlockHalf.LOWER),18);BuildBlocks.set(l,foot.above(),half(facing,DoubleBlockHalf.UPPER),18);
    }

    private static final VoxelShape[] LOW=new VoxelShape[4],HIGH=new VoxelShape[4];
    static{
        for(var f:Direction.Plane.HORIZONTAL){
            LOW[f.get2DDataValue()]=Shapes.or(box(f,0,7,5,16,16,10),box(f,2,0,6,4,7,9),box(f,12,0,6,14,7,9),box(f,7,0,10,9,16,14));
            HIGH[f.get2DDataValue()]=Shapes.or(box(f,0,0,5,16,9,10),box(f,1,9,6,15,16,8));
        }
    }
    /** Drawn looking north. */
    private static VoxelShape box(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){
        return switch(f){
            case EAST->Block.box(16-z1,y0,x0,16-z0,y1,x1);
            case SOUTH->Block.box(16-x1,y0,16-z1,16-x0,y1,16-z0);
            case WEST->Block.box(z0,y0,16-x1,z1,y1,16-x0);
            default->Block.box(x0,y0,z0,x1,y1,z1);
        };
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return (lower(s)?LOW:HIGH)[s.getValue(FACING).get2DDataValue()];}

    @Override public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx){
        var at=ctx.getClickedPos();var l=ctx.getLevel();
        if(at.getY()>=l.getMaxBuildHeight()-1||!l.getBlockState(at.above()).canBeReplaced(ctx))return null;
        return defaultBlockState().setValue(FACING,ctx.getHorizontalDirection().getOpposite());
    }
    @Override public void setPlacedBy(Level l,BlockPos pos,BlockState s,@Nullable LivingEntity placer,ItemStack stack){l.setBlock(pos.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),3);}
    @Override protected BlockState updateShape(BlockState s,Direction dir,BlockState other,LevelAccessor l,BlockPos pos,BlockPos otherPos){
        if(dir!=(lower(s)?Direction.UP:Direction.DOWN))return s;
        return other.is(this)&&other.getValue(HALF)!=s.getValue(HALF)&&other.getValue(FACING)==s.getValue(FACING)?s:Blocks.AIR.defaultBlockState();
    }
    @Override public BlockState playerWillDestroy(Level l,BlockPos pos,BlockState s,Player p){
        // Broken by a player in creative, the half that drops goes first, without dropping anything, as a door's does.
        if(!l.isClientSide&&p.isCreative()&&!lower(s)){
            var at=pos.below();var foot=l.getBlockState(at);if(foot.is(this)&&lower(foot)){l.setBlock(at,Blocks.AIR.defaultBlockState(),35);l.levelEvent(p,2001,at,Block.getId(foot));}
        }
        return super.playerWillDestroy(l,pos,s,p);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player player,BlockHitResult hit){
        if(l.isClientSide)return InteractionResult.SUCCESS;
        if(player instanceof ServerPlayer p)ArcheryRanges.use(p,foot(s,pos));
        return InteractionResult.CONSUME;
    }
    /** Somebody's own arrow in the face: they are told its color, whether or not anyone is keeping score. */
    @Override protected void onProjectileHit(Level l,BlockState s,BlockHitResult hit,Projectile arrow){
        if(l.isClientSide||arrow instanceof RangeArrow||!(arrow instanceof AbstractArrow)||!(arrow.getOwner() instanceof ServerPlayer p)||hit.getDirection()!=s.getValue(FACING))return;
        var at=onFace(foot(s,hit.getBlockPos()),s.getValue(FACING),hit.getLocation());var ring=ArcheryGame.ring(at[0],at[1]);
        if(ring!=ArcheryGame.Ring.MISS)PairGame.cue(p,ring.line());
    }
    @Override protected boolean isPathfindable(BlockState s,net.minecraft.world.level.pathfinder.PathComputationType t){return false;}
    @Override public @Nullable BlockEntity newBlockEntity(BlockPos pos,BlockState s){return lower(s)?new ArcheryTargetBlockEntity(pos,s):null;}
}
