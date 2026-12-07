package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * 0.4.793, Until Evening, the camp, part 4 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md): a reader may rob
 * anyone.
 * <ul>
 * <li>Each person carries one thing ({@link #pocket}), once a stay. A stoop on one living, with nothing in their lap, goes through their
 * pockets ({@link #rob}): asleep and unseen, it is the reader's; awake, or seen, nothing is taken and the reader is caught, by the six
 * as the camp's stage has it (LowryTheft) or by another camp as at its box (LowryBox).</li>
 * <li>A stoop on one of the six dead, not yet carried out, takes their coat, once ({@link #strip}): taking from the dead is not theft.</li>
 * <li>A coat put on one of the six living ({@link #dress}) halves the cold away from the fire (LowryCamp.warm).</li>
 * </ul>
 */
public final class LowryPockets {
    private LowryPockets(){}

    /** What a person carries: a coat, quarters, cigarettes or a paperback; the boy, the driver and the clerk nothing. */
    public static ItemStack pocket(int who){
        return switch(who){
            case LowryPeople.WALT,LowryPeople.MARNIE->LowryThings.keep(LowryThings.Keep.COAT);
            case LowryPeople.ODILE,LowryPeople.DENA->LowryThings.quarters(2);
            case LowryPeople.RO,LowryPeople.RUDD,LowryPeople.LYLE->LowryThings.keep(LowryThings.Keep.CIGARETTES);
            // 0.4.798: a paperback in each camp (LowryReading): Benny's crosswords, Ada's hymns, a Corliss passenger's romance.
            case LowryPeople.BENNY->LowryReading.paperback(LowryReading.CROSSWORDS,LowryReading.BENNY_INSIDE);
            case LowryPeople.CORLISS_A->LowryReading.paperback(LowryReading.NURSE,LowryReading.CORLISS_INSIDE);
            case LowryPeople.TRAN->LowryThings.quarters(3);
            case LowryPeople.COPE->LowryThings.quarters(4);
            case LowryPeople.GIL->LowryThings.quarters(1);
            case LowryPeople.ADA->LowryReading.paperback(LowryReading.HYMNS,LowryReading.ADA_INSIDE);
            default->who>=LowryPeople.CORLISS_A&&who<=LowryPeople.GANNETT_D?LowryThings.quarters(1):ItemStack.EMPTY;
        };
    }
    /** How a thing is said: "a coat", "two quarters", "cigarettes", "a paperback". */
    static String said(ItemStack s){
        if(s.is(LowryThings.Keep.COAT.item()))return "a coat";
        if(s.is(LowryThings.Keep.CIGARETTES.item()))return "a pack of cigarettes";
        if(s.is(LowryThings.Keep.PAPERBACK.item()))return "a paperback";
        return switch(s.getCount()){case 1->"a quarter";case 2->"two quarters";case 3->"three quarters";default->"four quarters";};
    }

    /**
     * A stoop on a living person whose lap is empty. Robbed already this stay, or carrying nothing, they have nothing to give. Asleep and
     * seen by nobody (LowryPeople.seenBy), what they carry is lent to the reader (own {@code Robbed}, by who). Awake, they catch the reader
     * at it themselves; asleep but seen, whoever saw does; either way nothing is taken: one of the six catches as LowryTheft.caught,
     * another camp's person as at that camp's box (LowryBox.caught), a fellow reader only sees. One of the six robbed, or reached for,
     * thinks {@link LowryCamp#ROBBED} of the reader.
     */
    static boolean rob(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a);
        if(who<0||who>=LowryPeople.CAST||who==LowryPeople.DRIVER||who==LowryPeople.CLERK||who==LowryPeople.LONNIE||!r.bayDown||LowryDeaths.gone(r,who))return false;
        if(who<LowryBox.SIX&&!r.share.get(who).isEmpty())return false;
        // 0.4.798: Walt's letter is in his lap while he has it, and is what a stoop finds first (LowryLetter.fromLap).
        if(who==LowryPeople.WALT&&LowryLetter.inLap(r))return LowryLetter.fromLap(p,a,r,own);
        var thing=pocket(who);
        if(thing.isEmpty()||(r.robbed>>>who&1)!=0){p.displayClientMessage(Component.literal(LowryTexts.POCKETS_EMPTY),true);return true;}
        var l=p.serverLevel();
        int saw=LowryPeople.asleep(a.gesture())?LowryPeople.seenBy(l,r.base,p):who;
        if(LowryPeople.ashby(who))LowryRegard.change(r,p.getUUID(),who,LowryCamp.ROBBED);
        if(saw==-1){
            r.robbed|=1L<<who;LowryThings.lend(p,LowryBox.lent(thing,r.id),r.id,own);
            var t=own.getCompound("Robbed");var k=Integer.toString(who);t.putInt(k,t.getInt(k)+1);own.put("Robbed",t);
            p.displayClientMessage(Component.literal(LowryTexts.robbed(LowryTexts.NAMES[who],said(thing))),true);
        }else if(LowryPeople.ashby(saw)){LowryPeople.witnessed(p,r.base,own,saw);LowryTheft.caught(p,r,saw,own);}
        else if(LowryBox.catches(saw))LowryBox.caught(p,r,LowryPeople.camp(saw),saw);
        else LowryPeople.witnessed(p,r.base,own,saw,false);
        UntilEvening.save(l,r);
        return true;
    }
    /** A stoop on one of the six dead, still in the building (not carried out): their coat, once a stay; then nothing more on them. */
    static boolean strip(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a);
        if(!LowryPeople.ashby(who)||!LowryDeaths.gone(r,who)||(r.lies[who]&3)==LowryScenes.OUT)return false;
        if((r.stripped>>>who&1)!=0){p.displayClientMessage(Component.literal(LowryTexts.NOTHING_MORE),true);return true;}
        r.stripped|=1<<who;LowryThings.lend(p,LowryBox.lent(LowryThings.keep(LowryThings.Keep.COAT),r.id),r.id,own);
        own.putInt("Stripped",own.getInt("Stripped")+1);
        p.displayClientMessage(Component.literal(LowryTexts.stripped(LowryTexts.NAMES[who])),true);
        UntilEvening.save(p.serverLevel(),r);
        return true;
    }
    /** A reader holding a coat lent in this stay puts it on one of the six living who has none from a reader: theirs now, the hand empty;
     * they think {@link LowryCamp#GIVEN} the better of the reader (own {@code CoatGiven}). */
    static boolean dress(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a);var hand=p.getMainHandItem();
        if(!LowryPeople.ashby(who)||LowryDeaths.gone(r,who)||(r.coats>>>who&1)!=0)return false;
        if(!hand.is(LowryThings.Keep.COAT.item())||LowryThings.lentIn(hand)!=r.id)return false;
        hand.shrink(1);if(hand.isEmpty())p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        r.coats|=1<<who;LowryRegard.change(r,p.getUUID(),who,LowryCamp.GIVEN);
        own.putInt("CoatGiven",own.getInt("CoatGiven")+1);
        var line=LowryTexts.COAT_THANKS;a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
        UntilEvening.save(p.serverLevel(),r);
        return true;
    }
    /** Whether one of the six wears a coat a reader put on them. */
    static boolean coat(UntilEvening.Run r,int who){return LowryPeople.ashby(who)&&(r.coats>>>who&1)!=0;}

    static void save(UntilEvening.Run r,CompoundTag t){t.putLong("Robbed",r.robbed);t.putInt("Coats",r.coats);t.putInt("Stripped",r.stripped);}
    static void restore(UntilEvening.Run r,CompoundTag t){r.robbed=t.getLong("Robbed");r.coats=t.getInt("Coats")&63;r.stripped=t.getInt("Stripped")&63;}

    // ------------------------------------------------------------------------------------------------ for tests
    /** Whether one of the six wears a coat a reader put on them. */
    public static boolean coat(net.minecraft.core.BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&coat(r,who);}
    /** Whether a person has been robbed this stay. */
    public static boolean robbed(net.minecraft.core.BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&who>=0&&who<LowryPeople.CAST&&(r.robbed>>>who&1)!=0;}
    /** A cold quarter now, the power gone and no fire: each of the six as a quarter of the day steps them. */
    public static void coldQuarter(ServerLevel l,net.minecraft.core.BlockPos b){var r=UntilEvening.run(b);if(r==null)return;r.power=false;r.heat=-1;LowryHours.step(l,r,2,false);}
}
