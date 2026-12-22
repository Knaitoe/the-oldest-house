package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.server.level.ServerLevel;

/**
 * 0.4.813 (the owner: "lowry vignette needs some sort of trigger so players don't sleep through events. maybe have whatever the day's
 * event is trigger when a player tries to sleep? then if all events are ran for the 'day,' then they can sleep?"). The waking day's
 * events each come at their own hour. A reader who lies down across the chairs before the day's next one has come brings it on: the
 * day goes on to its hour at once and it happens, and they are up for it. Once nothing is left to come in the waking day, lying down
 * sleeps as it always did. The day is the copy's, so the event comes for everyone in it, as it would have at its hour.
 */
final class LowryDay {
    private LowryDay(){}
    /** The hour into the waking day of the next event still to come today (now, for one whose hour has just come and which has not
     *  happened yet); -1 when the day has none left. */
    static int next(UntilEvening.Run r){
        if(!r.bayDown||r.nightAt>=0||r.day>=UntilEvening.LAST)return -1;
        int now=r.dayT(),best=Integer.MAX_VALUE;
        // The loudspeaker's line.
        if(r.spoke<r.day&&r.day<UntilEvening.SPEAK_AT.length&&LowryTexts.speaker(r.day)!=null)best=at(best,now,UntilEvening.SPEAK_AT[r.day]);
        // The midday meal, the morning's carrying of the dead, the count.
        if(r.ate<r.day)best=at(best,now,LowryBox.EAT_AT);
        if(LowryCarry.due(r))best=at(best,now,LowryCarry.CARRY_AT);
        if(!r.counted&&r.day>=1&&!LowryDeaths.gone(r,LowryPeople.ODILE))best=at(best,now,LowryCount.AT);
        // The beatings the story keeps: Gil's and Sumner's.
        if(r.day==LowryBeat.GIL_DAY&&(r.scripted&LowryBeat.GIL)==0)best=at(best,now,LowryBeat.GIL_AT);
        if(r.day==LowryBeat.SUMNER_DAY&&(r.scripted&LowryBeat.SUMNER)==0)best=at(best,now,LowryBeat.SUMNER_AT);
        // The day's theft, once the camp has come to it.
        if(r.stole<r.day&&r.day>=3&&r.stage>=2)best=at(best,now,LowryTheft.THEFT_AT);
        // Day 17: Walt's leave and Ada's, Ada's death, and (0.4.826: they were left out, and slept through) her carrying and her cutting.
        if(r.day==LowryLetter.ON){
            if((r.leave&1)==0)best=at(best,now,LowryLetter.LEAVE_AT);
            if((r.leave&2)==0)best=at(best,now,LowryLetter.ADA_AT);
            if(!LowryDeaths.gone(r,LowryPeople.ADA))best=at(best,now,LowryDeaths.ADA_DIES_AT);
            else{
                boolean carried=LowryScenes.queued(r,LowryPeople.ADA);
                if(!carried&&!LowryScenes.moved(r,LowryPeople.ADA))best=at(best,now,LowryCarry.ADA_CARRY_AT);
                // While she is carried her bearers are busy, and one of them cuts her.
                if(r.gannettAda==null&&!LowryGannett.cut(r)&&(carried||LowryGannett.cutter(r)>=0))best=at(best,now,LowryGannett.ADA_CUT_AT);
            }
        }
        // The afternoon's meal, and the day's choice.
        if(LowryMeal.due(r))best=at(best,now,LowryMeal.CUT_AT);
        if(LowryPick.due(r)&&!r.readerAsk)best=at(best,now,LowryPick.PICK_AT);
        return best==Integer.MAX_VALUE?-1:best;
    }
    /** How long an event whose hour has come is waited for before lying down sleeps anyway: one that has come is happening, or about to;
     *  one that cannot (nobody there it needs) is not waited on past this. */
    static final int COMING=100;
    private static int at(int best,int now,int hour){return hour>now-COMING&&hour<UntilEvening.DAY_LENGTH?Math.min(best,Math.max(hour,now)):best;}

    /** A reader lying down: the day's next event, if one is still to come, brought on now. True when it was. */
    static boolean bringOn(ServerLevel l,UntilEvening.Run r){
        if(!r.bayDown||r.nightAt>=0||r.day>=UntilEvening.LAST)return false;
        int hour=next(r);
        // A due meal or choice cannot disappear from the schedule merely because its nominal hour was missed.
        boolean meal=LowryMeal.due(r),pick=LowryPick.due(r);
        // An active carry alone does not keep the reader awake. Only another event still owed does.
        if(r.readerAsk)return true;
        if(hour<0&&!meal&&!pick)return false;
        if(underWay(r))return true;
        if(meal&&(hour<0||hour>=LowryMeal.CUT_AT)){r.mealNow=true;UntilEvening.save(l,r);return true;}
        if(pick&&(hour<0||hour>=LowryPick.PICK_AT)){r.pickNow=true;UntilEvening.save(l,r);return true;}
        if(hour<0)return false;
        if(hour>r.dayT()){r.dayStart=r.now-hour;UntilEvening.save(l,r);UntilEvening.send(l,r);}
        return true;
    }
    /** Whether something is going on that holds the camp from bedding down. 0.4.826: Ada's afternoon among them, short of the eating. */
    static boolean underWay(UntilEvening.Run r){return LowryMeal.underWay(r)||LowryScenes.underWay(r)||LowryBeat.underWay(r)||r.gannettAda!=null&&r.gannettAda.beat<LowryGannett.EATING;}
}
