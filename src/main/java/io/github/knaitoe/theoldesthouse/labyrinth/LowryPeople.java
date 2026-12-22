package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import java.util.function.IntPredicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.771, Until Evening, part 2 (docs/UNTIL_EVENING_0_4_771.md): the people of Lowry Transfer, on stranger phases 317 to 341. The Ashby
 * coach's six ride in with the reader; the Corliss, Sumner Falls and Gannett coaches' people are in the waiting room when they come in.
 * The driver is at the wheel on the road and asleep at it in the bay; the kiosk's clerk keeps the kiosk.
 */
public final class LowryPeople {
    private LowryPeople(){}
    public static final int FIRST=317;
    public static final int WALT=0,ODILE=1,BENNY=2,RO=3,TRAN=4,DANIEL=5,RUDD=6,DENA=7,COPE=8,GIL=9,MARNIE=10,LYLE=11,ADA=12,DRIVER=13,CLERK=14,
        CORLISS_A=15,CORLISS_B=16,CORLISS_C=17,SUMNER_A=18,SUMNER_B=19,WALKER=20,GANNETT_A=21,GANNETT_B=22,GANNETT_C=23,GANNETT_D=24,
        /** 0.4.792: the man the driver puts off the coach at the kiosk (LowryLonnie). */
        LONNIE=25,CAST=26;
    private static final String[] SKINS={"walt","odile","benny","ro","tran","daniel","rudd","dena","cope","gil","marnie","lyle","ada","driver","clerk",
        "corliss_a","corliss_b","corliss_c","sumner_a","sumner_b","walker","gannett_a","gannett_b","gannett_c","gannett_d","lonnie"};
    /** The camps, each named for the city its coach left from, and the people of none (the driver, the clerk). */
    public enum Camp{ASHBY,CORLISS,SUMNER_FALLS,GANNETT,NONE}
    private static final Camp[] CAMP={Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.CORLISS,Camp.CORLISS,Camp.CORLISS,
        Camp.SUMNER_FALLS,Camp.SUMNER_FALLS,Camp.SUMNER_FALLS,Camp.GANNETT,Camp.NONE,Camp.NONE,Camp.CORLISS,Camp.CORLISS,Camp.CORLISS,
        Camp.SUMNER_FALLS,Camp.SUMNER_FALLS,Camp.GANNETT,Camp.GANNETT,Camp.GANNETT,Camp.GANNETT,Camp.GANNETT,Camp.NONE};

