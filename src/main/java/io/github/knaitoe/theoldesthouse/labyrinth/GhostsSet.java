package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import io.github.knaitoe.theoldesthouse.network.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Seven personal filming days. An actual departure and subsequent door arrival alone admit the next day. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class GhostsSet {
    public static final LabyrinthPlace PLACE=LabyrinthPlace.GHOSTS_SET;
    public static final String STATE="ghosts_set_0485";
    public static final String MERRY_JAR="MerryJar0325";
    static final String MERRY_LINE_BEFORE="MerryLineA0325",MERRY_LINE_AFTER="MerryLineB0325";
    public static final int DAYS=7, STAND=0, SIT=1, CROUCH=2, CRAWL=3, WALL=4, BED=5, FLINCH=6, SLUMP=7, VOMIT=8, HAND=9,LEAP=10,EATING=11,CHOKING=12,DEAD=13,PRAY=14,FALL=15,IMPACT=16,HELP=17,SLIP=18,WARY=19,
        /** 0.4.325: sitting on the floor, knees drawn up, arms round them (Merry in the basement after the supper). */
        FLOOR=20;
    public static final String[] PEOPLE={"Marjorie","Merry","John","Sarah","Barry","Father Wanderly"};
    public static final int[] ROLES={LiteraryActor.GHOST_MARJORIE,LiteraryActor.GHOST_MERRY,LiteraryActor.GHOST_JOHN,LiteraryActor.GHOST_SARAH,LiteraryActor.GHOST_PRODUCER,LiteraryActor.GHOST_PRIEST};
    public static final String[] TITLES={"The interviews and reconstructions","The family dinner","The upstairs reconstruction","The private conversation","The evaluation","The exorcism","The final pickup"};
    public static final int[] LENGTH={800,1200,1000,1200,1000,780,1560};
    private static final int[][] EXPOSURES={{160,360,560,740},{300,570,900,1100},{250,420,620,900},{170,470,780,1080},{170,480,650,900},{180,560,735,770},{180,550,800,1100}};
    private record Line(int tick,int speaker,String text,boolean written) {Line(int tick,int speaker,String text){this(tick,speaker,text,false);}}
    // Original adaptation dialogue. Recollections and recreated incidents are explicitly distinguished from documentary takes.
    private static final List<List<Line>> LINES=List.of(
        List.of(new Line(5,4,"Could somebody find Merry for me? We'll do hers first."),
            new Line(100,1,"We write right on the pages. She makes up the story. I make her change the bad endings."),
            new Line(220,0,"Tell them about your little animals, Merry. The ones I always have to rescue for you."),
            new Line(360,1,"I tied my door shut and put a jug on top of it. In the morning there was a note on my pillow."),
            new Line(520,3,"Those are her books, Barry. Please give them back when you finish."),new Line(660,2,"We're doing this to help her. Make sure that's in there.")),
        List.of(new Line(5,4,"Everybody stay where you are a second. Good. We're going."),
            new Line(100,1,"Could I borrow your sparkly hat for school tomorrow?"),
            new Line(280,3,"Marjorie? Are you feeling sick?"),
            new Line(400,0,"You will die, Merry. So will everyone sitting here. My hat isn't for dead things."),
            new Line(500,2,"Everybody take hands. Let's pray."),new Line(650,3,"Come out, sweetheart. We'll go upstairs. I'll stay with you."),
            new Line(760,0,"Your hand, Dad. Down here."),new Line(880,2,"Ah! My hand—"),
            new Line(1000,0,"You put your hand in the old metal under there, Dad. You did that yourself."),new Line(1140,0,"Merry isn't the only one who can change her voice.")),
        List.of(new Line(5,4,"Marjorie, can you show us where you were? Your dad can stand beside you."),
            new Line(180,0,"They are inside my head. I can't get away from them."),new Line(340,3,"John, be careful. Help her down."),
            new Line(540,0,"Merry, you keep telling people things. What would you tell them with no tongue?"),
            new Line(680,1,"I don't want to do this part again."),new Line(840,3,"That's enough. Give them a minute.")),
        List.of(new Line(5,0,"Down here. Can you put the camera down? Just for this."),
            new Line(170,0,"I can do the voice whenever. The other ones just start."),
            new Line(320,0,"Dad got his show. We get to keep the house. I did that, didn't I? You can thank me later."),
            new Line(470,1,"Then you can stop doing it to me. Can't you?"),new Line(620,4,"We need Merry upstairs, please. We're ready for her."),
            new Line(660,1,"That's my house. You won't fit, Marjorie."),new Line(745,0,"There's room in here."),
            new Line(780,1,"Stop! That's my house!"),new Line(1030,0,"Did you get it? All of it?")),
        List.of(new Line(5,5,"We need to establish what we are dealing with."),new Line(170,0,"With cameras in the room? Your own rules say no."),
            new Line(330,2,"How could she know these things?"),new Line(480,3,"She can read, John. She can use the internet. She's a person."),
            new Line(650,0,"Why do you only film me when I'm being scary?"),
            new Line(840,4,"John, could you say that again? Look at Father when you say it.")),
        List.of(new Line(5,3,"If you want me to stop this, say so."),new Line(150,0,"I'm cold. Please. Someone help me."),
            new Line(330,5,"Keep your places. Do not answer it."),new Line(510,0,"The drawer! I didn't do that."),
            new Line(660,0,"There's something inside it. Who put that there?"),new Line(705,1,"You said you were pretending!"),
            new Line(715,3,"Marjorie!")),
        List.of(new Line(5,4,"Is this ours? No? Okay. I'll leave it."),
            new Line(180,3,"We're having supper. You can leave the case by the door."),new Line(300,0,"Dad, pass me the sauce. Merry won't hand it over."),
            new Line(390,0,"You'll eat it on pizza, Merry. Go on, explain that one to me."),
            new Line(480,1,"WHY?",true),new Line(550,3,"Leave her be. She's always had it with butter."),
            new Line(645,1,"Marjorie? Say it's only pretending."),new Line(740,1,"Mom? Dad? How long until you wake up?"),
            new Line(900,1,"I can't stay here.")));
    private static final List<Line> RITE_SETUP=List.of(
        new Line(5,3,"Why is the window open? It's freezing in here."),
        new Line(75,0,"Mom, could you pull that up? I'm cold."),
        new Line(145,5,"Come closer, John. We are ready to begin."),
        new Line(215,2,"Merry, come over here. Stay with us."),
        new Line(280,4,"Just a moment. We've still got someone in the doorway."));
    private GhostsSet() {}
    public static boolean built(LabyrinthData d,BlockPos b) { return d.state(STATE).getBoolean(Long.toString(b.asLong())); }
    public static void markBuilt(LabyrinthData d,BlockPos b) {var t=d.state(STATE);t.putBoolean(Long.toString(b.asLong()),true);d.setState(STATE,t);}
    public static void clearAll() { GhostsLights.clearAll(); GhostsCrew.clearAll(); }
    static int day(CompoundTag own) { return Math.max(1,Math.min(DAYS,own.getInt("FilmDay"))); }
    public static void arrive(ServerPlayer p,CompoundTag own) {
        if(own.getBoolean("Completed")||own.getBoolean("Ready")&&!own.getBoolean("Filming0485"))return;
        boolean newDay=false;
        // 0.4.404: when the set has a lead, a reader coming in is a second camera on their take (GhostsCrew).
        own.putLong(GhostsCrew.ON_SET,p.level().getGameTime());
        if(!own.getBoolean("Filming0485")) { own.putBoolean("Filming0485",true);own.putInt("FilmDay",1);own.putInt("ShotClock",0);newDay=true; }
        else if(own.getBoolean(GhostsCrew.CREWED)) {
            // Back after a take of someone else's: their own next day, from the first one they have not filmed, unless they saw the last day end.
            own.remove(GhostsCrew.CREWED);
            if(!own.getBoolean(GhostsCrew.WATCHED)){var home=LiteraryVignettes.base(p,PLACE);if(home!=null)GhostsErrands.reset(p,home,own);for(String key:DAY_KEYS)own.remove(key);own.putInt("FilmDay",GhostsCrew.firstUnfilmed(own));own.putInt("ShotClock",0);own.putBoolean("DayDone",false);own.putBoolean("Rolling",false);own.putBoolean("CastPlaced",false);own.remove("BedroomPickup");own.remove("PickupStep0");own.remove("PickupStep1");newDay=true;}
        }
        else if(own.getBoolean("DayDone")&&own.getBoolean("FilmDoorExit")&&day(own)<DAYS) {
            // A reader who has been a second camera may have days missing behind them: theirs is the first unfilmed one.
            own.putInt("FilmDay",own.getBoolean(GhostsCrew.SECOND_CAMERA)?GhostsCrew.firstUnfilmed(own):day(own)+1);own.putInt("ShotClock",0);own.putBoolean("DayDone",false);own.putBoolean("Rolling",false);own.putBoolean("CastPlaced",false);newDay=true;
        }
        own.putBoolean("FilmDoorExit",false);own.remove("FrameNonce");
        if(newDay){for(String key:List.of("JumpFrozen0488","JumpEject0488","JumpApproach0495","JumpLandingLine0495","GhostActorX","GhostActorY","GhostActorZ","GhostVoice","GhostVoiceUntil","PrivacyPitch0490","GhostPrivacyPitch","WallFallSpeed0490","WallImpact0490","LightsOut0242"))own.remove(key);
            // 0.4.247: yesterday's errands are over; the table is as it is.
            var home=LiteraryVignettes.base(p,PLACE);if(home!=null)GhostsErrands.reset(p,home,own);else own.remove(GhostsErrands.KEY);}
        LiteraryVignettes.reward(p,PLACE,own,"Camcorder",new ItemStack(LiteraryRegistry.CAMCORDER.get()));
        var rolling=leadOnSet(p);
        if(rolling!=null){var ownL=LiteraryVignettes.personal(LabyrinthData.get(p.server),rolling.getUUID(),PLACE);
            p.displayClientMessage(Component.literal((day(ownL)==DAYS?"Day ":"Filming day ")+day(ownL)+": "+TITLES[day(ownL)-1]+". "+rolling.getGameProfile().getName()+" is already filming. You're a second camera."),false);
            p.displayClientMessage(Component.literal("Barry: "+VignetteTailoring.crew(p,"Hi. Grab a camera and stay out of their shot.")),true);return;}
        p.displayClientMessage(Component.literal((day(own)==DAYS?"Day ":"Filming day ")+day(own)+": "+TITLES[day(own)-1]+"."),false);
        // 0.4.199 (owner: "the director should address the player as soon as they enter so they know to seek him out"): Barry
        // calls the camera operator over from the video village the moment they come in.
        // 0.4.242: on the last day, once Barry has gone out of the front door, nobody calls the reader over.
        if(day(own)==DAYS&&own.getBoolean("DayDone"))return;
        p.displayClientMessage(Component.literal("Barry: "+VignetteTailoring.crew(p,callOver(own))),true);
    }
    /** 0.4.404: another reader already filming on the set, whose take a reader coming in joins; null when there is none. */
    static ServerPlayer leadOnSet(ServerPlayer p){
        // 0.4.553: the lead of the set this reader is on (GhostsCrew, by copy).
        var d=LabyrinthData.get(p.server);var stored=GhostsCrew.storedLead(d,GhostsCrew.setOf(p));if(stored==null)return null;
        var lead=p.server.getPlayerList().getPlayer(stored);if(lead==null||lead==p||!LiteraryVignettes.inside(lead,PLACE)||GhostsCrew.setOf(lead)!=GhostsCrew.setOf(p))return null;
        var own=LiteraryVignettes.personal(d,lead.getUUID(),PLACE);return own.getBoolean("Filming0485")&&!own.getBoolean("Completed")&&!own.getBoolean("Ready")?lead:null;
    }
    /** 0.4.404: every key one filming day leaves behind (the production a second camera follows, with GhostsCrew's own exceptions). */
    static List<String> dayKeys(){return DAY_KEYS;}
    /** What Barry calls out as the reader comes in: the first morning, a later one, or a day already in the can. */
    /** Every scripted line of a day, as spoken. */
    public static List<String> script(int day){return LINES.get(day-1).stream().map(l->PEOPLE[l.speaker()]+(l.written()?" holds up a card: ":": ")+l.text()).toList();}
    public static String callOver(CompoundTag own){
        // 0.4.242 (owner: "cut recording dialogue from the seventh day"): on the last day the crew are only collecting their gear.
        if(day(own)==DAYS)return "Hi. Have you seen the other case? Come in here a second.";
        if(own.getBoolean("DayDone"))return "I think we've got it. Come in and have a look.";
        return day(own)==1?"Hi. Over here, in the den. Can I borrow you a minute?"
                :"Hi. Can you come in here a minute? We're nearly ready.";
    }
    /** Every key one filming day leaves behind, cleared when another day begins. */
    private static final List<String> DAY_KEYS=List.of("JumpFrozen0488","JumpEject0488","JumpApproach0495","JumpLandingLine0495","GhostActorX","GhostActorY","GhostActorZ","GhostVoice","GhostVoiceUntil","GhostVoiceId","PrivacyPitch0490","GhostPrivacyPitch","WallFallSpeed0490","WallImpact0490","WallHelpStep","RiteSetupClock","RiteSetupDone","FamilyShoved","FamilyShoveAt","FamilyFollow2","FamilyFollow3","FamilyFollow5",
        "BedroomPickup","PickupStep0","PickupStep1","MerryExitStep0488","MerryLeft0488","MerryBasement0325","MerryWait0325",MERRY_JAR,MERRY_LINE_BEFORE,MERRY_LINE_AFTER,"CrewExit0490_4","CrewExit0490_5","CrawlChair04112","AcceptedScene131","GhostShakeUntil","GhostFreezeTarget","GhostEyeX","GhostEyeY","GhostEyeZ","GhostYaw","GhostPitch","JumpBodyYaw","BoxStep04172","FrameNonce","FilmIdle0490","LightsOut0242",GhostsErrands.KEY);
    /**
     * 0.4.172 (owner: "add a command to trigger specific film days for testing"): puts one reader at the start of a filming
     * day, as a fresh arrival on that day would be, with the cast restaged and that day's log and frames cleared; with
     * {@code pickup}, day four starts at the upstairs pickup with both sisters already up the stairs. Earlier days are not
     * filmed by it, so a run that skips days never completes the account. Returns why it refused, or null.
     */
    public static String jumpToDay(ServerPlayer p,int day,boolean pickup){
        if(day<1||day>DAYS)return "There are "+DAYS+" filming days.";
        if(pickup&&day!=4)return "Only day four has the upstairs pickup.";
        if(!LiteraryVignettes.inside(p,PLACE))return "Go through the door into the Ghosts set first.";
        var data=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(data,p.getUUID(),PLACE);
        if(own.getBoolean("Completed"))return "This reader has finished the filming. The shortcut does not reopen a finished account.";
        if(!own.getBoolean("Filming0485"))return "The filming has not begun for this reader.";
        var home=LiteraryVignettes.base(p,PLACE);if(home!=null)GhostsErrands.reset(p,home,own);
        for(String key:DAY_KEYS)own.remove(key);
        own.putInt("FilmDay",day);own.putInt("ShotClock",pickup?575:0);own.putBoolean("DayDone",false);own.putBoolean("Rolling",false);own.putBoolean("CastPlaced",false);own.putBoolean("FilmDoorExit",false);
        own.remove("FilmLog"+day);own.remove("FramesDay"+day);own.putInt("FilmedDays",own.getInt("FilmedDays")&~(1<<(day-1)));
        if(pickup){own.putBoolean("BedroomPickup",true);own.putInt("PickupStep0",PICKUP_ROUTE.length);own.putInt("PickupStep1",PICKUP_ROUTE.length);}
        LiteraryVignettes.save(data,p.getUUID(),PLACE,own);
        p.displayClientMessage(Component.literal("Filming day "+day+": "+TITLES[day-1]+(pickup?", from the upstairs pickup":"")+". Speak with Barry when you're ready."),false);
        return null;
    }
    public static String status(ServerPlayer p){
        var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);int d=day(own);var filmed=new ArrayList<Integer>();for(int i=1;i<=DAYS;i++)if((own.getInt("FilmedDays")&(1<<(i-1)))!=0)filmed.add(i);
        return "Ghosts set: "+(own.getBoolean("Completed")?"completed":own.getBoolean("Filming0485")?"day "+d+" ("+TITLES[d-1]+"), clock "+own.getInt("ShotClock")+"/"+LENGTH[d-1]+(own.getBoolean("Rolling")?", rolling":"")+(own.getBoolean("DayDone")?", done":"")+(own.getBoolean("BedroomPickup")?", upstairs pickup":""):"not filming")+"; filmed days "+filmed+"; "+GhostsCrew.describe(p);
    }
    /** Called only by the physical doorway departure hook, never by logout, a death or a scene timer. */
    public static void depart(ServerPlayer p) {
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);
        // 0.4.242: walking out during the last day's supper still ends the day. What happened at the table happened; the reader
        // finds the house dark and the three of them still there when they come back.
        if(day(own)==DAYS&&objectiveAccepted(own)&&!own.getBoolean("DayDone")){
            own.putInt("ShotClock",LENGTH[DAYS-1]);own.putBoolean("DayDone",true);own.putBoolean("Rolling",false);own.putBoolean("MerryLeft0488",true);own.putBoolean(MERRY_JAR,true);
            own.putInt("MerryExitStep0488",MERRY_EXIT.length);own.putInt("CrewExit0490_4",CREW_EXIT.length);own.putInt("CrewExit0490_5",CREW_EXIT.length);
            own.putInt("FilmedDays",own.getInt("FilmedDays")|(1<<(DAYS-1)));own.putInt("Beat",own.getInt("Visit"));
        }
        own.putBoolean("FilmDoorExit",true);own.remove("FrameNonce");LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
    }
    /** Click to roll, click to stop: the reader's own camera, in hand and rolling, on the set. */
    public static boolean recording(ServerPlayer p) {
        return LiteraryVignettes.inside(p,PLACE)&&CamcorderItem.filming(p);
    }
    /** A centred lens and an actual unobstructed native ray; adjacent table tops do not count as transparent. */
    public static boolean framed(ServerPlayer p,Vec3 target) {
        return framed(p,p.getEyePosition(),p.getLookAngle(),target);
    }
    private static boolean frozen(CompoundTag own){return day(own)==6&&own.getBoolean("JumpFrozen0488")&&!own.getBoolean("DayDone");}
    private static Vec3 lensEye(ServerPlayer p,CompoundTag own){return frozen(own)?new Vec3(own.getDouble("GhostEyeX"),own.getDouble("GhostEyeY"),own.getDouble("GhostEyeZ")):p.getEyePosition();}
    /** Only the live, held owner camera feels the request to lower it; its actual aim still frames the recording. */
    public static boolean privacyPull(ServerPlayer p,CompoundTag own){return day(own)==4&&own.getBoolean("Rolling")&&!own.getBoolean("BedroomPickup")&&own.getInt("ShotClock")>0&&own.getInt("ShotClock")<220&&recording(p);}
    private static Vec3 lensLook(ServerPlayer p,CompoundTag own){return frozen(own)?Vec3.directionFromRotation(own.getFloat("GhostPitch"),own.getFloat("GhostYaw")):p.getLookAngle();}
    private static boolean framed(ServerPlayer p,Vec3 eye,Vec3 look,Vec3 target){
        var ray=target.subtract(eye);if(ray.lengthSqr()>32*32||ray.lengthSqr()<.01||look.dot(ray.normalize())<Math.cos(Math.toRadians(32)))return false;
        var hit=p.serverLevel().clip(new ClipContext(eye,target,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p));
        return hit.getType()==HitResult.Type.MISS||hit.getLocation().distanceToSqr(target)<.0025;
    }
    private static LiteraryActor person(ServerPlayer p,BlockPos b,int i) {
        var d=LabyrinthData.get(p.server);var world=LiteraryVignettes.shared(d,PLACE);String key=LiteraryVignettes.actorId(p,PLACE,"Film"+PEOPLE[i],true);
        // Claim the existing three native family bodies once rather than deleting or duplicating their identities.
        String old=switch(i){case 1->"Child";case 2->"Father";case 3->"Mother";default->"";};
        if(!world.hasUUID(key)&&!old.isEmpty()&&world.hasUUID(old)&&p.serverLevel().getEntity(world.getUUID(old)) instanceof LiteraryActor legacy&&legacy.owner().isEmpty()) {
            legacy.bind(PLACE,p.getUUID());legacy.appearance(ROLES[i],STAND);world.putUUID(key,legacy.getUUID());world.remove(old);LiteraryVignettes.shared(d,PLACE,world);
        }
        var home=i<4?new BlockPos(i==0||i==2?-1:2,0,i<2?-20:-18):new BlockPos(7,0,i==4?-5:-8);
        var at=b.offset(home);if(!Chunks.column(p.serverLevel(),at)||!p.serverLevel().areEntitiesLoaded(ChunkPos.asLong(at.getX()>>4,at.getZ()>>4)))return null;
        var a=LiteraryVignettes.actor(p,PLACE,"Film"+PEOPLE[i],ROLES[i],home,true);
        if(a!=null){a.setNoGravity(true);a.setCustomName(Component.literal(PEOPLE[i]));a.setCustomNameVisible(false);}return a;
    }
    private static void pose(LiteraryActor a,int phase) { a.appearance(a.role(),phase); }
    private static void place(LiteraryActor a,BlockPos b,double x,double y,double z,float yaw,int phase) {
        pose(a,phase);a.moveTo(b.getX()+x,b.getY()+y,b.getZ()+z,yaw,0);a.yHeadRot=yaw;a.yBodyRot=yaw;
    }
    /** Scripted movement still goes through native collision; no tick teleports a visible actor through a table or wall. */
    private static void toward(LiteraryActor a,BlockPos b,double x,double y,double z,double speed) {
        GhostsMotion.toward(a,new Vec3(b.getX()+x,b.getY()+y,b.getZ()+z),speed);
    }
    private static Vec3 focus(BlockPos b,int day) { return Vec3.atBottomCenterOf(b.offset(switch(day){case 3,5,6->new BlockPos(-6,5,-21);case 4->GhostsSetRooms.BASEMENT;default->GhostsSetRooms.TABLE;})); }
    /** The occupied room, including its floor, admits the take. A downstairs camera cannot consume an upstairs scene. */
    public static boolean inRoom(ServerPlayer p,BlockPos b,int d,boolean pickup){
        double x=p.getX()-b.getX(),y=p.getY()-b.getY(),z=p.getZ()-b.getZ();
        if(d==3||d==5||d==6)return x>-11&&x<-2&&y>=4.5&&y<10&&z<-14&&z>-26;
        if(d==4)return pickup?x>3&&x<11&&y>=4.5&&y<10&&z<-14&&z>-26:x>3&&x<11&&y>=-4.5&&y<-1&&z<-13&&z>-26;
        if(d==2||d==7)return x>-6&&x<5&&y>=-.5&&y<4&&z<-13&&z>-26;
        return x>-11&&x<5&&y>=-.5&&y<4&&z<-12&&z>-26;
    }
    static void spoken(ServerPlayer p,CompoundTag own,String who,String text){say(p,who+": "+text);heard(p,own,who,text);}
    /** 0.4.404: the lead's second cameras during the lead's take, with their own records; empty at every other time. */
    private static List<ServerPlayer> crewNow=List.of();
    private static final Map<UUID,CompoundTag> CREW_OWN=new HashMap<>();
    private static ServerPlayer leadNow;
    /** The second cameras on this reader's take while it runs; empty otherwise. */
    static List<ServerPlayer> crewOf(ServerPlayer p){return p==leadNow?crewNow:List.of();}
    /** What the take says aloud reaches the lead and every second camera on it. */
    static void say(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);if(p==leadNow)for(var q:crewNow)q.displayClientMessage(Component.literal(text),true);}
    /** A sound of the take, heard by the lead and every second camera on it. */
    static void sound(ServerPlayer p,net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound,double x,double y,double z,float volume,float pitch){
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(sound,net.minecraft.sounds.SoundSource.NEUTRAL,x,y,z,volume,pitch,p.getRandom().nextLong()));
        if(p==leadNow)for(var q:crewNow)q.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(sound,net.minecraft.sounds.SoundSource.NEUTRAL,x,y,z,volume,pitch,q.getRandom().nextLong()));
    }
    /** Particles of the take, seen by the lead and every second camera on it. */
    private static void particles(ServerPlayer p,net.minecraft.core.particles.ParticleOptions kind,double x,double y,double z,int count,double dx,double dy,double dz,double speed){
        p.serverLevel().sendParticles(p,kind,false,x,y,z,count,dx,dy,dz,speed);if(p==leadNow)for(var q:crewNow)q.serverLevel().sendParticles(q,kind,false,x,y,z,count,dx,dy,dz,speed);
    }
    private static boolean riteSetup(ServerPlayer p,BlockPos b,LiteraryActor[] cast,CompoundTag own){
        if(own.getBoolean("RiteSetupDone")||own.getInt("ShotClock")>0)return false;
        int before=own.getInt("RiteSetupClock"),now=before+5;own.putInt("RiteSetupClock",now);pose(cast[0],BED);
        for(int i:new int[]{1,2,3,5})face(cast[i],cast[0].getEyePosition());
        for(var line:RITE_SETUP)if(line.tick()>before&&line.tick()<=now&&p.distanceToSqr(cast[line.speaker()])<24*24){spoken(p,own,PEOPLE[line.speaker()],line.text());cast[line.speaker()].speaks(line.text());}
        capture(p,own,"RiteSetup",cast[0].getEyePosition());
        if(now>=300)own.putBoolean("RiteSetupDone",true);display(p,own,b);return true;
    }
    private static final double[][] WALL_HELP={{-5.2,5,-21.5},{-8.4,5,-21.5},{-8.4,5,-23.5}};
    private static void wallHelp(BlockPos b,LiteraryActor john,CompoundTag own){
        int step=own.getInt("WallHelpStep");if(step>=WALL_HELP.length){pose(john,HELP);return;}
        pose(john,STAND);var v=WALL_HELP[step];var at=Vec3.atLowerCornerOf(b).add(v[0],v[1],v[2]);GhostsMotion.toward(john,at,.34);if(john.position().distanceToSqr(at)<.02)own.putInt("WallHelpStep",step+1);
    }
    private static final double[][] FAMILY_FOLLOW={{-5.5,5,-18.4},{-5.5,5,-15.5},{-5.5,5,-12.5}};
    private static void familyAfterMarjorie(ServerPlayer p,BlockPos b,LiteraryActor[] cast,CompoundTag own){
        if(own.getInt("JumpApproach0495")<3)return;
        long now=p.level().getGameTime();
        if(!own.getBoolean("FamilyShoved")&&cast[0].position().distanceToSqr(cast[2].position())<1.21){own.putBoolean("FamilyShoved",true);own.putLong("FamilyShoveAt",now);spoken(p,own,"Sarah","Marjorie! John, stop her!");cast[3].speaks("Marjorie! John, stop her!");}
        if(!own.getBoolean("FamilyShoved"))return;long elapsed=now-own.getLong("FamilyShoveAt");
        if(elapsed<18){pose(cast[2],FLINCH);toward(cast[2],b,-7.4,5,-20.2,.95);}
        for(int i:new int[]{2,3,5}){
            if(elapsed<(i==2?18:i==3?30:50))continue;
            String key="FamilyFollow"+i;int step=own.getInt(key);if(step>FAMILY_FOLLOW.length){face(cast[i],cast[0].getEyePosition());continue;}
            Vec3 target;if(step==FAMILY_FOLLOW.length||i!=2&&step==FAMILY_FOLLOW.length-1)target=Vec3.atLowerCornerOf(b).add(i==2?-3.5:-5.5,5,i==2?-12.5:i==3?-13.3:-14.6);else{var v=FAMILY_FOLLOW[step];target=Vec3.atLowerCornerOf(b).add(v[0],v[1],v[2]);}
            pose(cast[i],STAND);GhostsMotion.toward(cast[i],target,i==5?.28:.34);face(cast[i],cast[0].getEyePosition());if(cast[i].position().distanceToSqr(target)<.025)own.putInt(key,step+1);
        }
    }
    private static void heard(ServerPlayer p,CompoundTag own,String speaker,String text){TalkHistory.heard(p,"ghosts/day/"+day(own),speaker,"the Barrett house, filming day "+day(own),text);if(p==leadNow)for(var q:crewNow)TalkHistory.heard(q,"ghosts/day/"+day(own),speaker,"the Barrett house, filming day "+day(own),text);}
    private static void face(LiteraryActor a,Vec3 at){
        GhostsMotion.look(a,at);
    }
    /** 0.4.242: the day-two grace; Merry gives Sarah her hand at this tick of the take. */
    static final int GRACE_MERRY=545;
    /** 0.4.324: up off a seat onto the floor beside it, in one move the client carries out as standing up (GhostsMotion.rise). */
    private static void riseTo(LiteraryActor a,BlockPos b,double x,double z,int phase){
        if(seatedPose(a.role(),a.phase())&&!seatedPose(a.role(),phase)&&a.getY()-b.getY()>.1)GhostsMotion.rise(a,Vec3.atLowerCornerOf(b).add(x,0,z));
        pose(a,phase);
    }
    /** 0.4.324: back to a seat on foot at floor height to the spot beside it, then down onto it in one move (GhostsMotion.sit). */
    private static void sitBack(LiteraryActor a,BlockPos b,double standX,double standZ,double seatX,double seatZ,float yaw){
        if(a.phase()==SIT)return;
        var stand=Vec3.atLowerCornerOf(b).add(standX,0,standZ);
        if(a.position().distanceToSqr(stand)>.03){pose(a,STAND);GhostsMotion.toward(a,stand,.16);return;}
        pose(a,SIT);GhostsMotion.sit(a,Vec3.atLowerCornerOf(b).add(seatX,seatedHeight(a.getScale()),seatZ),yaw);
    }
    /** Turn to face the table once arrived, rather than the way the actor last walked. */
    private static void settle(LiteraryActor a,BlockPos b,double x,double z,float yaw){
        if(Math.abs(a.getX()-b.getX()-x)>.1||Math.abs(a.getZ()-b.getZ()-z)>.1)return;
        a.setYRot(net.minecraft.util.Mth.approachDegrees(a.getYRot(),yaw,30));a.setYBodyRot(a.getYRot());a.setYHeadRot(net.minecraft.util.Mth.approachDegrees(a.getYHeadRot(),yaw,30));
    }
    private static void waiting(ServerPlayer p,CompoundTag own,LiteraryActor[] cast){
        if(day(own)==DAYS&&own.getBoolean("DayDone"))return;
        long now=p.level().getGameTime();if(own.contains("FilmIdle0490")&&now-own.getLong("FilmIdle0490")<260)return;
        int next=own.getInt("FilmIdleLine0490"),speaker=next%4;var a=cast[speaker];if(p.distanceToSqr(a)>14*14)return;
        var idle=idleLine(own,next);say(p,idle);int colon=idle.indexOf(':');if(colon>0)heard(p,own,idle.substring(0,colon),idle.substring(colon+1).strip());if(day(own)==DAYS&&speaker==1)a.silent();else a.speaks(idleLine(own,next));own.putLong("FilmIdle0490",now);own.putInt("FilmIdleLine0490",next+1);
    }
    private static int objective(CompoundTag own){return day(own)*2+(day(own)==4&&own.getBoolean("BedroomPickup")?1:0);}
    public static boolean objectiveAccepted(CompoundTag own){return own.contains("AcceptedScene131")&&own.getInt("AcceptedScene131")==objective(own);}
    public static String idleLine(CompoundTag own,int next){
        // 0.4.242 (owner: "cut recording dialogue from the seventh day"): the show is over on day seven; nobody asks about the camera.
        if(day(own)==DAYS)return new String[]{"Marjorie: Merry, the pan is right there.","Merry holds up a card: NO.","Sarah: Butter on yours, Merry?","John: I can reach. You stay there."}[Math.floorMod(next,4)];
        String[] words=objectiveAccepted(own)&&day(own)!=DAYS?new String[]{"Marjorie: Like this?","Merry: Are you getting this?","Sarah: Do you need us back where we were?","John: Is everyone in the frame?"}:new String[]{"Marjorie: Merry, did you move my book?","Merry: I left it where you put it.","Sarah: Mind the glasses, please.","John: That bulb's going again."};return words[Math.floorMod(next,words.length)];
    }
    /** 0.4.242 (owner: "Marjorie still halfway out of the bed"): where she lies so the bed pose puts her head on the pillow (z -23.9) and her feet at the foot. */
    static final double BED_LIE_Z=-22.45;
    private static final double[][] CREW_EXIT={{7.5,0,-3.5},{7.5,0,-2.5},{4.5,0,-2.5},{2.5,0,-2.5},{1.5,0,-1.5}};
    private static boolean crewExit(BlockPos b,LiteraryActor[] cast,CompoundTag own){
        boolean gone=true;for(int i=4;i<6;i++){String key="CrewExit0490_"+i;int step=own.getInt(key);if(step>=CREW_EXIT.length){offstage(cast[i]);continue;}gone=false;var at=CREW_EXIT[step];pose(cast[i],STAND);toward(cast[i],b,at[0],at[1],at[2],.4);if(cast[i].position().distanceToSqr(Vec3.atLowerCornerOf(b).add(at[0],at[1],at[2]))<.12){own.putInt(key,step+1);if(step+1==CREW_EXIT.length)offstage(cast[i]);}}
        return gone;
    }
    /**
     * 0.4.242 (owner: "ensure all npcs properly leave the house too"): someone who has gone out through the front door is gone, not
     * standing in the hall. They are hidden where they went out and come back when a day is staged again.
     */
    private static void offstage(LiteraryActor a){if(a.isInvisible())return;GhostsMotion.stop(a);a.setDeltaMovement(Vec3.ZERO);a.setInvisible(true);}
    /** The thigh underside, rather than its centre joint, rests on the original ten-pixel seat. */
    public static double seatedHeight(float scale){return .625+(.125-.001)*scale;}
    public static boolean seatedPose(int role,int phase){return switch(phase){
        case SIT,SLUMP,VOMIT,HAND,EATING,CHOKING,DEAD,SLIP,WARY->true;
        case PRAY->role==LiteraryActor.GHOST_MERRY;
        default->false;
    };}
    private static void fitSavedSeats(BlockPos b,LiteraryActor[] cast){
        for(var a:cast){if(a==null||a.getPersistentData().getBoolean("GhostSeat0492"))continue;
            if(!seatedPose(a.role(),a.phase()))continue;
            double y=a.getY()-b.getY();boolean table=Math.abs(y-.625)<.01&&Math.abs(a.getX()-b.getX()-(a.role()==LiteraryActor.GHOST_MARJORIE||a.role()==LiteraryActor.GHOST_JOHN?-.4:2.4))<.15;
            boolean bed=a.role()==LiteraryActor.GHOST_MARJORIE&&Math.abs(y-5.75)<.01&&Math.abs(a.getX()-b.getX()+6.5)<.15;
            if(!table&&!bed){a.getPersistentData().putBoolean("GhostSeat0492",true);continue;}
            var lift=new Vec3(0,(.125-.001)*a.getScale(),0);if(!a.level().noCollision(a,a.getBoundingBox().move(lift)))continue;
            a.move(MoverType.SELF,lift);a.setDeltaMovement(Vec3.ZERO);a.getPersistentData().putBoolean("GhostSeat0492",true);
        }
    }
    private static void stage(BlockPos b,LiteraryActor[] cast,int d) {
        for(var actor:cast){GhostsMotion.stop(actor);GhostsJump.clear(actor);actor.setInvisible(false);actor.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);}
        for(int i=0;i<4;i++){place(cast[i],b,i==0||i==2?-.4:2.4,seatedHeight(cast[i].getScale()),i<2?-19.5:-17.5,i==0||i==2?-90:90,SIT);cast[i].getPersistentData().putBoolean("GhostSeat0492",true);}
        // 0.4.220 (owner: "barry should be facing the monitor"): Barry sits in his director's chair, turned to the field monitor.
        place(cast[4],b,7.5,seatedHeight(cast[4].getScale()),-8.5,-153,SIT);cast[4].getPersistentData().putBoolean("GhostSeat0492",true);place(cast[5],b,7.5,0,-4.5,90,STAND);
        if(d==1){place(cast[0],b,-6,0,-14.5,90,STAND);place(cast[1],b,-9,0,-14.5,-90,STAND);}
        if(d==3||d==6){place(cast[0],b,d==6?-6.5:-9.5,5,d==6?BED_LIE_Z:-24,d==6?0:90,d==6?BED:STAND);place(cast[1],b,-3,5,-19,180,STAND);place(cast[2],b,-5,5,-25,-90,STAND);place(cast[3],b,-5,5,-20,180,STAND);place(cast[5],b,-8,5,-22,180,STAND);}
        if(d==6){place(cast[2],b,-5.5,5,-20.2,180,STAND);place(cast[3],b,-5,5,-25,0,STAND);}
        if(d==4){place(cast[0],b,7,-4,-20,0,STAND);place(cast[1],b,7,-4,-23,180,STAND);}
        if(d==5){for(int i=1;i<4;i++)place(cast[i],b,-9+i*2,5,-24,0,STAND);place(cast[0],b,-6.5,5.125+seatedHeight(cast[0].getScale()),-23.5,0,SIT);place(cast[5],b,-5,5,-20,180,STAND);}
    }
    /** 0.4.404: a second camera asking Barry to roll rolls the lead's take; anyone else rolls their own. */
    public static boolean startTake(ServerPlayer p,CompoundTag own){
        var lead=GhostsCrew.lead(p);if(lead==null)return start(p,own);
        if(!LiteraryVignettes.inside(p,PLACE)||!own.getBoolean("Read_Source"))return false;
        var data=LabyrinthData.get(p.server);var ownL=LiteraryVignettes.personal(data,lead.getUUID(),PLACE);
        if(!LiteraryVignettes.inside(lead,PLACE)||ownL.getBoolean("DayDone"))return false;
        ownL.putBoolean("Rolling",true);ownL.putInt("AcceptedScene131",objective(ownL));LiteraryVignettes.save(data,lead.getUUID(),PLACE,ownL);
        own.putBoolean("Rolling",true);own.putInt("AcceptedScene131",objective(own));return true;
    }
    public static boolean start(ServerPlayer p,CompoundTag own) {
        if(!LiteraryVignettes.inside(p,PLACE)||own.getBoolean("DayDone")||!own.getBoolean("Read_Source"))return false;
        own.putBoolean("Rolling",true);own.putInt("AcceptedScene131",objective(own));return true;
    }
    private static final double[][] PICKUP_ROUTE={{8.5,-4,-18.5},{8.5,-4,-17.5},{8.5,-3,-16.5},{8.5,-2,-15.5},{8.5,-1,-14.5},{8.5,0,-13.5},{8.5,0,-12.5},{2.5,0,-12.5},{.5,0,-12.5},{.5,0,-11.5},{.5,0,-10.5},{1.5,0,-9.5},{1.5,0,-2.5},{-1.5,0,-2.5},{-1.5,1,-3.5},{-1.5,2,-4.5},{-1.5,3,-5.5},{-1.5,4,-6.5},{-1.5,5,-7.5},{-1.5,5,-9.5},{-1.5,5,-12.5},{6.5,5,-12.5},{6.5,5,-14.5},{6.5,5,-20.5}};
    /** Actual walks and their separate branches; null separates routes that no actor walks between. */
    public static List<double[]> filmingRoutes(){
        var all=new ArrayList<double[]>();
        for(var route:new double[][][]{CREW_EXIT,PICKUP_ROUTE,MERRY_EXIT,WALL_HELP,FAMILY_FOLLOW,
                {{6.5,5,-14.5},{5,5,-19}},{{-5.5,5,-20.2},{-7.4,5,-20.2}},
                {{-5.5,5,-12.5},{-3.5,5,-12.5}},{{-5.5,5,-15.5},{-5.5,5,-13.3}},{{-5.5,5,-15.5},{-5.5,5,-14.6}}}){
            for(var at:route)all.add(at.clone());all.add(null);
        }
        return all;
    }
    public static boolean pickupReady(CompoundTag own){return own.getInt("PickupStep0")>=PICKUP_ROUTE.length&&own.getInt("PickupStep1")>=PICKUP_ROUTE.length;}
    private static Vec3 pickupEnd(BlockPos b,int sister){return Vec3.atLowerCornerOf(b).add(sister==0?6.5:5.0,5,sister==0?-20.5:-19.0);}
    private static void pickup(BlockPos b,LiteraryActor[] cast,CompoundTag own){
        for(int i=0;i<2;i++){
            String key="PickupStep"+i;int step=own.getInt(key);if(step>=PICKUP_ROUTE.length)continue;
            // A narrow doorway is crossed in single file, with room for both native bodies.
            if(i==1&&own.getInt("PickupStep0")<PICKUP_ROUTE.length&&(own.getInt("PickupStep0")<step+2||cast[1].position().distanceToSqr(cast[0].position())<1.44)){GhostsMotion.stop(cast[1]);continue;}
            var at=PICKUP_ROUTE[step];var goal=step==PICKUP_ROUTE.length-1?pickupEnd(b,i):Vec3.atLowerCornerOf(b).add(at[0],at[1],at[2]);
            var door=b.offset(0,0,-12);var state=cast[i].level().getBlockState(door);
            if(step>=8&&step<=10&&state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock&&!state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN))((net.minecraft.world.level.block.DoorBlock)state.getBlock()).setOpen(cast[i],cast[i].level(),state,door,true);
            pose(cast[i],STAND);cast[i].setOnGround(true);GhostsMotion.toward(cast[i],goal,.35);
            if(cast[i].position().distanceToSqr(goal)<.04)own.putInt(key,step+1);
        }
    }
    public static boolean cameraCrawl(ServerPlayer p,BlockPos b){double x=p.getX()-b.getX(),z=p.getZ()-b.getZ();return Math.abs(p.getY()-b.getY())<1&&(p.isShiftKeyDown()&&x>=-4&&x<=5&&z>=-22&&z<=-17||x>=-1.4&&x<=2.4&&z>=-20.5&&z<=-18&&!p.serverLevel().noCollision(p,new AABB(p.getX()-.3,p.getY(),p.getZ()-.3,p.getX()+.3,p.getY()+1.8,p.getZ()+.3)));}
    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own) {
        if(!own.getBoolean("Filming0485")||a.isInvisible())return;
        if(a.role()==LiteraryActor.GHOST_PRODUCER){
            int d=day(own);String key="ghosts/barry/"+d;
            if(Talk.resume(p,key))return;
            Talk.beginResumable(p,key,"Barry",q->producerHere(q,a,d));
            String line=VignetteTailoring.crew(p,GhostsConversations.line(own,4));Talk.line(p,"Barry",line);a.speaks(line);producerOffers(p,a,d);return;
        }
        if(a.role()==LiteraryActor.GHOST_MERRY&&day(own)==DAYS&&merryDownstairs(own.getInt("MerryExitStep0488"))&&!own.getBoolean("MerryLeft0488")){
            boolean after=own.getBoolean(MERRY_JAR);var lines=after?MERRY_BASEMENT_AFTER:MERRY_BASEMENT_BEFORE;String key=after?MERRY_LINE_AFTER:MERRY_LINE_BEFORE;
            int i=own.getInt(key);String line=lines[Math.min(i,lines.length-1)];own.putInt(key,i+1);
            p.displayClientMessage(Component.literal("Merry: "+line),true);heard(p,own,"Merry",line);a.speaks(line);GhostsMotion.look(a,p.getEyePosition());return;
        }
        if((a.phase()==SLUMP||a.phase()==DEAD||a.phase()==CHOKING)&&a.role()<=LiteraryActor.GHOST_SARAH){p.displayClientMessage(Component.literal(PEOPLE[a.role()-LiteraryActor.GHOST_MARJORIE]+" does not answer."),true);return;}
        int i=Arrays.stream(ROLES).boxed().toList().indexOf(a.role());if(i<0)return;
        String line=GhostsConversations.line(own,i);boolean written=GhostsConversations.written(own,i);
        p.displayClientMessage(Component.literal((written?"Merry's card":PEOPLE[i])+": "+line),true);heard(p,own,written?"Merry (card)":PEOPLE[i],line);
        if(written)a.silent();else a.speaks(line);
        if(day(own)==4&&i==0&&!recording(p))own.putBoolean("RespectedPrivacy",true);

    }
    private static boolean producerHere(ServerPlayer p,LiteraryActor a,int d){return LiteraryVignettes.inside(p,PLACE)&&a.isAlive()&&!a.isInvisible()&&p.distanceToSqr(a)<36&&day(LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE))==d;}
    private static void producerOffers(ServerPlayer p,LiteraryActor a,int d){
        var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);var replies=new ArrayList<Talk.Reply>();
        boolean done=own.getBoolean("DayDone"),last=d==DAYS&&!done;
        replies.add(Talk.act(done?"Review the edited episode":last?"Stay for supper":"Ready for today's filming",q->{
            if(!producerHere(q,a,d))return;Talk.close(q);var data=LabyrinthData.get(q.server);var now=LiteraryVignettes.personal(data,q.getUUID(),PLACE);
            if(now.getBoolean("DayDone"))LiteraryVignettes.open(q,PLACE,"Episode"+d,edit(q,now,d,false),a.blockPosition());
            else if(!startTake(q,now))q.displayClientMessage(Component.literal("Read the call sheet first."),true);
            LiteraryVignettes.save(data,q.getUUID(),PLACE,now);
        }));
        if(done&&d<DAYS)replies.add(Talk.act("Review the unedited camera log",q->{if(!producerHere(q,a,d))return;Talk.close(q);var now=LiteraryVignettes.personal(LabyrinthData.get(q.server),q.getUUID(),PLACE);LiteraryVignettes.open(q,PLACE,"Rushes"+d,edit(q,now,d,true),a.blockPosition());}));
        replies.add(Talk.reply(done?"I'll leave until tomorrow.":"I'll leave it for now.",Talk::close));Talk.ask(p,replies);
    }
    static void capture(ServerPlayer p,CompoundTag own,String subject,Vec3 at) {
        // 0.4.404: every second camera on the lead's take holds its own shots.
        if(p==leadNow)for(var q:crewNow)captureOne(q,CREW_OWN.get(q.getUUID()),subject,at);
        captureOne(p,own,subject,at);
    }
    private static void captureOne(ServerPlayer p,CompoundTag own,String subject,Vec3 at) {
        if(!recording(p)||!framed(p,lensEye(p,own),lensLook(p,own),at))return;
        var log=own.getCompound("FilmLog"+day(own));String k="Frames_"+subject;log.putInt(k,Math.min(72000,log.getInt(k)+5));own.put("FilmLog"+day(own),log);
    }
    private static LiteraryActor prop(ServerPlayer p,BlockPos b,String key,int role,BlockPos relative){
        var at=b.offset(relative);if(!Chunks.column(p.serverLevel(),at)||!p.serverLevel().areEntitiesLoaded(ChunkPos.asLong(at.getX()>>4,at.getZ()>>4)))return null;
        var a=LiteraryVignettes.actor(p,PLACE,key,role,relative,true);if(a!=null){a.setNoGravity(true);a.setCustomNameVisible(false);}return a;
    }
    /** The box's doorway faces the bedroom door, where the camera comes in (GhostsPropRenderer turns the house to face it). */
    private static final double[][] BOX_ROUTE={{7.5,5,-20.9},{7.5,5,-22.55}};
    /**
     * 0.4.172 (owner: "improve Marjorie's crawl into and destruction of the cardboard box"): she stands and looks the box
     * over, gets down, crawls to its doorway and in, her feet still out of it, and thrashes until its walls bulge; then it
     * splits, she rises up through it with her arms raised while the walls fall open and the roof comes off, and sinks back
     * down on all fours among the flattened card, turned to the camera. Merry reaches for her house, then shrinks back.
     */
    private static void box(ServerPlayer p,BlockPos b,LiteraryActor[] cast,LiteraryActor playhouse,CompoundTag own,int previous,int t){
        var marjorie=cast[0];var merry=cast[1];var house=playhouse.position();
        face(merry,marjorie.getEyePosition());pose(merry,t>=780&&t<830?HELP:t>=830?FLINCH:STAND);
        if(t<640){pose(marjorie,STAND);GhostsMotion.stop(marjorie);face(marjorie,house.add(0,.5,0));}
        else if(t<800){
            pose(marjorie,CRAWL);int step=own.getInt("BoxStep04172");
            if(step<BOX_ROUTE.length){var at=BOX_ROUTE[step];toward(marjorie,b,at[0],at[1],at[2],step==0?.2:.17);if(marjorie.position().distanceToSqr(Vec3.atLowerCornerOf(b).add(at[0],at[1],at[2]))<.01)own.putInt("BoxStep04172",step+1);}
            else{
                // Inside, she thrashes: her feet slide in and out of the doorway and the card scrapes.
                toward(marjorie,b,7.5,5,(t/10)%2==0?-22.66:-22.42,.12);
                if(t%20==0)cue(p,LiteraryRegistry.GHOST_SCRAPE,house);
            }
        }else{pose(marjorie,t<850?WALL:CRAWL);GhostsMotion.stop(marjorie);face(marjorie,p.getEyePosition());}
        boolean inside=own.getInt("BoxStep04172")>=BOX_ROUTE.length;
        pose(playhouse,t>=800?2:inside&&t>=700?1:0);
        if(previous<800&&t>=800){
            cue(p,LiteraryRegistry.GHOST_CARD,house);var level=p.serverLevel();
            particles(p,new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.64F,.52F,.35F),1.4F),house.x,house.y+.6,house.z,40,.45,.35,.45,.02);
            particles(p,new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM,new ItemStack(Items.PAPER)),house.x,house.y+.7,house.z,14,.3,.3,.3,.12);
        }
        if(previous<815&&t>=815)cue(p,LiteraryRegistry.GHOST_CARD,house.add(.3,.3,0));
        capture(p,own,"Playhouse",house.add(0,t>=800?.1:.5,0));
    }
    /**
     * 0.4.325 (owner: "the story reads that merry runs to the basement right? Maybe have her interact with the basement effigy"): once
     * the others are still, Merry gets up off her chair onto the floor behind it, goes out of the dining room and down the basement
     * stair to the cross, then back up and out through the ordinary native front door. In the novel she goes down with two flashlights
     * to see whether anything her sister told her was true, finds only the stored cross by the shelves with a rag over its head, and
     * sits on the floor to wait for the growing things.
     */
    private static final double[][] MERRY_EXIT={{4.5,0,-16.5},{.5,0,-16.5},{.5,0,-13.5},{.5,0,-12.5},{2.5,0,-12.5},{8.5,0,-12.5},{8.5,0,-13.5},
            {8.5,-1,-14.5},{8.5,-2,-15.5},{8.5,-3,-16.5},{8.5,-4,-17.5},{8.5,-4,-18.5},{6.5,-4,-21.2},{5.5,-4,-22.2},
            {6.5,-4,-21.2},{8.5,-4,-18.5},{8.5,-4,-17.5},{8.5,-3,-16.5},{8.5,-2,-15.5},{8.5,-1,-14.5},{8.5,0,-13.5},{8.5,0,-12.5},{2.5,0,-12.5},
            {.5,0,-12.5},{.5,0,-11.5},{.5,0,-10.5},{1.5,0,-8.5},{1.5,0,-2.5}};
    /** The step reached on arriving at the cross, and the step whose walk passes through the family's door to the hall. */
    static final int MERRY_AT_CROSS=14,MERRY_THROUGH_DOOR=22;
    /** Steps at which she is downstairs in the basement (the foot of the stair to the cross and back). */
    static boolean merryDownstairs(int step){return step>=11&&step<=17;}
    /** 0.4.325: the empty jar is on the basement floor in front of the cross, for this reader. */
    /** How long she sits on the basement floor before she gets up and goes. */
    static final int MERRY_FLOOR_TICKS=240;
    private static ItemStack emptyJar(){var jar=new ItemStack(Items.GLASS_BOTTLE);jar.set(DataComponents.CUSTOM_NAME,Component.literal("Empty jar"));return jar;}
    /** At the cross: down on her heels to set the jar on the floor, then sitting there, then up again (stages 0 to 4). */
    private static void merryAtCross(ServerPlayer p,BlockPos b,LiteraryActor merry,CompoundTag own,int stage){
        merry.setYRot(180);merry.setYBodyRot(180);
        switch(stage){
            case 0->{pose(merry,CROUCH);merry.setYHeadRot(180);own.putInt("MerryWait0325",15);}
            case 1->{merry.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);own.putBoolean(MERRY_JAR,true);
                cue(p,net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(net.minecraft.sounds.SoundEvents.GLASS_PLACE),Vec3.atCenterOf(b.offset(GhostsLore.JAR_AT)));own.putInt("MerryWait0325",15);}
            case 2->{pose(merry,FLOOR);own.putInt("MerryWait0325",MERRY_FLOOR_TICKS);}
            default->{pose(merry,STAND);own.putInt("MerryWait0325",25);}
        }
        own.putInt("MerryBasement0325",stage+1);
    }
    /**
     * 0.4.325 (owner: "Merry will need dialogue if the player tries to interact with her in the basement"): what she says down there,
     * before she has set the jar down and after. Each list stops on its last line. Original adaptation writing, not quotations.
     */
    static final String[] MERRY_BASEMENT_BEFORE={
            "She said it was all down here. Sheets hanging up, and pictures, and a table made out of the old bench.",
            "There's only the cross. Somebody put a rag over his face.",
            "I was supposed to take the jar to the police. I don't know where the police are."};
    static final String[] MERRY_BASEMENT_AFTER={
            "I put it back where she said it was. It's empty now.",
            "How long does it take to wear off? She said it would wear off.",
            "She said things grow up out of the floor down here. I'm going to wait and see.",
            "I'm going to wait a little longer."};
    private static void finalDinner(ServerPlayer p,BlockPos b,LiteraryActor[] cast,CompoundTag own,int t){
        if(t<630){
            String words=t<390?"NO":"WHY?";var held=cast[1].getMainHandItem();
            if(!held.is(Items.PAPER)||!held.getHoverName().getString().equals(words)){var card=new ItemStack(Items.PAPER);card.set(DataComponents.CUSTOM_NAME,Component.literal(words));cast[1].setItemSlot(EquipmentSlot.MAINHAND,card);}cast[1].silent();
        }else if(cast[1].getMainHandItem().is(Items.PAPER))cast[1].setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        for(int i:new int[]{0,2,3}){
            int choke=630+i*15,still=780+i*15;
            pose(cast[i],t<choke?EATING:t<still?CHOKING:DEAD);
            if(t>=choke&&t<still)capture(p,own,"FamilyConvulsions",cast[i].getEyePosition());
            if(t>=choke)capture(p,own,"MouthLeak",cast[i].getEyePosition());
        }
        if(t>=300&&t<645)capture(p,own,"DinnerMouth",cast[0].getEyePosition());
        if(t>=860&&!own.getBoolean("MerryLeft0488")){
            int step=own.getInt("MerryExitStep0488"),stage=own.getInt("MerryBasement0325"),wait=own.getInt("MerryWait0325");
            if(wait>0)own.putInt("MerryWait0325",wait-5);
            else if(step==0&&seatedPose(cast[1].role(),cast[1].phase())){
                // Off her chair onto the floor behind it, the empty jar in her hand.
                cast[1].setItemSlot(EquipmentSlot.MAINHAND,emptyJar());riseTo(cast[1],b,3.5,-19.5,STAND);own.putInt("MerryWait0325",GhostsMotion.RISE_TICKS+2);
            }
            else if(step==MERRY_AT_CROSS&&stage<4)merryAtCross(p,b,cast[1],own,stage);
            else if(step<MERRY_EXIT.length){var at=MERRY_EXIT[step];pose(cast[1],STAND);cast[1].setOnGround(true);
                if(step<MERRY_AT_CROSS&&!cast[1].getMainHandItem().is(Items.GLASS_BOTTLE))cast[1].setItemSlot(EquipmentSlot.MAINHAND,emptyJar());
                // Only open this authored door; never replace an edited block or a native block entity.
                var door=b.offset(0,0,-12);var state=p.serverLevel().getBlockState(door);
                if(step>=MERRY_THROUGH_DOOR&&state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock&&!state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN))((net.minecraft.world.level.block.DoorBlock)state.getBlock()).setOpen(cast[1],p.serverLevel(),state,door,true);
                toward(cast[1],b,at[0],at[1],at[2],.42);
                if(step==MERRY_EXIT.length-1)capture(p,own,"MerryDeparture",cast[1].getEyePosition());
                if(cast[1].position().distanceToSqr(new Vec3(b.getX()+at[0],b.getY()+at[1],b.getZ()+at[2]))<.18){own.putInt("MerryExitStep0488",step+1);if(step+1==MERRY_EXIT.length)own.putBoolean("MerryLeft0488",true);}
            }
            if(step==MERRY_AT_CROSS&&cast[1].phase()==FLOOR)capture(p,own,"MerryAtCross",cast[1].getEyePosition());
        }
        // 0.4.242 (owner: "if they see it through to the end - merry running out the door, the lights in the house should cut off. the
        // family remains."): once she is through the front door she is gone, and the house goes dark around the three at the table.
        if(own.getBoolean("MerryLeft0488")){offstage(cast[1]);own.putBoolean(MERRY_JAR,true);GhostsLights.out(p,b,own);if(p==leadNow)for(var q:crewNow)GhostsLights.out(q,b,CREW_OWN.get(q.getUUID()));}
        capture(p,own,"FinalMeal",cast[0].getEyePosition());capture(p,own,"MerryPlate",Vec3.atLowerCornerOf(b).add(1.5,1.06,-19.5));
    }
    public static final String AFTERMATH="The house is dark. The three of them are still at the table, and Merry's chair is empty. The crew's things are gone.";
    public static void reader(ServerPlayer p,BlockPos b,CompoundTag own) {
        // 0.4.350: a reader who was at the Barretts' that Saturday, years before: the drawing on the fridge and Merry's look, theirs alone.
        if(built(LabyrinthData.get(p.server),b))GrowingThings.ghosts(p,b,own);
        if(!own.getBoolean("Filming0485")||!built(LabyrinthData.get(p.server),b))return;
        GhostsLore.reader(p,b,own);
        if(!own.contains("AcceptedScene131")&&own.getBoolean("Rolling"))own.putInt("AcceptedScene131",objective(own));
        if(own.getBoolean("Completed")){
            // Fit only saved originals; a concluded take must never create or restage a missing actor.
            var saved=new LiteraryActor[6];var world=LiteraryVignettes.shared(LabyrinthData.get(p.server),PLACE);
            for(int i=0;i<6;i++){String key=LiteraryVignettes.actorId(p,PLACE,"Film"+PEOPLE[i],true);if(world.hasUUID(key)&&p.serverLevel().getEntity(world.getUUID(key)) instanceof LiteraryActor a)saved[i]=a;}
            fitSavedSeats(b,saved);
            // 0.4.248, aftermath (docs/AFTERMATH_0_4_244.md): the house as the last day left it, for this reader alone. The lights out,
            // the three still at the table, Merry gone, the crew gone; nobody asks anything.
            GhostsLights.out(p,b,own);if(saved[1]!=null)offstage(saved[1]);for(int i=4;i<6;i++)if(saved[i]!=null)offstage(saved[i]);
            if(Aftermath.count(own))p.displayClientMessage(Component.literal(AFTERMATH).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),true);
            display(p,own,b);
            return;
        }
        // 0.4.404: a second camera follows the lead's take and sees the lead's cast; theirs stays out of sight (GhostsCrew).
        var lead=GhostsCrew.lead(p);
        if(lead!=null){GhostsCrew.follow(p,own,LiteraryVignettes.personal(LabyrinthData.get(p.server),lead.getUUID(),PLACE));display(p,own,b);return;}
        var crew=GhostsCrew.crew(p);var data=LabyrinthData.get(p.server);
        crewNow=crew;leadNow=p;CREW_OWN.clear();for(var q:crew)CREW_OWN.put(q.getUUID(),LiteraryVignettes.personal(data,q.getUUID(),PLACE));
        try{production(p,b,own);}
        finally{for(var q:crew)LiteraryVignettes.save(data,q.getUUID(),PLACE,CREW_OWN.get(q.getUUID()));crewNow=List.of();leadNow=null;CREW_OWN.clear();}
    }
    /** The lead's take: their cast, their clock, every beat of the day. */
    private static void production(ServerPlayer p,BlockPos b,CompoundTag own) {
        var cast=new LiteraryActor[6];for(int i=0;i<6;i++){cast[i]=person(p,b,i);if(cast[i]==null)return;}
        if(own.getBoolean("CastPlaced"))fitSavedSeats(b,cast);
        var playhouse=prop(p,b,"FilmPlayhouse",LiteraryActor.GHOST_PLAYHOUSE,new BlockPos(7,5,-23));
        var drawer=prop(p,b,"FilmDrawer",LiteraryActor.GHOST_DRAWER,GhostsSetRooms.EXORCISM_DESK);
        if(playhouse==null||drawer==null)return;
        int d=day(own);if(!own.getBoolean("CastPlaced")){stage(b,cast,d);pose(playhouse,0);pose(drawer,0);own.putBoolean("CastPlaced",true);
            // A day four begun at the upstairs pickup (jumpToDay) starts with both sisters where the stair walk leaves them.
            if(d==4&&own.getBoolean("BedroomPickup")&&pickupReady(own)){for(int i=0;i<2;i++){var end=pickupEnd(b,i);place(cast[i],b,end.x-b.getX(),end.y-b.getY(),end.z-b.getZ(),180,STAND);}}}
        if(d==4&&own.getBoolean("BedroomPickup")&&(own.getInt("PickupStep0")<PICKUP_ROUTE.length||own.getInt("PickupStep1")<PICKUP_ROUTE.length)){pickup(b,cast,own);return;}
        if(own.getBoolean("DayDone")) { if(d==7){if(own.getInt("CrewExit0490_4")>=CREW_EXIT.length)offstage(cast[4]);if(own.getInt("CrewExit0490_5")>=CREW_EXIT.length)offstage(cast[5]);finalDinner(p,b,cast,own,Math.max(own.getInt("ShotClock"),820));}display(p,own,b); return; }
        var here=d==4&&own.getBoolean("BedroomPickup")?Vec3.atBottomCenterOf(b.offset(GhostsSetRooms.MERRY_ROOM)):focus(b,d);
        // 0.4.242 (owner: "don't require the player to witness the death of the family to have it concluded"): once the last day's take
        // has begun it plays out whether or not the camera is in the room or rolling.
        boolean unattended=d==DAYS&&objectiveAccepted(own);
        if(!p.isAlive()||p.isSpectator()||!unattended&&(!own.getBoolean("Rolling")||!inRoom(p,b,d,own.getBoolean("BedroomPickup"))&&!GhostsJump.room(p,b,own))){for(var actor:cast)GhostsMotion.stop(actor);
            // 0.4.247: between takes on the earlier days, the family and Barry go about small errands of their own (GhostsErrands).
            if(p.isAlive()&&!p.isSpectator()){GhostsErrands.between(p,b,cast,own,d);johnOutside(p,cast[2],own,d);}
            waiting(p,own,cast);display(p,own,b);return;}
        // 0.4.247: the take is called with someone still out on an errand: they come back to their place first, and the take waits.
        if(GhostsErrands.busy(own)){GhostsErrands.home(p,b,cast,own,d);display(p,own,b);return;}
        // The evaluation takes place upstairs too; the utility conversation moves to the bedroom later in its day.
        if(d==6&&riteSetup(p,b,cast,own))return;
        boolean crewGone=d!=7||crewExit(b,cast,own);int previous=own.getInt("ShotClock");if(d==7&&previous>=615&&!crewGone){display(p,own,b);return;}int t=previous+5;
        if(d==6&&previous>=600&&!own.getBoolean("JumpFrozen0488")){
            familyAfterMarjorie(p,b,cast,own);boolean ready=GhostsJump.prepare(p,b,cast[0],own);
            if(previous>=715&&(!ready||!GhostsJump.begin(cast[0])))t=715;
        }
        own.putInt("ShotClock",t);
        for(var line:LINES.get(d-1))if(line.tick()>previous&&line.tick()<=t&&p.distanceToSqr(cast[line.speaker()])<24*24){String words=PEOPLE[line.speaker()]+": "+line.text();heard(p,own,line.written()?PEOPLE[line.speaker()]+" (card)":PEOPLE[line.speaker()],line.text());if(line.speaker()==0&&d==2){own.putString("GhostVoice",words);own.putInt("GhostVoiceId",d*10000+line.tick());own.putLong("GhostVoiceUntil",p.level().getGameTime()+140);}else{say(p,line.written()?PEOPLE[line.speaker()]+" holds up a card: "+line.text():words);if(line.written())cast[line.speaker()].silent();else cast[line.speaker()].speaks(line.text());}if(d==2&&line.speaker()==0)cue(p,line.tick()<1100?LiteraryRegistry.GHOST_LOW:LiteraryRegistry.GHOST_THIN,cast[0].getEyePosition());}
        if(d==2) {
            // 0.4.242 (owner: "Parents asking to pray – holding hands, mary hesitant, Marjorie slipping from her seat and ducking
            // beneath the table"): John and Sarah leave their chairs to stand by the girls and hold out a hand each. Merry holds back,
            // watching her sister, then gives Sarah hers. Marjorie never takes John's: she slides off her chair and goes under the
            // table, and John steps back from her.
            boolean grace=t>=480&&t<650;
            for(int i=1;i<4;i++)if(!grace||i==1&&t<GRACE_MERRY||i==2&&t>=520)face(cast[i],cast[0].getEyePosition());
            if(grace){
                riseTo(cast[3],b,2.4,-18.65,PRAY);toward(cast[3],b,2.4,0,-18.65,.15);settle(cast[3],b,2.4,-18.65,90);
                pose(cast[1],t<GRACE_MERRY?WARY:PRAY);
                if(t<520){riseTo(cast[2],b,-.4,-18.65,PRAY);toward(cast[2],b,-.4,0,-18.65,.15);settle(cast[2],b,-.4,-18.65,-90);}
                else{pose(cast[2],STAND);toward(cast[2],b,-.4,0,-18.12,.1);}
            }
            if(previous<520&&t>=520)cue(p,LiteraryRegistry.GHOST_SCRAPE,cast[0].position());
            if(t>=250&&t<520){pose(cast[0],VOMIT);if(t%20==0)particles(p,net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR,b.getX()+.5,b.getY()+1.03,b.getZ()-19.5,2,.06,.02,.06,0);}
            if(t>=520&&t<950){
                if(previous<520)own.putInt("CrawlChair04112",0);
                // Leave the seat at its side, lower to the floor, then go under.
                // A diagonal from the nearer chair can natively step onto the top.
                int leg=own.getInt("CrawlChair04112");double[][] route={{-.4,seatedHeight(cast[0].getScale()),-18.6},{-.4,0,-18.6},{.6,0,-18.6},{.6,0,-19.5}};var goal=route[Math.min(3,leg)];
                // She slips off the chair still seated, then ducks under the table on all fours.
                pose(cast[0],leg<2?SLIP:CRAWL);toward(cast[0],b,goal[0],goal[1],goal[2],leg<2?.12:.24);
                if(leg<4&&cast[0].position().distanceToSqr(Vec3.atLowerCornerOf(b).add(goal[0],goal[1],goal[2]))<.008)own.putInt("CrawlChair04112",leg+1);
                if(leg>=4){var delta=cast[2].position().subtract(cast[0].position());float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));cast[0].setYRot(net.minecraft.util.Mth.approachDegrees(cast[0].getYRot(),yaw,22));cast[0].setYBodyRot(cast[0].getYRot());face(cast[0],cast[2].getEyePosition());}
            }
            // 0.4.324: back to their chairs on foot, from where each stood for grace, and down onto them.
            if(t>=650&&t<880){pose(cast[1],SIT);sitBack(cast[2],b,-.4,-18.12,-.4,-17.5,-90);sitBack(cast[3],b,2.4,-18.12,2.4,-17.5,90);}
            if(t>=880)pose(cast[2],HAND);
            if(t>=950){pose(cast[0],CRAWL);toward(cast[0],b,-.4,0,-24.5,.24);}
            if(t>=100&&t<500)capture(p,own,"HatExchange",cast[0].getEyePosition());
            if(t>=520&&t<1000){capture(p,own,"UnderTable",cast[0].getEyePosition());capture(p,own,"TableFittings",Vec3.atLowerCornerOf(b).add(.5,.69,-19.435));}
            if(t>=880)capture(p,own,"InjuredHand",cast[2].position().add(0,.9,0));
        }
        if(d==3) {
            for(int i=1;i<4;i++)face(cast[i],cast[0].getEyePosition());
            if(t>=430){if(previous<430)GhostsMotion.stop(cast[2]);pose(cast[2],STAND);}
            if(t<430){pose(cast[0],WALL);toward(cast[0],b,-9.7,7,-24,.16);if(t>=100)wallHelp(b,cast[2],own);capture(p,own,"Handholds",Vec3.atLowerCornerOf(b).add(-10,7.4,-24));}
            else if(cast[0].getY()>b.getY()+5.02){pose(cast[0],FALL);GhostsMotion.fall(cast[0],b.getY()+5);if(t>=490){GhostsMotion.stop(cast[0]);cast[0].moveTo(cast[0].getX(),b.getY()+5,cast[0].getZ());}}
            else{if(!own.contains("WallImpact0490")){GhostsMotion.stop(cast[0]);own.putInt("WallImpact0490",t);own.putLong("GhostShakeUntil",p.level().getGameTime()+12);cue(p,net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(net.minecraft.sounds.SoundEvents.PLAYER_BIG_FALL),cast[0].position());}pose(cast[0],t-own.getInt("WallImpact0490")<35?IMPACT:STAND);if(t-own.getInt("WallImpact0490")>=35)toward(cast[0],b,-4,5,-19,.24);if(t<750)capture(p,own,"Threat",cast[0].getEyePosition());}
        }
        if(d==4){
            if(t<570){capture(p,own,"PrivateConfession",cast[0].getEyePosition());if(!recording(p))own.putBoolean("RespectedPrivacy",true);}
            if(t>=570&&!own.getBoolean("BedroomPickup")){
                // Both sisters climb the real stair on their next pickup; the player follows them.
                own.putBoolean("BedroomPickup",true);own.putBoolean("Rolling",false);
                say(p,"Barry: We're ready upstairs. Can you come up?");
            }
            if(t>=575)box(p,b,cast,playhouse,own,previous,t);
        }
        if(d==5){capture(p,own,"Evaluation",cast[0].getEyePosition());capture(p,own,"MotherObjection",cast[3].getEyePosition());}
        if(d==6){
            if(t<600)pose(cast[0],BED);
            if(t>=550&&t<600&&t%25==0)cue(p,net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(net.minecraft.sounds.SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR),Vec3.atLowerCornerOf(b).add(-6.5,5.3,-23));
            if(t>=510){pose(drawer,t>=660?2:((t-510)/20)%2==0?1:0);if(t<820)capture(p,own,"DrawerMechanism",drawer.position().add(GhostsSetRooms.EXORCISM_FACING.getStepX()*.7,.6,GhostsSetRooms.EXORCISM_FACING.getStepZ()*.7));}
            if(t>=720&&t<780){
                if(!own.getBoolean("JumpFrozen0488")){var eye=p.getEyePosition();pose(cast[0],LEAP);own.putBoolean("JumpFrozen0488",true);own.putDouble("GhostEyeX",eye.x);own.putDouble("GhostEyeY",eye.y);own.putDouble("GhostEyeZ",eye.z);var aim=cast[0].getEyePosition().subtract(eye);own.putFloat("GhostYaw",(float)(Math.toDegrees(Math.atan2(aim.z,aim.x))-90));own.putFloat("GhostPitch",(float)-Math.toDegrees(Math.atan2(aim.y,Math.sqrt(aim.x*aim.x+aim.z*aim.z))));own.putFloat("JumpBodyYaw",cast[0].getYRot());}
                pose(cast[0],LEAP);cast[0].setDeltaMovement(Vec3.ZERO);cast[0].setNoGravity(true);var toCamera=new Vec3(own.getDouble("GhostEyeX"),own.getDouble("GhostEyeY"),own.getDouble("GhostEyeZ")).subtract(cast[0].getEyePosition());float head=(float)(Math.toDegrees(Math.atan2(toCamera.z,toCamera.x))-90);
                if(!cast[0].getPersistentData().contains("GhostJumpHead0495"))GhostsJump.freezeHead(cast[0],head);
                own.putInt("GhostFreezeTarget",cast[0].getId());own.putDouble("GhostActorX",cast[0].getX());own.putDouble("GhostActorY",cast[0].getY());own.putDouble("GhostActorZ",cast[0].getZ());capture(p,own,"FrozenLeap",cast[0].getEyePosition());
            }
            if(t>=780)own.putBoolean("JumpEject0488",true);
        }
        if(d==7)finalDinner(p,b,cast,own,t);
        for(int i=0;i<4;i++){
            if(d==DAYS&&i==1&&!seatedPose(cast[i].role(),cast[i].phase()))continue;
            capture(p,own,PEOPLE[i],cast[i].getEyePosition());
        }
        for(var q:crewNow)rolling(q,CREW_OWN.get(q.getUUID()),cast,d,previous,t);
        if(recording(p)){
            var eye=lensEye(p,own);var look=lensLook(p,own);int lead=-1;double alignment=-1;for(int i=0;i<4;i++)if(framed(p,eye,look,cast[i].getEyePosition())){double a=look.dot(cast[i].getEyePosition().subtract(eye).normalize());if(a>alignment){alignment=a;lead=i;}}
            if(lead>=0){var log=own.getCompound("FilmLog"+d);var key="LeadTicks_"+PEOPLE[lead];log.putInt(key,Math.min(72000,log.getInt(key)+5));own.put("FilmLog"+d,log);}
            for(int exposure:EXPOSURES[d-1])if(previous<exposure&&t>=exposure)requestFrame(p,own);
        }
        if(t>=LENGTH[d-1]) {
            own.putBoolean("DayDone",true);own.putBoolean("Rolling",false);own.putInt("FilmedDays",own.getInt("FilmedDays")|(1<<(d-1)));own.putInt("Beat",own.getInt("Visit"));
            say(p,d==DAYS?"The equipment is packed. Leave your account in the booth.":"Barry: I think we have it. Come and have a look.");
            // 0.4.404: a day filmed to the end is filmed for every camera on it; the last one ends the filming for them.
            for(var q:crewNow)GhostsCrew.dayEnded(CREW_OWN.get(q.getUUID()),d);
        }
        if(finished(own))LiteraryVignettes.ready(p,PLACE,own,"completed_the_filming_days_and_read_own_cut");
        display(p,own,b);
    }
    /** 0.4.404: a second camera's own lens on the lead's take: who it kept in the middle, and its frames for the monitor. */
    private static void rolling(ServerPlayer q,CompoundTag own,LiteraryActor[] cast,int d,int previous,int t){
        if(!recording(q))return;
        var eye=lensEye(q,own);var look=lensLook(q,own);int lead=-1;double alignment=-1;for(int i=0;i<4;i++)if(framed(q,eye,look,cast[i].getEyePosition())){double a=look.dot(cast[i].getEyePosition().subtract(eye).normalize());if(a>alignment){alignment=a;lead=i;}}
        if(lead>=0){var log=own.getCompound("FilmLog"+d);var key="LeadTicks_"+PEOPLE[lead];log.putInt(key,Math.min(72000,log.getInt(key)+5));own.put("FilmLog"+d,log);}
        for(int exposure:EXPOSURES[d-1])if(previous<exposure&&t>=exposure)requestFrame(q,own);
    }
    private static void cue(ServerPlayer p,net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound,Vec3 at){sound(p,sound,at.x,at.y,at.z,.6F,1);}
    public static ItemStack edit(ServerPlayer p,CompoundTag own,int d,boolean raw) { return edit(p.getGameProfile().getName(),own,d,raw); }
    public static ItemStack edit(String name,CompoundTag own,int d,boolean raw) {
        var log=own.getCompound("FilmLog"+d);var text=new StringBuilder((d==DAYS?(raw?"CAMERA LOG — HOUSE RECONSTRUCTION":"HOUSE RECONSTRUCTION — AFTER WRAP"):(raw?"CAMERA LOG":"THE POSSESSION — EDITED EPISODE"))+"\n\nDay "+d+": "+TITLES[d-1]+"\n\n");
        var seen=new ArrayList<String>();for(var key:log.getAllKeys())if(key.startsWith("Frames_")&&log.getInt(key)>=20)seen.add(key.substring(7));Collections.sort(seen);
        if(d==DAYS)text.append("The show had finished before this supper. The House has brought its camera operator back. No broadcast records this visit.\n\n");
        if(raw){text.append(seen.isEmpty()?"You didn't hold a shot long enough to use.\n\n":"Shots you held: "+GhostsConversations.shotList(seen)+".\n\n");}
        else {
            String lead="";int held=0;for(int i=0;i<4;i++)if(log.getInt("LeadTicks_"+PEOPLE[i])>held){lead=PEOPLE[i];held=log.getInt("LeadTicks_"+lead);}
            if(d==DAYS&&held>=20)text.append("The assembly follows "+lead+" at supper.\n\n");
            else if(held>=20)text.append(switch(lead){case "Marjorie"->"You kept Marjorie in the middle of the frame longest. Barry cut it as a possession story: her face, her voice.\n\n";case "John"->"You kept John in the middle of the frame longest. Barry cut it as a father trying to save his family.\n\n";case "Sarah"->"You kept Sarah in the middle of the frame longest. Barry cut it around her worry about the doctors, a family that has stopped trusting anyone.\n\n";default->"You kept Merry in the middle of the frame longest. Barry cut it from a scared kid's point of view.\n\n";});
        }
        text.append(GhostsConversations.review(own,d,raw,new HashSet<>(seen)));

        return HouseWriting.book(d==DAYS?(raw?"Last visit — camera log":"Last visit — assembly"):(raw?"Unedited camera log — day "+d:"Edited episode — day "+d),name,HouseWriting.WritingStyle.WILL,pages(text.toString()));
    }
    /** Conservative pages for the real 114-pixel lectern, retaining every word and explicit line break. */
    public static List<String> pages(String text){var result=new ArrayList<String>();for(int start=0;start<text.length();){int end=Math.min(text.length(),start+120),breaks=0;for(int i=start;i<end;i++)if(text.charAt(i)=='\n'&&++breaks>4){end=i;break;}if(end<text.length()){int word=text.lastIndexOf(' ',end-1);if(word>start+40)end=word+1;}result.add(text.substring(start,end));start=end;}return result.isEmpty()?List.of(""):result;}
    public static String account(String name,CompoundTag own) {
        var text=new StringBuilder("THE TAPE AND THE CUT\n\nI came back to the Barretts seven times. The early incidents were reconstructions. The show had finished before the last supper. The House let me stay for it.\n\nBetween takes the girls talked about their books and their things. Before the prayers Marjorie said she was cold. Someone had covered her desk with a white cloth. What reached my tape depended on where I stood and when I put the camera down.\n\nMerry had eaten her pasta without sauce long before that night. Watching the plate did not tell me what her sister had promised her. This is what I kept, visit by visit.\n\n");
        // 0.4.404: days on someone else's take, as a second camera (GhostsCrew).
        if(own.getBoolean(GhostsCrew.SECOND_CAMERA))text.append("Some of those days another camera was rolling beside mine. What follows is only what my lens held.\n\n");
        text.append(GhostsLore.account(own));
        for(int d=1;d<=DAYS;d++){var book=edit(name,own,d,true).get(DataComponents.WRITTEN_BOOK_CONTENT);for(var page:book.pages())text.append(page.raw().getString());text.append("\n\n");}
        text.append("MY ACCOUNT\n\n").append(own.getString("Confession"));return text.toString();
    }
    /**
     * 0.4.371: for a reader the House has read as coming from a house that was not safe (a settled DANGER, HomeRead), once a filming
     * day, between takes and out of sight of John: a heavy tread in the hall stops outside the door nearest them, stays, tries the handle
     * and lets it go. Theirs alone; the family's performances, the takes and every way out are as they were.
     */
    static void johnOutside(ServerPlayer p,LiteraryActor john,CompoundTag own,int day){
        if(own.getInt("JohnHall0371")==day||!HomeRead.danger(p)||HomeRead.lingering(p))return;
        if(own.getInt("BetweenDay0371")!=day){own.putInt("BetweenDay0371",day);own.putInt("BetweenT0371",0);}
        int t=own.getInt("BetweenT0371")+5;own.putInt("BetweenT0371",t);if(t<300)return;
        if(john.distanceToSqr(p)<8*8||p.hasLineOfSight(john))return;
        var hall=HomeRead.nearestDoor(p,6);if(hall==null)return;
        own.putInt("JohnHall0371",day);HomeRead.linger(p,hall[0],hall[1],hall[2],"A heavy tread in the hall. It stops outside the door.");
    }
    /** 0.4.329: John has cut his hand once day 2's supper is past the cut (or the day is done), and on every day after; the cast draws it. */
    public static boolean johnHurt(CompoundTag own){int d=day(own);return d>2||d==2&&(own.getBoolean("DayDone")||own.getInt("ShotClock")>=880);}
    private static void display(ServerPlayer p,CompoundTag own,BlockPos b) {
        if(finished(own))LiteraryVignettes.ready(p,PLACE,own,"completed_the_filming_days_and_read_own_cut");
        var model=new CompoundTag();model.putBoolean("GhostEffigy",GhostsLore.throughLens(p,b,own));model.putBoolean("GhostJar",own.getBoolean(MERRY_JAR));var frames=own.getList("FramesDay"+day(own),Tag.TAG_COMPOUND);
        if(!frames.isEmpty()){int n=(p.server.getTickCount()/60)%frames.size();model.putIntArray("Screen",frames.getCompound(n).getIntArray("Pixels"));}
        model.putUUID("Reader",p.getUUID());model.putUUID("GhostCast",GhostsCrew.castOf(p.getUUID()));model.putInt("GhostDay",day(own));model.putBoolean("JohnHurt",johnHurt(own));model.putLong("GhostBase",b.asLong());boolean frozen=day(own)==6&&own.getBoolean("JumpFrozen0488")&&!own.getBoolean("DayDone");model.putBoolean("GhostFreeze",frozen);model.putInt("GhostFreezeTarget",frozen?own.getInt("GhostFreezeTarget"):-1);for(String key:List.of("GhostEyeX","GhostEyeY","GhostEyeZ","GhostYaw","GhostPitch","GhostActorX","GhostActorY","GhostActorZ"))if(own.contains(key))model.put(key,own.get(key).copy());int voice=(int)Math.max(0,Math.min(140,own.getLong("GhostVoiceUntil")-p.level().getGameTime()));model.putInt("GhostVoiceRemaining",voice);if(voice>0){model.putString("GhostVoice",own.getString("GhostVoice"));model.putInt("GhostVoiceId",own.getInt("GhostVoiceId"));}
        model.putInt("GhostShake",(int)Math.max(0,Math.min(12,own.getLong("GhostShakeUntil")-p.level().getGameTime())));model.putBoolean("GhostPrivacyPull",privacyPull(p,own));model.putBoolean("ScreenDark",frames.isEmpty());HousePackets.send(p,new LiteraryViewPayload(-1,20,0,model));
    }
    @SubscribeEvent public static void finishJump(ServerTickEvent.Post event){for(var p:event.getServer().getPlayerList().getPlayers()){if(!LiteraryVignettes.inside(p,PLACE)||LabyrinthDoors.isBusy(p))continue;var data=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(data,p.getUUID(),PLACE);if(!own.getBoolean("JumpEject0488")||!own.getBoolean("DayDone"))continue;if(LabyrinthDoors.finishTakeAndReturn(p,PLACE)){own=LiteraryVignettes.personal(data,p.getUUID(),PLACE);own.remove("JumpEject0488");LiteraryVignettes.save(data,p.getUUID(),PLACE,own);}}}
    private static boolean finished(CompoundTag own){return day(own)==DAYS&&own.getBoolean("DayDone")&&(own.getInt("FilmedDays")==((1<<DAYS)-1)||own.getBoolean(GhostsCrew.WATCHED))&&own.contains("Confession");}
    private static void requestFrame(ServerPlayer p,CompoundTag own) {
        var frames=own.getList("FramesDay"+day(own),Tag.TAG_COMPOUND);if(frames.size()>=4||own.hasUUID("FrameNonce")&&p.level().getGameTime()-own.getLong("FrameTick")<60)return;
        UUID nonce=UUID.randomUUID();own.putUUID("FrameNonce",nonce);own.putLong("FrameTick",p.level().getGameTime());own.putInt("FrameDay",day(own));own.putDouble("FrameX",p.getX());own.putDouble("FrameY",p.getY());own.putDouble("FrameZ",p.getZ());own.putFloat("FrameYaw",p.getYRot());own.putFloat("FramePitch",p.getXRot());HousePackets.send(p,new CamcorderExposurePayload(nonce));
    }
    public static boolean receiveFrame(ServerPlayer p,UUID nonce,int[] pixels) {
        if(pixels.length!=384||!recording(p))return false;var data=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(data,p.getUUID(),PLACE);
        if(!own.hasUUID("FrameNonce")||!own.getUUID("FrameNonce").equals(nonce)||p.level().getGameTime()-own.getLong("FrameTick")>60||day(own)!=own.getInt("FrameDay"))return false;
        if(p.position().distanceToSqr(new Vec3(own.getDouble("FrameX"),own.getDouble("FrameY"),own.getDouble("FrameZ")))>.25||Math.abs(net.minecraft.util.Mth.wrapDegrees(p.getYRot()-own.getFloat("FrameYaw")))>8||Math.abs(p.getXRot()-own.getFloat("FramePitch"))>8)return false;
        var frames=own.getList("FramesDay"+day(own),Tag.TAG_COMPOUND);if(frames.size()>=4)return false;var frame=new CompoundTag();var bounded=pixels.clone();for(int i=0;i<bounded.length;i++)bounded[i]&=0xffffff;frame.putIntArray("Pixels",bounded);frames.add(frame);own.put("FramesDay"+day(own),frames);own.remove("FrameNonce");LiteraryVignettes.save(data,p.getUUID(),PLACE,own);return true;
    }
}
