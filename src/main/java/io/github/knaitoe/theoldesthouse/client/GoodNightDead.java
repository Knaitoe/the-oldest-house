package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * December 8, A Good Night Out (the owner: "the individual npcs should have appropriately grotesque death renderings too"). Ruth and
 * the bartender, killed, are laid on the floor where they fell (lay, from the renderer's setupRotations), and drawn in their wounds:
 * Ruth on her back, opened from the collarbone down across the belly, the throat torn, a long gash down one thigh; the bartender face
 * down, his back clawed open in four furrows, the right arm torn off at the shoulder and lying a little way off, the stump raw. Each
 * lies in a pool of blood, the bartender's smeared out behind him. The bartender, still alive and crawling, is laid face down too.
 * Everything here is drawn from what every client already has (the gesture, synced), so all readers see the same.
 */
public final class GoodNightDead {
    private GoodNightDead(){}
    static final ResourceLocation RUTH=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/literary_goodnight_dead_ruth.png"),
        BARMAN=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/literary_goodnight_dead_barman.png"),
        SPLATTER=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/misc/blood_splatter.png");
    /** One of the splatter sheet's splashes: u, v and size, in its 256 pixels. */
    private static final int[][] SPLASHES={{0,0,52},{196,0,60},{0,92,48},{214,124,42},{30,206,50},{176,190,46},{148,56,46},{70,40,40}};
    /** In the laid model's own space (blocks), the floor: in front of the face for one face down, behind the back for one on it. */
    static final float FACE_DOWN_FLOOR=-.16F,ON_BACK_FLOOR=.14F;

    static boolean ours(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&GoodNightPeople.cast(a.phase());}
    /** Laid on the floor: the dead and the crawling. */
    static boolean laid(int phase,int gesture){return gesture==GoodNightPeople.FALLEN||gesture==GoodNightPeople.CRAWL;}
    static boolean faceDown(int phase,int gesture){return gesture==GoodNightPeople.CRAWL||phase!=GoodNightPeople.RUTH;}
    /** From setupRotations, once the body is turned to its yaw: laid along the floor, the head the way they face (face down) or away. */
    static void lay(LiteraryActor a,PoseStack p){if(ours(a))lay(p,a.phase(),a.gesture());}
    static void lay(PoseStack p,int phase,int gesture){
        if(!laid(phase,gesture))return;
        if(faceDown(phase,gesture)){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,-FACE_DOWN_FLOOR);}
        else{p.mulPose(Axis.XP.rotationDegrees(90));p.translate(0,-1,-ON_BACK_FLOOR);}
    }

    /** The wounds, the torn arm and the blood, over the posed model, in its own space. */
    static void draw(PoseStack pose,MultiBufferSource out,LiteraryRenderers.CastModel model,ResourceLocation skin,int phase,int light,int overlay){
        boolean ruth=phase==GoodNightPeople.RUTH;
        // The blood first, under them on the floor.
        if(ruth){
            float z=ON_BACK_FLOOR-.006F;
            sheet(pose,out,BorrascaNativeArt.POOL,0,0,1,1,.02F,.05F,.95F,.9F,z,light,0xFFFFFFFF);
            splash(pose,out,2,.35F,-.85F,.5F,z,light);splash(pose,out,5,-.55F,.75F,.4F,z,light);splash(pose,out,7,.6F,.9F,.3F,z,light);
        } else {
            float z=FACE_DOWN_FLOOR+.006F;
            sheet(pose,out,BorrascaNativeArt.POOL,0,0,1,1,-.3F,.25F,1.05F,.85F,z,light,0xFFFFFFFF);
            // Smeared out behind him, where he dragged himself before he was caught.
            splash(pose,out,1,.05F,1.65F,.5F,z,light);splash(pose,out,4,-.1F,2.35F,.42F,z,light);splash(pose,out,6,.12F,3.0F,.36F,z,light);
            splash(pose,out,3,-.95F,.05F,.38F,z,light);
        }
        // The wounds on the body, drawn over the skin.
        model.renderToBuffer(pose,out.getBuffer(RenderType.entityCutoutNoCull(ruth?RUTH:BARMAN)),light,overlay,-1);
        if(ruth)return;
        // His right arm, torn off at the shoulder, flat on the floor a little out from him, the torn end toward him.
        ModelPart arm=model.rightArm;var was=arm.storePose();boolean shown=arm.visible;
        arm.visible=true;arm.x=-15;arm.y=4.5F;arm.z=FACE_DOWN_FLOOR*16+2.05F;arm.xRot=0;arm.yRot=0;arm.zRot=1.95F;
        arm.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(skin)),light,overlay);
        arm.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(BARMAN)),light,overlay);
        arm.loadPose(was);arm.visible=shown;
        // And the stump: a raw patch at the shoulder where it was.
        sheet(pose,out,SPLATTER,196/256F,0,256/256F,60/256F,-.52F,.05F,.2F,.2F,FACE_DOWN_FLOOR+.012F,light,0xFFFFFFFF);
    }
    private static void splash(PoseStack pose,MultiBufferSource out,int which,float cx,float cy,float half,float z,int light){
        var s=SPLASHES[which];sheet(pose,out,SPLATTER,s[0]/256F,s[1]/256F,(s[0]+s[2])/256F,(s[1]+s[2])/256F,cx,cy,half,half,z,light,0xFFFFFFFF);
    }
    /** A flat sheet in the model's x-y plane at depth z: on the floor, for a body laid as lay lays it. */
    private static void sheet(PoseStack pose,MultiBufferSource out,ResourceLocation tex,float u0,float v0,float u1,float v1,float cx,float cy,float hw,float hh,float z,int light,int color){
        var v=out.getBuffer(RenderType.entityTranslucent(tex));var m=pose.last();
        float[][] q={{cx-hw,cy-hh,u0,v0},{cx+hw,cy-hh,u1,v0},{cx+hw,cy+hh,u1,v1},{cx-hw,cy+hh,u0,v1}};
        for(var c:q)v.addVertex(m,c[0],c[1],z).setColor(color).setUv(c[2],c[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m,0,0,1);
    }

    /** The layer on the cast's renderer. */
    public static final class Layer extends RenderLayer<LiteraryActor,LiteraryRenderers.CastModel>{
        public Layer(RenderLayerParent<LiteraryActor,LiteraryRenderers.CastModel> parent){super(parent);}
        @Override public void render(PoseStack pose,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(!ours(a)||a.gesture()!=GoodNightPeople.FALLEN||a.isInvisible())return;
            draw(pose,out,getParentModel(),getTextureLocation(a),a.phase(),light,LivingEntityRenderer.getOverlayCoords(a,0));
        }
    }
}
