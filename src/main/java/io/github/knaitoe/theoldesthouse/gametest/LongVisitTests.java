package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.neoforged.neoforge.gametest.*;

/** 0.4.834: a reader may stay in a story for as long as they like. After an hour its time stood still: what comes now and then came every quarter of a second, and what was still to come never did. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class LongVisitTests {
    /** An hour, less a tick or two. */
    private static final int HOUR=71995;
    private static LiteraryTests.Fixture active;
    private LongVisitTests(){}
    private static LiteraryTests.Fixture fixture(GameTestHelper h){active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static void count(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place,java.util.function.Consumer<CompoundTag> change){var own=f.own(p,place);change.accept(own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);}

    @GameTest(template="empty",batch="long_visit_wind",timeoutTicks=2400) public static void afterAnHourInTheForestTheWindStillComesOnlyNowAndThen(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.HOLY_RABBIT;var p=f.player("long_visit_wind",place);
        count(f,p,place,own->{own.putBoolean("Committed",true);own.putString("CommitAction","agreed_to_stay_with_father");own.putInt("Present",HOUR);own.putInt("ThisVisitTicks",HOUR);});NativeTestPlayers.sounds(p);
        h.startSequence().thenIdle(200).thenExecute(()->{
            NativeTestPlayers.flush(p);long gusts=NativeTestPlayers.sounds(p).stream().filter(s->s.getSound().value()==LiteraryRegistry.BLIZZARD.get()).count();var own=f.own(p,place);
            h.assertTrue(gusts>=1&&gusts<=3,"in ten seconds the wind comes two or three times: "+gusts);
            h.assertTrue(own.getInt("Present")>=HOUR+195&&own.getInt("ThisVisitTicks")>=HOUR+195,"and the visit goes on being counted: "+own.getInt("Present")+", "+own.getInt("ThisVisitTicks"));
        }).thenIdle(1).thenSucceed();
    }
    @GameTest(template="empty",batch="long_visit_tunnel",timeoutTicks=2400) public static void afterAnHourInTheTunnelItsLightStillTurnsGreen(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.TUNNEL_PERIPHERY;var p=f.player("long_visit_tunnel",place);f.at(p,place,.5,0,-3);
        h.startSequence().thenIdle(10).thenExecute(()->count(f,p,place,own->own.putInt("UncannyAge",HOUR))).thenIdle(200)
            .thenExecute(()->h.assertTrue(UncannyStories.green(f.own(p,place)),"its light is green for the last five seconds of every twelve: "+f.own(p,place).getInt("UncannyAge"))).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="long_visit_wind") public static void windDone(ServerLevel l){close();}
    @AfterBatch(batch="long_visit_tunnel") public static void tunnelDone(ServerLevel l){close();}
}
