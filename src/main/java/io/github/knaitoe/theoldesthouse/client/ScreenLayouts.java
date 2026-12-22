package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.PoolGame;

/**
 * 0.4.826: where the screens drawn by hand put their parts, worked out from the window alone. The game keeps its window at least 320
 * by 240 of its own pixels, and at most interface sizes a wide one is no taller than that: the window the game opens in is 427 by 240.
 * Everything a reader has to see or press ends inside it. Plain arithmetic, so that it can be checked at every size outside the game.
 */
public final class ScreenLayouts {
    private ScreenLayouts(){}
    /** How tall a line of the game's font is. */
    public static final int LINE=9;

    /** The pool table from above: the window's pixels to an inch of cloth, the cloth's corner, how wide the rails are, and the lines and
     * the power bar over and under it. */
    public record Pool(double scale,int x0,int y0,int rail,int names,int last,int turn,int bar){public int end(){return bar+BAR;}}
    /** How tall the power bar is, its edge with it; and what stands over the rails, the names, and under them, two lines and the bar. */
    public static final int BAR=6,OVER=22,UNDER=34+BAR;
    public static Pool pool(int width,int height){
        // A rail is seven inches wide on each side.
        double scale=Math.min((width-12)/(PoolGame.W+14),(height-8-OVER-UNDER)/(PoolGame.H+14)),tall=PoolGame.H*scale;
        int rail=(int)Math.max(6,scale*7),names=(int)((height-OVER-UNDER-2*rail-tall)/2),x0=(int)((width-PoolGame.W*scale)/2),y0=names+OVER+rail,last=(int)(y0+tall)+rail+8;
        return new Pool(scale,x0,y0,rail,names,last,last+12,last+26);
    }

    /** The morning's share: how many of its rows show at once, how tall each is, and the sheet's top and height. Many rows stand closer
     * together, and past that the rest are turned to with the wheel. */
    public record Ration(int shown,int row,int top,int tall){
        public int rowAt(int i){return top+30+i*row;}
        public int count(){return top+tall-40;}
        public int buttons(){return top+tall-24;}
        public int end(){return buttons()+18;}
    }
    public static Ration ration(int height,int rows){
        int room=height-8-56-28,shown=Math.min(rows,room/(LINE+2)),row=Math.min(16,room/Math.max(1,shown)),tall=56+shown*row+28;
        return new Ration(shown,row,Math.max(4,height/2-tall/2),tall);
    }

    /** The Ridge Service payphone: its face of 160 by 222, what is in the reader's purse under it, and a call's words to the right of it. */
    public record Phone(int x,int y,int words,int wide){public int purse(){return y+226;}}
    public static Phone payphone(int width,int height){
        int x=Math.max(4,Math.min(width/2-80,width-264)),words=x+172;
        return new Phone(x,Math.max(2,Math.min(height/2-110,height-238)),words,Math.max(80,width-words-12));
    }

    /** The conversation panel, twelve pixels over the foot of the window: how tall it is, and how many lines of what was said show over
     * replies that take {@code replies} pixels. */
    public static int panel(int rows,int replies){return 34+rows*(LINE+1)+replies;}
    public static int said(int height,int lines,int replies){
        int room=(height-14-panel(0,replies))/(LINE+1);
        return Math.max(1,Math.min(room,Math.max(3,Math.min(lines,9))));
    }

    /** An arcade cabinet's picture of 200 by 150: how far it is blown up, its size and corner, and the lines over and under it. */
    public record Cabinet(float scale,int wide,int tall,int x0,int y0){
        public int title(){return y0-20;}
        public int hint(){return y0+tall+10;}
    }
    public static Cabinet cabinet(int width,int height){
        float scale=Math.max(1,Math.min((width-24)/200F,(height-48)/150F));
        int wide=Math.round(200*scale),tall=Math.round(150*scale);
        return new Cabinet(scale,wide,tall,(width-wide)/2,(height-tall)/2+4);
    }
}
