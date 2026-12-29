package io.github.knaitoe.theoldesthouse.gametest;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.851: a reader's own body on a way that has to be jumped. It has a player's keys and nothing else: forward and back, to either side, the jump, the stoop, never the sprint. The game's own player tick does the rest,
 * once a tick, so that the run up, the leap, a ceiling over it, a chair's back and a cage that rises under their feet all count as they do in play. {@link Afoot} jumps up a step but crosses no gap.
 * Places are given from the place's own corner, as there: the middle of a cell is x+.5.
 */
final class Leap {
    /** What is left of a player's pace after a tick with the keys let go: on the ground, and in the air. What one key adds to it in the air. */
    private static final double GROUND=.546,AIR=.91,THRUST=.0196;
    private enum Kind{WALK,RUN,LEAP,CLIMB,WAIT,DEED}
    /** Somewhere on the way. {@code from}: how far off the leap there begins; 0 is at the edge of what they stand on. {@code wall}: which way the wall is that they climb. */
    private record Leg(Kind kind,Vec3 at,double from,boolean low,Vec3 wall,BooleanSupplier until,Runnable deed){}
    private final ServerPlayer p;private final Vec3 base;private final Deque<Leg> way=new ArrayDeque<>();
    private int idle;private double least=Double.MAX_VALUE;private String stuck,broken;private BooleanSupplier rule=()->true;

    Leap(ServerPlayer p,BlockPos base){this.p=p;this.base=Vec3.atLowerCornerOf(base);}
    private Leap leg(Kind kind,double x,double y,double z,double from,boolean low){way.add(new Leg(kind,new Vec3(x,y,z),from,low,Vec3.ZERO,null,null));return this;}
    /** On foot over what is there, up and down no more than a player steps. */
    Leap walk(double x,double y,double z){return leg(Kind.WALK,x,y,z,0,false);}
    /** The same, stooped. */
    Leap stooped(double x,double y,double z){return leg(Kind.WALK,x,y,z,0,true);}
    /** The same, and past it with the pace they have: the run up to a leap that turns. */
    Leap run(double x,double y,double z){return leg(Kind.RUN,x,y,z,0,false);}
    /** To the edge on that side, and over; up against something, up it. */
    Leap to(double x,double y,double z){return leg(Kind.LEAP,x,y,z,0,false);}
    /** The same, from no nearer than this. */
    Leap to(double x,double y,double z,double from){return leg(Kind.LEAP,x,y,z,from,false);}
    /** The same, stooped from when they are in the air, and where they come down. */
    Leap ducking(double x,double y,double z){return leg(Kind.LEAP,x,y,z,0,true);}
    /** Up what they can climb there, their face to the wall it hangs on, until their feet are that high. */
    Leap climb(double x,double y,double z,Vec3 wall){way.add(new Leg(Kind.CLIMB,new Vec3(x,y,z),0,false,wall,null,null));return this;}
    /** Standing where they are, their eyes on this spot, until that is so. */
    Leap until(BooleanSupplier when,double x,double y,double z){way.add(new Leg(Kind.WAIT,new Vec3(x,y,z),0,false,Vec3.ZERO,when,null));return this;}
    /** Something done where they have come to. */
    Leap and(Runnable deed){way.add(new Leg(Kind.DEED,Vec3.ZERO,0,false,Vec3.ZERO,null,deed));return this;}
    /** What has to hold all the way, and the words for it when it does not. */
    Leap asLongAs(BooleanSupplier holds,String otherwise){rule=holds;broken=otherwise;return this;}

