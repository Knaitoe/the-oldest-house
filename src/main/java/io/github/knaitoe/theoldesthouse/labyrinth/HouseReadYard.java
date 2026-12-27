package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.RugFloorBlock;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.Part.*;

/**
 * 0.4.842 (docs/QUIET_ROOMS_0_4_842.md): the yard at supper time, the house behind it and the woods round both. The yard lies in an empty world, and its
 * land had ended in the open on one side and in a bank of earth like a battlement on the others, with six trees like boxes on sticks. The ground rises
 * now by degrees into woods on every side, so deep that nobody sees through them or gets to their end. The house is papered inside wherever one looks
 * at a wall, and has a kitchen in it. HouseReadPorch has what happens here, and adds what that needs.
 */
public final class HouseReadYard {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE,SALT=8632;
    /** The ends of the land, and what is above it. */
    public static final int WEST=-34,EAST=34,FAR=-58,NEAR=24,LOW=-5,HIGH=22;
    /** Old trees that stand by themselves at the edge of the yard; the fireflies are thickest at them (HouseReadPorch.FIREFLY_SPOTS). */
    static final int[][] OLD_TREES={{-19,-35},{19,-33},{18,-13},{-19,8},{19,8},{7,-43}};
    private HouseReadYard(){}

    // ------------------------------------------------------------------------------------------------ the shape of the land
    private static double away(int x,int z,int x0,int z0,int x1,int z1){return Math.hypot(Math.max(0,Math.max(x0-x,x-x1)),Math.max(0,Math.max(z0-z,z-z1)));}
    /** How far a spot lies outside the open ground: the yard, the road out, and the lot next door. */
    static double out(int x,int z){return Math.min(away(x,z,-19,-34,20,12),Math.min(away(x,z,9,-42,17,-31),away(x,z,-25,-32,-16,-13)));}
    /** The top layer of the ground: level in the yard, where the dog runs, and higher the farther into the woods. */
    static int top(int x,int z){
        double out=out(x,z);
        return -1+(int)Math.round(Math.max(0,Math.min(5,(out-1.5)*.3+1.8*(LakeHouseShore.drift(x,z,9,SALT)-.45)*Math.min(1,out/4))));
    }
    /** The gravel drive, from the hedge to the mailbox, and the dirt road it goes on as, up to the door among the trees. */
    private static boolean drive(int x,int z){return z<=11&&z>=-24&&along(x,z);}
    private static boolean road(int x,int z){return z<-24&&z>=-44&&along(x,z);}
    /** Five wide everywhere, and six or seven in stretches. */
    private static boolean along(int x,int z){return x>=11&&x<=15||(x==10||x==16)&&!(x==10&&z<-20&&z>-26)&&LakeHouseShore.drift(x*7,z,5,SALT+1)>.52;}
    /** Where the grass is worn off: from the hedge door to the steps, from the steps to the side gate's gravel, and under the swing. */
    private static boolean worn(int x,int z){
        double w=LakeHouseShore.drift(x,z,4,SALT+2);
        if(z>=1&&z<=12&&Math.abs(x-.5-1.3*Math.sin(z*.45))<.7+w)return true;
        if(z>=0&&z<=2&&x>=-8&&x<0&&w>.35)return true;
        return Math.hypot((x+9)/2.2,(z-2.2)/1.6)<.75+.5*w;
    }
    /** The gravel from the porch's corner to the side gate, and past it a little way; from there a trodden way goes off among the trees. */
    private static boolean side(int x,int z){return x>=-18&&x<=-7&&Math.abs(z+8)<=1+(LakeHouseShore.drift(x,z<-8?3:40,4,SALT+3)>.6?1:0);}
    private static boolean trail(int x,int z){return x<-18&&x>=-31&&Math.abs(z+8-2.6*Math.sin((x+18)*.3))<=1.1;}
    /** The two ruts next door's truck has worn, off the road and round behind the house. */
    private static boolean rut(int x,int z){return (z==-31||z==-29)&&x<=10&&x>=-21&&LakeHouseShore.drift(x,z,5,SALT+4)>.3;}

