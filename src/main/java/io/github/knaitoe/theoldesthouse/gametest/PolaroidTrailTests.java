package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.204, the Polaroid Trail, played through its own controller with real readers in it: the balloon tag with the reader's
 * name and every way on shut; the creek photographed from the culvert, the photograph taken from under its balloon and the
 * look back down the sightline that opens the grate; looking at the flash, which puts the reader back on the porch; the
 * crawlspace's bowl and bed of clothes and the hatch; the cinema's four flashes, the one behind coming nearer, and turning round;
 * and the trench in the pines, looking straight up, and the album. 0.4.830: and with friends on the same trail: each has their own
 * photographs, their own film and the one behind them where that film has them, and what is there follows from who is there.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class PolaroidTrailTests {
    private PolaroidTrailTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.POLAROID_TRAIL;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}

    private static int count(ServerPlayer p,Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}
    private static int state(LiteraryTests.Fixture f,ServerPlayer p,String id){return PolaroidTrail.state(f.own(p,P),id);}
    /** Brings a photograph's next moment to now: the flash, if it is charging, or the photograph left, if it is developing. */
    private static void due(LiteraryTests.Fixture f,ServerPlayer p,String id){
        var own=f.own(p,P);var t=PolaroidTrail.find(own,id);if(t==null)throw new GameTestAssertException("no photograph "+id);
        t.putLong("At",f.out.getGameTime());t.putBoolean("Charged",true);own.putLong("LastFlash204",0);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
    }
    /** Stands the reader at a place in the trail facing a way (yaw), level. */
    private static void stand(LiteraryTests.Fixture f,ServerPlayer p,double x,double y,double z,float yaw,float pitch){f.at(p,P,x,y,z);p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(pitch);}
    /** Stands the reader back where a photograph was taken of them and turns them to the camera. */
    private static void lookBack(LiteraryTests.Fixture f,ServerPlayer p,String id){
        var t=PolaroidTrail.find(f.own(p,P),id);f.at(p,P,t.getDouble("SX"),t.getDouble("SY"),t.getDouble("SZ"));
        p.lookAt(EntityAnchorArgument.Anchor.EYES,PolaroidTrail.at(f.base(P),PolaroidTrail.shot(id).node()));
    }
    /** One whole photograph: the flash with the reader turned away, the photograph left, and picked up. A camera already further along (a busy server) is taken from where it is. */
    private static GameTestSequence photograph(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p,GameTestSequence seq,String id){
        return seq.thenExecute(()->{if(state(f,p,id)==0)due(f,p,id);})
            .thenWaitUntil(()->h.assertTrue(state(f,p,id)>=1,"the flash goes off for "+id+" and the reader is not caught"))
            .thenExecute(()->{if(state(f,p,id)==1)due(f,p,id);})
            .thenWaitUntil(()->h.assertTrue(state(f,p,id)==2&&PolaroidBlock.is(f.out.getBlockState(f.base(P).offset(PolaroidTrail.shot(id).drop())),PolaroidBlock.Kind.PHOTO),"the photograph "+id+" is left under its balloon"))
            .thenExecute(()->{f.click(p,P,PolaroidTrail.shot(id).drop());h.assertTrue(state(f,p,id)==3,"picked up, "+id+" is the reader's");});
    }
    private static String text(net.minecraft.world.item.ItemStack book){var c=book.get(DataComponents.WRITTEN_BOOK_CONTENT);var b=new StringBuilder();if(c!=null)for(var page:c.pages())b.append(page.raw().getString()).append('|');return b.toString();}
    private static void visit(LiteraryTests.Fixture f,ServerPlayer p,int done,int gates){
        var own=f.own(p,P);own.putInt("Visit",done);own.putInt("Beat",done);own.putInt("Gates204",gates);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);f.arrive(p,P);
    }

    @GameTest(template="empty",batch="polaroid_tag",timeoutTicks=400)
    public static void theBalloonTagHasTheReadersNameAndEveryWayOnStartsShut(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_tag",P);var l=f.out;var b=f.base(P);
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT&&WitnessAccount.Story.of(P.id())==WitnessAccount.Story.POLAROID_TRAIL&&WitnessAccount.Story.POLAROID_TRAIL.kind.equals("understanding"),"an outdoor literary understanding source over four visits");
        h.assertTrue(LiteraryRooms.source(P).equals(PolaroidSite.TAG1)&&LiteraryRooms.ending(P).equals(PolaroidSite.ALBUM),"the tag on the porch rail is the source and the album in the deer blind the account");
        h.assertTrue(PolaroidBlock.is(l.getBlockState(b.offset(PolaroidSite.TAG1)),PolaroidBlock.Kind.TAG)&&PolaroidBlock.is(l.getBlockState(b.offset(PolaroidSite.ALBUM)),PolaroidBlock.Kind.ALBUM),"the tag and the album are in place");
        h.assertTrue(l.getBlockState(b.offset(PolaroidSite.CULVERT_X0,0,PolaroidSite.GRATE_Z)).getValue(PolaroidBlock.STAGE)==0&&l.getBlockState(b.offset(PolaroidSite.HATCH)).getValue(PolaroidBlock.STAGE)==0
            &&!l.getBlockState(b.offset(PolaroidSite.FIRE_EXIT)).getValue(DoorBlock.OPEN)&&l.getBlockState(b.offset(PolaroidSite.PROJECTOR)).getValue(PolaroidBlock.STAGE)==0,"the grate, the hatch and the fire exit are shut and the projector is off");
        h.assertTrue(f.own(p,P).getList("Josh204",Tag.TAG_STRING).getString(0).equals("start"),"Josh is on the walkie when the reader comes out onto the porch");
        f.source(p,P);
        var original=net.minecraft.world.item.ItemStack.parseOptional(l.registryAccess(),f.own(p,P).getCompound("Original_Source"));var book=original.get(DataComponents.WRITTEN_BOOK_CONTENT);
        // The name is in the child's hand (alternate glyphs), so the tag read is compared with the tag written for this reader and for another.
        var mine=text(PolaroidTexts.tag(1,"polaroid_tag"));var theirs=text(PolaroidTexts.tag(1,"someone_else"));
        h.assertTrue(book!=null&&text(original).equals(mine)&&!mine.equals(theirs),"the tag has the reader's own name on it");
        h.succeed();
    }
    @AfterBatch(batch="polaroid_tag") public static void tagDone(ServerLevel l){close();}

    /** 0.4.839 (docs/UNFINISHED_CORNERS_0_4_839.md): the cinema has a front to the yard, and it is shut: its two doors bolted, the blind down in the ticket window between them. */
    @GameTest(template="empty",batch="polaroid_front",timeoutTicks=2400)
    public static void theCinemaHasAFrontAndItIsShut(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_front",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{f.chunks.hold(f.out,new AABB(b.offset(0,3,-60)).inflate(10));f.at(p,P,1.5,3,-57.5);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the yard before the cinema is loaded"))
            .thenExecute(()->{for(int x=-1;x<=1;x++)for(int y=3;y<=4;y++){
                NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);f.click(p,P,new BlockPos(x,y,-62));NativeTestPlayers.flush(p);String said=String.join(" ",NativeTestPlayers.messages(p));
                h.assertTrue(said.contains(x==0?"The blind in the ticket window is down.":"The doors are bolted top and bottom."),"a hand on "+(x==0?"the ticket window":"a door")+" at "+x+", "+y+" finds it shut: "+said);}
                h.assertTrue(f.level(P)==f.out&&p.level()==f.out,"and nobody is let in by it");})
            .thenSucceed();
    }
    @AfterBatch(batch="polaroid_front") public static void frontDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="polaroid_creek",timeoutTicks=2400)
    public static void theCreekPhotographedFromTheCulvertAndTheLookBackFromTheSameSpotOpensTheGrate(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_creek",P);var b=f.base(P);var heard=new ArrayList<String>();
        var seq=h.startSequence()
            .thenExecute(()->{f.chunks.hold(f.out,new AABB(b).inflate(30,8,44).move(0,0,-22));stand(f,p,-6.5,-1,-15.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&state(f,p,"creek")>=0,"standing in the creek, the reader is photographed from the culvert"));
        photograph(h,f,p,seq,"creek")
            .thenExecute(()->{h.assertTrue(count(p,PolaroidRegistry.PHOTO.get())==1,"the reader carries the photograph");
                var photo=p.getInventory().items.stream().filter(s->s.is(PolaroidRegistry.PHOTO.get())).findFirst().orElseThrow();var tag=photo.get(DataComponents.CUSTOM_DATA).copyTag();
                h.assertTrue(tag.getByteArray("Frame").length==PolaroidTrail.FW*PolaroidTrail.FH&&tag.getString("Shot").equals("creek"),"the photograph is a real picture of the reader from the culvert");})
            // 0.4.844: what to do with it nobody else has said by now. Josh does, once its border has been read.
            .thenWaitUntil(()->{NativeTestPlayers.flush(p);heard.addAll(NativeTestPlayers.messages(p));
                h.assertTrue(String.join(" ",heard).contains("Go stand there again and look back"),"Josh says over the walkie-talkie what to do with the first one: "+heard);})
            .thenExecute(()->lookBack(f,p,"creek"))
            .thenWaitUntil(()->{var own=f.own(p,P);h.assertTrue(state(f,p,"creek")==4&&(own.getInt("Gates204")&PolaroidTrail.GRATE)!=0&&own.getInt("Beat")==1,"standing where it was taken and looking back at the camera finishes the first visit");
                h.assertTrue(f.out.getBlockState(b.offset(PolaroidSite.CULVERT_X0,0,PolaroidSite.GRATE_Z)).getValue(PolaroidBlock.STAGE)==1,"and swings the culvert's grate open");folded(h,f);})
            .thenSucceed();
    }
    @AfterBatch(batch="polaroid_creek") public static void creekDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="polaroid_caught",timeoutTicks=2400)
    public static void lookingAtTheFlashPutsTheReaderBackOnThePorchWithTheVisitToDoAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_caught",P);var b=f.base(P);
        h.startSequence()
            .thenExecute(()->f.chunks.hold(f.out,new AABB(b).inflate(30,8,44).move(0,0,-22)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the creek's native sections are resident before entering the flash trigger"))
            .thenExecute(()->stand(f,p,-13.5,-1,-15.5,0,0))
            .thenWaitUntil(()->h.assertTrue(state(f,p,"creek")>=0,"the camera is charging while the reader faces away"))
            .thenExecute(()->{p.lookAt(EntityAnchorArgument.Anchor.EYES,PolaroidTrail.at(b,PolaroidTrail.shot("creek").node()));due(f,p,"creek");})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Caught204")==1,"looking at the flash as it goes off is caught"))
            .thenExecute(()->{var own=f.own(p,P);
                h.assertTrue(own.getBoolean("Haunted204")&&PolaroidTrail.find(own,"creek")==null&&own.getInt("Beat")==0,"the visit is taken back and the halls will photograph the reader from behind");
                h.assertTrue(Math.abs(p.getZ()-b.getZ()+2.5)<1&&Math.abs(p.getY()-b.getY())<1,"the reader is back on the porch");
                h.assertTrue(HouseLens.fromBehind(f.out,p,PolaroidTrail.FW,PolaroidTrail.FH).length==PolaroidTrail.FW*PolaroidTrail.FH,"the hall photograph from behind is a real picture");
                h.assertTrue(PolaroidTexts.accountText("x",own).contains("once I looked at him"),"the album keeps the white pages");})
            .thenSucceed();
    }
    @AfterBatch(batch="polaroid_caught") public static void caughtDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="polaroid_crawl",timeoutTicks=2400)
    public static void underTheHouseTheBowlThenTheBedOfClothesOpenTheHatch(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_crawl",P);var b=f.base(P);
        var seq=h.startSequence()
            .thenExecute(()->{f.chunks.hold(f.out,new AABB(b.offset(-13,3,-50)).inflate(14,6,12));visit(f,p,1,PolaroidTrail.GRATE);stand(f,p,-12.5,3,-44.5,-90,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(p,P).getInt("Visit")==2&&PolaroidTrail.crawling(p,b),"on the second visit the reader is down on hands and knees under the house next door"))
            .thenWaitUntil(()->h.assertTrue(state(f,p,"bowl")>=0,"a while crawling, and the camera behind the bricks is charging"));
        seq=photograph(h,f,p,seq,"bowl").thenExecute(()->lookBack(f,p,"bowl"))
            .thenWaitUntil(()->h.assertTrue(state(f,p,"bowl")==4&&state(f,p,"clothes")>=0,"looking back from the bowl, the camera moves on to the bed of clothes"))
            .thenExecute(()->stand(f,p,-12.5,3,-52.5,90,0));
        photograph(h,f,p,seq,"clothes").thenExecute(()->lookBack(f,p,"clothes"))
            .thenWaitUntil(()->{var own=f.own(p,P);h.assertTrue(state(f,p,"clothes")==4&&(own.getInt("Gates204")&PolaroidTrail.HATCH)!=0&&own.getInt("Beat")==2,"looking back from the clothes finishes the second visit");
                h.assertTrue(f.out.getBlockState(b.offset(PolaroidSite.HATCH)).getValue(PolaroidBlock.STAGE)==1&&f.out.getBlockState(b.offset(PolaroidSite.CULVERT_X0,0,PolaroidSite.GRATE_Z)).getValue(PolaroidBlock.STAGE)==1,"the hatch in the clay opens, and the grate the first visit opened stays open");})
            .thenSucceed();
    }
    @AfterBatch(batch="polaroid_crawl") public static void crawlDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="polaroid_cinema",timeoutTicks=2400)
    public static void inTheCinemaTheOneBehindComesNearerAfterEachFlashAndTurningRoundOpensTheFireExit(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_cinema",P);var b=f.base(P);
        var seq=h.startSequence()
            .thenExecute(()->{f.chunks.hold(f.out,new AABB(b.offset(0,6,-84)).inflate(18,8,22));visit(f,p,2,PolaroidTrail.GRATE|PolaroidTrail.HATCH);stand(f,p,.5,3,-96.5,180,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(p,P).getBoolean("Projector204")&&f.out.getBlockState(b.offset(PolaroidSite.PROJECTOR)).getValue(PolaroidBlock.STAGE)==1,"in the auditorium the projector comes on behind the reader"))
            .thenWaitUntil(()->h.assertTrue(state(f,p,"c1")>=0,"at the front, the camera in the booth charges"));
        for(int i=1;i<=4;i++){String id="c"+i;int n=i;
            seq=photograph(h,f,p,seq,id).thenExecute(()->stand(f,p,.5,3,-96.5,180,0));
            if(i<4)seq=seq.thenWaitUntil(()->h.assertTrue(state(f,p,"c"+(n+1))>=0,"another flash is coming from the booth after "+id));
        }
        seq.thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Sil204")==PolaroidTrail.SITTER_ROWS[4]&&f.own(p,P).getInt("Collected204")==4,"with all four photographs taken the one behind is right behind the reader"))
            .thenExecute(()->p.lookAt(EntityAnchorArgument.Anchor.EYES,PolaroidTrail.sitter(b,PolaroidTrail.SITTER_ROWS[4]).add(0,1.1,0)))
            .thenWaitUntil(()->{var own=f.own(p,P);h.assertTrue((own.getInt("Gates204")&PolaroidTrail.FIRE_EXIT)!=0&&own.getInt("Beat")==3&&!own.getBoolean("Projector204"),"turning round to face them finishes the third visit");
                h.assertTrue(f.out.getBlockState(b.offset(PolaroidSite.FIRE_EXIT)).getValue(DoorBlock.OPEN)&&f.out.getBlockState(b.offset(PolaroidSite.PROJECTOR)).getValue(PolaroidBlock.STAGE)==0,"the power goes and the fire exit stands open");})
            .thenSucceed();
    }
    @AfterBatch(batch="polaroid_cinema") public static void cinemaDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="polaroid_pines",timeoutTicks=2400)
    public static void inThePinesTheReaderLooksStraightUpFromTheTrenchAndTheAlbumResolvesTheTrail(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_pines",P);var b=f.base(P);
        var seq=h.startSequence()
            .thenExecute(()->{f.chunks.hold(f.out,new AABB(b.offset(0,8,-122)).inflate(24,10,20));f.source(p,P);visit(f,p,3,7);stand(f,p,.5,3,-123.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(p,P).getInt("Visit")==4&&state(f,p,"p1")>=0,"in the pines the camera is somewhere up in the trees"));
        seq=photograph(h,f,p,seq,"p1").thenExecute(()->stand(f,p,.5,3,-123.5,0,0)).thenWaitUntil(()->h.assertTrue(state(f,p,"p2")>=0,"and again, higher"));
        seq=photograph(h,f,p,seq,"p2").thenExecute(()->stand(f,p,.5,3,-123.5,0,0)).thenWaitUntil(()->h.assertTrue(state(f,p,"p3")>=0,"and a third time"));
        seq=photograph(h,f,p,seq,"p3").thenExecute(()->stand(f,p,-5.5,1,-123.5,0,60)).thenWaitUntil(()->h.assertTrue(state(f,p,"p4")>=0,"down in the trench on the left, the camera is straight above"));
        photograph(h,f,p,seq,"p4")
            .thenExecute(()->{h.assertTrue(!f.own(p,P).getBoolean("Ready"),"the last photograph alone does not finish it");stand(f,p,-5.5,1,-123.5,0,-90);})
            .thenWaitUntil(()->{var own=f.own(p,P);h.assertTrue(own.getBoolean("Lit204")&&own.getBoolean("Ready")&&own.getString("Outcome").equals("looked_up_from_the_trench"),"looking straight up from the trench finishes the trail");
                var balloon=PolaroidSite.canopyBalloons().stream().filter(at->PolaroidBlock.is(f.out.getBlockState(b.offset(at)),PolaroidBlock.Kind.BALLOON)).findFirst();
                h.assertTrue(balloon.isPresent()&&f.out.getBlockState(b.offset(balloon.get())).getValue(PolaroidBlock.STAGE)==1,"the balloons in the branches are lit");
                h.assertTrue(count(p,PolaroidRegistry.WALKIE.get())==1,"Josh's walkie-talkie is the reader's to keep");})
            .thenExecute(()->{var text=PolaroidTexts.accountText("x",f.own(p,P));h.assertTrue(text.contains("The top of my head")&&text.contains("The first: me in the creek")==false,"the album holds only the photographs this reader picked up");
                h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.POLAROID_TRAIL),"nothing resolves until the album is read");
                f.read(p,P,PolaroidSite.ALBUM);
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.POLAROID_TRAIL)&&f.own(p,P).getBoolean("Completed"),"reading the album resolves the trail for this reader");})
            .thenSucceed();
    }
    @AfterBatch(batch="polaroid_pines") public static void pinesDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.849: all of it on foot
    private static void whole(LiteraryTests.Fixture f){var b=f.base(P);f.chunks.hold(f.out,new AABB(b.getX()-26,b.getY()-5,b.getZ()-152,b.getX()+27,b.getY()+19,b.getZ()+2));}
    /** Up the culvert, over the scramble on hands and knees, and through the vent under the house next door. */
    private static Afoot under(Afoot way){return way.find(-13.5,0,-26.5).to(-13.5,0,-36.5).to(-13.5,1,-38.5).to(-13.5,2,-39.5).to(-13.5,3,-40.5).to(-13.5,3,-43.5).to(-12.5,3,-44.5);}
    /** The scramble was two blocks high at every step, with one block of it open from each step to the next: after the creek nobody got any further. */
    @GameTest(template="empty",batch="polaroid_on_foot_under",timeoutTicks=9000)
    public static void theScrambleIsClimbedToTheCrawlspaceAndDownAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_under",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->whole(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trail is resident")).thenExecute(()->{
                // As the grate of an older trail stands open: each of its leaves in its own place.
                for(int x=PolaroidSite.CULVERT_X0;x<=PolaroidSite.CULVERT_X1;x++)for(int y=0;y<=1;y++)f.out.setBlockAndUpdate(b.offset(x,y,PolaroidSite.GRATE_Z),PolaroidBlock.of(PolaroidBlock.Kind.GRATE,Direction.SOUTH,1));
                visit(f,p,1,PolaroidTrail.GRATE);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(p,P).getInt("Visit")==2&&stage(f,grate())==1,"on the second visit the grate stands open"))
            .thenExecute(()->{folded(h,f);f.at(p,P,.5,0,-2.5);});
        seq=Afoot.walk(h,seq,"from the porch onto the scramble",()->new Afoot(p,b).find(-13.5,0,-26.5).to(-13.5,0,-36.5).to(-13.5,1,-38.5));
        seq=seq.thenIdle(15).thenExecute(()->h.assertTrue(PolaroidTrail.crawling(p,b)&&f.own(p,P).getInt("CrawlTicks204")==0,"down on the scramble, and the photograph by the bowl waits until they are under the house"));
        seq=Afoot.walk(h,seq,"from the scramble to the cat's bowl",()->new Afoot(p,b).to(-13.5,2,-39.5).to(-13.5,3,-40.5).to(-13.5,3,-43.5).to(-12.5,3,-44.5).to(-12.5,3,-50.5).to(-18.5,3,-50.5));
        seq=seq.thenExecute(()->h.assertTrue(PolaroidTrail.crawling(p,b),"down on hands and knees beside the bowl"));
        seq=Afoot.walk(h,seq,"to the bed of clothes",()->new Afoot(p,b).to(-12.5,3,-50.5).to(-12.5,3,-55.5).to(-7.5,3,-55.5));
        seq=Afoot.walk(h,seq,"back to the porch",()->new Afoot(p,b).to(-12.5,3,-55.5).to(-12.5,3,-44.5).to(-13.5,3,-43.5).to(-13.5,3,-40.5).to(-13.5,2,-39.5).to(-13.5,1,-38.5).to(-13.5,0,-36.5).to(-13.5,0,-26.5).find(.5,0,-2.5));
        seq.thenExecute(()->{Afoot.told(p);Afoot.nobodyLiesInTheOpen(h,p,b,P.room().moved(b.getX(),b.getY(),b.getZ()),()->PolaroidTrail.crawling(p,b));}).thenSucceed();
    }
    @AfterBatch(batch="polaroid_on_foot_under") public static void onFootUnderDone(ServerLevel l){close();}
    /** And the trench the last photograph is taken in was a pit: whoever had looked up from it could not get to the album. */
    @GameTest(template="empty",batch="polaroid_on_foot",timeoutTicks=12000)
    public static void theWholeTrailIsGoneOnFootFromThePorchToTheAlbum(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_on_foot",P);var b=f.base(P);
        var trenches=new ArrayList<BlockPos>();for(int x:new int[]{PolaroidSite.TRENCH_A_X0,PolaroidSite.TRENCH_A_X1,PolaroidSite.TRENCH_B_X0,PolaroidSite.TRENCH_B_X1})trenches.add(b.offset(x,1,PolaroidSite.TRENCH_Z1));
        var seq=h.startSequence().thenExecute(()->whole(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trail is resident")).thenExecute(()->visit(f,p,3,7))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(p,P).getInt("Visit")==4&&stage(f,PolaroidSite.HATCH)==1&&fireExit(f),"on the last visit every way the trail has opened is open"))
            // As a trail stands that an older version built: without a step in either trench. Its far end is not there yet when somebody comes in at the near one.
            .thenExecute(()->{for(var step:trenches){h.assertTrue(!f.out.getBlockState(step).isAir(),"a trench is dug with a step out: "+step.subtract(b).toShortString());f.out.removeBlock(step,false);}})
            .thenWaitUntil(()->{for(var step:trenches)h.assertTrue(!f.out.getBlockState(step).isAir(),"an older trail's trench gets its step once somebody is there: "+step.subtract(b).toShortString());})
            .thenExecute(()->f.at(p,P,.5,0,-2.5));
        seq=Afoot.walk(h,seq,"under the house next door and down the hatch",()->under(new Afoot(p,b)).to(-12.5,3,-55.5).to(-11.5,3,-55.5).to(-11.5,-3,-56.5));
        seq=Afoot.walk(h,seq,"through the tunnel and up into the cinema",()->new Afoot(p,b).to(-11.5,-3,-62.5).to(-11.5,3,-63.5).to(-10.5,3,-63.5).find(.5,3,-72.5).find(.5,3,-96.5));
        seq=Afoot.walk(h,seq,"out by the fire exit into the pines",()->new Afoot(p,b).find(18.5,3,-98.5).find(.5,3,-123.5));
        for(double x:new double[]{4.5,-4.5}){
            seq=Afoot.walk(h,seq,"down into the trench at x "+x,()->new Afoot(p,b).to(x,1,-123.5));
            if(x<0)seq=seq.thenExecute(()->h.assertTrue(p.getY()-b.getY()<1.5&&p.getX()-b.getX()<-4,"down in the trench on the left"));
            seq=Afoot.walk(h,seq,"up out of the trench at x "+x,()->new Afoot(p,b).find(.5,3,-123.5));
        }
        seq=Afoot.walk(h,seq,"up to the album in the deer blind",()->new Afoot(p,b).find(16.5,3,-108.5).to(16.5,9,-109.5).to(16.5,9,-110.5));
        seq.thenExecute(()->Afoot.told(p)).thenSucceed();
    }
    @AfterBatch(batch="polaroid_on_foot") public static void onFootDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.830: friends on the same trail
    private static boolean lies(LiteraryTests.Fixture f,String id){return PolaroidBlock.is(f.out.getBlockState(f.base(P).offset(PolaroidTrail.shot(id).drop())),PolaroidBlock.Kind.PHOTO);}
    private static int stage(LiteraryTests.Fixture f,BlockPos rel){return f.out.getBlockState(f.base(P).offset(rel)).getValue(PolaroidBlock.STAGE);}
    private static boolean fireExit(LiteraryTests.Fixture f){return f.out.getBlockState(f.base(P).offset(PolaroidSite.FIRE_EXIT)).getValue(DoorBlock.OPEN);}
    private static BlockPos grate(){return new BlockPos(PolaroidSite.CULVERT_X0,0,PolaroidSite.GRATE_Z);}
    /** The open grate lies folded against the west wall, and nothing of it stands in the pipe. */
    private static void folded(GameTestHelper h,LiteraryTests.Fixture f){
        for(int x=PolaroidSite.CULVERT_X0;x<=PolaroidSite.CULVERT_X1;x++)for(int y=0;y<=1;y++){
            var at=f.base(P).offset(x,y,PolaroidSite.GRATE_Z);var shape=f.out.getBlockState(at).getShape(f.out,at);
            h.assertTrue(PolaroidBlock.is(f.out.getBlockState(at),PolaroidBlock.Kind.GRATE)&&(x==PolaroidSite.CULVERT_X0?!shape.isEmpty()&&shape.bounds().maxX<=.25:shape.isEmpty()),"the open grate is folded against the one wall: at "+x+","+y+" "+f.out.getBlockState(at));
        }
    }
    private static void hold(LiteraryTests.Fixture f,int x,int y,int z,int dx,int dy,int dz){f.chunks.hold(f.out,new AABB(f.base(P).offset(x,y,z)).inflate(dx,dy,dz));}
    /** The same photograph of each of them left under its one balloon: the flash, with everybody turned away, and the half minute after it. */
    private static GameTestSequence left(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence seq,String id,List<ServerPlayer> of){
        return seq.thenExecute(()->{for(var p:of)if(state(f,p,id)==0)due(f,p,id);})
            .thenWaitUntil(()->{for(var p:of)h.assertTrue(state(f,p,id)>=1,"the flash goes off for "+id+" and "+p.getGameProfile().getName()+" is not caught");})
            .thenExecute(()->{for(var p:of)if(state(f,p,id)==1)due(f,p,id);})
            .thenWaitUntil(()->{for(var p:of)h.assertTrue(state(f,p,id)==2&&lies(f,id),"the photograph "+id+" is left under its balloon for "+p.getGameProfile().getName());});
    }

    /** Two photographed in the same place find theirs under the same balloon. Whoever bends down first had the other one's in their hand, and nothing to say where they had been standing themselves. */
    @GameTest(template="empty",batch="polaroid_own_first",timeoutTicks=2400)
    public static void whoeverBendsDownHasTheirOwnPhotographFirst(GameTestHelper h){
        var f=fixture(h);var first=f.player("polaroid_first",P);var second=f.player("polaroid_second",P);
        var seq=h.startSequence()
            .thenExecute(()->{hold(f,0,0,-22,30,8,22);stand(f,first,-6.5,-1,-15.5,0,0);stand(f,second,-8.5,-1,-15.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&state(f,first,"creek")>=0&&state(f,second,"creek")>=0,"both are photographed in the creek"));
        left(h,f,seq,"creek",List.of(first,second))
            .thenExecute(()->{var drop=PolaroidTrail.shot("creek").drop();
                f.click(second,P,drop);h.assertTrue(state(f,second,"creek")==3&&state(f,first,"creek")==2&&lies(f,"creek"),"the second picks up the one of them, and the first's is still there: "+state(f,second,"creek")+", "+state(f,first,"creek"));
                f.click(second,P,drop);h.assertTrue(state(f,first,"creek")==3&&!lies(f,"creek")&&count(second,PolaroidRegistry.PHOTO.get())==2,"they may take their friend's as well, and then nothing is left");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_own_first") public static void ownFirstDone(ServerLevel l){close();}

    /** Each has a watcher of their own. A friend who looks into the flash loses their own photographs of that evening, and nobody else's. */
    @GameTest(template="empty",batch="polaroid_friend_caught",timeoutTicks=2400)
    public static void aPhotographStaysForItsReaderWhenAFriendIsCaught(GameTestHelper h){
        var f=fixture(h);var looks=f.player("polaroid_looks",P);var waits=f.player("polaroid_waits",P);var b=f.base(P);
        var seq=h.startSequence()
            .thenExecute(()->{hold(f,-13,3,-50,14,6,12);for(var p:List.of(looks,waits)){visit(f,p,1,PolaroidTrail.GRATE);stand(f,p,p==looks?-12.5:-10.5,3,-44.5,-90,0);}})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&state(f,looks,"bowl")>=0&&state(f,waits,"bowl")>=0,"both are down under the house next door, and the camera is charging"));
        left(h,f,seq,"bowl",List.of(looks,waits))
            .thenExecute(()->{f.click(looks,P,PolaroidTrail.shot("bowl").drop());h.assertTrue(state(f,looks,"bowl")==3&&state(f,waits,"bowl")==2,"one of them picks theirs up");lookBack(f,looks,"bowl");})
            .thenWaitUntil(()->h.assertTrue(state(f,looks,"clothes")>=0,"and goes on to the bed of clothes"))
            .thenExecute(()->{stand(f,looks,-12.5,3,-52.5,90,0);looks.lookAt(EntityAnchorArgument.Anchor.EYES,PolaroidTrail.at(b,PolaroidTrail.shot("clothes").node()));due(f,looks,"clothes");})
            .thenWaitUntil(()->h.assertTrue(f.own(looks,P).getInt("Caught204")==1&&PolaroidTrail.find(f.own(looks,P),"bowl")==null,"there they look at the flash, and have the visit to do again"))
            .thenExecute(()->{h.assertTrue(lies(f,"bowl"),"the one of their friend is still under its balloon");
                f.click(waits,P,PolaroidTrail.shot("bowl").drop());h.assertTrue(state(f,waits,"bowl")==3&&count(waits,PolaroidRegistry.PHOTO.get())==1,"and is theirs to pick up");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_friend_caught") public static void friendCaughtDone(ServerLevel l){close();}

    /** The rows of the cinema in which somebody sits, as the world has them. */
    private static List<Integer> taken(LiteraryTests.Fixture f){var out=new java.util.ArrayList<Integer>();for(int i=0;i<PolaroidSite.ROWS.length();i++)if(stage(f,seat(i))==2)out.add(i);return out;}
    private static BlockPos seat(int row){return new BlockPos(PolaroidSite.SITTER_X,PolaroidSite.PLATEAU,PolaroidSite.rowZ(row));}
    /** And as one reader has been shown them: the last thing they were told of each seat since the last time this was asked. */
    private static List<Integer> shown(LiteraryTests.Fixture f,ServerPlayer p){
        var seats=new TreeMap<Integer,Boolean>();NativeTestPlayers.flush(p);
        for(var sent:NativeTestPlayers.packets(p))if(sent instanceof ClientboundBlockUpdatePacket u)for(int i=0;i<PolaroidSite.ROWS.length();i++)if(u.getPos().equals(f.base(P).offset(seat(i))))seats.put(i,u.getBlockState().getValue(PolaroidBlock.STAGE)==2);
        return seats.entrySet().stream().filter(e->e.getValue()).map(e->e.getKey()).toList();
    }

    /** The film is each reader's own, and so is the one who sits behind them in it: whoever is further on has them nearer, and their friend sees them where their own film has them. And it runs for as long as anybody is still in it. */
    @GameTest(template="empty",batch="polaroid_two_films",timeoutTicks=2400)
    public static void eachHasTheOneBehindWhereTheirOwnFilmHasThem(GameTestHelper h){
        var f=fixture(h);var front=f.player("polaroid_front",P);var back=f.player("polaroid_back",P);var b=f.base(P);
        var seq=h.startSequence()
            .thenExecute(()->{hold(f,0,6,-84,18,8,22);for(var p:List.of(front,back))visit(f,p,2,PolaroidTrail.GRATE|PolaroidTrail.HATCH);stand(f,front,.5,3,-96.5,180,0);stand(f,back,4.5,3,-90.5,180,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(front,P).getBoolean("Projector204")&&f.own(back,P).getBoolean("Projector204")&&stage(f,PolaroidSite.PROJECTOR)==1,"both are in the auditorium, and the projector is on"))
            .thenExecute(()->{NativeTestPlayers.flush(front);NativeTestPlayers.flush(back);var on=String.join(" ",NativeTestPlayers.messages(front));var already=String.join(" ",NativeTestPlayers.messages(back));
                h.assertTrue(on.contains("clatters on behind you")&&already.contains("is running behind you"),"it comes on for the first of them, and is on already for the second: "+on+" / "+already);})
            .thenWaitUntil(()->h.assertTrue(state(f,front,"c1")>=0,"the camera in the booth charges for the one at the front"));
        photograph(h,f,front,seq,"c1").thenExecute(()->stand(f,front,.5,3,-96.5,180,0))
            .thenWaitUntil(()->h.assertTrue(f.own(front,P).getInt("Sil204")==PolaroidTrail.SITTER_ROWS[1]&&f.own(back,P).getInt("Sil204")==0,"after a flash the one behind is nearer to them, and not to their friend"))
            .thenExecute(()->{shown(f,front);shown(f,back);}).thenIdle(45)
            .thenExecute(()->{h.assertTrue(taken(f).isEmpty(),"nobody sits there for everybody: "+taken(f));
                var mine=shown(f,front);var theirs=shown(f,back);int row=f.own(front,P).getInt("Sil204");
                h.assertTrue(row>0&&mine.equals(List.of(row))&&theirs.equals(List.of(0)),"each sees them where their own film has them: "+mine+" for "+row+", "+theirs);
                front.lookAt(EntityAnchorArgument.Anchor.EYES,PolaroidTrail.at(b,PolaroidTrail.shot("c2").node()));})
            .thenWaitUntil(()->h.assertTrue(f.own(front,P).getInt("Caught204")==1||soon(f,front),"the one at the front looks into the next flash"))
            .thenIdle(25)
            .thenExecute(()->{h.assertTrue(f.own(back,P).getBoolean("Projector204")&&stage(f,PolaroidSite.PROJECTOR)==1,"and the film goes on for their friend");f.leave(back);})
            .thenIdle(45)
            .thenExecute(()->h.assertTrue(stage(f,PolaroidSite.PROJECTOR)==0,"until nobody is in it"))
            .thenIdle(1).thenSucceed();
    }
    /** Lets the pause between two flashes be over. */
    private static boolean soon(LiteraryTests.Fixture f,ServerPlayer p){var own=f.own(p,P);own.putLong("LastFlash204",0);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);return false;}
    @AfterBatch(batch="polaroid_two_films") public static void twoFilmsDone(ServerLevel l){close();}

    /** Whoever turns round first has the power go, and the fire exit open. Their friend was left in the dark with a film that never ended. */
    @GameTest(template="empty",batch="polaroid_power",timeoutTicks=2400)
    public static void thePowerComesOnAgainForWhoeverIsStillAtTheirFilm(GameTestHelper h){
        var f=fixture(h);var turns=f.player("polaroid_turns",P);var stays=f.player("polaroid_stays",P);var late=f.player("polaroid_late",P);var b=f.base(P);
        var seq=h.startSequence()
            .thenExecute(()->{hold(f,0,6,-84,18,8,22);for(var p:List.of(turns,stays))visit(f,p,2,PolaroidTrail.GRATE|PolaroidTrail.HATCH);stand(f,turns,.5,3,-96.5,180,0);stand(f,stays,4.5,3,-90.5,180,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.own(turns,P).getBoolean("Projector204")&&f.own(stays,P).getBoolean("Projector204")&&state(f,turns,"c1")>=0,"both are in the auditorium, one of them at the front"));
        for(int i=1;i<=4;i++){String id="c"+i;int n=i;
            seq=photograph(h,f,turns,seq,id).thenExecute(()->stand(f,turns,.5,3,-96.5,180,0));
            if(i<4)seq=seq.thenWaitUntil(()->h.assertTrue(state(f,turns,"c"+(n+1))>=0,"another flash is coming from the booth after "+id));
        }
        seq.thenWaitUntil(()->h.assertTrue(f.own(turns,P).getInt("Sil204")==PolaroidTrail.SITTER_ROWS[4],"the one behind is right behind them"))
            .thenExecute(()->turns.lookAt(EntityAnchorArgument.Anchor.EYES,PolaroidTrail.sitter(b,PolaroidTrail.SITTER_ROWS[4]).add(0,1.1,0)))
            .thenWaitUntil(()->h.assertTrue(f.own(turns,P).getInt("Beat")==3&&fireExit(f)&&stage(f,PolaroidSite.PROJECTOR)==0,"they turn round, the power goes and the fire exit stands open"))
            .thenExecute(()->{stand(f,stays,4.5,3,-96.5,180,0);visit(f,late,2,PolaroidTrail.GRATE|PolaroidTrail.HATCH);stand(f,late,-4.5,3,-90.5,180,0);})
            .thenIdle(PolaroidTrail.OUT/2)
            .thenExecute(()->{h.assertTrue(stage(f,PolaroidSite.PROJECTOR)==0&&PolaroidTrail.find(f.own(stays,P),"c1")==null&&!f.own(late,P).getBoolean("Projector204"),"nobody is photographed in the dark, and whoever comes in then does not have it come on");f.leave(late);})
            .thenIdle(PolaroidTrail.OUT/2+10)
            .thenExecute(()->h.assertTrue(stage(f,PolaroidSite.PROJECTOR)==1&&fireExit(f),"for whoever is still at their film it comes on again, and the way out stays open"))
            .thenWaitUntil(()->h.assertTrue(state(f,stays,"c1")>=0,"and their film goes on"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_power") public static void powerDone(ServerLevel l){close();}

    /** A trail that has stood empty is set for its next reader. Somebody who left the game in the middle of it comes back to what they had there. */
    @GameTest(template="empty",batch="polaroid_back_again",timeoutTicks=2400)
    public static void whatLayThereLiesThereAgainForWhoeverComesBackToIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_quits",P);var again=new ServerPlayer[1];
        var seq=h.startSequence()
            .thenExecute(()->{hold(f,0,0,-22,30,8,22);stand(f,p,-6.5,-1,-15.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&state(f,p,"creek")>=0,"they are photographed in the creek"));
        left(h,f,seq,"creek",List.of(p))
            .thenExecute(()->{NativeTestPlayers.remove(p);f.players.remove(p);}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(!lies(f,"creek")&&state(f,p,"creek")==2,"nobody is there, and the trail is set for its next reader");
                // They log in again where they had been, and have not come in by the door.
                again[0]=NativeTestPlayers.survival(h,"polaroid_quits",p.getUUID());f.players.add(again[0]);stand(f,again[0],-6.5,-1,-15.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(lies(f,"creek"),"back in the creek, their photograph is under its balloon"))
            .thenExecute(()->{f.click(again[0],P,PolaroidTrail.shot("creek").drop());h.assertTrue(state(f,again[0],"creek")==3,"and is theirs to pick up");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_back_again") public static void backAgainDone(ServerLevel l){close();}

    /** The grate a friend has opened is a way through for everybody there. It was shut again by whoever came in next, once that friend had gone, on the one who had gone through it. */
    @GameTest(template="empty",batch="polaroid_behind",timeoutTicks=2400)
    public static void aWayAFriendOpenedIsNotShutBehindWhoeverWentThrough(GameTestHelper h){
        var f=fixture(h);var opens=f.player("polaroid_opens",P);var through=f.player("polaroid_through",P);
        h.startSequence()
            .thenExecute(()->{hold(f,-13,3,-40,14,6,18);visit(f,opens,1,PolaroidTrail.GRATE);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&stage(f,grate())==1,"for one of them the grate is open"))
            .thenExecute(()->{stand(f,through,-13.5,2,-40.5,180,0);f.leave(opens);})
            .thenIdle(25)
            .thenExecute(()->{f.player("polaroid_next",P);h.assertTrue(stage(f,grate())==1,"whoever comes in next does not shut it on the one who has gone through");})
            .thenIdle(25)
            .thenExecute(()->{h.assertTrue(stage(f,grate())==1,"nor a moment later");
                // The server stops, and only the one who had gone through comes back.
                for(var p:List.copyOf(f.players))if(p!=through)f.leave(p);PolaroidTrail.clearAll();})
            .thenIdle(25)
            .thenExecute(()->{h.assertTrue(stage(f,grate())==1&&!fireExit(f),"nor is it shut on them after a stop");f.leave(through);})
            .thenIdle(10)
            .thenExecute(()->{h.assertTrue(stage(f,grate())==0,"it is shut when nobody is there");f.arrive(through,P);})
            .thenIdle(10)
            .thenExecute(()->h.assertTrue(stage(f,grate())==0,"and still, for somebody who has yet to open it"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_behind") public static void behindDone(ServerLevel l){close();}

    /** The server stopped with somebody between the trees: what was open, lit and lying there then is saved with the ground, and who had been there is not. */
    @GameTest(template="empty",batch="polaroid_stop",timeoutTicks=2400)
    public static void aTrailLeftAtAStopIsSetForItsNextReader(GameTestHelper h){
        var f=fixture(h);var then=f.player("polaroid_then",P);var b=f.base(P);var lit=PolaroidSite.canopyBalloons().getFirst();
        h.startSequence()
            .thenExecute(()->{f.chunks.hold(f.out,new AABB(b.offset(0,4,-75)).inflate(24,16,78));visit(f,then,3,7);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&fireExit(f)&&stage(f,grate())==1,"for somebody on their last visit every way on is open"))
            .thenExecute(()->{
                f.out.setBlockAndUpdate(b.offset(PolaroidTrail.shot("p1").drop()),PolaroidBlock.of(PolaroidBlock.Kind.PHOTO,Direction.NORTH,1));f.out.setBlockAndUpdate(b.offset(lit),PolaroidBlock.of(PolaroidBlock.Kind.BALLOON,Direction.NORTH,1));
                f.leave(then);PolaroidTrail.clearAll();f.player("polaroid_now",P);})
            .thenIdle(25)
            .thenExecute(()->{h.assertTrue(stage(f,grate())==0&&!fireExit(f),"for the next reader every way on is shut");
                h.assertTrue(!lies(f,"p1"),"nobody else's photograph lies there");
                h.assertTrue(f.out.getBlockState(b.offset(lit)).isAir(),"and no balloon is lit in the branches");})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_stop") public static void stopDone(ServerLevel l){close();}

    /** Two who have come all the way together say so. Whoever read their album second had read that the first "had been down the trail before me", and the first that the other was "still in the yard". */
    @GameTest(template="empty",batch="polaroid_together",timeoutTicks=2400)
    public static void theAlbumKnowsWhoStoodBetweenTheTrees(GameTestHelper h){
        var f=fixture(h);var p=f.player("polaroid_looks_up",P);var beside=f.player("polaroid_beside",P);var yard=f.player("polaroid_yard",P);
        var seq=h.startSequence()
            .thenExecute(()->{hold(f,0,8,-122,24,10,20);for(var q:List.of(p,beside)){visit(f,q,3,7);stand(f,q,q==p?.5:2.5,3,-123.5,0,0);}})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&state(f,p,"p1")>=0,"in the pines the camera is somewhere up in the trees"));
        for(int i=1;i<=3;i++){int n=i;seq=photograph(h,f,p,seq,"p"+i).thenExecute(()->{if(n<3)stand(f,p,.5,3,-123.5,0,0);else stand(f,p,-5.5,1,-123.5,0,60);}).thenWaitUntil(()->h.assertTrue(state(f,p,"p"+(n+1))>=0,"and another one after p"+n));}
        photograph(h,f,p,seq,"p4")
            .thenExecute(()->stand(f,p,-5.5,1,-123.5,0,-90))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Lit204"),"looking straight up from the trench, the balloons light"))
            .thenExecute(()->{var company=SharedVignettes.together(P);var with=beside.getGameProfile().getName();var not=yard.getGameProfile().getName();
                for(boolean before:new boolean[]{true,false}){var line=company.coda(f.data(),p.getUUID(),"looked_up_from_the_trench",before?List.of(with):List.of(),before?List.of():List.of(with));
                    h.assertTrue(line.contains(with)&&line.contains("between the trees")&&!line.contains("before me")&&!line.contains("in the yard"),"the one beside them was there with them: "+line);}
                var both=company.coda(f.data(),p.getUUID(),"looked_up_from_the_trench",List.of(),List.of(with,not));
                h.assertTrue(both.contains(with+" was between the trees")&&both.contains(not+" was still in the yard"),"and the one on the porch was not: "+both);
                PolaroidTrail.clearAll();})
            .thenIdle(10)
            .thenExecute(()->h.assertTrue(PolaroidSite.canopyBalloons().stream().anyMatch(at->PolaroidBlock.is(f.out.getBlockState(f.base(P).offset(at)),PolaroidBlock.Kind.BALLOON)),"after a stop too the balloons are lit for whoever has looked up"))
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="polaroid_together") public static void togetherDone(ServerLevel l){close();}
}
