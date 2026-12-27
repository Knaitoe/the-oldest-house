package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.804, the closing fire doors (docs/design/specs/2026-12-07-new-halls-and-hazards-design.md, 5). The owner: "A long
 * institutional hall divided by heavy doors on closers. Opening each door gives you a clear view of the next stretch. When the door
 * behind shuts, the next one begins closing too. You can wedge them with nearby objects, but carrying wedges takes time and leaves you
 * exposed. Establish the mechanism safely before introducing anything approaching from behind."
 *
 * <p>Six double doors ({@link FireDoorBlock}) stand across the hall, {@link #DOORS}. A shut door opens with a right-click, slowly
 * ({@link #SWING}). An open door stands open while a reader is by it; with nobody by it, its closer takes it shut over {@link #CLOSE}
 * and it bangs. A bang starts the next door ahead closing, whoever is by it. Each stretch has a side bay ({@link WedgeStoreBlock}) of
 * things to hold a door with: a box of wedges, an extinguisher, a stacking chair. One is put under an open door with a right-click while
 * it is held, and the door stays open; a right-click on a held door kicks it loose, and the door bangs at once. A chair is carried at
 * half pace. Once a reader has gone through the third door from the near side, something comes from behind: never seen, its steps heavy
 * on the floor, every door in its way that is shut and unwedged holding it {@link #HOLD} before it bangs open. If it reaches such a reader
 * they are thrown through the next door ahead, for three hearts and never the last, and every door behind them bangs shut. All the
 * hall's state is the hazard's room tag (HallwayHazards), shared by every reader in it.
 */
public final class FireDoors {
    private FireDoors(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.FIRE_DOORS;
    public static final int WEST=-2,EAST=2,NEAR=-1,FAR=-52,BAY_X=-3;
    public static final int[] DOORS={-8,-16,-24,-32,-40,-48};
    /** Ticks a shut door takes to swing open; ticks the closer takes; how near a reader keeps it open; ticks a shut door holds what comes. */
    public static final int SWING=20,CLOSE=60,BY=2,HOLD=80;
    /** Ticks to a step of what comes; the door a reader must be through before it starts (the third); its blow; ticks away before the hall is put back. */
    public static final int PACE=7,FIRST=2,THROW=6,AWAY=200;
    /** 0.4.826: a stretch of the hall, door to door: how far from anybody what comes starts. */
    public static final int STRETCH=8;
    public static final int SHUT=0,OPENING=1,OPEN=2,AJAR=3;
    public static final int BRACE=60,CHAIR_HOLD=80;
    /** 0.4.824: ticks a reader who held the trailer door holds a shut one here before what comes gives it up (HouseAbilities.HELD_DOOR). */
    public static final int GIVES_UP=160;
    /** Steps what comes takes going back after it gives a door up, before it is gone. */
    static final int BACK=10;
    static final String HOLD_HINT="Something is at the door you came through. You have held a door like this before: crouch against it, empty-handed, and face it.";
    public static boolean barricaded(CompoundTag room,int i){return room.getBoolean("Chair"+i);}
    public static int door(int z){for(int i=0;i<DOORS.length;i++)if(DOORS[i]==z)return i;return -1;}
    public static int state(CompoundTag room,int i){return room.getInt("S"+i);}
    public static int timer(CompoundTag room,int i){return room.getInt("T"+i);}
    public static FireDoorBlock.Wedge wedge(CompoundTag room,int i){return FireDoorBlock.Wedge.values()[Math.max(0,Math.min(3,room.getInt("W"+i)))];}
    public static boolean forced(CompoundTag room,int i){return room.getBoolean("C"+i);}
    public static boolean coming(CompoundTag room){return room.getBoolean("FOn");}
    /** 0.4.824: what came gave a held door up and went back; nothing comes again until the hall is put back. */
    public static boolean gone(CompoundTag room){return room.getBoolean("FGone");}
    /** Where what comes is, as the hall's z. */
    public static int behind(CompoundTag room){return room.getInt("FZ");}
    public static boolean held(CompoundTag room,UUID reader){return has(room,"Held",reader);}
    /** Whether a reader's own wedge is in a door now. */
    public static boolean holding(CompoundTag room,UUID reader){for(int i=0;i<DOORS.length;i++)if(wedge(room,i)!=FireDoorBlock.Wedge.NONE&&room.getString("O"+i).equals(reader.toString()))return true;return false;}
    /** What the bays hold belongs to the hall: marked, and left in the hall by whoever carries it out. */
    public static final String HALL_TAG="FireDoorsHall";
    static ItemStack hallItem(Item item){var s=new ItemStack(item);var tag=new CompoundTag();tag.putBoolean(HALL_TAG,true);s.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));return s;}
    public static boolean hallItem(ItemStack s){var d=s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);return d!=null&&d.copyTag().getBoolean(HALL_TAG);}
    /** A reader leaving the hall at either end leaves what is the hall's in the bay by that end's door, so the bays never fill twice. */
    static void leaveBehind(ServerLevel l,BlockPos b,ServerPlayer p,int door){
        int left=0;var inv=p.getInventory();
        for(int k=0;k<inv.getContainerSize();k++){var st=inv.getItem(k);if(st.isEmpty()||!hallItem(st))continue;
            var kind=st.is(OrdinaryHallRegistry.CHAIR.get())?WedgeStoreBlock.Kind.CHAIR:st.is(OrdinaryHallRegistry.EXTINGUISHER.get())?WedgeStoreBlock.Kind.EXTINGUISHER:WedgeStoreBlock.Kind.BOX;
            var at=b.offset(BAY_X,0,DOORS[door]+(kind==WedgeStoreBlock.Kind.BOX?5:kind==WedgeStoreBlock.Kind.EXTINGUISHER?4:3));var bs=Chunks.here(l,at)?l.getBlockState(at):Blocks.AIR.defaultBlockState();
            if(WedgeStoreBlock.is(bs)){int full=WedgeStoreBlock.full(kind).getValue(WedgeStoreBlock.LEFT);l.setBlock(at,bs.setValue(WedgeStoreBlock.LEFT,Math.min(full,bs.getValue(WedgeStoreBlock.LEFT)+st.getCount())),3);}
            left+=st.getCount();inv.setItem(k,ItemStack.EMPTY);}
        if(left>0)p.displayClientMessage(Component.literal("You leave what you took from the hall by the door.").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);
    }

    // ---- the hall ----

    public static void build(ServerLevel l,BlockPos b){
        var wall=WaxRegistry.material("block").defaultBlockState();var floor=WaxRegistry.material("lino").defaultBlockState();var ceiling=WaxRegistry.material("tile").defaultBlockState();
        var r=PLACE.room();HallwayVariants.box(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0,wall);
        HallwayVariants.box(l,b,WEST,0,FAR,EAST,2,NEAR,HallwayVariants.air());HallwayVariants.box(l,b,-1,0,FAR-1,1,2,FAR-1,HallwayVariants.air());
        HallwayVariants.box(l,b,WEST,-1,FAR-1,EAST,-1,NEAR,floor);HallwayVariants.box(l,b,WEST,3,FAR-1,EAST,3,NEAR,ceiling);
        for(int i=0;i<DOORS.length;i++){
            int d=DOORS[i];HallwayVariants.box(l,b,WEST,0,d,EAST,2,d,wall);
            // The bay before the door: the wedges, the extinguisher and the chair.
            HallwayVariants.box(l,b,BAY_X,0,d+3,BAY_X,2,d+5,HallwayVariants.air());HallwayVariants.box(l,b,BAY_X,-1,d+3,BAY_X,-1,d+5,floor);HallwayVariants.box(l,b,BAY_X,3,d+3,BAY_X,3,d+5,ceiling);
        }
        // 0.4.841: one light in the middle of every stretch from door to door. They had been set every six blocks whatever the doors did: the last stretch had none.
        for(int i=0;i<=DOORS.length;i++){int from=i==0?NEAR:DOORS[i-1]-1,to=i<DOORS.length?DOORS[i]+1:FAR;HallwayVariants.set(l,b,0,3,(from+to)/2,Blocks.SEA_LANTERN.defaultBlockState());}
        reset(l,b,HallwayHazards.state(l,b));
    }
    /** The whole of the hall. */
    static AABB hall(BlockPos b){var r=PLACE.room();return new AABB(b.getX()+r.minX(),b.getY()+r.minY(),b.getZ()+r.minZ(),b.getX()+r.maxX()+1,b.getY()+r.maxY()+1,b.getZ()+r.maxZ()+1);}
    /** Every door shut and unheld, every bay full, nothing coming. */
    public static void reset(ServerLevel l,BlockPos b,CompoundTag room){
        // 0.4.826: what a reader brought and left holding a door or barring one is not the hall's to keep: it lies by that door. The hall's own is gathered up from the floor, since the bays have all of it again.
        for(int i=0;i<DOORS.length;i++){
            if(wedge(room,i)!=FireDoorBlock.Wedge.NONE&&!room.getBoolean("H"+i))drop(l,b,room,i);
            if(room.getBoolean("Paid"+i)&&!room.getBoolean("Bay"+i))unbar(l,b,room,i);
        }
        for(var e:l.getEntitiesOfClass(ItemEntity.class,hall(b),e->hallItem(e.getItem())))e.discard();
        for(var k:new ArrayList<>(room.getAllKeys()))room.remove(k);
        for(int i=0;i<DOORS.length;i++){
            shutWhenClear(l,b,room,i,false);int d=DOORS[i];
            HallwayVariants.set(l,b,BAY_X,0,d+5,WedgeStoreBlock.full(WedgeStoreBlock.Kind.BOX));
            HallwayVariants.set(l,b,BAY_X,0,d+4,WedgeStoreBlock.full(WedgeStoreBlock.Kind.EXTINGUISHER));
            HallwayVariants.set(l,b,BAY_X,0,d+3,WedgeStoreBlock.full(WedgeStoreBlock.Kind.CHAIR));
        }
        save(l,b,room);
    }
    static void save(ServerLevel l,BlockPos b,CompoundTag room){LabyrinthData.get(l.getServer()).setStateEntry(HallwayHazards.STATE,Long.toString(b.asLong()),room);}
    private static void set(ServerLevel l,BlockPos b,int i,boolean open,FireDoorBlock.Wedge wedge){
        for(var c:FireDoorBlock.Column.values())for(var h:DoubleBlockHalf.values())
            HallwayVariants.set(l,b,c.ordinal()-1,h==DoubleBlockHalf.LOWER?0:1,DOORS[i],FireDoorBlock.of(c,h,open,wedge));
    }
    private static BlockPos at(BlockPos b,int i){return b.offset(0,0,DOORS[i]);}

    // Only the two central blocks move far enough to see through before the full swing.
    private static void crack(ServerLevel l,BlockPos b,int i){
        for(var h:DoubleBlockHalf.values())HallwayVariants.set(l,b,0,h==DoubleBlockHalf.LOWER?0:1,DOORS[i],
            FireDoorBlock.of(FireDoorBlock.Column.MID,h,false,FireDoorBlock.Wedge.NONE).setValue(FireDoorBlock.AJAR,true));
    }
    private static boolean facing(ServerPlayer p,BlockPos b,int i){
        var c=at(b,i);
        double dx=p.getX()-c.getX()-.5,dz=p.getZ()-c.getZ()-.5;
        return p.isAlive()&&!p.isSpectator()&&p.isShiftKeyDown()&&p.getMainHandItem().isEmpty()
            &&Math.abs(dx)<1.8&&Math.abs(dz)<2.1&&Math.abs(p.getY()-b.getY())<1.25
            &&p.getLookAngle().z*Math.signum(dz)<-.5;
    }
    private static void unbar(ServerLevel l,BlockPos b,CompoundTag room,int i){
        if(!barricaded(room,i))return;
        room.remove("Chair"+i);
        if(room.getBoolean("Paid"+i)){
            var c=at(b,i);
            l.addFreshEntity(new ItemEntity(l,c.getX()+.5,c.getY()+.25,c.getZ()-.6,
                room.getBoolean("Bay"+i)?hallItem(OrdinaryHallRegistry.CHAIR.get()):new ItemStack(OrdinaryHallRegistry.CHAIR.get())));
        }
        room.remove("Paid"+i);room.remove("Bay"+i);
        l.playSound(null,at(b,i),SoundEvents.METAL_BREAK,SoundSource.BLOCKS,.7F,.7F);
    }
    // ---- the doors ----

    /** A right-click on a door: a shut door starts to swing; an open one is held with what the reader carries, or kicked loose. */
    public static boolean use(ServerLevel l,BlockPos at,ServerPlayer p,ItemStack stack){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return false;
        var b=LabyrinthPlaces.base(origin,PLACE);if(b==null||!FireDoorBlock.is(l.getBlockState(at)))return false;
        int i=door(at.getZ()-b.getZ());if(i<0)return false;
        var room=HallwayHazards.state(l,b);boolean done=act(l,b,room,i,p,stack);save(l,b,room);return done;
    }
    public static boolean act(ServerLevel l,BlockPos b,CompoundTag room,int i,ServerPlayer p,ItemStack stack){
        int s=state(room,i);
        if(s==SHUT){
            if(barricaded(room,i)){
                unbar(l,b,room,i);set(l,b,i,false,FireDoorBlock.Wedge.NONE);return true;
            }
            // The pursuit comes from the entrance. The back of the chair rests against the far face.
            if(stack.is(OrdinaryHallRegistry.CHAIR.get())&&p.getZ()<at(b,i).getZ()+.5){
                room.putBoolean("Chair"+i,true);room.putBoolean("Bay"+i,hallItem(stack));
                boolean paid=!p.getAbilities().instabuild;room.putBoolean("Paid"+i,paid);
                if(paid)stack.shrink(1);
                set(l,b,i,false,FireDoorBlock.Wedge.CHAIR);
                l.playSound(null,at(b,i),SoundEvents.METAL_PLACE,SoundSource.BLOCKS,.8F,.65F);
                p.displayClientMessage(Component.literal("The chair catches under the bar."),true);return true;
            }
            if(stack.isEmpty()&&facing(p,b,i)){
                room.putInt("S"+i,AJAR);room.putUUID("Peek"+i,p.getUUID());crack(l,b,i);
                l.playSound(null,at(b,i),SoundEvents.IRON_DOOR_OPEN,SoundSource.BLOCKS,.25F,.65F);
                return true;
            }
            if(!has(room,"DoorHint",p.getUUID())){
                add(room,"DoorHint",p.getUUID());
                p.displayClientMessage(Component.literal("These doors want to shut. Crouch close, empty-handed, and one will open a crack for you, or wait while you hold it."),true);
            }
            open(l,b,room,i,SWING);return true;
        }
        if(s==AJAR){open(l,b,room,i,SWING/2);return true;}
        if(s==OPENING)return true;
        var w=wedge(room,i);var kind=kind(stack);
        if(w==FireDoorBlock.Wedge.NONE&&kind!=FireDoorBlock.Wedge.NONE){
            room.putInt("W"+i,kind.ordinal());room.putString("O"+i,p.getStringUUID());room.putBoolean("H"+i,hallItem(stack));room.putBoolean("C"+i,false);if(!p.getAbilities().instabuild)stack.shrink(1);set(l,b,i,true,kind);
            l.playSound(null,at(b,i),kind==FireDoorBlock.Wedge.WEDGE?SoundEvents.WOOD_PLACE:SoundEvents.METAL_PLACE,SoundSource.BLOCKS,1F,.8F);
            add(room,"Held",p.getUUID());return true;
        }
        if(w!=FireDoorBlock.Wedge.NONE){drop(l,b,room,i);shutWhenClear(l,b,room,i,true);return true;}
        if(stack.isEmpty()&&facing(p,b,i)&&!forced(room,i)){
            if(blocked(l,b,i))p.displayClientMessage(Component.literal("Someone is in the doorway."),true);
            else bang(l,b,room,i,true);
            return true;
        }
        p.displayClientMessage(Component.literal("The closer pulls the door out of your hand."),true);return true;
    }
    /** Starts a door swinging open; with {@code swing} 0 it is open at once. */
    static void open(ServerLevel l,BlockPos b,CompoundTag room,int i,int swing){
        unbar(l,b,room,i);room.remove("Peek"+i);room.remove("Grip"+i);
        room.putBoolean("C"+i,false);var c=at(b,i);
        if(swing<=0){room.putInt("S"+i,OPEN);room.putInt("T"+i,CLOSE);set(l,b,i,true,wedge(room,i));l.playSound(null,c,SoundEvents.IRON_DOOR_OPEN,SoundSource.BLOCKS,1.4F,.5F);return;}
        room.putInt("S"+i,OPENING);room.putInt("T"+i,swing);l.playSound(null,c,SoundEvents.IRON_DOOR_OPEN,SoundSource.BLOCKS,.8F,.45F);
    }
    /** A door bangs shut; then, with {@code chain}, the next door ahead starts closing if it is open and unheld. */
    static void bang(ServerLevel l,BlockPos b,CompoundTag room,int i,boolean chain){
        unbar(l,b,room,i);room.remove("Peek"+i);room.remove("Grip"+i);
        room.putInt("S"+i,SHUT);room.putInt("T"+i,0);room.putBoolean("C"+i,false);set(l,b,i,false,FireDoorBlock.Wedge.NONE);
        var c=at(b,i);l.playSound(null,c,SoundEvents.IRON_DOOR_CLOSE,SoundSource.BLOCKS,1.6F,.5F);l.playSound(null,c,SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,SoundSource.BLOCKS,.5F,.6F);
        int j=i+1;if(chain&&j<DOORS.length&&state(room,j)==OPEN&&wedge(room,j)==FireDoorBlock.Wedge.NONE)room.putBoolean("C"+j,true);
    }
    static FireDoorBlock.Wedge kind(ItemStack stack){
        if(stack.is(TraceRegistry.WEDGE.get()))return FireDoorBlock.Wedge.WEDGE;
        if(stack.is(OrdinaryHallRegistry.EXTINGUISHER.get()))return FireDoorBlock.Wedge.EXTINGUISHER;
        if(stack.is(OrdinaryHallRegistry.CHAIR.get()))return FireDoorBlock.Wedge.CHAIR;
        return FireDoorBlock.Wedge.NONE;
    }
    /** What held a door comes out from under it, on the near side. */
    private static void drop(ServerLevel l,BlockPos b,CompoundTag room,int i){
        var c=at(b,i);l.addFreshEntity(new ItemEntity(l,c.getX()+.5,c.getY()+.3,c.getZ()+1.2,loose(room,i,wedge(room,i))));room.putInt("W"+i,0);room.remove("O"+i);
    }
    /** What comes out of a door kicked loose: the hall's again if it was the hall's, the reader's own if it was theirs. */
    static ItemStack loose(CompoundTag room,int i,FireDoorBlock.Wedge w){return room.getBoolean("H"+i)?hallItem(item(w)):new ItemStack(item(w));}
    static Item item(FireDoorBlock.Wedge w){
        return switch(w){case EXTINGUISHER->OrdinaryHallRegistry.EXTINGUISHER.get();case CHAIR->OrdinaryHallRegistry.CHAIR.get();default->TraceRegistry.WEDGE.get();};
    }
    /** A right-click on a bay's store: one of what is there, if anything is. */
    public static boolean take(ServerLevel l,BlockPos at,ServerPlayer p){
        var s=l.getBlockState(at);if(!WedgeStoreBlock.is(s))return false;
        int left=s.getValue(WedgeStoreBlock.LEFT);if(left<=0)return true;
        var kind=s.getValue(WedgeStoreBlock.KIND);
        var stack=hallItem(kind==WedgeStoreBlock.Kind.BOX?TraceRegistry.WEDGE.get():kind==WedgeStoreBlock.Kind.CHAIR?OrdinaryHallRegistry.CHAIR.get():OrdinaryHallRegistry.EXTINGUISHER.get());
        if(kind==WedgeStoreBlock.Kind.CHAIR)p.displayClientMessage(Component.literal("A chair under the bar would hold a door open. From the far side, it would hold one shut."),true);
        if(!p.getInventory().add(stack))p.drop(stack,false);
        l.setBlock(at,s.setValue(WedgeStoreBlock.LEFT,left-1),3);l.playSound(null,at,kind==WedgeStoreBlock.Kind.BOX?SoundEvents.WOOD_HIT:SoundEvents.METAL_HIT,SoundSource.BLOCKS,.7F,1F);
        return true;
    }

    // ---- each tick ----

    public static void tick(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        // 0.4.826: the far door takes a reader from a few blocks off, before they stand at the end of the hall. Whoever was in it last tick and is not now has gone out of it by the end they were in, and what is the hall's stays there.
        var in=room.getCompound("In");
        for(var id:in.getAllKeys())if(readers.stream().noneMatch(p->p.getStringUUID().equals(id))){var p=online(l,id);if(p!=null)leaveBehind(l,b,p,in.getInt(id)<DOORS[FIRST]?DOORS.length-1:0);}
        long now=l.getGameTime();
        if(room.contains("Seen")&&now-room.getLong("Seen")>AWAY){
            // 0.4.826: the hall is put back whole or not yet: it is longer than a reader's near view, and what lies on its floor comes back after its blocks do.
            if(!SceneReset.readyForReaders(l,hall(b)))return;
            reset(l,b,room);
        }
        room.putLong("Seen",now);
        in=new CompoundTag();for(var p:readers)in.putInt(p.getStringUUID(),z(b,p));room.put("In",in);
        // FD-04: a chair is slow to carry wherever it is on a reader, so putting it away does not dodge the cost; wedges cost nothing.
        for(var p:readers)if(!p.isCreative()&&p.getInventory().countItem(OrdinaryHallRegistry.CHAIR.get())>0)
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,10,2,false,false,false));
        doors(l,b,room,readers);
        for(var p:readers)if(z(b,p)<DOORS[DOORS.length-1]&&through(room,p)&&!has(room,"Told",p.getUUID())){
            add(room,"Told",p.getUUID());
            p.displayClientMessage(Component.literal(holding(room,p.getUUID())?"Behind you, a door you held still stands open.":"Behind you the doors are banging shut, one after another.")
                .withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);
        }
        follow(l,b,room,readers);
        for(var p:readers){int rz=z(b,p);if(rz<=FAR)leaveBehind(l,b,p,DOORS.length-1);else if(rz>=1)leaveBehind(l,b,p,0);}
    }
    @Nullable private static ServerPlayer online(ServerLevel l,String id){return l.getServer().getPlayerList().getPlayer(UUID.fromString(id));}
    static int z(BlockPos b,ServerPlayer p){return p.getBlockZ()-b.getZ();}
    private static boolean by(BlockPos b,int i,List<ServerPlayer> readers){
        double plane=b.getZ()+DOORS[i]+.5;for(var p:readers)if(Math.abs(p.getZ()-plane)<=BY+.5)return true;return false;
    }
    /** Whether anything alive stands where the shut door's leaves would be: a reader, another player, a pet, anyone. */
    static boolean blocked(ServerLevel l,BlockPos b,int i){
        for(var c:FireDoorBlock.Column.values())for(var h:DoubleBlockHalf.values())
            if(Occupancy.traps(l,b.offset(c.ordinal()-1,h==DoubleBlockHalf.LOWER?0:1,DOORS[i]),FireDoorBlock.of(c,h,false,FireDoorBlock.Wedge.NONE)))return true;
        return false;
    }
    /** Bangs a door now if its doorway is clear; otherwise leaves it open, unheld and closing, to bang the moment it is. */
    static void shutWhenClear(ServerLevel l,BlockPos b,CompoundTag room,int i,boolean chain){
        if(!blocked(l,b,i)){bang(l,b,room,i,chain);return;}
        set(l,b,i,true,FireDoorBlock.Wedge.NONE);
        room.putInt("S"+i,OPEN);room.putInt("T"+i,1);room.putBoolean("C"+i,true);
    }
    public static void doors(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        for(int i=0;i<DOORS.length;i++){
            int s=state(room,i),t=timer(room,i);
            if(s==AJAR){
                boolean held=false;
                for(var p:readers)if(room.hasUUID("Peek"+i)&&p.getUUID().equals(room.getUUID("Peek"+i))&&facing(p,b,i)){held=true;break;}
                if(!held){
                    room.remove("Peek"+i);room.putInt("S"+i,SHUT);set(l,b,i,false,FireDoorBlock.Wedge.NONE);
                    l.playSound(null,at(b,i),SoundEvents.IRON_DOOR_CLOSE,SoundSource.BLOCKS,.25F,.75F);
                }
                continue;
            }
            if(s==OPENING){if(--t==SWING/2)crack(l,b,i);
                if(t<=0){room.putInt("S"+i,OPEN);room.putInt("T"+i,CLOSE);set(l,b,i,true,wedge(room,i));}else room.putInt("T"+i,t);continue;}
            if(s!=OPEN||wedge(room,i)!=FireDoorBlock.Wedge.NONE)continue;
            if(!forced(room,i)&&by(b,i,readers)){room.putInt("T"+i,CLOSE);continue;}
            // One budget per closing cycle. Handing off to a second reader never resets it.
            int grip=room.getInt("Grip"+i);
            if(forced(room,i)&&grip<BRACE){
                boolean braced=false;
                for(var p:readers)if(facing(p,b,i)){
                    if(grip==0)p.displayClientMessage(Component.literal("You catch the door."),true);
                    if(grip==BRACE-1)p.displayClientMessage(Component.literal("The bar slips out of your hand."),true);
                    room.putInt("Grip"+i,grip+1);braced=true;break;
                }
                if(braced)continue;
            }
            if(t==CLOSE)l.playSound(null,at(b,i),SoundEvents.FIRE_EXTINGUISH,SoundSource.BLOCKS,.3F,.5F);
            if(--t<=0){if(blocked(l,b,i))t=1;else{bang(l,b,room,i,true);continue;}}
            room.putInt("T"+i,t);
        }
    }

    // ---- what comes from behind ----

    /** 0.4.826: whether what comes from behind is for this reader: they have gone through the third door from the near side, and are not yet past the last. */
    public static boolean through(CompoundTag room,ServerPlayer p){return room.getCompound("Went").getBoolean(p.getStringUUID());}
    /**
     * Who has been on the near side of the third door, and of them who has since gone through it. One who comes back in by the far door
     * has done neither, and one past the last door has got away: walking back from there, they have nothing behind them until they have
     * been to the near side and come through again. One who logs out is as they were when they come back; one who goes out is forgotten.
     */
    private static void went(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        var went=room.getCompound("Went");
        for(var id:List.copyOf(went.getAllKeys()))if(readers.stream().noneMatch(p->p.getStringUUID().equals(id))&&online(l,id)!=null)went.remove(id);
        for(var p:readers){
            var id=p.getStringUUID();int rz=z(b,p);
            if(rz>DOORS[FIRST])went.putBoolean(id,went.getBoolean(id));
            else if(rz<DOORS[DOORS.length-1])went.remove(id);
            else if(rz<DOORS[FIRST]&&went.contains(id))went.putBoolean(id,true);
        }
        room.put("Went",went);
    }
    /** Where what comes would start: the way in, or, with somebody within a stretch of there, a stretch beyond them. Never on top of anybody, whoever it is for. */
    private static int start(BlockPos b,List<ServerPlayer> readers){
        int from=0;for(int rz:readers.stream().map(p->z(b,p)).sorted(Comparator.reverseOrder()).toList())if(Math.abs(rz-from)<STRETCH)from=rz-STRETCH;
        return from;
    }
    public static void follow(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> all){
        went(l,b,room,all);var readers=all.stream().filter(p->!p.isCreative()).toList();
        if(!coming(room)){
            if(gone(room))return;
            int from=start(b,readers);
            for(var p:readers)if(through(room,p)&&z(b,p)<=from-STRETCH){room.putBoolean("FOn",true);room.putInt("FZ",from);room.putInt("FT",0);room.putInt("FH",0);break;}
            return;
        }
        int t=room.getInt("FT")+1;if(t<PACE){room.putInt("FT",t);return;}room.putInt("FT",0);
        if(room.getInt("FBack")>0){back(l,b,room);return;}
        int at=behind(room),next=at-1,k=door(next);
        if(next<=DOORS[DOORS.length-1]){
            // It goes no farther. Somebody who has come through the third door since it went by has it behind them in their turn.
            for(var p:readers)if(through(room,p)&&z(b,p)>at){room.putBoolean("FOn",false);room.putInt("FZ",0);break;}
            return;
        }
        if(k>=0&&state(room,k)!=OPEN){
            if(shouldered(l,b,room,k,readers))return;
            int h=room.getInt("FH")+PACE;l.playSound(null,at(b,k),SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,SoundSource.HOSTILE,.7F,.5F);
            if(h<HOLD+(barricaded(room,k)?CHAIR_HOLD:0)){room.putInt("FH",h);return;}
            room.putInt("FH",0);open(l,b,room,k,0);
        }
        room.putInt("FH",0);room.remove("FHeld");room.remove("FHolder");room.putInt("FZ",next);l.playSound(null,b.getX()+.5,b.getY(),b.getZ()+next+.5,SoundEvents.NETHERITE_BLOCK_STEP,SoundSource.HOSTILE,1.4F,.5F);
        for(var p:readers){int rz=z(b,p);if(rz<=next&&next-rz<=1&&through(room,p))thrown(l,b,room,p);}
    }
    /**
     * 0.4.824, the held door (HouseAbilities.HELD_DOOR; docs/HOUSE_HANDS_0_4_824.md). A reader who held the trailer door against the
     * Goatman holds a shut door here the same way: crouched against its far face, empty-handed, facing it ({@link #facing}). While
     * they hold, the door's own count stands still and theirs runs; at {@link #GIVES_UP} what comes gives the door up and goes back
     * ({@link #back}), everyone in the hall is spared, and the ability is spent. Let go, and the door's count runs on from where it was.
     * One shoulder at a time: the same holder comes back to their count, another starts from nothing, and two never add up. A reader
     * who never held the trailer door changes nothing here. The first time such a reader stands beyond a door being hit, they are told.
     */
    private static boolean shouldered(ServerLevel l,BlockPos b,CompoundTag room,int k,List<ServerPlayer> readers){
        int s=state(room,k);if(s!=SHUT&&s!=AJAR)return false;
        var door=at(b,k);double face=door.getZ()+.5,end=b.getZ()+(k+1<DOORS.length?DOORS[k+1]+.5:FAR);
        UUID was=room.hasUUID("FHolder")?room.getUUID("FHolder"):null;ServerPlayer holder=null;
        for(var p:readers){
            if(p.getZ()>=face||p.getZ()<end||!HouseAbilities.ready(p,HouseAbilities.Ability.HELD_DOOR))continue;
            if(facing(p,b,k)){if(holder==null||p.getUUID().equals(was))holder=p;}
            else if(!has(room,"HoldHint",p.getUUID())){add(room,"HoldHint",p.getUUID());p.displayClientMessage(Component.literal(HOLD_HINT),true);}
        }
        if(holder==null)return false;
        int held=(holder.getUUID().equals(was)?room.getInt("FHeld"):0)+PACE;
        room.putInt("FHeld",held);room.putUUID("FHolder",holder.getUUID());add(room,"HoldHint",holder.getUUID());
        l.playSound(null,door,SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,SoundSource.HOSTILE,.35F,.45F);
        if(held==PACE)holder.displayClientMessage(Component.literal("You hold it the way you held the other door."),true);
        else if(held>=GIVES_UP/2&&held-PACE<GIVES_UP/2)holder.displayClientMessage(Component.literal("It hits again. The door stays where it is."),true);
        if(held<GIVES_UP)return true;
        room.remove("FHeld");room.remove("FHolder");
        if(!HouseAbilities.spend(holder,HouseAbilities.Ability.HELD_DOOR,door))return false;
        room.putInt("FH",0);room.putInt("FBack",BACK);
        for(var p:readers)p.displayClientMessage(Component.literal("The blows stop. Steps go back the way they came."),true);
        return true;
    }
    /** What gave a held door up goes back the way it came, a step each {@link #PACE}, fainter each time, and is gone. */
    private static void back(ServerLevel l,BlockPos b,CompoundTag room){
        int left=room.getInt("FBack")-1,z=behind(room)+1;
        if(left<=0||z>=0){room.remove("FBack");room.putBoolean("FOn",false);room.putBoolean("FGone",true);return;}
        room.putInt("FBack",left);room.putInt("FZ",z);
        l.playSound(null,b.getX()+.5,b.getY(),b.getZ()+z+.5,SoundEvents.NETHERITE_BLOCK_STEP,SoundSource.HOSTILE,.2F+.1F*left,.5F);
    }
    /** What comes has reached a reader: through the next door ahead with them, and every door behind them shut. */
    public static boolean thrown(ServerLevel l,BlockPos b,CompoundTag room,ServerPlayer p){
        int rz=z(b,p),k=-1;for(int i=0;i<DOORS.length;i++)if(DOORS[i]<rz){k=i;break;}
        if(k<0)return false;
        if(p.getHealth()>1F)p.hurt(l.damageSources().generic(),Math.min(THROW,p.getHealth()-1F));
        if(state(room,k)!=OPEN)open(l,b,room,k,0);
        p.teleportTo(l,b.getX()+Math.max(-1.5,Math.min(1.5,p.getX()-b.getX()-.5))+.5,b.getY(),b.getZ()+DOORS[k]-1.5,p.getYRot(),p.getXRot());
        p.setDeltaMovement(0,.2,-.6);p.hurtMarked=true;
        for(int j=0;j<k;j++){
            if(barricaded(room,j))continue;
            var w=wedge(room,j);
            if(w!=FireDoorBlock.Wedge.NONE)drop(l,b,room,j);
            if(state(room,j)!=SHUT||w!=FireDoorBlock.Wedge.NONE)shutWhenClear(l,b,room,j,false);
        }
        // It starts over (start), and not on top of a friend who has come in since.
        room.putBoolean("FOn",false);room.putInt("FZ",0);room.putInt("FH",0);room.putInt("FT",0);room.remove("FHeld");room.remove("FHolder");
        p.displayClientMessage(Component.literal("You are thrown through the door."),true);
        return true;
    }

    private static boolean has(CompoundTag room,String key,UUID id){for(var t:room.getList(key,8))if(t.getAsString().equals(id.toString()))return true;return false;}
    private static void add(CompoundTag room,String key,UUID id){if(has(room,key,id))return;var list=room.getList(key,8);list.add(StringTag.valueOf(id.toString()));room.put(key,list);}
}
