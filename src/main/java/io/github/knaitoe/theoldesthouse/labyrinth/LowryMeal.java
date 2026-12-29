package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/design/plans/2026-12-07-until-evening-the-camp-part-5.md): the afternoon meal.
 * <ul>
 * <li>Once a waking day, from {@link #CUT_AT}, at stage 3 or worse (or with Walt's body, whatever the stage), the camp eats one of its
 * dead lying in the back room: Walt; at stage 3 one who gave their leave; at stage 4 anyone. Never the boy, and no body more than
 * {@link #MEALS} afternoons.</li>
 * <li>The one who cuts (Benny, else Ro, else Mrs. Tran while the boy lives) walks through the back door to the body and kneels at it with
 * the box cutter; blood comes on the floor and the body is cut. They come out, the door left to shut behind them, and cook at the camp's
 * bin (lit for it before the bins stand, on day 17); then back to their seat, and the camp eats. Each who will eat is seen eating it;
 * those who will not say so.</li>
 * <li>Each reader of the camp in the copy is handed a piece by the one who cut it, by name. Eaten in the stay it fills the gauge by
 * {@link #MEAT} (own {@code AteOf}, a mask by whom); set down, it is refused and gone (own {@code RefusedOf}).</li>
 * <li>At stage 4, before a body that never gave its leave is first cut, Odile (else Mrs. Tran) argues against it, and thinks the less of
 * the one cutting ({@link #OBJECTED}); the one cutting answers and goes anyway. A reader's hand on them as they argue objects too: own
 * {@code Objected}, and the one cutting thinks the less of them.</li>
 * <li>Seen by a reader, it is played out; unseen, its outcome at once. The night finishes it, and settles a meal the day was owed; a stay
 * brought back from memory settles one under way.</li>
 * </ul>
 * Walt is cut in the night after day 17 for the plates of day 19 (LowryLast): his body is found cut at that dawn.
 * <p>0.4.794, Task 5: the afternoon after a reader is eaten (LowryPick.eaten), the camp eats of them in their seats, in place of a body
 * from the back room: each who would eat one who gave, or never gave, their leave; and each other reader is handed a piece by the one
 * who cuts, "This is" their name. Eaten in the stay, own {@code AteReader}.
 */
public final class LowryMeal {
    private LowryMeal(){}
    /** How far into the waking day the camp cuts; how long the cutting and the cooking take; what a piece fills; how many afternoons a
     * body feeds the camp. */
    public static final int CUT_AT=4200,CUT_FOR=100,COOK_FOR=100,MEAT=8,MEALS=3;
    /** The meal's beats, in order: the argument first, when there is one. */
    public static final int ARGUE=0,WALK=1,CUTTING=2,TO_FIRE=3,COOKING=4,HOME=5,EATING=6,DONE=7;
    /** How long the argument goes on, and when the one cutting answers; what an objection costs in the regard of the one objected to. */
    public static final int ARGUE_FOR=80,ANSWER_AT=40,OBJECTED=-3;
    /** How long a leg of a walk may run before the one walking is set at its end. */
    static final int LEG_LONGEST=400;
    /** The tag on one of the six eating it, for the hand (LowryPeople.hold); the custom data that says whom a piece is of. */
    public static final String TAG="lowry_meat";
    static final String OF="LowryMeatOf",OF_READER="LowryMeatOfReader";
    /** The camp's bin (LowryFire.BINS), and where the cook stands at it, facing it. */
    public static final BlockPos BIN=LowryFire.BINS.get(0);
    static final Vec3 COOK_AT=new Vec3(-10.6,0,-172.5);
    /** The way into the back room and out of it: the aisle short of its door, and the doorway. */
    private static final Vec3 SHORT=new Vec3(15,0,-162.5),DOOR=new Vec3(17.5,0,-162.5);

    static final class Meal {
        final int body,cutter;int beat=WALK,leg;long legAt,beatAt;
        /** Task 5: the reader eaten, when the body is one ({@code body} LowryBeat.READER). */
        @javax.annotation.Nullable String reader;
        /** The final review of part 5: the reader eaten refused their leave. */
        boolean readerSaidNo;
        /** Whether the bin was set down for the cooking; whether the body has been cut, and the camp has eaten, by this meal. */
        boolean placed,cut,ate;
        /** Who argues against it (-1 for nobody); whether they have said so, and been answered; the readers who objected too. */
        int objector=-1;boolean objected,answered;final Set<UUID> readers=new HashSet<>();
        Meal(int body,int cutter){this.body=body;this.cutter=cutter;}
    }

    private static boolean six(int w){return w>=0&&w<LowryBox.SIX;}
    /** Whether a body's leave counts as given: Walt's, by his letter, always (LowryLetter); anyone else's by their answer (LowryLeave). */
    static boolean gave(UntilEvening.Run r,int body){return body==LowryPeople.WALT||six(body)&&r.leaves[body]==LowryCarry.GIVEN;}

    /** The body the camp would eat today: lying in the back room, not the boy, not spent; Walt at any stage, at stage 3 one who gave their
     * leave, at stage 4 anyone. One begun on before the rest, then the longest dead; -1 for none. */
    static int body(UntilEvening.Run r){
        int best=-1;
        for(int w=0;w<LowryBox.SIX;w++){
            if(w==LowryPeople.DANIEL||!LowryDeaths.gone(r,w)||!r.bodies.contains(w)||(r.lies[w]&3)!=LowryScenes.WASHROOM||r.used[w]>=MEALS)continue;
            if(w!=LowryPeople.WALT&&r.stage<4&&!(r.stage>=3&&gave(r,w)))continue;
            if(best<0||better(r,w,best))best=w;
        }
        return best;
    }
    private static boolean better(UntilEvening.Run r,int w,int than){
        if(r.used[w]>0!=r.used[than]>0)return r.used[w]>0;
        var a=r.gone.get(w);var b=r.gone.get(than);return a!=null&&b!=null&&a[0]<b[0];
    }
    /** Who cuts: Benny if he is able, else Ro, else Mrs. Tran while the boy lives; -1 for nobody. */
    static int cutter(UntilEvening.Run r){
        if(LowryCarry.able(r,LowryPeople.BENNY))return LowryPeople.BENNY;
        if(LowryCarry.able(r,LowryPeople.RO))return LowryPeople.RO;
        if(LowryCarry.able(r,LowryPeople.TRAN)&&!LowryDeaths.gone(r,LowryPeople.DANIEL))return LowryPeople.TRAN;
        return -1;
    }
    /** Whether one of the six eats of {@code body}: Walt never; Odile only of one who gave their leave; Mrs. Tran only while the boy lives,
     * to keep feeding him; the boy as his mother does, or, she gone, as the rest do; Benny and Ro always. Nobody of themselves, and not the
     * dead or dying. */
    static boolean eats(UntilEvening.Run r,int who,int body){return eats(r,who,body,gave(r,body));}
    /** As above, for a meal: a reader's leave is their own answer when the camp settled on them (Task 5), not one of the six's. */
    static boolean eats(UntilEvening.Run r,int who,Meal m){return eats(r,who,m.body,m.reader!=null?!m.readerSaidNo:gave(r,m.body));}
    private static boolean eats(UntilEvening.Run r,int who,int body,boolean given){
        if(!six(who)||who==body||LowryDeaths.gone(r,who)||r.dying.containsKey(who))return false;
        return switch(who){
            case LowryPeople.WALT->false;
            case LowryPeople.ODILE->given;
            case LowryPeople.TRAN->!LowryDeaths.gone(r,LowryPeople.DANIEL);
            case LowryPeople.DANIEL->LowryDeaths.gone(r,LowryPeople.TRAN)?eats(r,LowryPeople.BENNY,body,given)||eats(r,LowryPeople.RO,body,given)||eats(r,LowryPeople.ODILE,body,given)
                :eats(r,LowryPeople.TRAN,body,given);
            default->true;
        };
    }

    /** Who argues against cutting {@code body}: at its first cutting, a body that never gave its leave (and is not Walt), Odile if she is
     * on her feet and not the one cutting, else Mrs. Tran; -1 for nobody. */
    static int objector(UntilEvening.Run r,int body,int cutter){
        if(!six(body)||gave(r,body)||r.used[body]>0)return -1;
        for(int w:new int[]{LowryPeople.ODILE,LowryPeople.TRAN})if(w!=body&&w!=cutter&&!LowryDeaths.gone(r,w)&&!r.dying.containsKey(w)&&!LowryBeat.down(r,w))return w;
        return -1;
    }

    /** Whether one of Lowry's people is in a meal under way, and left alone by LowryPeople.ensure until it is back in its seat. */
    static boolean busy(UntilEvening.Run r,int who){return r.meal!=null&&r.meal.beat<EATING&&r.meal.cutter==who;}
    /** Whether a meal holds the camp from bedding down: owed now, or under way short of the eating. */
    static boolean underWay(UntilEvening.Run r){return r.mealNow||r.meal!=null&&r.meal.beat<EATING;}
    /** Whether the camp's bin is being cooked at, and so kept lit (LowryFire). */
    static boolean cooking(UntilEvening.Run r){return r.meal!=null&&r.meal.beat==COOKING;}
    /** Whether today's meal may begin: a body, someone to cut it and nobody of it in anything else. */
    private static boolean may(UntilEvening.Run r,int body,int cutter){
        return body>=0&&cutter>=0&&(r.stage>=3||body==LowryPeople.WALT)&&!LowryScenes.busy(r,cutter)&&!LowryBeat.busy(r,cutter)&&!LowryScenes.queued(r,body);
    }

    /** Each tick: in the waking day, once a day from {@link #CUT_AT}, the meal begins, played out if seen and otherwise its outcome at
     * once; one under way goes on. At night, it is finished. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.bayDown)return;
        if(r.nightAt>=0){if(r.meal!=null||r.mealNow)finish(l,r,false);return;}
        if(r.tick%20==9&&r.meal==null)cold(l,r);
        if(r.meal==null){
            if(r.mealDay>=r.day||!r.mealNow&&r.dayT()<CUT_AT)return;
            // Task 5: a reader eaten yesterday or before is this afternoon's meal; the final review of part 5: on day 19 too.
            if(readerDue(r)){reader(l,r);return;}
            if(r.day>=UntilEvening.LAST){r.mealNow=false;return;}
            int body=body(r),cutter=cutter(r);
            if(!may(r,body,cutter)){if(r.mealNow&&(body<0||cutter<0))r.mealNow=false;return;}
            r.mealNow=false;r.mealDay=r.day;var m=new Meal(body,cutter);r.meal=m;m.legAt=r.now;m.beatAt=r.now;
            // Before the first cutting of one who never said yes: the argument, seen or not; what it costs stands either way.
            int o=objector(r,body,cutter);
            if(o>=0){m.objector=o;m.beat=ARGUE;r.argued|=1<<body;LowryBeat.among(r,o,cutter,OBJECTED);}
            if(!seen(l,r,m)){m.beat=EATING;m.beatAt=r.now;cut(l,r,m);eat(l,r,m,true);}
            UntilEvening.save(l,r);
        }
        var m=r.meal;
        // The one cutting dead or dying under way: what was done stands, and they are where the state puts them.
        if(m.beat<EATING&&(LowryDeaths.gone(r,m.cutter)||r.dying.containsKey(m.cutter))){finish(l,r,true);return;}
        if(play(l,r,m)){clear(l,r);r.meal=null;UntilEvening.save(l,r);}
    }
    /** The final review of part 5: whether the afternoon's meal is still to come today, so the camp does not bed down before it: a reader
     * eaten before today, or before day 19 one of the camp's dead the camp may cut, with one able to cut. */
    static boolean due(UntilEvening.Run r){
        if(!r.bayDown||r.meal!=null||r.mealDay>=r.day)return false;
        if(readerDue(r))return true;
        return r.day<UntilEvening.LAST&&may(r,body(r),cutter(r));
    }
    /** Task 5: the afternoon's meal of the last reader eaten, at once: the camp eats in its seats and each other reader is handed theirs.
     * With nobody able to cut, it is not eaten. */
    private static void reader(ServerLevel l,UntilEvening.Run r){
        var e=r.eatenQueue.poll();if(e==null)return;r.mealDay=r.day;r.mealNow=false;
        int cutter=cutter(r);
        if(cutter>=0){var m=new Meal(LowryBeat.READER,cutter);m.reader=e.name();m.readerSaidNo=!e.gave();m.cut=true;eat(l,r,m,true);}
        UntilEvening.save(l,r);
    }
    /** 0.4.799: a reader killed before today is waiting to be eaten, the oldest first; two killed on one day are two afternoons' meals. */
    static boolean readerDue(UntilEvening.Run r){var e=r.eatenQueue.peek();return e!=null&&e.on()<r.day;}
    /** For tests: the next reader the camp will eat, or null. */
    public static @javax.annotation.Nullable String nextReader(net.minecraft.core.BlockPos b){var r=UntilEvening.run(b);var e=r==null?null:r.eatenQueue.peek();return e==null?null:e.name();}
    /** For tests: the next reader's meal now, if one is due today, as the afternoon serves it. */
    public static void serveReader(ServerLevel l,net.minecraft.core.BlockPos b){var r=UntilEvening.run(b);if(r!=null&&readerDue(r))reader(l,r);}
    /** As the night comes: a meal under way finished at once; one the day was owed, eaten unseen. The eaters' hands put down. */
    static void night(ServerLevel l,UntilEvening.Run r){
        if(r.meal!=null||r.mealNow){finish(l,r,false);return;}
        if(r.day>=UntilEvening.LAST||r.mealDay>=r.day)return;
        int body=body(r),cutter=cutter(r);if(body<0||cutter<0||r.stage<3&&body!=LowryPeople.WALT)return;
        r.mealDay=r.day;var m=new Meal(body,cutter);cut(l,r,m);eat(l,r,m,false);UntilEvening.save(l,r);
    }
    /** A meal finished at once: cut and eaten if it was not, the bin as it was, and the one cutting in their seat. Readers awake are
     * handed theirs only in the waking day. */
    private static void finish(ServerLevel l,UntilEvening.Run r,boolean waking){
        r.mealNow=false;var m=r.meal;r.meal=null;
        if(m!=null){
            if(LowryDeaths.gone(r,m.body)){cut(l,r,m);eat(l,r,m,waking&&r.nightAt<0);}
            unlight(l,r,m);clear(l,r);seat(l,r,m.cutter);
        }
        UntilEvening.save(l,r);
    }

    /** One tick of a meal under way; true once it is done. */
    private static boolean play(ServerLevel l,UntilEvening.Run r,Meal m){
        var a=LowryPeople.find(l,r.base,m.cutter);boolean late=r.now-m.legAt>=LEG_LONGEST;
        switch(m.beat){
            case ARGUE->{
                long t=r.now-m.beatAt;var o=LowryPeople.find(l,r.base,m.objector);
                if(!m.objected){
                    m.objected=true;
                    // The one cutting up out of their seat, turned to the one arguing.
                    var spot=LowryPeople.spot(UntilEvening.state(r),m.cutter);
                    if(a!=null&&spot!=null){var at=front(spot);set(a,world(r,at),o==null?spot.yaw():yaw(world(r,at),o.position()),LowryPeople.STAND);}
                    say(l,r,m.objector,LowryTexts.objectNoLeave(LowryTexts.NAMES[m.body],r.leaves[m.body]==LowryCarry.REFUSED));
                }
                if(t>=ANSWER_AT&&!m.answered){m.answered=true;say(l,r,m.cutter,LowryTexts.OBJECT_ANSWER);}
                if(t>=ARGUE_FOR){m.beat=WALK;m.leg=0;m.legAt=r.now;}
            }
            case WALK->{
                var way=in(r,m);
                if(m.leg==1&&!LowrySite.washroomOpen(l,r.base))LowrySite.washroomDoor(l,r.base,true);
                if(a==null||walk(a,world(r,way[m.leg]),late)){m.leg++;m.legAt=r.now;}
                if(m.leg>=way.length){
                    var k=kneel(r,m.body);if(a!=null)set(a,world(r,k.at()),k.yaw(),LowryPeople.KNEEL);
                    m.beat=CUTTING;m.beatAt=r.now;
                }
            }
            case CUTTING->{
                if(a!=null)LowryPeople.hold(a,LowryPeople.KNEEL);
                long t=r.now-m.beatAt;
                if(t%25==5&&a!=null)l.playSound(null,a.getX(),a.getY(),a.getZ(),SoundEvents.HONEY_BLOCK_SLIDE,SoundSource.PLAYERS,.8F,.55F+l.random.nextFloat()*.1F);
                if(t>=CUT_FOR){cut(l,r,m);if(a!=null)LowryPeople.hold(a,LowryPeople.STAND);m.beat=TO_FIRE;m.leg=0;m.legAt=r.now;}
            }
            case TO_FIRE->{
                var way=new Vec3[]{DOOR,SHORT,COOK_AT};
                // The door open on the way out, should it have been shut behind them.
                if(m.leg==0&&!LowrySite.washroomOpen(l,r.base))LowrySite.washroomDoor(l,r.base,true);
                if(a==null||walk(a,world(r,way[m.leg]),late)){
                    m.leg++;m.legAt=r.now;
                    // Out of the back room: its door owed shut once the doorway is clear (LowryScenes.shut).
                    if(m.leg==2)r.shut|=LowryScenes.BACK_DOOR;
                }
                if(m.leg>=way.length){
                    if(a!=null)set(a,world(r,COOK_AT),yaw(COOK_AT,Vec3.atBottomCenterOf(BIN)),LowryPeople.COOK);
                    light(l,r,m);m.beat=COOKING;m.beatAt=r.now;
                }
            }
            case COOKING->{
                if(a!=null)LowryPeople.hold(a,LowryPeople.COOK);
                long t=r.now-m.beatAt;var at=r.base.offset(BIN);
                if(Chunks.here(l,at)){
                    if(t%4==0)l.sendParticles(ParticleTypes.SMOKE,at.getX()+.5,at.getY()+1.05,at.getZ()+.5,2,.15,.05,.15,.01);
                    if(t%30==0)l.playSound(null,at,SoundEvents.CAMPFIRE_CRACKLE,SoundSource.BLOCKS,1F,1F);
                }
                if(t>=COOK_FOR){unlight(l,r,m);if(a!=null)LowryPeople.hold(a,LowryPeople.STAND);m.beat=HOME;m.leg=0;m.legAt=r.now;}
            }
            case HOME->{
                var spot=LowryPeople.spot(UntilEvening.state(r),m.cutter);
                if(a==null||spot==null||walk(a,world(r,front(spot)),late)){
                    m.beat=EATING;m.beatAt=r.now;eat(l,r,m,true);
                }
            }
            case EATING->{if(r.now-m.beatAt>=LowryPeople.EAT_FOR)m.beat=DONE;}
            default->{}
        }
        return m.beat>=DONE;
    }
    /** A reader's hand on the one cutting as they argue: an objection, once a meal. Own {@code Objected}, and the one cutting thinks the
     * less of them; they say so. */
    static boolean hand(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        var m=r.meal;int who=LowryPeople.who(a);
        if(m==null||m.beat!=ARGUE||who!=m.cutter||!r.committed.contains(p.getUUID()))return false;
        if(!m.readers.add(p.getUUID()))return true;
        own.putInt("Objected",own.getInt("Objected")+1);LowryRegard.change(r,p.getUUID(),m.cutter,OBJECTED);
        var line=LowryTexts.OBJECT_READER;a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
        UntilEvening.save(p.serverLevel(),r);return true;
    }
    /** The way to the body: the aisle short of the back room's door, the doorway, then where they kneel. */
    private static Vec3[] in(UntilEvening.Run r,Meal m){return new Vec3[]{SHORT,DOOR,kneel(r,m.body).at()};}
    /** Where the one cutting kneels: at the feet of a body in the far row, facing it; beside the head of one along the near walls, the
     * door being behind its feet. */
    static LowryPeople.Spot kneel(UntilEvening.Run r,int body){
        int slot=r.lies[body]>>>2&7;var rest=LowryScenes.rest(LowryScenes.WASHROOM,slot);
        return slot<4?new LowryPeople.Spot(rest.at().add(-1.1,0,0),Direction.EAST.toYRot(),LowryPeople.KNEEL)
            :new LowryPeople.Spot(rest.at().add(1.1,0,0),Direction.WEST.toYRot(),LowryPeople.KNEEL);
    }

    /** The cut, once: the body marked and drawn cut, blood where it lies and where they knelt, one afternoon of it used. */
    private static void cut(ServerLevel l,UntilEvening.Run r,Meal m){
        if(m.cut)return;m.cut=true;
        r.cut|=1L<<m.body;r.used[m.body]=Math.min(MEALS,r.used[m.body]+1);
        var rest=LowryScenes.rest(LowryScenes.WASHROOM,r.lies[m.body]>>>2&7);
        LowryScenes.blood(l,r.base,BlockPos.containing(rest.at()));LowryScenes.blood(l,r.base,BlockPos.containing(kneel(r,m.body).at()));
        LowryPeople.pose(l,r.base,m.body,world(r,rest.at()),rest.yaw(),LowryPeople.CUT);
    }
    /** The eating, once: each who eats fed {@link #MEAT}, seen eating it in their seat; those who will not say so; and each reader of the
     * camp in the copy handed a piece, if {@code offer}. */
    private static void eat(ServerLevel l,UntilEvening.Run r,Meal m,boolean offer){
        if(m.ate)return;m.ate=true;
        LowryWords.saw(r,LowryWords.MEAL,six(m.body)?m.body:-1,1L<<m.cutter,(m.reader!=null?!m.readerSaidNo:gave(r,m.body))?LowryWords.GIVEN:0,null);
        long mask=0;
        for(int w=0;w<LowryBox.SIX;w++){
            if(!eats(r,w,m))continue;
            r.need[w]=Math.min(LowryHunger.MAX,r.need[w]+MEAT);mask|=1L<<w;
            var a=LowryPeople.find(l,r.base,w);if(a!=null)a.addTag(TAG);
        }
        r.eating=mask;r.ateAt=r.now;
        var state=UntilEvening.state(r);
        for(int w=0;w<LowryBox.SIX;w++){
            // 0.4.826: nor is one taken out of anything else for it: Benny at the bin with the plates on day 19, the boy on his way to hide.
            if((mask>>>w&1L)==0||LowryBlows.inScene(r,w)||LowryBlows.busy(r,w))continue;var spot=LowryPeople.spot(state,w);
            if(spot!=null)LowryPeople.pose(l,r.base,w,world(r,spot.at()),spot.yaw(),spot.gesture());
        }
        var name=m.reader!=null?m.reader:LowryTexts.NAMES[m.body];
        if(!LowryDeaths.gone(r,LowryPeople.WALT)&&!r.dying.containsKey(LowryPeople.WALT))say(l,r,LowryPeople.WALT,LowryTexts.MEAT_WALT_NO);
        if(!eats(r,LowryPeople.ODILE,m)&&!LowryDeaths.gone(r,LowryPeople.ODILE)&&!r.dying.containsKey(LowryPeople.ODILE)&&m.body!=LowryPeople.ODILE)
            say(l,r,LowryPeople.ODILE,LowryTexts.meatOdileNo(name,six(m.body)&&r.leaves[m.body]==LowryCarry.REFUSED||m.reader!=null&&m.readerSaidNo));
        if(!eats(r,LowryPeople.TRAN,m)&&!LowryDeaths.gone(r,LowryPeople.TRAN)&&!r.dying.containsKey(LowryPeople.TRAN)&&m.body!=LowryPeople.TRAN)say(l,r,LowryPeople.TRAN,LowryTexts.MEAT_TRAN_NO);
        if(offer)offer(l,r,m);
    }
    /** Each reader of the camp in the copy, alive, handed a piece by the one who cut it, by name; 0.4.826: but not out in the snow. */
    private static void offer(ServerLevel l,UntilEvening.Run r,Meal m){
        var name=m.reader!=null?m.reader:LowryTexts.NAMES[m.body];var line=LowryTexts.meatOf(name);var by=LowryPeople.find(l,r.base,m.cutter);
        var d=LabyrinthData.get(l.getServer());
        for(var p:UntilEvening.readers(l,r.base)){
            if(!r.committed.contains(p.getUUID())||!p.isAlive()||p.isSpectator()||!LowryThings.inside(p)||LowrySnow.in(r,p.getUUID()))continue;
            var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
            LowryThings.lend(p,m.reader!=null?piece(m.reader):piece(m.body),r.id,own);
            // The final review of part 5: the account says a reader's pieces were handed round only to one who was handed one.
            if(m.reader!=null){var handed=own.getCompound("Handed");handed.putInt(m.reader,UntilEvening.BOARD[Math.min(r.day,UntilEvening.LAST)]);own.put("Handed",handed);}
            LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            if(by!=null&&p.distanceTo(by)<=LowryPeople.EARSHOT){by.sayTo(p,LowryTexts.NAMES[m.cutter],line);by.speaks(line);}
            else p.sendSystemMessage(Component.literal(LowryTexts.NAMES[m.cutter]+": "+line));
        }
    }
    /** A piece of one of the six, cooked: "Meat", with whom it was under it. */
    static ItemStack piece(int body){
        var s=LowryThings.named(LowryRegistry.COOKED_MEAT.get(),1,"Meat",LowryTexts.NAMES[body]);
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putInt(OF,body));return s;
    }
    /** Task 5: a piece of a reader, cooked: "Meat", with their name under it. */
    static ItemStack piece(String reader){
        var s=LowryThings.named(LowryRegistry.COOKED_MEAT.get(),1,"Meat",reader);
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putString(OF_READER,reader));return s;
    }
    /** Task 5: the reader a piece is of, or null. */
    public static @javax.annotation.Nullable String ofReader(ItemStack s){var d=s.isEmpty()?null:s.get(DataComponents.CUSTOM_DATA);var t=d==null?null:d.copyTag();return t==null||!t.contains(OF_READER)?null:t.getString(OF_READER);}
    /** Whether a thing is a piece of the camp's dead; and whom it is of (-1 if it says nobody). */
    public static boolean meat(ItemStack s){return !s.isEmpty()&&s.is(LowryRegistry.COOKED_MEAT.get());}
    public static int of(ItemStack s){var d=s.isEmpty()?null:s.get(DataComponents.CUSTOM_DATA);var t=d==null?null:d.copyTag();return t==null||!t.contains(OF)?-1:t.getInt(OF);}

    /** Eaten in the stay (LowryHunger.ate, which fills the gauge): own {@code AteOf} has whom it was of. */
    static void ate(CompoundTag own,ItemStack s){int who=of(s);if(six(who))own.putInt("AteOf",own.getInt("AteOf")|1<<who);var n=ofReader(s);
        // 0.4.799: and of whom, by name, for the account.
        if(n!=null){own.putInt("AteReader",1);var a=own.getCompound("AteReaders");a.putInt(n,1);own.put("AteReaders",a);}}
    /** Set down in the stay (LowryThings.toss, which cancels the drop: it is gone): own {@code RefusedOf} has whom it was of. */
    static void refused(ServerPlayer p,ItemStack s){
        int who=of(s);boolean reader=ofReader(s)!=null;if(!six(who)&&!reader)return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if(six(who))own.putInt("RefusedOf",own.getInt("RefusedOf")|1<<who);
        // The final review of part 5: a reader's piece set down is kept too (own RefusedReader).
        if(reader){own.putInt("RefusedReader",1);var n=own.getCompound("RefusedReaders");n.putInt(ofReader(s),1);own.put("RefusedReaders",n);}
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
    }

    /** The bin for the cooking: lit where it stands, or set down lit before the bins stand (day 17). */
    private static void light(ServerLevel l,UntilEvening.Run r,Meal m){
        var at=r.base.offset(BIN);if(!Chunks.here(l,at))return;var s=l.getBlockState(at);
        if(NavigationAids.isClear(s))m.placed=true;else if(!LowryBlock.is(s,LowryBlock.Kind.BIN))return;
        l.setBlock(at,LowryBlock.of(LowryBlock.Kind.BIN,Direction.NORTH,1),Block.UPDATE_CLIENTS);
    }
    /** After the cooking: a bin set down for it taken up again before day 17; from day 17 the fire keeps it as it is (LowryFire.keep). */
    private static void unlight(ServerLevel l,UntilEvening.Run r,Meal m){
        if(!m.placed||r.day>=LowryFire.BINS_ON)return;m.placed=false;
        var at=r.base.offset(BIN);if(Chunks.here(l,at)&&LowryBlock.is(l.getBlockState(at),LowryBlock.Kind.BIN))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
    }
    /** Before day 17, with no meal cooking, a bin left standing (a stay brought back mid-cooking) is taken up. */
    private static void cold(ServerLevel l,UntilEvening.Run r){
        if(r.day>=LowryFire.BINS_ON)return;var at=r.base.offset(BIN);
        if(Chunks.here(l,at)&&LowryBlock.is(l.getBlockState(at),LowryBlock.Kind.BIN))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
    }
    /** The eaters' hands put down: none of the six holds meat any longer. */
    static void clear(ServerLevel l,UntilEvening.Run r){
        for(int w=0;w<LowryBox.SIX;w++){var a=LowryPeople.find(l,r.base,w);if(a!=null&&a.getTags().contains(TAG)){a.removeTag(TAG);LowryPeople.hold(a,a.gesture());}}
    }

    /** At the dawn into day 19: Walt, dead in the night and laid in the back room, was cut there for the plates (LowryLast). */
    static void dawn(ServerLevel l,UntilEvening.Run r){
        int w=LowryPeople.WALT;
        if(r.day<UntilEvening.LAST||!LowryDeaths.gone(r,w)||(r.lies[w]&3)!=LowryScenes.WASHROOM||(r.cut>>>w&1L)!=0)return;
        var m=new Meal(w,LowryPeople.BENNY);m.ate=true;cut(l,r,m);r.used[w]=MEALS;
    }

    private static boolean seen(ServerLevel l,UntilEvening.Run r,Meal m){
        for(int w:new int[]{m.cutter,m.body}){var a=LowryPeople.find(l,r.base,w);if(a!=null&&LiteraryVignettes.watched(l,a.getEyePosition()))return true;}
        if(LiteraryVignettes.watched(l,world(r,COOK_AT).add(0,1.5,0)))return true;
        for(var p:in(r,m))if(LiteraryVignettes.watched(l,world(r,p).add(0,1.5,0)))return true;
        return false;
    }
    private static void seat(ServerLevel l,UntilEvening.Run r,int w){
        var spot=LowryPeople.spot(UntilEvening.state(r),w);if(spot!=null)LowryPeople.pose(l,r.base,w,world(r,spot.at()),spot.yaw(),spot.gesture());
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
    private static Vec3 front(LowryPeople.Spot spot){return spot.at().add(Vec3.directionFromRotation(0,spot.yaw()));}
    private static float yaw(Vec3 from,Vec3 to){return (float)Math.toDegrees(Math.atan2(-(to.x-from.x),to.z-from.z));}
    private static Vec3 world(UntilEvening.Run r,Vec3 local){return local.add(r.base.getX(),r.base.getY(),r.base.getZ());}

    /** With the stay's run: the day the camp last ate of its dead, how many afternoons each body has fed it, and a meal under way. */
    static void save(UntilEvening.Run r,CompoundTag t){
        t.putInt("MealDay",r.mealDay);t.putIntArray("Used",r.used.clone());t.putInt("Argued",r.argued);
        if(r.meal!=null)t.putIntArray("Meal",new int[]{r.meal.body,r.meal.cutter,r.meal.cut?1:0,r.meal.ate?1:0});else t.remove("Meal");
    }
    /** A stay saved before 0.4.794 has eaten nobody. A meal saved under way is done as it comes back: the body cut and the camp fed, nobody
     * there to be handed theirs (the blood with it only if it was set before). */
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.mealDay=t.contains("MealDay")?t.getInt("MealDay"):-1;var used=t.getIntArray("Used");r.argued=t.getInt("Argued")&63;
        for(int w=0;w<LowryBox.SIX;w++)r.used[w]=w<used.length?Math.max(0,Math.min(MEALS,used[w])):0;
        r.meal=null;r.mealNow=false;var v=t.getIntArray("Meal");
        if(v.length>=4&&six(v[0])&&LowryDeaths.gone(r,v[0])){
            if(v[2]==0){r.cut|=1L<<v[0];r.used[v[0]]=Math.min(MEALS,r.used[v[0]]+1);}
            if(v[3]==0)for(int w=0;w<LowryBox.SIX;w++)if(eats(r,w,v[0]))r.need[w]=Math.min(LowryHunger.MAX,r.need[w]+MEAT);
        }
    }

    // ------------------------------------------------------------------------------------------------ for tests
    /** 0.4.794, Task 6: whether Gannett's crowd have cut Ada (LowryGannett). */
    public static boolean adaCut(BlockPos b){var r=UntilEvening.run(b);return r!=null&&LowryGannett.cut(r);}
    /** The body the camp would eat today, or -1; who would cut it, or -1. */
    public static int body(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:body(r);}
    public static int cutter(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:cutter(r);}
    /** Today's meal, at once, whatever the hour, if there is a body and someone to cut it. */
    public static void now(BlockPos b){var r=UntilEvening.run(b);if(r!=null&&r.meal==null&&body(r)>=0&&cutter(r)>=0){r.mealNow=true;r.mealDay=Math.min(r.mealDay,r.day-1);}}
    /** Whether a meal is owed now or under way, to its eating's end. */
    public static boolean underWay(BlockPos b){var r=UntilEvening.run(b);return r!=null&&(r.mealNow||r.meal!=null);}
    /** How many afternoons a body has fed the camp; set it. */
    public static int used(BlockPos b,int body){var r=UntilEvening.run(b);return r==null||!six(body)?0:r.used[body];}
    public static void used(BlockPos b,int body,int n){var r=UntilEvening.run(b);if(r!=null&&six(body))r.used[body]=Math.max(0,Math.min(MEALS,n));}
    /** Whether one of the six eats of a body. */
    public static boolean eats(BlockPos b,int who,int body){var r=UntilEvening.run(b);return r!=null&&eats(r,who,body);}
    /** For tests: whether the camp argued over cutting a body. */
    public static boolean argued(BlockPos b,int body){var r=UntilEvening.run(b);return r!=null&&six(body)&&(r.argued>>>body&1)!=0;}
    /** For tests: the meal's beat, or -1 for none. */
    public static int beat(BlockPos b){var r=UntilEvening.run(b);return r==null||r.meal==null?-1:r.meal.beat;}
}
