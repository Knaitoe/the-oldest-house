package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseAbilities.Ability;
import java.util.List;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.824: what a reader's hands did in a story, kept as something they can do once in the House afterwards (HouseAbilities).
 * Earned in the story, spent in the House; never the other way.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HouseAbilityTests {
    private HouseAbilityTests(){}
    private static final String HID="held_still_beneath_the_hides_and_left_by_service_path";
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();HouseAbilities.clearAll();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){HouseAbilities.clearAll();if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="house_abilities_once") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="house_abilities_deeds") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="house_abilities_ending") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="house_abilities_held_door") public static void done3(ServerLevel l){close();}

    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);hall(f,p);return p;}
    private static void hall(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(LabyrinthPlace.STRAIGHT_HALL);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-4.5,0,0);p.setNoGravity(true);}
    private static void story(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(LabyrinthPlace.GOATMAN);p.teleportTo(f.level(LabyrinthPlace.GOATMAN),b.getX()+.5,b.getY(),b.getZ()-4.5,0,0);p.setNoGravity(true);}

    /** Earned once by the deed, however often it is asked; spent once, on the House's own ground only; and kept across a restart. */
    @GameTest(template="empty",batch="house_abilities_once",timeoutTicks=200)
    public static void anAbilityIsEarnedOnceAndSpentOnceAndOnlyOnTheHousesOwnGround(GameTestHelper h){
        var f=fixture(h);var p=reader(h,f,"ability_reader");var other=reader(h,f,"ability_other");var late=reader(h,f,"ability_late");
        var data=f.data();var a=Ability.HID_UNDER;
        h.assertTrue(!HouseAbilities.holds(p,a)&&HouseAbilities.left(data,p.getUUID(),a)==0,"nothing is held before the deed");
        WitnessAccount.resolve(data,p.getUUID(),WitnessAccount.Story.ELK_CARCASSES,HID);
        WitnessAccount.resolve(data,late.getUUID(),WitnessAccount.Story.ELK_CARCASSES,"aftermath");
        // The records hold the deed, as a save from before this existed would: looking them over is what grants it.
        h.assertTrue(HouseAbilities.reconcile(p)==1&&HouseAbilities.holds(p,a)&&HouseAbilities.left(data,p.getUUID(),a)==1,"the reader who lay under the hides has it, once");
        h.assertTrue(HouseAbilities.reconcile(p)==0&&HouseAbilities.left(data,p.getUUID(),a)==1,"looked over again, it is not given twice");
        h.assertTrue(HouseAbilities.reconcile(other)==0&&!HouseAbilities.holds(other,a),"a reader who was never there has nothing");
        h.assertTrue(HouseAbilities.reconcile(late)==0&&!HouseAbilities.holds(late,a),"nor one who only came to the room afterwards");
        // Never inside a story.
        story(f,p);
        h.assertTrue(!HouseAbilities.ready(p,a)&&!HouseAbilities.spend(p,a,p.blockPosition())&&HouseAbilities.left(data,p.getUUID(),a)==1,"inside a story it cannot be used, and is not used up");
        hall(f,p);
        h.assertTrue(HouseAbilities.ready(p,a),"in one of the House's own halls it can");
        h.assertTrue(HouseAbilities.coda(data,p.getUUID(),WitnessAccount.Story.ELK_CARCASSES).isEmpty(),"the account says nothing of it before it is used");
        var at=p.blockPosition();
        h.assertTrue(HouseAbilities.spend(p,a,at)&&!HouseAbilities.holds(p,a)&&HouseAbilities.left(data,p.getUUID(),a)==0,"it is spent");
        h.assertTrue(!HouseAbilities.ready(p,a)&&!HouseAbilities.spend(p,a,at),"and only once");
        var spent=HouseAbilities.record(data,p.getUUID()).getCompound(a.id).getList("Spent",10);
        h.assertTrue(spent.size()==1&&spent.getCompound(0).getString("Place").equals(LabyrinthPlace.STRAIGHT_HALL.id())&&spent.getCompound(0).getLong("Pos")==at.asLong(),"where it was spent is kept: "+spent);
        h.assertTrue(HouseAbilities.reconcile(p)==0&&!HouseAbilities.holds(p,a),"a spent ability is not earned again by the same deed");
        var coda=HouseAbilities.coda(data,p.getUUID(),WitnessAccount.Story.ELK_CARCASSES);
        h.assertTrue(!coda.isEmpty()&&AccountAfterwards.coda(data,p.getUUID(),WitnessAccount.Story.ELK_CARCASSES).contains(coda)&&HouseAbilities.coda(data,other.getUUID(),WitnessAccount.Story.ELK_CARCASSES).isEmpty(),"afterwards it is in their own account, and nobody else's: "+coda);
        // Across a restart: the record is the world's, and what was held in memory is read again from it.
        WitnessAccount.resolve(data,other.getUUID(),WitnessAccount.Story.ELK_CARCASSES,HID);
        h.assertTrue(HouseAbilities.earn(h.getLevel().getServer(),other.getUUID(),a)&&HouseAbilities.holds(other,a),"an ability can be given to a reader by who they are alone");
        f.reload();HouseAbilities.clearAll();
        h.assertTrue(HouseAbilities.holds(other,a)&&!HouseAbilities.holds(p,a)&&HouseAbilities.left(f.data(),p.getUUID(),a)==0,"what is held and what is spent both survive a restart");
        h.succeed();
    }

    /** Each ability asks the reader's own records for the deed itself, not for having been in the room. */
    @GameTest(template="empty",batch="house_abilities_deeds",timeoutTicks=200)
    public static void theDeedIsReadFromTheReadersOwnRecords(GameTestHelper h){
        var f=fixture(h);var held=reader(h,f,"ability_held");var slept=reader(h,f,"ability_slept");var data=f.data();
        for(var p:new ServerPlayer[]{held,slept}){
            var own=new CompoundTag();own.putBoolean("Finished",true);if(p==held)own.putInt(GoatmanStalking.HELD,2);
            CompoundTag all=data.state(GoatmanVignette.ID),players=all.getCompound("Players");players.put(p.getUUID().toString(),own);all.put("Players",players);data.setState(GoatmanVignette.ID,all);
            WitnessAccount.resolve(data,p.getUUID(),WitnessAccount.Story.GOATMAN,"counted_right");
        }
        h.assertTrue(HouseAbilities.did(data,held.getUUID(),Ability.HELD_DOOR)&&!HouseAbilities.did(data,slept.getUUID(),Ability.HELD_DOOR),"the door is held by the one who took a blow on their shoulder, not by one who sat the night out");
        h.assertTrue(!HouseAbilities.did(data,held.getUUID(),Ability.HID_UNDER),"and one deed is not another");
        h.assertTrue(HouseAbilities.reconcile(held)==1&&HouseAbilities.holds(held,Ability.HELD_DOOR)&&HouseAbilities.reconcile(slept)==0,"so only they hold it");
        for(var a:Ability.values()){
            h.assertTrue(a.story!=null&&a.uses>=1&&!a.id.isBlank()&&!a.after.isBlank(),"every ability has a story it comes from, a number of uses and its line for the account: "+a);
            var place=LabyrinthPlace.byId(a.story.id);
            h.assertTrue(place!=null&&place.isVignette()&&!HouseGround.own(place),"and every one is earned in a story, never in the House: "+a);
        }
        h.succeed();
    }

    /** A story's ending grants it there and then, with nothing said: the reader finds out where it matters. */
    @GameTest(template="empty",batch="house_abilities_ending",timeoutTicks=200)
    public static void aStorysEndingGrantsItToTheReaderWhoseHandsDidIt(GameTestHelper h){
        var f=fixture(h);var p=reader(h,f,"ability_ending");var watcher=reader(h,f,"ability_watcher");
        WitnessAccount.resolve(p,WitnessAccount.Story.ELK_CARCASSES,HID);
        WitnessAccount.resolveAs(watcher,WitnessAccount.Story.ELK_CARCASSES,"aftermath",VignetteRole.AFTERMATH,p.getGameProfile().getName());
        h.assertTrue(HouseAbilities.holds(p,Ability.HID_UNDER)&&HouseAbilities.left(f.data(),p.getUUID(),Ability.HID_UNDER)==1,"the ending is where it is earned");
        h.assertTrue(!HouseAbilities.holds(watcher,Ability.HID_UNDER),"and not by a reader who came after it");
        h.succeed();
    }

    // ------------------------------------------------------------------ the held door (Goatman), spent at the fire doors
    private static final LabyrinthPlace FIRE=LabyrinthPlace.FIRE_DOORS;
    /** A reader whose shoulder took blows on the trailer door, a night seen through: the House's record of it, looked over. */
    private static void heldTheTrailerDoor(LiteraryTests.Fixture f,ServerPlayer p){
        var data=f.data();var own=new CompoundTag();own.putBoolean("Finished",true);own.putInt(GoatmanStalking.HELD,2);
        CompoundTag all=data.state(GoatmanVignette.ID),players=all.getCompound("Players");players.put(p.getUUID().toString(),own);all.put("Players",players);data.setState(GoatmanVignette.ID,all);
        WitnessAccount.resolve(data,p.getUUID(),WitnessAccount.Story.GOATMAN,"counted_right");HouseAbilities.reconcile(p);
    }
    /** In the fire-door hall, just past door {@code i}; crouched, empty-handed and turned to face it if {@code braced}. */
    private static void past(LiteraryTests.Fixture f,ServerPlayer p,int i,boolean braced){
        var b=f.base(FIRE);p.teleportTo(f.level(FIRE),b.getX()+.5,b.getY(),b.getZ()+FireDoors.DOORS[i]-1.2,braced?0:180,0);
        p.setYHeadRot(braced?0:180);p.setXRot(0);p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);p.setShiftKeyDown(braced);
    }
    private static boolean open(LiteraryTests.Fixture f,int i){var s=f.level(FIRE).getBlockState(f.base(FIRE).offset(0,0,FireDoors.DOORS[i]));return FireDoorBlock.is(s)&&s.getValue(FireDoorBlock.OPEN);}
    /** What comes is put at door {@code i}, about to start on it. A burst door is looked at one step after it gives, before what
     * comes reaches the reader beyond it and bangs the doors behind them shut again. */
    private static CompoundTag atDoor(int i){var room=new CompoundTag();room.putBoolean("FOn",true);room.putInt("FZ",FireDoors.DOORS[i]+1);return room;}
    private static void follow(LiteraryTests.Fixture f,CompoundTag room,int ticks,ServerPlayer... readers){for(int t=0;t<ticks;t++)FireDoors.follow(f.level(FIRE),f.base(FIRE),room,List.of(readers));}

    /**
     * The owner: "held the trailer door -> one hall door can be held the same way, once, where it matters". A reader who held the
     * Goatman's door puts a shoulder to a shut fire door with what comes at the other side of it, the same way (crouched, empty
     * hands, facing it): it does not come through, and after a while it gives the door up and goes back. Once. Anybody else's
     * shoulder holds nothing, and a hold let go of is not used up.
     */
    @GameTest(template="empty",batch="house_abilities_held_door",timeoutTicks=2400)
    public static void aDoorHeldInAStoryIsHeldOnceMoreAgainstWhatComesBehind(GameTestHelper h){
        var f=fixture(h);var b=f.base(FIRE);var r=FIRE.room();var level=f.level(FIRE);
        h.startSequence().thenExecute(()->f.chunks.hold(level,new AABB(b.getX()+r.minX()-2,b.getY()+r.minY()-2,b.getZ()+r.minZ()-2,b.getX()+r.maxX()+3,b.getY()+r.maxY()+3,b.getZ()+18)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{
                HallwayVariants.build(level,b,FIRE);
                var held=reader(h,f,"door_held");var other=reader(h,f,"door_other");var let=reader(h,f,"door_let_go");var data=f.data();
                heldTheTrailerDoor(f,held);heldTheTrailerDoor(f,let);
                h.assertTrue(HouseAbilities.holds(held,Ability.HELD_DOOR)&&!HouseAbilities.holds(other,Ability.HELD_DOOR),"one of them held a door in a story");
                int give=FireDoors.GIVES_UP;h.assertTrue(give>FireDoors.HOLD,"a held door is held longer than a bare one stands");

                // Anybody's shoulder: the door gives when a bare door gives.
                var room=atDoor(2);past(f,other,2,true);
                follow(f,room,FireDoors.HOLD+FireDoors.PACE,other);
                h.assertTrue(open(f,2)&&FireDoors.behind(room)<=FireDoors.DOORS[2],"a reader who never held one holds nothing: it bangs open and comes on");
                past(f,other,5,false);

                // The reader who held the trailer door: it does not come through, however long a bare door would have stood.
                room=atDoor(3);past(f,held,3,true);
                follow(f,room,FireDoors.HOLD+FireDoors.PACE*3,held);
                h.assertTrue(!open(f,3)&&FireDoors.behind(room)==FireDoors.DOORS[3]+1,"with their shoulder to it the door stays shut past where it would have given");
                h.assertTrue(HouseAbilities.left(data,held.getUUID(),Ability.HELD_DOOR)==1,"and nothing is used up while it is still being held");
                follow(f,room,give,held);
                h.assertTrue(!open(f,3),"held long enough, it is never opened");
                h.assertTrue(!HouseAbilities.holds(held,Ability.HELD_DOOR)&&HouseAbilities.left(data,held.getUUID(),Ability.HELD_DOOR)==0,"that was the once");
                var spent=HouseAbilities.record(data,held.getUUID()).getCompound(Ability.HELD_DOOR.id).getList("Spent",10);
                h.assertTrue(spent.size()==1&&spent.getCompound(0).getString("Place").equals(FIRE.id()),"spent at the fire doors: "+spent);
                // It goes back the way it came, and does not come again while anyone stays.
                float health=held.getHealth();past(f,held,3,false);
                follow(f,room,FireDoors.PACE*80,held,other);
                h.assertTrue(!FireDoors.coming(room)&&!open(f,3)&&held.getHealth()==health,"it gives the door up, goes back, and stays gone: coming "+FireDoors.coming(room)+" at "+FireDoors.behind(room));
                h.assertTrue(!HouseAbilities.coda(data,held.getUUID(),WitnessAccount.Story.GOATMAN).isEmpty(),"and their account of that night says so afterwards");

                // Only once: at another door on another day the same shoulder holds nothing.
                room=atDoor(4);past(f,held,4,true);
                follow(f,room,FireDoors.HOLD+FireDoors.PACE,held);
                h.assertTrue(open(f,4),"a second time it is a door like any other");

                // Let go of before it gives up: it comes through, and the reader still has their once.
                room=atDoor(1);past(f,let,1,true);
                follow(f,room,FireDoors.HOLD+FireDoors.PACE*3,let);
                h.assertTrue(!open(f,1),"held");
                let.setShiftKeyDown(false);
                follow(f,room,FireDoors.HOLD+FireDoors.PACE,let);
                h.assertTrue(open(f,1)&&HouseAbilities.left(data,let.getUUID(),Ability.HELD_DOOR)==1,"let go of, the door gives like any other, and the once is still theirs");
            }).thenSucceed();
    }
}
