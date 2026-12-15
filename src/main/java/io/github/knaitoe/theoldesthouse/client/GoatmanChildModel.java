package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.util.Mth;

public final class GoatmanChildModel extends HumanoidModel<GoatmanChild> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"goatman_child"),"main");
    public final ModelPart leftElbow,rightElbow,leftKnee,rightKnee;
    public GoatmanChildModel(ModelPart root){super(root);leftElbow=leftArm.getChild("elbow");rightElbow=rightArm.getChild("elbow");leftKnee=leftLeg.getChild("knee");rightKnee=rightLeg.getChild("knee");}
    public static LayerDefinition layer(){
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();
        for(boolean left:new boolean[]{false,true}){
            int u=left?32:40,v=left?48:16;float x=left?-1:-3;
            var arm=root.addOrReplaceChild(left?"left_arm":"right_arm",SegmentedSkin.limb(u,v,0,x,-2,-2,4,6,4,false,true),PartPose.offset(left?5:-5,2,0));
            arm.addOrReplaceChild("elbow",SegmentedSkin.limb(u,v,6,x,0,-2,4,6,4,false,true),PartPose.offset(0,4,0));
            u=left?16:0;
            var leg=root.addOrReplaceChild(left?"left_leg":"right_leg",SegmentedSkin.limb(u,v,0,-2,0,-2,4,6,4,false,false),PartPose.offset(left?1.9F:-1.9F,12,0));
            leg.addOrReplaceChild("knee",SegmentedSkin.limb(u,v,6,-2,0,-2,4,6,4,false,false),PartPose.offset(0,6,0));
        }
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public void setupAnim(GoatmanChild e,float walk,float amount,float age,float yaw,float pitch){
        HumanoidMotion.reset(this);
        if(e.isSleeping()||e.hasPose(net.minecraft.world.entity.Pose.SLEEPING)){sleepPose(e.sleepPose(),age);return;}
        if(e.enteringWindow()){windowPose(e.windowEntry(age-e.tickCount));return;}
        if(e.crawling()){crawlPose(e.walk(age-e.tickCount)*.78F,Math.min(1,Math.abs(e.speed())/.48F));return;}
        if(e.scurrying()){scurryPose(e.walk(age-e.tickCount)*.5F,Math.min(1,Math.abs(e.speed())/.8F));return;}
        boolean still=e.tell(GoatmanVignette.STILL)&&!e.stalkingAppearance();
        float speed=Math.abs(e.speed())/8,phase=e.walk(age-e.tickCount)*.78F;
        super.setupAnim(e,0,0,still?0:age,yaw,pitch);
        animatePose(e.visibleSkin(),phase,speed,age+e.skin()*17,e.seated(),e.cowering(),e.heaving(),still);
        if(e.getMainHandItem().is(GoatmanRegistry.BRAT.get())){rightArm.xRot=-1.2F-.16F*Mth.sin(age*.3F+e.skin());head.xRot+=.1F;}
        if(!e.stalkingAppearance()&&e.tell(GoatmanVignette.HEAD)&&Minecraft.getInstance().player!=null){
            var at=Minecraft.getInstance().player.position().subtract(e.position());
            head.yRot=Mth.wrapDegrees((float)(Math.atan2(at.z,at.x)*180/Math.PI)-90-e.yBodyRot)*Mth.DEG_TO_RAD;
        }
        animateFear(e.fear(),e.fearStage(),age+e.skin()*17);
        limitLook();HumanoidMotion.connect(this);
    }
    /** Also used by native visual proofs, with the same joints as the live renderer. */
    public void pose(float phase,float speed,float age,boolean seated,boolean cower,boolean heave){
        pose(0,phase,speed,age,seated,cower,heave);
    }
    public void pose(int skin,float phase,float speed,float age,boolean seated,boolean cower,boolean heave){
        HumanoidMotion.reset(this);young=false;animatePose(skin,phase,speed,age,seated,cower,heave,false);HumanoidMotion.connect(this);
    }
    private void animatePose(int skin,float phase,float speed,float age,boolean seated,boolean cower,boolean heave,boolean still){
        if(!still){body.yRot=.025F*Mth.sin(age*.045F);head.xRot+=.025F*Mth.sin(age*.032F);}
        if(seated){
            head.y=hat.y=body.y=5;leftArm.y=rightArm.y=7;leftLeg.y=rightLeg.y=17;
            leftLeg.xRot=rightLeg.xRot=-1.45F;leftLeg.yRot=.12F;rightLeg.yRot=-.12F;leftArm.xRot=-.6F;rightArm.xRot=-.5F;
        }else{head.y=hat.y=body.y=0;leftArm.y=rightArm.y=2;leftLeg.y=rightLeg.y=12;}
        if(!seated&&speed>.002F){
            float amount=Math.min(1,speed/.11F),run=HumanoidMotion.runWeight(speed);
            HumanoidMotion.gait(this,new HumanoidMotion.Motion(phase,amount,run));
            if(!cower&&!still)CousinGait.apply(this,skin,phase,amount,run);
        }
        if(cower){body.xRot=.45F;head.xRot=.4F;leftArm.xRot=rightArm.xRot=-2.3F;leftArm.zRot=-.25F;rightArm.zRot=.25F;leftLeg.xRot=rightLeg.xRot=-.55F;}
        if(heave){
            // Laughing with no sound coming out: the shoulders and head jerk together.
            float h=Mth.abs(Mth.sin(age*.9F))*Mth.abs(Mth.sin(age*.37F));
            body.xRot+=.1F+.16F*h;head.xRot+=.22F*h;
            body.zRot+=.025F*Mth.sin(age*.9F);leftArm.xRot-=.24F+.22F*h;rightArm.xRot-=.3F+.12F*h;
            leftElbow.xRot=-.4F-.35F*h;rightElbow.xRot=-.55F-.25F*h;leftKnee.xRot+=.08F*h;rightKnee.xRot+=.12F*h;
        }
        if(attackTime>0&&!seated&&!cower)rightArm.xRot=-1.8F-Mth.sin(attackTime*Mth.PI)*.65F;
    }
    /** Native bed rotation lays the spine down. Roll around that spine before connecting the original joints. */
    public void sleepPose(int variant,float age){
        HumanoidMotion.reset(this);young=false;float roll=0;
        switch(Math.floorMod(variant,4)){
            case 0->{ // Back, arms resting along the sides (0.4.163, owner: the hands were raised), one knee loose.
                leftArm.xRot=-.06F;rightArm.xRot=-.1F;leftArm.zRot=-.05F;rightArm.zRot=.05F;
                leftElbow.xRot=-.12F;rightElbow.xRot=-.2F;rightLeg.xRot=-.13F;rightKnee.xRot=.24F;
            }
            case 1->{ // Curled on the left side.
                roll=1.3F;leftLeg.xRot=-.55F;rightLeg.xRot=-.45F;leftKnee.xRot=.95F;rightKnee.xRot=.8F;
                leftArm.xRot=-1.1F;rightArm.xRot=-.85F;leftElbow.xRot=-1.25F;rightElbow.xRot=-1.05F;head.xRot=.13F;
            }
            case 2->{ // Right side, one hand tucked near the cheek.
                roll=-1.3F;leftLeg.xRot=-.15F;rightLeg.xRot=-.38F;leftKnee.xRot=.3F;rightKnee.xRot=.65F;
                rightArm.xRot=-2.1F;rightElbow.xRot=-.8F;leftArm.xRot=-.55F;leftElbow.xRot=-1.15F;head.xRot=-.08F;
            }
            default->{ // Stomach, the face turned down onto one cheek with the body (0.4.163, owner: it was tilted up), one arm above the pillow.
                roll=Mth.PI;leftArm.xRot=-2.4F;leftElbow.xRot=-.6F;rightArm.xRot=-.45F;rightElbow.xRot=-.9F;
                head.yRot=roll-1.45F;rightLeg.xRot=-.08F;rightKnee.xRot=.4F;
            }
        }
        body.yRot=roll;leftLeg.yRot=rightLeg.yRot=roll;
        leftLeg.x=1.9F*Mth.cos(roll);leftLeg.z=-1.9F*Mth.sin(roll);rightLeg.x=-leftLeg.x;rightLeg.z=-leftLeg.z;
        head.xRot+=.012F*Mth.sin(age*.025F);HumanoidMotion.connect(this);
    }
    public void cowerPose(){pose(0,0,0,false,true,false);}
    public static float ease(float from,float to,float progress){float t=Mth.clamp((progress-from)/(to-from),0,1);return t*t*(3-2*t);}
    /** Stay low through the sash, then plant both feet in the bathroom before standing. */
    public static float windowFold(float progress){return ease(.22F,.48F,progress);}
    public void windowPose(float progress){
        HumanoidMotion.reset(this);young=false;float fold=windowFold(progress),lean=1.43F*fold;
        float pull=ease(.38F,.61F,progress)*(1-ease(.61F,.85F,progress));
        float leg=-1.3F*fold,knee=2.8F*fold;
        leftLeg.z=rightLeg.z=10*fold;
        leftLeg.xRot=leg+.12F*pull;rightLeg.xRot=leg-.12F*pull;leftKnee.xRot=knee-.12F*pull;rightKnee.xRot=knee+.12F*pull;
        body.xRot=lean;body.zRot=.035F*Mth.sin(progress*Mth.PI)*fold;
        head.xRot=-lean-.55F*fold;head.yRot=.08F*Mth.sin(progress*Mth.PI*2)*fold;
        float reach=Mth.lerp(ease(0,.12F,progress),-.1F,-2.65F);
        float rightPull=ease(.38F,.53F,progress)*(1-ease(.53F,.69F,progress)),leftPull=ease(.49F,.64F,progress)*(1-ease(.64F,.8F,progress));
        rightArm.xRot=-lean+Mth.lerp(fold,reach,-1.25F+.65F*rightPull);leftArm.xRot=-lean+Mth.lerp(fold,reach,-1.35F+.65F*leftPull);
        rightArm.zRot=.12F*fold;leftArm.zRot=-.12F*fold;
        rightElbow.xRot=(-.1F-1.15F*rightPull)*fold;leftElbow.xRot=(-.1F-1.15F*leftPull)*fold;
        // The root is still dropping to the bathroom floor on the last leg. Hold the tuck until
        // the knees have cleared the sill, then set the feet under the hips before straightening.
        if(progress>.78F){
            var joints=joints();var sill=new PartPose[joints.length];for(int i=0;i<joints.length;i++)sill[i]=joints[i].storePose();
            HumanoidMotion.reset(this);animatePose(0,0,0,0,false,false,false,false);float blend=ease(.85F,1,progress),plant=ease(.78F,.96F,progress);
            for(int i=0;i<joints.length;i++){
                var p=joints[i];var from=sill[i];
                float t=p==leftLeg||p==rightLeg||p==leftKnee||p==rightKnee?plant:blend;
                p.setPos(Mth.lerp(t,from.x,p.x),Mth.lerp(t,from.y,p.y),Mth.lerp(t,from.z,p.z));
                p.xRot=Mth.lerp(t,from.xRot,p.xRot);p.yRot=Mth.lerp(t,from.yRot,p.yRot);p.zRot=Mth.lerp(t,from.zRot,p.zRot);
            }
        }
        // The pull offsets the knees on opposite beats. Solve each hip from its own angles
        // on both sides of the landing blend so the shoes never jump at the handoff.
        leftLeg.y=24-6*Mth.cos(leftLeg.xRot)-6*Mth.cos(leftLeg.xRot+leftKnee.xRot);
        rightLeg.y=24-6*Mth.cos(rightLeg.xRot)-6*Mth.cos(rightLeg.xRot+rightKnee.xRot);
        HumanoidMotion.connect(this);
    }
    private ModelPart[] joints(){return new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg,leftElbow,rightElbow,leftKnee,rightKnee};}
    /** Opposite hands and knees take turns; planted hand/foot tips stay at the floor. Phase follows actual travel. */
    public void crawlPose(float phase,float moving){HumanoidMotion.reset(this);young=false;crawlMotion(phase,Mth.clamp(moving,0,1));HumanoidMotion.connect(this);}
    private void crawlMotion(float phase,float moving){
        float lean=1.43F,hipY=18.5F-.2F*moving*Mth.sin(phase*2);
        leftLeg.y=rightLeg.y=hipY;leftLeg.z=rightLeg.z=0;
        body.xRot=lean;body.yRot=.025F*moving*Mth.sin(phase);head.xRot=-lean-.08F;head.yRot=.045F*moving*Mth.sin(phase);
        for(boolean left:new boolean[]{false,true}){
            float beat=phase+(left?Mth.PI:0),stride=moving*Mth.cos(beat),lift=moving*Math.max(0,Mth.sin(beat));
            var legPart=left?leftLeg:rightLeg;var kneePart=left?leftKnee:rightKnee;
            float dz=.25F+.35F*stride,shin=0;
            // The underside of the actual four-pixel shin, rather than its centre line, plants on the floor.
            for(int solve=0;solve<12;solve++){float dy=23.98F-2*Mth.abs(Mth.sin(shin))-hipY-.65F*lift;float knee=(float)Math.acos(Mth.clamp((dy*dy+dz*dz-72)/72,-1,1));legPart.xRot=(float)Math.atan2(dz,dy)-(float)Math.atan2(6*Mth.sin(knee),6+6*Mth.cos(knee));kneePart.xRot=knee;shin=legPart.xRot+knee;}
            var armPart=left?leftArm:rightArm;var elbowPart=left?leftElbow:rightElbow;
            float upper=-1.15F+.2F*stride,shoulderY=hipY-10*Mth.cos(lean);
            float forearm=0;for(int solve=0;solve<12;solve++)forearm=-(float)Math.acos(Mth.clamp((23.98F-2*Mth.abs(Mth.sin(forearm))-1.2F*lift-shoulderY-4*Mth.cos(upper))/6,-1,1));
            armPart.xRot=upper-lean;elbowPart.xRot=forearm-upper;
        }
    }
    /**
     * 0.4.163 (owner: "head down, crouched low, hands almost touching the ground ... Like an animal squabbling away"): bent
     * double over folded knees, the hands swinging just above the ground and the head low, the strides short and quick.
     */
    public void scurryPose(float phase,float moving){HumanoidMotion.reset(this);young=false;scurryMotion(phase,Mth.clamp(moving,0,1));HumanoidMotion.connect(this);}
    private void scurryMotion(float phase,float moving){
        float lean=1.15F+.05F*moving*Mth.sin(phase*2),hipY=16.6F-.4F*moving*Mth.abs(Mth.sin(phase)),shoulderY=hipY-10*Mth.cos(lean);
        leftLeg.y=rightLeg.y=hipY;leftLeg.z=rightLeg.z=1.2F;
        body.xRot=lean;body.zRot=.05F*moving*Mth.sin(phase);head.xRot=-lean+.45F;head.yRot=.08F*moving*Mth.sin(phase+.7F);
        for(boolean left:new boolean[]{false,true}){
            float beat=phase+(left?Mth.PI:0),stride=moving*Mth.cos(beat),lift=moving*Math.max(0,Mth.sin(beat));
            var legPart=left?leftLeg:rightLeg;var kneePart=left?leftKnee:rightKnee;
            float dz=-.6F+2.2F*stride,dy=23.6F-hipY-1.6F*lift,reach=Math.min(11.9F,(float)Math.sqrt(dy*dy+dz*dz));
            float knee=(float)Math.acos(Mth.clamp((reach*reach-72)/72,-1,1));
            legPart.xRot=(float)Math.atan2(dz,dy)-(float)Math.atan2(6*Mth.sin(knee),6+6*Mth.cos(knee));kneePart.xRot=knee;
            // The arms swing opposite the legs from the bent body, each hand coming down to just above the ground.
            var armPart=left?leftArm:rightArm;var elbowPart=left?leftElbow:rightElbow;
            float upper=-.1F-.5F*stride,hand=22.6F-1.4F*moving*Math.max(0,-Mth.sin(beat));
            float forearm=-(float)Math.acos(Mth.clamp((hand-shoulderY-6*Mth.cos(upper))/6,-1,1));
            armPart.xRot=upper-lean;armPart.zRot=left?-.12F:.12F;elbowPart.xRot=Math.min(0,forearm-upper);
        }
    }
    private void animateFear(int role,int stage,float age){
        if(stage==0||role==0)return;
        if(stage==GoatmanFear.CONFUSION){
            // Still at their ordinary places: look between cousins instead of hiding or bracing.
            head.yRot+=Mth.sin(age*.035F+role)*.18F;head.xRot+=.025F;
            if(role==GoatmanFear.COMFORT)leftArm.xRot=-.45F;
            return;
        }
        boolean terror=stage==GoatmanFear.TERROR;float tremor=Mth.sin(age*.83F)*(terror?.025F:.009F);
        switch(role){
            case GoatmanFear.BRACE->{body.xRot=terror?.12F:.06F;leftArm.xRot=rightArm.xRot=terror?-1.5F:-.85F;leftArm.zRot=-.28F;rightArm.zRot=.28F;}
            case GoatmanFear.WATCH->{head.xRot=-.08F;leftArm.xRot=-.45F;rightArm.xRot=-.25F;}
            case GoatmanFear.PACE->{body.xRot=.1F;head.xRot=.16F;}
            case GoatmanFear.COMFORT->{body.xRot=.22F;leftArm.xRot=-.9F;rightArm.xRot=-.5F;head.xRot=.18F;}
            case GoatmanFear.TREMBLE->{body.zRot=tremor;head.zRot=-tremor;leftArm.xRot=-.8F+tremor;rightArm.xRot=-.8F-tremor;}
            case GoatmanFear.EARS->{body.xRot=terror?.3F:.05F;head.xRot=terror?.3F:.08F;leftArm.xRot=rightArm.xRot=terror?-2.1F:-.6F;leftArm.zRot=terror?-.6F:-.1F;rightArm.zRot=terror?.6F:.1F;}
            case GoatmanFear.STARTLE->{body.xRot=.15F;leftArm.xRot=-.55F;rightArm.xRot=-.3F;head.xRot=.05F;head.yRot+=Mth.sin(age*.06F)*.1F;}
            default->{}
        }
    }
    /** The proof uses the same connected joints and fear gestures as the tracked actor. */
    public void fearPose(int role,float phase,float speed,float age){fearPose(role,GoatmanFear.TERROR,phase,speed,age);}
    public void fearPose(int role,int stage,float phase,float speed,float age){HumanoidMotion.reset(this);young=false;animatePose(0,phase,speed,age,stage<GoatmanFear.FEAR||role==GoatmanFear.TREMBLE,stage==GoatmanFear.TERROR&&role==GoatmanFear.EARS,false,false);animateFear(role,stage,age);limitLook();HumanoidMotion.connect(this);}
    private void limitLook(){head.yRot=Mth.clamp(Mth.wrapDegrees(head.yRot*Mth.RAD_TO_DEG),-75,75)*Mth.DEG_TO_RAD;head.xRot=Mth.clamp(head.xRot,-60*Mth.DEG_TO_RAD,60*Mth.DEG_TO_RAD);}
    /** Exercise the same bounded look and torso composition in the native client proof. */
    public void lookPose(float yaw,float pitch,boolean cower){HumanoidMotion.reset(this);young=false;animatePose(0,0,0,0,false,cower,false,false);head.yRot=yaw*Mth.DEG_TO_RAD;head.xRot=pitch*Mth.DEG_TO_RAD;limitLook();HumanoidMotion.connect(this);}
}
