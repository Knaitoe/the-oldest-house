package io.github.knaitoe.theoldesthouse.client.film;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 0.4.831: one of the game's own creatures (or a cart, a boat, a bed) before the films' camera: the game's model with a body of its own,
 * posed by hand, wearing the game's own pictures. Angles are the game's: a head's {@code xRot} looks down, a {@code yaw} of 0 looks south.
 */
public final class Actor {
    private record Layer(Tex tex,boolean glows,int tint){}
    /** What a hand (or any other part) holds: where on the part, and how it is drawn there. */
    private record Held(String part,Consumer<PoseStack> at,ItemStack item,BlockState block,ItemDisplayContext as){}
    private final ModelPart root;private final List<Layer> layers=new ArrayList<>();private final Map<String,ModelPart> parts=new HashMap<>();private final List<Held> held=new ArrayList<>();
    public double x,y,z;public float yaw,scale=1,pitch,roll;private float lift=1.501F,base,turn;
    /** A color over the whole of them and how much of it (a creeper about to burst). */
    public int over=0xFFFFFF;public float overBy;public float alpha=1;public boolean shown=true;

    public Actor(ModelLayerLocation model,String tex){root=Minecraft.getInstance().getEntityModels().bakeLayer(model);wear(Tex.of(tex));}
    public Actor(ModelLayerLocation model,Tex tex){root=Minecraft.getInstance().getEntityModels().bakeLayer(model);wear(tex);}
    public Actor wear(Tex tex){layers.add(new Layer(tex,false,0xFFFFFF));return this;}
    public Actor wear(Tex tex,int tint){layers.add(new Layer(tex,false,tint));return this;}
    /** A picture laid over the others that needs no light: eyes. */
    public Actor glow(Tex tex){layers.add(new Layer(tex,true,0xFFFFFF));return this;}
    /** Something that is not a creature stands on its own floor: how high its middle is over it, and which way its model lies. */
    public Actor thing(float base,float turn){lift=0;this.base=base;this.turn=turn;return this;}
    /** What flies is drawn round its middle, not over its feet. */
    public Actor flies(){lift=.1885F;return this;}
    public Actor at(double x,double y,double z,double yaw){this.x=x;this.y=y;this.z=z;this.yaw=(float)yaw;return this;}
    public Actor size(double s){scale=(float)s;return this;}
    /** One of its parts, by the way to it: {@code bone.body.head}. */
    public ModelPart part(String way){return parts.computeIfAbsent(way,w->{var p=root;for(var n:w.split("\\."))p=p.getChild(n);return p;});}
    public Actor hide(String... ways){for(var w:ways)part(w).visible=false;return this;}
    public Actor turn(String way,double x,double y,double z){part(way).setRotation((float)Math.toRadians(x),(float)Math.toRadians(y),(float)Math.toRadians(z));return this;}
    /** Every part as the model has it. */
    public Actor rest(){root.getAllParts().forEach(ModelPart::resetPose);pitch=roll=0;overBy=0;return this;}
    public Actor holds(String part,ItemStack item,Consumer<PoseStack> at){held.add(new Held(part,at,item,null,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND));return this;}
    public Actor holds(String part,BlockState block,Consumer<PoseStack> at){held.add(new Held(part,at,null,block,null));return this;}
    public Actor drop(){held.clear();return this;}

    private final Map<String,Tex> washes=new HashMap<>();
    private Tex washed(Tex tex){int k=Math.round(overBy*12),c=over;return washes.computeIfAbsent(System.identityHashCode(tex)+"/"+k+"/"+c,n->tex.dyed(p->Raster.mix(p,c,k/12F)));}
    private PoseStack stand(){
        var pose=new PoseStack();pose.translate(x,y+base*scale,z);pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        if(pitch!=0)pose.mulPose(Axis.XP.rotationDegrees(pitch));if(roll!=0)pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.scale(-scale,-scale,scale);if(turn!=0)pose.mulPose(Axis.YP.rotationDegrees(turn));pose.translate(0,-lift,0);return pose;
    }
    public void draw(Raster r,Stage stage,Mood mood){
        if(!shown)return;var pose=stand();float[] light=new float[3];mood.at(stage.lit(x,y+.6*scale,z,false),stage.lit(x,y+.6*scale,z,true),light);
        for(var l:layers){r.layered=l!=layers.getFirst();root.render(pose,new Sink(r,overBy<=0||l.glows?l.tex:washed(l.tex),light,l.tint,l.glows,alpha,null),0,0,-1);}r.layered=false;
        for(var h:held){
            pose.pushPose();if(!h.part.isEmpty()){var p=root;for(var n:h.part.split("\\.")){p=p.getChild(n);p.translateAndRotate(pose);}}h.at.accept(pose);
            if(h.block!=null)block(r,h.block,pose,light);else item(r,h.item,h.as,pose,light);pose.popPose();
        }
    }
    /** The shadow they throw from a light onto an upright or a flat wall: the wall's normal {@code (nx,ny,nz)} and a point on it. */
    public void shadow(Raster r,double lx,double ly,double lz,double wx,double wy,double wz,double nx,double ny,double nz,float dark){
        if(!shown)return;var cast=new double[]{lx,ly,lz,wx,wy,wz,nx,ny,nz};root.render(stand(),new Sink(r,layers.getFirst().tex,new float[]{0,0,0},0,false,dark,cast),0,0,-1);
        var pose=stand();for(var h:held){pose.pushPose();if(!h.part.isEmpty()){var p=root;for(var n:h.part.split("\\.")){p=p.getChild(n);p.translateAndRotate(pose);}}h.at.accept(pose);
            var sink=new Sink(r,null,new float[]{0,0,0},0,false,dark,cast);if(h.block!=null)quads(r,Minecraft.getInstance().getBlockRenderer().getBlockModel(h.block),h.block,pose,sink);pose.popPose();}
    }

