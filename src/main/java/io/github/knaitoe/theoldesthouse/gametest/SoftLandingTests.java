package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** 0.4.802, the Soft Landing: the joists, the carpet that gives, dropped things, the lifted edge, and the fall into the crawlway. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class SoftLandingTests {
    private SoftLandingTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.SOFT_LANDING;
    private static Fixture active;
    private static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel level;final BlockPos origin=new BlockPos(136000,80,136000),base;
        final HouseSavedData oldHouse;final LabyrinthData oldData;final NativeTestChunks chunks=new NativeTestChunks();final List<ServerPlayer> readers=new ArrayList<>();
        Fixture(GameTestHelper h){
            this.h=h;var server=h.getLevel().getServer();level=HouseTestLevel.get(server,NovelRooms.dimension(P));
            oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
            var store=server.overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
            base=LabyrinthPlaces.base(origin,P);var r=P.room();
            chunks.hold(level,new AABB(base.getX()+r.minX()-2,base.getY()+r.minY()-2,base.getZ()+r.minZ()-2,base.getX()+r.maxX()+3,base.getY()+r.maxY()+3,base.getZ()+18));
            active=this;
        }
        void build(){HallwayVariants.build(level,base,P);OnwardDoors.install(level,base,P);var d=LabyrinthData.get(level.getServer());d.setBuilt(LabyrinthBuilder.VERSION,origin);d.setReady(P.id(),true);}
        ServerPlayer reader(String name,double x,double y,double z){var p=NativeTestPlayers.survival(h,name);readers.add(p);put(p,x,y,z);return p;}
        void put(ServerPlayer p,double x,double y,double z){p.teleportTo(level,base.getX()+x,base.getY()+y,base.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);}
        BlockPos at(int x,int y,int z){return base.offset(x,y,z);}
        SoftCarpetBlock.Lay lay(int x,int z){var s=level.getBlockState(at(x,-1,z));return SoftCarpetBlock.is(s)?s.getValue(SoftCarpetBlock.LAY):null;}
        GameTestSequence ready(){return h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"the hall's chunks are resident")).thenExecute(this::build);}
        @Override public void close(){for(var p:readers)NativeTestPlayers.remove(p);chunks.close();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);}
    }
    private static void close(){if(active!=null){active.close();active=null;}}

    /** "Cross using the surviving joists": the joists make a way over, and no straight line along the corridor is safe. */
    @GameTest(template="empty",batch="soft_rules")
    public static void theJoistsBendAcross(GameTestHelper h){
        h.assertTrue(SoftLanding.crossable(),"the joists make a way across the band");
        for(int x=SoftLanding.WEST;x<=SoftLanding.EAST;x++){
            boolean straight=true;for(int z=SoftLanding.BAND_NEAR;z>=SoftLanding.BAND_FAR;z--)straight&=SoftLanding.held(x,z);
            h.assertTrue(!straight,"no straight line is all joist: x "+x);
        }
        h.assertTrue(HallwayVariants.hazard(P)&&HallwayVariants.firstDepth(P)==10&&LabyrinthPacing.physicalTrial(P),"a mid hazard, from depth 10");
        h.assertTrue(TrialMarks.name(P).equals("the carpet over nothing"),"its mark has a name");
        h.succeed();
    }

    /** "Carpet depresses underfoot": over nothing it sinks under a reader, then tears; over a joist it holds; at a run, it goes at once. */
    @GameTest(template="empty",batch="soft_give",timeoutTicks=2400)
    public static void theCarpetGivesOverNothing(GameTestHelper h){
        var f=new Fixture(h);var p=new ServerPlayer[3];
        f.ready().thenExecute(()->{
            h.assertTrue(!SoftLanding.held(1,-10)&&SoftLanding.held(0,-10),"(1,-10) is over nothing, (0,-10) is on a joist");
            p[0]=f.reader("soft_gap",1.5,0,-9.5);p[0].setNoGravity(true);p[1]=f.reader("soft_joist",.5,0,-9.5);p[1].setNoGravity(true);
            SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of(p[0],p[1]));
            h.assertTrue(f.lay(1,-10)==SoftCarpetBlock.Lay.SAG,"over nothing it sinks: "+f.lay(1,-10));
            h.assertTrue(f.lay(0,-10)==SoftCarpetBlock.Lay.FLAT,"on a joist it holds");
            h.assertTrue(p[0].hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)&&!p[1].hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"the feet feel it go: slowed on the sag, not on the joist");
            p[2]=f.reader("soft_runner",-.5,0,-19.5);p[2].setNoGravity(true);p[2].setSprinting(true);
            h.assertTrue(!SoftLanding.held(-1,-20),"(-1,-20) is over nothing");
            SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of(p[2]));
            h.assertTrue(f.level.getBlockState(f.at(-1,-1,-20)).isAir(),"run onto, it tears at once");
        }).thenExecuteAfter(SoftLanding.GIVE+2,()->{
            h.assertTrue(f.level.getBlockState(f.at(1,-1,-10)).isAir(),"a moment later it has torn");
            h.assertTrue(f.lay(0,-10)==SoftCarpetBlock.Lay.FLAT,"the joist's carpet is whole");
        }).thenSucceed();
    }
    @AfterBatch(batch="soft_give") public static void giveDone(ServerLevel l){close();}

    /** "Players test footing with dropped objects": a thing dropped over nothing leaves a dimple and does not tear it; over a joist, nothing. */
    @GameTest(template="empty",batch="soft_drop",timeoutTicks=2400)
    public static void droppedThingsShowTheGaps(GameTestHelper h){
        var f=new Fixture(h);
        f.ready().thenExecute(()->{
            for(int[] c:new int[][]{{1,-10},{0,-10}}){
                var item=new ItemEntity(f.level,f.base.getX()+c[0]+.5,f.base.getY()+.01,f.base.getZ()+c[1]+.5,new ItemStack(Items.STICK));
                item.setNoGravity(true);item.setOnGround(true);f.level.addFreshEntity(item);
            }
            SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of());
            h.assertTrue(f.lay(1,-10)==SoftCarpetBlock.Lay.DIMPLED,"over nothing, it sinks and leaves a dimple: "+f.lay(1,-10));
            h.assertTrue(f.lay(0,-10)==SoftCarpetBlock.Lay.FLAT,"over a joist it lies flat");
            for(var e:f.level.getEntitiesOfClass(ItemEntity.class,new AABB(f.at(-3,-1,-12)).expandTowards(6,3,4)))e.discard();
        }).thenExecuteAfter(SoftLanding.GIVE+2,()->h.assertTrue(f.lay(1,-10)==SoftCarpetBlock.Lay.DIMPLED,"the dimple stays, and the carpet has not torn"))
          .thenSucceed();
    }
    @AfterBatch(batch="soft_drop") public static void dropDone(ServerLevel l){close();}

    /** "Loose edges reveal the gap": the edge by a wall lifts its whole row for a while; the middle of the carpet does not lift. */
    @GameTest(template="empty",batch="soft_edge",timeoutTicks=2400)
    public static void theEdgeLiftsItsRow(GameTestHelper h){
        var f=new Fixture(h);
        f.ready().thenExecute(()->{
            h.assertTrue(!SoftLanding.lift(f.level,f.at(0,-1,-12)),"the middle of the carpet has no edge to lift");
            h.assertTrue(SoftLanding.lift(f.level,f.at(SoftLanding.WEST,-1,-12)),"the edge by the west wall lifts");
            h.assertTrue(f.lay(SoftLanding.WEST,-12)==SoftCarpetBlock.Lay.ROLLED,"rolled back to the wall");
            for(int x=SoftLanding.WEST+1;x<=SoftLanding.EAST;x++)h.assertTrue(f.lay(x,-12)==SoftCarpetBlock.Lay.LIFTED,"the row is turned back: "+x);
            h.assertTrue(f.lay(0,-13)==SoftCarpetBlock.Lay.FLAT,"the next row is not");
        }).thenExecuteAfter(SoftLanding.LIFT+2,()->{
            for(int x=SoftLanding.WEST;x<=SoftLanding.EAST;x++)h.assertTrue(f.lay(x,-12)==SoftCarpetBlock.Lay.FLAT,"it lies flat again: "+x);
        }).thenSucceed();
    }
    @AfterBatch(batch="soft_edge") public static void edgeDone(ServerLevel l){close();}

    /** 0.4.826: a dimple is for good. A row turned back to look under it, one of its cells dimpled by what was dropped there, comes down with the dimple where it was, and flat everywhere else. */
    @GameTest(template="empty",batch="soft_dimple",timeoutTicks=2400)
    public static void aLiftedRowKeepsItsDimples(GameTestHelper h){
        var f=new Fixture(h);int z=-12;
        f.ready().thenExecute(()->{
            h.assertTrue(!SoftLanding.held(0,z)&&!SoftLanding.held(SoftLanding.WEST,z)&&SoftLanding.held(1,z),"(0,-12) and the edge are over nothing, (1,-12) is on a joist");
            for(int x:new int[]{0,SoftLanding.WEST}){
                var item=new ItemEntity(f.level,f.base.getX()+x+.5,f.base.getY()+.01,f.base.getZ()+z+.5,new ItemStack(Items.STICK));
                item.setNoGravity(true);item.setOnGround(true);f.level.addFreshEntity(item);
            }
            SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of());
            h.assertTrue(f.lay(0,z)==SoftCarpetBlock.Lay.DIMPLED&&f.lay(SoftLanding.WEST,z)==SoftCarpetBlock.Lay.DIMPLED,"both dimpled: "+f.lay(0,z)+" "+f.lay(SoftLanding.WEST,z));
            for(var e:f.level.getEntitiesOfClass(ItemEntity.class,new AABB(f.at(-3,-1,z-1)).expandTowards(6,3,3)))e.discard();
            h.assertTrue(SoftLanding.lift(f.level,f.at(SoftLanding.WEST,-1,z))&&f.lay(0,z)==SoftCarpetBlock.Lay.LIFTED,"the row turned back");
        }).thenExecuteAfter(SoftLanding.LIFT+2,()->{
            var lies=new ArrayList<String>();for(int x=SoftLanding.WEST;x<=SoftLanding.EAST;x++)lies.add(x+" "+f.lay(x,z));
            h.assertTrue(lies.equals(List.of("-2 DIMPLED","-1 FLAT","0 DIMPLED","1 FLAT","2 FLAT")),"down again, it is as it was: "+lies);
            h.assertTrue(SoftLanding.lift(f.level,f.at(SoftLanding.EAST,-1,z)),"and turned back again, from the other wall");
        }).thenExecuteAfter(SoftLanding.LIFT+2,()->h.assertTrue(f.lay(0,z)==SoftCarpetBlock.Lay.DIMPLED&&f.lay(SoftLanding.WEST,z)==SoftCarpetBlock.Lay.DIMPLED&&f.lay(1,z)==SoftCarpetBlock.Lay.FLAT,"the same as often as it is lifted"))
          .thenSucceed();
    }
    @AfterBatch(batch="soft_dimple") public static void dimpleDone(ServerLevel l){close();}

    /** "A fall leads into a cramped maintenance route rather than an automatic death": through, a reader lands in the crawlway alive, and
     * it runs on to the ladder and the hatch by the far door. */
    @GameTest(template="empty",batch="soft_fall",timeoutTicks=2400)
    public static void aFallLandsInTheCrawlway(GameTestHelper h){
        var f=new Fixture(h);var p=new ServerPlayer[1];
        f.ready().thenExecute(()->{
            f.level.setBlock(f.at(1,-1,-10),Blocks.AIR.defaultBlockState(),3);
            p[0]=f.reader("soft_faller",1.5,0,-9.5);p[0].setHealth(1F);
            // A real client's fall is counted from its own movement; here, a reader already falling through the hole with the fall to come.
            f.put(p[0],1.5,-2,-9.5);p[0].setOnGround(false);p[0].fallDistance=4F;
            SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of(p[0]));
            h.assertTrue(p[0].fallDistance==0F,"a reader with the last of their health is not hurt by the fall: "+p[0].fallDistance);
            f.put(p[0],1.5,0,-9.5);
            try{var fl=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");fl.setAccessible(true);fl.setInt(p[0],0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            p[0].setOnGround(false);
        }).thenExecuteFor(40,()->{p[0].doTick();SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of(p[0]));})
          .thenExecute(()->{
            h.assertTrue(p[0].isAlive()&&p[0].getHealth()>=1F,"the fall does not take the last of a reader: "+p[0].getHealth());
            h.assertTrue(Math.abs(p[0].getY()-(f.base.getY()+SoftLanding.CRAWL_FEET))<.6,"they are in the crawlway: "+(p[0].getY()-f.base.getY()));
            for(int z=SoftLanding.BAND_FAR-1;z>=SoftLanding.HATCH_Z;z--)h.assertTrue(f.level.getBlockState(f.at(SoftLanding.EAST,SoftLanding.CRAWL_FEET,z)).isAir()||z==SoftLanding.HATCH_Z,"the crawlway runs on north: "+z);
            for(int y=SoftLanding.CRAWL_FEET;y<=-2;y++)h.assertTrue(f.level.getBlockState(f.at(SoftLanding.EAST,y,SoftLanding.HATCH_Z)).getBlock() instanceof LadderBlock,"a ladder up: "+y);
            var hatch=f.level.getBlockState(f.at(SoftLanding.EAST,-1,SoftLanding.HATCH_Z));
            h.assertTrue(hatch.getBlock() instanceof TrapDoorBlock&&hatch.getValue(TrapDoorBlock.OPEN),"through an open hatch");
        }).thenSucceed();
    }
    @AfterBatch(batch="soft_fall") public static void fallDone(ServerLevel l){close();}

    /** Nobody is dropped by somebody else's hands: with anyone standing on the row, its edge will not lift; clear, it lifts, and a
     * place dimpled by something dropped lifts with the rest. */
    @GameTest(template="empty",batch="soft_held_down",timeoutTicks=2400)
    public static void aRowWithSomeoneOnItDoesNotLift(GameTestHelper h){
        var f=new Fixture(h);var p=new ServerPlayer[1];
        f.ready().thenExecute(()->{
            p[0]=f.reader("soft_stander",1.5,0,-11.5);p[0].setNoGravity(true);
            f.level.setBlock(f.at(-1,-1,-12),f.level.getBlockState(f.at(-1,-1,-12)).setValue(SoftCarpetBlock.LAY,SoftCarpetBlock.Lay.DIMPLED),3);
            SoftLanding.lift(f.level,f.at(SoftLanding.WEST,-1,-12));
            for(int x=SoftLanding.WEST+1;x<=SoftLanding.EAST;x++)if(x!=-1)h.assertTrue(f.lay(x,-12)==SoftCarpetBlock.Lay.FLAT,"held down by the one standing on it: "+x);
            f.put(p[0],1.5,0,-9.5);
            h.assertTrue(SoftLanding.lift(f.level,f.at(SoftLanding.WEST,-1,-12)),"clear, the edge lifts");
            for(int x=SoftLanding.WEST+1;x<=SoftLanding.EAST;x++)h.assertTrue(f.lay(x,-12)==SoftCarpetBlock.Lay.LIFTED,"the whole row, the dimpled place too: "+x);
        }).thenSucceed();
    }
    @AfterBatch(batch="soft_held_down") public static void heldDone(ServerLevel l){close();}
    /** "Half a heart at most, and never the last", however a reader comes to fall: walking, running or jumping in, from any height, at
     * any health. Through the carpet a fall is capped; on the boards above, a fall is left as it is. */
    @GameTest(template="empty",batch="soft_capped",timeoutTicks=2400)
    public static void everyFallThroughIsCapped(GameTestHelper h){
        var f=new Fixture(h);var p=new ServerPlayer[2];
        f.ready().thenExecute(()->{
            p[0]=f.reader("soft_capped",1.5,SoftLanding.CRAWL_FEET,-12.5);
            for(float health:new float[]{20F,6F,2F,1.5F,1F})for(float d=3.5F;d<=40F;d+=1.5F)for(float m:new float[]{1F,1.5F,3F}){
                p[0].setHealth(health);var e=new net.neoforged.neoforge.event.entity.living.LivingFallEvent(p[0],d,m);SoftLanding.fall(e);
                int hurt=e.isCanceled()?0:net.minecraft.util.Mth.ceil((e.getDistance()-3F)*e.getDamageMultiplier());
                h.assertTrue(hurt<=1,"half a heart at most: "+health+" "+d+" "+m+" -> "+hurt);
                h.assertTrue(health-Math.max(0,hurt)>=.5F&&(health>1.5F||hurt<=0),"never the last: "+health+" "+d+" -> "+hurt);
            }
            f.put(p[0],1.5,0,-4.5);p[0].setHealth(20F);
            var above=new net.neoforged.neoforge.event.entity.living.LivingFallEvent(p[0],9F,1F);SoftLanding.fall(above);
            h.assertTrue(above.getDistance()==9F&&above.getDamageMultiplier()==1F,"a fall on the boards above is not this hall's to soften");
            // A real one: a reader who jumped in from high up, landing in the crawlway with a long fall counted.
            p[1]=f.reader("soft_jumper",1.5,-2,-10.5);p[1].setHealth(20F);
            try{var fl=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");fl.setAccessible(true);fl.setInt(p[1],0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            f.level.setBlock(f.at(1,-1,-11),Blocks.AIR.defaultBlockState(),3);
            p[1].setOnGround(false);p[1].fallDistance=14F;p[1].setDeltaMovement(0,-.8,0);
        }).thenExecuteFor(30,()->{if(p[1]!=null)p[1].doTick();})
          .thenExecute(()->{
            h.assertTrue(p[1].onGround()&&p[1].getY()<f.base.getY()-1,"they landed in the crawlway: "+(p[1].getY()-f.base.getY()));
            h.assertTrue(p[1].getHealth()>=19F,"half a heart at most from a long fall: "+p[1].getHealth());
        }).thenSucceed();
    }
    @AfterBatch(batch="soft_capped") public static void cappedDone(ServerLevel l){close();}

    /** The design's two routes, crossed and fell through: one mark for either, and each reader's own route kept. */
    @GameTest(template="empty",batch="soft_routes",timeoutTicks=2400)
    public static void eachReaderKeepsTheirOwnRoute(GameTestHelper h){
        var f=new Fixture(h);var p=new ServerPlayer[2];
        f.ready().thenExecute(()->{
            p[0]=f.reader("soft_crosser",0.5,0,-4.5);p[1]=f.reader("soft_dropper",0.5,0,-5.5);
            for(var q:p)q.setNoGravity(true);
            SoftLanding.tick(f.level,f.base,new CompoundTag(),List.of(p[0],p[1]));
            var room=new CompoundTag();
            SoftLanding.tick(f.level,f.base,room,List.of(p[0],p[1]));
            f.put(p[1],SoftLanding.EAST+.5,SoftLanding.CRAWL_FEET,-14.5);
            SoftLanding.tick(f.level,f.base,room,List.of(p[0],p[1]));
            f.put(p[0],0.5,0,-27.5);f.put(p[1],0.5,0,-28.5);
            SoftLanding.tick(f.level,f.base,room,List.of(p[0],p[1]));
            var d=LabyrinthData.get(f.level.getServer());
            h.assertTrue("crossed".equals(SoftLanding.route(d,p[0].getUUID())),"the one on the joists crossed: "+SoftLanding.route(d,p[0].getUUID()));
            h.assertTrue("fell".equals(SoftLanding.route(d,p[1].getUUID())),"the one in the crawlway fell through: "+SoftLanding.route(d,p[1].getUUID()));
            h.assertTrue(TrialMarks.mark(d,p[0].getUUID(),P)&&TrialMarks.mark(d,p[1].getUUID(),P),"each still has the one mark to earn");
            h.assertTrue(TrialMarks.marks(d,p[0].getUUID()).equals(TrialMarks.marks(d,p[1].getUUID())),"the same mark, by either route");
            // The next time through, on the joists, the dropper's record says so.
            f.put(p[1],0.5,0,-4.5);SoftLanding.tick(f.level,f.base,room,List.of(p[1]));
            f.put(p[1],0.5,0,-27.5);SoftLanding.tick(f.level,f.base,room,List.of(p[1]));
            h.assertTrue("crossed".equals(SoftLanding.route(d,p[1].getUUID())),"a later crossing is recorded as one: "+SoftLanding.route(d,p[1].getUUID()));
        }).thenSucceed();
    }
    @AfterBatch(batch="soft_routes") public static void routesDone(ServerLevel l){close();}
}
