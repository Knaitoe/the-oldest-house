package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseKeeping;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): what a reader keeps from Lowry Transfer besides the stub and the
 * receipt, and where it goes in the manor. One of the quarters lent at the terminal is theirs at the bus out. The mailbox on the porch
 * takes Walt's letter, the flag up, until the House's next day, and then the box is empty. A manor built before 0.4.778 has it fitted
 * once, into an empty cell only. 0.4.794 (owner: "remove this pay phone from the house"): the pay phone that stood on the hall's wall
 * for the quarter is gone; a manor that has it has it taken out, once. The quarter is kept, and spent nowhere.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryKeepsakes {
    private LowryKeepsakes(){}
    /** Relative to the house origin: where the pay phone stood on the hall's east wall (0.4.778 to 0.4.793), and the mailbox at the
     * porch's front corner, by the post, facing the street. */
    public static final BlockPos PHONE=new BlockPos(HouseLayout.HALL_MAX_X,2,11),MAILBOX=new BlockPos(HouseLayout.HALL_MAX_X,1,0);
    public static final Direction MAILBOX_FACING=Direction.NORTH;
    /** Own: a quarter kept this stay. LabyrinthData states: the post, per reader; the fittings, and the pay phone taken out, per level. */
    static final String QUARTER="Quarter",POST="lowry_post",POSTED="Posted";
    public static final String FITTED="lowry_fittings_0778",UNFITTED="lowry_fittings_0794";
    static final String POSTED_NOW="You put the letter in the box and put the flag up.",IN_THE_BOX="The letter is in the box, and the flag is up.",
        TAKEN="The box is empty, and the flag is down.",EMPTY="An empty mailbox.";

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
        if(kind!=HouseholdFurnitureBlock.Kind.MAILBOX)return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        mailbox(p,e.getPos());
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(e.getServer().getTickCount()%200==37)fitHouse(e.getServer());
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
    /** Once a level: when the manor there is loaded and its hall stand stands where the builder put it, the mailbox goes into its cell
     * if that is empty; whatever is there, the level is fitted and never looked at again. 0.4.794: and, once, a pay phone on the hall's
     * wall where the manor had it is taken out. */
    public static void fit(ServerLevel l,BlockPos origin){
        var d=LabyrinthData.get(l.getServer());String key=l.dimension().location().toString();
        var done=d.stateEntry(FITTED,key);var unfit=d.stateEntry(UNFITTED,key);
        if(done.getBoolean("Fitted")&&unfit.getBoolean("Fitted"))return;
        var stand=origin.offset(HouseKeeping.STAND);var phone=origin.offset(PHONE);var box=origin.offset(MAILBOX);
        if(!Chunks.here(l,stand)||!Chunks.here(l,phone)||!Chunks.here(l,box))return;
        var s=l.getBlockState(stand);
        if(!s.is(HouseBlocks.HOUSEHOLD_FURNITURE.get())||s.getValue(HouseholdFurnitureBlock.KIND)!=HouseholdFurnitureBlock.Kind.HALL_STAND)return;
        if(!done.getBoolean("Fitted")){
            if(NavigationAids.isClear(l.getBlockState(box)))l.setBlock(box,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.MAILBOX,MAILBOX_FACING),3);
            done.putBoolean("Fitted",true);d.setStateEntry(FITTED,key,done);
        }
        if(!unfit.getBoolean("Fitted")){
            var at=l.getBlockState(phone);
            if(at.is(HouseBlocks.HOUSEHOLD_FURNITURE.get())&&at.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.PAY_PHONE)
                l.setBlock(phone,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
            unfit.putBoolean("Fitted",true);d.setStateEntry(UNFITTED,key,unfit);
        }
    }
}
