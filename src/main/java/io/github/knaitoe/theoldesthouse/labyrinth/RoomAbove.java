package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.803, the Room Above (docs/design/specs/2026-12-07-new-halls-and-hazards-design.md, the owner: "A low corridor beneath an
 * occupied room. Chair legs scrape overhead, footsteps cross, and plaster falls where someone stands. Later, the ceiling opens enough
 * to reveal the underside of furniture resting directly on it. No occupant appears.").
 *
 * <p>A deep hall, two high, that doglegs twice. Its ceiling is lath and plaster ({@link LathCeilingBlock}), and over it is a real room,
 * built and furnished but out of reach. Each reader has an occupant overhead: a place on the corridor's line, never a body. It keeps
 * {@link #LEAD} steps ahead of them, its footsteps crossing the ceiling, and a chair scrapes where it stops. Where it stands, plaster
 * dust falls, and after {@link #CRACK} ticks the ceiling under it cracks and stays cracked.
 *
 * <p>Knocking on the ceiling (right-click) stops the steps; {@link #PAUSE} ticks later they come straight to stand over the reader,
 * faster, with plaster on them, and stay until the reader moves on. A reader who stands still for {@link #STILL} ticks hears the chair
 * drawn up right over their head. A crouching reader is not followed: the steps wander. In the last stretch the ceiling has come down
 * in places, and through the holes are the underside of a bed, a chair's feet, a table's foot and the edge of a rug. Nobody is ever
 * seen.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class RoomAbove {
    private RoomAbove(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.ROOM_ABOVE;
    public static final int LEAD=3,WALK=8,HURRY=4,PAUSE=30,STILL=200,CRACK=40,WANDER=100,CEILING=2;
    /** The corridor's line, from the way in to the far door, one cell a step. */
    public static final List<int[]> PATH;
    /** The corridor's cells, each with the index on the line it belongs to. */
    private static final Map<Long,Integer> CELLS=new HashMap<>();
    /** The holes in the last stretch's ceiling, each under a piece of furniture resting on the floor above. */
    public static final List<int[]> HOLES=List.of(new int[]{1,-27},new int[]{1,-30},new int[]{2,-31},new int[]{2,-33},new int[]{2,-28});
    static{
        var p=new ArrayList<int[]>();
        for(int z=-1;z>=-12;z--)p.add(new int[]{0,z});
        for(int x=-1;x>=-5;x--)p.add(new int[]{x,-12});
        for(int z=-13;z>=-24;z--)p.add(new int[]{-5,z});
        for(int x=-4;x<=1;x++)p.add(new int[]{x,-24});
        for(int z=-25;z>=-35;z--)p.add(new int[]{1,z});
        PATH=List.copyOf(p);
        for(int i=0;i<PATH.size();i++)CELLS.put(key(PATH.get(i)[0],PATH.get(i)[1]),i);
        // The corridor is two wide: each line cell's neighbour across belongs to the same step.
        for(int z=-1;z>=-12;z--)CELLS.putIfAbsent(key(1,z),index(0,z));
        for(int x=-1;x>=-5;x--)CELLS.putIfAbsent(key(x,-11),index(x,-12));
        for(int z=-11;z>=-24;z--)CELLS.putIfAbsent(key(-4,z),index(-5,Math.min(z,-13)));
        for(int x=-5;x<=2;x++)CELLS.putIfAbsent(key(x,-23),index(Math.max(-4,Math.min(x,1)),-24));
        for(int z=-23;z>=-35;z--)CELLS.putIfAbsent(key(2,z),index(1,Math.min(z,-25)));
    }
    static long key(int x,int z){return BlockPos.asLong(x,0,z);}
    private static int index(int x,int z){return CELLS.getOrDefault(key(x,z),0);}
    /** Whether (x, z) is in the corridor. */
    public static boolean corridor(int x,int z){return CELLS.containsKey(key(x,z));}
    /** The step on the line nearest a reader at (x, z) in the corridor, or -1 outside it. */
    public static int step(int x,int z){var i=CELLS.get(key(x,z));return i==null?-1:i;}

    // ---- the occupant ----

    public enum Event { NONE, STEP, SCRAPE, STAND }
    /** How rarely a step ahead becomes a pause. */
    public static final int PAUSE_ONE_IN=40;
    /** One reader's occupant overhead: where it is on the line, and what it is doing. */
    public static final class Occupant {
        public int at,wait,knock=-1,stood,wanderTo,wanderFor,lead=LEAD;public boolean summoned,moving,arrived,wavers;
        public Occupant(int at){this.at=at;}
        /** One with its own way of keeping ahead: a step nearer or further than {@link #LEAD}, and now and then a pause. */
        public static Occupant of(int at,RandomSource random){var o=new Occupant(at);o.lead=LEAD-1+random.nextInt(3);o.wavers=true;return o;}
    }
    /**
     * One tick of an occupant, for a reader at step {@code reader}: stopped for a while after a knock, then coming to stand over them; over
     * them if they have stood still long; wandering if they crouch; otherwise {@link #LEAD} steps ahead of them.
     */
    public static Event step(Occupant o,int reader,boolean crouching,boolean stillLong,RandomSource random){
        if(o.knock>0){o.knock--;if(o.knock==0){o.summoned=true;o.arrived=false;}o.moving=false;return Event.NONE;}
        if(o.summoned&&o.arrived&&Math.abs(reader-o.at)>LEAD)o.summoned=false;
        int target;
        // Crouching keeps them off however long the reader keeps still; only a knock brings them over a crouching reader.
        if(o.summoned||stillLong&&!crouching)target=reader;
        else if(crouching){
            if(--o.wanderFor<=0||Math.abs(o.wanderTo-reader)<=LEAD){o.wanderTo=wander(reader,random);o.wanderFor=WANDER;}
            target=o.wanderTo;
        }else target=Math.min(PATH.size()-1,reader+o.lead);
        if(o.wait>0){o.wait--;return Event.NONE;}
        // Now and then, keeping ahead, it stops a moment, as somebody does who has forgotten what they came for.
        if(o.wavers&&!o.summoned&&!crouching&&o.at!=target&&random.nextInt(PAUSE_ONE_IN)==0){o.wait=WALK*3;return Event.NONE;}
        if(o.at==target){
            if(o.summoned)o.arrived=true;
            o.stood++;
            if(o.moving){o.moving=false;return Event.SCRAPE;}
            return Event.STAND;
        }
        o.at+=Integer.signum(target-o.at);o.stood=0;o.moving=true;o.wait=(o.summoned?HURRY:WALK)-1;
        return Event.STEP;
    }
    private static int wander(int reader,RandomSource random){
        for(int i=0;i<8;i++){int t=random.nextInt(PATH.size());if(Math.abs(t-reader)>LEAD+2)return t;}
        return reader<PATH.size()/2?PATH.size()-1:0;
    }

    private static final Map<UUID,Occupant> OCCUPANTS=new HashMap<>();
    private static final Map<UUID,Vec3> LAST=new HashMap<>();
    private static final Map<UUID,Integer> STILL_FOR=new HashMap<>();
    public static Occupant occupant(UUID reader){return OCCUPANTS.get(reader);}
    public static void forget(){OCCUPANTS.clear();LAST.clear();STILL_FOR.clear();}

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){tick(e.getServer());}
    public static void tick(MinecraftServer server){
        if(OCCUPANTS.isEmpty()&&server.getTickCount()%10!=0)return;
        update(server);
    }
    /** Picks up the readers in the corridor and moves each one's occupant a tick. */
    public static void update(MinecraftServer server){
        var origin=HouseSavedData.get(server).houseOrigin();if(origin==null)return;
        var b=LabyrinthPlaces.base(origin,PLACE);var l=server.getLevel(NovelRooms.dimension(PLACE));if(b==null||l==null)return;
        var here=new HashSet<UUID>();
        steam(l,b,server.getTickCount());
        for(var p:server.getPlayerList().getPlayers()){
            if(p.level()!=l||p.isSpectator()||!p.isAlive())continue;
            int x=p.getBlockX()-b.getX(),z=p.getBlockZ()-b.getZ(),i=step(x,z);
            if(i<0||Math.abs(p.getY()-b.getY())>1.5)continue;
            here.add(p.getUUID());
            var o=OCCUPANTS.computeIfAbsent(p.getUUID(),u->Occupant.of(Math.min(PATH.size()-1,i+LEAD),l.random));
            var last=LAST.put(p.getUUID(),p.position());
            int still=last!=null&&last.distanceToSqr(p.position())<.0025?STILL_FOR.merge(p.getUUID(),1,Integer::sum):0;
            if(still==0)STILL_FOR.put(p.getUUID(),0);
            act(l,b,o,p,step(o,i,p.isCrouching(),still>=STILL,l.random));
        }
        OCCUPANTS.keySet().retainAll(here);LAST.keySet().retainAll(here);STILL_FOR.keySet().retainAll(here);
    }
    /** Where the cup stands on the table in the room above. */
    public static final int[] CUP={2,-33};
    /** The cup is still warm: a reader who gets up into the room above, by any means, sees it steam. Nobody is there. */
    public static boolean steam(ServerLevel l,BlockPos b,int tick){
        if(tick%15!=0)return false;
        var cup=b.offset(CUP[0],CEILING+2,CUP[1]);
        if(l.getNearestPlayer(cup.getX()+.5,cup.getY(),cup.getZ()+.5,12,false)==null)return false;
        l.sendParticles(ParticleTypes.WHITE_SMOKE,cup.getX()+.5,cup.getY()+.45,cup.getZ()+.5,1,.03,.02,.03,.005);
        return true;
    }
    /** What an occupant's tick sounds and looks like from below. */
    /** The most steps or scrapes heard overhead in one tick, however many readers are below; steps together in one place are one. */
    public static final int LOUDEST=2;
    private static final List<double[]> HEARD_NOW=new ArrayList<>();private static long heardTick=Long.MIN_VALUE;
    /** Whether a sound overhead here can be heard this tick: not when one already sounds within two blocks, nor past {@link #LOUDEST}. */
    static boolean room(ServerLevel l,double x,double z){
        long now=l.getGameTime();if(now!=heardTick){heardTick=now;HEARD_NOW.clear();}
        if(HEARD_NOW.size()>=LOUDEST)return false;
        for(var h:HEARD_NOW)if(Math.hypot(h[0]-x,h[1]-z)<2)return false;
        HEARD_NOW.add(new double[]{x,z});return true;
    }
    /** Returns whether it was heard. */
    public static boolean act(ServerLevel l,BlockPos b,Occupant o,ServerPlayer reader,Event e){
        var c=PATH.get(o.at);double x=b.getX()+c[0]+.5,y=b.getY()+CEILING+.9,z=b.getZ()+c[1]+.5;var dust=new BlockParticleOption(ParticleTypes.FALLING_DUST,HallwayVariants.plaster());
        if((e==Event.STEP||e==Event.SCRAPE)&&!room(l,x,z)){if(e==Event.SCRAPE&&o.summoned)l.sendParticles(dust,reader.getX(),reader.getY()+2,reader.getZ(),24,.4,.05,.4,0);return false;}
        switch(e){
            case STEP->{l.playSound(null,x,y,z,SoundEvents.WOOD_STEP,SoundSource.BLOCKS,o.summoned?1F:.8F,.6F+l.random.nextFloat()*.1F);l.sendParticles(dust,x,y-1,z,2,.3,0,.3,0);}
            case SCRAPE->{l.playSound(null,x,y,z,SoundEvents.GRINDSTONE_USE,SoundSource.BLOCKS,.35F,1.7F);l.playSound(null,x,y,z,SoundEvents.WOOD_HIT,SoundSource.BLOCKS,.6F,.5F);
                if(o.summoned)l.sendParticles(dust,reader.getX(),reader.getY()+2,reader.getZ(),24,.4,.05,.4,0);}
            case STAND->{
                if(o.stood%10==0)l.sendParticles(dust,x,y-1,z,4,.35,0,.35,0);
                if(o.stood==CRACK)crack(l,b,c[0],c[1]);
            }
            default->{}
        }
        return e==Event.STEP||e==Event.SCRAPE;
    }
    static void crack(ServerLevel l,BlockPos b,int x,int z){
        var at=b.offset(x,CEILING,z);var s=l.getBlockState(at);
        if(LathCeilingBlock.is(s)&&!s.getValue(LathCeilingBlock.CRACKED)){l.setBlock(at,s.setValue(LathCeilingBlock.CRACKED,true),3);l.playSound(null,at,SoundEvents.STONE_HIT,SoundSource.BLOCKS,.6F,.6F);}
    }
    /** A knock on the ceiling from below: the steps stop, then come. Returns whether it was this corridor's ceiling. */
    public static boolean knock(ServerLevel l,BlockPos at,ServerPlayer reader){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return false;
        var b=LabyrinthPlaces.base(origin,PLACE);if(b==null||at.getY()-b.getY()!=CEILING||!corridor(at.getX()-b.getX(),at.getZ()-b.getZ()))return false;
        var o=OCCUPANTS.computeIfAbsent(reader.getUUID(),u->new Occupant(Math.min(PATH.size()-1,Math.max(0,step(at.getX()-b.getX(),at.getZ()-b.getZ()))+LEAD)));
        o.knock=PAUSE;o.summoned=false;o.wait=0;
        l.playSound(null,at,SoundEvents.WOOD_HIT,SoundSource.BLOCKS,.9F,.9F);l.playSound(null,at.below(),SoundEvents.WOOD_HIT,SoundSource.BLOCKS,.9F,.85F);
        return true;
    }

    // ---- the place ----

    public static void build(ServerLevel l,BlockPos b){
        var dark=HallwayVariants.dark();var floor=HallwayVariants.darkFloor();var boards=Blocks.DARK_OAK_PLANKS.defaultBlockState();
        var r=PLACE.room();HallwayVariants.box(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0,dark);
        // The room above: the whole of the hall's width, its floor the corridor's ceiling.
        HallwayVariants.box(l,b,-6,CEILING+1,-35,3,CEILING+3,-1,HallwayVariants.air());
        HallwayVariants.box(l,b,-6,CEILING,-35,3,CEILING,-1,boards);
        for(var e:CELLS.keySet()){var c=BlockPos.of(e);
            HallwayVariants.set(l,b,c.getX(),0,c.getZ(),HallwayVariants.air());HallwayVariants.set(l,b,c.getX(),1,c.getZ(),HallwayVariants.air());
            HallwayVariants.set(l,b,c.getX(),-1,c.getZ(),floor);HallwayVariants.set(l,b,c.getX(),CEILING,c.getZ(),LathCeilingBlock.of(false));}
        HallwayVariants.box(l,b,1,0,-35,1,1,-35,HallwayVariants.air());
        // Its furniture, set as it is lived in: a bed, a chair at a table with a cup on it, a rug, a lamp lit, and along the way a chair
        // where the steps stop.
        // 0.4.839: a double bed, its heads side by side and its feet north of them; there had been two heads, corner to corner.
        for(int x=1;x<=2;x++)for(int foot=0;foot<=1;foot++)HallwayVariants.set(l,b,x,CEILING+1,-30-foot,VacantBlock.of(VacantBlock.Kind.BED,Direction.NORTH,foot));
        HallwayVariants.set(l,b,1,CEILING+1,-27,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.EAST));
        // 0.4.827: a table a whole block high, so that the cups stand on it; they had hung over a lower one.
        HallwayVariants.set(l,b,2,CEILING+1,-33,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FORMICA_TABLE,Direction.NORTH));
        HallwayVariants.set(l,b,CUP[0],CEILING+2,CUP[1],PlaceForYouBlock.of(PlaceForYouBlock.Kind.CUPS,Direction.NORTH));
        HallwayVariants.set(l,b,2,CEILING+1,-28,VacantBlock.of(VacantBlock.Kind.RUG,Direction.NORTH));
        HallwayVariants.set(l,b,3,CEILING+1,-29,VacantBlock.of(VacantBlock.Kind.LAMP,Direction.WEST));
        HallwayVariants.set(l,b,-5,CEILING+1,-18,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.SOUTH));
        HallwayVariants.set(l,b,-6,CEILING+1,-6,VacantBlock.of(VacantBlock.Kind.DRESSER,Direction.EAST)); // 0.4.841: with its back to the wall; it had stood three blocks out from it
        for(var h:HOLES)HallwayVariants.set(l,b,h[0],CEILING,h[1],HallwayVariants.air());
        // A few lamps low in the walls, and the far door's passage.
        for(int[] w:new int[][]{{-1,-4},{-2,-13},{-6,-20},{3,-26},{0,-34}})HallwayVariants.set(l,b,w[0],0,w[1],TrialBlock.of(TrialBlock.Kind.STILL_LAMP,1));
    }
}
