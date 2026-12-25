package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.RoomSnapshot;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * 0.4.833: whole homes as readers build them, sixty-four blocks wide and forty-eight high, seen from the head of their bed, and the record in which
 * the House keeps the copy of one that the family lives in (LiteraryCopies). In every one of them the bed is the only red one and the front door the
 * only one of cherry wood, so that a case finds both again wherever the copy has them.
 */
public final class FamilyHomes extends CopiedHomes {
    static final BlockPos LOW=new BlockPos(-32,-16,-32),HIGH=new BlockPos(31,31,31);
    static final Block FRONT=Blocks.CHERRY_DOOR;
    public enum Kind {
        /** A cottage on the grass with a pit in its garden, and a back door that is nearer the bed than the front one. */
        COTTAGE,
        /** Two floors, the bed on the upper one. The door nearest to it is the bedroom's, and the House never counted which they used. */
        UPSTAIRS,
        /** The bed at one end of the house, and a double front door at the other. */
        BEHIND,
        /** Rooms dug out of the stone. Four steps from the door the tunnel turns. */
        MINE,
        /** A hut on an island of sand, and the sea all round. */
        ISLAND,
        /** A tower: a ladder from floor to floor, and a trapdoor shut over each. */
        TOWER,
        /** A hut with a bed in it and nothing else. */
        BARE,
        /** A long house, its front door twenty-nine blocks from the bed and two from the edge of the copy. */
        LONG,
        /** The bed in a wing that reaches past the front door, a wall five blocks before the door, and a nook between barrels behind the kitchen. */
        WING,
        /** A bed in the open. The only door there is that of a shed. */
        MEADOW,
        /** A house on a plinth, steps going down from its door. */
        STEPS,
        /** A house on a cliff. Two steps from its door the ground ends, and beside it too. */
        CLIFF,
        /** One big room with everything in it that has a front, a side or a second half. */
        TROVE,
        /** A house at the foot of a hill: its bedroom is all windows, its porch ends at the rock, and along its back stand barrels. */
        PORCH
    }
    /**
     * One of them: where its front door is and which way one goes out by it, its table if it has one, and whether the House had counted that
     * door as the one they used most.
     */
    public record Home(String name,RoomSnapshot blocks,BlockPos front,Direction out,@Nullable BlockPos kitchen,boolean known){
        /** The same home, standing a quarter round, or two, or three. */
        Home turned(Rotation by){
            if(by==Rotation.NONE)return this;
            var made=new FamilyHomes();for(var at:BlockPos.betweenClosed(LOW,HIGH)){var to=at.rotate(by);made.cells(to,turn(blocks.stateAt(at),by));}
            return new Home(name+" "+by.getSerializedName(),made.build(),front.rotate(by),by.rotate(out),kitchen==null?null:kitchen.rotate(by),known);
        }
        private static BlockState turn(BlockState s,Rotation by){
            var turned=s.rotate(by);
            return turned==s&&s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)?s.setValue(BlockStateProperties.HORIZONTAL_FACING,by.rotate(s.getValue(BlockStateProperties.HORIZONTAL_FACING))):turned;
        }
    }
    private BlockPos front;private Direction out;private BlockPos kitchen;private boolean known;
    private FamilyHomes(){super(LOW,HIGH);}
    private void cells(BlockPos at,BlockState state){set(at.getX(),at.getY(),at.getZ(),state);}
    static Home of(Kind kind){
        var home=new FamilyHomes();
        switch(kind){
            case COTTAGE->home.cottage();case UPSTAIRS->home.upstairs();case BEHIND->home.behind();case MINE->home.mine();case ISLAND->home.island();case TOWER->home.tower();
            case BARE->home.bare();case LONG->home.longHouse();case WING->home.wing();case MEADOW->home.meadow();case STEPS->home.steps();case CLIFF->home.cliff();case TROVE->home.trove();case PORCH->home.porch();
        }
        return home.home(kind.name());
    }
    private Home home(String name){return new Home(name,build(),front,out,kitchen,known);}

    // ------------------------------------------------------------------ what they are made of
    private void land(int top){box(-32,-16,-32,31,top-4,31,Blocks.STONE);box(-32,Math.max(-16,top-3),-32,31,top-1,31,Blocks.DIRT);box(-32,top,-32,31,top,31,Blocks.GRASS_BLOCK);}
    /** Walls on a floor of this height, so many cells of room over it, and a ceiling. */
    private void rooms(int x0,int z0,int x1,int z1,int y,int high,Block wall,Block floor){box(x0,y,z0,x1,y+high+1,z1,wall);box(x0,y,z0,x1,y,z1,floor);box(x0+1,y+1,z0+1,x1-1,y+high,z1-1,Blocks.AIR);}
    /** A pitched roof over a ceiling at this height, its ridge from west to east. */
    private void ridge(int x0,int z0,int x1,int z1,int y,Block gable){
        for(int i=0;z0-1+i<=z1+1-i;i++){box(x0-1,y+i,z0-1+i,x1+1,y+i,z0-1+i,Blocks.SPRUCE_PLANKS);box(x0-1,y+i,z1+1-i,x1+1,y+i,z1+1-i,Blocks.SPRUCE_PLANKS);if(z0+i<=z1-i)for(int x:new int[]{x0,x1})box(x,y+i,z0+i,x,y+i,z1-i,gable);}
    }
    private void leaf(Block door,int x,int y,int z,Direction facing,DoorHingeSide hinge){
        var state=door.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HINGE,hinge);set(x,y,z,state);set(x,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    /** Their front door: which way one goes out by it, and which way whoever hung it was looking. */
    private void front(int x,int y,int z,Direction out,Direction facing,boolean known){leaf(FRONT,x,y,z,facing,DoorHingeSide.LEFT);front=new BlockPos(x,y,z);this.out=out;this.known=known;}
    private void table(int x,int y,int z){set(x,y,z,Blocks.CRAFTING_TABLE.defaultBlockState());kitchen=new BlockPos(x,y,z);}
    private void facing(Block block,int x,int y,int z,Direction to){set(x,y,z,block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,to));}
    private void chests(int x,int y,int z){var chest=Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,Direction.EAST);set(x,y,z,chest.setValue(ChestBlock.TYPE,ChestType.LEFT));set(x,y,z+1,chest.setValue(ChestBlock.TYPE,ChestType.RIGHT));}
    /** A flower, where there is grass for it. */
    private void flower(int x,int y,int z,Block kind){if(at(x,y-1,z).is(Blocks.GRASS_BLOCK)&&at(x,y,z).isAir())set(x,y,z,kind.defaultBlockState());}
    private void tree(int x,int y,int z){box(x-2,y+3,z-2,x+2,y+4,z+2,Blocks.OAK_LEAVES);box(x-1,y+5,z-1,x+1,y+5,z+1,Blocks.OAK_LEAVES);box(x,y,z,x,y+4,z,Blocks.OAK_LOG);}

    private void cottage(){
        land(-1);rooms(-5,-6,5,5,-1,3,Blocks.OAK_PLANKS,Blocks.SPRUCE_PLANKS);ridge(-5,-6,5,5,3,Blocks.OAK_PLANKS);
        for(int x:new int[]{-5,5})for(int z:new int[]{-6,5})box(x,0,z,x,2,z,Blocks.OAK_LOG);
        box(1,1,5,3,1,5,Blocks.GLASS);box(5,1,-1,5,1,1,Blocks.GLASS);box(-5,1,-1,-5,1,1,Blocks.GLASS);
        bed();front(-2,0,5,Direction.SOUTH,Direction.NORTH,true);leaf(Blocks.OAK_DOOR,3,0,-6,Direction.SOUTH,DoorHingeSide.LEFT);
        table(-4,0,-5);facing(Blocks.FURNACE,-3,0,-5,Direction.SOUTH);chests(-4,0,-3);torch(-4,2,0,Direction.EAST);torch(2,2,-5,Direction.SOUTH);set(4,0,4,Blocks.BOOKSHELF.defaultBlockState());
        box(-2,-1,6,-2,-1,15,Blocks.DIRT_PATH);tree(9,0,10);tree(-13,0,-4);box(7,-5,-10,8,-1,-9,Blocks.AIR);
        for(int x=-9;x<=6;x+=3)set(x,0,8,(x%2==0?Blocks.POPPY:Blocks.DANDELION).defaultBlockState());
        for(int x=-14;x<=14;x++)for(int z=-15;z<=5;z++)if(x<-6||x>6||z<-7)flower(x,0,z,(x+z)%2==0?Blocks.CORNFLOWER:Blocks.OXEYE_DAISY);
    }
    private void upstairs(){
        land(-6);rooms(-6,-6,6,6,-6,8,Blocks.STRIPPED_OAK_WOOD,Blocks.OAK_PLANKS);box(-5,-1,-5,5,-1,5,Blocks.OAK_PLANKS);
        box(3,0,-5,3,2,5,Blocks.BIRCH_PLANKS);leaf(Blocks.BIRCH_DOOR,3,0,-3,Direction.WEST,DoorHingeSide.RIGHT);box(5,-1,0,5,-1,2,Blocks.AIR);
        for(int i=0;i<5;i++)set(5,-5+i,3-i,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        box(-6,1,-1,-6,1,1,Blocks.GLASS);box(-3,-4,6,3,-4,6,Blocks.GLASS);bed();chest(-4,0,-5,Direction.SOUTH);torch(-5,2,3,Direction.EAST);torch(0,-3,-5,Direction.SOUTH);
        front(-6,-5,2,Direction.WEST,Direction.EAST,false);table(-5,-5,-5);facing(Blocks.SMOKER,-4,-5,-5,Direction.SOUTH);tree(-14,-5,-9);
    }
    private void behind(){
        land(-1);rooms(-4,-15,4,4,-1,3,Blocks.BRICKS,Blocks.DARK_OAK_PLANKS);ridge(-4,-15,4,4,3,Blocks.BRICKS);box(-3,0,-6,3,2,-6,Blocks.BIRCH_PLANKS);leaf(Blocks.BIRCH_DOOR,-1,0,-6,Direction.NORTH,DoorHingeSide.LEFT);
        bed();front(0,0,-15,Direction.NORTH,Direction.SOUTH,true);leaf(FRONT,1,0,-15,Direction.SOUTH,DoorHingeSide.LEFT);leaf(FRONT,0,0,-15,Direction.SOUTH,DoorHingeSide.RIGHT);
        table(-3,0,-14);facing(Blocks.FURNACE,-3,0,-13,Direction.EAST);chests(-3,0,-9);box(4,1,-11,4,1,-9,Blocks.GLASS);box(-4,1,-1,-4,1,1,Blocks.GLASS);torch(2,2,-7,Direction.NORTH);torch(-2,2,3,Direction.NORTH);
    }
    private void mine(){
        box(-32,-16,-32,31,31,31,Blocks.STONE);var chance=new Random(9);for(int i=0;i<3000;i++)set(chance.nextInt(64)-32,chance.nextInt(48)-16,chance.nextInt(64)-32,(i%4==0?Blocks.IRON_ORE:i%4==1?Blocks.COAL_ORE:i%4==2?Blocks.ANDESITE:Blocks.GRAVEL).defaultBlockState());
        box(-4,-1,-4,4,3,4,Blocks.STONE);box(-3,-1,-3,3,-1,3,Blocks.COBBLESTONE);box(-3,0,-3,3,2,3,Blocks.AIR);
        box(-9,-1,0,-5,2,2,Blocks.STONE);box(-8,0,1,-5,1,1,Blocks.AIR);box(-9,-1,-10,-7,2,0,Blocks.STONE);box(-8,0,-9,-8,1,1,Blocks.AIR);
        for(int i=1;i<=6;i++){box(-9,-i-1,-9-i,-7,3-i,-9-i,Blocks.STONE);box(-8,-i,-9-i,-8,2-i,-9-i,Blocks.AIR);}box(-12,-7,-26,-4,-7,-16,Blocks.STONE);box(-11,-6,-25,-5,-3,-16,Blocks.AIR);
        bed();front(-4,0,1,Direction.WEST,Direction.WEST,true);table(3,0,-3);facing(Blocks.FURNACE,2,0,-3,Direction.SOUTH);chest(3,0,0,Direction.WEST);torch(0,1,-3,Direction.SOUTH);torch(-5,1,1,Direction.NORTH);
    }
    private void island(){
        box(-32,-16,-32,31,-12,31,Blocks.STONE);box(-32,-11,-32,31,-10,31,Blocks.SAND);box(-32,-9,-32,31,-2,31,Blocks.WATER);box(-8,-11,-8,10,-1,8,Blocks.SAND);box(-10,-11,-10,12,-3,10,Blocks.SAND);
        rooms(-4,-4,4,4,-1,3,Blocks.BIRCH_PLANKS,Blocks.OAK_PLANKS);ridge(-4,-4,4,4,3,Blocks.BIRCH_PLANKS);bed();front(4,0,2,Direction.EAST,Direction.EAST,false);table(-3,0,-3);chest(-3,0,3,Direction.EAST);torch(3,2,-1,Direction.WEST);
        set(8,0,-5,Blocks.CACTUS.defaultBlockState());set(-9,-2,0,Blocks.SAND.defaultBlockState());set(-9,-1,0,Blocks.SUGAR_CANE.defaultBlockState());
        // Sand that has hung over nothing since the island was made, beside a gate.
        set(-6,0,-6,Blocks.BIRCH_PLANKS.defaultBlockState());set(-6,1,-6,Blocks.OAK_FENCE_GATE.defaultBlockState());set(-6,1,-5,Blocks.SAND.defaultBlockState());
    }
    private void tower(){
        land(-13);box(-3,-13,-3,3,4,3,Blocks.STONE_BRICKS);for(int y:new int[]{-12,-6,0})box(-2,y,-2,2,y+(y==0?2:4),2,Blocks.AIR);
        for(int y=-12;y<=-2;y++)set(-2,y,2,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));
        for(int y:new int[]{-7,-1})set(-2,y,2,Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,Direction.EAST).setValue(TrapDoorBlock.HALF,Half.TOP));
        for(int y:new int[]{-10,-4,1})set(3,y,0,Blocks.GLASS.defaultBlockState());bed();front(0,-12,-3,Direction.NORTH,Direction.SOUTH,true);table(2,-6,-2);chest(2,-6,0,Direction.WEST);torch(0,-10,2,Direction.NORTH);torch(0,2,2,Direction.NORTH);
    }
    private void bare(){land(-1);rooms(-2,-2,2,3,-1,2,Blocks.SPRUCE_PLANKS,Blocks.DIRT);bed();front(1,0,3,Direction.SOUTH,Direction.NORTH,false);}
    private void longHouse(){
        land(-1);rooms(-3,-3,3,29,-1,3,Blocks.SPRUCE_LOG,Blocks.SPRUCE_PLANKS);for(int z=4;z<=24;z+=5)for(int x:new int[]{-2,2})box(x,0,z,x,2,z,Blocks.STRIPPED_SPRUCE_LOG);
        bed();front(0,0,29,Direction.SOUTH,Direction.NORTH,true);table(-2,0,20);chest(2,0,20,Direction.WEST);for(int z:new int[]{2,12,22})torch(2,2,z,Direction.WEST);
    }
    private void wing(){
        land(-1);rooms(-12,-14,-4,-6,-1,3,Blocks.STONE_BRICKS,Blocks.OAK_PLANKS);rooms(-4,-14,4,5,-1,3,Blocks.STONE_BRICKS,Blocks.OAK_PLANKS);box(-4,0,-10,-4,1,-9,Blocks.AIR);
        box(-14,0,-6,-14,2,-1,Blocks.COBBLESTONE);box(-13,0,-6,-13,2,-6,Blocks.COBBLESTONE);box(-14,0,-1,-5,2,-1,Blocks.COBBLESTONE);box(-14,0,-3,-14,1,-3,Blocks.AIR);
        box(-15,0,-10,-15,5,-9,Blocks.BARREL);box(-14,0,-10,-13,5,-10,Blocks.BARREL);
        // Earth along the top of that wall, and flowers in it.
        box(-14,3,-1,-5,3,-1,Blocks.GRASS_BLOCK);for(int x=-14;x<=-5;x++)flower(x,4,-1,x%2==0?Blocks.CORNFLOWER:Blocks.OXEYE_DAISY);
        bed();front(-8,0,-6,Direction.SOUTH,Direction.NORTH,true);table(-11,0,-13);chest(3,0,-13,Direction.SOUTH);torch(-8,2,-13,Direction.SOUTH);torch(3,2,0,Direction.WEST);box(4,1,1,4,1,3,Blocks.GLASS);
    }
    private void meadow(){
        land(-1);for(int i=0;i<30;i++)set(i*7%25-12,0,i*11%27-13,Blocks.SHORT_GRASS.defaultBlockState());tree(-3,0,-6);tree(5,0,12);set(-2,0,0,Blocks.TORCH.defaultBlockState());
        bed();table(2,0,-1);facing(Blocks.FURNACE,3,0,-1,Direction.SOUTH);rooms(8,-2,10,0,-1,2,Blocks.SPRUCE_PLANKS,Blocks.DIRT);front(8,0,-1,Direction.EAST,Direction.EAST,true);
    }
    private void steps(){
        land(-4);box(-5,-4,-6,5,-2,5,Blocks.STONE_BRICKS);rooms(-5,-6,5,5,-1,3,Blocks.OAK_PLANKS,Blocks.OAK_PLANKS);ridge(-5,-6,5,5,3,Blocks.OAK_PLANKS);bed();front(0,0,5,Direction.SOUTH,Direction.NORTH,true);
        box(-1,-4,6,1,-1,6,Blocks.STONE_BRICKS);for(int i=0;i<3;i++){box(-1,-4,7+i,1,-2-i,7+i,Blocks.STONE_BRICKS);for(int x=-1;x<=1;x++)set(x,-1-i,7+i,Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));}
        table(4,0,-5);facing(Blocks.FURNACE,3,0,-5,Direction.SOUTH);chests(-4,0,-4);torch(4,2,0,Direction.WEST);tree(-9,-3,12);
    }
    private void cliff(){
        land(-1);box(-32,-12,9,31,-1,31,Blocks.AIR);box(-32,-12,-32,-11,-1,31,Blocks.AIR);rooms(-4,-4,4,6,-1,3,Blocks.ACACIA_PLANKS,Blocks.ACACIA_PLANKS);
        bed();front(-2,0,6,Direction.SOUTH,Direction.NORTH,true);table(3,0,-3);chest(-3,0,-3,Direction.SOUTH);torch(3,2,2,Direction.WEST);box(1,1,6,3,1,6,Blocks.GLASS);
    }
    private void porch(){
        land(-1);box(6,0,-32,31,9,31,Blocks.STONE);box(6,10,-32,31,10,31,Blocks.GRASS_BLOCK);rooms(-9,-6,3,3,-1,3,Blocks.OAK_PLANKS,Blocks.SPRUCE_PLANKS);
        box(-2,0,-5,-2,2,2,Blocks.BIRCH_PLANKS);leaf(Blocks.BIRCH_DOOR,-2,0,-3,Direction.WEST,DoorHingeSide.LEFT);box(3,0,-5,3,2,2,Blocks.GLASS);for(int z:new int[]{-6,3})box(-1,0,z,2,2,z,Blocks.GLASS);
        box(-9,-1,4,5,-1,8,Blocks.SPRUCE_PLANKS);box(-9,3,4,5,3,8,Blocks.SPRUCE_PLANKS);for(int x:new int[]{-9,-2,5})box(x,0,8,x,2,8,Blocks.OAK_LOG);box(-9,0,-7,-2,1,-7,Blocks.BARREL);
        bed();front(-5,0,3,Direction.SOUTH,Direction.NORTH,true);table(-8,0,-5);facing(Blocks.FURNACE,-7,0,-5,Direction.SOUTH);chest(-8,0,1,Direction.EAST);torch(-3,2,0,Direction.WEST);torch(-1,2,0,Direction.EAST);
    }
    /** Along both sides of the room, each two cells from the next, on whatever it needs to stand on or hang from. */
    private void trove(){
        land(-1);rooms(-13,-13,13,13,-1,5,Blocks.QUARTZ_BLOCK,Blocks.SMOOTH_STONE);bed();front(0,0,13,Direction.SOUTH,Direction.NORTH,true);table(3,0,0);
        for(var to:Direction.Plane.HORIZONTAL){
            int row=-11+to.get2DDataValue()*2;leaf(Blocks.OAK_DOOR,-11,0,row,to,DoorHingeSide.LEFT);leaf(Blocks.OAK_DOOR,-9,0,row,to,DoorHingeSide.RIGHT);
            set(-7,0,row,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,to).setValue(StairBlock.SHAPE,StairsShape.values()[1+to.get2DDataValue()]));
            facing(Blocks.LECTERN,-5,0,row,to);facing(Blocks.FURNACE,-3,0,row,to);facing(Blocks.MAGENTA_GLAZED_TERRACOTTA,-1,0,row,to);facing(Blocks.OAK_FENCE_GATE,1,0,row,to);facing(Blocks.REPEATER,3,0,row,to);
            set(5,0,row,Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.FACING,to));set(7,0,row,Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING,to));
            set(9,0,row,Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,to).setValue(TrapDoorBlock.OPEN,true));facing(Blocks.CHISELED_BOOKSHELF,11,0,row,to);
        }
        // A pillar for each thing that hangs on a wall, with one on every side of it.
        Block[] hung={Blocks.WALL_TORCH,Blocks.LADDER,Blocks.OAK_WALL_SIGN,Blocks.RED_WALL_BANNER,Blocks.SKELETON_WALL_SKULL,Blocks.LEVER,Blocks.STONE_BUTTON,Blocks.GRINDSTONE,Blocks.TRIPWIRE_HOOK};
        for(int i=0;i<hung.length;i++){int x=-11+i%6*4,z=i<6?-2:6;if(x==-3||x==1)z+=4;box(x,1,z,x,2,z,Blocks.JUNGLE_LOG);for(var to:Direction.Plane.HORIZONTAL)facing(hung[i],x+to.getStepX(),1,z+to.getStepZ(),to);}
        var vine=Blocks.VINE.defaultBlockState();for(var to:Direction.Plane.HORIZONTAL)set(11+to.getStepX(),4,11+to.getStepZ(),vine.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(to.getOpposite()),true));box(11,4,11,11,5,11,Blocks.JUNGLE_LOG);
        // What reaches out to the next one.
        for(int i=0;i<4;i++){
            Block block=new Block[]{Blocks.OAK_FENCE,Blocks.GLASS_PANE,Blocks.IRON_BARS,Blocks.RED_MUSHROOM_BLOCK}[i];int x=-11+i*4,z=10;var state=block.defaultBlockState();
            if(i==3){set(x,0,z,state.setValue(BlockStateProperties.NORTH,false).setValue(BlockStateProperties.WEST,false));continue;}
            set(x,0,z,state.setValue(BlockStateProperties.EAST,true).setValue(BlockStateProperties.SOUTH,true));set(x+1,0,z,state.setValue(BlockStateProperties.WEST,true));set(x,0,z+1,state.setValue(BlockStateProperties.NORTH,true));
        }
        set(5,0,10,Blocks.COBBLESTONE_WALL.defaultBlockState().setValue(WallBlock.EAST_WALL,WallSide.LOW).setValue(WallBlock.UP,true));set(6,0,10,Blocks.COBBLESTONE_WALL.defaultBlockState().setValue(WallBlock.WEST_WALL,WallSide.LOW).setValue(WallBlock.UP,true));
        set(9,0,10,Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE,RailShape.SOUTH_EAST));set(9,0,11,Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE,RailShape.NORTH_SOUTH));set(10,0,10,Blocks.POWERED_RAIL.defaultBlockState().setValue(PoweredRailBlock.SHAPE,RailShape.EAST_WEST));
        set(6,0,5,Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,3));set(6,0,7,Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION,5));set(8,0,5,Blocks.RED_BANNER.defaultBlockState().setValue(BannerBlock.ROTATION,14));
        set(8,0,7,Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X));set(10,0,5,Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS,Direction.Axis.Z));set(10,0,7,Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING,Direction.WEST));
        set(4,0,3,Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.EAST).setValue(BedBlock.PART,BedPart.HEAD));set(3,0,3,Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.EAST).setValue(BedBlock.PART,BedPart.FOOT));chests(-7,0,3);
        set(-4,0,5,Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING,Direction.EAST));set(-4,0,7,Blocks.REDSTONE_WIRE.defaultBlockState().setValue(RedStoneWireBlock.EAST,RedstoneSide.SIDE).setValue(RedStoneWireBlock.WEST,RedstoneSide.SIDE));
        set(3,4,3,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
    }

    /**
     * A home of chance's own making, the same for the same number: hills, perhaps a lake, a house of so many rooms on it or in it, holes, and
     * whatever comes to hand standing about in it. They sleep in it and go in and out by its front door, so there is a way between the two.
     */
    static Home byChance(long number){
        var home=new FamilyHomes();var chance=new Random(number*7919+17);
        var walls=List.of(Blocks.OAK_PLANKS,Blocks.COBBLESTONE,Blocks.BRICKS,Blocks.DIRT,Blocks.SPRUCE_LOG,Blocks.SANDSTONE,Blocks.GLASS);
        var stuff=List.of(Blocks.BOOKSHELF,Blocks.CHEST,Blocks.OAK_FENCE,Blocks.OAK_SLAB,Blocks.OAK_STAIRS,Blocks.BARREL,Blocks.CAULDRON,Blocks.RED_CARPET,Blocks.FLOWER_POT,Blocks.ANVIL,Blocks.COMPOSTER,Blocks.HAY_BLOCK,Blocks.SAND,Blocks.LANTERN,Blocks.CAKE,Blocks.HOPPER,Blocks.COBWEB);
        int ground=chance.nextInt(9)-9,swell=chance.nextInt(6),sea=chance.nextInt(3)==0?ground-1:-17;double a=.08+chance.nextDouble()*.2,b=.08+chance.nextDouble()*.2,turn=chance.nextDouble()*6;
        var top=new int[64][64];
        for(int x=-32;x<32;x++)for(int z=-32;z<32;z++){
            int high=Math.clamp(ground+(int)Math.round(swell*Math.sin(x*a+turn)*Math.cos(z*b)),-15,20);top[x+32][z+32]=high;
            home.box(x,-16,z,x,high-3,z,Blocks.STONE);home.box(x,Math.max(-16,high-2),z,x,high-1,z,Blocks.DIRT);home.set(x,high,z,(high<sea?Blocks.SAND:Blocks.GRASS_BLOCK).defaultBlockState());if(high<sea)home.box(x,high+1,z,x,sea,z,Blocks.WATER);
        }
        for(int i=0;i<chance.nextInt(8);i++){int x=chance.nextInt(56)-28,z=chance.nextInt(56)-28;if(Math.abs(x)>14||Math.abs(z)>14)home.tree(x,top[x+32][z+32]+1,z);}
        for(int i=0;i<chance.nextInt(5);i++){int x=chance.nextInt(56)-28,z=chance.nextInt(56)-28,w=chance.nextInt(5),deep=3+chance.nextInt(8);home.box(x,top[x+32][z+32]-deep,z,x+w,top[x+32][z+32],z+w,Blocks.AIR);}
        var wall=walls.get(chance.nextInt(walls.size()-1));int x0=-2-chance.nextInt(9),x1=2+chance.nextInt(9),z0=-2-chance.nextInt(9),z1=3+chance.nextInt(9),high=2+chance.nextInt(3);
        // It stands on its own footing where the ground is lower, and is dug into it where the ground is higher.
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(top[x+32][z+32]<-1)home.box(x,top[x+32][z+32]+1,z,x,-2,z,Blocks.COBBLESTONE);
        home.rooms(x0,z0,x1,z1,-1,high,wall,Blocks.OAK_PLANKS);
        for(int i=0;i<3+chance.nextInt(20);i++){int x=x0+1+chance.nextInt(x1-x0-1),z=z0+1+chance.nextInt(z1-z0-1);home.set(x,0,z,stuff.get(chance.nextInt(stuff.size())).defaultBlockState());}
        for(int i=0;i<chance.nextInt(4);i++){boolean across=chance.nextBoolean();int at=across?z0+1+chance.nextInt(z1-z0-1):x0+1+chance.nextInt(x1-x0-1);if(across)home.box(x0+1,0,at,x1-1,high-1,at,wall);else home.box(at,0,z0+1,at,high-1,z1-1,wall);}
        for(int i=0;i<4;i++){int x=x0+chance.nextInt(x1-x0+1),z=chance.nextBoolean()?z0:z1;home.set(x,1,z,Blocks.GLASS.defaultBlockState());}
        // Out by the front door, and on as far as chance has it, down or up to the ground.
        var side=Direction.from2DDataValue(chance.nextInt(4));int along=side.getAxis()==Direction.Axis.X?z0+1+chance.nextInt(z1-z0-1):x0+1+chance.nextInt(x1-x0-1);
        var door=switch(side){case SOUTH->new BlockPos(along,0,z1);case NORTH->new BlockPos(along,0,z0);case EAST->new BlockPos(x1,0,along);default->new BlockPos(x0,0,along);};
        int feet=0;var at=door;int far=2+chance.nextInt(11);
        for(int i=1;i<=far;i++){
            at=at.relative(side);if(Math.abs(at.getX())>31||Math.abs(at.getZ())>31)break;int here=top[at.getX()+32][at.getZ()+32]+1;if(i>1)feet+=Integer.signum(here-feet);
            home.box(at.getX(),feet,at.getZ(),at.getX(),feet+2,at.getZ(),Blocks.AIR);home.set(at.getX(),feet-1,at.getZ(),Blocks.GRAVEL.defaultBlockState());if(here<feet)home.box(at.getX(),here,at.getZ(),at.getX(),feet-2,at.getZ(),Blocks.COBBLESTONE);
        }
        // From inside the door to the bed one walks round no more than one corner.
        var in=door.relative(side.getOpposite());var bed=new BlockPos(-1,0,0);home.box(-1,0,-1,1,1,1,Blocks.AIR);home.box(Math.min(in.getX(),bed.getX()),0,in.getZ(),Math.max(in.getX(),bed.getX()),1,in.getZ(),Blocks.AIR);home.box(bed.getX(),0,Math.min(in.getZ(),bed.getZ()),bed.getX(),1,Math.max(in.getZ(),bed.getZ()),Blocks.AIR);
        home.box(in.getX(),0,in.getZ(),in.getX(),1,in.getZ(),Blocks.AIR);home.bed();
        home.front(door.getX(),0,door.getZ(),side,chance.nextBoolean()?side:side.getOpposite(),chance.nextInt(3)>0);
        if(chance.nextInt(3)>0){int x=x0+1+chance.nextInt(x1-x0-1),z=z0+1+chance.nextInt(z1-z0-1);if((x!=0||z<0||z>1)&&!new BlockPos(x,0,z).equals(in)&&x!=-1)home.table(x,0,z);}
        // What grows round it and what hangs on its walls, by a chance of its own.
        var small=new Random(number*104729+5);
        for(int x=-32;x<32;x++)for(int z=-32;z<32;z++)if(small.nextInt(3)==0)home.flower(x,top[x+32][z+32]+1,z,small.nextBoolean()?Blocks.POPPY:Blocks.DANDELION);
        for(int x=x0+1;x<x1;x++)for(int z=z0+1;z<z1;z++)for(var on:Direction.Plane.HORIZONTAL)if(small.nextInt(5)==0&&home.at(x,1,z).isAir()&&home.at(x+on.getStepX(),1,z+on.getStepZ()).is(wall))home.torch(x,1,z,on.getOpposite());
        return home.home("home "+number);
    }

    // ------------------------------------------------------------------ and how the House keeps them
    /**
     * What a copy's record says of the home it was taken from: its nearest bed and table, and of its doors the one they used most, or, where
     * the House never counted, the one nearest the bed.
     */
    static CompoundTag meta(Home home){
        var meta=new CompoundTag();BlockPos table=null,door=null;
        for(var at:BlockPos.betweenClosed(LOW,HIGH)){
            var s=home.blocks.stateAt(at);
            if(s.is(Blocks.CRAFTING_TABLE)&&(table==null||at.distSqr(BlockPos.ZERO)<table.distSqr(BlockPos.ZERO)))table=at.immutable();
            if(s.getBlock() instanceof DoorBlock&&s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER&&(door==null||at.distSqr(BlockPos.ZERO)<door.distSqr(BlockPos.ZERO)))door=at.immutable();
        }
        if(home.known)door=home.front;
        meta.putLong("Bedroom",BlockPos.ZERO.asLong());if(table!=null)meta.putLong("Kitchen",table.asLong());
        meta.putLong("Front",door.asLong());meta.putString("FrontFacing",home.blocks.stateAt(door).getValue(DoorBlock.FACING).getName());
        if(home.known){meta.putLong("OriginalFront",door.asLong());meta.putBoolean("FrontOriginal",true);}
        meta.putInt("SceneOffset",Math.min(-34,-14-door.getZ()));return meta;
    }
    /** Where in its reader's own world the bed of the home of this number stands. Nothing is there but what a case lays. */
    static BlockPos bed(int number){return new BlockPos(1340000+256*number,90,1340000);}
    /** The House's record of the family's copies of these homes, each its reader's, in the order they are given; slept in and taken, and still to be laid. */
    static CompoundTag family(Map<UUID,Home> homes,Map<UUID,ListTag> entities){
        var list=new ListTag();
        homes.forEach((reader,home)->{
            var copy=new CompoundTag();copy.putUUID("Reader",reader);copy.putString("Place",LabyrinthPlace.FAMILY_COPY.id());copy.putInt("Index",list.size());copy.putLong("Bed",bed(list.size()).asLong());copy.putLong("Day",0);
            copy.putInt("CaptureCursor",25);copy.putInt("BuildCursor",0);copy.putBoolean("Captured",true);copy.putBoolean("Built",false);copy.put("Snapshot",home.blocks.save());copy.put("Meta",meta(home));copy.put("Entities",entities.getOrDefault(reader,new ListTag()));list.add(copy);
        });
        var record=new CompoundTag();record.put("Copies",list);record.putInt("NextIndex",list.size());record.put("Readers",new ListTag());return record;
    }
    /** The first so many of them as a version before 0.4.833 had written them down: laid, an extra door and a stair in it, and the weapon taken from its frame. */
    static CompoundTag before(CompoundTag record,int many){
        for(int i=0;i<many;i++){
            var copy=record.getList("Copies",Tag.TAG_COMPOUND).getCompound(i);copy.putBoolean("Built",true);copy.putInt("BuildCursor",64*48*64);
            var meta=copy.getCompound("Meta");meta.putBoolean("Cold0830",true);meta.putLong("Extra",new BlockPos(5,0,-40).asLong());meta.putBoolean("StairMade",true);meta.putUUID("Heirloom",UUID.randomUUID());
        }
        return record;
    }
    /** The same for one home, for a client's pictures. */
    public static CompoundTag family(Kind kind,UUID reader){return family(Map.of(reader,of(kind)),Map.of());}
}
