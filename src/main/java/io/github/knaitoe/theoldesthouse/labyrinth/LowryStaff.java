package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): the staff door and the rooms behind it. Its key hangs on a hook inside
 * the ticket window until day 10, for the first hand the cash drawer has nothing for. With the key the door opens from the waiting room;
 * from inside it always opens. It shuts a few seconds after it last opened, but never on anyone. At the dawn into day 14 it is broken in,
 * open for good, and the Corliss bus keeps the break room from then. 0.4.777: on day 19 it is shut again, fast to the waiting room and open
 * from inside, until the bay doors open (LowryLast).
 *
 * From day 14 Rudd keeps a table there. A reader who has ever taken more than their share is offered a place at it once a stay, for their
 * camp's box, apart from the others and out of their hearing (in the panel only): brought, the box's food goes into Corliss's, and from the next dawn the reader wakes in the break room, fed, and their camp
 * sets out no share for them.
 */
public final class LowryStaff {
    private LowryStaff(){}
    /** How long the door stands open, and how often it looks again while someone is in its doorway; the day index it is broken in and
     * the fed camp moves in, the one the shelf is raided bare, and the last the key still hangs on its hook; the shelf's paperbacks. */
    static final int SHUT_AFTER=60,RECHECK=20,BROKEN_ON=5,RAIDED_ON=6,KEY_UNTIL=4,SHELF=6;
    /** The first day index of Rudd's table; where a reader at it wakes (from the copy's base), facing the couch; the panel's key. */
    static final int TABLE_ON=5;
    static final Vec3 TABLE_WAKE=new Vec3(-23.5,0,-164.5);
    /** 0.4.794: Dena on day 19, at the south side of the break room's table, turned to it, her hands on her work. */
    static final LowryPeople.Spot TABLE_DENA=new LowryPeople.Spot(new Vec3(-21,0,-164.4),Direction.NORTH.toYRot(),LowryPeople.COOK);
    static final String TABLE_KEY="lowry_table";
    /** The fed camp in the break room from day 14: Rudd at the kettle, Cope by the door, two of the crowd on the couch and Dena standing
     * by it (from the copy's base); the third of the crowd stays out by their box. 0.4.786: Dena sat where there is no seat; the couch
     * holds two. */
    private static final Map<Integer,LowryPeople.Spot> STAFF_SPOTS=Map.of(
        LowryPeople.RUDD,new LowryPeople.Spot(new Vec3(-18.5,0,-168.5),90,LowryPeople.STAND),
        LowryPeople.COPE,new LowryPeople.Spot(new Vec3(-17.5,0,-165.5),-90,LowryPeople.STAND),
        LowryPeople.DENA,new LowryPeople.Spot(new Vec3(-21.5,0,-164.5),0,LowryPeople.STAND),
        LowryPeople.CORLISS_A,new LowryPeople.Spot(new Vec3(-19.5,0,-161.6),180,LowryPeople.SIT),
        LowryPeople.CORLISS_B,new LowryPeople.Spot(new Vec3(-18.5,0,-161.6),180,LowryPeople.DOZE));
    /** Where one of the fed camp is in the break room, or null for anyone else (the third of them stays out by their box); in the evening
     * those sitting doze. */
    static @Nullable LowryPeople.Spot spot(int who,boolean evening,int day){
        // 0.4.794: on day 19 Dena stands at the table, at what lies on it (LowryGannett).
        if(who==LowryPeople.DENA&&day>=UntilEvening.LAST)return TABLE_DENA;
        var s=STAFF_SPOTS.get(who);if(s==null)return null;
        return evening&&s.gesture()==LowryPeople.SIT?new LowryPeople.Spot(s.at(),s.yaw(),LowryPeople.DOZE):s;
    }
    /** 0.4.826: where one of the two on the couch lies beaten down, or dead of it, until the dawn (LowryBlows): on the floor in front of them.
     * Null for anyone else, and before they are in there. */
    static @Nullable LowryPeople.Spot downAt(int who,int day,int gesture){
        if(day<BROKEN_ON||who!=LowryPeople.CORLISS_A&&who!=LowryPeople.CORLISS_B)return null;
        return new LowryPeople.Spot(new Vec3(STAFF_SPOTS.get(who).at().x,0,-163.4),Direction.SOUTH.toYRot(),gesture);
    }
    /** Whether the door stands open for good: broken in from the dawn into day 14; 0.4.777: shut again on day 19 until the doors open. */
    static boolean broken(UntilEvening.Run r){return r.day>=BROKEN_ON&&(r.day<UntilEvening.LAST||r.doorsAt>=0);}
    /** Whether the staff door stands open. */
    static boolean open(ServerLevel l,UntilEvening.Run r){var s=l.getBlockState(r.base.offset(LowrySite.STAFF_DOOR));return s.hasProperty(DoorBlock.OPEN)&&s.getValue(DoorBlock.OPEN);}
    private static void set(ServerLevel l,UntilEvening.Run r,boolean open){
        var at=r.base.offset(LowrySite.STAFF_DOOR);NovelRooms.door(l,at,Direction.EAST,Blocks.IRON_DOOR,open);
        l.playSound(null,at,open?SoundEvents.IRON_DOOR_OPEN:SoundEvents.IRON_DOOR_CLOSE,SoundSource.BLOCKS,1F,1F);
    }
    /** For the next party (UntilEvening's tidy): the staff door shut, quietly. */
    static void tidy(ServerLevel l,BlockPos b){var at=b.offset(LowrySite.STAFF_DOOR);if(Chunks.here(l,at))NovelRooms.door(l,at,Direction.EAST,Blocks.IRON_DOOR,false);}
    /** Whether a point is in the break room or the office. */
    static boolean inside(UntilEvening.Run r,Vec3 at){var c=BlockPos.containing(at.subtract(Vec3.atLowerCornerOf(r.base)));return LowrySite.BREAK_ROOM.isInside(c)||LowrySite.OFFICE.isInside(c);}
    /** Whether the reader carries the key, lent in this run. */
    static boolean hasKey(ServerPlayer p,UntilEvening.Run r){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryRegistry.KEY.get())&&LowryThings.lentIn(s)==r.id)return true;}
        return false;
    }
    /** The key on its hook, for a hand on the shutter the cash drawer has nothing for, until day 10, once a copy. True when given. */
    static boolean key(ServerPlayer p,UntilEvening.Run r){
        if(r.key||r.day>KEY_UNTIL)return false;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        r.key=true;LowryThings.lend(p,LowryThings.keep(LowryThings.Keep.KEY),r.id,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        UntilEvening.save(p.serverLevel(),r);LowryQuarters.tell(p,LowryTexts.KEY);return true;
    }
    /** A hand on the staff door. Broken in, or standing open, it does nothing; from inside it opens; from the waiting room it opens to the
     * key, and is locked to anyone without it. True when the hand was taken. */
    static boolean door(ServerPlayer p,UntilEvening.Run r){
        if(!r.bayDown)return false;var l=p.serverLevel();
        if(broken(r)||open(l,r))return true;
        boolean in=inside(r,p.position());
        // 0.4.777: on day 19 it is shut fast from the other side; the key does nothing.
        if(!in&&r.day>=UntilEvening.LAST){LowryQuarters.tell(p,LowryTexts.SHUT_FAST);return true;}
        if(!in&&!hasKey(p,r)){LowryQuarters.tell(p,LowryTexts.LOCKED);return true;}
        set(l,r,true);r.doorOpenAt=r.now;UntilEvening.save(l,r);return true;
    }
    /** Whether anyone, a reader or one of Lowry's people, is in the door's way. */
    private static boolean inDoorway(ServerLevel l,UntilEvening.Run r){
        var at=r.base.offset(LowrySite.STAFF_DOOR);var way=new AABB(at.getX(),at.getY(),at.getZ(),at.getX()+1,at.getY()+2,at.getZ()+1).inflate(.1,0,.1);
        return !l.getEntitiesOfClass(Entity.class,way,e->e.isAlive()&&!e.isSpectator()&&(e instanceof Player||e instanceof LiteraryActor a&&LowryPeople.is(a))).isEmpty();
    }
    /** Every tick: an open door shuts {@link #SHUT_AFTER} ticks after it last opened, unless someone is in its way, when it looks again every
     * {@link #RECHECK}; broken in, it stands open. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.bayDown||!Chunks.here(l,r.base.offset(LowrySite.STAFF_DOOR)))return;
        boolean open=open(l,r);
        if(broken(r)){if(!open)set(l,r,true);return;}
        if(!open){r.doorOpenAt=-1;return;}
        if(r.doorOpenAt<0){r.doorOpenAt=r.now;return;}
        if(r.now-r.doorOpenAt<SHUT_AFTER)return;
        if(inDoorway(l,r)){r.doorOpenAt=r.now-SHUT_AFTER+RECHECK;return;}
        set(l,r,false);r.doorOpenAt=-1;UntilEvening.save(l,r);
    }
    /** At each dawn: from day 14 the door is broken in; from day 17 the shelf has been raided bare. */
    static void dawn(ServerLevel l,UntilEvening.Run r){
        if(r.day>=RAIDED_ON)r.shelf=0;
        if(broken(r)&&Chunks.here(l,r.base.offset(LowrySite.STAFF_DOOR))&&!open(l,r))set(l,r,true);
        // 0.4.777: into day 19 it is shut.
        if(!broken(r)&&r.day>=UntilEvening.LAST&&Chunks.here(l,r.base.offset(LowrySite.STAFF_DOOR))&&open(l,r)){set(l,r,false);r.doorOpenAt=-1;}
    }
    /** 0.4.777 (LowryLast): the door shut behind those who went in, unless someone is in its way (then it shuts as it always does). */
    static void shutBehind(ServerLevel l,UntilEvening.Run r){if(!broken(r)&&open(l,r)&&!inDoorway(l,r)){set(l,r,false);r.doorOpenAt=-1;}}
    /** For Benny's nights (LowryWatch): the door opened to him, from either side, and left to shut as it does for anyone. */
    static void letIn(ServerLevel l,UntilEvening.Run r){if(!broken(r)&&!open(l,r))set(l,r,true);r.doorOpenAt=r.now;}

    /** Whether a reader has a place at Rudd's table. */
    /** For tests: a reader seated at Rudd's table, as if they had sat down. */
    public static void seat(BlockPos b,UUID id){var r=UntilEvening.run(b);if(r!=null)r.table.add(id);}
    public static boolean atTable(BlockPos b,UUID id){var r=UntilEvening.run(b);return r!=null&&r.table.contains(id);}
    /** Whether a reader has ever taken more than their share: from the box, from a lap, or from another camp. */
    static boolean tookMore(CompoundTag own){return own.getInt("TookMore")>0||!own.getCompound("TookFrom").isEmpty()||!own.getCompound("Stole").isEmpty();}
    /** A hand on Rudd from day 14 to day 17, by a reader who has taken more than their share and has not answered him yet: his offer and
     * the panel. True when it was made. */
    static boolean table(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        if(LowryPeople.who(a)!=LowryPeople.RUDD||r.day<TABLE_ON||r.day>=UntilEvening.LAST||!r.committed.contains(p.getUUID()))return false;
        if(own.contains("Table")||own.getBoolean("TableRefused")||!tookMore(own))return false;
        // The final review of part 6: the offer is made to the reader apart, out of the others' hearing: the panel, and his mouth moving.
        var name=LowryTexts.NAMES[LowryPeople.RUDD];a.speaks(LowryTexts.TABLE);
        Talk.begin(p,TABLE_KEY,name);Talk.line(p,name,LowryTexts.TABLE);
        Talk.ask(p,Talk.act(LowryTexts.BRING_BOX,q->answered(q,r,true)),Talk.act(LowryTexts.NO,q->answered(q,r,false)));
        return true;
    }
    /** Rudd's offer answered: the camp's box brought (its food into Corliss's, the reader at the table) or not; his answer. */
    private static void answered(ServerPlayer p,UntilEvening.Run r,boolean bring){
        if(UntilEvening.run(r.base)!=r){Talk.end(p);return;}
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if(own.contains("Table")||own.getBoolean("TableRefused")){Talk.end(p);return;}
        String line;
        if(bring){
            var from=r.box;var to=LowryBox.stock(r,LowryPeople.Camp.CORLISS);
            if(from!=null&&to!=null)for(int i=0;i<from.getContainerSize();i++){var s=from.removeItemNoUpdate(i);if(!s.isEmpty())from.setItem(i,to.addItem(s));}
            own.putInt("Table",r.day);r.table.add(p.getUUID());line=LowryTexts.TABLE_WELCOME;
        }else{own.putBoolean("TableRefused",true);line=LowryTexts.TABLE_NO;}
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);UntilEvening.save(p.serverLevel(),r);
        var name=LowryTexts.NAMES[LowryPeople.RUDD];Talk.line(p,name,line);Talk.end(p);
        var a=LowryPeople.find(p.serverLevel(),r.base,LowryPeople.RUDD);if(a!=null)a.speaks(line);
    }
    /** At a dawn, a reader at the table wakes standing in the break room, fed full; own "AteAtTable" counts it. */
    static void wakeAtTable(ServerLevel l,UntilEvening.Run r,ServerPlayer p,CompoundTag own){
        if(p.isSleeping())p.stopSleeping();p.stopRiding();
        var at=TABLE_WAKE.add(r.base.getX(),r.base.getY(),r.base.getZ());p.teleportTo(l,at.x,at.y,at.z,java.util.Set.of(),Direction.SOUTH.toYRot(),0);
        own.putInt(LowryHunger.GAUGE,LowryHunger.MAX);p.getFoodData().setFoodLevel(LowryHunger.MAX);
        own.putInt("AteAtTable",own.getInt("AteAtTable")+1);
        p.displayClientMessage(Component.literal(LowryTexts.FED),true);
    }
    /** A hand on one of the rooms' fittings. True when it was one. */
    static boolean fitting(ServerPlayer p,UntilEvening.Run r,LowryBlock.Kind kind){
        switch(kind){
            case PAPERBACKS->{
                if(r.shelf<=0){LowryQuarters.tell(p,LowryTexts.SHELF_EMPTY);return true;}
                // 0.4.798: the shelf's six titles, in order (LowryReading).
                var book=LowryReading.shelf(SHELF-r.shelf);r.shelf--;lend(p,r,book);LowryQuarters.tell(p,LowryTexts.SHELF);
            }
            case ROUTE_MAP->{
                if(r.map){LowryQuarters.tell(p,LowryTexts.MAP_GONE);return true;}
                r.map=true;lend(p,r,LowryThings.Keep.ROUTE_MAP);LowryQuarters.tell(p,LowryTexts.MAP);
            }
            case PAPERS->LowryQuarters.tell(p,LowryTexts.LISTS);
            case MIC->LowryQuarters.tell(p,r.power?LowryTexts.MIC:LowryTexts.MIC_OFF);
            case KETTLE->LowryQuarters.tell(p,r.power?LowryTexts.KETTLE:LowryTexts.KETTLE_COLD);
            case LOCKERS->LowryQuarters.tell(p,LowryTexts.LOCKERS);
            // 0.4.777: day 19's room (LowryLast); the couch only made up as a bed.
            case GRILL->LowryQuarters.tell(p,LowryTexts.GRILL);
            case STOCKPOT->LowryQuarters.tell(p,LowryTexts.STOCKPOT);
            case COAT_PILE->LowryQuarters.tell(p,LowryTexts.COAT_PILE);
            case COUCH->LowryQuarters.tell(p,LowryTexts.COUCH_BED);
            default->{return false;}
        }
        return true;
    }
    private static void lend(ServerPlayer p,UntilEvening.Run r,LowryThings.Keep k){lend(p,r,LowryThings.keep(k));}
    private static void lend(ServerPlayer p,UntilEvening.Run r,net.minecraft.world.item.ItemStack thing){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        LowryThings.lend(p,thing,r.id,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);UntilEvening.save(p.serverLevel(),r);
    }
}
