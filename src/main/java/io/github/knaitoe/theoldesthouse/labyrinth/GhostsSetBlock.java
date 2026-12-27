package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Domestic furniture and production equipment, with physical space beneath the dinner table. */
public final class GhostsSetBlock extends Block {
    public static final MapCodec<GhostsSetBlock> CODEC = simpleCodec(GhostsSetBlock::new);
    public enum Kind implements StringRepresentable {
        WALLPAPER, FLOOR, CEILING, TILE, PANEL, TABLE, CHAIR, COUNTER, SINK, COOKER,
        PLATE, HAT, BOOKS, JUG, BOLTS, CAMERA, CASE, MONITOR, DRAWING, LAMP, BED_HEAD, BED_FOOT,
        PLAIN_PLATE, PLAYHOUSE, TORN_CARD, DRAWER, DRAWER_RIG, PLASTER,
        MEAL_STEW, MEAL_SANDWICH, MEAL_SOUP, MEAL_ROAST, MEAL_POTATOES, LAMP_OFF, RUG, STAIR, RAIL, TABLE_LEG, STAIR_RAIL, STAIR_RAIL_TOP, MEAL_SPAGHETTI, MEAL_SPAGHETTI_PLAIN, WRITING_DESK,
        BANK_SLIPS, LAPTOP_CLOSED, LAPTOP_STUDY, BASEMENT_EFFIGY, STORED_CROSS,
        // 0.4.325: the sisters' plan (Merry's pad, the canisters left open), the shrine's jar and the empty jar Merry brings back down.
        PLAN_PAD, CANISTERS, CANISTERS_OPEN, BASEMENT_EFFIGY_JAR, EMPTY_JAR,
        // 0.4.326 (owner: "give different text and textures to the piles of books"): each pile in the house is its own.
        BOOKS_PICTURE, BOOKS_LIBRARY, BOOKS_PAPERBACK, BOOKS_COOK;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
        public boolean cube() { return ordinal() <= PANEL.ordinal(); }
    }
    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public GhostsSetBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(KIND, Kind.WALLPAPER).setValue(FACING, Direction.NORTH));
    }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(KIND, FACING); }
    public static BlockState of(Kind k, Direction f) { return LiteraryRegistry.GHOST_SET.get().defaultBlockState().setValue(KIND,k).setValue(FACING,f); }
    /** What a hand meets, looking north, by the pieces tools/draw_ghosts_set.py draws. */
    private static VoxelShape north(Kind k) {
        return switch(k) {
            case STAIR -> Shapes.or(Block.box(0,0,0,16,8,16),Block.box(0,8,0,16,16,8));
            case RAIL -> Shapes.or(Block.box(6,0,1,10,16,3),Block.box(6,0,13,10,16,15),Block.box(5,14,0,11,16,16));
            case STAIR_RAIL,STAIR_RAIL_TOP -> stairRail(k==Kind.STAIR_RAIL_TOP);
            case WRITING_DESK -> Shapes.or(Block.box(0,13,1,16,15,15),Block.box(1,0,2,3,13,4),Block.box(13,0,2,15,13,4),Block.box(1,0,12,3,13,14),Block.box(13,0,12,15,13,14));
            case TABLE -> Block.box(0,15,0,16,16,16);
            case TABLE_LEG -> Shapes.or(Block.box(0,15,0,16,16,16),Block.box(1,14,1,5,15,5),Block.box(1,0,1,3,14,3));
            case CHAIR -> Shapes.or(Block.box(2,0,2,4,8,4),Block.box(12,0,2,14,8,4),Block.box(2,0,12,4,22,14),Block.box(12,0,12,14,22,14),Block.box(2,8,2,14,9,12),Block.box(3,9,3,13,10,12),Block.box(4,8,12,12,9,13),Block.box(4,17,12,12,21,13),Block.box(4,12,12,12,14,13),Block.box(4,4,2.5,12,5,3.5),Block.box(2.5,3,4,3.5,4,12),Block.box(12.5,3,4,13.5,4,12));
            case BOLTS -> Shapes.or(Block.box(0,15,0,16,16,16),Block.box(1,14,1,5,15,5),Block.box(1,0,1,3,14,3),Block.box(4,14,6,12,15,11),Block.box(4,11,6,12,14,7),Block.box(4,10,6,6,11,7),Block.box(7,9,6,8,11,7),Block.box(10,10,6,12,11,7),Block.box(5,13,8,7,14,10),Block.box(9,13,8,11,14,10),Block.box(5.5,10,8.5,6.5,13,9.5),Block.box(9.5,11,8.5,10.5,13,9.5));
            case COUNTER -> Shapes.or(Block.box(0,0,2,16,2,16),Block.box(0,2,1,16,14,16),Block.box(0,14,0,16,16,16),Block.box(6,11,0,10,12,1),Block.box(6,7,.5,7,8,1),Block.box(9,7,.5,10,8,1));
            case SINK -> Shapes.or(Block.box(0,0,2,16,2,16),Block.box(0,2,1,16,10,16),Block.box(0,10,1,16,14,3),Block.box(0,14,0,16,16,3),Block.box(0,10,12,16,16,16),Block.box(0,10,3,3,16,12),Block.box(13,10,3,16,16,12),Block.box(5,16,13,11,17,15),Block.box(7,17,13.5,8,22,14.5),Block.box(7,22,8.5,8,23,14.5),Block.box(7,21,8.5,8,22,9.5),Block.box(5,17,13.5,6,18,14.5),Block.box(10,17,13.5,11,18,14.5),Block.box(6,7,.5,7,8,1),Block.box(9,7,.5,10,8,1));
            case COOKER -> Shapes.or(Block.box(1,0,2,15,1,15),Block.box(0,1,1,16,14,16),Block.box(0,14,0,16,15,16),Block.box(2,15,2,7,16,7),Block.box(9,15,2,14,16,7),Block.box(2,15,9,7,16,14),Block.box(9,15,9,14,16,14),Block.box(2,11,0,3,12,1),Block.box(4,11,0,5,12,1),Block.box(11,11,0,12,12,1),Block.box(13,11,0,14,12,1),Block.box(3,9,0,13,10,1));
            case PLATE,PLAIN_PLATE -> Block.box(3,0,3,13,1,13);
            case MEAL_STEW -> Shapes.or(Block.box(5,0,5,11,.5,11),Block.box(3,.5,3,13,2,13));
            case MEAL_SOUP -> Shapes.or(Block.box(5,0,5,11,.5,11),Block.box(3,.5,3,13,2,13),Block.box(8,2,3,9,2.4,8));
            case MEAL_SANDWICH -> Shapes.or(Block.box(3,0,3,13,1,13),Block.box(4.5,.5,4.5,7.5,3.5,11.5),Block.box(8.5,.5,4.5,11.5,3.5,11.5));
            case MEAL_ROAST -> Shapes.or(Block.box(3,0,3,13,1,13),Block.box(4,.5,5,9,1.9,9),Block.box(9,.5,4,12,2.4,10),Block.box(5,.5,9,8,1.6,12),Block.box(8,.5,10,10,1.4,12));
            case MEAL_POTATOES -> Shapes.or(Block.box(3,0,3,13,1,13),Block.box(4,.5,4,8,2.4,10),Block.box(5,2.2,6,7,3.3,8),Block.box(9,.5,5,12,1.5,11),Block.box(9,1.5,6,11,2.1,8));
            case MEAL_SPAGHETTI,MEAL_SPAGHETTI_PLAIN -> Shapes.or(Block.box(3,0,3,13,1,13),Block.box(5,.5,5,11,1.5,11),Block.box(6,1.5,6,10,2.2,10));
            case HAT -> Shapes.or(Block.box(4,0,1,12,1,12),Block.box(5,1,3,11,5,10),Block.box(4.5,1,5,5,3,7));
            case BOOKS -> Shapes.or(Block.box(3,0,4,13,1.5,12),Block.box(3.2,1.5,3.7,12.8,3,12.3));
            case BOOKS_PICTURE -> Block.box(1,0,1,15,3,15);
            case BOOKS_LIBRARY, BOOKS_COOK -> Block.box(2,0,1,14,6,15);
            case BOOKS_PAPERBACK -> Block.box(3,0,3,12,5,14);
            case BANK_SLIPS -> Block.box(2,0,3,15,1,14);
            case LAPTOP_CLOSED -> Block.box(2,-1,4,14,1,14);
            case LAPTOP_STUDY -> Shapes.or(Block.box(2,-1,4,14,0,14),Block.box(2,0,12,14,9,16));
            case BASEMENT_EFFIGY, BASEMENT_EFFIGY_JAR, EMPTY_JAR -> Shapes.empty();
            case PLAN_PAD -> Block.box(4,0,5,11,1,13);
            case CANISTERS, CANISTERS_OPEN -> Block.box(2,0,5,14,9,12);
            case STORED_CROSS -> Shapes.or(Block.box(7,0,8,9,32,10),Block.box(-2,23,8,18,26,10));
            case JUG -> Shapes.or(Block.box(6,0,6,10,1,10),Block.box(5,1,5,11,6,11),Block.box(6,6,6,10,9,10),Block.box(5,7,7,6,9,9),Block.box(10,7,7.5,13,8,8.5),Block.box(12,3,7.5,13,7,8.5),Block.box(11,3,7.5,12,4,8.5));
            case DRAWING -> Block.box(2,2,15.5,14,14,16);
            case LAMP,LAMP_OFF -> Shapes.or(Block.box(6,15,6,10,16,10),Block.box(7.5,12,7.5,8.5,15,8.5),Block.box(6,11,6,10,12,10),Block.box(4,9,4,12,11,12),Block.box(3,6,3,13,9,13));
            case RUG -> Block.box(0,0,0,16,1,16);
            // The crew's camera (2 November): its tripod's spread and the body on top (tools/draw_ghosts_camera.py).
            case CAMERA -> Shapes.or(Block.box(3,0,3,13,16,13),Block.box(5,16,-2,11,24,15));
            case BED_HEAD -> Shapes.or(Block.box(0,0,0,2,14,2),Block.box(14,0,0,16,14,2),Block.box(2,4,0,14,13,1),Block.box(0,4,2,1,8,16),Block.box(15,4,2,16,8,16),Block.box(1,6,1,15,11,7),Block.box(2,11,1,14,13,5),Block.box(3,13,1.5,13,14,4.5),Block.box(0,8,6,16,12,16),Block.box(1,6,7,15,8,16));
            case BED_FOOT -> Shapes.or(Block.box(0,0,14,2,12,16),Block.box(14,0,14,16,12,16),Block.box(2,4,15,14,11,16),Block.box(0,4,0,1,8,14),Block.box(15,4,0,16,8,14),Block.box(1,6,0,15,8,15),Block.box(0,8,0,16,12,14),Block.box(2,8,14,14,12,15));
            case CASE -> Shapes.or(Block.box(1,0,2,15,12,15),Block.box(3,6,1,5,9,2),Block.box(11,6,1,13,9,2),Block.box(5,12,8,6,13,9),Block.box(10,12,8,11,13,9),Block.box(5,13,8,11,14,9));
            case MONITOR -> Shapes.or(Block.box(3,0,4,13,1,12),Block.box(2,1,3,14,10,13));
            case PLAYHOUSE -> Shapes.or(Block.box(2,0,2,3,9.5,14),Block.box(13,0,2,14,9.5,14),Block.box(2,0,1,6,9,2),Block.box(10,0,1,14,9,2),Block.box(6,7,1,10,9,2),Block.box(2,0,14,14,9,15),Block.box(3,9,1,13,10,2),Block.box(5,10,1,11,11,2),Block.box(7,11,1,9,12,2),Block.box(3,9,14,13,10,15),Block.box(5,10,14,11,11,15),Block.box(7,11,14,9,12,15),Block.box(.6,9,0,3,10.5,16),Block.box(3,10,0,5.5,11.5,16),Block.box(5.5,11,0,8,13,16),Block.box(8,11,0,10.5,13,16),Block.box(10.5,10,0,13,11.5,16),Block.box(13,9,0,15.4,10.5,16));
            case TORN_CARD -> Shapes.or(Block.box(0,0,0,12,1,10),Block.box(5,1,6,15.8,2,15.6),Block.box(9.8,0,2,14.8,2.8,6),Block.box(1,0,11.5,5,1,15.5));
            case DRAWER -> Shapes.or(Block.box(2,0,0,14,4,1),Block.box(3,0,1,4,4,13),Block.box(12,0,1,13,4,13),Block.box(4,0,12,12,4,13),Block.box(4,0,1,12,1,12),Block.box(6.5,1.5,-1,9.5,2.5,0));
            case DRAWER_RIG -> Shapes.or(Block.box(4,1,2,12,2,8),Block.box(5,2,2,7,4,6),Block.box(9,2,2,11,4,6),Block.box(4,2,6,12,4,7),Block.box(7.5,2,2,8.5,2.5,6));
            default -> Shapes.block();
        };
    }
    private static VoxelShape stairRail(boolean top){
        var shape=Shapes.or(Block.box(13,-8,12,15,11,14),Block.box(13,0,4,15,top?14:19,6));
        for(int z=top?9:0;z<16;z++)shape=Shapes.or(shape,Block.box(12.5,22.1-z,z,15.5,24.9-z,z+1));
        return top?Shapes.or(shape,Block.box(12.5,14,-11,16,16,9),Block.box(12,0,-10.5,16,17,-5.5)):shape;
    }
    /** What a body meets: the plain bulk of a piece, without its rungs, knobs and taps, so that there is room under the table. */
    private static VoxelShape bulk(Kind k) {
        return switch(k) {
            case TABLE_LEG,BOLTS -> Shapes.or(Block.box(0,15,0,16,16,16),Block.box(1,0,1,3,15,3));
            case CHAIR -> Shapes.or(Block.box(2,8,2,14,10,14), Block.box(2,0,2,4,8,4), Block.box(12,0,2,14,8,4), Block.box(2,0,12,4,8,14), Block.box(12,0,12,14,8,14), Block.box(2,10,12,14,22,14));
            case BED_HEAD,BED_FOOT -> Shapes.or(Block.box(0,6,0,16,12,16), Block.box(1,0,1,3,6,3), Block.box(13,0,13,15,6,15));
            case COUNTER,SINK,COOKER,CASE,MONITOR,PLAYHOUSE,TORN_CARD,DRAWER,DRAWER_RIG -> Shapes.block();
            default -> north(k);
        };
    }
    private static VoxelShape turned(BlockState s,VoxelShape original) {
        int turns=(s.getValue(FACING).get2DDataValue()+2)%4;
        var out=new VoxelShape[]{Shapes.empty()};
        original.forAllBoxes((x0,y0,z0,x1,y1,z1)->{
            for(int i=0;i<turns;i++){double nx0=1-z1,nz0=x0,nx1=1-z0,nz1=x1; x0=nx0;z0=nz0;x1=nx1;z1=nz1;}
            out[0]=Shapes.or(out[0],Shapes.box(x0,y0,z0,x1,y1,z1));
        }); return out[0];
    }
    // Each worked out once and kept, as the other families' are (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SEEN=new java.util.concurrent.ConcurrentHashMap<>(),MET=new java.util.concurrent.ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) { return SEEN.computeIfAbsent(s,k->turned(k,north(k.getValue(KIND)))); }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) {
        return switch(s.getValue(KIND)){case DRAWING,PLATE,PLAIN_PLATE,MEAL_STEW,MEAL_SANDWICH,MEAL_SOUP,MEAL_ROAST,MEAL_POTATOES,MEAL_SPAGHETTI,MEAL_SPAGHETTI_PLAIN,HAT,BOOKS,BOOKS_PICTURE,BOOKS_LIBRARY,BOOKS_PAPERBACK,BOOKS_COOK,RUG,BANK_SLIPS,LAPTOP_CLOSED,LAPTOP_STUDY,BASEMENT_EFFIGY,PLAN_PAD,CANISTERS,CANISTERS_OPEN,BASEMENT_EFFIGY_JAR,EMPTY_JAR->Shapes.empty();default->MET.computeIfAbsent(s,k->turned(k,bulk(k.getValue(KIND))));};
    }
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p) { return s.getValue(KIND).cube()?Shapes.block():Shapes.empty(); }
    public static int light(BlockState s) { return s.getValue(KIND)==Kind.LAMP?12:0; }
    /** What is for supper on a filming day; on no day at all the plate is bare (tools/draw_ghosts_set.py). */
    public static Kind meal(int day){return switch(day){case 1->Kind.MEAL_STEW;case 2,7->Kind.MEAL_SPAGHETTI;case 3->Kind.MEAL_SANDWICH;case 4->Kind.MEAL_SOUP;case 5->Kind.MEAL_ROAST;case 6->Kind.MEAL_POTATOES;default->Kind.PLATE;};}
    /** 0.4.242: what a plate shows on this day; Merry's plate (PLAIN_PLATE) has the spaghetti without the sauce. */
    public static Kind meal(int day,boolean merrys){var k=meal(day);return merrys&&k==Kind.MEAL_SPAGHETTI?Kind.MEAL_SPAGHETTI_PLAIN:k;}
    @Override protected BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation r) { return s.setValue(FACING,r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s,net.minecraft.world.level.block.Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
}