    /** An item as it lies in a hand, or anywhere a pose puts it. */
    public static void item(Raster r,ItemStack item,ItemDisplayContext as,PoseStack pose,float[] light){
        var model=Minecraft.getInstance().getItemRenderer().getModel(item,null,null,0);pose.pushPose();if(as!=null)model=model.applyTransform(as,pose,false);pose.translate(-.5F,-.5F,-.5F);
        quads(r,model,null,pose,new Sink(r,null,light,0xFFFFFF,false,1,null));pose.popPose();
    }
    public static void block(Raster r,BlockState s,PoseStack pose,float[] light){quads(r,Minecraft.getInstance().getBlockRenderer().getBlockModel(s),s,pose,new Sink(r,null,light,0xFFFFFF,false,1,null));}
    private static void quads(Raster r,net.minecraft.client.resources.model.BakedModel model,BlockState s,PoseStack pose,Sink sink){
        var random=RandomSource.create(42);var last=pose.last();
        for(int n=0;n<=6;n++){
            var d=n==6?null:Direction.from3DDataValue(n);random.setSeed(42);
            for(BakedQuad q:s==null?model.getQuads(null,d,random,ModelData.EMPTY,null):model.getQuads(s,d,random,ModelData.EMPTY,null)){
                TextureAtlasSprite sprite=q.getSprite();var name=sprite.contents().name();sink.tex=Tex.of(name.getNamespace()+":"+name.getPath());
                int tint=0xFFFFFF;if(q.isTinted()&&s!=null){tint=Minecraft.getInstance().getBlockColors().getColor(s,null,null,q.getTintIndex());if(tint==-1)tint=0xFFFFFF;}sink.tint=sink.black()?0:tint;
                int[] in=q.getVertices();int w=in.length/4;var normal=last.transformNormal(q.getDirection().getStepX(),q.getDirection().getStepY(),q.getDirection().getStepZ(),new org.joml.Vector3f());
                for(int i=0;i<4;i++){
                    var at=last.pose().transformPosition(Float.intBitsToFloat(in[i*w]),Float.intBitsToFloat(in[i*w+1]),Float.intBitsToFloat(in[i*w+2]),new org.joml.Vector3f());
                    sink.addVertex(at.x,at.y,at.z,-1,(Float.intBitsToFloat(in[i*w+4])-sprite.getU0())/(sprite.getU1()-sprite.getU0()),(Float.intBitsToFloat(in[i*w+5])-sprite.getV0())/(sprite.getV1()-sprite.getV0()),0,0,normal.x,normal.y,normal.z);
                }
            }
        }
    }

    /** Takes a model's corners as the game's own drawing would, and hands every four of them to the camera. */
    static final class Sink implements VertexConsumer {
        private final Raster r;Tex tex;private final float[] light;int tint;private final boolean glows;private final float alpha;private final double[] cast;private final float[] v=new float[4*Raster.C];private int n;
        Sink(Raster r,Tex tex,float[] light,int tint,boolean glows,float alpha,double[] cast){this.r=r;this.tex=tex;this.light=light;this.tint=tint;this.glows=glows;this.alpha=alpha;this.cast=cast;}
        boolean black(){return cast!=null;}
        @Override public void addVertex(float x,float y,float z,int color,float u,float t,int overlay,int packed,float nx,float ny,float nz){
            int o=n*Raster.C;
            if(cast!=null){
                // From the light through this corner onto the wall, a finger's breadth before it.
                double dx=x-cast[0],dy=y-cast[1],dz=z-cast[2],down=dx*cast[6]+dy*cast[7]+dz*cast[8],far=(cast[3]-cast[0])*cast[6]+(cast[4]-cast[1])*cast[7]+(cast[5]-cast[2])*cast[8];
                double k=Math.abs(down)<1e-6?1:far/down;x=(float)(cast[0]+dx*k+cast[6]*.015);y=(float)(cast[1]+dy*k+cast[7]*.015);z=(float)(cast[2]+dz*k+cast[8]*.015);
            }
            v[o]=x;v[o+1]=y;v[o+2]=z;v[o+3]=u;v[o+4]=t;
            // As the game lights its creatures: two lamps high up on either side.
            float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);if(len<1e-5F)len=1;float a=(.1617F*nx+.8086F*ny-.566F*nz)/len,b=(-.1617F*nx+.8086F*ny+.566F*nz)/len,shade=glows?1:Math.min(1,.4F+.6F*(Math.max(0,a)+Math.max(0,b)));
            v[o+5]=(tint>>16&255)/255F*(glows?1:light[0]*shade);v[o+6]=(tint>>8&255)/255F*(glows?1:light[1]*shade);v[o+7]=(tint&255)/255F*(glows?1:light[2]*shade);
            if(++n<4)return;n=0;
            r.quad(tex,v,glows?Raster.BLEND:cast!=null||alpha<1?Raster.BLEND:tex.clear?Raster.BLEND:Raster.CUT,alpha);
        }
        @Override public VertexConsumer addVertex(float x,float y,float z){return this;}
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
    }
}
