package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.math.Transformation;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.network.HazardViewPayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 0.4.806, the submerged doorway (docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md, 6). The owner: "A flooded passage
 * with a visible air pocket beyond a low doorway. Floating furniture gradually obstructs the opening as the water moves. Players can
 * secure furniture before swimming through or move it underwater at greater risk. Give them a retreat and unmistakable signs of the
 * current."
 *
 * <p>A dry ledge at the near end, the retreat, with hooks of rope. Below it, a room flooded to its ceiling, and across it a doorway one
 * block high under the water ({@link #DOORWAY}), through which the lit landing and its air can be seen. A current runs across the room
 * and turns every {@link #TURN}: bubbles stream with it, a ribbon of weed on a chain streams its way, silt drifts, a hanging lamp swings
 * and a swimmer drifts. Four pieces of furniture float in it ({@link #PIECES}), shown by block displays and right-clicked through an
 * interaction box. At each turn one more free piece drifts to the doorway and lodges in it, until it is shut. A piece can be tied to a
 * ring on the wall with rope from the ledge, and then it stays; pushed through the water, at a cost in air; and, lodged, pulled clear in
 * two pulls, each costing air. A swimmer whose air runs out is washed back to the ledge for two hearts, never the last. The trial is
 * passed on the landing, and the line there says whether the reader tied something first. All of it is the hazard's room tag
 * (HallwayHazards), shared by everyone in the room.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class SubmergedDoorway {
    private SubmergedDoorway(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.SUBMERGED_DOORWAY;
    public static final String TAG="the_oldest_house.sunk_piece";
    /** The ledge's z; the pool's sides, ceiling and floor; the far wall and the landing. */
    public static final int LEDGE=-4,POOL_NEAR=-5,POOL_FAR=-20,SIDE=6,WALL=-21,LANDING=-22,FLOOR_Y=-6,DOOR_Y=-3;
    /** The doorway's three cells across, at {@link #DOOR_Y} in the far wall. */
    public static final int[] DOORWAY={-1,0,1};
    /** The rings in the walls a piece can be tied to, as x, z. */
    public static final int[][] RINGS={{-6,-9},{6,-9},{-6,-15},{6,-15}};
    /** The ropes' hooks on the ledge's west wall, by z. */
    public static final int[] HOOKS={-2,-3,-4};
    /** Ticks before the same hands can handle a piece again; how far a reader can reach one. */
    public static final int HANDS=10;public static final double ARM=4.5;
    /** Ticks between turns of the current; a free piece's drift; a heading piece's pace; air a push or pull takes; the wash's blow. */
    public static final int TURN=400,PULLS=2,COST=60,BLOW=4,AWAY=200;
    public static final double DRIFT=.025,PACE=.06,TOW=.12;
    /**
     * 0.4.826: what the current adds to a swimmer's own motion a tick, on their own client (HazardClient). The water lets a push build to ten
     * times itself on a body swimming fast and five times on one treading along, about half of what either makes of their own.
     */
    public static final float CARRY=.01F;
    public static final int FREE=0,TIED=1,LODGED=2,HEADING=3;
    public enum Piece {
        // SD-04: each handles as what it is. The current and a push take the waterlogged crate least and the light mattress most; the
        // door, broad and flat, catches the current but is awkward to shove.
        ARMCHAIR(-3,-10,new Vector3f(.9F,.9F,.9F),1,1.5),DOOR(3,-12,new Vector3f(1F,1F,2F),1.3,1.2),CRATE(-2,-15,new Vector3f(.8F,.8F,.8F),.5,1),MATTRESS(2,-17,new Vector3f(1F,.3F,1.9F),1.6,2);
        public final int x,z;public final Vector3f size;public final double drift,push;
        Piece(int x,int z,Vector3f size,double drift,double push){this.x=x;this.z=z;this.size=size;this.drift=drift;this.push=push;}
        BlockState look(){return switch(this){
            case ARMCHAIR->HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,Direction.SOUTH);
            case DOOR->Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
            case CRATE->Blocks.SPRUCE_PLANKS.defaultBlockState();
            case MATTRESS->Blocks.WHITE_WOOL.defaultBlockState();};}
    }
    public static final Piece[] PIECES=Piece.values();
    public static final double FLOAT_Y=-1.5;

    // ---- state ----

    public static int mode(CompoundTag room,int i){return room.getInt("M"+i);}
    public static int pulls(CompoundTag room,int i){return room.getInt("U"+i);}
    public static int slot(CompoundTag room,int i){return room.getInt("S"+i);}
    public static Vec3 where(CompoundTag room,int i){
        if(!room.contains("X"+i))return new Vec3(PIECES[i].x+.5,FLOAT_Y,PIECES[i].z+.5);
        return new Vec3(room.getDouble("X"+i),room.getDouble("Y"+i),room.getDouble("Z"+i));
    }
    static void put(CompoundTag room,int i,Vec3 v){room.putDouble("X"+i,v.x);room.putDouble("Y"+i,v.y);room.putDouble("Z"+i,v.z);}
    /** +1 the current runs east, -1 west. */
    public static int current(CompoundTag room){return room.getInt("Dir")==0?1:room.getInt("Dir");}
    public static int lodged(CompoundTag room){int n=0;for(int i=0;i<PIECES.length;i++)if(mode(room,i)==LODGED)n++;return n;}
    public static boolean shut(CompoundTag room){return lodged(room)>=DOORWAY.length;}
    public static boolean secured(CompoundTag room,UUID id){return has(room,"Tied",id);}

    // ---- the room ----

    public static void build(ServerLevel l,BlockPos b){
        var stone=HallwayVariants.stone();var flags=HallwayVariants.flags();var water=Blocks.WATER.defaultBlockState();
        var r=PLACE.room();HallwayVariants.box(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0,stone);
        // The ledge: dry, lit, the step down into the water at its edge.
        HallwayVariants.box(l,b,-5,0,POOL_NEAR,5,3,-1,HallwayVariants.air());HallwayVariants.box(l,b,-5,-1,LEDGE,5,-1,-1,flags);
        HallwayVariants.box(l,b,-1,0,-1,1,2,0,HallwayVariants.air());
        HallwayVariants.set(l,b,4,3,-2,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        for(int z:HOOKS)HallwayVariants.set(l,b,-5,1,z,hook(true));
        // The flooded room, to its ceiling.
        HallwayVariants.box(l,b,-SIDE,FLOOR_Y,POOL_FAR,SIDE,-1,POOL_NEAR,water);
        for(var ring:RINGS)HallwayVariants.set(l,b,ring[0],-1,ring[1],Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS,Direction.Axis.Y).setValue(BlockStateProperties.WATERLOGGED,true));
        // The pipe the weed is tied to, floor to ceiling in the middle of the room.
        for(int y=FLOOR_Y;y<=-1;y++)HallwayVariants.set(l,b,0,y,-12,Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS,Direction.Axis.Y).setValue(BlockStateProperties.WATERLOGGED,true));
        HallwayVariants.set(l,b,0,-1,-7,Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true));
        // The doorway, a block high, and beyond it the channel, the air and the lit landing.
        for(int x:DOORWAY)HallwayVariants.set(l,b,x,DOOR_Y,WALL,water);
        HallwayVariants.box(l,b,-3,FLOOR_Y,LANDING,3,DOOR_Y,LANDING,water);
        HallwayVariants.box(l,b,-3,-2,-26,3,1,LANDING,HallwayVariants.air());HallwayVariants.box(l,b,-3,-3,-26,3,-3,LANDING-1,flags);
        HallwayVariants.set(l,b,0,1,-24,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        HallwayVariants.set(l,b,-2,-2,-25,Blocks.LANTERN.defaultBlockState());
    }
    /** A hook on the ledge: with its rope hanging from it, or bare once the rope is taken. */
    static net.minecraft.world.level.block.state.BlockState hook(boolean rope){return Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(TripWireHookBlock.FACING,Direction.EAST).setValue(TripWireHookBlock.ATTACHED,rope);}
    static void hooks(ServerLevel l,BlockPos b,CompoundTag room){for(int z:HOOKS){var at=b.offset(-5,1,z);if(Chunks.here(l,at))l.setBlock(at,hook(!room.getBoolean("Hook"+z)),3);}}
    /** A rope taken from a hook, and the hook left bare. */
    public static boolean takeRope(ServerLevel l,BlockPos b,CompoundTag room,int z,ServerPlayer p){boolean got=rope(room,z,p);if(got)hooks(l,b,room);return got;}
    /**
     * A reader's hands on a piece: only within reach of it, and not again by the same hands for {@link #HANDS} ticks, so a held
     * button does not push a piece across the room or pull it free at once.
     */
    public static boolean touch(ServerLevel l,BlockPos b,CompoundTag room,int i,ServerPlayer p,ItemStack held){
        var at=where(room,i);if(p.position().distanceTo(new Vec3(b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z))>ARM)return false;
        long now=l.getGameTime();String key="Hands"+p.getUUID();if(room.contains(key)&&now<room.getLong(key))return false;
        boolean done=use(l,b,room,i,p,held);if(done)room.putLong(key,now+HANDS);return done;
    }
    static void save(ServerLevel l,BlockPos b,CompoundTag room){LabyrinthData.get(l.getServer()).setStateEntry(HallwayHazards.STATE,Long.toString(b.asLong()),room);}

    // ---- the furniture: what a reader can do ----

    /** Where a piece tied to ring k hangs: just off the wall at the ring. */
    public static Vec3 ringSpot(int k){return new Vec3(RINGS[k][0]+.5-Math.signum(RINGS[k][0])*.9,FLOAT_Y,RINGS[k][1]+.5);}
    /** Rope tied from a piece to the nearest free ring: it stays there and never lodges. */
    public static boolean tie(ServerLevel l,BlockPos b,CompoundTag room,int i,ServerPlayer p){
        if(mode(room,i)==TIED||mode(room,i)==LODGED)return false;
        var at=where(room,i);int best=-1;double near=Double.MAX_VALUE;
        for(int k=0;k<RINGS.length;k++){boolean used=false;for(int j=0;j<PIECES.length;j++)if(j!=i&&mode(room,j)==TIED&&slot(room,j)==k)used=true;
            if(used)continue;double d=Math.pow(RINGS[k][0]+.5-at.x,2)+Math.pow(RINGS[k][1]+.5-at.z,2);if(d<near){near=d;best=k;}}
        if(best<0)return false;
        room.putInt("M"+i,TIED);room.putInt("S"+i,best);
        add(room,"Tied",p.getUUID());l.playSound(null,p.getX(),p.getY(),p.getZ(),SoundEvents.LEASH_KNOT_PLACE,SoundSource.PLAYERS,1F,.8F);return true;
    }
    /** A piece pushed through the water the way the reader faces, costing air. */
    public static boolean push(ServerLevel l,BlockPos b,CompoundTag room,int i,ServerPlayer p){
        int m=mode(room,i);if(m!=FREE&&m!=HEADING)return false;
        var look=p.getLookAngle();var flat=new Vec3(look.x,0,look.z);if(flat.lengthSqr()<1e-4)return false;flat=flat.normalize().scale(PIECES[i].push);
        var to=where(room,i).add(flat);
        put(room,i,new Vec3(Math.max(-SIDE+.5,Math.min(SIDE+.5,to.x)),FLOAT_Y,Math.max(POOL_FAR+.5,Math.min(POOL_NEAR-.5,to.z))));
        room.putInt("M"+i,FREE);breathe(p,COST);add(room,"Pushed",p.getUUID());
        l.playSound(null,p.getX(),p.getY(),p.getZ(),SoundEvents.PLAYER_SWIM,SoundSource.PLAYERS,1F,.7F);return true;
    }
    /** A pull on a lodged piece, costing air; the second pull has it clear of the doorway. */
    public static boolean pull(ServerLevel l,BlockPos b,CompoundTag room,int i,ServerPlayer p){
        if(mode(room,i)!=LODGED)return false;
        int n=pulls(room,i)+1;breathe(p,COST);var cell=b.offset(DOORWAY[slot(room,i)],DOOR_Y,WALL);
        l.playSound(null,cell,SoundEvents.WOOD_HIT,SoundSource.BLOCKS,1F,.5F);
        if(n<PULLS){room.putInt("U"+i,n);p.displayClientMessage(Component.literal("It gives a little."),true);return true;}
        room.putInt("U"+i,0);room.putInt("M"+i,FREE);unblock(l,b,slot(room,i));put(room,i,new Vec3(DOORWAY[slot(room,i)]+.5,FLOAT_Y,POOL_FAR+3.5));
        p.displayClientMessage(Component.literal("It comes free of the doorway."),true);return true;
    }
    static void breathe(ServerPlayer p,int cost){p.setAirSupply(Math.max(0,p.getAirSupply()-cost));}
    /** A right-click on a piece: rope ties it, a lodged piece is pulled, anything else is pushed. */
    public static boolean use(ServerLevel l,BlockPos b,CompoundTag room,int i,ServerPlayer p,ItemStack held){
        boolean own=!hallRope(held)&&!p.getAbilities().instabuild;
        if(held.is(Items.LEAD)&&tie(l,b,room,i,p)){room.putBoolean("Own"+i,own);if(!p.getAbilities().instabuild)held.shrink(1);return true;}
        if(mode(room,i)==LODGED)return pull(l,b,room,i,p);
        return push(l,b,room,i,p);
    }
    @SubscribeEvent public static void touched(PlayerInteractEvent.EntityInteract e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!(p.level() instanceof ServerLevel l)||!(e.getTarget() instanceof Interaction box))return;
        int i=index(box);if(i<0)return;
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return;var b=LabyrinthPlaces.base(origin,PLACE);if(b==null)return;
        var room=HallwayHazards.state(l,b);touch(l,b,room,i,p,p.getItemInHand(e.getHand()));save(l,b,room);
        e.setCanceled(true);e.setCancellationResult(InteractionResult.CONSUME);
    }
    @SubscribeEvent public static void hook(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p)||!(p.level() instanceof ServerLevel l))return;
        if(!l.getBlockState(e.getPos()).is(Blocks.TRIPWIRE_HOOK))return;
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null||!l.dimension().equals(NovelRooms.dimension(PLACE)))return;
        var b=LabyrinthPlaces.base(origin,PLACE);if(b==null)return;
        var rel=e.getPos().subtract(b);if(rel.getX()!=-5||rel.getY()!=1)return;
        var room=HallwayHazards.state(l,b);boolean got=takeRope(l,b,room,rel.getZ(),p);save(l,b,room);
        if(got)l.playSound(null,e.getPos(),SoundEvents.LEASH_KNOT_BREAK,SoundSource.BLOCKS,.7F,1F);
        e.setCanceled(true);e.setCancellationResult(InteractionResult.CONSUME);
    }
    /** A length of rope from a hook on the ledge, once a hook until the room is put back. */
    /** One of the hall's ropes: a lead like any other to tie with, marked as the hall's so it stays in the hall. */
    public static ItemStack rope(){
        var s=new ItemStack(Items.LEAD);net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,s,t->t.putBoolean(ROPE_TAG,true));return s;
    }
    public static final String ROPE_TAG="SunkRope";
    public static boolean hallRope(ItemStack s){var c=s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);return s.is(Items.LEAD)&&c!=null&&c.copyTag().getBoolean(ROPE_TAG);}
    /** A rope off its hook into a free hand; with no hand free it stays on the hook. */
    public static boolean rope(CompoundTag room,int z,ServerPlayer p){
        if(room.getBoolean("Hook"+z))return false;
        if(!p.getInventory().add(rope())){p.displayClientMessage(net.minecraft.network.chat.Component.literal("Your hands are full.").withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),true);return false;}
        room.putBoolean("Hook"+z,true);return true;
    }
    /** A reader gone out of the hall: the hall's ropes they had are hung back on the bare hooks. Their own leads go with them. */
    static void hangBack(ServerLevel l,BlockPos b,CompoundTag room,ServerPlayer p){
        int back=0;var inv=p.getInventory();
        for(int k=0;k<inv.getContainerSize();k++){var st=inv.getItem(k);if(!hallRope(st))continue;back+=st.getCount();inv.setItem(k,ItemStack.EMPTY);}
        if(back==0)return;
        for(int z:HOOKS)if(back>0&&room.getBoolean("Hook"+z)){room.putBoolean("Hook"+z,false);back--;}
        hooks(l,b,room);
        p.displayClientMessage(net.minecraft.network.chat.Component.literal("You hang the rope you took back on its hook.").withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),true);
    }

    // ---- each tick ----

    public static void tick(ServerLevel l,BlockPos b,CompoundTag room,long clock,List<ServerPlayer> readers){
        // Who was in the hall last tick and is not now has gone out: the hall's ropes stay behind.
        for(var t:room.getList("In",8)){var id=t.getAsString();boolean still=false;for(var p:readers)if(p.getStringUUID().equals(id))still=true;
            if(still)continue;try{var p=l.getServer().getPlayerList().getPlayer(UUID.fromString(id));if(p!=null)hangBack(l,b,room,p);}catch(IllegalArgumentException ignored){}}
        // 0.4.826: the furniture saved with the hall comes back some ticks after its blocks do. Until it has, none of it would be found, and another lot would be set afloat beside it.
        if(!SceneReset.readyForReaders(l,hall(b)))return;
        long now=l.getGameTime();
        if(room.contains("Seen")&&now-room.getLong("Seen")>AWAY)reset(l,b,room);
        room.putLong("Seen",now);
        if(!room.contains("Next"))room.putLong("Next",clock+TURN);
        if(clock>=room.getLong("Next")){turn(l,b,room);room.putLong("Next",clock+TURN);}
        drift(l,b,room);
        signs(l,b,room,clock);
        for(var p:readers)swimmer(l,b,room,p);
        // 0.4.826: the current is the swimmer's own client's to apply. Sent from here as their motion, it took the place of their own every tick, and nobody could swim the room on a breath.
        if(clock%5==0)for(var p:readers)if(flooded(p.getZ()-b.getZ())&&!p.isCreative())HousePackets.send(p,HazardViewPayload.current(b,current(room)*CARRY));
        var in=new ListTag();for(var p:readers)in.add(StringTag.valueOf(p.getStringUUID()));room.put("In",in);
        show(l,b,room);
    }
    /** The current turns, and one more free piece starts for the doorway, if there is a cell of it left. */
    public static void turn(ServerLevel l,BlockPos b,CompoundTag room){
        room.putInt("Dir",-current(room));room.putInt("Turns",room.getInt("Turns")+1);
        l.playSound(null,b.getX()+.5,b.getY()-3,b.getZ()-12.5,SoundEvents.CONDUIT_AMBIENT_SHORT,SoundSource.BLOCKS,1F,.5F);
        int free=-1;for(int i=0;i<PIECES.length;i++)if(mode(room,i)==HEADING)return;
        if(shut(room))return;
        for(int i=0;i<PIECES.length;i++)if(mode(room,i)==FREE){free=i;break;}
        if(free<0)return;
        int cell=-1;for(int s=0;s<DOORWAY.length&&cell<0;s++){boolean taken=false;for(int j=0;j<PIECES.length;j++)if(mode(room,j)==LODGED&&slot(room,j)==s)taken=true;if(!taken)cell=s;}
        if(cell<0)return;
        room.putInt("M"+free,HEADING);room.putInt("S"+free,cell);
    }
    /** Free pieces go with the current; a heading piece makes for its cell of the doorway and lodges there. */
    public static void drift(ServerLevel l,BlockPos b,CompoundTag room){
        int dir=current(room);
        for(int i=0;i<PIECES.length;i++){
            var at=where(room,i);int m=mode(room,i);
            if(m==FREE)put(room,i,new Vec3(Math.max(-SIDE+.6,Math.min(SIDE+.4,at.x+dir*DRIFT*PIECES[i].drift)),FLOAT_Y,at.z));
            // A tied piece is hauled in along its rope to the ring, a few seconds through the water, and then hangs there.
            else if(m==TIED){var to=ringSpot(slot(room,i));var d=to.subtract(at);
                if(d.length()<=TOW){if(d.lengthSqr()>0){put(room,i,to);l.playSound(null,b.getX()+to.x,b.getY()+to.y,b.getZ()+to.z,SoundEvents.LEASH_KNOT_PLACE,SoundSource.BLOCKS,.8F,.6F);}}
                else{put(room,i,at.add(d.normalize().scale(TOW)));
                    if(l.getGameTime()%10==0)l.playSound(null,b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,SoundEvents.WOOD_STEP,SoundSource.BLOCKS,.6F,.5F);}}
            else if(m==HEADING){
                var to=new Vec3(DOORWAY[slot(room,i)]+.5,DOOR_Y+.5,WALL+.5);var d=to.subtract(at);
                if(d.length()<=PACE){if(!block(l,b,slot(room,i))){put(room,i,at);continue;}put(room,i,to);room.putInt("M"+i,LODGED);room.putInt("U"+i,0);
                    l.playSound(null,b.offset(DOORWAY[slot(room,i)],DOOR_Y,WALL),SoundEvents.WOOD_HIT,SoundSource.BLOCKS,1.2F,.4F);}
                else put(room,i,at.add(d.normalize().scale(PACE)));
            }
        }
    }
    /** Lodges a piece in its cell of the doorway, unless someone is in that cell: it never closes round a swimmer. */
    static boolean block(ServerLevel l,BlockPos b,int s){return Occupancy.set(l,b.offset(DOORWAY[s],DOOR_Y,WALL),Blocks.BARRIER.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),3);}
    static void unblock(ServerLevel l,BlockPos b,int s){l.setBlock(b.offset(DOORWAY[s],DOOR_Y,WALL),Blocks.WATER.defaultBlockState(),3);}
    /** The current's signs: bubbles and silt streaming its way, the weed streaming from its chain, the lamp swinging. */
    static void signs(ServerLevel l,BlockPos b,CompoundTag room,long clock){
        int dir=current(room);
        if(clock%5==0)for(int k=0;k<4;k++){double z=b.getZ()+POOL_FAR+1+l.random.nextDouble()*14,y=b.getY()+FLOOR_Y+1+l.random.nextDouble()*5,x=b.getX()-dir*5+l.random.nextDouble()*4;
            l.sendParticles(ParticleTypes.BUBBLE,x,y,z,0,dir,0,0,.6);}
        if(clock%7==0)for(int k=0;k<3;k++){double z=b.getZ()+POOL_FAR+1+l.random.nextDouble()*14,x=b.getX()+(l.random.nextDouble()-.5)*10;
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.MUD.defaultBlockState()),x,b.getY()+FLOOR_Y+.3,z,0,dir,.05,0,.15);}
    }
    /** Under the flooded room's ceiling, as far as the landing's side of the doorway, by how far a place is from the way in. */
    static boolean flooded(double z){return z<POOL_NEAR&&z>WALL;}
    /** 0.4.826, the current's whole rule, for the reader's own client (HazardClient) and for the case that swims a body across: in the room's water, {@code carry} more to the east a tick, and the rest of their motion left as it is. */
    public static Vec3 carried(double z,boolean inWater,Vec3 motion,float carry){return inWater&&flooded(z)?motion.add(carry,0,0):motion;}
    /** A swimmer out of air is washed back to the ledge; one on the landing is told. */
    public static void swimmer(ServerLevel l,BlockPos b,CompoundTag room,ServerPlayer p){
        double z=p.getZ()-b.getZ();
        if(under(l,p)&&p.getAirSupply()<=0&&!p.isCreative())washed(l,b,p);
        if(z<=LANDING-1&&p.getY()>=b.getY()-2.5&&!has(room,"Told",p.getUUID())){add(room,"Told",p.getUUID());
            p.displayClientMessage(Component.literal(secured(room,p.getUUID())?"Behind you, what you tied still hangs at its ring.":"Behind you the furniture turns in the current.")
                .withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    }
    /** In the water to the chest or over. */
    public static boolean under(ServerLevel l,ServerPlayer p){return l.getFluidState(BlockPos.containing(p.getX(),p.getY()+.6,p.getZ())).is(net.minecraft.tags.FluidTags.WATER);}
    /** Out of air: the water takes the reader back to the ledge, for two hearts and never the last. */
    public static void washed(ServerLevel l,BlockPos b,ServerPlayer p){
        if(p.getHealth()>1F)p.hurt(l.damageSources().drown(),Math.min(BLOW,p.getHealth()-1F));
        p.setAirSupply(p.getMaxAirSupply());
        p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-2.5,180,0);p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;
        p.displayClientMessage(Component.literal("The water puts you back on the ledge, coughing."),true);
    }

    // ---- what is seen ----

    /** Each piece's display and the box it is right-clicked by, made if missing and moved to where the piece is; the weed and the lamp. */
    public static void show(ServerLevel l,BlockPos b,CompoundTag room){
        var area=new AABB(b.offset(-SIDE-1,FLOOR_Y-1,WALL-1).getCenter(),b.offset(SIDE+1,1,POOL_NEAR+1).getCenter());
        if(!RoomActors.ready(l,area.inflate(1)))return; // 0.4.826: those saved here come in a little after the room does
        var shown=new HashMap<String,Entity>();
        // One of each stands here, and another of the same is a stray nothing would ever move again.
        for(var e:l.getEntities((Entity)null,area.inflate(1),e->e.getTags().contains(TAG)))for(var t:e.getTags())if(t.startsWith(TAG+".")&&!t.startsWith(TAG+".dir")){var first=shown.putIfAbsent(t,e);if(first!=null&&first!=e)e.discard();}
        for(int i=0;i<PIECES.length;i++){
            var at=where(room,i);var abs=new Vec3(b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z);
            var d=shown.get(TAG+".look"+i);
            if(d==null){d=display(l,abs,PIECES[i].look(),centred(PIECES[i].size,null));if(d!=null){d.addTag(TAG);d.addTag(TAG+".look"+i);l.addFreshEntity(d);}}
            else if(d.position().distanceToSqr(abs)>1e-4)d.moveTo(abs.x,abs.y,abs.z);
            // 0.4.826: lodged, a piece is taken hold of all over the cell it fills, just proud of what shuts it, or a hand would meet that first; and no wider, or it would cover the pieces beside it.
            boolean in=mode(room,i)==LODGED;float w=in?GRIP:Math.max(PIECES[i].size.x(),PIECES[i].size.z())+.2F,h=in?GRIP:Math.max(.6F,PIECES[i].size.y());
            var box=shown.get(TAG+".box"+i);
            if(box==null){box=interaction(l,abs.add(0,-h/2,0),w,h);if(box!=null){box.addTag(TAG);box.addTag(TAG+".box"+i);l.addFreshEntity(box);}}
            else{
                var was=box.getBoundingBox();if(Math.abs(was.getXsize()-w)>1e-3||Math.abs(was.getYsize()-h)>1e-3)resize(box,w,h);
                if(box.position().distanceToSqr(abs.add(0,-h/2,0))>1e-4)box.moveTo(abs.x,abs.y-h/2,abs.z);
            }
        }
        int dir=current(room);
        if(!shown.containsKey(TAG+".weed")){var w=display(l,Vec3.atLowerCornerOf(b.offset(0,-3,-12)).add(.5,.5,.5),Blocks.KELP_PLANT.defaultBlockState(),weed(dir));if(w!=null){w.addTag(TAG);w.addTag(TAG+".weed");l.addFreshEntity(w);}}
        else if(shown.get(TAG+".weed") instanceof Display.BlockDisplay w&&w.getTags().contains(TAG+".dir"+(-dir))){retransform(w,weed(dir),20);w.removeTag(TAG+".dir"+(-dir));w.addTag(TAG+".dir"+dir);}
        else if(shown.get(TAG+".weed") instanceof Display.BlockDisplay w&&!w.getTags().contains(TAG+".dir"+dir))w.addTag(TAG+".dir"+dir);
        if(!shown.containsKey(TAG+".lamp")){var lamp=display(l,Vec3.atLowerCornerOf(b.offset(0,-1,-7)).add(.5,1,.5),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),lamp(dir,0));if(lamp!=null){lamp.addTag(TAG);lamp.addTag(TAG+".lamp");l.addFreshEntity(lamp);}}
        else if(shown.get(TAG+".lamp") instanceof Display.BlockDisplay lamp&&l.getGameTime()%20==0)retransform(lamp,lamp(dir,(int)(l.getGameTime()/20%2)),20);
    }
    public static int index(Entity e){for(var t:e.getTags())if(t.startsWith(TAG+".box"))try{return Integer.parseInt(t.substring((TAG+".box").length()));}catch(NumberFormatException x){return -1;}return -1;}
    static Transformation centred(Vector3f size,@Nullable Quaternionf turn){
        return new Transformation(new Vector3f(-size.x()/2,-size.y()/2,-size.z()/2),turn==null?new Quaternionf():turn,size,new Quaternionf());
    }
    /** The weed lies along the current, streaming the way it runs. */
    static Transformation weed(int dir){var q=new Quaternionf().rotateZ((float)(-dir*Math.PI/2));var s=new Vector3f(1,1.6F,1);
        var off=q.transform(new Vector3f(-.5F,0,-.5F));return new Transformation(off,q,s,new Quaternionf());}
    /** The lamp hangs from the ceiling and swings toward the way the current runs. */
    static Transformation lamp(int dir,int sway){var q=new Quaternionf().rotateZ((float)(-dir*(.35+.12*sway)));
        var off=q.transform(new Vector3f(-.5F,-1,-.5F));return new Transformation(off,q,new Vector3f(1,1,1),new Quaternionf());}
    @Nullable static Display.BlockDisplay display(ServerLevel l,Vec3 at,BlockState state,Transformation t){
        var tag=new CompoundTag();tag.putString("id","minecraft:block_display");tag.put("block_state",NbtUtils.writeBlockState(state));
        tag.put("transformation",encode(t));tag.putInt("teleport_duration",3);tag.putFloat("width",2.5F);tag.putFloat("height",2.5F);
        var e=EntityType.loadEntityRecursive(tag,l,c->{c.moveTo(at.x,at.y,at.z,0,0);return c;});
        return e instanceof Display.BlockDisplay d?d:null;
    }
    @Nullable static Interaction interaction(ServerLevel l,Vec3 at,float width,float height){
        var tag=new CompoundTag();tag.putString("id","minecraft:interaction");tag.putFloat("width",width);tag.putFloat("height",height);tag.putBoolean("response",true);
        var e=EntityType.loadEntityRecursive(tag,l,c->{c.moveTo(at.x,at.y,at.z,0,0);return c;});
        return e instanceof Interaction i?i:null;
    }
    /** The box a lodged piece is right-clicked by, a little more than its cell each way. */
    static final float GRIP=1.04F;
    /** An interaction box takes its size only as it is read. */
    static void resize(Entity box,float w,float h){var tag=box.saveWithoutId(new CompoundTag());tag.putFloat("width",w);tag.putFloat("height",h);box.load(tag);}
    static void retransform(Display.BlockDisplay d,Transformation t,int ticks){
        var tag=d.saveWithoutId(new CompoundTag());tag.put("transformation",encode(t));tag.putInt("interpolation_duration",ticks);tag.putInt("start_interpolation",0);d.load(tag);
    }
    static net.minecraft.nbt.Tag encode(Transformation t){
        var parts=new Transformation(t.getTranslation(),t.getLeftRotation(),t.getScale(),t.getRightRotation());
        return Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE,parts).getOrThrow();
    }
    /** The whole of the hall. */
    static AABB hall(BlockPos b){var r=PLACE.room();return new AABB(b.getX()+r.minX(),b.getY()+r.minY(),b.getZ()+r.minZ(),b.getX()+r.maxX()+1,b.getY()+r.maxY()+1,b.getZ()+r.maxZ()+1);}
    /** The room put right once it has been empty a while: every piece back afloat where it starts, the doorway open, the ropes on their hooks, and a reader's own leads on the ledge under them. */
    public static void reset(ServerLevel l,BlockPos b,CompoundTag room){
        for(int s=0;s<DOORWAY.length;s++)unblock(l,b,s);
        // 0.4.826: a lead a reader brought and tied a piece with is not the hall's to keep.
        for(int i=0;i<PIECES.length;i++)if(mode(room,i)==TIED&&room.getBoolean("Own"+i))l.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(l,b.getX()-3.5,b.getY()+.1,b.getZ()+HOOKS[1]+.5,new ItemStack(Items.LEAD),0,0,0));
        for(var k:new ArrayList<>(room.getAllKeys()))if(!k.equals("Clock"))room.remove(k);
        hooks(l,b,room);
        // A rope left lying in the room is gathered up with the rest: the hooks have them all again.
        for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,hall(b),e->hallRope(e.getItem())))e.discard();
    }

    private static boolean has(CompoundTag room,String key,UUID id){for(var t:room.getList(key,8))if(t.getAsString().equals(id.toString()))return true;return false;}
    private static void add(CompoundTag room,String key,UUID id){if(has(room,key,id))return;var list=room.getList(key,8);list.add(StringTag.valueOf(id.toString()));room.put(key,list);}
}
