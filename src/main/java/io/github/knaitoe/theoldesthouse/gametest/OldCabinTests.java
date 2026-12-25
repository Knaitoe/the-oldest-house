package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.832: the old man's cabin (LiteraryCopies, OldMansRoom): whatever a reader's first home was built of, they can walk in to him and out again. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class OldCabinTests {
    private OldCabinTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.OLD_CABIN;
    private static final int QUIET=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** The bed's head stands this far north of where the reader comes in; the home round it. */
    private static final int BED=-16;
    private static LiteraryTests.Fixture active;
    static LiteraryTests.Fixture fixture(GameTestHelper h){close();return active=new LiteraryTests.Fixture(h);}
    static void close(){if(active!=null){active.close();active=null;}}
    /** One home for each of these readers, and the ground its copy is laid on held for it. */
    static List<ServerPlayer> settle(LiteraryTests.Fixture f,List<RoomSnapshot> homes,boolean laid){
        var readers=new ArrayList<ServerPlayer>();var record=new LinkedHashMap<UUID,RoomSnapshot>();
        for(int i=0;i<homes.size();i++){var p=NativeTestPlayers.survival(f.h,"sleeper"+i);p.setNoGravity(true);f.players.add(p);readers.add(p);record.put(p.getUUID(),homes.get(i));f.chunks.hold(f.out,new AABB(address(f,i)).expandTowards(0,0,-24).inflate(12));}
        var server=f.out.getServer();server.overworld().getDataStorage().set("the_oldest_house_literary_copies",LiteraryCopies.load(CopiedHomes.record(record,laid),server.registryAccess()));
        return readers;
    }
    /** Where the copy of this number is laid (LiteraryCopies.address). */
    private static BlockPos address(LiteraryTests.Fixture f,int index){var place=f.base(P);return new BlockPos(place.getX()+4096+256*index,80,place.getZ());}
    static BlockPos stands(ServerPlayer p){return LiteraryCopies.base(p.server,p.getUUID(),P);}
    static boolean allStand(LiteraryTests.Fixture f,List<ServerPlayer> readers){return f.chunks.ready()&&readers.stream().allMatch(p->stands(p)!=null);}
    /** In through the door, as the House brings them. */
    static void arrive(LiteraryTests.Fixture f,ServerPlayer p){
        var b=stands(p);p.teleportTo(f.out,b.getX()+.5,b.getY(),b.getZ()-2.5,180,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);LiteraryVignettes.onArrive(p,P);
    }
    static BoundingBox room(BlockPos b){return new BoundingBox(b.getX()-8,b.getY()-8,b.getZ()-24,b.getX()+7,b.getY()+15,b.getZ());}
    static LiteraryActor oldMan(LiteraryTests.Fixture f,ServerPlayer p){
        var all=f.out.getEntitiesOfClass(LiteraryActor.class,AABB.of(room(stands(p))).inflate(4),a->a.role()==LiteraryActor.OLD_MAN&&a.owner().filter(p.getUUID()::equals).isPresent());
        return all.size()==1?all.getFirst():null;
    }
    static List<BlockPos> lamps(ServerLevel l,BlockPos b){
        var all=new ArrayList<BlockPos>();for(var at:BlockPos.betweenClosed(b.offset(-10,-10,-26),b.offset(9,17,0)))if(ManorBlock.is(l.getBlockState(at),ManorBlock.Kind.SIGNAL_LAMP))all.add(at.immutable());return all;
    }
    /** What keeps this reader from him: nothing, where they can walk up to him, see his lamp from there, and walk out again. */
    static List<String> inTheWay(LiteraryTests.Fixture f,ServerPlayer p){
        var l=f.out;var b=stands(p);var wrong=new ArrayList<String>();var man=oldMan(f,p);if(man==null)return List.of("there is no old man");
        String him="he stands at ["+(man.getX()-b.getX())+","+(man.getY()-b.getY())+","+(man.getZ()-b.getZ())+"]";
        if(!l.noCollision(null,man.getBoundingBox().deflate(.01)))wrong.add(him+", in "+l.getBlockState(man.blockPosition())+" and "+l.getBlockState(man.blockPosition().above()));
        if(l.noCollision(null,man.getBoundingBox().move(0,-.6,0)))wrong.add(him+", with nothing under him");
        if(l.containsAnyLiquid(man.getBoundingBox()))wrong.add(him+", in water or worse");
        var ways=OnFoot.from(l,room(b),b.offset(0,0,-3));if(ways.reached().isEmpty())wrong.add("nobody can stand on the porch");
        var near=ways.reached().stream().filter(s->s.distance(man.getX(),man.getY(),man.getZ())<2.5&&sees(l,s,man.getEyePosition(),null)).toList();
        if(near.isEmpty())wrong.add("nobody gets to him: "+him+", of "+ways.reached().size()+" spots reached the nearest is "+ways.reached().stream().min(Comparator.comparingDouble(s->s.distance(man.getX(),man.getY(),man.getZ()))).map(s->s.from(b)).orElse("none"));
        else if(near.stream().noneMatch(ways.thereAndBack()::contains))wrong.add("nobody who gets to him gets out again: "+him);
        var lamps=lamps(l,b);if(lamps.size()!=1)wrong.add(lamps.size()+" lamps");
        else if(!near.isEmpty()&&near.stream().noneMatch(s->sees(l,s,lamps.getFirst().getCenter(),lamps.getFirst())))wrong.add("his lamp at "+lamps.getFirst().subtract(b).toShortString()+" cannot be seen by whoever stands with him");
        return wrong;
    }
    /** A lamp is seen through a pane; nobody stands with somebody who is behind one. */
    private static boolean sees(ServerLevel l,OnFoot.Spot from,Vec3 to,BlockPos lit){
        var hit=l.clip(new ClipContext(new Vec3(from.x()+.5,from.y()+1.62,from.z()+.5),to,lit==null?ClipContext.Block.COLLIDER:ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||hit.getBlockPos().equals(lit);
    }

    @GameTest(template="empty",batch="old_cabin_ways",timeoutTicks=2400)
    public static void whoeverTheyWereTheyCanWalkInToHimAndOutAgain(GameTestHelper h){
        var f=fixture(h);var kinds=CopiedHomes.Kind.values();var readers=settle(f,Arrays.stream(kinds).map(CopiedHomes::of).toList(),false);
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"every home is laid"))
            .thenExecute(()->readers.forEach(p->arrive(f,p))).thenIdle(12)
            .thenExecute(()->{
                var wrong=new ArrayList<String>();for(int i=0;i<kinds.length;i++)for(var why:inTheWay(f,readers.get(i)))wrong.add(kinds[i]+": "+why);
                h.assertTrue(wrong.isEmpty(),"whoever comes in can walk to him and out again: "+wrong);
                // None of these homes stands higher or lower than the porch: they come in on the level, not over a step of boards built through the room.
                for(int i=0;i<kinds.length;i++){var b=stands(readers.get(i));for(var at:BlockPos.betweenClosed(b.offset(-8,0,-24),b.offset(7,6,-9)))if(ManorBlock.is(f.out.getBlockState(at),ManorBlock.Kind.BOARDS))wrong.add(kinds[i]+" at "+at.subtract(b).toShortString());}
                h.assertTrue(wrong.isEmpty(),"no boards are laid over the floor of a home as high as the porch: "+wrong);
                for(int i=0;i<kinds.length;i++){
                    var b=stands(readers.get(i));var home=CopiedHomes.of(kinds[i]);
                    for(var at:BlockPos.betweenClosed(CopiedHomes.LOW,CopiedHomes.HIGH)){var was=home.stateAt(at);if((was.is(Blocks.GLASS)||was.is(Blocks.GLASS_PANE))&&!f.out.getBlockState(b.offset(at.getX(),at.getY(),at.getZ()+BED)).is(was.getBlock()))wrong.add(kinds[i]+" at "+at.toShortString());}
                }
                h.assertTrue(wrong.isEmpty(),"no window is broken where there is wall beside it: "+wrong);
                // Boards lie wherever the way was opened. Beside it and over it nothing is left that would come in after them.
                for(int i=0;i<kinds.length;i++){
                    var b=stands(readers.get(i));
                    for(var at:BlockPos.betweenClosed(b.offset(-8,-4,-24),b.offset(7,6,-9)))if(ManorBlock.is(f.out.getBlockState(at),ManorBlock.Kind.BOARDS))for(int up=1;up<=2;up++)for(var side:Direction.values()){
                        if(side==Direction.DOWN||side==Direction.UP&&up==1)continue;var by=at.above(up).relative(side);var there=f.out.getBlockState(by);
                        if(!there.getFluidState().isEmpty()||side==Direction.UP&&there.getBlock() instanceof net.minecraft.world.level.block.Fallable)wrong.add(kinds[i]+" at "+by.subtract(b).toShortString()+": "+there.getBlock().getName().getString());
                    }
                }
                h.assertTrue(wrong.isEmpty(),"no water, lava or gravel stands open to the way: "+wrong);
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_ways") public static void waysDone(ServerLevel l){close();}

    /** Whatever comes to hand: walls, water, lava, fences, chests and holes where chance has them. */
    @GameTest(template="empty",batch="old_cabin_chance",timeoutTicks=4800)
    public static void whateverTheHomeIsBuiltOfThereIsAWay(GameTestHelper h){
        var f=fixture(h);var homes=new ArrayList<RoomSnapshot>();for(long n=1;n<=24;n++)homes.add(CopiedHomes.chance(n));var readers=settle(f,homes,false);
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"every home is laid"))
            .thenExecute(()->readers.forEach(p->arrive(f,p))).thenIdle(12)
            .thenExecute(()->{
                var wrong=new ArrayList<String>();for(int i=0;i<homes.size();i++)for(var why:inTheWay(f,readers.get(i)))wrong.add("home "+(i+1)+": "+why);
                h.assertTrue(wrong.isEmpty(),"of "+homes.size()+" homes nobody could have built better, "+wrong.size()+" things are in the way: "+wrong.stream().limit(6).toList());
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_chance") public static void chanceDone(ServerLevel l){close();}

    /** A cottage with a door is come into by its door, and no wall, pane or piece of furniture of it is touched. */
    @GameTest(template="empty",batch="old_cabin_door",timeoutTicks=2400)
    public static void aHomeWithADoorIsComeIntoByItsDoor(GameTestHelper h){
        var f=fixture(h);var home=CopiedHomes.of(CopiedHomes.Kind.COTTAGE);var readers=settle(f,List.of(home),false);var p=readers.getFirst();
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"the cottage is laid")).thenExecute(()->arrive(f,p)).thenIdle(12)
            .thenExecute(()->{
                var b=stands(p);var changed=new ArrayList<String>();
                for(var at:BlockPos.betweenClosed(new BlockPos(-5,0,-6),new BlockPos(5,9,5))){
                    var was=home.stateAt(at);var is=f.out.getBlockState(b.offset(at.getX(),at.getY(),at.getZ()+BED));
                    if(!was.isAir()&&!is.is(was.getBlock())&&!is.is(LiteraryRegistry.FROZEN.get())&&!ManorBlock.is(is,ManorBlock.Kind.SIGNAL_LAMP))changed.add(at.toShortString()+" was "+was+", is "+is);
                }
                h.assertTrue(changed.isEmpty(),"the cottage is as it was: "+changed);
                var man=oldMan(f,p);h.assertTrue(man!=null,"he is in");
                var ways=OnFoot.from(f.out,room(b),b.offset(0,0,-3));var there=ways.reached().stream().filter(s->s.distance(man.getX(),man.getY(),man.getZ())<1.5).findFirst();
                h.assertTrue(there.isPresent(),"they get to him, and that can only be through their own front door");
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_door") public static void doorDone(ServerLevel l){close();}

    /** Sand, gravel and water have nothing under them where the copy ends, and stay where they were all the same. */
    @GameTest(template="empty",batch="old_cabin_still",timeoutTicks=2400)
    public static void whatStoodStillAtHomeStandsStillInTheCopy(GameTestHelper h){
        var f=fixture(h);var home=CopiedHomes.of(CopiedHomes.Kind.BEACH);var readers=settle(f,List.of(home),false);var p=readers.getFirst();
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"the hut is laid")).thenExecute(()->arrive(f,p)).thenIdle(200)
            .thenExecute(()->{
                var b=stands(p);int sand=0,water=0,gone=0,dry=0,spilled=0;
                for(var at:BlockPos.betweenClosed(CopiedHomes.LOW,CopiedHomes.HIGH)){
                    var was=home.stateAt(at);var is=f.out.getBlockState(b.offset(at.getX(),at.getY(),at.getZ()+BED));boolean boards=ManorBlock.is(is,ManorBlock.Kind.BOARDS)||is.is(Blocks.SPRUCE_PLANKS);
                    if(was.is(Blocks.SAND)){sand++;if(!is.is(Blocks.SAND)&&!boards)gone++;}
                    else if(was.is(Blocks.WATER)){water++;if(!is.equals(was)&&!boards)dry++;}
                    else if(!is.getFluidState().isEmpty())spilled++;
                }
                for(var at:BlockPos.betweenClosed(b.offset(-12,-16,-28),b.offset(11,17,3)))if(!room(b).isInside(at)&&!f.out.getFluidState(at).isEmpty())spilled++;
                h.assertTrue(sand>800&&water>100&&gone==0&&dry==0&&spilled==0,"of "+sand+" cells of sand "+gone+" are gone, of "+water+" of water "+dry+" are dry, and "+spilled+" are wet that never were");
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_still") public static void stillDone(ServerLevel l){close();}

    /** Out of an upstairs window, or into a hole that was only ever dug down: wherever they fall to there is a way up again, and its ladder bears them. */
    @GameTest(template="empty",batch="old_cabin_out",timeoutTicks=4800)
    public static void whoeverFallsThereClimbsOut(GameTestHelper h){
        var f=fixture(h);var kinds=CopiedHomes.Kind.values();var homes=new ArrayList<RoomSnapshot>(Arrays.stream(kinds).map(CopiedHomes::of).toList());
        // The last three have a hole no ladder will stand in: there are boards over it.
        long[] chances={1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,28,77,107};for(long n:chances)homes.add(CopiedHomes.chance(n));
        var readers=settle(f,homes,false);var p=readers.get(kinds.length+2);var foot=new BlockPos[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"every home is laid"))
            .thenExecute(()->{
                var wrong=new ArrayList<String>();
                for(int i=0;i<homes.size();i++){
                    var b=stands(readers.get(i));var ways=OnFoot.from(f.out,room(b),b.offset(0,0,-3));var back=ways.thereAndBack();var lost=ways.reached().stream().filter(s->!back.contains(s)).toList();
                    if(!lost.isEmpty())wrong.add((i<kinds.length?kinds[i].name():"home "+chances[i-kinds.length])+": "+lost.size()+" of "+ways.reached().size()+" spots, as "+lost.getFirst().from(b));
                }
                h.assertTrue(wrong.isEmpty(),"nobody gets back from "+wrong);
                // The third of the chance homes hangs in the air: from under it one ladder goes up to the porch.
                var b=stands(p);for(var at:BlockPos.betweenClosed(b.offset(-3,-8,-9),b.offset(3,-8,-9)))if(f.out.getBlockState(at).is(Blocks.LADDER))foot[0]=at.immutable();
                h.assertTrue(foot[0]!=null&&java.util.stream.IntStream.range(0,8).allMatch(y->f.out.getBlockState(foot[0].above(y)).is(Blocks.LADDER)),"a ladder from the floor eight blocks down to the porch: "+(foot[0]==null?"none":foot[0].subtract(b).toShortString()));
                p.teleportTo(f.out,foot[0].getX()+.5,foot[0].getY(),foot[0].getZ()+.5,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);p.setNoGravity(false);
            }).thenIdle(1)
            .thenExecuteFor(140,()->{p.setYRot(f.out.getBlockState(foot[0]).getValue(net.minecraft.world.level.block.LadderBlock.FACING).getOpposite().toYRot());if(p.getY()<stands(p).getY()||!p.onGround())p.travel(new Vec3(0,0,1));})
            .thenExecute(()->h.assertTrue(p.getY()>=stands(p).getY()-.01&&p.onGround(),"they climb it: they are at "+p.position().subtract(Vec3.atLowerCornerOf(stands(p)))+", on the ground "+p.onGround()))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_out") public static void outDone(ServerLevel l){close();}

    /** Nothing in a copied home burns down, whatever lava or a spark sets alight there; the fire on its hearth burns on as it did that night. */
    @GameTest(template="empty",batch="old_cabin_fire",timeoutTicks=2400)
    public static void aCopiedHomeDoesNotBurnAndItsHearthDoesNotGoOut(GameTestHelper h){
        var f=fixture(h);var readers=settle(f,List.of(CopiedHomes.of(CopiedHomes.Kind.COTTAGE)),false);var p=readers.getFirst();
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"the cottage is laid"))
            .thenExecute(()->{
                var l=f.out;var b=stands(p);var spark=b.offset(2,0,BED+1);var hearth=b.offset(-2,0,BED+1);var chance=net.minecraft.util.RandomSource.create(5);
                h.assertTrue(l.getBlockState(spark).isAir()&&l.getBlockState(hearth).isAir()&&l.getBlockState(spark.below()).is(Blocks.OAK_PLANKS),"two bare spots on its floor");
                l.setBlock(hearth.below(),Blocks.NETHERRACK.defaultBlockState(),QUIET);l.setBlock(hearth,Blocks.FIRE.defaultBlockState(),QUIET);l.setBlock(spark,Blocks.FIRE.defaultBlockState(),QUIET);
                for(int i=0;i<40;i++)for(var at:List.of(spark,hearth))if(l.getBlockState(at).is(Blocks.FIRE))l.getBlockState(at).tick(l,at,chance);
                h.assertTrue(l.getBlockState(spark).isAir(),"a fire on the boards goes out");
                h.assertTrue(l.getBlockState(hearth).is(Blocks.FIRE),"the fire on the hearth does not");
                int fires=0;for(var at:BlockPos.betweenClosed(b.offset(-8,-8,-24),b.offset(7,15,-9)))if(l.getBlockState(at).is(Blocks.FIRE))fires++;
                h.assertTrue(fires==1&&l.getBlockState(spark.below()).is(Blocks.OAK_PLANKS),"and nothing else has caught: "+fires+" fires");
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_fire") public static void fireDone(ServerLevel l){close();}

    /** From inside there is nothing to be seen but the wood: no edge of the land, no sky, nowhere to fall. */
    @GameTest(template="empty",batch="old_cabin_shut",timeoutTicks=2400)
    public static void theCabinIsShutAllRound(GameTestHelper h){
        var f=fixture(h);var kinds=List.of(CopiedHomes.Kind.FIELD,CopiedHomes.Kind.UPSTAIRS,CopiedHomes.Kind.BEACH);var readers=settle(f,kinds.stream().map(CopiedHomes::of).toList(),false);
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"every home is laid"))
            .thenExecute(()->{
                var wrong=new ArrayList<String>();
                for(int i=0;i<kinds.size();i++){
                    var b=stands(readers.get(i));var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>(List.of(b.offset(0,1,-3)));seen.add(next.peek());String out=null;
                    while(!next.isEmpty()&&out==null){
                        var at=next.poll();
                        for(var side:Direction.values()){
                            var to=at.relative(side);if(!seen.add(to)||f.out.getBlockState(to).isSolidRender(f.out,to))continue;var rel=to.subtract(b);
                            if(rel.getZ()>=0)continue;if(rel.getX()<-9||rel.getX()>8||rel.getY()<-9||rel.getY()>16||rel.getZ()<-25){out=rel.toShortString();break;}next.add(to);
                        }
                    }
                    if(out!=null)wrong.add(kinds.get(i)+": one looks out at "+out);
                }
                h.assertTrue(wrong.isEmpty(),"the wood has only this shape: "+wrong);
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_shut") public static void shutDone(ServerLevel l){close();}

    /** He has another name each time, and says it to whoever comes up to him, though he was let go with his ground meanwhile. */
    @GameTest(template="empty",batch="old_cabin_names",timeoutTicks=6000)
    public static void heHasAnotherNameEveryTime(GameTestHelper h){
        var f=fixture(h);var readers=settle(f,List.of(CopiedHomes.of(CopiedHomes.Kind.COTTAGE)),false);var p=readers.getFirst();var names=List.of("Elias","Samuel","Joseph");
        var steps=h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"the cottage is laid"));
        for(int i=0;i<names.size();i++){
            int visit=i+1;String name=names.get(i);var who=new UUID[1];
            steps=steps.thenExecute(()->{f.chunks.close();arrive(f,p);})
                .thenWaitUntil(()->{
                    var b=stands(p);IndianLakeRooms.keepLoaded(f.out,b,P);var man=oldMan(f,p);h.assertTrue(man!=null,"visit "+visit+": he is in");
                    p.moveTo(man.getX()-1,man.getY(),man.getZ());p.setDeltaMovement(Vec3.ZERO);p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,man.getEyePosition());who[0]=man.getUUID();
                    h.assertTrue(man.lastSaid().contains("My name is "+name+"."),"visit "+visit+": he says his name, "+name+": \""+man.lastSaid()+"\", and is down as "+f.own(p,P).getString("Name"));
                })
                .thenExecute(()->{
                    LiteraryCopies.nameSpoken(p,name);var own=f.own(p,P);
                    h.assertTrue(own.getInt("Visit")==visit&&own.getInt("Told0506")==visit,"visit "+visit+": his whole name buys the next part: visit "+own.getInt("Visit")+", told "+own.getInt("Told0506"));
                }).thenIdle(1).thenExecute(()->f.leave(p))
                .thenWaitUntil(()->h.assertTrue(f.out.getEntity(who[0])==null,"visit "+visit+": he is let go with his ground"));
        }
        steps.thenExecute(()->h.assertTrue(f.own(p,P).getBoolean("Ready"),"the third part readies the account")).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_names") public static void namesDone(ServerLevel l){close();}

    /** What is typed stands in everybody's chat before he answers it: he had been answering a name nobody had said yet. */
    @GameTest(template="empty",batch="old_cabin_answer",timeoutTicks=4800)
    public static void heAnswersWhatHasBeenSaid(GameTestHelper h){
        var f=fixture(h);var readers=settle(f,List.of(CopiedHomes.of(CopiedHomes.Kind.COTTAGE)),false);var p=readers.getFirst();String answer="You waited for the whole name.";
        h.startSequence().thenWaitUntil(()->h.assertTrue(allStand(f,readers),"the cottage is laid")).thenExecute(()->arrive(f,p)).thenIdle(12)
            .thenExecute(()->{
                NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.ServerChatEvent(p,"Elias",net.minecraft.network.chat.Component.literal("Elias")));
                NativeTestPlayers.flush(p);var early=NativeTestPlayers.messages(p).stream().filter(line->line.contains(answer)).toList();h.assertTrue(early.isEmpty(),"while the name is still on its way into the chat he says nothing to it: "+early);
            }).thenIdle(3).thenExecute(()->{
                NativeTestPlayers.flush(p);var said=NativeTestPlayers.messages(p);h.assertTrue(said.stream().anyMatch(line->line.contains(answer))&&f.own(p,P).getInt("Told0506")==1,"and then he answers it: "+said);
                h.assertTrue(f.own(p,P).getInt("Beat")==1,"whoever read his name off the lamp and never went up to him has been with him too: "+f.own(p,P).getInt("Beat"));
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="old_cabin_answer") public static void answerDone(ServerLevel l){close();}

    /** A copy a version before this one laid is laid again once, as soon as nobody is in it: with a way in, and nothing of the old lamp. */
    @GameTest(template="empty",batch="old_cabin_before",timeoutTicks=4800)
    public static void aCabinOfAnOlderWorldIsLaidAgain(GameTestHelper h){
        var f=fixture(h);var home=CopiedHomes.of(CopiedHomes.Kind.CELL);var b=address(f,0);var out=f.out;var p=new ServerPlayer[1];
        h.startSequence().thenExecute(()->f.chunks.hold(out,new AABB(b).expandTowards(0,0,-24).inflate(12))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"its ground is there"))
            .thenExecute(()->{
                for(var at:BlockPos.betweenClosed(CopiedHomes.LOW,CopiedHomes.HIGH))out.setBlock(b.offset(at.getX(),at.getY(),at.getZ()+BED),still(home.stateAt(at)),QUIET);
                out.setBlock(b.offset(5,2,BED),ManorBlock.of(ManorBlock.Kind.SIGNAL_LAMP,Direction.NORTH,0),QUIET);
                for(var at:BlockPos.betweenClosed(b.offset(-4,-1,-9),b.offset(4,-1,0)))out.setBlock(at,ManorBlock.of(ManorBlock.Kind.BOARDS,Direction.NORTH),QUIET);
                p[0]=settle(f,List.of(home),true).getFirst();arrive(f,p[0]);
            }).thenIdle(160).thenExecute(()->{
                h.assertTrue(b.equals(stands(p[0]))&&lamps(out,b).equals(List.of(b.offset(5,2,BED))),"nothing is moved while somebody is in it: "+lamps(out,b));f.leave(p[0]);
            }).thenWaitUntil(()->h.assertTrue(b.equals(stands(p[0]))&&!ManorBlock.is(out.getBlockState(b.offset(5,2,BED)),ManorBlock.Kind.SIGNAL_LAMP),"it is laid again once they have gone"))
            .thenExecute(()->{var was=home.stateAt(new BlockPos(5,2,0));h.assertTrue(out.getBlockState(b.offset(5,2,BED)).is(was.getBlock()),"where the lamp hung in the rock there is rock again: "+out.getBlockState(b.offset(5,2,BED)));arrive(f,p[0]);})
            .thenIdle(12).thenExecute(()->{var wrong=inTheWay(f,p[0]);h.assertTrue(wrong.isEmpty(),"and they can walk in to him and out again: "+wrong);
                var stand=out.getBlockState(b.offset(LiteraryRooms.SOURCE));h.assertTrue(ReadingStandBlock.is(stand)&&out.getBlockEntity(b.offset(LiteraryRooms.SOURCE)) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity d&&d.hasBook(),"his letter lies on a stool of his, not on a lectern: "+stand);
            }).thenIdle(1).thenSucceed();
    }
    /** A reader's own screen is not told whose copy it is in: it goes by where the House stands, and shows the dark there and not the sky. */
    @GameTest(template="empty",batch="old_cabin_screen",timeoutTicks=200)
    public static void aReadersScreenKnowsACopiedHomeFromTheStoriesRoundIt(GameTestHelper h){
        var origin=new BlockPos(57000,80,57000);var wrong=new ArrayList<String>();
        for(var place:List.of(P,LabyrinthPlace.FAMILY_COPY))for(int index:new int[]{0,1,6}){
            var home=LabyrinthPlaces.base(origin,place);var b=new BlockPos(home.getX()+4096+256*index,80,home.getZ());int half=place==P?8:32,deep=place==P?24:77;
            for(var at:List.of(b,b.offset(0,0,5),b.offset(-half,-8,-deep),b.offset(half,15,-deep),b.offset(half,0,-9)))if(LiteraryCopies.about(origin,at)!=place)wrong.add(place+" "+index+" at "+at.subtract(b).toShortString()+": "+LiteraryCopies.about(origin,at));
        }
        for(var place:LabyrinthPlace.values()){
            var bounds=place.room()==null||place.slot()<0?null:LabyrinthPlaces.placeBounds(origin,place);if(bounds==null)continue;
            for(var at:List.of(new BlockPos(bounds.minX(),bounds.minY(),bounds.minZ()),new BlockPos(bounds.maxX(),bounds.maxY(),bounds.maxZ()),new BlockPos(bounds.getCenter())))if(LiteraryCopies.about(origin,at)!=null)wrong.add(place+" is taken for "+LiteraryCopies.about(origin,at));
        }
        h.assertTrue(wrong.isEmpty(),"every copied home and nothing else: "+wrong);h.succeed();
    }

    private static BlockState still(BlockState s){return LiteraryFrozenBlock.freezes(s)?Blocks.AIR.defaultBlockState():s;}
    @AfterBatch(batch="old_cabin_before") public static void beforeDone(ServerLevel l){close();}
}
