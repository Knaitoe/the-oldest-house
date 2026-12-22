package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseFurnishings;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers.Who;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.824, the House's hands, slice 4: noise made true. A drawer yanked open and a knock on a door are heard by the men in the
 * halls as a dragged chair is; a drawer eased open, crouched, is not. What is heard carries through its own place and on its own
 * floor only. A reader lying on the floor hears the steps of whoever walks their place through it.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HouseNoiseTests {
    private HouseNoiseTests(){}
    private static final LabyrinthPlace HALL=LabyrinthPlace.STRAIGHT_HALL;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();HallWalkers.clearAll();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){HallWalkers.clearAll();if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="house_noise_floor_rule") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="house_noise_drawer") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="house_noise_knock") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="house_noise_underfoot") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="house_noise_turn") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="house_noise_far") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="house_noise_stuck") public static void done6(ServerLevel l){close();}

    private static void deep(LiteraryTests.Fixture f,ServerPlayer p){
        for(int i=0;i<12;i++)f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
    }
    /** The hall, as the House builds it, its doors registered and, if asked, its furnishings put in. */
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,boolean furnished,Runnable then){
        var b=f.base(HALL);var room=HALL.room();
        h.startSequence().thenExecute(()->f.chunks.hold(f.in,new AABB(b.getX()+room.minX()-2,b.getY()+room.minY(),b.getZ()+room.minZ()-2,b.getX()+room.maxX()+3,b.getY()+room.maxY()+1,b.getZ()+room.maxZ()+3)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{LabyrinthHalls.build(f.in,b,HALL);LabyrinthBuilder.registerDoors(f.data(),HALL,b);if(furnished)HouseFurnishings.decorate(f.in,b,HALL);then.run();})
            .thenSucceed();
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name,double x,double z){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);deep(f,p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        var b=f.base(HALL);p.teleportTo(f.in,b.getX()+x,b.getY(),b.getZ()+z,0,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);return p;
    }
    /** Holloway, brought into the hall by the reader and set down where the case needs him. */
    private static LiteraryActor holloway(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p,double x,double z){
        HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,HALL);
        var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Holloway is in the corridor");
        var b=f.base(HALL);a.teleportTo(b.getX()+x,b.getY(),b.getZ()+z);a.setDeltaMovement(Vec3.ZERO);return a;
    }
    /** Stone round a reader's column on every side but the one named, so nobody in the corridor can see them. */
    private static LinkedHashMap<BlockPos,BlockState> box(LiteraryTests.Fixture f,ServerPlayer p,Direction open){
        var was=new LinkedHashMap<BlockPos,BlockState>();
        for(var d:Direction.Plane.HORIZONTAL)if(d!=open)for(int y=0;y<2;y++){var at=p.blockPosition().relative(d).above(y);was.put(at,f.in.getBlockState(at));}
        var lid=p.blockPosition().above(2);was.put(lid,f.in.getBlockState(lid));
        for(var at:was.keySet())f.in.setBlock(at,Blocks.STONE.defaultBlockState(),3);
        return was;
    }

    /** What is heard carries only on its own floor of its own place. */
    @GameTest(template="empty",batch="house_noise_floor_rule",timeoutTicks=2400)
    public static void aNoiseCarriesOnlyOnItsOwnFloorOfItsOwnPlace(GameTestHelper h){
        var f=fixture(h);
        built(h,f,false,()->{
            var p=reader(h,f,"noise_floor",.5,-20.5);box(f,p,null);
            var a=holloway(h,f,p,.5,-12.5);
            h.assertTrue(!a.hasLineOfSight(p),"the reader is out of his sight");
            h.assertTrue(HallWalkers.carries(f.in,HALL,a.blockPosition().south(3),a)&&!HallWalkers.carries(f.in,LabyrinthPlace.BENT_HALL,a.blockPosition().south(3),a),
                    "a sound is carried to the man walking the place it is made in, and to no other place's");
            var above=a.blockPosition().offset(0,4,3);
            h.assertTrue(!HallWalkers.heard(f.in,p,above,false)&&HallWalkers.noise(HALL)==null,"a chair dragged a floor above him is not heard");
            h.assertTrue(HallWalkers.heard(f.in,p,a.blockPosition().south(3),false)&&HallWalkers.noise(HALL)!=null,"on his own floor it is");
        });
    }

    /** A drawer yanked open is a noise; eased open, crouched, it is not. */
    @GameTest(template="empty",batch="house_noise_drawer",timeoutTicks=2400)
    public static void aDrawerYankedOpenCarriesAndOneEasedOpenDoesNot(GameTestHelper h){
        var f=fixture(h);
        built(h,f,true,()->{
            var bedside=f.base(HALL).offset(-6,0,-20);
            h.assertTrue(HouseDrawers.piece(f.in.getBlockState(bedside))!=null,"the kitchen's corner has its bedside table: "+f.in.getBlockState(bedside));
            var p=reader(h,f,"noise_drawer",-4.5,-19.5);box(f,p,Direction.WEST);
            var a=holloway(h,f,p,.5,-19.5);
            h.assertTrue(!a.hasLineOfSight(p),"the reader is out of his sight");
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(bedside).add(.5,.75,0),Direction.EAST,bedside,false);
            p.setShiftKeyDown(true);p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);p.setShiftKeyDown(false);
            h.assertTrue(!NativeTestPlayers.messages(p).isEmpty(),"the drawer opens");
            h.assertTrue(HallWalkers.noise(HALL)==null,"eased open, crouched, it is not heard");
            p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
            h.assertTrue(HallWalkers.noise(HALL)!=null,"yanked open, it is");
        });
    }

    /**
     * A drawer that sticks: eased open, crouched, it opens and is not heard; a standing pull is told it sticks, and its rattle
     * carries no farther than a yank; a second hard pull straight after bangs it open, and the bang carries farther than a yank.
     */
    @GameTest(template="empty",batch="house_noise_stuck",timeoutTicks=2400)
    public static void aStuckDrawerOpensToAHardPullThatCarriesFartherOrToAnEasedHand(GameTestHelper h){
        var f=fixture(h);
        built(h,f,false,()->{
            var b=f.base(HALL);BlockPos chest=null;
            // A chest of drawers stood somewhere along the corridor's west side where its upper drawer sticks.
            for(int z=-22;z<=-6&&chest==null;z++){
                var at=b.offset(-1,0,z);f.in.setBlock(at,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.EAST),3);
                var find=HouseDrawers.find(f.in,at,"upper");
                if(find!=null&&find.sticks())chest=at;else f.in.setBlock(at,Blocks.AIR.defaultBlockState(),3);
            }
            h.assertTrue(chest!=null,"somewhere along the corridor a chest's upper drawer sticks");
            var at=chest;var rel=at.subtract(b);var line=HouseDrawers.find(f.in,at,"upper").line();
            h.assertTrue(!HouseDrawers.find(f.in,at,"lower").sticks(),"only an upper drawer sticks");
            var p=reader(h,f,"noise_stuck",.5,rel.getZ()+.5);box(f,p,Direction.WEST);
            var a=holloway(h,f,p,.5,rel.getZ()-11.5);
            h.assertTrue(!a.hasLineOfSight(p),"the reader is out of his sight");
            double d=a.position().distanceTo(Vec3.atBottomCenterOf(at));
            h.assertTrue(d>HallWalkers.LIGHT&&d<HouseDrawers.BANG,"he stands farther off than a yank carries and nearer than a bang: "+d);
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(at).add(.5,.75,0),Direction.EAST,at,false);
            NativeTestPlayers.messages(p);
            p.setShiftKeyDown(true);p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);p.setShiftKeyDown(false);
            var said=NativeTestPlayers.messages(p);
            h.assertTrue(said.contains(line)&&HallWalkers.noise(HALL)==null,"eased, crouched, it opens, unheard: "+said);
            p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
            said=NativeTestPlayers.messages(p);
            h.assertTrue(said.contains(HouseDrawers.STUCK)&&!said.contains(line),"a standing pull is told it sticks: "+said);
            h.assertTrue(HallWalkers.noise(HALL)==null,"and its rattle does not carry that far");
            p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
            said=NativeTestPlayers.messages(p);
            h.assertTrue(said.contains(line),"a second hard pull opens it: "+said);
            h.assertTrue(HallWalkers.noise(HALL)!=null,"with a bang that carries farther than a yank");
        });
    }

    /** The porter's chair turned where it stands is quiet, as every turn is: nobody in the hall hears it. */
    @GameTest(template="empty",batch="house_noise_turn",timeoutTicks=2400)
    public static void thePortersChairTurnsQuietly(GameTestHelper h){
        var f=fixture(h);
        built(h,f,false,()->{
            var chair=f.base(HALL).offset(-6,0,-20);var front=chair.south();
            // Room for its open front to come round to the south.
            f.in.setBlock(front.below(),Blocks.STONE.defaultBlockState(),3);f.in.setBlock(front,Blocks.AIR.defaultBlockState(),3);f.in.setBlock(front.above(),Blocks.AIR.defaultBlockState(),3);
            f.in.setBlock(chair,HallFurnitureBlock.state(HallFurnitureBlock.Kind.PORTER_CHAIR,Direction.EAST,0),3);
            f.in.setBlock(chair.above(),HallFurnitureBlock.state(HallFurnitureBlock.Kind.PORTER_CHAIR_TOP,Direction.EAST,0),3);
            var p=reader(h,f,"noise_turn",-4.5,-19.5);box(f,p,Direction.WEST);
            var a=holloway(h,f,p,.5,-19.5);
            h.assertTrue(!a.hasLineOfSight(p),"the reader is out of his sight");
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(chair).add(.5,.5,0),Direction.EAST,chair,false);
            p.setShiftKeyDown(true);p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);p.setShiftKeyDown(false);
            h.assertTrue(f.in.getBlockState(chair).getValue(HallFurnitureBlock.FACING)==Direction.SOUTH,"a crouched hand turns the chair where it stands: "+NativeTestPlayers.messages(p));
            h.assertTrue(HallWalkers.noise(HALL)==null,"and turning it is not heard");
        });
    }

    /** A heavy piece dragged in plain view but farther off than he can make out who did it is a noise he comes to see about. */
    @GameTest(template="empty",batch="house_noise_far",timeoutTicks=2400)
    public static void hollowayComesToANoiseMadeFartherOffThanHeSees(GameTestHelper h){
        var f=fixture(h);
        built(h,f,false,()->{
            var p=reader(h,f,"noise_far",.5,-31.5);
            var a=holloway(h,f,p,.5,-12.5);
            h.assertTrue(a.hasLineOfSight(p),"nothing stands between them");
            double sight=HollowayStanding.sight(f.data().returnDepth(p.getUUID()),HollowayStanding.tier(f.data(),p.getUUID()));
            h.assertTrue(a.distanceTo(p)>sight&&a.distanceTo(p)<24,"but they are farther off than he sees a reader: "+a.distanceTo(p)+" against "+sight);
            h.assertTrue(HallWalkers.heard(f.in,p,p.blockPosition(),true)&&HallWalkers.noise(HALL)!=null,"a heavy piece dragged there is heard, and he goes to see");
        });
    }

    /** A knock on a door of the House carries through the hall it is knocked in. */
    @GameTest(template="empty",batch="house_noise_knock",timeoutTicks=2400)
    public static void aKnockOnAHouseDoorIsHeardInItsHall(GameTestHelper h){
        var f=fixture(h);
        built(h,f,false,()->{
            var p=reader(h,f,"noise_knock",.5,-20.5);box(f,p,null);
            var a=holloway(h,f,p,.5,-12.5);
            h.assertTrue(!a.hasLineOfSight(p),"the reader is out of his sight");
            var doors=new ArrayList<LabyrinthData.Door>();
            for(var spec:HALL.doors()){var d=f.data().door(HALL.doorId(spec));if(d!=null)doors.add(d);}
            h.assertTrue(!doors.isEmpty()&&HallWalkers.noise(HALL)==null,"the hall has doors, and nothing has been heard yet");
            h.assertTrue(DoorSounds.knock(p,f.data(),doors.get(0)),"the knock is made");
            h.assertTrue(HallWalkers.noise(HALL)!=null,"and heard in the hall");
        });
    }

    /** Lying on the floor, a reader hears the steps of whoever walks their place through it; standing, or a floor away, they do not. */
    @GameTest(template="empty",batch="house_noise_underfoot",timeoutTicks=2400)
    public static void aReaderLyingDownHearsStepsThroughTheFloor(GameTestHelper h){
        var f=fixture(h);
        built(h,f,false,()->{
            var p=reader(h,f,"noise_underfoot",.5,-2.5);
            var a=holloway(h,f,p,.5,-24.5);
            h.assertTrue(HouseGround.stands(p)&&HallWalkers.underfoot(p).isEmpty(),"standing, nothing comes up through the floor");
            p.setForcedPose(Pose.SWIMMING);
            h.assertTrue(HallWalkers.underfoot(p).contains(a),"lying down, his steps do");
            var b=f.base(HALL);
            a.teleportTo(b.getX()+.5,b.getY()+4,b.getZ()-24.5);
            h.assertTrue(HallWalkers.underfoot(p).isEmpty(),"not from another floor");
            a.teleportTo(b.getX()+.5,b.getY(),b.getZ()-24.5);HallWalkers.tickAll(f.in.getServer());NativeTestPlayers.sounds(p);
            a.teleportTo(b.getX()+.5,b.getY(),b.getZ()-22.5);HallWalkers.tickAll(f.in.getServer());
            List<Float> steps=new ArrayList<>();
            for(var s:NativeTestPlayers.sounds(p))if(s.getVolume()==HallWalkers.UNDERFOOT_VOLUME&&new Vec3(s.getX(),s.getY(),s.getZ()).distanceTo(a.position())<2)steps.add(s.getVolume());
            h.assertTrue(!steps.isEmpty(),"a stride of his comes up to the reader on the floor");
            p.setForcedPose(null);
            a.teleportTo(b.getX()+.5,b.getY(),b.getZ()-20.5);HallWalkers.tickAll(f.in.getServer());
            h.assertTrue(NativeTestPlayers.sounds(p).stream().noneMatch(s->s.getVolume()==HallWalkers.UNDERFOOT_VOLUME),"standing again, it does not");
        });
    }
}
