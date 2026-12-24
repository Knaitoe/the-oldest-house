package io.github.knaitoe.theoldesthouse.client.film;

import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;

/** 0.4.831, <i>A Nightmare on Oak Street</i>: a girl who will not go to bed, and what comes on the third night for whoever has not been. */
final class OakStreet extends Film {
    OakStreet(){super(ShelfFilm.OAK_STREET);}
    private Stage street,night,dark,day;private final Actor she=girl(0),tired=girl(1),wide=girl(2),phantom=Cast.phantom();
    private static final Mood DARK=Mood.night().lamps(0xFFE6C0,1.05F).sky(0x7088D8,.34F).dark(0x5068B0,.19F).gamma(.75F),LAMP=Mood.indoors().lamps(0xFFE8C4,1.15F).dark(0x6070B0,.16F).gamma(.68F),SUN=Mood.indoors().sky(0xFFF4DC,1.1F).dark(0xFFF0DC,.3F).gamma(.8F);

    /** A girl in a striped nightgown with brown hair, and how long she has been up: 1 has rings under her eyes, 2 does not blink any more. */
    private static Actor girl(int up){
        var skin=Tex.of("entity/villager/villager").painted((x,y,p)->{
            if(p>>>24==0&&!(x<28&&y>=38))return p;int hair=(x*7+y*3)%5==0?0x4A2A14:0x5E3820;
            if(y<18&&x<32){
                if(y<8&&x>=8&&x<16)return 0xFF000000|hair;if(y>=8&&(x<8&&(x<6||y<11)||x>=24||x>=16&&x<24&&(x>=18||y<11)))return 0xFF000000|hair;
                if(x>=8&&x<16&&y>=8){
                    int c=x-8,row=y-8;if(row<2||row==2&&(c<2||c>5))return 0xFF000000|hair;boolean eye=c==1||c==2||c==5||c==6;
                    if(up==0)return p;if(up==1)return row==7&&eye?0xFF7A5A70:row==5&&eye?0xFFB07C64:p;
                    if(row==4&&eye)return 0xFF332411;if(row==5&&!eye)return 0xFFB37B62;if((row==5||row==6||row==7)&&eye)return row==6&&(c==2||c==5)?0xFF0C4A12:row==7&&(c==1||c==6)?0xFFF0C0C0:0xFFFFFFFF;if(row==8&&eye)return 0xFF6A4A64;return p;
                }return p;
            }
            if(x>=24&&x<32&&y<8)return p;
            // The nightgown: narrow pink stripes from the neck to the feet.
            if(x<28&&y>=38||x>=16&&x<44&&y>=20&&y<38||x>=44&&x<60&&y>=22&&y<34||x>=40&&x<64&&y>=38&&y<46)return 0xFF000000|(y>=62?0xD890A8:x%3==0?0xF0B8C8:0xFBF4F2);
            return p;});
        return Cast.child(new Actor(net.minecraft.client.model.geom.ModelLayers.VILLAGER,skin).size(.9375));
    }
    private static Tex paper(){
        var p=new int[256];for(int y=0;y<16;y++)for(int x=0;x<16;x++){int c=x%8<1?0xB8C49A:0xD8DFC0;int lx=Math.floorMod(x-4,8),ly=Math.floorMod(y-(x<8?3:11),16);if(ly==0&&lx==1||ly==1&&lx<3||ly==2&&lx<3||ly==3&&lx==1)c=0x8AA868;p[y*16+x]=0xFF000000|c;}return Tex.made(16,16,p);
    }
    /** Her room: the bed along the right wall, the table under the clock on the left, the window between them, and an oak outside it. */
    private Stage room(boolean lit){
        var s=new Stage(-6,-1,-14,6,9,5).open().green(0x6E9C44,0x4E9030);var paper=new Stage.Paint(paper());
        s.box(-6,-1,-14,6,-1,-5,Blocks.GRASS_BLOCK).box(-5,0,-4,5,5,5,paper).box(-4,1,-3,4,4,5,null).box(-4,0,-3,4,0,5,Blocks.OAK_PLANKS).box(-5,5,-4,5,5,5,Blocks.WHITE_CONCRETE).box(-4,1,-4,4,1,-4,Blocks.BIRCH_PLANKS).box(-5,1,-3,-5,1,5,Blocks.BIRCH_PLANKS).box(5,1,-3,5,1,5,Blocks.BIRCH_PLANKS);
        s.box(0,2,-4,1,3,-4,Blocks.GLASS_PANE.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.EAST,true).setValue(net.minecraft.world.level.block.IronBarsBlock.WEST,true));Town.oak(s,-3,0,-10,new Random(8));
        s.set(-3,1,-1,Town.slab(Blocks.OAK_SLAB)).set(-2,1,-1,Town.slab(Blocks.OAK_SLAB)).set(-2,1,-2,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        if(lit)s.set(-3,2,-1,Blocks.LANTERN).lamp(-1,3,2,9).lamp(3,3,1,7);return s;
    }
    private Stage night(){return night==null?night=room(true):night;}
    /** The same with the lantern out. */
    private Stage dark(){return dark==null?dark=room(false):dark;}
    private Stage day(){return day==null?day=room(false):day;}
    /** The bed, its pillow, and a red blanket over whatever lies in it. */
    private void bed(int lit,double under){
        cube(Tex.of("block/oak_planks"),Tex.of("block/oak_planks"),2.55,1,-2.98,3.95,1.38,-.55,lit);cube(2.6,1.38,-2.95,3.9,1.56,-.6,times(0xF2F0EA,lit));cube(2.75,1.56,-2.88,3.75,1.7,-2.4,times(0xFFFFFF,lit));
        cube(2.56,1.4,-2.2,3.94,1.62+under*.3,-.56,times(0xB02A22,lit));cube(2.55,1.45,-2.26,3.95,1.66+under*.3,-2.06,times(0xF2F0EA,lit));
    }
    private void cup(double x,double y,double z,int lit){cube(x-.075,y,z-.075,x+.075,y+.15,z+.075,times(0xF4F0E8,lit));cube(x+.075,y+.04,z-.02,x+.12,y+.11,z+.02,times(0xF4F0E8,lit));cube(x-.055,y+.151,z-.055,x+.055,y+.152,z+.055,times(0x4A2C16,lit));}
    private void clock(int hour,int lit){sheet(Tex.of("item/clock_"+(hour<10?"0":"")+hour),-2.9,4.35,-2.98,1,0,0,0,-1,0,lit,1,Raster.CUT);}
    private void up(int nights,int t,int n){
        double in=ease(t/(double)n);var who=nights==1?she:nights==2?tired:wide;
        r.clear(0x05070F);r.look(-1.55+(nights-1)*.12,2.5-in*.05,2.5-nights*.35-in*.3,-1.62,2.42,-1.6,50,nights==3?held(t,.5,1):0);night().draw(r,LAMP,t);int lit=light(night,LAMP,-1.5,3,-.5);
        clock(nights==1?34:nights==2?40:46,light(night,LAMP,-2.4,3.8,-2.5));
        double nod=nights==2?Math.max(0,Math.sin(t*.11))*26:nights==1?Math.sin(t*.08)*3:Math.sin(t*1.9)*1.6;if(nights==2&&t>56&&t<62)nod=-6;
        who.rest();Cast.child(who);who.at(-1.5,1.5,-1.45,0).turn("head",nod,nights==1?Math.sin(t*.06)*14:0,0).draw(r,night,LAMP);
        double[][] at={{-1.12,-.62},{-1.95,-.6},{-1.3,-.86},{-1.12,-.62},{-1.95,-.6},{-1.12,-.62},{-1.95,-.6},{-1.62,-.5},{-1.62,-.5},{-1.12,-.62},{-1.95,-.6}};int[] high={0,0,0,1,1,2,2,0,1,3,3};int cups=nights==1?1:nights==2?4:11;
        for(int i=0;i<cups;i++)cup(at[i][0]+(i%3-1)*.012,2+high[i]*.152,at[i][1],lit);night.glass(r,LAMP,t);
    }
    private static final Tex CLAWS=claws();
    /** The shadow of a hand with four knives for fingers. */
    private static Tex claws(){
        int n=64;var p=new int[n*n];double[][] f={{20,40,4,8},{28,38,18,1},{36,38,33,0},{44,40,48,4}};
        for(int y=0;y<n;y++)for(int x=0;x<n;x++){
            boolean on=Math.hypot(x-33,(y-48)*1.05)<13||x>26&&x<42&&y>54;
            for(var a:f){for(int k=0;k<=40;k++){double q=k/40.0,cx=a[0]+(a[2]-a[0])*q+Math.sin(q*3.1)*3.5,cy=a[1]+(a[3]-a[1])*q;if(Math.hypot(x-cx,y-cy)<4.2*(1-q*.86)){on=true;break;}}if(on)break;}
            p[y*n+x]=on?0xD8000000:0;
        }
        return Tex.made(n,n,p);
    }

