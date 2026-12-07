package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): Walt's letter, and the leave.
 *
 * On day 17 a hand on Walt, by the first reader he asks, is his request: will they see his letter to his daughter gets to her? "I will"
 * gives them the letter, not lent, theirs to keep; it is finished if anyone ever gave Walt something to eat. "I can't" leaves it, and he
 * asks only that reader again. That day he gives his leave aloud from his seat, and later Ada gives hers; each reader awake and in
 * earshot keeps having heard it (own "HeardLeave", "HeardAda"). Once the boy is gone, Walt's leave does not ask them to feed him.
 */
public final class LowryLetter {
    private LowryLetter(){}
    /** The day index of the letter and the leave; the day times of Walt's leave and Ada's; how far they are heard. */
    public static final int ON=6,LEAVE_AT=1800,ADA_AT=2400;
    static final double EARSHOT=24;
    /** The panel's key; the letter's custom data: the run it was written in, and whether it was finished. */
    static final String KEY="lowry_letter",RUN="LowryLetterRun",FINISHED="Finished";

    /** For tests and part 8: the reader Walt gave his letter to, or null. */
    public static @Nullable UUID holder(BlockPos b){var r=UntilEvening.run(b);return r==null?null:r.letter;}
    /** Whether a letter was finished: whether anyone ever gave Walt something to eat before he wrote it out. */
    public static boolean finished(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return s.is(LowryRegistry.LETTER.get())&&d!=null&&d.copyTag().getBoolean(FINISHED);}
    /** The letter as Walt hands it over. */
    static ItemStack letter(UntilEvening.Run r){
        var s=new ItemStack(LowryRegistry.LETTER.get());boolean done=r.given[LowryPeople.WALT]>0;
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.putLong(RUN,r.id);t.putBoolean(FINISHED,done);});
        // 0.4.798: what he has written so far, read in hand (LowryReading.letter).
        var book=LowryReading.letterBook(LowryReading.letter(r.day,done,LowryDeaths.gone(r,LowryPeople.DANIEL)));
        s.set(DataComponents.WRITTEN_BOOK_CONTENT,book.get(DataComponents.WRITTEN_BOOK_CONTENT));
        return s;
    }

    /** 0.4.798: whether Walt still has his letter in his lap: not given or taken, to day 17. */
    static boolean inLap(UntilEvening.Run r){return r.letter==null&&r.day<=ON;}
    /** 0.4.798: a stoop on Walt with his letter in his lap. Dozing and seen by nobody, it is the reader's, written to today and not lent (own
     * Letter 2), and he has no letter to ask about on day 17; awake or seen, the reader is caught as at anyone's pockets (LowryPockets.rob).
     * Taking it is robbing him, as the six see it. The caller saves {@code own}. */
    static boolean fromLap(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        var l=p.serverLevel();int saw=LowryPeople.asleep(a.gesture())?LowryPeople.seenBy(l,r.base,p):LowryPeople.WALT;
        LowryRegard.change(r,p.getUUID(),LowryPeople.WALT,LowryCamp.ROBBED);
        if(saw==-1){
            r.letter=p.getUUID();own.putInt("Letter",2);
            var s=letter(r);if(!p.getInventory().add(s))p.drop(s,false);
            p.displayClientMessage(net.minecraft.network.chat.Component.literal(LowryTexts.robbed(LowryTexts.NAMES[LowryPeople.WALT],"his letter")),true);
        }else if(LowryPeople.ashby(saw)){LowryPeople.witnessed(p,r.base,own,saw);LowryTheft.caught(p,r,saw,own);}
        else if(LowryBox.catches(saw))LowryBox.caught(p,r,LowryPeople.camp(saw),saw);
        else LowryPeople.witnessed(p,r.base,own,saw,false);
        UntilEvening.save(l,r);return true;
    }

    /** A hand on Walt on day 17: his request and the panel, to the first reader he asks, until one of them says they will. True when
     * he asked. */
    static boolean ask(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        if(LowryPeople.who(a)!=LowryPeople.WALT||r.day!=ON||r.letter!=null||!r.committed.contains(p.getUUID()))return false;
        // 0.4.799: he waits on the one he asked only while they are here and have not answered; one who said they can't is not asked again.
        if(r.letterNo.contains(p.getUUID()))return false;
        if(r.letterTo!=null&&!r.letterTo.equals(p.getUUID())){
            var q=p.server.getPlayerList().getPlayer(r.letterTo);
            if(q!=null&&LiteraryVignettes.inside(q,UntilEvening.PLACE)&&Talk.waiting(q,KEY))return false;
        }
        r.letterTo=p.getUUID();UntilEvening.save(p.serverLevel(),r);
        var name=LowryTexts.NAMES[LowryPeople.WALT];
        a.sayTo(p,name,LowryTexts.LETTER_ASK);a.speaks(LowryTexts.LETTER_ASK);
        Talk.begin(p,KEY,name);Talk.line(p,name,LowryTexts.LETTER_ASK);
        Talk.ask(p,Talk.act(LowryTexts.I_WILL,q->answered(q,r,true)),Talk.act(LowryTexts.I_CANT,q->answered(q,r,false)));
        return true;
    }
    private static void answered(ServerPlayer p,UntilEvening.Run r,boolean will){
        if(UntilEvening.run(r.base)!=r||r.letter!=null){Talk.end(p);return;}
        String line;
        if(will){
            r.letter=p.getUUID();
            var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);own.putInt("Letter",1);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            var s=letter(r);if(!p.getInventory().add(s))p.drop(s,false);
            line=LowryTexts.LETTER_THANKS;
        }else{line=LowryTexts.LETTER_ALL_RIGHT;r.letterNo.add(p.getUUID());if(p.getUUID().equals(r.letterTo))r.letterTo=null;}
        UntilEvening.save(p.serverLevel(),r);
        var name=LowryTexts.NAMES[LowryPeople.WALT];Talk.line(p,name,line);Talk.end(p);
        var a=LowryPeople.find(p.serverLevel(),r.base,LowryPeople.WALT);if(a!=null){a.sayTo(p,name,line);a.speaks(line);}
    }

    /** Each tick of day 17: Walt's leave from {@link #LEAVE_AT}, Ada's from {@link #ADA_AT}, each said once (Run.leave). */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.day!=ON||!r.bayDown||r.nightAt>=0)return;int t=r.dayT();
        if(t>=LEAVE_AT&&(r.leave&1)==0){r.leave|=1;r.leaves[LowryPeople.WALT]=LowryCarry.GIVEN;aloud(l,r,in,LowryPeople.WALT,LowryDeaths.gone(r,LowryPeople.DANIEL)?LowryTexts.LEAVE_ALONE:LowryTexts.LEAVE,"HeardLeave");}
        if(t>=ADA_AT&&(r.leave&2)==0){r.leave|=2;aloud(l,r,in,LowryPeople.ADA,LowryTexts.ADA_USE,"HeardAda");}
        // 0.4.791: Ada dies in the afternoon, and Gannett's carry her to their corner later (LowryCarry).
        if(t>=LowryDeaths.ADA_DIES_AT)LowryDeaths.ada(r);
        if(t>=LowryCarry.ADA_CARRY_AT)LowryCarry.ada(r);
    }
    /** A line said aloud for the room; each reader awake and in earshot keeps having heard it. */
    private static void aloud(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in,int who,String line,String key){
        var a=LowryPeople.find(l,r.base,who);
        if(a!=null&&!LowryDeaths.gone(r,who)){
            if(LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
            var d=LabyrinthData.get(l.getServer());
            for(var p:in){
                if(!p.isAlive()||p.isSpectator()||p.isSleeping()||p.distanceTo(a)>EARSHOT)continue;
                var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);own.putInt(key,1);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            }
        }
        UntilEvening.save(l,r);
    }
}
