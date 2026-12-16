package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.client.*;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The same saved actors in direct sight, the owner's live CCTV, and the blood-fuelled mirror. */
public final class UncannyActorRenderer extends MobRenderer<LiteraryActor,UncannyActorRenderer.Model> {
    public static final ModelLayerLocation WIDE=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("the_oldest_house","uncanny_human"),"main");
    public static final ModelLayerLocation SLIM=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("the_oldest_house","uncanny_human_slim"),"main");
    public static final ModelLayerLocation BENT=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("the_oldest_house","uncanny_bent_body"),"main");
    public static LayerDefinition layer(boolean slim){
        return layer(slim,false);
    }
    public static LayerDefinition bentLayer(){return layer(false,true);}
    private static LayerDefinition layer(boolean slim,boolean bent){
        var mesh=PlayerModel.createMesh(CubeDeformation.NONE,slim);
        mesh.getRoot().addOrReplaceChild("bent_neck",CubeListBuilder.create().texOffs(0,32).addBox(-1,-2,-1,2,4,2),PartPose.offsetAndRotation(1.1F,8.3F,-2.2F,0,0,-.75F));
        // 0.4.171: the bent neck's upper half, above the kink (same pale net as the lower half).
        if(bent)mesh.getRoot().addOrReplaceChild("bent_neck_upper",CubeListBuilder.create().texOffs(0,32).addBox(-1,-2,-1,2,4,2),PartPose.ZERO);
        if(bent)for(boolean left:new boolean[]{false,true}){var leg=mesh.getRoot().addOrReplaceChild(left?"left_leg":"right_leg",SegmentedSkin.limb(left?16:0,left?48:16,0,-2,0,-2,4,6,4,left,false),PartPose.offset(left?1.9F:-1.9F,12,0));leg.addOrReplaceChild("bent_knee",SegmentedSkin.limb(left?16:0,left?48:16,6,-2,0,-2,4,6,4,left,false),PartPose.offset(0,6,0));}
        return LayerDefinition.create(mesh,64,64);
    }
    private static final java.util.WeakHashMap<LiteraryActor,Integer> proofRenders=new java.util.WeakHashMap<>();
    public static boolean proofDrawn(LiteraryActor a){return a!=null&&a.tickCount-proofRenders.getOrDefault(a,-1000)<=3;}
    private final Model wide,slim,bent;
    public UncannyActorRenderer(EntityRendererProvider.Context c){
        super(c,new Model(c.bakeLayer(WIDE),false),.25F);wide=model;slim=new Model(c.bakeLayer(SLIM),true);bent=new Model(c.bakeLayer(BENT),false);
        addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this,c.getItemInHandRenderer()));
        addLayer(new Overlay());
    }
    /** 0.4.201: the split-feed bedroom's figure and parents wear the reader's own House body (owner: "it can use the player's
     *  house skin"; the parents use "the player's skin tone and hair texture"). */
    static boolean houseBody(LiteraryActor a){return a.role()==LiteraryActor.UNCANNY_MARIONETTE||a.role()==LiteraryActor.UNCANNY_PARENT;}
    static net.minecraft.client.resources.PlayerSkin houseSkin(){var p=Minecraft.getInstance().player;if(p==null)return null;var s=HouseBodyClient.skin(p.getUUID());return s!=null?s:p.getSkin();}
    static final ResourceLocation BLOOD=ResourceLocation.fromNamespaceAndPath("the_oldest_house","textures/entity/uncanny_parent_blood.png"),
            FACE=ResourceLocation.fromNamespaceAndPath("the_oldest_house","textures/entity/uncanny_marionette_face.png");
    /** Over the body: the parents' blood once they are dead; the wet, quivering face the hallway shows and the feed does not. */
    private final class Overlay extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,Model>{
        Overlay(){super(UncannyActorRenderer.this);}
        @Override public void render(PoseStack p,MultiBufferSource buffers,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            // The second waitress keeps her painted split face after the reveal.
            if(a.role()==LiteraryActor.UNCANNY_WAITRESS||a.role()==LiteraryActor.UNCANNY_FALSE_WAITRESS&&a.phase()==2){
                EnsembleFaces.draw(getParentModel().head,getTextureLocation(a),a,age,partial,p,buffers,light,
                        net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(a,0));
                return;
            }
            ResourceLocation texture=a.role()==LiteraryActor.UNCANNY_PARENT&&a.phase()==1?BLOOD:a.role()==LiteraryActor.UNCANNY_MARIONETTE&&!getParentModel().feed?FACE:null;
            if(texture==null)return;
            getParentModel().renderToBuffer(p,buffers.getBuffer(RenderType.entityTranslucent(texture)),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,-1);
        }
    }
    public static boolean visible(LiteraryActor a){
        var mc=Minecraft.getInstance();if(a.owner().isPresent()&&(mc.player==null||!a.owner().get().equals(mc.player.getUUID())))return false;
        if(a.role()==LiteraryActor.UNCANNY_WAITRESS||a.role()==LiteraryActor.UNCANNY_PEELER)return true;
        if(a.role()==LiteraryActor.UNCANNY_GIANT&&a.phase()==0)return false;
        if(UncannyClient.mirror()||UncannyClient.outline(a))return true;if(a.phase()==0)return false;
        if(a.role()!=LiteraryActor.UNCANNY_PROPPED)return true;
        var camera=UncannyCameras.recording()?UncannyCameras.camera():mc.gameRenderer.getMainCamera();var delta=a.getEyePosition().subtract(camera.getPosition());var look=camera.getLookVector();
        double denom=Math.hypot(delta.x,delta.z)*Math.hypot(look.x(),look.z());if(denom<.00001)return false;
        double angle=Math.acos(Mth.clamp((delta.x*look.x()+delta.z*look.z())/denom,-1,1));double half=Math.atan(Math.tan(Math.toRadians(UncannyClient.fov()*.5))*mc.getWindow().getWidth()/mc.getWindow().getHeight());
        return angle>=half*.52&&angle<=half*1.04;
    }
    @Override public void render(LiteraryActor a,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light){
        if(!visible(a)||UncannyCameras.maskDoll()&&a.getId()==UncannyClient.doll())return;
        var mc=Minecraft.getInstance();boolean feed=a.role()==LiteraryActor.UNCANNY_MARIONETTE&&UncannyCameras.recording()&&!UncannyClient.mirror();
        var body=houseBody(a)?houseSkin():null;
        model=body!=null&&body.model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM?slim:a.role()==LiteraryActor.UNCANNY_GIANT||a.role()==LiteraryActor.ROAD_WOMAN?bent:wide;
        if(a.role()==LiteraryActor.ROAD_WOMAN)model.road=DeerRoadPoses.progress(a,partial);
        model.feed=feed;
        if(a.role()==LiteraryActor.UNCANNY_FALSE_WAITRESS&&a.phase()<2){
            if(a.phase()==0&&!UncannyClient.mirror()&&!UncannyClient.outline(a))return;
            poses.pushPose();setupRotations(a,poses,a.tickCount+partial,yaw,partial,a.getScale());poses.scale(-1,-1,1);poses.translate(0,-1.501,0);
            model.pose(a.role(),a.phase(),false,a.tickCount+partial,0,0,0,0);
            RecentActorMotion.blend(a,a.tickCount+partial,model);
            model.renderToBuffer(poses,buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(a))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,UncannyClient.mirror()?0xb0ffffff:0x50ffffff);poses.popPose();return;
        }
        super.render(a,yaw,partial,poses,buffers,light);
        if(io.github.knaitoe.theoldesthouse.gametest.UncannySocketProof.enabled()&&!UncannyCameras.recording())proofRenders.put(a,a.tickCount);
        if(feed)UncannyCameras.dollDrawn(a);
    }
    @Override public ResourceLocation getTextureLocation(LiteraryActor a){
        if(houseBody(a)){var body=houseSkin();if(body!=null)return body.texture();}
        if(a.role()==LiteraryActor.ROAD_WOMAN)return UncannyTextures.skin(LiteraryActor.UNCANNY_GIANT,1);
        return UncannyTextures.skin(a.role()==LiteraryActor.UNCANNY_PARENT?LiteraryActor.UNCANNY_MARIONETTE:a.role(),a.phase());
    }
    @Override protected RenderType getRenderType(LiteraryActor a,boolean body,boolean translucent,boolean glowing){
        if(a.role()==LiteraryActor.UNCANNY_FALSE_WAITRESS&&a.phase()<2)return RenderType.entityTranslucent(getTextureLocation(a));
        return super.getRenderType(a,body,translucent,glowing);
    }
    @Override protected boolean shouldShowName(LiteraryActor a){return false;}
    @Override protected void setupRotations(LiteraryActor a,PoseStack p,float bob,float yaw,float partial,float scale){super.setupRotations(a,p,bob,yaw,partial,scale);if(a.role()==LiteraryActor.ROAD_WOMAN)DeerRoadPoses.body(a,p,DeerRoadPoses.progress(a,partial),scale);}
    @Override public boolean shouldRender(LiteraryActor a,net.minecraft.client.renderer.culling.Frustum f,double x,double y,double z){if(!visible(a))return false;return a.role()==LiteraryActor.UNCANNY_GIANT||a.role()==LiteraryActor.ROAD_WOMAN?a.shouldRender(x,y,z)&&f.isVisible(a.getBoundingBox().inflate(2,1,3)):super.shouldRender(a,f,x,y,z);}
    public static final class Model extends PlayerModel<LiteraryActor> {
        /** The giant's natural-proportion pose drawn smaller about her feet, to stoop under the tunnel's ceiling. */
        static final float SHRINK=.56F;
        /** 0.4.310: out on the county road, under no ceiling, she stands at her height. */
        public static final float ROAD=.68F;
        boolean feed;float road;public final ModelPart neck,neckUpper;
        public Model(ModelPart part,boolean slim){super(part,slim);neck=part.hasChild("bent_neck")?part.getChild("bent_neck"):null;neckUpper=part.hasChild("bent_neck_upper")?part.getChild("bent_neck_upper"):null;}
        private java.util.List<ModelPart> necks(){var out=new java.util.ArrayList<ModelPart>(2);if(neck!=null)out.add(neck);if(neckUpper!=null)out.add(neckUpper);return out;}
        @Override protected Iterable<ModelPart> bodyParts(){return neck==null?super.bodyParts():com.google.common.collect.Iterables.concat(super.bodyParts(),necks());}
        @Override public void setupAnim(LiteraryActor a,float walk,float amount,float age,float yaw,float pitch){boolean great=(a.role()==LiteraryActor.UNCANNY_GIANT||a.role()==LiteraryActor.ROAD_WOMAN&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.DeerRoad.STRIDE)&&a.gesture()==1;if(a.role()==LiteraryActor.UNCANNY_GIANT||a.role()==LiteraryActor.ROAD_WOMAN){var motion=HumanoidMotion.sample(a,age-a.tickCount);walk=motion.phase()/(great?6F:2.5F);amount=motion.amount();
            // 0.4.172 (owner: "ensure her head is tilted back, so her attention is towards the player"): her face is aimed at
            // whoever is looking at her, from where her head hangs at the end of the bent neck.
            var eye=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();var from=a.position().add(0,a.getBbHeight()*.93,0);
            double dx=eye.x-from.x,dy=eye.y-from.y,dz=eye.z-from.z;yaw=Mth.clamp(Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-dx,dz))-a.yBodyRot),-70,70);pitch=(float)Math.toDegrees(-Math.atan2(dy,Math.sqrt(dx*dx+dz*dz)));}pose(a.role(),a.phase(),feed,age,walk,amount,yaw,pitch,great);if(!feed&&a.role()!=LiteraryActor.UNCANNY_WAITRESS)RecentActorMotion.blend(a,age,this);if(a.role()==LiteraryActor.UNCANNY_VISITOR&&a.gesture()==1){rightArm.xRot=-1.4F+Mth.sin(age*1.9F)*.035F;rightArm.zRot=.08F;rightArm.z=1.6F;rightSleeve.copyFrom(rightArm);}}
        public void pose(int role,int phase,boolean feed,float age,float walk,float amount,float yaw,float pitch){
            pose(role,phase,feed,age,walk,amount,yaw,pitch,false);
        }
        public void pose(int role,int phase,boolean feed,float age,float walk,float amount,float yaw,float pitch,boolean great){
            for(var p:new ModelPart[]{head,hat,body,leftArm,rightArm,leftLeg,rightLeg}){p.getAllParts().forEach(ModelPart::resetPose);p.xScale=p.yScale=p.zScale=1;}
            for(var n:necks()){n.resetPose();n.xScale=n.yScale=n.zScale=1;n.visible=false;}
            young=false;attackTime=0;crouching=false;riding=false;
            head.yRot=yaw*Mth.DEG_TO_RAD;head.xRot=pitch*Mth.DEG_TO_RAD;
            float step=Mth.cos(walk*.6662F)*Math.min(.65F,amount*1.4F);leftLeg.xRot=-step;rightLeg.xRot=step;leftArm.xRot=step*.5F;rightArm.xRot=-step*.5F;
            if(role==LiteraryActor.UNCANNY_PROPPED){body.zRot=.08F;head.zRot=-.16F;leftArm.zRot=-.12F;rightArm.zRot=.12F;leftLeg.xRot=rightLeg.xRot=0;}
            if(role==LiteraryActor.UNCANNY_WAITRESS){head.xRot+=.025F;body.xRot=0;leftArm.xRot=step*.7F;rightArm.xRot=-step*.7F;}
            if(role==LiteraryActor.UNCANNY_FALSE_WAITRESS){leftArm.xRot=rightArm.xRot=phase>=3?-1.1F:-.15F;head.zRot=.025F*Mth.sin(age*.04F);}
            if(role==LiteraryActor.UNCANNY_GIANT||role==LiteraryActor.ROAD_WOMAN){boolean roadside=role==LiteraryActor.ROAD_WOMAN;
                // 0.4.171 (owner: "the bend should be more subtle ... like the classic bent-neck woman ... like bending
                // through a doorway"): she is only a little too tall for the tunnel, so she ducks the way a tall person ducks
                // under a doorframe. A slight lean from the hips, knees soft, long arms hanging, and the bend in her neck:
                // her head bowed and tipped to one side on top of her shoulders. Posed at natural proportions, then drawn at
                // SHRINK about her feet so her crown stays just under the three-block ceiling.
                float gait=(roadside?phase==io.github.knaitoe.theoldesthouse.labyrinth.DeerRoad.STRIDE:phase==2)?Mth.sin(walk)*Math.min(1,amount*2):0,bob=Mth.abs(gait)*(great?.3F:.18F);
                float lean=(roadside?.07F:.32F)+Mth.abs(gait)*.02F,length=12*.95F,hipY=12+bob,hipZ=.8F;
                body.xScale=.62F;body.yScale=.95F;body.zScale=1F;body.xRot=lean;body.zRot=gait*.03F;
                body.y=hipY-length*Mth.cos(lean);body.z=hipZ-length*Mth.sin(lean);
                leftLeg.x=1.3F;rightLeg.x=-1.3F;leftLeg.y=rightLeg.y=hipY;leftLeg.z=rightLeg.z=hipZ;
                leftLeg.xScale=rightLeg.xScale=.65F;leftLeg.zScale=rightLeg.zScale=.9F;
                leftLeg.xRot=-.12F+gait*(great?.6F:.35F);rightLeg.xRot=-.12F-gait*(great?.6F:.35F);
                if(leftLeg.hasChild("bent_knee")){leftLeg.getChild("bent_knee").xRot=.2F+Math.max(0,-gait)*.4F;rightLeg.getChild("bent_knee").xRot=.2F+Math.max(0,gait)*.4F;}
                float shoulder=2*.95F;leftArm.x=3.08F;rightArm.x=-3.08F;leftArm.y=rightArm.y=body.y+shoulder*Mth.cos(lean);leftArm.z=rightArm.z=body.z+shoulder*Mth.sin(lean);
                leftArm.xScale=rightArm.xScale=.6F;leftArm.yScale=rightArm.yScale=1.12F;leftArm.zScale=rightArm.zScale=.8F;
                leftArm.xRot=-.12F-gait*.25F;rightArm.xRot=-.12F+gait*.25F;leftArm.zRot=-.04F;rightArm.zRot=.04F;
                // A long pale neck rising out of the collar, then bent: straight up from her shoulders, a kink, and the upper half
                // bowed forward and tipped hard to one side, the small head (owner: "shorten the height of her head so you've
                // got more room to display her neck") hanging further along it, tilted back so her face is on the reader.
                float baseY=body.y+.8F*Mth.cos(lean),baseZ=body.z+.8F*Mth.sin(lean);
                float lowBow=.2F,lowTip=.1F,lowLength=3.4F,highBow=.55F,highTip=.8F+gait*.02F,highLength=3.2F;
                float lowX=Mth.cos(lowBow)*Mth.sin(lowTip),lowY=-Mth.cos(lowBow)*Mth.cos(lowTip),lowZ=-Mth.sin(lowBow);
                float highX=Mth.cos(highBow)*Mth.sin(highTip),highY=-Mth.cos(highBow)*Mth.cos(highTip),highZ=-Mth.sin(highBow);
                float kinkX=lowX*lowLength,kinkY=baseY+lowY*lowLength,kinkZ=baseZ+lowZ*lowLength;
                if(neck!=null){neck.visible=true;neck.x=lowX*lowLength/2;neck.y=baseY+lowY*lowLength/2;neck.z=baseZ+lowZ*lowLength/2;neck.xRot=lowBow;neck.yRot=0;neck.zRot=lowTip;neck.yScale=(lowLength+.3F)/4;}
                if(neckUpper!=null){neckUpper.visible=true;neckUpper.x=kinkX+highX*highLength/2;neckUpper.y=kinkY+highY*highLength/2;neckUpper.z=kinkZ+highZ*highLength/2;neckUpper.xRot=highBow;neckUpper.yRot=0;neckUpper.zRot=highTip;neckUpper.yScale=(highLength+.4F)/4;}
                head.xScale=.74F;head.yScale=.68F;head.zScale=.74F;
                head.x=kinkX+highX*highLength;head.y=kinkY+highY*highLength;head.z=kinkZ+highZ*highLength;
                // The tip to one side is the head's own, under the aim: turned and lifted toward the reader, then tipped, so her
                // eyes stay on them whichever way she turns (a model part applies Z last, so the aim is re-expressed in its order).
                var aim=new org.joml.Quaternionf().rotationYXZ(Mth.clamp(yaw,-70,70)*Mth.DEG_TO_RAD,Mth.clamp(pitch*Mth.DEG_TO_RAD-.12F,-.6F,.55F)+gait*.02F,.85F+gait*.02F).getEulerAnglesZYX(new org.joml.Vector3f());
                head.xRot=aim.x;head.yRot=aim.y;head.zRot=aim.z;
                var shrunk=new java.util.ArrayList<ModelPart>(java.util.List.of(head,body,leftArm,rightArm,leftLeg,rightLeg));shrunk.addAll(necks());
                if(roadside)DeerRoadPoses.limbs(this,phase,road);
                float shrink=roadside?ROAD:SHRINK;
                for(var part:shrunk){
                    part.x*=shrink;part.y=24-(24-part.y)*shrink;part.z*=shrink;part.xScale*=shrink;part.yScale*=shrink;part.zScale*=shrink;
                }
            }
            if(role==LiteraryActor.UNCANNY_MARIONETTE&&!feed){
                // 0.4.201, after the text: "his arms are jetted straight out from his shoulders and his head bobs like a
                // marionette on tangled string. His feet don't touch the carpet—they glide an inch above the clutter,
                // tiptoeing his jerking body". The string snags: every few ticks the head and shoulders are yanked to a new
                // angle and hang there; the legs dangle and swing, toes down, an inch clear of the floor.
                int beat=(int)(age/5);float r=((beat*73856093^beat*19349663)&1023)/1023F,r2=((beat*83492791^beat*2654435)&1023)/1023F;
                float snag=Mth.clamp((age%5)/1.5F,0,1);
                head.xRot=.18F+(r-.5F)*.7F*snag+Mth.sin(age*.9F)*.05F;head.zRot=(r2-.5F)*.75F*snag;head.yRot+=Mth.sin(age*.21F)*.18F;
                leftArm.zRot=-(float)Math.PI/2+(r2-.5F)*.12F;rightArm.zRot=(float)Math.PI/2+(r-.5F)*.12F;
                leftArm.xRot=(r-.5F)*.18F;rightArm.xRot=(r2-.5F)*.18F;
                body.zRot=(r-.5F)*.07F*snag;body.xRot=-.04F;
                leftLeg.xRot=Mth.sin(age*.37F)*.2F+.05F;rightLeg.xRot=-Mth.sin(age*.37F+.6F)*.2F+.05F;leftLeg.zRot=-.03F;rightLeg.zRot=.03F;
                for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y-=1.5F;
            }
            if(role==LiteraryActor.UNCANNY_PARENT){
                // Lying on their backs in bed (the native sleeping pose turns the body): arms at their sides.
                head.xRot=head.yRot=0;leftArm.xRot=rightArm.xRot=0;leftArm.zRot=-.05F;rightArm.zRot=.05F;leftLeg.xRot=rightLeg.xRot=0;
                if(phase==1){head.yRot=.5F;head.xRot=-.2F;rightArm.zRot=.6F;leftLeg.zRot=-.1F;}
            }
            if(role==LiteraryActor.UNCANNY_MARIONETTE&&feed){head.xRot=0;head.yRot=0;head.zRot=0;body.yRot=.04F*Mth.sin(age*.07F);
                // "dragging the baseball bat along the drywall": the bat arm hangs out and a little back, so the bat trails.
                rightArm.xRot=.35F+Mth.sin(age*.07F)*.04F;rightArm.zRot=.42F;}
            if(role==LiteraryActor.UNCANNY_PEELER){float breath=Mth.sin(age*(phase>=1?.17F:.09F));body.xRot=.27F+breath*(phase>=1?.045F:.015F);head.xRot=.24F+breath*.025F;if(phase<3){rightArm.xRot=phase>=1?-1.4F+Mth.sin(age*.21F)*.12F:-.8F-Mth.abs(Mth.sin(age*.27F));leftArm.xRot=-.65F;leftArm.zRot=phase>=1?Mth.sin(age*.71F)*.025F:0;}}
            if(role==LiteraryActor.UNCANNY_VISITOR){leftLeg.xRot=phase>0&&phase<4?0:-step*.35F;rightLeg.xRot=phase>0&&phase<4?0:step*.35F;leftArm.xRot=phase>0?0:step*.08F;rightArm.xRot=phase>=3?-1.4F:phase>0?0:-step*.06F;rightArm.zRot=phase>=3?.08F:0;rightArm.z=phase>=3?1.6F:0;head.xRot=phase>=2?.12F:-.08F;body.xRot=phase>0?0:.015F*Mth.sin(age*.04F);}
            hat.copyFrom(head);jacket.copyFrom(body);leftSleeve.copyFrom(leftArm);rightSleeve.copyFrom(rightArm);leftPants.copyFrom(leftLeg);rightPants.copyFrom(rightLeg);
            boolean house=role==LiteraryActor.UNCANNY_MARIONETTE||role==LiteraryActor.UNCANNY_PARENT;
            hat.visible=feed||house||role==LiteraryActor.UNCANNY_WAITRESS||role==LiteraryActor.UNCANNY_FALSE_WAITRESS;
            jacket.visible=leftSleeve.visible=rightSleeve.visible=leftPants.visible=rightPants.visible=feed||house;
        }
    }
}
