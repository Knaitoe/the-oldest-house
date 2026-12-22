package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.LowryRationPayload;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md): the morning's ration,
 * set by a reader. The owner: "make sure the player realizes it's their responsibility to keep their 'tribe' warm and fed." From day 4
 * the box is not shared out at the dawn. The readers are told it is to be done, and the first committed reader to put a hand on it that
 * morning is shown who there is to feed, how each of them is, and what the box holds, with even shares to start from, and sets them as
 * they will: more to the boy, less to themselves, nothing to Walt. Each of the six takes it as it was given (LowryRegard). If nobody has
 * set it by a sixth of the way into the day, or by the night if that comes first, Odile does, as she always has; without her, the
 * hungriest take what there is, and the readers get nothing.
 */
public final class LowryRation {
    private LowryRation(){}
    /** How far into the day the ration waits for a reader before Odile, or the hungriest, set it out. */
    public static final int BY=UntilEvening.DAY_LENGTH/6;
    /** A reader's row in the panel: this and their place on the roll. */
    static final int READER=100;

    public static boolean due(BlockPos b){var r=UntilEvening.run(b);return r!=null&&due(r);}
    /** Whether the morning's ration is still to be set: the box is open, it is day 4 to 17, and nobody has set today's. */
    /** For tests: the day's ration counted as set, and nothing set out. */
    public static void done(BlockPos b){var r=UntilEvening.run(b);if(r!=null)r.rationed=r.day;}
    static boolean due(UntilEvening.Run r){return r.box!=null&&r.day>=2&&r.day<UntilEvening.LAST&&r.rationed<r.day;}
    /** Things to a share: two on days 4 and 7, one after. */
    static int each(UntilEvening.Run r){return r.day<4?2:1;}

