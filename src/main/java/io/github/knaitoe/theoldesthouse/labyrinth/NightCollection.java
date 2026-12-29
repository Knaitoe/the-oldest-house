package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import com.mojang.math.Transformation;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 0.4.809, The Night Collection (docs/NIGHT_COLLECTION_0_4_809.md, from docs/design/specs/2026-12-07-three-vignettes-design.md): a
 * dark street, something put out on every porch, and a refuse truck working its way down it.
 * <p>
 * The truck is pictures of itself (block displays) moved on the server: cab, body, hopper, and two access panels on its kerb side. It
 * moves at a walking pace from house to house and stops at each. Where it stands it fills its cells, so nobody walks into it, and its
 * panels are blocks a hand can find. Two collectors in high-visibility jackets walk beside it. At each stop the first opens the gate,
 * wheels the bin out to the hopper and tips it, wheels it back up the path, sets it in its place, comes out, and closes the gate
 * carefully with both hands and checks the latch; the second carries the thing put out to the hopper, throws it in, and goes back up the
 * path to look at the porch. They never hurry and never look at the reader; a collector a reader comes within two blocks of says "Mind
 * your back" and waits (the next time, he only waits). At numbers 5, 6 and 7 they leave the bin at the kerb: the truck is running late.
 * <p>
 * When the hopper closes, something inside the truck answers the house, heard by a reader within eight blocks from the hopper or the
 * panel nearest them, and the porch light at that house goes off. While both collectors are up the path, a reader can open a panel: dark
 * behind it, and the house's answer. A panel still open when a collector comes back he shuts without a word, and looks at the reader for
 * a full second, the only time either does; the next stop takes twice as long. Reaching in finds a hand, or a collar, or a sleeve:
 * pulling lets something out past the reader into the dark of the street, a porch light comes on at the house it answered, and the reader
 * keeps a thing from it; letting go leaves it. Each panel lets something out once a stop, and once anything is out the truck stops for
 * good after that stop, the collectors standing by the cab, not looking, the engine running.
 * <p>
 * The first reader past number 4 is asked from its upstairs window to bring the bins back in. Wheeling the three bins left at the kerb
 * back up their paths is the favor; with all three back, number 4's window lights and goes dark. The endings are had in the alley past
 * number 7: {@code done_the_favor} (the bins back, nothing let out), {@code let_something_out}, or {@code walked_away}. The truck, the
 * collectors, the bins and the favor are shared; whoever pulls keeps the thing.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class NightCollection {
    private NightCollection(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.NIGHT_COLLECTION;
    /** Never dealt before return depth 6, nor to a reader who has not been out in the yard. */
    public static final int DEPTH=6;
    /** The collectors, on stranger phases 362 and 363. */
    public static final int FIRST=362,SECOND=363;
    /** The collectors' gestures: wheeling a bin, lifting (tipping or throwing), carrying at the chest, closing a gate with both hands. */
    public static final int WHEEL=1,LIFT=2,CARRY=3,GATE=4;
    /** Walking pace, blocks a tick; the truck's pace between stops. */
    public static final double PACE=.11,DRIVE=.1;
    /** How long the street waits empty before it is put back. */
    public static final int RESET=2400;
    /** How near the truck a reader hears what answers; how near a collector before he waits; how long he looks. */
    public static final double HEAR=8,MIND=2,REACH=4.5;
    public static final int STARE=20;
    /** How long a collector waits on a reader who stays in his way before going round them, in ticks. */
    public static final int PATIENCE=200;
    /** NC-05: by stop, the pause in ticks between the hopper shutting and what answers, and between a panel opening on the dark and
     * what answers behind it. The first stop answers at once, so the street is learned; after that no two keep quite the same time. */
    public static final int[] ANSWER_AFTER={0,12,4,28,8,20,2},PANEL_AFTER={0,20,6,14,30,10,24};
    /** The two exchanges: number 4's window, and a hand in the dark behind a panel. */
    public static final String WINDOW_TALK="collection_window",PANEL_TALK="collection_panel";
    public static final String FAVOR=CollectionTexts.FAVOR,LET_OUT=CollectionTexts.LET_OUT,WALKED=CollectionTexts.WALKED;
    public static boolean collector(int phase){return phase==FIRST||phase==SECOND;}
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&collector(a.phase());}

    public static boolean dealable(LabyrinthData d,UUID p){
        if(d.returnDepth(p)<DEPTH)return false;
        var seen=d.visited(p);for(var y:YardCrossings.ORDINARY)if(seen.contains(y.id()))return true;return false;
    }

    // ------------------------------------------------------------------------------------------------ records
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    public static CompoundTag world(MinecraftServer s){return LiteraryVignettes.shared(LabyrinthData.get(s),PLACE);}
    static void world(MinecraftServer s,CompoundTag t){LiteraryVignettes.shared(LabyrinthData.get(s),PLACE,t);}
    /** Test hook: the street's record changed in place. */
    public static void edit(MinecraftServer s,java.util.function.Consumer<CompoundTag> change){var t=world(s);change.accept(t);world(s,t);}
    static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    @Nullable static BlockPos base(ServerPlayer p){return LiteraryVignettes.base(p,PLACE);}
    static Vec3 rel(ServerPlayer p,BlockPos b){return p.position().subtract(b.getX(),b.getY(),b.getZ());}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    /** A line of what happens, in the chat, not in quotation marks. */
    static void told(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    static void say(ServerPlayer p,String line){p.displayClientMessage(Component.literal("\""+line+"\"").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    static void heard(ServerPlayer p,Vec3 at,SoundEvent s,float volume,float pitch){p.connection.send(new ClientboundSoundPacket(Holder.direct(s),SoundSource.AMBIENT,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));}
    static Vec3 at(BlockPos b,Vec3 r){return new Vec3(b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z);}
    static List<ServerPlayer> group(MinecraftServer s,BlockPos b){var out=new ArrayList<ServerPlayer>();for(var q:s.getPlayerList().getPlayers())if(LiteraryVignettes.participant(q)&&inside(q)&&b.equals(base(q)))out.add(q);return out;}
    static AABB street(BlockPos b){return new AABB(b.getX()+CollectionSite.WEST,b.getY()+CollectionSite.BOTTOM,b.getZ()+CollectionSite.NORTH,b.getX()+CollectionSite.EAST+1,b.getY()+CollectionSite.TOP+1,b.getZ()+CollectionSite.SOUTH+1);}
    static int bit(int k){return 1<<k;}

    // ------------------------------------------------------------------------------------------------ a stop, as the collectors go through it
    /** A stretch of a collector's round: from t0 to t1 he walks a line of points (or stands, facing yaw), with a gesture, carrying or not. */
    record Leg(double t0,double t1,Vec3[] path,float yaw,int gesture){}
    /** Something that happens at a stop, at its time. */
    record Event(double t,int kind){}
    /** What happens at a stop: the gate opened, the bin taken, tipped, the hopper shut, the bin set back (or at the kerb), the gate shut and its latch tried; the thing put out taken and thrown in. */
    public static final int OPEN=0,TAKE_BIN=1,TIP=2,HOPPER=3,SET_BIN=4,SET_KERB=5,CLOSE=6,LATCH=7,TAKE_ITEM=8,THROW=9;
    /** One stop: each collector's round, its events in order, and when it is over. */
    record Script(List<Leg> first,List<Leg> second,List<Event> events,double end){}
    static final Script[] SCRIPTS=new Script[CollectionSite.HOUSES];
    static{for(int k=0;k<CollectionSite.HOUSES;k++)SCRIPTS[k]=script(k);}
    /** Whether the collectors leave the bin at the kerb at this house: numbers 5, 6 and 7. */
    public static boolean kerb(int k){return k>=4;}

    private static final class Round {
        final List<Leg> legs=new ArrayList<>();double t;Vec3 here;
        Round(Vec3 from){here=from;}
        void walk(int gesture,Vec3... to){var pts=new Vec3[to.length+1];pts[0]=here;System.arraycopy(to,0,pts,1,to.length);
            double d=0;for(int i=1;i<pts.length;i++)d+=pts[i].distanceTo(pts[i-1]);double t1=t+Math.max(1,d/PACE);legs.add(new Leg(t,t1,pts,0,gesture));t=t1;here=to[to.length-1];}
        void stand(double ticks,float yaw,int gesture){legs.add(new Leg(t,t+ticks,new Vec3[]{here},yaw,gesture));t+=ticks;}
        void until(double time,float yaw,int gesture){if(time>t)stand(time-t,yaw,gesture);}
    }
    static final float NORTH=180,SOUTH=0,WEST=90;
    static Script script(int k){
        double cx=CollectionSite.path(k)+.5;
        var h=new Vec3(cx,0,-7.4);var hb=new Vec3(cx+1.1,0,-7.6);var go=new Vec3(cx,0,-8.5);var gi=new Vec3(cx,0,-10.6);var porch=new Vec3(cx,0,-13.6);
        var binAt=new Vec3(cx-2,0,-13.9);var itemAt=new Vec3(cx+2,0,-13.9);var kerbAt=new Vec3(cx-1,0,-8.5);var aside=new Vec3(cx+1.3,0,-8.6);
        var events=new ArrayList<Event>();
        var a=new Round(h);var b=new Round(hb);
        a.walk(0,go);events.add(new Event(a.t+6,OPEN));a.stand(12,NORTH,GATE);
        a.walk(0,gi,porch,binAt);events.add(new Event(a.t+5,TAKE_BIN));a.stand(10,NORTH,WHEEL);
        a.walk(WHEEL,porch,gi,go,h);double tip=a.t;events.add(new Event(tip+5,TIP));
        // The second goes in once the gate is open, for the thing put out, and throws it in.
        b.until(events.get(0).t()+10,WEST,0);
        b.walk(0,go,gi,porch,itemAt);events.add(new Event(b.t+6,TAKE_ITEM));b.stand(12,NORTH,CARRY);
        b.walk(CARRY,porch,gi,go,hb);double thrown=b.t+10;events.add(new Event(thrown,THROW));b.stand(15,SOUTH,LIFT);
        double hopper=Math.max(tip+45,thrown+10);events.add(new Event(hopper,HOPPER));a.until(hopper+5,SOUTH,LIFT);
        double set;
        if(!kerb(k)){a.walk(WHEEL,go,gi,porch,binAt);set=a.t+5;events.add(new Event(set,SET_BIN));a.stand(10,NORTH,WHEEL);a.walk(0,porch,gi,go);}
        else{a.walk(WHEEL,kerbAt);set=a.t+5;events.add(new Event(set,SET_KERB));a.stand(10,WEST,WHEEL);a.walk(0,go);}
        // The second back up the path to look at the porch, then out, and aside while the gate is shut.
        b.walk(0,go,gi,porch);b.until(set+15,NORTH,0);b.walk(0,gi,go,aside);double out=b.t;
        // He tries the latch a beat longer at each house; at number 6, twice.
        a.until(out+5,NORTH,0);events.add(new Event(a.t+18,CLOSE));events.add(new Event(a.t+28,LATCH));if(k==5)events.add(new Event(a.t+42,LATCH));a.stand(32+3*k,NORTH,GATE);
        double latched=a.t;a.walk(0,h);b.until(latched,NORTH,0);b.walk(0,hb);
        events.sort(java.util.Comparator.comparingDouble(Event::t));
        return new Script(a.legs,b.legs,events,Math.max(a.t,b.t)+10);
    }
    /** Where a collector is, which way he faces and his gesture, at a time in his round. */
    record Pose(Vec3 at,float yaw,int gesture){}
    static Pose pose(List<Leg> legs,double t){
        Leg leg=legs.get(legs.size()-1);for(var l:legs)if(t<l.t1()){leg=l;break;}
        var pts=leg.path();if(pts.length==1)return new Pose(pts[0],leg.yaw(),leg.gesture());
        double k=Math.max(0,Math.min(1,(t-leg.t0())/(leg.t1()-leg.t0())));double total=0;for(int i=1;i<pts.length;i++)total+=pts[i].distanceTo(pts[i-1]);
        double left=k*total;for(int i=1;i<pts.length;i++){double d=pts[i].distanceTo(pts[i-1]);if(left<=d||i==pts.length-1){var here=pts[i-1].lerp(pts[i],d<1e-6?1:Math.min(1,left/d));
            return new Pose(here,yaw(pts[i-1],pts[i]),leg.gesture());}left-=d;}
        return new Pose(pts[pts.length-1],leg.yaw(),leg.gesture());
    }
    static boolean walking(List<Leg> legs,double t){for(var l:legs)if(t<l.t1())return l.path().length>1;return false;}
    static float yaw(Vec3 from,Vec3 to){return (float)(Math.atan2(to.z-from.z,to.x-from.x)*180/Math.PI)-90;}
    /** Up a path: inside the front wall. */
    static boolean upThePath(Vec3 r){return r.z<CollectionSite.FRONT_WALL;}

    // ------------------------------------------------------------------------------------------------ the truck
    /** A part of the truck as a picture of a block: what it is, then from and to, x from its nose, y from the ground, z on the street. */
    record Part(CollectionBlock.Kind kind,double x0,double y0,double z0,double x1,double y1,double z1){
        /** Its picture: the truck's own parts face west, its nose; the panels face the kerb. Looked up when needed, not at class load. */
        BlockState state(){return CollectionBlock.of(kind,kind==CollectionBlock.Kind.PANEL?net.minecraft.core.Direction.NORTH:net.minecraft.core.Direction.WEST);}
    }
    static final List<Part> PARTS=new ArrayList<>();
    /** Which parts are the panels. */
    static final int PANEL0,PANEL1;
    static{
        // The cab with its windscreen, the body with its chevron band, the hopper with its mouth and blade at the rear, the chassis under them.
        PARTS.add(new Part(CollectionBlock.Kind.TRUCK_CAB,0,.55,-5.9,2.4,3,-3.1));
        PARTS.add(new Part(CollectionBlock.Kind.TRUCK_BODY,2.4,.55,-5.95,8.6,3.5,-3.05));
        PARTS.add(new Part(CollectionBlock.Kind.TRUCK_HOPPER,8.6,.55,-5.9,10,2.8,-3.1));
        PARTS.add(new Part(CollectionBlock.Kind.TRUCK_CHASSIS,.2,.35,-5.8,9.8,.55,-3.2));
        // The wheels as long as they are high, so their faces read round from the side.
        for(double wx:new double[]{.6,5.2,6.6}){PARTS.add(new Part(CollectionBlock.Kind.TRUCK_WHEEL,wx,0,-6,wx+.95,.95,-5.65));PARTS.add(new Part(CollectionBlock.Kind.TRUCK_WHEEL,wx,0,-3.35,wx+.95,.95,-3));}
        PARTS.add(new Part(CollectionBlock.Kind.TRUCK_BEACON,.4,3,-5.5,.8,3.3,-5.1));PARTS.add(new Part(CollectionBlock.Kind.TRUCK_BEACON,.4,3,-3.9,.8,3.3,-3.5));
        PARTS.add(new Part(CollectionBlock.Kind.TRUCK_LIFT,8.9,.3,-6.15,9.9,1,-5.9));
        PANEL0=PARTS.size();PARTS.add(new Part(CollectionBlock.Kind.PANEL,4.05,1.05,-6.03,4.95,1.95,-5.95));
        PANEL1=PARTS.size();PARTS.add(new Part(CollectionBlock.Kind.PANEL,6.05,1.05,-6.03,6.95,1.95,-5.95));
    }
    /** Test hook: what the truck's pictures show. */
    public static List<BlockState> truckLooks(){return PARTS.stream().map(Part::state).toList();}
    static final String TAG="night_collection";
    /** Where the truck's pictures stand: the middle of the truck, so its whole length is inside the box the client draws it by. */
    static Vec3 origin(BlockPos b,double nose){return new Vec3(b.getX()+nose+5,b.getY(),b.getZ()-4.5);}
    static CompoundTag transformation(Vector3f translation,Quaternionf left,Vector3f scale){
        return (CompoundTag)Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE,new Transformation(translation,left,scale,new Quaternionf())).getOrThrow();
    }
    static @Nullable Display.BlockDisplay display(ServerLevel l,BlockState state,Vec3 at,Vector3f translation,Quaternionf left,Vector3f scale,float width,float height){
        var tag=new CompoundTag();tag.putString("id","minecraft:block_display");tag.put("block_state",NbtUtils.writeBlockState(state));
        tag.put("transformation",transformation(translation,left,scale));tag.putInt("teleport_duration",2);tag.putInt("interpolation_duration",4);
        tag.putFloat("width",width);tag.putFloat("height",height);tag.putFloat("view_range",3F);
        var e=EntityType.loadEntityRecursive(tag,l,c->{c.moveTo(at.x,at.y,at.z,0,0);return c;});
        if(!(e instanceof Display.BlockDisplay d))return null;d.addTag(TAG);return l.addFreshEntity(d)?d:null;
    }
    static void restate(Display.BlockDisplay d,BlockState state){var tag=d.saveWithoutId(new CompoundTag());tag.put("block_state",NbtUtils.writeBlockState(state));d.load(tag);}
    static void retransform(Display.BlockDisplay d,Vector3f translation,Quaternionf left,Vector3f scale){
        var tag=d.saveWithoutId(new CompoundTag());tag.put("transformation",transformation(translation,left,scale));tag.putInt("start_interpolation",0);d.load(tag);
    }
    static List<Display.BlockDisplay> truck(ServerLevel l,CompoundTag t){
        var out=new ArrayList<Display.BlockDisplay>();var list=t.getList("Truck",Tag.TAG_STRING);
        for(int i=0;i<list.size();i++){var e=l.getEntity(UUID.fromString(list.getString(i)));if(e instanceof Display.BlockDisplay d)out.add(d);}
        return out;
    }
    /** The truck's pictures made where it stands, if they are not there; nothing is made where the street's entities are not loaded. */
    static List<Display.BlockDisplay> ensureTruck(ServerLevel l,BlockPos b,CompoundTag t){
        var have=truck(l,t);if(have.size()==PARTS.size())return have;
        double nose=t.getDouble("Nose");var at=origin(b,nose);var pos=BlockPos.containing(at);
        if(!Chunks.here(l,pos)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(pos)))return List.of();
        for(var d:have)d.discard();
        var ids=new ListTag();var out=new ArrayList<Display.BlockDisplay>();
        for(int i=0;i<PARTS.size();i++){var p=PARTS.get(i);var state=(i==PANEL0||i==PANEL1)&&t.getBoolean("AtStop")?Blocks.AIR.defaultBlockState():p.state();
            var d=display(l,state,at,new Vector3f((float)(p.x0()-5),(float)p.y0(),(float)(p.z0()+4.5)),new Quaternionf(),new Vector3f((float)(p.x1()-p.x0()),(float)(p.y1()-p.y0()),(float)(p.z1()-p.z0())),12F,4F);
            if(d==null){for(var m:out)m.discard();return List.of();}out.add(d);ids.add(StringTag.valueOf(d.getStringUUID()));}
        t.put("Truck",ids);return out;
    }
    static void moveTruck(ServerLevel l,BlockPos b,CompoundTag t){var at=origin(b,t.getDouble("Nose"));for(var d:ensureTruck(l,b,t))d.teleportTo(at.x,at.y,at.z);}
    static void clearTruck(ServerLevel l,CompoundTag t){for(var d:truck(l,t))d.discard();t.remove("Truck");}
    /** The truck standing at a stop: its cells filled, its panels blocks a hand can find, their pictures put away. */
    static void park(ServerLevel l,BlockPos b,CompoundTag t,int k){
        fill(l,b,t,k);
        var parts=truck(l,t);if(parts.size()==PARTS.size()){restate(parts.get(PANEL0),Blocks.AIR.defaultBlockState());restate(parts.get(PANEL1),Blocks.AIR.defaultBlockState());}
    }
    /** The truck's stand at a stop, a hair inside its sides: somebody leaning on it is not in it. */
    static AABB standing(BlockPos b,int k){double x=b.getX()+CollectionSite.stopNose(k);return new AABB(x,b.getY(),b.getZ()+CollectionSite.TRUCK_N,x+CollectionSite.LENGTH,b.getY()+3,b.getZ()+CollectionSite.TRUCK_S).deflate(1e-3);}
    /**
     * The parked truck's cells filled, its panels among them. 0.4.826: with somebody in it, the cells from them out to the road stay open, so
     * a truck that parks round a reader never shuts them in, whether it moves on or not (on the pavement side there may be a lamp post); those
     * are filled when they are out.
     */
    static void fill(ServerLevel l,BlockPos b,CompoundTag t,int k){
        int x0=(int)Math.floor(CollectionSite.stopNose(k)),x1=(int)Math.ceil(CollectionSite.stopNose(k)+CollectionSite.LENGTH)-1;boolean gap=false;
        for(int x=x0;x<=x1;x++){boolean open=false;
            for(int z=(int)CollectionSite.TRUCK_N;z<(int)CollectionSite.TRUCK_S;z++){
                open=open||Occupancy.anyone(l,new AABB(b.getX()+x,b.getY(),b.getZ()+z,b.getX()+x+1,b.getY()+3,b.getZ()+z+1).deflate(1e-3));
                for(int y=0;y<=2;y++){var c=new BlockPos(x,y,z);var at=b.offset(c);var s=l.getBlockState(at);int w=c.equals(CollectionSite.panel(k,0))?0:c.equals(CollectionSite.panel(k,1))?1:-1;
                    if(open){if(s.is(Blocks.BARRIER)||CollectionBlock.is(s,CollectionBlock.Kind.PANEL))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
                    else if(NavigationAids.isClear(s)||w>=0&&s.is(Blocks.BARRIER))l.setBlock(at,w>=0?CollectionBlock.of(CollectionBlock.Kind.PANEL,net.minecraft.core.Direction.NORTH,(t.getInt("Panels")&bit(w))!=0?1:0):Blocks.BARRIER.defaultBlockState(),Block.UPDATE_CLIENTS);}}
            gap|=open;}
        if(gap)t.putBoolean("Gap",true);else t.remove("Gap");
    }
    static void unpark(ServerLevel l,BlockPos b,CompoundTag t,int k){
        for(var c:CollectionSite.footprint(k)){var at=b.offset(c);var s=l.getBlockState(at);if(s.is(Blocks.BARRIER)||CollectionBlock.is(s,CollectionBlock.Kind.PANEL))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
        var parts=truck(l,t);if(parts.size()==PARTS.size()){restate(parts.get(PANEL0),PARTS.get(PANEL0).state());restate(parts.get(PANEL1),PARTS.get(PANEL1).state());}
        t.remove("Gap");
    }

    // ------------------------------------------------------------------------------------------------ the collectors
    static @Nullable LiteraryActor collector(ServerLevel l,BlockPos b,int phase){for(var a:l.getEntitiesOfClass(LiteraryActor.class,street(b),x->x.role()==LiteraryActor.STRANGER&&x.phase()==phase))if(a.isAlive())return a;return null;}
    static @Nullable LiteraryActor ensure(ServerLevel l,BlockPos b,int phase,Vec3 r){
        var a=collector(l,b,phase);if(a!=null)return a;
        var at=BlockPos.containing(at(b,r));if(!Chunks.here(l,at)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)))return null;
        a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,phase);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
        a.moveTo(b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z,WEST,0);return l.addFreshEntity(a)?a:null;
    }
    static void place(@Nullable LiteraryActor a,BlockPos b,Vec3 r,float yaw,int gesture){
        if(a==null)return;a.setInvisible(false);a.moveTo(b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);a.gesture(gesture);
    }
    /** Where each collector is now, on the street (first, second). */
    static Vec3[] where(CompoundTag t){
        double nose=t.getDouble("Nose");
        if(t.getBoolean("AtStop")&&!t.getBoolean("Halted")){var s=SCRIPTS[t.getInt("Stop")];double c=t.getDouble("Clock");return new Vec3[]{pose(s.first(),c).at(),pose(s.second(),c).at()};}
        if(t.getBoolean("Halted"))return new Vec3[]{new Vec3(nose+1.2,0,-7.4),new Vec3(nose+.1,0,-7.6)};
        return new Vec3[]{new Vec3(nose+9.5,0,-7.4),new Vec3(nose+10.6,0,-7.6)};
    }

    // ------------------------------------------------------------------------------------------------ coming in
    public static void build(ServerLevel l,BlockPos b){CollectionSite.build(l,b);}
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;var t=world(p.server);
        if(!t.contains("Base")){t.putDouble("Nose",CollectionSite.START_NOSE);t.putInt("Stop",0);}
        t.putLong("Base",b.asLong());t.putInt("Empty",0);t.putBoolean("Going",true);own.putBoolean("Met",true);
        SceneEvening.begin(p,PLACE,t,own,"Pulled","Lights","Opened","Seen","Heard","PanelAnswers","Bins","Rounds","Asked","Answered","StreetAsked","TruckWas","SawTurn");
        world(p.server,t);
    }
    /** Where a reader's account is: on the alley wall. */
    public static BlockPos account(){return CollectionSite.ENDING;}

    // ------------------------------------------------------------------------------------------------ the street going on
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){step(e.getServer(),e.getServer().getTickCount());}
    public static void step(MinecraftServer s,long tick){
        var t=world(s);if(!t.contains("Base"))return;var b=BlockPos.of(t.getLong("Base"));
        var l=s.getLevel(NovelRooms.dimension(PLACE));if(l==null)return;var group=group(s,b);
        if(group.isEmpty()){int empty=t.getInt("Empty")+1;t.putInt("Empty",empty);
            if(empty>=RESET){world(s,SceneReset.due(l,street(b),t,()->reset(l,b,t))?new CompoundTag():t);return;}world(s,t);return;}
        if(SceneReset.pending(t)){
            // Put back before anyone plays on; until the whole site is loaded, the scene waits.
            if(SceneReset.readyForReaders(l,street(b))){reset(l,b,t);world(s,new CompoundTag());for(var q:group){var own=own(q);arrive(q,b,own);save(q,own);}}
            return;}
        t.putInt("Empty",0);
        if(!t.getBoolean("Gone"))truckStep(l,b,t,group,tick);
        carried(l,b,t,group);
        window(l,b,t,group);
        for(var q:group)reader(l,b,t,q);
        world(s,t);
    }
    static void truckStep(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,long tick){
        if(tick%60==0)for(var q:group){var at=origin(b,t.getDouble("Nose"));if(q.position().distanceTo(at)<28)heard(q,at.add(0,1,0),SoundEvents.MINECART_RIDING,.35F,.45F);}
        int k=t.getInt("Stop");
        // Somebody in the parked truck, or just out of it: its cells opened round them, or closed behind them.
        if(t.getBoolean("AtStop")&&k<CollectionSite.HOUSES&&Chunks.all(l,standing(b,k))&&(t.getBoolean("Gap")||Occupancy.anyone(l,standing(b,k))))fill(l,b,t,k);
        if(t.getBoolean("Halted")){afterHalt(l,b,t,group);moveTruck(l,b,t);collectors(l,b,t,group);return;}
        if(!t.getBoolean("AtStop")){
            if(!t.getBoolean("Going")){moveTruck(l,b,t);collectors(l,b,t,group);return;}
            double target=k<CollectionSite.HOUSES?CollectionSite.stopNose(k):CollectionSite.GONE_NOSE;double nose=t.getDouble("Nose");
            double next=Math.max(target,nose-drive(k));
            // Nobody is driven into or parked on: with anyone on the road just ahead of it, or where it will stand, it waits short of
            // them, its engine running; past the collectors' patience it goes on, and parks round whoever is still there.
            var cells=new ArrayList<BlockPos>();if(k<CollectionSite.HOUSES&&next<target+1.5)for(var c:CollectionSite.footprint(k))cells.add(b.offset(c));
            boolean blocked=Occupancy.anyone(l,ahead(b,next))||Occupancy.anyone(l,cells);
            int held=blocked?t.getInt("Held")+1:0;t.putInt("Held",held);
            if(blocked&&held<=PATIENCE){moveTruck(l,b,t);collectors(l,b,t,group);
                if(tick%40==0)for(var q:group){var at=origin(b,nose);if(q.position().distanceTo(at)<24)heard(q,at.add(0,1,0),SoundEvents.MINECART_INSIDE,.5F,.5F);}return;}
            nose=next;t.putDouble("Nose",nose);moveTruck(l,b,t);collectors(l,b,t,group);
            if(nose<=target){
                if(k>=CollectionSite.HOUSES){clearTruck(l,t);t.putBoolean("Gone",true);for(int p:new int[]{FIRST,SECOND}){var a=collector(l,b,p);if(a!=null)a.discard();}return;}
                t.putInt("Held",0);t.putBoolean("AtStop",true);t.putDouble("Clock",0);t.putInt("Fired",0);t.putInt("Panels",0);t.putInt("Released",0);t.remove("PanelHeard");park(l,b,t,k);}
            return;
        }
        // A parked truck can also lose an entity on reload; restore its visual assembly before the stop continues.
        if(ensureTruck(l,b,t).size()!=PARTS.size())return;
        var script=SCRIPTS[k];
        voices(l,b,t,group,k);
        // A collector who comes back to an open panel shuts it, and looks at the reader for a full second.
        if(t.getInt("Stare")>0){t.putInt("Stare",t.getInt("Stare")-1);collectors(l,b,t,group);return;}
        var pos=where(t);
        if(t.getInt("Panels")!=0&&(!upThePath(pos[0])||!upThePath(pos[1]))){
            int who=!upThePath(pos[0])?0:1;int panels=t.getInt("Panels");String opener=t.getString("Opener"+((panels&bit(who))!=0?who:1-who));
            shutPanels(l,b,t,k);t.putInt("Stare",STARE);t.putInt("StareBy",who);t.putBoolean("SlowNext",true);
            // He looks at whoever opened the panel on his side, or the other if his side is shut, if they are still on the street;
            // otherwise at the nearest reader.
            ServerPlayer near=null;double best=1e9;for(var q:group){if(q.getStringUUID().equals(opener)){near=q;break;}double d=q.position().distanceTo(at(b,pos[who]));if(d<best){best=d;near=q;}}
            if(near!=null){t.putString("StareAt",near.getStringUUID());var own=own(near);own.putBoolean("Seen",true);save(near,own);}
            collectors(l,b,t,group);return;
        }
        // A reader in a walking collector's way: "Mind your back," the first time; after that he only waits.
        double c=t.getDouble("Clock");boolean waits=false;
        for(int i=0;i<2;i++){if(!walking(i==0?script.first():script.second(),c))continue;
            for(var q:group){var r=rel(q,b);if(Math.hypot(r.x-pos[i].x,r.z-pos[i].z)<MIND){waits=true;mind(t,q,group,b,pos[i]);}}}
        // He waits, but not for ever: past his patience he goes round them (collectors() steps him aside) and the round goes on.
        int waited=waits?t.getInt("Waited")+1:0;t.putInt("Waited",waits?waited:0);
        if(waits&&waited>PATIENCE)waits=false;
        t.putBoolean("Waiting",waits);
        if(!waits){c+=t.getBoolean("Slow")?.5:1;t.putDouble("Clock",c);}
        int fired=t.getInt("Fired");
        while(fired<script.events().size()&&script.events().get(fired).t()<=c){fire(l,b,t,group,k,script.events().get(fired).kind());fired++;}
        t.putInt("Fired",fired);
        collectors(l,b,t,group);
        if(c>=script.end()){
            if(t.getBoolean("Halt")){t.putBoolean("Halted",true);for(var q:group)if(q.position().distanceTo(at(b,CollectionSite.hopper(k)))<24)cue(q,CollectionTexts.STOPPED);return;}
            if(t.getInt("AnswerIn")>0){t.remove("AnswerIn");answer(l,b,t,group,k);}
            unpark(l,b,t,k);t.putBoolean("AtStop",false);t.putInt("Stop",k+1);t.putBoolean("Slow",t.getBoolean("SlowNext"));t.putBoolean("SlowNext",false);
        }
    }
    /** The truck's pace on to a stop: the drives on to numbers 3 and 4 are the shortest, so the middle of the street does not sag. */
    static double drive(int k){return k==2||k==3?DRIVE*2:DRIVE;}
    /** The road just ahead of the truck's nose as it drives west. */
    static AABB ahead(BlockPos b,double nose){return new AABB(b.getX()+nose-1,b.getY(),b.getZ()+CollectionSite.TRUCK_N,b.getX()+nose,b.getY()+3,b.getZ()+CollectionSite.TRUCK_S);}
    static void mind(CompoundTag t,ServerPlayer q,List<ServerPlayer> group,BlockPos b,Vec3 by){
        var minded=t.getList("Minded",Tag.TAG_STRING);for(int i=0;i<minded.size();i++)if(minded.getString(i).equals(q.getStringUUID()))return;
        minded.add(StringTag.valueOf(q.getStringUUID()));t.put("Minded",minded);
        for(var o:group)if(o.position().distanceTo(at(b,by))<12)say(o,CollectionTexts.MIND);
    }
    /** The collectors where their round has them; between stops, walking by the hopper; when the truck has stopped for good, by the cab; into the dark at the end. */
    static void collectors(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        var pos=where(t);
        for(int i=0;i<2;i++){
            int phase=i==0?FIRST:SECOND;var r=pos[i];
            var a=ensure(l,b,phase,r);if(a==null)continue;
            if(r.x<CollectionSite.DARK_X+.6){if(a.isInvisible())a.discard();else a.setInvisible(true);continue;}
            float yaw;int gesture;
            if(t.getBoolean("AtStop")&&!t.getBoolean("Halted")){var s=SCRIPTS[t.getInt("Stop")];var p=pose(i==0?s.first():s.second(),t.getDouble("Clock"));yaw=p.yaw();gesture=p.gesture();}
            else{yaw=WEST;gesture=0;}
            // Going round anybody where he would stand: a step to whichever side is open, never into a wall or a post.
            for(var q:group){var d=rel(q,b);if(Math.hypot(d.x-r.x,d.z-r.z)<.9){r=round(l,b,r,d);break;}}
            // Stopped for good, after every porch light has come on: both turn to the nearest reader together.
            if(t.getBoolean("Halted")&&t.getInt("HaltedFor")>=ALL_LIGHTS+TURN){ServerPlayer near=null;double best=1e9;
                for(var q:group){double d=q.position().distanceTo(at(b,r));if(d<best){best=d;near=q;}}
                if(near!=null){var d=rel(near,b);yaw=yaw(r,new Vec3(d.x,0,d.z));}}
            if(t.getInt("Stare")>0&&t.getInt("StareBy")==i){var who=t.getString("StareAt");for(var q:group)if(q.getStringUUID().equals(who)){var d=rel(q,b);yaw=yaw(r,new Vec3(d.x,0,d.z));}gesture=0;}
            place(a,b,r,yaw,gesture);
        }
        carriedByCollectors(l,b,t,pos);
    }

    /** A step aside from a reader at r: away from them if that cell is open, else the other way, else toward the road or the house. */
    static Vec3 round(ServerLevel l,BlockPos b,Vec3 r,Vec3 reader){
        double away=r.x>=reader.x?1:-1;
        for(var s:new Vec3[]{new Vec3(r.x+away,r.y,r.z),new Vec3(r.x-away,r.y,r.z),new Vec3(r.x,r.y,r.z+1),new Vec3(r.x,r.y,r.z-1)})if(open(l,b,s))return s;
        return r;
    }
    /** Room to stand: nothing solid at a collector's feet or head. */
    static boolean open(ServerLevel l,BlockPos b,Vec3 r){
        var at=BlockPos.containing(b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z);
        return l.getBlockState(at).getCollisionShape(l,at).isEmpty()&&l.getBlockState(at.above()).getCollisionShape(l,at.above()).isEmpty();
    }
    /** How long a truck stopped for good stands before every porch light on the street comes on; how long after that they turn. */
    public static final int ALL_LIGHTS=300,TURN=20;
    static void afterHalt(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int n=t.getInt("HaltedFor")+1;t.putInt("HaltedFor",n);
        // 0.4.826: who sees them turn (2), and who comes on them already turned (1): their account does not have them looking away.
        if(n==ALL_LIGHTS+TURN||n>ALL_LIGHTS+TURN&&n%20==0)for(var q:group){int saw=n==ALL_LIGHTS+TURN?2:1;var r=rel(q,b);if(!CollectionSite.onStreet(r)||CollectionSite.inAlley(r)||Math.abs(r.x-t.getDouble("Nose"))>32)continue;
            var own=own(q);if(saw>own.getInt("SawTurn")){own.putInt("SawTurn",saw);save(q,own);}}
        if(n!=ALL_LIGHTS)return;
        for(int k=0;k<CollectionSite.HOUSES;k++)CollectionSite.porchLight(l,b,k,true);
        for(var q:group)if(CollectionSite.onStreet(rel(q,b)))cue(q,CollectionTexts.ALL_ON);
    }

    /** NC-05: what answers, when its pause is over: the house's answer from the hopper, and behind an open panel the answer to the
     * reader who opened it, with a soft knock from inside that is never the same at two stops. Nothing is shown of what is inside. */
    static void voices(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,int k){
        int in=t.getInt("AnswerIn");if(in>0){if(in==1){t.remove("AnswerIn");answer(l,b,t,group,k);}else t.putInt("AnswerIn",in-1);}
        for(int w=0;w<2;w++){int say=t.getInt("PanelSay"+w);if(say<=0)continue;
            if(say>1){t.putInt("PanelSay"+w,say-1);continue;}
            t.remove("PanelSay"+w);if((t.getInt("Panels")&bit(w))==0)continue;
            var at=at(b,Vec3.atCenterOf(CollectionSite.panel(k,w)));
            for(var q:group)if(q.getStringUUID().equals(t.getString("Opener"+w))&&q.position().distanceTo(at)<=HEAR){
                heard(q,at,SoundEvents.WOOD_HIT,.3F,.5F+.08F*k);behind(t,q,k);
                var own=own(q);own.putInt("PanelAnswers",own.getInt("PanelAnswers")+1);save(q,own);}}
    }
    /** The house's answer told behind a panel, as what is heard, not said; remembered so the hopper does not tell it to them again. */
    static void behind(CompoundTag t,ServerPlayer q,int k){
        told(q,CollectionTexts.ANSWERS[k]);var heard=t.getList("PanelHeard",Tag.TAG_STRING);heard.add(StringTag.valueOf(q.getStringUUID()));t.put("PanelHeard",heard);
    }
    static boolean heardBehind(CompoundTag t,ServerPlayer q){var heard=t.getList("PanelHeard",Tag.TAG_STRING);for(int i=0;i<heard.size();i++)if(heard.getString(i).equals(q.getStringUUID()))return true;return false;
    }

    // ------------------------------------------------------------------------------------------------ what happens at a stop
    static void fire(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,int k,int kind){
        var hop=at(b,CollectionSite.hopper(k));
        switch(kind){
            case OPEN->{CollectionSite.gate(l,b,k,true);sound(group,at(b,Vec3.atCenterOf(CollectionSite.gate(k))),SoundEvents.FENCE_GATE_OPEN,.7F,1F);}
            case TAKE_BIN->{l.setBlock(b.offset(CollectionSite.binHome(k)),Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);held(l,b,t,"Bin",CollectionBlock.of(CollectionBlock.Kind.BIN,net.minecraft.core.Direction.SOUTH));}
            case TIP->{sound(group,hop,SoundEvents.PISTON_EXTEND,.8F,.5F);t.putBoolean("Tipped",true);}
            case HOPPER->{t.putBoolean("Tipped",false);sound(group,hop,SoundEvents.IRON_DOOR_CLOSE,.9F,.6F);
                if(ANSWER_AFTER[k]<=0)answer(l,b,t,group,k);else t.putInt("AnswerIn",ANSWER_AFTER[k]);}
            case SET_BIN->{place(l,b,CollectionSite.binHome(k));drop(l,t,"Bin");}
            case SET_KERB->{place(l,b,CollectionSite.kerbSpot(k));drop(l,t,"Bin");t.putInt("Kerb",t.getInt("Kerb")|bit(k));}
            case CLOSE->{var gate=at(b,Vec3.atCenterOf(CollectionSite.gate(k)));CollectionSite.gate(l,b,k,false);sound(group,gate,SoundEvents.FENCE_GATE_CLOSE,.6F,1F);
                // Who saw this stop end: their account tells the round as they saw it.
                for(var q:group)if(q.position().distanceTo(gate)<=HEAR){var own=own(q);own.putInt("Rounds",own.getInt("Rounds")|bit(k));save(q,own);}}
            case LATCH->sound(group,at(b,Vec3.atCenterOf(CollectionSite.gate(k))),SoundEvents.LEVER_CLICK,.5F,1.6F);
            case TAKE_ITEM->{var at=b.offset(CollectionSite.itemHome(k));var st=l.getBlockState(at);l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
                held(l,b,t,"Item",CollectionBlock.is(st)?st:CollectionBlock.of(CollectionBlock.PUT_OUT[k],net.minecraft.core.Direction.SOUTH));}
            case THROW->{drop(l,t,"Item");sound(group,hop,SoundEvents.ARMOR_EQUIP_GENERIC.value(),.8F,.6F);}
            default->{}
        }
    }
    static void place(ServerLevel l,BlockPos b,BlockPos rel){var at=b.offset(rel);if(NavigationAids.isClear(l.getBlockState(at)))l.setBlock(at,CollectionBlock.of(CollectionBlock.Kind.BIN,net.minecraft.core.Direction.SOUTH),Block.UPDATE_CLIENTS);}
    static void sound(List<ServerPlayer> group,Vec3 at,SoundEvent s,float volume,float pitch){for(var q:group)if(q.position().distanceTo(at)<24)heard(q,at,s,volume,pitch);}
    /** Something the collectors have in hand: the bin, or the thing put out. */
    static void held(ServerLevel l,BlockPos b,CompoundTag t,String key,BlockState state){
        drop(l,t,key);var d=display(l,state,Vec3.atCenterOf(b),new Vector3f(-.5F,0,-.5F),new Quaternionf(),new Vector3f(1,1,1),2F,2F);
        if(d!=null)t.putString(key,d.getStringUUID());
    }
    static void drop(ServerLevel l,CompoundTag t,String key){if(!t.getString(key).isEmpty()){var e=l.getEntity(UUID.fromString(t.getString(key)));if(e!=null)e.discard();}t.remove(key);}
    /** The bin ahead of the first collector's hands, raised and tipped over the hopper; the thing put out at the second's chest. */
    static void carriedByCollectors(ServerLevel l,BlockPos b,CompoundTag t,Vec3[] pos){
        if(!t.getBoolean("AtStop"))return;var s=SCRIPTS[t.getInt("Stop")];double c=t.getDouble("Clock");
        if(!t.getString("Bin").isEmpty()&&l.getEntity(UUID.fromString(t.getString("Bin"))) instanceof Display.BlockDisplay d){
            var p=pose(s.first(),c);double rad=Math.toRadians(p.yaw());var ahead=pos[0].add(-Math.sin(rad)*.9,0,Math.cos(rad)*.9);
            boolean up=t.getBoolean("Tipped");d.teleportTo(b.getX()+ahead.x,b.getY()+(up?1.1:0),b.getZ()+ahead.z);
            retransform(d,new Vector3f(-.5F,0,-.5F),up?new Quaternionf().rotateX((float)Math.toRadians(-110)):new Quaternionf(),new Vector3f(1,1,1));
        }
        if(!t.getString("Item").isEmpty()&&l.getEntity(UUID.fromString(t.getString("Item"))) instanceof Display.BlockDisplay d){
            var p=pose(s.second(),c);double rad=Math.toRadians(p.yaw());var ahead=pos[1].add(-Math.sin(rad)*.45,0,Math.cos(rad)*.45);
            d.teleportTo(b.getX()+ahead.x,b.getY()+(p.gesture()==LIFT?1.5:.7),b.getZ()+ahead.z);
            retransform(d,new Vector3f(-.3F,0,-.3F),new Quaternionf(),new Vector3f(.6F,.6F,.6F));
        }
    }
    /** The hopper shut on a house's things: something inside answers, from the hopper or the panel nearest the reader, and that porch light goes off. */
    static void answer(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,int k){
        var hop=at(b,CollectionSite.hopper(k));
        // Something already let out at this stop: nothing inside answers for this house, and its porch light stays on.
        if(t.getInt("Released")!=0){for(var q:group)if(q.position().distanceTo(hop)<=HEAR)cue(q,CollectionTexts.NO_ANSWER);return;}
        CollectionSite.porchLight(l,b,k,false);t.putInt("Answered",t.getInt("Answered")|bit(k));
        var p0=at(b,Vec3.atCenterOf(CollectionSite.panel(k,0)));var p1=at(b,Vec3.atCenterOf(CollectionSite.panel(k,1)));
        for(var q:group){double d=Math.min(q.position().distanceTo(hop),Math.min(q.position().distanceTo(p0),q.position().distanceTo(p1)));if(d>HEAR)continue;
            Vec3 from=k==1?p1:q.position().distanceTo(p0)<q.position().distanceTo(hop)?(q.position().distanceTo(p1)<q.position().distanceTo(p0)?p1:p0):hop;
            if(!heardBehind(t,q))cue(q,CollectionTexts.ANSWERS[k]);var sound=answerSound(k);if(sound!=null)heard(q,from,sound,.7F,k==0?.6F:1F);
            var own=own(q);own.putBoolean("Heard",true);save(q,own);}
    }
    static @Nullable SoundEvent answerSound(int k){return switch(k){case 0->SoundEvents.PANDA_SNEEZE;case 1->SoundEvents.WOLF_WHINE;case 3->SoundEvents.LEVER_CLICK;case 5->SoundEvents.CAT_STRAY_AMBIENT;default->null;};}

    // ------------------------------------------------------------------------------------------------ the panels
    public static void shutPanels(ServerLevel l,BlockPos b,CompoundTag t,int k){
        for(int w=0;w<2;w++){var at=b.offset(CollectionSite.panel(k,w));if(CollectionBlock.is(l.getBlockState(at),CollectionBlock.Kind.PANEL))l.setBlock(at,CollectionBlock.of(CollectionBlock.Kind.PANEL,net.minecraft.core.Direction.NORTH,0),Block.UPDATE_CLIENTS);}
        t.putInt("Panels",0);t.putInt("PanelEpoch",t.getInt("PanelEpoch")+1);t.remove("Opener0");t.remove("Opener1");t.remove("PanelSay0");t.remove("PanelSay1");
        for(var q:l.players())if(q.position().distanceTo(at(b,CollectionSite.hopper(k)))<16)heard((ServerPlayer)q,at(b,Vec3.atCenterOf(CollectionSite.panel(k,0))),SoundEvents.IRON_TRAPDOOR_CLOSE,.8F,.8F);
    }
    /** A hand on a panel: shut, it opens while both collectors are up the path; open, the reader reaches in. */
    static boolean panel(ServerPlayer p,BlockPos b,CompoundTag t,int which,CompoundTag own){
        int k=t.getInt("Stop");var at=b.offset(CollectionSite.panel(k,which));var l=p.serverLevel();
        if((t.getInt("Panels")&bit(which))==0){
            var pos=where(t);if(t.getBoolean("Halted")||!upThePath(pos[0])||!upThePath(pos[1])){cue(p,!t.getBoolean("Halted")&&comingBack(k,t.getDouble("Clock"))?CollectionTexts.NOT_NOW:CollectionTexts.LATCH);return true;}
            t.putInt("Panels",t.getInt("Panels")|bit(which));t.putInt("PanelEpoch",t.getInt("PanelEpoch")+1);l.setBlock(at,CollectionBlock.of(CollectionBlock.Kind.PANEL,net.minecraft.core.Direction.NORTH,1),Block.UPDATE_CLIENTS);
            heard(p,Vec3.atCenterOf(at),SoundEvents.IRON_TRAPDOOR_OPEN,.7F,.8F);
            own.putInt("Opened",own.getInt("Opened")+1);t.putString("Opener"+which,p.getStringUUID());
            cue(p,CollectionTexts.DARK);
            if(PANEL_AFTER[k]<=0){behind(t,p,k);own.putInt("PanelAnswers",own.getInt("PanelAnswers")+1);}else t.putInt("PanelSay"+which,PANEL_AFTER[k]);
            return true;
        }
        if((t.getInt("Released")&bit(which))!=0){cue(p,CollectionTexts.ONCE);return true;}
        Talk.begin(p,PANEL_TALK,"");Talk.line(p,"",CollectionTexts.REACH);
        // The reply is bound to this evening, this stop and this opening of the panel; a late one after any of them has passed brings nothing.
        String run=run(t);int epoch=t.getInt("PanelEpoch");
        Talk.ask(p,Talk.act(CollectionTexts.PULL,q->{Talk.close(q);pull(q,which,run,k,epoch);}),Talk.act(CollectionTexts.LET_GO,q->{Talk.close(q);cue(q,CollectionTexts.STAYS);}));
        return true;
    }
    /** Whether, at this time in a stop, a collector is on his way back down the path toward the kerb. */
    public static boolean comingBack(int k,double c){
        var s=SCRIPTS[k];for(var legs:List.of(s.first(),s.second())){var now=pose(legs,c).at();var next=pose(legs,c+1).at();
            if(next.z>now.z+1e-3&&now.z>=CollectionSite.FRONT_WALL-4&&now.z<CollectionSite.KERB)return true;}
        return false;
    }
    /** Something pulled out: it goes past into the dark, a porch light comes on, the reader keeps a thing from it, and the truck will stop for good. */
    public static void pull(ServerPlayer q,int which){var t=world(q.server);pull(q,which,run(t),t.getInt("Stop"),t.getInt("PanelEpoch"));}
    /** Whether a reply made at a panel still holds: the same evening and stop, the panel not shut since, the reader alive and at it. */
    static boolean still(ServerPlayer q,BlockPos b,CompoundTag t,int which,String run,int stop,int epoch){
        if(!q.isAlive()||!run.equals(t.getString("Run"))||t.getInt("Stop")!=stop||t.getInt("PanelEpoch")!=epoch||t.getBoolean("Halted"))return false;
        return q.position().distanceTo(Vec3.atCenterOf(b.offset(CollectionSite.panel(stop,which))))<=REACH;
    }
    static String run(CompoundTag t){return SceneEvening.id(t);}
    static void pull(ServerPlayer q,int which,String run,int stop,int epoch){
        var b=base(q);if(b==null)return;var t=world(q.server);if(!t.getBoolean("AtStop")||(t.getInt("Panels")&bit(which))==0||!still(q,b,t,which,run,stop,epoch)){cue(q,CollectionTexts.GONE);return;}
        // Somebody else pulled first: nothing comes to this hand.
        if((t.getInt("Released")&bit(which))!=0){cue(q,CollectionTexts.ONCE);return;}
        int k=t.getInt("Stop");var l=q.serverLevel();
        t.putInt("Released",t.getInt("Released")|bit(which));t.putBoolean("Halt",true);
        var own=own(q);own.putInt("Pulled",own.getInt("Pulled")+1);
        if((t.getInt("Lights")&bit(k))==0&&(t.getInt("Answered")&bit(k))!=0){t.putInt("Lights",t.getInt("Lights")|bit(k));own.putInt("Lights",own.getInt("Lights")+1);}
        CollectionSite.porchLight(l,b,k,true);
        var from=Vec3.atCenterOf(b.offset(CollectionSite.panel(k,which)));var to=at(b,new Vec3(CollectionSite.path(k)+.5,1,-12));
        for(int i=0;i<12;i++){var p=from.lerp(to,i/11.0);l.sendParticles(ParticleTypes.LARGE_SMOKE,p.x,p.y,p.z,2,.15,.2,.15,.01);}
        heard(q,from,SoundEvents.PHANTOM_FLAP,.6F,.5F);cue(q,CollectionTexts.OUT);
        var thing=keepsake(k);
        if(!q.getInventory().add(thing))q.drop(thing,false);
        save(q,own);world(q.server,t);
    }

    /** What a pull at house {@code k} leaves in the reader's hand: a thing of its own, named as the account names it, that does not place, equip or leash. */
    public static ItemStack keepsake(int k){
        var thing=new ItemStack(switch(CollectionTexts.KEPT[k]){case "A dog's lead"->OrdinaryHallRegistry.LEAD.get();case "A cat's collar"->OrdinaryHallRegistry.COLLAR.get();
            case "A mug"->OrdinaryHallRegistry.MUG.get();case "A child's mitten"->OrdinaryHallRegistry.MITTEN.get();default->OrdinaryHallRegistry.SLIPPER.get();});
        thing.set(DataComponents.CUSTOM_NAME,Component.literal(CollectionTexts.KEPT[k]).withStyle(s->s.withItalic(false)));return thing;
    }

    // ------------------------------------------------------------------------------------------------ number 4, and the favor
    static void window(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        if(t.getInt("Shut")>0){int n=t.getInt("Shut")-1;t.putInt("Shut",n);if(n==0)CollectionSite.window(l,b,0);}
        if(t.getInt("Glow")>0){int n=t.getInt("Glow")-1;t.putInt("Glow",n);if(n==0)CollectionSite.window(l,b,0);}
        if(t.getBoolean("Asked"))return;
        for(var q:group){var r=rel(q,b);if(CollectionSite.house(r.x)==3&&r.z>CollectionSite.FRONT_WALL&&r.z<CollectionSite.ROAD_Z0+1){ask(l,b,t,q);return;}}
    }
    static void ask(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q){
        t.putBoolean("Asked",true);t.putString("AskedBy",q.getStringUUID());CollectionSite.window(l,b,2);t.putInt("Shut",400);
        heard(q,Vec3.atCenterOf(b.offset(CollectionSite.WINDOW)),SoundEvents.WOODEN_TRAPDOOR_OPEN,.7F,.8F);
        var own=own(q);own.putBoolean("Asked",true);save(q,own);
        Talk.begin(q,WINDOW_TALK,CollectionTexts.UPSTAIRS);Talk.line(q,CollectionTexts.UPSTAIRS,CollectionTexts.VOICE);
        String run=run(t);
        Talk.ask(q,Talk.reply(CollectionTexts.ALL_RIGHT,p->answered(p,run,"yes",CollectionTexts.THANKS)),Talk.reply(CollectionTexts.WHICH,p->answered(p,run,"which",CollectionTexts.WHICH_ONES)),
            Talk.act(CollectionTexts.WALK_ON,p->answered(p,run,"no",null)));
    }
    static void answered(ServerPlayer p,String run,String how,@Nullable String reply){
        Talk.close(p);
        // An answer to a window already shut, or asked on an earlier evening, goes to nobody.
        var now=world(p.server);if(!run.equals(now.getString("Run"))||now.getInt("Shut")<=0||!p.getStringUUID().equals(now.getString("AskedBy"))){cue(p,CollectionTexts.SHUT_ALREADY);return;}var own=own(p);own.putString("Answered",how);save(p,own);if(reply!=null)say(p,reply);cue(p,CollectionTexts.SHUTS);
        var b=base(p);if(b!=null){CollectionSite.window(p.serverLevel(),b,0);edit(p.server,t->t.putInt("Shut",0));}
    }
    /** Bins being wheeled: each follows its reader; one whose reader has gone goes back where it was taken from. */
    static void carried(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        var list=t.getList("Carry",Tag.TAG_COMPOUND);var keep=new ListTag();
        for(int i=0;i<list.size();i++){var c=list.getCompound(i);ServerPlayer who=null;for(var q:group)if(q.getUUID().equals(c.getUUID("Reader")))who=q;
            var d=l.getEntity(c.getUUID("Display"));
            if(who==null){if(d!=null)d.discard();place(l,b,CollectionSite.kerbSpot(c.getInt("House")));continue;}
            // 0.4.826: not found, where the ground has not brought its entities yet, is not gone: a second bin would be made beside it.
            if(d==null&&!RoomActors.ready(l,who.getBoundingBox().inflate(2))){keep.add(c);continue;}
            if(d==null){var made=display(l,CollectionBlock.of(CollectionBlock.Kind.BIN,net.minecraft.core.Direction.SOUTH),who.position(),new Vector3f(-.5F,0,-.5F),new Quaternionf(),new Vector3f(1,1,1),2F,2F);if(made==null){keep.add(c);continue;}c.putUUID("Display",made.getUUID());d=made;}
            double rad=Math.toRadians(who.getYRot());d.teleportTo(who.getX()+Math.sin(rad)*.9,who.getY(),who.getZ()-Math.cos(rad)*.9);keep.add(c);}
        t.put("Carry",keep);
    }
    static int carrying(CompoundTag t,ServerPlayer p){var list=t.getList("Carry",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++)if(list.getCompound(i).getUUID("Reader").equals(p.getUUID()))return list.getCompound(i).getInt("House");return -1;}

    // ------------------------------------------------------------------------------------------------ hands
    /** A hand on something of the street's; true when it was the street's to answer. */
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var t=world(p.server);var l=p.serverLevel();
        int held=carrying(t,p);
        if(held>=0){
            if(l.getBlockState(b.offset(rel)).getBlock() instanceof FenceGateBlock)return false;
            var home=Vec3.atBottomCenterOf(CollectionSite.binHome(held));var r=rel(p,b);
            if(Math.hypot(r.x-home.x,r.z-home.z)>2.5||!NavigationAids.isClear(l.getBlockState(b.offset(CollectionSite.binHome(held))))){cue(p,CollectionTexts.NOT_HERE);return true;}
            setDown(p,b,t,held,own);world(p.server,t);return true;
        }
        if(t.getBoolean("AtStop"))for(int w=0;w<2;w++)if(rel.equals(CollectionSite.panel(t.getInt("Stop"),w))){boolean r=panel(p,b,t,w,own);world(p.server,t);return r;}
        for(int k=0;k<CollectionSite.HOUSES;k++){
            if(rel.equals(CollectionSite.kerbSpot(k))&&CollectionBlock.is(l.getBlockState(b.offset(rel)),CollectionBlock.Kind.BIN)&&(t.getInt("Back")&bit(k))==0){
                l.setBlock(b.offset(rel),Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
                var list=t.getList("Carry",Tag.TAG_COMPOUND);var c=new CompoundTag();c.putUUID("Reader",p.getUUID());c.putInt("House",k);
                var d=display(l,CollectionBlock.of(CollectionBlock.Kind.BIN,net.minecraft.core.Direction.SOUTH),p.position(),new Vector3f(-.5F,0,-.5F),new Quaternionf(),new Vector3f(1,1,1),2F,2F);
                c.putUUID("Display",d!=null?d.getUUID():UUID.randomUUID());list.add(c);t.put("Carry",list);
                heard(p,p.position(),SoundEvents.ARMOR_EQUIP_LEATHER.value(),.6F,.8F);cue(p,CollectionTexts.HANDLE);world(p.server,t);return true;
            }
        }
        var st=l.getBlockState(b.offset(rel));
        for(int k=0;k<CollectionSite.HOUSES;k++){
            if(rel.equals(CollectionSite.binHome(k))&&CollectionBlock.is(st,CollectionBlock.Kind.BIN)&&full(t,k)){cue(p,CollectionTexts.BIN_STAYS);return true;}
            if(rel.equals(CollectionSite.itemHome(k))&&CollectionBlock.is(st,CollectionBlock.PUT_OUT[k])){cue(p,CollectionTexts.LOOKS[k]);return true;}
            if(rel.equals(CollectionSite.door(k))||rel.equals(CollectionSite.door(k).above())){
                heard(p,Vec3.atCenterOf(b.offset(rel)),SoundEvents.WOOD_HIT,.5F,.9F);
                cue(p,k==3&&t.getBoolean("Asked")&&!t.getBoolean("Favor")?CollectionTexts.KNOCK_FOUR:CollectionSite.lightOut(l,b,k)?CollectionTexts.KNOCK:CollectionTexts.KNOCK_NOBODY);return true;}
        }
        if(rel.equals(new BlockPos(CollectionSite.LAMPS[0],1,CollectionSite.KERB))){cue(p,CollectionTexts.NOTICE);return true;}
        return false;
    }
    /** Whether a house's bin is still full: the truck has not reached it, or has and not yet taken the bin. */
    static boolean full(CompoundTag t,int k){int stop=t.getInt("Stop");return k>stop||k==stop&&(!t.getBoolean("AtStop")||t.getDouble("Clock")<when(k,TAKE_BIN));}
    /** A bin set down by its porch: once each, by anyone; with the three back, number 4's window lights and goes dark. */
    static void setDown(ServerPlayer p,BlockPos b,CompoundTag t,int k,CompoundTag own){
        var list=t.getList("Carry",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++)if(list.getCompound(i).getUUID("Reader").equals(p.getUUID())){var e=p.serverLevel().getEntity(list.getCompound(i).getUUID("Display"));if(e!=null)e.discard();list.remove(i--);}
        t.put("Carry",list);place(p.serverLevel(),b,CollectionSite.binHome(k));t.putInt("Back",t.getInt("Back")|bit(k));
        own.putInt("Bins",own.getInt("Bins")+1);cue(p,CollectionTexts.SET_DOWN);heard(p,p.position(),SoundEvents.WOOD_PLACE,.6F,.8F);
        if(!t.getBoolean("Favor")&&(t.getInt("Back")&(bit(4)|bit(5)|bit(6)))==(bit(4)|bit(5)|bit(6))){
            t.putBoolean("Favor",true);CollectionSite.window(p.serverLevel(),b,1);t.putInt("Glow",60);
            for(var q:group(p.server,b))cue(q,CollectionTexts.LIT);
        }
    }

    // ------------------------------------------------------------------------------------------------ each reader
    static void reader(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q){
        if(!CollectionSite.inAlley(rel(q,b)))return;
        var own=own(q);String outcome=outcome(t,own),truck=truckWas(t);
        if(!own.getBoolean("Ready")){own.putBoolean("StreetAsked",t.getBoolean("Asked"));own.putString("TruckWas",truck);LiteraryVignettes.ready(q,PLACE,own,outcome);save(q,own);
            // Turning into the alley with the truck still working: one gate behind them clicks shut.
            if(outcome.equals(WALKED)&&truck.equals("working"))heard(q,at(b,Vec3.atCenterOf(CollectionSite.gate(CollectionSite.HOUSES-1))),SoundEvents.FENCE_GATE_CLOSE,.5F,1.1F);
            return;}
        // A look down the alley settles nothing: until the account has been opened, it tells what the reader has done since.
        if(own.contains(ACCOUNT_OPENED))return;
        if(!outcome.equals(own.getString("Outcome"))||own.getBoolean("StreetAsked")!=t.getBoolean("Asked")||!truck.equals(own.getString("TruckWas"))){own.putString("Outcome",outcome);own.putBoolean("StreetAsked",t.getBoolean("Asked"));own.putString("TruckWas",truck);save(q,own);}
    }
    /** 0.4.826: what the truck is doing as a reader goes into the alley, for their account: working, gone, or stopped for good. */
    static String truckWas(CompoundTag t){return t.getBoolean("Halted")?"stopped":t.getBoolean("Gone")?"gone":"working";}
    /** The account, once opened, is kept as it was read (LiteraryVignettes.open). */
    static final String ACCOUNT_OPENED=SceneEvening.ACCOUNT;
    static String outcome(CompoundTag t,CompoundTag own){return own.getInt("Pulled")>0?LET_OUT:t.getBoolean("Favor")?FAVOR:WALKED;}

    /** The street put back: no truck, no collectors, every bin and thing in its place. */
    public static void reset(ServerLevel l,BlockPos b,CompoundTag t){
        clearTruck(l,t);for(var e:l.getEntitiesOfClass(Display.BlockDisplay.class,street(b),d->d.getTags().contains(TAG)))e.discard();
        for(int p:new int[]{FIRST,SECOND}){var a=collector(l,b,p);if(a!=null)a.discard();}
        for(int k=0;k<CollectionSite.HOUSES;k++)for(var c:CollectionSite.footprint(k)){var at=b.offset(c);var s=l.getBlockState(at);if(s.is(Blocks.BARRIER)||CollectionBlock.is(s,CollectionBlock.Kind.PANEL))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
        CollectionSite.put(l,b);
    }
    /** Test hook: the truck brought on at once: to its next stop if it is driving, or to the end of the stop it is at. */
    public static void hurry(MinecraftServer s){
        edit(s,t->{if(t.getBoolean("AtStop")&&!t.getBoolean("Halted")){t.putDouble("Clock",SCRIPTS[t.getInt("Stop")].end()-1);}
            else if(!t.getBoolean("AtStop")){int k=t.getInt("Stop");t.putBoolean("Going",true);t.putDouble("Nose",(k<CollectionSite.HOUSES?CollectionSite.stopNose(k):CollectionSite.GONE_NOSE)+DRIVE/2);}});
    }
    /** Test hook: the time in the stop the truck is at when the given event happens. */
    public static double when(int k,int kind){for(var e:SCRIPTS[k].events())if(e.kind()==kind)return e.t();return -1;}
    /** Test hook: when, in a stop, both collectors are first up the path together. */
    public static double bothUp(int k){var s=SCRIPTS[k];for(double c=0;c<s.end();c+=1)if(upThePath(pose(s.first(),c).at())&&upThePath(pose(s.second(),c).at()))return c;return -1;}
    /** Test hook: for how many ticks of a stop both collectors are up the path together. */
    public static int bothUpFor(int k){var s=SCRIPTS[k];int n=0;for(double c=0;c<s.end();c+=1)if(upThePath(pose(s.first(),c).at())&&upThePath(pose(s.second(),c).at()))n++;return n;}
    public static double end(int k){return SCRIPTS[k].end();}
    /** Test hook: where the collectors' round has them at a time in a stop (first, second), before any step aside. */
    public static Vec3[] collectorsAt(int k,double c){var s=SCRIPTS[k];return new Vec3[]{pose(s.first(),c).at(),pose(s.second(),c).at()};}
    /** Test hook: where the collectors are now, from the street's corner. */
    public static Vec3[] collectorsAt(MinecraftServer s){return where(world(s));}
    public static void clearAll(){}
}
