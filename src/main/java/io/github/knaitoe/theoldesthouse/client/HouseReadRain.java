package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadLakeside;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRemainingRooms;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSites;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.LiquidBlock;

/**
 * 0.4.842 (docs/QUIET_ROOMS_0_4_842.md): the rain round the boat shelter. It had been a sound, and a drop now and then beside the rails. The game's
 * own rain falls within ten blocks of the eye at most, five on fast graphics, and one spot lights the whole fall of it: over a lake at night that is a
 * bright curtain round the reader with nothing behind it. This rain falls on all of the lake, thinner the farther off it is, and paler where the lamps
 * reach it. It ends on whatever lies highest under it, so none comes through the roof, and it runs off the eaves.
 */
final class HouseReadRain {
    private static final ResourceLocation PICTURE=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/environment/lake_rain.png"),
            LANDING=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/environment/lake_rings.png");
    private static final int X0=HouseReadLakeside.WEST+1,Z0=HouseReadLakeside.FAR+1,W=HouseReadLakeside.EAST-X0,D=HouseReadLakeside.NEAR-Z0,SKY=HouseReadLakeside.SKY,FLOOR=HouseReadLakeside.LOW;
    /** The heights at which the light in a column is looked at. The rain between two of them goes from the one to the other. */
    private static final int[] AT={-1,3,7,11,SKY-1};
    private static final float[] TOP=new float[W*D];private static final byte[] LIT=new byte[W*D*AT.length];private static final boolean[] WET=new boolean[W*D];
    private static BlockPos base;private static int row;
    /** Whether the pail is there to catch what comes through the roof. A shelter from before 0.4.842 has a tight one. */
    private static boolean leaks;
    private HouseReadRain(){}

    /** The room's own corner of the world while this reader is in it, with the lake as it lies there read in; nothing anywhere else. */
    private static BlockPos here(ClientLevel level){
        if(HouseReadClient.room()!=HouseReadSites.Room.SHELTER){base=null;return null;}
        var b=HouseReadClient.base(HouseReadSites.Room.SHELTER);if(!b.equals(base)){base=b;leaks=pail(level,b);for(int x=0;x<W;x++)read(level,x);}
        return b;
    }
    private static void read(ClientLevel level,int x){
        var at=new BlockPos.MutableBlockPos();
        for(int z=0;z<D;z++){
            int i=x*D+z;TOP[i]=Float.NaN;at.set(base.getX()+X0+x,base.getY(),base.getZ()+Z0+z);if(!level.hasChunkAt(at))continue;
            for(int y=SKY-1;y>FLOOR;y--){at.setY(base.getY()+y);var s=level.getBlockState(at);if(!s.blocksMotion()&&s.getFluidState().isEmpty())continue;
                TOP[i]=y+(float)Math.max(s.getCollisionShape(level,at).max(Direction.Axis.Y),s.getFluidState().getHeight(level,at));WET[i]=s.getBlock() instanceof LiquidBlock;break;}
            for(int k=0;k<AT.length;k++){at.setY(base.getY()+AT[k]);LIT[i*AT.length+k]=(byte)level.getBrightness(LightLayer.BLOCK,at);}
        }
    }
    private static boolean pail(ClientLevel level,BlockPos b){return HouseReadDeckBlock.is(level.getBlockState(b.offset(HouseReadRemainingRooms.PAIL_AT)),HouseReadDeckBlock.Kind.PAIL);}
    private static int hash(int x,int z){int h=x*374761393+z*668265263;h=(h^h>>>13)*1274126177;return h^h>>>16;}
    /** How pale the rain is under this much light: a gray that can be told from the night, up to white beside a lamp. */
    private static float pale(float light){return .3f+.05f*light;}

