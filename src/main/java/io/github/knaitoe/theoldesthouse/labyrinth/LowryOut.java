package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.777, Until Evening, part 7 (docs/UNTIL_EVENING_0_4_777.md): the bus out.
 *
 * After the doors on day 19, a committed reader stepping aboard coach B is boarded once: the driver asks for the ticket and tears it (the
 * ticket of this run becomes a stub, the reader's own) and their receipt of this run is theirs now; with no ticket on them he says "Get
 * on." B's door shuts {@link #SHUT_AFTER} after every living committed reader in the copy is aboard, and never before; the white-out and
 * the move to R follow, as at the kiosk, and the leg is OUT. Aboard R the readers stand in the aisle from the fifth row back, or sit in the
 * seat they took in B, if it is nobody else's (0.4.826); Rudd sits two rows up with his sack on the seat beside him, Lyle across the aisle
 * if he was saved, the living Ashby in their seats, the driver at the wheel. A living committed reader in the copy and not aboard R (back
 * from logging out) is put aboard.
 *
 * {@link #CANDY_AT} into the road out Rudd turns round to each reader in turn, {@link #CANDY_EVERY} apart, and opens the sack: "Let's all
 * stay friends." Take it (own "TookCandy" 1), or leave his hand out there (2). Once every reader aboard has answered, or {@link #CANDY_WAIT}
 * after the last offer, the coach's door opens on the hall: for each reader their ending is kept (own "LowryEnding"), the world's clock is
 * set to the morning after the ride if they are the server's only player (never back), and they go back to the hall they came from;
 * leaving puts their food bar back and takes back what is lent, as any leaving does. When the last reader on the roll is out the stay is
 * over: the copy is tidied and its saved stay forgotten.
 * <p>
 * The cut: from day 2 a living committed reader past its bend is in the snow ({@link LowrySnow}, 0.4.795, which retired 0.4.777's
 * walk into the white and back to the hall with nothing resolved).
 */
public final class LowryOut {
    private LowryOut(){}
    /** The candy panel's key. */
    public static final String KEY="lowry_sack";
    /** The ending a reader leaves with, kept in their own record and not part of the stay's forgetting. */
    public static final String ENDING="LowryEnding";
    /** 0.4.826: who else was on the coach out with a reader, by name: kept with the ending, for the Witness book (CoopAccounts). */
    public static final String RODE_WITH="RodeWith";
    /** How long B waits with every reader aboard before its door shuts. */
    public static final int SHUT_AFTER=100;
    /** How far into the road out Rudd turns round, how far apart his offers come, and how long after the last the door opens on the hall. */
    static final int CANDY_AT=300,CANDY_EVERY=60,CANDY_WAIT=400;
    /** Where the readers stand aboard R on the way out, in the order they boarded (from R's origin); any more stand at the last. */
    private static final Vec3[] STANDING={new Vec3(.5,0,-4.5),new Vec3(.5,0,-3.5),new Vec3(.5,0,-2.5),new Vec3(.5,0,-1.5),new Vec3(.5,0,-.5)};
    /** Rudd's seat, his sack's beside it, and Lyle's across the aisle, from R's origin. */
    public static final BlockPos RUDD_SEAT=new BlockPos(-1,0,-7),SACK_SEAT=new BlockPos(-2,0,-7),LYLE_SEAT=new BlockPos(1,0,-7);

    /** For tests and part 8: the overworld day of the night the stay's readers rode in, or -1. */
    public static long rideDay(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.rideDay;}
    /** The ending a reader leaving on the bus out has: they ate the plate, at Rudd's table or (the final review of part 5) any piece of the
     * dead, or they went out hungry. */
    public static String ending(CompoundTag own){return own.getInt("AtePlate")>0||own.getInt("AteAtTable")>0||own.getInt("AteOf")!=0||own.getInt("AteReader")>0?"ate_at_lowry":"went_out_hungry";}
    /** Whether {@code who} is Rudd, turned round to the readers, to be left as he is. */
    static boolean busy(UntilEvening.Run r,int who){return who==LowryPeople.RUDD&&r.leg==LowryRide.Leg.OUT&&!r.offered.isEmpty();}
    private static boolean living(ServerPlayer p){return p.isAlive()&&!p.isSpectator();}
    /** Where the cut's bend is passed, from the base: round it and out of sight of the leaf. */
    static final int BEND_X=-18,BEND_Z=-192;
    /** Whether a point is past the cut's bend, from a copy's base. */
    public static boolean pastTheBend(BlockPos b,Vec3 at){return at.x-b.getX()<BEND_X&&at.z-b.getZ()<BEND_Z;}

    /** Each tick of a copy (UntilEvening): boarding B and its door after the doors; Rudd's candy and the way out on the road out. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        // 0.4.795: the cut goes on into the snow (LowrySnow).
        LowrySnow.tick(l,r,in);
        if(r.leg==LowryRide.Leg.AT_BAY&&r.doorsAt>=0)bay(l,r,in);
        else if(r.leg==LowryRide.Leg.OUT)road(l,r,in);
    }

    // ------------------------------------------------------------------------------------------------ boarding
    private static void bay(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        var coach=r.base.offset(LowrySite.B);
        for(var p:in)if(r.committed.contains(p.getUUID())&&living(p)&&LowryCoach.aboard(coach,p.position())&&r.boarded.add(p.getUUID()))board(l,r,p);
        if(r.doorShutAt>=0)return;
        // The final review of part 6: one in the snow is not waited for.
        var riders=in.stream().filter(p->r.committed.contains(p.getUUID())&&living(p)&&!LowrySnow.in(r,p.getUUID())).toList();
        if(riders.isEmpty()||!riders.stream().allMatch(p->LowryCoach.aboard(coach,p.position()))){r.aboardAt=-1;return;}
        if(r.aboardAt<0){r.aboardAt=r.now;return;}
        if(r.now-r.aboardAt<SHUT_AFTER)return;
        LowryCoach.setFrontDoor(l,coach,false);r.doorShutAt=r.now;UntilEvening.save(l,r);UntilEvening.send(l,r);
    }
    /** The driver asks for the ticket and tears it; the receipt is the reader's now. */
    private static void board(ServerLevel l,UntilEvening.Run r,ServerPlayer p){
        boolean ticket=LowryThings.tear(p,r.id);LowryThings.keepReceipt(p,r.id);
        var line=ticket?LowryTexts.DRIVER_TICKET:LowryTexts.DRIVER_ON;var a=LowryPeople.find(l,r.base,LowryPeople.DRIVER);
        if(a!=null){a.sayTo(p,LowryTexts.NAMES[LowryPeople.DRIVER],line);a.speaks(line);}
        UntilEvening.save(l,r);
    }
    /** As the leg becomes OUT, the readers moved aboard R (UntilEvening's ride): each in their place, Rudd's sack on the seat beside him,
     * and the clock on the dash as it reads by day. */
    static void away(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        var o=r.base.offset(LowrySite.R);int i=0;
        for(var p:order(r,in))if(LowryCoach.aboard(o,p.position())&&!keepsSeat(l,o,p))stand(l,o,p,i++);
        sack(l,r.base,true);clock(l,r.base,true);
    }
    /** 0.4.826: a reader sat in a seat has their place already, unless it is where the sack goes, or somebody sits in it on the road out:
     * B stood empty in the bay, and its passengers are only now in their seats. */
    private static boolean keepsSeat(ServerLevel l,BlockPos o,ServerPlayer p){
        if(!UntilEvening.seated(p)||!(p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity s))return false;
        var at=s.support();return !at.equals(o.offset(SACK_SEAT))&&l.getEntitiesOfClass(LiteraryActor.class,new net.minecraft.world.phys.AABB(at),a->a.isAlive()&&a.blockPosition().equals(at)).isEmpty();
    }
    /** A reader put in the {@code i}th place aboard R, facing the front. */
    private static void stand(ServerLevel l,BlockPos o,ServerPlayer p,int i){
        var at=STANDING[Math.min(i,STANDING.length-1)];if(p.isSleeping())p.stopSleeping();p.stopRiding();
        p.teleportTo(l,o.getX()+at.x,o.getY()+at.y,o.getZ()+at.z,Set.of(),180,0);
    }
    /** The readers in the copy in the order they boarded, then any others. */
    private static List<ServerPlayer> order(UntilEvening.Run r,List<ServerPlayer> in){
        var out=new ArrayList<ServerPlayer>();
        for(var id:r.boarded)for(var p:in)if(p.getUUID().equals(id))out.add(p);
        for(var p:in)if(!out.contains(p))out.add(p);
        return out;
    }

    // ------------------------------------------------------------------------------------------------ the road out
    private static void road(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        var o=r.base.offset(LowrySite.R);
        // The final review of part 6: one in the snow is left there.
        var riders=order(r,in).stream().filter(p->r.committed.contains(p.getUUID())&&living(p)&&!LowrySnow.in(r,p.getUUID())).toList();
        for(int i=0;i<riders.size();i++){var p=riders.get(i);
            // One who was not aboard as B left (away, or not on their feet) is boarded now, as B's driver would have: the ticket torn,
            // the receipt theirs.
            if(r.boarded.add(p.getUUID())){LowryThings.tear(p,r.id);LowryThings.keepReceipt(p,r.id);UntilEvening.save(l,r);}
            if(!LowryCoach.aboard(o,p.position()))stand(l,o,p,i);
        }
        if(riders.isEmpty()||r.t(r.now)<CANDY_AT)return;
        var d=LabyrinthData.get(l.getServer());
        if(r.lastOffer<0||r.now-r.lastOffer>=CANDY_EVERY)for(var p:riders){
            if(r.offered.contains(p.getUUID()))continue;
            if(own(d,p).getInt("TookCandy")>0){r.offered.add(p.getUUID());continue;}
            offer(l,r,p);break;
        }
        if(!riders.stream().allMatch(p->r.offered.contains(p.getUUID())))return;
        if(!riders.stream().allMatch(p->own(d,p).getInt("TookCandy")>0)&&r.now-r.lastOffer<CANDY_WAIT)return;
        for(var p:riders)out(l,r,p);
        if(r.roll.isEmpty())r.ended=true;
    }
    private static CompoundTag own(LabyrinthData d,ServerPlayer p){return LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);}
    /** Rudd turns round in his seat to a reader and opens the sack. */
    private static void offer(ServerLevel l,UntilEvening.Run r,ServerPlayer p){
        r.offered.add(p.getUUID());r.lastOffer=r.now;
        var name=LowryTexts.NAMES[LowryPeople.RUDD];var a=LowryPeople.find(l,r.base,LowryPeople.RUDD);
        if(a!=null){
            var to=p.position().subtract(a.position());float yaw=(float)Math.toDegrees(Math.atan2(-to.x,to.z));
            a.moveTo(a.getX(),a.getY(),a.getZ(),yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);
            a.sayTo(p,name,LowryTexts.FRIENDS);a.speaks(LowryTexts.FRIENDS);
        }
        Talk.begin(p,KEY,name);Talk.line(p,"",LowryTexts.SACK);Talk.line(p,name,LowryTexts.FRIENDS);
        Talk.ask(p,Talk.act(LowryTexts.TAKE_IT,q->answered(q,r,true)),Talk.act(LowryTexts.LEAVE_IT,q->answered(q,r,false)));
    }
    private static void answered(ServerPlayer p,UntilEvening.Run r,boolean take){
        Talk.end(p);
        if(UntilEvening.run(r.base)!=r||r.leg!=LowryRide.Leg.OUT)return;
        var d=LabyrinthData.get(p.server);var own=own(d,p);if(own.getInt("TookCandy")>0)return;
        own.putInt("TookCandy",take?1:2);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        if(take){var s=new ItemStack(LowryRegistry.RUDD_CANDY.get());if(!p.getInventory().add(s))p.drop(s,false);}
    }
    /** The coach's door opens on the hall for a reader: their ending kept, the account given (0.4.778), the clock outside set, and the
     * House takes them back. */
    private static void out(ServerLevel l,UntilEvening.Run r,ServerPlayer p){
        // 0.4.826: one put down by another reader on the road does not lie down in the hall (LowryBlows).
        LowryBlows.letUp(r,p);
        if(Talk.waiting(p,KEY))Talk.close(p);
        var d=LabyrinthData.get(l.getServer());var own=own(d,p);own.putString(ENDING,ending(own));
        // 0.4.826: who was on the coach with them, not whoever the camp ate or the snow took; saved first, as the book is written from the record.
        if(!own.getBoolean("Completed")){own.put(RODE_WITH,with(l,r,p));LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);}
        // 0.4.778: the account, the Witness line, the story finished (LowryAccount).
        LowryAccount.facts(r,p,own);LowryAccount.complete(p,own);
        // 0.4.778: one quarter of theirs, before the House takes them home (LowryKeepsakes).
        LowryKeepsakes.keepQuarter(p,r.id,own);
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        if(l.getServer().getPlayerCount()==1)morning(l.getServer(),r.rideDay);
        if(LabyrinthDoors.isBusy(p))return;
        if(LabyrinthDoors.finishTakeAndReturn(p,UntilEvening.PLACE)||LabyrinthDoors.sendBack(p,4,10,24,q->{})){LowrySnow.seen(r,p);r.roll.remove(p.getUUID());r.at.remove(p.getUUID());UntilEvening.save(l,r);}
    }
    private static ListTag with(ServerLevel l,UntilEvening.Run r,ServerPlayer p){
        var out=new ListTag();
        for(var id:r.boarded){if(id.equals(p.getUUID())||LowrySnow.in(r,id))continue;var name=LowryCount.name(l.getServer(),id);if(name!=null)out.add(StringTag.valueOf(name));}
        return out;
    }
    /** The world's day time moved on to the morning after the night the reader rode in; one that has come of itself since is left as it is. */
    static void morning(MinecraftServer s,long rideDay){
        if(rideDay<0||HouseCalendar.today(s)>rideDay)return;
        var w=s.overworld();long at=(w.getDayTime()/24000L+1)*24000L+1000;w.setDayTime(at);
    }

    // ------------------------------------------------------------------------------------------------ R's fittings
    /** Rudd's sack on the seat beside his, or the seat bare. */
    private static void sack(ServerLevel l,BlockPos b,boolean on){stage(l,b.offset(LowrySite.R).offset(SACK_SEAT),LowryBlock.Kind.SEAT,on?1:0);}
    /** The dash clock as it reads on the road out, or on the way in. */
    private static void clock(ServerLevel l,BlockPos b,boolean day){stage(l,b.offset(LowrySite.R).offset(LowryCoach.DASH_CLOCK),LowryBlock.Kind.DASH_CLOCK,day?1:0);}
    private static void stage(ServerLevel l,BlockPos at,LowryBlock.Kind k,int stage){
        var s=l.getBlockState(at);if(LowryBlock.is(s,k)&&LowryBlock.stage(s)!=stage)l.setBlock(at,s.setValue(LowryBlock.STAGE,stage),Block.UPDATE_CLIENTS);
    }
    /** For the next party: R's seat bare and its clock as it reads on the way in (UntilEvening's tidy). */
    static void tidy(ServerLevel l,BlockPos b){if(Chunks.here(l,b.offset(LowrySite.R))){sack(l,b,false);clock(l,b,false);}}
    /** A hand on the dash clock: the time it reads on this leg. */
    static void dash(ServerPlayer p,@javax.annotation.Nullable UntilEvening.Run r){LowryQuarters.tell(p,r!=null&&r.leg==LowryRide.Leg.OUT?LowryTexts.DASH_OUT:LowryTexts.DASH_IN);}
}
