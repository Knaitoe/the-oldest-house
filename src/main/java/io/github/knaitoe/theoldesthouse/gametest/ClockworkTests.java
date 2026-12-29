package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.HashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.362, the Clockwork Attic (docs/CLOCKWORK_ATTIC_0_4_362.md), worked by a real reader's hands. The early attic: the pendulum set
 * swinging drives the train a tooth every half second until the pinned gear stops it; a pin pushed into a gear already turning stops it
 * at once; drawn, the train goes on; left running with nobody there it keeps going; at the end the lever seats and the ladder comes down
 * to the loft. The deep attics: B run first drops the weight into C's gears and C stops there; wound back, B hauls it up again; A run
 * first sets the catch, so B's weight holds, and C runs to its end.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class ClockworkTests {
    private ClockworkTests(){}
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="clockwork_attic") public static void done(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="clockwork_attics") public static void deepDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    private static boolean press(ServerLevel l,ServerPlayer p,BlockPos at){return l.getBlockState(at).useWithoutItem(l,p,new BlockHitResult(at.getCenter(),Direction.UP,at,false)).consumesAction();}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos b,double x,double y,double z){p.teleportTo(l,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);}
    private static int stage(ServerLevel l,BlockPos b,BlockPos rel){return ClockworkBlock.stage(l.getBlockState(b.offset(rel)));}
    private static boolean ladder(ServerLevel l,BlockPos b,BlockPos col){for(int y=0;y<=4;y++)if(!l.getBlockState(b.offset(col.getX(),y,col.getZ())).is(Blocks.LADDER))return false;return true;}
    private static int progress(LiteraryTests.Fixture f,LabyrinthPlace place,Clockwork.Train t){return Clockwork.progress(f.in.getServer(),place,t);}

    @GameTest(template="empty",batch="clockwork_attic",timeoutTicks=2400)
    public static void theTrainRunsDownTheAtticToTheLadder(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=Clockwork.EARLY;var b=f.base(place);var l=f.in;hold(f,place);var t=Clockwork.MAIN;
        var id=java.util.UUID.randomUUID();var r=new ServerPlayer[]{NativeTestPlayers.survival(h,"clock_reader",id)};f.players.add(r[0]);
        int[] before={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the attic is resident"))
            .thenExecute(()->{
                var puzzle=PuzzleRooms.Puzzle.of(place);
                h.assertTrue(puzzle!=null&&!puzzle.deep&&puzzle.family==PuzzleRooms.Family.CLOCKWORK&&!place.isVignette()&&place.authored()&&WitnessAccount.Story.of(place.id())==null,"an early clockwork room, built whole, and no story");
                Clockwork.buildEarly(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                h.assertTrue(progress(f,place,t)==0&&!Clockwork.running(l.getServer(),place,t)&&Clockwork.pinned(l.getServer(),place,t,Clockwork.EARLY_PIN),"the train stopped at its start, one gear halfway pinned");
                h.assertTrue(ClockworkBlock.is(l.getBlockState(b.offset(t.stations().get(Clockwork.EARLY_PIN))),ClockworkBlock.Kind.PINNED)&&stage(l,b,t.lever())==0&&!ladder(l,b,Clockwork.EARLY_LADDER),"the pin in its gear, the lever up, no ladder to the loft");
                stand(r[0],l,b,2.5,0,-2.5);
                h.assertTrue(press(l,r[0],b.offset(t.clockCase()))&&Clockwork.running(l.getServer(),place,t),"the pendulum set swinging");})
            .thenWaitUntil(()->h.assertTrue(progress(f,place,t)==Clockwork.EARLY_PIN*t.span(),"the motion travels down the gears to the pinned one: "+progress(f,place,t)))
            .thenIdle(30)
            .thenExecute(()->{
                h.assertTrue(progress(f,place,t)==Clockwork.EARLY_PIN*t.span(),"and stops there");
                h.assertTrue(stage(l,b,t.stations().get(Clockwork.EARLY_PIN+1))==0,"the gears past the pin have not moved");
                // A pin pushed into a gear the motion has already reached stops the train at once, even with the first pin drawn.
                h.assertTrue(press(l,r[0],b.offset(t.stations().get(3)))&&Clockwork.pinned(l.getServer(),place,t,3),"a pin into a turning gear");
                h.assertTrue(press(l,r[0],b.offset(t.stations().get(Clockwork.EARLY_PIN)))&&!Clockwork.pinned(l.getServer(),place,t,Clockwork.EARLY_PIN),"the first pin drawn");})
            .thenIdle(30)
            .thenExecute(()->{
                h.assertTrue(progress(f,place,t)==Clockwork.EARLY_PIN*t.span(),"the train still stands: the gear it is turning through is pinned");
                h.assertTrue(press(l,r[0],b.offset(t.stations().get(3)))&&!Clockwork.pinned(l.getServer(),place,t,3),"that pin drawn too");})
            .thenWaitUntil(()->h.assertTrue(progress(f,place,t)>=Clockwork.EARLY_PIN*t.span()+2,"and the train goes on"))
            .thenExecute(()->{before[0]=progress(f,place,t);f.players.remove(r[0]);NativeTestPlayers.remove(r[0]);})
            .thenIdle(100)
            .thenExecute(()->{
                h.assertTrue(progress(f,place,t)==before[0],"with nobody in the attic nothing has been counted yet");
                r[0]=NativeTestPlayers.survival(h,"clock_reader",id);f.players.add(r[0]);stand(r[0],l,b,2.5,0,-2.5);})
            .thenWaitUntil(()->h.assertTrue(progress(f,place,t)>=before[0]+8,"back in the attic, the train has run on while nobody was there: "+before[0]+" to "+progress(f,place,t)))
            .thenWaitUntil(()->h.assertTrue(stage(l,b,t.lever())==1,"the motion reaches the lever and it seats"))
            .thenExecute(()->{
                h.assertTrue(progress(f,place,t)==t.length()&&!Clockwork.running(l.getServer(),place,t)&&stage(l,b,t.clockCase())==0,"run to its end, the pendulum still");
                h.assertTrue(ladder(l,b,Clockwork.EARLY_LADDER)&&PuzzleRooms.solved(f.data(),place),"the ladder down from the hatch, and the room solved");
                h.assertTrue(press(l,r[0],b.offset(t.face()))&&progress(f,place,t)==0&&stage(l,b,t.lever())==0,"the key winds the whole train back");
                h.assertTrue(ladder(l,b,Clockwork.EARLY_LADDER),"but solved stays solved: the ladder stays");
                Clockwork.buildEarly(l,b);
                h.assertTrue(progress(f,place,t)==t.length()&&ladder(l,b,Clockwork.EARLY_LADDER)&&stage(l,b,t.lever())==1,"built again, solved: the train at its end and the ladder down");
                h.assertTrue(WitnessAccount.count(f.data(),id)==0,"and nothing is earned");})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="clockwork_attics",timeoutTicks=3000)
    public static void theWeightComesDownUnlessTheCatchIsSetFirst(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=Clockwork.DEEP;var b=f.base(place);var l=f.in;hold(f,place);var s=l.getServer();
        var A=Clockwork.A;var B=Clockwork.B;var C=Clockwork.C;
        var p=NativeTestPlayers.survival(h,"clocks_reader");f.players.add(p);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the attics are resident"))
            .thenExecute(()->{
                var puzzle=PuzzleRooms.Puzzle.of(place);
                h.assertTrue(puzzle!=null&&puzzle.deep&&puzzle.builtOn().equals(java.util.List.of(Clockwork.EARLY)),"the deep attics, offered once the clockwork attic is solved");
                Clockwork.buildDeep(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                h.assertTrue(stage(l,b,Clockwork.GATE_AT)==0&&ClockworkBlock.is(l.getBlockState(b.offset(Clockwork.WEIGHT_UP)),ClockworkBlock.Kind.WEIGHT)&&!Clockwork.catchSet(s),"bars across the last doorway, the weight hung up, the catch folded back");
                // B first: the wrong order.
                stand(p,l,b,3.5,0,-14.5);
                h.assertTrue(press(l,p,b.offset(B.clockCase()))&&Clockwork.running(s,place,B),"the second bay's clock set going");})
            .thenWaitUntil(()->h.assertTrue(stage(l,b,B.lever())==1,"its train runs to the lever"))
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(Clockwork.GATE_AT)).isAir()&&stage(l,b,Clockwork.GATE_AT.above())==1,"the bars draw up from the last doorway");
                h.assertTrue(Clockwork.weightDown(s)&&ClockworkBlock.is(l.getBlockState(b.offset(Clockwork.WEIGHT_DOWN)),ClockworkBlock.Kind.WEIGHT),"and with no catch under it, the weight comes down into the last train's gears");
                stand(p,l,b,3.5,0,-21.5);
                h.assertTrue(press(l,p,b.offset(C.clockCase()))&&Clockwork.running(s,place,C),"the last clock set going");})
            .thenWaitUntil(()->h.assertTrue(progress(f,place,C)==Clockwork.JAM*C.span(),"its train runs as far as the weight: "+progress(f,place,C)))
            .thenIdle(30)
            .thenExecute(()->{
                h.assertTrue(progress(f,place,C)==Clockwork.JAM*C.span()&&stage(l,b,C.lever())==0&&!PuzzleRooms.solved(f.data(),place),"and stops there; the lever stays up");
                h.assertTrue(press(l,p,b.offset(C.clockCase()))&&!Clockwork.running(s,place,C),"the last pendulum stilled");
                h.assertTrue(press(l,p,b.offset(C.face()))&&progress(f,place,C)==0,"and its train wound back");
                stand(p,l,b,3.5,0,-14.5);
                h.assertTrue(press(l,p,b.offset(B.face()))&&progress(f,place,B)==0&&!Clockwork.weightDown(s),"the second train wound back hauls the weight up again");
                h.assertTrue(ClockworkBlock.is(l.getBlockState(b.offset(Clockwork.WEIGHT_UP)),ClockworkBlock.Kind.WEIGHT)&&l.getBlockState(b.offset(Clockwork.GATE_AT)).isAir(),"the weight hung up again, and the bars left up");
                // The right order: A, then B, then C.
                stand(p,l,b,3.5,0,-6.5);
                h.assertTrue(press(l,p,b.offset(A.clockCase())),"the first clock set going");})
            .thenWaitUntil(()->h.assertTrue(Clockwork.catchSet(s)&&stage(l,b,Clockwork.CATCH_AT)==1,"its lever seats and the catch swings out under the weight's chain"))
            .thenExecute(()->{stand(p,l,b,3.5,0,-14.5);h.assertTrue(press(l,p,b.offset(B.clockCase())),"the second clock again");})
            .thenWaitUntil(()->h.assertTrue(stage(l,b,B.lever())==1,"its lever seats again"))
            .thenExecute(()->{
                h.assertTrue(!Clockwork.weightDown(s)&&ClockworkBlock.is(l.getBlockState(b.offset(Clockwork.WEIGHT_UP)),ClockworkBlock.Kind.WEIGHT),"this time the weight drops onto the catch and holds");
                stand(p,l,b,3.5,0,-21.5);h.assertTrue(press(l,p,b.offset(C.clockCase())),"the last clock again");})
            .thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"the last train runs clear through to its lever"))
            .thenExecute(()->{
                h.assertTrue(ladder(l,b,Clockwork.DEEP_LADDER)&&progress(f,place,C)==C.length(),"the ladder down to the loft");
                Clockwork.buildDeep(l,b);
                h.assertTrue(ladder(l,b,Clockwork.DEEP_LADDER)&&Clockwork.catchSet(s)&&l.getBlockState(b.offset(Clockwork.GATE_AT)).isAir()&&progress(f,place,C)==C.length(),"built again, solved: every train at its end, the bars up, the ladder down");
                h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"and nothing is earned");})
            .thenSucceed();
    }

    @AfterBatch(batch="clockwork_attic_loft") public static void loftDone(ServerLevel l){done(l);}
    @AfterBatch(batch="clockwork_attics_loft") public static void deepLoftDone(ServerLevel l){done(l);}
    @AfterBatch(batch="clockwork_lofts_before") public static void beforeDone(ServerLevel l){done(l);}
    @AfterBatch(batch="clockwork_lofts_own") public static void ownDone(ServerLevel l){done(l);}
    /** Where the lofts' lanterns had hung until 0.4.851. */
    private static BlockPos hung(LabyrinthPlace place){return place==Clockwork.EARLY?new BlockPos(0,6,-22):new BlockPos(2,6,-28);}
    /** What a reader hangs there with their own hand is theirs, and stays. */
    @GameTest(template="empty",batch="clockwork_lofts_own",timeoutTicks=4800)
    public static void aLanternAReaderHangsWhereTheLoftsHadTheirsStays(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var l=f.in;var p=NativeTestPlayers.survival(h,"loft_own");f.players.add(p);
        for(var place:new LabyrinthPlace[]{Clockwork.EARLY,Clockwork.DEEP})hold(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the attics are resident"));
        for(var place:new LabyrinthPlace[]{Clockwork.EARLY,Clockwork.DEEP}){
            var b=f.base(place);var at=b.offset(hung(place));
            seq=seq.thenExecute(()->{
                solved(h,f,place);stand(p,l,b,hung(place).getX()+.5,5,hung(place).getZ()+1.5);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.LANTERN));
                Hand.on(h,p,at.above(),"the roof over it");h.assertTrue(l.getBlockState(at).is(Blocks.LANTERN),"their lantern hangs there, "+place+": "+l.getBlockState(at));})
            .thenIdle(25).thenExecute(()->h.assertTrue(l.getBlockState(at).is(Blocks.LANTERN),"it hangs there still, "+place+": "+l.getBlockState(at)));
        }
        seq.thenSucceed();
    }
    /** A solved attic as the House builds it. */
    private static void solved(GameTestHelper h,LiteraryTests.Fixture f,LabyrinthPlace place){PuzzleRooms.markSolved(f.data(),place);h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),place),"the House builds it");}
    /** On a reader's own feet, upright: from the door they come in by to the ladder, up it, straight across the loft to the far door, and all the way back. */
    private static GameTestSequence overTheLoft(GameTestHelper h,GameTestSequence seq,LabyrinthPlace place,ServerPlayer[] p,BlockPos b){
        var ladder=place==Clockwork.EARLY?Clockwork.EARLY_LADDER:Clockwork.DEEP_LADDER;double x=ladder.getX()+.5,foot=ladder.getZ()+.6,door=PuzzleRooms.farDoor(place).getZ()+.5;
        seq=Afoot.walk(h,seq,"to the ladder's foot",()->{stand(p[0],active.in,b,.5,0,-1.5);return new Afoot(p[0],b).find(x,0,foot);});
        seq=Afoot.walk(h,seq,"up the ladder and straight on to the far door",()->new Afoot(p[0],b).to(x,5,foot-1.5).to(x,5,door));
        return Afoot.walk(h,seq,"back to the hatch, down and out",()->new Afoot(p[0],b).to(x,5,foot-1.5).to(x,0,foot).find(.5,0,-1.5));
    }
    private static void walked(GameTestHelper h,LabyrinthPlace place,String who){
        var f=new LiteraryTests.Fixture(h);active=f;hold(f,place);ServerPlayer[] p={NativeTestPlayers.survival(h,who)};f.players.add(p[0]);
        overTheLoft(h,h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the attic is resident")).thenExecute(()->solved(h,f,place)),place,p,f.base(place)).thenSucceed();
    }
    /** 0.4.851: the loft's lantern had hung in the middle of the way, before the face of whoever went straight from the ladder to the door. The cases above ask whether the ladder is there, and nobody had gone up it. */
    @GameTest(template="empty",batch="clockwork_attic_loft",timeoutTicks=4800)
    public static void whoeverClimbsToTheAtticsLoftWalksStraightOnToItsDoor(GameTestHelper h){walked(h,Clockwork.EARLY,"loft_early");}
    /** 0.4.851: and here a beam had lain across the whole of the loft as well, a block over its floor. Nobody had got from the hatch to the far door, or back, standing or stooped. */
    @GameTest(template="empty",batch="clockwork_attics_loft",timeoutTicks=4800)
    public static void whoeverClimbsToTheDeepAtticsLoftWalksStraightOnToItsDoor(GameTestHelper h){walked(h,Clockwork.DEEP,"loft_deep");}
    /** Lofts that were already standing are as those built now soon after somebody comes, but nothing is hung where somebody has their head. */
    @GameTest(template="empty",batch="clockwork_lofts_before",timeoutTicks=9600)
    public static void loftsFromBeforeAreClearedButNotIntoAnybodysFace(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var l=f.in;ServerPlayer[] p={NativeTestPlayers.survival(h,"loft_before")};var q=NativeTestPlayers.survival(h,"loft_friend");f.players.add(p[0]);f.players.add(q);
        for(var place:new LabyrinthPlace[]{Clockwork.EARLY,Clockwork.DEEP})hold(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the attics are resident"));
        for(var place:new LabyrinthPlace[]{Clockwork.EARLY,Clockwork.DEEP}){
            boolean early=place==Clockwork.EARLY;var b=f.base(place);var lamp=early?new BlockPos(2,6,-24):new BlockPos(4,6,-30);var now=new HashMap<BlockPos,BlockState>();
            seq=seq.thenExecute(()->{
                solved(h,f,place);var r=place.room();for(var at:BlockPos.betweenClosed(r.minX(),4,r.minZ(),r.maxX(),r.maxY(),r.maxZ()))now.put(at.immutable(),l.getBlockState(b.offset(at)));
                if(!early)for(int x=-8;x<=8;x++)put(l,b.offset(x,6,-28),Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X));
                if(!early)put(l,b.offset(0,6,-27),Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING,Direction.SOUTH));
                put(l,b.offset(lamp),Blocks.AIR.defaultBlockState());put(l,b.offset(hung(place)),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
                stand(q,l,b,lamp.getX()+.5,5,lamp.getZ()+.5);stand(p[0],l,b,.5,0,-1.5);})
            .thenIdle(45)
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(lamp)).isAir(),"no lantern into the face of whoever stands there, "+place);
                if(!early)for(int x=-3;x<=7;x++)h.assertTrue(x==2||l.getBlockState(b.offset(x,6,-28)).isAir(),"and the beam does not wait for them, at "+x);
                if(!early)h.assertTrue(l.getEntitiesOfClass(ItemEntity.class,new AABB(b.offset(0,5,-27)).inflate(2),i->i.getItem().is(Items.TORCH)).size()==1,"a torch that somebody had put on the beam lies on the boards");
                stand(q,l,b,.5,0,-2.5);})
            .thenWaitUntil(()->now.forEach((at,s)->h.assertTrue(l.getBlockState(b.offset(at)).equals(s),place+" as it is built now at "+at.toShortString()+": "+l.getBlockState(b.offset(at)))));
            seq=overTheLoft(h,seq,place,p,b);
        }
        seq.thenSucceed();
    }
    private static void put(ServerLevel l,BlockPos at,BlockState s){l.setBlock(at,s,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);}
}
