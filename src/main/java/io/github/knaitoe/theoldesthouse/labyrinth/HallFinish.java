package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.219, the texture pass's first release (docs/TEXTURE_PASS_HALLS_0_4_219.md): the last thing done to an ordinary hall as it is
 * built. It changes only the hall's own surfaces, and only from the vanilla block each was laid in, one for one, so nothing's shape,
 * collision, door, block entity or story changes:
 * <ul>
 * <li>the white terracotta walls become plaster, a crack or a water stain here and there, with a picture rail round the hall;</li>
 * <li>the skirting at the foot of the walls becomes a skirting board;</li>
 * <li>the spruce boards become floorboards running the length of the hall, worn pale down the middle of each passage;</li>
 * <li>the white concrete ceiling becomes plaster;</li>
 * <li>the grey glass windows become two-pane sash windows with nothing but dark behind them.</li>
 * </ul>
 * Everything is read and written through {@link BuildBlocks}, and every choice comes from coordinates relative to the hall, so a
 * paced build is the same as a direct one, block for block.
 */
public final class HallFinish {
    private HallFinish(){}

    /** Any of the halls' own surfaces, or the terracotta they replaced: walls that other passes may still treat as plain fabric. */
    public static boolean fabric(BlockState s){return s.is(Blocks.WHITE_TERRACOTTA)||HallRegistry.is(s);}

    /** A domestic hall (the shapes {@link HallVariations} builds): the whole shell, up to its roof. */
    public static void domestic(ServerLevel l,BlockPos b,LabyrinthPlace p){
        var open=HallVariations.shell(p);dress(l,b,open,HallVariations.roof(p),rel->false,true);
        // 0.4.841: the nave's corners, seen past the ends of its last windows.
        if(p==LabyrinthPlace.VAULTED_HALL)corners(l,b,-3,3,-40,-4,HallVariations.VAULT);
        // Where posts stand down the middle one walks to either side of them.
        if(p==LabyrinthPlace.PILLAR_HALL)for(int z=HallVariations.PILLARS[0]+1;z>=HallVariations.PILLARS[HallVariations.PILLARS.length-1]-1;z--)for(int x=-1;x<=1;x++)set(l,b.offset(x,-1,z),surface(x==0?"floor":"floor_worn"));
        // Under each door the boards the hall has before it.
        for(var door:p.doors()){var under=b.offset(door.rel()).below();if(BuildBlocks.state(l,under).is(Blocks.SPRUCE_PLANKS))set(l,under,BuildBlocks.state(l,under.relative(door.name().equals("entry")?Direction.NORTH:door.facing())));}
    }
    /** One of the first halls: its corridor's walls, skirting and ceiling; its floor keeps its own boards or stone. */
    public static void first(ServerLevel l,BlockPos b,LabyrinthPlace p,Predicate<BlockPos> fragment){
        int roof=LabyrinthHalls.height(p);
        dress(l,b,LabyrinthHalls.floor(p),roof,fragment,false);
        // 0.4.836: a kitchen's walls are of the same white clay all round, and wear the same.
        for(var f:LabyrinthDomestic.fragments(p))if(f.room()==LabyrinthDomestic.Room.KITCHEN){
            dress(l,b,cells(f.x0(),f.x1(),f.z0(),f.z1()),3,rel->false,false,rail(roof));corners(l,b,f.x0(),f.x1(),f.z0(),f.z1(),3);
        }else backs(l,b,p,f,fragment,roof);
    }
    /**
     * 0.4.845: the laundry's blue clay, the dining nooks' yellow and the bedroom's gray stay in those rooms. On the passage's side their walls wear what the passage
     * does, from the baseboard up. A stretch of blue had stood in the straight hall's cream plaster, and one of yellow in each of the other two.
     */
    private static void backs(ServerLevel l,BlockPos b,LabyrinthPlace p,LabyrinthDomestic.Fragment f,Predicate<BlockPos> fragment,int roof){
        var open=LabyrinthHalls.floor(p);var clay=LabyrinthDomestic.wall(f.room());var bare=Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
        for(int x=f.x0()-1;x<=f.x1()+1;x++)for(int z=f.z0()-1;z<=f.z1()+1;z++)for(var side:Direction.Plane.HORIZONTAL){
            var passage=new BlockPos(x,0,z).relative(side);if(!open.contains(passage)||fragment.test(passage))continue;
            for(int y=0;y<=roof;y++){
                var at=b.offset(x,y,z);if(!BuildBlocks.state(l,at).equals(clay))continue;
                var worn=y==0?surface("skirting"):p==LabyrinthPlace.BENT_HALL?bare:y==rail(roof)?surface("rail"):surface("plaster");
                if(!worn.equals(clay))set(l,at,PartyWalls.lined(worn,clay,side));
            }
        }
    }
    /** 0.4.836: the crossing the halls lead off. It had stood in the bare clay the halls were laid in; its wooden ceiling stays. */
    static void crossing(ServerLevel l,BlockPos b){
        dress(l,b,cells(-4,4,-12,-1),4,rel->false,true);
        if(BuildBlocks.state(l,b.below()).is(Blocks.SPRUCE_PLANKS))set(l,b.below(),surface("floor")); // in the doorway
        corners(l,b,-4,4,-12,-1,4);
    }
    private static Set<BlockPos> cells(int x0,int x1,int z0,int z1){var open=new HashSet<BlockPos>();LabyrinthHalls.rectangle(open,x0,x1,z0,z1);return open;}
    /** The posts at a room's corners stand beside no cell of it, but the end of a window beside one shows it. */
    private static void corners(ServerLevel l,BlockPos b,int x0,int x1,int z0,int z1,int roof){
        for(int x:new int[]{x0-1,x1+1})for(int z:new int[]{z0-1,z1+1})for(int y=0;y<=roof;y++){
            var at=b.offset(x,y,z);if(BuildBlocks.state(l,at).is(Blocks.WHITE_TERRACOTTA))set(l,at,surface("plaster"));
        }
    }

