package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.828, Camp Blood (docs/CAMP_BLOOD_CABINS_0_4_828.md): what fills a summer camp's cabins. Two-tier bunks with their ladders and
 * footlockers, a stove, tables and benches, the waterfront's canoe and vests, crafts, games, luggage, the mess hall's kitchen and the
 * latrine, drawn by tools/draw_camp_fittings.py.
 * <p>
 * Models face north as drawn and turn with {@link #FACING}. A bunk faces its pillow; anything against a wall has its back to it; a
 * ladder has its back to the bunk it climbs. {@link #STAGE} is the look: a bunk's bedding, a trunk's color, a shelf's load, which
 * end of a table. {@link #ON} is what a hand can change (a lid, a tap, a lamp, a radio, the stove's door), and for a few pieces the other
 * way of lying: a blanket let down over a bunk's sides or its mattress rolled, a bench set up on a table, a canoe keel up on its two
 * sawhorses, the last cubby of a row, a window in the mess hall's plank wall. PINGPONG and TARGET are the table and the targets of 0.4.828, which were
 * only to be looked at; no camp is built with them now, and one that has them is put right ({@link CampGames#renew}).
 * <p>
 * The lower tier keeps twelve pixels free beneath it, as the camp's cots do, and hides a reader in the same way ({@link CampBedCrawl}).
 */
public final class CampFittingBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<CampFittingBlock> CODEC=simpleCodec(CampFittingBlock::new);
    public enum Kind implements StringRepresentable {
        LOW_HEAD,LOW_FOOT,TOP_HEAD,TOP_FOOT,LADDER,TRUNK,CUBBY,SHELF,PEGS,LINE,BEAM,SCREEN,RUG,
        TABLE,BENCH,STOOL,STOVE,PIPE,WOODBOX,LAMP,BROOM,
        CANOE,PADDLES,VESTS,TAGS,CHART,WHEEL,PENNANT,POSTER,PHOTOS,
        GAMES,CRAFT,NATURE,GUITAR,TRANSISTOR,SPORTS,BAGS,SHOES,NOTEBOOK,PRINTS,
        RANGE,COUNTER,MEAL,MAIL,TROUGH,PRIVY,BOARDS,TARGET,STICKS,
        PINGPONG,BANNER_A,BANNER_B,BANNER_C,EASEL,CHAIR,CASING,FIRESTONE,PLAN,RULES;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        /** The tier a reader lies under. The upper one hides nobody. */
        public boolean low(){return this==LOW_HEAD||this==LOW_FOOT;}
        public boolean top(){return this==TOP_HEAD||this==TOP_FOOT;}
        /** Something a hand opens, lights or sets running, and which the director puts right again as he passes (CampThings). */
        public boolean moves(){return this==TRUNK||this==STOVE||this==LAMP||this==TRANSISTOR||this==TROUGH||this==PRIVY;}
        /** What hangs on a wall, lies on a table or stands in a corner stops nobody. */
        public boolean light(){return switch(this){
            case SHELF,PEGS,LINE,RUG,LAMP,BROOM,PADDLES,VESTS,TAGS,CHART,WHEEL,PENNANT,POSTER,PHOTOS,GAMES,CRAFT,NATURE,GUITAR,TRANSISTOR,
                    SPORTS,SHOES,NOTEBOOK,PRINTS,MEAL,MAIL,STICKS,BANNER_A,BANNER_B,BANNER_C,FIRESTONE,PLAN->true;
            default->false;};}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,5);
    public static final BooleanProperty ON=BooleanProperty.create("on");
    /** How long the radio's few bars last. It plays them six times, and then its batteries are flat for a while. */
    public static final int TUNE=120,TUNES=6;
    public CampFittingBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.TABLE).setValue(STAGE,3).setValue(ON,false));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0,false);}
    public static BlockState of(Kind kind,Direction facing,int stage){return of(kind,facing,stage,false);}
    public static BlockState of(Kind kind,Direction facing,int stage,boolean on){
        return LiteraryRegistry.CAMP_FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.floorMod(stage,6)).setValue(ON,on);}
    public static boolean is(BlockState s){return s.is(LiteraryRegistry.CAMP_FITTING.get());}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    public static boolean low(BlockState s){return is(s)&&s.getValue(KIND).low();}
    public static boolean top(BlockState s){return is(s)&&s.getValue(KIND).top();}
    /** How high the seat of the porch chairs is; the benches and the sawn logs are nine pixels. */
    public static final double CHAIR_SEAT=7/16.;
    /** Something a body sits on: a bench on its feet, a sawn log, a porch chair. */
    public static boolean seat(BlockState s){return is(s,Kind.STOOL)||is(s,Kind.CHAIR)||is(s,Kind.BENCH)&&!s.getValue(ON);}
    public static int light(BlockState s){if(!s.getValue(ON))return 0;return switch(s.getValue(KIND)){case LAMP->11;case STOVE->9;case TRANSISTOR->2;default->0;};}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE,ON);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}

    /** What a state's outline is made of, in pixels as drawn facing north. */
    static double[][] boxes(Kind k,int stage,boolean on){return switch(k){
        case LOW_HEAD->stage==5&&on?new double[][]{{0,12,0,16,16,16},{0,0,0,2,16,2},{14,0,0,16,16,2},{1.5,16,2,14.5,23,11}}:new double[][]{{0,12,0,16,16,16},{0,0,0,2,16,2},{14,0,0,16,16,2}};
        case LOW_FOOT->new double[][]{{0,12,0,16,16,16},{0,0,14,2,16,16},{14,0,14,16,16,16},{2,16,14.5,14,19,15.5}};
        case TOP_HEAD->new double[][]{{0,12,0,16,16,16},{0,0,0,2,22,2},{14,0,0,16,22,2},{2,17,.5,14,21.5,1.5},{0,19,2,1.5,21.5,16},{14.5,19,2,16,21.5,16}};
        case TOP_FOOT->new double[][]{{0,12,0,16,16,16},{0,0,14,2,22,16},{14,0,14,16,22,16},{2,17,14.5,14,21.5,15.5}};
        case LADDER->new double[][]{{1.5,0,13.5,14.5,16,16}};
        case TRUNK->on?new double[][]{{1,0,3,15,8,14},{1,8,13.5,15,19,16}}:new double[][]{{1,0,3,15,10.5,14}};
        case CUBBY->new double[][]{{0,0,4,16,16,16}};
        case SHELF->new double[][]{{0,5,9,16,14,16}};
        case PEGS->new double[][]{{0,1,12,16,13.5,16}};
        case LINE->stage==0&&!on?new double[][]{{0,13,7,16,14.5,9}}:new double[][]{{0,1,7,16,14.5,9}};
        case BEAM->new double[][]{{0,8,5,16,16,11}};
        case SCREEN->new double[][]{{0,0,7,16,16,9}};
        case RUG->new double[][]{{0,0,0,16,1,16}};
        case TABLE->stage==0?new double[][]{{0,14,1,16,16,15},{1.5,0,2.5,3.5,14,13.5}}:stage==1?new double[][]{{0,14,1,16,16,15},{0,4,7,16,6,9}}
                :stage==2?new double[][]{{0,14,1,16,16,15},{12.5,0,2.5,14.5,14,13.5}}:new double[][]{{0,14,1,16,16,15},{1.5,0,2.5,3.5,14,13.5},{12.5,0,2.5,14.5,14,13.5}};
        case BENCH->on?new double[][]{{0,0,4.5,16,9,11.5}}:stage==0?new double[][]{{0,7.5,4.5,16,9,11.5},{1.5,0,5,3,7.5,11}}:stage==1?new double[][]{{0,7.5,4.5,16,9,11.5}}
                :stage==2?new double[][]{{0,7.5,4.5,16,9,11.5},{13,0,5,14.5,7.5,11}}:new double[][]{{0,7.5,4.5,16,9,11.5},{1.5,0,5,3,7.5,11},{13,0,5,14.5,7.5,11}};
        case STOOL->new double[][]{{3,0,3,13,9,13}};
        case STOVE->new double[][]{{0,0,1,16,1,16},{3,1,3.5,13,14,13.5},{6.5,14,8,9.5,16,11}};
        case PIPE->stage==0?new double[][]{{6.5,0,8,9.5,16,11}}:new double[][]{{6.5,0,8,9.5,11,11},{5,6.5,11,11,12.5,16}};
        case WOODBOX->new double[][]{{1,0,4,15,11,15}};
        case LAMP->new double[][]{{5,0,5,11,13,11}};
        case BROOM->new double[][]{{2,0,9,14,16,16}};
        case CANOE->on?stage==0?new double[][]{{7,10,.5,9,19.5,4},{5,11.5,4,11,20.5,9},{3,11.5,9,13,20.5,16}}:stage==1?new double[][]{{1,11.5,0,15,20.5,16},{0,0,5,16,11.5,11}}:new double[][]{{1,11.5,0,15,20.5,16}}
                :stage==0?new double[][]{{7,4.5,.5,9,14,4},{5,3.5,4,11,12.5,9},{3,3.5,9,13,12.5,16}}:new double[][]{{1,3.5,0,15,12.5,16}};
        case PADDLES->new double[][]{{1,0,13.5,15,16,16}};
        case VESTS->new double[][]{{0,2,12,16,13.5,16}};
        case TAGS,PHOTOS->new double[][]{{0,1,14.5,16,15,16}};
        case CHART,WHEEL,POSTER->new double[][]{{1,1,15,15,15,16}};
        case PENNANT->new double[][]{{0,3,15,16,13,16}};
        case GAMES,CRAFT,NATURE,MEAL->new double[][]{{2,0,2,14,5,14}};
        case GUITAR->new double[][]{{3,0,11,13,16,14}};
        case TRANSISTOR->new double[][]{{3.5,0,6,12.5,7,9.5}};
        case SPORTS->new double[][]{{1,1,12.5,15,15,16}};
        case BAGS->new double[][]{{2,0,3,14,stage==1||stage==4?7:12,13}};
        case SHOES,NOTEBOOK->new double[][]{{3,0,3,13,3,13}};
        case PRINTS->new double[][]{{0,2,15,16,14,16}};
        case RANGE,COUNTER->new double[][]{{0,0,1,16,16,16}};
        case MAIL->new double[][]{{1,1,11,15,15,16}};
        case TROUGH->new double[][]{{0,6,2,16,13,14}};
        case PRIVY->on?new double[][]{{0,0,2,16,8,16},{3,8,12.5,13,17,14}}:new double[][]{{0,0,2,16,9,16}};
        case BOARDS->new double[][]{{0,0,0,16,2,16}};
        case TARGET->new double[][]{{0,4,6,16,21,10}};
        case STICKS->new double[][]{{5,0,10,12,16,16}};
        case PINGPONG->stage%3==1?new double[][]{{0,11,0,16,12.5,16},{7.5,12.5,0,8.5,15.5,16}}:new double[][]{{0,11,0,16,12.5,16},{stage%3==0?3:11.6,0,stage<3?3:11.6,stage%3==0?4.4:13,11,stage<3?4.4:13}};
        case BANNER_A,BANNER_B,BANNER_C->new double[][]{{0,1,15,16,15,16}};
        case EASEL->new double[][]{{2,0,3,14,9,13},{2,9,6,14,20,13}};
        case CASING->new double[][]{{0,0,0,16,16,16}};
        case FIRESTONE->stage%2==0?new double[][]{{0,0,3,16,5,10}}:new double[][]{{9,0,4,16,5,11},{4,0,9,11,5,16}};
        case PLAN->new double[][]{{2,1,15,14,15,16}};
        case RULES->new double[][]{{1,8,7,15,20,9},{2.5,0,7.4,4,8,8.8},{12,0,7.4,13.5,8,8.8}};
        case CHAIR->new double[][]{{0,0,1,16,7,14},{0,7,1,2.4,11.5,14},{13.6,7,1,16,11.5,14},{2.6,7,11,13.4,20,16}};
    };}
    private static final java.util.Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    static VoxelShape shape(BlockState s){var kept=SHAPES.get(s);if(kept!=null)return kept;
        var out=Shapes.empty();var f=s.getValue(FACING);for(var b:boxes(s.getValue(KIND),s.getValue(STAGE),s.getValue(ON)))out=Shapes.or(out,WorkPrintBlock.box(f,b[0],b[1],b[2],b[3],b[4],b[5]));
        SHAPES.put(s,out);return out;}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return shape(s);}
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return s.getValue(KIND).light()?Shapes.empty():shape(s);}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return Shapes.empty();}
    /** The bunks' ladders climb. */
    @Override public boolean isLadder(BlockState s,LevelReader l,BlockPos p,LivingEntity e){return s.getValue(KIND)==Kind.LADDER;}
    /** As the camp's cots: a hand on the lower tier, and the reader is down beside it. */
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){if(!s.getValue(KIND).low())return InteractionResult.PASS;
        if(p instanceof ServerPlayer reader)CampBedCrawl.begin(reader,pos);return InteractionResult.sidedSuccess(l.isClientSide());}
    /** Turns a radio on, from the first of its tunes, or off, in the middle of one. */
    static void play(ServerLevel l,BlockPos p,BlockState s,boolean on){
        l.getBlockTicks().clearArea(new BoundingBox(p));l.setBlock(p,s.setValue(ON,on).setValue(STAGE,0),Block.UPDATE_ALL);
        if(on){l.scheduleTick(p,s.getBlock(),1);return;}
        var hush=new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(LiteraryRegistry.CAMP_RADIO.getId(),SoundSource.RECORDS);
        for(var reader:l.players())if(reader.distanceToSqr(p.getCenter())<64*64)reader.connection.send(hush);
    }
    /** A radio that is on plays its few bars over until somebody turns it off or the batteries go; its stage counts them. */
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
        if(s.getValue(KIND)!=Kind.TRANSISTOR||!s.getValue(ON))return;int played=s.getValue(STAGE);
        if(played>=TUNES-1){l.setBlock(p,s.setValue(ON,false).setValue(STAGE,0),Block.UPDATE_ALL);l.playSound(null,p,SoundEvents.LEVER_CLICK,SoundSource.BLOCKS,.4F,.6F);return;}
        l.playSound(null,p,LiteraryRegistry.CAMP_RADIO.get(),SoundSource.RECORDS,.6F,1);
        l.setBlock(p,s.setValue(STAGE,played+1),Block.UPDATE_CLIENTS);l.scheduleTick(p,this,TUNE);
    }
    /** What a running tap, a lit stove and a playing radio show to whoever stands near them. */
    @Override public void animateTick(BlockState s,Level l,BlockPos p,RandomSource r){if(!s.getValue(ON))return;
        double x=p.getX()+.5,y=p.getY(),z=p.getZ()+.5;var f=s.getValue(FACING);
        switch(s.getValue(KIND)){
            case TROUGH->{l.addParticle(ParticleTypes.SPLASH,x+(r.nextDouble()-.5)*.2,y+.62,z+(r.nextDouble()-.5)*.2,0,.05,0);
                if(r.nextInt(6)==0)l.playLocalSound(x,y+.6,z,SoundEvents.WATER_AMBIENT,SoundSource.BLOCKS,.25F+r.nextFloat()*.15F,1.3F+r.nextFloat()*.3F,false);}
            case STOVE->{if(r.nextInt(12)==0)l.playLocalSound(x,y+.5,z,SoundEvents.CAMPFIRE_CRACKLE,SoundSource.BLOCKS,.4F+r.nextFloat()*.3F,.7F+r.nextFloat()*.5F,false);
                if(r.nextInt(5)==0)l.addParticle(ParticleTypes.SMALL_FLAME,x+f.getStepX()*.18+(r.nextDouble()-.5)*.12,y+.38,z+f.getStepZ()*.18+(r.nextDouble()-.5)*.12,0,.004,0);}
            case TRANSISTOR->{if(r.nextInt(3)==0)l.addParticle(ParticleTypes.NOTE,x+(r.nextDouble()-.5)*.4,y+.6,z+(r.nextDouble()-.5)*.4,r.nextInt(25)/24D,0,0);}
            default->{}
        }
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
