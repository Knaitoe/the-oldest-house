package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;

/** A continuous native 1,280-block descent to the cell, with an equally deep continuation. */
public final class FinaleArchitecture {
    public static final String ID = "great_staircase", ENTRY = "finale.entry";
    public static final int ARENA=92, TOP=ARENA+1280, BOTTOM=4, LOOP_BOTTOM=ARENA-1280;
    private static final String STATE = "finale_architecture_049";
    public static final int CARVE_VERSION = 429;
    public static final int STAIR_RADIUS=24, STAIR_HALF_WIDTH=4, SHAFT_RADIUS=34;
    /** The walled entry hall; arrival copies stay inside it, clear of the camp and the first tread. */
    public static final int HALL_HALF_WIDTH=3;
    /** 0.4.653: the cell's gate, the two doorways of the passage to it and the causeway across the well are five blocks wide and
     *  the gate and doorways seven high, for a creature half again its old size whose horns stand about six and a half blocks
     *  high (docs/MINOTAUR_SIZE_0_4_653.md; MinotaurVisualProof measures them). The cell's walls stand a block higher still, so
     *  its cracked wall closes over the gate. */
    public static final int GATE_HALF=2,GATE_HIGH=7,CELL_HIGH=GATE_HIGH+1;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    public record Placement(BlockPos pos, BlockState block) {}
    private static final Map<MinecraftServer, List<Placement>> PLANS = new WeakHashMap<>();
    private static BlockPos routeOrigin;
    private static List<Step> stepsCache;
    private static List<BlockPos> descentCache,continuationCache,fullCache;
    private FinaleArchitecture() {}
    public static BlockPos base(BlockPos manor) { return new BlockPos(manor.getX() + HouseLayout.CENTER_X + 512, 0, manor.getZ() + HouseLayout.CENTER_Z); }
    public static boolean contains(BlockPos manor, BlockPos pos) {
        BlockPos b=base(manor);
        int dx=pos.getX()-b.getX(), x=Math.abs(dx), y=pos.getY(), z=pos.getZ()-b.getZ();
        // The side mazes are the only rooms beyond the shaft's east and west walls.
        if(x>SHAFT_RADIUS+1)return StaircaseMazes.inArea(b,pos);
        if(z>=-SHAFT_RADIUS-1&&z<=SHAFT_RADIUS+1&&y>=LOOP_BOTTOM-2&&y<=TOP+16)return true;
        // South of the shaft: the preparation chamber, the chute and the lower escape.
        return (x<=18&&z>SHAFT_RADIUS+1&&z<=70&&y>=ARENA-2&&y<=ARENA+14)
                ||(dx>=-24&&dx<=-17&&z>=62&&z<=80&&y>=3&&y<=ARENA+6)
                ||(x<=32&&z>=69&&z<=122&&y>=-28&&y<=23)
                ||StaircaseMazes.inArea(b,pos);
    }
    /**
     * 0.4.660: the foot of the stair, off its last tread: the chamber before the cell (the cell itself included), where the stair's
     * dark, its score and its growls stop (StaircaseFire.off, StaircaseScore, StaircaseAtmosphere, StairFoot).
     */
    public static boolean atFoot(BlockPos manor,Vec3 at){
        BlockPos b=base(manor);
        return Math.abs(at.x-b.getX()-.5)<=17.5&&at.y>=ARENA-2&&at.y<ARENA+14&&at.z>=b.getZ()+30&&at.z<b.getZ()+70;
    }
    /** 0.4.660: the chamber's two lanterns, hung either side of the cell's gate, clear above the creature's horns. */
    public static List<BlockPos> gateLamps(BlockPos manor){BlockPos b=base(manor);return List.of(b.offset(-GATE_HALF-2,ARENA+GATE_HIGH-1,57),b.offset(GATE_HALF+2,ARENA+GATE_HIGH-1,57));}
    public static BlockPos entry(BlockPos manor){return base(manor).offset(0,TOP,STAIR_RADIUS+2);}
    public static BlockPos cell(BlockPos manor) { return base(manor).offset(0, ARENA, 59); }
    public static BlockPos lectern(BlockPos manor) { return base(manor).offset(-4, ARENA, 56); }
    public static BlockPos bottomStart(BlockPos manor) { return base(manor).offset(-20, BOTTOM, 76); }
    public static BlockPos exit(BlockPos manor) { return base(manor).offset(24, BOTTOM, 112); }
    /** Before the last door, which stands in a wall since 0.4.853: until then its light was over it. */
    static BlockPos exitLight(BlockPos manor){return exit(manor).offset(-1,2,0);}
    private record Step(BlockPos feet,Direction direction,int index){}
    private static List<Step> allSteps(BlockPos manor){
        if(manor.equals(routeOrigin)&&stepsCache!=null)return stepsCache;
        BlockPos b=base(manor);var result=new ArrayList<Step>();int x=0,z=STAIR_RADIUS,y=TOP,descending=0;
        Direction direction=Direction.EAST;
        for(int n=0;y>=LOOP_BOTTOM&&n<10000;n++){
            if(x==STAIR_RADIUS&&z==STAIR_RADIUS)direction=Direction.NORTH;
            else if(x==STAIR_RADIUS&&z==-STAIR_RADIUS)direction=Direction.WEST;
            else if(x==-STAIR_RADIUS&&z==-STAIR_RADIUS)direction=Direction.SOUTH;
            else if(x==-STAIR_RADIUS&&z==STAIR_RADIUS)direction=Direction.EAST;
            result.add(new Step(b.offset(x,y,z),direction,n));
            // Thirteen-block flat turns keep the entire walking width joined at every corner.
            int corner=Math.floorMod(n-STAIR_RADIUS,STAIR_RADIUS*2);
            if(corner>6&&corner<STAIR_RADIUS*2-6&&++descending%2==0)y--;
            x+=direction.getStepX();z+=direction.getStepZ();
        }
        routeOrigin=manor.immutable();stepsCache=List.copyOf(result);
        fullCache=stepsCache.stream().map(Step::feet).toList();
        var upper=new ArrayList<BlockPos>();for(var step:stepsCache){upper.add(step.feet);if(step.feet.getY()<=ARENA)break;}
        descentCache=List.copyOf(upper);continuationCache=stepsCache.stream().filter(p->p.feet.getY()<=ARENA).map(Step::feet).toList();
        return stepsCache;
    }
    public static List<BlockPos> fullRoute(BlockPos manor){allSteps(manor);return fullCache;}
    public static List<BlockPos> staircaseRoute(BlockPos manor){
        allSteps(manor);return descentCache;
    }
    public static List<BlockPos> continuationRoute(BlockPos manor){allSteps(manor);return continuationCache;}
    public static List<BlockPos> escapeRoute(BlockPos manor) {
        BlockPos b = base(manor); List<BlockPos> path = new ArrayList<>();
        int[][] corners = {{-20,76},{-20,92},{-4,92},{-4,82},{12,82},{12,104},{-8,104},{-8,112},{24,112}};
        for (int i=0; i<corners.length-1; i++) {
            int x=corners[i][0], z=corners[i][1], tx=corners[i+1][0], tz=corners[i+1][1];
            while (x!=tx || z!=tz) { path.add(b.offset(x,BOTTOM,z)); x+=Integer.signum(tx-x); z+=Integer.signum(tz-z); }
        }
        path.add(exit(manor)); return List.copyOf(path);
    }
    /** The same supported paths used in new construction and an explicitly prepared test escape. */
    public static List<Placement> escapeFloorPlan(BlockPos manor) {
        var blocks=new LinkedHashMap<BlockPos,BlockState>();var b=base(manor);
        var stone=HouseBlocks.STAIRCASE_STONE.get().defaultBlockState();
        for(BlockPos p:escapeRoute(manor))for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)blocks.put(p.offset(dx,-1,dz),stone);
        boxFloor(blocks,b,-28,-20,88,90,BOTTOM-1,stone);boxFloor(blocks,b,10,26,94,96,BOTTOM-1,stone);
        boxFloor(blocks,b,-10,-8,104,119,BOTTOM-1,stone);boxFloor(blocks,b,20,28,110,114,BOTTOM-1,stone);
        return blocks.entrySet().stream().map(e->new Placement(e.getKey(),e.getValue())).toList();
    }
    /** Chunk columns for the whole ascent, chamber, fall and last escape hallway. */
    public static Set<net.minecraft.world.level.ChunkPos> routeChunks(BlockPos manor) {
        var b=base(manor);var chunks=new HashSet<net.minecraft.world.level.ChunkPos>();
        for(int x=(b.getX()-SHAFT_RADIUS-1)>>4;x<=(b.getX()+SHAFT_RADIUS+1)>>4;x++)
            for(int z=(b.getZ()-SHAFT_RADIUS-1)>>4;z<=(b.getZ()+122)>>4;z++)
                chunks.add(new net.minecraft.world.level.ChunkPos(x,z));
        return chunks;
    }
    /** Explicit operator preparation repairs absent supports; surviving blocks and containers stay native. */
    public static boolean prepareTestEscape(ServerLevel level,BlockPos manor) {
        boolean ready=true;
        for(var placement:escapeFloorPlan(manor)) {
            var at=placement.pos();if(!level.getBlockState(at).isAir())continue;
            // A peer can already be exploring this shared route. Do not place stone inside them.
            if(!level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(at),e->e.isAlive()&&!e.isSpectator()).isEmpty()){ready=false;continue;}
            level.setBlock(at,placement.block(),FLAGS);
        }
        if(ready)FinaleCollapse.ensure(level,manor);
        return ready;
    }
    public static void request(MinecraftServer server) {
        LabyrinthData data = LabyrinthData.get(server); CompoundTag state = data.state(STATE);
        if (!state.getBoolean("Requested")) { state.putBoolean("Requested", true); data.setState(STATE, state); }
    }
    public static boolean ready(MinecraftServer server) { var data=LabyrinthData.get(server);var s=data.state(STATE);return s.getBoolean("Ready")&&s.getInt("CarveVersion")==CARVE_VERSION&&!RoomsInTheWell.waiting(data); }
    /** Whether a stair stands for this manor, of this version or of one before it: where none does, nobody in the well is on one. */
    public static boolean standing(MinecraftServer server,BlockPos manor){var s=LabyrinthData.get(server).state(STATE);return s.getBoolean("Ready")&&(!s.contains("Origin")||s.getLong("Origin")==manor.asLong());}
    public static void tick(MinecraftServer server) {
        BlockPos manor = HouseSavedData.get(server).houseOrigin(); if (manor == null) return;
        ServerLevel level = server.getLevel(HouseDimensions.INTERIOR); if (level == null) return;
        RoomsInTheWell.leave(server);
        LabyrinthData data = LabyrinthData.get(server); CompoundTag state = data.state(STATE);
        if (state.contains("Origin") && state.getLong("Origin") != manor.asLong()) { boolean requested=state.getBoolean("Requested"); state = new CompoundTag(); state.putBoolean("Requested",requested); PLANS.remove(server); }
        if (!state.getBoolean("Requested")) return;
        boolean cleared=RoomsInTheWell.cleared(level,data,manor);
        if(state.getBoolean("Ready") && state.getInt("CarveVersion")==CARVE_VERSION){retirePreparationShield(level,manor);connectCell(level,manor);FinaleCollapse.dress(level,manor);FinaleRepairs.repairEntrance(level,manor);FinaleRepairs.repairSupports(level,manor);FinaleRepairs.tick(level,manor);StaircaseFire.dress(level,manor);StaircaseLeaves.dress(level,manor);return;}
        if(!cleared)return;
        // Existing explorers finish their visit before an old physical descent is replaced.
        if(state.getBoolean("Ready")&&level.players().stream().anyMatch(p->contains(manor,p.blockPosition())))return;
        if(state.getInt("PlanVersion")!=CARVE_VERSION){
            state.putBoolean("Upgrade",state.getBoolean("Ready"));state.putInt("Cursor",0);state.putInt("PlanVersion",CARVE_VERSION);PLANS.remove(server);
        }
        List<Placement> plan = PLANS.computeIfAbsent(server, ignored -> plan(manor));
        int cursor = Math.max(0, state.getInt("Cursor")), end = Math.min(plan.size(), cursor + 8192);
        boolean upgrade=state.getBoolean("Upgrade");
        for (;cursor<end;cursor++) { Placement p=plan.get(cursor);
            // Replace only the enlarged shaft. The encounter, original cache, cell and escape retain state.
            int dx=p.pos.getX()-base(manor).getX(),dz=p.pos.getZ()-base(manor).getZ();
            boolean shaft=Math.abs(dx)<=SHAFT_RADIUS&&dz>=-SHAFT_RADIUS&&dz<=SHAFT_RADIUS&&p.pos.getY()>=LOOP_BOTTOM-1;
            if((!upgrade||shaft&&!preserveUpgradeVoid(manor,p.pos)||StaircaseMazes.inArea(base(manor),p.pos)||p.block.isAir()&&!preserveUpgradeVoid(manor,p.pos))
                    &&!level.getBlockState(p.pos).equals(p.block)&&(!upgrade||level.getBlockEntity(p.pos)==null))level.setBlock(p.pos,p.block,FLAGS);
        }
        state.putLong("Origin",manor.asLong()); state.putInt("Cursor",cursor);
        if(cursor==plan.size()) {
            if(!upgrade)furnish(level,manor);else lightArchitecture(level,manor);state.putBoolean("Ready",true);state.putInt("CarveVersion",CARVE_VERSION);state.remove("Upgrade");PLANS.remove(server);
            data.putDoor(new LabyrinthData.Door(ENTRY,HouseDimensions.INTERIOR,entry(manor),Direction.SOUTH,LabyrinthData.RETURN,false));
        }
        data.setState(STATE,state);
        if(state.getBoolean("Ready")){retirePreparationShield(level,manor);connectCell(level,manor);FinaleCollapse.dress(level,manor);FinaleRepairs.repairEntrance(level,manor);FinaleRepairs.repairSupports(level,manor);StaircaseFire.dress(level,manor);StaircaseLeaves.dress(level,manor);}
    }
    private static boolean preserveUpgradeVoid(BlockPos manor,BlockPos pos){
        BlockPos b=base(manor);
        if(pos.getZ()==b.getZ()+29&&Math.abs(pos.getX()-b.getX())<=GATE_HALF&&pos.getY()>=ARENA&&pos.getY()<ARENA+GATE_HIGH)return true;
        if(pos.getZ()>=b.getZ()+35)return true;
        return pos.equals(b.offset(-10,ARENA,39))||pos.equals(lectern(manor))||pos.equals(exit(manor).above(2))
                ||pos.equals(b.offset(0,TOP,18))||gateLamps(manor).contains(pos);
    }
    public static List<Placement> plan(BlockPos manor) {
        BlockPos b=base(manor); LinkedHashMap<BlockPos,BlockState> blocks=new LinkedHashMap<>();
        BlockState stone=HouseBlocks.STAIRCASE_STONE.get().defaultBlockState(), dark=Blocks.DEEPSLATE_TILES.defaultBlockState();
        // These coordinates belong to a generated world. Clear every intended void before authoring its shell.
        clearVolume(blocks,b,-SHAFT_RADIUS+1,SHAFT_RADIUS-1,-64,320,-SHAFT_RADIUS+1,SHAFT_RADIUS-1);
        clearVolume(blocks,b,-16,16,ARENA,ARENA+12,30,68);
        clearVolume(blocks,b,-30,30,-26,22,71,120);
        // Tall black walls give scale without filling the entire shaft with blocks. 0.4.376: the well's own stone, darker in each
        // third of the descent, with a fluted pier every twelve blocks (docs/TEXTURE_PASS_STAIRCASE_0_4_376.md).
        for(int y=LOOP_BOTTOM-1;y<=TOP+14;y++) for(int i=-SHAFT_RADIUS;i<=SHAFT_RADIUS;i++) {
            BlockState pier=pierAt(i)?StairWell.pier(y):StairWell.stone(y);
            put(blocks,b,i,y,-SHAFT_RADIUS,pier);put(blocks,b,i,y,SHAFT_RADIUS,pier);put(blocks,b,-SHAFT_RADIUS,y,i,pier);put(blocks,b,SHAFT_RADIUS,y,i,pier);
        }
        // Both caps are real architecture; looking or falling down cannot reveal the ordinary world.
        for(int x=-SHAFT_RADIUS;x<=SHAFT_RADIUS;x++)for(int z=-SHAFT_RADIUS;z<=SHAFT_RADIUS;z++){
            put(blocks,b,x,TOP+15,z,StairWell.stone(TOP));put(blocks,b,x,LOOP_BOTTOM-1,z,StairWell.stone(LOOP_BOTTOM));
        }
        vault(blocks,b);pilasters(blocks,b);
        for(int y=LOOP_BOTTOM+16;y<TOP;y+=48)for(int i=-SHAFT_RADIUS+1;i<SHAFT_RADIUS;i++){
            put(blocks,b,i,y,-SHAFT_RADIUS+1,stone);put(blocks,b,i,y,SHAFT_RADIUS-1,stone);
            put(blocks,b,-SHAFT_RADIUS+1,y,i,stone);put(blocks,b,SHAFT_RADIUS-1,y,i,stone);
            // 0.4.593: under the course each pilaster widens into a capital, a block to either side.
            if(pierAt(i-1)||pierAt(i+1)){var capital=StairWell.pier(y-1);
                put(blocks,b,i,y-1,-SHAFT_RADIUS+1,capital);put(blocks,b,i,y-1,SHAFT_RADIUS-1,capital);
                put(blocks,b,-SHAFT_RADIUS+1,y-1,i,capital);put(blocks,b,SHAFT_RADIUS-1,y-1,i,capital);}
        }
        // 0.4.652: no lamps on the well's walls (docs/STAIRCASE_JUDGEMENT_0_4_652.md). It is as dark as the novel's stair, the only
        // lights in it are a reader's own, and nothing at a fixed height tells how deep it goes: only a light let fall does that.
        var steps=allSteps(manor);List<BlockPos> descent=staircaseRoute(manor);
        // Full turn platforms are laid first. Flat approach/departure runs share their floor height.
        var hearths=new HashSet<>(StaircaseFire.braziers(manor));
        for(var step:steps)if(Math.abs(step.feet.getX()-b.getX())==STAIR_RADIUS&&Math.abs(step.feet.getZ()-b.getZ())==STAIR_RADIUS){
            var at=step.feet;int sx=Integer.signum(at.getX()-b.getX()),sz=Integer.signum(at.getZ()-b.getZ());
            landing(blocks,at,sx,sz,hearths.contains(at.offset(sx*3,0,sz*3)));
        }
        for(int i=0;i<steps.size();i++){
            var step=steps.get(i);BlockPos at=step.feet;Direction direction=step.direction;
            int x=at.getX()-b.getX(),z=at.getZ()-b.getZ(),y=at.getY()-1;
            boolean drops=i+1<steps.size()&&steps.get(i+1).feet.getY()<at.getY();
            BlockState floor=landingMaterial(at.getY());
            BlockState tread=drops?stairMaterial(at.getY()).defaultBlockState().setValue(StairBlock.FACING,direction.getOpposite()):floor;
            int turnDistance=Math.floorMod(step.index-STAIR_RADIUS,STAIR_RADIUS*2);
            boolean flight=turnDistance>6&&turnDistance<STAIR_RADIUS*2-6;
            for(int width=-STAIR_HALF_WIDTH-1;width<=STAIR_HALF_WIDTH+1;width++){
                int sx=x+(direction.getAxis()==Direction.Axis.Z?width:0),sz=z+(direction.getAxis()==Direction.Axis.X?width:0);
                // 0.4.593: a flight's two outermost columns are its strings, in the well's own stone. The rails stand on them.
                boolean string=flight&&Math.abs(width)==STAIR_HALF_WIDTH+1;
                put(blocks,b,sx,y,sz,string?StairWell.stone(at.getY()):tread);put(blocks,b,sx,y-1,sz,string?StairWell.stone(at.getY()):floor);
            }
            if(flight)for(Direction side:List.of(direction.getClockWise(),direction.getCounterClockWise())){
                int rx=x+side.getStepX()*5,rz=z+side.getStepZ()*5;
                // The entry hall stands on the head of the stair: no rail is laid inside it.
                if(y+1>=TOP-1&&Math.abs(rx)<=HALL_HALF_WIDTH&&rz>=STAIR_RADIUS+2)continue;
                // 0.4.593: where the flight passes a pilaster a pier stands in each rail, so the rails run in bays as the walls do.
                put(blocks,b,rx,y+1,rz,pierAt(direction.getAxis()==Direction.Axis.X?x:z)?StairWell.pier(at.getY()):rail(direction));
            }
            if(flight)tie(blocks,b,x,y,z,direction,at.getY());
        }
        // Sparse loose pages stand on solid corner landings. 0.4.595: the five camps are the nights of the descent (StaircaseFire.NIGHTS);
        // three of them are the abandoned camps that stood on every 31st turn.
        int turn=0;for(var step:steps)if(Math.abs(step.feet.getX()-b.getX())==STAIR_RADIUS&&Math.abs(step.feet.getZ()-b.getZ())==STAIR_RADIUS){
            BlockPos at=step.feet;int sx=Integer.signum(at.getX()-b.getX()),sz=Integer.signum(at.getZ()-b.getZ());
            if(turn%3==1)blocks.put(FinaleRepairs.paper(at,b,turn),NoteSurfaceBlock.state(HouseMarginalia.Thread.POEMS,FinaleRepairs.paperFacing(turn)));
            if(hearths.contains(at.offset(sx*3,0,sz*3)))camp(blocks,at,sx,sz);
            turn++;
        }
        for(var placement:entrancePlan(manor))blocks.put(placement.pos(),placement.block());
        head(blocks,b);
        // The last stair ends in an actual corridor to the preparation chamber.
        BlockPos last=descent.get(descent.size()-1);int lx=last.getX()-b.getX(),lz=last.getZ()-b.getZ();
        // 0.4.653: the causeway is five wide. Its far edge stays where the stair goes on below it; it widens toward the chamber.
        boxFloor(blocks,b,Math.min(lx,0)-GATE_HALF,Math.max(lx,0)+1,lz-1,lz-1+2*GATE_HALF,ARENA-1,stone);
        boxFloor(blocks,b,-GATE_HALF,GATE_HALF,lz,32,ARENA-1,stone);
        for(int xx=-GATE_HALF;xx<=GATE_HALF;xx++)for(int y=ARENA;y<ARENA+GATE_HIGH;y++)for(int zz=26;zz<=SHAFT_RADIUS;zz++)put(blocks,b,xx,y,zz,Blocks.AIR.defaultBlockState());
        // The flight's inner rail opens where the causeway leaves the stair, so a reader steps off the stair onto it instead of
        // over a rail and a pier (they stood there from 0.4.593 to 0.4.652): beside the last two treads, which are level with the
        // causeway, and over the first riser above them. The creature is broader than the two treads, and turns onto the stair up
        // that riser; the rail above it ends at its post.
        for(int zz=lz-1;zz<=lz;zz++)put(blocks,b,lx-STAIR_HALF_WIDTH-1,ARENA,zz,Blocks.AIR.defaultBlockState());
        BlockPos riser=descent.get(descent.size()-2),above=descent.get(descent.size()-3);
        put(blocks,b,riser.getX()-b.getX()-STAIR_HALF_WIDTH-1,riser.getY(),riser.getZ()-b.getZ(),Blocks.AIR.defaultBlockState());
        BlockPos end=b.offset(above.getX()-b.getX()-STAIR_HALF_WIDTH-1,above.getY(),above.getZ()-b.getZ());BlockState rail=blocks.get(end);
        Direction toward=Direction.getNearest(riser.getX()-above.getX(),0,riser.getZ()-above.getZ());
        if(rail!=null&&rail.is(StairWell.BALUSTRADE.get()))blocks.put(end,rail.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(toward),false));
        // The native cell gate is a connected bar plane; its prisoner is staged before commitment.
        boxFloor(blocks,b,-17,17,30,69,ARENA-1,stone);
        for(int y=ARENA;y<ARENA+13;y++)for(int zz=30;zz<=69;zz++){put(blocks,b,-17,y,zz,dark);put(blocks,b,17,y,zz,dark);}
        for(int xx=-17;xx<=17;xx++)for(int y=ARENA;y<ARENA+13;y++){put(blocks,b,xx,y,69,dark);if(Math.abs(xx)>GATE_HALF||y>=ARENA+GATE_HIGH)put(blocks,b,xx,y,30,dark);}
        for(int xx=-17;xx<=17;xx++)for(int zz=30;zz<=69;zz++)put(blocks,b,xx,ARENA+13,zz,dark);
        for(int xx=-6;xx<=6;xx++)for(int y=ARENA;y<ARENA+CELL_HIGH;y++)if(Math.abs(xx)>GATE_HALF||y>=ARENA+GATE_HIGH)put(blocks,b,xx,y,59,Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        for(int zz=59;zz<=69;zz++)for(int y=ARENA;y<ARENA+CELL_HIGH;y++){put(blocks,b,-6,y,zz,stone);put(blocks,b,6,y,zz,stone);}
        for(int xx=-GATE_HALF;xx<=GATE_HALF;xx++)for(int y=ARENA;y<ARENA+GATE_HIGH;y++)put(blocks,b,xx,y,59,cellBars());
        // Darkness at the bottom surrounds narrow, branching physical paths over a deep drop.
        for(var placement:escapeFloorPlan(manor))blocks.put(placement.pos(),placement.block());
        for(int xx=-31;xx<=31;xx++)for(int zz=70;zz<=121;zz++)put(blocks,b,xx,-27,zz,dark);
        for(int y=-26;y<=22;y++)for(int i=-31;i<=31;i++){put(blocks,b,i,y,70,dark);put(blocks,b,i,y,121,dark);}
        for(int y=-26;y<=22;y++)for(int zz=70;zz<=121;zz++){put(blocks,b,-31,y,zz,dark);put(blocks,b,31,y,zz,dark);}
        StaircaseMazes.plan(blocks,b);
        StaircaseWear.decoratePlan(manor,blocks);
        return blocks.entrySet().stream().map(e->new Placement(e.getKey(),e.getValue())).toList();
    }
    /** The exact authored entrance used by the builder and native arrival checks. */
    public static List<Placement> entrancePlan(BlockPos manor){
        var b=base(manor);var blocks=new LinkedHashMap<BlockPos,BlockState>();
        var stone=HouseBlocks.STAIRCASE_STONE.get().defaultBlockState();var dark=Blocks.DEEPSLATE_TILES.defaultBlockState();
        int w=HALL_HALF_WIDTH;
        boxFloor(blocks,b,-w,w,STAIR_RADIUS+1,SHAFT_RADIUS,TOP-1,stone);
        put(blocks,b,0,TOP-1,STAIR_RADIUS,stone);
        for(int y=TOP;y<TOP+4;y++)for(int z=STAIR_RADIUS+2;z<=SHAFT_RADIUS;z++){put(blocks,b,-w,y,z,dark);put(blocks,b,w,y,z,dark);}
        for(int x=-w;x<=w;x++)for(int z=STAIR_RADIUS+2;z<=SHAFT_RADIUS;z++)put(blocks,b,x,TOP+4,z,dark);
        put(blocks,b,0,TOP,STAIR_RADIUS+2,Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH));
        put(blocks,b,0,TOP+1,STAIR_RADIUS+2,Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH).setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
        FinaleRepairs.campPlan(blocks,b);
        return blocks.entrySet().stream().map(e->new Placement(e.getKey(),e.getValue())).toList();
    }
    /**
     * The arrival copy reproduces the source room inside the entry hall. A wide source room has
     * no wall where the hall's sides stand, so the hall's own walls are restored after every copy
     * (never in a cell someone occupies): the shaft is never one step to either side of the door.
     */
    public static void closeHall(ServerLevel level,BlockPos manor){
        BlockPos b=base(manor);var dark=Blocks.DEEPSLATE_TILES.defaultBlockState();
        for(int z=STAIR_RADIUS+2;z<=SHAFT_RADIUS;z++)for(int y=TOP;y<TOP+4;y++)for(int x:new int[]{-HALL_HALF_WIDTH,HALL_HALF_WIDTH}){
            var at=b.offset(x,y,z);
            if(!level.getBlockState(at).getCollisionShape(level,at).isEmpty())continue;
            if(level.players().stream().anyMatch(p->p.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(at))))continue;
            level.setBlock(at,dark,FLAGS);
        }
    }
    // ------------------------------------------------------------------------------------------------ 0.4.593
    // The stair is carried by the well (docs/GREAT_STAIRCASE_0_4_593.md). Nothing here changes a height, a tread or the route.
    /** Where a pier stands along a wall: every twelve blocks, six either side of the wall's middle, so none stands in a doorway. */
    public static boolean pierAt(int along){return Math.abs(along)<=30&&Math.floorMod(along+6,12)==0;}
    /** The blocks from the stair's outer edge to the wall's face: a flight's ties and a landing's margin lie in them. */
    public static final int GAP_FROM=STAIR_RADIUS+STAIR_HALF_WIDTH+2,FACE=SHAFT_RADIUS-1;
    /** Each pier stands a block proud of its wall for the well's whole height, as a pilaster. */
    private static void pilasters(Map<BlockPos,BlockState> plan,BlockPos b){
        for(int y=LOOP_BOTTOM;y<=TOP+14;y++){var pier=StairWell.pier(y);
            for(int i=-30;i<=30;i+=12){
                put(plan,b,i,y,-FACE,pier);put(plan,b,-FACE,y,i,pier);put(plan,b,FACE,y,i,pier);
                // The preparation chamber's anteroom lies against the south wall's face at the cell's level.
                if(Math.abs(i)>17||y<ARENA-1||y>ARENA+13)put(plan,b,i,y,FACE,pier);
            }
        }
    }
    /** The cap springs from the walls in three corbelled courses, and a rib crosses it from each pilaster to the one facing it. */
    private static void vault(Map<BlockPos,BlockState> plan,BlockPos b){
        var stone=StairWell.stone(TOP);var rib=StairWell.pier(TOP);
        for(int course=1;course<=3;course++)for(int x=-FACE;x<=FACE;x++)for(int z=-FACE;z<=FACE;z++)
            if(Math.max(Math.abs(x),Math.abs(z))>FACE-(4-course))put(plan,b,x,TOP+15-course,z,stone);
        for(int i=-30;i<=30;i+=12)for(int w=-30;w<=30;w++){put(plan,b,i,TOP+14,w,rib);put(plan,b,w,TOP+14,i,rib);}
    }
    /**
     * A corner landing, whole. It fills its corner of the well from six blocks inside the turn to the faces of the two walls, so it
     * rests on them: two corbelled courses run under its margin along each wall. Its rails stand only where it meets the well:
     * a newel either side of each flight (nine clear blocks between them; 0.4.652: the two at the inner corner only as high as the
     * rail), the rail turning the inner corner between the two nearest, and a rail from each outer newel to the pilaster at the wall. u runs out toward one wall and v toward the other,
     * from the turn's own step.
     */
    private static void landing(Map<BlockPos,BlockState> plan,BlockPos at,int sx,int sz,boolean hearth){
        var floor=landingMaterial(at.getY());var basalt=Blocks.POLISHED_BASALT.defaultBlockState();
        var stone=StairWell.stone(at.getY());var post=StairWell.pier(at.getY());int edge=FACE-STAIR_RADIUS;
        for(int u=-6;u<=edge;u++)for(int v=-6;v<=edge;v++){
            boolean frame=Math.abs(u)==6&&v<=6||Math.abs(v)==6&&u<=6,margin=u>6||v>6;
            plan.put(at.offset(sx*u,-1,sz*v),frame?basalt:floor);plan.put(at.offset(sx*u,-2,sz*v),margin?stone:floor);
            if(margin&&Math.max(u,v)>=edge-1)plan.put(at.offset(sx*u,-3,sz*v),stone);
            if(margin&&Math.max(u,v)>=edge)plan.put(at.offset(sx*u,-4,sz*v),stone);
        }
        // A hearthstone under a fire: the five camps.
        if(hearth)for(int u=2;u<=4;u++)for(int v=2;v<=4;v++)plan.put(at.offset(sx*u,-1,sz*v),basalt);
        // 0.4.652: the two newels at the inner corner stand only as high as the rail, so a reader can lean over the corner into the
        // well (StaircaseLean.corner); the outer two stand two blocks high, as 0.4.593 built them.
        for(int w:new int[]{-5,5})for(int h=0;h<(w<0?1:2);h++){plan.put(at.offset(sx*-6,h,sz*w),post);plan.put(at.offset(sx*w,h,sz*-6),post);}
        plan.put(at.offset(sx*-6,0,sz*-6),StairWell.BALUSTRADE.get().defaultBlockState()
                .setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(sx>0?Direction.EAST:Direction.WEST),true).setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(sz>0?Direction.SOUTH:Direction.NORTH),true));
        for(int w=6;w<edge;w++){plan.put(at.offset(sx*-6,0,sz*w),rail(Direction.SOUTH));plan.put(at.offset(sx*w,0,sz*-6),rail(Direction.EAST));}
    }
    /**
     * 0.4.595: a night's camp on its landing. The hearth is cold until a reader feeds it; a bedroll lies either side of it, out
     * toward each wall, feet to the fire. Both lie clear of the walk from one flight to the next.
     */
    private static void camp(Map<BlockPos,BlockState> plan,BlockPos at,int sx,int sz){
        plan.put(at.offset(sx*3,0,sz*3),Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT,false));
        WovenRugBlock.lay((rel,s)->plan.put(at.offset(rel),s),WovenRugBlock.Weave.LANDING_BROWN,Math.min(sx*6,sx*7),0,sz*3,Math.max(sx*6,sx*7),sz*3);
        WovenRugBlock.lay((rel,s)->plan.put(at.offset(rel),s),WovenRugBlock.Weave.LANDING_GREEN,sx*3,0,Math.min(sz*6,sz*7),sx*3,Math.max(sz*6,sz*7));
    }
    /**
     * Where a flight passes a pilaster a stone tie crosses from its string to the wall: as high as the rail (behind the rail's
     * pier), down through the string, on a stepped corbel. x, y and z are the step's own tread; feet is the height its stone is
     * banded by.
     */
    private static void tie(Map<BlockPos,BlockState> plan,BlockPos b,int x,int y,int z,Direction direction,int feet){
        boolean alongX=direction.getAxis()==Direction.Axis.X;if(!pierAt(alongX?x:z))return;
        int out=Integer.signum(alongX?z:x);var stone=StairWell.stone(feet);
        for(int r=GAP_FROM;r<FACE;r++){int tx=alongX?x:out*r,tz=alongX?out*r:z;
            put(plan,b,tx,y+1,tz,stone);put(plan,b,tx,y,tz,stone);put(plan,b,tx,y-1,tz,stone);
            if(r>GAP_FROM)put(plan,b,tx,y-2,tz,stone);
            if(r>GAP_FROM+1)put(plan,b,tx,y-3,tz,stone);
        }
    }
    /**
     * The head of the stair. Its first row ended in open air north of the camp's walkway. A strip of stone a block wide now
     * closes that end: a post where the walkway's rail stops, a post at the corner the stair's own north rail starts from,
     * and a rail between them. The first row itself stays clear from the door to its north rail.
     */
    private static void head(Map<BlockPos,BlockState> plan,BlockPos b){
        var post=StairWell.pier(TOP);var stone=StairWell.stone(TOP);int north=STAIR_RADIUS-STAIR_HALF_WIDTH-1,walk=STAIR_RADIUS-2;
        for(int z=north;z<walk;z++){put(plan,b,-1,TOP-1,z,stone);put(plan,b,-1,TOP-2,z,stone);}
        for(int h=0;h<2;h++){put(plan,b,-1,TOP+h,north,post);put(plan,b,-1,TOP+h,walk,post);}
        for(int z=north+1;z<walk;z++)put(plan,b,-1,TOP,z,rail(Direction.SOUTH));
    }
    private static int depthBand(int y){return Math.floorMod((TOP-y)/128,4);}
    private static BlockState landingMaterial(int y){return switch(depthBand(y)){
        case 1->Blocks.TUFF_BRICKS.defaultBlockState();case 2->Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        case 3->Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();default->HouseBlocks.STAIRCASE_STONE.get().defaultBlockState();};}
    private static Block stairMaterial(int y){return switch(depthBand(y)){
        case 1->Blocks.TUFF_BRICK_STAIRS;case 2->Blocks.DEEPSLATE_BRICK_STAIRS;
        case 3->Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;default->HouseBlocks.STAIRCASE_STAIRS.get();};}
    /** 0.4.376: the landings' and flights' rails are the well's own balustrade (iron bars underneath). */
    private static BlockState rail(Direction along){var s=StairWell.BALUSTRADE.get().defaultBlockState();return along.getAxis()==Direction.Axis.X
        ?s.setValue(BlockStateProperties.EAST,true).setValue(BlockStateProperties.WEST,true)
        :s.setValue(BlockStateProperties.NORTH,true).setValue(BlockStateProperties.SOUTH,true);}
    private static void put(Map<BlockPos,BlockState> plan,BlockPos base,int x,int y,int z,BlockState block){plan.put(base.offset(x,y,z),block);}
    private static void clearVolume(Map<BlockPos,BlockState> plan,BlockPos b,int minX,int maxX,int minY,int maxY,int minZ,int maxZ){
        BlockState air=Blocks.AIR.defaultBlockState();for(int y=minY;y<=maxY;y++)for(int z=minZ;z<=maxZ;z++)for(int x=minX;x<=maxX;x++)put(plan,b,x,y,z,air);
    }
    private static void boxFloor(Map<BlockPos,BlockState> plan,BlockPos b,int minX,int maxX,int minZ,int maxZ,int y,BlockState block){
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)put(plan,b,x,y,z,block);
    }
    private static void furnish(ServerLevel level,BlockPos manor) {
        BlockPos b=base(manor), barrel=b.offset(-10,ARENA,39);
        level.setBlock(barrel,Blocks.BARREL.defaultBlockState(),FLAGS);
        if(level.getBlockEntity(barrel) instanceof BarrelBlockEntity chest){
            chest.setItem(1,HouseWriting.book("Holloway's last survey","Holloway",HouseWriting.WritingStyle.PLAIN,
                    List.of("The rush is straight. Face it. Raise the shield before it reaches you.\n\nWhen it stops, there is only a moment.",
                    "A copy has the weight and the edge. It has never been used.\n\nBring the thing your hand remembers. Ask the old man if you cannot tell.")));chest.setChanged();
        }
        stand(level,manor);
        lightArchitecture(level,manor);
    }
    /** The stand before the cell, with the play on it. */
    public static void stand(ServerLevel level,BlockPos manor) {
        BlockPos lectern=lectern(manor);level.setBlock(lectern,Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.HAS_BOOK,true),FLAGS);
        if(level.getBlockEntity(lectern) instanceof LecternBlockEntity desk){desk.setBook(play());desk.setChanged();}
    }
    static ItemStack play() {
            Component page=Component.literal("A PLAY WITHOUT AN AUDIENCE\n\nTHE PRISONER: They draw a monster so that nobody will ask who locked the door.\n\nTHE KEEPER: ")
                    .append(Component.literal("There is no one inside.").withStyle(s->s.withColor(0xA52A2A).withStrikethrough(true)))
                    .append(Component.literal("\n\n[A sound from the other side. The line is struck out again.]").withStyle(s->s.withColor(0xA52A2A)));
            return HouseWriting.book("The prisoner","Zampano",List.of(page));
    }
    /** Remove only the untouched old authored shortcut. Held rewards and deposited custom shields survive. */
    public static void retirePreparationShield(ServerLevel level,BlockPos manor){
        var data=LabyrinthData.get(level.getServer());var state=data.state(STATE);String key="ShieldEncounter:"+manor.asLong();
        var barrel=base(manor).offset(-10,ARENA,39);
        // 0.4.826: the end of a carve asks this too, from wherever the builder was. Ground that is not there is left alone: the finale's
        // own preparation asks again before anybody comes.
        if(state.getBoolean(key)||!Chunks.here(level,barrel))return;
        if(level.getBlockEntity(barrel) instanceof BarrelBlockEntity cache){
            var item=cache.getItem(0);if(item.getCount()==1&&ItemStack.isSameItemSameComponents(item,new ItemStack(Items.SHIELD))){cache.setItem(0,ItemStack.EMPTY);cache.setChanged();}
            state.putBoolean(key,true);data.setState(STATE,state);
        }
    }
    private static void lightArchitecture(ServerLevel level,BlockPos manor){
        BlockPos b=base(manor);
        // Sparse practical light; chains give every fixture a real attachment. 0.4.660: the chamber's two hang at the cell's gate, so
        // what a reader sees lit at the foot of the stair is the bars (they hung by the chamber's side walls until then).
        var lamps=new ArrayList<BlockPos>();lamps.add(b.offset(0,TOP+2,30));lamps.addAll(gateLamps(manor));
        for(BlockPos lamp:lamps){
            level.setBlock(lamp,Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),FLAGS);
            int ceiling=lamp.getY()>TOP?TOP+4:ARENA+13;
            for(int y=lamp.getY()+1;y<ceiling;y++)level.setBlock(new BlockPos(lamp.getX(),y,lamp.getZ()),Blocks.CHAIN.defaultBlockState(),FLAGS);
        }
        level.setBlock(exitLight(manor),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,10),FLAGS);
    }
    public static void seal(ServerLevel level,BlockPos manor,boolean closed) {
        BlockPos b=base(manor);for(int x=-GATE_HALF;x<=GATE_HALF;x++)for(int y=ARENA;y<ARENA+GATE_HIGH;y++)
            level.setBlock(b.offset(x,y,29),(closed?Blocks.DEEPSLATE_TILES:Blocks.AIR).defaultBlockState(),FLAGS);
    }
    public static void openCell(ServerLevel level,BlockPos manor) {
        BlockPos door=cell(manor);for(int x=-GATE_HALF;x<=GATE_HALF;x++)for(int y=0;y<GATE_HIGH;y++)level.setBlock(door.offset(x,y,0),Blocks.AIR.defaultBlockState(),FLAGS);
    }
    private static BlockState cellBars(){return Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.EAST,true).setValue(BlockStateProperties.WEST,true);}
    private static void connectCell(ServerLevel level,BlockPos manor){
        var d=LabyrinthData.get(level.getServer());var s=d.state(STATE);if(s.getBoolean("ConnectedCellBars"))return;
        var cell=cell(manor);for(int x=-GATE_HALF;x<=GATE_HALF;x++)for(int y=0;y<GATE_HIGH;y++){var at=cell.offset(x,y,0);if(level.getBlockState(at).is(Blocks.IRON_BARS))level.setBlock(at,cellBars(),FLAGS);}
        s.putBoolean("ConnectedCellBars",true);d.setState(STATE,s);
    }
    /** The cell's one door (0.4.84), in its back wall: there only while someone killed in the fight wakes inside. */
    public static BlockPos cellDoor(BlockPos manor){return base(manor).offset(0,ARENA,69);}
    /** Where the one killed in the fight wakes: the middle of the cell, facing the bars. */
    public static Vec3 cellSpot(BlockPos manor){return Vec3.atBottomCenterOf(base(manor).offset(0,ARENA,64));}
    public static boolean inCell(BlockPos manor,Vec3 at){BlockPos b=base(manor);double x=at.x-b.getX(),y=at.y-b.getY(),z=at.z-b.getZ();return x>-5.2&&x<6.2&&z>59.8&&z<69.2&&y>=ARENA-.5&&y<ARENA+CELL_HIGH;}
    public static void placeCellDoor(ServerLevel level,BlockPos manor){
        BlockPos door=cellDoor(manor);if(level.getBlockState(door).is(Blocks.IRON_DOOR))return;
        var lower=Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH).setValue(DoorBlock.OPEN,false).setValue(DoorBlock.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER);
        level.setBlock(door,lower,FLAGS);level.setBlock(door.above(),lower.setValue(DoorBlock.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),FLAGS);
    }
    /** Once nobody is left inside, the door goes back to wall, so the cell is as every other reader finds it. */
    public static void removeCellDoor(ServerLevel level,BlockPos manor){
        BlockPos door=cellDoor(manor);
        for(BlockPos at:List.of(door,door.above()))if(level.getBlockState(at).is(Blocks.IRON_DOOR))level.setBlock(at,Blocks.DEEPSLATE_TILES.defaultBlockState(),FLAGS);
    }
    public static void closeCell(ServerLevel level,BlockPos manor){
        BlockPos door=cell(manor);for(int x=-GATE_HALF;x<=GATE_HALF;x++)for(int y=0;y<GATE_HIGH;y++)level.setBlock(door.offset(x,y,0),cellBars(),FLAGS);
    }
    public static void clearAll(){RoomsInTheWell.clear();StaircaseLeaves.clearCache();StaircaseFire.clearCache();PLANS.clear();routeOrigin=null;stepsCache=null;fullCache=null;descentCache=null;continuationCache=null;}
}
