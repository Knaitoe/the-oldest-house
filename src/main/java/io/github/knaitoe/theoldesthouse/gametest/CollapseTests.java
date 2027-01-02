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
    private static Fixture shutIn,bottom,ground;private static NativeTestChunks groundHeld;private static final List<ServerPlayer> SHUT=new ArrayList<>();
    private static void shutDone(Fixture f){for(var p:SHUT)NativeTestPlayers.remove(p);SHUT.clear();HouseTransitionEvents.clearAll();if(f!=null)f.close();}
    @AfterBatch(batch="collapse_shut") public static void cleanShut(ServerLevel l){shutDone(shutIn);shutIn=null;}
    @AfterBatch(batch="collapse_bottom") public static void cleanBottom(ServerLevel l){shutDone(bottom);bottom=null;}
    private static Fixture framed;
    @AfterBatch(batch="collapse_frame") public static void cleanFrame(ServerLevel l){if(framed!=null){framed.close();framed=null;}}
    /**
     * 0.4.853: the escape's last door stood free between two pieces of wall, and one could walk around it. It stands in a wall now. Where the way down there had been laid before, that wall goes up while
     * somebody escapes, and not into whoever stands in its place.
     */
    @GameTest(template="empty",batch="collapse_frame",timeoutTicks=2400) public static void theLastDoorStandsInAWall(GameTestHelper h){
        framed=new Fixture(h,37800);var f=framed;var p=f.player();var data=LabyrinthData.get(f.l.getServer());var exit=FinaleArchitecture.exit(f.origin);var wrong=new ArrayList<String>();
        java.util.function.Consumer<String> around=when->{
            for(int side:new int[]{-1,1}){p.teleportTo(f.l,exit.getX()-1.5,exit.getY(),exit.getZ()+.5+side,-90,0);p.setDeltaMovement(Vec3.ZERO);for(int i=0;i<45;i++)walk(p,new Vec3(exit.getX()+3.5,exit.getY(),exit.getZ()+.5+side),false);
                if(p.getX()>exit.getX()+.1)wrong.add(when+", one walks around the last door, to "+spot(f.b,p));}
            for(int z=-1;z<=1;z++)for(int y=0;y<=4;y++){var at=exit.offset(0,y,z);if((z!=0||y>1)&&!f.l.getBlockState(at).isCollisionShapeFullBlock(f.l,at))wrong.add(when+", there is a hole in the last door's wall, "+y+" up and "+z+" beside it");}
        };
        FinaleCollapse.ensure(f.l,f.origin);around.accept("in a new House");
        // An older world: the door between its two pieces of wall, and somebody who escapes and stands beside it.
        for(int z=-1;z<=1;z++)for(int y=0;y<=5;y++)if(z!=0||y>1)f.l.setBlock(exit.offset(0,y,z),Blocks.AIR.defaultBlockState(),2);
        f.l.setBlock(exit.above(2),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,8),2);var laid=data.state("collapse_geometry_0423");laid.remove("Frame");data.setState("collapse_geometry_0423",laid);
        var own=new CompoundTag();own.putInt("DescentVersion",423);own.putBoolean("Descended",true);int[] n={0};
        h.onEachTick(()->{
            if(++n[0]<=5)p.teleportTo(f.l,exit.getX()+.5,exit.getY(),exit.getZ()-.5,-90,0);else if(n[0]==6)p.teleportTo(f.l,exit.getX()-2.5,exit.getY(),exit.getZ()+.5,-90,0);
            p.setDeltaMovement(Vec3.ZERO);FinaleCollapse.tickEscape(p,f.origin,own);
            if(n[0]==5&&!f.l.noCollision(p))wrong.add("the wall goes up around whoever stands in its place");
            if(n[0]<30)return;
            if(n[0]==30){int light=f.l.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,exit.west());if(light<7)wrong.add("the last door is in the dark: "+light);around.accept("in an older world");}
            h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong));h.succeed();
        });
    }
    private static Fixture sealed;
    @AfterBatch(batch="collapse_sealed") public static void cleanSealed(ServerLevel l){if(sealed!=null){sealed.close();sealed=null;}}
    /** Where water would run out of the way down and the dark below it, or into them: the first cells outside of both, each with the place it is at. */
    private static Map<String,String> openings(Fixture f){
        var open=new TreeMap<String,String>();var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();var start=f.b.offset(-20,30,76);next.add(start);seen.add(start);
        while(!next.isEmpty()){var at=next.poll();
            for(var d:Direction.values()){var to=at.relative(d);if(seen.contains(to)||f.l.getBlockState(to).isCollisionShapeFullBlock(f.l,to))continue;
                int x=to.getX()-f.b.getX(),y=to.getY(),z=to.getZ()-f.b.getZ();
                boolean dark=Math.abs(x)<=30&&y>=-26&&y<=22&&z>=71&&z<=120,fall=x>=-22&&x<=-18&&y>22&&y<FinaleArchitecture.ARENA&&z>=74&&z<=78,passage=x>=-23&&x<=-18&&y>=FinaleArchitecture.ARENA&&y<=FinaleArchitecture.ARENA+4&&z>=63&&z<=79;
                if(!dark&&!fall&&!passage){open.putIfAbsent(y>=FinaleArchitecture.ARENA-1?"the passage behind the broken wall":y>22?"the fall":"the dark",x+" "+y+" "+z);continue;}
                seen.add(to);next.add(to);}}
        return open;
    }
    private static int wet(Fixture f){int wet=0;
        for(int x=-30;x<=30;x++)for(int z=71;z<=120;z++)for(int y=-26;y<=22;y++){boolean pool=y==3&&x>=-22&&x<=-18&&z>=74&&z<=78;if(!pool&&!f.l.getFluidState(f.b.offset(x,y,z)).isEmpty())wet++;}
        for(int x=-22;x<=-18;x++)for(int z=74;z<=78;z++)for(int y=23;y<FinaleArchitecture.ARENA;y++)if(!f.l.getFluidState(f.b.offset(x,y,z)).isEmpty())wet++;
        return wet;}
    /**
     * 0.4.853: the House's places are carved out of real ground, and the last way out stood open to it. The dark had walls and a floor and nothing over it, the fall went down through bare rock, and
     * the passage behind the broken wall had hardly any sides: caves, a lake or the country itself lay open beside whoever ran, and water came down on the walkways. It is shut on all sides now, and what
     * had run in is gone; where the way had been laid before, this is done as somebody escapes.
     */
    @GameTest(template="empty",batch="collapse_sealed",timeoutTicks=2400) public static void nothingOfTheGroundComesIntoTheLastWayOut(GameTestHelper h){
        sealed=new Fixture(h,38200);var f=sealed;var p=f.player();var data=LabyrinthData.get(f.l.getServer());var wrong=new ArrayList<String>();
        java.util.function.Consumer<String> lintel=when->{for(int x:new int[]{10,14}){var at=f.b.offset(x,5,96);if(!f.l.getBlockState(at).isCollisionShapeFullBlock(f.l,at)||!f.l.getBlockState(at.below()).isCollisionShapeFullBlock(f.l,at.below()))wrong.add(when+" the lintel that has dropped rests on nothing at "+x);}};
        FinaleCollapse.ensure(f.l,f.origin);openings(f).forEach((where,at)->wrong.add("in a new House "+where+" is open at "+at));lintel.accept("in a new House");
        for(int y=4;y<=6;y++)for(int x:new int[]{10,14})f.l.setBlock(f.b.offset(x,y,96),Blocks.AIR.defaultBlockState(),18);
        // An older world: the lid, the fall's sides and the passage's as they were, a lake over the walkways and a spring beside the fall.
        for(int x=-31;x<=31;x++)for(int z=70;z<=121;z++)f.l.setBlock(f.b.offset(x,23,z),Blocks.AIR.defaultBlockState(),18);
        for(int y=23;y<FinaleArchitecture.ARENA;y++)for(int x=-23;x<=-17;x++)for(int z=73;z<=79;z++)if(x==-23||x==-17||z==73||z==79)f.l.setBlock(f.b.offset(x,y,z),Blocks.STONE.defaultBlockState(),18);
        for(int y=FinaleArchitecture.ARENA+1;y<=FinaleArchitecture.ARENA+4;y++)for(int z=62;z<=80;z++)f.l.setBlock(f.b.offset(-24,y,z),Blocks.AIR.defaultBlockState(),18);
        var laid=data.state("collapse_geometry_0423");laid.remove("Shut");data.setState("collapse_geometry_0423",laid);
        for(int x=-6;x<=-2;x++)f.l.setBlock(f.b.offset(x,23,86),Blocks.WATER.defaultBlockState(),3);f.l.setBlock(f.b.offset(-23,60,76),Blocks.WATER.defaultBlockState(),3);
        var own=new CompoundTag();own.putInt("DescentVersion",423);own.putBoolean("Descended",true);var start=Vec3.atBottomCenterOf(FinaleArchitecture.bottomStart(f.origin));int[] before={0};
        h.startSequence().thenIdle(200).thenExecute(()->{before[0]=wet(f);h.assertTrue(before[0]>40,"water comes down where it is open: "+before[0]);p.teleportTo(f.l,start.x,start.y,start.z,0,0);})
        .thenExecuteFor(40,()->{p.setDeltaMovement(Vec3.ZERO);FinaleCollapse.tickEscape(p,f.origin,own);}).thenExecute(()->{
            openings(f).forEach((where,at)->wrong.add("in an older world "+where+" is open at "+at));lintel.accept("in an older world");int wet=wet(f);if(wet>0)wrong.add("in an older world water still stands or falls in "+wet+" places of "+before[0]);
            for(int x=-22;x<=-18;x++)for(int z=74;z<=78;z++)if(!f.l.getFluidState(f.b.offset(x,3,z)).isSource())wrong.add("the pool that catches whoever falls is gone at "+x+" "+z);
            h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong));
        }).thenSucceed();
    }
    private static CompoundTag unasked;
    @AfterBatch(batch="collapse_unasked") public static void cleanUnasked(ServerLevel l){if(unasked!=null){LabyrinthData.get(l.getServer()).setState("collapse_geometry_0423",unasked);unasked=null;}}
    /** 0.4.853: all of that needs the whole of its ground, and somebody with a short view has only a part of it around them: what is missing is asked for. */
    @GameTest(template="empty",batch="collapse_unasked",timeoutTicks=2400) public static void theLastWayOutIsShutWhateverSomebodysViewReaches(GameTestHelper h){
        var l=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);var data=LabyrinthData.get(l.getServer());unasked=data.state("collapse_geometry_0423");
        var origin=new BlockPos(38800,80,38800);var b=FinaleArchitecture.base(origin);h.assertTrue(!Chunks.column(l,b.offset(0,0,100)),"nobody has asked for that ground yet");
        var laid=new CompoundTag();laid.putLong("Origin",origin.asLong());laid.putBoolean("Frame",true);data.setState("collapse_geometry_0423",laid);
        h.startSequence().thenExecuteFor(300,()->FinaleCollapse.ensure(l,origin)).thenExecute(()->h.assertTrue(data.state("collapse_geometry_0423").getBoolean("Shut")&&l.getBlockState(b.offset(0,23,100)).is(Blocks.DEEPSLATE_TILES),"the dark below the House has its ceiling where nobody's view had reached")).thenSucceed();
    }
    @AfterBatch(batch="collapse_ground") public static void cleanGround(ServerLevel l){if(groundHeld!=null){groundHeld.close();groundHeld=null;}shutDone(ground);ground=null;}
    /** A reader who has come down the whole stair and stands there. */
    private static ServerPlayer descended(GameTestHelper h,Fixture f,String name,Vec3 at){
        var p=NativeTestPlayers.survival(h,name);SHUT.add(p);p.teleportTo(f.l,at.x,at.y,at.z,0,0);p.hasChangedDimension();
        var own=FinaleProgress.player(p.server,p.getUUID());own.putString("Phase","STAIRCASE");own.putInt("StairFires",5);own.putBoolean("Discovered",true);own.putBoolean("Warned",true);FinaleProgress.save(p.server,p.getUUID(),own);return p;}
    private static void quit(ServerPlayer p){SHUT.remove(p);NativeTestPlayers.remove(p);}
    private static ServerPlayer again(GameTestHelper h,ServerPlayer gone){var p=NativeTestPlayers.survival(h,gone.getGameProfile().getName(),gone.getUUID());SHUT.add(p);return p;}
    private static String spot(BlockPos b,ServerPlayer p){return String.format(java.util.Locale.ROOT,"%.2f %.2f %.2f",p.getX()-b.getX(),p.getY()-b.getY(),p.getZ()-b.getZ())+" in "+p.serverLevel().dimension().location().getPath();}
    private static int gate(Fixture f){int shut=0;for(int x=-FinaleArchitecture.GATE_HALF;x<=FinaleArchitecture.GATE_HALF;x++)for(int y=0;y<FinaleArchitecture.GATE_HIGH;y++)if(!f.l.getBlockState(f.b.offset(x,FinaleArchitecture.ARENA+y,29)).isAir())shut++;return shut;}
    /**
     * 0.4.853: the gate shuts everybody in with the one who opens the cell. Should that one leave the game, a friend was shut in for as long as they stayed away, and quitting and coming back changed
     * nothing. Now the gate gives to whoever leans on it from inside then, whether they stayed in the game or quit in there themselves. It stays whole, and while the one who opened the cell is in the
     * game it gives to nobody: not to them, and not to the friend.
     */
    @GameTest(template="empty",batch="collapse_shut",timeoutTicks=3000) public static void whoeverIsShutInWithAFightThatRestsLeavesByTheGate(GameTestHelper h){
        shutIn=new Fixture(h,36200);var f=shutIn;var server=f.l.getServer();int whole=(2*FinaleArchitecture.GATE_HALF+1)*FinaleArchitecture.GATE_HIGH;
        for(var q:FinaleArchitecture.plan(f.origin)){int z=q.pos().getZ()-f.b.getZ();if(z>=24&&z<30&&q.pos().getY()>=FinaleArchitecture.ARENA-1&&q.pos().getY()<=FinaleArchitecture.ARENA+16)f.l.setBlock(q.pos(),q.block(),2);}
        var one=new ServerPlayer[]{descended(h,f,"shut_fighter",Vec3.atBottomCenterOf(FinaleArchitecture.cell(f.origin).north(8)))};var stays=descended(h,f,"shut_stays",Vec3.atBottomCenterOf(f.b.offset(1,FinaleArchitecture.ARENA,36)));
        var quits=new ServerPlayer[]{descended(h,f,"shut_quits",Vec3.atBottomCenterOf(f.b.offset(-1,FinaleArchitecture.ARENA,36)))};var wrong=new ArrayList<String>();
        quit(quits[0]);
        h.assertTrue(gate(f)==0&&FinaleController.start(one[0])&&gate(f)==whole,"the cell is opened, and the gate shuts behind them: "+gate(f));
        java.util.function.Consumer<ServerPlayer> north=p->{Leap.keys(p,180,true,false);NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));};
        // What came out of the cell is kept from charging: this is about the gate.
        Runnable spared=()->{var own=FinaleProgress.player(server,one[0].getUUID());if(own.hasUUID("Creature")&&f.l.getEntity(own.getUUID("Creature")) instanceof MinotaurEntity m&&m.motion()!=MinotaurEntity.CAGED)m.stagger();};
        java.util.function.BiConsumer<ServerPlayer,String> out=(p,who)->{
            if(p.serverLevel()!=f.l||!(p.getZ()<f.b.getZ()+29)||Math.abs(p.getY()-FinaleArchitecture.ARENA)>.1||!p.isAlive())wrong.add(who+" is not out on the stair's side: "+spot(f.b,p));
            if(FinaleProgress.phase(server,p.getUUID())!=FinaleProgress.Phase.STAIRCASE)wrong.add(who+" counts as "+FinaleProgress.phase(server,p.getUUID()));
            if(gate(f)!=whole)wrong.add("after "+who+" the gate has "+gate(f)+" of its "+whole+" blocks");};
        h.startSequence().thenExecuteFor(120,()->{spared.run();north.accept(stays);}).thenExecute(()->{
            if(stays.getZ()<f.b.getZ()+30||stays.getZ()>f.b.getZ()+30.5||gate(f)!=whole)wrong.add("with the fight going on the friend is at "+spot(f.b,stays)+", and the gate has "+gate(f)+" of its "+whole+" blocks");
            quit(one[0]);
        }).thenExecuteFor(10,()->{Leap.keys(stays,0,false,false);NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(stays));}).thenExecute(()->{
            if(stays.getZ()<f.b.getZ()+30)wrong.add("the gate gives to somebody who only stands there with their back to it");
        }).thenExecuteFor(6,()->north.accept(stays)).thenExecute(()->{out.accept(stays,"the friend who stayed in the game");quits[0]=again(h,quits[0]);})
        .thenExecuteFor(60,()->{if(quits[0].getZ()>=f.b.getZ()+29)north.accept(quits[0]);}).thenExecute(()->{
            out.accept(quits[0],"the friend who had quit in there");one[0]=again(h,one[0]);one[0].teleportTo(f.l,f.b.getX()+.5,FinaleArchitecture.ARENA,f.b.getZ()+34.5,180,0);
        }).thenExecuteFor(100,()->{spared.run();north.accept(one[0]);}).thenExecute(()->{
            if(one[0].getZ()<f.b.getZ()+30||FinaleProgress.phase(server,one[0].getUUID())!=FinaleProgress.Phase.FIGHT)wrong.add("the one who opened the cell is at "+spot(f.b,one[0])+" and counts as "+FinaleProgress.phase(server,one[0].getUUID()));
            h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong));
        }).thenSucceed();
    }
    /**
     * 0.4.853: the wall one reader's fight has broken stays broken, and others go down through it. The last door answered only the one who escapes; under anybody else's hand it swung open like any other,
     * on nothing, before whoever was still on the way, and whoever was left down there had no way out alive. Now it holds while somebody escapes, and once nobody does it lets the others out into the
     * hall they had come to the stairs from, and ends nothing. Whoever has come to lie under the walkways alive gets there too.
     */
    @GameTest(template="empty",batch="collapse_bottom",timeoutTicks=4000) public static void theLastDoorLetsOutWhoeverIsNotEscaping(GameTestHelper h){
        bottom=new Fixture(h,36600);var f=bottom;var server=f.l.getServer();var c=Vec3.atBottomCenterOf(FinaleArchitecture.cell(f.origin).north(8));var wrong=new ArrayList<String>();
        var hall=LabyrinthPlaces.base(f.origin,LabyrinthPlace.LONG_HALLWAY).offset(0,0,-4);f.l.getChunkAt(hall);for(var g:BlockPos.betweenClosed(hall.offset(-2,-1,-2),hall.offset(2,-1,2)))f.l.setBlock(g,Blocks.STONE.defaultBlockState(),2);
        var a=descended(h,f,"bottom_fighter",c);var b=descended(h,f,"bottom_friend",c.add(5,0,-6));var low=descended(h,f,"bottom_fallen",c.add(5,0,-4));var route=FinaleArchitecture.escapeRoute(f.origin);var exit=FinaleArchitecture.exit(f.origin);
        for(var p:List.of(b,low))LabyrinthData.get(server).pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,Vec3.atBottomCenterOf(hall),0,false));
        java.util.function.BiConsumer<ServerPlayer,String> home=(p,who)->{
            if(p.serverLevel()!=f.l||p.distanceToSqr(Vec3.atBottomCenterOf(hall))>4||!p.isAlive())wrong.add(who+" is not back in the hall they came from: "+spot(f.b,p));
            else if(FinaleProgress.phase(server,p.getUUID())!=FinaleProgress.Phase.UNSEEN||FinaleController.lockedOut(p)||FinaleProgress.player(server,p.getUUID()).getInt("DoorPulls")!=0)wrong.add("it has ended something for "+who+": "+FinaleProgress.player(server,p.getUUID()));};
        h.assertTrue(FinaleController.start(a),"the cell is opened");
        int[] stage={0},point={0},n={0};
        h.onEachTick(()->{
            if(stage[0]==0){FinaleController.tickPlayer(a,f.origin);var own=FinaleProgress.player(server,a.getUUID());if(own.hasUUID("Creature")&&f.l.getEntity(own.getUUID("Creature")) instanceof MinotaurEntity m){FinaleController.wound(a,m);stage[0]=1;}return;}
            if(stage[0]==1){FinaleController.tickPlayer(a,f.origin);if(FinaleProgress.phase(server,a.getUUID())!=FinaleProgress.Phase.ESCAPE)return;
                // Down there both of them; the friend is at the last door first.
                var start=Vec3.atBottomCenterOf(FinaleArchitecture.bottomStart(f.origin));a.teleportTo(f.l,start.x,start.y,start.z,0,0);b.teleportTo(f.l,exit.getX()-.7,exit.getY(),exit.getZ()+.5,-90,0);Hand.on(h,b,exit,"the last door");
                if(f.l.getBlockState(exit).getValue(net.minecraft.world.level.block.DoorBlock.OPEN))wrong.add("a friend's hand opens the last door, with somebody still on the way to it");
                if(b.distanceToSqr(Vec3.atBottomCenterOf(exit))>4)wrong.add("the last door takes a friend away from whoever is still escaping, to "+spot(f.b,b));
                // The one who escapes falls on the way.
                b.teleportTo(f.l,start.x,start.y,start.z+4,0,0);a.hurt(a.damageSources().genericKill(),Float.MAX_VALUE);a.setHealth(0);
                h.assertTrue(FinaleProgress.phase(server,a.getUUID())==FinaleProgress.Phase.LOCKED_OUT&&!HouseSavedData.get(server).isCollapsed(),"one has fallen, and the House stands");stage[0]=2;return;}
            if(stage[0]<4)NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(b));
            if(stage[0]==2){if(point[0]>=route.size()-2){stage[0]=3;n[0]=0;b.setShiftKeyDown(false);b.setForcedPose(null);b.setPose(Pose.STANDING);return;}
                var target=Vec3.atBottomCenterOf(route.get(point[0]));if(b.position().multiply(1,0,1).distanceToSqr(target.multiply(1,0,1))<.35){point[0]++;return;}
                boolean crouched=point[0]>=68&&point[0]<=77;b.setShiftKeyDown(crouched);b.setForcedPose(crouched?Pose.CROUCHING:null);b.setPose(crouched?Pose.CROUCHING:Pose.STANDING);
                walk(b,target,point[0]>=26&&point[0]<=31||point[0]>=106&&point[0]<=111||b.isInWater()||b.horizontalCollision&&point[0]<8);return;}
            if(stage[0]==3){b.setDeltaMovement(Vec3.ZERO);if(++n[0]==5)Hand.on(h,b,exit,"the last door");if(n[0]<30)return;
                home.accept(b,"whoever is not escaping, by the last door");stage[0]=4;n[0]=0;
                // On the floor of the dark, eight blocks from the walkways' end: nobody climbs up from there.
                low.teleportTo(f.l,f.b.getX()+.5,-26,f.b.getZ()+100.5,0,0);return;}
            if(stage[0]==4){if(low.getY()<0)Leap.keys(low,0,false,false);NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(low));if(++n[0]<30)return;
                home.accept(low,"whoever has come to lie under the walkways");h.assertTrue(!HouseSavedData.get(server).isCollapsed(),"the House stands");
                h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong));stage[0]=5;h.succeed();}
        });
    }
    /**
     * 0.4.853: when the House has come down its lot is filled up to a level lawn, and the ground was laid over whoever stood lower than that on the grass outside. They come up with it now, animals too;
     * and whoever had quit down there, or on open ground that the House has been set down on since, comes back standing on what is there and not inside it.
     */
    @GameTest(template="empty",batch="collapse_ground",timeoutTicks=2400) public static void nobodyIsBuriedWhereTheLotIsFilled(GameTestHelper h){
        ground=new Fixture(h,37400);var f=ground;var a=f.player();var server=a.server;var out=server.overworld();groundHeld=new NativeTestChunks();var o=f.origin;
        var yard=new AABB(o.getX()-4,o.getY()-6,o.getZ()-22,o.getX()+30,o.getY()+23,o.getZ()+30);groundHeld.hold(out,yard);groundHeld.hold(f.l,yard);
        // Four hollows in the grass before the House, three deep, three, two and one.
        int[][] hollows={{0,-3},{5,-3},{10,-2},{20,0}};for(var at:hollows)for(var g:BlockPos.betweenClosed(o.offset(at[0]-1,at[1]-1,-7),o.offset(at[0]+1,at[1]-1,-5)))out.setBlock(g,Blocks.STONE.defaultBlockState(),3);
        var in=new ArrayList<ServerPlayer>();var names=new java.util.HashMap<ServerPlayer,String>();int[] n={0};
        java.util.function.BiFunction<int[],String,ServerPlayer> set=(at,name)->{var p=NativeTestPlayers.survival(h,name);SHUT.add(p);p.teleportTo(out,o.getX()+at[0]+.5,o.getY()+at[1],o.getZ()-5.5,0,0);return p;};
        var deep=set.apply(hollows[0],"ground_deep");in.add(deep);names.put(deep,"who stood three blocks down");var step=set.apply(hollows[3],"ground_step");in.add(step);names.put(step,"who stood one block down");
        var left=set.apply(hollows[2],"ground_left");quit(left);
        var dog=net.minecraft.world.entity.EntityType.WOLF.create(out);dog.moveTo(o.getX()+5.5,o.getY()-3,o.getZ()-5.5,0,0);dog.setTame(true,true);dog.setOwnerUUID(deep.getUUID());dog.setOrderedToSit(true);dog.setInSittingPose(true);dog.setPersistenceRequired();out.addFreshEntity(dog);float whole=dog.getHealth();
        var last=o.offset(HouseLayout.MAX_X,HouseLayout.MAX_Y,HouseLayout.MAX_Z);out.setBlock(last,Blocks.STONE.defaultBlockState(),2);var wrong=new ArrayList<String>();
        java.util.function.BiConsumer<ServerPlayer,String> stands=(p,who)->{double y=p.getY()-o.getY();if(y<1||y>1.01||p.isInWall()||p.getHealth()<20||p.serverLevel()!=out)wrong.add(who+" is at "+spot(o,p)+(p.isInWall()?", in the ground,":"")+" with "+p.getHealth()+" of 20");};
        h.onEachTick(()->{for(var p:in)if(p.isAlive())Leap.keys(p,0,false,false);});
        var later=new ServerPlayer[2];
        h.startSequence().thenIdle(80).thenExecute(()->{
            // The front step is gone here, and the ground before the door a block lower than the lawn will be: so who comes out is asked too.
            var doorstep=o.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y()-2,HouseLayout.FRONT_DOOR.z()-2);for(var g:BlockPos.betweenClosed(doorstep.offset(-3,0,-3),doorstep.offset(3,0,0)))out.setBlock(g,Blocks.STONE.defaultBlockState(),3);
            FinaleController.finish(a,true);h.assertTrue(HouseSavedData.get(server).isCollapsed()&&a.serverLevel()==out&&a.getY()<o.getY()+1,"one reader's escape brings the House down, and they stand before it: "+spot(o,a));
        }).thenWaitUntil(()->h.assertTrue(out.getBlockState(last).isAir(),"the lot is cleared to its last block")).thenIdle(10).thenExecute(()->{
            for(var p:in)stands.accept(p,names.get(p));if(Math.abs(a.getY()-o.getY()-1)>.01)wrong.add("who has just come out of the House is at "+spot(o,a));
            if(dog.getY()<o.getY()+1||dog.getHealth()<whole||!dog.isAlive())wrong.add("the dog in the grass is "+(dog.getY()-o.getY())+" high with "+dog.getHealth()+" of "+whole);
            later[0]=again(h,left);in.add(later[0]);
            // And somebody who quits on open ground, where the House is set down over them before they come back.
            var over=set.apply(new int[]{26,1},"ground_over");quit(over);for(var g:BlockPos.betweenClosed(o.offset(24,1,-8),o.offset(28,4,-4)))out.setBlock(g,Blocks.OAK_PLANKS.defaultBlockState(),3);
            later[1]=again(h,over);in.add(later[1]);
        }).thenIdle(50).thenExecute(()->{
            stands.accept(later[0],"who had quit in a hollow of the lawn");
            if(later[1].isInWall()||later[1].getHealth()<20||later[1].serverLevel()!=out)wrong.add("who had quit where the House was set down is at "+spot(o,later[1])+(later[1].isInWall()?", in its wall,":"")+" with "+later[1].getHealth()+" of 20");
            dog.discard();h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong));
        }).thenSucceed();
    }
    @GameTest(template="empty") public static void spectatorAndUnwalkedRouteCannotForceTheFinalLatch(GameTestHelper h){
        var p=h.makeMockServerPlayerInLevel();var own=new CompoundTag();own.putBoolean("Descended",true);own.putBoolean("Passed0",true);own.putBoolean("Passed1",true);
        h.assertTrue(!FinaleCollapse.pull(p,BlockPos.ZERO,own)&&own.getInt("DoorPulls")==0,"two checkpoints do not replace crossing the last damaged passage");p.server.getPlayerList().remove(p);h.succeed();}
}
