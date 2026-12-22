package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.229, sound through connected doors: where a door leads for one reader and not another; a knock heard at the door and faintly
 * at its far side; a resident knocking back once from behind a locked door; a door shutting heard as a thud on its far side, but not
 * the two doors of one crossing; and a room heard through a closed door that leads to it, by the reader standing there alone.
 */
@GameTestHolder(TheOldestHouse.MOD_ID) @PrefixGameTestTemplate(false)
public final class DoorSoundTests {
    private DoorSoundTests(){}

    @GameTest(template="empty")
    public static void aDoorLeadsWhereItIsDealtForEachReaderAndFromInsideBackTheWayTheyCame(GameTestHelper h){
        var data=new LabyrinthData();UUID a=UUID.randomUUID(),b=UUID.randomUUID();
        LabyrinthBuilder.registerDoors(data,LabyrinthPlace.JUNCTION,new BlockPos(0,64,0));
        LabyrinthBuilder.registerDoors(data,LabyrinthPlace.LAST_SWIMMER,new BlockPos(2048,64,0));
        var west=data.door("junction/west");h.assertTrue(west!=null,"the west door exists");
        h.assertTrue(DoorSounds.far(data,a,west)==null,"a door the House has not dealt leads nowhere yet");
        data.deal(a,west,LabyrinthPlace.LAST_SWIMMER.id(),false);data.deal(b,west,LabyrinthPlace.GRAY_CORRIDOR.id(),false);
        var entry=data.door(LabyrinthPlace.LAST_SWIMMER.entryDoorId());h.assertTrue(entry!=null,"the pool's entry door exists");
        h.assertTrue(entry.globalPos().equals(DoorSounds.far(data,a,west)),"for a, the west door comes out at the pool's own door");
        h.assertTrue(DoorSounds.leadsTo(data,b,west)==LabyrinthPlace.GRAY_CORRIDOR,"for b it leads somewhere else");
        h.assertTrue(DoorSounds.carries(LabyrinthPlace.LAST_SWIMMER)==DoorSounds.Carry.POOL&&DoorSounds.carries(LabyrinthPlace.GRAY_CORRIDOR)==null,"the pool carries its water; a plain corridor carries nothing");
        // From inside, a room's own door leads back the way the reader came.
        var back=new LabyrinthData.Waypoint(Level.OVERWORLD,Vec3.atBottomCenterOf(new BlockPos(5,64,5)),0,true,false);data.pushReturn(a,back);
        h.assertTrue(GlobalPos.of(Level.OVERWORLD,new BlockPos(5,64,5)).equals(DoorSounds.far(data,a,entry))&&DoorSounds.far(data,b,entry)==null,"from inside, back to the reader's own door, and nobody else's");
        var locked=new LabyrinthData.Door("test/locked",Level.OVERWORLD,new BlockPos(9,64,9),Direction.NORTH,LabyrinthData.LOCKED,true);data.putDoor(locked);
        h.assertTrue(DoorSounds.far(data,a,locked)==null,"a resident's door leads to nobody's side");
        h.succeed();
    }