    @Override protected void shoot(String shot,int t,int n){
        switch(shot){
            case "title"->{
                if(street==null)street=Town.street(true);r.sky(0x070A1C,0x1C2850,0x05060C);r.fogFrom=24;r.fogTo=62;r.fog=0x141C3C;double z=9-t*.055;r.look(held(t,.05,2),2.6,z,.4,3.1,z-12,58,held(t,.5,1));stars(140,0xDCE4FF,.8F);
                card(Tex.of("environment/moon_phases").painted((x,y,p)->x<32&&y<32?p:0),r.ex+30,r.ey+42,r.ez-92,60,30,0xF4F0D8,1,Raster.GLOW);street.draw(r,DARK,t);
            }
            case "night1"->up(1,t,n);case "night2"->up(2,t,n);case "night3"->up(3,t,n);
            case "claws"->{
                r.clear(0x05070F);double on=over(t,12,96);r.look(-1.4,2.6,1.4,-4,2.75,.35,56,held(t,.4,2));dark().draw(r,DARK,t);
                // The moon through the window lies on the wall, and in it the hand.
                for(int i=0;i<2;i++)sheet(PLAIN,-3.985,3.95,2.1-i*1.32,0,0,-1.2,0,-1.9,0,0x8CA8F0,.2F,Raster.GLOW);double z=2.4-on*3.6;
                for(int k=0;k<4;k++){double y=3.62-k*.27,from=2.1,to=Math.max(-1.3,z-.02);if(to<from){sheet(PLAIN,-3.982,y+.03,from,0,(k-1.5)*.05,to-from,0,-.035,0,0x3A3424,1,Raster.SOLID);sheet(PLAIN,-3.981,y+.045,from,0,(k-1.5)*.05,to-from,0,-.015,0,0xF4F0DC,.7F,Raster.BLEND);}}
                sheet(CLAWS,-3.975,4.15+Math.sin(t*.4)*.02,z+.95,0,0,-1.75,0,-1.75,0,0xFFFFFF,.92F,Raster.BLEND);
            }
            case "window"->{
                double near=ease(over(t,20,108));r.sky(0x060814,0x101838,0x05060C);r.look(1.15,2.55,1.5-ease(t/(double)n)*.4,.8,2.75,-4,48,held(t,.4,1));stars(70,0xDCE4FF,.7F);dark().draw(r,DARK,t);
                double wing=Math.sin(t*.28)*16,pz=mix(-21,-4.95,near),py=mix(4.7,3.42,near)+(t<104?Math.sin(t*.14)*.12:0);phantom.rest().at(1+Math.sin(t*.07)*1.6*(1-near),py,pz,0).size(mix(1.3,1.55,near));
                double bank=t<98?Math.sin(t*.07)*26:0;wings(phantom,wing);phantom.turn("body",mix(24,-6,near),0,bank);phantom.draw(r,dark,DARK);
                // Its eyes are to be seen before the rest of it is.
                for(int i=-1;i<=1;i+=2)glow(phantom.x+i*.15*phantom.scale*Math.cos(Math.toRadians(bank)),py-.06+i*.15*Math.sin(Math.toRadians(bank)),pz+.95*phantom.scale,mix(1.1,.3,near),0x50FF70,(float)mix(1,.4,near));
                if(t>=106&&t<118)r.look(1.15,2.55+Math.sin(t*2.6)*.02,1.1,.8,2.75,-4,48,0);dark.glass(r,DARK,t);
                she.rest();Cast.child(she);she.at(-.12-ease(over(t,106,116))*.35,1.42,-1.35+ease(over(t,106,116))*1.1,180).turn("head",-8,Math.sin(t*.05)*8,0).draw(r,dark,DARK);
            }
            case "run"->{
                r.clear(0x05070F);r.look(-.2,1.75,3.6,.7+t*.035,1.9,-1.6,58,held(t,1.2,3));dark().draw(r,DARK,t);int lit=light(dark,DARK,2.5,2.4,-1);bed(lit,t>42?1:0);clock(0,light(dark,DARK,-2.4,3.8,-2.5));
                double k=t/40.0,leap=over(t,30,42);she.rest();Cast.child(she);she.at(mix(-3,3.1,Math.min(1,k)),1+Math.abs(Math.sin(t*.8))*.09*(leap>0?0:1)+Math.sin(leap*Math.PI)*.75+leap*.4,mix(.7,-1.4,ease(k)),-90-ease(k)*40);Cast.legs(she,t*1.15,48);she.roll=(float)(leap*30);she.draw(r,dark,DARK);
                double pass=over(t,8,34);phantom.rest().at(mix(-3,5,pass),3.1,-5.6,-90).size(1);wings(phantom,Math.sin(t*.5)*18);phantom.draw(r,dark,DARK);dark.glass(r,DARK,t);
            }
            case "bed"->{
                // She sits up with the blanket to her chin, and looks everywhere but up.
                double in=ease(t/(double)n),left=ease(over(t,30,42))-ease(over(t,58,72))*2+ease(over(t,88,98)),above=ease(over(t,100,110));
                r.clear(0x05070F);r.look(2.05+in*.12,2.55-in*.02,-.62-in*.16,3.2,2.24,-2.6,46,held(t,.3,2));dark().draw(r,DARK,t);int lit=light(dark,DARK,2.4,2.4,-1);bed(lit,1);
                double pass=over(t,64,92);if(pass>0&&pass<1){phantom.rest().at(mix(5.2,.4,pass),3.35,-1.2,0).size(1.5);wings(phantom,Math.sin(t*.4)*16);phantom.shadow(r,2.4,3.1,3.5,0,0,-2.985,0,0,1,.5F);}
                wide.rest();Cast.child(wide);wide.at(3.25,1.5,-2.02,-24);wide.pitch=24;wide.turn("head",-22-above*30+Math.sin(t*1.9)*1.2,left*34,0);wide.draw(r,dark,DARK);
            }
            case "pounce"->{
                r.clear(0x020308);double k=over(t,0,17);r.look(0,2,0,0,2,-5,56,held(t,3,1));if(k<1){phantom.rest().at(Math.sin(t*.9)*.2*(1-k),mix(2.9,1.92,k),mix(-9,-.95,k*k),0).size(1.5);wings(phantom,-30+Math.sin(t*.9)*34);phantom.turn("body",-14+k*10,0,Math.sin(t*.7)*8);phantom.draw(r,night(),new Mood().sky(0,0).dark(0xA8B8FF,.75F).gamma(0));}
            }
            case "morning"->{
                double in=ease(over(t,20,116));r.sky(0x7FB4F0,0xC8E0F4,0x88A070);r.look(mix(.2,1.9,in),mix(2.7,2.7,in),mix(1.9,-1.1,in),mix(2.1,3.1,in),mix(2,1.72,in),-2.4,50,0);day().draw(r,SUN,t);int lit=light(day,SUN,1.5,2.5,-2);bed(lit,1);clock(0,light(day,SUN,-2.4,3.8,-2.5));
                // She slept like one.
                log(3,1.68,-2.74,3.5,2.12,-1.9,lit);
                for(int i=0;i<2;i++)sheet(PLAIN,.05+i*1.02+.4,1.012,-2.6,.86,0,0,.8,0,1.9,0xFFF0C0,.16F,Raster.GLOW);day.glass(r,SUN,t);
            }
            default->r.clear(0);
        }
    }
    /** An oak log on its side, bark along it and rings at both ends. */
    private void log(double x0,double y0,double z0,double x1,double y1,double z1,int lit){
        var bark=Tex.of("block/oak_log");var rings=Tex.of("block/oak_log_top");double w=x1-x0,h=y1-y0,d=z1-z0;
        sheet(bark,x0,y1,z1,0,0,-d,w,0,0,lit,1,Raster.SOLID);sheet(bark,x0,y0,z1,0,0,-d,0,h,0,times(lit,0x9A9A9A),1,Raster.SOLID);sheet(bark,x1,y0,z1,0,0,-d,0,h,0,times(lit,0x9A9A9A),1,Raster.SOLID);
        sheet(rings,x0,y1,z1,w,0,0,0,-h,0,times(lit,0xCCCCCC),1,Raster.SOLID);sheet(rings,x1,y1,z0,-w,0,0,0,-h,0,times(lit,0xCCCCCC),1,Raster.SOLID);
    }
    private static void wings(Actor a,double lift){for(var w:new String[]{"left","right"}){int m=w.equals("left")?1:-1;a.turn("body."+w+"_wing_base",0,0,m*(5.7-lift)).turn("body."+w+"_wing_base."+w+"_wing_tip",0,0,m*(5.7-lift));}}

