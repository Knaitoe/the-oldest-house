package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.client.ScreenLayouts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.826: the screens drawn by hand, at every size of window the game has: nothing a reader has to see or press ends outside it. */
@GameTestHolder(TheOldestHouse.MOD_ID) @PrefixGameTestTemplate(false)
public final class ScreenLayoutTests {
    private ScreenLayoutTests(){}
    /** The smallest the game goes; the window it opens in; common screens at interface sizes 4 to 1; and one very wide, one very tall. */
    private static final int[][] WINDOWS={{320,240},{427,240},{480,270},{640,360},{854,480},{960,540},{1280,720},{1920,1080},{800,240},{320,900}};
    private static String window(int[] w){return "in a window of "+w[0]+" by "+w[1]+" ";}
    private static void all(GameTestHelper h,List<String> wrong){h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));h.succeed();}

    /** The names over the pool table, whose turn it is, and the bar that shows how hard the shot will be. */
    @GameTest(template="empty") public static void thePoolTableAndItsPowerBarFitTheWindow(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(int[] w:WINDOWS){
            var t=ScreenLayouts.pool(w[0],w[1]);
            if(t.names()<0)wrong.add(window(w)+"the names begin at "+t.names());
            if(t.names()+ScreenLayouts.LINE>t.y0()-t.rail())wrong.add(window(w)+"the names are over the rail");
            if(t.turn()+ScreenLayouts.LINE>w[1])wrong.add(window(w)+"whose turn it is ends at "+(t.turn()+ScreenLayouts.LINE));
            if(t.end()>w[1])wrong.add(window(w)+"the power bar ends at "+t.end());
            if(t.x0()-t.rail()<0||t.scale()<.9)wrong.add(window(w)+"the table is "+t.scale()+" to the inch from "+t.x0());
        }
        all(h,wrong);
    }
    /** The morning's share: a row for each of the six and each reader, however many there are, and the two buttons that end it. */
    @GameTest(template="empty") public static void everyRowAndButtonOfTheMorningsShareCanBeReached(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(int[] w:WINDOWS)for(int rows=1;rows<=26;rows++){
            var s=ScreenLayouts.ration(w[1],rows);var of=window(w)+"with "+rows+" to feed ";
            if(s.top()<0)wrong.add(of+"the sheet begins at "+s.top());
            if(s.end()>w[1])wrong.add(of+"\"Set it out\" ends at "+s.end());
            if(s.row()<ScreenLayouts.LINE+1||s.shown()<Math.min(rows,6)||s.shown()>rows)wrong.add(of+s.shown()+" rows show, "+s.row()+" apart");
            if(s.rowAt(s.shown())>s.count())wrong.add(of+"the last row runs under what is in the box");
        }
        h.assertTrue(wrong.isEmpty(),wrong.size()+" sheets do not fit: "+String.join("; ",wrong));h.succeed();
    }
    /** The payphone, under it what is in the reader's purse, and beside it what is said on the line. */
    @GameTest(template="empty") public static void thePayphoneAndThePurseUnderItFitTheWindow(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(int[] w:WINDOWS){
            var p=ScreenLayouts.payphone(w[0],w[1]);
            if(p.y()<0||p.x()<0)wrong.add(window(w)+"the phone begins at "+p.x()+" "+p.y());
            if(p.purse()+ScreenLayouts.LINE>w[1])wrong.add(window(w)+"the purse ends at "+(p.purse()+ScreenLayouts.LINE));
            if(p.words()<p.x()+164||p.wide()<80||p.words()+p.wide()>w[0])wrong.add(window(w)+"what is said on the line goes from "+p.words()+" to "+(p.words()+p.wide()));
        }
        all(h,wrong);
    }
    /** The conversation panel: with as many to choose from as the shelf of tapes has, whoever is speaking is still named over them. */
    @GameTest(template="empty") public static void whoIsSpeakingShowsHoweverManyRepliesThereAre(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(int[] w:WINDOWS)for(int replies=1;replies<=9;replies++)for(int lines:new int[]{1,5,30}){
            int tall=replies*15,rows=ScreenLayouts.said(w[1],lines,tall),top=w[1]-12-ScreenLayouts.panel(rows,tall);
            if(top<0)wrong.add(window(w)+"with "+replies+" replies the panel begins at "+top);
            if(rows<3)wrong.add(window(w)+"with "+replies+" replies only "+rows+" lines of what was said show");
        }
        all(h,wrong);
    }
    /** The three arcade cabinets: the marquee over the picture and the line under it. */
    @GameTest(template="empty") public static void theCabinetsAndTheLineUnderThemFitTheWindow(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(int[] w:WINDOWS){
            var c=ScreenLayouts.cabinet(w[0],w[1]);
            if(c.title()<0)wrong.add(window(w)+"the marquee begins at "+c.title());
            if(c.hint()+ScreenLayouts.LINE>w[1])wrong.add(window(w)+"the line under the picture ends at "+(c.hint()+ScreenLayouts.LINE));
            if(c.x0()<0||c.tall()<150)wrong.add(window(w)+"the picture is "+c.wide()+" by "+c.tall()+" from "+c.x0());
        }
        all(h,wrong);
    }
}