    /** Goes a way within a case, and fails it at once with the place where it ends if there is no getting on, as {@link Afoot#walk} does. */
    static GameTestSequence walk(GameTestHelper h,GameTestSequence seq,String what,Supplier<Leap> way){
        var on=new Leap[1];
        return seq.thenExecute(()->on[0]=way.get()).thenWaitUntil(()->h.assertTrue(on[0].go(),"still on the way: "+what)).thenExecute(()->on[0].came(what)).thenWaitUntil(()->on[0].came(what));
    }
    /** Fails the case if the way ended before its end. */
    void came(String what){if(stuck!=null)throw new GameTestAssertException(what+": "+stuck);}
    /** One tick of the game's own movement with these keys held, their eyes that way (0 is south, 90 west): for a body that only stands somewhere, or goes one way until something stops it. */
    static void keys(ServerPlayer p,float yaw,boolean ahead,boolean jump){p.setNoGravity(false);p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(0);p.setSprinting(false);p.setShiftKeyDown(false);p.zza=ahead?1:0;p.xxa=0;p.setJumping(jump);p.doTick();}
    /** One tick of the way; true once it has ended, wherever. */
    boolean go(){
        if(stuck!=null||way.isEmpty())return true;
        var leg=way.peek();
        if(!rule.getAsBoolean()){stuck=broken+" at "+here()+(leg.kind==Kind.DEED?"":" on the way to "+words(leg.at));return true;}
        if(leg.kind==Kind.DEED){arrived();leg.deed.run();keys(0,0,false,false);return false;}
        var to=base.add(leg.at).subtract(p.position());double far=Math.hypot(to.x,to.z);
        if(leg.kind==Kind.WAIT){
            if(leg.until.getAsBoolean())arrived();else if(++idle>400)return end("nothing comes of waiting at "+here()+" with their eyes on "+words(leg.at));
            look(to.add(0,-p.getEyeHeight(),0));keys(0,0,false,false);return false;
        }
        boolean climbing=leg.kind==Kind.CLIMB&&p.onClimbable();
        if(leg.kind==Kind.CLIMB?to.y<=0&&far<.5:p.onGround()&&Math.abs(to.y)<.3&&far<(leg.kind==Kind.LEAP?.35:leg.kind==Kind.RUN?.15:.2)){
            arrived();if(!way.isEmpty())return go();
            keys(0,0,false,false);return true;
        }
        double left=(climbing?0:far)+Math.abs(to.y);if(left<least-.01){least=left;idle=0;}else if(++idle>80)return end("there is no getting on from "+here()+" to "+words(leg.at));
        if(climbing){look(leg.wall);keys(1,0,false,false);return false;}
        if(far>.4)look(new Vec3(to.x,0,to.z));
        var v=p.getDeltaMovement();
        if(p.onGround()){
            // On the ground they slide on a little with the keys let go; a leap and a run up do not wait for that.
            boolean leap=leg.kind==Kind.LEAP,over=leap&&(leg.from>0?far<=leg.from:p.horizontalCollision||edge(to.x/Math.max(far,1e-6),to.z/Math.max(far,1e-6))),low=leg.low&&(!leap||far<1);
            double slide=leap&&leg.from==0||leg.kind==Kind.RUN?0:1/(1-GROUND);push(to.x-v.x*slide,to.z-v.z*slide,slide==0?.03:low?.03:.09,over,low);
        }else{
            // In the air, toward what is missing from where they would come down with the keys let go.
            double y=0,fall=v.y;int n=1;while(n<60&&(fall>0||y+fall>to.y)){y+=fall;fall=(fall-.08)*.98;n++;}
            double glide=(1-Math.pow(AIR,n))/(1-AIR);push(to.x-v.x*glide,to.z-v.z*glide,THRUST/2*glide,false,leg.low);
        }
        return false;
    }
    private void arrived(){way.poll();least=Double.MAX_VALUE;idle=0;}
    private boolean end(String why){stuck=why;return true;}
    private static double round(double d){return Math.round(d*100)/100D;}
    private static String words(Vec3 at){return "["+round(at.x)+", "+round(at.y)+", "+round(at.z)+"]";}
    private String here(){return words(p.position().subtract(base));}
    /** Nothing under their next stride at the height they stand at. */
    private boolean edge(double x,double z){return p.level().noCollision(p,p.getBoundingBox().move(x*.23,0,z*.23).expandTowards(0,-.05,0).deflate(1e-7));}
    private void look(Vec3 to){
        double flat=Math.hypot(to.x,to.z);if(flat<1e-4)return;
        p.setYRot((float)(Math.atan2(-to.x,to.z)*180/Math.PI));p.setYHeadRot(p.getYRot());p.setXRot((float)(-Math.atan2(to.y,flat)*180/Math.PI));
    }
    /** The keys that send them that way from where they face, none for what is less than {@code least}. */
    private void push(double x,double z,double least,boolean jump,boolean low){
        double yaw=p.getYRot()*Math.PI/180,forward=-Math.sin(yaw)*x+Math.cos(yaw)*z,left=Math.cos(yaw)*x+Math.sin(yaw)*z;
        keys(Math.abs(forward)>least?Math.signum(forward):0,Math.abs(left)>least?Math.signum(left):0,jump,low);
    }
    private void keys(double forward,double left,boolean jump,boolean low){
        float pace=low?.3F:1;p.setSprinting(false);p.setShiftKeyDown(low);p.zza=(float)forward*pace;p.xxa=(float)left*pace;p.setJumping(jump);p.doTick();
    }
}
