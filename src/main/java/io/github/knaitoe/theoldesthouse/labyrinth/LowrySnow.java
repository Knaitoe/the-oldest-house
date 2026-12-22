package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.LowrySnowPayload;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.4.795, Until Evening (the owner: "venturing far into the snow is an end of its own"): the snow past the cut.
 * <p>
 * From day 2 a living committed reader past the cut's bend is in the white. The cut runs on west through the drift to its end and opens on
 * a field of snow, {@link LowrySite#WHITE}; there is nothing else past it. The reader walks the field in place: as they near its west,
 * north or south edge they are moved back across it ({@link #SHIFT_X}, {@link #SHIFT_Z}) and the move is kept as their offset, so that
 * how far they have walked and where the cut's mouth is stay true while the ground under them is the same few blocks of snow. At its east
 * edge they are moved back only while the offset is not nothing or the light is gone: otherwise the east edge is the drift, and the cut
 * back to the terminal opens in it where it always did.
 * <p>
 * The terminal's light is behind them, toward the cut's mouth wherever they are, until they are {@link #LIGHT_FOR} from it: then it is
 * gone, and there is no way back (the east edge moves them back too). The walk is counted from how far they move each tick, a running
 * reader's included, a move made for them not. They slow as they go. Once the light is gone and they have walked {@link #LIE_AT}, they
 * lie down in the snow; the white closes, then the dark, and {@link #LIE_FOR} later the House has them, with the ending
 * {@link #ENDING}: the story finished, the stub of their ticket and a quarter theirs, the account and the Witness line given, the world a
 * night on if they are alone in it, and each other reader on the roll keeps that they went down the cut ("WentDown"), as before.
 * <p>
 * A reader who turns back before the light is gone, and walks the offset back to nothing, finds the cut where they left it and is out of
 * the snow. The night and the dawn leave a reader in the snow where they are (UntilEvening); the night does not wait for them. One who
 * logs out in the white is where they stood when they come back, and the snow goes on from its kept offset and walk. Each reader in the
 * snow walks their own white: two readers whose offsets differ, or either of whom is past the light, do not see each other
 * (LowrySnowClient). A client is told the base, the offset, the walk, whether the light is gone, whether they are lying down and whom not
 * to draw ({@link LowrySnowPayload}).
 */
public final class LowrySnow {
    private LowrySnow(){}
    /** The ending of a reader who walked into the snow. */
    public static final String ENDING="walked_into_the_snow";
    /** How far from the cut's mouth the terminal's light is seen; how far they walk before they lie down. */
    public static final int LIGHT_FOR=100,LIE_AT=250;
    /** How far the field moves a reader back across it as they near its edges. */
    static final int SHIFT_X=16,SHIFT_Z=9;
    /** How long a reader lies in the snow before the House has them. */
    static final int LIE_FOR=100;
    /** The most of one tick's move that counts as walking: more is a move made for them. */
    static final double STEP=1.5;
    /** Where the field moves a reader back across it, from the base: past these they are moved. */
    static final double WRAP_WEST=-44.5,WRAP_EAST=-27,WRAP_NORTH=-196.5,WRAP_SOUTH=-187;
    /** The cut's mouth into the field, from the base: where the light is. */
    public static final double MOUTH_X=LowrySite.CUT_END.getX(),MOUTH_Z=LowrySite.CUT_END.getZ()+.5;
    /** How much slower a reader walks at {@link #LIE_AT}. */
    static final double SLOWEST=.5;
    static final ResourceLocation SLOW=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_snow");

    /** One reader's walk in the snow. */
    static final class Walk {
        double walked,lastX,lastZ;int offX,offZ;boolean lost;long lieAt=-1;
        Walk(double x,double z){lastX=x;lastZ=z;}
        boolean moved(){return offX!=0||offZ!=0;}
    }

    /** Whether a point, from the base, is in the white: past the cut's bend, or in the field. */
    static boolean white(double x,double z){
        return x<LowryOut.BEND_X&&z<LowryOut.BEND_Z||field(x,z);
    }
    /** Whether a point, from the base, is in the field of snow past the cut's end. */
    static boolean field(double x,double z){
        var w=LowrySite.WHITE;return x>=w.minX()&&x<w.maxX()+1&&z>=w.minZ()&&z<w.maxZ()+1;
    }
    /** How far the field moves a reader at this point, from the base, across x and z. */
    static int[] shift(double x,double z,boolean back){
        if(!field(x,z))return new int[]{0,0};
        int sx=x<WRAP_WEST?SHIFT_X:x>WRAP_EAST&&back?-SHIFT_X:0;
        int sz=z<WRAP_NORTH?SHIFT_Z:z>WRAP_SOUTH?-SHIFT_Z:0;
        return new int[]{sx,sz};
    }
    /** How far from the cut's mouth a point is, from the base, with the offset. */
    static double fromMouth(double x,double z,int offX,int offZ){return Math.hypot(x+offX-MOUTH_X,z+offZ-MOUTH_Z);}
    /** How far the white lets a reader see, by how far they have walked: from the outside's to five blocks by the cut's end, then to three
     * at {@link #LIE_AT}. */
    public static float fogEnd(double walked,float from){
        if(walked<8)return (float)(from+(5-from)*Math.max(0,walked)/8);
        return (float)(5-2*Math.min(1,(walked-8)/(LIE_AT-8)));
    }
    /** How bright the terminal's light is, by how far from the cut's mouth: gone at {@link #LIGHT_FOR}. */
    public static float light(double from){double f=1-Math.min(1,Math.max(0,from)/LIGHT_FOR);return (float)(.85*f*Math.sqrt(f));}

    // ------------------------------------------------------------------------------------------------ for UntilEvening
    /** Whether this reader is in the snow. */
    static boolean in(UntilEvening.Run r,UUID id){return r.snow.containsKey(id);}
    /** For tests: how far a reader in the snow has walked (-1 if they are not in it). */
    public static double walked(BlockPos b,UUID id){var r=UntilEvening.run(b);var w=r==null?null:r.snow.get(id);return w==null?-1:w.walked;}
    /** For tests: whether a reader in the snow is past the light. */
    public static boolean lost(BlockPos b,UUID id){var r=UntilEvening.run(b);var w=r==null?null:r.snow.get(id);return w!=null&&w.lost;}
    /** For tests: whether a reader is in the snow. */
    public static boolean in(BlockPos b,UUID id){var r=UntilEvening.run(b);return r!=null&&r.snow.containsKey(id);}
    /** A reader logging back in is told again whom not to see. */
    static void loggedIn(UntilEvening.Run r,UUID id){r.snowHide.remove(id);}
    /** 0.4.826: a reader the stay is letting go (home, or eaten) is told that they see everyone again: nothing else would, once they are off
     * the roll, and those they were last told not to see would stay unseen all over the House. */
    static void seen(UntilEvening.Run r,ServerPlayer p){
        var h=r.snowHide.remove(p.getUUID());if(h!=null&&!h.isEmpty())PacketDistributor.sendToPlayer(p,new LowrySnowPayload(r.base,0,0,-1,false,false,List.of()));
    }
    /** For tests: whether a reader is told not to see another. */
    public static boolean hides(BlockPos b,UUID from,UUID other){var r=UntilEvening.run(b);return r!=null&&r.snowHide.getOrDefault(from,Set.of()).contains(other);}
    /** For tests: a reader's offset in the snow. */
    public static int[] offset(BlockPos b,UUID id){var r=UntilEvening.run(b);var w=r==null?null:r.snow.get(id);return w==null?new int[]{0,0}:new int[]{w.offX,w.offZ};}

    /** Each tick of a copy (UntilEvening): each committed living reader past the bend comes into the snow, walks it and is moved back
     * across it, loses the light, lies down and goes. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        boolean open=r.bayDown&&r.day>=1&&r.leg==LowryRide.Leg.AT_BAY,changed=false;
        var told=new HashSet<UUID>();
        for(var p:in){
            var id=p.getUUID();var w=r.snow.get(id);
            double x=p.getX()-r.base.getX(),z=p.getZ()-r.base.getZ();
            if(w==null){
                if(!open||!r.committed.contains(id)||!living(p)||!white(x,z)){slow(p,0);continue;}
                w=new Walk(x,z);r.snow.put(id,w);changed=true;told.add(id);
            }
            if(!living(p)||!r.committed.contains(id)){leave(r,p);changed=true;told.add(id);continue;}
            if(w.lieAt>=0){
                if(r.now-w.lieAt>=LIE_FOR&&end(l,r,p,w)){changed=true;continue;}
                if(p.getForcedPose()!=Pose.SWIMMING)p.setForcedPose(Pose.SWIMMING);slow(p,1);
                continue;
            }
            double d=Math.hypot(x-w.lastX,z-w.lastZ);if(d<=STEP)w.walked+=d;
            if(!white(x,z)){
                // Out of the white the way they came, the offset walked back to nothing: out of the snow. Moved out any other way (aboard
                // the coach on the road out), the same.
                leave(r,p);changed=true;told.add(id);continue;
            }
            var s=shift(x,z,w.moved()||w.lost);
            if(s[0]!=0||s[1]!=0){
                p.teleportTo(l,p.getX()+s[0],p.getY(),p.getZ()+s[1],EnumSet.allOf(RelativeMovement.class),p.getYRot(),p.getXRot());
                w.offX-=s[0];w.offZ-=s[1];x+=s[0];z+=s[1];changed=true;told.add(id);
            }
            w.lastX=x;w.lastZ=z;
            if(!w.lost&&fromMouth(x,z,w.offX,w.offZ)>=LIGHT_FOR){w.lost=true;changed=true;told.add(id);}
            slow(p,SLOWEST*Math.min(1,w.walked/LIE_AT));
            if(w.lost&&w.walked>=LIE_AT){
                w.lieAt=r.now;p.setForcedPose(Pose.SWIMMING);slow(p,1);
                HousePackets.send(p,new HouseFadePayload(LIE_FOR/2,LIE_FOR,20));changed=true;told.add(id);
            }
        }
        // Each reader is told of the snow as it changes for them, and twice a second while they are in it; and whom not to draw. 0.4.826: one
        // off the roll and still here is on their way home, and is told no more.
        var on=in.stream().filter(p->r.roll.contains(p.getUUID())).toList();var hide=hidden(r,on);
        for(var p:on){
            var id=p.getUUID();var h=hide.getOrDefault(id,Set.of());
            boolean again=!h.equals(r.snowHide.getOrDefault(id,Set.of()));
            if(again)r.snowHide.put(id,h);
            if(told.contains(id)||again||r.snow.containsKey(id)&&r.tick%10==0)send(r,p,h);
        }
        if(changed)UntilEvening.save(l,r);
    }
    /** Whom each reader is not to see: those whose offsets differ from theirs, and, for one past the light, everybody, and everybody
     * them. */
    private static Map<UUID,Set<UUID>> hidden(UntilEvening.Run r,List<ServerPlayer> in){
        var out=new HashMap<UUID,Set<UUID>>();
        for(var a:in)for(var b:in){
            if(a==b)continue;var wa=r.snow.get(a.getUUID());var wb=r.snow.get(b.getUUID());
            if(wa==null&&wb==null)continue;
            int ax=wa==null?0:wa.offX,az=wa==null?0:wa.offZ,bx=wb==null?0:wb.offX,bz=wb==null?0:wb.offZ;
            if(wa!=null&&wa.lost||wb!=null&&wb.lost||ax!=bx||az!=bz)out.computeIfAbsent(a.getUUID(),k->new HashSet<>()).add(b.getUUID());
        }
        return out;
    }
    private static void send(UntilEvening.Run r,ServerPlayer p,Set<UUID> hide){
        var w=r.snow.get(p.getUUID());
        PacketDistributor.sendToPlayer(p,w==null?new LowrySnowPayload(r.base,0,0,-1,false,false,List.copyOf(hide))
            :new LowrySnowPayload(r.base,w.offX,w.offZ,(float)w.walked,w.lost,w.lieAt>=0,List.copyOf(hide)));
    }
    /** Out of the snow: the slow walk taken off. */
    private static void leave(UntilEvening.Run r,ServerPlayer p){r.snow.remove(p.getUUID());slow(p,0);}
    private static boolean living(ServerPlayer p){return p.isAlive()&&!p.isSpectator();}
    /** The reader slowed by {@code by} of their walk (1 holds them where they lie); 0 takes it off. */
    static void slow(ServerPlayer p,double by){
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a==null)return;
        if(by<=0){if(a.hasModifier(SLOW))a.removeModifier(SLOW);return;}
        double want=-Math.min(1,by);var m=a.getModifier(SLOW);
        if(m!=null&&Math.abs(m.amount()-want)<.01)return;
        if(m!=null)a.removeModifier(SLOW);
        a.addTransientModifier(new AttributeModifier(SLOW,want,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /**
     * The House has a reader who lay down in the snow: the stub of their ticket and a quarter theirs, home to the hall they came from;
     * their ending and the board day kept, the account and the Witness line given, the world a night on if they are alone in it; each
     * other reader on the roll keeps that they went down the cut; and the stay lets them go. False if the House cannot take them yet.
     */
    private static boolean end(ServerLevel l,UntilEvening.Run r,ServerPlayer p,Walk w){
        if(LabyrinthDoors.isBusy(p))return false;
        if(Talk.waiting(p))Talk.close(p);
        var d=LabyrinthData.get(l.getServer());
        p.setForcedPose(null);slow(p,0);LowryThings.tear(p,r.id);
        {var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);LowryKeepsakes.keepQuarter(p,r.id,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);}
        if(!(LabyrinthDoors.finishTakeAndReturn(p,UntilEvening.PLACE)||LabyrinthDoors.sendBack(p,4,10,24,q->{})))return false;
        var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);int board=LowryAccount.board(r.day);
        own.putString(LowryOut.ENDING,ENDING);own.putInt("SnowDay",board);
        LowryAccount.facts(r,p,own);LowryAccount.complete(p,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        if(l.getServer().getPlayerCount()==1)LowryOut.morning(l.getServer(),r.rideDay);
        String name=p.getGameProfile().getName();
        for(var id:r.roll)if(!id.equals(p.getUUID())){var theirs=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);var went=theirs.getCompound("WentDown");
            went.putInt(name,board);theirs.put("WentDown",went);LiteraryVignettes.save(d,id,UntilEvening.PLACE,theirs);}
        PacketDistributor.sendToPlayer(p,new LowrySnowPayload(r.base,0,0,-1,false,false,List.of()));
        UntilEvening.lose(r,p);UntilEvening.save(l,r);
        if(r.roll.isEmpty())r.ended=true;
        return true;
    }

    // ------------------------------------------------------------------------------------------------ kept with the stay
    static void save(UntilEvening.Run r,CompoundTag t){
        var all=new ListTag();
        for(var e:r.snow.entrySet()){var w=e.getValue();var one=new CompoundTag();one.putUUID("Id",e.getKey());one.putDouble("Walked",w.walked);
            one.putInt("OffX",w.offX);one.putInt("OffZ",w.offZ);one.putDouble("LastX",w.lastX);one.putDouble("LastZ",w.lastZ);one.putBoolean("Lost",w.lost);
            one.putBoolean("Lying",w.lieAt>=0);all.add(one);}
        t.put("Snow",all);
    }
    /** A reader lying down when the stay was saved lies down again as it comes back. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        for(var e:t.getList("Snow",Tag.TAG_COMPOUND)){var one=(CompoundTag)e;if(!one.hasUUID("Id"))continue;
            var w=new Walk(one.getDouble("LastX"),one.getDouble("LastZ"));w.walked=Math.max(0,one.getDouble("Walked"));w.offX=one.getInt("OffX");w.offZ=one.getInt("OffZ");
            w.lost=one.getBoolean("Lost");w.lieAt=one.getBoolean("Lying")?r.now:-1;r.snow.put(one.getUUID("Id"),w);}
    }
}
