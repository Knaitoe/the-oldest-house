package io.github.knaitoe.theoldesthouse.gametest;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.830: a server that had been up for hours when it was stopped, and is started again. Its own count of ticks begins at nothing each
 * time, while the world's time goes on; on a test's server, new with its world, the two are nearly the same, and a count that was saved
 * looked right in every case. All of it happens within one tick of the real server, so that nobody else reads the clocks meanwhile, and
 * closing it puts both back.
 */
final class Uptime implements AutoCloseable {
    private static final int HOURS=200_000;
    private final MinecraftServer server;private final Field count;private final ServerLevelData clock;private final int was;private final long time;
    Uptime(MinecraftServer server){
        this.server=server;clock=(ServerLevelData)server.overworld().getLevelData();time=clock.getGameTime();
        try{count=MinecraftServer.class.getDeclaredField("tickCount");count.setAccessible(true);was=count.getInt(server);}
        catch(ReflectiveOperationException x){throw new IllegalStateException(x);}
        up(was+HOURS);
    }
    private void up(int ticks){try{count.setInt(server,ticks);}catch(IllegalAccessException x){throw new IllegalStateException(x);}}
    /** The server was stopped, and is up again: the world's time goes on from where it was, the count of ticks does not. */
    void restarted(){up(was);}
    /** Lets one of the House's own parts live through this many ticks; the rest of the server stands still. */
    void tick(int times,Consumer<ServerTickEvent.Post> part){
        for(int i=0;i<times;i++){up(server.getTickCount()+1);clock.setGameTime(clock.getGameTime()+1);part.accept(new ServerTickEvent.Post(()->true,server));}
    }
    @Override public void close(){up(was);clock.setGameTime(time);}

    /**
     * Tells these parts, and nobody else, that the server has stopped: what they themselves listen for. Afterward another world may be
     * opened in the same game, one that has lived a shorter time.
     */
    static void stopped(MinecraftServer server,Class<?>... parts){
        for(var part:parts){
            if(!part.isAnnotationPresent(EventBusSubscriber.class))continue;
            for(var m:part.getDeclaredMethods()){
                if(!Modifier.isStatic(m.getModifiers())||!m.isAnnotationPresent(SubscribeEvent.class)||m.getParameterCount()!=1||m.getParameterTypes()[0]!=ServerStoppedEvent.class)continue;
                try{m.setAccessible(true);m.invoke(null,new ServerStoppedEvent(server));}catch(ReflectiveOperationException x){throw new IllegalStateException(x);}
            }
        }
    }
}
