package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.641, A sort of thing (docs/SLEEPING_KING_PLAN.md). Each case builds the place itself, one case to a batch, as the literary
 * cases do.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_king") @PrefixGameTestTemplate(false)
public final class KingTests {
    private KingTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.SLEEPING_KING;
    private static LiteraryTests.Fixture active;
    /** All the country's ground is held: the breath draws only what is there, and the far ranks lie further from the door than a server keeps ground for one reader. */
    private static LiteraryTests.Fixture place(GameTestHelper h){
        done();active=new LiteraryTests.Fixture(h);
        active.chunks.hold(active.level(P),net.minecraft.world.phys.AABB.of(LabyrinthPlaces.placeBounds(active.origin,P)));
        return active;
    }
    private static void done(){if(active!=null){active.close();active=null;}}
    private static boolean is(ServerLevel l,BlockPos b,int x,int y,int z,String material){return l.getBlockState(b.offset(x,y,z)).is(KingRegistry.material(material));}
    private static boolean fitting(ServerLevel l,BlockPos b,BlockPos at,KingBlock.Kind kind){return KingBlock.is(l.getBlockState(b.offset(at)),kind);}
    private static List<String> told(ServerPlayer p){
        NativeTestPlayers.flush(p);
        var out=new java.util.ArrayList<String>();
        for(var packet:NativeTestPlayers.packets(p))if(packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat)out.add(chat.content().getString());
        return out;
    }
    private static double feet(ServerLevel l,BlockPos b,BlockPos cell){
        var at=b.offset(cell);var here=l.getBlockState(at).getCollisionShape(l,at);
        double f;
        if(here.isEmpty()){var below=l.getBlockState(at.below()).getCollisionShape(l,at.below());if(below.isEmpty())return Double.NaN;f=at.getY()-1+below.max(Direction.Axis.Y);if(f<at.getY()-.51)return Double.NaN;}
        else{double top=here.max(Direction.Axis.Y);if(top>1.01)return Double.NaN;f=at.getY()+top;}
        var body=new AABB(at.getX()+.2,f+.01,at.getZ()+.2,at.getX()+.8,f+1.79,at.getZ()+.8);
        return l.noCollision(body)?f:Double.NaN;
    }
    /** Every cell a body can walk to from a start without opening anything, up or down a block at a time, within a box. */
    private static Set<BlockPos> walked(ServerLevel l,BlockPos b,BlockPos from,int x0,int z0,int x1,int z1){
        var seen=new HashSet<BlockPos>();var queue=new ArrayDeque<BlockPos>();seen.add(from);queue.add(from);
        while(!queue.isEmpty()){
            var at=queue.poll();double f=feet(l,b,at);if(Double.isNaN(f))continue;
            for(var d:Direction.Plane.HORIZONTAL)for(int dy=-1;dy<=1;dy++){
                var to=at.relative(d).above(dy);
                if(seen.contains(to)||to.getX()<x0||to.getX()>x1||to.getZ()<z0||to.getZ()>z1||to.getY()<-3||to.getY()>3)continue;
                double g=feet(l,b,to);if(Double.isNaN(g)||g-f>1.01)continue;
                var a=b.offset(at);var c=b.offset(to);double y=Math.max(f,g);
                var edge=new AABB((a.getX()+c.getX())/2.0+.2,y+.01,(a.getZ()+c.getZ())/2.0+.2,(a.getX()+c.getX())/2.0+.8,y+1.79,(a.getZ()+c.getZ())/2.0+.8);
                if(!l.noCollision(edge))continue;
                seen.add(to);queue.add(to);
            }
        }
        seen.removeIf(c->Double.isNaN(feet(l,b,c)));
        return seen;
    }

    /**
     * The drawing-room and its glass, the room the other way round behind it, and the ruled country. Built of their own things: the
     * room's paper and panel, boards, ceiling and hearth, the chimney stone; the board's turf in light and dark squares, filled where
     * the King sleeps deepest and ruled where he does not, with the band between drawn a block at a time; hedges with gaps, brooks
     * sunk between the ranks with a footbridge over each, and the wood on the fourth rank. A body walks the drawing-room and no
     * further: the glass is the only way on, and a hand on it takes a reader through, either way. From the room behind the glass the
     * whole board is walkable, out to the King's tree, where he lies asleep. Every thing answers a hand; the chess problem is the
     * first paper, printed backwards, and reads the right way round behind the glass. The House does not deal the place.
     */
    @GameTest(template="empty",batch="king_built",timeoutTicks=2400)
    public static void theDrawingRoomTheGlassAndTheRuledCountry(GameTestHelper h){
        var f=place(h);var p=f.player("king_reader",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        h.startSequence().thenIdle(5).thenExecute(()->{
            h.assertTrue(is(l,b,-7,3,-8,"wallpaper")&&is(l,b,-7,0,-8,"panel")&&is(l,b,0,-1,-5,"floorboards")&&is(l,b,0,KingSite.CEIL,-5,"ceiling")&&is(l,b,0,-1,-11,"hearth")&&is(l,b,-2,2,-12,"chimney"),
                "the drawing-room's paper over its panel, its boards, ceiling, hearth and chimney-breast");
            h.assertTrue(is(l,b,-7,3,-19,"wallpaper")&&is(l,b,0,-1,-20,"floorboards")&&is(l,b,0,-1,-16,"hearth")&&is(l,b,8,2,-10,"chimney"),"the room behind the glass the same, and the house's outer wall of stone");
            // The chimney-piece and the glass, in both rooms, the second the first reflected.
            for(int i=-1;i<=1;i++){
                for(boolean behind:new boolean[]{false,true}){
                    int z=behind?-15:-12;var into=behind?Direction.NORTH:Direction.SOUTH;
                    var mantel=l.getBlockState(b.offset(i,0,z));var low=l.getBlockState(b.offset(i,1,z));var high=l.getBlockState(b.offset(i,2,z));
                    h.assertTrue(KingBlock.is(mantel,KingBlock.Kind.MANTEL)&&KingBlock.stage(mantel)==i+1&&mantel.getValue(KingBlock.FACING)==into,"the chimney-piece, part "+(i+1)+(behind?" behind the glass":""));
                    // 0.4.836: in either room the parts run from the right of whoever stands before the glass to their left.
                    int part=behind?i+1:1-i;
                    h.assertTrue(KingBlock.is(low,KingBlock.Kind.GLASS)&&KingBlock.stage(low)==part&&KingBlock.is(high,KingBlock.Kind.GLASS)&&KingBlock.stage(high)==part+3,"the glass over it, both rows, at "+i+(behind?" behind":""));
                }
            }
            h.assertTrue(KingBlock.light(l.getBlockState(b.offset(KingSite.FIRE)))>0,"the fire gives the room its light");
            h.assertTrue(fitting(l,b,KingSite.TABLE,KingBlock.Kind.TABLE)&&fitting(l,b,KingSite.PROBLEM,KingBlock.Kind.PROBLEM)&&KingBlock.stage(l.getBlockState(b.offset(KingSite.PROBLEM)))==0
                &&fitting(l,b,KingSite.reflect(KingSite.PROBLEM),KingBlock.Kind.PROBLEM)&&KingBlock.stage(l.getBlockState(b.offset(KingSite.reflect(KingSite.PROBLEM))))==1,"the problem on its table, backwards here and the right way behind the glass");
            h.assertTrue(fitting(l,b,KingSite.CHESSMEN,KingBlock.Kind.CHESSMEN)&&fitting(l,b,KingSite.ARMCHAIR,KingBlock.Kind.ARMCHAIR)&&fitting(l,b,KingSite.RUG,KingBlock.Kind.HEARTHRUG),"the chessmen, the armchair and the hearthrug");
            for(int x=-7;x<=7;x+=14)for(int z:new int[]{-4,-6,-21,-23})h.assertTrue(fitting(l,b,new BlockPos(x,1,z),KingBlock.Kind.WINDOW)&&KingBlock.stage(l.getBlockState(b.offset(x,2,z)))==1,"a tall window, both halves, at "+x+","+z);
            // The country: light and dark squares, the brooks and their bridges, the hedges.
            int third=KingSite.rankNear(3)-4,seventh=KingSite.rankNear(7)-4;
            h.assertTrue(is(l,b,-17,-1,third,KingSite.light(3,1)?"turf_light":"turf_dark")&&is(l,b,-1,-1,third,"path")&&is(l,b,16,-1,third-8,KingSite.light(3,3)?"turf_light":"turf_dark"),"the third rank filled: its squares and the road (the third file's beyond the carriage)");
            h.assertTrue(is(l,b,-17,-1,seventh,KingSite.light(7,1)?"turf_light_ruled":"turf_dark_ruled")&&(is(l,b,40,-1,third,"turf_light_ruled")||is(l,b,40,-1,third,"turf_dark_ruled")),"the seventh rank ruled, and the country beyond the strip");
            int ruled=0,filled=0;for(int x=-25;x<=24;x++)for(int z=KingSite.rankFar(2);z<=KingSite.rankNear(2);z++){var s=l.getBlockState(b.offset(x,-1,z));if(KingRegistry.ruled(s))ruled++;else if(KingRegistry.material(s))filled++;}
            h.assertTrue(ruled>80&&filled>80,"the second rank is the band: some of it ruled, some filled ("+ruled+" ruled, "+filled+" filled)");
            int brook=KingSite.rankFar(3)-1;
            h.assertTrue(is(l,b,-17,-2,brook,"brook")&&l.getBlockState(b.offset(-17,-1,brook)).isAir()&&is(l,b,0,-1,brook,"bridge"),"the brook beyond the third rank, sunk a block, and its footbridge");
            h.assertTrue(is(l,b,-9,0,third,"hedge")&&!l.getBlockState(b.offset(-9,0,KingSite.rankNear(3)-7)).blocksMotion(),"a hedge between the files, with a gap in the rank");
            h.assertTrue(l.getBlockState(b.offset(KingSite.TREE)).is(KingRegistry.material("bark"))&&java.util.stream.IntStream.rangeClosed(6,9).anyMatch(y->l.getBlockState(b.offset(KingSite.TREE).above(y)).is(KingRegistry.material("bough"))),"his tree, its trunk and its crown");
            // Walking: the drawing-room alone, its glass the only way on.
            var room=walked(l,b,new BlockPos(0,0,-1),-8,-30,8,0);
            h.assertTrue(room.contains(new BlockPos(-5,0,-5))&&room.contains(new BlockPos(5,0,-11)),"the drawing-room, wall to wall: "+room.size());
            h.assertFalse(room.stream().anyMatch(c->c.getZ()<=-13),"nothing past the glass on foot");
            var behind=walked(l,b,new BlockPos(0,0,-16),-30,KingSite.rankFar(4)-1,30,-14);
            h.assertTrue(behind.contains(new BlockPos(0,0,-29))&&behind.contains(new BlockPos(0,0,KingSite.rankNear(2)-1))&&behind.contains(new BlockPos(-17,0,KingSite.rankNear(3)-7))&&behind.contains(new BlockPos(16,0,KingSite.KING.getZ()+2)),
                "from behind the glass, out of its door and over the ranks to the King's square: "+behind.size());
            h.assertFalse(behind.stream().anyMatch(c->c.getZ()>-14),"and not back through the glass on foot");
            King.ensure(l,b);
        }).thenWaitUntil(()->{var k=King.find(l,b);h.assertTrue(k!=null&&k.hasPose(Pose.SLEEPING),"the King lies asleep under his tree: "+k);})
        .thenExecute(()->{
            var k=King.find(l,b);h.assertTrue(k.position().distanceTo(Vec3.atBottomCenterOf(b.offset(KingSite.KING)))<.75,"at the foot of his tree: "+k.position());
            King.ensure(l,b);h.assertTrue(l.getEntitiesOfClass(LiteraryActor.class,new AABB(b.offset(KingSite.KING)).inflate(10),King::is).size()==1,"one King, however often he is looked for");
            // Through the glass and back.
            p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-10.5,180,0);told(p);
            f.click(p,P,new BlockPos(0,1,-12));
            h.assertTrue(KingSite.behindGlass(p.position().subtract(b.getX(),b.getY(),b.getZ())),"a hand on the glass and the reader is on its other side: "+p.position());
            f.click(p,P,new BlockPos(0,1,-15));
            h.assertTrue(KingSite.inRoom(p.position().subtract(b.getX(),b.getY(),b.getZ())),"and back again: "+p.position());
            f.click(p,P,KingSite.CHESSMEN);f.click(p,P,KingSite.ARMCHAIR);f.click(p,P,KingSite.FIRE);f.click(p,P,KingSite.reflect(KingSite.PROBLEM));f.click(p,P,new BlockPos(-17,-1,KingSite.rankNear(7)-4));
        }).thenIdle(2).thenExecute(()->{
            var why=told(p);
            h.assertTrue(why.contains(KingTexts.GLASS)&&why.contains(KingTexts.GLASS_BACK)&&why.contains(KingTexts.CHESSMEN)&&why.contains(KingTexts.ARMCHAIR)&&why.contains(KingTexts.MANTEL)&&why.contains(KingTexts.PROBLEM)&&why.contains(KingTexts.RULED),"each says what it is: "+why);
            var paper=LiteraryTexts.source(P).get(DataComponents.WRITTEN_BOOK_CONTENT);String text=String.join(" ",paper.pages().stream().map(pg->pg.raw().getString()).toList());
            h.assertTrue(text.contains(".sevom nevele ni niw dna ,yalp ot etihW"),"the problem, printed backwards");
            for(String word:List.of(" he "," she "," his "," her "," him "))h.assertFalse(text.toLowerCase(java.util.Locale.ROOT).contains(word),"the paper says nothing of what anybody is: "+word);
            h.assertFalse(LiteraryVignettes.canDeal(f.data(),p.getUUID(),P),"the House does not deal it yet");
            // Run 1683: a reader standing by his tree, near enough that his own tick runs. The game's rule that gets up a sleeper
            // with no bed under him is not his: he sleeps on, as the dream has him, and is not stood up between its ticks.
            var by=f.player("king_by_tree",P);by.teleportTo(l,b.getX()+KingSite.KING.getX()+.5,b.getY()+KingSite.KING.getY(),b.getZ()+KingSite.KING.getZ()+3.5,180,0);
        }).thenIdle(10).thenExecute(()->{
            var k=King.find(l,b);
            h.assertTrue(k!=null&&k.hasPose(Pose.SLEEPING)&&k.isSleeping(),"with a reader by his tree, so that his own tick runs, he sleeps on: "+k+" "+(k==null?"":k.getPose()));
            done();h.succeed();
        });
    }

