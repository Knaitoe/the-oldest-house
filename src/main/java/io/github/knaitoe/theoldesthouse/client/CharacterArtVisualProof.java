package io.github.knaitoe.theoldesthouse.client;

import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Entire human cast on its production meshes, plus full-size native Harrigan/casket views. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class CharacterArtVisualProof extends Screen {
    private static boolean launched;
    private final List<JsonObject> cast=new ArrayList<>();
    private int page,frames;
    public CharacterArtVisualProof(){super(Component.literal("Character paint and native structure"));}
    private static ResourceLocation texture(String name){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/"+name+".png");}
    @Override protected void init(){
        cast.clear();
        var mc=Minecraft.getInstance();
        try(var reader=mc.getResourceManager().openAsReader(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"character_art.json"))){
            for(var row:JsonParser.parseReader(reader).getAsJsonArray())cast.add(row.getAsJsonObject());
        }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        if(cast.size()<100)throw new IllegalStateException("Incomplete character art review: "+cast.size());
        for(var row:cast){String name=row.get("name").getAsString();
            try(var stream=mc.getResourceManager().open(texture(name));var image=NativeImage.read(stream)){
                int logical=row.get("logical").getAsInt();if(image.getWidth()!=logical*4||image.getHeight()!=256)throw new IllegalStateException("Character UV dimensions do not match its native layer: "+name);
            }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        }
        verifyHarrigan();
        verifyPellFaces();
        verifyEnsembleFaces();
        verifyBuilds();
    }
    /**
     * 0.4.679: every build in cast_builds.json is one the cast can wear, and is taken off again whole: one model draws everyone in a
     * scene, so a build left on it would be the next person's too. The head is never stretched with the body.
     */
    private static void verifyBuilds(){
        var mc=Minecraft.getInstance();int built=0;
        try(var reader=mc.getResourceManager().openAsReader(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"cast_builds.json"))){
            for(var e:JsonParser.parseReader(reader).getAsJsonObject().entrySet()){
                var m=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));m.young=false;
                var parts=List.of(m.head,m.hat,m.body,m.rightArm,m.leftArm,m.rightLeg,m.leftLeg);
                var before=new ArrayList<List<Float>>();for(var part:parts)before.add(List.of(part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale));
                var pose=new PoseStack();var texture=texture(e.getKey());var b=CastBuilds.of(texture);
                if(b==null)throw new IllegalStateException("A build is not found by its own sheet: "+e.getKey());
                if(b.height()<.8F||b.height()>1.12F||b.shoulders()<.7F||b.shoulders()>1.25F||b.depth()<.7F||b.depth()>1.35F||b.limbs()<.7F||b.limbs()>1.2F)
                    throw new IllegalStateException("A build past what a person is: "+e.getKey()+" "+b);
                var saved=CastBuilds.apply(m,texture,false,pose);
                if(b.height()!=1&&Math.abs(m.head.yScale*b.height()-1)>.001F)throw new IllegalStateException("A build stretches the head: "+e.getKey());
                CastBuilds.restore(saved);
                var after=new ArrayList<List<Float>>();for(var part:parts)after.add(List.of(part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale));
                if(!after.equals(before))throw new IllegalStateException("A build is left on the model after drawing: "+e.getKey());
                built++;
            }
        }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        if(built<200)throw new IllegalStateException("Too few builds: "+built);
    }
    /**
     * 0.4.569: the Pell house's people's painted faces (PellFaces, tools/draw_pell_faces.py). Each sheet is the size its looks make; on
     * every sheet the resting look's eyes shut for a blink and its mouth opens to speak; the layer draws two quads exactly over the face,
     * a hair in front of it, from the upper half of one cell and the lower half of another; a painted face puts the cast's own lids away;
     * and the looks follow what each of them is doing. 0.4.568 (the owner: "Do you not see the dark line on her face?"): anyone else's shut
     * lids are one face, the front, on the cheek rows under the eyes.
     */
    private static void verifyPellFaces(){
        var mc=Minecraft.getInstance();
        for(int who=0;who<PellFaces.LOOKS.length;who++){
            int looks=PellFaces.LOOKS[who].length;String name=PellFaces.NAMES[who];
            try(var stream=mc.getResourceManager().open(texture("pell_faces_"+name));var image=NativeImage.read(stream)){
                if(image.getWidth()!=3*looks*32||image.getHeight()!=64)throw new IllegalStateException("The Pell face sheet is not the size of its looks: "+name);
                // The left eye's cell (face cell 4,7) open and shut; the mouth's middle (face cell 7,14) closed and wide open.
                if(who!=PellPeople.NESSA&&image.getPixelRGBA(8,14)==image.getPixelRGBA(32+8,14))throw new IllegalStateException("A Pell face does not shut its eyes: "+name);
                if(who!=PellPeople.NESSA&&image.getPixelRGBA(14,32+28)==image.getPixelRGBA(64+14,32+28))throw new IllegalStateException("A Pell face does not open its mouth to speak: "+name);
            }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        }
        var m=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));
        // Tilly lying still (her lids shown, her head unturned), with a painted face: the face's two halves over her face, and no lid strip
        // of the cast's own.
        m.preview(LiteraryActor.STRANGER,PellPeople.FIRST+PellPeople.TILLY,0);m.pell(PellPeople.STILL,0);m.face(PellPeople.TILLY,3,5);
        var head=new Quads();m.head.render(atHead(m),head,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
        if(!head.at(-4.03F).isEmpty())throw new IllegalStateException("A painted Pell face still draws the cast's lids over it");
        var face=new Quads();PellFaces.draw(m,atHead(m),type->face,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        var halves=face.at(-4.01F);float width=3*PellFaces.LOOKS[PellPeople.TILLY].length*32F;
        if(halves.size()!=2||face.quads().size()!=2)throw new IllegalStateException("A Pell face is not two halves over the face: "+face.quads().size());
        if(!halves.get(0).spans(-4,-8,4,-3,3*32/width,0,4*32/width,20/64F)||!halves.get(1).spans(-4,-3,4,0,5*32/width,52/64F,6*32/width,1))
            throw new IllegalStateException("A Pell face's halves are not over the face, from their own cells");
        // Anyone else asleep in the cast's lids (the brother in Mapping the Interior): one face, the front, on cheek skin.
        m.preview(LiteraryActor.BROTHER,1,0);
        var lids=new Quads();m.head.render(atHead(m),lids,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
        var shut=lids.at(-4.03F);
        if(shut.size()!=1||shut.get(0).nz()>-.99F||!shut.get(0).spans(-4,-4,4,-3,8/128F,13/64F,16/128F,14/64F))throw new IllegalStateException("A sleeper's shut lids are not one front face on the cheek rows: "+shut.size());
        // The looks follow what they are doing (at a moment outside every passing look), and pass now and then.
        look(PellPeople.JUNE,0,300,"warm","June does not rest in her smile");
        look(PellPeople.JUNE,0,30,"slip","June's smile never slips");
        look(PellPeople.JUNE,PellPeople.BRUSH,300,"tender","June is not tender over Tilly's hair");
        look(PellPeople.JUNE,PellPeople.PAINT,300,"set","June is not set at the line");
        look(PellPeople.JUNE,PellPeople.BY_HER,300,"grief","June does not grieve by the freezer");
        look(PellPeople.TILLY,PellPeople.WAVE,300,"bright","Tilly does not light up at the window");
        look(PellPeople.CALLUM,0,300,"drawn","Callum's face does not rest drawn");
        look(PellPeople.CALLUM,PellPeople.LUNGE,300,"fury","Callum's anger is not on his face");
        look(PellPeople.CALLUM,PellPeople.STEP,300,"wan","Callum's smile on the step is not his own");
        look(PellPeople.GAIL,PellPeople.SHOW,300,"earnest","Gail is not earnest with the page");
        look(PellPeople.NESSA,0,300,"slack","Nessa's face changes");
        if(!PellFaces.blink(PellPeople.NESSA,0,300,0)||!PellFaces.blink(PellPeople.JUNE,PellPeople.ASLEEP,301,0))throw new IllegalStateException("Shut eyes open");
    }
    private static void look(int who,int gesture,float age,String look,String failure){
        if(PellFaces.look(who,gesture,age,0,false)!=PellFaces.index(who,look))throw new IllegalStateException(failure);
    }
    /** A pose stack that takes the model's head back to the origin, turned nowhere, so its faces measure in its own pixels. */
    private static PoseStack atHead(LiteraryRenderers.CastModel m){
        m.head.xRot=m.head.yRot=m.head.zRot=0;
        var p=new PoseStack();p.translate(-m.head.x/16,-m.head.y/16,-m.head.z/16);return p;
    }
    /** Every quad drawn into it, by its corners (model pixels) and texture coordinates. */
    private static final class Quads implements VertexConsumer {
        record Quad(float[][] corners,float nz){
            boolean spans(float x0,float y0,float x1,float y1,float u0,float v0,float u1,float v1){
                float minX=9,maxX=-9,minY=9,maxY=-9,minU=9,maxU=-9,minV=9,maxV=-9;
                for(var c:corners){minX=Math.min(minX,c[0]);maxX=Math.max(maxX,c[0]);minY=Math.min(minY,c[1]);maxY=Math.max(maxY,c[1]);minU=Math.min(minU,c[3]);maxU=Math.max(maxU,c[3]);minV=Math.min(minV,c[4]);maxV=Math.max(maxV,c[4]);}
                return near(minX,x0)&&near(maxX,x1)&&near(minY,y0)&&near(maxY,y1)&&near(minU,u0)&&near(maxU,u1)&&near(minV,v0)&&near(maxV,v1);
            }
            private static boolean near(float a,float b){return Math.abs(a-b)<.002F;}
        }
        private final List<float[]> corners=new ArrayList<>();private final List<Quad> quads=new ArrayList<>();private float[] at;
        public VertexConsumer addVertex(float x,float y,float z){at=new float[]{x*16,y*16,z*16,0,0};corners.add(at);return this;}
        public VertexConsumer setUv(float u,float v){at[3]=u;at[4]=v;return this;}
        public VertexConsumer setNormal(float x,float y,float z){if(corners.size()==4){quads.add(new Quad(corners.toArray(new float[0][]),z));corners.clear();}return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}public VertexConsumer setUv1(int u,int v){return this;}public VertexConsumer setUv2(int u,int v){return this;}
        List<Quad> quads(){return quads;}
        /** The quads lying flat at this depth, in model pixels. */
        List<Quad> at(float z){return quads.stream().filter(q->Arrays.stream(q.corners()).allMatch(c->Math.abs(c[2]-z)<.004F)).toList();}
    }
    private static void verifyHarrigan(){
        var mc=Minecraft.getInstance();var model=new HouseHumanRenderers.HarriganModel(mc.getEntityModels().bakeLayer(HouseHumanRenderers.HARRIGAN_LAYER));
        model.preview(3);model.hat.visible=model.jacket.visible=model.leftSleeve.visible=model.rightSleeve.visible=model.leftPants.visible=model.rightPants.visible=false;
        var p=new PoseStack();p.translate(.5,.9,.5);HouseHumanRenderers.casketPose(p);p.scale(-1,-1,1);p.translate(0,-1.501,0);
        var bounds=new Bounds();model.renderToBuffer(p,bounds,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
        if(bounds.x0<-.04F||bounds.x1>1.04F||bounds.z0<-.7F||bounds.z1>1.7F||bounds.y0<.54F)throw new IllegalStateException("Harrigan clips the native casket: "+bounds);
        var culling=HouseHumanRenderers.ActorRenderer.casketBounds(new net.minecraft.world.phys.AABB(.2,.9,.2,.8,1.4,.8));
        if(!culling.contains(bounds.x0,bounds.y0,bounds.z0)||!culling.contains(bounds.x1,bounds.y1,bounds.z1))throw new IllegalStateException("The native casket mesh exceeds its actual culling bounds: "+bounds);
        if(model.leftElbow.zRot<1||model.rightElbow.zRot> -1)throw new IllegalStateException("Casket hands have not folded across the torso");
        model.preview(1);if(model.head.z!=0||model.leftElbow.zRot!=0||Math.abs(model.leftKnee.xRot-(float)Math.PI/2)>.001F)throw new IllegalStateException("Casket pose leaked into the seated original");
        // 0.4.105: mourners stand with their hands clasped, so their elbows bend; the seated pose is knees up and elbows at +0.5.
        model.preview(4);if(model.leftKnee.xRot!=0||model.leftLeg.xRot!=0||Math.abs(model.rightElbow.xRot-.5F)<.001F)throw new IllegalStateException("Seated pose leaked into a standing mourner");
        // The caps are painted on the limb's own planes, so they are probed with the limbs at rest, not in a mourner's clasp.
        model.rightArm.getAllParts().forEach(net.minecraft.client.model.geom.ModelPart::resetPose);model.rightLeg.getAllParts().forEach(net.minecraft.client.model.geom.ModelPart::resetPose);
        jointCaps(model.rightArm,6/16F,0,8);jointCaps(model.rightLeg,18/16F,24,32);
    }
    private static void jointCaps(net.minecraft.client.model.geom.ModelPart part,float plane,int u0,int u1){
        var probe=new CapUvs(plane,u0/64F,u1/64F);part.render(new PoseStack(),probe,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
        if(probe.faces<2)throw new IllegalStateException("Native limb joint has an unpainted/open cap");
    }
    private static final class CapUvs implements VertexConsumer {
        final float plane,u0,u1;final float[][] points=new float[4][3];int at,faces;
        CapUvs(float plane,float u0,float u1){this.plane=plane;this.u0=u0;this.u1=u1;}
        public VertexConsumer addVertex(float x,float y,float z){points[at][0]=y;return this;}
        public VertexConsumer setUv(float u,float v){points[at][1]=u;points[at][2]=v;return this;}
        public VertexConsumer setNormal(float x,float y,float z){if(++at==4){at=0;if(java.util.Arrays.stream(points).allMatch(p->Math.abs(p[0]-plane)<.0001F)){faces++;for(var p:points)if(p[1]<u0-.00001F||p[1]>u1+.00001F||p[2]<0||p[2]>8/64F)throw new IllegalStateException("Native elbow/knee cap samples a hand or sole: "+java.util.Arrays.toString(p));}}return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}public VertexConsumer setUv1(int u,int v){return this;}public VertexConsumer setUv2(int u,int v){return this;}
    }
    private static final class Bounds implements VertexConsumer {
        float x0=Float.POSITIVE_INFINITY,y0=x0,z0=x0,x1=Float.NEGATIVE_INFINITY,y1=x1,z1=x1;
        public VertexConsumer addVertex(float x,float y,float z){x0=Math.min(x0,x);y0=Math.min(y0,y);z0=Math.min(z0,z);x1=Math.max(x1,x);y1=Math.max(y1,y);z1=Math.max(z1,z);return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}public VertexConsumer setUv(float u,float v){return this;}public VertexConsumer setUv1(int u,int v){return this;}public VertexConsumer setUv2(int u,int v){return this;}public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public String toString(){return x0+","+y0+","+z0+" -> "+x1+","+y1+","+z1;}
    }
    private static int role(JsonObject row){try{return LiteraryActor.class.getField(row.get("role").getAsString()).getInt(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Unknown native cast role "+row,e);}}
    static EntityModel<?> model(JsonObject row){
        var mc=Minecraft.getInstance();int phase=row.get("phase").getAsInt();int number=row.get("number").getAsInt();
        return switch(row.get("model").getAsString()){
            case "backseat"->{var m=new BackseatStowawayModel(mc.getEntityModels().bakeLayer(BackseatStowawayModel.LAYER));m.pose(1);yield m;}
            case "borrasca"->{var m=new BorrascaNativeArt.CastModel(mc.getEntityModels().bakeLayer(BorrascaNativeArt.CAST));m.preview(number,0,0);yield m;}
            case "uncanny"->{var m=new UncannyActorRenderer.Model(mc.getEntityModels().bakeLayer(number==LiteraryActor.UNCANNY_GIANT?UncannyActorRenderer.BENT:UncannyActorRenderer.WIDE),false);m.pose(number,phase,false,0,0,0,0,0);yield m;}
            case "harrigan"->{var m=new HouseHumanRenderers.HarriganModel(mc.getEntityModels().bakeLayer(HouseHumanRenderers.HARRIGAN_LAYER));m.preview(number);yield m;}
            case "literary"->{if(PlainFigureModel.matches(role(row),phase))yield new PlainFigureModel(mc.getEntityModels().bakeLayer(PlainFigureModel.LAYER));var m=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));m.preview(role(row),phase,0);yield m;}
            case "corpse"->{var m=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));m.young=false;m.corpse(row.get("name").getAsString().contains("crew_"),number,0);yield m;}
            case "ghosts"->{var m=new GhostsCastModel(mc.getEntityModels().bakeLayer(GhostsCastModel.LAYER));m.preview(role(row),phase,0);yield m;}
            case "club"->{var m=new NightclubRenderers.CastModel(mc.getEntityModels().bakeLayer(NightclubRenderers.CAST));m.preview(number==8?Nightclub.DANCERS:number,0,phase);yield m;}
            case "hotel"->{var m=new HotelRenderers.CastModel(mc.getEntityModels().bakeLayer(HotelRenderers.CAST));m.preview(number,false,0,HotelActor.IDLE,0);yield m;}
            case "seance"->{var m=new SeanceRenderers.FamilyModel(mc.getEntityModels().bakeLayer(SeanceRenderers.LAYER));m.young=false;m.pose(number,false,false,0);yield m;}
            case "witch"->{var m=new LakeWitchModel(mc.getEntityModels().bakeLayer(LakeWitchModel.LAYER));m.young=false;if(phase==0)m.memoryPose(0,0,false,0,0);else m.huntPose(0,0,0,LakeWitchEntity.STALK,false);yield m;}
            case "cousin"->{var m=new GoatmanChildModel(mc.getEntityModels().bakeLayer(GoatmanChildModel.LAYER));m.pose(number,0,0,0,false,false,false);yield m;}
            case "player_slim"->{var m=new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM),true);m.young=false;yield m;}
            default->{var m=new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER),false);m.young=false;yield m;}
        };
    }
    /** Confirm the live skin lookup, neutral transparency, mouth coverage and blink timing in the native client. */
    private static void verifyEnsembleFaces(){
        var mc=Minecraft.getInstance();
        try(var stream=mc.getResourceManager().open(texture("ensemble_faces"));var sheet=NativeImage.read(stream)){
            if(sheet.getWidth()!=1024||sheet.getHeight()!=1024)throw new IllegalStateException("Ensemble face grid size");
            for(int who=0;who<LowryPeople.CAST;who++){
                int phase=LowryPeople.FIRST+who;
                for(int variant=0;variant<(LowryPeople.ashby(who)?4:1);variant++){
                    var skin=lowrySkin(phase,variant);
                    int id=EnsembleFaces.portrait(skin),x=(id%4)*256,y=(id/4)*16;
                    if(id<0||(sheet.getPixelRGBA(x+7,y+13)>>>24)!=0
                            ||sheet.getPixelRGBA(x+16+7,y+13)==0||sheet.getPixelRGBA(x+32+7,y+14)==0)
                        throw new IllegalStateException("No speech cells on "+skin);
                }
            }
        }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        for(int id=0;id<LowryPeople.CAST;id++){
            int last=EnsembleFaces.lids(0,id),shut=0;
            for(int t=1;t<320;t++){
                int lid=EnsembleFaces.lids(t,id);
                if(Math.abs(lid-last)>1)throw new IllegalStateException("A blink skipped its half-lid");
                if(lid==2)shut++;
                last=lid;
            }
            if(shut==0||shut>10)throw new IllegalStateException("Check blink duration on "+id);
        }
    }
    private static ResourceLocation lowrySkin(int phase,int variant){
        String worn=LowryPeople.dressed(phase,variant==3?LowryPeople.CUT:LowryPeople.SIT,variant);
        return worn==null?LiteraryRenderers.skin(LiteraryActor.STRANGER,phase):LiteraryRenderers.texture(worn);
    }

    private static final int FACE_ROWS=7,CAST_PAGES=(LowryPeople.CAST+FACE_ROWS-1)/FACE_ROWS;
    /** One row per actual portrait. The last page checks that hunger and the closed eyes keep the right skin. */
    private void faces(GuiGraphics g,int sheet){
        boolean hunger=sheet==CAST_PAGES;
        var mc=Minecraft.getInstance();var out=mc.renderBuffers().bufferSource();var pose=g.pose();
        g.fill(0,0,width,height,0xff20262a);
        g.drawString(font,"Until Evening   /   "+(hunger?"Ashby through the wait":"Lowry Transfer   "+(sheet+1)+" / "+CAST_PAGES),
            10,8,0xfff8d8ac,false);
        String[] labels=hunger?new String[]{"Arrival","Hungry","Weak","Asleep","Still"}:
            new String[]{"At rest","Speaking","Stress","Half-lid","Blink"};
        int rows=hunger?6:FACE_ROWS,first=hunger?0:sheet*FACE_ROWS;
        float cell=(width-94)/5F,row=(height-38F)/rows,zoom=Math.min(cell,row)*1.53F;
        for(int c=0;c<5;c++)g.drawCenteredString(font,labels[c],(int)(88+(c+.5F)*cell),23,0xffbfcec9);
        var m=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));
        for(int i=0;i<rows&&i+first<LowryPeople.CAST;i++){
            int who=first+i,phase=LowryPeople.FIRST+who;
            float cy=36+(i+.5F)*row;
            String name=LowryPeople.skin(phase).substring(6).replace('_',' ');
            g.drawString(font,name,9,(int)cy-4,0xffe9dfcd,false);g.flush();
            for(int c=0;c<5;c++){
                int variant=hunger?(c==4?3:Math.min(2,c)):0;
                int gesture=hunger&&c>=3?(c==4?LowryPeople.CUT:LowryPeople.BUNK):LowryPeople.SIT;
                int look=EnsembleFaces.lowryLook(who,gesture,variant,!hunger&&(c==1||c==2));
                var skin=lowrySkin(phase,variant);
                m.lowryFrame(phase,LowryPeople.SIT,0,6);
                pose.pushPose();pose.translate(88+(c+.5F)*cell,cy+zoom*(4-m.head.y)/16F,180);
                pose.scale(zoom,zoom,zoom);pose.mulPose(Axis.YP.rotationDegrees(c==2?160:180));
                var vertices=out.getBuffer(RenderType.entityCutoutNoCull(skin));
                m.head.render(pose,vertices,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
                m.hat.render(pose,vertices,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
                int eyes=c<3?0:hunger?2:c-2,mouth=hunger||c>2?0:c;
                EnsembleFaces.paint(m.head,EnsembleFaces.portrait(skin),look,eyes,mouth,pose,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
                out.endBatch();pose.popPose();
            }
        }
    }

    @Override public void renderBackground(GuiGraphics g,int x,int y,float partial){}
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        int firstFace=7+(cast.size()+7)/8;
        if(page>=firstFace){faces(g,page-firstFace);return;}
        g.fill(0,0,width,height,0xff2b3033);g.drawString(font,"Native character review / "+(page<4?"Harrigan / "+new String[]{"coffin, overhead","coffin, side","face and folded hands","seated original"}[page]:page==4?"funeral plaque and three mourners":"front and back / sheet "+(page-4)),10,9,0xffe9dfcd,false);g.flush();
        var mc=Minecraft.getInstance();var out=mc.renderBuffers().bufferSource();var p=g.pose();
        if(page>=5+(cast.size()+7)/8){creatures(g,page-(5+(cast.size()+7)/8));return;}
        if(page==4){funeral(g);return;}
        if(page<4){
            var m=new HouseHumanRenderers.HarriganModel(mc.getEntityModels().bakeLayer(HouseHumanRenderers.HARRIGAN_LAYER));m.preview(page==3?1:3);
            p.pushPose();p.translate(width*.5F,height*.53F,190);float scale=Math.min(width/3.8F,height/2.6F);float zoom=page==2?1.6F:1;p.scale(scale*zoom,-scale*zoom,scale*zoom);
            if(page<3){p.mulPose(Axis.XP.rotationDegrees(page==0?66:page==1?16:48));p.mulPose(Axis.YP.rotationDegrees(page==1?-70:-25));p.translate(-.5,page==2?-.75:-.6,page==2?-.1:-.5);
                mc.getBlockRenderer().renderSingleBlock(HarriganFinishBlock.of(HarriganFinishBlock.Kind.CASKET),p,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
                p.translate(.5,.9,.5);HouseHumanRenderers.casketPose(p);p.scale(-1,-1,1);p.translate(0,-1.501,0);
            }else{p.scale(1,-1,1);p.mulPose(Axis.YP.rotationDegrees(155));p.translate(0,-.45,0);}
            m.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(page==3?HouseHumanRenderers.HARRIGAN:HouseHumanRenderers.HARRIGAN_DEAD)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);out.endBatch();p.popPose();return;
        }
        float cw=(width-16F)/4,ch=(height-35F)/2;
        int first=(page-5)*8;
        for(int i=0;i<8&&first+i<cast.size();i++){
            var row=cast.get(first+i);String name=row.get("name").getAsString();float cx=8+(i%4+.5F)*cw,top=28+(i/4)*ch;
            float scale=Math.min(cw*.32F,ch*.42F);var label=font.split(Component.literal(name.replace("literary_","").replace("nightclub_","club_")),(int)cw-8);for(int line=0;line<Math.min(2,label.size());line++)g.drawString(font,label.get(line),(int)cx-font.width(label.get(line))/2,(int)(top+ch-20)+line*9,0xffe0dacb,false);g.flush();
            for(int view=0;view<2;view++){
                draw(g,model(row),texture(name),cx+(view==0?-.23F:.23F)*cw,top+ch*.47F,cw*.44F,ch*.85F,view==0?165:20,0);
            }
        }
    }
    private void funeral(GuiGraphics g){
        var mc=Minecraft.getInstance();var p=g.pose();var out=mc.renderBuffers().bufferSource();float column=width/4F;
        String[] labels={"Peabody & Sons","Clasped hands","Hand to face","Hand over heart"};
        for(int i=0;i<4;i++){float x=(i+.5F)*column;g.drawCenteredString(font,labels[i],(int)x,height-26,0xffe0dacb);g.flush();
            if(i==0){p.pushPose();p.translate(x,height*.77F,180);float scale=Math.min(column*.72F,height*.34F);p.scale(scale,-scale,scale);p.mulPose(Axis.YP.rotationDegrees(-12));p.translate(-.5,0,-.5);
                mc.getBlockRenderer().renderSingleBlock(HarriganFinishBlock.of(HarriganFinishBlock.Kind.PLAQUE),p,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);out.endBatch();p.popPose();}
            else{var model=new HouseHumanRenderers.HarriganModel(mc.getEntityModels().bakeLayer(HouseHumanRenderers.HARRIGAN_LAYER));model.preview(i+3);draw(g,model,HouseHumanRenderers.mourner(i-1),x,height*.47F,column*.86F,height*.74F,165,0);}
        }
    }
    static void draw(GuiGraphics g,EntityModel<?> model,ResourceLocation skin,float cx,float cy,float width,float height,float yaw,float pitch){
        var p=g.pose();var out=Minecraft.getInstance().renderBuffers().bufferSource();var sample=new PoseStack();sample.mulPose(Axis.YP.rotationDegrees(yaw));sample.mulPose(Axis.XP.rotationDegrees(pitch));
        var bounds=new Bounds();model.renderToBuffer(sample,bounds,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
        if(model instanceof GoatmanFigureModel<?> goat)GoatmanHorns.render(goat,sample,bounds,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        float scale=Math.min(width/Math.max(.01F,bounds.x1-bounds.x0),height/Math.max(.01F,bounds.y1-bounds.y0));
        // 0.4.480: the screen's own space is the mirror of the world's (its y runs down), so a body drawn straight into it is seen
        // as in a mirror: a number on a jersey read backwards here and the right way round in the game. Turned over across x, the
        // sheet shows what the game shows.
        p.pushPose();p.translate(cx,cy,180);p.scale(-scale,scale,scale);p.translate(-(bounds.x0+bounds.x1)/2,-(bounds.y0+bounds.y1)/2,0);p.mulPose(Axis.YP.rotationDegrees(yaw));p.mulPose(Axis.XP.rotationDegrees(pitch));
        // 0.4.679: each person in their own build (CastBuilds), sized from the common build's bounds, so a tall or broad person reads
        // taller or broader than their neighbours on the sheet, as in the game.
        var built=CastBuilds.apply(model,skin,false,p);
        model.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(skin)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
        CastBuilds.restore(built);
        if(model instanceof GoatmanFigureModel<?> goat)GoatmanHorns.render(goat,p,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        if(skin.getPath().endsWith("literary_snow_rabbit.png"))HolyRabbitRenderer.markings(Minecraft.getInstance().getEntityModels().bakeLayer(HolyRabbitRenderer.MARKS),false,0,0,p,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        out.endBatch();p.popPose();
    }
    private void creatures(GuiGraphics g,int sheet){
        var mc=Minecraft.getInstance();float cw=(width-16F)/4,ch=(height-35F)/2;
        String[] names={"Mother / 0","Mother / 7","Mother / 15","Pekingese","Clap girl","Goatman","Silent heave","Minotaur","Wounded","Released","Vulture / glide","Vulture / flap","Elk","Wounded elk","Skinned remains","Slaney"};
        for(int i=0;i<8;i++){
            int n=sheet*8+i;EntityModel<?> model;ResourceLocation skin;
            if(n<3){int stage=n==0?0:n==1?7:15;var m=new MotherModel(mc.getEntityModels().bakeLayer(MotherModel.LAYER));m.pose(stage/15F,false,0,0,0,0,0);model=m;skin=texture("mother_of_strays"+(stage==0?"":"_"+stage));}
            else if(n==3){model=new MotherPekingeseModel(mc.getEntityModels().bakeLayer(MotherPekingeseModel.LAYER));skin=texture("mother_pekingese");}
            else if(n==4){var m=new ClapGhostModel(mc.getEntityModels().bakeLayer(ClapGhostModel.LAYER));m.pose(0,0);model=m;skin=texture("clap_ghost_girl");}
            else if(n==5||n==6){var m=new GoatmanFigureModel<>(mc.getEntityModels().bakeLayer(GoatmanFigureModel.LAYER));m.pose(0,0,0,n==6,0,0);model=m;skin=texture("goatman");}
            else if(n<10){var m=new MinotaurModel(mc.getEntityModels().bakeLayer(MinotaurModel.LAYER));m.pose(n==7?MinotaurEntity.WATCHING:n==8?MinotaurEntity.WOUNDED:MinotaurEntity.RELEASED,0,0,0,0,0);model=m;skin=FinaleClientEvents.SKIN;}
            else if(n<12){var m=new NovelCreatureRenderers.VultureModel(mc.getEntityModels().bakeLayer(NovelCreatureRenderers.VULTURE));m.preview(n==10?70:3);model=m;skin=NovelCreatureRenderers.VULTURE_SKIN;}
            else if(n<15){var m=new LiteraryRenderers.ElkModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.ELK));if(n==14)m.dead(2,4);model=m;skin=texture(n==12?"literary_elk":n==13?"literary_elk_wounded":"literary_elk_carcass_skinned");}
            else{var m=new RabbitModel<>(mc.getEntityModels().bakeLayer(ModelLayers.RABBIT));m.young=false;model=m;skin=texture("literary_snow_rabbit");}
            float cx=8+(i%4+.5F)*cw,top=28+(i/4)*ch;
            g.drawCenteredString(font,names[n],(int)cx,(int)(top+ch-10),0xffe0dacb);g.flush();draw(g,model,skin,cx,top+ch*.45F,cw*.86F,ch*.8F,155,-8);
        }
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(Boolean.getBoolean("the_oldest_house.characterArtSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new CharacterArtVisualProof());}}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof CharacterArtVisualProof proof)||++proof.frames<8)return;
        var dir=Path.of("../build/font-smoke");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(String.format(java.util.Locale.ROOT,"native-character-art-%02d.png",proof.page)));}
        if(++proof.page<7+(proof.cast.size()+7)/8+CAST_PAGES+1){proof.frames=0;return;}
        Files.writeString(dir.resolve("character-art-passed.txt"),proof.cast.size()+" human skins on production layers, front and back; native coffin/pillow and three close views, seated original, bounded corpse vertices, joint and renderer-reuse reset checks. Existing character-phase views cover all sixteen Mother stages, witch attacks, cloth girl and earlier creature views. Drisking is included on its production humanoid layer. These are staged mesh/UV views, not uninterrupted ordinary playthroughs.\n");
        TheOldestHouse.LOGGER.info("CHARACTER ART CHECK PASSED: {} human sheets and native coffin bounds",proof.cast.size());
        if(Boolean.getBoolean("the_oldest_house.characterArtSmoke"))mc.stop();else mc.setScreen(new ShallowsVisualProof());
    }
}
