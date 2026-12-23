package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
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

    // The canoes are lent into the dock's entity sections, so the case waits for them to load (run 1338 found none on a loaded runner).
    private static Fixture lending;
    @AfterBatch(batch="lake_house_canoe") public static void lendingDone(ServerLevel ignored){if(lending!=null){lending.close();lending=null;}}
    @GameTest(template="empty",batch="lake_house_canoe",timeoutTicks=900)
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

    /** Puts a reader at a spot relative to the scene, facing north, and refreshes what their eyes are in. */
    private static Fixture pushing;
    @AfterBatch(batch="lake_house_push0491") public static void pushingDone(ServerLevel ignored){if(pushing!=null){pushing.close();pushing=null;}}
    @GameTest(template="empty",batch="lake_house_push0491",timeoutTicks=600)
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
            float health=p.getHealth();var before=canoe.position();h.assertTrue(canoe.push(p,-1)&&canoe.getDeltaMovement().z<0&&canoe.getDeltaMovement().x>0,"the first stroke moves forward and away from the reader's own left (west) wall");canoe.move(net.minecraft.world.entity.MoverType.SELF,canoe.getDeltaMovement());
            h.assertTrue(canoe.position().distanceTo(before)>.1&&!canoe.push(p,1),"native collision applies real movement and blocks an immediate second stroke");
            h.runAfterDelay(LakeHouseCanoe.STROKE_TICKS+1,()->{
                canoe.moveTo(f.base().getX()+.70,canoe.getY(),canoe.getZ(),180,0);canoe.positionRider(p);canoe.positionRider(tess);h.assertTrue(!f.out.getBlockCollisions(canoe,canoe.getBoundingBox()).iterator().hasNext()&&canoe.wallWithinReach(-1)&&canoe.wallWithinReach(1),"the off-centre original clears native wall collision and can still reach the opposite wall");canoe.setDeltaMovement(Vec3.ZERO);h.assertTrue(canoe.push(p,-1)&&canoe.getDeltaMovement().x>0&&canoe.getDeltaMovement().z<0,"the same hand may push again, off the near left wall and away from it");
                h.assertTrue(p.getHealth()==health&&!p.isInWall()&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&p.getAirSupply()==p.getMaxAirSupply(),"actual rider ticks and the first two native strokes cost neither health nor breath under the roof");
            });
            h.runAfterDelay(LakeHouseCanoe.STROKE_TICKS*2+2,()->{
                canoe.moveTo(f.base().getX()+1,canoe.getY(),f.base().getZ()-112,120,0);canoe.positionRider(p);canoe.setDeltaMovement(Vec3.ZERO);
                h.assertTrue(canoe.channelYaw()==180&&canoe.push(p,2)&&canoe.getDeltaMovement().z>0&&canoe.getDeltaMovement().x<0,"turned askew, a back stroke still runs along the culvert, back out and away from the right wall");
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
            h.assertTrue(cell!=null&&f.out.getBlockState(cell).is(Blocks.LIGHT)&&f.out.getBlockState(cell).getValue(LightBlock.WATERLOGGED),"the beam lands as a real light in the water: "+cell);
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
                for(int x=LakeHouse.HEAD_WEST-1;x<=LakeHouse.HEAD_EAST+1;x++)for(int d=1;d<=2;d++){var s1=f.out.getBlockState(b.offset(x,-1,z+out*d));if(s1.is(Blocks.COBBLESTONE)||s1.is(Blocks.MOSSY_COBBLESTONE)||s1.is(Blocks.ANDESITE))stone++;}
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
    @GameTest(template="empty",batch="lake_house_back0560",timeoutTicks=400)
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
