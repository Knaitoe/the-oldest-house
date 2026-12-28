package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Walkable, sealed lake scenes. Natural rock contours hide the boundaries of each slot. */
public final class IndianLakeArchitecture {
    private static final int F = LabyrinthBuilder.flags();
    /** 0.4.769: the drowned steeple's axis at its belfry's lowest row, in the Shallows and on the phone's lake (DrownedSteeple). */
    public static final BlockPos SHALLOWS_STEEPLE=new BlockPos(11,1,-25),PHONE_STEEPLE=new BlockPos(0,-1,-37);
    private IndianLakeArchitecture() {}
    public static void cave(ServerLevel level, BlockPos base) {
        for (int z=-47;z<=0;z++) for (int x=-15;x<=15;x++) for (int y=-3;y<=10;y++) {
            int width = z < -38 ? 8 : z < -10 ? 11 + Math.floorMod(z,5)/2 : 14;
            int ceiling = z < -10 ? 6 + Math.floorMod(x*7+z,3) : 10;
            boolean rock = Math.abs(x)>=width || z==-47 || z==0 || y>=ceiling || y==-3;
            BlockState state = rock ? stone(x,y,z) : y==-1 ? stone(x,-1,z) : y < -1 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.AIR.defaultBlockState();
            if (z>=-10 && z<=-2 && Math.abs(x)>=2 && Math.abs(x)<=8 && y>=-2 && y<=-1) state=Blocks.WATER.defaultBlockState();
            BuildBlocks.set(level,base.offset(x,y,z),state,F);
        }
        mouth(level,base);
        // The entrance is a narrow causeway at the waterline. Rows face the lake behind it.
        for (int z=-10;z<=-2;z++) for (int x=-1;x<=1;x++)
            BuildBlocks.set(level,base.offset(x,-1,z),RoomShell.CAUSEWAY.get().defaultBlockState(),F);
        for (int row=0;row<6;row++) for (int x=-7;x<=7;x++) {
            if (Math.abs(x)<2) continue;
            int z=-15-row*4;
            BuildBlocks.set(level,base.offset(x,0,z),LabyrinthBuilder.stairs(RoomShell.PEW.get(),Direction.NORTH),F);
            if (Math.abs(x)==7) BuildBlocks.set(level,base.offset(x,1,z),Blocks.DARK_OAK_FENCE.defaultBlockState(),F);
        }
        for (int z=-12;z>=-38;z-=6) for (int side:new int[]{-1,1}) {
            BuildBlocks.set(level,base.offset(side*10,0,z),Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(),F);
            light(level,base.offset(side*9,4,z),4);
        }
        // A dry recess beyond the last row holds the old canoe, not a replenishing loot container.
        for(int x=-3;x<=3;x++)for(int z=-44;z<=-39;z++)
            BuildBlocks.set(level,base.offset(x,-1,z),Blocks.GRAVEL.defaultBlockState(),F);
        light(level,base.offset(0,3,-42),7);
        lectern(level,base.offset(WATERLINE),waterline());
        LabyrinthBuilder.doors(level,base,LabyrinthPlace.PRESERVED_CAVE);
    }
    /** 0.4.850: the way in through the rock behind the door, as wide as the door is. The rock had run on across it, and nobody could walk in. */
    static void mouth(ServerLevel level,BlockPos base){
        for(int y=0;y<=1;y++)if(BuildBlocks.state(level,base.above(y)).is(stone(0,y,0).getBlock()))BuildBlocks.set(level,base.above(y),Blocks.AIR.defaultBlockState(),F);
    }
    public static void shallows(ServerLevel level,BlockPos base) {
        for(int z=-36;z<=0;z++)for(int x=-18;x<=18;x++)for(int y=-4;y<=10;y++){
            boolean edge=x==-18||x==18||z==-36||z==0||y==10;
            BlockState state=edge?Blocks.BLACK_CONCRETE.defaultBlockState()
                    :y==-4?Blocks.DEEPSLATE.defaultBlockState()
                    :z<=-14&&y<=-1?Blocks.WATER.defaultBlockState()
                    :y<=-1?(z<=-14?Blocks.GRAVEL:Blocks.COARSE_DIRT).defaultBlockState():Blocks.AIR.defaultBlockState();
            BuildBlocks.set(level,base.offset(x,y,z),state,F);
        }
        for(int x=-15;x<=15;x+=5) {
            if(Math.abs(x)<3)continue;
            for(int y=0;y<5;y++) BuildBlocks.set(level,base.offset(x,y,-2),Blocks.DARK_OAK_LOG.defaultBlockState(),F);
            for(int dx=-2;dx<=2;dx++) BuildBlocks.set(level,base.offset(x+dx,5,-2),Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true),F);
        }
        for(int side:new int[]{-1,1})for(int z=-16;z>=-30;z-=3)
            BuildBlocks.set(level,base.offset(side*15,0,z),Blocks.SUGAR_CANE.defaultBlockState(),F);
        // The same drowned steeple fixes this memory to the lake already visited. 0.4.769 (the owner: "make it more obviously a
        // church"): Proofrock's steeple as it stands there, out of the lake to its belfry, the nave's roof under the water before it;
        // nearer the beach than the bare column stood, east of the line she runs, with open water between it and the east bank
        // (LakeLandscape.reach).
        DrownedSteeple.build(base.offset(SHALLOWS_STEEPLE),-4,base.getY()-1,(at,s)->BuildBlocks.set(level,at,s,F));
        DrownedSteeple.nave(base.offset(SHALLOWS_STEEPLE.getX(),-3,SHALLOWS_STEEPLE.getZ()),6,base.getY()-1,(at,s)->BuildBlocks.set(level,at,s,F));
        light(level,base.offset(2,3,-8),8);light(level,base.offset(0,2,-13),6);
        LabyrinthBuilder.doors(level,base,LabyrinthPlace.SHALLOWS);
    }
    public static void phone(ServerLevel level,BlockPos base){
        for(int z=-60;z<=0;z++)for(int x=-26;x<=26;x++)for(int y=-4;y<=10;y++){
            boolean wall=Math.abs(x)==26||z==-60||z==0||y==10;
            BlockState state=wall?Blocks.BLACK_CONCRETE.defaultBlockState():y==-4?Blocks.DEEPSLATE.defaultBlockState()
                    :y<=-1?(z<=-11?Blocks.WATER:Blocks.COARSE_DIRT).defaultBlockState():Blocks.AIR.defaultBlockState();
            BuildBlocks.set(level,base.offset(x,y,z),state,F);
        }
        // An enclosed night sky keeps the other stacked House rooms out of the shot.
        for(int z=-56;z<=-7;z+=7)for(int x=-21;x<=21;x+=7){
            if(Math.floorMod(x*7+z*11,5)<2){BuildBlocks.set(level,base.offset(x,10,z),Blocks.WHITE_CONCRETE.defaultBlockState(),F);light(level,base.offset(x,9,z),3);}
        }
        for(int z=-1;z>=-11;z--)for(int x=-1;x<=1;x++)BuildBlocks.set(level,base.offset(x,-1,z),Blocks.DARK_OAK_PLANKS.defaultBlockState(),F);
        for(int z=-3;z>=-9;z-=3)for(int x:new int[]{-2,2})BuildBlocks.set(level,base.offset(x,0,z),Blocks.DARK_OAK_FENCE.defaultBlockState(),F);
        for(int side:new int[]{-1,1})for(int z=-4;z>=-8;z-=4){
            for(int y=0;y<5;y++)BuildBlocks.set(level,base.offset(side*17,y,z),Blocks.DARK_OAK_LOG.defaultBlockState(),F);
            for(int dx=-2;dx<=2;dx++)BuildBlocks.set(level,base.offset(side*17+dx,5,z),Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true),F);
        }
        // 0.4.769 (the owner: "make it more obviously a church"): the same steeple, drowned higher, the lake up to its louvers. The
        // arches' heads, lit from inside, the spire with the bell in its open course, and the cross stand above the water. It still
        // offers no footing a swimmer can reach: its lowest dry ledge is a block over the surface. The canoe films it from within
        // eight blocks and can row up against it (PhoneCanoe.STEEPLE). The nave's roof runs under the canoe's lane toward the jetty,
        // its ridge a block under the boat.
        DrownedSteeple.build(base.offset(PHONE_STEEPLE),-2,base.getY()-1,(at,s)->BuildBlocks.set(level,at,s,F));
        DrownedSteeple.nave(base.offset(PHONE_STEEPLE).below(2),7,base.getY()-1,(at,s)->BuildBlocks.set(level,at,s,F));
        light(level,base.offset(0,4,-8),5);
        // 0.4.121: moonlight on the water over the steeple, so the phone finds its pale top in the dark (unseen, waterlogged).
        for(int x:new int[]{-3,3})for(int z:new int[]{-34,-40})BuildBlocks.set(level,base.offset(x,-1,z),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,7).setValue(LightBlock.WATERLOGGED,true),F);
        LabyrinthBuilder.doors(level,base,LabyrinthPlace.PHONE_CANOE);
    }
    private static BlockState stone(int x,int y,int z){
        return (Math.floorMod(x*17+y*3+z*7,11)<3?Blocks.MOSSY_COBBLESTONE:Math.floorMod(x+z,5)==0?Blocks.TUFF:Blocks.DEEPSLATE).defaultBlockState();
    }
    public static void light(ServerLevel level,BlockPos pos,int value){BuildBlocks.set(level,pos,Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,value),F);}
    /** The stand on the near shore of the cave, and what an explorer left on it. */
    static final BlockPos WATERLINE=new BlockPos(11,0,-5);
    static ItemStack waterline(){
        return HouseWriting.book("At the waterline","An explorer",List.of(
                "THE WATERLINE\n\nThey are not bones. The oldest coat has brass buttons. The youngest still has a red mark from its collar.\n\nThe lake keeps them as they were.",
                "I crossed between the pews with my knees bent. When I stood and hurried, one more voice joined the song.\n\nAt the back, something wooden scraped against the stone.",
                "Doors, food, a fall, a shot: they hear those too. Crouching quiets your feet. It does not quiet everything you do.\n\nThe way out is still behind you.").stream().map(p->HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p)).toList());
    }
    private static void lectern(ServerLevel level,BlockPos at,ItemStack book){
        BuildBlocks.set(level,at,Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING,Direction.SOUTH).setValue(LecternBlock.HAS_BOOK,true),F);
        BuildBlocks.after(level,()->{if(level.getBlockEntity(at) instanceof LecternBlockEntity desk){desk.setBook(book);desk.setChanged();}});
    }
}
