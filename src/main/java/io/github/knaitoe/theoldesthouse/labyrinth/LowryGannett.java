package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md), Task 6: the other camps
 * eat.
 * <ul>
 * <li>Day 17, from {@link #ADA_CUT_AT}, Ada dead in Gannett's corner: the second of Gannett's men goes to her and kneels at her side with
 * a knife, and cuts her (blood in the corner); he cooks at their bin and goes back to his seat, and Gannett's crowd eat in their seats, all
 * but the first of them, who will not ("I can't. I sat with her."). Seen by a reader, it is played out; unseen, its outcome at once. The
 * night finishes it, or does it at once if the day did not.</li>
 * <li>The night of day 17, with a watcher: Cope and Dena come out of the staff door for Gannett's crowd and wake them. The last of them
 * will not go, and is killed on the floor at the end of his row, Dena holding him by the shoulders and Cope striking with a slat; then
 * Dena walks the first through the staff door, and Cope the second. With no watcher nothing is shown: day 19's dawn has them gone
 * (LowryDeaths), the last killed.</li>
 * </ul>
 * On day 19 the one killed lies cut on the break room's table with Dena at it, and the grill has meat on it (LowryLast, LowryPeople).
 */
public final class LowryGannett {
    private LowryGannett(){}
    /** How far into day 17 Gannett's crowd cut Ada; how long the cutting and the cooking take; how long a leg of a walk may run before the
     * one walking is set at its end. */
    public static final int ADA_CUT_AT=4800,CUT_FOR=100,COOK_FOR=100,LEG_LONGEST=400;
    /** Ada's afternoon, by its beats. */
    static final int WALK=0,CUTTING=1,TO_FIRE=2,COOKING=3,HOME=4,EATING=5,DONE=6;
    /** Gannett's bin (LowryFire.BINS), and where the one cooking stands at it, facing it. */
    public static final BlockPos BIN=LowryFire.BINS.get(3);
    static final Vec3 COOK_AT=new Vec3(-11.5,0,-161.5);
    /** Where the one cutting kneels, at Ada's side, facing her; and his way there from the front of his chair. */
    static final Vec3 KNEEL_AT=new Vec3(-13.5,0,-158.4);
    private static final Vec3[] TO_ADA={new Vec3(-11.5,0,-161.5),new Vec3(-12.5,0,-158.4),KNEEL_AT};

    /** The night: how long into it Cope gets up, and Dena after him; how long Dena's word hangs before the answer, and the answer before
     * they pull him down; the blows. */
    public static final int UP_AT=60,DENA_AFTER=20,WAKE_FOR=40,REFUSE_FOR=50,BLOW_EVERY=15,BLOWS=10;
    /** The night's beats. */
    static final int COMING=0,WAKE=1,REFUSES=2,HELD=3,TAKE_A=4,TAKE_C=5,OVER=6;
    /** Out of the break room, through the staff door, down the west aisle, along behind Gannett's rows to the east end of their gap. */
    private static final Vec3[] IN={new Vec3(-17.5,0,-166.5),new Vec3(-14.5,0,-166.5),new Vec3(-14.5,0,-158.5),new Vec3(-1.5,0,-158.5)};
    /** Out of the gap between Gannett's rows past the end of it, back along behind them and up the west aisle to the staff door, and
     * through it. */
    private static final Vec3[] OUT={new Vec3(-3.2,0,-161.5),new Vec3(-3,0,-158.5),new Vec3(-14.5,0,-158.5),new Vec3(-14.5,0,-166.5),new Vec3(-17.5,0,-166.5)};
    /** Where Cope and Dena stand to wake them, at the end of the gap; where the last of them stands up to answer; where he is held down,
     * lying along the aisle, his head to the south; Dena kneeling at his head; Cope at his side with the slat. */
    static final Vec3 COPE_AT=new Vec3(-.9,0,-161.5),DENA_AT=new Vec3(-1.6,0,-160.2),STANDS_AT=new Vec3(-2.9,0,-161.5),
        KILL_AT=new Vec3(-1.8,0,-161.5),HOLDS_AT=new Vec3(-1.8,0,-160.3);
    /** The last of Gannett's crowd, dead: on the floor where it was done, that night; on the break room's table, cut, on day 19 (from the
     * copy's base; the table's top is 15/16 of a block up). */
    public static final LowryPeople.Spot KILLED_BODY=new LowryPeople.Spot(KILL_AT,Direction.NORTH.toYRot(),LowryPeople.FLOOR),
        TABLE_BODY=new LowryPeople.Spot(new Vec3(-21,.94,-165.5),Direction.EAST.toYRot(),LowryPeople.CUT);

    /** Ada's afternoon under way. */
    static final class Ada {
        final int cutter;int beat=WALK,leg;long at,legAt;boolean cut,ate;
        Ada(int cutter){this.cutter=cutter;}
    }
    /** The night under way: its beat, since when, and each walker's leg and since when, by who. */
    static final class Night {
        int beat=COMING,blows;long at,blowAt;final int[] leg=new int[LowryPeople.CAST];final long[] legAt=new long[LowryPeople.CAST];
    }

    private static boolean living(UntilEvening.Run r,int w){return !LowryDeaths.gone(r,w)&&!r.dying.containsKey(w);}
    static boolean cut(UntilEvening.Run r){return (r.cut>>>LowryPeople.ADA&1L)!=0;}
    /** Who cuts Ada: the second of Gannett's men, else the last, else the first, one not beaten down (0.4.826); -1 for nobody. */
    static int cutter(UntilEvening.Run r){
        for(int w:new int[]{LowryPeople.GANNETT_C,LowryPeople.GANNETT_D,LowryPeople.GANNETT_A})if(living(r,w)&&!LowryBeat.down(r,w)&&!LowryScenes.busy(r,w))return w;
        return -1;
    }
    /** Whether Ada is owed her cutting: day 17, dead and lying in her corner, not yet cut. */
    static boolean owed(UntilEvening.Run r){
        int w=LowryPeople.ADA;
        return r.day==LowryLetter.ON&&LowryDeaths.gone(r,w)&&LowryScenes.moved(r,w)&&!LowryScenes.queued(r,w)&&!cut(r);
    }
    /** Whether one of the cast is in either of these, and left alone by LowryPeople.ensure. */
    static boolean busy(UntilEvening.Run r,int who){
        var a=r.gannettAda;if(a!=null&&a.beat<EATING&&a.cutter==who)return true;
        var n=r.corliss;if(n==null||n.beat>=OVER)return false;
        return who==LowryPeople.COPE||who==LowryPeople.DENA
            ||who==LowryPeople.GANNETT_D&&living(r,who)
            ||(who==LowryPeople.GANNETT_A||who==LowryPeople.GANNETT_C)&&n.beat>=WAKE&&living(r,who);
    }

    // ------------------------------------------------------------------------------------------------ day 17: Ada
    /** Each tick of the waking day: on day 17, from {@link #ADA_CUT_AT}, Ada's cutting begins, played out if seen and otherwise done at
     * once; one under way goes on. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.bayDown||r.nightAt>=0)return;
        var m=r.gannettAda;
        if(m==null){
            if(!owed(r)||r.dayT()<ADA_CUT_AT)return;
            int by=cutter(r);if(by<0)return;
            m=new Ada(by);m.at=r.now;m.legAt=r.now;r.gannettAda=m;
            if(!seen(l,r,m)){cutHer(l,r,m);eat(l,r,m,false);m.beat=EATING;}
            UntilEvening.save(l,r);
        }
        if(m.beat>=DONE)return;
        if(m.beat<EATING&&!living(r,m.cutter)){finish(l,r);return;}
        play(l,r,m);
    }
    /** As the night of day 17 comes: Ada's afternoon finished at once, or done at once if the day was owed it and did not do it. */
    static void night(ServerLevel l,UntilEvening.Run r){
        if(r.day!=LowryLetter.ON)return;
        if(r.gannettAda==null&&owed(r)){int by=cutter(r);if(by>=0)r.gannettAda=new Ada(by);}
        finish(l,r);
    }
    private static void finish(ServerLevel l,UntilEvening.Run r){
        var m=r.gannettAda;if(m==null)return;
        if(LowryDeaths.gone(r,LowryPeople.ADA)){cutHer(l,r,m);eat(l,r,m,false);}
        clear(l,r);m.beat=DONE;UntilEvening.save(l,r);
    }
    /** At the dawn: the day's afternoon is over. */
    static void dawn(UntilEvening.Run r){r.gannettAda=null;r.corliss=null;}

    private static void play(ServerLevel l,UntilEvening.Run r,Ada m){
        var a=LowryPeople.find(l,r.base,m.cutter);boolean late=r.now-m.legAt>=LEG_LONGEST;
        switch(m.beat){
            case WALK->{
                if(a==null||walk(a,world(r,TO_ADA[m.leg]),late)){m.leg++;m.legAt=r.now;}
                if(m.leg>=TO_ADA.length){if(a!=null)set(a,world(r,KNEEL_AT),Direction.NORTH.toYRot(),LowryPeople.KNEEL);m.beat=CUTTING;m.at=r.now;}
            }
            case CUTTING->{
                if(a!=null)LowryPeople.hold(a,LowryPeople.KNEEL);
                long t=r.now-m.at;
                if(t%25==5&&a!=null)l.playSound(null,a.getX(),a.getY(),a.getZ(),SoundEvents.HONEY_BLOCK_SLIDE,SoundSource.PLAYERS,.8F,.55F+l.random.nextFloat()*.1F);
                if(t>=CUT_FOR){cutHer(l,r,m);if(a!=null)LowryPeople.hold(a,LowryPeople.STAND);m.beat=TO_FIRE;m.leg=TO_ADA.length-2;m.legAt=r.now;}
            }
            case TO_FIRE->{
                // Back the way he came, as far as the bin.
                if(a==null||walk(a,world(r,TO_ADA[Math.max(0,m.leg)]),late)){m.leg--;m.legAt=r.now;}
                if(m.leg<0){if(a!=null)set(a,world(r,COOK_AT),Direction.EAST.toYRot(),LowryPeople.COOK);m.beat=COOKING;m.at=r.now;}
            }
            case COOKING->{
                if(a!=null)LowryPeople.hold(a,LowryPeople.COOK);
                long t=r.now-m.at;var at=r.base.offset(BIN);
                if(Chunks.here(l,at)){
                    if(t%4==0)l.sendParticles(ParticleTypes.SMOKE,at.getX()+.5,at.getY()+1.05,at.getZ()+.5,2,.15,.05,.15,.01);
                    if(t%30==0)l.playSound(null,at,SoundEvents.CAMPFIRE_CRACKLE,SoundSource.BLOCKS,1F,1F);
                }
                if(t>=COOK_FOR){if(a!=null)LowryPeople.hold(a,LowryPeople.STAND);m.beat=HOME;m.legAt=r.now;}
            }
            case HOME->{
                var front=LowryPeople.front(UntilEvening.state(r),m.cutter);
                if(a==null||front==null||walk(a,world(r,front),late)){eat(l,r,m,true);m.beat=EATING;m.at=r.now;}
            }
            case EATING->{if(r.now-m.at>=LowryPeople.EAT_FOR){clear(l,r);m.beat=DONE;UntilEvening.save(l,r);}}
            default->{}
        }
    }
    /** Ada cut, once: drawn cut where she lies, blood there and where he knelt. */
    private static void cutHer(ServerLevel l,UntilEvening.Run r,Ada m){
        if(m.cut)return;m.cut=true;
        r.cut|=1L<<LowryPeople.ADA;
        var rest=LowryScenes.restOf(LowryPeople.ADA);if(rest==null)return;
        LowryScenes.blood(l,r.base,BlockPos.containing(rest.at()));LowryScenes.blood(l,r.base,BlockPos.containing(KNEEL_AT));
        LowryPeople.pose(l,r.base,LowryPeople.ADA,world(r,rest.at()),rest.yaw(),LowryPeople.CUT);
    }
    /** Who of Gannett's crowd eats of her: all of them living but the first, who sat with her. */
    private static long eaters(UntilEvening.Run r){
        long mask=0;
        for(int w:new int[]{LowryPeople.GANNETT_C,LowryPeople.GANNETT_D,LowryPeople.WALKER})if(living(r,w)&&(w!=LowryPeople.WALKER||!r.walked))mask|=1L<<w;
        return mask;
    }
    /** The eating, once: each who eats seen eating it in their seat, the meat in hand; the first of them will not, and says so. Readers who
     * see it keep it (own {@code SawAdaEaten}). */
    private static void eat(ServerLevel l,UntilEvening.Run r,Ada m,boolean shown){
        if(m.ate)return;m.ate=true;
        long mask=eaters(r);
        r.eating=(r.ateAt>=0&&r.now-r.ateAt<LowryPeople.EAT_FOR?r.eating:0L)|mask;r.ateAt=r.now;
        var state=UntilEvening.state(r);
        for(int w=0;w<LowryPeople.CAST;w++){
            if((mask>>>w&1L)==0)continue;var a=LowryPeople.find(l,r.base,w);if(a==null)continue;
            a.addTag(LowryMeal.TAG);var spot=LowryPeople.spot(state,w);
            if(spot!=null)LowryPeople.pose(l,r.base,w,world(r,spot.at()),spot.yaw(),spot.gesture());
        }
        if(!shown)return;
        int no=LowryPeople.GANNETT_A;
        if(living(r,no)){var a=LowryPeople.find(l,r.base,no);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[no],LowryTexts.ADA_NOT_EAT);a.speaks(LowryTexts.ADA_NOT_EAT);}}
        var d=LabyrinthData.get(l.getServer());
        for(var p:UntilEvening.readers(l,r.base)){
            boolean saw=false;
            for(int w:new int[]{no,m.cutter}){var a=LowryPeople.find(l,r.base,w);if(a!=null&&LowryWatch.sees(p,a))saw=true;}
            if(!saw||!r.committed.contains(p.getUUID()))continue;
            var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);own.putBoolean("SawAdaEaten",true);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        }
    }
    /** The meat out of their hands. */
    private static void clear(ServerLevel l,UntilEvening.Run r){
        for(int w:new int[]{LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D,LowryPeople.WALKER}){
            var a=LowryPeople.find(l,r.base,w);if(a!=null&&a.getTags().contains(LowryMeal.TAG)){a.removeTag(LowryMeal.TAG);LowryPeople.hold(a,a.gesture());}
        }
    }
    private static boolean seen(ServerLevel l,UntilEvening.Run r,Ada m){
        for(int w:new int[]{m.cutter,LowryPeople.ADA}){var a=LowryPeople.find(l,r.base,w);if(a!=null&&LiteraryVignettes.watched(l,a.getEyePosition()))return true;}
        if(LiteraryVignettes.watched(l,world(r,COOK_AT).add(0,1.5,0)))return true;
        for(var p:TO_ADA)if(LiteraryVignettes.watched(l,world(r,p).add(0,1.5,0)))return true;
        return false;
    }

    // ------------------------------------------------------------------------------------------------ the night of day 17
    /** Each tick of the watch night of day 17 (LowryWatch.tick): Cope and Dena come for Gannett's crowd. */
    static void corliss(ServerLevel l,UntilEvening.Run r){
        if(r.day!=LowryLetter.ON||r.nightAt<0)return;
        var n=r.corliss;
        if(n==null){
            if(r.now-r.nightAt<UP_AT)return;
            for(int w:new int[]{LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D,LowryPeople.COPE,LowryPeople.DENA})if(!living(r,w)||LowryBeat.down(r,w))return;
            n=new Night();n.at=r.now;n.legAt[LowryPeople.COPE]=r.now;n.legAt[LowryPeople.DENA]=r.now+DENA_AFTER;r.corliss=n;
            var cope=LowryPeople.find(l,r.base,LowryPeople.COPE);if(cope!=null)LowryPeople.hold(cope,LowryPeople.STAND);
        }
        if(n.beat>=OVER)return;
        long t=r.now-n.at;
        switch(n.beat){
            case COMING->{
                boolean cope=along(l,r,n,LowryPeople.COPE,IN,COPE_AT,yaw(COPE_AT,STANDS_AT));
                boolean dena=r.now<n.legAt[LowryPeople.DENA]||along(l,r,n,LowryPeople.DENA,IN,DENA_AT,yaw(DENA_AT,STANDS_AT));
                if(cope&&dena&&r.now>=n.legAt[LowryPeople.DENA]){
                    n.beat=WAKE;n.at=r.now;say(l,r,LowryPeople.DENA,LowryTexts.CORLISS_UP);
                    // The three up at the fronts of their chairs, turned to them.
                    var state=UntilEvening.state(r);
                    for(int w:new int[]{LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D}){
                        var front=LowryPeople.front(state,w);var a=LowryPeople.find(l,r.base,w);
                        if(front!=null&&a!=null)set(a,world(r,front),Direction.EAST.toYRot(),LowryPeople.STAND);
                    }
                    n.legAt[LowryPeople.GANNETT_D]=r.now;
                }
            }
            case WAKE->{
                // The last of them steps out to the end of the gap to answer.
                var d=LowryPeople.find(l,r.base,LowryPeople.GANNETT_D);
                if(d!=null&&!d.position().closerThan(world(r,STANDS_AT),.05))walk(d,world(r,STANDS_AT),r.now-n.legAt[LowryPeople.GANNETT_D]>=LEG_LONGEST);
                if(t>=WAKE_FOR){
                    if(d!=null)set(d,world(r,STANDS_AT),Direction.EAST.toYRot(),LowryPeople.STAND);
                    say(l,r,LowryPeople.GANNETT_D,LowryTexts.CORLISS_NO);n.beat=REFUSES;n.at=r.now;
                }
            }
            case REFUSES->{
                if(t>=REFUSE_FOR){
                    // Pulled down on the floor: Dena at his head, Cope over him with the slat.
                    var d=LowryPeople.find(l,r.base,LowryPeople.GANNETT_D);if(d!=null)set(d,world(r,KILL_AT),Direction.NORTH.toYRot(),LowryPeople.PINNED);
                    var dena=LowryPeople.find(l,r.base,LowryPeople.DENA);if(dena!=null)set(dena,world(r,HOLDS_AT),Direction.NORTH.toYRot(),LowryPeople.PIN);
                    var cope=LowryPeople.find(l,r.base,LowryPeople.COPE);if(cope!=null)set(cope,world(r,COPE_AT),yaw(COPE_AT,KILL_AT),LowryPeople.SLAT);
                    n.beat=HELD;n.at=r.now;n.blowAt=r.now;
                }
            }
            case HELD->{
                if(r.now-n.blowAt>=BLOW_EVERY){
                    n.blowAt=r.now;n.blows++;var at=world(r,KILL_AT);
                    l.playSound(null,at.x,at.y,at.z,LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);
                }
                if(n.blows>=BLOWS){
                    LowryDeaths.killed(r,LowryPeople.GANNETT_D);
                    LowryPeople.pose(l,r.base,LowryPeople.GANNETT_D,world(r,KILL_AT),KILLED_BODY.yaw(),LowryPeople.FLOOR);
                    for(int w:new int[]{LowryPeople.DENA,LowryPeople.COPE}){var a=LowryPeople.find(l,r.base,w);if(a!=null)LowryPeople.hold(a,LowryPeople.STAND);}
                    saw(l,r);
                    say(l,r,LowryPeople.DENA,LowryTexts.CORLISS_WALK);
                    n.beat=TAKE_A;n.at=r.now;n.leg[LowryPeople.GANNETT_A]=0;n.legAt[LowryPeople.GANNETT_A]=r.now;n.leg[LowryPeople.DENA]=0;n.legAt[LowryPeople.DENA]=r.now;
                    UntilEvening.save(l,r);
                }
            }
            case TAKE_A->{if(take(l,r,n,LowryPeople.GANNETT_A,LowryPeople.DENA)){
                say(l,r,LowryPeople.COPE,LowryTexts.CORLISS_NOW);
                n.beat=TAKE_C;n.at=r.now;n.leg[LowryPeople.GANNETT_C]=0;n.legAt[LowryPeople.GANNETT_C]=r.now;n.leg[LowryPeople.COPE]=0;n.legAt[LowryPeople.COPE]=r.now;}}
            case TAKE_C->{if(take(l,r,n,LowryPeople.GANNETT_C,LowryPeople.COPE)){n.beat=OVER;UntilEvening.save(l,r);}}
            default->{}
        }
    }
    /** One walked out through the staff door, the other one leg behind them: the one walked out is taken once through it (LowryDeaths). True
     * once the one walking them is through too. */
    private static boolean take(ServerLevel l,UntilEvening.Run r,Night n,int who,int by){
        if(living(r,who)&&along(l,r,n,who,OUT,null,0)){LowryDeaths.take(r,who);UntilEvening.save(l,r);}
        if(living(r,who)&&n.leg[by]>=n.leg[who])return false;
        return along(l,r,n,by,OUT,null,0);
    }
    /** One step of {@code who} along {@code way}, then to {@code end} (if any), set there facing {@code yaw}; true once there. */
    private static boolean along(ServerLevel l,UntilEvening.Run r,Night n,int who,Vec3[] way,@javax.annotation.Nullable Vec3 end,float yaw){
        int last=way.length+(end==null?0:1);
        if(n.leg[who]>=last)return true;
        var to=n.leg[who]<way.length?way[n.leg[who]]:end;
        var a=LowryPeople.find(l,r.base,who);
        if(a==null||walk(a,world(r,to),r.now-n.legAt[who]>=LEG_LONGEST)){n.leg[who]++;n.legAt[who]=r.now;}
        if(n.leg[who]>=last&&end!=null&&a!=null)set(a,world(r,end),yaw,LowryPeople.STAND);
        return n.leg[who]>=last;
    }
    /** Each watcher who can see it as it is done keeps it (own {@code SawCorliss}). */
    private static void saw(ServerLevel l,UntilEvening.Run r){
        var d=LabyrinthData.get(l.getServer());var cope=LowryPeople.find(l,r.base,LowryPeople.COPE);var dena=LowryPeople.find(l,r.base,LowryPeople.DENA);
        for(var id:r.watchers){
            var p=l.getServer().getPlayerList().getPlayer(id);if(p==null||!(cope!=null&&LowryWatch.sees(p,cope)||dena!=null&&LowryWatch.sees(p,dena)))continue;
            var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);own.putBoolean("SawCorliss",true);LiteraryVignettes.save(d,id,UntilEvening.PLACE,own);
        }
    }
    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }
    private static boolean walk(LiteraryActor a,Vec3 to,boolean late){
        if(late){a.moveTo(to.x,to.y,to.z,a.getYRot(),0);return true;}
        a.setNoGravity(false);LowryPeople.hold(a,LowryPeople.STAND);return SceneFootpaths.walk(a,to,LowryPeople.PACE);
    }
    private static void set(LiteraryActor a,Vec3 at,float yaw,int gesture){
        a.setNoGravity(true);a.setDeltaMovement(Vec3.ZERO);a.moveTo(at.x,at.y,at.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);LowryPeople.hold(a,gesture);
    }
    private static float yaw(Vec3 from,Vec3 to){return (float)Math.toDegrees(Math.atan2(-(to.x-from.x),to.z-from.z));}
    private static Vec3 world(UntilEvening.Run r,Vec3 local){return local.add(r.base.getX(),r.base.getY(),r.base.getZ());}

    // ------------------------------------------------------------------------------------------------ for tests
    /** Whether Cope and Dena are out for Gannett's crowd. */
    public static boolean underWay(BlockPos b){var r=UntilEvening.run(b);return r!=null&&r.corliss!=null&&r.corliss.beat<OVER;}
}
