package io.github.knaitoe.theoldesthouse.labyrinth;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
/** Role is appearance; ownership and scene attribution remain server facts. */
public final class LiteraryActor extends PathfinderMob implements Voiced {
    public static final int MOTHER=0,DANCER=1,RED_FIGURE=2,COFFIN_WOMAN=3,LADY=4,SILHOUETTE=5,BROTHER=6,FATHER=7,VISITOR=8,KILLER=9,FAMILY_FATHER=10,FAMILY_MOTHER=11,FAMILY_CHILD=12,OLD_MAN=13,STRANGER=14,CAMERA=15;
    public static final int GHOST_MARJORIE=16,GHOST_MERRY=17,GHOST_JOHN=18,GHOST_SARAH=19,GHOST_PRODUCER=20,GHOST_PRIEST=21,GHOST_PLAYHOUSE=22,GHOST_DRAWER=23;
    public static final int LAKE_TESS=24,LAKE_WAX=25;
    public static final int BORRASCA_KYLE=26,BORRASCA_KIMBER=27,BORRASCA_SHERIFF=28,BORRASCA_PRESCOTT=29;
    /** Mr. Harrigan (0.4.105): phase 0 alive in his chair, 1 dead in it, 2 laid in his casket; and his three mourners, phases 0 to 2. */
    public static final int HARRIGAN=30,HARRIGAN_MOURNER=31;
    public static final int UNCANNY_PROPPED=32,UNCANNY_WAITRESS=33,UNCANNY_FALSE_WAITRESS=34,UNCANNY_GIANT=35,UNCANNY_MARIONETTE=36,UNCANNY_PEELER=37,UNCANNY_VISITOR=38;
    public static final int READ_MAN=39,READ_WOMAN=40;
    /** 0.4.152: the young man in Tess's place at the lake house, for a reader the House reads as drawn to men. */
    public static final int LAKE_THEO=41;
    /** 0.4.173: the two kids under bedsheets outside the third-floor girls' bathroom; phase 0 waiting, 1 giggling, 2 silent. */
    public static final int DARE_KID_A=42,DARE_KID_B=43;
    /** The split-feed bedroom's parents (0.4.201): asleep in their beds, or dead in them; drawn in the reader's own body. */
    public static final int UNCANNY_PARENT=44;
    /** 0.4.202, the Whistlers in the Pines: the thing in the woods (phase is its tier, 0 to 3); and the figures in the eight towers round tower four, drawn in the reader's own body (phase 1 crouching; gesture 1 binoculars up). */
    public static final int WHISTLER=45,LOOKOUT_DOUBLE=46;
    /** 0.4.274, Second Person: the resident, drawn in the reader's own House body, coat and hair; never sees the reader, never pushes or is pushed (gesture is their pose, SecondPersonRenderers). */
    public static final int SP_RESIDENT=47;
    /** 0.4.310, A Deer in the Road: the woman from the tunnel, on the county road; phase is DeerRoad's (out of the doe, standing, striding, fallen, dead at the door or on the road, out of the bench, held in the lights). Shared, drawn with the tunnel's bent body. */
    public static final int ROAD_WOMAN=48;
    /** 0.4.604: a reader's double asleep in their guest room's bed at the lodging house (LodgingDoubles), in that reader's House body. */
    public static final int LODGING_DOUBLE=49;
    /**
     * 0.4.655: one of a reader's people on the great staircase whose body is its own story's creature (StairStandIn): phase says
     * which creature and how it is dressed, and the reader's game draws that creature in its place. Used only on the stair.
     */
    public static final int STAND_IN=50;
    /** 0.4.780: the suit at the end of Tether's second line (Tether, TetherSuit), seen by its reader alone. */
    public static final int TETHER_SUIT=51;
    public static boolean roadDead(int role,int phase){return role==ROAD_WOMAN&&(phase==DeerRoad.DEAD_DOOR||phase==DeerRoad.DEAD_ROAD||phase==DeerRoad.DEAD_DOOR_OPEN||phase==DeerRoad.HIDDEN);}
    public static boolean dareKid(int role){return role==DARE_KID_A||role==DARE_KID_B;}
    /** The lake house partner, whichever of the two they are. */
    public static boolean lakePartner(int role){return role==LAKE_TESS||role==LAKE_THEO;}
    private static final EntityDataAccessor<Integer> ROLE=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT),PHASE=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GESTURE=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT);
    /** 0.4.309: ticks left of the line this person is speaking, so their mouth moves while their words are on screen. */
    private static final EntityDataAccessor<Integer> SPEECH=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> OWNER=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.OPTIONAL_UUID);
    /** 0.4.228: how far the actor has faded, 0 (solid) to 100 (gone); the tenant in Vacant Possession thins as the flat empties. */
    private static final EntityDataAccessor<Integer> FADE=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT);
    /** 0.4.429: who is saying the line up now, for its caption (empty when the scene gives no name). */
    private static final EntityDataAccessor<String> SPEAKER=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.STRING);
    /**
     * 0.4.439: how much of the body something has torn away, in thousandths of a block measured from the feet; 0 is whole. Borrasca's
     * machine takes Dana in feet first and the renderer cuts her body there, a slice at a time (BorrascaFeeding, BorrascaNativeArt).
     */
    private static final EntityDataAccessor<Integer> TORN=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT);
    /** 0.4.535: marks a scene puts on one of its people that their look follows, a bit each (the Pell house: June's wrapped hand). */
    private static final EntityDataAccessor<Integer> MARKS=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.INT);
    /** 0.4.567: who has hold of this person, so both their hands can be drawn (the Pell house: a reader's hold on Callum's wrist). */
    private static final EntityDataAccessor<Optional<UUID>> HOLDER=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.OPTIONAL_UUID);
    /**
     * 0.4.596: 1 for one of the stair's people (StairCompany), 2 for one as a reader meets it on the way down: never lit, drawn as a
     * dim figure (client.StairShapes). It is sent, so the reader's own game also knows the body is not to be bumped into.
     */
    private static final EntityDataAccessor<Byte> STAIR=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.BYTE);
    // A compact pattern of stresses, sent once per utterance. No conversation text is added to tracking.
    private static final EntityDataAccessor<Long> RHYTHM=SynchedEntityData.defineId(LiteraryActor.class,EntityDataSerializers.LONG);
    private String scene="";private boolean small;
    private final CarcassHunt carcassHunt=new CarcassHunt();
    private final KillerNavigation elkNavigation=new KillerNavigation();
    public LiteraryActor(EntityType<? extends LiteraryActor> type,Level l){super(type,l);setPersistenceRequired();setNoAi(true);setCanPickUpLoot(false);}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.SCALE,1);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ROLE,0);b.define(PHASE,0);b.define(GESTURE,0);b.define(SPEECH,0);b.define(OWNER,Optional.empty());b.define(FADE,0);b.define(SPEAKER,"");b.define(TORN,0);b.define(MARKS,0);b.define(HOLDER,Optional.empty());b.define(STAIR,(byte)0);b.define(RHYTHM,0L);}
    public int speaking(){return entityData.get(SPEECH);}
    public long rhythm(){return entityData.get(RHYTHM);}
    public void silent(){entityData.set(SPEECH,0);}
    public void speaks(String line){speaks(line,SpeechRhythm.MAX);}
    /** Limit the performance to this person's turn, independently of how long the caption stays up. */
    public void speaks(String line,int turn){
        perform(SpeechRhythm.cue(line,turn));
    }
    void perform(long rhythm){
        entityData.set(RHYTHM,rhythm);
        entityData.set(SPEECH,SpeechRhythm.duration(rhythm));
    }
    public int torn(){return entityData.get(TORN);}public void torn(int value){entityData.set(TORN,Math.max(0,Math.min(4000,value)));}
    public int marks(){return entityData.get(MARKS);}public void marks(int value){entityData.set(MARKS,value);}
    public Optional<UUID> holder(){return entityData.get(HOLDER);}public void holder(@javax.annotation.Nullable UUID who){entityData.set(HOLDER,Optional.ofNullable(who));}
    public int fade(){return entityData.get(FADE);}public void fade(int value){entityData.set(FADE,Math.max(0,Math.min(100,value)));}
    public boolean shape(){return entityData.get(STAIR)==2;}public void shape(boolean value){if(company())entityData.set(STAIR,(byte)(value?2:1));}
    /**
     * 0.4.262: up to 15. It was held to 5, so Borrasca's led and reaching gestures (6 and 7, since 0.4.235) and the men's hands on her
     * arm (8 and 9) all arrived as 5, a stoop that also stopped the walking legs. 0.4.282: up to 31. 0.4.570: up to 63, for the Pell
     * house's errands (PellPeople.STIR to WRING, 29 to 34), which at 31 would all have arrived as one.
     */
    public int gesture(){return entityData.get(GESTURE);}public void gesture(int value){entityData.set(GESTURE,Math.max(0,Math.min(63,value)));}
    /**
     * 0.4.447 (owner, of the two in the bar's next booth lying over their table: "Lol was this intentional, in last orders?"). The
     * scenes that pose their own cast number their gestures from one, so a bare number means something different in each of them. The
     * bar's lean and the Kept's reach are both five, which is also Costume Night's crawl, and both were drawn on all fours and stood
     * as low; the bar's whistle is four, which is also the plain reach. A body whose scene keeps its own gestures takes neither of the
     * shared poses. A scene that gives its cast a gesture table of its own belongs in this list.
     * 0.4.783: the old woman in the knock hall (HouseReadHall.woman), whose lean is her own.
     * The waxworks' figures (the owner: "the modeler and his partner in waxwork are dropped into the witch pose. Why?": their WORKING
     * pose is five, the crawl).
     */
    public boolean ownGestures(){int phase=phase();return role()==STRANGER&&(Waxworks.cast(phase)||OffSeason.cast(phase)||HeDidIt.cast(phase)||GoodNightPeople.cast(phase)||LastOrders.cast(phase)||Kept.cast(phase)||Pinehook.cast(phase)||Truant.phase(phase)||Drawing.cast(phase)||Corner.cast(phase)||BikeNightGus.cast(phase)||BikeNightBullies.cast(phase)||CalderPeople.cast(phase)||BikeNightSpecters.cast(phase)||PellPeople.cast(phase)||LodgingPeople.cast(phase)||LongerRowan.cast(phase)||King.cast(phase)||TheListPeople.cast(phase)||LowryPeople.cast(phase))||role()==SILHOUETTE&&(HouseReadPorch.cast(phase)||HouseReadHall.woman(phase));}
    /** On all fours (Costume Night's crawl, 0.4.103), and as low as that. */
    public boolean crawling(){return gesture()==CostumeNight.CRAWL&&!ownGestures();}
    /** Both arms out in front (the plain reach). */
    public boolean reaching(){return role()==STRANGER&&gesture()==4&&!ownGestures();}
    @Override public net.minecraft.world.phys.Vec3 getVehicleAttachmentPoint(Entity vehicle){if(lakePartner(role())&&vehicle instanceof LakeHouseCanoe)return net.minecraft.world.entity.player.Player.DEFAULT_VEHICLE_ATTACHMENT;if(vehicle instanceof LakeCanoeEntity&&MovieNightCast.teen(this))return net.minecraft.world.entity.player.Player.DEFAULT_VEHICLE_ATTACHMENT;return super.getVehicleAttachmentPoint(vehicle);}
    @Override protected net.minecraft.world.phys.Vec3 getPassengerAttachmentPoint(Entity passenger,EntityDimensions dimensions,float partial){if(role()==FATHER&&passenger instanceof net.minecraft.world.entity.animal.Rabbit)return new net.minecraft.world.phys.Vec3(0,.8,.4).yRot(-getYRot()*(float)Math.PI/180);if(scene.equals(BorrascaStory.PLACE.id())&&BorrascaStory.worker(role(),phase())
            &&passenger instanceof LiteraryActor child&&child.role()==BORRASCA_KIMBER)
        return new net.minecraft.world.phys.Vec3(0,.92,.48).yRot(-getYRot()*(float)Math.PI/180);
        // 0.4.674: Otis carrying Opal down to the cellar, held at his chest (FallowStrike).
        if(role()==STRANGER&&phase()==Fallow.FIRST+Fallow.DRIVER&&passenger instanceof LiteraryActor girl&&girl.role()==STRANGER&&Fallow.child(girl.phase()))
            return new net.minecraft.world.phys.Vec3(0,.78,.42).yRot(-getYRot()*(float)Math.PI/180);
        // 0.4.545: a reader riding the house's Tilly where June leads her stands where she stands (PellTilly).
        if(pellStandIn())return passenger.getVehicleAttachmentPoint(this);
        return super.getPassengerAttachmentPoint(passenger,dimensions,partial);}
    public int role(){return entityData.get(ROLE);}public int phase(){return entityData.get(PHASE);}public Optional<UUID> owner(){return entityData.get(OWNER);}public String scene(){return scene;}
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps){
        // A late pairing can first spawn the unseen woman at the tracker's old far-end
        // position. Its absolute correction must enter the loaded client section now:
        // an entity in an unloaded section never ticks to consume an interpolation target.
        // Short, visible pursuit steps retain ordinary native interpolation.
        if(level().isClientSide&&role()==UNCANNY_GIANT&&distanceToSqr(x,y,z)>64&&level().getChunkSource().getChunk(blockPosition().getX()>>4,blockPosition().getZ()>>4,net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false)==null)moveTo(x,y,z,yaw,pitch);
        if(level().isClientSide&&UncannyStories.role(role())&&role()!=UNCANNY_WAITRESS&&role()!=UNCANNY_GIANT&&distanceToSqr(x,y,z)<16)steps=Math.max(steps,5);
        super.lerpTo(x,y,z,yaw,pitch,steps);
    }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key==ROLE||key==PHASE||key==GESTURE)refreshDimensions();}
    public void appearance(int role,int phase){boolean changed=role()!=role||phase()!=phase;entityData.set(ROLE,role);entityData.set(PHASE,phase);boolean now=role==BROTHER||role==FAMILY_CHILD||role==GHOST_MERRY||role==SILHOUETTE&&phase==4||role==BORRASCA_KIMBER&&phase!=BorrascaStory.GROWN||BorrascaStory.townChild(role,phase)||role==STRANGER&&(phase==MovieNightCast.JAMIE_PHASE||CostumeNight.child(phase)||ClosingHall.child(phase));double size=dareKid(role)?.82:role==UNCANNY_GIANT||role==ROAD_WOMAN?2.5:role==WHISTLER?1.12:role==GHOST_MARJORIE?.86:role==BORRASCA_KIMBER&&phase!=BorrascaStory.GROWN?.54:now?.58:role==STRANGER&&WinterLake.boy(phase)?.8:role==STRANGER&&phase==BikeNightSpecters.GOBLIN?.42:role==STRANGER&&BikeNightGus.cast(phase)?.54:role==STRANGER&&BikeNightBullies.cast(phase)?BikeNightBullies.size(phase):role==STRANGER&&CalderPeople.cast(phase)?CalderPeople.size(phase):role==STRANGER&&LowryPeople.cast(phase)?LowryPeople.size(phase):role==STRANGER&&PellPeople.cast(phase)?PellPeople.size(phase):role==STRANGER&&LodgingPeople.cast(phase)?LodgingPeople.size(phase):role==STRANGER&&Drawing.child(phase)||Corner.child(phase)||role==STRANGER&&LastSeen.child(phase)||role==STRANGER&&Fallow.child(phase)||role==STRANGER&&phase==HeDidIt.BEA?.68:role==SILHOUETTE&&phase==HouseReadPorch.SMALL?.6:role==SILHOUETTE&&phase==HouseReadPorch.NEIGHBOR?.64:1;if(now!=small||getAttribute(Attributes.SCALE).getBaseValue()!=size){small=now;getAttribute(Attributes.SCALE).setBaseValue(size);changed=true;}if(role==UNCANNY_FALSE_WAITRESS){noPhysics=phase<2;setNoGravity(phase<2);}if(role==STRANGER&&phase==KingCourt.CAT){noPhysics=true;setNoGravity(true);}if(role==STRANGER&&phase==KingForest.KNIGHT){noPhysics=true;setNoGravity(true);}if(role==STRANGER&&KingFeast.guest(phase)){noPhysics=true;setNoGravity(true);}if(changed)refreshDimensions();}
    public void bind(LabyrinthPlace p,UUID owner){scene=p.id();entityData.set(OWNER,Optional.ofNullable(owner));}
    /**
     * 0.4.596: one of a reader's own stories' people, set down on the great staircase (StairCompany). Theirs alone to see; no story's
     * scene runs them there, nothing is saved of them, and a hand or a blow does nothing to them.
     */
    public void company(UUID owner){scene=StairCompany.SCENE;entityData.set(OWNER,Optional.of(owner));entityData.set(STAIR,(byte)1);}
    public boolean company(){return entityData.get(STAIR)!=0;}
    @Override public boolean shouldBeSaved(){return !company()&&super.shouldBeSaved();}
    @Override public void startSeenByPlayer(ServerPlayer p){
        super.startSeenByPlayer(p);
        // Native pairing caches its spawn position before the unseen appearance can move this
        // original. Reconcile after the spawn bundle, including a fresh observer after reconnect.
        if(role()==UNCANNY_GIANT&&owner().filter(p.getUUID()::equals).isPresent())p.connection.send(new net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket(this));
    }
    @Override public boolean shouldRenderAtSqrDistance(double distance){return role()==SILHOUETTE&&phase()==4?distance<192D*192D:super.shouldRenderAtSqrDistance(distance);}
    /**
     * A line over the actor's head. 0.4.398 (owner, of the Masque's red figure: "his dialogue does not disappear"): it stays up long
     * enough to read, five seconds or longer for a long line, then goes; saying it again keeps it up. 0.4.473: how long that is, is
     * Dialogue's to say, for every person in every scene; a scene asks {@link #saying} and does not time a line itself.
     */
    public void say(String text){say(null,text);}
    /**
     * 0.4.429: a line with its speaker's name. The owner: "text still needs to be centered, framed in center of player's vision and clear
     * itself of obstacles": the line is shown as a caption (client.SpeechCaptions), with this name before it, not as a nameplate. And:
     * "spoken npc dialogue doesn't track to journal": each new line is kept for whoever is near enough to hear it (TalkHistory.overheard).
     */
    public void say(@javax.annotation.Nullable String speaker,String text){caption(speaker,text,true);}
    /** Talk already schedules the mouth for this caption, including any wait for the preceding speaker. */
    void panelCaption(String text){caption(null,text,false);}
    void panelCaption(String speaker,String text){caption(speaker,text,false);}
    private void caption(@javax.annotation.Nullable String speaker,String text,boolean animate){
        boolean again=spokenFor>0&&getCustomName()!=null&&getCustomName().getString().equals(text)&&entityData.get(SPEAKER).equals(speaker==null?"":speaker);
        setCustomName(Component.literal(text));setCustomNameVisible(true);spokenFor=Dialogue.ticks(text);
        entityData.set(SPEAKER,speaker==null?"":speaker);
        if(!again&&!level().isClientSide){
            // Some scenes only say a line. Repainting the same caption every tick mustn't restart it.
            if(animate&&(role()==STRANGER||lakePartner(role())||role()>=GHOST_MARJORIE&&role()<=GHOST_PRIEST
                    ||role()>=BORRASCA_KYLE&&role()<=BORRASCA_PRESCOTT||role()==UNCANNY_FALSE_WAITRESS
                    ||role()==MOTHER||role()==VISITOR||role()==FATHER||role()==BROTHER||role()==OLD_MAN))speaks(text);
            address();TalkHistory.overheard(this,speaker,text);for(var heard:SAID)heard.accept(this,text);}
        if(!level().isClientSide){lastSaid.put(text,level().getGameTime());lastLine=text;}
    }
    /**
     * 0.4.826: who this is, where the server names them to somebody (everyone is told whose hand a reader died by). The last line said stays
     * as the custom name once it is down, and it is never a name: it is whoever was shown saying it, or somebody nobody can put a name to.
     */
    @Override public Component getDisplayName(){
        if(level().isClientSide||!namedByLine())return super.getDisplayName();
        String who=speaker();return who.isEmpty()?getTypeName():Component.literal(who.startsWith("The ")?"the "+who.substring(4):who);
    }
    private boolean namedByLine(){var name=getCustomName();return name!=null&&!lastLine.isEmpty()&&name.getString().equals(lastLine);}
    private String lastLine="";
    /** 0.4.796: the last line said aloud (empty for none), for tests. */
    public String lastSaid(){return lastLine;}
    /** 0.4.685: when each line was last said aloud, so a scene can keep a person from saying the same thing twice in a breath. */
    private final java.util.Map<String,Long> lastSaid=new java.util.HashMap<>();
    /** 0.4.685: whether this line was said aloud within the last so many ticks. */
    public boolean saidWithin(String text,long ticks){var at=lastSaid.get(text);return at!=null&&level().getGameTime()-at<ticks;}
    /**
     * 0.4.673: a line said aloud to one reader in particular (Fallow's keeper giving each reader their own chore): turned to that reader
     * while it is up, as if they had just spoken, though anyone near hears it.
     */
    public void sayTo(ServerPlayer reader,@javax.annotation.Nullable String speaker,String text){spokenTo(reader);say(speaker,text);}
    // ------------------------------------------------------------------------------------------------ 0.4.560: turned to the reader
    /**
     * 0.4.560 (the standard cast checks, gametest.CastConduct, found it in most of the talking scenes): whoever says a line turns to
     * the reader they say it to, and keeps looking at them while the line is up: the reader who has just spoken to them, or else the
     * nearest reader who can see and hear them. A standing person turns their head and their body comes round after it, as anyone's
     * does; a seated one turns only their head, as far as a head turns ({@link #HEAD_TURN}). Nobody turns who cannot see the reader
     * ({@link #addresses}). It is the last word on their heads each tick, after every scene has turned its people (CastAddress).
     */
    private @javax.annotation.Nullable UUID addressee;private int addressFor,spokenToAt=Integer.MIN_VALUE/2,facedAt=-1;
    /**
     * Run 1735 (Fallow with two readers): the reader this person was turned to when another spoke to them, and until when.
     * Otis was answering one reader when the other spoke to him too and was given the same line again; that reader went on to someone
     * across the store, Otis let go of everyone, and with his answer still up went back to his coffee, his back to the first.
     */
    private @javax.annotation.Nullable UUID before;private int beforeUntil;private float facedYaw,facedPitch,aimedYaw;private String aimedFront="none";
    private static final Set<LiteraryActor> ADDRESSING=Collections.newSetFromMap(new WeakHashMap<>());
    /** How near a reader must be for a line to be said to them; how long, at most, someone keeps looking at them after it. */
    public static final double ADDRESS_RANGE=12;public static final int ADDRESS_TICKS=100;
    /**
     * How far a seated person's head turns from their seat, and how fast a head turns: this many degrees a tick from the person's
     * own look control and as many again after their scene, a quick turn of the head rather than a snap.
     */
    public static final float HEAD_TURN=80,TURN_SPEED=12;
    /**
     * Whether this person turns to whoever they talk to: not the dead or sleeping, not someone who cannot see the reader. 0.4.561 (run
     * 1595, the Harrigan dialogue case): Harrigan dead in his chair, or in his casket, is a dead man to the story though his body lives;
     * he followed the reader's head when clicked.
     */
    public boolean addresses(){return isAlive()&&!isInvisible()&&!isSleeping()&&!waitingUnseen()&&!pellStandIn()&&!company()&&role()!=SP_RESIDENT&&role()!=LODGING_DOUBLE&&!(role()==LOOKOUT_DOUBLE&&LabyrinthPlace.OTHER_PLATFORM.id().equals(scene))&&!(role()==STRANGER&&NightCollection.collector(phase()))&&!(role()==STRANGER&&GoodNightPeople.cast(phase()))&&!(role()==STRANGER&&Waxworks.cast(phase()))&&!(role()==HARRIGAN&&phase()!=HarriganVignette.ALIVE_PHASE);}
    /** A reader has just spoken to this person: what they say back is said to that reader. */
    void spokenTo(ServerPlayer reader){
        if(reader.isSpectator()||!addresses())return;
        LAST_SPOKEN_TO.put(reader.getUUID(),new java.lang.ref.WeakReference<>(this));
        interrupted(reader);addressee=reader.getUUID();spokenToAt=tickCount;addressFor=Math.max(addressFor,60);ADDRESSING.add(this);
    }
    /**
     * 0.4.561: a reader spoke to this person in the last three seconds. A scene walking them somewhere can stop them to answer
     * (the Drawing does); nothing stops for this on its own, so a pursuer clicked mid-chase keeps coming.
     */
    public boolean listening(){return addressee!=null&&tickCount-spokenToAt<60;}
    /** Whom each reader last spoke to (a click on them): the person a line on that reader's conversation panel comes from. */
    private static final Map<UUID,java.lang.ref.WeakReference<LiteraryActor>> LAST_SPOKEN_TO=new java.util.concurrent.ConcurrentHashMap<>();
    /**
     * A line on a reader's conversation panel (Talk.line), which is not said aloud: the person they last spoke to, if still near,
     * turns to them as for a line of their own.
     */
    public static void panelLine(ServerPlayer reader){
        var ref=LAST_SPOKEN_TO.get(reader.getUUID());var a=ref==null?null:ref.get();
        if(a==null||a.isRemoved()||a.level()!=reader.level()||a.distanceToSqr(reader)>64||!a.addresses())return;
        a.interrupted(reader);a.addressee=reader.getUUID();a.spokenToAt=a.tickCount;a.addressFor=Math.max(a.addressFor,80);ADDRESSING.add(a);
    }
    /** The reader this person is turned to, while they go on looking at them; null when nobody. */
    public @javax.annotation.Nullable UUID addressee(){return addressFor>0?addressee:null;}
    /** What the turning to a reader is doing, for a failed check to say. */
    public String addressing(){
        var front=seatFront();
        return String.format(Locale.ROOT,"[tick %d%s, addressee %s for %d, faced %s, head %.0f, body %.0f, yaw %.0f, seat %s, aimed %.0f from %s]",tickCount,isPassenger()?" riding":"",addressee==null?"none":addressee.toString().substring(0,8),addressFor,facedAt==tickCount?"this tick":facedAt<0?"never":(tickCount-facedAt)+" ticks ago",getYHeadRot(),yBodyRot,getYRot(),front==null?"none":String.format(Locale.ROOT,"%.0f",front),aimedYaw,aimedFront);
    }
    private void address(){
        if(!addresses())return;
        if(addressee==null||tickCount-spokenToAt>2){
            ServerPlayer best=null;double d=ADDRESS_RANGE*ADDRESS_RANGE;
            // 0.4.565 (the two-reader scene checks found it at the cabin): only a reader this person is there for at all. One
            // reader's own people turned to another reader standing nearer, who could not see them, and away from their own.
            for(var p:((net.minecraft.server.level.ServerLevel)level()).players()){
                if(!p.isAlive()||p.isSpectator()||!broadcastToPlayer(p))continue;double e=p.distanceToSqr(this);if(e<d&&hasLineOfSight(p)){d=e;best=p;}
            }
            if(best==null)return;addressee=best.getUUID();
        }
        addressFor=Math.max(addressFor,net.minecraft.util.Mth.clamp(spokenFor,40,ADDRESS_TICKS));ADDRESSING.add(this);
    }
    /** Which way this person's seat holds them, or their own yaw for one whose scene holds their body; null when standing. */
    public @javax.annotation.Nullable Float seatFront(){
        var seat=ActorSeat.of(this);if(seat!=null)return seat.facing()!=null?seat.facing().toYRot():getYRot();
        // 0.4.565 (the two-reader scene checks found it at Movie Night): someone in a boat sits facing its bow. A boat lets nobody
        // aboard turn past its sides, so one spoken to from behind turned their head as far as a head turns, as anyone seated does.
        if(getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat boat)return boat.getYRot();
        return holdsBody()?getYRot():null;
    }
    /**
     * Last thing in this person's own tick, after their scene has moved and turned them: turned to whoever they are talking to, a
     * step at a time.
     */
    private void faceAddressee(){
        if(over!=null&&tickCount>=overFrom){if(tickCount<overUntil&&addresses()){turn(over);return;}over=null;}
        if(addressFor<=0){if(minds!=null&&addresses())turn(minds);return;}
        var reader=still(addressee);
        if(--addressFor<=0){addressee=null;before=null;ADDRESSING.remove(this);return;}
        if(reader==null){
            // The reader who spoke over the first one has gone; the first, if still there and their answer still due, is turned to again.
            var back=tickCount<beforeUntil?still(before):null;before=null;
            if(back==null){addressee=null;addressFor=0;ADDRESSING.remove(this);return;}
            addressee=back.getUUID();addressFor=beforeUntil-tickCount;reader=back;
        }
        face(reader);facedYaw=getYHeadRot();facedPitch=getXRot();facedAt=tickCount;
    }
    /** 0.4.833: what this person minds while they are turned to nobody; null for all whose scene turns them itself. */
    private @javax.annotation.Nullable net.minecraft.world.phys.Vec3 minds;
    void mind(net.minecraft.world.phys.Vec3 what){minds=what;}
    /** 0.4.834: something they look over at for a while as they tell somebody of it. */
    private @javax.annotation.Nullable net.minecraft.world.phys.Vec3 over;private int overFrom,overUntil;
    void glance(net.minecraft.world.phys.Vec3 at,int from,int ticks){over=at;overFrom=tickCount+from;overUntil=overFrom+ticks;}
    /** A reader who has come near and to whom nothing is said: they are looked at all the same, for as long as the scene asks for it again. */
    void regard(ServerPlayer reader){
        if(reader.isSpectator()||!addresses()||addressFor>0&&!reader.getUUID().equals(addressee)||!hasLineOfSight(reader))return;
        addressee=reader.getUUID();addressFor=Math.max(addressFor,12);ADDRESSING.add(this);
    }
    /** Back to their own things, more slowly than to somebody who speaks to them. */
    private void turn(net.minecraft.world.phys.Vec3 what){
        var d=what.subtract(getEyePosition());float yaw=(float)(net.minecraft.util.Mth.atan2(d.z,d.x)*net.minecraft.util.Mth.RAD_TO_DEG)-90F,pitch=(float)(-net.minecraft.util.Mth.atan2(d.y,d.horizontalDistance())*net.minecraft.util.Mth.RAD_TO_DEG);
        setYHeadRot(net.minecraft.util.Mth.approachDegrees(getYHeadRot(),yaw,TURN_SPEED/2));setXRot(net.minecraft.util.Mth.approachDegrees(getXRot(),net.minecraft.util.Mth.clamp(pitch,-35F,35F),TURN_SPEED/4));
    }
    /** Another reader speaking to this person while they are turned to one: the first is remembered for as long as they were owed. */
    private void interrupted(ServerPlayer reader){
        if(addressee!=null&&addressFor>0&&!addressee.equals(reader.getUUID())){before=addressee;beforeUntil=tickCount+addressFor;}
        else if(before!=null&&before.equals(reader.getUUID()))before=null;
    }
    /** A reader this person can go on looking at: there, alive, not a spectator, near enough; null otherwise. */
    private @javax.annotation.Nullable ServerPlayer still(@javax.annotation.Nullable UUID id){
        if(id==null||!addresses())return null;
        return level().getPlayerByUUID(id) instanceof ServerPlayer r&&r.isAlive()&&!r.isSpectator()&&r.level()==level()
            &&r.distanceToSqr(this)<=ADDRESS_RANGE*ADDRESS_RANGE*2?r:null;
    }
    /**
     * Once a tick after every scene's own tick handlers have run (CastAddress): whoever was turned to a reader this tick is left
     * turned to them, whatever a scene set since.
     */
    public static void faceAddressees(){
        if(ADDRESSING.isEmpty())return;
        for(var a:List.copyOf(ADDRESSING)){
            if(a.isRemoved()||a.addressFor<=0){ADDRESSING.remove(a);continue;}
            if(a.facedAt!=a.tickCount)continue;
            // A scene may have turned the body since: the head goes no further round from it than a head turns.
            float yaw=a.facedYaw;var front=a.seatFront();if(front!=null)yaw=front+net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(yaw-front),-HEAD_TURN,HEAD_TURN);
            a.setYHeadRot(yaw);a.setXRot(a.facedPitch);
            if(a.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat)a.setYRot(yaw);
        }
    }
    private void face(ServerPlayer reader){
        var d=reader.getEyePosition().subtract(getEyePosition());
        float want=(float)(net.minecraft.util.Mth.atan2(d.z,d.x)*net.minecraft.util.Mth.RAD_TO_DEG)-90F;
        float pitch=net.minecraft.util.Mth.clamp((float)(-net.minecraft.util.Mth.atan2(d.y,Math.sqrt(d.x*d.x+d.z*d.z))*net.minecraft.util.Mth.RAD_TO_DEG),-35F,35F);
        var front=seatFront();
        if(front!=null){
            float rel=net.minecraft.util.Mth.wrapDegrees(want-front);
            // Someone right behind a seated person: they look over the shoulder they are already turned toward.
            if(Math.abs(rel)>150&&facedAt>=0)rel=Math.signum(net.minecraft.util.Mth.wrapDegrees(facedYaw-front))*Math.abs(rel);
            want=front+net.minecraft.util.Mth.clamp(rel,-HEAD_TURN,HEAD_TURN);
        }
        aimedYaw=want;aimedFront=front==null?"none":String.format(Locale.ROOT,"%.0f",front);
        // The turn carries on from where it had got to, whatever the scene set this tick: a scene that sets a head every tick would
        // otherwise hold it within a step of its own angle.
        boolean going=facedAt>=tickCount-1;float yaw=going?facedYaw:getYHeadRot(),tilt=going?facedPitch:getXRot();
        setYHeadRot(net.minecraft.util.Mth.approachDegrees(yaw,want,TURN_SPEED*2));
        // A boat puts its passengers' heads where their bodies are turned each tick: their turn is the body's, within the boat's sides.
        if(getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat)setYRot(getYHeadRot());
        setXRot(net.minecraft.util.Mth.approachDegrees(tilt,pitch,TURN_SPEED));
        var aim=getEyePosition().add(net.minecraft.world.phys.Vec3.directionFromRotation(pitch,want).scale(4));
        getLookControl().setLookAt(aim.x,aim.y,aim.z,TURN_SPEED,TURN_SPEED);
    }
    /** 0.4.560: whoever wants to hear every new line said (the standard cast checks, gametest.CastConduct); nothing in play listens. */
    public static final java.util.List<java.util.function.BiConsumer<LiteraryActor,String>> SAID=new java.util.concurrent.CopyOnWriteArrayList<>();
    /** Who is saying the line up now, or empty. */
    public String speaker(){return entityData.get(SPEAKER);}
    /** Ticks the last line said stays up. */
    private int spokenFor;
    /** Whether the line this person last said is still up to be read (the server's to know). */
    public boolean saying(){return spokenFor>0;}
    /** Takes the line down now, read or not: for a person who is cut off, put away, or dead. */
    public void hush(){silent();spokenFor=0;setCustomNameVisible(false);}
    @Override public void tick(){
        boolean elkKiller=!level().isClientSide&&role()==KILLER&&scene.equals(LabyrinthPlace.ELK_CARCASSES.id());
        if(!level().isClientSide&&entityData.get(SPEECH)>0)entityData.set(SPEECH,entityData.get(SPEECH)-1);
        if(!level().isClientSide&&spokenFor>0&&--spokenFor==0)setCustomNameVisible(false);
        var before=position();boolean active=!elkKiller||elkNavigation.prepare(this);if(!level().isClientSide)BorrascaStory.actorTick(this);super.tick();
        if(!level().isClientSide){DomesticGlimpses.actorTick(this);HallWalkers.actorTick(this);GhostsMotion.tick(this);LiteraryMotion.tick(this);DinerWalk.tick(this);if(!company())TunnelStride.tick(this);HouseReadShelter.tick(this);if(lakePartner(role())&&!company())LakeHouseTess.tick(this);}
        if(lakePartner(role()))setAirSupply(getMaxAirSupply());
        if(elkKiller){if(active)elkNavigation.tick(this,before);}
        else if(!level().isClientSide&&role()==KILLER&&scene.equals(LabyrinthPlace.CAMP_BLOOD.id()))carcassHunt.tick(this);
        if(!level().isClientSide)faceAddressee();
        // 0.4.780: Tether's suit is there only while its reader's reel runs (Tether.suitTick).
        if(!level().isClientSide&&role()==TETHER_SUIT)Tether.suitTick(this);
        // 0.4.789: one of Lowry's people shivering breathes out a small cloud now and then, drifting up (LowryPeople.SHIVER).
        if(level().isClientSide&&gesture()==LowryPeople.SHIVER&&LowryPeople.is(this)&&(tickCount+getId())%40==0){
            var look=net.minecraft.world.phys.Vec3.directionFromRotation(0,getYHeadRot());
            level().addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,getX()+look.x*.3,getEyeY()-.1,getZ()+look.z*.3,look.x*.01,.015,look.z*.01);
        }
    }
    @Override public EntityDimensions getDefaultDimensions(Pose pose){if(role()==STAND_IN)return StairStandIn.size(phase());if(role()==STRANGER&&TheListPeople.cast(phase())&&gesture()==TheListHunt.FALLEN)return EntityDimensions.scalable(1.1F,.4F).withEyeHeight(.25F);if(role()==STRANGER&&TheListPeople.cast(phase())&&(gesture()==TheListHunt.OVER||gesture()==TheListHunt.HUNG))return EntityDimensions.scalable(.8F,.9F).withEyeHeight(.5F);if(role()==STRANGER&&TheListPeople.cast(phase())&&(gesture()==TheListHunt.IMPALED||gesture()==TheListHunt.SPITTED))return EntityDimensions.scalable(1.2F,1.0F).withEyeHeight(.85F);if(role()==LODGING_DOUBLE)return EntityDimensions.scalable(.6F,.45F).withEyeHeight(.3F);if(role()==ROAD_WOMAN)return roadDead(role(),phase())?EntityDimensions.scalable(.32F,.25F).withEyeHeight(.2F):EntityDimensions.scalable(.32F,1.1F).withEyeHeight(.95F);if(role()==UNCANNY_GIANT)return EntityDimensions.scalable(.32F,1.1F).withEyeHeight(.9F);if(role()==HARRIGAN&&phase()!=HarriganVignette.STANDING_PHASE)return phase()==HarriganVignette.CASKET_PHASE?EntityDimensions.scalable(.6F,.5F).withEyeHeight(.3F):EntityDimensions.scalable(.6F,1.25F).withEyeHeight(1.05F);if(crawling())return EntityDimensions.scalable(.6F,1.25F).withEyeHeight(1.05F);if(role()==STRANGER&&PeopleLights.dragging(phase()))return EntityDimensions.scalable(.6F,.5F).withEyeHeight(.35F);if(role()==STRANGER&&PeopleLights.onFloor(phase()))return EntityDimensions.scalable(.6F,.95F).withEyeHeight(.8F);if(lakePartner(role())&&(phase()==2||phase()==6))return EntityDimensions.scalable(.6F,.6F).withEyeHeight(.35F);if(lakePartner(role())&&phase()==1)return EntityDimensions.scalable(.6F,1.25F).withEyeHeight(1.05F);if(role()==FATHER&&phase()==3)return EntityDimensions.scalable(.6F,1.15F).withEyeHeight(.9F);if(role()==GHOST_PLAYHOUSE)return EntityDimensions.scalable(1F,phase()>=2?.2F:1F).withEyeHeight(.4F);if(role()==GHOST_DRAWER)return EntityDimensions.scalable(.9F,.9F).withEyeHeight(.5F);if(role()>=GHOST_MARJORIE&&role()<=GHOST_PRIEST){if(phase()==GhostsSet.CRAWL)return EntityDimensions.scalable(.55F,.65F).withEyeHeight(.38F);if(phase()==GhostsSet.FLOOR)return EntityDimensions.scalable(.6F,.85F).withEyeHeight(.62F);if(GhostsSet.seatedPose(role(),phase()))return EntityDimensions.scalable(.6F,1.25F).withEyeHeight(1.05F);if(phase()==GhostsSet.BED)return EntityDimensions.scalable(.6F,.7F).withEyeHeight(.4F);}if(lakePartner(role())&&(phase()==2||phase()==6))return EntityDimensions.scalable(.6F,.6F).withEyeHeight(.4F);if(lakePartner(role())&&pose==Pose.CROUCHING)return EntityDimensions.scalable(.6F,1.5F).withEyeHeight(1.27F);return role()==KILLER&&pose==Pose.CROUCHING?EntityDimensions.scalable(.6F,1.3F).withEyeHeight(1.05F):super.getDefaultDimensions(pose);}
    @Override public void travel(net.minecraft.world.phys.Vec3 input){
        // 0.4.708: The list's five walk the same way when the hunt sends them running, at the body's own pace (TheListHunt).
        if(!level().isClientSide&&scene.equals(LabyrinthPlace.BORRASCA.id()))input=BorrascaCast.input(this);
        else if(!level().isClientSide&&scene.equals(LabyrinthPlace.THE_LIST.id())&&role()==STRANGER&&(TheListPeople.cast(phase())||TheListSearch.cast(phase()))){TheListHunt.steer(this);input=BorrascaCast.input(this);setSpeed(getSpeed()*TheListHunt.pace(this));}
        super.travel(input);}
    @Override public void move(MoverType type,net.minecraft.world.phys.Vec3 movement){
        if(type==MoverType.SELF&&role()==KILLER&&scene.equals(LabyrinthPlace.ELK_CARCASSES.id())&&KillerNavigation.moving(this)){
            double horizontal=Math.hypot(movement.x,movement.z);
            if(horizontal>KillerNavigation.CHASE_STEP){double scale=KillerNavigation.CHASE_STEP/horizontal;movement=new net.minecraft.world.phys.Vec3(movement.x*scale,movement.y,movement.z*scale);}
        }super.move(type,movement);
    }
    /** 0.4.218: the cast drops nothing, ever: no loot, no equipment, no experience, nothing spawned at its feet (the owner saw the Wheel's mother drop fire charges). */
    @Override protected boolean shouldDropLoot(){return false;}
    @Override public boolean shouldDropExperience(){return false;}
    @Override protected void dropEquipment(){}
    @Override protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level,DamageSource source,boolean recentlyHit){}
    @Override public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.item.ItemStack stack,float offsetY){return null;}
    /** A PathfinderMob never advances its swing on its own; the cast's blows and chops are seen only if it does (0.4.120). */
    @Override public void aiStep(){updateSwingTime();super.aiStep();}
    /**
     * 0.4.524: whose body stays where the scene turns it. The Pell house's people turn their heads to a reader and not their bodies
     * (only Callum turns his, and the server turns it); a still mob's body is otherwise brought round to its head after half a
     * second, on the client as well as the server.
     */
    public boolean holdsBody(){return role()==STRANGER&&(PellPeople.cast(phase())||LodgingPeople.cast(phase())||LongerRowan.cast(phase()));}
    @Override protected net.minecraft.world.entity.ai.control.BodyRotationControl createBodyControl(){
        return new net.minecraft.world.entity.ai.control.BodyRotationControl(this){
            @Override public void clientTick(){if(holdsBody()||ActorSeat.of(LiteraryActor.this)!=null){yBodyRot=getYRot();return;}super.clientTick();}
        };
    }
    @Override public boolean isPickable(){return !(role()==UNCANNY_FALSE_WAITRESS&&phase()<2)&&!waitingUnseen()&&!pellStandIn()&&super.isPickable();}
    /**
     * 0.4.545: the Pell house's Tilly while a reader plays her (PellTilly): hidden, she stands where the reader stands, or carries them
     * where June leads her. Nothing to aim at or bump into (a hand on Tilly is a hand on the reader), the reader rides at her feet, and
     * her health is not shown as a mount's. Known to clients by her being hidden.
     */
    public boolean pellStandIn(){return holdsBody()&&phase()==PellPeople.FIRST+PellPeople.TILLY&&isInvisible();}
    @Override public boolean showVehicleHealth(){return !pellStandIn()&&super.showVehicleHealth();}
    /** 0.4.272: the tunnel woman before she comes out: nothing to aim at, strike or be pushed by (UncannyStories.GIANT_HOME). */
    public boolean waitingUnseen(){return role()==UNCANNY_GIANT&&phase()==0||roadDead(role(),phase());}
    @Override public boolean isAttackable(){return !waitingUnseen()&&super.isAttackable();}
    @Override protected void pushEntities(){if(!waitingUnseen()&&role()!=SP_RESIDENT&&role()!=ROAD_WOMAN&&role()!=LODGING_DOUBLE&&!pellStandIn()&&!company()&&!lakePartner(role()))super.pushEntities();}
    @Override protected InteractionResult mobInteract(Player p,InteractionHand hand){if(company())return InteractionResult.PASS;if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)spokenTo(s);if(HouseReadShelter.role(role())){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)HouseReadShelter.take(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}if(role()==STRANGER&&KitchenVisitors.visitor(phase())){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)KitchenVisitors.interact(s,this,p.getItemInHand(hand));return InteractionResult.sidedSuccess(level().isClientSide);}if(role()==STRANGER&&phase()==HallWalkers.HOLLOWAY){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)HollowayHalls.talk(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}if(role()==STRANGER&&Truant.phase(phase())){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)Truant.talk(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}if(role()==STRANGER&&SpeakUp.cast(phase())){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)SpeakUp.talk(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}if(role()==LODGING_DOUBLE){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)LodgingDoubles.touched(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}if(role()==HARRIGAN||role()==HARRIGAN_MOURNER){if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)HarriganVignette.talk(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}if(role()>=GHOST_MARJORIE&&role()<=GHOST_DRAWER&&p.getItemInHand(hand).getItem() instanceof CamcorderItem){if(p instanceof ServerPlayer s)CamcorderItem.toggle(s,p.getItemInHand(hand));p.startUsingItem(hand);return InteractionResult.CONSUME;}if(p instanceof ServerPlayer s&&hand==InteractionHand.MAIN_HAND)LiteraryVignettes.talk(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}
    @Override public boolean hurt(DamageSource source,float amount){if(company())return false;
        // 0.4.795: a blow on one of Lowry's people is theirs to answer (LowryBlows); nobody there has a health bar, and the House's courtesy
        // count does not run inside Lowry.
        if(LowryPeople.is(this)){if(!level().isClientSide&&source.getEntity() instanceof ServerPlayer p)LowryBlows.struck(p,this);return false;}
        // 0.4.826: with him loose in the club, a sword swung at him catches whoever lies or stands beside him. That is no offense against them.
        if(GoodNightPeople.is(this)&&!level().isClientSide&&GoodNightOut.loose(level().getServer()))return false;
        // 0.4.708: a blow on one of The list's five, from the slasher: they run, or are found, or fight back (TheListHunt). Nobody in the
        // town is hurt by it yet; the catch is part 4a's second half.
        if(role()==STRANGER&&TheListPeople.cast(phase())){if(source.getEntity() instanceof ServerPlayer p&&!level().isClientSide)TheListHunt.struck(p,this);return false;}if(role()==ROAD_WOMAN){if(source.getEntity() instanceof ServerPlayer p)DeerRoad.struck(p,this,amount);return false;}if(role()==LODGING_DOUBLE){if(source.getEntity() instanceof ServerPlayer p)LodgingDoubles.struck(p,this);return false;}if(role()==STRANGER&&LodgingPeople.cast(phase())){if(source.getEntity() instanceof ServerPlayer p)LodgingPeople.struck(p,this);return false;}if(role()==SP_RESIDENT||role()==STRANGER&&SecondPerson.cast(phase())){if(source.getEntity() instanceof ServerPlayer p)SecondPerson.touched(p,this);return false;}if(role()==STRANGER&&KitchenVisitors.visitor(phase())){if(source.getEntity() instanceof ServerPlayer p)KitchenVisitors.struck(p,this);return false;}if(role()==STRANGER&&phase()==HallWalkers.HOLLOWAY){if(source.getEntity() instanceof ServerPlayer p)HollowayHalls.struck(p,this,source.getDirectEntity()!=source.getEntity());return false;}if(role()==STRANGER&&Truant.phase(phase())){if(source.getEntity() instanceof ServerPlayer p)Truant.struck(p,this);return false;}if(source.getEntity() instanceof ServerPlayer p){
        if(role()==BORRASCA_SHERIFF){
            var fight=BorrascaStory.sheriffFight(p,this);
            if(fight!=null){
                // 0.4.427: a grown reader's blows land (three to eight each) but never kill outright; once he is down, the next one does.
                if(amount<=0)return false;
                if(fight.getBoolean("SheriffDown")){if(!BorrascaStory.sheriffFinished(p,this,fight))return false;super.hurt(source,Math.min(1,getHealth()-1));return true;}
                // 0.4.457: a blow not brought all the way back glances off him: it rouses him and does nothing else.
                if(!BorrascaSheriffFight.full(p,amount)){BorrascaSheriffFight.glanced(p,this,fight);return false;}
                float dealt=Math.min(Math.min(8,Math.max(3,amount)),getHealth()-1);
                boolean hit=dealt>0&&super.hurt(source,dealt);
                if(hit)BorrascaStory.sheriffStruck(p,this,fight);
                return hit;
            }
        }
        if(role()==BORRASCA_PRESCOTT&&phase()<BorrascaStory.WORKER){
            var night=BorrascaPrescott.night(p,this);
            if(night!=null){
                // 0.4.516: on the last night a grown reader's blow puts him down; once he is down, the next one kills him.
                if(amount<=0)return false;
                if(night.getBoolean("PrescottDown")){if(!BorrascaPrescott.finished(p,this,night))return false;super.hurt(source,Math.min(1,getHealth()-1));return true;}
                boolean hit=super.hurt(source,Math.min(BorrascaPrescott.BLOW,getHealth()-1));
                if(hit)BorrascaPrescott.struck(p,this,night);
                return hit;
            }
        }
        if(role()==FATHER&&LiteraryVignettes.inside(p,LabyrinthPlace.HOLY_RABBIT)){if(getHealth()<=1)return false;boolean hit=super.hurt(source,Math.min(Math.min(1,amount),getHealth()-1));if(hit)LiteraryVignettes.attacked(p,this);return hit;}LiteraryVignettes.attacked(p,this);}return false;}
    @Override public boolean broadcastToPlayer(ServerPlayer p){
        // 0.4.747: a spectator is sent what the reader they watch is sent.
        if(p.isSpectator()){var watch=SpectatorWatch.watched(p);if(watch!=null)return broadcastToPlayer(watch);}
        // Match the renderer's privacy rule at native tracking too. A hidden peer's
        // overlapping cast must not remain on this client and intercept its entity pick.
        boolean sharedCopy=scene.equals(LabyrinthPlace.FAMILY_COPY.id())||scene.equals(LabyrinthPlace.OLD_CABIN.id());
        // 0.4.156: the lake house's figure is also seen by the reader who goes down in Tess's place with its reader.
        // 0.4.404: the Ghosts set's cast is seen by the reader whose take it is and by their second cameras (GhostsCrew); a second camera's
        // own cast is out of their sight while they crew.
        boolean ghosts=GhostsCrew.castRole(role())&&owner().isPresent();
        if(ghosts&&!owner().get().equals(GhostsCrew.castOf(p.getUUID())))return false;
        if(!ghosts&&owner().isPresent()&&!sharedCopy&&!owner().get().equals(p.getUUID())&&!(role()==LAKE_WAX&&LakeHousePairs.sharesWith(p,owner().get())))return false;
        // 0.4.147: a thread's cast is seen by that thread's members alone.
        if(getPersistentData().contains(VignetteThreads.ACTOR_TAG)&&!VignetteThreads.sees(p,scene,getPersistentData().getString(VignetteThreads.ACTOR_TAG)))return false;
        // 0.4.183: Usher's Roderick is not there for a reader who has seen the house fall, and Madeline at the doors is that night's alone.
        if(scene.equals(LabyrinthPlace.USHER.id())&&!UsherStory.sees(p,this))return false;
        // 0.4.817: the other in the People Lights house is never sent to its Mark, except for the second he looks up from the couch.
        if(scene.equals(LabyrinthPlace.PEOPLE_LIGHTS.id())&&role()==STRANGER&&phase()==PeopleLights.LIKENESS&&!PeopleLights.sees(p,this))return false;
        // 0.4.407: once a reader's day in the square is cut, the square is empty for them.
        if(scene.equals(LabyrinthPlace.THE_DRAWING.id())&&Drawing.cutOut(p.getUUID()))return false;
        if(scene.equals(ElkLot.PLACE.id())&&role()==STRANGER&&phase()>=5&&phase()<=8){var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),ElkLot.PLACE);if(own.getBoolean("Ready")||own.getBoolean("Completed"))return false;}
        if((lakePartner(role())||role()==LAKE_WAX)&&owner().isPresent()&&p.isSpectator())return false;
        return super.broadcastToPlayer(p);
    }
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean canBeLeashed(){return false;}
    /**
     * Run 1419: a body its scene has hidden stays hidden. Vanilla's first tick of any living entity (effectsDirty starts true), and every
     * change to its effects, sets the invisible flag from its effects alone, so an actor hidden as it was added could show for the tick
     * its chunk began ticking. The scene's own flag is kept apart from the effects': the body is hidden while either hides it, and an
     * invisibility potion on an actor still wears off.
     */
    private boolean sceneHidden,fromEffects;
    @Override public void setInvisible(boolean hidden){if(!fromEffects)sceneHidden=hidden;super.setInvisible(hidden);}
    @Override protected void updateInvisibilityStatus(){
        fromEffects=true;
        try{super.updateInvisibilityStatus();}finally{fromEffects=false;}
        if(sceneHidden&&!isInvisible())super.setInvisible(true);
    }
    @Override public boolean isPushable(){return !company()&&role()==UNCANNY_FALSE_WAITRESS&&phase()>=2;}
    @Override public boolean canBeCollidedWith(){if(company())return false;if(role()==UNCANNY_FALSE_WAITRESS)return phase()>=2;return super.canBeCollidedWith();}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(spokenFor>0)t.putInt("Said0398",spokenFor);if(namedByLine())t.putString("Speaker0826",speaker());t.putInt("Role",role());t.putInt("Phase",phase());t.putInt("Gesture0491",gesture());t.putString("Scene",scene);if(fade()>0)t.putInt("Fade0228",fade());if(torn()>0)t.putInt("Torn0439",torn());if(marks()!=0)t.putInt("Marks0535",marks());if(sceneHidden)t.putBoolean("SceneHidden",true);owner().ifPresent(id->t.putUUID("Reader",id));}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);spokenFor=t.getInt("Said0398");if(t.contains("Speaker0826")&&getCustomName()!=null){lastLine=getCustomName().getString();entityData.set(SPEAKER,t.getString("Speaker0826"));}scene=t.getString("Scene");entityData.set(OWNER,t.hasUUID("Reader")?Optional.of(t.getUUID("Reader")):Optional.empty());appearance(t.getInt("Role"),t.getInt("Phase"));gesture(t.getInt("Gesture0491"));fade(t.getInt("Fade0228"));torn(t.getInt("Torn0439"));marks(t.getInt("Marks0535"));sceneHidden=t.getBoolean("SceneHidden");}
}
