package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.810, A Good Night Out (docs/GOOD_NIGHT_OUT_0_4_810.md, from the owner's design document of December 7): a late night at a social
 * club, and the man who has the best night of his life at exactly the moment he stops being able to live among the people he loves.
 * <p>
 * The evening runs in phases, kept in the club's one shared record and moved on only while a reader is in the club; with nobody there it
 * waits, and after two minutes empty everything is put back.
 * <ol>
 * <li>The social (forty seconds from when a reader joins in, or two minutes if nobody does): Daniel and Ruth dance badly and happily, then
 * sit and drink; the bartender closes up; the guests
 * collect their coats and go. A reader can sit, have a drink, dance with Ruth, talk, look round, or go.</li>
 * <li>The turn (45 seconds): he sweats and takes his jacket off; he hears the bartender count the till from across the room; he catches
 * a falling glass; his shoulders and fingers and jaw start to move on their own; he takes Ruth to dance again, the music gets louder,
 * and she tells him he is squeezing her hand.</li>
 * <li>The change (32 seconds), with no cut, no dark and no camera taken from anyone: he laughs, bends, his back goes, one arm lengthens,
 * he goes down against the stage and tears its front loose, the laugh is not a laugh.</li>
 * <li>The joy (15 seconds): he looks at his hands and then goes through the furniture like an animal finding out its strength.</li>
 * <li>The rampage (two to three minutes): the bartender tries to calm him and is knocked across the bar; Ruth calls his name. He hunts by
 * sight and sound and blood (GoodNightBeast), breaks what is in his way, smashes the speakers one by one. Readers can get out, get Ruth or
 * the bartender out, distract him, or fight him and kill him.</li>
 * <li>The breach: if he lives long enough, he goes through the east wall, stops at the edge of the woods, and runs into them.</li>
 * <li>After: whoever is left, and what is broken.</li>
 * </ol>
 * Each reader's ending is their own, worked out when they step out onto the back lot, and again if they go back in and come out again,
 * until they have read their account to its end: helped (they got Ruth or the bartender out), killed (they hurt him and he died), saw him
 * go, got out, or left early. Whoever comes in when it is already over has none of it: the club is put back round them, for an evening of
 * their own, once nobody inside still wants this one.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class GoodNightOut {
    private GoodNightOut(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.GOOD_NIGHT_OUT;
    /** Mid to deep: never dealt before return depth 5. */
    public static final int DEPTH=5;
    public static final double TALK_REACH=6;
    public static final int SOCIAL=1,PRODROME=2,TRANSFORM=3,EUPHORIA=4,RAMPAGE=5,BREACH=6,AFTER=7;
    public static final int SOCIAL_MAX=2400,PRODROME_LEN=900,TRANSFORM_LEN=640,EUPHORIA_LEN=500,RAMPAGE_MIN=2400,RAMPAGE_MAX=3600;
    public static final int RESET=2400;
    /** December 15: once a reader has joined in, the social runs this long from then and no longer, so the turn is not kept waiting. */
    public static final int SOCIAL_ENGAGED=800;
    /** 0.4.826: how long at most the turn waits for somebody to answer what they have been asked. */
    public static final int TALK_HOLD=600;
    /** A dance with Ruth, in ticks. */
    public static final int DANCE_LEN=300;
    /** The music's phrase, in ticks: every speaker still whole starts it again at each one. */
    public static final int PHRASE=160;
    /** The evening's tune before the change (tools/generate_good_night_out_audio.py): thirty-two seconds. */
    public static final int HALL_PHRASE=640;
    public static final String TALK_DANIEL="good_night_daniel",TALK_RUTH="good_night_ruth",TALK_BAR="good_night_bar";
    public static final String HELPED=GoodNightTexts.HELPED,KILLED=GoodNightTexts.KILLED,SAW=GoodNightTexts.SAW,GOT_OUT=GoodNightTexts.GOT_OUT,EARLY=GoodNightTexts.EARLY;
    public static final String COAT_TAG="GoodNightCoat",ROUND_TAG="GoodNightRound",CLUB_TAG="GoodNightClub";

    public static boolean dealable(LabyrinthData d,UUID p){return d.returnDepth(p)>=DEPTH;}

    // ------------------------------------------------------------------------------------------------ records
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    public static CompoundTag world(MinecraftServer s){return LiteraryVignettes.shared(LabyrinthData.get(s),PLACE);}
    static void world(MinecraftServer s,CompoundTag t){LiteraryVignettes.shared(LabyrinthData.get(s),PLACE,t);}
    /** Test hook: the club's record changed in place. */
    public static void edit(MinecraftServer s,java.util.function.Consumer<CompoundTag> change){var t=world(s);change.accept(t);world(s,t);}
    static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    @Nullable static BlockPos base(ServerPlayer p){return LiteraryVignettes.base(p,PLACE);}
    static Vec3 rel(net.minecraft.world.entity.Entity e,BlockPos b){return e.position().subtract(b.getX(),b.getY(),b.getZ());}
    static Vec3 at(BlockPos b,Vec3 r){return new Vec3(b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z);}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    /** Something read where it is, too long for a cue. */
    static void read(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    static void say(ServerPlayer p,String speaker,String line){p.displayClientMessage(Component.literal((speaker.isEmpty()?"":speaker+": ")+"\""+line+"\"").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    static void heard(ServerPlayer p,Vec3 at,SoundEvent s,SoundSource src,float volume,float pitch){p.connection.send(new ClientboundSoundPacket(Holder.direct(s),src,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));}
    static List<ServerPlayer> group(MinecraftServer s,BlockPos b){var out=new ArrayList<ServerPlayer>();for(var q:s.getPlayerList().getPlayers())if(LiteraryVignettes.participant(q)&&inside(q)&&b.equals(base(q)))out.add(q);return out;}
    static AABB area(BlockPos b){return GoodNightPeople.area(b);}
    /** A line said in the room, heard by everyone within sixteen blocks of where it is said. */
    static void line(List<ServerPlayer> group,BlockPos b,Vec3 from,String speaker,String text){for(var q:group)if(q.position().distanceTo(at(b,from))<16)say(q,speaker,text);}
    /** 0.4.826: something said there, kept by everyone who heard it, for their account. */
    private static void kept(List<ServerPlayer> group,BlockPos b,Vec3 from,String key){for(var q:group)if(q.position().distanceTo(at(b,from))<16){var own=own(q);if(!own.getBoolean(key)){own.putBoolean(key,true);save(q,own);}}}
    /** And something of the room broken: a table, by those who see it go; a speaker, by those who hear it stop. */
    static void broke(List<ServerPlayer> group,BlockPos b,Vec3 at,boolean speaker){
        for(var q:group){if(speaker?q.position().distanceTo(at)>=40:!inSight(q,b,at))continue;var own=own(q);String key=speaker?"Speakers":"Broke";own.putInt(key,own.getInt(key)+1);save(q,own);}
    }
    private static boolean inSight(ServerPlayer q,BlockPos b,Vec3 at){
        if(!ClubSite.inHall(rel(q,b))||q.position().distanceTo(at)>=32)return false;
        var hit=q.level().clip(new net.minecraft.world.level.ClipContext(q.getEyePosition(),at,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,q));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||hit.getLocation().distanceTo(at)<1.5;
    }
    static void sound(List<ServerPlayer> group,Vec3 at,SoundEvent s,float volume,float pitch){for(var q:group)if(q.position().distanceTo(at)<40)heard(q,at,s,SoundSource.HOSTILE,volume,pitch);}
    static int[] groups(CompoundTag t){var a=t.getIntArray("Groups");if(a.length!=ClubSite.GROUPS.size()){var n=new int[ClubSite.GROUPS.size()];System.arraycopy(a,0,n,0,Math.min(a.length,n.length));a=n;}return a;}
    /** Whether a group is broken (or, for a crate, dragged aside). */
    public static boolean broken(CompoundTag t,int g){return groups(t)[g]>=1&&!(ClubSite.GROUPS.get(g).kind()==ClubSite.Kind.TABLE&&groups(t)[g]==1)||ClubSite.GROUPS.get(g).kind()==ClubSite.Kind.CRATE&&groups(t)[g]>=1;}
    public static int groupStage(CompoundTag t,int g){return groups(t)[g];}
    static void groupStage(CompoundTag t,int g,int v){var a=groups(t);a[g]=v;t.putIntArray("Groups",a);}

    // ------------------------------------------------------------------------------------------------ coming in
    public static void build(ServerLevel l,BlockPos b){ClubSite.build(l,b);}
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;var t=world(p.server);
        if(!t.contains("Base")||t.getInt("Phase")==0){var l=p.serverLevel();for(var d:l.getEntitiesOfClass(DanielEntity.class,area(b)))d.discard();for(var a:l.getEntitiesOfClass(LiteraryActor.class,area(b),GoodNightPeople::is))a.discard();GoodNightPeople.clearAll();
            for(var f:l.getEntitiesOfClass(DanielFace.class,area(b)))f.discard();
            t.putInt("Phase",SOCIAL);t.putInt("Clock",0);beginRound(t);t.putString("Coat","worn");}
        run(t);t.putLong("Base",b.asLong());t.putInt("Empty",0);if(!ClubSite.outside(rel(p,b)))meet(p,own,t);
        world(p.server,t);
    }
    /** What a reader's own record holds of one evening. */
    private static final List<String> TONIGHT=List.of("OnDaniel","Drank","Wolf","Danced","Talked","Read","SawChange","SawRampage","SawBreach","SawDeath","SawReach","Recognized","SawRuthDie","SawBarDie","SawGuestDie",
        "SavedRuth","SavedBar","RuthCoat","CoatOver","Fought","Together","FellIn","RuthLived","LastPhase","LeftAt","Missed","Years","Good","Back","ChangeSeen","Broke","Speakers");
    /**
     * 0.4.826: a reader and the evening they are in. Nothing they did or saw on another evening comes into this one with them: it used to,
     * so that they were refused their first drink, and had "got Ruth out" on a night they never touched her. An account they had not finished
     * reading is kept as it was, and is theirs until this evening gives them another.
     */
    private static void meet(ServerPlayer p,CompoundTag own,CompoundTag t){
        int phase=t.getInt("Phase");
        if(!run(t).equals(own.getString("Run"))){
            if(own.getBoolean("Ready")&&!own.getBoolean("Completed")){write(p,own);own.putBoolean("Kept",true);}
            for(var key:TONIGHT)own.remove(key);for(int k=0;k<GUESTS;k++)own.remove("Guest"+k);
            own.putString("Run",run(t));own.putBoolean("Met",true);own.putInt("MetPhase",phase);
        }
        // Not here for any of it, and here now that it is over.
        if(phase>=BREACH&&own.getInt("LastPhase")<TRANSFORM)own.putBoolean("Missed",true);
    }
    /** Where LiteraryVignettes keeps a reader's account once it is written. Here it is written down before anything more is added to what
     *  it tells of, so that it never holds more than its ending does. */
    private static final String ACCOUNT="Original_Ending";
    private static void write(ServerPlayer p,CompoundTag own){
        if(own.getBoolean("Ready")&&!own.contains(ACCOUNT))own.put(ACCOUNT,LiteraryVignettes.mark(p,PLACE,"Ending",LiteraryTexts.ending(p,PLACE,own)).save(p.registryAccess()));
    }
    /** Whether a reader came in when it was already over, and did not so much as see him go: there is no account of it in them. */
    private static boolean missed(CompoundTag own){return own.getBoolean("Missed")&&!own.getBoolean("SawBreach");}
    /** It is over, somebody here missed it, and nobody else here has anything left to do or to read of it. */
    private static boolean again(List<ServerPlayer> group,CompoundTag t){
        if(t.getInt("Phase")!=AFTER)return false;boolean missed=false;
        for(var q:group){var own=own(q);if(own.getBoolean("Completed")||!run(t).equals(own.getString("Run")))continue;if(!missed(own))return false;missed=true;}
        return missed;
    }
    /** Whether an evening is going on at all: after two minutes empty there is none until somebody comes in. */
    static boolean running(MinecraftServer s){return world(s).contains("Base");}
    public static BlockPos account(){return ClubSite.ENDING;}

    // ------------------------------------------------------------------------------------------------ the evening going on
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){step(e.getServer());}
    /** December 12: a reader with an arm round someone lets go by using anything: a block, what is in their hand, or anyone but the
     *  one they hold (using them is the same thing, through talk). An empty hand on nothing comes from the client (GoodNightLetGoClient). */
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGH) public static void useBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p&&GoodNightPeople.letGo(p)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGH) public static void useItem(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e){
        if(e.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p&&GoodNightPeople.letGo(p)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGH) public static void useEntity(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e){
        if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p))return;var t=world(p.server);int held=GoodNightPeople.helping(t,p);if(held<0)return;
        if(e.getTarget() instanceof LiteraryActor a&&GoodNightPeople.is(a)&&a.phase()==held)return;
        if(GoodNightPeople.letGo(p)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}}
    /** 0.4.826: the receipt out of his jacket, opened. Taking the jacket is not reading it. */
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void opened(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e){
        var s=e.getItemStack();if(!(e.getEntity() instanceof ServerPlayer p)||!s.has(DataComponents.WRITTEN_BOOK_CONTENT)||!isClub(s))return;
        var own=own(p);if(own.getBoolean("Read")||!s.get(DataComponents.CUSTOM_DATA).copyTag().getString(ROUND_TAG).equals(own.getString("Run")))return;
        own.putBoolean("Read",true);save(p,own);
    }
    public static void step(MinecraftServer s){
        var t=world(s);GoodNightPeople.weigh(s,t);if(!t.contains("Base"))return;var b=BlockPos.of(t.getLong("Base"));
        var l=s.getLevel(NovelRooms.dimension(PLACE));if(l==null)return;var group=group(s,b);
        if(group.isEmpty()){stopDepartedMusic(s,t,group);int empty=t.getInt("Empty")+1;t.putInt("Empty",empty);
            if(empty>=RESET){world(s,SceneReset.due(l,area(b),t,()->reset(l,b,t))?new CompoundTag():t);return;}
            var d=daniel(l,b,t,false);if(d!=null){d.getNavigation().stop();d.setDeltaMovement(Vec3.ZERO);}
            world(s,t);return;}
        // 0.4.826: nothing goes on until the whole site is loaded, and everyone in it. A Daniel not there yet was taken for one who had gone,
        // and a reader who came back while he was going through the wall never saw him go.
        if(!SceneReset.readyForReaders(l,area(b)))return;
        // Put back before anyone plays on.
        if(SceneReset.pending(t)){reset(l,b,t);world(s,new CompoundTag());for(var q:group){standClear(l,b,q);var own=own(q);arrive(q,b,own);save(q,own);}return;}
        if(again(group,t)){t.putBoolean(SceneReset.PENDING,true);world(s,t);return;}
        run(t);t.putInt("Empty",0);
        int phase=t.getInt("Phase"),c=t.getInt("Clock")+1;t.putInt("Clock",c);t.putInt("Total",t.getInt("Total")+1);
        var d=daniel(l,b,t,true);
        switch(phase){
            case SOCIAL->social(l,b,t,group,d,c);
            case PRODROME->prodrome(l,b,t,group,d,c);
            case TRANSFORM->transform(l,b,t,group,d,c);
            case EUPHORIA->{GoodNightBeast.euphoria(l,b,t,group,d,c);evening(l,b,t,group,d,c);if(c>=EUPHORIA_LEN&&!GoodNightBeast.reaching(t))next(t,RAMPAGE);}
            case RAMPAGE->rampage(l,b,t,group,d,c);
            case BREACH->{GoodNightBeast.breach(l,b,t,group,d,c);GoodNightPeople.rampage(l,b,t,d==null?null:rel(d,b),group);guests(l,b,t,group);}
            case AFTER->after(l,b,t,group,d,c);
            default->{}
        }
        music(l,b,t,group);
        for(var q:group)reader(l,b,t,q,d!=null&&d.isRemoved()?null:d);
        world(s,t);
    }
    static void next(CompoundTag t,int phase){
        if(phase!=SOCIAL)t.remove("DanceNext");
        t.putInt("Phase",phase);t.putInt("Clock",0);t.putInt("Done",0);
    }
    /** Something in a phase that happens once: true the first time it is asked for. */
    static boolean once(CompoundTag t,int bit){int done=t.getInt("Done");if((done&(1<<bit))!=0)return false;t.putInt("Done",done|1<<bit);return true;}

    /** Daniel: the club's one Daniel, found, or made where the record last had him; any other Daniel is sent away. */
    static @Nullable DanielEntity daniel(ServerLevel l,BlockPos b,CompoundTag t,boolean make){
        DanielEntity found=null;
        for(var d:l.getEntitiesOfClass(DanielEntity.class,area(b))){if(found==null&&(t.getString("Daniel").isEmpty()||d.getStringUUID().equals(t.getString("Daniel"))))found=d;else if(found!=null||!t.getString("Daniel").isEmpty())d.discard();}
        if(found!=null){t.putString("Daniel",found.getStringUUID());return found;}
        if(!make||t.getBoolean("Gone"))return null;
        Vec3 at=t.contains("DX")?new Vec3(t.getDouble("DX"),0,t.getDouble("DZ")):ClubSite.FLOOR_MID.add(-.8,0,0);
        var pos=b.offset((int)Math.floor(at.x),0,(int)Math.floor(at.z));if(!Chunks.here(l,pos)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(pos)))return null;
        var d=GoodNightRegistry.DANIEL.get().create(l);if(d==null)return null;
        d.moveTo(b.getX()+at.x,b.getY(),b.getZ()+at.z,t.getFloat("DYaw"),0);
        int phase=t.getInt("Phase");
        if(phase>=EUPHORIA){d.form(t.getBoolean("Killed")?DanielEntity.DEAD:DanielEntity.BEAST);d.change(1);d.jacket(false);if(t.contains("DHealth"))d.setHealth(t.getFloat("DHealth"));
            d.mask(phase==EUPHORIA&&!t.getBoolean("Unmasked")&&!t.getBoolean("Killed"));}
        else if(phase==TRANSFORM){d.form(DanielEntity.CHANGING);d.jacket(false);d.mask(true);}
        else if(phase==PRODROME&&!"worn".equals(t.getString("Coat")))d.jacket(false);
        if(!l.addFreshEntity(d))return null;t.putString("Daniel",d.getStringUUID());return d;
    }
    /** Called from Daniel's own tick: a Daniel the club does not know is not kept. */
    public static void daniel(DanielEntity d){
        if(!(d.level() instanceof ServerLevel l)||d.tickCount%20!=0)return;var t=world(l.getServer());
        if(!t.contains("Base")||!t.getString("Daniel").isEmpty()&&!t.getString("Daniel").equals(d.getStringUUID())){if(t.contains("Base"))d.discard();return;}
        var b=BlockPos.of(t.getLong("Base"));t.putDouble("DX",d.getX()-b.getX());t.putDouble("DZ",d.getZ()-b.getZ());t.putFloat("DYaw",d.getYRot());t.putFloat("DHealth",d.getHealth());world(l.getServer(),t);
    }

    // ------------------------------------------------------------------------------------------------ the social
    static Vec3 floorSpot(CompoundTag t,int who){double a=t.getInt("Total")*.006+(who==0?0:Math.PI);return ClubSite.FLOOR_MID.add(Math.cos(a)*.7,0,Math.sin(a)*.7);}
    static void moveDaniel(DanielEntity d,BlockPos b,Vec3 to,double speed){var here=rel(d,b);if(Math.hypot(here.x-to.x,here.z-to.z)<.35){d.getNavigation().stop();return;}d.getNavigation().moveTo(b.getX()+to.x,b.getY(),b.getZ()+to.z,speed);}
    /** Daniel to his chair: walked to beside it, then the last step taken into it by hand, since his pathfinding will not end a walk
     *  inside a chair (the owner: "daniel gets stuck at his seat and refuses to sit, continues to dance"). True once he is in it. */
    static boolean seatDaniel(DanielEntity d,BlockPos b,Vec3 seat){
        var here=rel(d,b);double far=Math.hypot(here.x-seat.x,here.z-seat.z);
        if(far>1.6){moveDaniel(d,b,seat,.6);return false;}
        d.getNavigation().stop();if(far<.08)return true;
        double k=Math.min(1,.09/far);d.setPos(d.getX()+(seat.x-here.x)*k,d.getY(),d.getZ()+(seat.z-here.z)*k);d.setDeltaMovement(Vec3.ZERO);
        return far<.6;
    }
    /** The seated model overlaps the chair by design. Stand, step into the clear aisle north of it,
     * then use ordinary navigation. Starting a path inside the chair can strand him there. */
    static boolean leaveChair(ServerLevel l,BlockPos b,DanielEntity d){
        var seat=chairSeat(ClubSite.HIS_CHAIR);var here=rel(d,b);
        if(Math.abs(here.x-seat.x)>.65||here.z<seat.z-1.05||here.z>seat.z+.65)return true;
        var exit=seat.add(0,0,-1.15);
        d.getNavigation().stop();
        if(!roomFor(l,b,exit))return false;
        if(d.act()==DanielEntity.SIT||d.act()==DanielEntity.LAUGH||d.act()==DanielEntity.DRINK
                ||d.act()==DanielEntity.CATCH||d.act()==DanielEntity.COAT_OFF||d.act()==DanielEntity.SWEAT)
            d.act(DanielEntity.RISE);
        if(d.act()==DanielEntity.RISE&&d.actAge()<DanielEntity.RISE_TICKS)return false;
        d.act(DanielEntity.IDLE);
        faceDaniel(d,b,exit);
        var step=exit.subtract(here).multiply(1,0,1);double len=step.length();
        if(len<.06)return true;
        var next=here.add(step.scale(Math.min(.09,len)/len));
        // Only the short dismount uses authored steps, just as seating does. No jump to the floor.
        d.setPos(b.getX()+next.x,d.getY(),b.getZ()+next.z);d.setDeltaMovement(Vec3.ZERO);
        return false;
    }
    /** Return after the coat and seated glass-catching beats; dance only once on the floor. */
    static void returnToFloor(ServerLevel l,BlockPos b,CompoundTag t,DanielEntity d,@Nullable LiteraryActor ruth,boolean dancing,boolean withReader,int c){
        if(!leaveChair(l,b,d))return;
        boolean arrived=near(d,b,ClubSite.FLOOR_MID,1.35);
        if(!arrived){
            d.act(DanielEntity.IDLE);
            var here=rel(d,b);
            // First clear the table row into the central aisle, then walk north along it.
            var goal=here.z>-12.5&&Math.abs(here.x-ClubSite.AISLE.x)>.15
                ?new Vec3(ClubSite.AISLE.x,0,here.z):ClubSite.FLOOR_MID;
            var delta=goal.subtract(here).multiply(1,0,1);double length=delta.length();
            if(length>.01){
                var step=delta.scale(Math.min(.11,length)/length);
                if(l.noCollision(d,d.getBoundingBox().move(step))){
                    d.getNavigation().stop();faceDaniel(d,b,goal);
                    d.move(net.minecraft.world.entity.MoverType.SELF,step);return;
                }
            }
            // A blocked aisle is not permission to walk through furniture.
            moveDaniel(d,b,goal,1.0);return;
        }
        if(c>=760){d.getNavigation().stop();d.act(DanielEntity.BACK);return;}
        if(!dancing){d.getNavigation().stop();d.act(DanielEntity.IDLE);return;}
        if(!onFloor(d,b,floorSpot(t,0)))return;
        d.act(withReader?DanielEntity.DANCE:DanielEntity.PARTNER);
        if(!withReader&&ruth!=null)faceDaniel(d,b,GoodNightPeople.rel(ruth,b));
    }
    /** 0.4.826: whether he is at his place on the floor. The end of the way is walked by hand, as into his chair: his pathfinding calls a walk
     *  done a block short of where it was sent, and he stood there with his arms down while she danced. Once he dances he lets the place turn
     *  a step away from him before he follows it. */
    static boolean onFloor(DanielEntity d,BlockPos b,Vec3 spot){
        var step=spot.subtract(rel(d,b)).multiply(1,0,1);double far=step.length();
        if(far<(d.act()==DanielEntity.DANCE||d.act()==DanielEntity.PARTNER?.8:.35)){d.getNavigation().stop();return true;}
        d.act(DanielEntity.IDLE);
        if(far>2.5||!d.getNavigation().isDone())moveDaniel(d,b,spot,.7);
        else{faceDaniel(d,b,spot);d.move(net.minecraft.world.entity.MoverType.SELF,step.scale(Math.min(.09,far)/far));}
        return false;
    }
    static boolean near(DanielEntity d,BlockPos b,Vec3 to,double r){var here=rel(d,b);return Math.hypot(here.x-to.x,here.z-to.z)<r;}
    static void faceDaniel(DanielEntity d,BlockPos b,Vec3 to){var here=rel(d,b);float y=(float)(Math.atan2(to.z-here.z,to.x-here.x)*180/Math.PI)-90;d.setYRot(y);d.setYBodyRot(y);d.setYHeadRot(y);}
    static Vec3 chairSeat(BlockPos c){return new Vec3(c.getX()+.5,0,c.getZ()+.5);}
    private static void danceLine(ServerLevel l,BlockPos b,@Nullable DanielEntity d,String[] line){
        if(line[0].equals(GoodNightTexts.DANIEL)){
            if(d!=null)d.speaks(line[1],58);
        }else if(line[0].equals(GoodNightTexts.RUTH)){
            var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);
            if(ruth!=null)ruth.speaks(line[1],58);
        }
    }
    private static void danielLine(List<ServerPlayer> group,BlockPos b,Vec3 from,DanielEntity d,String line,int ticks){
        d.speaks(line,ticks);
        line(group,b,from,GoodNightTexts.DANIEL,line);
    }
    private static void danielReply(ServerPlayer p,DanielEntity d,String line){
        d.speaks(line,SpeechRhythm.MAX);
        say(p,GoodNightTexts.DANIEL,line);
    }
    static void social(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        evening(l,b,t,group,d,c);
        // 0.4.826: what they say to each other as they dance, a line every three seconds while the two of them are at it: a reader may have had
        // Ruth first. While one of them is a step away the next line waits; once somebody has come between them there is no more of it.
        var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);int told=t.getInt("FloorTold"),all=GoodNightTexts.FLOOR.length;boolean theirs=dancing(SOCIAL,c)&&t.getString("DancingWith").isEmpty();
        if(told>0&&told<all&&!theirs)t.putInt("FloorTold",all);
        else if(theirs&&(told==0?c>=200&&c<=400:told<all&&c>=t.getInt("FloorNext"))&&d!=null&&(d.act()==DanielEntity.DANCE||d.act()==DanielEntity.PARTNER)&&ruth!=null&&ruth.distanceTo(d)<2.5){
            var w=GoodNightTexts.FLOOR[told];danceLine(l,b,d,w);line(group,b,ClubSite.FLOOR_MID,w[0],w[1]);t.putInt("FloorTold",told+1);t.putInt("FloorNext",c+60);}
        // December 15: the middle of the evening. The bell rung behind the bar, and Daniel's toast to her and the room.
        if(c==700){var bar=GoodNightPeople.find(l,b,GoodNightPeople.BARMAN);if(bar!=null&&GoodNightPeople.state(t,GoodNightPeople.BARMAN)==GoodNightPeople.EVENING){
            sound(group,bar.position().add(0,1.5,0),SoundEvents.BELL_BLOCK,.8F,1.3F);bar.say(GoodNightTexts.BAR,GoodNightTexts.B_BELL);line(group,b,GoodNightPeople.rel(bar,b),GoodNightTexts.BAR,GoodNightTexts.B_BELL);}}
        if(c==760&&d!=null){danielLine(group,b,rel(d,b),d,GoodNightTexts.D_TOAST,SpeechRhythm.MAX);kept(group,b,rel(d,b),"Years");sound(group,d.position().add(0,1.6,0),GoodNightRegistry.LAUGH.get(),.9F,1F);}
        if(c==800)leave(t,GoodNightPeople.GUEST2);
        int turns=turnsAt(t);if(c>=turns&&!(c<turns+TALK_HOLD&&asked(l,b,group,d)))next(t,PRODROME);
    }
    /** 0.4.826: a reader has joined in, and the evening begins to run out from there. It used to be counted from when the doors opened, so
     *  that whoever looked round the room first had their first word to Ruth cut off by the turn. */
    static void joined(CompoundTag t){if(!t.getBoolean("Engaged")){t.putBoolean("Engaged",true);t.putInt("EngagedAt",t.getInt("Clock"));}}
    /** When the social is over, by its own clock. */
    static int turnsAt(CompoundTag t){return t.getBoolean("Engaged")?t.getInt("EngagedAt")+SOCIAL_ENGAGED:SOCIAL_MAX;}
    /** Whether Ruth, Daniel or the bartender is waiting for what a reader beside them will say. */
    private static boolean asked(ServerLevel l,BlockPos b,List<ServerPlayer> group,@Nullable DanielEntity d){
        for(var q:group)if(q.isAlive()&&(Talk.waiting(q,TALK_RUTH)&&beside(q,GoodNightPeople.find(l,b,GoodNightPeople.RUTH))||Talk.waiting(q,TALK_DANIEL)&&beside(q,d)
            ||Talk.waiting(q,TALK_BAR)&&beside(q,GoodNightPeople.find(l,b,GoodNightPeople.BARMAN))))return true;
        return false;
    }
    private static boolean beside(ServerPlayer q,@Nullable net.minecraft.world.entity.Entity who){return who!=null&&who.isAlive()&&who.level()==q.level()&&who.distanceTo(q)<=TALK_REACH;}
    /** Daniel and Ruth through the evening and the turn, the bartender at the bar, the guests: where each is and what each does. */
    static void evening(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        int phase=t.getInt("Phase");
        var ruth=GoodNightPeople.ensure(l,b,t,GoodNightPeople.RUTH,ClubSite.FLOOR_MID.add(.8,0,0));
        var bar=GoodNightPeople.ensure(l,b,t,GoodNightPeople.BARMAN,ClubSite.BEHIND_BAR);
        boolean dancing=dancing(phase,c);
        // Release a departed partner before checking the next turn, even if the first song had time left.
        ServerPlayer partner=null;
        if(t.getInt("DanceUntil")>t.getInt("Total")){
            for(var q:group)if(q.getStringUUID().equals(t.getString("DancingWith"))){partner=q;break;}
        }
        if(partner==null)t.remove("DancingWith");
        if(phase==SOCIAL&&!t.getString("DanceNext").isEmpty()){
            ServerPlayer waiting=null;
            for(var q:group)if(q.getStringUUID().equals(t.getString("DanceNext"))){waiting=q;break;}
            if(waiting==null||!waiting.isAlive())t.remove("DanceNext");
            else if(partner==null&&ruth!=null&&GoodNightPeople.state(t,GoodNightPeople.RUTH)==GoodNightPeople.EVENING){
                t.remove("DanceNext");
                if(waiting.distanceTo(ruth)<=TALK_REACH*2){
                    partner=waiting;
                    ruth.say(GoodNightTexts.RUTH,GoodNightTexts.R_YES);
                    danceWith(t,waiting);
                }
            }
        }
        boolean withReader=partner!=null;
        if(withReader&&ruth!=null&&phase<=PRODROME){int left=t.getInt("DanceUntil")-t.getInt("Total");
            if(left==DANCE_LEN-40)cue(partner,GoodNightTexts.DANCE_STEPS);
            if(left==DANCE_LEN/2){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.R_MID);say(partner,GoodNightTexts.RUTH,GoodNightTexts.R_MID);}
            if(left==60)cue(partner,GoodNightTexts.DANCE_TURN);}
        if(d!=null&&phase<=PRODROME){
            if(phase==PRODROME&&c>=300&&!"worn".equals(t.getString("Coat")))returnToFloor(l,b,t,d,ruth,dancing,withReader,c);
            else if(phase==SOCIAL&&dancing&&!withReader){if(leaveChair(l,b,d)&&onFloor(d,b,floorSpot(t,0))){d.act(c%400<200?DanielEntity.DANCE:DanielEntity.PARTNER);if(ruth!=null)faceDaniel(d,b,GoodNightPeople.rel(ruth,b));}}
            else {
                var seat=chairSeat(ClubSite.HIS_CHAIR);
                if(!near(d,b,seat,1.6))d.act(DanielEntity.IDLE);
                if(seatDaniel(d,b,seat)){faceDaniel(d,b,chairSeat(ClubSite.HER_CHAIR));int beat=t.getInt("Total")%260;
                    if(phase==SOCIAL){d.act(beat<50?DanielEntity.LAUGH:beat>200&&beat<240?DanielEntity.DRINK:DanielEntity.SIT);
                        if(beat==1&&l.random.nextInt(2)==0)sound(group,d.position().add(0,1.6,0),GoodNightRegistry.LAUGH.get(),.9F,1F);
                        if(withReader&&beat==100)danielLine(group,b,rel(d,b),d,GoodNightTexts.R_WATCH,SpeechRhythm.MAX);}}
            }
        }
        if(ruth!=null&&phase<=PRODROME&&GoodNightPeople.state(t,GoodNightPeople.RUTH)==GoodNightPeople.EVENING){
            if(withReader){var pr=rel(partner,b);var ahead=partner.getLookAngle().multiply(1,0,1).normalize().scale(1.1);var spot=new Vec3(pr.x,0,pr.z).add(ahead);
                // In front of them if there is room for her there, behind them if not; and if neither, where she is.
                if(!roomFor(l,b,spot))spot=new Vec3(pr.x,0,pr.z).subtract(ahead);if(!roomFor(l,b,spot))spot=rel(ruth,b);
                if(GoodNightPeople.walk(l,b,ruth,spot,GoodNightPeople.WALK,GoodNightPeople.PARTNER))GoodNightPeople.face(ruth,b,new Vec3(pr.x,0,pr.z));}
            else if(dancing&&d!=null){var spot=floorSpot(t,1);if(GoodNightPeople.walk(l,b,ruth,spot,GoodNightPeople.WALK,GoodNightPeople.PARTNER))GoodNightPeople.face(ruth,b,rel(d,b));}
            else{var seat=chairSeat(ClubSite.HER_CHAIR);if(GoodNightPeople.walk(l,b,ruth,seat,GoodNightPeople.WALK,GoodNightPeople.SIT)){GoodNightPeople.face(ruth,b,chairSeat(ClubSite.HIS_CHAIR));ruth.gesture(GoodNightPeople.SIT);}}
            GoodNightPeople.remember(t,GoodNightPeople.RUTH,ruth,b);
        }
        if(bar!=null&&GoodNightPeople.state(t,GoodNightPeople.BARMAN)==GoodNightPeople.EVENING&&phase<=PRODROME){
            boolean counting=phase==PRODROME&&c>=100&&c<220;var spot=counting?new Vec3(-10.5,0,-12):new Vec3(-10.5,0,-18+Math.sin(t.getInt("Total")*.01)*5);
            if(GoodNightPeople.walk(l,b,bar,spot,.04,counting?GoodNightPeople.COUNT:GoodNightPeople.WIPE))GoodNightPeople.face(bar,b,new Vec3(-8,0,spot.z));
            GoodNightPeople.remember(t,GoodNightPeople.BARMAN,bar,b);
        }
        guests(l,b,t,group);
    }
    /** The guests: two at a table, one at the end of the bar; when they go, they take their coats from the alcove and go out the front.
     *  December 8 (the owner: more people, for the feel of the place): a couple at the next table who get up and dance on the floor's west
     *  side whenever the music is on, a regular at the bar by the other drinker, and a man alone at a table. They are still there when
     *  it starts, and run with the rest. */
    static final Vec3[] GUEST_SEATS={new Vec3(-3.5,0,-9.5),new Vec3(-1.5,0,-9.5),new Vec3(-8.2,0,-9.6),new Vec3(-3.5,0,-6.5),new Vec3(-1.5,0,-6.5),new Vec3(-7.6,0,-12.4),new Vec3(1.5,0,-6.5)};
    static final int GUESTS=GUEST_SEATS.length;
    /** Where each, at their place, looks. */
    static final Vec3[] GUEST_LOOKS={GUEST_SEATS[1],GUEST_SEATS[0],new Vec3(-9,0,-14),GUEST_SEATS[4],GUEST_SEATS[3],new Vec3(-10.5,0,-12.4),new Vec3(2.5,0,-6.5)};
    /** Whether a guest sits at their place (in a chair) or stands at it. */
    static boolean seated(int k){return k!=2&&k!=5;}
    /** Whether somebody has this chair: whoever is in it, or, until the turn has come, whoever will be back to it from the floor. */
    public static boolean taken(ServerPlayer p,BlockPos pos){
        if(!p.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(pos),e->(e instanceof LiteraryActor||e instanceof DanielEntity)&&e.isAlive()&&e.blockPosition().equals(pos)).isEmpty())return true;
        var b=base(p);if(b==null)return false;var t=world(p.server);int phase=t.getInt("Phase");if(phase<SOCIAL||phase>PRODROME)return false;
        var c=pos.subtract(b);boolean theirs=c.equals(ClubSite.HIS_CHAIR)||c.equals(ClubSite.HER_CHAIR);
        for(int k=0;k<GUESTS&&!theirs;k++)theirs=seated(k)&&c.equals(BlockPos.containing(GUEST_SEATS[k]))&&GoodNightPeople.alive(t,GoodNightPeople.GUEST0+k)&&!GoodNightPeople.rec(t,GoodNightPeople.GUEST0+k).getBoolean("Leaving");
        if(theirs)cue(p,GoodNightTexts.TAKEN);return theirs;
    }
    /** The couple who dance. */
    static boolean dancer(int k){return k==3||k==4;}
    /** The music is on and people are dancing: through the first of the evening, and again before the turn. */
    static boolean dancing(int phase,int c){return phase==SOCIAL&&c<600||phase==PRODROME&&c>=420&&c<900;}
    /** Where one of the couple dances: turning slowly about each other on the west of the floor. */
    static Vec3 coupleSpot(CompoundTag t,int k){double a=t.getInt("Total")*.008+(k==3?0:Math.PI);return ClubSite.FLOOR_W.add(Math.cos(a)*.45,0,Math.sin(a)*.45);}
    static void guests(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        boolean music=dancing(t.getInt("Phase"),t.getInt("Clock"));
        var dn=daniel(l,b,t,false);Vec3 him=dn==null?null:rel(dn,b);
        for(int k=0;k<GUESTS;k++){int phase=GoodNightPeople.GUEST0+k;int s=GoodNightPeople.state(t,phase);if(s==GoodNightPeople.GONE)continue;
            var a=GoodNightPeople.ensure(l,b,t,phase,GUEST_SEATS[k]);if(a==null)continue;var r=GoodNightPeople.rec(t,phase);
            // Killed: left lying where they fell.
            if(s==GoodNightPeople.DEAD){a.gesture(GoodNightPeople.FALLEN);continue;}
            // Stayed: hiding from him until he is gone.
            if(r.getBoolean("Stay")){GoodNightPeople.hiding(l,b,t,phase,a,him);continue;}
            if(r.getBoolean("Leaving")){
                if(!r.getBoolean("Coat")){if(GoodNightPeople.walk(l,b,a,ClubSite.ALCOVE,GoodNightPeople.WALK,GoodNightPeople.STAND)){r.putBoolean("Coat",true);GoodNightPeople.rec(t,phase,r);
                    if(k<2&&GoodNightPeople.rec(t,GoodNightPeople.GUEST0+1-k).getBoolean("Coat"))l.setBlock(b.offset(ClubSite.HOOKS),ClubBlock.of(ClubBlock.Kind.HOOKS,Direction.NORTH,1),3);}}
                else if(GoodNightPeople.walk(l,b,a,new Vec3(.5,0,-.6),r.getBoolean("Fleeing")?GoodNightPeople.HURRY:GoodNightPeople.WALK,GoodNightPeople.STAND)){a.discard();GoodNightPeople.state(t,phase,GoodNightPeople.GONE);continue;}
            } else if(dancer(k)&&music){var spot=coupleSpot(t,k);if(GoodNightPeople.walk(l,b,a,spot,GoodNightPeople.WALK,GoodNightPeople.PARTNER))GoodNightPeople.face(a,b,coupleSpot(t,7-k));}
            else {var seat=GUEST_SEATS[k];if(GoodNightPeople.walk(l,b,a,seat,GoodNightPeople.WALK,seated(k)?GoodNightPeople.SIT:GoodNightPeople.STAND))GoodNightPeople.face(a,b,GUEST_LOOKS[k]);}
            GoodNightPeople.remember(t,phase,a,b);
        }
    }
    static void leave(CompoundTag t,int phase){var r=GoodNightPeople.rec(t,phase);r.putBoolean("Leaving",true);GoodNightPeople.rec(t,phase,r);}

    // ------------------------------------------------------------------------------------------------ the turn
    static void prodrome(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        evening(l,b,t,group,d,c);var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);var bar=GoodNightPeople.find(l,b,GoodNightPeople.BARMAN);
        if(d==null)return;var dr=rel(d,b);
        if(c>5&&near(d,b,chairSeat(ClubSite.HIS_CHAIR),1.2)&&(c<300||"worn".equals(t.getString("Coat")))){
            // His hands change tasks at the table. He stays seated until the walk back.
            if(c<30){
                d.act(DanielEntity.SWEAT);
                if(once(t,1))danielLine(group,b,dr,d,GoodNightTexts.HOT,SpeechRhythm.MAX);
            }else if("worn".equals(t.getString("Coat"))||c<50)d.act(DanielEntity.COAT_OFF);
            else if(c<264)d.act(DanielEntity.SIT);
            // On a late arrival let him reach back before the coat moves to the chair.
            if(c>=40&&"worn".equals(t.getString("Coat"))&&d.actAge()>=9&&once(t,0)){d.jacket(false);t.putString("Coat","chair");groupStage(t,ClubSite.HIS_CHAIR_GROUP,0);
                l.setBlock(b.offset(ClubSite.HIS_CHAIR),ClubBlock.of(ClubBlock.Kind.CHAIR,Direction.EAST,1),3);sound(group,d.position(),SoundEvents.ARMOR_EQUIP_LEATHER.value(),.6F,.9F);}
            if(c==100&&bar!=null)sound(group,bar.position().add(0,1,0),GoodNightRegistry.TILL.get(),.8F,1F);
            if(c>=120&&c<200)faceDaniel(d,b,new Vec3(-10.5,0,-12));
            if(c==130)danielLine(group,b,dr,d,GoodNightTexts.COUNTING,28);
            if(c==160)danielLine(group,b,dr,d,GoodNightTexts.SHORT,28);
            if(c==190&&bar!=null){bar.say(GoodNightTexts.BAR,GoodNightTexts.HOW);line(group,b,GoodNightPeople.rel(bar,b),GoodNightTexts.BAR,GoodNightTexts.HOW);}
            // A glass goes off the edge of the table, and he has it before it is halfway down.
            if(c==262){var at=at(b,new Vec3(2.9,.9,-10.4));l.sendParticles(ParticleTypes.SPLASH,at.x,at.y,at.z,4,.05,.05,.05,.01);sound(group,at,SoundEvents.GLASS_HIT,.5F,1.6F);}
            if(c>=264&&c<300&&!"worn".equals(t.getString("Coat")))d.act(DanielEntity.CATCH);
            if(c==292&&ruth!=null){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.CAUGHT);line(group,b,GoodNightPeople.rel(ruth,b),GoodNightTexts.RUTH,GoodNightTexts.CAUGHT);}
        }
        if(c==300){leave(t,GoodNightPeople.GUEST0);leave(t,GoodNightPeople.GUEST1);}
        // His shoulders, fingers and jaw begin to move on their own: the change's first twitches.
        if(c>=350)d.change(Math.min(.08F,(c-350)/5000F));
        // Don't begin the dance dialogue while he is still making his way back.
        // A brief obstruction delays the script, not the physical walk.
        if(c==519&&!near(d,b,ClubSite.FLOOR_MID,1.35)&&t.getInt("FloorWait")<400){
            t.putInt("FloorWait",t.getInt("FloorWait")+1);t.putInt("Clock",518);return;
        }
        if(c>=520&&c<=700&&(c-520)%60==0){var w=GoodNightTexts.GOOD[(c-520)/60];line(group,b,dr,w[0],w[1]);if(w[0].equals(GoodNightTexts.RUTH)&&ruth!=null)ruth.say(w[0],w[1]);danceLine(l,b,d,w);if(c==640)kept(group,b,dr,"Good");}
        if(c>=760&&near(d,b,ClubSite.FLOOR_MID,2)){d.getNavigation().stop();d.act(DanielEntity.BACK);if(ruth!=null){ruth.gesture(GoodNightPeople.REACH);}}
        if(c==820){danielLine(group,b,dr,d,GoodNightTexts.BACK,SpeechRhythm.MAX);kept(group,b,dr,"Back");}
        if(c>=PRODROME_LEN){next(t,TRANSFORM);d.form(DanielEntity.CHANGING);d.act(DanielEntity.CHANGE);d.mask(true);sound(group,d.position().add(0,1,0),GoodNightRegistry.CHANGE.get(),1.4F,1F);}
    }

    // ------------------------------------------------------------------------------------------------ the change
    /** How far the change has gone at a point in it: it comes in surges with held breaths between. */
    public static float progress(int c){
        double u=c/(double)TRANSFORM_LEN;double[][] keys={{0,.08},{.15,.2},{.3,.3},{.55,.6},{.62,.62},{.8,.9},{1,1}};
        for(int i=1;i<keys.length;i++)if(u<=keys[i][0]){double k=(u-keys[i-1][0])/(keys[i][0]-keys[i-1][0]);k=k*k*(3-2*k);return (float)(keys[i-1][1]+(keys[i][1]-keys[i-1][1])*k);}
        return 1;
    }
    static void transform(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        guests(l,b,t,group);var ruth=GoodNightPeople.ensure(l,b,t,GoodNightPeople.RUTH,ClubSite.FLOOR_MID);var bar=GoodNightPeople.ensure(l,b,t,GoodNightPeople.BARMAN,ClubSite.BEHIND_BAR);
        if(d==null)return;d.form(DanielEntity.CHANGING);d.act(DanielEntity.CHANGE);d.jacket(false);d.change(progress(c));var dr=rel(d,b);
        // He staggers to the stage and goes down against it.
        var brace=new Vec3(.5,0,-21.6);if(c<TRANSFORM_LEN*.38)moveDaniel(d,b,brace,.35);else{d.getNavigation().stop();faceDaniel(d,b,new Vec3(.5,0,-12));}
        if(c==(int)(TRANSFORM_LEN*.72)&&once(t,1)){GoodNightBeast.smash(l,b,t,group,ClubSite.STAGE_GROUP);}
        // Blood: a gout of it as each bone goes, and all through the skin coming away it runs off him; a pool of it where he goes down.
        float pr=progress(c),was=progress(Math.max(0,c-1));
        for(float at:new float[]{.18F,.31F,.42F,.54F})if(was<at&&pr>=at)bleed(l,d,16);
        if(pr>.2F&&pr<.85F&&c%3==0)bleed(l,d,2);
        if(pr>=.55F&&!t.getBoolean("Pool")){t.putBoolean("Pool",true);blood(l,d.position(),DanielFace.POOL);}
        if(c==60)line(group,b,dr,GoodNightTexts.DANIEL,GoodNightTexts.FINE);
        if(c%70==20&&c<TRANSFORM_LEN*.7)sound(group,d.position().add(0,1.6,0),GoodNightRegistry.LAUGH.get(),1F,1F-c/(float)TRANSFORM_LEN*.35F);
        if(ruth!=null&&GoodNightPeople.state(t,GoodNightPeople.RUTH)==GoodNightPeople.EVENING){
            var near=dr.add(1.6,0,1.2);
            if(c<TRANSFORM_LEN*.55){if(GoodNightPeople.walk(l,b,ruth,near,GoodNightPeople.WALK,GoodNightPeople.REACH))GoodNightPeople.face(ruth,b,dr);}
            else{if(GoodNightPeople.walk(l,b,ruth,dr.add(4,0,5),GoodNightPeople.HURRY,GoodNightPeople.COWER))GoodNightPeople.face(ruth,b,dr);}
            if(c==180){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.LOOK);line(group,b,GoodNightPeople.rel(ruth,b),GoodNightTexts.RUTH,GoodNightTexts.LOOK);}
            GoodNightPeople.remember(t,GoodNightPeople.RUTH,ruth,b);
        }
        if(bar!=null&&GoodNightPeople.state(t,GoodNightPeople.BARMAN)==GoodNightPeople.EVENING){
            if(c>=240){if(GoodNightPeople.walk(l,b,bar,ClubSite.BAR_GAP.add(1.5,0,-2),GoodNightPeople.WALK,GoodNightPeople.STAND))GoodNightPeople.face(bar,b,dr);}
            if(c==280){bar.say(GoodNightTexts.BAR,GoodNightTexts.AMBULANCE);line(group,b,GoodNightPeople.rel(bar,b),GoodNightTexts.BAR,GoodNightTexts.AMBULANCE);}
            GoodNightPeople.remember(t,GoodNightPeople.BARMAN,bar,b);
        }
        // Everyone runs, but for the ones who freeze where they are and stay (GoodNightPeople.STAYING): something else in the room for him.
        if(c==300)for(int k=0;k<GUESTS;k++){int ph=GoodNightPeople.GUEST0+k;if(GoodNightPeople.state(t,ph)!=GoodNightPeople.GONE){var r=GoodNightPeople.rec(t,ph);
            if(GoodNightPeople.staying(ph)&&!r.getBoolean("Leaving")){r.putBoolean("Stay",true);r.putInt("State",GoodNightPeople.HIDING);}
            else{r.putBoolean("Leaving",true);r.putBoolean("Coat",true);r.putBoolean("Fleeing",true);}GoodNightPeople.rec(t,ph,r);}}
        if(c>=TRANSFORM_LEN){d.form(DanielEntity.BEAST);d.change(1);d.setHealth(d.getMaxHealth());stopMusic(group,true);
            // The man's face came through it whole and sits on his muzzle. He will fling it off or swallow it: the server's choice, kept, so
            // every reader sees the one he made (GoodNightBeast.unmask).
            if(t.getInt("Unmask")==0)t.putInt("Unmask",l.random.nextBoolean()?GoodNightBeast.SLING:GoodNightBeast.SWALLOW);
            d.mask(true);d.act(t.getInt("Unmask")==GoodNightBeast.SLING?DanielEntity.UNMASK_SLING:DanielEntity.UNMASK_SWALLOW);next(t,EUPHORIA);}
    }
    /** Blood coming off him somewhere on his body: a mist of it and drops that fall. */
    static void bleed(ServerLevel l,DanielEntity d,int n){
        var r=d.getRandom();var at=d.position().add((r.nextDouble()-.5)*.6,.4+r.nextDouble()*1.8,(r.nextDouble()-.5)*.6);
        l.sendParticles(DanielFace.MIST,at.x,at.y,at.z,n,.12,.12,.12,.04);l.sendParticles(DanielFace.DROPS,at.x,at.y,at.z,Math.max(1,n/2),.08,.08,.08,.06);
    }
    /** Blood left lying on the floor at a place (DanielFace.POOL), or anything else DanielFace can be, stuck there from the start. */
    static void blood(ServerLevel l,Vec3 at,int kind){
        var f=GoodNightRegistry.FACE.get().create(l);if(f==null)return;
        f.kind(kind);f.moveTo(at.x,Math.floor(at.y+.01)+.03,at.z,0,0);f.stick(Direction.UP,l.random.nextFloat()*360);l.addFreshEntity(f);
    }
    /** A face or a pool of blood (DanielFace) is the club's: it is kept while the club stands and its evening runs. */
    static boolean keep(DanielFace f){
        if(!(f.level() instanceof ServerLevel l))return true;var t=world(l.getServer());
        return t.contains("Base")&&t.getInt("Phase")!=0&&area(BlockPos.of(t.getLong("Base"))).contains(f.position());
    }

    // ------------------------------------------------------------------------------------------------ the rampage
    static void rampage(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        guests(l,b,t,group);if(d!=null&&d.masked())GoodNightBeast.letGo(l,b,t,group,d,GoodNightBeast.SWALLOW);
        var bar=GoodNightPeople.find(l,b,GoodNightPeople.BARMAN);var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);
        // The bartender tries to calm him, and is knocked across the bar.
        if(d!=null&&bar!=null&&!t.getBoolean("Knocked")&&GoodNightPeople.state(t,GoodNightPeople.BARMAN)==GoodNightPeople.EVENING){
            var dr=rel(d,b);var toward=dr.add(GoodNightPeople.rel(bar,b).subtract(dr).multiply(1,0,1).normalize().scale(2));
            if(c==2){bar.say(GoodNightTexts.BAR,GoodNightTexts.CALM);line(group,b,GoodNightPeople.rel(bar,b),GoodNightTexts.BAR,GoodNightTexts.CALM);}
            boolean there=GoodNightPeople.walk(l,b,bar,new Vec3(toward.x,0,toward.z),GoodNightPeople.WALK,GoodNightPeople.REACH);
            d.getNavigation().stop();faceDaniel(d,b,GoodNightPeople.rel(bar,b));d.act(DanielEntity.STAND);
            if(there||c>=140){t.putBoolean("Knocked",true);d.act(DanielEntity.SWEEP);sound(group,d.position(),GoodNightRegistry.SNARL.get(),1.2F,1F);sound(group,bar.position(),GoodNightRegistry.SMASH.get(),1F,1.1F);
                var r=GoodNightPeople.rec(t,GoodNightPeople.BARMAN);r.putBoolean("Hurt",true);r.putBoolean("Down",true);r.putLong("DownAt",l.getGameTime());r.putInt("State",GoodNightPeople.HURT);GoodNightPeople.rec(t,GoodNightPeople.BARMAN,r);
                GoodNightPeople.stand(bar,b,new Vec3(-10.5,0,-14.5),90,GoodNightPeople.SLUMP);GoodNightPeople.remember(t,GoodNightPeople.BARMAN,bar,b);
                l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.DARK_OAK_PLANKS.defaultBlockState()),b.getX()-9,b.getY()+1.2,b.getZ()-14.5,20,.4,.3,.4,.15);
                t.putInt("CallAt",c+24);}
            return;
        }
        if(!t.getBoolean("Knocked")){t.putBoolean("Knocked",true);t.putInt("CallAt",c+4);}
        if(c==t.getInt("CallAt")&&ruth!=null&&GoodNightPeople.alive(t,GoodNightPeople.RUTH)){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.CALLS);line(group,b,GoodNightPeople.rel(ruth,b),GoodNightTexts.RUTH,GoodNightTexts.CALLS);
            if(d!=null){d.mind=GoodNightBeast.RECOGNIZE;d.mindTicks=0;d.target=null;d.recognizeCooldown=0;t.putString("Known","ruth");}
            if(GoodNightPeople.state(t,GoodNightPeople.RUTH)==GoodNightPeople.EVENING)GoodNightPeople.state(t,GoodNightPeople.RUTH,GoodNightPeople.HIDING);}
        if(GoodNightPeople.state(t,GoodNightPeople.RUTH)==GoodNightPeople.EVENING&&c>t.getInt("CallAt")+5)GoodNightPeople.state(t,GoodNightPeople.RUTH,GoodNightPeople.HIDING);
        if(d!=null&&d.beast())GoodNightBeast.rampage(l,b,t,group,d,c);
        GoodNightPeople.rampage(l,b,t,d==null?null:rel(d,b),group);
        // He has had long enough: he makes for the wall.
        if(d!=null&&d.beast()&&GoodNightBeast.breachDue(t,d,c))next(t,BREACH);
    }

    // ------------------------------------------------------------------------------------------------ after
    static void after(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group,@Nullable DanielEntity d,int c){
        GoodNightPeople.rampage(l,b,t,null,group);
        // Those who hid and lived come out once it is quiet, and go, quickly, by the front.
        for(int ph:GoodNightPeople.STAYING)if(GoodNightPeople.stayed(t,ph)){var r=GoodNightPeople.rec(t,ph);r.remove("Stay");r.putInt("State",GoodNightPeople.EVENING);r.putBoolean("Leaving",true);r.putBoolean("Coat",true);r.putBoolean("Fleeing",true);GoodNightPeople.rec(t,ph,r);}
        guests(l,b,t,group);
        var ruth=GoodNightPeople.find(l,b,GoodNightPeople.RUTH);if(ruth==null||!GoodNightPeople.alive(t,GoodNightPeople.RUTH))return;
        var r=GoodNightPeople.rec(t,GoodNightPeople.RUTH);if(r.hasUUID("Helper"))return;
        boolean killed=t.getBoolean("Killed");
        if(killed&&d!=null){var by=rel(d,b).add(.9,0,.9);if(GoodNightPeople.walk(l,b,ruth,new Vec3(by.x,0,by.z),GoodNightPeople.WALK,GoodNightPeople.KNEEL)){ruth.gesture(GoodNightPeople.KNEEL);GoodNightPeople.face(ruth,b,rel(d,b));}}
        else if(!killed){
            var edge=new Vec3(13.6,0,-20.5);
            if(GoodNightPeople.walk(l,b,ruth,edge,GoodNightPeople.WALK,"ruth".equals(t.getString("Coat"))?GoodNightPeople.COAT:GoodNightPeople.STAND)){GoodNightPeople.face(ruth,b,new Vec3(30,0,-20.5));
                int at=t.getInt("AtEdge")+1;t.putInt("AtEdge",at);
                if(at==40){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.DANNY);line(group,b,edge,GoodNightTexts.RUTH,GoodNightTexts.DANNY);}
                if(at==140&&coatHere(t)){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.COAT_LINE);line(group,b,edge,GoodNightTexts.RUTH,GoodNightTexts.COAT_LINE);
                    for(var q:group)if(q.position().distanceTo(at(b,edge))<16){var own=own(q);own.putBoolean("RuthCoat",true);save(q,own);}}}
        }
        GoodNightPeople.remember(t,GoodNightPeople.RUTH,ruth,b);
    }
    /** Room for a person standing at a place: nothing solid where their body would be. */
    static boolean roomFor(ServerLevel l,BlockPos b,Vec3 r){
        var at=at(b,r);var box=new net.minecraft.world.phys.AABB(at.x-.32,at.y+.05,at.z-.32,at.x+.32,at.y+1.8,at.z+.32);
        return !l.getBlockCollisions(null,box).iterator().hasNext();
    }
    /** The jacket is still in the club: over his chair, on the floor, or given to Ruth. */
    static boolean coatHere(CompoundTag t){var c=t.getString("Coat");return c.equals("chair")||c.equals("floor")||c.equals("ruth");}

    // ------------------------------------------------------------------------------------------------ the music
    /** Every speaker still whole plays the phrase again at each phrase's start: the dance hall's music before the change, its heavier turn
     *  after it, nothing once the breach is made. A smashed speaker plays nothing, for everyone, from the moment it is smashed. */
    static void music(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int phase=t.getInt("Phase");
        boolean hall=phase<=TRANSFORM,heavy=phase==RAMPAGE||phase==EUPHORIA&&t.getInt("Clock")>=GoodNightBeast.ROAR_AT;
        stopDepartedMusic(l.getServer(),t,group);
        if(phase>=BREACH||!hall&&!heavy){if(t.contains("Music")){stopMusic(group,true);stopMusic(group,false);}t.remove("Music");return;}
        // Each reader's own loop, from when they came in (or the music turned): the tune is long, and nobody should stand in a silent
        // room waiting for somebody else's loop to come round. It plays to each of them alone, so their loops need not agree.
        int total=t.getInt("Total"),len=hall?HALL_PHRASE:PHRASE;var m=t.getCompound("Music");
        for(var id:new ArrayList<>(m.getAllKeys()))if(group.stream().noneMatch(q->q.getStringUUID().equals(id)))m.remove(id);
        float volume=phase==PRODROME&&t.getInt("Clock")>=420||phase==TRANSFORM?1.5F:1.1F;
        for(var q:group){var c=m.getCompound(q.getStringUUID());
            boolean fresh=!m.contains(q.getStringUUID())||c.getBoolean("Hall")!=hall||total<c.getInt("Start");
            if(!fresh&&(total-c.getInt("Start"))%len!=0)continue;
            if(fresh){c=new CompoundTag();c.putBoolean("Hall",hall);c.putInt("Start",total);}
            c.putInt("Plays",c.getInt("Plays")+1);m.put(q.getStringUUID(),c);
            // Each speaker plays its own copy of the phrase, so that one smashed can be stopped without stopping the rest.
            for(int k=0;k<ClubSite.SPEAKERS.length;k++){int g=ClubSite.SPEAKERS[k];if(broken(t,g))continue;var at=Vec3.atCenterOf(b.offset(ClubSite.GROUPS.get(g).at()).above());
                if(q.position().distanceTo(at)<48)heard(q,at,GoodNightRegistry.music(k,hall),SoundSource.RECORDS,volume,1F);}}
        t.put("Music",m);
    }
    /** A reader who leaves should not carry a record of the club music into the next room. */
    static void stopDepartedMusic(MinecraftServer s,CompoundTag t,List<ServerPlayer> group){
        var m=t.getCompound("Music");
        for(var id:new ArrayList<>(m.getAllKeys()))if(group.stream().noneMatch(q->q.getStringUUID().equals(id))){
            var q=s.getPlayerList().getPlayer(UUID.fromString(id));if(q!=null){stopMusic(List.of(q),true);stopMusic(List.of(q),false);}m.remove(id);
        }
        if(t.contains("Music"))t.put("Music",m);
    }
    /** How many times the music has begun for a reader since it last began fresh for them. */
    public static int plays(CompoundTag t,ServerPlayer q){return t.getCompound("Music").getCompound(q.getStringUUID()).getInt("Plays");}
    /** All the music, from every speaker: the hall's or its heavier turn. */
    static void stopMusic(List<ServerPlayer> group,boolean hall){for(int k=0;k<ClubSite.SPEAKERS.length;k++)stop(group,GoodNightRegistry.music(k,hall));}
    static void stop(List<ServerPlayer> group,SoundEvent s){for(var q:group)q.connection.send(new ClientboundStopSoundPacket(s.getLocation(),SoundSource.RECORDS));}
    /** A speaker smashed: it alone goes quiet; the ones still whole go on where they were in the phrase. */
    static void speakerGone(CompoundTag t,List<ServerPlayer> group,int g){
        for(int k=0;k<ClubSite.SPEAKERS.length;k++)if(ClubSite.SPEAKERS[k]==g){stop(group,GoodNightRegistry.music(k,true));stop(group,GoodNightRegistry.music(k,false));}}
    /** Test hook: how many speakers are still whole. */
    public static int speakers(CompoundTag t){int n=0;for(int g:ClubSite.SPEAKERS)if(!broken(t,g))n++;return n;}

    // ------------------------------------------------------------------------------------------------ noise
    /** A noise in the room, heard by him within its reach: a crate dragged, pans going over, someone calling, someone running. */
    public static void noise(ServerLevel l,BlockPos b,CompoundTag t,Vec3 r,double reach){
        var d=daniel(l,b,t,false);
        if(d!=null&&d.beast()&&rel(d,b).distanceTo(new Vec3(r.x,0,r.z))<=reach){d.heard=new Vec3(r.x,0,r.z);d.heardTicks=120;}
    }

    /** A reader killed in the club: whoever they had an arm round is let go at once, and Ruth's dance with them is over, even with
     *  nobody else left to keep the evening going. */
    @SubscribeEvent public static void died(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.level().dimension()!=NovelRooms.dimension(PLACE))return;
        var t=world(p.server);if(!t.contains("Base"))return;boolean changed=false;
        for(int who:new int[]{GoodNightPeople.RUTH,GoodNightPeople.BARMAN})if(p.getUUID().equals(GoodNightPeople.helper(t,who))){var r=GoodNightPeople.rec(t,who);r.remove("Helper");GoodNightPeople.rec(t,who,r);changed=true;}
        if(t.getString("DancingWith").equals(p.getStringUUID())){t.remove("DancingWith");changed=true;}
        if(t.getString("DanceNext").equals(p.getStringUUID())){t.remove("DanceNext");changed=true;}
        if(changed)world(p.server,t);
    }
    /** Something thrown in the club: it is heard where it hits, unless what it hits is him (GoodNightBeast.hurt). */
    @SubscribeEvent public static void thrown(net.neoforged.neoforge.event.entity.ProjectileImpactEvent e){
        if(!(e.getProjectile().level() instanceof ServerLevel l)||l.dimension()!=NovelRooms.dimension(PLACE)||e.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult on&&on.getEntity() instanceof DanielEntity)return;
        var t=world(l.getServer());if(!t.contains("Base")||t.getInt("Phase")<EUPHORIA)return;var b=BlockPos.of(t.getLong("Base"));
        var hit=e.getRayTraceResult().getLocation();var r=new Vec3(hit.x-b.getX(),0,hit.z-b.getZ());if(!ClubSite.inHall(new Vec3(r.x,1,r.z)))return;
        noise(l,b,t,r,GoodNightBeast.THROWN);
    }

    // ------------------------------------------------------------------------------------------------ hands
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var t=world(p.server);var l=p.serverLevel();var s=l.getBlockState(b.offset(rel));int phase=t.getInt("Phase");
        // The crates in front of the service door: dragged aside, loudly.
        for(int i=0;i<ClubSite.CRATES.length;i++)if(ClubSite.GROUPS.get(ClubSite.CRATE_GROUPS.get(i)).cells().contains(rel)&&ClubBlock.is(s,ClubBlock.Kind.CRATE)&&ClubBlock.stage(s)==0){
            var crate=ClubBlock.of(ClubBlock.Kind.CRATE,Direction.NORTH);BlockPos dest=null;
            for(var a:ClubSite.ASIDE){var at=b.offset(a);if(NavigationAids.isClear(l.getBlockState(at))&&!Occupancy.traps(l,at,crate)){dest=at;break;}}
            if(dest==null){cue(p,"There is no room to move it.");return true;}
            int g=ClubSite.CRATE_GROUPS.get(i);for(var cell:ClubSite.GROUPS.get(g).cells())l.setBlock(b.offset(cell),Blocks.AIR.defaultBlockState(),3);groupStage(t,g,2);
            for(var cell:ClubSite.GROUPS.get(g).cells())NavigationAids.wipe(l,b.offset(cell));
            l.setBlock(dest,crate,3);
            heard(p,p.position(),SoundEvents.WOOD_BREAK,SoundSource.BLOCKS,.9F,.7F);for(var q:group(p.server,b))if(q!=p)heard(q,Vec3.atCenterOf(b.offset(rel)),SoundEvents.WOOD_BREAK,SoundSource.BLOCKS,.9F,.7F);
            noise(l,b,t,Vec3.atCenterOf(rel),14);cue(p,serviceClear(l,b)?GoodNightTexts.CRATES_CLEAR:GoodNightTexts.CRATE);world(p.server,t);return true;}
        // The pans: a noise to draw him.
        for(var pan:ClubSite.PANS)if(rel.equals(pan)&&ClubBlock.is(s,ClubBlock.Kind.PANS)&&ClubBlock.stage(s)==0){
            int g=ClubSite.at(pan);ClubSite.breakGroup(l,b,g);groupStage(t,g,1);sound(group(p.server,b),Vec3.atCenterOf(b.offset(rel)),SoundEvents.ANVIL_LAND,.7F,1.6F);
            noise(l,b,t,Vec3.atCenterOf(rel),18);cue(p,GoodNightTexts.PANS);world(p.server,t);return true;}
        // The service door, a fire door: pushed open, pulled shut, unless it would shut on someone.
        if(fireDoor(s)){boolean open=ClubBlock.stage(s)==0;var foot=s.getValue(ClubBlock.VAR)%2==1?b.offset(rel).below():b.offset(rel);var shut=s.setValue(ClubBlock.STAGE,0);
            if(!open&&(Occupancy.traps(l,foot,shut)||Occupancy.traps(l,foot.above(),shut))){cue(p,"Someone is in the way.");return true;}
            swing(l,b,foot,open);return true;}
        // His jacket: over his chair, or on the floor.
        if(rel.equals(ClubSite.HIS_CHAIR)&&ClubBlock.is(s,ClubBlock.Kind.CHAIR)&&ClubBlock.stage(s)==1){
            l.setBlock(b.offset(rel),ClubBlock.of(ClubBlock.Kind.CHAIR,Direction.EAST),3);takeCoat(p,t,own,GoodNightTexts.JACKET);world(p.server,t);return true;}
        if(ClubBlock.is(s,ClubBlock.Kind.COAT)){l.setBlock(b.offset(rel),Blocks.AIR.defaultBlockState(),3);takeCoat(p,t,own,GoodNightTexts.JACKET_FLOOR);world(p.server,t);return true;}
        // A table turned over for cover, once things have started.
        if(ClubBlock.is(s,ClubBlock.Kind.TABLE)&&ClubBlock.stage(s)==0&&phase>=TRANSFORM){int g=ClubSite.at(rel);if(g>=0){var at=b.offset(ClubSite.GROUPS.get(g).at());var turned=ClubBlock.of(ClubBlock.Kind.TABLE,p.getDirection(),1);if(Occupancy.traps(l,at,turned)){cue(p,"Someone is in the way.");return true;}ClubSite.overturn(l,b,g,p.getDirection());groupStage(t,g,1);
            heard(p,p.position(),SoundEvents.WOOD_FALL,SoundSource.BLOCKS,.8F,.8F);noise(l,b,t,Vec3.atCenterOf(rel),8);cue(p,GoodNightTexts.TURN_TABLE);world(p.server,t);return true;}}
        // December 15: what is in the room to look at. The bookings by the doors, the chalked menu, the coats in the alcove, the glasses.
        if(ClubBlock.is(s,ClubBlock.Kind.HOST)){read(p,GoodNightTexts.BOOKINGS);return true;}
        if(ClubBlock.is(s,ClubBlock.Kind.MENU)&&s.getValue(ClubBlock.VAR)==0){read(p,GoodNightTexts.MENU);return true;}
        if(ClubBlock.is(s,ClubBlock.Kind.HOOKS)){cue(p,ClubBlock.stage(s)==0?GoodNightTexts.HOOK_COAT:GoodNightTexts.HOOK_BARE);return true;}
        if(ClubBlock.is(s,ClubBlock.Kind.GLASSES)){cue(p,GoodNightTexts.GLASSES);return true;}
        return false;
    }
    /** The service door is the club's own fire door (ClubBlock DOOR 2 and 3): open is stage 1, shut stage 0, broken stage 2. */
    public static boolean fireDoor(net.minecraft.world.level.block.state.BlockState s){return ClubBlock.is(s,ClubBlock.Kind.DOOR)&&s.getValue(ClubBlock.VAR)>=2&&!ClubBlock.isBroken(s);}
    /** The fire door opened or shut, both its cells, from its foot. */
    public static void swing(ServerLevel l,BlockPos b,BlockPos foot,boolean open){
        for(var c:List.of(foot,foot.above())){var s=l.getBlockState(c);if(fireDoor(s)&&ClubBlock.stage(s)!=(open?1:0))l.setBlock(c,s.setValue(ClubBlock.STAGE,open?1:0),3);}
        sound(group(l.getServer(),b),Vec3.atCenterOf(foot),open?SoundEvents.IRON_DOOR_OPEN:SoundEvents.IRON_DOOR_CLOSE,.8F,1F);
    }
    static boolean serviceClear(ServerLevel l,BlockPos b){
        var at=b.offset(ClubSite.CRATES[0]);if(!l.getBlockState(at).getCollisionShape(l,at).isEmpty())return false;
        for(var c:List.of(ClubSite.CRATES[1],ClubSite.CRATES[2],ClubSite.CRATES[3])){var x=b.offset(c);if(l.getBlockState(x).getCollisionShape(l,x).isEmpty())return true;}return false;
    }
    /** The jacket taken: a dark wool jacket to wear or hold, the receipt from its inside pocket. */
    static void takeCoat(ServerPlayer p,CompoundTag t,CompoundTag own,String cue){
        t.putString("Coat","taken");t.putString("CoatBy",p.getStringUUID());
        var coat=coat(t);if(!p.getInventory().add(coat))p.drop(coat,false);var receipt=club(GoodNightTexts.receipt(),t);if(!p.getInventory().add(receipt))p.drop(receipt,false);
        cue(p,cue);heard(p,p.position(),SoundEvents.ARMOR_EQUIP_LEATHER.value(),SoundSource.PLAYERS,.7F,.9F);
    }
    public static ItemStack coat(){
        var s=new ItemStack(GoodNightRegistry.JACKET.get());s.set(DataComponents.CUSTOM_NAME,Component.literal(GoodNightTexts.COAT_NAME).withStyle(x->x.withItalic(false)));
        var tag=new CompoundTag();tag.putBoolean(COAT_TAG,true);s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));return s;
    }
    /** Tonight's jacket. */
    public static ItemStack coat(CompoundTag t){return club(coat(),t);}
    /** Unique even when the entire shared record is cleared. Legacy items are not accepted as tonight\'s. */
    public static void beginRound(CompoundTag t){t.putString("Run",UUID.randomUUID().toString());}
    static String run(CompoundTag t){if(t.getString("Run").isEmpty())beginRound(t);return t.getString("Run");}
    /** One of the club's own things (the jacket, the receipt, a drink), marked with the evening it came from: the club put back takes
     *  these and nothing else, and a jacket from another evening is only a jacket. */
    public static ItemStack club(ItemStack s,CompoundTag t){var d=s.get(DataComponents.CUSTOM_DATA);var tag=d==null?new CompoundTag():d.copyTag();
        tag.putBoolean(CLUB_TAG,true);tag.putString(ROUND_TAG,run(t));s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));return s;}
    public static boolean isClub(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return d!=null&&(d.copyTag().getBoolean(CLUB_TAG)||d.copyTag().getBoolean(COAT_TAG));}
    /** His jacket from this evening. */
    public static boolean tonight(ItemStack s,CompoundTag t){var d=s.get(DataComponents.CUSTOM_DATA);return isCoat(s)&&!t.getString("Run").isEmpty()&&t.getString("Run").equals(d.copyTag().getString(ROUND_TAG));}
    public static boolean isCoat(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return d!=null&&d.copyTag().getBoolean(COAT_TAG);}
    /** Holding the jacket out, or wearing it. */
    public static boolean withCoat(ServerPlayer p){var t=world(p.server);return tonight(p.getMainHandItem(),t)||tonight(p.getOffhandItem(),t)||tonight(p.getItemBySlot(EquipmentSlot.CHEST),t);}

    /** Someone talked to. */
    private static void ruthReply(ServerPlayer p,String line){
        var b=base(p);var ruth=b==null?null:GoodNightPeople.find(p.serverLevel(),b,GoodNightPeople.RUTH);
        if(ruth!=null)ruth.speaks(line);
        say(p,GoodNightTexts.RUTH,line);
    }
    private static void danceWith(CompoundTag t,ServerPlayer p){
        t.putString("DancingWith",p.getStringUUID());
        t.putInt("DanceUntil",t.getInt("Total")+DANCE_LEN);
        var o=own(p);o.putBoolean("Danced",true);save(p,o);
        ruthReply(p,GoodNightTexts.R_YES);
    }

    /** Decide at reply time. The handoff in evening() runs before the phase change, so an exact tie fits. */
    private static void requestDance(ServerPlayer p){
        var t=world(p.server);
        if(t.getInt("Phase")!=SOCIAL||GoodNightPeople.state(t,GoodNightPeople.RUTH)!=GoodNightPeople.EVENING){
            cue(p,GoodNightTexts.TOO_LATE);return;
        }
        String id=p.getStringUUID(),current=t.getString("DancingWith"),next=t.getString("DanceNext");
        int left=t.getInt("DanceUntil")-t.getInt("Total");
        if(id.equals(current)&&left>0){ruthReply(p,GoodNightTexts.R_STILL);return;}
        if(!next.isEmpty()){
            ruthReply(p,id.equals(next)?GoodNightTexts.R_TURN:GoodNightTexts.R_BOOKED);return;
        }
        if(!current.isEmpty()&&left>0){
            if(left>turnsAt(t)-t.getInt("Clock")){
                ruthReply(p,GoodNightTexts.R_LATE);return;
            }
            t.putString("DanceNext",id);ruthReply(p,GoodNightTexts.R_TURN);
        }else danceWith(t,p);
        world(p.server,t);
    }

    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){
        var b=base(p);if(b==null)return;var t=world(p.server);int phase=t.getInt("Phase");
        // December 15: the dead say nothing.
        if(GoodNightPeople.state(t,a.phase())==GoodNightPeople.DEAD){cue(p,GoodNightTexts.NOTHING_TO_SAY);return;}
        if(GoodNightPeople.guest(a.phase())){guest(p,t,a,own);return;}
        if(a.phase()==GoodNightPeople.RUTH){
            if(phase<=PRODROME&&GoodNightPeople.state(t,GoodNightPeople.RUTH)==GoodNightPeople.EVENING){
                if(phase==PRODROME){say(p,GoodNightTexts.RUTH,GoodNightTexts.R_WORRY);return;}
                Talk.begin(p,TALK_RUTH,GoodNightTexts.RUTH,a);Talk.line(p,GoodNightTexts.RUTH,GoodNightTexts.R_HELLO);own.putBoolean("Talked",true);familiar(t,p);joined(t);world(p.server,t);
                String round=run(t);
                Talk.ask(p,Talk.reply(GoodNightTexts.R_DANCE,q->{Talk.close(q);if(still(q,round,a))requestDance(q);}),
                    Talk.reply(GoodNightTexts.R_LONG,q->{Talk.close(q);if(!still(q,round,a))return;say(q,GoodNightTexts.RUTH,GoodNightTexts.R_YEARS);var told=own(q);told.putBoolean("Years",true);save(q,told);}),Talk.act(GoodNightTexts.R_NIGHT,Talk::close));
                return;
            }
            if(phase==AFTER&&withCoat(p)&&!t.getBoolean("Killed")){handOver(p,t);
                t.putString("Coat","ruth");cue(p,GoodNightTexts.HANDED);a.say(GoodNightTexts.RUTH,GoodNightTexts.COAT_LINE);say(p,GoodNightTexts.RUTH,GoodNightTexts.COAT_LINE);own.putBoolean("RuthCoat",true);world(p.server,t);return;}
            // December 15: with him killed, his jacket from a reader goes over him.
            if(phase==AFTER&&t.getBoolean("Killed")&&withCoat(p)){handOver(p,t);t.putString("Coat","over");cue(p,GoodNightTexts.HANDED_OVER);a.say(GoodNightTexts.RUTH,GoodNightTexts.R_OVER);say(p,GoodNightTexts.RUTH,GoodNightTexts.R_OVER);
                own.putBoolean("CoatOver",true);world(p.server,t);return;}
            if(phase==AFTER&&t.getBoolean("Killed")){say(p,GoodNightTexts.RUTH,GoodNightTexts.LEAVE_HIM);return;}
            // December 15: an arm round her only once he is hunting, as for the bartender. Through the change and just after it she will
            // not be led from him, and nothing would move her while a reader held her.
            if(phase>=RAMPAGE&&GoodNightPeople.help(p,b,t,GoodNightPeople.RUTH,a)){world(p.server,t);return;}
            if(phase==TRANSFORM||phase==EUPHORIA)cue(p,GoodNightTexts.R_STAYS);
            return;
        }
        if(a.phase()==GoodNightPeople.BARMAN){
            if(phase<=PRODROME&&GoodNightPeople.state(t,GoodNightPeople.BARMAN)==GoodNightPeople.EVENING){
                Talk.begin(p,TALK_BAR,GoodNightTexts.BAR,a);Talk.line(p,GoodNightTexts.BAR,phase!=PRODROME?GoodNightTexts.B_HELLO:serviceClear(p.serverLevel(),b)?GoodNightTexts.B_CLEAR:GoodNightTexts.B_BACK);
                if(phase==PRODROME){Talk.end(p);return;}
                // Daniel's tab: one each, the reader's first, whoever they are; after that, last orders have gone.
                if(own(p).getBoolean("OnDaniel")){Talk.line(p,GoodNightTexts.BAR,GoodNightTexts.B_HAD);Talk.end(p);return;}
                String round=run(t);
                Talk.ask(p,order(round,a,GoodNightTexts.B_BITTER,GoodNightTexts.BITTER),order(round,a,GoodNightTexts.B_RED,GoodNightTexts.RED),
                    order(round,a,GoodNightTexts.B_GIN,GoodNightTexts.GIN),
                    order(round,a,GoodNightTexts.B_WOLF,GoodNightTexts.GREY_WOLF),
                    order(round,a,GoodNightTexts.B_LEMONADE,GoodNightTexts.LEMONADE),Talk.act(GoodNightTexts.B_NOTHING,Talk::close));
                return;
            }
            if(phase>=RAMPAGE&&GoodNightPeople.help(p,b,t,GoodNightPeople.BARMAN,a)){world(p.server,t);return;}
            return;
        }
    }
    /** December 15: a guest talked to. Before the turn, each has their own few lines, said in turn; after it, or running, only fear. */
    static void guest(ServerPlayer p,CompoundTag t,LiteraryActor a,CompoundTag own){
        int k=a.phase()-GoodNightPeople.GUEST0,phase=t.getInt("Phase");
        if(phase>=TRANSFORM||GoodNightPeople.rec(t,a.phase()).getBoolean("Fleeing")||k<0||k>=GoodNightTexts.GUEST_LINES.length){
            var cry=GoodNightTexts.GUEST_CRIES[p.getRandom().nextInt(GoodNightTexts.GUEST_CRIES.length)];
            a.speaks(cry);say(p,GoodNightTexts.GUEST,cry);return;}
        var lines=GoodNightTexts.GUEST_LINES[k];int n=own.getInt("Guest"+k);a.speaks(lines[n%lines.length]);say(p,GoodNightTexts.GUEST,lines[n%lines.length]);own.putInt("Guest"+k,n+1);
    }
    /** Tonight's jacket out of a reader's hands or off their back. */
    static boolean handOver(ServerPlayer p,CompoundTag t){
        for(int i=0;i<p.getInventory().getContainerSize();i++)if(tonight(p.getInventory().getItem(i),t)){p.getInventory().setItem(i,ItemStack.EMPTY);return true;}
        if(tonight(p.getItemBySlot(EquipmentSlot.CHEST),t)){p.setItemSlot(EquipmentSlot.CHEST,ItemStack.EMPTY);return true;}
        return false;
    }
    /** Whether a reply made in conversation still holds: the same evening, not yet turned, the one spoken to alive and in reach. */
    static boolean still(ServerPlayer q,String round,net.minecraft.world.entity.Entity who){
        var t=world(q.server);
        boolean there=beside(q,who),ok=q.isAlive()&&base(q)!=null&&round.equals(t.getString("Run"))&&!round.isEmpty()&&t.getInt("Phase")<PRODROME&&there;
        if(!ok)cue(q,there?GoodNightTexts.BUSY:GoodNightTexts.TOO_LATE);return ok;
    }
    /** A drink ordered at the bar: poured, and put on Daniel's tab. */
    static Talk.Reply order(String round,net.minecraft.world.entity.Entity bar,String asked,String what){
        return Talk.reply(asked,q->{if(!still(q,round,bar)){Talk.close(q);return;}if(own(q).getBoolean("OnDaniel")){Talk.close(q);return;}
            if(what.equals(GoodNightTexts.GREY_WOLF)){Talk.line(q,GoodNightTexts.BAR,GoodNightTexts.B_WOLF_IS);Talk.line(q,"",GoodNightTexts.B_SHAKE);}
            Talk.line(q,GoodNightTexts.BAR,GoodNightTexts.B_TAB);Talk.end(q);drink(q,what);});
    }
    /** A drink's color in the glass. */
    static int colour(String what){return switch(what){case GoodNightTexts.BITTER->0x8A5A1E;case GoodNightTexts.RED->0x5A0A1A;case GoodNightTexts.GIN->0xD8ECF0;
        case GoodNightTexts.GREY_WOLF->0x9A9490;default->0xF0F0C8;};}
    /** A drink, in the reader's hand: what it is, under its name; the Grey Wolf makes the dark a little clearer for a minute. On Daniel's
     *  tab, every one: the reader's first is his. */
    static void drink(ServerPlayer p,String what){
        var s=club(new ItemStack(GoodNightRegistry.drink(what)),world(p.server));s.set(DataComponents.CUSTOM_NAME,Component.literal(what).withStyle(x->x.withItalic(false)));
        var effects=what.equals(GoodNightTexts.GREY_WOLF)?List.of(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,1200,0,false,false,true)):List.<net.minecraft.world.effect.MobEffectInstance>of();
        s.set(DataComponents.POTION_CONTENTS,new net.minecraft.world.item.alchemy.PotionContents(java.util.Optional.empty(),java.util.Optional.of(colour(what)),effects));
        s.set(DataComponents.LORE,new net.minecraft.world.item.component.ItemLore(GoodNightTexts.about(what).stream().map(x->(Component)Component.literal(x).withStyle(net.minecraft.ChatFormatting.GRAY)).toList()));
        if(!p.getInventory().add(s))p.drop(s,false);var own=own(p);own.putBoolean("Drank",true);own.putBoolean("OnDaniel",true);if(what.equals(GoodNightTexts.GREY_WOLF))own.putBoolean("Wolf",true);
        save(p,own);edit(p.server,t->{joined(t);familiar(t,p);});
    }
    static void familiar(CompoundTag t,ServerPlayer p){var list=t.getList("Familiar",Tag.TAG_STRING);for(int i=0;i<list.size();i++)if(list.getString(i).equals(p.getStringUUID()))return;list.add(StringTag.valueOf(p.getStringUUID()));t.put("Familiar",list);}
    public static boolean familiar(CompoundTag t,UUID p){var list=t.getList("Familiar",Tag.TAG_STRING);for(int i=0;i<list.size();i++)if(list.getString(i).equals(p.toString()))return true;return false;}
    /** Daniel touched: as a man, he talks; changing or changed, there is nobody to talk to. */
    public static void touchDaniel(ServerPlayer p,DanielEntity d){
        var b=base(p);if(b==null)return;var t=world(p.server);int phase=t.getInt("Phase");
        // December 15: the body, once he is killed. A reader with his jacket lays it over him; Ruth, if she lived, says one thing.
        if(d.dead()){
            if(!withCoat(p)){cue(p,GoodNightTexts.BODY);return;}
            handOver(p,t);t.putString("Coat","over");world(p.server,t);cue(p,GoodNightTexts.LAID);var own=own(p);own.putBoolean("CoatOver",true);save(p,own);
            var ruth=GoodNightPeople.find(p.serverLevel(),b,GoodNightPeople.RUTH);
            if(ruth!=null&&GoodNightPeople.alive(t,GoodNightPeople.RUTH)){ruth.say(GoodNightTexts.RUTH,GoodNightTexts.R_OVER);line(group(p.server,b),b,GoodNightPeople.rel(ruth,b),GoodNightTexts.RUTH,GoodNightTexts.R_OVER);}
            return;}
        if(d.form()!=DanielEntity.HUMAN)return;
        if(phase==PRODROME){danielReply(p,d,GoodNightTexts.D_HOT);return;}
        d.speaks(GoodNightTexts.D_HELLO,SpeechRhythm.MAX);Talk.begin(p,TALK_DANIEL,GoodNightTexts.DANIEL);Talk.line(p,GoodNightTexts.DANIEL,GoodNightTexts.D_HELLO);
        var own=own(p);own.putBoolean("Talked",true);save(p,own);edit(p.server,w->{joined(w);familiar(w,p);});
        String round=run(t);
        Talk.ask(p,Talk.reply(GoodNightTexts.D_WHAT,q->{Talk.close(q);if(still(q,round,d))danielReply(q,d,GoodNightTexts.D_NOTHING);}),
            Talk.reply(GoodNightTexts.D_DRINK,q->{Talk.close(q);if(!still(q,round,d))return;danielReply(q,d,GoodNightTexts.D_BOUGHT);if(own(q).getBoolean("OnDaniel")){say(q,GoodNightTexts.BAR,GoodNightTexts.B_HAD);return;}drink(q,GoodNightTexts.GREY_WOLF);}),
            Talk.reply(GoodNightTexts.D_DANCE,q->{Talk.close(q);if(still(q,round,d))danielReply(q,d,GoodNightTexts.D_FEET);}),Talk.act(GoodNightTexts.D_LEAVE,Talk::close));
    }
    /** From when he is no longer a man: what is swung in there is swung at him. */
    static boolean loose(MinecraftServer s){return world(s).getInt("Phase")>=EUPHORIA;}
    /** Hit while he is still a man. */
    public static void shoved(ServerPlayer p,DanielEntity d){long now=d.level().getGameTime();if(now-d.getPersistentData().getLong("Shoved")>60){d.getPersistentData().putLong("Shoved",now);danielReply(p,d,GoodNightTexts.D_SHOVED);}}
    /** Someone got out with a reader's arm round them. */
    static void saved(ServerPlayer p,int phase){var own=own(p);own.putBoolean(phase==GoodNightPeople.RUTH?"SavedRuth":"SavedBar",true);save(p,own);}

    // ------------------------------------------------------------------------------------------------ each reader
    static void reader(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q,@Nullable DanielEntity d){
        var own=own(q);var was=own.copy();var r=rel(q,b);int phase=t.getInt("Phase");boolean lot=ClubSite.outside(r);
        // On the lot from another evening (gone from the game there, and back): they keep the ending they had until they go in to this one.
        if(!run(t).equals(own.getString("Run"))){if(lot)return;meet(q,own,t);}
        if(!own.getBoolean("Completed")){
            if(!lot&&own.contains("LeftAt")){own.remove("LeftAt");write(q,own);meet(q,own,t);}
            // Only what they could see: him, from where they are, with nothing solid between.
            boolean sight=d!=null&&q.distanceTo(d)<32&&q.hasLineOfSight(d);
            if(ClubSite.inHall(r)&&sight){
                String key=switch(phase){case TRANSFORM->"SawChange";case EUPHORIA,RAMPAGE->"SawRampage";case BREACH->"SawBreach";default->"";};
                if(!key.isEmpty())own.putBoolean(key,true);
                // How much of it they saw, by eighths.
                if(phase==TRANSFORM)own.putInt("ChangeSeen",own.getInt("ChangeSeen")|1<<Math.min(7,t.getInt("Clock")*8/TRANSFORM_LEN));
            }
            if((ClubSite.inHall(r)||lot)&&sight&&t.getBoolean("Killed"))own.putBoolean("SawDeath",true);
            if(phase==BREACH&&lot&&sight)own.putBoolean("SawBreach",true);
            if(d!=null&&d.hurtBy.contains(q.getUUID()))own.putBoolean("Fought",true);
            if(lot)ending(t,q,own,d,phase);else own.putInt("LastPhase",phase);
        }
        if(!own.equals(was))save(q,own);
    }
    /** Out on the back lot: what the evening comes to for a reader. It is not settled by a step outside: it follows what is so for as long
     *  as they are out there, and if they go back in it is worked out again the next time, until their account is read to its end. */
    private static void ending(CompoundTag t,ServerPlayer q,CompoundTag own,@Nullable DanielEntity d,int phase){
        // Whoever has an arm round them is a step behind and not out yet. And nobody's account changes while they are reading it.
        if(missed(own)||GoodNightPeople.helping(t,q)>=0||q.containerMenu instanceof LiteraryVignettes.Pages)return;
        if(!own.contains("LeftAt"))own.putInt("LeftAt",phase);
        String outcome=own.getBoolean("SavedRuth")||own.getBoolean("SavedBar")?HELPED:t.getBoolean("Killed")&&own.getBoolean("Fought")?KILLED:own.getBoolean("SawBreach")&&t.getBoolean("Breached")&&!t.getBoolean("Killed")?SAW:own.getInt("LeftAt")<TRANSFORM?EARLY:GOT_OUT;
        if(own.getBoolean("Kept")&&outcome.equals(EARLY))return;
        // December 15: for the account of killing it, what was so: whether another reader hurt it too, where it fell, whether Ruth lived.
        if(t.getBoolean("Killed")&&(own.getBoolean("Fought")||own.getBoolean("SawDeath"))&&d!=null){own.putBoolean("Together",d.hurtBy.size()>1);own.putString("FellIn",t.getString("FellIn"));own.putBoolean("RuthLived",GoodNightPeople.alive(t,GoodNightPeople.RUTH));}
        if(own.getBoolean("Ready")&&(own.getBoolean("Kept")||!outcome.equals(own.getString("Outcome")))){own.putString("Outcome",outcome);own.remove("Taken_Ending");}
        LiteraryVignettes.ready(q,PLACE,own,outcome);own.remove("Kept");own.remove(ACCOUNT);
    }

    // ------------------------------------------------------------------------------------------------ companions
    /** A reader's companion in the club: fond of him at first, uneasy as he turns, and after that staying behind its reader, away from
     *  him, warning; never set on him and never harmed by him. */
    public static boolean companion(TamableAnimal pet,ServerPlayer p){
        if(!inside(p)||pet.level()!=p.level()||pet.isLeashed()||pet.isPassenger()||pet.isOrderedToSit())return false;
        var b=base(p);if(b==null)return false;var t=world(p.server);int phase=t.getInt("Phase");if(phase==0||phase>=AFTER)return false;
        var id=t.getString("Daniel");if(id.isEmpty()||!(p.serverLevel().getEntity(UUID.fromString(id)) instanceof DanielEntity d)||d.dead())return false;
        double near=pet.distanceTo(d);
        if(phase==SOCIAL){if(near>2.2)pet.getNavigation().moveTo(d,.9);else{pet.getNavigation().stop();pet.getLookControl().setLookAt(d,30,30);}return true;}
        var away=p.position().add(p.position().subtract(d.position()).multiply(1,0,1).normalize().scale(1.6));
        pet.getNavigation().moveTo(away.x,away.y,away.z,1.1);pet.getLookControl().setLookAt(d,60,45);
        if(pet.level().getGameTime()%(phase==PRODROME?120:70)==0&&near<12)pet.playSound(phase==PRODROME?SoundEvents.WOLF_WHINE:pet instanceof net.minecraft.world.entity.animal.Cat?SoundEvents.CAT_HISS:SoundEvents.WOLF_GROWL,.7F,1F);
        return true;
    }
    public static boolean companionScene(ServerPlayer p){var t=world(p.server);int phase=t.getInt("Phase");return inside(p)&&phase>0&&phase<AFTER;}

    /** A reader the club is put back round: up off any chair, and out of whatever stands again where they are. */
    private static void standClear(ServerLevel l,BlockPos b,ServerPlayer q){
        q.stopRiding();
        if(l.noCollision(q,q.getBoundingBox().deflate(.01)))return;
        var here=rel(q,b);Vec3 to=ClubSite.LOBBY;for(var n:ClubSite.NODES)if(!ClubSite.outside(n)&&roomFor(l,b,n)&&here.distanceTo(n)<here.distanceTo(to))to=n;
        var at=at(b,to);q.teleportTo(at.x,at.y,at.z);
    }
    /** The club put back: no Daniel, nobody, everything whole. */
    public static void reset(ServerLevel l,BlockPos b,CompoundTag t){
        for(var d:l.getEntitiesOfClass(DanielEntity.class,area(b)))d.discard();
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,area(b),GoodNightPeople::is))a.discard();
        for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,area(b),e->isClub(e.getItem())))e.discard();
        for(var f:l.getEntitiesOfClass(DanielFace.class,area(b)))f.discard();
        GoodNightPeople.clearAll();ClubSite.put(l,b);
    }
    public static void clearAll(){GoodNightPeople.clearAll();GoodNightBeast.FEET.clear();}
    /** Test hook: the evening moved on to a phase at once. */
    public static void skipTo(MinecraftServer s,int phase){edit(s,t->{next(t,phase);if(phase>=PRODROME)t.putBoolean("Engaged",true);});}
}