    /** The picture rail's height in a hall of a given height. */
    private static int rail(int roof){return roof>=4?3:roof-1;}
    static void dress(ServerLevel l,BlockPos b,Set<BlockPos> open,int roof,Predicate<BlockPos> skip,boolean boards){dress(l,b,open,roof,skip,boards,rail(roof));}
    private static void dress(ServerLevel l,BlockPos b,Set<BlockPos> open,int roof,Predicate<BlockPos> skip,boolean boards,int rail){
        // Floors and ceilings first, then walls, so a block that is both (the vaulted hall's neck roofs, seen from the nave) is always
        // a ceiling, whatever order the cells come in.
        for(BlockPos cell:open){
            if(skip.test(cell))continue;
            if(boards){var at=b.offset(cell).below();if(BuildBlocks.state(l,at).is(Blocks.SPRUCE_PLANKS))set(l,at,floor(open,cell));}
            // The ceiling over the cell: the first solid block above it, past a hanging lamp and its chain (the vaulted hall's necks
            // are roofed low, in the wall's own terracotta).
            for(int y=1;y<=roof+1;y++){var at=b.offset(cell).above(y);var s=BuildBlocks.state(l,at);
                if(s.isAir()||s.is(Blocks.LANTERN)||s.is(Blocks.CHAIN))continue;
                if(s.is(Blocks.WHITE_CONCRETE)||s.is(Blocks.WHITE_TERRACOTTA))set(l,at,surface("ceiling"));
                break;}
        }
        for(BlockPos cell:open){
            if(skip.test(cell))continue;
            for(Direction side:Direction.Plane.HORIZONTAL){
                // 0.4.223 (owner: "the trim you added isn't applied evenly"): a household room's wall that faces the passage is
                // dressed like the rest of the passage where it is the plain terracotta wall, so the skirting and rail run on.
                // 0.4.836: also where that room's wall stands in a bay of the passage, and over its opening.
                BlockPos wall=cell.relative(side);boolean household=skip.test(wall);
                if(open.contains(wall)&&!household){
                    // Over an open neighbour, only a face this cell looks at: the vaulted hall's end walls, standing over its low necks.
                    for(int y=1;y<=roof;y++){var here=BuildBlocks.state(l,b.offset(cell).above(y));
                        if(!(here.isAir()||here.is(Blocks.LANTERN)||here.is(Blocks.CHAIN)))continue;
                        var at=b.offset(wall).above(y);if(BuildBlocks.state(l,at).is(Blocks.WHITE_TERRACOTTA))set(l,at,plaster(wall.getX(),y,wall.getZ(),y==roof));}
                    continue;
                }
                for(int y=0;y<=roof;y++){
                    var at=b.offset(wall).above(y);var s=BuildBlocks.state(l,at);
                    if(household&&!s.is(Blocks.WHITE_TERRACOTTA))continue;
                    // 0.4.223: skirting along the foot of every wall, the terracotta beside doors and at corners too.
                    if(y==0){if(s.is(Blocks.STRIPPED_SPRUCE_WOOD)||s.is(Blocks.STRIPPED_OAK_WOOD)||s.is(Blocks.SPRUCE_PLANKS)||s.is(Blocks.WHITE_TERRACOTTA))set(l,at,surface("skirting"));continue;}
                    if(y==1&&s.is(Blocks.GRAY_STAINED_GLASS)&&BuildBlocks.state(l,at.above()).is(Blocks.GRAY_STAINED_GLASS)){
                        set(l,at,surface("window_lower"));set(l,at.above(),surface("window_upper"));y++;continue;
                    }
                    if(s.is(Blocks.WHITE_TERRACOTTA))set(l,at,y==rail?surface("rail"):plaster(wall.getX(),y,wall.getZ(),y==roof));
                }
            }
        }
    }
    /** Mostly plain plaster; now and then a hairline crack, and under the ceiling now and then a water stain. */
    static BlockState plaster(int x,int y,int z,boolean underCeiling){
        int h=Math.floorMod(x*734287+y*912271+z*438289,97);
        if(underCeiling&&h%13==5)return surface("plaster_stained");
        if(h==3||h==51)return surface("plaster_cracked");
        return surface("plaster");
    }
    /**
     * Boards run the length of the passage; down the middle of a passage three, five or seven wide, they are worn pale. 0.4.841: also
     * past a bay of up to three blocks, where the strip had stopped and begun again; and never one board by itself.
     */
    static BlockState floor(Set<BlockPos> open,BlockPos cell){
        boolean eastWest=eastWest(open,cell);
        return surface((trodden(open,cell,eastWest)&&(trodden(open,cell.relative(eastWest?Direction.EAST:Direction.SOUTH),eastWest)||trodden(open,cell.relative(eastWest?Direction.WEST:Direction.NORTH),eastWest))?"floor_worn":"floor")+(eastWest?"_x":""));
    }
    private static boolean eastWest(Set<BlockPos> open,BlockPos cell){return run(open,cell,Direction.WEST)+run(open,cell,Direction.EAST)>run(open,cell,Direction.NORTH)+run(open,cell,Direction.SOUTH);}
    /** The middle of a passage that runs this way, or a bay of up to three blocks between two such. */
    private static boolean trodden(Set<BlockPos> open,BlockPos cell,boolean eastWest){
        if(middle(open,cell,eastWest))return true;
        if(!open.contains(cell)||eastWest(open,cell)!=eastWest)return false;
        var on=eastWest?Direction.EAST:Direction.SOUTH;int a=1,z=1;
        while(a<=3&&!middle(open,cell.relative(on,a),eastWest))a++;while(z<=3&&!middle(open,cell.relative(on.getOpposite(),z),eastWest))z++;
        return a+z<=4;
    }
    private static boolean middle(Set<BlockPos> open,BlockPos cell,boolean eastWest){
        if(!open.contains(cell)||eastWest(open,cell)!=eastWest)return false;
        int a=run(open,cell,eastWest?Direction.NORTH:Direction.WEST),z=run(open,cell,eastWest?Direction.SOUTH:Direction.EAST),wide=a+z+1;
        return a==z&&(wide==3||wide==5||wide==7);
    }
    private static int run(Set<BlockPos> open,BlockPos from,Direction way){int n=0;var at=from.relative(way);while(open.contains(at)&&n<64){n++;at=at.relative(way);}return n;}
    private static BlockState surface(String name){return HallRegistry.surface(name).defaultBlockState();}
    private static void set(ServerLevel l,BlockPos at,BlockState state){BuildBlocks.set(l,at,state,LabyrinthBuilder.flags());}
}
