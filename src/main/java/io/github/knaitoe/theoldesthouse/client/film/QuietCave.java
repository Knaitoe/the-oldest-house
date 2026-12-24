package io.github.knaitoe.theoldesthouse.client.film;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;

/** 0.4.831, <i>A Quiet Cave</i>: a family on a strip of white wool, a chicken that has not been told, and something under the floor with very good ears. */
final class QuietCave extends Film {
    QuietCave(){super(ShelfFilm.QUIET);}
    private Stage cave;private final Actor father=Cast.villager("plains","toolsmith"),mother=Cast.villager("plains","shepherd"),boy=Cast.child(Cast.villager("plains",null)),bird=Cast.chicken(),it=Cast.warden(),beating=Cast.warden().glow(Tex.of("entity/warden/warden_heart"));
    private static final Mood DEEP=Mood.indoors().lamps(0xBCE4F0,1.7F).dark(0x6098B0,.3F).gamma(.85F);

    /** The deep dark: a hall of slate with things growing on its floor, and a strip of wool laid through it by somebody careful. */
    private Stage cave(){
        if(cave!=null)return cave;var s=new Stage(-13,-3,-30,13,12,14);var random=new Random(8);
        for(int x=-13;x<=13;x++)for(int z=-30;z<=14;z++){
            double side=Math.abs(x)-7.5+Math.sin(z*.4+x)*1.3;s.box(x,-3,z,x,-1,z,Blocks.DEEPSLATE);s.set(x,0,z,random.nextInt(9)<6?Blocks.SCULK:random.nextInt(3)==0?Blocks.COBBLED_DEEPSLATE:Blocks.DEEPSLATE);
            int wall=side>0?(int)(side*2.4):0;for(int y=1;y<=wall;y++)s.set(x,y,z,random.nextInt(5)==0&&y==wall?Blocks.SCULK:Blocks.DEEPSLATE);
            int roof=9-(int)Math.max(0,side*1.4)+(random.nextInt(4)==0?-1:0);s.box(x,Math.max(1,roof),z,x,12,z,Blocks.DEEPSLATE);if(wall==0&&random.nextInt(13)==0&&Math.abs(x)>1)s.set(x,roof-1,z,Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION,Direction.DOWN).setValue(PointedDripstoneBlock.THICKNESS,DripstoneThickness.TIP));
        }
        for(int z=-30;z<=14;z++)s.set(0,0,z,Blocks.WHITE_WOOL);
        for(int[] c:new int[][]{{-3,-4},{4,-9},{-4,-13},{3,-18},{5,2},{-5,5}})s.set(c[0],1,c[1],Blocks.SCULK_SENSOR);for(int[] c:new int[][]{{3,-5},{-4,-19},{-3,8}})s.set(c[0],1,c[1],Blocks.SCULK_SHRIEKER);
        for(int[] c:new int[][]{{-6,-7},{6,-14},{6,6}})s.box(c[0],1,c[1],c[0],4+c[0]%2,c[1],Blocks.DEEPSLATE_BRICKS);
        for(int z=10;z>=-28;z-=5){s.lamp(-3,5,z,12);s.lamp(3,4,z-2,11);}return cave=s;
    }
    private void dark(){r.clear(0x06141A);r.fogFrom=7;r.fogTo=26;r.fog=0x08222C;}
    /** Somebody walking as people do who have been told not to: the foot high, and then down very slowly. */
    private void tiptoe(Actor a,double z,double step,double look){a.at(.5+Math.sin(step)*.03,1+Math.max(0,Math.sin(step*2))*.06,z,180+Math.sin(step)*5).turn("head",8,look,0).turn("right_leg",Math.max(0,Math.sin(step))*-52,0,0).turn("left_leg",Math.max(0,-Math.sin(step))*-52,0,0);a.draw(r,cave,DEEP);under(a.x,1,z,.7);}
    private void bird(double x,double y,double z,double yaw,double nod,double turn,double right,double left){bird.rest();bird.at(x,y,z,yaw).turn("body",90,0,0);for(var p:new String[]{"head","beak","red_thing"})bird.turn(p,nod,turn,0);bird.turn("right_leg",right,0,0).turn("left_leg",left,0,0);}
    private void lantern(double x,double y,double z){var pose=new PoseStack();pose.translate(x-.25,y,z-.25);pose.scale(.5F,.5F,.5F);Actor.block(r,Blocks.SOUL_LANTERN.defaultBlockState(),pose,new float[]{1,1,1});glow(x,y+.14,z,2.2,0x50C8D8,.45F);}
    private void sensor(double x,double z,boolean heard){var pose=new PoseStack();pose.translate(x,1,z);int l=light(cave,DEEP,x+.5,1.5,z+.5);float k=heard?1.35F:1;Actor.block(r,Blocks.SCULK_SENSOR.defaultBlockState().setValue(SculkSensorBlock.PHASE,heard?SculkSensorPhase.ACTIVE:SculkSensorPhase.INACTIVE),pose,new float[]{(l>>16&255)/255F*k,(l>>8&255)/255F*k,(l&255)/255F*k});if(heard)glow(x+.5,1.5,z+.5,1.7,0x30B8C8,.5F);}

    @Override protected void shoot(String shot,int t,int n){
        switch(shot){
            case "title"->{dark();r.look(.5,1.5,8-t*.01,.5,1.6,-10,50,0);cave().draw(r,new Mood().lamps(0xA8DCEC,.22F*(float)over(t,30,80)).sky(0,0).dark(0x3A6070,.02F).gamma(.4F),t);}
            case "walk"->{
                double z=3.4-t*.027;dark();r.look(-3.1+held(t,.02,1),1.75,z-3.1,.6,1.45,z+.75,47,held(t,.3,1));cave().draw(r,DEEP,t);double s=t*.17;
                father.rest();father.turn("arms",-52,0,0);tiptoe(father,z,s,Math.sin(t*.05)*26);lantern(.5,1.55,z-.62);mother.rest();tiptoe(mother,z+1.25,s+1.4,Math.sin(t*.043+2)*30);boy.rest();Cast.child(boy);tiptoe(boy,z+2.3,s+2.6,0);
                bird(.5+Math.sin(t*.09)*.22,1,z+3.15,180+Math.sin(t*.09)*24,0,Math.sin(t*.13)*30,Math.sin(t*.5)*40,-Math.sin(t*.5)*40);bird.draw(r,cave,DEEP);
            }
            case "foot"->{
                // The edge of the wool is at 1; the foot goes out over it, comes back, and goes out again.
                dark();double out=t<30?ease(over(t,8,26)):t<48?1-ease(over(t,34,46))*.7:.3+ease(over(t,52,78))*.75,down=ease(over(t,58,92));r.look(2.75,1.36,1.35-t*.002,1,1.3,-.05,32,0);cave().draw(r,DEEP,t);
                boy.rest();Cast.child(boy);boy.at(.4,1,-2.6-t*.004,180).draw(r,cave,DEEP);sensor(3,-1.9,false);
                bird(.78,1+Math.sin(t*.09)*.008,.05,-90,18+out*16,Math.sin(t*.07)*8,-out*74+down*20,0);bird.draw(r,cave,DEEP);
            }
            case "bwok"->{
                dark();double say=t<6?0:Math.max(0,1-(t-6)/16.0),shake=t<14?0:Math.sin(t*2.7)*.4*(1-over(t,14,40));r.look(2.1,1.62,1.15,.75,1.55,.05,30,shake);cave().draw(r,DEEP,t);sensor(1.6,-1.6,t>=12);
                bird(.62,1,.05,-62,say*-16,0,-20,0);bird.part("beak").y-=say*.6F;bird.part("red_thing").y+=say*.9F;bird.draw(r,cave,DEEP);
            }
            case "shriek"->{
                dark();r.look(3.7,2.7,-1.7,3.5,2.35,-4.6,54,Math.sin(t*2.2)*.7*over(t,4,8));cave().draw(r,DEEP,t);var ring=Tex.of("particle/shriek");glow(3.5,1.7,-4.5,2.6,0x28B0C0,.55F);
                for(int i=0;i<6;i++){double k=(t-4-i*8)/26.0;if(k<0||k>1)continue;double s=.85+k*.95,y=1.6+k*2.4;sheet(ring,3.5-s/2,y+s*.2,-4.5-s*.46,s,0,0,0,-s*.4,s*.92,0xFFFFFF,(float)(1-k*k),Raster.BLEND);}
            }
            case "rise"->{
                // Arms first, then the rest, a hand's breadth at a time.
                dark();double pull=ease(over(t,8,30))*.36+ease(over(t,38,58))*.3+ease(over(t,64,92))*.34,y=mix(-2.95,1,pull),shake=(1-over(t,90,100))*Math.sin(t*1.9)*.5;r.look(.5+held(t,.02,2),2.05,3.1,.5,mix(1.6,2.35,ease(over(t,30,100))),-4,50,shake);cave().draw(r,DEEP,t);
                var a=t%24<9?beating:it;a.rest();a.at(.5,y,-4.2,0);double up=1-ease(over(t,44,96));a.turn("bone.body.right_arm",-12-up*150+Math.sin(t*.3)*6,0,8+up*14).turn("bone.body.left_arm",-12-up*150+Math.sin(t*.27+1)*6,0,-8-up*14).turn("bone.body.head",up*-20+Math.sin(t*.7)*4,Math.sin(t*.31)*14,Math.sin(t*.53)*9).turn("bone.body",up*16,Math.sin(t*.19)*6,0);a.draw(r,cave,DEEP);
                var random=new Random(t/3);for(int i=0;i<(t<96?26:0);i++){double q=random.nextDouble()*6.28,d=.5+random.nextDouble()*.7,h=random.nextDouble()*.8,c=.04+random.nextDouble()*.07;cube(.5+Math.cos(q)*d-c,1+h-c,-4.2+Math.sin(q)*d-c,.5+Math.cos(q)*d+c,1+h+c,-4.2+Math.sin(q)*d+c,random.nextInt(4)==0?0x1C5058:0x0A1C22);}
                // Four backs, and nobody moves.
                father.rest();father.at(-1.02,1,-.5,176).draw(r,cave,DEEP);mother.rest();mother.at(2.05,1,-.4,186).draw(r,cave,DEEP);boy.rest();Cast.child(boy);boy.at(1.32,1,-.1,182).draw(r,cave,DEEP);
            }
            case "sniff"->{
                double[] near={30,104};double in=0;for(double at:near)in=Math.max(in,ease(over(t,at-10,at))*(1-ease(over(t,at+22,at+34))));dark();r.look(.45+held(t,.01,1),2.3,3.05,.45,2.28,0,41,0);cave().draw(r,DEEP,t);
                father.rest();father.at(-.12,1,0,-90).turn("head",Math.sin(t*2.7)*.6,0,Math.sin(t*2.3)*.8*in).draw(r,cave,DEEP);mother.rest();mother.at(-1.15,1,-.5,-80).turn("head",12,0,0).draw(r,cave,DEEP);
                var a=t%20>3&&t%20<12?beating:it;a.rest();a.at(1.42-in*.26,.02,-.1,90);double quick=in>.9?Math.sin(t*1.6)*2.2:0;a.turn("bone.body",16+in*7,0,0).turn("bone.body.head",-8+quick-in*4,Math.sin(t*.08)*7,Math.sin(t*.06)*9).turn("bone.body.head.right_tendril",0,Math.sin(t*.9)*13*in,0).turn("bone.body.head.left_tendril",0,-Math.sin(t*.9)*13*in,0).turn("bone.body.right_arm",-22,0,6).turn("bone.body.left_arm",-16,0,-6).draw(r,cave,DEEP);
                glow(1.1,2.6,-3.4,5.2,0x2A98A8,.3F);
                // One drop of sweat.
                double run=over(t,40,86);if(run>0&&run<1)cube(.075,2.72-run*.62,.19,.115,2.79-run*.62,.24,0x9CD4F0);
            }
            case "nose"->{
                double tick=ease(over(t,4,16)),go=t<38?0:Math.max(0,1-(t-38)/12.0);dark();r.look(.5+Math.sin(t*.05)*.02,2.63,1.52,.5,2.55,0,42,0);cave().draw(r,DEEP,t);glow(1.15,2.5,-1.6,3.2,0x2AA8B8,(float)(.2+.18*Math.max(0,Math.sin(t*.45))));
                it.rest();it.at(1.35,.6,-2.2,20).turn("bone.body",12,0,0).turn("bone.body.head",0,t>=42?-18:6,0).draw(r,cave,DEEP);
                father.rest();father.at(.5,1,0,0).turn("head",t<38?-13*over(t,20,37):go*24,0,go*Math.sin(t*2)*4).turn("head.nose",0,0,t<38?Math.sin(t*1.5)*13*tick:go*Math.sin(t*2.4)*24);var nose=father.part("head.nose");float wide=(float)(1+(t<38?tick*.12*(1+Math.sin(t*1.5)):go*.3));nose.xScale=nose.yScale=wide;father.draw(r,cave,DEEP);nose.xScale=nose.yScale=1;
            }
            case "boom"->{
                dark();double k=t/(double)n;r.look(.5,2.2,3.2,.5,2.3,-6,54,Math.sin(t*2.6)*1.1*(1-over(t,16,30)));cave().draw(r,DEEP,t);it.rest();it.at(.5,1,-6.5,0).turn("bone.body.head",-22,0,0).turn("bone.body.right_arm",18,0,26).turn("bone.body.left_arm",18,0,-26).draw(r,cave,DEEP);
                for(int i=0;i<9;i++){double since=t-2-i*1.1;if(since<0||since>=16)continue;card(Tex.of("particle/sonic_boom_"+(int)since),.5,2.5-i*.03,-5.8+i*.95,2.6,2.6,0xFFFFFF,1,Raster.BLEND);}
            }
            case "after"->{
                dark();r.look(-1.15+held(t,.01,1),2.35,4.4,.75,1.05,-1.6,48,0);cave().draw(r,DEEP,t);
                // What they had with them is still on the wool.
                left(Items.EMERALD,.38,1.6,20);left(Items.BREAD,.66,.55,75);left(Items.EMERALD,.3,-.4,140);left(Items.WHEAT_SEEDS,.72,2.15,-30);lantern(.45,1.02,-1.4);
                boolean stops=t>=66&&t<92;double gone=t<66?t:t<92?66:t-26,z=2.9-gone*.052,step=stops?0:t*.8;bird(.55+(stops?0:Math.sin(t*.13)*.1),1,z,180+(stops?ease(over(t,68,74))*-128*(1-ease(over(t,86,92))):Math.sin(t*.13)*16),stops&&t>=74&&t<82?-14:0,0,Math.sin(step)*42,-Math.sin(step)*42);bird.draw(r,cave,DEEP);
            }
            default->r.clear(0);
        }
    }
    /** Something small on the floor, as it was dropped. */
    private void left(net.minecraft.world.item.Item what,double x,double z,double turn){
        var pose=new PoseStack();pose.translate(x,1.03,z);pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)turn));pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));pose.scale(.42F,.42F,.42F);int l=light(cave,DEEP,x,1.5,z);Actor.item(r,new ItemStack(what),(ItemDisplayContext)null,pose,new float[]{(l>>16&255)/255F,(l>>8&255)/255F,(l&255)/255F});
    }

    @Override protected void after(String shot,int t,int n){
        switch(shot){
            case "title"->{Type.middle(rgb,W,H,"A QUIET CAVE",60,1,0xE8F0F0,over(t,18,34)*(1-over(t,74,86)));Look.fade(rgb,0,1-t/8F);}
            // The game's own darkness, which comes and goes with the heart of the thing.
            case "rise"->Look.fade(rgb,0x010406,.06+.3*Math.max(0,Math.sin((t-10)/24.0*Math.PI*2-1.2)));
            case "sniff"->Look.fade(rgb,0x010406,.2*Math.max(0,Math.sin((t-4)/20.0*Math.PI*2-1.2)));
            case "boom"->{Look.fade(rgb,0x9CE8F0,over(t,12,21)*.86);Look.fade(rgb,0,over(t,22,32));}
            case "after"->Look.fade(rgb,0,Math.max(1-t/14F,(t-n+8)/8F));
            case "end"->{Type.middle(rgb,W,H,"THE END",60,1,0xE8F0F0,Math.min(1,t/10F));Look.fade(rgb,0,over(t,34,44));}
            default->{}
        }
    }
}
