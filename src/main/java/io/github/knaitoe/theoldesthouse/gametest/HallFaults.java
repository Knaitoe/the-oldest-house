package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * 0.4.841 (docs/HALLS_0_4_841.md): what the pictures of the halls and side rooms showed. Some of it goes for every place there is: a chain hangs
 * from something; a pipe or a cable along a wall goes on where it ends; a lamp made to hang has its ceiling over it; and what has a back to it
 * stands with its back to something. The plain halls of one shape have rules of their own, and so has every room the finishing pass lights.
 * After those come spots of single rooms, as in {@link PlainFaults}.
 */
final class HallFaults {
    private HallFaults(){}

    /** Furniture that is climbed over, set out as a way across a room. */
    private static final Set<String> COURSE=Set.of("FEET_UP","FEET_UP_LATER");
    /** Where copper runs along the joists, twelve blocks overhead: from there, rod after rod is a pipe with its couplings. */
    private static final Set<String> OVERHEAD=Set.of("YARD_JOISTS");

    /** What has its doors, its drawers, its grille or its tap in front, and a bare back, by block and kind. */
    private static final Set<String> FRONTS=Set.of("household_furniture/chest_of_drawers","household_furniture/radiator","household_furniture/washing_machine",
            "uncanny_furniture/sideboard","uncanny_furniture/fridge","uncanny_furniture/counter","uncanny_furniture/cabinet","uncanny_furniture/wardrobe","uncanny_furniture/bookcase","uncanny_furniture/sink",
            "vignette_interior/toy_cupboard","vignette_interior/linen_press","vignette_interior/medicine_press","vignette_interior/usher_press","vignette_interior/trailer_cupboard","vignette_interior/trailer_sink",
            "vignette_interior/holiday_larder","vignette_interior/holiday_sink","vignette_interior/sickroom_washstand","ghosts_set/counter","ghosts_set/sink","ghosts_set/cooker",
            "tract_house/fridge_lower","tract_house/stove","tract_house/counter","tract_house/counter_sink","tract_house/map_counter","tract_house/map_counter_sink","tract_house/map_stove","tract_house/map_fridge_lower","tract_house/map_dresser",
            "people_fitting/water_heater","people_fitting/fridge","people_fitting/range","people_fitting/counter","people_fitting/sink","people_fitting/dresser","people_fitting/bookcase",
            "vacant_fitting/dresser","vacant_fitting/wardrobe","vacant_fitting/radiator");
    private static final Set<BlockState> FRONTED=fronted();
    private static Set<BlockState> fronted(){
        var out=Collections.<BlockState>newSetFromMap(new IdentityHashMap<>());
        for(var name:FRONTS){
            int cut=name.indexOf('/'),before=out.size();
            for(var s:BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,name.substring(0,cut))).getStateDefinition().getPossibleStates())
                for(var p:s.getProperties())if(p.getName().equals("kind")&&s.getValue(p).toString().equalsIgnoreCase(name.substring(cut+1)))out.add(s);
            if(out.size()==before)throw new IllegalStateException("No piece is called "+name);
        }
        return out;
    }
    /** Whether a piece has turned its front to the wall, and shows the room its bare back. */
    static boolean turned(BlockState s,BlockState front,BlockState behind){
        return FRONTED.contains(s)&&Block.isShapeFullBlock(front.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO))&&behind.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO).isEmpty();
    }

    /** What goes for every place: chains, pipes, cables, hanging lamps and furniture with a front and a back to it. */
    static void rules(ServerLevel l,BlockPos b,String place,BoundingBox own,Set<ChunkPos> chunks,List<String> wrong){
        var found=new TreeMap<String,List<String>>();
        for(var c:chunks){
            var chunk=l.getChunkSource().getChunkNow(c.x,c.z);if(chunk==null)continue;
            for(int i=0;i<chunk.getSectionsCount();i++){
                var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(HallFaults::asked))continue;int y0=chunk.getSectionYFromSectionIndex(i)<<4;
                for(int y=Math.max(0,own.minY()-y0);y<=Math.min(15,own.maxY()-y0);y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var s=section.getBlockState(x,y,z);if(!asked(s))continue;var at=new BlockPos(c.getMinBlockX()+x,y0+y,c.getMinBlockZ()+z);if(!own.isInside(at))continue;
                    var what=said(l,at,s,place);if(what!=null)found.computeIfAbsent(what,k->new ArrayList<>()).add("["+at.subtract(b).toShortString()+"]");
                }
            }
        }
        found.forEach((what,where)->wrong.add(place+" has "+what+": "+where.size()+" "+String.join(" ",where.subList(0,Math.min(6,where.size())))));
    }
    private static boolean asked(BlockState s){
        var block=s.getBlock();return s.is(Blocks.CHAIN)||s.is(Blocks.LIGHTNING_ROD)||block instanceof TankBlock||block instanceof TruantFittingBlock||block instanceof PowerBlock||TrialBlock.is(s,TrialBlock.Kind.STILL_LAMP)||backed(s)||FRONTED.contains(s);
    }
    private static String said(ServerLevel l,BlockPos at,BlockState s,String place){
        if(s.is(Blocks.CHAIN))return s.getValue(ChainBlock.AXIS)==Direction.Axis.Y&&l.getBlockState(at.above()).isAir()?"a chain that hangs from nothing":null;
        // One by itself is a spike on a roof, or a pin; several in a row had been a pipe.
        if(s.is(Blocks.LIGHTNING_ROD)){if(OVERHEAD.contains(place))return null;var along=s.getValue(LightningRodBlock.FACING);return l.getBlockState(at.relative(along)).is(Blocks.LIGHTNING_ROD)||l.getBlockState(at.relative(along.getOpposite())).is(Blocks.LIGHTNING_ROD)?"lightning rods for a pipe":null;}
        if(TrialBlock.is(s,TrialBlock.Kind.STILL_LAMP)){for(var side:Direction.Plane.HORIZONTAL)if(!PlainFaults.whole(l,at.relative(side)))return null;return "a hanging lamp sunk in the ceiling";}
        if(FRONTED.contains(s)){
            var way=s.getValue(HorizontalDirectionalBlock.FACING);
            if(!COURSE.contains(place)&&turned(s,l.getBlockState(at.relative(way)),l.getBlockState(at.relative(way.getOpposite()))))return "furniture with its front to the wall";
            if(!backed(s))return null;
        }
        if(backed(s))return !COURSE.contains(place)&&PlainFaults.free(l,at.relative(s.getValue(HorizontalDirectionalBlock.FACING).getOpposite()))?"furniture with nothing at its back":null;
        for(var end:ends(s))if(!goesOn(l,at,s,end))return s.getBlock() instanceof PowerBlock?"a cable that ends in the air":"a pipe that ends in the air";
        return fed(l,at,s)?null:"a fuse holder or a light with no cable to it";
    }
    /** What stands along a wall, and shows a bare back when it does not. */
    private static boolean backed(BlockState s){
        if(s.getBlock() instanceof VacantBlock)return switch(s.getValue(VacantBlock.KIND)){case WARDROBE,DRESSER,RADIATOR->true;default->false;};
        if(s.getBlock() instanceof HouseholdFurnitureBlock)return switch(s.getValue(HouseholdFurnitureBlock.KIND)){case CHEST_OF_DRAWERS,RADIATOR,WASHING_MACHINE,HALL_STAND,PAY_PHONE->true;default->false;};
        return false;
    }

    /** Where a length of pipe or cable goes on to out of its own block. A pipe's joint may be set into the wall behind it, and goes on there. */
    private static List<Direction> ends(BlockState s){
        if(TankBlock.is(s,TankBlock.Kind.PIPE)){var f=s.getValue(TankBlock.FACING);var left=f.getClockWise();var right=f.getCounterClockWise();
            return switch(s.getValue(TankBlock.STAGE)){case TankBlock.RUN->List.of(left,right);case TankBlock.RISE->List.of(Direction.UP,Direction.DOWN);case TankBlock.TEE->List.of(left,right,Direction.DOWN);
                case TankBlock.DOWN_LEFT->List.of(left,Direction.DOWN);case TankBlock.DOWN_RIGHT->List.of(right,Direction.DOWN);default->List.of();};}
        if(s.getBlock() instanceof TruantFittingBlock&&s.getValue(TruantFittingBlock.KIND)==TruantFittingBlock.Kind.PIPE){var f=s.getValue(TruantFittingBlock.FACING);return List.of(f.getClockWise(),f.getCounterClockWise());}
        var kind=PowerBlock.kind(s);if(kind==null||!kind.cable())return List.of();var f=s.getValue(PowerBlock.FACING);var left=f.getClockWise();var right=f.getCounterClockWise();
        return switch(s.getValue(PowerBlock.STAGE)){
            case PowerBlock.RUN,PowerBlock.LEFT_RIGHT->List.of(left,right);case PowerBlock.RISE->List.of(Direction.UP,Direction.DOWN);
            case PowerBlock.DOWN_RIGHT->List.of(Direction.DOWN,right);case PowerBlock.DOWN_LEFT->List.of(Direction.DOWN,left);case PowerBlock.UP_LEFT->List.of(Direction.UP,left);
            case PowerBlock.CORNER->List.of(left,f);case PowerBlock.DOWN_CORNER->List.of(Direction.DOWN,f);default->List.of(Direction.UP,Direction.DOWN,left,right);
        };
    }
    /** Whether something takes up a pipe or cable where it leaves its block: its next length, what it leads to, or the wall it goes through. */
    private static boolean goesOn(ServerLevel l,BlockPos at,BlockState s,Direction end){
        var next=at.relative(end);var t=l.getBlockState(next);var kind=PowerBlock.kind(s);
        if(kind==null){
            if(PlainFaults.whole(l,next))return true;if(t.getBlock()!=s.getBlock())return false;
            if(t.getBlock() instanceof TankBlock&&(t.getValue(TankBlock.KIND)!=TankBlock.Kind.PIPE||t.getValue(TankBlock.STAGE)==TankBlock.JOINT))return true;
            // Round the corner of a room: the next length lies along the wall this one comes to.
            return ends(t).contains(end.getOpposite())||end.getAxis()!=Direction.Axis.Y&&!ends(t).isEmpty()&&t.getValue(HorizontalDirectionalBlock.FACING)==end;
        }
        if(meets(kind,t,end))return true;
        // Through a wall one block thick, or into the housing of the motor behind it.
        return PlainFaults.whole(l,next)&&meets(kind,l.getBlockState(at.relative(end,2)),end)||PowerBlock.is(l.getBlockState(next.relative(s.getValue(PowerBlock.FACING).getOpposite())),PowerBlock.Kind.SHUTTER_BOX);
    }
    private static boolean meets(PowerBlock.Kind cable,BlockState t,Direction end){
        var kind=PowerBlock.kind(t);if(kind==null)return false;if(kind==cable)return ends(t).contains(end.getOpposite());
        int stage=t.getValue(PowerBlock.STAGE);if(kind.cable())return false;
        if(kind.holder())return (end==Direction.DOWN)==((stage&PowerBlock.SIDEWAYS)==0);
        if(kind==PowerBlock.Kind.WORK_LAMP)return stage<PowerBlock.FROM_ABOVE||(end==Direction.DOWN)==(stage<PowerBlock.FROM_LEFT);
        return kind==PowerBlock.Kind.LATCH||kind==PowerBlock.Kind.HOIST||kind==PowerBlock.Kind.SHUTTER_BOX;
    }
    /** And the other way about: a holder and a light have a cable at the side it is drawn on. */
    private static boolean fed(ServerLevel l,BlockPos at,BlockState s){
        var kind=PowerBlock.kind(s);if(kind==null)return true;int stage=s.getValue(PowerBlock.STAGE);var f=s.getValue(PowerBlock.FACING);
        var from=kind.holder()?(stage&PowerBlock.SIDEWAYS)==0?Direction.UP:f.getCounterClockWise():kind==PowerBlock.Kind.WORK_LAMP&&stage>=PowerBlock.FROM_ABOVE?stage>=PowerBlock.FROM_LEFT?f.getClockWise():Direction.UP:null;
        if(from==null)return true;
        for(int i=1;i<=2;i++){var by=l.getBlockState(at.relative(from,i));var cable=PowerBlock.kind(by);if(cable!=null&&cable.cable()&&ends(by).contains(from.getOpposite()))return true;if(!PlainFaults.whole(l,at.relative(from,i)))return false;}
        return false;
    }

    /** Spots of single halls and side rooms, and what the halls of one shape have in common. */
    static void look(PlainFaults.Here here){
        var l=here.l();var b=here.b();var place=here.place();var r=place.room();
        switch(place){
            case GRAY_CORRIDOR,FOLDED_MAZE,DEEP_MAZE,ABYSS_MAZE->{int n=0;BlockPos first=null;
                for(var at:BlockPos.betweenClosed(r.minX(),0,r.minZ(),r.maxX(),2,0))if(l.getBlockState(b.offset(at)).is(Blocks.WHITE_TERRACOTTA))for(var side:Direction.Plane.HORIZONTAL){var by=at.relative(side);if(r.isInside(by)&&by.getZ()<=0&&PlainFaults.free(l,b.offset(by))){n++;if(first==null)first=at.immutable();break;}}
                if(n>0)here.wrong("bare clay at the back of a recess, "+n+" cells",first);}
            case SERVICE_LANDING->{for(int z=-15;z<=-12;z++)here.reads("the bench against its wall","spruce_stairs","facing=east",8,0,z);}
            case STONE_LANDING->{for(int z=-15;z<=-12;z++)here.reads("the bench against its wall","stone_brick_stairs","facing=west",-10,0,z);}
            case PILLAR_HALL->{for(int z=-38;z<=-10;z+=7)for(int x=-1;x<=1;x++)if(worn(here,new BlockPos(x,0,z))!=(x!=0))here.wrong(x==0?"no worn boards in the line of the posts":"boards worn to either side of the posts",new BlockPos(x,-1,z));}
            case VAULTED_HALL->{for(int x:new int[]{-4,4})for(int z=-40;z<=-4;z++)if(z%6!=0){here.reads("one rail round the nave","hall_rail","",x,3,z);here.is("the upper windows over the doors too",Blocks.GRAY_STAINED_GLASS,x,11,z);}
                for(int x:new int[]{-4,4})for(int z:new int[]{-41,-3})here.none("bare clay behind the end window","white_terracotta",x,0,z,x,HallVariations.VAULT,z);
                for(int x=-2;x<=2;x++)for(int z:new int[]{-41,-3})here.is("a lintel over the low passage",Blocks.STRIPPED_SPRUCE_LOG,x,5,z);}
            case CRUMBLED_HALL->{int dirt=0,again=0;for(int x=-2;x<=2;x++)for(int z=HallVariations.PIT_NEAR;z-5>=HallVariations.PIT_FAR;z--)if(l.getBlockState(b.offset(x,HallVariations.PIT_FLOOR,z)).is(Blocks.COARSE_DIRT)){dirt++;if(l.getBlockState(b.offset(x,HallVariations.PIT_FLOOR,z-5)).is(Blocks.COARSE_DIRT))again++;}
                if(dirt==0||again*2>dirt)here.wrong("rubble as it fell, and "+again+" of "+dirt+" patches of dirt come again five blocks on",new BlockPos(0,HallVariations.PIT_FLOOR,-10));}
            // Clay at the foot of the wall round either door of the camp, and rock laid in turns like the squares of a chessboard.
            case EXPLORER_CAMP->{int bare=0,pairs=0,differ=0;BlockPos first=null;
                for(var at:BlockPos.betweenClosed(r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0)){var s=l.getBlockState(b.offset(at));if(!s.is(Blocks.WHITE_TERRACOTTA)&&!s.is(Blocks.LIGHT_GRAY_TERRACOTTA)&&!s.is(Blocks.SMOOTH_STONE))continue;
                    for(var side:Direction.values()){var by=at.relative(side);if(r.isInside(by)&&by.getZ()<=0&&PlainFaults.free(l,b.offset(by))){bare++;if(first==null)first=at.immutable();break;}}}
                if(bare>0)here.wrong("clay and smooth stone left among the rock, "+bare+" cells",first);
                for(int x:new int[]{-6,6})for(int z=-14;z<=-1;z++)for(int y=0;y<=4;y++)for(var next:List.of(new BlockPos(x,y,z+1),new BlockPos(x,y+1,z))){if(next.getZ()>-1||next.getY()>4)continue;pairs++;if(!l.getBlockState(b.offset(x,y,z)).is(l.getBlockState(b.offset(next)).getBlock()))differ++;}
                if(differ*4>pairs*3)here.wrong("rock laid like a chessboard, "+differ+" of "+pairs+" stones unlike the next",new BlockPos(6,0,-1));}
            // Bare stairs for chairs and a fence post with a pressure plate for a table, out in the room with their backs to nothing.
            case NESTED_ROOMS,DUPLICATE_ROOMS,MIRROR_HALL->{int seats=0;for(var name:new String[]{"dark_oak_stairs","spruce_stairs","dark_oak_pressure_plate"})here.none("a plain block for a chair or a table",name,r.minX(),0,r.minZ(),r.maxX(),2,0);
                for(var at:BlockPos.betweenClosed(r.minX(),0,r.minZ(),r.maxX(),0,0)){var s=l.getBlockState(b.offset(at));if(!(s.getBlock() instanceof HouseholdFurnitureBlock))continue;seats++;if(!PlainFaults.whole(l,b.offset(at.relative(s.getValue(HouseholdFurnitureBlock.FACING).getOpposite()))))here.wrong("its back to the wall",at.immutable());}
                if(seats<3)here.wrong("chairs along the walls, and it has "+seats,new BlockPos(0,0,-5));}
            // What stands in the dust had stood on a clean square of floor.
            case DUST_HALL,SPRUNG_ROOMS,STONE_DUST->{int stood=0;for(var at:BlockPos.betweenClosed(r.minX(),0,r.minZ(),r.maxX(),0,0)){var s=l.getBlockState(b.offset(at));if(!TraceBlock.is(s,TraceBlock.Kind.TABLE)&&!(s.is(Blocks.LANTERN)&&!s.getValue(LanternBlock.HANGING)))continue;
                    stood++;var under=PlainFaults.id(l.getBlockState(b.offset(at).below()));if(!under.equals("trace_boards_dusty")&&!under.equals("trace_flags_gritty"))here.wrong("dust up to the feet of what stands in it",at.below());}
                if(stood==0)here.wrong("a table in the dust",new BlockPos(0,0,-24));}
            case DRAFT_ROOM->{curtains(here);here.is("the copper against its wall",Blocks.CAULDRON,6,0,-2);here.is("the sink under its shelf",Blocks.CAULDRON,-5,0,-19);
                here.reads("a scrubbed table under the window","pantry_fitting","kind=table",6,0,-15);here.reads("a basket for what is dry","hall_fitting","kind=basket",6,0,-7);here.reads("a stool","hall_fitting","kind=stool",-5,0,-2);
                here.none("a bare stair for a seat","spruce_stairs",-6,0,-19,6,0,-1);}
            case VENT_ROOMS->{curtains(here);here.is("the chair against its wall",Blocks.SPRUCE_STAIRS,3,0,-27);}
            case AIRING_ROOMS->curtains(here); // What its walls wear stands in OwnPaperTests.
            case NIGHT_OPERATOR->{int notes=0;for(var at:BlockPos.betweenClosed(r.minX(),0,r.minZ(),r.maxX(),r.maxY(),0)){var s=l.getBlockState(b.offset(at));if(s.getBlock() instanceof ExchangeBlock&&s.getValue(ExchangeBlock.KIND)==ExchangeBlock.Kind.NOTES)notes++;}if(notes!=1)here.wrong("one board of notes, and it has "+notes,new BlockPos(5,1,-4));}
            // The kitchen's far end was dark, its cupboards hung out of reach, and its own ceiling lay over the yard.
            case FAMILIAR_KITCHEN->{for(int z:new int[]{-12,-4})here.reads("a light at each end of the kitchen","tract_house","kind=ceiling_light",3,5,z);for(int z:new int[]{-3,-4,-10,-11})here.reads("a cupboard within reach","tract_house","kind=wall_cabinet",-5,2,z);
                all(here,"night over the yard",Blocks.BLACK_CONCRETE,-30,6,-14,-7,6,-1);}
            // The ceiling's track lay between a partition's hangers, not over them.
            case FOLDING_ROOM,FOLDED_ROOMS->{for(var q:FoldingRooms.partitions(place))for(int z=q.north();z<=q.south();z++)for(int x:q.x1()-q.x0()>=6?new int[]{q.x0(),(q.x0()+q.x1())/2,q.x1()}:new int[]{q.x0(),q.x1()})here.is("the track over a partition's hanger",PuzzleRegistry.foldMaterial("ceiling_track"),x,5,z);}
            // The room's paneling ran on down past the boards, to a floor of brick.
            case STILL_LIGHT->{for(int x:new int[]{-5,5})all(here,"brick down the sides of the trough",TrialRegistry.material("still_under"),x,-3,TrialRooms.FIELD_FAR,x,-2,TrialRooms.FIELD_NEAR);}
            // The way on stood open behind one of three shelves, and said which.
            case SPHINX_SHELF->{for(int x:SphinxShelf.SHELVES)here.filled("rock behind each of the shelves alike",x,0,SphinxShelf.WALL_Z,x,1,SphinxShelf.WALL_Z);}
            case TRUANT_CHALK->{here.reads("the arrow chalked on the wall","truant_fitting","kind=arrow",0,1,-10);here.filled("the wall it is chalked on",0,0,-11,0,2,-11);}
            case QUIET_SPARE->{for(var at:BlockPos.betweenClosed(-4,0,-10,4,0,-1)){var s=l.getBlockState(b.offset(at));boolean along=s.is(Blocks.BARREL)||s.getBlock() instanceof VacantBlock||s.getBlock() instanceof HouseholdFurnitureBlock&&s.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE;if(!along)continue;
                    boolean wall=false;for(var side:Direction.Plane.HORIZONTAL)wall|=PlainFaults.whole(l,b.offset(at.relative(side)))&&(Math.abs(at.relative(side).getX())==5||at.relative(side).getZ()==-11);if(!wall)here.wrong("furniture against the walls",at.immutable());}}
            // A dim white wall behind the panes for daylight, and its posts set to one side.
            case QUIET_SUNROOM->{var day=OrdinaryHallRegistry.material("daylight");all(here,"daylight behind the panes",day,-7,1,-13,7,5,-13);all(here,"daylight over the skylight",day,-7,7,-11,7,7,-1);
                for(int x=1;x<=7;x++)if(!l.getBlockState(b.offset(x,3,-12)).is(l.getBlockState(b.offset(-x,3,-12)).getBlock()))here.wrong("the panes alike to the left and the right",new BlockPos(x,3,-12));}
            case QUIET_READING->{for(int y=0;y<=1;y++)here.is("brick at the back of the firebox",Blocks.BRICKS,-3,y,-16);here.none("a rug of single squares, with holes under the chairs","brown_carpet",-5,0,-15,5,0,0);
                for(int x=-4;x<=-2;x++)for(int z=-13;z<=-10;z++)here.reads("one rug under both chairs","rug_floor","tone=brown",x,-1,z);here.reads("a table under the lamp","read_fitting","part=side_table",-1,0,-12);here.reads("the lamp on its table","read_fitting","part=lamp",-1,1,-12);}
            case HEADER_TANK->{marks(here,HeaderTanks.EARLY_PIT,-2,-4);joints(here);}
            case HEADER_TANKS->{marks(here,HeaderTanks.NEAR,-2,-4);marks(here,HeaderTanks.FAR,-2,-5);joints(here);}
            // Roofs of low side ways that jutted into the lane they open on.
            case PARALLEL_PASSAGE->{foot(here);rail(here);here.open("the lane before a side way",-3,3,-19,-3,3,-17);here.open("the lane before a side way",3,3,-9,3,3,-7);all(here,"one ceiling over the way in",HallRegistry.surface("ceiling"),-1,4,-4,0,4,-1);}
            case FALLING_PLASTER->{foot(here);rail(here);}
            case DELIVERY_PASSAGE->foot(here);
            // New slabs among old boards; a flight that ran into the lid of the passage under it; a slab of plaster under the ceiling; and every
            // lamp on the upper floor, with the foot of the stair black inside its own door.
            case BACK_STAIR->{foot(here);here.none("a spruce slab for a tread","spruce_slab",r.minX(),0,r.minZ(),r.maxX(),r.maxY(),0);here.open("the room over the upper passage",1,7,-23,2,8,-16);
                for(int x=3;x<=5;x++){here.filled("the second flight up to the ceiling",x,6,-23,x,6,-21);here.is("its last tread",OrdinaryHallRegistry.FITTING.get(),x,7,-22);here.filled("the second flight up to the ceiling",x,7,-23,x,7,-23);}here.open("the way under the second flight",3,4,-23,5,5,-21);
                here.reads("a lamp over the foot of the stair","trial_fitting","kind=still_lamp",0,4,-3);here.reads("a lamp in the room behind the stair","trial_fitting","kind=still_lamp",1,2,-18);}
            case CROSSED_GALLERIES->{here.open("the gallery at its own height",-2,5,-5,-2,5,-3);for(int n=0;n<8;n++)for(int x=-8;x<=-6;x++)if((7-n)%2==0&&n<7)here.is("the stair's own treads",OrdinaryHallRegistry.material("atrium_step"),x,-4+(7-n)/2-1,-6-n);}
            case THREE_VAULTS->{here.open("the vault before the last door",-1,3,-41,1,3,-41);here.open("the vault before the side door",-6,3,-22,-6,3,-20);for(int z:new int[]{-7,-21,-35})here.reads("a lamp in the middle of each vault","trial_fitting","kind=still_lamp",0,3,z);}
            case STEAM_WALK->{for(int z:HallwayVariants.STEAM_BAYS)here.reads("a tee over each outlet","tank_fitting","kind=pipe,stage=3",-2,2,z);}
            case FIRE_DOORS->{int from=FireDoors.NEAR;for(int i=0;i<=FireDoors.DOORS.length;i++){int to=i<FireDoors.DOORS.length?FireDoors.DOORS[i]+1:FireDoors.FAR;int lamps=0,by=99;
                    for(int z=to;z<=from;z++)if(l.getBlockState(b.offset(0,3,z)).is(Blocks.SEA_LANTERN)){lamps++;by=Math.min(by,Math.abs(2*z-from-to));}
                    if(lamps!=1||by>1)here.wrong("one lamp in the middle of the stretch from "+from+" to "+to+", and it has "+lamps,new BlockPos(0,3,(from+to)/2));from=to-2;}}
            // The cable of an indoor board had been nailed up a pole out of doors.
            case DOWNED_LINE->{for(int y=0;y<=5;y++)here.reads("the wire down its pole","hallway_fitting","kind=cable",2,y,-19);}
            // Doors framed in whole blocks of pale wood.
            case WHEEL->{casing(here,WheelHouse.FRONT_DOOR,Direction.EAST);for(var room:WheelHouse.ROOMS){casing(here,room.back(),Direction.EAST);casing(here,room.forward(),Direction.EAST);}casing(here,WheelHouse.MOTHERS.back(),Direction.EAST);}
            case BEDROOM_HALL->{for(int x:new int[]{-2,2})for(int z:OrdinaryHalls.BEDROOM_DOORS)casing(here,new BlockPos(x,0,z),Direction.SOUTH);casing(here,new BlockPos(0,0,OrdinaryHalls.BEDROOM_FAR),Direction.EAST);}
            default->{}
        }
        if(HallVariations.added(place))hall(here);
        if(PaintFinish.finishes(place))painted(here);
        lamps(here);
        if(LabyrinthMaze.isMaze(place))folds(here);
    }
    /** One rail from curtain to curtain, over the window between them; and a vent in a wall can be taken hold of anywhere on its face. */
    private static void curtains(PlainFaults.Here here){
        var l=here.l();var b=here.b();var r=here.place().room();
        for(var at:BlockPos.betweenClosed(r.minX(),0,r.minZ(),r.maxX(),r.maxY(),0)){var s=l.getBlockState(b.offset(at));if(!(s.getBlock() instanceof DraftBlock))continue;var kind=s.getValue(DraftBlock.KIND);
            if(kind==DraftBlock.Kind.SASH||kind==DraftBlock.Kind.LOUVRE){var before=at.relative(s.getValue(DraftBlock.FACING));if(!DraftBlock.is(l.getBlockState(b.offset(before)),DraftBlock.Kind.CURTAIN))here.wrong("one rail from curtain to curtain",before);}
            if((kind==DraftBlock.Kind.VENT||kind==DraftBlock.Kind.LOUVRE)&&!Block.isShapeFullBlock(s.getShape(l,b.offset(at))))here.wrong("the whole face of it to take hold of",at.immutable());}
    }
    /** Every cell of the box is of this block; said once, with how many are not. */
    private static void all(PlainFaults.Here here,String what,Block want,int x0,int y0,int z0,int x1,int y1,int z1){
        int n=0;BlockPos first=null;for(var at:BlockPos.betweenClosed(x0,y0,z0,x1,y1,z1))if(!here.l().getBlockState(here.b().offset(at)).is(want)){n++;if(first==null)first=at.immutable();}
        if(n>0)here.wrong(what+", and "+n+" cells are not",first);
    }
    /**
     * The line the water left goes all round a pit: it is on the block behind a ladder and behind a pipe's mouth as well. (The two pits of the
     * deep rooms have one wall between them, two blocks thick; behind the mouth in it is the other pit's side.)
     */
    private static void marks(PlainFaults.Here here,HeaderTanks.Pit pit,int mark,int faint){
        var l=here.l();var b=here.b();
        for(int y:new int[]{mark,faint})for(int x=-3;x<=3;x++)for(int z=pit.z1()-1;z<=pit.z0()+1;z++){
            boolean ends=z==pit.z1()-1||z==pit.z0()+1,sides=Math.abs(x)==3;if(ends==sides)continue;
            var at=new BlockPos(x,y,z);if(at.equals(HeaderTanks.NEAR_MOUTH))continue;
            if(!PlainFaults.whole(l,b.offset(at)))at=ends?at.offset(0,0,z>pit.z0()?1:-1):at.offset(x>0?1:-1,0,0);
            here.is("the line round the pit",PuzzleRegistry.tankMaterial(y==mark?"mark":"faint"),at.getX(),at.getY(),at.getZ());
        }
    }
    private static void joints(PlainFaults.Here here){var r=here.place().room();here.none("a pipe's joint in the place of a board of the ceiling","tank_fitting",r.minX(),6,r.minZ(),r.maxX(),6,0);}

    /** A plaster hall has a baseboard wherever its wall stands on its own boards; along a flight of stairs there is none. */
    private static void foot(PlainFaults.Here here){along(here,"a baseboard along the foot of the walls",true);}
    /** And a rail under its ceiling, where that is four blocks up. */
    private static void rail(PlainFaults.Here here){along(here,"a rail under the ceiling",false);}
    private static void along(PlainFaults.Here here,String what,boolean foot){
        var l=here.l();var b=here.b();var r=here.place().room();int n=0;BlockPos first=null;
        for(var at:BlockPos.betweenClosed(r.minX()+1,foot?0:3,r.minZ()+1,r.maxX()-1,foot?r.maxY()-1:3,-1)){
            if(!PlainFaults.free(l,b.offset(at))||!PlainFaults.id(l.getBlockState(b.offset(at).relative(foot?Direction.DOWN:Direction.UP))).startsWith(foot?"hall_floor":"hall_")||flight(here.place(),at))continue;
            for(var side:Direction.Plane.HORIZONTAL){var wall=at.relative(side);if(wall.getZ()<=0&&PlainFaults.id(l.getBlockState(b.offset(wall))).startsWith("hall_plaster")){n++;if(first==null)first=wall;}}
        }
        if(n>0)here.wrong(what+", and "+n+" cells go without",first);
    }
    private static boolean flight(LabyrinthPlace place,BlockPos at){return place==LabyrinthPlace.BACK_STAIR&&at.getX()>=3&&at.getX()<=5&&(at.getZ()<=-5&&at.getZ()>=-12||at.getZ()<=-16&&at.getY()>=5);}
    /** The casing of a door: jambs, corners and head cut from the wall's own paper. */
    private static void casing(PlainFaults.Here here,BlockPos door,Direction across){
        int n=0;for(int side=-1;side<=1;side++)for(int y=0;y<=2;y++)if((side!=0||y==2)&&!here.l().getBlockState(here.b().offset(door.relative(across,side).above(y))).is(OrdinaryHallRegistry.CASING.get()))n++;
        if(n>0)here.wrong("a casing round the door, and "+n+" cells of seven are something else",door.relative(across));
    }
    /**
     * 0.4.841 (docs/HALLS_0_4_841.md): what is held of every hall of these shapes. A beam goes from wall to wall, also where it passes a
     * door. Along the foot of a stone hall's walls runs one band (the wall round the door a reader came by is laid anew at every arrival).
     * Boards are worn in a line, not one by itself. And under a door lie the hall's own boards.
     */
    private static void hall(PlainFaults.Here here){
        var l=here.l();var b=here.b();var place=here.place();var open=HallVariations.shell(place);int roof=HallVariations.roof(place);boolean stone=!HallVariations.domestic(place);
        for(var cell:open){
            if(place!=LabyrinthPlace.VAULTED_HALL&&Math.floorMod(cell.getZ(),8)==3&&PlainFaults.free(l,b.offset(cell).above(roof)))here.wrong("a beam from wall to wall",cell.above(roof));
            if(stone)for(var side:Direction.Plane.HORIZONTAL){var wall=cell.relative(side);
                if(wall.getZ()<=0&&!open.contains(wall)&&PlainFaults.whole(l,b.offset(wall))&&!l.getBlockState(b.offset(wall)).is(HallRegistry.stone("carved")))here.wrong("the carved band along the foot of the walls",wall);}
            if(stone&&l.getBlockState(b.offset(cell).below()).is(Blocks.POLISHED_DIORITE))here.wrong("one floor of flags",cell.below());
            if(!stone&&alone(here,cell))here.wrong("boards worn in a line, and this one is by itself",cell.below());
        }
        if(!stone)for(var door:place.doors()){var under=door.rel().below();if(!door.name().equals("entry")&&!HallRegistry.is(l.getBlockState(b.offset(under))))here.wrong("the hall's own boards under a door",under);}
    }
    private static boolean worn(PlainFaults.Here here,BlockPos cell){return board(here,cell).startsWith("hall_floor_worn");}
    private static String board(PlainFaults.Here here,BlockPos cell){return PlainFaults.id(here.l().getBlockState(here.b().offset(cell).below()));}
    /** A worn board with none beside it, though the floor goes on before or behind it; what is left standing over a pit has lost its neighbors. */
    private static boolean alone(PlainFaults.Here here,BlockPos cell){
        if(!worn(here,cell))return false;for(var side:Direction.Plane.HORIZONTAL)if(worn(here,cell.relative(side)))return false;
        var on=board(here,cell).endsWith("_x")?Direction.EAST:Direction.SOUTH;return board(here,cell.relative(on)).startsWith("hall_floor")||board(here,cell.relative(on.getOpposite())).startsWith("hall_floor");
    }

    /** A painted hall's band runs along the foot of its walls behind whatever stands before them too, and none of the shell shows bare there. */
    private static void painted(PlainFaults.Here here){
        var l=here.l();var b=here.b();var r=here.place().room();var shell=PaintFinish.shellOf(here.place());
        for(var at:BlockPos.betweenClosed(r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0)){
            var s=l.getBlockState(b.offset(at));boolean foot=s.is(HallRegistry.paint("dado"))||s.is(HallRegistry.paint("panel_low"));if(!foot&&!shell.contains(s.getBlock()))continue;
            for(var side:Direction.Plane.HORIZONTAL){var by=at.relative(side);if(!r.isInside(by))continue;
                if(!foot&&stands(l,b.offset(by)))here.wrong("the bare shell behind "+PlainFaults.id(l.getBlockState(b.offset(by))),at);
                if(foot&&PlainFaults.free(l,b.offset(by))&&stands(l,b.offset(by).below()))here.wrong("the band at the foot of the wall a block up, behind "+PlainFaults.id(l.getBlockState(b.offset(by).below())),at);}
        }
    }
    /** Something that stands about in a hall: neither room nor wall, and not what lies under its boards. */
    private static boolean stands(ServerLevel l,BlockPos at){
        var block=l.getBlockState(at).getBlock();
        return !PlainFaults.free(l,at)&&!PlainFaults.whole(l,at)&&!(block instanceof DoorBlock)&&(PlainFaults.free(l,at.above())||l.getBlockState(at.above()).is(block));
    }
    /**
     * And of every room the finishing pass hangs its lamps in: there is light at every door, and no side of the room is left dark because
     * another was lit first. The floor is looked at in thirds, from west to east and from the far end to the door; dark is a light of three
     * or less.
     */
    private static void lamps(PlainFaults.Here here){
        var place=here.place();if(!ScenePolish.lit(place))return;
        var floor=ScenePolish.reachableFloor(here.l(),here.b(),place);var dark=new HashSet<>(ScenePolish.darkFloor(here.l(),here.b(),place));
        // Whoever comes in sees where they are, and that there is a way on.
        for(var door:place.doors()){var at=ScenePolish.step(here.b(),door);if(dark.contains(at))here.wrong("the floor before the door '"+door.name()+"' in the dark",at.subtract(here.b()));}
        if(floor.size()<200)return;int all=100*dark.size()/floor.size();
        for(boolean across:new boolean[]{true,false}){
            var at=new int[3];var black=new int[3];int least=Integer.MAX_VALUE,most=Integer.MIN_VALUE;
            for(var cell:floor){int n=across?cell.getX():cell.getZ();least=Math.min(least,n);most=Math.max(most,n);}
            if(most-least<17)continue;
            for(var cell:floor){int third=Math.min(2,(across?cell.getX()-least:cell.getZ()-least)*3/(most-least+1));at[third]++;if(dark.contains(cell))black[third]++;}
            for(int i=0;i<3;i++)if(at[i]>=40&&100*black[i]/at[i]>all+35)here.wrong(100*black[i]/at[i]+" of 100 cells dark in the "+(across?new String[]{"western","middle","eastern"}[i]:new String[]{"far","middle","near"}[i])+" third, and "+all+" of 100 in the whole",new BlockPos(0,0,-1));
            if(at[0]>=40&&at[2]>=40&&Math.abs(100*black[0]/at[0]-100*black[2]/at[2])>50)here.wrong(100*black[0]/at[0]+" of 100 cells dark at its "+(across?"western":"far")+" end, and "+100*black[2]/at[2]+" at the other",new BlockPos(0,0,-1));
        }
    }
    /**
     * Whoever crosses the middle of a maze's fold is moved in mid step to the same spot of its twin, so the two must look the same: the same
     * blocks as far as they are seen from there, and dark or lit alike.
     */
    private static void folds(PlainFaults.Here here){
        var l=here.l();var b=here.b();var all=LabyrinthMaze.layout(l.getServer(),here.place()).sleeves();var dark=new HashSet<>(ScenePolish.darkFloor(l,b,here.place()));
        for(int i=0;i<all.size()/2;i++){
            var one=all.get(i);var other=all.get(all.size()-1-i);int unlike=0,black=0,cells=0;
            for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)for(int y=-1;y<=4;y++){var at=new BlockPos(x,y,z);if(!l.getBlockState(b.offset(one.block(at))).equals(l.getBlockState(b.offset(other.block(at)))))unlike++;}
            for(int x=-1;x<=1;x++)for(int z=-4;z<=4;z++){var at=new BlockPos(x,0,z);cells++;black+=(dark.contains(b.offset(one.block(at)))?1:0)-(dark.contains(b.offset(other.block(at)))?1:0);}
            if(unlike>0)here.wrong("a fold whose two sides differ in "+unlike+" cells",one.center());
            if(Math.abs(black)>cells/4)here.wrong("a fold with "+Math.abs(black)+" of "+cells+" cells darker on one side than on the other",one.center());
        }
    }
}
