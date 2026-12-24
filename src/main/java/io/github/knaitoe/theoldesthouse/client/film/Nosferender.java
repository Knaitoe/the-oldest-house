package io.github.knaitoe.theoldesthouse.client.film;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;

/** 0.4.831, <i>Nosferender</i>: silent, black and white. The Count is very tall, carries his front step about with him, and must not be looked at. */
final class Nosferender extends Film {
    Nosferender(){super(ShelfFilm.NOSFERENDER);}
    private Stage crag,gate,stair,room;
    private final Actor count=Cast.enderman(),claws=Cast.enderman(),guest=Cast.villager("plains","fletcher"),bat=Cast.bat();
    private static final Mood MOON=Mood.night().sky(0xFFFFFF,.62F).dark(0xFFFFFF,.1F).gamma(.7F),PORCH=Mood.night().lamps(0xFFFFFF,1.15F).sky(0xFFFFFF,.4F).dark(0xFFFFFF,.1F).gamma(.65F),LAMPS=Mood.indoors().lamps(0xFFFFFF,1.25F).dark(0xFFFFFF,.16F).gamma(.8F);
    private static final Tex SMOKE[]=new Tex[8];
    { // His front step, as the game has him carry things.
        Consumer<PoseStack> arms=p->{p.translate(0,.6875F,-.75F);p.mulPose(Axis.XP.rotationDegrees(20));p.mulPose(Axis.YP.rotationDegrees(45));p.translate(.25F,.1875F,.25F);p.scale(-.5F,-.5F,.5F);p.mulPose(Axis.YP.rotationDegrees(90));};
        step=arms;
        // Three claws to a hand, for his shadow.
        var tip=Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION,Direction.UP).setValue(PointedDripstoneBlock.THICKNESS,DripstoneThickness.TIP);
        for(var arm:new String[]{"right_arm","left_arm"})for(int i=-1;i<=1;i++){int k=i;claws.holds(arm,tip,p->{p.translate(0,1.72F,0);p.mulPose(Axis.XP.rotationDegrees(k*24-8));p.scale(.34F,.46F,.34F);p.translate(-.5F,-.06F,-.5F);});}
    }
    private Consumer<PoseStack> step;

    private Stage crag(){
        if(crag!=null)return crag;var s=new Stage(-26,-1,-48,26,40,14).open().green(0x8A8A8A,0x6A6A6A);var random=new Random(5);
        for(int x=-26;x<=26;x++)for(int z=-48;z<=14;z++){
            double hill=17*Math.exp(-(Math.pow((x-3)/8.5,2)+Math.pow((z+31)/9.0,2)))+7*Math.exp(-(Math.pow((x+15)/7.0,2)+Math.pow((z+36)/8.0,2)))+random.nextDouble()*(z<-14?1.5:.35);int top=(int)hill;
            double way=Math.sin(z*.16)*2.6;s.box(x,-1,z,x,top,z,top>2?random.nextInt(3)==0?Blocks.TUFF:Blocks.DEEPSLATE:Blocks.DIRT);if(top<=2)s.set(x,top,z,Math.abs(x-way)<1.3?Blocks.DIRT_PATH:Blocks.GRASS_BLOCK);
        }
        // The castle: a keep, four thin towers of different heights with roofs like hats, a few windows with somebody up.
        s.box(-1,14,-35,7,25,-28,Blocks.DEEPSLATE_BRICKS);for(int x=-1;x<=7;x+=2){s.set(x,26,-28,Blocks.DEEPSLATE_BRICKS);s.set(x,26,-35,Blocks.DEEPSLATE_BRICKS);}
        int[][] towers={{-3,-29,29},{8,-28,33},{9,-35,27},{2,-33,36}};for(var w:towers){s.box(w[0]-1,12,w[1]-1,w[0]+1,w[2],w[1]+1,Blocks.DEEPSLATE_BRICKS);for(int i=0;i<=2;i++)s.box(w[0]-2+i,w[2]+1+i,w[1]-2+i,w[0]+2-i,w[2]+1+i,w[1]+2-i,Blocks.DARK_OAK_PLANKS);s.box(w[0],w[2]+4,w[1],w[0],w[2]+5,w[1],Blocks.DARK_OAK_FENCE);}
        for(int[] w:new int[][]{{-3,26,-28},{8,30,-27},{2,20,-28},{5,20,-28},{2,33,-32}})s.set(w[0],w[1],w[2],Blocks.GLOWSTONE);
        // Trees with nothing on them, along the way.
        for(int[] w:new int[][]{{-5,1},{6,-2},{-8,-9},{8,-11},{-5,-15}}){int h=5+random.nextInt(3);s.box(w[0],1,w[1],w[0],h,w[1],Blocks.DARK_OAK_LOG);
            for(int i=0;i<4;i++){int y=h-i,way=i%2==0?1:-1,long1=1+random.nextInt(3);for(int k=1;k<=long1;k++)s.set(w[0]+way*k,y,w[1],bough());s.set(w[0]+way*long1,y+1,w[1],Blocks.DARK_OAK_FENCE);}s.box(w[0],h+1,w[1],w[0],h+2,w[1],Blocks.DARK_OAK_FENCE);}
        for(int i=0;i<8;i++){int z=8-i*4;double way=Math.sin(z*.16)*2.6;s.set((int)way+(i%2==0?3:-3),1,z,Blocks.COBBLESTONE_WALL);}
        return crag=s;
    }
    private static Object bough(){return Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceBlock.WEST,true).setValue(net.minecraft.world.level.block.FenceBlock.EAST,true);}
    /** His front door from outside, and the hall behind it. */
    private Stage gate(){
        if(gate!=null)return gate;var s=new Stage(-9,-2,-18,10,10,9).open().green(0x9A9A9A,0x6A6A6A);
        s.box(-9,-2,-18,10,-1,9,Blocks.DIRT).box(-9,0,-1,10,0,9,Blocks.GRASS_BLOCK).box(-9,0,-18,10,0,-2,Blocks.POLISHED_DEEPSLATE).box(-9,1,-4,10,9,-3,Blocks.DEEPSLATE_BRICKS).box(-1,1,-4,1,4,-3,null);
        s.set(-1,4,-3,arch(Direction.WEST)).set(1,4,-3,arch(Direction.EAST)).set(-1,4,-4,arch(Direction.WEST)).set(1,4,-4,arch(Direction.EAST));
        for(int x:new int[]{-3,3}){s.box(x,1,-2,x,5,-2,Blocks.POLISHED_DEEPSLATE);s.set(x,6,-2,Blocks.CHISELED_DEEPSLATE);s.set(x,3,-1,Blocks.IRON_BARS);}
        // The hall, long, with candles at the end of it.
        s.box(-3,1,-17,3,6,-5,null).box(-4,1,-18,-4,7,-5,Blocks.STONE_BRICKS).box(4,1,-18,4,7,-5,Blocks.STONE_BRICKS).box(-4,1,-18,4,7,-18,Blocks.STONE_BRICKS).box(-4,7,-18,4,7,-5,Blocks.DARK_OAK_PLANKS).box(-1,0,-17,1,0,-5,Blocks.RED_WOOL);
        s.lamp(0,3,-9,15).lamp(0,4,-13,15).lamp(0,2,-16,14);for(int z=-15;z<=-6;z+=4){s.set(-3,3,z,Blocks.LANTERN);s.set(3,3,z,Blocks.LANTERN);}
        // Where the front step was.
        s.set(0,0,-1,null);for(int x=-8;x<=9;x++)for(int z=2;z<=8;z+=3)if((x*7+z*5)%11==0)s.set(x,1,z,Blocks.DEAD_BUSH);
        return gate=s;
    }
    private static Object arch(Direction facing){return Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,facing).setValue(StairBlock.HALF,net.minecraft.world.level.block.state.properties.Half.TOP);}
    /** A stair up along a bare wall. */
    private Stage stair(){
        if(stair!=null)return stair;var s=new Stage(-9,-1,-2,11,12,6);s.box(-9,-1,-1,11,12,-1,Blocks.WHITE_TERRACOTTA).box(-9,-1,0,11,-1,6,Blocks.SPRUCE_PLANKS);
        for(int i=0;i<9;i++){int x=-4+i;s.box(x,-1,0,x,i-1,1,Blocks.STONE_BRICKS);s.set(x,i,0,Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST)).set(x,i,1,Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST));}
        s.box(5,-1,0,11,7,1,Blocks.STONE_BRICKS).lamp(-4,3,5,15).lamp(0,5,5,15).lamp(4,8,5,14).lamp(7,10,4,13);return stair=s;
    }
    /** The guest's room: a bed, a window, a door that somebody shut. */
    private Stage room(){
        if(room!=null)return room;var s=new Stage(-6,-1,-14,6,7,6);
        s.box(-6,-1,-14,6,0,6,Blocks.SPRUCE_PLANKS).box(-6,1,-7,6,6,-7,Blocks.STONE_BRICKS).box(-6,1,-7,-6,6,6,Blocks.STONE_BRICKS).box(6,1,-7,6,6,6,Blocks.STONE_BRICKS).box(-6,6,-14,6,6,6,Blocks.DARK_OAK_PLANKS);
        for(int z=-6;z<=5;z+=4)s.box(-5,5,z,5,5,z,Blocks.DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,Direction.Axis.X));
        // The doorway, as high as he needs it, and the passage behind with a lamp in it.
        s.box(-3,1,-7,-2,3,-7,null).box(-5,1,-14,-5,5,-8,Blocks.CALCITE).box(0,1,-14,0,5,-8,Blocks.STONE_BRICKS).box(-5,1,-14,0,5,-14,Blocks.CALCITE).lamp(-3,4,-12,15).lamp(-2,2,-13,15).lamp(-3,2,-10,12);
        s.set(5,1,-3,Blocks.BARREL).set(5,2,-3,Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT,true)).lamp(4,3,-2,15).lamp(0,3,3,14).lamp(-2,3,-1,12).box(-5,1,-5,-5,3,-4,Blocks.BOOKSHELF).set(-5,1,2,Blocks.CHEST.defaultBlockState());
        return room=s;
    }
    private void bed(int lit){
        // Head against the wall behind, foot toward us.
        double x=2.1,z=-3.4;int wood=times(0x6A5038,lit),white=times(0xF0EEE6,lit),cover=times(0x8A8A92,lit);cube(Tex.of("block/dark_oak_planks"),Tex.of("block/dark_oak_planks"),x-.1,1,z-.15,x+1.5,2.1,z,times(0xD8D8D8,lit));cube(Tex.of("block/dark_oak_planks"),Tex.of("block/dark_oak_planks"),x-.1,1,z,x+1.5,1.4,z+2.5,times(0xD8D8D8,lit));
        cube(x,1.4,z,x+1.4,1.62,z+2.45,white);cube(x+.15,1.62,z+.04,x+1.25,1.82,z+.5,white);cube(Tex.of("block/gray_wool"),Tex.of("block/gray_wool"),x-.04,1.4,z+.9,x+1.44,1.84,z+2.5,times(0xF0F0F0,lit));cube(x-.05,1.76,z+.78,x+1.45,1.87,z+1.02,white);
    }
    /** Him, with or without his jaw where it belongs. */
    private void he(Stage s,Mood m,double x,double y,double z,double yaw,boolean step,double jaw,double shake){
        count.drop();if(step)count.holds("",Blocks.GRASS_BLOCK.defaultBlockState(),this.step);count.rest();count.at(x+shake*.03,y,z,yaw);if(step)count.turn("right_arm",-28.6,0,3).turn("left_arm",-28.6,0,-3);count.part("head").y-=(float)jaw*5;
    }

    @Override protected void shoot(String shot,int t,int n){
        switch(shot){
            case "title"->plate(()->{double on=over(t,14,34);Type.middle(rgb,W,H,"NOSFERENDER",54,2,0xF0ECE0,on);Type.middle(rgb,W,H,"A Symphony of Blocks",80,1,0xD0CCC0,over(t,34,50));
                double open=ease(over(t,56,66))*(1-ease(over(t,94,102)));for(int e=-1;e<=1;e+=2)for(int y=0;y<4*open;y++)for(int x=0;x<11;x++){int px=80+e*13-5+x,py=33+y;rgb[py*W+px]=x>=4&&x<=6?0xFFFFFF:0xB8B4C8;}},t,n);
            case "castle"->{
                r.sky(0x15171C,0x6C7078,0x101010);r.look(held(t,.02,1)+.9,3.6,13.2-t*.012,1.3,10.6,-18,60,0);r.fogFrom=24;r.fogTo=90;r.fog=0x4A4E56;
                double mx=-19,my=52;sheet(PLAIN,mx,my,-62,22,0,0,0,-22,0,0xF4F2E8,1,Raster.SOLID);for(int[] c:new int[][]{{3,4,4,4},{13,11,5,3},{8,16,3,2},{16,4,2,4},{5,11,2,2}})sheet(PLAIN,mx+c[0],my-c[1],-61.9,c[2],0,0,0,-c[3],0,0xD2D0C6,1,Raster.SOLID);glow(mx+11,my-11,-61,52,0xB0B0B8,.35F);
                for(int i=0;i<4;i++){double x=-34+i*19+t*.03;cube(x,28+i%2*11,-59-i,x+15,29.2+i%2*11,-57-i,0x50545C);cube(x+3,29.1+i%2*11,-59-i,x+10,30.1+i%2*11,-57-i,0x585C64);}
                crag().draw(r,MOON,t);for(int i=0;i<6;i++){double a=t*.055+i*1.05,d=5+i%3*1.6;bat.rest();bat.at(3+Math.cos(a)*d,14+i%4*2.2+Math.sin(t*.1+i)*.6,-20+Math.sin(a)*4,Math.toDegrees(-a)).size(2.2);double beat=Math.sin(t*1.1+i)*38;
                    bat.turn("body.right_wing",0,beat,0).turn("body.left_wing",0,-beat,0).turn("body.right_wing.right_wing_tip",0,beat*.6,0).turn("body.left_wing.left_wing_tip",0,-beat*.6,0);bat.over=0x101010;bat.overBy=.75F;bat.draw(r,crag,MOON);}
                double z=7.4-t*.034,x=Math.sin(z*.16)*2.6-.1,step=t*.3;guest.rest();guest.at(x,1+Math.abs(Math.sin(step))*.04,z,176+Math.sin(step)*4).turn("head",-14,Math.sin(t*.05)*10,0);Cast.legs(guest,step,30);under(x,1,z,1);guest.draw(r,crag,MOON);
                int lit=light(crag,MOON,x,2,z);double sw=Math.sin(step)*.05;cube(x+.36,1.42+sw,z-.32,x+.56,1.78+sw,z+.3,times(0x7A7068,lit));cube(x+.43,1.78+sw,z-.08,x+.49,1.88+sw,z+.08,times(0x2A2622,lit));
            }
            case "door"->{
                r.sky(0x0C0D10,0x2C2E34,0x101010);r.look(2.5+held(t,.015,1),2.35,6-t*.004,-.15,2.25,-3.4,46,0);gate().draw(r,PORCH,t);double open=ease(over(t,6,40))*82;int l=light(gate,PORCH,.5,2,-1.6);
                for(int side=-1;side<=1;side+=2){double hx=.5+side*1.5,a=Math.toRadians(open),dx=-side*Math.cos(a),dz=-Math.sin(a);for(int i=0;i<2;i++)for(int y=0;y<4;y++)sheet(Tex.of("block/dark_oak_planks"),hx+dx*.75*i,5-y-(y==0?.02:0),-3.02+dz*.75*i,dx*.75,0,dz*.75,0,-1,0,times(0xB0B0B0,l),1,Raster.SOLID);
                    sheet(PLAIN,hx+dx*1.28,3.1,-3+dz*1.28,dx*.1,0,dz*.1,0,-.3,0,times(0xE0E0E0,l),1,Raster.SOLID);}
                he(gate,PORCH,.5,1,-4.3,-14,true,0,0);double bow=ease(over(t,58,70))*(1-ease(over(t,88,100)));count.turn("head",6+bow*24,Math.sin(t*.05)*4,0);count.draw(r,gate,PORCH);
                guest.rest();guest.at(-.35,1,1.7,196).turn("head",ease(over(t,34,46))*40,-6,0).draw(r,gate,PORCH);under(-.35,1,1.7,1);int lit=light(gate,PORCH,0,2,2);cube(.32,1,1.5,.54,1.45,2.1,times(0x9A9088,lit));cube(.4,1.45,1.7,.46,1.55,1.9,times(0x3A3632,lit));
            }
            case "stair"->{
                double k=t/(double)n;r.clear(0);r.look(-1+k*1.4,4.4+k*1.2,9.6,-.9+k*1.4,4.9+k*1.2,0,56,0);stair().draw(r,LAMPS,t);
                for(int i=0;i<9;i++){double x=-3.5+i;cube(x-.05,i+1,1.86,x+.05,i+1.95,1.96,0x1C1A18);}for(int i=0;i<2;i++)sheet(PLAIN,-4.2,1.35+i*.5,1.98,9.2,9.2,0,0,-.13,0,0x1C1A18,1,Raster.SOLID);
                // Only his shadow is on the stair; whatever throws it is behind us.
                double x=mix(-6.4,1.3,k),y=x+6.1+Math.abs(Math.sin(t*.16))*.12;claws.rest();claws.at(x,y,2.5,-90).size(.86);claws.turn("body",14,0,0);claws.turn("head",16,-12,0);claws.turn("right_arm",-112+Math.sin(t*.13)*9,0,8).turn("left_arm",-74+Math.sin(t*.11+1)*8,0,-6);Cast.legs(claws,t*.16,24);
                claws.shadow(r,x-2.6,y+.4,8.5,0,0,0,0,0,1,.8F);
            }
            case "room"->{
                r.clear(0x040404);r.look(3.1,2.5,2.9-t*.004,.2,2,-5,54,0);double open=ease(over(t,16,58))*96;room().draw(r,LAMPS,t);door(open);int lit=light(room,LAMPS,3,2.4,-2);bed(lit);
                if(t>=50){double k=ease(over(t,50,86));he(room,LAMPS,mix(-3.4,-2.1,k),1,mix(-11,-6.5,k),-28,true,0,t>84?Math.sin(t*2.3):0);count.draw(r,room,LAMPS);}
                double wake=over(t,34,38),turn=ease(over(t,74,92));guest(-4+wake*-6,mix(0,-28,ease(over(t,38,48)))*(1-turn)+turn*112,t);
                if(turn<=0||t<74){cube(2.45,2.12,-1.78,2.8,2.5,-1.72,times(0xE8E4D8,lit));cube(2.8,2.12,-1.78,3.15,2.5,-1.72,times(0xDEDACE,lit));}else cube(2.45,1.9,-1.6,3.15,1.94,-1.2,times(0xE8E4D8,lit));
            }
            case "near"->{
                int k=t<16?0:t<32?1:2;double jaw=over(t,46,49),shake=t>=16?Math.sin(t*2.9)+Math.sin(t*4.7)*.6:0;r.clear(0x040404);double[][] at={{-2.1,-6.6},{-1.4,-3.6},{.8,-.3}};r.look(1.6,2.75,1.9,k<2?-.9+k*.35:.86,k<2?2.7:3.42,k<2?-5:-.3,46,jaw*Math.sin(t*3.1)*.8);room().draw(r,LAMPS,t);door(96);
                he(room,LAMPS,at[k][0],1,at[k][1],Math.toDegrees(Math.atan2(-(1.6-at[k][0]),1.9-at[k][1])),k<2,jaw,shake);if(k==2){count.over=0x4C4C4C;count.overBy=.42F;}if(k==2)count.turn("right_arm",-60+Math.sin(t*.9)*4,0,14).turn("left_arm",-60+Math.sin(t*.8)*4,0,-14);count.draw(r,room,LAMPS);
                for(int m=1;m<3;m++)if(t>=m*16&&t<m*16+12)dust(at[m-1][0],1,at[m-1][1],t-m*16);
            }
            case "drip"->drip(t);
            default->r.clear(0);
        }
    }
    private void door(double open){
        double a=Math.toRadians(open);int l=light(room,LAMPS,-2,2.5,-5.6);double dx=Math.cos(a),dz=Math.sin(a);for(int i=0;i<2;i++)for(int y=0;y<3;y++)sheet(Tex.of("block/spruce_planks"),-3+dx*i,4-y,-6.02+dz*i,dx,0,dz,0,-1,0,times(0xB8B8B8,l),1,Raster.SOLID);
        for(int y=0;y<2;y++)sheet(PLAIN,-3+dx*.06,3.75-y*2,-6+dz*.06+.012,dx*1.5,0,dz*1.5,0,-.12,0,times(0x3A3A3A,l),1,Raster.SOLID);sheet(PLAIN,-3+dx*1.78,2.5,-6+dz*1.78+.014,dx*.1,0,dz*.1,0,-.26,0,times(0xE8E8E8,l),1,Raster.SOLID);
    }
    /** The guest, sitting up in his bed with his hat on. */
    private void guest(double nod,double turn,int t){guest.rest();guest.at(2.8,1.25,-2.75,-8).turn("right_leg",-86,6,0).turn("left_leg",-86,-6,0).turn("head",nod,turn,0).turn("arms",-46,0,0).draw(r,room,LAMPS);}
    /** What hangs in the air where he was a moment ago. */
    private void dust(double x,double y,double z,int since){var random=new Random(since/40*7+(long)(x*31));for(int i=0;i<44;i++){double a=random.nextDouble()*6.28,d=random.nextDouble()*.5+since*.02,h=random.nextDouble()*2.8,s=.035+random.nextDouble()*.05;card(PLAIN,x+Math.cos(a)*d,y+h+Math.sin(i+since*.3)*.05,z+Math.sin(a)*d,s,s,0xD8D0E8,(float)Math.max(0,1-since/12.0),Raster.BLEND);}}
    private void drip(int t){
        r.clear(0x040404);r.look(.6+held(t,.01,1),2.7,3.6,.55,2.45,-3,50,0);room().draw(r,LAMPS,t);door(96);int lit=light(room,LAMPS,3,2.4,-2);bed(lit);
        double[][] at={{1.1,-2.2},{-2.6,-3.2},{.35,-.9}};int k=t<32?0:t<70?1:2;double[] hits={20,58,92};double hurt=0;for(double h:hits)if(t>=h&&t<h+12)hurt=1-(t-h)/12;double gone=over(t,92,112);
        if(gone<1){he(room,LAMPS,at[k][0],1,at[k][1],k==0?-70:k==1?-60:-95,t<104,k==0&&t<20?1:hurt>.5?1:0,hurt>0?Math.sin(t*3.1)*2:0);if(t<20)count.turn("right_arm",-88,0,8).turn("left_arm",-88,0,-8);count.turn("head",t<20?22:-14*hurt,0,Math.sin(t*2.1)*9*hurt);count.overBy=(float)(hurt*.45);count.alpha=(float)(1-gone);count.draw(r,room,LAMPS);count.alpha=1;}
        if(t>=32&&t<44)dust(at[0][0],1,at[0][1],t-32);if(t>=70&&t<82)dust(at[1][0],1,at[1][1],t-70);
        // One drop at a time, and always where he is.
        for(int i=0;i<3;i++){double f=hits[i]-t;if(f>=0&&f<14){double y=6-2.1*(1-f/14)*(1-f/14);cube(at[i][0]-.035,y,at[i][1]-.035,at[i][0]+.035,y+.16,at[i][1]+.035,0xF0F4FF);}else if(f<0&&f>-7)for(int j=0;j<8;j++){double a=j*.785,q=-f/7;cube(at[i][0]+Math.cos(a)*q*.5-.02,3.95+q*.35-q*q*.7,at[i][1]+Math.sin(a)*q*.5-.02,at[i][0]+Math.cos(a)*q*.5+.02,3.99+q*.35-q*q*.7,at[i][1]+Math.sin(a)*q*.5+.02,0xF0F4FF);}}
        cube(at[k][0]-.03,5.86,at[k][1]-.03,at[k][0]+.03,6,at[k][1]+.03,0xE0E4F0);
        if(t>=92){var random=new Random(3);for(int i=0;i<34;i++){double since=t-92-random.nextInt(16);if(since<0||since>26)continue;int f=7-(int)Math.min(7,since*8/26);if(SMOKE[f]==null)SMOKE[f]=Tex.of("particle/generic_"+f);double a=random.nextDouble()*6.28,d=random.nextDouble()*.45,s=.3+random.nextDouble()*.35;int gray=0x505050+0x101010*random.nextInt(5);card(SMOKE[f],at[2][0]+Math.cos(a)*d,1.2+random.nextDouble()*2.4+since*.05,at[2][1]+Math.sin(a)*d,s,s,gray,.62F,Raster.BLEND);}}
        // And what he had in his arms.
        if(t>=96){double fall=Math.min(1,(t-96)/8.0);var pose=new PoseStack();pose.translate(at[2][0]-.35,mix(2.1,1,fall*fall),at[2][1]-.1);pose.mulPose(Axis.YP.rotationDegrees(18));pose.scale(.8F,.8F,.8F);int c=light(room,LAMPS,at[2][0],1.6,at[2][1]);Actor.block(r,Blocks.GRASS_BLOCK.defaultBlockState(),pose,new float[]{(c>>16&255)/255F,(c>>8&255)/255F,(c&255)/255F});}
        double look=t<88?-1:ease(over(t,104,116));guest(t<88?14:mix(14,26,look),t<32?62:t<70?80:t<104?48:mix(48,38,look),t);
    }

    private interface Lettering{void write();}
    /** A card between two shots: a frame with corners somebody took trouble over, and white letters. */
    private void plate(Lettering what,int t,int n){
        rgb=new int[W*H];java.util.Arrays.fill(rgb,0x0E0D0C);int pale=0xC8C4B8;
        for(int x=9;x<W-9;x++){rgb[8*W+x]=pale;rgb[(H-9)*W+x]=pale;if(x>12&&x<W-13){rgb[11*W+x]=0x6A675F;rgb[(H-12)*W+x]=0x6A675F;}}for(int y=8;y<H-8;y++){rgb[y*W+9]=pale;rgb[y*W+W-10]=pale;if(y>11&&y<H-12){rgb[y*W+12]=0x6A675F;rgb[y*W+W-13]=0x6A675F;}}
        // In each corner a bat, or what the printer's boy thought was one.
        String[] bat={"#.......#","##.#.#.##","#########",".#######.","..##.##.."};for(int c=0;c<4;c++)for(int y=0;y<5;y++)for(int x=0;x<9;x++){int px=c%2==0?16+x:W-25+x,py=c<2?16+y:H-21+y;if(bat[y].charAt(x)=='#')rgb[py*W+px]=pale;}
        what.write();Look.fade(rgb,0,Math.max(1-t/7F,(t-n+7)/7F));
    }
    private void said(String text,int t,int n){plate(()->{var lines=Type.wrap(text,118);int y=H/2-lines.size()*6;for(var s:lines){Type.middle(rgb,W,H,s,y,1,0xF0ECE0,1);y+=12;}},t,n);}
    @Override protected void after(String shot,int t,int n){
        switch(shot){
            case "card1"->said("The guest had been told one thing about his host.",t,n);case "card2"->said("Do not look him in the eye.",t,n);case "card3"->said("\"Welcome. I have taken your front step.\"",t,n);
            case "card4"->said("He looked.",t,n);case "card5"->said("And so a leaking roof was the end of him.",t,n);case "end"->plate(()->Type.middle(rgb,W,H,"THE END",56,2,0xF0ECE0,1),t,n);
            case "title"->{}
            default->{Look.grade(rgb,0xFFF6E4,1,1.3F,1.16F);double open=shot.equals("castle")?over(t,0,18)*1.7:shot.equals("drip")?1.7-over(t,n-14,n-1)*1.45:1.7;if(open<1.7)Look.iris(rgb,W,H,shot.equals("drip")?77:W/2.0,shot.equals("drip")?93:H/2.0,open);Look.fade(rgb,0,Math.max(1-t/5F,(t-n+(shot.equals("drip")?2:5))/5F));}
        }
    }
    @Override protected void wear(int tick){if(reel.at(tick).name().equals("ident"))Look.tape(rgb,W,H,tick,1);else Look.old(rgb,W,H,tick);}
}
