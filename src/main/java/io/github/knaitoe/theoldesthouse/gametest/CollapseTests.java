package io.github.knaitoe.theoldesthouse.gametest;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder(TheOldestHouse.MOD_ID) @PrefixGameTestTemplate(false)
public final class CollapseTests {
    private static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel l;final BlockPos origin,b;final HouseSavedData oldHouse;final LabyrinthData oldData;final MotherCollection oldMother;final long oldDayTime;
        final List<ServerPlayer> players=new ArrayList<>();final List<net.minecraft.world.level.ChunkPos> chunks=new ArrayList<>();
        Fixture(GameTestHelper h,int n){this.h=h;var s=h.getLevel().getServer();l=HouseTestLevel.get(s);origin=new BlockPos(n,80,n);b=FinaleArchitecture.base(origin);
            oldHouse=HouseSavedData.get(s);oldData=LabyrinthData.get(s);oldMother=MotherCollection.get(s);oldDayTime=s.overworld().getDayTime();var house=new HouseSavedData();house.markSpawned(origin);
            s.overworld().getDataStorage().set("the_oldest_house",house);s.overworld().getDataStorage().set("the_oldest_house_labyrinth",new LabyrinthData());s.overworld().getDataStorage().set("the_oldest_house_mother",new MotherCollection());
            for(int x=(b.getX()-32)>>4;x<=(b.getX()+32)>>4;x++)for(int z=(b.getZ()+28)>>4;z<=(b.getZ()+122)>>4;z++){var c=new net.minecraft.world.level.ChunkPos(x,z);chunks.add(c);l.getChunkSource().addRegionTicket(TicketType.PORTAL,c,3,b);}
            for(var p:FinaleArchitecture.plan(origin))if(p.pos().getZ()>=b.getZ()+30)l.setBlock(p.pos(),p.block(),2);
            var architecture=new CompoundTag();architecture.putBoolean("Requested",true);architecture.putBoolean("Ready",true);architecture.putLong("Origin",origin.asLong());architecture.putInt("CarveVersion",FinaleArchitecture.CARVE_VERSION);LabyrinthData.get(s).setState("finale_architecture_049",architecture);LabyrinthData.get(s).setBuilt(LabyrinthBuilder.VERSION,origin);
        }
        ServerPlayer player(){var p=h.makeMockServerPlayerInLevel();p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);var at=FinaleArchitecture.cell(origin).north(8);p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);p.hasChangedDimension();players.add(p);return p;}
        @Override public void close(){for(var p:players)l.getServer().getPlayerList().remove(p);List<Entity> cleanup=new ArrayList<>();for(var e:l.getAllEntities())if(e!=null&&e.blockPosition().distSqr(b)<250*250&&(e instanceof MinotaurEntity||e instanceof NovelActor||e.getTags().contains("HouseCollapseDebris")||e.getTags().contains("HouseFinaleWords")))cleanup.add(e);cleanup.forEach(Entity::discard);for(var c:chunks)l.getChunkSource().removeRegionTicket(TicketType.PORTAL,c,3,b);
            var s=l.getServer();s.overworld().getDataStorage().set("the_oldest_house",oldHouse);s.overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);s.overworld().getDataStorage().set("the_oldest_house_mother",oldMother);s.overworld().setDayTime(oldDayTime);FinaleController.clearAll();}
    }
    private static Fixture scene,finite;
    @AfterBatch(batch="collapse_walk") public static void clean(ServerLevel l){if(scene!=null){scene.close();scene=null;}}
    @AfterBatch(batch="collapse_finite") public static void cleanFinite(ServerLevel l){if(finite!=null){finite.close();finite=null;}}
    @GameTest(template="empty",batch="collapse_walk",timeoutTicks=2400) public static void woundedCreatureSurvivesRealBreachFallObstaclesAndDoorStruggle(GameTestHelper h){
        scene=new Fixture(h,34100);var f=scene;var p=f.player();var peer=f.player();peer.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);
        ItemStack sword=new ItemStack(Items.IRON_SWORD);p.setItemInHand(InteractionHand.MAIN_HAND,sword);WeaponHistory.record(p,sword,100);h.assertTrue(FinaleController.start(p),"the real cell commits the encounter");
        int[] stage={0},point={0},pullClock={0},clock={0};UUID[] prisoner={null};double[][] upper={{-14,51},{-14,65},{-20,65},{-20,76}};var route=FinaleArchitecture.escapeRoute(f.origin);
        h.onEachTick(()->{p.baseTick();FinaleController.tickPlayer(p,f.origin);var own=FinaleProgress.player(p.server,p.getUUID());if(++clock[0]%200==0)TheOldestHouse.LOGGER.info("Collapse native walk: stage={} point={} at={} phase={} collapse={} escape={}",stage[0],point[0],p.position(),FinaleProgress.phase(own),own.getInt("CollapseTicks"),own.getInt("EscapeTicks"));
            if(stage[0]==0){if(!own.hasUUID("Creature")||!(f.l.getEntity(own.getUUID("Creature")) instanceof MinotaurEntity m))return;prisoner[0]=m.getUUID();m.stagger();h.assertTrue(m.hurt(p.damageSources().playerAttack(p),8),"one authentic hit wounds the actually spawned Minotaur");stage[0]=1;return;}
            h.assertTrue(p.isAlive(),"the authored route remains survivable; stage="+stage[0]+" point="+point[0]+" at="+p.position());
            h.assertTrue(f.l.getEntity(prisoner[0]) instanceof MinotaurEntity m&&m.isAlive()&&m.motion()==MinotaurEntity.WOUNDED,"the same wounded prisoner persists after its retreat timer");
            if(stage[0]==1){if(own.getInt("CollapseTicks")<125)return;h.assertTrue(f.l.getBlockState(FinaleCollapse.breach(f.origin)).isAir(),"the visible broken wall is a real passage");h.assertTrue(f.l.getBlockState(f.b.offset(12,91,41)).isAir(),"the arena loses actual floor blocks");stage[0]=2;}
            if(stage[0]==2){double[] target=upper[point[0]];Vec3 to=new Vec3(f.b.getX()+target[0]+.5,p.getY(),f.b.getZ()+target[1]+.5);if(p.position().distanceToSqr(to)<.25){if(++point[0]==upper.length){point[0]=0;stage[0]=3;return;}}else walk(p,to,false);return;}
            if(stage[0]==3){move(p,Vec3.ZERO,false);if(own.getBoolean("Descended")){h.assertTrue(p.getHealth()>0&&p.getY()<8,"native movement falls through the continuous shaft into its water catch");stage[0]=4;point[0]=1;}return;}
            if(stage[0]==4){if(point[0]>=route.size()-1){p.setShiftKeyDown(false);p.setForcedPose(null);p.setPose(Pose.STANDING);
                    FinaleController.finish(p,false);h.assertTrue(FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.ESCAPE&&!HouseSavedData.get(p.server).isCollapsed()&&p.serverLevel()==f.l&&peer.serverLevel()==f.l,"an absent exterior landing cannot partially commit or strand either resident");
                    var doorstep=f.origin.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y()-1,HouseLayout.FRONT_DOOR.z()-2);var outside=p.server.overworld();outside.getChunkAt(doorstep);
                    for(var ground:BlockPos.betweenClosed(doorstep.offset(-3,0,-3),doorstep.offset(3,0,0)))outside.setBlock(ground,Blocks.STONE.defaultBlockState(),3);
                    h.assertTrue(HouseProxyEntityEvacuation.frontDoorExit(outside,f.origin)!=null,"restored native terrain supplies a real exterior landing");stage[0]=5;return;}var target=Vec3.atBottomCenterOf(route.get(point[0]));
                if(p.position().multiply(1,0,1).distanceToSqr(target.multiply(1,0,1))<.35){point[0]++;return;}
                boolean low=point[0]>=68&&point[0]<=77;p.setShiftKeyDown(low);p.setForcedPose(low?Pose.CROUCHING:null);p.setPose(low?Pose.CROUCHING:Pose.STANDING);
                boolean jump=point[0]>=26&&point[0]<=31||point[0]>=106&&point[0]<=111;
                walk(p,target,jump);return;}
            if(stage[0]==5){p.setDeltaMovement(Vec3.ZERO);if(++pullClock[0]%22!=0)return;var exit=FinaleArchitecture.exit(f.origin);var e=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,exit,new BlockHitResult(exit.getCenter(),Direction.WEST,exit,false));NeoForge.EVENT_BUS.post(e);
                if(FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.ESCAPED){h.assertTrue(HouseSavedData.get(p.server).isCollapsed()&&p.getInventory().countItem(Items.IRON_SWORD)==1&&FinaleProgress.player(p.server,p.getUUID()).getInt("DoorPulls")==4,"the fourth actual pull reaches the empty lot with the original weapon");h.assertTrue(p.serverLevel()==p.server.overworld()&&peer.serverLevel()==p.server.overworld()&&!FinaleProgress.terminal(FinaleProgress.phase(p.server,peer.getUUID())),"every resident evacuates while an observer inherits no personal ending");h.succeed();}}
        });
    }
    // Server players receive movement from clients; drive the real collision mover instead of the client-only travel path.
    private static void walk(ServerPlayer p,Vec3 target,boolean jump){var d=target.subtract(p.position()).multiply(1,0,1);p.setYRot((float)(Math.atan2(d.z,d.x)*180/Math.PI)-90);move(p,d.lengthSqr()<.0256?d:d.normalize().scale(.16),jump);}
    private static void move(ServerPlayer p,Vec3 horizontal,boolean jump){double vertical=p.getDeltaMovement().y;
        if(p.isInWater())vertical=p.horizontalCollision?.3:Math.min(.12,Math.max(0,vertical)+.03);else if(p.onGround())vertical=jump?.42:0;else vertical=(vertical-.08)*.98;
        var velocity=new Vec3(horizontal.x,vertical,horizontal.z);p.setDeltaMovement(velocity);p.move(MoverType.SELF,velocity);if(p.verticalCollision)p.setDeltaMovement(horizontal.x,0,horizontal.z);
    }
    @GameTest(template="empty",batch="collapse_finite",timeoutTicks=80) public static void collapseUpgradeKeepsCacheIdentityAndReloadedWoundCannotDie(GameTestHelper h){
        finite=new Fixture(h,34400);var f=finite;FinaleCollapse.ensure(f.l,f.origin);var at=FinaleCollapse.cache(f.origin);var cache=(BarrelBlockEntity)f.l.getBlockEntity(at);cache.clearContent();
        var data=LabyrinthData.get(f.l.getServer());var saved=data.save(new CompoundTag(),f.l.registryAccess());f.l.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.FACTORY.deserializer().apply(saved,f.l.registryAccess()));FinaleCollapse.ensure(f.l,f.origin);
        h.assertTrue(f.l.getBlockEntity(at)==cache&&cache.isEmpty(),"in-place dressing never rebuilds or replenishes the depleted supply container");
        var creature=FinaleRegistry.MINOTAUR.get().create(f.l);creature.owner(UUID.randomUUID());creature.wounded();CompoundTag tag=new CompoundTag();creature.saveWithoutId(tag);tag.putInt("FinaleRemaining",1);var restored=FinaleRegistry.MINOTAUR.get().create(f.l);restored.load(tag);restored.moveTo(Vec3.atBottomCenterOf(FinaleArchitecture.cell(f.origin).south(4)));f.l.addFreshEntity(restored);
        h.runAfterDelay(30,()->{h.assertTrue(restored.isAlive()&&restored.motion()==MinotaurEntity.WOUNDED&&!restored.hurt(restored.damageSources().genericKill(),Float.MAX_VALUE),"expired retreat and lethal damage do not turn a wound into a death");creature.discard();h.succeed();});}
    private static Fixture absent;private static final List<ServerPlayer> ABSENT=new ArrayList<>();
    @AfterBatch(batch="collapse_absent") public static void cleanAbsent(ServerLevel l){
        for(var p:ABSENT)NativeTestPlayers.remove(p);ABSENT.clear();HouseTransitionEvents.clearAll();if(absent!=null){absent.close();absent=null;}
    }
    /**
     * 0.4.826: one reader's escape takes the House away from everybody. A reader who was logged out in a hall or in a story when it went,
     * and one whose last bed was in it, stand on the lot like the rest: not in what is left of it, where no door opens any more.
     */
    @GameTest(template="empty",batch="collapse_absent",timeoutTicks=200) public static void nobodyIsLeftInTheHouseOnceItHasComeDown(GameTestHelper h){
        absent=new Fixture(h,34700);var f=absent;var a=f.player();var server=a.server;var outside=server.overworld();var story=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var doorstep=f.origin.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y()-1,HouseLayout.FRONT_DOOR.z()-2);outside.getChunkAt(doorstep);
        for(var ground:BlockPos.betweenClosed(doorstep.offset(-3,0,-3),doorstep.offset(3,0,0)))outside.setBlock(ground,Blocks.STONE.defaultBlockState(),3);
        h.assertTrue(HouseProxyEntityEvacuation.frontDoorExit(outside,f.origin)!=null,"there is ground to stand on before the front door");
        var bed=f.origin.offset(15,1,10);f.l.getChunkAt(bed);for(var floor:BlockPos.betweenClosed(bed.offset(-1,-1,-2),bed.offset(1,-1,2)))f.l.setBlock(floor,Blocks.STONE.defaultBlockState(),3);
        f.l.setBlock(bed,Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.NORTH).setValue(BedBlock.PART,net.minecraft.world.level.block.state.properties.BedPart.HEAD),2|16);
        f.l.setBlock(bed.south(),Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.NORTH).setValue(BedBlock.PART,net.minecraft.world.level.block.state.properties.BedPart.FOOT),2|16);
        var hall=NativeTestPlayers.survival(h,"absent_hall");ABSENT.add(hall);var far=NativeTestPlayers.survival(h,"absent_story");ABSENT.add(far);var slept=NativeTestPlayers.survival(h,"absent_bed");ABSENT.add(slept);
        hall.setNoGravity(true);hall.teleportTo(f.l,bed.getX()+1.5,bed.getY(),bed.getZ()+.5,0,0);far.setNoGravity(true);far.teleportTo(story,f.origin.getX()+.5,f.origin.getY(),f.origin.getZ()+.5,0,0);
        slept.teleportTo(outside,doorstep.getX()+.5,doorstep.getY()+1,doorstep.getZ()+.5,0,0);slept.setRespawnPosition(HouseDimensions.INTERIOR,bed,0,false,false);
        for(var gone:List.of(hall,far)){ABSENT.remove(gone);NativeTestPlayers.remove(gone);}
        FinaleController.finish(a,true);
        h.assertTrue(HouseSavedData.get(server).isCollapsed()&&a.serverLevel()==outside,"one reader's escape brings the House down");
        var back=new ArrayList<ServerPlayer>();
        for(var gone:List.of(hall,far)){var again=NativeTestPlayers.survival(h,gone.getGameProfile().getName(),gone.getUUID());ABSENT.add(again);back.add(again);
            h.assertTrue(HouseDimensions.isHouseDimension(again.serverLevel().dimension()),"they come back where they logged out: "+again.serverLevel().dimension().location());}
        slept.setHealth(0);slept.die(slept.damageSources().genericKill());ABSENT.remove(slept);
        var woken=server.getPlayerList().respawn(slept,false,Entity.RemovalReason.KILLED);woken.connection.player=woken;ABSENT.add(woken);back.add(woken);
        for(int i=1;i<=40;i++)h.runAfterDelay(i,()->{for(var p:back)HouseTransitionEvents.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));});
        h.runAfterDelay(45,()->{
            var left=new ArrayList<String>();for(var p:back)if(p.serverLevel()!=outside)left.add(p.getGameProfile().getName()+" in "+p.serverLevel().dimension().location());
            h.assertTrue(left.isEmpty(),"nobody is left in a House that is gone: "+left);
            for(var p:back)h.assertTrue(p.distanceToSqr(Vec3.atCenterOf(doorstep))<64&&p.isAlive(),"each of them stands on the lot: "+p.getGameProfile().getName()+" at "+p.position());
            h.assertTrue(!HouseDimensions.isHouseDimension(woken.getRespawnDimension())||woken.getRespawnPosition()==null,"and no bed in it calls anybody back: "+woken.getRespawnPosition());
            h.succeed();
        });
    }
    private static Fixture lawn;private static NativeTestChunks lawnGround;
    @AfterBatch(batch="collapse_lawn") public static void cleanLawn(ServerLevel l){if(lawnGround!=null){lawnGround.close();lawnGround=null;}if(lawn!=null){lawn.close();lawn=null;}}
    /**
     * 0.4.847: when the House has come down its lot is cleared to the grass. A box somebody keeps something in out there is theirs: it had been cleared with the rest, a shulker box with everything
     * in it. It stands on the grass afterward, wherever on the lot it had been, and what was put in a box on the House's own side of the yard is in the one on the lawn, for nobody can go back for it.
     */
    @GameTest(template="empty",batch="collapse_lawn",timeoutTicks=2400) public static void whatSomebodyKeepsOnTheLawnOutlastsTheHouse(GameTestHelper h){
        lawn=new Fixture(h,35500);var f=lawn;var a=f.player();var server=a.server;var out=server.overworld();lawnGround=new NativeTestChunks();
        var yard=new AABB(f.origin.getX()-4,f.origin.getY()-6,f.origin.getZ()-22,f.origin.getX()+30,f.origin.getY()+23,f.origin.getZ()+30);lawnGround.hold(out,yard);lawnGround.hold(f.l,yard);
        var full=f.origin.offset(2,0,-6);var chest=f.origin.offset(5,-2,-6);var inside=f.origin.offset(8,0,-6);var both=f.origin.offset(11,1,-6);var bare=f.origin.offset(14,1,-6);var beyond=f.origin.offset(6,0,-20);var last=f.origin.offset(HouseLayout.MAX_X,HouseLayout.MAX_Y,HouseLayout.MAX_Z);
        for(var at:List.of(full,chest,inside,both,bare,beyond))h.assertTrue(!HouseDimensionMirror.isWithinWalls(f.origin,at)&&HouseDimensionMirror.isSharedPosition(f.origin,at),"a place in the yard: "+at.subtract(f.origin));
        for(var level:new ServerLevel[]{out,f.l}){level.setBlock(full,Blocks.SHULKER_BOX.defaultBlockState(),2);level.setBlock(chest,Blocks.CHEST.defaultBlockState(),2);level.setBlock(inside,Blocks.SHULKER_BOX.defaultBlockState(),2);level.setBlock(both,Blocks.BARREL.defaultBlockState(),2);level.setBlock(bare,Blocks.BARREL.defaultBlockState(),2);level.setBlock(beyond,Blocks.CHEST.defaultBlockState(),2);}
        // Two chests of two halves each: one with something in its left half only, one with something in both.
        var halves=List.of(f.origin.offset(18,1,-6),f.origin.offset(19,1,-6),f.origin.offset(22,1,-6),f.origin.offset(23,1,-6));
        for(var level:new ServerLevel[]{out,f.l})for(int i=0;i<4;i++)level.setBlock(halves.get(i),Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING,net.minecraft.core.Direction.SOUTH).setValue(net.minecraft.world.level.block.ChestBlock.TYPE,i%2==0?net.minecraft.world.level.block.state.properties.ChestType.RIGHT:net.minecraft.world.level.block.state.properties.ChestType.LEFT),2);
        for(int i=1;i<4;i++)((Container)out.getBlockEntity(halves.get(i))).setItem(0,new ItemStack(Items.APPLE,i));
        out.setBlock(last,Blocks.STONE.defaultBlockState(),2);
        ((Container)out.getBlockEntity(full)).setItem(4,new ItemStack(Items.DIAMOND,3));((Container)out.getBlockEntity(chest)).setItem(0,new ItemStack(Items.EMERALD,5));((Container)f.l.getBlockEntity(inside)).setItem(0,new ItemStack(Items.GOLD_INGOT,7));
        ((Container)out.getBlockEntity(both)).setItem(0,new ItemStack(Items.IRON_INGOT,8));((Container)f.l.getBlockEntity(both)).setItem(0,new ItemStack(Items.COPPER_INGOT,9));((Container)f.l.getBlockEntity(beyond)).setItem(26,new ItemStack(Items.LAPIS_LAZULI,11));
        var doorstep=f.origin.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y()-1,HouseLayout.FRONT_DOOR.z()-2);
        for(var ground:BlockPos.betweenClosed(doorstep.offset(-3,0,-3),doorstep.offset(3,0,0)))out.setBlock(ground,Blocks.STONE.defaultBlockState(),3);
        FinaleController.finish(a,true);h.assertTrue(HouseSavedData.get(server).isCollapsed(),"one reader's escape brings the House down");
        h.startSequence().thenWaitUntil(()->h.assertTrue(out.getBlockState(last).isAir(),"the lot is cleared to its last block")).thenIdle(5).thenExecute(()->{
            var wrong=new ArrayList<String>();
            java.util.function.BiFunction<BlockPos,Item,Integer> over=(at,item)->{int n=0;for(int y=1;y<=4;y++)if(out.getBlockEntity(new BlockPos(at.getX(),f.origin.getY()+y,at.getZ())) instanceof Container c)n+=c.countItem(item);return n;};
            for(var one:List.of(new Object[]{"the shulker box on the lawn",full,Items.DIAMOND,3},new Object[]{"the chest in a hollow of the lawn",chest,Items.EMERALD,5},new Object[]{"the box in the House's own yard",inside,Items.GOLD_INGOT,7},
                    new Object[]{"a barrel in use on both sides, outside",both,Items.IRON_INGOT,8},new Object[]{"the same, inside",both,Items.COPPER_INGOT,9})){
                int n=over.apply((BlockPos)one[1],(Item)one[2]);if(n!=(int)one[3])wrong.add(one[0]+" has "+n+" of "+one[3]);}
            for(int i=0;i<4;i++){var at=new BlockPos(halves.get(i).getX(),f.origin.getY()+1,halves.get(i).getZ());var stands=out.getBlockState(at);
                if(i==0){if(!stands.isAir())wrong.add("the empty half of a chest is left standing: "+stands);continue;}
                var type=stands.is(Blocks.CHEST)?stands.getValue(net.minecraft.world.level.block.ChestBlock.TYPE).getSerializedName():"none";int n=over.apply(halves.get(i),Items.APPLE);
                if(n!=i||!type.equals(i==1?"single":i==2?"right":"left"))wrong.add((i==1?"the half that is left of a chest":"one half of a whole chest")+" has "+n+" of "+i+" and is "+type);}
            if(!(out.getBlockEntity(beyond) instanceof Container c)||c.countItem(Items.LAPIS_LAZULI)!=11)wrong.add("the chest past the lot is as empty as it looked from out here: "+out.getBlockState(beyond));
            for(int y=0;y<=4;y++)if(out.getBlockState(new BlockPos(bare.getX(),f.origin.getY()+y,bare.getZ())).is(Blocks.BARREL))wrong.add("an empty barrel is left standing");
            for(var at:List.of(full,chest,inside,both))if(!out.getBlockState(new BlockPos(at.getX(),f.origin.getY(),at.getZ())).is(Blocks.GRASS_BLOCK))wrong.add("no grass under "+at.subtract(f.origin));
            for(var at:List.of(inside,both,beyond))if(f.l.getBlockEntity(at) instanceof Container c&&!c.isEmpty())wrong.add("a second one of what was brought out, at "+at.subtract(f.origin));
            h.assertTrue(wrong.isEmpty(),"what somebody keeps in the yard outlasts the House: "+wrong);
        }).thenSucceed();
    }
    @GameTest(template="empty") public static void spectatorAndUnwalkedRouteCannotForceTheFinalLatch(GameTestHelper h){
        var p=h.makeMockServerPlayerInLevel();var own=new CompoundTag();own.putBoolean("Descended",true);own.putBoolean("Passed0",true);own.putBoolean("Passed1",true);
        h.assertTrue(!FinaleCollapse.pull(p,BlockPos.ZERO,own)&&own.getInt("DoorPulls")==0,"two checkpoints do not replace crossing the last damaged passage");p.server.getPlayerList().remove(p);h.succeed();}
}
