package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.789, Until Evening, the camp, part 2 (docs/design/plans/2026-12-07-until-evening-the-camp-part-2.md): where the camp's bodies
 * lie. One of the six dead of hunger or cold stays in their seat until they are moved: to the north washroom, the back room, where they
 * lie on the floor, or out of the front door into the cut through the drift. Each place has its slots, taken in order, the lowest free
 * first. A body may also be cut, and is then drawn cut where it lies.
 * <p>
 * The scenes that move a body: two of the six carry it between them, or one drags it along the floor. Scenes wait in a queue on the
 * run; one starts once none of its people is in an earlier one. If any reader in the copy can see one of its people or its way, it is
 * played out beat by beat: the bearers gather at the body, lift it, carry it (a door opened as they reach it), set it down in its place
 * and walk back to their seats, the door shut behind them once its doorway is clear. Unseen, its outcome simply happens. The night
 * finishes every scene at once, and so does a copy brought back from memory.
 * <p>
 * Blood: set on a floor, fresh; dried by the next dawn; taken up when the copy is put back for the next party.
 */
public final class LowryScenes {
    private LowryScenes(){}
    /** Where a body lies: in its seat, on the back room's floor, out in the cut. 0.4.791: and two places only the other camps' dead go
     * to: the break room's floor, behind the staff door, and Gannett's corner. */
    public static final int SEAT=0,WASHROOM=1,OUT=2,BREAK=3,CORNER=4;

    /** 0.4.791: the other camps' dead the story keeps and carries: Ruth (Gannett's), Gil (Sumner Falls') and Ada (Gannett's). */
    static boolean scripted(int who){return who==LowryPeople.GANNETT_B||who==LowryPeople.GIL||who==LowryPeople.ADA;}
    /** Where one of them goes: Ruth out to the cut, Gil through the staff door to the break room, Ada to her camp's corner. */
    static int placeOf(int who){return who==LowryPeople.GANNETT_B?OUT:who==LowryPeople.GIL?BREAK:who==LowryPeople.ADA?CORNER:SEAT;}
    /** One of them's place, from the copy's base, lying on their back, their head away from the way they face: Ruth round the bend in the
     * cut past the six's last place, her head to the west; Gil along the break room's floor by the lockers; Ada in the corner behind
     * Gannett's rows, her head to the wall. Null for anyone else. */
    public static @javax.annotation.Nullable LowryPeople.Spot restOf(int who){
        if(who==LowryPeople.GANNETT_B)return new LowryPeople.Spot(new Vec3(-5.5,0,-195.5),Direction.EAST.toYRot(),LowryPeople.FLOOR);
        if(who==LowryPeople.GIL)return new LowryPeople.Spot(new Vec3(-23.5,0,-167.5),Direction.EAST.toYRot(),LowryPeople.FLOOR);
        if(who==LowryPeople.ADA)return new LowryPeople.Spot(new Vec3(-13.5,0,-159.5),Direction.EAST.toYRot(),LowryPeople.FLOOR);
        return null;
    }
    /** Whether one of the other camps' dead is shown: from their death, at the bay, until day 19, which shows only Ruth. */
    static boolean shown(int who,int day){return scripted(who)&&day>=1&&(who==LowryPeople.GANNETT_B||day<UntilEvening.LAST);}
    static boolean moved(UntilEvening.Run r,int who){return who>=0&&who<64&&(r.moved>>>who&1L)!=0;}
    /** 0.4.791: the way from one of the other camps' dead's seat, before their place. Ruth: along the gap between Gannett's rows to the
     * middle aisle, then out as the six go. Gil: round the north end of Ashby's rows (they stand between the room and the staff door),
     * down the wall to the door, and through it. Ada: along the gap to the corner. */
    private static void scriptedWay(Scene s){
        switch(s.body){
            case LowryPeople.GANNETT_B->{point(s,-1.5,-161.5,0);point(s,.5,-178.5,0);point(s,.5,-181.5,LEAVES);point(s,.5,LowrySite.CUT_END.getZ()+.5,0);}
            case LowryPeople.GIL->{point(s,-10.5,-172.5,0);point(s,-14.5,-172.5,0);point(s,-14.5,-166.5,0);point(s,-15.5,-166.5,0);point(s,-17.5,-166.5,0);}
            case LowryPeople.ADA->point(s,-11.5,-161.5,0);
            default->{}
        }
    }
    /** A scene's beats, in order (DOOR comes between legs of CARRY), and how long a leg may run before its people are set at its end. */
    public static final int GATHER=0,LIFT=1,CARRY=2,DOOR=3,SET_DOWN=4,BACK=5,DONE=6,LEG_LONGEST=400;
    /** How long the lift and a door take, in ticks; how fast a body is carried and dragged, in blocks a tick. */
    static final int LIFT_FOR=20,DOOR_FOR=10;static final double CARRY_PACE=.09,DRAG_PACE=.06;
    /** The doors a way goes through: the back room's, and the front leaves. */
    static final int BACK_DOOR=1,LEAVES=2;
    /** 0.4.791: CRADLE, a child carried in one person's arms. */
    public enum Kind{CARRY,DRAG,CRADLE}
    /** One scene: the body, who carries it (by its head and by its feet), drags it or holds it in their arms ({@code head}, {@code feet}
     * -1), and where to. */
    static final class Scene {
        final Kind kind;final int body,head,feet,to;
        int beat=-1,at,opened;long legAt,doorAt;
        final List<Vec3> way=new ArrayList<>(),trail=new ArrayList<>();final List<Integer> doors=new ArrayList<>();
        Vec3 from,lift,dir,headAt,feetAt;LowryPeople.Spot rest;final boolean[] back=new boolean[4];
        /** 0.4.791: those who follow the body, reaching after it, as far as their stops (LowryScenes.stopsOf), and then go home. */
        int[] followers=new int[0];
        Scene(Kind kind,int body,int head,int feet,int to){this.kind=kind;this.body=body;this.head=head;this.feet=feet;this.to=to;}
        int[] people(){var b=bearers();var out=new int[1+b.length+followers.length];out[0]=body;System.arraycopy(b,0,out,1,b.length);System.arraycopy(followers,0,out,1+b.length,followers.length);return out;}
        int[] bearers(){return feet<0?new int[]{head}:new int[]{feet,head};}
        /** Everyone of the scene who goes home after it: the bearers, then the followers. */
        int[] home(){var b=bearers();var out=Arrays.copyOf(b,b.length+followers.length);System.arraycopy(followers,0,out,b.length,followers.length);return out;}
        /** Who walks the way first: the one at the feet, who leads, or the one dragging. */
        int leader(){return feet<0?head:feet;}
    }

