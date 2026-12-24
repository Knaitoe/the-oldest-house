package io.github.knaitoe.theoldesthouse.client.film;

import java.util.Arrays;

/**
 * 0.4.831: the camera the films on the shop's shelves are shot with. It draws four-cornered faces into a picture in the memory, never on
 * the screen: a film looks the same with every graphics card and under every shader, and can be drawn beside the game rather than in it.
 *
 * <p>Each pixel is the mean of {@code s} by {@code s} samples. What is nearer hides what is farther; corners carry their own light; the
 * air can thicken with distance.
 */
public final class Raster {
    /** How a face is laid down: all of it, only where its picture is, over what is behind it, or as light added to it. */
    public static final int SOLID=0,CUT=1,BLEND=2,GLOW=3;
    /** A corner: where it is, where on the picture, and the light on it. */
    public static final int C=8;
    public final int w,h,s;private final int sw,sh;private final int[] ink;private final float[] near;private final int[] out;
    public double ex,ey,ez;private double rx,ry,rz,ux,uy,uz,fx,fy,fz;private float focal=1;
    public float fogFrom=1e8F,fogTo=1e8F+1;public int fog;
    private final float[] a=new float[C*9],b=new float[C*9];

    public Raster(int w,int h,int s){this.w=w;this.h=h;this.s=s;sw=w*s;sh=h*s;ink=new int[sw*sh];near=new float[sw*sh];out=new int[w*h];}

    /** Stands at one point and looks at another; {@code fov} is from the picture's foot to its top, {@code roll} leans it, both in degrees. */
    public void look(double x,double y,double z,double tx,double ty,double tz,double fov,double roll){
        ex=x;ey=y;ez=z;double dx=tx-x,dy=ty-y,dz=tz-z,d=Math.max(1e-6,Math.sqrt(dx*dx+dy*dy+dz*dz));fx=dx/d;fy=dy/d;fz=dz/d;
        double sx=-fz,sz=fx,k=Math.sqrt(sx*sx+sz*sz);if(k<1e-5){sx=1;sz=0;k=1;}sx/=k;sz/=k;
        double vx=-sz*fy,vy=sz*fx-sx*fz,vz=sx*fy;double c=Math.cos(Math.toRadians(roll)),n=Math.sin(Math.toRadians(roll));
        rx=sx*c+vx*n;ry=vy*n;rz=sz*c+vz*n;ux=vx*c-sx*n;uy=vy*c;uz=vz*c-sz*n;focal=(float)(sh/2.0/Math.tan(Math.toRadians(fov)/2));
    }
    /** The air at the back of it all, from the top of the picture to the horizon and on to its foot. */
    public void sky(int top,int horizon,int foot){Arrays.fill(near,0);air=new int[]{top,horizon,foot};}
    /** Laid only when the first thing goes before it: by then the camera stands where it will stand for this picture. */
    private void air(){
        int top=air[0],horizon=air[1],foot=air[2];air=null;
        for(int y=0;y<sh;y++){
            double vy=(sh/2.0-y)/focal;double up=(fy+uy*vy)/Math.sqrt(1+vy*vy);int c=up>0?mix(horizon,top,(float)Math.min(1,up*2.2)):mix(horizon,foot,(float)Math.min(1,-up*3));
            Arrays.fill(ink,y*sw,(y+1)*sw,c);
        }
    }
    private int[] air;
    public void clear(int rgb){air=null;Arrays.fill(near,0);Arrays.fill(ink,rgb&0xFFFFFF);}
    /** Where a point falls on the picture: across, down, and how far off; null behind the camera. */
    public double[] on(double x,double y,double z){
        double dx=x-ex,dy=y-ey,dz=z-ez,d=dx*fx+dy*fy+dz*fz;if(d<.05)return null;
        return new double[]{(sw/2.0+(dx*rx+dy*ry+dz*rz)/d*focal)/s,(sh/2.0-(dx*ux+dy*uy+dz*uz)/d*focal)/s,d};
    }
    /** The way right and the way up on the picture, for what always faces the camera. */
    public double[] across(){return new double[]{rx,ry,rz};}
    public double[] upward(){return new double[]{ux,uy,uz};}

