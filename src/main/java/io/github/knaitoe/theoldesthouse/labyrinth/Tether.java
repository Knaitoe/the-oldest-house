package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * 0.4.779, Tether (docs/TETHER_0_4_779.md, from docs/superpowers/specs/2026-12-06-tether-design.md, the owner's design of December 5):
 * a hallway door opens into a station module, and the reader is a lone astronaut in four short beats. This part: the place, the
 * station built whole, coming in in the suit, the weight of it, and the airlock. Each reader has a copy of their own. 0.4.780
 * (docs/TETHER_0_4_780.md): the walk, the second tether and the reel; dealt from depth 8 once the reader has heard the growl.
 * <p>
 * Everything a reader has done here is kept in their own record: which beat they are on ({@code "Beat"}: 1 the window, 2 the walk, 3 the second tether, 4 the reel),
 * whether the airlock has taken them ({@code "Committed"}), and when its outer hatch opens ({@code "OpenAt"}, a game time). Nothing is
 * kept in memory, so a reader who logs out comes back where they stood, on the beat they were on.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class Tether {
    private Tether(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.TETHER;
    /** Never dealt before return depth 8, where the growl is first heard in the halls (Growl). */
    public static final int DEPTH=8;
    /** The suit's weight: gravity a fifth of the world's, and a jump half as strong, so a jump drifts. */
    public static final double GRAVITY=-.8,JUMP=-.5;
    public static final ResourceLocation GRAVITY_ID=id("tether_gravity"),JUMP_ID=id("tether_jump");
    /** How far from the hull's middle the line lets a reader go before it draws them back, in blocks. */
    public static final double REACH=3;
    /** How long after the inner hatch shuts the outer one opens, in ticks. */
    public static final int OUTER_OPENS=40;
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
        suit(p,true);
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
        own.putLong("OpenAt",l.getGameTime()+OUTER_OPENS);
    }

    /** A hand on one of the station's fittings (TetherBlock); true when it is answered. */
    public static boolean use(ServerPlayer p,BlockPos pos,BlockState s){return useHatch(p,pos);}
    /**
     * A hand on the airlock's inner hatch, before the reader has gone through: they are in the airlock, facing the outer hatch, with the
     * inner hatch shut behind them; they are committed, on beat two, and the outer hatch opens {@link #OUTER_OPENS} ticks later.
     */
    public static boolean useHatch(ServerPlayer p,BlockPos pos){
        if(!inside(p))return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var rel=pos.subtract(b);
        if(!rel.equals(TetherSite.INNER_HATCH)&&!rel.equals(TetherSite.INNER_HATCH.above()))return false;
        var own=own(p);if(own.getBoolean("Committed"))return false;
        intoAirlock(p,p.serverLevel(),b,own);
        own.putBoolean("Committed",true);own.putInt("Beat",2);
        save(p,own);
        return true;
    }

    /** Every reader each server tick, as the other stories that move people do: a player's own tick is not run for every player. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var p:java.util.List.copyOf(e.getServer().getPlayerList().getPlayers()))tick(p);}
    static void tick(ServerPlayer p){
        boolean in=inside(p);suit(p,in);if(!in)return;
        var b=LiteraryVignettes.base(p,PLACE);if(b==null)return;var own=own(p);
        if(!own.getBoolean("Committed"))return;
        var l=p.serverLevel();var outer=b.offset(TetherSite.OUTER_HATCH);
        if(l.getGameTime()>=own.getLong("OpenAt")&&TetherBlock.is(l.getBlockState(outer),TetherBlock.Kind.HATCH))TetherSite.hatch(l,outer,true);
        // The walk ends at the far hatch: the second tether's beat.
        if(own.getInt("Beat")==2&&p.getZ()-b.getZ()<=TetherSite.WALK_ENDS_Z){own.putInt("Beat",3);save(p,own);}
        hold(p,b);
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

    /** The suit's weight on a reader, or off them. */
    static void suit(ServerPlayer p,boolean on){modifier(p,Attributes.GRAVITY,GRAVITY_ID,on?GRAVITY:0);modifier(p,Attributes.JUMP_STRENGTH,JUMP_ID,on?JUMP:0);}
    private static void modifier(ServerPlayer p,Holder<Attribute> attribute,ResourceLocation id,double value){
        var a=p.getAttribute(attribute);if(a==null)return;var old=a.getModifier(id);
        if(value==0){if(old!=null)a.removeModifier(id);return;}
        if(old!=null&&Math.abs(old.amount()-value)<1e-6)return;
        if(old!=null)a.removeModifier(id);
        a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    /** Waking on the hallway floor: the clip in the reader's empty hand, else on them, else at their feet (LiteraryVignettes.give);
     * Tether finished, for them and for the House, and never dealt again. Once only: a second waking gives nothing. */
    public static void wake(ServerPlayer p){
        var own=own(p);if(own.getBoolean("Completed"))return;
        own.putBoolean("Completed",true);for(var key:new String[]{"Committed","OpenAt","ReelAt","Parted"})own.remove(key);save(p,own);
        LabyrinthData.get(p.server).setCompleted(PLACE.id(),true);suit(p,false);
        var clip=LiteraryVignettes.mark(p,PLACE,"Clip",new ItemStack(TetherRegistry.CLIP.get()));var inv=p.getInventory();
        if(inv.getSelected().isEmpty())inv.setItem(inv.selected,clip);else LiteraryVignettes.give(p,clip);
    }
}
