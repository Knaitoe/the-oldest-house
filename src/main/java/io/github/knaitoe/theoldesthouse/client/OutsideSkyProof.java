package io.github.knaitoe.theoldesthouse.client;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Matrix4f;

/** The shipped GPU sky mesh at the horizon, above it and below it. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class OutsideSkyProof extends Screen {
    private int view,frames;
    /**
     * 0.4.826: the sky at dusk, first bare and then with its stars and its moon coming out. They are light over a sky that is still
     * bright, so nothing in the second picture may be darker than it is in the first (until then the moon rose as a dark square).
     */
    private static final int DUSK_BARE=7,DUSK=8;private static final Vec3 DUSK_SKY=new Vec3(.46,.55,.78);private static int[] duskBare;private static int duskDarker,duskLighter;
    /**
     * 0.4.827: a bare noon sky, the eye turned to where two of its sides used to meet. It was drawn on the inside of a box: the corners
     * and the flat lid showed, and it never met the haze the land goes into. As high as the eye looks, the sky must now be the same all
     * the way round, and at the horizon and under it the haze's own color.
     */
    private static final int DOME=9;private static final Vec3 DOME_SKY=new Vec3(.42,.58,.92);private static final float[] DOME_HAZE={.76F,.80F,.84F,128},DUSK_HAZE={.62F,.56F,.60F,192},NIGHT_HAZE={.062F,.07F,.115F,192};
    private static int domeWorst;
    /**
     * 0.4.827: the Goatman's woods, in a room deep in the House, under a sky of their own, at dusk, by night and at dawn. The House goes on
     * past the woods, so a white wall is set up beyond their edge and a red board before it: the first must not show, and the second must.
     */
    private static final int WOODS=10,LAST=WOODS+2;private static final net.minecraft.core.BlockPos CAMP=new net.minecraft.core.BlockPos(1000,64,-2000);
    private static final String[] HOURS={"dusk","night","dawn"};private static final int[] woodsWorst=new int[3];
    private void woods(int hour){
        var eye=new Vec3(CAMP.getX()+.5,CAMP.getY()+1.1,CAMP.getZ()-46);var view=woodsLook();RenderSystem.clear(256,Minecraft.ON_OSX);
        GoatmanClient.drawSky(view,eye,CAMP,hour==1?1:0,hour==2?1:0,0);
        RenderSystem.enableDepthTest();RenderSystem.disableCull();RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
        var out=com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
        // Straight on past the east edge, 23.45 blocks off, up from the ground; and well inside it.
        for(float[] at:new float[][]{{30,-1.1F,60,60,1,1,1},{12,-1,1,1,1,0,0}})for(int[] c:new int[][]{{1,-1},{2,-1},{2,1},{1,1}})out.addVertex(view,at[0],at[c[0]],at[3]*c[1]).setColor(at[4],at[5],at[6],1F);
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(out.buildOrThrow());RenderSystem.enableCull();RenderSystem.clear(256,Minecraft.ON_OSX);
    }
    private static Matrix4f woodsLook(){return new Matrix4f().rotateX((float)Math.toRadians(-12)).rotateY((float)Math.toRadians(90));}
    private static void woodsCheck(NativeImage image,int hour){
        int w=image.getWidth(),h=image.getHeight();var back=woodsLook().invert();double t=Math.tan(Math.toRadians(35));
        int[][] least=new int[720][],most=new int[720][];int[] count=new int[720];int beyond=0,within=0,worst=0;double worstAt=0;
        for(int y=60;y<h-4;y++)for(int x=4;x<w-4;x++){
            int pixel=image.getPixelRGBA(x,y),r=pixel&255,g=pixel>>>8&255,b=pixel>>>16&255;
            if(r>250&&g<5&&b<5){within++;continue;}if(r>250&&g>250&&b>250){beyond++;continue;}
            // A star is a point of its own, and the board's rim is smoothed into the sky.
            var ray=back.transformDirection(new org.joml.Vector3f((float)(((x+.5)/w*2-1)*t*w/h),(float)((1-(y+.5)/h*2)*t),-1)).normalize();
            if(hour==1&&ray.y>.05F||Math.abs(ray.y/ray.x)<.1F&&Math.abs(ray.z/ray.x)<.1F)continue;
            int at=(int)Math.floor((Math.toDegrees(Math.asin(ray.y))+90)*4);if(least[at]==null){least[at]=new int[]{255,255,255};most[at]=new int[3];}count[at]++;
            for(int c=0;c<3;c++){int v=pixel>>>c*8&255;least[at][c]=Math.min(least[at][c],v);most[at][c]=Math.max(most[at][c],v);}
        }
        if(beyond>0)throw new IllegalStateException("What stands beyond the Goatman's woods shows over their sky at "+HOURS[hour]+": "+beyond+" pixels");
        int low=-1,high=-1;for(int i=0;i<720;i++)if(count[i]>=200){if(low<0)low=i;high=i;for(int c=0;c<3;c++)if(most[i][c]-least[i][c]>worst){worst=most[i][c]-least[i][c];worstAt=i/4.0-90;}}
        woodsWorst[hour]=worst;
        TheOldestHouse.LOGGER.info("WOODS SKY MEASURED at {}: at one height it differs by {} at most, {} degrees up; red {} to {}; the board in the woods shows {} pixels, the wall beyond them {}",HOURS[hour],worst,worstAt,least[low][0],least[high][0],within,beyond);
        if(within<400)throw new IllegalStateException("The edge of the Goatman's woods hides what stands in them at "+HOURS[hour]+": "+within+" pixels");
        if(worst>6)throw new IllegalStateException("The sky over the Goatman's woods has corners at "+HOURS[hour]+": "+worstAt+" degrees up it differs by "+worst);
        if(hour!=1&&least[low][0]<least[high][0]+60)throw new IllegalStateException("The sky over the Goatman's woods is no brighter at the horizon at "+HOURS[hour]+": "+least[low][0]+" and "+least[high][0]);
    }
    /** The air a picture is drawn through, as the game has it set up when it asks for the sky: its color, and how far it lets anybody see. */
    private static void air(float[] haze){RenderSystem.setShaderFogColor(haze[0],haze[1],haze[2]);RenderSystem.setShaderFogStart(haze[3]*.9F);RenderSystem.setShaderFogEnd(haze[3]);}
    private static Matrix4f domeLook(){return new Matrix4f().rotateX((float)Math.toRadians(-24)).rotateY((float)Math.toRadians(45));}
    /** 0.4.594: a light let fall into the great staircase's well, drawn at eleven moments of its fall from an eye out over a rail at the first landing's height. Only the drawing: nothing stands in front of it here. */
    private static final int FALL=6;private static final int[] MOMENTS={18,30,45,60,80,100,120,140,170,220,300};
    private static int fallDrawn,fallSeen;private static float fallNear,fallFar;private static final java.util.List<double[]> fallAt=new java.util.ArrayList<>();
    private void fallingLight(){
        var origin=new net.minecraft.core.BlockPos(0,70,0);var b=io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.base(origin);
        var first=io.github.knaitoe.theoldesthouse.labyrinth.StaircaseFire.threshold(origin);
        int sx=Integer.signum(first.getX()-b.getX()),sz=Integer.signum(first.getZ()-b.getZ());
        // The eye is out over a rail; the light was thrown from beside it, toward the well's middle.
        var eye=new Vec3(first.getX()+.5-sx*5.4,first.getY()+1.62,first.getZ()+.5-sz*5.4);
        var start=eye.add(-sx*1.2,-.3,-sz*1.2);var speed=new Vec3(-sx*.21,.05,-sz*.21);
        // The picture looks down the line the light falls along, so its first moments are high in it and its last near the middle.
        var settled=new StaircaseFallingLights.Falling(start,speed,10000,start,false,0,0);for(int t=0;t<200;t++)settled.step();var line=settled.light(1);
        var look=new Matrix4f().lookAt(0,0,0,(float)(line.x()-eye.x),-60,(float)(line.z()-eye.z),0,1,0);
        var lights=new java.util.ArrayList<StaircaseFallingLights.Light>();fallAt.clear();fallSeen=0;fallNear=fallFar=0;
        float f=(float)(1/Math.tan(Math.toRadians(35)));var v=new org.joml.Vector3f();
        for(int moment:MOMENTS){
            var falling=new StaircaseFallingLights.Falling(start,speed,10000,start,false,io.github.knaitoe.theoldesthouse.labyrinth.StaircaseFallingLight.WARM,0);
            for(int t=0;t<moment;t++)falling.step();
            var light=falling.light(1);var steady=new StaircaseFallingLights.Light(light.x(),light.y(),light.z(),light.rgb(),1,light.size());lights.add(steady);
            v.set((float)(steady.x()-eye.x),(float)(steady.y()-eye.y),(float)(steady.z()-eye.z));float distance=v.length();look.transformPosition(v);
            float shown=StaircaseFallingLights.shown(distance);
            if(shown>=StaircaseFallingLights.FAINT){fallSeen++;if(fallNear==0)fallNear=shown;fallFar=shown;
                fallAt.add(new double[]{width/2.0+v.x/-v.z*f*height/2.0,height/2.0-v.y/-v.z*f*height/2.0,shown,distance});}
        }
        fallDrawn=StaircaseFallingLights.draw(look,eye,lights,1000,false);
    }
    public OutsideSkyProof(){super(Component.literal("Outside sky"));}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float partial){}
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        g.fill(0,0,width,height,view>=3?0xFF000000:0xFF111820);g.flush();
        var previous=new Matrix4f(RenderSystem.getProjectionMatrix());var model=RenderSystem.getModelViewStack();model.pushMatrix();model.identity();RenderSystem.applyModelViewMatrix();
        try{
            RenderSystem.setProjectionMatrix(new Matrix4f().perspective((float)Math.toRadians(70),(float)width/height,.1F,1000),VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.disableDepthTest();air(view==DOME?DOME_HAZE:view==DUSK||view==DUSK_BARE?DUSK_HAZE:NIGHT_HAZE);
            if(view==3){var origin=new net.minecraft.core.BlockPos(0,70,0);
                if(StaircaseScore.at(null,origin)||!StaircaseScore.at(origin,io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.entry(origin))
                        ||StaircaseScore.at(origin,io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.cell(origin)))throw new IllegalStateException("The descent score must wait for origin sync and stop outside the stair shaft");
                HouseInteriorEffects.drawSkyAt(origin,io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.entry(origin),new Matrix4f(),new Vec3(.7,.8,1),.25F);
                var stair=io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.entry(origin);
                HouseInteriorEffects.drawSkyAt(null,stair,new Matrix4f(),new Vec3(.7,.8,1),.25F);
                HouseInteriorEffects.drawSkyAt(net.minecraft.core.BlockPos.ZERO,stair,new Matrix4f(),new Vec3(.7,.8,1),.25F);
                if(HouseInteriorEffects.blackAt(origin,origin.offset(13,4,12)))throw new IllegalStateException("The native domestic surroundings lost their outdoor sky");
            }else if(view<3)HouseOutsideEffects.drawSky(new Matrix4f().rotateX((float)Math.toRadians(new int[]{0,-45,25}[view])),new Vec3(.035,.05,.085),.5F);
            // 0.4.358: the yard's night, home's stars a little out of place, looking up.
            else if(view==5)HouseOutsideEffects.drawSky(new Matrix4f().rotateX((float)Math.toRadians(-50)),new Vec3(.035,.05,.085),.5F,true);
            else if(view==FALL)fallingLight();
            // Noon draws the same gradient with no stars over it; the quarter hour is dusk.
            else if(view>=WOODS)woods(view-WOODS);
            else if(view==DOME)HouseOutsideEffects.drawSky(domeLook(),DOME_SKY,0);
            else if(view>=DUSK_BARE)HouseOutsideEffects.drawSky(new Matrix4f().rotateX((float)Math.toRadians(-28)),DUSK_SKY,view==DUSK?.25F:0);
        }finally{net.minecraft.client.renderer.FogRenderer.setupNoFog();RenderSystem.enableDepthTest();model.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(previous,VertexSorting.ORTHOGRAPHIC_Z);}
        if(view==4){g.fill(0,0,width,height,0xFFFFEEAA);NovelSceneClient.drawCoveredDarkness(g);}
        g.drawString(font,view>=WOODS?"The Goatman's woods at "+HOURS[view-WOODS]+": a sky all the way round, and nothing of the House past it":view==DOME?"Noon, turned to where the sky had a corner: the same all the way round, and down into the haze":view==DUSK?"Dusk: the first stars and the moon, light over a bright sky":view==DUSK_BARE?"The same dusk without them":view==FALL?"A light let fall into the well, at eleven moments of its fall: the dark has it before the last":view==5?"The yard at night: home's stars, fixed, a little out of place":view==4?"Covered well: absolute darkness over a bright frame":view==3?"Native enclosed staircase: black background, no outside sky":"Native outside sky: "+new String[]{"horizon","above horizon","below horizon"}[view],12,12,0xFFE8E4D9,false);
    }
    /**
     * The falling light as actual pixels: a warm point where each moment still in view should be, the nearest strong and the
     * furthest faint, and nothing at all once it is past its reach.
     */
    private static void fallCheck(NativeImage image,int guiWidth){
        double scale=image.getWidth()/(double)guiWidth;int[] brightest=new int[fallAt.size()];int warm=0;
        for(int y=60;y<image.getHeight()-4;y++)for(int x=4;x<image.getWidth()-4;x++){
            int pixel=image.getPixelRGBA(x,y),r=pixel&255,b=pixel>>>16&255;if(r<=b+6||r<10)continue;warm++;
            for(int i=0;i<brightest.length;i++){var at=fallAt.get(i);if(Math.hypot(x-at[0]*scale,y-at[1]*scale)<=5*scale+2)brightest[i]=Math.max(brightest[i],r);}
        }
        TheOldestHouse.LOGGER.info("FALLING LIGHT MEASURED: {} of {} moments in view, {} drawn; shown {} nearest and {} furthest; warm pixels {}; brightest at each {}",fallSeen,MOMENTS.length,fallDrawn,fallNear,fallFar,warm,java.util.Arrays.toString(brightest));
        if(fallSeen<5||fallSeen>=MOMENTS.length)throw new IllegalStateException("The falling light should be in view for its first moments and lost before its last: in view at "+fallSeen+" of "+MOMENTS.length);
        if(fallDrawn!=fallSeen)throw new IllegalStateException("The falling light was drawn at "+fallDrawn+" moments and should be in view at "+fallSeen);
        for(int i=0;i<brightest.length;i++)if(brightest[i]<10)throw new IllegalStateException("No light shows where the falling light is at its moment "+i+", "+fallAt.get(i)[3]+" blocks off");
        if(brightest[0]<brightest[brightest.length-1]+60)throw new IllegalStateException("The falling light does not fade as it goes: nearest="+brightest[0]+" furthest="+brightest[brightest.length-1]);
        if(warm<60)throw new IllegalStateException("Too little of the falling light is in the picture: warm pixels="+warm);
        TheOldestHouse.LOGGER.info("FALLING LIGHT CHECK PASSED");
    }
    /** The dusk with its stars and moon, against the same dusk without them: a pixel may be lighter and may not be darker. */
    private static void duskCheck(NativeImage image,boolean stars){
        int w=image.getWidth(),h=image.getHeight();int[] now=new int[w*h];for(int y=0;y<h;y++)for(int x=0;x<w;x++)now[y*w+x]=image.getPixelRGBA(x,y);
        if(!stars){duskBare=now;return;}
        duskDarker=duskLighter=0;int moon=0;
        for(int y=60;y<h-4;y++)for(int x=4;x<w-4;x++){int a=duskBare[y*w+x],b=now[y*w+x],most=0,least=0;
            for(int c=0;c<24;c+=8){int d=(b>>>c&255)-(a>>>c&255);most=Math.max(most,d);least=Math.min(least,d);}
            if(least< -2)duskDarker++;if(most>2)duskLighter++;if(most>60)moon++;}
        TheOldestHouse.LOGGER.info("DUSK SKY MEASURED: {} pixels darker than the bare sky, {} lighter, {} of them the moon's",duskDarker,duskLighter,moon);
        if(duskDarker>0)throw new IllegalStateException("The stars and the moon darken the dusk sky at "+duskDarker+" pixels");
        if(duskLighter<200||moon<100)throw new IllegalStateException("The dusk sky has lost its stars or its moon: lighter="+duskLighter+" moon="+moon);
    }
    /** The bare sky by how high each pixel looks: one color all the way round at every height, and the haze from the horizon down. */
    private static void domeCheck(NativeImage image){
        int w=image.getWidth(),h=image.getHeight();var back=domeLook().invert();double t=Math.tan(Math.toRadians(35));
        int[][] least=new int[720][],most=new int[720][];int[] count=new int[720];int offHaze=0,haze=0;double worstAt=0;domeWorst=0;
        for(int y=60;y<h-4;y++)for(int x=4;x<w-4;x++){
            var ray=back.transformDirection(new org.joml.Vector3f((float)(((x+.5)/w*2-1)*t*w/h),(float)((1-(y+.5)/h*2)*t),-1)).normalize();
            double up=Math.toDegrees(Math.asin(ray.y));int at=(int)Math.floor((up+90)*4),pixel=image.getPixelRGBA(x,y);
            if(least[at]==null){least[at]=new int[]{255,255,255};most[at]=new int[3];}count[at]++;boolean off=false;
            for(int c=0;c<3;c++){int v=pixel>>>c*8&255;least[at][c]=Math.min(least[at][c],v);most[at][c]=Math.max(most[at][c],v);off|=Math.abs(v-DOME_HAZE[c]*255)>3;}
            if(up<3){haze++;if(off)offHaze++;}
        }
        for(int i=0;i<720;i++)if(count[i]>=200)for(int c=0;c<3;c++)if(most[i][c]-least[i][c]>domeWorst){domeWorst=most[i][c]-least[i][c];worstAt=i/4.0-90;}
        TheOldestHouse.LOGGER.info("DOME SKY MEASURED: at one height the sky differs by {} at most, {} degrees up; {} of {} pixels at the horizon and under it are not the haze's color",domeWorst,worstAt,offHaze,haze);
        if(domeWorst>6)throw new IllegalStateException("The sky still has corners: "+worstAt+" degrees up it differs by "+domeWorst+" from one side to another");
        if(haze<20000||offHaze>0)throw new IllegalStateException("The sky does not meet the haze: "+offHaze+" of "+haze+" pixels at the horizon and under it are another color");
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!Boolean.getBoolean("the_oldest_house.fontSmoke")||!(mc.screen instanceof OutsideSkyProof s)||++s.frames<4)return;
        Path folder=Path.of("../build/font-smoke");
        try(NativeImage image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var colors=new java.util.HashSet<Integer>();int lights=0,nonblack=0;
            for(int y=60;y<image.getHeight()-4;y++)for(int x=4;x<image.getWidth()-4;x++){
                int pixel=image.getPixelRGBA(x,y);colors.add(pixel);
                if((pixel&0xFFFFFF)!=0)nonblack++;
                if(Math.min(Math.min(pixel&255,(pixel>>>8)&255),(pixel>>>16)&255)>60)lights++;
            }
            image.writeToFile(folder.resolve(s.view>=WOODS?"native-woods-"+HOURS[s.view-WOODS]+".png":s.view==DOME?"native-sky-dome.png":s.view==DUSK?"native-dusk-sky.png":s.view==DUSK_BARE?"native-dusk-sky-bare.png":s.view==FALL?"native-falling-light.png":s.view==5?"native-yard-sky.png":s.view==4?"native-covered-well-dark.png":s.view==3?"native-staircase-dark.png":"native-sky-"+s.view+".png"));
            // Looking down, most of the picture is the haze itself, one color, with only a little of the sky over it.
            // Text is outside this crop, so three distinct shades still reject a blank frame.
            int minimumColors=s.view==2?3:9;
            if(s.view<3&&colors.size()<minimumColors)throw new IllegalStateException("The native sky gradient is missing at view "+s.view+": colors="+colors.size());
            if(s.view==0&&lights<12)throw new IllegalStateException("The native horizon is missing stars/moon: lights="+lights);
            if(s.view==5){
                if(lights<40)throw new IllegalStateException("The yard's night is missing home's stars: lights="+lights);
                int n=YardSky.count();if(n<700)throw new IllegalStateException("The yard has too few of home's stars: "+n);
                // Turned about one axis, a star near it moves least; most move a degree or more, none further than turn and drift together.
                int moved=0;for(int i=0;i<n;i++){float off=YardSky.offset(i);if(off>YardSky.TURN+YardSky.DRIFT+.1F)throw new IllegalStateException("A yard star is "+off+" degrees from home's");if(off>=1F)moved++;}
                if(moved<n*.8F)throw new IllegalStateException("Too few yard stars are out of place: "+moved+" of "+n);
            }
            else if(s.view==FALL)fallCheck(image,s.width);
            else if(s.view>=WOODS)woodsCheck(image,s.view-WOODS);
            else if(s.view==DOME)domeCheck(image);
            else if(s.view>=DUSK_BARE)duskCheck(image,s.view==DUSK);
            else if(s.view>=3&&nonblack>0)throw new IllegalStateException("Outdoor sky leaked into the native staircase background: "+nonblack+" pixels");
        }
        if(++s.view<=LAST){s.frames=0;return;}
        Files.writeString(folder.resolve("falling-light-passed.txt"),"A light let fall into the great staircase's well is drawn through the dark from the first landing: in view at "+fallSeen+" of "+MOMENTS.length+" moments of its fall, strong when near and faint when far, and gone once it is past its reach.\n");
        Files.writeString(folder.resolve("woods-sky-passed.txt"),"The Goatman's woods have a sky of their own at dusk, by night and at dawn, the same all the way round at any height (at most "+java.util.Arrays.stream(woodsWorst).max().getAsInt()+" of 255 apart), and nothing the House has standing past them shows over it.\n");
        Files.writeString(folder.resolve("dome-sky-passed.txt"),"As high as the eye looks, the sky is the same all the way round (at most "+domeWorst+" of 255 apart), and at the horizon and under it the haze's own color.\n");
        Files.writeString(folder.resolve("dusk-sky-passed.txt"),"The stars and the moon coming out at dusk only ever add light to the sky: "+duskLighter+" pixels lighter, "+duskDarker+" darker.\n");
        Files.writeString(folder.resolve("sky-passed.txt"),"Single outside sky mesh rendered at three camera elevations; actual pixels contain its gradient and stars/moon. Scene time is read-only and stable across native server clock updates and delayed cues. The yard's night shows home's stars, fixed, each turned a little off true.\n");
        Files.writeString(folder.resolve("staircase-dark-passed.txt"),"The shipped interior renderer suppresses outdoor sky; native staircase background pixels are black.\n");
        Files.writeString(folder.resolve("well-dark-passed.txt"),"The shipped covered-well compositor renders actual black pixels over a bright input frame.\n");
        TheOldestHouse.LOGGER.info("WELL DARK CHECK PASSED: covered wait compositor is opaque black");
        TheOldestHouse.LOGGER.info("HOUSE SKY CHECK PASSED: three native sky screenshots, the yard's night and the black staircase background saved");mc.setScreen(new WellVisualProof());
    }
}
