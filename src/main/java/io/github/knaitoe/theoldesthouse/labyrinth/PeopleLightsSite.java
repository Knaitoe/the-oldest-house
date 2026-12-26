package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.Vec3;
import static io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.Kind.*;

/**
 * 0.4.253, After the People Lights Have Gone Off (docs/PEOPLE_LIGHTS_0_4_253.md): the house Stan built, narrow and tall on its
 * craggy lot, built whole. Every position is relative to the base; north is into the house.
 * <p>
 * The reader comes in on the front walk (z -1 to -3, standing at 0, the yard a step down either side) to the front door at (0,0,-4),
 * with coloured glass either side of it. Inside, the ground floor stands at 0: the foyer's large tiles (x -2 to 1, z -5 to -11) open
 * on the living room's boards (x 2 to 6), both under one tall well that reaches the roof. The stair climbs the west side (x -4 to -3,
 * treads z -6 to -10) from the newel post at (-2,0,-6) to the landing at z -11. North of the well: the hall (x -2 to 0, z -12 to -19,
 * its runner down x -1), the kitchen (x 1 to 6, z -12 to -18, small tiles, the table and the tall counters, the side door east to the
 * garage), the bedroom (x -6 to 0, z -20 to -25) and Kelly's bathroom (x 1 to 6, z -20 to -25). The study stands at 5 over the north
 * half (x -2 to 6, z -12 to -18), Mark's desk facing its rail over the well at z -12; the spare chair waits by the stair head. The
 * loft stands at 10 under the roof, its ledge at z -12 over the foyer now behind a rail Stan built, a ladder up from the study's
 * storeroom. The garage (x 9 to 14, z -10 to -20) stands a step lower, at -1, its ramp up to the side door; its door opens south
 * onto the driveway (x 9 to 14, z -1 to -9), where Stan parks.
 * <p>
 * 0.4.817 (docs/PEOPLE_LIGHTS_0_4_817.md, the reader is Mark): the same footprint has an unfinished state for the prologue
 * ({@link #unfinish}): plywood where every plaster wall will be, no interior doors, sawdust on the foyer's concrete, Kelly's toilet
 * without its wall, the loft's edge open with no rail, the newel without its finial, the air mattress, the drinks with straws and the
 * chicken bucket on the loft, the car on the drive with its headlights on. {@link #finish} puts the finished house back around the
 * readers, with the two wheelchairs. The finished house also has the bedroom window ({@link #WINDOW}), shut until the last morning
 * opens it onto the yard for a Mark who cannot stand; Stan's truck on the drive when he is here; the blood streaks on the night's
 * tile; and Stan's check on the kitchen table, the room's source, from the first finished morning.
 */
