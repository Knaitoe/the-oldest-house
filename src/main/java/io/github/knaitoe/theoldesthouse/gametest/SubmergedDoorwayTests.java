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
import net.minecraft.world.phys.*;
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
        /** The hall as it stands in the House: built, and ticked by the server for whoever is in it. */
        Fixture live(){HallwayVariants.build(level,base,P);var d=LabyrinthData.get(level.getServer());d.setBuilt(LabyrinthBuilder.VERSION,origin);d.setReady(P.id(),true);return this;}
        /** The hall's own record as the House keeps it. */
        CompoundTag kept(){return HallwayHazards.state(level,base);}
        void keep(CompoundTag t){LabyrinthData.get(level.getServer()).setStateEntry(HallwayHazards.STATE,Long.toString(base.asLong()),t);}
        void at(ServerPlayer p,double x,double y,double z){p.teleportTo(level,base.getX()+x,base.getY()+y,base.getZ()+z,180,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);}
        /** Out of the hall altogether, as a door takes a reader. */
        void out(ServerPlayer p){var to=h.absolutePos(BlockPos.ZERO);p.teleportTo(h.getLevel(),to.getX()+.5,to.getY()+2,to.getZ()+.5,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);}
        /** A right-click on a block of the hall. */
        void click(ServerPlayer p,BlockPos at){p.gameMode.useItemOn(p,level,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),net.minecraft.core.Direction.EAST,at,false));}
        /** A right-click on a piece, through its box. */
        void handle(ServerPlayer p,int piece){for(var e:shown())if(e instanceof Interaction box&&SubmergedDoorway.index(box)==piece){p.interactOn(box,InteractionHand.MAIN_HAND);return;}h.fail("no box to take hold of for piece "+piece);}
        boolean rope(int z){return level.getBlockState(base.offset(-5,1,z)).getValue(net.minecraft.world.level.block.TripWireHookBlock.ATTACHED);}
        /** Every chunk the hall stands on, there with what was saved in it, or every one gone. */
        boolean ground(boolean here){
            var r=P.room();
            for(int x=base.getX()+r.minX()>>4;x<=base.getX()+r.maxX()>>4;x++)for(int z=base.getZ()+r.minZ()>>4;z<=base.getZ()+r.maxZ()>>4;z++)
                if(Chunks.chunk(level,x,z)!=here||level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(x,z))!=here){java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);return false;}
            return true;
        }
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
            // 0.4.826: a swimmer's own client carries them, on the server's word of which way; it used to be the server's push, sent over their own motion.
            var p=f.reader("sunk_swimmer",.5,-3,-12.5);p.setDeltaMovement(Vec3.ZERO);NativeTestPlayers.packets(p);
            SubmergedDoorway.tick(l,b,f.room,5,List.of(p));NativeTestPlayers.flush(p);var word=words(p,b);
            h.assertTrue(word.size()==1&&Math.signum(SubmergedDoorway.carried(-12.5,true,Vec3.ZERO,word.getFirst()).x)==dir&&!p.hurtMarked&&p.getDeltaMovement().equals(Vec3.ZERO),"and so does a swimmer: "+word+", "+p.getDeltaMovement());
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

    // ---- 0.4.826: the hall as a reader meets it, on the server's own clock ----

    private static Fixture active;
    private static Fixture live(GameTestHelper h,int at){active=new Fixture(h,at);return active;}
    private static void close(){if(active==null)return;for(var e:active.shown())e.discard();active.close();active=null;}

    /** What the server has told a reader's client of the current since the last look: how much it carries them, east or west. */
    private static List<Float> words(ServerPlayer p,BlockPos b){
        var out=new ArrayList<Float>();for(var packet:NativeTestPlayers.packets(p))if(word(packet,b) instanceof Float carry)out.add(carry);return out;
    }
    private static Float word(net.minecraft.network.protocol.Packet<?> packet,BlockPos b){
        return packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket custom&&custom.payload() instanceof io.github.knaitoe.theoldesthouse.network.HazardViewPayload view&&view.mode()==4&&view.base().equals(b)?view.view().getFloat("Carry"):null;
    }

    /**
     * A reader's body in the water, moved as their own client moves it (as the one on the rising stair is, HazardVarietyTests): turned to
     * a place with forward held, the jump key to rise and the sneak key to sink, by the game's own player tick; then the current, by the one
     * rule the client applies and only as long as its lease runs (HazardClient). The server has its own idea of their motion, with nothing
     * of their swimming in it, and a motion packet from it takes the place of theirs.
     */
    private static final class Swimmer {
        final Fixture f;final ServerPlayer p;final boolean steer,fast;Vec3 own=Vec3.ZERO,idea=Vec3.ZERO;
        int ticks,under,least=300,lease,told,sent,pulls,piece=-1;float carry;long hands;double far,aside;boolean done;
        Swimmer(Fixture f,String name,boolean steer,boolean fast){
            this.f=f;this.steer=steer;this.fast=fast;p=f.reader(name,.5,0,-3.5);p.setNoGravity(false);p.setHealth(20F);NativeTestPlayers.packets(p);
        }
        Vec3 rel(){return p.position().subtract(f.base.getX(),f.base.getY(),f.base.getZ());}
        boolean under(){return p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER);}
        /** Up in the air beyond the doorway. */
        boolean up(){return rel().z<SubmergedDoorway.WALL-.1&&!under();}
        void tick(){
            if(done)return;
            // What the server has made of its own idea of them since, and what it has sent.
            idea=p.getDeltaMovement();NativeTestPlayers.flush(p);
            for(var packet:NativeTestPlayers.packets(p)){
                if(packet instanceof net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket m&&m.getId()==p.getId()){own=new Vec3(m.getXa(),m.getYa(),m.getZa());sent++;}
                if(word(packet,f.base) instanceof Float c){lease=16;carry=c;told++;}
            }
            // Off the ledge, under the roof, through the doorway and up. One not steering looks the same way all along.
            var r=rel();double x=piece<0?.5:SubmergedDoorway.DOORWAY[SubmergedDoorway.slot(f.kept(),piece)]+.5;var to=new Vec3(x,r.z<SubmergedDoorway.WALL-.1?2:-2.5,-21.6);
            double dx=steer?to.x-r.x:0,dy=to.y-(r.y+p.getEyeHeight()),dz=to.z-r.z;
            p.setYRot((float)Math.toDegrees(Math.atan2(-dx,dz)));p.setYHeadRot(p.getYRot());p.setXRot((float)-Math.toDegrees(Math.atan2(dy,Math.max(.5,Math.hypot(dx,dz)))));
            // Up against the doorway, a hand to the first thing in it they come to: a click, and another at the same one as soon as the hands can.
            if(r.z<-18.5&&r.z>SubmergedDoorway.WALL&&f.level.getGameTime()>=hands&&pick(p) instanceof EntityHitResult e){
                int i=SubmergedDoorway.index(e.getEntity());
                if(i>=0&&(piece<0||piece==i)&&SubmergedDoorway.mode(f.kept(),i)==SubmergedDoorway.LODGED){press(p);piece=i;pulls++;hands=f.level.getGameTime()+SubmergedDoorway.HANDS;}
            }
            if(fast&&p.isUnderWater())p.setSprinting(true);
            boolean up=dy>.6&&(!p.isSwimming()||to.y>0),down=!p.isSwimming()&&p.isInWater()&&(dy<-.2||!p.isUnderWater()&&r.z>SubmergedDoorway.WALL);
            p.xxa=0;p.zza=1;p.setJumping(up&&!down);p.setDeltaMovement(down?own.add(0,-.04,0):own);p.doTick();own=p.getDeltaMovement();ticks++;
            if(lease>0)lease--;if(lease>0)own=SubmergedDoorway.carried(rel().z,p.isInWater(),own,carry);
            p.setDeltaMovement(idea.scale(p.isSprinting()?.9:.8));
            if(under())under++;least=Math.min(least,p.getAirSupply());
            // Across, or back on the ledge, or as far as the far wall for one who is not going through it.
            r=rel();boolean washed=far<-6&&r.z>-3;if(!washed){far=Math.min(far,r.z);if(r.z<-18)aside=Math.max(aside,Math.abs(r.x-.5));}
            done=up()||washed||(!steer||!fast)&&r.z<-19.4||ticks>=600;
        }
        @Override public String toString(){var r=rel();return under+" ticks under, "+least+" of 300 air left, as far as z "+far+" and "+aside+" aside there, now at "+r+", "+pulls+" pulls, told of the current "+told+" times, the server's motion over theirs "+sent+" times";}
    }

    /** 0.4.826: the room swum the way a reader swims it, with the server's clock running and only what it sends reaching them. On one breath
     * they come up beyond the open doorway with air to spare, and beyond a shut one having pulled a piece clear of it first; and the current
     * is no less for it, since one who only holds straight on is carried against the side wall. The server used to send every swimmer its own
     * idea of their motion each tick, in place of theirs: nobody got a third of the way. */
    @GameTest(template="empty",batch="sunk_crossing",timeoutTicks=8000)
    public static void aSwimmerCrossesOnOneBreathAgainstTheCurrent(GameTestHelper h){
        var f=live(h,172500);var s=new Swimmer[4];int[] n={-1};
        h.onEachTick(()->{if(n[0]>=0)s[n[0]].tick();});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(f.level,f.base.offset(0,0,-2),f.base.offset(0,-3,-22)),"resident"))
            .thenExecute(()->{f.live();s[0]=new Swimmer(f,"sunk_straight",false,true);n[0]=0;})
            .thenWaitUntil(()->h.assertTrue(s[0]!=null&&s[0].done,"swimming straight on: "+s[0]))
            .thenExecute(()->{f.out(s[0].p);s[1]=new Swimmer(f,"sunk_crosser",true,true);n[0]=1;})
            .thenWaitUntil(()->h.assertTrue(s[1]!=null&&s[1].done,"swimming for the doorway: "+s[1]))
            .thenExecute(()->{
                h.assertTrue(s[1].up()&&s[1].least>=100,"a reader swimming for the doorway comes up beyond it on one breath, with air to spare: "+s[1]);
                h.assertTrue(s[0].far<-19&&s[0].aside>2.5,"and the current is no less there: one who only holds straight on is carried past the doorway's side: "+s[0]);
                f.out(s[1].p);s[2]=new Swimmer(f,"sunk_paddler",true,false);n[0]=2;})
            .thenWaitUntil(()->h.assertTrue(s[2]!=null&&s[2].done,"paddling for the doorway: "+s[2]))
            .thenExecute(()->{h.assertTrue(s[2].far<-19.4&&s[2].least>=20,"one who never swims fast gets as far as the doorway on theirs: "+s[2]);n[0]=-1;f.at(s[2].p,.5,0,-2.5);})
            // The hall's own clock shuts the doorway, with a reader waiting on the ledge.
            .thenWaitUntil(()->h.assertTrue(SubmergedDoorway.shut(f.kept()),"the doorway shuts"))
            .thenExecute(()->{s[3]=new Swimmer(f,"sunk_puller",true,true);n[0]=3;})
            .thenWaitUntil(()->h.assertTrue(s[3]!=null&&s[3].done,"swimming for the shut doorway: "+s[3]))
            .thenExecute(()->{
                h.assertTrue(s[3].up()&&s[3].pulls==SubmergedDoorway.PULLS&&s[3].least>=10,"with a piece to pull clear of the doorway first, they still come up beyond it on one breath, and a little over: "+s[3]);
                for(var x:s)h.assertTrue(x.sent==0&&x.told>0,"nothing takes the place of a swimmer's own motion: "+x);
                for(var e:f.shown())if(e instanceof Interaction box&&SubmergedDoorway.index(box)==s[3].piece)h.assertTrue(box.getBoundingBox().getXsize()>1.1||box.getBoundingBox().getYsize()<1,"the piece pulled clear is taken hold of by its own size again: "+box.getBoundingBox());})
            .thenSucceed();
    }
    @AfterBatch(batch="sunk_crossing") public static void crossingDone(ServerLevel l){close();}

    /** 0.4.826: the furniture is saved with the hall, and comes back some ticks after its ground does. A reader who goes away and comes back finds
     * one of each piece, and not the old lot with new ones beside it. */
    @GameTest(template="empty",batch="sunk_return",timeoutTicks=8000)
    public static void comingBackToTheHallFindsOneOfEachPiece(GameTestHelper h){
        var f=live(h,173500);var p=new ServerPlayer[1];int all=SubmergedDoorway.PIECES.length*2+2;long[] back={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{f.live();p[0]=f.reader("sunk_return",.5,0,-2.5);})
            .thenWaitUntil(()->h.assertTrue(f.shown().size()==all,"the room is furnished for its reader: "+f.shown().size()))
            .thenExecute(()->{f.out(p[0]);f.chunks.close();})
            .thenWaitUntil(()->h.assertTrue(f.ground(false),"with nobody in it the hall's ground unloads"))
            .thenExecute(()->{f.at(p[0],.5,0,-2.5);back[0]=f.level.getGameTime();})
            // 0.4.827: until the hall itself has gone on for a second with all its ground there. The ground a reader comes back to is held for them
            // by one ticket and then by another, and part of it can be away between the two for a few of the suite's short ticks.
            .thenWaitUntil(()->h.assertTrue(f.ground(true)&&f.kept().getLong("Seen")>back[0]+20,"and is there again, with all that was saved in it, for the reader who comes back"))
            .thenExecute(()->h.assertTrue(f.shown().size()==all,"four pieces with their boxes, the weed and the lamp, once each: "+f.shown().size()+" for "+all))
            // Should another lot come to stand there all the same, it goes.
            .thenExecute(()->{for(var e:f.shown()){var t=new CompoundTag();e.save(t);t.remove("UUID");f.level.addFreshEntity(net.minecraft.world.entity.EntityType.loadEntityRecursive(t,f.level,x->x));}
                h.assertTrue(f.shown().size()==all*2,"twice over: "+f.shown().size());})
            .thenWaitUntil(()->h.assertTrue(f.shown().size()==all,"and once each again: "+f.shown().size()))
            .thenSucceed();
    }
    @AfterBatch(batch="sunk_return") public static void returnDone(ServerLevel l){close();}

    /** 0.4.826: a hall is ticked for whoever is in it, so the last reader out was gone before anything looked for them. They leave its ropes on
     * their hooks like anybody else, and go with the lead that is theirs. */
    @GameTest(template="empty",batch="sunk_alone",timeoutTicks=2400)
    public static void aReaderAloneLeavesTheHallsRopesInIt(GameTestHelper h){
        var f=live(h,174500);var p=new ServerPlayer[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{
                f.live();p[0]=f.reader("sunk_alone",-3.5,0,-2.5);p[0].getInventory().add(new ItemStack(Items.LEAD));p[0].getInventory().selected=8;
                for(int z:SubmergedDoorway.HOOKS)f.click(p[0],f.base.offset(-5,1,z));
                h.assertTrue(ropes(p[0])==3,"three ropes off their hooks: "+ropes(p[0]));})
            .thenIdle(3).thenExecute(()->{NativeTestPlayers.messages(p[0]);f.out(p[0]);})
            .thenIdle(3).thenExecute(()->{
                int kept=ropes(p[0]),leads=p[0].getInventory().countItem(Items.LEAD)-kept;var said=NativeTestPlayers.messages(p[0]);
                h.assertTrue(kept==0&&leads==1,"the only reader in the hall goes out of it without its ropes, and with their own lead: ropes "+kept+", leads "+leads);
                for(int z:SubmergedDoorway.HOOKS)h.assertTrue(f.rope(z),"and each is back on its hook: "+z);
                h.assertTrue(said.stream().anyMatch(x->x.contains("back on its hook")),"they are told: "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="sunk_alone") public static void aloneDone(ServerLevel l){close();}
    private static int ropes(ServerPlayer p){int n=0;for(int k=0;k<p.getInventory().getContainerSize();k++){var s=p.getInventory().getItem(k);if(SubmergedDoorway.hallRope(s))n+=s.getCount();}return n;}

    /** What the crosshair is on, as the reader's own client works it out (GameRenderer.pick): the nearest block in reach, or something strictly nearer than it. */
    private static HitResult pick(ServerPlayer p){
        double reach=Math.max(p.blockInteractionRange(),p.entityInteractionRange());var eye=p.getEyePosition();var block=p.pick(reach,1F,false);
        double far=block.getLocation().distanceToSqr(eye);var ray=p.getViewVector(1F).scale(block.getType()==HitResult.Type.MISS?reach:Math.sqrt(far));
        var e=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p,eye,eye.add(ray),p.getBoundingBox().expandTowards(ray).inflate(1),x->!x.isSpectator()&&x.isPickable(),far);
        return e!=null&&e.getLocation().distanceToSqr(eye)<far?e.getLocation().closerThan(eye,p.entityInteractionRange())?e:null:block;
    }
    /** That click, as the server takes it. */
    private static void press(ServerPlayer p){
        var hit=pick(p);
        if(hit instanceof EntityHitResult e)p.interactOn(e.getEntity(),InteractionHand.MAIN_HAND);
        else if(hit instanceof BlockHitResult b&&b.getType()==HitResult.Type.BLOCK)p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,b);
    }

    /** 0.4.826: whichever piece in the doorway a reader has their crosshair on is the one their hand pulls, from the room and from the channel
     * beyond. What shuts a cell used to stop a hand before the crate in it, and the door's broad box covered the pieces beside it. */
    @GameTest(template="empty",batch="sunk_grip",timeoutTicks=2400)
    public static void aHandOnALodgedPiecePullsThatPiece(GameTestHelper h){
        var f=new Fixture(h,175500);
        f.run(()->{
            var l=f.level;var b=f.base;for(int n=0;n<SubmergedDoorway.DOORWAY.length;n++)f.turnAndSettle();
            h.assertTrue(SubmergedDoorway.shut(f.room),"the doorway is shut");SubmergedDoorway.show(l,b,f.room);var shut=f.room.copy();
            var p=f.reader("sunk_grip",.5,-4,-18.5);
            var wrong=new ArrayList<String>();int tried=0;
            for(int i=0;i<SubmergedDoorway.PIECES.length;i++){
                if(SubmergedDoorway.mode(shut,i)!=SubmergedDoorway.LODGED)continue;
                double x=SubmergedDoorway.DOORWAY[SubmergedDoorway.slot(shut,i)]+.5;int missed=0,of=0;
                // From the pool and from the channel beyond, a little to either side, at the middle of the piece and near its edges.
                for(double z:new double[]{-18.2,-21.7})for(double off:new double[]{-.6,0,.6})for(double ax:new double[]{-.35,0,.35})for(double ay:new double[]{-.3,0,.3}){
                    var eye=new Vec3(b.getX()+x+off,b.getY()-2.5,b.getZ()+z);f.at(p,x+off,-2.5-p.getEyeHeight(),z);
                    var d=new Vec3(b.getX()+x+ax,b.getY()-2.5+ay,b.getZ()+(z>-20?-20:-21)).subtract(eye);
                    p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));p.setXRot((float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z))));p.setYHeadRot(p.getYRot());
                    f.keep(shut.copy());press(p);of++;tried++;if(SubmergedDoorway.pulls(f.kept(),i)!=1)missed++;
                }
                if(missed>0)wrong.add(SubmergedDoorway.PIECES[i]+" "+missed+" of "+of);
            }
            h.assertTrue(tried==54*3&&wrong.isEmpty(),"a hand on a piece lodged in the doorway pulls that piece; it does not for "+wrong);
        });
    }

    /** 0.4.826: a reader in creative, alone in the hall: the room lives round them, and neither takes their breath nor carries them. */
    @GameTest(template="empty",batch="sunk_creative",timeoutTicks=2400)
    public static void theRoomIsThereForAReaderInCreativeToo(GameTestHelper h){
        var f=live(h,176500);var p=new ServerPlayer[1];int all=SubmergedDoorway.PIECES.length*2+2;
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{f.live();p[0]=f.reader("sunk_creative",.5,-3,-15.5);p[0].setGameMode(net.minecraft.world.level.GameType.CREATIVE);NativeTestPlayers.packets(p[0]);})
            .thenIdle(10).thenExecute(()->h.assertTrue(f.shown().size()==all&&SubmergedDoorway.where(f.kept(),3).x!=SubmergedDoorway.where(new CompoundTag(),3).x,"alone in the hall in creative, the furniture is afloat round them and drifts: "+f.shown().size()+" of "+all+" there"));
        // The crate pushed there and back until all the breath it costs is gone.
        for(int n=0;n<6;n++){int way=n%2*180;seq=seq.thenExecute(()->{p[0].setYRot(way);p[0].setXRot(0);f.handle(p[0],2);}).thenIdle(SubmergedDoorway.HANDS+1);}
        seq.thenExecute(()->{
                h.assertTrue(p[0].getAirSupply()<=0&&p[0].getZ()<f.base.getZ()-15,"nobody in creative drowns, so the water does not take them back to the ledge: air "+p[0].getAirSupply()+", at "+(p[0].getZ()-f.base.getZ()));
                h.assertTrue(words(p[0],f.base).isEmpty(),"and the current leaves them alone");})
            .thenSucceed();
    }
    @AfterBatch(batch="sunk_creative") public static void creativeDone(ServerLevel l){close();}

    /** 0.4.826: a lead of a reader's own tied to a piece is not the hall's to keep: the room put right, it lies on the ledge for them. */
    @GameTest(template="empty",batch="sunk_own_lead",timeoutTicks=2400)
    public static void aReadersOwnLeadIsThereWhenTheyComeBack(GameTestHelper h){
        var f=live(h,177500);var p=new ServerPlayer[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(f.level,f.base.offset(0,0,-2),f.base.offset(0,0,-15)),"resident")).thenExecute(()->{
                f.live();p[0]=f.reader("sunk_own_lead",.5,-3,-10.5);p[0].getInventory().selected=0;f.click(p[0],f.base.offset(-5,1,SubmergedDoorway.HOOKS[0]));
                h.assertTrue(ropes(p[0])==1&&SubmergedDoorway.hallRope(p[0].getMainHandItem()),"a rope of the hall's, in the hand");})
            .thenIdle(3).thenExecute(()->{f.handle(p[0],0);h.assertTrue(SubmergedDoorway.mode(f.kept(),0)==SubmergedDoorway.TIED&&p[0].getMainHandItem().isEmpty(),"it ties the armchair");
                p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.LEAD));})
            .thenIdle(SubmergedDoorway.HANDS+1).thenExecute(()->{f.handle(p[0],1);h.assertTrue(SubmergedDoorway.mode(f.kept(),1)==SubmergedDoorway.TIED&&p[0].getMainHandItem().isEmpty(),"and their own lead ties the door");f.out(p[0]);})
            .thenIdle(SubmergedDoorway.AWAY+10).thenExecute(()->f.at(p[0],.5,0,-2.5))
            .thenIdle(5).thenExecute(()->{
                h.assertTrue(SubmergedDoorway.mode(f.kept(),0)==SubmergedDoorway.FREE&&f.rope(SubmergedDoorway.HOOKS[0]),"the room has been put right");
                var lying=f.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(f.base).inflate(30),e->e.getItem().is(Items.LEAD));
                h.assertTrue(lying.size()==1&&lying.getFirst().getItem().getCount()==1&&!SubmergedDoorway.hallRope(lying.getFirst().getItem())&&lying.getFirst().getZ()>f.base.getZ()+SubmergedDoorway.LEDGE,
                    "and the lead that was theirs lies on the ledge for them, the hall's own on its hook: "+lying.stream().map(e->e.getItem()+" at "+e.position().subtract(f.base.getX(),f.base.getY(),f.base.getZ())).toList());})
            .thenSucceed();
    }
    @AfterBatch(batch="sunk_own_lead") public static void ownLeadDone(ServerLevel l){close();}
}
