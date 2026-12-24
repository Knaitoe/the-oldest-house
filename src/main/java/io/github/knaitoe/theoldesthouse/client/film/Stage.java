package io.github.knaitoe.theoldesthouse.client.film;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 0.4.831: a set for one shot, built of blocks and lit by what glows on it. Light goes from block to block as in the game, and is
 * smoothed over the corners of a face as there. It is built once and stands still: whatever moves is an {@link Actor}.
 */
public final class Stage {
    /** A block of the films' own: a full cube with a picture on each side. */
    public record Paint(Tex up,Tex side,Tex down,int light){public Paint(Tex all){this(all,all,all,0);}}
    /** A face: four corners as {@link Raster} wants them, with the share of its own color in the last three places, and how far lamps and sky reach each corner. */
    private record Face(Tex tex,float[] v,float[] lamps,float[] skies,int mode,float nx,float ny,float nz,boolean flat){}
    private final int x0,y0,z0,nx,ny,nz;private final Object[] cell;private final byte[] lamps,skies;private final List<Face> faces=new ArrayList<>(),glass=new ArrayList<>();
    private boolean open;private boolean built;private int grass=0x7FB04A,leaves=0x59AE30;

    public Stage(int x0,int y0,int z0,int x1,int y1,int z1){this.x0=x0;this.y0=y0;this.z0=z0;nx=x1-x0+1;ny=y1-y0+1;nz=z1-z0+1;cell=new Object[nx*ny*nz];lamps=new byte[cell.length];skies=new byte[cell.length];}
    private int i(int x,int y,int z){x-=x0;y-=y0;z-=z0;return x<0||y<0||z<0||x>=nx||y>=ny||z>=nz?-1:(y*nz+z)*nx+x;}
    public Stage set(int x,int y,int z,Object what){int i=i(x,y,z);if(i>=0)cell[i]=what instanceof Block b?b.defaultBlockState():what;return this;}
    public Stage box(int xa,int ya,int za,int xb,int yb,int zb,Object what){for(int y=Math.min(ya,yb);y<=Math.max(ya,yb);y++)for(int z=Math.min(za,zb);z<=Math.max(za,zb);z++)for(int x=Math.min(xa,xb);x<=Math.max(xa,xb);x++)set(x,y,z,what);return this;}
    public Object at(int x,int y,int z){int i=i(x,y,z);return i<0?null:cell[i];}
    /** The sky stands open over this set. */
    public Stage open(){open=true;return this;}
    public Stage green(int grass,int leaves){this.grass=grass;this.leaves=leaves;return this;}
    /** A lamp nobody sees, for a corner that would be black. */
    public Stage lamp(int x,int y,int z,int level){int i=i(x,y,z);if(i>=0)lamps[i]=(byte)Math.max(lamps[i],level);return this;}
    private static boolean solid(Object o){return o instanceof Paint||o instanceof BlockState s&&s.isSolidRender(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);}
    private static int glow(Object o){return o instanceof Paint p?p.light:o instanceof BlockState s?s.getLightEmission():0;}

