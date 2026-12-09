package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** 0.4.806, the submerged doorway: the ledge, the room and the doorway; the current and the furniture lodging; tying, pushing and
 * pulling; and air. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class SubmergedDoorwayTests {
    private SubmergedDoorwayTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.SUBMERGED_DOORWAY;
    private static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel level;final BlockPos origin,base;final CompoundTag room=new CompoundTag();
        final HouseSavedData oldHouse;final LabyrinthData oldData;final NativeTestChunks chunks=new NativeTestChunks();final List<ServerPlayer> readers=new ArrayList<>();
        Fixture(GameTestHelper h,int at){
            this.h=h;origin=new BlockPos(at,80,at);var server=h.getLevel().getServer();level=HouseTestLevel.get(server,NovelRooms.dimension(P));
            oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
            var store=server.overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
            base=LabyrinthPlaces.base(origin,P);var r=P.room();
            chunks.hold(level,new AABB(base.getX()+r.minX()-2,base.getY()+r.minY()-2,base.getZ()+r.minZ()-2,base.getX()+r.maxX()+3,base.getY()+r.maxY()+3,base.getZ()+18));
        }
        ServerPlayer reader(String name,double x,double y,double z){var p=NativeTestPlayers.survival(h,name);readers.add(p);p.teleportTo(level,base.getX()+x,base.getY()+y,base.getZ()+z,180,0);p.setNoGravity(true);
            p.hasChangedDimension();p.invulnerableTime=0;
            try{var f=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");f.setAccessible(true);f.setInt(p,0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            return p;}
        /** Turns the current and lets the heading piece lodge. */
        void turnAndSettle(){SubmergedDoorway.turn(level,base,room);for(int t=0;t<600;t++)SubmergedDoorway.drift(level,base,room);}
        List<Entity> shown(){return level.getEntities((Entity)null,new AABB(base).inflate(30),e->e.getTags().contains(SubmergedDoorway.TAG));}
        void run(Runnable r){h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"resident")).thenExecute(()->{try{HallwayVariants.build(level,base,P);r.run();}finally{for(var e:shown())e.discard();close();}}).thenSucceed();}
        @Override public void close(){for(var p:readers)NativeTestPlayers.remove(p);chunks.close();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);}
    }

    /** "A flooded passage with a visible air pocket beyond a low doorway", "give them a retreat": a dry ledge with rope on hooks; the room
     * flooded to its ceiling; a doorway a block high; the lit landing in the air beyond; and the furniture afloat, there to be seen. */
    @GameTest(template="empty",batch="sunk_room",timeoutTicks=2400)
    public static void theLedgeTheRoomAndTheDoorway(GameTestHelper h){
        var f=new Fixture(h,157000);
        f.run(()->{
            h.assertTrue(HallwayVariants.hazard(P)&&HallwayVariants.firstDepth(P)==10&&HallwayVariants.weight(P,10)==7&&TrialMarks.name(P).equals("the doorway under the water"),"a mid hazard with its own mark");
            var l=f.level;var b=f.base;
            h.assertTrue(l.getBlockState(b.offset(0,0,-2)).isAir()&&l.getBlockState(b.offset(0,-1,-2)).isSolid(),"the ledge is dry, a floor under it");
            h.assertTrue(l.getFluidState(b.offset(0,-1,-5)).isSource()&&l.getBlockState(b.offset(0,0,-5)).isAir(),"the step down into the water at its edge");
            h.assertTrue(l.getFluidState(b.offset(0,-1,-12)).isSource()&&l.getBlockState(b.offset(3,0,-12)).isSolid(),"the room is flooded to its ceiling");
            for(int x:SubmergedDoorway.DOORWAY)h.assertTrue(l.getFluidState(b.offset(x,SubmergedDoorway.DOOR_Y,SubmergedDoorway.WALL)).isSource()&&l.getBlockState(b.offset(x,SubmergedDoorway.DOOR_Y+1,SubmergedDoorway.WALL)).isSolid(),"a doorway a block high: "+x);
            h.assertTrue(l.getBlockState(b.offset(2,SubmergedDoorway.DOOR_Y,SubmergedDoorway.WALL)).isSolid(),"and no wider");
            h.assertTrue(l.getBlockState(b.offset(0,-2,-24)).isAir()&&l.getBlockState(b.offset(0,1,-24)).is(Blocks.LANTERN),"beyond, air and a lit landing");
            var p=f.reader("sunk_rope",.5,0,-2.5);
            h.assertTrue(SubmergedDoorway.rope(f.room,SubmergedDoorway.HOOKS[0],p)&&!SubmergedDoorway.rope(f.room,SubmergedDoorway.HOOKS[0],p)&&p.getInventory().countItem(Items.LEAD)==1,"a rope from a hook, once");
            SubmergedDoorway.show(l,b,f.room);
            var shown=f.shown();
            long looks=shown.stream().filter(e->e instanceof Display.BlockDisplay).count(),boxes=shown.stream().filter(e->e instanceof Interaction).count();
            h.assertTrue(looks==SubmergedDoorway.PIECES.length+2&&boxes==SubmergedDoorway.PIECES.length,"four pieces afloat, the weed and the lamp: "+looks+" "+boxes);
            SubmergedDoorway.show(l,b,f.room);h.assertTrue(f.shown().size()==shown.size(),"shown once");
            for(var e:shown)if(e instanceof Interaction box){int i=SubmergedDoorway.index(box);var at=SubmergedDoorway.where(f.room,i);
                h.assertTrue(i>=0&&Math.abs(box.getX()-b.getX()-at.x)<.01&&Math.abs(box.getZ()-b.getZ()-at.z)<.01,"each box is where its piece is");}
        });
    }

    /** "Floating furniture gradually obstructs the opening as the water moves", "unmistakable signs of the current": the current turns,
     * carries free pieces and a swimmer its way, and at each turn one more piece lodges in the doorway until it is shut. */
    @GameTest(template="empty",batch="sunk_current",timeoutTicks=2400)
    public static void theCurrentShutsTheDoorway(GameTestHelper h){
        var f=new Fixture(h,158000);
        f.run(()->{
            var l=f.level;var b=f.base;
            int dir=SubmergedDoorway.current(f.room);var before=SubmergedDoorway.where(f.room,3);
            SubmergedDoorway.drift(l,b,f.room);
            h.assertTrue(Math.abs(SubmergedDoorway.where(f.room,3).x-before.x-dir*SubmergedDoorway.DRIFT*SubmergedDoorway.PIECES[3].drift)<1e-6,"a free piece goes with the current");
            var p=f.reader("sunk_swimmer",.5,-3,-12.5);p.setDeltaMovement(Vec3.ZERO);
            SubmergedDoorway.swimmer(l,b,f.room,p);h.assertTrue(Math.signum(p.getDeltaMovement().x)==dir,"and so does a swimmer: "+p.getDeltaMovement());
            for(int n=1;n<=SubmergedDoorway.DOORWAY.length;n++){
                f.turnAndSettle();
                h.assertTrue(SubmergedDoorway.current(f.room)==(n%2==1?-dir:dir),"the current turns: "+n);
                h.assertTrue(SubmergedDoorway.lodged(f.room)==n,"one more lodged each turn: "+SubmergedDoorway.lodged(f.room));
            }
            h.assertTrue(SubmergedDoorway.shut(f.room),"until the doorway is shut");
            for(int x:SubmergedDoorway.DOORWAY)h.assertTrue(l.getBlockState(b.offset(x,SubmergedDoorway.DOOR_Y,SubmergedDoorway.WALL)).is(Blocks.BARRIER),"nothing gets past: "+x);
            f.turnAndSettle();h.assertTrue(SubmergedDoorway.lodged(f.room)==SubmergedDoorway.DOORWAY.length,"the last piece has nowhere left to lodge");
        });
    }

    /** SD-04, "animate movement to the ring", "distinct handling": a tied piece is towed to its ring through the water rather than
     * appearing there, and never lodges on the way; and each piece handles as what it is, the mattress light and quick in the current,
     * the crate heavy and slow, so the same push and the same current move them differently. */
    @GameTest(template="empty",batch="sunk_handling",timeoutTicks=2400)
    public static void eachPieceHandlesAsWhatItIs(GameTestHelper h){
        var f=new Fixture(h,166500);
        f.run(()->{
            var l=f.level;var b=f.base;var p=f.reader("sunk_tow",.5,-3,-10.5);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.LEAD));
            var start=SubmergedDoorway.where(f.room,0);
            h.assertTrue(SubmergedDoorway.use(l,b,f.room,0,p,p.getMainHandItem())&&SubmergedDoorway.mode(f.room,0)==SubmergedDoorway.TIED,"tied");
            var ring=SubmergedDoorway.RINGS[SubmergedDoorway.slot(f.room,0)];var goal=SubmergedDoorway.ringSpot(SubmergedDoorway.slot(f.room,0));
            h.assertTrue(SubmergedDoorway.where(f.room,0).distanceTo(start)<1e-6,"it does not jump to the ring");
            double last=start.distanceTo(goal);int ticks=0;
            while(SubmergedDoorway.where(f.room,0).distanceTo(goal)>1e-6&&ticks<400){
                SubmergedDoorway.drift(l,b,f.room);ticks++;double d=SubmergedDoorway.where(f.room,0).distanceTo(goal);
                h.assertTrue(d<last,"it comes closer each tick: "+d);last=d;
                h.assertTrue(SubmergedDoorway.mode(f.room,0)==SubmergedDoorway.TIED,"and it never lodges on the way");}
            h.assertTrue(ticks>3&&ticks<200&&Math.abs(SubmergedDoorway.where(f.room,0).z-(ring[1]+.5))<.01,"towed in over a few seconds: "+ticks);
            var P=SubmergedDoorway.PIECES;int crate=SubmergedDoorway.Piece.CRATE.ordinal(),mattress=SubmergedDoorway.Piece.MATTRESS.ordinal();
            h.assertTrue(P[mattress].drift>P[crate].drift&&P[mattress].push>P[crate].push,"the mattress is light, the crate heavy");
            var c0=SubmergedDoorway.where(f.room,crate);var m0=SubmergedDoorway.where(f.room,mattress);
            SubmergedDoorway.drift(l,b,f.room);
            h.assertTrue(Math.abs(SubmergedDoorway.where(f.room,mattress).x-m0.x)>Math.abs(SubmergedDoorway.where(f.room,crate).x-c0.x)+1e-6,"the current takes the mattress further");
            p.setYRot(0);p.setXRot(0);p.setAirSupply(p.getMaxAirSupply());
            c0=SubmergedDoorway.where(f.room,crate);m0=SubmergedDoorway.where(f.room,mattress);
            SubmergedDoorway.use(l,b,f.room,crate,p,ItemStack.EMPTY);SubmergedDoorway.use(l,b,f.room,mattress,p,ItemStack.EMPTY);
            h.assertTrue(SubmergedDoorway.where(f.room,mattress).distanceTo(m0)>SubmergedDoorway.where(f.room,crate).distanceTo(c0)+.1,"and a push sends it further");
        });
    }

    /** "Players can secure furniture before swimming through or move it underwater at greater risk": rope ties a piece to a ring for good;
     * a push moves one, for air; a lodged piece comes clear in two pulls, each for air. */
    @GameTest(template="empty",batch="sunk_hands",timeoutTicks=2400)
    public static void tyingPushingAndPulling(GameTestHelper h){
        var f=new Fixture(h,159000);
        f.run(()->{
            var l=f.level;var b=f.base;var p=f.reader("sunk_hands",.5,-3,-10.5);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.LEAD));
            h.assertTrue(SubmergedDoorway.use(l,b,f.room,0,p,p.getMainHandItem())&&SubmergedDoorway.mode(f.room,0)==SubmergedDoorway.TIED&&p.getMainHandItem().isEmpty(),"rope ties the armchair");
            h.assertTrue(SubmergedDoorway.secured(f.room,p.getUUID()),"the reader has secured something");
            for(int t=0;t<200;t++)SubmergedDoorway.drift(l,b,f.room);
            var tied=SubmergedDoorway.where(f.room,0);var ring=SubmergedDoorway.RINGS[SubmergedDoorway.slot(f.room,0)];
            h.assertTrue(Math.abs(tied.z-(ring[1]+.5))<.01,"at a ring on the wall");
            for(int n=0;n<6;n++)f.turnAndSettle();
            h.assertTrue(SubmergedDoorway.mode(f.room,0)==SubmergedDoorway.TIED&&SubmergedDoorway.where(f.room,0).equals(tied),"a tied piece stays put, turn after turn");
            h.assertTrue(SubmergedDoorway.lodged(f.room)==SubmergedDoorway.DOORWAY.length,"the others lodge");
            int lodged=1;
            p.setAirSupply(p.getMaxAirSupply());
            h.assertTrue(SubmergedDoorway.use(l,b,f.room,lodged,p,ItemStack.EMPTY)&&SubmergedDoorway.mode(f.room,lodged)==SubmergedDoorway.LODGED&&p.getAirSupply()==p.getMaxAirSupply()-SubmergedDoorway.COST,"a pull, for air");
            int cell=SubmergedDoorway.DOORWAY[SubmergedDoorway.slot(f.room,lodged)];
            h.assertTrue(SubmergedDoorway.use(l,b,f.room,lodged,p,ItemStack.EMPTY)&&SubmergedDoorway.mode(f.room,lodged)==SubmergedDoorway.FREE&&p.getAirSupply()==p.getMaxAirSupply()-2*SubmergedDoorway.COST,"the second has it clear");
            h.assertTrue(l.getFluidState(b.offset(cell,SubmergedDoorway.DOOR_Y,SubmergedDoorway.WALL)).isSource(),"and that cell of the doorway is open again");
            p.setYRot(-90);p.setXRot(0);var at=SubmergedDoorway.where(f.room,lodged);
            h.assertTrue(SubmergedDoorway.use(l,b,f.room,lodged,p,ItemStack.EMPTY)&&SubmergedDoorway.where(f.room,lodged).x>at.x+1,"a free piece is pushed the way the reader faces");
            h.assertTrue(p.getAirSupply()==Math.max(0,p.getMaxAirSupply()-3*SubmergedDoorway.COST),"for air");
        });
    }

    /** "At greater risk": a swimmer whose air runs out is washed back to the ledge, for two hearts, never the last. */
    @GameTest(template="empty",batch="sunk_air",timeoutTicks=2400)
    public static void outOfAirBackToTheLedge(GameTestHelper h){
        var f=new Fixture(h,160000);
        f.run(()->{
            var l=f.level;var b=f.base;var p=f.reader("sunk_air",.5,-3,-15.5);p.setHealth(20F);
            p.setAirSupply(5);SubmergedDoorway.swimmer(l,b,f.room,p);h.assertTrue(p.getZ()<b.getZ()-10,"with air left, still swimming");
            p.setAirSupply(0);SubmergedDoorway.swimmer(l,b,f.room,p);
            h.assertTrue(Math.abs(p.getZ()-(b.getZ()-2.5))<.01&&Math.abs(p.getY()-b.getY())<.01,"washed back to the ledge");
            h.assertTrue(p.getHealth()==20F-SubmergedDoorway.BLOW&&p.getAirSupply()==p.getMaxAirSupply(),"two hearts, and breath again: "+p.getHealth());
            p.teleportTo(l,b.getX()+.5,b.getY()-3,b.getZ()-15.5,0,0);p.setHealth(2F);p.invulnerableTime=0;p.setAirSupply(0);
            SubmergedDoorway.swimmer(l,b,f.room,p);h.assertTrue(p.getHealth()==1F&&p.isAlive(),"never the last heart");
        });
    }

    /** A swimmer in the doorway as a piece comes to lodge there: it does not lodge round them, and nothing solid appears where they
     *  are; once they are through it lodges, and can be pulled free as before. */
    @GameTest(template="empty",batch="sunk_occupied",timeoutTicks=2400)
    public static void furnitureDoesNotLodgeRoundASwimmer(GameTestHelper h){
        var f=new Fixture(h,162000);
        f.run(()->{
            var l=f.level;var b=f.base;SubmergedDoorway.turn(l,b,f.room);int heading=-1;
            for(int i=0;i<SubmergedDoorway.PIECES.length;i++)if(SubmergedDoorway.mode(f.room,i)==SubmergedDoorway.HEADING)heading=i;
            h.assertTrue(heading>=0,"a piece heading for the doorway");int slot=SubmergedDoorway.slot(f.room,heading);var cell=b.offset(SubmergedDoorway.DOORWAY[slot],SubmergedDoorway.DOOR_Y,SubmergedDoorway.WALL);
            var p=f.reader("sunk_in_doorway",SubmergedDoorway.DOORWAY[slot]+.5,SubmergedDoorway.DOOR_Y,SubmergedDoorway.WALL+.5);
            for(int t=0;t<600;t++)SubmergedDoorway.drift(l,b,f.room);
            h.assertTrue(SubmergedDoorway.mode(f.room,heading)!=SubmergedDoorway.LODGED,"not lodged round them");
            h.assertFalse(l.getBlockState(cell).is(Blocks.BARRIER),"nothing solid where they are");
            p.teleportTo(l,b.getX()+.5,b.getY()-1,b.getZ()+LEDGE_Z,180,0);
            for(int t=0;t<40;t++)SubmergedDoorway.drift(l,b,f.room);
            h.assertTrue(SubmergedDoorway.mode(f.room,heading)==SubmergedDoorway.LODGED&&l.getBlockState(cell).is(Blocks.BARRIER),"once they are through, it lodges");
        });
    }
    private static final double LEDGE_Z=-2.5;

    /** A hook shows whether its rope is still on it, and has it back when the room is put right. A piece is handled only by somebody
     * within reach of it, and not again by the same hands in the same breath. */
    @GameTest(template="empty",batch="sunk_hooks",timeoutTicks=2400)
    public static void hooksShowTheirRopeAndHandsMustReach(GameTestHelper h){
        var f=new Fixture(h,163000);var p=new ServerPlayer[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{
            HallwayVariants.build(f.level,f.base,P);var l=f.level;var b=f.base;
            var hook=b.offset(-5,1,SubmergedDoorway.HOOKS[0]);
            h.assertTrue(l.getBlockState(hook).getValue(net.minecraft.world.level.block.TripWireHookBlock.ATTACHED),"a rope hangs on each hook");
            p[0]=f.reader("sunk_hook",-3.5,1,-2.5);
            h.assertTrue(SubmergedDoorway.takeRope(l,b,f.room,SubmergedDoorway.HOOKS[0],p[0])&&!l.getBlockState(hook).getValue(net.minecraft.world.level.block.TripWireHookBlock.ATTACHED),"taken, the hook is bare");
            var at=SubmergedDoorway.where(f.room,1);
            p[0].teleportTo(l,b.getX()+at.x,b.getY()-3,b.getZ()+at.z+12,180,0);
            h.assertTrue(!SubmergedDoorway.touch(l,b,f.room,1,p[0],ItemStack.EMPTY),"out of reach, nothing");
            p[0].teleportTo(l,b.getX()+at.x,b.getY()-3,b.getZ()+at.z+1.5,180,0);
            h.assertTrue(SubmergedDoorway.touch(l,b,f.room,1,p[0],ItemStack.EMPTY),"within reach, a push");
            h.assertTrue(!SubmergedDoorway.touch(l,b,f.room,1,p[0],ItemStack.EMPTY),"not again in the same breath");
        }).thenIdle(SubmergedDoorway.HANDS+1).thenExecute(()->{
            var at=SubmergedDoorway.where(f.room,1);p[0].teleportTo(f.level,f.base.getX()+at.x,f.base.getY()-3,f.base.getZ()+at.z+1.5,180,0);
            h.assertTrue(SubmergedDoorway.touch(f.level,f.base,f.room,1,p[0],ItemStack.EMPTY),"then again");
            SubmergedDoorway.reset(f.level,f.base,f.room);
            h.assertTrue(f.level.getBlockState(f.base.offset(-5,1,SubmergedDoorway.HOOKS[0])).getValue(net.minecraft.world.level.block.TripWireHookBlock.ATTACHED),"put right, the rope is back on its hook");
            for(var e:f.shown())e.discard();f.close();
        }).thenSucceed();
    }
    /** The hall's ropes are the hall's: full hands leave a rope on its hook; going out of the hall hangs the ones taken back up, and a
     * reader's own lead goes with them; a rope dropped in the room is gathered when it is put right, so nothing is had twice. */
    @GameTest(template="empty",batch="sunk_ropes",timeoutTicks=2400)
    public static void theHallsRopesStayInTheHall(GameTestHelper h){
        var f=new Fixture(h,164000);var p=new ServerPlayer[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{
            HallwayVariants.build(f.level,f.base,P);var l=f.level;var b=f.base;int z=SubmergedDoorway.HOOKS[0];
            p[0]=f.reader("sunk_ropes",-3.5,1,-2.5);var inv=p[0].getInventory();
            for(int i=0;i<inv.items.size();i++)inv.items.set(i,new ItemStack(Items.COBBLESTONE,64));
            h.assertTrue(!SubmergedDoorway.takeRope(l,b,f.room,z,p[0]),"hands full, the rope stays");
            h.assertTrue(l.getBlockState(b.offset(-5,1,z)).getValue(net.minecraft.world.level.block.TripWireHookBlock.ATTACHED),"still on its hook");
            inv.items.set(0,ItemStack.EMPTY);inv.items.set(1,new ItemStack(Items.LEAD));
            h.assertTrue(SubmergedDoorway.takeRope(l,b,f.room,z,p[0]),"a free hand takes it");
            SubmergedDoorway.tick(l,b,f.room,1,List.of(p[0]));
            SubmergedDoorway.tick(l,b,f.room,2,List.of());
            int ropes=0,leads=0;for(var it:inv.items){if(SubmergedDoorway.hallRope(it))ropes+=it.getCount();else if(it.is(Items.LEAD))leads+=it.getCount();}
            h.assertTrue(ropes==0&&leads==1,"out of the hall, the rope is hung back up and their own lead kept: "+ropes+" "+leads);
            h.assertTrue(l.getBlockState(b.offset(-5,1,z)).getValue(net.minecraft.world.level.block.TripWireHookBlock.ATTACHED),"back on its hook");
            h.assertTrue(SubmergedDoorway.takeRope(l,b,f.room,z,p[0]),"taken again");
            ItemStack taken=ItemStack.EMPTY;for(int i=0;i<inv.items.size();i++)if(SubmergedDoorway.hallRope(inv.items.get(i))){taken=inv.removeItem(i,1);break;}
            var dropped=new net.minecraft.world.entity.item.ItemEntity(l,b.getX()-2.5,b.getY()-2,b.getZ()-6.5,taken);
            h.assertTrue(SubmergedDoorway.hallRope(dropped.getItem())&&l.addFreshEntity(dropped),"a rope dropped in the room");
            SubmergedDoorway.reset(l,b,f.room);
            h.assertTrue(dropped.isRemoved(),"gathered up when the room is put right");
            for(var e:f.shown())e.discard();f.close();
        }).thenSucceed();
    }
}