    /** Queues two of Lowry's people carrying a body from its seat to its place (0.4.791, owner: anyone able may carry anyone's dead); false
     * if anyone named is not of the cast, the body is not a body, a bearer is dead or dying, or the body has already been laid somewhere. */
    public static boolean carry(BlockPos b,int body,int head,int feet,int to){var r=UntilEvening.run(b);return r!=null&&queue(r,new Scene(Kind.CARRY,body,head,feet,to));}
    /** Queues one of Lowry's people dragging a body to its place; false as for {@link #carry}. */
    public static boolean drag(BlockPos b,int body,int by,int to){var r=UntilEvening.run(b);return r!=null&&queue(r,new Scene(Kind.DRAG,body,by,-1,to));}
    /** 0.4.791: queues one of the six carrying the boy in their arms to where he is laid; false as for {@link #carry}, and for any body but
     * the boy's. */
    public static boolean cradle(BlockPos b,int body,int by,int to){var r=UntilEvening.run(b);return r!=null&&queue(r,new Scene(Kind.CRADLE,body,by,-1,to));}
    /** For tests: how many scenes are queued or under way; the first's beat (-1 for none, or not yet begun); how many are under way. */
    public static int scenes(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.scenes.size();}
    public static int beat(BlockPos b){var r=UntilEvening.run(b);return r==null||r.scenes.isEmpty()?-1:r.scenes.get(0).beat;}
    public static int started(BlockPos b){var r=UntilEvening.run(b);if(r==null)return -1;int n=0;for(var s:r.scenes)if(s.beat>=0)n++;return n;}
    /** 0.4.794: whether one of the six's body is being taken to the break room by Corliss, the scene queued or under way, and {@code w} one
     * of those carrying it. */
    static boolean claiming(UntilEvening.Run r,int w){for(var s:r.scenes)if(six(s.body)&&s.to==BREAK&&(s.head==w||s.feet==w))return true;return false;}
    /** 0.4.791, for tests: whether one of the other camps' dead has been moved to their place. */
    public static boolean moved(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&moved(r,who);}
    /** 0.4.791, for tests: one of the six's places for a body. */
    public static LowryPeople.Spot restAt(int where,int slot){return rest(where,slot);}
    /** 0.4.791, for tests: the {@code i}th scene queued or under way, as {kind, body, head, feet, to, beat}; empty if there is none. */
    public static int[] scene(BlockPos b,int i){var r=UntilEvening.run(b);if(r==null||i<0||i>=r.scenes.size())return new int[0];var s=r.scenes.get(i);return new int[]{s.kind.ordinal(),s.body,s.head,s.feet,s.to,s.beat};}