    /** Lights the set and works out what is to be seen of it. */
    public Stage build(){
        if(built)return this;built=true;
        for(int i=0;i<cell.length;i++)lamps[i]=(byte)Math.max(lamps[i],glow(cell[i]));
        if(open)for(int x=0;x<nx;x++)for(int z=0;z<nz;z++)for(int y=ny-1;y>=0;y--){int i=(y*nz+z)*nx+x;if(solid(cell[i]))break;skies[i]=15;}
        spread(lamps);spread(skies);
        var random=RandomSource.create(42);
        for(int y=0;y<ny;y++)for(int z=0;z<nz;z++)for(int x=0;x<nx;x++){
            var o=cell[(y*nz+z)*nx+x];if(o==null)continue;int X=x+x0,Y=y+y0,Z=z+z0;
            if(o instanceof Paint p){for(var d:Direction.values())if(!solid(at(X+d.getStepX(),Y+d.getStepY(),Z+d.getStepZ())))cube(p,X,Y,Z,d);continue;}
            var s=(BlockState)o;if(s.isAir())continue;var model=Minecraft.getInstance().getBlockRenderer().getBlockModel(s);
            for(var d:Direction.values()){
                var beside=at(X+d.getStepX(),Y+d.getStepY(),Z+d.getStepZ());if(solid(beside)||beside instanceof BlockState b&&s.skipRendering(b,d))continue;
                random.setSeed(X*31L+Z*17L+Y);for(var q:model.getQuads(s,d,random,ModelData.EMPTY,null))face(s,q,X,Y,Z,d);
            }
            random.setSeed(X*31L+Z*17L+Y);for(var q:model.getQuads(s,null,random,ModelData.EMPTY,null))face(s,q,X,Y,Z,null);
        }
        return this;
    }
    private void spread(byte[] light){
        var queue=new ArrayList<Integer>();for(int i=0;i<light.length;i++)if(light[i]>1)queue.add(i);
        for(int head=0;head<queue.size();head++){
            int i=queue.get(head),l=light[i],x=i%nx,z=i/nx%nz,y=i/nx/nz;
            for(var d:Direction.values()){int a=x+d.getStepX(),b=y+d.getStepY(),c=z+d.getStepZ();if(a<0||b<0||c<0||a>=nx||b>=ny||c>=nz)continue;int j=(b*nz+c)*nx+a;if(light[j]>=l-1||solid(cell[j]))continue;light[j]=(byte)(l-1);queue.add(j);}
        }
    }
    private static final float[] SHADE={.5F,1,.8F,.8F,.6F,.6F};
    private void cube(Paint p,int x,int y,int z,Direction d){
        var t=d==Direction.UP?p.up:d==Direction.DOWN?p.down:p.side;if(t==null)return;float[] v=new float[4*Raster.C];
        // Corners from the upper left as one looks at the face, against the clock.
        int[][] c=switch(d){
            case UP->new int[][]{{0,1,0},{0,1,1},{1,1,1},{1,1,0}};case DOWN->new int[][]{{0,0,1},{0,0,0},{1,0,0},{1,0,1}};
            case NORTH->new int[][]{{1,1,0},{1,0,0},{0,0,0},{0,1,0}};case SOUTH->new int[][]{{0,1,1},{0,0,1},{1,0,1},{1,1,1}};
            case WEST->new int[][]{{0,1,0},{0,0,0},{0,0,1},{0,1,1}};default->new int[][]{{1,1,1},{1,0,1},{1,0,0},{1,1,0}};};
        for(int i=0;i<4;i++){int o=i*Raster.C;v[o]=x+c[i][0];v[o+1]=y+c[i][1];v[o+2]=z+c[i][2];v[o+3]=i==0||i==1?0:1;v[o+4]=i==0||i==3?0:1;}
        lay(t,v,x,y,z,d,true,0xFFFFFF,true,t.clear?Raster.BLEND:Raster.SOLID);
    }
    private void face(BlockState s,BakedQuad q,int x,int y,int z,Direction side){
        var sprite=q.getSprite();var name=sprite.contents().name();var t=Tex.of(name.getNamespace()+":"+name.getPath());int[] in=q.getVertices();int n=in.length/4;float[] v=new float[4*Raster.C];
        var shift=s.getOffset(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,z));
        for(int i=0;i<4;i++){
            int o=i*Raster.C;v[o]=x+(float)shift.x+Float.intBitsToFloat(in[i*n]);v[o+1]=y+(float)shift.y+Float.intBitsToFloat(in[i*n+1]);v[o+2]=z+(float)shift.z+Float.intBitsToFloat(in[i*n+2]);
            v[o+3]=(Float.intBitsToFloat(in[i*n+4])-sprite.getU0())/(sprite.getU1()-sprite.getU0());v[o+4]=(Float.intBitsToFloat(in[i*n+5])-sprite.getV0())/(sprite.getV1()-sprite.getV0());
        }
        int tint=0xFFFFFF;if(q.isTinted()){tint=Minecraft.getInstance().getBlockColors().getColor(s,null,null,q.getTintIndex());if(tint==-1)tint=0xFFFFFF;else if(s.is(net.minecraft.tags.BlockTags.LEAVES)&&!(tint==0x619961||tint==0x80A755))tint=leaves;else if(!s.is(net.minecraft.tags.BlockTags.LEAVES)&&(tint>>8&255)>(tint&255)+20)tint=grass;}
        lay(t,v,x,y,z,q.getDirection(),q.isShade(),tint,side!=null&&solid(s),t.clear?Raster.BLEND:Raster.CUT);
    }
    /** Puts the light on a face's corners: a full side of a block by what stands round each corner of it, anything else by the cell it is in. */
    private void lay(Tex t,float[] v,int x,int y,int z,Direction d,boolean shaded,int tint,boolean whole,int mode){
        float[] l=new float[4],k=new float[4];float shade=shaded?SHADE[d.get3DDataValue()]:1;int fx=x,fy=y,fz=z;if(whole){fx+=d.getStepX();fy+=d.getStepY();fz+=d.getStepZ();}
        for(int i=0;i<4;i++){
            int o=i*Raster.C;float dim=1;
            if(whole){
                int sx=v[o]>x+.5F?1:-1,sy=v[o+1]>y+.5F?1:-1,sz=v[o+2]>z+.5F?1:-1;int[][] round=switch(d.getAxis()){
                    case X->new int[][]{{0,0,0},{0,sy,0},{0,0,sz},{0,sy,sz}};case Y->new int[][]{{0,0,0},{sx,0,0},{0,0,sz},{sx,0,sz}};default->new int[][]{{0,0,0},{sx,0,0},{0,sy,0},{sx,sy,0}};};
                float a=0,b=0;int shut=0;for(var r:round){int j=i(fx+r[0],fy+r[1],fz+r[2]);boolean wall=j>=0&&solid(cell[j]);if(wall)shut++;int c=i(fx,fy,fz);a+=wall||j<0?c<0?outside(false):lamps[c]:lamps[j];b+=wall||j<0?c<0?outside(true):skies[c]:skies[j];}
                l[i]=a/4;k[i]=b/4;dim=1-shut*.2F;
            }else{int c=i(x,y,z);l[i]=lamps[c];k[i]=skies[c];if(solid(cell[c])){l[i]=lit(v[o]+d.getStepX()*.5,v[o+1]+d.getStepY()*.5,v[o+2]+d.getStepZ()*.5,false);k[i]=lit(v[o]+d.getStepX()*.5,v[o+1]+d.getStepY()*.5,v[o+2]+d.getStepZ()*.5,true);}}
            float m=shade*dim;v[o+5]=(tint>>16&255)/255F*m;v[o+6]=(tint>>8&255)/255F*m;v[o+7]=(tint&255)/255F*m;
        }
        (mode==Raster.BLEND?glass:faces).add(new Face(t,v,l,k,mode,d.getStepX(),d.getStepY(),d.getStepZ(),whole));
    }
    private float outside(boolean sky){return sky&&open?15:0;}
    /** How far lamps (or the sky) reach a spot, of 15, smoothed over the cells round it. */
    public float lit(double x,double y,double z,boolean sky){
        x-=.5;y-=.5;z-=.5;int bx=(int)Math.floor(x),by=(int)Math.floor(y),bz=(int)Math.floor(z);double fx=x-bx,fy=y-by,fz=z-bz,sum=0,share=0;var from=sky?skies:lamps;
        for(int n=0;n<8;n++){int dx=n&1,dy=n>>1&1,dz=n>>2&1;double w=(dx==1?fx:1-fx)*(dy==1?fy:1-fy)*(dz==1?fz:1-fz);if(w<=0)continue;int j=i(bx+dx,by+dy,bz+dz);if(j>=0&&solid(cell[j]))continue;sum+=w*(j<0?outside(sky):from[j]);share+=w;}
        return share<1e-4?0:(float)(sum/share);
    }
    private final float[] work=new float[4*Raster.C],rgb=new float[3];
    /** The set itself, without what one sees through: that comes last, with {@link #glass}. */
    public void draw(Raster r,Mood mood,int t){build();for(var f:faces)put(r,mood,f,t);}
    public void glass(Raster r,Mood mood,int t){
        if(glass.isEmpty())return;var far=new ArrayList<>(glass);far.sort(Comparator.comparingDouble(f->-away(r,f)));for(var f:far)put(r,mood,f,t);
    }
    private static double away(Raster r,Face f){double x=(f.v[0]+f.v[16])/2-r.ex,y=(f.v[1]+f.v[17])/2-r.ey,z=(f.v[2]+f.v[18])/2-r.ez;return x*x+y*y+z*z;}
    private void put(Raster r,Mood mood,Face f,int t){
        if(f.flat&&(r.ex-f.v[0])*f.nx+(r.ey-f.v[1])*f.ny+(r.ez-f.v[2])*f.nz<=0)return;System.arraycopy(f.v,0,work,0,work.length);
        for(int i=0;i<4;i++){mood.at(f.lamps[i],f.skies[i],rgb);int o=i*Raster.C+5;work[o]*=rgb[0];work[o+1]*=rgb[1];work[o+2]*=rgb[2];}
        r.quad(f.tex.now(t),work,f.mode,1);
    }
}
