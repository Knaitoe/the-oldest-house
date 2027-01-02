package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.808, The Other Platform (docs/OTHER_PLATFORM_0_4_808.md, from docs/design/specs/2026-12-07-three-vignettes-design.md): the
 * station built whole and empty; the train coming in after eight seconds on a platform, and waiting for anybody on the line; the
 * timetable's turns, the lights going out a carriage at a time and coming round again; a fall to the track costing two hearts and never the
 * last; the figure holding the door the reader needs and going through past it; going the long way; two readers split between the
 * platforms, no figure while one stands on the far side, and one holding a door for the other.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration")
@PrefixGameTestTemplate(false)
public final class OtherPlatformTests {
    private OtherPlatformTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.OTHER_PLATFORM;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+PlatformSite.WEST,b.getY()+PlatformSite.BOTTOM,b.getZ()+PlatformSite.NORTH,b.getX()+PlatformSite.EAST+1,b.getY()+PlatformSite.TOP+1,b.getZ()+PlatformSite.SOUTH+1);}
    private static net.minecraft.world.level.block.state.BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.level(P).getBlockState(f.base(P).offset(rel));}
    private static boolean open(LiteraryTests.Fixture f,BlockPos door){return PlatformSite.isOpen(at(f,door));}
    private static boolean fitting(LiteraryTests.Fixture f,BlockPos rel,PlatformBlock.Kind kind){return PlatformBlock.is(at(f,rel),kind);}
    private static boolean mat(LiteraryTests.Fixture f,BlockPos rel,String name){return at(f,rel).is(PlatformRegistry.material(name));}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the station is resident"))
            .thenExecute(()->f.build(P))).thenSucceed();
    }
    /** The train brought in without the eight seconds' wait. */
    private static GameTestSequence trainIn(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence s){
        return s.thenExecute(()->OtherPlatform.edit(f.in.getServer(),t->t.putInt("Wait",OtherPlatform.WAIT-1)))
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.in(OtherPlatform.world(f.in.getServer())),"the train is in"));
    }
    private static void stand(ServerPlayer p,double x,double y,double z){var b=LiteraryVignettes.base(p,P);p.teleportTo(p.serverLevel(),b.getX()+x,b.getY()+y,b.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);}
    private static Vec3 rel(ServerPlayer p){return p.position().subtract(Vec3.atLowerCornerOf(LiteraryVignettes.base(p,P)));}
    private static boolean hand(ServerPlayer p,BlockPos rel){var at=LiteraryVignettes.base(p,P).offset(rel);var e=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.UP,at,false));NeoForge.EVENT_BUS.post(e);return e.isCanceled();}
    private static String text(ItemStack book){return String.join(" ",book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}
    /** The middle of a carriage's aisle. */
    private static Vec3 aisle(int car){return new Vec3(PlatformSite.x0(car)+3.5,0,PlatformSite.AISLE+.5);}

    @AfterBatch(batch="platform_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="platform_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="platform_train_comes") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="platform_timetable") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="platform_fall") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="platform_held_door") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="platform_long_way") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="platform_two_readers") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="platform_line_late") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="platform_door_occupied") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="platform_stale") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="platform_crossings") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="platform_reachable") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="platform_mirror") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="platform_darker") public static void done14(ServerLevel l){close();}
    @AfterBatch(batch="platform_behind") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="platform_track_doors") public static void done16(ServerLevel l){close();}
    @AfterBatch(batch="platform_gone") public static void done17(ServerLevel l){close();}
    @AfterBatch(batch="platform_across") public static void done18(ServerLevel l){close();}
    @AfterBatch(batch="platform_boards") public static void done19(ServerLevel l){close();}
    @AfterBatch(batch="platform_materials") public static void done20(ServerLevel l){close();}

    /** The place, its notice and its account, its door, and the depth it is dealt from. */
    @GameTest(template="empty",batch="platform_wired",timeoutTicks=400)
    public static void placeIsWiredAndDealtFromDepthSixteen(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("other_platform")==P&&LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story");
        h.assertTrue(LiteraryRooms.source(P).equals(PlatformSite.SOURCE)&&LiteraryRooms.ending(P).equals(PlatformSite.ENDING),"the notice on the near platform, the account by the exit gate");
        var notice=text(LiteraryTexts.source(P));
        h.assertTrue(notice.contains("through the train")&&notice.contains("The exit is on the far platform"),"the notice: "+notice);
        h.assertTrue(!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("train"),"a hint that does not name the train");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<15;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertFalse(OtherPlatform.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt at depth fifteen");
        d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(200,64,0),0F,true));
        h.assertTrue(OtherPlatform.dealable(d,id),"dealt from depth sixteen");
        h.assertTrue(WitnessAccount.Story.of("other_platform")==WitnessAccount.Story.OTHER_PLATFORM&&WitnessAccount.Story.OTHER_PLATFORM.kind.equals("survival"),"a Witness source of the survival kind");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.OTHER_PLATFORM,"its own door");
        var own=new net.minecraft.nbt.CompoundTag();own.putBoolean("Far",true);
        h.assertTrue(OtherPlatform.account(own).equals(PlatformSite.NEAR_ENDING)&&OtherPlatform.account(new net.minecraft.nbt.CompoundTag()).equals(PlatformSite.ENDING),"a reader who came down onto the far platform has their account on the near one");
        h.succeed();
    }

    /** The station with no train: two platforms, the line between them, the notices, the ladders, the gate, the broken light. */
    @GameTest(template="empty",batch="platform_built",timeoutTicks=2400)
    public static void theStationIsBuiltWholeAndEmpty(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            for(var n:List.of(PlatformSite.SOURCE,PlatformSite.ENDING,PlatformSite.NEAR_ENDING))h.assertTrue(fitting(f,n,PlatformBlock.Kind.NOTICE),"a notice at "+n);
            h.assertTrue(mat(f,new BlockPos(0,-1,-3),"floor")&&mat(f,new BlockPos(0,-1,-13),"floor"),"both platforms underfoot");
            for(int x=-20;x<=20;x++)for(int z=PlatformSite.TRAIN_FAR;z<=PlatformSite.TRAIN_NEAR;z++)h.assertTrue(at(f,new BlockPos(x,0,z)).isAir()&&at(f,new BlockPos(x,-1,z)).isAir(),"no train yet at "+x+","+z);
            h.assertTrue(mat(f,new BlockPos(0,PlatformSite.TRACK-1,-8),"ballast_ties")&&fitting(f,new BlockPos(0,PlatformSite.TRACK,-7),PlatformBlock.Kind.RAIL),"the track bed and its dead rails");
            for(var l:PlatformSite.LADDERS)h.assertTrue(fitting(f,l,PlatformBlock.Kind.LADDER)&&fitting(f,l.above(),PlatformBlock.Kind.LADDER),"a ladder up at "+l);
            h.assertTrue(PlatformSite.gate(at(f,PlatformSite.GATE))&&!PlatformSite.gateOpen(at(f,PlatformSite.GATE)),"the gate to the exit stairs, shut");
            h.assertTrue(at(f,new BlockPos(12,PlatformSite.TRACK,PlatformSite.STRIP_Z1)).isAir()&&!at(f,new BlockPos(12,-1,PlatformSite.STRIP_Z1)).isSolid(),"beyond the far platform's end, only the track bed");
            h.assertTrue(at(f,new BlockPos(0,0,PlatformSite.FAR_Z1)).isAir()&&at(f,new BlockPos(0,-1,PlatformSite.FAR_Z1)).is(PlatformRegistry.material("edge")),"the far platform's edge, too high to climb from the track bed");
            int top=PlatformSite.BARRED_STEPS-1;
            h.assertTrue(at(f,new BlockPos(-8,top,-17-top)).is(PlatformRegistry.STAIR_TREAD.get())&&at(f,new BlockPos(-8,top+1,-17-top)).isAir()&&at(f,new BlockPos(-7,top+2,-17-top)).isAir(),"the barred stair climbs on out of sight");
            h.assertTrue(fitting(f,new BlockPos(-8,2,-18),PlatformBlock.Kind.GRILLE)&&at(f,new BlockPos(-8,2,-18)).getValue(PlatformBlock.STAGE)==2&&fitting(f,new BlockPos(-7,4,-18),PlatformBlock.Kind.GRILLE),"and is barred, chained");
        }));
    }

    /** Twenty seconds on a platform and the train comes in, a carriage at a time; it waits while anybody is on the line. */
    @GameTest(template="empty",batch="platform_train_comes",timeoutTicks=3000)
    public static void theTrainComesAfterTwentySecondsAndWaitsForTheLine(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_wait",P);stand(p[0],0.5,PlatformSite.TRACK,-8.5);
                OtherPlatform.edit(f.in.getServer(),t->t.putInt("Wait",OtherPlatform.WAIT+5));})
            .thenIdle(40).thenExecute(()->{var t=OtherPlatform.world(f.in.getServer());h.assertFalse(OtherPlatform.in(t)||t.contains("Building"),"nothing comes while somebody is on the line");stand(p[0],.5,0,-3);}))
            .thenExecute(()->{
                for(int i=0;i<PlatformSite.CARS;i++){h.assertTrue(PlatformSite.lit(at(f,PlatformSite.lamps(i).get(0))),"carriage "+i+" lit");
                    h.assertTrue(at(f,new BlockPos(PlatformSite.x0(i)+3,-1,PlatformSite.AISLE)).is(PlatformRegistry.material("car_floor")),"carriage "+i+" floor");}
                var want=OtherPlatform.open(0);for(var d:PlatformSite.doors())h.assertTrue(open(f,d)==want.contains(d),"door "+d+" as the first turn has it");
                // 0.4.836: seen from the end of the platform it had been a row of boxes in the air.
                for(int x=-PlatformSite.TRAIN_X;x<=PlatformSite.TRAIN_X;x++)for(int z:new int[]{PlatformSite.TRAIN_NEAR,PlatformSite.AISLE,PlatformSite.TRAIN_FAR})
                    h.assertTrue(mat(f,new BlockPos(x,PlatformSite.TRACK,z),"car_frame")||mat(f,new BlockPos(x,PlatformSite.TRACK,z),"car_wheels"),"its frame under it at "+x+","+z+": "+at(f,new BlockPos(x,PlatformSite.TRACK,z)));
                for(int i=0;i<PlatformSite.CARS;i++)for(int x:new int[]{PlatformSite.x0(i)+1,PlatformSite.x1(i)-1})h.assertTrue(mat(f,new BlockPos(x,PlatformSite.TRACK,PlatformSite.TRAIN_NEAR),"car_wheels"),"carriage "+i+" on its wheels at "+x);
                PlatformSite.clearTrain(f.in,f.base(P));
                for(int x=-PlatformSite.TRAIN_X;x<=PlatformSite.TRAIN_X;x++)for(int z=PlatformSite.TRAIN_FAR;z<=PlatformSite.TRAIN_NEAR;z++)for(int y=PlatformSite.TRACK;y<=3;y++){var left=at(f,new BlockPos(x,y,z));
                    h.assertTrue(left.isAir()||y==PlatformSite.TRACK&&fitting(f,new BlockPos(x,y,z),PlatformBlock.Kind.RAIL),"nothing of it left on the line at "+x+","+y+","+z+": "+left);}}));
    }

    /** Every eight seconds one more carriage goes dark and the doors change; after the fifth turn every light comes back and it starts again. */
    @GameTest(template="empty",batch="platform_timetable",timeoutTicks=3000)
    public static void theLightsFailACarriageAtATimeAndComeRound(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_turns",P)))
            .thenExecute(()->OtherPlatform.edit(f.in.getServer(),t->t.putInt("Clock",OtherPlatform.STEP-1))).thenIdle(8)
            .thenExecute(()->{h.assertTrue(OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))==1,"the second turn");
                var dark=OtherPlatform.dark(OtherPlatform.world(f.in.getServer()));h.assertTrue(dark.length==1,"one carriage dark: "+dark.length);
                for(int i=0;i<PlatformSite.CARS;i++)h.assertTrue(PlatformSite.lit(at(f,PlatformSite.lamps(i).get(0)))==(i!=dark[0]),"only carriage "+dark[0]+" dark, at "+i);
                var want=OtherPlatform.open(1);for(var d:PlatformSite.doors())h.assertTrue(open(f,d)==want.contains(d),"door "+d+" as the second turn has it");
                int platform=0,track=0;for(var d:want)if(d.getZ()==PlatformSite.TRAIN_FAR){if(PlatformSite.ontoPlatform(d))platform++;else track++;}
                h.assertTrue(platform==1&&track==1,"one far door onto the platform, one onto the track");
                OtherPlatform.edit(f.in.getServer(),t->t.putInt("Clock",OtherPlatform.STEP*OtherPlatform.TURNS-1));}).thenIdle(8)
            .thenExecute(()->{h.assertTrue(OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))==0,"round to the first turn again");
                for(int i=0;i<PlatformSite.CARS;i++)h.assertTrue(PlatformSite.lit(at(f,PlatformSite.lamps(i).get(0))),"every carriage lit again, "+i);}));
        for(int turn=0;turn<OtherPlatform.TURNS;turn++){int platform=0,track=0;for(var d:OtherPlatform.open(turn))if(d.getZ()==PlatformSite.TRAIN_FAR){if(PlatformSite.ontoPlatform(d))platform++;else track++;}
            h.assertTrue(platform==1&&track==1,"turn "+turn+": one far door onto the platform and one onto the track");}
    }

    /** Out of a door of the train onto the track: two hearts, never the last. */
    @GameTest(template="empty",batch="platform_fall",timeoutTicks=3000)
    public static void aFallToTheTrackCostsTwoHeartsNeverTheLast(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_fall",P);p[0].setHealth(20);}))
            .thenExecute(()->stand(p[0],14.5,0,PlatformSite.TRAIN_FAR+1.5)).thenIdle(3)
            .thenExecute(()->stand(p[0],14.5,PlatformSite.TRACK,-11.5)).thenIdle(3)
            .thenExecute(()->{h.assertTrue(p[0].getHealth()==16&&f.own(p[0],P).getInt("Falls")==1,"two hearts: "+p[0].getHealth());stand(p[0],14.5,0,PlatformSite.TRAIN_FAR+1.5);p[0].setHealth(3);}).thenIdle(3)
            .thenExecute(()->stand(p[0],14.5,PlatformSite.TRACK,-11.5)).thenIdle(3)
            .thenExecute(()->h.assertTrue(p[0].getHealth()==1&&p[0].isAlive()&&f.own(p[0],P).getInt("Falls")==2,"never the last: "+p[0].getHealth())));
    }

    /**
     * Twenty seconds on the train and the figure is holding the door the reader needs in their carriage, open whatever the timetable says,
     * facing the platform; going through past it, the reader looks back at themselves a moment and is at the foot of the exit stairs, and the
     * figure is gone.
     */
    @GameTest(template="empty",batch="platform_held_door",timeoutTicks=3000)
    public static void theFigureHoldsTheDoorAndTheReaderLetsIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};BlockPos[] held={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_let",P)))
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.figure(f.level(P),f.base(P))!=null,"the figure is there"))
            .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);}).thenIdle(3)
            .thenExecute(()->{var t=OtherPlatform.world(f.in.getServer());h.assertTrue(t.getString("HeldFor").equals(p[0].getStringUUID())&&f.own(p[0],P).getBoolean("Offered"),"it holds a door for them");
                held[0]=BlockPos.of(t.getLong("HeldDoor"));h.assertTrue(held[0].getZ()==PlatformSite.TRAIN_FAR&&PlatformSite.ontoPlatform(held[0])&&PlatformSite.car(held[0].getX()+.5)==2,"the far door onto the platform, in their carriage: "+held[0]);})
            .thenIdle(6).thenExecute(()->{h.assertTrue(open(f,held[0]),"held open");var a=OtherPlatform.figure(f.level(P),f.base(P));
                h.assertTrue(a!=null&&a.gesture()==3&&Math.abs(a.getYRot()-180)<1,"half in the doorway, holding it, facing the platform");
                var r=a.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(r.x-.3>=held[0].getX()-1e-3&&r.x+.3<=held[0].getX()+1+1e-3&&r.z>=held[0].getZ()&&r.z<=held[0].getZ()+1,"in the doorway, not in the wall beside it: "+r+" at "+held[0]);})
            // 0.4.815: the reader stands there, not going through: it turns round to them.
            .thenIdle(OtherPlatform.HESITATE+40).thenExecute(()->{var a=OtherPlatform.figure(f.level(P),f.base(P));var d=p[0].position().subtract(a.position());
                float want=(float)(Math.atan2(d.z,d.x)*180/Math.PI)-90F;
                h.assertTrue(f.own(p[0],P).getBoolean("Looked")&&Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYRot()-want))<10&&a.gesture()==3,"still holding the door, it has turned round to look at them: "+a.getYRot()+" for "+want);
                h.assertTrue(open(f,held[0]),"and the door is still held");
                stand(p[0],held[0].getX()+.5,0,PlatformSite.FAR_Z1+.5);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OtherPlatform.LET),"let it hold the door");
                h.assertTrue(own.getBoolean("LookedBack")&&open(f,held[0]),"they look back out through the door it held, still open a moment");
                var gone=OtherPlatform.figure(f.level(P),f.base(P));h.assertTrue(gone==null||gone.isInvisible(),"it is gone");
                var account=text(PlatformTexts.account("platform_let",own));h.assertTrue(account.contains("I let it")&&account.contains("by the exit stairs")&&account.contains("with my own face")&&account.contains("looking out through that door at myself"),"the account: "+account);})
            .thenIdle(OtherPlatform.LOOK_BACK).thenExecute(()->{h.assertFalse(open(f,held[0])&&OtherPlatform.open(OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))).stream().noneMatch(held[0]::equals),"and then it shuts");
                var r=rel(p[0]);h.assertTrue(Math.abs(r.x-(PlatformSite.EXIT_FOOT.getX()+.5))<.6&&Math.abs(r.z-(PlatformSite.EXIT_FOOT.getZ()+.5))<.6,"at the foot of the exit stairs: "+r);
                h.assertTrue(shown(p[0]).contains(PlatformTexts.THROUGH),"and told so");}));
    }

    /** Offered the door and going back along the train: out of its carriage, it lets the door go; across by another door, the long way. */
    @GameTest(template="empty",batch="platform_long_way",timeoutTicks=3000)
    public static void goingAnotherWayIsTheLongWay(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_long",P)))
            .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Offered"),"offered");var a=aisle(3);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(OtherPlatform.world(f.in.getServer()).getString("HeldFor").isEmpty(),"out of its carriage, it lets the door go");
                var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))];var d=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());
                stand(p[0],d.getX()+.5,0,PlatformSite.TRAIN_FAR+1.5);}).thenIdle(3)
            .thenExecute(()->{var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))];var d=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());
                stand(p[0],d.getX()+.5,0,PlatformSite.FAR_Z1+.5);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OtherPlatform.LONG),"went the long way");
                var account=text(PlatformTexts.account("platform_long",own));h.assertTrue(account.contains("I did not go through it"),"the account: "+account);}));
    }

    /**
     * Two readers: the second is brought down onto the far platform, and while they stand there no figure is made. The far reader holds
     * an open far door; the near reader goes out through it past them. One let it hold the door, the other held it for someone.
     */
    @GameTest(template="empty",batch="platform_two_readers",timeoutTicks=3000)
    public static void twoReadersSplitAndOneHoldsTheDoorForTheOther(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};BlockPos[] d={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_near",P);p[1]=f.player("platform_far",P);
                h.assertFalse(f.own(p[0],P).getBoolean("Far"),"the first reader is on the near platform");
                h.assertTrue(f.own(p[1],P).getBoolean("Far")&&PlatformSite.side(rel(p[1]))==PlatformSite.FAR,"the second is brought down onto the far platform: "+rel(p[1]));})
            .thenIdle(5).thenExecute(()->{var a=OtherPlatform.figure(f.level(P),f.base(P));h.assertTrue(a==null||a.isInvisible(),"no figure while somebody stands on the far platform");}))
            .thenExecute(()->{var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))];d[0]=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());
                stand(p[1],d[0].getX()+1.5,0,PlatformSite.FAR_Z1+.5);h.assertTrue(hand(p[1],d[0]),"the far reader's hand on the open door");
                var a=aisle(PlatformSite.car(d[0].getX()+.5));stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{OtherPlatform.edit(f.in.getServer(),t->t.putInt("Clock",t.getInt("Clock")-100));stand(p[0],d[0].getX()+.5,0,PlatformSite.TRAIN_FAR+1.5);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("SawHeld"),"the one coming up to the held door is told it is held");stand(p[0],d[0].getX()+.5,0,PlatformSite.FAR_Z1+.5);}).thenIdle(3)
            .thenExecute(()->{var mine=f.own(p[0],P);var theirs=f.own(p[1],P);
                h.assertTrue(mine.getBoolean("Ready")&&mine.getString("Outcome").equals(OtherPlatform.LET)&&mine.getString("Helper").equals("platform_far"),"the near reader let them hold the door");
                h.assertTrue(!theirs.getBoolean("Ready")&&theirs.getString("HeldFor").equals("platform_near"),"the far reader has held it, and is not across yet");
                stand(p[1],d[0].getX()+.5,0,PlatformSite.TRAIN_FAR+1.5);}).thenIdle(3)
            .thenExecute(()->{var a=aisle(PlatformSite.car(d[0].getX()+.5));stand(p[1],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var a=aisle(PlatformSite.car(d[0].getX()+.5));stand(p[1],a.x,0,PlatformSite.NEAR_Z0+.5);}).thenIdle(3)
            .thenExecute(()->{var mine=f.own(p[0],P);var theirs=f.own(p[1],P);
                h.assertTrue(theirs.getBoolean("Ready")&&theirs.getString("Outcome").equals(OtherPlatform.HELD)&&theirs.getString("HeldFor").equals("platform_near"),"across themselves, the far reader held it for someone");
                var a=text(PlatformTexts.account("platform_near",mine));h.assertTrue(a.contains("platform_far was holding the door"),"the near account: "+a);
                var b=text(PlatformTexts.account("platform_far",theirs));h.assertTrue(b.contains("I held a door open for platform_near")&&b.contains("came down a different stair"),"the far account: "+b);}));
    }

    /** Somebody gets down onto the line after the train has started coming: it waits with a carriage still to come rather than build
     *  that carriage round them, and comes the rest of the way once they are off. */
    @GameTest(template="empty",batch="platform_line_late",timeoutTicks=3000)
    public static void theTrainWaitsForSomeoneWhoGetsOntoTheLineAsItComes(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("platform_line_late",P);stand(p[0],.5,0,-3);OtherPlatform.edit(f.in.getServer(),t->t.putInt("Wait",OtherPlatform.WAIT-1));})
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.world(f.in.getServer()).contains("Building"),"it has started coming"))
            .thenExecute(()->stand(p[0],PlatformSite.x0(3)+3.5,PlatformSite.TRACK,PlatformSite.AISLE+.5))
            .thenIdle(OtherPlatform.PULL*(PlatformSite.CARS+3))
            .thenExecute(()->{var t=OtherPlatform.world(f.in.getServer());h.assertFalse(OtherPlatform.in(t),"not in while they are on the line");
                var at=p[0].blockPosition();for(int y=0;y<2;y++)h.assertTrue(f.level(P).getBlockState(at.above(y)).getCollisionShape(f.level(P),at.above(y)).isEmpty(),"nothing built round them");
                stand(p[0],.5,0,-3);})
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.in(OtherPlatform.world(f.in.getServer())),"and then it comes in"))
            .thenExecute(()->h.assertTrue(at(f,new BlockPos(PlatformSite.x0(3)+3,-1,PlatformSite.AISLE)).is(PlatformRegistry.material("car_floor")),"the carriage it waited on, whole")));
    }

    /** A door the timetable shuts does not shut on somebody standing in it: it waits until they are through, then shuts. */
    @GameTest(template="empty",batch="platform_door_occupied",timeoutTicks=3000)
    public static void aDoorDoesNotShutOnSomeoneStandingInIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};BlockPos[] door={null};int[] turn={0};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_door_occupied",P);stand(p[0],.5,0,-3);}))
            .thenExecute(()->{for(var d:OtherPlatform.open(0))for(int k=1;k<OtherPlatform.TURNS&&door[0]==null;k++)if(!OtherPlatform.open(k).contains(d)&&d.getZ()!=PlatformSite.AISLE){door[0]=d;turn[0]=k;}
                h.assertTrue(door[0]!=null,"a door that the timetable shuts");h.assertTrue(open(f,door[0]),"open now");
                stand(p[0],door[0].getX()+.5,0,door[0].getZ()+.5);int k=turn[0];OtherPlatform.edit(f.in.getServer(),t->t.putInt("Clock",k*OtherPlatform.STEP-2));})
            .thenIdle(12).thenExecute(()->{h.assertTrue(open(f,door[0]),"it waits while they stand in it");stand(p[0],PlatformSite.x0(2)+3.5,0,PlatformSite.AISLE+.5);})
            .thenIdle(12).thenExecute(()->h.assertFalse(open(f,door[0]),"and shuts when they are through")));
    }
    /** The figure's offer is nobody's for good: the reader it holds a door for goes out of the station, and the door is let go, another
     * reader can be offered it, and the one who went can be offered it again when they are back on the train. */
    @GameTest(template="empty",batch="platform_stale",timeoutTicks=3000)
    public static void anOfferEndsWhenItsReaderIsGone(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_goes",P);p[1]=f.player("platform_stays",P);}))
            .thenExecute(()->{var a=aisle(2);stand(p[1],a.x,0,a.z);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);own.putInt("Falls",1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);
                var other=f.own(p[1],P);other.putBoolean("Far",false);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,other);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(OtherPlatform.world(f.in.getServer()).getString("HeldFor").equals(p[0].getStringUUID()),"it holds a door for the first");
                f.leave(p[0]);
                var other=f.own(p[1],P);other.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,other);}).thenIdle(5)
            .thenExecute(()->{var t=OtherPlatform.world(f.in.getServer());
                h.assertTrue(t.getString("HeldFor").equals(p[1].getStringUUID()),"the door is the one still on the train's now: "+t.getString("HeldFor"));
                h.assertFalse(f.own(p[0],P).getBoolean("Offered"),"the one who went can be offered it again");
                h.assertTrue(f.own(p[0],P).getInt("Falls")==1,"and their fall stays in their account");}));
    }

    /** Which door a reader came through is where they crossed the train's side, not where they ended up: a stumble out through a held
     *  door is still through it; a climb up off the track by a held door is not; being moved across bodily is not a crossing at all. */
    @GameTest(template="empty",batch="platform_crossings",timeoutTicks=3000)
    public static void aCrossingIsThroughTheDoorItWentThrough(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};BlockPos[] d={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_stumbles",P);p[1]=f.player("platform_holds",P);p[2]=f.player("platform_climbs",P);
                for(var q:new ServerPlayer[]{p[0],p[2]}){var own=f.own(q,P);own.putBoolean("Far",false);own.putBoolean("Boarded",true);LiteraryVignettes.save(f.data(),q.getUUID(),P,own);}}))
            .thenIdle(5)
            .thenExecute(()->{var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))];d[0]=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());
                stand(p[1],d[0].getX()+1.5,0,PlatformSite.FAR_Z1+.5);OtherPlatform.edit(f.in.getServer(),t->t.putInt("Clock",t.getInt("Clock")-100));
                h.assertTrue(hand(p[1],d[0]),"a hand on the open door");
                stand(p[0],d[0].getX()+.5,0,PlatformSite.TRAIN_FAR+.5);stand(p[2],d[0].getX()+.5,PlatformSite.TRACK,PlatformSite.TRAIN_FAR-.5);})
            .thenIdle(3)
            .thenExecute(()->{stand(p[0],d[0].getX()+2.2,0,PlatformSite.TRAIN_FAR-1.2);stand(p[2],d[0].getX()+.5,0,PlatformSite.FAR_Z1+.5);}).thenIdle(3)
            .thenExecute(()->{var stumbled=f.own(p[0],P);var climbed=f.own(p[2],P);
                h.assertTrue(stumbled.getString("Outcome").equals(OtherPlatform.LET)&&stumbled.getString("Helper").equals("platform_holds"),"out through the held door, off balance: "+stumbled.getString("Outcome"));
                h.assertTrue(climbed.getString("Outcome").equals(OtherPlatform.LONG),"up off the track by the held door is not through it: "+climbed.getString("Outcome"));})
            .thenExecute(()->{p[2]=null;var q=f.player("platform_moved",P);p[2]=q;var own=f.own(q,P);own.putBoolean("Far",false);LiteraryVignettes.save(f.data(),q.getUUID(),P,own);
                var a=aisle(0);stand(q,a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->stand(p[2],6.5,0,PlatformSite.FAR_Z1-1.5)).thenIdle(3)
            .thenExecute(()->h.assertFalse(f.own(p[2],P).getBoolean("Ready"),"moved bodily across the train is no crossing")));
    }

    /** The timetable as turns: from every carriage, every platform and every turn, a reader on foot reaches the platform they are crossing
     *  to by the doors the timetable opens, without the figure or anyone holding a door; holding only ever opens more. */
    @GameTest(template="empty",batch="platform_reachable",timeoutTicks=400)
    public static void everyCarriageReachesItsPlatformInTime(GameTestHelper h){
        int cars=PlatformSite.CARS,NEARP=cars,FARP=cars+1,TRACK=cars+2;
        for(boolean far:new boolean[]{false,true})for(int start=0;start<=TRACK;start++)for(int turn0=0;turn0<OtherPlatform.TURNS;turn0++){
            int goal=far?NEARP:FARP;if(start==goal)continue;
            // States: (place, turn). Moving within a turn is free; waiting moves to the next turn.
            var seen=new boolean[TRACK+1][OtherPlatform.TURNS];var todo=new ArrayDeque<int[]>();todo.add(new int[]{start,turn0,0});seen[start][turn0]=true;int found=-1;
            while(!todo.isEmpty()&&found<0){var c=todo.poll();int at=c[0],turn=c[1],waits=c[2];if(at==goal){found=waits;break;}
                var s=OtherPlatform.TIMETABLE[turn];var next=new ArrayList<Integer>();
                if(at<cars){
                    if(at>0&&s.locked()!=at-1)next.add(at-1);if(at<cars-1&&s.locked()!=at)next.add(at+1);
                    for(int n:s.near())if(n==at)next.add(NEARP);
                    if(s.platformCar()==at)next.add(FARP);if(s.trackCar()==at)next.add(TRACK);
                }else if(at==NEARP){for(int n:s.near())next.add(n);}
                else if(at==FARP){var d=PlatformSite.farDoor(s.platformCar(),s.platformSide());if(PlatformSite.ontoPlatform(d))next.add(s.platformCar());}
                else next.add(NEARP); // the ladder at the near platform's end
                for(int n:next)if(!seen[n][turn]){seen[n][turn]=true;todo.addFirst(new int[]{n,turn,waits});}
                int t2=(turn+1)%OtherPlatform.TURNS;if(!seen[at][t2]&&waits<3*OtherPlatform.TURNS){seen[at][t2]=true;todo.addLast(new int[]{at,t2,waits+1});}
            }
            h.assertTrue(found>=0&&found<=2*OtherPlatform.TURNS,(far?"a far reader":"a near reader")+" from "+start+" at turn "+turn0+" reaches their platform: "+found);
        }
        // Holding only adds: every door the turn opens is open with any door held as well.
        for(int turn=0;turn<OtherPlatform.TURNS;turn++)h.assertTrue(PlatformSite.doors().containsAll(OtherPlatform.open(turn)),"every door the turn opens is a door of the train");
        h.succeed();
    }

    /**
     * 0.4.815. Before the train, across the line from a reader on the near platform, it stands where they stand and moves when they move;
     * while they look away it comes nearer the edge, and while they look at it, it does not.
     */
    @GameTest(template="empty",batch="platform_mirror",timeoutTicks=3000)
    public static void acrossTheLineItStandsWhereTheReaderStands(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double[] z={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("platform_mirror",P);stand(p[0],PlatformSite.ENDING.getX()+.5,0,-3);OtherPlatform.edit(f.in.getServer(),t->{t.putInt("Wait",-100000);t.putDouble("Creep",0);});})
            .thenIdle(5).thenExecute(()->{var r=OtherPlatform.figure(f.level(P),f.base(P)).position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(r.z-.3>=PlatformSite.ENDING.getZ()+1-1e-3,"across from the account's stand, it stands in front of it, not in it: "+r);
                stand(p[0],4.5,0,-3);OtherPlatform.edit(f.in.getServer(),t->t.putDouble("Creep",0));})
            .thenIdle(5).thenExecute(()->{var a=OtherPlatform.figure(f.level(P),f.base(P));h.assertTrue(a!=null&&!a.isInvisible(),"it is there");
                var r=a.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(Math.abs(r.x-4.5)<.1&&Math.abs(r.z-(PlatformSite.FAR_Z0+1.5))<.05&&Math.abs(a.getYRot())<1,"across the line from them, turned to them: "+r);
                h.assertTrue(f.own(p[0],P).getBoolean("Mirrored"),"and they have seen it");
                stand(p[0],-3.5,0,-3);})
            .thenIdle(3).thenExecute(()->{var r=OtherPlatform.figure(f.level(P),f.base(P)).position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(Math.abs(r.x+3.5)<.1,"where they moved to, it moved to: "+r);
                var b=LiteraryVignettes.base(p[0],P);p[0].teleportTo(p[0].serverLevel(),p[0].getX(),p[0].getY(),p[0].getZ(),0,0);})
            .thenIdle(40).thenExecute(()->{var r=OtherPlatform.figure(f.level(P),f.base(P)).position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(r.z>PlatformSite.FAR_Z0+2.5&&r.z<=PlatformSite.FAR_Z1+.51,"looked away from, it has come nearer the edge: "+r);z[0]=r.z;
                p[0].teleportTo(p[0].serverLevel(),p[0].getX(),p[0].getY(),p[0].getZ(),180,0);})
            .thenIdle(20).thenExecute(()->{var r=OtherPlatform.figure(f.level(P),f.base(P)).position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(Math.abs(r.z-z[0])<.05,"looked at, it comes no nearer: "+r.z+" from "+z[0]);
                h.assertTrue(text(PlatformTexts.account("platform_mirror",f.own(p[0],P))).contains("When I moved, they moved"),"the account remembers it");}));
    }

    /** 0.4.815. Each carriage that goes dark is nearer the reader's, three, then two, then one away, and it is standing in it. */
    @GameTest(template="empty",batch="platform_darker",timeoutTicks=3000)
    public static void eachCarriageThatGoesDarkIsNearer(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        var seq=new Object(){GameTestSequence turn(GameTestSequence s,int k,int car,int count){
            return s.thenExecute(()->OtherPlatform.edit(f.in.getServer(),t->t.putInt("Clock",k*OtherPlatform.STEP-1))).thenIdle(6)
                .thenExecute(()->{var t=OtherPlatform.world(f.in.getServer());var dark=OtherPlatform.dark(t);
                    h.assertTrue(dark.length==count&&dark[count-1]==car,"turn "+k+": carriage "+car+" goes dark: "+java.util.Arrays.toString(dark));
                    h.assertFalse(PlatformSite.lit(at(f,PlatformSite.lamps(car).get(0))),"its lamps out");
                    var a=OtherPlatform.figure(f.level(P),f.base(P));var r=a.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                    h.assertTrue(!a.isInvisible()&&PlatformSite.car(r.x)==car&&Math.abs(r.z-(PlatformSite.AISLE+.5))<.1,"and it is standing in it: "+r);});}};
        built(h,f,s->{var t=trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_darker",P))).thenExecute(()->{var a=aisle(0);stand(p[0],a.x,0,a.z);}).thenIdle(3);
            t=seq.turn(t,1,3,1);t=seq.turn(t,2,2,2);t=seq.turn(t,3,1,3);return t;});
        h.assertTrue(OtherPlatform.darkGap(1)==3&&OtherPlatform.darkGap(2)==2&&OtherPlatform.darkGap(3)==1&&OtherPlatform.darkGap(4)==1,"three, two, one, one");
    }

    /** Every door the timetable opens onto the track opens onto the track bed, not into the far platform's end wall. */
    @GameTest(template="empty",batch="platform_track_doors",timeoutTicks=2400)
    public static void everyTrackDoorOpensOntoTheTrackBed(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{for(int turn=0;turn<OtherPlatform.TURNS;turn++){var t=OtherPlatform.TIMETABLE[turn];var d=PlatformSite.farDoor(t.trackCar(),t.trackSide());
            h.assertFalse(PlatformSite.ontoPlatform(d),"turn "+turn+": the track door is past the platform's end");
            h.assertTrue(at(f,d.offset(0,0,-1)).isAir()&&at(f,d.offset(0,1,-1)).isAir(),"turn "+turn+": out of "+d+" is open air over the track bed");}}));
    }

    /** Once a reader has gone through the door it held, it is gone for everyone: a second reader still crossing is never offered a door. */
    @GameTest(template="empty",batch="platform_gone",timeoutTicks=3000)
    public static void theFigureIsGoneForEveryoneOnceSomeoneLetsIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};BlockPos[] held={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_gone_first",P);p[1]=f.player("platform_gone_second",P);
                var other=f.own(p[1],P);other.putBoolean("Far",false);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,other);stand(p[1],.5,0,-3);}))
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.figure(f.level(P),f.base(P))!=null,"the figure is there"))
            .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);}).thenIdle(3)
            .thenExecute(()->{var t=OtherPlatform.world(f.in.getServer());h.assertTrue(t.getString("HeldFor").equals(p[0].getStringUUID()),"it holds a door for the first");
                held[0]=BlockPos.of(t.getLong("HeldDoor"));stand(p[0],held[0].getX()+.5,0,PlatformSite.FAR_Z1+.5);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getString("Outcome").equals(OtherPlatform.LET)&&OtherPlatform.world(f.in.getServer()).getBoolean("Gone"),"the first let it hold the door");
                // Up the exit stairs, off the far platform; the second gets on the train.
                stand(p[0],.5,5,-20.5);var a=aisle(2);stand(p[1],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[1],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,own);}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(OtherPlatform.world(f.in.getServer()).getString("HeldFor").isEmpty()&&!f.own(p[1],P).getBoolean("Offered"),"no door is held for the second");
                var a=OtherPlatform.figure(f.level(P),f.base(P));h.assertTrue(a==null||a.isInvisible(),"and it is nowhere");}));
    }

    /** A reader who is across, standing on the far platform with their account, does not hide the figure from one still crossing. */
    @GameTest(template="empty",batch="platform_across",timeoutTicks=3000)
    public static void aReaderWhoIsAcrossDoesNotHideTheFigure(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_across",P);p[1]=f.player("platform_crossing",P);
                var other=f.own(p[1],P);other.putBoolean("Far",false);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,other);stand(p[1],.5,0,-3);}))
            .thenExecute(()->{var own=f.own(p[0],P);own.putBoolean("Ready",true);own.putString("Outcome",OtherPlatform.LONG);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);
                stand(p[0],PlatformSite.ENDING.getX()+.5,0,PlatformSite.ENDING.getZ()+1.5);var a=aisle(2);stand(p[1],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[1],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,own);})
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.world(f.in.getServer()).getString("HeldFor").equals(p[1].getStringUUID()),"it holds a door for the one still crossing"))
            .thenIdle(3).thenExecute(()->{var a=OtherPlatform.figure(f.level(P),f.base(P));h.assertTrue(a!=null&&!a.isInvisible(),"and it is there to be seen");}));
    }

    /** 0.4.839: the boards stood on the platforms' floors, and hang on the walls now; in a station that stands already they are hung up as soon as somebody is there. */
    @GameTest(template="empty",batch="platform_hung",timeoutTicks=2400)
    public static void anOlderStationHasItsBoardsHungUp(GameTestHelper h){
        var f=fixture(h);var boards=List.of(PlatformSite.SOURCE,PlatformSite.NEAR_ENDING,PlatformSite.ENDING,PlatformSite.TIMETABLE);
        built(h,f,s->s.thenExecute(()->{
                for(var at:boards){h.assertTrue(at.getY()==1&&PlatformBlock.is(at(f,at)),"a board at the height of the eye: "+at);var l=f.level(P);var b=f.base(P);l.setBlock(b.offset(at.below()),at(f,at),3);l.setBlock(b.offset(at),Blocks.AIR.defaultBlockState(),3);}
                f.player("platform_older",P);}).thenIdle(1)
            .thenWaitUntil(()->{for(var at:boards)h.assertTrue(PlatformBlock.is(at(f,at),at.equals(PlatformSite.TIMETABLE)?PlatformBlock.Kind.TIMETABLE:PlatformBlock.Kind.NOTICE)&&at(f,at.below()).isAir(),"hung up, and nothing left on the floor: "+at);}));
    }

    /** The timetable opens to be read, row for row as the turns run; the account boards answer a hand before their reader is across. */
    @GameTest(template="empty",batch="platform_boards",timeoutTicks=2400)
    public static void theTimetableAndTheBoardsAnswer(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("platform_boards",P);stand(p[0],-2.5,0,-2.5);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertFalse(own.getBoolean("Far"),"a near reader");
                h.assertTrue(OtherPlatform.click(p[0],f.base(P),PlatformSite.NEAR_ENDING,own),"the other board answers a near reader");
                h.assertTrue(OtherPlatform.click(p[0],f.base(P),PlatformSite.ENDING,own),"their own board answers before they are across");
                stand(p[0],PlatformSite.TIMETABLE.getX()+.5,0,PlatformSite.TIMETABLE.getZ()+1.5);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(OtherPlatform.click(p[0],f.base(P),PlatformSite.TIMETABLE,f.own(p[0],P)),"the timetable answers");
                h.assertTrue(p[0].containerMenu instanceof LiteraryVignettes.Pages,"and opens to be read");
                var t=text(PlatformTexts.timetable());
                for(var turn:OtherPlatform.TIMETABLE){h.assertTrue(t.contains("Car "+(turn.platformCar()+1)+", "+(turn.platformSide()==0?"left":"right")),"the exit door of each turn: "+t);
                    h.assertTrue(t.contains("Car "+(turn.trackCar()+1)+", "+(turn.trackSide()==0?"left":"right")),"the track door of each turn: "+t);}}));
    }

    /** 0.4.815. Offered the door and gone the long way: it stands where they came down, turned to them, and the account says so. */
    @GameTest(template="empty",batch="platform_behind",timeoutTicks=3000)
    public static void goneTheLongWayItWatchesThemGoFromWhereTheyCameDown(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_behind",P)))
            .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Offered"),"offered");var a=aisle(3);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))];var d=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());
                stand(p[0],d.getX()+.5,0,PlatformSite.TRAIN_FAR+1.5);}).thenIdle(3)
            .thenExecute(()->{var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(OtherPlatform.world(f.in.getServer()))];var d=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());
                stand(p[0],d.getX()+.5,0,PlatformSite.FAR_Z1+.5);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getString("Outcome").equals(OtherPlatform.LONG),"the long way");
                var a=OtherPlatform.figure(f.level(P),f.base(P));var r=a.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(!a.isInvisible()&&Math.abs(r.x-own.getDouble("StartX"))<.1&&Math.abs(r.z-own.getDouble("StartZ"))<.1,"standing where they came down: "+r+" for "+own.getDouble("StartX")+","+own.getDouble("StartZ"));
                p[0].lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,a.position().add(0,1.4,0));})
            .thenIdle(3).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("SawBehind"),"they have seen it there");
                var account=text(PlatformTexts.account("platform_behind",own));h.assertTrue(account.contains("watching me go"),"the account: "+account);}));
    }

    /** The station and the train in their own materials, and none of the stand-ins left; the exit's grille folds back under a hand. */
    @GameTest(template="empty",batch="platform_materials",timeoutTicks=3000)
    public static void theStationAndTheTrainAreLaidInTheirOwnMaterials(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_materials",P)))
            .thenExecute(()->{
                h.assertTrue(mat(f,new BlockPos(5,1,0),"wall_tile")&&mat(f,new BlockPos(5,2,0),"band_tile")&&mat(f,new BlockPos(-5,1,PlatformSite.FAR_Z0-1),"wall_tile")&&mat(f,new BlockPos(0,-2,PlatformSite.NEAR_Z0),"wall_tile"),"tile and its band on the back walls, tile down the platform's face");
                h.assertTrue(mat(f,new BlockPos(0,-1,-2),"floor")&&mat(f,new BlockPos(0,-1,PlatformSite.NEAR_Z0),"edge")&&mat(f,new BlockPos(0,-1,PlatformSite.FAR_Z1),"edge"),"paving and the safety edge");
                h.assertTrue(mat(f,new BlockPos(0,PlatformSite.CEILING,-3),"ceiling_conduit")&&mat(f,new BlockPos(0,PlatformSite.CEILING,-8),"ceiling"),"the ceiling and its conduit");
                h.assertTrue(mat(f,new BlockPos(15,0,-13),"tunnel_wall")&&mat(f,new BlockPos(15,2,-13),"tunnel_cables")&&mat(f,new BlockPos(15,PlatformSite.TRACK-1,-11),"ballast")&&mat(f,new BlockPos(15,PlatformSite.TRACK-1,-8),"ballast_ties"),"the tunnel's lining and cables, its ballast and sleepers");
                h.assertTrue(mat(f,new BlockPos(24,PlatformSite.TRACK,-8),"tunnel_mouth")&&mat(f,new BlockPos(-23,1,-11),"tunnel_portal")&&at(f,new BlockPos(-23,PlatformSite.TRACK,-8)).isAir(),"a mouth at each end of the tunnel, open to the dark");
                for(int x:new int[]{-23,23})for(int z=PlatformSite.TRAIN_FAR;z<=PlatformSite.TRAIN_NEAR;z++)for(int y=-1;y<=3;y++)
                    h.assertTrue(at(f,new BlockPos(x,y,z)).isAir()&&mat(f,new BlockPos(x+Integer.signum(x),y,z),"tunnel_mouth"),"the train fits through the mouth it comes out of: "+x+" "+y+" "+z);
                h.assertTrue(fitting(f,new BlockPos(0,PlatformSite.CEILING-1,-3),PlatformBlock.Kind.TUBE_LIGHT)&&PlatformSite.lit(at(f,new BlockPos(0,PlatformSite.CEILING-1,-3)))&&fitting(f,new BlockPos(15,PlatformSite.TRACK,-9),PlatformBlock.Kind.RAIL),"a lit tube over the platform, the rails");
                h.assertTrue(fitting(f,PlatformSite.TIMETABLE,PlatformBlock.Kind.TIMETABLE)&&fitting(f,new BlockPos(0,2,PlatformSite.NEAR_Z1),PlatformBlock.Kind.NAME_SIGN)&&fitting(f,new BlockPos(-12,0,-1),PlatformBlock.Kind.BENCH)&&fitting(f,PlatformSite.BENCH,PlatformBlock.Kind.BENCH),"the timetable, the name plate, the benches");
                h.assertTrue(at(f,new BlockPos(0,0,-17)).is(PlatformRegistry.STAIR_TREAD.get())&&mat(f,new BlockPos(0,-1,-18),"stair_concrete")&&mat(f,new BlockPos(-2,2,-20),"wall_tile"),"the exit stairs' treads, their concrete, their tiled walls");
                int x0=PlatformSite.x0(2);
                h.assertTrue(mat(f,new BlockPos(x0,1,PlatformSite.TRAIN_NEAR),"car_body")&&mat(f,new BlockPos(x0,0,PlatformSite.TRAIN_FAR),"car_stripe")&&at(f,new BlockPos(x0+2,1,PlatformSite.TRAIN_NEAR)).is(PlatformRegistry.CAR_WINDOW.get()),"the train's steel, its stripe, its windows");
                h.assertTrue(mat(f,new BlockPos(x0+3,-1,PlatformSite.AISLE),"car_floor")&&mat(f,new BlockPos(x0+3,3,PlatformSite.AISLE),"car_roof")&&fitting(f,PlatformSite.lamps(2).get(0),PlatformBlock.Kind.CAR_LAMP)&&fitting(f,new BlockPos(x0,0,PlatformSite.TRAIN_NEAR-1),PlatformBlock.Kind.SEAT),"its floor, roof, lamps and seats");
                for(var d:PlatformSite.doors())h.assertTrue(PlatformSite.isDoor(at(f,d))&&PlatformSite.upper(at(f,d.above()))&&!PlatformSite.upper(at(f,d)),"a sliding door at "+d);
                h.assertTrue(at(f,new BlockPos(PlatformSite.TRAIN_X,1,PlatformSite.AISLE)).is(PlatformRegistry.CAR_WINDOW.get()),"the cab's window");
                var old=List.of(Blocks.WHITE_TERRACOTTA,Blocks.GREEN_TERRACOTTA,Blocks.POLISHED_ANDESITE,Blocks.YELLOW_CONCRETE,Blocks.GRAVEL,Blocks.DEEPSLATE,Blocks.DEEPSLATE_TILES,
                    Blocks.SEA_LANTERN,Blocks.TINTED_GLASS,Blocks.LIGHT_GRAY_CONCRETE,Blocks.RED_CONCRETE,Blocks.GRAY_CONCRETE,Blocks.GLASS_PANE,Blocks.SMOOTH_STONE,Blocks.RAIL,
                    Blocks.LADDER,Blocks.STONE_BRICKS,Blocks.STONE_BRICK_STAIRS,Blocks.OAK_FENCE_GATE,Blocks.IRON_BARS,Blocks.SPRUCE_STAIRS);
                var b=f.base(P);var l=f.level(P);
                for(var at:BlockPos.betweenClosed(b.offset(PlatformSite.WEST,PlatformSite.BOTTOM,PlatformSite.NORTH),b.offset(PlatformSite.EAST,PlatformSite.TOP,PlatformSite.SOUTH))){var st=l.getBlockState(at);
                    for(var o:old)if(st.is(o))h.fail("a stand-in "+o+" left at "+at.subtract(b));}
                h.assertTrue(OtherPlatform.click(p[0],b,PlatformSite.GATE,f.own(p[0],P))&&PlatformSite.gateOpen(at(f,PlatformSite.GATE))&&PlatformSite.gateOpen(at(f,PlatformSite.GATE.east())),"the grille folds back");
                h.assertTrue(OtherPlatform.click(p[0],b,PlatformSite.GATE.east(),f.own(p[0],P))&&!PlatformSite.gateOpen(at(f,PlatformSite.GATE))&&PlatformSite.gate(at(f,PlatformSite.GATE)),"and shuts again");}));
    }

    @AfterBatch(batch="platform_folded") public static void done30(ServerLevel l){close();}
    /**
     * 0.4.851: both halves of the grille folded back the same way, which left the west one standing in the middle of the exit stairs, and a body going up the middle of either side of them was stopped at the bars.
     * They fold back to the two walls now, and stop nobody. In a station left with its grille folded they are laid there as soon as somebody is there.
     */
    @GameTest(template="empty",batch="platform_folded",timeoutTicks=2400)
    public static void theGrilleFoldedBackLetsAReaderUpTheExitStairs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        java.util.function.BiFunction<Double,Boolean,Vec3> north=(x,jump)->{stand(p[0],x,0,PlatformSite.FAR_Z0+.5);p[0].setNoGravity(false);p[0].zza=1;p[0].setJumping(jump);
            for(int i=0;i<90;i++){p[0].setYRot(180);p[0].setYHeadRot(180);p[0].doTick();}p[0].zza=0;p[0].setJumping(false);return rel(p[0]);};
        Runnable up=()->{for(double x:new double[]{.5,1,1.5}){var r=north.apply(x,false);h.assertTrue(r.y==PlatformSite.ONWARD.getY()&&r.z<PlatformSite.ONWARD.getZ()+2,"whoever goes up the stairs at "+x+" is before the onward door: "+r);}};
        Runnable walls=()->{var l=f.level(P);var west=f.base(P).offset(PlatformSite.GATE);
            h.assertTrue(PlatformSite.gateOpen(l.getBlockState(west))&&PlatformSite.gateOpen(l.getBlockState(west.east()))&&l.getBlockState(west).getShape(l,west).bounds().maxX<.5&&l.getBlockState(west.east()).getShape(l,west.east()).bounds().minX>.5,"folded back to the two walls");};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("platform_folded",P);var r=north.apply(.5,true);h.assertTrue(r.y<2&&r.z>PlatformSite.GATE.getZ(),"the grille shut keeps them out: "+r);
                stand(p[0],.5,0,PlatformSite.FAR_Z0+.5);Hand.on(h,p[0],f.base(P).offset(PlatformSite.GATE),"the grille");h.assertTrue(PlatformSite.gateOpen(at(f,PlatformSite.GATE)),"it folds back");up.run();walls.run();
                for(int x=0;x<=1;x++)f.level(P).setBlock(f.base(P).offset(PlatformSite.GATE.east(x)),PlatformBlock.of(PlatformBlock.Kind.GRILLE,Direction.SOUTH,1),3);up.run();})
            .thenWaitUntil(walls).thenExecute(()->{stand(p[0],1.5,0,PlatformSite.FAR_Z0+.5);Hand.on(h,p[0],f.base(P).offset(PlatformSite.GATE.east()),"the grille");h.assertTrue(PlatformSite.gate(at(f,PlatformSite.GATE))&&!PlatformSite.gateOpen(at(f,PlatformSite.GATE)),"and shuts again");
                var r=north.apply(1.5,true);h.assertTrue(r.y<2&&r.z>PlatformSite.GATE.getZ(),"shut, it keeps them out: "+r);}));
    }

    @AfterBatch(batch="platform_end_carriage") public static void done21(ServerLevel l){close();}
    @AfterBatch(batch="platform_end_after_fall") public static void done22(ServerLevel l){close();}
    @AfterBatch(batch="platform_next_evening") public static void done23(ServerLevel l){close();}
    @AfterBatch(batch="platform_logged_off") public static void done24(ServerLevel l){close();}
    @AfterBatch(batch="platform_no_train") public static void done25(ServerLevel l){close();}
    @AfterBatch(batch="platform_toes_over") public static void done26(ServerLevel l){close();}
    @AfterBatch(batch="platform_look_back") public static void done27(ServerLevel l){close();}
    @AfterBatch(batch="platform_past_it") public static void done28(ServerLevel l){close();}
    @AfterBatch(batch="platform_hung") public static void done29(ServerLevel l){close();}

    /** What a reader has been shown since the last look, chat and action bar; the held-back packets let out first. */
    private static List<String> shown(ServerPlayer p){p.connection.resumeFlushing();return NativeTestPlayers.messages(p);}
    private static net.minecraft.nbt.CompoundTag world(LiteraryTests.Fixture f){return OtherPlatform.world(f.in.getServer());}
    /** A reader nearly ten seconds on the train. */
    private static void longAboard(LiteraryTests.Fixture f,ServerPlayer p){var own=f.own(p,P);own.putInt("TrainTicks",OtherPlatform.OFFER-1);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);}
    /** The station left empty for its two minutes, and put back. */
    private static void putBack(GameTestHelper h,LiteraryTests.Fixture f){for(int i=0;i<=OtherPlatform.RESET;i++)OtherPlatform.step(f.in.getServer(),i);h.assertFalse(world(f).contains("Base"),"the station put back");}

    /**
     * 0.4.826. No door of the end carriages opens onto the far platform: a reader ten seconds in one is offered nothing there, and has the
     * door as soon as they are in a carriage that has it, held until they go.
     */
    @GameTest(template="empty",batch="platform_end_carriage",timeoutTicks=3000)
    public static void theDoorIsOfferedInACarriageThatHasIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_end",P)))
            .thenExecute(()->{var a=aisle(0);stand(p[0],a.x,0,a.z);shown(p[0]);}).thenIdle(OtherPlatform.OFFER+5)
            .thenExecute(()->{var heard=shown(p[0]);h.assertFalse(heard.contains(PlatformTexts.LET_GO),"a door held and let go of within a tick, in a carriage they were never in: "+heard);
                h.assertTrue(!f.own(p[0],P).getBoolean("Offered")&&world(f).getString("HeldFor").isEmpty(),"nothing offered, and nothing spent");
                var a=aisle(1);stand(p[0],a.x,0,a.z);}).thenIdle(3)
            .thenExecute(()->{var t=world(f);var door=BlockPos.of(t.getLong("HeldDoor"));h.assertTrue(t.getString("HeldFor").equals(p[0].getStringUUID())&&PlatformSite.ontoPlatform(door)&&PlatformSite.car(door.getX()+.5)==1,"it holds the door of the carriage they have come into: "+door);}).thenIdle(20)
            .thenExecute(()->h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID())&&open(f,BlockPos.of(world(f).getLong("HeldDoor"))),"and goes on holding it")));
    }

    /** 0.4.826. After a fall, in again at the nearest door, which is an end carriage's: the offer waits for the carriage it can be made in. */
    @GameTest(template="empty",batch="platform_end_after_fall",timeoutTicks=3000)
    public static void theDoorAfterAFallIsNotSpentInAnEndCarriage(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double x=PlatformSite.farDoor(4,0).getX()+.5;
        built(h,f,s->trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_end_fall",P)))
            .thenExecute(()->stand(p[0],x,0,PlatformSite.TRAIN_FAR+1.5)).thenIdle(3)
            .thenExecute(()->stand(p[0],x,PlatformSite.TRACK,PlatformSite.STRIP_Z1+.5)).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Falls")==1,"out of a door onto the track");stand(p[0],PlatformSite.LADDERS.get(1).getX()+.5,PlatformSite.TRACK,-6.5);}).thenIdle(3)
            .thenExecute(()->stand(p[0],PlatformSite.LADDERS.get(1).getX()+.5,0,-4.5)).thenIdle(3)
            .thenExecute(()->{var a=aisle(4);stand(p[0],a.x,0,a.z);}).thenIdle(5)
            .thenExecute(()->{var a=aisle(3);stand(p[0],a.x,0,a.z);}).thenIdle(20)
            .thenExecute(()->h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID())&&f.own(p[0],P).getBoolean("Offered"),"it holds a door for them in the next carriage")));
    }

    /** 0.4.826. Offered the door on one evening and gone home without crossing, a reader is offered it again on another. */
    @GameTest(template="empty",batch="platform_next_evening",timeoutTicks=4000)
    public static void theDoorIsOfferedAgainOnAnotherEvening(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] aboard={-1};
        built(h,f,s->{var q=trainIn(h,f,s.thenExecute(()->p[0]=f.player("platform_evening",P)))
                .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);longAboard(f,p[0]);}).thenIdle(3)
                .thenExecute(()->{h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID()),"offered");var a=aisle(3);stand(p[0],a.x,0,a.z);}).thenIdle(3)
                .thenExecute(()->{h.assertTrue(world(f).getString("HeldFor").isEmpty()&&f.own(p[0],P).getBoolean("Offered"),"they walk on, and it lets the door go");f.leave(p[0]);putBack(h,f);f.arrive(p[0],P);});
            return trainIn(h,f,q).thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);aboard[0]=f.own(p[0],P).getInt("TrainTicks");longAboard(f,p[0]);}).thenIdle(3)
                .thenExecute(()->{h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID()),"it holds the door for them again");h.assertTrue(aboard[0]==0,"their time aboard begun again: "+aboard[0]);});});
    }

    /** 0.4.826. A reader who logged off in the station, and comes back after it was put back with its ground still loaded by a friend: the evening begins again. */
    @GameTest(template="empty",batch="platform_logged_off",timeoutTicks=3000)
    public static void aReaderBackInAStationPutBackMeanwhileFindsItGoingOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var id=UUID.randomUUID();
        built(h,f,s->{var q=trainIn(h,f,s.thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"platform_logged_off",id);f.players.add(p[0]);f.arrive(p[0],P);}))
                .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);}).thenIdle(3)
                .thenExecute(()->{f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);putBack(h,f);h.assertTrue(OtherPlatform.figure(f.level(P),f.base(P))==null&&at(f,new BlockPos(0,-1,PlatformSite.AISLE)).isAir(),"no train, and nobody across the line");
                    p[0]=NativeTestPlayers.survival(h,"platform_logged_off",id);f.players.add(p[0]);}).thenIdle(5)
                .thenExecute(()->{h.assertTrue(LiteraryVignettes.inside(p[0],P),"back where they were, inside it");stand(p[0],.5,0,-3);})
                .thenWaitUntil(()->{h.assertTrue(world(f).contains("Base"),"the station goes on round the reader who came back");h.assertTrue(OtherPlatform.figure(f.level(P),f.base(P))!=null,"somebody across the line again");});
            return trainIn(h,f,q);});
    }

    /**
     * 0.4.826. With no train in, the line is only the line: a reader who gets down off the far platform and walks round to the ladder has not
     * been on the train, stepped out of a door or crossed, and is not hurt or told that they have. When it is in they cross by it, from there.
     */
    @GameTest(template="empty",batch="platform_no_train",timeoutTicks=3000)
    public static void crossingTheLineBeforeTheTrainIsNotGoingThroughIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};BlockPos[] d={null};
        double[][] way={{8.5,0,-11.5},{8.5,0,-9.8},{8.5,PlatformSite.TRACK,-8.5},{11.5,PlatformSite.TRACK,-8.5},{14.5,PlatformSite.TRACK,-8.5},{17.5,PlatformSite.TRACK,-8.5},{20.5,PlatformSite.TRACK,-7.5},{22.5,PlatformSite.TRACK,-6.6},{22.5,0,-4.5}};
        built(h,f,s->{var q=s.thenExecute(()->{p[0]=f.player("platform_no_train_near",P);p[1]=f.player("platform_no_train",P);h.assertTrue(f.own(p[1],P).getBoolean("Far"),"brought down onto the far platform");
                p[1].setHealth(20);OtherPlatform.edit(f.in.getServer(),t->t.putInt("Wait",-100000));shown(p[1]);});
            for(var at:way)q=q.thenExecute(()->stand(p[1],at[0],at[1],at[2])).thenIdle(3);
            return trainIn(h,f,q.thenExecute(()->{var own=f.own(p[1],P);var heard=shown(p[1]);h.assertTrue(PlatformSite.side(rel(p[1]))==PlatformSite.NEAR&&!OtherPlatform.in(world(f)),"up the ladder onto the near platform, no train in");
                h.assertTrue(!own.getBoolean("Ready")&&own.getInt("Falls")==0&&p[1].getHealth()==20&&!heard.contains(PlatformTexts.FELL),
                    "no train they came through, no door they stepped out of: ending \""+own.getString("Outcome")+"\", "+own.getInt("Falls")+" falls, health "+p[1].getHealth()+", told "+heard);}))
                .thenExecute(()->{var turn=OtherPlatform.TIMETABLE[OtherPlatform.turn(world(f))];d[0]=PlatformSite.farDoor(turn.platformCar(),turn.platformSide());stand(p[1],d[0].getX()+.5,0,PlatformSite.TRAIN_FAR+1.5);}).thenIdle(3)
                .thenExecute(()->stand(p[1],d[0].getX()+.5,0,PlatformSite.FAR_Z1+.5)).thenIdle(3)
                .thenExecute(()->{var own=f.own(p[1],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OtherPlatform.LONG)&&OtherPlatform.account(own).equals(PlatformSite.ENDING),"through the train to the far platform, their account by the exit there: \""+own.getString("Outcome")+"\"");});});
    }

    /** 0.4.826. A reader on the near platform with their toes over the edge, before the train, is on the platform: it stands across from them still, and holds no door of a train that is not there. */
    @GameTest(template="empty",batch="platform_toes_over",timeoutTicks=3000)
    public static void toesOverTheEdgeAreNotAboard(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("platform_toes",P);OtherPlatform.edit(f.in.getServer(),t->t.putInt("Wait",-100000));stand(p[0],6.5,0,-5.3);})
            .thenWaitUntil(()->h.assertTrue(OtherPlatform.figure(f.level(P),f.base(P))!=null,"the figure is there")).thenIdle(OtherPlatform.OFFER+10)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("TrainTicks")==0&&!own.getBoolean("Offered")&&world(f).getString("HeldFor").isEmpty(),"held a door open over an empty line");
                var r=OtherPlatform.figure(f.level(P),f.base(P)).position().subtract(Vec3.atLowerCornerOf(f.base(P)));h.assertTrue(Math.abs(r.x-6.5)<.1&&r.z<PlatformSite.FAR_Z1+1,"across the line, where they stand: "+r);}));
    }

    /**
     * 0.4.826. Gone through the door it held, the reader looks back from the carriage and sees themselves outside it, whichever door it was
     * and whichever way they were crossing: nothing solid between, and in the middle of what they see. Then they are at the foot of the stairs.
     */
    @GameTest(template="empty",batch="platform_look_back",timeoutTicks=8000)
    public static void theLookBackShowsTheReaderFromEveryCarriage(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};BlockPos[] held={null};
        built(h,f,s->{var q=s;
            for(int n=0;n<5;n++){int i=n;boolean far=i>=3;int car=far?(i==3?0:3):i+1;
                q=trainIn(h,f,q.thenExecute(()->{p[0]=f.player("platform_look_"+i,P);if(far){p[1]=p[0];p[0]=f.player("platform_look_far_"+i,P);f.leave(p[1]);}h.assertTrue(f.own(p[0],P).getBoolean("Far")==far,"the platform they came down on");}))
                    .thenExecute(()->{var a=aisle(car);stand(p[0],a.x,0,a.z);longAboard(f,p[0]);}).thenIdle(3)
                    .thenExecute(()->{h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID()),"it holds a door in carriage "+car);held[0]=BlockPos.of(world(f).getLong("HeldDoor"));
                        stand(p[0],held[0].getX()+.5,0,far?PlatformSite.TRAIN_NEAR-.5:PlatformSite.TRAIN_FAR+1.5);}).thenIdle(6)
                    .thenExecute(()->{NativeTestPlayers.packets(p[0]);stand(p[0],held[0].getX()+.5,0,far?PlatformSite.NEAR_Z0+.5:PlatformSite.FAR_Z1+.5);}).thenIdle(3)
                    .thenExecute(()->{h.assertTrue(f.own(p[0],P).getString("Outcome").equals(OtherPlatform.LET),"let it hold the door");p[0].connection.resumeFlushing();io.github.knaitoe.theoldesthouse.network.HeldViewPayload view=null;
                        for(var packet:NativeTestPlayers.packets(p[0]))if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket c&&c.payload() instanceof io.github.knaitoe.theoldesthouse.network.HeldViewPayload v&&v.ticks()>0)view=v;
                        h.assertTrue(view!=null,"back in the carriage for a moment");
                        var from=new Vec3(view.x(),view.y(),view.z());var to=p[0].getEyePosition();var way=to.subtract(from);
                        var hit=f.level(P).clip(new net.minecraft.world.level.ClipContext(from,to,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p[0]));
                        h.assertTrue(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS,"out of the door at "+held[0]+" the view to themselves meets "+f.level(P).getBlockState(hit.getBlockPos())+" at "+hit.getBlockPos().subtract(f.base(P)));
                        h.assertTrue(Vec3.directionFromRotation(view.pitch(),view.yaw()).dot(way.normalize())>.9,"and they are off to the side of it: "+way);}).thenIdle(OtherPlatform.LOOK_BACK)
                    .thenExecute(()->{var foot=far?new BlockPos(-2,0,-3):PlatformSite.EXIT_FOOT;var r=rel(p[0]);h.assertTrue(Math.abs(r.x-(foot.getX()+.5))<.6&&Math.abs(r.z-(foot.getZ()+.5))<.6,"and then at the foot of the stairs: "+r);f.leave(p[0]);putBack(h,f);});}
            return q;});
    }

    /** 0.4.826. Out through the door it is holding for somebody else, past it: the account does not say they never saw it close to. */
    @GameTest(template="empty",batch="platform_past_it",timeoutTicks=3000)
    public static void aReaderWhoWentOutPastItSawItCloseTo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};BlockPos[] held={null};
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{p[0]=f.player("platform_past_friend",P);p[1]=f.player("platform_past_third",P);f.leave(p[1]);p[2]=f.player("platform_past",P);h.assertFalse(f.own(p[2],P).getBoolean("Far"),"both came down onto the near platform");}))
            .thenExecute(()->{var a=aisle(2);stand(p[0],a.x,0,a.z);stand(p[2],a.x+1,0,a.z);longAboard(f,p[0]);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID()),"it holds the door for the first of them");held[0]=BlockPos.of(world(f).getLong("HeldDoor"));stand(p[2],held[0].getX()+.5,0,PlatformSite.TRAIN_FAR+1.5);}).thenIdle(6)
            .thenExecute(()->stand(p[2],held[0].getX()+.5,0,PlatformSite.FAR_Z1+.5)).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[2],P);var account=text(PlatformTexts.account("platform_past",own));h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OtherPlatform.LONG),"across, by a door that was not held for them");
                h.assertFalse(account.contains("never saw it close to"),"they went by it in the doorway: "+account);
                h.assertTrue(world(f).getString("HeldFor").equals(p[0].getStringUUID()),"and it goes on holding it for the other");}));
    }
    /** 0.4.852: the train waits for anybody on the line, but not for one who has left the game. Back in it under the train that has come in since, they are up on the platform, wherever along it and on whichever side they were. */
    @AfterBatch(batch="platform_from_under") public static void fromUnderDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="platform_from_under",timeoutTicks=5000)
    public static void theTrainHasComeInOverWhoeverHadLeftTheGameOnTheLine(GameTestHelper h){
        var f=fixture(h);double[][] spots={{-.9,-5.5},{.5,-5.5},{-.9,-5.8},{-.9,-9.5},{10.5,-5.4}};var p=new ServerPlayer[spots.length];
        built(h,f,s->trainIn(h,f,s.thenExecute(()->{stand(f.player("platform_waits",P),.5,0,-3);for(int i=0;i<spots.length;i++){p[i]=f.player("platform_on_the_line_"+i,P);stand(p[i],spots[i][0],PlatformSite.TRACK,spots[i][1]);}})
                .thenIdle(5).thenExecute(()->{for(var r:p)CameBackTests.quits(f,r);}))
            .thenIdle(20).thenExecute(()->{for(int i=0;i<p.length;i++)p[i]=CameBackTests.back(f,p[i]);})
            .thenIdle(200).thenExecute(()->{for(int i=0;i<p.length;i++)h.assertTrue(p[i].isAlive()&&!p[i].isInWall()&&rel(p[i]).y>-.1&&PlatformSite.side(rel(p[i]))!=PlatformSite.ON_TRAIN&&f.level(P).noCollision(p[i]),"back in the game at "+spots[i][0]+" "+spots[i][1]+", they are up on the platform: "+rel(p[i])+", health "+p[i].getHealth()+", in a wall "+p[i].isInWall());}));
    }
    /** In by a door that stands open on the platform they are on, and out of it again: no way across, whichever platform it is. */
    private static GameTestSequence inAndOut(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence s,ServerPlayer[] p,int who){
        BlockPos[] door={null};
        return s.thenWaitUntil(()->{door[0]=null;boolean near=PlatformSite.side(rel(p[who]))==PlatformSite.NEAR;
                for(var d:PlatformSite.doors())if(d.getZ()==(near?PlatformSite.TRAIN_NEAR:PlatformSite.TRAIN_FAR)&&(near||PlatformSite.ontoPlatform(d))&&open(f,d)&&world(f).getInt("Clock")%OtherPlatform.STEP<60)door[0]=d;
                h.assertTrue(door[0]!=null,"a door stands open onto their platform");stand(p[who],door[0].getX()+.5,0,near?-4.3:-11.3);})
            .thenIdle(3).thenExecuteFor(20,()->{boolean near=door[0].getZ()==PlatformSite.TRAIN_NEAR;double z=rel(p[who]).z;Leap.keys(p[who],near?180:0,near?z>-7:z<-9,false);})
            .thenExecute(()->h.assertTrue(PlatformSite.side(rel(p[who]))==PlatformSite.ON_TRAIN,"in by the door at "+door[0]+": "+rel(p[who])))
            .thenExecuteFor(20,()->{boolean near=door[0].getZ()==PlatformSite.TRAIN_NEAR;double z=rel(p[who]).z;Leap.keys(p[who],near?0:180,near?z<-4:z>-11.5,false);}).thenIdle(3);
    }
    /** 0.4.854: up out of the line they are on the platform they belong to, and not on the nearer one: for whoever had quit past the middle of it that was the other, and a step into a carriage and out again counted for the way across. */
    @AfterBatch(batch="platform_own_side") public static void ownSideDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="platform_own_side",timeoutTicks=6000)
    public static void whoeverComesBackUnderTheTrainIsOnThePlatformTheyBelongTo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};String[] who={"whoever came down onto the near platform","whoever came down onto the far one and has fallen out of a train before","whoever is across already"};int[] on={PlatformSite.NEAR,PlatformSite.FAR,PlatformSite.FAR};
        built(h,f,s->{s=trainIn(h,f,s.thenExecute(()->{for(int i=0;i<3;i++){p[i]=f.player("platform_own_side_"+i,P);h.assertTrue(f.own(p[i],P).getBoolean("Far")==(i==1),"the platform they came down onto");}
                    stand(f.player("platform_own_side_friend",P),.5,0,-3);
                    stand(p[0],-1.5,PlatformSite.TRACK,-8.5);stand(p[1],.5,PlatformSite.TRACK,-5.5);stand(p[2],-.9,PlatformSite.TRACK,-5.8);
                    for(int i=1;i<3;i++){var own=f.own(p[i],P);own.putBoolean("Boarded",true);if(i==2)LiteraryVignettes.ready(p[i],P,own,OtherPlatform.LONG);LiteraryVignettes.save(f.data(),p[i].getUUID(),P,own);}})
                .thenIdle(5).thenExecute(()->{for(var r:p)CameBackTests.quits(f,r);}))
            .thenIdle(20).thenExecute(()->{for(int i=0;i<3;i++)p[i]=CameBackTests.back(f,p[i]);}).thenIdle(60);
            for(int i=0;i<2;i++)s=inAndOut(h,f,s,p,i);
            return s.thenExecute(()->{for(int i=0;i<3;i++){var own=f.own(p[i],P);
                h.assertTrue(PlatformSite.side(rel(p[i]))==on[i]&&own.getBoolean("Ready")==(i==2)&&own.getBoolean("Far")==(i==1),who[i]+" is on that side still, and has crossed no train by coming back: "+rel(p[i])+", across "+own.getBoolean("Ready")+" "+own.getString("Outcome")+", began on the far one "+own.getBoolean("Far"));}});});
    }
}
