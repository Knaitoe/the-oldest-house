package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.819, He Did It (docs/HE_DID_IT_0_4_819.md, from docs/superpowers/specs/2026-12-13-he-did-it-design.md; after Shirley Jackson's
 * "Charles", reversed): an evening minding Bea, about six, who has a friend nobody else can see. Whatever goes wrong, he did it.
 * <p>
 * <b>The evening</b>, in six short beats: supper (together: his place laid, the milk over, his plate going down while nobody looks);
 * chores (apart: a job each, and each sitter catches her at some mischief through a doorway); what she could not have done (apart:
 * she is in the bath, and something happens to each of the others anyway); hide and seek (apart: she counts in the hall, and each
 * sitter finds him somewhere); bedtime (together: she passes on what he has to say about each of them, all of it true); leaving (apart:
 * each, passing the kitchen doorway alone, sees him sitting in his chair). The parents' note has been on the hall table all along.
 * <p>
 * <b>Him.</b> One figure, the same for everyone, shown only to a sitter who is alone (no other sitter in the room, none in sight within
 * 32 blocks), as an actor bound to that sitter: nobody else's view can ever hold him. Partial and far first, then whole from behind,
 * then face to face. Nothing marks a sighting.
 * <p>
 * <b>Saying no.</b> She asks each sitter for five things the note rules out. A no earns the next nuisance, delivered when that sitter is
 * next alone: the chore undone, the light out or something moved to his chair, a door bolted on them, their figure scribbled out on the
 * fridge drawing and the unkind remark at bedtime. More yeses than noes earns The Drawing; otherwise Bed by Eight (Artifacts).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class HeDidIt {
    private HeDidIt(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.HE_DID_IT;
    /** Dealt from return depth 5; four sitters to a house. */
    public static final int DEPTH=5,PARTY=4;
    /** Bea and him, on their stranger phases. */
    public static final int BEA=375,FRIEND=376;
    /** Gestures. Both: standing, sitting. Bea: lying in bed, counting with her hands over her eyes, sitting in the bath. Him: only his legs, only a hand, only a back in a doorway. */
    public static final int STAND=0,SIT=1,ABED=2,COUNT=3,BATHE=4,LEGS=5,HAND=6,PEEK=7;
    /** Bea's face: plain, scowling, smiling (LiteraryActor.marks). */
    public static final int PLAIN=0,SCOWL=1,SMILE=2;
    /** The beats. */
    public static final int ARRIVING=0,SUPPER=1,CHORES=2,ALIBI=3,HIDE=4,BEDTIME=5,LEAVING=6;
    /** Her requests, one a beat from supper to bedtime: pudding first, no bath, the landing light, staying up, one more story. */
    public static final int PUDDING=0,NO_BATH=1,LIGHT=2,LATE=3,STORY=4;
    /** The chores, in the order given out. */
    public static final int BATH=0,WASH=1,BLANKET=2,BOOK=3;
    /** The rooms of the third beat's errands, by errand. */
    static final SitterSite.Room[] ERRAND_ROOM={SitterSite.Room.BATHROOM,SitterSite.Room.CELLAR,SitterSite.Room.KITCHEN,SitterSite.Room.SITTING};
    static final SitterSite.Room[] CHORE_ROOM={SitterSite.Room.BATHROOM,SitterSite.Room.KITCHEN,SitterSite.Room.CELLAR,SitterSite.Room.SITTING};
    /** An unanswered request lapses after twenty seconds; a door bolts for ten; a sighting lasts two seconds once seen. */
    public static final int ANSWER=400,BOLT=200,SIGHT=40,SIGHT_MAX=400,UNSEEN=200;
    /** How far alone reaches. */
    public static final double ALONE=32;
    /** The account's two ways out. */
    public static final String GAVE_IN=HeDidItTexts.GAVE_IN,HELD=HeDidItTexts.HELD;
    /** Hide and seek's places, as bits of the house record: the wardrobe, under the stairs, the cellar chest, the bath. */
    public static final int WARDROBE_SPOT=0,CUPBOARD_SPOT=1,CHEST_SPOT=2,BATH_SPOT=3;

    public static boolean dealable(LabyrinthData d,java.util.UUID reader){return d.returnDepth(reader)>=DEPTH;}
    public static boolean cast(int phase){return phase==BEA||phase==FRIEND;}
    public static String skin(int phase){return phase==BEA?"hedidit_bea":"hedidit_friend";}
    /** Bea's face, for the renderer. */
    public static @Nullable String dressed(int phase,int marks){return phase!=BEA?null:marks==SCOWL?"hedidit_bea_scowl":marks==SMILE?"hedidit_bea_smile":null;}
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&cast(a.phase())&&PLACE.id().equals(a.scene());}
    public static boolean bea(LiteraryActor a){return is(a)&&a.phase()==BEA;}

    // ------------------------------------------------------------------------------------------------ records
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    public static void edit(ServerPlayer p,java.util.function.Consumer<CompoundTag> change){var own=own(p);change.accept(own);save(p,own);}
    /** The house's own record, shared by everyone in this copy of it. */
    static CompoundTag world(ServerPlayer p){return LiteraryVignettes.shared(p,PLACE);}
    static void world(ServerPlayer p,CompoundTag w){LiteraryVignettes.shared(p,PLACE,w);}
    public static CompoundTag house(ServerPlayer p){return world(p);}
    public static void house(ServerPlayer p,java.util.function.Consumer<CompoundTag> change){var w=world(p);change.accept(w);world(p,w);}
    static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    @Nullable static BlockPos base(ServerPlayer p){return LiteraryVignettes.base(p,PLACE);}
    static Vec3 rel(Vec3 v,BlockPos b){return v.subtract(b.getX(),b.getY(),b.getZ());}
    static Vec3 abs(BlockPos b,double x,double y,double z){return new Vec3(b.getX()+x,b.getY()+y,b.getZ()+z);}
    static @Nullable SitterSite.Room roomOf(ServerPlayer p,BlockPos b){return SitterSite.roomAt(rel(p.position(),b));}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static void note(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    /** Bea's line to one sitter: written, never voiced. */
    static void say(ServerPlayer p,String line){
        // Resolve the child in this house only. A line must never summon a missing actor.
        var b=base(p);
        if(b!=null)for(var child:p.serverLevel().getEntitiesOfClass(LiteraryActor.class,box(b),HeDidIt::bea)){
            if(child.isAlive()){child.speaks(line);break;}
        }
        p.displayClientMessage(Component.literal("Bea: "+line),false);
    }
    static void sayAll(List<ServerPlayer> g,String line){for(var q:g)say(q,line);}
    public static List<ServerPlayer> group(MinecraftServer s,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var q:s.getPlayerList().getPlayers())if(LiteraryVignettes.participant(q)&&LiteraryVignettes.current(q)==PLACE&&b.equals(base(q)))out.add(q);
        return out;
    }
    /** The sitters in the order they came in. */
    static List<ServerPlayer> ordered(List<ServerPlayer> g,CompoundTag w){
        var names=w.getList("Sitters",Tag.TAG_STRING);var out=new ArrayList<>(g);
        out.sort(Comparator.comparingInt(q->{for(int i=0;i<names.size();i++)if(names.getString(i).equals(q.getStringUUID()))return i;return 99;}));
        return out;
    }
    static int index(List<ServerPlayer> ordered,ServerPlayer p){return Math.max(0,ordered.indexOf(p));}
    static boolean carriesBedByEight(ServerPlayer p){return Artifacts.carries(p,Artifacts.Kind.BED_BY_EIGHT);}
    public static int beat(CompoundTag w){return w.getInt("Beat");}

    public static void build(ServerLevel l,BlockPos b){SitterSite.build(l,b);}

    // ------------------------------------------------------------------------------------------------ coming in
    /**
     * A sitter in at the door. A new party, or one back after their evening is over, finds the house put back as the first party found
     * it, unless somebody is still in the middle of an evening here. 0.4.826: an evening is over for a sitter once they have read their
     * page. It was over when the page was laid, so stepping out and back, or anybody new coming in, took the page off the table for good.
     */
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;
        var w=world(p);boolean known=knows(w,p);
        if(!w.isEmpty()&&(!known||beat(w)==LEAVING&&own.getBoolean("Completed"))){
            boolean busy=false;for(var q:group(p.server,b))if(q!=p&&!own(q).getBoolean("Completed"))busy=true;
            if(!busy){w=fresh(p.serverLevel(),b);known=false;}
        }
        if(!known){join(p,own,w);world(p,w);}
        bea(p.serverLevel(),b);
    }
    /** Everything a sitter's record says of the evening they are in. */
    private static final List<String> EVENING=List.of("AtBeat","Joined","Met","Task","TaskStep","TaskDone","TaskClock","Mischief","Caught","CaughtHer","Event","InRoom","Told","Fill","HasBook","Sat","SatOnHim",
        "AskedBits","Req","ReqFor","ToldHow","Yes","YesBits","No","Nuisances","NuisanceWait","LightOut","ThingsMoved","ShutIn","Scribbled","Bolted","Owed","OwedNow","Sight","SightSeen","SightCool","Sightings",
        "Looked","LookNow","LookSpot","WentDown","DownNow","LeftLook","LeftNow","InHall");
    private static boolean knows(CompoundTag w,ServerPlayer p){for(var n:w.getList("Sitters",Tag.TAG_STRING))if(n.getAsString().equals(p.getStringUUID()))return true;return false;}
    /** 0.4.826: a sitter new to this evening goes on its list, with the beat they came in at, and with nothing of an earlier one told as this one's. One whose own is over keeps their record of it. */
    private static void join(ServerPlayer p,CompoundTag own,CompoundTag w){
        var names=w.getList("Sitters",Tag.TAG_STRING);names.add(StringTag.valueOf(p.getStringUUID()));w.put("Sitters",names);
        if(!own.getBoolean("Ready")){EVENING.forEach(own::remove);own.putInt("Joined",beat(w));}
    }
    /**
     * 0.4.826: a house that has come to bedtime takes nobody new. Whoever came in then was sent home with an evening they had not had, and
     * the story was spent; their door waits for another house instead. One of its own sitters may always come back in, and a house whose
     * party has gone, or has read its pages, is anyone's.
     */
    public static boolean closed(MinecraftServer s,int copy,java.util.UUID reader){
        var w=LiteraryVignettes.shared(LabyrinthData.get(s),PLACE,copy);var b=SceneInstances.base(s,PLACE,copy);if(b==null||beat(w)<BEDTIME)return false;
        for(var n:w.getList("Sitters",Tag.TAG_STRING))if(n.getAsString().equals(reader.toString()))return false;
        for(var q:group(s,b))if(!own(q).getBoolean("Completed"))return true;
        return false;
    }
    /**
     * The house as the sitters find it: furnished, its doors shut, its lights on, and nobody in it (Bea comes back to her chair). The new
     * evening's record comes back. 0.4.826: when the last party's Bea has not loaded with the house yet, she is let go once she has.
     */
    static CompoundTag fresh(ServerLevel l,BlockPos b){
        RoomActors.clear(l,box(b),HeDidIt::is);
        SitterSite.furnish(l,b);for(var d:SitterSite.Door.values())SitterSite.door(l,b,d,false,false);
        var w=new CompoundTag();if(!RoomActors.ready(l,box(b)))w.putBoolean("Sweep",true);return w;
    }

    // ------------------------------------------------------------------------------------------------ Bea and him
    static AABB box(BlockPos b){return new AABB(b.getX()+SitterSite.WEST,b.getY()+SitterSite.BOTTOM,b.getZ()+SitterSite.NORTH,b.getX()+SitterSite.EAST+1,b.getY()+SitterSite.TOP+1,b.getZ()+SitterSite.SOUTH+1);}
    /**
     * The one Bea. 0.4.826: the house's people load a moment after its blocks do, and a new one made in that moment stood in her chair for
     * good beside the saved one, one more each time a sitter quit in the house and came back. Nobody is made until they have loaded, and
     * any other is let go.
     */
    public static @Nullable LiteraryActor bea(ServerLevel l,BlockPos b){
        LiteraryActor her=null;for(var a:RoomActors.all(l,box(b),HeDidIt::bea))if(her==null)her=a;else a.discard();
        if(her!=null)return her;if(!RoomActors.ready(l,box(b)))return null;
        var at=b.offset(SitterSite.HER_CHAIR);var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,BEA);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
        a.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,180,0);a.setYBodyRot(180);a.setYHeadRot(180);a.gesture(SIT);
        return l.addFreshEntity(a)?a:null;
    }
    /** Him, as one sitter sees him, if he is anywhere for them. */
    public static @Nullable LiteraryActor friend(ServerLevel l,BlockPos b,ServerPlayer p){
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,box(b),x->is(x)&&x.phase()==FRIEND&&x.owner().isPresent()&&x.owner().get().equals(p.getUUID())))if(a.isAlive())return a;
        return null;
    }
    static @Nullable LiteraryActor show(ServerLevel l,BlockPos b,ServerPlayer p,Vec3 at,float yaw,int gesture){
        var a=friend(l,b,p);
        if(a==null){a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
            a.bind(PLACE,p.getUUID());a.appearance(LiteraryActor.STRANGER,FRIEND);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
            a.moveTo(at.x,at.y,at.z,yaw,0);if(!l.addFreshEntity(a))return null;}
        a.moveTo(at.x,at.y,at.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);a.gesture(gesture);return a;
    }
    static void gone(ServerLevel l,BlockPos b,ServerPlayer p){var a=friend(l,b,p);if(a!=null)a.discard();}
    /** 0.4.826: him, let go wherever no sitter here is being shown him: one saved with the house, or whose sitter has left it. */
    private static void strays(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<CompoundTag> owns){
        var shown=new HashSet<java.util.UUID>();for(int i=0;i<g.size();i++)if(owns.get(i).getInt("Sight")>0)shown.add(g.get(i).getUUID());
        for(var a:RoomActors.all(l,box(b),x->is(x)&&x.phase()==FRIEND))if(a.owner().isEmpty()||!shown.remove(a.owner().get()))a.discard();
    }
    /** Whether any sitter here can see a point. */
    static boolean seen(List<ServerPlayer> g,Vec3 at){for(var q:g)if(HouseWatchers.sees(q,at))return true;return false;}
    /** Alone: no other sitter in the same room, and none in sight within 32 blocks. Bea does not count. */
    public static boolean alone(ServerPlayer p,BlockPos b,List<ServerPlayer> g){
        var room=roomOf(p,b);
        for(var q:g){if(q==p)continue;
            if(room!=null&&room==roomOf(q,b))return false;
            if(q.distanceTo(p)<ALONE&&p.hasLineOfSight(q))return false;}
        return true;
    }
    /**
     * Bea to where the beat wants her, only while nobody sees her go or arrive; after ten seconds of waiting, while nobody sees her go;
     * after thirty, regardless.
     */
    static void beaTo(LiteraryActor bea,List<ServerPlayer> g,CompoundTag w,Vec3 at,float yaw,int gesture){
        if(bea.position().distanceToSqr(at)<.04){bea.gesture(gesture);bea.setYRot(yaw);bea.setYBodyRot(yaw);bea.setYHeadRot(yaw);w.remove("BeaWait");return;}
        int wait=w.getInt("BeaWait")+1;w.putInt("BeaWait",wait);
        boolean from=seen(g,bea.getEyePosition());
        if(wait<200&&(from||seen(g,at.add(0,1,0)))||wait<600&&from)return;
        bea.moveTo(at.x,at.y,at.z,yaw,0);bea.setYBodyRot(yaw);bea.setYHeadRot(yaw);bea.gesture(gesture);w.remove("BeaWait");
    }
    static boolean beaAt(LiteraryActor bea,Vec3 at){return bea.position().distanceToSqr(at)<.04;}
    static void face(LiteraryActor bea,CompoundTag w,int face,int ticks){bea.marks(face);w.putInt("FaceFor",ticks);}

    // ------------------------------------------------------------------------------------------------ the tick
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){step(e.getServer());}
    public static void step(MinecraftServer s){
        var done=new HashSet<BlockPos>();
        for(var p:s.getPlayerList().getPlayers()){
            if(LiteraryVignettes.current(p)!=PLACE||!LiteraryVignettes.participant(p))continue;
            var b=base(p);if(b==null||!done.add(b))continue;
            evening(b,group(s,b));
        }
    }
    static void evening(BlockPos b,List<ServerPlayer> g){
        if(g.isEmpty())return;var lead=g.get(0);var l=lead.serverLevel();
        // 0.4.826: the evening goes on once the house's people have loaded (bea).
        if(!RoomActors.ready(l,box(b)))return;
        var w=world(lead);if(w.getBoolean("Sweep")){w.remove("Sweep");RoomActors.clear(l,box(b),HeDidIt::is);}
        // 0.4.826: a sitter whose own evening is over is company, and eyes, for what is left of this one, and has no more part in it.
        var all=ordered(g,w);var records=new ArrayList<CompoundTag>();var order=new ArrayList<ServerPlayer>();var owns=new ArrayList<CompoundTag>();boolean page=false;
        for(var q:all){var own=own(q);if(!knows(w,q))join(q,own,w);records.add(own);if(!own.getBoolean("Ready")){order.add(q);owns.add(own);}else page|=!own.getBoolean("Completed");}
        int beat=beat(w);boolean still=order.isEmpty()&&beat<LEAVING;int clock=w.getInt("Clock")+(still?0:1);w.putInt("Clock",clock);
        var bea=bea(l,b);
        // 0.4.826: sitters who came in while the others were leaving begin an evening of their own, once the others have gone and no page is waiting.
        if(beat==LEAVING&&!page&&!order.isEmpty()&&owns.stream().allMatch(o->o.getInt("Joined")==LEAVING)&&(bea==null||!seen(all,bea.getEyePosition()))){
            var next=fresh(l,b);for(int i=0;i<order.size();i++){join(order.get(i),owns.get(i),next);save(order.get(i),owns.get(i));}world(lead,next);return;}
        doors(l,b,g,w,bea);
        if(bea!=null){int f=w.getInt("FaceFor");if(f>0){w.putInt("FaceFor",f-1);if(f==1)bea.marks(PLAIN);}}
        strays(l,b,order,owns);
        for(int i=0;i<order.size();i++){var q=order.get(i);var own=owns.get(i);if(own.getInt("AtBeat")!=beat||!own.contains("AtBeat"))enter(own,beat);}
        if(bea!=null&&!still)switch(beat){
            case ARRIVING->arriving(l,b,order,all,owns,w,bea,clock);
            case SUPPER->supper(l,b,order,all,owns,w,bea,clock);
            case CHORES->chores(l,b,order,all,owns,w,bea,clock);
            case ALIBI->alibi(l,b,order,all,owns,w,bea,clock);
            case HIDE->hide(l,b,order,all,owns,w,bea,clock);
            case BEDTIME->bedtime(l,b,order,all,owns,w,bea,clock);
            default->leaving(l,b,order,all,owns,w,bea,clock);
        }
        for(int i=0;i<all.size();i++){var q=all.get(i);var own=records.get(i);reader(q,b,all,own,w,clock);save(q,own);}
        // 0.4.826: the page is out for as long as somebody here has one to read, whoever has come in since.
        if(page||beat(w)<LEAVING)SitterSite.stage(l,b,SitterSite.ENDING,page?2:0);
        world(lead,w);
    }
    /** A sitter's beat begins: its task cleared, and in a beat apart one more sighting owed. */
    static void enter(CompoundTag own,int beat){
        for(String k:new String[]{"Task","TaskStep","TaskDone","TaskClock","Mischief","Caught","Event","InRoom","Told"})own.remove(k);
        if(beat==CHORES||beat==ALIBI)own.putInt("Owed",own.getInt("Owed")+1);
        own.putInt("AtBeat",beat);
    }
    static void next(CompoundTag w,int beat){w.putInt("Beat",beat);w.putInt("Clock",0);for(String k:new String[]{"Stage","Laid","Spilt","Unseen","Gathered","StoryAt","Remark","Counted","Hint","HoldCellar"})w.remove(k);}

    // ------------------------------------------------------------------------------------------------ requests
    static void ask(ServerPlayer p,CompoundTag own,int request){
        int bits=own.getInt("AskedBits");if((bits&1<<request)!=0)return;
        own.putInt("AskedBits",bits|1<<request);own.putInt("Req",request+1);own.putInt("ReqFor",ANSWER);
        // 0.4.826: the first time, she says herself what she wants for an answer. A line in brackets named the chat and the keys.
        say(p,p.getGameProfile().getName()+"? "+HeDidItTexts.ASKS[request]+(own.getBoolean("ToldHow")?"":HeDidItTexts.YES_OR_NO));own.putBoolean("ToldHow",true);
    }
    static boolean asked(CompoundTag own,int request){return (own.getInt("AskedBits")&1<<request)!=0;}
    static boolean pending(CompoundTag own){return own.getInt("Req")>0;}
    /** An answer to her open request; false when there is none. */
    public static boolean answer(ServerPlayer p,CompoundTag own,boolean yes){
        int req=own.getInt("Req")-1;if(req<0)return false;
        own.remove("Req");own.remove("ReqFor");
        var b=base(p);var bea=b==null?null:bea(p.serverLevel(),b);
        if(yes){own.putInt("Yes",own.getInt("Yes")+1);own.putInt("YesBits",own.getInt("YesBits")|1<<req);say(p,HeDidItTexts.THANKS);cue(p,HeDidItTexts.GOT[req]);
            if(bea!=null){bea.marks(SMILE);}}
        else{own.putInt("No",own.getInt("No")+1);say(p,HeDidItTexts.WONT_LIKE);own.putInt("NuisanceWait",Math.max(own.getInt("NuisanceWait"),200));}
        if(bea!=null)house(p,w->w.putInt("FaceFor",60));
        return true;
    }
    /** How near Bea a sitter's words in chat reach her: within eight blocks, or in sight of her within twenty-four. */
    public static final double HEARS=8,HEARS_SEEN=24;
    static boolean near(ServerPlayer p){
        var b=base(p);var bea=b==null?null:bea(p.serverLevel(),b);if(bea==null)return false;
        double d=bea.distanceTo(p);return d<=HEARS||d<=HEARS_SEEN&&p.hasLineOfSight(bea);
    }
    private static final java.util.Set<String> YES=java.util.Set.of("yes","yeah","yep","yup","ok","okay","sure","fine","alright","y"),NO=java.util.Set.of("no","nope","nah","n","never"),
        /** 0.4.826: what else there is in an answer to her. Any other word, and the line was for somebody else in the house: it goes to them, whatever it began with. */
        TO_HER=java.util.Set.of(("please thanks thank you bea honey sweetie kiddo dear love go ahead on then of course can may it is its thats that all right just this once one more tonight now not way sorry yet i said "
            +"story dessert first before after supper dinner bath time light stay up bed bedtime eight late leave will do dont cant have need a only but eat your tomorrow").split(" "));
    /** A sitter's words in chat near her, while she waits for an answer. True when it answered her. */
    public static boolean heard(ServerPlayer p,CompoundTag own,String text){
        if(!pending(own))return false;
        var t=text.toLowerCase(Locale.ROOT).replaceAll("['\u2019]","").replaceAll("[^a-z]+"," ").trim();
        var words=List.of(t.split(" "));
        boolean yes=YES.contains(words.get(0))||t.startsWith("of course")||t.startsWith("all right"),no=NO.contains(words.get(0));
        if(yes==no||!words.stream().allMatch(x->YES.contains(x)||NO.contains(x)||TO_HER.contains(x))||!near(p))return false;
        note(p,"You tell her "+(yes?"yes.":"no."));
        return answer(p,own,yes);
    }
    /** A hand on Bea: an answer when she is waiting for one (a crouched hand is a no); otherwise whatever she has to say now. */
    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){
        if(!bea(a))return;
        if(pending(own)){answer(p,own,!p.isShiftKeyDown());return;}
        var w=world(p);int beat=beat(w);
        if(own.getBoolean("Ready")){say(p,HeDidItTexts.GOODNIGHT);return;}
        switch(beat){
            case ARRIVING,SUPPER->say(p,w.getBoolean("Laid")?HeDidItTexts.MILK:HeDidItTexts.ASK_PLACE);
            case CHORES->{int t=own.contains("Task")?own.getInt("Task"):-1;say(p,t>=0&&!own.getBoolean("TaskDone")?HeDidItTexts.CHORE[t]:HeDidItTexts.HE_DID_IT);}
            case ALIBI->{int t=own.contains("Task")?own.getInt("Task"):-1;say(p,t>=0&&!own.getBoolean("TaskDone")?HeDidItTexts.ERRAND[t]:HeDidItTexts.HE_DID_IT);}
            case HIDE->say(p,HeDidItTexts.HIDE_HINT);
            default->say(p,HeDidItTexts.GOODNIGHT);
        }
    }
    static void requests(ServerPlayer p,CompoundTag own){
        int left=own.getInt("ReqFor");if(!pending(own))return;
        if(left<=1){own.remove("Req");own.remove("ReqFor");cue(p,"She stops waiting for an answer.");return;}
        own.putInt("ReqFor",left-1);
    }
    static boolean anyPending(List<CompoundTag> owns){for(var o:owns)if(pending(o))return true;return false;}

    // ------------------------------------------------------------------------------------------------ the beats: g, the sitters it is for; all, everybody in the house
    static void arriving(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        beaTo(bea,all,w,herChair(b),180,SIT);
        // 0.4.826: she is behind a shut door, and is heard from there. The sitters were told who was in the kitchen before they had looked.
        if(clock>=40)for(int i=0;i<g.size();i++){var o=owns.get(i);if(!o.getBoolean("Met")){o.putBoolean("Met",true);say(g.get(i),HeDidItTexts.IN_HERE);}}
        for(var q:g)if(roomOf(q,b)==SitterSite.Room.KITCHEN){next(w,SUPPER);sayAll(g,HeDidItTexts.ASK_PLACE);return;}
    }
    static Vec3 herChair(BlockPos b){return Vec3.atBottomCenterOf(b.offset(SitterSite.HER_CHAIR));}
    static void supper(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        beaTo(bea,all,w,herChair(b),180,SIT);
        for(int i=0;i<g.size();i++)if(clock>=60+60*i)ask(g.get(i),owns.get(i),PUDDING);
        int plate=SitterSite.stage(l,b,SitterSite.HIS_PLACE);
        if(plate==0&&clock%400==0)sayAll(g,HeDidItTexts.NAG_PLACE);
        if(plate>=1)w.putBoolean("Laid",true);
        // The milk goes over on her side once his place is laid: she is right there.
        if(plate>=1&&!w.getBoolean("Spilt")){int s=w.getInt("Stage")+1;w.putInt("Stage",s);
            if(s>=100){w.putBoolean("Spilt",true);SitterSite.stage(l,b,SitterSite.HER_PLACE,2);
                l.playSound(null,b.offset(SitterSite.HER_PLACE),SoundEvents.GLASS_HIT,SoundSource.BLOCKS,.6F,1.4F);sayAll(g,HeDidItTexts.MILK);}}
        // His plate goes down while nobody is looking at it.
        if(plate>=1&&plate<3){var at=Vec3.atCenterOf(b.offset(SitterSite.HIS_PLACE));
            if(seen(all,at))w.putInt("Unseen",0);else{int u=w.getInt("Unseen")+1;w.putInt("Unseen",u);if(u>=80){w.putInt("Unseen",0);SitterSite.stage(l,b,SitterSite.HIS_PLACE,plate+1);}}}
        // Nobody is to sit in his chair.
        for(int i=0;i<g.size();i++){var q=g.get(i);var own=owns.get(i);
            if(q.blockPosition().equals(b.offset(SitterSite.HIS_CHAIR))&&!own.getBoolean("SatOnHim")){own.putBoolean("SatOnHim",true);face(bea,w,SCOWL,80);say(q,HeDidItTexts.HIS_CHAIR);}}
        boolean asked=true;for(var o:owns)if(!asked(o,PUDDING))asked=false;
        if(w.getBoolean("Spilt")&&SitterSite.stage(l,b,SitterSite.HIS_PLACE)==3&&asked&&!anyPending(owns)&&clock>200){
            next(w,CHORES);
            for(int i=0;i<g.size();i++){int t=g.size()==1?BATH:Math.min(i,3);owns.get(i).putInt("AtBeat",CHORES);enter(owns.get(i),CHORES);owns.get(i).putInt("Task",t);say(g.get(i),HeDidItTexts.CHORE[t]);}
        }
    }

    /** Where she stands for each chore's mischief: in the doorway of the sitter's room, or at the top of the cellar stair. */
    static Vec3 mischiefSpot(BlockPos b,int chore){
        return switch(chore){case BATH->abs(b,-5.5,5,-8.5);case WASH->abs(b,-1.5,0,-5.5);case BLANKET->abs(b,.5,0,-11.5);default->abs(b,2.5,0,-4.5);};
    }
    static void chores(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        for(int i=0;i<g.size();i++){var o=owns.get(i);if(!o.contains("Task")){int t=g.size()==1?BATH:Math.min(i,3);o.putInt("Task",t);say(g.get(i),HeDidItTexts.CHORE[t]);}credit(l,b,g.get(i),o);}
        for(int i=0;i<g.size();i++)if(clock>=100+60*i)ask(g.get(i),owns.get(i),NO_BATH);
        // Her mischief, one sitter at a time, through their doorway.
        int serving=w.contains("For")?w.getInt("For"):-1;
        if(serving<0||serving>=g.size()){
            for(int i=0;i<g.size();i++){var o=owns.get(i);int t=o.getInt("Task");if(o.getInt("Mischief")!=0)continue;
                boolean ready=roomOf(g.get(i),b)==CHORE_ROOM[t]&&(t==BOOK||o.getInt("TaskStep")>=1);
                if(ready){w.putInt("For",i);w.putInt("ForClock",0);serving=i;break;}}
        }
        if(serving>=0&&serving<g.size()){var q=g.get(serving);var o=owns.get(serving);int t=o.getInt("Task");var spot=mischiefSpot(b,t);
            int fc=w.getInt("ForClock")+1;w.putInt("ForClock",fc);
            if(o.getInt("Mischief")==0){beaTo(bea,all,w,spot,yawTo(spot,q.position()),STAND);
                if(beaAt(bea,spot)){var d=SitterSite.Door.of(CHORE_ROOM[t]);if(d!=null)SitterSite.door(l,b,d,true,true);mischief(l,b,q,o,t);o.putInt("Mischief",1);w.putInt("ForClock",0);}}
            else{boolean sees=HouseWatchers.sees(q,bea.getEyePosition());
                if(!o.getBoolean("Caught")&&(sees||fc>=160)){o.putBoolean("Caught",true);if(sees)o.putBoolean("CaughtHer",true);say(q,HeDidItTexts.HE_DID_IT);face(bea,w,PLAIN,0);w.putInt("ForClock",0);}
                else if(o.getBoolean("Caught")&&fc>=60){w.remove("For");}}
        }else beaTo(bea,all,w,abs(b,.5,0,-7.5),180,STAND);
        // Misdirection: he is always with somebody else.
        for(int i=0;i<g.size();i++)if(clock==300+40*i)misdirect(g,owns,i,true);
        boolean done=true;
        for(int i=0;i<g.size();i++){var o=owns.get(i);
            if(!o.getBoolean("TaskDone")||o.getInt("Mischief")==1&&!fixed(l,b,o.getInt("Task"))||(o.getInt("Owed")>0&&o.getInt("TaskClock")<600))done=false;
            if(o.getBoolean("TaskDone"))o.putInt("TaskClock",o.getInt("TaskClock")+1);
            // Alone, the bath and then the book. 0.4.826: once she has had her say about the landing, or they have left the bathroom before she
            // got to it. Her turn went on into the book's, and she hid that, and said her line of it, with the sitter still upstairs.
            if(g.size()==1&&o.getBoolean("TaskDone")&&o.getInt("Task")==BATH&&(o.getInt("Mischief")==0?roomOf(g.get(i),b)!=SitterSite.Room.BATHROOM:!w.contains("For"))){w.remove("For");w.remove("ForClock");o.putInt("Task",BOOK);o.remove("TaskDone");o.remove("TaskStep");o.remove("Mischief");o.remove("Caught");say(g.get(i),HeDidItTexts.CHORE[BOOK]);done=false;}
        }
        if(clock>4800)done=true;
        if(done&&!anyPending(owns)){next(w,ALIBI);w.remove("For");
            for(int i=0;i<g.size();i++){var o=owns.get(i);enter(o,ALIBI);int t=g.size()==1?0:Math.min(i,3);o.putInt("Task",t);say(g.get(i),i==0?HeDidItTexts.BATH_TIME:HeDidItTexts.ERRAND[t]);}}
    }
    /** A chore whose fitting is done, by whoever did it, is done for the sitter it was given to. */
    static void credit(ServerLevel l,BlockPos b,ServerPlayer q,CompoundTag o){
        if(o.getBoolean("TaskDone")||!o.contains("Task"))return;int t=o.getInt("Task");
        switch(t){
            case BATH->{if(o.getInt("TaskStep")==0&&SitterSite.stage(l,b,SitterSite.BATH_TAP)>=2){o.putInt("TaskStep",1);o.putInt("Fill",100);}return;}
            case WASH->{if(SitterSite.stage(l,b,SitterSite.SINK)!=0)return;}
            case BLANKET->{if(SitterSite.stage(l,b,SitterSite.CHEST)!=2)return;}
            default->{if(o.getInt("Mischief")!=1||SitterSite.stage(l,b,SitterSite.SOFA_LEFT)==2)return;o.putBoolean("HasBook",true);}
        }
        o.putBoolean("TaskDone",true);o.putInt("TaskStep",1);cue(q,HeDidItTexts.CHORE_DONE[t]);
    }
    /** Whether a chore's mischief has been put right. */
    static boolean fixed(ServerLevel l,BlockPos b,int chore){
        return switch(chore){case BATH->SitterSite.stage(l,b,SitterSite.LAUNDRY)==0;case WASH->SitterSite.stage(l,b,SitterSite.SINK)!=2;case BLANKET->SitterSite.stage(l,b,SitterSite.CELLAR_BULB)==0;default->true;};
    }
    static void mischief(ServerLevel l,BlockPos b,ServerPlayer q,CompoundTag o,int chore){
        switch(chore){
            case BATH->{SitterSite.stage(l,b,SitterSite.LAUNDRY,1);hear(q,SoundEvents.WOOL_PLACE,Vec3.atCenterOf(b.offset(SitterSite.LAUNDRY)),.8F,.8F);}
            case WASH->{SitterSite.stage(l,b,SitterSite.SINK,2);hear(q,SoundEvents.BUCKET_EMPTY,Vec3.atCenterOf(b.offset(SitterSite.SINK)),.5F,1.4F);}
            case BLANKET->{SitterSite.door(l,b,SitterSite.Door.CELLAR,true,true);
                if(!carriesBedByEight(q)){SitterSite.lit(l,b,SitterSite.CELLAR_BULB,false);hear(q,SoundEvents.LEVER_CLICK,Vec3.atCenterOf(b.offset(SitterSite.CELLAR_BULB)),.6F,1.2F);}}
            default->{SitterSite.stage(l,b,SitterSite.SOFA_LEFT,2);hear(q,SoundEvents.WOOL_STEP,Vec3.atCenterOf(b.offset(SitterSite.SOFA_LEFT)),.7F,1F);}
        }
    }
    static void misdirect(List<ServerPlayer> g,List<CompoundTag> owns,int i,boolean chores){
        var p=g.get(i);
        if(g.size()==1){if(chores)say(p,HeDidItTexts.NEXT_TO_ME);return;}
        var other=g.get((i+1)%g.size());int t=owns.get((i+1)%g.size()).getInt("Task");
        var room=(chores?CHORE_ROOM:ERRAND_ROOM)[Math.max(0,Math.min(3,t))];
        say(p,HeDidItTexts.elsewhere(other.getGameProfile().getName(),said(room)));
    }
    /** A room as Bea names it. */
    static String said(SitterSite.Room r){return switch(r){case SITTING->"living room";case CELLAR,CELLAR_STAIRS->"cellar";default->r.name().toLowerCase(Locale.ROOT);};}

    static Vec3 inBath(BlockPos b){return abs(b,-7.0,5.05,-2.5);}
    /** The first errand nobody here has. */
    private static int spare(List<CompoundTag> owns){for(int t=0;t<3;t++){int errand=t;if(owns.stream().noneMatch(o->o.contains("Task")&&o.getInt("Task")==errand))return t;}return 3;}
    static void alibi(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        // 0.4.826: a sitter who comes in while she is in the bath is given an errand of their own, and told it. They had the first sitter's, unsaid, and the house waited on them.
        for(int i=0;i<g.size();i++){var o=owns.get(i);if(!o.contains("Task")){int t=spare(owns);o.putInt("Task",t);say(g.get(i),t==0?HeDidItTexts.BATH_TIME:HeDidItTexts.ERRAND[t]);}}
        var bath=inBath(b);beaTo(bea,all,w,bath,-90,BATHE);boolean bathing=beaAt(bea,bath);
        if(bathing&&SitterSite.stage(l,b,SitterSite.BATH_TAP)<2){SitterSite.stage(l,b,SitterSite.BATH_TAP,2);SitterSite.stage(l,b,SitterSite.BATH_FOOT,3);}
        // She is never left in the dark: her light comes back on once nobody is in there with her.
        boolean company=false;for(var q:all)if(roomOf(q,b)==SitterSite.Room.BATHROOM)company=true;
        if(!company&&SitterSite.stage(l,b,SitterSite.BATH_BULB)==1)SitterSite.lit(l,b,SitterSite.BATH_BULB,true);
        for(int i=0;i<g.size();i++)if(clock>=100+60*i)ask(g.get(i),owns.get(i),LIGHT);
        for(int i=0;i<g.size();i++)if(clock==400+40*i)misdirect(g,owns,i,false);
        boolean done=true;
        for(int i=0;i<g.size();i++){var q=g.get(i);var o=owns.get(i);int t=o.getInt("Task");var room=ERRAND_ROOM[t];
            boolean there=roomOf(q,b)==room;
            if(there)o.putInt("InRoom",o.getInt("InRoom")+1);
            // Sitting with her in the bath is its own errand: a while in the bathroom with her.
            if(t==0&&there&&bathing&&o.getInt("InRoom")>=160&&!o.getBoolean("Sat")){o.putBoolean("Sat",true);cue(q,HeDidItTexts.ERRAND_DONE[0]);}
            if(t==0&&o.getBoolean("Sat"))o.putInt("TaskStep",1);
            // What she could not have done: she is in the bath, plainly, and it happens to them anyway.
            if(there&&bathing&&o.getInt("Event")==0&&o.getInt("InRoom")>=60&&alone(q,b,all)){couldNot(l,b,q,o,w,room);o.putInt("Event",1);}
            if(o.getInt("TaskStep")>=1&&o.getInt("Event")==1)o.putBoolean("TaskDone",true);
            if(o.getBoolean("TaskDone"))o.putInt("TaskClock",o.getInt("TaskClock")+1);
            if(!o.getBoolean("TaskDone")||o.getInt("Owed")>0&&o.getInt("TaskClock")<600)done=false;
        }
        if(clock>4800)done=true;
        if(done&&!anyPending(owns)){next(w,HIDE);SitterSite.stage(l,b,SitterSite.BATH_TAP,0);SitterSite.stage(l,b,SitterSite.BATH_FOOT,1);SitterSite.lit(l,b,SitterSite.BATH_BULB,true);
            for(var o:owns)enter(o,HIDE);}
    }
    /** Something to a sitter while she is plainly elsewhere: a sitter who has refused her is bolted in; otherwise the room's own. */
    static void couldNot(ServerLevel l,BlockPos b,ServerPlayer q,CompoundTag o,CompoundTag w,SitterSite.Room room){
        var door=SitterSite.Door.of(room);boolean carrier=carriesBedByEight(q);
        if(door!=null&&(o.getInt("No")>0||room==SitterSite.Room.CELLAR)){bolt(l,b,q,o,w,door);return;}
        switch(room){
            case KITCHEN->{SitterSite.stage(l,b,SitterSite.SINK,2);hear(q,SoundEvents.BUCKET_EMPTY,Vec3.atCenterOf(b.offset(SitterSite.SINK)),.5F,1.4F);}
            case SITTING->{if(!carrier){SitterSite.lit(l,b,SitterSite.SITTING_LAMP,false);hear(q,SoundEvents.LEVER_CLICK,Vec3.atCenterOf(b.offset(SitterSite.SITTING_LAMP)),.6F,1.2F);}else if(door!=null)shut(l,b,q,door);}
            case BATHROOM->{if(!carrier){SitterSite.lit(l,b,SitterSite.BATH_BULB,false);hear(q,SoundEvents.LEVER_CLICK,Vec3.atCenterOf(b.offset(SitterSite.BATH_BULB)),.6F,1.2F);}else if(door!=null)shut(l,b,q,door);}
            default->{if(door!=null)shut(l,b,q,door);}
        }
    }
    static void shut(ServerLevel l,BlockPos b,ServerPlayer q,SitterSite.Door door){SitterSite.door(l,b,door,false,true);hear(q,SoundEvents.WOODEN_DOOR_CLOSE,Vec3.atCenterOf(b.offset(door.at)),.9F,.8F);}
    /** A door shut and bolted on a sitter, in this copy of the house's own record. */
    static void bolt(ServerLevel l,BlockPos b,ServerPlayer q,CompoundTag o,CompoundTag w,SitterSite.Door door){
        shut(l,b,q,door);hear(q,SoundEvents.IRON_TRAPDOOR_CLOSE,Vec3.atCenterOf(b.offset(door.at)),.6F,1.6F);o.putBoolean("Bolted",true);
        w.putInt("Bolt",door.ordinal()+1);w.putInt("BoltFor",BOLT);
    }

    static void hide(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        // 0.4.826: each sitter is told the game as it comes round to them, whenever that is.
        for(int i=0;i<g.size();i++){var o=owns.get(i);if(!o.getBoolean("Told")){o.putBoolean("Told",true);say(g.get(i),clock<260?HeDidItTexts.HIDING:HeDidItTexts.HIDING_ALREADY);}}
        var counting=abs(b,SitterSite.COUNTING.x+.5,0,SitterSite.COUNTING.z);beaTo(bea,all,w,counting,180,clock<260?COUNT:STAND);
        int counted=w.getInt("Counted");
        if(counted<10&&clock>=40+counted*20){counted++;w.putInt("Counted",counted);if(counted%2==0||counted==10)for(var q:g)if(q.distanceTo(bea)<20)say(q,counted==10?"Ten.":counted+"...");}
        if(clock==260){sayAll(g,HeDidItTexts.COUNT_DONE);if(g.size()==1){say(g.get(0),HeDidItTexts.UPSTAIRS);SitterSite.door(l,b,SitterSite.Door.CELLAR,true,true);w.putBoolean("HoldCellar",true);}}
        for(int i=0;i<g.size();i++)if(clock>=120+60*i)ask(g.get(i),owns.get(i),LATE);
        // Alone, he goes down to the cellar where she said upstairs.
        if(g.size()==1&&clock>260){var q=g.get(0);var o=owns.get(0);
            // The cellar door stays open for him until he has been seen going down.
            if(o.getBoolean("WentDown"))w.remove("HoldCellar");
            else if(o.getInt("Sight")==0&&o.getInt("SightCool")<=0&&roomOf(q,b)==SitterSite.Room.HALL&&rel(q.position(),b).z<-8){
                if(begin(l,b,q,o,abs(b,.5,-3,-16.5),180,STAND))o.putBoolean("DownNow",true);}}
        boolean done=true;for(var o:owns)if(!o.getBoolean("Looked"))done=false;
        if(!done&&clock==1400&&!w.getBoolean("Hint")){w.putBoolean("Hint",true);sayAll(g,HeDidItTexts.HIDE_HINT);}
        if((done&&clock>300||clock>3000)&&!anyPending(owns)){next(w,BEDTIME);
            // 0.4.826: a sitter who never found him is not told they did.
            for(int i=0;i<g.size();i++){say(g.get(i),owns.get(i).getBoolean("Looked")?HeDidItTexts.FOUND:HeDidItTexts.NOT_FOUND);enter(owns.get(i),BEDTIME);}}
    }
    /** Opening one of hide and seek's places: the first sitter there alone, whose look is still owed, finds him. */
    static void seek(ServerPlayer p,BlockPos b,CompoundTag own,int spot,String empty){
        var w=world(p);var g=group(p.server,b);boolean used=false;
        for(var q:g)if(q!=p){var o=own(q);if(o.getBoolean("Looked")&&o.getInt("LookSpot")==spot)used=true;}
        if(beat(w)!=HIDE||own.getBoolean("Looked")||used||!alone(p,b,g)||w.getInt("Clock")<260){cue(p,empty);return;}
        Vec3 at;float yaw=yawTo(Vec3.ZERO,Vec3.ZERO);int gesture=STAND;
        switch(spot){
            case WARDROBE_SPOT->{at=abs(b,1.5,5,-1.6);yaw=180;}
            case CUPBOARD_SPOT->{at=abs(b,6.5,0,-10.5);yaw=0;}
            case CHEST_SPOT->{at=abs(b,2.4,-5,-20.5);yaw=yawTo(at,p.position());}
            default->{at=abs(b,-7.0,5.05,-2.5);yaw=-90;gesture=SIT;}
        }
        if(begin(p.serverLevel(),b,p,own,at,yaw,gesture)){own.putBoolean("Looked",true);own.putBoolean("LookNow",true);own.putInt("LookSpot",spot);}
        else cue(p,empty);
    }

    static Vec3 inBed(BlockPos b){return abs(b,8.0,5.45,-2.5);}
    // One continuous walk from the counting spot. The middle segment rises with the five east-facing stairs.
    // On a watched change of beat she can still be in the bathroom. Take the clear strip north of the rail.
    private static final Vec3[] FROM_HALL={
        new Vec3(.5,0,-10.5),new Vec3(2.65,0,-10.5),new Vec3(7.65,5,-10.5),new Vec3(8.5,5,-10.5)};
    private static final Vec3[] FROM_BATH={
        new Vec3(-5.5,5,-3.5),new Vec3(-5.5,5,-11.5),new Vec3(8.5,5,-11.5)};
    private static final Vec3[] FROM_CHAIR={
        new Vec3(-5.5,0,-3.5),new Vec3(-3.5,0,-3.5),new Vec3(-3.5,0,-5.5),new Vec3(.5,0,-5.5)};
    // Go round the bedside lamp, then climb onto the mattress from the side.
    private static final Vec3[] TO_BED={
        new Vec3(8.5,5,-7.5),new Vec3(6.5,5,-7.5),new Vec3(6.5,5,-3.5),new Vec3(7.7,5,-3.5),new Vec3(8,5.45,-2.5)};
    private static final int LIE_DOWN=8,SETTLE_TICKS=12;
    public static float lying(int gesture,float partial){
        if(gesture==ABED)return 1;
        if(gesture<LIE_DOWN||gesture>=LIE_DOWN+SETTLE_TICKS)return 0;
        float t=Mth.clamp((gesture-LIE_DOWN+partial)/SETTLE_TICKS,0,1);
        return t*t*(3-2*t);
    }
    private static boolean turnBea(LiteraryActor bea,float target){
        float yaw=Mth.approachDegrees(bea.getYRot(),target,15);
        bea.setYRot(yaw);bea.setYBodyRot(yaw);bea.setYHeadRot(yaw);
        return Math.abs(Mth.wrapDegrees(yaw-target))<1;
    }
    private static boolean walkToBed(ServerLevel l,BlockPos b,List<ServerPlayer> group,CompoundTag w,LiteraryActor bea){
        var here=rel(bea.position(),b);
        var state=bea.getPersistentData();
        if(bea.gesture()==ABED&&beaAt(bea,inBed(b)))return true;
        if(!state.contains("BedLeg")){
            // A save from an earlier build may already have her on the mattress.
            if(beaAt(bea,inBed(b))){bea.gesture(ABED);return true;}
            state.putBoolean("FromBath",here.y>4&&here.x<0);
            state.putBoolean("FromChair",here.y<1&&here.x<-2);
            state.putInt("BedLeg",0);
        }
        int leg=state.getInt("BedLeg");
        boolean bath=state.getBoolean("FromBath"),chair=state.getBoolean("FromChair");
        int lead=chair?FROM_CHAIR.length:0;
        Vec3[] approach=bath?FROM_BATH:FROM_HALL;
        int bedroom=lead+approach.length;
        if(leg>=bedroom+TO_BED.length){
            if(!turnBea(bea,90))return false;
            int n=state.getInt("BedSettle");
            if(n<SETTLE_TICKS){
                bea.gesture(LIE_DOWN+n);state.putInt("BedSettle",n+1);return false;
            }
            bea.gesture(ABED);
            state.remove("BedLeg");state.remove("FromBath");state.remove("FromChair");state.remove("BedSettle");
            return true;
        }
        Vec3 goal=leg<lead?FROM_CHAIR[leg]:leg<bedroom?approach[leg-lead]:TO_BED[leg-bedroom];
        var delta=goal.subtract(here);
        bea.gesture(STAND);
        if(delta.lengthSqr()<.0001){state.putInt("BedLeg",leg+1);return false;}
        if(!turnBea(bea,yawTo(here,goal)))return false;
        var door=leg==bedroom?SitterSite.Door.BEDROOM:bath&&leg==1?SitterSite.Door.BATHROOM:
            chair&&leg==3?SitterSite.Door.KITCHEN:null;
        if(door!=null&&bea.position().distanceToSqr(Vec3.atBottomCenterOf(b.offset(door.at)))<2.25){
            if(w.getInt("Bolt")==door.ordinal()+1)return false;
            SitterSite.door(l,b,door,true,true);
        }
        boolean stairs=!bath&&leg==lead+2;
        var step=delta.scale(Math.min(1,(stairs?.088:.102)/delta.length()));
        var next=bea.position().add(step);
        // The actor is normally non-physical. Check the swept space explicitly, allowing the tread under her foot.
        var body=new AABB(next.x-.21,next.y+.03,next.z-.21,next.x+.21,next.y+1.25,next.z+.21);
        for(var q:group)if(q.getBoundingBox().intersects(body))return false;
        double lift=stairs?.65:leg==bedroom+TO_BED.length-1?.55:0;
        if(leg==0&&(bath||chair))lift=chair?.94:.55;
        if(l.getBlockCollisions(bea,body.contract(0,-lift,0)).iterator().hasNext())return false;
        bea.setPos(next.x,next.y,next.z);bea.setDeltaMovement(Vec3.ZERO);
        bea.walkAnimation.update((float)step.length()*4,.4F);
        if(delta.lengthSqr()<=step.lengthSqr()+1e-8)state.putInt("BedLeg",leg+1);
        return false;
    }
    /** Bedtime waits two minutes for everyone to come up; then it goes on with whoever is there. */
    public static final int GATHER=2400;
    static void bedtime(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        boolean settled=walkToBed(l,b,all,w,bea);SitterSite.lit(l,b,SitterSite.BED_LAMP,true);
        boolean together=true;for(var q:g)if(roomOf(q,b)!=SitterSite.Room.BEDROOM)together=false;
        int gathered=w.getInt("Gathered");
        if(gathered==0){if(together||clock>=GATHER)w.putInt("Gathered",clock);else if(clock%400==200)sayAll(g,HeDidItTexts.EVERYONE);return;}
        // The original party timeout still applies. A blocked path must never force a visible teleport.
        // Once the conversation starts, reaching the bed later does not restart it.
        if(!w.contains("StoryAt")){
            if(!settled&&clock-gathered<600)return;
            w.putInt("StoryAt",clock);
        }
        int since=clock-w.getInt("StoryAt");
        for(int i=0;i<g.size();i++)if(since>=40+60*i)ask(g.get(i),owns.get(i),STORY);
        boolean asked=true;for(var o:owns)if(!asked(o,STORY))asked=false;
        if(!asked||anyPending(owns))return;
        int remark=w.getInt("Remark")+1;w.putInt("Remark",remark);
        int n=remark/80;
        if(remark%80==0&&n>=1&&n<=g.size()){var them=g.get(n-1);var o=owns.get(n-1);sayAll(g,remark(them,o.getBoolean("Scribbled")));}
        if(remark>=80*(g.size()+1)){sayAll(g,HeDidItTexts.GOODNIGHT);if(g.size()>1)sayAll(g,HeDidItTexts.ONE_AT_A_TIME);for(var q:g)note(q,HeDidItTexts.HOME_SOON);
            int yes=0;for(var o:owns)if((o.getInt("YesBits")&1<<LIGHT)!=0)yes++;
            SitterSite.lit(l,b,SitterSite.LANDING_LIGHT,yes*2>g.size());
            next(w,LEAVING);for(var o:owns)enter(o,LEAVING);}
    }
    /** What he has to say about a sitter: the game's own record of them. */
    public static String remark(ServerPlayer p,boolean unkind){
        var stats=p.getStats();int deaths=stats.getValue(Stats.CUSTOM.get(Stats.DEATHS));
        String killer="";int most=0;
        for(var type:BuiltInRegistries.ENTITY_TYPE){int n=stats.getValue(Stats.ENTITY_KILLED_BY.get(type));if(n>most){most=n;killer=type.getDescription().getString().toLowerCase(Locale.ROOT);}}
        return HeDidItTexts.remark(p.getGameProfile().getName(),deaths,killer,most,unkind);
    }

    static void leaving(ServerLevel l,BlockPos b,List<ServerPlayer> g,List<ServerPlayer> all,List<CompoundTag> owns,CompoundTag w,LiteraryActor bea,int clock){
        walkToBed(l,b,all,w,bea);SitterSite.lit(l,b,SitterSite.BED_LAMP,true);
        SitterSite.door(l,b,SitterSite.Door.KITCHEN,true,true);
        // 0.4.826: a sitter who only came in as the others left has had no evening to be sent home from (evening).
        for(int i=0;i<g.size();i++){var q=g.get(i);var o=owns.get(i);if(o.getInt("Joined")==LEAVING)continue;
            var r=rel(q.position(),b);
            // Passing the kitchen doorway alone: him, in his chair at the table.
            if(!o.getBoolean("LeftLook")&&o.getInt("Sight")==0&&roomOf(q,b)==SitterSite.Room.HALL&&r.z>-8&&r.z<-4&&alone(q,b,all))
                if(begin(l,b,q,o,abs(b,-7.5,0,-5.5),-90,SIT))o.putBoolean("LeftNow",true);
            // Or, failing that, after forty seconds in the hall: a party that comes down together is seldom alone in it.
            boolean hall=roomOf(q,b)==SitterSite.Room.HALL;if(hall)o.putInt("InHall",o.getInt("InHall")+1);
            if(o.getInt("Sight")==0&&(o.getBoolean("LeftLook")||hall&&o.getInt("InHall")>=HALL_WAIT))finish(q,b,o);
        }
    }
    /** How long a sitter may stand in the hall at the end before the evening ends for them without the last sighting. */
    public static final int HALL_WAIT=800;
    /** More yeses than noes: she had her way. A tie, or silence, keeps to the note. */
    public static String outcome(CompoundTag own){return own.getInt("Yes")>own.getInt("No")?GAVE_IN:HELD;}
    static void finish(ServerPlayer p,BlockPos b,CompoundTag own){
        LiteraryVignettes.ready(p,PLACE,own,outcome(own));
        SitterSite.stage(p.serverLevel(),b,SitterSite.ENDING,2);
        cue(p,"There is a page from her drawing pad on the hall table now.");
    }

    // ------------------------------------------------------------------------------------------------ each sitter
    static void reader(ServerPlayer p,BlockPos b,List<ServerPlayer> g,CompoundTag own,CompoundTag w,int clock){
        var l=p.serverLevel();int beat=beat(w);
        requests(p,own);
        sighting(l,b,p,g,own);
        if(own.getBoolean("Ready"))return;
        // A bath filling.
        int fill=own.getInt("Fill");if(fill>0){own.putInt("Fill",fill-1);if(fill==1){own.putBoolean("TaskDone",true);cue(p,HeDidItTexts.BATH_FULL);}}
        // An owed sighting, in a beat apart, the first time they are alone in it.
        if((beat==CHORES||beat==ALIBI)&&own.getInt("Owed")>0&&own.getInt("Sight")==0&&own.getInt("SightCool")<=0&&clock>160&&alone(p,b,g)){
            var spot=spot(l,b,p,own.getInt("Sightings")==0);
            if(spot!=null&&begin(l,b,p,own,spot.at,spot.yaw,spot.gesture))own.putBoolean("OwedNow",true);else own.putInt("SightCool",40);
        }
        if(own.getInt("SightCool")>0)own.putInt("SightCool",own.getInt("SightCool")-1);
        nuisance(l,b,p,g,own,w,beat);
    }
    record Spot(Vec3 at,float yaw,int gesture){}
    /**
     * Somewhere he can be for a sitter: in their line of sight but not yet in their view, near enough. First sightings are partial and
     * far (legs on the stairs, a hand at the banister, a back in a doorway); later ones a whole figure from behind, nearer.
     */
    static @Nullable Spot spot(ServerLevel l,BlockPos b,ServerPlayer p,boolean first){
        var eye=p.getEyePosition();var out=new ArrayList<Spot>();
        if(first){
            out.add(new Spot(abs(b,5.5,3,-10.5),-90,LEGS));out.add(new Spot(abs(b,1.5,5,-10.5),-90,HAND));
            // A head round the door frame, on its hinge side, against the wall.
            for(var d:SitterSite.Door.values()){var c=Vec3.atBottomCenterOf(b.offset(d.at));var h=d.facing.getCounterClockWise();
                out.add(new Spot(c.add(d.facing.getStepX()*.6+h.getStepX()*.5,0,d.facing.getStepZ()*.6+h.getStepZ()*.5),d.facing.toYRot()+180,PEEK));}
            out.add(new Spot(abs(b,-8.5,5,-11.5),90,PEEK));
        }else{
            for(var r:SitterSite.Room.values()){if(r==SitterSite.Room.STAIRS||r==SitterSite.Room.CUPBOARD||r==SitterSite.Room.CELLAR_STAIRS)continue;
                // The kitchen's middle is a chair; he stands clear of the table.
                var m=r==SitterSite.Room.KITCHEN?new Vec3(-4.5,0,-9.5):r.area.middle();out.add(new Spot(abs(b,m.x,r.area.y0(),m.z),0,STAND));}
            out.add(new Spot(abs(b,-8.5,5,-11.5),90,STAND));out.add(new Spot(abs(b,.5,-3,-16.5),180,STAND));
        }
        // Alone in the house, the landing window first: she says he is next to her.
        Spot best=null;double bestD=0;
        for(var s:out){var head=s.at.add(0,1,0);double d=head.distanceTo(eye);
            if(first?d<6||d>24:d<3||d>12)continue;
            var to=head.subtract(eye).normalize();if(p.getLookAngle().dot(to)>.35)continue;
            var hit=l.clip(new ClipContext(eye,head,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p));if(hit.getType()!=HitResult.Type.MISS)continue;
            float yaw=first?s.yaw:yawTo(eye,s.at);
            var spot=new Spot(s.at,yaw,s.gesture);
            if(best==null||d<bestD){best=spot;bestD=d;}
        }
        return best;
    }
    /** The yaw of something at a facing away from b, so that it shows its back to b. */
    static float yawTo(Vec3 from,Vec3 to){var d=to.subtract(from);if(d.lengthSqr()<1e-6)return 0;return (float)(Math.toDegrees(Math.atan2(-d.x,d.z)));}
    /** Him shown to one sitter; true when he is there. */
    static boolean begin(ServerLevel l,BlockPos b,ServerPlayer p,CompoundTag own,Vec3 at,float yaw,int gesture){
        if(show(l,b,p,at,yaw,gesture)==null)return false;own.putInt("Sight",1);own.remove("SightSeen");return true;
    }
    /** A sighting under way: counted once looked at; over two seconds after, once they look away, or when another sitter comes. */
    static void sighting(ServerLevel l,BlockPos b,ServerPlayer p,List<ServerPlayer> g,CompoundTag own){
        int s=own.getInt("Sight");if(s<=0)return;
        var a=friend(l,b,p);if(a==null){end(l,b,p,own,false);return;}
        s++;own.putInt("Sight",s);
        boolean looking=HouseWatchers.sees(p,a.getEyePosition())||HouseWatchers.sees(p,a.position().add(0,.4,0));
        int seen=own.getInt("SightSeen");
        if(seen==0&&looking){own.putInt("SightSeen",s);seen=s;}
        boolean company=!alone(p,b,g);
        if(company&&s>10||seen==0&&s>UNSEEN||seen>0&&s-seen>=SIGHT&&!looking||s>SIGHT_MAX)end(l,b,p,own,seen>0);
    }
    static void end(ServerLevel l,BlockPos b,ServerPlayer p,CompoundTag own,boolean counted){
        gone(l,b,p);own.remove("Sight");own.remove("SightSeen");own.putInt("SightCool",200);
        if(counted){own.putInt("Sightings",own.getInt("Sightings")+1);
            if(own.getBoolean("OwedNow"))own.putInt("Owed",Math.max(0,own.getInt("Owed")-1));
            if(own.getBoolean("LeftNow"))own.putBoolean("LeftLook",true);
            if(own.getBoolean("DownNow"))own.putBoolean("WentDown",true);}
        // A look in a hiding place not seen at all is still owed.
        if(!counted&&own.getBoolean("LookNow")){own.remove("Looked");own.remove("LookSpot");}
        if(!counted&&own.getBoolean("LeftNow"))own.putInt("SightCool",0);
        if(!counted&&own.getBoolean("DownNow"))own.putInt("SightCool",40);
        own.remove("OwedNow");own.remove("LeftNow");own.remove("LookNow");own.remove("DownNow");
    }

    // ------------------------------------------------------------------------------------------------ nuisances
    /** The next nuisance a sitter has earned by refusing her, delivered the next time they are alone where it can be done. */
    static void nuisance(ServerLevel l,BlockPos b,ServerPlayer p,List<ServerPlayer> g,CompoundTag own,CompoundTag w,int beat){
        int wait=own.getInt("NuisanceWait");if(wait>0){own.putInt("NuisanceWait",wait-1);return;}
        int done=own.getInt("Nuisances");if(done>=own.getInt("No")||beat==SUPPER||beat==BEDTIME||beat==ARRIVING||own.getInt("Sight")>0||!alone(p,b,g))return;
        var room=roomOf(p,b);if(room==null)return;
        boolean did=switch(Math.min(done,3)){
            case 0->undo(l,b,p,w,room);
            case 1->moveThings(l,b,p,own,room);
            case 2->{var d=SitterSite.Door.of(room);if(d==null)yield false;bolt(l,b,p,own,w,d);yield true;}
            default->{SitterSite.stage(l,b,SitterSite.FRIDGE_TOP,2);own.putBoolean("Scribbled",true);yield true;}
        };
        if(did){own.putInt("Nuisances",done+1);own.putInt("NuisanceWait",400);}
    }
    /** The chore undone: the plates back in the sink with the tap on, the bath let out, the blanket back in, the book under the cushion. */
    static boolean undo(ServerLevel l,BlockPos b,ServerPlayer p,CompoundTag w,SitterSite.Room room){
        switch(room){
            case KITCHEN->{SitterSite.stage(l,b,SitterSite.SINK,3);hear(p,SoundEvents.BUCKET_EMPTY,Vec3.atCenterOf(b.offset(SitterSite.SINK)),.5F,1.4F);return true;}
            case BATHROOM->{if(SitterSite.stage(l,b,SitterSite.BATH_TAP)<2)return false;SitterSite.stage(l,b,SitterSite.BATH_TAP,0);SitterSite.stage(l,b,SitterSite.BATH_FOOT,1);w.putBoolean("Drained",true);hear(p,SoundEvents.BUCKET_FILL,Vec3.atCenterOf(b.offset(SitterSite.BATH_FOOT)),.6F,.6F);return true;}
            case SITTING->{SitterSite.stage(l,b,SitterSite.SOFA_LEFT,2);hear(p,SoundEvents.WOOL_STEP,Vec3.atCenterOf(b.offset(SitterSite.SOFA_LEFT)),.6F,1F);return true;}
            case LANDING->{SitterSite.stage(l,b,SitterSite.LAUNDRY,1);hear(p,SoundEvents.WOOL_PLACE,Vec3.atCenterOf(b.offset(SitterSite.LAUNDRY)),.8F,.8F);return true;}
            default->{return false;}
        }
    }
    /**
     * The light in their room out, and whatever they put down on his chair instead. Lamps do not go out on a carrier of Bed by Eight, nor
     * in a room Bea is in: she is never left in the dark.
     */
    static boolean moveThings(ServerLevel l,BlockPos b,ServerPlayer p,CompoundTag own,SitterSite.Room room){
        boolean any=false;
        var light=SitterSite.light(room);var her=bea(l,b);boolean hers=her!=null&&SitterSite.roomAt(rel(her.position(),b))==room;
        if(light!=null&&!hers&&!carriesBedByEight(p)&&SitterSite.stage(l,b,light)==0){SitterSite.lit(l,b,light,false);hear(p,SoundEvents.LEVER_CLICK,Vec3.atCenterOf(b.offset(light)),.6F,1.2F);own.putBoolean("LightOut",true);any=true;}
        var chair=Vec3.atBottomCenterOf(b.offset(SitterSite.HIS_CHAIR)).add(0,.6,0);boolean moved=false;
        for(var item:l.getEntitiesOfClass(ItemEntity.class,box(b),e->e.getOwner()==p)){item.moveTo(chair.x,chair.y,chair.z);item.setDeltaMovement(Vec3.ZERO);moved=true;}
        if(moved){own.putBoolean("ThingsMoved",true);cue(p,HeDidItTexts.MOVED);}
        if(any||moved)return true;
        var d=SitterSite.Door.of(room);if(d!=null){own.putBoolean("ShutIn",true);shut(l,b,p,d);return true;}
        return false;
    }

    // ------------------------------------------------------------------------------------------------ doors
    /**
     * Doors swing shut behind whoever passes through, after a moment, unless somebody (Bea too) is in the doorway. A bolted door stays
     * shut; the cellar door stays open while he is going down for a sitter alone.
     */
    static void doors(ServerLevel l,BlockPos b,List<ServerPlayer> g,CompoundTag w,@Nullable LiteraryActor bea){
        int bolt=w.getInt("Bolt")-1,boltFor=w.getInt("BoltFor");
        if(bolt>=0){var d=SitterSite.Door.values()[bolt];
            if(boltFor<=1){w.remove("Bolt");w.remove("BoltFor");for(var q:g)if(q.distanceToSqr(Vec3.atCenterOf(b.offset(d.at)))<64)cue(q,HeDidItTexts.UNBOLTED);}
            else{w.putInt("BoltFor",boltFor-1);if(SitterSite.open(l,b,d))SitterSite.door(l,b,d,false,true);}}
        int beat=beat(w);
        for(var d:SitterSite.Door.values()){
            if(d.ordinal()==bolt)continue;
            if(beat==LEAVING&&d==SitterSite.Door.KITCHEN||w.getBoolean("HoldCellar")&&d==SitterSite.Door.CELLAR)continue;
            if(!SitterSite.open(l,b,d)){w.remove("Open"+d.ordinal());w.remove("Held"+d.ordinal());continue;}
            var at=Vec3.atBottomCenterOf(b.offset(d.at));ServerPlayer near=null;double nearest=64;boolean inDoorway=false;
            for(var q:g){double dd=q.position().distanceToSqr(at);if(dd<2.25)inDoorway=true;if(dd<nearest){nearest=dd;near=q;}}
            if(bea!=null&&bea.position().distanceToSqr(at)<2.25)inDoorway=true;
            if(inDoorway){w.remove("Open"+d.ordinal());w.remove("Held"+d.ordinal());continue;}
            if(w.getBoolean("Held"+d.ordinal()))continue;
            int open=w.getInt("Open"+d.ordinal())+1;w.putInt("Open"+d.ordinal(),open);
            if(open<40)continue;
            if(near!=null&&TheDrawing.holdsOpen(near,b.offset(d.at))){w.putBoolean("Held"+d.ordinal(),true);continue;}
            SitterSite.door(l,b,d,false,true);w.remove("Open"+d.ordinal());
            l.playSound(null,b.offset(d.at),SoundEvents.WOODEN_DOOR_CLOSE,SoundSource.BLOCKS,.7F,.9F);
        }
    }
    static boolean bolted(ServerPlayer p,SitterSite.Door d){var w=world(p);return w.getInt("Bolt")-1==d.ordinal()&&w.getInt("BoltFor")>0;}

    // ------------------------------------------------------------------------------------------------ hands
    /** A hand on something of the house's; true when it was the house's to answer. */
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var l=p.serverLevel();var w=world(p);int beat=beat(w);
        var door=SitterSite.Door.at(rel);
        if(door!=null){
            if(bolted(p,door)){cue(p,HeDidItTexts.BOLTED);return true;}
            if(door==SitterSite.Door.CUPBOARD&&!SitterSite.open(l,b,door)&&beat==HIDE)seek(p,b,own,CUPBOARD_SPOT,HeDidItTexts.CUPBOARD_EMPTY);
            return false;
        }
        var s=l.getBlockState(b.offset(rel));if(!HeDidItBlock.is(s))return false;
        int stage=s.getValue(HeDidItBlock.STAGE);int task=own.contains("Task")?own.getInt("Task"):-1;
        switch(s.getValue(HeDidItBlock.KIND)){
            case FRIENDS_PLACE->{if(stage==0){SitterSite.stage(l,b,rel,1);cue(p,HeDidItTexts.LAID);}else cue(p,stage==1?HeDidItTexts.PLATE_FULL:stage==2?HeDidItTexts.PLATE_HALF:HeDidItTexts.PLATE_EMPTY);}
            case TABLE->cue(p,rel.equals(SitterSite.HER_PLACE)&&stage==2?HeDidItTexts.HER_PLACE:HeDidItTexts.TABLE);
            case CHAIR->cue(p,rel.equals(SitterSite.HIS_CHAIR)?HeDidItTexts.HIS_CHAIR_SEEN:HeDidItTexts.CHAIR);
            case SINK->{
                if(stage==2){SitterSite.stage(l,b,rel,0);cue(p,HeDidItTexts.TAP_OFF);}
                else if(stage==3){SitterSite.stage(l,b,rel,1);cue(p,HeDidItTexts.TAP_OFF);}
                else if(stage==1){SitterSite.stage(l,b,rel,0);cue(p,HeDidItTexts.WASHED);if(beat==CHORES&&task==WASH){own.putBoolean("TaskDone",true);own.putInt("TaskStep",1);}}
                else if(beat==ALIBI&&task==2&&own.getInt("TaskStep")==0){own.putInt("TaskStep",1);cue(p,HeDidItTexts.ERRAND_DONE[2]);}
                else cue(p,HeDidItTexts.SINK_CLEAN);
            }
            case FRIDGE->cue(p,SitterSite.stage(l,b,SitterSite.FRIDGE_TOP)==2?HeDidItTexts.FRIDGE_SCRIBBLED:HeDidItTexts.FRIDGE);
            case BATH->{
                if(beat==HIDE){seek(p,b,own,BATH_SPOT,HeDidItTexts.NOBODY_HERE);break;}
                if(stage<2&&w.getBoolean("Drained")){house(p,x->x.remove("Drained"));cue(p,HeDidItTexts.BATH_EMPTY);break;}
                if(stage<2){SitterSite.stage(l,b,SitterSite.BATH_TAP,2);SitterSite.stage(l,b,SitterSite.BATH_FOOT,3);cue(p,HeDidItTexts.BATH_RUN);
                    l.playSound(null,b.offset(SitterSite.BATH_TAP),SoundEvents.BUCKET_EMPTY,SoundSource.BLOCKS,.6F,.8F);
                    if(beat==CHORES&&task==BATH&&own.getInt("TaskStep")==0){own.putInt("TaskStep",1);own.putInt("Fill",100);}}
                else cue(p,own.getInt("Fill")>0?HeDidItTexts.BATH_RUN:HeDidItTexts.BATH_FULL);
            }
            // Tucking her in, while she wants one more story, is a yes.
            case KID_BED->{if(own.getInt("Req")-1==STORY)answer(p,own,true);else cue(p,HeDidItTexts.BED);}
            case WARDROBE->{
                var lower=stage%2==0?rel:rel.below();boolean open=stage>=2;
                SitterSite.stage(l,b,lower,open?0:2);SitterSite.stage(l,b,lower.above(),open?1:3);
                l.playSound(null,b.offset(lower),open?SoundEvents.WOODEN_DOOR_CLOSE:SoundEvents.WOODEN_DOOR_OPEN,SoundSource.BLOCKS,.6F,1.2F);
                if(!open)seek(p,b,own,WARDROBE_SPOT,HeDidItTexts.WARDROBE_EMPTY);
                else if(own.getInt("Sight")>0&&own.getBoolean("Looked"))end(l,b,p,own,own.getInt("SightSeen")>0);
            }
            // 0.4.826: a sitter who is finished opens the page itself (LiteraryVignettes); to anybody else it is somebody's.
            case HALL_TABLE->{if(!rel.equals(SitterSite.ENDING))return false;cue(p,stage==2?HeDidItTexts.NOT_YOURS:HeDidItTexts.NOTE_HELD);}
            case LAUNDRY->{if(stage==1){SitterSite.stage(l,b,rel,0);cue(p,HeDidItTexts.LAUNDRY_TIPPED);}else cue(p,HeDidItTexts.LAUNDRY);}
            case SOFA->{
                if(stage==2){SitterSite.stage(l,b,rel,0);cue(p,HeDidItTexts.BOOK_UNDER);if(beat==CHORES&&task==BOOK){own.putBoolean("TaskDone",true);own.putInt("TaskStep",1);own.putBoolean("HasBook",true);}}
                else if(beat==ALIBI&&task==3&&own.getInt("TaskStep")==0){own.putInt("TaskStep",1);cue(p,HeDidItTexts.ERRAND_DONE[3]);}
                else cue(p,HeDidItTexts.SOFA);
            }
            case CHEST->{
                if(beat==HIDE){seek(p,b,own,CHEST_SPOT,HeDidItTexts.CHEST_EMPTY);break;}
                if(stage==0){SitterSite.stage(l,b,rel,1);cue(p,HeDidItTexts.CHEST_OPEN);if(beat==CHORES&&task==BLANKET)own.putInt("TaskStep",1);}
                else if(stage==1&&beat==CHORES&&task==BLANKET){SitterSite.stage(l,b,rel,2);cue(p,HeDidItTexts.TOOK_BLANKET);own.putBoolean("TaskDone",true);own.putInt("TaskStep",1);}
                // Putting her blanket back; when nobody took it out, seeing it is there and shutting the lid on it.
                else if(beat==ALIBI&&task==1&&own.getInt("TaskStep")==0){SitterSite.stage(l,b,rel,stage==2?1:0);cue(p,stage==2?HeDidItTexts.PUT_BACK:HeDidItTexts.STILL_THERE);own.putInt("TaskStep",1);}
                else cue(p,stage==1?HeDidItTexts.CHEST_OPEN:stage==2?HeDidItTexts.CHEST_EMPTY:HeDidItTexts.CHEST_SHUT);
            }
            case LAMP,PENDANT->{if(stage==1){SitterSite.lit(l,b,rel,true);cue(p,HeDidItTexts.LAMP_ON);}else cue(p,HeDidItTexts.LAMP);}
            case BULB->{if(stage==1){SitterSite.lit(l,b,rel,true);cue(p,HeDidItTexts.BULB_ON);}else cue(p,HeDidItTexts.BULB);}
        }
        return true;
    }

    /** A sound at a point for this sitter alone. */
    static void hear(ServerPlayer p,SoundEvent sound,Vec3 at,float volume,float pitch){
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),SoundSource.AMBIENT,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));
    }

    /** Nothing of the house is kept outside its copy's record. */
    public static void clearAll(){}
}
