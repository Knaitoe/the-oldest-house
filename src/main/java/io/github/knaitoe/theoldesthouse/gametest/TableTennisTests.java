package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.TableTennis.*;
import io.github.knaitoe.theoldesthouse.network.TableTennisPayload;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): table tennis played for real. The same few numbers give the same ball on every side; a stroke lands, nets or
 * goes long as it was struck, and when; a game is to eleven and two clear. At a table in the world two readers take the ends and a third watches and
 * is sent all of it; strokes nobody could have made are refused; and what a table lends always comes back to it.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class TableTennisTests {
    private TableTennisTests(){}
    private static final double STAND=2.2;
    private static Flight ball(int serial,int from,double x,double y,double z,double tx,double tz,Kind kind,int rally){return new Flight(serial,from,false,kind,rally,x,y,z,tx,tz);}

    @GameTest(template="empty")
    public static void theSameStrokeIsTheSameBallOnEverySide(GameTestHelper h){
        for(int serial=1;serial<200;serial++)for(int end=0;end<2;end++){
            var f=TableTennis.serve(serial,end,.3+serial%10*.09,-.7+serial%15*.1,serial%3==0?Kind.DRIVE:Kind.PUSH,serial%5*.3-.6);var g=Flight.load(f.save());
            h.assertTrue(f.end==g.end&&f.endAt==g.endAt&&f.open==g.open&&f.dead==g.dead&&f.heard.equals(g.heard),"what comes of a stroke is the same when it is sent and worked out again: "+serial);
            for(double t=0;t<60;t+=.7)h.assertTrue(f.at(t).equals(g.at(t)),"and the ball is where it was at "+t+": "+f.at(t)+", "+g.at(t));
            if(!f.hittable(f.open))continue;
            double at=f.best(STAND);var back=TableTennis.strike(f,at,.7,.2,Kind.PUSH,STAND,.7);
            h.assertTrue(back.from==1-end&&back.serial==serial+1&&back.at(0).distanceTo(f.at(at))<1e-9,"a ball struck back starts where it was struck");
            // Late in a rally, when it is quick.
            var quick=ball(serial,end,back.x,back.y,back.z,back.tx,back.tz,back.kind,12+serial%12);var sent=Flight.load(quick.save());
            h.assertTrue(quick.end==sent.end&&quick.endAt==sent.endAt&&quick.open==sent.open&&quick.heard.equals(sent.heard)&&quick.rally==sent.rally,"and one from late in a rally is as quick for whoever is sent it: "+quick.endAt+", "+sent.endAt);
        }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void aStrokeLandsOrIsLostAsItWasStruck(GameTestHelper h){
        double up=TableTennis.TOP+TableTennis.BALL;
        var good=ball(2,0,-1.5,1.2,0,.8,.3,Kind.PUSH,0);
        h.assertTrue(good.end==End.IN&&good.at(good.open).distanceTo(new Vec3(.8,up,.3))<1e-6,"a push from a good height lands where it was sent: "+good.end+" "+good.at(good.open));
        h.assertTrue(good.dead>good.open+4&&good.hittable(good.open+2)&&!good.hittable(good.open-1)&&!good.hittable(good.dead),"and may be struck from its bounce until it comes down again");
        double crossed=0;for(double t=0;t<good.open;t+=.05){var p=good.at(t);if(Math.abs(p.x)<.05)crossed=p.y;}
        h.assertTrue(crossed>TableTennis.NET,"it goes over the net, not through it: "+crossed);
        h.assertTrue(ball(2,0,-1.5,.9,0,.5,0,Kind.DRIVE,0).end==End.NET,"a drive from as low as the net goes into it");
        h.assertTrue(ball(2,0,-1.5,1.3,0,1.9,0,Kind.PUSH,0).end==End.OUT&&ball(2,0,-1.5,1.3,0,.8,1.3,Kind.PUSH,0).end==End.OUT,"past the end or the side it is out");
        h.assertTrue(ball(2,0,-2.3,.5,0,.6,0,Kind.DRIVE,0).end==End.OWN,"and from under the edge it goes into the player's own end");
        h.assertTrue(ball(3,1,1.5,1.2,0,-.8,.3,Kind.PUSH,0).end==End.IN,"the far end plays the same way");
        int let=0,in=0;for(int i=0;i<4000;i++){var f=TableTennis.serve(i,i%2,.3+i%10*.1,i%7*.2-.6,i%4==0?Kind.DRIVE:Kind.PUSH,0);if(f.end==End.LET)let++;if(f.end==End.IN)in++;}
        h.assertTrue(in>3300,"nearly every serve is good: "+in+" of 4000, "+let+" of them again off the net");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void whenAndHowABallIsStruckDecidesWhereItGoes(GameTestHelper h){
        double soon=0,right=0,late=0,wild=0,calm=0;int n=0;
        for(int i=1;i<400;i++){
            var f=TableTennis.serve(i,0,.8,0,Kind.PUSH,0);if(f.end!=End.IN)continue;double best=f.best(STAND);n++;
            right+=TableTennis.strike(f,best,.7,0,Kind.PUSH,STAND,.7).tx;soon+=TableTennis.strike(f,best-4,.7,0,Kind.PUSH,STAND,.7).tx;late+=TableTennis.strike(f,best+4,.7,0,Kind.PUSH,STAND,.7).tx;
            calm+=Math.abs(TableTennis.strike(f,best,.7,0,Kind.PUSH,STAND,.7).tz);wild+=Math.abs(TableTennis.strike(f,best,.7,0,Kind.PUSH,STAND,1.6).tz);
        }
        right/=n;soon/=n;late/=n;
        h.assertTrue(Math.abs(right+.7)<.03,"at the right moment it goes where it was aimed: "+right);
        h.assertTrue(soon<right-.2&&late>right+.2,"too soon it goes long, too late it falls short: "+soon+", "+right+", "+late);
        h.assertTrue(wild>calm*2,"and at full stretch it goes wide of the mark: "+wild/n+" against "+calm/n);
        h.succeed();
    }
    @GameTest(template="empty")
    public static void aGameIsToElevenAndTwoClear(GameTestHelper h){
        var s=new Score(1);h.assertTrue(s.server()==1,"the first to serve serves first");
        s.point(0);h.assertTrue(s.server()==1&&s.call().equals("0-1"),"twice, and their points are called first: "+s.call());s.point(0);h.assertTrue(s.server()==0&&s.call().equals("2-0"),"then the other: "+s.call());
        for(int i=0;i<8;i++)s.point(0);for(int i=0;i<10;i++)s.point(1);
        h.assertTrue(s.winner<0&&s.points[0]==10&&s.points[1]==10,"ten all is nobody's");int a=s.server();s.point(0);h.assertTrue(s.server()!=a&&s.winner<0,"from there the serve goes over at every point, and eleven to ten is not enough");
        s.point(0);h.assertTrue(s.winner==0&&s.points[0]==12,"twelve to ten is");s.point(1);h.assertTrue(s.points[1]==10,"and nothing counts after it");
        var t=new Score(0);for(int i=0;i<11;i++)t.point(1);h.assertTrue(t.winner==1,"eleven to nothing is a game");
        h.succeed();
    }
    /** How far a steady player's stroke is from the right moment, in ticks, and how long a rally between two of them lasts. */
    @GameTest(template="empty")
    public static void aRallyBetweenTwoSteadyPlayersEnds(GameTestHelper h){
        double steady=rally(2,true),sure=rally(0,true),stood=rally(0,false);
        h.assertTrue(steady>4&&steady<10,"between two steady players a point lasts some four to ten strokes: "+steady);
        h.assertTrue(sure>steady&&sure<30,"two who never miss their moment lose one in the end, sending each other about: "+sure);
        h.assertTrue(stood>sure&&stood<150,"and only sent back up the middle it goes on for longer, but not for good: "+stood);
        h.succeed();
    }
    /** How many strokes a point lasts between two players who are off by so many ticks, as a rule. */
    private static double rally(double off,boolean about){
        var r=new Random(829);int points=0,strokes=0;
        for(int serial=1;points<1500;points++){
            var f=TableTennis.serve(serial++,points%2,.5+r.nextDouble()*.6,r.nextDouble()*1.2-.6,Kind.PUSH,0);int n=1;
            while(f.end==End.IN&&n<400){
                double at=Math.round(Math.max(f.open,Math.min(f.dead-1,f.best(STAND)+r.nextGaussian()*off)));var b=f.at(at);double z=Math.signum(b.z)*Math.min(Math.abs(b.z),1);
                double stretch=Math.hypot(Math.abs(b.x)-STAND,b.z-z*.6);if(stretch>TableTennis.REACH||!f.hittable(at))break;
                f=TableTennis.strike(f,at,about?.4+r.nextDouble()*.7:.7,about?r.nextDouble()*1.2-.6:0,about&&r.nextInt(5)==0?Kind.DRIVE:Kind.PUSH,STAND,stretch);n++;serial++;
            }
            strokes+=n;
        }
        return strokes/(double)points;
    }

    // ------------------------------------------------------------------------------------------------------------- at a table in the world
    private static final List<ServerPlayer> made=new ArrayList<>();private static final List<NativeTestChunks> held=new ArrayList<>();
    /** A floor of its own, high over the rows the cases stand in, clear for some way round; its middle. */
    private static BlockPos ground(GameTestHelper h){
        var l=h.getLevel();var at=h.absolutePos(new BlockPos(1,70,1));var c=new NativeTestChunks();held.add(c);c.hold(l,new AABB(at).inflate(16,4,8));
        for(int x=-8;x<=8;x++)for(int z=-5;z<=5;z++){l.setBlock(at.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<4;y++)l.setBlock(at.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        return at;
    }
    private static ServerPlayer reader(GameTestHelper h,String name,Vec3 at){var p=NativeTestPlayers.survival(h,name);made.add(p);stand(p,at);return p;}
    private static void stand(ServerPlayer p,Vec3 at){p.teleportTo(p.serverLevel(),at.x,at.y,at.z,0,0);}
    /** A place at a table, by its own measure. */
    private static Vec3 by(BlockPos anchor,double x,double z){return TableTennisBlock.toWorld(anchor,Direction.EAST,x,0,z);}
    private static BlockPos table(GameTestHelper h){var at=ground(h);TableTennisBlock.place(h.getLevel(),at,Direction.EAST);return at;}
    private static int paddles(ServerPlayer p){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).getItem() instanceof PaddleItem)n++;return n;}
    private static List<CompoundTag> sent(ServerPlayer p){
        NativeTestPlayers.flush(p);var out=new ArrayList<CompoundTag>();
        for(var k:NativeTestPlayers.packets(p))if(k instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof TableTennisPayload t)out.add(t.info());return out;
    }
    private static List<String> told(ServerPlayer p){NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p);}
    private static void done(ServerLevel l){for(var p:made)NativeTestPlayers.remove(p);made.clear();TableTennisTables.clearAll(l.getServer());for(var c:held)c.close();held.clear();}

    private static ItemStack place(ServerPlayer p,BlockPos on,float yaw){
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CampGamesRegistry.TABLE_ITEM.get()));p.setYRot(yaw);p.setXRot(60);
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(on.below()).add(0,.5,0),Direction.UP,on.below(),false)));return p.getMainHandItem();
    }
    private static int cells(ServerLevel l,BlockPos at){int n=0;for(var c:BlockPos.betweenClosed(at.offset(-6,0,-5),at.offset(6,1,5)))if(TableTennisBlock.is(l.getBlockState(c)))n++;return n;}
    private static int dropped(ServerLevel l,BlockPos at){var d=l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(7),e->e.getItem().is(CampGamesRegistry.TABLE_ITEM.get()));int n=d.size();d.forEach(e->e.discard());return n;}

    @GameTest(template="empty",batch="table_tennis_place",timeoutTicks=2400)
    public static void aTableIsSetDownWholeAndComesUpWhole(GameTestHelper h){
        var l=h.getLevel();var at=ground(h);var p=reader(h,"tennis_place",Vec3.atBottomCenterOf(at.west(2)));
        h.assertTrue(place(p,at,-90).isEmpty()&&cells(l,at)==6,"looking east, a table goes down in six cells: "+cells(l,at));
        var s=l.getBlockState(at);h.assertTrue(TableTennisBlock.is(s)&&s.getValue(TableTennisBlock.FACING)==Direction.EAST&&TableTennisBlock.anchor(s,at).equals(at)&&l.getBlockEntity(at) instanceof TableTennisBlockEntity,"the cell clicked is its near end");
        for(var c:BlockPos.betweenClosed(at,at.offset(2,0,1)))h.assertTrue(TableTennisBlock.is(l.getBlockState(c))&&TableTennisBlock.anchor(l.getBlockState(c),c).equals(at),"it runs three ahead and one to the right: "+c.subtract(at));
        l.destroyBlock(at.offset(2,0,1),true);
        h.assertTrue(cells(l,at)==0&&dropped(l,at)==1,"broken anywhere it comes up whole, once");
        l.setBlock(at.offset(1,0,1),Blocks.STONE.defaultBlockState(),3);
        h.assertTrue(place(p,at,-90).isEmpty()&&cells(l,at)==6&&TableTennisBlock.is(l.getBlockState(at.offset(2,0,-1))),"with no room to the right it lies to the left");
        var left=l.getBlockState(at);h.assertTrue(TableTennisBlock.anchor(left,at).equals(at.north()),"and its near corner is over there");
        p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.CREATIVE);p.gameMode.destroyBlock(at.offset(1,0,-1));p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        h.assertTrue(cells(l,at)==0&&dropped(l,at)==0,"a player in creative breaks it without its dropping");
        l.setBlock(at.offset(1,0,-1),Blocks.STONE.defaultBlockState(),3);
        h.assertTrue(!place(p,at,-90).isEmpty()&&cells(l,at)==0,"with no room on either side it stays in the hand");
        h.succeed();
    }
    @AfterBatch(batch="table_tennis_place") public static void placeDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="table_tennis_two",timeoutTicks=2400)
    public static void twoPlayAndAThirdWatches(GameTestHelper h){
        var l=h.getLevel();var at=table(h);var p=reader(h,"tennis_p",by(at,-STAND,0));var q=reader(h,"tennis_q",by(at,STAND,0));var w=reader(h,"tennis_w",by(at,0,3));
        TableTennisTables.use(p,at);var t=TableTennisTables.at(l,at);
        h.assertTrue(t!=null&&t.placeOf(p.getUUID())==0&&p.getMainHandItem().is(CampGamesRegistry.PADDLE_RED.get()),"whoever uses the table has the paddle of the end they stand at");
        TableTennisTables.use(q,at);
        h.assertTrue(t.pair()&&q.getMainHandItem().is(CampGamesRegistry.PADDLE_BLACK.get())&&t.first==0&&t.hand()==0,"the second has the other, and the first to come serves");
        TableTennisTables.use(w,at);
        h.assertTrue(t.placeOf(w.getUUID())<0&&paddles(w)==0&&t.waiting.containsKey(w.getUUID()),"a third has none, and is down for the next game");
        h.startSequence().thenIdle(TableTennisTables.PAUSE+1).thenExecute(()->{
            sent(p);sent(q);sent(w);
            h.assertTrue(!TableTennisTables.stroke(q,at,t.serial,0,.7,0,false)&&t.flight==null,"the serve is not the other's");
            h.assertTrue(!TableTennisTables.stroke(w,at,t.serial,0,.7,0,false)&&t.flight==null,"nor a watcher's");
            h.assertTrue(TableTennisTables.stroke(p,at,t.serial,0,.7,0,false)&&t.flight!=null&&t.flight.serve,"the server serves");
            var seen=sent(w);h.assertTrue(!seen.isEmpty()&&seen.get(seen.size()-1).contains("Flight")&&Flight.load(seen.get(seen.size()-1).getCompound("Flight")).at(9).equals(t.flight.at(9)),"and the one who watches is sent the ball: "+seen.size());
            h.assertTrue(!TableTennisTables.stroke(p,at,t.serial,3,.7,0,false),"nobody strikes their own ball");
        }).thenWaitUntil(()->h.assertTrue(t.flight!=null&&l.getGameTime()-t.since()>=Math.ceil(t.flight.best(STAND)),"the ball is on its way")).thenExecute(()->{
            double age=l.getGameTime()-t.since();int serial=t.serial;
            h.assertTrue(TableTennisTables.stroke(q,at,serial,age,.7,0,false)&&t.serial==serial+1&&t.flight.from==1&&t.flight.rally==1,"the other sends it back");
            for(var one:List.of(w,p)){var seen=sent(one);h.assertTrue(!seen.isEmpty()&&seen.get(seen.size()-1).getInt("Serial")==serial+1,"and all of them are sent that too");}
        }).thenIdle(1).thenWaitUntil(()->h.assertTrue(t.score!=null&&t.score.begun(),"nobody plays it: the point is counted")).thenExecute(()->{
            boolean q1=t.score.points[1]==1;var words=told(w);
            h.assertTrue(t.score.points[0]+t.score.points[1]==1&&t.flight==null,"one point: "+Arrays.toString(t.score.points));
            h.assertTrue(words.stream().anyMatch(m->m.contains(q1?"0-1":"1-0")&&m.contains("tennis_p serves")),"and the one who watches is told the score and who serves: "+words);
        }).thenSucceed();
    }
    @AfterBatch(batch="table_tennis_two") public static void twoDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="table_tennis_claims",timeoutTicks=2400)
    public static void aStrokeNobodyCouldHaveMadeIsRefused(GameTestHelper h){
        var l=h.getLevel();var at=table(h);var p=reader(h,"tennis_c",by(at,-STAND,0));var q=reader(h,"tennis_d",by(at,STAND,0));
        TableTennisTables.use(p,at);TableTennisTables.use(q,at);var t=TableTennisTables.at(l,at);
        h.assertTrue(!TableTennisTables.stroke(p,at,t.serial,0,.7,0,false),"nobody serves before both are ready");
        h.startSequence().thenIdle(TableTennisTables.PAUSE+1).thenExecute(()->{
            h.assertTrue(!TableTennisTables.stroke(p,at,t.serial,Double.NaN,.7,0,false)&&!TableTennisTables.stroke(p,at,t.serial,0,Double.POSITIVE_INFINITY,0,false),"numbers that are none");
            h.assertTrue(!TableTennisTables.stroke(p,at,t.serial+1,0,.7,0,false),"a stroke after one that has not been");
            var paddle=p.getMainHandItem();p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CampGamesRegistry.PADDLE_RED.get()));
            h.assertTrue(!TableTennisTables.stroke(p,at,t.serial,0,.7,0,false),"with a paddle that is not the table's");p.setItemInHand(InteractionHand.MAIN_HAND,paddle);
            stand(p,by(at,-5,0));h.assertTrue(!TableTennisTables.stroke(p,at,t.serial,0,.7,0,false),"a serve from across the room");stand(p,by(at,-STAND,0));
            h.assertTrue(TableTennisTables.stroke(p,at,t.serial,0,.7,0,false),"and the one that was made is made");
            sent(q);h.assertTrue(!TableTennisTables.stroke(q,at,t.serial,t.flight.best(STAND),.7,0,false),"a ball that has not yet come over");
            var back=sent(q);h.assertTrue(back.size()==1&&back.get(0).getInt("Refused")==t.serial&&back.get(0).contains("Flight"),"whoever claimed it is told how things stand");
        }).thenWaitUntil(()->h.assertTrue(l.getGameTime()-t.since()>=Math.ceil(t.flight.best(STAND)),"the ball is on its way")).thenExecute(()->{
            double age=l.getGameTime()-t.since();
            stand(q,by(at,STAND,2.6));h.assertTrue(!TableTennisTables.stroke(q,at,t.serial,age,.7,0,false),"a ball out of reach");
            stand(q,by(at,-STAND,0));h.assertTrue(!TableTennisTables.stroke(q,at,t.serial,age,.7,0,false),"from the wrong side of the net");stand(q,by(at,STAND,0));
            h.assertTrue(t.flight.from==0&&t.serial==1,"and nothing of it has touched the ball");
        }).thenIdle(20).thenExecute(()->h.assertTrue(!TableTennisTables.stroke(q,at,1,t.flight==null?0:t.flight.best(STAND),.7,0,false),"nor may anyone strike a ball long gone by")).thenSucceed();
    }
    @AfterBatch(batch="table_tennis_claims") public static void claimsDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="table_tennis_lent",timeoutTicks=2400)
    public static void whatATableLendsComesBackToIt(GameTestHelper h){
        var l=h.getLevel();var at=table(h);var p=reader(h,"tennis_e",by(at,-STAND,0));var q=reader(h,"tennis_f",by(at,STAND,0));
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BREAD));
        TableTennisTables.use(p,at);TableTennisTables.use(q,at);var t=TableTennisTables.at(l,at);
        h.assertTrue(p.getMainHandItem().getItem() instanceof PaddleItem&&p.getInventory().contains(new ItemStack(Items.BREAD)),"what was in the hand stays in the pack, and the paddle is in the hand");
        p.setShiftKeyDown(true);TableTennisTables.use(p,at);p.setShiftKeyDown(false);
        h.assertTrue(paddles(p)==0&&t.who[0]==null&&t.who[1]!=null,"put down, it is back at the table, and the other keeps their end");
        TableTennisTables.use(p,at);h.assertTrue(paddles(p)==1,"and may be taken up again");
        for(int i=0;i<9;i++)if(p.getInventory().items.get(i).isEmpty())p.getInventory().items.set(i,new ItemStack(Items.STICK));
        p.drop(p.getMainHandItem().copy(),false);p.getInventory().items.set(p.getInventory().selected,ItemStack.EMPTY);
        h.startSequence().thenIdle(12).thenExecute(()->{
            h.assertTrue(t.who[0]==null&&l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(12),e->e.getItem().getItem() instanceof PaddleItem).isEmpty(),"dropped, it is not on the floor, and its end is free");
            stand(q,by(at,30,0));
        }).thenIdle(12).thenExecute(()->{
            h.assertTrue(paddles(q)==0&&t.who[1]==null,"walked off with, it is not in the pack any more");
            stand(q,by(at,STAND,0));TableTennisTables.use(q,at);h.assertTrue(paddles(q)==1,"back at the table there is one again");
        }).thenIdle(2).thenExecute(()->{
            // (A test's player has no game of their own to tick what they carry.)
            var mine=q.getMainHandItem().copy();p.getInventory().items.set(20,mine);p.getInventory().tick();q.getInventory().tick();
            h.assertTrue(paddles(p)==0&&paddles(q)==1,"nobody else can keep one");
            l.destroyBlock(at,false);
        }).thenIdle(3).thenExecute(()->{
            h.assertTrue(paddles(q)==0&&TableTennisTables.at(l,at)==null,"and when the table is broken its paddles are gone with it");
            TableTennisBlock.place(l,at,Direction.EAST);TableTennisTables.use(q,at);h.assertTrue(paddles(q)==1,"a new table lends its own");
            q.hurt(q.damageSources().genericKill(),1000);
        }).thenIdle(12).thenExecute(()->h.assertTrue(TableTennisTables.at(l,at)==null||TableTennisTables.at(l,at).who[1]==null,"and one who dies at it has left it")).thenExecute(()->{
            h.assertTrue(l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(12),e->e.getItem().getItem() instanceof PaddleItem).isEmpty(),"without a paddle on the floor");
        }).thenSucceed();
    }
    @AfterBatch(batch="table_tennis_lent") public static void lentDone(ServerLevel l){done(l);}

    @GameTest(template="empty",batch="table_tennis_turns",timeoutTicks=2400)
    public static void theWinnerStaysOnAndTheNextInTurnComesUp(GameTestHelper h){
        var l=h.getLevel();var at=table(h);var p=reader(h,"tennis_g",by(at,-STAND,0));var q=reader(h,"tennis_h",by(at,STAND,0));var w=reader(h,"tennis_i",by(at,0,3));var x=reader(h,"tennis_j",by(at,1,3));
        TableTennisTables.use(p,at);TableTennisTables.use(q,at);TableTennisTables.use(w,at);TableTennisTables.use(x,at);var t=TableTennisTables.at(l,at);
        h.assertTrue(List.copyOf(t.waiting.keySet()).equals(List.of(w.getUUID(),x.getUUID())),"two are down for the next, in turn");
        TableTennisTables.use(x,at);h.assertTrue(!t.waiting.containsKey(x.getUUID()),"one takes their name off");TableTennisTables.use(x,at);
        // Whoever has the serve serves, and the other lets it go by, from ten to two on.
        t.score=score(0,10,2);boolean[] serving={true};
        h.onEachTick(()->{if(!serving[0]||t.score==null||t.score.winner>=0||t.flight!=null||!t.pair())return;for(var s:List.of(p,q,w))TableTennisTables.stroke(s,at,t.serial,0,.7,0,false);});
        h.startSequence().thenWaitUntil(()->h.assertTrue(t.score.winner>=0,"the game ends")).thenExecute(()->{
            serving[0]=false;
            h.assertTrue(t.score.winner==0&&t.who[0]!=null&&t.who[1]==null&&paddles(p)==1&&paddles(q)==0,"the winner stays on, and the other gives up the paddle to the next: "+Arrays.toString(t.score.points));
            h.assertTrue(w.getUUID().equals(t.called)&&told(w).stream().anyMatch(m->m.contains("You're on.")),"who is called");
            TableTennisTables.use(q,at);h.assertTrue(paddles(q)==0&&t.waiting.containsKey(q.getUUID()),"and nobody takes the end from under them");
            stand(w,by(at,-1.2,1.6));TableTennisTables.use(w,at);h.assertTrue(paddles(w)==0,"the winner's end is the winner's");
            stand(w,by(at,STAND,0));TableTennisTables.use(w,at);h.assertTrue(paddles(w)==1&&t.pair()&&t.called==null&&t.first==1&&t.hand()==1,"the next comes on, and serves first");
            t.score=score(1,2,10);serving[0]=true;
        }).thenWaitUntil(()->h.assertTrue(t.score.winner>=0,"the next game ends")).thenExecute(()->{
            serving[0]=false;h.assertTrue(t.score.winner==1&&t.who[0]==null&&x.getUUID().equals(t.called),"after the next game it is the turn of the one after");
            NativeTestPlayers.remove(x);made.remove(x);
        }).thenWaitUntil(()->h.assertTrue(q.getUUID().equals(t.called),"and when they have gone, of the next who is still there")).thenSucceed();
    }
    private static Score score(int first,int zero,int one){var s=new Score(first);for(int i=0;i<zero;i++)s.point(0);for(int i=0;i<one;i++)s.point(1);return s;}
    @AfterBatch(batch="table_tennis_turns") public static void turnsDone(ServerLevel l){done(l);}

    /** One player's own game: what they are sent and what they send are both a while on the way. */
    private static final class Far {
        final ServerPlayer p;final TableTennisView v=new TableTennisView();final int end;final int delay;final Random r;final Deque<Object[]> in=new ArrayDeque<>(),out=new ArrayDeque<>();double when=-1;int refused,struck;
        Far(ServerPlayer p,int end,int delay){this.p=p;this.end=end;this.delay=delay;r=new Random(end+delay*7L+3);}
        void tick(BlockPos at,long now){
            for(var t:sent(p))in.add(new Object[]{now+delay,t});
            while(!in.isEmpty()&&(long)in.peek()[0]<=now){var t=(CompoundTag)in.poll()[1];if(t.contains("Refused"))refused++;v.state(t);}
            v.tick(x->{});var me=TableTennisBlock.toTable(at,Direction.EAST,p.position());TableTennisView.Claim c=v.due(end,me);
            if(c==null&&v.turn(end)){
                if(v.flight==null){if(v.ready==0&&r.nextInt(6)==0)c=v.swing(end,me,.7,r.nextDouble()-.5,false);}
                else{if(when<0)when=v.flight.best(STAND)+r.nextGaussian()*1.6;if(v.clock>=when)c=v.swing(end,me,.7,r.nextDouble()-.5,r.nextInt(6)==0);}
            }
            if(!v.turn(end))when=-1;
            if(c!=null){struck++;when=-1;out.add(new Object[]{now+delay,c});}
            while(!out.isEmpty()&&(long)out.peek()[0]<=now){var k=(TableTennisView.Claim)out.poll()[1];TableTennisTables.stroke(p,at,k.serial(),k.time(),k.depth(),k.across(),k.drive());}
        }
    }
    /** What the server has measured of how long a player's words are on the way. */
    private static void delay(ServerPlayer p,int millis){
        try{var f=net.minecraft.server.network.ServerCommonPacketListenerImpl.class.getDeclaredField("latency");f.setAccessible(true);f.setInt(p.connection,millis);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }
    @GameTest(template="empty",batch="table_tennis_far",timeoutTicks=6000)
    public static void twoWhoAreFarFromTheServerPlayAGameThrough(GameTestHelper h){
        var l=h.getLevel();var at=table(h);var p=reader(h,"tennis_k",by(at,-STAND,0));var q=reader(h,"tennis_l",by(at,STAND,0));
        TableTennisTables.use(p,at);TableTennisTables.use(q,at);var t=TableTennisTables.at(l,at);
        // A tenth of a second there and back for one of them, and a fifth for the other.
        delay(p,100);delay(q,200);var a=new Far(p,0,1);var b=new Far(q,1,2);int[] strokes={0};
        h.onEachTick(()->{if(t.score!=null&&t.score.winner>=0)return;long now=l.getGameTime();a.tick(at,now);b.tick(at,now);});
        h.startSequence().thenWaitUntil(()->h.assertTrue(t.score!=null&&t.score.winner>=0,"a game is played through: "+(t.score==null?"none":Arrays.toString(t.score.points)+", strokes "+a.struck+" and "+b.struck+", refused "+a.refused+" and "+b.refused))).thenExecute(()->{
            strokes[0]=a.struck+b.struck;int points=t.score.points[0]+t.score.points[1];
            h.assertTrue(strokes[0]>points*2,"with rallies in it: "+strokes[0]+" strokes for "+points+" points");
            h.assertTrue((a.refused+b.refused)*50<=strokes[0],"and hardly a stroke refused: "+(a.refused+b.refused)+" of "+strokes[0]);
        }).thenSucceed();
    }
    @AfterBatch(batch="table_tennis_far") public static void farDone(ServerLevel l){done(l);}
}
