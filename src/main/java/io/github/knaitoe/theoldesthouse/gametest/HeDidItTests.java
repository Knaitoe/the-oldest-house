package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.819, He Did It (docs/HE_DID_IT_0_4_819.md, from docs/design/specs/2026-12-13-he-did-it-design.md): the family house built
 * whole with Bea at the table; supper laid, the milk over, his plate emptied unseen, her first request answered in chat; a no earning
 * its nuisance when the sitter is alone; him found in the wardrobe by one sitter alone and by nobody else, and gone when another comes;
 * a bolted door that will not open.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_he_did_it")
@PrefixGameTestTemplate(false)
public final class HeDidItTests {
    private HeDidItTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.HE_DID_IT;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+SitterSite.WEST,b.getY()+SitterSite.BOTTOM,b.getZ()+SitterSite.NORTH,b.getX()+SitterSite.EAST+1,b.getY()+SitterSite.TOP+1,b.getZ()+SitterSite.SOUTH+1);}
    private static BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.level(P).getBlockState(f.base(P).offset(rel));}
    private static int stage(LiteraryTests.Fixture f,BlockPos rel){return HeDidItBlock.stage(at(f,rel));}
    private static String text(ItemStack book){return String.join(" ",book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
            .thenExecute(()->f.build(P))).thenSucceed();
    }
    private static void face(ServerPlayer p,float yaw){p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(0);}

    @AfterBatch(batch="he_did_it_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_supper") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_no") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_seek") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_bolt") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_fresh") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_chat") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_chore") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_late") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_dark") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_cellar") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_leaving") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_landing") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="he_did_it_materials") public static void done14(ServerLevel l){close();}

    /** The place, its note and account, its door, its party and depth; the way out decided by yes and no; the bedtime remarks. */
    @GameTest(template="empty",batch="he_did_it_wired",timeoutTicks=400)
    public static void placeIsWiredAndTheWayOutIsDecided(GameTestHelper h){
        fixture(h);
        h.assertTrue(LabyrinthPlace.byId("he_did_it")==P&&LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT&&P.slot()==276,"a one-shot story");
        h.assertTrue(LiteraryRooms.source(P).equals(SitterSite.SOURCE)&&LiteraryRooms.ending(P).equals(SitterSite.ENDING),"the note and the page on the hall tables");
        h.assertTrue(text(HeDidItTexts.source(false)).contains("one of you is bringing a friend")&&text(HeDidItTexts.source(true)).contains("you are bringing a friend"),"the note's last line, for a group and for one");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<4;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertFalse(HeDidIt.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt at depth four");
        d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(200,64,0),0F,true));
        h.assertTrue(HeDidIt.dealable(d,id),"dealt from depth five");
        h.assertTrue(WitnessAccount.Story.of("he_did_it")==WitnessAccount.Story.HE_DID_IT&&WitnessAccount.Story.HE_DID_IT.kind.equals("survival"),"a Witness source");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.HE_DID_IT&&SceneInstances.copyable(P),"its own door, and a house to every party");
        var o=new CompoundTag();h.assertTrue(HeDidIt.outcome(o).equals(HeDidIt.HELD),"silence keeps to the note");
        o.putInt("Yes",2);o.putInt("No",2);h.assertTrue(HeDidIt.outcome(o).equals(HeDidIt.HELD),"a tie keeps to the note");
        o.putInt("Yes",3);h.assertTrue(HeDidIt.outcome(o).equals(HeDidIt.GAVE_IN),"more yeses: she had her way");
        h.assertTrue(Artifacts.earned(Artifacts.Kind.DRAWING,null,HeDidIt.GAVE_IN)&&Artifacts.earned(Artifacts.Kind.BED_BY_EIGHT,null,HeDidIt.HELD)&&!Artifacts.earned(Artifacts.Kind.DRAWING,null,HeDidIt.HELD),"one artifact each way");
        h.assertTrue(HeDidItTexts.remark("Sam",0,"",true).contains("hasn't been able to")&&HeDidItTexts.remark("Sam",3,"zombie",false).contains("3 times")&&HeDidItTexts.remark("Sam",1,"creeper",true).contains("creeper"),"the remarks, kind and unkind");
        h.succeed();
    }

    /** The three floors, furnished, every door hung and shut; Bea at her place; his place bare; the note on the hall table. */
    @GameTest(template="empty",batch="he_did_it_built",timeoutTicks=2400)
    public static void theHouseIsBuiltWithBeaAtTheTable(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=f.player("hdi_built",P);
            h.assertTrue(HeDidItBlock.is(at(f,SitterSite.SOURCE),HeDidItBlock.Kind.HALL_TABLE)&&stage(f,SitterSite.SOURCE)==1&&stage(f,SitterSite.ENDING)==0,"the note out, no page yet");
            h.assertTrue(stage(f,SitterSite.HIS_PLACE)==0&&HeDidItBlock.is(at(f,SitterSite.HIS_CHAIR),HeDidItBlock.Kind.CHAIR)&&stage(f,SitterSite.HIS_CHAIR)==2,"his place bare, his chair with the drawing on it");
            h.assertTrue(HeDidItBlock.is(at(f,SitterSite.FRIDGE_TOP),HeDidItBlock.Kind.FRIDGE)&&stage(f,SitterSite.FRIDGE_TOP)==1,"her drawing on the fridge");
            for(var k:new BlockPos[]{SitterSite.SINK,SitterSite.BATH_TAP,SitterSite.BED_HEAD,SitterSite.WARDROBE,SitterSite.LAUNDRY,SitterSite.CHEST,SitterSite.SOFA_LEFT,SitterSite.CELLAR_BULB})
                h.assertTrue(HeDidItBlock.is(at(f,k)),"a fitting at "+k);
            for(var d:SitterSite.Door.values())h.assertTrue(at(f,d.at).getBlock() instanceof DoorBlock&&!SitterSite.open(f.level(P),f.base(P),d),"the "+d+" door hung and shut");
            for(var r:SitterSite.Room.values())h.assertTrue(SitterSite.roomAt(new Vec3(r.area.middle().x,r.area.y0(),r.area.middle().z))!=null,"the "+r+" is somewhere");
            var bea=HeDidIt.bea(f.level(P),f.base(P));h.assertTrue(bea!=null&&bea.owner().isEmpty()&&bea.gesture()==HeDidIt.SIT,"Bea at the table, for everyone");
            h.assertTrue(HeDidIt.friend(f.level(P),f.base(P),p)==null,"and nobody else");
            bea.silent();HeDidIt.talk(p,bea,f.own(p,P));
            h.assertTrue(bea.speaking()>0,"Bea answers at the table");
        }));
    }

    /** Supper: his place laid, the milk over beside her, his plate empty while nobody looked, pudding asked and answered; then a chore. */
    @GameTest(template="empty",batch="he_did_it_supper",timeoutTicks=2400)
    public static void supperIsLaidAndHisPlateEmptiesUnseen(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_supper",P);f.at(p[0],P,-4.5,0,-3.5);face(p[0],0);}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(HeDidIt.beat(HeDidIt.house(p[0]))==HeDidIt.SUPPER,"supper, once a sitter is in the kitchen");
                f.click(p[0],P,SitterSite.HIS_PLACE);face(p[0],0);h.assertTrue(stage(f,SitterSite.HIS_PLACE)==1,"his place laid");}).thenIdle(70)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Req")==HeDidIt.PUDDING+1,"she asks for pudding first");
                HeDidIt.edit(p[0],o->h.assertTrue(!HeDidIt.heard(p[0],o,"maybe")&&HeDidIt.heard(p[0],o,"Yes, go on then"),"a yes in chat answers her; a maybe does not"));
                h.assertTrue(f.own(p[0],P).getInt("Yes")==1,"counted");}).thenIdle(320)
            .thenExecute(()->{h.assertTrue(stage(f,SitterSite.HER_PLACE)==2,"the milk over on her side");
                h.assertTrue(stage(f,SitterSite.HIS_PLACE)==3,"his plate empty, nobody looking");
                h.assertTrue(HeDidIt.beat(HeDidIt.house(p[0]))==HeDidIt.CHORES&&f.own(p[0],P).getInt("Task")==HeDidIt.BATH,"then her bath to run");
                h.assertTrue(f.own(p[0],P).getInt("Owed")==1,"and a sighting owed");}));
    }

    /** A no earns a nuisance, delivered when the sitter is alone: in the kitchen, the plates back in the sink with the tap running. */
    @GameTest(template="empty",batch="he_did_it_no",timeoutTicks=2400)
    public static void aNoEarnsANuisanceWhenAlone(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_no",P);p[1]=f.player("hdi_no_peer",P);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.CHORES);w.putInt("Clock",10);});
                f.at(p[0],P,-5.5,0,-9.5);f.at(p[1],P,-6.5,0,-9.5);
                HeDidIt.edit(p[0],o->{o.putInt("AtBeat",HeDidIt.CHORES);o.putInt("Req",HeDidIt.NO_BATH+1);o.putInt("ReqFor",100);h.assertTrue(HeDidIt.heard(p[0],o,"no"),"a no in chat");o.putInt("NuisanceWait",0);});
                h.assertTrue(f.own(p[0],P).getInt("No")==1,"counted");}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Nuisances")==0&&stage(f,SitterSite.SINK)==1,"nothing while somebody else is in the room");
                f.at(p[1],P,3.5,-5,-20.5);}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Nuisances")==1&&stage(f,SitterSite.SINK)==3,"alone: the plates back in the sink, the tap running");}));
    }

    /** Hide and seek: the wardrobe, opened alone, has him in it, for that sitter only; another coming in finds it empty. */
    @GameTest(template="empty",batch="he_did_it_seek",timeoutTicks=2400)
    public static void heIsFoundAloneAndGoneWhenAnotherComes(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_seek",P);p[1]=f.player("hdi_seek_peer",P);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.HIDE);w.putInt("Clock",300);});
                f.at(p[0],P,1.5,5,-4.5);face(p[0],0);f.at(p[1],P,-5.5,0,-9.5);
                HeDidIt.edit(p[0],o->o.putInt("AtBeat",HeDidIt.HIDE));HeDidIt.edit(p[1],o->o.putInt("AtBeat",HeDidIt.HIDE));
                f.click(p[0],P,SitterSite.WARDROBE);f.at(p[0],P,1.5,5,-4.5);face(p[0],0);}).thenIdle(2)
            .thenExecute(()->{var a=HeDidIt.friend(f.level(P),f.base(P),p[0]);
                h.assertTrue(stage(f,SitterSite.WARDROBE)==2&&a!=null&&a.owner().orElseThrow().equals(p[0].getUUID()),"him in the open wardrobe, for the one who opened it");
                h.assertTrue(HeDidIt.friend(f.level(P),f.base(P),p[1])==null,"nobody else's");
                h.assertTrue(f.own(p[0],P).getBoolean("Looked"),"a look had");
                f.at(p[1],P,4.5,5,-4.5);}).thenIdle(15)
            .thenExecute(()->h.assertTrue(HeDidIt.friend(f.level(P),f.base(P),p[0])==null,"by the time anyone else arrives, the wardrobe is empty")));
    }

    /** A bolted door will not open for anyone, and slides free after ten seconds. */
    @GameTest(template="empty",batch="he_did_it_bolt",timeoutTicks=2400)
    public static void aBoltedDoorWillNotOpen(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_bolt",P);f.at(p[0],P,-.5,0,-6.5);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.ALIBI);w.putInt("Bolt",SitterSite.Door.KITCHEN.ordinal()+1);w.putInt("BoltFor",60);});
                f.click(p[0],P,SitterSite.Door.KITCHEN.at);}).thenIdle(2)
            .thenExecute(()->h.assertTrue(!SitterSite.open(f.level(P),f.base(P),SitterSite.Door.KITCHEN),"bolted from the other side")).thenIdle(70)
            .thenExecute(()->{h.assertTrue(HeDidIt.house(p[0]).getInt("Bolt")==0,"the bolt slides back");
                f.click(p[0],P,SitterSite.Door.KITCHEN.at);}).thenIdle(2)
            .thenExecute(()->h.assertTrue(SitterSite.open(f.level(P),f.base(P),SitterSite.Door.KITCHEN)||at(f,SitterSite.Door.KITCHEN.at).is(HeDidItRegistry.DOOR.get()),"free again")));
    }

    /**
     * Each copy keeps its own record, and a party dealt the house after another has finished finds it as the first did: the evening from
     * the start, the page gone from the table, her drawing whole. A sitter back from the House finds their own evening as they left it.
     */
    @GameTest(template="empty",batch="he_did_it_fresh",timeoutTicks=2400)
    public static void aNewPartyFindsTheHouseAsTheFirstDid(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{h.assertTrue(LiteraryVignettes.perCopy(P),"a record to each copy of the house");
                p[0]=f.player("hdi_fresh_first",P);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.LEAVING);w.putInt("Clock",5000);w.putInt("Bolt",SitterSite.Door.KITCHEN.ordinal()+1);w.putInt("BoltFor",900);});
                SitterSite.stage(f.level(P),f.base(P),SitterSite.ENDING,2);SitterSite.stage(f.level(P),f.base(P),SitterSite.FRIDGE_TOP,2);
                f.leave(p[0]);}).thenIdle(2)
            .thenExecute(()->{p[1]=f.player("hdi_fresh_next",P);var w=HeDidIt.house(p[1]);
                h.assertTrue(HeDidIt.beat(w)==HeDidIt.ARRIVING&&w.getInt("Clock")<5&&w.getInt("Bolt")==0,"the next party's evening starts from the beginning");
                h.assertTrue(stage(f,SitterSite.ENDING)==0&&stage(f,SitterSite.FRIDGE_TOP)==1,"the house put back: no page on the table, her drawing whole");
                f.at(p[1],P,.5,0,-3.5);}).thenIdle(40)
            .thenExecute(()->{h.assertFalse(f.own(p[1],P).getBoolean("Ready"),"nobody is sent home on arrival");
                HeDidIt.house(p[1],w->w.putInt("Beat",HeDidIt.CHORES));f.leave(p[1]);}).thenIdle(2)
            .thenExecute(()->{f.arrive(p[1],P);h.assertTrue(HeDidIt.beat(HeDidIt.house(p[1]))==HeDidIt.CHORES,"a sitter back from the House finds their evening as they left it");}));
    }

    /** A yes in chat reaches her only near her, and only as a yes ("go" is not one); her smile is timed in this house's own record. */
    @GameTest(template="empty",batch="he_did_it_chat",timeoutTicks=2400)
    public static void chatReachesHerOnlyNearAndHerFaceIsTheHouses(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_chat",P);f.at(p[0],P,3.5,-5,-20.5);
                HeDidIt.edit(p[0],o->{o.putInt("Req",HeDidIt.PUDDING+1);o.putInt("ReqFor",300);h.assertFalse(HeDidIt.heard(p[0],o,"yes"),"from the cellar she does not hear it");});
                f.at(p[0],P,-5.5,0,-3.5);
                HeDidIt.edit(p[0],o->{h.assertFalse(HeDidIt.heard(p[0],o,"go check the cellar"),"words to somebody else are not an answer");
                    h.assertTrue(HeDidIt.heard(p[0],o,"yes"),"beside her, a yes");});
                h.assertTrue(HeDidIt.house(p[0]).getInt("FaceFor")==60,"her smile is timed in this house's record, not left for whichever house ticks next");}));
    }

    /**
     * A chore another sitter does is done for the one it was given to: the dishes washed by somebody else. With two sitters nobody took
     * her blanket out, and putting it back is seeing it there and shutting the lid.
     */
    @GameTest(template="empty",batch="he_did_it_chore",timeoutTicks=2400)
    public static void aChoreDoneByAnotherIsDoneForItsOwner(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_chore",P);p[1]=f.player("hdi_chore_peer",P);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.CHORES);w.putInt("Clock",10);});
                HeDidIt.edit(p[0],o->{o.putInt("AtBeat",HeDidIt.CHORES);o.putInt("Task",HeDidIt.BATH);});
                HeDidIt.edit(p[1],o->{o.putInt("AtBeat",HeDidIt.CHORES);o.putInt("Task",HeDidIt.WASH);});
                f.click(p[0],P,SitterSite.SINK);h.assertTrue(stage(f,SitterSite.SINK)==0,"the dishes washed, by the wrong sitter");}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[1],P).getBoolean("TaskDone")&&f.own(p[1],P).getInt("TaskStep")==1,"done for the sitter whose job it was");
                HeDidIt.house(p[1],w->w.putInt("Beat",HeDidIt.ALIBI));
                HeDidIt.edit(p[1],o->{o.putInt("AtBeat",HeDidIt.ALIBI);o.putInt("Task",1);o.remove("TaskStep");o.remove("TaskDone");});
                h.assertTrue(stage(f,SitterSite.CHEST)==0,"nobody took her blanket out");
                f.click(p[1],P,SitterSite.CHEST);f.click(p[1],P,SitterSite.CHEST);
                h.assertTrue(f.own(p[1],P).getInt("TaskStep")==1&&stage(f,SitterSite.CHEST)==0,"the blanket seen to and the lid shut: the errand done");}));
    }

    @AfterBatch(batch="he_did_it_bed_walk") public static void closeBedWalk(ServerLevel l){close();}
    @GameTest(template="empty",batch="he_did_it_bed_walk",timeoutTicks=2400)
    public static void beaWalksTheStairsWaitsForTheDoorAndSettlesBeforeTheQuestion(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);
        ServerPlayer[] p={null};LiteraryActor[] child={null};Vec3[] last={null};
        boolean[] stairs={false},rail={false},settling={false};
        h.onEachTick(()->{
            if(last[0]==null)return;
            var a=child[0];var pos=a.position();
            h.assertTrue(a.isAlive()&&pos.distanceTo(last[0])<.14,"the same child walks without a cut from "+last[0]+" to "+pos);
            var r=pos.subtract(Vec3.atLowerCornerOf(b));last[0]=pos;
            if(r.y>1&&r.y<4&&r.x>3&&r.x<8)stairs[0]=true;
            if(r.y>=5&&r.z<-9&&r.x>8)rail[0]=true;
            if(HeDidIt.lying(a.gesture(),0)>0&&a.gesture()!=HeDidIt.ABED)settling[0]=true;
            if(a.gesture()!=HeDidIt.ABED)h.assertFalse(HeDidIt.house(p[0]).contains("StoryAt"),"wait for the landing and bed");
        });
        built(h,f,s->s.thenExecute(()->{
            p[0]=f.player("bea_walk",P);f.at(p[0],P,8.5,5,-7.5);
            child[0]=HeDidIt.bea(l,b);var a=child[0];
            a.moveTo(b.getX()+.5,b.getY(),b.getZ()-7.5,180,0);a.gesture(HeDidIt.STAND);
            last[0]=a.position();
            HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.BEDTIME);w.putInt("Clock",0);w.remove("Gathered");w.remove("StoryAt");});
        }).thenWaitUntil(()->h.assertTrue(rail[0]&&SitterSite.open(l,b,SitterSite.Door.BEDROOM),"she reaches the landing and opens the door"))
            .thenIdle(50).thenExecute(()->{
                h.assertTrue(child[0].getZ()<b.getZ()-7.9&&stairs[0],"a sitter in the opening stops her on the approach");
                f.at(p[0],P,3.5,5,-5.5);
            }).thenWaitUntil(()->h.assertTrue(child[0].gesture()==HeDidIt.ABED,"she reaches the bed once the way clears"))
            .thenExecute(()->{
                h.assertTrue(settling[0]&&child[0].position().distanceTo(Vec3.atLowerCornerOf(b).add(8,5.45,-2.5))<.03,"she settles onto the mattress");
                h.assertTrue(f.own(p[0],P).getInt("Req")==0,"no question during the climb");
            }).thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt("Req")==HeDidIt.STORY+1,"the question follows the walk")));
    }

    /** A sitter who comes in late is asked anyway, and bedtime goes on after two minutes without everyone. */
    @GameTest(template="empty",batch="he_did_it_late",timeoutTicks=2400)
    public static void aLatecomerIsAskedAndBedtimeDoesNotWaitForever(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_late",P);f.at(p[0],P,-4.5,0,-3.5);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.SUPPER);w.putInt("Clock",300);});HeDidIt.edit(p[0],o->o.putInt("AtBeat",HeDidIt.SUPPER));}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Req")==HeDidIt.PUDDING+1,"asked for dessert, though their moment had gone by");
                HeDidIt.edit(p[0],o->{o.remove("Req");o.remove("ReqFor");o.putInt("AtBeat",HeDidIt.BEDTIME);});
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.BEDTIME);w.putInt("Clock",HeDidIt.GATHER-2);w.remove("Gathered");});
                f.at(p[0],P,.5,0,-3.5);}).thenIdle(5)
            .thenExecute(()->h.assertTrue(HeDidIt.house(p[0]).getInt("Gathered")>0,"bedtime goes on without the one downstairs")));
    }

    /** She is never left in the dark: the bathroom light put out on a sitter is back on once nobody is in there with her. */
    @GameTest(template="empty",batch="he_did_it_dark",timeoutTicks=2400)
    public static void sheIsNeverLeftInTheDark(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_dark",P);f.at(p[0],P,-5.5,0,-9.5);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.ALIBI);w.putInt("Clock",10);});HeDidIt.edit(p[0],o->{o.putInt("AtBeat",HeDidIt.ALIBI);o.putInt("Task",2);});
                SitterSite.lit(f.level(P),f.base(P),SitterSite.BATH_BULB,false);}).thenIdle(3)
            .thenExecute(()->h.assertTrue(stage(f,SitterSite.BATH_BULB)==0,"the bathroom light back on, nobody up there with her")));
    }

    /** Alone at hide and seek, the cellar door is held open for him, and he counts as gone down only once he is seen. */
    @GameTest(template="empty",batch="he_did_it_cellar",timeoutTicks=2400)
    public static void theCellarWaitsUntilHeIsSeenGoingDown(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_cellar",P);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.HIDE);w.putInt("Clock",255);});HeDidIt.edit(p[0],o->{o.putInt("AtBeat",HeDidIt.HIDE);o.putInt("AskedBits",31);});
                f.at(p[0],P,.5,0,-9.5);face(p[0],0);}).thenIdle(20)
            .thenExecute(()->{h.assertTrue(HeDidIt.friend(f.level(P),f.base(P),p[0])!=null,"him on the cellar stair");
                h.assertFalse(f.own(p[0],P).getBoolean("WentDown"),"not counted while their back is turned");
                h.assertTrue(SitterSite.open(f.level(P),f.base(P),SitterSite.Door.CELLAR),"the cellar door open");face(p[0],0);}).thenIdle(50)
            .thenExecute(()->h.assertTrue(SitterSite.open(f.level(P),f.base(P),SitterSite.Door.CELLAR)&&!f.own(p[0],P).getBoolean("WentDown"),"and still open, for when they turn round")));
    }

    /** A party that comes down together is not kept waiting two minutes: forty seconds in the hall and the evening is over. */
    @GameTest(template="empty",batch="he_did_it_leaving",timeoutTicks=2400)
    public static void aPartyComingDownTogetherIsNotKeptWaiting(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_leave",P);p[1]=f.player("hdi_leave_peer",P);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.LEAVING);w.putInt("Clock",10);});
                for(var q:p)HeDidIt.edit(q,o->o.putInt("AtBeat",HeDidIt.LEAVING));
                f.at(p[0],P,.5,0,-2.5);f.at(p[1],P,-.5,0,-2.5);}).thenIdle(HeDidIt.HALL_WAIT+20)
            .thenExecute(()->h.assertTrue(f.own(p[0],P).getBoolean("Ready")&&f.own(p[1],P).getBoolean("Ready"),"both on their way, well before two minutes")));
    }

    /** The landing is railed where it looks down the stairwell; Bea's door opens off the head of the stairs; his remarks say "an". */
    @GameTest(template="empty",batch="he_did_it_landing",timeoutTicks=2400)
    public static void theLandingIsRailedAndHerDoorIsReachable(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            for(int x=2;x<=5;x++)h.assertTrue(HeDidItBlock.is(at(f,new BlockPos(x,5,-11)),HeDidItBlock.Kind.EDGE_RAIL),"a banister along the stairwell at x "+x);
            var door=SitterSite.Door.BEDROOM.at;
            h.assertTrue(!f.level(P).getBlockState(f.base(P).offset(door.north().below())).isAir()&&f.level(P).getBlockState(f.base(P).offset(door.north())).isAir(),"floor to stand on in front of her door");
            h.assertTrue(HeDidItTexts.remark("Sam",2,"enderman",false).contains("mostly to an enderman")&&HeDidItTexts.remark("Sam",2,"zombie",false).contains("mostly to a zombie"),"a and an");
        }));
    }

    /**
     * The house in its own materials: each room's floor and walls course by course, the plaster ceilings, the cellar's brick, joists
     * and concrete, its own stairs, doors, banister, window, pendants and bathroom; nothing left of the Cold Room's shell, the spruce
     * doors, the fence rail, the glass or the night where the house stood bare.
     */
    @GameTest(template="empty",batch="he_did_it_materials",timeoutTicks=2400)
    public static void theHouseIsBuiltOfItsOwnMaterials(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            java.util.function.BiPredicate<BlockPos,String> m=(rel,name)->at(f,rel).is(HeDidItRegistry.material(name));
            // 0.4.845: this wall has the kitchen's tiles and paint on its other side, so it is asked for by what it shows the hall.
            java.util.function.BiPredicate<BlockPos,String> hall=(rel,name)->DrawnShapes.face(at(f,rel),Direction.EAST).equals(DrawnShapes.face(HeDidItRegistry.material(name).defaultBlockState(),Direction.EAST));
            h.assertTrue(m.test(new BlockPos(0,-1,-3),"hall_boards")&&hall.test(new BlockPos(-2,0,-3),"hall_skirting")&&hall.test(new BlockPos(-2,1,-3),"hall_paper")&&hall.test(new BlockPos(-2,2,-3),"hall_rail"),"the hall's boards, baseboard, paper and rail");
            h.assertTrue(m.test(new BlockPos(-5,-1,-4),"kitchen_lino")&&m.test(new BlockPos(-10,0,-5),"kitchen_tile")&&m.test(new BlockPos(-10,1,-5),"kitchen_tile_top")&&m.test(new BlockPos(-10,2,-5),"kitchen_paint"),"the kitchen's floor, tiles and paint");
            h.assertTrue(m.test(new BlockPos(5,-1,-5),"sitting_carpet")&&m.test(new BlockPos(10,0,-4),"sitting_skirting")&&m.test(new BlockPos(10,1,-4),"sitting_paper"),"the living room's carpet and paper");
            h.assertTrue(m.test(new BlockPos(-6,4,-5),"bathroom_vinyl")&&m.test(new BlockPos(-10,5,-5),"bath_tile")&&m.test(new BlockPos(-10,6,-5),"bath_border")&&m.test(new BlockPos(-10,7,-5),"bath_paint"),"the bathroom's vinyl, tiles and paint");
            h.assertTrue(m.test(new BlockPos(4,4,-5),"bedroom_boards")&&m.test(new BlockPos(4,6,-1),"bedroom_paper")&&m.test(new BlockPos(-3,4,-11),"landing_carpet")&&m.test(new BlockPos(0,3,-6),"ceiling")&&m.test(new BlockPos(-6,8,-5),"ceiling"),"Bea's boards and paper, the landing's carpet, the ceilings");
            h.assertTrue(m.test(new BlockPos(-2,-6,-20),"cellar_floor")&&m.test(new BlockPos(-5,-4,-20),"cellar_brick")&&m.test(new BlockPos(-2,-2,-20),"cellar_joists")&&m.test(new BlockPos(-1,0,-14),"cellar_brick")&&m.test(new BlockPos(1,-3,-16),"cellar_brick"),"the cellar and its stair in brick, joists and concrete");
            h.assertTrue(at(f,new BlockPos(3,0,-11)).is(HeDidItRegistry.STAIRS.get())&&at(f,new BlockPos(0,-1,-14)).is(HeDidItRegistry.CELLAR_STEPS.get()),"its own stairs and cellar steps");
            for(var d:SitterSite.Door.values())h.assertTrue(at(f,d.at).is(HeDidItRegistry.DOOR.get())&&at(f,d.at.above()).is(HeDidItRegistry.DOOR.get()),"the "+d+" door is the house's own");
            h.assertTrue(HeDidItBlock.is(at(f,new BlockPos(2,5,-10)),HeDidItBlock.Kind.EDGE_RAIL)&&HeDidItBlock.is(at(f,new BlockPos(-10,5,-11)),HeDidItBlock.Kind.WINDOW)&&HeDidItBlock.is(at(f,new BlockPos(-10,6,-11)),HeDidItBlock.Kind.WINDOW),"the banister and the landing window");
            for(var lamp:new BlockPos[]{SitterSite.HALL_BULB,SitterSite.HALL_BULB_2,SitterSite.KITCHEN_BULB,SitterSite.BATH_BULB,SitterSite.LANDING_LIGHT})h.assertTrue(HeDidItBlock.is(at(f,lamp),HeDidItBlock.Kind.PENDANT)&&stage(f,lamp)==0,"a pendant, lit, at "+lamp);
            h.assertTrue(HeDidItBlock.is(at(f,SitterSite.CELLAR_BULB),HeDidItBlock.Kind.BULB)&&HeDidItBlock.is(at(f,SitterSite.TOILET),HeDidItBlock.Kind.TOILET)&&HeDidItBlock.is(at(f,SitterSite.BASIN),HeDidItBlock.Kind.BASIN)&&HeDidItBlock.is(at(f,SitterSite.TOWEL_RAIL),HeDidItBlock.Kind.TOWEL_RAIL),"the cellar's bare bulb; the toilet, basin and towel rail");
            h.assertTrue(HeDidItBlock.is(at(f,SitterSite.HALL_COATS),HeDidItBlock.Kind.COATS)&&HeDidItBlock.is(at(f,SitterSite.CUPBOARD_COATS),HeDidItBlock.Kind.COATS)&&HeDidItBlock.is(at(f,SitterSite.VACUUM),HeDidItBlock.Kind.VACUUM),"the coats in the hall and the cupboard, the vacuum");
            var old=new ArrayList<String>();
            for(int x=SitterSite.WEST;x<=SitterSite.EAST;x++)for(int y=SitterSite.BOTTOM;y<=SitterSite.TOP;y++)for(int z=SitterSite.NORTH;z<=SitterSite.SOUTH;z++){
                var rel=new BlockPos(x,y,z);var st=at(f,rel);
                boolean shell=x>=-10&&x<=10&&y>=-1&&y<=8&&z>=-13||x>=-1&&x<=1&&y>=-1&&y<=3&&z>=-18&&z<=-14;
                if(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath().startsWith("cold_room_")||st.is(Blocks.SPRUCE_DOOR)||st.is(Blocks.DARK_OAK_FENCE)||st.is(Blocks.GLASS_PANE)||st.is(Blocks.STONE_BRICKS)||shell&&st.is(Blocks.BLACK_CONCRETE))old.add(rel.toShortString()+" "+st.getBlock());}
            h.assertTrue(old.isEmpty(),"nothing borrowed is left: "+old.subList(0,Math.min(8,old.size())));
        }));
    }

    // ------------------------------------------------------------------------------------------------ 0.4.826, the review's findings
    /** One of the house's people coming in after its blocks, as one saved with the place does. */
    private static void late(LiteraryTests.Fixture f,int phase,UUID owner,double x,double y,double z){
        var l=f.level(P);var b=f.base(P);var a=LiteraryRegistry.ACTOR.get().create(l);a.bind(P,owner);a.appearance(LiteraryActor.STRANGER,phase);a.setNoGravity(true);
        a.moveTo(b.getX()+x,b.getY()+y,b.getZ()+z,0,0);l.addFreshEntity(a);
    }
    private static int count(LiteraryTests.Fixture f,int phase){return RoomActors.all(f.level(P),box(f),a->HeDidIt.is(a)&&a.phase()==phase).size();}
    /** The house at a beat of its evening, and each of these sitters in it. */
    private static void beat(int beat,int clock,ServerPlayer... sitters){
        HeDidIt.house(sitters[0],w->{w.putInt("Beat",beat);w.putInt("Clock",clock);});for(var q:sitters)HeDidIt.edit(q,o->o.putInt("AtBeat",beat));
    }

    @AfterBatch(batch="he_did_it_one") public static void doneOne(ServerLevel l){close();}
    /** The saved Bea, and him, come in a moment after the house's blocks do: one Bea is kept, and he stands only where a sitter is being shown him. */
    @GameTest(template="empty",batch="he_did_it_one",timeoutTicks=2400)
    public static void aBeaWhoLoadsLateLeavesOneBea(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("Sam",P)).thenWaitUntil(()->h.assertTrue(count(f,HeDidIt.BEA)==1,"Bea in her chair"))
            .thenExecute(()->{late(f,HeDidIt.BEA,null,-7,5.05,-2.5);late(f,HeDidIt.FRIEND,p[0].getUUID(),5.5,3,-10.5);late(f,HeDidIt.FRIEND,UUID.randomUUID(),6.5,0,-10.5);}).thenIdle(5)
            .thenExecute(()->h.assertTrue(count(f,HeDidIt.BEA)==1&&count(f,HeDidIt.FRIEND)==0,"one Bea, and none of him left standing: "+count(f,HeDidIt.BEA)+" of her, "+count(f,HeDidIt.FRIEND)+" of him")));
    }
    @AfterBatch(batch="he_did_it_relog") public static void doneRelog(ServerLevel l){close();}
    /** A sitter quits in the house, the house is put away with Bea in it, and they come back into the game standing where they were. */
    @GameTest(template="empty",batch="he_did_it_relog",timeoutTicks=20000)
    public static void aSitterWhoQuitsAndComesBackFindsOneBea(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var l=f.level(P);
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("Sam",P);f.at(p[0],P,.5,0,-6.5);}).thenWaitUntil(()->h.assertTrue(count(f,HeDidIt.BEA)==1,"Bea in her chair")).thenIdle(20)
            .thenExecute(()->{NativeTestPlayers.remove(p[0]);f.players.remove(p[0]);f.chunks.close();})
            .thenWaitUntil(()->{java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);var at=f.base(P).offset(SitterSite.HER_CHAIR);h.assertTrue(!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)),"the house is put away with her in it");})
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"Sam",p[0].getUUID());f.players.add(p[0]);h.assertTrue(p[0].level()==l,"back in the house");})
            .thenWaitUntil(()->{java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);h.assertTrue(RoomActors.ready(l,box(f))&&count(f,HeDidIt.BEA)>0,"the house's people are back");}).thenIdle(40)
            .thenExecute(()->h.assertTrue(count(f,HeDidIt.BEA)==1,"one Bea after a quit and a return: "+count(f,HeDidIt.BEA))));
    }

    @AfterBatch(batch="he_did_it_errand") public static void doneErrand(ServerLevel l){close();}
    /** Bea is in the bath when a second sitter comes in: they are given something of their own to do, and told what it is. */
    @GameTest(template="empty",batch="he_did_it_errand",timeoutTicks=2400)
    public static void aSitterWhoComesInDuringTheBathIsGivenAnErrand(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("Sam",P);f.at(p[0],P,-6.5,5,-5.5);beat(HeDidIt.ALIBI,10,p[0]);HeDidIt.edit(p[0],o->o.putInt("Task",0));}).thenIdle(3)
            .thenExecute(()->{p[1]=f.player("Riley",P);NativeTestPlayers.messages(p[1]);}).thenIdle(3)
            .thenExecute(()->{var o=f.own(p[1],P);int t=o.contains("Task")?o.getInt("Task"):-1;var told=NativeTestPlayers.messages(p[1]);
                h.assertTrue(t>0&&told.contains("Bea: "+HeDidItTexts.ERRAND[t]),"an errand of their own, and told it: "+t+" "+told);}));
    }
    @AfterBatch(batch="he_did_it_joins") public static void doneJoins(ServerLevel l){close();}
    /** A sitter who comes in as the others leave has had no evening: it is not over for them, and it begins once the others have gone. */
    @GameTest(template="empty",batch="he_did_it_joins",timeoutTicks=3000)
    public static void aSitterWhoComesInAsTheOthersLeaveIsNotSentHome(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("Sam",P);f.at(p[0],P,5.5,0,-4.5);beat(HeDidIt.LEAVING,10,p[0]);}).thenIdle(3)
            .thenExecute(()->{p[1]=f.player("Riley",P);f.at(p[1],P,.5,0,-2.5);}).thenIdle(HeDidIt.HALL_WAIT+20)
            .thenExecute(()->{h.assertFalse(f.own(p[1],P).getBoolean("Ready"),"not finished with an evening they did not have");f.leave(p[0]);}).thenIdle(5)
            .thenExecute(()->h.assertTrue(HeDidIt.beat(HeDidIt.house(p[1]))==HeDidIt.ARRIVING&&!f.own(p[1],P).getBoolean("Ready"),"the others gone, their own evening begins: "+HeDidIt.house(p[1]))));
    }
    @AfterBatch(batch="he_did_it_closed") public static void doneClosed(ServerLevel l){SceneInstances.fixtureCap(null);close();}
    /** From bedtime on the house takes nobody new, whose door waits for a house of their own; one of the party may still come back in. */
    @GameTest(template="empty",batch="he_did_it_closed",timeoutTicks=2400)
    public static void aHouseAtTheEndOfItsEveningTakesNobodyNew(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{var p=f.player("Sam",P);var q=NativeTestPlayers.survival(h,"Riley");f.players.add(q);f.leave(q);SceneInstances.fixtureCap(0);
            beat(HeDidIt.HIDE,300,p);h.assertTrue(SceneInstances.enter(q,P).door()!=null,"a friend can still come in during hide and seek");
            beat(HeDidIt.LEAVING,10,p);h.assertTrue(SceneInstances.enter(q,P).door()==null,"nobody new once they are leaving");
            h.assertTrue(SceneInstances.enter(p,P).door()!=null,"one of the party who steps out may come back");
            f.leave(p);h.assertTrue(SceneInstances.enter(q,P).door()!=null,"and the empty house is anyone's");}));
    }

    @AfterBatch(batch="he_did_it_page") public static void donePage(ServerLevel l){close();}
    /** The page is on the table until the sitter it is for has read it: not taken away when they step out and back, nor when somebody new comes in. */
    @GameTest(template="empty",batch="he_did_it_page",timeoutTicks=3000)
    public static void thePageWaitsForTheSitterItIsFor(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("Sam",P);beat(HeDidIt.LEAVING,10,p[0]);f.at(p[0],P,.5,0,-2.5);}).thenIdle(HeDidIt.HALL_WAIT+20)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Ready")&&stage(f,SitterSite.ENDING)==2,"the evening over, the page on the table");f.leave(p[0]);}).thenIdle(3)
            .thenExecute(()->f.arrive(p[0],P)).thenIdle(3)
            .thenExecute(()->{h.assertTrue(stage(f,SitterSite.ENDING)==2,"out of the door and back in before reading it: the page is still on the table");p[1]=f.player("Riley",P);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(stage(f,SitterSite.ENDING)==2&&!f.own(p[0],P).contains("Task"),"a new sitter at the door does not take it away, nor give the first another evening");
                f.source(p[0],P);p[0].closeContainer();f.read(p[0],P,SitterSite.ENDING);p[0].closeContainer();h.assertTrue(f.own(p[0],P).getBoolean("Completed"),"read to the end");}).thenIdle(5)
            .thenExecute(()->h.assertTrue(HeDidIt.beat(HeDidIt.house(p[1]))<=HeDidIt.SUPPER&&stage(f,SitterSite.ENDING)==0&&!f.own(p[1],P).getBoolean("Ready"),"once it is read the house is put back and the new sitter's evening begins: "+HeDidIt.house(p[1]))));
    }

    @AfterBatch(batch="he_did_it_book") public static void doneBook(ServerLevel l){close();}
    /** Alone, with their back to the landing while the bath runs: the storybook is left where it is until they have gone down to look for it. */
    @GameTest(template="empty",batch="he_did_it_book",timeoutTicks=2400)
    public static void aloneTheStorybookWaitsUntilTheyAreInTheLivingRoom(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var heard=new ArrayList<String>();
        h.onEachTick(()->{if(p[0]!=null)heard.addAll(NativeTestPlayers.messages(p[0]));});
        built(h,f,s->s.thenExecute(()->{var q=f.player("Sam",P);beat(HeDidIt.CHORES,10,q);HeDidIt.edit(q,o->o.putInt("AskedBits",31));p[0]=q;}).thenIdle(3)
            .thenExecute(()->{f.click(p[0],P,SitterSite.BATH_TAP);f.at(p[0],P,-6.5,5,-4.5);face(p[0],0);}).thenIdle(300)
            .thenExecute(()->{h.assertTrue(stage(f,SitterSite.LAUNDRY)==1,"the laundry over on the landing");
                h.assertTrue(stage(f,SitterSite.SOFA_LEFT)==0&&heard.stream().filter("Bea: He did it."::equals).count()==1,"still in the bathroom: the sofa untouched ("+stage(f,SitterSite.SOFA_LEFT)+"), and her line said of the laundry only: "+heard);
                f.at(p[0],P,6.5,0,-3.5);face(p[0],0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt("Task")==HeDidIt.BOOK&&stage(f,SitterSite.SOFA_LEFT)==2,"then the book, once they are down there to catch her at it")));
    }

    @AfterBatch(batch="he_did_it_true") public static void doneTrue(ServerLevel l){close();}
    /** What he says of a sitter's deaths is no more than the game's record of them. */
    @GameTest(template="empty",batch="he_did_it_true",timeoutTicks=2400)
    public static void whatHeSaysOfASitterIsTrue(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{var q=f.player("Sam",P);var st=q.getStats();var deaths=net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DEATHS);
                var skeleton=net.minecraft.stats.Stats.ENTITY_KILLED_BY.get(net.minecraft.world.entity.EntityType.SKELETON);
                st.setValue(q,deaths,1);st.setValue(q,skeleton,1);var once=HeDidIt.remark(q,false);
                st.setValue(q,deaths,30);var seldom=HeDidIt.remark(q,false);var best=HeDidIt.remark(q,true);
                st.setValue(q,skeleton,16);var mostly=HeDidIt.remark(q,false);
                h.assertTrue(!once.contains("mostly")&&once.contains("skeleton")&&!seldom.contains("mostly")&&!best.contains("best at it")&&mostly.contains("mostly to a skeleton"),"\"mostly\" is more than half of more than one: "+once+" / "+seldom+" / "+best+" / "+mostly);
                st.setValue(q,deaths,0);st.setValue(q,skeleton,0);}));
    }
    @AfterBatch(batch="he_did_it_told") public static void doneTold(ServerLevel l){close();}
    /** One no, one nuisance, one sighting: the account names that nuisance, and says he was seen once. */
    @GameTest(template="empty",batch="he_did_it_told",timeoutTicks=2400)
    public static void theAccountSaysOnlyWhatHappened(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{var q=p[0]=f.player("Sam",P);f.at(q,P,-5.5,0,-9.5);beat(HeDidIt.CHORES,10,q);HeDidIt.edit(q,o->{o.putInt("AskedBits",31);o.putInt("Req",HeDidIt.NO_BATH+1);o.putInt("ReqFor",100);h.assertTrue(HeDidIt.heard(q,o,"no"),"a no in chat");o.putInt("NuisanceWait",0);});})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt("Nuisances")==1&&stage(f,SitterSite.SINK)==3,"one nuisance: the plates back in the sink"))
            .thenExecute(()->{HeDidIt.edit(p[0],o->o.putInt("Sightings",1));var said=text(HeDidItTexts.account("Sam",f.own(p[0],P)));
                h.assertTrue(said.contains("my work undone")&&!said.contains("the light out")&&!said.contains("shut on me"),"only the nuisance they were given: "+said);
                h.assertTrue(said.contains("I saw someone in the house")&&!said.contains("a few times"),"one sighting is once: "+said);}));
    }

    @AfterBatch(batch="he_did_it_theirs") public static void doneTheirs(ServerLevel l){close();}
    /** The first sitter's page is on the table; the second, not finished yet, puts a hand on it. */
    @GameTest(template="empty",batch="he_did_it_theirs",timeoutTicks=3000)
    public static void anothersPageIsNotNothing(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("Sam",P);p[1]=f.player("Riley",P);beat(HeDidIt.LEAVING,10,p[0],p[1]);f.at(p[0],P,.5,0,-2.5);f.at(p[1],P,-5.5,0,-9.5);}).thenIdle(HeDidIt.HALL_WAIT+20)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Ready")&&!f.own(p[1],P).getBoolean("Ready")&&stage(f,SitterSite.ENDING)==2,"one of the two is finished, and the page is out");
                NativeTestPlayers.flush(p[1]);NativeTestPlayers.messages(p[1]);f.click(p[1],P,SitterSite.ENDING);NativeTestPlayers.flush(p[1]);var told=NativeTestPlayers.messages(p[1]);
                h.assertTrue(!told.isEmpty()&&!told.contains("Nothing on this end of the table yet."),"a page is lying there: "+told);}));
    }
    @AfterBatch(batch="he_did_it_unfound") public static void doneUnfound(ServerLevel l){close();}
    /** Hide and seek runs out for a sitter who opened nothing: she does not tell them they found him. */
    @GameTest(template="empty",batch="he_did_it_unfound",timeoutTicks=2400)
    public static void aSitterWhoNeverLookedIsNotToldTheyFoundHim(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("Sam",P);f.at(p[0],P,-5.5,0,-9.5);beat(HeDidIt.HIDE,2990,p[0]);HeDidIt.edit(p[0],o->o.putInt("AskedBits",31));NativeTestPlayers.messages(p[0]);}).thenIdle(20)
            .thenExecute(()->{var told=NativeTestPlayers.messages(p[0]);h.assertTrue(HeDidIt.beat(HeDidIt.house(p[0]))==HeDidIt.BEDTIME,"the game is over");
                h.assertTrue(told.stream().anyMatch(m->m.startsWith("Bea: ")&&m.contains("Bedtime"))&&told.stream().noneMatch(m->m.contains("You found him")),"bedtime, and nobody found: "+told);}));
    }

    @AfterBatch(batch="he_did_it_talk") public static void doneTalk(ServerLevel l){close();}
    private static boolean kept(ServerPlayer p,String line){var e=new net.neoforged.neoforge.event.ServerChatEvent(p,line,net.minecraft.network.chat.Component.literal(line));net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);return e.isCanceled();}
    /** Beside her while she waits for an answer: a sentence to a friend goes to the friend, whatever word it opens with; an answer goes to her. */
    @GameTest(template="empty",batch="he_did_it_talk",timeoutTicks=2400)
    public static void aSentenceToAFriendIsNotAnAnswer(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{var p=f.player("Sam",P);f.at(p,P,-5.5,0,-3.5);
            java.util.function.Consumer<Integer> wants=req->HeDidIt.edit(p,o->{o.putInt("Req",req+1);o.putInt("ReqFor",300);});wants.accept(HeDidIt.PUDDING);
            for(var line:List.of("ok i'm going to the cellar","no wait, come here","yeah she's in the kitchen","sure, where are you?","never mind","fine I'll do the dishes"))
                h.assertTrue(!kept(p,line)&&f.own(p,P).getInt("Req")>0&&f.own(p,P).getInt("Yes")+f.own(p,P).getInt("No")==0,"said to the others, not to her: "+line);
            h.assertTrue(kept(p,"no")&&f.own(p,P).getInt("No")==1,"a no is hers");
            int yes=0;for(var line:List.of("Yes!","ok","Yes, go on then","of course you can, Bea","all right, just this once")){wants.accept(HeDidIt.LATE);h.assertTrue(kept(p,line)&&f.own(p,P).getInt("Yes")==++yes,"a yes is hers: "+line);}
            int no=1;for(var line:List.of("No.","nope","no, sorry Bea","no, not before supper")){wants.accept(HeDidIt.LATE);h.assertTrue(kept(p,line)&&f.own(p,P).getInt("No")==++no,"and a no: "+line);}}));
    }

    @AfterBatch(batch="he_did_it_quiet") public static void doneQuiet(ServerLevel l){close();}
    /** Just inside the front door, every door shut: nobody is told what is behind one, but she can be heard. Her first question asks for its answer in her own words. */
    @GameTest(template="empty",batch="he_did_it_quiet",timeoutTicks=2400)
    public static void nothingIsToldThatASitterCouldNotKnow(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var told=new ArrayList<String>();
        h.onEachTick(()->{if(p[0]!=null)told.addAll(NativeTestPlayers.messages(p[0]));});
        built(h,f,s->s.thenExecute(()->p[0]=f.player("Sam",P)).thenIdle(100)
            .thenExecute(()->{h.assertTrue(told.stream().noneMatch(m->m.contains("little girl")),"nobody in the hall can see who is in the kitchen: "+told);
                h.assertTrue(told.stream().anyMatch(m->m.startsWith("Bea: ")),"but she can be heard from it: "+told);
                f.at(p[0],P,-4.5,0,-3.5);face(p[0],0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt("Req")==HeDidIt.PUDDING+1,"her first question")).thenIdle(5)
            .thenExecute(()->h.assertTrue(told.stream().noneMatch(m->m.startsWith("("))&&told.stream().anyMatch(m->m.startsWith("Bea: Sam? ")&&m.contains("dessert first")&&m.endsWith("Yes or no?")),"asked in her own words, with no line of instructions: "+told)));
    }
}
