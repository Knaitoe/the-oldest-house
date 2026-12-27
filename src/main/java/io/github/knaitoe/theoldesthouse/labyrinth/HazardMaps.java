package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.house.RugFloorBlock;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import static io.github.knaitoe.theoldesthouse.labyrinth.HazardBlock.Kind.*;

/** Sixteen complete maps, recorded and carved by BuildBlocks in the normal bounded construction queue. */
public final class HazardMaps {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),FLOOR=Blocks.SMOOTH_STONE.defaultBlockState(),WALL=Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
    private HazardMaps(){}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){BuildBlocks.box(l,b.offset(x0,y0,z0),b.offset(x1,y1,z1),s,F);}
    private static void room(ServerLevel l,BlockPos b,LabyrinthPlace p,BlockState skin){var r=p.room();box(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0,skin);box(l,b,r.minX()+1,0,r.minZ()+1,r.maxX()-1,r.maxY()-1,-1,AIR);box(l,b,r.minX()+1,-1,r.minZ()+1,r.maxX()-1,-1,-1,FLOOR);}
    /** Lamps, hooks and units are fixed to a ceiling or a wall (0.4.121): each sits directly under the room's ceiling or against a wall. */
    private static void lamp(ServerLevel l,BlockPos b,int x,int y,int z){set(l,b,x,y,z,HazardBlock.of(HEAT_LAMP));}
    /** The cell directly under a hazard room's ceiling. */
    public static int underCeiling(LabyrinthPlace p){return p.room().maxY()-1;}
    public static void build(ServerLevel l,BlockPos b,LabyrinthPlace p){
        if(b==null||!HazardVariety.added(p))throw new IllegalArgumentException("Not an appended hazard: "+p);
        // 0.4.385: the new trial rooms are built whole, their entrance in their own materials (TrialRooms).
        if(TrialRooms.is(p)){TrialRooms.build(l,b,p);LabyrinthBuilder.doors(l,b,p);BuildBlocks.after(l,()->HazardVariety.fresh(l,b,p));return;}
        switch(p){
            case COLD_STORE->cold(l,b,p);case LISTING_HALL->listing(l,b,p);case QUIET_HALL->quiet(l,b,p);case UNWATCHED_MAZE->maze(l,b,p);
            case MIRROR_HALL->mirror(l,b,p);case HEAVY_AND_LIGHT->weight(l,b,p);case NESTED_ROOMS->nested(l,b,p);case COUNTING_STAIR->counting(l,b,p);
            case BENT_CISTERN->cistern(l,b,p);case SPIRAL_WALKWAY->spiral(l,b,p);case CORNER_PRESSURE->pressure(l,b,p);case RECEDING_HALL->receding(l,b,p);
            case LAST_SCONCE->sconce(l,b,p);case WATCHED_THRESHOLD->threshold(l,b,p);case DUPLICATE_ROOMS->duplicates(l,b,p);case TURNING_GRAVITY->gravity(l,b,p);
            case RETURN_AIR,SETTLING_CELLAR->ServiceHazards.build(l,b,p);default->throw new IllegalArgumentException(p.id());}
        LabyrinthBuilder.entrance(l,b,WALL,FLOOR,Blocks.STONE.defaultBlockState());
        if(p==LabyrinthPlace.WATCHED_THRESHOLD){LabyrinthBuilder.placeDoor(l,b.offset(0,0,1),Direction.SOUTH);var d=p.doors().get(1);LabyrinthBuilder.placeDoor(l,b.offset(d.rel()),d.facing());}
        else LabyrinthBuilder.doors(l,b,p);
        // 0.4.375: the quiet and threshold halls' own linoleum, paint and panelling (docs/TEXTURE_PASS_PAINT_0_4_375.md).
        PaintFinish.finish(l,b,p);
        BuildBlocks.after(l,()->HazardVariety.fresh(l,b,p));
    }
    private static void cold(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(LOCKER_WALL));
        for(int z=-5;z>=-37;z-=8){for(int x:new int[]{-3,3}){set(l,b,x,0,z,HazardBlock.of(FROSTED_CRATE));set(l,b,x,1,z,HazardBlock.of(FROSTED_CRATE));set(l,b,x,underCeiling(p),z-2,HazardBlock.of(HOOK));}lamp(l,b,0,underCeiling(p),z);}
        // The two condensing units hang in the corner of the ceiling and the end wall, either side of the latch door.
        for(int x:new int[]{-2,2})set(l,b,x,underCeiling(p),p.room().minZ()+1,HazardBlock.of(COMPRESSOR));
    }
    private static void listing(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(SHIP_PLATE));
        for(int z=-3;z>=-41;z--){for(int x:new int[]{-4,4}){set(l,b,x,-1,z,Blocks.WATER.defaultBlockState());set(l,b,x,-2,z,HazardBlock.of(SHIP_PLATE));}for(int x:new int[]{-2,2})if(z%3==0)set(l,b,x,0,z,HazardBlock.of(RAIL));}
        for(int z=-6;z>=-38;z-=8)lamp(l,b,0,underCeiling(p),z);
    }
    public static List<BlockPos> sensors(BlockPos b){var out=new ArrayList<BlockPos>();for(int z=-5;z>=-37;z-=4)out.add(b.offset(0,-2,z));return List.copyOf(out);}
    static final int QUIET_LAST_LAMP=-41;
    private static void quiet(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,Blocks.DARK_OAK_PLANKS.defaultBlockState());box(l,b,-3,-1,-41,3,-1,-2,HazardBlock.of(SCULK_BOARDS));
        // 0.4.840: what listens under the floor has come up through the boards over it, for whoever looks where they step; and the row of lamps goes on to the far door, which had stood in the dark.
        for(var at:sensors(b)){BuildBlocks.set(l,at,Blocks.SCULK_SENSOR.defaultBlockState(),F);BuildBlocks.set(l,at.above(),HazardBlock.of(SCULK_BOARDS).setValue(HazardBlock.STAGE,1),F);}
        for(int z=-5;z>=QUIET_LAST_LAMP;z-=6)lamp(l,b,0,underCeiling(p),z);
    }
    private static void maze(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(MAZE_PANEL));
        // 0.4.836: the whole hollow is filled and the maze is cut from it. It had stood in the middle of an open room, a block under the ceiling:
        // one could walk round it from the way in to the way out.
        box(l,b,-15,0,-34,15,4,-1,HazardBlock.of(MAZE_PANEL));
        for(int n=0;n<36;n++){var c=HazardMaze.cell(n);box(l,b,c.getX()-1,0,c.getZ()-1,c.getX()+1,2,c.getZ()+1,AIR);if(n%7==0)lamp(l,b,c.getX(),3,c.getZ());}
        long mask=HazardMaze.initialMask(b.asLong());for(int i=0;i<HazardMaze.EDGES.size();i++)if((mask&(1L<<i))!=0)for(var at:HazardMaze.EDGES.get(i).cells())BuildBlocks.set(l,b.offset(at),AIR,F);
        box(l,b,-1,0,-3,3,2,-1,AIR);box(l,b,1,0,-34,3,2,-27,AIR);
    }
    /**
     * 0.4.403, the owner's playtest: "Glass barrier in reflection does not seal. Players can walk behind it." The glass stopped a block
     * short of each end wall and of the ceiling, and readers walked round its ends into the reflection. It runs wall to wall and floor to
     * ceiling now.
     */
    public static final int MIRROR_X=-7,MIRROR_LAMP_X=-4;
    /**
     * 0.4.592, the owner's playtest: "reflection isn't rendered properly in reflection room". The wall was panes of framed glass with
     * a second hall built behind it, three doors, lamps and seats set out as a mirror image, and a figure of the reader drawn in there:
     * it looked like a window into another room. The wall is one true plane mirror now (client.MirrorHallGlass), hung from its first
     * block, and shows the hall itself; nothing is built behind it. The space behind is left as the room's shell made it.
     */
    private static void mirror(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,Blocks.GRAY_CONCRETE.defaultBlockState());var r=p.room();box(l,b,MIRROR_X,0,r.minZ()+1,MIRROR_X,r.maxY()-1,-1,HazardBlock.of(MIRROR_GLASS));
        set(l,b,MIRROR_X,0,-1,HazardBlock.mirrorAnchor());
        for(int z=-7;z>=-37;z-=10)lamp(l,b,1,4,z);
        // A reader who walks up to a mirror looks at themselves in it. The hall's one row of lamps left the floor by the glass
        // almost unlit, and a reader standing there was a black shape in it: a second row hangs two blocks off the glass,
        // between the first row's lamps.
        for(int z=-2;z>=-32;z-=10)lamp(l,b,MIRROR_LAMP_X,4,z);
        for(int z=-10;z>=-30;z-=10)set(l,b,7,0,z,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.WEST));
    }
    private static void weight(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(PIT_STONE));box(l,b,-6,0,-22,6,underCeiling(p),-22,HazardBlock.of(PIT_STONE));box(l,b,-1,0,-22,1,2,-22,AIR);
        for(int z=-5;z>=-19;z-=4)for(int x=-1;x<=1;x++)set(l,b,x,0,z,Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM));
        box(l,b,-5,-1,-34,5,-1,-27,AIR);box(l,b,-5,-2,-34,5,-2,-27,AIR);box(l,b,-5,-3,-34,5,-3,-27,HazardBlock.of(NET));
        // A permanent low route climbs out beside either wall after the net catches a jump.
        for(int x:new int[]{-5,5})for(int y=-2;y<=0;y++){set(l,b,x+(x<0?-1:1),y,-34,HazardBlock.of(PIT_STONE));set(l,b,x,y,-34,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,x<0?Direction.EAST:Direction.WEST));}
        lamp(l,b,0,underCeiling(p),-10);lamp(l,b,0,underCeiling(p),-38);
    }
    /**
     * 0.4.840: the parlors' shell: paper over one course of paneling, a floor of boards, a plaster ceiling, and the walls from room to room at the given
     * rows. Paper, rail and paneling had been one piece, laid from the floor up and over the ceiling, and the rooms had looked like the inside of a log cabin.
     */
    private static void parlors(ServerLevel l,BlockPos b,LabyrinthPlace p,int... walls){var r=p.room();var paper=HazardBlock.of(PARLOUR_WALL);room(l,b,p,paper);
        box(l,b,r.minX()+1,-1,r.minZ()+1,r.maxX()-1,-1,-1,HazardBlock.of(PARLOR_FLOOR));box(l,b,r.minX()+1,r.maxY(),r.minZ()+1,r.maxX()-1,r.maxY(),-1,HazardBlock.of(PARLOR_CEILING));
        for(int x:new int[]{r.minX(),r.maxX()})box(l,b,x,0,r.minZ(),x,0,0,paneling());for(int z:new int[]{r.minZ(),0})box(l,b,r.minX(),0,z,r.maxX(),0,z,paneling());
        for(int z:walls){box(l,b,r.minX()+1,1,z,r.maxX()-1,underCeiling(p),z,paper);box(l,b,r.minX()+1,0,z,r.maxX()-1,0,z,paneling());}
    }
    private static BlockState paneling(){return HazardBlock.of(PARLOUR_WALL).setValue(HazardBlock.STAGE,1);}
    private static void rug(ServerLevel l,BlockPos b,int z0,int z1,RugFloorBlock.Tone tone){RugFloorBlock.lay((at,s)->set(l,b,at.getX(),at.getY(),at.getZ(),s),-3,-1,z0,3,z1,tone);}
    /**
     * Four parlors, each furnished as the last: an armchair against either wall, a table by one and a chest of drawers by the other, and a rug
     * between them. 0.4.841: bare stairs had stood for chairs out in the room, their backs to nothing, and a fence post with a pressure plate on
     * it for a table.
     */
    private static void nested(ServerLevel l,BlockPos b,LabyrinthPlace p){parlors(l,b,p,-9,-18,-27,-39);
        for(int r=0;r<4;r++){int z=-5-r*9;set(l,b,-6,0,z,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,Direction.EAST));set(l,b,-6,0,z-2,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.EAST));
            set(l,b,6,0,z,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,Direction.WEST));set(l,b,6,0,z-1,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.WEST));set(l,b,6,1,z-1,Blocks.POTTED_FERN.defaultBlockState());
            rug(l,b,z-2,z+2,RugFloorBlock.Tone.RED);lamp(l,b,0,underCeiling(p),z);if(r<3){int wall=z-4;if(r==0)box(l,b,0,0,wall,0,1,wall,AIR);else set(l,b,0,0,wall,HazardBlock.of(NARROW_ARCH).setValue(HazardBlock.STAGE,r==2?1:0));}}
        set(l,b,0,0,-39,HazardBlock.of(SKIRT_GAP));
    }
    public static BlockPos landing(int i){return new BlockPos(0,i*2,-3-i*6);}
    private static void counting(ServerLevel l,BlockPos b,LabyrinthPlace p){parlors(l,b,p);
        for(int i=0;i<=7;i++){var at=landing(i);box(l,b,-2,i*2-1,at.getZ()-2,5,i*2-1,at.getZ()+1,HazardBlock.of(PARLOR_FLOOR));if(i>0){box(l,b,6,i*2,at.getZ()-2,6,i*2,at.getZ()+1,paneling());set(l,b,5,i*2+1,at.getZ()-1,HazardBlock.of(NUMBER_FOUR));}
            if(i<7)for(int step=1;step<=4;step++)for(int x=-1;x<=1;x++){int y=i*2+(step-1)/2;set(l,b,x,y,-3-i*6-1-step,step%2==1?Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH):Blocks.SPRUCE_PLANKS.defaultBlockState());}}
        for(int i:new int[]{1,3,5,7})lamp(l,b,p.room().minX()+1,i*2+2,-3-i*6);
    }
    public static List<BlockPos> cisternRoute(){return line(new int[][]{{0,-3},{0,-10},{-8,-10},{-8,-22},{8,-22},{8,-34},{0,-34},{0,-40}});}
    public static List<BlockPos> airPockets(){return List.of(new BlockPos(-8,0,-11),new BlockPos(0,0,-22),new BlockPos(8,0,-32));}
    /**
     * At either end the water is a pool in the floor of a dry room, and the tile comes down to its face behind the pool, as it does round every vault:
     * the passages between are full to their ceilings, and nothing runs out of them over a floor.
     */
    private static void cistern(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(CISTERN_TILE));box(l,b,-10,-3,-40,10,6,-1,HazardBlock.of(CISTERN_TILE));
        for(var at:cisternRoute()){int z=at.getZ();if(z>-5||z<-37)continue;int top=z>-7||z<-35?-1:2;
            for(int x=at.getX();x<at.getX()+2;x++)for(int y=-3;y<=(besideVault(x,z)?Math.min(top,1):top);y++)set(l,b,x,y,z,Blocks.WATER.defaultBlockState());}
        for(var at:airPockets()){box(l,b,at.getX()-1,2,at.getZ()-1,at.getX()+2,5,at.getZ()+1,AIR);for(int x=-1;x<=2;x++)set(l,b,at.getX()+x,6,at.getZ(),Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,x<1?Direction.EAST:Direction.WEST));lamp(l,b,at.getX(),5,at.getZ());}
        box(l,b,-1,0,-5,2,2,-1,AIR);box(l,b,-1,0,-40,2,2,-37,AIR);box(l,b,-1,-1,-40,2,-1,-38,FLOOR);
    }
    private static boolean vault(int x,int z){for(var at:airPockets())if(x>=at.getX()-1&&x<=at.getX()+2&&Math.abs(z-at.getZ())<=1)return true;return false;}
    private static boolean besideVault(int x,int z){return !vault(x,z)&&(vault(x-1,z)||vault(x+1,z)||vault(x,z-1)||vault(x,z+1));}
    /** 0.4.308: the row both recovery ladders stand in. */
    public static final int SPIRAL_LADDER_Z=-24;
    /** The height of the walk beside a recovery ladder on the east (x 11) or west (x -11) wall: where the route passes x 9 or -9 at z -24. */
    public static int spiralLadderTop(int wallX){var path=spiralRoute();int x=wallX<0?-9:9;for(int i=0;i<path.size();i++){var at=path.get(i);if(at.getX()==x&&at.getZ()==SPIRAL_LADDER_Z)return Math.min(10,i/8);}throw new IllegalStateException("no walk at the ladder");}
    public static List<BlockPos> spiralRoute(){return line(new int[][]{{0,-3},{9,-3},{9,-25},{-9,-25},{-9,-3},{0,-3},{0,-29}});}
    private static void spiral(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(PIT_STONE));box(l,b,-11,-3,-29,11,15,-2,AIR);box(l,b,-11,-4,-29,11,-4,-2,HazardBlock.of(PIT_STONE));var path=spiralRoute();
        for(int i=0;i<path.size();i++){var at=path.get(i);int y=Math.min(10,i/8);boolean vertical=i+1<path.size()?path.get(i+1).getZ()!=at.getZ():true;
            for(int across=-1;across<=1;across++)set(l,b,at.getX()+(vertical?across:0),y-1,at.getZ()+(vertical?0:across),Blocks.STONE_BRICKS.defaultBlockState());}
        // Cut the gaps last so overlapping corners cannot silently fill them back in.
        for(int i:new int[]{12,13,43,44,70,71}){var at=path.get(i);int y=Math.min(10,i/8);boolean vertical=path.get(i+1).getZ()!=at.getZ();for(int across=-1;across<=1;across++)set(l,b,at.getX()+(vertical?across:0),y-1,at.getZ()+(vertical?0:across),AIR);}
        // 0.4.308: one recovery ladder each side at z -24, where both walks pass the pit wall; each climbs from the pit floor and stops at its walk's height (3 east, 6 west): the top rung is a block below it, because a climber's feet rise a block past the last rung, so they come off level with the walk.
        for(int x:new int[]{-11,11}){int top=spiralLadderTop(x);for(int y=-3;y<top;y++)set(l,b,x,y,SPIRAL_LADDER_Z,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,x<0?Direction.EAST:Direction.WEST));}
        box(l,b,-1,9,-29,1,9,-24,FLOOR);box(l,b,-1,-1,-3,1,-1,-1,FLOOR);lamp(l,b,0,underCeiling(p),-14);
    }
    public static List<BlockPos> pressureRoute(){return line(new int[][]{{0,-2},{0,-14},{-18,-14}});}
    private static void pressure(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(PRESSURE_PANEL));box(l,b,-18,0,-17,3,4,-2,HazardBlock.of(PRESSURE_PANEL));
        for(var at:pressureRoute())box(l,b,at.getX()-1,0,at.getZ()-1,at.getX()+1,3,at.getZ()+1,AIR);
        box(l,b,-19,0,-15,-19,3,-13,HazardBlock.of(PRESSURE_PANEL)); // 0.4.827: the wall the way on stands in, which the last step had cut away
        lamp(l,b,0,3,-4);lamp(l,b,-16,3,-14);}
    private static void receding(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(PRESSURE_PANEL));
        // 0.4.836: the ceiling comes down to the top of the end that recedes, the lamps let into it; the end had stopped a block short of it.
        box(l,b,-2,4,-65,2,4,-1,HazardBlock.of(PRESSURE_PANEL));for(int z=-6;z>=-62;z-=8)lamp(l,b,0,4,z);box(l,b,-2,0,-34,2,3,-34,WALL);}
    private static void sconce(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,Blocks.GRAY_TERRACOTTA.defaultBlockState());box(l,b,-1,0,-25,1,underCeiling(p),-12,Blocks.DEEPSLATE_BRICKS.defaultBlockState());set(l,b,-8,2,-7,HazardBlock.of(SCONCE));}
    private static void threshold(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,WALL);lamp(l,b,0,underCeiling(p),-11);}
    public static int missingRoom(BlockPos b){return Math.floorMod(Long.hashCode(b.asLong()^0x534556454eL),3);}
    private static void duplicates(ServerLevel l,BlockPos b,LabyrinthPlace p){parlors(l,b,p,-16,-30);int missing=missingRoom(b);
        for(int i=0;i<3;i++){int z=-9-i*14;
            // Alike to the last chair but for the clock. 0.4.841: everything stands along the walls, clear of the side door; the chairs had been bare stairs out in the room.
            set(l,b,-6,0,z,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,Direction.EAST));set(l,b,-6,0,z+3,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.EAST));set(l,b,-6,0,z-3,Blocks.POTTED_FERN.defaultBlockState());
            set(l,b,6,0,z+3,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,Direction.WEST));set(l,b,6,0,z+4,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.WEST));rug(l,b,z-3,z+3,RugFloorBlock.Tone.BROWN);
            if(i!=missing)set(l,b,6,0,z-4,LiteraryRegistry.PROP.get().defaultBlockState().setValue(LiteraryPropBlock.KIND,LiteraryPropBlock.Kind.CLOCK).setValue(LiteraryPropBlock.FACING,Direction.WEST));
            lamp(l,b,0,underCeiling(p),z);
            if(i<2)box(l,b,-1,0,z-7,1,2,z-7,AIR);}
    }
    private static void gravity(ServerLevel l,BlockPos b,LabyrinthPlace p){room(l,b,p,HazardBlock.of(DRIFT_TILE));box(l,b,-11,-1,-26,11,-1,-3,AIR);box(l,b,-11,-2,-26,11,-2,-3,AIR);box(l,b,-11,-3,-26,11,-3,-3,FLOOR);
        box(l,b,-1,-1,-28,1,-1,-1,FLOOR);box(l,b,-11,-1,-15,11,-1,-13,FLOOR);
        for(int x:new int[]{-11,11})for(int z:new int[]{-6,-22}){set(l,b,x,0,z,HazardBlock.of(RAIL));
            for(int y=-2;y<0;y++)set(l,b,x,y,z,HazardBlock.of(DRIFT_TILE)); // 0.4.827: each rail stands on a pier of its own; they had hung over the pit
            for(int y=-2;y<=0;y++){set(l,b,x+(x<0?-1:1),y,z-1,HazardBlock.of(DRIFT_TILE));set(l,b,x,y,z-1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,x<0?Direction.EAST:Direction.WEST));}}
        lamp(l,b,0,underCeiling(p),-14);
    }
    private static List<BlockPos> line(int[][] corners){var out=new ArrayList<BlockPos>();for(int i=0;i<corners.length-1;i++){int x=corners[i][0],z=corners[i][1];while(x!=corners[i+1][0]||z!=corners[i+1][1]){out.add(new BlockPos(x,0,z));x+=Integer.signum(corners[i+1][0]-x);z+=Integer.signum(corners[i+1][1]-z);}}var last=corners[corners.length-1];out.add(new BlockPos(last[0],0,last[1]));return List.copyOf(out);}
}
