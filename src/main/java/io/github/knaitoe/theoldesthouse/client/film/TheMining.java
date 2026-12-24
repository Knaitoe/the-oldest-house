package io.github.knaitoe.theoldesthouse.client.film;

import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RailShape;

/** 0.4.831, <i>The Mining</i>: a hotel in the mountains over the winter, a long carpet, and somebody with an axe. */
final class TheMining extends Film {
    TheMining(){super(ShelfFilm.MINING);}
    private Stage road,hall,bath,ball;private Tex photo;
    private final Actor cart=Cast.cart(),beetle=Cast.cart(0xF0B820,1.25F),kid=Cast.child(Cast.villager("taiga",null)),one=Cast.child(Cast.twin()),two=Cast.child(Cast.twin()),her=Cast.villager("snow","librarian"),creeper=Cast.creeper();

    /** The hotel's carpet: brown and red six-sided rings on orange, as carpets were. */
    private static Tex carpet(){
        String[] rows={
            "ooorrrrrrrrooooo","oorbbbbbbbbroooo","orbbooooooobbroo","rbbooooooooobbrr","bboorrrrrrroobbb","bborrbbbbbrrobbb","bborbbbbbbbrobbb","bborrbbbbbrrobbb",
            "bboorrrrrrroobbb","rbbooooooooobbrr","orbbooooooobbroo","oorbbbbbbbbroooo","ooorrrrrrrrooooo","oooobbbbbbooooob","bbbborrrrobbbbbo","oooobbbbbbooooob"};
        var p=new int[256];for(int y=0;y<16;y++)for(int x=0;x<16;x++)p[y*16+x]=0xFF000000|switch(rows[y].charAt(x)){case 'r'->0x8E2A1C;case 'b'->0x5A2E16;default->0xC8641E;};return Tex.made(16,16,p);
    }
    private Stage hall(){
        if(hall!=null)return hall;var s=new Stage(-5,-1,-36,5,7,4);var floor=new Stage.Paint(carpet());var wood=Blocks.DARK_OAK_PLANKS;
        s.box(-3,0,-36,3,5,4,Blocks.SMOOTH_SANDSTONE).box(-3,1,-36,-3,1,4,Blocks.BIRCH_PLANKS).box(3,1,-36,3,1,4,Blocks.BIRCH_PLANKS).box(-3,5,-36,3,5,4,Blocks.WHITE_CONCRETE).box(-2,1,-35,2,4,3,null);
        for(int z=-35;z<=3;z++)for(int x=-2;x<=2;x++)s.set(x,0,z,Math.floorMod(z,16)<8?floor:wood);
        for(int z=1;z>=-33;z-=6)for(int side:new int[]{-3,3}){
            var d=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,side<0?Direction.WEST:Direction.EAST);s.set(side,1,z,d).set(side,2,z,d.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));s.set(side+Integer.signum(side),1,z,Blocks.BLACK_CONCRETE).set(side+Integer.signum(side),2,z,Blocks.BLACK_CONCRETE);
        }
        for(int z=-2;z>=-33;z-=6)s.set(0,4,z,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        for(int z=-27;z<=3;z++)s.set(0,1,z,Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE,RailShape.NORTH_SOUTH));
        return hall=s;
    }
    private static final Mood HALL=Mood.indoors().lamps(0xFFF0DC,1.15F).dark(0xFFD8A8,.16F).gamma(.62F);
    private Stage road(){
        if(road!=null)return road;var s=new Stage(-26,-4,-96,30,26,24).open().green(0x7A9A5A,0x5A8A40);var random=new Random(5);
        for(int z=-96;z<=24;z++)for(int x=-26;x<=30;x++){
            double n=Math.sin(x*.31+z*.17)*1.3+Math.sin(z*.23-x*.11)*1.6+Math.sin((x+z)*.61)*.6;double h=x<-2?1+(-2-x)*.85+Math.max(0,n)*Math.min(1,(-2-x)*.3):x<=2?0:x<=6?-(x-2)*.8:x>19?-2+(x-19)*1.35+n:-3;
            int top=(int)Math.round(h);boolean snow=top>7+random.nextInt(3);
            for(int y=-4;y<=Math.min(26,top);y++)s.set(x,y,z,y<top-1||top>13?Blocks.STONE:y==top?snow?Blocks.SNOW_BLOCK:top<=-2?Blocks.GRAVEL:random.nextInt(9)==0?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK.defaultBlockState():Blocks.DIRT);
            if((x<-4||x>20)&&top<12&&top>=0&&random.nextInt(17)==0)spruce(s,x,top+1,z,random.nextInt(3));
        }
        for(int z=-96;z<=24;z++){s.box(-1,0,z,1,0,z,Blocks.GRAVEL);s.box(-1,1,z,1,3,z,null);s.set(0,1,z,Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE,RailShape.NORTH_SOUTH));}
        return road=s;
    }
    private static void spruce(Stage s,int x,int y,int z,int more){
        int high=5+more;for(int i=0;i<high;i++)s.set(x,y+i,z,Blocks.SPRUCE_LOG);
        for(int i=1;i<=high;i++){int wide=i==high?0:(high-i)%2==0?2:1;for(int a=-wide;a<=wide;a++)for(int b=-wide;b<=wide;b++)if(Math.abs(a)+Math.abs(b)<=wide+(wide>1?1:0)&&(a!=0||b!=0||i==high)&&s.at(x+a,y+i,z+b)==null)s.set(x+a,y+i,z+b,Blocks.SPRUCE_LEAVES);}
    }
    private Stage bath(){
        if(bath!=null)return bath;var s=new Stage(-5,-1,-5,5,6,6);
        s.box(-4,0,-3,4,4,5,Blocks.WHITE_CONCRETE).box(-3,1,-2,3,3,4,null).box(-3,0,-2,3,0,4,Blocks.LIGHT_BLUE_TERRACOTTA).box(-3,1,-3,3,1,-3,Blocks.QUARTZ_BRICKS).box(-4,1,-2,-4,1,4,Blocks.QUARTZ_BRICKS).box(4,1,-2,4,1,4,Blocks.QUARTZ_BRICKS);
        for(int z=-2;z<=4;z++)for(int x=-3;x<=3;x++)if(Math.floorMod(x+z,2)==0)s.set(x,0,z,Blocks.WHITE_TERRACOTTA);
        s.box(0,1,-3,0,2,-3,null).box(-1,1,-5,1,3,-4,null).box(-2,1,-5,-2,3,-4,Blocks.BIRCH_PLANKS).box(2,1,-5,2,3,-4,Blocks.BIRCH_PLANKS).box(-1,0,-5,1,0,-4,Blocks.ORANGE_TERRACOTTA);
        s.lamp(0,3,2,13).lamp(0,2,-5,9);return bath=s;
    }
    private static final Mood BATH=Mood.indoors().lamps(0xF4FFFA,1.2F).dark(0xE8FFF4,.14F).gamma(.7F);
    /** The door from the inside: whole, cracked, and with a hole that grows with every blow. */
    private final Tex[] doors=new Tex[5];
    private Tex door(int blows){
        if(doors[blows]!=null)return doors[blows];var top=Tex.of("block/birch_door_top");var foot=Tex.of("block/birch_door_bottom");var p=new int[16*32];
        for(int y=0;y<32;y++)for(int x=0;x<16;x++){
            int c=y<16?top.at(x*top.w/16,y*top.h/16):foot.at(x*foot.w/16,(y-16)*foot.h/16);if(c>>>24<128)c=0xFFC8B77A;double d=Math.hypot((x-7.5)*.95,(y-9.5)*1.05)+Math.sin(x*2.3+y*1.7)*1.1;double hole=blows*1.75;
            p[y*16+x]=blows>0&&d<hole?0:blows>0&&d<hole+1.3?0xFF6A5230:c;
        }
        return doors[blows]=Tex.made(16,32,p);
    }
    private void door(Mood mood,int blows,double shake){
        float[] l=new float[3];mood.at(9,0,l);int tint=(int)Math.min(255,l[0]*255)<<16|(int)Math.min(255,l[1]*255)<<8|(int)Math.min(255,l[2]*255);
        sheet(door(blows),0,3,-2.1+shake,1,0,0,0,-2,0,tint,1,Raster.CUT);
    }
    private void axe(double x,double y,double z,double lean){
        var pose=new com.mojang.blaze3d.vertex.PoseStack();pose.translate(x,y,z);pose.mulPose(Axis.YP.rotationDegrees(90));pose.mulPose(Axis.ZP.rotationDegrees((float)lean));Actor.item(r,new ItemStack(Items.IRON_AXE),null,pose,new float[]{.9F,.9F,.9F});
    }
    /** The photograph at the end of the hall, twice as fine as the film: the last shot goes into it. */
    private Tex photo(){
        if(photo!=null)return photo;var r=new Raster(W*2,H*2,2);var s=new Stage(-9,-1,-9,9,8,6);
        s.box(-8,0,-8,8,0,6,Blocks.SPRUCE_PLANKS).box(-8,1,-8,8,7,-8,Blocks.STRIPPED_DARK_OAK_WOOD).box(-8,7,-8,8,7,6,Blocks.WHITE_CONCRETE).box(-8,1,-7,-8,6,6,Blocks.STRIPPED_DARK_OAK_WOOD).box(8,1,-7,8,6,6,Blocks.STRIPPED_DARK_OAK_WOOD);
        for(int x=-6;x<=6;x+=3)s.set(x,5,-7,Blocks.LANTERN).set(x,4,-7,Blocks.DARK_OAK_PLANKS);s.box(-4,1,-6,4,1,-5,Blocks.OAK_PLANKS).box(-4,2,-7,4,2,-7,Blocks.OAK_PLANKS).lamp(0,5,2,15).lamp(-4,4,3,13).lamp(4,4,3,13);ball=s;
        r.clear(0);r.look(0,2.75,4.1,0,2.05,-3,46,0);var m=Mood.indoors().lamps(0xFFF0DC,1.35F).dark(0xFFF0DC,.2F).gamma(.8F);s.draw(r,m,0);
        String[] lands={"plains","taiga","snow","savanna","desert","swamp","jungle"},trades={"librarian","cleric","butcher","farmer","weaponsmith","leatherworker","shepherd","fisherman","mason"};
        for(int row=0;row<3;row++)for(int i=0;i<7-row%2;i++){
            double x=(i-(6-row%2)/2.0)*1.05,z=-3-row*1.5,y=row==0?1:row==1?2:3;if(row==0&&i==3)continue;int k=row*7+i;
            var a=Cast.villager(lands[(k*3)%7],trades[(k*5)%9]).at(x,y,z,Math.sin(k*3)*14);a.turn("head",Math.sin(k*5)*5,Math.sin(k*7)*12,0);a.draw(r,s,m);
        }
        // Print makes less of the pattern of its skin than daylight does; its face is what one is to see.
        new Actor(net.minecraft.client.model.geom.ModelLayers.CREEPER,Tex.of("entity/creeper/creeper").dyed(p->Tex.lum(p)<70?p:Raster.mix(p,0xB4DCAC,.68F))).at(0,1,-1.35,0).turn("head",-4,0,5).draw(r,s,m);var rgb=r.picture().clone();int w=W*2,h=H*2;Look.grade(rgb,0xF6EAD0,1,1.25F,1.2F);
        Look.fade(rgb,0xF2E6CC,.05F);Type.middle(rgb,w,h,"OVERWORLD BALL",h-42,2,0xF8F0DC,1);Type.middle(rgb,w,h,"JULY 4TH",h-22,2,0xF8F0DC,1);
        for(int i=0;i<rgb.length;i++)rgb[i]|=0xFF000000;return photo=Tex.made(w,h,rgb);
    }

    @Override protected void shoot(String shot,int t,int n){
        switch(shot){
            case "title"->{
                double z=6-t*.34;r.sky(0x6E9CC8,0xC8D8E0,0x9AB0B8);r.fogFrom=34;r.fogTo=92;r.fog=0xC4D4DC;r.look(mix(10,5.5,ease(t/104.0)),mix(12,7.5,ease(t/104.0)),z+mix(13,7,ease(t/104.0)),-1,1.5,z-10,56,held(t,.6,2));
                var m=Mood.day().sky(0xF2F4FF,.95F);road().draw(r,m,t);sheet(Tex.of("block/water_still").now(t),3,-1.6,24,27,0,0,0,0,-120,0x34608A,1,Raster.SOLID);
                beetle.rest().at(0,1,z-5,90).draw(r,road,m);kid.rest().at(0,1.25,z-5,180).draw(r,road,m);
            }
            case "hall"->{
                double z=1-t*.215;r.clear(0x120C08);r.fogFrom=16;r.fogTo=40;r.fog=0x1C140C;r.look(held(t,.02,1),1.95,z+3.1,held(t,.03,4),1.75,z-6,72,held(t,.5,3));hall().draw(r,HALL,t);
                double jolt=Math.abs(Math.sin(t*.9))*.015;under(0,1.02,z,1.3);cart.rest().at(0,1.02+jolt,z,90).draw(r,hall,HALL);kid.rest().at(0,1.3+jolt,z+.02,180).turn("head",0,Math.sin(t*.07)*22,0).draw(r,hall,HALL);
            }
            case "twins"->{
                double far=t<68?9.4:t<104?5.6:t<138?3.3:1.75;r.clear(0x120C08);r.fogFrom=14;r.fogTo=34;r.fog=0x1C140C;double z=-31;
                r.look(0,1.62-(far<3?.12:0),z+far,0,far<3?1.55:1.7,z,far<2?64:52,0);hall().draw(r,HALL,t);
                for(var a:new Actor[]{one,two}){double x=a==one?-.36:.36;under(x,1,z,.7);a.rest();Cast.child(a);a.at(x,1,z,0).turn("head",0,0,a==one?5:-5).draw(r,hall,HALL);}
            }
            case "kid"->{
                r.clear(0x120C08);r.fogFrom=12;r.fogTo=30;r.fog=0x1C140C;r.look(.25,1.95,-23.6,0,1.72,-25.2,50,0);hall().draw(r,HALL,t);double no=ease(over(t,6,14))*(1-ease(over(t,52,62)));
                cart.rest().at(0,1.02,-25.4,90).draw(r,hall,HALL);kid.rest().at(0,1.3,-25.4,0).turn("head",0,Math.sin(t*.55)*24*no,0).draw(r,hall,HALL);
            }
            case "page"->page(t);
            case "door"->{
                int[] hits={20,48,76,100};int blows=0;double since=99;for(int h:hits)if(t>=h){blows++;since=t-h;}
                r.clear(0x0A0A0A);double jump=since<5?Math.sin(since*2.5)*.05*(1-since/5):0;r.look(.75,1.95+jump,1.25,-.42,1.95,-2.1,56,held(t,.7,1));bath().draw(r,BATH,t);
                door(BATH,blows,since<4?.05*Math.sin(since*3):0);double in=since<9?ease(1-Math.abs(since-2)/7):0;if(in>0&&blows>0)axe(.52,2.42-in*.1,-2.35+in*.42,since<9?-30:0);
                her.rest().at(-1.2,1,-1.6,-34+jump*160).turn("head",-8+Math.sin(t*.9)*2,since<14?-30:12+Math.sin(t*.31)*8,since<8?Math.sin(t*2.2)*7:0);under(-1.25,1,-1.62,1);her.draw(r,bath,BATH);splinters(since,blows);
            }
            case "face"->{
                boolean asked=t>=66;double in=ease(over(t,2,12)),fuse=over(t,122,152);r.clear(0x0A0A0A);r.look(asked?.32:.4,2.3,asked?.05:-.25,.47,2.32,-2.1,asked?44:40,held(t,.5,5));bath().draw(r,BATH,t);door(BATH,4,0);
                double sway=t>96&&t<122?ease(over(t,96,104)):0;creeper.rest().at(.5+(1-in)*1.1,1,-2.75,0).size(1+Math.sin(fuse*fuse*40)*.02*fuse+fuse*.12).turn("head",sway*26,sway*-34*(1-over(t,114,122)),9*in*(1-ease(over(t,66,78))));
                creeper.over=0xFFFFFF;creeper.overBy=fuse>0&&(int)(fuse*fuse*17)%2==1?.62F:0;creeper.draw(r,bath,BATH);
                double fall=over(t,108,118);if(fall<1)axe(.98-(1-in)*.6,2.28-fall*fall*1.6,-2.5,-20-fall*60);
            }
            case "boom"->r.clear(0xFFFFFF);
            case "photo"->{
                double k=ease(over(t,6,58));r.clear(0x120C08);r.look(mix(.6,0,k),mix(1.9,2.35,k),mix(3.4,1.35,k)-31.8,0,2.35,-35,46,0);
                if(t<74){hall().draw(r,HALL,t);sheet(Tex.of("block/dark_oak_planks"),-1.12,3.24,-34.97,2.24,0,0,0,-1.8,0,0x9A8A78,1,Raster.SOLID);sheet(photo(),-1,3.14,-34.95,2,0,0,0,-1.6,0,0xF0E8DC,1,Raster.SOLID);}
                if(t>=62)into(photo(),ease(over(t,62,74)),t);
            }
            default->{r.clear(0);}
        }
    }
    /** Into the photograph itself: first who stands in the middle of it, then down to what is written under them. */
    private void into(Tex p,double k,int t){
        rgb=r.picture();double down=ease(over(t,100,124)),near=mix(2.3,1.15,down),cx=p.w/2.0,cy=mix(p.h*.56,p.h*.62,down);
        for(int y=0;y<H;y++)for(int x=0;x<W;x++){int c=p.at((int)Math.max(0,Math.min(p.w-1,cx+(x-W/2.0)*2/near)),(int)Math.max(0,Math.min(p.h-1,cy+(y-H/2.0)*2/near)));rgb[y*W+x]=Raster.mix(rgb[y*W+x],c&0xFFFFFF,(float)k);}
    }
    private void splinters(double since,int blows){
        if(since>16||blows==0)return;var chip=Tex.of("block/birch_planks");var random=new Random(blows*31);
        for(int i=0;i<14;i++){double vx=(random.nextDouble()-.5)*.09,vy=.03+random.nextDouble()*.07,vz=.05+random.nextDouble()*.1,s=.03+random.nextDouble()*.06;card(chip,.5+vx*since,2.35+vy*since-.0085*since*since,-2+vz*since,s*2,s,0xE8D8A8,1,Raster.SOLID);}
    }
    /** What has been written all winter. */
    private void page(int t){
        rgb=r.picture();java.util.Arrays.fill(rgb,0xE9E0C6);String all="All mine and no craft makes Steve a dull boy.";
        var lines=Type.wrap(all,W-22);double roll=t<50?0:Math.pow((t-50)/62.0,1.6)*330;
        for(int k=0;k<40;k++){
            int typed=k==0?Math.min(all.length(),(int)(t*1.05)):all.length();int left=12+(k<3?0:k%7<4?(k%7)*4:(7-k%7)*4);int y=(int)(52+k*23-roll);if(y<-24||y>H||k>0&&t<50)continue;
            for(var line:lines){Type.line(rgb,W,H,typed<line.length()?line.substring(0,Math.max(0,typed)):line,left,y,1,0x2A2420,1);typed-=line.length()+1;y+=10;}
        }
        for(int y=0;y<H;y++)for(int x=0;x<W;x++){double d=Math.hypot((x-W/2.0)/W,(y-H/2.0)/H);if(d>.42)rgb[y*W+x]=Raster.mix(rgb[y*W+x],0x3A2C1A,(float)Math.min(.75,(d-.42)*2.4));}
    }
    @Override protected void after(String shot,int t,int n){
        switch(shot){
            case "title"->{int y=(int)mix(H+4,44,ease(over(t,10,64)));Type.middle(rgb,W,H,"THE MINING",y+1,2,0x0A2A34,1);Type.middle(rgb,W,H,"THE MINING",y,2,0x3CE0E8,1);Look.fade(rgb,0,1-t/12F);}
            case "face"->Look.fade(rgb,0xFFFFFF,over(t,144,152)*.9F);
            case "boom"->{Look.fade(rgb,0xF0A040,over(t,2,14)*.7F);Look.fade(rgb,0x080606,over(t,8,30));}
            case "photo"->Look.fade(rgb,0,Math.max(1-t/14F,0));
            case "end"->{Type.middle(rgb,W,H,"THE END",56,2,0xE8E0CC,Math.min(1,t/8F));Look.fade(rgb,0,over(t,34,44));}
            default->{}
        }
    }
}
