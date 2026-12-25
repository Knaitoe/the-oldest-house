package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.*;

/** 0.4.826: the House's books on their stands are there for every reader, and each reads them for themself. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_together") @PrefixGameTestTemplate(false)
public final class OpenBooksTests {
    private OpenBooksTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static final int PREVIOUS=1,NEXT=2,TAKE=3;

    /** A reader standing before the stand, and their hand on it. */
    private static ServerPlayer before(LiteraryTests.Fixture f,GameTestHelper h,String name,BlockPos stand){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);to(f,p,stand);return p;
    }
    private static void to(LiteraryTests.Fixture f,ServerPlayer p,BlockPos stand){
        var at=List.of(stand.south(),stand.north(),stand.east(),stand.west()).stream().filter(c->f.in.getBlockState(c).getCollisionShape(f.in,c).isEmpty()&&f.in.getBlockState(c.above()).getCollisionShape(f.in,c.above()).isEmpty()).findFirst().orElse(stand.above());
        p.setNoGravity(true);p.teleportTo(f.in,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);p.hasChangedDimension();
    }
    private static LecternMenu open(GameTestHelper h,ServerPlayer p,BlockPos stand,String what){
        p.closeContainer();p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(stand.getCenter(),Direction.UP,stand,false));
        h.assertTrue(p.containerMenu instanceof LecternMenu,what);return (LecternMenu)p.containerMenu;
    }
    private static boolean lies(ServerLevel l,BlockPos stand){return l.getBlockEntity(stand) instanceof LecternBlockEntity e&&e.hasBook()&&l.getBlockState(stand).getValue(LecternBlock.HAS_BOOK);}

    @GameTest(template="empty",batch="open_harrigan0826",timeoutTicks=2400)
    public static void mrHarrigansBookIsThereForTheNextReader(GameTestHelper h){
        var f=fixture(h);var l=f.in;var server=l.getServer();var place=LabyrinthPlace.HARRIGAN;var b=f.base(place);var stand=b.offset(HarriganVignette.LECTERN);
        f.chunks.hold(l,HarriganWake.bounds(b).inflate(2));f.built.add(place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the study's ground is loaded"))
            .thenExecute(()->{
                HarriganVignette.build(server,l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                var p=before(f,h,"book_first",stand);HarriganVignette.onArrive(p,place);
                var menu=open(h,p,stand,"his book opens");
                h.assertTrue(menu.clickMenuButton(p,NEXT)&&menu.getPage()==1,"its page turns: "+menu.getPage());
                menu.clickMenuButton(p,TAKE);
                h.assertTrue(lies(l,stand)&&!p.getInventory().contains(s->s.is(Items.WRITTEN_BOOK)),"the first reader cannot carry his book off");
            })
            .thenIdle(5)
            .thenExecute(()->{
                var first=f.players.getFirst();var second=before(f,h,"book_second",stand);
                var mine=open(h,first,stand,"it opens for the first reader again");
                var theirs=open(h,second,stand,"and for the second");
                int left=theirs.getPage();mine.clickMenuButton(first,100+4);
                h.assertTrue(mine.getPage()==4&&theirs.getPage()==left,"one reader does not turn another's page: "+mine.getPage()+", "+theirs.getPage());
                first.closeContainer();
                h.assertTrue(f.data().state(HarriganVignette.ID).getBoolean("ReadingFinished"),"the last page, read and closed, ends the reading");
            }).thenSucceed();
    }
    @AfterBatch(batch="open_harrigan0826") public static void harriganDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="open_books0826",timeoutTicks=4000)
    public static void whatTheHouseLeftOnAStandStaysThere(GameTestHelper h){
        record Stand(LabyrinthPlace place,BlockPos rel,String title){}
        var stands=List.of(new Stand(LabyrinthPlace.JUNCTION,LabyrinthLighting.TOM_NOTE,"For anyone passing through"),new Stand(LabyrinthPlace.QUIET_ROOM,new BlockPos(4,0,-13),"A place to stop"),
            new Stand(LabyrinthPlace.PRESERVED_CAVE,new BlockPos(11,0,-5),"At the waterline"),new Stand(LabyrinthPlace.BLIND_STRETCH,new BlockPos(-2,0,-2),"Before the unlit stretch"));
        var f=fixture(h);var l=f.in;
        for(var s:stands){var r=LabyrinthPlaces.placeBounds(f.origin,s.place());f.chunks.hold(l,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+1,r.maxZ()+1).inflate(2));}
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls' ground is loaded"))
            .thenExecute(()->{for(var s:stands){LabyrinthBuilder.buildOne(l.getServer(),s.place());f.built.add(s.place());}})
            .thenIdle(5)
            .thenExecute(()->{
                var first=before(f,h,"stand_first",f.base(stands.getFirst().place()).offset(stands.getFirst().rel()));var second=before(f,h,"stand_second",f.base(stands.getFirst().place()).offset(stands.getFirst().rel()));
                for(var s:stands){
                    var at=f.base(s.place()).offset(s.rel());h.assertTrue(lies(l,at),s.title()+" lies on its stand");
                    to(f,first,at);to(f,second,at);
                    var mine=open(h,first,at,s.title()+" opens");mine.clickMenuButton(first,TAKE);
                    h.assertTrue(lies(l,at)&&!first.getInventory().contains(i->i.is(Items.WRITTEN_BOOK)),s.title()+" cannot be carried off");
                    mine=open(h,first,at,s.title()+" opens again");var theirs=open(h,second,at,s.title()+" opens for the next reader");
                    if(mine.clickMenuButton(first,NEXT))h.assertTrue(mine.getPage()==1&&theirs.getPage()==0,s.title()+": one reader does not turn another's page");
                    h.assertTrue(!theirs.clickMenuButton(second,PREVIOUS)&&theirs.getPage()==0,s.title()+": nothing before its first page");
                    // Carried off in an older world.
                    first.closeContainer();second.closeContainer();((LecternBlockEntity)l.getBlockEntity(at)).clearContent();l.setBlock(at,l.getBlockState(at).setValue(LecternBlock.HAS_BOOK,false),2);
                    var again=open(h,second,at,s.title()+" is there again");
                    h.assertTrue(lies(l,at)&&again.getSlot(0).getItem().getHoverName().getString().equals(s.title()),"the same book: "+again.getSlot(0).getItem().getHoverName().getString());
                    second.closeContainer();
                }
            }).thenSucceed();
    }
    @AfterBatch(batch="open_books0826") public static void booksDone(ServerLevel l){close();}

    /**
     * 0.4.832: the record in the Mother's den is the one book on a stand that is meant to be carried off: she goes for whoever brings it to
     * her with their head bowed. The game's own stand gave it to the first who took it, and whoever came after them could never ask her to leave.
     */
    @GameTest(template="empty",batch="open_mother0832",timeoutTicks=2400)
    public static void everybodyCanTakeTheMothersRecordToHer(GameTestHelper h){
        var f=fixture(h);var l=f.in;var place=LabyrinthPlace.MOTHER_DEN;var stand=f.base(place).offset(MotherOfStrays.RECORD);var r=LabyrinthPlaces.placeBounds(f.origin,place);
        f.chunks.hold(l,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+1,r.maxZ()+1).inflate(2));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the den's ground is loaded"))
            .thenExecute(()->{LabyrinthBuilder.buildOne(l.getServer(),place);f.built.add(place);})
            .thenIdle(5)
            .thenExecute(()->{
                h.assertTrue(lies(l,stand),"her record lies on its stand");
                var first=before(f,h,"record_first",stand);var second=before(f,h,"record_second",stand);
                for(var p:List.of(first,second)){
                    var who=p==first?"the first reader":"the reader after them";
                    var menu=open(h,p,stand,"it opens for "+who);h.assertTrue(menu.getSlot(0).getItem().getHoverName().getString().equals("Things kept"),"the record: "+menu.getSlot(0).getItem().getHoverName().getString());
                    menu.clickMenuButton(p,TAKE);
                    h.assertTrue(records(p)==1&&lies(l,stand),who+" has one of their own now, and it still lies there: "+records(p)+", "+lies(l,stand));
                    h.assertTrue(p.containerMenu==p.inventoryMenu,"whoever takes it looks up from the page");
                }
                open(h,first,stand,"it can be read again").clickMenuButton(first,TAKE);
                h.assertTrue(records(first)==1,"nobody needs two of them: "+records(first));
                // Lost, burned, or given to somebody else.
                first.getInventory().clearContent();open(h,first,stand,"and again").clickMenuButton(first,TAKE);
                h.assertTrue(records(first)==1,"whoever lost theirs is given another: "+records(first));
                first.closeContainer();second.closeContainer();second.getInventory().clearContent();
                // Carried off in an older world.
                ((LecternBlockEntity)l.getBlockEntity(stand)).clearContent();l.setBlock(stand,l.getBlockState(stand).setValue(LecternBlock.HAS_BOOK,false),2);
                open(h,second,stand,"a stand that lost it has it again").clickMenuButton(second,TAKE);
                h.assertTrue(records(second)==1&&lies(l,stand),"and gives it as before: "+records(second));
            }).thenIdle(1).thenSucceed();
    }
    private static int records(ServerPlayer p){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(MotherOfStrays.ID.equals(VignetteYields.of(p.getInventory().getItem(i))))n+=p.getInventory().getItem(i).getCount();return n;}
    @AfterBatch(batch="open_mother0832") public static void motherDone(ServerLevel l){close();}

    /** The barn's stand holds a book its story opens; it looked empty, because the stand was laid without knowing of it. */
    @GameTest(template="empty",batch="open_barn0826",timeoutTicks=2400)
    public static void theBarnsBookIsSeenOnItsStand(GameTestHelper h){
        var f=fixture(h);var l=f.level(LabyrinthPlace.BARN_WELL);var r=LabyrinthPlaces.placeBounds(f.origin,LabyrinthPlace.BARN_WELL);
        f.chunks.hold(l,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+1,r.maxZ()+1).inflate(2));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the barn's ground is loaded"))
            .thenExecute(()->{
                LabyrinthBuilder.buildOne(l.getServer(),LabyrinthPlace.BARN_WELL);f.built.add(LabyrinthPlace.BARN_WELL);
                h.assertTrue(lies(l,f.base(LabyrinthPlace.BARN_WELL).offset(-4,0,-17)),"the book lies open on its stand");
            }).thenSucceed();
    }
    @AfterBatch(batch="open_barn0826") public static void barnDone(ServerLevel l){close();}
}