    static void build(ServerLevel l,BlockPos b){
        BuildBlocks.parts(l,WEST,EAST,6,x->land(l,b,x));
        BuildBlocks.part(l,()->{walls(l,b);roof(l,b);porch(l,b);});
        BuildBlocks.part(l,()->rooms(l,b));
        BuildBlocks.part(l,()->yard(l,b));
        // 0.4.764: the evening read two ways (HouseReadPorch).
        BuildBlocks.part(l,()->HouseReadPorch.build(l,b));
        BuildBlocks.part(l,()->edges(l,b));
        BuildBlocks.part(l,()->trees(l,b));
        BuildBlocks.part(l,()->plants(l,b));
    }

    private static void land(ServerLevel l,BlockPos b,int x){
        for(int z=FAR;z<=NEAR;z++){int h=top(x,z);box(l,b,x,LOW,z,x,h-1,z,Blocks.DIRT);put(l,b,x,h,z,ground(x,z).defaultBlockState());}
    }
    private static Block ground(int x,int z){
        if(drive(x,z)||side(x,z))return Blocks.GRAVEL;
        if(trail(x,z))return Blocks.COARSE_DIRT;
        if(road(x,z))return x==13&&LakeHouseShore.drift(x,z,6,SALT+5)>.3?Blocks.GRASS_BLOCK:Blocks.COARSE_DIRT;
        // Nothing has grown under the porch in years.
        if(x>=-6&&x<=6&&z<=-2&&z>=-24)return Blocks.DIRT;
        double out=out(x,z);
        if(out==0)return worn(x,z)||rut(x,z)||Landscapes.patch(x,z,.07,SALT+6)?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK;
        return needles(x,z)&&(needles(x-1,z)||needles(x+1,z)||needles(x,z-1)||needles(x,z+1))?Blocks.PODZOL:Blocks.GRASS_BLOCK;
    }

    /** What the trees have dropped, in patches and round each of the old ones. */
    private static boolean needles(int x,int z){return out(x,z)>0&&!trail(x,z)&&(Landscapes.patch(x,z,.38,SALT+8)||old(x,z,1.6));}

