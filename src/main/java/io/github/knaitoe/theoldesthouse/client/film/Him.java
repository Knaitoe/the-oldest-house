package io.github.knaitoe.theoldesthouse.client.film;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.level.block.Blocks;

/** 0.4.831, <i>Him</i>: a boat goes down a drain in the rain, and somebody down there would like to give it back. */
final class Him extends Film {
    Him(){super(ShelfFilm.HIM);}
    private Stage gutter;private final Actor kid=kid(),boat=Cast.boat().size(.42),him=him();
    private static final Mood WET=new Mood().sky(0xC4D0DC,.82F).dark(0xA0B0C0,.05F).gamma(.6F);
    /** Where the curb's front is, and how high the road: it runs along x, and the houses are north of it. */
    private static final double CURB=0,ROAD=1;

    /** A child in a yellow raincoat and a hat to go with it. */
    private static Actor kid(){
        int coat=0xF2C21C,fold=0xD8A412,seam=0xB08408;var hat=Tex.of("entity/villager/profession/farmer");
        var skin=Tex.of("entity/villager/villager").painted((x,y,p)->{
            if(x>=30&&y>=47){int h=hat.at(x,y);return h>>>24<100?0:0xFF000000|((x+y)%7==0?fold:coat);}
            if(x>=32&&y<18){int h=hat.at(x,y);return h>>>24<100?0:0xFF000000|((x*3+y)%6==0?fold:coat);}
            if(x<28&&y>=38)return 0xFF000000|(y>=63?seam:x==17||x==18?y%4==1?0xF8F0D0:seam:x%6==0?fold:coat);
            if(x>=16&&x<44&&y>=20&&y<38)return 0xFF000000|coat;
            if(x>=44&&x<60&&y>=22&&y<34)return y<26?p:0xFF000000|(y>=33?fold:coat);if(x>=40&&x<64&&y>=38&&y<46)return 0xFF000000|(x%5==0?fold:coat);
            if(x<16&&y>=22&&y<38)return y>=33?0xFF2C5A3A:0xFF3A7A50;return p;});
        return Cast.child(new Actor(ModelLayers.VILLAGER,skin).size(.9375));
    }
    private static Actor him(){
        var eyes=new int[64*64];for(int x:new int[]{9,10,13,14})eyes[12*64+x]=-1;return Cast.player("entity/player/wide/steve").glow(Tex.made(64,64,eyes));
    }
    /** A street's edge: road, gutter with water in it, a high curb with a hole, and lawns behind. */
    private Stage gutter(){
        if(gutter!=null)return gutter;var s=new Stage(-22,-4,-20,22,14,12).open().green(0x5E8A44,0x467A30);
        s.box(-22,-4,-20,22,0,12,Blocks.STONE).box(-22,0,1,22,0,12,Blocks.GRAY_CONCRETE).box(-22,0,0,22,0,0,Blocks.SMOOTH_STONE).box(-22,1,-2,22,1,-1,Blocks.SMOOTH_STONE).box(-22,1,-20,22,1,-3,Blocks.GRASS_BLOCK);
        for(int x=-21;x<=22;x+=4)s.set(x,1,-1,Blocks.STONE_BRICKS);
        // The hole under the curb, with a lid of stone over it, and nothing to be seen in it.
        s.box(-4,-4,-8,4,0,-2,Blocks.BLACK_CONCRETE).box(-3,-3,-7,3,-1,-2,null).box(-2,1,-3,2,1,-2,Blocks.BLACK_CONCRETE).box(-1,-1,-2,1,1,-2,null).box(0,0,-1,0,1,-1,null).set(-2,1,-1,Blocks.STONE_BRICKS).set(2,1,-1,Blocks.STONE_BRICKS).box(-2,2,-3,2,2,-1,Town.slabUnder());
        var random=new java.util.Random(4);for(int x:new int[]{-17,-9,-1,8,16})Town.oak(s,x,2,-7-random.nextInt(3),random);
        for(int h=0;h<2;h++){int x0=h==0?-15:4;var wall=h==0?Blocks.BRICKS:Blocks.WHITE_TERRACOTTA;s.box(x0,2,-18,x0+10,6,-13,wall).box(x0-1,7,-18,x0+11,7,-12,Blocks.DARK_OAK_PLANKS).box(x0,8,-17,x0+10,8,-13,Blocks.DARK_OAK_PLANKS).box(x0+1,9,-16,x0+9,9,-14,Blocks.DARK_OAK_PLANKS);for(int w:new int[]{2,7})s.box(x0+w,4,-13,x0+w+1,5,-13,Blocks.BLACK_STAINED_GLASS).lamp(x0+w,4,-12,3);s.box(x0+5,2,-13,x0+5,3,-13,Blocks.SPRUCE_PLANKS);}
        for(int x=-20;x<=20;x+=2)if(x<-3||x>3)s.set(x,2,-4,Blocks.SPRUCE_FENCE);
        return gutter=s;
    }
    /** The water that runs along the curb to the hole. */
    private void stream(int t){
        var water=Tex.of("block/water_flow").now(t);int c=times(0x5A86C0,0xC8D4E0);
        for(int x=-20;x<20;x++)sheet(water,x,ROAD+.06,CURB+.02,1,0,0,0,0,.94,c,.78F,Raster.BLEND);
        for(int i=0;i<2;i++)sheet(water,i*.5,ROAD+.05,CURB+.04,.5,0,0,0,-.9,-.35,c,.7F,Raster.BLEND);
    }
    private void outside(int t){r.sky(0x7C8894,0xA4AEB6,0x6C767E);r.fogFrom=12;r.fogTo=40;r.fog=0xA0AAB2;gutter().draw(r,WET,t);gutter.glass(r,WET,t);}
    private double bob(int t){return ROAD+.05+Math.sin(t*.5)*.015;}