    private static boolean six(int w){return w>=0&&w<LowryBox.SIX;}
    private static boolean able(UntilEvening.Run r,int w){return w>=0&&w<LowryPeople.CAST&&!LowryDeaths.gone(r,w)&&!r.dying.containsKey(w)&&!LowryBeat.down(r,w);}
    /** Whether a scene may be queued, or begin: its body a body still in its seat, its bearers able and each named once. A body laid in the
     * back room or out in the cut is not moved again (the final review of part 2): no way out of either is walked. */
    private static boolean valid(UntilEvening.Run r,Scene s){
        // 0.4.791: one of the other camps' dead, shown and not yet moved, to their own place.
        if(scripted(s.body)){if(!laid(r,s)||moved(r,s.body)||!shown(s.body,r.day))return false;}
        else if(!laid(r,s)||(r.lies[s.body]&3)!=SEAT)return false;
        if(s.head==s.body||s.kind==Kind.CARRY&&(s.feet==s.body||s.feet==s.head))return false;
        // Only a child is held in the arms.
        if(s.kind==Kind.CRADLE&&s.body!=LowryPeople.DANIEL)return false;
        // 0.4.791 (owner): anyone able may carry anyone's dead; a camp that overpowers another can take its dead.
        return bearersAble(r,s);
    }
    /** Whether a scene's body is a body and its place one a body goes to: all a scene under way needs to be finished. */
    private static boolean laid(UntilEvening.Run r,Scene s){
        if(scripted(s.body))return LowryDeaths.gone(r,s.body)&&s.to==placeOf(s.body);
        // 0.4.794, part 5: or the break room, Corliss's claim (LowryCarry).
        return six(s.body)&&LowryDeaths.gone(r,s.body)&&r.bodies.contains(s.body)&&(s.to==WASHROOM||s.to==OUT||s.to==BREAK);
    }
    private static boolean bearersAble(UntilEvening.Run r,Scene s){for(int w:s.bearers())if(!able(r,w))return false;return true;}
    private static boolean queue(UntilEvening.Run r,Scene s){
        if(!valid(r,s))return false;r.scenes.add(s);
        // 0.4.799: who carried each of the six, for the account (LowryAccount); the last scene queued for a body is the one that moved it.
        // Part 10's review: and each of the other camps' dead the story keeps, whose bearers are not always their own people.
        if(six(s.body)||scripted(s.body))r.carriedBy.put(s.body,new int[]{s.kind.ordinal(),s.head,s.feet});
        return true;
    }
    /** 0.4.791 (LowryCarry): a scene queued on the run; false as for {@link #carry}. */
    static boolean queue(UntilEvening.Run r,Kind kind,int body,int head,int feet,int to){return queue(r,kind,body,head,feet,to,new int[0]);}
    /** 0.4.791: a scene queued with those who follow the body, each able and with a stop to keep to (at most two). */
    static boolean queue(UntilEvening.Run r,Kind kind,int body,int head,int feet,int to,int[] followers){
        var s=new Scene(kind,body,head,kind==Kind.CARRY?feet:-1,to);s.followers=followersFor(r,s,followers);return queue(r,s);
    }
    private static int[] followersFor(UntilEvening.Run r,Scene s,int[] want){
        int stops=stopsOf(s.body).length;var out=new ArrayList<Integer>();
        for(int w:want)if(out.size()<Math.min(2,stops)&&able(r,w)&&w!=s.body&&w!=s.head&&w!=s.feet&&!out.contains(w))out.add(w);
        return out.stream().mapToInt(Integer::intValue).toArray();
    }
    /** 0.4.791: where those following a body stop, nearest the door first: Gil's people, short of the staff door. */
    static Vec3[] stopsOf(int body){return body==LowryPeople.GIL?new Vec3[]{new Vec3(-14.5,0,-168.2),new Vec3(-14.5,0,-169.4)}:new Vec3[0];}
    /** 0.4.791: whether any scene is queued or under way; the camp does not bed down while one is (UntilEvening.days). */
    static boolean underWay(UntilEvening.Run r){return !r.scenes.isEmpty();}
    /** 0.4.791: whether a scene is queued or under way for this body. */
    static boolean queued(UntilEvening.Run r,int body){for(var s:r.scenes)if(s.body==body)return true;return false;}
    /** Whether one of Lowry's people is in a scene under way, and left alone by LowryPeople.ensure until it is done. */
    static boolean busy(UntilEvening.Run r,int who){for(var s:r.scenes)if(s.beat>=0)for(int w:s.people())if(w==who)return true;return false;}

    /** Each tick of the waking day: every scene whose people are free begins, played out if seen and otherwise done at once, and every
     * scene under way goes on; then any door owed shut is shut once its doorway is clear. At night, every scene is finished. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.scenes.isEmpty()&&r.nightAt>=0)finish(l,r);
        boolean changed=false;var claimed=new HashSet<Integer>();
        for(var it=r.scenes.iterator();it.hasNext();){
            var s=it.next();boolean free=true;
            // 0.4.793: nor does one begin while any of its people is in a beating under way (LowryBeat).
            // 0.4.794: nor while one of them is at the afternoon meal (LowryMeal).
            for(int w:s.people())if(claimed.contains(w)||s.beat<0&&(LowryBeat.busy(r,w)||LowryMeal.busy(r,w)))free=false;
            for(int w:s.people())claimed.add(w);
            if(!free)continue;
            // A bearer dead or dying under way: the scene ends at once, the body where it was going, the bearers where they belong.
            if(s.beat>=0&&!bearersAble(r,s)){end(l,r,s);it.remove();changed=true;continue;}
            if(s.beat<0){
                if(!valid(r,s)){it.remove();changed=true;continue;}
                plan(r,s);
                if(!seen(l,r,s)){outcome(l,r,s,false);it.remove();changed=true;continue;}
                s.beat=GATHER;s.legAt=r.now;changed=true;
            }
            if(play(l,r,s)){it.remove();changed=true;}
            else keep(l,r,s);
        }
        shut(l,r);
        if(changed)UntilEvening.save(l,r);
    }
    /** As the night comes: every scene's outcome at once, the bearers of any under way in their seats, and the doors shut. A scene under
     * way is finished whatever has become of its bearers; one only queued is done if it still may be. */
    static void finish(ServerLevel l,UntilEvening.Run r){
        if(r.scenes.isEmpty()&&r.shut==0)return;
        for(var s:List.copyOf(r.scenes)){
            if(s.beat>=0)end(l,r,s);
            else if(valid(r,s)){plan(r,s);outcome(l,r,s,false);}
        }
        r.scenes.clear();
        if((r.shut&BACK_DOOR)!=0)LowrySite.washroomDoor(l,r.base,false);
        if((r.shut&LEAVES)!=0)LowrySite.frontLeaves(l,r.base,false,true);
        r.shut=0;UntilEvening.save(l,r);
    }

