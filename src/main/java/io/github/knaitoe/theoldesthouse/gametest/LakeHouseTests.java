package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.client.CanoeHands;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/** The house at the bottom of the lake: its own namespace, so the complete native suite counts it and no focused job changes. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_lake_house") @PrefixGameTestTemplate(false)
public final class LakeHouseTests {
    private static final LabyrinthPlace PLACE=LabyrinthPlace.LAKE_HOUSE;
    private LakeHouseTests(){}

    static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel in,out;final BlockPos origin;final HouseSavedData oldHouse;final LabyrinthData oldData;final List<ServerPlayer> players=new ArrayList<>();final NativeTestChunks lease=new NativeTestChunks();
        Fixture(GameTestHelper h){this.h=h;in=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);out=HouseTestLevel.get(in.getServer(),HouseDimensions.OUTSIDE);
            oldHouse=HouseSavedData.get(in.getServer());oldData=LabyrinthData.get(in.getServer());origin=new BlockPos(59000,80,59000);
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();var store=in.getServer().overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
            data().setBuilt(LabyrinthBuilder.VERSION,origin);LiteraryRooms.build(out,base(),PLACE);LabyrinthBuilder.registerDoors(data(),PLACE,base());lease.hold(out,held());}
        // Native scheduling removes the executing Runnable after it returns; requeue a fresh wrapper. 0.4.827: and not before what is saved on
        // the lake can be found, for until then no canoe is lent (LakeHouseCanoe.ensure).
        void ready(Runnable action){Runnable[] await=new Runnable[1];await[0]=()->{if(!lease.ready()||!RoomActors.readyHere(out,LakeHouse.box(base()))){java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);h.runAfterDelay(1,()->await[0].run());return;}action.run();};await[0].run();}
        LabyrinthData data(){return LabyrinthData.get(in.getServer());}
        /** The part of the lake house the fixture keeps loaded: the house, the dock and the lakes between. */
        AABB held(){return new AABB(Vec3.atLowerCornerOf(base().offset(-12,-44,-183)),Vec3.atLowerCornerOf(base().offset(12,12,8)));}
        BlockPos base(){return LabyrinthPlaces.base(origin,PLACE);}
        ServerPlayer player(String name){var p=NativeTestPlayers.survival(h,name);players.add(p);var b=base();p.teleportTo(out,b.getX()+.5,b.getY(),b.getZ()-3,180,0);p.hasChangedDimension();p.setNoGravity(true);LiteraryVignettes.onArrive(p,PLACE);return p;}
        void read(ServerPlayer p,BlockPos rel){var at=LakeHouse.readerBase(p).offset(rel);p.moveTo(at.getX()+(rel.getX()<0?1.5:-.5),at.getY(),at.getZ()+.5);p.lookAt(EntityAnchorArgument.Anchor.EYES,at.getCenter());
            NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.EAST,at,false)));
            h.assertTrue(p.containerMenu instanceof LiteraryVignettes.Pages,"the lake house's paper opens at "+rel);var menu=(LiteraryVignettes.Pages)p.containerMenu;
            h.assertTrue(menu.clickMenuButton(p,100+menu.original().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()-1),"its last page is read");p.closeContainer();}
        boolean solid(BlockPos rel){return !out.getBlockState(base().offset(rel)).getCollisionShape(out,base().offset(rel)).isEmpty();}
        @Override public void close(){lease.close();LiteraryVignettes.clearAll();players.forEach(NativeTestPlayers::remove);for(var e:out.getEntitiesOfClass(Entity.class,LakeHouse.box(base()).inflate(4)))if(!(e instanceof ServerPlayer))e.discard();
            var s=in.getServer().overworld().getDataStorage();s.set("the_oldest_house",oldHouse);s.set("the_oldest_house_labyrinth",oldData);}
    }

    /** 0.4.850: the floor of the woods lies in patches, moss, needles, earth and grass, each piece beside more of its own. Along the edges single squares of one had been strewn in the other. */
    @GameTest(template="empty")
    public static void theFloorOfTheWoodsLiesInPatches(GameTestHelper h){
        int side=200;var alone=new java.util.TreeMap<String,Integer>();
        for(int x=-side/2;x<side/2;x++)for(int z=-side/2;z<side/2;z++){
            var here=IdahoShore.floor(x,z);boolean more=false;
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)more|=IdahoShore.floor(x+d.getStepX(),z+d.getStepZ())==here;
            if(!more)alone.merge(here.getBlock().getName().getString(),1,Integer::sum);
        }
        int all=alone.values().stream().mapToInt(Integer::intValue).sum();
        h.assertTrue(all<side*side/500,"hardly a square lies alone, but of "+side*side+" these do: "+all+" "+alone);h.succeed();
    }

    @GameTest(template="empty",batch="lake_house_scene",timeoutTicks=200)
    public static void theBoathouseCulvertAndHouseStandWhereTheCanoeCanReachThem(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var b=f.base();
            h.assertTrue(b.getY()==LakeHouse.BASE_Y&&NovelRooms.outside(PLACE)&&LiteraryRooms.isLiterary(PLACE)&&PLACE.kind()==LabyrinthPlace.Kind.MULTI_VISIT,"the lake house is an outdoor multi-visit literary scene at its fixed height");
            h.assertTrue(WitnessAccount.Story.of(PLACE.id())!=null&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"the lake remains one personal source in the expanded pool of fifty-six; forty-one required");
            h.assertTrue(!ScenePolish.applies(PLACE)&&!SceneReview.applies(PLACE)&&!SceneCraft.applies(PLACE),"the scenery passes leave the lake house as it is built");
            h.assertTrue(f.out.getBlockEntity(b.offset(LakeHouse.SOURCE)) instanceof LecternBlockEntity lectern&&lectern.hasBook(),"the rental log lies on its lectern in the boathouse");
            h.assertTrue(f.out.getBlockState(b.offset(LakeHouse.ACCOUNT)).is(LiteraryRegistry.PROP.get()),"the account waits on its shelf");
            // The culvert carries water from the clear lake to the third, one block of air over it and a ceiling under the drive.
            for(int z=LakeHouse.CHANNEL_SOUTH;z>=LakeHouse.CHANNEL_NORTH;z--){
                h.assertTrue(f.out.getFluidState(b.offset(0,-1,z)).is(Fluids.WATER)&&f.out.getFluidState(b.offset(1,-1,z)).is(Fluids.WATER),"the channel holds water at z "+z);
                h.assertTrue(f.out.getBlockState(b.offset(0,0,z)).isAir()&&f.out.getBlockState(b.offset(1,0,z)).isAir(),"air over the channel at z "+z);
                // A seated reader in the canoe fits under the culvert's ceiling.
                var at=b.offset(0,0,z);h.assertTrue(f.out.noCollision(null,new AABB(at.getX()+.32,at.getY()-.48,at.getZ(),at.getX()+1.68,at.getY()+.92,at.getZ()+1)),"a canoe and its reader pass at z "+z);
            }
            h.assertTrue(f.solid(new BlockPos(0,1,-112))&&f.out.getFluidState(b.offset(0,-1,-98)).is(Fluids.WATER)&&f.out.getFluidState(b.offset(0,-1,-129)).is(Fluids.WATER),"the drive roofs the culvert and both lakes meet its mouths");
            // No lake water stands against open space beside or under it, so nothing drains into the ground.
            int leaks=0;BlockPos leak=null;
            for(int x=LakeHouse.MIN_X;x<=LakeHouse.MAX_X;x++)for(int z=LakeHouse.MIN_Z;z<=-10;z++)for(int y=LakeHouse.MIN_Y;y<=-1;y++){
                var at=b.offset(x,y,z);if(!f.out.getFluidState(at).is(Fluids.WATER))continue;
                for(var side:new Direction[]{Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST,Direction.DOWN})if(f.out.getBlockState(at.relative(side)).isAir()){leaks++;if(leak==null)leak=new BlockPos(x,y,z);}
            }
            h.assertTrue(leaks==0,"lake water is held on every side; "+leaks+" open faces, first at "+leak);
            // The house: brick walls, its roof under the surface, the half door open to the water and the raft over the chimney.
            h.assertTrue(f.out.getBlockState(b.offset(-LakeHouse.HX,-24,-170)).is(LakeHouseRegistry.DROWNED_BRICK.get())&&f.out.getFluidState(b.offset(LakeHouse.FRONT_DOOR)).is(Fluids.WATER),"the brick house stands with its front doorway open to the lake");
            h.assertTrue(f.out.getFluidState(b.offset(0,-2,-170)).is(Fluids.WATER)&&f.solid(new BlockPos(0,-3,-170)),"the roof's ridge is two blocks under the surface");
            h.assertTrue(f.solid(LakeHouse.RAFT)&&f.out.getBlockState(b.offset(LakeHouse.CHIMNEY)).is(LakeHouseRegistry.DROWNED_BRICK.get()),"the raft floats over the chimney it is tied to");
            // 0.4.379: the outside is the lake house's own, and none of the vanilla it was laid in is left.
            h.assertTrue(f.out.getBlockState(b.offset(0,-1,-15)).is(LakeHouseRegistry.DOCK.get())&&f.out.getBlockState(b.offset(-6,1,-5)).is(LakeHouseRegistry.SIDING.get())
                &&f.out.getBlockState(b.offset(-1,0,-112)).is(LakeHouseRegistry.CULVERT.get())&&f.out.getBlockState(b.offset(-1,-1,-112)).is(LakeHouseRegistry.CULVERT_STAINED.get()),"the dock's boards, the boathouse's siding and the culvert's concrete, stained where the water stands");
            {
                var kinds=new Block[]{LakeHouseRegistry.DROWNED_BRICK.get(),LakeHouseRegistry.SILT_STONE.get(),LakeHouseRegistry.SIDING.get(),LakeHouseRegistry.DOCK.get(),LakeHouseRegistry.CULVERT.get(),LakeHouseRegistry.CULVERT_STAINED.get()};
                int[] laid=new int[kinds.length];int vanilla=0,drive=0;BlockPos first=null;
                for(int x=LakeHouse.MIN_X;x<=LakeHouse.MAX_X;x++)for(int z=LakeHouse.MIN_Z;z<=0;z++)for(int y=LakeHouse.MIN_Y;y<=LakeHouse.MAX_Y;y++){
                    var s=f.out.getBlockState(b.offset(x,y,z));
                    for(int k=0;k<kinds.length;k++)if(s.is(kinds[k]))laid[k]++;
                    if(s.is(LakeHouseRegistry.LINED_BRICK.get()))laid[0]++;
                    if(ProofrockSurface.road(s))drive++;
                    if(s.is(Blocks.BRICKS)||s.is(Blocks.LIGHT_GRAY_CONCRETE)||s.is(Blocks.GRAY_CONCRETE)){vanilla++;if(first==null)first=new BlockPos(x,y,z);}
                }
                h.assertTrue(vanilla==0,"no vanilla brick or concrete is left round the lake house; "+vanilla+", first at "+first);
                h.assertTrue(laid[0]>600&&laid[1]>60&&laid[2]>150&&laid[3]>120&&laid[4]>60&&laid[5]>40&&drive>200,"every surface of the outside is laid, the drive in asphalt: "+java.util.Arrays.toString(laid)+", drive "+drive);
            }
            h.assertTrue(f.out.getBlockState(b.offset(LakeHouse.COMPRESSOR)).is(LakeHouseRegistry.COMPRESSOR.get())&&!LakeHouseDive.running(f.out,b),"the compressor sits on the raft, idle until somebody minds it");
            h.succeed();
        }finally{f.close();}
    }

    /** 0.4.830: from the middle of the clear lake the air goes nowhere below the water: a steep bank laid too shallow left holes, and the sky under the land showed through them. */
    @GameTest(template="empty",batch="lake_house_banks",timeoutTicks=200)
    public static void nothingShowsThroughTheBanksRoundTheLakes(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var b=f.base();var r=PLACE.room();int wide=r.maxX()-r.minX()+1,low=-12,high=20,tall=high-low+1,x0=r.minX(),z0=r.minZ(),long_=1-z0;
            var seen=new java.util.BitSet(wide*tall*long_);var todo=new java.util.ArrayDeque<int[]>();todo.add(new int[]{0,10,-60});int open=0;
            while(!todo.isEmpty()){
                var at=todo.poll();int x=at[0],y=at[1],z=at[2];if(x<x0||x>r.maxX()||y<low||y>high||z<z0||z>0)continue;
                int cell=((x-x0)*tall+y-low)*long_+z-z0;if(seen.get(cell))continue;seen.set(cell);
                if(!f.out.getBlockState(b.offset(x,y,z)).isAir())continue;
                h.assertTrue(y>-2,"the ground round the lakes is whole; at "+x+" "+y+" "+z+" one looks through it at the sky beneath");open++;
                for(var d:Direction.values())todo.add(new int[]{x+d.getStepX(),y+d.getStepY(),z+d.getStepZ()});
            }
            h.assertTrue(open>100000,"the air over the place was looked through: "+open);h.succeed();
        }finally{f.close();}
    }

    // The canoes are lent into the dock's entity sections, so the case waits for them to load (run 1338 found none on a loaded runner).
    private static Fixture lending;
    @AfterBatch(batch="lake_house_canoe") public static void lendingDone(ServerLevel ignored){if(lending!=null){lending.close();lending=null;}}
    @GameTest(template="empty",batch="lake_house_canoe",timeoutTicks=2400)
    public static void eachReaderIsLentTheirOwnCanoeAndItIsPutAwayWhenTheyLeave(GameTestHelper h){
        lending=new Fixture(h);var f=lending;
        f.ready(()->{
            var b=f.base();var box=LakeHouse.box(b);
            var p=f.player("lake_canoeist");var peer=f.player("lake_partner");
            var canoes=f.out.getEntitiesOfClass(LakeHouseCanoe.class,box);
            h.assertTrue(canoes.size()==2,"two readers find two canoes by the dock, not "+canoes.size());
            var mine=canoes.stream().filter(c->p.getUUID().equals(c.owner())).findFirst().orElse(null);var theirs=canoes.stream().filter(c->peer.getUUID().equals(c.owner())).findFirst().orElse(null);
            h.assertTrue(mine!=null&&theirs!=null&&mine.distanceTo(theirs)>2,"each canoe is its reader's and they wait apart");
            LakeHouseCanoe.ensure(p);h.assertTrue(f.out.getEntitiesOfClass(LakeHouseCanoe.class,box).size()==2,"a reader with a canoe is not lent another");
            h.assertTrue(!mine.hurt(f.out.damageSources().playerAttack(p),100)&&mine.isAlive()&&mine.getDropItem()==net.minecraft.world.item.Items.AIR,"a lent canoe cannot be broken and drops nothing");
            mine.chip();mine.chip();mine.chip();h.assertTrue(mine.chips()==LakeHouseCanoe.MAX_CHIPS,"the paint wears to the wood and no further");
            h.assertTrue(peer.startRiding(mine)&&p.startRiding(mine)&&mine.getPassengers().size()==2,"two readers share one canoe");
            p.stopRiding();peer.stopRiding();
            // The partner leaves the scene; their empty canoe is put away and the reader's stays.
            peer.teleportTo(f.in,b.getX()+.5,b.getY()+300,b.getZ()+.5,0,0);
            LakeHouseCanoe.tidy(f.out,b);
            h.assertTrue(!theirs.isAlive()&&mine.isAlive(),"only the canoe of the reader who left is put away");
            h.succeed();
        });
    }

    /** A stroke as play has it (0.4.830): the server counts it, and it gives the canoe speed where the canoe is moved, in its front rider's game. */
    private static boolean stroke(LakeHouseCanoe canoe,ServerPlayer p,int stroke){if(!canoe.push(p,stroke))return false;canoe.stroke(Integer.signum(stroke),Math.abs(stroke)==2);return true;}
    private static Fixture pushing;
    @AfterBatch(batch="lake_house_push0491") public static void pushingDone(ServerLevel ignored){if(pushing!=null){pushing.close();pushing=null;}}
    @GameTest(template="empty",batch="lake_house_push0491",timeoutTicks=2400)
    public static void originalBenchPositionsAndActualAlternatingWallPushesMoveTheCanoe(GameTestHelper h){
        pushing=new Fixture(h);var f=pushing;
        f.ready(()->{
            var p=f.player("lake_hand_push");var peer=f.player("lake_push_peer");var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(f.base()),c->p.getUUID().equals(c.owner())).getFirst();var id=canoe.getUUID();
            var tess=LiteraryRegistry.ACTOR.get().create(f.out);tess.appearance(LiteraryActor.LAKE_TESS,1);tess.bind(PLACE,p.getUUID());tess.setNoGravity(true);f.out.addFreshEntity(tess);var tessId=tess.getUUID();
            h.assertTrue(p.startRiding(canoe)&&tess.startRiding(canoe),"the reader and original Tess occupy the two real benches");
            canoe.moveTo(f.base().getX()+1,f.base().getY()-.35,f.base().getZ()-112,180,0);canoe.setDeltaMovement(Vec3.ZERO);canoe.positionRider(p);canoe.positionRider(tess);
            h.assertTrue(p.position().distanceTo(tess.position())>1.18&&Math.abs(p.getY()-tess.getY())<.01,"the native seated bodies attach to separate bench centres at the same height");
            h.assertTrue(canoe.underLowRoof()&&canoe.wallWithinReach(-1)&&canoe.wallWithinReach(1),"the actual culvert ceiling and two walls are reachable");
            h.assertTrue(p.getForcedPose()==net.minecraft.world.entity.Pose.CROUCHING&&!f.out.getBlockCollisions(p,p.getBoundingBox()).iterator().hasNext()&&p.getEyeY()>f.base().getY()&&tess.getEyeY()>f.base().getY(),"the actual ducked reader and original Tess have dry eyes and native ceiling clearance, rather than a synthetic box");
            h.assertTrue(!canoe.push(peer,-1)&&!canoe.push(p,8),"a non-rider and an invalid hand side cannot propel it");
            float health=p.getHealth();var before=canoe.position();h.assertTrue(stroke(canoe,p,-1)&&canoe.getDeltaMovement().z<0&&canoe.getDeltaMovement().x>0,"the first stroke moves forward and away from the reader's own left (west) wall");canoe.move(net.minecraft.world.entity.MoverType.SELF,canoe.getDeltaMovement());
            h.assertTrue(canoe.position().distanceTo(before)>.1&&!canoe.push(p,1),"native collision applies real movement and blocks an immediate second stroke");
            h.runAfterDelay(LakeHouseCanoe.STROKE_TICKS+1,()->{
                canoe.moveTo(f.base().getX()+.70,canoe.getY(),canoe.getZ(),180,0);canoe.positionRider(p);canoe.positionRider(tess);h.assertTrue(!f.out.getBlockCollisions(canoe,canoe.getBoundingBox()).iterator().hasNext()&&canoe.wallWithinReach(-1)&&canoe.wallWithinReach(1),"the off-center original clears native wall collision and can still reach the opposite wall");canoe.setDeltaMovement(Vec3.ZERO);h.assertTrue(stroke(canoe,p,-1)&&canoe.getDeltaMovement().x>0&&canoe.getDeltaMovement().z<0,"the same hand may push again, off the near left wall and away from it");
                h.assertTrue(p.getHealth()==health&&!p.isInWall()&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&p.getAirSupply()==p.getMaxAirSupply(),"actual rider ticks and the first two native strokes cost neither health nor breath under the roof");
            });
            h.runAfterDelay(LakeHouseCanoe.STROKE_TICKS*2+2,()->{
                canoe.moveTo(f.base().getX()+1,canoe.getY(),f.base().getZ()-112,120,0);canoe.positionRider(p);canoe.setDeltaMovement(Vec3.ZERO);
                h.assertTrue(canoe.channelYaw()==180&&stroke(canoe,p,2)&&canoe.getDeltaMovement().z>0&&canoe.getDeltaMovement().x<0,"turned askew, a back stroke still runs along the culvert, back out and away from the right wall");
                canoe.moveTo(f.base().getX()+1,canoe.getY(),f.base().getZ()-102.6,180,0);canoe.positionRider(p);
                h.assertTrue(canoe.underLowRoof()&&p.getForcedPose()==net.minecraft.world.entity.Pose.CROUCHING&&!p.isInWall(),"the reader ducks as the bow passes under the roof, before their head reaches it");
                canoe.moveTo(f.base().getX()+1,canoe.getY(),f.base().getZ()-112,180,0);canoe.positionRider(p);
            });
            h.runAfterDelay(340,()->{
                h.assertTrue(p.getHealth()==health&&!p.isInWall()&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&p.getAirSupply()==p.getMaxAirSupply()&&!LakeHouseDive.choking(p.getUUID()),"remaining longer than an ordinary drowning window keeps the real seated reader alive and breathing");
                canoe.moveTo(f.base().getX()+1,f.base().getY()-.35,f.base().getZ()-90,180,0);canoe.positionRider(p);h.assertTrue(!canoe.underLowRoof()&&!canoe.push(p,-1)&&p.getForcedPose()==null,"open water restores paddling and the original player pose and cannot receive a wall stroke");
                h.assertTrue(canoe.getUUID().equals(id)&&tess.getUUID().equals(tessId)&&tess.getVehicle()==canoe,"seating and pushing preserve the same canoe and passenger");p.stopRiding();CanoeRiderPose.apply(p,false);h.assertTrue(p.getForcedPose()==null,"dismount leaves no held canoe pose");h.succeed();
            });
        });
    }

    /** Puts a reader at a spot relative to the scene, facing north, and refreshes what their eyes are in. */
    private static void at(Fixture f,ServerPlayer p,double x,double y,double z){var b=f.base();p.stopRiding();p.teleportTo(f.out,b.getX()+x,b.getY()+y,b.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);p.baseTick();}
    private static void breathe(Fixture f,ServerPlayer p,int ticks){for(int i=0;i<ticks;i++){p.baseTick();LakeHouseDive.breathe(p,f.base());}}

    @GameTest(template="empty",batch="lake_house_breath",timeoutTicks=200)
    public static void underTheLakeOnlyTheLentGearGivesAirAndRunningOutEndsOnTheRaft(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var p=f.player("lake_diver");var id=p.getUUID();
            at(f,p,-19.5,-10,-171.5);
            h.assertTrue(p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER),"the reader is under the third lake");
            // A potion of water breathing is the reader's own aid: in the lake house it gives nothing.
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WATER_BREATHING,600));
            LakeHouseDive.setAir(p,300);breathe(f,p,20);
            h.assertTrue(LakeHouseDive.air(id)==280&&p.getAirSupply()==280,"the reader's own water breathing gives no air; air "+LakeHouseDive.air(id));
            // The lent tanks do, and spend their fill doing it.
            var tanks=LakeHouseGear.lend(p,LakeHouseRegistry.TANKS.get());p.setItemSlot(EquipmentSlot.CHEST,tanks);
            breathe(f,p,20);
            h.assertTrue(LakeHouseDive.air(id)==300&&p.getItemBySlot(EquipmentSlot.CHEST).getDamageValue()==20,"the lent tanks breathe for the reader and their gauge falls");
            // Somebody else's tanks are nothing to this reader.
            var peer=f.player("lake_lender");p.setItemSlot(EquipmentSlot.CHEST,LakeHouseGear.lend(peer,LakeHouseRegistry.TANKS.get()));
            LakeHouseDive.setAir(p,50);breathe(f,p,10);
            h.assertTrue(LakeHouseDive.air(id)==40,"tanks lent to another reader give this one nothing");
            p.setItemSlot(EquipmentSlot.CHEST,net.minecraft.world.item.ItemStack.EMPTY);
            // Out of air: the chest locks, then the lake goes black, then the reader comes to on the raft with half a breath.
            LakeHouseDive.setAir(p,0);breathe(f,p,1);
            h.assertTrue(LakeHouseDive.choking(id)&&p.getHealth()==p.getMaxHealth(),"no air: the reader chokes, unharmed");
            breathe(f,p,LakeHouseDive.CHOKE-1);
            h.assertTrue(LakeHouseDive.blackedOut(id)&&!LakeHouseDive.choking(id),"after the choke, the blackout");
            breathe(f,p,LakeHouseDive.BLACKOUT-LakeHouseDive.WAKE);
            var raft=Vec3.atBottomCenterOf(f.base().offset(LakeHouse.RAFT.offset(1,1,0)));
            h.assertTrue(p.position().distanceTo(raft)<1.5&&p.getAirSupply()==p.getMaxAirSupply()/2&&p.isAlive(),"the reader comes to on the raft with half a breath: "+p.position());
            h.succeed();
        }finally{f.close();}
    }

    @GameTest(template="empty",batch="lake_house_hose",timeoutTicks=200)
    public static void theHelmetBreathesOnlyWhileTheCompressorIsMindedAndTheHoseIsFree(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var b=f.base();var p=f.player("lake_helmet");var id=p.getUUID();
            p.setItemSlot(EquipmentSlot.HEAD,LakeHouseGear.lend(p,LakeHouseRegistry.HELMET.get()));
            at(f,p,-.5,-23,-168.5);
            // A real private Tess, in her compressor pose, minds it for the lone reader.
            var tess=LiteraryRegistry.ACTOR.get().create(f.out);tess.appearance(LiteraryActor.LAKE_TESS,4);tess.bind(PLACE,id);tess.setNoGravity(true);var mind=b.offset(LakeHouse.COMPRESSOR.offset(1,0,0));tess.moveTo(mind.getX()+.5,mind.getY(),mind.getZ()+.5);f.out.addFreshEntity(tess);var solo=LiteraryVignettes.personal(f.data(),id,PLACE);solo.putUUID("Tess",tess.getUUID());LiteraryVignettes.save(f.data(),id,PLACE,solo);
            // Alone, Tess minds the compressor: it runs and the hose breathes.
            LakeHouseDive.compressor(f.out,b,0);
            h.assertTrue(LakeHouseDive.running(f.out,b),"a reader diving alone has the compressor minded for them");
            LakeHouseDive.setAir(p,100);breathe(f,p,10);
            h.assertTrue(LakeHouseDive.air(id)==120,"the hose breathes for the diver; air "+LakeHouseDive.air(id));
            // Two readers and nobody at the compressor: it stops, and so does the air.
            var partner=f.player("lake_minder");LakeHouseDive.compressor(f.out,b,10);
            h.assertTrue(!LakeHouseDive.running(f.out,b),"with two readers, an unminded compressor stops");
            breathe(f,p,10);h.assertTrue(LakeHouseDive.air(id)==110,"no air comes down an idle hose");
            at(f,partner,LakeHouse.RAFT.getX()+1.5,0,LakeHouse.RAFT.getZ()+.5);LakeHouseDive.compressor(f.out,b,20);
            h.assertTrue(LakeHouseDive.running(f.out,b),"a partner on the raft minds the compressor");
            // On the helmet visit the hose catches on the step's rail the first time the diver goes in.
            var own=LiteraryVignettes.personal(f.data(),id,PLACE);own.putInt("Visit",2);
            LakeHouse.reader(p,b,own);
            h.assertTrue(own.getInt("HoseSnag")==1,"the hose catches on the way in");
            breathe(f,p,10);h.assertTrue(LakeHouseDive.air(id)==100,"a caught hose gives no air");
            at(f,p,-.5,-25.8,-159.5);LakeHouse.reader(p,b,own);
            h.assertTrue(own.getInt("HoseSnag")==2,"swimming back to the rail frees the hose");
            at(f,p,-.5,-23,-168.5);LakeHouse.reader(p,b,own);breathe(f,p,10);
            h.assertTrue(own.getInt("HoseSnag")==2&&LakeHouseDive.air(id)==120,"freed, it never catches again and breathes again");
            h.succeed();
        }finally{f.close();}
    }

    @GameTest(template="empty",batch="lake_house_gear",timeoutTicks=200)
    public static void theFlashlightIsARealLightAndTheLentGearStaysBehind(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var b=f.base();var p=f.player("lake_light");var id=p.getUUID();
            var own=LiteraryVignettes.personal(f.data(),id,PLACE);LakeHouse.reader(p,b,own);
            h.assertTrue(LakeHouseGear.has(p,LakeHouseRegistry.FLASHLIGHT.get()),"the flashlight by the boathouse door is lent on arrival");
            for(int i=0;i<p.getInventory().items.size();i++)if(LakeHouseGear.mine(p.getInventory().items.get(i),p,LakeHouseRegistry.FLASHLIGHT.get())){p.getInventory().selected=i<9?i:0;if(i>=9){p.getInventory().items.set(0,p.getInventory().items.get(i));p.getInventory().items.set(i,net.minecraft.world.item.ItemStack.EMPTY);}break;}
            at(f,p,-19.5,-10,-171.5);LakeHouseDive.light(p);
            var cell=LakeHouseDive.lightAt(id);
            h.assertTrue(cell!=null&&HeldLights.is(f.out.getBlockState(cell))&&f.out.getFluidState(cell).isSource(),"the beam lands as a real light in the water: "+cell);
            p.getInventory().selected=8;p.getInventory().items.set(8,net.minecraft.world.item.ItemStack.EMPTY);LakeHouseDive.light(p);
            h.assertTrue(LakeHouseDive.lightAt(id)==null&&f.out.getFluidState(cell).isSource()&&f.out.getBlockState(cell).is(Blocks.WATER),"put away, the light goes and the water is as it was");
            // Out of the scene, every lent piece goes back.
            p.setItemSlot(EquipmentSlot.HEAD,LakeHouseGear.lend(p,LakeHouseRegistry.HELMET.get()));
            p.teleportTo(f.in,b.getX()+.5,b.getY()+300,b.getZ()+.5,0,0);p.getInventory().tick();
            h.assertTrue(!LakeHouseGear.has(p,LakeHouseRegistry.FLASHLIGHT.get())&&!LakeHouseGear.has(p,LakeHouseRegistry.HELMET.get()),"outside the lake house the lent gear is gone");
            h.succeed();
        }finally{f.close();}
    }

    /**
     * 0.4.560 (owner: "The canoe tunnel pass needs improvement too"): the culvert is cast concrete with a coped headwall round each
     * mouth and stone dumped on the banks beside them; its sections meet at joints that run up both walls and across the ceiling;
     * and what is painted on its walls faces the water at a seated reader's height. The way through is as it was.
     */
    @GameTest(template="empty",batch="lake_house_culvert0560",timeoutTicks=200)
    public static void theCulvertHasHeadwallsJointsAndItsMarks(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var b=f.base();
            for(int z:new int[]{LakeHouse.COVER_SOUTH,LakeHouse.COVER_NORTH}){
                for(int x=LakeHouse.HEAD_WEST;x<=LakeHouse.HEAD_EAST;x++){
                    h.assertTrue(f.out.getBlockState(b.offset(x,2,z)).is(LakeHouseRegistry.CULVERT_COPING.get()),"the headwall at z "+z+" is coped at x "+x);
                    if(x<-1||x>2)for(int y=-1;y<=1;y++){var wall=f.out.getBlockState(b.offset(x,y,z)).getBlock();h.assertTrue(wall instanceof CulvertBlock||wall instanceof CulvertMarkBlock,"the headwall at z "+z+" is concrete at "+x+","+y);}
                }
                h.assertTrue(f.out.getFluidState(b.offset(0,-1,z)).is(Fluids.WATER)&&f.out.getBlockState(b.offset(1,0,z)).isAir(),"its mouth is open over the water");
                int out=z==LakeHouse.COVER_SOUTH?1:-1,stone=0;
                for(int x=LakeHouse.HEAD_WEST-1;x<=LakeHouse.HEAD_EAST+1;x++)for(int d=1;d<=2;d++){var s1=f.out.getBlockState(b.offset(x,-1,z+out*d));if(s1.is(Blocks.STONE)||s1.is(Blocks.MOSSY_COBBLESTONE)||s1.is(Blocks.ANDESITE))stone++;}
                h.assertTrue(stone>=6,"stone lies on the banks beside the mouth at z "+z+": "+stone);
            }
            int joints=0;
            for(int z=LakeHouse.COVER_NORTH;z<=LakeHouse.COVER_SOUTH;z++){
                if(!LakeHouse.joint(z))continue;joints++;
                for(var at:List.of(b.offset(-1,-1,z),b.offset(-1,0,z),b.offset(2,-1,z),b.offset(2,0,z),b.offset(0,1,z),b.offset(1,1,z))){var st=f.out.getBlockState(at);h.assertTrue(st.getBlock() instanceof CulvertBlock&&st.getValue(CulvertBlock.JOINT),"the joint at z "+z+" runs through "+at.subtract(b).toShortString());}
            }
            h.assertTrue(joints==2,"two joints along the covered run");
            var counted=new java.util.HashSet<CulvertMarkBlock.Mark>();
            for(var m:LakeHouse.MARKS){
                var st=f.out.getBlockState(b.offset(m.x(),0,m.z()));
                h.assertTrue(st.is(LakeHouseRegistry.CULVERT_MARK.get())&&st.getValue(CulvertMarkBlock.MARK)==m.mark()&&st.getValue(CulvertMarkBlock.FACING)==m.facing(),"the "+m.mark()+" is painted at "+m.x()+",0,"+m.z());
                var front=b.offset(m.x(),0,m.z()).relative(m.facing());h.assertTrue(f.out.getBlockState(front).isAir(),"the "+m.mark()+" faces open air, not into the bank");
                counted.add(m.mark());
            }
            h.assertTrue(counted.size()==CulvertMarkBlock.Mark.values().length,"every mark drawn is painted somewhere: "+counted);
            h.assertTrue(f.out.getBlockState(b.offset(-1,0,-112)).is(LakeHouseRegistry.CULVERT.get())&&f.solid(new BlockPos(0,1,-112)),"between the joints the walls and ceiling are plain concrete");
            h.succeed();
        }finally{f.close();}
    }
    /**
     * 0.4.560: whoever sits in the back pushes too, with hands and timing of their own; the stroke is counted on the canoe for the game
     * that moves it. The hands work out along the open troughs as well as under the roof, and nowhere else; and a canoe paddled up to
     * a mouth a block and a half off the middle is eased into the gap instead of meeting the end of a wall.
     */
    private static Fixture backSeat;
    @AfterBatch(batch="lake_house_back0560") public static void backSeatDone(ServerLevel ignored){if(backSeat!=null){backSeat.close();backSeat=null;}}
    @GameTest(template="empty",batch="lake_house_back0560",timeoutTicks=2400)
    public static void theBackBenchPushesTooAndTheMouthsTakeTheBow(GameTestHelper h){
        backSeat=new Fixture(h);var f=backSeat;
        f.ready(()->{
            var p=f.player("lake_front_bench");var q=f.player("lake_back_bench");var r=f.player("lake_on_the_bank");
            var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(f.base()),c->p.getUUID().equals(c.owner())).getFirst();var b=f.base();
            h.assertTrue(p.startRiding(canoe)&&q.startRiding(canoe)&&canoe.seat(p)==0&&canoe.seat(q)==1&&canoe.seat(r)==-1,"two readers on the two benches");
            canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-112,180,0);canoe.setDeltaMovement(Vec3.ZERO);canoe.positionRider(p);canoe.positionRider(q);
            h.assertTrue(canoe.pushable()&&canoe.wallWithinReach(-1,1)&&canoe.wallWithinReach(1,1),"the back bench reaches both walls under the roof");
            // The game that moves the canoe has had it since before any stroke came: the first look only learns the count.
            canoe.takeBackStrokes();
            h.assertTrue(canoe.push(q,-1),"the back bench pushes off its own left wall");
            h.assertTrue(canoe.getDeltaMovement().lengthSqr()<1e-6&&canoe.pushSide(q)==-1&&canoe.pushSide(p)==0,"the server only counts it: the game that moves the canoe takes it");
            h.assertTrue(canoe.push(p,1)&&canoe.pushSide(p)==1,"the front bench's hands are its own, and push at the same time");
            double front=canoe.getDeltaMovement().z;canoe.takeBackStrokes();
            h.assertTrue(canoe.getDeltaMovement().z<front-.05,"taken where the canoe is moved, the back bench's stroke carries it on along the culvert: "+canoe.getDeltaMovement());
            h.assertTrue(!canoe.push(q,-1)&&!canoe.push(r,-1),"the same hand waits for its stroke, and nobody out of the canoe pushes it");
            // Out along the open trough the hands still work; out on the lake they do not.
            canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-101.5,180,0);canoe.positionRider(p);canoe.positionRider(q);
            h.assertTrue(!canoe.underLowRoof()&&canoe.pushable(),"between the trough's walls the hands work without a roof");
            canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-90,180,0);canoe.positionRider(p);canoe.positionRider(q);
            h.assertTrue(!canoe.pushable(),"out on the lake the paddles are back");
            // Paddled at the south mouth a block and a half off its middle, the bow is eased into the gap.
            canoe.moveTo(b.getX()+2.5,b.getY()-.35,b.getZ()-94,195,0);canoe.setDeltaMovement(new Vec3(0,0,-.25));canoe.positionRider(p);canoe.positionRider(q);
            for(int i=0;i<40&&canoe.getZ()>b.getZ()-104;i++){canoe.easeIn();canoe.setDeltaMovement(canoe.getDeltaMovement().x,0,-.25);canoe.move(net.minecraft.world.entity.MoverType.SELF,canoe.getDeltaMovement());}
            h.assertTrue(canoe.getZ()<b.getZ()-101&&Math.abs(canoe.getX()-(b.getX()+1))<.32,"the canoe went into the trough between its walls: "+canoe.position().subtract(Vec3.atLowerCornerOf(b)));
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(canoe.getYRot()-180))<10,"and turned to the channel: "+canoe.getYRot());
            // 0.4.564 (run 1596): two canoes going out of the north mouth glided to a stop with the middle of the hull in the trough's
            // last block. The paddles were taken away there, and the front bench's hands already reached past the walls' ends, so
            // neither could go on. Nowhere along the culvert or past either mouth may the paddles be taken where those hands cannot push.
            canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-126.704,180,0);canoe.setDeltaMovement(Vec3.ZERO);
            h.assertTrue(!canoe.pushable(),"where both canoes stopped, the front bench's hands past the walls' ends, the paddles are back");
            for(double x:new double[]{.7,1,1.3})for(float yaw:new float[]{180,0})for(int i=0;i<=700;i++){
                double z=b.getZ()-96-i*.05;canoe.moveTo(b.getX()+x,b.getY()-.35,z,yaw,0);
                h.assertTrue(!canoe.pushable()||canoe.wallWithinReach(-1,0)&&canoe.wallWithinReach(1,0),"wherever the paddles are taken away the front bench reaches both walls: x "+x+", z "+(z-b.getZ())+", heading "+yaw);
            }
            p.stopRiding();q.stopRiding();h.succeed();
        });
    }

    /**
     * 0.4.830 (the owner: "The general functionality was glitched. From the tunnel to diving into the house."): the canoe moves where it
     * is steered, in its front rider's own game, and a speed the server gives its own copy is sent to that game over the one the stroke has
     * just made there, a tick later as nothing at all: held forward through the culvert, the canoe stopped dead after every stroke and
     * took thirty-seven seconds. The server counts the stroke, sounds it and leaves the speed alone.
     */
    private static Fixture speed;
    @AfterBatch(batch="lake_house_speed0830") public static void speedDone(ServerLevel ignored){if(speed!=null){speed.close();speed=null;}}
    @GameTest(template="empty",batch="lake_house_speed0830",timeoutTicks=2400)
    public static void theServerNeverGivesASteeredCanoeASpeedOfItsOwn(GameTestHelper h){
        speed=new Fixture(h);var f=speed;
        f.ready(()->{
            var p=f.player("lake_steers");var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(f.base()),c->p.getUUID().equals(c.owner())).getFirst();var b=f.base();
            h.assertTrue(p.startRiding(canoe),"the reader takes the front bench");
            canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-112,180,0);canoe.setDeltaMovement(Vec3.ZERO);canoe.positionRider(p);
            for(int stroke:new int[]{-1,1,-2,2}){
                h.assertTrue(canoe.push(p,stroke)&&canoe.pushSide(p)==Integer.signum(stroke),"the stroke is counted, and shown to everybody: "+stroke);
                h.assertTrue(canoe.getDeltaMovement().horizontalDistanceSqr()<1e-9,"and the server's own copy is given no speed by it: "+canoe.getDeltaMovement());
                for(int i=0;i<LakeHouseCanoe.STROKE_TICKS;i++)canoe.tick();
            }
            // And whoever moves a canoe takes no speed for it from elsewhere: here the server moves the empty one, and the ridden one is moved in its rider's game.
            canoe.lerpMotion(.1,0,.2);h.assertTrue(canoe.getDeltaMovement().z==.2,"a canoe moved elsewhere is given the speed that is sent for it");
            p.stopRiding();canoe.setDeltaMovement(Vec3.ZERO);canoe.lerpMotion(.1,0,.2);h.assertTrue(canoe.getDeltaMovement().equals(Vec3.ZERO),"and the one moved here is not: "+canoe.getDeltaMovement());
            h.succeed();
        });
    }
    /**
     * 0.4.830: in a game of one, the reader's body on their own screen and their body on the server count as the same one (the same
     * number), and the pose each had before the roof was kept in one place for both. Whichever left the roof first took it, and the other
     * then kept its own duck as what it had been before: for good. From the culvert on the server took the reader for a body a block and
     * a half high, swimming or not, and held them back in the drowned house's doorways until their breath ran out.
     */
    @GameTest(template="empty",batch="lake_house_duck0830")
    public static void theDuckEndsForBothBodiesOfOneReader(GameTestHelper h){
        for(int first=0;first<2;first++){
            var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"lake_two_bodies");
            var bodies=new ServerPlayer[]{new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),profile),new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),profile)};
            bodies[1].setId(bodies[0].getId());h.assertTrue(bodies[0].equals(bodies[1]),"the game takes the two bodies for one, as it does the client's and the server's");
            var leads=bodies[first];var follows=bodies[1-first];
            CanoeRiderPose.apply(leads,true);CanoeRiderPose.apply(follows,true);
            h.assertTrue(leads.getForcedPose()==net.minecraft.world.entity.Pose.CROUCHING&&follows.getForcedPose()==net.minecraft.world.entity.Pose.CROUCHING,"both duck under the roof");
            // One is out from under it a tick before the other, and the other is still seen under it.
            CanoeRiderPose.apply(leads,false);CanoeRiderPose.apply(follows,true);CanoeRiderPose.apply(leads,false);CanoeRiderPose.apply(follows,false);
            h.assertTrue(leads.getForcedPose()==null&&leads.getPose()==net.minecraft.world.entity.Pose.STANDING,"the first out stands up again: "+leads.getForcedPose()+", "+leads.getPose());
            h.assertTrue(follows.getForcedPose()==null&&follows.getPose()==net.minecraft.world.entity.Pose.STANDING,"and so does the other: "+follows.getForcedPose()+", "+follows.getPose());
        }
        h.succeed();
    }
    /**
     * 0.4.830: the canoes lay two blocks and a half off the dock's edge, so that a hand held out at one from the planks fell short unless it
     * was held out from the one right place, and a reader swam to their canoe to get into it. From the planks' edge anywhere along the
     * hull, a hand held out at the middle of it reaches it.
     */
    private static Fixture boarding;
    @AfterBatch(batch="lake_house_board0830") public static void boardingDone(ServerLevel ignored){if(boarding!=null){boarding.close();boarding=null;}}
    @GameTest(template="empty",batch="lake_house_board0830",timeoutTicks=2400)
    public static void everyCanoeIsWithinReachOfTheDock(GameTestHelper h){
        boarding=new Fixture(h);var f=boarding;
        f.ready(()->{
            var b=f.base();for(String name:new String[]{"lake_board_one","lake_board_two","lake_board_three","lake_board_four"})f.player(name);
            var canoes=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(b));h.assertTrue(canoes.size()==4,"four readers are lent four canoes, not "+canoes.size());
            for(var c:canoes){
                var rel=c.position().subtract(Vec3.atLowerCornerOf(b));
                h.assertTrue(!f.out.getBlockCollisions(c,c.getBoundingBox()).iterator().hasNext(),"it lies clear of the dock and its posts: "+rel);
                for(var other:canoes)h.assertTrue(other==c||!other.getBoundingBox().intersects(c.getBoundingBox()),"and of the others: "+rel);
                var p=f.players.stream().filter(q->q.getUUID().equals(c.owner())).findFirst().orElseThrow();
                double x=b.getX()+.5+Math.signum(c.getX()-b.getX()-.5)*1.2;
                for(double along:new double[]{-1.5,0,1.5}){
                    p.moveTo(x,b.getY(),c.getZ()+along,0,0);var eye=p.getEyePosition();var to=c.getBoundingBox().getCenter();
                    var hit=c.getBoundingBox().clip(eye,eye.add(to.subtract(eye).normalize().scale(p.entityInteractionRange())));
                    h.assertTrue(f.solid(BlockPos.containing(p.position().subtract(Vec3.atLowerCornerOf(b)).add(0,-.5,0))),"the reader stands on the planks");
                    h.assertTrue(hit.isPresent(),"a hand held out at the middle of it from the dock's edge, "+along+" along from it, reaches it: "+rel+", "+String.format(java.util.Locale.ROOT,"%.2f",eye.distanceTo(to))+" off");
                    h.assertTrue(f.out.clip(new net.minecraft.world.level.ClipContext(eye,hit.get(),net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()==net.minecraft.world.phys.HitResult.Type.MISS,"with nothing in between");
                }
            }
            h.succeed();
        });
    }
    /**
     * 0.4.830: whoever swims down with the reader takes up room to the eye, not to their body. The house's doors are a block wide, and a
     * partner who caught up in one shoved the reader back out of it, or against its side, a little every tick.
     */
    private static Fixture shoving;
    @AfterBatch(batch="lake_house_shove0830") public static void shovingDone(ServerLevel ignored){if(shoving!=null){shoving.close();shoving=null;}}
    @GameTest(template="empty",batch="lake_house_shove0830",timeoutTicks=2400)
    public static void aPartnerInTheSameDoorwayDoesNotShoveTheReader(GameTestHelper h){
        shoving=new Fixture(h);var f=shoving;
        f.ready(()->{
            var p=f.player("lake_doorway");at(f,p,.5,-24.6,-160.5);
            for(int role:new int[]{LiteraryActor.LAKE_TESS,LiteraryActor.LAKE_THEO}){
                var a=LiteraryRegistry.ACTOR.get().create(f.out);a.appearance(role,2);a.bind(PLACE,p.getUUID());a.setNoGravity(true);a.moveTo(p.getX()+.15,p.getY(),p.getZ()+.2,0,0);f.out.addFreshEntity(a);
                h.assertTrue(a.getBoundingBox().intersects(p.getBoundingBox()),"they are in the doorway together");
                p.setDeltaMovement(Vec3.ZERO);for(int i=0;i<5;i++)a.aiStep();
                h.assertTrue(p.getDeltaMovement().horizontalDistanceSqr()<1e-9,"and the reader is not moved by it: "+p.getDeltaMovement());a.discard();
            }
            h.succeed();
        });
    }
    /**
     * 0.4.830 (client.CanoeHands): the reader's own hands in the culvert. The pushing arm used to be flung up into the corner of the view,
     * upside down and cut off at the elbow, the other held out ahead like a post. Now a hand closes on its wall ahead of the reader and stays
     * where it closed while the hull goes by, lets go once it has fallen behind, and comes forward again low while the other pushes.
     */
    @GameTest(template="empty",batch="lake_house_hands0830")
    public static void aHandStaysWhereItClosedOnTheWallWhileTheHullGoesBy(GameTestHelper h){
        var hands=new CanoeHands();double body=0;
        for(int i=0;i<30;i++)hands.tick(body,1,1,0,false,0);
        for(int side:new int[]{-1,1}){var rest=hands.at(side,1);h.assertTrue(rest[2]<-.7&&rest[1]<.7,"with nobody pushing, the hands rest low at the reader's sides: "+java.util.Arrays.toString(rest));}
        double speed=.2;int side=-1,seen=0;
        for(int stroke=0;stroke<6;stroke++){
            double closed=Double.NaN;
            for(int age=0;age<LakeHouseCanoe.HAND_OVER_HAND;age++){
                body+=speed*Math.pow(.873,age);hands.tick(body,1.05,.95,side,false,age);
                var on=hands.at(side,1);double wall=side<0?1.05:.95;
                if(age<1)continue;
                double along=body+on[0];if(Double.isNaN(closed)){closed=along;h.assertTrue(on[0]>.9&&on[0]<1.5,"it closes on the wall ahead of the reader, where they see it: "+on[0]);}
                if(on[0]<CanoeHands.BEHIND)continue;
                h.assertTrue(Math.abs(along-closed)<1e-6,"stroke "+stroke+", tick "+age+": the hand is still where it closed on the wall, not "+(along-closed)+" along from there");
                h.assertTrue(Math.abs(on[1]-wall)<.13&&on[1]<=wall&&on[2]>-.5&&on[2]<0,"on the wall itself, a little under the eyes: "+java.util.Arrays.toString(on));seen++;
                // Between two ticks it is drawn on the same spot too: the eye goes on by as much as the hull does.
                var half=hands.at(side,.5F);double eye=body-speed*Math.pow(.873,age)*.5;
                if(age>1)h.assertTrue(Math.abs(eye+half[0]-closed)<1e-6,"and between ticks: "+(eye+half[0]-closed));
            }
            var other=hands.at(-side,1);if(stroke>0)h.assertTrue(other[0]>.7&&other[1]<.9,"the other hand has come forward again, in off its wall, for its own stroke: "+java.util.Arrays.toString(other));
            side=-side;
        }
        h.assertTrue(seen>=24,"the hand is on the wall for most of each stroke: "+seen);
        // Pushing back out: it closes beside the reader and is left ahead of them.
        double from=Double.NaN;
        for(int age=0;age<LakeHouseCanoe.HAND_OVER_HAND;age++){
            body-=speed*Math.pow(.873,age);hands.tick(body,1,1,side,true,age);var on=hands.at(side,1);if(age==1)from=on[0];
            if(age>1)h.assertTrue(on[0]>from,"pushing back, the hand is left behind ahead of the reader: "+on[0]+" from "+from);
        }
        h.succeed();
    }

    /**
     * 0.4.830: a stroke is made in the reader's own game and told to the server, which answers with what it has of the strokes a tick or two
     * later. The two used to be kept in one place, so the older answer came in over the stroke just made: the hand on the wall changed
     * back for a tick, and the same hand pushed twice running. Here the reader's own canoe, with their own body on its bench, is fed the
     * server's answers as late as they come: the hands go one over the other, and the canoe is through at three blocks a second.
     */
    private static Fixture echoes;
    @AfterBatch(batch="lake_house_echo0830") public static void echoesDone(ServerLevel ignored){if(echoes!=null){echoes.close();echoes=null;}}
    @GameTest(template="empty",batch="lake_house_echo0830",timeoutTicks=2400)
    public static void theStrokeJustMadeIsNotTakenBackByAnOlderAnswer(GameTestHelper h){
        echoes=new Fixture(h);var f=echoes;
        f.ready(()->{
            var p=f.player("lake_echo");var b=f.base();var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(b),c->p.getUUID().equals(c.owner())).getFirst();
            var theirs=LakeHouseRegistry.CANOE.get().create(f.out);
            var body=new ServerPlayer(f.out.getServer(),f.out,p.getGameProfile(),ClientInformation.createDefault()){@Override public boolean isLocalPlayer(){return true;}};
            body.connection=new net.neoforged.neoforge.common.util.FakePlayer(f.out,p.getGameProfile()).connection;
            canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-125.5,180,0);theirs.moveTo(b.getX()+1,b.getY()-.35,b.getZ()-103,180,0);body.moveTo(theirs.position());
            h.assertTrue(p.startRiding(canoe)&&body.startRiding(theirs)&&canoe.pushable()&&theirs.pushable(),"one reader on the front bench, in the server's game and in their own");
            theirs.setInput(false,false,true,false);canoe.getEntityData().packDirty();
            var answers=new ArrayDeque<List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>>>();int told=0,last=0,lastAt=-99,strokes=0,ticks=0;
            for(;ticks<240&&theirs.getZ()>b.getZ()-118;ticks++){
                theirs.tick();int stroke=theirs.wanted(body);boolean pushed=stroke!=0&&theirs.push(body,stroke);
                if(pushed){
                    h.assertTrue(strokes==0||Integer.signum(stroke)==-last,"tick "+ticks+": the hands push one after the other, not "+last+" and then "+stroke);
                    h.assertTrue(ticks-lastAt>=LakeHouseCanoe.HAND_OVER_HAND,"tick "+ticks+": and each when the other's stroke is all but over, not after "+(ticks-lastAt)+" ticks");
                    last=Integer.signum(stroke);lastAt=ticks;strokes++;
                }
                if(strokes>0&&ticks-lastAt<LakeHouseCanoe.HAND_OVER_HAND)h.assertTrue(theirs.pushSide(body)==last&&Math.abs(theirs.pushAge(body,0)-(ticks-lastAt))<1e-3,"tick "+ticks+": the hand on the wall is still the one that pushed at tick "+lastAt+", not "+theirs.pushSide(body)+" at "+theirs.pushAge(body,0));
                if(told!=0)h.assertTrue(canoe.push(p,told),"tick "+ticks+": the server counts every stroke it is told of");told=pushed?stroke:0;
                canoe.tick();var said=canoe.getEntityData().packDirty();answers.add(said==null?List.of():said);
                if(answers.size()>1)theirs.getEntityData().assignValues(answers.remove());
            }
            h.assertTrue(theirs.getZ()<=b.getZ()-118&&ticks<=112,"held forward, it goes fifteen blocks along the culvert at three blocks a second: "+(b.getZ()-103-theirs.getZ())+" blocks in "+ticks+" ticks, "+strokes+" strokes");
            body.stopRiding();p.stopRiding();h.succeed();
        });
    }
    /**
     * 0.4.830: what to do in the culvert was told in a hundred and forty letters, which stay up for as long as the whole way through takes, two
     * rows deep across both hands, and told again at every mouth. It is short now, and told once to each rider.
     */
    private static Fixture telling;
    @AfterBatch(batch="lake_house_told0830") public static void tellingDone(ServerLevel ignored){if(telling!=null){telling.close();telling=null;}}
    private static List<String> pushLines(ServerPlayer p){NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p).stream().filter(s->s.contains("Hold forward")).toList();}
    @GameTest(template="empty",batch="lake_house_told0830",timeoutTicks=2400)
    public static void whatToDoInTheTunnelIsSaidShortAndOnceToEachRider(GameTestHelper h){
        telling=new Fixture(h);var f=telling;
        f.ready(()->{
            var p=f.player("lake_told_front");var q=f.player("lake_told_back");var r=f.player("lake_told_later");var b=f.base();
            var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(b),c->p.getUUID().equals(c.owner())).getFirst();
            h.assertTrue(p.startRiding(canoe)&&q.startRiding(canoe),"two readers on the two benches");
            java.util.function.DoubleConsumer to=z->{canoe.moveTo(b.getX()+1,b.getY()-.35,b.getZ()+z,180,0);canoe.setDeltaMovement(Vec3.ZERO);canoe.positionRider(p);canoe.tick();canoe.tick();};
            to.accept(-90);h.assertTrue(pushLines(p).isEmpty()&&pushLines(q).isEmpty(),"out on the lake there is nothing to say");
            to.accept(-101.5);var first=pushLines(p);var back=pushLines(q);
            h.assertTrue(first.size()==1&&back.equals(first),"between the walls each rider is told once what to do: "+first+", "+back);
            h.assertTrue(first.getFirst().length()<=40&&Dialogue.noticed(first.getFirst(),100)<=160,"in words that fit one row and are read before the canoe is through: "+first.getFirst()+" ("+Dialogue.noticed(first.getFirst(),100)+" ticks)");
            to.accept(-90);to.accept(-112);to.accept(-131);to.accept(-125);h.assertTrue(pushLines(p).isEmpty()&&pushLines(q).isEmpty(),"and not again, there or back");
            q.stopRiding();pushLines(r);h.assertTrue(r.startRiding(canoe),"a third reader takes the back bench under the roof");to.accept(-112);
            h.assertTrue(pushLines(r).equals(first)&&pushLines(p).isEmpty(),"who gets in there is told there, and nobody else again");
            p.stopRiding();r.stopRiding();h.succeed();
        });
    }
    /**
     * 0.4.830: a canoe is two and a half blocks long, and the game takes hold of it by a square no wider than a boat's in the middle of it. A hand
     * held out at its bow or its stern found nothing there. The pick is the game's own.
     */
    private static Fixture holding;
    @AfterBatch(batch="lake_house_hull0830") public static void holdingDone(ServerLevel ignored){if(holding!=null){holding.close();holding=null;}}
    @GameTest(template="empty",batch="lake_house_hull0830",timeoutTicks=2400)
    public static void theWholeHullCanBeTakenHoldOf(GameTestHelper h){
        holding=new Fixture(h);var f=holding;
        f.ready(()->{
            var p=f.player("lake_hull");var b=f.base();var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(b),c->p.getUUID().equals(c.owner())).getFirst();
            for(double along:new double[]{-1.2,-.6,0,.6,1.2}){
                p.moveTo(b.getX()+.5+Math.signum(canoe.getX()-b.getX()-.5)*1.2,b.getY(),canoe.getZ()+along,0,0);
                var eye=p.getEyePosition();var at=new Vec3(canoe.getX(),canoe.getY()+.3,canoe.getZ()+along);double reach=p.entityInteractionRange();var end=eye.add(at.subtract(eye).normalize().scale(reach));
                var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p,eye,end,p.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),e->!e.isSpectator()&&e.isPickable(),reach*reach);
                h.assertTrue(hit!=null&&hit.getEntity()==canoe,"a hand held out at the hull "+along+" along from its middle takes hold of it");
            }
            h.succeed();
        });
    }
    /** A tick of the game's own swimming, sprinting, by where the swimmer looks: thrust and drag as LivingEntity.travel and Player.travel have them. */
    private static Vec3 swims(Vec3 speed,Vec3 look){
        var ahead=new Vec3(look.x,0,look.z).normalize().scale(.98*.02);return new Vec3(speed.x+ahead.x,speed.y+(look.y-speed.y)*(look.y<-.2?.085:.06),speed.z+ahead.z);
    }
    /** Whether a swimmer's body, .6 each way, is in one of the handrail's posts, or in the front wall beside, over or under the opening. */
    private static boolean againstTheDoor(double x,double y,double z){
        if(y<-24)for(double post:new double[]{-.5,1.5})if(Math.abs(x-post)<.3625&&Math.abs(z+159.5)<.3625)return true;
        return z-.3<-160&&z+.3>-161&&(x-.3<0||x+.3>1||y+.6>-23);
    }
    /**
     * 0.4.830 (the owner: "The general functionality was glitched. From the tunnel to diving into the house."): the house's front door is one
     * block wide, between two handrails, and the first dive one breath long. In play a swimmer who came at it half a block off was stopped
     * dead by the rail and again by the jamb: half the time from the garden to the hall. Whoever swims for it is drawn to its middle, and
     * nobody else is.
     */
    @GameTest(template="empty",batch="lake_house_doorway0830")
    public static void whoeverSwimsForTheFrontDoorGetsThroughIt(GameTestHelper h){
        for(int way=-1;way<=1;way+=2)for(double x=-.6;x<=1.65;x+=.2)for(double drift=-.1;drift<=.11;drift+=.05)for(double y:new double[]{-24.6,-23.9,-23.2}){
            var r=new Vec3(x,y,way<0?-156.6:-164.4);var v=new Vec3(drift,0,way*.1);var beyond=new Vec3(.5,-24,way<0?-166:-154);int ticks=0,stopped=0;
            for(;ticks<120&&(way<0?r.z>-161:r.z<-160);ticks++){
                var look=beyond.subtract(r.add(0,.4,0)).normalize();
                v=swims(v.add(io.github.knaitoe.theoldesthouse.client.LakeDoorway.help(r,v,look)),look);
                double nx=r.x+v.x,ny=Math.max(-25,r.y+v.y),nz=r.z+v.z;
                if(againstTheDoor(nx,r.y,r.z)){nx=r.x;v=new Vec3(0,v.y,v.z);}
                if(againstTheDoor(nx,ny,r.z)){ny=r.y;v=new Vec3(v.x,0,v.z);}
                if(againstTheDoor(nx,ny,nz)){nz=r.z;v=new Vec3(v.x,v.y,0);stopped++;}
                r=new Vec3(nx,ny,nz);v=v.multiply(.9,.8,.9);
            }
            h.assertTrue(stopped<=1&&ticks<=32,"on the way "+(way<0?"in":"out")+" from x "+x+", y "+y+", drifting "+drift+": through the front door without being stopped by it; stopped for "+stopped+" of "+ticks+" ticks");
        }
        var by=new Vec3(1.2,-24,-158);
        for(var look:List.of(new Vec3(1,0,0),new Vec3(-.95,0,-.3),new Vec3(0,1,0)))h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakeDoorway.help(by,Vec3.ZERO,look).equals(Vec3.ZERO),"whoever looks along the wall or up it goes where they like: "+look);
        for(var at:List.of(new Vec3(1.2,-24,-153),new Vec3(4,-24,-158),new Vec3(1.2,-20,-158),new Vec3(1.2,-24,-165)))h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakeDoorway.help(at,Vec3.ZERO,new Vec3(0,0,-1)).equals(Vec3.ZERO),"and so does whoever is not near it, or through it: "+at);
        h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakeDoorway.help(by,Vec3.ZERO,new Vec3(0,0,-1)).length()<=.045,"and it is never stronger than the swimmer");
        h.succeed();
    }
    /**
     * 0.4.830: the canoe is drawn two and a half blocks long, and the box that floats and strikes things is half that: beside the raft, the dock or a
     * bank the last half block of it lay inside the planks. It stops where its stem does, comes out again where it was turned into something,
     * and the server does not argue about it with the game of whoever steers.
     */
    private static Fixture bows;
    @AfterBatch(batch="lake_house_bow0830") public static void bowsDone(ServerLevel ignored){if(bows!=null){bows.close();bows=null;}}
    @GameTest(template="empty",batch="lake_house_bow0830",timeoutTicks=2400)
    public static void theCanoeStopsWhereItsStemDoes(GameTestHelper h){
        bows=new Fixture(h);var f=bows;
        f.ready(()->{
            var p=f.player("lake_bow");var b=f.base();var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(b),c->p.getUUID().equals(c.owner())).getFirst();
            double half=21/16D,raft=b.getZ()+LakeHouse.RAFT.getZ()+3;
            canoe.moveTo(b.getX()+6.5,b.getY()-.45,raft+4,180,0);
            for(int i=0;i<60;i++){canoe.setDeltaMovement(0,canoe.getDeltaMovement().y,-.2);canoe.tick();}
            double off=canoe.getZ()-half-raft;h.assertTrue(off>-.12&&off<.3,"bow on, it stops with its stem at the raft's planks, not in them: "+off+" from them");
            canoe.moveTo(b.getX()+6.5,b.getY()-.45,raft+.8,180,0);canoe.setDeltaMovement(Vec3.ZERO);
            for(int i=0;i<80;i++)canoe.tick();
            off=canoe.getZ()-half-raft;h.assertTrue(off>-.12&&off<1,"turned into the planks, it comes out of them: "+off+" from them");
            canoe.moveTo(b.getX()+6.5,b.getY()-.45,raft+1,180,0);double from=canoe.getZ();canoe.move(MoverType.PLAYER,new Vec3(0,0,-.2));
            h.assertTrue(Math.abs(from-canoe.getZ()-.2)<1e-6,"where the game of whoever steers says it went, the server puts it: "+(from-canoe.getZ()));
            h.succeed();
        });
    }
    private static Fixture outs;
    @AfterBatch(batch="lake_house_out0830") public static void outsDone(ServerLevel ignored){if(outs!=null){outs.close();outs=null;}}
    /**
     * 0.4.830: whoever gets out beside the raft or the dock stands on it. The game looks no farther than the side of a boat's box, and this
     * hull is twice as long as its box: bow on to the raft it found water, stood the reader on the canoe, and their next step went into the gap.
     */
    @GameTest(template="empty",batch="lake_house_out0830",timeoutTicks=2400)
    public static void whoeverGetsOutBesideTheRaftStandsOnIt(GameTestHelper h){
        outs=new Fixture(h);var f=outs;
        f.ready(()->{
            var p=f.player("lake_out");var b=f.base();var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(b),c->p.getUUID().equals(c.owner())).getFirst();
            double raft=LakeHouse.RAFT.getZ()+3,floats=canoe.getY()-b.getY();
            // Where the canoe lies, how it is turned, which way they look: bow on to the raft, a little askew, along it, and at its place by the dock.
            record Way(String what,double x,double z,float yaw,float look){}
            for(var w:List.of(new Way("bow on to the raft",6.5,raft+1.34,180,180),new Way("askew to the raft",5.2,raft+1.4,150,170),new Way("along the raft",6.5,raft+.75,90,90),new Way("lent, by the dock",3.5,-19.5,180,120))){
                canoe.moveTo(b.getX()+w.x(),b.getY()+floats,b.getZ()+w.z(),w.yaw(),0);
                h.assertTrue(p.startRiding(canoe,true),"they are in it, "+w.what());p.setYRot(w.look());canoe.positionRider(p);p.stopRiding();
                var r=p.position().subtract(Vec3.atLowerCornerOf(b));boolean raftOrDock=w.what().contains("raft")?r.z<=raft&&r.z>=LakeHouse.RAFT.getZ()-2&&r.x>=3&&r.x<=10:r.x>=-1&&r.x<=2;
                h.assertTrue(raftOrDock&&Math.abs(r.y)<.01&&f.out.noCollision(p),"they get out onto what is beside them, "+w.what()+": "+r);
            }
            canoe.moveTo(b.getX()+6.5,b.getY()+floats,b.getZ()-60,180,0);p.startRiding(canoe,true);p.stopRiding();
            h.assertTrue(p.position().distanceTo(canoe.position())<1.6,"out on the water there is nowhere but the canoe: "+p.position().subtract(canoe.position()));
            h.succeed();
        });
    }
    /**
     * 0.4.830 (client.LakeWater): the game brightens the color of its water the longer one is under it, to a blue brighter than anything at the
     * bottom of this lake, so the drowned house's doorways and windows shone and its walls did not. The third lake's water keeps the
     * color of its own depth: a murky green near the light, and all but black where the house stands.
     */
    @GameTest(template="empty",batch="lake_house_water0830")
    public static void theDeepWaterIsDarkerThanTheHouseThatStandsInIt(GameTestHelper h){
        float before=Float.MAX_VALUE;
        for(double depth=0;depth<=40;depth+=.25){
            var c=io.github.knaitoe.theoldesthouse.client.LakeWater.color(depth);float light=c[0]*.3F+c[1]*.59F+c[2]*.11F;
            h.assertTrue(light<before,"it darkens all the way down: "+light+" after "+before+" at "+depth);before=light;
            h.assertTrue(c[1]>=c[2]&&c[1]>c[0],"a lake's green, not the sea's blue: "+Arrays.toString(c)+" at "+depth);
            float far=io.github.knaitoe.theoldesthouse.client.LakeWater.far(depth),next=io.github.knaitoe.theoldesthouse.client.LakeWater.far(depth+.25);
            h.assertTrue(next<=far&&far-next<.4F,"and closes in little by little, nowhere at a step: "+far+", then "+next+" at "+depth);
        }
        double door=-(LakeHouse.FRONT_DOOR.getY()+.7);var there=io.github.knaitoe.theoldesthouse.client.LakeWater.color(door);
        h.assertTrue(Math.max(there[0],Math.max(there[1],there[2]))<.03F,"at the front door it is all but black: "+Arrays.toString(there));
        h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakeWater.far(door)>=6&&io.github.knaitoe.theoldesthouse.client.LakeWater.far(door)<=8,"where a diver sees as far as the walls beside them: "+io.github.knaitoe.theoldesthouse.client.LakeWater.far(door));
        h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakeWater.far(.5)>=-LakeHouse.EAVES+6,"and from the raft's side the roof can be made out down to its eaves: "+io.github.knaitoe.theoldesthouse.client.LakeWater.far(.5));
        h.succeed();
    }

    /** Every spot, by quarter blocks from the base, where the body of a swimmer (.6 each way) can be who comes from the garden before the front door: in the house, under it and close about it. */
    private static Set<Long> swum(Fixture f){
        var b=f.base();var near=new net.minecraft.world.level.levelgen.structure.BoundingBox(-40,-176,-724,44,-8,-626);
        var seen=new HashSet<Long>();var shut=new HashSet<Long>();var next=new ArrayDeque<BlockPos>();var from=new BlockPos(2,-96,-630);next.add(from);seen.add(from.asLong());
        while(!next.isEmpty()){
            var at=next.poll();
            for(var side:Direction.values()){
                var to=at.relative(side);long key=to.asLong();if(!near.isInside(to)||seen.contains(key)||shut.contains(key))continue;
                double x=b.getX()+to.getX()/4D,y=b.getY()+to.getY()/4D,z=b.getZ()+to.getZ()/4D;
                if(f.out.noCollision(new AABB(x-.3,y,z-.3,x+.3,y+.6,z+.3))){seen.add(key);next.add(to);}else shut.add(key);
            }
        }
        return seen;
    }
    private static boolean reached(Set<Long> swum,Vec3 at){
        for(var q:BlockPos.betweenClosed(BlockPos.containing(at.x*4-1.5,at.y*4-1.5,at.z*4-1.5),BlockPos.containing(at.x*4+1.5,at.y*4+1.5,at.z*4+1.5)))if(swum.contains(q.asLong()))return true;
        return false;
    }
    private static final Map<String,Vec3> ROOMS=new LinkedHashMap<>(),BELOW=new LinkedHashMap<>();
    static{
        ROOMS.put("the hall",new Vec3(.5,-24,-167));ROOMS.put("the dining room",new Vec3(-3,-22.5,-167));ROOMS.put("the lounge",new Vec3(3.5,-22.5,-167.5));
        ROOMS.put("the study",new Vec3(-5,-22.5,-174));ROOMS.put("the kitchen",new Vec3(6,-22.5,-172));
        ROOMS.put("the head of the stair",new Vec3(.5,-18.5,-177.5));ROOMS.put("the upstairs hall",new Vec3(.5,-18.5,-164));ROOMS.put("the dressing room",new Vec3(-5,-17.5,-165));
        ROOMS.put("the front bedroom",new Vec3(6,-17,-164));ROOMS.put("the back bedroom",new Vec3(6,-17,-173));ROOMS.put("the child's room",new Vec3(-5,-17,-174));ROOMS.put("the eaves",new Vec3(.5,-12,-173));
        BELOW.put("the pool",Vec3.atCenterOf(LakeHouseInterior.POOL));BELOW.put("the sauna",Vec3.atCenterOf(LakeHouseInterior.SAUNA));
    }
    private static Fixture dark;
    @AfterBatch(batch="lake_house_dark0830") public static void darkDone(ServerLevel ignored){if(dark!=null){dark.close();dark=null;}}
    /** 0.4.830: the flashlight dies once, in the lounge; up in the air it comes back on, and the rest of the house need not be looked for blind that night. */
    @GameTest(template="empty",batch="lake_house_dark0830",timeoutTicks=2400)
    public static void theFlashlightThatDiesInTheLoungeComesBackOnInTheAir(GameTestHelper h){
        dark=new Fixture(h);var f=dark;
        f.ready(()->{
            var p=f.player("lake_dark");var b=f.base();var own=LiteraryVignettes.personal(f.data(),p.getUUID(),PLACE);own.putInt("Visit",2);own.putInt("Beat",1);
            at(f,p,3.5,-23,-166);LakeHouse.reader(p,b,own);h.assertTrue(own.getBoolean("FlashlightOut"),"it dies in the lounge");
            at(f,p,.5,-23,-166);for(int i=0;i<40;i++)LakeHouse.reader(p,b,own);h.assertTrue(own.getBoolean("FlashlightOut"),"and stays dead for as long as they are down there");
            NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);
            at(f,p,6.5,0,-172.5);LakeHouse.reader(p,b,own);h.assertTrue(own.getBoolean("FlashlightOut"),"not the moment they are out of the water");
            for(int i=0;i<12;i++)LakeHouse.reader(p,b,own);
            NativeTestPlayers.flush(p);var said=NativeTestPlayers.messages(p).stream().filter(s->s.contains("flashlight")).toList();
            h.assertTrue(!own.getBoolean("FlashlightOut")&&said.size()==1,"in the air it comes back on, and they are told once: "+said);
            at(f,p,3.5,-23,-166);for(int i=0;i<4;i++)LakeHouse.reader(p,b,own);h.assertTrue(!own.getBoolean("FlashlightOut"),"it dies only once");
            h.succeed();
        });
    }
    /** 0.4.830: the hall of the pool is a dim, warm water one sees across: the dress that comes down through it was lost in one flat violet. */
    @GameTest(template="empty",batch="lake_house_pool_water0830")
    public static void theDressIsSeenComingDownThroughThePoolsWater(GameTestHelper h){
        var dress=new Vec3(.5,-38,-174.5);
        for(var eyes:List.of(new Vec3(2.9,-38.3,-170.6),new Vec3(-6,-38.5,-172),new Vec3(7,-39,-177),new Vec3(.5,-42.5,-173))){
            var c=io.github.knaitoe.theoldesthouse.client.LakeWater.color(eyes,false);float light=c[0]*.3F+c[1]*.59F+c[2]*.11F,far=io.github.knaitoe.theoldesthouse.client.LakeWater.far(eyes,false);
            h.assertTrue(far>eyes.distanceTo(dress)+2,"from "+eyes+" one sees farther than to the dress: "+far+" of "+eyes.distanceTo(dress));
            h.assertTrue(c[0]>=c[1]&&c[1]>=c[2],"it is warm: "+Arrays.toString(c));h.assertTrue(light>.02F&&light<.1F,"and dim, but not black, behind a black dress: "+light);
        }
        for(var eyes:List.of(new Vec3(3,-38.3,-164),new Vec3(.5,-30,-174.5),new Vec3(.5,-23.4,-166))){
            var c=io.github.knaitoe.theoldesthouse.client.LakeWater.color(eyes,false);var deep=io.github.knaitoe.theoldesthouse.client.LakeWater.color(-eyes.y);
            h.assertTrue(Arrays.equals(c,deep)&&io.github.knaitoe.theoldesthouse.client.LakeWater.far(eyes,false)==io.github.knaitoe.theoldesthouse.client.LakeWater.far(-eyes.y),"in the passage's far end and on the floors above it is the lake's own: "+Arrays.toString(c)+" at "+eyes);
        }
        float before=io.github.knaitoe.theoldesthouse.client.LakeWater.far(new Vec3(3,-38.3,-163),false);
        for(double z=-163;z>-175;z-=.25){float far=io.github.knaitoe.theoldesthouse.client.LakeWater.far(new Vec3(3,-38.3,z),false);h.assertTrue(Math.abs(far-before)<1.2F,"it opens up little by little on the way in: "+before+", then "+far+" at "+z);before=far;}
        // The cedar room: a pale, close haze, and none outside its door.
        var steam=new Vec3(6.5,-38.4,-165.5);var in=io.github.knaitoe.theoldesthouse.client.LakeWater.color(steam,false);
        h.assertTrue(in[0]>in[2]&&in[0]*.3F+in[1]*.59F+in[2]*.11F>.1F&&io.github.knaitoe.theoldesthouse.client.LakeWater.far(steam,false)<=7,"in the cedar room there is steam: "+Arrays.toString(in));
        // With every lamp on: clear from the front of the house to the back, and dark past its windows; and from outside it is seen a long way off.
        for(var eyes:List.of(steam,dress,new Vec3(.5,-23.4,-163),new Vec3(-5,-17.4,-165))){
            var c=io.github.knaitoe.theoldesthouse.client.LakeWater.color(eyes,true);h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakeWater.far(eyes,true)>=30&&Math.max(c[0],Math.max(c[1],c[2]))<.08F,"lit, the rooms are clear and what is outside is dark: "+Arrays.toString(c)+" at "+eyes);
        }
        var garden=new Vec3(.5,-20,-150);h.assertTrue(Arrays.equals(io.github.knaitoe.theoldesthouse.client.LakeWater.color(garden,true),io.github.knaitoe.theoldesthouse.client.LakeWater.color(20))&&io.github.knaitoe.theoldesthouse.client.LakeWater.far(garden,true)>=20,"outside it is the lake's own water, and the house shows through it");
        h.succeed();
    }
    private static Fixture pulled;
    @AfterBatch(batch="lake_house_pulls0830") public static void pulledDone(ServerLevel ignored){if(pulled!=null){pulled.close();pulled=null;}}
    /**
     * 0.4.830: the pool draws whoever is in it down, and the hose holds whoever is at its end, in their own game. The server knows nothing of how fast a
     * swimmer goes; every speed it sent put an end to theirs, four times a second.
     */
    @GameTest(template="empty",batch="lake_house_pulls0830",timeoutTicks=2400)
    public static void theServerLeavesASwimmersSpeedToTheirOwnGame(GameTestHelper h){
        pulled=new Fixture(h);var f=pulled;
        f.ready(()->{
            var p=f.player("lake_pulled");var b=f.base();var own=LiteraryVignettes.personal(f.data(),p.getUUID(),PLACE);var speed=new Vec3(.1,0,0);
            own.putInt("Visit",3);own.putInt("Beat",2);at(f,p,LakeHouseInterior.POOL.getX()+.5,LakeHouseInterior.POOL.getY(),LakeHouseInterior.POOL.getZ()+.5);
            for(int i=0;i<4;i++){p.setDeltaMovement(speed);p.hurtMarked=false;LakeHouse.reader(p,b,own);h.assertTrue(!p.hurtMarked&&p.getDeltaMovement().equals(speed),"in the pool, nothing is said to a swimmer about their speed: "+p.getDeltaMovement());}
            own.putInt("Visit",2);own.putInt("Beat",1);p.setItemSlot(EquipmentSlot.HEAD,LakeHouseGear.lend(p,LakeHouseRegistry.HELMET.get()));at(f,p,4.5,-22,-146.5);
            NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);
            for(int i=0;i<4;i++){p.setDeltaMovement(speed);p.hurtMarked=false;LakeHouse.reader(p,b,own);h.assertTrue(!p.hurtMarked&&p.getDeltaMovement().equals(speed),"nor beyond the end of the hose: "+p.getDeltaMovement());}
            NativeTestPlayers.flush(p);
            h.succeed();
        });
    }
    /** 0.4.830: how the two of them pull: steadily, weaker than a swimmer who means to go the other way, and nowhere else. */
    @GameTest(template="empty",batch="lake_house_draw0830")
    public static void thePoolDrawsDownAndTheHoseHoldsAndNeitherJerks(GameTestHelper h){
        var pool=Vec3.atBottomCenterOf(LakeHouseInterior.POOL);
        for(double y=-43;y<=-38;y+=.5){var draw=io.github.knaitoe.theoldesthouse.client.LakePulls.pool(new Vec3(pool.x,y,pool.z));h.assertTrue(draw.y<0&&draw.y>=-.02&&draw.x==0&&draw.z==0,"over the pool and in it the water goes down: "+draw+" at "+y);}
        for(var at:List.of(new Vec3(7,-39,-174),new Vec3(.5,-39,-171.3),new Vec3(3,-39,-166),new Vec3(.5,-30,-174.5),new Vec3(6.5,-40,-165.5)))h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakePulls.pool(at).equals(Vec3.ZERO),"beside it, in the passage and above the hall it is still: "+at);
        var r=new Vec3(pool.x,-42.9,pool.z);var v=Vec3.ZERO;int ticks=0;
        for(;ticks<200&&r.y<-39.5;ticks++){v=swims(v.add(io.github.knaitoe.theoldesthouse.client.LakePulls.pool(r)),new Vec3(0,1,0));r=r.add(v);v=v.multiply(.9,.8,.9);}
        h.assertTrue(ticks<60,"whoever looks up and swims is out of it in three seconds: "+ticks+" ticks");
        var top=new Vec3(4.5,.8,-172.5);
        for(var way:List.of(new Vec3(0,-.6,1).normalize(),new Vec3(-1,-1.2,0).normalize(),new Vec3(0,-1,0))){
            h.assertTrue(io.github.knaitoe.theoldesthouse.client.LakePulls.hose(top.add(way.scale(LakeHouseDive.HOSE-.1))).equals(Vec3.ZERO),"within its reach the hose does not pull");
            r=top.add(way.scale(LakeHouseDive.HOSE-3));v=way.scale(.18);double most=0,farthest=0;
            for(int i=0;i<160;i++){
                var was=v;var pull=io.github.knaitoe.theoldesthouse.client.LakePulls.hose(r);v=swims(v.add(pull),way);most=Math.max(most,pull.length());
                r=r.add(v);v=v.multiply(.9,.8,.9);farthest=Math.max(farthest,r.distanceTo(top));
            }
            h.assertTrue(farthest<LakeHouseDive.HOSE+1.5&&r.distanceTo(top)>LakeHouseDive.HOSE-.5,"whoever swims on is held where it ends: "+r.distanceTo(top)+", at the most "+farthest);
            h.assertTrue(most<=.1,"and never thrown back: "+most);
        }
        h.succeed();
    }
    /**
     * 0.4.830: "The chair is dry. Air catches in your lungs." was never read: the game says how to get up again a tick after somebody sits down, in the
     * same place on the screen. It says so once the House's line has been read.
     */
    @GameTest(template="empty",batch="lake_house_line0830",timeoutTicks=100)
    public static void whatTheHouseSaysOfASeatIsReadBeforeHowToGetUpAgain(GameTestHelper h){
        int read=Dialogue.noticed("The chair is dry. Air catches in your lungs.");
        h.assertTrue(Dialogue.waits("mount.onboard",true,read-1),"the game's line on getting up waits for a line of the House's that has just been said");
        h.assertTrue(!Dialogue.waits("mount.onboard",true,10),"but not for one that is going already");
        h.assertTrue(!Dialogue.waits("mount.onboard",false,read),"nor for a line of the game's own");
        h.assertTrue(!Dialogue.waits("block.minecraft.bed.occupied",true,read),"and what the game has to say of something else is said at once");
        h.succeed();
    }
    /**
     * 0.4.830: down the stair behind the wardrobe the flashlight's beam ran along with the steps, ten blocks off, and a swimmer with a light in their
     * hand could not see the wall beside them. The light hangs where the beam lands, and never farther off than lets them see what is round them.
     */
    @AfterBatch(batch="lake_house_beam0830") public static void beamDone(ServerLevel l){if(beam!=null){beam.close();beam=null;}}
    private static Fixture beam;
    @GameTest(template="empty",batch="lake_house_beam0830",timeoutTicks=2400)
    public static void theFlashlightAlsoLightsWhatIsRoundTheSwimmer(GameTestHelper h){
        var f=beam=new Fixture(h);var p=f.player("lake_beam");p.setItemInHand(InteractionHand.MAIN_HAND,LakeHouseGear.lend(p,LakeHouseRegistry.FLASHLIGHT.get()));
        f.ready(()->{
            at(f,p,.45,-28.9,-172.1);p.setForcedPose(net.minecraft.world.entity.Pose.SWIMMING);p.setYRot(0);p.setXRot(45);p.tickCount=2;LakeHouseDive.light(p);
            var far=LakeHouseDive.lightAt(p.getUUID());h.assertTrue(far!=null,"the beam has put its light somewhere down the stair");
            double off=far.getCenter().distanceTo(p.getEyePosition());h.assertTrue(off<=6.9,"near enough that the walls beside them are not black: "+off+" blocks away");
            p.setYRot(-90);p.setXRot(0);p.tickCount=4;LakeHouseDive.light(p);
            var near=LakeHouseDive.lightAt(p.getUUID());h.assertTrue(near!=null&&near.getX()==f.base().getX()+1,"and at the wall, where they hold it on the wall: "+near.subtract(f.base()));h.succeed();
        });
    }
    /**
     * 0.4.830: whoever goes down in Tess's place is drawn as they are. They were drawn swimming wherever their eyes were under water, so a friend who stood
     * beside the diver in the cedar room seemed to lie there with both arms stretched out before the diver's face.
     */
    @AfterBatch(batch="lake_house_bearing0830") public static void bearingDone(ServerLevel l){if(bearing!=null){bearing.close();bearing=null;}}
    private static Fixture bearing;
    @GameTest(template="empty",batch="lake_house_bearing0830",timeoutTicks=2400)
    public static void whoeverStandsInTheCedarRoomIsDrawnOnTheirFeet(GameTestHelper h){
        var f=bearing=new Fixture(h);
        f.ready(()->{
            var p=f.player("lake_bearing");at(f,p,6.5,-40,-164.5);
            h.assertTrue(p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&LakeHousePairs.bearing(p)==0,"on their feet on its floor, with the water over their head: "+LakeHousePairs.bearing(p));
            p.setPose(net.minecraft.world.entity.Pose.SWIMMING);h.assertTrue(LakeHousePairs.bearing(p)==2,"swimming when they swim");
            at(f,p,1,0,-15);p.setPose(net.minecraft.world.entity.Pose.STANDING);h.assertTrue(LakeHousePairs.bearing(p)==0,"on the dock on their feet as well");
            var canoe=f.out.getEntitiesOfClass(LakeHouseCanoe.class,LakeHouse.box(f.base()),c->p.getUUID().equals(c.owner())).getFirst();
            h.assertTrue(p.startRiding(canoe)&&LakeHousePairs.bearing(p)==1,"and sitting in the canoe");h.succeed();
        });
    }
    private static Fixture ways;
    @AfterBatch(batch="lake_house_ways0830") public static void waysDone(ServerLevel ignored){if(ways!=null){ways.close();ways=null;}}
    /**
     * 0.4.830: every room the story asks for can be swum to from the front door. The stair filled the hall from wall to wall in front of the only
     * openings into the study and the kitchen, so nobody ever came to the wardrobe, the pool or the sauna, and no ending could be reached, in any
     * world. Every case had set its reader down in the rooms.
     */
    @GameTest(template="empty",batch="lake_house_ways0830",timeoutTicks=2400)
    public static void everyRoomOfTheDrownedHouseCanBeSwumTo(GameTestHelper h){
        ways=new Fixture(h);var f=ways;
        f.ready(()->{
            var p=f.player("lake_ways");var b=f.base();var before=swum(f);
            ROOMS.forEach((name,at)->h.assertTrue(reached(before,at),name+" can be swum to from the front door"));
            BELOW.forEach((name,at)->h.assertTrue(!reached(before,at),"nobody comes to "+name+" but through the wardrobe"));
            var own=LiteraryVignettes.personal(f.data(),p.getUUID(),PLACE);own.putInt("Visit",3);
            h.assertTrue(LakeHouseStory.click(p,b,LakeHouseInterior.CLOSET,own),"the wardrobe in the study swings away");
            var after=swum(f);
            BELOW.forEach((name,at)->h.assertTrue(reached(after,at),name+" can be swum to once the wardrobe is out of the way"));
            h.succeed();
        });
    }
    private static Fixture older;
    @AfterBatch(batch="lake_house_older0830") public static void olderDone(ServerLevel ignored){if(older!=null){older.close();older=null;}}
    /** 0.4.830: and in a house that has stood since before that, once nobody is in it: whoever is, finds the walls where they were when they came in. */
    @GameTest(template="empty",batch="lake_house_older0830",timeoutTicks=2400)
    public static void aHouseThatStoodBeforeIsOpenedWhenNobodyIsInIt(GameTestHelper h){
        older=new Fixture(h);var f=older;var b=f.base();
        f.ready(()->{
            var p=f.player("lake_older");p.setNoGravity(true);
            for(int x=-8;x<=-3;x++)for(int y=-25;y<=-21;y++)f.out.setBlock(b.offset(x,y,-170),LakeHouseRegistry.WALL.get().defaultBlockState(),2);
            // And the furniture of that time: its table is what tells such a house from one laid since.
            for(int z=-167;z<=-165;z++)for(int x=-7;x<=-4;x++)f.out.setBlock(b.offset(x,-25,z),LakeHouseFittingBlock.of(LakeHouseFittingBlock.Kind.TABLE,Direction.NORTH),2);
            p.moveTo(b.getX()+.5,b.getY()-24,b.getZ()-165.5);
            h.assertTrue(!reached(swum(f),ROOMS.get("the study")),"the study is walled up, as it was");
            h.runAfterDelay(100,()->{
                h.assertTrue(!reached(swum(f),ROOMS.get("the study")),"nothing changes about somebody who is in the house");
                p.moveTo(b.getX()+7.5,b.getY(),b.getZ()-173.5);int[] waited={0};Runnable[] look=new Runnable[1];
                look[0]=()->{if(reached(swum(f),ROOMS.get("the study"))){
                    for(int y=LakeHouse.EAVES;y<=LakeHouse.CHIMNEY.getY();y++)for(int x=0;x<=1;x++)
                        h.assertTrue(f.out.getBlockState(b.offset(LakeHouse.CHIMNEY.getX()+x,y,LakeHouse.CHIMNEY.getZ())).is(LakeHouseRegistry.DROWNED_BRICK.get()),"its roof is laid round the chimney, not through it: "+x+","+y);
                    h.succeed();return;}h.assertTrue(++waited[0]<20,"once they are out of it, the way into the study is there");h.runAfterDelay(20,()->look[0].run());};look[0].run();
            });
        });
    }

    @GameTest(template="empty",batch="lake_house_account",timeoutTicks=200)
    public static void theRentalLogThenTheAccountResolveTheReadersOwnStory(GameTestHelper h){
        var f=new Fixture(h);
        try{
            var p=f.player("lake_reader");
            f.read(p,LakeHouse.SOURCE);
            h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.LAKE_HOUSE),"the log alone resolves nothing");
            var own=LiteraryVignettes.personal(f.data(),p.getUUID(),PLACE);own.putBoolean("Ready",true);own.putString("Outcome",LakeHouse.STAYED);LiteraryVignettes.save(f.data(),p.getUUID(),PLACE,own);
            f.read(p,LakeHouse.ACCOUNT);
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.LAKE_HOUSE),"the log and then the account resolve the reader's own lake house");
            h.assertTrue(LakeHouse.account(own).startsWith("THE PLACE AT THE TABLE")&&!LakeHouse.account(new net.minecraft.nbt.CompoundTag()).equals(LakeHouse.account(own)),"each ending has its own account");
            h.succeed();
        }finally{f.close();}
    }
}
