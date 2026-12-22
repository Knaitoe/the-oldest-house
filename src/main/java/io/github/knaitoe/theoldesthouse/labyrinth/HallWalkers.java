package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.820 (the owner: "have the house's original NPCs - Truant, Holloway, The Mother of Strays - roam certain corridors. Truant
 * should appear in earlier segments and then throughout, Holloway should start to appear in middle segments, and the Mother in
 * later segments"; and, on the plan: "Their behavior should be a continued extension of their characters. Truant helping or
 * harassing the player, asking for more. Holloway, sharp and paranoid", "Holloway should also be able to warn the player of nearby
 * dangers/hazard rooms").
 * <p>
 * Now and then a plain gray corridor has one of them in it. What a corridor is "in" is the reader's own depth when they come in:
 * Truant from the third hall on, Holloway from the deep halls ({@link LabyrinthPacing#DEEP_DEPTH}). The Mother's later visits are
 * her own ambient ones, made likelier in the dark halls ({@link LabyrinthEncounters}); she is not changed.
 * <p>
 * Each is one person. Johnny is not in a corridor while he is with somebody in a place of his own or at the kitchen table, and goes
 * when somebody comes into one of his places; Holloway is not while somebody is at his camp or at the table, nor ever once he is
 * dead. Everyone in the corridor sees the same man. Nobody is put in or taken out where anybody can see.
 * <ul>
 * <li><b>Johnny</b> is himself, on his own record ({@link Truant}): every corridor meeting is a meeting, his talk is his talk, and
 * what he does is one of his turns. He lights a reader to their way on and stands by the door for them (a help, counted); or, to a
 * reader past twenty passes with nobody newer in the corridor, he stands in that doorway ("Not yet."), covers their light and holds
 * their wrist, or keeps behind them until they look round ("You skipped something.").</li>
 * <li><b>Holloway</b> checks the corridor's doors one by one, counting, and never has his back to a reader once he has seen one. He
 * wants hands where he can see them: a reader who shows him empty hands is told, quietly, which of their own doors here not to
 * take, and what follows them. A thief from his camp gets a crossbow and nothing else; one who ran from him, a bolt into the wall.
 * He leaves backing out.</li>
 * </ul>
 * No Witness, no account, no ending.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class HallWalkers {
    private HallWalkers(){}
    public enum Who{TRUANT,HOLLOWAY}
    public enum Mode{HELP,DOORWAY,COVER,FOLLOW,PATROL}
    /** Holloway's corridor body: a stranger phase in his kitchen clothes (the same man as at his camp), crossbow in hand. */
    public static final int HOLLOWAY=377;
    public static final String TAG="HallWalker0820",SINCE="HallWalkerSince0820";
    /** Who may be met from which depth: Johnny early and on, Holloway from the middle. */
    public static final int TRUANT_FROM=3,HOLLOWAY_FROM=LabyrinthPacing.DEEP_DEPTH;
    /** About one corridor in five, never two running for one reader, and nobody stays longer than two minutes. */
    public static final int CHANCE=5,GAP=1,LIFE=2400;
    static final double WALK=.09,BACK=.07,NEAR=3,SPAWN_FAR=8;
    /** Holloway's hands check: how long empty hands must be shown, how near a full one may come before he backs off. */
    public static final int HANDS=40;
    static final double HOLLOWAY_SEES=12,TOO_CLOSE=4;
    /** Tests: the next arrival rolls, for this one if it is free. */
    public static boolean force;public static @Nullable Who forceWho;public static @Nullable Mode forceMode;
    static final Map<LabyrinthPlace,Walk> WALKS=new EnumMap<>(LabyrinthPlace.class);

    public static final class Walk{
        final Who who;final LabyrinthPlace place;final UUID body,lead;Mode mode;final long born;
        @Nullable LabyrinthData.Door door;@Nullable Vec3 stand,exit;
        int stage;long stageAt,leavingAt=-1;boolean leaving,aside,said;int patrol,checking;
        final Map<UUID,Integer> pushes=new HashMap<>(),hands=new HashMap<>();final Set<UUID> seen=new HashSet<>(),warned=new HashSet<>(),greeted=new HashSet<>();
        /** 0.4.826: he has been told something here, or has told somebody he asks for nothing: the doorway is no longer his to stand in. */
        boolean satisfied;
        /** 0.4.826: whom he has tried the door for since they came up to it, and when he last did for each. */
        final Set<UUID> tried=new HashSet<>();final Map<UUID,Long> triedAt=new HashMap<>();
        /** 0.4.821: the corner he peeks round (a hidden cell, and the way he leans out of it), how often he has, and the doors he has opened. */
        @Nullable Vec3 corner,lean;boolean lurked;int peeks,looked,opened,emptyAt=-1;
        /** 0.4.824: furniture heard dragged somewhere out of sight; he goes to see about it. */
        @Nullable Vec3 noise;long noiseAt;boolean noiseSaid;
        /** 0.4.824, slice 4: where his last stride came up through the floor. */
        @Nullable Vec3 stride;
        /** 0.4.824, design 5.4: the piece that moves he is held against, and for how many of his ticks running. */
        @Nullable BlockPos against;int stuck;
        /** 0.4.824, design 7.2: what Holloway has counted against whom this walk (reader/kind), and their standing as this walk knows it. */
        final Set<String> noted=new HashSet<>();final Map<UUID,Integer> standing=new HashMap<>();
        /**
         * 0.4.824, design 7.4: where he last had a reader in his sight, and when (per reader, for Holloway); for Johnny, where he
         * last had the one he is with, and since when he has not.
         */
        final Map<UUID,Long> sawAt=new HashMap<>();final Map<UUID,Vec3> seenAt=new HashMap<>();@Nullable Vec3 lastAt,had;long lostAt=-1,lookAt=-1;float lookYaw;
        Walk(Who who,LabyrinthPlace place,UUID body,UUID lead,Mode mode,long born){this.who=who;this.place=place;this.body=body;this.lead=lead;this.mode=mode;this.born=born;}
    }

    // ------------------------------------------------------------------ who, where
    /** Who may be met at this depth, before anyone's whereabouts are asked. */
    public static EnumSet<Who> who(int depth){var out=EnumSet.noneOf(Who.class);if(depth>=TRUANT_FROM)out.add(Who.TRUANT);if(depth>=HOLLOWAY_FROM)out.add(Who.HOLLOWAY);return out;}
    public static boolean is(LiteraryActor a){return a.getPersistentData().getBoolean(TAG);}
    public static boolean walking(Who who){for(var w:WALKS.values())if(w.who==who)return true;return false;}
    /** Whether the one man is free to be in a corridor: not walking another, not with somebody where he lives, not at the table. */
    public static boolean free(MinecraftServer s,Who who){
        if(walking(who))return false;
        var data=LabyrinthData.get(s);
        if(who==Who.TRUANT)return !Truant.withSomeone()&&!atTable(s,KitchenVisitors.JOHNNY);
        if(data.state(HollowayVignette.ID).getBoolean("ActorDead")||atTable(s,KitchenVisitors.HOLLOWAY))return false;
        for(var p:s.getPlayerList().getPlayers())if(HollowayVignette.inside(p))return false;
        return true;
    }
    private static boolean atTable(MinecraftServer s,int phase){
        var l=s.getLevel(HouseDimensions.INTERIOR);if(l==null)return false;
        for(var e:l.getAllEntities())if(e instanceof LiteraryActor a&&a.isAlive()&&a.role()==LiteraryActor.STRANGER&&a.phase()==phase&&!is(a))return true;
        return false;
    }
    /** For tests and the other halves: the man walking this corridor now, if any. */
    public static @Nullable LiteraryActor walker(ServerLevel l,LabyrinthPlace place){var w=WALKS.get(place);return w==null||!(l.getEntity(w.body) instanceof LiteraryActor a)||!a.isAlive()?null:a;}
    public static @Nullable Vec3 stand(LabyrinthPlace place){var w=WALKS.get(place);return w==null?null:w.stand;}
    public static @Nullable LabyrinthData.Door door(LabyrinthPlace place){var w=WALKS.get(place);return w==null?null:w.door;}
    public static boolean aside(LabyrinthPlace place){var w=WALKS.get(place);return w!=null&&w.aside;}
    public static boolean leaving(LabyrinthPlace place){var w=WALKS.get(place);return w!=null&&w.leaving;}
    public static @Nullable Mode mode(LabyrinthPlace place){var w=WALKS.get(place);return w==null?null:w.mode;}
    public static @Nullable Vec3 corner(LabyrinthPlace place){var w=WALKS.get(place);return w==null?null:w.corner;}
    public static int opened(LabyrinthPlace place){var w=WALKS.get(place);return w==null?0:w.opened;}
    /** How long a dragged chair keeps his attention. */
    public static final int NOISE_FOR=200;
    /**
     * 0.4.824: furniture dragged across a floor carries into the corridor. Whoever of the House's own is walking it, and cannot see
     * who did it, turns from what they were doing and comes toward the sound. True if anyone heard.
     */
    public static boolean heard(ServerLevel l,ServerPlayer mover,BlockPos at,boolean heavy){return heard(l,mover,at,heavy?24:14);}
    /** 0.4.824, slice 4: how far a light noise carries: a drawer yanked open, a knock on a door. A chair dragged carries 14, a heavy piece 24. */
    public static final double LIGHT=10;
    /** A floor: a noise carries no more than this many blocks up or down. */
    public static final int FLOOR=3;
    /** A noise of a given reach, heard by whoever walks the place it is made in, on that floor, and cannot see who made it. */
    public static boolean heard(ServerLevel l,ServerPlayer mover,BlockPos at,double reach){
        boolean any=false;
        for(var w:WALKS.values()){
            if(w.leaving||!(l.getEntity(w.body) instanceof LiteraryActor a)||!a.isAlive()||!carries(l,w.place,at,a)
                    ||a.distanceToSqr(Vec3.atBottomCenterOf(at))>reach*reach)continue;
            // 0.4.824, design 7.2: a noise he watched them make is not one he goes looking for; it is one he holds against them.
            // Holloway watches only as far as he makes a reader out; a noise from farther off is one he comes to see about.
            if(w.who==Who.HOLLOWAY?HollowayHalls.sees(a,w,mover,LabyrinthData.get(l.getServer())):sees(a,w,mover)){if(w.who==Who.HOLLOWAY)HollowayHalls.heardInSight(a,w,mover);continue;}
            w.noise=Vec3.atBottomCenterOf(at);w.noiseAt=l.getGameTime();any=true;
        }
        return any;
    }
    /** Whether a sound made at a position carries to the one walking a place: made in that place, and on the floor he walks. */
    public static boolean carries(ServerLevel l,LabyrinthPlace place,BlockPos at,net.minecraft.world.entity.Entity a){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();
        return origin!=null&&a.level()==l&&Math.abs(a.getBlockY()-at.getY())<=FLOOR&&LabyrinthPlaces.placeAt(origin,at)==place;
    }

    // ------------------------------------------------------------------ an ear to the floor
    /** 0.4.824, slice 4: how loud a stride of his comes up through the floor to a reader lying on it (a unit of volume carries 16 blocks). */
    public static final float UNDERFOOT_VOLUME=2F;
    /** The men whose steps a reader lying on the floor hears through it: walking the reader's own place, on the reader's floor. */
    public static List<LiteraryActor> underfoot(ServerPlayer p){
        if(!lying(p)||!HouseGround.stands(p))return List.of();
        var l=p.serverLevel();var out=new ArrayList<LiteraryActor>();double reach=16*UNDERFOOT_VOLUME;
        for(var w:WALKS.values())
            if(l.getEntity(w.body) instanceof LiteraryActor a&&a.isAlive()&&carries(l,w.place,p.blockPosition(),a)&&a.distanceToSqr(p)<=reach*reach)out.add(a);
        return out;
    }
    /** Down on the floor: crawled under something or flat where there is no room to stand, or asleep; never swimming. */
    static boolean lying(ServerPlayer p){
        return !p.isInWater()&&(p.getForcedPose()==net.minecraft.world.entity.Pose.SWIMMING||p.getPose()==net.minecraft.world.entity.Pose.SWIMMING)||p.isSleeping();
    }
    /** Each stride he takes comes up through the floor to whoever lies on it in his place, and to nobody standing. */
    static void strides(ServerLevel l,LiteraryActor a,Walk w){
        var at=a.position();
        if(w.stride!=null&&a.level()==l&&new Vec3(at.x-w.stride.x,0,at.z-w.stride.z).lengthSqr()<1.44)return;
        boolean first=w.stride==null;w.stride=at;
        if(first)return;
        var on=a.getOnPos();var step=l.getBlockState(on).getSoundType(l,on,a).getStepSound();
        if(step==SoundEvents.EMPTY)step=SoundEvents.STONE_STEP;
        var sound=net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(step);
        for(var p:l.players())if(underfoot(p).contains(a))
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(sound,a.getSoundSource(),at.x,at.y,at.z,UNDERFOOT_VOLUME,.62F,l.random.nextLong()));
    }
    public static @Nullable Vec3 noise(LabyrinthPlace place){var w=WALKS.get(place);return w==null?null:w.noise;}
    static boolean listening(Walk w,long now){if(w.noise!=null&&now-w.noiseAt>NOISE_FOR)w.noise=null;return w.noise!=null;}
    static @Nullable Walk walkOf(LiteraryActor a){for(var w:WALKS.values())if(w.body.equals(a.getUUID()))return w;return null;}

    // ------------------------------------------------------------------ coming in
    /** A reader into a plain corridor: if nobody is walking it, perhaps somebody is. */
    public static void onArrive(ServerPlayer p,LabyrinthPlace place){
        if(p.isSpectator()||!p.isAlive()||!LabyrinthPacing.ordinary(place)||!p.serverLevel().dimension().equals(HouseDimensions.INTERIOR))return;
        var tag=p.getPersistentData();int since=tag.getInt(SINCE)+1;
        if(WALKS.containsKey(place)){tag.putInt(SINCE,0);return;}
        var data=LabyrinthData.get(p.server);int depth=data.returnDepth(p.getUUID());
        if(!force&&(since<=GAP||p.getRandom().nextInt(CHANCE)!=0)){tag.putInt(SINCE,since);return;}
        var can=new ArrayList<Who>();for(var w:who(depth))if(free(p.server,w)&&(forceWho==null||forceWho==w))can.add(w);
        if(can.isEmpty()){tag.putInt(SINCE,since);return;}
        var who=can.get(p.getRandom().nextInt(can.size()));
        if(come(p,place,who)!=null){tag.putInt(SINCE,0);force=false;forceWho=null;}else tag.putInt(SINCE,since);
    }
    /** Somebody put into the corridor where no one can see, across it from the reader. */
    static @Nullable LiteraryActor come(ServerPlayer p,LabyrinthPlace place,Who who){
        var l=p.serverLevel();var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return null;
        var b=LabyrinthPlaces.base(origin,place);if(b==null)return null;
        var spot=hidden(l,place,b,p);if(spot==null)return null;
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(place,null);a.appearance(LiteraryActor.STRANGER,who==Who.TRUANT?Truant.FACE:HOLLOWAY);a.setNoGravity(true);a.setInvulnerable(true);
        a.getPersistentData().putBoolean(TAG,true);
        if(who==Who.HOLLOWAY)a.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.CROSSBOW));
        var d=p.position().subtract(spot);float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
        a.moveTo(spot.x,spot.y,spot.z,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);
        if(!l.addFreshEntity(a))return null;
        var data=LabyrinthData.get(p.server);
        Mode mode=who==Who.HOLLOWAY?Mode.PATROL:truantTurn(p,place);
        var w=new Walk(who,place,a.getUUID(),p.getUUID(),mode,l.getGameTime());
        if(who==Who.TRUANT){
            w.door=wayOn(data,p.getUUID(),place);
            if(w.door==null&&(mode==Mode.HELP||mode==Mode.DOORWAY))w.mode=mode=Mode.FOLLOW;
            if(w.door!=null)w.stand=mode==Mode.DOORWAY?front(l,w.door):beside(l,w.door);
            if(w.stand==null&&(mode==Mode.HELP||mode==Mode.DOORWAY))w.mode=Mode.FOLLOW;
            if(mode==Mode.HELP||mode==Mode.COVER)Truant.gesture(a,Truant.LAMP);
        }
        WALKS.put(place,w);
        return a;
    }
    /** Johnny's turn for this meeting, by his own rules: nothing hostile until twenty passes, nor with anyone newer here. */
    static Mode truantTurn(ServerPlayer p,LabyrinthPlace place){
        if(forceMode!=null){var m=forceMode;forceMode=null;return m;}
        var own=Truant.record(p.server,p.getUUID());
        if(!Truant.collecting(own,Truant.deepest(p.server,p.getUUID()))||Truant.gated(readers(p.server,place)))return Mode.HELP;
        int r=p.getRandom().nextInt(10);
        if(Truant.harmed(own))return r<7?Mode.HELP:Mode.FOLLOW;
        return r<4?Mode.HELP:r<7?Mode.FOLLOW:p.getRandom().nextBoolean()?Mode.DOORWAY:Mode.COVER;
    }
    /** The reader's own way on from this corridor, as their doors here are dealt. */
    static @Nullable LabyrinthData.Door wayOn(LabyrinthData data,UUID id,LabyrinthPlace place){
        LabyrinthData.Door any=null;
        for(var door:LabyrinthDealer.dealtDoors(data,place)){if(data.deal(id,door)==null)continue;if(LabyrinthDealer.wayOn(data,id,door)&&danger(dealt(data,id,door))==null)return door;if(any==null)any=door;}
        return any;
    }
    static @Nullable LabyrinthPlace dealt(LabyrinthData data,UUID id,LabyrinthData.Door door){var d=data.deal(id,door);return d==null?null:LabyrinthPlace.byId(d.place());}
    /** The cell in front of a door, on the corridor side; and one beside that, where a man holding it stands. */
    static @Nullable Vec3 front(ServerLevel l,LabyrinthData.Door door){
        for(var dir:new Direction[]{door.facing,door.facing.getOpposite()}){var c=door.lower.relative(dir);if(clear(l,c))return Vec3.atBottomCenterOf(c);}
        return null;
    }
    static @Nullable Vec3 beside(ServerLevel l,LabyrinthData.Door door){
        var f=front(l,door);if(f==null)return null;var c=BlockPos.containing(f);
        for(var dir:new Direction[]{door.facing.getClockWise(),door.facing.getCounterClockWise()}){var s=c.relative(dir);if(clear(l,s))return Vec3.atBottomCenterOf(s);}
        return f;
    }
    static boolean clear(ServerLevel l,BlockPos feet){
        if(!l.getBlockState(feet.below()).isCollisionShapeFullBlock(l,feet.below()))return false;
        for(int y=0;y<2;y++)if(!l.getBlockState(feet.above(y)).getCollisionShape(l,feet.above(y)).isEmpty())return false;
        return true;
    }
    /** A clear standing place nobody can see, as far from the reader as the corridor allows and never nearer than eight blocks. */
    static @Nullable Vec3 hidden(ServerLevel l,LabyrinthPlace place,BlockPos b,ServerPlayer p){
        var box=place.room();Vec3 best=null;double far=-1;
        for(int x=box.minX()+1;x<box.maxX();x++)for(int z=box.minZ()+1;z<box.maxZ();z++){
            var feet=b.offset(x,0,z);if(!clear(l,feet))continue;var at=Vec3.atBottomCenterOf(feet);double d=p.distanceToSqr(at);
            if(d<SPAWN_FAR*SPAWN_FAR||watched(l,at))continue;
            if(d>far){far=d;best=at;}
        }
        return best;
    }
    static boolean watched(ServerLevel l,Vec3 feet){return HouseWatchers.isWatched(l,feet.add(0,1.6,0))||HouseWatchers.isWatched(l,feet.add(0,.8,0));}
    static List<ServerPlayer> readers(MinecraftServer s,LabyrinthPlace place){
        var origin=HouseSavedData.get(s).houseOrigin();var out=new ArrayList<ServerPlayer>();if(origin==null)return out;
        for(var p:s.getPlayerList().getPlayers())if(p.isAlive()&&!p.isSpectator()&&p.level().dimension().equals(HouseDimensions.INTERIOR)&&LabyrinthPlaces.placeAt(origin,p.blockPosition())==place)out.add(p);
        return out;
    }
    /** 0.4.826: whether he bars somebody's way on, or is on his way to it, and has not been told anything yet. */
    static boolean bars(LiteraryActor a){var w=walkOf(a);return w!=null&&w.mode==Mode.DOORWAY&&!w.aside&&!w.leaving&&!w.satisfied;}
    /** 0.4.826: told a story, new to him or not, or done asking: he will stand aside, whoever it was that told him. */
    static void satisfied(LiteraryActor a){var w=walkOf(a);if(w!=null)w.satisfied=true;}

    // ------------------------------------------------------------------ the clock
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){tickAll(e.getServer());}
    /** One tick of every corridor walk. Public for tests, whose players are not ticked by the server. */
    public static void tickAll(MinecraftServer s){
        if(WALKS.isEmpty())return;var l=s.getLevel(HouseDimensions.INTERIOR);if(l==null){WALKS.clear();return;}
        for(var w:new ArrayList<>(WALKS.values())){
            if(!(l.getEntity(w.body) instanceof LiteraryActor a)||!a.isAlive()){WALKS.remove(w.place);continue;}
            step(l,a,w,readers(s,w.place));
            if(a.isAlive()){strides(l,a,w);shove(l,a,w);}
        }
    }
    /** 0.4.824, design 5.4: how long one of them stands held against a piece that moves before he puts it aside, in his ticks. */
    public static final int STUCK=40;
    /**
     * 0.4.824, design 5.4 (the owner: "No to permanent barricades"): held against a piece that moves for {@link #STUCK} ticks
     * running, he puts it a cell aside ({@link DomesticChairs#shove}), heard as a drag is, and goes on: a barricade buys seconds.
     * A wall holds him as it always has.
     */
    static void shove(ServerLevel l,LiteraryActor a,Walk w){
        var step=Truant.blocked(a);var piece=step==null?null:against(l,a,step);
        if(piece==null){w.against=null;w.stuck=0;return;}
        if(!piece.equals(w.against)){w.against=piece;w.stuck=0;}
        if(++w.stuck<STUCK)return;
        w.against=null;w.stuck=0;
        DomesticChairs.shove(l,a,piece,net.minecraft.core.Direction.getNearest(step.x,0,step.z));
    }
    /** The piece that moves which this step would walk him into, if any. */
    static @Nullable BlockPos against(ServerLevel l,LiteraryActor a,Vec3 step){
        var box=a.getBoundingBox().move(step);
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX-1e-7,box.maxY-1e-7,box.maxZ-1e-7))){
            var s=l.getBlockState(at);if(!DomesticChairs.movable(s))continue;
            for(var part:s.getCollisionShape(l,at).toAabbs())if(part.move(at).intersects(box))return at.immutable();
        }
        return null;
    }
    static void step(ServerLevel l,LiteraryActor a,Walk w,List<ServerPlayer> readers){
        long now=l.getGameTime();
        if(!w.leaving&&(now-w.born>LIFE||w.who==Who.TRUANT&&Truant.withSomeone()||w.who==Who.HOLLOWAY&&!stillFree(l.getServer())))leave(l,a,w,readers);
        if(readers.isEmpty()){if(!watched(l,a.position()))gone(a,w);return;}
        // A reader lying hidden under a hall table whom he passes close by and does not find: the hiding is spent there (design 6.3).
        for(var p:readers)if(p.distanceToSqr(a)<=HouseHiding.PASS*HouseHiding.PASS&&HouseHiding.unseen(p)&&(w.who==Who.TRUANT||!w.seen.contains(p.getUUID())))HouseHiding.passed(p);
        if(w.leaving){
            if(w.exit!=null){if(w.who==Who.HOLLOWAY){backTo(a,w.exit,BACK);faceNearest(a,readers);HollowayHalls.followed(a,w,readers,now);}else{Truant.walkClear(a,w.exit,WALK);Truant.face(a,w.exit);}}
            if(now-w.leavingAt>20&&!watched(l,a.position()))gone(a,w);
            return;
        }
        if(w.who==Who.TRUANT){
            if(a.gesture()==Truant.FLINCH)return;
            for(var p:readers)if(p.hasLineOfSight(a)&&p.distanceToSqr(a)<=144){Truant.met(p,a,now);if(w.seen.add(p.getUUID()))LabyrinthData.get(p.server).sawTruant(p.getUUID());}
            var lead=lead(w,readers);
            switch(w.mode){
                case HELP->help(l,a,w,lead,readers);
                case DOORWAY->doorway(l,a,w,lead,readers);
                case COVER->cover(l,a,w,lead,readers);
                case FOLLOW->follow(l,a,w,lead);
                default->{}
            }
        }else HollowayHalls.step(l,a,w,readers);
    }
    static boolean stillFree(MinecraftServer s){
        if(LabyrinthData.get(s).state(HollowayVignette.ID).getBoolean("ActorDead"))return false;
        for(var p:s.getPlayerList().getPlayers())if(HollowayVignette.inside(p))return false;
        return true;
    }
    static ServerPlayer lead(Walk w,List<ServerPlayer> readers){for(var p:readers)if(p.getUUID().equals(w.lead))return p;return readers.get(0);}
    static ServerPlayer nearest(LiteraryActor a,List<ServerPlayer> readers){ServerPlayer best=readers.get(0);for(var p:readers)if(p.distanceToSqr(a)<best.distanceToSqr(a))best=p;return best;}
    /** He faces the nearest reader he can see; one behind a shut door, a hood or the stone, or hidden under a table, he cannot. */
    static void faceNearest(LiteraryActor a,List<ServerPlayer> readers){
        ServerPlayer best=null;var w=walkOf(a);
        for(var p:readers)if((best==null||p.distanceToSqr(a)<best.distanceToSqr(a))&&(w==null?a.hasLineOfSight(p):sees(a,w,p)))best=p;
        if(best!=null)Truant.face(a,best.getEyePosition());
    }
    /**
     * 0.4.824, design 7.4: whether the man walking sees a reader now. By the game's own ray, eye to eye, so a shut cupboard door, a
     * porter's hood and the stone of a niche stop it; and not a reader lying under a hall table on what the elk carcasses taught
     * them, unless Holloway has already seen them ({@link HouseHiding}).
     */
    static boolean sees(LiteraryActor a,Walk w,ServerPlayer p){
        if(HouseHiding.unseen(p)&&(w.who==Who.TRUANT||!w.seen.contains(p.getUUID())))return false;
        return a.hasLineOfSight(p);
    }
    /**
     * He has lost the reader he was with: he goes to where he last had them, stands there looking, and goes. True once he has
     * given them up. Seen again before then, he has them again.
     */
    static boolean lost(ServerLevel l,LiteraryActor a,Walk w,ServerPlayer lead){
        long now=l.getGameTime();
        if(w.lostAt<0){w.lostAt=now;w.lookAt=-1;}
        if(w.had==null){leave(l,a,w,List.of(lead));return true;}
        if(w.lookAt<0&&(a.position().distanceToSqr(w.had)<=1.2*1.2||now-w.lostAt>GO)){w.lookAt=now;w.lookYaw=a.getYRot();}
        if(w.lookAt>=0&&now-w.lookAt>LOOK){leave(l,a,w,List.of(lead));return true;}
        Truant.gesture(a,0);
        if(w.lookAt<0){Truant.walkClear(a,w.had,WALK);Truant.face(a,w.had.add(0,1.5,0));return false;}
        // There, he looks one way and the other, slowly.
        float yaw=w.lookYaw+(float)(Math.sin((now-w.lookAt)*.07)*70);a.setYRot(yaw);a.setYBodyRot(yaw);a.setYHeadRot(yaw);
        return false;
    }
    /** How long he takes at most to get to where he last had a reader he has lost, and how long he stands there looking. */
    public static final int GO=240,LOOK=80;
    /** Whether he has lost the reader he came for: he had them once, or has come up to where they are, and cannot see them now. */
    static boolean losing(Walk w,LiteraryActor a,ServerPlayer lead,double near){
        if(w.had!=null)return true;
        if(lead.distanceToSqr(a)>near*near)return false;
        w.had=lead.position();return true;
    }
    /** Moving without turning round: the step is taken, the face stays where it was. */
    static void backTo(LiteraryActor a,Vec3 to,double speed){float yaw=a.getYRot();Truant.walkClear(a,to,speed);a.setYRot(yaw);a.setYBodyRot(yaw);a.setYHeadRot(yaw);}
    /** Going: to the far end of the corridor from whoever is in it, and gone from there once nobody is looking. */
    static void leave(ServerLevel l,LiteraryActor a,Walk w,List<ServerPlayer> readers){
        if(w.leaving)return;w.leaving=true;w.leavingAt=l.getGameTime();
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();var b=origin==null?null:LabyrinthPlaces.base(origin,w.place);
        if(b!=null&&!readers.isEmpty()){var box=w.place.room();double far=-1;
            for(int x=box.minX()+1;x<box.maxX();x++)for(int z=box.minZ()+1;z<box.maxZ();z++){var feet=b.offset(x,0,z);if(!clear(l,feet))continue;var at=Vec3.atBottomCenterOf(feet);
                double d=Double.MAX_VALUE;for(var p:readers)d=Math.min(d,p.distanceToSqr(at));if(d>far){far=d;w.exit=at;}}}
        if(w.who==Who.TRUANT&&a.gesture()!=Truant.FLINCH)Truant.gesture(a,0);
    }
    static void gone(LiteraryActor a,Walk w){a.discard();WALKS.remove(w.place);}

    // ------------------------------------------------------------------ Johnny's turns
    /** He walks ahead to the reader's way on with his lamp up, and stands holding by it until they have gone through. */
    static void help(ServerLevel l,LiteraryActor a,Walk w,ServerPlayer lead,List<ServerPlayer> readers){
        if(w.stand==null){leave(l,a,w,readers);return;}
        if(w.stage==0){
            // Walked to his place by the door; one he cannot reach in thirty seconds he holds from where he is.
            if(a.position().distanceToSqr(w.stand)>.04&&l.getGameTime()-w.born<600){Truant.walkClear(a,w.stand,WALK);Truant.face(a,w.stand);return;}
            w.stage=1;
        }
        if(w.stage==1){Truant.gesture(a,Truant.HOLD);watch(a,w,lead,true);
            if(lead.distanceToSqr(w.stand)<=NEAR*NEAR&&sees(a,w,lead)){w.stage=2;Truant.say(a,TruantTexts.HOLDING);Truant.helped(lead,Truant.HELP_DOOR);}
        }else if(w.stage==2)watch(a,w,lead,true);
        if(w.stage>=1)opens(l,a,w,readers);
    }
    /**
     * 0.4.824, design 7.4: his face is on the reader while he can see them. One he cannot see he does not watch: holding a door, he
     * looks to the door; in a doorway, he keeps looking the way he was.
     */
    static void watch(LiteraryActor a,Walk w,ServerPlayer lead,boolean toDoor){
        if(sees(a,w,lead))Truant.face(a,lead.getEyePosition());
        else if(toDoor&&w.door!=null)Truant.face(a,Vec3.atCenterOf(w.door.lower));
    }
    /**
     * 0.4.821 (owner: "opening doors for players"): whoever comes right up to the door he is by, facing it, he opens it for: his hand
     * goes to it, it swings, and they are through, as if they had opened it themselves. Everyone in the corridor alike, each to their
     * own door beyond it. Once he has opened it and nobody is by it any more, he lets it go and is gone. 0.4.826: a door need not open
     * at once, or for this reader at all, so he tries it once for each time they come up to it, and leaves it {@link #AGAIN} ticks
     * before he tries it for them again; one that stays shut is not heard swinging, and he says nothing.
     */
    static void opens(ServerLevel l,LiteraryActor a,Walk w,List<ServerPlayer> readers){
        if(w.door==null)return;long now=l.getGameTime();
        for(var p:readers){
            if(LabyrinthDoors.isBusy(p))continue;var id=p.getUUID();
            if(!atDoor(p,w.door)){w.tried.remove(id);continue;}
            var last=w.triedAt.get(id);if(w.tried.contains(id)||last!=null&&now-last<AGAIN)continue;
            w.tried.add(id);w.triedAt.put(id,now);
            Truant.gesture(a,Truant.HOLD);Truant.face(a,Vec3.atCenterOf(w.door.lower));
            var was=p.position();LabyrinthDoors.use(p,w.door);
            if(!LabyrinthDoors.isBusy(p)&&p.level()==l&&p.position().equals(was))continue;
            if(w.opened==0)Truant.say(a,TruantTexts.AFTER_YOU);
            w.opened++;w.emptyAt=-1;
            l.playSound(null,w.door.lower,SoundEvents.WOODEN_DOOR_OPEN,SoundSource.BLOCKS,1F,.95F);
        }
        if(w.opened==0)return;
        boolean by=false;for(var p:readers)if(p.distanceToSqr(Vec3.atBottomCenterOf(w.door.lower))<4*4)by=true;
        if(by){w.emptyAt=-1;return;}
        if(w.emptyAt<0)w.emptyAt=(int)(l.getGameTime()&0x3fffffff);
        else if((l.getGameTime()&0x3fffffff)-w.emptyAt>=20){l.playSound(null,w.door.lower,SoundEvents.WOODEN_DOOR_CLOSE,SoundSource.BLOCKS,1F,.95F);leave(l,a,w,readers);}
    }
    /** 0.4.826: how long he leaves a door he has tried for a reader before he tries it for them again. */
    public static final int AGAIN=40;
    /** Right up at the door, on its corridor side, and facing it. */
    static boolean atDoor(ServerPlayer p,LabyrinthData.Door door){
        var front=Vec3.atBottomCenterOf(door.lower.relative(door.facing));var at=p.position();
        if(new Vec3(at.x-front.x,0,at.z-front.z).lengthSqr()>.9*.9||Math.abs(at.y-front.y)>1)return false;
        var to=Vec3.atCenterOf(door.lower).add(0,.5,0).subtract(p.getEyePosition()).normalize();
        return p.getViewVector(1F).dot(to)>.75;
    }
    /**
     * In the doorway of the reader's way on, a hand on the frame: "Not yet." Told something, he stands aside; pushed twice, he gives way.
     * 0.4.826: and he is out of it, without a word, once a reader who has not come as far is in the corridor with him, whenever they came in.
     */
    static void doorway(ServerLevel l,LiteraryActor a,Walk w,ServerPlayer lead,List<ServerPlayer> readers){
        if(w.stand==null){leave(l,a,w,readers);return;}
        if(w.aside){watch(a,w,lead,false);opens(l,a,w,readers);if(!w.leaving&&w.opened==0&&(lead.distanceToSqr(a)>36||!readers.contains(lead)))leave(l,a,w,readers);return;}
        if(a.position().distanceToSqr(w.stand)>.04){Truant.gesture(a,0);Truant.walkClear(a,w.stand,WALK);Truant.face(a,w.stand);return;}
        if(Truant.gated(readers)){standAside(l,a,w,null);return;}
        Truant.gesture(a,Truant.FRAME);watch(a,w,lead,false);
        if(!w.said&&lead.distanceToSqr(a)<=16&&sees(a,w,lead)){w.said=true;Truant.say(a,TruantTexts.NOT_YET);}
        if(w.satisfied)standAside(l,a,w,TruantTexts.STEP_ASIDE);
    }
    static void standAside(ServerLevel l,LiteraryActor a,Walk w,@Nullable String line){
        w.aside=true;Truant.gesture(a,0);if(line!=null)Truant.say(a,line);
        if(w.door!=null){var side=beside(l,w.door);if(side!=null)a.moveTo(side.x,side.y,side.z,a.getYRot(),0);}
    }
    /**
     * The reader tries the door he is standing in: the first time they are pushed back the way they came ("Not yet."), and the
     * second time he lets them by. Anyone else trying it is held the same.
     */
    public static boolean blocks(ServerPlayer p,LabyrinthData.Door door){
        for(var w:WALKS.values()){
            if(w.who!=Who.TRUANT||w.mode!=Mode.DOORWAY||w.aside||w.leaving||w.door==null||!w.door.id.equals(door.id))continue;
            if(!(p.serverLevel().getEntity(w.body) instanceof LiteraryActor a)||w.stand==null||a.position().distanceToSqr(w.stand)>.25)continue;
            if(Truant.gated(readers(p.server,w.place))){standAside(p.serverLevel(),a,w,null);return false;}
            int n=w.pushes.merge(p.getUUID(),1,Integer::sum);
            if(n>=2){standAside(p.serverLevel(),a,w,TruantTexts.GIVE_WAY);return false;}
            Truant.gesture(a,Truant.PUSH);Truant.say(a,TruantTexts.NOT_YET);Truant.harm(p,"doorway","Struggled");
            var away=p.position().subtract(a.position()).multiply(1,0,1);if(away.lengthSqr()<1e-4)away=new Vec3(door.facing.getStepX(),0,door.facing.getStepZ());
            away=away.normalize().scale(.7);p.setDeltaMovement(away.x,.25,away.z);p.hurtMarked=true;
            p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_WEAK,SoundSource.NEUTRAL,.5F,.8F);
            return true;
        }
        return false;
    }
    /**
     * He comes up to the reader with his lamp, closes his hand over theirs, and holds their wrist a moment: "You first. Then tell me."
     * 0.4.826: the reader he came in for and nobody else, and nobody at all once one who has not come as far is in the corridor: he
     * lets go, if he has hold of them, and leaves.
     */
    static void cover(ServerLevel l,LiteraryActor a,Walk w,ServerPlayer lead,List<ServerPlayer> readers){
        long now=l.getGameTime();boolean theirs=lead.getUUID().equals(w.lead);
        if(!theirs||Truant.gated(readers)){if(theirs&&w.stage==1)Truant.letGo(lead,3);leave(l,a,w,readers);return;}
        if(w.stage==0){
            // 0.4.824: he has to see them to come for them. Lost behind a shut door or a hood, or under a table, he looks and goes.
            // Before he has had them in his sight he comes to where they are, as he always has.
            boolean has=sees(a,w,lead);
            if(has){w.had=lead.position();w.lostAt=-1;}
            else if(losing(w,a,lead,3)){if(!lost(l,a,w,lead)&&now-w.born>900)leave(l,a,w,List.of(lead));return;}
            Truant.walkClear(a,lead.position(),WALK*1.2);Truant.face(a,lead.getEyePosition());
            if(has&&lead.distanceToSqr(a)<=2.2*2.2){w.stage=1;w.stageAt=now;Truant.gesture(a,Truant.REACH);Truant.say(a,TruantTexts.WRIST);
                lead.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,Truant.COVER_DARK,0,false,false));
                lead.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,Truant.WRIST_HOLD,3,false,false));
                Truant.harm(lead,"cover","Covered");}
            else if(now-w.born>900)leave(l,a,w,List.of(lead));
            return;
        }
        Truant.face(a,lead.getEyePosition());
        if(w.stage==1&&now-w.stageAt>=Truant.WRIST_HOLD){w.stage=2;Truant.gesture(a,Truant.LAMP);Truant.say(a,TruantTexts.FOR_NOW);leave(l,a,w,List.of(lead));}
    }
    /** He keeps behind the reader, never close, and stops the moment they look round; looked at long enough, he says what he wants. */
    static void follow(ServerLevel l,LiteraryActor a,Walk w,ServerPlayer lead){
        long now=l.getGameTime();
        // 0.4.821 (owner: "peeking or leering behind corners"): where the corridor has a corner to keep behind, he keeps behind it.
        if(!w.lurked){w.lurked=true;var c=corner(l,w.place,lead,null);if(c!=null){w.corner=c[0];w.lean=c[1];}}
        if(w.corner!=null){lurk(l,a,w,lead);return;}
        // 0.4.824: he keeps behind a reader he can see. One he has lost he looks for where he had them, and then he goes.
        boolean has=sees(a,w,lead);
        if(has){w.had=lead.position();w.lostAt=-1;}
        else if(!listening(w,now)&&losing(w,a,lead,7)){if(!lost(l,a,w,lead)&&now-w.born>1800)leave(l,a,w,List.of(lead));return;}
        boolean looked=has&&HouseWatchers.sees(lead,a.getEyePosition());
        if(looked){Truant.gesture(a,Truant.PEEK);Truant.face(a,lead.getEyePosition());w.stage++;
            if(w.stage>=30&&!w.said){w.said=true;Truant.say(a,TruantTexts.LEAN);}
            if(w.stage>=90)leave(l,a,w,List.of(lead));
            return;
        }
        Truant.gesture(a,0);
        if(listening(w,now)){Truant.walkClear(a,w.noise,WALK*1.1);Truant.face(a,w.noise);return;}
        if(lead.distanceToSqr(a)>7*7){Truant.walkClear(a,lead.position(),WALK*1.1);Truant.face(a,lead.position());}
        if(now-w.born>1800)leave(l,a,w,List.of(lead));
    }
    /**
     * 0.4.821: round a corner from the reader, he leans out to look at them, leering. Looked at long enough, or come up on, he ducks
     * back and is next seen round another corner further on; after three, or with no corner left, he goes.
     */
    static void lurk(ServerLevel l,LiteraryActor a,Walk w,ServerPlayer lead){
        long now=l.getGameTime();var spot=w.corner.add(w.lean.scale(.15));
        if(a.position().distanceToSqr(spot)>.01){
            // Where nobody can see him go or come, he is simply there; otherwise he walks it, and steps the last of it into place.
            if(a.position().distanceToSqr(spot)<.6*.6||!watched(l,a.position())&&!watched(l,spot)){a.moveTo(spot.x,spot.y,spot.z,a.getYRot(),0);}
            else{Truant.gesture(a,0);Truant.walkClear(a,spot,WALK*1.3);Truant.face(a,spot);if(now-w.born>1800)leave(l,a,w,List.of(lead));return;}
        }
        // 0.4.824: leaned out round his corner, he has a reader only while he can see them from there. One gone behind a shut door,
        // under the hood, into the stone or under a table he cannot see under is lost to him: he gives up his corner, looks for them
        // where he had them, and goes, as he does following in the open (follow, next tick). Never had from here, he only waits.
        if(HouseHiding.unseen(lead)||!sight(l,poke(w),lead.getEyePosition())){
            Truant.gesture(a,0);
            if(w.had!=null){w.corner=null;return;}
            if(now-w.born>1800)leave(l,a,w,List.of(lead));
            return;
        }
        w.had=lead.position();w.lostAt=-1;
        if(a.phase()!=Truant.LEER)a.appearance(LiteraryActor.STRANGER,Truant.LEER);
        Truant.gesture(a,Truant.PEEK);Truant.face(a,lead.getEyePosition());
        // Looked at: his head, where it is, leaned out past the edge.
        if(HouseWatchers.sees(lead,poke(w))){w.looked++;
            if(w.looked==30){if(!w.said){w.said=true;Truant.say(a,TruantTexts.LEAN);}else Truant.say(a,TruantTexts.STILL_HERE);}}
        boolean caught=lead.distanceToSqr(w.corner)<3*3||sight(l,lead.getEyePosition(),w.corner.add(0,.9,0));
        if(w.looked>=60||caught){
            if(caught&&lead.distanceToSqr(w.corner)<3*3)Truant.say(a,TruantTexts.DONT_MIND_ME);
            w.peeks++;w.looked=0;Truant.gesture(a,0);a.moveTo(w.corner.x,w.corner.y,w.corner.z,a.getYRot(),0);
            var next=w.peeks>=3?null:corner(l,w.place,lead,w.corner);
            if(next==null){leave(l,a,w,List.of(lead));return;}
            w.corner=next[0];w.lean=next[1];
        }
        if(now-w.born>1800)leave(l,a,w,List.of(lead));
    }
    /**
     * A corner to keep behind: a clear cell five to sixteen blocks from the reader that they cannot see any of him in, with the
     * corridor open on his left as he faces them, so leaning out he looks round the edge at them. The nearest, ahead of where they
     * look before behind; never within two blocks of {@code not}. Null where the corridor has none. Returns the cell and the lean.
     */
    static @Nullable Vec3[] corner(ServerLevel l,LabyrinthPlace place,ServerPlayer p,@Nullable Vec3 not){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return null;var b=LabyrinthPlaces.base(origin,place);if(b==null)return null;
        var box=place.room();var eye=p.getEyePosition();var look=p.getViewVector(1F).multiply(1,0,1);
        Vec3[] best=null;double score=Double.MAX_VALUE;
        for(int x=box.minX()+1;x<box.maxX();x++)for(int z=box.minZ()+1;z<box.maxZ();z++){
            var feet=b.offset(x,0,z);if(!clear(l,feet))continue;var at=Vec3.atBottomCenterOf(feet);
            double d=new Vec3(at.x-eye.x,0,at.z-eye.z).lengthSqr();if(d<5*5||d>16*16)continue;
            if(not!=null&&at.distanceToSqr(not)<2*2)continue;
            if(sight(l,eye,at.add(0,1.6,0))||sight(l,eye,at.add(0,.9,0)))continue;
            var f=new Vec3(eye.x-at.x,0,eye.z-at.z).normalize();var left=new Vec3(f.z,0,-f.x);
            var head=at.add(0,1.6,0);var out=head.add(left.scale(.6));
            if(!sight(l,head,out)||!sight(l,eye,out))continue;
            var dir=new Vec3(at.x-eye.x,0,at.z-eye.z);double s=d*(look.lengthSqr()>1e-4&&dir.dot(look)<0?3:1);
            if(s<score){score=s;best=new Vec3[]{at,left};}
        }
        return best;
    }
    /** Where his head is, leaned out round his corner. */
    public static Vec3 poke(Walk w){return w.corner.add(w.lean.scale(.6)).add(0,1.6,0);}
    public static @Nullable Vec3 poke(LabyrinthPlace place){var w=WALKS.get(place);return w==null||w.corner==null?null:poke(w);}
    /** Nothing solid between the two points. */
    public static boolean sight(ServerLevel l,Vec3 from,Vec3 to){
        return l.clip(new net.minecraft.world.level.ClipContext(from,to,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty())).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }
    /** Struck in a corridor, he withdraws as he does anywhere (Truant.struck), and goes. */
    static void struck(LiteraryActor a){var w=walkOf(a);if(w==null||!(a.level() instanceof ServerLevel l))return;leave(l,a,w,readers(l.getServer(),w.place));}

    // ------------------------------------------------------------------ the doors and what is behind them
    public enum Danger{WATER,FLOOR,CEILING,STEAM,DARK,FIRE,LINE,WEATHER,COUNT}
    /** What is behind a door that Holloway would warn of: a trial of the body, or a hall without light. Null for anything else. */
    public static @Nullable Danger danger(@Nullable LabyrinthPlace place){
        if(place==null)return null;
        if(DarkHalls.isDark(place))return Danger.DARK;
        if(!LabyrinthPacing.physicalTrial(place))return null;
        var o=HazardVariety.original(place);
        return switch(o){
            case FLOODED_PASSAGE,SUBMERGED_DOORWAY,YARD_FLOOD,YARD_DITCH_FLOOD->Danger.WATER;
            case FRACTURED_WALKWAY,SOFT_LANDING,OPENING_SEAMS->Danger.FLOOR;
            case FALLING_PLASTER->Danger.CEILING;
            case STEAM_WALK->Danger.STEAM;
            case LIGHT_SINK->Danger.DARK;
            case FIRE_DOORS->Danger.FIRE;
            case DOWNED_LINE->Danger.LINE;
            case RAINWARD_FENCE,YARD_STORM_FIELD,YARD_WINDBREAK->Danger.WEATHER;
            default->Danger.COUNT;
        };
    }

    // ------------------------------------------------------------------ keeping house
    /** A corridor walker left behind by a restart, or by a walk already over, goes. */
    public static void actorTick(LiteraryActor a){
        if(a.tickCount%20!=0||!is(a))return;
        var w=walkOf(a);if(w==null)a.discard();
    }
    public static void clearAll(){WALKS.clear();force=false;forceWho=null;forceMode=null;}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){clearAll();}
}
