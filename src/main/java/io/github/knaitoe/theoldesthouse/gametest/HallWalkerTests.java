package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers.Danger;
import io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers.Who;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.820, the House's own people in its corridors (HallWalkers, HollowayHalls; docs/HALL_WALKERS_0_4_820.md): who is met from
 * which depth; Johnny lighting a reader to their way on and standing by it, a help on his own record; Johnny in the doorway for a
 * reader past twenty, pushing back once and giving way the second time; Holloway wanting hands, then warning of the reader's own
 * dangerous doors for them alone, and a thief who ran from him getting a bolt and nothing else; one man each, seen alike by everyone;
 * the Mother likelier in the dark halls' corridors.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HallWalkerTests {
    private HallWalkerTests(){}
    private static final LabyrinthPlace HALL=LabyrinthPlace.STRAIGHT_HALL;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();HallWalkers.clearAll();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){HallWalkers.clearAll();if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="hall_walkers_who") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_help") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_doorway") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_holloway") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_opens") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_corner") public static void done5(ServerLevel l){close();}
    // A batch of its own: the cases of one batch run at once, and these all stand in the one hall with the one man.
    @AfterBatch(batch="hall_walkers_hearing") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_unseen") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="hall_walkers_shove") public static void done8(ServerLevel l){close();}

    private static void deep(LiteraryTests.Fixture f,ServerPlayer p,int depth){for(int i=0;i<depth;i++)f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));}
    private static List<LabyrinthData.Door> doors(LiteraryTests.Fixture f){
        var out=new ArrayList<LabyrinthData.Door>();for(var spec:HALL.doors()){var d=f.data().door(HALL.doorId(spec));if(d!=null&&LabyrinthData.DEALT.equals(d.destination))out.add(d);}return out;
    }
    /** Every door of the hall dealt to this reader: the first to {@code first}, the rest to plain corridors. */
    private static void deal(LiteraryTests.Fixture f,ServerPlayer p,String first){var ds=doors(f);for(int i=0;i<ds.size();i++)f.data().deal(p.getUUID(),ds.get(i),i==0?first:LabyrinthPlace.GRAY_CORRIDOR.id(),false);}
    /** In the hall, near its south end, facing its end wall: the length of it is behind them. */
    private static void stand(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(HALL);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-2.5,0,0);p.setYHeadRot(0);p.setXRot(0);p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var b=f.base(HALL);var room=HALL.room();
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(f.in,new AABB(b.getX()+room.minX()-2,b.getY()+room.minY(),b.getZ()+room.minZ()-2,b.getX()+room.maxX()+3,b.getY()+room.maxY()+1,b.getZ()+room.maxZ()+3)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{LabyrinthHalls.build(f.in,b,HALL);LabyrinthBuilder.registerDoors(f.data(),HALL,b);h.assertTrue(!doors(f).isEmpty(),"the hall has a dealt door");})).thenSucceed();
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);stand(f,p);return p;}
    private static void ticks(int n){for(int i=0;i<n;i++)HallWalkers.tickAll(active.in.getServer());}

    /** Who is met from which depth, what Holloway warns of, and the Mother's likelier corridors from the dark halls on. */
    @GameTest(template="empty",batch="hall_walkers_who",timeoutTicks=200)
    public static void whoIsMetFromWhichDepthAndWhatIsWarnedOf(GameTestHelper h){
        h.assertTrue(HallWalkers.who(2).isEmpty()&&HallWalkers.who(3).equals(EnumSet.of(Who.TRUANT))&&HallWalkers.who(11).equals(EnumSet.of(Who.TRUANT)),"Johnny from the third hall, alone until the deep halls");
        h.assertTrue(HallWalkers.who(12).equals(EnumSet.allOf(Who.class))&&HallWalkers.who(30).equals(EnumSet.allOf(Who.class)),"Holloway from the deep halls, and Johnny throughout");
        h.assertTrue(HallWalkers.danger(LabyrinthPlace.FLOODED_PASSAGE)==Danger.WATER&&HallWalkers.danger(LabyrinthPlace.BENT_CISTERN)==Danger.WATER&&HallWalkers.danger(LabyrinthPlace.LIGHT_SINK)==Danger.DARK
                &&HallWalkers.danger(LabyrinthPlace.DARK_LONG)==Danger.DARK&&HallWalkers.danger(LabyrinthPlace.STEAM_WALK)==Danger.STEAM,"trials and the dark halls are warned of, by what is in them");
        h.assertTrue(HallWalkers.danger(LabyrinthPlace.STRAIGHT_HALL)==null&&HallWalkers.danger(LabyrinthPlace.GRAY_CORRIDOR)==null&&HallWalkers.danger(null)==null,"a plain corridor is not");
        for(var d:Danger.values()){var line=HollowayHallTexts.door("on your left",false,d);h.assertTrue(line.startsWith("Not the door on your left. ")&&line.length()>40,"every danger has its warning: "+line);}
        h.assertTrue(HollowayHallTexts.door("ahead of you",true,Danger.FIRE).startsWith("Not the doors ahead of you."),"several doors the same way are one warning");
        h.assertTrue(LabyrinthEncounters.motherDenominator(HALL,LabyrinthPacing.ABYSS_DEPTH)==LabyrinthEncounters.MOTHER_DEEP&&LabyrinthEncounters.motherDenominator(HALL,LabyrinthPacing.ABYSS_DEPTH-1)==LabyrinthEncounters.motherDenominator(HALL)
                &&LabyrinthEncounters.motherGap(HALL,LabyrinthPacing.ABYSS_DEPTH)<LabyrinthEncounters.motherGap(HALL,LabyrinthPacing.ABYSS_DEPTH-1),"the Mother is likelier, and sooner again, in the dark halls' corridors");
        h.assertTrue(LabyrinthEncounters.motherDenominator(LabyrinthPlace.EXPLORER_CAMP,40)==LabyrinthEncounters.motherDenominator(LabyrinthPlace.EXPLORER_CAMP),"and only in the corridors");
        h.succeed();
    }

    /** Johnny lights a new reader to a way on and stands by its door: a help on his own record, seen by everyone, and he goes unseen. */
    @GameTest(template="empty",batch="hall_walkers_help",timeoutTicks=1200)
    public static void johnnyLightsTheWayAndStandsByTheDoor(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_help");var peer=reader(h,f,"hall_help_peer");peer.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+40,f.origin.getZ()+.5,0,0);
            deep(f,p,5);deal(f,p,LabyrinthPlace.GRAY_CORRIDOR.id());
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.HELP;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);
            h.assertTrue(a!=null&&Truant.isTruant(a)&&HallWalkers.is(a),"Johnny is in the corridor");
            h.assertTrue(a.owner().isEmpty()&&a.broadcastToPlayer(peer)&&a.broadcastToPlayer(p),"one man, seen alike by everyone");
            h.assertTrue(p.distanceTo(a)>=8&&!HouseWatchers.sees(p,a.getEyePosition()),"put in across the corridor, where the reader was not looking");
            h.assertFalse(HallWalkers.free(f.in.getServer(),Who.TRUANT),"and he is not free to be anywhere else");
            h.assertTrue(HallWalkers.mode(HALL)==HallWalkers.Mode.HELP&&HallWalkers.stand(HALL)!=null&&HallWalkers.door(HALL)!=null,"he has the reader's way on and a place by its door");
            ticks(700);
            var stand=HallWalkers.stand(HALL);
            h.assertTrue(a.position().distanceTo(stand)<.4,"he has walked to the door: "+a.position().subtract(Vec3.atLowerCornerOf(f.base(HALL)))+" for "+stand.subtract(Vec3.atLowerCornerOf(f.base(HALL))));
            h.assertTrue(a.gesture()==Truant.HOLD,"and holds it");
            p.teleportTo(f.in,stand.x+1.2,stand.y,stand.z,0,0);p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,a.getEyePosition());ticks(2);
            var own=Truant.record(p.server,p.getUUID());
            h.assertTrue((own.getInt("Help")&Truant.HELP_DOOR)!=0,"the door held is a help on his record: "+own);
            h.assertTrue(own.getInt("Meetings")>=1,"and this is a meeting with him");
            h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"nothing is counted");
            // The reader goes on: nobody in the corridor, and nobody looking, he is gone.
            p.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+40,f.origin.getZ()+.5,0,0);ticks(2);
            h.assertTrue(HallWalkers.walker(f.in,HALL)==null&&!a.isAlive()&&HallWalkers.free(f.in.getServer(),Who.TRUANT),"gone with the reader, and free again");
        }));
    }

    /** 0.4.824: holding the door for a reader he cannot see (walled off from him), Johnny keeps his face to the door, not on them. */
    @GameTest(template="empty",batch="hall_walkers_unseen",timeoutTicks=1200)
    public static void johnnyHoldingTheDoorDoesNotWatchAReaderHeCannotSee(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_unseen");deep(f,p,5);deal(f,p,LabyrinthPlace.GRAY_CORRIDOR.id());
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.HELP;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Johnny is in the corridor");
            ticks(700);var stand=HallWalkers.stand(HALL);var door=HallWalkers.door(HALL);
            h.assertTrue(a.position().distanceTo(stand)<.4&&a.gesture()==Truant.HOLD,"he holds the reader's way on");
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int y=0;y<2;y++)f.in.setBlock(p.blockPosition().relative(d).above(y),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
            f.in.setBlock(p.blockPosition().above(2),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
            ticks(3);
            h.assertFalse(a.hasLineOfSight(p),"walled in, the reader is out of his sight");
            double toReader=yaw(a,p.getEyePosition()),toDoor=yaw(a,Vec3.atCenterOf(door.lower));
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(toReader-toDoor))>30,"the reader and the door are different ways from him");
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYHeadRot()-toReader))>15,"his face is not on a reader he cannot see: "+a.getYHeadRot()+" against "+toReader);
        }));
    }
    private static double yaw(LiteraryActor a,Vec3 at){var d=at.subtract(a.position());return Math.toDegrees(Math.atan2(d.z,d.x))-90;}

    /** Past twenty, the doorway: "Not yet." The first push is pushed back, the second gets by. */
    @GameTest(template="empty",batch="hall_walkers_doorway",timeoutTicks=1200)
    public static void johnnyStandsInTheDoorwayForAReaderPastTwenty(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_doorway");deep(f,p,22);deal(f,p,LabyrinthPlace.GRAY_CORRIDOR.id());
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.DOORWAY;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null&&HallWalkers.mode(HALL)==HallWalkers.Mode.DOORWAY,"he is in the corridor for the doorway");
            var spawn=new Object[]{a.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(f.base(HALL)))};
            ticks(700);var stand=HallWalkers.stand(HALL);var door=HallWalkers.door(HALL);
            h.assertTrue(a.position().distanceTo(stand)<.4&&a.gesture()==Truant.FRAME,"in the doorway, a hand on the frame: at "+a.position()+" for "+stand+", gesture "+a.gesture()+", mode "+HallWalkers.mode(HALL)+", alive "+a.isAlive()+", loaded "+f.in.isLoaded(net.minecraft.core.BlockPos.containing(stand))+", near "+f.in.getEntities(a,a.getBoundingBox().inflate(3)).stream().map(e->e.getType().toShortString()+"/"+e.getName().getString()+"@"+e.position()).toList()+", every player "+f.in.getServer().getPlayerList().getPlayers().stream().map(q->q.getGameProfile().getName()+"@"+q.level().dimension().location().getPath()+q.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(f.base(HALL)))+(q.isSpectator()?"/spec":"")).toList()+", spawned rel "+spawn[0]+", path "+java.util.stream.IntStream.rangeClosed(0,6).mapToObj(i->{var q=net.minecraft.core.BlockPos.containing(a.position().lerp(stand,i/6.0));return q.toShortString()+"="+f.in.getBlockState(q).getBlock().getName().getString()+"/"+f.in.getBlockState(q.above()).getBlock().getName().getString();}).toList());
            p.teleportTo(f.in,stand.x,stand.y,stand.z+2.5,180,0);ticks(1);
            h.assertTrue(HallWalkers.blocks(p,door),"the first try at the door is pushed back");
            h.assertTrue(Truant.record(p.server,p.getUUID()).getInt("Struggled")==1&&p.getDeltaMovement().lengthSqr()>.1,"pushed, and it is on his record");
            h.assertFalse(HallWalkers.blocks(p,door),"the second gets by");
            h.assertTrue(HallWalkers.aside(HALL)&&a.position().distanceTo(stand)>.6,"he has stood aside");
            h.assertFalse(HallWalkers.blocks(p,door),"and stays aside");
        }));
    }

    /** Furniture dragged out of his sight takes Holloway off his doors and toward the sound; dragged in front of him, it does not. */
    @GameTest(template="empty",batch="hall_walkers_hearing",timeoutTicks=1200)
    public static void hollowayLeavesHisDoorsForFurnitureDraggedOutOfSight(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_scrape");deep(f,p,12);
            HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Holloway is in the corridor");
            // In plain view of him: he can see who is moving it, and keeps to his doors. In plain view is within what he makes out
            // at this depth, so the reader comes down the corridor to him for this, and goes back to where they stood after.
            var stood=p.position();var b=f.base(HALL);double z=a.getZ()+(a.getZ()+6<b.getZ()-.5?6:-6);
            p.teleportTo(f.in,b.getX()+.5,b.getY(),z,0,0);
            h.assertTrue(a.hasLineOfSight(p)&&a.distanceTo(p)<HollowayStanding.sight(12,HollowayStanding.Tier.PLAIN),"he can see the reader down the corridor: "+a.position()+" / "+p.position());
            h.assertTrue(!HallWalkers.heard(f.in,p,a.blockPosition().south(2),true)&&HallWalkers.noise(HALL)==null,"a chair moved where he can see it is not a noise to look into");
            p.teleportTo(f.in,stood.x,stood.y,stood.z,0,0);
            // Out of his sight, boxed in behind stone: he hears it, turns from the door and faces where it came from.
            var box=new LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int y=0;y<2;y++){var at=p.blockPosition().relative(d).above(y);box.put(at,f.in.getBlockState(at));}
            for(var at:box.keySet())f.in.setBlock(at,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
            var sound=a.blockPosition().offset(0,0,5);var from=a.position();var target=Vec3.atBottomCenterOf(sound);
            h.assertTrue(!a.hasLineOfSight(p),"the reader is out of his sight");
            h.assertTrue(HallWalkers.heard(f.in,p,sound,false)&&HallWalkers.noise(HALL)!=null,"he hears a chair dragged near him");
            ticks(30);
            var to=target.subtract(a.position());float yaw=(float)Math.toDegrees(Math.atan2(-to.x,to.z));
            h.assertTrue(a.position().distanceToSqr(target)<from.distanceToSqr(target)||Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYRot()-yaw))<30,
                "he comes toward the sound or stands facing it: from "+from+" to "+a.position());
            h.assertFalse(HallWalkers.heard(f.in,p,a.blockPosition().offset(60,0,0),true),"a chair too far off to carry is not heard");
            box.forEach((at,was)->f.in.setBlock(at,was,3));
            HallWalkers.clearAll();a.discard();
        }));
    }
    /**
     * 0.4.824, design 5.4 (the owner: "No to permanent barricades"): held against a piece that moves, Holloway stands it for a while,
     * as he would a wall, and then puts it a cell aside, and goes on. Never from under anybody on it, and never onto anybody: the side
     * somebody stands in is left, and it goes the other way.
     */
    @GameTest(template="empty",batch="hall_walkers_shove",timeoutTicks=1200)
    public static void heldAgainstAPieceHePutsItAsideButNeverOntoAnybody(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_shove");deep(f,p,12);
            // The reader, boxed in stone where they stand: out of his sight from the first, so a noise is one he goes to see about.
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int y=0;y<2;y++)f.in.setBlock(p.blockPosition().relative(d).above(y),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
            HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Holloway is in the corridor");
            // A stretch down the corridor with room for a crate in it and on both sides of it, neither side kept clear.
            var b=f.base(HALL);var ahead=net.minecraft.core.Direction.NORTH;BlockPos from=null;
            for(int z=-8;z>=-26&&from==null;z--)for(int x=-4;x<=4&&from==null;x++){
                var at=b.offset(x,0,z);var c=at.relative(ahead,2);boolean ok=true;
                for(int i=0;i<=6&&ok;i++)ok=open(f,at.relative(ahead,i));
                for(var side:List.of(c.relative(ahead.getClockWise()),c.relative(ahead.getCounterClockWise())))ok&=open(f,side)&&!HouseHands.kept(f.in,side);
                if(ok)from=at;
            }
            h.assertTrue(from!=null,"somewhere down the corridor there is room for it");
            var crate=from.relative(ahead,2);var first=crate.relative(ahead.getClockWise());var other=crate.relative(ahead.getCounterClockWise());
            var start=Vec3.atBottomCenterOf(from);a.moveTo(start.x,start.y,start.z,180,0);
            f.in.setBlock(crate,HallFurnitureBlock.state(HallFurnitureBlock.Kind.SUPPLY_CRATE,net.minecraft.core.Direction.EAST,0),3);
            var sound=crate.relative(ahead,4);
            h.assertTrue(HallWalkers.heard(f.in,p,sound,true),"he hears a crate dragged on past the one in his way");
            ticks(20);
            h.assertTrue(HallFurnitureBlock.is(f.in.getBlockState(crate),HallFurnitureBlock.Kind.SUPPLY_CRATE)&&a.position().distanceTo(Vec3.atBottomCenterOf(crate))<1.5,
                "he has come up against the crate, and it holds him: at "+a.position()+" for "+crate);
            ticks(10);
            h.assertTrue(HallFurnitureBlock.is(f.in.getBlockState(crate),HallFurnitureBlock.Kind.SUPPLY_CRATE),"for a while: a barricade buys seconds");
            // Somebody up on it: it stays where it is under them.
            // (A body the House lets in: one of its own figures, standing still. Animals are kept out of it.)
            var body=LiteraryRegistry.ACTOR.get().create(f.in);var top=Vec3.atBottomCenterOf(crate).add(0,14/16.,0);
            body.moveTo(top.x,top.y,top.z,0,0);f.in.addFreshEntity(body);h.assertTrue(f.in.getEntity(body.getUUID())!=null,"somebody is up on the crate");
            ticks(40);
            h.assertTrue(HallFurnitureBlock.is(f.in.getBlockState(crate),HallFurnitureBlock.Kind.SUPPLY_CRATE),"never from under somebody on it");
            // Off it, and standing in the cell he would put it in first.
            var side=Vec3.atBottomCenterOf(first);body.moveTo(side.x,side.y,side.z,0,0);
            ticks(30);
            h.assertTrue(f.in.isEmptyBlock(crate)&&HallFurnitureBlock.is(f.in.getBlockState(other),HallFurnitureBlock.Kind.SUPPLY_CRATE),
                "then he puts it aside: "+f.in.getBlockState(crate)+" / "+f.in.getBlockState(other)+" / "+f.in.getBlockState(first));
            h.assertTrue(f.in.isEmptyBlock(first)&&body.isAlive(),"never onto anybody: the side somebody stands in is left");
            double was=a.position().distanceTo(Vec3.atBottomCenterOf(sound));ticks(20);
            h.assertTrue(a.position().distanceTo(Vec3.atBottomCenterOf(sound))<was-.5,"and he goes on: "+was+" to "+a.position().distanceTo(Vec3.atBottomCenterOf(sound)));
            body.discard();HallWalkers.clearAll();a.discard();
        }));
    }
    /**
     * 0.4.824's review: somebody up on a table has their feet on its top, the top of its cell, and no lower. Held against it, he
     * still never takes it from under them; down off it, he puts it aside.
     */
    @GameTest(template="empty",batch="hall_walkers_shove_top",timeoutTicks=1200)
    public static void heNeverPutsATableAsideFromUnderSomebodyUpOnIt(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_shove_top");deep(f,p,12);
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int y=0;y<2;y++)f.in.setBlock(p.blockPosition().relative(d).above(y),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
            HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Holloway is in the corridor");
            var b=f.base(HALL);var ahead=net.minecraft.core.Direction.NORTH;BlockPos from=null;
            for(int z=-8;z>=-26&&from==null;z--)for(int x=-4;x<=4&&from==null;x++){
                var at=b.offset(x,0,z);var c=at.relative(ahead,2);boolean ok=true;
                for(int i=0;i<=6&&ok;i++)ok=open(f,at.relative(ahead,i));
                for(var side:List.of(c.relative(ahead.getClockWise()),c.relative(ahead.getCounterClockWise())))ok&=open(f,side)&&!HouseHands.kept(f.in,side);
                if(ok)from=at;
            }
            h.assertTrue(from!=null,"somewhere down the corridor there is room for it");
            var table=from.relative(ahead,2);var start=Vec3.atBottomCenterOf(from);a.moveTo(start.x,start.y,start.z,180,0);
            var state=io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.state(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.FORMICA_TABLE,net.minecraft.core.Direction.NORTH);
            f.in.setBlock(table,state,3);
            var body=LiteraryRegistry.ACTOR.get().create(f.in);var top=Vec3.atBottomCenterOf(table).add(0,1,0);
            body.moveTo(top.x,top.y,top.z,0,0);f.in.addFreshEntity(body);h.assertTrue(f.in.getEntity(body.getUUID())!=null,"somebody is up on the table");
            h.assertTrue(!body.getBoundingBox().intersects(new AABB(table)),"their feet rest on its top, the top of its cell");
            h.assertTrue(HallWalkers.heard(f.in,p,table.relative(ahead,4),true),"he hears a chair dragged on past the table in his way");
            ticks(20);
            h.assertTrue(a.position().distanceTo(Vec3.atBottomCenterOf(table))<1.5,"he has come up against the table: at "+a.position()+" for "+table);
            ticks(HallWalkers.STUCK+20);
            h.assertTrue(f.in.getBlockState(table)==state,"never from under somebody up on it: "+f.in.getBlockState(table));
            // Down off it, well away, and he puts it aside.
            body.moveTo(start.x,start.y,start.z+3,0,0);
            ticks(HallWalkers.STUCK+20);
            h.assertTrue(f.in.isEmptyBlock(table),"with nobody on it, he puts it aside: "+f.in.getBlockState(table));
            body.discard();HallWalkers.clearAll();a.discard();
        }));
    }
    @AfterBatch(batch="hall_walkers_shove_top") public static void done9(ServerLevel l){close();}
    /** A cell a body could stand in: nothing at its feet or head, on a floor. */
    private static boolean open(LiteraryTests.Fixture f,BlockPos at){
        return f.in.isEmptyBlock(at)&&f.in.isEmptyBlock(at.above())&&f.in.getBlockState(at.below()).isFaceSturdy(f.in,at.below(),net.minecraft.core.Direction.UP);
    }
    /** Holloway wants hands; empty hands are told of their own dangerous doors alone; a thief who ran gets a bolt and nothing else. */
    @GameTest(template="empty",batch="hall_walkers_holloway",timeoutTicks=1200)
    public static void hollowayWantsHandsAndWarnsOfTheReadersOwnDangerousDoors(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_holloway");var thief=reader(h,f,"hall_thief");
            deep(f,p,12);deep(f,thief,12);deal(f,p,LabyrinthPlace.FLOODED_PASSAGE.id());deal(f,thief,LabyrinthPlace.FLOODED_PASSAGE.id());
            var camp=f.data().state(HollowayVignette.ID);var players=camp.getCompound("Players");var own=new CompoundTag();own.putBoolean("Looted",true);own.putBoolean("Run",true);players.put(thief.getUUID().toString(),own);camp.put("Players",players);f.data().setState(HollowayVignette.ID,camp);
            thief.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+40,f.origin.getZ()+.5,0,0);
            var warned=HollowayHalls.warnings(p,HALL,f.data());
            h.assertTrue(warned.stream().anyMatch(l->l.startsWith("Not the door ")&&l.contains("Water")),"the flooded passage behind one of the reader's doors is what he would warn of: "+warned);
            HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);
            h.assertTrue(a!=null&&a.phase()==HallWalkers.HOLLOWAY&&a.getMainHandItem().is(Items.CROSSBOW)&&a.owner().isEmpty(),"Holloway, crossbow in hand, one man for everyone");
            // Seen, with something in hand: hands, and nothing more.
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            p.teleportTo(f.in,a.getX(),a.getY(),a.getZ()+6,180,0);p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,a.getEyePosition());
            ticks(HallWalkers.HANDS+10);
            h.assertTrue(Talk.lines(p).stream().noneMatch(l->l.contains("Not the door")),"nothing for a reader whose hands he cannot see");
            var face=p.getEyePosition().subtract(a.getEyePosition());float yaw=(float)Math.toDegrees(Math.atan2(-face.x,face.z));
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYRot()-yaw))<30,"he faces the reader he has seen");
            // Empty hands, held a moment: their own doors, for them alone.
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);ticks(HallWalkers.HANDS+2);
            h.assertTrue(Talk.lines(p).stream().anyMatch(l->l.contains("Not the door")&&l.contains("Water")),"empty hands are told which door not to take: "+Talk.lines(p));
            // The thief: the crossbow, a bolt into the wall, and no warning however empty their hands.
            int before=f.in.getEntitiesOfClass(Arrow.class,new AABB(a.blockPosition()).inflate(20)).size();
            thief.teleportTo(f.in,a.getX()+1,a.getY(),a.getZ()+7,180,0);thief.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,a.getEyePosition());ticks(HallWalkers.HANDS+10);
            h.assertTrue(f.in.getEntitiesOfClass(Arrow.class,new AABB(a.blockPosition()).inflate(20)).size()>before,"one who ran from him gets a bolt");
            h.assertTrue(Talk.lines(thief).stream().noneMatch(l->l.contains("Not the door")),"and no warning");
            h.assertFalse(HallWalkers.free(f.in.getServer(),Who.HOLLOWAY),"he is one man, and walking");
            HallWalkers.clearAll();a.discard();
            camp=f.data().state(HollowayVignette.ID);camp.putBoolean("ActorDead",true);f.data().setState(HollowayVignette.ID,camp);
            h.assertFalse(HallWalkers.free(f.in.getServer(),Who.HOLLOWAY),"and never once he is dead");
        }));
    }

    /** 0.4.821: Johnny by the way on opens it for whoever comes right up to it facing it, everyone alike, and lets it go after. */
    @GameTest(template="empty",batch="hall_walkers_opens",timeoutTicks=1200)
    public static void johnnyOpensTheDoorForWhoeverComesUpToIt(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=reader(h,f,"hall_opens");var peer=reader(h,f,"hall_opens_peer");
            deep(f,p,5);deep(f,peer,5);deal(f,p,LabyrinthPlace.GRAY_CORRIDOR.id());deal(f,peer,LabyrinthPlace.GRAY_CORRIDOR.id());
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.HELP;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Johnny is in the corridor");
            ticks(700);var door=HallWalkers.door(HALL);
            h.assertTrue(HallWalkers.opened(HALL)==0,"nobody at the door, nothing opened");
            var front=Vec3.atBottomCenterOf(door.lower.relative(door.facing));float yaw=door.facing.getOpposite().toYRot();
            for(var r:List.of(p,peer)){r.teleportTo(f.in,front.x,front.y,front.z,yaw,0);r.setYHeadRot(yaw);r.setXRot(0);}
            ticks(1);
            h.assertTrue(HallWalkers.opened(HALL)==2||!a.isAlive(),"both come up to it are let through, each to their own door: "+HallWalkers.opened(HALL));
            h.assertTrue(a.gesture()==Truant.HOLD,"his hand on the door");
        }));
    }

    /** 0.4.821: Johnny round a corner from the reader, leaning out, leering; looked at long enough, he ducks back and is gone. */
    @GameTest(template="empty",batch="hall_walkers_corner",timeoutTicks=1200)
    public static void johnnyPeeksRoundACornerAndDucksBackWhenLookedAt(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var b=f.base(HALL);for(int y=0;y<2;y++)f.in.setBlock(b.offset(0,y,-9),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
            var p=reader(h,f,"hall_corner");deep(f,p,22);deal(f,p,LabyrinthPlace.GRAY_CORRIDOR.id());
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.FOLLOW;HallWalkers.onArrive(p,HALL);
            var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Johnny is in the corridor");
            ticks(1);var corner=HallWalkers.corner(HALL);
            h.assertTrue(corner!=null,"the pillar makes a corner to keep behind");
            // Unseen he is simply there; seen (another test's players may be about), he walks it.
            for(int i=0;i<600&&a.gesture()!=Truant.PEEK;i++)ticks(1);
            h.assertFalse(HallWalkers.sight(f.in,p.getEyePosition(),corner.add(0,.9,0))||HallWalkers.sight(f.in,p.getEyePosition(),corner.add(0,1.6,0)),"none of him can be seen there");
            h.assertTrue(HallWalkers.sight(f.in,p.getEyePosition(),HallWalkers.poke(HALL)),"but leaning out, his head is round the edge");
            h.assertTrue(a.position().distanceTo(corner)<.5&&a.gesture()==Truant.PEEK&&a.phase()==Truant.LEER,"leaning out, leering: "+a.position()+" "+corner);
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,HallWalkers.poke(HALL));ticks(62);
            h.assertTrue(HallWalkers.leaving(HALL)||!corner.equals(HallWalkers.corner(HALL))||HallWalkers.walker(f.in,HALL)==null,"looked at long enough, he ducks back and is gone round another corner, or gone");
        }));
    }
}
