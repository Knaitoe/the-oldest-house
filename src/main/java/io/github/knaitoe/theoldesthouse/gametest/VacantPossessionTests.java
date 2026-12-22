package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.228, Vacant Possession, played with a real reader: the flat built whole; every piece on the list lifted and set down in the
 * van, what each was hiding there where it stood, the tenant fainter with each; a piece that leaves the reader's arms going back
 * where it stood; the tenant in the last chair, standing when the reader comes close; and the chair either carried down (the window
 * dark) or put back (the light still on), each ending on the street with the docket in the reader's hand.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class VacantPossessionTests {
    private VacantPossessionTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.VACANT_POSSESSION;
    /** A van panel: anything on the van takes what the reader is carrying. */
    private static final BlockPos VAN=new BlockPos(13,VacantSite.GROUND,-5);
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);VacantPossession.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}VacantPossession.clearAll();}
    private static void at(LiteraryTests.Fixture f,ServerPlayer p,double x,double y,double z,float yaw){var b=f.base(P);p.teleportTo(f.level(P),b.getX()+x,b.getY()+y,b.getZ()+z,yaw,0);}
    private static boolean click(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel){var own=f.own(p,P);boolean handled=VacantPossession.click(p,f.base(P),rel,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);return handled;}
    private static boolean carrying(LiteraryTests.Fixture f,ServerPlayer p){return f.own(p,P).contains("Carrying228");}
    private static boolean tenantSeated(LiteraryTests.Fixture f){var t=VacantPossession.tenantActor(f.level(P),f.base(P));return t!=null&&t.position().distanceToSqr(Vec3.atBottomCenterOf(f.base(P).offset(VacantSite.CHAIR_PIECE.at())))<=.05;}
    private static String docket(ServerPlayer p){for(var s:p.getInventory().items)if(s.is(Items.WRITTEN_BOOK)){var c=s.get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null){var all=String.join(" ",c.pages().stream().map(pg->pg.raw().getString()).toList());if(all.contains("REMOVAL DOCKET"))return all;}}return "";}

    /** The flat as built, the reader in it, and everything on the list down in the van, so the tenant is in the last chair. */
    private static GameTestSequence emptied(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        var b=f.base(P);var l=f.level(P);
        var seq=h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-8,b.getY()-8,b.getZ()-20,b.getX()+19,b.getY()+9,b.getZ()+2)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the flat is resident"))
            .thenExecute(()->{
                h.assertTrue(LiteraryRooms.isLiterary(P)&&!LiteraryRooms.outside(P)&&P.isOneShot()&&P.authored(),"a literary flat indoors, one visit, built whole");
                var story=WitnessAccount.Story.of(P.id());h.assertTrue(story!=null&&story.kind.equals("understanding")&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"an understanding story, and the quota derives from the pool");
                h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(VacantSite.LIST)),VacantBlock.Kind.LIST)&&VacantBlock.is(l.getBlockState(b.offset(VacantSite.DOCKET)),VacantBlock.Kind.DOCKET),"the list by the door and the docket in the van");
                for(var piece:VacantSite.PIECES)h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(piece.at())),piece.kind()),"everything on the list where it stands: "+piece.name());
                h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(VacantSite.CHAIR_PIECE.at())),VacantBlock.Kind.CHAIR)&&l.getBlockState(b.offset(2,-1,-8)).is(VacantRegistry.material("boards_new")),"the chair by the window; under the rug the boards are new");
                h.assertTrue(l.getBlockState(b.offset(12,VacantSite.GROUND-1,-7)).is(VacantRegistry.material("van_floor"))&&l.getBlockState(b.offset(9,VacantSite.GROUND-1,-12)).is(VacantRegistry.material("pavement")),"the van at the kerb, the pavement outside the door");
                var text=LiteraryTexts.source(P).get(DataComponents.WRITTEN_BOOK_CONTENT);var all=text==null?"":String.join(" ",text.pages().stream().map(page->page.raw().getString()).toList());
                h.assertTrue(all.contains("Chair")&&all.contains("vacant possession")&&all.contains("nobody in it"),"the list, and what is on the back of it: "+all);
                at(f,p,3.5,0,-7.5,180);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.tenantActor(l,b)!=null&&f.own(p,P).getBoolean("Flat228"),"someone is waiting in the flat, and greets the reader"))
            .thenExecute(()->{
                h.assertTrue(click(f,p,VacantSite.CHAIR_PIECE.at())&&!carrying(f,p)&&VacantPossession.seat(b)==VacantPossession.STANDING,"the chair can wait");
                // 0.4.239: through its door, the flat sounds of someone in there, as loud as they are.
                var heard=VacantPossession.heard(b);h.assertTrue(heard!=null&&heard.carry()==DoorSounds.Carry.SOMEONE&&heard.volume()==1F,"through the door: someone in there: "+heard);
                // The dresser, lifted: pencil marks behind it. Dropped from the reader's arms, it goes back where it stood.
                h.assertTrue(click(f,p,new BlockPos(-2,0,-9))&&carrying(f,p)&&VacantBlock.is(l.getBlockState(b.offset(-2,0,-9)),VacantBlock.Kind.MARKS)&&VacantBlock.is(l.getBlockState(b.offset(-2,1,-9)),VacantBlock.Kind.MARKS),"the dresser in the reader's arms, the marks behind it");
                h.assertTrue(p.getMainHandItem().is(VacantRegistry.PIECE.get()),"the dresser is in the reader's hands");})
            // 0.4.826: the button let go of between one use of a piece and the next.
            .thenIdle(VacantPossession.SAME_PRESS).thenExecute(()->{
                click(f,p,new BlockPos(-2,1,-9));
                h.assertTrue(!carrying(f,p)&&VacantBlock.is(l.getBlockState(b.offset(-2,0,-9)),VacantBlock.Kind.DRESSER)&&!p.getMainHandItem().is(VacantRegistry.PIECE.get()),"the dresser set back where it stood");})
            .thenIdle(VacantPossession.SAME_PRESS).thenExecute(()->{
                click(f,p,new BlockPos(-2,0,-9));h.assertTrue(carrying(f,p),"lifted again");
                for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(VacantRegistry.PIECE.get()))p.getInventory().setItem(i,ItemStack.EMPTY);})
            .thenWaitUntil(()->h.assertTrue(!carrying(f,p)&&VacantBlock.is(l.getBlockState(b.offset(-2,0,-9)),VacantBlock.Kind.DRESSER),"a piece that leaves the reader's arms goes back where it stood"))
            .thenExecute(()->{
                // Everything on the list, down to the van, one at a time: the tenant fainter with each.
                int n=0;
                for(var piece:VacantSite.PIECES){
                    h.assertTrue(click(f,p,piece.at())&&carrying(f,p),"lifted: "+piece.name());
                    if(piece.kind()==VacantBlock.Kind.BED)h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(piece.at())),VacantBlock.Kind.SCRATCHES),"worn places where the bed's legs stood");
                    if(piece.kind()==VacantBlock.Kind.WARDROBE)h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(piece.at().above())),VacantBlock.Kind.SQUARE),"a brighter square where the wardrobe stood");
                    h.assertTrue(click(f,p,VAN)&&!carrying(f,p)&&VacantPossession.inVan(b,piece.kind()),"set down in the van: "+piece.name());
                    n++;var t=VacantPossession.tenantActor(l,b);h.assertTrue(VacantPossession.loaded(b)==n&&t!=null&&t.fade()==n*VacantPossession.FADE_EACH,"fainter with each piece: "+n+" "+(t==null?"gone":t.fade()));
                }
                h.assertTrue(click(f,p,new BlockPos(-2,0,-9))&&f.own(p,P).getBoolean("Marks228"),"the pencil marks read");
                h.assertTrue(click(f,p,new BlockPos(2,-1,-8))&&f.own(p,P).getBoolean("Floor228"),"the new boards read");
                h.assertTrue(VacantPossession.seat(b)==VacantPossession.SITTING&&VacantBlock.is(l.getBlockState(b.offset(13,VacantSite.GROUND,-8)),VacantBlock.Kind.DRESSER),"everything on the list in the van, the dresser at the front, against the bulkhead");
                var faint=VacantPossession.heard(b);h.assertTrue(faint!=null&&faint.carry()==DoorSounds.Carry.SOMEONE&&faint.volume()<1F,"through the door, they are fainter now too: "+faint);
                at(f,p,12.5,VacantSite.GROUND,-3.5,0);})
            .thenWaitUntil(()->h.assertTrue(tenantSeated(f),"in the last chair"))
            .thenExecute(()->at(f,p,5.5,0,-8.5,-90))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.seat(b)==VacantPossession.STOOD,"they stand when the reader comes close: that's the last of it"))
            .thenExecute(()->h.assertTrue(click(f,p,VacantSite.CHAIR_PIECE.at())&&carrying(f,p)&&!VacantBlock.is(l.getBlockState(b.offset(VacantSite.CHAIR_PIECE.at())),VacantBlock.Kind.CHAIR),"the last chair in the reader's arms"));
        return seq;
    }

    @GameTest(template="empty",batch="vacant_carry",timeoutTicks=2400)
    public static void theLastChairCarriedDownLeavesTheFlatDark(GameTestHelper h){
        var f=fixture(h);var p=f.player("vacant_carrier",P);var b=f.base(P);var l=f.level(P);
        emptied(h,f,p)
            .thenExecute(()->{
                h.assertTrue(click(f,p,VAN)&&VacantPossession.seat(b)==VacantPossession.GONE&&VacantPossession.tenantActor(l,b)==null,"the chair in the van, and nobody left in the flat");
                h.assertTrue(l.getBlockState(b.offset(VacantSite.LIVING_BULB)).getValue(VacantBlock.STAGE)==1,"the window goes dark");
                var heard=VacantPossession.heard(b);h.assertTrue(heard!=null&&heard.carry()==DoorSounds.Carry.EMPTY,"through the door now, nothing moving: "+heard);
                var own=f.own(p,P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals("carried_out_the_last_chair")&&!own.getBoolean("Completed"),"ready, not yet finished: "+own);
                at(f,p,12.5,VacantSite.GROUND,-3.5,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed"),"on the street, it is over"))
            .thenExecute(()->{var text=docket(p);h.assertTrue(text.contains("vacant possession")&&text.contains("Carried by: vacant_carrier")&&text.contains("the window was dark"),"the docket in the reader's hand: "+text);
                h.assertTrue(f.data().isCompleted(P.id()),"the flat is finished");})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_carry") public static void carryDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="vacant_keep",timeoutTicks=2400)
    public static void theLastChairPutBackKeepsTheLightOn(GameTestHelper h){
        var f=fixture(h);var p=f.player("vacant_keeper",P);var b=f.base(P);var l=f.level(P);
        emptied(h,f,p)
            .thenIdle(VacantPossession.SAME_PRESS).thenExecute(()->{
                h.assertTrue(click(f,p,VacantSite.CHAIR_PIECE.at().below())&&!carrying(f,p)&&VacantPossession.seat(b)==VacantPossession.KEPT,"the chair put back where it stood");
                h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(VacantSite.CHAIR_PIECE.at())),VacantBlock.Kind.CHAIR)&&tenantSeated(f),"they sit down in it again");
                h.assertTrue(l.getBlockState(b.offset(VacantSite.LIVING_BULB)).getValue(VacantBlock.STAGE)==0,"the light is still on");
                var heard=VacantPossession.heard(b);h.assertTrue(heard!=null&&heard.carry()==DoorSounds.Carry.SOMEONE,"and someone is still in there: "+heard);
                var own=f.own(p,P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals("put_the_chair_back"),"ready: "+own);
                at(f,p,12.5,VacantSite.GROUND,-3.5,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed"),"on the street, it is over"))
            .thenExecute(()->{var text=docket(p);h.assertTrue(text.contains("One chair left in place")&&text.contains("the light was still on"),"the docket in the reader's hand: "+text);})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_keep") public static void keepDone(ServerLevel l){close();}

    /**
     * 0.4.244, aftermath (docs/AFTERMATH_0_4_244.md): the flat comes back to the readers who finished it as each of them left it.
     * The flat itself is empty to the walls, every trace showing, the bulbs off, nobody: as the chair-carrier left it. A reader who put
     * the chair back sees, in their own view, the chair where it stood, the light on and the one who lived here in it; the others do not.
     * Nothing to do and nothing to earn; and a reader who has not finished it, coming in, starts moving day afresh.
     */
    @GameTest(template="empty",batch="vacant_after",timeoutTicks=2400)
    public static void aFinishedFlatComesBackEmptyOrLitAsItWasLeft(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);
        var out=f.player("vacant_after_out",P);finish(f,out,"carried_out_the_last_chair");int credit=WitnessAccount.count(f.data(),out.getUUID());
        ServerPlayer[] kept={null},fresh={null};
        h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-8,b.getY()-8,b.getZ()-20,b.getX()+19,b.getY()+9,b.getZ()+2)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the flat is resident"))
            .thenExecute(()->at(f,out,3.5,0,-7.5,180))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.after(b),"the flat stands as its aftermath"))
            .thenExecute(()->{
                h.assertTrue(VacantBlock.is(l.getBlockState(b.offset(-2,0,-9)),VacantBlock.Kind.MARKS)&&l.getBlockState(b.offset(VacantSite.CHAIR_PIECE.at())).isAir(),"everything gone, the marks showing, the chair gone too");
                h.assertTrue(l.getBlockState(b.offset(VacantSite.LIVING_BULB)).getValue(VacantBlock.STAGE)==1&&VacantPossession.tenantActor(l,b)==null&&VacantPossession.shownTo(l,b,out.getUUID())==null,"the bulbs off and nobody there");
                var heard=VacantPossession.heard(b,f.data(),out.getUUID());h.assertTrue(heard!=null&&heard.carry()==DoorSounds.Carry.EMPTY,"through the door: nothing: "+heard);
                h.assertTrue(Aftermath.returns(f.data(),out.getUUID(),P)==1&&WitnessAccount.count(f.data(),out.getUUID())==credit&&f.own(out,P).getBoolean("Completed"),"the return counted, nothing earned");
                // A second reader, who put the chair back, comes in while the first is still there: the flat stays as it is.
                kept[0]=f.player("vacant_after_kept",P);finish(f,kept[0],"put_the_chair_back");at(f,kept[0],3.5,0,-7.5,180);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.shownTo(l,b,kept[0].getUUID())!=null,"the reader who put the chair back finds someone in it"))
            .thenExecute(()->{
                var figure=VacantPossession.shownTo(l,b,kept[0].getUUID());
                h.assertTrue(VacantPossession.after(b)&&l.getBlockState(b.offset(VacantSite.CHAIR_PIECE.at())).isAir()&&l.getBlockState(b.offset(VacantSite.LIVING_BULB)).getValue(VacantBlock.STAGE)==1,"the flat itself is unchanged for everyone");
                h.assertTrue(figure.owner().filter(kept[0].getUUID()::equals).isPresent()&&figure.broadcastToPlayer(kept[0])&&!figure.broadcastToPlayer(out),"only the one who put the chair back sees who is in it");
                h.assertTrue(figure.fade()==VacantPossession.KEPT_FADE&&figure.position().distanceToSqr(Vec3.atBottomCenterOf(b.offset(VacantSite.CHAIR_PIECE.at())))<=.05,"no more there than when the reader left, and sitting where the chair stood");
                h.assertTrue(VacantPossession.shownTo(l,b,out.getUUID())==null,"the chair-carrier has nobody");
                var mine=VacantPossession.heard(b,f.data(),kept[0].getUUID());var theirs=VacantPossession.heard(b,f.data(),out.getUUID());
                h.assertTrue(mine!=null&&mine.carry()==DoorSounds.Carry.SOMEONE&&mine.volume()==VacantPossession.KEPT_HEARD&&theirs!=null&&theirs.carry()==DoorSounds.Carry.EMPTY,"through the door: someone, faintly, for one; nothing for the other: "+mine+" "+theirs);
                h.assertTrue(Aftermath.returns(f.data(),kept[0].getUUID(),P)==1&&f.own(kept[0],P).getBoolean("Completed"),"their return counted too");
                // Neither reader is ever grouped into the other's crossing of it: an aftermath is each reader's own.
                h.assertTrue(!GroupCrossings.canJoin(f.data(),kept[0].getUUID(),P,null)&&!GroupCrossings.canJoin(f.data(),out.getUUID(),P,null),"nobody follows into an aftermath");
                kept[0].teleportTo(f.level(P),b.getX()+.5,b.getY()+30,b.getZ()+40,0,0);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.shownTo(l,b,kept[0].getUUID())==null,"the figure goes with the reader who saw it"))
            .thenExecute(()->{fresh[0]=f.player("vacant_after_fresh",P);at(f,fresh[0],3.5,0,-7.5,180);})
            .thenWaitUntil(()->h.assertTrue(!VacantPossession.after(b)&&VacantPossession.seat(b)==VacantPossession.STANDING&&VacantBlock.is(l.getBlockState(b.offset(-2,0,-9)),VacantBlock.Kind.DRESSER)&&VacantPossession.tenantActor(l,b)!=null,"someone who has not finished it starts moving day afresh"))
            .thenExecute(()->h.assertTrue(f.own(out,P).getBoolean("Completed")&&WitnessAccount.count(f.data(),out.getUUID())==credit,"the finished reader keeps their ending, and gains nothing"))
            .thenSucceed();
    }
    private static void finish(LiteraryTests.Fixture f,ServerPlayer p,String outcome){
        var own=f.own(p,P);own.putBoolean("Completed",true);own.putBoolean("Ready",true);own.putString("Outcome",outcome);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
        WitnessAccount.resolve(f.data(),p.getUUID(),WitnessAccount.Story.of(P.id()),outcome);
    }
    @AfterBatch(batch="vacant_after") public static void afterDone(ServerLevel l){close();}

    /**
     * 0.4.260: the pieces have weight. The bed carried alone slows the reader, and they jump lower; a second reader with empty hands
     * takes the other end and the weight is shared, a third of it each; walking apart lets go; the lamp needs nobody's help; and set
     * down, it weighs nothing at all.
     */
    @GameTest(template="empty",batch="vacant_weight",timeoutTicks=2400)
    public static void aHeavyPieceIsSharedWithASecondPairOfHands(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);
        var p=f.player("vacant_lifter",P);var q=f.player("vacant_helper",P);
        var bed=VacantSite.piece(VacantBlock.Kind.BED);var lamp=VacantSite.piece(VacantBlock.Kind.LAMP);
        var heavy=VacantPossession.Weight.HEAVY;
        h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-8,b.getY()-8,b.getZ()-20,b.getX()+19,b.getY()+9,b.getZ()+2)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the flat is resident"))
            .thenExecute(()->{at(f,p,3.5,0,-7.5,180);at(f,q,3.5,0,-9.5,0);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.tenantActor(l,b)!=null,"moving day has begun"))
            .thenExecute(()->{
                h.assertTrue(VacantPossession.weight(VacantBlock.Kind.BED)==heavy&&VacantPossession.weight(VacantBlock.Kind.TABLE)==VacantPossession.Weight.MEDIUM&&VacantPossession.weight(VacantBlock.Kind.LAMP)==VacantPossession.Weight.LIGHT,"the bed heavy, the table a weight, the lamp light");
                h.assertTrue(click(f,p,bed.at())&&carrying(f,p),"the bed lifted");})
            .thenWaitUntil(()->h.assertTrue(Math.abs(VacantPossession.burden(p)-(1+heavy.speed))<1e-6&&Math.abs(VacantPossession.jumpBurden(p)-(1+heavy.jump))<1e-6,"carried alone, the bed slows the reader and they jump lower: "+VacantPossession.burden(p)+" "+VacantPossession.jumpBurden(p)))
            .thenExecute(()->{
                q.getInventory().setItem(q.getInventory().selected,new ItemStack(Items.BREAD));
                h.assertTrue(VacantPossession.help(q,p)&&VacantPossession.helpers(b,p.getUUID()).isEmpty(),"not with their hands full");
                q.getInventory().setItem(q.getInventory().selected,ItemStack.EMPTY);
                h.assertTrue(VacantPossession.help(q,p)&&VacantPossession.helpers(b,p.getUUID()).equals(java.util.List.of(q.getUUID())),"the helper takes the other end");})
            .thenWaitUntil(()->h.assertTrue(Math.abs(VacantPossession.burden(p)-(1+heavy.speed/3))<1e-6&&Math.abs(VacantPossession.burden(q)-(1+heavy.speed/3))<1e-6,"the weight shared, a third each: "+VacantPossession.burden(p)+" "+VacantPossession.burden(q)))
            .thenExecute(()->at(f,q,12.5,VacantSite.GROUND,-3.5,0))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.helpers(b,p.getUUID()).isEmpty()&&VacantPossession.burden(q)==1&&Math.abs(VacantPossession.burden(p)-(1+heavy.speed))<1e-6,"walking apart lets go: all the weight back on the lifter"))
            .thenIdle(VacantPossession.SAME_PRESS).thenExecute(()->h.assertTrue(click(f,p,bed.at())&&!carrying(f,p),"the bed set back where it stood"))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.burden(p)==1&&VacantPossession.jumpBurden(p)==1,"set down, it weighs nothing"))
            .thenExecute(()->{
                at(f,q,3.5,0,-9.5,0);
                h.assertTrue(click(f,p,lamp.at())&&carrying(f,p),"the lamp lifted");
                h.assertTrue(VacantPossession.help(q,p)&&VacantPossession.helpers(b,p.getUUID()).isEmpty(),"the lamp needs nobody's help");})
            .thenWaitUntil(()->h.assertTrue(Math.abs(VacantPossession.burden(p)-(1+VacantPossession.Weight.LIGHT.speed))<1e-6&&VacantPossession.jumpBurden(p)==1,"the lamp barely slows anyone, and costs no jump"))
            .thenExecute(()->{q.teleportTo(l,b.getX()+.5,b.getY()+30,b.getZ()+40,0,0);p.teleportTo(l,b.getX()+.5,b.getY()+30,b.getZ()+42,0,0);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.burden(p)==1&&!carrying(f,p),"out of the flat, the piece goes back and its weight with it"))
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_weight") public static void weightDone(ServerLevel l){close();}

    /**
     * 0.4.811 (the owner: "Furniture in moving day should be able to be physically dragged through the house. A second or third player
     * should be able to help the first player. I'm not sure why it shrinks like this in the truck."): the table lifted is out in the
     * world at its own size, ahead of the one who lifted it, and follows them through the flat; a second reader takes hold of it by
     * using it; used anywhere but the van or where it stood, it stays in the carrier's hands; dragged to the van and used there, it is
     * set down in the van and is gone from the street. Nothing is drawn in the hand.
     */
    @GameTest(template="empty",batch="vacant_drag",timeoutTicks=3000)
    public static void aPieceIsDraggedThroughTheFlatAndHelped(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);
        var p=f.player("vacant_dragger",P);var q=f.player("vacant_other_end",P);
        var table=VacantSite.piece(VacantBlock.Kind.TABLE);
        VacantPiece[] piece={null};Vec3[] was={null};
        h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-8,b.getY()-8,b.getZ()-20,b.getX()+19,b.getY()+9,b.getZ()+2)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the flat is resident"))
            .thenExecute(()->{at(f,p,3.5,0,-7.5,180);at(f,q,4.5,0,-9.5,0);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.tenantActor(l,b)!=null,"moving day has begun"))
            .thenExecute(()->{
                h.assertTrue(click(f,p,table.at())&&carrying(f,p),"the table lifted");
                piece[0]=VacantPiece.of(l,b,VacantBlock.Kind.TABLE);
                h.assertTrue(piece[0]!=null&&p.getUUID().equals(piece[0].carrier())&&piece[0].kind()==VacantBlock.Kind.TABLE,"the table is out in the world, held by the one who lifted it");
                h.assertTrue(!VacantBlock.is(l.getBlockState(b.offset(table.at())),VacantBlock.Kind.TABLE),"and not where it stood");})
            .thenWaitUntil(()->h.assertTrue(piece[0].position().distanceTo(p.position())<2.2&&piece[0].position().distanceTo(p.position())>.8,"pulled up ahead of the one who has hold of it: "+piece[0].position().subtract(p.position())))
            .thenExecute(()->{was[0]=piece[0].position();at(f,p,-.5,0,-10.5,90);})
            .thenWaitUntil(()->h.assertTrue(piece[0].position().distanceTo(p.position())<2.2,"table brought to the bedroom doorway"))
            .thenExecute(()->at(f,p,-.5,0,-13.5,180))
            .thenWaitUntil(()->h.assertTrue(piece[0].position().distanceTo(p.position())<2.2&&piece[0].getZ()<b.getZ()-12,"through the actual bedroom doorway"))
            .thenExecute(()->at(f,p,3.5,0,-13.5,-90))
            .thenWaitUntil(()->h.assertTrue(piece[0].position().distanceTo(p.position())<2.2&&piece[0].position().distanceTo(was[0])>3,"dragged along through the flat: "+piece[0].position().subtract(p.position())))
            .thenExecute(()->{
                at(f,q,3.5,0,-14.5,180);
                h.assertTrue(piece[0].interact(q,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction()&&VacantPossession.helpers(b,p.getUUID()).equals(java.util.List.of(q.getUUID())),"a second reader takes hold of it by using it");
                h.assertTrue(piece[0].interact(p,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction()&&carrying(f,p)&&!piece[0].isRemoved(),"used in the middle of the flat, it stays in the carrier's hands");})
            .thenIdle(VacantPossession.SAME_PRESS).thenExecute(()->{
                h.assertTrue(piece[0].interact(q,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction()&&VacantPossession.helpers(b,p.getUUID()).isEmpty(),"and the second reader lets go again");
                at(f,p,-.5,0,-14.5,90);})
            .thenWaitUntil(()->h.assertTrue(piece[0].position().distanceTo(p.position())<2.2,"back at the bedroom doorway"))
            .thenExecute(()->at(f,p,-.5,0,-10.5,0))
            .thenWaitUntil(()->h.assertTrue(piece[0].getZ()>b.getZ()-11.5,"through the bedroom doorway on the way out"))
            .thenExecute(()->at(f,p,.5,0,-7.5,0))
            .thenWaitUntil(()->h.assertTrue(piece[0].position().distanceTo(p.position())<2.2&&Math.abs(piece[0].getX()-(b.getX()+.5))<.05,"across the living room and aligned with the open door"))
            .thenExecute(()->at(f,p,.5,0,-2.5,0))
            .thenWaitUntil(()->h.assertTrue(piece[0].getZ()>b.getZ()-4,"out the flat's door: "+piece[0].cell()+" / "+piece[0].position().subtract(Vec3.atLowerCornerOf(b))))
            // Along the landing between the rail over the well and the front wall: the rail's end post stands in the way at z -1.5.
            .thenExecute(()->at(f,p,-4.5,0,-.5,90))
            .thenWaitUntil(()->h.assertTrue(piece[0].getX()<b.getX()-3.6,"at the stairs: "+piece[0].position().subtract(Vec3.atLowerCornerOf(b))+" reader "+p.position().subtract(Vec3.atLowerCornerOf(b))))
            .thenExecute(()->at(f,p,-4.5,VacantSite.GROUND,-6.5,180))
            .thenWaitUntil(()->h.assertTrue(piece[0].getY()<b.getY()-3.8&&piece[0].getZ()<b.getZ()-5.5,"down the stairs"))
            .thenExecute(()->at(f,p,4.5,VacantSite.GROUND,-6.5,-90))
            .thenWaitUntil(()->h.assertTrue(piece[0].getX()>b.getX()+3&&Math.abs(piece[0].getZ()-(b.getZ()-6.5))<.05,"through the downstairs hall and aligned with the front door"))
            .thenExecute(()->at(f,p,9.6,VacantSite.GROUND,-6.5,-90))
            .thenWaitUntil(()->h.assertTrue(VacantSite.van(piece[0].cell()),"dragged into the van: "+piece[0].cell()))
            .thenExecute(()->h.assertTrue(piece[0].interact(p,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction()&&!carrying(f,p)&&VacantPossession.inVan(b,VacantBlock.Kind.TABLE),"used in the van, it is set down there"))
            .thenWaitUntil(()->h.assertTrue(piece[0].isRemoved()&&VacantPiece.of(l,b,VacantBlock.Kind.TABLE)==null,"and is gone from the street"))
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_drag") public static void dragDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.826
    /** Moving day begun: the flat resident, whoever comes into it in it, and someone waiting there. */
    private static GameTestSequence begun(GameTestHelper h,LiteraryTests.Fixture f,Runnable in){return begun(h,f,in,()->h.assertTrue(VacantPossession.tenantActor(f.level(P),f.base(P))!=null,"moving day has begun"));}
    private static GameTestSequence begun(GameTestHelper h,LiteraryTests.Fixture f,Runnable in,Runnable until){
        var b=f.base(P);var l=f.level(P);
        return h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-8,b.getY()-8,b.getZ()-20,b.getX()+19,b.getY()+9,b.getZ()+2)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the flat is resident")).thenExecute(in).thenWaitUntil(until);
    }
    private static boolean stands(LiteraryTests.Fixture f,VacantBlock.Kind kind){return VacantBlock.is(f.level(P).getBlockState(f.base(P).offset(VacantSite.piece(kind).at())),kind);}
    /** Everything on the list down in the van, carried there by one reader. */
    private static void allDown(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){for(var piece:VacantSite.PIECES)h.assertTrue(click(f,p,piece.at())&&click(f,p,VAN)&&!carrying(f,p),"in the van: "+piece.name());}
    /** A use of a piece somebody has hold of, whoever they are. */
    private static void use(LiteraryTests.Fixture f,ServerPlayer p,VacantBlock.Kind kind){var piece=VacantPiece.of(f.level(P),f.base(P),kind);if(piece!=null)p.interactOn(piece,InteractionHand.MAIN_HAND);}
    private static int count(ServerPlayer p,net.minecraft.world.item.Item item){return p.getInventory().countItem(item);}
    private static String witness(LiteraryTests.Fixture f,ServerPlayer p){return String.join(" ",WitnessAccount.book(f.data(),p.getUUID(),p.getGameProfile().getName(),false).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}

    /**
     * A hand still on the button is not a second use. Held down, it uses whatever is in front of the reader again every fifth of a second,
     * and that is the chair they have just lifted, an arm's length from where it stood. The second use set it down there again, and that
     * was the ending, which nobody had chosen.
     */
    @GameTest(template="empty",batch="vacant_held_chair",timeoutTicks=2400)
    public static void aHeldButtonDoesNotPutTheLastChairBack(GameTestHelper h){
        var f=fixture(h);var p=f.player("vacant_held",P);var b=f.base(P);
        var seq=emptied(h,f,p);
        for(int i=0;i<10;i++)seq=seq.thenIdle(4).thenExecute(()->use(f,p,VacantBlock.Kind.CHAIR));
        seq.thenExecute(()->{var own=f.own(p,P);h.assertTrue(VacantPossession.seat(b)==VacantPossession.STOOD&&carrying(f,p)&&!own.getBoolean("Ready"),
                "the chair is still in the arms of a reader who has not let go of the button: seat "+VacantPossession.seat(b)+", ending \""+own.getString("Outcome")+"\"");})
            .thenIdle(12).thenExecute(()->{use(f,p,VacantBlock.Kind.CHAIR);
                h.assertTrue(VacantPossession.seat(b)==VacantPossession.KEPT&&!carrying(f,p)&&f.own(p,P).getString("Outcome").equals("put_the_chair_back"),"used again, it is back where it stood");})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_held_chair") public static void heldChairDone(ServerLevel l){close();}

    /** The same of everything else a hand does there: what was put back is not lifted again, the other end is not let go of again, and nothing talks over what the tenant says as a piece goes into the van. */
    @GameTest(template="empty",batch="vacant_held_piece",timeoutTicks=2400)
    public static void aHeldButtonIsOneUse(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var p=f.player("vacant_holder",P);var q=f.player("vacant_hand",P);
        var table=VacantSite.piece(VacantBlock.Kind.TABLE);var bed=VacantSite.piece(VacantBlock.Kind.BED);var wrong=new ArrayList<String>();
        begun(h,f,()->{at(f,p,3.5,0,-8.5,180);at(f,q,1.5,0,-13.5,180);})
            .thenExecute(()->h.assertTrue(click(f,p,table.at())&&carrying(f,p),"the table lifted"))
            .thenIdle(12).thenExecute(()->{use(f,p,VacantBlock.Kind.TABLE);h.assertTrue(!carrying(f,p)&&stands(f,VacantBlock.Kind.TABLE),"put back where it stood");})
            .thenIdle(4).thenExecute(()->{click(f,p,table.at());if(carrying(f,p)){wrong.add("the table just put back was lifted again");click(f,p,table.at());}})
            .thenExecute(()->{at(f,p,2.5,0,-13.5,180);h.assertTrue(click(f,p,bed.at())&&carrying(f,p),"the bed lifted");})
            .thenIdle(3).thenExecute(()->{use(f,q,VacantBlock.Kind.BED);h.assertTrue(VacantPossession.helpers(b,p.getUUID()).equals(List.of(q.getUUID())),"the other end taken");})
            .thenIdle(4).thenExecute(()->{use(f,q,VacantBlock.Kind.BED);if(VacantPossession.helpers(b,p.getUUID()).isEmpty())wrong.add("the other end was let go of again");})
            .thenIdle(12).thenExecute(()->{NativeTestPlayers.messages(p);h.assertTrue(click(f,p,VAN)&&!carrying(f,p)&&VacantPossession.inVan(b,VacantBlock.Kind.BED),"the bed set down in the van");})
            .thenIdle(4).thenExecute(()->{click(f,p,VacantSite.SLOTS.getFirst());NativeTestPlayers.flush(p);var told=NativeTestPlayers.messages(p);h.assertTrue(told.stream().anyMatch(s->s.contains("That's one.")),"the tenant says something: "+told);
                if(told.contains("It's in the van."))wrong.add("what the tenant said was talked over");})
            .thenExecute(()->h.assertTrue(wrong.isEmpty(),"one press is one use: "+wrong))
            .thenIdle(12).thenExecute(()->{NativeTestPlayers.messages(p);click(f,p,VacantSite.SLOTS.getFirst());NativeTestPlayers.flush(p);var told=NativeTestPlayers.messages(p);h.assertTrue(told.contains("It's in the van."),"and a press of its own is answered: "+told);})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_held_piece") public static void heldPieceDone(ServerLevel l){close();}

    /**
     * A reader who leaves the game with the wardrobe in their arms, and whose flat has been left since, or whose server has started
     * again: the flat they come back to has everything in it, the wardrobe too, so there is none in their arms and what they had in
     * their hand before is there. It was in both places, and nothing of it was drawn.
     */
    @GameTest(template="empty",batch="vacant_quit",timeoutTicks=2400)
    public static void aPieceIsNotCarriedOutOfTheGame(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var id=UUID.randomUUID();ServerPlayer[] p={null};var wardrobe=VacantSite.piece(VacantBlock.Kind.WARDROBE);
        Runnable in=()->{p[0]=NativeTestPlayers.survival(h,"vacant_quitter",id);f.players.add(p[0]);};
        java.util.function.Consumer<String> out=when->{
            boolean lifted=click(f,p[0],wardrobe.at());h.assertTrue(lifted&&carrying(f,p[0])&&!stands(f,VacantBlock.Kind.WARDROBE),"the wardrobe lifted "+when+": "+lifted+", carried "+carrying(f,p[0])+", standing "+stands(f,VacantBlock.Kind.WARDROBE)+", in hand "+p[0].getMainHandItem()+", at "+p[0].position().subtract(Vec3.atLowerCornerOf(b)));
            f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);};
        java.util.function.Consumer<String> whole=when->h.assertTrue(stands(f,VacantBlock.Kind.WARDROBE)&&!carrying(f,p[0])&&count(p[0],VacantRegistry.PIECE.get())==0&&count(p[0],Items.DIAMOND)==3&&VacantPossession.burden(p[0])==1,
            when+", the wardrobe is where it stood and their own things are in their hands: standing "+stands(f,VacantBlock.Kind.WARDROBE)+", carried "+carrying(f,p[0])+", in hand "+p[0].getMainHandItem()+", slowed to "+VacantPossession.burden(p[0]));
        begun(h,f,()->{in.run();f.arrive(p[0],P);at(f,p[0],5.5,0,-14.5,180);p[0].getInventory().setItem(p[0].getInventory().selected,new ItemStack(Items.DIAMOND,3));})
            .thenExecute(()->out.accept("the first time"))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.seat(b)==-1,"the flat has been left"))
            .thenExecute(in).thenIdle(5).thenExecute(()->whole.accept("back in a flat that was left"))
            .thenIdle(1).thenExecute(()->{out.accept("again");VacantPossession.clearAll();in.run();})
            .thenIdle(5).thenExecute(()->whole.accept("back on a server that has started again"))
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_quit") public static void quitDone(ServerLevel l){close();}

    /** The same with others in the flat: whoever had the wardrobe, and has left the game or died with it, does not take it from those who are still there; and a reader who comes back to them comes back with their own things. */
    @GameTest(template="empty",batch="vacant_gone",timeoutTicks=2400)
    public static void aCarrierWhoIsGoneLeavesThePieceToTheOthers(GameTestHelper h){
        var f=fixture(h);var id=UUID.randomUUID();ServerPlayer[] p={null,null,null};var wardrobe=VacantSite.piece(VacantBlock.Kind.WARDROBE);
        begun(h,f,()->{for(int i=0;i<3;i++){p[i]=NativeTestPlayers.survival(h,"vacant_gone"+i,i==0?id:UUID.randomUUID());f.players.add(p[i]);f.arrive(p[i],P);at(f,p[i],3.5+i,0,-14.5,180);}
                p[0].getInventory().setItem(p[0].getInventory().selected,new ItemStack(Items.DIAMOND,3));})
            .thenExecute(()->{h.assertTrue(click(f,p[0],wardrobe.at())&&carrying(f,p[0]),"the first lifts the wardrobe");f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);})
            .thenIdle(5).thenExecute(()->{
                h.assertTrue(stands(f,VacantBlock.Kind.WARDROBE),"the first has left the game: the wardrobe is where it stood, for the others");
                h.assertTrue(click(f,p[1],wardrobe.at())&&carrying(f,p[1])&&!stands(f,VacantBlock.Kind.WARDROBE),"the second lifts it");
                p[0]=NativeTestPlayers.survival(h,"vacant_gone0",id);f.players.add(p[0]);})
            .thenIdle(5).thenExecute(()->{
                h.assertTrue(!carrying(f,p[0])&&count(p[0],VacantRegistry.PIECE.get())==0&&count(p[0],Items.DIAMOND)==3,"the first comes back with their own things: "+p[0].getMainHandItem());
                h.assertTrue(carrying(f,p[1])&&!stands(f,VacantBlock.Kind.WARDROBE),"and the wardrobe is still the second's");
                p[1].hurt(p[1].damageSources().genericKill(),Float.MAX_VALUE);h.assertTrue(!p[1].isAlive(),"the second dies with it");})
            .thenIdle(5).thenExecute(()->{
                h.assertTrue(stands(f,VacantBlock.Kind.WARDROBE),"and it is where it stood again");
                h.assertTrue(click(f,p[2],wardrobe.at())&&carrying(f,p[2]),"for the third to lift");})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_gone") public static void goneDone(ServerLevel l){close();}

    /** Through the House's door, which decides whose flat it opens onto, and in. */
    private static void through(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        var e=SceneInstances.enter(p,P);h.assertTrue(e.door()!=null&&e.copy()==0,p.getGameProfile().getName()+" goes into the flat the others are in: "+e);f.arrive(p,P);VignetteThreads.arrived(p,P);
    }
    /**
     * The owner: "A second or third player should be able to help the first player." Three readers who come through its door while a flat
     * is being emptied are in the one flat: whoever lifts, and two more pairs of hands. The next goes to another flat; and so does
     * anybody who comes when the last chair has been dealt with, for there is nothing left there to do. One of the three who had stepped
     * out while that was done goes back in, and down for the docket.
     */
    @GameTest(template="empty",batch="vacant_party",timeoutTicks=2400)
    public static void friendsEmptyTheFlatTogether(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);SceneInstances.fixtureCap(1);
        h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),P),"the House builds the flat");f.built.add(P);
        var p=new ServerPlayer[5];for(int i=0;i<5;i++){p[i]=NativeTestPlayers.survival(h,"vacant_friend"+i);f.players.add(p[i]);f.leave(p[i]);}
        var bed=VacantSite.piece(VacantBlock.Kind.BED);
        begun(h,f,()->{through(h,f,p[0]);at(f,p[0],2.5,0,-13.5,180);})
            .thenExecute(()->{
                through(h,f,p[1]);at(f,p[1],1.5,0,-13.5,180);through(h,f,p[2]);at(f,p[2],3.5,0,-13.5,180);
                var fourth=SceneInstances.enter(p[3],P);h.assertTrue(fourth.copy()!=0,"a fourth goes to another flat: "+fourth);
                h.assertTrue(click(f,p[0],bed.at())&&carrying(f,p[0]),"the bed lifted");})
            .thenIdle(3).thenExecute(()->{use(f,p[1],VacantBlock.Kind.BED);use(f,p[2],VacantBlock.Kind.BED);
                h.assertTrue(VacantPossession.helpers(b,p[0].getUUID()).equals(List.of(p[1].getUUID(),p[2].getUUID())),"two more pairs of hands on it");})
            .thenIdle(3).thenExecute(()->{
                h.assertTrue(Math.abs(VacantPossession.burden(p[0])-(1+VacantPossession.Weight.HEAVY.speed/6))<1e-6,"a sixth of the weight each: "+VacantPossession.burden(p[0]));
                h.assertTrue(click(f,p[0],VAN)&&VacantPossession.inVan(b,VacantBlock.Kind.BED),"down in the van");
                for(var piece:VacantSite.PIECES)if(piece!=bed)h.assertTrue(click(f,p[1],piece.at())&&click(f,p[1],VAN),"in the van: "+piece.name());
                for(int i=0;i<3;i++)at(f,p[i],11.5+i,VacantSite.GROUND,-3.5,0);})
            .thenWaitUntil(()->h.assertTrue(tenantSeated(f),"in the last chair"))
            .thenExecute(()->{at(f,p[2],5.5,0,-8.5,-90);at(f,p[1],.5,0,-3,180);at(f,p[0],-.5,0,-3,180);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.seat(b)==VacantPossession.STOOD,"that's the last of it"))
            .thenExecute(()->{h.assertTrue(click(f,p[2],VacantSite.CHAIR_PIECE.at())&&carrying(f,p[2]),"the chair in the third reader's arms");f.leave(p[1]);})
            .thenIdle(12).thenExecute(()->{
                h.assertTrue(click(f,p[2],VacantSite.CHAIR_PIECE.at())&&VacantPossession.seat(b)==VacantPossession.KEPT,"and back where it stood");
                var late=SceneInstances.enter(p[4],P);h.assertTrue(late.copy()!=0,"nobody new goes into a flat that is done: "+late);
                var back=SceneInstances.enter(p[1],P);h.assertTrue(back.door()!=null&&back.copy()==0,"one of the three, who had stepped out, goes back in: "+back);f.arrive(p[1],P);
                at(f,p[1],12.5,VacantSite.GROUND,-3.5,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[1],P).getBoolean("Completed"),"on the street, it is over"))
            .thenExecute(()->{var text=docket(p[1]);h.assertTrue(text.contains("Carried by: vacant_friend1")&&text.contains("vacant_friend2 picked it up, and then put it back where it had stood")&&text.contains("the light was still on"),"the docket in the hand of a reader who was there: "+text);
                var account=witness(f,p[1]);h.assertTrue(account.contains("vacant_friend0 and vacant_friend2 were there with me, taking the other end of the heavy things."),"and their account says who had the other end: "+account);})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_party") public static void partyDone(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();close();}

    /** Two in the flat, and one of them takes the last chair down: the other's account and Witness line say who did, not that they did it themselves. */
    @GameTest(template="empty",batch="vacant_whose",timeoutTicks=2400)
    public static void onlyWhoeverTookTheChairDownSaysTheyDid(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var p=f.player("vacant_taker",P);var q=f.player("vacant_with_them",P);
        begun(h,f,()->{at(f,p,3.5,0,-7.5,180);at(f,q,12.5,VacantSite.GROUND,-3.5,0);})
            .thenExecute(()->{allDown(h,f,p);at(f,p,12.5,VacantSite.GROUND,-2.5,0);})
            .thenWaitUntil(()->h.assertTrue(tenantSeated(f),"in the last chair"))
            .thenExecute(()->at(f,p,5.5,0,-8.5,-90))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.seat(b)==VacantPossession.STOOD,"that's the last of it"))
            .thenExecute(()->{h.assertTrue(click(f,p,VacantSite.CHAIR_PIECE.at())&&click(f,p,VAN)&&VacantPossession.seat(b)==VacantPossession.GONE,"the chair in the van");at(f,p,12.5,VacantSite.GROUND,-2.5,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&f.own(q,P).getBoolean("Completed"),"over for both of them"))
            .thenExecute(()->{
                var mine=docket(p);var theirs=docket(q);
                h.assertTrue(mine.contains("I carried it down myself."),"the one who took it down: "+mine);
                h.assertTrue(!theirs.contains("I carried it down myself.")&&theirs.contains("vacant_taker carried it down."),"the one who was with them: "+theirs);
                h.assertTrue(witness(f,p).contains("What happened to the chair was up to me."),"whoever chose says so: "+witness(f,p));
                h.assertTrue(witness(f,q).contains("What happened to the chair was up to vacant_taker."),"whoever did not says whose choice it was: "+witness(f,q));})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_whose") public static void whoseDone(ServerLevel l){close();}

    /**
     * Three in the flat, and two of them drop out of the game before the end. The one who comes back while their friend is still there finds
     * the last chair dealt with, and it is over for them as well: they go down for the docket. The one who comes back when everybody has
     * gone finds moving day beginning again, not an empty flat with nobody in it and nothing left to do.
     */
    @GameTest(template="empty",batch="vacant_back",timeoutTicks=2400)
    public static void whoeverDropsOutCanStillFinish(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);var p=f.player("vacant_stayed",P);UUID[] id={UUID.randomUUID(),UUID.randomUUID()};ServerPlayer[] q={null,null};
        java.util.function.IntConsumer in=i->{q[i]=NativeTestPlayers.survival(h,"vacant_dropped"+i,id[i]);f.players.add(q[i]);},out=i->{f.players.remove(q[i]);NativeTestPlayers.remove(q[i]);};
        begun(h,f,()->{at(f,p,3.5,0,-7.5,180);for(int i=0;i<2;i++){in.accept(i);f.arrive(q[i],P);at(f,q[i],.5+i,0,-14.5,180);}})
            .thenExecute(()->{allDown(h,f,p);out.accept(0);out.accept(1);at(f,p,12.5,VacantSite.GROUND,-2.5,0);})
            .thenWaitUntil(()->h.assertTrue(tenantSeated(f),"in the last chair"))
            .thenExecute(()->at(f,p,5.5,0,-8.5,-90))
            .thenWaitUntil(()->h.assertTrue(VacantPossession.seat(b)==VacantPossession.STOOD,"that's the last of it"))
            .thenExecute(()->{h.assertTrue(click(f,p,VacantSite.CHAIR_PIECE.at())&&click(f,p,VAN)&&VacantPossession.seat(b)==VacantPossession.GONE,"the chair in the van");in.accept(0);})
            .thenIdle(3).thenExecute(()->{var own=f.own(q[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals("carried_out_the_last_chair"),"back in the flat, it is over for the one who dropped out too: "+own);
                at(f,q[0],12.5,VacantSite.GROUND,-3.5,0);at(f,p,12.5,VacantSite.GROUND,-2.5,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&f.own(q[0],P).getBoolean("Completed"),"on the street, over for both"))
            .thenExecute(()->{var text=docket(q[0]);h.assertTrue(text.contains("vacant_stayed carried it down."),"and they know who took it down: "+text);f.leave(p);f.leave(q[0]);})
            .thenIdle(3).thenExecute(()->{h.assertTrue(VacantPossession.seat(b)==VacantPossession.GONE,"nobody in the flat, as it was left");in.accept(1);})
            .thenIdle(3).thenExecute(()->h.assertTrue(VacantPossession.seat(b)==VacantPossession.STANDING&&VacantPossession.tenantActor(l,b)!=null&&stands(f,VacantBlock.Kind.WARDROBE)&&stands(f,VacantBlock.Kind.CHAIR)&&!f.own(q[1],P).getBoolean("Ready"),
                "the last to come back finds moving day beginning again: seat "+VacantPossession.seat(b)+", the wardrobe standing "+stands(f,VacantBlock.Kind.WARDROBE)))
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_back") public static void backDone(ServerLevel l){close();}

    /** A flat takes three, and whoever has finished it still comes back to it alone: nobody begins another moving day round them, and they do not walk in on somebody else's. */
    @GameTest(template="empty",batch="vacant_alone",timeoutTicks=2400)
    public static void whoeverHasFinishedItComesBackAlone(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);SceneInstances.fixtureCap(1);
        h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),P),"the House builds the flat");f.built.add(P);
        var done=NativeTestPlayers.survival(h,"vacant_finished");var fresh=NativeTestPlayers.survival(h,"vacant_new");for(var p:List.of(done,fresh)){f.players.add(p);f.leave(p);}
        finish(f,done,"carried_out_the_last_chair");
        begun(h,f,()->through(h,f,done),()->h.assertTrue(VacantPossession.after(b),"the flat stands as they left it"))
            .thenExecute(()->{var e=SceneInstances.enter(fresh,P);h.assertTrue(e.copy()!=0,"nobody new goes into it while they are there: "+e);f.leave(done);})
            .thenIdle(2).thenExecute(()->{through(h,f,fresh);at(f,fresh,3.5,0,-7.5,180);})
            .thenWaitUntil(()->h.assertTrue(VacantPossession.tenantActor(f.level(P),b)!=null&&stands(f,VacantBlock.Kind.WARDROBE),"when they have gone it is moving day for whoever comes next"))
            .thenExecute(()->{var e=SceneInstances.enter(done,P);h.assertTrue(e.copy()!=0,"and whoever has finished it does not walk in on that: "+e);})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_alone") public static void aloneDone(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();close();}

    /** A reader who comes in when everything on the list is in the van is not asked to take it there. */
    @GameTest(template="empty",batch="vacant_late",timeoutTicks=2400)
    public static void whoeverComesLateIsNotAskedForWhatIsDone(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var p=f.player("vacant_early",P);ServerPlayer[] q={null};
        begun(h,f,()->at(f,p,3.5,0,-7.5,180))
            .thenExecute(()->{allDown(h,f,p);h.assertTrue(VacantPossession.seat(b)==VacantPossession.SITTING,"everything on the list in the van");at(f,p,12.5,VacantSite.GROUND,-3.5,0);
                q[0]=f.player("vacant_late",P);NativeTestPlayers.messages(q[0]);at(f,q[0],.5,0,-14.5,180);})
            .thenIdle(5).thenExecute(()->{var told=NativeTestPlayers.messages(q[0]);h.assertTrue(told.stream().noneMatch(s->s.contains("It all goes down to the van")),"nobody asks for what is done: "+told);})
            .thenSucceed();
    }
    @AfterBatch(batch="vacant_late") public static void lateDone(ServerLevel l){close();}

    /** The line about the boards under the rug is spelled as the rest of the House's are, the American way. */
    @GameTest(template="empty",batch="vacant_said",timeoutTicks=100)
    public static void theBoardsUnderTheRugAreAColor(GameTestHelper h){
        var line=VacantTexts.trace(VacantBlock.Kind.RUG);h.assertTrue(line.contains(" color "),"color, not colour: "+line);
        h.succeed();
    }
}