    /** The scene's way and places: where the body is lifted, which way it faces, each bearer's place at it, the way to its rest. */
    private static void plan(UntilEvening.Run r,Scene s){
        var from=LowryPeople.spot(UntilEvening.state(r),s.body);
        boolean scripted=scripted(s.body);
        s.rest=scripted?restOf(s.body):rest(s.to,slot(r,s.body,s.to));
        s.way.clear();s.doors.clear();
        // 0.4.826: one killed on the first day may lie in the gap between the two rows by the bay (LowryBeat.fellAt): along it first, not over
        // the chairs.
        if(from!=null&&from.gesture()==LowryPeople.FLOOR&&from.at().x<-3&&from.at().z>-162&&from.at().z<-161)point(s,-1.5,-161.5,0);
        if(scripted)scriptedWay(s);
        else if(s.to==WASHROOM){point(s,15,-162.5,0);point(s,17.5,-162.5,BACK_DOOR);}
        // 0.4.794: Corliss's claim goes the way they take Gil, along the camp's south end and through the staff door.
        else if(s.to==BREAK){point(s,-10.5,-172.5,0);point(s,-14.5,-172.5,0);point(s,-14.5,-166.5,0);point(s,-15.5,-166.5,0);point(s,-17.5,-166.5,0);}
        else{point(s,.5,-178.5,0);point(s,.5,-181.5,LEAVES);if(s.rest.at().x<LowrySite.FRONT_LEAF.getX())point(s,.5,LowrySite.CUT_END.getZ()+.5,0);}
        s.way.add(s.rest.at());s.doors.add(0);
        // From a seat, the body is lifted out of it into the aisle, far enough out that the one at its head stands clear of the chairs;
        // from a floor, where it lies.
        var seat=from;s.from=seat==null?null:seat.at();
        // 0.4.791: Gannett's back row has its front row two steps ahead: their dead are lifted into the gap between.
        double ahead=s.body==LowryPeople.GANNETT_B||s.body==LowryPeople.ADA?1:2;
        if(seat!=null&&seat.gesture()==LowryPeople.DEAD)s.lift=seat.at().add(Vec3.directionFromRotation(0,seat.yaw()).scale(ahead));
        else s.lift=seat==null?s.way.get(0):seat.at();
        var d=s.way.get(0).subtract(s.lift);d=new Vec3(d.x,0,d.z);
        s.dir=d.lengthSqr()<.01?Vec3.directionFromRotation(0,seat==null?0:seat.yaw()):d.normalize();
        double reach=s.kind==Kind.CARRY?LowryPeople.SPAN/2:LowryPeople.DRAG_GAP;
        s.feetAt=s.lift.add(s.dir.scale(reach));s.headAt=s.kind==Kind.CARRY?s.lift.subtract(s.dir.scale(reach)):s.feetAt;
        // A child in the arms: the one holding him stands just behind where he is lifted, facing the way.
        if(s.kind==Kind.CRADLE){s.feetAt=s.lift.subtract(s.dir.scale(LowryPeople.CRADLE_OUT));s.headAt=s.feetAt;}
    }
    private static void point(Scene s,double x,double z,int door){s.way.add(new Vec3(x,0,z));s.doors.add(door);}
    /** The slot a body laid at {@code where} would have: the lowest free there. */
    private static int slot(UntilEvening.Run r,int who,int where){
        int used=0;for(int o=0;o<LowryBox.SIX;o++)if(o!=who&&r.bodies.contains(o)&&(r.lies[o]&3)==where)used|=1<<(r.lies[o]>>>2&7);
        int slot=0;while(slot<SLOTS-1&&(used>>>slot&1)!=0)slot++;return slot;
    }
    private static Vec3 world(UntilEvening.Run r,Vec3 local){return local.add(r.base.getX(),r.base.getY(),r.base.getZ());}
    /** Whether any reader can see one of the scene's people, the body's way or where it goes. */
    private static boolean seen(ServerLevel l,UntilEvening.Run r,Scene s){
        for(int w:s.people()){var a=LowryPeople.find(l,r.base,w);if(a!=null&&LiteraryVignettes.watched(l,a.getEyePosition()))return true;}
        if(LiteraryVignettes.watched(l,world(r,s.lift).add(0,1.5,0)))return true;
        for(var p:s.way)if(LiteraryVignettes.watched(l,world(r,p).add(0,1.5,0)))return true;
        return false;
    }
    private static float yaw(Vec3 d){return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
    private static void set(LiteraryActor a,Vec3 at,float yaw,int gesture){
        a.setNoGravity(true);a.setDeltaMovement(Vec3.ZERO);a.moveTo(at.x,at.y,at.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);LowryPeople.hold(a,gesture);
    }
    /** The body at its rest, and, if they were moved, the bearers in their seats; where it lies is recorded. */
    private static void outcome(ServerLevel l,UntilEvening.Run r,Scene s,boolean begun){
        if(scripted(s.body)){
            r.moved|=1L<<s.body;var rest=restOf(s.body);
            LowryPeople.pose(l,r.base,s.body,world(r,rest.at()),rest.yaw(),LowryPeople.FLOOR);
            if(begun)for(int w:s.home())seat(l,r,w);
            return;
        }
        if((r.lies[s.body]&3)!=s.to)lay(r,s.body,s.to);
        var rest=rest(s.to,r.lies[s.body]>>>2&7);
        LowryPeople.pose(l,r.base,s.body,world(r,rest.at()),rest.yaw(),(r.cut>>>s.body&1L)!=0?LowryPeople.CUT:LowryPeople.FLOOR);
        if(begun)for(int w:s.home())seat(l,r,w);
    }
    /** A scene under way ended at once: its body laid where it was going, every bearer where the state puts them (a seat, or where the
     * dead sit), and the doors it opened owed shut. */
    private static void end(ServerLevel l,UntilEvening.Run r,Scene s){
        if(laid(r,s)){if(s.rest==null)plan(r,s);outcome(l,r,s,true);}else for(int w:s.home())seat(l,r,w);
        r.shut|=s.opened;
    }
    private static void seat(ServerLevel l,UntilEvening.Run r,int w){
        var spot=LowryPeople.spot(UntilEvening.state(r),w);if(spot!=null)LowryPeople.pose(l,r.base,w,world(r,spot.at()),spot.yaw(),spot.gesture());
    }
    /** Where a bearer walks to before sitting down: a step in front of their seat. */
    private static Vec3 front(LowryPeople.Spot spot){return spot.at().add(Vec3.directionFromRotation(0,spot.yaw()));}

    /** One tick of a scene under way; true once it is done. */
    private static boolean play(ServerLevel l,UntilEvening.Run r,Scene s){
        if(s.beat>=LIFT&&s.beat<BACK)follow(l,r,s);
        switch(s.beat){
            case GATHER->{
                boolean done=true;int[] who=s.bearers();
                for(int i=0;i<who.length;i++){
                    var a=LowryPeople.find(l,r.base,who[i]);if(a==null)continue;var to=world(r,i==0?s.feetAt:s.headAt);
                    LowryPeople.hold(a,LowryPeople.STAND);
                    if(r.now-s.legAt>=LEG_LONGEST)set(a,to,a.getYRot(),LowryPeople.STAND);
                    else if(!SceneFootpaths.walk(a,to,LowryPeople.PACE))done=false;
                }
                if(done){lift(l,r,s);s.beat=LIFT;s.legAt=r.now;}
            }
            case LIFT->{
                // The body comes up out of its seat (or off the floor) to where they hold it, over the lift.
                var a=LowryPeople.find(l,r.base,s.body);double k=Math.min(1,(r.now-s.legAt)/(double)LIFT_FOR);
                if(a!=null&&s.from!=null){
                    var to=s.kind==Kind.CARRY?s.lift.add(0,LowryPeople.BORNE_Y,0):s.kind==Kind.CRADLE?s.lift.add(0,LowryPeople.CRADLE_Y,0):s.lift;var at=s.from.lerp(to,k);
                    float facing=s.kind==Kind.CARRY?yaw(s.dir):s.kind==Kind.CRADLE?yaw(s.dir)+90:yaw(s.dir.reverse());
                    set(a,world(r,at),facing,s.kind==Kind.DRAG?LowryPeople.DRAGGED:LowryPeople.BORNE);}
                if(k>=1){s.beat=CARRY;s.at=0;s.legAt=r.now;}
            }
            case CARRY->carry(l,r,s);
            case DOOR->{if(r.now-s.doorAt>=DOOR_FOR)s.beat=CARRY;}
            case SET_DOWN->{
                LowryPeople.Spot rest;boolean cut=false;
                // 0.4.791: one of the other camps' dead at their own place.
                if(scripted(s.body)){r.moved|=1L<<s.body;rest=restOf(s.body);}
                else{lay(r,s.body,s.to);rest=rest(s.to,r.lies[s.body]>>>2&7);cut=(r.cut>>>s.body&1L)!=0;}
                var a=LowryPeople.find(l,r.base,s.body);
                if(a!=null)set(a,world(r,rest.at()),rest.yaw(),cut?LowryPeople.CUT:LowryPeople.FLOOR);
                for(int w:s.bearers()){var b=LowryPeople.find(l,r.base,w);if(b!=null)LowryPeople.hold(b,LowryPeople.STAND);}
                r.shut|=s.opened;s.beat=BACK;s.legAt=r.now;
            }
            case BACK->{
                int[] who=s.home();boolean done=true;var state=UntilEvening.state(r);
                for(int i=0;i<who.length;i++){
                    if(s.back[i])continue;var a=LowryPeople.find(l,r.base,who[i]);var spot=LowryPeople.spot(state,who[i]);
                    if(a==null||spot==null){s.back[i]=true;continue;}
                    if(r.now-s.legAt>=LEG_LONGEST||SceneFootpaths.walk(a,world(r,front(spot)),LowryPeople.PACE)){seat(l,r,who[i]);s.back[i]=true;}
                    else{LowryPeople.hold(a,LowryPeople.STAND);done=false;}
                }
                if(done)s.beat=DONE;
            }
            default->{}
        }
        return s.beat>=DONE;
    }
    /** 0.4.791: those following the body walk after it, reaching, a step apart behind the last of its bearers, until the place it goes to
     * is nearer than their stop; then they stand at their stop, reaching after it. */
    private static void follow(ServerLevel l,UntilEvening.Run r,Scene s){
        var stops=stopsOf(s.body);if(s.rest==null)return;var rest=world(r,s.rest.at());
        for(int i=0;i<s.followers.length&&i<stops.length;i++){
            var a=LowryPeople.find(l,r.base,s.followers[i]);if(a==null||!able(r,s.followers[i]))continue;
            var stop=world(r,stops[i]);
            double gap=(s.kind==Kind.CARRY?LowryPeople.SPAN:LowryPeople.DRAG_GAP)+1+i;
            var behind=s.trail.isEmpty()?stop:back(s.trail,gap);
            var to=behind.distanceToSqr(rest)<=stop.distanceToSqr(rest)?stop:behind;
            if(a.position().distanceToSqr(to)>.04)SceneFootpaths.walk(a,to,LowryPeople.PACE);
            else{var d=rest.subtract(a.position());set(a,a.position(),yaw(new Vec3(d.x,0,d.z)),LowryPeople.REACH);}
            LowryPeople.hold(a,LowryPeople.REACH);
        }
    }
    /** The lift: the bearers at their ends, the body raised between them (or on the floor at the feet of the one dragging it). */
    private static void lift(ServerLevel l,UntilEvening.Run r,Scene s){
        var body=LowryPeople.find(l,r.base,s.body);float way=yaw(s.dir);
        s.trail.clear();
        if(s.kind==Kind.CARRY){
            var f=LowryPeople.find(l,r.base,s.feet);var h=LowryPeople.find(l,r.base,s.head);
            if(f!=null)set(f,world(r,s.feetAt),way,LowryPeople.BEAR_FEET);
            if(h!=null)set(h,world(r,s.headAt),way,LowryPeople.BEAR_HEAD);
            if(body!=null&&s.from==null)set(body,world(r,s.lift).add(0,LowryPeople.BORNE_Y,0),way,LowryPeople.BORNE);
            s.trail.add(world(r,s.headAt));s.trail.add(world(r,s.lift));s.trail.add(world(r,s.feetAt));
        }else if(s.kind==Kind.CRADLE){
            var by=LowryPeople.find(l,r.base,s.head);
            if(by!=null)set(by,world(r,s.feetAt),way,LowryPeople.CRADLE);
            if(body!=null&&s.from==null)set(body,world(r,s.lift).add(0,LowryPeople.CRADLE_Y,0),way+90,LowryPeople.BORNE);
            s.trail.add(world(r,s.feetAt));
        }else{
            var by=LowryPeople.find(l,r.base,s.head);float back=yaw(s.dir.reverse());
            if(by!=null)set(by,world(r,s.feetAt),back,LowryPeople.DRAG);
            if(body!=null&&s.from==null)set(body,world(r,s.lift),back,LowryPeople.DRAGGED);
            s.trail.add(world(r,s.lift));s.trail.add(world(r,s.feetAt));
        }
    }
    /** One tick of the carrying: the leader along the way, a door opened as they reach it, the rest following along their track. */
    private static void carry(ServerLevel l,UntilEvening.Run r,Scene s){
        var lead=LowryPeople.find(l,r.base,s.leader());
        if(lead==null||s.at>=s.way.size()){s.beat=SET_DOWN;return;}
        int door=s.doors.get(s.at);
        if(door!=0&&(s.opened&door)==0){open(l,r,s,door);s.beat=DOOR;s.doorAt=r.now;return;}
        var to=world(r,s.way.get(s.at));boolean there;
        if(r.now-s.legAt>=LEG_LONGEST){
            // Too long on a leg (stuck): set at the way's end, the others behind along its last stretch, every door on the rest of it opened.
            for(int i=s.at;i<s.doors.size();i++){int d=s.doors.get(i);if(d!=0)open(l,r,s,d);}
            var end=world(r,s.way.get(s.way.size()-1));var before=s.way.size()>1?world(r,s.way.get(s.way.size()-2)):s.trail.get(s.trail.size()-1);
            lead.moveTo(end.x,end.y,end.z,lead.getYRot(),0);s.trail.add(before);s.trail.add(end);s.at=s.way.size();there=true;
        }else{
            there=s.kind==Kind.DRAG?SceneFootpaths.step(lead,to,DRAG_PACE):SceneFootpaths.walk(lead,to,CARRY_PACE);
            var now=lead.position();if(s.trail.isEmpty()||s.trail.get(s.trail.size()-1).distanceToSqr(now)>.0025)s.trail.add(now);
            // Each stretch of the way is a leg of its own.
            if(there){s.at++;s.legAt=r.now;}
        }
        var body=LowryPeople.find(l,r.base,s.body);var leadAt=lead.position();
        if(s.kind==Kind.CARRY){
            var mid=back(s.trail,LowryPeople.SPAN/2);var tail=back(s.trail,LowryPeople.SPAN);
            LowryPeople.hold(lead,LowryPeople.BEAR_FEET);
            if(body!=null)set(body,mid.add(0,LowryPeople.BORNE_Y,0),yaw(leadAt.subtract(mid)),LowryPeople.BORNE);
            var h=LowryPeople.find(l,r.base,s.head);if(h!=null)set(h,tail,yaw(mid.subtract(tail)),LowryPeople.BEAR_HEAD);
        }else if(s.kind==Kind.CRADLE){
            // Held across the arms, close in front of the one walking, turned a quarter to lie across them.
            LowryPeople.hold(lead,LowryPeople.CRADLE);
            var ahead=Vec3.directionFromRotation(0,lead.getYRot()).scale(LowryPeople.CRADLE_OUT);
            if(body!=null)set(body,leadAt.add(ahead).add(0,LowryPeople.CRADLE_Y,0),lead.getYRot()+90,LowryPeople.BORNE);
        }else{
            var at=back(s.trail,LowryPeople.DRAG_GAP);float facing=yaw(at.subtract(leadAt));
            set(lead,leadAt,facing,LowryPeople.DRAG);
            if(body!=null)set(body,at,facing,LowryPeople.DRAGGED);
        }
        if(s.at>=s.way.size())s.beat=SET_DOWN;
    }
    /** The point {@code d} back along a track from its newest end (its oldest end if the track is shorter). */
    static Vec3 back(List<Vec3> trail,double d){
        if(trail.isEmpty())return Vec3.ZERO;
        for(int i=trail.size()-1;i>0;i--){
            var a=trail.get(i);var b=trail.get(i-1);double len=a.distanceTo(b);
            if(len>=d)return len<1e-6?a:a.add(b.subtract(a).scale(d/len));
            d-=len;
        }
        return trail.get(0);
    }
    /** A door opened for a scene, if it is shut: the scene's from then until its body is set down. */
    private static void open(ServerLevel l,UntilEvening.Run r,Scene s,int door){
        s.opened|=door;if(isOpen(l,r,door))return;
        if(door==BACK_DOOR)LowrySite.washroomDoor(l,r.base,true);else LowrySite.frontLeaves(l,r.base,true,true);
    }
    private static boolean isOpen(ServerLevel l,UntilEvening.Run r,int door){
        return door==BACK_DOOR?LowrySite.washroomOpen(l,r.base):LowryBlock.stage(l.getBlockState(r.base.offset(LowrySite.FRONT_LEAF)))==1;
    }
    /** Each tick, the doors a scene under way has opened kept open until its body is set down, whoever else would shut them. */
    private static void keep(ServerLevel l,UntilEvening.Run r,Scene s){
        if(s.beat<0||s.beat>=BACK)return;
        for(int d:new int[]{BACK_DOOR,LEAVES})if((s.opened&d)!=0)open(l,r,s,d);
    }
    /** Whether a door is a scene's to keep open: one under way has opened it and not yet set its body down. */
    static boolean holds(UntilEvening.Run r,int door){for(var s:r.scenes)if(s.beat>=0&&s.beat<BACK&&(s.opened&door)!=0)return true;return false;}
    /** Whether the front leaves, {@code open} or not, are the scenes' to keep open: held open by one under way, or open and owed shut
     * after one, which shuts them once their doorway is clear. The passenger who walks out leaves them alone meanwhile
     * (LowryPeople.walker). */
    static boolean leavesHeld(UntilEvening.Run r,boolean open){return holds(r,LEAVES)||open&&(r.shut&LEAVES)!=0;}
    /** Any door owed shut (after a scene, or brought back with the copy) is shut once nobody is in its doorway, no bearer of a scene
     * under way is on its far side, and no scene under way holds it open. */
    private static void shut(ServerLevel l,UntilEvening.Run r){
        if(r.shut==0)return;
        if((r.shut&BACK_DOOR)!=0&&!holds(r,BACK_DOOR)&&clear(l,r,LowrySite.BACK_ROOM_DOOR,LowrySite.BACK_ROOM_DOOR,true)){LowrySite.washroomDoor(l,r.base,false);r.shut&=~BACK_DOOR;}
        if((r.shut&LEAVES)!=0&&!holds(r,LEAVES)&&clear(l,r,LowrySite.FRONT_LEAF.west(),LowrySite.FRONT_LEAF,false)){LowrySite.frontLeaves(l,r.base,false,true);r.shut&=~LEAVES;}
    }
    private static boolean clear(ServerLevel l,UntilEvening.Run r,BlockPos from,BlockPos to,boolean backRoom){
        var box=new AABB(r.base.offset(from)).minmax(new AABB(r.base.offset(to).above()));
        if(!l.getEntities((net.minecraft.world.entity.Entity)null,box,e->e.isAlive()&&(e instanceof Player p&&!p.isSpectator()||e instanceof LiteraryActor)).isEmpty())return false;
        for(var s:r.scenes)if(s.beat>=0)for(int w:s.bearers()){
            var a=LowryPeople.find(l,r.base,w);if(a==null)continue;var at=a.position().subtract(r.base.getX(),r.base.getY(),r.base.getZ());
            if(backRoom?LowrySite.WASHROOMS.get(1).isInside(BlockPos.containing(at)):at.z<LowrySite.FRONT_LEAF.getZ())return false;
        }
        return true;
    }

    /** How many bodies each place has room for. */
    static final int SLOTS=8;

    /** For tests and later parts: one of the six's body laid in {@code where}, in the lowest slot free there. */
    public static void lay(BlockPos b,int who,int where){var r=UntilEvening.run(b);if(r!=null)lay(r,who,where);}
    /** For tests and later parts: one of the six's body cut. */
    public static void cut(BlockPos b,int who){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX)r.cut|=1L<<who;}
    /** For tests: where one of the six's body lies (-1 if the copy is not running), and whether it was cut. */
    public static int lies(BlockPos b,int who){var r=UntilEvening.run(b);return r==null||who<0||who>=LowryBox.SIX?-1:r.lies[who]&3;}
    public static boolean wasCut(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&who>=0&&who<LowryBox.SIX&&(r.cut>>>who&1L)!=0;}

