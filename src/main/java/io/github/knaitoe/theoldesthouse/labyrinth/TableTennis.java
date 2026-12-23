package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): table tennis itself, without a world: where a struck ball goes, and how a game is scored. The
 * server and every client near a table work a stroke out from the same few numbers ({@link Flight}), so all of them see one ball.
 *
 * <p>Everything here is measured from the middle of the table, on the floor: X along it, end 0 at the negative side and end 1 at the
 * positive one, Z across it, Y up, all in blocks; times are ticks.
 */
public final class TableTennis {
    private TableTennis(){}
    /** The top's half length and half width, its height, the net's, how far the net stands out past the sides, and the ball's radius. */
    public static final double HALF_LENGTH=23/16.0,HALF_WIDTH=14/16.0,TOP=12.5/16,NET=15.5/16,NET_HALF=15.2/16,BALL=.055;
    static final double GRAVITY=.018,BOUNCE=.86,GLIDE=.92,PUSH=.21,DRIVE=.33,EDGE=.02;
    /** A serve is thrown up for this long before it is struck. */
    public static final double TOSS=8;
    /** How far from where a player stands a ball may be struck, and between which heights. */
    public static final double REACH=1.6,LOW=.45,HIGH=2.35;
    /** A stroke this close to the right moment is as good as one on it. */
    public static final double GOOD=.75;
    public static final int GAME=11;

    public enum Kind{PUSH,DRIVE}
    /** How a stroke comes out: good, into the net, past the table, into the player's own edge, or a serve that touched the net and is played again. */
    public enum End{IN,NET,OUT,OWN,LET}

    /** One free arc of the ball, from a moment to a moment. */
    public record Leg(double from,double to,double x,double y,double z,double vx,double vy,double vz){
        Vec3 at(double t){double s=t-from;return new Vec3(x+vx*s,y+vy*s-GRAVITY*s*s/2,z+vz*s);}
        double fallsTo(double floor){return from+(vy+Math.sqrt(Math.max(0,vy*vy+2*GRAVITY*(y-floor))))/GRAVITY;}
        double speedAt(double t){return vy-GRAVITY*(t-from);}
    }
    /** Something heard on the way: the paddle on the ball, the ball on the table, in the net, on the floor. */
    public enum Sound{HIT,TABLE,NET,FLOOR}
    public record Heard(double at,Sound sound,Vec3 where){}

    /** A stroke and all that comes of it, worked out from where it was struck and where it was sent. */
    public static final class Flight {
        public final int serial,from,rally;public final boolean serve;public final Kind kind;
        public final double x,y,z,tx,tz;
        final List<Leg> legs=new ArrayList<>();
        public final List<Heard> heard=new ArrayList<>();
        /** What came of it, and when that is plain to see. */
        public End end=End.IN;public double endAt;
        /** For a good ball: from its bounce on the far side until it comes down again. In between it may be struck. */
        public double open,dead;

