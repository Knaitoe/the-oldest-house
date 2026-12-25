package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.network.CarryPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;

/** What a reader's own client has been told that moves them: what is to be added to the step they are making, and whole motions that take its place. */
final class Carried {
    private Carried(){}
    record Told(List<CarryPayload> added,int whole){}
    /** Since the last look at what they were sent. */
    static Told told(ServerPlayer p){NativeTestPlayers.flush(p);return in(p,NativeTestPlayers.packets(p));}
    /** In these packets. */
    static Told in(ServerPlayer p,Iterable<? extends Packet<?>> packets){
        var added=new ArrayList<CarryPayload>();int whole=0;
        for(var packet:packets){
            if(packet instanceof ClientboundCustomPayloadPacket custom&&custom.payload() instanceof CarryPayload carry)added.add(carry);
            if(packet instanceof ClientboundSetEntityMotionPacket motion&&motion.getId()==p.getId())whole++;
        }
        return new Told(added,whole);
    }
    /** Fails unless they have been carried since the last look, and each time by something added to their own step. */
    static void byTheirOwnSteps(GameTestHelper h,ServerPlayer p,String what){byTheirOwnSteps(h,p,told(p),what);}
    static void byTheirOwnSteps(GameTestHelper h,ServerPlayer p,Told told,String what){
        h.assertTrue(!told.added().isEmpty()&&told.whole()==0&&!p.hurtMarked,what+" is added to the step a reader is making on their own client, and never sent in its place: "+told.added().size()+" times added, "+told.whole()+" times the whole"+(p.hurtMarked?", and one more to come":""));
    }
}
