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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): a table tennis table, three blocks long and two wide. {@link #FACING} runs from the near end to the far
 * one and {@link #PART} counts the cells: along it first, then the row to its right. Part 0 keeps the table's block entity and is where its
 * game is kept ({@link TableTennisTables}). Using the table takes the paddle at the end one stands at.
 *
 * <p>An ordinary block: it breaks by hand, whole, and drops once. Inside the House, the House's own rule keeps it where it stands.
 */
public final class TableTennisBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<TableTennisBlock> CODEC=simpleCodec(TableTennisBlock::new);
    public static final int LONG=3,WIDE=2;
    public static final IntegerProperty PART=IntegerProperty.create("part",0,LONG*WIDE-1);
    public TableTennisBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(PART,0));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,PART);}
    public static boolean is(BlockState s){return s.is(CampGamesRegistry.TABLE.get());}
    static int along(int part){return part%LONG;}
    static int across(int part){return part/LONG;}
    /** The cell of a part, counted from part 0. */
    static BlockPos cell(BlockPos anchor,Direction facing,int part){return anchor.relative(facing,along(part)).relative(facing.getClockWise(),across(part));}
    /** Part 0 of the table a cell belongs to. */
    public static BlockPos anchor(BlockState s,BlockPos pos){var f=s.getValue(FACING);int part=s.getValue(PART);return pos.relative(f,-along(part)).relative(f.getClockWise(),-across(part));}
    /** The middle of the table, on the floor. */
    public static Vec3 middle(BlockPos anchor,Direction facing){
        var r=facing.getClockWise();return new Vec3(anchor.getX()+.5+facing.getStepX()+r.getStepX()*.5,anchor.getY(),anchor.getZ()+.5+facing.getStepZ()+r.getStepZ()*.5);
    }
    /** From the table's own measure ({@link TableTennis}) to the world's, and back. */
    public static Vec3 toWorld(BlockPos anchor,Direction facing,double x,double y,double z){
        var r=facing.getClockWise();return middle(anchor,facing).add(facing.getStepX()*x+r.getStepX()*z,y,facing.getStepZ()*x+r.getStepZ()*z);
    }
    public static Vec3 toTable(BlockPos anchor,Direction facing,Vec3 p){
        var r=facing.getClockWise();var d=p.subtract(middle(anchor,facing));return new Vec3(d.x*facing.getStepX()+d.z*facing.getStepZ(),d.y,d.x*r.getStepX()+d.z*r.getStepZ());
    }
    static BlockState part(Direction facing,int part){return CampGamesRegistry.TABLE.get().defaultBlockState().setValue(FACING,facing).setValue(PART,part);}
    /** Lays a whole table, for the builders: through {@link BuildBlocks}, so that a recorded plan holds it. */
    public static void place(ServerLevel l,BlockPos anchor,Direction facing){for(int i=0;i<LONG*WIDE;i++)BuildBlocks.set(l,cell(anchor,facing,i),part(facing,i),18);}

    private static final VoxelShape[][] SHAPES=new VoxelShape[4][LONG*WIDE],SOLID=new VoxelShape[4][LONG*WIDE];
    static{
        for(var f:Direction.Plane.HORIZONTAL)for(int part=0;part<LONG*WIDE;part++){
            // Drawn facing east: the table runs along x, its right side toward positive z.
            int a=along(part),c=across(part);double x0=a==0?1:0,x1=a==2?15:16,z0=c==0?2:0,z1=c==1?14:16;
            var top=box(f,x0,11,z0,x1,12.5,z1);
            double lx=a==0?3:11,lz=c==0?3.5:10.5;
            var legs=a==1?Shapes.empty():box(f,lx,0,lz,lx+2,11,lz+2);
            var net=a==1?box(f,7.5,12.5,c==0?1:0,8.5,15.5,c==1?15:16):Shapes.empty();
            SOLID[f.get2DDataValue()][part]=Shapes.or(top,legs);
            SHAPES[f.get2DDataValue()][part]=Shapes.or(top,legs,net);
        }
    }
    private static VoxelShape box(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){
        return switch(f){
            case SOUTH->Block.box(16-z1,y0,x0,16-z0,y1,x1);
            case WEST->Block.box(16-x1,y0,16-z1,16-x0,y1,16-z0);
            case NORTH->Block.box(z0,y0,16-x1,z1,y1,16-x0);
            default->Block.box(x0,y0,z0,x1,y1,z1);
        };
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES[s.getValue(FACING).get2DDataValue()][s.getValue(PART)];}
    /** The net stops nobody; the top and its legs do. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SOLID[s.getValue(FACING).get2DDataValue()][s.getValue(PART)];}

    /** The cell clicked is the near end's: the table runs away from whoever sets it down, and to the right of there or, with no room, to the left. */
    @Override public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx){
        var dir=ctx.getHorizontalDirection();var at=ctx.getClickedPos();
        for(int part:new int[]{0,LONG})if(room(ctx,at.relative(dir.getClockWise(),-across(part)),dir))return defaultBlockState().setValue(FACING,dir).setValue(PART,part);
        return null;
    }
    private static boolean room(BlockPlaceContext ctx,BlockPos anchor,Direction dir){
        for(int i=0;i<LONG*WIDE;i++){var c=cell(anchor,dir,i);if(!ctx.getLevel().getBlockState(c).canBeReplaced(ctx)||!ctx.getLevel().getWorldBorder().isWithinBounds(c)||ctx.getLevel().isOutsideBuildHeight(c))return false;}
        return true;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,@Nullable LivingEntity placer,ItemStack stack){
        if(level.isClientSide)return;var anchor=anchor(state,pos);var f=state.getValue(FACING);
        for(int i=0;i<LONG*WIDE;i++)if(i!=state.getValue(PART))level.setBlock(cell(anchor,f,i),state.setValue(PART,i),18);
        for(int i=0;i<LONG*WIDE;i++)level.blockUpdated(cell(anchor,f,i),this);
    }
    /** A cell that has lost one of its neighbors in the table goes too. */
    @Override protected BlockState updateShape(BlockState state,Direction dir,BlockState other,LevelAccessor level,BlockPos pos,BlockPos otherPos){
        var f=state.getValue(FACING);int part=state.getValue(PART),a=along(part),c=across(part);
        if(dir==f)a++;else if(dir==f.getOpposite())a--;else if(dir==f.getClockWise())c++;else if(dir==f.getCounterClockWise())c--;else return state;
        if(a<0||a>=LONG||c<0||c>=WIDE)return state;
        return other.is(this)&&other.getValue(FACING)==f&&other.getValue(PART)==a+LONG*c?state:Blocks.AIR.defaultBlockState();
    }
    @Override public BlockState playerWillDestroy(Level level,BlockPos pos,BlockState state,Player player){
        // Broken by a player in creative, the part that drops goes first, without dropping anything, as a bed's does.
        if(!level.isClientSide&&player.isCreative()&&state.getValue(PART)!=0){
            var at=anchor(state,pos);var s=level.getBlockState(at);
            if(s.is(this)&&s.getValue(PART)==0){level.setBlock(at,Blocks.AIR.defaultBlockState(),35);level.levelEvent(player,2001,at,Block.getId(s));}
        }
        return super.playerWillDestroy(level,pos,state,player);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(level.isClientSide)return InteractionResult.SUCCESS;
        if(player instanceof ServerPlayer p)TableTennisTables.use(p,anchor(state,pos));
        return InteractionResult.CONSUME;
    }
    @Override protected boolean isPathfindable(BlockState s,net.minecraft.world.level.pathfinder.PathComputationType t){return false;}
    @Override public @Nullable BlockEntity newBlockEntity(BlockPos pos,BlockState state){return state.getValue(PART)==0?new TableTennisBlockEntity(pos,state):null;}
}
