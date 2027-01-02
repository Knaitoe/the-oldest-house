package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.209, the closing hall, played with real readers: dealt only in the dark band, the children at its far end; Daisy's drawing
 * sealing the way in and the walls stepping in, stage by stage; the hall waiting a hand's width off a child and shoving a reader;
 * the children put through the squeeze first and the reader after them, which readies Karen's interview; a reader who goes in
 * first losing the child, both left in the wall, and the handprint waiting in the dark halls; going back for the last child with
 * the hall nearly shut, which shuts it on the reader; and two readers closing it twice as fast.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class ClosingHallTests {
    private ClosingHallTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.CLOSING_HALL;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);ClosingHall.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}ClosingHall.clearAll();}
    private static net.minecraft.nbt.CompoundTag set(LiteraryTests.Fixture f){return ClosingHall.set(f.in.getServer());}
    private static void hold(LiteraryTests.Fixture f){var b=f.base(P);f.chunks.hold(f.in,new AABB(b.getX()-21,b.getY()-3,b.getZ()-50,b.getX()+7,b.getY()+10,b.getZ()+3));}
    private static boolean ash(LiteraryTests.Fixture f,int x,int y,int z){return f.in.getBlockState(f.base(P).offset(x,y,z)).is(DarkHallRegistry.material("ash"));}
    private static boolean air(LiteraryTests.Fixture f,int x,int y,int z){return f.in.getBlockState(f.base(P).offset(x,y,z)).isAir();}
    private static void clickFrom(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel){var at=f.base(P).offset(rel);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.EAST,at,false)));}
    private static LiteraryActor kid(ServerPlayer p,String who){return ClosingHall.child(p,who);}
    /** Reads Daisy's drawing from where she left it, between the two of them. */
    private static void begin(LiteraryTests.Fixture f,ServerPlayer p){f.source(p,P);f.at(p,P,.5,0,-41.5);}

    @GameTest(template="empty",batch="closing_deal",timeoutTicks=2400)
    public static void dealtOnlyInTheDarkBandWithTheChildrenAtTheFarEnd(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_deal",P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{
                h.assertTrue(LiteraryRooms.isLiterary(P)&&!LiteraryRooms.outside(P)&&DarkHalls.horror(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"an interior horror of the dark halls, played in one visit");
                var story=WitnessAccount.Story.of(P.id());h.assertTrue(story!=null&&story.kind.equals("survival")&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"a survival story, and the Witness pool grows by one");
                h.assertTrue(LiteraryRooms.source(P).equals(ClosingHallSite.DRAWING)&&LiteraryRooms.ending(P).equals(ClosingHallSite.TRANSCRIPT_DOOR),"Daisy's drawing is the source and the interview by the way in the account");
                var d=new LabyrinthData();var id=UUID.randomUUID();
                for(int depth=1;depth<=17;depth++){d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(depth,64,0),0F,true));
                    h.assertTrue(LiteraryVignettes.canDeal(d,id,P)==(depth>=DarkHalls.DARK_DEPTH),"dealt only from depth sixteen (depth "+depth+")");}
                var chad=kid(p,"Chad");var daisy=kid(p,"Daisy");
                h.assertTrue(chad!=null&&daisy!=null&&chad.phase()==ClosingHall.CHAD_PHASE&&daisy.phase()==ClosingHall.DAISY_PHASE,"Chad and Daisy are there");
                h.assertTrue(chad.getBbHeight()<1.3F&&daisy.getBbHeight()<1.3F,"at a child's height");
                h.assertTrue(chad.blockPosition().distManhattan(f.base(P).offset(ClosingHallSite.CHAD))<=1&&daisy.blockPosition().distManhattan(f.base(P).offset(ClosingHallSite.DAISY))<=1,"at the far end of the hall");
                h.assertTrue(HorrorBlock.is(f.in.getBlockState(f.base(P).offset(ClosingHallSite.DRAWING)),HorrorBlock.Kind.DRAWING),"her drawing lies between them");
                h.assertTrue(air(f,3,0,-20)&&air(f,0,5,-20)&&air(f,-3,0,-30),"the hall is open, seven wide and six high");
                h.assertTrue(ash(f,ClosingHallSite.TUNNEL_IN,0,ClosingHallSite.SQUEEZE_Z)&&air(f,ClosingHallSite.TUNNEL_IN-1,0,ClosingHallSite.SQUEEZE_Z),"the squeeze is there behind the wall, its mouth shut");
            }).thenSucceed();
    }
    @AfterBatch(batch="closing_deal") public static void dealDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="closing_steps",timeoutTicks=2400)
    public static void theDrawingSealsTheWayInAndTheHallClosesInSteps(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_steps",P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{kid(p,"Chad");kid(p,"Daisy");begin(f,p);h.assertTrue(f.own(p,P).getBoolean("Read_Source"),"the drawing is read");})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"looking up from the drawing starts it"))
            .thenExecute(()->{ClosingHall.TEST_HOLD=true;
                h.assertTrue(ClosingHall.stage(set(f))==1,"the first step is at once");
                h.assertTrue(ash(f,0,0,-1)&&ash(f,0,2,-1)&&ash(f,1,5,-1),"the way in is sealed behind them");
                h.assertTrue(air(f,ClosingHallSite.TUNNEL_IN,0,ClosingHallSite.SQUEEZE_Z),"and low in the west wall near it, the squeeze is open");
                h.assertTrue(ash(f,3,0,-20)&&ash(f,-3,4,-30)&&air(f,2,0,-20)&&air(f,-2,5,-30),"the walls have stepped in a block");
                ClosingHall.stage(p,4);
                h.assertTrue(ash(f,2,0,-20)&&air(f,1,0,-20)&&ash(f,0,4,-20)&&air(f,0,3,-20),"by the fourth step the hall is three wide and four high");
                h.assertTrue(air(f,-2,0,ClosingHallSite.SQUEEZE_Z)&&air(f,-3,0,ClosingHallSite.SQUEEZE_Z),"and the squeeze is longer for it");
                ClosingHall.stage(p,8);
                h.assertTrue(ash(f,1,0,-20)&&air(f,0,0,-20)&&ash(f,0,1,-20),"at the eighth it is a block wide and a block high");
                h.assertTrue(air(f,-1,0,ClosingHallSite.SQUEEZE_Z)&&ash(f,-1,0,ClosingHallSite.SQUEEZE_Z-1),"the squeeze runs on through what was hall");
                h.assertTrue(ClosingHall.crawling(p,f.base(P)),"and the whole hall is a crawl");
                h.assertTrue(LiteraryVignettes.retreatLocked(p),"nobody in it goes back out the way they came");
            }).thenSucceed();
    }
    @AfterBatch(batch="closing_steps") public static void stepsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="closing_wait",timeoutTicks=2400)
    public static void theHallWaitsForAChildAndShovesAReader(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_wait",P);float[] health=new float[1];
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{kid(p,"Chad");kid(p,"Daisy");begin(f,p);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
            .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.stage(p,3);var b=f.base(P);
                kid(p,"Daisy").moveTo(b.getX()+2.5,b.getY(),b.getZ()-19.5);
                f.at(p,P,-1.5,0,-25.5);p.invulnerableTime=0;health[0]=p.getHealth();
                ClosingHall.TEST_HOLD=false;ClosingHall.edit(p.server,t->t.putInt("Next",1));})
            .thenIdle(6)
            .thenExecute(()->{var t=set(f);
                h.assertTrue(ClosingHall.stage(t)==3&&t.getInt("Wait")>0,"a step that would close on her waits: stage "+ClosingHall.stage(t)+", waited "+t.getInt("Wait"));
                h.assertTrue(air(f,2,0,-20)&&air(f,2,0,-24),"a hand's width off her, nothing has closed");
                f.at(p,P,-1.5,0,-25.5);ClosingHall.edit(p.server,s->s.putInt("Wait",ClosingHall.WAIT_MAX));})
            .thenIdle(3)
            .thenExecute(()->{var t=set(f);
                h.assertTrue(ClosingHall.stage(t)>=4,"it waits only so long");
                h.assertTrue(air(f,2,0,-20)&&ash(f,2,0,-24),"and then closes round her, never on her");
                var r=p.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(r.x>=-1&&r.x<2,"a reader in its way is shoved into what is left: x "+r.x);
                h.assertTrue(p.getHealth()<health[0],"and hurt");
            }).thenSucceed();
    }
    @AfterBatch(batch="closing_wait") public static void waitDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="closing_through",timeoutTicks=2400)
    public static void theChildrenGoFirstThroughTheSqueezeAndTheReaderAfterThem(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_through",P);double[] speed=new double[1];
        var seq=h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{kid(p,"Chad");kid(p,"Daisy");speed[0]=p.getAttributeValue(Attributes.MOVEMENT_SPEED);begin(f,p);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
            .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.stage(p,2);f.at(p,P,.5,0,-42.5);
                LiteraryVignettes.talk(p,kid(p,"Chad"));LiteraryVignettes.talk(p,kid(p,"Daisy"));
                var t=set(f);h.assertTrue(t.hasUUID("ChadHand")&&t.hasUUID("DaisyBack"),"Chad by the hand, Daisy on the reader's back");})
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(p.getAttributeValue(Attributes.MOVEMENT_SPEED)<speed[0]*.6,"carrying her slows the reader to a crawl's pace");
                f.at(p,P,-1.5,0,-2.5);})
            .thenIdle(2)
            .thenExecute(()->{var m=ClosingHallSite.mouth(2);clickFrom(f,p,m.above());clickFrom(f,p,m.above());var t=set(f);
                h.assertTrue(t.getInt("DaisyThrough")>0&&t.getInt("ChadThrough")>0,"at the squeeze's mouth they go through, first");})
            .thenIdle(2)
            .thenExecute(()->h.assertTrue(p.getAttributeValue(Attributes.MOVEMENT_SPEED)>=speed[0]*.99,"with her through, the reader is light again"))
            .thenWaitUntil(()->{var t=set(f);h.assertTrue(t.getBoolean("ChadGone")&&t.getBoolean("DaisyGone"),"they crawl through and run off up the passage past it");})
            .thenExecute(()->{f.at(p,P,-1.5,0,-2.5);var b=f.base(P);Afoot.nobodyLiesInTheOpen(h,p,b,P.room().moved(b.getX(),b.getY(),b.getZ()),()->ClosingHall.crawling(p,b));});
        // 0.4.849: on their own hands and knees; until then the case had set them down in the room beyond.
        seq=Afoot.walk(h,seq,"through the squeeze after them",()->new Afoot(p,f.base(P)).to(-12.5,0,-2.5));
        seq.thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready"),"the reader comes through after them, and the interview is ready"))
            .thenExecute(()->{h.assertTrue(f.own(p,P).getString("Outcome").equals("sent_them_through"),"they sent them through first");
                f.read(p,P,ClosingHallSite.TRANSCRIPT);
                h.assertTrue(f.own(p,P).getBoolean("Completed")&&WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.CLOSING_HALL),"reading it in the room past the squeeze resolves the story");
                var text=ClosingHallTexts.accountText(p.getGameProfile().getName(),f.own(p,P));
                h.assertTrue(text.contains(p.getGameProfile().getName())&&text.contains("came out last"),"Karen names the reader, and says who came out last");
                Afoot.told(p);
            }).thenSucceed();
    }
    @AfterBatch(batch="closing_through") public static void throughDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="closing_left",timeoutTicks=2400)
    public static void aReaderWhoGoesFirstLosesTheChildAndBothAreLeftInTheWall(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_left",P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{kid(p,"Chad");kid(p,"Daisy");begin(f,p);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
            .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.stage(p,2);f.at(p,P,.5,0,-42.5);LiteraryVignettes.talk(p,kid(p,"Chad"));
                f.at(p,P,-1.5,0,-2.5);})
            .thenIdle(2)
            .thenExecute(()->f.at(p,P,-3.5,0,-2.5))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(!set(f).hasUUID("ChadHand"),"going into the squeeze ahead of him, the reader loses Chad's hand");
                var b=f.base(P);p.teleportTo(f.in,b.getX()-13.5,b.getY(),b.getZ()-3.5,90,0);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Failed"),"with nobody left in the hall, the children are left in the wall"))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getString("LeftBehind209").equals("Chad and Daisy"),"the account remembers who: "+f.own(p,P).getString("LeftBehind209")))
            .thenExecute(()->{h.assertTrue(!f.own(p,P).getBoolean("Ready"),"the visit fails");
                h.assertTrue(LiteraryVignettes.canDeal(depth(f,p),p.getUUID(),P),"and the hall is dealt again");
                // Somebody's string lies where it is.
                f.in.setBlock(f.base(P),io.github.knaitoe.theoldesthouse.house.HouseBlocks.TRAIL_LINE.get().defaultBlockState(),18);NativeTestPlayers.packets(p);
                ClosingHall.firstDarkDoor(p,f.base(P).offset(0,0,0));h.assertTrue(ClosingHall.printPending(p),"the first door of the next visit to the dark halls has a small handprint on its inside");
            }).thenIdle(25).thenExecute(()->h.assertTrue(NativeTestPlayers.packets(p).stream().anyMatch(q->q instanceof net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket u&&u.getPos().equals(f.base(P))&&HorrorBlock.is(u.getBlockState(),HorrorBlock.Kind.HANDPRINT)),"and is shown to them, over a string too")).thenSucceed();
    }
    private static LabyrinthData depth(LiteraryTests.Fixture f,ServerPlayer p){var d=f.data();while(d.returnDepth(p.getUUID())<DarkHalls.DARK_DEPTH)d.pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(d.returnDepth(p.getUUID()),64,0),0F,true));return d;}
    @AfterBatch(batch="closing_left") public static void leftDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="closing_back",timeoutTicks=2400)
    public static void goingBackForTheLastChildShutsTheHallOnTheReader(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_back",P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{kid(p,"Chad");kid(p,"Daisy");begin(f,p);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
            .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.stage(p,2);f.at(p,P,.5,0,-42.5);LiteraryVignettes.talk(p,kid(p,"Daisy"));f.at(p,P,-1.5,0,-2.5);})
            .thenIdle(2)
            .thenExecute(()->{clickFrom(f,p,ClosingHallSite.mouth(2).above());h.assertTrue(set(f).getInt("DaisyThrough")>0,"Daisy goes through");
                ClosingHall.stage(p,8);f.at(p,P,.5,0,-43.5);})
            .thenIdle(1)
            .thenExecute(()->{h.assertTrue(set(f).getInt("ChadThrough")==0&&!set(f).getBoolean("ChadLeft"),"Chad is still in the hall, in a pocket it left round him");
                p.invulnerableTime=0;LiteraryVignettes.talk(p,kid(p,"Chad"));
                h.assertTrue(set(f).getInt("ChadThrough")>0,"going back for him pushes him through ahead");
                h.assertTrue(ClosingHall.stage(set(f))==9,"and the hall shuts");
                h.assertTrue(p.isDeadOrDying(),"on the reader: a real death");
                var own=f.own(p,P);h.assertTrue(own.getString("WentBack209").equals("Chad")&&own.getBoolean("Ready")&&own.getString("Outcome").equals("went_back"),"the interview is ready, for whenever they come back to read it");
                var text=ClosingHallTexts.accountText("Reader",own);h.assertTrue(text.contains("who came out last. Nobody did.")&&text.contains("gone back for Chad")&&text.contains("Daisy was through"),"Karen says nobody came out last, and who went back for whom");
            }).thenSucceed();
    }
    @AfterBatch(batch="closing_back") public static void backDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="closing_pair",timeoutTicks=2400)
    public static void twoReadersCloseItTwiceAsFast(GameTestHelper h){
        var f=fixture(h);var a=f.player("closing_pair_a",P);var b=f.player("closing_pair_b",P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{kid(a,"Chad");kid(a,"Daisy");f.at(b,P,-.5,0,-40.5);begin(f,a);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
            .thenExecute(()->{var t=set(f);
                h.assertTrue(t.getBoolean("Coop")&&t.getInt("Next")<=ClosingHall.INTERVAL/2&&t.getInt("Next")>=ClosingHall.INTERVAL/2-3,"with two in the hall it closes twice as fast: next step in "+t.getInt("Next"));
                LiteraryVignettes.talk(a,kid(a,"Chad"));LiteraryVignettes.talk(b,kid(b,"Daisy"));t=set(f);
                h.assertTrue(t.hasUUID("ChadHand")&&t.hasUUID("DaisyHand")&&!t.hasUUID("ChadBack")&&!t.hasUUID("DaisyBack"),"a hand each, and nobody carries");
            }).thenSucceed();
    }
    @AfterBatch(batch="closing_pair") public static void pairDone(ServerLevel l){close();}
    /** 0.4.852: two quit in the hall, and it closes behind their friend: the one back before the squeeze has filled and the one back after it stand on the step inside the way in. */
    @GameTest(template="empty",batch="closing_came_back",timeoutTicks=4000)
    public static void nobodyComesBackIntoTheClosedHall(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={f.player("closing_gone_a",P),f.player("closing_gone_b",P)};var friend=f.player("closing_friend",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
        .thenExecute(()->{kid(friend,"Chad");kid(friend,"Daisy");f.at(p[0],P,.5,0,-30.5);f.at(p[1],P,.5,0,-30.5);begin(f,friend);})
        .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
        .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.stage(friend,1);f.at(p[0],P,.5,0,-20.5);f.at(p[1],P,-6.5,0,-2.5);}).thenIdle(2)
        .thenExecute(()->{for(var one:p)CameBackTests.quits(f,one);f.at(friend,P,-12.5,0,-3.5);}).thenIdle(2).thenExecute(()->{ClosingHall.stage(friend,9);h.assertTrue(!set(f).getBoolean("Over"),"shut, and the squeeze is not");p[0]=CameBackTests.back(f,p[0]);})
        .thenIdle(80).thenExecute(()->h.assertTrue(p[0].isAlive()&&!p[0].isInWall()&&p[0].getHealth()==p[0].getMaxHealth(),"the one back before it is over: "+CameBackTests.where(p[0],b)))
        .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Over"),"the squeeze is filled")).thenExecute(()->p[1]=CameBackTests.back(f,p[1])).thenIdle(100)
        .thenExecute(()->h.assertTrue(p[1].isAlive()&&!p[1].isInWall()&&p[1].getHealth()==p[1].getMaxHealth()&&friend.isAlive(),"the one back after it: "+CameBackTests.where(p[1],b))).thenSucceed();
    }
    @AfterBatch(batch="closing_came_back") public static void nobodyComesBackIntoTheClosedHallDone(ServerLevel l){close();}
    private static Vec3 spot(LiteraryTests.Fixture f,ServerPlayer p){return p.position().subtract(Vec3.atLowerCornerOf(f.base(P)));}
    /** 0.4.854: three are back in the hall's last seconds. Whoever cannot crawl out of it anymore is on the step inside the way in; whoever can does; and whoever was in the squeeze when it shut goes on along it. On a friend who was in there all along it shuts. */
    @GameTest(template="empty",batch="closing_last_seconds",timeoutTicks=4000)
    public static void nobodyComesBackToBeCrushed(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={f.player("closing_far",P),f.player("closing_near",P),f.player("closing_crawls",P)};var friend=f.player("closing_ahead",P);var stays=f.player("closing_all_along",P);var b=f.base(P);var way=new Afoot[2];
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
        .thenExecute(()->{kid(friend,"Chad");kid(friend,"Daisy");for(var q:p)f.at(q,P,-12.5,0,-4.5);f.at(stays,P,-12.5,0,-4.5);begin(f,friend);})
        .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
        .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.edit(friend.server,t->{for(var who:ClosingHall.CHILDREN)t.putBoolean(who+"Gone",true);});
            f.at(p[0],P,.5,0,-20.5);f.at(p[1],P,.5,0,-4.5);f.at(p[2],P,.5,0,-3.5);f.at(stays,P,.5,0,-12.5);}).thenIdle(300)
        .thenExecute(()->{for(var q:p)CameBackTests.quits(f,q);f.at(friend,P,-12.5,0,-3.5);}).thenIdle(20)
        .thenExecute(()->{ClosingHall.stage(friend,7);p[2]=CameBackTests.back(f,p[2]);}).thenIdle(10).thenExecute(()->f.at(p[2],P,-6.5,0,-2.5)).thenIdle(10)
        .thenExecute(()->{ClosingHall.stage(friend,8);for(int i=0;i<2;i++)p[i]=CameBackTests.back(f,p[i]);ClosingHall.TEST_HOLD=false;}).thenIdle(10)
        .thenExecute(()->{h.assertTrue(spot(f,p[1]).distanceToSqr(.5,0,-4.5)<.3,"whoever can still crawl out is where they were: "+CameBackTests.where(p[1],b));
            way[0]=new Afoot(p[1],b).atAPlayersPace().to(.5,0,-2.5).to(-12.5,0,-2.5);way[1]=new Afoot(p[2],b).atAPlayersPace().to(-12.5,0,-2.5);})
        .thenWaitUntil(()->{way[0].go();h.assertTrue(ClosingHall.stage(set(f))==9,"it has shut");}).thenExecuteFor(12,()->way[0].go())
        .thenExecute(()->{var far=spot(f,p[0]);
            h.assertTrue(p[0].isAlive()&&p[0].getHealth()==p[0].getMaxHealth()&&!p[0].isInWall()&&far.z>=0&&far.z<1,"whoever could not stands on the step inside the way in: "+CameBackTests.where(p[0],b));
            h.assertTrue(stays.isDeadOrDying(),"on whoever was in there all along it shuts: "+CameBackTests.where(stays,b));
            h.assertTrue(spot(f,p[2]).distanceToSqr(-6.5,0,-2.5)<.3,"and whoever was in the squeeze is in it still: "+CameBackTests.where(p[2],b));})
        .thenWaitUntil(()->{boolean one=way[0].go(),two=way[1].go();h.assertTrue(one&&two,"still on their way");})
        .thenExecute(()->{for(int i=1;i<3;i++)h.assertTrue(p[i].isAlive()&&ClosingHallSite.past(spot(f,p[i])),"out at its other end, number "+i+": "+CameBackTests.where(p[i],b));}).thenSucceed();
    }
    @AfterBatch(batch="closing_last_seconds") public static void lastSecondsDone(ServerLevel l){close();}
    /** 0.4.854: the walls have stepped in over the spot where they had stood, and there is time enough. They are beside the wall, and it has not hurt them. */
    @GameTest(template="empty",batch="closing_stepped_in",timeoutTicks=4000)
    public static void aWallThatSteppedInMeanwhileDoesNotHurtThem(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={f.player("closing_beside",P)};var friend=f.player("closing_stays",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
        .thenExecute(()->{kid(friend,"Chad");kid(friend,"Daisy");f.at(p[0],P,-12.5,0,-4.5);begin(f,friend);})
        .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
        .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.stage(friend,2);f.at(p[0],P,2.5,0,-30.5);}).thenIdle(2)
        .thenExecute(()->{h.assertTrue(p[0].getHealth()==p[0].getMaxHealth(),"there was room there");CameBackTests.quits(f,p[0]);}).thenIdle(20)
        .thenExecute(()->{ClosingHall.stage(friend,5);h.assertTrue(ash(f,2,0,-31),"and there is not anymore");p[0]=CameBackTests.back(f,p[0]);}).thenIdle(40)
        .thenExecute(()->{var at=spot(f,p[0]);h.assertTrue(p[0].getHealth()==p[0].getMaxHealth()&&!p[0].isInWall()&&at.x<2&&Math.abs(at.z+30.5)<2.5,"beside the wall, and unhurt: "+CameBackTests.where(p[0],b));
            f.at(friend,P,1.5,0,-26.5);ClosingHall.stage(friend,7);
            for(var q:java.util.List.of(p[0],friend))h.assertTrue(q.getHealth()<q.getMaxHealth()&&spot(f,q).x<1,"at its next step it shoves them as it does anybody: "+CameBackTests.where(q,b));}).thenSucceed();
    }
    @AfterBatch(batch="closing_stepped_in") public static void steppedInDone(ServerLevel l){close();}
    /** 0.4.854: along the squeeze at a reader's own pace while the walls still step in. Nothing shoves them out of it, though there is ash right over them. */
    @GameTest(template="empty",batch="closing_squeeze",timeoutTicks=4000)
    public static void theSqueezeIsOpenUntilTheHallIsShut(GameTestHelper h){
        var f=fixture(h);var p=f.player("closing_squeeze",P);
        var seq=h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
        .thenExecute(()->{kid(p,"Chad");kid(p,"Daisy");begin(f,p);}).thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
        .thenExecute(()->{ClosingHall.TEST_HOLD=true;ClosingHall.edit(p.server,t->{for(var who:ClosingHall.CHILDREN)t.putBoolean(who+"Gone",true);});});
        for(int st:new int[]{2,5,7}){
            seq=seq.thenExecute(()->{ClosingHall.stage(p,st);f.at(p,P,.5-ClosingHallSite.halfWidth(st),0,-2.5);});
            seq=Afoot.walk(h,seq,"along the squeeze at stage "+st,()->new Afoot(p,f.base(P)).atAPlayersPace().to(-12.5,0,-2.5));
            seq=seq.thenExecute(()->h.assertTrue(p.getHealth()==p.getMaxHealth(),"and unhurt, at stage "+st+": "+CameBackTests.where(p,f.base(P))));
        }
        seq.thenSucceed();
    }
    @AfterBatch(batch="closing_squeeze") public static void squeezeDone(ServerLevel l){close();}
    /** 0.4.854: whoever quits with a child on their back leaves the child behind, and it stands in the hall. It had hung in the air where their back had been. */
    @GameTest(template="empty",batch="closing_set_down",timeoutTicks=4000)
    public static void aChildOnTheirBackStandsInTheHallWhenTheyQuit(GameTestHelper h){
        var f=fixture(h);var gone=f.player("closing_carries",P);var friend=f.player("closing_takes",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
        .thenExecute(()->{kid(friend,"Chad");kid(friend,"Daisy");begin(f,friend);}).thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Run"),"it has started"))
        .thenExecute(()->{ClosingHall.TEST_HOLD=true;f.at(gone,P,.5,0,-42.5);f.at(friend,P,-.5,0,-38.5);LiteraryVignettes.talk(gone,kid(gone,"Chad"));LiteraryVignettes.talk(gone,kid(gone,"Daisy"));}).thenIdle(10)
        .thenExecute(()->{h.assertTrue(set(f).hasUUID("DaisyBack")&&kid(friend,"Daisy").getY()>b.getY()+.5,"Daisy is on their back: "+(kid(friend,"Daisy").getY()-b.getY()));CameBackTests.quits(f,gone);}).thenIdle(5)
        .thenExecute(()->{for(var who:ClosingHall.CHILDREN)h.assertTrue(Math.abs(kid(friend,who).getY()-b.getY())<.01,who+" stands on the floor: "+(kid(friend,who).getY()-b.getY()));
            LiteraryVignettes.talk(friend,kid(friend,"Daisy"));h.assertTrue(set(f).hasUUID("DaisyHand")&&set(f).getUUID("DaisyHand").equals(friend.getUUID()),"and a friend can take her by the hand");}).thenSucceed();
    }
    @AfterBatch(batch="closing_set_down") public static void setDownDone(ServerLevel l){close();}
}
