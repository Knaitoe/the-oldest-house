package io.github.knaitoe.theoldesthouse.client.film;

import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.SlabType;

/** 0.4.831: the small town three of the films are shot in: one street with oaks on both sides. By night the windows are lit, and so are the lamps. */
final class Town {
    private Town(){}
    /** Where the houses stand: as far as this along the street, northward from 0. */
    static final int LONG=44;
    private static Tex pane(int glass,int bar){var p=new int[256];for(int y=0;y<16;y++)for(int x=0;x<16;x++)p[y*16+x]=0xFF000000|(x==0||x==15||y==0||y==15||x==7||x==8||y==8?bar:y<8?Raster.mix(glass,0xFFFFFF,.18F):glass);return Tex.made(16,16,p);}
    static Stage street(boolean night){
        var s=new Stage(-15,-1,-LONG-6,15,15,14).open().green(0x6E9C44,0x4E9030);var random=new Random(3);
        s.box(-15,-1,-LONG-6,15,-1,14,Blocks.DIRT).box(-15,0,-LONG-6,15,0,14,Blocks.GRASS_BLOCK).box(-3,0,-LONG-6,3,0,14,Blocks.GRAY_CONCRETE);
        for(int z=-LONG-6;z<=14;z++){if(Math.floorMod(z,5)<3)s.set(0,0,z,Blocks.WHITE_CONCRETE);for(int x:new int[]{-5,-4,4,5})s.set(x,1,z,Blocks.SMOOTH_STONE_SLAB);}
        Block[] walls={Blocks.WHITE_TERRACOTTA,Blocks.BRICKS,Blocks.BIRCH_PLANKS,Blocks.LIGHT_GRAY_TERRACOTTA,Blocks.OAK_PLANKS},roofs={Blocks.SPRUCE_STAIRS,Blocks.DARK_OAK_STAIRS,Blocks.COBBLESTONE_STAIRS};
        var lit=new Stage.Paint(pane(0xF8D078,0x6A4A24),pane(0xF8D078,0x6A4A24),null,night?9:0);var dark=new Stage.Paint(pane(night?0x141C30:0x6A8AA8,0xD8D8D0));int n=0;
        for(int z0=6;z0-8>=-LONG;z0-=12)for(int side:new int[]{-1,1}){
            var wall=walls[n%walls.length];var roof=roofs[n%roofs.length];int a=8,c=14;n++;
            for(int y=1;y<=4;y++)for(int z=z0-8;z<=z0;z++)for(int x=a;x<=c;x++)if(x==a||x==c||z==z0||z==z0-8)s.set(x*side,y,z,wall);
            int door=z0-4;s.set(a*side,1,door,Blocks.SPRUCE_PLANKS).set(a*side,2,door,Blocks.SPRUCE_PLANKS).set((a-1)*side,1,door,Blocks.STONE_SLAB);for(int x=6;x<a-1;x++)s.set(x*side,0,door,Blocks.GRAVEL);
            for(int z:new int[]{z0-2,z0-6}){boolean on=night&&random.nextInt(5)>1;s.set(a*side,2,z,on?lit:dark).set(a*side,3,z,on?lit:dark);if(on)s.lamp((a-1)*side,2,z,9);}
            for(int i=0;i<=4;i++)for(int z=z0-9;z<=z0+1;z++){int x=a-1+i;var up=roof.defaultBlockState().setValue(StairBlock.FACING,side>0?Direction.EAST:Direction.WEST);if(x<=11)s.set(x*side,5+i,z,up);if(22-x>11)s.set((22-x)*side,5+i,z,up.setValue(StairBlock.FACING,side>0?Direction.WEST:Direction.EAST));}
            for(int i=0;i<4;i++)for(int x=a+i;x<=c-i;x++)for(int z:new int[]{z0,z0-8})s.set(x*side,5+i,z,wall);
        }
        for(int z=9;z>=-LONG-2;z-=12)for(int side:new int[]{-1,1})oak(s,6*side+(side>0?1:0),1,z-(side>0?0:1),random);
        for(int z=3;z>=-LONG;z-=16)for(int side:new int[]{-1,1}){int at=side>0?z:z-8;s.box(4*side,1,at,4*side,1,at,Blocks.STONE).box(4*side,2,at,4*side,4,at,Blocks.DARK_OAK_FENCE);if(night)s.set(4*side,5,at,Blocks.LANTERN);else s.set(4*side,5,at,Blocks.LANTERN).lamp(4*side,5,at,0);}
        return s;
    }
    /** An oak as wide as a street wants it. */
    static void oak(Stage s,int x,int y,int z,Random random){
        int high=4+random.nextInt(2);for(int i=0;i<high+2;i++)s.set(x,y+i,z,Blocks.OAK_LOG);
        for(int i=high-1;i<=high+3;i++)for(int a=-3;a<=3;a++)for(int b=-3;b<=3;b++){double d=a*a+b*b+(i-high-.6)*(i-high-.6)*1.5;if(d<8.6-random.nextDouble()*2.6&&s.at(x+a,y+i,z+b)==null)s.set(x+a,y+i,z+b,Blocks.OAK_LEAVES);}
    }
    static Object slab(Block b){return b.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.TOP);}
    static Object slabUnder(){return Blocks.SMOOTH_STONE_SLAB.defaultBlockState();}
    static Object hung(){return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true);}
}
