package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.777, Until Evening, part 7 (docs/UNTIL_EVENING_0_4_777.md): day 19.
 *
 * At its dawn the quiet camp is gone and the poor camp is down to Lyle (LowryDeaths). Ashby's bin is the only one lit (LowryFire). The
 * staff door is shut, fast to the waiting room and open from inside (LowryStaff), with smoke at its foot on the waiting room side. Behind
 * it the break room holds a camp grill and a stockpot on the counter by the kettle, coats and shoes in a pile in the corner by the
 * lockers, and the couch made up as a bed. Nothing there is named for what it is.
 *
 * At day time {@link #RUDD_OUT} the door opens from inside and Rudd comes out for Lyle, Cope and Dena behind him: "Lyle. Come on, son.
 * There's room inside." A reader standing in front of Lyle while they come, or for a few seconds after Rudd reaches him, makes a stand
 * (own "StoodLyle", 0.4.799; "Stood" before, which a stand in a beating also counted); one is enough. With a stand, Ro walks over and stands beside them, each reader who stood is beaten down across their own
 * chair, and so is Ro; Rudd: "Suit yourself. That one'll do." They take Ro back through the door, and Lyle sits back down. Without one,
 * Lyle gets up and goes with them. 0.4.794: with Ro gone, the strongest upright of Odile and Mrs. Tran comes in his place
 * ({@link #taker}); with nobody, the readers are beaten down all the same and Lyle goes. Whoever goes through the door is gone, taken, and it shuts behind them.
 *
 * A little after, Benny walks to Ashby's bin with plates from the fire. To each reader who comes to him, not at Rudd's table: "It's Walt.
 * He said yes. He said you'd know he meant it." The plate is theirs, not lent: eaten it fills them (own "AtePlate"); set down it is
 * recorded once (own "PlateDown"); held out to one of the living they take it and eat (own "PlateGiven"); it burns on the camp's bin.
 *
 * Two minutes after, the loudspeaker says the bay doors are open. The lights come on, all of them; the bay doors roll up; the staff door
 * stands open; coach B is running in the bay with its door open and the day-1 driver at the wheel.
 */
public final class LowryLast {
    private LowryLast(){}
    /** How often the smoke rises at the staff door's foot, and how often the room is looked at again. */
    static final int SMOKE_EVERY=10,KEEP_EVERY=20;

    /** At the dawn into day 19, after the deaths, the staff door and the bins: the break room as day 19 has it. */
    static void dawn(ServerLevel l,UntilEvening.Run r){if(r.day>=UntilEvening.LAST)keep(l,r);}
    /** Each tick of day 19 (UntilEvening's days): smoke at the shut door's foot until the doors open; the room kept as day 19 has it. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.day<UntilEvening.LAST||!r.bayDown)return;
        if(r.tick%KEEP_EVERY==11)keep(l,r);
        rudd(l,r,in);benny(l,r);doors(l,r,in);
        if(r.tick%SMOKE_EVERY==0&&r.doorsAt<0&&!in.isEmpty()){
            var at=r.base.offset(LowrySite.STAFF_DOOR);
            if(Chunks.here(l,at)&&!LowryStaff.open(l,r))l.sendParticles(ParticleTypes.SMOKE,at.getX()+1.05,at.getY()+.05,at.getZ()+.5,3,.02,.02,.3,.005);
        }
    }
    /** The break room on day 19: the grill (0.4.794: with meat on it) and the stockpot on the counter, the coat pile by the lockers, the
     * couch made up; 0.4.794: and a table, where the last of Gannett's crowd lies cut (LowryGannett). */
    static void keep(ServerLevel l,UntilEvening.Run r){
        put(l,r,LowrySite.GRILL,LowryBlock.of(LowryBlock.Kind.GRILL,Direction.SOUTH,1));
        for(int x=0;x<2;x++)put(l,r,LowrySite.TABLE.east(x),LowryBlock.of(LowryBlock.Kind.KIOSK_COUNTER,Direction.SOUTH,0));
        put(l,r,LowrySite.STOCKPOT,LowryBlock.of(LowryBlock.Kind.STOCKPOT,Direction.SOUTH,0));
        put(l,r,LowrySite.COAT_PILE,LowryBlock.of(LowryBlock.Kind.COAT_PILE,Direction.EAST,0));
        for(int x=0;x<2;x++)put(l,r,LowrySite.COUCH.east(x),LowryBlock.of(LowryBlock.Kind.COUCH,Direction.NORTH,1));
    }
    /** For the next party (UntilEvening's tidy): day 19's room put away, the grill, the stockpot and the coats gone, the couch bare. */
    static void tidy(ServerLevel l,BlockPos b){
        for(var at:new BlockPos[]{LowrySite.GRILL,LowrySite.STOCKPOT,LowrySite.COAT_PILE,LowrySite.TABLE,LowrySite.TABLE.east()}){
            var c=b.offset(at);if(Chunks.here(l,c)&&!l.getBlockState(c).isAir())l.setBlock(c,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
        }
        for(int x=0;x<2;x++){var c=b.offset(LowrySite.COUCH.east(x));if(!Chunks.here(l,c))continue;var s=l.getBlockState(c);if(LowryBlock.is(s,LowryBlock.Kind.COUCH)&&LowryBlock.stage(s)!=0)l.setBlock(c,s.setValue(LowryBlock.STAGE,0),Block.UPDATE_CLIENTS);}
    }
    private static void put(ServerLevel l,UntilEvening.Run r,BlockPos at,BlockState s){
        var c=r.base.offset(at);if(Chunks.here(l,c)&&!l.getBlockState(c).equals(s))l.setBlock(c,s,Block.UPDATE_CLIENTS);
    }

    // ------------------------------------------------------------------------------------------------ Rudd comes for Lyle
    /** The day time Rudd comes out; how long after he reaches Lyle a stand can still be made; how near Lyle a reader stands in front of
     * him; how long the beating holds them; how long any one step may run before everyone is set where it ends. */
    public static final int RUDD_OUT=600;
    static final int STAND_WAIT=100,BEATEN=60,STEP_LONGEST=900;
    static final double STAND_REACH=2.5;
    /** Rudd's steps (Run.rudd, -1 before he comes out): out to Lyle, at Lyle, Ro coming over, the beating, back through the door, done. */
    static final int OUT=0,AT=1,RO_COMES=2,BEAT=3,BACK=4,DONE=5;
    /** Cope's and Dena's starts behind Rudd's, in ticks. */
    private static final int COPE_AFTER=15,DENA_AFTER=30;
    /** Their way out of the break room and round the north end of the Ashby rows (from the copy's base), Benny's way backward. */
    private static final Vec3 INSIDE=new Vec3(-17.5,0,-166.5),DOOR_OUT=new Vec3(-14.5,0,-166.5);
    private static final Vec3[] WAY={INSIDE,DOOR_OUT,new Vec3(-14.5,0,-172.5),new Vec3(-12.5,0,-172.5),new Vec3(-12.5,0,-171.5),new Vec3(-10.5,0,-171.5)};
    /** Where each stands before Lyle, facing him, Rudd nearest; where Ro stands beside the reader; Lyle's step out of his row. */
    private static final Vec3 RUDD_AT=new Vec3(7.3,0,-171.2),COPE_AT=new Vec3(6,0,-170.5),DENA_AT=new Vec3(8.6,0,-170.5),RO_AT=new Vec3(6.2,0,-172.5),
        LYLE_OUT=new Vec3(7.3,0,-172.3);
    private static final Vec3[] RUDD_WAY=then(WAY,RUDD_AT),COPE_WAY=then(WAY,COPE_AT),DENA_WAY=then(WAY,DENA_AT),
        RO_WAY={new Vec3(-10.5,0,-168.3),new Vec3(-10.5,0,-171.5),RO_AT},BACK_WAY=back(),LYLE_BACK=then(new Vec3[]{LYLE_OUT},BACK_WAY);
    private static Vec3[] then(Vec3[] a,Vec3... b){var out=java.util.Arrays.copyOf(a,a.length+b.length);System.arraycopy(b,0,out,a.length,b.length);return out;}
    private static Vec3[] back(){var out=new Vec3[WAY.length];for(int i=0;i<WAY.length;i++)out[i]=WAY[WAY.length-1-i];return out;}
    private static Vec3 world(BlockPos b,Vec3 local){return local.add(b.getX(),b.getY(),b.getZ());}

    /** For tests and part 8: 0 before the stand is settled, 1 if a reader stood in front of Lyle, 2 if nobody did. */
    public static int stand(BlockPos b){var r=UntilEvening.run(b);return r==null?0:r.stand;}
    /** Whether one of Lowry's people is in Rudd's coming for Lyle, and left alone by LowryPeople.ensure until it is done. */
    static boolean busy(UntilEvening.Run r,int who){
        return r.rudd>=OUT&&r.rudd<DONE&&(who==LowryPeople.RUDD||who==LowryPeople.COPE||who==LowryPeople.DENA||who==LowryPeople.LYLE||r.ruddTakes>=0&&who==r.ruddTakes)
            ||who==LowryPeople.BENNY&&r.plate>=0&&r.leg==LowryRide.Leg.AT_BAY&&!LowryBeat.down(r,who);
    }
    private static void step(UntilEvening.Run r,int to){r.rudd=to;r.ruddLeg=r.now;java.util.Arrays.fill(r.walkAt,0);}
    /** One tick of {@code who} along {@code way} (Run.walkAt keeps how far, Run.ruddLeg when the step began); true once at its end, or
     * once the step has run {@link #STEP_LONGEST}, when they are set there. */
    private static boolean along(ServerLevel l,UntilEvening.Run r,int who,Vec3[] way){return along(l,r,who,way,r.ruddLeg);}
    private static boolean along(ServerLevel l,UntilEvening.Run r,int who,Vec3[] way,long leg){
        var a=LowryPeople.find(l,r.base,who);if(a==null){r.walkAt[who]=way.length;return true;}
        if(r.walkAt[who]>=way.length)return true;
        if(a.gesture()!=LowryPeople.STAND)a.gesture(LowryPeople.STAND);
        if(r.now-leg>=STEP_LONGEST){var end=world(r.base,way[way.length-1]);a.moveTo(end.x,end.y,end.z,a.getYRot(),0);r.walkAt[who]=way.length;return true;}
        if(SceneFootpaths.walk(a,world(r.base,way[r.walkAt[who]]),LowryPeople.PACE))r.walkAt[who]++;
        return r.walkAt[who]>=way.length;
    }
    /** Someone standing at the end of their way, turned to Lyle (north). */
    private static void facing(ServerLevel l,UntilEvening.Run r,int who,int gesture){
        var a=LowryPeople.find(l,r.base,who);if(a==null)return;float yaw=Direction.NORTH.toYRot();
        a.moveTo(a.getX(),a.getY(),a.getZ(),yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.gesture(gesture);
    }
    /** A line said aloud, if anyone is near enough to hear it. */
    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }
    /** Lyle's seat, where the readers stand in front of him (from the copy's base). */
    private static Vec3 lyle(UntilEvening.Run r){var s=LowryPeople.spot(UntilEvening.state(r),LowryPeople.LYLE);return s==null?new Vec3(7.27,0,-173.5):s.at();}
    /** Each reader standing in front of Lyle now: alive, up, committed, off the coaches and within {@link #STAND_REACH} of his seat. */
    private static void stands(UntilEvening.Run r,List<ServerPlayer> in){
        var at=world(r.base,lyle(r));
        for(var p:in){
            if(!p.isAlive()||p.isSpectator()||p.isSleeping()||!r.committed.contains(p.getUUID()))continue;
            if(LowryCoach.aboard(r.base.offset(LowrySite.B),p.position())||LowryCoach.aboard(r.base.offset(UntilEvening.origin('R')),p.position()))continue;
            if(p.position().distanceTo(at)<=STAND_REACH)r.stood.add(p.getUUID());
        }
    }
    /** Day 19's Rudd: out at {@link #RUDD_OUT}, to Lyle, the stand or none, and back through the door with Ro or with Lyle. */
    private static void rudd(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.rudd==DONE||r.doorsAt>=0)return;
        if(r.rudd<OUT){if(r.dayT()<RUDD_OUT)return;step(r,OUT);LowryStaff.letIn(l,r);UntilEvening.save(l,r);}
        long t=r.now-r.ruddLeg;
        switch(r.rudd){
            case OUT->{
                stands(r,in);
                holdDoor(l,r,LowryPeople.RUDD,RUDD_WAY,LowryPeople.COPE,COPE_WAY,LowryPeople.DENA,DENA_WAY);
                boolean rudd=along(l,r,LowryPeople.RUDD,RUDD_WAY);
                if(t>=COPE_AFTER)along(l,r,LowryPeople.COPE,COPE_WAY);
                if(t>=DENA_AFTER)along(l,r,LowryPeople.DENA,DENA_WAY);
                if(rudd){
                    // Cope and Dena keep walking on to their places; the step's clock runs on from the start.
                    r.rudd=AT;r.ruddAt=r.now;
                    facing(l,r,LowryPeople.RUDD,LowryPeople.STAND);say(l,r,LowryPeople.RUDD,LowryTexts.RUDD_LYLE);
                    var lyle=LowryPeople.find(l,r.base,LowryPeople.LYLE);if(lyle!=null)lyle.gesture(LowryPeople.STAND);
                    UntilEvening.save(l,r);
                }
            }
            case AT->{
                stands(r,in);
                holdDoor(l,r,LowryPeople.COPE,COPE_WAY,LowryPeople.DENA,DENA_WAY);
                if(along(l,r,LowryPeople.COPE,COPE_WAY))facing(l,r,LowryPeople.COPE,LowryPeople.STAND);
                if(along(l,r,LowryPeople.DENA,DENA_WAY))facing(l,r,LowryPeople.DENA,LowryPeople.STAND);
                if(r.now-r.ruddAt<STAND_WAIT)return;
                decide(l,r,in);
            }
            case RO_COMES->{if(r.ruddTakes<0||along(l,r,r.ruddTakes,way(r.ruddTakes)))beat(l,r,in);}
            case BEAT->{
                if(t<BEATEN)return;step(r,BACK);
                if(taken(r)!=LowryPeople.LYLE){var lyle=LowryPeople.find(l,r.base,LowryPeople.LYLE);if(lyle!=null)lyle.gesture(LowryPeople.SIT);}
                UntilEvening.save(l,r);
            }
            case BACK->{
                int taken=taken(r);var theirs=taken==LowryPeople.LYLE?LYLE_BACK:BACK_WAY;
                holdDoor(l,r,LowryPeople.RUDD,BACK_WAY,LowryPeople.COPE,BACK_WAY,LowryPeople.DENA,BACK_WAY,taken,theirs);
                boolean all=along(l,r,LowryPeople.RUDD,BACK_WAY)&along(l,r,LowryPeople.COPE,BACK_WAY)&along(l,r,LowryPeople.DENA,BACK_WAY)
                    &along(l,r,taken,theirs);
                if(!all)return;
                LowryDeaths.take(r,taken);var a=LowryPeople.find(l,r.base,taken);if(a!=null)a.discard();
                LowryStaff.shutBehind(l,r);r.rudd=DONE;r.settledAt=r.now;UntilEvening.save(l,r);
            }
            default->{}
        }
    }
    /** The door held open while any of them (pairs of who and way) is still to go through it: their next point is either side of it. */
    private static void holdDoor(ServerLevel l,UntilEvening.Run r,Object... whoAndWay){
        for(int k=0;k+1<whoAndWay.length;k+=2){
            int who=(Integer)whoAndWay[k];var way=(Vec3[])whoAndWay[k+1];int i=r.walkAt[who];
            if(i<way.length&&(way[i]==INSIDE||way[i]==DOOR_OUT)&&LowryPeople.find(l,r.base,who)!=null){LowryStaff.letIn(l,r);return;}
        }
    }
    /** 0.4.794: whom Rudd takes in Lyle's place: Ro, living, not dying and, since 0.4.826, not lying beaten; else the stronger of Odile and
     * Mrs. Tran, living, not dying and not lying beaten (Mrs. Tran between equals); else nobody (-1). */
    static int taker(UntilEvening.Run r){
        if(!LowryDeaths.gone(r,LowryPeople.RO)&&!r.dying.containsKey(LowryPeople.RO)&&!LowryBeat.down(r,LowryPeople.RO))return LowryPeople.RO;
        int best=-1;
        for(int w:new int[]{LowryPeople.TRAN,LowryPeople.ODILE}){
            if(LowryDeaths.gone(r,w)||r.dying.containsKey(w)||LowryBeat.down(r,w))continue;
            if(best<0||LowryCarry.strength(r,w)>LowryCarry.strength(r,best))best=w;
        }
        return best;
    }
    /** Who goes back through the door: the one taken in Lyle's place after a stand, else Lyle. */
    private static int taken(UntilEvening.Run r){return r.stand==1&&r.ruddTakes>=0?r.ruddTakes:LowryPeople.LYLE;}
    /** The way over to the reader standing in front of Lyle: Ro's, or from the front of another's seat. */
    private static Vec3[] way(int who){
        if(who==LowryPeople.RO)return RO_WAY;
        return new Vec3[]{new Vec3(-10.5,0,LowryBeat.fellAt(who).at().z),new Vec3(-10.5,0,-171.5),RO_AT};
    }
    /** {@link #STAND_WAIT} after Rudd reached Lyle: the readers still there who stood in front of him make the stand. */
    private static void decide(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        var d=LabyrinthData.get(l.getServer());boolean any=false;
        for(var p:in){
            if(!r.stood.contains(p.getUUID())||!p.isAlive())continue;any=true;
            var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);own.putInt("StoodLyle",1);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        }
        if(!any)r.stood.clear();
        r.stand=any?1:2;r.ruddTakes=any?taker(r):-1;step(r,any?RO_COMES:BACK);UntilEvening.save(l,r);
    }
    /** Ro (or whoever comes in his place) beside the reader: each who stood is beaten down across their own chair, and so is the one beside
     * them where they stand; Rudd takes them instead. With nobody to take, the readers are beaten down and Rudd takes Lyle after all. */
    private static void beat(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        for(var p:in)if(r.stood.contains(p.getUUID())&&p.isAlive()){
            l.playSound(null,p.getX(),p.getY(),p.getZ(),LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,1F);UntilEvening.down(l,r,p);
        }
        var ro=r.ruddTakes<0?null:LowryPeople.find(l,r.base,r.ruddTakes);
        if(ro!=null){ro.gesture(LowryPeople.DOWN);l.playSound(null,ro.getX(),ro.getY(),ro.getZ(),LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F);}
        say(l,r,LowryPeople.RUDD,r.ruddTakes<0?LowryTexts.RUDD_NOBODY:LowryTexts.RUDD_RO);
        step(r,BEAT);UntilEvening.save(l,r);
    }

    // ------------------------------------------------------------------------------------------------ Benny's plate
    /** How long after the stand is settled Benny gets up with the plates. */
    static final int PLATE_AT=400;
    /** Benny's way from his chair to Ashby's bin, where he stands facing the rows (from the copy's base). */
    private static final Vec3[] BENNY_WAY={new Vec3(-10.5,0,-167.3),new Vec3(-10.5,0,-171.6),new Vec3(-11.5,0,-171.8)};
    /** The plate's custom data: the run it was brought in. */
    public static final String PLATE_RUN="LowryPlateRun";

    /** Whether a thing is Benny's plate. */
    public static boolean plate(ItemStack s){return s.is(LowryRegistry.PLATE.get());}
    /** Whether a thing is Benny's plate as the given stay brought it. One from another stay counts for nothing in this one. */
    static boolean ours(ItemStack s,long run){
        if(!plate(s)||run==0)return false;var d=s.get(DataComponents.CUSTOM_DATA);
        return d!=null&&d.copyTag().getLong(PLATE_RUN)==run;
    }
    /** For tests: whether Rudd's coming for Lyle is over. */
    public static boolean settled(BlockPos b){var r=UntilEvening.run(b);return r!=null&&r.settledAt>=0;}
    /** For tests: whether the plates are out: Benny stands by Ashby's bin with them, or lies where he was beaten down. */
    public static boolean bennyAtBin(BlockPos b){var r=UntilEvening.run(b);return r!=null&&r.plate==1;}
    private static ItemStack plateOf(UntilEvening.Run r){
        var s=new ItemStack(LowryRegistry.PLATE.get());CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putLong(PLATE_RUN,r.id));return s;
    }
    /** Day 19, {@link #PLATE_AT} after the stand is settled: Benny gets up, walks to Ashby's bin and stands by it, facing the rows. 0.4.826:
     * beaten down that day he stays on the floor, and the plate is had from him there. */
    private static void benny(ServerLevel l,UntilEvening.Run r){
        if(r.settledAt<0||r.plate==1)return;
        if(r.plate<0){if(r.now-r.settledAt<PLATE_AT)return;r.plate=0;r.walkAt[LowryPeople.BENNY]=0;r.plateLeg=r.now;UntilEvening.save(l,r);}
        if(LowryBeat.down(r,LowryPeople.BENNY)){r.plate=1;r.plateAt=r.now;UntilEvening.save(l,r);return;}
        if(!along(l,r,LowryPeople.BENNY,BENNY_WAY,r.plateLeg))return;
        var a=LowryPeople.find(l,r.base,LowryPeople.BENNY);
        if(a!=null){float yaw=Direction.SOUTH.toYRot();a.moveTo(a.getX(),a.getY(),a.getZ(),yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.gesture(LowryPeople.STAND);}
        r.plate=1;r.plateAt=r.now;UntilEvening.save(l,r);
    }
    /**
     * A hand on one of them on day 19. Holding the plate, it is handed on: a living person takes it and eats (own "PlateGiven", who + 1).
     * Otherwise a hand on Benny by the bin, by a committed reader: a plate for a reader with none this stay ("It's Walt. He said yes. He
     * said you'd know he meant it.", own "Plate"), dropped at their feet if their hands are full; at Rudd's table, "You've eaten."; with one
     * already, "That one's yours." True when the hand was taken.
     */
    static boolean hand(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        if(r.day<UntilEvening.LAST)return false;int who=LowryPeople.who(a);
        if(who<0||LowryDeaths.gone(r,who))return false;
        var held=p.getMainHandItem();
        if(ours(held,r.id)&&who!=LowryPeople.DRIVER&&who!=LowryPeople.CLERK){
            held.shrink(1);own.putInt("PlateGiven",who+1);
            if(who<LowryBox.SIX)r.need[who]=LowryHunger.MAX;
            var line=LowryPeople.ashby(who)?LowryTexts.left(r,LowryTexts.THANKS[who]):LowryTexts.THANKS_ANYONE;a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
            UntilEvening.save(p.serverLevel(),r);return true;
        }
        if(who!=LowryPeople.BENNY||r.plate!=1||!r.committed.contains(p.getUUID()))return false;
        String line;
        if(r.table.contains(p.getUUID()))line=LowryTexts.PLATE_TABLE;
        else if(own.getInt("Plate")>0)line=LowryTexts.PLATE_HAD;
        else{line=LowryTexts.PLATE;own.putInt("Plate",1);var s=plateOf(r);if(!p.getInventory().add(s))p.drop(s,false);}
        a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);return true;
    }
    /** The plate eaten in the place: the gauge filled; own "AtePlate". True when it was this stay's plate. */
    static boolean ate(ServerPlayer p,ItemStack s,CompoundTag own){
        if(!ours(s,own.getLong("LowryRun")))return false;
        own.putInt(LowryHunger.GAUGE,LowryHunger.MAX);own.putInt("AtePlate",1);p.getFoodData().setFoodLevel(LowryHunger.MAX);return true;
    }
    /** This stay's plate set down (tossed): own "PlateDown", once. */
    static void setDown(ServerPlayer p,ItemStack s){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if(ours(s,own.getLong("LowryRun"))&&own.getInt("PlateDown")==0){own.putInt("PlateDown",1);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);}
    }

    // ------------------------------------------------------------------------------------------------ the doors
    /** How long after Benny reaches the bin the bay doors open; how often coach B's exhaust smokes once they have. */
    public static final int DOORS_AFTER=2400;static final int EXHAUST_EVERY=10;
    /** For tests and part 8: whether the bay doors are open on day 19. */
    public static boolean doorsOpen(BlockPos b){var r=UntilEvening.run(b);return r!=null&&r.doorsAt>=0;}
    /**
     * Day 19, {@link #DOORS_AFTER} after Benny reaches the bin: the loudspeaker's last announcement; the power back and every ceiling light
     * lit (LowryFire); the four bay doors rolled up; the staff door open for good (LowryStaff.broken); coach B's front door open, its engine
     * running (LowryRideClient) and its exhaust smoking, with the driver at the wheel (LowryPeople.spot).
     */
    private static void doors(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.doorsAt>=0){if(r.tick%EXHAUST_EVERY==0)exhaust(l,r);return;}
        if(r.plate!=1||r.now-r.plateAt<DOORS_AFTER)return;
        r.doorsAt=r.now;r.power=true;LowryFire.lit(l,r);LowrySite.bayDoors(l,r.base,false,true);
        LowryCoach.setFrontDoor(l,r.base.offset(LowrySite.B),true);
        // 0.4.777: the driver at B's wheel as the doors go up, there to take the first ticket (LowryOut).
        LowryPeople.ride(l,r.base,UntilEvening.state(r));
        UntilEvening.speak(l,r,in);
    }
    /** A little smoke from B's exhaust, low behind its rear wall on the door side. */
    private static void exhaust(ServerLevel l,UntilEvening.Run r){
        var o=r.base.offset(LowrySite.B);if(!Chunks.here(l,o))return;
        l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,o.getX()+2,o.getY()+.3,o.getZ()+2.2,1,.05,.02,.05,.005);
    }
}
