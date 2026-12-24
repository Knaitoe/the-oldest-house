package io.github.knaitoe.theoldesthouse.client.film;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.entity.vehicle.Boat;

/** 0.4.831: who and what is in the films, dressed. */
final class Cast {
    private Cast(){}
    /** A villager from one of the game's lands, in the clothes of one of its trades (or none). */
    static Actor villager(String land,String trade){
        var a=new Actor(ModelLayers.VILLAGER,"entity/villager/villager").wear(Tex.of("entity/villager/type/"+land));if(trade!=null)a.wear(Tex.of("entity/villager/profession/"+trade));return a.size(.9375);
    }
    /** A villager in a robe of another color, and nothing over it. */
    static Actor robed(int color,float gain){return new Actor(ModelLayers.VILLAGER,Tex.of("entity/villager/villager").dyed(0,20,64,64,Tex.dye(color,gain))).size(.9375);}
    /** The twins' Sunday dresses: pale blue, with puffed white cuffs, a pink sash and white stockings. */
    static Actor twin(){
        var skin=Tex.of("entity/villager/villager");int blue=0x9CC4EE,fold=0x7EA8D8,dark=0x5E88BC,pink=0xE8A0B4,white=0xF2F0EC;
        return new Actor(ModelLayers.VILLAGER,skin.painted((x,y,p)->{
            if(y<20&&!(x>=0&&y>=18))return p;
            // The long coat over everything (0,38) and the body in it (16,20): bodice, sash, skirt in folds with a dark hem.
            if(x<28&&y>=38){int d=y-44;if(y<44)return 0xFF000000|blue;if(d<2)return 0xFF000000|white;if(d>=8&&d<10)return 0xFF000000|pink;if(d>=19)return 0xFF000000|dark;return 0xFF000000|(d>=10&&x%4==0?fold:d>=10&&x%4==2?0xAED2F4:blue);}
            if(x>=16&&x<44&&y>=20&&y<38)return 0xFF000000|blue;
            // The arms: the crossed sleeves and the hands' cuffs.
            if(x>=44&&x<60&&y>=22&&y<34)return y<26?p:0xFF000000|(y<29?0xAED2F4:blue);
            if(x>=40&&x<64&&y>=38&&y<46)return 0xFF000000|(y%2==0?blue:0xAED2F4);
            if(x<16&&y>=22&&y<38)return 0xFF000000|(y>=35?0x2A2A30:white);
            return p;})).size(.9375);
    }
    /** Half as tall, with the head of a child on it. */
    static Actor child(Actor a){a.size(.52);var h=a.part("head");h.xScale=h.yScale=h.zScale=1.32F;return a;}
    static void legs(Actor a,double walk,double by){a.turn("right_leg",Math.sin(walk)*by,0,0).turn("left_leg",-Math.sin(walk)*by,0,0);}
    static Actor creeper(){return new Actor(ModelLayers.CREEPER,"entity/creeper/creeper");}
    static Actor chicken(){return new Actor(ModelLayers.CHICKEN,"entity/chicken").turn("body",90,0,0);}
    static Actor enderman(){return new Actor(ModelLayers.ENDERMAN,"entity/enderman/enderman").glow(Tex.of("entity/enderman/enderman_eyes"));}
    static Actor phantom(){return new Actor(ModelLayers.PHANTOM,"entity/phantom").glow(Tex.of("entity/phantom_eyes")).flies();}
    static Actor warden(){return new Actor(ModelLayers.WARDEN,"entity/warden/warden").glow(Tex.of("entity/warden/warden_bioluminescent_layer"));}
    static Actor cart(){return new Actor(ModelLayers.MINECART,"entity/minecart").thing(.375F,0);}
    /** A cart somebody has painted. */
    static Actor cart(int color,float gain){return new Actor(ModelLayers.MINECART,Tex.of("entity/minecart").dyed(Tex.dye(color,gain))).thing(.375F,0);}
    static Actor boat(){var a=new Actor(ModelLayers.createBoatModelName(Boat.Type.OAK),"entity/boat/oak").thing(.375F,90);a.hide("left_paddle","right_paddle");return a;}
    static Actor player(String skin){return new Actor(ModelLayers.PLAYER,skin).hide("ear","cloak");}
    static Actor bat(){return new Actor(ModelLayers.BAT,"entity/bat");}
}