        public Flight(int serial,int from,boolean serve,Kind kind,int rally,double x,double y,double z,double tx,double tz){
            this.serial=serial;this.from=from;this.serve=serve;this.kind=kind;this.rally=rally;this.x=x;this.y=y;this.z=z;this.tx=tx;this.tz=tz;
            double far=TOP+BALL;double t=0;
            if(serve){
                legs.add(arc(0,TOSS,x,y-.1,z,x,y,z));t=TOSS;hear(t,Sound.HIT,x,y,z);
                double own=side()*(kind==Kind.PUSH?.8:1.05);
                double u=(own-x)/(tx-x),oz=z+(tz-z)*u;
                double first=kind==Kind.PUSH?6:4.5,then=kind==Kind.PUSH?14:11;
                legs.add(arc(t,t+first,x,y,z,own,far,oz));t+=first;hear(t,Sound.TABLE,own,far,oz);
                over(arc(t,t+then,own,far,oz,tx,far,tz));
            }else{
                hear(0,Sound.HIT,x,y,z);
                double speed=(kind==Kind.PUSH?PUSH:DRIVE)*(1+.025*Math.min(rally,24));
                double time=Math.sqrt((tx-x)*(tx-x)+(tz-z)*(tz-z))/speed;if(kind==Kind.PUSH)time=Math.max(time,11);
                var leg=arc(0,time,x,y,z,tx,far,tz);
                // Struck from behind the end and too low to come over the edge.
                if(side()*x>HALF_LENGTH){
                    double at=(side()*HALF_LENGTH-x)/leg.vx();var p=leg.at(at);
                    if(p.y<far-EDGE&&Math.abs(p.z)<HALF_WIDTH){end=End.OWN;endAt=at;legs.add(cut(leg,at));hear(at,Sound.TABLE,p.x,p.y,p.z);miss(new Leg(at,0,p.x,p.y,p.z,-leg.vx()*.25,.02,leg.vz()*.3));end=End.OWN;endAt=at;return;}
                }
                over(leg);
            }
        }
        /** The side the ball came from: the striker's own X is this times its distance from the net. */
        int side(){return from==0?-1:1;}
        private static Leg arc(double t0,double t1,double x,double y,double z,double tx,double ty,double tz){
            double t=t1-t0;return new Leg(t0,t1,x,y,z,(tx-x)/t,(ty-y)/t+GRAVITY*t/2,(tz-z)/t);
        }
        private static Leg cut(Leg l,double to){return new Leg(l.from(),to,l.x(),l.y(),l.z(),l.vx(),l.vy(),l.vz());}
        private void hear(double t,Sound s,double x,double y,double z){heard.add(new Heard(t,s,new Vec3(x,y,z)));}
        /** The arc that crosses the net: into it, off its top, or clear of it. */
        private void over(Leg leg){
            double at=leg.from()-leg.x()/leg.vx();var p=leg.at(at);
            if(at>leg.from()&&at<leg.to()&&Math.abs(p.z)<=NET_HALF&&p.y<NET+BALL){
                legs.add(cut(leg,at));hear(at,Sound.NET,p.x,p.y,p.z);
                if(p.y<NET-BALL*.3){end=End.NET;endAt=at;loose(at,p.x+side()*BALL,p.y,p.z,-leg.vx()*.08,Math.min(0,leg.speedAt(at))*.2,leg.vz()*.2);return;}
                // The net cord: over it, but slowly.
                var hop=new Leg(at,0,p.x,Math.max(p.y,NET+BALL*.4),p.z,leg.vx()*.4,.035,leg.vz()*.7);
                double down=hop.fallsTo(TOP+BALL);var q=hop.at(down);
                if(on(q)){legs.add(cut(hop,down));good(down,q,hop.vx(),hop.speedAt(down),hop.vz());if(serve)end=End.LET;return;}
                miss(hop);return;
            }
            var q=leg.at(leg.to());
            if(on(q)){legs.add(leg);good(leg.to(),q,leg.vx(),leg.speedAt(leg.to()),leg.vz());}
            else miss(leg);
        }
        static boolean on(Vec3 p){return Math.abs(p.x)<=HALF_LENGTH&&Math.abs(p.z)<=HALF_WIDTH;}
        /** Down on the far side: from here it may be struck, until it comes down again. */
        private void good(double t,Vec3 p,double vx,double vy,double vz){
            hear(t,Sound.TABLE,p.x,p.y,p.z);open=t;endAt=t;
            var up=new Leg(t,0,p.x,p.y,p.z,vx*GLIDE,-vy*BOUNCE,vz*GLIDE);
            double again=up.fallsTo(TOP+BALL);var q=up.at(again);
            if(on(q)){legs.add(cut(up,again));dead=again;hear(again,Sound.TABLE,q.x,q.y,q.z);loose(again,q.x,q.y,q.z,up.vx()*GLIDE,-up.speedAt(again)*BOUNCE,up.vz()*GLIDE);}
            else{dead=up.fallsTo(BALL);var f=up.at(dead);legs.add(cut(up,dead));hear(dead,Sound.FLOOR,f.x,f.y,f.z);dribble(dead,f,up.vx(),up.speedAt(dead),up.vz(),4);}
        }
        /** Past the table: down to the floor. */
        private void miss(Leg leg){
            end=End.OUT;double down=leg.fallsTo(BALL);var f=leg.at(down);endAt=down;legs.add(cut(leg,down));hear(down,Sound.FLOOR,f.x,f.y,f.z);
            dribble(down,f,leg.vx(),leg.speedAt(down),leg.vz(),4);
        }
        /** A ball nobody will strike, still over the table: it hops on until it stops or runs off. */
        private void loose(double t,double x,double y,double z,double vx,double vy,double vz){
            for(int i=0;i<6;i++){
                var leg=new Leg(t,0,x,y,z,vx,vy,vz);double down=leg.fallsTo(TOP+BALL);var p=leg.at(down);
                if(!on(p)){down=leg.fallsTo(BALL);p=leg.at(down);legs.add(cut(leg,down));hear(down,Sound.FLOOR,p.x,p.y,p.z);dribble(down,p,vx,leg.speedAt(down),vz,3);return;}
                legs.add(cut(leg,down));if(i<4&&-leg.speedAt(down)>.03)hear(down,Sound.TABLE,p.x,p.y,p.z);
                t=down;x=p.x;y=p.y;z=p.z;vy=-leg.speedAt(down)*.6;vx*=.8;vz*=.8;
            }
            legs.add(new Leg(t,t,x,y,z,0,0,0));
        }
        private void dribble(double t,Vec3 p,double vx,double vy,double vz,int times){
            for(int i=0;i<times;i++){
                vy=-vy*.62;vx*=.6;vz*=.6;var leg=new Leg(t,0,p.x,p.y,p.z,vx,vy,vz);double down=leg.fallsTo(BALL);
                legs.add(cut(leg,down));p=leg.at(down);vy=leg.speedAt(down);t=down;if(i<times-1)hear(t,Sound.FLOOR,p.x,p.y,p.z);
            }
        }
        /** Where the ball is this long after the stroke; it lies still at the end. */
        public Vec3 at(double t){
            for(var l:legs)if(t<l.to())return l.at(Math.max(t,l.from()));
            var last=legs.get(legs.size()-1);return last.at(last.to());
        }
        /** When the ball lies still. */
        public double over(){return legs.get(legs.size()-1).to();}
        /** True while the other side may strike it. */
        public boolean hittable(double t){return end==End.IN&&t>=open&&t<dead;}
        /** The top of the bounce on the far side. */
        double top(){for(var l:legs)if(l.from()==open)return Math.min(l.to(),l.from()+l.vy()/GRAVITY);return open;}
        /**
         * The right moment for a player standing this far from the net: the top of the bounce, or sooner if the ball is level with them
         * before that.
         */
        public double best(double stand){
            double at=top();
            for(var l:legs)if(l.from()==open&&l.vx()!=0){double level=l.from()+(Math.abs(stand)-.4-Math.abs(l.x()))/Math.abs(l.vx());if(level<at)at=level;}
            return Math.max(at,open+2);
        }
        public CompoundTag save(){
            var t=new CompoundTag();t.putInt("Serial",serial);t.putByte("From",(byte)from);t.putInt("Rally",rally);t.putBoolean("Serve",serve);t.putBoolean("Drive",kind==Kind.DRIVE);
            t.putDouble("X",x);t.putDouble("Y",y);t.putDouble("Z",z);t.putDouble("TX",tx);t.putDouble("TZ",tz);return t;
        }
        public static Flight load(CompoundTag t){
            return new Flight(t.getInt("Serial"),t.getByte("From"),t.getBoolean("Serve"),t.getBoolean("Drive")?Kind.DRIVE:Kind.PUSH,t.getInt("Rally"),t.getDouble("X"),t.getDouble("Y"),t.getDouble("Z"),t.getDouble("TX"),t.getDouble("TZ"));
        }
    }

