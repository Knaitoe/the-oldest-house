package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** Operate the real cable fittings, push-bar and moving platform with shared occupants. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class DeepTensionTests {
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="deep_tension") public static void done(ServerLevel l){close();}
    @AfterBatch(batch="deep_tension_safety") public static void safetyDone(ServerLevel l){close();}
    @AfterBatch(batch="deep_tension_pit") public static void pitDone(ServerLevel l){close();}
    @AfterBatch(batch="deep_tension_pit_old") public static void oldPitDone(ServerLevel l){close();}
    @AfterBatch(batch="deep_tension_springs") public static void springsDone(ServerLevel l){close();}
    @AfterBatch(batch="deep_tension_door") public static void doorDone(ServerLevel l){close();}
    private static void close(){DeepTensionRooms.clearAll();if(active!=null){active.close();active=null;}}
    private static LiteraryTests.Fixture fixture(GameTestHelper h){
        active=new LiteraryTests.Fixture(h);var bounds=LabyrinthPlaces.slotBounds(active.origin,DeepTensionRooms.PLACE);
        active.chunks.hold(active.in,new AABB(bounds.minX(),bounds.minY(),bounds.minZ(),bounds.maxX()+1,bounds.maxY()+1,bounds.maxZ()+1));return active;
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.setNoGravity(true);return p;}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos b,double x,double y,double z){p.teleportTo(l,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.hasChangedDimension();}
    private static void press(ServerPlayer p,ServerLevel l,BlockPos b,BlockPos rel,boolean back){
        DeepTensionRooms.clearAll();p.setShiftKeyDown(back);var at=b.offset(rel);
        l.getBlockState(at).useWithoutItem(l,p,new BlockHitResult(at.getCenter(),Direction.EAST,at,false));p.setShiftKeyDown(false);
    }
    private static void wheel(ServerPlayer p,ServerLevel l,BlockPos b,BlockPos rel,int turns){
        stand(p,l,b,rel.getX()+1.5,0,rel.getZ()+.5);for(int i=0;i<Math.abs(turns);i++)press(p,l,b,rel,turns<0);
    }
    private static void build(LiteraryTests.Fixture f,BlockPos b){DeepTensionRooms.build(f.in,b);LabyrinthBuilder.registerDoors(f.data(),DeepTensionRooms.PLACE,b);}

    @GameTest(template="empty",batch="deep_tension",timeoutTicks=2400)
    public static void theThreeRoomsHoldTheirCableAndTheFarSidePushBarPreservesTheWayBack(GameTestHelper h){
        var f=fixture(h);var l=f.in;var b=f.base(DeepTensionRooms.PLACE);var p=reader(h,f,"cable_keeper");var q=reader(h,f,"cable_walker");int witnesses=WitnessAccount.count(f.data(),p.getUUID());
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the complete cable rooms are resident"))
            .thenExecute(()->{
                build(f,b);
                h.assertTrue(PuzzleRooms.Puzzle.of(DeepTensionRooms.PLACE).builtOn().equals(java.util.List.of(LabyrinthPlace.TENSION_ROOM)),"the deep room follows the solved early room");
                h.assertTrue(l.getBlockState(b.offset(-2,1,-12)).is(Blocks.GLASS)&&l.getBlockState(b.offset(-2,1,-25)).is(Blocks.GLASS),"real windows join the three mechanisms");
                for(int x=-4;x<=4;x++)for(int z=DeepTensionRooms.PIT_FAR;z<=DeepTensionRooms.PIT_NEAR;z++){var cell=l.getBlockState(b.offset(x,-1,z));h.assertTrue(cell.isAir()||cell.is(Blocks.LADDER),"the final gap spans the full floor at "+x+","+z+"; only its recovery ladder remains");}
                wheel(p,l,b,DeepTensionRooms.ENTRY,4);wheel(p,l,b,DeepTensionRooms.MIDDLE,2);
                h.assertTrue(DeepTensionRooms.doorOpen(l,b)&&!DeepTensionRooms.raised(l),"the first two stations hold the door without solving the final pin");
                stand(q,l,b,.5,0,-24.5);
            })
            .thenWaitUntil(()->h.assertTrue(l.getEntitiesOfClass(LivingEntity.class,new AABB(b.offset(DeepTensionRooms.GATE)).inflate(1)).contains(q),"the walker occupies the actual door section"))
            .thenExecute(()->{
                wheel(p,l,b,DeepTensionRooms.ENTRY,-1);
                h.assertTrue(DeepTensionRooms.weight(l)==4&&DeepTensionRooms.doorOpen(l,b),"a body in the door prevents closing and leaves the cable unchanged");
                stand(q,l,b,1.5,0,-28);
            })
            .thenWaitUntil(()->h.assertTrue(!l.getEntitiesOfClass(LivingEntity.class,new AABB(b.offset(DeepTensionRooms.GATE)).expandTowards(0,1,0).inflate(.1)).contains(q),"the walker has cleared the closing door"))
            .thenExecute(()->{
                wheel(p,l,b,DeepTensionRooms.ENTRY,-1);
                h.assertTrue(DeepTensionRooms.weight(l)==3&&!DeepTensionRooms.doorOpen(l,b),"paying out releases the door to its closer");
                stand(q,l,b,1.5,0,-27.5);press(q,l,b,DeepTensionRooms.BAR,false);
                h.assertTrue(DeepTensionRooms.doorOpen(l,b)&&DeepTensionRooms.weight(l)==3,"the far push-bar opens a way back without winding the cable");
                stand(q,l,b,.5,0,-19.5);
            })
            .thenWaitUntil(()->h.assertTrue(!DeepTensionRooms.doorOpen(l,b),"the closer takes the door after the walker is clear"))
            .thenExecute(()->{
                wheel(p,l,b,DeepTensionRooms.ENTRY,1);wheel(p,l,b,DeepTensionRooms.FAR,1);
                h.assertTrue(!DeepTensionRooms.raised(l),"the last pin needs its full travel");stand(q,l,b,.5,-2,-37.5);
            })
            .thenWaitUntil(()->h.assertTrue(l.getEntitiesOfClass(LivingEntity.class,new AABB(b.offset(0,-2,-38)).inflate(1)).contains(q),"the platform rider is indexed"))
            .thenExecute(()->{
                wheel(p,l,b,DeepTensionRooms.FAR,1);
                h.assertTrue(DeepTensionRooms.raised(l)&&Math.abs(q.getY()-b.getY())<.001&&l.getEntity(q.getUUID())==q,"the shared platform carries the original rider to the landing");
                var saved=LabyrinthData.FACTORY.deserializer().apply(f.data().save(new CompoundTag(),l.registryAccess()),l.registryAccess());
                h.assertTrue(PuzzleRooms.solved(saved,DeepTensionRooms.PLACE)&&saved.state(DeepTensionRooms.STATE).getInt("Far")==2,"the settled catch and cable persist");
                wheel(p,l,b,DeepTensionRooms.ENTRY,-4);
                h.assertTrue(TensionBlock.is(l.getBlockState(b.offset(0,-1,-38)),TensionBlock.Kind.PLATFORM)&&DeepTensionRooms.raised(l),"paying out afterwards leaves the caught platform up");
                h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==witnesses,"the mechanical passage grants no story credit");
            }).thenSucceed();
    }

    /** 0.4.855: once the door in the middle is held, a hand got to the far door from down in the last pit. It opened, and nobody had to draw the last pin. */
    @GameTest(template="empty",batch="deep_tension_door",timeoutTicks=3000)
    public static void theLastDoorOpensOnlyWithThePlatformUp(GameTestHelper h){
        var f=fixture(h);var l=f.in;var place=DeepTensionRooms.PLACE;var to=LabyrinthPlace.SERVICE_LIFT;var b=f.base(place);var wrong=new java.util.ArrayList<String>();var slot=LabyrinthPlaces.slotBounds(f.origin,to);
        f.chunks.hold(l,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));var p=reader(h,f,"cable_short_cut");var door=b.offset(PuzzleRooms.farDoor(place));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{
                for(var one:java.util.List.of(place,to))h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),one),"built: "+one);SharedDoorTests.sends(f,place.id()+"/far",to);
                wheel(p,l,b,DeepTensionRooms.ENTRY,4);wheel(p,l,b,DeepTensionRooms.MIDDLE,2);h.assertTrue(DeepTensionRooms.doorOpen(l,b)&&!DeepTensionRooms.raised(l),"the middle door is held, and the last platform is down");
                HeaderTankTests.shut(h,p,b,door,.5,-2,-37.5,"from down on the platform","no floor",wrong);HeaderTankTests.shut(h,p,b,door,2.5,-3,-35.5,"from the floor of the pit","no floor",wrong);
                wheel(p,l,b,DeepTensionRooms.FAR,2);h.assertTrue(DeepTensionRooms.raised(l),"the last pin is free");stand(p,l,b,.5,0,-37.5);Hand.on(h,p,door,"the far door, with the platform up");})
            .thenIdle(30).thenExecute(()->{if(PuzzleRooms.at(p)==place)wrong.add("with the platform up the door does not open");h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));}).thenSucceed();
    }

    @GameTest(template="empty",batch="deep_tension_safety",timeoutTicks=2400)
    public static void blockedLoadsDoNotConsumeTurnsAndLivingRidersKeepTheirBodies(GameTestHelper h){
        var f=fixture(h);var l=f.in;var b=f.base(DeepTensionRooms.PLACE);var p=reader(h,f,"deep_wheel");var q=reader(h,f,"deep_rider");Pig[] pig={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the safety fixture's native sections are ready"))
            .thenExecute(()->{
                build(f,b);pig[0]=EntityType.PIG.create(l);h.assertTrue(pig[0]!=null,"the persistent animal exists");pig[0].setPersistenceRequired();pig[0].setNoGravity(true);f.extras.add(pig[0]);
                pig[0].moveTo(b.getX()-4.5,b.getY(),b.getZ()-7.5);h.assertTrue(l.addFreshEntity(pig[0]),"the persistent pig is admitted");
            })
            .thenWaitUntil(()->h.assertTrue(l.getEntitiesOfClass(LivingEntity.class,new AABB(b.offset(DeepTensionRooms.SHAFT)).inflate(.1)).contains(pig[0]),"the animal occupies the shaft"))
            .thenExecute(()->{
                wheel(p,l,b,DeepTensionRooms.ENTRY,1);h.assertTrue(DeepTensionRooms.weight(l)==0,"an occupied shaft keeps the complete mechanism unchanged");
                pig[0].teleportTo(b.getX()+2.5,b.getY(),b.getZ()-5.5);
            })
            .thenWaitUntil(()->h.assertTrue(l.getEntitiesOfClass(LivingEntity.class,new AABB(b.offset(DeepTensionRooms.SHAFT)).inflate(.1)).isEmpty(),"the shaft is clear"))
            .thenExecute(()->{
                wheel(p,l,b,DeepTensionRooms.ENTRY,4);wheel(p,l,b,DeepTensionRooms.MIDDLE,2);wheel(p,l,b,DeepTensionRooms.FAR,1);
                l.setBlock(b.offset(0,-1,-38),Blocks.COBBLESTONE.defaultBlockState(),18);wheel(p,l,b,DeepTensionRooms.FAR,1);
                h.assertTrue(DeepTensionRooms.far(l)==1&&!DeepTensionRooms.raised(l)&&l.getBlockState(b.offset(0,-1,-38)).is(Blocks.COBBLESTONE),"a solid obstruction is retained and the turn is not taken");
                l.setBlock(b.offset(0,-1,-38),Blocks.AIR.defaultBlockState(),18);stand(q,l,b,.5,-2,-37.5);
                pig[0].teleportTo(b.getX()+1.5,b.getY()-2,b.getZ()-37.5);
            })
            .thenWaitUntil(()->h.assertTrue(l.getEntitiesOfClass(LivingEntity.class,new AABB(b.offset(0,-2,-38)).inflate(2)).containsAll(java.util.List.of(q,pig[0])),"both actual riders are indexed"))
            .thenExecute(()->{
                l.setBlock(b.offset(0,1,-38),Blocks.STONE.defaultBlockState(),18);wheel(p,l,b,DeepTensionRooms.FAR,1);
                h.assertTrue(!DeepTensionRooms.raised(l)&&DeepTensionRooms.far(l)==1&&q.getY()==b.getY()-2,"headroom blocks the rise before either rider moves");
                l.setBlock(b.offset(0,1,-38),Blocks.AIR.defaultBlockState(),18);wheel(p,l,b,DeepTensionRooms.FAR,1);
                h.assertTrue(DeepTensionRooms.raised(l)&&Math.abs(q.getY()-b.getY())<.001&&Math.abs(pig[0].getY()-b.getY())<.001&&l.getEntity(pig[0].getUUID())==pig[0],"the reader and animal ride intact, without replacement");
            }).thenSucceed();
    }

    /** A reader's hand on a wheel, that many times, at the pace the wheels take. */
    private static GameTestSequence turns(GameTestHelper h,GameTestSequence seq,ServerPlayer[] p,BlockPos wheel,int turns){
        for(int i=0;i<turns;i++)seq=seq.thenExecute(()->Hand.on(h,p[0],wheel,"the wheel")).thenIdle(6);
        return seq;
    }
    /**
     * 0.4.851: beside the platform the last pit stays open, three blocks down, and its one ladder had stood where the platform comes up. Whoever stepped off it to either side once it was caught at the landing had no way out again
     * but a hand on the far door over the landing's edge, and none at all back to where they had come from. The rooms worked from their entry, on foot and by hand; and into the pit before its platform is up as well.
     */
    @GameTest(template="empty",batch="deep_tension_pit",timeoutTicks=9600)
    public static void whoeverStepsOffTheLastPlatformClimbsOutOfItsPitBeforeAndAfterItRises(GameTestHelper h){
        var f=fixture(h);var l=f.in;var b=f.base(DeepTensionRooms.PLACE);var p=new ServerPlayer[1];
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{
            h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),DeepTensionRooms.PLACE),"the House builds the rooms");f.built.add(DeepTensionRooms.PLACE);
            p[0]=reader(h,f,"cable_pit");p[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()+1.5,180,0);p[0].hasChangedDimension();p[0].setDeltaMovement(Vec3.ZERO);
        });
        seq=turns(h,Afoot.walk(h,seq,"to the first wheel",()->new Afoot(p[0],b).to(.5,0,-2.5).to(-2.5,0,-2.5)),p,b.offset(DeepTensionRooms.ENTRY),4);
        seq=turns(h,Afoot.walk(h,seq,"to the middle wheel",()->new Afoot(p[0],b).to(.5,0,-2.5).to(.5,0,-18.5).to(-2.5,0,-18.5)),p,b.offset(DeepTensionRooms.MIDDLE),2);
        seq=Afoot.walk(h,seq,"through the held door",()->new Afoot(p[0],b).to(.5,0,-18.5).to(.5,0,-32.5));
        for(double x:new double[]{-3.5,3.5})seq=Afoot.walk(h,seq,"into the pit at "+x+" while its platform is down, and out",()->new Afoot(p[0],b).to(x,0,-32.5).to(x,-3,-35.5).find(.5,0,-32.5));
        seq=turns(h,Afoot.walk(h,seq,"to the last wheel",()->new Afoot(p[0],b).to(-2.5,0,-31.5)),p,b.offset(DeepTensionRooms.FAR),2).thenExecute(()->h.assertTrue(DeepTensionRooms.raised(l),"the last pin is free"));
        for(double x:new double[]{-3.5,3.5}){
            seq=Afoot.walk(h,seq,"off the raised platform at "+x+", and out of its pit",()->new Afoot(p[0],b).to(.5,0,-32.5).to(.5,0,-35.5).to(x,-3,-35.5).find(.5,0,-32.5));
            double beside=x<0?-.5:1.5;
            seq=Afoot.walk(h,seq,"off the far landing at "+x+", and out of the pit",()->new Afoot(p[0],b).to(beside,0,-32.5).to(beside,0,-38.5).to(x,0,-38.5).to(x,-3,-36.5).find(.5,0,-32.5));
        }
        seq=Afoot.walk(h,seq,"over it to the far door",()->new Afoot(p[0],b).to(.5,0,-37.5)).thenExecute(()->h.assertTrue(Hand.reaches(p[0],b.offset(PuzzleRooms.farDoor(DeepTensionRooms.PLACE))),"their hand is on the far door"));
        Afoot.walk(h,seq,"and back to the entry",()->new Afoot(p[0],b).to(.5,0,-1.5))
            .thenExecute(()->h.assertTrue(HatchTests.getsOut(p[0],Vec3.atBottomCenterOf(b.offset(-2,DeepTensionRooms.DOWN,DeepTensionRooms.PIT_NEAR)),b.getY(),Direction.SOUTH,false),"the game itself lets them up the ladder and out on the landing")).thenSucceed();
    }
    /** How many springs reach from the platform's deck down to the pit's floor; whatever of one ends in the air fails. */
    private static int springs(GameTestHelper h,ServerLevel l,BlockPos b,int deck){
        int whole=0;
        for(int x=-1;x<=1;x++)for(int z=DeepTensionRooms.PIT_FAR;z<=DeepTensionRooms.PIT_NEAR;z++){
            var at=b.offset(x,deck,z);var top=l.getBlockState(at);h.assertTrue(TensionBlock.is(top,TensionBlock.Kind.PLATFORM)&&TensionBlock.stage(top)!=TensionBlock.SPRING&&TensionBlock.stage(top)!=TensionBlock.FOOT,"the deck has no hole in it: "+x+", "+z+" "+top);
            int stage=TensionBlock.stage(top);boolean spring=stage!=TensionBlock.DECK;
            while(stage==TensionBlock.DRAWN||stage==TensionBlock.SPRING){at=at.below();stage=TensionBlock.stage(l.getBlockState(at));h.assertTrue(stage==TensionBlock.SPRING||stage==TensionBlock.FOOT,"the spring under "+x+", "+z+" goes on at "+at.subtract(b).toShortString()+": "+l.getBlockState(at));}
            if(spring){h.assertTrue(l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP)&&at.getY()-b.getY()==DeepTensionRooms.DOWN,"it stands on the floor of the pit: "+at.subtract(b).toShortString());whole++;}
            for(var y=at.below();y.getY()>=b.getY()+DeepTensionRooms.DOWN;y=y.below())h.assertTrue(l.getBlockState(y).isAir(),"nothing hangs under it at "+y.subtract(b).toShortString()+": "+l.getBlockState(y));
        }
        return whole;
    }
    /** 0.4.851: the platform stands on springs, down in the pit and up at the landing. They had been drawn on the sides of every piece of its deck and had ended in the air half a block below. One raised before then is given them. */
    @GameTest(template="empty",batch="deep_tension_springs",timeoutTicks=2400)
    public static void theLastPlatformStandsOnItsSpringsDownInThePitAndUpAtTheLanding(GameTestHelper h){
        var f=fixture(h);var l=f.in;var b=f.base(DeepTensionRooms.PLACE);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{
            build(f,b);h.assertTrue(springs(h,l,b,DeepTensionRooms.DOWN)==6,"six springs under it down in the pit");
            var p=reader(h,f,"cable_springs");wheel(p,l,b,DeepTensionRooms.ENTRY,4);wheel(p,l,b,DeepTensionRooms.MIDDLE,2);wheel(p,l,b,DeepTensionRooms.FAR,2);h.assertTrue(DeepTensionRooms.raised(l),"the platform is up");
            h.assertTrue(springs(h,l,b,DeepTensionRooms.UP)==6,"and six under it at the landing");
            for(int x=-1;x<=1;x++)for(int z=DeepTensionRooms.PIT_FAR;z<=DeepTensionRooms.PIT_NEAR;z++)for(int y=DeepTensionRooms.DOWN;y<=DeepTensionRooms.UP;y++)
                l.setBlock(b.offset(x,y,z),y==DeepTensionRooms.UP?TensionBlock.of(TensionBlock.Kind.PLATFORM,Direction.NORTH):Blocks.AIR.defaultBlockState(),18);
        }).thenIdle(25).thenExecute(()->h.assertTrue(springs(h,l,b,DeepTensionRooms.UP)==6,"one that was raised before then has them too")).thenSucceed();
    }
    /** A platform that was raised before then has its ladder as soon as somebody is there, and nobody has it put where they stand. */
    @GameTest(template="empty",batch="deep_tension_pit_old",timeoutTicks=4800)
    public static void aPitFromBeforeThenIsGivenItsLadderBesideThePlatform(GameTestHelper h){
        var f=fixture(h);var l=f.in;var b=f.base(DeepTensionRooms.PLACE);var p=new ServerPlayer[1];var foot=b.offset(-2,DeepTensionRooms.DOWN,DeepTensionRooms.PIT_NEAR);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{
            build(f,b);p[0]=reader(h,f,"cable_old_pit");wheel(p[0],l,b,DeepTensionRooms.ENTRY,4);wheel(p[0],l,b,DeepTensionRooms.MIDDLE,2);wheel(p[0],l,b,DeepTensionRooms.FAR,2);h.assertTrue(DeepTensionRooms.raised(l),"the platform is up");
            stand(p[0],l,b,-1.5,-3,-33.5);
            for(int y=0;y<3;y++)l.setBlock(foot.above(y),Blocks.AIR.defaultBlockState(),18);
            l.setBlock(b.offset(-1,-2,DeepTensionRooms.PIT_NEAR),Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.NORTH),18);
        }).thenWaitUntil(()->h.assertTrue(l.getBlockState(foot.above(2)).is(Blocks.LADDER),"the ladder's head is there")).thenIdle(25)
            .thenExecute(()->{h.assertTrue(l.getBlockState(foot).isAir()&&l.getBlockState(foot.above()).isAir(),"but not where they stand");stand(p[0],l,b,-3.5,-3,-35.5);})
            .thenWaitUntil(()->h.assertTrue(l.getBlockState(foot).is(Blocks.LADDER)&&l.getBlockState(foot.above()).is(Blocks.LADDER),"the rest of it once they have stepped aside"));
        Afoot.walk(h,seq,"up it and out",()->new Afoot(p[0],b).find(.5,0,-32.5)).thenSucceed();
    }
    /** 0.4.852: nor does a mark hold down the platform in the last of the three rooms. */
    @GameTest(template="empty",batch="deep_tension_left",timeoutTicks=2400)
    public static void aMarkOnTheLastPlatformDoesNotHoldItDown(GameTestHelper h){
        var f=fixture(h);var l=f.in;var b=f.base(DeepTensionRooms.PLACE);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{
            build(f,b);h.assertTrue(NavigationAids.placeChalk(l,b.offset(0,DeepTensionRooms.DOWN+1,DeepTensionRooms.PIT_NEAR),Direction.UP,Direction.NORTH),"somebody has drawn on the platform down in the pit");
            var p=reader(h,f,"cable_after");wheel(p,l,b,DeepTensionRooms.ENTRY,4);wheel(p,l,b,DeepTensionRooms.MIDDLE,2);wheel(p,l,b,DeepTensionRooms.FAR,2);h.assertTrue(DeepTensionRooms.raised(l),"the platform is up");
        }).thenSucceed();
    }
    @AfterBatch(batch="deep_tension_left") public static void aMarkOnTheLastPlatformDoesNotHoldItDownDone(ServerLevel l){close();}
}
