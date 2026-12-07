package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.house.SeatEntity;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.792, Until Evening, the bus and the first night (docs/superpowers/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md):
 * the readers sit on the coach, and stay sat through each change of coach.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningBusTests {
    private UntilEveningBusTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_bus_sits") public static void sits(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_swap") public static void swap(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_seatmates") public static void mates(ServerLevel l){UntilEveningTests.close();}

    /** An empty seat, from the coach's origin, by nobody: the third row, right of the aisle. */
    static final BlockPos FREE=new BlockPos(1,0,-3);
    /** Where a reader is sat, the block their seat stands on, or null. */
    static BlockPos seat(ServerPlayer p){return p.getVehicle() instanceof SeatEntity s?s.support():null;}

    /** A hand on an empty seat of the coach on the road sits the reader in it, facing up the coach; a busmate's seat is theirs. */
    @GameTest(template="empty",batch="until_evening_bus_sits",timeoutTicks=3000)
    public static void aReaderSitsOnTheCoach(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"sitter")
            .thenWaitUntil(()->h.assertTrue(LowryPeople.find(l,f.base(P),LowryPeople.WALT)!=null,"Walt aboard"))
            .thenExecute(()->{var r=f.base(P).offset(LowrySite.R);
                f.at(c[0],P,LowrySite.R.getX()+1.5,0,LowrySite.R.getZ()-3.5);
                h.assertTrue(HouseSitting.sit(c[0],r.offset(FREE)),"sat in an empty seat");
                h.assertTrue(r.offset(FREE).equals(seat(c[0])),"in that seat: "+seat(c[0]));
                h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(c[0].getYRot()-180F))<1,"facing up the coach: "+c[0].getYRot());
                c[0].stopRiding();
                var walt=LowryPeople.find(l,f.base(P),LowryPeople.WALT).blockPosition();
                f.at(c[0],P,walt.getX()-f.base(P).getX()+.5,0,walt.getZ()-f.base(P).getZ()+1.5);
                h.assertFalse(HouseSitting.sit(c[0],walt),"not in Walt's seat");})
            .thenSucceed();
    }

    /** Sat on the road, sat in the same seat of the coach at the kiosk, of the coach on the road again, and of the coach in the bay. */
    @GameTest(template="empty",batch="until_evening_bus_swap",timeoutTicks=4000)
    public static void seatedThroughTheSwap(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"seated")
            .thenExecute(()->{var b=f.base(P);f.at(c[0],P,LowrySite.R.getX()+1.5,0,LowrySite.R.getZ()-3.5);
                h.assertTrue(HouseSitting.sit(c[0],b.offset(LowrySite.R).offset(FREE)),"sat on the road");
                UntilEvening.skip(l,b,LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(f.base(P).offset(LowrySite.K).offset(FREE).equals(seat(c[0])),"sat in the same seat at the kiosk: "+seat(c[0]));
                UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.TO_LOWRY,"on to Lowry"))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(f.base(P).offset(LowrySite.R).offset(FREE).equals(seat(c[0])),"sat on the road again: "+seat(c[0]));
                UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_BAY,"in the bay"))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(f.base(P).offset(LowrySite.B).offset(FREE).equals(seat(c[0])),"sat in the bay: "+seat(c[0]));
                c[0].stopRiding();h.assertTrue(seat(c[0])==null&&LowryCoach.aboard(f.base(P).offset(LowrySite.B),c[0].position()),"stood up aboard");})
            .thenSucceed();
    }

    /** Sits a reader in a seat of the coach on the road, from its origin. */
    static void sitAt(LiteraryTests.Fixture f,ServerPlayer p,int x,int z){
        var seat=f.base(P).offset(LowrySite.R).offset(x,0,z);
        f.at(p,P,seat.getX()-f.base(P).getX()+.5,0,seat.getZ()-f.base(P).getZ()+.5);
        HouseSitting.sit(p,seat);
    }
    static int said(LiteraryTests.Fixture f,ServerPlayer p,int who){return LowryBusTalk.said(f.base(P),p.getUUID(),who);}

    /** Three readers sat by Walt, Odile and Benny: Walt says one line and no more, Odile her three spaced out, Benny on and on; Benny's
     * reader stands up and he stops, sits again and he goes on from where he was. */
    @GameTest(template="empty",batch="until_evening_bus_seatmates",timeoutTicks=4000)
    public static void eachInTheirOwnWay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[3];var l=f.level(P);var n=new int[1];
        int walt=LowryPeople.WALT,odile=LowryPeople.ODILE,benny=LowryPeople.BENNY;
        UntilEveningTests.riding(h,f,c,"mate")
            .thenWaitUntil(()->{for(int w:new int[]{walt,odile,benny})h.assertTrue(LowryPeople.find(l,f.base(P),w)!=null,"aboard: "+w);})
            .thenExecute(()->{sitAt(f,c[0],-1,-5);sitAt(f,c[1],2,-6);sitAt(f,c[2],1,-8);
                for(var p:c)h.assertTrue(seat(p)!=null,p.getGameProfile().getName()+" sat");})
            .thenIdle(LowryBusTalk.FIRST_AFTER+2*LowryBusTalk.LITTLE_EVERY+40)
            .thenExecute(()->{h.assertTrue(said(f,c[0],walt)==1,"Walt, one line: "+said(f,c[0],walt));
                h.assertTrue(LowryPeople.find(l,f.base(P),walt).saidWithin(LowryTexts.SEATMATE[walt][0],2*LowryBusTalk.LITTLE_EVERY+60),"Walt's line");
                h.assertTrue(said(f,c[1],odile)==3,"Odile, three: "+said(f,c[1],odile));
                h.assertTrue(said(f,c[2],benny)>=4,"Benny, on and on: "+said(f,c[2],benny));
                h.assertTrue(said(f,c[0],benny)==0&&said(f,c[2],walt)==0,"each only to the reader beside them");
                c[2].stopRiding();n[0]=said(f,c[2],benny);})
            .thenIdle(5*LowryBusTalk.RAMBLE_EVERY)
            .thenExecute(()->{h.assertTrue(said(f,c[0],walt)==1&&said(f,c[1],odile)==3,"and no more: "+said(f,c[0],walt)+", "+said(f,c[1],odile));
                h.assertTrue(said(f,c[2],benny)==n[0],"stood up, Benny stops: "+said(f,c[2],benny));
                sitAt(f,c[2],1,-8);})
            .thenIdle(LowryBusTalk.FIRST_AFTER+5)
            .thenExecute(()->{h.assertTrue(said(f,c[2],benny)==n[0]+1,"sat again, he goes on: "+said(f,c[2],benny));
                var line=LowryTexts.SEATMATE[benny][LowryBusTalk.index(n[0],LowryTexts.SEATMATE[benny].length)];
                h.assertTrue(LowryPeople.find(l,f.base(P),benny).saidWithin(line,10),"from where he was: "+line);})
            .thenSucceed();
    }
}