    // ------------------------------------------------------------------------------------------------------------ aiming and striking
    /** Where a player is aiming, kept to the far half and a little in from its lines: how far past the net, and how far across. */
    public static double depth(double d){return Math.max(.3,Math.min(1.2,d));}
    public static double across(double z){return Math.max(-.72,Math.min(.72,z));}
    /** From where a serve is struck: just behind the server's end, beside them. */
    public static Vec3 serveFrom(int end,double standZ){return new Vec3((end==0?-1:1)*(HALF_LENGTH+.2),1.12,Math.max(-.8,Math.min(.8,standZ)));}

    /** Two numbers from -1 to 1 that belong to one stroke, the same on both sides. */
    static double[] luck(int serial,int from){
        long h=serial*0x9E3779B97F4A7C15L+from*0xC2B2AE3D27D4EB4FL+0x165667B19E3779F9L;h^=h>>>31;h*=0xBF58476D1CE4E5B9L;h^=h>>>29;h*=0x94D049BB133111EBL;h^=h>>>32;
        return new double[]{((h&0xFFFFF)/(double)0xFFFFF)*2-1,((h>>>24&0xFFFFF)/(double)0xFFFFF)*2-1};
    }
    /** How far from the right moment a stroke was, from 0 (on it) to 1, and below 0 when it came too soon. */
    public static double off(double t,double best){double o=t-best;return Math.signum(o)*Math.max(0,Math.min(1,(Math.abs(o)-GOOD)/3.5));}
    /**
     * A ball struck back. Too soon sends it long, too late sends it short; a full stretch, and a drive, send it wide of where it was aimed, and the
     * longer a rally goes on the harder it is to place. Two who know the game lose a point after some ten strokes, two beginners after four or five.
     * {@code stand} is how far from the net the player stands, {@code stretch} how far away from them the ball was.
     */
    public static Flight strike(Flight f,double t,double depth,double across,Kind kind,double stand,double stretch){
        int from=1-f.from,side=from==0?-1:1;var p=f.at(t);var luck=luck(f.serial+1,from);double off=off(t,f.best(stand)),more=kind==Kind.DRIVE?1.5:1;
        double wild=(.12+Math.abs(off)*.4+Math.max(0,stretch-.8)*.35)*more*(1+.1*Math.min(f.rally,24));
        double d=depth(depth)-off*.8*more+luck[0]*wild,z=across(across)+luck[1]*wild;
        return new Flight(f.serial+1,from,false,kind,f.rally+1,p.x,p.y,p.z,-side*Math.max(.05,d),z);
    }
    public static Flight serve(int serial,int end,double depth,double across,Kind kind,double standZ){
        var p=serveFrom(end,standZ);var luck=luck(serial,end);double wild=kind==Kind.DRIVE?.16:.08;int side=end==0?-1:1;
        return new Flight(serial,end,true,kind,0,p.x,p.y,p.z,-side*Math.max(.1,depth(depth)+luck[0]*wild),across(across)+luck[1]*wild);
    }

    // ----------------------------------------------------------------------------------------------------------------------- scoring
    /** One game: to eleven and two clear. The serve changes every two points, and at every point from ten all. */
    public static final class Score {
        public final int[] points=new int[2];public final int first;public int winner=-1;
        public Score(int first){this.first=first;}
        public int server(){int n=points[0]+points[1];return points[0]>=GAME-1&&points[1]>=GAME-1?(first+n)%2:(first+n/2)%2;}
        public void point(int end){
            if(winner>=0)return;points[end]++;
            if(points[end]>=GAME&&points[end]-points[1-end]>=2)winner=end;
        }
        public boolean begun(){return points[0]+points[1]>0;}
        /** As an umpire calls it: the server's points first. */
        public String call(){int s=server();return points[s]+"-"+points[1-s];}
    }
}
