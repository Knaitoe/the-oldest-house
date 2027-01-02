package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.205, the Left-Right Game, played on the road with real readers on it: the teletype and the night begun at the toll; the
 * right turns carrying the reader on, fork after fork, until the road is closed for the night; the wrong one leaving them on
 * the salt, and backing out with her held in sight; the first night's lesson and a later lunge that ends the night; the flare
 * on the divider, the key from the phone box and the chained gate; a lit dormer slowing a reader until they look down; and the
 * wagon's tailgate and the convoy log.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class LeftRightTests {
    private LeftRightTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.LEFT_RIGHT;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);LeftRightGame.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}LeftRightGame.clearAll();}

    private static int count(ServerPlayer p,Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}
    private static void hold(ServerPlayer p,Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item)){var s=inv.getItem(i).copy();inv.setItem(i,ItemStack.EMPTY);p.setItemInHand(InteractionHand.MAIN_HAND,s);return;}}
    private static net.minecraft.nbt.CompoundTag road(LiteraryTests.Fixture f){return LeftRightGame.road(f.in.getServer());}
    /** Walks the reader down a branch past where the road carries them on: 0 left, 1 right. */
    private static void take(LiteraryTests.Fixture f,ServerPlayer p,int side){f.at(p,P,side==0?-7.5:7.5,0,-53.5);p.setYRot(180);p.setXRot(0);}
    private static void night(LiteraryTests.Fixture f,ServerPlayer p,int done){var own=f.own(p,P);own.putInt("Visit",done);own.putInt("Beat",done);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);f.arrive(p,P);}
    private static void hold(LiteraryTests.Fixture f){f.chunks.hold(f.out,new AABB(f.base(P)).inflate(48,8,64).move(16,0,-30));}

    @GameTest(template="empty",batch="left_right_toll",timeoutTicks=400)
    public static void theTeletypeGivesTheRuleAndTheFirstNightStartsOnTheLeft(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_toll",P);var l=f.out;var b=f.base(P);
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT&&WitnessAccount.Story.of(P.id())==WitnessAccount.Story.LEFT_RIGHT&&WitnessAccount.Story.LEFT_RIGHT.kind.equals("survival"),"an outdoor literary survival source over four nights");
        h.assertTrue(LiteraryRooms.source(P).equals(LeftRightRoad.TTY)&&LiteraryRooms.ending(P).equals(LeftRightRoad.LOGBOOK),"the teletype is the source and the convoy log the account");
        h.assertTrue(LeftRightBlock.is(l.getBlockState(b.offset(LeftRightRoad.TTY)),LeftRightBlock.Kind.TTY)&&LeftRightBlock.is(l.getBlockState(b.offset(LeftRightRoad.RADIO)),LeftRightBlock.Kind.RADIO)
            &&LeftRightBlock.is(l.getBlockState(b.offset(LeftRightRoad.DIVIDER_HEAD)),LeftRightBlock.Kind.JERSEY)&&LeftRightBlock.is(l.getBlockState(b.offset(-7,5,LeftRightRoad.FORK_Z)),LeftRightBlock.Kind.SIGN_L),"the booth's teletype and CB, the divider and the gantry's signs");
        var t=road(f);h.assertTrue(t.getBoolean("Run")&&t.getInt("RunVisit")==1&&t.getInt("J")==1&&t.getInt("Expect")==0&&t.getInt("Mode")==LeftRightGame.ROAD,"arriving begins the first night at the toll, starting on the left");
        f.source(p,P);h.assertTrue(f.own(p,P).getBoolean("Read_Source"),"the teletype roll is read");
        h.succeed();
    }
    @AfterBatch(batch="left_right_toll") public static void tollDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="left_right_turns",timeoutTicks=2400)
    public static void eachRightTurnCarriesTheReaderOnUntilTheRoadIsClosedForTheNight(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_turns",P);var b=f.base(P);
        var seq=h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"));
        int[] sides={0,1,0,1};
        for(int i=0;i<4;i++){int side=sides[i],n=i;
            seq=seq.thenExecute(()->take(f,p,side))
                .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==n+2,"turn "+(n+1)+" the right way carries the reader on"))
                .thenExecute(()->h.assertTrue(p.getZ()-b.getZ()>-27&&p.getZ()-b.getZ()<-14&&Math.abs(p.getX()-b.getX())<5,"back on the approach, the next fork ahead in the fog"));
        }
        seq.thenExecute(()->{var t=road(f);var own=f.own(p,P);
                h.assertTrue(own.getString("Turns205_1").equals("LRLR")&&t.getInt("Mode")==LeftRightGame.CLOSED&&own.getInt("Beat")==1,"four forks, left, right, left, right, and the night is done");
                h.assertTrue(LeftRightBlock.is(f.out.getBlockState(b.offset(-6,0,LeftRightRoad.FORK_Z-2)),LeftRightBlock.Kind.JERSEY),"barriers are out across both branches");})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_turns") public static void turnsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="left_right_salt",timeoutTicks=2400)
    public static void aWrongTurnEndsInSaltAndBackingOutWithHerInSightMakesItAForkAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_salt",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"))
            .thenExecute(()->{f.at(p,P,7.5,0,-40.5);p.setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the first fork taken right, the wrong way, ends in salt"))
            .thenExecute(()->{var t=road(f);h.assertTrue(p.getX()-b.getX()>LeftRightRoad.SAC_X0&&f.own(p,P).getInt("Sacs205")==1,"the reader is out on the salt");
                h.assertTrue(LeftRightBlock.is(f.out.getBlockState(b.offset(t.getInt("MarjX"),0,t.getInt("MarjZ"))),LeftRightBlock.Kind.MARJORIE),"she is standing by the cars");})
            .thenIdle(20)
            .thenExecute(()->{var t=road(f);h.assertTrue(t.getInt("Mode")==LeftRightGame.SAC&&t.getInt("MarjZ")==LeftRightRoad.MARJORIE.getZ(),"held in sight, she does not move");
                f.at(p,P,LeftRightRoad.SAC_ENTRY.x,0,LeftRightRoad.SAC_LINE+.8);p.lookAt(EntityAnchorArgument.Anchor.EYES,LeftRightRoad.at(b,t.getInt("MarjX")+.5,1.6,t.getInt("MarjZ")+.5));})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.ROAD&&f.own(p,P).getInt("Backed205")==1,"backing out across the salt's edge with her in sight makes it the road again"))
            .thenExecute(()->h.assertTrue(road(f).getInt("J")==1&&p.getX()-b.getX()<5&&p.getZ()-b.getZ()<-14,"at the same fork, on the approach"))
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_salt") public static void saltDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="left_right_lunge",timeoutTicks=2400)
    public static void theFirstLungeIsALessonAndTheNextEndsTheNight(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_lunge",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"))
            .thenExecute(()->{f.at(p,P,7.5,0,-40.5);p.setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"on the salt"))
            .thenExecute(()->{p.setYRot(0);p.setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(road(f).getBoolean("Taught")&&road(f).getInt("Mode")==LeftRightGame.ROAD,"turning away the first night, she comes, and Apollo explains; the reader is back at the fork"))
            .thenExecute(()->{h.assertTrue(f.own(p,P).getBoolean("Taught205")&&f.own(p,P).getInt("Lunged205")==0,"the lesson costs nothing");f.at(p,P,7.5,0,-40.5);p.setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the wrong way again"))
            .thenExecute(()->{p.setYRot(0);p.setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Lunged205")==1,"turning away a second time, the night is over"))
            .thenExecute(()->{var own=f.own(p,P);h.assertTrue(own.getInt("Beat")==0&&own.getString("Turns205_1").isEmpty(),"the night is not done");
                h.assertTrue(!(p.getX()-b.getX()>LeftRightRoad.SAC_X0-1),"the reader is off the salt");})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_lunge") public static void lungeDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="left_right_bluejay",timeoutTicks=2400)
    public static void aFlareOnTheDividerLetsTheReaderWalkTheWrongWayForTheKeyToTheChainedGate(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_bluejay",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);night(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2&&road(f).getInt("Expect")==1,"the second night starts on the right"))
            .thenExecute(()->{f.click(p,P,LeftRightRoad.CRATE);h.assertTrue(count(p,LeftRightRegistry.FLARE.get())==1,"a flare from the crate");take(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2&&road(f).getInt("Expect")==0,"right at the first fork"))
            .thenExecute(()->{h.assertTrue(LeftRightBlock.is(f.out.getBlockState(b.offset(-7,0,LeftRightRoad.GATE_Z)),LeftRightBlock.Kind.GATE)&&LeftRightBlock.is(f.out.getBlockState(b.offset(LeftRightRoad.KEY_HOOK)),LeftRightBlock.Kind.KEY_HOOK),"the left is chained and the phone box is down the right");
                // 0.4.826: by hand, through the use that the House's guard answers, and the gate goes from the trees to the trees.
                var divider=b.offset(0,0,LeftRightRoad.FORK_Z);f.at(p,P,1.5,0,LeftRightRoad.FORK_Z+1.5);hold(p,LeftRightRegistry.FLARE.get());
                p.gameMode.useItemOn(p,f.out,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(divider.getCenter().add(0,.5,0),Direction.UP,divider,false));
                h.assertTrue(LeftRightBlock.is(f.out.getBlockState(divider.above()),LeftRightBlock.Kind.FLARE)&&count(p,LeftRightRegistry.FLARE.get())==0,"the flare struck on the divider burns there: "+f.out.getBlockState(divider.above())+", in the pack "+count(p,LeftRightRegistry.FLARE.get()));
                for(int x=-13;x<=-3;x++)h.assertTrue(!f.out.getBlockState(b.offset(x,0,LeftRightRoad.GATE_Z)).getCollisionShape(f.out,b.offset(x,0,LeftRightRoad.GATE_Z)).isEmpty(),"no way round the chained gate: open at x "+x);
                f.at(p,P,8.5,0,-43.5);})
            .thenIdle(10)
            .thenExecute(()->{h.assertTrue(road(f).getInt("Mode")==LeftRightGame.ROAD,"with the flare burning on the divider the wrong branch is only a road");
                f.click(p,P,LeftRightRoad.PAYPHONE);h.assertTrue(f.own(p,P).getInt("Bonnie205")==1,"Bonnie on the line");
                f.click(p,P,LeftRightRoad.KEY_HOOK);h.assertTrue(count(p,LeftRightRegistry.KEY.get())==1&&f.own(p,P).getBoolean("Key205"),"the conduit key from the hook");
                hold(p,LeftRightRegistry.KEY.get());f.click(p,P,new BlockPos(-7,0,LeftRightRoad.GATE_Z));
                h.assertTrue(f.out.getBlockState(b.offset(-7,0,LeftRightRoad.GATE_Z)).getValue(LeftRightBlock.STAGE)==1&&f.own(p,P).getBoolean("Gate205"),"the key opens the chained gate");
                take(f,p,0);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==3&&f.own(p,P).getString("Turns205_2").equals("RL"),"through the gate and left, the right way"))
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_bluejay") public static void bluejayDone(ServerLevel l){close();}
    /**
     * 0.4.854: the road asks the gate itself whether anybody has opened it. Whoever had come over it some other way, by a pearl thrown from before it or up from a boat beside the divider, was taken for having gone through, and the road
     * went on without its key. They are before the fork again, and the gate is as it was; with the padlock turned the same branch is the way on.
     */
    @GameTest(template="empty",batch="left_right_over_the_gate_0854",timeoutTicks=4000)
    public static void whoeverComesOverTheChainedGateIsNotThroughIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] c={f.player("left_right_over",P)};var l=f.out;var b=f.base(P);
        java.util.function.Supplier<Vec3> rel=()->c[0].position().subtract(Vec3.atLowerCornerOf(b));
        h.startSequence().thenExecute(()->{hold(f);night(f,c[0],1);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2&&road(f).getInt("Expect")==1,"the second night")).thenExecute(()->take(f,c[0],1))
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2&&LeftRightBlock.is(l.getBlockState(b.offset(-7,0,LeftRightRoad.GATE_Z)),LeftRightBlock.Kind.GATE),"the left way is chained"))
            .thenExecute(()->{var p=c[0];f.at(p,P,-7.5,0,-30.5);p.setYRot(180);p.setYHeadRot(180);p.setXRot(-15);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(net.minecraft.world.item.Items.ENDER_PEARL));
                h.assertTrue(p.gameMode.useItem(p,l,p.getMainHandItem(),InteractionHand.MAIN_HAND).consumesAction(),"a pearl thrown over the gate");NativeTestPlayers.messages(p);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")!=2||rel.get().z<-38||NativeTestPlayers.messages(c[0]).stream().anyMatch(m->m.contains("the fork ahead")),"they are over it"))
            .thenExecute(()->{if(road(f).getInt("J")==2&&rel.get().z<-38)f.at(c[0],P,-7.5,0,-52.5);}).thenIdle(10)
            .thenExecute(()->{var r=rel.get();h.assertTrue(road(f).getInt("J")==2&&r.z>-28&&r.z<0,"the road does not go on for whoever came over the gate: fork "+road(f).getInt("J")+", they are at "+r);
                h.assertTrue(l.getBlockState(b.offset(-7,0,LeftRightRoad.GATE_Z)).getValue(LeftRightBlock.STAGE)==0,"and the gate is chained as it was");
                for(int x=LeftRightRoad.GATE_W;x<=LeftRightRoad.GATE_E;x++)for(int y=0;y<=1;y++){var at=b.offset(x,y,LeftRightRoad.GATE_Z);l.setBlock(at,l.getBlockState(at).setValue(LeftRightBlock.STAGE,1),2);}
                take(f,c[0],0);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==3,"with the padlock turned it is the way on"))
            .thenExecute(()->{close();h.succeed();});
    }
    @AfterBatch(batch="left_right_over_the_gate_0854") public static void overTheGateDone(ServerLevel l){close();}
    /** 0.4.854: the chained gate is gone through with the key, and not around. The wood between the branches comes to a point right where the gate meets it, and there two steps beside the gate had been open. */
    @GameTest(template="empty",batch="left_right_around",timeoutTicks=2400)
    public static void nobodyGoesAroundTheChainedGate(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_around",P);var b=f.base(P);
        java.util.function.BooleanSupplier behind=()->OnFoot.from(f.out,new BoundingBox(b.getX()-16,b.getY()-2,b.getZ()-57,b.getX()+16,b.getY()+9,b.getZ()-14),b.offset(-7,0,-30)).reached().stream().anyMatch(s->s.x()-b.getX()<=-3&&s.z()-b.getZ()<=LeftRightRoad.GATE_Z-2);
        h.startSequence().thenExecute(()->{hold(f);night(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2&&road(f).getInt("Expect")==1,"the second night starts on the right")).thenExecute(()->take(f,p,1))
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2&&LeftRightBlock.is(f.out.getBlockState(b.offset(-7,0,LeftRightRoad.GATE_Z)),LeftRightBlock.Kind.GATE),"at its second fork the left is chained"))
            .thenExecute(()->f.at(p,P,-1.5,0,-34.5)).thenExecuteFor(40,()->Leap.keys(p,180,true,true))
            .thenExecute(()->{
                h.assertTrue(road(f).getInt("J")==2&&p.getZ()-b.getZ()>LeftRightRoad.GATE_Z,"between the barrier and the gate nobody gets by, walking and jumping: at "+p.position().subtract(Vec3.atLowerCornerOf(b))+", fork "+road(f).getInt("J"));
                h.assertTrue(!behind.getAsBoolean(),"nor from anywhere else before it");
                p.getInventory().add(new ItemStack(LeftRightRegistry.KEY.get()));hold(p,LeftRightRegistry.KEY.get());f.click(p,P,new BlockPos(-7,0,LeftRightRoad.GATE_Z));
                h.assertTrue(f.own(p,P).getBoolean("Gate205")&&behind.getAsBoolean(),"and with the key one goes through");})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_around") public static void aroundDone(ServerLevel l){close();}
    /**
     * 0.4.854: a second night that she has ended is begun again as the second night, and the crate had counted its three flares by the night's number: whoever had used them all got no more. Without a flare on the divider nobody gets
     * to the key of the chained gate, so a reader alone could never come to the end of the road. And the road log holds the turns of the night as it was done: those of the lost one stood before them, two rights one after the other.
     */
    @GameTest(template="empty",batch="left_right_flares_0854",timeoutTicks=4000)
    public static void aNightBegunAgainHasItsThreeFlares(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_flares",P);var flare=LeftRightRegistry.FLARE.get();
        h.startSequence().thenExecute(()->{hold(f);night(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2&&road(f).getInt("Expect")==1,"the second night"))
            .thenExecute(()->{for(int i=0;i<4;i++)f.click(p,P,LeftRightRoad.CRATE);h.assertTrue(count(p,flare)==3,"three flares a night, and not a fourth: "+count(p,flare));p.getInventory().clearContent();take(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"right at the first fork")).thenExecute(()->{f.at(p,P,8.5,0,-40.5);p.setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the wrong way at the second"))
            .thenExecute(()->{p.setYRot(0);p.setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Lunged205")==1,"turned away from her: the night is over")).thenIdle(5)
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(p),"they are out"))
            .thenExecute(()->{f.arrive(p,P);h.assertTrue(road(f).getInt("RunVisit")==2&&f.own(p,P).getInt("Beat")==1,"back on the road it is the second night again: "+road(f));
                for(int i=0;i<4;i++)f.click(p,P,LeftRightRoad.CRATE);h.assertTrue(count(p,flare)==3,"and the crate has its three flares for them: "+count(p,flare));take(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"right at the first fork again"))
            .thenExecute(()->{h.assertTrue(f.own(p,P).getString("Turns205_2").equals("R"),"the road log has this night's turns: "+f.own(p,P).getString("Turns205_2"));
                // The night done, a friend's second night is walked with them, and written in the friend's log.
                var own=f.own(p,P);own.putInt("Beat",2);own.putString("Turns205_2","RLR");LiteraryVignettes.save(f.data(),p.getUUID(),P,own);var t=road(f);t.putInt("J",1);t.putInt("Expect",1);LiteraryVignettes.shared(f.data(),P,t);take(f,p,1);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"and once more"))
            .thenExecute(()->h.assertTrue(f.own(p,P).getString("Turns205_2").equals("RLR"),"a night that is done stays in the log as it was: "+f.own(p,P).getString("Turns205_2")))
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_flares_0854") public static void flaresDone(ServerLevel l){close();}
    /**
     * 0.4.854: nothing took the key to the chained gate back. Whoever had quit with it, or was put out with it in their pack, went through the gate of the next second night with it, past the flare, the wrong branch and the telephone, and
     * that night's own key hung on its hook still. Whoever only loses the connection for a moment is back in the same night, and keeps it.
     */
    @GameTest(template="empty",batch="left_right_old_key_0854",timeoutTicks=6000)
    public static void theKeyOfANightThatIsGoneIsGoneWithIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] c={f.player("left_right_old_key",P)};var key=LeftRightRegistry.KEY.get();
        // Off its hook before the road has looked where they stand.
        Runnable take=()->{f.at(c[0],P,8.5,0,-43.5);f.click(c[0],P,LeftRightRoad.KEY_HOOK);h.assertTrue(count(c[0],key)==1,"the key off its hook");};
        h.startSequence().thenExecute(()->{hold(f);night(f,c[0],1);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2&&road(f).getInt("Expect")==1,"the second night")).thenExecute(()->take(f,c[0],1))
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"the second fork"))
            .thenExecute(()->{take.run();f.at(c[0],P,.5,0,-20.5);CameBackTests.quits(f,c[0]);c[0]=CameBackTests.back(f,c[0]);}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(road(f).getInt("J")==2&&count(c[0],key)==1,"back in the same night they have its key: fork "+road(f).getInt("J")+", keys "+count(c[0],key));CameBackTests.quits(f,c[0]);})
            .thenWaitUntil(()->h.assertTrue(!road(f).getBoolean("Run"),"the road is empty, and set back"))
            .thenExecute(()->c[0]=CameBackTests.back(f,c[0])).thenIdle(10)
            .thenExecute(()->{h.assertTrue(road(f).getInt("RunVisit")==2&&road(f).getInt("J")==1,"another second night: "+road(f));
                h.assertTrue(count(c[0],key)==0,"whoever had quit with the key has it on the next night, and it opens that one's gate");take(f,c[0],1);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"the second fork again"))
            .thenExecute(()->{take.run();f.at(c[0],P,8.5,0,-40.5);c[0].setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the wrong way, and no flare"))
            .thenExecute(()->{c[0].setYRot(0);c[0].setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(f.own(c[0],P).getInt("Lunged205")==1,"she ends the night")).thenIdle(5)
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(c[0]),"they are out"))
            .thenExecute(()->{f.arrive(c[0],P);h.assertTrue(road(f).getInt("J")==1,"a third");h.assertTrue(count(c[0],key)==0,"nor does whoever was put out with it bring it back in");close();h.succeed();});
    }
    @AfterBatch(batch="left_right_old_key_0854") public static void oldKeyDone(ServerLevel l){close();}
    /**
     * 0.4.854: and with the key gone off the road, in the pack of a friend who has quit or walked out, whoever was still there had an empty hook and a chained gate for the rest of that night. It hangs on its hook again, and only then.
     */
    @GameTest(template="empty",batch="left_right_lost_key_0854",timeoutTicks=4000)
    public static void aKeyThatHasLeftTheRoadHangsOnItsHookAgain(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] c={f.player("left_right_key_holder",P),null};var l=f.out;var b=f.base(P);var key=LeftRightRegistry.KEY.get();
        java.util.function.IntSupplier hook=()->l.getBlockState(b.offset(LeftRightRoad.KEY_HOOK)).getValue(LeftRightBlock.STAGE);
        h.startSequence().thenExecute(()->{hold(f);night(f,c[0],1);c[1]=f.player("left_right_key_friend",P);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2&&road(f).getInt("Expect")==1,"the second night")).thenExecute(()->take(f,c[0],1))
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2&&hook.getAsInt()==0,"the second fork, the key on its hook"))
            .thenExecute(()->{f.at(c[0],P,8.5,0,-43.5);f.click(c[0],P,LeftRightRoad.KEY_HOOK);h.assertTrue(count(c[0],key)==1&&hook.getAsInt()==1,"one of them takes it");f.at(c[0],P,.5,0,-20.5);}).thenIdle(100)
            .thenExecute(()->{h.assertTrue(hook.getAsInt()==1,"with the key in a pack on the road its hook is empty");hold(c[0],key);c[0].drop(true);h.assertTrue(count(c[0],key)==0,"laid on the road");}).thenIdle(100)
            .thenExecute(()->{h.assertTrue(hook.getAsInt()==1,"and with the key lying on the road");for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(b).inflate(60),e->e.getItem().is(key))){c[0].getInventory().add(e.getItem().copy());e.discard();}
                h.assertTrue(count(c[0],key)==1,"picked up again");CameBackTests.quits(f,c[0]);}).thenIdle(100)
            .thenExecute(()->{h.assertTrue(road(f).getInt("J")==2&&hook.getAsInt()==0,"with its holder gone it hangs there again for the friend who is left: fork "+road(f).getInt("J")+", hook "+hook.getAsInt());
                f.at(c[1],P,8.5,0,-43.5);f.click(c[1],P,LeftRightRoad.KEY_HOOK);hold(c[1],key);f.click(c[1],P,new BlockPos(-7,0,LeftRightRoad.GATE_Z));f.at(c[1],P,.5,0,-20.5);
                h.assertTrue(l.getBlockState(b.offset(-7,0,LeftRightRoad.GATE_Z)).getValue(LeftRightBlock.STAGE)==1&&count(c[1],key)==0,"who opens the gate with it");}).thenIdle(100)
            .thenExecute(()->{h.assertTrue(hook.getAsInt()==1,"and no other key is wanted then");close();h.succeed();});
    }
    @AfterBatch(batch="left_right_lost_key_0854") public static void lostKeyDone(ServerLevel l){close();}
    /**
     * 0.4.854: while somebody is out on the salt the road does not look at its branches, and a friend who has come in by the door meanwhile may be well down the wrong one by the time it is only the road again. The road took them for
     * having chosen, for everybody: whoever had just backed out as they should was out there once more two ticks later.
     */
    @GameTest(template="empty",batch="left_right_friend_branch",timeoutTicks=4000)
    public static void whoeverBacksOutOfTheSaltStaysOutWhereverAFriendHasWalked(GameTestHelper h){
        var f=fixture(h);var a=f.player("left_right_backs",P);var b=f.base(P);var c=new ServerPlayer[1];var fog=new java.util.ArrayList<Integer>();var said=new java.util.ArrayList<String>();var wrong=new java.util.ArrayList<String>();
        Runnable watch=()->{var t=road(f);a.lookAt(EntityAnchorArgument.Anchor.EYES,LeftRightRoad.at(b,t.getInt("MarjX")+.5,1.6,t.getInt("MarjZ")+.5));};
        Runnable hear=()->{for(var k:NativeTestPlayers.packets(c[0])){
            if(k instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket q&&q.payload() instanceof io.github.knaitoe.theoldesthouse.network.LeftRightFogPayload g)fog.add(g.mode());
            if(k instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket q)said.add(q.content().getString());}};
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"))
            .thenExecute(()->{f.at(a,P,7.5,0,-40.5);a.setYRot(180);}).thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the one is out on the salt"))
            .thenExecute(()->{watch.run();c[0]=f.player("left_right_branch",P);f.at(c[0],P,7.5,0,-45.5);}).thenIdle(20)
            .thenWaitUntil(()->h.assertTrue(f.in.getServer().getTickCount()%40==3,"a moment after the fog was last sent"))
            .thenExecute(()->{h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC&&f.own(a,P).getInt("Sacs205")==1&&f.own(c[0],P).getInt("Sacs205")==0,"the friend is down the wrong branch, and nothing has come of it");hear.run();fog.clear();said.clear();
                f.at(a,P,LeftRightRoad.SAC_ENTRY.x,0,LeftRightRoad.SAC_LINE+.8);watch.run();})
            .thenWaitUntil(()->h.assertTrue(f.own(a,P).getInt("Backed205")==1,"the one backs out with her in sight")).thenIdle(4)
            .thenExecute(()->{hear.run();if(!fog.contains(1))wrong.add("the salt's white does not go for the friend in the same moment: "+fog);})
            .thenIdle(20).thenExecute(()->{hear.run();
                if(road(f).getInt("Mode")!=LeftRightGame.ROAD||f.own(a,P).getInt("Sacs205")!=1)wrong.add("whoever had backed out is out there again: mode "+road(f).getInt("Mode")+", sent there "+f.own(a,P).getInt("Sacs205")+" times");
                if(c[0].getZ()-b.getZ()<=LeftRightRoad.FORK_Z||f.own(c[0],P).getInt("Sacs205")!=0||said.stream().noneMatch(m->m.contains("the fork ahead")))wrong.add("the friend is not before the fork again and told so: at "+c[0].position().subtract(Vec3.atLowerCornerOf(b))+", "+said);
                h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_friend_branch") public static void friendBranchDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="left_right_jubilation",timeoutTicks=2400)
    public static void inJubilationALitWindowSlowsTheReaderUntilTheyLookDownAtTheLine(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_jubilation",P);var b=f.base(P);var window=new BlockPos(-8,4,-21);
        h.startSequence().thenExecute(()->{hold(f);night(f,p,2);LeftRightGame.HOLD_LIT.add(window);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==3&&LeftRightBlock.is(f.out.getBlockState(b.offset(window)),LeftRightBlock.Kind.DORMER),"Jubilation's houses with only dormer windows"))
            .thenWaitUntil(()->h.assertTrue(f.out.getBlockState(b.offset(window)).getValue(LeftRightBlock.STAGE)==1,"a window lights"))
            // The other dormers light at random as the night goes on, and one may already have held the reader on the way in:
            // the count starts clean here, so it counts this window alone.
            .thenExecute(()->{f.at(p,P,.5,0,-16.5);var own=f.own(p,P);own.putInt("Gaze205",0);own.putInt("Locks205",0);own.putBoolean("GazeEp205",false);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                p.lookAt(EntityAnchorArgument.Anchor.EYES,b.offset(window).getCenter());})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Gaze205")>=5&&p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"left_right_gaze"))!=null,"looking at the lit window, the reader's legs go slow"))
            .thenExecute(()->p.setXRot(60))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Gaze205")==0&&p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"left_right_gaze"))==null,"looking down at the yellow line lets it go"))
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("Locks205")==1,"the account will say it held them once"))
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_jubilation") public static void jubilationDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="left_right_wagon",timeoutTicks=2400)
    public static void onTheLastNightTheWagonsTailgateEndsTheRoadAndTheLogResolvesIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_wagon",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);f.source(p,P);night(f,p,3);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==4&&road(f).getInt("Expect")==1,"the fourth night, starting on the right"))
            .thenExecute(()->take(f,p,1)).thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"right"))
            .thenExecute(()->take(f,p,0)).thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.END,"left, and the road ends"))
            .thenExecute(()->{h.assertTrue(LeftRightBlock.is(f.out.getBlockState(b.offset(LeftRightRoad.TAILGATE)),LeftRightBlock.Kind.TAILGATE)&&f.out.getBlockState(b.offset(0,-1,-32)).isAir(),"Alice's wagon idles before the sinkhole");
                h.assertTrue(!f.own(p,P).getBoolean("Ready"),"nothing is done until the tailgate comes down");
                f.click(p,P,LeftRightRoad.TAILGATE);var own=f.own(p,P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals("opened_the_tailgate")&&f.out.getBlockState(b.offset(LeftRightRoad.TAILGATE)).getValue(LeftRightBlock.STAGE)==1,"the tailgate down ends the road");
                var flare=p.getInventory().items.stream().filter(s->s.is(LeftRightRegistry.FLARE.get())).findFirst();
                h.assertTrue(flare.isPresent()&&flare.get().get(DataComponents.CUSTOM_DATA).copyTag().hasUUID(LiteraryVignettes.OWNER),"Apollo's last flare is the reader's own");
                var text=LeftRightTexts.accountText("x",own);h.assertTrue(text.contains("Night four")&&text.contains("tailgate"),"the road log ends at the wagon");
                h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.LEFT_RIGHT),"nothing resolves until the log is read");
                f.read(p,P,LeftRightRoad.LOGBOOK);
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.LEFT_RIGHT)&&f.own(p,P).getBoolean("Completed"),"reading the log at the booth resolves the road for this reader");})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_wagon") public static void wagonDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.854: whoever quits in there and comes back
    private static final String AGAIN="It is the road again, and the fork ahead",HERS="She was there before you had turned your head";
    private static final Vec3 FORK=new Vec3(.5,0,-16.5);
    private static Vec3 rel(LiteraryTests.Fixture f,ServerPlayer p){return p.position().subtract(Vec3.atLowerCornerOf(f.base(P)));}
    /** The way out of the road, for whoever is sent back through their own door. */
    private static void way(LiteraryTests.Fixture f,ServerPlayer p){f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(f.in.dimension(),Vec3.atBottomCenterOf(f.origin.offset(0,0,-3)),180,false));}

    /** With the night over, they were taken for people who have just come back, and for the tenth of a second it takes to go dark stood at the fork and were told so. */
    @GameTest(template="empty",batch="left_right_out0854",timeoutTicks=2400)
    public static void whoeverSheSendsOutIsNotStoodAtTheForkOnTheWay(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_out",P);var wrong=new java.util.ArrayList<String>();var q=new ServerPlayer[1];var said=new java.util.HashMap<ServerPlayer,java.util.List<String>>();int[] n={0};
        h.startSequence().thenExecute(()->{hold(f);night(f,p,1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2,"the second night"))
            .thenExecute(()->{q[0]=f.player("left_right_out_too",P);way(f,p);way(f,q[0]);f.at(p,P,-7.5,0,-40.5);p.setYRot(180);q[0].setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the wrong way, and the salt"))
            .thenExecute(()->{for(var r:java.util.List.of(p,q[0])){NativeTestPlayers.messages(r);said.put(r,new java.util.ArrayList<>());r.setYRot(0);r.setXRot(0);}})
            .thenExecuteFor(60,()->{n[0]++;for(var r:java.util.List.of(p,q[0])){said.get(r).addAll(NativeTestPlayers.messages(r));if(LiteraryVignettes.inside(r,P)&&rel(f,r).x<LeftRightRoad.SAC_X0-1)wrong.add(r.getGameProfile().getName()+" stands on the road after "+n[0]+" ticks: "+rel(f,r));}})
            .thenExecute(()->{for(var r:java.util.List.of(p,q[0])){var name=r.getGameProfile().getName();var lines=said.get(r);
                    if(LiteraryVignettes.inside(r,P))wrong.add(name+" is still in there: "+rel(f,r));if(f.own(r,P).getInt("Lunged205")!=1)wrong.add(name+" lunged at "+f.own(r,P).getInt("Lunged205")+" times");
                    if(lines.stream().noneMatch(m->m.contains(HERS))||lines.stream().anyMatch(m->m.contains(AGAIN)))wrong.add(name+" is told "+lines);}
                h.assertTrue(wrong.isEmpty(),"whoever turned their head goes out, and hears nothing of a fork: "+wrong);})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_out0854") public static void outDone(ServerLevel l){close();}

    /** The road took them for somebody who has just walked in there: the wrong way, out on the salt, and whoever was with them too. */
    @GameTest(template="empty",batch="left_right_branch0854",timeoutTicks=6000)
    public static void whoeverComesBackToABranchHasNotChosenItAnew(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("left_right_branch",P)};var friend=new ServerPlayer[1];var at=new Vec3[1];
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"))
            .thenExecute(()->{friend[0]=f.player("left_right_goes_on",P);f.at(p[0],P,-7.5,0,-45.5);}).thenIdle(6)
            .thenExecute(()->{h.assertTrue(road(f).getInt("J")==1&&road(f).getInt("Mode")==LeftRightGame.ROAD,"left at the first fork, the right way");CameBackTests.quits(f,p[0]);}).thenIdle(4)
            .thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(20)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(rel(f,p[0]).distanceTo(new Vec3(-7.5,0,-45.5))<.1&&said.stream().noneMatch(m->m.contains(AGAIN)),"back while that is still the way, they are where they were: "+rel(f,p[0])+", told "+said);
                CameBackTests.quits(f,p[0]);take(f,friend[0],0);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"the friend goes on to the next fork"))
            .thenExecute(()->{at[0]=friend[0].position();NativeTestPlayers.messages(friend[0]);p[0]=CameBackTests.back(f,p[0]);}).thenIdle(20)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(road(f).getInt("Mode")==LeftRightGame.ROAD&&f.own(friend[0],P).getInt("Sacs205")==0&&f.own(p[0],P).getInt("Sacs205")==0&&friend[0].position().distanceToSqr(at[0])<.01,
                    "nobody has taken a wrong way: mode "+road(f).getInt("Mode")+", the friend "+rel(f,friend[0])+" out on the salt "+f.own(friend[0],P).getInt("Sacs205")+" times, they "+rel(f,p[0])+" "+f.own(p[0],P).getInt("Sacs205")+" times");
                h.assertTrue(rel(f,p[0]).distanceTo(FORK)<.1&&said.stream().filter(m->m.contains(AGAIN)).count()==1,"they stand before the fork: "+rel(f,p[0])+", told "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_branch0854") public static void branchDone(ServerLevel l){close();}

    /** With nobody left on the road the night begins anew, and starts on its own side again. */
    @GameTest(template="empty",batch="left_right_anew0854",timeoutTicks=4000)
    public static void whoeverComesBackToANewNightHasNotTakenAWrongWayInIt(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("left_right_anew",P)};
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident")).thenExecute(()->take(f,p[0],0))
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("J")==2,"on to the second fork")).thenExecute(()->f.at(p[0],P,7.5,0,-45.5)).thenIdle(6)
            .thenExecute(()->{h.assertTrue(road(f).getInt("J")==2&&road(f).getInt("Mode")==LeftRightGame.ROAD,"right at the second fork, the right way");CameBackTests.quits(f,p[0]);})
            .thenWaitUntil(()->h.assertTrue(!road(f).getBoolean("Run"),"the road is laid again")).thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(20)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(road(f).getInt("J")==1&&road(f).getInt("Mode")==LeftRightGame.ROAD&&f.own(p[0],P).getInt("Sacs205")==0&&rel(f,p[0]).distanceTo(FORK)<.1&&said.stream().anyMatch(m->m.contains(AGAIN)),
                "they stand before the first fork, and have taken no wrong way: mode "+road(f).getInt("Mode")+", "+rel(f,p[0])+", out on the salt "+f.own(p[0],P).getInt("Sacs205")+" times, told "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_anew0854") public static void anewDone(ServerLevel l){close();}

    /** Jubilation's houses stand where the trees of the other nights have a strip of grass before them. */
    @GameTest(template="empty",batch="left_right_behind0854",timeoutTicks=4000)
    public static void whoeverQuitBeforeTheTreesIsNotShutInBehindTheHouses(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("left_right_behind",P)};var friend=new ServerPlayer[1];var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"))
            .thenExecute(()->f.at(p[0],P,-11.5,0,-43.5)).thenIdle(4).thenExecute(()->{h.assertTrue(road(f).getInt("Mode")==LeftRightGame.ROAD&&CameBackTests.home(p[0],P,b),"beside the left branch, by the trees: "+CameBackTests.where(p[0],b));CameBackTests.quits(f,p[0]);})
            .thenWaitUntil(()->h.assertTrue(!road(f).getBoolean("Run"),"the road is laid again")).thenExecute(()->{friend[0]=NativeTestPlayers.survival(h,"left_right_third");f.players.add(friend[0]);night(f,friend[0],2);})
            .thenIdle(5).thenExecute(()->{h.assertTrue(road(f).getInt("RunVisit")==3,"a friend's third night");f.at(friend[0],P,.5,0,-6.5);p[0]=CameBackTests.back(f,p[0]);}).thenIdle(40)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(CameBackTests.home(p[0],P,b)&&road(f).getInt("Mode")==LeftRightGame.ROAD,"they are not behind the houses: "+CameBackTests.where(p[0],b)+", told "+said);
                h.assertTrue(friend[0].position().distanceToSqr(LeftRightRoad.at(b,.5,0,-6.5))<.01,"and the friend is where they were");})
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_behind0854") public static void behindDone(ServerLevel l){close();}

    /** She goes by who looks at her; and so she did by who stood on the road, where nobody can see her. */
    @GameTest(template="empty",batch="left_right_look0854",timeoutTicks=4000)
    public static void whoeverStandsOnTheRoadDoesNotBringHerOnAFriendOnTheSalt(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("left_right_road",P)};var friend=new ServerPlayer[1];var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);night(f,p[0],1);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&road(f).getInt("RunVisit")==2,"the second night"))
            .thenExecute(()->{friend[0]=f.player("left_right_on_the_salt",P);f.at(p[0],P,.5,0,-20.5);p[0].setYRot(90);p[0].setXRot(0);}).thenIdle(4)
            .thenExecute(()->{CameBackTests.quits(f,p[0]);f.at(friend[0],P,-7.5,0,-40.5);friend[0].setYRot(180);})
            .thenWaitUntil(()->h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC,"the friend has taken the wrong way"))
            // Half turned from her: she comes a step at a time.
            .thenExecute(()->{friend[0].setYRot(180+50);friend[0].setXRot(0);p[0]=CameBackTests.back(f,p[0]);p[0].setYRot(90);p[0].setXRot(0);})
            .thenIdle(16).thenExecute(()->{h.assertTrue(road(f).getInt("Mode")==LeftRightGame.SAC&&f.own(friend[0],P).getInt("Lunged205")==0&&f.own(p[0],P).getInt("Lunged205")==0&&rel(f,friend[0]).x>LeftRightRoad.SAC_X0,
                    "she comes on the friend no faster for somebody on the road: mode "+road(f).getInt("Mode")+", lunged at "+f.own(friend[0],P).getInt("Lunged205")+" and "+f.own(p[0],P).getInt("Lunged205")+" times, the friend "+rel(f,friend[0]));
                h.assertTrue(rel(f,p[0]).distanceTo(new Vec3(.5,0,-20.5))<.1,"and they stand on the road: "+rel(f,p[0]));CameBackTests.quits(f,friend[0]);})
            .thenIdle(20).thenExecute(()->h.assertTrue(f.own(p[0],P).getInt("Lunged205")==0&&LiteraryVignettes.inside(p[0],P)&&rel(f,p[0]).distanceTo(new Vec3(.5,0,-20.5))<.1&&road(f).getInt("Mode")==LeftRightGame.ROAD,
                "and with nobody out on the salt anymore it is only the road: mode "+road(f).getInt("Mode")+", "+rel(f,p[0])+", lunged at "+f.own(p[0],P).getInt("Lunged205")+" times"))
            .thenSucceed();
    }
    @AfterBatch(batch="left_right_look0854") public static void lookDone(ServerLevel l){close();}

    /** Every spot of the road, on every night: at its first two forks, of which one goes left and one right, with the road closed, and at its end. Only whoever has come back to a branch they would be taken for having chosen is moved although they could walk. */
    @GameTest(template="empty",batch="left_right_everywhere0854",timeoutTicks=9000)
    public static void whereverSomebodyQuitsOnTheRoadThereIsAWayHomeOnEveryNight(GameTestHelper h){
        var f=fixture(h);var p=f.player("left_right_everywhere",P);var b=f.base(P);var box=OutdoorBounds.within(P,b);var states=new java.util.ArrayList<WhereTheyQuit.State>();var now=new net.minecraft.nbt.CompoundTag[1];
        for(int v=1;v<=4;v++)for(int j:new int[]{1,2,LeftRightGame.JUNCTIONS[v-1]+1}){int visit=v,fork=j,mode=j<=LeftRightGame.JUNCTIONS[v-1]?LeftRightGame.ROAD:v==4?LeftRightGame.END:LeftRightGame.CLOSED;
            states.add(new WhereTheyQuit.State("night "+v+(mode==LeftRightGame.ROAD?" at fork "+j:mode==LeftRightGame.END?" at the road's end":" with the road closed"),()->{
                f.at(p,P,.5,0,-2.5);LeftRightRoad.dress(f.out,b,visit,fork,mode==LeftRightGame.CLOSED?LeftRightRoad.CLOSED:mode==LeftRightGame.END?LeftRightRoad.WAGON_END:LeftRightRoad.JUNCTION);
                var t=new net.minecraft.nbt.CompoundTag();t.putBoolean("Run",true);t.putLong("Base",b.asLong());t.putInt("RunVisit",visit);t.putInt("J",fork);t.putInt("Expect",(LeftRightTexts.firstTurn(visit)+fork-1)%2);t.putInt("Mode",mode);now[0]=t;LiteraryVignettes.shared(f.data(),P,t.copy());},f.chunks::ready));}
        new WhereTheyQuit(h,p,b,1.8).everywhere(h.startSequence().thenExecute(()->hold(f)),states,()->WhereTheyQuit.floors(OnFoot.from(f.out,box,b.offset(0,0,-2))),()->WhereTheyQuit.ways(OnFoot.from(f.out,box,b.offset(0,0,-2))),
            LeftRightRoad.at(b,FORK.x,FORK.y,FORK.z),at->now[0].getInt("Mode")==LeftRightGame.ROAD&&(at.z<=LeftRightRoad.WRAP_Z||at.z<=LeftRightRoad.COMMIT_Z&&(at.x<.5?0:1)!=now[0].getInt("Expect")),
            ()->{LiteraryVignettes.shared(f.data(),P,now[0].copy());LeftRightGame.clearAll();LeftRightGame.tick(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,p.server));}).thenSucceed();
    }
    @AfterBatch(batch="left_right_everywhere0854") public static void everywhereDone(ServerLevel l){close();}
}
