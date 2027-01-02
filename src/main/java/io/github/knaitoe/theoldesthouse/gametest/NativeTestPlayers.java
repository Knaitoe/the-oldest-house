package io.github.knaitoe.theoldesthouse.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Real survival abilities and camera behavior, using NeoForge's native mock-connection setup. */
final class NativeTestPlayers {
    private static final Map<UUID,Connection> CONNECTIONS=new HashMap<>();
    private static final Map<UUID,EmbeddedChannel> CHANNELS=new HashMap<>();
    private NativeTestPlayers(){}
    static ServerPlayer survival(GameTestHelper h,String name){
        return survival(h,name,UUID.randomUUID());
    }
    static ServerPlayer survival(GameTestHelper h,String name,UUID id){
        var cookie=CommonListenerCookie.createInitial(new GameProfile(id,name),false);
        var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),cookie.gameProfile(),cookie.clientInformation());
        var connection=new Connection(PacketFlow.SERVERBOUND){@Override public boolean isMemoryConnection(){return true;}};
        var channel=new EmbeddedChannel(connection);NetworkRegistry.configureMockConnection(connection);
        h.getLevel().getServer().getPlayerList().placeNewPlayer(connection,p,cookie);
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);CONNECTIONS.put(p.getUUID(),connection);CHANNELS.put(p.getUUID(),channel);
        if(BEEN.add(id))made(p);
        return p;
    }
    private static final java.util.Set<UUID> BEEN=new java.util.HashSet<>();
    /**
     * 0.4.853: whoever a case has just made is set down wherever the case wants them, often for a moment in something solid. They have not come back into the game there, and for them the House does not look whether they stand in a wall
     * (ComingBack): now and then it had taken one out of the very spot a case was about. Whoever is in the game for the second time has come back.
     */
    private static void made(ServerPlayer p){
        try{var back=io.github.knaitoe.theoldesthouse.labyrinth.ComingBack.class.getDeclaredField("BACK");back.setAccessible(true);((java.util.Map<?,?>)back.get(null)).remove(p.getUUID());}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    /**
     * What the player has been shown since the last look: chat and the action bar, and (0.4.675) every caption said within their
     * hearing, as "Name: “line”" or "“line”". A person's line is a caption (client.SpeechCaptions), not a chat copy, since the owner's
     * note on doubled dialogue; this is what a reader near them would see, as the copies were.
     */
    static java.util.List<String> messages(ServerPlayer p){
        var channel=CHANNELS.get(p.getUUID());channel.runPendingTasks();var out=new java.util.ArrayList<String>();
        Object packet;while((packet=channel.readOutbound())!=null){
            if(packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat)out.add(chat.content().getString());
            io.netty.util.ReferenceCountUtil.release(packet);
        }
        var heard=CAPTIONS.remove(p.getUUID());if(heard!=null)out.addAll(heard);
        return out;
    }
    /** Captions said within each test player's hearing, not yet read by {@link #messages}. */
    private static final Map<UUID,java.util.List<String>> CAPTIONS=new java.util.concurrent.ConcurrentHashMap<>();
    /** How far a caption is seen (client.SpeechCaptions.HEARD). */
    private static final double HEARD=24;
    static{
        io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.SAID.add((a,text)->{
            if(!(a.level() instanceof net.minecraft.server.level.ServerLevel l))return;
            String who=a.speaker();String line=(who==null||who.isBlank()?"":who+": ")+"“"+text+"”";
            for(var p:l.players())if(CHANNELS.containsKey(p.getUUID())&&p.distanceToSqr(a)<HEARD*HEARD&&a.broadcastToPlayer(p))
                CAPTIONS.computeIfAbsent(p.getUUID(),k->new java.util.concurrent.CopyOnWriteArrayList<>()).add(line);
        });
    }
    static java.util.List<net.minecraft.network.protocol.game.ClientboundSoundPacket> sounds(ServerPlayer p){
        var channel=CHANNELS.get(p.getUUID());channel.runPendingTasks();
        var out=new java.util.ArrayList<net.minecraft.network.protocol.game.ClientboundSoundPacket>();
        Object packet;while((packet=channel.readOutbound())!=null){
            if(packet instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound)out.add(sound);
            io.netty.util.ReferenceCountUtil.release(packet);
        }
        return out;
    }
    /** Mixed native effects, for actions that must start one sound and stop another in the same tick. */
    static java.util.List<net.minecraft.network.protocol.Packet<?>> packets(ServerPlayer p){
        var channel=CHANNELS.get(p.getUUID());channel.runPendingTasks();var out=new java.util.ArrayList<net.minecraft.network.protocol.Packet<?>>();
        Object packet;while((packet=channel.readOutbound())!=null){if(packet instanceof net.minecraft.network.protocol.Packet<?> nativePacket)out.add(nativePacket);io.netty.util.ReferenceCountUtil.release(packet);}
        return out;
    }
    /** Sends on what the server is holding for this player until the end of its tick, so a case can read it within the tick. */
    static void flush(ServerPlayer p){var connection=CONNECTIONS.get(p.getUUID());if(connection!=null)connection.flushChannel();}
    static void remove(ServerPlayer p){
        p.server.getPlayerList().remove(p);var connection=CONNECTIONS.remove(p.getUUID());
        if(connection!=null)connection.disconnect(Component.literal("Native test complete"));
        var channel=CHANNELS.remove(p.getUUID());if(channel!=null)channel.finishAndReleaseAll();CAPTIONS.remove(p.getUUID());
    }
}
