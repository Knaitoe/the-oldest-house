package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDeathPortraits;
import io.github.knaitoe.theoldesthouse.house.PortraitProfile;
import java.util.ArrayList;
import java.util.TreeSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/**
 * 0.4.780, who is in the suit at the end of Tether's second line (docs/TETHER_0_4_780.md): one of the players whose first death the
 * House keeps (house.HouseDeathPortraits), picked at random; a portrait only previewed does not count. With none on record, the reader.
 */
public final class TetherSuit {
    private TetherSuit(){}
    public static PortraitProfile pick(MinecraftServer server,ServerPlayer reader,RandomSource random){
        var all=LabyrinthData.get(server).state(HouseDeathPortraits.STATE);var dead=new ArrayList<PortraitProfile>();
        for(var key:new TreeSet<>(all.getAllKeys())){
            var own=all.getCompound(key);if(!own.getBoolean("FirstDeath"))continue;
            var profile=PortraitProfile.decode(own.getString("Profile"));if(profile!=null)dead.add(profile);
        }
        return dead.isEmpty()?PortraitProfile.of(reader):dead.get(random.nextInt(dead.size()));
    }
}