    static boolean draw(ClientLevel level,int ticks,float partial,LightTexture light,double camX,double camY,double camZ){
        var b=here(level);if(b==null)return false;
        int reach=Minecraft.useFancyGraphics()?26:15;double ex=camX-b.getX(),ey=camY-b.getY(),ez=camZ-b.getZ();int cx=Mth.floor(ex),cz=Mth.floor(ez);
        light.turnOnLightLayer();RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.enableDepthTest();RenderSystem.depthMask(Minecraft.useShaderTransparency());
        RenderSystem.setShader(GameRenderer::getParticleShader);RenderSystem.setShaderTexture(0,PICTURE);
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.PARTICLE);
        for(int z=Math.max(Z0,cz-reach);z<Math.min(Z0+D,cz+reach+1);z++)for(int x=Math.max(X0,cx-reach);x<Math.min(X0+W,cx+reach+1);x++){
            int i=(x-X0)*D+z-Z0,h=hash(x,z);double dx=x+.5-ex,dz=z+.5-ez,far=Math.sqrt(dx*dx+dz*dz);
            // Every column close by, half of them farther off and a quarter beyond that: seen from here they stand one behind the other.
            if(far>=reach||far<.6||far>8&&(h&1)!=0||far>15&&(h&2)!=0)continue;
            float top=TOP[i];if(Float.isNaN(top)||top>=SKY)continue;
            float speed=(3+(h>>>8&255)/255f)/32,fall=-((ticks&131071)+(h&255)+partial)*speed%32,near=(float)(1-far*far/(reach*reach));
            float wide=(float)(-dz/far*.5),deep=(float)(dx/far*.5),mx=(float)dx,mz=(float)dz,low=top;
            for(int k=0;k<AT.length&&low<SKY;k++){
                float high=k==AT.length-1?SKY:AT[k+1];if(high<=low)continue;
                float under=pale(at(i,low)),over=pale(at(i,high));
                vertex(out,mx-wide,(float)(high-ey),mz-deep,0,-high*.25f+fall,over,near);vertex(out,mx+wide,(float)(high-ey),mz+deep,1,-high*.25f+fall,over,near);
                vertex(out,mx+wide,(float)(low-ey),mz+deep,1,-low*.25f+fall,under,near);vertex(out,mx-wide,(float)(low-ey),mz-deep,0,-low*.25f+fall,under,near);
                low=high;
            }
        }
        finish(out);RenderSystem.setShaderTexture(0,LANDING);out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.PARTICLE);landing(out,ticks,partial,ex,ey,ez);finish(out);
        RenderSystem.enableCull();RenderSystem.disableBlend();light.turnOffLightLayer();return true;
    }
    private static void finish(BufferBuilder out){var drawn=out.build();if(drawn!=null)BufferUploader.drawWithShader(drawn);}
    private static void vertex(BufferBuilder out,float x,float y,float z,float u,float v,float pale,float alpha){out.addVertex(x,y,z).setUv(u,v).setColor(pale,pale,pale,alpha).setLight(LightTexture.FULL_BRIGHT);}
    /** The light in a column at one height, between the two heights it was looked at. */
    private static float at(int i,float y){
        int k=0;while(k<AT.length-2&&y>AT[k+1])k++;float part=Mth.clamp((y-AT[k])/(AT[k+1]-AT[k]),0,1);return Mth.lerp(part,LIT[i*AT.length+k],LIT[i*AT.length+k+1]);
    }

    /**
     * What the rain does where it lands: rings that widen on the lake, small crowns on boards, rails and earth, and water that runs off the eaves in
     * lines and through one leak in the roof into the pail under it. All of it is worked out from the clock, so nothing has to be kept.
     */
    private static void landing(BufferBuilder out,int ticks,float partial,double ex,double ey,double ez){
        int cx=Mth.floor(ex),cz=Mth.floor(ez),reach=14;
        for(int z=Math.max(Z0,cz-reach);z<Math.min(Z0+D,cz+reach+1);z++)for(int x=Math.max(X0,cx-reach);x<Math.min(X0+W,cx+reach+1);x++){
            int i=(x-X0)*D+z-Z0;float top=TOP[i];if(Float.isNaN(top)||top>ey+.8)continue;
            double far=Math.hypot(x+.5-ex,z+.5-ez);if(far>=reach)continue;float near=(float)(1-far*far/(reach*reach));boolean lake=WET[i];
            for(int slot=0;slot<(lake?2:1);slot++){
                int own=hash(x*2+slot,z),period=24+(own>>>4&7);int time=ticks+(own>>>8&255),turn=Math.floorDiv(time,period);float age=time-turn*period+partial;if(age>=(lake?10:5))continue;
                int h=hash(x*3+slot+turn*7919,z*5-turn);double px=x+(2+h%13)/16.,pz=z+(2+(h>>>8)%13)/16.;float pale=pale(at(i,top));
                if(lake)ring(out,(float)(px-ex),(float)(top+.02-ey),(float)(pz-ez),(int)(age/2),pale,near);
                else crown(out,(float)(px-ex),(float)(top-ey),(float)(pz-ez),age<2?5:6,pale,near*.9f);
            }
        }
        for(int z=-21;z<=4;z++)for(int side=0;side<4;side++){
            int h=hash(z*4+side,911);double x=side<2?-11.03:12.03,pz=z+(side%2==0?.27:.77);int column=(Mth.floor(x)-X0)*D+z-Z0;float top=TOP[column];if(Float.isNaN(top))continue;
            float age=(ticks+(h&255))%(27+(h>>>8)%14)+partial,down=drop(out,x-ex,6.02,ey,pz-ez,top,age,pale(at(column,2)));
            if(age>down&&age<down+(WET[column]?10:5)){if(WET[column])ring(out,(float)(x-ex),(float)(top+.02-ey),(float)(pz-ez),(int)((age-down)/2),pale(at(column,top)),1);else crown(out,(float)(x-ex),(float)(top-ey),(float)(pz-ez),age<down+2?5:6,pale(at(column,top)),.9f);}
        }
        var pail=HouseReadRemainingRooms.PAIL_AT;if(leaks)drop(out,pail.getX()+.5-ex,7.98,ey,pail.getZ()+.5-ez,pail.getY()+.5f,ticks%LEAK+partial,.8f);
    }
    /** One falling drop, from {@code from} down to {@code to}, so many ticks after it let go; how many it takes in all. */
    private static float drop(BufferBuilder out,double x,double from,double eye,double z,float to,float age,float pale){
        float down=(float)Math.sqrt(2*(from-to)/PULL);if(age>=down)return down;
        double far=Math.max(.01,Math.hypot(x,z));float wide=(float)(-z/far/44),deep=(float)(x/far/44),y=(float)(from-PULL*age*age/2-eye),high=Math.min(.5f,.12f+PULL*age*.35f);
        quad(out,(float)x-wide,(float)z-deep,(float)x+wide,(float)z+deep,y,y+high,7.25f/8,.25f,7.5f/8,.5f,pale,.6f);return down;
    }
    private static final float PULL=.05f;private static final int LEAK=46;
    private static void ring(BufferBuilder out,float x,float y,float z,int frame,float pale,float alpha){
        float u=frame/8f,U=u+.125f;vertex(out,x-.5f,y,z-.5f,u,0,pale,alpha);vertex(out,x-.5f,y,z+.5f,u,1,pale,alpha);vertex(out,x+.5f,y,z+.5f,U,1,pale,alpha);vertex(out,x+.5f,y,z-.5f,U,0,pale,alpha);
    }
    private static void crown(BufferBuilder out,float x,float y,float z,int frame,float pale,float alpha){
        double far=Math.max(.01,Math.hypot(x,z));float wide=(float)(-z/far/2),deep=(float)(x/far/2);quad(out,x-wide,z-deep,x+wide,z+deep,y,y+1,frame/8f,0,(frame+1)/8f,1,pale,alpha);
    }
    private static void quad(BufferBuilder out,float x,float z,float X,float Z,float low,float high,float u,float v,float U,float V,float pale,float alpha){
        vertex(out,x,high,z,u,v,pale,alpha);vertex(out,X,high,Z,U,v,pale,alpha);vertex(out,X,low,Z,U,V,pale,alpha);vertex(out,x,low,z,u,V,pale,alpha);
    }

    /** Keeps the table up with the lake, a few rows a tick, and lets the leak be heard. */
    static boolean tick(ClientLevel level,int ticks,Camera camera){
        var b=here(level);if(b==null)return false;
        for(int k=0;k<3;k++)read(level,row++%W);
        var pail=b.offset(HouseReadRemainingRooms.PAIL_AT);leaks=pail(level,b);
        if(leaks&&ticks%LEAK==17)level.playLocalSound(pail.getX()+.5,pail.getY()+.4,pail.getZ()+.5,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,SoundSource.BLOCKS,.35f,1.1f+level.random.nextFloat()*.2f,false);
        return true;
    }
}