    static void lay(UntilEvening.Run r,int who,int where){
        if(who<0||who>=LowryBox.SIX)return;
        if(where!=WASHROOM&&where!=OUT&&where!=BREAK){r.lies[who]=SEAT;return;}
        int used=0;for(int o=0;o<LowryBox.SIX;o++)if(o!=who&&r.bodies.contains(o)&&(r.lies[o]&3)==where)used|=1<<(r.lies[o]>>>2&7);
        int slot=0;while(slot<SLOTS-1&&(used>>>slot&1)!=0)slot++;
        r.lies[who]=where|slot<<2;
    }
    /** Where the bodies lie, five bits each by who (LowryPeople.State's {@code lies}): the place in the low two, the slot above. */
    static long lies(UntilEvening.Run r){long m=0;for(int w=0;w<LowryBox.SIX;w++)if(r.bodies.contains(w))m|=(long)(r.lies[w]&31)<<(5*w);return m;}

    /**
     * A body's place (from the copy's base), lying on its back, its head away from the way it faces. The back room's: four along the
     * floor at the far end, lying east to west, heads to the east wall, then four more close along the walls nearer the door, the one
     * in the doorway's line last. The cut's: along it from three steps out of the front leaf, two blocks apart, heads to the north;
     * the last round the bend, its head to the west.
     */
    static LowryPeople.Spot rest(int where,int slot){
        slot=Math.max(0,Math.min(SLOTS-1,slot));
        if(where==WASHROOM){
            double[] rows={-164.5,-163.5,-162.5,-161.5},near={-164.5,-161.5,-163.5,-162.5};
            return slot<4?new LowryPeople.Spot(new Vec3(21.6,0,rows[slot]),Direction.WEST.toYRot(),LowryPeople.FLOOR)
                :new LowryPeople.Spot(new Vec3(18.9,0,near[slot-4]),Direction.WEST.toYRot(),LowryPeople.FLOOR);
        }
        // 0.4.794: Corliss's claim, in the break room clear of its fittings and the table, heads to the west like Gil's: one by the
        // counter, then along the north wall.
        if(where==BREAK){double[] z={-168.5,-162.5,-163.5};return new LowryPeople.Spot(new Vec3(-23.5,0,z[Math.min(slot,z.length-1)]),Direction.EAST.toYRot(),LowryPeople.FLOOR);}
        var leaf=LowrySite.FRONT_LEAF;
        if(slot<SLOTS-1)return new LowryPeople.Spot(new Vec3(leaf.getX()+.5,0,leaf.getZ()-2.5-2*slot),Direction.SOUTH.toYRot(),LowryPeople.FLOOR);
        return new LowryPeople.Spot(new Vec3(leaf.getX()-2.5,0,LowrySite.CUT_END.getZ()+.5),Direction.EAST.toYRot(),LowryPeople.FLOOR);
    }

