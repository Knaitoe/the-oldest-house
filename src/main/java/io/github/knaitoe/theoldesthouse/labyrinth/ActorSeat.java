package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;

/**
 * The household, roadhouse, lawn-chair or other seat an actor has been placed in, if any: how high it holds the hips, and which way
 * it faces ({@code null} where the seat turns with the person). Until 0.4.560 only the client knew (it draws a person in a chair
 * seated, client.LiteraryRenderers); now the server does too, so that a seated person who talks to a reader turns their head to them
 * and leaves their body in the chair ({@link LiteraryActor}).
 */
public record ActorSeat(int seatHeight,@Nullable Direction facing){
    /** Whether this block is somebody's seat, whoever they are. 0.4.841: nobody steps up on one on their way somewhere else ({@link SceneFootpaths}). */
    public static boolean is(net.minecraft.world.level.block.state.BlockState s){
        if(s.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get()))return s.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND).seat;
        if(s.is(LiteraryRegistry.ROADHOUSE.get()))return s.getValue(RoadhouseBlock.KIND).seat();
        if(s.is(HouseReadRegistry.FITTING.get()))return s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.ARMCHAIR;
        return LowryBlock.is(s,LowryBlock.Kind.CHAIR_ROW)||LowryBlock.is(s,LowryBlock.Kind.SEAT)||LowryBlock.is(s,LowryBlock.Kind.SEAT_DRIVER)||ClubBlock.is(s,ClubBlock.Kind.CHAIR)
            ||HeDidItBlock.is(s,HeDidItBlock.Kind.CHAIR)||MoviePropBlock.is(s,MoviePropBlock.Kind.LAWN_CHAIR)||PittBlock.is(s,PittBlock.Kind.BRAD)||PeopleLightsBlock.is(s,PeopleLightsBlock.Kind.CHAIR)
            ||VacantBlock.is(s,VacantBlock.Kind.CHAIR)||TraceBlock.is(s,TraceBlock.Kind.CHAIR)||PellThing.is(s,PellThing.Kind.STOOL)||PellThing.seat(s)||LodgingBlock.is(s,LodgingBlock.Kind.BENCH)
            ||LodgingThing.seat(s)||LongerBlock.seat(s)||KingBlock.is(s,KingBlock.Kind.FEAST_CHAIR)||FallowBlock.is(s,FallowBlock.Kind.STOOL)||WaxBlock.is(s,WaxBlock.Kind.CHAIR)
            ||ColdBlock.is(s,ColdBlock.Kind.CHAIR)||LastSeenBlock.is(s,LastSeenBlock.Kind.CHAIR)||UsherBlock.is(s,UsherBlock.Kind.CHAIR)
            // The boat shelter's benches, and all else that stands on its deck: a chest or a crate low enough to be stepped on is no way either.
            ||HouseReadDeckBlock.standing(s);
    }
    public static @Nullable ActorSeat of(LiteraryActor a){
        var state=a.level().getBlockState(a.blockPosition());
        // 0.4.771, Until Evening: Lowry Transfer's bolted chair rows, six pixels up, and the night coach's seats, seven.
        // 0.4.789: not one of them laid on the floor, carried or carrying over a row, or kneeling or standing to a task there.
        if(LowryBlock.is(state,LowryBlock.Kind.CHAIR_ROW))return LowryPeople.is(a)&&(LowryPeople.offSeat(a.gesture())||a.gesture()==LowryPeople.STAND)?null:new ActorSeat(6,state.getValue(LowryBlock.FACING));
        // 0.4.810, A Good Night Out: the club's folding chairs, seven pixels up, for whoever is sitting in one; standing up, they are out of it.
        if(ClubBlock.is(state,ClubBlock.Kind.CHAIR)&&ClubBlock.stage(state)<2)return GoodNightPeople.is(a)&&a.gesture()!=GoodNightPeople.SIT?null:new ActorSeat(7,state.getValue(ClubBlock.FACING));
        // 0.4.819, He Did It: the kitchen chairs, eight pixels up, for Bea or him sitting in one.
        if(HeDidItBlock.is(state,HeDidItBlock.Kind.CHAIR))return HeDidIt.is(a)&&a.gesture()==HeDidIt.SIT?new ActorSeat(8,state.getValue(HeDidItBlock.FACING)):null;
        if(LowryBlock.is(state,LowryBlock.Kind.SEAT)||LowryBlock.is(state,LowryBlock.Kind.SEAT_DRIVER))return new ActorSeat(7,state.getValue(LowryBlock.FACING));
        if(state.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get())){var kind=state.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND);return kind.seat?new ActorSeat(kind.seatHeight,state.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.FACING)):null;}
        if(state.is(LiteraryRegistry.ROADHOUSE.get())){var kind=state.getValue(RoadhouseBlock.KIND);return kind.seat()?new ActorSeat(kind.seatHeight,state.getValue(RoadhouseBlock.FACING)):null;}
        // 0.4.764: the porch: the parent in the front-room armchair, or sat on the top step (0.4.769: the chair first, so that the
        // parent sat in it with their hands on their knees is in the chair and not on the floor under it).
        if(state.is(HouseReadRegistry.FITTING.get())&&state.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.ARMCHAIR)return new ActorSeat(8,state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING));
        if(a.role()==LiteraryActor.SILHOUETTE&&HouseReadPorch.cast(a.phase())&&a.gesture()==HouseReadPorch.SIT)return new ActorSeat(0,null);
        if(MoviePropBlock.is(state,MoviePropBlock.Kind.LAWN_CHAIR))return new ActorSeat(5,state.getValue(MoviePropBlock.FACING));
        // Brad's kit box in the God of the Pitt (0.4.220), eight pixels high.
        if(PittBlock.is(state,PittBlock.Kind.BRAD))return new ActorSeat(8,state.getValue(PittBlock.FACING));
        // Kelly in her chair, or on the floor by the sofa; anyone in an empty wheelchair (0.4.253).
        if(a.role()==LiteraryActor.STRANGER&&PeopleLights.inChair(a.phase()))return new ActorSeat(8,null);
        if(a.role()==LiteraryActor.STRANGER&&PeopleLights.onFloor(a.phase()))return new ActorSeat(1,null);
        if(PeopleLightsBlock.is(state,PeopleLightsBlock.Kind.CHAIR))return new ActorSeat(8,state.getValue(PeopleLightsBlock.FACING));
        // The last chair in Vacant Possession (0.4.228), its seat eight pixels up.
        if(VacantBlock.is(state,VacantBlock.Kind.CHAIR))return new ActorSeat(8,state.getValue(VacantBlock.FACING));
        // The familiar kitchen's chairs (0.4.331), where its visitors sit: the seat ten pixels up.
        if(TraceBlock.is(state,TraceBlock.Kind.CHAIR))return new ActorSeat(10,state.getValue(TraceBlock.FACING));
        // 0.4.527: the Pell house's people on the edge of Nessa's bed at bedtime, turned however they sit.
        if(a.role()==LiteraryActor.STRANGER&&PellPeople.cast(a.phase())&&a.gesture()!=PellPeople.ASLEEP&&PellThing.is(state,PellThing.Kind.BED))return new ActorSeat(9,null);
        // The Pell house's kitchen chairs (0.4.526), where Tilly and Callum sit at dinner; from 0.4.527 June's recliner too.
        // 0.4.540: June on the step stool beside the freezer, its seat nine up.
        if(a.role()==LiteraryActor.STRANGER&&PellPeople.cast(a.phase())&&PellThing.is(state,PellThing.Kind.STOOL))return new ActorSeat(9,state.getValue(PellThing.FACING));
        if(PellThing.seat(state))return new ActorSeat(PellThing.seatHeight(state),state.getValue(PellThing.FACING));
        // 0.4.602: the lodging house's hall bench, its seat eight up, where Dan sits; and a failed body sat on the cellar's floor, tied
        // to the dead post.
        if(LodgingBlock.is(state,LodgingBlock.Kind.BENCH))return new ActorSeat(8,state.getValue(LodgingBlock.FACING));
        if(LodgingPeople.onFloor(a))return new ActorSeat(1,null);
        // 0.4.550: the lodging house's chairs, armchairs and settee.
        if(LodgingThing.seat(state))return new ActorSeat(LodgingThing.seatHeight(state),state.getValue(LodgingThing.FACING));
        // 0.4.622: Rowan's mended chair at the bench, and the flat's seats.
        if(LongerBlock.seat(state))return new ActorSeat(state.getValue(LongerBlock.KIND).seatHeight(),state.getValue(LongerBlock.FACING));
        // 0.4.645: the Caterpillar on the mushroom's cap, sat on its top (where it stands, so the seat is at its feet).
        if(a.role()==LiteraryActor.STRANGER&&a.phase()==KingCaterpillar.PHASE&&KingBlock.is(state,KingBlock.Kind.CAP))return new ActorSeat(0,null);
        // 0.4.648: a guest at the King's feast, in a high-backed chair nine pixels up, turned across the table (the guest's own body yaw).
        if(KingBlock.is(state,KingBlock.Kind.FEAST_CHAIR))return new ActorSeat(9,null);
        // 0.4.681: the people below in Fallow's buried days, sat on the cellar's floor, by day and dozing at night.
        if(a.role()==LiteraryActor.STRANGER&&Fallow.cast(a.phase())&&(a.gesture()==Fallow.SIT||a.gesture()==Fallow.DOZE))return new ActorSeat(1,null);
        // 0.4.672: Harlan's stool behind the register in Fallow, eleven pixels up, turned however he sits.
        if(FallowBlock.is(state,FallowBlock.Kind.STOOL))return new ActorSeat(11,null);
        // 0.4.702: The list's people in Amber's desk chair, on the bus bench, the home bench and the stands' planks.
        // 0.4.708: only while they sit still; running over the stands' planks, or crouched on the ground, they are not sat down.
        if(a.role()==LiteraryActor.STRANGER&&TheListPeople.cast(a.phase())&&a.gesture()==TheListHunt.STILL&&TheListBlock.is(state)){
            var kind=state.getValue(TheListBlock.KIND);int stage=state.getValue(TheListBlock.STAGE);var f=state.getValue(TheListBlock.FACING);
            if(kind==TheListBlock.Kind.TABLE&&stage==1)return new ActorSeat(10,f);
            if(kind==TheListBlock.Kind.FEED&&(stage==5||stage==6)||kind==TheListBlock.Kind.STANDS&&(stage==0||stage==4))return new ActorSeat(8,f);
        }
        // 0.4.749: the guard's chair in the waxworks and the chairs at its kitchen tableau, their seats ten up.
        if(WaxBlock.is(state,WaxBlock.Kind.CHAIR))return new ActorSeat(10,state.getValue(WaxBlock.FACING));
        // 0.4.754: the cold room's kitchen chairs, the mother's and the one carried up to the bed, their seats ten up.
        if(ColdBlock.is(state,ColdBlock.Kind.CHAIR))return new ActorSeat(10,state.getValue(ColdBlock.FACING));
        // 0.4.667: the office chairs in Last Seen, their seats ten pixels up.
        if(LastSeenBlock.is(state,LastSeenBlock.Kind.CHAIR))return new ActorSeat(10,state.getValue(LastSeenBlock.FACING));
        // Roderick's chair (0.4.182), its seat nine pixels up.
        if(UsherBlock.is(state,UsherBlock.Kind.CHAIR))return new ActorSeat(9,state.getValue(UsherBlock.FACING));
        // 0.4.444: Earl, years later, on a flattened box in the alley beside the Tipple.
        if(a.role()==LiteraryActor.STRANGER&&a.phase()==BorrascaPeople.EARL&&state.getBlock() instanceof net.minecraft.world.level.block.CarpetBlock)return new ActorSeat(1,null);
        return null;
    }
}
