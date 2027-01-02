package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.4.207, the God of the Pitt, played in the deeper passages with real readers: dealt only after the squeeze is retraced;
 * the seams cut in the draft and the fist-sized hole; the still air bringing the slab down on a moving reader and the draft
 * letting it up; the line to the round room and the collapse that follows the reader back along it; Brad gone and the chimney
 * changed; the footprints over the bridges, the hatch, the moor and the field journal; and a second reader on the belay hauling a
 * pinned partner out.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class PittTests {
    private PittTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.PITT;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);PittGame.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}PittGame.clearAll();}
    private static net.minecraft.nbt.CompoundTag set(LiteraryTests.Fixture f){return PittGame.set(f.in.getServer());}
    private static int count(ServerPlayer p,Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}
    private static void hold(ServerPlayer p,Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item)){var s=inv.getItem(i).copy();inv.setItem(i,ItemStack.EMPTY);p.setItemInHand(InteractionHand.MAIN_HAND,s);return;}}
    private static void hold(LiteraryTests.Fixture f){var b=f.base(P);f.chunks.hold(f.out,new AABB(b.getX()-25,b.getY()-40,b.getZ()-65,b.getX()+26,b.getY()+17,b.getZ()+3));}
    /** A right-click from where the reader stands, without the fixture's helper moving them to the block first. */
    private static void clickFrom(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel){var at=f.base(P).offset(rel);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.DOWN,at,false)));}
    /** The reader has already retraced Ted the Caver's squeeze, and has done this many visits of the deeper passages. */
    private static void caver(LiteraryTests.Fixture f,ServerPlayer p){WitnessAccount.resolve(p,WitnessAccount.Story.TED_CAVER,"retraced_the_squeeze");}
    private static void visit(LiteraryTests.Fixture f,ServerPlayer p,int done){var own=f.own(p,P);own.putInt("Visit",done);own.putInt("Beat",done);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);f.arrive(p,P);}
    /** Brad, the painted actor on his kit box (0.4.220), if he is there. */
    private static LiteraryActor brad(LiteraryTests.Fixture f){var at=f.base(P).offset(PittCave.BRAD);var found=f.out.getEntitiesOfClass(LiteraryActor.class,new AABB(at).inflate(2),a->a.role()==LiteraryActor.STRANGER&&PittGame.bradPhase(a.phase()));return found.isEmpty()?null:found.get(0);}
    private static int slab(LiteraryTests.Fixture f,int z){var s=f.out.getBlockState(f.base(P).offset(0,1,z));return PittBlock.is(s,PittBlock.Kind.SLAB)?s.getValue(PittBlock.STAGE):-1;}

    @GameTest(template="empty",batch="pitt_deal",timeoutTicks=400)
    public static void onlyAReaderWhoRetracedTheSqueezeIsDealtTheDeeperPassages(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_deal",P);var l=f.out;var b=f.base(P);
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT&&WitnessAccount.Story.of(P.id())==null,"an outdoor literary place over four visits, with no Witness story of its own");
        h.assertTrue(WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"the Witness pool is unchanged");
        h.assertTrue(b.getY()==PittCave.BASE_Y&&LiteraryVignettes.inside(p,P),"the passages stand at their own height and a reader in them is found there");
        var fresh=java.util.UUID.randomUUID();h.assertTrue(!LiteraryVignettes.canDeal(f.data(),fresh,P),"a reader who has not retraced the squeeze is never dealt them");
        caver(f,p);h.assertTrue(LiteraryVignettes.canDeal(f.data(),p.getUUID(),P),"one who has is");
        h.assertTrue(LiteraryRooms.source(P).equals(PittCave.NOTE)&&LiteraryRooms.ending(P).equals(PittCave.JOURNAL),"Brad's note is the source and the field journal the account");
        h.assertTrue(PittBlock.is(l.getBlockState(b.offset(PittCave.NOTE)),PittBlock.Kind.NOTE)&&PittBlock.is(l.getBlockState(b.offset(PittCave.BRAD)),PittBlock.Kind.BRAD)&&PittBlock.is(l.getBlockState(b.offset(PittCave.HOLE)),PittBlock.Kind.HOLE),"the note, Brad at the belay and the fist-sized hole are there");
        for(int z:PittCave.SEAMS)h.assertTrue(l.getBlockState(b.offset(0,0,z)).getValue(PittBlock.STAGE)==0,"the four seams are shut on the first visit");
        h.assertTrue(PittClimbBlock.is(l.getBlockState(b.offset(0,3,-8)),PittClimbBlock.Kind.ROPE)&&l.getBlockState(b.offset(PittCave.HATCH)).is(Blocks.IRON_TRAPDOOR),"Brad's rope hangs down the sinkhole's throat, and the hatch is in the moor");
        f.source(p,P);h.assertTrue(f.own(p,P).getBoolean("Read_Source"),"the note is read");
        h.succeed();
    }
    @AfterBatch(batch="pitt_deal") public static void dealDone(ServerLevel l){close();}

    /** 0.4.826: the passages stand as the first reader's visit has them. One who comes in behind them on another visit is told so, and Brad does not talk as if it were theirs. */
    @GameTest(template="empty",batch="pitt_theirs0826",timeoutTicks=400)
    public static void aFriendOnAnotherVisitIsToldWhoseDescentItIs(GameTestHelper h){
        var f=fixture(h);var first=f.player("pitt_first",P);hold(f);
        h.assertTrue(NativeTestPlayers.messages(first).stream().noneMatch(m->m.contains("their")),"the first is told nothing of the kind");
        var late=NativeTestPlayers.survival(h,"pitt_late");f.players.add(late);caver(f,late);NativeTestPlayers.messages(late);visit(f,late,1);
        h.assertTrue(f.own(late,P).getInt("Visit")==2&&set(f).getInt("RunVisit")==1,"their second visit, in the first reader's first");
        var said=NativeTestPlayers.messages(late);
        h.assertTrue(said.stream().anyMatch(m->m.contains("their"))&&said.stream().noneMatch(m->m.contains("Whatever's past that hole")),"a reader on another visit is told whose descent it is, and not sent past a hole that is not cut: "+said);
        h.succeed();
    }
    @AfterBatch(batch="pitt_theirs0826") public static void theirsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="pitt_seams",timeoutTicks=2400)
    public static void theSeamsAreCutOnlyInTheDraftAndTheFistHoleEndsTheFirstVisit(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_seams",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);caver(f,p);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passages are resident"))
            .thenWaitUntil(()->{var a=brad(f);h.assertTrue(a!=null&&a.blockPosition().equals(f.base(P).offset(PittCave.BRAD))&&a.owner().isEmpty(),"Brad sits on his kit box at the belay, painted like the rest of the cast, one Brad for everyone");})
            .thenExecute(()->{PittGame.TEST_FAST=true;
                f.click(p,P,PittCave.CRATE);h.assertTrue(count(p,PittRegistry.HAMMER.get())==1&&count(p,PittRegistry.LAMP.get())==1&&count(p,PittRegistry.BAROMETER.get())==1,"Brad's crate gives the hammer, the lamp and the barometer");
                hold(p,PittRegistry.HAMMER.get());var seam=new BlockPos(0,0,PittCave.SEAMS[0]);
                PittGame.force(p.server,PittGame.P_WARN);f.click(p,P,seam);h.assertTrue(f.out.getBlockState(b.offset(seam)).getValue(PittBlock.STAGE)==0&&f.own(p,P).getInt("Strokes207")==0,"while the draft is dying the hammer does nothing");
                PittGame.force(p.server,PittGame.P_CRUSH);int before=slab(f,PittCave.SEAMS[0]+2);f.click(p,P,seam);
                h.assertTrue(slab(f,PittCave.SEAMS[0]+2)>=before+3&&set(f).getBoolean("Awake"),"in the still air the hammer brings the ceiling down three stages and wakes what is in the fissure");
                PittGame.force(p.server,PittGame.P_SAFE);
                for(int z:PittCave.SEAMS)for(int i=0;i<PittGame.STROKES*4;i++)f.click(p,P,new BlockPos(0,0,z));
                for(int z:PittCave.SEAMS)h.assertTrue(f.out.getBlockState(b.offset(0,0,z)).getValue(PittBlock.STAGE)==4&&f.out.getBlockState(b.offset(0,0,z)).getCollisionShape(f.out,b.offset(0,0,z)).isEmpty(),"in the draft every seam is cut through, and is an opening");
                h.assertTrue(f.own(p,P).getInt("Seams207")==4,"the four seams are the reader's own work");
                f.click(p,P,PittCave.HOLE);h.assertTrue(f.own(p,P).getInt("Beat")==1&&f.own(p,P).getBoolean("Hole207"),"the fist-sized hole finishes the first visit");})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_seams") public static void seamsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="pitt_crush",timeoutTicks=2400)
    public static void inTheStillAirMovingBringsTheSlabDownAndTheDraftLetsItUp(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_crush",P);var b=f.base(P);int z=-22;int[] t={0};
        h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit, the seams cut"))
            .thenExecute(()->{f.at(p,P,.5,0,z+.5);PittGame.force(p.server,PittGame.P_CRUSH);})
            .thenWaitUntil(()->{t[0]++;f.at(p,P,.5+(t[0]%2==0?.3:0),0,z+.5);h.assertTrue(PittGame.pinned(p),"moving in the still air steps the slab down a stage a tick until it pins the reader");})
            .thenExecute(()->{h.assertTrue(slab(f,z)==PittGame.PINNED&&f.own(p,P).getInt("Pinned207")==1,"the slab over them is at its last stage");
                var at=p.position();p.teleportTo(f.out,at.x,at.y,at.z+2,0,0);})
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(Math.abs(p.getZ()-(b.getZ()+z+.5))<.2,"pinned, the reader cannot move from under it");
                PittGame.force(p.server,PittGame.P_SAFE);})
            .thenWaitUntil(()->h.assertTrue(!PittGame.pinned(p)&&slab(f,z)<PittGame.PINNED,"when the draft comes back the slab lifts and lets them go"))
            .thenExecute(()->{p.setHealth(2.5F);f.at(p,P,.5,0,z-1+.5);PittGame.force(p.server,PittGame.P_CRUSH);t[0]=0;})
            .thenWaitUntil(()->{t[0]++;var r=p.position().subtract(b.getX(),b.getY(),b.getZ());if(r.z<-15)f.at(p,P,.5+(t[0]%2==0?.3:0),0,z-1+.5);
                h.assertTrue(f.own(p,P).getInt("Blackouts207")==1,"pinned to their last heart, the reader blacks out");})
            .thenExecute(()->{var r=p.position().subtract(b.getX(),b.getY(),b.getZ());h.assertTrue(r.z>-15&&r.z<0&&p.getHealth()>=2F,"and wakes on the staging ledge, never killed");})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_crush") public static void crushDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="pitt_line",timeoutTicks=2400)
    public static void theLineToTheRoundRoomAndTheCollapseBehindItEndTheSecondVisit(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_line",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit"))
            .thenExecute(()->{
                h.assertTrue(f.out.getBlockState(b.offset(PittCave.HOLE)).isAir(),"the fist-sized hole is broken through");
                f.click(p,P,PittCave.ANCHORS[2]);h.assertTrue(f.own(p,P).getInt("Anchors207")==0,"the line will not reach a bolt before the one before it is clipped");
                f.click(p,P,new BlockPos(-3,-3,-45));
                for(var a:PittCave.ANCHORS)f.click(p,P,a);h.assertTrue(f.own(p,P).getInt("Anchors207")==(1<<PittCave.ANCHORS.length)-1,"every bolt clipped in order, from the belay to the round room");
                f.click(p,P,new BlockPos(-3,-3,-45));var t=set(f);
                h.assertTrue(t.getInt("Collapse")>0&&f.own(p,P).getBoolean("Grooves207"),"looking at the stone's track brings the room down");
                f.at(p,P,.5,-2,-44.5);})
            .thenWaitUntil(()->h.assertTrue(set(f).getInt("Front")>-41,"after a breath the collapse starts back along the passage"))
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("Blackouts207")==1&&p.getZ()>b.getZ()-15,"a reader still in the round room is cut off, and wakes on the ledge"))
            .thenWaitUntil(()->h.assertTrue(set(f).getInt("Collapse")==0&&f.own(p,P).getInt("Beat")==1,"with nobody left in it the passage settles, and the visit is still to do"))
            .thenExecute(()->{f.click(p,P,new BlockPos(-3,-3,-45));f.at(p,P,.5,0,-36.5);})
            .thenWaitUntil(()->h.assertTrue(set(f).getInt("Collapse")>PittGame.COLLAPSE_DELAY,"the collapse comes"))
            .thenExecute(()->f.at(p,P,.5,0,-10.5))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Beat")==2&&f.own(p,P).getBoolean("Escaped207"),"back on the ledge ahead of it, along the line, the second visit is done"))
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_line") public static void lineDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.849: all of it on foot
    /** From the staging ledge through the Tomb and the wind tunnel, which is a crouch high, into the round room. */
    private static Afoot into(Afoot way){return way.to(.5,0,-15.5).to(.5,0,-34.5).stooped(.5,0,-35.5).stooped(.5,0,-37.7).to(.5,-2,-41.5).to(-1.5,-2,-42.5);}
    private static Afoot out(Afoot way){return way.to(-1.5,-2,-42.5).to(.5,-2,-41.5).to(.5,0,-38.4).stooped(.5,0,-35.5).to(.5,0,-34.5).to(.5,0,-16.5).to(.5,0,-12.5);}
    /** Round the stone that was pushed out, down the three drops through the three squeezes, and off the last of them onto the ledge. */
    private static Afoot down(Afoot way){return way.to(-3.5,-2,-42.5).to(-3.5,-2,-44.5).to(-6.5,-2,-44.5).to(-6.5,-9,-45.5).to(-2.5,-9,-45.5).to(-1.5,-15,-45.5).to(2.5,-15,-45.5).to(3.5,-21,-45.5).to(3.5,-21,-49.5).to(3.5,-24,-50.5).to(2.5,-24,-51.5);}
    private static Afoot up(Afoot way){return way.to(3.5,-24,-50.5).to(3.5,-21,-50.5).to(3.5,-21,-45.5).to(3.5,-15,-45.5).to(-1.5,-15,-45.5).to(-1.5,-9,-45.5).to(-6.5,-9,-45.5).to(-6.5,-2,-45.5).to(-6.5,-2,-44.5).to(-3.5,-2,-44.5).to(-3.5,-2,-42.5);}
    /** The draft keeps blowing: what the still air does in the Tomb is another case's. */
    private static Afoot draft(LiteraryTests.Fixture f,Afoot way){return way.stillWhile(()->{if(PittGame.phase(set(f))!=PittGame.P_SAFE&&PittGame.phase(set(f))!=PittGame.P_STILL)PittGame.force(f.in.getServer(),PittGame.P_SAFE);return false;});}

    /** Nobody was laid down before the hole on its far side: whoever came back to it stood there as before a wall, and alone nobody could end this visit. */
    @GameTest(template="empty",batch="pitt_race",timeoutTicks=6000)
    public static void aReaderGetsOutAheadOfTheCollapseOnTheirOwnHandsAndKnees(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_race",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit"))
            .thenExecute(()->{for(var a:PittCave.ANCHORS){f.at(p,P,.5,0,a.getZ()+.5);clickFrom(f,p,a);}f.at(p,P,.5,0,-12.5);});
        seq=Afoot.walk(h,seq,"through the hole to the round room",()->draft(f,into(new Afoot(p,b))));
        seq=seq.thenExecute(()->{clickFrom(f,p,new BlockPos(-3,-3,-45));h.assertTrue(set(f).getInt("Collapse")>0,"looking at the stone's track brings the room down");})
            .thenIdle(20);
        seq=Afoot.walk(h,seq,"back along the line, ahead of the collapse",()->out(new Afoot(p,b)).atAPlayersPace());
        seq.thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Beat")==2&&f.own(p,P).getBoolean("Escaped207"),"out on the staging ledge again, the second visit is done"))
            .thenExecute(()->{h.assertTrue(f.own(p,P).getInt("Blackouts207")==0,"and it never caught them");Afoot.told(p);})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_race") public static void raceDone(ServerLevel l){close();}

    /** What was missing of the second chimney's ropes until 0.4.849. */
    private static final java.util.List<BlockPos> OLD_ROPES=java.util.List.of(PittCave.MOUTH_B,new BlockPos(PittCave.MOUTH_B.getX(),-8,PittCave.MOUTH_B.getZ()),new BlockPos(3,-20,-46),new BlockPos(3,-21,-51),new BlockPos(3,-22,-51),new BlockPos(3,-23,-51));
    /** The first and the third rope hung too high to be reached, the first ended a block under the hole's rim, nothing hung in the last hole, and no squeeze could be crept into from a rope. */
    @GameTest(template="empty",batch="pitt_home",timeoutTicks=9000)
    public static void theThirdVisitGoesDownBradsRopesAndHomeUpThem(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_home",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,2);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==3,"the third visit"))
            // As an older cave's ropes hang for whoever saved the game in it and comes back to it there.
            .thenExecute(()->{for(var at:OLD_ROPES)f.out.removeBlock(b.offset(at),false);f.at(p,P,.5,0,-12.5);})
            .thenWaitUntil(()->{for(var at:OLD_ROPES)h.assertTrue(f.out.getBlockState(b.offset(at)).getBlock() instanceof PittClimbBlock,"an older cave's ropes are put right while somebody is in it: "+at.toShortString());});
        seq=Afoot.walk(h,seq,"down to the ledge at the chimney's foot",()->draft(f,down(into(new Afoot(p,b)))));
        seq=seq.thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Beat")==3,"the ledge ends the third visit"));
        seq=Afoot.walk(h,seq,"home up the ropes",()->draft(f,out(up(new Afoot(p,b)))));
        seq.thenExecute(()->h.assertTrue(PittCave.onStaging(p.position().subtract(b.getX(),b.getY(),b.getZ()))&&f.own(p,P).getInt("Blackouts207")==0&&f.own(p,P).getInt("Falls207")==0,"on the staging ledge again on their own feet"))
            .thenExecute(()->{Afoot.told(p);Afoot.nobodyLiesInTheOpen(h,p,b,P.room().moved(b.getX(),b.getY(),b.getZ()),()->PittGame.crawling(p,b));}).thenSucceed();
    }
    @AfterBatch(batch="pitt_home") public static void homeDone(ServerLevel l){close();}

    /** The chimney the reader is shown first pinches out; whoever has looked comes up again. */
    @GameTest(template="empty",batch="pitt_first_chimney",timeoutTicks=6000)
    public static void whoeverLooksIntoTheFirstChimneyComesUpAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_first_chimney",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit"))
            .thenExecute(()->f.at(p,P,1.5,-2,-46.5));
        seq=Afoot.walk(h,seq,"down the first chimney and into its squeeze",()->draft(f,new Afoot(p,b).to(4.5,-2,-47.5).to(4.5,-9,-49.5).to(.5,-9,-49.5)));
        seq=Afoot.walk(h,seq,"up again into the round room",()->draft(f,new Afoot(p,b).to(4.5,-9,-49.5).to(4.5,-2,-49.5).to(4.5,-2,-47.5)));
        seq.thenExecute(()->Afoot.told(p)).thenSucceed();
    }
    @AfterBatch(batch="pitt_first_chimney") public static void firstChimneyDone(ServerLevel l){close();}

    /** The open hatch could not be climbed out of: the ladder ends at its foot, and an open lid over any ladder but the game's own is none. */
    @GameTest(template="empty",batch="pitt_moor",timeoutTicks=9000)
    public static void theFourthVisitGoesOverTheBridgesUpTheLadderAndOutOntoTheMoor(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_moor",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->{hold(f);caver(f,p);f.source(p,P);visit(f,p,3);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==4,"the fourth visit"))
            .thenExecute(()->f.at(p,P,.5,0,-12.5));
        seq=Afoot.walk(h,seq,"down to the ledge and over the bridges to the head of the ladder",()->{var way=down(into(new Afoot(p,b))).to(4.5,-24,-53.5).to(9.5,-24,-53.5);for(var c:PittCave.PATH)way.to(c.getX()+.5,c.getY()+1,c.getZ()+.5);return draft(f,way.to(10.5,6.8,-61.5));});
        seq=seq.thenExecute(()->{clickFrom(f,p,PittCave.HATCH);h.assertTrue(f.out.getBlockState(b.offset(PittCave.HATCH)).getValue(TrapDoorBlock.OPEN),"from below, on the last visit, the hatch gives");
            // The body the building rules send out goes up it too.
            var shaft=net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(b.offset(8,4,-64),b.offset(12,12,-58));
            h.assertTrue(OnFoot.from(f.out,shaft,b.offset(PittCave.HATCH).below(2)).reached().stream().anyMatch(s->s.y()>b.getY()+8.9),"and it is a way out for whoever looks for one");});
        seq=Afoot.walk(h,seq,"out of the hatch to the journal on its stone",()->draft(f,new Afoot(p,b).to(10.5,9,-61.5).to(10.5,9,-59.5).find(12.5,9,-57.5)));
        seq=seq.thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready"),"out on the moor the account is ready"));
        seq=Afoot.walk(h,seq,"over the moor and down Brad's rope to the staging ledge",()->draft(f,new Afoot(p,b).find(1.5,9.5,-7.5).to(.5,0,-7.5).to(.5,0,-3.5)));
        seq.thenExecute(()->Afoot.told(p)).thenSucceed();
    }
    @AfterBatch(batch="pitt_moor") public static void moorDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="pitt_shift",timeoutTicks=2400)
    public static void onTheThirdVisitBradIsGoneTheStoneIsOutAndTheChimneyHasChanged(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_shift",P);var b=f.base(P);var l=f.out;
        h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,2);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==3,"the third visit"))
            .thenWaitUntil(()->h.assertTrue(brad(f)==null,"Brad himself is gone with his box"))
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(PittCave.BRAD)).isAir()&&l.getBlockState(b.offset(PittCave.BELAY)).getValue(PittBlock.STAGE)==1,"Brad is gone and his belay hangs slack");
                h.assertTrue(PittBlock.is(l.getBlockState(b.offset(PittCave.WHEEL_OUT_X,PittCave.ROOM_Y,PittCave.WHEEL_Z)),PittBlock.Kind.WHEEL_LOW)&&l.getBlockState(b.offset(PittCave.WHEEL_X,PittCave.ROOM_Y,PittCave.WHEEL_Z)).isAir(),"the round stone has been pushed out along its grooves, and there is a way behind it");
                h.assertTrue(PittBlock.is(l.getBlockState(b.offset(PittCave.MOUTH_A)),PittBlock.Kind.RUBBLE)&&l.getBlockState(b.offset(PittCave.MOUTH_B)).equals(PittClimbBlock.of(PittClimbBlock.Kind.TIED,Direction.NORTH)),"the chimney the reader was shown is choked, and the other is open, with the head of Brad's rope in its mouth");
                h.assertTrue(PittBlock.is(l.getBlockState(b.offset(PittCave.HELMET)),PittBlock.Kind.HELMET)&&PittBlock.is(l.getBlockState(b.offset(PittCave.CUT)),PittBlock.Kind.CUT),"Brad's helmet is on the floor and his line goes into a crack");
                f.click(p,P,PittCave.HELMET);f.click(p,P,PittCave.CUT);
                f.at(p,P,PittCave.LANDING.getX()+.5,PittCave.LANDING.getY(),PittCave.LANDING.getZ()+.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Beat")==3&&f.own(p,P).getBoolean("Landing207"),"reaching the ledge at the chimney's foot finishes the third visit"))
            .thenExecute(()->{var o=f.own(p,P);h.assertTrue(o.getBoolean("Helmet207")&&o.getBoolean("Cut207"),"what the reader looked at is kept for the journal");
                f.at(p,P,PittCave.LADDER.getX()+.5,PittCave.MOOR_Y-1,PittCave.LADDER.getZ()+.5);clickFrom(f,p,PittCave.HATCH);
                h.assertTrue(!l.getBlockState(b.offset(PittCave.HATCH)).getValue(TrapDoorBlock.OPEN),"the hatch is rusted shut before the last visit");})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_shift") public static void shiftDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="pitt_ledge",timeoutTicks=2400)
    public static void theFootprintsCrossTheBridgesAndTheLadderClimbsOutToTheJournal(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_ledge",P);var b=f.base(P);var l=f.out;
        h.startSequence().thenExecute(()->{hold(f);caver(f,p);f.source(p,P);visit(f,p,3);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==4,"the fourth visit"))
            .thenExecute(()->{
                h.assertTrue(PittGame.phase(set(f))==PittGame.P_STILL,"the draft is steady");
                var bridge=b.offset(PittCave.PATH.get(3));h.assertTrue(PittBlock.is(l.getBlockState(bridge),PittBlock.Kind.BRIDGE)&&!l.getBlockState(bridge).getCollisionShape(l,bridge).isEmpty()&&l.getBlockState(bridge).getRenderShape()==net.minecraft.world.level.block.RenderShape.INVISIBLE,"the bridges are solid and never drawn");
                f.at(p,P,4.5,PittCave.LEDGE_Y-10,-58.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Falls207")==1,"falling off the ledge"))
            .thenExecute(()->{var r=p.position().subtract(b.getX(),b.getY(),b.getZ());h.assertTrue(PittCave.onLanding(r),"puts the reader back on its landing, unhurt");
                var c=PittCave.PATH.get(4);f.at(p,P,c.getX()+.5,c.getY()+1,c.getZ()+.5);})
            .thenIdle(6)
            .thenExecute(()->{h.assertTrue(f.own(p,P).getInt("Prints207")>=5,"the reader walks in their own footprints over the bridges");
                f.at(p,P,PittCave.LADDER.getX()+.5,PittCave.MOOR_Y-1,PittCave.LADDER.getZ()+.5);clickFrom(f,p,PittCave.HATCH);
                h.assertTrue(l.getBlockState(b.offset(PittCave.HATCH)).getValue(TrapDoorBlock.OPEN)&&f.own(p,P).getBoolean("Hatch207"),"from below, on the last visit, the hatch gives");
                f.at(p,P,PittCave.JOURNAL.getX()+.5,PittCave.MOOR_Y+1,PittCave.JOURNAL.getZ()+2.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready")&&"climbed_out".equals(f.own(p,P).getString("Outcome")),"out on the moor the account is ready"))
            .thenExecute(()->{f.read(p,P,PittCave.JOURNAL);var o=f.own(p,P);
                h.assertTrue(o.getBoolean("Completed")&&!LiteraryVignettes.canDeal(f.data(),p.getUUID(),P),"reading the field journal ends the deeper passages for good");
                var text=PittTexts.accountText(p.getGameProfile().getName(),o);h.assertTrue(text.contains("LOG #4")&&text.contains("fell once")&&text.contains("B. isn't coming up."),"the journal's last log is the ledge and what the reader did on it");})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_ledge") public static void ledgeDone(ServerLevel l){close();}

    /** 0.4.854: the last descent is over for whoever has climbed out by the hatch in it. Whoever had only been along on a friend's had the ladder written down all the same, and their own was over as soon as they were up Brad's rope. */
    @GameTest(template="empty",batch="pitt_along",timeoutTicks=2400)
    public static void whoeverWasAlongOnAFriendsLastDescentHasTheirOwnStillBeforeThem(GameTestHelper h){
        var f=fixture(h);var a=f.player("pitt_along_friend",P);var g=new ServerPlayer[1];var b=f.base(P);Runnable ladder=()->f.at(g[0],P,PittCave.LADDER.getX()+.5,PittCave.MOOR_Y-1,PittCave.LADDER.getZ()+.5),moor=()->f.at(g[0],P,4.5,PittCave.MOOR_Y+1,-10.5);
        h.startSequence().thenExecute(()->{hold(f);caver(f,a);visit(f,a,3);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==4,"a friend's fourth descent"))
            .thenExecute(()->{g[0]=f.player("pitt_along",P);caver(f,g[0]);visit(f,g[0],2);h.assertTrue(f.own(g[0],P).getInt("Visit")==3&&set(f).getInt("RunVisit")==4,"the third for whoever is along on it");ladder.run();}).thenIdle(10)
            .thenExecute(()->{moor.run();}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(!f.own(g[0],P).getBoolean("Ready"),"it ends nothing for them");f.leave(a);visit(f,g[0],3);h.assertTrue(f.own(g[0],P).getInt("Visit")==4&&set(f).getInt("RunVisit")==4,"then their own fourth");f.at(g[0],P,.5,0,-6.5);}).thenIdle(10)
            .thenExecute(moor).thenIdle(10)
            .thenExecute(()->{h.assertTrue(!f.own(g[0],P).getBoolean("Ready"),"up Brad's rope and onto the grass is not out of the cave");ladder.run();}).thenIdle(10)
            .thenExecute(moor).thenIdle(10)
            .thenExecute(()->h.assertTrue(f.own(g[0],P).getBoolean("Ready"),"up the ladder in the dark is")).thenSucceed();
    }
    @AfterBatch(batch="pitt_along") public static void alongDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="pitt_belay",timeoutTicks=2400)
    public static void aSecondReaderTakesTheBelayAndHaulsAPinnedPartnerOut(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_belay_in",P);var b=f.base(P);int z=-26;int[] t={0};ServerPlayer[] second=new ServerPlayer[1];
        h.startSequence().thenExecute(()->{hold(f);caver(f,p);visit(f,p,1);second[0]=f.player("pitt_belay_on",P);caver(f,second[0]);visit(f,second[0],1);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2&&f.own(second[0],P).getInt("Visit")==2,"two readers on the second visit"))
            .thenExecute(()->{var q=second[0];f.click(q,P,PittCave.BELAY);h.assertTrue(set(f).hasUUID("Belayer")&&f.out.getBlockState(b.offset(PittCave.BRAD)).isAir()&&f.own(q,P).getBoolean("HeldBelay207"),"the second reader takes the belay from Brad, who goes up for carbide");
                f.at(q,P,PittCave.BELAY.getX()+.5,0,PittCave.BELAY.getZ()+2.5);f.at(p,P,.5,0,z+.5);PittGame.force(p.server,PittGame.P_CRUSH);})
            .thenWaitUntil(()->{t[0]++;f.at(p,P,.5+(t[0]%2==0?.3:0),0,z+.5);h.assertTrue(PittGame.pinned(p),"the reader in the Tomb moves in the still air and is pinned");})
            .thenExecute(()->{var q=second[0];f.click(q,P,PittCave.BELAY);
                h.assertTrue(!PittGame.pinned(p)&&p.getZ()>b.getZ()+z+1&&slab(f,z)==0,"the one on the belay hauls them out from under it");
                h.assertTrue(f.own(p,P).getString("HauledBy207").equals(q.getGameProfile().getName())&&f.own(q,P).getString("Hauled207").contains(p.getGameProfile().getName()),"both journals will say so");})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_belay") public static void belayDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.854: whoever quits in there and comes back
    private static final String MOVED="opens again over the staging ledge";
    /** Where somebody quits on a visit of their own that the rock stands otherwise for on a friend's. */
    private record Spot(String where,int mine,int theirs,double x,double y,double z){}
    private static final java.util.List<Spot> SPOTS=java.util.List.of(
        new Spot("at the first chimney's foot, by its south wall",2,3,4.5,-9,-48.3),new Spot("in that corner of it",2,4,3.6,-9,-48.33),
        new Spot("high on the rusted ladder",4,2,10.5,3.12,-61.51),new Spot("in the hatch itself",4,2,10.5,8.5,-61.5),
        new Spot("where the round stone is pushed out to",2,3,-2.5,-2,-45.5),new Spot("where the round stone stood",3,2,-4.5,-2,-45.5),
        new Spot("in the near half of a cut seam",2,1,.5,0,-19.3),new Spot("in the near half of the hole",2,1,.5,0,-34.3));
    /** Some stayed at the foot of a chimney choked with rubble, or on a ladder between a rusted hatch and a shut cave; some were set up on the moor, over everything, and told nothing. */
    @GameTest(template="empty",batch="pitt_came_back0854",timeoutTicks=12000)
    public static void whoeverQuitWhereAFriendsVisitHasTheRockShutIsOnTheStagingLedgeAgain(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("pitt_came_back",P)};var friend=new ServerPlayer[1];var b=f.base(P);var wrong=new java.util.ArrayList<String>();
        var seq=h.startSequence().thenExecute(()->{hold(f);friend[0]=f.player("pitt_next_descent",P);caver(f,p[0]);caver(f,friend[0]);f.leave(friend[0]);f.leave(p[0]);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the passages are resident"));
        for(var at:SPOTS)seq=seq.thenWaitUntil(()->h.assertTrue(!set(f).getBoolean("Run"),"nobody is in the passages"))
            .thenExecute(()->{visit(f,p[0],at.mine-1);h.assertTrue(set(f).getInt("RunVisit")==at.mine,"their own visit: "+set(f).getInt("RunVisit"));}).thenIdle(2)
            .thenExecute(()->f.at(p[0],P,at.x,at.y,at.z)).thenWaitUntil(()->h.assertTrue(!p[0].isInWall(),"in the Tomb they are laid down"))
            .thenExecute(()->{h.assertTrue(!p[0].isInWall()&&p[0].position().distanceToSqr(PittCave.at(b,at.x,at.y,at.z))<.01,"they are free "+at.where+": "+CameBackTests.where(p[0],b));CameBackTests.quits(f,p[0]);}).thenIdle(3)
            .thenExecute(()->{p[0]=CameBackTests.back(f,p[0]);p[0].setNoGravity(true);}).thenIdle(30)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);if(p[0].position().distanceToSqr(PittCave.at(b,at.x,at.y,at.z))>.01||said.stream().anyMatch(m->m.contains(MOVED)))
                wrong.add("quit "+at.where+" on visit "+at.mine+", and back on it, nothing having been shut, at "+CameBackTests.where(p[0],b)+", told "+said);f.at(p[0],P,at.x,at.y,at.z);CameBackTests.quits(f,p[0]);})
            .thenWaitUntil(()->h.assertTrue(!set(f).getBoolean("Run"),"with nobody there the passages are put back"))
            .thenExecute(()->{visit(f,friend[0],at.theirs-1);f.at(friend[0],P,-1.5,0,-4.5);h.assertTrue(set(f).getInt("RunVisit")==at.theirs,"a friend's visit: "+set(f).getInt("RunVisit"));})
            .thenIdle(5).thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(40)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);boolean home=PittCave.onStaging(p[0].position().subtract(Vec3.atLowerCornerOf(b)))&&CameBackTests.home(p[0],P,b);
                if(!home||said.stream().filter(m->m.contains(MOVED)).count()!=1)wrong.add("quit "+at.where+" on visit "+at.mine+", back on a friend's visit "+at.theirs+" at "+CameBackTests.where(p[0],b)+", home "+home+", told "+said);
                h.assertTrue(friend[0].position().distanceToSqr(PittCave.at(b,-1.5,0,-4.5))<.01,"the friend is where they were");f.leave(friend[0]);f.leave(p[0]);});
        seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),"whoever quit beyond shut rock is on the staging ledge again: "+wrong)).thenSucceed();
    }
    @AfterBatch(batch="pitt_came_back0854") public static void cameBackDone(ServerLevel l){close();}

    /** The ladder stands beyond the whole cave, and passes the height of the first chimney, which is choked by then. */
    @GameTest(template="empty",batch="pitt_ladder0854",timeoutTicks=4000)
    public static void whoeverQuitOnTheLadderIsOnItStillOnTheirOwnVisit(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("pitt_ladder",P)};var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);caver(f,p[0]);visit(f,p[0],3);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==4,"the fourth visit"))
            .thenExecute(()->{f.at(p[0],P,10.5,-6,-61.5);CameBackTests.quits(f,p[0]);}).thenWaitUntil(()->h.assertTrue(!set(f).getBoolean("Run"),"the passages are put back"))
            .thenExecute(()->{p[0]=CameBackTests.back(f,p[0]);p[0].setNoGravity(true);}).thenIdle(40)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(set(f).getInt("RunVisit")==4&&p[0].position().distanceToSqr(PittCave.at(b,10.5,-6,-61.5))<.01&&said.stream().noneMatch(m->m.contains(MOVED)),
                "with nothing shut behind them they are on the ladder still: "+CameBackTests.where(p[0],b)+", told "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_ladder0854") public static void ladderDone(ServerLevel l){close();}

    /** Who was caught had been forgotten only at the end of a collapse, and a cave put back in the middle of one has no such end. */
    @GameTest(template="empty",batch="pitt_caught0854",timeoutTicks=6000)
    public static void whoeverWasCaughtAndQuitCanStillGetOutAheadOfTheNextCollapse(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("pitt_caught",P)};var b=f.base(P);var track=new BlockPos(-3,-3,-45);
        h.startSequence().thenExecute(()->{hold(f);caver(f,p[0]);visit(f,p[0],1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit"))
            .thenExecute(()->{for(var a:PittCave.ANCHORS)f.click(p[0],P,a);f.click(p[0],P,track);h.assertTrue(set(f).getInt("Collapse")>0,"the room comes down");f.at(p[0],P,.5,-2,-44.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt("Blackouts207")==1,"it catches them")).thenExecute(()->CameBackTests.quits(f,p[0]))
            .thenWaitUntil(()->h.assertTrue(!set(f).getBoolean("Run"),"the passages are put back")).thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(5)
            .thenExecute(()->{f.click(p[0],P,track);h.assertTrue(set(f).getInt("RunVisit")==2&&set(f).getInt("Collapse")>0,"and comes down again when they are back");f.at(p[0],P,.5,0,-36.5);})
            .thenWaitUntil(()->h.assertTrue(set(f).getInt("Collapse")>PittGame.COLLAPSE_DELAY,"the collapse comes")).thenExecute(()->f.at(p[0],P,.5,0,-10.5))
            .thenWaitUntil(()->h.assertTrue(set(f).getInt("Collapse")==0,"it has run out"))
            .thenExecute(()->h.assertTrue(f.own(p[0],P).getInt("Blackouts207")==1&&f.own(p[0],P).getBoolean("Escaped207")&&f.own(p[0],P).getInt("Beat")==2,"this time they were out on the ledge ahead of it: "+f.own(p[0],P)))
            .thenSucceed();
    }
    @AfterBatch(batch="pitt_caught0854") public static void caughtDone(ServerLevel l){close();}

    /** Where somebody flat on their stomach gets to, half a cell at a time, up and down whatever they can climb or fall down: the cells of it, all of them cells one gets back from by the way they came, or by Brad's rope. */
    private static java.util.Set<BlockPos> crawled(ServerLevel l,net.minecraft.world.level.levelgen.structure.BoundingBox box,BlockPos from){
        record Half(BlockPos at,int up){AABB body(){double y=at.getY()+up*.45+.02;return new AABB(at.getX()+.25,y,at.getZ()+.25,at.getX()+.75,y+.5,at.getZ()+.75);}}
        var seen=new java.util.HashSet<Half>();var next=new java.util.ArrayDeque<Half>();next.add(new Half(from,0));seen.add(next.peek());var out=new java.util.LinkedHashSet<BlockPos>();
        while(!next.isEmpty()){var n=next.poll();out.add(n.at);var to=new java.util.ArrayList<>(java.util.List.of(new Half(n.at,1-n.up),new Half(n.up==1?n.at.above():n.at.below(),1-n.up)));for(var d:Direction.Plane.HORIZONTAL)to.add(new Half(n.at.relative(d),n.up));
            for(var m:to)if(box.isInside(m.at)&&!seen.contains(m)&&l.noCollision(null,n.body().minmax(m.body()))){seen.add(m);next.add(m);}}
        return out;
    }
    /** Every spot of the cave, on every visit: the Tomb with its seams shut, half cut and cut, the round room, both chimneys, the ledges, the ladder and the moor. */
    @GameTest(template="empty",batch="pitt_everywhere0854",timeoutTicks=9000)
    public static void whereverSomebodyQuitsInTheCaveThereIsAWayHomeOnEveryVisit(GameTestHelper h){
        var f=fixture(h);var p=f.player("pitt_everywhere",P);var b=f.base(P);var l=f.out;var states=new java.util.ArrayList<WhereTheyQuit.State>();
        var box=new net.minecraft.world.level.levelgen.structure.BoundingBox(b.getX()-20,b.getY()-27,b.getZ()-63,b.getX()+20,b.getY()+11,b.getZ()-1);
        for(int v=1;v<=4;v++)for(int c=0;c<=(v==1?4:0);c+=2){int visit=v,cut=c;
            states.add(new WhereTheyQuit.State("visit "+v+(cut>0?" with "+cut+" seams cut":""),()->{visit(f,p,visit-1);f.at(p,P,.5,0,-6.5);for(int i=0;i<cut;i++)l.setBlock(b.offset(0,0,PittCave.SEAMS[i]),PittBlock.of(PittBlock.Kind.SEAM,Direction.NORTH,4),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);},
                ()->f.chunks.ready()&&set(f).getInt("RunVisit")==visit));}
        new WhereTheyQuit(h,p,b,.6).everywhere(h.startSequence().thenExecute(()->hold(f)),states,()->{var out=new java.util.ArrayList<Vec3>();
                for(var c:crawled(l,box,b.offset(0,0,-6)))for(double y=0;y<1;y+=.5){var at=Vec3.atBottomCenterOf(c).add(0,y,0);if(l.getBlockState(c).is(net.minecraft.tags.BlockTags.CLIMBABLE)||!l.noCollision(null,new AABB(at.x-.2,at.y-.1,at.z-.2,at.x+.2,at.y,at.z+.2))){out.add(at);break;}}return out;},
            ()->crawled(l,box,b.offset(0,0,-6)),PittCave.at(b,.5,0,-6.5),at->false,()->{PittGame.clearAll();PittGame.tick(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,p.server));}).thenSucceed();
    }
    @AfterBatch(batch="pitt_everywhere0854") public static void everywhereDone(ServerLevel l){close();}
}