    /**
     * Blood on the floor at {@code at} (relative to the base): fresh, on a cell with nothing standing in it and a floor under it, kept on
     * the run. Fresh again on blood already there. Part 5 sets it where a body is cut.
     */
    public static void blood(ServerLevel l,BlockPos b,BlockPos at){
        var r=UntilEvening.run(b);var c=b.offset(at);if(r==null||!Chunks.here(l,c))return;
        var s=l.getBlockState(c);if(!NavigationAids.isClear(s)&&!LowryBlock.is(s,LowryBlock.Kind.BLOOD))return;
        if(!l.getBlockState(c.below()).isFaceSturdy(l,c.below(),Direction.UP))return;
        // Each pool turned its own way, by its cell, so that two side by side are not the same.
        var facing=Direction.from2DDataValue(Math.floorMod(at.getX()*31+at.getZ()*17,4));
        l.setBlock(c,LowryBlock.of(LowryBlock.Kind.BLOOD,facing,0),Block.UPDATE_CLIENTS);
        if(r.blood.add(at.asLong()))UntilEvening.save(l,r);
    }
    /** 0.4.794, for tests: how many cells of the copy hold blood. */
    public static int bloodCount(BlockPos b){var r=UntilEvening.run(b);return r==null?0:r.blood.size();}
    /** At the dawn the blood of the day before has dried; a cell that holds blood no longer is let go. */
    static void dry(ServerLevel l,UntilEvening.Run r){
        for(var it=r.blood.iterator();it.hasNext();){
            var c=r.base.offset(BlockPos.of(it.next()));if(!Chunks.here(l,c))continue;
            var s=l.getBlockState(c);
            if(!LowryBlock.is(s,LowryBlock.Kind.BLOOD))it.remove();
            else if(LowryBlock.stage(s)==0)l.setBlock(c,s.setValue(LowryBlock.STAGE,1),Block.UPDATE_CLIENTS);
        }
    }
    /** The copy put back for the next party: the blood taken up. */
    static void tidy(ServerLevel l,UntilEvening.Run r){
        for(long at:r.blood){var c=r.base.offset(BlockPos.of(at));if(Chunks.here(l,c)&&LowryBlock.is(l.getBlockState(c),LowryBlock.Kind.BLOOD))l.setBlock(c,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
        r.blood.clear();
    }


    static void save(UntilEvening.Run r,CompoundTag t){
        t.putIntArray("Lies",r.lies.clone());t.putLong("Cut",r.cut);t.putInt("Shut",r.shut);t.putLong("Moved",r.moved);
        t.putLongArray("Blood",r.blood.stream().mapToLong(Long::longValue).toArray());
        var q=new ListTag();for(var s:r.scenes)q.add(new IntArrayTag(new int[]{s.kind.ordinal(),s.body,s.head,s.feet,s.to,s.beat>=0?1:0,s.opened,
            s.followers.length>0?s.followers[0]:-1,s.followers.length>1?s.followers[1]:-1}));t.put("Scenes",q);
        var by=new CompoundTag();r.carriedBy.forEach((w,v)->by.putIntArray(Integer.toString(w),v.clone()));if(!by.isEmpty())t.put("CarriedBy",by);
    }
    /** A stay saved before 0.4.789 has none of these: its bodies are in their seats, none cut, and no blood. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        var lies=t.getIntArray("Lies");
        for(int w=0;w<LowryBox.SIX;w++){int v=w<lies.length?lies[w]:0;r.lies[w]=(v&3)<=BREAK?v&31:SEAT;}
        r.cut=t.getLong("Cut")&(0x3FL|1L<<LowryPeople.ADA);r.shut=t.getInt("Shut")&3;
        // 0.4.791: a stay saved before has moved none of the other camps' dead; on day 19, which has no morning carry, Ruth is out. The day
        // is read here as UntilEvening.restore reads it after, so that a scene of theirs queued comes back.
        r.day=Math.max(0,Math.min(UntilEvening.BOARD.length-1,t.getInt("Day")));
        long moved=0;for(int w=0;w<LowryPeople.CAST;w++)if(scripted(w))moved|=1L<<w;
        r.moved=t.getLong("Moved")&moved;
        if(!t.contains("Moved")&&r.day>=UntilEvening.LAST)r.moved|=1L<<LowryPeople.GANNETT_B;
        r.blood.clear();for(long at:t.getLongArray("Blood"))r.blood.add(at);
        // 0.4.799: a stay saved before kept nobody's bearers.
        r.carriedBy.clear();var by=t.getCompound("CarriedBy");
        for(var k:by.getAllKeys())try{int w=Integer.parseInt(k);var v=by.getIntArray(k);if((six(w)||scripted(w))&&v.length==3&&v[0]>=0&&v[0]<Kind.values().length)r.carriedBy.put(w,v.clone());}catch(NumberFormatException ignored){}
        // The queue comes back as it was, but a scene under way is finished: its body where it was going, its doors owed shut.
        r.scenes.clear();var q=t.getList("Scenes",Tag.TAG_INT_ARRAY);
        for(int i=0;i<q.size();i++){
            var v=q.getIntArray(i);if(v.length<7||v[0]<0||v[0]>=Kind.values().length)continue;
            var s=new Scene(Kind.values()[v[0]],v[1],v[2],v[0]!=Kind.CARRY.ordinal()?-1:v[3],v[4]);
            if(v.length>=9)s.followers=followersFor(r,s,new int[]{v[7],v[8]});
            if(v[5]==1){if(laid(r,s)){if(scripted(s.body))r.moved|=1L<<s.body;else if((r.lies[s.body]&3)!=s.to)lay(r,s.body,s.to);r.shut|=(v[6]&3)|BACK_DOOR&(s.to==WASHROOM?BACK_DOOR:0);}}
            else if(valid(r,s))r.scenes.add(s);
        }
    }
}
