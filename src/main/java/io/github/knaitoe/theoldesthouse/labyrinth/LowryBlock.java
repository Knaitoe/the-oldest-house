package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.770, Until Evening (UntilEvening, docs/UNTIL_EVENING_0_4_770.md): the night coach's and Lowry Transfer's fittings, drawn by
 * tools/draw_lowry_art.py facing toward the room and turned by {@link #FACING}.
 * <ul>
 * <li>The coach: a seat, the driver's seat with its wheel, the dash, the inside wall, a side window and the windshield (both seen through),
 * a roof light, the step down to the front door, the front door, shut (0) or folded open (1), in two halves, and the rear door, shut, drawn
 * as the House's own spruce door. The coaches parked in the bay are shells: body, window, front, wheel and roof, with nothing inside.</li>
 * <li>The terminal: a row of two bolted chairs; a snack machine in two halves, whole (0), broken open (1) or emptied (2); the board's blank
 * flaps and its day cell (days 1, 2, 4, 7 and 10, 14, 17, 19); the clock; a phone, working (0) or dead (1); the ticket window's shutter and
 * bell; a bin, cold (0) or burning (1); a bay door, rolled up (0) or down (1); a high window with snow packed against it; a front door leaf,
 * shut (0) or open (1), in two halves; a ceiling light; the break room's lockers, couch, shelf of paperbacks and kettle; the office's route
 * map, the desk with the passenger lists and the desk with the microphone; the bay's canopy.</li>
 * <li>The kiosk: its counter, the coffee, the candy rack, the register and the lit sign. And a snow pole for the road.</li>
 * <li>0.4.777, day 19: a camp grill and a stockpot on the break room's counter, a pile of coats and shoes, the couch made up as a bed (stage
 * 1), and the clock on the coach's dash.</li>
 * <li>0.4.789, the camp: blood on the floor, fresh (0) or dried (1), a sixteenth high.</li>
 * </ul>
 */