    // ------------------------------------------------------------------------------------------------ the house
    private static BlockState lined(Direction paper){return HouseReadRegistry.LINED.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,paper);}
    private static BlockState window(){return HouseReadRegistry.WINDOW.get().defaultBlockState();}
    /**
     * 0.4.160: the house in its own materials. A raised porch on posts, two clear blocks under its floor and a lattice
     * skirt open at both sides; the house behind it, papered inside, under a gabled shingle roof.
     */
    private static void walls(ServerLevel l,BlockPos b){
        var boards=HouseReadRegistry.CLAPBOARD.get();var paper=HouseReadRegistry.WALLPAPER.get();
        box(l,b,-6,2,-24,6,2,-2,HouseReadRegistry.PORCH_BOARDS.get());
        for(int x:new int[]{-6,6})box(l,b,x,3,-24,x,10,-8,boards);
        for(int z:new int[]{-24,-8}){box(l,b,-6,3,z,6,10,z,boards);box(l,b,-4,3,z,4,6,z,lined(z==-24?Direction.SOUTH:Direction.NORTH));}
        for(int x:new int[]{-5,5})box(l,b,x,3,-23,x,6,-9,paper);
        box(l,b,-5,7,-23,5,7,-9,HouseReadRegistry.CEILING.get());
        // The kitchen's floor, and boards in the front room.
        box(l,b,-4,2,-23,4,2,-15,HouseReadRegistry.LINOLEUM.get());box(l,b,-4,2,-14,4,2,-9,HouseReadRegistry.FLOORBOARDS.get());
        // A brick foundation under the house; only the porch is open underneath.
        box(l,b,-6,0,-24,6,1,-8,HouseReadRegistry.LOT_WALL.get());
        // The room upstairs, as much of it as is seen from the yard.
        box(l,b,-4,8,-13,4,10,-13,paper);for(int x:new int[]{-4,4})box(l,b,x,8,-12,x,10,-9,paper);box(l,b,-4,11,-13,4,11,-9,HouseReadRegistry.CEILING.get());
        // Windows front and back, two to either side, and dark ones over those; the screen door, and the front door at the back of the hall.
        for(int x:new int[]{-3,3})for(int z:new int[]{-24,-8})box(l,b,x,4,z,x+1,5,z,window());
        for(int side:new int[]{-1,1})for(int z:new int[]{-20,-12}){box(l,b,6*side,4,z,6*side,5,z+1,window());box(l,b,5*side,4,z,5*side,5,z+1,Blocks.AIR);}
        for(int side:new int[]{-1,1}){box(l,b,6*side,8,-19,6*side,9,-18,window());int x=side<0?-3:3;box(l,b,x,8,-24,x+1,9,-24,window());}
        HouseReadRooms.door(l,b,HouseReadRooms.SCREEN,HouseReadRegistry.SCREEN.get(),Direction.SOUTH);
        HouseReadRooms.door(l,b,FRONT,HouseReadRegistry.PANEL_DOOR.get(),Direction.SOUTH);
    }
    static final BlockPos FRONT=new BlockPos(0,3,-24);
    /** Shingle stairs up both sides to the ridge, clapboard filling the gable ends, an overhang all round, and the chimney. */
    private static void roof(ServerLevel l,BlockPos b){
        var stairs=HouseReadRegistry.SHINGLE_STAIRS.get().defaultBlockState();
        for(int k=0;k<7;k++){int y=11+k;
            box(l,b,-(7-k),y,-25,-(7-k),y,-7,stairs.setValue(StairBlock.FACING,Direction.EAST));
            box(l,b,7-k,y,-25,7-k,y,-7,stairs.setValue(StairBlock.FACING,Direction.WEST));
            for(int z:new int[]{-24,-8})box(l,b,-(6-k),y,z,6-k,y,z,HouseReadRegistry.CLAPBOARD.get());}
        box(l,b,0,17,-25,0,17,-7,HouseReadRegistry.SHINGLES.get());box(l,b,0,18,-25,0,18,-7,HouseReadRegistry.SHINGLE_SLAB.get());
        box(l,b,3,8,-21,4,19,-20,HouseReadRegistry.LOT_WALL.get());
    }
    /**
     * Posts from the ground to the roof at its corners and middle, railings round it with a gap for the steps, a shingle roof, and lattice between
     * the posts below, open at z -5 on both sides.
     */
    private static void porch(ServerLevel l,BlockPos b){
        var post=HouseReadRegistry.POST.get();var rail=HouseReadRegistry.RAIL.get();var lattice=HouseReadRegistry.LATTICE.get();var boards=HouseReadRegistry.PORCH_BOARDS.get();
        for(int x:new int[]{-6,6})for(int z:new int[]{-7,-2}){box(l,b,x,0,z,x,1,z,post);box(l,b,x,3,z,x,6,z,post);}
        for(int x:new int[]{-6,6})for(int z=-6;z<=-3;z++){put(l,b,x,3,z,rail.defaultBlockState());if(z!=-5)box(l,b,x,0,z,x,1,z,lattice);}
        for(int x=-5;x<=5;x++)if(Math.abs(x)>1){put(l,b,x,3,-2,rail.defaultBlockState());box(l,b,x,0,-2,x,1,-2,lattice);}
        // The steps rest on solid boards, so nothing hangs over air.
        box(l,b,-1,0,-1,1,0,-1,boards);box(l,b,-1,0,-2,1,1,-2,boards);
        box(l,b,-7,7,-7,7,7,-1,HouseReadRegistry.SHINGLE_SLAB.get());box(l,b,-7,6,-1,7,6,-1,HouseReadRegistry.TRIM.get());
        var step=HouseReadRegistry.PORCH_STEP.get().defaultBlockState();
        for(int y=0;y<3;y++)box(l,b,-1,y,-y,1,y,-y,step.setValue(StairBlock.FACING,Direction.NORTH));
        // Before the front door, on the road's side, a stoop of its own. The door had opened on a drop.
        box(l,b,-1,0,-25,1,2,-25,boards);for(int y=0;y<3;y++){box(l,b,-1,y,-28+y,1,y,-28+y,step.setValue(StairBlock.FACING,Direction.SOUTH));if(y>0)box(l,b,-1,0,-28+y,1,y-1,-28+y,boards);}
        HouseReadRooms.fitting(l,b,HouseReadRooms.PORCH_LIGHTS.get(0),PORCH_LIGHT);
        HouseReadRooms.fitting(l,b,HouseReadRooms.RAIL_AT,RAIL,Direction.SOUTH);
    }
    /** The kitchen along the road's side and the warm table before it; in the front room a chair at the window, the lamp, and the news. */
    private static void rooms(ServerLevel l,BlockPos b){
        // 0.4.769 (the owner's note: "actual edible food at the table"): the plate is a supper, eaten a bite at a time (HouseReadPorch.use).
        fit(l,b,-1,3,-17,TABLE_END,Direction.EAST);fit(l,b,0,3,-17,TABLE_MID,Direction.SOUTH);fit(l,b,1,3,-17,TABLE_END,Direction.WEST);HouseReadRooms.fitting(l,b,HouseReadPorch.SUPPER_AT,SUPPER,Direction.SOUTH);
        fit(l,b,0,3,-16,CHAIR,Direction.SOUTH);fit(l,b,0,3,-18,CHAIR,Direction.NORTH);HouseReadRooms.fitting(l,b,HouseReadRooms.PORCH_LIGHTS.get(1),PENDANT);HouseReadRooms.fitting(l,b,HouseReadRooms.PORCH_LIGHTS.get(3),PENDANT);
        for(int x:new int[]{-3,-1,1,2,4})put(l,b,x,3,-23,HouseReadRegistry.COUNTER.get().defaultBlockState());
        fit(l,b,-2,3,-23,SINK,Direction.SOUTH);fit(l,b,-4,3,-23,FRIDGE,Direction.SOUTH);fit(l,b,-4,4,-23,FRIDGE_TOP,Direction.SOUTH);
        // Its hands stand at twenty-five past six, or the clock would show the real hour: the six o'clock news is still on.
        fit(l,b,0,5,-23,WALL_CLOCK,Direction.SOUTH);
        BuildBlocks.after(l,()->{if(l.getBlockEntity(b.offset(0,5,-23)) instanceof HouseReadPropBlock.Fitting clock){var hour=new net.minecraft.nbt.CompoundTag();hour.putInt("From",18*3600+25*60);clock.setRead(hour);}});
        fit(l,b,3,3,-12,SIDE_TABLE,Direction.SOUTH);HouseReadRooms.fitting(l,b,HouseReadRooms.PORCH_LIGHTS.get(2),LAMP);
        // The six o'clock news is heard from here (HouseReadSites.porch).
        fit(l,b,4,3,-15,SIDE_TABLE,Direction.WEST);fit(l,b,4,4,-15,RADIO,Direction.WEST);
        fit(l,b,-4,3,-12,RADIATOR,Direction.EAST);put(l,b,-4,3,-14,HouseReadBathBlock.of(HouseReadBathBlock.Kind.FERN,Direction.EAST));
        fit(l,b,4,5,-17,PHOTOGRAPHS,Direction.WEST);fit(l,b,-4,5,-16,SAMPLER,Direction.EAST);
        RugFloorBlock.lay((at,s)->BuildBlocks.set(l,b.offset(at),s,F),-2,2,-13,1,-10,RugFloorBlock.Tone.RED);
    }

    // ------------------------------------------------------------------------------------------------ the yard
    private static final BlockState HEDGE=Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
    private static void yard(ServerLevel l,BlockPos b){
        // The gravel goes on past the mailbox as a dirt road, into the trees. None of the three ways on needs a key.
        // Its door is on the north side of the model, turned here to the drive.
        HouseReadRooms.fitting(l,b,new BlockPos(10,0,-23),MAILBOX,Direction.WEST);
        // An old swing set, red pipes with a bar across, rope, and a seat that can be gently nudged. It had stood between two square white posts with a beam across, like a gate.
        for(int x:new int[]{-12,-7}){
            for(var side:new Direction[]{Direction.SOUTH,Direction.NORTH}){int z=2+side.getStepZ();fit(l,b,x,0,z,FRAME_FOOT,side);fit(l,b,x,1,z,FRAME_LOW,side);}
            fit(l,b,x,1,2,FRAME_STAY,Direction.SOUTH);fit(l,b,x,2,2,FRAME_HIGH,Direction.SOUTH);fit(l,b,x,3,2,FRAME_NECK,Direction.SOUTH);fit(l,b,x,4,2,FRAME_END,x<-10?Direction.SOUTH:Direction.NORTH);
        }
        for(int x=-11;x<=-8;x++)put(l,b,x,4,2,HouseReadRegistry.FITTING.get().defaultBlockState().setValue(HouseReadPropBlock.PART,FRAME_BAR).setValue(HorizontalDirectionalBlock.FACING,Direction.SOUTH).setValue(HouseReadPropBlock.TURNED,x==-10||x==-9));
        for(int x:new int[]{-10,-9}){box(l,b,x,1,2,x,3,2,HouseReadRegistry.ROPE.get());HouseReadRooms.fitting(l,b,new BlockPos(x,0,2),SWING);}
        // One picket fence all along the west side, stepping in a block past next door's, with the side gate in it.
        var picket=HouseReadRegistry.PICKET.get();
        box(l,b,-16,0,-25,-16,0,-12,picket);box(l,b,-15,0,-12,-15,0,13,picket);
        put(l,b,-15,0,-8,HouseReadRegistry.GATE.get().defaultBlockState().setValue(FenceGateBlock.FACING,Direction.EAST));
        // A clipped hedge along the bottom of the yard, higher where the door is; and a door in the same leaves at the end of the road.
        for(int x=-14;x<=20;x++)for(int z=13;z<=14;z++){int h=Math.abs(x)<=2?3:2+(LakeHouseShore.drift(x,z,5,SALT+10)>.62?1:0);box(l,b,x,0,z,x,h-1,z,HEDGE);}
        box(l,b,-2,3,13,2,3,14,HEDGE);
        for(int x=8;x<=20;x++){
            // Its face goes in and out by a block, and its top up and down; only by the door is it clipped.
            boolean door=Math.abs(x-14)<=1;int face=door||LakeHouseShore.drift(x,3,3,SALT+11)>.5?-42:-43;
            for(int z=-45;z<=face;z++)box(l,b,x,0,z,x,door?3:2+(int)Math.round(2.4*LakeHouseShore.drift(x,z,4,SALT+9)),z,HEDGE);
        }
        HouseReadRooms.door(l,b,HouseReadRooms.PORCH_ENTRY,HouseReadRegistry.BOATHOUSE_DOOR.get(),Direction.SOUTH);box(l,b,0,0,14,0,1,14,Blocks.AIR);box(l,b,0,0,15,0,1,15,HEDGE);
        HouseReadRooms.door(l,b,ROAD,HouseReadRegistry.BOATHOUSE_DOOR.get(),Direction.SOUTH);box(l,b,14,0,-43,14,1,-43,Blocks.AIR);
    }
    static final BlockPos ROAD=new BlockPos(14,0,-42);

    // ------------------------------------------------------------------------------------------------ what grows
    /** Thick growth at the last of the land, all the way round. */
    private static void edges(ServerLevel l,BlockPos b){
        var growth=new LandsEdge.Growth(Blocks.SPRUCE_LEAVES,Blocks.OAK_LEAVES,2.6,5,false);
        LandsEdge.grow(l,b,WEST,FAR,WEST,NEAR,Direction.EAST,0,growth);LandsEdge.grow(l,b,EAST,FAR,EAST,NEAR,Direction.WEST,0,growth);
        LandsEdge.grow(l,b,WEST,FAR,EAST,FAR,Direction.SOUTH,0,growth);LandsEdge.grow(l,b,WEST,NEAR,EAST,NEAR,Direction.NORTH,0,growth);
    }
    /** The old trees at the edge of the yard, then oak, spruce and a birch here and there, close together, with bushes along the front of them. */
    private static void trees(ServerLevel l,BlockPos b){
        for(var t:OLD_TREES)tree(l,b,t[0],t[1],1,9);
        for(int gx=WEST+3;gx<=EAST-2;gx+=4)for(int gz=FAR+3;gz<=NEAR-2;gz+=4){
            int x=gx+LakeHouseShore.hash(gx,gz,SALT+12)%3-1,z=gz+LakeHouseShore.hash(gx,gz,SALT+13)%3-1;
            if(out(x,z)<2.4||LakeHouseShore.drift(x,z,7,SALT+14)<.16||old(x,z,3.5)||z>12&&z<17&&Math.abs(x)<4||trail(x,z)||trail(x,z-1)||trail(x,z+1))continue;
            double n=LakeHouseShore.drift(x,z,10,SALT+15);int type=n<.36?0:n<.8?1:2,tall=8+LakeHouseShore.hash(x,z,SALT+16)%3,h=top(x,z);
            tree(l,b,x,z,type,Math.min(tall,HIGH-3-h));
        }
        for(int x=WEST+1;x<EAST;x++)for(int z=FAR+1;z<NEAR;z++){
            double out=out(x,z);if(out<.9||out>4.5||old(x,z,1.6)||trail(x,z)||LakeHouseShore.drift(x,z,4,SALT+17)<.66)continue;
            var at=b.offset(x,top(x,z)+1,z);if(!BuildBlocks.state(l,at).isAir())continue;
            var leaf=(LakeHouseShore.drift(x,z,9,SALT+18)<.5?Blocks.OAK_LEAVES:Blocks.SPRUCE_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
            BuildBlocks.set(l,at,leaf,F);if(LakeHouseShore.drift(x,z,4,SALT+17)>.76&&BuildBlocks.state(l,at.above()).isAir())BuildBlocks.set(l,at.above(),leaf,F);
        }
    }
    /** A tree whose trunk goes all the way up. Where a neighbor's crown had been there first, the trunk had been left out of it. */
    private static void tree(ServerLevel l,BlockPos b,int x,int z,int type,int height){
        Landscapes.tree(l,b,x,z,type,height,0,0);int h=top(x,z);var trunk=BuildBlocks.state(l,b.offset(x,h+1,z));if(!trunk.is(BlockTags.LOGS))return;
        for(int y=2;y<=height;y++)if(BuildBlocks.state(l,b.offset(x,h+y,z)).is(BlockTags.LEAVES))put(l,b,x,h+y,z,trunk);
    }
    private static boolean old(int x,int z,double within){for(var t:OLD_TREES)if(Math.hypot(x-t[0],z-t[1])<within)return true;return false;}
    /** Grass let grow at the edges, by the fence, the hedge and the walls, a little of it all over the yard, and ferns among the trees. */
    private static void plants(ServerLevel l,BlockPos b){
        for(int x=WEST+1;x<EAST;x++)for(int z=FAR+1;z<NEAR;z++){
            double out=out(x,z);var at=b.offset(x,top(x,z)+1,z);if(!BuildBlocks.state(l,at).isAir())continue;
            var under=BuildBlocks.state(l,at.below());if(!under.is(Blocks.GRASS_BLOCK)&&!under.is(Blocks.PODZOL))continue;
            boolean edge=x>=-14&&x<=-13||z>=11&&z<=12||Math.abs(x)>=7&&Math.abs(x)<=8&&z>=-25&&z<=-9||x>=17;double chance=LakeHouseShore.chance(x,z,SALT+19),grown=LakeHouseShore.drift(x,z,7,SALT+20);
            double thick=out>0?.2+.25*grown:edge?.5*grown+.1:Math.max(0,grown-.52)*.5;if(chance>thick)continue;
            boolean tall=(out>0||edge)&&chance<thick*.3&&BuildBlocks.state(l,at.above()).isAir();
            var plant=out>1.5&&LakeHouseShore.drift(x,z,5,SALT+21)>.45?tall?Blocks.LARGE_FERN:Blocks.FERN:tall?Blocks.TALL_GRASS:Blocks.SHORT_GRASS;
            BuildBlocks.plant(l,at,plant.defaultBlockState(),F);
        }
    }

    // ------------------------------------------------------------------------------------------------ laying it
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,BlockState s){BuildBlocks.box(l,b.offset(x,y,z),b.offset(X,Y,Z),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,Block s){box(l,b,x,y,z,X,Y,Z,s.defaultBlockState());}
    private static void put(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void fit(ServerLevel l,BlockPos b,int x,int y,int z,HouseReadPropBlock.Part part,Direction facing){HouseReadRooms.fitting(l,b,x,y,z,part,facing);}
}
