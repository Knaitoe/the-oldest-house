package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.house.SeatEntity;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.792, Until Evening, the bus and the first night (docs/design/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md):
 * the readers sit on the coach, and stay sat through each change of coach; whoever sits beside them talks in their own way; the clerk;
 * Lonnie put off at the kiosk; and the first night, the room lying down and Odile seeing the readers to bed.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningBusTests {
    private UntilEveningBusTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_bus_sits") public static void sits(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_swap") public static void swap(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_seatmates") public static void mates(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_clerk") public static void clerk(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_glass") public static void glass(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_lonnie_road") public static void lonnie0(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_lonnie_off") public static void lonnie1(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_room_lies") public static void lies(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_bedtime") public static void bedtime(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_bedtime_laid") public static void laid(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_bus_bedtime_later") public static void later(ServerLevel l){UntilEveningTests.close();}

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
            // Lonnie kept out of it: this is the seatmates alone, and at his time Benny would be up over the boy.
            .thenExecute(()->{LowryLonnie.stage(f.base(P),LowryLonnie.OFF);sitAt(f,c[0],-1,-5);sitAt(f,c[1],2,-6);sitAt(f,c[2],1,-8);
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

    static int count(ServerPlayer p,net.minecraft.world.item.Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}
    static boolean heard(ServerPlayer p,String line){return Talk.lines(p).stream().anyMatch(s->s.endsWith(line));}

    /** The clerk's panel: each question answered; coffee bought from her as from the rack, and the rack shut after; her goods gone from
     * the panel once bought; a second reader buys a candy bar of their own; goodbye closes it. */
    @GameTest(template="empty",batch="until_evening_bus_clerk",timeoutTicks=3000)
    public static void theClerk(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"clerk")
            .thenWaitUntil(()->h.assertTrue(LowryPeople.find(l,f.base(P),LowryPeople.CLERK)!=null,"the clerk at her counter"))
            .thenExecute(()->{
                UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.CLERK);
                for(var start:new String[]{"Coffee","A candy bar","Just change","What's at Lowry","Will the road","Many buses","Goodbye"})
                    h.assertTrue(Talk.replies(c[0]).stream().anyMatch(s->s.startsWith(start)),"offered: "+start+" in "+Talk.replies(c[0]));
                h.assertTrue(Talk.choose(c[0],"What's at Lowry")&&heard(c[0],LowryTexts.CLERK_LOWRY),"Lowry: "+Talk.lines(c[0]));
                h.assertTrue(Talk.choose(c[0],"Will the road")&&heard(c[0],LowryTexts.CLERK_ROAD),"the road");
                var clerk=LowryPeople.find(l,f.base(P),LowryPeople.CLERK);
                h.assertTrue(clerk!=null&&clerk.speaking()>0&&clerk.rhythm()==SpeechRhythm.cue(LowryTexts.CLERK_ROAD,SpeechRhythm.MAX),
                    "the clerk answers the follow-up with the new line");
                h.assertTrue(Talk.choose(c[0],"Many buses")&&heard(c[0],LowryTexts.CLERK_BUSES),"the buses");
                h.assertTrue(Talk.choose(c[0],"Coffee"),"coffee asked for");
                h.assertTrue(count(c[0],LowryRegistry.COFFEE.get())==1&&count(c[0],LowryRegistry.QUARTER.get())==6&&count(c[0],LowryRegistry.RECEIPT.get())==1,"a coffee, six quarters and the receipt");
                h.assertTrue(f.own(c[0],P).getString("Kiosk").equals("COFFEE")&&heard(c[0],LowryTexts.CLERK_SOLD[0]),"bought, and she says so");
                h.assertTrue(Talk.replies(c[0]).stream().noneMatch(s->s.startsWith("Coffee")||s.startsWith("A candy bar")||s.startsWith("Just change")),"nothing more to buy: "+Talk.replies(c[0]));
                var candy=f.base(P).offset(LowrySite.KIOSK_CANDY);
                h.assertTrue(UntilEvening.use(c[0],candy,l.getBlockState(candy))&&count(c[0],LowryRegistry.CANDY.get())==0,"the rack shut to them after");
                h.assertTrue(Talk.choose(c[0],"Goodbye")&&Talk.replies(c[0]).isEmpty(),"goodbye");
                UntilEveningPeopleTests.talkTo(f,c[1],LowryPeople.CLERK);
                h.assertTrue(Talk.choose(c[1],"A candy bar")&&count(c[1],LowryRegistry.CANDY.get())==1&&f.own(c[1],P).getString("Kiosk").equals("CANDY"),"the other reader's candy bar");})
            .thenSucceed();
    }

    /** 0.4.850: a pane stands between the counter and the clerk, and whoever points at the clerk points at the pane. A hand on it speaks to the clerk, from
     * each of the three places before the counter. */
    @GameTest(template="empty",batch="until_evening_bus_glass",timeoutTicks=3000)
    public static void theClerkIsSpokenToThroughTheGlass(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"glass")
            .thenWaitUntil(()->h.assertTrue(LowryPeople.find(l,f.base(P),LowryPeople.CLERK)!=null,"the clerk at her counter"))
            .thenExecute(()->{
                var b=f.base(P);var p=c[0];var clerk=LowryPeople.find(l,b,LowryPeople.CLERK);p.stopRiding();
                for(var goods:new BlockPos[]{LowrySite.KIOSK_COFFEE,LowrySite.KIOSK_REGISTER,LowrySite.KIOSK_CANDY}){
                    var stand=b.offset(goods).west();p.teleportTo(l,stand.getX()+.5,stand.getY(),stand.getZ()+.5,java.util.Set.of(),-90,0);
                    h.assertTrue(OnFoot.from(l,net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(stand.offset(-8,-2,-8),stand.offset(8,4,8)),stand).reached().size()>20,"there is ground before the counter at "+goods);
                    var eye=p.getEyePosition();var face=clerk.getEyePosition();
                    var hit=l.clip(new net.minecraft.world.level.ClipContext(eye,face,net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
                    h.assertTrue(hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&l.getBlockState(hit.getBlockPos()).is(net.minecraft.world.level.block.Blocks.GLASS_PANE),"the pane is pointed at from "+goods);
                    p.gameMode.useItemOn(p,l,p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,hit);
                    h.assertTrue(Talk.replies(p).stream().anyMatch(s->s.startsWith("What's at Lowry")),"spoken to through the glass at "+goods+": "+Talk.replies(p));
                    h.assertTrue(Talk.choose(p,"What's at Lowry")&&heard(p,LowryTexts.CLERK_LOWRY)&&Talk.choose(p,"Goodbye"),"answered through the glass");
                }})
            .thenSucceed();
    }

    /** 0.4.850: what is said through the glass is the clerk's. Whoever the reader spoke to before does not turn their head for it, though they stand by. */
    @GameTest(template="empty",batch="until_evening_bus_glass_turn",timeoutTicks=3000)
    public static void nobodyElseTurnsForTheClerksLine(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"turn")
            .thenWaitUntil(()->h.assertTrue(LowryPeople.find(l,f.base(P),LowryPeople.CLERK)!=null,"the clerk at her counter"))
            .thenExecute(()->{var driver=UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.DRIVER);h.assertTrue(c[0].getUUID().equals(driver.addressee()),"the driver turns to a reader who speaks to them");})
            .thenWaitUntil(()->h.assertTrue(LowryPeople.find(l,f.base(P),LowryPeople.DRIVER).addressee()==null,"and after a while away again"))
            .thenExecute(()->{
                var b=f.base(P);var p=c[0];var clerk=LowryPeople.find(l,b,LowryPeople.CLERK);var driver=LowryPeople.find(l,b,LowryPeople.DRIVER);
                var stand=b.offset(LowrySite.KIOSK_REGISTER).west();p.stopRiding();p.teleportTo(l,stand.getX()+.5,stand.getY(),stand.getZ()+.5,java.util.Set.of(),-90,0);
                driver.moveTo(stand.getX()+.5,stand.getY(),stand.getZ()+2.5);
                var hit=l.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),clerk.getEyePosition(),net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
                p.gameMode.useItemOn(p,l,p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,hit);
                h.assertTrue(p.getUUID().equals(clerk.addressee()),"the clerk turns to a reader who speaks to her: "+clerk.addressing());
                h.assertTrue(driver.addressee()==null,"and the driver, who stands by, does not: "+driver.addressing());})
            .thenSucceed();
    }

    static BlockPos block(LiteraryTests.Fixture f,int who){var a=LowryPeople.find(f.level(P),f.base(P),who);return a==null?null:a.blockPosition().subtract(f.base(P));}

    /** Lonnie in the back row, and the driver only asks the reader to sit; up the aisle to sit by the reader sitting alone, talking at
     * them; then over Mrs. Tran and the boy, reaching, and Benny up in the aisle; told of now, the driver says he sees him. */
    @GameTest(template="empty",batch="until_evening_bus_lonnie_road",timeoutTicks=3000)
    public static void lonnieOnTheRoad(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var r=LowrySite.R;
        UntilEveningTests.riding(h,f,c,"lonnie")
            .thenWaitUntil(()->h.assertTrue(r.offset(2,0,-13).equals(block(f,LowryPeople.LONNIE)),"Lonnie in the back row: "+block(f,LowryPeople.LONNIE)))
            .thenExecute(()->{var d=UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.DRIVER);
                h.assertTrue(d.saidWithin(LowryTexts.DRIVER_MOVING,5),"in the back row, he is not the driver's yet");
                sitAt(f,c[0],-2,-3);h.assertTrue(seat(c[0])!=null,"the reader sits alone");
                UntilEvening.skip(l,f.base(P),LowryLonnie.UP_AT);})
            .thenWaitUntil(()->h.assertTrue(r.offset(-1,0,-3).equals(block(f,LowryPeople.LONNIE))&&LowryPeople.find(l,f.base(P),LowryPeople.LONNIE).gesture()==LowryPeople.SIT,"sat by the reader: "+block(f,LowryPeople.LONNIE)))
            .thenWaitUntil(()->h.assertTrue(said(f,c[0],LowryPeople.LONNIE)>=2,"talking at them: "+said(f,c[0],LowryPeople.LONNIE)))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryLonnie.TO_BOY-LowryLonnie.UP_AT))
            .thenWaitUntil(()->{h.assertTrue(r.offset(0,0,-10).equals(block(f,LowryPeople.LONNIE))&&LowryPeople.find(l,f.base(P),LowryPeople.LONNIE).gesture()==LowryPeople.REACH,"over Mrs. Tran and the boy: "+block(f,LowryPeople.LONNIE));
                h.assertTrue(r.offset(0,0,-8).equals(block(f,LowryPeople.BENNY))&&LowryPeople.find(l,f.base(P),LowryPeople.BENNY).gesture()==LowryPeople.STAND,"Benny up: "+block(f,LowryPeople.BENNY));})
            .thenExecute(()->{var d=UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.DRIVER);h.assertTrue(d.saidWithin(LowryTexts.DRIVER_LONNIE,5),"told of, the driver sees him");})
            .thenSucceed();
    }

    /** At the kiosk, with the stop long enough: the door holds for Lonnie; the driver gets up and walks him off; he is on the lot, and
     * then the door shuts; on the road to Lowry he is nowhere. */
    @GameTest(template="empty",batch="until_evening_bus_lonnie_off",timeoutTicks=4000)
    public static void walkedOffAtTheKiosk(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var up=new boolean[1];
        UntilEveningTests.riding(h,f,c,"put")
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenExecute(()->{h.assertTrue(LowrySite.K.offset(0,0,-10).equals(block(f,LowryPeople.LONNIE)),"Lonnie still over the boy: "+block(f,LowryPeople.LONNIE));
                UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS);})
            .thenWaitUntil(()->{var k=f.base(P).offset(LowrySite.K);var a=LowryPeople.find(l,f.base(P),LowryPeople.LONNIE);
                if(LowryPeople.find(l,f.base(P),LowryPeople.DRIVER).gesture()==LowryPeople.STAND)up[0]=true;
                if(a!=null&&LowryCoach.aboard(k,a.position()))h.assertTrue(UntilEveningTests.frontOpen(l,k),"the door holds while he is aboard");
                h.assertTrue(a!=null&&!LowryCoach.aboard(k,a.position())&&LowrySite.KIOSK_LOT.isInside(a.blockPosition().subtract(f.base(P))),"off, on the lot");})
            .thenExecute(()->h.assertTrue(up[0],"the driver got up for him"))
            .thenWaitUntil(()->h.assertFalse(UntilEveningTests.frontOpen(l,f.base(P).offset(LowrySite.K)),"then the door shuts"))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.TO_LOWRY,"on to Lowry"))
            .thenIdle(30)
            .thenExecute(()->h.assertTrue(LowryPeople.find(l,f.base(P),LowryPeople.LONNIE)==null,"Lonnie is nowhere"))
            .thenSucceed();
    }

    /** The evening's state of the waiting room on a day, all well and nobody eating. */
    static LowryPeople.State evening(int day){return new LowryPeople.State(LowryRide.Leg.AT_BAY,true,day,false,true,0L,false,0L,0,LowryPeople.ALL_WELL,0L,0L,0L,0L,0);}

    /** In the evening the waiting room beds down, every one of them asleep: across their own chairs, on the floor in front of their row, or
     * in their chair; at least five of each lying down, each on the floor on a clear cell with a floor under it. */
    @GameTest(template="empty",batch="until_evening_bus_room_lies",timeoutTicks=8000)
    public static void theRoomLiesDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var l=f.level(P);
        h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,UntilEveningTests.box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{
                var b=f.base(P);
                for(int day:new int[]{0,1,5}){
                    var s=evening(day);int across=0,floor=0;
                    for(int who=0;who<LowryPeople.CAST;who++){
                        // The waiting room's: from day 14 (index 5) the fed camp keeps the break room, and its watch stands (LowryStaff).
                        var spot=LowryPeople.spot(s,who);if(spot==null||!LowrySite.WAITING_ROOM.contains(spot.at()))continue;
                        h.assertTrue(LowryPeople.asleep(spot.gesture()),"asleep on day "+(day+1)+": "+LowryTexts.NAMES[who]+" holds "+spot.gesture());
                        if(spot.gesture()==LowryPeople.BUNK)across++;
                        if(spot.gesture()!=LowryPeople.SLEEP)continue;
                        floor++;var cell=BlockPos.containing(spot.at()).offset(b);
                        h.assertTrue(l.getBlockState(cell).isAir()&&l.getBlockState(cell.below()).isFaceSturdy(l,cell.below(),Direction.UP),"a clear floor for "+LowryTexts.NAMES[who]+" at "+spot.at());
                    }
                    h.assertTrue(across>=5&&floor>=5,"day "+(day+1)+": "+across+" across their chairs, "+floor+" on the floor");
                }
            })
            .thenExecute(UntilEveningTests::close).thenSucceed();
    }

    /** On the first evening, a while in, Odile gets up, goes to the reader standing in the room and tells them to lie down, and goes back
     * and lies across her chairs; once. */
    @GameTest(template="empty",batch="until_evening_bus_bedtime",timeoutTicks=6000)
    public static void odileTellsTheReader(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"bedtime")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her chair"))
            .thenExecute(()->{f.at(c[0],P,.5,0,-168.5);UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH+LowryBedtime.TELL_AT);})
            .thenWaitUntil(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);h.assertTrue(a!=null&&a.gesture()==LowryPeople.STAND,"she gets up");})
            .thenWaitUntil(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);
                h.assertTrue(a.saidWithin(LowryTexts.ODILE_SLEEP,40),"she tells them to lie down");
                h.assertTrue(a.distanceTo(c[0])<3,"come to them: "+a.distanceTo(c[0]));
                h.assertTrue(f.own(c[0],P).getBoolean("ToldSleep"),"told, kept");})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE)&&LowryPeople.find(l,f.base(P),LowryPeople.ODILE).gesture()==LowryPeople.BUNK,"back, and lying across her chairs"))
            .thenIdle(120)
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);
                h.assertTrue(a.gesture()==LowryPeople.BUNK&&!a.saidWithin(LowryTexts.ODILE_SLEEP,110),"once");})
            .thenSucceed();
    }

    /** With one reader lying down and one standing, she tells only the one standing. */
    @GameTest(template="empty",batch="until_evening_bus_bedtime_laid",timeoutTicks=6000)
    public static void notTheReaderLyingDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        UntilEveningPeopleTests.insideAll(h,f,c,"abed")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her chair"))
            .thenExecute(()->{UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH);f.at(c[1],P,.5,0,-168.5);
                h.assertTrue(UntilEveningDaysTests.use(f,c[0],-14,-167)&&c[0].isSleeping(),"one lies down");
                UntilEvening.skip(l,f.base(P),LowryBedtime.TELL_AT);})
            .thenWaitUntil(()->h.assertTrue(f.own(c[1],P).getBoolean("ToldSleep"),"the one standing is told"))
            .thenExecute(()->{h.assertTrue(c[0].isSleeping(),"the other still lying there");
                h.assertFalse(f.own(c[0],P).getBoolean("ToldSleep"),"and not told");})
            .thenSucceed();
    }

    /** On the evenings after the first she stays where she lies. */
    @GameTest(template="empty",batch="until_evening_bus_bedtime_later",timeoutTicks=6000)
    public static void onlyDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"later")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),1))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her chair"))
            .thenExecute(()->{f.at(c[0],P,.5,0,-168.5);UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH+LowryBedtime.TELL_AT);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE)&&LowryPeople.asleep(LowryPeople.find(l,f.base(P),LowryPeople.ODILE).gesture()),"asleep"))
            .thenIdle(200)
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);
                h.assertTrue(LowryPeople.asleep(a.gesture())&&!a.saidWithin(LowryTexts.ODILE_SLEEP,200),"she does not get up");
                h.assertFalse(f.own(c[0],P).getBoolean("ToldSleep"),"not told");})
            .thenSucceed();
    }
}
