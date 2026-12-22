package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.EndingKeepsakes.Kind;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.816: the finale's three keepsakes, one for each ending, each for its own reader alone (EndingKeepsakes, RedSpool, PocketSilver). */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndingKeepsakeTests {
    private EndingKeepsakeTests(){}
    static int held(ServerPlayer p,Kind k){int n=0;for(var s:p.getInventory().items)if(s.is(k.item()))n+=s.getCount();return n;}
    static void floor(GameTestHelper h,int size){for(int x=0;x<size;x++)for(int z=0;z<size;z++)h.setBlock(new BlockPos(x,0,z),Blocks.STONE);}
    static void at(GameTestHelper h,ServerPlayer p,double x,double z){var v=h.absoluteVec(new Vec3(x,1,z));p.teleportTo(h.getLevel(),v.x,v.y,v.z,0,0);}

    @GameTest(template="empty",timeoutTicks=100)
    public static void eachEndingLeavesItsOwnKeepsakeOnceOutsideTheHouse(GameTestHelper h){
        var server=h.getLevel().getServer();
        var locked=NativeTestPlayers.survival(h,"ending_severance");var wound=NativeTestPlayers.survival(h,"ending_surrender");
        var seen=NativeTestPlayers.survival(h,"ending_seen");var none=NativeTestPlayers.survival(h,"ending_none");
        try{
            FinaleProgress.phase(server,locked.getUUID(),FinaleProgress.Phase.LOCKED_OUT);FinaleProgress.phase(server,wound.getUUID(),FinaleProgress.Phase.ESCAPED);
            FinaleProgress.phase(server,seen.getUUID(),FinaleProgress.Phase.WITNESSED);FinaleProgress.phase(server,none.getUUID(),FinaleProgress.Phase.STAIRCASE);
            for(int i=0;i<2;i++)for(var p:new ServerPlayer[]{locked,wound,seen,none})EndingKeepsakes.check(p);
            h.assertTrue(held(locked,Kind.FUSE)==1&&held(locked,Kind.SPOOL)==0&&held(locked,Kind.SILVER)==0,"Severance leaves the burnt fuse, once");
            h.assertTrue(held(wound,Kind.SPOOL)==1&&held(wound,Kind.FUSE)==0&&held(wound,Kind.SILVER)==0,"Surrender leaves the spool of twine, once");
            h.assertTrue(held(seen,Kind.SILVER)==1&&held(seen,Kind.FUSE)==0&&held(seen,Kind.SPOOL)==0,"Seen leaves the mirror fragment, once");
            h.assertTrue(held(none,Kind.FUSE)+held(none,Kind.SPOOL)+held(none,Kind.SILVER)==0,"a reader with no ending yet has nothing");
            for(var pair:new Object[][]{{locked,Kind.FUSE},{wound,Kind.SPOOL},{seen,Kind.SILVER}}){
                var p=(ServerPlayer)pair[0];var k=(Kind)pair[1];ItemStack s=ItemStack.EMPTY;for(var it:p.getInventory().items)if(it.is(k.item()))s=it;
                h.assertTrue(EndingKeepsakes.mine(s,p,k)&&!EndingKeepsakes.mine(s,none,k),k.id+" is its reader's own and nobody else's");
                var lore=s.get(DataComponents.LORE);var text=new StringBuilder();if(lore!=null)for(var l:lore.lines())text.append(l.getString()).append(' ');
                h.assertTrue(text.toString().trim().equals(k.inscription),k.id+" carries its inscription: "+text);
            }
            // Thrown away, it does not come back.
            locked.getInventory().clearContent();EndingKeepsakes.check(locked);h.assertTrue(held(locked,Kind.FUSE)==0,"given once ever");
        }finally{for(var p:new ServerPlayer[]{locked,wound,seen,none})NativeTestPlayers.remove(p);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=100)
    public static void theFuseErasesItsKeepersSoundsAndShortensWhatNoticesThem(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"fuse_keeper");var other=NativeTestPlayers.survival(h,"fuse_other");var l=h.getLevel();
        floor(h,10);at(h,p,2.5,2.5);at(h,other,7.5,2.5);
        try{
            var zombie=h.spawn(EntityType.ZOMBIE,new BlockPos(5,1,8));
            java.util.function.Function<ServerPlayer,Boolean> heard=who->!NeoForge.EVENT_BUS.post(new VanillaGameEvent(l,GameEvent.STEP,who.position(),GameEvent.Context.of(who))).isCanceled()
                ||!NeoForge.EVENT_BUS.post(new VanillaGameEvent(l,GameEvent.BLOCK_DESTROY,who.position(),GameEvent.Context.of(who))).isCanceled();
            java.util.function.Function<ServerPlayer,Double> notice=who->NeoForge.EVENT_BUS.post(new LivingEvent.LivingVisibilityEvent(who,zombie,1)).getVisibilityModifier();
            h.assertTrue(heard.apply(p)&&notice.apply(p)==1,"without the fuse, they are heard and seen as anyone is");
            var fuse=EndingKeepsakes.own(p,Kind.FUSE);p.setItemInHand(InteractionHand.OFF_HAND,fuse.copy());other.setItemInHand(InteractionHand.OFF_HAND,fuse.copy());
            h.assertTrue(EndingKeepsakes.deadened(p)&&!heard.apply(p),"holding it, their steps and the blocks they break make no vibration");
            h.assertTrue(Math.abs(notice.apply(p)-EndingKeepsakes.FUSE_SEEN)<1e-6,"a monster notices them at a quarter of the distance: "+notice.apply(p));
            h.assertTrue(!EndingKeepsakes.deadened(other)&&heard.apply(other)&&notice.apply(other)==1,"another reader holding the same fuse is heard and seen as anyone is");
            // Mounted on a wall: near it they are deadened; far from it they are not.
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);h.setBlock(new BlockPos(2,1,7),Blocks.STONE);
            var mount=h.absolutePos(new BlockPos(2,1,6));
            h.assertTrue(BreakerPlugBlock.mount(l,mount,Direction.NORTH,fuse),"it mounts on the side of a wall like a small switch");
            h.assertTrue(l.getBlockState(mount).is(EndingKeepsakeRegistry.PLUG.get())&&EndingKeepsakes.deadened(p)&&!heard.apply(p),"within sixteen blocks of it on the wall, they make no vibration");
            h.assertTrue(!EndingKeepsakes.deadened(other),"the mounted fuse deadens only its own reader");
            var far=h.absoluteVec(new Vec3(2.5,1,2.5));p.teleportTo(l,far.x+30,far.y,far.z,0,0);
            h.assertTrue(!EndingKeepsakes.deadened(p)&&heard.apply(p),"thirty blocks off, they are heard again");
            // Off the wall, the very fuse comes back.
            l.destroyBlock(mount,false);
            var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(mount).inflate(2),e->e.getItem().is(Kind.FUSE.item()));
            h.assertTrue(drops.size()==1&&EndingKeepsakes.mine(drops.get(0).getItem(),p,Kind.FUSE),"broken off the wall, it gives back the reader's own fuse: "+drops.size());
        }finally{NativeTestPlayers.remove(p);NativeTestPlayers.remove(other);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=100)
    public static void theTwineCarriesTheirThingsHomeWhenTheyDieAndKeepsAFee(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"spool_keeper");var other=NativeTestPlayers.survival(h,"spool_other");var l=h.getLevel();
        floor(h,10);at(h,p,2.5,2.5);at(h,other,6.5,6.5);
        try{
            var chestAt=new BlockPos(1,1,1);h.setBlock(chestAt,Blocks.CHEST);var chest=h.absolutePos(chestAt);
            var spool=EndingKeepsakes.own(p,Kind.SPOOL);
            other.setItemInHand(InteractionHand.MAIN_HAND,spool.copy());h.assertTrue(!RedSpool.bind(other,chest),"another reader cannot tie the line with it");
            p.setItemInHand(InteractionHand.MAIN_HAND,spool.copy());h.assertTrue(RedSpool.bind(p,chest)&&RedSpool.bound(p),"tied to the chest");
            var sword=new ItemStack(Items.DIAMOND_SWORD);p.getInventory().add(sword);p.getInventory().add(new ItemStack(Items.COBBLESTONE,20));
            p.getInventory().armor.set(3,new ItemStack(Items.IRON_HELMET));
            other.getInventory().add(new ItemStack(Items.GOLD_INGOT,3));
            var deathAt=p.position();var away=h.absoluteVec(new Vec3(2.5,1,2.5));other.teleportTo(l,away.x+40,away.y,away.z,0,0);
            p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);other.hurt(other.damageSources().genericKill(),Float.MAX_VALUE);
            var box=(ChestBlockEntity)l.getBlockEntity(chest);int swords=0,cobble=0,helmets=0,spools=0,gold=0,worn=0,struck=0;
            for(int i=0;i<box.getContainerSize();i++){var s=box.getItem(i);
                if(s.is(Items.DIAMOND_SWORD))swords++;if(s.is(Items.COBBLESTONE))cobble+=s.getCount();if(s.is(Items.IRON_HELMET))helmets++;if(s.is(Items.GOLD_INGOT))gold++;
                if(EndingKeepsakes.mine(s,p,Kind.SPOOL))spools++;
                if(s.isDamageableItem()&&s.getDamageValue()==(int)Math.ceil(s.getMaxDamage()*RedSpool.FEE)){worn++;var c=s.get(DataComponents.CUSTOM_DATA);if(c!=null&&c.copyTag().getBoolean(RedSpool.HELD))struck++;}}
            h.assertTrue(swords==1&&cobble==20&&helmets==1&&spools==1,"everything they carried, armor and the spool too, is in the chest: "+swords+" "+cobble+" "+helmets+" "+spools);
            h.assertTrue(worn==1&&struck==1,"one thing that wears came back worn a tenth more, its name struck through: "+worn+" "+struck);
            h.assertTrue(gold==0,"another reader's death sends nothing down this line");
            var ground=l.getEntitiesOfClass(ItemEntity.class,new AABB(BlockPos.containing(deathAt)).inflate(4),e->!e.getItem().is(Items.GOLD_INGOT));
            h.assertTrue(ground.isEmpty(),"nothing of theirs is left on the ground: "+ground.size());
            // The first opening afterwards holds their eyes at a crawl's height.
            p.setHealth(20);
            h.assertTrue(!RedSpool.opened(p,chest.above(3)),"opening something else does nothing");
            h.assertTrue(RedSpool.opened(p,chest)&&p.getForcedPose()==Pose.SWIMMING&&EndingKeepsakes.crawling(p),"opening the chest, they are held at a crawl's height");
            h.assertTrue(!RedSpool.opened(p,chest),"only the first time");
        }finally{NativeTestPlayers.remove(p);NativeTestPlayers.remove(other);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=100)
    public static void theGlassPullsNoonIntoTheDarkForItsReaderAlone(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"silver_keeper");var other=NativeTestPlayers.survival(h,"silver_other");var l=h.getLevel();
        floor(h,10);
        try{
            var wheatAt=new BlockPos(4,1,8);h.setBlock(wheatAt.below(),Blocks.FARMLAND);h.setBlock(wheatAt,Blocks.WHEAT);
            var otherWheat=new BlockPos(8,1,8);h.setBlock(otherWheat.below(),Blocks.FARMLAND);h.setBlock(otherWheat,Blocks.WHEAT);
            at(h,p,4.5,1.5);at(h,other,8.5,1.5);
            var wheat=h.absolutePos(wheatAt);p.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(wheat).add(0,-.4,0));
            var theirs=h.absolutePos(otherWheat);other.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(theirs).add(0,-.4,0));
            var zombie=h.spawn(EntityType.ZOMBIE,new BlockPos(4,1,5));var aside=h.spawn(EntityType.ZOMBIE,new BlockPos(0,1,5));
            zombie.setNoAi(false);
            var glass=EndingKeepsakes.own(p,Kind.SILVER);p.setItemInHand(InteractionHand.MAIN_HAND,glass.copy());other.setItemInHand(InteractionHand.MAIN_HAND,glass.copy());
            p.startUsingItem(InteractionHand.MAIN_HAND);other.startUsingItem(InteractionHand.MAIN_HAND);
            h.assertTrue(PocketSilver.peering(p)&&!PocketSilver.peering(other),"only its own reader looks through it");
            var item=EndingKeepsakeRegistry.SILVER.get();
            for(int i=0;i<120;i++){item.onUseTick(l,p,p.getUseItem(),72000);item.onUseTick(l,other,other.getUseItem(),72000);}
            var crop=(CropBlock)Blocks.WHEAT;
            h.assertTrue(crop.isMaxAge(l.getBlockState(wheat)),"the wheat in the beam is grown as if in open noon: age "+crop.getAge(l.getBlockState(wheat)));
            h.assertTrue(crop.getAge(l.getBlockState(theirs))==0,"another reader holding the same glass grows nothing");
            h.assertTrue(zombie.getRemainingFireTicks()>0&&zombie.getTarget()==null,"the zombie in the beam is set alight");
            h.assertTrue(aside.getRemainingFireTicks()<=0,"the zombie off to the side is not");
            boolean lit=false;for(var at:BlockPos.betweenClosed(wheat.offset(-1,0,-3),wheat.offset(1,3,0)))if(l.getBlockState(at).is(Blocks.LIGHT))lit=true;
            h.assertTrue(lit,"where the beam rests, it is as light as day");
            p.stopUsingItem();
            h.runAfterDelay(PocketSilver.LIGHT_TICKS+4,()->{
                boolean still=false;for(var at:BlockPos.betweenClosed(wheat.offset(-1,0,-3),wheat.offset(1,3,0)))if(l.getBlockState(at).is(Blocks.LIGHT))still=true;
                h.assertTrue(!still,"and the light goes when the beam has left it");
                NativeTestPlayers.remove(p);NativeTestPlayers.remove(other);h.succeed();
            });
        }catch(RuntimeException e){NativeTestPlayers.remove(p);NativeTestPlayers.remove(other);throw e;}
    }

    /** 0.4.826: a light somebody hung there is not the beam's to put out. The beam lights the next open cell back from it, and only that
     *  one goes dark after. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void aLightThatWasThereBeforeTheBeamIsThereAfterIt(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"silver_guest");var l=h.getLevel();floor(h,10);
        try{
            var wall=h.absolutePos(new BlockPos(4,2,8));l.setBlock(wall,Blocks.STONE.defaultBlockState(),3);var hung=wall.north();
            l.setBlock(hung,Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL,9),3);
            at(h,p,4.5,1.5);p.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(wall));
            p.setItemInHand(InteractionHand.MAIN_HAND,EndingKeepsakes.own(p,Kind.SILVER));p.startUsingItem(InteractionHand.MAIN_HAND);
            EndingKeepsakeRegistry.SILVER.get().onUseTick(l,p,p.getUseItem(),72000);p.stopUsingItem();
            java.util.function.Supplier<java.util.List<BlockPos>> bright=()->{var out=new java.util.ArrayList<BlockPos>();for(var at:BlockPos.betweenClosed(wall.offset(-1,-1,-3),wall.offset(1,1,-1)))if(l.getBlockState(at).is(Blocks.LIGHT)&&l.getBlockState(at).getValue(net.minecraft.world.level.block.LightBlock.LEVEL)==15)out.add(at.immutable());return out;};
            var lit=bright.get();
            h.runAfterDelay(PocketSilver.LIGHT_TICKS+4,()->{
                NativeTestPlayers.remove(p);var s=l.getBlockState(hung);
                h.assertTrue(s.is(Blocks.LIGHT)&&s.getValue(net.minecraft.world.level.block.LightBlock.LEVEL)==9,"the light hung there is there still, as it was: "+s);
                h.assertTrue(lit.size()==1&&!lit.get(0).equals(hung)&&bright.get().isEmpty(),"the beam's own light was beside it, and has gone: "+lit+" then "+bright.get());h.succeed();
            });
        }catch(RuntimeException e){NativeTestPlayers.remove(p);throw e;}
    }
    private static NativeTestChunks noon;
    /** 0.4.826: a keeper who is gone from there before the beam's light is out: it goes as soon as that ground is there again. */
    @GameTest(template="empty",batch="silver_left",timeoutTicks=3000)
    public static void theBeamsLightIsNotLeftBehindInGroundThatWasLetGoOf(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"silver_leaver");var l=h.getLevel();var home=p.position();
        var wall=new BlockPos(h.absolutePos(BlockPos.ZERO).getX()+900,200,h.absolutePos(BlockPos.ZERO).getZ()+900);BlockPos[] lit={null};noon=new NativeTestChunks();
        h.startSequence().thenExecute(()->noon.hold(l,new AABB(wall).inflate(2)))
            .thenWaitUntil(()->h.assertTrue(noon.ready(),"the far ground is there"))
            .thenExecute(()->{l.setBlock(wall,Blocks.STONE.defaultBlockState(),3);p.moveTo(wall.getX()+.5,wall.getY()-1,wall.getZ()-5.5,0,0);p.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(wall));
                p.setItemInHand(InteractionHand.MAIN_HAND,EndingKeepsakes.own(p,Kind.SILVER));p.startUsingItem(InteractionHand.MAIN_HAND);EndingKeepsakeRegistry.SILVER.get().onUseTick(l,p,p.getUseItem(),72000);
                for(var at:BlockPos.betweenClosed(wall.offset(-1,-1,-3),wall.offset(1,1,-1)))if(l.getBlockState(at).is(Blocks.LIGHT))lit[0]=at.immutable();
                h.assertTrue(lit[0]!=null&&PocketSilver.lit(l,lit[0]),"the beam rests there");p.moveTo(home);NativeTestPlayers.remove(p);noon.close();})
            .thenWaitUntil(()->{java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);h.assertTrue(!io.github.knaitoe.theoldesthouse.house.Chunks.here(l,wall),"that ground is let go of");})
            .thenIdle(PocketSilver.LIGHT_TICKS+4)
            .thenExecute(()->{noon=new NativeTestChunks();noon.hold(l,new AABB(wall).inflate(2));})
            .thenWaitUntil(()->h.assertTrue(noon.ready(),"and is there again"))
            .thenIdle(3).thenExecute(()->{var s=l.getBlockState(lit[0]);l.setBlock(lit[0],Blocks.AIR.defaultBlockState(),3);l.setBlock(wall,Blocks.AIR.defaultBlockState(),3);
                h.assertTrue(s.isAir(),"nothing of the beam is left in it: "+s);})
            .thenSucceed();
    }
    @AfterBatch(batch="silver_left") public static void silverLeftDone(net.minecraft.server.level.ServerLevel l){if(noon!=null){noon.close();noon=null;}}
    /** A right click on a block as the game sends it: the main hand first, then the other hand if that did nothing. */
    private static void click(ServerPlayer p,BlockPos pos){
        var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(0,.5,0),Direction.UP,pos,false);
        for(var hand:InteractionHand.values())if(p.gameMode.useItemOn(p,p.serverLevel(),p.getItemInHand(hand),hand,hit).consumesAction())return;
    }
    private static int lying(ServerPlayer p,BlockPos at,net.minecraft.world.item.Item item){
        int n=0;for(var e:p.serverLevel().getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(5),e->e.getItem().is(item)))n+=e.getItem().getCount();return n;
    }
    private static String lying(ServerPlayer p,BlockPos at){
        return "sword "+lying(p,at,Items.DIAMOND_SWORD)+", helmet "+lying(p,at,Items.IRON_HELMET)+", spool "+lying(p,at,Kind.SPOOL.item())+", cobblestone "+lying(p,at,Items.COBBLESTONE);
    }

    /**
     * 0.4.826: a composter is not a box. The game gives one a slot that eats whatever is put in it, so a line tied to one took everything
     * a dead reader carried that does not stack, and one of everything that does, and there was nothing left of it anywhere. A right
     * click with a sword in one hand and the spool in the other was enough to tie it.
     */
    @GameTest(template="empty",timeoutTicks=100)
    public static void theTwineIsNotTiedToAComposter(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"spool_composter");floor(h,10);at(h,p,2.5,2.5);
        try{
            var at=new BlockPos(2,1,4);h.setBlock(at,Blocks.COMPOSTER);
            p.getInventory().selected=0;p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND_SWORD));
            p.setItemInHand(InteractionHand.OFF_HAND,EndingKeepsakes.own(p,Kind.SPOOL).copy());
            p.getInventory().setItem(5,new ItemStack(Items.COBBLESTONE,20));p.getInventory().armor.set(3,new ItemStack(Items.IRON_HELMET));
            click(p,h.absolutePos(at));boolean tied=RedSpool.bound(p);var fell=p.blockPosition();
            p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);
            h.assertTrue(lying(p,fell).equals("sword 1, helmet 1, spool 1, cobblestone 20"),"what they carried lies where they fell: "+lying(p,fell));
            h.assertTrue(!tied,"the line is not tied to a composter");
        }finally{NativeTestPlayers.remove(p);}
        h.succeed();
    }

    /** And a line whose chest has become a composter since has nothing at its end: it goes slack, and the reader is told. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void aLineLeftOnAComposterGoesSlack(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"spool_replaced");floor(h,10);at(h,p,2.5,2.5);
        try{
            var at=new BlockPos(2,1,4);h.setBlock(at,Blocks.CHEST);
            p.getInventory().selected=0;p.setItemInHand(InteractionHand.MAIN_HAND,EndingKeepsakes.own(p,Kind.SPOOL).copy());
            click(p,h.absolutePos(at));h.assertTrue(RedSpool.bound(p),"tied to the chest");
            h.setBlock(at,Blocks.COMPOSTER);
            p.getInventory().setItem(1,new ItemStack(Items.DIAMOND_SWORD));p.getInventory().setItem(5,new ItemStack(Items.COBBLESTONE,20));p.getInventory().armor.set(3,new ItemStack(Items.IRON_HELMET));
            var fell=p.blockPosition();NativeTestPlayers.messages(p);
            p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);
            h.assertTrue(lying(p,fell).equals("sword 1, helmet 1, spool 1, cobblestone 20"),"what they carried lies where they fell: "+lying(p,fell));
            var told=NativeTestPlayers.messages(p);h.assertTrue(told.contains("The twine went slack. Whatever it was tied to is gone."),"and they are told: "+told);
        }finally{NativeTestPlayers.remove(p);}
        h.succeed();
    }

    /** 0.4.826: on a wall that is not theirs to build on (a claim, the House's own halls) the fuse does not stay, and there is still only the one. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void aWallThatWillNotHaveTheFuseGivesNoSecondOne(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"fuse_refused");var l=h.getLevel();floor(h,10);at(h,p,2.5,2.5);h.setBlock(new BlockPos(2,1,7),Blocks.STONE);
        var wall=h.absolutePos(new BlockPos(2,1,7));var mount=wall.north();
        java.util.function.Consumer<net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent> refuse=e->{if(e.getEntity()==p)e.setCanceled(true);};
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.NORMAL,false,net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent.class,refuse);
        try{
            p.setItemInHand(InteractionHand.MAIN_HAND,EndingKeepsakes.own(p,Kind.FUSE));
            for(int i=0;i<3;i++)p.gameMode.useItemOn(p,l,p.getMainHandItem(),InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(wall.getCenter().add(0,0,-.5),Direction.NORTH,wall,false));
            h.assertTrue(l.getBlockState(mount).isAir()&&held(p,Kind.FUSE)==1,"it is not on the wall, and is still in their hand: "+l.getBlockState(mount)+", "+held(p,Kind.FUSE));
            var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(mount).inflate(2),e->e.getItem().is(Kind.FUSE.item()));
            h.assertTrue(drops.isEmpty(),"and no other falls off the wall: "+drops.size());
        }finally{NeoForge.EVENT_BUS.unregister(refuse);NativeTestPlayers.remove(p);}
        h.succeed();
    }

    /** 0.4.826: a copy of a reader's room shows what hangs in it, and gives none of it back. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void aCopyOfAReadersRoomHoldsNoSecondFuse(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"fuse_copied");var l=h.getLevel();floor(h,10);at(h,p,2.5,2.5);h.setBlock(new BlockPos(2,1,7),Blocks.STONE);
        var mount=h.absolutePos(new BlockPos(2,1,6));var twin=h.absolutePos(new BlockPos(7,1,6));
        var copy=new io.github.knaitoe.theoldesthouse.capture.SettlementCopy(l,h.absolutePos(new BlockPos(1,0,5)),h.absolutePos(new BlockPos(3,2,7)),l,h.absolutePos(new BlockPos(6,0,5)));
        try{
            h.assertTrue(BreakerPlugBlock.mount(l,mount,Direction.NORTH,EndingKeepsakes.own(p,Kind.FUSE)),"it hangs in the room");
            copy.runToCompletion();h.assertTrue(l.getBlockState(twin).is(EndingKeepsakeRegistry.PLUG.get()),"and is seen in the copy: "+l.getBlockState(twin));
            java.util.function.ToIntFunction<BlockPos> fallen=at->l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(1.5),e->e.getItem().is(Kind.FUSE.item())).size();
            l.destroyBlock(twin,false);h.assertTrue(fallen.applyAsInt(twin)==0,"off the copied wall comes nothing: "+fallen.applyAsInt(twin));
            l.destroyBlock(mount,false);h.assertTrue(fallen.applyAsInt(mount)==1,"off their own wall comes the fuse: "+fallen.applyAsInt(mount));
        }finally{copy.releaseTickets();NativeTestPlayers.remove(p);}
        h.succeed();
    }
}