    @Override protected void shoot(String shot,int t,int n){
        switch(shot){
            case "title"->{
                r.look(1.9+held(t,.02,1),1.62,3.4,.2,2.05+ease(t/(double)n)*.5,-1,54,held(t,.4,1));outside(t);stream(t);
                double up=ease(over(t,22,104));balloon(.5+Math.sin(t*.06)*.18,mix(.7,5.6,up),mix(-.6,.35,over(t,22,40)),.8,1,light(gutter,WET,.5,2.5,1));rain(t,220,9,1,0xC8D8E8);
            }
            case "gutter"->{
                double x=9-t*.115;r.look(x-.9,1.75,3.5+held(t,.05,1),x-.1,1.65,0,56,held(t,.8,2));outside(t);stream(t);
                boat.rest().at(x-1.35,bob(t),.5,90+Math.sin(t*.3)*9);boat.roll=(float)(Math.sin(t*.45)*5);boat.draw(r,gutter,WET);
                kid.rest();Cast.child(kid);kid.at(x+.75+Math.sin(t*.11)*.12,1.03+Math.abs(Math.sin(t*.62))*.08,.75,90).turn("head",-4,0,0).turn("arms",-52,0,0);Cast.legs(kid,t*.62,52);under(kid.x,1.03,.75,.8);kid.draw(r,gutter,WET);rain(t,230,9,1,0xC8D8E8);
            }
            case "drain"->{
                double k=over(t,0,34),fall=over(t,32,40);r.look(1.55,1.95,2.7,.1,1.3,-.4,52,held(t,.4,1));outside(t);stream(t);
                boat.rest().at(mix(2.9,.5,ease(k)),mix(bob(t),-.7,fall*fall),mix(.5,-.62,ease(over(t,20,36))),90-ease(k)*84);boat.pitch=(float)(fall*-50);if(fall<1)boat.draw(r,gutter,WET);
                rain(t,220,8,1,0xC8D8E8);
            }
            case "eyes"->{
                double in=ease(t/(double)n);r.look(.62+held(t,.012,2),1.62,mix(1.95,1.45,in),.52,1.5,-1.2,50,held(t,.4,1));outside(t);stream(t);
                double open=over(t,22,25)*(t>86&&t<89||t>150&&t<153?.1:1),lean=ease(over(t,92,108));var deep=new Mood().sky(0xB8C8D8,.5F).dark(0x90A0B0,.05F*(float)over(t,18,60)).gamma(.4F);
                if(t>=22){him.rest().at(.5-lean*.1,-.12,-1.5,0).turn("head",Math.sin(t*.05)*3,Math.sin(t*.043)*6,Math.sin(t*.06)*4+lean*6);him.turn("left_arm",-lean*86,0,0).turn("left_sleeve",-lean*86,0,0);if(open>.5)him.draw(r,gutter,deep);}
                if(lean>0)balloon(mix(.78,1.02,lean)+Math.sin(t*.07)*.03,mix(1.1,1.74,lean),mix(-1.1,.28,lean),.5,1,dim(0xFFFFFF,new float[]{.8F,.8F,.8F}));
                // He did say we.
                double[][] others={{.98,1.8,-1.97},{-.08,1.62,-1.97},{1.02,1.42,-1.97},{.06,1.86,-1.97},{-.1,1.28,-1.97},{.86,1.93,-1.97}};
                for(int i=0;i<others.length;i++)if(t>146+i*6){var o=others[i];for(int e=-1;e<=1;e+=2)sheet(PLAIN,o[0]+e*.034-.02,o[1]+.012,o[2],.04,0,0,0,-.024,0,0xFFFFFF,1,Raster.SOLID);}
                rain(t,120,2.2,1,0xC8D8E8);
            }
            case "think"->{
                r.look(.5,1.72,-.35+.9,.02,1.78,1.75,46,held(t,.5,2));r.sky(0x7C8894,0xA4AEB6,0x6C767E);r.fogFrom=9;r.fogTo=22;r.fog=0xA0AAB2;gutter().draw(r,WET,t);
                double tilt=ease(over(t,12,24));kid.rest();Cast.child(kid);kid.at(0,1.03,1.75,180).turn("head",Math.sin(t*.07)*3,-6+Math.sin(t*.05)*8,tilt*13).draw(r,gutter,WET);rain(t,130,4,1,0xC8D8E8);
            }
            case "block"->{
                double in=ease(over(t,8,22));r.look(-2.5,2.25,3.2,.55,1.55,.1,48,held(t,.3,1));outside(t);stream(t);
                var pose=new PoseStack();pose.translate(0,1.01,mix(.95,-.99,in));pose.scale(1,.98F,1);int l=light(gutter,WET,0,1.5,.4);float[] c={(l>>16&255)/255F,(l>>8&255)/255F,(l&255)/255F};
                Actor.block(r,Blocks.COBBLESTONE.defaultBlockState(),pose,c);
                kid.rest();Cast.child(kid);kid.at(.62,1.03,mix(1.95,1.5,in*(1-over(t,40,60))),180+Math.sin(over(t,30,60)*Math.PI*3)*6).turn("arms",-46-in*(1-over(t,24,36))*32,0,0).draw(r,gutter,WET);rain(t,200,8,1,0xC8D8E8);
            }
            case "after"->{
                r.look(.8,1.7,3.1-t*.004,.1,1.45,-.5,46,0);outside(t);stream(t);plug();
                double out=over(t,78,96),up=over(t,94,108);if(t>=76&&t<108)balloon(1.02+up*.1,mix(1.52,2.5,up),mix(-.55,.3,ease(out)),.6,mix(.35,1,ease(over(t,84,98))),light(gutter,WET,.5,2,1));
                if(t>=108&&t<116){double k=(t-108)/8.0;for(int i=0;i<7;i++){double a=i*.9;cube(1.12+Math.cos(a)*k*.5,2.5+Math.sin(a)*k*.4-k*k*.7,.3,1.18+Math.cos(a)*k*.5,2.56+Math.sin(a)*k*.4-k*k*.7,.33,0xC02018);}}
                rain(t,(int)mix(200,90,over(t,0,122)),8,1,0xC8D8E8);
            }
            default->r.clear(0);
        }
    }
    private void plug(){var pose=new PoseStack();pose.translate(0,1.01,-.99);pose.scale(1,.98F,1);int l=light(gutter,WET,0,1.5,.4);Actor.block(r,Blocks.COBBLESTONE.defaultBlockState(),pose,new float[]{(l>>16&255)/255F,(l>>8&255)/255F,(l&255)/255F});}

    @Override protected void after(String shot,int t,int n){
        switch(shot){
            case "title"->{double on=over(t,40,58);Type.middle(rgb,W,H,"HIM",41,5,0x1A0202,on*.8);Type.middle(rgb,W,H,"HIM",38,5,0xD8201C,on);Look.fade(rgb,0,1-t/12F);}
            case "after"->Look.fade(rgb,0,(t-n+8)/8F);
            case "end"->{Type.middle(rgb,W,H,"THE END",56,2,0xD8201C,Math.min(1,t/8F));Look.fade(rgb,0,over(t,34,44));}
            default->{}
        }
    }
}
