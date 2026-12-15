package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.TetherPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * 0.4.779, Tether (docs/TETHER_0_4_779.md, from docs/superpowers/specs/2026-12-06-tether-design.md, the owner's design of December 5):
 * a hallway door opens into a station module, and the reader is a lone astronaut in four short beats. This part: the place, the
 * station built whole, coming in in the suit, the weight of it, and the airlock. Each reader has a copy of their own. 0.4.780
 * (docs/TETHER_0_4_780.md): the walk, the second tether and the reel; dealt from depth 8 once the reader has heard the growl.
 * <p>
 * Everything a reader has done here is kept in their own record: which beat they are on ({@code "Beat"}: 1 the window, 2 the walk, 3 the second tether, 4 the reel),
 * whether the airlock has taken them ({@code "Committed"}), and when its outer hatch opens ({@code "OpenAt"}, a game time); on the reel,
 * when its line went slack ({@code "ReelAt"}), who is in the suit ({@code "Suit"}), its actor ({@code "SuitActor"}), and whether their own
 * line has parted ({@code "Parted"}); and whether they are done ({@code "Completed"}). A reader who logs out comes back where they stood,
 * on the beat they were on; only the reel is kept in memory ({@link #REELS}), so a reader back in the game mid-reel sees it from its start.
 * What each reader's client was last told of all this is kept in memory too ({@link #SENT}).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class Tether {
    private Tether(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.TETHER;
    /** Never dealt before return depth 8, where the growl is first heard in the halls (Growl). */
    public static final int DEPTH=8;
    /** The suit's weight: gravity a fifth of the world's, and a jump half as strong, so a jump drifts; none at all once the reader's
     * own line has parted. */
    public static final double GRAVITY=-.8,JUMP=-.5,DRIFTING=-1;
    public static final ResourceLocation GRAVITY_ID=id("tether_gravity"),JUMP_ID=id("tether_jump");
    /** How far from the hull's middle the line lets a reader go before it draws them back, in blocks. */
    public static final double REACH=3;
    /** How long after the inner hatch shuts the outer one opens, in ticks. */
    public static final int OUTER_OPENS=40;
    /** In memory: each reader's reel this session, from the game time its line went slack. A reader back in the game, or back through
     * the House's door, is not in it, and sees the reel from its start. */
    static final Map<UUID,Long> REELS=new HashMap<>();
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,path);}

    /**
     * 0.4.780: dealt from return depth 8 to a reader who has heard the Minotaur's growl in the halls at least once (Growl.GrowlData), so
     * the sound is known before it is inside the helmet; never again once finished. A reader already committed, who went some other way
     * than the ending, is dealt it wherever they are and keeps their copy while away (SceneInstances keeps a copy for a reader it can
     * still be dealt to), so they can come back to their beat.
     */
    public static boolean dealable(LabyrinthData d,UUID reader){
        var own=LiteraryVignettes.personal(d,reader,PLACE);if(own.getBoolean("Completed"))return false;
        if(own.getBoolean("Committed"))return true;
        var server=ServerLifecycleHooks.getCurrentServer();
        return dealable(d.returnDepth(reader),server==null?0:Growl.GrowlData.get(server).heard(reader));
    }
    public static boolean dealable(int depth,int heard){return depth>=DEPTH&&heard>=1;}
    /** Whether the reader is in their Tether. */
    public static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    private static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    private static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    /** The beat the reader is on: 1 the window, 2 the walk; 0 before they have come in. */
    public static int beat(ServerPlayer p){return own(p).getInt("Beat");}
    /** From the airlock on, the House's door does not take the reader back. */
    public static boolean locked(ServerPlayer p){return inside(p)&&own(p).getBoolean("Committed");}

    public static void build(ServerLevel l,BlockPos b){TetherSite.build(l,b);}

    /**
     * A reader through the door: on beat one if they have not been further, with the airlock shut as it was built. A reader already
     * committed, who went some other way than the ending (a kill, an operator, the finale) and comes back through the House's door, is
     * put in the airlock on the beat they were on, and the outer hatch opens on the hull again: the inner hatch would not take them a
     * second time, and the House's door is held.
     */
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;
        if(own.getInt("Beat")<1)own.putInt("Beat",1);
        var l=p.serverLevel();
        if(!own.getBoolean("Committed")){TetherSite.hatch(l,b.offset(TetherSite.INNER_HATCH),false);TetherSite.hatch(l,b.offset(TetherSite.OUTER_HATCH),false);}
        else place(p,l,b,own);
        weigh(p,GRAVITY);
    }
    /** A committed reader put where their beat is: the airlock on the walk, with the outer hatch opening again; beside the second clip
     * on the second tether's beat, the outer hatch standing open behind them. */
    static void place(ServerPlayer p,ServerLevel l,BlockPos b,CompoundTag own){
        TetherSite.hatch(l,b.offset(TetherSite.INNER_HATCH),false);
        if(own.getInt("Beat")>=3){
            var at=b.offset(TetherSite.HOLD_AT);p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+.5,180,0);p.setDeltaMovement(Vec3.ZERO);
            TetherSite.hatch(l,b.offset(TetherSite.OUTER_HATCH),true);return;
        }
        intoAirlock(p,l,b,own);TetherSite.hatch(l,b.offset(TetherSite.OUTER_HATCH),false);
    }
    /** The reader in the airlock, facing the outer hatch, with the inner hatch shut behind them; the outer one opens {@link #OUTER_OPENS} later. */
    private static void intoAirlock(ServerPlayer p,ServerLevel l,BlockPos b,CompoundTag own){
        p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()+TetherSite.CHAMBER_SOUTH-.5,180,0);p.setDeltaMovement(Vec3.ZERO);
        TetherSite.hatch(l,b.offset(TetherSite.INNER_HATCH),false);
        // 0.4.811: the outer hatch opens only once the reader has clipped their own line on (the owner: "ensure the player can actually
        // manually connect it at the start").
        boolean clipped=own.getBoolean("Clipped");own.putLong("OpenAt",clipped?l.getGameTime()+OUTER_OPENS:Long.MAX_VALUE);
        if(!clipped)p.displayClientMessage(net.minecraft.network.chat.Component.literal(TetherTexts.CLIP_ON),true);
    }
    /** A hand on the airlock's ring, committed and not yet clipped on: the line is fast and the outer hatch cycles. Once clipped on, a
     * hand on it tugs the line (the checklist's "Check the line"). No sound: the helmet lets nothing in but the breathing. */
    static boolean clipOn(ServerPlayer p){
        var own=own(p);if(!own.getBoolean("Committed")||own.getBoolean("Completed")||own.getInt("Beat")!=2)return false;
        if(own.getBoolean("Clipped")){p.displayClientMessage(net.minecraft.network.chat.Component.literal(TetherTexts.TUG),true);return true;}
        var l=p.serverLevel();own.putBoolean("Clipped",true);own.putLong("OpenAt",l.getGameTime()+OUTER_OPENS);save(p,own);
        p.displayClientMessage(net.minecraft.network.chat.Component.literal(TetherTexts.CLIPPED),true);return true;
    }

    /** A hand on one of the station's fittings (TetherBlock); true when it is answered. The east rail by the far hatch takes the second
     * line as the clip on the west rail does. */
    public static boolean use(ServerPlayer p,BlockPos pos,BlockState s){
        return TetherBlock.is(s,TetherBlock.Kind.CLIP)||TetherBlock.is(s,TetherBlock.Kind.RAIL)?useLine(p,pos):useHatch(p,pos)||seal(p,pos,s)||farHatch(p,pos);
    }
    /** The checklist's "Check the seal": a hand on either of the airlock's hatches, shut, once committed and before the walk ends. */
    public static boolean seal(ServerPlayer p,BlockPos pos,BlockState s){
        if(!inside(p)||!TetherBlock.is(s,TetherBlock.Kind.HATCH)&&!TetherBlock.is(s,TetherBlock.Kind.HATCH_TOP))return false;
        var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var rel=pos.subtract(b);
        boolean airlock=rel.getX()==0&&(rel.getY()==0||rel.getY()==1)&&(rel.getZ()==TetherSite.INNER_HATCH.getZ()||rel.getZ()==TetherSite.OUTER_HATCH.getZ());
        var own=own(p);if(!airlock||!own.getBoolean("Committed")||own.getBoolean("Completed")||own.getInt("Beat")!=2)return false;
        p.displayClientMessage(net.minecraft.network.chat.Component.literal(TetherTexts.SEAL),true);return true;
    }
    /**
     * A hand on the airlock's inner hatch, before the reader has gone through: they are in the airlock, facing the outer hatch, with the
     * inner hatch shut behind them; they are committed, on beat two, and the outer hatch opens {@link #OUTER_OPENS} ticks later.
     */
    public static boolean useHatch(ServerPlayer p,BlockPos pos){
        if(!inside(p))return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var rel=pos.subtract(b);
        if(!rel.equals(TetherSite.INNER_HATCH)&&!rel.equals(TetherSite.INNER_HATCH.above()))return false;
        var own=own(p);if(own.getBoolean("Committed")||own.getBoolean("Completed"))return false;
        intoAirlock(p,p.serverLevel(),b,own);
        own.putBoolean("Committed",true);own.putInt("Beat",2);
        save(p,own);
        return true;
    }

    /**
     * 0.4.780: a hand on the second clip, by the far hatch on the second tether's beat: the line goes slack, someone is chosen to be in
     * the suit at the end of it (TetherSuit), and the reel begins. Once only.
     */
    public static boolean useLine(ServerPlayer p,BlockPos pos){
        if(!inside(p))return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var rel=pos.subtract(b);
        if(rel.equals(TetherSite.AIRLOCK_CLIP))return clipOn(p);
        // 0.4.811: the clip on either rail (the owner: "Tether doesn't seem to complete properly"; there was one, on the west rail). The east
        // rail there is a plain rail now, so only one line is seen to run out, but a hand on it still takes the line.
        if(rel.getZ()!=TetherSite.SECOND_CLIP.getZ()||rel.getY()!=0||rel.getX()!=TetherSite.RAIL_X&&rel.getX()!=TetherSite.RAIL_EAST_X)return false;
        return takeLine(p,b);
    }
    /** 0.4.811: a hand on the far hatch at the end of the walk finds the second line beside it, rather than a door that will not open. */
    public static boolean farHatch(ServerPlayer p,BlockPos pos){
        if(!inside(p))return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var rel=pos.subtract(b);
        if(rel.getX()!=TetherSite.FAR_HATCH.getX()||rel.getZ()!=TetherSite.FAR_HATCH.getZ()||rel.getY()<0||rel.getY()>1)return false;
        return takeLine(p,b);
    }
    private static boolean takeLine(ServerPlayer p,BlockPos b){
        var own=own(p);if(!own.getBoolean("Committed")||own.getBoolean("Completed")||own.getInt("Beat")!=3)return false;
        // The dread beat: the line is not taken until the reader has looked out along it to the door-shaped gap.
        if(!own.getBoolean("SawGap")){p.displayClientMessage(net.minecraft.network.chat.Component.literal(TetherTexts.LOOK),true);return true;}
        own.putInt("Beat",4);own.putString("Suit",TetherSuit.pick(p.server,p,p.getRandom()).encode());
        reel(p,b,own);return true;
    }
    /** Facing out along the second line, toward the gap. */
    private static final float LINE_YAW=(float)Math.toDegrees(Math.atan2(-TetherReel.LINE.x,TetherReel.LINE.z)),LINE_PITCH=(float)-Math.toDegrees(Math.asin(TetherReel.LINE.y));
    /** The reel from its start: the reader beside the second clip, facing out along the line, the suit far out at the end of it. */
    private static void reel(ServerPlayer p,BlockPos b,CompoundTag own){
        long now=p.serverLevel().getGameTime();REELS.put(p.getUUID(),now);own.putLong("ReelAt",now);own.remove("Parted");
        holdAt(p,b,true);moveSuit(p,own,0);save(p,own);
    }
    private static void holdAt(ServerPlayer p,BlockPos b,boolean face){
        var at=Vec3.atBottomCenterOf(b.offset(TetherSite.HOLD_AT));
        p.teleportTo(p.serverLevel(),at.x,at.y,at.z,face?LINE_YAW:p.getYRot(),face?LINE_PITCH:p.getXRot());p.setDeltaMovement(Vec3.ZERO);
    }
    static boolean reeling(CompoundTag own){return own.getInt("Beat")==4&&own.getBoolean("Committed")&&!own.getBoolean("Completed");}
    /**
     * The reel, {@code t} ticks from the slack (TetherReel): the reader held beside the second clip, for they do not steer it, until their
     * own line parts; then nothing holds them and they drift along the line toward the gap. The suit on the line throughout. When the
     * dark begins, the House takes them back to the door they came through (LabyrinthDoors.sendBack), and they wake there with the clip;
     * with no way back, they wake where they are.
     */
    private static void reelTick(ServerPlayer p,BlockPos b,CompoundTag own){
        Long start=REELS.get(p.getUUID());if(start==null){reel(p,b,own);return;}
        int t=(int)(p.serverLevel().getGameTime()-start);
        if(t<TetherReel.PART){if(p.position().distanceToSqr(Vec3.atBottomCenterOf(b.offset(TetherSite.HOLD_AT)))>.09)holdAt(p,b,false);}
        else{
            if(!own.getBoolean("Parted")){own.putBoolean("Parted",true);save(p,own);weigh(p,DRIFTING);}
            p.setDeltaMovement(TetherReel.DRIFT.scale(TetherReel.DRIFT_SPEED));p.hurtMarked=true;p.connection.send(new ClientboundSetEntityMotionPacket(p));
        }
        moveSuit(p,own,t);
        if(t>=TetherReel.DARK&&!LabyrinthDoors.isBusy(p)&&!LabyrinthDoors.sendBack(p,TetherReel.DARKEN,TetherReel.HOLD,TetherReel.FADE_OUT,Tether::wake))wake(p);
    }
    /** The suit on the line, {@link TetherReel#suitDistance} out from the reader's eyes, facing them: made the first time, seen by them alone. */
    private static void moveSuit(ServerPlayer p,CompoundTag own,int t){
        var a=suitIn(p.server,own);var l=p.serverLevel();boolean made=a==null;
        if(made){
            a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return;
            a.bind(PLACE,p.getUUID());a.appearance(LiteraryActor.TETHER_SUIT,0);a.setNoGravity(true);a.noPhysics=true;a.setInvulnerable(true);a.setSilent(true);
        }
        var eye=p.getEyePosition();var at=eye.add(TetherReel.LINE.scale(TetherReel.suitDistance(t)));var back=eye.subtract(at);
        float yaw=(float)Math.toDegrees(Math.atan2(-back.x,back.z)),pitch=(float)-Math.toDegrees(Math.atan2(back.y,back.horizontalDistance()));
        a.moveTo(at.x,at.y-a.getEyeHeight(),at.z,yaw,pitch);a.setYHeadRot(yaw);a.setYBodyRot(yaw);a.setDeltaMovement(Vec3.ZERO);
        if(made){if(!l.addFreshEntity(a))return;own.putUUID("SuitActor",a.getUUID());save(p,own);}
    }
    private static @Nullable LiteraryActor suitIn(MinecraftServer server,CompoundTag own){
        if(!own.hasUUID("SuitActor"))return null;var l=server.getLevel(HouseDimensions.OUTSIDE);if(l==null)return null;
        var e=l.getEntity(own.getUUID("SuitActor"));return e instanceof LiteraryActor a&&a.isAlive()&&a.role()==LiteraryActor.TETHER_SUIT?a:null;
    }
    /** The reader's suit, on the second line during the reel; null at any other time. */
    public static @Nullable LiteraryActor suit(ServerPlayer p){return suitIn(p.server,own(p));}
    /** From LiteraryActor's tick: a suit whose reader is gone from the game, off the reel, or reeling with another suit, is not there. */
    public static void suitTick(LiteraryActor a){
        var owner=a.owner().orElse(null);var p=owner==null||a.getServer()==null?null:a.getServer().getPlayerList().getPlayer(owner);
        if(p==null||!REELS.containsKey(owner)){a.discard();return;}
        var own=own(p);if(!own.hasUUID("SuitActor")||!own.getUUID("SuitActor").equals(a.getUUID()))a.discard();
    }
    /** The reel stopped without finishing anything: the reader out of Tether some other way, or gone from the game. Their beat is kept. */
    private static void stop(ServerPlayer p){
        REELS.remove(p.getUUID());var own=own(p);if(!own.hasUUID("SuitActor"))return;
        var a=suitIn(p.server,own);if(a!=null)a.discard();own.remove("SuitActor");save(p,own);
    }
    /** A reader gone from the game: their reel is forgotten, so they see it from its start when they are back. */
    public static void forget(ServerPlayer p){stop(p);SENT.remove(p.getUUID());GAZE.remove(p.getUUID());}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)forget(p);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){REELS.clear();SENT.clear();GAZE.clear();}

    /** What each reader's client was last told (network.TetherPayload), as beat, commitment, the reel's start and the suit; in memory. */
    static final Map<UUID,String> SENT=new HashMap<>();
    /** The reader's state to their own client when it changes, the first tick after they come back into the game, and once as none when
     * they leave the station. The reel's ticks are counted from its start, so the client keeps counting between sends. */
    static void tell(ServerPlayer p){
        if(!inside(p)){if(SENT.remove(p.getUUID())!=null)HousePackets.send(p,TetherPayload.NONE);return;}
        var own=own(p);Long start=REELS.get(p.getUUID());String suit=reeling(own)?own.getString("Suit"):"";
        String key=own.getInt("Beat")+"|"+own.getBoolean("Committed")+"|"+own.getBoolean("Clipped")+"|"+start+"|"+suit.hashCode()+"|"+suit.length();
        if(key.equals(SENT.put(p.getUUID(),key)))return;
        int t=start==null?-1:(int)(p.serverLevel().getGameTime()-start);
        HousePackets.send(p,new TetherPayload(own.getInt("Beat"),own.getBoolean("Committed"),own.getBoolean("Clipped"),t,suit));
    }

    /** Every reader each server tick, as the other stories that move people do: a player's own tick is not run for every player. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var p:java.util.List.copyOf(e.getServer().getPlayerList().getPlayers()))tick(p);}
    static void tick(ServerPlayer p){step(p);tell(p);}
    private static void step(ServerPlayer p){
        if(!inside(p)){weigh(p,0);if(REELS.containsKey(p.getUUID()))stop(p);return;}
        var own=own(p);boolean reeling=reeling(own);weigh(p,reeling&&own.getBoolean("Parted")?DRIFTING:GRAVITY);
        var b=LiteraryVignettes.base(p,PLACE);if(b==null)return;
        if(!own.getBoolean("Committed"))return;
        var l=p.serverLevel();var outer=b.offset(TetherSite.OUTER_HATCH);
        if(l.getGameTime()>=own.getLong("OpenAt")&&TetherBlock.is(l.getBlockState(outer),TetherBlock.Kind.HATCH))TetherSite.hatch(l,outer,true);
        // The walk ends at the far hatch: the second tether's beat.
        if(own.getInt("Beat")==2&&p.getZ()-b.getZ()<=TetherSite.WALK_ENDS_Z){own.putInt("Beat",3);own.putBoolean("ToldLine",true);save(p,own);
            p.displayClientMessage(net.minecraft.network.chat.Component.literal(TetherTexts.FAR_HATCH),true);}
        if(own.getInt("Beat")==2&&!own.getBoolean("Washer")&&p.getZ()-b.getZ()<=TetherSite.WASHER_Z){own.putBoolean("Washer",true);save(p,own);washer(p,b);}
        if(own.getInt("Beat")==3&&!own.getBoolean("SawGap"))gaze(p,own);
        if(reeling){reelTick(p,b,own);return;}
        hold(p,b);
    }

    /** In memory: how many ticks running each reader on the second tether's beat has looked out toward the gap. */
    static final Map<UUID,Integer> GAZE=new HashMap<>();
    /** How long, in ticks, and how near the gap, as the cosine of the angle, a reader looks before the second line will take their hand. */
    public static final int GAZE_TICKS=20;
    public static final double GAZE_COS=Math.cos(Math.toRadians(20));
    /** Whether the reader faces within about twenty degrees of the door-shaped gap the second line runs out to. */
    public static boolean looksAtGap(ServerPlayer p){return Vec3.directionFromRotation(p.getXRot(),p.getYRot()).dot(TetherSky.GAP)>=GAZE_COS;}
    private static void gaze(ServerPlayer p,CompoundTag own){
        if(!looksAtGap(p)){GAZE.remove(p.getUUID());return;}
        if(GAZE.merge(p.getUUID(),1,Integer::sum)<GAZE_TICKS)return;
        GAZE.remove(p.getUUID());own.putBoolean("SawGap",true);save(p,own);
    }
    /** Half way along the hull something small comes loose and drifts off the side, slowly, out of reach. Once. */
    private static void washer(ServerPlayer p,BlockPos b){
        var l=p.serverLevel();var e=new ItemEntity(l,b.getX()+1.5,b.getY()+.1,p.getZ()-3,new ItemStack(Items.IRON_NUGGET),.08,.012,-.01);
        e.setNoGravity(true);e.setNeverPickUp();l.addFreshEntity(e);
    }

    /**
     * The line. Out of the module and the airlock, a reader farther than {@link #REACH} from the hull's middle is drawn back toward it;
     * one carried much farther (a jump off the side in low gravity, or anything that moves them) is set back on the hull at once.
     */
    static void hold(ServerPlayer p,BlockPos b){
        var r=p.position().subtract(Vec3.atLowerCornerOf(b));
        if(walled(r))return;
        var near=new Vec3(.5,0,Mth.clamp(r.z,TetherSite.HULL_NORTH+.5,TetherSite.OUTER_HATCH.getZ()));
        var to=near.subtract(r);double d=to.length();
        if(d<=REACH)return;
        if(d>REACH+2.5){
            // Set down on the hull, clear of the airlock's outside wall.
            double x=.5+Mth.clamp(r.x-.5,-2,2),y=Mth.clamp(r.y,0,2),z=Math.min(near.z,TetherSite.OUTER_HATCH.getZ()-.5);
            p.teleportTo(p.serverLevel(),b.getX()+x,b.getY()+y,b.getZ()+z,p.getYRot(),p.getXRot());p.setDeltaMovement(Vec3.ZERO);
            return;
        }
        p.setDeltaMovement(p.getDeltaMovement().scale(.6).add(to.scale(.12/d)));p.hurtMarked=true;p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    /** Inside the module (with its doorway) or the airlock (to its outer hatch), whose walls hold the reader; the line holds everywhere else. */
    static boolean walled(Vec3 r){
        boolean module=r.x>-2&&r.x<3&&r.z>TetherSite.INNER_HATCH.getZ()&&r.z<2&&r.y>-.5&&r.y<4;
        boolean airlock=r.x>-1&&r.x<2&&r.z>TetherSite.OUTER_HATCH.getZ()&&r.z<=TetherSite.INNER_HATCH.getZ()+1&&r.y>-.5&&r.y<3;
        return module||airlock;
    }

    /** Nothing hurts in Tether; only a kill command reaches a reader there. */
    @SubscribeEvent public static void hurt(LivingIncomingDamageEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&!e.getSource().is(DamageTypes.GENERIC_KILL)&&inside(p))e.setCanceled(true);
    }

    /** The suit's weight on a reader ({@link #GRAVITY}), none at all once their line has parted ({@link #DRIFTING}), or off them (0). */
    static void weigh(ServerPlayer p,double gravity){modifier(p,Attributes.GRAVITY,GRAVITY_ID,gravity);modifier(p,Attributes.JUMP_STRENGTH,JUMP_ID,gravity==0?0:JUMP);}
    private static void modifier(ServerPlayer p,Holder<Attribute> attribute,ResourceLocation id,double value){
        var a=p.getAttribute(attribute);if(a==null)return;var old=a.getModifier(id);
        if(value==0){if(old!=null)a.removeModifier(id);return;}
        if(old!=null&&Math.abs(old.amount()-value)<1e-6)return;
        if(old!=null)a.removeModifier(id);
        a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    /** Waking on the hallway floor: the clip in the reader's empty hand, else on them, else at their feet (LiteraryVignettes.give);
     * Tether finished, for them and for the House, and never dealt again; the suit gone. Once only: a second waking gives nothing. */
    public static void wake(ServerPlayer p){
        stop(p);var own=own(p);if(own.getBoolean("Completed"))return;
        own.putBoolean("Completed",true);for(var key:new String[]{"Committed","Clipped","OpenAt","ReelAt","Parted"})own.remove(key);save(p,own);
        LabyrinthData.get(p.server).setCompleted(PLACE.id(),true);weigh(p,0);
        var clip=LiteraryVignettes.mark(p,PLACE,"Clip",new ItemStack(TetherRegistry.CLIP.get()));var inv=p.getInventory();
        if(inv.getSelected().isEmpty())inv.setItem(inv.selected,clip);else LiteraryVignettes.give(p,clip);
    }
}