    private static void door(GameTestHelper h,BlockPos rel,boolean open){
        h.setBlock(rel.below(),Blocks.STONE.defaultBlockState());
        var s=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH).setValue(DoorBlock.OPEN,open);
        h.setBlock(rel,s.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));h.setBlock(rel.above(),s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void aKnockCarriesThroughAResidentKnocksBackAndARoomIsHeardThroughItsDoor(GameTestHelper h){
        DoorSounds.clearAll();
        var l=h.getLevel();var data=new LabyrinthData();
        // A hall door here, and the pool's own door a few blocks off, both in loaded ground.
        BlockPos hallAt=h.absolutePos(new BlockPos(1,1,1)),poolAt=h.absolutePos(new BlockPos(6,1,1)),lockedAt=h.absolutePos(new BlockPos(1,1,5));
        door(h,new BlockPos(1,1,1),false);door(h,new BlockPos(6,1,1),false);door(h,new BlockPos(1,1,5),false);
        var hall=new LabyrinthData.Door("test/hall",l.dimension(),hallAt,Direction.SOUTH,"place:"+LabyrinthPlace.LAST_SWIMMER.id(),true);
        var pool=new LabyrinthData.Door(LabyrinthPlace.LAST_SWIMMER.entryDoorId(),l.dimension(),poolAt,Direction.SOUTH,LabyrinthData.RETURN,true);
        var locked=new LabyrinthData.Door("test/locked",l.dimension(),lockedAt,Direction.SOUTH,LabyrinthData.LOCKED,true);
        data.putDoor(hall);data.putDoor(pool);data.putDoor(locked);
        @SuppressWarnings("removal") var p=h.makeMockServerPlayerInLevel();p.setGameMode(GameType.SURVIVAL);
        var front=Vec3.atBottomCenterOf(hallAt.relative(Direction.SOUTH));p.teleportTo(front.x,front.y,front.z);
        h.assertTrue(DoorSounds.knock(p,data,hall),"a knock on the closed door");
        h.assertTrue(DoorSounds.heard().stream().anyMatch(s->s.what().equals("knock")&&s.at().pos().equals(hallAt)),"heard at the door struck");
        h.assertTrue(DoorSounds.heard().stream().anyMatch(s->s.what().equals("knock_far")&&s.at().pos().equals(poolAt)),"and faintly at the pool's door, where it leads: "+DoorSounds.heard());
        h.assertTrue(!DoorSounds.knock(p,data,hall),"one knock at a time from the same hand");
        // Standing at the door, the reader hears the pool behind it, for them alone: 0.4.246, its own rhythm, the pace clock and a far turn at the wall.
        h.assertTrue(DoorSounds.listen(p,data,10_000)&&DoorSounds.heard().stream().anyMatch(s->s.what().equals("through_pool")&&p.getUUID().equals(s.only())),"the pool behind the door, heard by the reader at it");
        h.assertTrue(!DoorSounds.listen(p,data,10_001),"not again at once");
        // A second door directly behind the reader. Looking south reaches the top half.
        var otherAt=hallAt.south(2);
        door(h,new BlockPos(1,1,3),false);
        var other=new LabyrinthData.Door("test/other",l.dimension(),otherAt,Direction.SOUTH,LabyrinthData.DEALT,true);
        data.putDoor(other);
        p.setShiftKeyDown(true);p.setYRot(0);p.setXRot(0);
        h.assertTrue(!DoorSounds.listen(p,data,10_200)&&data.deal(p.getUUID(),other)==null,"listening at an undealt door neither deals it nor borrows the pool behind us");
        data.deal(p.getUUID(),other,LabyrinthPlace.NIGHTCLUB.id(),false);
        h.assertTrue(DoorSounds.listen(p,data,10_210)&&DoorSounds.heard().stream().anyMatch(s->s.what().equals("through_music")&&s.at().pos().equals(otherAt)&&p.getUUID().equals(s.only())),"only this listener hears the door they face");
        p.setYRot(180);
        h.assertTrue(DoorSounds.listen(p,data,10_220)&&DoorSounds.heard().getLast().what().equals("through_pool")
                &&DoorSounds.heard().getLast().at().pos().equals(hallAt),"turn around for the pool: "+p.position()+" / "+l.getBlockState(hallAt)+" / "+DoorSounds.heard());
        p.setYRot(0);
        h.assertTrue(!DoorSounds.listen(p,data,10_230)&&DoorSounds.leadsTo(data,p.getUUID(),other)==LabyrinthPlace.NIGHTCLUB,"turning back preserves both the sound delay and the learned route");
        p.setShiftKeyDown(false);
        // A door shutting is heard on its far side; the pool's own door shutting a moment after (a crossing) carries nothing back.
        DoorSounds.used(p,hall);int before=(int)DoorSounds.heard().stream().filter(s->s.what().equals("thud_far")).count();
        DoorSounds.changed(l,data,hallAt,false);
        h.assertTrue(DoorSounds.heard().stream().filter(s->s.what().equals("thud_far")).count()==before+1,"the door shutting, heard at the pool's door");
        h.runAfterDelay(DoorSounds.KNOCK_GAP+1,()->{
            DoorSounds.knock(p,data,locked);
            h.runAfterDelay(DoorSounds.REPLY_AFTER+2,()->{
                h.assertTrue(DoorSounds.heard().stream().anyMatch(s->s.what().equals("reply")&&s.at().pos().equals(lockedAt)),"someone behind the locked door knocks back: "+DoorSounds.heard());
                long replies=DoorSounds.heard().stream().filter(s->s.what().equals("reply")).count();
                h.runAfterDelay(DoorSounds.KNOCK_GAP+1,()->{DoorSounds.knock(p,data,locked);
                    h.runAfterDelay(DoorSounds.REPLY_AFTER+2,()->{h.assertTrue(DoorSounds.heard().stream().filter(s->s.what().equals("reply")).count()==replies,"only once");DoorSounds.clearAll();h.succeed();});});
            });
        });
    }

    /** 0.4.239: a room sounds as it is now. The séance house empty once the family is driven out; Masque's clock stopped for whoever stopped it; Harrigan's study a funeral on the last visit. */
    @GameTest(template="empty")
    public static void aRoomSoundsThroughItsDoorAsItIsNow(GameTestHelper h){
        var server=h.getLevel().getServer();var data=new LabyrinthData();UUID a=UUID.randomUUID(),b=UUID.randomUUID();
        h.assertTrue(DoorSounds.heard(server,data,a,null,null)==null&&DoorSounds.heard(server,data,a,LabyrinthPlace.GRAY_CORRIDOR,null)==null,"nowhere, and a plain corridor, carry nothing");
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.NIGHTCLUB,null).carry()==DoorSounds.Carry.MUSIC,"a room with nothing of its own to change sounds as its kind does");
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.SEANCE,null).carry()==DoorSounds.Carry.VOICES,"the family at the table");
        var all=data.state(ClassicsVignettes.STATE);all.putBoolean("SittingEnded",true);all.putString("SharedOutcome","drove_the_family_out");data.setState(ClassicsVignettes.STATE,all);
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.SEANCE,null).carry()==DoorSounds.Carry.EMPTY,"driven out, and the house empty");
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.MASQUE,null).carry()==DoorSounds.Carry.CLOCK,"the clock in the seventh room");
        var own=LiteraryVignettes.personal(data,a,LabyrinthPlace.MASQUE);own.putBoolean("ClockStopped0506",true);LiteraryVignettes.save(data,a,LabyrinthPlace.MASQUE,own);
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.MASQUE,null)==null&&DoorSounds.heard(server,data,b,LabyrinthPlace.MASQUE,null).carry()==DoorSounds.Carry.CLOCK,"stopped for whoever stopped it, and only for them");
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.HARRIGAN,null).carry()==DoorSounds.Carry.CLOCK,"the study's clock");
        var room=data.state(LabyrinthPlace.HARRIGAN.id());room.putInt("Visit",HarriganVignette.FINAL_VISIT);data.setState(LabyrinthPlace.HARRIGAN.id(),room);
        h.assertTrue(DoorSounds.heard(server,data,a,LabyrinthPlace.HARRIGAN,null).carry()==DoorSounds.Carry.VOICES,"on the last visit, people talking low by the casket");
        h.assertTrue(VacantPossession.heard(null).carry()==DoorSounds.Carry.SOMEONE&&LastSwimmer.heard(null).carry()==DoorSounds.Carry.POOL,"a flat and a pool nobody is in are as they were before anyone came");
        h.succeed();
    }

    private static LiteraryTests.Fixture active;
    /** The wood steps this reader has been sent since the last look, as loud as they were. */
    private static List<Float> steps(ServerPlayer p){return NativeTestPlayers.sounds(p).stream().filter(s->s.getSound().value()==SoundEvents.WOOD_STEP).map(s->s.getVolume()).toList();}

    /**
     * 0.4.826: a story hears nothing of the House. Whoever walked past in the hall outside was heard at the shut door by the reader who had
     * gone in through it, and two readers in one story heard each other's feet through its walls. By a shut door in one of the House's
     * own halls, the steps on its far side still carry.
     */
    @GameTest(template="empty",batch="door_sound_story",timeoutTicks=2400)
    public static void aStoryDoesNotHearTheHallOutsideIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var l=f.in;var story=LabyrinthPlace.VACANT_POSSESSION;var hall=LabyrinthPlace.SOFT_LANDING;var b=f.base(story);var c=f.base(hall);
        ServerPlayer[] p={null,null,null,null};int[] t={0};
        h.startSequence().thenExecute(()->{f.chunks.hold(l,new AABB(b.getX()-8,b.getY()-8,b.getZ()-20,b.getX()+19,b.getY()+9,b.getZ()+8));f.chunks.hold(l,new AABB(c.getX()-7,c.getY()-8,c.getZ()-37,c.getX()+8,c.getY()+6,c.getZ()+8));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the story and the hall are resident"))
            .thenExecute(()->{
                h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),hall),"the House builds the hall");
                h.assertTrue(HouseGround.own(hall)&&!HouseGround.own(story)&&NovelRooms.dimension(story).equals(l.dimension()),"the hall is the House's own, and the story stands in the same world");
                p[0]=f.player("sound_in_story",story);p[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()+.5,0,0);
                p[1]=f.player("sound_through",story);
                p[2]=NativeTestPlayers.survival(h,"sound_in_hall");p[3]=NativeTestPlayers.survival(h,"sound_walker");
                for(int i=2;i<4;i++){f.players.add(p[i]);p[i].setNoGravity(true);}
                p[2].teleportTo(l,c.getX()+.5,c.getY(),c.getZ()+.5,0,0);p[3].teleportTo(l,c.getX()+.5,c.getY(),c.getZ()-29.5,0,0);
                // Both of those who listen came in from the same place: where the walker is.
                var from=new LabyrinthData.Waypoint(l.dimension(),Vec3.atBottomCenterOf(c.offset(0,0,-28)),0,true);
                for(int i:new int[]{0,2}){f.data().pushReturn(p[i].getUUID(),from);steps(p[i]);}
            })
            .thenExecuteFor(45,()->{
                t[0]++;p[3].moveTo(c.getX()+.5,c.getY(),c.getZ()-29.5+t[0]*.08);p[1].moveTo(b.getX()+2.5+t[0]*.05,b.getY(),b.getZ()-6.5);
                for(int i:new int[]{1,3})p[i].setOnGround(true);
            })
            .thenExecute(()->{
                var outside=steps(p[2]);h.assertTrue(!outside.isEmpty(),"by a shut door in the hall, the steps on its far side carry: "+outside);
                var inside=steps(p[0]);h.assertTrue(inside.isEmpty(),"inside the story, none do, nor another reader's through its walls: "+inside);
            }).thenSucceed();
    }
    @AfterBatch(batch="door_sound_story") public static void storyDone(ServerLevel l){if(active!=null){active.close();active=null;}}
}
