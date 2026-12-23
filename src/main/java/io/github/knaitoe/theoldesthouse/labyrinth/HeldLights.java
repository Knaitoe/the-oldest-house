package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * 0.4.830: the lights that move with somebody: a flashlight's spot, a candle or a lamp in the hand, a patrol car's headlamps.
 * <p>
 * Each story hung the game's own light for its own, kept where it was in memory alone, and took it down when it moved on. A server stopped
 * in the middle of The List's hunt or of Pinehook's night left all of them in the world, one more each time; so did a bulb whose ground was
 * away when its two minutes were up, and any of them when the server fell over. And Pinehook's flashlight took the place of the grass it was
 * pointed at. Now they are hung here. A holder has one light, moved by hanging it somewhere else. It hangs only in air or still water, which
 * is there again after it. Two may shine on one cell, which is as bright as the brighter and dark when both have gone. Whoever leaves the
 * game takes theirs along, and as the server stops all go out; what is left after that puts itself out ({@link HeldLightBlock}).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class HeldLights {
    private HeldLights(){}
    /** Whose light it is: what kind it is, whose (a reader's id, a place's base, the cell itself), and which of several. */
    public record Holder(String kind,Object whose,int which){public Holder(String kind,Object whose){this(kind,whose,0);}}
    private record Hung(GlobalPos at,int level){}
    private static final Map<Holder,Hung> HUNG=new HashMap<>();

    public static boolean is(BlockState s){return s.is(LiteraryRegistry.HELD_LIGHT.get());}
    /** Whether a light may be hung in this cell: it is here, and there is nothing in it but air, still water or another of these. */
    public static boolean open(ServerLevel l,BlockPos cell){
        if(!Chunks.here(l,cell))return false;
        var s=l.getBlockState(cell);return s.isAir()||is(s)||s.is(Blocks.WATER)&&s.getFluidState().isSource();
    }
    /**
     * Where a beam from {@code eye} that comes to rest at {@code stop} may hang its light: the first open cell back along it, from this far
     * off what it strikes to two blocks more, or else the eye's own. What stands in a cell (grass, a flower, a lamp) keeps it.
     */
    public static @Nullable BlockPos back(ServerLevel l,Vec3 eye,Vec3 stop,double first){
        var way=eye.subtract(stop);double length=way.length();
        for(double d=first;d<=first+2&&d<length;d+=.5){var cell=BlockPos.containing(stop.add(way.scale(d/length)));if(open(l,cell))return cell;}
        var own=BlockPos.containing(eye);return length<=first+2&&open(l,own)?own:null;
    }
    /** This holder's light in that cell, at a level from 1 to 15, and gone from where it was. False, with the light out, where the cell is not open to one. */
    public static boolean hang(ServerLevel l,Holder holder,BlockPos cell,int level){
        var want=new Hung(GlobalPos.of(l.dimension(),cell.immutable()),level);var old=HUNG.get(holder);
        if(want.equals(old))return true;
        if(!open(l,cell)){out(l.getServer(),holder);return false;}
        HUNG.put(holder,want);settle(l.getServer(),want.at());
        if(old!=null&&!old.at().equals(want.at()))settle(l.getServer(),old.at());
        return true;
    }
    /** This holder's light put out, wherever it is. */
    public static void out(MinecraftServer s,Holder holder){var old=HUNG.remove(holder);if(old!=null)settle(s,old.at());}
    /** Every light of these holders put out. */
    public static void out(MinecraftServer s,Predicate<Holder> whose){for(var holder:List.copyOf(HUNG.keySet()))if(whose.test(holder))out(s,holder);}
    /** Where this holder's light is, or null. */
    public static @Nullable BlockPos of(Holder holder){var hung=HUNG.get(holder);return hung==null?null:hung.at().pos();}

    /**
     * Whether anybody holds the light in this cell. The manor's inside is shown from outside as it is (HouseDimensionMirror), a bulb hung in
     * it too: that copy is held as long as what it is a copy of.
     */
    static boolean held(ServerLevel l,BlockPos cell){
        return level(GlobalPos.of(l.dimension(),cell))>0||l.dimension()==Level.OVERWORLD&&level(GlobalPos.of(HouseDimensions.INTERIOR,cell))>0;
    }
    /** The brightest anybody holds there, or 0. */
    private static int level(GlobalPos at){int best=0;for(var hung:HUNG.values())if(hung.level()>best&&hung.at().equals(at))best=hung.level();return best;}
    /** The cell as bright as it is held, or as it was before. In ground that is away the light sees to itself once that is back. */
    private static void settle(MinecraftServer s,GlobalPos at){
        var l=s.getLevel(at.dimension());if(l==null||!Chunks.here(l,at.pos()))return;
        var there=l.getBlockState(at.pos());int level=level(at);
        if(level==0){if(is(there))l.setBlock(at.pos(),HeldLightBlock.without(there),Block.UPDATE_CLIENTS);return;}
        if(!open(l,at.pos()))return;
        var want=HeldLightBlock.of(level,!there.getFluidState().isEmpty());if(there!=want)l.setBlock(at.pos(),want,Block.UPDATE_CLIENTS);
    }

    @SubscribeEvent public static void left(PlayerEvent.PlayerLoggedOutEvent e){
        var server=e.getEntity().getServer();var id=e.getEntity().getUUID();if(server!=null)out(server,holder->id.equals(holder.whose()));
    }
    /** Before the world is saved for the last time. */
    @SubscribeEvent public static void stopping(ServerStoppingEvent e){out(e.getServer(),holder->true);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){HUNG.clear();}
}
