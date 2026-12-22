package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers.Who;
import io.github.knaitoe.theoldesthouse.labyrinth.HollowayStanding.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.HollowayStanding.Tier;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.824, House hands, design 7.2: Holloway's standing with each reader. What he holds against a reader adds up to a tier, once a
 * walk for each kind; he remembers a blow on the next walk and says so; a bad reader seen with others costs them all, while a
 * reader he cannot see is kept out of it; the deeper a reader is, the longer he wants their hands and the sooner the crossbow comes
 * up; and a hostile reader who comes too close far down is hurt, and he goes.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HollowayStandingTests {
    private HollowayStandingTests(){}
    private static final LabyrinthPlace HALL=LabyrinthPlace.STRAIGHT_HALL;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){HallWalkers.clearAll();if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="holloway_standing_record") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_blow") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_company") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_depth") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_wound") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_slights") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_unseen") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_trusted") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_group") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_arrival") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_lost") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="holloway_standing_killed") public static void done11(ServerLevel l){close();}

    private static void deep(LiteraryTests.Fixture f,ServerPlayer p,int depth){for(int i=0;i<depth;i++)f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,Runnable then){
        var b=f.base(HALL);var room=HALL.room();
        h.startSequence().thenExecute(()->f.chunks.hold(f.in,new AABB(b.getX()+room.minX()-2,b.getY()+room.minY(),b.getZ()+room.minZ()-2,b.getX()+room.maxX()+3,b.getY()+room.maxY()+1,b.getZ()+room.maxZ()+3)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{LabyrinthHalls.build(f.in,b,HALL);LabyrinthBuilder.registerDoors(f.data(),HALL,b);then.run();})
            .thenSucceed();
    }
    /** A reader so many doors down, hands empty, standing in the hall at (x, z) from its base and facing up it. */
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name,int depth,double x,double z){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);deep(f,p,depth);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        var b=f.base(HALL);p.teleportTo(f.in,b.getX()+x,b.getY(),b.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.setNoGravity(true);return p;
    }
    /** Holloway, brought in by the reader and set down at (x, z) from the hall's base, facing up the hall. */
    private static LiteraryActor holloway(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p,double x,double z){
        HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,HALL);
        var a=HallWalkers.walker(f.in,HALL);h.assertTrue(a!=null,"Holloway is in the corridor");
        var b=f.base(HALL);a.teleportTo(b.getX()+x,b.getY(),b.getZ()+z);a.setYRot(180);a.setYHeadRot(180);a.setDeltaMovement(Vec3.ZERO);return a;
    }
    private static void look(ServerPlayer p,LiteraryActor a){p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,a.getEyePosition());}
    private static void ticks(int n){for(int i=0;i<n;i++)HallWalkers.tickAll(active.in.getServer());}
    private static void camp(LiteraryTests.Fixture f,ServerPlayer p,String... flags){
        var camp=f.data().state(HollowayVignette.ID);var players=camp.getCompound("Players");var own=players.getCompound(p.getUUID().toString());
        for(var flag:flags)own.putBoolean(flag,true);players.put(p.getUUID().toString(),own);camp.put("Players",players);f.data().setState(HollowayVignette.ID,camp);
    }
    /** A reader just made is shielded for their first seconds, as a reader who has just come in is; this one has been here a while. */
    private static void vulnerable(ServerPlayer p){
        p.hasChangedDimension();p.invulnerableTime=0;
        try{var at=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");at.setAccessible(true);at.setInt(p,0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static boolean said(List<String> heard,String line){return heard.stream().anyMatch(l->l.contains(line));}
    private static int arrows(LiteraryTests.Fixture f,LiteraryActor a){return f.in.getEntitiesOfClass(Arrow.class,new AABB(a.blockPosition()).inflate(30)).size();}
    /** Stone round a reader's column on every side and over their head, so nobody in the corridor can see them. */
    private static LinkedHashMap<BlockPos,BlockState> box(LiteraryTests.Fixture f,ServerPlayer p){
        var was=new LinkedHashMap<BlockPos,BlockState>();
        for(var d:Direction.Plane.HORIZONTAL)for(int y=0;y<2;y++){var at=p.blockPosition().relative(d).above(y);was.put(at,f.in.getBlockState(at));}
        var lid=p.blockPosition().above(2);was.put(lid,f.in.getBlockState(lid));
        for(var at:was.keySet())f.in.setBlock(at,Blocks.STONE.defaultBlockState(),3);
        return was;
    }

    /** What he holds against a reader, and his camp's record of them, add up to a tier; the deeper, the warier. */
    @GameTest(template="empty",batch="holloway_standing_record",timeoutTicks=200)
    public static void theRecordAddsUpToATierAndDepthMakesHimWarier(GameTestHelper h){
        var f=fixture(h);var d=f.data();
        UUID plain=UUID.randomUUID(),hit=UUID.randomUUID(),honest=UUID.randomUUID(),thief=UUID.randomUUID(),ran=UUID.randomUUID();
        h.assertTrue(HollowayStanding.standing(d,plain)==0&&HollowayStanding.tier(d,plain)==Tier.PLAIN,"nothing on record is plain");
        HollowayStanding.add(d,hit,Kind.STRUCK);
        h.assertTrue(HollowayStanding.standing(d,hit)==-4&&HollowayStanding.tier(d,hit)==Tier.WARY&&HollowayStanding.bad(d,hit),"a blow makes a reader wary and bad");
        HollowayStanding.add(d,hit,Kind.SHOT);
        h.assertTrue(HollowayStanding.tier(d,hit)==Tier.HOSTILE,"a blow and a shot make them hostile");
        for(int i=0;i<5;i++)HollowayStanding.add(d,hit,Kind.STRUCK);
        h.assertTrue(HollowayStanding.standing(d,hit)==HollowayStanding.LOWEST,"standing is held at its floor");
        var camp=d.state(HollowayVignette.ID);var players=camp.getCompound("Players");
        var o=new CompoundTag();o.putBoolean("Honest0505",true);players.put(honest.toString(),o);
        var t=new CompoundTag();t.putBoolean("Looted",true);players.put(thief.toString(),t);
        var r=new CompoundTag();r.putBoolean("Looted",true);r.putBoolean("Run",true);players.put(ran.toString(),r);
        camp.put("Players",players);d.setState(HollowayVignette.ID,camp);
        for(int i=0;i<5;i++)HollowayStanding.add(d,honest,Kind.SHOWN);
        h.assertTrue(HollowayStanding.standing(d,honest)==5&&HollowayStanding.tier(d,honest)==Tier.TRUSTED,"an honest reader who has shown their hands is trusted, and showing counts three times at most");
        h.assertTrue(HollowayStanding.tier(d,thief)==Tier.WARY&&HollowayStanding.bad(d,thief),"a thief from his camp is wary and bad");
        h.assertTrue(HollowayStanding.tier(d,ran)==Tier.HOSTILE,"a thief who ran from him is hostile");
        HollowayStanding.add(d,plain,Kind.CLOSE);HollowayStanding.add(d,plain,Kind.BEHIND);
        h.assertTrue(HollowayStanding.tier(d,plain)==Tier.WARY&&!HollowayStanding.bad(d,plain),"two slights make a reader wary, not bad");
        h.assertTrue(HollowayStanding.count(d,plain,Kind.CLOSE)==1&&HollowayStanding.worst(d,plain)!=null,"the record keeps each kind, and the worst of it can be said");
        // Deeper, warier: his sight, the room he keeps, how long he wants hands, how soon a full hand too close sends him off.
        h.assertTrue(HollowayStanding.sight(12,Tier.PLAIN)==12&&HollowayStanding.sight(24,Tier.PLAIN)==20&&HollowayStanding.sight(24,Tier.HOSTILE)==24&&HollowayStanding.sight(40,Tier.PLAIN)==20,"he sees farther the deeper, and farther for the worse");
        h.assertTrue(HollowayStanding.tooClose(12)==4&&HollowayStanding.tooClose(24)==6,"he keeps a reader farther off the deeper");
        h.assertTrue(HollowayStanding.hands(12,Tier.PLAIN)==HallWalkers.HANDS&&HollowayStanding.hands(24,Tier.PLAIN)==100&&HollowayStanding.hands(24,Tier.WARY)==120
                &&HollowayStanding.hands(30,Tier.TRUSTED)==20,"he wants hands longer the deeper and the worse, and briefly from the trusted");
        h.assertTrue(HollowayStanding.fuse(12)==40&&HollowayStanding.fuse(24)==20,"a full hand too close sends him off sooner the deeper");
        h.succeed();
    }

    /** Struck, he bolts once and goes; a second blow while he goes is not another bolt or another count; next walk he says so. */
    @GameTest(template="empty",batch="holloway_standing_blow",timeoutTicks=2400)
    public static void heRemembersABlowAndSaysSoNextTime(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_blow",12,0.5,-4.5);
            var a=holloway(h,f,p,0.5,-8.5);look(p,a);ticks(3);NativeTestPlayers.messages(p);
            int before=arrows(f,a);
            a.hurt(f.in.damageSources().playerAttack(p),1F);
            h.assertTrue(arrows(f,a)==before+1&&HallWalkers.leaving(HALL),"struck, he puts one bolt past them and goes");
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.STRUCK)==1,"the blow is on the record");
            a.hurt(f.in.damageSources().playerAttack(p),1F);
            h.assertTrue(arrows(f,a)==before+1&&HollowayStanding.count(f.data(),p.getUUID(),Kind.STRUCK)==1,"a second blow while he goes is not another bolt, nor counted twice in one walk");
            HallWalkers.clearAll();a.discard();NativeTestPlayers.messages(p);
            var again=holloway(h,f,p,0.5,-8.5);look(p,again);ticks(3);
            var heard=NativeTestPlayers.messages(p);
            h.assertTrue(said(heard,HollowayHallTexts.WARY)&&said(heard,HollowayHallTexts.worst(Kind.STRUCK)),"the next time, he remembers it and says so: "+heard);
            h.assertTrue(again.gesture()==HollowayHalls.AIM,"and the crossbow is up");
            HallWalkers.clearAll();again.discard();
        });
    }

    /** A bad reader in his sight costs everyone seen with them, and keeps him from warning anyone; a reader he cannot see is not counted. */
    @GameTest(template="empty",batch="holloway_standing_company",timeoutTicks=2400)
    public static void seenWithABadReaderCostsTheGroupButNotAHiddenOne(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var thief=reader(h,f,"standing_thief",12,1.5,-3.5);var friend=reader(h,f,"standing_friend",12,-0.5,-3.5);var hidden=reader(h,f,"standing_hidden",12,1.5,-1.5);
            camp(f,thief,"Looted");
            var walls=box(f,hidden);
            var a=holloway(h,f,friend,0.5,-9.5);look(thief,a);look(friend,a);ticks(HallWalkers.HANDS+10);
            var heard=NativeTestPlayers.messages(friend);
            h.assertTrue(HollowayStanding.count(f.data(),friend.getUUID(),Kind.COMPANY)==1,"the reader seen with a thief is marked for it");
            h.assertTrue(said(heard,HollowayHallTexts.COMPANY),"and told so: "+heard);
            h.assertTrue(Talk.lines(friend).stream().noneMatch(l->l.contains("Not the door")||l.contains(HollowayHallTexts.GO_ON)),"while a bad reader is in his sight he warns nobody, however empty their hands");
            h.assertTrue(HollowayStanding.count(f.data(),hidden.getUUID(),Kind.COMPANY)==0,"a reader he cannot see is not counted with them");
            ticks(HallWalkers.HANDS+10);
            h.assertTrue(HollowayStanding.count(f.data(),friend.getUUID(),Kind.COMPANY)==1,"once a walk, not once a tick");
            walls.forEach((at,was)->f.in.setBlock(at,was,3));
            HallWalkers.clearAll();a.discard();
        });
    }

    /** Far down he wants hands far longer, and the crossbow is up at anyone who has not yet shown them. */
    @GameTest(template="empty",batch="holloway_standing_depth",timeoutTicks=2400)
    public static void deeperHeWaitsLongerWithTheCrossbowUp(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_deep",24,0.5,-4.5);
            var a=holloway(h,f,p,0.5,-9.5);look(p,a);ticks(HallWalkers.HANDS+5);
            h.assertTrue(Talk.lines(p).stream().noneMatch(l->l.contains(HollowayHallTexts.GO_ON)),"twenty-four doors down, the plain wait is not enough");
            h.assertTrue(a.gesture()==HollowayHalls.AIM,"and the crossbow is up while he waits");
            ticks(HollowayStanding.hands(24,Tier.PLAIN)-HallWalkers.HANDS);
            h.assertTrue(Talk.lines(p).stream().anyMatch(l->l.contains(HollowayHallTexts.GO_ON)),"held long enough, they are told: "+Talk.lines(p));
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.SHOWN)==1,"and showing their hands is on the record for them");
            HallWalkers.clearAll();a.discard();
        });
    }

    /** Hostile, far down: a bolt into the wall on sight; come too close and the next one hurts, and he goes. */
    @GameTest(template="empty",batch="holloway_standing_wound",timeoutTicks=2400)
    public static void aHostileReaderFarDownIsHurtForComingClose(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_hostile",24,0.5,-2.5);
            HollowayStanding.add(f.data(),p.getUUID(),Kind.STRUCK);HollowayStanding.add(f.data(),p.getUUID(),Kind.SHOT);
            vulnerable(p);float health=p.getHealth();
            var a=holloway(h,f,p,0.5,-14.5);int before=arrows(f,a);look(p,a);ticks(3);
            var heard=NativeTestPlayers.messages(p);
            h.assertTrue(said(heard,HollowayHallTexts.HOSTILE)&&arrows(f,a)==before+1,"a hostile reader gets a bolt into the wall on sight: "+heard);
            h.assertTrue(p.getHealth()==health,"and it does them no harm");
            var b=f.base(HALL);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-11.5,180,0);look(p,a);ticks(2);
            heard=NativeTestPlayers.messages(p);
            h.assertTrue(said(heard,HollowayHallTexts.WOUND),"come too close, far down, he says why: "+heard);
            h.assertTrue(p.getHealth()<health,"and the bolt hurts");
            h.assertTrue(HallWalkers.leaving(HALL),"and he goes");
            HallWalkers.clearAll();a.discard();
        });
    }

    /** The slights he perceives: a full hand too close, coming up behind him, a noise in his sight, hands kept full when asked. Once a walk each. */
    @GameTest(template="empty",batch="holloway_standing_slights",timeoutTicks=2400)
    public static void perceivedSlightsAreCountedOnceAWalk(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_slight",12,0.5,-7.5);var behind=reader(h,f,"standing_behind",12,1.5,-15.5);
            behind.teleportTo(f.in,behind.getX(),behind.getY()-40,behind.getZ(),0,0);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            var a=holloway(h,f,p,0.5,-10.5);look(p,a);ticks(10);
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.CLOSE)==1&&said(NativeTestPlayers.messages(p),HollowayHallTexts.KEEP_BACK),"a full hand too close is told to keep back, and it is counted once");
            HollowayHalls.talk(p,a);HollowayHalls.talk(p,a);
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.REFUSED)==1,"asked for their hands and keeping them full is counted, once a walk");
            HallWalkers.heard(f.in,p,p.blockPosition(),HallWalkers.LIGHT);HallWalkers.heard(f.in,p,p.blockPosition(),HallWalkers.LIGHT);
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.HEARD)==1&&said(NativeTestPlayers.messages(p),HollowayHallTexts.QUIET),"a noise made where he can see who made it is counted, once");
            // Behind him, close, unseen until now: he turns on them.
            var b=f.base(HALL);behind.teleportTo(f.in,b.getX()+1.5,b.getY(),b.getZ()-13.5,0,0);look(behind,a);ticks(2);
            h.assertTrue(HollowayStanding.count(f.data(),behind.getUUID(),Kind.BEHIND)==1&&said(NativeTestPlayers.messages(behind),HollowayHallTexts.BEHIND),"coming up behind him is counted and called out");
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.BEHIND)==0,"and only against the one who did it");
            HallWalkers.clearAll();a.discard();
        });
    }

    /** Two readers in the hall as he comes in, one at his back: neither came up behind him, whatever order the House lists them in. */
    @GameTest(template="empty",batch="holloway_standing_arrival",timeoutTicks=2400)
    public static void nobodyHasComeUpBehindHimAsHeComesIn(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var ahead=reader(h,f,"arrival_ahead",12,0.5,-18.5);var back=reader(h,f,"arrival_back",12,1.5,-10.5);
            var a=holloway(h,f,ahead,0.5,-13.5);look(ahead,a);look(back,a);
            h.assertTrue(a.hasLineOfSight(ahead)&&a.hasLineOfSight(back),"he has both in his sight as he comes");
            ticks(1);
            h.assertTrue(HollowayStanding.count(f.data(),back.getUUID(),Kind.BEHIND)==0&&!said(NativeTestPlayers.messages(back),HollowayHallTexts.BEHIND),"the reader at his back as he came in did not come up behind him");
            HallWalkers.clearAll();a.discard();
        });
    }

    /**
     * Two readers lost to him on the same tick, one he is through with and one he is still waiting on: the crossbow goes to where he
     * lost the one he is waiting on.
     */
    @GameTest(template="empty",batch="holloway_standing_lost",timeoutTicks=2400)
    public static void heAimsWhereHeLostTheReaderHeIsWaitingOn(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            // Side by side across the hall, he up the hall from them.
            var full=reader(h,f,"lost_full",12,-0.5,-18.5);var shown=reader(h,f,"lost_shown",12,1.5,-18.5);
            full.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            var a=holloway(h,f,full,0.5,-13.5);look(full,a);look(shown,a);
            h.assertTrue(a.hasLineOfSight(full)&&a.hasLineOfSight(shown),"he has both in his sight");
            ticks(HollowayStanding.hands(12,HollowayStanding.tier(f.data(),shown.getUUID()))+5);
            h.assertTrue(Talk.lines(shown).stream().anyMatch(l->l.contains(HollowayHallTexts.GO_ON)),"shown their hands, one is told to go on: "+Talk.lines(shown));
            h.assertTrue(Talk.lines(full).stream().noneMatch(l->l.contains(HollowayHallTexts.GO_ON)),"the other, hands full, is not");
            var fullAt=full.getEyePosition();var shownAt=shown.getEyePosition();
            // On one tick both go from his sight: the one with full hands walled in where they stand, the other gone from the hall.
            box(f,full);shown.teleportTo(f.in,shown.getX(),shown.getY()-40,shown.getZ(),0,0);
            ticks(2);
            h.assertFalse(a.hasLineOfSight(full),"walled in, they are out of his sight");
            double toFull=yaw(a,fullAt),toShown=yaw(a,shownAt);
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(toFull-toShown))>15,"the two were lost in different directions from him");
            h.assertTrue(a.gesture()==HollowayHalls.AIM&&Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYRot()-toFull))<8,
                    "the crossbow is on where he lost the reader he is waiting on: facing "+a.getYRot()+", them at "+toFull+", the other at "+toShown);
            HallWalkers.clearAll();a.discard();
        });
    }
    private static double yaw(LiteraryActor a,Vec3 at){var d=at.subtract(a.position());return Math.toDegrees(Math.atan2(d.z,d.x))-90;}

    /** Struck by a reader he cannot see, he writes nothing against them and sends no bolt their way; and he goes. */
    @GameTest(template="empty",batch="holloway_standing_unseen",timeoutTicks=2400)
    public static void struckByAReaderHeCannotSeeHeWritesNothingAndGoes(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_unseen",12,0.5,-4.5);var walls=box(f,p);
            var a=holloway(h,f,p,0.5,-8.5);ticks(3);NativeTestPlayers.messages(p);
            h.assertFalse(a.hasLineOfSight(p),"walled in, the reader is out of his sight");
            int before=arrows(f,a);
            a.hurt(f.in.damageSources().playerAttack(p),1F);
            h.assertTrue(HollowayStanding.count(f.data(),p.getUUID(),Kind.STRUCK)==0,"a blow from someone he cannot see is not on their record");
            h.assertTrue(arrows(f,a)==before,"and no bolt goes their way");
            h.assertTrue(HallWalkers.leaving(HALL),"but he goes");
            walls.forEach((at,was)->f.in.setBlock(at,was,3));
            HallWalkers.clearAll();a.discard();
        });
    }

    /** From eighteen doors down the crossbow is up at anyone who has not yet shown him their hands, the trusted too, until they do. */
    @GameTest(template="empty",batch="holloway_standing_trusted",timeoutTicks=2400)
    public static void farDownEvenTheTrustedAreAimedAtUntilTheyShowTheirHands(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_trusted",24,0.5,-4.5);
            for(int i=0;i<3;i++)HollowayStanding.add(f.data(),p.getUUID(),Kind.SHOWN);
            h.assertTrue(HollowayStanding.tier(f.data(),p.getUUID())==Tier.TRUSTED,"they have shown him their hands before");
            var a=holloway(h,f,p,0.5,-9.5);look(p,a);ticks(3);
            h.assertTrue(a.gesture()==HollowayHalls.AIM,"twenty-four doors down, the crossbow is up at them until they show their hands");
            ticks(HollowayStanding.hands(24,Tier.TRUSTED));
            h.assertTrue(Talk.lines(p).stream().anyMatch(l->l.contains(HollowayHallTexts.GO_ON)),"shown briefly, they are told: "+Talk.lines(p));
            h.assertTrue(a.gesture()!=HollowayHalls.AIM,"and it comes down");
            HallWalkers.clearAll();a.discard();
        });
    }

    /** Readers he sees within eight blocks of one another are one group: a bad reader costs all of it, not only those beside them. */
    @GameTest(template="empty",batch="holloway_standing_group",timeoutTicks=2400)
    public static void aBadReaderCostsTheirWholeGroupNotOnlyThoseBesideThem(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var near=reader(h,f,"standing_near",12,0.5,-11.5);var middle=reader(h,f,"standing_middle",12,1.5,-15.5);var thief=reader(h,f,"standing_group_thief",12,0.5,-20.5);
            camp(f,thief,"Looted");
            h.assertTrue(near.distanceTo(thief)>8&&near.distanceTo(middle)<=8&&middle.distanceTo(thief)<=8,"the near reader is not beside the thief, but beside one who is");
            var a=holloway(h,f,near,0.5,-9.5);for(var p:List.of(near,middle,thief))look(p,a);ticks(3);
            h.assertTrue(HollowayStanding.count(f.data(),middle.getUUID(),Kind.COMPANY)==1,"the reader beside the thief is marked for it");
            h.assertTrue(HollowayStanding.count(f.data(),near.getUUID(),Kind.COMPANY)==1,"and so is the reader beside them: they are one group");
            h.assertTrue(HollowayStanding.count(f.data(),thief.getUUID(),Kind.COMPANY)==0,"the thief is not marked for their own company");
            HallWalkers.clearAll();a.discard();
        });
    }

    /** 0.4.826: everyone is told who shot them, as this reader knew him, and not the last thing he said. */
    @GameTest(template="empty",batch="holloway_standing_killed",timeoutTicks=2400)
    public static void aReaderHisBoltKillsWasShotByAManNotByALine(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var p=reader(h,f,"standing_killed",24,0.5,-2.5);var other=NativeTestPlayers.survival(h,"standing_told");f.players.add(other);
            HollowayStanding.add(f.data(),p.getUUID(),Kind.STRUCK);HollowayStanding.add(f.data(),p.getUUID(),Kind.SHOT);vulnerable(p);
            var a=holloway(h,f,p,0.5,-14.5);look(p,a);ticks(3);
            p.setHealth(1);NativeTestPlayers.flush(other);NativeTestPlayers.messages(other);
            var b=f.base(HALL);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-11.5,180,0);look(p,a);ticks(2);
            h.assertTrue(p.isDeadOrDying(),"badly hurt already, and too close to him far down, the bolt kills them");
            NativeTestPlayers.flush(other);var told=NativeTestPlayers.messages(other).stream().filter(l->l.contains("standing_killed")).toList();
            h.assertTrue(told.size()==1&&!told.get(0).contains(HollowayHallTexts.WOUND)&&told.get(0).contains("the man with the crossbow"),"the others read who shot them, not what he said: "+told);
            HallWalkers.clearAll();a.discard();
        });
    }
}
