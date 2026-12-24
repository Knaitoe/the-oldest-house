package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.ArcheryGame.Ring;
import io.github.knaitoe.theoldesthouse.network.ArcheryPayload;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): archery shot for real. What each color counts and how a match of two is scored; at a target in the world two
 * archers loose an arrow each in turn from one line, their arrows stand where they land and are counted by the color painted there, and a third
 * watches and is sent the score; the bows go back where they came from; and the arrows of a player's own bow are told their color.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class ArcheryTests {
    private ArcheryTests(){}
    @GameTest(template="empty")
    public static void aFaceCountsByItsColorsAndAMatchIsToTheHigherTotal(GameTestHelper h){
        h.assertTrue(ArcheryGame.ring(.2,-.2)==Ring.GOLD&&ArcheryGame.ring(2.5,.5)==Ring.RED&&ArcheryGame.ring(-4.2,.1)==Ring.BLUE&&ArcheryGame.ring(0,5.8)==Ring.BLACK&&ArcheryGame.ring(-7.2,-.4)==Ring.WHITE&&ArcheryGame.ring(7.6,7.6)==Ring.MISS,"from the middle out: gold, red, blue, black, white, and wide of it");
        h.assertTrue(ArcheryGame.ring(1.02,.98)==ArcheryGame.ring(1.9,.01),"an arrow counts for the pixel it stands in, wherever in it that is");
        int[] n=new int[6];for(int x=-8;x<8;x++)for(int y=-8;y<8;y++)n[ArcheryGame.ring(x+.3,y+.6).ordinal()]++;
        h.assertTrue(n[0]==12&&n[1]==20&&n[2]==44&&n[3]==48&&n[4]==84,"the rings as they are painted: "+Arrays.toString(n));
        var g=new ArcheryGame(1);h.assertTrue(g.turn()==1,"the first to loose looses first");
        for(int i=0;i<9;i++){g.arrow(Ring.RED,2);h.assertTrue(g.turn()==0,"then the other, one arrow each");g.arrow(i==8?Ring.GOLD:Ring.RED,1);}
        h.assertTrue(g.winner==0&&g.total[0]==65&&g.total[1]==63,"nine arrows each, and the higher total has it: "+Arrays.toString(g.total));
        g.arrow(Ring.GOLD,0);h.assertTrue(g.total[1]==63,"nothing counts after it");
        var t=new ArcheryGame(0);for(int i=0;i<18;i++)t.arrow(Ring.BLUE,4);h.assertTrue(t.winner<0&&t.level()&&t.turn()==0,"level at the end, nobody has it yet");
        t.arrow(Ring.RED,2.5);t.arrow(Ring.RED,2.5);h.assertTrue(t.winner<0&&t.level(),"one more each, as near as each other: again");
        t.arrow(Ring.MISS,0);t.arrow(Ring.WHITE,7.5);h.assertTrue(t.winner==1&&t.total[0]==45&&t.total[1]==45,"nearest the middle has it, and wide is farthest of all");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void aBowSettlesAsItIsDrawnAndTiresWhenItIsHeld(GameTestHelper h){
        h.assertTrue(RangeBowItem.pull(0)==0&&RangeBowItem.pull(10)<.5F&&RangeBowItem.pull(20)==1&&RangeBowItem.pull(90)==1,"a bow takes a second to draw");
        h.assertTrue(RangeBowItem.amplitude(5,false)>RangeBowItem.amplitude(24,false)*2&&RangeBowItem.amplitude(90,false)>RangeBowItem.amplitude(24,false)*4,"the aim settles as it comes back, and shakes when it is held too long");
        h.assertTrue(RangeBowItem.amplitude(24,true)==RangeBowItem.amplitude(24,false)/2,"crouching halves it");
        double most=0;for(int i=0;i<400;i++){var s=RangeBowItem.sway(20+i%24,false,i*.31);most=Math.max(most,Math.hypot(s[0],s[1]));}
        // Eleven blocks off, a pixel of the face is a third of a degree.
        h.assertTrue(most<.8,"held steady it wanders by no more than a ring or two at eleven blocks: "+most);h.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------ at a target in the world
    private static final List<ServerPlayer> made=new ArrayList<>();
    /** Its ground, held for as long as a case runs: an arrow flies only where the world ticks, and a test's players hold nothing by standing there. */
    private static final List<NativeTestChunks> held=new ArrayList<>();
    /** A floor of its own, high over the rows the cases stand in; the target stands at its west end and looks east. */
    private static BlockPos ground(GameTestHelper h){return ground(h,90);}
    private static BlockPos ground(GameTestHelper h,int up){
        var l=h.getLevel();var at=h.absolutePos(new BlockPos(1,up,1));var c=new NativeTestChunks();held.add(c);c.hold(l,new AABB(at).inflate(20,4,6));
        for(int x=-3;x<=20;x++)for(int z=-4;z<=4;z++){l.setBlock(at.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<6;y++)l.setBlock(at.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        return at;
    }
    private static Runnable ticks(GameTestHelper h,BlockPos at){return ()->h.assertTrue(held.stream().allMatch(c->c.entityTicking(h.getLevel(),at.west(3),at,at.east(12))),"the ground ticks");}
    private static BlockPos target(GameTestHelper h){return target(h,90);}
    private static BlockPos target(GameTestHelper h,int up){var at=ground(h,up);ArcheryTargetBlock.place(h.getLevel(),at,Direction.EAST);return at;}
    private static ServerPlayer reader(GameTestHelper h,String name,Vec3 at){var p=NativeTestPlayers.survival(h,name);made.add(p);stand(p,at);return p;}
    private static void stand(ServerPlayer p,Vec3 at){p.teleportTo(p.serverLevel(),at.x,at.y,at.z,90,0);}
    private static Vec3 back(BlockPos foot,double blocks,double z){return new Vec3(foot.getX()+blocks,foot.getY(),foot.getZ()+.5+z);}
    private static void done(ServerLevel l){for(var p:made)NativeTestPlayers.remove(p);made.clear();ArcheryRanges.clearAll(l.getServer());for(var c:held)c.close();held.clear();}
    private static int bows(ServerPlayer p){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).getItem() instanceof RangeBowItem)n++;return n;}
    private static List<CompoundTag> sent(ServerPlayer p){
        NativeTestPlayers.flush(p);var out=new ArrayList<CompoundTag>();
        for(var k:NativeTestPlayers.packets(p))if(k instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof ArcheryPayload t)out.add(t.info());return out;
    }
    private static List<String> told(ServerPlayer p){NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p);}
    /**
     * Draws for a second and looses, so that the arrow comes down at a place on the face, in pixels from its middle: the archer aims over it by what the
     * arrow drops, and against the bow's own wander.
     */
    private static void shoot(ServerPlayer p,BlockPos foot,int arrow,double px,double py){
        int held=24;var face=ArcheryTargetBlock.middle(foot,Direction.EAST).add(0,py/16,-px/16);var eye=p.getEyePosition().add(0,-.1,0);
        double yaw=0,pitch=0;
        for(int i=0;i<12;i++){
            var way=Vec3.directionFromRotation((float)pitch,(float)yaw);if(i==0){var d=face.subtract(eye);yaw=Math.toDegrees(Math.atan2(-d.x,d.z));pitch=-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));way=Vec3.directionFromRotation((float)pitch,(float)yaw);}
            // Flown on paper as the game flies an arrow.
            var at=eye;var v=way.scale(RangeBowItem.SPEED);Vec3 before=at;for(int t=0;t<200&&at.x>face.x;t++){before=at;at=at.add(v);v=v.scale(.99F).add(0,-.05,0);}
            double t=(before.x-face.x)/(before.x-at.x);var there=before.lerp(at,t);double far=eye.x-face.x;
            pitch+=Math.toDegrees((there.y-face.y)/far);yaw+=Math.toDegrees((there.z-face.z)/far);
        }
        var s=RangeBowItem.sway(held,p.isShiftKeyDown(),RangeBowItem.phase(p.getUUID(),arrow));p.setYRot((float)(yaw-s[0]));p.setXRot((float)(pitch-s[1]));
        var bow=p.getMainHandItem();bow.releaseUsing(p.serverLevel(),p,bow.getUseDuration(p)-held);
    }

    @GameTest(template="empty",batch="archery_place",timeoutTicks=2400)
    public static void aTargetStandsTwoHighAndTellsAPlayersOwnArrowsTheirColor(GameTestHelper h){
        var l=h.getLevel();var at=ground(h);var p=reader(h,"archery_place",back(at,3,0));
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CampGamesRegistry.TARGET_ITEM.get()));p.setYRot(90);p.setXRot(40);
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(at.below()).add(0,.5,0),Direction.UP,at.below(),false)));
        var s=l.getBlockState(at);
        h.assertTrue(ArcheryTargetBlock.is(s)&&ArcheryTargetBlock.is(l.getBlockState(at.above()))&&s.getValue(ArcheryTargetBlock.FACING)==Direction.EAST&&p.getMainHandItem().isEmpty(),"set down, it stands two high and faces whoever set it down");
        h.assertTrue(l.getBlockEntity(at) instanceof ArcheryTargetBlockEntity&&ArcheryTargetBlock.foot(l.getBlockState(at.above()),at.above()).equals(at),"and its foot keeps it");
        l.destroyBlock(at.above(),true);var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(4),e->e.getItem().is(CampGamesRegistry.TARGET_ITEM.get()));
        h.assertTrue(!ArcheryTargetBlock.is(l.getBlockState(at))&&drops.size()==1,"broken, it comes down whole, once: "+drops.size());drops.forEach(e->e.discard());
        l.setBlock(at.above(),Blocks.STONE.defaultBlockState(),3);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CampGamesRegistry.TARGET_ITEM.get()));
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(at.below()).add(0,.5,0),Direction.UP,at.below(),false)));
        h.assertTrue(!ArcheryTargetBlock.is(l.getBlockState(at))&&!p.getMainHandItem().isEmpty(),"with no room over it, it stays in the hand");
        l.setBlock(at.above(),Blocks.AIR.defaultBlockState(),3);ArcheryTargetBlock.place(l,at,Direction.EAST);told(p);
        var a=new Arrow(l,at.getX()+5,at.getY()+1.02,at.getZ()+.52,new ItemStack(Items.ARROW),null);a.setOwner(p);a.setNoGravity(true);a.shoot(-1,0,0,1.5F,0);l.addFreshEntity(a);
        h.startSequence().thenWaitUntil(ticks(h,at)).thenWaitUntil(()->h.assertTrue(told(p).contains("Gold, 9."),"an arrow of their own in the middle is told: gold")).thenExecute(a::discard).thenSucceed();
    }
    @AfterBatch(batch="archery_place") public static void placeDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="archery_two",timeoutTicks=2400)
    public static void twoShootByTurnsAndAThirdWatches(GameTestHelper h){
        var l=h.getLevel();var at=target(h);var p=reader(h,"archery_p",back(at,1.5,1));var q=reader(h,"archery_q",back(at,1.5,-1));var w=reader(h,"archery_w",back(at,5,3));
        ArcheryRanges.use(p,at);ArcheryRanges.use(q,at);ArcheryRanges.use(w,at);var r=ArcheryRanges.at(l,at);
        h.assertTrue(r!=null&&p.getMainHandItem().is(CampGamesRegistry.BOW_RED.get())&&q.getMainHandItem().is(CampGamesRegistry.BOW_BLUE.get())&&r.pair()&&r.turn()==0,"the first has the red bow and looses first, and the second has the blue");
        h.assertTrue(bows(w)==0&&r.waiting.containsKey(w.getUUID()),"a third has none, and is down for the next match");
        h.startSequence().thenWaitUntil(ticks(h,at)).thenIdle(ArcheryRanges.PAUSE+2).thenExecute(()->{
            shoot(p,at,0,0,0);h.assertTrue(r.game==null&&told(p).stream().anyMatch(m->m.startsWith("Stand back")),"nobody looses with their nose at the straw");
            stand(p,back(at,11,1));stand(q,back(at,11,-1));shoot(q,at,0,0,0);h.assertTrue(r.game==null&&told(q).stream().anyMatch(m->m.contains("archery_p's arrow")),"nor out of turn");
            h.assertTrue(LentThings.free(p.getMainHandItem())&&!LentThings.free(q.getMainHandItem()),"and each bow knows whose turn it is");
            sent(w);told(w);shoot(p,at,0,.4,.4);
        }).thenWaitUntil(()->h.assertTrue(r.game!=null&&r.game.shot[0]==1,"the arrow comes down")).thenExecute(()->{
            h.assertTrue(r.game.total[0]==9&&r.arrows()==1,"in the gold, where it was sent, and it stands there: "+Arrays.toString(r.game.total));
            var info=sent(w);h.assertTrue(!info.isEmpty()&&info.get(info.size()-1).getIntArray("Total")[0]==9&&info.get(info.size()-1).getInt("Turn")==1,"the one who watches is sent the score and whose arrow it is");
        }).thenIdle(ArcheryRanges.PAUSE+1).thenExecute(()->{
            stand(q,back(at,9,-1));shoot(q,at,0,0,0);h.assertTrue(r.game.shot[1]==0&&told(q).stream().anyMatch(m->m.startsWith("You're over the line.")),"the second may not shoot from nearer than the first");
            stand(q,back(at,11.3,-1));shoot(q,at,0,-4.4,.4);
        }).thenWaitUntil(()->h.assertTrue(r.game.shot[1]==1,"and comes down too")).thenExecute(()->{
            h.assertTrue(r.game.total[1]==5&&r.arrows()==2,"in the blue: "+Arrays.toString(r.game.total));
            var words=told(w);h.assertTrue(words.stream().anyMatch(m->m.contains("archery_q: blue, 5.")&&m.contains("archery_p 9, archery_q 5")),"and everyone near is told: "+words);
        }).thenSucceed();
    }
    @AfterBatch(batch="archery_two") public static void twoDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="archery_match",timeoutTicks=6000)
    public static void aMatchIsShotThroughAndTheNextInTurnComesUp(GameTestHelper h){
        var l=h.getLevel();var at=target(h);var p=reader(h,"archery_g",back(at,2,1));var q=reader(h,"archery_h",back(at,2,-1));var w=reader(h,"archery_i",back(at,4,3));
        ArcheryRanges.use(p,at);ArcheryRanges.use(q,at);ArcheryRanges.use(w,at);var r=ArcheryRanges.at(l,at);stand(p,back(at,11,1));stand(q,back(at,11,-1));int[] most={0};boolean[] on={false};
        h.onEachTick(()->{
            if(!on[0])return;most[0]=Math.max(most[0],r.arrows());if(!r.pair()||r.game!=null&&r.game.winner>=0)return;var who=r.turn()==0?p:q;int n=r.game==null?0:r.game.shot[r.turn()];
            // The first is a ring the better archer, but for one arrow that goes wide of everything.
            if(LentThings.free(who.getMainHandItem()))shoot(who,at,n,who==p?n==4?30:.4:2.4,who==p?0:.4);
        });
        h.startSequence().thenWaitUntil(ticks(h,at)).thenExecute(()->on[0]=true).thenWaitUntil(()->h.assertTrue(r.game!=null&&r.game.winner>=0,"nine arrows each: "+(r.game==null?"none":Arrays.toString(r.game.shot)))).thenExecute(()->{
            h.assertTrue(Arrays.equals(r.game.total,new int[]{72,63})&&r.game.winner==0,"eight golds and a wide one against nine reds: "+Arrays.toString(r.game.total));
            h.assertTrue(most[0]==6,"the arrows of an end stand in the straw together, and are pulled before the next: "+most[0]);
            h.assertTrue(bows(p)==1&&bows(q)==0&&w.getUUID().equals(r.called),"the winner stays on, and the other's bow is for the next in turn");
        }).thenIdle(ArcheryRanges.COUNT+2).thenExecute(()->{
            h.assertTrue(r.arrows()==0&&l.getEntitiesOfClass(RangeArrow.class,new AABB(at).inflate(24)).isEmpty(),"the last arrows are pulled too, the wide one with them");
            stand(w,back(at,2,0));ArcheryRanges.use(w,at);h.assertTrue(bows(w)==1&&r.pair()&&r.turn()==1&&r.game==null,"and the next begins");
        }).thenSucceed();
    }
    @AfterBatch(batch="archery_match") public static void matchDone(ServerLevel l){done(l);}

    /**
     * 0.4.829: an arrow flies farther than the ground round a target ticks, and out there it stops in the air: never down, and the match with it. In
     * the first full run a neighbor's floor was no longer there to catch the one that goes wide in the case above. 0.4.830: this one is put out
     * there, since it is not certain where it would stop by itself.
     */
    @GameTest(template="empty",batch="archery_away",timeoutTicks=2400)
    public static void anArrowThatFliesOutOfTheGroundThatTicksIsWide(GameTestHelper h){
        // Higher than any other case builds, with nothing beyond the floor's end for as far as an arrow goes.
        var l=h.getLevel();var at=target(h,170);var p=reader(h,"archery_m",back(at,2,1));var q=reader(h,"archery_n",back(at,2,-1));
        ArcheryRanges.use(p,at);ArcheryRanges.use(q,at);var r=ArcheryRanges.at(l,at);stand(p,back(at,11,1));stand(q,back(at,11,-1));var w=new RangeArrow[1];
        h.startSequence().thenWaitUntil(ticks(h,at)).thenIdle(ArcheryRanges.PAUSE+2).thenExecute(()->{
            p.setXRot(-30);var bow=p.getMainHandItem();bow.releaseUsing(l,p,bow.getUseDuration(p)-24);
            var a=l.getEntitiesOfClass(RangeArrow.class,new AABB(at).inflate(24));h.assertTrue(a.size()==1&&r.game!=null&&r.game.shot[0]==0,"over the target and away: "+a.size());w[0]=a.get(0);
        }).thenIdle(2).thenExecute(()->NativeTestChunks.flownAway(w[0])).thenIdle(RangeArrow.FLIGHT+1).thenExecute(()->{
            h.assertTrue(!l.isPositionEntityTicking(w[0].blockPosition()),"it has left the ground that ticks: "+w[0].position().subtract(Vec3.atLowerCornerOf(at)));
            h.assertTrue(r.game!=null&&r.game.shot[0]==1&&r.game.total[0]==0&&r.turn()==1,"and is wide all the same: "+(r.game==null?"none":Arrays.toString(r.game.shot)));
            h.assertTrue(w[0].isRemoved(),"and does not hang in the air");
        }).thenIdle(ArcheryRanges.PAUSE+1).thenExecute(()->{
            h.assertTrue(LentThings.free(q.getMainHandItem()),"the second may shoot");shoot(q,at,0,.4,.4);
        }).thenWaitUntil(()->h.assertTrue(r.game.shot[1]==1&&r.game.total[1]==9,"and does")).thenSucceed();
    }
    @AfterBatch(batch="archery_away") public static void awayDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="archery_lent",timeoutTicks=2400)
    public static void whatATargetLendsComesBackToIt(GameTestHelper h){
        var l=h.getLevel();var at=target(h);var p=reader(h,"archery_e",back(at,2,1));var q=reader(h,"archery_f",back(at,2,-1));
        ArcheryRanges.use(p,at);var r=ArcheryRanges.at(l,at);stand(p,back(at,11,1));
        h.startSequence().thenWaitUntil(ticks(h,at)).thenIdle(ArcheryRanges.PAUSE+2).thenExecute(()->{h.assertTrue(LentThings.free(p.getMainHandItem()),"one alone may practice");told(p);shoot(p,at,0,2.4,.4);})
        .thenWaitUntil(()->h.assertTrue(r.arrows()==1&&told(p).contains("Red, 7."),"and is told the color")).thenExecute(()->{
            h.assertTrue(r.game==null,"without a match");ArcheryRanges.use(q,at);h.assertTrue(r.pair()&&r.arrows()==0&&bows(q)==1,"when a second comes the straw is cleared for a match");
            q.setShiftKeyDown(true);ArcheryRanges.use(q,at);q.setShiftKeyDown(false);h.assertTrue(bows(q)==0&&r.who[1]==null&&r.who[0]!=null,"a bow hung up is back at the target");
            stand(p,back(at,60,1));
        }).thenIdle(12).thenExecute(()->{
            h.assertTrue(bows(p)==0&&ArcheryRanges.at(l,at)==null,"walked off with, it is not in the pack any more");
            stand(p,back(at,2,1));ArcheryRanges.use(p,at);h.assertTrue(bows(p)==1,"back at the target there is one again");
            q.getInventory().items.set(20,p.getMainHandItem().copy());q.getInventory().tick();p.getInventory().tick();h.assertTrue(bows(q)==0&&bows(p)==1,"nobody else can keep it");
            l.destroyBlock(at,false);
        }).thenIdle(3).thenExecute(()->h.assertTrue(bows(p)==0&&ArcheryRanges.at(l,at)==null,"and when the target is broken its bows are gone with it")).thenSucceed();
    }
    @AfterBatch(batch="archery_lent") public static void lentDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="archery_harmless",timeoutTicks=2400)
    public static void aRangesArrowFliesByPlayersAndHurtsNothing(GameTestHelper h){
        // On a server where players may harm each other, as most are.
        h.getLevel().getServer().setPvpAllowed(true);var l=h.getLevel();var at=target(h);var p=reader(h,"archery_k",back(at,2,1));var q=reader(h,"archery_l",back(at,2,-1));
        ArcheryRanges.use(p,at);ArcheryRanges.use(q,at);var r=ArcheryRanges.at(l,at);stand(p,back(at,11,0));stand(q,back(at,6,0));float whole=q.getHealth();
        var cow=net.minecraft.world.entity.EntityType.COW.create(l);cow.setNoAi(true);
        h.startSequence().thenWaitUntil(ticks(h,at)).thenIdle(ArcheryRanges.PAUSE+2).thenExecute(()->shoot(p,at,0,.4,.4)).thenWaitUntil(()->h.assertTrue(r.game!=null&&r.game.shot[0]==1,"it comes down")).thenIdle(1).thenExecute(()->{
            h.assertTrue(q.getHealth()==whole&&r.game.total[0]==9,"it flies by whoever stands in the way: "+q.getHealth()+", "+r.game.total[0]);
            stand(q,back(at,11,0));cow.moveTo(back(at,6,0));l.addFreshEntity(cow);
        }).thenIdle(ArcheryRanges.PAUSE+2).thenExecute(()->shoot(q,at,0,.4,.4)).thenWaitUntil(()->h.assertTrue(r.game.shot[1]==1,"the second comes down")).thenIdle(1).thenExecute(()->{
            h.assertTrue(cow.getHealth()==cow.getMaxHealth()&&r.game.total[1]==0,"a creature stops it, and is not hurt: "+cow.getHealth()+", "+r.game.total[1]);cow.discard();
        }).thenSucceed();
    }
    @AfterBatch(batch="archery_harmless") public static void harmlessDone(ServerLevel l){done(l);l.getServer().setPvpAllowed(false);}
}
