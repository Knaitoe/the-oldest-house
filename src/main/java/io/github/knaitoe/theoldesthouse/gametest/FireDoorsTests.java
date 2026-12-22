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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.*;

/** 0.4.804, the closing fire doors: the closers and the chain, wedges and the bays, and what comes from behind. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class FireDoorsTests {
    private FireDoorsTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.FIRE_DOORS;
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
        ServerPlayer reader(String name,double x,double z){var p=NativeTestPlayers.survival(h,name);readers.add(p);p.teleportTo(level,base.getX()+x,base.getY(),base.getZ()+z,180,0);p.setNoGravity(true);ready(p);return p;}
        static void ready(ServerPlayer p){p.hasChangedDimension();p.invulnerableTime=0;try{var f=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");f.setAccessible(true);f.setInt(p,0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
        void place(ServerPlayer p,double x,double z){p.teleportTo(level,base.getX()+x,base.getY(),base.getZ()+z,180,0);}
        boolean open(int i){var s=level.getBlockState(base.offset(0,0,FireDoors.DOORS[i]));return FireDoorBlock.is(s)&&s.getValue(FireDoorBlock.OPEN);}
        void doors(int ticks,List<ServerPlayer> by){for(int t=0;t<ticks;t++)FireDoors.doors(level,base,room,by);}
        void run(Runnable r){run(r,new BlockPos[0]);}
        void run(Runnable r,BlockPos... ticking){h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.entityTicking(level,ticking),"resident")).thenExecute(()->{try{HallwayVariants.build(level,base,P);r.run();}finally{close();}}).thenSucceed();}
        /** The hall as it stands in the House: built, and ticked by the server for whoever is in it. */
        Fixture live(){HallwayVariants.build(level,base,P);var d=LabyrinthData.get(level.getServer());d.setBuilt(LabyrinthBuilder.VERSION,origin);d.setReady(P.id(),true);return this;}
        /** The hall's own record as the House keeps it. */
        CompoundTag kept(){return HallwayHazards.state(level,base);}
        /** Out of the hall altogether, as a door takes a reader from wherever they stand. */
        void out(ServerPlayer p){var to=h.absolutePos(BlockPos.ZERO);p.teleportTo(h.getLevel(),to.getX()+.5,to.getY()+2,to.getZ()+.5,0,0);p.hasChangedDimension();}
        void back(ServerPlayer p,double x,double z){place(p,x,z);p.hasChangedDimension();}
        /** A right-click with what is in the main hand on a block of the hall, by its place in it. */
        void click(ServerPlayer p,int x,int y,int z){var at=base.offset(x,y,z);p.gameMode.useItemOn(p,level,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),net.minecraft.core.Direction.SOUTH,at,false));}
        int left(int door,int dz){return level.getBlockState(base.offset(FireDoors.BAY_X,0,FireDoors.DOORS[door]+dz)).getValue(WedgeStoreBlock.LEFT);}
        List<ItemEntity> lying(){return level.getEntitiesOfClass(ItemEntity.class,new AABB(base.getX()-5,base.getY()-2,base.getZ()-56,base.getX()+5,base.getY()+4,base.getZ()+2));}
        @Override public void close(){for(var p:readers)NativeTestPlayers.remove(p);chunks.close();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);}
    }

    /** "Heavy doors on closers": a shut door swings open slowly, stands open while a reader is by it, and bangs shut once nobody is;
     * a bang starts the next door ahead closing, whoever is by it; nothing shuts on a reader in the doorway. */
    @GameTest(template="empty",batch="fire_doors_closers",timeoutTicks=600)
    public static void theDoorsCloseAndTheNextOneFollows(GameTestHelper h){
        var f=new Fixture(h,150000);
        f.run(()->{
            h.assertTrue(HallwayVariants.hazard(P)&&HallwayVariants.firstDepth(P)==9&&HallwayVariants.weight(P,9)==7&&TrialMarks.name(P).equals("the doors that shut behind"),"a mid hazard with its own mark");
            for(int i=0;i<FireDoors.DOORS.length;i++)h.assertTrue(!f.open(i),"every door starts shut: "+i);
            var s=f.level.getBlockState(f.base.offset(-1,1,FireDoors.DOORS[0]));
            h.assertTrue(FireDoorBlock.is(s)&&s.getValue(FireDoorBlock.HALF)==DoubleBlockHalf.UPPER&&!s.getCollisionShape(f.level,f.base).isEmpty(),"a shut door stops a reader");
            var p=f.reader("fire_a",.5,-6.5);var q=f.reader("fire_b",.5,-14.5);
            var panel=f.base.offset(0,1,FireDoors.DOORS[0]);
            p.setYRot(180);p.setShiftKeyDown(true);
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);
            var gap=f.level.getBlockState(panel);
            h.assertTrue(gap.getValue(FireDoorBlock.AJAR)&&!gap.getCollisionShape(f.level,panel).isEmpty(),"an eye fits, a body does not");
            var eye=new AABB(.45,.25,.4,.55,.75,.6);
            h.assertTrue(gap.getShape(f.level,panel).toAabbs().stream().noneMatch(eye::intersects),"the opening has a center sightline");
            f.doors(5,List.of(p,q));h.assertTrue(FireDoors.state(f.room,0)==FireDoors.AJAR,"hold the crack");
            f.doors(1,List.of(q));h.assertTrue(FireDoors.state(f.room,0)==FireDoors.SHUT&&!f.level.getBlockState(panel).getValue(FireDoorBlock.AJAR),"the reader left, the latch catches");
            p.setShiftKeyDown(false);
            h.assertTrue(FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY)&&FireDoors.state(f.room,0)==FireDoors.OPENING,"a right-click starts it swinging");
            f.doors(FireDoors.SWING-1,List.of(p));h.assertTrue(!f.open(0),"it takes a second to swing");
            f.doors(1,List.of(p));h.assertTrue(f.open(0)&&FireDoors.state(f.room,0)==FireDoors.OPEN,"then it is open");
            f.doors(200,List.of(p));h.assertTrue(f.open(0),"it stands open while a reader is by it");
            FireDoors.act(f.level,f.base,f.room,1,q,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of(p,q));h.assertTrue(f.open(1),"the next one opened");
            f.place(p,.5,-12.5);f.doors(FireDoors.CLOSE-1,List.of(p,q));h.assertTrue(f.open(0),"with nobody by it, the closer takes three seconds");
            f.doors(1,List.of(p,q));h.assertTrue(!f.open(0)&&FireDoors.forced(f.room,1),"it bangs, and the next door ahead starts closing");
            q.setYRot(180);q.setShiftKeyDown(true);int left=FireDoors.timer(f.room,1);
            f.doors(FireDoors.BRACE,List.of(q,p));h.assertTrue(FireDoors.timer(f.room,1)==left,"a hand keeps the next door from closing");
            f.doors(1,List.of(q,p));h.assertTrue(FireDoors.timer(f.room,1)==left-1,"the closer wins after three seconds");
            q.setShiftKeyDown(false);
            f.place(q,.5,-15.5);f.doors(FireDoors.CLOSE+20,List.of(p,q));h.assertTrue(f.open(1),"but not on a reader standing in the doorway");
            f.place(q,.5,-14.5);f.doors(FireDoors.CLOSE,List.of(p,q));h.assertTrue(!f.open(1),"then shut, though they are by it");
        });
    }

    /**
     * 0.4.826: "Crouch close, empty-handed", the hall's own line says, and the hand the door asks about is the one laid on it. The game
     * keeps a crouched hand off a block while there is anything in either hand, so for a reader with a light in the other one neither
     * the crack nor closing an open door by hand did anything at all.
     */
    @GameTest(template="empty",batch="fire_doors_hands",timeoutTicks=600)
    public static void aLightInTheOtherHandDoesNotKeepTheDoorsFromACrouchedOne(GameTestHelper h){
        var f=new Fixture(h,155000);
        f.run(()->{
            var p=f.reader("fire_light",.5,-6.5);p.setShiftKeyDown(true);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(net.minecraft.world.item.Items.TORCH));
            click(f,p);h.assertTrue(FireDoors.state(HallwayHazards.state(f.level,f.base),0)==FireDoors.AJAR,"the door opens a crack: "+FireDoors.state(HallwayHazards.state(f.level,f.base),0));
            p.setShiftKeyDown(false);click(f,p);
            var room=HallwayHazards.state(f.level,f.base);for(int t=0;t<FireDoors.SWING;t++)FireDoors.doors(f.level,f.base,room,List.of(p));
            LabyrinthData.get(f.level.getServer()).setStateEntry(HallwayHazards.STATE,Long.toString(f.base.asLong()),room);
            h.assertTrue(f.open(0),"then wide, for a hand that does not crouch");
            p.setShiftKeyDown(true);click(f,p);
            h.assertTrue(!f.open(0)&&FireDoors.state(HallwayHazards.state(f.level,f.base),0)==FireDoors.SHUT,"and it is closed again by hand");
        });
    }
    /** A right click on the first door as the game sends it: the main hand first, then the other hand if that did nothing. */
    private static void click(Fixture f,ServerPlayer p){
        var at=f.base.offset(0,0,FireDoors.DOORS[0]);var hit=new net.minecraft.world.phys.BlockHitResult(at.getCenter(),net.minecraft.core.Direction.SOUTH,at,false);
        for(var hand:InteractionHand.values())if(p.gameMode.useItemOn(p,f.level,p.getItemInHand(hand),hand,hit).consumesAction())return;
    }

    /** "You can wedge them with nearby objects": the bays give wedges, an extinguisher and a chair; anything of them holds an open
     * door; a held door kicked loose bangs at once and the wedge drops; a chair is carried at half pace. */
    @GameTest(template="empty",batch="fire_doors_wedges",timeoutTicks=600)
    public static void wedgesHoldTheDoors(GameTestHelper h){
        var f=new Fixture(h,151000);
        f.run(()->{
            var p=f.reader("fire_c",.5,-4.5);int d=FireDoors.DOORS[0];
            var box=f.base.offset(FireDoors.BAY_X,0,d+5);var chair=f.base.offset(FireDoors.BAY_X,0,d+3);var ext=f.base.offset(FireDoors.BAY_X,0,d+4);
            h.assertTrue(FireDoors.take(f.level,box,p)&&FireDoors.take(f.level,box,p)&&FireDoors.take(f.level,box,p)&&p.getInventory().countItem(TraceRegistry.WEDGE.get())==2,"two wedges in the box");
            FireDoors.take(f.level,ext,p);FireDoors.take(f.level,chair,p);
            h.assertTrue(p.getInventory().countItem(OrdinaryHallRegistry.EXTINGUISHER.get())==1&&p.getInventory().countItem(OrdinaryHallRegistry.CHAIR.get())==1,"an extinguisher and a chair");
            // FD-04: the chair's cost is the carrying, not the holding: one put away in the bag still slows; wedges never do.
            p.getInventory().clearContent();p.getInventory().selected=0;p.getInventory().setItem(0,new ItemStack(TraceRegistry.WEDGE.get(),2));
            FireDoors.tick(f.level,f.base,f.room,List.of(p));
            h.assertTrue(p.getEffect(MobEffects.MOVEMENT_SLOWDOWN)==null,"wedges cost nothing to carry");
            p.getInventory().setItem(5,new ItemStack(OrdinaryHallRegistry.CHAIR.get()));
            FireDoors.tick(f.level,f.base,f.room,List.of(p));
            var bagged=p.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            h.assertTrue(bagged!=null&&bagged.getAmplifier()>=2,"a chair put away is still carried slowly");
            p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            p.getInventory().clearContent();p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(OrdinaryHallRegistry.CHAIR.get()));
            FireDoors.tick(f.level,f.base,f.room,List.of(p));var slow=p.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            h.assertTrue(slow!=null&&slow.getAmplifier()>=2,"carrying a chair is slow");
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of(p));
            h.assertTrue(FireDoors.act(f.level,f.base,f.room,0,p,p.getMainHandItem())&&FireDoors.wedge(f.room,0)==FireDoorBlock.Wedge.CHAIR&&p.getMainHandItem().isEmpty(),"the chair is put under the door");
            h.assertTrue(FireDoors.held(f.room,p.getUUID()),"the reader has held a door");
            var mid=f.level.getBlockState(f.base.offset(0,0,d));h.assertTrue(mid.getValue(FireDoorBlock.WEDGE)==FireDoorBlock.Wedge.CHAIR,"the chair is there to see");
            f.place(p,.5,-30.5);f.doors(FireDoors.CLOSE*3,List.of(p));h.assertTrue(f.open(0),"a held door stays open with nobody by it");
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);
            h.assertTrue(!f.open(0)&&FireDoors.wedge(f.room,0)==FireDoorBlock.Wedge.NONE,"kicked loose, it bangs at once");
            h.assertTrue(!f.level.getEntitiesOfClass(ItemEntity.class,new AABB(f.base.offset(0,0,d)).inflate(3),e->e.getItem().is(OrdinaryHallRegistry.CHAIR.get())).isEmpty(),"and the chair lies by it");
            var q=f.reader("fire_d",.5,-4.5);
            h.assertTrue(!FireDoors.held(f.room,q.getUUID()),"each reader's own");
        });
    }

    /** "Anything approaching from behind": nothing comes until a reader is through the third door; it steps closer, a shut door holds
     * it four seconds and then bangs open; reaching a reader it throws them through the next door, for three hearts and never the last,
     * and every door behind them bangs shut. */
    @GameTest(template="empty",batch="fire_doors_behind",timeoutTicks=800)
    public static void somethingComesFromBehind(GameTestHelper h){
        var f=new Fixture(h,152000);
        f.run(()->{
            var p=f.reader("fire_e",.5,-20.5);
            for(int t=0;t<100;t++)FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(!FireDoors.coming(f.room),"the first stretches are safe");
            f.place(p,.5,-25.5);FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(FireDoors.coming(f.room)&&FireDoors.behind(f.room)==0,"once through the third door, something starts from the way in");
            for(int t=0;t<FireDoors.PACE*3;t++)FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(FireDoors.behind(f.room)==-3,"a step at a time: "+FireDoors.behind(f.room));
            f.room.putInt("FZ",FireDoors.DOORS[0]+1);
            for(int t=0;t<FireDoors.HOLD-FireDoors.PACE;t++)FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(FireDoors.behind(f.room)==FireDoors.DOORS[0]+1&&!f.open(0),"a shut door holds it");
            for(int t=0;t<FireDoors.PACE*2;t++)FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(f.open(0)&&FireDoors.behind(f.room)<=FireDoors.DOORS[0],"then it bangs open and comes on");
            f.place(p,.5,-17.5);var chair=new ItemStack(OrdinaryHallRegistry.CHAIR.get());
            FireDoors.act(f.level,f.base,f.room,1,p,chair);
            h.assertTrue(chair.isEmpty()&&FireDoors.barricaded(f.room,1)&&!f.open(1),"one chair bars the closed door behind us");
            f.place(p,.5,-25.5);f.room.putInt("FZ",FireDoors.DOORS[1]+1);f.room.putInt("FT",0);
            for(int t=0;t<FireDoors.HOLD+FireDoors.PACE;t++)FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(!f.open(1)&&FireDoors.barricaded(f.room,1),"the chair holds longer than a bare door");
            for(int t=0;t<FireDoors.CHAIR_HOLD;t++)FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(f.open(1)&&!FireDoors.barricaded(f.room,1),"even a barred door gives way");
            h.assertTrue(f.level.getEntitiesOfClass(ItemEntity.class,new AABB(f.base.offset(0,0,FireDoors.DOORS[1])).inflate(3),e->e.getItem().is(OrdinaryHallRegistry.CHAIR.get())).size()==1,"one chair comes loose");
            f.doors(FireDoors.CLOSE,List.of());
            // Two doors behind the reader open, one held; it reaches them.
            FireDoors.act(f.level,f.base,f.room,1,p,ItemStack.EMPTY);FireDoors.act(f.level,f.base,f.room,2,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of());
            FireDoors.act(f.level,f.base,f.room,1,p,new ItemStack(TraceRegistry.WEDGE.get()));
            p.setHealth(20F);f.room.putInt("FZ",-24);f.room.putInt("FT",FireDoors.PACE-1);f.place(p,.5,-25.5);
            FireDoors.follow(f.level,f.base,f.room,List.of(p));
            h.assertTrue(p.getHealth()==20F-FireDoors.THROW,"three hearts: "+p.getHealth());
            h.assertTrue(f.open(3)&&p.getZ()<f.base.getZ()+FireDoors.DOORS[3],"thrown through the next door ahead");
            for(int i=0;i<3;i++)h.assertTrue(!f.open(i)&&FireDoors.wedge(f.room,i)==FireDoorBlock.Wedge.NONE,"every door behind bangs shut, held or not: "+i);
            h.assertTrue(FireDoors.behind(f.room)==0,"and it starts again from the way in");
            p.setHealth(2F);Fixture.ready(p);f.place(p,.5,-36.5);f.room.putInt("FZ",-35);
            h.assertTrue(FireDoors.thrown(f.level,f.base,f.room,p)&&p.getHealth()==1F&&p.isAlive(),"never the last heart");
            f.place(p,.5,-50.5);h.assertTrue(!FireDoors.thrown(f.level,f.base,f.room,p),"past the last door it cannot throw them on");
        });
    }

    /** No door shuts on anyone in its doorway, whoever that is (here a player the doors are not counting among their readers):
     * not by its closer, not kicked loose, not when what comes from behind throws a reader on and the doors behind them bang.
     * Each shuts once its doorway is clear. */
    @GameTest(template="empty",batch="fire_doors_occupied",timeoutTicks=800)
    public static void noDoorShutsOnAnyoneInIt(GameTestHelper h){
        var f=new Fixture(h,153000);
        f.run(()->{
            var p=f.reader("fire_g",.5,-4.5);int d0=FireDoors.DOORS[0];var other=f.reader("fire_i",.5,d0+.5);
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of());
            f.place(p,.5,2.5);f.doors(FireDoors.CLOSE+40,List.of(p));
            h.assertTrue(f.open(0),"the closer does not shut it on someone in the doorway");
            f.place(other,.5,d0+3.5);f.doors(2,List.of(p));
            h.assertTrue(!f.open(0),"and shuts once the doorway is clear");
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of());
            FireDoors.act(f.level,f.base,f.room,0,p,new ItemStack(TraceRegistry.WEDGE.get()));
            f.place(other,.5,d0+.5);
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);
            h.assertTrue(f.open(0)&&FireDoors.wedge(f.room,0)==FireDoorBlock.Wedge.NONE,"kicked loose with someone in the doorway: the wedge goes, the door waits");
            f.place(other,.5,d0+3.5);f.doors(2,List.of(p));
            h.assertTrue(!f.open(0),"then bangs once it is clear");
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);FireDoors.act(f.level,f.base,f.room,1,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of());
            f.place(other,.5,d0+.5);f.place(p,.5,-18.5);f.room.putInt("FZ",-17);
            h.assertTrue(FireDoors.thrown(f.level,f.base,f.room,p),"thrown on");
            h.assertTrue(f.open(0)&&!f.open(1),"the door behind with someone in it stays open; the clear one bangs");
            f.place(other,.5,2.5);f.doors(2,List.of(p));
            h.assertTrue(!f.open(0),"and it shuts once they are out of it");
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of());
            f.place(other,.5,d0+.5);FireDoors.reset(f.level,f.base,f.room);
            h.assertTrue(f.open(0),"reset waits for someone in the doorway");
            f.place(other,.5,2.5);f.doors(2,List.of());h.assertTrue(!f.open(0),"reset door shuts when clear");
        });
    }

    /** A door is held by whoever wedged it, only while their wedge is in it: knocked loose by someone else, it is not theirs at the end.
     * What comes from the bays belongs to the hall: carried out at the far end, it is left by the last door, so the bays never fill twice. */
    @GameTest(template="empty",batch="fire_doors_kept",timeoutTicks=600)
    public static void aHeldDoorIsTheirsOnlyWhileItIsHeld(GameTestHelper h){
        var f=new Fixture(h,154000);
        f.run(()->{
            var p=f.reader("fire_j",.5,-4.5);var q=f.reader("fire_k",.5,-6.5);int d=FireDoors.DOORS[0];
            FireDoors.take(f.level,f.base.offset(FireDoors.BAY_X,0,d+5),p);
            FireDoors.act(f.level,f.base,f.room,0,p,ItemStack.EMPTY);f.doors(FireDoors.SWING,List.of());
            FireDoors.act(f.level,f.base,f.room,0,p,p.getInventory().items.stream().filter(x->x.is(TraceRegistry.WEDGE.get())).findFirst().orElseThrow());
            h.assertTrue(FireDoors.holding(f.room,p.getUUID())&&FireDoors.held(f.room,p.getUUID()),"held by them");
            FireDoors.act(f.level,f.base,f.room,0,q,ItemStack.EMPTY);
            h.assertTrue(!FireDoors.holding(f.room,p.getUUID()),"knocked loose by someone else, it is no longer held by them");
            var last=f.base.offset(FireDoors.BAY_X,0,FireDoors.DOORS[FireDoors.DOORS.length-1]+5);f.level.setBlock(last,f.level.getBlockState(last).setValue(WedgeStoreBlock.LEFT,0),3);int before=0;
            FireDoors.take(f.level,f.base.offset(FireDoors.BAY_X,0,d+5),q);
            h.assertTrue(q.getInventory().countItem(TraceRegistry.WEDGE.get())==1,"a wedge from the bay");
            f.place(q,.5,FireDoors.FAR-.5);FireDoors.tick(f.level,f.base,f.room,List.of(q));
            h.assertTrue(q.getInventory().countItem(TraceRegistry.WEDGE.get())==0,"left in the hall at the far end");
            h.assertTrue(f.level.getBlockState(f.base.offset(FireDoors.BAY_X,0,FireDoors.DOORS[FireDoors.DOORS.length-1]+5)).getValue(WedgeStoreBlock.LEFT)==Math.min(2,before+1),"by the last door");
            var own=new ItemStack(TraceRegistry.WEDGE.get());p.getInventory().add(own);f.place(p,.5,FireDoors.FAR-.5);FireDoors.tick(f.level,f.base,f.room,List.of(p));
            h.assertTrue(p.getInventory().countItem(TraceRegistry.WEDGE.get())>=1,"a reader's own wedge from elsewhere is theirs to keep");
        });
    }

    // ---- 0.4.826: the hall as a reader meets it, on the server's own clock ----

    private static Fixture active;
    private static Fixture live(GameTestHelper h,int at){active=new Fixture(h,at);return active;}
    private static void close(){if(active==null)return;for(var e:active.lying())e.discard();active.close();active=null;}
    private static int halls(ServerPlayer p){int n=0;for(int k=0;k<p.getInventory().getContainerSize();k++){var s=p.getInventory().getItem(k);if(!s.isEmpty()&&FireDoors.hallItem(s))n+=s.getCount();}return n;}

    /** 0.4.826: what comes from behind is for a reader who has gone through the third door from the near side, until they are past the last. One who
     * comes back in by the far door has nothing coming at them, all the way to the way in, and neither has one who turns back from beyond the last. */
    @GameTest(template="empty",batch="fire_doors_walk_back",timeoutTicks=800)
    public static void nothingComesAtAReaderWalkingBackIn(GameTestHelper h){
        var f=new Fixture(h,178500);
        f.run(()->{
            var p=f.reader("fire_back",.5,-52.5);p.setHealth(20F);boolean came=false;int t=0;double met=0;
            for(;t<4000&&p.getZ()-f.base.getZ()<.5&&p.getHealth()==20F;t++){
                f.place(p,.5,p.getZ()-f.base.getZ()+.21);FireDoors.tick(f.level,f.base,f.room,List.of(p));came|=FireDoors.coming(f.room);if(p.getHealth()==20F)met=p.getZ()-f.base.getZ();}
            h.assertTrue(!came&&p.getHealth()==20F&&p.getZ()-f.base.getZ()>=.5,"a reader who comes back in by the far door walks to the way in with nothing coming at them: it came "+came+", they were at "+met+" after "+t+" ticks, health "+p.getHealth()+", now at "+(p.getZ()-f.base.getZ()));
            f.place(p,.5,-20.5);FireDoors.tick(f.level,f.base,f.room,List.of(p));f.place(p,.5,-25.5);FireDoors.tick(f.level,f.base,f.room,List.of(p));
            h.assertTrue(FireDoors.coming(f.room),"turned round and through the third door from the near side, they are followed like anybody");
            f.place(p,.5,-50.5);FireDoors.tick(f.level,f.base,f.room,List.of(p));
            for(t=0;t<4000&&p.getZ()-f.base.getZ()<.5&&p.getHealth()==20F;t++){f.place(p,.5,p.getZ()-f.base.getZ()+.21);FireDoors.tick(f.level,f.base,f.room,List.of(p));}
            h.assertTrue(p.getHealth()==20F&&p.getZ()-f.base.getZ()>=.5,"past the last door they have got away from it: walking back, it goes by them: health "+p.getHealth()+", now at "+(p.getZ()-f.base.getZ()));
        });
    }

    /** 0.4.826: two readers at different depths: it starts for the one who is through the third door, a stretch beyond the friend who has only just
     * come in, and goes by the friend without touching them, at first and when it starts over; then it is behind the friend in their turn. */
    @GameTest(template="empty",batch="fire_doors_friend",timeoutTicks=800)
    public static void whatComesBehindOneReaderPassesOverAFriendJustIn(GameTestHelper h){
        var f=new Fixture(h,179500);
        f.run(()->{
            var first=f.reader("fire_first",.5,-20.5);var friend=f.reader("fire_friend",.5,-1.5);var both=List.of(first,friend);first.setHealth(20F);friend.setHealth(20F);
            FireDoors.follow(f.level,f.base,f.room,both);f.place(first,.5,-25.5);
            for(int t=0;t<=FireDoors.PACE;t++)FireDoors.follow(f.level,f.base,f.room,both);
            h.assertTrue(friend.getHealth()==20F&&friend.getZ()-f.base.getZ()==-1.5,"a friend who has only just come in is left where they stand, unhurt: health "+friend.getHealth()+" at "+(friend.getZ()-f.base.getZ()));
            h.assertTrue(FireDoors.coming(f.room)&&FireDoors.behind(f.room)<=-2-8&&FireDoors.behind(f.room)>-25,"it starts for the reader who is through the third door, no nearer than a stretch to the friend: "+FireDoors.behind(f.room));
            int t=0;for(;t<3000&&first.getHealth()==20F;t++)FireDoors.follow(f.level,f.base,f.room,both);
            h.assertTrue(first.getHealth()==20F-FireDoors.THROW,"and it comes all the way to them: "+first.getHealth()+" after "+t);
            for(t=0;t<FireDoors.PACE*4;t++)FireDoors.follow(f.level,f.base,f.room,both);
            h.assertTrue(friend.getHealth()==20F&&friend.getZ()-f.base.getZ()==-1.5,"starting over, it leaves the friend alone again: "+friend.getHealth());
            // The first goes on past the last door and waits. The friend follows, through the third door, and dawdles there.
            f.place(first,.5,-50.5);f.place(friend,.5,-20.5);FireDoors.follow(f.level,f.base,f.room,both);f.place(friend,.5,-25.5);
            for(t=0;t<6000&&friend.getHealth()==20F;t++)FireDoors.follow(f.level,f.base,f.room,both);
            h.assertTrue(friend.getHealth()==20F-FireDoors.THROW,"through the third door themselves, they have it behind them in their turn: "+friend.getHealth()+", it is at "+FireDoors.behind(f.room));
        });
    }

    /** 0.4.826: the far door is in reach from just past the last fire door, and takes a reader from where they stand. What they have of the hall's stays
     * in its last bay all the same, what is theirs goes with them, and they have been told what is behind them. */
    @GameTest(template="empty",batch="fire_doors_carried",timeoutTicks=2400)
    public static void whatIsTheHallsStaysInItWhicheverDoorIsTaken(GameTestHelper h){
        var f=live(h,180500);var p=new ServerPlayer[1];int last=FireDoors.DOORS.length-1;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{
                f.live();p[0]=f.reader("fire_carrier",.5,-20.5);})
            .thenIdle(2).thenExecute(()->f.place(p[0],.5,-42.5)).thenIdle(2).thenExecute(()->{
                p[0].getInventory().selected=8;p[0].getInventory().add(new ItemStack(TraceRegistry.WEDGE.get()));
                f.click(p[0],FireDoors.BAY_X,0,FireDoors.DOORS[last]+5);f.click(p[0],FireDoors.BAY_X,0,FireDoors.DOORS[last]+4);
                h.assertTrue(halls(p[0])==2&&f.left(last,5)==1&&f.left(last,4)==0,"a wedge and the extinguisher from the last bay: "+halls(p[0]));f.place(p[0],.5,-50.5);NativeTestPlayers.messages(p[0]);})
            // From here the far door is in reach, and it takes them from where they stand.
            .thenIdle(3).thenExecute(()->f.out(p[0])).thenIdle(3).thenExecute(()->{
                var said=NativeTestPlayers.messages(p[0]);int own=p[0].getInventory().countItem(TraceRegistry.WEDGE.get());
                h.assertTrue(halls(p[0])==0&&own==1&&said.stream().anyMatch(x->x.startsWith("Behind you")),"gone through the far door with none of what is the hall's, their own wedge still theirs, and told what is behind them: "+halls(p[0])+" of the hall's, wedges "+own+", "+said);
                h.assertTrue(f.left(last,5)==2&&f.left(last,4)==1,"it is back in the last bay: "+f.left(last,5)+" "+f.left(last,4));})
            .thenSucceed();
    }
    @AfterBatch(batch="fire_doors_carried") public static void carriedDone(ServerLevel l){close();}

    /** 0.4.826: a wedge and a chair of a reader's own, left in the doors, lie by those doors once the hall is put back; a wedge of the hall's left on
     * the floor is gathered up, since its bay has it again. */
    @GameTest(template="empty",batch="fire_doors_own",timeoutTicks=2400)
    public static void aReadersOwnThingsLieInTheHallWhenItIsPutBack(GameTestHelper h){
        var f=live(h,181500);var p=new ServerPlayer[1];int[] at=FireDoors.DOORS;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(f.level,f.base.offset(0,0,-2),f.base.offset(0,0,-20)),"resident")).thenExecute(()->{
                f.live();p[0]=f.reader("fire_owner",.5,-6.5);p[0].getInventory().selected=0;f.click(p[0],0,0,at[0]);})
            .thenIdle(FireDoors.SWING+3).thenExecute(()->{
                h.assertTrue(f.open(0),"the first door is open");p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(TraceRegistry.WEDGE.get()));f.click(p[0],0,0,at[0]);
                h.assertTrue(FireDoors.wedge(f.kept(),0)==FireDoorBlock.Wedge.WEDGE&&p[0].getMainHandItem().isEmpty(),"their own wedge holds it");
                f.place(p[0],.5,-17.5);p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(OrdinaryHallRegistry.CHAIR.get()));f.click(p[0],0,0,at[1]);
                h.assertTrue(FireDoors.barricaded(f.kept(),1)&&p[0].getMainHandItem().isEmpty(),"and their own chair bars the second");
                // One of the hall's wedges is dropped on the floor and left there.
                f.click(p[0],FireDoors.BAY_X,0,at[2]+5);h.assertTrue(halls(p[0])==1,"a wedge of the hall's");
                var hall=p[0].getInventory().items.stream().filter(s->!s.isEmpty()&&FireDoors.hallItem(s)).findFirst().orElseThrow();p[0].drop(hall.split(1),false);
                h.assertTrue(f.lying().size()==1,"dropped");f.out(p[0]);})
            .thenIdle(FireDoors.AWAY+10).thenExecute(()->f.back(p[0],.5,-2.5))
            .thenIdle(5).thenExecute(()->{
                h.assertTrue(!f.open(0)&&FireDoors.wedge(f.kept(),0)==FireDoorBlock.Wedge.NONE&&!FireDoors.barricaded(f.kept(),1)&&f.left(2,5)==2,"the hall has been put back");
                int wedges=0,chairs=0,halls=0;for(var e:f.lying()){var s=e.getItem();if(FireDoors.hallItem(s))halls+=s.getCount();else if(s.is(TraceRegistry.WEDGE.get())&&Math.abs(e.getZ()-f.base.getZ()-at[0])<3)wedges+=s.getCount();else if(s.is(OrdinaryHallRegistry.CHAIR.get())&&Math.abs(e.getZ()-f.base.getZ()-at[1])<3)chairs+=s.getCount();}
                h.assertTrue(wedges==1&&chairs==1&&halls==0,"their own wedge and chair lie by the doors they held, and nothing of the hall's is left on the floor: wedges "+wedges+", chairs "+chairs+", the hall's "+halls);})
            .thenSucceed();
    }
    @AfterBatch(batch="fire_doors_own") public static void ownDone(ServerLevel l){close();}

    /** 0.4.826: a reader in creative, alone in the hall: the doors swing for them like anybody. Nothing comes for them, and a chair does not slow them. */
    @GameTest(template="empty",batch="fire_doors_creative",timeoutTicks=2400)
    public static void aReaderInCreativeOpensTheDoorsAlone(GameTestHelper h){
        var f=live(h,182500);var p=new ServerPlayer[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"resident")).thenExecute(()->{
                f.live();p[0]=f.reader("fire_creative",.5,-6.5);p[0].setGameMode(net.minecraft.world.level.GameType.CREATIVE);p[0].getInventory().selected=0;f.click(p[0],0,0,FireDoors.DOORS[0]);})
            .thenIdle(FireDoors.SWING+5).thenExecute(()->{
                h.assertTrue(f.open(0),"a door right-clicked by a reader alone in creative swings open: its state is "+FireDoors.state(f.kept(),0)+" after "+(FireDoors.SWING+5)+" ticks");
                p[0].getInventory().add(new ItemStack(OrdinaryHallRegistry.CHAIR.get()));f.place(p[0],.5,-20.5);})
            .thenIdle(3).thenExecute(()->f.place(p[0],.5,-25.5)).thenIdle(FireDoors.PACE*3).thenExecute(()->
                h.assertTrue(!FireDoors.coming(f.kept())&&p[0].getEffect(MobEffects.MOVEMENT_SLOWDOWN)==null,"nothing comes for them, and a chair does not slow them"))
            .thenSucceed();
    }
    @AfterBatch(batch="fire_doors_creative") public static void creativeDone(ServerLevel l){close();}
}
