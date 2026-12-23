package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.TableTennis.*;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): what one player's own game knows of a table, and plays: the ball by its own clock, their stroke at once when
 * they make it, and what the server says when it comes. Nothing here draws or listens (client/TableTennisClient does), so that two of these can be
 * played against the server's table with any delay between them.
 */
public final class TableTennisView {
    /** A stroke made this long before the ball can be struck waits for it; one that meets nothing takes the arm this long to bring back. */
    public static final int EARLY=4,WHIFF=6;
    private static final int BLEND=3;
    /** What a player tells the server of a stroke (network/TableTennisStrokePayload). */
    public record Claim(int serial,float time,float depth,float across,boolean drive){}
    private record Asked(float depth,float across,boolean drive,double until){}

    public final UUID[] who=new UUID[2];public final String[] names={"",""};public int[] points={0,0};public int winner=-1,hand=-1,serial,ready;
    public @Nullable Flight flight;public double clock;
    /** How far this clock runs ahead of what the others see, let out little by little. */
    private double drift;private int heard;private boolean guess;private Vec3 off=Vec3.ZERO;private int left;private @Nullable Asked asked;private int lock;

    public int endOf(UUID id){return id.equals(who[0])?0:id.equals(who[1])?1:-1;}
    public boolean pair(){return who[0]!=null&&who[1]!=null;}

    /** What the server sent (TableTennisTables.Table). */
    public void state(CompoundTag t){
        for(int i=0;i<2;i++){who[i]=t.hasUUID("Who"+i)?t.getUUID("Who"+i):null;names[i]=t.getString("Name"+i);}
        var p=t.getIntArray("Points");points=p.length==2?p:new int[2];winner=t.contains("Winner")?t.getInt("Winner"):-1;
        int s=t.getInt("Serial");boolean refused=t.contains("Refused");
        // A stroke of this player's own is on its way there; what was sent before it arrived is old news.
        if(guess&&!refused&&flight!=null&&s<flight.serial)return;
        hand=t.getInt("Hand");ready=t.getInt("Ready");serial=s;guess=false;
        if(!t.contains("Flight")){flight=null;left=0;asked=null;return;}
        var f=Flight.load(t.getCompound("Flight"));int age=t.getInt("Age");
        if(flight!=null&&flight.serial==f.serial){
            var was=ball(0);flight=f;double ahead=clock-age;if(Math.abs(ahead)>1.5||ahead>0&&drift==0)drift=ahead;blend(was);return;
        }
        var was=ball(0);flight=f;clock=age;drift=0;asked=null;
        heard=0;while(heard<f.heard.size()&&f.heard.get(heard).at()<age-1.5)heard++;
        blend(was);
    }
    /** From where the ball was seen to where it is, over a few ticks. */
    private void blend(@Nullable Vec3 was){if(was==null||flight==null){left=0;return;}off=was.subtract(flight.at(clock));left=off.lengthSqr()<1e-5||off.lengthSqr()>9?0:BLEND;}
    private double pace(){return 1-Math.max(-.5,Math.min(.25,drift));}
    public void tick(Consumer<Heard> ear){
        if(lock>0)lock--;if(ready>0)ready--;if(left>0)left--;if(flight==null)return;
        double pace=pace();drift-=1-pace;clock+=pace;
        while(heard<flight.heard.size()&&flight.heard.get(heard).at()<=clock)ear.accept(flight.heard.get(heard++));
        if(asked!=null&&clock>asked.until()){asked=null;lock=WHIFF;}
    }
    /** Where the ball is to be seen, or null while it is in somebody's hand. */
    public @Nullable Vec3 ball(double partial){
        if(flight==null)return null;var p=flight.at(clock+partial*pace());return left>0?p.add(off.scale(Math.max(0,left-partial)/BLEND)):p;
    }
    /** True while this end is the one to play: it has the serve, or the ball is on its way there. */
    public boolean turn(int end){return end>=0&&(flight==null?hand==end:pair()&&flight.from!=end&&flight.end==End.IN&&clock<flight.dead);}
    private static boolean reach(Vec3 me,Vec3 ball){double up=ball.y-me.y;return Math.hypot(ball.x-me.x,ball.z-me.z)<=TableTennis.REACH&&up>=TableTennis.LOW&&up<=TableTennis.HIGH;}

    /** A stroke by whoever stands at {@code me}, in the table's measure. The claim to send, or null if the ball is not there to be struck. */
    public @Nullable Claim swing(int end,Vec3 me,double depth,double across,boolean drive){
        if(!turn(end)||lock>0||asked!=null)return null;
        if(flight==null){
            if(ready>0)return null;
            var c=new Claim(serial,0,(float)depth,(float)across,drive);begin(TableTennis.serve(serial+1,end,c.depth(),c.across(),kind(drive),me.z));return c;
        }
        asked=new Asked((float)depth,(float)across,drive,clock+EARLY);return due(end,me);
    }
    /** A stroke made a little too soon, once the ball is there. */
    public @Nullable Claim due(int end,Vec3 me){
        if(asked==null||flight==null||flight.from==end)return null;
        var ball=flight.at(clock);if(!flight.hittable(clock)||!reach(me,ball))return null;
        var c=new Claim(serial,(float)clock,asked.depth(),asked.across(),asked.drive());double stand=end==0?-me.x:me.x;asked=null;
        begin(TableTennis.strike(flight,c.time(),c.depth(),c.across(),kind(c.drive()),stand,Math.min(TableTennis.REACH,Math.hypot(ball.x-me.x,ball.z-me.z))));return c;
    }
    private static Kind kind(boolean drive){return drive?Kind.DRIVE:Kind.PUSH;}
    private void begin(Flight f){flight=f;clock=0;drift=0;heard=0;left=0;guess=true;hand=-1;}
}