    /** A row of the panel: who, by id (0 to 5 for the six, {@link #READER} and a roll index for a reader), their name and how they are. */
    record Row(int id,String name,String word,@Nullable UUID reader){}
    /** A reader there to be fed: committed, in the copy, up and about, and not eating at Rudd's table. 0.4.826: nor out in the snow, where
     * nothing is left beside them (LowrySnow). */
    static boolean fed(UntilEvening.Run r,ServerPlayer p){return r.committed.contains(p.getUUID())&&!r.table.contains(p.getUUID())&&p.isAlive()&&!p.isSpectator()&&!LowrySnow.in(r,p.getUUID());}
    /** The panel's rows as the copy stands: the six living, in cast order, then each reader there to be fed, in roll order. */
    static List<Row> rows(ServerLevel l,UntilEvening.Run r){
        var out=new ArrayList<Row>();
        for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))out.add(new Row(w,LowryTexts.NAMES[w],LowryCamp.word(r.need[w],r.warmth[w]),null));
        var d=LabyrinthData.get(l.getServer());var in=UntilEvening.readers(l,r.base);int i=0;
        for(var id:r.roll){
            int at=i++;
            for(var p:in)if(p.getUUID().equals(id)&&fed(r,p)){
                var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);
                out.add(new Row(READER+at,p.getGameProfile().getName(),own.contains(LowryHunger.GAUGE)?LowryCamp.word(own.getInt(LowryHunger.GAUGE),LowryCamp.MAX):"-",id));
            }
        }
        return out;
    }
    /** The readers among the six's rows, in roll order. */
    private static List<ServerPlayer> woken(UntilEvening.Run r,List<ServerPlayer> in){
        var out=new ArrayList<ServerPlayer>();for(var id:r.roll)for(var p:in)if(p.getUUID().equals(id)&&fed(r,p))out.add(p);return out;
    }

    /** A hand on the camp's box while the ration is due: a reader there to be fed is shown the panel, and nothing else opens. True when
     * it was shown. */
    static boolean open(ServerPlayer p,UntilEvening.Run r){
        if(!due(r)||!fed(r,p))return false;
        var rows=rows(p.serverLevel(),r);int box=LowryBox.count(r.box);
        var shares=LowryCamp.even(box,rows.size(),each(r));
        var names=new ArrayList<String>();var words=new ArrayList<String>();var ids=new int[rows.size()];
        for(int i=0;i<rows.size();i++){names.add(rows.get(i).name());words.add(rows.get(i).word());ids[i]=rows.get(i).id();}
        HousePackets.send(p,new LowryRationPayload(r.day,names,words,ids,shares,box));
        return true;
    }

    /**
     * A reader sets the ration from the panel. Refused whole, and told why, unless it is still due and for today, the reader is there to be
     * fed, every id is a row of the panel as it stands now (no one twice), no share is below nothing, and the shares add to no more than the
     * box holds. Then each of the six's share goes into their lap (Odile's into Walt's while she lives, as she would have it), each reader's
     * into their hands, each of the six takes it as it was given against everyone's shares, and the morning is set.
     */
    public static void set(ServerPlayer p,int day,int[] ids,int[] shares){
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);var r=b==null?null:UntilEvening.run(b);if(r==null)return;
        var l=p.serverLevel();
        if(!due(r)||day!=r.day){LowryQuarters.tell(p,LowryTexts.RATION_SET);return;}
        var rows=rows(l,r);
        if(!fed(r,p)||!fits(rows,ids,shares,LowryBox.count(r.box))){LowryQuarters.tell(p,LowryTexts.RATION_WRONG);return;}
        var given=new int[rows.size()];int held=LowryBox.count(r.box);
        for(int i=0;i<ids.length;i++)for(int j=0;j<rows.size();j++)if(rows.get(j).id()==ids[i])given[j]=shares[i];
        var d=LabyrinthData.get(p.server);var in=UntilEvening.readers(l,r.base);
        for(int j=0;j<rows.size();j++){
            var row=rows.get(j);if(given[j]<=0)continue;
            if(row.reader()==null){
                int lap=row.id()==LowryPeople.ODILE?LowryPeople.WALT:row.id();
                for(int k=0;k<given[j];k++){var s=LowryBox.take(r.box);if(s.isEmpty())break;r.share.get(lap).add(s);}
                continue;
            }
            for(var q:in)if(q.getUUID().equals(row.reader())){
                var own=LiteraryVignettes.personal(d,q.getUUID(),UntilEvening.PLACE);boolean any=false;
                for(int k=0;k<given[j];k++){var s=LowryBox.take(r.box);if(s.isEmpty())break;LowryThings.lend(q,s,r.id,own);any=true;}
                if(any)LowryQuarters.tell(q,LowryTexts.SHARE_LEFT);
                LiteraryVignettes.save(d,q.getUUID(),UntilEvening.PLACE,own);
            }
        }
        // Each of the six, as they were given against everyone's shares, thinks better or worse of who set them.
        var judged=LowryCamp.judge(given);
        // Nothing at all set out, from a box with something in it, leaves every one of them short.
        boolean none=held>0&&java.util.Arrays.stream(given).allMatch(n->n<=0);
        for(int j=0;j<rows.size();j++)if(rows.get(j).reader()==null)LowryRegard.change(r,p.getUUID(),rows.get(j).id(),none?LowryCamp.SHORT:judged[j]);
        r.rationed=r.day;LowryBox.shares(l,r);UntilEvening.save(l,r);
    }
    /** Whether a set names only rows of the panel, each once, with no share below nothing and no more than the box holds in all. */
    private static boolean fits(List<Row> rows,int[] ids,int[] shares,int box){
        if(ids==null||shares==null||ids.length!=shares.length||ids.length>rows.size())return false;
        var seen=new HashSet<Integer>();long sum=0;
        for(int i=0;i<ids.length;i++){
            int id=ids[i];if(shares[i]<0||!seen.add(id)||rows.stream().noneMatch(row->row.id()==id))return false;
            sum+=shares[i];
        }
        return sum<=box;
    }

    /** At the dawn, to each reader there to be fed while the ration is due: it is to be shared out, and who will do it if nobody does. */
    static void tell(UntilEvening.Run r,ServerPlayer p){
        if(due(r)&&fed(r,p))LowryQuarters.tell(p,LowryDeaths.gone(r,LowryPeople.ODILE)?LowryTexts.RATION_DUE_LEFT:LowryTexts.RATION_DUE);
    }
    /** In the waking day, before the midday meal: the ration still due a sixth of the way in is set out without the readers. */
    static void keep(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){if(due(r)&&r.dayT()>=BY)fallback(l,r,in);}
    /** As the night comes: a ration still due is set out before they sleep, so a day slept away early is not a day without. */
    static void dusk(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){if(due(r))fallback(l,r,in);}
    /** Odile, living, shares it out as she always has, with the readers there among the six; without her, the hungriest of the six take
     * what there is, one thing each in turn, and the readers get nothing. */
    private static void fallback(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(!LowryDeaths.gone(r,LowryPeople.ODILE)){
            var woken=woken(r,in);var got=LowryBox.ration(l,r,woken);var d=LabyrinthData.get(l.getServer());
            for(var p:woken){
                var mine=got.get(p.getUUID());if(mine==null||mine.isEmpty())continue;
                var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);for(ItemStack s:mine)LowryThings.lend(p,s,r.id,own);
                LowryQuarters.tell(p,LowryTexts.SHARE);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            }
        }else{LowryBox.hungriest(r,each(r));LowryBox.shares(l,r);}
        r.rationed=r.day;UntilEvening.save(l,r);
    }

    /** For tests: the ration set out now without the readers, if it is due. */
    public static void setOut(ServerLevel l,BlockPos b){var r=UntilEvening.run(b);if(r!=null&&due(r))fallback(l,r,UntilEvening.readers(l,b));}
    /** For tests: a reader's id in the panel by their place on the roll, or -1 off it. */
    public static int id(BlockPos b,UUID who){var r=UntilEvening.run(b);int i=r==null?-1:List.copyOf(r.roll).indexOf(who);return i<0?-1:READER+i;}
    /** For tests: the ids of the panel's rows as the copy stands. */
    public static int[] ids(ServerLevel l,BlockPos b){var r=UntilEvening.run(b);return r==null?new int[0]:rows(l,r).stream().mapToInt(Row::id).toArray();}
}