    /**
     * 0.4.642, his breath and how much of a thing a reader is. Filled land makes a thing, held by the hedges and stopped at the brooks'
     * verge; ruled land makes a line, which goes through both; another reader who is a thing looking at a line makes it a sort of
     * thing; beside him on his in-breath a reader is too much of a thing and rooted, and free again on the out-breath; off the country
     * altogether a reader is nowhere and is put back. The in-breath moves the fill's edge a block out, and every block whose drawing
     * changes goes over to its twin and back.
     */
    @GameTest(template="empty",batch="king_breath",timeoutTicks=1600)
    public static void hisBreathAndHowMuchOfAThingAReaderIs(GameTestHelper h){
        var f=place(h);var p=f.player("king_breather",P);var q=f.player("king_watcher",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        h.startSequence().thenIdle(5).thenExecute(()->{
            var own=new net.minecraft.nbt.CompoundTag();var theirs=new net.minecraft.nbt.CompoundTag();
            // Out-breath: the land shows its resting drawing.
            KingBreath.set(l,b,KingBreath.IN+10);
            h.assertTrue(KingBreath.shown(b)==0,"on the out-breath the land shows its resting drawing");
            // A thing on filled land: the hedge is a wall, the brook's verge a wall.
            int filledZ=KingSite.rankNear(4)-4;
            p.teleportTo(l,b.getX()-15.5,b.getY(),b.getZ()+filledZ+.5,0,0);q.teleportTo(l,b.getX()+60.5,b.getY(),b.getZ()-4.5,0,0);
            KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.THING,"filled land makes a thing, got "+own.getInt("KingState"));
            var hedge=b.offset(-9,0,filledZ);var hs=l.getBlockState(hedge);
            h.assertTrue(hs.getBlock() instanceof KingHedgeBlock,"the file's hedge is a hedge that knows who meets it");
            h.assertFalse(hs.getCollisionShape(l,hedge,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"a hedge is a wall to a thing");
            var verge=b.offset(-16,0,KingSite.rankFar(4)-1);
            h.assertTrue(l.getBlockState(verge).is(KingRegistry.VERGE.get()),"the brook beyond the rank has its verge");
            h.assertFalse(l.getBlockState(b.offset(0,0,KingSite.rankFar(4)-1)).is(KingRegistry.VERGE.get()),"but not over the bridge");
            h.assertTrue(l.getBlockState(verge).getCollisionShape(l,verge,net.minecraft.world.phys.shapes.CollisionContext.of(p)).max(net.minecraft.core.Direction.Axis.Y)>1.25,"a thing cannot jump the verge");
            // A line on ruled land: the hedge and the verge are nothing to it.
            int ruledZ=KingSite.rankNear(1)-4;
            p.teleportTo(l,b.getX()-15.5,b.getY(),b.getZ()+ruledZ+.5,0,0);
            KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.LINE,"ruled land makes a line, got "+own.getInt("KingState"));
            var ruledHedge=b.offset(-9,0,ruledZ);
            h.assertTrue(l.getBlockState(ruledHedge).getCollisionShape(l,ruledHedge,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"a line goes through a hedge");
            h.assertTrue(l.getBlockState(verge).getCollisionShape(l,verge,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"and through the verge");
            // Looked at by a reader who is a thing, the line is a sort of thing.
            // Both in the middle file, clear of the Queen's hill (0.4.644), which would stand between them in the first.
            p.teleportTo(l,b.getX()-4.5,b.getY(),b.getZ()+ruledZ+.5,0,0);KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.LINE,"still a line in the middle file, got "+own.getInt("KingState"));
            q.teleportTo(l,b.getX()-4.5,b.getY(),b.getZ()+KingSite.rankNear(3)-4.5,180,0);
            KingBreath.reader(q,b,theirs);
            h.assertTrue(theirs.getInt("KingState")>=KingBreath.SORT,"the watcher stands on filled land");
            q.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,p.getBoundingBox().getCenter());
            KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.SORT,"being looked at makes the line a sort of thing, got "+own.getInt("KingState"));
            // Beside him: too much of a thing on the in-breath, rooted; a thing again on the out-breath.
            q.teleportTo(l,b.getX()+60.5,b.getY(),b.getZ()-4.5,0,0);
            var king=b.offset(KingSite.KING);
            p.teleportTo(l,king.getX()-2.5,b.getY(),king.getZ()+.5,0,0);
            KingBreath.set(l,b,10);
            KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.TOO_MUCH,"beside him on his in-breath a reader is too much of a thing, got "+own.getInt("KingState"));
            var speed=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
            h.assertTrue(speed.getValue()<1e-6,"and rooted where they stand");
            KingBreath.set(l,b,KingBreath.IN+10);
            KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.THING&&speed.getValue()>.01,"and free on the out-breath");
            // The in-breath moves the fill's edge: every breathing column shows its in-breath drawing, and back.
            var cells=KingSite.breathing();h.assertTrue(cells.length>40,"the fill's edge has columns to move, "+cells.length);
            KingBreath.set(l,b,10);
            int match=0,moved=0;
            for(long cell:cells){int x=net.minecraft.core.BlockPos.getX(cell),z=net.minecraft.core.BlockPos.getZ(cell);var st=l.getBlockState(b.offset(x,-2,z));
                if(!KingRegistry.isCountry(st))continue;moved++;if(KingRegistry.ruled(st)==KingSite.ruled(x,z,1))match++;}
            h.assertTrue(moved>0&&match==moved,"on the in-breath every moved column is drawn as the in-breath draws it ("+match+"/"+moved+")");
            KingBreath.set(l,b,KingBreath.IN+1);
            match=0;
            for(long cell:cells){int x=net.minecraft.core.BlockPos.getX(cell),z=net.minecraft.core.BlockPos.getZ(cell);var st=l.getBlockState(b.offset(x,-2,z));
                if(KingRegistry.isCountry(st)&&KingRegistry.ruled(st)==KingSite.ruled(x,z,0))match++;}
            h.assertTrue(match==moved,"and back on the out-breath ("+match+"/"+moved+")");
            // Off the country altogether: nowhere, and put back.
            p.teleportTo(l,b.getX()+KingSite.COUNTRY+6.5,b.getY(),b.getZ()-40.5,0,0);
            KingBreath.reader(p,b,own);
            h.assertTrue(KingSite.inside(p.position().subtract(b.getX(),b.getY(),b.getZ())),"a reader who is nowhere is put back in the country");
            KingBreath.leave(p);KingBreath.leave(q);
            done();h.succeed();
        });
    }

    private static void beside(ServerPlayer p,ServerLevel l,BlockPos b){var k=b.offset(KingSite.KING);p.teleportTo(l,k.getX()-2.5,b.getY(),k.getZ()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);}

    /**
     * Run 1731: a reader who has gone round behind the brothers, on the King's side of them, is turned to. The pair shuffles
     * round together, still side by side, until their heads can face the reader; with nobody near they face the gap again.
     */
    @GameTest(template="empty",batch="king_brothers_turn",timeoutTicks=2400)
    public static void theBrothersTurnToAReaderBehindThem(GameTestHelper h){
        var f=place(h);var p=f.player("king_behind",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var brothers=b.offset(KingSite.DUM);
        java.util.function.ToDoubleFunction<LiteraryActor> off=a->Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYHeadRot()-(float)(Math.toDegrees(Math.atan2(p.getZ()-a.getZ(),p.getX()-a.getX()))-90)));
        h.startSequence().thenExecute(()->{p.teleportTo(l,brothers.getX()+3.5,b.getY(),brothers.getZ(),90,0);King.ensure(l,b);})
        .thenWaitUntil(()->h.assertTrue(KingBrothers.find(l,b,KingBrothers.DUM)!=null&&KingBrothers.find(l,b,KingBrothers.DEE)!=null,"both brothers stand in the wood"))
        .thenIdle(40)
        .thenExecute(()->{
            var dum=KingBrothers.find(l,b,KingBrothers.DUM);var dee=KingBrothers.find(l,b,KingBrothers.DEE);
            for(var a:new LiteraryActor[]{dum,dee})
                h.assertTrue(off.applyAsDouble(a)<=CastConduct.TURN_DEGREES-10,"a brother turns to the reader behind him: head "+a.getYHeadRot()+", body "+a.getYRot()+", "+off.applyAsDouble(a)+" degrees off");
            h.assertTrue(dum.distanceTo(dee)<1.2&&Math.abs(net.minecraft.util.Mth.wrapDegrees(dum.getYRot()-dee.getYRot()))<1,"still arm in arm, the same way: "+dum.distanceTo(dee)+" apart, "+dum.getYRot()+" and "+dee.getYRot());
            var mid=dum.position().add(dee.position()).scale(.5);
            h.assertTrue(mid.distanceTo(Vec3.atBottomCenterOf(brothers).add(0,0,-.5))<.2,"they turn where they stand: "+mid.subtract(Vec3.atBottomCenterOf(b)));
            // Up the road, more than sixteen blocks off and still in the country.
            p.teleportTo(l,b.getX()+.5,b.getY(),brothers.getZ()-14.5,90,0);
        })
        .thenWaitUntil(()->{var dum=KingBrothers.find(l,b,KingBrothers.DUM);var dee=KingBrothers.find(l,b,KingBrothers.DEE);
            h.assertTrue(dum!=null&&dee!=null&&Math.abs(net.minecraft.util.Mth.wrapDegrees(dum.getYRot()-90))<1&&dum.getZ()>dee.getZ(),"with nobody near they face the gap again, Tweedledum to the south: "+(dum==null?"gone":dum.getYRot()+" at z "+dum.getZ()+", his brother at z "+dee.getZ()));})
        .thenSucceed();
    }

    /**
     * 0.4.830: his dream is kept in memory only, and is a fresh one after the server has stopped; what lies about in the country is
     * saved with it. A rattle lifted before the stop was missing after it from a dream in which nobody had lifted it, so that the
     * brothers' battle could not be settled any more; and the night-cap a waking had left on its bough hung there over his head.
     */
    @GameTest(template="empty",batch="king_restart",timeoutTicks=2400)
    public static void aFreshDreamAfterAStopHasItsRattleAndHeHasHisCap(GameTestHelper h){
        var f=place(h);var p=f.player("king_restart",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        h.startSequence().thenExecute(()->{beside(p,l,b);King.ensure(l,b);}).thenWaitUntil(()->h.assertTrue(King.find(l,b)!=null&&fitting(l,b,KingSite.RATTLE,KingBlock.Kind.RATTLE),"he lies under his tree, the rattle on its square"))
        .thenExecute(()->{
            KingBreath.STATES.put(p.getUUID(),KingBreath.THING);f.click(p,P,KingSite.RATTLE);
            h.assertTrue(!fitting(l,b,KingSite.RATTLE,KingBlock.Kind.RATTLE)&&KingBrothers.rattleTaken(b),"a thing lifts it");
            // As a waking leaves it: his night-cap under a bough.
            l.setBlock(b.offset(KingSite.TREE).offset(0,KingAfter.CAP_Y,3),KingBlock.of(KingBlock.Kind.NIGHTCAP,Direction.NORTH),2);h.assertTrue(KingAfter.capAt(l,b)!=null,"his cap hangs on its bough");
            // The server stops, and starts again.
            KingSleep.forget(b);h.assertTrue(!KingBrothers.rattleTaken(b),"a fresh dream, in which nobody has lifted it");beside(p,l,b);
        }).thenIdle(20).thenExecute(()->h.assertTrue(fitting(l,b,KingSite.RATTLE,KingBlock.Kind.RATTLE)&&!KingBrothers.rattleTaken(b),"and it lies on its square again"))
        .thenExecute(()->h.assertTrue(KingAfter.capAt(l,b)==null,"and the cap is on his head, not on the bough"))
        .thenExecute(()->{KingBreath.leave(p);done();h.succeed();});
    }

    /**
     * 0.4.643, the brothers, the rattle and his name. The brothers say what a reader is in his dream and what his name is, and that
     * readies their battle; his stirs draw the country in, a depth to every two; a line's hand goes through the rattle and a thing
     * lifts it, which settles the battle; a reader who has heard the brothers says his whole name beside him, the breathing stops,
     * the country goes to lines, and the reader comes to in the drawing-room with the account ready on the armchair.
     */
    @GameTest(template="empty",batch="king_name",timeoutTicks=2400)
    public static void theBrothersTheRattleAndHisName(GameTestHelper h){
        var f=place(h);var p=f.player("king_namer",P);var q=f.player("king_line",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var brothers=b.offset(KingSite.DUM);
        h.startSequence().thenExecute(()->{p.teleportTo(l,brothers.getX()-2.5,b.getY(),brothers.getZ()+.5,90,0);q.teleportTo(l,brothers.getX()-3.5,b.getY(),brothers.getZ()+2.5,90,0);King.ensure(l,b);})
        .thenWaitUntil(()->h.assertTrue(KingBrothers.find(l,b,KingBrothers.DUM)!=null&&KingBrothers.find(l,b,KingBrothers.DEE)!=null&&King.find(l,b)!=null,"both brothers stand in the wood, and the King lies under his tree: "+l.getEntitiesOfClass(LiteraryActor.class,new AABB(brothers).inflate(60)).stream().map(a->a.phase()+"@"+a.blockPosition().subtract(b)).toList()+" king "+King.find(l,b)))
        .thenExecute(()->{
            var dum=KingBrothers.find(l,b,KingBrothers.DUM);var dee=KingBrothers.find(l,b,KingBrothers.DEE);
            h.assertTrue(dum.distanceTo(dee)<1.5,"arm in arm, side by side: "+dum.distanceTo(dee));
            // 0.4.654: their gestures are their own (running is 4, standing alone 5): never the plain reach nor the crawl, and they stand
            // a whole body high in every one of them.
            for(var brother:new LiteraryActor[]{dum,dee}){int was=brother.gesture();
                for(int g=KingBrothers.LINKED;g<=KingBrothers.ALONE;g++){brother.gesture(g);
                    h.assertTrue(!brother.crawling()&&!brother.reaching()&&brother.getBbHeight()>1.5F,"a brother's gesture "+g+" is his own: crawling "+brother.crawling()+", reaching "+brother.reaching()+", "+brother.getBbHeight()+" high");}
                brother.gesture(was);}
            KingBrothers.talk(p,dum,f.own(p,P));
            h.assertTrue(dum.speaking()>0&&dee.speaking()==0,"Dum starts alone");
            Talk.reply(p,Talk.token(p),0);
            h.assertTrue(dee.speaking()>0&&dum.speaking()==0,"Dee takes the reply, while Dum waits");
            Talk.reply(p,Talk.token(p),0);
            h.assertTrue(dum.speaking()>0&&dee.speaking()==0,"Dum starts the five turns about the name and rattle");
            h.assertTrue(f.own(p,P).getBoolean(KingSleep.HEARD)&&KingBrothers.battle(b)==KingBrothers.ARMED,"once they have said his name, the reader has heard them and there is to be a battle");
            h.assertFalse(f.own(q,P).getBoolean(KingSleep.HEARD),"what one reader hears is their own");
            // His stirs: two to each depth, the country drawn in at once.
            int before=KingSleep.stirs(b);
            KingSleep.stir(l,b,p,f.own(p,P),2-before%2);
            h.assertTrue(KingSleep.level(b)>=KingSleep.LIGHTLY&&KingBreath.shownLevel(b)==KingSleep.level(b),"two stirs and he sleeps more lightly; the land shows it at once ("+KingSleep.stirs(b)+" stirs, level "+KingSleep.level(b)+")");
            // The rattle: a line's hand goes through it, a thing lifts it.
            beside(q,l,b);KingBreath.STATES.put(q.getUUID(),KingBreath.LINE);
            f.click(q,P,KingSite.RATTLE);KingBreath.STATES.put(q.getUUID(),KingBreath.LINE);
            h.assertTrue(KingBlock.is(l.getBlockState(b.offset(KingSite.RATTLE)),KingBlock.Kind.RATTLE)&&!KingBrothers.rattleTaken(b),"a line's hand goes through the rattle");
            KingBreath.STATES.put(p.getUUID(),KingBreath.THING);
            f.click(p,P,KingSite.RATTLE);
            h.assertTrue(!KingBlock.is(l.getBlockState(b.offset(KingSite.RATTLE)),KingBlock.Kind.RATTLE)&&KingBrothers.rattleTaken(b)&&f.own(p,P).getBoolean("KingRattle"),"a thing lifts it");
        }).thenWaitUntil(()->h.assertTrue(KingBrothers.battle(b)==KingBrothers.SETTLED,"with the rattle gone there is nothing to fight about"))
        .thenExecute(()->{
            beside(p,l,b);KingBreath.STATES.put(p.getUUID(),KingBreath.THING);
            King.sayName(p);
            h.assertTrue(KingSleep.waking(b)&&f.own(p,P).getBoolean("KingNamed"),"his whole name, said beside him, and the breathing stops");
        }).thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready"),"the waking runs its course"))
        .thenExecute(()->{
            h.assertTrue("said_his_whole_name".equals(f.own(p,P).getString(KingSleep.ENDING)),"the reader who said it said his whole name: "+f.own(p,P).getString(KingSleep.ENDING));
            h.assertTrue(KingSite.inRoom(p.position().subtract(b.getX(),b.getY(),b.getZ())),"and comes to in the drawing-room: "+p.position());
            // 0.4.649: both readers have had their ending, so the country is not a fresh dream but what the waking left (KingAfter).
            h.assertTrue(KingBlock.is(l.getBlockState(b.offset(KingSite.RATTLE)),KingBlock.Kind.RATTLE)&&KingAfter.of(b)==KingAfter.WOKE&&KingSleep.level(b)==KingSleep.AWAKE&&King.find(l,b)==null&&KingAfter.capAt(l,b)!=null,
                "the country stands as what the waking left: the rattle lying under the tree, nobody under it, his night-cap on a bough: "+KingAfter.of(b)+" level "+KingSleep.level(b));
            f.source(p,P);f.read(p,P,LiteraryRooms.ending(P));
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SLEEPING_KING),"reading the account on the armchair resolves the story");
            KingBreath.leave(p);KingBreath.leave(q);done();h.succeed();
        });
    }

    /**
     * 0.4.643, the battle and waking him too soon. Left alone, the brothers dress and fight beside him, which stirs him twice and is
     * remembered by the reader who saw it; a great shadow goes over and they run. Six stirs in all wake him too soon: the country
     * goes out, and a reader still in it is sent back through the door with nothing.
     */
    @GameTest(template="empty",batch="king_battle",timeoutTicks=2400)
    public static void theBattleStirsHimAndSixStirsWakeHimTooSoon(GameTestHelper h){
        var f=place(h);var p=f.player("king_battler",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var brothers=b.offset(KingSite.DUM);
        h.startSequence().thenExecute(()->{p.teleportTo(l,brothers.getX()-2.5,b.getY(),brothers.getZ()+.5,90,0);King.ensure(l,b);})
        .thenWaitUntil(()->h.assertTrue(KingBrothers.find(l,b,KingBrothers.DUM)!=null&&King.find(l,b)!=null,"the brothers and the King are there"))
        .thenExecute(()->{KingBrothers.name(p);KingBrothers.soon(b,l.getGameTime());})
        .thenWaitUntil(()->h.assertTrue(KingBrothers.battle(b)>=KingBrothers.FIGHT,"they dress, then fight: "+KingBrothers.battle(b)))
        // 0.4.648: the dream goes on every server tick; the reader's own record takes in what they saw at their next quarter second.
        .thenWaitUntil(()->h.assertTrue(KingSleep.stirs(b)>=2&&f.own(p,P).getBoolean("KingSawBattle"),"a battle beside him stirs him twice, and the reader saw it: "+KingSleep.stirs(b)))
        .thenWaitUntil(()->h.assertTrue(KingBrothers.battle(b)==KingBrothers.GONE&&KingBrothers.find(l,b,KingBrothers.DUM)==null,"then the shadow, and they run: battle "+KingBrothers.battle(b)+", stirs "+KingSleep.stirs(b)+(KingSleep.waking(b)?", waking":"")+(KingBrothers.find(l,b,KingBrothers.DUM)!=null?", one still here":"")))
        .thenExecute(()->{
            // Run 1711: none of them is left anywhere in the country, and none was made again while they ran.
            var left=l.getEntitiesOfClass(LiteraryActor.class,new AABB(brothers).inflate(120,8,120),x->KingBrothers.cast(x.phase())).stream().map(a->a.phase()+"@"+a.blockPosition().subtract(b)).toList();
            h.assertTrue(left.isEmpty(),"the brothers who ran are gone, and nobody stands in their places: "+left);
        })
        .thenExecute(()->{
            beside(p,l,b);KingBreath.STATES.put(p.getUUID(),KingBreath.THING);
            KingSleep.stir(l,b,p,f.own(p,P),KingSleep.WAKE_AT);
            h.assertTrue(KingSleep.waking(b),"six stirs wake him");
        }).thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("KingWokeTooSoon"),"he woke too soon, and the country went out"))
        .thenExecute(()->{
            h.assertFalse(f.own(p,P).getBoolean("Ready"),"nothing is ready for a reader who woke him too soon");
            KingBreath.leave(p);done();h.succeed();
        });
    }

    /**
     * 0.4.643, leaving him his sleep. A reader who has been beside him, heard the brothers and (0.4.648) been in check, and then walks
     * off the board as a line with the crown off, leaves him asleep: they come to in the drawing-room with the account ready. Anybody else off the board is only put back.
     *
     * <p>0.4.656: every step here goes through the server's own routing. The reader is put just past a side hedge, or walks through one
     * as a line, and the scene's own quarter-second tick finds them off the board; nothing calls the King's rule directly. Until 0.4.656
     * the scene ended at the side hedges, so a reader past one was in no scene and nothing caught them: they were never put back and
     * never left him his sleep. This case put the reader past the hedge and called the rule itself, so it never saw that.
     */
    @GameTest(template="empty",batch="king_walk",timeoutTicks=2400)
    public static void walkingOffLeavesHimHisSleep(GameTestHelper h){
        var f=place(h);var p=f.player("king_leaver",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        java.util.function.BooleanSupplier onBoard=()->KingSite.inside(p.position().subtract(b.getX(),b.getY(),b.getZ()));
        // Just past the east or west hedge, on the row the brothers' story is told from: off the board, and in nobody's square.
        java.util.function.IntConsumer past=side->{p.teleportTo(l,b.getX()+(side>0?KingSite.COUNTRY+1.5:-KingSite.COUNTRY-.5),b.getY(),b.getZ()-40.5,side>0?270:90,0);p.setDeltaMovement(Vec3.ZERO);
            h.assertFalse(onBoard.getAsBoolean(),"past the "+(side>0?"east":"west")+" hedge a reader is off the board");
            h.assertTrue(LiteraryVignettes.current(p)==P,"and still in the King's scene past the "+(side>0?"east":"west")+" hedge, for his rule to find them");};
        h.startSequence().thenIdle(5)
        .thenExecute(()->{h.assertTrue(LiteraryVignettes.current(p)==P,"the reader is in the King's scene");past.accept(1);})
        .thenWaitUntil(()->h.assertTrue(onBoard.getAsBoolean()&&!f.own(p,P).getBoolean("Ready"),"a reader who has not met him is only put back"))
        .thenExecute(()->{var own=f.own(p,P);own.putBoolean(KingSleep.MET,true);own.putBoolean(KingSleep.HEARD,true);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);past.accept(-1);})
        .thenWaitUntil(()->h.assertTrue(onBoard.getAsBoolean()&&!f.own(p,P).getBoolean("Ready"),"0.4.648: one who met him and heard the brothers but was never in check is only put back"))
        .thenExecute(()->{var own=f.own(p,P);own.putBoolean(KingSleep.CHECKED,true);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
            // Walked, not put there: from the last square before the east hedge, three squares from him.
            p.teleportTo(l,b.getX()+KingSite.COUNTRY-1.5,b.getY(),b.getZ()-40.5,270,0);p.setDeltaMovement(Vec3.ZERO);})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("KingState")==KingBreath.LINE,"walking away from him, three squares off, the reader is a line: "+f.own(p,P).getInt("KingState")))
        .thenWaitUntil(()->{
            if(!f.own(p,P).getBoolean("Ready")&&onBoard.getAsBoolean())p.move(net.minecraft.world.entity.MoverType.SELF,new Vec3(.3,0,0));
            h.assertTrue(f.own(p,P).getBoolean("Ready"),"one who met him, heard the brothers and was in check walks through the side hedge as a line and leaves him his sleep: x "+String.format("%.2f",p.getX()-b.getX()));})
        .thenExecute(()->{
            h.assertTrue("left_him_his_sleep".equals(f.own(p,P).getString(KingSleep.ENDING)),"the ending is leaving him his sleep: "+f.own(p,P).getString(KingSleep.ENDING));
            h.assertTrue(KingSite.inRoom(p.position().subtract(b.getX(),b.getY(),b.getZ()))&&!KingSleep.waking(b),"and comes to in the drawing-room while he sleeps on");
            h.assertFalse(King.dealable(f.data(),UUID.randomUUID()),"the House deals the country only from depth twelve");
            h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.SceneInstances.copyable(P)&&io.github.knaitoe.theoldesthouse.labyrinth.SceneInstances.party(P)==King.PARTY&&King.PARTY==4,"0.4.685: one dream to a party of four, the fifth reader in another copy of the country");
            KingBreath.leave(p);done();h.succeed();
        });
    }

    /**
     * 0.4.644, the hill and the glass table. The Queen takes the hand of the first reader to come up to her and runs on the spot with
     * them, rooted and a thing, then lets go and walks to the far side of the field, where she looks back at the peg; standing on it,
     * the reader is looked at and counted. Only a thing lifts the bottle and the cake, one of each to a reader; the bottle makes them a
     * step less and the cake a step more, too much of a thing and rooted on a thing; leaving the country takes both away.
     */
    @GameTest(template="empty",batch="king_hill",timeoutTicks=2400)
    public static void theQueenThePegAndTheGlassTable(GameTestHelper h){
        var f=place(h);var p=f.player("king_pawn",P);var q=f.player("king_pencil",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var queen=b.offset(KingSite.QUEEN);
        h.startSequence().thenExecute(()->{q.teleportTo(l,b.getX()+60.5,b.getY(),b.getZ()-4.5,0,0);p.teleportTo(l,queen.getX()+.5,b.getY(),queen.getZ()+2.5,180,0);})
        .thenWaitUntil(()->h.assertTrue(KingQueen.find(l,b)!=null&&KingQueen.state(b)==KingQueen.RUNNING,"she takes the hand of the reader who comes up to her: "+KingQueen.state(b)))
        .thenExecute(()->{
            h.assertTrue(KingQueen.holding(p,b),"she has hold of that reader");
            var own=f.own(p,P);KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")>=KingBreath.THING&&p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue()<1e-6,"held, they are a thing and get nowhere: "+own.getInt("KingState"));
        })
        .thenWaitUntil(()->h.assertTrue(KingQueen.state(b)==KingQueen.LOOKING&&f.own(p,P).getBoolean("KingQueenRan"),"she lets go and walks to the far side, and the reader has run with her: "+KingQueen.state(b)))
        .thenExecute(()->{
            var peg=b.offset(KingSite.peg(2));p.teleportTo(l,peg.getX()+.5,b.getY(),peg.getZ()+.5,0,0);
            h.assertTrue(KingQueen.onPeg(p,b,2),"standing on the peg");
        })
        .thenWaitUntil(()->h.assertTrue((f.own(p,P).getInt(KingSleep.COUNTED)&1<<2)!=0,"looked at from the far side, they are counted on the square"))
        .thenExecute(()->{
            // The glass table: a line's hand goes through; a thing lifts the bottle and the cake, once.
            KingBreath.STATES.put(q.getUUID(),KingBreath.LINE);f.click(q,P,KingSite.GLASS_TABLE);
            h.assertFalse(q.getInventory().items.stream().anyMatch(KingDraughtItem::is),"a line lifts nothing from the table");
            KingBreath.STATES.put(p.getUUID(),KingBreath.THING);f.click(p,P,KingSite.GLASS_TABLE);f.click(p,P,KingSite.GLASS_TABLE);
            long n=p.getInventory().items.stream().filter(KingDraughtItem::is).count();
            h.assertTrue(n==2,"a thing takes a bottle and a cake, and only once: "+n);
            // Drinking and eating, on filled land far from him.
            p.teleportTo(l,b.getX()-16.5,b.getY(),b.getZ()+KingSite.rankNear(4)-4.5,0,0);
            var own=f.own(p,P);KingBreath.set(l,b,KingBreath.IN+10);KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.THING,"on filled land, a thing: "+own.getInt("KingState"));
            KingBreath.swallow(p,false,l.getGameTime()+KingDraughtItem.LASTS);KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")==KingBreath.SORT,"a swallow from the bottle, a step less: "+own.getInt("KingState"));
            KingBreath.swallow(p,true,l.getGameTime()+KingDraughtItem.LASTS);KingBreath.reader(p,b,own);
            var speed=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
            h.assertTrue(own.getInt("KingState")==KingBreath.TOO_MUCH&&speed.getValue()<1e-6,"a bite of the cake on a thing, too much of one and rooted: "+own.getInt("KingState"));
            KingBreath.leave(p);KingBreath.leave(q);
            h.assertFalse(p.getInventory().items.stream().anyMatch(KingDraughtItem::is),"leaving the country takes the bottle and the cake");
            done();h.succeed();
        });
    }

    /**
     * 0.4.644, the railway. A reader who sits down in the carriage is looked at by the Guard through three glasses; under his glass a
     * thing keeps its seat (getting up puts them back in it); after the third the train takes the brook at a jump and puts them on the
     * road at the near edge of the fourth square.
     */
    @GameTest(template="empty",batch="king_train",timeoutTicks=2400)
    public static void theGuardAndTheTrain(GameTestHelper h){
        var f=place(h);var p=f.player("king_passenger",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var seat=b.offset(KingSite.SEATS[0]);
        h.startSequence().thenExecute(()->p.teleportTo(l,seat.getX()+1.5,b.getY(),seat.getZ()+.5,90,0))
        .thenWaitUntil(()->h.assertTrue(KingGuard.find(l,b)!=null,"the Guard is in the carriage"))
        .thenExecute(()->{h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(p,seat),"a carriage seat is sat in");})
        .thenWaitUntil(()->h.assertTrue(p.getUUID().equals(KingGuard.rider(b))&&KingGuard.holding(p,b),"he looks at the one who sat down"))
        .thenExecute(()->p.stopRiding())
        .thenWaitUntil(()->h.assertTrue(p.isPassenger()||!p.getUUID().equals(KingGuard.rider(b)),"under his glass, they are back in the seat"))
        .thenExecute(()->h.assertTrue(p.isPassenger(),"under his glass, a thing keeps its seat"))
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("KingRode"),"the ride runs its course"))
        .thenExecute(()->{
            var r=p.position().subtract(b.getX(),b.getY(),b.getZ());
            h.assertTrue(r.distanceTo(KingSite.RIDE_OUT)<1.5&&!p.isPassenger(),"put down on the road beyond the brook: "+r);
            KingBreath.leave(p);done();h.succeed();
        });
    }

    /** A hand on the mushroom's cap from where the reader stands (the fixture's click would move them in front of it). */
    private static void capClick(ServerPlayer p,BlockPos at){
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p,net.minecraft.world.InteractionHand.MAIN_HAND,at,new net.minecraft.world.phys.BlockHitResult(at.getCenter(),net.minecraft.core.Direction.UP,at,false)));
    }

    /**
     * 0.4.645, "Who are you?". The Caterpillar sits on the mushroom's cap and asks; the answers are what the reader is, with words gone
     * from them on the out-breath. A piece from the west side of the cap fills (or gives) a cake, from the east side a bottle. The
     * bridge past the fifth square is only drawn: a thing goes through it and is set back on the bank; less than a thing walks over.
     */
    @GameTest(template="empty",batch="king_mushroom",timeoutTicks=2400)
    public static void theCaterpillarTheMushroomAndTheDrawnBridge(GameTestHelper h){
        var f=place(h);var p=f.player("king_who",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var cap=KingSite.MUSHROOM.above();var m=b.offset(KingSite.MUSHROOM);
        h.startSequence().thenExecute(()->p.teleportTo(l,m.getX()-1.5,b.getY(),m.getZ()+.5,-90,0))
        .thenWaitUntil(()->h.assertTrue(KingCaterpillar.find(l,b)!=null,"the Caterpillar is on the mushroom"))
        .thenExecute(()->{
            var c=KingCaterpillar.find(l,b);
            h.assertTrue(c.getY()>m.getY()+1.8&&io.github.knaitoe.theoldesthouse.labyrinth.ActorSeat.of(c)!=null,"it sits on the cap: "+c.position());
            // "Who are you?": what the reader is, whole on the in-breath and with words gone on the out-breath.
            h.assertTrue(KingCaterpillar.answer(KingBreath.THING,false).equals(KingTexts.R_A_THING),"a thing says it is a thing");
            var dropped=KingCaterpillar.answer(KingBreath.THING,true);
            h.assertTrue(dropped.contains("...")&&dropped.startsWith("A")&&!dropped.equals(KingTexts.R_A_THING),"on the out-breath words drop out: "+dropped);
            KingCaterpillar.talk(p,c,f.own(p,P));KingCaterpillar.you(p);
            h.assertTrue(f.own(p,P).getBoolean("KingAsked"),"asked, and answered");
            // The mushroom: the west side more (a cake), the east side less (a bottle); going back fills them again.
            capClick(p,b.offset(cap));
            var cake=p.getInventory().items.stream().filter(KingDraughtItem::is).toList();
            h.assertTrue(cake.size()==1&&((KingDraughtItem)cake.get(0).getItem()).more(),"from the west side, a cake");
            cake.get(0).setDamageValue(2);capClick(p,b.offset(cap));
            var again=p.getInventory().items.stream().filter(KingDraughtItem::is).toList();
            h.assertTrue(again.size()==1&&again.get(0).getDamageValue()==0,"going back fills the cake again, and gives no second");
            p.teleportTo(l,m.getX()+2.5,b.getY(),m.getZ()+.5,90,0);capClick(p,b.offset(cap));
            h.assertTrue(p.getInventory().items.stream().anyMatch(i->KingDraughtItem.is(i)&&!((KingDraughtItem)i.getItem()).more()),"from the east side, a bottle");
            // The drawn bridge: no floor to a thing, a floor to anything less.
            var drawn=b.offset(-1,-1,KingSite.rankFar(5)-1);
            h.assertTrue(l.getBlockState(drawn).is(KingRegistry.DRAWN_BRIDGE.get()),"the road crosses the brook on a drawn bridge");
            KingBreath.STATES.put(p.getUUID(),KingBreath.THING);
            h.assertTrue(l.getBlockState(drawn).getCollisionShape(l,drawn,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"a drawing will not bear a thing");
            KingBreath.STATES.put(p.getUUID(),KingBreath.SORT);
            h.assertFalse(l.getBlockState(drawn).getCollisionShape(l,drawn,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"it bears a sort of thing");
            // A thing that went through is in the brook, and is set back on the near bank.
            var own=f.own(p,P);
            p.teleportTo(l,b.getX()-.5,b.getY()-1,b.getZ()+KingSite.rankFar(5)-1.5,180,0);KingBreath.reader(p,b,own);
            var at=p.position().subtract(b.getX(),b.getY(),b.getZ());
            h.assertTrue(own.getBoolean("KingFellThrough")&&at.distanceTo(KingSite.BANK)<1,"set back on the bank: "+at);
            // Less than a thing (a swallow from the bottle), standing on it: over as a drawing.
            KingBreath.swallow(p,false,l.getGameTime()+KingDraughtItem.LASTS);
            p.teleportTo(l,b.getX()-.5,b.getY(),b.getZ()+KingSite.rankFar(5)-1.5,180,0);p.setOnGround(true);KingBreath.reader(p,b,own);
            h.assertTrue(own.getInt("KingState")<KingBreath.THING&&own.getBoolean("KingDrawnCrossed"),"over the drawn bridge as less than a thing: "+own.getInt("KingState"));
            KingBreath.leave(p);done();h.succeed();
        });
    }

    /**
     * 0.4.646, the court of cards. The herald names a reader as they come on to the sixth square, and the court holds them a thing; the
     * pack's guard bears a thing and lets a sort of thing through edge-on; a held reader who gets past anyway is set back in the dock.
     * The three ways out, one reader each: the bottle (a step under what the court holds them to), the Cat (the court looks at it
     * instead), and the cards (too much of a thing says what the court is, and the pack comes down, and the King stirs). A reader who
     * comes after finds the court a pack of cards on the grass. A fresh dream stands the pack up again.
     */
    @GameTest(template="empty",batch="king_court",timeoutTicks=2400)
    public static void theCourtOfCardsAndTheCat(GameTestHelper h){
        var f=place(h);var p=f.player("king_court_bottle",P);var q=f.player("king_court_cat",P);var r=f.player("king_court_cards",P);var t=f.player("king_court_late",P);
        var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        // One record a reader, carried from step to step as a tick carries it (f.own hands out a fresh copy each time).
        var owns=new java.util.HashMap<java.util.UUID,net.minecraft.nbt.CompoundTag>();
        java.util.function.Function<ServerPlayer,net.minecraft.nbt.CompoundTag> mine=w->owns.computeIfAbsent(w.getUUID(),u->f.own(w,P));
        java.util.function.BiConsumer<ServerPlayer,double[]> at=(who,xz)->{who.teleportTo(l,b.getX()+xz[0],b.getY(),b.getZ()+xz[1],180,0);who.setOnGround(true);
            // Twice, as two ticks: what the court does on a step (the summons) counts in the state from the next.
            KingBreath.reader(who,b,mine.apply(who));KingBreath.reader(who,b,mine.apply(who));};
        double[] onSquare={.5,-121.5},past={.5,-134.6},far={-30.5,-60.5};
        h.startSequence().thenExecute(()->{for(var who:new ServerPlayer[]{p,q,r,t})at.accept(who,far);})
        .thenWaitUntil(()->{for(var who:new ServerPlayer[]{p,q,r,t})KingBreath.reader(who,b,mine.apply(who));
            h.assertTrue(KingCourt.find(l,b,KingCourt.KING)!=null&&KingCourt.find(l,b,KingCourt.QUEEN)!=null&&KingCourt.find(l,b,KingCourt.HERALD)!=null&&KingCourt.find(l,b,KingCourt.CAT)!=null,"the court, the herald and the Cat are in their places");})
        .thenExecute(()->{
            // The summons: on to the square, named, and a thing while the court attends.
            at.accept(p,onSquare);var own=mine.apply(p);
            h.assertTrue(own.getBoolean("KingSummoned")&&KingCourt.holding(p,b,own)&&own.getInt("KingState")>=KingBreath.THING,"named by the herald and held a thing: "+own.getInt("KingState")+" summoned "+own.getBoolean("KingSummoned")+" held "+KingCourt.holding(p,b,own)+" at "+p.position().subtract(b.getX(),b.getY(),b.getZ())+" rank "+KingSite.rank((int)Math.floor(p.getZ()-b.getZ())));
            // The guard: a wall to a thing, nothing to a sort of thing.
            var guard=b.offset(0,0,KingSite.GUARD_ROW);
            h.assertTrue(KingCardBlock.standing(l.getBlockState(guard)),"the pack's guard stands across the road");
            KingBreath.STATES.put(p.getUUID(),KingBreath.THING);
            h.assertFalse(l.getBlockState(guard).getCollisionShape(l,guard,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"a thing cannot get between the guard");
            KingBreath.STATES.put(p.getUUID(),KingBreath.SORT);
            h.assertTrue(l.getBlockState(guard).getCollisionShape(l,guard,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"a sort of thing goes between them edge-on");
            // Past the guard by no way at all: set back in the dock.
            at.accept(p,past);
            var rel=p.position().subtract(b.getX(),b.getY(),b.getZ());
            h.assertTrue(rel.distanceTo(KingSite.DOCK)<1&&own.getInt("KingCourtWay")==0,"the court has not finished with them: "+rel);
            // The bottle: a step under what the court holds them to, and out.
            KingBreath.swallow(p,false,l.getGameTime()+KingDraughtItem.LASTS);
            at.accept(p,new double[]{KingSite.DOCK.x,KingSite.DOCK.z});
            h.assertTrue(own.getInt("KingState")==KingBreath.SORT,"held a thing, a swallow makes them a sort of thing: "+own.getInt("KingState"));
            at.accept(p,past);
            h.assertTrue(own.getInt("KingCourtWay")==KingCourt.BY_BOTTLE&&!KingCourt.holding(p,b,own),"out by the bottle: "+own.getInt("KingCourtWay"));
            KingBreath.leave(p);
            // The Cat: called, it goes over the court, and nobody is held while they look at it.
            at.accept(q,onSquare);
            h.assertTrue(KingCourt.holding(q,b,mine.apply(q)),"the second reader is named and held");
            KingCourt.call(q);
            h.assertTrue(KingCourt.attendingToCat(l,b)&&!KingCourt.holding(q,b,mine.apply(q)),"the court looks at the Cat and holds nobody");
        })
        .thenWaitUntil(()->{KingBreath.reader(q,b,mine.apply(q));var cat=KingCourt.find(l,b,KingCourt.CAT);
            h.assertTrue(cat!=null&&cat.position().subtract(b.getX(),b.getY(),b.getZ()).distanceTo(KingSite.CAT_OVER)<.5&&!cat.isInvisible(),"the Cat's head is over the court, faded there and seen again");
            var queen=KingCourt.find(l,b,KingCourt.QUEEN);h.assertTrue(queen!=null&&queen.gesture()==KingCourt.LOOKING_UP,"the court looks up at it");})
        .thenExecute(()->{
            at.accept(q,past);
            h.assertTrue(mine.apply(q).getInt("KingCourtWay")==KingCourt.BY_CAT,"out while they argued over the Cat: "+mine.apply(q).getInt("KingCourtWay"));
            KingBreath.leave(q);KingCourt.forgetCat(b);
            // The cards: too much of a thing (the cake) says what the court is, the pack comes down, and the King stirs once.
            at.accept(r,onSquare);var own=mine.apply(r);
            KingBreath.swallow(r,true,l.getGameTime()+KingDraughtItem.LASTS);at.accept(r,new double[]{KingSite.DOCK.x,KingSite.DOCK.z});
            h.assertTrue(own.getInt("KingState")==KingBreath.TOO_MUCH,"held a thing, a bite makes them too much of one: "+own.getInt("KingState"));
            int stirs=KingSleep.stirs(b);
            KingCourt.pack(r);
            var guard=b.offset(0,0,KingSite.GUARD_ROW);
            h.assertTrue(KingCardBlock.is(l.getBlockState(guard))&&!KingCardBlock.standing(l.getBlockState(guard)),"the guard lies flat in the grass");
            // 0.4.685: gone from sight in the puff as the cards land, and cleared away a moment later.
            java.util.function.Predicate<io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor> gone=a->a==null||a.isInvisible();
            h.assertTrue(gone.test(KingCourt.find(l,b,KingCourt.KING))&&gone.test(KingCourt.find(l,b,KingCourt.QUEEN))&&gone.test(KingCourt.find(l,b,KingCourt.HERALD)),"the court has come down as cards");
            var king=l.getBlockState(b.offset(KingSite.COURT_KING));
            h.assertTrue(KingCardBlock.is(king)&&king.getValue(KingCardBlock.FACE)==KingCardBlock.KING&&king.getValue(KingCardBlock.FALLEN),"the King of Hearts is a card where he stood");
            h.assertTrue(KingSleep.stirs(b)==stirs+1,"the King stirred once, a long way off: "+KingSleep.stirs(b));
            KingBreath.swallow(r,false,l.getGameTime());at.accept(r,past);
            h.assertTrue(own.getInt("KingCourtWay")==KingCourt.BY_CARDS,"out by saying what the court was: "+own.getInt("KingCourtWay"));
            // A reader who comes after is named by nobody, and finds a pack of cards on the grass.
            at.accept(t,onSquare);
            h.assertFalse(mine.apply(t).getBoolean("KingSummoned"),"no herald is left to name the late reader");
            at.accept(t,past);
            h.assertTrue(mine.apply(t).getInt("KingCourtWay")==KingCourt.ALREADY_CARDS,"the late reader found the cards on the grass");
            // The accounts say which way each went.
            h.assertTrue(pages(KingTexts.account("p",mine.apply(p))).contains("edge-on")&&pages(KingTexts.account("r",own)).contains("pack of cards"),"the accounts say which way each left the court");
            // A fresh dream stands the pack up again (on its first tick).
            KingSleep.forget(b);
        })
        .thenWaitUntil(()->{KingBreath.reader(r,b,mine.apply(r));
            h.assertTrue(KingCardBlock.standing(l.getBlockState(b.offset(0,0,KingSite.GUARD_ROW))),"a fresh dream stands the pack up again");})
        .thenExecute(()->{for(var who:new ServerPlayer[]{r,t})KingBreath.leave(who);done();h.succeed();});
    }
    /** 0.4.850: the Cat in its tree, seen, where KingSite puts it. */
    private static void catInItsTree(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        var l=f.level(P);var b=f.base(P);KingBreath.reader(p,b,f.own(p,P));var cat=KingCourt.find(l,b,KingCourt.CAT);
        h.assertTrue(cat!=null&&!cat.isInvisible()&&cat.position().subtract(b.getX(),b.getY(),b.getZ()).distanceTo(KingSite.CAT_IN_TREE)<.1,"the Cat is in its tree: "+(cat==null?"nowhere":cat.position().subtract(b.getX(),b.getY(),b.getZ())));
    }
    /** 0.4.850: the spots on the sixth square, walked to from the road through the gap in the hedge, from which the Cat's face is pointed at as the game points. */
    private static List<Vec3> pointsAtTheCat(LiteraryTests.Fixture f,ServerPlayer p){
        var l=f.level(P);var b=f.base(P);var cat=KingCourt.find(l,b,KingCourt.CAT);var face=cat.getEyePosition();var from=new java.util.ArrayList<Vec3>();
        for(var spot:OnFoot.from(l,net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(b.offset(-8,-2,-132),b.offset(24,9,-118)),b.offset(0,0,-121)).reached()){
            var eye=new Vec3(spot.x()+.5,spot.y()+p.getEyeHeight(Pose.STANDING),spot.z()+.5);
            var hit=cat.getBoundingBox().clip(eye,eye.add(face.subtract(eye).normalize().scale(p.entityInteractionRange())));
            if(hit.isPresent()&&l.clip(new net.minecraft.world.level.ClipContext(eye,hit.get(),net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()==net.minecraft.world.phys.HitResult.Type.MISS)from.add(new Vec3(eye.x,spot.y(),eye.z));
        }
        return from;
    }
    /**
     * 0.4.850: the Cat's way out of the court begins with a hand on the Cat, and since 0.4.685 it had sat on a bough six blocks up, past anybody's
     * reach. From the lawn around its tree its face can be pointed at; a hand on it is answered, and asked to, it goes over the court.
     */
    @GameTest(template="empty",batch="king_cat_hand",timeoutTicks=2400)
    public static void theCatInItsTreeCanBeSpokenTo(GameTestHelper h){
        var f=place(h);var p=f.player("king_cat_hand",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        h.startSequence().thenExecute(()->f.at(p,P,12.5,0,-126.5)).thenWaitUntil(()->catInItsTree(h,f,p)).thenExecute(()->{
            var from=pointsAtTheCat(f,p);
            h.assertTrue(from.size()>=8,"the Cat's face can be pointed at from the lawn: from "+from.size()+" spots");
            var cat=KingCourt.find(l,b,KingCourt.CAT);var at=from.get(0);
            p.teleportTo(l,at.x,at.y,at.z,Set.of(),90,0);p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,cat.getEyePosition());
            p.interactOn(cat,net.minecraft.world.InteractionHand.MAIN_HAND);
            h.assertTrue(Talk.replies(p).contains(KingTexts.R_COME)&&Talk.choose(p,KingTexts.R_COME)&&KingCourt.attendingToCat(l,b),"a hand on the Cat is answered, and asked to, it goes over the court: "+Talk.replies(p));
            KingCourt.forgetCat(b);KingBreath.leave(p);done();h.succeed();
        });
    }
    /** 0.4.850: a country built before has the Cat up on the canopy's edge and no low bough: the bough is laid while somebody is there, and the Cat comes down to it. */
    @GameTest(template="empty",batch="king_cat_before",timeoutTicks=2400)
    public static void aCountryBuiltBeforeHasItsCatBroughtDown(GameTestHelper h){
        var f=place(h);var p=f.player("king_cat_before",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        h.startSequence().thenExecute(()->f.at(p,P,12.5,0,-126.5)).thenWaitUntil(()->catInItsTree(h,f,p)).thenExecute(()->{
            for(int x=16;x<=17;x++)for(int y=0;y<4;y++)l.setBlock(b.offset(x,y,-127),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),2);
            KingCourt.find(l,b,KingCourt.CAT).moveTo(b.getX()+16.5,b.getY()+6,b.getZ()-126.5,90,0);
        }).thenWaitUntil(()->catInItsTree(h,f,p)).thenExecute(()->{
            for(var at:KingSite.catBough())h.assertTrue(KingRegistry.isCountry(l.getBlockState(b.offset(at))),"the Cat's low bough is laid at "+at.toShortString());
            h.assertTrue(pointsAtTheCat(f,p).size()>=8,"the Cat's face can be pointed at from the lawn: from "+pointsAtTheCat(f,p).size()+" spots");
            KingBreath.leave(p);done();h.succeed();
        });
    }
    /**
     * 0.4.647, the forest on the seventh square. The Knight waits on his horse by the peg, a drawing until he is looked at; looked at,
     * he fills in and looks back, and that look counts. On the peg a reader he looks at is a sort of thing, and a bite of cake makes
     * them a thing there, and counted. Let alone, he thins and falls off his horse into the path, and lies there until somebody looks
     * at him long enough to get him up. He sings if asked, and a reader who has heard him sings it afterwards, crouching still; he keeps
     * a cake for a reader who has none. At the last brook he asks to be watched to the turn: watched the whole way he goes round it
     * filled in; let go, he is a drawing before he gets there. The accounts say which.
     */
    @GameTest(template="empty",batch="king_forest",timeoutTicks=2400)
    public static void theKnightTheForestAndTheTurn(GameTestHelper h){
        var f=place(h);var p=f.player("king_forest_rider",P);var q=f.player("king_forest_walker",P);
        var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var owns=new java.util.HashMap<java.util.UUID,net.minecraft.nbt.CompoundTag>();
        java.util.function.Function<ServerPlayer,net.minecraft.nbt.CompoundTag> mine=w->owns.computeIfAbsent(w.getUUID(),u->f.own(w,P));
        java.util.function.BiConsumer<ServerPlayer,double[]> at=(who,xz)->{who.teleportTo(l,b.getX()+xz[0],b.getY(),b.getZ()+xz[1],180,0);who.setOnGround(true);};
        Runnable tick=()->{for(var who:new ServerPlayer[]{p,q})KingBreath.reader(who,b,mine.apply(who));};
        java.util.function.BiConsumer<ServerPlayer,LiteraryActor> look=(who,k)->who.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,k.getBoundingBox().getCenter());
        java.util.function.Consumer<ServerPlayer> away=who->who.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,new net.minecraft.world.phys.Vec3(b.getX()-60,who.getEyeY(),who.getZ()));
        var peg=KingSite.peg(7);double[] onPeg={peg.getX()+.5,peg.getZ()+.5},far={-30.5,-60.5},brook={.5,KingSite.TURN_Z+.2};
        h.startSequence().thenExecute(()->{at.accept(q,far);at.accept(p,onPeg);away.accept(p);})
        .thenWaitUntil(()->{tick.run();h.assertTrue(KingForest.find(l,b)!=null,"the Knight is waiting on the seventh square");})
        .thenExecute(()->{
            var k=KingForest.find(l,b);
            h.assertTrue(!KingForest.filled(k)&&!KingForest.fallen(k),"nobody looking: a drawing, on his horse");
            // 0.4.654: his gesture is three bits of his own; filled in and riding (5) was taken for the crawl and drew him on all fours,
            // a third of him shorter. None of the eight is the crawl or the plain reach, and he keeps his height in all of them.
            int was=k.gesture();
            for(int g=0;g<8;g++){k.gesture(g);
                h.assertTrue(!k.crawling()&&!k.reaching()&&k.getBbHeight()>1.5F,"the Knight's gesture "+g+" is his own: crawling "+k.crawling()+", reaching "+k.reaching()+", "+k.getBbHeight()+" high");}
            k.gesture(was);
            // Looked at, he fills in and looks back; on the peg that makes a line a sort of thing, which the peg does not count here.
            look.accept(p,k);tick.run();
        })
        .thenWaitUntil(()->{var k=KingForest.find(l,b);look.accept(p,k);tick.run();
            h.assertTrue(KingForest.filled(k)&&KingBreath.lookedAtByTheDream(p,b),"looked at, he fills in and looks back: filled "+KingForest.filled(k));})
        .thenExecute(()->{
            var own=mine.apply(p);var k=KingForest.find(l,b);look.accept(p,k);tick.run();
            h.assertTrue(own.getInt("KingState")==KingBreath.SORT&&(own.getInt(KingSleep.COUNTED)&1<<7)==0,"a line he looks at is a sort of thing, and not counted: "+own.getInt("KingState"));
            // A bite of cake does the rest.
            KingBreath.swallow(p,true,l.getGameTime()+KingDraughtItem.LASTS);look.accept(p,k);tick.run();
            h.assertTrue(own.getInt("KingState")==KingBreath.THING&&(own.getInt(KingSleep.COUNTED)&1<<7)!=0,"looked at and fed, a thing, and counted: "+own.getInt("KingState"));
            KingBreath.swallow(p,true,l.getGameTime());away.accept(p);
        })
        // Let alone, he thins and comes off his horse.
        .thenWaitUntil(()->{away.accept(p);tick.run();var k=KingForest.find(l,b);h.assertTrue(k!=null&&KingForest.fallen(k)&&!KingForest.filled(k),"left unwatched, he falls off as a drawing");})
        .thenExecute(()->{tick.run();h.assertTrue(mine.apply(p).getBoolean(KingForest.FELL)&&KingForest.falls(b)==1,"the reader saw him fall: "+KingForest.falls(b));})
        // Looked at long enough, he gets up.
        .thenWaitUntil(()->{var k=KingForest.find(l,b);look.accept(p,k);tick.run();h.assertTrue(!KingForest.fallen(k),"looked at long enough, he gets up");})
        .thenExecute(()->{
            tick.run();h.assertTrue(mine.apply(p).getBoolean(KingForest.RAISED),"the reader got him up");
            // His song, and a cake from his saddle.
            KingForest.sing(p);
            h.assertTrue(f.own(p,P).getBoolean(KingForest.SONG),"asked, he sings, and the reader has it");
            p.getInventory().items.removeIf(KingDraughtItem::is);
            KingForest.cake(p);
            h.assertTrue(p.getInventory().items.stream().anyMatch(st->st.getItem() instanceof KingDraughtItem d&&d.more())&&f.own(p,P).getBoolean(KingForest.KNIGHT_CAKE),"he gives a cake to a reader who has none");
            // Crouching still, a reader who has heard it sings it; beside the King, it settles him by four stirs.
            KingSleep.stir(l,b,null,null,2);
            h.assertTrue(KingSleep.stirs(b)==2&&KingSleep.level(b)==1,"stirred twice, he sleeps a depth lighter");
            at.accept(p,new double[]{KingSite.KING.getX()+1.5,KingSite.KING.getZ()+.5});
            mine.apply(p).putBoolean(KingForest.SONG,true);
        })
        // 0.4.648: crouching still a little over half a second of game time, however often their own part comes.
        .thenWaitUntil(()->{var own=mine.apply(p);p.setShiftKeyDown(true);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);KingBreath.reader(p,b,own);
            h.assertTrue(own.getBoolean("KingSang"),"crouching still beside him, the reader sings his song");})
        .thenExecute(()->{
            var own=mine.apply(p);p.setShiftKeyDown(false);
            h.assertTrue(own.getBoolean(KingForest.SANG_TO_HIM),"sung beside him, it settles him");
            h.assertTrue(KingSleep.stirs(b)==0&&KingSleep.level(b)==0,"the song settles him: "+KingSleep.stirs(b));
            // On to the last brook, keeping an eye on him.
            at.accept(p,brook);
        })
        .thenWaitUntil(()->{var k=KingForest.find(l,b);look.accept(p,k);tick.run();h.assertTrue(KingForest.asked(b),"at the last brook he asks to be watched to the turn");})
        .thenWaitUntil(()->{var k=KingForest.find(l,b);if(k!=null)look.accept(p,k);tick.run();h.assertTrue(KingForest.gone(b),"watched, he rides out round the turn");})
        .thenExecute(()->{
            tick.run();var own=mine.apply(p);
            h.assertTrue(own.getInt(KingForest.TURN)==KingForest.WATCHED&&KingForest.find(l,b)==null,"the reader watched him round the turn: "+own.getInt(KingForest.TURN));
            h.assertTrue(pages(KingTexts.account("p",own)).contains("went round it filled in"),"the account says so");
            // A fresh dream: the second reader goes on without watching him.
            KingBreath.leave(p);at.accept(p,far);KingSleep.forget(b);at.accept(q,onPeg);
        })
        .thenWaitUntil(()->{tick.run();var k=KingForest.find(l,b);h.assertTrue(k!=null,"a fresh dream has him back at the peg");})
        .thenExecute(()->{var k=KingForest.find(l,b);k.moveTo(b.getX()+KingSite.KNIGHT_LANE,b.getY(),b.getZ()+KingSite.TURN_Z+3,180,0);at.accept(q,brook);})
        .thenWaitUntil(()->{var k=KingForest.find(l,b);look.accept(q,k);tick.run();h.assertTrue(KingForest.asked(b),"he asks the second reader");})
        .thenWaitUntil(()->{away.accept(q);tick.run();h.assertTrue(KingForest.gone(b),"let go, he rides out anyway");})
        .thenExecute(()->{
            tick.run();var own=mine.apply(q);
            h.assertTrue(own.getInt(KingForest.TURN)==KingForest.WENT_ON,"the second reader went on: "+own.getInt(KingForest.TURN));
            h.assertTrue(pages(KingTexts.account("q",own)).contains("a drawing before he got there"),"the account says he was a drawing before the turn");
            for(var who:new ServerPlayer[]{p,q})KingBreath.leave(who);done();h.succeed();
        });
    }
    /**
     * 0.4.648, the feast and the crown. On the eighth square the feast is laid as a drawing and its guests are pencilled in their chairs.
     * A guest looked at for a second is introduced: they fill in, and look back. A look at the table fills the table in. Counted on the
     * peg at its head while a guest looks at them, a reader is crowned: the crown is real, on their head and their own, and what they
     * wore there goes into their pack. Crowned, they are never less than a sort of thing, the eight lines are told once, no hedge stops
     * them, and beside him they are in check: from the second in-breath each one stirs him. The crown off, the Knight's song sung beside
     * him settles him all the way, and walking off the board leaves him his sleep. A reader still in check when the stirs wake him stood
     * there until he woke.
     */
    @GameTest(template="empty",batch="king_feast",timeoutTicks=3000)
    public static void theFeastTheCrownAndCheck(GameTestHelper h){
        var f=place(h);var p=f.player("king_feast_queen",P);var q=f.player("king_feast_stander",P);
        var l=f.level(P);var b=f.base(P);KingSleep.forget(b);
        var owns=new java.util.HashMap<java.util.UUID,net.minecraft.nbt.CompoundTag>();
        java.util.function.Function<ServerPlayer,net.minecraft.nbt.CompoundTag> mine=w->owns.computeIfAbsent(w.getUUID(),u->f.own(w,P));
        java.util.function.BiConsumer<ServerPlayer,double[]> at=(who,xz)->{who.teleportTo(l,b.getX()+xz[0],b.getY(),b.getZ()+xz[1],180,0);who.setDeltaMovement(Vec3.ZERO);who.setOnGround(true);};
        Runnable tick=()->{for(var who:new ServerPlayer[]{p,q})KingBreath.reader(who,b,mine.apply(who));};
        java.util.function.BiConsumer<ServerPlayer,Vec3> look=(who,v)->who.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,v);
        var guestChair=KingSite.FEAST_CHAIRS[2];var tableCell=new BlockPos(0,0,KingSite.FEAST_NEAR);
        java.util.function.IntFunction<Integer> stage=i->{var st=l.getBlockState(b.offset(i<0?tableCell:KingSite.FEAST_CHAIRS[i]));return KingBlock.feast(st)?st.getValue(KingBlock.STAGE):-1;};
        var helmet=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET);
        h.startSequence().thenExecute(()->{
            at.accept(q,new double[]{-30.5,-60.5});at.accept(p,new double[]{-4.5,guestChair.getZ()+.5});
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,helmet.copy());
        })
        .thenWaitUntil(()->{tick.run();var g=KingFeast.find(l,b,KingFeast.HEARTS_KING);
            h.assertTrue(g!=null&&!KingFeast.filled(g)&&stage.apply(2)==0&&stage.apply(-1)==0,"the feast is laid as a drawing, the King of Hearts pencilled in his chair");})
        // A second's look introduces him: he fills in, and his chair with him.
        .thenWaitUntil(()->{var g=KingFeast.find(l,b,KingFeast.HEARTS_KING);look.accept(p,g.getBoundingBox().getCenter());tick.run();
            h.assertTrue((KingFeast.introduced(b)&1<<2)!=0,"looked at a second, he is introduced: "+KingFeast.introduced(b));})
        .thenWaitUntil(()->{tick.run();var g=KingFeast.find(l,b,KingFeast.HEARTS_KING);
            h.assertTrue(KingFeast.filled(g)&&stage.apply(2)==1,"he fills in in his chair: fade "+g.fade()+", chair "+stage.apply(2));})
        .thenExecute(()->{
            var own=mine.apply(p);
            h.assertTrue(own.getBoolean(KingFeast.SAT_DOWN)&&own.getInt(KingFeast.INTRODUCED)==1,"the reader introduced him: "+own.getInt(KingFeast.INTRODUCED));
            // The table, from beside its foot.
            at.accept(p,new double[]{.5,KingSite.FEAST_NEAR+1.7});
        })
        .thenWaitUntil(()->{look.accept(p,Vec3.atLowerCornerOf(b.offset(tableCell)).add(.5,.88,.3));tick.run();
            h.assertTrue((KingFeast.introduced(b)&1<<KingFeast.TABLE)!=0,"a look at the table introduces it: "+p.pick(24,1,false).getLocation().subtract(Vec3.atLowerCornerOf(b)));})
        .thenWaitUntil(()->{tick.run();h.assertTrue(stage.apply(-1)==1,"the table fills in");})
        // On the peg at the head of the table, with the King of Hearts looking at them: counted, and crowned.
        .thenExecute(()->{var peg=KingSite.peg(KingSite.RANKS);at.accept(p,new double[]{peg.getX()+.5,peg.getZ()+.5});})
        .thenWaitUntil(()->{tick.run();h.assertTrue(KingCrownItem.crowned(p),"counted at the head of the table, a crown comes down: state "+mine.apply(p).getInt("KingState"));})
        .thenExecute(()->{
            var own=mine.apply(p);var worn=p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
            h.assertTrue(own.getBoolean(KingFeast.CROWNED)&&p.getUUID().equals(KingCrownItem.owner(worn)),"the crown is on their head, and their own");
            h.assertTrue(p.getInventory().items.stream().anyMatch(st->st.is(net.minecraft.world.item.Items.LEATHER_HELMET)),"what they wore there went into their pack");
            h.assertFalse(KingCrownItem.crowned(q),"another reader is not crowned by it");
            // 0.4.648 (the owner): the Queen names them by the presentation the House has read, and only when it is settled.
            h.assertTrue(KingTexts.queenCrowned(p).contains("Now you're crowned, and the crowned")&&KingTexts.linesHint(p).contains("stops anybody crowned"),"unread, a reader is only crowned: "+KingTexts.queenCrowned(p));
            HouseRead.signal(p,HouseRead.Trait.SELF,"FEM",false);
            h.assertTrue(KingTexts.queenCrowned(p).contains("Now you're crowned, and the crowned"),"an unsettled read is still only crowned");
            HouseRead.signal(p,HouseRead.Trait.SELF,"FEM",true);
            h.assertTrue(KingTexts.queenCrowned(p).contains("Now you're a queen")&&KingTexts.linesHint(p).contains("stops a queen"),"read as a woman, a queen: "+KingTexts.queenCrowned(p));
            HouseRead.restart(q,HouseRead.Trait.SELF,"MASC");HouseRead.signal(q,HouseRead.Trait.SELF,"MASC",false);HouseRead.signal(q,HouseRead.Trait.SELF,"MASC",true);
            h.assertTrue(KingTexts.queenCrowned(q).contains("Now you're a king")&&KingTexts.linesHint(q).contains("stops a king crowned here"),"read as a man, a king: "+KingTexts.queenCrowned(q));
            // Off the peg and looked at by nobody, a crowned reader is still a sort of thing, and is told of the lines once.
            at.accept(p,new double[]{-20.5,KingSite.FEAST_NEAR-.5});tick.run();
            h.assertTrue(own.getBoolean("KingLinesSeen")&&own.getInt("KingState")>=KingBreath.SORT,"crowned: told of the lines, and a sort of thing at least: "+own.getInt("KingState"));
            // Beside him: in check, too much of a thing, and no hedge stops them.
            beside(p,l,b);tick.run();
            h.assertTrue(own.getBoolean(KingSleep.CHECKED)&&own.getInt("KingState")==KingBreath.TOO_MUCH,"crowned beside him: check, and too much of a thing: "+own.getInt("KingState"));
            var hedge=b.offset(KingSite.COUNTRY,0,-40);var st=l.getBlockState(hedge);
            h.assertTrue(st.getCollisionShape(l,hedge,net.minecraft.world.phys.shapes.CollisionContext.of(p)).isEmpty(),"no hedge stops a queen");
        })
        // From the second in-breath on, each in-breath stirs him.
        .thenWaitUntil(()->{beside(p,l,b);tick.run();h.assertTrue(KingSleep.stirs(b)>=1,"in check, an in-breath stirs him: "+KingSleep.stirs(b)+" at cycle "+KingBreath.cycle(b));})
        .thenExecute(()->{
            // The crown off: only a thing again, the crown kept.
            var crown=p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,net.minecraft.world.item.ItemStack.EMPTY);p.getInventory().add(crown);
            tick.run();var own=mine.apply(p);
            h.assertTrue(own.getBoolean(KingSleep.UNCROWNED)&&KingCrownItem.has(p)&&!KingCrownItem.crowned(p),"the crown off and carried");
            at.accept(p,new double[]{KingSite.KING.getX()+1.5,KingSite.KING.getZ()+.5});own.putBoolean(KingForest.SONG,true);
        })
        // The crown off and the Knight's song sung beside him: he settles all the way.
        .thenWaitUntil(()->{var own=mine.apply(p);p.setShiftKeyDown(true);p.setDeltaMovement(Vec3.ZERO);KingBreath.reader(p,b,own);
            h.assertTrue(own.getBoolean(KingSleep.LAST_SONG),"the crown off, the reader sings him the Knight's song");})
        .thenExecute(()->{
            p.setShiftKeyDown(false);
            h.assertTrue(KingSleep.level(b)==KingSleep.FULL&&KingSleep.stirs(b)==0,"he settles all the way: level "+KingSleep.level(b));
            // Off the board with the crown off: they leave him his sleep (having heard the brothers, as the walking-off case has them).
            mine.apply(p).putBoolean(KingSleep.HEARD,true);
            p.teleportTo(l,b.getX()+KingSite.COUNTRY+6.5,b.getY(),b.getZ()-40.5,0,0);KingBreath.reader(p,b,mine.apply(p));
            var own=mine.apply(p);
            h.assertTrue(own.getBoolean("Ready")&&"left_him_his_sleep".equals(own.getString(KingSleep.ENDING)),"walked off with the crown off, they leave him his sleep");
            var account=pages(KingTexts.account("p",own));
            h.assertTrue(account.contains("a crown came down on me")&&account.contains("sang him the Knight's song")&&account.contains("I left him his sleep."),"the account has the feast, the crown and the song: "+account);
            // A second reader, crowned, in check beside him when he wakes.
            q.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,KingCrownItem.of(q.getUUID()));beside(q,l,b);
        })
        .thenWaitUntil(()->{beside(q,l,b);tick.run();h.assertTrue(mine.apply(q).getBoolean(KingSleep.CHECKED),"the second reader is in check");})
        .thenExecute(()->{KingSleep.stir(l,b,null,null,KingSleep.WAKE_AT);h.assertTrue(KingSleep.waking(b),"six stirs wake him");})
        .thenWaitUntil(()->{tick.run();var own=mine.apply(q);
            h.assertTrue(own.getBoolean("Ready")&&"stood_until_he_woke".equals(own.getString(KingSleep.ENDING)),"in check when he woke, they stood there until he woke: "+own.getString(KingSleep.ENDING));})
        .thenExecute(()->{
            h.assertTrue(pages(KingTexts.account("q",mine.apply(q))).contains("I stood there crowned until his breathing woke him"),"the account says so");
            for(var who:new ServerPlayer[]{p,q})KingBreath.leave(who);done();h.succeed();
        });
    }
    // ------------------------------------------------------------------------------------------------ 0.4.649, part 9: afterwards
    private static void into(ServerPlayer who,ServerLevel l,BlockPos b,double x,double z){who.teleportTo(l,b.getX()+x,b.getY(),b.getZ()+z,180,0);who.setDeltaMovement(Vec3.ZERO);who.setOnGround(true);}
    private static void ended(LiteraryTests.Fixture f,ServerPlayer who,String how){
        var own=f.own(who,P);own.putString(KingSleep.ENDING,how);own.putBoolean("Ready",true);own.putBoolean("Completed",true);
        own.putInt(KingAfter.ENDED_ON,own.getInt("Visit"));own.putInt("Visit",own.getInt("Visit")+1);LiteraryVignettes.save(f.data(),who.getUUID(),P,own);
    }
    private static void turn(LiteraryTests.Fixture f,BlockPos b,ServerPlayer... readers){
        for(var who:readers){var own=f.own(who,P);KingBreath.reader(who,b,own);LiteraryVignettes.save(f.data(),who.getUUID(),P,own);}
    }
    private static boolean filledGround(ServerLevel l,BlockPos at){var st=l.getBlockState(at);return KingRegistry.isCountry(st)&&!KingRegistry.ruled(st);}

    /**
     * 0.4.649, the country come back to after he woke. A reader whose ending woke him, back in it alone on a later visit, finds all of
     * it ruled, to the top of his own tree; nothing breathing; nobody under the tree and none of the dream's people; his night-cap hung
     * under a bough. They are a thing in the house and a line everywhere on the country, beside where he lay too. It counts as a return
     * once and says what is there; a hand on the night-cap says what it is. A reader who has had no ending coming into it makes it a
     * dream again for both, and when they have gone it is as it was. The Witness line and the leaf follow the ending.
     */
    @GameTest(template="empty",batch="king_after_woke",timeoutTicks=2400)
    public static void theCountryComeBackToAfterHeWoke(GameTestHelper h){
        var f=place(h);var p=f.player("king_back_woke",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);KingKeepsake.forget();
        var ground=b.offset(KingSite.KING).below();var treeTop=b.offset(KingSite.TREE).above(9);
        int[] breath={0};ServerPlayer[] other={null};
        h.startSequence().thenExecute(()->into(p,l,b,KingSite.COME_TO.x,KingSite.COME_TO.z))
        .thenWaitUntil(()->{turn(f,b,p);
            h.assertTrue(King.find(l,b)!=null&&KingBrothers.find(l,b,KingBrothers.DUM)!=null&&KingAfter.of(b)==KingAfter.NONE&&filledGround(l,ground)&&l.getBlockState(treeTop).is(KingRegistry.material("bough")),
                "first a dream: he is asleep under his tree, the brothers in the wood, his square and his tree filled: "+l.getBlockState(ground)+" "+l.getBlockState(treeTop));})
        .thenExecute(()->{
            h.assertTrue(Aftermath.PLACES.contains(P)&&KingAfter.left(f.own(p,P))==KingAfter.NONE&&KingTexts.leftHim(f.own(p,P)).isEmpty(),"the country is among the rooms that come back; a reader with no ending has left him neither way");
            ended(f,p,"said_his_whole_name");
        })
        .thenWaitUntil(()->{turn(f,b,p);h.assertTrue(KingAfter.of(b)==KingAfter.WOKE,"alone in it with their ending had, the country stands as what the waking left: "+KingAfter.of(b));})
        .thenExecute(()->{
            h.assertTrue(KingSleep.level(b)==KingSleep.AWAKE&&KingBreath.shownLevel(b)==KingSleep.AWAKE&&KingSleep.silent(b)&&!KingSleep.waking(b),"all of it is ruled, and nothing in it breathes: level "+KingSleep.level(b)+" shown "+KingBreath.shownLevel(b));
            h.assertTrue(KingRegistry.ruled(l.getBlockState(ground))&&l.getBlockState(treeTop).is(KingRegistry.material("bough_ruled")),"his own square is ruled, and his tree to its top: "+l.getBlockState(ground)+" "+l.getBlockState(treeTop));
            h.assertTrue(King.find(l,b)==null&&KingBrothers.find(l,b,KingBrothers.DUM)==null&&KingBrothers.find(l,b,KingBrothers.DEE)==null&&KingFeast.find(l,b,KingFeast.HEARTS_KING)==null,
                "nobody is under the tree, and none of the dream's people are in it");
            var cap=KingAfter.capAt(l,b);
            h.assertTrue(cap!=null&&l.getBlockState(cap.above()).is(KingRegistry.material("bough_ruled"))&&cap.getY()-b.getY()==KingAfter.CAP_Y,"his night-cap hangs under a bough of his tree: "+cap);
            breath[0]=KingBreath.phase(b);
        })
        .thenExecuteFor(30,()->turn(f,b,p))
        .thenExecute(()->{
            h.assertTrue(KingBreath.phase(b)==breath[0],"the breath does not go on: "+breath[0]+" then "+KingBreath.phase(b));
            h.assertTrue(KingBreath.of(p)==KingBreath.THING,"in the house the reader is a thing: "+KingBreath.of(p));
            into(p,l,b,.5,KingSite.NEAR-2);turn(f,b,p);
            h.assertTrue(KingBreath.of(p)==KingBreath.LINE,"on the first square, a line: "+KingBreath.of(p));
            beside(p,l,b);p.setOnGround(true);turn(f,b,p);
            h.assertTrue(KingBreath.of(p)==KingBreath.LINE&&KingSleep.stirs(b)==0,"and a line beside where he lay: "+KingBreath.of(p));
            var said=told(p);var own=f.own(p,P);
            h.assertTrue(Aftermath.returns(f.data(),p.getUUID(),P)==1&&own.getBoolean(KingAfter.SEEN)&&said.contains(KingTexts.AFTER_WOKE),"it counts as one return, and says what is there: "+Aftermath.returns(f.data(),p.getUUID(),P)+" "+said);
            var capRel=KingAfter.capAt(l,b).subtract(b);
            h.assertTrue(King.click(p,b,capRel,own)&&told(p).contains(KingTexts.NIGHTCAP),"a hand on the night-cap says what it is");
            h.assertTrue(KingTexts.witness("said_his_whole_name").equals("I woke the King, and came to in the drawing-room with his country gone.")&&KingTexts.witness("stood_until_he_woke").equals(KingTexts.witness("said_his_whole_name"))
                &&KingTexts.witness("there_when_he_woke").contains("when he woke")&&KingTexts.witness("left_him_his_sleep").equals("I left the King asleep and walked out of his country as a line.")
                &&KingTexts.witness("").equals(WitnessAccount.Story.SLEEPING_KING.text),"the Witness account keeps the line of the reader's own ending");
            var facts=StaircaseAccount.facts(p,new net.minecraft.nbt.CompoundTag());
            h.assertTrue(facts.stream().anyMatch(x->x.kind().id().equals("ruled")&&x.value().equals("awake")),"the reader's own book can tell of the ruled country, and that he was woken: "+facts.stream().map(x->x.kind().id()+"="+x.value()).toList());
            // Somebody who has had no ending comes in.
            other[0]=f.player("king_back_new",P);into(other[0],l,b,2.5,-5.5);into(p,l,b,KingSite.COME_TO.x,KingSite.COME_TO.z);
        })
        .thenWaitUntil(()->{turn(f,b,p,other[0]);
            h.assertTrue(KingAfter.of(b)==KingAfter.NONE&&King.find(l,b)!=null&&KingAfter.capAt(l,b)==null&&filledGround(l,ground)&&KingBrothers.find(l,b,KingBrothers.DUM)!=null,
                "with a reader in it who has had no ending it is a dream again: he sleeps under his tree, the night-cap is on his head and the brothers are back: "+KingAfter.of(b)+" king "+King.find(l,b)+" cap "+KingAfter.capAt(l,b));})
        .thenExecute(()->f.leave(other[0]))
        .thenWaitUntil(()->{turn(f,b,p);h.assertTrue(KingAfter.of(b)==KingAfter.WOKE&&King.find(l,b)==null&&KingAfter.capAt(l,b)!=null&&KingRegistry.ruled(l.getBlockState(ground)),"and when they have gone it is as it was");})
        .thenExecute(()->{h.assertTrue(Aftermath.returns(f.data(),p.getUUID(),P)==1,"still the one return, on the one visit");KingBreath.leave(p);KingBreath.leave(other[0]);done();h.succeed();});
    }

    /**
     * 0.4.649, the country he sleeps on in. A reader who left him his sleep, back in it alone, finds all of it filled, the far ranks
     * too and the feast with nobody at it; him asleep under his tree and his breath going on; none of the dream's people. They are a
     * line everywhere on it, beside him on the in-breath as well, and nothing they do stirs him. If he woke after they had gone, it is
     * the ruled country they come back to.
     */
    @GameTest(template="empty",batch="king_after_slept",timeoutTicks=2400)
    public static void theCountryHeSleepsOnIn(GameTestHelper h){
        var f=place(h);var p=f.player("king_back_slept",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);KingKeepsake.forget();
        var far=b.offset(12,-1,KingSite.rankNear(8)-4);var table=b.offset(0,0,KingSite.FEAST_NEAR);
        int[] breath={0};
        h.startSequence().thenExecute(()->into(p,l,b,KingSite.COME_TO.x,KingSite.COME_TO.z))
        .thenWaitUntil(()->{turn(f,b,p);h.assertTrue(King.find(l,b)!=null&&KingFeast.find(l,b,KingFeast.HEARTS_KING)!=null&&KingRegistry.ruled(l.getBlockState(far))&&KingBlock.feast(l.getBlockState(table))&&!KingBlock.filled(l.getBlockState(table)),
            "first a dream: the eighth rank ruled, the feast drawn and its guests pencilled in their chairs: "+l.getBlockState(far)+" "+l.getBlockState(table));})
        .thenExecute(()->ended(f,p,"left_him_his_sleep"))
        .thenWaitUntil(()->{turn(f,b,p);h.assertTrue(KingAfter.of(b)==KingAfter.SLEPT,"alone in it, having left him his sleep, the country stands as he sleeps on in it: "+KingAfter.of(b));})
        .thenExecute(()->{
            h.assertTrue(KingSleep.level(b)==KingSleep.FULL&&KingBreath.shownLevel(b)==KingSleep.FULL&&!KingSleep.silent(b),"all of it is filled, and he is breathing: level "+KingSleep.level(b));
            h.assertTrue(filledGround(l,far)&&KingBlock.filled(l.getBlockState(table)),"the eighth rank is filled, and the feast with it: "+l.getBlockState(far)+" "+l.getBlockState(table));
            var king=King.find(l,b);
            h.assertTrue(king!=null&&king.getPose()==Pose.SLEEPING&&KingAfter.capAt(l,b)==null,"he is asleep under his tree, his night-cap on his head");
            h.assertTrue(KingBrothers.find(l,b,KingBrothers.DUM)==null&&KingFeast.find(l,b,KingFeast.HEARTS_KING)==null,"none of the dream's people are in it, and nobody is at the feast");
            breath[0]=KingBreath.phase(b);
        })
        .thenExecuteFor(30,()->turn(f,b,p))
        .thenExecute(()->{
            h.assertTrue(KingBreath.phase(b)!=breath[0],"the breath goes on: "+breath[0]+" then "+KingBreath.phase(b));
            KingBreath.set(l,b,10);beside(p,l,b);p.setOnGround(true);p.setSprinting(true);turn(f,b,p);
            h.assertTrue(KingBreath.in(b)&&KingBreath.of(p)==KingBreath.LINE&&KingSleep.stirs(b)==0,"beside him on the in-breath a reader is still a line, and running there does not stir him: "+KingBreath.of(p)+" stirs "+KingSleep.stirs(b));
            p.setSprinting(false);
            var said=told(p);
            h.assertTrue(Aftermath.returns(f.data(),p.getUUID(),P)==1&&said.contains(KingTexts.AFTER_SLEPT),"it counts as one return, and says what is there: "+said);
            var facts=StaircaseAccount.facts(p,new net.minecraft.nbt.CompoundTag());
            h.assertTrue(facts.stream().anyMatch(x->x.kind().id().equals("ruled")&&x.value().equals("asleep")),"the reader's own book tells that the King was left asleep: "+facts.stream().map(x->x.kind().id()+"="+x.value()).toList());
            // He woke after they had gone.
            var own=f.own(p,P);own.putBoolean("KingWokeAfter",true);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
        })
        .thenWaitUntil(()->{turn(f,b,p);h.assertTrue(KingAfter.of(b)==KingAfter.WOKE&&King.find(l,b)==null&&KingAfter.capAt(l,b)!=null&&KingRegistry.ruled(l.getBlockState(far))&&!KingBlock.filled(l.getBlockState(table)),
            "if he woke after they had gone it is the ruled country: nobody under the tree, the night-cap on a bough, the feast drawn: "+KingAfter.of(b));})
        .thenExecute(()->{KingBreath.leave(p);done();h.succeed();});
    }

    /**
     * 0.4.649, the keepsake. In the King's country while his dream goes on a crown is filled in, worn or carried. Out of it, it is only
     * drawn, and its wearer is told so once. Another reader's look fills it in: the wearer hears it and is told once what that means;
     * the look gone, it holds a second and is drawn again. One of the House's people looking does the same; one asleep does not, nor one
     * who is only another reader's to see. Another reader's crown on a head fills for nobody.
     */
    @GameTest(template="empty",batch="king_keepsake",timeoutTicks=2400)
    public static void theCrownOutOfHisCountry(GameTestHelper h){
        var f=place(h);var p=f.player("king_keeper",P);var q=f.player("king_looker",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);KingKeepsake.forget();
        var head=net.minecraft.world.entity.EquipmentSlot.HEAD;
        java.util.function.Supplier<net.minecraft.world.item.ItemStack> worn=()->p.getItemBySlot(head);
        java.util.function.BiConsumer<net.minecraft.world.entity.Entity,Vec3> face=(who,at)->{var to=at.subtract(who.getEyePosition());float yaw=(float)(Math.toDegrees(Math.atan2(to.z,to.x))-90),pitch=(float)-Math.toDegrees(Math.atan2(to.y,Math.hypot(to.x,to.z)));
            who.setYRot(yaw);who.setXRot(pitch);who.setYHeadRot(yaw);who.setYBodyRot(yaw);who.yRotO=yaw;who.xRotO=pitch;};
        LiteraryActor[] person={null};
        h.startSequence().thenExecute(()->{
            into(p,l,b,KingSite.COME_TO.x,KingSite.COME_TO.z);into(q,l,b,2.5,-4.5);
            p.setItemSlot(head,KingCrownItem.of(p.getUUID()));p.getInventory().setItem(9,KingCrownItem.of(q.getUUID()));
            turn(f,b,p,q);KingKeepsake.see(p);
            h.assertTrue(KingAfter.of(b)==KingAfter.NONE&&!KingCrownItem.drawn(worn.get())&&!KingCrownItem.drawn(p.getInventory().getItem(9)),"in his country, his dream going on, a crown is filled in, worn or carried");
            f.leave(p);KingKeepsake.see(p);
            h.assertTrue(KingCrownItem.drawn(worn.get())&&KingCrownItem.drawn(p.getInventory().getItem(9))&&KingCrownItem.crowned(p),"out of it the crown is only drawn, worn or carried, and is still its wearer's own");
            h.assertTrue(told(p).contains(KingTexts.CROWN_ONLY_DRAWN),"and its wearer is told so");
            f.arrive(p,P);into(p,l,b,KingSite.COME_TO.x,KingSite.COME_TO.z);KingKeepsake.see(p);f.leave(p);KingKeepsake.see(p);
            h.assertTrue(KingCrownItem.drawn(worn.get())&&!told(p).contains(KingTexts.CROWN_ONLY_DRAWN),"once: filled in his country and drawn again out of it, it is not said twice");
            // Back in the country, come back to by two readers who have both had their endings: no dream, so a crown is as it is anywhere.
            f.arrive(p,P);into(p,l,b,KingSite.COME_TO.x,KingSite.COME_TO.z);ended(f,p,"said_his_whole_name");ended(f,q,"there_when_he_woke");
        })
        .thenWaitUntil(()->{turn(f,b,p,q);h.assertTrue(KingAfter.of(b)==KingAfter.WOKE,"the country stands as its aftermath for the two of them: "+KingAfter.of(b));})
        .thenExecute(()->{
            face.accept(q,q.getEyePosition().add(0,0,10));
            KingKeepsake.see(p);h.assertTrue(!KingKeepsake.watched(p)&&KingCrownItem.drawn(worn.get()),"in the country come back to, with nobody looking, the crown is only drawn");
            told(p);
            face.accept(q,p.getBoundingBox().getCenter());KingKeepsake.see(p);
            h.assertTrue(KingKeepsake.watched(p)&&!KingCrownItem.drawn(worn.get()),"another reader's look fills it in");
            NativeTestPlayers.flush(p);var sent=NativeTestPlayers.packets(p);
            h.assertTrue(sent.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket s&&s.getSound().value()==KingRegistry.CROWN_FILLS.get()),"its wearer hears it fill in");
            h.assertTrue(sent.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket c&&c.content().getString().equals(KingTexts.CROWN_FILLED_IN)),"and is told what that means");
            face.accept(q,q.getEyePosition().add(0,0,10));KingKeepsake.see(p);
            h.assertTrue(!KingKeepsake.watched(p)&&!KingCrownItem.drawn(worn.get()),"the look gone, it holds a moment");
        })
        .thenIdle(KingKeepsake.LINGER+6)
        .thenExecute(()->{
            KingKeepsake.see(p);h.assertTrue(KingCrownItem.drawn(worn.get()),"and is drawn again");
            // One of the House's people: somebody from another story, standing in the room and looking at the wearer.
            var a=LiteraryRegistry.ACTOR.get().create(l);a.bind(LabyrinthPlace.MASQUE,null);a.appearance(LiteraryActor.STRANGER,KingBrothers.DUM);
            a.moveTo(b.getX()+1.5,b.getY(),b.getZ()-6.5,0,0);l.addFreshEntity(a);person[0]=a;
            face.accept(a,p.getBoundingBox().getCenter());KingKeepsake.see(p);
            h.assertTrue(KingKeepsake.watched(p)&&!KingCrownItem.drawn(worn.get()),"one of the House's people looking fills it in");
            h.assertTrue(!told(p).contains(KingTexts.CROWN_FILLED_IN),"its meaning is told once");
            a.setSleepingPos(a.blockPosition());a.setPose(Pose.SLEEPING);
            h.assertTrue(!KingKeepsake.watched(p),"somebody asleep is not looking");
            a.clearSleepingPos();a.setPose(Pose.STANDING);a.bind(LabyrinthPlace.MASQUE,q.getUUID());face.accept(a,p.getBoundingBox().getCenter());
            h.assertTrue(!KingKeepsake.watched(p),"nor is somebody who is only another reader's to see");
            a.bind(LabyrinthPlace.MASQUE,p.getUUID());
            h.assertTrue(KingKeepsake.watched(p),"somebody who is this reader's own to see is");
            a.discard();
            // Another reader's crown on this head is only a crown.
            p.setItemSlot(head,KingCrownItem.of(q.getUUID()));face.accept(q,p.getBoundingBox().getCenter());KingKeepsake.see(p);
            h.assertTrue(KingKeepsake.watched(p)&&KingCrownItem.drawn(worn.get())&&!KingCrownItem.crowned(p),"another reader's crown on a head fills for nobody's look");
            KingBreath.leave(p);KingBreath.leave(q);done();h.succeed();
        });
    }

    private static String pages(net.minecraft.world.item.ItemStack book){
        var c=book.get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);if(c==null)return "";
        var out=new StringBuilder();for(var page:c.pages())out.append(page.raw().getString()).append(' ');return out.toString();
    }
    /** 0.4.854: a jump over a string leaves a reader what the land there makes of them, as a jump over bare ground does. In the air over it they had been their whole selves, and no line, for as long as the string was under them. */
    @GameTest(template="empty",batch="king_left",timeoutTicks=2400)
    public static void aJumpOverAStringMakesNoMoreOfThem(GameTestHelper h){
        var f=place(h);var p=f.player("king_strings",P);var l=f.level(P);var b=f.base(P);KingSleep.forget(b);var bare=new HashSet<Integer>();var over=new HashSet<Integer>();int z=KingSite.rankNear(1)-4;
        h.startSequence().thenIdle(5).thenExecute(()->{KingBreath.set(l,b,KingBreath.IN+4);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(LabyrinthRegistry.TRAIL_SPOOL.get()));
            p.teleportTo(l,b.getX()-4.5,b.getY(),b.getZ()+z+.5,0,0);p.setDeltaMovement(Vec3.ZERO);})
        .thenWaitUntil(()->{Leap.keys(p,180,false,false);h.assertTrue(p.onGround()&&KingBreath.of(p)==KingBreath.LINE,"on ruled land they are a line: "+KingBreath.of(p));})
        .thenExecuteFor(30,()->{Leap.keys(p,180,false,true);bare.add(KingBreath.of(p));})
        .thenWaitUntil(()->{Leap.keys(p,180,false,false);h.assertTrue(p.onGround(),"down again");}).thenExecute(()->NavigationAids.toggle(p))
        .thenWaitUntil(()->{Leap.keys(p,180,false,false);h.assertTrue(l.getBlockState(p.blockPosition()).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.TRAIL_LINE.get()),"their string lies where they stand");})
        .thenExecuteFor(60,()->{Leap.keys(p,180,false,true);over.add(KingBreath.of(p));})
        .thenExecute(()->{h.assertTrue(bare.equals(Set.of(KingBreath.LINE)),"jumping on bare land they stay a line: "+bare);h.assertTrue(over.equals(bare),"and jumping over their string: "+over);}).thenSucceed();
    }
    @net.minecraft.gametest.framework.AfterBatch(batch="king_left") public static void aJumpOverAStringMakesNoMoreOfThemDone(ServerLevel l){done();}
}
