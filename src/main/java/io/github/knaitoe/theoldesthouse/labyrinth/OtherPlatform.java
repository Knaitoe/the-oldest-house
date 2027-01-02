package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.HeldViewPayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.808, The Other Platform (docs/OTHER_PLATFORM_0_4_808.md, from docs/design/specs/2026-12-07-three-vignettes-design.md): an
 * empty underground platform; across the line, under a broken light, somebody in the reader's own body, moving about on their own.
 * <p>
 * Eight seconds (0.4.815; it was twenty) after a reader first stands on a platform, a train comes in slowly from the tunnel and stops between the platforms. The
 * only way across is through it. Every eight seconds the lights of one more carriage go out and the doors change; the timetable runs
 * round in forty seconds, so a reader who watches can learn it. In each turn one far door opens onto the far platform (its light comes
 * through) and another onto the track beyond the platform's end (only dark comes through, and water). A reader who steps out onto the
 * track loses two hearts, never the last, and walks round in the dark to the ladder at the near platform's end.
 * <p>
 * Through the windows the figure is seen boarding, walking a carriage or sitting, always a carriage or two away and gone when the reader
 * gets there. Once a reader has been on the train ten seconds (0.4.815), or after their first fall, it is found holding open the door they need
 * in the carriage they are in, half in the doorway, facing the platform. Going through past it is {@code let_it_hold_the_door}: the
 * reader is at the foot of the exit stairs and it is gone. Going any other way is {@code went_the_long_way}; once the reader is out of its
 * carriage it lets the door close.
 * <p>
 * With two or more readers, every second reader in is brought down a different stair onto the far platform, under the broken light; while
 * anybody stands on the far platform no figure is made, so the near reader sees their friend there and cannot tell. Each crosses towards
 * the other's platform. A reader can hold an open door of the train for another with the same right click; the one who goes through it
 * has let it hold the door, and the one who held it has {@code held_it_for_someone} once they are across themselves. The station, the train and the figure are shared.
 * <p>
 * 0.4.815 (docs/OTHER_PLATFORM_0_4_808.md, its 0.4.815 section): before the train it stands across the line where the nearest reader
 * stands, and creeps toward the edge while unseen; each carriage that goes dark is nearer the reader's, and it stands in it; at its door,
 * it turns round to a reader who waits; through its door the reader looks back at themselves from the carriage; gone the long way, it
 * stands where they came down.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class OtherPlatform {
    private OtherPlatform(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.OTHER_PLATFORM;
    /** Never dealt before return depth 16. */
    public static final int DEPTH=16;
    /** How long a reader stands on a platform before the train comes (0.4.815: eight seconds, not twenty); how long between carriages as
     *  it comes in. */
    public static final int WAIT=160,PULL=8;
    /** Every eight seconds a carriage goes dark; the timetable runs round in five turns. */
    public static final int STEP=160,TURNS=5;
    /** How long a reader is on the train before the figure holds a door for them (0.4.815: ten seconds, not twenty). */
    public static final int OFFER=200;
    /** 0.4.815. Before the train: how far the figure has come toward the far platform's edge, at most, and how much nearer it comes in a tick
     *  that nobody is looking at it. */
    public static final double CREEP=3,CREEP_STEP=.04;
    /** 0.4.815. Holding the door: how long the reader it holds it for stands still near it before it turns round to them, how near, and
     *  how far it turns in a tick. */
    public static final int HESITATE=30;public static final double HESITATE_NEAR=5;public static final float TURN=6F;
    /** 0.4.815. Gone through its door: how long the reader looks back out of the carriage, and how long the door stays open for it. */
    public static final int LOOK_BACK=30;
    /** 0.4.815. Gone the long way after it offered: how long it stands where the reader came down, watching them go. */
    public static final int BEHIND=600;
    /** Two hearts. */
    public static final float FALL=4F;
    /** How long the station waits empty before it is put back. */
    public static final int RESET=2400;
    /** How near a door a reader must stand to hold it, and stay to keep holding it. */
    public static final double REACH=2.5;
    /** The carriages going dark in each turn, in order, when no reader is on the train or near it to go dark nearer to. */
    public static final int[] DARK={2,0,3,1,4};
    /** 0.4.815. How many carriages from the reader the carriage going dark in a turn is: three, two, then one and one again. */
    public static int darkGap(int turn){return Math.max(1,4-turn);}
    /**
     * The timetable's turns: in each, the carriages whose near doors are open, the far door onto the platform (carriage, side), the far
     * door onto the track, and the end door that is locked. Every other far door and near door is shut; every other end door is open.
     */
    public record Turn(int[] near,int platformCar,int platformSide,int trackCar,int trackSide,int locked){}
    public static final Turn[] TIMETABLE={
        new Turn(new int[]{0,4},2,1,0,0,1),
        new Turn(new int[]{1,3},3,0,0,1,3),
        new Turn(new int[]{2,4},1,1,4,0,2),
        new Turn(new int[]{0,3},2,0,4,0,0),
        new Turn(new int[]{1,4},1,1,4,1,3)};
    public static final String LET=PlatformTexts.LET,LONG=PlatformTexts.LONG,HELD=PlatformTexts.HELD;

    public static boolean dealable(LabyrinthData d,UUID reader){return d.returnDepth(reader)>=DEPTH;}

    // ------------------------------------------------------------------------------------------------ records
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    public static CompoundTag world(MinecraftServer s){return LiteraryVignettes.shared(LabyrinthData.get(s),PLACE);}
    static void world(MinecraftServer s,CompoundTag t){LiteraryVignettes.shared(LabyrinthData.get(s),PLACE,t);}
    /** Test hook: the station's record changed in place. */
    public static void edit(MinecraftServer s,java.util.function.Consumer<CompoundTag> change){var t=world(s);change.accept(t);world(s,t);}
    public static boolean in(CompoundTag t){return t.getBoolean("In");}
    public static int turn(CompoundTag t){return t.getInt("Turn");}
    static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    @Nullable static BlockPos base(ServerPlayer p){return LiteraryVignettes.base(p,PLACE);}
    static Vec3 rel(ServerPlayer p,BlockPos b){return p.position().subtract(b.getX(),b.getY(),b.getZ());}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static void heard(ServerPlayer p,Vec3 at,SoundEvent s,float volume,float pitch){p.connection.send(new ClientboundSoundPacket(Holder.direct(s),SoundSource.AMBIENT,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));}
    static Vec3 at(BlockPos b,double x,double y,double z){return new Vec3(b.getX()+x,b.getY()+y,b.getZ()+z);}
    static List<ServerPlayer> group(MinecraftServer s,BlockPos b){var out=new ArrayList<ServerPlayer>();for(var q:s.getPlayerList().getPlayers())if(LiteraryVignettes.participant(q)&&inside(q)&&b.equals(base(q)))out.add(q);return out;}
    /** Where a reader is going: the far platform, or the near one for a reader who came down onto the far one. */
    static int target(CompoundTag own){return own.getBoolean("Far")?PlatformSite.NEAR:PlatformSite.FAR;}
    /** Where a reader's account is: by the exit gate, or on the near platform for a reader who crossed the other way. */
    public static BlockPos account(CompoundTag own){return own.getBoolean("Far")?PlatformSite.NEAR_ENDING:PlatformSite.ENDING;}

    public static void build(ServerLevel l,BlockPos b){PlatformSite.build(l,b);}

    // ------------------------------------------------------------------------------------------------ coming in
    /** A reader down the stair: the first onto the near platform, every second one down the other stair onto the far platform. */
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;var t=world(p.server);t.putLong("Base",b.asLong());t.putInt("Empty",0);own.remove("LookFor");
        SceneEvening.begin(p,PLACE,t,own,"Offered","TrainTicks","FellSinceOffer","Boarded","Looked","LookedBack","Falls","HeldFor","Helper","SawHeld","SawBehind","Mirrored","PastIt");
        if(!own.getBoolean("Met")){own.putBoolean("Met",true);int n=t.getInt("Arrivals");t.putInt("Arrivals",n+1);if(n%2==1)own.putBoolean("Far",true);}
        if(own.getBoolean("Far")&&!own.getBoolean("Ready")){var a=PlatformSite.FAR_ARRIVAL;p.teleportTo(p.serverLevel(),b.getX()+a.getX()+.5,b.getY(),b.getZ()+a.getZ()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);}
        own.putInt("Side",side(t,rel(p,b)));
        // 0.4.815: where they came down, for the figure to stand at if they go the long way.
        if(!own.contains("StartX")){var r=rel(p,b);own.putDouble("StartX",r.x);own.putDouble("StartZ",r.z);}
        world(p.server,t);
    }
    /**
     * 0.4.826: where a reader is, by whether there is a train. Where no carriage stands, the space it would fill is the line: just over a
     * platform's edge they are on the platform still, and any further off it they are on the line, not aboard.
     */
    static int side(CompoundTag t,Vec3 r){
        int at=PlatformSite.side(r);if(at!=PlatformSite.ON_TRAIN||in(t))return at;
        for(int i=0;i<Math.min(t.getInt("Building"),PlatformSite.CARS);i++)if(r.x>=PlatformSite.x0(i)-1&&r.x<PlatformSite.x1(i)+2)return at;
        return r.z>PlatformSite.NEAR_Z0-.35?PlatformSite.NEAR:r.z<PlatformSite.FAR_Z1+1.35&&Math.abs(r.x)<=PlatformSite.FAR_X+1?PlatformSite.FAR:PlatformSite.ON_TRACK;
    }

    // ------------------------------------------------------------------------------------------------ the figure
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.LOOKOUT_DOUBLE&&PLACE.id().equals(a.scene());}
    static AABB station(BlockPos b){return new AABB(b.getX()+PlatformSite.WEST,b.getY()+PlatformSite.BOTTOM,b.getZ()+PlatformSite.NORTH,b.getX()+PlatformSite.EAST+1,b.getY()+PlatformSite.TOP+1,b.getZ()+PlatformSite.SOUTH+1);}
    public static @Nullable LiteraryActor figure(ServerLevel l,BlockPos b){for(var a:l.getEntitiesOfClass(LiteraryActor.class,station(b),OtherPlatform::is))if(a.isAlive())return a;return null;}
    static @Nullable LiteraryActor ensure(ServerLevel l,BlockPos b){
        var a=figure(l,b);if(a!=null)return a;
        var at=b.offset(PlatformSite.BROKEN_LIGHT.getX(),0,PlatformSite.BROKEN_LIGHT.getZ());
        if(!Chunks.here(l,at)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)))return null;
        a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.LOOKOUT_DOUBLE,0);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
        a.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);return l.addFreshEntity(a)?a:null;
    }
    static void put(LiteraryActor a,BlockPos b,double x,double y,double z,float yaw,int gesture){
        a.setInvisible(false);a.moveTo(b.getX()+x,b.getY()+y,b.getZ()+z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);a.gesture(gesture);
    }
    /** On the far platform with no train in: under the broken light, at the timetable, on the bench, at the edge; walking between. */
    private static final double[][] ROUND={{-2.5,-12.5,0,0},{-3.5,-13.6,180,0},{-5.5,-14.6,0,4},{2.5,-11.6,0,0},{6.5,-12.5,90,0}};
    /**
     * 0.4.815. On the far platform before the train, with a reader on the near one: it stands across the line from the nearest of them,
     * where they stand, and moves when they move. While nobody is looking at it, it comes a little nearer the edge.
     */
    static boolean mirror(LiteraryActor a,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        ServerPlayer near=null;double best=1e9;
        for(var q:group){var r=rel(q,b);if(side(t,r)!=PlatformSite.NEAR||own(q).getBoolean("Far"))continue;double d=Math.abs(r.x);if(near==null||d<best){near=q;best=d;}}
        if(near==null)return false;
        boolean seen=false;for(var q:group)if(looking(q,a))seen=true;
        double creep=t.getDouble("Creep");if(!seen&&creep<CREEP){creep=Math.min(CREEP,creep+CREEP_STEP);t.putDouble("Creep",creep);}
        double x=Math.max(-PlatformSite.FAR_X,Math.min(PlatformSite.FAR_X,rel(near,b).x)),z=PlatformSite.FAR_Z0+1.5+creep;
        // Never inside the account's stand by the exit gate: in front of it.
        if(Math.abs(x-(PlatformSite.ENDING.getX()+.5))<.9)z=Math.max(z,PlatformSite.ENDING.getZ()+1.5);
        boolean walks=Math.abs(a.getX()-b.getX()-x)>.03;
        put(a,b,x,0,z,0,walks?2:0);
        for(var q:group)if(looking(q,a)){var own=own(q);if(!own.getBoolean("Mirrored")){own.putBoolean("Mirrored",true);save(q,own);cue(q,PlatformTexts.MIRROR);}}
        return true;
    }
    /** Whether a reader is looking at the figure: it is near the middle of what they see. */
    static boolean looking(ServerPlayer q,LiteraryActor a){
        if(a.isInvisible())return false;var to=a.position().add(0,1.4,0).subtract(q.getEyePosition());double d=to.length();
        return d>.1&&d<40&&q.getLookAngle().dot(to.scale(1/d))>.94;
    }
    static void platformRound(LiteraryActor a,BlockPos b,long tick){
        int leg=(int)(tick/140%ROUND.length);int into=(int)(tick%140);var from=ROUND[leg];var to=ROUND[(leg+1)%ROUND.length];
        if(into<80){put(a,b,from[0],0,from[1],(float)from[2],(int)from[3]);return;}
        double k=(into-80)/60.0;double x=from[0]+(to[0]-from[0])*k,z=from[1]+(to[1]-from[1])*k;
        float yaw=(float)(Math.atan2(to[1]-from[1],to[0]-from[0])*180/Math.PI)-90;put(a,b,x,0,z,yaw,2);
    }
    /** On the train: a carriage or two from the reader it is nearest, walking the aisle or sitting; gone when anybody comes close. */
    static void onTrain(LiteraryActor a,BlockPos b,CompoundTag t,List<ServerPlayer> group,long tick){
        var near=nearest(b,group);
        int rc=near==null?2:Math.max(0,Math.min(PlatformSite.CARS-1,carNear(rel(near,b).x)));
        int car;
        if(t.contains("FigCar")){
            // 0.4.815: standing in the aisle of the carriage that went dark last, turned to the reader.
            car=t.getInt("FigCar");double x=PlatformSite.x0(car)+3.5;float yaw=near==null?90:near.getX()-b.getX()>x?-90:90;
            put(a,b,x,0,PlatformSite.AISLE+.5,yaw,0);
        }else{
            car=rc+2<PlatformSite.CARS?rc+2:rc-2;if(car<0)car=rc+1<PlatformSite.CARS?rc+1:rc-1;
            int x0=PlatformSite.x0(car),x1=PlatformSite.x1(car);
            boolean sits=tick/200%2==1;
            if(sits)put(a,b,x1+.5,0,PlatformSite.TRAIN_FAR+1.5,90,4);
            else{double k=(tick%200)/200.0;double x=x0+1.5+(x1-x0-2)*(k<.5?k*2:2-k*2);put(a,b,x,0,PlatformSite.AISLE+.5,k<.5?-90:90,2);}
        }
        for(var q:group)if(q.distanceTo(a)<4||PlatformSite.side(rel(q,b))==PlatformSite.ON_TRAIN&&PlatformSite.car(rel(q,b).x)==car){a.setInvisible(true);break;}
    }
    /** The reader nearest the middle of the line who is not on the far platform; null when there is none. */
    static @Nullable ServerPlayer nearest(BlockPos b,List<ServerPlayer> group){
        ServerPlayer near=null;double best=1e9;for(var q:group){var r=rel(q,b);int s=PlatformSite.side(r);if(s==PlatformSite.FAR||s==PlatformSite.ELSEWHERE)continue;double d=Math.abs(r.x);if(near==null||d<best){near=q;best=d;}}
        if(near==null)for(var q:group){var r=rel(q,b);if(PlatformSite.side(r)==PlatformSite.ELSEWHERE)continue;double d=Math.abs(r.x);if(near==null||d<best){near=q;best=d;}}
        return near;
    }
    /**
     * 0.4.815. The carriage that goes dark in a turn: {@link #darkGap} carriages from the one the nearest reader is in (or nearest to), on
     * the side it went dark last time if there is room, never theirs. With nobody to go dark nearer to, the old order.
     */
    static int nextDark(BlockPos b,CompoundTag t,List<ServerPlayer> group,int turn){
        var near=nearest(b,group);if(near==null)return DARK[Math.floorMod(turn-1,DARK.length)];
        int rc=Math.max(0,Math.min(PlatformSite.CARS-1,carNear(rel(near,b).x)));
        int side=t.contains("FigCar")&&t.getInt("FigCar")<rc?-1:1;
        for(int gap=darkGap(turn);gap>=1;gap--)for(int s:new int[]{side,-side}){int c=rc+s*gap;if(c>=0&&c<PlatformSite.CARS)return c;}
        return rc==0?1:rc-1;
    }
    static int carNear(double x){int c=PlatformSite.car(x);if(c>=0)return c;int best=0;for(int i=1;i<PlatformSite.CARS;i++)if(Math.abs(x-(PlatformSite.x0(i)+3.5))<Math.abs(x-(PlatformSite.x0(best)+3.5)))best=i;return best;}
    /** Holding the door: half in the doorway, on the side away from the open leaf, one arm on the door, facing out. */
    static void holding(LiteraryActor a,BlockPos b,CompoundTag t,BlockPos door){
        boolean far=door.getZ()==PlatformSite.TRAIN_FAR;
        float out=far?180:0;float yaw=t.contains("Turned")?t.getFloat("Turned"):out;
        // Between the jambs the leaves slid back into.
        put(a,b,door.getX()+.5,0,far?door.getZ()+.7:door.getZ()+.3,yaw,3);
    }
    /**
     * 0.4.815. The reader it holds the door for stands still near it: after a moment it turns round, slowly, to look at them, and stays
     * turned to them while it holds the door.
     */
    static void hesitate(LiteraryActor a,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        ServerPlayer q=null;for(var g:group)if(g.getStringUUID().equals(t.getString("HeldFor")))q=g;if(q==null)return;
        var r=rel(q,b);var last=t.contains("SX")?new Vec3(t.getDouble("SX"),0,t.getDouble("SZ")):new Vec3(r.x,0,r.z);
        boolean still=new Vec3(r.x,0,r.z).distanceTo(last)<.06&&q.distanceTo(a)<HESITATE_NEAR;
        t.putDouble("SX",r.x);t.putDouble("SZ",r.z);int n=still?t.getInt("Still")+1:t.contains("Turned")?t.getInt("Still"):0;t.putInt("Still",n);
        if(n<HESITATE&&!t.contains("Turned"))return;
        float now=t.contains("Turned")?t.getFloat("Turned"):a.getYRot();
        var d=q.position().subtract(a.position());float want=(float)(Math.atan2(d.z,d.x)*180/Math.PI)-90F;
        t.putFloat("Turned",net.minecraft.util.Mth.approachDegrees(now,want,TURN));
        var own=own(q);if(!own.getBoolean("Looked")&&Math.abs(net.minecraft.util.Mth.wrapDegrees(want-t.getFloat("Turned")))<TURN){own.putBoolean("Looked",true);save(q,own);cue(q,PlatformTexts.LOOKS);}
    }

    // ------------------------------------------------------------------------------------------------ the train
    static void lamps(ServerLevel l,BlockPos b,CompoundTag t){
        var dark=t.getIntArray("Dark");
        for(int i=0;i<PlatformSite.CARS;i++){boolean off=false;for(int c:dark)if(c==i)off=true;for(var at:PlatformSite.lamps(i))PlatformSite.lamp(l,b,at,!off);}
    }
    /** The carriages dark now. */
    public static int[] dark(CompoundTag t){return t.getIntArray("Dark");}
    /** Which doors the timetable has open in a turn. */
    public static List<BlockPos> open(int turn){
        var s=TIMETABLE[Math.floorMod(turn,TURNS)];var out=new ArrayList<BlockPos>();
        for(int c:s.near())out.add(PlatformSite.nearDoor(c));
        out.add(PlatformSite.farDoor(s.platformCar(),s.platformSide()));out.add(PlatformSite.farDoor(s.trackCar(),s.trackSide()));
        for(int g=0;g<PlatformSite.CARS-1;g++)if(g!=s.locked())out.add(PlatformSite.endDoor(g));
        return out;
    }
    /** The doors as the turn has them, and every held door open whatever the turn says. */
    static void doors(ServerLevel l,BlockPos b,CompoundTag t){
        var open=open(turn(t));var held=held(t);
        for(var d:PlatformSite.doors()){boolean want=open.contains(d)||held.contains(d);var s=l.getBlockState(b.offset(d));
            if(PlatformSite.isDoor(s)&&PlatformSite.isOpen(s)==want)continue;
            // A door the turn shuts waits while anybody stands in it, and shuts once they are through.
            if(!want&&Occupancy.anyone(l,new net.minecraft.world.phys.AABB(b.offset(d)).expandTowards(0,1,0)))continue;
            PlatformSite.door(l,b,d,PlatformSite.facing(d),want);}
    }
    /** The doors being held: the figure's, and every reader's. */
    static List<BlockPos> held(CompoundTag t){
        var out=new ArrayList<BlockPos>();if(!t.getString("HeldFor").isEmpty())out.add(BlockPos.of(t.getLong("HeldDoor")));
        // 0.4.815: the door it held, open a moment longer while the reader who went through it looks back.
        if(t.getInt("KeepFor")>0)out.add(BlockPos.of(t.getLong("KeepDoor")));
        var list=t.getList("Holds",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++)out.add(BlockPos.of(list.getCompound(i).getLong("Door")));return out;
    }
    /** The door of the train, its lower half, that a block of it is part of; null when it is no door of the train. */
    static @Nullable BlockPos door(ServerLevel l,BlockPos b,BlockPos pos){
        var s=l.getBlockState(pos);if(!PlatformSite.isDoor(s))return null;
        var lower=(PlatformSite.upper(s)?pos.below():pos).subtract(b);return PlatformSite.doors().contains(lower)?lower:null;
    }
    /** The door a reader needs in the carriage they are in: towards the platform they are crossing to. */
    static BlockPos needed(CompoundTag own,int car){
        if(own.getBoolean("Far"))return PlatformSite.nearDoor(car);
        for(int k=0;k<PlatformSite.CARS;k++)for(int c:new int[]{car-k,car+k}){if(c<0||c>=PlatformSite.CARS)continue;
            for(int side=0;side<2;side++){var d=PlatformSite.farDoor(c,side);if(PlatformSite.ontoPlatform(d))return d;}}
        return PlatformSite.farDoor(2,0);
    }

    // ------------------------------------------------------------------------------------------------ the station going on
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){step(e.getServer(),e.getServer().getTickCount());}
    public static void step(MinecraftServer s,long tick){
        var t=world(s);if(!t.contains("Base"))return;var b=BlockPos.of(t.getLong("Base"));
        var l=s.getLevel(NovelRooms.dimension(PLACE));if(l==null)return;var group=group(s,b);
        if(group.isEmpty()){int empty=t.getInt("Empty")+1;t.putInt("Empty",empty);
            if(empty>=RESET){world(s,SceneReset.due(l,station(b),t,()->reset(l,b))?new CompoundTag():t);return;}world(s,t);return;}
        if(SceneReset.pending(t)){
            // Put back before anyone plays on; until the whole site is loaded, the scene waits.
            if(SceneReset.readyForReaders(l,station(b))){reset(l,b);world(s,new CompoundTag());for(var q:group){var own=own(q);arrive(q,b,own);save(q,own);}}
            return;}
        t.putInt("Empty",0);
        stale(s,t,group);
        if(tick%20==0)PlatformSite.raise(l,b);
        if(l.random.nextFloat()<.18F)PlatformSite.brokenLight(l,b,l.random.nextFloat()<.35F);
        if(!in(t))coming(l,b,t,group);
        else{int c=t.getInt("Clock")+1;t.putInt("Clock",c);int turn=c/STEP%TURNS;
            if(t.getInt("KeepFor")>0)t.putInt("KeepFor",t.getInt("KeepFor")-1);
            if(turn!=turn(t)){t.putInt("Turn",turn);
                // 0.4.815: each carriage that goes dark is nearer the reader, and it is standing in it.
                if(turn==0){t.putIntArray("Dark",new int[0]);t.remove("FigCar");}
                else{int dc=nextDark(b,t,group,turn);var was=t.getIntArray("Dark");var now=java.util.Arrays.copyOf(was,was.length+1);now[was.length]=dc;t.putIntArray("Dark",now);t.putInt("FigCar",dc);}
                lamps(l,b,t);for(var q:group)if(PlatformSite.side(rel(q,b))==PlatformSite.ON_TRAIN)cue(q,turn==0?PlatformTexts.LIGHTS_BACK:PlatformTexts.GOES_DARK);}
            keepHolds(b,t,group);
            if(tick%5==0)doors(l,b,t);
            if(tick%40==0)water(b,t,group);}
        for(var q:group)fromUnder(l,b,t,q);
        for(var q:group)reader(l,b,t,q);
        figure(l,b,t,group,tick);
        world(s,t);
    }
    /** 0.4.852: no carriage is built round anybody on the line, but one who has left the game is not seen there. Back in it under a train that has come in since, they are up on the platform beside it. */
    private static void fromUnder(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q){
        if(!ComingBack.justNow(q)||!in(t)&&!t.contains("Building"))return;var r=rel(q,b);
        if(r.y>-.6||r.z>=PlatformSite.NEAR_Z0||r.z<PlatformSite.TRAIN_FAR||l.noCollision(q,q.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(q.position()).deflate(1E-4)))return;
        // 0.4.854: on the side that is theirs, the one they came down to or the one they have come out on. Whoever had gone over to the other side of the empty line was set up on that platform, and had crossed without a train.
        var own=own(q);boolean near=own.getBoolean("Far")==own.getBoolean("Ready");int reach=near?PlatformSite.NEAR_X-1:PlatformSite.FAR_X-1;
        ComingBack.set(q,l,at(b,Math.max(-reach,Math.min(reach,r.x)),0,near?PlatformSite.NEAR_Z0+1.7:PlatformSite.FAR_Z1-.7),near?180:0,0);
    }
    /** The train not in yet: eight seconds after someone first stands on a platform it comes, a carriage at a time, unless anybody is on the line. */
    static void coming(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int building=t.contains("Building")?t.getInt("Building"):-1;
        if(building>=0){int k=t.getInt("Pull")+1;t.putInt("Pull",k);if(k<PULL)return;t.putInt("Pull",0);
            // A carriage is not built round anybody who got down onto the line after it started coming: it waits for them.
            if(Occupancy.anyone(l,PlatformSite.footprint(b,building))){t.putInt("Pull",PULL-1);if(l.getGameTime()%100==0)for(var q:group)cue(q,PlatformTexts.WAITS);return;}
            if(building<PlatformSite.CARS){PlatformSite.car(l,b,building);t.putInt("Building",building+1);return;}
            PlatformSite.train(l,b);t.remove("Building");t.putBoolean("In",true);t.putInt("Clock",0);t.putInt("Turn",0);t.putIntArray("Dark",new int[0]);lamps(l,b,t);doors(l,b,t);
            for(var q:group){cue(q,PlatformTexts.IN);heard(q,at(b,0,1,PlatformSite.AISLE),SoundEvents.PISTON_CONTRACT,.6F,.5F);}return;}
        boolean standing=false,onLine=false;for(var q:group){int s=side(t,rel(q,b));if(s==PlatformSite.NEAR||s==PlatformSite.FAR)standing=true;if(s==PlatformSite.ON_TRACK&&Math.abs(rel(q,b).x)<=PlatformSite.TRAIN_X+1)onLine=true;}
        if(!standing&&t.getInt("Wait")==0)return;
        int w=t.getInt("Wait")+1;t.putInt("Wait",w);if(w<WAIT)return;
        if(onLine){if(w%100==0)for(var q:group)cue(q,PlatformTexts.WAITS);return;}
        t.putInt("Building",0);t.putInt("Pull",0);
        for(var q:group){cue(q,PlatformTexts.COMING);heard(q,at(b,-PlatformSite.TRAIN_X,1,PlatformSite.AISLE),SoundEvents.MINECART_RIDING,1F,.5F);}
    }
    /** Water dripping out on the track bed beyond whichever far door opens onto the track. */
    static void water(BlockPos b,CompoundTag t,List<ServerPlayer> group){
        var s=TIMETABLE[turn(t)];var d=PlatformSite.farDoor(s.trackCar(),s.trackSide());var at=at(b,d.getX()+.5,PlatformSite.TRACK,d.getZ()-1.5);
        for(var q:group)if(q.position().distanceTo(at)<12)heard(q,at,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,.8F,.8F);
    }
    /** A reader holding a door keeps it held while they stay by it. */
    static void keepHolds(BlockPos b,CompoundTag t,List<ServerPlayer> group){
        var list=t.getList("Holds",Tag.TAG_COMPOUND);var keep=new ListTag();
        for(int i=0;i<list.size();i++){var h=list.getCompound(i);var door=BlockPos.of(h.getLong("Door"));
            for(var q:group)if(q.getUUID().equals(h.getUUID("Holder"))&&q.position().distanceTo(Vec3.atBottomCenterOf(b.offset(door)))<=REACH+.5){keep.add(h);break;}}
        t.put("Holds",keep);
    }
    @Nullable static ServerPlayer holder(MinecraftServer s,CompoundTag t,BlockPos door){
        var list=t.getList("Holds",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var h=list.getCompound(i);if(BlockPos.of(h.getLong("Door")).equals(door))return s.getPlayerList().getPlayer(h.getUUID("Holder"));}return null;
    }
    /** What becomes of one reader this tick: where they are, what they came through, a fall, the door held for them. */
    static void reader(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q){
        var own=own(q);
        // The look back over (crossed): they are at the foot of the exit stairs, or on the near platform for a reader who came down on the far one.
        int look=own.getInt("LookFor");if(look>1)own.putInt("LookFor",look-1);
        else if(look==1){own.remove("LookFor");boolean back=own.getBoolean("Far");var foot=back?new BlockPos(-2,0,-3):PlatformSite.EXIT_FOOT;
            q.teleportTo(l,b.getX()+foot.getX()+.5,b.getY(),b.getZ()+foot.getZ()+.5,back?0:180,0);cue(q,back?PlatformTexts.THROUGH_NEAR:PlatformTexts.THROUGH);}
        var r=rel(q,b);int now=side(t,r);int was=own.contains("Side")?own.getInt("Side"):now;
        if(now==PlatformSite.ELSEWHERE){save(q,own);return;}
        if(now!=was){
            // 0.4.826: a fall is out of a door of the train; getting down off a platform is not one.
            if(now==PlatformSite.ON_TRACK&&was==PlatformSite.ON_TRAIN){float h=q.getHealth();q.setHealth(Math.max(1F,h-FALL));heard(q,q.position(),SoundEvents.PLAYER_HURT,.8F,1F);
                own.putInt("Falls",own.getInt("Falls")+1);own.putBoolean("FellSinceOffer",true);cue(q,PlatformTexts.FELL);}
            if(now==PlatformSite.ON_TRAIN)own.putBoolean("Boarded",true);
            // 0.4.826: down off the far platform and up the ladder onto the near one, and no train taken: they have crossed nothing, and it is the far platform that is across the line from them now.
            if(was==PlatformSite.ON_TRACK&&now==PlatformSite.NEAR&&own.getBoolean("Far")&&!own.getBoolean("Boarded")&&!own.getBoolean("Ready")){own.remove("Far");own.putDouble("StartX",r.x);own.putDouble("StartZ",r.z);}
            var prev=own.contains("PX")?new Vec3(own.getDouble("PX"),own.getDouble("PY"),own.getDouble("PZ")):r;
            // Moved further than any step, run or stumble in a tick: carried or sent, and through no door.
            boolean bodily=prev.distanceTo(r)>MOVED;
            if(was==PlatformSite.ON_TRAIN&&now==target(own)&&!own.getBoolean("Ready")&&!bodily)crossed(l,b,t,q,own,doorway(own,prev,r));
            // Up off the track onto the platform: by the ladder or the edge, never through a door of the train.
            if(was==PlatformSite.ON_TRACK&&now==target(own)&&own.getBoolean("Boarded")&&!own.getBoolean("Ready")&&!bodily)crossed(l,b,t,q,own,null);
            // Off the train, not through the door it was holding: it lets that door go.
            if(q.getStringUUID().equals(t.getString("HeldFor"))&&now!=PlatformSite.ON_TRAIN)letGo(t,q);
        }
        // Out of its carriage into another: it lets the door go.
        if(now==PlatformSite.ON_TRAIN&&q.getStringUUID().equals(t.getString("HeldFor"))&&PlatformSite.car(r.x)>=0&&PlatformSite.car(r.x)!=t.getInt("HeldCar"))letGo(t,q);
        if(now==PlatformSite.ON_TRAIN&&!own.getBoolean("Ready")){
            own.putInt("TrainTicks",own.getInt("TrainTicks")+1);
            // Once a reader has gone through the door it held, it is gone for everyone: no more offers.
            if(!own.getBoolean("Offered")&&!t.getBoolean("Gone")&&t.getString("HeldFor").isEmpty()&&(own.getInt("TrainTicks")>=OFFER||own.getBoolean("FellSinceOffer"))&&!farOccupied(q.server,b,t)){
                // 0.4.826: only a door of the carriage they are in is held for them. From an end carriage none opens onto the far platform: it waits until they are in one that has such a door.
                int car=PlatformSite.car(r.x);var door=car<0?null:needed(own,car);if(door!=null&&PlatformSite.car(door.getX()+.5)==car){
                    t.putString("HeldFor",q.getStringUUID());t.putLong("HeldDoor",door.asLong());t.putInt("HeldCar",PlatformSite.car(door.getX()+.5));t.remove("Turned");t.putInt("Still",0);t.remove("SX");
                    own.putBoolean("Offered",true);own.remove("FellSinceOffer");cue(q,PlatformTexts.HOLDING);}}
            // By a door another reader holds: told so, once each time they come up to it.
            if(heldNear(q,b,t)){if(!own.getBoolean("SawHeld")){own.putBoolean("SawHeld",true);cue(q,PlatformTexts.HELD_FOR_YOU);}}else own.remove("SawHeld");
        }
        own.putInt("Side",now);own.putDouble("PX",r.x);own.putDouble("PY",r.y);own.putDouble("PZ",r.z);save(q,own);
    }
    /** Whether a reader stands within reach of a door another reader is holding. */
    static boolean heldNear(ServerPlayer q,BlockPos b,CompoundTag t){
        var list=t.getList("Holds",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){var h=list.getCompound(i);if(!h.getUUID("Holder").equals(q.getUUID())&&q.position().distanceTo(Vec3.atBottomCenterOf(b.offset(BlockPos.of(h.getLong("Door")))))<=REACH)return true;}
        return false;
    }
    /** Further than a reader goes on foot in a tick, falling and stumbling included. */
    public static final double MOVED=4;
    /** The door in the train's side a reader went through between two ticks: where their way crossed that wall, at a door. */
    static @Nullable BlockPos doorway(CompoundTag own,Vec3 from,Vec3 to){
        boolean far=!own.getBoolean("Far");double plane=far?PlatformSite.TRAIN_FAR:PlatformSite.TRAIN_NEAR+1;int wall=far?PlatformSite.TRAIN_FAR:PlatformSite.TRAIN_NEAR;
        double x=to.x;if((from.z-plane)*(to.z-plane)<=0&&Math.abs(to.z-from.z)>1e-6)x=from.x+(to.x-from.x)*(plane-from.z)/(to.z-from.z);
        BlockPos best=null;double d=.8;
        for(var door:PlatformSite.doors())if(door.getZ()==wall){double e=Math.abs(door.getX()+.5-x);if(e<=d){d=e;best=door;}}
        return best;
    }
    /**
     * The figure's offer kept only while its reader is in the station, alive and still crossing. One who goes (out, dead, logged off)
     * releases it, and the offer can come to them again once they are back on the train long enough. Their falls stay in their account.
     */
    static void stale(MinecraftServer s,CompoundTag t,List<ServerPlayer> group){
        var id=t.getString("HeldFor");if(id.isEmpty())return;
        for(var q:group)if(q.getStringUUID().equals(id)&&q.isAlive()&&!own(q).getBoolean("Ready"))return;
        t.putString("HeldFor","");
        try{var who=UUID.fromString(id);var d=LabyrinthData.get(s);var own=LiteraryVignettes.personal(d,who,PLACE);
            if(!own.getBoolean("Ready")){own.putBoolean("Offered",false);own.putInt("TrainTicks",0);LiteraryVignettes.save(d,who,PLACE,own);}}
        catch(IllegalArgumentException ignored){}
    }
    static void letGo(CompoundTag t,ServerPlayer q){t.putString("HeldFor","");t.remove("Turned");cue(q,PlatformTexts.LET_GO);}
    /** Whether anybody still crossing stands on the far platform: then no figure is made. One who is across does not count. */
    static boolean farOccupied(MinecraftServer s,BlockPos b,CompoundTag t){for(var q:group(s,b))if(side(t,rel(q,b))==PlatformSite.FAR&&!own(q).getBoolean("Ready"))return true;return false;}
    /** A reader out on the platform they were crossing to: which door they came through says which ending. */
    static void crossed(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q,CompoundTag own,@Nullable BlockPos door){
        if(door!=null&&q.getStringUUID().equals(t.getString("HeldFor"))&&door.equals(BlockPos.of(t.getLong("HeldDoor")))){
            t.putString("HeldFor","");t.putBoolean("Gone",true);var a=figure(l,b);if(a!=null)a.discard();
            // 0.4.815: for a moment they are back in the carriage, looking out through the door it held at themselves, and then it shuts.
            // 0.4.826: until it has they stand just outside it, so that they are what is seen through it whichever carriage it is in; the foot of the exit stairs comes after (reader).
            var held=BlockPos.of(t.getLong("HeldDoor"));boolean far=held.getZ()==PlatformSite.TRAIN_FAR;
            q.teleportTo(l,b.getX()+held.getX()+.5,b.getY(),b.getZ()+held.getZ()+(far?-1.5:2.5),far?180:0,0);own.putInt("LookFor",LOOK_BACK-2);
            t.putLong("KeepDoor",held.asLong());t.putInt("KeepFor",LOOK_BACK-8);own.putBoolean("LookedBack",true);
            HousePackets.send(q,new HeldViewPayload(b.getX()+held.getX()+.5,b.getY()+1.6,b.getZ()+PlatformSite.AISLE+.5,far?180F:0F,4F,LOOK_BACK));
            mark(q,own,LET);return;
        }
        // 0.4.826: out by the door it is holding for somebody else, past it.
        if(door!=null&&!t.getString("HeldFor").isEmpty()&&door.equals(BlockPos.of(t.getLong("HeldDoor"))))own.putBoolean("PastIt",true);
        var by=door==null?null:holder(q.server,t,door);
        // One who held a door for someone has held it for someone, however they come across themselves.
        boolean held=!own.getString("HeldFor").isEmpty();
        if(by!=null&&by!=q){own.putString("Helper",by.getGameProfile().getName());mark(q,own,held?HELD:LET);
            // The holder is told; their own ending waits until they are across too.
            var theirs=own(by);if(!theirs.getBoolean("Ready")){theirs.putString("HeldFor",q.getGameProfile().getName());save(by,theirs);}
            cue(by,PlatformTexts.PASSED);return;}
        if(held){mark(q,own,HELD);return;}
        // 0.4.815: it offered and they went another way: it is standing where they came down, watching them go.
        if(own.getBoolean("Offered")&&own.contains("StartX")){t.putString("Behind",q.getStringUUID());t.putDouble("BehindX",own.getDouble("StartX"));t.putDouble("BehindZ",own.getDouble("StartZ"));t.putInt("BehindFor",BEHIND);}
        mark(q,own,LONG);
    }
    static void mark(ServerPlayer q,CompoundTag own,String outcome){LiteraryVignettes.ready(q,PLACE,own,outcome);}
    /**
     * The figure: out of sight while anybody stands on the far platform, and for good once a reader has gone through the door it held;
     * on the far platform before the train; on it after; at the held door. It goes from sight, never from in front of anyone.
     */
    static void figure(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,long tick){
        if(behind(l,b,t,group))return;
        if(t.getBoolean("Gone")||farOccupied(l.getServer(),b,t)&&t.getString("HeldFor").isEmpty()){var a=figure(l,b);if(a!=null)a.setInvisible(true);return;}
        var a=ensure(l,b);if(a==null)return;
        if(!t.getString("HeldFor").isEmpty()){hesitate(a,b,t,group);holding(a,b,t,BlockPos.of(t.getLong("HeldDoor")));}
        else if(in(t))onTrain(a,b,t,group,tick);
        else if(!mirror(a,b,t,group))platformRound(a,b,tick);
    }
    /**
     * 0.4.815. After a reader it offered the door to went the long way: it stands where they came down, turned to them, for a while,
     * while they are in the station. Only once nobody else is still crossing, so it is never out of its place for anyone.
     */
    static boolean behind(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        var id=t.getString("Behind");if(id.isEmpty())return false;
        if(t.getBoolean("Gone")){t.remove("Behind");return false;}
        int left=t.getInt("BehindFor")-1;t.putInt("BehindFor",left);
        ServerPlayer q=null;for(var g:group)if(g.getStringUUID().equals(id))q=g;
        boolean others=false;for(var g:group)if(!g.getStringUUID().equals(id)&&!own(g).getBoolean("Ready"))others=true;
        if(q==null||others||left<=0){t.remove("Behind");return false;}
        var a=ensure(l,b);if(a==null)return true;
        double x=t.getDouble("BehindX"),z=t.getDouble("BehindZ");var d=rel(q,b).subtract(x,0,z);
        put(a,b,x,0,z,(float)(Math.atan2(d.z,d.x)*180/Math.PI)-90F,0);
        if(looking(q,a)){var own=own(q);if(!own.getBoolean("SawBehind")){own.putBoolean("SawBehind",true);save(q,own);cue(q,PlatformTexts.BEHIND);}}
        return true;
    }

    // ------------------------------------------------------------------------------------------------ hands
    /** A hand on something of the station's; true when it was the station's to answer. */
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        // The grille across the exit stairs folds back and shuts again under anybody's hand.
        if(rel.equals(PlatformSite.GATE)||rel.equals(PlatformSite.GATE.east())){var l=p.serverLevel();var s=l.getBlockState(b.offset(rel));if(!PlatformSite.gate(s))return false;
            boolean open=!PlatformSite.gateOpen(s);PlatformSite.gate(l,b,open);
            l.playSound(null,b.offset(rel),open?net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.8F,1.1F);return true;}
        if(rel.equals(PlatformSite.TIMETABLE)){LiteraryVignettes.open(p,PLACE,own,"Timetable",PlatformTexts.timetable(),b.offset(rel));return true;}
        // The two account boards, before the reader's own is ready or when it is the other one (a ready reader's own opens before this).
        if(rel.equals(PlatformSite.ENDING)||rel.equals(PlatformSite.NEAR_ENDING)){cue(p,rel.equals(account(own))?PlatformTexts.NOT_YET:PlatformTexts.NOT_YOURS);return true;}
        if(PlatformSite.LADDERS.contains(rel)||PlatformSite.LADDERS.contains(rel.below())){cue(p,PlatformTexts.LADDER);return false;}
        return false;
    }
    /** A hand on a door of the train: an open one is held; a shut one does not open; a locked end door says so. */
    @SubscribeEvent(priority=EventPriority.HIGH) public static void doors(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||!inside(p))return;
        var b=base(p);if(b==null)return;var l=p.serverLevel();var door=door(l,b,e.getPos());if(door==null)return;
        e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
        var t=world(p.server);
        if(hold(p,b,t,door))world(p.server,t);
    }
    /** A reader's hand on a door of the train; true when they now hold it. Public for the tests. */
    public static boolean hold(ServerPlayer p,BlockPos b,CompoundTag t,BlockPos door){
        var s=p.serverLevel().getBlockState(b.offset(door));
        if(!PlatformSite.isOpen(s)){cue(p,door.getZ()==PlatformSite.AISLE?PlatformTexts.LOCKED:PlatformTexts.SHUT);return false;}
        if(p.position().distanceTo(Vec3.atBottomCenterOf(b.offset(door)))>REACH)return false;
        var list=t.getList("Holds",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++)if(list.getCompound(i).getUUID("Holder").equals(p.getUUID()))list.remove(i--);
        var h=new CompoundTag();h.putLong("Door",door.asLong());h.putUUID("Holder",p.getUUID());list.add(h);t.put("Holds",list);cue(p,PlatformTexts.YOU_HOLD);return true;
    }

    /** The station put back: no train, no figure. */
    public static void reset(ServerLevel l,BlockPos b){var a=figure(l,b);if(a!=null)a.discard();PlatformSite.clearTrain(l,b);PlatformSite.brokenLight(l,b,false);PlatformSite.gate(l,b,false);}
    public static void clearAll(){}
}