    @Override protected void after(String shot,int t,int n){
        switch(shot){
            case "title"->{
                double on=over(t,8,20);Type.middle(rgb,W,H,"A NIGHTMARE ON",42,1,0xE8E4DC,on);Type.middle(rgb,W,H,"OAK STREET",55,2,0x3A0404,on);Type.middle(rgb,W,H,"OAK STREET",54,2,0xD0181C,on);
                // Four cuts through the letters, one after the other.
                for(int k=0;k<4;k++){double cut=over(t,56+k*2,62+k*2);for(int y=46;y<46+cut*31;y++){int x=(int)(96+k*12-(y-46)*1.05);for(int d=0;d<5;d++)if(x+d>=0&&x+d<W)rgb[y*W+x+d]=d==0?0xF0A098:d<4?0x0A0204:0x5A080A;}}
                Look.fade(rgb,0,1-t/12F);
            }
            case "night1","night2","night3"->Look.fade(rgb,0,Math.max(1-t/5F,(t-n+5)/5F));
            case "bed"->Look.fade(rgb,0,(t-n+4)/4F);
            case "morning"->{Look.fade(rgb,0xFFFFF0,(1-t/14F)*.9F);Look.fade(rgb,0,(t-n+8)/8F);}
            case "end"->{Type.middle(rgb,W,H,"THE END",56,2,0xD0181C,Math.min(1,t/8F));Look.fade(rgb,0,over(t,34,44));}
            default->{}
        }
    }
    /** The game's own line stands where the game would put it; everything else is a caption. */
    @Override protected void words(String said){
        if(!said.startsWith("You may not rest")){super.words(said);return;}
        int y=H-30;for(var s:Type.wrap(said,W-20)){int x=(W-Type.width(s))/2;Type.line(rgb,W,H,s,x+1,y+1,1,0x3F3F3F,1);Type.line(rgb,W,H,s,x,y,1,0xFFFFFF,1);y+=10;}
    }
}