public final class PeopleLightsSite {
    private PeopleLightsSite(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.PEOPLE_LIGHTS;
    /** The standing levels: the ground floor, the study, the loft; the yard, the garage and the driveway a step down. */
    public static final int GROUND=0,STUDY=5,LOFT=10,YARD=-1;
    /** Stan's offer on the kitchen table (the source); the house's book of the night on the hall table is the account (the ending). */
    public static final BlockPos OFFER_AT=new BlockPos(3,1,-14),ENDING=new BlockPos(-2,1,-13);
    /** The table (three long, z -13 to -15) and its places: Kelly's at the north end (her chair), Mark's and the guest's either side; the cards are dealt on its north end, the case set at its south end. */
    public static final BlockPos TABLE=new BlockPos(3,0,-15),CASE_DOWN=new BlockPos(3,1,-13),BED_CHAIR=new BlockPos(-5,0,-24),KELLY_PLACE=new BlockPos(3,0,-16),MARK_SEAT=new BlockPos(2,0,-15),GUEST_SEAT=new BlockPos(4,0,-15);
    /** Mark's desk and chair, facing the rail; his work case on the desk. */
    public static final BlockPos DESK=new BlockPos(2,STUDY,-13),DESK_CHAIR=new BlockPos(2,STUDY,-14),CASE_AT=new BlockPos(3,STUDY+1,-13);
    /** The sofa, and where Kelly's chair waits beside it when she is on it. */
    public static final BlockPos SOFA=new BlockPos(6,0,-8),SOFA_B=new BlockPos(6,0,-9),CHAIR_BY_SOFA=new BlockPos(5,0,-10);
    /** Where Kelly sits on the floor beside the sofa, with the cushion she asks for. */
    public static final BlockPos FLOOR_SPOT=new BlockPos(5,0,-7);
    /** The newel post, and the spot on the foyer floor where she fell. */
    public static final BlockPos NEWEL=new BlockPos(-2,0,-6),FELL=new BlockPos(-1,0,-7);
    /** The bathroom mirror, hung where Stan put it; the bathroom's door from the kitchen. */
    public static final BlockPos MIRROR=new BlockPos(4,1,-25),BATH_DOOR=new BlockPos(3,0,-19);
    /** The bedroom door at the hall's end, and the bed. */
    public static final BlockPos BEDROOM_DOOR=new BlockPos(-1,0,-20),BED=new BlockPos(-4,0,-25);
    /** The spare chair, at the stair head upstairs. */
    public static final BlockPos SPARE_CHAIR=new BlockPos(-3,STUDY,-13);
    /** The kitchen phone on the wall by the table. */
    public static final BlockPos PHONE_AT=new BlockPos(6,1,-12);
    /** The lamp by the sofa, which can be turned on in the night; the lamp by the hall's end. */
    public static final BlockPos LAMP=new BlockPos(6,0,-10),HALL_LAMP=new BlockPos(0,0,-19);
    /** Where the likeness stands, a step back from the loft rail above the foyer. */
    public static final BlockPos LIKENESS_AT=new BlockPos(-1,LOFT,-13);
    /** The side door to the garage, the foot of the ramp, the garage door and the driveway where Stan waits. */
    public static final BlockPos SIDE_DOOR=new BlockPos(7,0,-16),RAMP_FOOT=new BlockPos(10,YARD,-16),GARAGE_OUT=new BlockPos(11,YARD,-8),APRON=new BlockPos(11,YARD,-4);
    /** The front door. */
    public static final BlockPos FRONT_DOOR=new BlockPos(0,0,-4);
    /** 0.4.817, the prologue's loft: the air mattress, where the chicken bucket stands first and where it stands as the railing, the drinks with straws. */
    public static final BlockPos MATTRESS=new BlockPos(0,LOFT,-14),BUCKET_AT=new BlockPos(-1,LOFT,-16),BUCKET_EDGE=new BlockPos(0,LOFT,-12);
    public static final List<BlockPos> CUPS=List.of(new BlockPos(2,LOFT,-14),new BlockPos(2,LOFT,-15),new BlockPos(-2,LOFT,-15));
    /** The bedroom window in the west wall (its opening is x -7 and -8, y 0 to 2, z -22), the porch before the front door, the deer at the lot's edge, the car and the truck on the drive. */
    public static final BlockPos WINDOW=new BlockPos(-7,0,-22),PORCH=new BlockPos(1,0,-2),DEER_AT=new BlockPos(15,YARD,-3),CAR_AT=new BlockPos(13,YARD,-7);
    /** Where her thighs leave streaks on the foyer's tile in the night, and the three bits of maintenance: the hinge screws on the kitchen's side door (its upper half; the lower half answers too), the sump float in the garage's corner, the flange behind her toilet. */
    public static final List<BlockPos> STREAKS=List.of(new BlockPos(-1,0,-9),new BlockPos(0,0,-7),new BlockPos(-1,0,-11));
    public static final List<BlockPos> MAINTENANCE=List.of(new BlockPos(7,1,-16),new BlockPos(14,YARD,-19),new BlockPos(2,0,-24));
    /** The lamp on the loft in the prologue, the one window lit high up; where the rolled runner lies in the garage once carried out; Mark's tub upstairs, his shower. */
    public static final BlockPos LOFT_LAMP=new BlockPos(-3,LOFT,-13),RUNNER_STORED=new BlockPos(11,YARD,-19),MARK_TUB=new BlockPos(-6,STUDY,-22);
    /** The way on into the halls: a door in the garage's back wall. */
    public static final int WAY_X=12,WAY_Z=-21;
    /** The hall runner's cells, down x -1. */
    public static final List<BlockPos> RUNNER_CELLS;
    static{var cells=new java.util.ArrayList<BlockPos>();for(int z=-12;z>=-19;z--)cells.add(new BlockPos(-1,0,z));RUNNER_CELLS=List.copyOf(cells);}
    /**
     * Kelly's round in her sleep: from the bedroom door down the hall, into the foyer to the newel post, round it and back the other
     * side of the hall, and again.
     */
    public static final List<Vec3> ROUND=List.of(new Vec3(-.5,0,-18.5),new Vec3(-.5,0,-12.5),new Vec3(-.6,0,-8.2),new Vec3(-.9,0,-5.6),
        new Vec3(.2,0,-6.8),new Vec3(.5,0,-10.5),new Vec3(-.2,0,-12.5),new Vec3(-.5,0,-18.5));
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;

    /** The floor under a ground-floor position, by what it is made of: the foyer's tile, the living room's boards, the kitchen's tile, the runner. */
    public enum Floor {TILE,WOOD,KITCHEN,RUNNER,OTHER}
    public static Floor floor(ServerLevel l,BlockPos b,Vec3 rel){
        var at=b.offset((int)Math.floor(rel.x),0,(int)Math.floor(rel.z));
        if(PeopleLightsBlock.is(l.getBlockState(at),RUNNER)&&l.getBlockState(at).getValue(PeopleLightsBlock.STAGE)==0)return Floor.RUNNER;
        var under=l.getBlockState(at.below());
        if(under.is(mat("tile_large").getBlock()))return Floor.TILE;
        if(under.is(mat("boards").getBlock()))return Floor.WOOD;
        if(under.is(mat("tile_small").getBlock())||under.is(mat("bath_tile_b").getBlock()))return Floor.KITCHEN;
        return Floor.OTHER;
    }
    public static boolean inside(Vec3 r){return r.x>=-16&&r.x<18&&r.z>=-31&&r.z<.5&&r.y>=-3&&r.y<16;}
    /** Inside the house itself (not the yard, the garage or the driveway). */
    public static boolean inHouse(Vec3 r){return r.x>=-6.5&&r.x<7&&r.z>=-26&&r.z<-4&&r.y>=-.5&&r.y<14;}
    public static boolean groundFloor(Vec3 r){return inHouse(r)&&r.y<STUDY-1;}
    public static boolean upstairs(Vec3 r){return inHouse(r)&&r.y>=STUDY-1;}
    /** The driveway apron, out past the garage door. */
    public static boolean onApron(Vec3 r){return r.x>=8.5&&r.x<15&&r.z>=-9&&r.z<0&&r.y<GROUND;}
    /** Somewhere on the ground floor that looks up the well at the loft rail. */
    public static boolean underWell(Vec3 r){return groundFloor(r)&&r.x>=-2.5&&r.x<7&&r.z>=-11.5&&r.z<-4.5;}
    /** 0.4.817: the loft, the study, the stair, the lip of the stair at the study's edge, the porch. */
    public static boolean onLoft(Vec3 r){return inHouse(r)&&r.y>=LOFT-1.5;}
    public static boolean onStudy(Vec3 r){return inHouse(r)&&r.y>=STUDY-1&&r.y<LOFT-1.5;}
    public static boolean onStair(Vec3 r){return r.x>=-4.5&&r.x<-2.5&&r.z<=-5.5&&r.z>-11&&r.y>=0&&r.y<STUDY;}
    public static boolean atLip(Vec3 r){return onStudy(r)&&r.x>=-4.5&&r.x<-2.5&&r.z>-11.6&&r.z<=-10.5;}
    public static boolean onPorch(Vec3 r){return r.x>=-2.5&&r.x<3&&r.z>-3.5&&r.z<-.5&&r.y>=-.5&&r.y<2;}

    static BlockState mat(String name){return PeopleLightsRegistry.material(name).defaultBlockState();}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){for(int x=Math.min(x0,x1);x<=Math.max(x0,x1);x++)for(int y=Math.min(y0,y1);y<=Math.max(y0,y1);y++)for(int z=Math.min(z0,z1);z<=Math.max(z0,z1);z++)set(l,b,x,y,z,s);}
    static void door(ServerLevel l,BlockPos b,int x,int y,int z,Block door,Direction facing,boolean open){
        var s=door.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.OPEN,open).setValue(DoorBlock.HINGE,DoorHingeSide.LEFT);
        set(l,b,x,y,z,s.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));set(l,b,x,y+1,z,s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    /**
     * The review's art pass: a window through the two-block wall, its sash in the outer block (shutters beside it, or not) and its
     * reveal and casing in the inner, lower and upper; inner is the room's block, out the way the window looks.
     */
    static void glazed(ServerLevel l,BlockPos b,int x,int y,int z,Direction out,boolean shutters){
        for(int i=0;i<2;i++){set(l,b,x,y+i,z,fit(WINDOW_INNER,out,i));set(l,b,x+out.getStepX(),y+i,z+out.getStepZ(),fit(shutters?SHUTTERS:PeopleLightsBlock.Kind.WINDOW,out,i));}
    }

    static BlockState fit(PeopleLightsBlock.Kind kind,Direction facing,int stage){return PeopleLightsBlock.of(kind,facing,stage);}
    static BlockState fit(PeopleLightsBlock.Kind kind,Direction facing){return PeopleLightsBlock.of(kind,facing,0);}
    /** The invisible body of a vehicle's or the bed's other cells (stage 0 a vehicle's height, 2 the bed's). */
    static BlockState solid(int stage){return PeopleLightsBlock.of(SOLID,Direction.NORTH,stage);}

    /**
     * 0.4.822: the house rebuilt with its own furnishings (PeopleLightsBlock, drawn by tools/draw_people_lights_art.py; nothing is
     * borrowed from another house). The gate in the hedge at the lot's edge is the House's door; the stair runs against the west
     * wall with a banister down its open side; the kitchen is an L of counters with the sink under its cabinets, the table under a
     * pendant hung from the ground floor's ceiling; nothing hangs in the open well.
     * <p>
     * 0.4.823 (the owner's notes on the build): a pitched roof under the night instead of a flat lid; corner boards; windows on every
     * side but the kitchen's, which backs onto the garage; drywall ceilings under the study's carpet and the loft's boards; the
     * spruce down both sides of the lot (since 0.4.839 a growth of it, and a gate across the drive); a closet behind Mark's bathroom and one off the hall, each with its door; the desk turned
     * to its chair. The furnishings are laid by {@link #furnish}, so the finished house gets all of them back after the prologue.
     */
    public static void build(ServerLevel l,BlockPos b){
        var air=Blocks.AIR.defaultBlockState();var night=Blocks.BLACK_CONCRETE.defaultBlockState();var siding=mat("siding");var plaster=mat("plaster");var trim=mat("trim");
        var leaves=Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
        // The night round the lot: dark earth under a dark sky, the lot's edge in spruce.
        box(l,b,-16,-3,-31,17,15,0,night);box(l,b,-15,-2,-30,16,14,-1,air);
        box(l,b,-15,-3,-30,16,-3,-1,Blocks.DIRT.defaultBlockState());box(l,b,-15,-2,-30,16,-2,-1,Blocks.GRASS_BLOCK.defaultBlockState());
        // The gate: a clipped hedge along the lot's front edge, an arbor over the walk, and the House's door in a frame of spruce posts.
        // 0.4.839: the drive has its own gate, shut, between two posts (the hedge had been carried on across its end).
        box(l,b,-15,-1,-1,-3,2,-1,leaves);box(l,b,3,-1,-1,7,2,-1,leaves);box(l,b,16,-1,-1,16,2,-1,leaves);box(l,b,-3,-1,0,-2,2,0,leaves);box(l,b,2,-1,0,3,2,0,leaves);
        var post=Blocks.SPRUCE_LOG.defaultBlockState();
        for(int x:new int[]{-1,1})box(l,b,x,-1,0,x,2,0,post);
        box(l,b,-1,2,0,1,2,0,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X));
        for(int x:new int[]{-2,2})box(l,b,x,0,-1,x,2,-1,Blocks.SPRUCE_FENCE.defaultBlockState());
        box(l,b,-2,3,-1,2,3,0,Blocks.SPRUCE_SLAB.defaultBlockState());
        // The lantern hangs from the arbor above head height, clear of anyone walking under it.
        set(l,b,0,2,-1,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        // The front walk from the gate to the porch, a step up from the yard.
        box(l,b,-1,-2,-3,1,-1,-1,mat("drive"));box(l,b,-1,-1,0,1,-1,0,mat("drive"));
        for(int x:new int[]{-2,2})for(int z=-3;z<=-2;z++)set(l,b,x,-1,z,Blocks.SPRUCE_SLAB.defaultBlockState());
        // The driveway and the garage's apron, a step down, from the gate at the yard's edge to the garage door.
        box(l,b,9,-2,-9,14,-2,-1,mat("drive"));
        for(int x:new int[]{8,15}){box(l,b,x,-1,-1,x,1,-1,post);set(l,b,x,2,-1,Blocks.SPRUCE_SLAB.defaultBlockState());}
        for(int i=0;i<3;i++){set(l,b,9+i,-1,-1,fit(DRIVE_GATE,Direction.NORTH,i));set(l,b,14-i,-1,-1,fit(DRIVE_GATE,Direction.SOUTH,i));}
        // The house's shell: siding outside, painted drywall inside, up to the eaves at 10; the review's art pass: a poured foundation
        // course at -1, corner boards up the four corners, the fascia along the top course under the eaves.
        box(l,b,-8,-1,-27,8,10,-3,siding);box(l,b,-7,-1,-26,7,10,-4,plaster);box(l,b,-6,0,-25,6,10,-5,air);
        box(l,b,-8,-1,-27,8,-1,-27,mat("foundation"));box(l,b,-8,-1,-3,8,-1,-3,mat("foundation"));for(int x:new int[]{-8,8})box(l,b,x,-1,-26,x,-1,-4,mat("foundation"));
        for(int x:new int[]{-8,8}){for(int z:new int[]{-27,-3})box(l,b,x,0,z,x,10,z,mat("corner"));box(l,b,x,10,-26,x,10,-4,mat("fascia"));}
        // 0.4.823: the roof, pitched front to back: shingles stepping up from the eaves (11, overhanging a block all round) to the ridge
        // (14), the gable ends in siding, the slope lined in drywall over the loft. The review's art pass: the slope laid in the
        // shingle's own stairs and slabs in half steps under the night (a slab at the eave, the stairs' ends the rakes' fascia, their
        // undersides soffit), full shingle only along the ridge; a gutter under each eave, its downspouts at the corners.
        var stairs=PeopleLightsRegistry.SHINGLE_STAIRS.get().defaultBlockState();var slab=PeopleLightsRegistry.SHINGLE_SLAB.get().defaultBlockState();
        for(int x=-9;x<=9;x++){int ax=Math.abs(x),top=ax>=8?11:ax==7?12:ax>=5?13:14;
            box(l,b,x,top,-28,x,top,-2,ax<=2?mat("shingle"):ax==9||ax==6||ax==4?slab:stairs.setValue(StairBlock.FACING,x>0?Direction.WEST:Direction.EAST));
            if(ax<=7){box(l,b,x,11,-27,x,top-1,-27,siding);box(l,b,x,11,-3,x,top-1,-3,siding);box(l,b,x,11,-26,x,top-1,-4,plaster);}
            if(ax<=6&&top-2>=11)box(l,b,x,11,-25,x,top-2,-5,air);}
        for(int x:new int[]{-9,9}){var out=x>0?Direction.EAST:Direction.WEST;
            for(int z=-26;z<=-4;z++)set(l,b,x,10,z,fit(GUTTER,out,0));
            for(int z:new int[]{-27,-3}){set(l,b,x,10,z,fit(GUTTER,out,1));box(l,b,x,-1,z,x,9,z,fit(GUTTER,out,2));}}
        // The front door's recess opened to the walk, so the coloured glass either side of it shows from the porch; the lantern beside
        // it, lit; a vented soffit and a shingle hood over the step.
        box(l,b,-1,0,-3,1,2,-3,air);box(l,b,-1,-1,-3,1,-1,-3,mat("drive"));
        set(l,b,2,1,-2,fit(PORCH_LIGHT,Direction.SOUTH,1));box(l,b,-2,3,-2,2,3,-2,mat("soffit"));box(l,b,-2,4,-2,2,4,-2,slab);
        floors(l,b);
        // Ground-floor walls: the hall's sides, the kitchen's back to the bathroom, the bedroom's front, the bathroom's side; the space
        // west of the stair closed in, so the stair runs against a wall.
        box(l,b,-3,0,-19,-3,3,-12,plaster);box(l,b,-6,0,-19,-4,3,-19,plaster);
        box(l,b,1,0,-19,6,3,-19,plaster);box(l,b,-6,0,-20,0,3,-20,plaster);box(l,b,1,0,-25,1,3,-20,plaster);
        box(l,b,-6,0,-11,-5,3,-5,plaster);
        // 0.4.823: the ground floor's ceiling, drywall at 3 under the study's floor (it was the study's carpet, seen from below); the
        // strip west of the well over the stair.
        box(l,b,-6,3,-25,6,3,-12,plaster);box(l,b,-6,4,-11,-5,4,-5,plaster);
        // The front door (closed) and the coloured glass either side of it.
        door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,false);set(l,b,0,0,-3,air);set(l,b,0,1,-3,air);for(int x:new int[]{-1,1})for(int y=0;y<=2;y++)set(l,b,x,y,-4,Blocks.ORANGE_STAINED_GLASS_PANE.defaultBlockState());
        set(l,b,0,2,-4,Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState());
        LabyrinthBuilder.sill(l,b.offset(-1,0,-4),b.offset(1,0,-4),Direction.NORTH); // 0.4.836: the hall's tiles under the door and its glass
        set(l,b,8,0,-16,air);set(l,b,8,1,-16,air);
        // Windows: the living room onto the walk, the study and the loft at the front; 0.4.823: the study and Mark's bathroom west,
        // Kelly's bathroom east, the storeroom and the loft north. The kitchen's east wall backs onto the garage, so it has none. The
        // review's art pass: each a double-hung sash in the outer block and its reveal and casing in the inner, shutters on the
        // study's front windows.
        for(int x=3;x<=5;x++)glazed(l,b,x,1,-4,Direction.SOUTH,false);
        for(int x:new int[]{-4,-1,2,5})glazed(l,b,x,6,-4,Direction.SOUTH,true);
        for(int x=-1;x<=1;x++){glazed(l,b,x,11,-4,Direction.SOUTH,false);glazed(l,b,x,11,-26,Direction.NORTH,false);}
        for(int z:new int[]{-14,-20})glazed(l,b,-7,6,z,Direction.WEST,false);
        glazed(l,b,7,1,-23,Direction.EAST,false);glazed(l,b,3,6,-26,Direction.NORTH,false);
        // The stair up the west wall: five treads from the newel to the landing, the banister stepping up their open side on a
        // half wall, then a rail round the landing and along the study's edge over the well.
        for(int i=0;i<5;i++){int z=-6-i;for(int x=-4;x<=-3;x++){set(l,b,x,i,z,Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));for(int under=0;under<i;under++)set(l,b,x,under,z,plaster);}
            if(i>0){for(int under=0;under<i;under++)set(l,b,-2,under,z,plaster);set(l,b,-2,i,z,fit(BANISTER,Direction.NORTH));}}
        set(l,b,NEWEL,PeopleLightsBlock.of(PeopleLightsBlock.Kind.NEWEL,Direction.SOUTH));
        box(l,b,-4,4,-11,-2,4,-11,mat("carpet"));box(l,b,-4,0,-11,-2,3,-11,plaster);
        set(l,b,-2,STUDY,-11,fit(BALUSTRADE,Direction.EAST));set(l,b,-2,STUDY,-12,fit(BALUSTRADE,Direction.NORTH,1));
        for(int x=-1;x<=6;x++)set(l,b,x,STUDY,-12,fit(BALUSTRADE,Direction.NORTH));
        // Upstairs: the study's ceiling, drywall at 8 under the loft's boards at 9 (it was the boards, seen from below); Mark's bathroom
        // and the storeroom north of the study, the closet behind the bathroom (a room with a door, not a block of wall), the ladder up
        // from the storeroom to the loft.
        box(l,b,-6,STUDY+3,-25,6,STUDY+3,-12,plaster);box(l,b,-6,LOFT-1,-25,6,LOFT-1,-12,mat("floor_boards"));
        box(l,b,-6,STUDY,-18,6,STUDY+3,-18,plaster);box(l,b,-1,STUDY,-25,-1,STUDY+3,-19,plaster);box(l,b,-6,STUDY,-23,-2,STUDY+3,-23,plaster);
        for(int y=STUDY;y<=LOFT-1;y++)set(l,b,6,y,-21,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.WEST));
        // The loft under the rafters, the ledge at z -12 behind Stan's rail.
        for(int z=-13;z>=-25;z-=3)box(l,b,-4,LOFT+2,z,4,LOFT+2,z,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X));
        for(int x:new int[]{-4,4})box(l,b,x,LOFT+2,-25,x,LOFT+2,-12,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z));
        for(int x=-6;x<=6;x++)set(l,b,x,LOFT,-12,PeopleLightsBlock.of(RAILING,Direction.NORTH));
        // Doors: the bedroom's, the bathroom's, the side door to the garage, the hall closet's, upstairs the bathroom's, the storeroom's
        // and the closet's.
        interiorDoors(l,b,true);
        dress(l,b);
        furnish(l,b);
        // The garage: concrete a step down, the ramp to the side door, the open door south onto the driveway, the bench and its
        // pegboard, the shelving, the water heater and the sump in the back corner, a light on its cord, the way on in the back wall.
        // The review's art pass: the house's wall on the garage's side taped and never painted, the joists open overhead, Stan's
        // poured ramp with its rail on the north side, the steel door rolled up under the joists, a bare bulb on its cord.
        box(l,b,9,-2,-21,15,4,-9,siding);box(l,b,9,-1,-20,14,3,-10,air);box(l,b,9,-2,-20,14,-2,-10,mat("concrete"));box(l,b,9,5,-21,15,5,-9,slab);
        box(l,b,8,-1,-20,8,3,-10,mat("drywall_raw"));set(l,b,8,-1,-16,trim);set(l,b,8,0,-16,air);set(l,b,8,1,-16,air);LabyrinthBuilder.sill(l,b.offset(SIDE_DOOR),Direction.WEST);LabyrinthBuilder.sill(l,b.offset(BATH_DOOR),Direction.SOUTH);box(l,b,9,4,-20,14,4,-10,mat("joists"));
        for(int z:new int[]{-16,-17}){set(l,b,9,-1,z,fit(z==-17?RAMP_RAIL:RAMP,Direction.WEST,0));set(l,b,10,-1,z,fit(z==-17?RAMP_RAIL:RAMP,Direction.WEST,1));}
        box(l,b,10,-1,-9,13,2,-9,air);box(l,b,10,-2,-9,13,-2,-9,mat("concrete"));box(l,b,10,3,-13,13,3,-10,fit(GARAGE_DOOR,Direction.SOUTH,2));set(l,b,12,3,-14,fit(SHOP_LIGHT,Direction.NORTH,1));
        set(l,b,14,-1,-12,fit(WORKBENCH,Direction.WEST));set(l,b,14,-1,-13,fit(WORKBENCH,Direction.WEST));
        set(l,b,14,-1,-15,fit(SHELF,Direction.WEST));set(l,b,14,-1,-16,fit(SHELF,Direction.WEST));
        set(l,b,13,-1,-20,fit(WATER_HEATER,Direction.NORTH));set(l,b,MAINTENANCE.get(1),fit(SUMP,Direction.NORTH));
        set(l,b,9,-1,-12,fit(BOXES,Direction.EAST,0));set(l,b,9,-1,-13,fit(BOXES,Direction.EAST,1));
        box(l,b,WAY_X-1,-1,WAY_Z,WAY_X+1,2,WAY_Z,siding);
        // 0.4.839: spruce grown up round the lot, thick enough to hide where the night begins, its line and its top never straight (it had stood
        // about in square pillars, every third block). Beside the drive and the garage there is room for one row of it.
        var grown=new LandsEdge.Growth(Blocks.SPRUCE_LEAVES,Blocks.SPRUCE_LEAVES,1.9,4,false);
        LandsEdge.grow(l,b,-15,-2,-15,-30,Direction.EAST,-1,grown);LandsEdge.grow(l,b,16,-22,16,-30,Direction.WEST,-1,grown);
        LandsEdge.grow(l,b,-14,-30,15,-30,Direction.SOUTH,-1,new LandsEdge.Growth(Blocks.SPRUCE_LEAVES,Blocks.SPRUCE_LEAVES,.9,4,false));
        LandsEdge.grow(l,b,16,-2,16,-21,Direction.WEST,-1,new LandsEdge.Growth(Blocks.SPRUCE_LEAVES,Blocks.SPRUCE_LEAVES,0,4,false));
        // 0.4.817: the bedroom window in the west wall, shut.
        window(l,b,false);
        // 0.4.263: every pane joined to its neighbours, as if put there by hand (set plain, they stood as bare posts).
        RoomActors.settlePanes(l,b,LabyrinthPlace.PEOPLE_LIGHTS);
    }
    /**
     * The review's art pass: the finished house's surfaces over its plaster, laid by {@link #build} and again by {@link #finish}: the
     * drywall ceilings (under the study, under the loft, and the loft's own under the ridge), the tile round both tubs with its
     * bullnose course, and the baseboard along every wall at the three standing levels.
     */
    static void dress(ServerLevel l,BlockPos b){
        var plaster=mat("plaster");var ceiling=mat("ceiling");var tile=mat("wall_tile");var cap=mat("wall_tile_cap");
        for(int x=-6;x<=6;x++){int ax=Math.abs(x),loft=(ax>=5?13:14)-1;for(int z=-25;z<=-5;z++)for(int y:new int[]{3,STUDY+3,loft})if((z<=-12||y==loft)&&BuildBlocks.state(l,b.offset(x,y,z)).is(plaster.getBlock()))set(l,b,x,y,z,ceiling);}
        for(int y=STUDY;y<=STUDY+2;y++){var s=y==STUDY+2?cap:tile;for(int z:new int[]{-22,-21})set(l,b,-7,y,z,s);for(int x:new int[]{-6,-5})set(l,b,x,y,-23,s);}
        for(int y=0;y<=2;y++){var s=y==2?cap:tile;for(int z:new int[]{-24,-25})set(l,b,7,y,z,s);for(int x:new int[]{5,6})set(l,b,x,y,-26,s);}
        for(int x=-7;x<=7;x++)for(int y:new int[]{GROUND,STUDY,LOFT})for(int z=-26;z<=-4;z++)if(BuildBlocks.state(l,b.offset(x,y,z)).is(plaster.getBlock()))set(l,b,x,y,z,mat("plaster_base"));
    }
    /**
     * 0.4.823: the finished floors: the foyer's large tiles, the boards of the living room and the hall, small tiles in the kitchen and
     * Kelly's bathroom, carpet in the bedroom; upstairs carpet in the study and the closet, small tiles in Mark's bathroom, bare boards
     * in the storeroom.
     */
    static void floors(ServerLevel l,BlockPos b){
        box(l,b,-2,-1,-11,1,-1,-5,mat("tile_large"));box(l,b,2,-1,-11,6,-1,-5,mat("boards"));box(l,b,-6,-1,-11,-3,-1,-5,mat("boards"));
        box(l,b,-2,-1,-19,0,-1,-12,mat("boards"));box(l,b,1,-1,-18,6,-1,-12,mat("tile_small"));
        box(l,b,-6,-1,-25,0,-1,-20,mat("carpet"));box(l,b,1,-1,-25,6,-1,-20,mat("bath_tile_b"));box(l,b,-6,-1,-19,-3,-1,-12,mat("boards"));
        box(l,b,-6,4,-25,6,4,-12,mat("floor_carpet"));box(l,b,-6,4,-22,-2,4,-19,mat("bath_floor"));box(l,b,0,4,-25,6,4,-19,mat("floor_boards"));
    }
    /**
     * 0.4.823: everything the finished house holds and the unfinished one does not ({@link #unfinish} takes it away, {@link #finish}
     * puts it all back): the furnishings of every room, the hall runner, the phone, Mark's case.
     */
    static void furnish(ServerLevel l,BlockPos b){
        // The study: Mark's desk facing the rail, its drawers toward his chair, and the chair facing the desk and the rail past it; the
        // case, a bookcase and the boxes not yet unpacked, a futon, the light.
        set(l,b,DESK,fit(PeopleLightsBlock.Kind.DESK,Direction.NORTH));set(l,b,CASE_AT.below(),fit(PeopleLightsBlock.Kind.DESK,Direction.NORTH));
        set(l,b,DESK_CHAIR,fit(PeopleLightsBlock.Kind.DESK_CHAIR,Direction.SOUTH));set(l,b,CASE_AT,PeopleLightsBlock.of(CASE,Direction.NORTH));
        set(l,b,-1,STUDY,-17,fit(PeopleLightsBlock.Kind.SOFA,Direction.SOUTH,1));set(l,b,0,STUDY,-17,fit(PeopleLightsBlock.Kind.SOFA,Direction.SOUTH,0));
        set(l,b,SPARE_CHAIR,PeopleLightsBlock.of(CHAIR,Direction.SOUTH));
        for(int z=-14;z>=-15;z--)set(l,b,6,STUDY,z,fit(BOOKCASE,Direction.WEST));
        set(l,b,6,STUDY,-17,fit(BOXES,Direction.WEST,0));set(l,b,5,STUDY,-17,fit(BOXES,Direction.SOUTH,2));
        set(l,b,3,STUDY+2,-15,fit(CEILING_LIGHT,Direction.NORTH,1));set(l,b,1,STUDY,-14,fit(WASTEBASKET,Direction.SOUTH,1));
        // Mark's bathroom: the tub against the closet's wall, the toilet, the vanity and mirror, the towel, the mat, the light; boxes in
        // the closet behind it. The review's art pass: his own things, not Kelly's again: the almond tub with its shower and his curtain
        // pushed back, the almond toilet, the painted vanity under a medicine cabinet, his towel, his robe on the door's wall; the
        // closet's six-panel door.
        set(l,b,MARK_TUB,fit(TUB_SHOWER,Direction.WEST,0));set(l,b,MARK_TUB.east(),fit(TUB_SHOWER,Direction.WEST,1));
        set(l,b,MARK_TUB.south(),fit(SHOWER_CURTAIN,Direction.SOUTH,1));set(l,b,MARK_TUB.south().east(),fit(SHOWER_CURTAIN,Direction.SOUTH,2));
        set(l,b,-2,STUDY,-22,fit(TOILET_B,Direction.SOUTH));set(l,b,-2,STUDY,-20,fit(VANITY_B,Direction.WEST));set(l,b,-2,STUDY+1,-20,fit(MED_CABINET,Direction.WEST));
        set(l,b,-6,STUDY+1,-19,fit(TOWEL_BAR_B,Direction.EAST,0));set(l,b,-3,STUDY+1,-19,fit(TOWEL_BAR_B,Direction.NORTH,1));set(l,b,-5,STUDY,-20,fit(BATH_MAT,Direction.NORTH));
        set(l,b,-4,STUDY+2,-20,fit(CEILING_LIGHT,Direction.NORTH,1));
        set(l,b,-4,STUDY,-23,fit(CLOSET_DOOR,Direction.SOUTH,0));set(l,b,-4,STUDY+1,-23,fit(CLOSET_DOOR,Direction.SOUTH,1));
        set(l,b,-6,STUDY,-25,fit(BOXES,Direction.EAST,1));set(l,b,-2,STUDY,-25,fit(BOXES,Direction.WEST,0));
        // The storeroom's boxes.
        for(var at:new int[][]{{0,-25,0,0},{1,-25,1,0},{0,-24,2,3},{3,-25,0,0},{6,-24,1,1},{6,-25,0,1},{2,-22,1,0}})
            set(l,b,at[0],STUDY,at[1],fit(BOXES,Direction.from2DDataValue(at[3]),at[2]));
        // The loft: the boxes, the old air mattress where it was left.
        mattress(l,b,false);
        for(var at:new int[][]{{-5,-24,0,0},{-4,-24,1,0},{-5,-23,2,3},{3,-24,1,0},{4,-24,0,0},{4,-20,2,1},{-5,-17,1,3}})set(l,b,at[0],LOFT,at[1],fit(BOXES,Direction.from2DDataValue(at[3]),at[2]));
        // The foyer: a bench for shoes under the sidelight, coats on hooks by the door, the photograph in the hall.
        set(l,b,1,0,-5,fit(SHOE_BENCH,Direction.NORTH));set(l,b,2,1,-5,fit(COAT_HOOKS,Direction.NORTH));
        set(l,b,-2,1,-15,PeopleLightsBlock.of(PHOTO,Direction.EAST));
        // The living room: the sofa against the east wall, the lamp at its end, the television opposite on its stand, the coffee table.
        set(l,b,SOFA,fit(PeopleLightsBlock.Kind.SOFA,Direction.WEST,0));set(l,b,SOFA_B,fit(PeopleLightsBlock.Kind.SOFA,Direction.WEST,1));
        set(l,b,LAMP,fit(FLOOR_LAMP,Direction.WEST,1));set(l,b,2,0,-8,fit(TV,Direction.EAST,1));
        set(l,b,4,0,-6,fit(COFFEE_TABLE,Direction.WEST));
        // The hall: the runner down its middle, the lamp at its end, the little table with the house's book; the closet off it, shelves
        // and boxes.
        runner(l,b,true);
        set(l,b,HALL_LAMP,fit(FLOOR_LAMP,Direction.NORTH,1));
        set(l,b,ENDING.below(),fit(NIGHTSTAND,Direction.EAST,0));
        set(l,b,-6,0,-15,fit(SHELF,Direction.EAST));set(l,b,-6,0,-16,fit(SHELF,Direction.EAST));set(l,b,-6,0,-18,fit(BOXES,Direction.EAST,1));set(l,b,-5,0,-13,fit(BOXES,Direction.NORTH,0));
        // The kitchen: an L of counters, the east run (counter under the phone, the range under its hood, a counter, the sink, a gap for
        // the side door, a counter, the fridge in the corner) and the north run (counter, counter); cabinets over them; the table with
        // its chairs and Kelly's place at its north end, under the pendant.
        set(l,b,6,0,-12,fit(COUNTER,Direction.WEST,1));set(l,b,6,0,-13,fit(RANGE,Direction.WEST));set(l,b,6,0,-14,fit(COUNTER,Direction.WEST,0));
        set(l,b,6,0,-15,fit(SINK,Direction.WEST));set(l,b,6,0,-17,fit(COUNTER,Direction.WEST,1));set(l,b,6,0,-18,fit(FRIDGE,Direction.WEST));
        set(l,b,5,0,-18,fit(COUNTER,Direction.SOUTH,0));set(l,b,4,0,-18,fit(COUNTER,Direction.SOUTH,1));
        set(l,b,6,2,-13,fit(HOOD,Direction.WEST));set(l,b,6,2,-14,fit(UPPER,Direction.WEST));set(l,b,6,2,-15,fit(UPPER,Direction.WEST));
        set(l,b,6,2,-17,fit(UPPER,Direction.WEST));set(l,b,5,2,-18,fit(UPPER,Direction.SOUTH));set(l,b,4,2,-18,fit(UPPER,Direction.SOUTH));
        set(l,b,6,1,-18,solid(0));
        for(int i=0;i<3;i++)set(l,b,3,0,-13-i,fit(PeopleLightsBlock.Kind.TABLE,Direction.NORTH,i));
        set(l,b,MARK_SEAT,fit(KITCHEN_CHAIR,Direction.EAST));set(l,b,GUEST_SEAT,fit(KITCHEN_CHAIR,Direction.WEST));set(l,b,2,0,-13,fit(KITCHEN_CHAIR,Direction.EAST));
        set(l,b,PHONE_AT,PeopleLightsBlock.of(PHONE,Direction.WEST));set(l,b,3,2,-14,fit(PENDANT,Direction.NORTH,1));
        // The bedroom: the bed against the north wall, a nightstand and its lamp either side, a photograph over the bed, the dresser, the light.
        // The review's art pass: his nightstand with the clock, hers with her water, her pills and the remote; the wedding over the bed;
        // the braided rug at its foot; the closet's door in the south wall and the wash heaped beside it (the curtains hang with the window).
        bed(l,b);
        set(l,b,-5,0,-25,fit(NIGHTSTAND_C,Direction.SOUTH,2));set(l,b,-2,0,-25,fit(NIGHTSTAND_B,Direction.SOUTH,2));
        set(l,b,-4,2,-25,PeopleLightsBlock.of(PHOTO,Direction.SOUTH,1));set(l,b,-4,0,-23,fit(RUG,Direction.NORTH));
        set(l,b,-5,0,-20,fit(CLOSET_DOOR,Direction.NORTH,0));set(l,b,-5,1,-20,fit(CLOSET_DOOR,Direction.NORTH,1));set(l,b,-4,0,-21,fit(LAUNDRY,Direction.NORTH));
        set(l,b,-6,0,-21,fit(DRESSER,Direction.EAST));set(l,b,-3,2,-22,fit(CEILING_LIGHT,Direction.NORTH,1));
        // Kelly's bathroom: her rails (by the toilet, and over the tub), the tub along the east wall, the toilet, the vanity and the mirror
        // where Stan hung it, the towel, the mat, the light.
        // The review's art pass: the transfer bench across the tub's foot, her curtain pushed back off it, the paper by the toilet, her
        // wastebasket.
        set(l,b,6,0,-25,fit(TUB,Direction.NORTH,0));set(l,b,6,0,-24,fit(TUB_BENCH,Direction.NORTH));set(l,b,2,0,-24,fit(TOILET,Direction.EAST));
        set(l,b,5,0,-25,fit(BATH_CURTAIN,Direction.WEST,1));set(l,b,5,0,-24,fit(BATH_CURTAIN,Direction.WEST,2));
        set(l,b,2,1,-23,PeopleLightsBlock.of(GRAB_RAIL,Direction.EAST));set(l,b,6,1,-24,PeopleLightsBlock.of(GRAB_RAIL,Direction.WEST));set(l,b,4,0,-25,fit(VANITY,Direction.SOUTH));
        set(l,b,2,0,-23,fit(TP_HOLDER,Direction.EAST));set(l,b,2,0,-22,fit(WASTEBASKET,Direction.EAST,0));
        mirror(l,b,false);
        set(l,b,5,1,-20,fit(TOWEL_BAR,Direction.NORTH));set(l,b,5,0,-23,fit(BATH_MAT,Direction.EAST));set(l,b,4,2,-22,fit(CEILING_LIGHT,Direction.NORTH,1));
    }
    /** The bed, two cells wide: the head against the north wall, the foot south of it, the east half of each the bed's invisible body. */
    static void bed(ServerLevel l,BlockPos b){
        set(l,b,BED,fit(PeopleLightsBlock.Kind.BED,Direction.NORTH,0));set(l,b,BED.south(),fit(PeopleLightsBlock.Kind.BED,Direction.NORTH,1));
        set(l,b,BED.east(),solid(2));set(l,b,BED.south().east(),solid(2));
    }

    // ------------------------------------------------------------------------------------------ 0.4.817: unfinished and finished
    /** Every block of one kind inside the house's shell becomes another: plaster to plywood for the prologue, and back. */
    private static void swap(ServerLevel l,BlockPos b,BlockState from,BlockState to){
        for(int x=-7;x<=7;x++)for(int y=-1;y<=13;y++)for(int z=-26;z<=-4;z++)if(BuildBlocks.state(l,b.offset(x,y,z)).is(from.getBlock()))set(l,b,x,y,z,to);
    }
    private static void interiorDoors(ServerLevel l,BlockPos b,boolean there){
        var air=Blocks.AIR.defaultBlockState();
        int[][] doors={{-1,0,-20,0},{3,0,-19,0},{7,0,-16,1},{-3,0,-16,1},{-4,STUDY,-18,0},{4,STUDY,-18,0}};
        for(var d:doors){if(there)door(l,b,d[0],d[1],d[2],Blocks.OAK_DOOR,d[3]==1?Direction.EAST:Direction.NORTH,true);else{set(l,b,d[0],d[1],d[2],air);set(l,b,d[0],d[1]+1,d[2],air);}}
    }
    /**
     * The prologue's house: plywood where the walls will be, no interior doors, a plywood subfloor and sawdust on the foyer's concrete,
     * Kelly's toilet without its wall, the loft's edge open, the newel without its finial, the lamp they carried up lit on the loft;
     * 0.4.823: and truly none of the finished house's things: every fitting inside the shell goes but the stair's, the boxes, the
     * mattress and Kelly's toilet. Then the bucket at the edge and the car on the drive.
     */
    public static void unfinish(ServerLevel l,BlockPos b){
        var air=Blocks.AIR.defaultBlockState();
        for(int x=-7;x<=7;x++)for(int y=-1;y<=13;y++)for(int z=-26;z<=-4;z++){var kind=PeopleLightsBlock.kind(BuildBlocks.state(l,b.offset(x,y,z)));
            if(kind==null)continue;
            switch(kind){case BANISTER,BALUSTRADE,NEWEL,MATTRESS,BOXES,WINDOW,WINDOW_INNER,SHUTTERS->{}case TOILET->{if(y!=GROUND)set(l,b,x,y,z,air);}default->set(l,b,x,y,z,air);}}
        for(var name:new String[]{"plaster","plaster_base","ceiling","wall_tile","wall_tile_cap"})swap(l,b,mat(name),mat("plywood"));interiorDoors(l,b,false);
        box(l,b,-6,-1,-25,6,-1,-5,mat("plywood"));box(l,b,-6,4,-25,6,4,-12,mat("plywood"));
        box(l,b,-2,-1,-11,1,-1,-5,mat("sawdust"));box(l,b,1,0,-25,1,2,-20,air);
        set(l,b,NEWEL,PeopleLightsBlock.of(PeopleLightsBlock.Kind.NEWEL,Direction.SOUTH,1));
        for(int y=0;y<=2;y++){set(l,b,-7,y,-22,air);set(l,b,-8,y,-22,air);}
        set(l,b,LOFT_LAMP,fit(FLOOR_LAMP,Direction.SOUTH,1));
        cups(l,b,0);bucket(l,b,1);car(l,b,true);mattress(l,b,true);
    }
    /**
     * 0.4.830: the air mattress on the loft, one bed for two: their heads to the west, his side the north, hers the south, nearer the edge; with their pillows on it
     * while they sleep there. It was two halves end to end, with hers half off it and nothing at all under him.
     */
    static void mattress(ServerLevel l,BlockPos b,boolean pillows){
        for(var side:new BlockPos[]{MATTRESS,MATTRESS.north()}){set(l,b,side,PeopleLightsBlock.of(PeopleLightsBlock.Kind.MATTRESS,Direction.WEST,pillows?0:2));set(l,b,side.east(),PeopleLightsBlock.of(PeopleLightsBlock.Kind.MATTRESS,Direction.WEST,1));}
    }
    /** The finished house back around the readers: everything {@link #unfinish} changed put back, the floors laid, every room furnished again, the loft's things gone, the car gone, the two wheelchairs where they wait. */
    public static void finish(ServerLevel l,BlockPos b){
        swap(l,b,mat("plywood"),mat("plaster"));floors(l,b);interiorDoors(l,b,true);cups(l,b,0);bucket(l,b,-1);set(l,b,LOFT_LAMP,Blocks.AIR.defaultBlockState());
        box(l,b,1,0,-25,1,2,-20,mat("plaster"));dress(l,b);
        for(int x=-6;x<=6;x++)set(l,b,x,LOFT,-12,PeopleLightsBlock.of(RAILING,Direction.NORTH));
        set(l,b,NEWEL,PeopleLightsBlock.of(PeopleLightsBlock.Kind.NEWEL,Direction.SOUTH,0));
        furnish(l,b);
        window(l,b,false);car(l,b,false);chair(l,b,CHAIR_BY_SOFA,Direction.WEST,true);
    }
    /** Puts the house back as it stands before any evening: finished, no streaks, no check, a bare drive, the window shut, the lights on, the runner down, the bedroom door open, the front door shut, every chair the evening set out put away and the spare chair at its spot. */
    public static void reset(ServerLevel l,BlockPos b){
        var air=Blocks.AIR.defaultBlockState();
        for(int x=-6;x<=6;x++)for(int z=-25;z<=-5;z++){var at=new BlockPos(x,STUDY,z);if(!at.equals(SPARE_CHAIR)&&PeopleLightsBlock.is(l.getBlockState(b.offset(at)),CHAIR))set(l,b,at,air);}
        if(PeopleLightsBlock.is(l.getBlockState(b.offset(BED_CHAIR)),CHAIR))set(l,b,BED_CHAIR,air);
        finish(l,b);clearStreaks(l,b);check(l,b,false);truck(l,b,false);window(l,b,false);lights(l,b,true);runner(l,b,true);
        door(l,b,BEDROOM_DOOR.getX(),BEDROOM_DOOR.getY(),BEDROOM_DOOR.getZ(),Blocks.OAK_DOOR,Direction.NORTH,true);door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,false);
    }
    /** The car or the truck on the drive, nose to the garage (x 13 to 14, z -8 to -5), drawn whole; or the drive bare. */
    private static void vehicle(ServerLevel l,BlockPos b,boolean there,boolean truck,boolean lit){
        var air=Blocks.AIR.defaultBlockState();
        box(l,b,13,YARD,-8,14,YARD+1,-5,air);
        if(!there)return;
        box(l,b,13,YARD,-8,14,YARD,-5,solid(0));
        set(l,b,13,YARD,-7,fit(truck?TRUCK_FRONT:CAR_FRONT,Direction.NORTH,lit?1:0));set(l,b,13,YARD,-5,fit(truck?TRUCK_REAR:CAR_REAR,Direction.NORTH));
    }
    /** Mark and Kelly's car on the drive with its headlights on, or gone. */
    public static void car(ServerLevel l,BlockPos b,boolean there){vehicle(l,b,there,false,true);}
    /** Stan's truck on the drive, or gone. */
    public static void truck(ServerLevel l,BlockPos b,boolean there){vehicle(l,b,there,true,false);}
    /** The bedroom window: shut (a trim sill at the floor, the sash over it like the house's other windows, her curtains drawn) or opened onto the yard, sill and all, the curtains pulled back. */
    public static void window(ServerLevel l,BlockPos b,boolean open){
        var air=Blocks.AIR.defaultBlockState();
        for(int x:new int[]{-7,-8})set(l,b,x,0,-22,open?air:mat("trim"));
        if(open)for(int y=1;y<=2;y++){set(l,b,-7,y,-22,air);set(l,b,-8,y,-22,air);}else glazed(l,b,-7,1,-22,Direction.WEST,false);
        set(l,b,-6,1,-22,open?air:fit(CURTAINS,Direction.EAST,0));set(l,b,-6,2,-22,fit(CURTAINS,Direction.EAST,open?2:1));
    }
    public static boolean windowOpen(ServerLevel l,BlockPos b){return l.getBlockState(b.offset(WINDOW)).isAir();}
    /** The chicken bucket: on the loft's floor (0), standing at the edge as the railing (1), on its side at the edge (2); any other stage, no bucket. */
    public static void bucket(ServerLevel l,BlockPos b,int stage){
        // The edge cell is the rail's cell in the finished house: a cell is only cleared of a bucket, never of what else stands there.
        if(stage==0)set(l,b,BUCKET_AT,PeopleLightsBlock.of(BUCKET,Direction.SOUTH,0));else if(PeopleLightsBlock.is(l.getBlockState(b.offset(BUCKET_AT)),BUCKET))set(l,b,BUCKET_AT,Blocks.AIR.defaultBlockState());
        if(stage==1||stage==2)set(l,b,BUCKET_EDGE,PeopleLightsBlock.of(BUCKET,Direction.SOUTH,stage));else if(PeopleLightsBlock.is(l.getBlockState(b.offset(BUCKET_EDGE)),BUCKET))set(l,b,BUCKET_EDGE,Blocks.AIR.defaultBlockState());
    }
    public static int bucketStage(ServerLevel l,BlockPos b){
        for(var at:List.of(BUCKET_EDGE,BUCKET_AT)){var s=l.getBlockState(b.offset(at));if(PeopleLightsBlock.is(s,BUCKET))return s.getValue(PeopleLightsBlock.STAGE);}
        return -1;
    }
    /** The first count of the drinks with straws stand on the loft; the rest are gone. */
    public static void cups(ServerLevel l,BlockPos b,int count){for(int i=0;i<CUPS.size();i++)set(l,b,CUPS.get(i),i<count?PeopleLightsBlock.of(CUP,Direction.SOUTH):Blocks.AIR.defaultBlockState());}
    /** A streak of blood on the tile (0), or rubbed larger (1). */
    public static void streak(ServerLevel l,BlockPos b,BlockPos at,int stage){set(l,b,at,PeopleLightsBlock.of(STREAK,Direction.NORTH,stage));}
    public static int streakStage(ServerLevel l,BlockPos b,BlockPos at){var s=l.getBlockState(b.offset(at));return PeopleLightsBlock.is(s,STREAK)?s.getValue(PeopleLightsBlock.STAGE):-1;}
    /** Clean tile in the morning. */
    public static void clearStreaks(ServerLevel l,BlockPos b){for(var at:STREAKS)if(PeopleLightsBlock.is(l.getBlockState(b.offset(at)),STREAK))set(l,b,at,Blocks.AIR.defaultBlockState());}
    /** Stan's check under the coffee pot on the kitchen table, the room's source, or not yet. */
    public static void check(ServerLevel l,BlockPos b,boolean there){set(l,b,OFFER_AT,there?PeopleLightsBlock.of(OFFER,Direction.NORTH):Blocks.AIR.defaultBlockState());}
    public static boolean checkThere(ServerLevel l,BlockPos b){return PeopleLightsBlock.is(l.getBlockState(b.offset(OFFER_AT)),OFFER);}

    /** The house's lights: on through the evening, off for the night but the hall lamp (which the reader may turn on). */
    public static void lights(ServerLevel l,BlockPos b,boolean evening){
        for(int x=-7;x<=15;x++)for(int y=-1;y<=12;y++)for(int z=-26;z<=-4;z++){
            var at=new BlockPos(x,y,z);if(at.equals(HALL_LAMP)||at.equals(LOFT_LAMP))continue;var s=l.getBlockState(b.offset(at));var kind=PeopleLightsBlock.kind(s);if(kind==null)continue;
            switch(kind){
                case PENDANT,CEILING_LIGHT,FLOOR_LAMP,TV,SHOP_LIGHT->set(l,b,at,s.setValue(PeopleLightsBlock.STAGE,evening?1:0));
                case NIGHTSTAND,NIGHTSTAND_B,NIGHTSTAND_C->{if(s.getValue(PeopleLightsBlock.STAGE)>0)set(l,b,at,s.setValue(PeopleLightsBlock.STAGE,evening?2:1));}
                default->{}
            }
        }
    }
    private static final BlockPos TV_AT=new BlockPos(2,0,-8);
    /** The living room's television, on or paused dark. */
    public static void tv(ServerLevel l,BlockPos b,boolean on){var tv=l.getBlockState(b.offset(TV_AT));if(PeopleLightsBlock.is(tv,TV))set(l,b,TV_AT,tv.setValue(PeopleLightsBlock.STAGE,on?1:0));}
    public static boolean lampOn(ServerLevel l,BlockPos b){var s=l.getBlockState(b.offset(LAMP));return PeopleLightsBlock.is(s,FLOOR_LAMP)&&s.getValue(PeopleLightsBlock.STAGE)==1;}
    public static void lamp(ServerLevel l,BlockPos b,boolean on){var s=l.getBlockState(b.offset(LAMP));if(PeopleLightsBlock.is(s,FLOOR_LAMP))set(l,b,LAMP,s.setValue(PeopleLightsBlock.STAGE,on?1:0));}
    /** An empty wheelchair standing at a spot, facing a way; or the spot cleared. */
    public static void chair(ServerLevel l,BlockPos b,BlockPos at,Direction facing,boolean there){set(l,b,at,there?PeopleLightsBlock.of(CHAIR,facing):Blocks.AIR.defaultBlockState());}
    public static void mirror(ServerLevel l,BlockPos b,boolean lowered){set(l,b,MIRROR,PeopleLightsBlock.of(PeopleLightsBlock.Kind.MIRROR,Direction.SOUTH,lowered?1:0));}
    public static boolean mirrorLowered(ServerLevel l,BlockPos b){var s=l.getBlockState(b.offset(MIRROR));return PeopleLightsBlock.is(s,PeopleLightsBlock.Kind.MIRROR)&&s.getValue(PeopleLightsBlock.STAGE)==1;}
    public static void runner(ServerLevel l,BlockPos b,boolean laid){
        if(laid&&PeopleLightsBlock.is(l.getBlockState(b.offset(RUNNER_STORED)),RUNNER))set(l,b,RUNNER_STORED,Blocks.AIR.defaultBlockState());
        for(int i=0;i<RUNNER_CELLS.size();i++){var at=RUNNER_CELLS.get(i);set(l,b,at,laid?PeopleLightsBlock.of(RUNNER,Direction.NORTH):i==RUNNER_CELLS.size()-1?PeopleLightsBlock.of(RUNNER,Direction.EAST,1):Blocks.AIR.defaultBlockState());}
    }
    /** 0.4.826: the runner on somebody's shoulder: nothing of it in the hall. */
    public static void runnerTaken(ServerLevel l,BlockPos b){for(var at:RUNNER_CELLS)if(PeopleLightsBlock.is(l.getBlockState(b.offset(at)),RUNNER))set(l,b,at,Blocks.AIR.defaultBlockState());}
    /** 0.4.823: the rolled runner carried out to the garage: gone from the hall's end, lying by the garage's back wall. */
    public static void runnerStored(ServerLevel l,BlockPos b){
        var end=RUNNER_CELLS.get(RUNNER_CELLS.size()-1);if(PeopleLightsBlock.is(l.getBlockState(b.offset(end)),RUNNER))set(l,b,end,Blocks.AIR.defaultBlockState());
        set(l,b,RUNNER_STORED,PeopleLightsBlock.of(RUNNER,Direction.EAST,1));
    }
    public static boolean runnerStoredThere(ServerLevel l,BlockPos b){return PeopleLightsBlock.is(l.getBlockState(b.offset(RUNNER_STORED)),RUNNER);}
    public static boolean runnerLaid(ServerLevel l,BlockPos b){var s=l.getBlockState(b.offset(RUNNER_CELLS.get(0)));return PeopleLightsBlock.is(s,RUNNER)&&s.getValue(PeopleLightsBlock.STAGE)==0;}
    /** The case on Mark's desk upstairs, or on the kitchen table where he can work. */
    public static void caseUpstairs(ServerLevel l,BlockPos b,boolean upstairs){
        set(l,b,CASE_AT,upstairs?PeopleLightsBlock.of(CASE,Direction.NORTH):Blocks.AIR.defaultBlockState());
        set(l,b,CASE_DOWN,upstairs?Blocks.AIR.defaultBlockState():PeopleLightsBlock.of(CASE,Direction.WEST));
    }
    public static boolean caseDownstairs(ServerLevel l,BlockPos b){return PeopleLightsBlock.is(l.getBlockState(b.offset(CASE_DOWN)),CASE);}
}
