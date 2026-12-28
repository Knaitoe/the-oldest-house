package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.217, Polybius, played with real readers: the arcade, its three working cabinets and the black one; scores that go on the
 * whole server's tables only when the server believes them, one place each, best kept; three plays of the black cabinet and a walk to
 * the front, which leaves the men's clipboard; and a fourth play, which takes the evening and every place the reader held.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class PolybiusTests {
    private PolybiusTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.POLYBIUS;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);Polybius.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}Polybius.clearAll();}
    private static void hold(LiteraryTests.Fixture f){var b=f.base(P);f.chunks.hold(f.in,new AABB(b.getX()-10,b.getY()-2,b.getZ()-25,b.getX()+11,b.getY()+7,b.getZ()+3));}
    private static void at(LiteraryTests.Fixture f,ServerPlayer p,double x,double z){var b=f.base(P);p.teleportTo(f.in,b.getX()+x,b.getY(),b.getZ()+z,180,0);}
    private static void cabinet(LiteraryTests.Fixture f,ServerPlayer p,int game){f.click(p,P,PolybiusSite.CABINETS.get(game));}
    /** How many high-score tables hang over a cabinet. */
    private static int boards(LiteraryTests.Fixture f,int g){var at=Vec3.atBottomCenterOf(f.base(P).offset(PolybiusSite.CABINETS.get(g))).add(0,2.15,0);return f.in.getEntitiesOfClass(Display.TextDisplay.class,new AABB(at,at).inflate(1),e->e.getTags().contains("polybius_board_"+g)).size();}
    private static long token(ServerPlayer p){var s=Polybius.session(p.getUUID());return s==null?0:s.token();}
    private static int men(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(P);return f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(b).inflate(30),a->a.owner().isPresent()&&a.owner().get().equals(p.getUUID())&&(a.phase()==Polybius.MAN_A_PHASE||a.phase()==Polybius.MAN_B_PHASE)).size();}

    /** A key log, as the screen sends it: pairs of how many ticks and which keys. */
    private static java.util.List<Integer> keys(int... pairs){var out=new java.util.ArrayList<Integer>();for(int i=0;i+1<pairs.length;i+=2)out.add(pairs[i]<<5|pairs[i+1]);return out;}
    /** Idle for so many ticks: a play of the black cabinet, as far as the server is concerned. */
    private static java.util.List<Integer> idle(int ticks){return keys(ticks,0);}
    /** What the server will make of a log for a reader's open session. */
    private static int replayed(ServerPlayer p,java.util.List<Integer> log){var ses=Polybius.session(p.getUUID());var r=PolybiusGames.replay(ses.game(),ses.token(),log,Polybius.LONGEST[ses.game()]);return r==null?-1:r.score();}
    private static int count(ServerPlayer p,net.minecraft.world.item.Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}

    @GameTest(template="empty",batch="poly_party",timeoutTicks=2400)
    public static void blockPartySeatsFourPlaysOnTheServerAndPaysInTickets(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);ServerPlayer[] r=new ServerPlayer[5];for(int i=0;i<5;i++)r[i]=f.player("poly_party"+i,P);
        double[] x0={0};
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{
                h.assertTrue(PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.BRAWL)),PolybiusBlock.Kind.BRAWL)&&PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.BRAWL_RIGHT).above()),PolybiusBlock.Kind.BRAWL_SCREEN),"Block Party stands two blocks wide on the west wall");
                for(var p:r)f.click(p,P,PolybiusSite.BRAWL);
                var seats=new java.util.HashSet<Integer>();for(int i=0;i<4;i++)seats.add(PolybiusBrawl.seat(r[i].getUUID()));
                h.assertTrue(seats.equals(java.util.Set.of(0,1,2,3))&&PolybiusBrawl.seat(r[4].getUUID())<0,"four readers take the four sticks and a fifth is turned away: "+seats);
                f.click(r[0],P,PolybiusSite.CABINETS.get(PolybiusSite.MOTHLIGHT));h.assertTrue(Polybius.session(r[0].getUUID())==null,"a reader at Block Party cannot play another cabinet at once");at(f,r[0],-6.5,-15.5);
                PolybiusBrawl.start(r[0].getUUID());x0[0]=PolybiusBrawl.fighterX(r[0].getUUID());PolybiusBrawl.keys(r[0],PolybiusBrawl.RIGHT);})
            .thenIdle(10)
            .thenExecute(()->{h.assertTrue(PolybiusBrawl.fighterX(r[0].getUUID())>x0[0]+8,"the keys a reader holds move their fighter, on the server: "+x0[0]+" to "+PolybiusBrawl.fighterX(r[0].getUUID()));
                PolybiusBrawl.keys(r[0],0);PolybiusBrawl.foe(r[0].getUUID(),PolybiusBrawl.ZOMBIE,12);PolybiusBrawl.keys(r[0],PolybiusBrawl.PUNCH);})
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(r[0],0)).thenIdle(12).thenExecute(()->PolybiusBrawl.keys(r[0],PolybiusBrawl.PUNCH))
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(r[0],0)).thenIdle(6)
            .thenExecute(()->{h.assertTrue(PolybiusBrawl.score(r[0].getUUID())>=100,"two punches knock a zombie down and it is scored: "+PolybiusBrawl.score(r[0].getUUID()));
                PolybiusBrawl.keys(r[3],PolybiusBrawl.LEAVE);h.assertTrue(PolybiusBrawl.seat(r[3].getUUID())<0,"closing the screen gives the seat up");
                f.click(r[4],P,PolybiusSite.BRAWL);h.assertTrue(PolybiusBrawl.seat(r[4].getUUID())==3,"and the fifth reader drops into it");
                PolybiusBrawl.end(r[0].getUUID());})
            .thenWaitUntil(()->h.assertTrue(PolybiusBrawl.seat(r[0].getUUID())<0,"when every fighter is out of lives the game ends and the seats empty"))
            .thenExecute(()->{h.assertTrue(count(r[0],PolybiusRegistry.TICKETS.get())>=1&&count(r[1],PolybiusRegistry.TICKETS.get())==0,"the one who knocked something down is paid in tickets, and nobody is paid for nothing");})
            .thenSucceed();
    }
    @AfterBatch(batch="poly_party") public static void partyDone(ServerLevel l){close();}

    /**
     * 0.4.555: four readers in the arcade, one to each of Block Party's seats, are full to a fifth. The fifth's door waits while a second
     * arcade is made ready, a million blocks west; there they play their own Mothlight while somebody plays the first arcade's, which
     * nobody else in the first may do at once. Each arcade has its own three regulars, and the fifth's two men stand in theirs.
     */
    @GameTest(template="empty",batch="poly_copy",timeoutTicks=24000)
    public static void aFifthPlayerIsGivenAnArcadeOfTheirOwn(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var server=f.in.getServer();f.build(P);
        var four=new ServerPlayer[Polybius.PLACES];final ServerPlayer[] fifth={null};final net.minecraft.core.BlockPos[] theirs={null};
        SceneInstances.fixtureCap(1);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{
                h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==Polybius.PLACES&&Polybius.PLACES==PolybiusBrawl.SEATS,"an arcade has copies, four places to an arcade: Block Party's four seats");
                for(int i=0;i<four.length;i++)four[i]=f.player("poly_copy"+i,P);
                fifth[0]=NativeTestPlayers.survival(h,"poly_copy_fifth");f.players.add(fifth[0]);
                fifth[0].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);fifth[0].setNoGravity(true);fifth[0].setDeltaMovement(Vec3.ZERO);
                h.assertTrue(SceneInstances.held(server,P,0,fifth[0].getUUID())==4&&SceneInstances.held(server,P,0,four[0].getUUID())==3,"the arcade is full to a fifth, never to one of the four");
                var e=SceneInstances.enter(fifth[0],P);
                h.assertTrue(e.door()==null&&e.waiting()&&SceneInstances.copies(f.data(),P)==1,"the fifth's door waits while an arcade of their own is made ready: "+e);
            })
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),P,1)&&!SceneInstances.building(),"waiting for the second arcade to stand"))
            .thenExecute(()->{
                theirs[0]=SceneInstances.base(server,P,1);
                h.assertTrue(theirs[0].getX()<=b.getX()-SceneInstances.WEST&&theirs[0].getY()==b.getY()&&theirs[0].getZ()==b.getZ(),"it stands a million blocks west of the first: "+theirs[0]);
                var e=SceneInstances.enter(fifth[0],P);
                h.assertTrue(e.door()!=null&&e.copy()==1&&e.door().id.equals(SceneInstances.doorId(P,1,"entry")),"the fifth goes in by its own door: "+e);
                f.chunks.hold(f.in,new AABB(theirs[0].getX()-10,theirs[0].getY()-2,theirs[0].getZ()-25,theirs[0].getX()+11,theirs[0].getY()+7,theirs[0].getZ()+3));
            })
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the second arcade is resident"))
            .thenExecute(()->{
                var p=fifth[0];p.teleportTo(f.in,theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-3,180,0);p.setDeltaMovement(Vec3.ZERO);LiteraryVignettes.onArrive(p,P);
                h.assertTrue(LiteraryVignettes.current(p)==P&&theirs[0].equals(LiteraryVignettes.base(p,P)),"the fifth is in the second arcade");
                cabinet(f,four[0],PolybiusSite.MOTHLIGHT);
                h.assertTrue(Polybius.playing(four[0].getUUID()),"Mothlight opens for one of the four in the first arcade");
                cabinet(f,four[1],PolybiusSite.MOTHLIGHT);
                h.assertTrue(!Polybius.playing(four[1].getUUID()),"and nobody else in the first arcade can play it at once");
                cabinet(f,p,PolybiusSite.MOTHLIGHT);
                h.assertTrue(Polybius.playing(p.getUUID()),"but the fifth plays the second arcade's own Mothlight");
            })
            .thenWaitUntil(()->{
                var mine=f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(theirs[0]).inflate(30),a->a.role()==LiteraryActor.STRANGER&&Polybius.regular(a.phase()));
                var first=f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(b).inflate(30),a->a.role()==LiteraryActor.STRANGER&&Polybius.regular(a.phase()));
                h.assertTrue(mine.size()==3&&first.size()==3,"each arcade has its own three regulars: "+mine.size()+" / "+first.size());
                var men=f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(theirs[0]).inflate(30),a->a.owner().isPresent()&&a.owner().get().equals(fifth[0].getUUID())&&(a.phase()==Polybius.MAN_A_PHASE||a.phase()==Polybius.MAN_B_PHASE));
                h.assertTrue(men.size()==2,"and the fifth's two men stand by the black cabinet in theirs: "+men.size());
            })
            .thenExecute(()->{for(var a:f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(theirs[0]).inflate(30)))a.discard();})
            .thenSucceed();
    }
    @AfterBatch(batch="poly_copy") public static void copyDone(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();close();}

    /** 0.4.224: classes picked before the start, a chain whose third hit is the finisher, a special, and items walked over. */
    @GameTest(template="empty",batch="poly_classes",timeoutTicks=2400)
    public static void blockPartyHasClassesChainsSpecialsAndItems(GameTestHelper h){
        var f=fixture(h);ServerPlayer a=f.player("poly_class0",P),k=f.player("poly_class1",P);var A=a.getUUID();var K=k.getUUID();double[] x0={0};
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{f.click(a,P,PolybiusSite.BRAWL);f.click(k,P,PolybiusSite.BRAWL);at(f,a,-6.5,-15.5);at(f,k,-6.5,-15.5);
                h.assertTrue(PolybiusBrawl.fighterClass(A)==PolybiusBrawl.BRAWLER&&PolybiusBrawl.fighterClass(K)==PolybiusBrawl.KNIGHT,"each stick starts on a class of its own");
                PolybiusBrawl.keys(a,PolybiusBrawl.RIGHT);PolybiusBrawl.keys(k,PolybiusBrawl.LEFT);})
            .thenIdle(1).thenExecute(()->{PolybiusBrawl.keys(a,0);PolybiusBrawl.keys(k,0);})
            .thenIdle(1).thenExecute(()->PolybiusBrawl.keys(a,PolybiusBrawl.RIGHT))
            .thenIdle(1).thenExecute(()->{PolybiusBrawl.keys(a,0);
                h.assertTrue(PolybiusBrawl.fighterClass(A)==PolybiusBrawl.ARCHER&&PolybiusBrawl.fighterClass(K)==PolybiusBrawl.BRAWLER,"left and right, while the game waits, pick who you are: "+PolybiusBrawl.fighterClass(A)+", "+PolybiusBrawl.fighterClass(K));
                h.assertTrue(PolybiusBrawl.fighterHp(A)==16&&PolybiusBrawl.fighterHp(K)==20,"and each class has its own health");
                PolybiusBrawl.start(A);PolybiusBrawl.calm(A);PolybiusBrawl.foe(K,PolybiusBrawl.ZOMBIE,12,40);PolybiusBrawl.keys(k,PolybiusBrawl.PUNCH);})
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(k,0)).thenIdle(11).thenExecute(()->PolybiusBrawl.keys(k,PolybiusBrawl.PUNCH))
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(k,0)).thenIdle(11).thenExecute(()->PolybiusBrawl.keys(k,PolybiusBrawl.PUNCH))
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(k,0)).thenIdle(4)
            .thenExecute(()->{h.assertTrue(PolybiusBrawl.combo(K)==3&&PolybiusBrawl.foeHp(K)==40-5-5-9,"three punches in a row are a chain, and the third is the uppercut: chain "+PolybiusBrawl.combo(K)+", zombie at "+PolybiusBrawl.foeHp(K));
                x0[0]=PolybiusBrawl.fighterX(K);PolybiusBrawl.keys(k,PolybiusBrawl.SPECIAL);})
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(k,0)).thenIdle(8)
            .thenExecute(()->{h.assertTrue(PolybiusBrawl.fighterX(K)>x0[0]+20,"the brawler's special is a dash: "+x0[0]+" to "+PolybiusBrawl.fighterX(K));
                PolybiusBrawl.calm(A);PolybiusBrawl.wound(A,10);PolybiusBrawl.drop(A,PolybiusBrawl.STEAK,0);})
            .thenIdle(2).thenExecute(()->{h.assertTrue(PolybiusBrawl.fighterHp(A)==12&&PolybiusBrawl.drops(A)==0,"a steak, walked over, heals: "+PolybiusBrawl.fighterHp(A));
                PolybiusBrawl.drop(A,PolybiusBrawl.TOTEM,0);})
            .thenIdle(2).thenExecute(()->{h.assertTrue(PolybiusBrawl.lives(A)==4,"a totem is a life: "+PolybiusBrawl.lives(A));
                PolybiusBrawl.drop(A,PolybiusBrawl.TNT,0);})
            .thenIdle(2).thenExecute(()->{PolybiusBrawl.foe(A,PolybiusBrawl.ZOMBIE,30,40);PolybiusBrawl.keys(a,PolybiusBrawl.PUNCH);})
            .thenIdle(2).thenExecute(()->PolybiusBrawl.keys(a,0)).thenIdle(26)
            .thenExecute(()->h.assertTrue(PolybiusBrawl.foeHp(A)==28,"carried TNT goes with the next attack, in place of an arrow, and goes up where it lands: zombie at "+PolybiusBrawl.foeHp(A)))
            .thenSucceed();
    }
    @AfterBatch(batch="poly_classes") public static void classesDone(ServerLevel l){close();}

    /** 0.4.224: the pizza counter, its sullen teenager, and what a slice and a soda cost. */
    @GameTest(template="empty",batch="poly_pizza",timeoutTicks=2400)
    public static void thePizzaCounterSellsGreasySlicesForTickets(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_pizza",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenWaitUntil(()->h.assertTrue(f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(b).inflate(30),a->a.phase()==Polybius.TEEN_PHASE&&a.owner().isEmpty()).size()==1,"one teenager behind the pizza counter, the same for everyone"))
            .thenExecute(()->{
                h.assertTrue(PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.WARMER)),PolybiusBlock.Kind.PIZZA_WARMER)&&PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.SODA)),PolybiusBlock.Kind.SODA),"a warmer of slices and a soda fountain on the counter");
                f.click(p,P,PolybiusSite.WARMER);
                h.assertTrue(count(p,PolybiusRegistry.PIZZA.get())==0,"no tickets, no slice");
                p.getInventory().add(new net.minecraft.world.item.ItemStack(PolybiusRegistry.TICKETS.get(),8));
                f.click(p,P,PolybiusSite.WARMER);
                h.assertTrue(count(p,PolybiusRegistry.PIZZA.get())==1&&count(p,PolybiusRegistry.TICKETS.get())==8-PolybiusRegistry.PIZZA_COST,"a slice for "+PolybiusRegistry.PIZZA_COST+" tickets");
                f.click(p,P,PolybiusSite.SODA);
                h.assertTrue(count(p,PolybiusRegistry.SODA.get())==1&&count(p,PolybiusRegistry.TICKETS.get())==8-PolybiusRegistry.PIZZA_COST-PolybiusRegistry.SODA_COST,"and a soda for "+PolybiusRegistry.SODA_COST);
                var slice=new net.minecraft.world.item.ItemStack(PolybiusRegistry.PIZZA.get());
                h.assertTrue(slice.getFoodProperties(p)!=null&&slice.getFoodProperties(p).nutrition()>=6,"the slice is a meal");
            }).thenSucceed();
    }
    @AfterBatch(batch="poly_pizza") public static void pizzaDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="poly_prizes",timeoutTicks=2400)
    public static void ticketsBuyWhatIsOnTheShelfAndTheRegularsKeepToTheirCabinets(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_prizes",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenWaitUntil(()->h.assertTrue(f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(b).inflate(30),a->Polybius.regular(a.phase())&&a.owner().isEmpty()).size()==3,"three regulars, the same for everyone, at their own cabinets"))
            .thenExecute(()->{
                for(int i=0;i<PolybiusSite.REGULARS.size();i++){int phase=Polybius.REGULAR_PHASE+i;var at=Vec3.atBottomCenterOf(b.offset(PolybiusSite.REGULARS.get(i)));
                    h.assertTrue(!f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(at,at).inflate(.6),a->a.phase()==phase).isEmpty(),"regular "+i+" stands at their cabinet");
                    h.assertTrue(PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.OTHERS.get(i))),PolybiusBlock.Kind.OTHER),"and the cabinet is one they are playing");}
                for(int k=0;k<8;k++){var cell=new net.minecraft.core.BlockPos(5+k%4,k/4,PolybiusSite.FAR);var st=f.in.getBlockState(b.offset(cell));
                    h.assertTrue(PolybiusBlock.is(st,PolybiusBlock.Kind.PRIZES)&&st.getValue(PolybiusBlock.STAGE)==k&&PolybiusSite.prize(cell)==k,"shelf cell "+k+" holds its own prize");}
                h.assertTrue(Polybius.tickets(0)==0&&Polybius.tickets(50)==1&&Polybius.tickets(450)==5&&Polybius.tickets(100000)==30,"a game pays a ticket and one more a hundred points, up to thirty");
                p.getInventory().add(new net.minecraft.world.item.ItemStack(PolybiusRegistry.TICKETS.get(),12));
                var plush=new net.minecraft.core.BlockPos(8,1,PolybiusSite.FAR);f.click(p,P,plush);
                h.assertTrue(count(p,PolybiusRegistry.TICKETS.get())==12&&count(p,PolybiusRegistry.PRIZES.get(7).get())==0,"twelve tickets don't buy the plush dog");
                var ball=new net.minecraft.core.BlockPos(7,0,PolybiusSite.FAR);f.click(p,P,ball);
                h.assertTrue(count(p,PolybiusRegistry.TICKETS.get())==2&&count(p,PolybiusRegistry.PRIZES.get(2).get())==1,"ten of them buy the bouncy ball off its cell");
            }).thenSucceed();
    }
    @AfterBatch(batch="poly_prizes") public static void prizesDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="poly_build",timeoutTicks=2400)
    public static void theArcadeHasThreeWorkingCabinetsTheirTablesAndABlackOne(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_build",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            // The tables are put up by the story's own tick, once what is saved with the arcade is in (0.4.826).
            .thenWaitUntil(()->{for(int g=0;g<PolybiusSite.GAMES;g++)h.assertTrue(boards(f,g)==1,"a high-score table over cabinet "+g+", and one only: "+boards(f,g));})
            .thenExecute(()->{
                h.assertTrue(LiteraryRooms.isLiterary(P)&&!LiteraryRooms.outside(P)&&!DarkHalls.horror(P)&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT,"an ordinary literary room, over as many visits as it takes");
                var story=WitnessAccount.Story.of(P.id());h.assertTrue(story!=null&&story.kind.equals("survival")&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"a survival story, and the Witness pool grows by one");
                h.assertTrue(LiteraryRooms.source(P).equals(PolybiusSite.NOTICE)&&LiteraryRooms.ending(P).equals(PolybiusSite.CLIPBOARD),"the notice board is the source and the clipboard the account");
                for(int g=0;g<PolybiusSite.GAMES;g++){var c=PolybiusSite.CABINETS.get(g);var low=f.in.getBlockState(b.offset(c));var high=f.in.getBlockState(b.offset(c).above());
                    h.assertTrue(PolybiusBlock.is(low,PolybiusBlock.Kind.CABINET)&&PolybiusBlock.is(high,PolybiusBlock.Kind.SCREEN)&&low.getValue(PolybiusBlock.STAGE)==g&&high.getValue(PolybiusBlock.STAGE)==g,"cabinet "+g+", body and screen");}
                h.assertTrue(PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.NOTICE)),PolybiusBlock.Kind.NOTICE)&&PolybiusBlock.is(f.in.getBlockState(b.offset(PolybiusSite.CLIPBOARD)),PolybiusBlock.Kind.CLIPBOARD),"the notice board, and the clipboard's place on the change machine");
                h.assertTrue(f.in.getBlockState(b.offset(0,0,-3)).isAir()&&f.in.getBlockState(b.offset(0,1,-3)).isAir()&&f.in.getBlockState(b.offset(0,1,-17)).isAir(),"the way in and the way down the middle to the black cabinet are clear");
                var text=PolybiusTexts.source().get(DataComponents.WRITTEN_BOOK_CONTENT);var all=text==null?"":String.join(" ",text.pages().stream().map(page->page.raw().getString()).toList());
                h.assertTrue(all.contains("GAME TAKEN OUT OF MALL ARCADE")&&all.contains("two men in suits")&&all.contains("DON'T"),"the clipping and the card: "+all);
            }).thenSucceed();
    }
    @AfterBatch(batch="poly_build") public static void buildDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="poly_scores",timeoutTicks=2400)
    public static void aScoreGoesOnTheServersTableOnlyWhenTheServerBelievesIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_alice",P);var q=f.player("poly_bram",P);var s=h.getLevel().getServer();
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{
                cabinet(f,p,PolybiusSite.MOTHLIGHT);var ses=Polybius.session(p.getUUID());h.assertTrue(ses!=null&&ses.game()==PolybiusSite.MOTHLIGHT,"the cabinet opens a game for its reader");
                cabinet(f,q,PolybiusSite.MOTHLIGHT);h.assertTrue(Polybius.session(q.getUUID())==null,"one reader plays a cabinet at a time");
                h.assertTrue(!Polybius.submit(p,token(p)+1,idle(30)),"a game with another session's token is not believed");
                // 0.4.225 (review: "Polybius trusts client-reported scores too much"): the screen sends its keys, never a score.
                h.assertTrue(!Polybius.submit(p,token(p),keys())&&PolybiusScores.table(s,PolybiusSite.MOTHLIGHT).isEmpty()&&count(p,PolybiusRegistry.TICKETS.get())==0,"nothing played, nothing scored or paid");
                cabinet(f,p,PolybiusSite.MOTHLIGHT);
                h.assertTrue(!Polybius.submit(p,token(p),keys(2000,PolybiusGames.LEFT))&&PolybiusScores.table(s,PolybiusSite.MOTHLIGHT).isEmpty(),"nor a game longer than the session has been open");
                cabinet(f,p,PolybiusSite.MOTHLIGHT);Polybius.backdate(p.getUUID(),100);h.assertTrue(!Polybius.submit(p,token(p),keys(0,PolybiusGames.LEFT,20,0)),"nor a log with a run of nothing in it");
                cabinet(f,p,PolybiusSite.MOTHLIGHT);Polybius.backdate(p.getUUID(),Polybius.LONGEST[PolybiusSite.MOTHLIGHT]+500);
                h.assertTrue(!Polybius.submit(p,token(p),idle(Polybius.LONGEST[PolybiusSite.MOTHLIGHT]+1))&&PolybiusScores.table(s,PolybiusSite.MOTHLIGHT).isEmpty(),"nor one longer than the game runs");
                // A game played: the server plays it again from the session's seed with the reader's keys and keeps what it scores.
                var drift=keys(30,PolybiusGames.LEFT,30,PolybiusGames.UP|PolybiusGames.RIGHT,40,PolybiusGames.DOWN,400,0);
                cabinet(f,p,PolybiusSite.MOTHLIGHT);int first=replayed(p,drift);Polybius.backdate(p.getUUID(),500);
                h.assertTrue(first>0&&Polybius.submit(p,token(p),drift)&&PolybiusScores.best(s,PolybiusSite.MOTHLIGHT,p.getUUID())==first,"a game played stands, at the score the server's replay reaches: "+first);
                h.assertTrue(count(p,PolybiusRegistry.TICKETS.get())==Polybius.tickets(first),"and it is paid for that score");
                cabinet(f,q,PolybiusSite.MOTHLIGHT);int theirs=replayed(q,idle(300));Polybius.backdate(q.getUUID(),300);h.assertTrue(Polybius.submit(q,token(q),idle(300)),"and the next reader's");
                cabinet(f,p,PolybiusSite.MOTHLIGHT);int worse=replayed(p,idle(10));h.assertTrue(worse<first&&Polybius.submit(p,token(p),idle(10)),"a shorter game stands too, closed after ten ticks: "+worse);
                var t=PolybiusScores.table(s,PolybiusSite.MOTHLIGHT);
                h.assertTrue(t.size()==2&&t.get(0).score()>=t.get(1).score()&&PolybiusScores.best(s,PolybiusSite.MOTHLIGHT,p.getUUID())==first&&PolybiusScores.best(s,PolybiusSite.MOTHLIGHT,q.getUUID())==theirs,"one place each, best kept, in order: "+t);
                h.assertTrue(PolybiusScores.table(s,PolybiusSite.UNDERTOW).isEmpty()&&PolybiusScores.tag(s,PolybiusSite.BLACK).getList("Rows",10).isEmpty(),"each game keeps its own table, and the black cabinet none");
                var b=f.base(P);var at=Vec3.atBottomCenterOf(b.offset(PolybiusSite.CABINETS.get(PolybiusSite.MOTHLIGHT))).add(0,2.15,0);
                var board=f.in.getEntitiesOfClass(Display.TextDisplay.class,new AABB(at,at).inflate(1),e->e.getTags().contains("polybius_board_0"));
                var tag=new net.minecraft.nbt.CompoundTag();if(!board.isEmpty())board.get(0).saveWithoutId(tag);
                h.assertTrue(tag.getString("text").contains("poly_alice"),"the table over the cabinet shows the top name: "+tag.getString("text"));
                f.reload();h.assertTrue(PolybiusScores.table(s,PolybiusSite.MOTHLIGHT).size()==2,"the tables are the world's, kept across a reload");
            }).thenSucceed();
    }
    @AfterBatch(batch="poly_scores") public static void scoresDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="poly_walk",timeoutTicks=2400)
    public static void threePlaysAndAWalkToTheFrontLeaveTheClipboard(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_walk",P);
        var seq=h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenWaitUntil(()->h.assertTrue(men(f,p)==2,"two men in suits stand by the black cabinet, the reader's own"));
        for(int i=1;i<=Polybius.PLAYS;i++){int n=i;
            seq=seq.thenExecute(()->cabinet(f,p,PolybiusSite.BLACK)).thenIdle(Polybius.MIN_PLAY-30)
                .thenExecute(()->{h.assertTrue(Polybius.submit(p,token(p),idle(Polybius.MIN_PLAY)),"a play of the black cabinet that lasted counts");h.assertTrue(f.own(p,P).getInt("Plays217")==n,"play "+n);});
        }
        seq.thenExecute(()->{h.assertTrue(f.own(p,P).contains("Call217")&&!f.own(p,P).getBoolean("Ready"),"after three, it calls them by name");at(f,p,.5,-1.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Ready"),"walking to the front without a fourth play"))
            .thenWaitUntil(()->h.assertTrue(men(f,p)==0,"and the men are gone"))
            .thenExecute(()->{var own=f.own(p,P);h.assertTrue(own.getString("Outcome").equals("walked_away"),"the outcome: "+own);
                String text=PolybiusTexts.form("poly_walk",own)+"\n"+PolybiusTexts.afterwards("poly_walk",own);
                h.assertTrue(text.contains("SUBJECT: poly_walk")&&text.contains("stopped")&&!text.matches("(?s).*\\b(he|she|his|her|him|hers)\\b.*"),"the clipboard names the reader and never gives them a gender: "+text);
                cabinet(f,p,PolybiusSite.BLACK);h.assertTrue(Polybius.session(p.getUUID())==null,"the black cabinet is dark to a reader who walked away");})
            .thenSucceed();
    }
    @AfterBatch(batch="poly_walk") public static void walkDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="poly_fourth",timeoutTicks=2400)
    public static void aFourthPlayTakesTheEveningAndEveryPlaceOnTheTables(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_fourth",P);var s=h.getLevel().getServer();
        var seq=h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{cabinet(f,p,PolybiusSite.SIGNAL);var tune=keys(20,PolybiusGames.SPACE,20,0,20,PolybiusGames.SPACE,20,0);Polybius.backdate(p.getUUID(),100);
                h.assertTrue(replayed(p,tune)>0&&Polybius.submit(p,token(p),tune)&&PolybiusScores.rank(s,PolybiusSite.SIGNAL,p.getUUID())==1,"a place on the signal table first");});
        for(int i=1;i<=Polybius.PLAYS;i++)seq=seq.thenExecute(()->cabinet(f,p,PolybiusSite.BLACK)).thenIdle(Polybius.MIN_PLAY-30).thenExecute(()->Polybius.submit(p,token(p),idle(Polybius.MIN_PLAY)));
        seq.thenExecute(()->{h.assertTrue(f.own(p,P).getInt("Plays217")==Polybius.PLAYS,"three plays");cabinet(f,p,PolybiusSite.BLACK);
                var ses=Polybius.session(p.getUUID());h.assertTrue(ses!=null&&ses.taken(),"the fourth is the one it keeps");
                h.assertTrue(!Polybius.submit(p,token(p),idle(Polybius.MIN_PLAY)),"and no game over from the screen ends it");})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Lost217"),"it takes the evening"))
            .thenExecute(()->{var own=f.own(p,P);var b=f.base(P);
                h.assertTrue(PolybiusScores.table(s,PolybiusSite.SIGNAL).isEmpty()&&own.getInt("Struck217")==1,"every place the reader held is gone from the tables");
                h.assertTrue(!own.getBoolean("Ready")&&own.getInt("Plays217")==0&&p.position().z-b.getZ()>-3,"no account; they come to at the front: "+p.position());
                cabinet(f,p,PolybiusSite.BLACK);h.assertTrue(Polybius.session(p.getUUID())==null,"the screen is dark for the rest of the evening");})
            .thenWaitUntil(()->h.assertTrue(men(f,p)==0,"the men are gone with it"))
            .thenExecute(()->{f.arrive(p,P);var own=f.own(p,P);h.assertTrue(!own.getBoolean("Lost217")&&own.getInt("Plays217")==0&&own.getInt("Taken217")==1,"another night, and it starts again from nothing");})
            .thenWaitUntil(()->h.assertTrue(men(f,p)==2,"and the men are back"))
            .thenSucceed();
    }
    @AfterBatch(batch="poly_fourth") public static void fourthDone(ServerLevel l){close();}

    /**
     * 0.4.252 (owner: "are you sure that polybius works?"): the black cabinet is played, not only drawn. Left alone, the dot rides the
     * line long enough for the play to count; a reader steering toward the line keeps it on through every time round to the end; and
     * the pull is never more than a turn of the dot can answer.
     */
    @GameTest(template="empty")
    public static void theBlackCabinetsDotRidesTheLineAndCanBeKeptOnItToTheEnd(GameTestHelper h){
        for(long seed:new long[]{1,7,2024,-99,123456789}){
            var idle=(PolybiusGames.Spiral)PolybiusGames.of(PolybiusSite.BLACK,seed,"reader",false,null);
            int t=0;while(!idle.over()&&t<2000){idle.tick(0);t++;}
            h.assertTrue(t>=Polybius.MIN_PLAY,"left alone, a play lasts long enough to count ("+t+" ticks, seed "+seed+")");
            var play=(PolybiusGames.Spiral)PolybiusGames.of(PolybiusSite.BLACK,seed,"reader",false,null);
            int worst=0;
            while(!play.over()){
                float line=(play.r-PolybiusGames.Spiral.A)/PolybiusGames.Spiral.B+play.rot;
                float d=net.minecraft.util.Mth.wrapDegrees((play.phi-line)*net.minecraft.util.Mth.RAD_TO_DEG)*net.minecraft.util.Mth.DEG_TO_RAD;
                play.tick(d>.05F?PolybiusGames.LEFT:d<-.05F?PolybiusGames.RIGHT:0);worst=Math.max(worst,play.offLine);
                h.assertTrue(Math.abs(play.pull)<=PolybiusGames.Spiral.TURN,"the pull never outruns a turn of the dot");
            }
            h.assertTrue(play.ticks>=1400&&play.loop>=3&&worst==0,"steered toward the line, the dot stays on it every time round to the end (seed "+seed+": "+play.ticks+" ticks, "+play.loop+" loops, worst "+worst+")");
        }
        h.succeed();
    }

    /**
     * 0.4.411: every prize does something. The bracelet snaps round the wrist of the hand that held it and the ring slips onto a finger;
     * a wrist takes one bracelet; crouching with an empty hand takes them off again. The ring's stone follows its wearer. The kazoo
     * plays the scale by where its player looks. The ball bounces and comes to rest as the ball. The star sticks to a wall and the
     * spider sits on the floor; the spider jumps when someone comes near; both come back to a hand. The trap tightens when pulled and
     * lets go when the fingers are pushed together. Holding the dog close halves what static is left.
     */
    @GameTest(template="empty",batch="poly_toys",timeoutTicks=2400)
    public static void everyPrizeIsWornPlayedOrSetDown(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var a=f.player("poly_prize_a",P);var c=f.player("poly_prize_c",P);
        PrizeProp[] star={null},spider={null};PrizeBall[] ball={null};
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{
                var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
                // The bracelet: held up, then slapped round the wrist of the hand that held it.
                a.setItemInHand(hand,new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(4).get(),2));
                a.getMainHandItem().use(f.in,a,hand);h.assertTrue(a.isUsingItem(),"the bracelet is held up before it snaps");
                a.getMainHandItem().finishUsingItem(f.in,a);a.stopUsingItem();
                h.assertTrue((PrizeWear.worn(a)&PrizeWear.RIGHT_WRIST)!=0&&a.getMainHandItem().getCount()==1,"it snaps round the right wrist and one is used: "+PrizeWear.worn(a));
                h.assertTrue(a.getMainHandItem().use(f.in,a,hand).getResult()==net.minecraft.world.InteractionResult.FAIL,"a wrist takes one bracelet");
                // The ring, on the same hand, and its stone.
                a.setItemInHand(hand,new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(6).get()));
                a.getMainHandItem().use(f.in,a,hand);a.getMainHandItem().finishUsingItem(f.in,a);a.stopUsingItem();
                h.assertTrue((PrizeWear.worn(a)&PrizeWear.RIGHT_RING)!=0&&a.getMainHandItem().isEmpty(),"the ring slips onto that hand");
                h.assertTrue(PolybiusPrize.mood(a)==1,"whole, inside the House, the stone is blue: "+PolybiusPrize.mood(a));
                a.setHealth(5F);h.assertTrue(PolybiusPrize.mood(a)==3,"badly hurt, amber");a.hurtTime=5;h.assertTrue(PolybiusPrize.mood(a)==4,"while being hurt, black");a.hurtTime=0;a.setHealth(a.getMaxHealth());
                h.assertTrue(PolybiusPrize.mood(null)==4,"and black on no finger at all");
                // Crouching with an empty hand takes them off: the ring first, then the bracelet.
                a.setPose(net.minecraft.world.entity.Pose.CROUCHING);a.setShiftKeyDown(true);
                h.assertTrue(PrizeWear.takeOff(a)&&PolybiusPrize.is(a.getMainHandItem(),PolybiusPrize.Kind.MOOD_RING),"the ring comes off into the empty hand");
                h.assertTrue(!PrizeWear.takeOff(a),"nothing more comes off into a full hand");
                a.getInventory().add(a.getMainHandItem().copy());a.setItemInHand(hand,net.minecraft.world.item.ItemStack.EMPTY);
                h.assertTrue(PrizeWear.takeOff(a)&&PolybiusPrize.is(a.getMainHandItem(),PolybiusPrize.Kind.SLAP_BRACELET)&&PrizeWear.worn(a)==0,"then the bracelet: "+PrizeWear.worn(a));
                a.setShiftKeyDown(false);a.setPose(net.minecraft.world.entity.Pose.STANDING);
                // The kazoo plays the scale by where its player looks.
                h.assertTrue(PolybiusPrize.kazooPitch(0F)==1F&&PolybiusPrize.kazooPitch(-90F)==2F&&PolybiusPrize.kazooPitch(90F)==.5F,"level, up and down are the middle, top and bottom of the scale");
                // The finger trap: pulled, it tightens; pushed together, it lets go.
                var trap=new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(1).get());a.setItemInHand(hand,trap);var trapItem=(PolybiusPrize)trap.getItem();
                trapItem.onUseTick(f.in,a,trap,72000-PolybiusPrize.TIGHTEN);trapItem.onUseTick(f.in,a,trap,72000-2*PolybiusPrize.TIGHTEN);
                h.assertTrue(PolybiusPrize.pull(trap)==2,"each pull tightens it: "+PolybiusPrize.pull(trap));
                a.setPose(net.minecraft.world.entity.Pose.CROUCHING);a.setShiftKeyDown(true);
                trapItem.onUseTick(f.in,a,trap,72000-3*PolybiusPrize.TIGHTEN);trapItem.onUseTick(f.in,a,trap,72000-4*PolybiusPrize.TIGHTEN);
                h.assertTrue(PolybiusPrize.pull(trap)==0,"pushing the fingers together frees them");a.setShiftKeyDown(false);a.setPose(net.minecraft.world.entity.Pose.STANDING);
                // The dog: three seconds held close halve the static left.
                io.github.knaitoe.theoldesthouse.journal.Grounding.begin(a);float before=io.github.knaitoe.theoldesthouse.journal.Grounding.level(f.in.getServer(),a.getUUID());
                var dog=new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(7).get());a.setItemInHand(hand,dog);
                ((PolybiusPrize)dog.getItem()).onUseTick(f.in,a,dog,72000-PolybiusPrize.HUG);
                float after=io.github.knaitoe.theoldesthouse.journal.Grounding.level(f.in.getServer(),a.getUUID());
                h.assertTrue(before>.9F&&Math.abs(after-before/2)<.02F,"a hug halves the static: "+before+" to "+after);
                // The star on a wall, the spider on the floor.
                var wall=b.offset(-2,1,-8);f.in.setBlock(wall,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
                f.in.setBlock(wall.south(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
                var starStack=new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(3).get());a.setItemInHand(hand,starStack);
                var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(wall).add(0,0,.5),net.minecraft.core.Direction.SOUTH,wall,false);
                h.assertTrue(starStack.useOn(new net.minecraft.world.item.context.UseOnContext(a,hand,hit)).consumesAction(),"the star sticks to the wall");
                var floor=b.offset(2,-1,-8);
                var spiderStack=new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(0).get());a.setItemInHand(hand,spiderStack);
                var down=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0,.5,0),net.minecraft.core.Direction.UP,floor,false);
                h.assertTrue(spiderStack.useOn(new net.minecraft.world.item.context.UseOnContext(a,hand,down)).consumesAction(),"the spider is set down on the floor");
                var props=f.in.getEntitiesOfClass(PrizeProp.class,new AABB(b).inflate(30));
                for(var prop:props){if(prop.kind()==PolybiusPrize.Kind.GLOW_STAR)star[0]=prop;if(prop.kind()==PolybiusPrize.Kind.SPIDER)spider[0]=prop;}
                h.assertTrue(star[0]!=null&&star[0].face()==net.minecraft.core.Direction.SOUTH&&star[0].support().equals(wall),"the star hangs on that face of that block");
                h.assertTrue(spider[0]!=null&&spider[0].support().equals(floor)&&spider[0].startled()<0,"the spider sits still on the floor");
                at(f,a,-6.5,-3.5);c.teleportTo(f.in,spider[0].getX()+.6,spider[0].getY(),spider[0].getZ(),0,0);
                // The ball: thrown at the floor, it bounces.
                a.setItemInHand(hand,net.minecraft.world.item.ItemStack.EMPTY);
                ball[0]=new PrizeBall(f.in,a);ball[0].setItem(new net.minecraft.world.item.ItemStack(PolybiusRegistry.PRIZES.get(2).get()));
                ball[0].moveTo(b.getX()+.5,b.getY()+2.5,b.getZ()-6.5);ball[0].setDeltaMovement(.25,-.3,0);f.in.addFreshEntity(ball[0]);})
            .thenWaitUntil(()->h.assertTrue(spider[0].startled()>=0,"the spider jumps when someone comes near"))
            .thenWaitUntil(()->h.assertTrue(ball[0].isRemoved()&&ball[0].bounces>=2,"the ball bounces more than once and comes to rest: "+ball[0].bounces+" removed "+ball[0].isRemoved()+" at "+ball[0].position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(b))+" moving "+ball[0].getDeltaMovement()+" ticks "+ball[0].tickCount))
            .thenExecute(()->{
                h.assertTrue(!f.in.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(b).inflate(30),i->PolybiusPrize.is(i.getItem(),PolybiusPrize.Kind.BOUNCY_BALL)).isEmpty(),"and lies there as the ball, to be picked up");
                star[0].interact(a,net.minecraft.world.InteractionHand.MAIN_HAND);spider[0].interact(c,net.minecraft.world.InteractionHand.MAIN_HAND);
                h.assertTrue(star[0].isRemoved()&&spider[0].isRemoved()&&count(a,PolybiusRegistry.PRIZES.get(3).get())==1&&count(c,PolybiusRegistry.PRIZES.get(0).get())==1,"each comes back to the hand that takes it");
                close();h.succeed();});
    }
    @AfterBatch(batch="poly_toys") public static void toysDone(ServerLevel l){close();}

    private static net.minecraft.world.item.ItemStack find(ServerPlayer p,net.minecraft.world.item.Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))return inv.getItem(i);return net.minecraft.world.item.ItemStack.EMPTY;}
    /** What a crafting table offers this player for the key with planks, a pane and redstone. */
    private static net.minecraft.world.item.ItemStack craft(ServerPlayer p,net.minecraft.world.item.ItemStack key){
        var menu=new net.minecraft.world.inventory.CraftingMenu(0,p.getInventory(),net.minecraft.world.inventory.ContainerLevelAccess.create(p.level(),p.blockPosition()));
        var plank=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_PLANKS);var none=net.minecraft.world.item.ItemStack.EMPTY;
        net.minecraft.world.item.ItemStack[] grid={none,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GLASS_PANE),none,plank.copy(),key.copy(),plank.copy(),plank.copy(),new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE),plank.copy()};
        for(int i=0;i<9;i++)menu.getSlot(1+i).set(grid[i]);
        return menu.getSlot(0).getItem().copy();
    }
    private static net.minecraft.world.phys.BlockHitResult hit(net.minecraft.core.BlockPos at,net.minecraft.core.Direction face){return new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).relative(face,.5),face,at,false);}
    /**
     * 0.4.413: the key taped under the clipboard's clip, given with the account. With it its reader, and nobody else, makes a cabinet
     * at a crafting table; the key comes back. Out in the world the cabinet stands two blocks tall, plays the arcade's games one reader
     * at a time on a table of its own and for no tickets, changes board when crouched at, and breaks into one cabinet again.
     */
    @GameTest(template="empty",batch="poly_home",timeoutTicks=2400)
    public static void theClipboardsKeyMakesACabinetToPlayAtHome(GameTestHelper h){
        var f=fixture(h);var p=f.player("poly_home",P);var q=f.player("poly_home_peer",P);var s=h.getLevel().getServer();
        net.minecraft.core.BlockPos[] at={null};var drift=keys(30,PolybiusGames.LEFT,30,PolybiusGames.UP|PolybiusGames.RIGHT,40,PolybiusGames.DOWN,400,0);int[] expected={0};
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the arcade is resident"))
            .thenExecute(()->{
                f.source(p,P);var own=f.own(p,P);LiteraryVignettes.ready(p,P,own,"walked_away");LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                f.read(p,P,LiteraryRooms.ending(P));
                h.assertTrue(f.own(p,P).getBoolean("Completed"),"reading the clipboard finishes the arcade");
                h.assertTrue(PolybiusTexts.form("poly_home",f.own(p,P)).contains("FREE PLAY"),"the clipboard's form says where the key was");
                var key=find(p,PolybiusRegistry.SERVICE_KEY.get());
                h.assertTrue(!key.isEmpty()&&ServiceKeyItem.mine(key,p)&&!ServiceKeyItem.mine(key,q),"the reader has the service key, marked as theirs alone");
                h.assertTrue(p.getRecipeBook().contains(PolybiusRegistry.HOME_CABINET_RECIPE),"and the cabinet's recipe in their book");
                h.assertTrue(craft(p,key).is(PolybiusRegistry.HOME_CABINET_ITEM.get()),"their key, planks, a pane and redstone make a cabinet");
                h.assertTrue(craft(q,key).isEmpty(),"the same key in another reader's grid makes nothing");
                h.assertTrue(ServiceKeyItem.mine(key.getItem().getCraftingRemainingItem(key),p),"the key comes back from the grid as it went in, still theirs");
                // Out in the world, a cabinet put down by hand.
                var l=h.getLevel();at[0]=h.absolutePos(new net.minecraft.core.BlockPos(1,1,1));
                l.setBlock(at[0].below(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
                for(int y=0;y<3;y++)for(int z=0;z<4;z++)l.setBlock(at[0].offset(0,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
                for(var r:new ServerPlayer[]{p,q}){r.teleportTo(l,at[0].getX()+.5,at[0].getY(),at[0].getZ()+2.5,180,0);r.setNoGravity(true);}
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(PolybiusRegistry.HOME_CABINET_ITEM.get()));
                var placed=p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p,net.minecraft.world.InteractionHand.MAIN_HAND,hit(at[0].below(),net.minecraft.core.Direction.UP)));
                var lower=l.getBlockState(at[0]);var upper=l.getBlockState(at[0].above());
                h.assertTrue(placed.consumesAction()&&HomeCabinetBlock.is(lower)&&HomeCabinetBlock.is(upper)&&upper.getValue(HomeCabinetBlock.HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER,"the cabinet stands two blocks tall where it was put: "+lower+" / "+upper);
                h.assertTrue(l.getBlockEntity(at[0]) instanceof HomeCabinetBlockEntity&&lower.getValue(HomeCabinetBlock.FACING)==net.minecraft.core.Direction.SOUTH,"its table is in the panel, which faces whoever put it down");
                // Played from its screen: a session at home, on this cabinet's game.
                upper.useWithoutItem(l,p,hit(at[0].above(),net.minecraft.core.Direction.SOUTH));
                var ses=Polybius.session(p.getUUID());
                h.assertTrue(ses!=null&&ses.home()!=null&&ses.home().pos().equals(at[0])&&ses.game()==PolybiusSite.MOTHLIGHT,"using it opens its game for that reader: "+ses);
                lower.useWithoutItem(l,q,hit(at[0],net.minecraft.core.Direction.SOUTH));
                h.assertTrue(Polybius.session(q.getUUID())==null,"one reader plays it at a time");
                q.setShiftKeyDown(true);lower.useWithoutItem(l,q,hit(at[0],net.minecraft.core.Direction.SOUTH));q.setShiftKeyDown(false);
                h.assertTrue(l.getBlockState(at[0]).getValue(HomeCabinetBlock.GAME)==PolybiusSite.MOTHLIGHT,"nor is its board changed under them");
                expected[0]=PolybiusGames.replay(ses.game(),ses.token(),drift,Polybius.LONGEST[ses.game()]).score();
                Polybius.backdate(p.getUUID(),500);
                h.assertTrue(expected[0]>0&&Polybius.submit(p,ses.token(),drift),"a game played on it stands, at the server's replay: "+expected[0]);
                var cab=(HomeCabinetBlockEntity)l.getBlockEntity(at[0]);
                h.assertTrue(cab.table(PolybiusSite.MOTHLIGHT).size()==1&&cab.table(PolybiusSite.MOTHLIGHT).get(0).id().equals(p.getUUID())&&cab.table(PolybiusSite.MOTHLIGHT).get(0).score()==expected[0],"on the cabinet's own table");
                h.assertTrue(PolybiusScores.best(s,PolybiusSite.MOTHLIGHT,p.getUUID())==0&&count(p,PolybiusRegistry.TICKETS.get())==0,"not on the arcade's, and for no tickets");
                q.setShiftKeyDown(true);lower.useWithoutItem(l,q,hit(at[0],net.minecraft.core.Direction.SOUTH));q.setShiftKeyDown(false);
                h.assertTrue(l.getBlockState(at[0]).getValue(HomeCabinetBlock.GAME)==PolybiusSite.UNDERTOW&&l.getBlockState(at[0].above()).getValue(HomeCabinetBlock.GAME)==PolybiusSite.UNDERTOW,"crouched at, it takes the next board, screen and panel together");
                h.assertTrue(l.getBlockEntity(at[0]) instanceof HomeCabinetBlockEntity again&&again.table(PolybiusSite.MOTHLIGHT).size()==1,"and keeps its tables");
                // Broken from the screen, the whole cabinet comes down as one.
                l.destroyBlock(at[0].above(),true);
                var drops=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(at[0]).inflate(3),e->e.getItem().is(PolybiusRegistry.HOME_CABINET_ITEM.get()));
                h.assertTrue(l.getBlockState(at[0]).isAir()&&l.getBlockState(at[0].above()).isAir()&&drops.size()==1&&drops.get(0).getItem().getCount()==1,"breaking it leaves one cabinet: "+drops.size());
                drops.forEach(net.minecraft.world.entity.Entity::discard);
            })
            .thenSucceed();
    }
    @AfterBatch(batch="poly_home") public static void homeDone(ServerLevel l){close();}
}
