package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.779, Tether, part 1 (docs/TETHER_0_4_779.md, from docs/superpowers/specs/2026-12-06-tether-design.md): the station built whole in
 * the void, a reader coming in through a hallway door into the module in the suit, low gravity, nothing that hurts, and the airlock
 * that commits them. Not dealt in this part.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_tether") @PrefixGameTestTemplate(false)
public final class TetherTests {
    private TetherTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.TETHER;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="tether") public static void done(ServerLevel l){close();}

    /** The place is in the House's lists: a one-shot story outside, each reader in a copy of their own, its paper and end, its door,
     * miniature and name on the stair, and not dealt at any depth. */
    @GameTest(template="empty",batch="tether",timeoutTicks=2000)
    public static void placeIsWiredAndNotDealt(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("tether")==P&&P.slot()==262,"the id names the place, slot 262");
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story outside");
        h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==0,"each reader their own copy");
        h.assertTrue(LiteraryRooms.source(P).equals(TetherSite.CHECKLIST)&&LiteraryRooms.ending(P).equals(TetherSite.ENDING),"its paper and its end");
        var text=String.join(" ",LiteraryTexts.source(P).get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());
        h.assertTrue(text.contains("Do not unclip")&&text.contains("Hand over hand"),"the checklist's lines");
        h.assertTrue(LiteraryTexts.hint(P)!=null&&!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("space"),"a hint that does not name space");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<12;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertTrue(d.returnDepth(id)>=Tether.DEPTH,"the reader is deep enough");
        h.assertFalse(Tether.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt in part 1, at any depth");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.TETHER,"its own door");
        h.assertTrue(MiniatureNotes.flavour(P).contains("thimble"),"its miniature");
        h.assertTrue(StaircaseProse.place("tether").equals("the station above the Earth"),"its name on the stair");
        var b=f.base(P);
        h.assertTrue(SceneClock.time(SceneClock.at(f.origin,b,NovelRooms.dimension(P)),0,13000)==4000,"the sun full on it, and still");
        close();h.succeed();
    }
}
