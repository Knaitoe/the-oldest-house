package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 0.4.845: walls one block thick between two rooms, each side in the paper of the room it stands in. Such a wall had been one block of one paper, so one of the two
 * rooms wore the other's.
 * <p>
 * Two papers that meet in a wall are a block of their own (LinedWallBlock): the first is on the side it faces and at both ends, the second on its back. In an outer
 * wall the brick is the first, so that a window's opening is brick from the street. A house lays its walls and cuts out its rooms as before, and then has them papered
 * here by a list of what each room wears. Drawn by tools/draw_party_walls.py from the papers' own pictures.
 */
public final class PartyWalls {
    private PartyWalls(){}
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final Map<String,DeferredBlock<LinedWallBlock>> PAIRS=new LinkedHashMap<>();
    /**
     * The papers that meet in a wall somewhere, by the names of their blocks: the one on its face, the one on its back. A block that comes in kinds has the kind in
     * brackets, and one of the game's own has its prefix. The same two the other way around stand beside a doorway that is seen into from the second one's room.
     */
    private static final List<String> MEET=List.of(
        "repair_paper repair_kitchen_paper","repair_paper repair_bedroom_paper","repair_paper repair_bedroom_foot","repair_paper repair_bath_tile","repair_bedroom_paper repair_bath_tile",
        "repair_kitchen_paper repair_paper","repair_bedroom_paper repair_paper","repair_bedroom_foot repair_paper","repair_bath_tile repair_paper",
        "hdi_hall_skirting hdi_kitchen_tile","hdi_hall_paper hdi_kitchen_tile_top","hdi_hall_rail hdi_kitchen_paint",
        "hdi_hall_skirting hdi_sitting_skirting","hdi_hall_paper hdi_sitting_paper","hdi_hall_rail hdi_sitting_paper",
        "hdi_hall_skirting hdi_bedroom_skirting","hdi_hall_paper hdi_bedroom_paper","hdi_hall_rail hdi_bedroom_paper",
        "hdi_hall_skirting hdi_bath_tile","hdi_hall_paper hdi_bath_border","hdi_hall_rail hdi_bath_paint",
        "hdi_hall_paper hdi_hall_rail","hdi_sitting_skirting hdi_hall_skirting","hdi_sitting_paper hdi_hall_paper",
        "uncanny_home_hall_paper uncanny_home_child_paper","uncanny_home_hall_paper uncanny_home_parents_paper",
        "uncanny_home_child_paper uncanny_home_hall_paper","uncanny_home_parents_paper uncanny_home_hall_paper",
        "sp_paper sp_kitchen","sp_paper sp_tile","sp_kitchen sp_tile","sp_brick sp_paper","sp_paper sp_brick",
        "pfy_paper pfy_stripe","pfy_tile pfy_paper",
        "vacant_brick vacant_wallpaper","vacant_plaster vacant_wallpaper",
        "longer_plaster longer_corridor",
        "minecraft:bricks draft_plaster","minecraft:bricks manor[kind=wainscot]","minecraft:bricks manor[kind=damask]","minecraft:bricks manor[kind=cornice]",
        "cottage[kind=whitewash] cottage[kind=wainscot]","cottage[kind=whitewash] cottage[kind=wallpaper]",
        "swimmer_wall_tile swimmer_blockwork","swimmer_wall_band swimmer_blockwork",
        "nursery_wallpaper minecraft:smooth_sandstone",
        "trace_panel draft_plaster","trace_paper draft_plaster","minecraft:smooth_stone draft_plaster","draft_plaster minecraft:smooth_stone",
        "stanley[kind=rose] stanley[kind=white_tile]","hotel_wainscot stanley[kind=white_tile]",
        "minecraft:white_terracotta collapse_plaster","minecraft:smooth_sandstone collapse_plaster","minecraft:chiseled_sandstone collapse_plaster","minecraft:smooth_sandstone zampano_paneling",
        "list_paneling list_drywall","usher[kind=tapestry] usher[kind=stone]","winchester_wallpaper winchester_seance_paper",
        "waxworks_panel waxworks_block","waxworks_paper waxworks_block","dead_air_mud dead_air_velvet",
        "hall_skirting minecraft:light_blue_terracotta","hall_plaster minecraft:light_blue_terracotta","hall_rail minecraft:light_blue_terracotta",
        "hall_skirting minecraft:yellow_terracotta","hall_plaster minecraft:yellow_terracotta","hall_rail minecraft:yellow_terracotta",
        "minecraft:light_gray_terracotta minecraft:yellow_terracotta","hall_skirting minecraft:light_gray_terracotta",
        "not_yet_wall kept_casing","not_yet_dado kept_casing","kept_casing not_yet_wall","kept_casing not_yet_dado","kept_flock kept_casing",
        "uncanny_dark_wood uncanny_parlor_paper","uncanny_parlor_paper uncanny_dark_wood","off_season_hall_paper off_season_paper");
    /** Boards and tiles laid over a room that is not to look up at them: what lies on top, and the ceiling beneath. */
    private static final List<String> OVERHEAD=List.of("minecraft:oak_planks draft_plaster","minecraft:smooth_quartz draft_plaster","minecraft:spruce_planks draft_plaster");
    private static final Map<String,DeferredBlock<Block>> FLOORS=new LinkedHashMap<>();
    static{
        for(var two:MEET){var names=two.split(" ");PAIRS.put(two,BLOCKS.register("wall_"+plain(names[0])+"__"+plain(names[1]),()->wall(names[0])));}
        for(var two:OVERHEAD){var names=two.split(" ");FLOORS.put(two,BLOCKS.register("floor_"+plain(names[0])+"__"+plain(names[1]),()->floor(names[0])));}
    }
    /** They all go by one name. */
    private static LinedWallBlock wall(String front){return new LinedWallBlock(like(front).noLootTable()){@Override public String getDescriptionId(){return "block."+TheOldestHouse.MOD_ID+".papered_wall";}};}
    private static Block floor(String top){return new Block(like(top).noLootTable()){@Override public String getDescriptionId(){return "block."+TheOldestHouse.MOD_ID+".ceiled_floor";}};}
    /** After every house's own materials, which these are made after. */
    public static void register(IEventBus bus){BLOCKS.register(bus);}
    private static String plain(String paper){return paper.replace("minecraft:","").replaceAll("\\[kind=(\\w+)]","_$1");}
    /** As hard and as loud as the paper on its face. The blocks that come in kinds are made like boards, and ask a state for its kind to tell how it shines. */
    private static BlockBehaviour.Properties like(String paper){
        if(paper.endsWith("]"))return BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(.8F);
        var id=paper.contains(":")?ResourceLocation.parse(paper):ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,paper);
        return BlockBehaviour.Properties.ofFullCopy(BuiltInRegistries.BLOCK.getOptional(id).orElseThrow(()->new IllegalStateException("No paper called "+paper)));
    }
    private static String name(BlockState paper){
        var id=BuiltInRegistries.BLOCK.getKey(paper.getBlock());String name=id.getNamespace().equals(TheOldestHouse.MOD_ID)?id.getPath():id.toString();
        for(var p:paper.getProperties())if(p.getName().equals("kind"))return name+"[kind="+value(paper,p)+"]";
        return name;
    }
    private static <T extends Comparable<T>> String value(BlockState s,Property<T> p){return p.getName(s.getValue(p));}
    /** A wall of two papers laid by hand: the one on the side it faces, the one on its back. */
    static BlockState lined(BlockState face,BlockState back,Direction facing){return pair(PAIRS,face,back).defaultBlockState().setValue(LinedWallBlock.FACING,facing);}
    /** A floor that is the ceiling of the room below it. */
    static BlockState overhead(BlockState floor,BlockState ceiling){return pair(FLOORS,floor,ceiling).defaultBlockState();}
    private static <B extends Block> B pair(Map<String,DeferredBlock<B>> laid,BlockState one,BlockState other){
        String two=name(one)+" "+name(other);var found=laid.get(two);if(found==null)throw new IllegalStateException("Nothing is made of "+two);return found.get();
    }

    /** A room: the cells of its air, and what its walls wear at a height. */
    public record Room(int x0,int y0,int z0,int x1,int y1,int z1,IntFunction<BlockState> paper){
        boolean holds(BlockPos at){return at.getX()>=x0&&at.getX()<=x1&&at.getY()>=y0&&at.getY()<=y1&&at.getZ()>=z0&&at.getZ()<=z1;}
    }
    /** A room in one paper from the floor to the ceiling. */
    public static Room room(int x0,int y0,int z0,int x1,int y1,int z1,BlockState paper){return new Room(x0,y0,z0,x1,y1,z1,y->paper);}
    /** A room whose lowest and highest course are of their own. */
    public static Room room(int x0,int y0,int z0,int x1,int y1,int z1,BlockState low,BlockState between,BlockState high){
        return new Room(x0,y0,z0,x1,y1,z1,y->y==y0?low:y==y1?high:between);
    }
    /**
     * Papers the walls of these rooms, which are all laid and cut out by now. Where two rooms share a cell of air, the one named first is asked. A wall that has a room
     * on one side and the open air on the other keeps its own material there. Only cells of these papers, and of the other materials named, are laid anew; doors,
     * windows and whatever else is let into a wall stay as they are.
     */
    public static void paper(ServerLevel l,BlockPos b,List<Room> rooms,BlockState... others){
        var walls=new HashSet<String>();for(var other:others)walls.add(name(other));
        var cells=new LinkedHashSet<BlockPos>();
        for(var r:rooms)for(int y=r.y0();y<=r.y1();y++){
            walls.add(name(r.paper().apply(y)));
            for(int x=r.x0();x<=r.x1();x++){cells.add(new BlockPos(x,y,r.z0()-1));cells.add(new BlockPos(x,y,r.z1()+1));}
            for(int z=r.z0();z<=r.z1();z++){cells.add(new BlockPos(r.x0()-1,y,z));cells.add(new BlockPos(r.x1()+1,y,z));}
        }
        for(var at:cells){
            var now=BuildBlocks.state(l,b.offset(at));if(!walls.contains(name(now)))continue;
            var sides=new EnumMap<Direction,BlockState>(Direction.class);
            for(var d:Direction.Plane.HORIZONTAL){var beside=at.relative(d);var worn=worn(rooms,beside);if(worn!=null&&open(l,b.offset(beside)))sides.put(d,worn);}
            for(var d:List.copyOf(sides.keySet()))if(!sides.containsKey(d.getOpposite())&&open(l,b.offset(at.relative(d.getOpposite()))))sides.put(d.getOpposite(),now);
            // A shut door hangs on the far side of its opening from where it faces, so what lines the opening belongs to the room on that side.
            for(var d:LINES){
                var door=BuildBlocks.state(l,b.offset(at.relative(d)));if(!(door.getBlock() instanceof DoorBlock)||door.getValue(DoorBlock.FACING).getAxis()==d.getAxis())continue;
                var worn=worn(rooms,(d==Direction.DOWN?at:at.relative(d)).relative(door.getValue(DoorBlock.FACING)));if(worn!=null)sides.put(d,worn);
            }
            var wall=wall(sides,now);if(wall!=now)BuildBlocks.set(l,b.offset(at),wall,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
    }
    /** Where a doorway can be that a wall lines: beside it, or under it. */
    private static final List<Direction> LINES=List.of(Direction.NORTH,Direction.SOUTH,Direction.WEST,Direction.EAST,Direction.DOWN);
    /** Whether a wall beside this cell is seen from it. */
    private static boolean open(ServerLevel l,BlockPos at){return !BuildBlocks.state(l,at).isSolidRender(l,at);}
    private static BlockState worn(List<Room> rooms,BlockPos at){for(var r:rooms)if(r.holds(at))return r.paper().apply(at.getY());return null;}
    /** The block that shows each side what it should. A pair's back is one side of it, and its face the other three, the top and the foot. Where either of two could be the face, it is the one listed first. */
    private static BlockState wall(Map<Direction,BlockState> sides,BlockState now){
        var worn=new LinkedHashMap<String,BlockState>();for(var side:sides.values())worn.putIfAbsent(name(side),side);
        var names=List.copyOf(worn.keySet());
        if(names.size()==1)return names.getFirst().equals(name(now))?now:worn.get(names.getFirst());
        if(names.size()==2)for(var two:MEET){
            var back=two.equals(names.getFirst()+" "+names.getLast())?names.getLast():two.equals(names.getLast()+" "+names.getFirst())?names.getFirst():null;if(back==null)continue;
            var behind=sides.entrySet().stream().filter(side->name(side.getValue()).equals(back)).map(Map.Entry::getKey).toList();
            if(behind.size()==1&&behind.getFirst().getAxis().isHorizontal())return PAIRS.get(two).get().defaultBlockState().setValue(LinedWallBlock.FACING,behind.getFirst().getOpposite());
        }
        return now;
    }
}
