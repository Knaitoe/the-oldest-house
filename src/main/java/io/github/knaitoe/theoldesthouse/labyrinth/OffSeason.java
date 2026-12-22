package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.HeldViewPayload;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.814, Off Season (docs/OFF_SEASON_0_4_814.md, from docs/superpowers/specs/2026-12-12-off-season-design.md; after Maupassant's
 * "The Horla" and the spare bed of M. R. James's "Oh, Whistle, and I'll Come to You, My Lad"): a room at a guesthouse by the sea out of
 * season, with two beds in it, for one night. Something feeds on the reader while they sleep.
 * <p>
 * <b>The evening.</b> While the reader is up, someone else is in the room with them, always just behind: footsteps, the door swinging
 * to, the spare bed taking a weight, somebody sitting on its edge who is gone when looked at (haunt).
 * <p>
 * <b>The night.</b> Lying down in the reader's own bed takes them into the dark. A few seconds in it is decided, in order: if the whistle
 * from the drawer has been blown, it feeds; else if the whistle is in the sea, or the spare bed is stripped, it does not; else if the
 * glass of milk is still on the nightstand, it drinks that instead; else it feeds. If it feeds, the dark lifts onto the view from above:
 * the reader's own body asleep in the bed and the thing on its chest, for five seconds; then they are put out of the story
 * (VignetteGate). A quiet night ends it: the bill is on the hall table in the morning, and it is the account.
 * <p>
 * <b>More than one.</b> Two readers to a house, a room each, each with their own evening, glass, spare bed and whistle. A hand on a
 * sleeping reader (or on the bed they lie in, or the thing on them) wakes them: before their night is decided it only drops the night;
 * in the view from above it spares them.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class OffSeason {
    private OffSeason(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.OFF_SEASON;
    /** Never dealt before return depth 6. Two readers to a house. */
    public static final int DEPTH=6,PARTY=2;
    /** Mrs. Penrose and the thing, on their stranger phases. */
    public static final int LANDLADY=373,LINEN=374;
    /** The thing's gestures: standing, sitting on the edge of the spare bed, astride a sleeper's chest. */
    public static final int STAND=0,PERCH=1,ASTRIDE=2;
    /** The night behind the dark: the fade in, the dark held, the fade out; when it is decided, when the reader wakes. */
    public static final int FADE_IN=20,HOLD=70,FADE_OUT=20,DECIDE=60,WAKE=FADE_IN+HOLD;
    /** The view from above lasts five seconds. */
    public static final int WATCH=100;
    /** How long a reader is up in their own room before they can sleep: long enough for the evening to begin. */
    public static final int AWAKE=400;
    /**
     * The other one in the room, while the reader is up: the first sign three seconds after they come into their room or the corridor,
     * then one every seven seconds, each only once its source is behind them. In this order, round again.
     */
    public static final int FIRST_SIGN=60,SIGN_GAP=140,STEPS=0,DOOR=1,CREAK=2,GLIMPSE=3,SPILL=4;
    /** The second sign knocks the glass of milk over, once; a reader who gets into bed before it has, hears it go in the dark. */
    public static final int[] SIGNS={STEPS,SPILL,DOOR,CREAK,GLIMPSE,STEPS,DOOR,CREAK};
    /** Three footfalls, eight ticks apart; a glimpse lasts five seconds at most, or until it is looked at. */
    public static final int STEP_TICKS=24,GLIMPSE_TICKS=100;
    /** How the glass on the nightstand stands: none, full, empty, knocked over. */
    public static final int NO_GLASS=0,FULL=1,EMPTY=2,SPILT=3;
    /** How a night went. */
    public static final int QUIET=0,STRIPPED=1,MILKED=2,FEEDS=3;

    public static boolean dealable(LabyrinthData d,java.util.UUID reader){return d.returnDepth(reader)>=DEPTH;}
    public static boolean cast(int phase){return phase==LANDLADY||phase==LINEN;}
    public static String skin(int phase){return phase==LANDLADY?"offseason_landlady":"offseason_linen";}

    // ------------------------------------------------------------------------------------------------ records
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    /** Test hook: a reader's record changed in place. */
    public static void edit(ServerPlayer p,java.util.function.Consumer<CompoundTag> change){var own=own(p);change.accept(own);save(p,own);}
    static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    @Nullable static BlockPos base(ServerPlayer p){return LiteraryVignettes.base(p,PLACE);}
    static Vec3 rel(ServerPlayer p,BlockPos b){return rel(p.position(),b);}
    static Vec3 rel(Vec3 at,BlockPos b){return at.subtract(b.getX(),b.getY(),b.getZ());}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static void say(ServerPlayer p,LiteraryActor a,String line){a.speaks(line);p.displayClientMessage(Component.literal("Mrs. Penrose: "+line),false);}
    public static @Nullable GuestSite.Room room(CompoundTag own){return own.contains("Room")?GuestSite.ROOMS.get(Math.floorMod(own.getInt("Room"),2)):null;}
    static List<ServerPlayer> group(MinecraftServer s,BlockPos b){var out=new ArrayList<ServerPlayer>();for(var q:s.getPlayerList().getPlayers())if(LiteraryVignettes.participant(q)&&inside(q)&&b.equals(base(q)))out.add(q);return out;}
    public static int nights(CompoundTag own){return own.getInt("Night");}
    public static int fed(CompoundTag own){return own.getInt("Fed");}
    public static boolean watching(CompoundTag own){return own.getInt("Watch")>0;}

    public static void build(ServerLevel l,BlockPos b){GuestSite.build(l,b);}

    // ------------------------------------------------------------------------------------------------ coming in
    /** A reader in at the front door: a room of their own (the first free of the two), their room as they left it, Mrs. Penrose. */
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;var l=p.serverLevel();
        // A reader put out of the story starts their stay again from the beginning.
        if(own.getBoolean("Saw")&&!own.getBoolean("Ready")){forget(own);own.remove("Saw");}
        // A night in progress when they went (or logged off) is dropped.
        if(own.getInt("Lying")>0||own.getInt("Watch")>0)drop(p,own);
        // The room is chosen on every arrival: a room kept from an earlier stay goes to whoever is in it now.
        int had=own.contains("Room")?Math.floorMod(own.getInt("Room"),2):-1,n=Math.max(0,had);
        for(var q:group(p.server,b))if(q!=p){var o=own(q);if(o.contains("Room")&&Math.floorMod(o.getInt("Room"),2)==n)n=1-n;}
        own.putInt("Room",n);
        own.remove("BillIn");
        boolean first=!own.getBoolean("Met");
        if(first){own.putBoolean("Met",true);own.putInt("Milk",FULL);own.putInt("Awake",0);}
        if(first||had!=n)cue(p,n==0?OffSeasonTexts.ROOM_A:OffSeasonTexts.ROOM_B);
        var room=room(own);
        GuestSite.furnish(l,b,room,!own.getBoolean("Stripped")||own.getBoolean("StrippedNight"),own.getBoolean("Took"),own.getInt("Milk"));GuestSite.door(l,b,room,true);
        GuestSite.morning(l,b,room,own.getBoolean("Ready"));GuestSite.sash(l,b,room,own.getBoolean("Thrown"));GuestSite.wet(l,b,room,own.getBoolean("Ready")&&own.getBoolean("Thrown"));
        GuestSite.bill(l,b,anyReady(p.server,b)||own.getBoolean("Ready"));
        landlady(l,b);
    }
    /** The stay as if it had not begun: kept are only the reader's room and their having met the house. */
    static void forget(CompoundTag own){
        for(String k:new String[]{"Night","Fed","Milk","Stripped","Took","Called","CalledSeen","Thrown","Lying","Watch","Talks","MilkSaved","StrippedNight","Blew","WokenBy","Woke","Outcome","Spared","Signs","SignClock","Steps","StepsRoom","Glimpse","Looking","Spilt","Company","BillIn"})own.remove(k);
        own.putInt("Milk",FULL);own.putInt("Awake",0);
    }
    static boolean anyReady(MinecraftServer s,BlockPos b){for(var q:group(s,b))if(own(q).getBoolean("Ready"))return true;return false;}

    // ------------------------------------------------------------------------------------------------ the people
    static AABB house(BlockPos b){return new AABB(b.getX()+GuestSite.WEST,b.getY()+GuestSite.BOTTOM,b.getZ()+GuestSite.NORTH,b.getX()+GuestSite.EAST+1,b.getY()+GuestSite.TOP+1,b.getZ()+GuestSite.SOUTH+1);}
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&cast(a.phase())&&PLACE.id().equals(a.scene());}
    /** 0.4.826: Mrs. Penrose, the one of her: any other let go, and nobody made until the hall has its entities, or the one saved there comes in beside her (step asks again). */
    public static @Nullable LiteraryActor landlady(ServerLevel l,BlockPos b){
        var at=b.offset(GuestSite.LANDLADY);
        if(!Chunks.here(l,at)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)))return null;
        LiteraryActor her=null;for(var x:l.getEntitiesOfClass(LiteraryActor.class,house(b),x->is(x)&&x.phase()==LANDLADY&&x.isAlive()))if(her==null)her=x;else x.discard();
        if(her!=null)return her;
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,LANDLADY);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
        a.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);a.setYBodyRot(0);a.setYHeadRot(0);a.gesture(STAND);
        return l.addFreshEntity(a)?a:null;
    }
    /** The thing of a room, if it is anywhere. */
    public static @Nullable LiteraryActor figure(ServerLevel l,BlockPos b,GuestSite.Room room){
        var a0=room.area();var box=new AABB(b.getX()+a0.x0(),b.getY()-1,b.getZ()+a0.z0(),b.getX()+a0.x1()+1,b.getY()+a0.y1()+1,b.getZ()+a0.z1()+1);
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,box,x->is(x)&&x.phase()==LINEN))if(a.isAlive())return a;return null;
    }
    static @Nullable LiteraryActor place(ServerLevel l,BlockPos b,GuestSite.Room room,Vec3 at,float yaw,int gesture){
        var a=figure(l,b,room);
        if(a==null){a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
            a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,LINEN);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
            a.moveTo(at.x,at.y,at.z,yaw,0);if(!l.addFreshEntity(a))return null;}
        a.setInvisible(false);a.moveTo(at.x,at.y,at.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);a.gesture(gesture);return a;
    }
    static void gone(ServerLevel l,BlockPos b,GuestSite.Room room){var a=figure(l,b,room);if(a!=null)a.discard();}
    /** Sitting on the edge of the spare bed, turned to the guest's bed. */
    static Vec3 perch(BlockPos b,GuestSite.Room room){var s=room.spare();return new Vec3(b.getX()+s.getX()+.5+(room.n()==0?-.35:.35),b.getY()+.45,b.getZ()+s.getZ()+1);}
    /** On the sleeper's chest, bent over their face. */
    static Vec3 chest(BlockPos b,GuestSite.Room room){var h=room.bed();return new Vec3(b.getX()+h.getX()+.5,b.getY()+.6,b.getZ()+h.getZ()+1.05);}

    /** Mrs. Penrose's word: her evening line first, then a glass of milk if there is none, then talk of the house. */
    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){
        if(a.phase()!=LANDLADY)return;
        if(own.getBoolean("Ready")){say(p,a,OffSeasonTexts.DONE);return;}
        int talks=own.getInt("Talks");own.putInt("Talks",talks+1);
        if(talks==0){say(p,a,OffSeasonTexts.EVENING);return;}
        if(own.getInt("Milk")!=FULL){var b=base(p);var room=room(own);
            if(b!=null&&room!=null){boolean spilt=own.getInt("Milk")==SPILT;own.putInt("Milk",FULL);GuestSite.glass(p.serverLevel(),b,room,FULL);say(p,a,spilt?OffSeasonTexts.MILK_AGAIN:OffSeasonTexts.MILK);return;}}
        else if(talks==1){say(p,a,OffSeasonTexts.MILK_THERE);return;}
        say(p,a,talks%2==0?OffSeasonTexts.LAST_GUEST:OffSeasonTexts.BED_MADE);
    }

    // ------------------------------------------------------------------------------------------------ hands
    /** A hand on something of the house's; true when it was the house's to answer. */
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var l=p.serverLevel();var s=l.getBlockState(b.offset(rel));
        // The bill the other reader's morning left: not this reader's yet.
        if(rel.equals(GuestSite.ENDING)){if(OffSeasonBlock.is(s,OffSeasonBlock.Kind.HALL_TABLE)&&s.getValue(OffSeasonBlock.STAGE)==2&&!own.getBoolean("Ready")){cue(p,OffSeasonTexts.NOT_YOUR_BILL);return true;}return false;}
        var room=GuestSite.roomOf(rel);if(room==null)return false;var mine=room(own);
        boolean window=room.window().contains(rel);
        if(!window&&!OffSeasonBlock.is(s))return false;
        // A hand on the bed somebody is asleep in shakes them.
        if(!window&&OffSeasonBlock.is(s,OffSeasonBlock.Kind.BED)&&(rel.equals(room.bed())||rel.equals(room.bedFoot()))){
            var them=sleeper(p.server,b,room.n());
            // shake writes this reader's own record; the copy in hand here is saved after it, so carry its mark over.
            if(them!=null&&them!=p){shake(p,them);var woke=own(p).getString("Woke");if(!woke.isEmpty())own.putString("Woke",woke);return true;}}
        if(mine==null||mine.n()!=room.n()){cue(p,OffSeasonTexts.NOT_YOURS);return true;}
        if(window){
            if(p.getMainHandItem().is(OffSeasonRegistry.WHISTLE.get())){throwOut(p,b,room,own);return true;}
            cue(p,OffSeasonTexts.WINDOW);return true;
        }
        switch(s.getValue(OffSeasonBlock.KIND)){
            case BED->{if(rel.equals(room.bed())||rel.equals(room.bedFoot()))lieDown(p,b,room,own);else strip(p,b,room,own);}
            case NIGHTSTAND->{int g=own.getInt("Milk");
                if(g==FULL){own.putInt("Milk",EMPTY);GuestSite.glass(l,b,room,EMPTY);p.removeAllEffects();l.playSound(null,p.blockPosition(),SoundEvents.GENERIC_DRINK,SoundSource.PLAYERS,.6F,1F);cue(p,OffSeasonTexts.DRINK);}
                else cue(p,g==EMPTY?OffSeasonTexts.EMPTY_GLASS:g==SPILT?OffSeasonTexts.SPILT:OffSeasonTexts.LAMP);}
            case DRESSER->{if(own.getBoolean("Took")){cue(p,OffSeasonTexts.EMPTY_DRAWER);break;}
                own.putBoolean("Took",true);GuestSite.drawer(l,b,room,true);l.playSound(null,b.offset(room.dresser()),SoundEvents.CHISELED_BOOKSHELF_PICKUP,SoundSource.BLOCKS,.7F,.8F);
                var w=new ItemStack(OffSeasonRegistry.WHISTLE.get());if(!p.getInventory().add(w))p.drop(w,false);cue(p,OffSeasonTexts.DRAWER);}
            case WASHSTAND->cue(p,OffSeasonTexts.WASHSTAND);
            case SHEET->cue(p,OffSeasonTexts.SHEET);
            default->{return false;}
        }
        return true;
    }
    /** The spare bed stripped to the ticking: tonight it has nowhere to lie. */
    public static void strip(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        // Already bare: leaving it so keeps it bare tonight, and it is not made up again in the dark.
        if(own.getBoolean("Stripped")){cue(p,OffSeasonTexts.BARE);return;}
        own.putBoolean("Stripped",true);GuestSite.spare(p.serverLevel(),b,room,false);
        p.serverLevel().playSound(null,b.offset(room.spare()),SoundEvents.WOOL_BREAK,SoundSource.BLOCKS,.8F,.9F);cue(p,OffSeasonTexts.STRIP);
    }
    /** Out of the window, into the sea: gone for good. */
    public static void throwOut(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        var hand=p.getMainHandItem();if(!hand.is(OffSeasonRegistry.WHISTLE.get()))return;
        hand.shrink(1);own.putBoolean("Thrown",true);
        var w=room.window().get(1);var l=p.serverLevel();GuestSite.sash(l,b,room,true);
        l.sendParticles(ParticleTypes.SPLASH,b.getX()+w.getX()+.5,b.getY()-3,b.getZ()+w.getZ()-9.5,12,.4,.1,.4,.1);
        cue(p,OffSeasonTexts.THROWN);
    }
    /** The server tick on which each reader last put a hand on one of the house's things (a fitting or a window). */
    private static final java.util.Map<java.util.UUID,Integer> TOUCHED=new java.util.HashMap<>();
    /**
     * A hand on a fitting or a window: the game sends the held item's use after a block that does not answer on the reader's side, so
     * that same click is not also a blow of the whistle.
     */
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void touched(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||LiteraryVignettes.current(p)!=PLACE)return;
        var b=base(p);if(b==null)return;var rel=e.getPos().subtract(b);var room=GuestSite.roomOf(rel);
        if(OffSeasonBlock.is(p.serverLevel().getBlockState(e.getPos()))||room!=null&&room.window().contains(rel))TOUCHED.put(p.getUUID(),p.server.getTickCount());
    }
    /** The whistle blown: anywhere in the house, it is called; anywhere else, nothing answers. */
    @SubscribeEvent public static void blow(PlayerInteractEvent.RightClickItem e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||!e.getItemStack().is(OffSeasonRegistry.WHISTLE.get()))return;
        var at=TOUCHED.get(p.getUUID());if(at!=null&&p.server.getTickCount()-at<=1)return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        blow(p);
    }
    public static void blow(ServerPlayer p){
        var l=p.serverLevel();l.playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_FLUTE.value(),SoundSource.PLAYERS,1F,2F);
        p.getCooldowns().addCooldown(OffSeasonRegistry.WHISTLE.get(),40);
        if(!inside(p)||LiteraryVignettes.current(p)!=PLACE){cue(p,OffSeasonTexts.BLOWN_AWAY);return;}
        var own=own(p);if(own.getBoolean("Ready")){cue(p,OffSeasonTexts.BLOWN_AWAY);return;}
        own.putBoolean("Called",true);own.putBoolean("CalledSeen",false);own.putBoolean("Blew",true);save(p,own);
        var b=base(p);var room=room(own);
        if(b!=null&&room!=null){var w=room.window().get(1);l.playSound(null,b.offset(w),SoundEvents.ELYTRA_FLYING,SoundSource.AMBIENT,.35F,.6F);
            l.sendParticles(ParticleTypes.CLOUD,b.getX()+w.getX()+.5,b.getY()+w.getY()+.5,b.getZ()+w.getZ()+1.2,10,.6,.3,.2,.05);}
        cue(p,OffSeasonTexts.BLOWN);
    }

    // ------------------------------------------------------------------------------------------------ the night
    /** Into the reader's own bed: the dark comes in, and the night begins. True when they lay down. */
    public static boolean lieDown(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        if(own.getBoolean("Ready")){cue(p,OffSeasonTexts.SLEPT);return false;}
        if(p.isSleeping()||own.getInt("Lying")>0)return false;
        if(own.getInt("Awake")<AWAKE){cue(p,OffSeasonTexts.TOO_SOON);return false;}
        p.startSleeping(b.offset(room.bed()));if(!p.isSleeping())return false;
        own.putInt("Lying",1);
        // Not knocked over yet: it goes now, as the dark comes in.
        if(!own.getBoolean("Spilt")&&own.getInt("Milk")==FULL)spill(p,b,room,own);
        HousePackets.send(p,new HouseFadePayload(FADE_IN,HOLD,FADE_OUT));cue(p,OffSeasonTexts.BED);
        return true;
    }
    /** What the night is, in order: called, gone, nowhere to lie, the milk, or it feeds. */
    public static int night(CompoundTag own){
        if(own.getBoolean("Called"))return FEEDS;
        if(own.getBoolean("Thrown"))return QUIET;
        if(own.getBoolean("Stripped"))return STRIPPED;
        if(own.getInt("Milk")==FULL)return MILKED;
        return FEEDS;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){step(e.getServer());}
    public static void step(MinecraftServer s){
        var houses=new java.util.HashMap<BlockPos,List<ServerPlayer>>();
        for(var p:s.getPlayerList().getPlayers()){
            var place=LiteraryVignettes.current(p);
            if(place!=PLACE||!LiteraryVignettes.participant(p)){outside(p);continue;}
            var b=base(p);if(b==null)continue;var own=own(p);var room=room(own);if(room==null)continue;
            houses.computeIfAbsent(b,x->new ArrayList<>()).add(p);
            reader(p,b,room,own);save(p,own);
        }
        if(s.getTickCount()%5==0)for(var e:houses.entrySet())house(s,e.getKey(),e.getValue());
    }
    /** 0.4.826: a house with these readers in it: Mrs. Penrose in her hall; nothing left kneeling or sitting in a room whose reader has gone (dead, logged off, sent home); and those who have had company in it, for their accounts. */
    static void house(MinecraftServer s,BlockPos b,List<ServerPlayer> readers){
        var l=readers.get(0).serverLevel();if(s.getTickCount()%20==0)landlady(l,b);
        for(var room:GuestSite.ROOMS){boolean kept=false;for(var q:readers){var r=room(own(q));kept|=r!=null&&r.n()==room.n();}if(!kept)gone(l,b,room);}
        if(readers.size()>1)for(var q:readers){var own=own(q);if(!own.getBoolean("Ready")&&!own.getBoolean("Company")){own.putBoolean("Company",true);save(q,own);}}
    }
    /** A reader no longer in the house: any night they were in dropped. */
    static void outside(ServerPlayer p){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);
        if(own.getInt("Lying")>0||own.getInt("Watch")>0){
            own.remove("Lying");own.remove("Watch");LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
            HousePackets.send(p,new HeldViewPayload(0,0,0,0,0,0));
        }
    }
    static void reader(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        var l=p.serverLevel();
        int bill=own.getInt("BillIn");if(bill>1)own.putInt("BillIn",bill-1);else if(bill==1){own.remove("BillIn");if(!own.contains(SceneEvening.ACCOUNT))cue(p,OffSeasonTexts.BILL);}
        int lying=own.getInt("Lying");
        if(lying<=0){
            boolean inRoom=GuestSite.roomAt(rel(p,b))==room.n();
            if(inRoom&&own.getInt("Awake")<AWAKE)own.putInt("Awake",own.getInt("Awake")+1);
            haunt(p,b,room,own,inRoom);
            called(p,b,room,own,inRoom);
            return;
        }
        // Up out of bed before the night was decided: the night is dropped. After it, morning comes early.
        if(!p.isSleeping()&&own.getInt("Watch")<=0){
            if(lying<DECIDE){own.remove("Lying");HousePackets.send(p,new HouseFadePayload(1,0,FADE_OUT));return;}
            if(lying<WAKE){wake(p,b,room,own);return;}
        }
        lying++;own.putInt("Lying",lying);
        if(lying==DECIDE)decide(p,b,room,own);
        int watch=own.getInt("Watch");
        if(watch>0){
            // In the view from above the body stays in the bed, and the thing on it.
            if(!p.isSleeping())p.startSleeping(b.offset(room.bed()));
            if(watch==1)HousePackets.send(p,new HeldViewPayload(b.getX()+room.bed().getX()+.5,b.getY()+2.75,b.getZ()+room.bed().getZ()+1,180F,90F,WATCH+FADE_OUT));
            place(l,b,room,chest(b,room),180F,ASTRIDE);
            if(watch%30==1){l.playSound(null,b.offset(room.bed()),SoundEvents.WOOL_STEP,SoundSource.HOSTILE,.4F,.5F);creak(p,b,room);}
            own.putInt("Watch",watch+1);
            if(watch>=WATCH+FADE_OUT)putOut(p,b,room,own);
            return;
        }
        if(lying>=WAKE)wake(p,b,room,own);
    }
    /** The night decided: a quiet one, or it feeds, and the reader is up by the ceiling looking down. */
    static void decide(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        int how=night(own);own.putInt("How",how);
        if(how==FEEDS){own.putInt("Fed",fed(own)+1);own.putInt("Watch",1);
            for(var q:group(p.server,b))if(q!=p&&GuestSite.roomAt(rel(q,b))!=room.n())cue(q,OffSeasonTexts.WATCH_HEARD);}
    }
    /** The other readers in the house hear the sleeper's bed take the thing's weight. */
    static void creak(ServerPlayer p,BlockPos b,GuestSite.Room room){
        var at=Vec3.atBottomCenterOf(b.offset(room.bed())).add(0,.5,.5);
        for(var q:group(p.server,b))if(q!=p){hear(q,SoundEvents.WOOD_STEP,at,1F,.5F);hear(q,SoundEvents.WOOL_STEP,at,.9F,.6F);}
    }
    /** Morning, after a quiet night (or one somebody woke them from): the night's marks in the room, and the bill. */
    static void wake(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        var l=p.serverLevel();int how=own.contains("How")?own.getInt("How"):QUIET;
        if(own.getInt("Lying")<DECIDE)how=QUIET;
        own.remove("Lying");own.remove("How");own.putInt("Awake",0);own.putInt("Night",nights(own)+1);own.remove("Called");own.remove("CalledSeen");own.remove("Glimpse");own.remove("Steps");
        if(p.isSleeping())p.stopSleeping();
        gone(l,b,room);
        String said=switch(how){
            case STRIPPED->{own.putBoolean("StrippedNight",true);GuestSite.spare(l,b,room,true);yield OffSeasonTexts.STRIPPED_QUIET;}
            case MILKED->{own.putInt("Milk",EMPTY);own.putBoolean("MilkSaved",true);GuestSite.glass(l,b,room,EMPTY);yield OffSeasonTexts.MILK_GONE;}
            default->{if(own.getString("WokenBy").isEmpty())yield OffSeasonTexts.QUIET;GuestSite.spare(l,b,room,false);GuestSite.sheet(l,b,room,true);yield OffSeasonTexts.SPARED;}
        };
        cue(p,said);
        GuestSite.morning(l,b,room,true);if(own.getBoolean("Thrown"))GuestSite.wet(l,b,room,true);
        finish(p,b,own,!own.getString("WokenBy").isEmpty()?OffSeasonTexts.WOKEN:own.getBoolean("Thrown")?OffSeasonTexts.THREW:OffSeasonTexts.NEVER,said);
    }
    /** 0.4.826: the bill is told of once the morning's own line has been read: there is one line at a time over the hands, and the later puts the earlier out. */
    static void finish(ServerPlayer p,BlockPos b,CompoundTag own,String outcome,String said){
        LiteraryVignettes.ready(p,PLACE,own,outcome);GuestSite.bill(p.serverLevel(),b,true);own.putInt("BillIn",Dialogue.noticed(said));
    }
    /** After the view from above: out of the story, and the stay begun again whenever they come back. */
    static void putOut(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        var l=p.serverLevel();gone(l,b,room);
        forget(own);own.putBoolean("Saw",true);
        for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(OffSeasonRegistry.WHISTLE.get()))p.getInventory().setItem(i,ItemStack.EMPTY);
        for(var it:l.getEntitiesOfClass(ItemEntity.class,house(b),x->x.getItem().is(OffSeasonRegistry.WHISTLE.get())))it.discard();
        GuestSite.furnish(l,b,room,true,false,FULL);GuestSite.door(l,b,room,true);
        if(p.isSleeping())p.stopSleeping();
        HousePackets.send(p,new HeldViewPayload(0,0,0,0,0,0));
        VignetteGate.failed(p);cue(p,OffSeasonTexts.WENT_OUT);LabyrinthDoors.sendBack(p,20,40,30);
    }
    /** Called and awake in their room: the thing on the edge of the spare bed, until they look straight at it. */
    static void called(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own,boolean inRoom){
        var l=p.serverLevel();
        if(own.getInt("Glimpse")>0)return;
        if(!own.getBoolean("Called")||own.getBoolean("CalledSeen")||!inRoom){if(!anyoneWatching(p.server,b,room))gone(l,b,room);return;}
        var a=place(l,b,room,perch(b,room),room.n()==0?90F:-90F,PERCH);if(a==null)return;
        var to=a.position().add(0,1,0).subtract(p.getEyePosition());
        if(to.lengthSqr()>1e-4&&p.getLookAngle().dot(to.normalize())>.96&&p.hasLineOfSight(a)){
            int seen=own.getInt("Looking")+1;own.putInt("Looking",seen);
            if(seen>=8){own.putBoolean("CalledSeen",true);own.remove("Looking");gone(l,b,room);cue(p,OffSeasonTexts.CALLED_SEEN);}
        }else own.remove("Looking");
    }
    static boolean anyoneWatching(MinecraftServer s,BlockPos b,GuestSite.Room room){
        for(var q:group(s,b)){var o=own(q);var r=room(o);if(r!=null&&r.n()==room.n()&&o.getInt("Watch")>0)return true;}return false;
    }

    // ------------------------------------------------------------------------------------------------ the other one in the room
    /**
     * While the reader is up, in their room or the corridor, someone else is with them, always just behind: footsteps crossing from the
     * door to the spare bed (or out into the corridor after them), their room's door swinging to or open, the spare bed taking a weight,
     * and once in a while somebody sitting on its edge who is not there when looked at. Only the reader whose room it is hears it.
     */
    static void haunt(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own,boolean inRoom){
        if(own.getBoolean("Ready"))return;
        var l=p.serverLevel();
        // Footfalls under way: three, from the doorway in.
        int steps=own.getInt("Steps");
        if(steps>0){
            if(steps%8==0){double t=1-steps/(double)STEP_TICKS;var from=Vec3.atBottomCenterOf(b.offset(room.doorway()));
                var to=own.getBoolean("StepsRoom")?Vec3.atBottomCenterOf(b.offset(room.spareFoot())):new Vec3(p.getX(),b.getY(),from.z+1.5);
                hear(p,SoundEvents.WOOD_STEP,from.lerp(to,t),.55F,.75F);}
            own.putInt("Steps",steps-1);
        }
        // Somebody on the edge of the spare bed, until looked at or a few seconds are up.
        int glimpse=own.getInt("Glimpse");
        if(glimpse>0){
            var a=figure(l,b,room);boolean seen=a!=null&&p.hasLineOfSight(a)&&looking(p,a.position().add(0,1,0),.9);
            if(a==null||seen||glimpse==1){own.remove("Glimpse");if(!own.getBoolean("Called"))gone(l,b,room);}
            else own.putInt("Glimpse",glimpse-1);
        }
        boolean corridor=GuestSite.CORRIDOR.contains(rel(p,b));
        if(!inRoom&&!corridor)return;
        int signs=own.getInt("Signs"),clock=own.getInt("SignClock")+1;own.putInt("SignClock",clock);
        if(clock<(signs==0?FIRST_SIGN:SIGN_GAP)||steps>0||glimpse>0)return;
        int kind=SIGNS[signs%SIGNS.length];
        // The glass goes over only once, and only while it stands full; otherwise straight on to the next sign.
        if(kind==SPILL&&(own.getBoolean("Spilt")||own.getInt("Milk")!=FULL||!inRoom)){own.putInt("Signs",signs+1);return;}
        // Out in the corridor only footsteps follow them out; the rest is the room's.
        if(!inRoom&&kind!=STEPS)kind=STEPS;
        Vec3 from=switch(kind){case SPILL->Vec3.atBottomCenterOf(b.offset(room.nightstand())).add(0,.7,0);case CREAK,GLIMPSE->Vec3.atBottomCenterOf(b.offset(room.spare())).add(0,.5,.5);default->Vec3.atBottomCenterOf(b.offset(room.doorway())).add(0,1,0);};
        if(looking(p,from,-.15))return;
        switch(kind){
            case STEPS->{own.putInt("Steps",STEP_TICKS);own.putBoolean("StepsRoom",inRoom);}
            case DOOR->{boolean shut=GuestSite.open(l,b,room);GuestSite.door(l,b,room,!shut);
                hear(p,shut?SoundEvents.WOODEN_DOOR_CLOSE:SoundEvents.WOODEN_DOOR_OPEN,from,.6F,.7F);}
            case SPILL->spill(p,b,room,own);
            case CREAK->{hear(p,SoundEvents.WOOD_STEP,from,.7F,.5F);hear(p,SoundEvents.WOOL_STEP,from,.6F,.6F);}
            case GLIMPSE->{if(own.getBoolean("Called")||place(l,b,room,perch(b,room),room.n()==0?90F:-90F,PERCH)==null)break;own.putInt("Glimpse",GLIMPSE_TICKS);}
            default->{}
        }
        own.putInt("Signs",signs+1);own.putInt("SignClock",0);
    }
    /** The glass of milk knocked over on the nightstand: a knock, and the milk running off the edge. */
    static void spill(ServerPlayer p,BlockPos b,GuestSite.Room room,CompoundTag own){
        own.putBoolean("Spilt",true);own.putInt("Milk",SPILT);GuestSite.glass(p.serverLevel(),b,room,SPILT);
        var at=Vec3.atBottomCenterOf(b.offset(room.nightstand())).add(0,.7,0);
        hear(p,SoundEvents.GLASS_HIT,at,.7F,1.3F);hear(p,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,at.add(0,-.5,0),.8F,.9F);
    }
    /** Whether the reader is looking at a point, to within this much (1 is dead ahead, 0 square to the side, below it behind them). */
    static boolean looking(ServerPlayer p,Vec3 at,double within){var to=at.subtract(p.getEyePosition());return to.lengthSqr()>1e-4&&p.getLookAngle().dot(to.normalize())>within;}
    /** A sound at a point for this reader alone. */
    static void hear(ServerPlayer p,net.minecraft.sounds.SoundEvent sound,Vec3 at,float volume,float pitch){
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),SoundSource.AMBIENT,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));
    }

    // ------------------------------------------------------------------------------------------------ waking someone
    /** A hand on a sleeping reader in the house wakes them; so does a hand on the thing astride them. */
    @SubscribeEvent(priority=EventPriority.HIGH) public static void shake(PlayerInteractEvent.EntityInteract e){
        if(e.getLevel().isClientSide()||e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p))return;
        if(LiteraryVignettes.current(p)!=PLACE)return;var b=base(p);if(b==null)return;
        ServerPlayer them=e.getTarget() instanceof ServerPlayer q?q
            :e.getTarget() instanceof LiteraryActor a&&is(a)&&a.phase()==LINEN&&a.gesture()==ASTRIDE?sleeper(p.server,b,GuestSite.roomAt(rel(a.position(),b))):null;
        if(them==null||them==p||LiteraryVignettes.current(them)!=PLACE||!b.equals(base(them)))return;
        if(shake(p,them)){e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);}
    }
    /** The reader asleep in a room's bed here, if any. */
    static @Nullable ServerPlayer sleeper(MinecraftServer s,BlockPos b,int room){
        for(var q:group(s,b)){var o=own(q);var r=room(o);if(r!=null&&r.n()==room&&o.getInt("Lying")>0)return q;}return null;
    }
    /** One reader shaking another; true when the other was asleep here. Public for the tests. */
    public static boolean shake(ServerPlayer p,ServerPlayer them){
        var b=base(them);if(b==null)return false;var theirs=own(them);var room=room(theirs);int lying=theirs.getInt("Lying");
        if(room==null||lying<=0)return false;
        String name=p.getGameProfile().getName();
        if(theirs.getInt("Watch")>0){
            theirs.putInt("Fed",Math.max(0,fed(theirs)-1));theirs.remove("Watch");theirs.putInt("How",QUIET);theirs.putString("WokenBy",name);theirs.putBoolean("Spared",true);
            HousePackets.send(them,new HeldViewPayload(0,0,0,0,0,0));HousePackets.send(them,new HouseFadePayload(1,0,FADE_OUT));
        }else if(lying<DECIDE){
            // Shaken before the night is decided: no night at all yet, only a reader awake again in the dark room.
            drop(them,theirs);save(them,theirs);cue(them,OffSeasonTexts.SHAKEN);cue(p,OffSeasonTexts.WOKE_THEM);return true;
        }
        else{cue(p,OffSeasonTexts.CANT_WAKE);return true;}
        wake(them,b,room,theirs);save(them,theirs);
        var mine=own(p);mine.putString("Woke",them.getGameProfile().getName());save(p,mine);
        cue(p,OffSeasonTexts.WOKE_THEM);
        return true;
    }
    /** 0.4.826: a blow on a reader asleep in the house wakes them as a hand does, and does them no harm. */
    @SubscribeEvent(priority=EventPriority.HIGH) public static void strike(AttackEntityEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof ServerPlayer them)||them==p||LiteraryVignettes.current(p)!=PLACE||LiteraryVignettes.current(them)!=PLACE)return;
        var b=base(p);if(b!=null&&b.equals(base(them))&&shake(p,them))e.setCanceled(true);
    }
    /** 0.4.826: a blow on the thing is this house's to answer, and never a blow on a person. On a sleeper's chest, it wakes them, as a hand on it does; on the edge of the spare bed, nobody is there. */
    public static boolean struck(ServerPlayer p,LiteraryActor a){
        if(!is(a)||a.phase()!=LINEN)return false;
        var b=base(p);if(b==null)return true;int n=GuestSite.roomAt(rel(a.position(),b));
        if(a.gesture()==ASTRIDE){var them=sleeper(p.server,b,n);if(them!=null&&them!=p)shake(p,them);return true;}
        for(var q:group(p.server,b)){var own=own(q);var r=room(own);if(r==null||r.n()!=n)continue;
            own.remove("Glimpse");own.remove("Looking");if(own.getBoolean("Called"))own.putBoolean("CalledSeen",true);save(q,own);}
        a.discard();cue(p,OffSeasonTexts.CALLED_SEEN);return true;
    }
    /** A reader in a guest bed here stays asleep, whatever the hour, until the night lets them up. */
    @SubscribeEvent public static void keepSleeping(CanContinueSleepingEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;if(inGuestBed(p))e.setContinueSleeping(true);
    }

    /** Lying in one of the guesthouse's beds: never long enough to pass a level's night (mixin.NotYetSleepMixin). */
    public static boolean inGuestBed(net.minecraft.world.entity.player.Player p){
        var at=p.getSleepingPos().orElse(null);return at!=null&&OffSeasonBlock.is(p.level().getBlockState(at),OffSeasonBlock.Kind.BED);
    }

    /** A night in progress dropped: out of bed, the dark and the view from above lifted, as if they had not lain down. */
    static void drop(ServerPlayer p,CompoundTag own){
        if(own.getInt("Watch")>0)own.putInt("Fed",Math.max(0,fed(own)-1));
        own.remove("Lying");own.remove("Watch");own.remove("How");
        if(p.isSleeping())p.stopSleeping();
        HousePackets.send(p,new HeldViewPayload(0,0,0,0,0,0));HousePackets.send(p,new HouseFadePayload(1,0,FADE_OUT));
    }
    /** A reader who logged off in the night comes back with that night dropped; 0.4.826: and one whose room has been let to somebody else meanwhile is given another, as at the door. */
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);boolean night=own.getInt("Lying")>0||own.getInt("Watch")>0;
        if(night)drop(p,own);
        var b=inside(p)?base(p):null;var room=room(own);boolean let=false;
        if(b!=null&&room!=null)for(var q:group(p.server,b))if(q!=p){var r=room(own(q));let|=r!=null&&r.n()==room.n();}
        if(let)arrive(p,b,own);
        if(night||let)LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){TOUCHED.remove(e.getEntity().getUUID());}

    public static void clearAll(){TOUCHED.clear();}
}
