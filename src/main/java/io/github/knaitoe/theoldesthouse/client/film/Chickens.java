package io.github.knaitoe.theoldesthouse.client.film;

import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;

/** 0.4.831, <i>The Chickens</i>: one on the fence, then four, then no fence to be seen. Nobody knows what they want. */
final class Chickens extends Film {
    Chickens(){super(ShelfFilm.CHICKENS);}
    private Stage yard,street,booth,night;private final Actor bird=Cast.chicken(),black=Cast.chicken(),she=Cast.villager("plains","cleric"),caller=Cast.villager("savanna","cartographer"),rider=new Actor(ModelLayers.ZOMBIE,"entity/zombie/zombie");
    private final Actor[] crowd={Cast.villager("plains","butcher"),Cast.child(Cast.villager("taiga",null)),Cast.villager("desert","librarian"),Cast.villager("swamp","farmer"),Cast.child(Cast.villager("plains",null)),Cast.villager("snow","mason")};
    private static final Mood PALE=Mood.day().sky(0xFFF8EC,.92F).gamma(.6F),EARLY=new Mood().sky(0x9CB0D8,.6F).dark(0x8090B8,.08F).gamma(.6F);

    /** A chicken there: how it holds its head, how far it has its wings out, and how far it has walked. */
    private void bird(Stage s,Mood m,double x,double y,double z,double yaw,double nod,double wings,double walk,double turn){
        bird.rest();bird.at(x,y,z,yaw).turn("body",90,0,0);for(var p:new String[]{"head","beak","red_thing"})bird.turn(p,nod,turn,0);bird.turn("right_wing",0,0,wings).turn("left_wing",0,0,-wings).turn("right_leg",Math.sin(walk)*50,0,0).turn("left_leg",-Math.sin(walk)*50,0,0);bird.draw(r,s,m);
    }
    /** A schoolyard: a bench, behind it a climbing frame and a long fence, and behind that the school. */
    private Stage yard(){
        if(yard!=null)return yard;var s=new Stage(-14,-1,-20,14,11,8).open().green(0x86A858,0x6A9A40);
        s.box(-14,-1,-20,14,-1,8,Blocks.DIRT).box(-14,0,-20,14,0,8,Blocks.GRASS_BLOCK).box(-14,0,1,14,0,3,Blocks.DIRT_PATH);
        s.box(-10,1,-19,10,5,-14,Blocks.WHITE_TERRACOTTA).box(-10,1,-14,10,1,-14,Blocks.BRICKS);for(int x=-8;x<=8;x+=4)s.box(x,3,-14,x+1,4,-14,Blocks.LIGHT_BLUE_STAINED_GLASS);s.box(-1,1,-14,0,2,-14,Blocks.SPRUCE_PLANKS);
        for(int i=0;i<4;i++)for(int x=-11;x<=11;x++){s.set(x,6+i,-13-i,Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));s.set(x,6+i,-20+i,Blocks.DARK_OAK_STAIRS.defaultBlockState());if(i>0)s.box(x,6,-13-i,x,5+i,-13-i,Blocks.WHITE_TERRACOTTA);}
        // The climbing frame, of fence: what they will be sitting on.
        for(int x:new int[]{-5,-1,3})for(int z:new int[]{-6,-9})s.box(x,1,z,x,3,z,Blocks.OAK_FENCE);for(int z:new int[]{-6,-9})for(int x=-5;x<=3;x++)s.set(x,3,z,joined(x>-5,x<3,z==-9&&(x==-5||x==-1||x==3),z==-6&&(x==-5||x==-1||x==3)));for(int x:new int[]{-5,-1,3})for(int z=-8;z<=-7;z++)s.set(x,3,z,joined(false,false,true,true));
        for(int x=-13;x<=13;x++)s.set(x,1,-11,joined(true,true,false,false));s.set(-1,1,-1,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH)).set(0,1,-1,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH)).set(1,1,-1,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        Town.oak(s,-9,1,-6,new Random(2));Town.oak(s,8,1,-8,new Random(6));return yard=s;
    }
    private static Object joined(boolean w,boolean e,boolean south,boolean north){return Blocks.OAK_FENCE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceBlock.WEST,w).setValue(net.minecraft.world.level.block.FenceBlock.EAST,e).setValue(net.minecraft.world.level.block.FenceBlock.SOUTH,south).setValue(net.minecraft.world.level.block.FenceBlock.NORTH,north);}
    private void air(int top,int low){r.sky(top,low,0x9AA88A);r.fogFrom=26;r.fogTo=70;r.fog=low;}
    /** Where they sit in the yard, in the order in which they come. */
    private static final List<double[]> PERCHES=perches();
    private static List<double[]> perches(){
        var out=new ArrayList<double[]>();var random=new Random(12);
        double[][] first={{-1.5,4,-5.5},{.6,4,-5.5},{2.5,4,-5.5},{-3.4,4,-5.5}};for(var f:first)out.add(new double[]{f[0],f[1],f[2],random.nextInt(50)-25});
        for(int x=-5;x<=3;x++)for(int z:new int[]{-6,-9})if(random.nextInt(5)>0)out.add(new double[]{x+.1+random.nextDouble()*.3,4,z+.5,random.nextInt(70)-35});
        for(int x=-12;x<=12;x++)if(random.nextInt(4)>0)out.add(new double[]{x+.3+random.nextDouble()*.4,2,-10.5,random.nextInt(60)-30});
        for(int i=0;i<4;i++)for(int x=-11;x<=11;x++)if(random.nextInt(3)>0)out.add(new double[]{x+.2+random.nextDouble()*.5,6.5+i,-12.3-i,random.nextInt(50)-25});
        for(int i=0;i<34;i++)out.add(new double[]{random.nextDouble()*22-11,1,-3-random.nextDouble()*7,random.nextInt(90)-45});return out;
    }
    private void sit(int count,int t,double stare){for(int i=0;i<Math.min(count,PERCHES.size());i++){var p=PERCHES.get(i);double peck=stare>.5?0:Math.max(0,Math.sin(t*.13+i*1.9)-.7)*70;bird(yard,PALE,p[0],p[1],p[2],p[3]*(1-stare),peck,0,0,stare>.5?0:Math.sin(t*.05+i*2.3)*28);}}
    private void bench(int count,int t,int n){
        air(0x9CC0DC,0xDCE4DC);r.look(1.1-t*.004,2.1,3.3,.35,1.95,-1.6,46,held(t,.3,1));yard().draw(r,PALE,t);sit(count,t,0);
        she.rest().at(.35,.98,-.42,6).turn("right_leg",-84,8,0).turn("left_leg",-84,-8,0).turn("head",2+Math.max(0,Math.sin(t*.09))*6,Math.sin(t*.045)*16,0).draw(r,yard,PALE);yard.glass(r,PALE,t);
    }
    private void fence(int count,int t){air(0x9CC0DC,0xDCE4DC);r.look(-.5,3.9,.9,-.5,4,-6,50,held(t,.3,2));yard().draw(r,PALE,t);sit(count,t,0);yard.glass(r,PALE,t);}
    /** A glass booth at the edge of the road, and somebody in it. */
    private Stage booth(){
        if(booth!=null)return booth;var s=new Stage(-12,-1,-16,12,10,8).open().green(0x86A858,0x6A9A40);s.box(-12,-1,-16,12,0,8,Blocks.GRAY_CONCRETE).box(-12,0,-16,12,0,-4,Blocks.GRASS_BLOCK).box(-1,0,-1,1,0,1,Blocks.SMOOTH_STONE);
        s.box(-1,1,-1,1,3,1,null).box(-1,4,-1,1,4,1,Blocks.RED_CONCRETE);for(int x:new int[]{-1,1})for(int z:new int[]{-1,1})s.box(x,1,z,x,3,z,Blocks.IRON_BARS);
        s.lamp(0,3,0,12);for(int h=0;h<2;h++)s.box(-11+h*13,1,-15,-3+h*13,4,-9,h==0?Blocks.BRICKS:Blocks.BIRCH_PLANKS).box(-12+h*13,5,-16,-2+h*13,5,-8,Blocks.DARK_OAK_PLANKS);return booth=s;
    }

    @Override protected void shoot(String shot,int t,int n){
        switch(shot){
            case "title"->{
                r.clear(0xC8D0C4);r.look(0,2,7.5,0,2,0,50,0);var random=new Random(9);var none=new Mood().sky(0,0).dark(0xFFFFFF,1).gamma(0);if(yard==null)yard();
                for(int i=0;i<26;i++){double speed=.11+random.nextDouble()*.12,y=-1.2+random.nextDouble()*6.6,z=-6+random.nextDouble()*11,phase=random.nextDouble()*26;double x=((phase+t*speed)%26)-13;if(i%3==0)x=-x;
                    black.rest();black.over=0x101410;black.overBy=1;black.at(x,y+Math.sin(t*.4+i)*.12,z,i%3==0?90:-90).size(1.25).turn("body",90,0,0);double beat=40+Math.sin(t*1.5+i*2)*46;black.turn("right_wing",0,0,beat).turn("left_wing",0,0,-beat);black.draw(r,yard,none);}
            }
            case "bench1"->bench(0,t,n);case "bench2"->bench(1,t,n);case "bench3"->bench(4,t,n);
            case "fence1"->fence(1,t);case "fence2"->fence(4,t);case "fence3"->fence(26,t);
            case "turn"->{
                double stare=t>=22?1:0;air(0x9CC0DC,0xDCE4DC);r.look(.9,2.75,2.7,.1,3.6,-9,60,held(t,.4,1));yard().draw(r,PALE,t);sit(400,t,stare);
                she.rest().at(.35,1,.35,180).turn("head",-6,mix(34,0,ease(over(t,0,12))),0).draw(r,yard,PALE);yard.glass(r,PALE,t);
            }
            case "run"->{
                if(street==null)street=Town.street(false);double z=4-t*.13;air(0x9CC0DC,0xDCE4DC);r.look(held(t,.06,3)-.8,1.7,z+5.6,.3,2.3,z-8,62,held(t,1.4,1));street.draw(r,PALE,t);var random=new Random(21);
                for(int i=0;i<crowd.length;i++){var a=crowd[i];double x=(i-2.5)*.98+Math.sin(t*.09+i)*.2,zz=z-1.2-(i*7%4)*.75;boolean small=a==crowd[1]||a==crowd[4];a.rest();if(small)Cast.child(a);a.at(x,1+Math.abs(Math.sin(t*.55+i))*.1,zz,Math.sin(t*.09+i)*10).turn("head",-14+Math.sin(t*.8+i)*5,Math.sin(t*.13+i*2)*24,Math.sin(t*.7+i)*6);Cast.legs(a,t*.55+i,48);a.draw(r,street,PALE);}
                for(int i=0;i<34;i++){double back=1.5+random.nextDouble()*13,x=random.nextDouble()*9-4.5,y=random.nextInt(4)==0?1:1.7+random.nextDouble()*3.4,sway=random.nextDouble()*6;
                    if(y==1)bird(street,PALE,x,1,z-back,Math.sin(t*.1+sway)*12,-10,8,t*1.7+i,0);else bird(street,PALE,x+Math.sin(t*.11+sway)*.5,y+Math.sin(t*.21+sway)*.3,z-back*.8,Math.sin(t*.11+sway)*16,-6,48+Math.sin(t*2.1+i)*40,1.4,0);}
                for(int i=0;i<7;i++){double k=((t+i*13)%26)/26.0;card(Tex.of("item/egg"),(i-3)*.9+Math.sin(i*2.1)*.6,1.1+4.2*k*(1-k)+(1-k)*1.6,z-7+k*8.4,.24,.24,0xF0F0F0,1,Raster.CUT);}
            }
            case "booth"->booth(t,n);
            case "dawn","rider"->dawn(shot.equals("rider"),t,n);
            default->r.clear(0);
        }
    }
    private void booth(int t,int n){
        air(0x8CA8BC,0xC8D0CC);booth();double jolt=0;var random=new Random(5);
        // Each comes from its own side, strikes the glass, and slides down it.
        double[][] hits=new double[9][];for(int i=0;i<hits.length;i++)hits[i]=new double[]{8+i*19,random.nextInt(3),random.nextDouble()*.9-.45,1.6+random.nextDouble()*.9};for(var h:hits)if(t>=h[0]&&t<h[0]+4)jolt=Math.sin((t-h[0])*2.4)*.03;
        r.look(.9+held(t,.02,1),2.3+jolt,5.3,.02,2.35,0,46,held(t,.3,2));booth.draw(r,PALE,t);var walk=new Random(8);
        for(int i=0;i<30;i++){double a=walk.nextDouble()*Math.PI*2,d=3.2+walk.nextDouble()*6;double x=Math.cos(a)*d,z=-1.5-Math.abs(Math.sin(a)*d);bird(booth,PALE,x,1,z,Math.toDegrees(Math.atan2(x,-z-1))*-1+Math.sin(t*.05+i)*14,Math.max(0,Math.sin(t*.15+i))*30,0,t*.4+i,0);}
        for(int i=0;i<9;i++)bird(booth,PALE,-.9+(i%5)*.42+walk.nextDouble()*.1,5,-.6+i/5*.7,walk.nextInt(120)-60,0,0,0,Math.sin(t*.06+i)*30);
        double look=Math.sin(t*.12)*18;caller.rest().at(0,1,-.12,8).turn("head",4,look,-7).turn("arms",-20,0,0).draw(r,booth,PALE);int l=light(booth,PALE,0,2.4,0);double hx=.27;cube(hx,2.36,-.02,hx+.07,2.72,.08,times(0x181818,l));cube(hx-.04,2.66,-.03,hx+.07,2.76,.09,times(0x202020,l));cube(hx-.04,2.32,-.03,hx+.07,2.42,.09,times(0x202020,l));cube(hx+.03,1.5,.02,hx+.04,2.34,.03,times(0x202020,l));cube(-.3,1.9,-.97,.3,2.9,-.8,times(0x303438,l));
        for(var h:hits){double k=t-h[0];if(k<-9||k>26)continue;double out=k<0?-k*.22:0,slide=k>5?(k-5)*.045:0;int side=(int)h[1];double x=side==0?h[2]:side==1?-1.12-out:1.12+out,z=side==0?1.14+out:h[2]*.6;bird(booth,PALE,x,h[3]-slide+(k<0?-k*.05:0),z,side==0?180:side==1?-90:90,k>=0?-34:0,k<0?50+Math.sin(t*2.2)*40:74,0,0);}
        // The panes, and what the light does on them.
        for(int i=0;i<4;i++){double x0=i==1?-1:1,z0=i==0?1:-1;if(i==0)sheet(PLAIN,-1,4,1.02,2,0,0,0,-3,0,0xC8E0E8,.13F,Raster.BLEND);else if(i<3)sheet(PLAIN,i==1?-1.02:1.02,4,-1,0,0,2,0,-3,0,0xC8E0E8,.16F,Raster.BLEND);}
        for(int i=0;i<3;i++)sheet(PLAIN,-.8+i*.16,3.8,1.03,.07,0,0,-.55,-1.7,0,0xFFFFFF,.16F,Raster.BLEND);
    }
    private void dawn(boolean close,int t,int n){
        if(night==null){night=Town.street(false);}r.sky(0x3C4C78,0xE0A890,0x504858);r.fogFrom=14;r.fogTo=46;r.fog=0xB89098;var random=new Random(31);
        if(close)r.look(.9,1.72,.35-t*.004,.1,1.7,-2.2,mix(50,38,ease(over(t,4,60))),0);else r.look(held(t,.02,1)+.4,3.3,5.6-t*.012,0,1.2,-3.2,52,held(t,.3,1));night.draw(r,EARLY,t);double head=t>=8?1:0;
        for(int i=0;i<(close?44:74);i++){double x=random.nextDouble()*10-5,z=2.6-random.nextDouble()*15;int turn=random.nextInt(360);if(Math.abs(x-path(z))<.62||close&&Math.hypot(x-.1,z+2.2)<.8)continue;double y=Math.abs(x)>=4?1.5:1;double at=close?Math.toDegrees(Math.atan2(-(r.ex-x),r.ez-z)):turn;bird(night,EARLY,x,y,z,close?turn+wrap(at-turn)*.4:turn,close?0:Math.max(0,Math.sin(i*2.2))*22,0,0,close?wrap(turn-at)*.6*head:0);}
        if(!close)for(int i=0;i<4;i++){var a=crowd[i];double z=1.2-t*.026-i*1.15,x=path(z);boolean small=i==1;a.rest();if(small)Cast.child(a);double step=t*.24+i*1.1;a.at(x,1+Math.max(0,Math.sin(step*2))*.05,z,180+Math.sin(step)*4).turn("head",12,Math.sin(t*.06+i*1.7)*30,0);Cast.legs(a,step,26);a.draw(r,night,EARLY);}
        else{double at=Math.toDegrees(Math.atan2(-(r.ex-.1),r.ez+2.2));bird(night,EARLY,.1,1,-2.2,at+14,0,0,0,-14*head);
            rider.rest();rider.at(.1,1.2,-2.29,at+14).size(.5);var h=rider.part("head");h.xScale=h.yScale=h.zScale=1.5F;rider.part("hat").visible=false;rider.turn("head",4,-14*head,t>26?Math.sin((t-26)*.3)*7:0).turn("right_leg",-82,18,0).turn("left_leg",-82,-18,0).turn("right_arm",-62,0,0).turn("left_arm",-62,0,0).draw(r,night,EARLY);}
    }
    private static double path(double z){return Math.sin(z*.5)*1.1;}
    private static double wrap(double a){a%=360;return a>180?a-360:a<-180?a+360:a;}

    @Override protected void after(String shot,int t,int n){
        switch(shot){
            case "title"->{
                // The letters come in pieces, as if something had been at them.
                var behind=rgb.clone();Type.middle(rgb,W,H,"THE",40,2,0x2C6CA8,1);Type.middle(rgb,W,H,"CHICKENS",60,2,0x2C6CA8,1);double whole=ease(over(t,10,34))*(1-over(t,78,94));
                for(int y=36;y<80;y++)for(int x=0;x<W;x++){int cell=(x/3)*7349+(y/3)*9151;if((cell*31+17>>3&255)/255.0>whole)rgb[y*W+x]=behind[y*W+x];}
                Look.fade(rgb,0,Math.max(1-t/8F,(t-n+6)/6F));
            }
            case "dawn"->Look.fade(rgb,0,1-t/8F);
            case "rider"->Look.fade(rgb,0,(t-n+4)/4F);
            case "end"->{Type.middle(rgb,W,H,"THE END",56,2,0x6CA8DC,Math.min(1,t/8F));Look.fade(rgb,0,over(t,34,44));}
            default->{}
        }
    }
}