public final class LowryBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<LowryBlock> CODEC=simpleCodec(LowryBlock::new);
    public enum Kind implements StringRepresentable {
        SEAT,SEAT_DRIVER,DASH,PANEL,WINDOW,WINDSHIELD,ROOF_LIGHT,STAIRWELL,FRONT_DOOR,FRONT_DOOR_TOP,REAR_DOOR,REAR_DOOR_TOP,
        SHELL,SHELL_WINDOW,SHELL_FRONT,SHELL_WHEEL,SHELL_ROOF,
        CHAIR_ROW,MACHINE,MACHINE_TOP,BOARD,BOARD_DAY_A,BOARD_DAY_B,CLOCK,PHONE,SHUTTER,BELL,BIN,BAY_DOOR,DRIFTED_GLASS,FRONT_LEAF,FRONT_LEAF_TOP,
        CEILING_LIGHT,LOCKERS,COUCH,PAPERBACKS,KETTLE,ROUTE_MAP,PAPERS,MIC,CANOPY,
        KIOSK_COUNTER,KIOSK_COFFEE,KIOSK_CANDY,KIOSK_REGISTER,KIOSK_SIGN,
        SNOW_POLE,
        BOX,
        GRILL,STOCKPOT,COAT_PILE,DASH_CLOCK,
        BLOOD;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public LowryBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.PANEL).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing,int stage){return LowryRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(stages(kind)-1,stage)));}
    public static boolean is(BlockState s,Kind kind){return s.is(LowryRegistry.FITTING.get())&&s.getValue(KIND)==kind;}
    public static int stage(BlockState s){return s.is(LowryRegistry.FITTING.get())?s.getValue(STAGE):-1;}
    /** How many stages a fitting is drawn in. */
    public static int stages(Kind k){return switch(k){
        case FRONT_DOOR,FRONT_DOOR_TOP,PHONE,BAY_DOOR,FRONT_LEAF,FRONT_LEAF_TOP,CEILING_LIGHT,COUCH,SEAT,DASH_CLOCK->2;
        // 0.4.794: the grill bare, and with meat on it.
        case GRILL->2;
        // 0.4.788: a bin cold, lit, and in embers.
        case MACHINE,MACHINE_TOP,BIN->3;
        // 0.4.789: blood fresh, and dried.
        case BLOOD->2;
        case BOARD_DAY_A,BOARD_DAY_B->4;
        default->1;};}
    /** The coach's roof lights, the terminal's ceiling lights (0.4.776: not once the power is gone, stage 1), the kiosk's sign, the clock's
     * face, the machines' fronts (not once broken open) and a lit bin (stage 1; 0.4.788: in embers, stage 2, a little). */
    public static int light(BlockState s){int stage=s.getValue(STAGE);return switch(s.getValue(KIND)){case ROOF_LIGHT->9;case CEILING_LIGHT->stage==0?13:0;case KIOSK_SIGN->15;case CLOCK->4;
        case MACHINE,MACHINE_TOP->stage==0?7:0;case BIN->stage==1?14:stage==2?6:0;default->0;};}
    /** 0.4.776: a lit bin's flames, smoke and crackle. 0.4.788: in embers, a little smoke and the odd small flame, and no crackle. */
    @Override public void animateTick(BlockState s,Level level,BlockPos pos,net.minecraft.util.RandomSource rand){
        if(!is(s,Kind.BIN)||s.getValue(STAGE)!=1&&s.getValue(STAGE)!=2)return;
        double x=pos.getX()+.5,y=pos.getY()+13/16D,z=pos.getZ()+.5;
        if(s.getValue(STAGE)==2){
            if(rand.nextInt(2)==0)level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,x-.15+rand.nextDouble()*.3,y+.05,z-.15+rand.nextDouble()*.3,0,.02,0);
            if(rand.nextInt(6)==0)level.addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME,x-.2+rand.nextDouble()*.4,y,z-.2+rand.nextDouble()*.4,0,.005,0);
            return;
        }
        if(rand.nextInt(8)==0)level.playLocalSound(x,y,z,net.minecraft.sounds.SoundEvents.CAMPFIRE_CRACKLE,net.minecraft.sounds.SoundSource.BLOCKS,.5F+rand.nextFloat(),.6F+rand.nextFloat()*.7F,false);
        for(int i=0;i<2;i++)level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME,x-.2+rand.nextDouble()*.4,y,z-.2+rand.nextDouble()*.4,0,.02,0);
        if(rand.nextInt(3)==0)level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,x-.15+rand.nextDouble()*.3,y+.2,z-.15+rand.nextDouble()*.3,0,.04,0);
    }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    static VoxelShape box(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return WorkPrintBlock.box(f,x0,y0,z0,x1,y1,z1);}
    private static final java.util.Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES.computeIfAbsent(s,LowryBlock::shape);}
    private static VoxelShape shape(BlockState s){
        var f=s.getValue(FACING);int stage=s.getValue(STAGE);
        return switch(s.getValue(KIND)){
            case SEAT,SEAT_DRIVER->Shapes.or(box(f,1,0,2,15,7,14),box(f,1,7,12,15,16,15));
            case DASH,PANEL,WINDOW,WINDSHIELD,SHELL,SHELL_WINDOW,SHELL_FRONT,SHELL_WHEEL,SHELL_ROOF,SHUTTER,DRIFTED_GLASS->Shapes.block();
            case ROOF_LIGHT->box(f,4,15,2,12,16,14);
            case STAIRWELL->Block.box(0,0,0,16,8,16);
            case FRONT_DOOR,FRONT_DOOR_TOP,FRONT_LEAF,FRONT_LEAF_TOP->stage==0?box(f,0,0,7,16,16,9):Shapes.or(box(f,0,0,6,3,16,10),box(f,13,0,6,16,16,10));
            case REAR_DOOR,REAR_DOOR_TOP->box(f,0,0,13,16,16,16);
            case CHAIR_ROW->Shapes.or(box(f,0,0,2,16,6,14),box(f,0,6,12,16,15,14));
            case MACHINE,MACHINE_TOP->box(f,1,0,1,15,16,16);
            case BOARD,BOARD_DAY_A,BOARD_DAY_B->box(f,0,0,12,16,16,16);
            case CLOCK->box(f,3,3,14,13,13,16);
            case PHONE->box(f,4,1,11,12,15,16);
            case BELL->Block.box(5,0,5,11,4,11);
            case BIN->Block.box(3,0,3,13,13,13);
            case BAY_DOOR->stage==0?box(f,0,11,8,16,16,16):box(f,0,0,6,16,16,10);
            case CEILING_LIGHT->box(f,2,14,5,14,16,11);
            case LOCKERS->box(f,0,0,2,16,16,16);
            case COUCH->Shapes.or(box(f,0,0,1,16,8,15),box(f,0,8,11,16,14,15));
            case PAPERBACKS->box(f,0,0,8,16,14,16);
            case KETTLE,KIOSK_COUNTER,KIOSK_COFFEE,KIOSK_CANDY,KIOSK_REGISTER->Block.box(0,0,0,16,15,16);
            case PAPERS,MIC->Block.box(0,0,0,16,15,16);
            case ROUTE_MAP->box(f,0,0,15,16,16,16);
            case CANOPY->Block.box(0,12,0,16,16,16);
            case KIOSK_SIGN->box(f,1,2,14,15,14,16);
            case SNOW_POLE->Block.box(7,0,7,9,16,9);
            case BOX->box(f,2,0,2,14,7,14);
            case GRILL,STOCKPOT->Block.box(0,0,0,16,15,16);
            case COAT_PILE->Block.box(0,0,0,16,9,16);
            case DASH_CLOCK->box(f,4,0,11,12,4,16);
            case BLOOD->Block.box(0,0,0,16,1,16);
        };
    }
    /** Whether a body passes through: the lights, the clock, the phone, the bell, the map, the sign and the pole; blood on the floor; an
     * open door or leaf; a bay door rolled up. */
    public static boolean passable(BlockState s){
        int stage=s.getValue(STAGE);
        return switch(s.getValue(KIND)){
            case ROOF_LIGHT,CLOCK,PHONE,BELL,CEILING_LIGHT,ROUTE_MAP,KIOSK_SIGN,SNOW_POLE,DASH_CLOCK,BLOOD->true;
            case FRONT_DOOR,FRONT_DOOR_TOP,FRONT_LEAF,FRONT_LEAF_TOP->stage==1;
            case BAY_DOOR->stage==0;
            default->false;
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return passable(s)?Shapes.empty():getShape(s,l,p,c);}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return Shapes.empty();}
    @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(level.isClientSide||!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        return UntilEvening.use(p,pos,s)?InteractionResult.CONSUME:InteractionResult.PASS;
    }
    // ------------------------------------------------------------------------------------------------ lying down
    /**
     * 0.4.772, part 3: a chair row is a bed to the game, so a reader can lie down across it (UntilEvening.lieDown), as on Pell's camp bed.
     * The sleeper lies along the row: their body toward the next cell clockwise of the way the row faces if that is a chair of the same
     * row, else the other way. Only blocks decide it, so the client lays them the same way. It has no OCCUPIED to set.
     */
    @Override public boolean isBed(BlockState s,BlockGetter level,BlockPos pos,@javax.annotation.Nullable LivingEntity sleeper){return is(s,Kind.CHAIR_ROW);}
    @Override public void setBedOccupied(BlockState s,Level level,BlockPos pos,LivingEntity sleeper,boolean occupied){}
    @Override public Direction getBedDirection(BlockState s,LevelReader level,BlockPos pos){
        var f=s.getValue(FACING);if(!is(s,Kind.CHAIR_ROW))return f;
        var next=level.getBlockState(pos.relative(f.getClockWise()));
        return is(next,Kind.CHAIR_ROW)&&next.getValue(FACING)==f?f.getCounterClockWise():f.getClockWise();
    }
    /** The cell a sleeper's body lies across, from the chair their head is on. */
    public static BlockPos body(LevelReader l,BlockPos head,BlockState s){return head.relative(s.getBedDirection(l,head).getOpposite());}
    /** Whether someone is lying across Lowry's chairs. */
    public static boolean lying(LivingEntity e){return e.getSleepingPos().map(at->is(e.level().getBlockState(at),Kind.CHAIR_ROW)).orElse(false);}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
