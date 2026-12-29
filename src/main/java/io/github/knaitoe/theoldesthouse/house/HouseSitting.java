package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.NightWardBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HouseSitting {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, TheOldestHouse.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<SeatEntity>> SEAT = TYPES.register("seat", () ->
            EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC).sized(0.05F, 0.05F)
                    .clientTrackingRange(8).updateInterval(20).build("seat"));
    /** 0.4.704: what a reader has left on the hall stand, shown to that reader alone (HallStandDisplay). */
    public static final DeferredHolder<EntityType<?>, EntityType<HallStandDisplay>> STAND_DISPLAY = TYPES.register("hall_stand_display", () ->
            EntityType.Builder.<HallStandDisplay>of(HallStandDisplay::new, MobCategory.MISC).sized(0.25F, 0.25F)
                    .clientTrackingRange(8).updateInterval(20).build("hall_stand_display"));
    private HouseSitting() {}
    public static void register(IEventBus bus) { TYPES.register(bus); }
    private static boolean wardSeat(BlockState state){return state.is(NovelRegistry.NIGHT_WARD.get())&&(state.getValue(NightWardBlock.KIND)==NightWardBlock.Kind.CHAIR||state.getValue(NightWardBlock.KIND)==NightWardBlock.Kind.STOOL);}
    private static boolean readChair(BlockState s){return s.is(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRegistry.FITTING.get())&&switch(s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.PART)){case ARMCHAIR,CHAIR,BENCH,SWING->true;default->false;};}
    /** 0.4.239: the loose chairs (the familiar kitchen's, the shut-up rooms'), sat in from the seat; their own block decides by where the hand is. */
    private static boolean looseChair(BlockState s){return io.github.knaitoe.theoldesthouse.labyrinth.TraceBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.TraceBlock.Kind.CHAIR);}
    public static boolean isSeat(BlockState state) {
        return readChair(state) || looseChair(state) || io.github.knaitoe.theoldesthouse.labyrinth.ClubBlock.seat(state) || io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.pumped(state) || io.github.knaitoe.theoldesthouse.labyrinth.UncannyFurnitureBlock.isSeat(state)
                || io.github.knaitoe.theoldesthouse.labyrinth.WinchesterFittingBlock.seat(state)
                || io.github.knaitoe.theoldesthouse.labyrinth.PellThing.seat(state)
                || io.github.knaitoe.theoldesthouse.labyrinth.LodgingThing.seat(state)
                || io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.seat(state)
                || io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.seat(state)
                // 0.4.827: the plaid couch in the Dead Air basement.
                || io.github.knaitoe.theoldesthouse.labyrinth.DeadAirBlock.seat(state)
                // 0.4.828: Camp Wanaki's benches and sawn logs.
                || io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.seat(state)
                // 0.4.842: the benches at the long tables in the quiet boat shelter.
                || io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock.seat(state)
                // 0.4.830: the folding chairs before the set in the film shop's back room.
                || io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock.seat(state)
                // 0.4.792: the night coach's seats in Until Evening.
                || io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.is(state,io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.Kind.SEAT)
                || io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.is(state,io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.Kind.CHAIR)
                || state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.INTERIOR.get())&&state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.VignetteInteriorBlock.KIND).seat()
                || wardSeat(state)
                || state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.ROADHOUSE.get())&&state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.RoadhouseBlock.KIND).seat()
                || state.is(io.github.knaitoe.theoldesthouse.labyrinth.NightclubRegistry.BLOCK.get())&&state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.NightclubBlock.KIND)==io.github.knaitoe.theoldesthouse.labyrinth.NightclubBlock.Kind.BENCH
                || state.getBlock() instanceof StairBlock && state.getValue(StairBlock.HALF) == Half.BOTTOM
                || state.getBlock() instanceof CarpetBlock
                || state.getBlock() instanceof HouseholdFurnitureBlock && state.getValue(HouseholdFurnitureBlock.KIND).seat
                // 0.4.824: the halls' own shoe bench and porter's chair.
                || io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.seat(state)
                || state.is(io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeakRegistry.PROP.get())&&state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeakProps.KIND)==io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeakProps.Kind.CAR_SEAT;
    }
    public static boolean sit(ServerPlayer player, BlockPos pos) {
        BlockState state = player.level().getBlockState(pos);
        if (!isSeat(state) || player.isPassenger() || player.isSpectator()
                || player.distanceToSqr(pos.getCenter()) > 16
                || io.github.knaitoe.theoldesthouse.labyrinth.HarriganVignette.occupiesChair(player.serverLevel(), pos)
                || !player.level().getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty()
                || io.github.knaitoe.theoldesthouse.labyrinth.HouseReadShelter.dancing(player)) return false;
        // 0.4.824: a hall's own bench or chair is sat on only on the House's own ground, never in a copy of it in a story's strip.
        if(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.seat(state)&&!io.github.knaitoe.theoldesthouse.labyrinth.HouseHands.works(player,pos))return false;
        // 0.4.851: where the floor is lava, sitting down is no way over a gap.
        if(io.github.knaitoe.theoldesthouse.labyrinth.FeetUp.outOfReach(player,pos))return false;
        if(state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.ROADHOUSE.get())&&!player.level().getEntitiesOfClass(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.class,new AABB(pos),a->a.isAlive()&&a.blockPosition().equals(pos)).isEmpty())return false;
        SeatEntity seat = SEAT.get().create(player.serverLevel());
        if (seat == null) return false;
        seat.support(pos);
        double height=io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.is(state,io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.Kind.CHAIR)? .5 : state.is(io.github.knaitoe.theoldesthouse.labyrinth.NightclubRegistry.BLOCK.get()) ? .5 : state.getBlock() instanceof CarpetBlock ? .07 : state.getBlock() instanceof HouseholdFurnitureBlock
                ? state.getValue(HouseholdFurnitureBlock.KIND).seatHeight/16.0 : state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.ROADHOUSE.get())?state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.RoadhouseBlock.KIND).seatHeight/16.0:.45;
        if(wardSeat(state))height=.5;
        if(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.seat(state))height=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.KIND).seatHeight/16.0;
        if(looseChair(state))height=io.github.knaitoe.theoldesthouse.labyrinth.TraceBlock.SEAT;
        // 0.4.810: the club's folding chairs in A Good Night Out. 0.4.826: not one that somebody has, whether they are in it or up dancing.
        if(io.github.knaitoe.theoldesthouse.labyrinth.ClubBlock.seat(state)){
            if(io.github.knaitoe.theoldesthouse.labyrinth.GoodNightOut.taken(player,pos))return false;
            height=7/16.0;
        }
        // 0.4.223: the Winchester's chairs and settee; nobody sits where one of the house's people already is.
        if(io.github.knaitoe.theoldesthouse.labyrinth.WinchesterFittingBlock.seat(state)){
            if(!player.level().getEntitiesOfClass(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.class,new AABB(pos),a->a.isAlive()).isEmpty())return false;
            height=io.github.knaitoe.theoldesthouse.labyrinth.WinchesterFittingBlock.seatHeight(state);
        }
        // 0.4.526: the Pell house's kitchen chairs; nobody sits where one of the house's people already is.
        if(io.github.knaitoe.theoldesthouse.labyrinth.PellThing.seat(state)){
            // 0.4.545: Tilly standing in for a reader is wherever that reader is, and keeps nobody out of a chair.
            if(!player.level().getEntitiesOfClass(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.class,new AABB(pos),a->a.isAlive()&&!a.pellStandIn()).isEmpty())return false;
            height=io.github.knaitoe.theoldesthouse.labyrinth.PellThing.seatHeight(state)/16.;
        }
        // 0.4.550: the lodging house's chairs, armchairs and settee; nobody sits where one of the house's people already is.
        if(io.github.knaitoe.theoldesthouse.labyrinth.LodgingThing.seat(state)){
            if(!player.level().getEntitiesOfClass(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.class,new AABB(pos),a->a.isAlive()).isEmpty())return false;
            height=io.github.knaitoe.theoldesthouse.labyrinth.LodgingThing.seatHeight(state)/16.;
        }
        // 0.4.621: Rowan's chairs, the armchair and the roof bench; nobody sits where somebody of the shop's already is.
        if(io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.seat(state)){
            if(!player.level().getEntitiesOfClass(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.class,new AABB(pos),a->a.isAlive()).isEmpty())return false;
            height=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.KIND).seatHeight()/16.;
        }
        if(state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.INTERIOR.get())&&state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.VignetteInteriorBlock.KIND).seat())height=9/16.;
        // 0.4.792: a seat on the night coach, the cushion seven pixels up; never one a passenger sits in, nor (0.4.826) the one Rudd's sack is on.
        boolean coach=io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.is(state,io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.Kind.SEAT);
        if(coach){
            if(io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.stage(state)>0||!player.level().getEntitiesOfClass(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.class,new AABB(pos),a->a.isAlive()&&a.blockPosition().equals(pos)).isEmpty())return false;
            height=7/16.;
        }
        // 0.4.644: the carriage's seats in the King's country.
        if(io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.seat(state))height=io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.SEAT_HEIGHT;
        if(io.github.knaitoe.theoldesthouse.labyrinth.UncannyFurnitureBlock.isSeat(state))height=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.UncannyFurnitureBlock.KIND).seatHeight()/16.;
        if(io.github.knaitoe.theoldesthouse.labyrinth.DeadAirBlock.seat(state)||io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.seat(state))height=9/16.;
        if(io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.is(state,io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.Kind.CHAIR))height=io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.CHAIR_SEAT;
        if(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock.seat(state))height=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock.SEAT;
        if(io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock.seat(state))height=io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock.SEAT;
        seat.moveTo(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5);
        // 0.4.172: the porch swing seats the reader in the middle of its plank and swings them.
        boolean swing=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.is(state);
        if(swing){var pair=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.pair(player.level(),pos);
            // A moving seat is away from its block for most of its arc, so the seat is looked for along the whole of it. 0.4.465:
            // only this swing's own seat keeps a reader off it; somebody on the next swing along a frame does not.
            if(!player.level().getEntitiesOfClass(SeatEntity.class,new AABB(pair.getFirst()).minmax(new AABB(pair.getLast())).inflate(4,3,4),other->pair.contains(other.support())).isEmpty())return false;var rest=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.seat(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.pivot(pair),io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.forward(state),0);seat.moveTo(rest.x,rest.y,rest.z);seat.swing(player.level().getGameTime());if(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.pumped(state))seat.pump();}
        if (!player.serverLevel().addFreshEntity(seat) || !player.startRiding(seat)) { seat.discard(); return false; }
        if(swing){io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.hide(player,pos);float yaw=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.forward(state).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);return true;}
        if (state.getBlock() instanceof StairBlock) {
            float yaw = state.getValue(StairBlock.FACING).getOpposite().toYRot();
            player.setYRot(yaw); player.setYHeadRot(yaw);
        }
        if (state.getBlock() instanceof HouseholdFurnitureBlock) {
            float yaw=state.getValue(HouseholdFurnitureBlock.FACING).toYRot(); player.setYRot(yaw); player.setYHeadRot(yaw);
        }
        if(wardSeat(state)){float yaw=state.getValue(NightWardBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(looseChair(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.TraceBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.ClubBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.ClubBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.WinchesterFittingBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.WinchesterFittingBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(state.is(io.github.knaitoe.theoldesthouse.labyrinth.NightclubRegistry.BLOCK.get())){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.NightclubBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.is(state,io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.Kind.CHAIR)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.NurseryBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.ROADHOUSE.get())){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.RoadhouseBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.UncannyFurnitureBlock.isSeat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.UncannyFurnitureBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(state.is(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry.INTERIOR.get())&&state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.VignetteInteriorBlock.KIND).seat()){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.VignetteInteriorBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.DeadAirBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.DeadAirBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(readChair(state)){float yaw=state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.PellThing.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.PellThing.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);io.github.knaitoe.theoldesthouse.labyrinth.Longer.sat(player,state);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(coach){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.LodgingThing.seat(state)){float yaw=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.LodgingThing.FACING).toYRot();player.setYRot(yaw);player.setYHeadRot(yaw);}
        if(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSites.inside(player)==null)HouseExperience.sat(player,pos,state);
        return true;
    }
    private static boolean whateverIsHeld(net.minecraft.world.level.block.Block block) {
        return block instanceof io.github.knaitoe.theoldesthouse.labyrinth.CupboardDoorBlock || block instanceof io.github.knaitoe.theoldesthouse.labyrinth.DeliveryCageBlock
                || block instanceof io.github.knaitoe.theoldesthouse.labyrinth.FireDoorBlock;
    }
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        // 0.4.824: a crouched hand eases a linen cupboard's door whatever the reader holds. For a crouched player holding anything
        // the game skips a block's own use, on the client and the server alike, so the door asks for the hand on both sides.
        // 0.4.826: so do a delivery cage and a fire door. With a light or a shield in the other hand a reader could not pull the one, nor open
        // the other a crack or close it by hand, and nothing told them why.
        if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity().isSecondaryUseActive()
                && whateverIsHeld(event.getLevel().getBlockState(event.getPos()).getBlock()))
            event.setUseBlock(net.neoforged.neoforge.common.util.TriState.TRUE);
        // 0.4.831: whoever has put a tape into the film shop's set has its case in the hand. It is good for nothing at a chair, and they sit down with it.
        boolean withItsCase = io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilms.film(event.getItemStack()) != null
                && io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock.seat(event.getLevel().getBlockState(event.getPos()));
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().isEmpty() && !withItsCase || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (io.github.knaitoe.theoldesthouse.labyrinth.ServiceCut.handle(player,event.getHitVec())
                || io.github.knaitoe.theoldesthouse.labyrinth.DomesticSearch.handle(player,event.getHitVec())
                || io.github.knaitoe.theoldesthouse.labyrinth.HouseDrawers.handle(player,event.getHitVec())
                || io.github.knaitoe.theoldesthouse.labyrinth.DomesticChairs.handle(player,event.getHitVec())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (player.isShiftKeyDown()) return;
        if (looseChair(event.getLevel().getBlockState(event.getPos()))) return;
        // 0.4.824: a hand on the porter's chair's hood sits in the chair under it.
        var at = io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.foot(event.getLevel().getBlockState(event.getPos()), event.getPos());
        if (sit(player, at)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
