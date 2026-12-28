package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.opening.OpeningSequence;
import java.util.HashMap;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Two real private rooms, staggered fades, a saved common apron and distinct original continuations. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class YardReturnTests {
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="yard_return") public static void done(ServerLevel l){HouseReadSites.clear();if(active!=null){active.close();active=null;}}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos b){p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()+.5,180,0);p.setNoGravity(true);p.hasChangedDimension();}
    private static void ready(ServerPlayer p,LabyrinthData.Door from,LabyrinthPlace next){
        var d=LabyrinthData.get(p.server);var own=HouseReadSites.state(p.server,p.getUUID());var v=own.getCompound("kitchen");
        v.putBoolean("Entered",true);v.putBoolean("Here",true);v.putBoolean("Hung",true);v.putString("SourceDoor",from.id);v.putString("NextPlace",next.id());own.put("kitchen",v);own.putString("Active","kitchen");d.setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
    }
    private static boolean kitchensReady(ServerPlayer p,ServerPlayer q){boolean first=HouseReadSites.prepare(p,HouseReadSites.Room.KITCHEN)!=null,second=HouseReadSites.prepare(q,HouseReadSites.Room.KITCHEN)!=null;if(!first||!second)java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);return first&&second;}
    private static boolean arrived(ServerPlayer p,BlockPos origin){return HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p)&&LabyrinthPlaces.placeAt(origin,p.blockPosition())==YardReturns.PLACE&&p.level().dimension().equals(NovelRooms.dimension(YardReturns.PLACE));}

    @GameTest(template="empty",batch="yard_return",timeoutTicks=3600)
    public static void separatePrivateReturnsMeetOnOneSavedApronWithoutSharingProgressOrChangingTheirWaysOn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(YardReturns.PLACE);var a=LabyrinthPlaces.slotBounds(f.origin,YardReturns.PLACE);
        f.chunks.hold(f.out,new AABB(a.minX(),a.minY(),a.minZ(),a.maxX()+1,a.maxY()+1,a.maxZ()+1));
        var p=NativeTestPlayers.survival(h,"first_return");var q=NativeTestPlayers.survival(h,"late_return");f.players.add(p);f.players.add(q);OpeningSequence.state(p).markEntered();OpeningSequence.state(q).markEntered();
        var source=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(source).inflate(8));
        var from=new LabyrinthData.Door("native/yard/source",f.in.dimension(),source,Direction.SOUTH,LabyrinthData.DEALT,false);
        h.onEachTick(()->{for(var reader:java.util.List.of(p,q))if(LabyrinthDoors.isBusy(reader))HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(reader));});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the shared apron and source are resident"))
            .thenExecute(()->{
                YardRooms.build(f.out,b,YardReturns.PLACE);LabyrinthBuilder.registerDoors(f.data(),YardReturns.PLACE,b);f.data().putDoor(from);
                NovelRooms.door(f.in,source,Direction.SOUTH,Blocks.OAK_DOOR,false);stand(p,f.in,source.relative(Direction.SOUTH,2));stand(q,f.in,source.relative(Direction.SOUTH,3));
                f.data().deal(p.getUUID(),from,LabyrinthPlace.GRAY_CORRIDOR.id(),false);f.data().deal(q.getUUID(),from,LabyrinthPlace.STRAIGHT_HALL.id(),false);
                YardReturns.reserve(p,from);HouseReadSites.prepare(p,HouseReadSites.Room.KITCHEN);HouseReadSites.prepare(q,HouseReadSites.Room.KITCHEN);
                for(var reader:java.util.List.of(p,q))f.chunks.hold(f.in,HouseReadRooms.bounds(HouseReadSites.base(reader.server,reader.getUUID(),HouseReadSites.Room.KITCHEN),HouseReadSites.Room.KITCHEN).inflate(2));
            })
            .thenWaitUntil(()->h.assertTrue(kitchensReady(p,q),"both original private kitchens finish"))
            .thenExecute(()->{
                ready(p,from,LabyrinthPlace.GRAY_CORRIDOR);stand(p,f.in,HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.KITCHEN));
                // The late reader joins the saved reservation after the first has already gone behind a private door.
                YardReturns.reserve(q,from);ready(q,from,LabyrinthPlace.STRAIGHT_HALL);stand(q,f.in,HouseReadSites.base(q.server,q.getUUID(),HouseReadSites.Room.KITCHEN));
                h.assertTrue(YardReturns.departQuiet(p,from,LabyrinthPlace.GRAY_CORRIDOR),"the finished private room uses the common return");
            })
            .thenWaitUntil(()->h.assertTrue(arrived(p,f.origin),"the first reader reaches the actual apron while the friend is still private"))
            .thenExecute(()->{
                h.assertTrue(HouseReadSites.inside(q)==HouseReadSites.Room.KITCHEN,"waiting outside does not complete or move the other private room");
                var loaded=LabyrinthData.FACTORY.deserializer().apply(f.data().save(new CompoundTag(),f.in.registryAccess()),f.in.registryAccess());
                f.in.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);
                h.assertTrue(YardReturns.departQuiet(q,from,LabyrinthPlace.STRAIGHT_HALL),"a delayed arrival retains its reservation after saved-data reload");
            })
            .thenWaitUntil(()->h.assertTrue(arrived(q,f.origin),"the late reader emerges onto the same shared apron"))
            .thenExecute(()->{
                var d=f.data();var left=YardReturns.entry(p,YardReturns.PLACE);var right=YardReturns.entry(q,YardReturns.PLACE);var exit=d.door(YardReturns.PLACE.id()+"/exit");
                h.assertTrue(left!=null&&right!=null&&!left.lower.equals(right.lower)&&p.distanceToSqr(left.lower.getCenter())<25&&q.distanceToSqr(right.lower.getCenter())<25,"separate visible doors show where the two readers came from");
                h.assertTrue(d.deal(p.getUUID(),exit).place().equals(LabyrinthPlace.GRAY_CORRIDOR.id())&&d.deal(q.getUUID(),exit).place().equals(LabyrinthPlace.STRAIGHT_HALL.id()),"the far gate retains each reader's original dealt continuation");
                h.assertTrue(d.deal(p.getUUID(),from).place().equals(LabyrinthPlace.GRAY_CORRIDOR.id())&&d.deal(q.getUUID(),from).place().equals(LabyrinthPlace.STRAIGHT_HALL.id()),"neither original source discovery was overwritten");
                h.assertTrue(d.peekReturn(p.getUUID()).pos().equals(Vec3.atBottomCenterOf(from.lower))&&d.peekReturn(q.getUUID()).pos().equals(Vec3.atBottomCenterOf(from.lower)),"both personal ways back retain their original source");
                h.assertTrue(WitnessAccount.count(d,p.getUUID())==0&&WitnessAccount.count(d,q.getUUID())==0,"meeting on the gravel grants neither reader another story's credit");
                h.assertTrue(f.out.getEntity(p.getUUID())==p&&f.out.getEntity(q.getUUID())==q,"the original two readers meet, without substitutes");
            }).thenSucceed();
    }

    /**
     * 0.4.851: each reader comes out by a door of their own, and that door is their way back. It had stood behind the front of the house, with boards right behind it too, so that neither of them
     * could even take hold of it. The case above asks the records. Here the House builds the apron, and both turn round and go home on their own feet.
     */
    @GameTest(template="empty",batch="yard_back",timeoutTicks=4800)
    public static void bothReadersGoBackByTheDoorsTheyCameOutOf(GameTestHelper h){outAndBack(h,"yard_back",(l,b)->{},(l,b)->{});}
    @AfterBatch(batch="yard_back") public static void backDone(ServerLevel l){done(l);}

    /** An apron as those before had it, built and come out onto: the front whole across all three doors, boards and cedars behind them, and pieces of the front over the cedars beside the house. */
    @GameTest(template="empty",batch="yard_standing",timeoutTicks=4800)
    public static void anApronThatStandsIsOpenedForWhoeverComesOutOntoIt(GameTestHelper h){
        var today=new HashMap<BlockPos,BlockState>();var boards=PuzzleRegistry.yardMaterial("clapboard").defaultBlockState();
        outAndBack(h,"yard_standing",(l,b)->{
            for(var at:house(b))today.put(at.immutable(),l.getBlockState(at));
            for(var at:BlockPos.betweenClosed(b.offset(-9,0,0),b.offset(9,8,0)))l.setBlock(at,boards,2);
            for(int x:new int[]{-6,-5,-1,0,1,5,6})for(int y=-1;y<=2;y++)for(int z=2;z<=5;z++)
                l.setBlock(b.offset(x,y,z),(z==5?Blocks.AIR:y<0?Blocks.GRASS_BLOCK:z==2?boards.getBlock():Blocks.SPRUCE_LEAVES).defaultBlockState(),2);
            for(int x:new int[]{-6,6})l.setBlock(b.offset(x+1,2,-1),Blocks.AIR.defaultBlockState(),2);
            int hang=0;for(int x=11;x<=16;x++)for(int side:new int[]{-1,1})for(int y=x<16?6:9;y<=9;y++){var at=b.offset(side*x,y,0);if(!l.getBlockState(at).isAir())continue;l.setBlock(at,y==9?Blocks.DARK_OAK_SLAB.defaultBlockState():boards,2);hang++;}
            h.assertTrue(hang>8,"there is room over the cedars for the boards that had hung there: "+hang);
        },(l,b)->{for(var at:house(b)){var now=l.getBlockState(at);var then=today.get(at);if(!(now.getBlock() instanceof DoorBlock||now.getBlock() instanceof LeavesBlock))h.assertTrue(now==then,"it is as one built today, but at "+at.subtract(b).toShortString()+" "+now+" for "+then);else h.assertTrue(then.is(now.getBlock()),"it is as one built today, but at "+at.subtract(b).toShortString()+" "+now+" for "+then);}});
    }
    @AfterBatch(batch="yard_standing") public static void standingDone(ServerLevel l){done(l);}
    private static Iterable<BlockPos> house(BlockPos b){return BlockPos.betweenClosed(b.offset(-17,-1,-1),b.offset(17,10,5));}

    /**
     * 0.4.851: and when they go home together. Whoever goes in first leaves the door open for the friend behind them, who has then gone past the front of the house, and so past the line of their own door too, six blocks
     * along it on the other side of the middle one. They had come back as far to the side of the door they once went in by: twelve blocks, and in some halls that is outside the House.
     */
    @GameTest(template="empty",batch="yard_together",timeoutTicks=3600)
    public static void whoeverFollowsAFriendInAtTheFriendsDoorComesBackToTheirOwn(GameTestHelper h){
        var two=new java.util.ArrayList<ServerPlayer>();var seq=out(h,"yard_together",(l,b)->{},two);var f=active;var b=f.base(YardReturns.PLACE);var source=Vec3.atBottomCenterOf(f.origin.offset(0,0,-5));
        BlockPos[] door={null};var wrong=new java.util.ArrayList<String>();
        seq=seq.thenExecute(()->{door[0]=YardReturns.entry(two.get(0),YardReturns.PLACE).lower;var friend=two.get(1);h.assertTrue(!door[0].equals(YardReturns.entry(friend,YardReturns.PLACE).lower),"a door each");
            friend.teleportTo(f.out,door[0].getX()+.5,b.getY(),b.getZ()-.9,0,0);Hand.on(h,two.get(0),door[0],"the door they came out of");h.assertTrue(f.out.getBlockState(door[0]).getValue(DoorBlock.OPEN),"it opens to them");});
        for(int i=0;i<2;i++){
            var p=two.get(i);boolean friend=i==1;
            seq=Afoot.walk(h,seq,friend?"in behind them at the same door":"in at their own door",()->{double x=door[0].getX()-b.getX()+.5;return new Afoot(p,b).to(x,0,-.4).to(x,0,1.5).to(x,0,2.45);})
                .thenWaitUntil(()->h.assertTrue(p.serverLevel()==f.in&&!LabyrinthDoors.isBusy(p),"it takes them back"))
                .thenExecute(()->{var at=p.position().subtract(source);if(Math.abs(at.x)>.5||Math.abs(at.z)>2)wrong.add((friend?"the friend":"the first of them")+" comes back "+at+" from the door they had gone in by");
                    if(!friend&&!f.out.getBlockState(door[0]).getValue(DoorBlock.OPEN))wrong.add("the door is shut on whoever is right behind");});
        }
        seq.thenExecute(()->{for(int x:new int[]{-6,0,6}){var s=f.out.getBlockState(b.offset(x,0,1));if(!(s.getBlock() instanceof DoorBlock)||s.getValue(DoorBlock.OPEN))wrong.add("the door at "+x+" is left open behind them");}
            h.assertTrue(wrong.isEmpty(),wrong.toString());}).thenSucceed();
    }
    @AfterBatch(batch="yard_together") public static void togetherDone(ServerLevel l){done(l);}

    /**
     * 0.4.851: a lost connection, or a server that stops, sets whoever stood in a doorway down there again, and the House has forgotten which way they were going. Behind any other door lie blocks enough of the hall they
     * came from to walk off into, and that takes them home. Behind these there are three, up to the boards.
     */
    @GameTest(template="empty",batch="yard_stopped",timeoutTicks=3600)
    public static void whoeverIsBackInTheirOwnDoorwayWalksOnInAndIsHome(GameTestHelper h){backInTheDoorway(h,"yard_stopped",0);}
    @AfterBatch(batch="yard_stopped") public static void stoppedDone(ServerLevel l){done(l);}
    /** And in the doorway of a friend who has gone home meanwhile: that door is shut now, and from inside a hand only ever shuts it, so they have no other way out of there. */
    @GameTest(template="empty",batch="yard_shut_in",timeoutTicks=3600)
    public static void whoeverIsBackBehindAFriendsShutDoorWalksOnInAndIsHome(GameTestHelper h){backInTheDoorway(h,"yard_shut_in",1);}
    @AfterBatch(batch="yard_shut_in") public static void shutInDone(ServerLevel l){done(l);}
    private static void backInTheDoorway(GameTestHelper h,String who,int lost){
        var two=new java.util.ArrayList<ServerPlayer>();var seq=out(h,who,(l,b)->{},two);var f=active;var b=f.base(YardReturns.PLACE);var source=Vec3.atBottomCenterOf(f.origin.offset(0,0,-5));
        LabyrinthData.Door[] door={null};java.util.UUID[] id={null};Vec3[] stood={null};java.util.function.DoubleSupplier x=()->door[0].lower.getX()-b.getX()+.5;
        seq=seq.thenExecute(()->{door[0]=YardReturns.entry(two.get(0),YardReturns.PLACE);if(lost==1)two.get(1).teleportTo(f.out,b.getX()+x.getAsDouble(),b.getY(),b.getZ()-.9,0,0);Hand.on(h,two.get(0),door[0].lower,"the door the first of them came out of");});
        seq=Afoot.walk(h,seq,"into the doorway",()->new Afoot(two.get(lost),b).to(x.getAsDouble(),0,-.4).to(x.getAsDouble(),0,1.9))
            .thenExecute(()->{var p=two.remove(lost);id[0]=p.getUUID();stood[0]=p.position();h.assertTrue(p.serverLevel()==f.out&&!LabyrinthDoors.isBusy(p),"they stand in the doorway");f.players.remove(p);NativeTestPlayers.remove(p);}).thenIdle(5);
        if(lost==1)seq=Afoot.walk(h,seq,"the first of them goes home",()->new Afoot(two.get(0),b).to(x.getAsDouble(),0,-.4).to(x.getAsDouble(),0,1.5).to(x.getAsDouble(),0,2.45))
            .thenWaitUntil(()->h.assertTrue(two.get(0).serverLevel()==f.in&&!LabyrinthDoors.isBusy(two.get(0)),"it takes them home"))
            .thenExecute(()->h.assertTrue(!f.out.getBlockState(door[0].lower).getValue(DoorBlock.OPEN),"and shuts behind them"));
        seq=seq.thenExecute(()->{var p=NativeTestPlayers.survival(h,who+(lost==0?"_one":"_two"),id[0]);f.players.add(p);two.add(lost,p);}).thenIdle(5)
            .thenExecute(()->{var p=two.get(lost);h.assertTrue(p.serverLevel()==f.out&&p.position().distanceTo(stood[0])<.1&&YardReturns.mayReturn(p,door[0])==(lost==0),"they are back where they stood: "+p.position()+" "+stood[0]);});
        Afoot.walk(h,seq,"on in, up to the boards",()->new Afoot(two.get(lost),b).to(x.getAsDouble(),0,4.05))
            .thenWaitUntil(()->h.assertTrue(two.get(lost).serverLevel()==f.in&&!LabyrinthDoors.isBusy(two.get(lost)),"it takes them home, and they do not stand there between the door and the boards"))
            .thenExecute(()->{var at=two.get(lost).position().subtract(source);h.assertTrue(Math.abs(at.x)<.5&&Math.abs(at.z)<3,"before the door they had gone in by: "+at);
                h.assertTrue(!f.out.getBlockState(door[0].lower).getValue(DoorBlock.OPEN),"the door is shut behind them");}).thenSucceed();
    }
    /** Two who go in at one door in the same moment: each had held it open for the other, and it had stayed so. */
    @GameTest(template="empty",batch="yard_abreast",timeoutTicks=3600)
    public static void twoWhoGoHomeInTheSameMomentLeaveTheDoorShut(GameTestHelper h){
        var two=new java.util.ArrayList<ServerPlayer>();var seq=out(h,"yard_abreast",(l,b)->{},two);var f=active;var b=f.base(YardReturns.PLACE);BlockPos[] door={null};
        seq.thenExecute(()->{door[0]=YardReturns.entry(two.get(0),YardReturns.PLACE).lower;Hand.on(h,two.get(0),door[0],"the door the first of them came out of");
                for(var p:two)p.teleportTo(f.out,door[0].getX()+.5,b.getY(),b.getZ()+.1,0,0);})
            .thenIdle(2).thenExecute(()->{for(var p:two)p.setPos(door[0].getX()+.5,b.getY(),b.getZ()+2.45);})
            .thenWaitUntil(()->{for(var p:two)h.assertTrue(p.serverLevel()==f.in&&!LabyrinthDoors.isBusy(p),"it takes them both home");})
            .thenExecute(()->h.assertTrue(!f.out.getBlockState(door[0]).getValue(DoorBlock.OPEN),"the door is shut behind the two of them")).thenSucceed();
    }
    @AfterBatch(batch="yard_abreast") public static void abreastDone(ServerLevel l){done(l);}

    private static void outAndBack(GameTestHelper h,String who,BiConsumer<ServerLevel,BlockPos> before,BiConsumer<ServerLevel,BlockPos> after){
        var two=new java.util.ArrayList<ServerPlayer>();var seq=out(h,who,before,two);var f=active;var b=f.base(YardReturns.PLACE);var source=f.origin.offset(0,0,-5);
        for(var p:two){
            seq=seq.thenExecute(()->{
                var mine=YardReturns.entry(p,YardReturns.PLACE);h.assertTrue(mine!=null&&!mine.id.equals(YardReturns.PLACE.entryDoorId()),"a door of their own: "+mine);
                Hand.on(h,p,mine.lower,"the door they came out of ("+mine.id+")");h.assertTrue(f.out.getBlockState(mine.lower).getValue(DoorBlock.OPEN),"it opens to them");
            });
            seq=Afoot.walk(h,seq,"back in at their own door",()->{double x=YardReturns.entry(p,YardReturns.PLACE).lower.getX()-b.getX()+.5;return new Afoot(p,b).to(x,0,-.4).to(x,0,1.5).to(x,0,2.45);})
                .thenWaitUntil(()->h.assertTrue(p.serverLevel()==f.in&&!LabyrinthDoors.isBusy(p)&&p.position().distanceTo(Vec3.atBottomCenterOf(source))<4,"they are back before the door they had gone in by: "+p.position().subtract(Vec3.atBottomCenterOf(source))));
        }
        seq.thenExecute(()->{for(int y=0;y<2;y++)h.assertTrue(f.out.getBlockState(b.above(y)).isAir(),"the middle doorway is as open as before they came: "+f.out.getBlockState(b.above(y)));
            for(int x:new int[]{-5,1,7}){var wrong=YardLights.held(f.out,b.offset(x,2,-1));h.assertTrue(wrong==null,"the bulb beside each door hangs on the front: "+x+" "+wrong);}
            after.accept(f.out,b);}).thenSucceed();
    }
    /** Two readers go in at one door, each to a quiet room of their own, and come out onto the apron by a door each. */
    private static GameTestSequence out(GameTestHelper h,String who,BiConsumer<ServerLevel,BlockPos> before,java.util.List<ServerPlayer> two){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(YardReturns.PLACE);var source=f.origin.offset(0,0,-5);var next=java.util.List.of(LabyrinthPlace.GRAY_CORRIDOR,LabyrinthPlace.STRAIGHT_HALL);
        for(var g:LabyrinthBuilder.ground(f.origin,YardReturns.PLACE))f.chunks.hold(f.out,new AABB(g[0],b.getY(),g[2],g[1]+1,b.getY()+1,g[3]+1));f.chunks.hold(f.in,new AABB(source).inflate(12));
        var from=new LabyrinthData.Door("native/yard/source",f.in.dimension(),source,Direction.SOUTH,LabyrinthData.DEALT,false);
        two.add(NativeTestPlayers.survival(h,who+"_one"));two.add(NativeTestPlayers.survival(h,who+"_two"));for(var p:two){f.players.add(p);OpeningSequence.state(p).markEntered();}
        h.onEachTick(()->{for(var p:two)if(LabyrinthDoors.isBusy(p)||p.serverLevel()==f.out)HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(p));});
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the shared apron and source are resident")).thenExecute(()->{
            h.assertTrue(LabyrinthBuilder.buildOne(f.out.getServer(),YardReturns.PLACE),"the House builds the apron");f.built.add(YardReturns.PLACE);before.accept(f.out,b);
            f.data().putDoor(from);NovelRooms.door(f.in,source,Direction.SOUTH,Blocks.OAK_DOOR,false);
            for(int i=0;i<2;i++){stand(two.get(i),f.in,source.relative(Direction.SOUTH,2+i));f.data().deal(two.get(i).getUUID(),from,next.get(i).id(),false);}
            for(var p:two){YardReturns.reserve(p,from);HouseReadSites.prepare(p,HouseReadSites.Room.KITCHEN);f.chunks.hold(f.in,HouseReadRooms.bounds(HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.KITCHEN),HouseReadSites.Room.KITCHEN).inflate(2));}
        }).thenWaitUntil(()->h.assertTrue(kitchensReady(two.get(0),two.get(1)),"both original private kitchens finish"));
        for(int i=0;i<2;i++){
            var p=two.get(i);var on=next.get(i);
            seq=seq.thenExecute(()->{ready(p,from,on);stand(p,f.in,HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.KITCHEN));h.assertTrue(YardReturns.departQuiet(p,from,on),"the finished private room uses the common return");})
                .thenWaitUntil(()->h.assertTrue(arrived(p,f.origin),"they come out onto the apron")).thenIdle(20);
        }
        return seq;
    }
}
