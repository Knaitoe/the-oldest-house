package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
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
 * 0.4.819, He Did It (docs/HE_DID_IT_0_4_819.md, from docs/superpowers/specs/2026-12-13-he-did-it-design.md): the family house built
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
    @GameTest(template="empty",batch="he_did_it_built",timeoutTicks=2000)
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
    @GameTest(template="empty",batch="he_did_it_no",timeoutTicks=2000)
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
    @GameTest(template="empty",batch="he_did_it_seek",timeoutTicks=2000)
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
    @GameTest(template="empty",batch="he_did_it_bolt",timeoutTicks=2000)
    public static void aBoltedDoorWillNotOpen(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("hdi_bolt",P);f.at(p[0],P,-.5,0,-6.5);
                HeDidIt.house(p[0],w->{w.putInt("Beat",HeDidIt.ALIBI);w.putInt("Bolt",SitterSite.Door.KITCHEN.ordinal()+1);w.putInt("BoltFor",60);});
                f.click(p[0],P,SitterSite.Door.KITCHEN.at);}).thenIdle(2)
            .thenExecute(()->h.assertTrue(!SitterSite.open(f.level(P),f.base(P),SitterSite.Door.KITCHEN),"bolted from the other side")).thenIdle(70)
            .thenExecute(()->{h.assertTrue(HeDidIt.house(p[0]).getInt("Bolt")==0,"the bolt slides back");
                f.click(p[0],P,SitterSite.Door.KITCHEN.at);}).thenIdle(2)
            .thenExecute(()->h.assertTrue(SitterSite.open(f.level(P),f.base(P),SitterSite.Door.KITCHEN)||at(f,SitterSite.Door.KITCHEN.at).is(Blocks.SPRUCE_DOOR),"free again")));
    }
}
