package io.github.knaitoe.theoldesthouse.client;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherReel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.780, the suit at the end of Tether's second line (docs/TETHER_0_4_780.md), drawn for its reader alone: a player's body, wide or
 * slim, in the skin of whoever wears it (one who died in the House, or the reader; TetherClient.suit), resolved through the game's own
 * skin manager and the default skin until it comes; the suit over the skin's outer layer, the hands bare; the helmet; and the name
 * tape on the chest with that player's name. The visor is clear glass while the suit comes in; once it is still at arm's length, the
 * visor shows the hallway (HallwayPainting).
 */
public final class TetherSuitRenderer {
    private TetherSuitRenderer(){}
    static final ResourceLocation SUIT=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/tether_suit.png");
    static final ResourceLocation HELMET=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/tether_helmet.png");
    private static PlayerModel<LivingEntity> wide,slim;
    private static PlayerModel<LivingEntity> model(boolean thin){
        if(wide==null){var set=Minecraft.getInstance().getEntityModels();wide=new PlayerModel<>(set.bakeLayer(ModelLayers.PLAYER),false);slim=new PlayerModel<>(set.bakeLayer(ModelLayers.PLAYER_SLIM),true);}
        return thin?slim:wide;
    }

    /** Called by the cast's renderer for a body in the suit's role, with the pose at the actor's feet. */
    public static void render(LiteraryActor a,float partial,PoseStack p,MultiBufferSource out,int light){
        var mc=Minecraft.getInstance();GameProfile wearer=TetherClient.suit();if(wearer==null&&mc.player!=null)wearer=mc.player.getGameProfile();if(wearer==null)return;
        float body=Mth.rotLerp(partial,a.yBodyRotO,a.yBodyRot),head=Mth.rotLerp(partial,a.yHeadRotO,a.getYHeadRot()),pitch=Mth.lerp(partial,a.xRotO,a.getXRot());
        p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-body));
        float lit=TetherReel.lit(mc.gameRenderer.getMainCamera().getPosition().distanceTo(a.getEyePosition(partial)));
        draw(p,out,light,wearer,head-body,pitch,a.tickCount+partial,TetherClient.reelTicks()>=TetherReel.STILL,lit);
        p.popPose();
    }
    /** The suit and its wearer, facing along the pose's own z, feet at its origin, as a living thing's renderer sets them; {@code lit}
     * from 0, black, to 1 (TetherReel.lit). */
    public static void draw(PoseStack p,MultiBufferSource out,int light,GameProfile wearer,float headYaw,float pitch,float age,boolean painted,float lit){
        int g=Math.round(255*Mth.clamp(lit,0,1)),color=0xFF000000|g<<16|g<<8|g;
        PlayerSkin skin=Minecraft.getInstance().getSkinManager().getInsecureSkin(wearer);var m=model(skin.model()==PlayerSkin.Model.SLIM);
        p.pushPose();p.scale(-1,-1,1);p.scale(.9375F,.9375F,.9375F);p.translate(0,-1.501,0);
        pose(m,headYaw,pitch,age);
        // The skin beneath, but its own outer layer, which the suit is drawn on.
        layers(m,true,false);m.renderToBuffer(p,out.getBuffer(RenderType.entityTranslucent(skin.texture())),light,OverlayTexture.NO_OVERLAY,color);
        layers(m,false,true);m.renderToBuffer(p,out.getBuffer(RenderType.entityTranslucent(SUIT)),light,OverlayTexture.NO_OVERLAY,color);
        layers(m,true,true);
        helmet(m,p,out,light,painted,color);
        tape(m,p,out,light,wearer.getName(),g);
        p.popPose();
    }
    /** Hanging on the line: arms a little out and up, legs loose, a slow sway, the head following the reader. */
    private static void pose(PlayerModel<LivingEntity> m,float headYaw,float pitch,float age){
        float sway=Mth.sin(age*.05F)*.05F;m.young=false;m.crouching=false;m.riding=false;
        m.head.xRot=pitch*Mth.DEG_TO_RAD;m.head.yRot=headYaw*Mth.DEG_TO_RAD;m.head.zRot=0;
        m.body.xRot=m.body.yRot=0;m.body.zRot=sway*.3F;
        m.rightArm.xRot=-.25F+sway;m.rightArm.yRot=0;m.rightArm.zRot=.32F;
        m.leftArm.xRot=-.2F-sway;m.leftArm.yRot=0;m.leftArm.zRot=-.3F;
        m.rightLeg.xRot=.12F-sway;m.rightLeg.yRot=0;m.rightLeg.zRot=.06F;
        m.leftLeg.xRot=-.08F+sway;m.leftLeg.yRot=0;m.leftLeg.zRot=-.07F;
        m.hat.copyFrom(m.head);m.jacket.copyFrom(m.body);m.rightSleeve.copyFrom(m.rightArm);m.leftSleeve.copyFrom(m.leftArm);m.rightPants.copyFrom(m.rightLeg);m.leftPants.copyFrom(m.leftLeg);
    }
    private static void layers(PlayerModel<LivingEntity> m,boolean inner,boolean outer){
        m.head.visible=m.body.visible=m.rightArm.visible=m.leftArm.visible=m.rightLeg.visible=m.leftLeg.visible=inner;
        m.jacket.visible=m.rightSleeve.visible=m.leftSleeve.visible=m.rightPants.visible=m.leftPants.visible=outer;
        m.hat.visible=false;
    }

    /** In the head's own space, in its pixels: the helmet a box round the head, its visor in front. */
    private static final float H0=-5,H1=5,TOP=-9.2F,NECK=.8F;
    /** The visor's glass, where the helmet's front leaves it clear (tools/draw_tether_art.py, helmet). */
    private static final float GLASS_LEFT=3.125F,GLASS_RIGHT=-3.125F,GLASS_TOP=-7.325F,GLASS_BOTTOM=-2.325F,GLASS_Z=-4.5F;
    private static void helmet(PlayerModel<LivingEntity> m,PoseStack p,MultiBufferSource out,int light,boolean painted,int color){
        p.pushPose();m.head.translateAndRotate(p);p.scale(1/16F,1/16F,1/16F);var pose=p.last();
        var c=out.getBuffer(RenderType.entityTranslucent(HELMET));
        // The shell: top, back and sides (the image's top left).
        face(c,pose,new float[]{H0,TOP,H1, H1,TOP,H1, H1,TOP,H0, H0,TOP,H0},0,0,.5F,.5F,0,-1,0,light,color);
        face(c,pose,new float[]{H0,TOP,H1, H1,TOP,H1, H1,NECK,H1, H0,NECK,H1},0,0,.5F,.5F,0,0,1,light,color);
        face(c,pose,new float[]{H1,TOP,H1, H1,TOP,H0, H1,NECK,H0, H1,NECK,H1},0,0,.5F,.5F,1,0,0,light,color);
        face(c,pose,new float[]{H0,TOP,H0, H0,TOP,H1, H0,NECK,H1, H0,NECK,H0},0,0,.5F,.5F,-1,0,0,light,color);
        // The front, its visor's rim round the glass (the image's top right), its left as seen on the head's left.
        face(c,pose,new float[]{H1,TOP,H0, H0,TOP,H0, H0,NECK,H0, H1,NECK,H0},.5F,0,1,.5F,0,0,-1,light,color);
        if(!painted)face(c,pose,new float[]{GLASS_LEFT,GLASS_TOP,GLASS_Z, GLASS_RIGHT,GLASS_TOP,GLASS_Z, GLASS_RIGHT,GLASS_BOTTOM,GLASS_Z, GLASS_LEFT,GLASS_BOTTOM,GLASS_Z},0,.5F,.5F,1,0,0,-1,light,color);
        else HallwayPainting.paint(pose,out,new Vec3(GLASS_LEFT,GLASS_BOTTOM,GLASS_Z),new Vec3(GLASS_RIGHT-GLASS_LEFT,0,0),new Vec3(0,GLASS_TOP-GLASS_BOTTOM,0),new Vec3(0,0,-1),.01F);
        p.popPose();
    }
    /** A face from its four corners (top left, top right, bottom right, bottom left as seen) and its part of the image. */
    private static void face(VertexConsumer c,PoseStack.Pose pose,float[] k,float u0,float v0,float u1,float v1,float nx,float ny,float nz,int light,int color){
        float[][] uv={{u0,v0},{u1,v0},{u1,v1},{u0,v1}};
        for(int i=0;i<4;i++)c.addVertex(pose,k[i*3],k[i*3+1],k[i*3+2]).setColor(color).setUv(uv[i][0],uv[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,nx,ny,nz);
    }
    /** The name tape on the chest (the suit's image, 21..27 by 37..39): the wearer's name, small enough to fit. */
    private static void tape(PlayerModel<LivingEntity> m,PoseStack p,MultiBufferSource out,int light,String name,int g){
        if(name==null||name.isEmpty())return;var font=Minecraft.getInstance().font;int width=Math.max(1,font.width(name));
        p.pushPose();m.body.translateAndRotate(p);p.translate(0,2/16F,-2.32/16F);
        float s=Math.min(1.5F/16/9,5.4F/16/width);p.scale(s,s,-s);
        font.drawInBatch(name,-width/2F,-4,(0x3a*g/255)<<16|(0x3e*g/255)<<8|0x44*g/255,false,p.last().pose(),out,Font.DisplayMode.POLYGON_OFFSET,0,light);
        p.popPose();
    }
}
