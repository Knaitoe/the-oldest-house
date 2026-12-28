package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.780, the hallway painted on a flat face (docs/TETHER_0_4_780.md): what the House's doorway shows from outside it
 * (HouseSightlineRenderer), drawn into any rectangle. The walls, floor and ceiling run in to the far end, in the hallway's own
 * textures and shades, with the red runner down the middle and the lamps along it. Used on the visor of the suit at the end of
 * Tether's second line, from the moment it is still at arm's length. Since 0.4.850 the runner is the one that lies there, woven, and a
 * third of the floor wide as it is there.
 */
public final class HallwayPainting {
    private HallwayPainting(){}
    /** The far end, as a share of the face's width and height. */
    static final float FAR_X0=.39F,FAR_X1=.61F,FAR_Y0=.44F,FAR_Y1=.56F;
    /** A piece of the runner bound on both of its sides, in the picture its sixteen kinds of piece share: from here to here, both ways. */
    static final float PIECE_0=.5F,PIECE_1=.75F;
    /** How many threads the runner is wide, and which row of them is the plainest. */
    private static final int THREADS=16;
    private static final float PLAIN_ROW=4.5F/THREADS;

    /**
     * Paints the hallway on a rectangle: {@code origin} is its lower left corner as it is seen, {@code right} and {@code up} its edges,
     * and {@code toward} the way it faces (a unit vector toward whoever sees it), each layer drawn {@code step} nearer them than the last.
     */
    public static void paint(PoseStack.Pose pose,MultiBufferSource buffers,Vec3 origin,Vec3 right,Vec3 up,Vec3 toward,float step){
        paint(pose,buffers,origin,right,up,toward,step,Blocks.WHITE_TERRACOTTA.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_SLAB.defaultBlockState(),true,sprite(Blocks.LANTERN.defaultBlockState()));
    }
    /**
     * 0.4.783: the same, in a hall's own materials: its walls, floor and ceiling, the hall's runner down the middle or none, and its
     * lamps (a sprite, since a lamp's block may not show its glass as its particle).
     */
    public static void paint(PoseStack.Pose pose,MultiBufferSource buffers,Vec3 origin,Vec3 right,Vec3 up,Vec3 toward,float step,BlockState walls,BlockState floors,BlockState ceilings,boolean runner,TextureAtlasSprite lamp){
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        var wall=sprite(walls);var floor=sprite(floors);var ceiling=sprite(ceilings);
        var dark=sprite(Blocks.BLACK_CONCRETE.defaultBlockState());
        var face=new Face(pose,out,origin,right,up,toward,step);
        face.quad(0,0,1,1,0,dark,.20F);
        face.shape(new float[]{0,0,0,1,FAR_X0,FAR_Y1,FAR_X0,FAR_Y0},1,wall,.56F);
        face.shape(new float[]{1,1,1,0,FAR_X1,FAR_Y0,FAR_X1,FAR_Y1},1,wall,.52F);
        face.shape(new float[]{0,0,1,0,FAR_X1,FAR_Y0,FAR_X0,FAR_Y0},2,floor,.48F);
        face.shape(new float[]{1,1,0,1,FAR_X0,FAR_Y1,FAR_X1,FAR_Y1},2,ceiling,.37F);
        face.quad(FAR_X0,FAR_Y0,FAR_X1,FAR_Y1,3,wall,.18F);
        if(runner){
            // Each thread by itself: a face this small has room for the lines that run along the runner and not for its pattern.
            var weave=runner();float far=FAR_X1-FAR_X0,v=weave.getV(PIECE_0+(PIECE_1-PIECE_0)*PLAIN_ROW);
            for(int i=0;i<THREADS;i++){
                float a=(1+(float)i/THREADS)/3,b=(1+(i+1F)/THREADS)/3,u=weave.getU(PIECE_0+(PIECE_1-PIECE_0)*(i+.5F)/THREADS);
                face.corners(new float[]{a,.005F,b,.005F,FAR_X0+far*b,FAR_Y0+.003F,FAR_X0+far*a,FAR_Y0+.003F},4,new float[][]{{u,v},{u,v},{u,v},{u,v}},.62F);
            }
        }
        // The lamps along the ceiling, smaller as they go.
        for(int i=0;i<4;i++){
            float t=.28F+i*.17F,cy=.825F+(.53F-.825F)*t,size=.095F*(1-t)+.018F;
            face.quad(.5F-size,cy-size*.5F,.5F+size,cy+size*.5F,5,lamp,1);
        }
    }
    /** The picture of the runner that lies along the hallway. */
    static TextureAtlasSprite runner(){return sprite(io.github.knaitoe.theoldesthouse.house.HouseRugs.goingOn());}
    static TextureAtlasSprite sprite(BlockState state){return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(state).getParticleIcon();}

    private record Face(PoseStack.Pose pose,VertexConsumer out,Vec3 origin,Vec3 right,Vec3 up,Vec3 toward,float step){
        void quad(float u0,float v0,float u1,float v1,int layer,TextureAtlasSprite s,float shade){shape(new float[]{u0,v0,u1,v0,u1,v1,u0,v1},layer,s,shade,true);}
        void shape(float[] c,int layer,TextureAtlasSprite s,float shade){shape(c,layer,s,shade,false);}
        /** Four corners, as the House's doorway draws them: a trapezoid's from its outer edge in, or a rectangle's round from its lower left. */
        void shape(float[] c,int layer,TextureAtlasSprite s,float shade,boolean square){
            float[][] uv=square?new float[][]{{s.getU0(),s.getV1()},{s.getU1(),s.getV1()},{s.getU1(),s.getV0()},{s.getU0(),s.getV0()}}
                :new float[][]{{s.getU0(),s.getV1()},{s.getU0(),s.getV0()},{s.getU1(),s.getV0()},{s.getU1(),s.getV1()}};
            corners(c,layer,uv,shade);
        }
        void corners(float[] c,int layer,float[][] uv,float shade){
            int k=Math.round(255*shade);var lift=toward.scale(step*layer);
            for(int i=0;i<4;i++){
                var at=origin.add(right.scale(c[i*2])).add(up.scale(c[i*2+1])).add(lift);
                out.addVertex(pose,(float)at.x,(float)at.y,(float)at.z).setColor(k,k,k,255).setUv(uv[i][0],uv[i][1])
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose,(float)toward.x,(float)toward.y,(float)toward.z);
            }
        }
    }
}
