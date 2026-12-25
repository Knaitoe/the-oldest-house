package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.network.CarryPayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.836: wind, water, a floor that leans: whatever carries whoever is in it. A reader walks on their own client, and the server does not know the
 * step they are making. Sent as their whole motion, every push had taken that step away: in a side wind a reader went forward at half their pace, no
 * jump left the ground, and the air that something shoves ahead of it held back whoever ran from it. A reader is sent only the push now, and their
 * own client adds it to their step ({@link CarryPayload}); what the server keeps of their motion moves along with it. Everything else alive is moved
 * from here.
 */
public final class Carry {
    /** No bound on this side. */
    public static final double FREE=Double.POSITIVE_INFINITY;
    /** What somebody on the ground keeps of their speed from one tick to the next. */
    private static final double KEPT=.546;
    private Carry(){}

    /** A wind that pushes again every so many ticks. Nobody gets on against it better than by the strength of their own next step, and it never drives anybody at more than twice the pace it drives somebody who stands in it. */
    public static void wind(Entity who,Vec3 push,int every){
        if(push.lengthSqr()<1e-12)return;
        double pace=pace(push.length(),every);by(who,push.normalize(),push.length(),pace,pace*2);
    }
    /** How fast a push that comes every so many ticks drives somebody who only stands there. */
    public static double pace(double push,int every){return push/(1-Math.pow(KEPT,every));}
    /** A single shove, or one that leaves them everything they do themselves. */
    public static void by(Entity who,Vec3 push){if(push.lengthSqr()>1e-12)by(who,push.normalize(),push.length(),-FREE,FREE);}
    /** So much more this way: after it no slower along it than {@code least}, and it makes nobody faster than {@code most}. What they do across it is left alone. */
    public static void by(Entity who,Vec3 way,double push,double least,double most){
        who.setDeltaMovement(carried(who.getDeltaMovement(),way,push,least,most));
        if(who instanceof ServerPlayer reader)HousePackets.send(reader,new CarryPayload(way,(float)push,(float)least,(float)most));else who.hurtMarked=true;
    }
    /** The whole rule, for the server and for the reader's own client (CarryClient). */
    public static Vec3 carried(Vec3 motion,Vec3 way,double push,double least,double most){
        double along=motion.dot(way),to=Math.max(least,Math.max(along,Math.min(along+push,most)));
        return motion.add(way.scale(to-along));
    }
}
