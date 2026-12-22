package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): leave, asked and
 * answered.
 * <ul>
 * <li>From stage 3, in the waking day, the camp asks each of the six who is failing, once: Benny asks, or Ro, or Mrs. Tran, whoever of
 * them is able, aloud; the one asked answers aloud by their temperament. Odile gives it; Mrs. Tran gives it while the boy lives, and
 * refuses once he is gone; Ro refuses; Walt says not yet (his leave is day 17's, LowryLetter). Benny and the boy are never asked.</li>
 * <li>A reader's hand on one of them failing, at stage 3 or above, with their leave never said and nothing in the hand they would take
 * (LowryBox.give, LowryPockets.dress come first), offers the asking. They answer a reader
 * they think at least {@link #ASK_AT} of as they would the camp; anyone else is told no, and their leave stays unsaid.</li>
 * </ul>
 * Leave given or refused is kept on the run ({@code Run.leaves}, LowryCarry) and decides where a body goes and whether it is eaten.
 */
public final class LowryLeave {
    private LowryLeave(){}
    /** The least a person must think of a reader to answer them. */
    public static final int ASK_AT=0;
    /** The stage from which leave is asked. */
    public static final int FROM_STAGE=3;
    static final String KEY="lowry_leave";
    private static final int[] ASKERS={LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN};

    /** Whether one of the six may be asked: living, failing or worse, and neither Benny nor the boy. */
    static boolean askable(UntilEvening.Run r,int who){
        if(who<0||who>=LowryBox.SIX||who==LowryPeople.BENNY||who==LowryPeople.DANIEL||LowryDeaths.gone(r,who))return false;
        return r.dying.containsKey(who)||LowryCamp.state(r.need[who],r.warmth[who])<=LowryCamp.FAILING;
    }
    /** Who of the camp asks: the first of Benny, Ro and Mrs. Tran who is able and in no beating, not the one asked; or -1. */
    static int asker(UntilEvening.Run r,int who){
        for(int w:ASKERS)if(w!=who&&LowryCarry.able(r,w)&&!LowryBeat.busy(r,w))return w;
        return -1;
    }
    /** What one of the six answers, asked by the camp ({@code reader} null) or by a reader: given, refused, or nothing (never said). */
    static int answer(UntilEvening.Run r,int who,@Nullable UUID reader){
        if(who==LowryPeople.WALT||who==LowryPeople.BENNY||who==LowryPeople.DANIEL)return LowryCarry.NONE;
        if(reader!=null&&LowryRegard.of(r,reader,who)<ASK_AT)return LowryCarry.NONE;
        return switch(who){
            case LowryPeople.ODILE->LowryCarry.GIVEN;
            case LowryPeople.TRAN->LowryDeaths.gone(r,LowryPeople.DANIEL)?LowryCarry.REFUSED:LowryCarry.GIVEN;
            case LowryPeople.RO->LowryCarry.REFUSED;
            default->LowryCarry.NONE;
        };
    }
    /** What they say as they answer. */
    static String line(UntilEvening.Run r,int who,int answer){
        if(who==LowryPeople.WALT)return LowryTexts.LEAVE_WALT_NOT_YET;
        if(answer==LowryCarry.NONE)return LowryTexts.LEAVE_NOT_YOU;
        return switch(who){
            case LowryPeople.ODILE->LowryTexts.left(r,LowryTexts.LEAVE_ODILE);
            case LowryPeople.TRAN->answer==LowryCarry.GIVEN?LowryTexts.LEAVE_TRAN:LowryTexts.LEAVE_TRAN_NO;
            default->LowryTexts.LEAVE_RO;
        };
    }

    /** Each tick of the waking day, from stage {@link #FROM_STAGE}: the first of the six failing and not yet asked is asked, aloud. One a
     * tick; with nobody able to ask, nobody is. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.bayDown||r.nightAt>=0||r.stage<FROM_STAGE||r.dayT()>=UntilEvening.DAY_LENGTH)return;
        for(int w=0;w<LowryBox.SIX;w++){
            if((r.asked>>>w&1)!=0||!askable(r,w)||LowryCarry.leave(r,w)!=LowryCarry.NONE||LowryBeat.busy(r,w))continue;
            int by=asker(r,w);if(by<0)return;
            r.asked|=1<<w;int said=answer(r,w,null);if(said!=LowryCarry.NONE)r.leaves[w]=said;
            say(l,r,by,LowryTexts.LEAVE_ASK);say(l,r,w,line(r,w,said));
            UntilEvening.save(l,r);return;
        }
    }

    /** A reader's hand on one of the six failing, from stage {@link #FROM_STAGE}, their leave never said: the panel offers the asking.
     * True when it was offered. */
    static boolean ask(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a);
        if(r.stage<FROM_STAGE||!askable(r,who)||LowryCarry.leave(r,who)!=LowryCarry.NONE)return false;
        if(!r.committed.contains(p.getUUID()))return false;
        var name=LowryTexts.NAMES[who];
        Talk.begin(p,KEY,name);Talk.line(p,"",LowryTexts.leavePrompt(name));
        Talk.ask(p,Talk.act(LowryTexts.LEAVE_ASK_READER,q->asked(q,r,who)),Talk.act(LowryTexts.LEAVE_SAY_NOTHING,Talk::end));
        return true;
    }
    private static void asked(ServerPlayer p,UntilEvening.Run r,int who){
        if(UntilEvening.run(r.base)!=r||!askable(r,who)||LowryCarry.leave(r,who)!=LowryCarry.NONE){Talk.end(p);return;}
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        own.putInt("AskedLeave",own.getInt("AskedLeave")+1);
        // 0.4.799: and whom, for the account.
        own.putInt("AskedOf",own.getInt("AskedOf")|1<<who);
        int said=answer(r,who,p.getUUID());
        if(said!=LowryCarry.NONE){
            r.leaves[who]=said;r.asked|=1<<who;
            String k=said==LowryCarry.GIVEN?"LeaveGiven":"LeaveRefused";own.putInt(k,own.getInt(k)|1<<who);
        }
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);UntilEvening.save(p.serverLevel(),r);
        var name=LowryTexts.NAMES[who];var line=line(r,who,said);Talk.line(p,name,line);Talk.end(p);
        var a=LowryPeople.find(p.serverLevel(),r.base,who);if(a!=null){a.sayTo(p,name,line);a.speaks(line);}
    }

    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }

    static void save(UntilEvening.Run r,CompoundTag t){t.putInt("Asked",r.asked);}
    /** A stay saved before 0.4.794 has asked nobody. */
    static void restore(UntilEvening.Run r,CompoundTag t){r.asked=t.getInt("Asked")&63;}

    // ------------------------------------------------------------------------------------------------ for tests
    /** Whether the camp, or a reader answered, has asked one of the six. */
    public static boolean asked(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&who>=0&&who<LowryBox.SIX&&(r.asked>>>who&1)!=0;}
}
