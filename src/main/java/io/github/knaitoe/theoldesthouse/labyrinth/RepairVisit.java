package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.RepairBlock.Kind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.807, the Repair Visit (docs/REPAIR_VISIT_0_4_807.md, from docs/design/specs/2026-12-07-three-vignettes-design.md): a row
 * house with water coming through the kitchen ceiling, and a resident who takes the reader for the repair person.
 * <p>
 * The water is a chain of leaks ({@code "Water"} in the shared record): 0, the kitchen ceiling drips onto the table and a puddle spreads
 * across the kitchen a cell every ten seconds; turning off the bathroom tap moves it to 1, the front bedroom's wall, where a stain spreads;
 * pulling the skirting off and wrapping the split pipe in the towel moves it to 2, the stairs, wet under the carpet and slippery to run
 * on; lifting the top board and hitting the seized valve moves it to 3, the front room's ceiling, sagging lower every ten seconds; poking
 * that with anything long bursts it, floods the front room ankle deep and moves it to 4, through the landing ceiling. From 2 the doors
 * are swollen and stick; from 3 the landing's plaster is down low enough to crouch under. The resident keeps dinner ahead of the water,
 * from the kitchen table to the front room, the landing and the front bedroom, each time with "Sorry about all this."
 * <p>
 * The real job is under the house: down the coal hole in the yard and along the crawl space to the stopcock under the front step. Four
 * turns and the water stops everywhere at once; then, overhead, someone wrings out a towel, twice and once more. Everyone in the house
 * then has their ending, {@code turned_it_off_at_the_main}. A reader who has been further in than the front room, with a repair made, and
 * steps into the front doorway with the water still running has {@code kept_mending}. The account lists the repairs in their order and
 * where dinner was served last.
 * <p>
 * The house, the water and the resident are shared by everyone in it; the first reader in is the repair person and the rest their
 * helpers. A reader's own record holds whether they were a helper, their towel, and what the account tells.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class RepairVisit {
    private RepairVisit(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.REPAIR_VISIT;
    /** Never dealt before return depth 4. */
    public static final int DEPTH=4;
    /** The resident's stranger phase. */
    public static final int RESIDENT=360;
    /** How often the water spreads a step; how many cells of the kitchen it covers before dinner is taken through. */
    public static final int SPREAD=200,KITCHEN_WET=6;
    /** How far the stopcock turns; when the towel is wrung after it, in ticks. */
    public static final int TURNS=4;
    public static final int[] WRING={60,90,150};
    /** How long the house waits empty before it is put back as it was. */
    public static final int RESET=2400;
    /** How long a stuck door stays loosened after the first try, in ticks. */
    public static final int LOOSE=100;
    /** The resident's walking pace with dinner, blocks a tick. */
    public static final double PACE=.1;
    /** How many spare towels the resident finds for one reader. */
    public static final int SPARES=3;
    public static final String TURNED="turned_it_off_at_the_main",KEPT="kept_mending";
    private static final Map<String,Long> STUCK=new HashMap<>();
    /** RV-05: how often, in ticks, the resident has a moment with their own house, and how near a reader must be to hear it. */
    public static final int BEAT=600;public static final double BEAT_NEAR=7;

    public static boolean dealable(LabyrinthData d,UUID reader){return d.returnDepth(reader)>=DEPTH;}
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    public static CompoundTag world(MinecraftServer s){return LiteraryVignettes.shared(LabyrinthData.get(s),PLACE);}
    static void world(MinecraftServer s,CompoundTag t){LiteraryVignettes.shared(LabyrinthData.get(s),PLACE,t);}
    /** Test hook: changes the shared record directly. */
    public static void edit(MinecraftServer s,java.util.function.Consumer<CompoundTag> change){var t=world(s);change.accept(t);world(s,t);}
    public static int water(CompoundTag t){return t.getInt("Water");}
    public static boolean off(CompoundTag t){return t.getBoolean("Off");}
    public static int dinner(CompoundTag t){return t.getInt("Dinner");}
    public static List<String> repairs(CompoundTag t){var out=new ArrayList<String>();var l=t.getList("Repairs",Tag.TAG_STRING);for(int i=0;i<l.size();i++)out.add(l.getString(i).split("\\|",2)[0]);return out;}
    static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    @Nullable static BlockPos base(ServerPlayer p){return LiteraryVignettes.base(p,PLACE);}
    static Vec3 rel(ServerPlayer p,BlockPos b){return p.position().subtract(b.getX(),b.getY(),b.getZ());}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static void say(ServerPlayer p,String line){
        var b=base(p);var resident=b==null?null:find(p.serverLevel(),b);
        if(resident!=null)resident.speaks(line);
        p.displayClientMessage(Component.literal("\""+line+"\"").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    static void heard(ServerPlayer p,Vec3 at,SoundEvent s,float volume,float pitch){p.connection.send(new ClientboundSoundPacket(Holder.direct(s),SoundSource.AMBIENT,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));}
    static void seen(ServerLevel l,ServerPlayer p,ParticleOptions o,Vec3 at,int n,double spread){l.sendParticles(p,o,true,at.x,at.y,at.z,n,spread,0,spread,0);}
    static Vec3 at(BlockPos b,double x,double y,double z){return new Vec3(b.getX()+x,b.getY()+y,b.getZ()+z);}
    static List<ServerPlayer> group(MinecraftServer s,BlockPos b){var out=new ArrayList<ServerPlayer>();for(var q:s.getPlayerList().getPlayers())if(LiteraryVignettes.participant(q)&&inside(q)&&b.equals(base(q)))out.add(q);return out;}
    static BlockState state(ServerLevel l,BlockPos b,BlockPos rel){return l.getBlockState(b.offset(rel));}
    static void put(ServerLevel l,BlockPos b,BlockPos rel,BlockState s){BuildBlocks.set(l,b.offset(rel),s,3);}
    static void stage(ServerLevel l,BlockPos b,BlockPos rel,int stage){var s=state(l,b,rel);if(RepairBlock.is(s))put(l,b,rel,s.setValue(RepairBlock.STAGE,Math.max(0,Math.min(3,stage))));}

    public static void build(ServerLevel l,BlockPos b){RepairSite.build(l,b);}

    // ------------------------------------------------------------------------------------------------ things
    /** The tea towel the resident puts in a reader's hands at the door. */
    public static ItemStack towel(){
        var s=new ItemStack(OrdinaryHallRegistry.TEA_TOWEL.get());s.set(DataComponents.CUSTOM_NAME,Component.literal("A tea towel").withStyle(x->x.withItalic(false)));
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putString("Repair807","towel"));return s;
    }
    public static ItemStack broom(){
        var s=new ItemStack(OrdinaryHallRegistry.BROOM.get());s.set(DataComponents.CUSTOM_NAME,Component.literal("A broom").withStyle(x->x.withItalic(false)));
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putString("Repair807","broom"));return s;
    }
    /** What a split pipe can be wrapped in: the towel, or any wool or carpet a reader has. */
    public static boolean wraps(ItemStack s){return is(s,"towel")||s.is(net.minecraft.tags.ItemTags.WOOL)||s.is(net.minecraft.tags.ItemTags.WOOL_CARPETS);}
    static boolean carries(Player p,String what){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(is(inv.getItem(i),what))return true;return is(p.containerMenu.getCarried(),what);}
    static boolean is(ItemStack s,String what){var c=s.get(DataComponents.CUSTOM_DATA);return c!=null&&c.copyTag().getString("Repair807").equals(what);}
    /** Anything long enough to reach a ceiling with. */
    public static boolean longThing(ItemStack s){
        return is(s,"broom")||s.is(Items.STICK)||s.is(Items.BAMBOO)||s.is(Items.FISHING_ROD)||s.is(Items.TRIDENT)||s.is(Items.BLAZE_ROD)||s.is(Items.BREEZE_ROD)||s.getItem() instanceof HoeItem||s.getItem() instanceof ShovelItem;
    }

    // ------------------------------------------------------------------------------------------------ coming in
    /** A reader through the front door: the resident where they keep; the first in is the repair person, every later one a helper. */
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        if(b==null)return;var l=p.serverLevel();var t=world(p.server);
        boolean alone=true;for(var q:group(p.server,b))if(q!=p)alone=false;
        // Nobody left inside a house already off at the main: it is put back first, so a reader on their own finds the water running.
        if(off(t)&&alone&&!SceneReset.pending(t)){
            if(SceneReset.ready(l,house(b))){reset(l,b);t=new CompoundTag();}
            else{t.putBoolean(SceneReset.PENDING,true);world(p.server,t);return;}
        }
        t.putLong("Base",b.asLong());t.putInt("Empty",0);
        // 0.4.826: how far in a reader was the last time says nothing of this one, or coming in by the front door is leaving by it (frontDoor).
        own.remove("In");if(SceneEvening.begin(p,PLACE,t,own,"Met","Helper","Towel","Spares","Talked","Ate","Wrung","Beats"))depart(p);
        ensure(l,b,t);RepairSite.clearStair(l,b);
        if(!own.getBoolean("Met")){
            own.putBoolean("Met",true);
            // A helper only to somebody already inside; a reader on their own is the repair person.
            if(alone||t.getString("Repairer").isEmpty())t.putString("Repairer",p.getStringUUID());else own.putBoolean("Helper",!t.getString("Repairer").equals(p.getStringUUID()));
            say(p,own.getBoolean("Helper")?RepairTexts.HELPER:RepairTexts.WELCOME);
            if(!t.getBoolean("ChairMoved")){t.putBoolean("ChairMoved",true);put(l,b,RepairSite.CHAIR,Blocks.AIR.defaultBlockState());put(l,b,RepairSite.CHAIR_MOVED,RepairBlock.of(Kind.KITCHEN_CHAIR,Direction.EAST,0));}
            if(!own.getBoolean("Towel")){own.putBoolean("Towel",true);LiteraryVignettes.give(p,towel());}
            cue(p,RepairTexts.THE_CHAIR);say(p,RepairTexts.MESS);
        }
        world(p.server,t);
    }

    // ------------------------------------------------------------------------------------------------ the resident
    public static boolean resident(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&a.phase()==RESIDENT;}
    static AABB house(BlockPos b){return new AABB(b.getX()+RepairSite.WEST,b.getY()+RepairSite.BOTTOM,b.getZ()+RepairSite.NORTH,b.getX()+RepairSite.EAST+1,b.getY()+RepairSite.TOP+1,b.getZ()+1);}
    public static @Nullable LiteraryActor find(ServerLevel l,BlockPos b){for(var a:l.getEntitiesOfClass(LiteraryActor.class,house(b),RepairVisit::resident))if(a.isAlive())return a;return null;}
    /** The resident made where dinner is if they are not in the house; nobody is made where the house's entities are not loaded. */
    static void ensure(ServerLevel l,BlockPos b,CompoundTag t){
        var at=b.offset(RepairSite.RESIDENT[stays(t)]);
        if(!Chunks.here(l,at)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)))return;
        var a=find(l,b);
        if(a==null){a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return;a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,RESIDENT);keep(a,b,stays(t));
            if(t.getInt("Carry")>0)a.setItemSlot(EquipmentSlot.MAINHAND,plates());if(!l.addFreshEntity(a))return;}
        else if(t.getInt("Carry")<=0)keep(a,b,stays(t));
    }
    /** Where the resident keeps: by dinner, or, once the water is off at the main, downstairs in the front room. */
    static int stays(CompoundTag t){return off(t)?1:dinner(t);}
    /** What the resident carries dinner in. */
    static ItemStack plates(){return new ItemStack(Items.RABBIT_STEW);}
    /** Where they keep with dinner in each of its places, facing it. */
    static void keep(LiteraryActor a,BlockPos b,int dinner){
        var at=b.offset(RepairSite.RESIDENT[dinner]);
        // Somebody standing in their place: they stay where they are, on their feet, until it is clear (ensure tries again).
        a.setPose(Pose.STANDING);
        if(a.level() instanceof ServerLevel l&&inTheWay(l,a,a.getDimensions(a.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(at)))){a.setNoGravity(false);return;}var to=Vec3.atCenterOf(b.offset(dinnerAt(dinner)));
        float yaw=(float)(Math.atan2(to.z-(at.getZ()+.5),to.x-(at.getX()+.5))*180/Math.PI)-90;
        a.setNoGravity(false);a.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);a.gesture(0);
    }
    static BlockPos dinnerAt(int d){return switch(d){case 1->RepairSite.LOW_TABLE;case 2->RepairSite.LANDING_TRAY;case 3->RepairSite.BED_TRAY;default->RepairSite.TABLE;};}
    /** A hand on the resident: a line about the evening, the neighbors or the weather. */
    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){
        var t=world(p.server);
        if(t.getInt("Carry")>0){say(p,RepairTexts.SORRY);return;}
        // A reader with no towel while the split still wants one: another from the resident, one at a time.
        if(!off(t)&&water(t)<=1&&!carries(p,"towel")){
            if(own.getInt("Spares")>=SPARES){say(p,RepairTexts.NO_MORE_TOWELS);return;}
            own.putInt("Spares",own.getInt("Spares")+1);LiteraryVignettes.give(p,towel());cue(p,RepairTexts.ANOTHER_TOWEL);say(p,RepairTexts.HERE_TOWEL);return;}
        int n=own.getInt("Talked");own.putInt("Talked",n+1);say(p,RepairTexts.talk(n));
    }
    /** Dinner taken up from where it is and carried on to its next place; the resident walks it there. */
    static void moveDinner(ServerLevel l,BlockPos b,CompoundTag t,int to){
        if(to<=t.getInt("DinnerTo"))return;t.putInt("DinnerTo",to);
        if(t.getInt("Carry")<=0)startCarry(l,b,t);
    }
    private static void startCarry(ServerLevel l,BlockPos b,CompoundTag t){
        int from=dinner(t);if(from>=t.getInt("DinnerTo")||from>=3)return;
        lay(l,b,from,false);t.putInt("Carry",1);t.putInt("CarryTick",0);
        var a=find(l,b);if(a!=null){a.setNoGravity(true);a.gesture(0);a.setItemSlot(EquipmentSlot.MAINHAND,plates());}
    }
    /** Dinner set out in a place, or taken up from it. */
    static void lay(ServerLevel l,BlockPos b,int where,boolean laid){
        switch(where){
            case 0->{var s=state(l,b,RepairSite.TABLE);if(RepairBlock.is(s,Kind.TABLE))stage(l,b,RepairSite.TABLE,(s.getValue(RepairBlock.STAGE)&2)|(laid?1:0));}
            case 1->stage(l,b,RepairSite.LOW_TABLE,laid?1:0);
            case 2->put(l,b,RepairSite.LANDING_TRAY,laid?RepairBlock.of(Kind.TRAY,Direction.NORTH,0):Blocks.AIR.defaultBlockState());
            default->put(l,b,RepairSite.BED_TRAY,laid?RepairBlock.of(Kind.TRAY,Direction.EAST,1):Blocks.AIR.defaultBlockState());
        }
    }
    /** How long the resident waits for a way that stays blocked before setting dinner out where it goes all the same. */
    public static final int WAIT=200;
    /**
     * One tick of the walk with dinner; on arriving it is set out, a place laid, and the resident says sorry. A shut door in the way is
     * opened; with anyone in the way the resident stops and asks to get past, and if the way stays blocked for {@link #WAIT} ticks dinner
     * is set out where it goes all the same. Under the landing's low plaster they stoop. Dinner is only ever in one place: the walk keeps
     * where it had got to while it waits.
     */
    static void carry(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int from=dinner(t);var path=RepairSite.CARRY[from];int tick=t.getInt("CarryTick")+1;
        double total=0;for(int i=1;i<path.length;i++)total+=path[i].distanceTo(path[i-1]);
        double gone=Math.min(total,tick*PACE);var a=find(l,b);
        if(a!=null){double left=gone;Vec3 here=path[path.length-1],next=here;
            for(int i=1;i<path.length;i++){double d=path[i].distanceTo(path[i-1]);if(left<=d){here=path[i-1].lerp(path[i],d<1e-6?1:left/d);next=path[i];break;}left-=d;}
            var to=new Vec3(b.getX()+here.x,b.getY()+here.y,b.getZ()+here.z);
            a.setPose(water(t)>=3&&RepairSite.LOW_CEILING.contains(BlockPos.containing(here.x,5,here.z))?Pose.CROUCHING:Pose.STANDING);
            var box=a.getDimensions(a.getPose()).makeBoundingBox(to);
            openDoors(l,box);
            if(inTheWay(l,a,box)){
                int w=t.getInt("Waited")+1;t.putInt("Waited",w);
                if(w==1)for(var q:group)if(q.distanceTo(a)<8)say(q,RepairTexts.PAST);
                if(w>=WAIT){t.putInt("Waited",0);arrived(l,b,t,group);}
                return;
            }
            t.putInt("Waited",0);
            float yaw=(float)(Math.atan2(next.z-here.z,next.x-here.x)*180/Math.PI)-90;
            a.moveTo(to.x,to.y,to.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);}
        t.putInt("CarryTick",tick);
        if(gone>=total)arrived(l,b,t,group);
    }
    /** Anyone but the resident in this space. */
    static boolean inTheWay(ServerLevel l,LiteraryActor a,AABB box){
        return !l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,box,e->e!=a&&e.isAlive()&&!e.isSpectator()&&!(e instanceof net.minecraft.world.entity.decoration.ArmorStand)).isEmpty();
    }
    /** Shut doors in this space, opened as a hand would. */
    static void openDoors(ServerLevel l,AABB box){
        for(var c:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
            var s=l.getBlockState(c);if(s.getBlock() instanceof DoorBlock door&&!s.getValue(DoorBlock.OPEN))door.setOpen(null,l,s,c.immutable(),true);
        }
    }
    /** Test hook: the walk with dinner finished at once. */
    public static void arrive(ServerLevel l,BlockPos b,MinecraftServer s){var t=world(s);while(t.getInt("Carry")>0)arrived(l,b,t,group(s,b));world(s,t);}
    private static void arrived(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int to=dinner(t)+1;t.putInt("Dinner",to);lay(l,b,to,true);t.putInt("Carry",0);
        var a=find(l,b);if(a!=null){a.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);keep(a,b,off(t)?1:to);}
        for(var q:group)if(a==null||q.distanceTo(a)<16)say(q,RepairTexts.SORRY);
        if(to<t.getInt("DinnerTo"))startCarry(l,b,t);
    }

    // ------------------------------------------------------------------------------------------------ the water
    /** One step of the water where it is now: the puddle across the kitchen, the stain up the wall, the ceiling lower, the landing wet. */
    public static void spread(ServerLevel l,BlockPos b,CompoundTag t){
        if(off(t))return;int n=t.getInt("Spread")+1;t.putInt("Spread",n);
        switch(water(t)){
            case 0->{var floor=RepairSite.kitchenFloor();
                for(int i=0;i<Math.min(n,floor.size());i++)wet(l,b,floor.get(i),i==n-1?0:1);
                if(n>=KITCHEN_WET)moveDinner(l,b,t,1);}
            case 1->{var wall=RepairSite.stainWall();for(int i=0;i<wall.size();i++)stage(l,b,wall.get(i),Math.min(3,n-i/2));
                // The board over the split is the wettest of the wall until it is pulled.
                if(RepairBlock.is(state(l,b,RepairSite.SKIRTING),Kind.STAIN_D1))stage(l,b,RepairSite.SKIRTING,Math.min(3,n));}
            case 3->{for(int i=0;i<RepairSite.SAG.size();i++)stage(l,b,RepairSite.SAG.get(i),Math.min(2,(i<2?n:n-1)));}
            case 4->{int k=0;for(int z=RepairSite.LANDING.z1();z>=RepairSite.LANDING.z0();z--)for(int x=RepairSite.LANDING.x0();x<=RepairSite.LANDING.x1();x++){var c=new BlockPos(x,4,z);if(c.equals(RepairSite.LANDING_TRAY))continue;if(k++<n)wet(l,b,c,1);}}
            default->{}
        }
    }
    /** Standing water on a floor cell that has nothing on it; deeper than it was, never shallower. */
    static void wet(ServerLevel l,BlockPos b,BlockPos c,int depth){
        var s=state(l,b,c);
        if(NavigationAids.isClear(s))put(l,b,c,RepairBlock.of(Kind.PUDDLE,Direction.NORTH,depth));
        else if(RepairBlock.is(s,Kind.PUDDLE)&&s.getValue(RepairBlock.STAGE)<depth)stage(l,b,c,depth);
    }
    /** The water moved on from one leak to the next, and whatever the house does when it gets there. */
    static void moveOn(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer by,String repair){
        int w=water(t)+1;t.putInt("Water",w);t.putInt("Spread",0);t.putInt("Clock",0);
        var list=t.getList("Repairs",Tag.TAG_STRING);list.add(StringTag.valueOf(repair+"|"+by.getGameProfile().getName()));t.put("Repairs",list);
        if(w>=1)moveDinner(l,b,t,1);
        if(w==2)RepairSite.treads(l,b,true);
        if(w==3){RepairSite.treads(l,b,false);RepairSite.lowCeiling(l,b,true);moveDinner(l,b,t,2);}
        if(w==4){for(var c:RepairSite.frontFloor())wet(l,b,c,2);moveDinner(l,b,t,3);}
        spread(l,b,t);
    }

    // ------------------------------------------------------------------------------------------------ hands
    /** A hand on something of the house's; true when it was the house's to answer. */
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var l=p.serverLevel();var s=l.getBlockState(b.offset(rel));var t=world(p.server);boolean done=true;
        if(fixture(p,rel,t,own))done=true;
        else if(RepairBlock.is(s))switch(s.getValue(RepairBlock.KIND)){
            case TAP->{
                if(off(t)){if(s.getValue(RepairBlock.STAGE)==0)stage(l,b,rel,1);cue(p,s.getValue(RepairBlock.STAGE)>=1?RepairTexts.TAP_IS_OFF:RepairTexts.TAP_DRY);}
                else if(water(t)==0){stage(l,b,rel,1);cue(p,RepairTexts.TAP_OFF);moveOn(l,b,t,p,"tap");}
                else cue(p,RepairTexts.TAP_IS_OFF);
            }
            case STAIN_D1->{
                if(!rel.equals(RepairSite.SKIRTING))done=false;
                else if(water(t)==1&&!off(t)){put(l,b,rel,RepairBlock.of(Kind.SKIRTING,Direction.SOUTH,1));cue(p,RepairTexts.SKIRTING_OFF);}
                else cue(p,RepairTexts.SKIRTING);
            }
            case SKIRTING->{int st=s.getValue(RepairBlock.STAGE);
                if(st==0&&water(t)==1&&!off(t)){stage(l,b,rel,1);cue(p,RepairTexts.SKIRTING_OFF);}
                else if(st==1&&!off(t)&&water(t)==1){var hand=p.getMainHandItem();
                    if(wraps(hand)){boolean towel=is(hand,"towel");hand.shrink(1);stage(l,b,rel,2);cue(p,towel?RepairTexts.WRAPPED:RepairTexts.WRAPPED_CLOTH);moveOn(l,b,t,p,towel?"pipe":"pipe_cloth");}else cue(p,RepairTexts.SPLIT);}
                else cue(p,st==2?repairs(t).contains("pipe_cloth")?RepairTexts.WRAPPED_DONE_CLOTH:RepairTexts.WRAPPED_DONE:RepairTexts.SKIRTING);
            }
            case BOARD->{int st=s.getValue(RepairBlock.STAGE);
                if(st==0&&water(t)==2&&!off(t)){stage(l,b,rel,1);cue(p,RepairTexts.LIFTED);}
                else cue(p,st==1?RepairTexts.SEIZED:st==2?RepairTexts.VALVE_DONE:RepairTexts.RUNNER);
            }
            case SAG,SAG_NW,SAG_NE,SAG_W,SAG_E,SAG_SW,SAG_SE->{int st=s.getValue(RepairBlock.STAGE);
                if(water(t)==3&&!off(t)&&longThing(p.getMainHandItem())){burst(l,b);cue(p,RepairTexts.BURST);moveOn(l,b,t,p,"ceiling");}
                else cue(p,st==3?RepairTexts.BURST_DONE:water(t)==3&&!off(t)?RepairTexts.BULGE:RepairTexts.CEILING);
            }
            case BROOM->{if(s.getValue(RepairBlock.STAGE)==0){stage(l,b,rel,1);LiteraryVignettes.give(p,broom());cue(p,RepairTexts.BROOM);}else done=false;}
            case STOPCOCK->turn(p,l,b,t,own);
            case TABLE->{if(!eat(p,rel,t,own))cue(p,RepairTexts.table(s.getValue(RepairBlock.STAGE)));}
            case LOW_TABLE,TRAY->{if(!eat(p,rel,t,own))cue(p,RepairTexts.DINNER);}
            case HALL_STAND->cue(p,RepairTexts.STAND);
            default->done=false;
        }
        else done=false;
        world(p.server,t);return done;
    }
    /** With the water off, a hand on dinner where it was laid last: the reader sits down to it. True when it was that. */
    static boolean eat(ServerPlayer p,BlockPos rel,CompoundTag t,CompoundTag own){
        if(!off(t)||t.getInt("Carry")>0||!rel.equals(dinnerAt(dinner(t))))return false;
        if(own.getBoolean("Ate")){cue(p,RepairTexts.ATE);return true;}
        own.putBoolean("Ate",true);cue(p,RepairTexts.SAT);say(p,RepairTexts.EAT);return true;
    }
    /** The house's furniture, each with a word: the sink's pressure going with the repairs, a towel on the hooks. */
    static boolean fixture(ServerPlayer p,BlockPos rel,CompoundTag t,CompoundTag own){
        if(rel.equals(RepairSite.SINK))cue(p,off(t)?RepairTexts.SINK_OFF:water(t)==0?RepairTexts.SINK:RepairTexts.SINK_THIN);
        else if(rel.equals(RepairSite.STOVE))cue(p,RepairTexts.STOVE);
        else if(rel.equals(RepairSite.DRESSER))cue(p,RepairTexts.DRESSER);
        else if(rel.equals(RepairSite.BIN))cue(p,RepairTexts.BIN);
        else if(rel.equals(RepairSite.BED_HEAD)||rel.equals(RepairSite.BED_FOOT)||rel.equals(RepairSite.BOX_HEAD)||rel.equals(RepairSite.BOX_FOOT))cue(p,RepairTexts.BED);
        else if(rel.equals(RepairSite.HOOKS)){
            if(!off(t)&&water(t)<=1&&!carries(p,"towel")&&own.getInt("Spares")<SPARES){own.putInt("Spares",own.getInt("Spares")+1);LiteraryVignettes.give(p,towel());cue(p,RepairTexts.HOOK_TOWEL);}
            else cue(p,RepairTexts.HOOKS);}
        else return false;
        return true;
    }
    /** The ceiling burst, and its plaster down on the front room's floor, the heap under the middle. */
    static void burst(ServerLevel l,BlockPos b){
        for(var c:RepairSite.SAG)stage(l,b,c,3);
        for(var c:RepairSite.FALLEN)if(NavigationAids.isClear(state(l,b,c)))put(l,b,c,RepairBlock.of(Kind.FALLEN_PLASTER,Direction.NORTH,c.getZ()==-4?2:c.getZ()==-5?1:0));
    }
    /**
     * The stop valve under the landing, hit: seized until it is hit, then it gives and turns, and the stairs dry. True when it was the
     * valve.
     */
    public static boolean hit(ServerPlayer p,BlockPos pos){
        if(!inside(p))return false;var b=base(p);if(b==null||!pos.subtract(b).equals(RepairSite.BOARD))return false;
        var l=p.serverLevel();var t=world(p.server);
        if(RepairBlock.stage(state(l,b,RepairSite.BOARD))!=1||water(t)!=2||off(t))return false;
        stage(l,b,RepairSite.BOARD,2);heard(p,Vec3.atCenterOf(pos),SoundEvents.ANVIL_LAND,.3F,1.6F);cue(p,RepairTexts.FREED);
        moveOn(l,b,t,p,"valve");world(p.server,t);return true;
    }
    /** The stopcock under the front step: four stiff turns, and on the fourth the water stops everywhere at once. */
    static void turn(ServerPlayer p,ServerLevel l,BlockPos b,CompoundTag t,CompoundTag own){
        // A reader come in after it was turned, while others were still inside, has their ending here: the account names who turned it.
        if(off(t)){cue(p,RepairTexts.STOPCOCK_IS_OFF);mark(own,t,p,TURNED);return;}
        int n=t.getInt("Turns")+1;t.putInt("Turns",n);
        stage(l,b,RepairSite.STOPCOCK,n>=TURNS?3:Math.min(2,n));
        for(var q:group(p.server,b))heard(q,at(b,.5,-2.5,-.5),SoundEvents.IRON_DOOR_CLOSE,.8F,.45F+.05F*n);
        if(n<TURNS){cue(p,RepairTexts.STOPCOCK_TURN);return;}
        cue(p,RepairTexts.STOPCOCK_OFF);
        t.putBoolean("Off",true);t.putInt("Wring",1);t.putString("Turner",p.getGameProfile().getName());
        var tap=state(l,b,RepairSite.TAP);if(RepairBlock.is(tap,Kind.TAP)&&tap.getValue(RepairBlock.STAGE)==0)stage(l,b,RepairSite.TAP,1);
        // The stairs and the landing's plaster stop running.
        RepairSite.treads(l,b,false);for(var c:RepairSite.LOW_CEILING)stage(l,b,c,0);
        // The resident is downstairs, by the front room's low table, when the towel is wrung overhead.
        var a=find(l,b);if(a!=null&&t.getInt("Carry")<=0)keep(a,b,1);
        // The turner's own record is the caller's, saved after the hand is answered; everyone else's is saved here.
        for(var q:group(p.server,b))if(q!=p)finish(q,t,TURNED);
        mark(own,t,p,TURNED);
    }
    /** A reader's ending: what the account will tell copied into their own record, and the account made ready. */
    static void finish(ServerPlayer p,CompoundTag t,String outcome){var own=own(p);if(mark(own,t,p,outcome))save(p,own);}
    /** The same, into a record the caller saves; false when the reader already had their ending. 0.4.826: a look out of the front door settles nothing: until the account has been opened it tells what was done after it. */
    static boolean mark(CompoundTag own,CompoundTag t,ServerPlayer p,String outcome){
        boolean ready=own.getBoolean("Ready");if(ready&&(own.contains(SceneEvening.ACCOUNT)||!own.getString("Outcome").equals(KEPT)))return false;
        own.put("Repairs",t.getList("Repairs",Tag.TAG_STRING).copy());own.putInt("Dinner",dinner(t));own.putString("Turner",t.getString("Turner"));
        if(ready)own.putString("Outcome",outcome);else LiteraryVignettes.ready(p,PLACE,own,outcome);return true;
    }

    // ------------------------------------------------------------------------------------------------ the house going on
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){step(e.getServer(),e.getServer().getTickCount());}
    /** One tick of the house, for everyone in it. */
    public static void step(MinecraftServer s,long tick){
        var t=world(s);if(!t.contains("Base"))return;var b=BlockPos.of(t.getLong("Base"));
        var l=s.getLevel(NovelRooms.dimension(PLACE));if(l==null)return;
        var group=group(s,b);within(s,t,group);
        if(group.isEmpty()){
            int empty=t.getInt("Empty")+1;t.putInt("Empty",empty);
            if(empty>=RESET){world(s,SceneReset.due(l,house(b),t,()->reset(l,b))?new CompoundTag():t);return;}
            world(s,t);return;
        }
        if(SceneReset.pending(t)){
            // Put back before anyone plays on; until the whole site is loaded, the scene waits.
            if(SceneReset.readyForReaders(l,house(b))){reset(l,b);world(s,new CompoundTag());for(var q:group){var own=own(q);arrive(q,b,own);save(q,own);}}
            return;}
        t.putInt("Empty",0);
        if(t.getInt("Carry")>0)carry(l,b,t,group);else beat(l,b,t,group);
        if(!off(t)){int c=t.getInt("Clock")+1;t.putInt("Clock",c);if(c>=SPREAD){t.putInt("Clock",0);spread(l,b,t);}}
        if(t.getInt("Wring")>0)wring(l,b,t,group);
        for(var q:group)reader(l,b,t,q,tick);
        if(tick%40==0){ensure(l,b,t);RepairSite.clearStair(l,b);}
        if(tick%20==0){dry(l,b,t);broomBack(l,b,group);}
        world(s,t);
    }
    /** 0.4.826: whoever was in the house a moment ago and is not in it now, whichever way they went (by a door, or sent out by the House): nothing of the house's goes with them. One who has only logged off is still in it. */
    static void within(MinecraftServer s,CompoundTag t,List<ServerPlayer> group){
        var now=new ListTag();for(var q:group)now.add(StringTag.valueOf(q.getStringUUID()));
        var was=t.getList("Within",Tag.TAG_STRING);
        for(int i=0;i<was.size();i++){var id=was.get(i);if(now.contains(id))continue;ServerPlayer gone=null;for(var q:s.getPlayerList().getPlayers())if(q.getStringUUID().equals(id.getAsString()))gone=q;
            if(gone==null||inside(gone))now.add(id.copy());else depart(gone);}
        t.put("Within",now);
    }
    /** 0.4.826: the broom is back in its corner once nobody in the house has it and it lies nowhere in it: it is the only thing of the house's that reaches the ceiling. */
    static void broomBack(ServerLevel l,BlockPos b,List<ServerPlayer> group){
        if(!Chunks.here(l,b.offset(RepairSite.BROOM)))return;var s=state(l,b,RepairSite.BROOM);if(!RepairBlock.is(s,Kind.BROOM)||s.getValue(RepairBlock.STAGE)==0)return;
        for(var q:group)if(carries(q,"broom"))return;
        if(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,house(b),e->is(e.getItem(),"broom")).isEmpty())stage(l,b,RepairSite.BROOM,0);
    }
    /** RV-05: now and then, while nothing is being carried, the resident has a moment with their own house: a word about the napkins,
     * dinner or the wallpaper, said to whoever is near enough to hear, and the table straightened. It changes nothing in the repairs,
     * and a reader elsewhere in the house neither hears it nor waits on it. */
    static void beat(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int c=t.getInt("BeatClock")+1;if(c<BEAT){t.putInt("BeatClock",c);return;}
        t.putInt("BeatClock",0);
        var a=find(l,b);if(a==null)return;
        var near=new ArrayList<ServerPlayer>();for(var q:group)if(!q.isSpectator()&&Math.abs(q.getY()-a.getY())<2&&q.distanceTo(a)<=BEAT_NEAR)near.add(q);
        if(near.isEmpty())return;
        int n=t.getInt("Beats");t.putInt("Beats",n+1);
        var line=RepairTexts.beat(n,water(t),off(t),dinner(t));var table=Vec3.atCenterOf(b.offset(dinnerAt(dinner(t))));
        for(var q:near){say(q,line);cue(q,RepairTexts.STRAIGHTEN);
            heard(q,table,net.minecraft.sounds.SoundEvents.WOOL_PLACE,.5F,1.2F);heard(q,table,net.minecraft.sounds.SoundEvents.CHAIN_STEP,.25F,1.8F);
            var own=own(q);own.putInt("Beats",own.getInt("Beats")+1);save(q,own);}
    }
    /** What the house does to one reader this tick: the water seen and heard, the wet stairs, the flood, and the front door. */
    static void reader(ServerLevel l,BlockPos b,CompoundTag t,ServerPlayer q,long tick){
        var r=rel(q,b);
        if(!off(t)){
            int w=water(t);
            if(tick%15==0)drips(l,b,q,w);
            if(w==2&&RepairSite.onStair(r)){
                if(tick%20==0)q.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,1,false,false,false));
                if(tick%8==0&&q.getDeltaMovement().horizontalDistanceSqr()>1e-3)heard(q,q.position(),SoundEvents.MUD_STEP,.6F,.8F);
                if(q.isSprinting())slide(q);
            }
        }
        if(tick%20==0){var under=state(l,b,BlockPos.containing(r));if(RepairBlock.is(under,Kind.PUDDLE)&&under.getValue(RepairBlock.STAGE)>=2)q.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,1,false,false,false));}
        if(!off(t)&&tick%25==0&&RepairSite.under(r))crawlDrip(l,b,q,r);
        frontDoor(q,b,t,tick);
    }
    /** A reader running on the wet treads: their feet go from under them and they slide down. */
    public static void slide(ServerPlayer q){
        q.setSprinting(false);q.setDeltaMovement(0,-.1,.55);q.hurtMarked=true;cue(q,RepairTexts.SLIP);
    }
    /** The water where it is now, seen and heard by one reader. */
    static void drips(ServerLevel l,BlockPos b,ServerPlayer q,int w){
        switch(w){
            case 0->{seen(l,q,ParticleTypes.FALLING_WATER,at(b,-.5,2.9,-10.8),2,.05);heard(q,at(b,-.5,1,-10.8),SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,.7F,1F);
                seen(l,q,ParticleTypes.SPLASH,at(b,-.5,4.9,-10.5),4,.3);}
            case 1->seen(l,q,ParticleTypes.FALLING_WATER,at(b,-2.5+q.getRandom().nextInt(4),4.3+q.getRandom().nextFloat()*2,-6.95),2,.3);
            case 2->{seen(l,q,ParticleTypes.SPLASH,at(b,3,1+q.getRandom().nextInt(4),-2.5-q.getRandom().nextInt(4)),3,.4);}
            case 3->{seen(l,q,ParticleTypes.FALLING_WATER,at(b,-2,2.6,-3.5),3,.4);heard(q,at(b,-2,2,-4),SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,.6F,.9F);}
            default->{seen(l,q,ParticleTypes.FALLING_WATER,at(b,-2,2.6,-3.5),6,.6);seen(l,q,ParticleTypes.FALLING_WATER,at(b,3,6.9,-11),3,.6);heard(q,at(b,3,5,-11),SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,.6F,1.1F);}
        }
    }
    /** Under the floor, water dripping between the joists near the reader, faint. */
    static void crawlDrip(ServerLevel l,BlockPos b,ServerPlayer q,Vec3 r){
        var at=at(b,Math.floor(r.x)+.5+q.getRandom().nextInt(3)-1,-1.1,Math.floor(r.z)+.5-q.getRandom().nextInt(3));
        seen(l,q,ParticleTypes.FALLING_WATER,at,1,.2);heard(q,at,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,.25F,.8F+q.getRandom().nextFloat()*.3F);
    }
    /** After the stopcock: the standing water drying, a cell a second, deep water first going shallow. */
    static void dry(ServerLevel l,BlockPos b,CompoundTag t){
        if(!off(t))return;
        var cells=new ArrayList<BlockPos>(RepairSite.kitchenFloor());cells.addAll(RepairSite.frontFloor());
        for(int z=RepairSite.LANDING.z0();z<=RepairSite.LANDING.z1();z++)for(int x=RepairSite.LANDING.x0();x<=RepairSite.LANDING.x1();x++)cells.add(new BlockPos(x,4,z));
        for(var c:cells){var s=state(l,b,c);if(!RepairBlock.is(s,Kind.PUDDLE))continue;
            int st=s.getValue(RepairBlock.STAGE);if(st>0)stage(l,b,c,st-1);else put(l,b,c,Blocks.AIR.defaultBlockState());return;}
    }
    /** Overhead, through the floor, someone wringing out a towel: water pattering into a bucket, twice, then once more. */
    static void wring(ServerLevel l,BlockPos b,CompoundTag t,List<ServerPlayer> group){
        int n=t.getInt("Wring")+1;t.putInt("Wring",n);
        for(int i=0;i<WRING.length;i++)if(n==WRING[i]){
            for(var q:group){var over=q.position().add(0,3.2,0);
                for(int k=0;k<5;k++)heard(q,over,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,.9F,.9F+.08F*k);
                heard(q,over,SoundEvents.BUCKET_EMPTY,.35F,1.3F);
                if(i==0)cue(q,RepairTexts.WRING);
                var own=own(q);own.putInt("Wrung",own.getInt("Wrung")+1);save(q,own);}
            // After the last, the wrung towel is left over the basin and the bucket by it has the water in it.
            if(i==WRING.length-1){t.putInt("Wring",0);stage(l,b,RepairSite.TAP,3);if(RepairBlock.is(state(l,b,RepairSite.BUCKET),Kind.BUCKET))stage(l,b,RepairSite.BUCKET,1);}
        }
    }
    /**
     * A reader in the front doorway on their way out, having been further in than the front room, with a repair made and the water still
     * running: they kept mending. The hall in front of the doorway, which the stair comes down into, is not the doorway.
     */
    static void frontDoor(ServerPlayer q,BlockPos b,CompoundTag t,long tick){
        var r=rel(q,b);boolean door=doorway(r);
        if(!door&&(tick%10!=0||!deep(r)))return;
        var own=own(q);
        if(!door){if(!own.getBoolean("In")){own.putBoolean("In",true);save(q,own);}return;}
        if(!own.getBoolean("In")||off(t)||t.getList("Repairs",Tag.TAG_STRING).isEmpty())return;
        if(own.getBoolean("Ready")&&own.getInt("Dinner")==dinner(t)&&own.getList("Repairs",Tag.TAG_STRING).equals(t.getList("Repairs",Tag.TAG_STRING)))return;
        finish(q,t,KEPT);
    }
    /** In the front doorway at (0, 0, 0), or past it in the House's passage beyond. */
    public static boolean doorway(Vec3 r){return r.z>-.1&&r.x>-2&&r.x<3&&r.y>-.5&&r.y<4;}
    /** Further in than the front room and the hall: the kitchen, upstairs, the yard or under the floor. */
    public static boolean deep(Vec3 r){
        for(var a:List.of(RepairSite.KITCHEN,RepairSite.LANDING,RepairSite.FRONT_BEDROOM,RepairSite.BATHROOM,RepairSite.BOX_ROOM,RepairSite.YARD))if(a.contains(r))return true;
        return RepairSite.under(r);
    }
    /** A reader gone from the place, by the front door or the yard gate: nothing of the house's goes with them. */
    public static void depart(ServerPlayer p){
        var inv=p.getInventory();boolean any=false;
        for(int i=0;i<inv.getContainerSize();i++){var c=inv.getItem(i).get(DataComponents.CUSTOM_DATA);if(c!=null&&c.copyTag().contains("Repair807")){inv.setItem(i,ItemStack.EMPTY);any=true;}}
        if(any)p.inventoryMenu.broadcastChanges();
    }
    /** The house put back as it was before anyone came, once it has stood empty a while. */
    public static void reset(ServerLevel l,BlockPos b){
        var a=find(l,b);if(a!=null)a.discard();
        var all=new ArrayList<BlockPos>(RepairSite.kitchenFloor());all.addAll(RepairSite.frontFloor());
        for(int z=RepairSite.LANDING.z0();z<=RepairSite.LANDING.z1();z++)for(int x=RepairSite.LANDING.x0();x<=RepairSite.LANDING.x1();x++)all.add(new BlockPos(x,4,z));
        for(var c:all)if(RepairBlock.is(state(l,b,c),Kind.PUDDLE))put(l,b,c,Blocks.AIR.defaultBlockState());
        RepairSite.refit(l,b);
    }

    // ------------------------------------------------------------------------------------------------ events
    /** From the second leak until the water is off at the main the doors have swollen and stick: the first try only moves them in their
     * frames. With the water off they open first time again. */
    @SubscribeEvent(priority=EventPriority.HIGH) public static void doors(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||!inside(p))return;
        var s=e.getLevel().getBlockState(e.getPos());if(!(s.getBlock() instanceof DoorBlock)||s.getValue(DoorBlock.OPEN))return;
        var b=base(p);var t=world(p.server);if(b==null||water(t)<2||off(t))return;
        if(stuck(p,e.getPos().subtract(b),p.server.getTickCount())){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);}
    }
    /** Whether this try at a swollen door only moves it in its frame; the next try soon after opens it. Public for the tests. */
    public static boolean stuck(ServerPlayer p,BlockPos rel,long now){
        var lower=p.serverLevel().getBlockState(LiteraryVignettes.base(p,PLACE).offset(rel)).getValue(DoorBlock.HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER?rel.below():rel;
        String key=p.getStringUUID()+"@"+lower.asLong();Long first=STUCK.get(key);
        if(first!=null&&now-first<=LOOSE){STUCK.remove(key);return false;}
        STUCK.put(key,now);heard(p,Vec3.atCenterOf(LiteraryVignettes.base(p,PLACE).offset(lower)),SoundEvents.WOODEN_DOOR_CLOSE,.6F,.6F);cue(p,RepairTexts.STICKS);return true;
    }
    /** The stop valve is hit, not turned by hand. */
    @SubscribeEvent public static void hit(PlayerInteractEvent.LeftClickBlock e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||e.getAction()!=PlayerInteractEvent.LeftClickBlock.Action.START)return;
        if(hit(p,e.getPos()))e.setCanceled(true);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){var id=e.getEntity().getStringUUID();STUCK.keySet().removeIf(k->k.startsWith(id));}
    public static void clearAll(){STUCK.clear();}
    static boolean holding(Player p,String what){return is(p.getMainHandItem(),what);}
}
