package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.771, Until Evening, part 2 (docs/UNTIL_EVENING_0_4_771.md): the people of Lowry Transfer, where they are by leg and day, what they
 * say, and the man who walks out down the cut on day 2.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningPeopleTests {
    private UntilEveningPeopleTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_people_faces") public static void faces(ServerLevel l){UntilEveningTests.close();}

    /** Every one of Lowry's people has a painted sheet, and sits in a chair row at its seat's height facing the row's way, and in a coach
     * seat a pixel higher. */
    @GameTest(template="empty",batch="until_evening_people_faces",timeoutTicks=8000)
    public static void everyoneOfLowryHasAFaceAndASeat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var l=f.level(P);
        h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,UntilEveningTests.box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{
                var b=f.base(P);
                for(int who=0;who<LowryPeople.CAST;who++){
                    var skin=LowryPeople.skin(LowryPeople.FIRST+who);
                    h.assertTrue(UntilEveningPeopleTests.class.getResource("/assets/the_oldest_house/textures/entity/literary_"+skin+".png")!=null,"a sheet for "+skin);
                }
                h.assertTrue(LowryPeople.size(LowryPeople.FIRST+LowryPeople.DANIEL)<.7&&LowryPeople.size(LowryPeople.FIRST+LowryPeople.LYLE)<1,"the boy and the fifteen-year-old are smaller");
                var a=LiteraryRegistry.ACTOR.get().create(l);a.bind(P,null);a.appearance(LiteraryActor.STRANGER,LowryPeople.FIRST+LowryPeople.WALT);
                var chair=b.offset(-12,0,-165);a.moveTo(chair.getX()+.5,chair.getY(),chair.getZ()+.27,90,0);l.addFreshEntity(a);
                var seat=ActorSeat.of(a);
                h.assertTrue(seat!=null&&seat.seatHeight()==6&&seat.facing()==Direction.EAST,"a chair row seats them at six pixels facing its way: "+seat);
                var coach=b.offset(LowrySite.R).offset(-2,0,-5);a.moveTo(coach.getX()+.5,coach.getY(),coach.getZ()+.5,180,0);
                seat=ActorSeat.of(a);
                h.assertTrue(seat!=null&&seat.seatHeight()==7&&seat.facing()==Direction.NORTH,"a coach seat seats them at seven pixels facing the front: "+seat);
                a.discard();
            })
            .thenExecute(UntilEveningTests::close).thenSucceed();
    }
}
