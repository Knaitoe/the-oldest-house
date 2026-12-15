package io.github.knaitoe.theoldesthouse.client;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
/** Shared beat, individual gestures, connected elbows/knees/wrists and contemporary club clothes. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class NightclubRenderers {
    public static final ModelLayerLocation CAST=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"nightclub_cast"),"main");
    public static final ModelLayerLocation MALE=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"nightclub_cast_male"),"main");
    public static final ModelLayerLocation MALE_DESPAIR=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"nightclub_cast_male_despair"),"main");
    public static final int LOOKS=9;
    private static final String[] SKINS={"dancer_male","dancer_female","dancer_vest","dancer_copper","dancer_mustard","dancer_silver","dancer_brick","dancer_braids","dj"};
    public static ResourceLocation skin(int look){return skin(look,false);}
    public static ResourceLocation skin(int look,boolean despair){return skin(look,despair?2:0);}
    /** 0.4.240: three faces, dancing (0), unsure when the music has gone (1) and dismayed (2). */
    public static ResourceLocation skin(int look,int face){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/nightclub_"+SKINS[Math.floorMod(look,SKINS.length)]+(face>=2?"_despair":face==1?"_unsure":"")+".png");}
    /** Which face a dancer wears at this much dismay. */
    public static int face(float despair){return despair>=.6F?2:despair>=.2F?1:0;}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(CAST,CastModel::layer);e.registerLayerDefinition(MALE,()->CastModel.layer(128,64));e.registerLayerDefinition(MALE_DESPAIR,()->CastModel.layer(128,64));}
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(NightclubRegistry.ACTOR.get(),Renderer::new);}
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(NightclubRegistry.BLOCK.get(),net.minecraft.client.renderer.RenderType.cutoutMipped());
        net.minecraft.client.renderer.item.ItemProperties.register(NightclubRegistry.GLASS.get(),ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"empty"),(stack,level,entity,seed)->NightclubGlassItem.empty(stack)?1:0);
    });}
    public static final class CastModel extends HumanoidModel<NightclubActor>{
        private final ModelPart leftElbow,rightElbow,leftKnee,rightKnee,leftWrist,rightWrist,skirt,headphones;
        public CastModel(ModelPart r){super(r);leftElbow=leftArm.getChild("elbow");rightElbow=rightArm.getChild("elbow");leftKnee=leftLeg.getChild("knee");rightKnee=rightLeg.getChild("knee");leftWrist=leftElbow.getChild("wrist");rightWrist=rightElbow.getChild("wrist");skirt=body.getChild("skirt");headphones=head.getChild("headphones");}
        public static LayerDefinition layer(){return layer(128,64);}
        public static LayerDefinition layer(int textureWidth,int textureHeight){
            var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var r=mesh.getRoot();
            for(String side:new String[]{"left","right"}){
                boolean left=side.equals("left");float x=left?-1:-3;
                var arm=r.addOrReplaceChild(side+"_arm",SegmentedSkin.limb(40,16,0,x,-2,-2,4,7,4,left,true),PartPose.offset(left?5:-5,2,0));
                var elbow=arm.addOrReplaceChild("elbow",SegmentedSkin.limb(40,16,7,x,0,-2,4,4,4,left,true),PartPose.offset(0,5,0));
                elbow.addOrReplaceChild("wrist",SegmentedSkin.limb(40,16,11,x,0,-2,4,1,4,left,true),PartPose.offset(0,4,0));
                var leg=r.addOrReplaceChild(side+"_leg",SegmentedSkin.limb(0,16,0,-2,0,-2,4,6,4,left,false),PartPose.offset(left?1.9F:-1.9F,12,0));
                leg.addOrReplaceChild("knee",SegmentedSkin.limb(0,16,6,-2,0,-2,4,6,4,left,false),PartPose.offset(0,6,0));
            }
            r.getChild("body").addOrReplaceChild("skirt",CubeListBuilder.create().texOffs(64,41).addBox(-4.5F,10,-2.5F,9,6,5),PartPose.ZERO);
            r.getChild("head").addOrReplaceChild("headphones",CubeListBuilder.create().texOffs(96,0).addBox(-5,-5,-1.5F,1,3,3).addBox(4,-5,-1.5F,1,3,3).addBox(-4.5F,-8.5F,-.5F,9,1,1),PartPose.ZERO);
            return LayerDefinition.create(mesh,textureWidth,textureHeight);
        }
        public void preview(int slot,float time){preview(slot,time,0);}
        public void preview(int slot,float time,float despair){for(var part:new ModelPart[]{head,hat,body,leftArm,rightArm,leftLeg,rightLeg})part.getAllParts().forEach(ModelPart::resetPose);young=false;crouching=false;riding=false;pose(slot,time,1-Math.min(1,despair*1.4F));morph(despair,time);}
        private void morph(float despair,float time){
            if(despair<=0&&body.xRot==0)return;
            // Keep the remaining dance bob in all three pivots as the music fades.
            float lean=net.minecraft.util.Mth.lerp(despair,body.xRot,.5F);
            body.xRot=lean;body.y+=12*(1-(float)Math.cos(lean));body.z-=12*(float)Math.sin(lean);
            head.y=body.y;head.z=body.z;head.yScale=1+.10F*despair;head.xScale=1-.035F*despair;
            head.xRot=net.minecraft.util.Mth.lerp(despair,head.xRot,.58F);
            head.zRot=net.minecraft.util.Mth.lerp(despair,head.zRot,(float)Math.sin(time*.09F)*.1F);
            for(var arm:new ModelPart[]{leftArm,rightArm}){arm.y=body.y+2*(float)Math.cos(lean);arm.z=body.z+2*(float)Math.sin(lean);arm.xRot=net.minecraft.util.Mth.lerp(despair,arm.xRot,.08F);}
            leftArm.zRot=net.minecraft.util.Mth.lerp(despair,leftArm.zRot,-.04F);rightArm.zRot=net.minecraft.util.Mth.lerp(despair,rightArm.zRot,.04F);
            leftElbow.xRot=net.minecraft.util.Mth.lerp(despair,leftElbow.xRot,-.08F);rightElbow.xRot=net.minecraft.util.Mth.lerp(despair,rightElbow.xRot,-.08F);
            leftWrist.xRot=net.minecraft.util.Mth.lerp(despair,leftWrist.xRot,.23F);
            rightWrist.xRot=net.minecraft.util.Mth.lerp(despair,rightWrist.xRot,.23F);hat.copyFrom(head);
        }
        /** The dance; {@code amp} is how much of it is left (0.4.240: it runs down as the dancer loses the music). */
        private void pose(int slot,float time,float amp){
            int look=NightclubActor.look(slot);skirt.visible=look==1||look==7;head.visible=true;hat.visible=false;headphones.visible=look==8;
            float beat=(float)Math.sin(time*Math.PI/5)*amp,sway=(float)Math.sin(time*Math.PI/20+slot*1.73)*amp;
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y-=Math.abs(beat)*.45F;
            head.xRot+=beat*.075F;
            if(slot==Nightclub.DANCERS){
                body.xRot=.13F;head.xRot+=.14F;leftArm.xRot=-.75F;rightArm.xRot=-.88F;leftElbow.xRot=-.55F;rightElbow.xRot=-.65F;
                leftWrist.xRot=(float)Math.sin(time*.18F)*.17F*amp;rightWrist.yRot=(float)Math.sin(time*.14F)*.22F*amp;
            }else{
                body.yRot=sway*.08F;body.zRot=sway*.075F;leftLeg.xRot=beat*.18F;rightLeg.xRot=-beat*.18F;
                leftKnee.xRot=Math.max(0,-beat)*.4F;rightKnee.xRot=Math.max(0,beat)*.4F;leftLeg.zRot=sway*.035F;rightLeg.zRot=sway*.035F;
                switch(slot%3){
                    case 0->{leftArm.xRot=-.35F+beat*.22F;rightArm.xRot=-.35F-beat*.22F;leftElbow.xRot=-.8F;rightElbow.xRot=-.9F;leftArm.zRot=-.15F;rightArm.zRot=.15F;}
                    case 1->{leftArm.xRot=-2.45F+sway*.16F;rightArm.xRot=-2.4F-sway*.16F;leftArm.zRot=-.32F;rightArm.zRot=.32F;leftElbow.xRot=-.35F-beat*.18F;rightElbow.xRot=-.35F+beat*.18F;}
                    default->{leftArm.xRot=-.7F;rightArm.xRot=-1.25F;leftArm.zRot=-.28F;rightArm.zRot=.3F;leftElbow.xRot=-.75F-sway*.2F;rightElbow.xRot=-.45F+sway*.2F;}
                }
                leftWrist.zRot=sway*.12F;rightWrist.zRot=-sway*.12F;skirt.xRot=sway*.035F;
            }hat.copyFrom(head);
        }
        @Override public void setupAnim(NightclubActor a,float walk,float amount,float age,float yaw,float pitch){
            for(var part:new ModelPart[]{head,hat,body,leftArm,rightArm,leftLeg,rightLeg})part.getAllParts().forEach(ModelPart::resetPose);young=false;crouching=false;riding=false;
            head.yRot=yaw*(float)Math.PI/180;head.xRot=pitch*(float)Math.PI/180;
            float time=(a.level().getGameTime()%24000)+(age-a.tickCount),despair=a.despair(age-a.tickCount);pose(a.slot(),time,1-Math.min(1,despair*1.4F));morph(despair,time);
            // 0.4.240: partway, before the dismay settles, the head goes to the booth at the back, where the music came from.
            if(!a.dj()&&despair>0){float toward=net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(180-a.yBodyRot)*(float)Math.PI/180,-1.1F,1.1F);
                head.yRot+=toward*(float)Math.sin(Math.PI*net.minecraft.util.Mth.clamp((despair-.08F)/.72F,0,1));hat.copyFrom(head);}
        }
    }
    private static final class Renderer extends MobRenderer<NightclubActor,CastModel>{
        private final CastModel male,maleDespair,female;
        Renderer(EntityRendererProvider.Context c){super(c,new CastModel(c.bakeLayer(MALE)),.2F);male=model;maleDespair=new CastModel(c.bakeLayer(MALE_DESPAIR));female=new CastModel(c.bakeLayer(CAST));}
        @Override public void render(NightclubActor a,float yaw,float partial,PoseStack p,MultiBufferSource out,int light){model=a.look()==0?(face(a.despair(partial))==2?maleDespair:male):female;super.render(a,yaw,partial,p,out,light);}
        @Override public ResourceLocation getTextureLocation(NightclubActor a){return skin(a.look(),face(a.despair(1)));}
        @Override protected boolean shouldShowName(NightclubActor a){return false;}
    }
}
