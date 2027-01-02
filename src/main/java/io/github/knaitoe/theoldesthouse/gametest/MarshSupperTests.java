package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.348, The Supper, with real readers. The farm built whole and dealt only after the yard; the maze solvable from the House's door to
 * the clearing; the upstairs windows lit; the oak across the drive. One reader: the oak seen, "Wipe your boots" from inside, a chair at
 * the table, Ida's question and the jug; Corinne goes out to look at the porch light, and when nobody is watching her chair is gone and
 * her coat and keys are in the kitchen; Ida says her ride came; the kitchen seen through the hatch; her name said at the table and both
 * answers; the meat carved, and eaten, with an account that says only what this reader did. Then together: the kitchen door kept by Ida,
 * then slipped through while another reader keeps her talking; the keys taken and passed; a reader who leaves into the corn; a reader
 * who comes in partway; the keys laid in front of Ida, the porch light out, and each reader's own account. The farm set back after.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class MarshSupperTests {
    private MarshSupperTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.MARSH_SUPPER;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);MarshSupper.clearAll();return active;}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()-33,b.getY()-5,b.getZ()-87,b.getX()+33,b.getY()+18,b.getZ()+3);}
    private static String account(ServerPlayer p){for(var st:p.getInventory().items)if(st.is(Items.WRITTEN_BOOK)){var c=st.get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null&&c.title().raw().equals(MarshSupperTexts.TITLE))return String.join(" ",c.pages().stream().map(pg->pg.raw().getString()).toList());}return "";}
    private static boolean holds(ServerPlayer p,net.minecraft.world.item.Item item){for(var st:p.getInventory().items)if(st.is(item))return true;return false;}
    /** A right-click on a block from where the reader stands. */
    private static void use(ServerPlayer p,BlockPos at){NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.UP,at,false)));}
    private static void sit(LiteraryTests.Fixture f,ServerPlayer p,BlockPos seat){var b=LiteraryVignettes.base(p,P);var side=seat.getX()<MarshSupperSite.TABLE_W?-1.5:1.5;f.at(p,P,seat.getX()+.5+side,1,seat.getZ()+.5);HouseSitting.sit(p,b.offset(seat));}
    private static void lookUp(ServerPlayer p){p.setXRot(-90);p.setYHeadRot(p.getYRot());}
    private static boolean mazeSolves(){
        var seen=new HashSet<Long>();var queue=new ArrayDeque<int[]>();queue.add(new int[]{0,9});seen.add(0L*100+9);
        while(!queue.isEmpty()){var c=queue.poll();if(c[0]==MarshSupperSite.MAZE_ROWS-1&&c[1]==9)return true;
            for(var d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int r=c[0]+d[0],k=c[1]+d[1];if(MarshSupperSite.openCell(r,k)&&seen.add(r*100L+k))queue.add(new int[]{r,k});}}
        return false;
    }

    /** 0.4.843: nobody has been served yet when a reader comes in. The empty plates had shown a helping of spaghetti. */
    @GameTest(template="empty",batch="marsh_supper_plates",timeoutTicks=2400)
    public static void theEmptyPlatesAreBare(GameTestHelper h){
        for(var kind:List.of(GhostsSetBlock.Kind.PLATE,GhostsSetBlock.Kind.PLAIN_PLATE))for(var side:Direction.Plane.HORIZONTAL){
            // The plate itself is one pixel high, and DrawnShapes makes its thinnest parts a little thicker.
            double top=DrawnShapes.of(GhostsSetBlock.of(kind,side)).orElseThrow().stream().mapToDouble(one->one.maxY).max().orElseThrow()*16;
            h.assertTrue(top<=1.2,kind+" is a plate with nothing on it: it is drawn "+top+" pixels high");
        }
        double helping=DrawnShapes.of(GhostsSetBlock.of(GhostsSetBlock.Kind.MEAL_SPAGHETTI,Direction.NORTH)).orElseThrow().stream().mapToDouble(one->one.maxY).max().orElseThrow()*16;
        h.assertTrue(helping>1.9,"and a helping of spaghetti is higher than that: "+helping);h.succeed();
    }

    @GameTest(template="empty",batch="marsh_supper",timeoutTicks=4000)
    public static void aSupperFromTheMazeToTheMeat(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);
        ServerPlayer[] me=new ServerPlayer[1];
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the farm is resident"))
            .thenExecute(()->{
                h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.isOneShot()&&P.authored()&&SceneClock.at(f.origin,b.offset(0,0,-66),io.github.knaitoe.theoldesthouse.house.HouseDimensions.OUTSIDE)==3,"a literary farm outside, one visit, built whole, at dusk");
                var story=WitnessAccount.Story.of(P.id());h.assertTrue(story!=null&&story.kind.equals("understanding")&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"an understanding story, the quota derived");
                h.assertTrue(mazeSolves(),"the maze runs from the House's door to the clearing");
                h.assertTrue(YardBlock.is(l.getBlockState(b.offset(MarshSupperSite.MAZE_X0,0,-3)),YardBlock.Kind.STALK)&&l.getBlockState(b.offset(0,0,-3)).isAir(),"corn round the trodden way in");
                h.assertTrue(MarshBlock.is(l.getBlockState(b.offset(-9,7,MarshSupperSite.HOUSE_S)),MarshBlock.Kind.WINDOW)&&l.getBlockState(b.offset(-9,7,MarshSupperSite.HOUSE_S)).getValue(MarshBlock.STAGE)==0,"the upstairs windows lit");
                h.assertTrue(l.getBlockState(b.offset(MarshSupperSite.TREE_X,0,-60)).is(net.minecraft.world.level.block.Blocks.OAK_LOG)&&l.getBlockState(b.offset(MarshSupperSite.TREE_X,1,-60)).getBlock() instanceof net.minecraft.world.level.block.RotatedPillarBlock,"the oak across the drive, two logs high");
                h.assertTrue(l.getBlockState(b.offset(MarshSupperSite.TREE_X,0,MarshSupperSite.LEDGE_Z)).isAir()&&!l.getBlockState(b.offset(MarshSupperSite.TREE_X,0,MarshSupperSite.ROOTS_Z)).isAir()&&l.getBlockState(b.offset(MarshSupperSite.TREE_X,-1,MarshSupperSite.DITCH_Z)).is(net.minecraft.world.level.block.Blocks.WATER),"a ledge between the root plate and the ditch");
                h.assertTrue(l.getBlockState(b.offset(MarshSupperSite.FRONT_DOOR)).getBlock() instanceof DoorBlock&&MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.COAT_HOOK)),MarshBlock.Kind.COAT)&&MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.MAT)),MarshBlock.Kind.MAT),"the front door, the coat on the hook, the mat");
                var text=LiteraryTexts.source(P).get(DataComponents.WRITTEN_BOOK_CONTENT);var all=String.join(" ",text.pages().stream().map(pg->pg.raw().getString()).toList());
                h.assertTrue(all.contains("There is always a plate")&&all.contains("Wipe your boots"),"the supper card: "+all);
                var probe=UUID.randomUUID();h.assertTrue(!MarshSupper.dealable(f.data(),probe),"not before the yard");
                f.data().visit(probe,LabyrinthPlace.YARD_TURNAROUND);h.assertTrue(MarshSupper.dealable(f.data(),probe),"after it");
                me[0]=f.player("supper_one",P);
            })
            .thenWaitUntil(()->h.assertTrue(MarshSupper.actor(l,b,MarshSupper.IDA)!=null&&MarshSupper.actor(l,b,MarshSupper.CORINNE)!=null,"the household and the guest at the table"))
            // The oak, seen from the drive; the porch; the mat.
            .thenExecute(()->f.at(me[0],P,MarshSupperSite.TREE_X-3.5,0,-60.5))
            .thenWaitUntil(()->h.assertTrue(f.own(me[0],P).getBoolean("SawTree"),"the oak across the drive is seen"))
            .thenExecute(()->f.at(me[0],P,-3.5,1,-57.5))
            .thenWaitUntil(()->h.assertTrue(f.own(me[0],P).getBoolean("Greeted"),"wipe your boots, from inside"))
            .thenExecute(()->f.at(me[0],P,MarshSupperSite.MAT.getX()+.5,1,MarshSupperSite.MAT.getZ()+.5))
            .thenWaitUntil(()->h.assertTrue(f.own(me[0],P).getBoolean("Wiped"),"boots wiped on the mat"))
            .thenExecute(()->sit(f,me[0],MarshSupperSite.READER_SEATS.get(0)))
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(b)==MarshSupper.SOUP&&f.own(me[0],P).getBoolean("Seated"),"sat down, the meal begins: stage "+MarshSupper.stage(b)+" vehicle "+me[0].getVehicle()+" at "+me[0].position().subtract(Vec3.atLowerCornerOf(b))+" own "+f.own(me[0],P)))
            .thenExecute(()->MarshSupper.skip(b,500))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(me[0],MarshSupper.TALK)&&f.own(me[0],P).contains("Poured"),"Ida asks where they have come from, and the glass is filled"))
            .thenExecute(()->{Talk.choose(me[0],"From the road");var o=f.own(me[0],P);h.assertTrue(o.getString("Answer").equals("road")&&o.getString("Poured").equals("milk"),"answered, and poured milk with no read of an older reader: "+o);
                Talk.close(me[0]);lookUp(me[0]);MarshSupper.skip(b,MarshSupper.SOUP_LENGTH);})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(b)>=MarshSupper.CORINNE_OUT,"Corinne goes out to look at the porch light"))
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(b)>=MarshSupper.CHAIR_GONE&&MarshSupper.flag(b,"corinneGone")&&MarshSupper.flag(b,"props")&&MarshSupper.flag(b,"chair"),"nobody watching: she is gone, her coat and keys in the kitchen, her chair taken away"))
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(MarshSupperSite.CORINNE_SEAT)).isAir()&&l.getBlockState(b.offset(MarshSupperSite.COAT_HOOK)).isAir(),"her chair gone and the hook bare");
                h.assertTrue(MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.KEYS)),MarshBlock.Kind.KEYS)&&MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.COAT_CHAIR)),MarshBlock.Kind.COAT),"her keys by the butcher's block, her coat over a chair");})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.flag(b,"ride")&&f.own(me[0],P).getBoolean("HeardRide")&&f.own(me[0],P).getBoolean("Doubted"),"her ride came; but the drive was seen"))
            // The kitchen through the serving hatch.
            .thenExecute(()->{f.at(me[0],P,-.5,1,-65.5);f.look(me[0],b.offset(MarshSupperSite.KEYS));})
            .thenWaitUntil(()->h.assertTrue(f.own(me[0],P).getBoolean("SawKitchen")&&f.own(me[0],P).getString("KitchenHow").equals("hatch"),"through the hatch, the keys and the coat: "+f.own(me[0],P)))
            // Her name at the table.
            .thenExecute(()->{f.at(me[0],P,-1.5,1,-64.5);MarshSupper.talk(me[0],MarshSupper.actor(l,b,MarshSupper.IDA));h.assertTrue(Talk.choose(me[0],"Where's Corinne"),"her name is among the things to say: "+Talk.replies(me[0]));})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.flag(b,"name")&&f.own(me[0],P).getBoolean("SaidName"),"her name said at the table"))
            .thenExecute(()->{sit(f,me[0],MarshSupperSite.READER_SEATS.get(0));lookUp(me[0]);})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(b)==MarshSupper.MEAT,"the meat is ready"))
            .thenWaitUntil(()->h.assertTrue(MarshSupper.flag(b,"meat")&&f.own(me[0],P).getBoolean("Served"),"Royce carves and serves"))
            .thenExecute(()->use(me[0],b.offset(MarshSupperSite.setting(MarshSupperSite.READER_SEATS.get(0)))))
            .thenWaitUntil(()->h.assertTrue(f.own(me[0],P).getBoolean("Completed"),"they eat what was served"))
            .thenExecute(()->{
                var o=f.own(me[0],P);h.assertTrue(o.getString("Outcome").equals("ate_at_the_marsh_table")&&WitnessAccount.has(f.data(),me[0].getUUID(),WitnessAccount.Story.MARSH_SUPPER),"resolved: ate at the Marsh table");
                var text=account(me[0]);
                h.assertTrue(text.contains("I had seen the drive")&&text.contains("Through the serving hatch")&&text.contains("At the table I asked where Corinne was")&&text.contains("Del said he had heard her calling")&&text.contains("I woke in the House with the taste"),"the account follows the record: "+text);
                h.assertTrue(text.contains("Milk.")&&!text.contains("Tea."),"the drink the reader was poured: "+text);
                h.assertTrue(holds(me[0],MarshRegistry.CLAPPER.get()),"the bell's clapper in their pocket");
                MarshSupper.resetNow(l,b);
                h.assertTrue(!l.getBlockState(b.offset(MarshSupperSite.CORINNE_SEAT)).isAir()&&MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.COAT_HOOK)),MarshBlock.Kind.COAT)&&l.getBlockState(b.offset(MarshSupperSite.KEYS)).isAir(),"the farm set back: her chair, her coat on the hook, no keys in the kitchen");
            })
            .thenExecute(()->{if(active!=null){active.close();active=null;}MarshSupper.clearAll();})
            .thenSucceed();
    }

    /**
     * 0.4.555 (owner, 13 November: "All multiplayer vignettes should be hooked through that system. If full"): five readers at the farm,
     * one to each chair laid for a guest, are full to a sixth and never to one of the five. The sixth's door waits while a second farm is
     * made ready, a million blocks west, with a household and a guest of its own and a supper on its own clock. Her keys carried out of
     * the second farm go back by its own butcher's block, not the first's. The yard's other stories and the arcade have their numbers too.
     */
    @GameTest(template="empty",batch="marsh_supper_copy",timeoutTicks=24000)
    public static void aSixthGuestIsGivenAFarmOfTheirOwn(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);var server=l.getServer();
        var five=new ServerPlayer[MarshSupper.PLACES];final ServerPlayer[] late={null};final BlockPos[] theirs={null};
        SceneInstances.fixtureCap(1);
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the farm is resident"))
            .thenExecute(()->{
                h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==MarshSupper.PLACES&&MarshSupper.PLACES==MarshSupperSite.READER_SEATS.size(),"a farm has copies, one place to each chair laid for a guest");
                h.assertTrue(SceneInstances.party(LabyrinthPlace.TALL_GRASS)==TallGrass.PLACES&&TallGrass.PLACES==6&&SceneInstances.party(LabyrinthPlace.GROWING_THINGS)==GrowingThings.PLACES&&GrowingThings.PLACES==4
                    &&SceneInstances.party(LabyrinthPlace.POLYBIUS)==Polybius.PLACES&&Polybius.PLACES==PolybiusBrawl.SEATS,"the road six, the Barretts' four, the arcade Block Party's four seats");
                for(int i=0;i<five.length;i++)five[i]=f.player("supper_copy"+i,P);
                late[0]=NativeTestPlayers.survival(h,"supper_copy_late");f.players.add(late[0]);
                late[0].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);late[0].setNoGravity(true);late[0].setDeltaMovement(Vec3.ZERO);
                h.assertTrue(SceneInstances.held(server,P,0,late[0].getUUID())==5&&SceneInstances.held(server,P,0,five[0].getUUID())==4,"the farm is full to a sixth, never to one of the five");
                var e=SceneInstances.enter(late[0],P);
                h.assertTrue(e.door()==null&&e.waiting()&&SceneInstances.copies(f.data(),P)==1,"the sixth's door waits while a farm of their own is made ready: "+e);
                var mine=SceneInstances.enter(five[1],P);
                h.assertTrue(mine.door()!=null&&mine.copy()==0,"one of the five goes back to theirs: "+mine);
            })
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),P,1)&&!SceneInstances.building(),"waiting for the second farm to stand"))
            .thenExecute(()->{
                theirs[0]=SceneInstances.base(server,P,1);
                h.assertTrue(theirs[0].getX()<=b.getX()-SceneInstances.WEST&&theirs[0].getY()==b.getY()&&theirs[0].getZ()==b.getZ(),"it stands a million blocks west of the first: "+theirs[0]);
                var e=SceneInstances.enter(late[0],P);
                h.assertTrue(e.door()!=null&&e.copy()==1&&e.door().id.equals(SceneInstances.doorId(P,1,"entry"))&&SceneInstances.kept(f.data(),late[0].getUUID(),P)==1,"the sixth goes in by its own door: "+e);
                var by=theirs[0].subtract(b);f.chunks.hold(l,box(f).move(by.getX(),by.getY(),by.getZ()));
            })
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the second farm is resident"))
            .thenExecute(()->{var p=late[0];p.teleportTo(l,theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-3,180,0);p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);LiteraryVignettes.onArrive(p,P);})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.actor(l,theirs[0],MarshSupper.IDA)!=null&&MarshSupper.actor(l,theirs[0],MarshSupper.CORINNE)!=null,"a household and a guest of its own at the second farm's table"))
            .thenExecute(()->{
                var first=MarshSupper.actor(l,b,MarshSupper.IDA);var second=MarshSupper.actor(l,theirs[0],MarshSupper.IDA);
                h.assertTrue(first!=null&&!first.getUUID().equals(second.getUUID())&&LiteraryVignettes.base(late[0],P).equals(theirs[0]),"each farm has its own Ida, and the sixth stands at theirs");
                sit(f,late[0],MarshSupperSite.READER_SEATS.get(0));
            })
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(theirs[0])==MarshSupper.SOUP&&MarshSupper.stage(b)==MarshSupper.ARRIVE,"the second farm's supper begins with the sixth at its table, and the first's waits for its own guests: "+MarshSupper.stage(theirs[0])+" / "+MarshSupper.stage(b)))
            .thenExecute(()->{
                MarshSupper.advance(l,theirs[0],MarshSupper.CHAIR_GONE);
                h.assertTrue(MarshBlock.is(l.getBlockState(theirs[0].offset(MarshSupperSite.KEYS)),MarshBlock.Kind.KEYS)&&l.getBlockState(b.offset(MarshSupperSite.KEYS)).isAir(),"her keys by the second farm's butcher's block only");
                f.at(late[0],P,4.5,1,-66.5);use(late[0],theirs[0].offset(MarshSupperSite.KEYS));
                h.assertTrue(f.own(late[0],P).getBoolean("TookKeys")&&holds(late[0],MarshRegistry.KEYS.get())&&l.getBlockState(theirs[0].offset(MarshSupperSite.KEYS)).isAir(),"the sixth takes them from the side");
                // Out of the farm with them, into the House.
                late[0].stopRiding();late[0].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);late[0].setDeltaMovement(Vec3.ZERO);
            })
            .thenWaitUntil(()->h.assertTrue(!holds(late[0],MarshRegistry.KEYS.get())&&MarshBlock.is(l.getBlockState(theirs[0].offset(MarshSupperSite.KEYS)),MarshBlock.Kind.KEYS),"the keys never leave the farm: they are back by the second farm's butcher's block"))
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(MarshSupperSite.KEYS)).isAir(),"and none have appeared in the first farm's kitchen");
                MarshSupper.resetNow(l,theirs[0]);
            }).thenSucceed();
    }
    @AfterBatch(batch="marsh_supper_copy") public static void copyDone(net.minecraft.server.level.ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();close();}

    @AfterBatch(batch="marsh_supper") public static void done(net.minecraft.server.level.ServerLevel l){close();}
    @AfterBatch(batch="marsh_supper_together") public static void togetherDone(net.minecraft.server.level.ServerLevel l){close();}
    private static void close(){if(active!=null){active.close();active=null;}MarshSupper.clearAll();}

    /**
     * 0.4.854: her keys are taken from whoever comes to another supper with the last one's, and put back by the butcher's block. They were laid there also while a friend had that evening's in hand, and there were two sets.
     */
    @GameTest(template="empty",batch="marsh_supper_one_set_0854",timeoutTicks=9000)
    public static void thereIsOneSetOfHerKeys(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);ServerPlayer[] c=new ServerPlayer[2];var keys=MarshRegistry.KEYS.get();
        java.util.function.BooleanSupplier side=()->MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.KEYS)),MarshBlock.Kind.KEYS);
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the farm is resident"))
            .thenExecute(()->{for(int i=0;i<2;i++)c[i]=f.player("marsh_keys_"+i,P);}).thenWaitUntil(()->h.assertTrue(MarshSupper.actor(l,b,MarshSupper.IDA)!=null,"the household"))
            .thenExecute(()->{MarshSupper.advance(l,b,MarshSupper.CHAIR_GONE);f.at(c[1],P,4.5,1,-66.5);use(c[1],b.offset(MarshSupperSite.KEYS));h.assertTrue(holds(c[1],keys)&&!side.getAsBoolean(),"one of them has her keys");
                LiteraryVignettes.stopped();MarshSupper.clearAll();for(int i=0;i<2;i++)CameBackTests.quits(f,c[i]);f.reload();c[0]=CameBackTests.back(f,c[0]);}).thenIdle(60)
            .thenWaitUntil(()->h.assertTrue(MarshSupper.actor(l,b,MarshSupper.IDA)!=null,"the next evening's household"))
            .thenExecute(()->{MarshSupper.advance(l,b,MarshSupper.CHAIR_GONE);f.at(c[0],P,4.5,1,-66.5);use(c[0],b.offset(MarshSupperSite.KEYS));h.assertTrue(holds(c[0],keys)&&!side.getAsBoolean(),"the friend who is back first has this evening's");
                c[1]=CameBackTests.back(f,c[1]);}).thenIdle(60)
            .thenExecute(()->{h.assertTrue(!holds(c[1],keys),"the last evening's are taken from whoever comes in with them");
                h.assertTrue(holds(c[0],keys)&&!side.getAsBoolean(),"and no second set lies on the side");f.leave(c[0]);})
            .thenWaitUntil(()->h.assertTrue(!holds(c[0],keys)&&side.getAsBoolean(),"with this evening's carried off the farm they are on the side again"))
            .thenExecute(()->{close();h.succeed();});
    }
    @AfterBatch(batch="marsh_supper_one_set_0854") public static void oneSetDone(net.minecraft.server.level.ServerLevel l){close();}

    @GameTest(template="empty",batch="marsh_supper_together",timeoutTicks=4000)
    public static void togetherTheKeysGoOnTheTable(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);
        ServerPlayer[] r=new ServerPlayer[4];
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the farm is resident"))
            .thenExecute(()->{r[0]=f.player("supper_talker",P);r[1]=f.player("supper_sneak",P);r[2]=f.player("supper_leaver",P);})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.actor(l,b,MarshSupper.IDA)!=null,"the household at the table"))
            .thenExecute(()->{for(int i=0;i<3;i++)sit(f,r[i],MarshSupperSite.READER_SEATS.get(i));})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(b)==MarshSupper.SOUP,"one supper for the party"))
            .thenExecute(()->{for(int i=0;i<3;i++){Talk.close(r[i]);lookUp(r[i]);}MarshSupper.skip(b,MarshSupper.SOUP_LENGTH);})
            .thenWaitUntil(()->h.assertTrue(MarshSupper.stage(b)>=MarshSupper.CHAIR_GONE,"her chair is gone for everyone"))
            .thenWaitUntil(()->h.assertTrue(f.own(r[0],P).getBoolean("HeardRide")&&f.own(r[1],P).getBoolean("HeardRide")&&f.own(r[2],P).getBoolean("HeardRide"),"every reader at the table hears her ride came"))
            .thenExecute(()->{
                // A fourth comes in partway, after her chair is gone.
                r[3]=f.player("supper_late",P);h.assertTrue(f.own(r[3],P).getBoolean("Partway"),"a reader who comes in after the chair is gone");
                // Ida keeps her kitchen: the door from the dining room, with nobody keeping her talking.
                f.at(r[1],P,-1.5,1,-70.5);for(int i=0;i<3;i++)Talk.close(r[i]);
                use(r[1],b.offset(MarshSupperSite.KITCHEN_DOOR));
                h.assertTrue(f.own(r[1],P).getInt("TurnedBack")==1,"Ida turns them back from the kitchen door");
                // Kept talking, she does not look up.
                f.at(r[0],P,-4.5,1,-62.5);MarshSupper.talk(r[0],MarshSupper.actor(l,b,MarshSupper.IDA));
                h.assertTrue(Talk.waiting(r[0],MarshSupper.TALK),"Ida talking about the farm");
                use(r[1],b.offset(MarshSupperSite.KITCHEN_DOOR));
                h.assertTrue(f.own(r[1],P).getBoolean("SlippedIn")&&f.own(r[0],P).getString("CoveredFor").equals("supper_sneak"),"through the door while Ida is kept talking");
                // In the kitchen, the keys.
                f.at(r[1],P,4.5,1,-66.5);use(r[1],b.offset(MarshSupperSite.KEYS));
                h.assertTrue(f.own(r[1],P).getBoolean("TookKeys")&&holds(r[1],MarshRegistry.KEYS.get())&&l.getBlockState(b.offset(MarshSupperSite.KEYS)).isAir(),"her keys taken from the side");
                // The third gets up and leaves, back into the corn.
                f.at(r[2],P,.5,0,-36.5);
            })
            .thenWaitUntil(()->h.assertTrue(f.own(r[2],P).getBoolean("Completed")&&f.own(r[2],P).getString("Outcome").equals("left_before_the_meat"),"a reader who leaves into the corn"))
            .thenExecute(()->{
                h.assertTrue(account(r[2]).contains("back into the corn in the dark"),"their account: "+account(r[2]));
                // The keys passed hand to hand, and laid down in front of Ida.
                Talk.close(r[0]);for(var st:r[1].getInventory().items)if(st.is(MarshRegistry.KEYS.get()))st.setCount(0);
                r[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(MarshRegistry.KEYS.get()));
                f.at(r[1],P,-1.5,1,-66.5);f.at(r[3],P,-8.5,1,-65.5);
                MarshSupper.talk(r[0],MarshSupper.actor(l,b,MarshSupper.IDA));
                h.assertTrue(MarshSupper.stage(b)==MarshSupper.OVER,"the keys on the table end the meal");
                var light=l.getBlockState(b.offset(MarshSupperSite.PORCH_LIGHT));h.assertTrue(MarshBlock.is(light,MarshBlock.Kind.PORCH_LIGHT)&&light.getValue(MarshBlock.STAGE)==1,"the porch light goes out");
                h.assertTrue(MarshBlock.is(l.getBlockState(b.offset(MarshSupperSite.setting(MarshSupperSite.IDA_SEAT))),MarshBlock.Kind.KEYS),"her keys in front of Ida");
                var a=f.own(r[0],P);var w=f.own(r[1],P);var late=f.own(r[3],P);
                h.assertTrue(a.getString("Outcome").equals("put_her_keys_on_the_table")&&a.getString("SupperRole").equals("actor"),"the reader who laid them down: "+a);
                h.assertTrue(w.getString("Outcome").equals("put_her_keys_on_the_table")&&w.getString("SupperRole").equals("witness")&&w.getString("KeysBy").equals("supper_talker"),"the one who took them, a witness: "+w);
                h.assertTrue(late.getBoolean("Completed")&&late.getString("SupperRole").equals("partway"),"the late reader's part: "+late);
                h.assertTrue(account(r[0]).contains("I put her keys on the table")&&account(r[0]).contains("I kept Ida talking about the farm while supper_sneak"),"the actor's account: "+account(r[0]));
                h.assertTrue(account(r[1]).contains("supper_talker put her keys on the table")&&account(r[1]).contains("I had brought them out of the kitchen myself")&&account(r[1]).contains("I took her keys")&&account(r[1]).contains("Ida turned me back from the kitchen door"),"the witness's account: "+account(r[1]));
                h.assertTrue(account(r[3]).contains("I came in late"),"the partway account: "+account(r[3]));
                for(var p:r)h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.MARSH_SUPPER),"each reader resolved "+p.getGameProfile().getName());
                MarshSupper.resetNow(l,b);
                var lit=l.getBlockState(b.offset(MarshSupperSite.PORCH_LIGHT));h.assertTrue(lit.getValue(MarshBlock.STAGE)==0&&!l.getBlockState(b.offset(MarshSupperSite.CORINNE_SEAT)).isAir(),"set back: the porch light on, her chair at the table");
            })
            .thenExecute(()->{if(active!=null){active.close();active=null;}MarshSupper.clearAll();})
            .thenSucceed();
    }
}
