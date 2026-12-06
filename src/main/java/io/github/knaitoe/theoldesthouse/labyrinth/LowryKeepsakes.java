package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseKeeping;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): what a reader keeps from Lowry Transfer besides the stub and the
 * receipt, and where it goes in the manor. One of the quarters lent at the terminal is theirs at the bus out. The pay phone on the
 * hall's wall takes it and rings four times, and nobody picks up. The mailbox on the porch takes Walt's letter, the flag up, until the
 * House's next day, and then the box is empty. A manor built before 0.4.778 has both fitted once, into empty cells only.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryKeepsakes {
    private LowryKeepsakes(){}
    /** Relative to the house origin: the pay phone on the hall's east wall, facing into the hall; the mailbox at the porch's front
     * corner, by the post, facing the street. */
    public static final BlockPos PHONE=new BlockPos(HouseLayout.HALL_MAX_X,2,11),MAILBOX=new BlockPos(HouseLayout.HALL_MAX_X,1,0);
    public static final Direction PHONE_FACING=Direction.WEST,MAILBOX_FACING=Direction.NORTH;
    static final int RINGS=4,RING_EVERY=60,FIRST=20,AFTER=40;
    /** Own: a quarter kept this stay. LabyrinthData states: the post, per reader; the fittings, per level. */
    static final String QUARTER="Quarter",POST="lowry_post",POSTED="Posted";
    public static final String FITTED="lowry_fittings_0778";
    static final String NO_QUARTER="A pay phone. It takes quarters.",NOBODY="Nobody picks up.",
        POSTED_NOW="You put the letter in the box and put the flag up.",IN_THE_BOX="The letter is in the box, and the flag is up.",
        TAKEN="The box is empty, and the flag is down.",EMPTY="An empty mailbox.";

    /** A call: who, at which phone, when the coin went in, how many rings so far. */
    private static final class Call{final ServerPlayer p;final BlockPos at;final long start;int rings;Call(ServerPlayer p,BlockPos at,long start){this.p=p;this.at=at;this.start=start;}}
    private static final Map<UUID,Call> CALLS=new HashMap<>();
    private static final Map<UUID,Integer> RANG=new HashMap<>();

    // ------------------------------------------------------------------------------------------------ the quarter
    /** At the bus out, once a stay: one of the quarters lent in this run becomes the reader's own. The slot that held them holds it;
     * the others there would go back with the run as the reader leaves. */
    public static void keepQuarter(ServerPlayer p,long run,CompoundTag own){
        if(own.getBoolean(QUARTER))return;
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);
            if(s.is(LowryRegistry.QUARTER.get())&&LowryThings.lentIn(s)==run){inv.setItem(i,LowryThings.quarters(1));inv.setChanged();own.putBoolean(QUARTER,true);return;}}
    }

    // ------------------------------------------------------------------------------------------------ the hands
    @SubscribeEvent public static void use(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator())return;
        var s=e.getLevel().getBlockState(e.getPos());if(!s.is(HouseBlocks.HOUSEHOLD_FURNITURE.get()))return;
        var kind=s.getValue(HouseholdFurnitureBlock.KIND);
        if(kind!=HouseholdFurnitureBlock.Kind.PAY_PHONE&&kind!=HouseholdFurnitureBlock.Kind.MAILBOX)return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        if(kind==HouseholdFurnitureBlock.Kind.PAY_PHONE)phone(p,e.getPos());else mailbox(p,e.getPos());
    }
    /** A hand on a pay phone: a quarter of the reader's own in the main hand goes in, and the phone rings at the other end four times;
     * while it rings a hand does nothing. True: the hand is taken. */
    public static boolean phone(ServerPlayer p,BlockPos at){
        if(CALLS.containsKey(p.getUUID()))return true;
        var held=p.getMainHandItem();
        if(!held.is(LowryRegistry.QUARTER.get())||LowryThings.lent(held)){tell(p,NO_QUARTER);return true;}
        held.shrink(1);
        p.serverLevel().playSound(null,at,LowryRegistry.COIN.get(),SoundSource.BLOCKS,.8F,1F);
        CALLS.put(p.getUUID(),new Call(p,at.immutable(),p.serverLevel().getGameTime()));RANG.put(p.getUUID(),0);
        return true;
    }
    /** For tests: how many times the reader's last call rang. */
    public static int rang(ServerPlayer p){return RANG.getOrDefault(p.getUUID(),0);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(e.getServer().getTickCount()%200==37)fitHouse(e.getServer());
        if(CALLS.isEmpty())return;
        for(var it=CALLS.values().iterator();it.hasNext();){
            var c=it.next();var p=c.p;
            if(p.isRemoved()||p.hasDisconnected()){it.remove();continue;}
            long t=p.serverLevel().getGameTime()-c.start;
            if(c.rings<RINGS&&t>=FIRST+(long)c.rings*RING_EVERY){c.rings++;RANG.put(p.getUUID(),c.rings);ring(p,c.at);}
            if(c.rings>=RINGS&&t>=FIRST+(long)(RINGS-1)*RING_EVERY+AFTER){tell(p,NOBODY);it.remove();}
        }
    }
    /** The ringing as the caller hears it, at the phone, to them alone. */
    private static void ring(ServerPlayer p,BlockPos at){
        p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(PhoneSounds.RINGBACK.get()),SoundSource.BLOCKS,
            at.getX()+.5,at.getY()+.5,at.getZ()+.5,1F,1F,p.getRandom().nextLong()));
    }
    /** A hand on a mailbox: Walt's letter in the main hand goes in, and stays, the flag up, until the House's next day. Each reader's
     * post is their own. True: the hand is taken. */
    public static boolean mailbox(ServerPlayer p,BlockPos at){
        var d=LabyrinthData.get(p.server);String id=p.getUUID().toString();var mine=d.stateEntry(POST,id);long today=HouseCalendar.today(p.server);
        if(mine.contains(POSTED)&&mine.getLong(POSTED)>=today){tell(p,IN_THE_BOX);return true;}
        var held=p.getMainHandItem();
        if(held.is(LowryRegistry.LETTER.get())&&!LowryThings.lent(held)){
            held.shrink(1);mine.putLong(POSTED,today);d.setStateEntry(POST,id,mine);tell(p,POSTED_NOW);return true;
        }
        tell(p,mine.contains(POSTED)?TAKEN:EMPTY);return true;
    }
    private static void tell(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),true);}

    // ------------------------------------------------------------------------------------------------ fitting an old manor
    /** The manor's two copies, each fitted once. */
    private static void fitHouse(net.minecraft.server.MinecraftServer server){
        var origin=HouseSavedData.get(server).houseOrigin();if(origin==null)return;
        fit(server.overworld(),origin);var inside=server.getLevel(HouseDimensions.INTERIOR);if(inside!=null)fit(inside,origin);
    }
    /** Once a level: when the manor there is loaded and its hall stand stands where the builder put it, the pay phone and the mailbox
     * go into their cells if those are empty; whatever is there, the level is fitted and never looked at again. */
    public static void fit(ServerLevel l,BlockPos origin){
        var d=LabyrinthData.get(l.getServer());String key=l.dimension().location().toString();var done=d.stateEntry(FITTED,key);
        if(done.getBoolean("Fitted"))return;
        var stand=origin.offset(HouseKeeping.STAND);var phone=origin.offset(PHONE);var box=origin.offset(MAILBOX);
        if(!l.isLoaded(stand)||!l.isLoaded(phone)||!l.isLoaded(box))return;
        var s=l.getBlockState(stand);
        if(!s.is(HouseBlocks.HOUSEHOLD_FURNITURE.get())||s.getValue(HouseholdFurnitureBlock.KIND)!=HouseholdFurnitureBlock.Kind.HALL_STAND)return;
        for(var piece:List.of(java.util.Map.entry(phone,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.PAY_PHONE,PHONE_FACING)),
                java.util.Map.entry(box,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.MAILBOX,MAILBOX_FACING))))
            if(l.getBlockState(piece.getKey()).isAir())l.setBlock(piece.getKey(),piece.getValue(),3);
        done.putBoolean("Fitted",true);d.setStateEntry(FITTED,key,done);
    }
}
