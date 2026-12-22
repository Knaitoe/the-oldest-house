package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): the club's other people. Ruth (stranger phase 364), the
 * bartender (365) and three guests (366 to 368), drawn as people in the house's usual way.
 * <p>
 * They walk the room between its points (ClubSite.NODES), straight where nothing stands in the way and round by the points where something
 * does; what Daniel breaks opens new ways, and nobody walks through a whole table. Each one's state is kept in the club's record:
 * <ul>
 * <li>at the evening (the club's script places them);</li>
 * <li>hiding: away from him, from the bar to the alcove to the kitchen, moving on when he comes close;</li>
 * <li>helped: following the reader who has an arm round them, at their pace, until they are out (the lobby or the back lot);</li>
 * <li>hurt: Ruth limps; the bartender, knocked across the bar, can only crawl, slowly, and is followed by his blood;</li>
 * <li>out, dead, or gone home (the guests).</li>
 * </ul>
 * Nobody here is hurt or killed out of sight: only Daniel's strikes, which land where they are seen, do it.
 */
public final class GoodNightPeople {
    private GoodNightPeople(){}
    public static final int RUTH=364,BARMAN=365,GUEST0=366,GUEST1=367,GUEST2=368,
        /** December 8: a couple who dance, a regular at the bar, a man alone at a table. */ GUEST3=369,GUEST4=370,GUEST5=371,GUEST6=372;
    public static final int[] ALL={RUTH,BARMAN,GUEST0,GUEST1,GUEST2,GUEST3,GUEST4,GUEST5,GUEST6};
    public static boolean cast(int phase){return phase>=RUTH&&phase<=GUEST6;}
    public static boolean guest(int phase){return phase>=GUEST0&&phase<=GUEST6;}
    /** December 12, the owner: some of the guests are still in the room when it starts, so a reader getting away is not the only one
     *  it has to go after. The couple on the floor and the man alone at his table freeze when everyone else runs, then hide. */
    public static final int[] STAYING={GUEST3,GUEST4,GUEST6};
    public static boolean staying(int phase){for(int s:STAYING)if(s==phase)return true;return false;}
    /** A guest who stayed and is still in the room, alive: something he can go after. */
    public static boolean stayed(CompoundTag world,int phase){return guest(phase)&&rec(world,phase).getBoolean("Stay")&&state(world,phase)==HIDING;}
    private static final String[] SKINS={"ruth","barman","guest_a","guest_b","guest_c","guest_d","guest_e","guest_f","guest_g"};
    /** Their skins (tools/paint_character_skins.py). */
    public static String skin(int phase){return "goodnight_"+SKINS[Math.max(0,Math.min(SKINS.length-1,phase-RUTH))];}
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&cast(a.phase());}
    /** Their gestures: standing, dancing alone, dancing with a partner, sitting, wiping the bar, counting the till, reaching out, calling,
     *  cowering, slumped against something, crawling, leaning on a helper, kneeling, holding the jacket. */
    public static final int STAND=0,DANCE=1,PARTNER=2,SIT=3,WIPE=4,COUNT=5,REACH=6,CALL=7,COWER=8,SLUMP=9,CRAWL=10,LEAN=11,KNEEL=12,COAT=13,
        /** Dead, laid on the floor as they were killed (Ruth on her back, the bartender face down), drawn in their wounds. */ FALLEN=14;
    /** Their states in the club's record. */
    public static final int EVENING=0,HIDING=1,HELPED=2,HURT=3,OUT=4,DEAD=5,GONE=6;
    /** Paces, blocks a tick: walking, hurrying, limping, leaning on someone, crawling. */
    public static final double WALK=.1,HURRY=.2,LIMP=.07,LEANING=.09,CRAWLING=.02;

    // ------------------------------------------------------------------------------------------------ records
    public static CompoundTag rec(CompoundTag world,int phase){var all=world.getCompound("People");return all.getCompound(Integer.toString(phase));}
    static void rec(CompoundTag world,int phase,CompoundTag r){var all=world.getCompound("People");all.put(Integer.toString(phase),r);world.put("People",all);}
    public static int state(CompoundTag world,int phase){return rec(world,phase).getInt("State");}
    public static void state(CompoundTag world,int phase,int s){var r=rec(world,phase);r.putInt("State",s);rec(world,phase,r);}
    public static boolean alive(CompoundTag world,int phase){int s=state(world,phase);return s!=DEAD&&s!=GONE;}
    /** Who has an arm round them, if anyone. */
    public static @Nullable UUID helper(CompoundTag world,int phase){var r=rec(world,phase);return r.hasUUID("Helper")?r.getUUID("Helper"):null;}

    // ------------------------------------------------------------------------------------------------ the people themselves
    static AABB area(BlockPos b){return new AABB(b.getX()+ClubSite.WEST,b.getY()+ClubSite.BOTTOM,b.getZ()+ClubSite.NORTH,b.getX()+ClubSite.EAST+1,b.getY()+ClubSite.TOP,b.getZ()+ClubSite.SOUTH+1);}
    public static @Nullable LiteraryActor find(ServerLevel l,BlockPos b,int phase){
        LiteraryActor found=null;
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,area(b),x->x.role()==LiteraryActor.STRANGER&&x.phase()==phase&&x.isAlive())){if(found==null)found=a;else a.discard();}
        return found;
    }
    /** Found, or made where their record last had them (or where they start); never two of anyone, and nobody remade who has gone. */
    static @Nullable LiteraryActor ensure(ServerLevel l,BlockPos b,CompoundTag world,int phase,Vec3 start){
        var a=find(l,b,phase);if(a!=null)return a;
        int s=state(world,phase);if(s==GONE||s==OUT&&rec(world,phase).getBoolean("Front"))return null;
        var r=rec(world,phase);Vec3 at=r.contains("X")?new Vec3(r.getDouble("X"),0,r.getDouble("Z")):start;
        var pos=b.offset((int)Math.floor(at.x),0,(int)Math.floor(at.z));if(!Chunks.here(l,pos)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(pos)))return null;
        a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(GoodNightOut.PLACE,null);a.appearance(LiteraryActor.STRANGER,phase);a.noPhysics=true;a.setNoGravity(true);a.setSilent(true);
        a.moveTo(b.getX()+at.x,b.getY(),b.getZ()+at.z,r.getFloat("Yaw"),0);return l.addFreshEntity(a)?a:null;
    }
    /** Where they are, from the club's corner. */
    static Vec3 rel(LiteraryActor a,BlockPos b){return a.position().subtract(b.getX(),b.getY(),b.getZ());}
    static void remember(CompoundTag world,int phase,LiteraryActor a,BlockPos b){var r=rec(world,phase);var at=rel(a,b);r.putDouble("X",at.x);r.putDouble("Z",at.z);r.putFloat("Yaw",a.getYRot());rec(world,phase,r);}
    static void stand(LiteraryActor a,BlockPos b,Vec3 at,float yaw,int gesture){a.setInvisible(false);a.moveTo(b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.setDeltaMovement(Vec3.ZERO);a.gesture(gesture);}
    static float yaw(Vec3 from,Vec3 to){return (float)(Math.atan2(to.z-from.z,to.x-from.x)*180/Math.PI)-90;}
    static void face(LiteraryActor a,BlockPos b,Vec3 toward){float y=yaw(rel(a,b),toward);a.setYRot(y);a.setYBodyRot(y);a.setYHeadRot(y);}

    // ------------------------------------------------------------------------------------------------ walking the room
    /** Nothing a body would walk into between two points (feet and head, a little to each side). Doors are walked through. 0.4.826: and so
     *  is what they are getting up from or sitting down in: with their own chair counted as in the way, no way to it was ever found, and they
     *  went to it in a straight line, through a table and whoever was sitting there. */
    public static boolean clear(ServerLevel l,BlockPos b,Vec3 from,Vec3 to){
        var d=to.subtract(from);double len=Math.hypot(d.x,d.z);if(len<1e-4)return true;var up=b.offset(BlockPos.containing(from.x,0,from.z));var down=b.offset(BlockPos.containing(to.x,0,to.z));
        double px=-d.z/len*.3,pz=d.x/len*.3;
        for(double t=0;t<=len;t+=.25){double k=t/len;double x=from.x+d.x*k,z=from.z+d.z*k;
            for(double side:new double[]{-1,0,1})for(int y=0;y<=1;y++){
                var at=b.offset((int)Math.floor(x+px*side),y,(int)Math.floor(z+pz*side));var s=l.getBlockState(at);
                if(s.getBlock() instanceof DoorBlock||GoodNightOut.fireDoor(s)||ClubBlock.is(s,ClubBlock.Kind.CHAIR)&&(at.equals(up)||at.equals(down)))continue;
                if(!s.getCollisionShape(l,at).isEmpty())return false;}}
        return true;
    }
    private static final Map<UUID,ArrayDeque<Vec3>> ROUTES=new HashMap<>();private static final Map<UUID,Long> PLANNED=new HashMap<>();
    public static void clearAll(){ROUTES.clear();PLANNED.clear();}
    /** The next point to make for on the way to a place: the place itself when the way is clear, otherwise the room's points. */
    static Vec3 next(ServerLevel l,BlockPos b,LiteraryActor a,Vec3 goal){
        var here=rel(a,b);here=new Vec3(here.x,0,here.z);
        if(clear(l,b,here,goal)){ROUTES.remove(a.getUUID());return goal;}
        // Looked for again once a second, or when they have come to the end of it; no way at all is remembered as long as any other.
        long now=l.getGameTime();var route=ROUTES.get(a.getUUID());
        if(route==null||now-PLANNED.getOrDefault(a.getUUID(),0L)>20){route=plan(l,b,here,goal);ROUTES.put(a.getUUID(),route);PLANNED.put(a.getUUID(),now);}
        while(!route.isEmpty()&&Math.hypot(route.peek().x-here.x,route.peek().z-here.z)<.3){route.poll();if(route.isEmpty())ROUTES.remove(a.getUUID());}
        return route.isEmpty()?goal:route.peek();
    }
    /** The way through the room's points, fewest first (a breadth-first search over the points that can see each other). */
    static ArrayDeque<Vec3> plan(ServerLevel l,BlockPos b,Vec3 from,Vec3 goal){
        var nodes=new ArrayList<Vec3>(List.of(ClubSite.NODES));int n=nodes.size();nodes.add(goal);
        int[] prev=new int[n+1];java.util.Arrays.fill(prev,-2);var q=new ArrayDeque<Integer>();
        for(int i=0;i<n;i++)if(clear(l,b,from,nodes.get(i))){prev[i]=-1;q.add(i);}
        int end=-1;
        while(!q.isEmpty()){int i=q.poll();if(clear(l,b,nodes.get(i),goal)){end=i;break;}
            for(int j=0;j<n;j++)if(prev[j]==-2&&clear(l,b,nodes.get(i),nodes.get(j))){prev[j]=i;q.add(j);}}
        var out=new ArrayDeque<Vec3>();if(end<0)return out;
        for(int i=end;i>=0;i=prev[i])out.addFirst(nodes.get(i));
        out.add(goal);return out;
    }
    /** A step toward a place at a pace; true when there. A door on the way is opened. Someone going to sit walks there on their feet and
     *  sits only once they are at the chair. */
    static boolean walk(ServerLevel l,BlockPos b,LiteraryActor a,Vec3 goal,double pace,int gesture){
        var here=rel(a,b);var to=next(l,b,a,goal);var d=new Vec3(to.x-here.x,0,to.z-here.z);double len=d.length();
        if(Math.hypot(goal.x-here.x,goal.z-here.z)<.2){a.gesture(gesture);return true;}
        var step=len<pace?d:d.scale(pace/len);var at=here.add(step);
        var cell=b.offset((int)Math.floor(at.x),0,(int)Math.floor(at.z));var s=l.getBlockState(cell);
        if(s.getBlock() instanceof DoorBlock&&!s.getValue(DoorBlock.OPEN))((DoorBlock)s.getBlock()).setOpen(null,l,s,cell,true);
        if(GoodNightOut.fireDoor(s)&&ClubBlock.stage(s)==0)GoodNightOut.swing(l,b,s.getValue(ClubBlock.VAR)%2==1?cell.below():cell,true);
        float y=yaw(here,to);a.moveTo(b.getX()+at.x,b.getY(),b.getZ()+at.z,y,0);a.setYBodyRot(y);a.setYHeadRot(y);a.gesture(gesture==SIT?STAND:gesture);a.setInvisible(false);
        return false;
    }

    // ------------------------------------------------------------------------------------------------ through the worst of it
    /** Where to hide, away from him: the place among the hiding places furthest from him that is not too near him. */
    static final Vec3[] HIDES={ClubSite.BEHIND_BAR,ClubSite.ALCOVE,ClubSite.KITCHEN,new Vec3(-10.5,0,-20.5),ClubSite.BAR_END};
    /** The hiding places ranked by how far each is from him, the furthest first. */
    static Vec3 hide(Vec3 from,int rank){var all=new ArrayList<>(List.of(HIDES));all.sort(java.util.Comparator.comparingDouble(h->-Math.hypot(h.x-from.x,h.z-from.z)));return all.get(Math.min(rank,all.size()-1));}
    /** A guest who stayed, through the worst of it: to a hiding place away from him (each to their own, so they do not stand in each
     *  other), on to another when he comes close, crying out when he is near, which carries to him like any other noise. */
    static void hiding(ServerLevel l,BlockPos b,CompoundTag world,int phase,LiteraryActor a,@Nullable Vec3 him){
        var r=rec(world,phase);var here=rel(a,b);int rank=1;for(int k=0;k<STAYING.length;k++)if(STAYING[k]==phase)rank=1+k;
        Vec3 spot=r.contains("HideX")?new Vec3(r.getDouble("HideX"),0,r.getDouble("HideZ")):null;
        if(spot==null||him!=null&&Math.hypot(him.x-spot.x,him.z-spot.z)<6){spot=hide(him==null?here:him,rank);r.putDouble("HideX",spot.x);r.putDouble("HideZ",spot.z);rec(world,phase,r);}
        if(walk(l,b,a,spot,HURRY,COWER)){a.gesture(COWER);if(him!=null)face(a,b,him);}
        if(him!=null&&Math.hypot(him.x-here.x,him.z-here.z)<8&&(l.getGameTime()+phase*13)%80==0&&l.random.nextInt(2)==0){
            a.say(GoodNightTexts.GUEST,GoodNightTexts.GUEST_CRIES[l.random.nextInt(GoodNightTexts.GUEST_CRIES.length)]);GoodNightOut.noise(l,b,world,rel(a,b),12);}
        remember(world,phase,a,b);
    }
    static Vec3 hide(Vec3 from){Vec3 best=HIDES[0];double far=-1;for(var h:HIDES){double d=Math.hypot(h.x-from.x,h.z-from.z);if(d>far){far=d;best=h;}}return best;}
    /** Out: the lobby, or the back lot. */
    public static boolean out(Vec3 r){return ClubSite.inLobby(r)||ClubSite.outside(r);}
    /**
     * Ruth and the bartender through the rampage and after it: hiding, being helped, crawling. Returns nothing; changes their records.
     * {@code him} is where Daniel is, from the club's corner.
     */
    static void rampage(ServerLevel l,BlockPos b,CompoundTag world,@Nullable Vec3 him,List<ServerPlayer> group){
        for(int phase:new int[]{RUTH,BARMAN}){
            int s=state(world,phase);if(s==DEAD||s==GONE)continue;
            // Once it is over, Ruth comes out from wherever she was, to him or to the hole he left (GoodNightOut.after), unless someone has an arm round her.
            if(phase==RUTH&&world.getInt("Phase")==GoodNightOut.AFTER&&helper(world,phase)==null)continue;
            var a=ensure(l,b,world,phase,ClubSite.BEHIND_BAR);if(a==null)continue;var here=rel(a,b);
            if(s==OUT){a.gesture(phase==BARMAN&&rec(world,phase).getBoolean("Hurt")?SLUMP:STAND);if(him!=null&&!rec(world,phase).getBoolean("Lot"))face(a,b,him);remember(world,phase,a,b);continue;}
            var helperId=helper(world,phase);ServerPlayer helper=null;if(helperId!=null)for(var q:group)if(q.getUUID().equals(helperId))helper=q;
            if(helperId!=null&&(helper==null||helper.position().distanceTo(a.position())>6||!helper.isAlive())){var r=rec(world,phase);r.remove("Helper");rec(world,phase,r);helper=null;
                if(helperId!=null)for(var q:group)if(q.getUUID().equals(helperId))GoodNightOut.cue(q,GoodNightTexts.LET_GO);}
            boolean hurt=rec(world,phase).getBoolean("Hurt");
            if(helper!=null){
                var hr=helper.position().subtract(b.getX(),b.getY(),b.getZ());var behind=hr.add(helper.getLookAngle().multiply(1,0,1).normalize().scale(-1.1));
                if(Math.hypot(hr.x-here.x,hr.z-here.z)>1.3)walk(l,b,a,new Vec3(behind.x,0,behind.z),hurt?LEANING:HURRY,LEAN);else a.gesture(LEAN);
                if(out(rel(a,b))){var r=rec(world,phase);r.putInt("State",OUT);r.putBoolean("Lot",ClubSite.outside(rel(a,b)));r.remove("Helper");rec(world,phase,r);GoodNightOut.saved(helper,phase);}
            } else if(phase==BARMAN&&hurt){
                // Knocked across the bar, he can only crawl, slowly, toward the end of it.
                if(rec(world,phase).getBoolean("Down")&&l.getGameTime()-rec(world,phase).getLong("DownAt")<200)a.gesture(SLUMP);else walk(l,b,a,ClubSite.BAR_END,CRAWLING,CRAWL);
            } else {
                // Away from him; moving on when he comes close.
                var r=rec(world,phase);Vec3 spot=r.contains("HideX")?new Vec3(r.getDouble("HideX"),0,r.getDouble("HideZ")):null;
                if(spot==null||him!=null&&Math.hypot(him.x-spot.x,him.z-spot.z)<6){spot=hide(him==null?here:him);r.putDouble("HideX",spot.x);r.putDouble("HideZ",spot.z);rec(world,phase,r);}
                boolean there=walk(l,b,a,spot,hurt?LIMP:HURRY,COWER);if(there){a.gesture(COWER);if(him!=null)face(a,b,him);}
                if(phase==RUTH&&him!=null&&l.getGameTime()%240==0&&l.random.nextInt(3)==0){a.say(GoodNightTexts.RUTH,GoodNightTexts.CALLS);GoodNightOut.noise(l,b,world,rel(a,b),10);}
            }
            remember(world,phase,a,b);
        }
    }
    // ------------------------------------------------------------------------------------------------ an arm round someone
    /** December 12, the owner: a reader helping Ruth or the bartender goes at their pace, so as not to leave them behind by accident;
     *  using anything lets go. The pace is a modifier on the reader's speed, kept while they help and taken off the moment they stop. */
    public static final net.minecraft.resources.ResourceLocation HELPING=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(io.github.knaitoe.theoldesthouse.TheOldestHouse.MOD_ID,"good_night_helping");
    /** A reader's own walking pace, blocks a tick, before anything changes it. */
    static final double READER_WALK=.2158;
    /** Further than this from the one they help, and the reader is all but held where they are until they catch up. */
    public static final double DRAG=2.6;
    /** The one a reader has an arm round, if anyone: Ruth or the bartender's phase, or -1. */
    public static int helping(CompoundTag world,ServerPlayer p){for(int phase:new int[]{RUTH,BARMAN})if(p.getUUID().equals(helper(world,phase)))return phase;return -1;}
    /** Each reader's pace: the slower of what they are helping, or their own; none for a reader helping nobody, wherever they are. */
    public static void weigh(net.minecraft.server.MinecraftServer s,CompoundTag world){
        BlockPos b=world.contains("Base")?BlockPos.of(world.getLong("Base")):null;var l=s.getLevel(NovelRooms.dimension(GoodNightOut.PLACE));
        for(var p:s.getPlayerList().getPlayers()){double amount=0;
            if(b!=null&&p.level()==l)for(int phase:new int[]{RUTH,BARMAN}){if(!p.getUUID().equals(helper(world,phase)))continue;var a=find(l,b,phase);if(a==null)continue;
                double pace=rec(world,phase).getBoolean("Hurt")?LEANING:HURRY;
                amount=Math.min(amount,p.distanceTo(a)>DRAG?-.9:Math.min(0,pace/READER_WALK-1));}
            pace(p,amount);}
    }
    static void pace(ServerPlayer p,double amount){
        var speed=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);if(speed==null)return;var m=speed.getModifier(HELPING);
        if(amount>=0){if(m!=null)speed.removeModifier(HELPING);return;}
        if(m!=null&&Math.abs(m.amount()-amount)<1e-3)return;if(m!=null)speed.removeModifier(HELPING);
        speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(HELPING,amount,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    /** Let go of whoever a reader has an arm round; true if they had anyone. */
    public static boolean letGo(ServerPlayer p){
        var world=GoodNightOut.world(p.server);boolean any=false;
        for(int phase:new int[]{RUTH,BARMAN})if(p.getUUID().equals(helper(world,phase))){var r=rec(world,phase);r.remove("Helper");rec(world,phase,r);any=true;}
        if(any){GoodNightOut.world(p.server,world);pace(p,0);GoodNightOut.cue(p,GoodNightTexts.LET_GO);}
        return any;
    }
    /** An arm round someone, or let go: Ruth or the bartender, within three blocks, while there is something to get them away from. */
    static boolean help(ServerPlayer p,BlockPos b,CompoundTag world,int phase,LiteraryActor a){
        int s=state(world,phase);if(s==DEAD||s==OUT||s==GONE)return false;
        var r=rec(world,phase);
        if(r.hasUUID("Helper")&&r.getUUID("Helper").equals(p.getUUID())){r.remove("Helper");rec(world,phase,r);GoodNightOut.cue(p,GoodNightTexts.LET_GO);return true;}
        if(r.hasUUID("Helper")){GoodNightOut.cue(p,"Someone already has an arm round them.");return true;}
        if(p.distanceTo(a)>3){return false;}
        r.putUUID("Helper",p.getUUID());r.putInt("State",phase==BARMAN&&r.getBoolean("Hurt")?HURT:HELPED);rec(world,phase,r);
        var answer=phase==RUTH?GoodNightTexts.R_COME:GoodNightTexts.B_COME;
        a.speaks(answer);GoodNightOut.say(p,"",answer);GoodNightOut.cue(p,GoodNightTexts.HELP);return true;
    }
    /** Struck by him: Ruth is hurt the first time and killed the second; the bartender, already down, is killed. */
    public static void struck(ServerLevel l,BlockPos b,CompoundTag world,int phase,LiteraryActor a,List<ServerPlayer> group){
        var r=rec(world,phase);
        // A guest is not hurt and left: one blow, and they are down where they were.
        if(guest(phase)){r.putInt("State",DEAD);r.remove("Stay");rec(world,phase,r);a.gesture(FALLEN);witnessed(group,a,"SawGuestDie");
            l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState()),a.getX(),a.getY()+.6,a.getZ(),18,.3,.3,.3,.1);
            return;}
        if(r.getBoolean("Hurt")){r.putInt("State",DEAD);r.remove("Helper");rec(world,phase,r);a.gesture(FALLEN);
            l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState()),a.getX(),a.getY()+.6,a.getZ(),18,.3,.3,.3,.1);
            witnessed(group,a,phase==RUTH?"SawRuthDie":"SawBarDie");
            return;}
        r.putBoolean("Hurt",true);r.putInt("State",phase==BARMAN?HURT:HIDING);rec(world,phase,r);
        l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState()),a.getX(),a.getY()+1,a.getZ(),10,.25,.3,.25,.1);
    }
    /** December 15: a death goes into the accounts of those who could see it happen, and nobody else's. */
    static void witnessed(List<ServerPlayer> group,LiteraryActor a,String key){
        for(var q:group)if(q.isAlive()&&q.level()==a.level()&&q.distanceTo(a)<32&&q.hasLineOfSight(a)){var own=GoodNightOut.own(q);if(!own.getBoolean(key)){own.putBoolean(key,true);GoodNightOut.save(q,own);}}
    }
    /** Where someone hurt has been: a trail he can follow for a while. */
    static Vec3 trail(CompoundTag world,int phase){var r=rec(world,phase);return new Vec3(r.getDouble("X"),0,r.getDouble("Z"));}
}
