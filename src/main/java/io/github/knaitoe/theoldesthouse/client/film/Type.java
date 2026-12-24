package io.github.knaitoe.theoldesthouse.client.film;

/** 0.4.831: the game's own letters, laid into a film's picture: its titles, its captions, what stands on a card between two shots. */
public final class Type {
    private Type(){}
    private static Tex font(){return Tex.of("font/ascii");}
    private static int width(int c){
        if(c==' ')return 4;var f=font();int cw=f.w/16,ch=f.h/16,x0=c%16*cw,y0=c/16*ch;for(int x=cw-1;x>=0;x--)for(int y=0;y<ch;y++)if(f.at(x0+x,y0+y)>>>24>0)return (x+1)*8/cw+1;return 4;
    }
    public static int width(String s){int w=0;for(int i=0;i<s.length();i++)w+=width(s.charAt(i));return Math.max(0,w-1);}
    /** A line with its left upper corner there, each of the letters' dots {@code size} pixels wide; {@code alpha} of 1 is all of it. */
    public static void line(int[] rgb,int w,int h,String s,int x,int y,int size,int color,double alpha){
        var f=font();int cw=f.w/16,ch=f.h/16;
        for(int i=0;i<s.length();i++){
            int c=s.charAt(i);if(c>255)c='?';int x0=c%16*cw,y0=c/16*ch;
            if(c!=' ')for(int gy=0;gy<8;gy++)for(int gx=0;gx<8;gx++)if(f.at(x0+gx*cw/8,y0+gy*ch/8)>>>24>127)for(int a=0;a<size;a++)for(int b=0;b<size;b++){int px=x+gx*size+b,py=y+gy*size+a;if(px>=0&&py>=0&&px<w&&py<h){int o=py*w+px;rgb[o]=alpha>=1?color:Raster.mix(rgb[o],color,(float)alpha);}}
            x+=width(c)*size;
        }
    }
    public static void middle(int[] rgb,int w,int h,String s,int y,int size,int color,double alpha){line(rgb,w,h,s,(w-width(s)*size)/2,y,size,color,alpha);}
    /** Said words at the foot of the picture, black round the edges so that they can be read over anything. */
    public static void caption(int[] rgb,int w,int h,String text){
        var lines=wrap(text,w-14);int y=h-7-lines.size()*10;
        for(var s:lines){int x=(w-width(s))/2;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++)if(dx!=0||dy!=0)line(rgb,w,h,s,x+dx,y+dy,1,0x080808,1);line(rgb,w,h,s,x,y,1,0xF4EFDC,1);y+=10;}
    }
    /** The words in as few lines as they go into, and those lines about as long as each other. */
    public static java.util.List<String> wrap(String text,int most){
        var out=new java.util.ArrayList<String>();
        for(var part:text.split("\n")){
            int lines=fill(part,most).size(),wide=most;while(lines>1&&wide>30&&fill(part,wide-2).size()==lines)wide-=2;out.addAll(fill(part,lines>1?wide:most));
        }
        return out;
    }
    private static java.util.List<String> fill(String text,int most){
        var out=new java.util.ArrayList<String>();var line="";for(var word:text.split(" ")){var longer=line.isEmpty()?word:line+" "+word;if(width(longer)>most&&!line.isEmpty()){out.add(line);line=word;}else line=longer;}out.add(line);return out;
    }
}