    public static boolean cast(int phase){return phase>=FIRST&&phase<FIRST+CAST;}
    public static String skin(int phase){return "lowry_"+SKINS[Math.max(0,Math.min(CAST-1,phase-FIRST))];}
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&cast(a.phase());}
    public static int who(LiteraryActor a){return a.phase()-FIRST;}
    public static Camp camp(int who){return who>=0&&who<CAST?CAMP[who]:Camp.NONE;}
    /** Daniel is a small boy; Lyle is fifteen. */
    public static double size(int phase){return phase==FIRST+DANIEL?.68:phase==FIRST+LYLE?.92:1;}

    /** Their own gestures (LiteraryActor.ownGestures): hands in the lap, asleep in the chair, at a pad or a letter, holding cards;
     * standing; and at the wheel. */
    public static final int SIT=0,DOZE=1,PAD=2,CARDS=3,STAND=4,DRIVE=5;
    /** 0.4.775, the watch: down on the floor, and striking at someone there. */
    public static final int DOWN=6,STRIKE=7;
    /** 0.4.788, the camp (LowryHours): dead in the chair, slumped, where hunger or the cold left them. */
    public static final int DEAD=8;
    /**
     * 0.4.789, the camp, part 2 (client.LiteraryRenderers draws them): eating, a hand to the mouth with what they were given; shivering,
     * arms wrapped round themselves; lying on their side across two seats, too weak to sit; dead on the floor, on their back; the two who
     * carry a body, at its head and at its feet, and the body between them; dragging a body by the wrists, and the body dragged; holding
     * someone down, and held; striking with a slat; kneeling at a body to cut it; standing at the fire with something to cook; and a cut
     * body, a coat over it to the chin.
     */
    public static final int EAT=9,SHIVER=10,ACROSS=11,FLOOR=12,BEAR_HEAD=13,BEAR_FEET=14,BORNE=15,DRAG=16,DRAGGED=17,PIN=18,PINNED=19,SLAT=20,
        KNEEL=21,COOK=22,CUT=23;
    /** 0.4.791, the camp, part 3 (client.LiteraryRenderers draws them): a child carried in someone's arms, standing, the arms bent under what
     * they hold and the head bent to it (the child BORNE across the arms); and reaching after a body being carried away, leaning on, both
     * arms out at the shoulders, the hands open. */
    public static final int CRADLE=24,REACH=25;
    /** 0.4.792, the first night (LowryBedtime): asleep on the floor in front of their row, on the side, the knees drawn up and an arm under
     * the head; and asleep across their own chair's two seats, as the weak lie by day, the head down on an arm. */
    public static final int SLEEP=26,BUNK=27;
    /** These bodies cannot watch or speak. DOWN and PINNED are living people who may still plead. */
    public static boolean still(int gesture){
        return asleep(gesture)||gesture==DEAD||gesture==FLOOR||gesture==BORNE||gesture==DRAGGED||gesture==CUT;
    }
    /** Whether one in this gesture is asleep: in their chair, on the floor, or across their chairs. */
    public static boolean asleep(int gesture){return gesture==DOZE||gesture==SLEEP||gesture==BUNK;}
    /** How high a child is held in the arms, and how far out in front of the one holding it. */
    public static final double CRADLE_Y=.75,CRADLE_OUT=.35;
    /** A body carried: how far apart its two bearers walk, a full-grown body between them (LowryScenes, client.LowryPoseProof), and how
     * high it is held off the floor. The one who drags a body walks this far from it. */
    public static final double SPAN=2.2,BORNE_Y=.62,DRAG_GAP=1.45;
    /** 0.4.789: how long the six are seen eating their midday meal, in ticks. */
    public static final int EAT_FOR=100;
    /** Whether one in this gesture is off any seat they are over: on the floor, carried, carrying, kneeling or standing to a task, or
     * (0.4.792) asleep on the floor. */
    public static boolean offSeat(int gesture){return gesture>=FLOOR&&gesture<=REACH||gesture==SLEEP;}
    /** Whether one in this gesture lies on the floor on the back or face down. The borne body lies as they do, but held up between its
     * bearers; one asleep on the floor (SLEEP) lies on the side, laid by its own turn. */
    public static boolean lying(int gesture){return gesture==FLOOR||gesture==DRAGGED||gesture==PINNED||gesture==CUT||gesture==DOWN;}
    /** What one of them holds in this gesture: eating, what they were given (Daniel a candy bar, the rest crackers); striking, a slat. */
    public static ItemStack held(int who,int gesture){
        return switch(gesture){
            case EAT->new ItemStack(who==DANIEL?LowryRegistry.CANDY.get():LowryRegistry.CRACKERS.get());
            case SLAT->new ItemStack(LowryRegistry.SLAT.get());
            // 0.4.794 (LowryMeal): kneeling at a body, the box cutter; at the bin, the raw meat.
            case KNEEL->new ItemStack(LowryRegistry.BOX_CUTTER.get());
            case COOK->new ItemStack(LowryRegistry.MEAT.get());
            default->ItemStack.EMPTY;
        };
    }
    /** The sheet one of them is drawn in, in this gesture and with these marks, or null for their own: one of the six cut, their cut sheet
     * (a coat laid over them to the chin); otherwise by their marks, as {@link #dressed(int,int)}. */
    public static @Nullable String dressed(int phase,int gesture,int marks){
        if(gesture==CUT&&cast(phase)&&ashby(phase-FIRST))return skin(phase)+"_cut";
        return dressed(phase,marks);
    }
    /** One of them held in a gesture, with what that gesture holds in hand. */
    static void hold(LiteraryActor a,int gesture){
        if(a.gesture()!=gesture){a.gesture(gesture);if(still(gesture))a.silent();}
        // 0.4.794: eating the afternoon's meat, the meat in hand (LowryMeal).
        var s=gesture==EAT&&a.getTags().contains(LowryMeal.TAG)?new ItemStack(LowryRegistry.COOKED_MEAT.get()):held(who(a),gesture);
        if(!ItemStack.matches(a.getMainHandItem(),s))a.setItemInHand(InteractionHand.MAIN_HAND,s);
    }
    /** The sheet one of the Ashby six is drawn in for their marks, or null for their own (client.LiteraryRenderers). */
    public static @Nullable String dressed(int phase,int marks){
        if(!cast(phase)||!ashby(phase-FIRST))return null;
        return switch(marks&3){case 1->skin(phase)+"_thinner";case 2->skin(phase)+"_thin";default->null;};
    }
    /** 0.4.772, part 3: how thin the reader's camp has grown, kept in the actor's marks (the low two bits); only the Ashby six have it.
     * 0.4.788: by how each of them is, not by the day (LowryHours.thin): their own when well, thinner when hungry, thin below. */
    static int marks(State s,int who){return ashby(who)?(s.thin()>>>(2*who))&3:0;}
    /** The six who ride in with the reader. */
    public static boolean ashby(int who){return who>=WALT&&who<=DANIEL;}

    /**
     * Where the copy is, as far as its people go: the ride's leg; whether the busmates have gone in (B's door has opened in the bay); the
     * stay's day (0 for the board's day 1); whether the passenger who walks out on day 2 has gone; and (0.4.772) whether it is the day's
     * evening, when everyone seated in the waiting room dozes (0.4.775: or the night, which a reader on watch may see).
     */
    /** 0.4.777: {@code doors}, whether the bay doors are open on day 19 (LowryLast). 0.4.788: {@code bodies}, the dead of the reader's camp
     * whose bodies lie where they fell, a mask as {@code gone} is (LowryHours); and {@code thin}, how thin each of the six is by how they
     * are, two bits each by who. 0.4.789: {@code how}, how each of the six is (LowryCamp.state), three bits each by who, the dead as well;
     * and {@code eating}, a mask of those eating their midday meal now. {@code lies}, where each body of the six lies (LowryScenes), five bits
     * each by who: the place in the low two, the slot above; and {@code cut}, a mask of the bodies cut. */
    /** 0.4.792: {@code lonnie}, where Lonnie is in being put off the coach (LowryLonnie): his stage, and the seat he took. */
    /** 0.4.793: {@code beaten}, the six beaten down until the dawn in the low six bits and those beaten to death eight above (LowryBeat);
     * 0.4.826: and sixteen above, those of them dead since the first day. */
    public record State(LowryRide.Leg leg,boolean off,int day,boolean walked,boolean evening,long gone,boolean doors,long bodies,int thin,int how,long eating,long lies,long cut,long moved,int lonnie,int beaten,long struck){
        /** A state with nobody beaten. */
        public State(LowryRide.Leg leg,boolean off,int day,boolean walked,boolean evening,long gone,boolean doors,long bodies,int thin,int how,long eating,long lies,long cut,long moved,int lonnie){
            this(leg,off,day,walked,evening,gone,doors,bodies,thin,how,eating,lies,cut,moved,lonnie,0,0L);
        }
        /** 0.4.795: a state with nobody struck down by a reader (LowryBlows). */
        public State(LowryRide.Leg leg,boolean off,int day,boolean walked,boolean evening,long gone,boolean doors,long bodies,int thin,int how,long eating,long lies,long cut,long moved,int lonnie,int beaten){
            this(leg,off,day,walked,evening,gone,doors,bodies,thin,how,eating,lies,cut,moved,lonnie,beaten,0L);
        }
    }
    /** 0.4.789: {@code how} with all six well. */
    public static final int ALL_WELL=allWell();
    private static int allWell(){int m=0;for(int w=0;w<6;w++)m|=LowryCamp.WELL<<(3*w);return m;}
    /** Where one of them is, from the copy's base: their feet, which way they face, and how they hold themselves. */
    public record Spot(Vec3 at,float yaw,int gesture){}

    /** The Ashby six's seats on the coach, by who (x, z from the coach's origin), and the clerk's place behind the kiosk counter. */
    private static final int[][] COACH={{-2,-5},{1,-6},{2,-8},{-1,-9},{1,-10},{2,-10}};
    private static final BlockPos CLERK_AT=new BlockPos(-32,-1,-54);
    /** Day 1: where they like (chair cell x, z, and which of its two seats). Day 2: by bus, each camp at its own wall. 0.4.786 (owner:
     * "two npcs positioned oddly in whitefall vignette"): a seat is narrower than a body, so each sits in a chair cell of their own and
     * never in the seat beside someone; those who keep together are a cell apart. */
    private static final int[][] DAY1={{-4,-163,1},{-5,-163,0},{-6,-161,0},{11,-162,0},{-5,-161,0},{-4,-161,0},
        {-12,-170,0},{-12,-171,0},{-14,-170,0},{8,-176,0},{9,-176,0},{10,-174,0},{3,-174,0},null,null,
        {5,-174,0},{-9,-161,0},{13,-166,1},{-14,-164,0},{13,-164,0},{11,-167,1},{-12,-166,0},{6,-174,0},{-10,-163,0},{13,-162,1},null};
    private static final int[][] DAY2={{-12,-170,0},{-12,-167,0},{-12,-171,0},{-12,-169,0},{-12,-166,0},{-12,-165,0},
        {11,-165,0},{11,-166,0},{13,-165,0},{6,-174,0},{5,-174,0},{7,-174,0},{-7,-161,0},null,null,
        {11,-163,0},{13,-163,1},{13,-167,0},{9,-176,0},{4,-176,1},{-5,-163,0},{-6,-161,0},{-9,-163,1},{-8,-161,0},{-5,-161,1},null};
    private static int gesture(int who){return who==WALT||who==BENNY?PAD:who==RO?CARDS:SIT;}
    /** 0.4.792, the first night: how each sleeps, every evening, by who. Across their own chair's two seats (Odile, Mrs. Tran and the boy;
     * Rudd, Gil, three of Corliss's and of Gannett's, Walker); on the floor in front of their row (Benny, Dena, Cope, Marnie, Lyle, a third
     * of Corliss's, the second of Sumner Falls's, a third of Gannett's); or in their chair (Walt with his pad, Ro, Ada, the first of
     * Sumner Falls's and of Gannett's). Nobody asleep on the floor has another beside them on it. */
    private static final int[] REST={DOZE,BUNK,SLEEP,DOZE,BUNK,BUNK,BUNK,SLEEP,SLEEP,BUNK,SLEEP,SLEEP,DOZE,DOZE,DOZE,
        BUNK,BUNK,SLEEP,DOZE,SLEEP,BUNK,DOZE,BUNK,SLEEP,BUNK,DOZE};

    /** The way a chair row faces, by where it stands (LowrySite's four camps). */
    static Direction rowFacing(int x,int z){return x<=-12?Direction.EAST:x>=11?Direction.WEST:z<=-174?Direction.SOUTH:Direction.NORTH;}
    /** 0.4.772: whose chairs a row is, from day 2: the west wall Ashby's, the east wall Corliss's, the front rows Sumner Falls', the back
     * rows Gannett's. */
    static Camp chairsOf(int x,int z){return switch(rowFacing(x,z)){case EAST->Camp.ASHBY;case WEST->Camp.CORLISS;case SOUTH->Camp.SUMNER_FALLS;default->Camp.GANNETT;};}
    /** A seat in a chair row: the cell's middle, a quarter-block to one side or the other along the row. */
    static Spot seat(int[] c,int gesture){
        var f=rowFacing(c[0],c[1]);double side=c[2]==0?-.234:.234;
        boolean alongZ=f.getAxis()==Direction.Axis.X;
        var at=new Vec3(c[0]+.5+(alongZ?0:side),0,c[1]+.5+(alongZ?side:0));
        return new Spot(at,f.toYRot(),gesture);
    }

    /** Where {@code who} is in this state; null when they are not in the place. */
    public static @Nullable Spot spot(State s,int who){
        if(who<0||who>=CAST)return null;
        // 0.4.776: the dead are nowhere (LowryDeaths); 0.4.788: but one of the six dead of hunger or cold in the waiting room is left in
        // their chair until they are carried (LowryHours).
        // 0.4.789: until it is moved, to the back room's floor or out into the cut (LowryScenes), where it lies cut if it was.
        if((s.gone()>>>who&1L)!=0){
            // 0.4.795: one of the other camps' crowd a reader beat to death, on the floor in front of their chair until the dawn (LowryBlows).
            if(!ashby(who)&&(s.struck()>>>(who+LowryBlows.DEAD)&1L)!=0)return struck(s,who,FLOOR);
            // 0.4.791: Ruth, Gil and Ada slumped where they sat until they are moved, then at their places (LowryScenes).
            if(LowryScenes.scripted(who)){
                if(!s.off()||s.leg()!=LowryRide.Leg.AT_BAY||!LowryScenes.shown(who,s.day()))return null;
                if((s.moved()>>>who&1L)==0)return seat(DAY2[who],DEAD);
                // 0.4.794: Ada, cut where she lies on day 17 (LowryGannett).
                var lies=LowryScenes.restOf(who);
                return lies!=null&&(s.cut()>>>who&1L)!=0?new Spot(lies.at(),lies.yaw(),CUT):lies;
            }
            // 0.4.794: the last of Gannett's crowd, killed by Corliss in the night of day 17: on the floor where it was done, that night; cut
            // on the break room's table on day 19 (LowryGannett).
            if(who==GANNETT_D){
                if((s.bodies()>>>who&1L)==0||!s.off()||s.leg()!=LowryRide.Leg.AT_BAY)return null;
                return s.day()>=UntilEvening.LAST?LowryGannett.TABLE_BODY:s.day()==LowryLetter.ON?LowryGannett.KILLED_BODY:null;
            }
            if((s.bodies()>>>who&1L)==0||!ashby(who)||!s.off()||s.leg()!=LowryRide.Leg.AT_BAY)return null;
            int lie=(int)(s.lies()>>>(5*who)&31);
            // 0.4.793: one beaten to death, or who died beaten down, lies on the floor where they fell (LowryBeat).
            if((lie&3)==LowryScenes.SEAT&&(s.beaten()>>>who&0x101)!=0){var fell=LowryBeat.fellAt((s.beaten()>>>who&0x10000)!=0?0:1,who);return new Spot(fell.at(),fell.yaw(),FLOOR);}
            if((lie&3)==LowryScenes.SEAT)return seat(s.day()==0?DAY1[who]:DAY2[who],DEAD);
            var rest=LowryScenes.rest(lie&3,lie>>>2);
            return (s.cut()>>>who&1L)!=0?new Spot(rest.at(),rest.yaw(),CUT):rest;
        }
        if(who==CLERK)return new Spot(Vec3.atBottomCenterOf(CLERK_AT),Direction.WEST.toYRot(),STAND);
        // 0.4.792: Lonnie, on the ride to the kiosk and put off there; Benny up in the aisle while Lonnie is over the boy.
        if(who==LONNIE)return LowryLonnie.spot(s);
        if(who==BENNY){var up=LowryLonnie.benny(s);if(up!=null)return up;}
        var coach=UntilEvening.origin(s.leg().coach());
        if(who==DRIVER){
            if(s.leg()!=LowryRide.Leg.AT_BAY)return new Spot(Vec3.atBottomCenterOf(coach.offset(-2,0,-15)),Direction.NORTH.toYRot(),DRIVE);
            // 0.4.777: at the doors on day 19 he is at B's wheel again, the engine running.
            return s.day()==0||s.doors()?new Spot(Vec3.atBottomCenterOf(coach.offset(-2,0,-15)),Direction.NORTH.toYRot(),s.doors()?DRIVE:DOZE):null;
        }
        if(ashby(who)&&!s.off())return new Spot(Vec3.atBottomCenterOf(coach.offset(COACH[who][0],0,COACH[who][1])),Direction.NORTH.toYRot(),gesture(who));
        // 0.4.777: on the road out, Rudd two rows up and Lyle across the aisle from him (LowryOut), and nobody else of the waiting room.
        if(s.leg()==LowryRide.Leg.OUT)return who==RUDD||who==LYLE?new Spot(Vec3.atBottomCenterOf(coach.offset(who==RUDD?LowryOut.RUDD_SEAT:LowryOut.LYLE_SEAT)),Direction.NORTH.toYRot(),SIT):null;
        if(who==WALKER&&s.walked())return null;
        // 0.4.795: one of the other camps a reader beat down lies on the floor in front of their chair until the dawn (LowryBlows).
        if(!ashby(who)&&(s.struck()>>>who&1L)!=0)return struck(s,who,DOWN);
        // 0.4.776: from day 14 the fed camp keeps the break room (LowryStaff).
        if(s.day()>=LowryStaff.BROKEN_ON&&camp(who)==Camp.CORLISS){var in=LowryStaff.spot(who,s.evening(),s.day());if(in!=null)return in;}
        var c=s.day()==0?DAY1[who]:DAY2[who];
        // 0.4.794: the other camps eat in their seats too (LowryGannett).
        if(!ashby(who))return s.evening()?rest(c,who):seat(c,(s.eating()>>>who&1L)!=0?EAT:gesture(who));
        // 0.4.789: the six sit by how they are. The failing and the dying shiver, and cannot sleep for it; the weak lie curled across their
        // own chair's two seats by day; those with something to eat at midday eat it where they sit.
        // 0.4.793: one beaten down lies where they fell until the dawn, evening or not (LowryBeat).
        if((s.beaten()>>>who&1)!=0)return LowryBeat.fellAt(s.day(),who);
        // 0.4.795: the boy, after a blow, by his mother (LowryBlows).
        if(who==DANIEL&&(s.struck()>>>DANIEL&1L)!=0){var by=LowryBlows.hideAt(s);if(by!=null)return by;}
        int how=s.how()>>>(3*who)&7;boolean cold=how<=LowryCamp.FAILING;
        if(s.evening())return cold?seat(c,SHIVER):rest(c,who);
        if(how==LowryCamp.WEAK)return across(c);
        if((s.eating()>>>who&1L)!=0)return seat(c,EAT);
        return seat(c,cold?SHIVER:gesture(who));
    }
    /** 0.4.826: one of the other camps' people on the floor, down or dead of a reader's blows: in front of their chair, or of the couch in the
     * break room if that is where they sit (LowryStaff). */
    private static @Nullable Spot struck(State s,int who,int gesture){
        var in=LowryStaff.downAt(who,s.day(),gesture);if(in!=null)return in;
        var c=cell(s.day()==0?0:1,who);return c==null?null:LowryBlows.downAt(c,gesture);
    }
    /** 0.4.789: lying curled across both seats of a chair cell (ACROSS): the cell's middle, facing as the row faces; the renderer lays the
     * body along the row. */
    static Spot across(int[] c){return new Spot(new Vec3(c[0]+.5,0,c[1]+.5),rowFacing(c[0],c[1]).toYRot(),ACROSS);}
    /** 0.4.792: asleep for the night, as each sleeps (REST): across the chair cell's two seats as {@link #across}, on the floor in front of
     * it, along the row and facing as it faces, or in their seat. */
    static Spot rest(int[] c,int who){
        int g=who>=0&&who<REST.length?REST[who]:DOZE;var f=rowFacing(c[0],c[1]);
        return switch(g){
            case BUNK->new Spot(new Vec3(c[0]+.5,0,c[1]+.5),f.toYRot(),BUNK);
            case SLEEP->new Spot(front(c),f.toYRot(),SLEEP);
            default->seat(c,g);
        };
    }
    /** The middle of the floor cell in front of a chair cell, where its row's feet go. */
    static Vec3 front(int[] c){var f=rowFacing(c[0],c[1]);return new Vec3(c[0]+.5+f.getStepX(),0,c[1]+.5+f.getStepZ());}
    /** 0.4.792: the floor in front of one's own chair this day, in this state, or null for one without a chair in the waiting room. */
    static @Nullable Vec3 front(State s,int who){
        if(who<0||who>=CAST)return null;var c=s.day()==0?DAY1[who]:DAY2[who];return c==null?null:front(c);
    }

    /** 0.4.793: one's chair cell on day index {@code day} (x, z, and which seat), or null for one without a chair in the waiting room. */
    static @Nullable int[] cell(int day,int who){return who<0||who>=CAST?null:day==0?DAY1[who]:DAY2[who];}
    /** The one {@code who} loaded in the copy, any second one discarded. */
    public static @Nullable LiteraryActor find(ServerLevel l,BlockPos base,int who){return all(l,base)[who];}
    /** Everyone of Lowry loaded in the copy, by who, with any duplicate discarded. */
    static LiteraryActor[] all(ServerLevel l,BlockPos base){
        var by=new LiteraryActor[CAST];
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(base,UntilEvening.PLACE),LowryPeople::is)){
            int w=who(a);if(by[w]==null)by[w]=a;else a.discard();
        }
        return by;
    }
    private static boolean loaded(ServerLevel l,BlockPos at){return Chunks.here(l,at)&&l.areEntitiesLoaded(ChunkPos.asLong(at));}
    private static boolean on(LiteraryActor a,Vec3 at,float yaw){return a.position().distanceToSqr(at)<.01&&Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYRot()-yaw))<1;}
    private static void place(LiteraryActor a,Vec3 at,Spot s,int marks){
        if(a.marks()!=marks)a.marks(marks);
        a.setNoGravity(true);a.setDeltaMovement(Vec3.ZERO);a.moveTo(at.x,at.y,at.z,s.yaw(),0);a.setYBodyRot(s.yaw());a.setYHeadRot(s.yaw());hold(a,s.gesture());
    }
    /** 0.4.775 (LowryWatch): one of them set at once at {@code at}, facing {@code yaw}, holding themselves so; made there if missing. */
    static void pose(ServerLevel l,BlockPos base,int who,Vec3 at,float yaw,int gesture){
        var s=UntilEvening.people(base);if(s==null)return;var spot=new Spot(at,yaw,gesture);var a=find(l,base,who);
        if(a!=null)place(a,at,spot,marks(s,who));else if(loaded(l,BlockPos.containing(at)))create(l,who,at,spot,marks(s,who));
    }
    private static LiteraryActor create(ServerLevel l,int who,Vec3 at,Spot s,int marks){
        var a=LiteraryRegistry.ACTOR.get().create(l);a.bind(UntilEvening.PLACE,null);a.appearance(LiteraryActor.STRANGER,FIRST+who);place(a,at,s,marks);l.addFreshEntity(a);return a;
    }
    private static Vec3 world(BlockPos base,Vec3 local){return local.add(base.getX(),base.getY(),base.getZ());}

    /**
     * Everyone where the state puts them, as far as can be done unseen: someone missing is made where nobody is looking at their spot;
     * someone off their spot is moved once nobody is looking at them or at it; someone the state has no place for is let go once
     * unwatched. Anyone already on their spot is left alone, so a head turned to a reader stays turned. {@code busy} names those
     * another beat is moving (the passenger walking out).
     */
    public static void ensure(ServerLevel l,BlockPos base,State s,IntPredicate busy){
        var by=all(l,base);boolean settled=false;
        for(int who=0;who<CAST;who++){
            if(busy.test(who))continue;
            var spot=spot(s,who);var a=by[who];
            if(spot==null){if(a!=null&&!LiteraryVignettes.watched(l,a.getEyePosition()))a.discard();continue;}
            var at=world(base,spot.at());
            if(a==null){
                var cell=BlockPos.containing(at);
                if(loaded(l,cell)&&!LiteraryVignettes.watched(l,at.add(0,1.5,0)))create(l,who,at,spot,marks(s,who));
                continue;
            }
            if(on(a,at,spot.yaw())){
                hold(a,spot.gesture());
                // A look changes only unseen.
                if(a.marks()!=marks(s,who)&&!LiteraryVignettes.watched(l,a.getEyePosition()))a.marks(marks(s,who));
                continue;
            }
            // 0.4.789: one left mid-scene (a scene finished while nobody was loaded there) is set right at once, seen or not, rather than
            // left holding a body up in the air until nobody looks.
            if(!loaded(l,BlockPos.containing(at)))continue;
            if(adrift(a.gesture())||!LiteraryVignettes.watched(l,a.getEyePosition())&&!LiteraryVignettes.watched(l,at.add(0,1.5,0))){place(a,at,spot,marks(s,who));continue;}
            // 0.4.792: lying down for the night, or getting up from it, is seen: one within a step of their place is set there watched,
            // one each time round, so that the room beds down a body at a time.
            if(!settled&&lies(spot.gesture())!=lies(a.gesture())&&a.position().distanceToSqr(at)<SETTLE_NEAR*SETTLE_NEAR){place(a,at,spot,marks(s,who));settled=true;}
        }
    }
    /** 0.4.789: the poses only a scene under way holds (LowryScenes): carrying, borne, dragging, dragged; 0.4.791: carrying in the arms,
     * and reaching after. */
    /** 0.4.792: how far one lying down for the night or getting up from it may be set, watched; and whether a gesture is lying asleep. */
    static final double SETTLE_NEAR=1.6;
    private static boolean lies(int gesture){return gesture==SLEEP||gesture==BUNK;}
    static boolean adrift(int gesture){return gesture==BEAR_HEAD||gesture==BEAR_FEET||gesture==BORNE||gesture==DRAG||gesture==DRAGGED||gesture==CRADLE||gesture==REACH;}
    /** Whether one of Lowry's people is up to see or speak: not dozing, and not dead, however a body lies or is carried (the final
     * review of part 2: a body on a floor or borne is not drawn DEAD). */
    static boolean up(@Nullable UntilEvening.Run r,LiteraryActor a,int who){return !asleep(a.gesture())&&a.gesture()!=DEAD&&(r==null||!LowryDeaths.gone(r,who));}
    /**
     * The coach's passengers and its driver set at once where the state puts them: on a reader's arrival, and when the readers aboard are
     * moved from one still coach into the next in the white (UntilEvening.swap), where the passengers are moved with them. One left in
     * the coach behind is let go and made again in the new one, as the readers are moved.
     */
    public static void ride(ServerLevel l,BlockPos base,State s){
        var by=all(l,base);
        for(int who=0;who<CAST;who++){
            // 0.4.777: on the road out Rudd and Lyle ride with them.
            if(!ashby(who)&&who!=DRIVER&&who!=LONNIE&&!(s.leg()==LowryRide.Leg.OUT&&(who==RUDD||who==LYLE)))continue;
            var spot=spot(s,who);if(spot==null)continue;
            if(ashby(who)&&s.off())continue;
            var at=world(base,spot.at());var a=by[who];
            if(a!=null&&on(a,at,spot.yaw()))continue;
            if(a!=null)a.discard();
            if(loaded(l,BlockPos.containing(at)))create(l,who,at,spot,marks(s,who));
        }
    }
    /** For the sweeps (UntilEvening.settle): everyone set where the state puts them at once, made where loaded, let go where it has no
     * place for them. */
    public static void settle(ServerLevel l,BlockPos base,State s){
        var by=all(l,base);
        for(int who=0;who<CAST;who++){
            var spot=spot(s,who);var a=by[who];
            if(spot==null){if(a!=null)a.discard();continue;}
            var at=world(base,spot.at());
            if(a!=null)place(a,at,spot,marks(s,who));else if(loaded(l,BlockPos.containing(at)))create(l,who,at,spot,marks(s,who));
        }
    }
    /** Whether any of the Ashby six is still aboard a coach (from its origin's offset in the place). */
    public static boolean aboard(ServerLevel l,BlockPos base,BlockPos coach){
        var o=base.offset(coach);var by=all(l,base);
        for(int who=WALT;who<=DANIEL;who++)if(by[who]!=null&&LowryCoach.aboard(o,by[who].position()))return true;
        return false;
    }
    // ------------------------------------------------------------------------------------------------ what they say
    /** The panel keys for Rudd's offer on day 2. */
    public static final String RUDD_TALK="lowry_rudd";
    /** How often the room says something among itself, in ticks. */
    public static final int TALK_GAP=300;
    /**
     * A reader goes to one of them: asleep, they are told so and nothing is said; the driver answers by where the coach is; the clerk and
     * the crowd say a line in turn; on day 2 Rudd first holds out a candy bar and Ada first warns them; otherwise each named person says
     * their day's lines in turn, counted for each reader (own "Heard{who}D{day}").
     */
    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){
        if(!is(a))return;var b=LiteraryVignettes.base(p,UntilEvening.PLACE);var s=b==null?null:UntilEvening.people(b);if(s==null)return;
        int who=who(a);var r=UntilEvening.run(b);
        // 0.4.788: a body does not answer (LowryHours).
        // 0.4.793: a stoop to one of the six dead takes their coat (LowryPockets).
        if(r!=null&&p.isShiftKeyDown()&&LowryPockets.strip(p,a,r,own))return;
        if(r!=null&&LowryDeaths.gone(r,who)){p.displayClientMessage(Component.literal(LowryTexts.still(who)),true);return;}
        // 0.4.792: the clerk's panel at the kiosk (LowryKiosk).
        if(who==CLERK){LowryKiosk.talk(p,a,b,own);return;}
        if(who==LONNIE){LowryLonnie.talk(p,a,own);return;}
        // 0.4.793: a beating under way: standing in front of it, or joining in (LowryBeat).
        if(r!=null&&LowryBeat.hand(p,a,r,own))return;
        // 0.4.794: the argument before a body without leave is first cut (LowryMeal); Corliss taking one of the six's dead (LowryCarry).
        if(r!=null&&LowryMeal.hand(p,a,r,own))return;
        if(r!=null&&LowryCarry.hand(p,a,r,own))return;
        // 0.4.775: in the night, the beating and Ro at the box (LowryWatch).
        if(r!=null&&LowryWatch.hand(p,a,r,own))return;
        // 0.4.774: a reader stooping to a lap takes the share in it; a reader holding something of the terminal's gives it.
        if(r!=null&&p.isShiftKeyDown()&&LowryBox.takeFrom(p,a,r,own))return;
        // 0.4.793: a stoop to anyone else goes through their pockets; a coat in hand is put on one of the six (LowryPockets).
        if(r!=null&&p.isShiftKeyDown()&&LowryPockets.rob(p,a,r,own))return;
        if(r!=null&&LowryPockets.dress(p,a,r,own))return;
        if(asleep(a.gesture())){p.displayClientMessage(Component.literal(LowryTexts.ASLEEP),true);return;}
        // 0.4.777: on day 19, Benny's plate, and the plate handed on (LowryLast).
        if(r!=null&&LowryLast.hand(p,a,r,own))return;
        if(r!=null&&LowryBox.give(p,a,r,own))return;
        // 0.4.794: an empty hand on one of the six failing, from stage 3, offers to ask for their leave (LowryLeave).
        if(r!=null&&LowryLeave.ask(p,a,r,own))return;
        // 0.4.775: Sumner Falls's three offer a trade, once a day until one is made.
        if(r!=null&&LowryTrade.trade(p,a,r,own))return;
        // 0.4.776: from day 14, Rudd's table, offered once to a reader who has taken more than their share (LowryStaff).
        if(r!=null&&LowryStaff.table(p,a,r,own))return;
        if(r!=null&&LowryLetter.ask(p,a,r,own))return;
        // 0.4.775: the day the camp goes without for a reader's theft, each of the six says so to each reader, once.
        if(r!=null&&r.hungry==r.day&&ashby(who)){
            var gone=own.getCompound("Gone");var k=Integer.toString(who);
            if(gone.getInt(k)!=r.day+1){gone.putInt(k,r.day+1);own.put("Gone",gone);var line=LowryTexts.left(r,LowryTexts.GONE[who]);a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);return;}
        }
        // 0.4.778: a reader of the party who walked the cut, said once to each other reader by one of the six, living.
        if(r!=null&&ashby(who)&&!LowryDeaths.gone(r,who)){
            var went=own.getCompound("WentDown");var told=own.getCompound("ToldWent");
            for(var name:went.getAllKeys())if(!told.getBoolean(name)){told.putBoolean(name,true);own.put("ToldWent",told);var line=LowryTexts.wentDown(name);a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);return;}
        }
        int day=Math.min(s.day(),LowryTexts.DAYS-1);String key="Heard"+who+"D"+day;int heard=own.getInt(key);
        String line;
        // 0.4.792: told of Lonnie once he is up out of the back row on the road.
        if(who==DRIVER&&LowryLonnie.troubling(s))line=LowryTexts.DRIVER_LONNIE;
        else if(who==DRIVER&&s.doors()&&s.leg()==LowryRide.Leg.AT_BAY)line=LowryTexts.DRIVER_TICKET;
        else if(who==DRIVER&&s.leg()==LowryRide.Leg.AT_KIOSK&&UntilEvening.kioskOpen(b))line=LowryTexts.DRIVER_WAITING;
        // Rudd's offer and Ada's warning are day 2's only (the final review of part 3).
        else if(who==RUDD&&s.day()==1&&!own.contains("RuddDay2")){offer(p,a);return;}
        else if(who==ADA&&s.day()==1&&!own.getBoolean("AdaDay2")){own.putBoolean("AdaDay2",true);line=s.walked()?LowryTexts.ADA_GONE:LowryTexts.ADA_SACK;heard=-1;}
        // 0.4.796: everyone named, the driver and the clerk, from their own pools by the stretch and the moment (LowryWords): Gil by how he
        // came out of the beating, Mrs. Tran once the boy is gone.
        else if(LowryWords.has(who)){line=LowryWords.say(r,s,who,p,own);heard=-1;}
        else line=LowryTexts.crowd(s.day(),who,heard,LowryWords.holding(r,who,p.getUUID(),own));
        if(line.isEmpty())return;
        if(heard>=0)own.putInt(key,heard+1);
        a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
        // 0.4.775: Ro at his cards, after his line, cuts the reader for their share, once a day.
        // 0.4.797: else a dealer, after his line, offers to deal the reader in (LowryCards).
        if(r!=null&&!LowryTrade.cards(p,a,r,own,line))LowryCards.offer(p,a,r,own,line);
    }
    /** How far one of Lowry's people sees a reader, and how far off where they face; how far another reader does, and how wide. */
    static final double SEE=12,SEE_READER=16;
    static final double FACING=Math.cos(Math.toRadians(60)),VIEW=Math.cos(Math.toRadians(70));
    /**
     * 0.4.774: who sees the reader now. In the dark between days nobody does, but (0.4.775) the people in that night's doings who are up,
     * and readers on watch (LowryWatch). Otherwise the first, in cast order, of Lowry's people who is not
     * dozing, within {@link #SEE} blocks of the reader's eyes, facing within 60 degrees of them, with nothing between; and then another
     * living reader in the copy, up and within {@link #SEE_READER} blocks, with the reader within 70 degrees of where they look and nothing
     * between. Returns the person's cast index, -2 for another reader, or -1 for nobody.
     */
    public static int seenBy(ServerLevel l,BlockPos base,ServerPlayer p){return seenBy(l,base,p,null);}
    /** 0.4.799: the same, with one reader who does not count (the one being robbed, LowryReaders). */
    static int seenBy(ServerLevel l,BlockPos base,ServerPlayer p,@Nullable UUID except){
        var r=UntilEvening.run(base);boolean night=r!=null&&r.nightAt>=0;
        var eye=p.getEyePosition();var by=all(l,base);
        for(int w=0;w<CAST;w++){
            var a=by[w];if(a==null||!up(r,a,w)||night&&!LowryWatch.busy(r,w))continue;
            var from=a.getEyePosition();if(from.distanceToSqr(eye)>SEE*SEE)continue;
            double yaw=Math.toRadians(a.getYHeadRot());var to=new Vec3(eye.x-from.x,0,eye.z-from.z);
            if(to.lengthSqr()<1e-6||new Vec3(-Math.sin(yaw),0,Math.cos(yaw)).dot(to.normalize())<FACING)continue;
            if(a.hasLineOfSight(p))return w;
        }
        for(var q:UntilEvening.readers(l,base)){
            if(q==p||q.getUUID().equals(except)||!q.isAlive()||q.isSpectator()||q.isSleeping()||night&&!r.watchers.contains(q.getUUID()))continue;
            var to=eye.subtract(q.getEyePosition());if(to.lengthSqr()>SEE_READER*SEE_READER||to.lengthSqr()<1e-6)continue;
            if(q.getViewVector(1).dot(to.normalize())<VIEW)continue;
            if(q.hasLineOfSight(p))return -2;
        }
        return -1;
    }
    /** Seen or not, as a reader takes more than their share: if seen, it is recorded, and a person who saw says so to them. */
    static boolean seen(ServerPlayer p,BlockPos base,CompoundTag own){return witnessed(p,base,own,seenBy(p.serverLevel(),base,p));}
    /** A taking seen by {@code w} (a {@link #seenBy} result) is recorded, and the person who saw says so; -1 records nothing. */
    static boolean witnessed(ServerPlayer p,BlockPos base,CompoundTag own,int w){return witnessed(p,base,own,w,true);}
    /** The same, at the reader's own camp's box ({@code ours}) or another's, where the six say no more than anyone (the final review of
     * part 5). */
    static boolean witnessed(ServerPlayer p,BlockPos base,CompoundTag own,int w,boolean ours){
        if(w==-1)return false;
        own.putInt("SeenTaking",own.getInt("SeenTaking")+1);
        if(w>=0){
            var line=ours&&ashby(w)?LowryTexts.SAW[w]:LowryTexts.SAW_ANYONE;var a=find(p.serverLevel(),base,w);
            if(a!=null&&!line.isEmpty()){a.sayTo(p,LowryTexts.NAMES[w],line);a.speaks(line);}
        }
        return true;
    }
    /** Rudd on day 2: a bar from his bus's machine, held out. Taken, it is lent like everything at Lowry. */
    private static void offer(ServerPlayer p,LiteraryActor a){
        a.sayTo(p,LowryTexts.NAMES[RUDD],LowryTexts.RUDD_OFFER);a.speaks(LowryTexts.RUDD_OFFER);
        Talk.begin(p,RUDD_TALK,LowryTexts.NAMES[RUDD]);Talk.line(p,LowryTexts.NAMES[RUDD],LowryTexts.RUDD_OFFER);
        Talk.ask(p,Talk.act(LowryTexts.TAKE_IT,q->answered(q,true)),Talk.act(LowryTexts.NO_THANKS,q->answered(q,false)));
    }
    private static void answered(ServerPlayer p,boolean took){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if(own.contains("RuddDay2")){Talk.end(p);return;}
        if(took)LowryThings.lend(p,LowryThings.bought(LowryThings.Purchase.CANDY),own.getLong("LowryRun"),own);
        own.putString("RuddDay2",took?"took":"left");LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        var line=took?LowryTexts.RUDD_TOOK:LowryTexts.RUDD_LEFT;Talk.line(p,LowryTexts.NAMES[RUDD],line);Talk.end(p);
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);var a=b==null?null:find(p.serverLevel(),b,RUDD);
        if(a!=null){a.sayTo(p,LowryTexts.NAMES[RUDD],line);a.speaks(line);}
    }
    /** The driver calls the last stop as K's door opens. */
    static void call(ServerLevel l,BlockPos base){var a=find(l,base,DRIVER);if(a!=null){a.say(LowryTexts.NAMES[DRIVER],LowryTexts.DRIVER_CALL);a.speaks(LowryTexts.DRIVER_CALL);}}
    /**
     * The room talks among itself: the day's next line, from {@code from}, whose speaker is in the waiting room and whose condition holds,
     * is said once, for whoever is near enough to hear it. Returns where the next line is to be looked for.
     */
    static int room(ServerLevel l,BlockPos base,State s,int from){
        var r=UntilEvening.run(base);var lines=lines(r,s);var by=all(l,base);var waiting=LowrySite.WAITING_ROOM.move(Vec3.atLowerCornerOf(base));
        for(int i=Math.max(0,from);i<lines.length;i++){
            var said=lines[i];var a=by[said.who()];
            if(said.when().equals("here")&&s.walked()||said.when().equals("gone")&&!s.walked())continue;
            if(a==null||!waiting.contains(a.position())||!up(r,a,said.who()))continue;
            // 0.4.796: a line of LowryWords's keeps to its tags.
            if(!LowryWords.holds(said.text(),LowryWords.holding(r,said.who(),null,null)))continue;
            // 0.4.775: a line nobody is near enough to hear goes unsaid, one at a time, so the day's talk is not lost all at once.
            if(!heard(l,base,a))return i+1;
            var t=LowryWords.text(said.text());a.say(LowryTexts.NAMES[said.who()],t);a.speaks(t);return i+1;
        }
        return lines.length;
    }
    /** 0.4.776: the day's talk, with the day's death lines first (LowryDeaths). */
    static LowryTexts.Room[] lines(@Nullable UntilEvening.Run r,State s){
        // 0.4.796: the day's talk grows (LowryWords), and day 19 has its own.
        var old=LowryTexts.room(s.day());var more=LowryWords.room(s.day());var day=java.util.Arrays.copyOf(old,old.length+more.length);
        System.arraycopy(more,0,day,old.length,more.length);
        if(r==null)return day;var died=LowryDeaths.said(r);if(died.length==0)return day;
        var out=java.util.Arrays.copyOf(died,died.length+day.length);System.arraycopy(day,0,out,died.length,day.length);return out;
    }
    /** How near a reader must be to hear one of them speak (the cast standard, gametest.CastConduct.EARSHOT). */
    static final double EARSHOT=24;
    /** 0.4.775: whether a reader in the copy, up and about, is near enough to hear {@code a}. */
    static boolean heard(ServerLevel l,BlockPos base,LiteraryActor a){
        for(var p:UntilEvening.readers(l,base))if(p.isAlive()&&!p.isSpectator()&&p.distanceTo(a)<=EARSHOT)return true;
        return false;
    }
    // ------------------------------------------------------------------------------------------------ the passenger who walks out
    /** Their way out, from the copy's base: out of their chair, across to the aisle, up it to the front leaf, through, down the cut, and round
     * its bend, out of sight of the leaf. */
    private static final Vec3[] WALK={new Vec3(-4.73,0,-164.3),new Vec3(.5,0,-166),new Vec3(.5,0,-178.4),new Vec3(.5,0,-181.6),new Vec3(.5,0,-195.5),new Vec3(-3.5,0,-195.5)};
    /** How long into day 2 they get up, how fast they walk, and how long they are given before they are let go anyway, unseen. */
    static final int WALK_AFTER=600,WALK_LONGEST=2400;static final double PACE=.11;
    /** Where a reader would be shut out by the leaves: in their doorway or out in the cut. */
    private static net.minecraft.world.phys.AABB outside(BlockPos b){return new net.minecraft.world.phys.AABB(b.getX()-25,b.getY()-1,b.getZ()-197,b.getX()+1,b.getY()+4,b.getZ()-179);}
    /**
     * Half a minute into day 2, one of the Gannett bus stands and walks out down the cut, seen by whoever looks. The front leaves open for
     * them and shut behind them, unless a reader is in the way or out in the cut, when the leaves wait. Round the bend, once nobody can
     * see them, they are gone, and the stay keeps that they went (true when that has just happened, for the caller to save). 0.4.826: one
     * beaten down until the dawn does not get up to go; they are gone by it (UntilEvening.dawn).
     */
    static boolean walker(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.day<1)return false;
        var b=r.base;var out=outside(b);boolean open=LowryBlock.stage(l.getBlockState(b.offset(LowrySite.FRONT_LEAF)))==1;
        // 0.4.789: while a scene holds the leaves (LowryScenes), they are its: held open as if a reader stood in them, and, owed shut after
        // it, left for it to shut.
        boolean held=LowryScenes.leavesHeld(r,open)||in.stream().anyMatch(p->out.intersects(p.getBoundingBox()));
        // Once they have gone, the leaves open for a reader in their doorway or out in the cut, so nobody is ever shut out there (one who
        // logged out in the cut comes back to them), and shut as soon as no reader is out there.
        if(r.walked){if(open!=held)LowrySite.frontLeaves(l,b,held,true);return false;}
        var a=find(l,b,WALKER);
        if(r.walk<0){if(a==null||r.now-r.dayStart<WALK_AFTER||LowryBeat.down(r,WALKER))return false;r.walk=0;r.walkStart=r.now;a.gesture(STAND);}
        boolean near=a!=null&&Math.abs(a.getX()-b.getX()-.5)<2&&a.getZ()-b.getZ()<-177&&a.getZ()-b.getZ()>-182.5;
        LowrySite.frontLeaves(l,b,near||held,true);
        if(a==null)return false;
        if(r.walk<WALK.length){if(SceneFootpaths.walk(a,world(b,WALK[r.walk]),PACE))r.walk++;if(r.now-r.walkStart<WALK_LONGEST)return false;}
        if(LiteraryVignettes.watched(l,a.getEyePosition()))return false;
        a.discard();r.walked=true;r.walk=-1;
        return true;
    }

    /** A copy let go: everyone of Lowry loaded in it is gone with it. Anyone in an unloaded part is found and set right, or let go, by
     * {@link #ensure} when it loads. */
    public static void clear(ServerLevel l,BlockPos base){for(var a:l.getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(base,UntilEvening.PLACE),LowryPeople::is))a.discard();}
}
