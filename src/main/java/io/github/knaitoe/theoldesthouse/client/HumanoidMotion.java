package io.github.knaitoe.theoldesthouse.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Shared child gait and connected upper joints, in the native humanoid's model coordinates. */
public final class HumanoidMotion {
    public record Motion(float phase,float amount,float runWeight){
        public Motion(float phase,float amount,boolean running){this(phase,amount,running?1F:0F);}
        public boolean running(){return runWeight>.5F;}
    }
    private static final WeakHashMap<LivingEntity,Sample> samples=new WeakHashMap<>();
    private static final class Sample {Vec3 at;double time;float phase,speed;Sample(Vec3 at,double time){this.at=at;this.time=time;}}
    private HumanoidMotion(){}
    /** Scripted moveTo actors still animate from interpolated distance actually covered by this client. */
    public static Motion sample(LivingEntity e,float partial){
        // Add partial in double precision. Float world time loses sub-ticks on long-running saves.
        var at=e.getPosition(partial);
        double time=(double)e.level().getGameTime()+partial;
        var s=samples.computeIfAbsent(e,k->new Sample(at,time));
        double dt=time-s.time,travel=Math.hypot(at.x-s.at.x,at.z-s.at.z);
        if(dt!=0){
            if(dt<0||dt>=10||travel>=1.5||travel>dt){
                s.speed=0;
            }else{
                // Foot phase follows distance exactly. Only the strength of the stride eases in and out.
                s.phase+=travel*6.24F;
                float speed=(float)Math.min(.25,travel/dt);
                float alpha=(float)-Math.expm1(-dt/.85);
                s.speed=Mth.lerp(alpha,s.speed,speed);
                if(s.speed<.0005F)s.speed=0;
            }
            s.at=at;s.time=time;
        }
        return new Motion(s.phase,Mth.clamp(s.speed/.12F,0,1),runWeight(s.speed));
    }
    public static float runWeight(float speed){
        float t=Mth.clamp((speed-.10F)/.06F,0,1);
        return t*t*(3-2*t);
    }
    public static void reset(HumanoidModel<?> m){
        for(var p:new ModelPart[]{m.head,m.hat,m.body,m.leftArm,m.rightArm,m.leftLeg,m.rightLeg})p.getAllParts().forEach(ModelPart::resetPose);
    }
    public static void gait(HumanoidModel<?> m,float phase,float amount,boolean running){
        gait(m,new Motion(phase,amount,running));
    }
    public static void gait(HumanoidModel<?> m,Motion motion){
        float a=Mth.clamp(motion.amount(),0,1),phase=motion.phase(),run=motion.runWeight();
        float step=Mth.cos(phase)*a;
        m.rightLeg.xRot=step*Mth.lerp(run,.75F,1.15F);m.leftLeg.xRot=-m.rightLeg.xRot;
        m.rightArm.xRot=-step*Mth.lerp(run,.55F,1F);m.leftArm.xRot=-m.rightArm.xRot;
        m.rightArm.zRot=.06F;m.leftArm.zRot=-.06F;
        m.body.xRot+=Mth.lerp(run,.045F,.22F)*a;m.body.zRot=Mth.sin(phase)*.035F*a;
        float bob=-Mth.abs(Mth.sin(phase))*Mth.lerp(run,.2F,.55F)*a;
        for(var p:new ModelPart[]{m.head,m.body,m.leftArm,m.rightArm,m.leftLeg,m.rightLeg})p.y+=bob;
    }
    /** Bend about the hips; the neck and shoulder pivots inherit the same torso transform. */
    public static void connect(HumanoidModel<?> m){
        float x=(m.leftLeg.x+m.rightLeg.x)/2,y=(m.leftLeg.y+m.rightLeg.y)/2,z=(m.leftLeg.z+m.rightLeg.z)/2;
        var torso=new Quaternionf().rotationZYX(m.body.zRot,m.body.yRot,m.body.xRot);
        place(m.body,torso,x,y,z,0,-12,0,false);
        place(m.head,torso,x,y,z,0,-12,0,true);
        place(m.rightArm,torso,x,y,z,m.rightArm.x,-10,0,true);
        place(m.leftArm,torso,x,y,z,m.leftArm.x,-10,0,true);
        m.hat.copyFrom(m.head);
        if(m instanceof net.minecraft.client.model.PlayerModel<?> player){player.jacket.copyFrom(m.body);player.leftSleeve.copyFrom(m.leftArm);player.rightSleeve.copyFrom(m.rightArm);player.leftPants.copyFrom(m.leftLeg);player.rightPants.copyFrom(m.rightLeg);}
    }
    /**
     * 0.4.324: lean the torso, head and arms further forward together about the hips, after connect() has placed them, so a body
     * bending to sit or to rise keeps its neck and shoulders on its trunk.
     */
    public static void lean(HumanoidModel<?> m,float angle){
        float x=(m.leftLeg.x+m.rightLeg.x)/2,y=(m.leftLeg.y+m.rightLeg.y)/2,z=(m.leftLeg.z+m.rightLeg.z)/2;var q=new Quaternionf().rotationX(angle);
        for(var p:new ModelPart[]{m.body,m.head,m.leftArm,m.rightArm}){
            var v=q.transform(new Vector3f(p.x-x,p.y-y,p.z-z));p.setPos(x+v.x,y+v.y,z+v.z);
            var r=new Quaternionf(q).mul(new Quaternionf().rotationZYX(p.zRot,p.yRot,p.xRot)).getEulerAnglesZYX(new Vector3f());p.xRot=r.x;p.yRot=r.y;p.zRot=r.z;
        }
        m.hat.copyFrom(m.head);
    }
    private static void place(ModelPart p,Quaternionf q,float x,float y,float z,float dx,float dy,float dz,boolean inherit){
        var v=q.transform(new Vector3f(dx,dy,dz));p.setPos(x+v.x,y+v.y,z+v.z);
        if(inherit){var r=new Quaternionf(q).mul(new Quaternionf().rotationZYX(p.zRot,p.yRot,p.xRot)).getEulerAnglesZYX(new Vector3f());p.xRot=r.x;p.yRot=r.y;p.zRot=r.z;}
    }
}