    /** Four corners of {@link #C} numbers each: x, y, z, u, v (0 to 1), and the red, green and blue the picture is multiplied with. */
    public void quad(Tex tex,float[] v,int mode,float alpha){
        if(air!=null)air();int n=0;float[] in=a;boolean behind=false,ahead=false;
        for(int i=0;i<4;i++){
            int o=i*C;double dx=v[o]-ex,dy=v[o+1]-ey,dz=v[o+2]-ez;float d=(float)(dx*fx+dy*fy+dz*fz);
            in[o]=(float)(dx*rx+dy*ry+dz*rz);in[o+1]=(float)(dx*ux+dy*uy+dz*uz);in[o+2]=d;System.arraycopy(v,o+3,in,o+3,C-3);
            if(d<NEAR)behind=true;else ahead=true;
        }
        if(!ahead)return;n=4;
        if(behind){
            float[] o=b;int m=0;
            for(int i=0;i<4;i++){
                int p=i*C,q=(i+1)%4*C;boolean pi=in[p+2]>=NEAR,qi=in[q+2]>=NEAR;
                if(pi){System.arraycopy(in,p,o,m*C,C);m++;}
                if(pi!=qi){float k=(NEAR-in[p+2])/(in[q+2]-in[p+2]);for(int j=0;j<C;j++)o[m*C+j]=in[p+j]+(in[q+j]-in[p+j])*k;m++;}
            }
            in=o;n=m;if(n<3)return;
        }
        // How many of its picture's pixels go to one block of the world: from where the smaller pictures are the better ones.
        float ax=v[C]-v[0],ay=v[C+1]-v[1],az=v[C+2]-v[2],len=(float)Math.sqrt(ax*ax+ay*ay+az*az),du=(v[C+3]-v[3])*tex.w,dv=(v[C+4]-v[4])*tex.h;
        float grain=len<1e-5F?0:(float)Math.sqrt(du*du+dv*dv)/len/focal;
        for(int i=0;i<n;i++){int o=i*C;float iz=1/in[o+2];in[o]=sw/2F+in[o]*iz*focal;in[o+1]=sh/2F-in[o+1]*iz*focal;in[o+2]=iz;for(int j=3;j<C;j++)in[o+j]*=iz;}
        for(int i=1;i<n-1;i++)fill(tex,in,0,i*C,(i+1)*C,mode,alpha,grain);
    }
    /** How far over its edge a triangle still counts: the two halves of a face would leave a line of what is behind them between them. */
    private static final float NEAR=.04F,EDGE=2e-4F;
    /** Whether what is as far off as what is there already goes over it: clothes on a body, eyes in a face. */
    boolean layered;
    private void fill(Tex tex,float[] p,int i0,int i1,int i2,int mode,float alpha,float grain){
        float x0=p[i0],y0=p[i0+1],x1=p[i1],y1=p[i1+1],x2=p[i2],y2=p[i2+1];float area=(x1-x0)*(y2-y0)-(x2-x0)*(y1-y0);if(Math.abs(area)<1e-4F)return;
        int left=Math.max(0,(int)Math.floor(Math.min(x0,Math.min(x1,x2)))),right=Math.min(sw-1,(int)Math.ceil(Math.max(x0,Math.max(x1,x2))));
        int top=Math.max(0,(int)Math.floor(Math.min(y0,Math.min(y1,y2)))),foot=Math.min(sh-1,(int)Math.ceil(Math.max(y0,Math.max(y1,y2))));if(left>right||top>foot)return;
        float k=1/area,ax=(y1-y2)*k,ay=(x2-x1)*k,bx=(y2-y0)*k,by=(x0-x2)*k;
        float span=fogTo-fogFrom;int fr=fog>>16&255,fg=fog>>8&255,fb=fog&255;
        for(int y=top;y<=foot;y++){
            float py=y+.5F,wa=(left+.5F-x2)*ax+(py-y2)*ay,wb=(left+.5F-x2)*bx+(py-y2)*by;int i=y*sw+left;
            for(int x=left;x<=right;x++,i++,wa+=ax,wb+=bx){
                float wc=1-wa-wb;if(wa<-EDGE||wb<-EDGE||wc<-EDGE)continue;
                float iz=wa*p[i0+2]+wb*p[i1+2]+wc*p[i2+2];if(layered?iz<near[i]*.99998F:iz<=near[i]*1.00002F)continue;float z=1/iz;
                float u=(wa*p[i0+3]+wb*p[i1+3]+wc*p[i2+3])*z,v=(wa*p[i0+4]+wb*p[i1+4]+wc*p[i2+4])*z;
                int m=0,tw=tex.w,th=tex.h;for(float g=grain*z;g>1.5F&&m<3&&tex.mips[m+1]!=null&&tw>2;g/=2){m++;tw>>=1;th>>=1;}
                int tx=(int)(u*tw),ty=(int)(v*th);if(tx<0)tx=0;else if(tx>=tw)tx=tw-1;if(ty<0)ty=0;else if(ty>=th)ty=th-1;
                int c=tex.mips[m][ty*tw+tx],al=c>>>24;if(mode==CUT&&al<110||mode>=BLEND&&al<6)continue;
                float r=(c>>16&255)*(wa*p[i0+5]+wb*p[i1+5]+wc*p[i2+5])*z,g=(c>>8&255)*(wa*p[i0+6]+wb*p[i1+6]+wc*p[i2+6])*z,bl=(c&255)*(wa*p[i0+7]+wb*p[i1+7]+wc*p[i2+7])*z;
                if(mode==GLOW){
                    float q=alpha*al/255F;if(z>fogFrom)q*=Math.max(0,1-(z-fogFrom)/span);int old=ink[i];
                    ink[i]=Math.min(255,(old>>16&255)+(int)(r*q))<<16|Math.min(255,(old>>8&255)+(int)(g*q))<<8|Math.min(255,(old&255)+(int)(bl*q));continue;
                }
                if(z>fogFrom){float q=Math.min(1,(z-fogFrom)/span);r+=(fr-r)*q;g+=(fg-g)*q;bl+=(fb-bl)*q;}
                int R=r>255?255:(int)r,G=g>255?255:(int)g,B=bl>255?255:(int)bl;
                if(mode==BLEND){float q=alpha*al/255F;int old=ink[i];R=(int)(R*q+(old>>16&255)*(1-q));G=(int)(G*q+(old>>8&255)*(1-q));B=(int)(B*q+(old&255)*(1-q));}
                ink[i]=R<<16|G<<8|B;near[i]=iz;
            }
        }
    }
    /** The picture, 0xRRGGBB. The same array each time. */
    public int[] picture(){
        if(air!=null)air();int n=s*s;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int r=0,g=0,bl=0;for(int j=0;j<s;j++)for(int i=0,o=(y*s+j)*sw+x*s;i<s;i++){int c=ink[o+i];r+=c>>16&255;g+=c>>8&255;bl+=c&255;}
            out[y*w+x]=r/n<<16|g/n<<8|bl/n;
        }
        return out;
    }
    public static int mix(int a,int b,float k){
        int r=(int)((a>>16&255)*(1-k)+(b>>16&255)*k),g=(int)((a>>8&255)*(1-k)+(b>>8&255)*k),l=(int)((a&255)*(1-k)+(b&255)*k);return r<<16|g<<8|l;
    }
}
