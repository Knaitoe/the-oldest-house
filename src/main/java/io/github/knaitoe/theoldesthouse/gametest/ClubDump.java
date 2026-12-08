package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.ClubSite;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import java.nio.file.*;
import java.util.ArrayList;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

/**
 * December 8, the club looked at: when the game is run with {@code -Dthe_oldest_house.clubDump=true}, the club's built blocks (whole, and
 * then with every group broken) and where its people stand are written to build/club-dump, for ClubViewProof to draw from inside the
 * room. Never runs otherwise.
 */
final class ClubDump {
    private ClubDump(){}
    static boolean enabled(){return Boolean.getBoolean("the_oldest_house.clubDump");}
    static void dump(ServerLevel l,BlockPos b,String name){
        if(!enabled())return;
        var lines=new ArrayList<String>();
        for(int x=ClubSite.X0-2;x<=ClubSite.LOT_X1+2;x++)for(int y=-1;y<=ClubSite.HIGH;y++)for(int z=ClubSite.Z0-2;z<=1;z++){
            var s=l.getBlockState(b.offset(x,y,z));if(s.isAir())continue;lines.add(x+" "+y+" "+z+" "+BlockStateParser.serialize(s));}
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,new AABB(b).inflate(40)))if(a.role()==LiteraryActor.STRANGER&&GoodNightPeople.cast(a.phase()))
            lines.add("@ "+(a.getX()-b.getX())+" "+(a.getY()-b.getY())+" "+(a.getZ()-b.getZ())+" "+a.getYRot()+" "+a.phase()+" "+a.gesture());
        try{var dir=Path.of("../build/club-dump");Files.createDirectories(dir);Files.write(dir.resolve(name+".txt"),lines);}catch(Exception e){throw new RuntimeException(e);}
    }
    /** Every group in the room broken, as after the worst of it. */
    static void breakAll(ServerLevel l,BlockPos b){if(!enabled())return;for(int g=0;g<ClubSite.GROUPS.size();g++)ClubSite.breakGroup(l,b,g);}
}
