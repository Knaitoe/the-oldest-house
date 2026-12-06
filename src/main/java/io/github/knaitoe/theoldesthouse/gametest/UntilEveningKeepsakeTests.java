package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBuilder;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): what a reader keeps. One quarter goes home with them; the pay phone in
 * the manor's hall takes it and rings four times; the mailbox on the porch takes Walt's letter until the next day; a manor built before
 * has both fitted once.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningKeepsakeTests {
    private UntilEveningKeepsakeTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_keepsake_quarter") public static void quarter(ServerLevel l){UntilEveningTests.close();}

    /** A reader's quarters: their own, or those lent. */
    static int quarters(ServerPlayer p,boolean lent){
        int n=0;var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryRegistry.QUARTER.get())&&LowryThings.lent(s)==lent)n+=s.getCount();}
        return n;
    }
    static String last(ServerPlayer p){var all=UntilEveningQuartersTests.told(p);return all.isEmpty()?"":all.get(all.size()-1);}

    /** Three quarters left at the bus out: one goes home, theirs; the others go back. */
    @GameTest(template="empty",batch="until_evening_keepsake_quarter",timeoutTicks=20000)
    public static void aQuarterGoesHome(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningOutTests.onNineteen(h,f,c,"quarter")
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"Benny by the bin"))
            .thenExecute(()->{var p=c[0];UntilEveningAccountTests.eatThePlate(f,p);back[0]=UntilEveningTests.sendable(f,p);
                var own=f.own(p,P);LowryThings.lend(p,LowryThings.quarters(3),own.getLong("LowryRun"),own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                h.assertTrue(quarters(p,true)==3,"three lent quarters");})
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenExecute(()->UntilEveningOutTests.aboardB(f,c[0],0))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.TAKE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];h.assertTrue(quarters(p,false)==1,"one quarter, their own: "+quarters(p,false));h.assertTrue(quarters(p,true)==0,"none lent: "+quarters(p,true));})
            .thenSucceed();
    }
    /** Once a stay: a second call keeps no second quarter. */
    @GameTest(template="empty",batch="until_evening_keepsake_once",timeoutTicks=200)
    public static void oneQuarterOnly(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"until_evening_once");var own=new CompoundTag();
        LowryThings.lend(p,LowryThings.quarters(3),7L,own);LowryKeepsakes.keepQuarter(p,7L,own);
        LowryThings.lend(p,LowryThings.quarters(3),7L,own);LowryKeepsakes.keepQuarter(p,7L,own);
        int mine=quarters(p,false);NativeTestPlayers.remove(p);
        h.assertTrue(mine==1,"one quarter kept: "+mine);h.succeed();
    }
    /** The pay phone takes the quarter and rings four times; nobody picks up. */
    @GameTest(template="empty",batch="until_evening_keepsake_phone",timeoutTicks=600)
    public static void thePhoneRingsFourTimes(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"until_evening_caller");var at=h.absolutePos(new BlockPos(1,2,1));
        h.startSequence().thenExecute(()->{h.getLevel().setBlockAndUpdate(at,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.PAY_PHONE,Direction.WEST));
                p.setItemInHand(InteractionHand.MAIN_HAND,LowryThings.quarters(1));
                h.assertTrue(LowryKeepsakes.phone(p,at),"the phone takes the hand");h.assertTrue(p.getMainHandItem().isEmpty(),"the quarter is gone");
                p.setItemInHand(InteractionHand.MAIN_HAND,LowryThings.quarters(1));})
            .thenIdle(50)
            .thenExecute(()->{LowryKeepsakes.phone(p,at);h.assertTrue(!p.getMainHandItem().isEmpty(),"while it rings a hand does nothing");
                h.assertTrue(LowryKeepsakes.rang(p)==1,"the first ring: "+LowryKeepsakes.rang(p));})
            .thenIdle(4*60+40-50)
            .thenExecute(()->{h.assertTrue(LowryKeepsakes.rang(p)==4,"four rings: "+LowryKeepsakes.rang(p));h.assertTrue(last(p).equals("Nobody picks up."),"nobody picks up: "+last(p));
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);LowryKeepsakes.phone(p,at);
                h.assertTrue(last(p).equals("A pay phone. It takes quarters."),"no quarter: "+last(p));NativeTestPlayers.remove(p);})
            .thenSucceed();
    }
    /** Walt's letter posted: in the box, flag up, until the next House day; then gone. */
    @GameTest(template="empty",batch="until_evening_keepsake_post",timeoutTicks=200)
    public static void theLetterIsPosted(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"until_evening_poster");var at=h.absolutePos(new BlockPos(1,1,1));var w=h.getLevel().getServer().overworld();
        h.getLevel().setBlockAndUpdate(at,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.MAILBOX,Direction.NORTH));
        LowryKeepsakes.mailbox(p,at);String empty=last(p);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LowryRegistry.LETTER.get()));LowryKeepsakes.mailbox(p,at);
        boolean gone=p.getMainHandItem().isEmpty();String posted=last(p);
        LowryKeepsakes.mailbox(p,at);String inBox=last(p);
        w.setDayTime(w.getDayTime()+24000);LowryKeepsakes.mailbox(p,at);String taken=last(p);NativeTestPlayers.remove(p);
        h.assertTrue(empty.equals("An empty mailbox."),"nothing posted: "+empty);
        h.assertTrue(gone&&posted.equals("You put the letter in the box and put the flag up."),"posted: "+posted);
        h.assertTrue(inBox.equals("The letter is in the box, and the flag is up."),"in the box: "+inBox);
        h.assertTrue(taken.equals("The box is empty, and the flag is down."),"taken the next day: "+taken);
        h.succeed();
    }
    /** A manor built before: fitted once, only into empty cells, and never again. */
    @GameTest(template="empty",batch="until_evening_keepsake_fit",timeoutTicks=600)
    public static void oldManorsAreFittedOnce(GameTestHelper h){
        ServerLevel l=h.getLevel();BlockPos origin=h.absolutePos(BlockPos.ZERO).offset(48,8,48);
        HouseBuilder.build(l,origin);
        var phone=origin.offset(LowryKeepsakes.PHONE);var box=origin.offset(LowryKeepsakes.MAILBOX);
        h.assertTrue(isA(l.getBlockState(phone),HouseholdFurnitureBlock.Kind.PAY_PHONE,Direction.WEST),"a new manor has its pay phone: "+l.getBlockState(phone));
        h.assertTrue(isA(l.getBlockState(box),HouseholdFurnitureBlock.Kind.MAILBOX,Direction.NORTH),"and its mailbox: "+l.getBlockState(box));
        l.setBlockAndUpdate(phone,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(box,Blocks.AIR.defaultBlockState());
        LabyrinthData.get(l.getServer()).setStateEntry(LowryKeepsakes.FITTED,l.dimension().location().toString(),new CompoundTag());
        LowryKeepsakes.fit(l,origin);
        h.assertTrue(isA(l.getBlockState(phone),HouseholdFurnitureBlock.Kind.PAY_PHONE,Direction.WEST),"fitted: the pay phone, facing into the hall: "+l.getBlockState(phone));
        h.assertTrue(isA(l.getBlockState(box),HouseholdFurnitureBlock.Kind.MAILBOX,Direction.NORTH),"fitted: the mailbox, facing the street: "+l.getBlockState(box));
        l.setBlockAndUpdate(phone,Blocks.AIR.defaultBlockState());LowryKeepsakes.fit(l,origin);
        h.assertTrue(l.getBlockState(phone).isAir(),"never again: "+l.getBlockState(phone));
        h.succeed();
    }
    static boolean isA(net.minecraft.world.level.block.state.BlockState s,HouseholdFurnitureBlock.Kind kind,Direction facing){
        return s.is(HouseBlocks.HOUSEHOLD_FURNITURE.get())&&s.getValue(HouseholdFurnitureBlock.KIND)==kind&&s.getValue(HouseholdFurnitureBlock.FACING)==facing;
    }

    /** A House bed (docs/UNTIL_EVENING_PROPOSAL.md, afterwards): a home bed in the reader's own world, or one of the manor's; not one
     * out in the House past the manor, and not while awake. */
    @GameTest(template="empty",batch="until_evening_keepsake_bed",timeoutTicks=100)
    public static void aManorBedIsAHouseBed(GameTestHelper h){
        var s=h.getLevel().getServer();var house=HouseTestLevel.get(s,io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR);
        var p=NativeTestPlayers.survival(h,"until_evening_manor_sleeper");
        var storage=s.overworld().getDataStorage();var old=io.github.knaitoe.theoldesthouse.house.HouseSavedData.get(s);
        var origin=new BlockPos(57000,80,57000);var built=new io.github.knaitoe.theoldesthouse.house.HouseSavedData();built.markSpawned(origin);
        boolean manor,awake,beyond;
        storage.set("the_oldest_house",built);
        try{
            p.teleportTo(house,origin.getX()+io.github.knaitoe.theoldesthouse.house.HouseLayout.AXIS_X+.5,origin.getY()+1,origin.getZ()+10.5,0,0);
            p.setSleepingPos(p.blockPosition());manor=LowryAfter.houseBed(p);
            p.clearSleepingPos();awake=LowryAfter.houseBed(p);
            p.teleportTo(house,origin.getX()-300.5,origin.getY()+1,origin.getZ()-300.5,0,0);p.setSleepingPos(p.blockPosition());beyond=LowryAfter.houseBed(p);
        }finally{storage.set("the_oldest_house",old);p.clearSleepingPos();NativeTestPlayers.remove(p);}
        h.assertTrue(manor,"a bed in the manor");
        h.assertFalse(awake,"not awake");
        h.assertFalse(beyond,"not out in the House past the manor");
        h.succeed();
    }

    /** Once only, on a rare night at least three days after riding out: the chime, far off; then never again. */
    @GameTest(template="empty",batch="until_evening_keepsake_chime",timeoutTicks=200)
    public static void theChimeOnce(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"until_evening_sleeper");var d=LabyrinthData.get(h.getLevel().getServer());var id=p.getUUID();
        long first=-1,next=-1,plain=-1;
        for(long day=3;next<0;day++){if(LowryAfter.rare(id,day)){if(first<0)first=day;else next=day;}else if(first<0&&plain<0)plain=day;}
        if(plain<0)for(long day=first+1;plain<0;day++)if(!LowryAfter.rare(id,day))plain=day;
        boolean unfinished=LowryAfter.chime(p,first);
        var own=LiteraryVignettes.personal(d,id,P);own.putBoolean("Completed",true);own.putLong("OutDay",0);LiteraryVignettes.save(d,id,P,own);
        boolean early=false;for(long day=0;day<3;day++)if(LowryAfter.rare(id,day)&&LowryAfter.chime(p,day))early=true;
        boolean notRare=LowryAfter.chime(p,plain);
        boolean came=LowryAfter.chime(p,first);boolean chimed=LiteraryVignettes.personal(d,id,P).getBoolean("Chimed");
        boolean again=LowryAfter.chime(p,next);
        p.connection.resumeFlushing();long heard=NativeTestPlayers.sounds(p).stream().filter(s->s.getSound().value()==LowryRegistry.CHIME.get()).count();
        NativeTestPlayers.remove(p);
        h.assertFalse(unfinished,"not before the story is finished");
        h.assertFalse(early,"not in the first three days");
        h.assertFalse(notRare,"not on a night that is not rare");
        h.assertTrue(came&&chimed,"on the first rare night three days after: "+first);
        h.assertFalse(again,"never again");
        h.assertTrue(heard==1,"heard once: "+heard);
        h.succeed();
    }
}
