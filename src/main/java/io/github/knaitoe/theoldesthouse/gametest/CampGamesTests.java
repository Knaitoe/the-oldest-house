package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.CampPlanItem.Plan;
import io.github.knaitoe.theoldesthouse.network.CampPlanPayload;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.829 (the owner: "You've got to make that table tennis playable, and ensure the player has a means of finding the crafting recipe and bringing it
 * to/crafting it in the overworld." and "Same with the archery targets"): both games as Camp Blood has them. The rules themselves are in
 * {@link TableTennisTests} and {@link ArcheryTests}.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary")
@PrefixGameTestTemplate(false)
public final class CampGamesTests {
    private static final LabyrinthPlace CAMP=LabyrinthPlace.CAMP_BLOOD;
    private static LiteraryTests.Fixture active;
    private static void close(ServerLevel l){TableTennisTables.clearAll(l.getServer());ArcheryRanges.clearAll(l.getServer());if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="literary_camp_sheets") public static void sheetsDone(ServerLevel l){close(l);}
    @AfterBatch(batch="literary_camp_table") public static void tableDone(ServerLevel l){close(l);}
    @AfterBatch(batch="literary_camp_range") public static void rangeDone(ServerLevel l){close(l);}
    @AfterBatch(batch="literary_camp_renewed") public static void renewedDone(ServerLevel l){close(l);}

    private static void camp(GameTestHelper h,Consumer<LiteraryTests.Fixture> check){
        var f=new LiteraryTests.Fixture(h);active=f;f.build(CAMP);f.chunks.hold(f.out,IndianLakeRooms.bounds(f.base(CAMP),CAMP));var b=f.base(CAMP);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(f.out,b.offset(CampGames.TABLE),b.offset(CampGames.TARGETS.get(0)),b.offset(CampGames.RANGE_BOARD)),"the camp is resident")).thenExecute(()->check.accept(f));}
    private static BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.out.getBlockState(f.base(CAMP).offset(rel));}
    /** Stands there and right-clicks the thing with whatever is in hand, as a player does. */
    private static void use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel,double x,double z){
        var b=f.base(CAMP);var to=b.offset(rel);p.moveTo(b.getX()+x,b.getY(),b.getZ()+z);p.setDeltaMovement(Vec3.ZERO);f.look(p,to);
        p.gameMode.useItemOn(p,f.out,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(to.getCenter(),Direction.UP,to,false));}
    private static List<ItemStack> all(ServerPlayer p,Item item){var out=new ArrayList<ItemStack>();var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))out.add(inv.getItem(i));return out;}
    private static List<String> told(ServerPlayer p){NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p);}
    private static int opened(ServerPlayer p,Plan plan){NativeTestPlayers.flush(p);int n=0;for(var k:NativeTestPlayers.packets(p))if(k instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof CampPlanPayload s&&s.plan()==plan.ordinal())n++;return n;}
    private static LiteraryActor man(LiteraryTests.Fixture f){var w=LiteraryVignettes.shared(f.data(),CAMP);return w.hasUUID("Killer")&&f.out.getEntity(w.getUUID("Killer")) instanceof LiteraryActor a?a:null;}
    private static net.minecraft.nbt.CompoundTag hunt(LiteraryActor a){return a.getPersistentData().getCompound("CarcassSearch0455");}
    /** Whether a standing player fits in this cell. */
    private static boolean free(LiteraryTests.Fixture f,BlockPos rel){var foot=Vec3.atBottomCenterOf(f.base(CAMP).offset(rel));return f.out.noCollision(new AABB(foot.x-.3,foot.y+.001,foot.z-.3,foot.x+.3,foot.y+1.8,foot.z+.3));}

    private static CraftingMenu grid(ServerPlayer p,ItemStack... nine){
        var menu=new CraftingMenu(0,p.getInventory(),ContainerLevelAccess.create(p.level(),p.blockPosition()));for(int i=0;i<9;i++)menu.getSlot(1+i).set(nine[i].copy());return menu;}

    @GameTest(template="empty",batch="literary_camp_sheets",timeoutTicks=4800)
    public static void everyReaderTakesTheirOwnSheetHomeAndBuildsFromIt(GameTestHelper h){camp(h,f->{
        var p=f.player("camp_sheet_reader",CAMP);var q=f.player("camp_sheet_peer",CAMP);p.setInvulnerable(true);q.setInvulnerable(true);
        ItemStack wood=new ItemStack(Items.SPRUCE_PLANKS),string=new ItemStack(Items.STRING),iron=new ItemStack(Items.IRON_INGOT),hay=new ItemStack(Items.HAY_BLOCK),stick=new ItemStack(Items.STICK),none=ItemStack.EMPTY;
        for(var plan:Plan.values()){
            boolean range=plan==Plan.ARCHERY;var sheet=range?CampGames.RANGE_BOARD:CampGames.TABLE_SHEET;Item item=CampGamesRegistry.plan(plan);var recipe=CampGamesRegistry.recipe(plan);
            h.assertTrue(CampFittingBlock.is(at(f,sheet),range?Kind.RULES:Kind.PLAN),"the sheet hangs by its game: "+plan);
            double x=range?-10.5:-19.5,z=range?-36.5:-29.5;h.assertTrue(free(f,BlockPos.containing(x,0,z)),"and a reader can stand before it: "+plan);
            opened(p,plan);use(f,p,sheet,x,z);
            var mine=all(p,item);h.assertTrue(mine.size()==1&&KeepsakeKeyItem.mine(mine.get(0),p)&&all(q,item).isEmpty(),"one reader takes one: "+mine);
            h.assertTrue(p.getRecipeBook().contains(recipe),"what is on it is in their recipe book");h.assertTrue(!q.getRecipeBook().contains(recipe),"and in nobody else's");
            h.assertTrue(opened(p,plan)==1,"they read it at once");
            use(f,p,sheet,x,z);h.assertTrue(all(p,item).size()==1&&opened(p,plan)==1,"a second look is only a look");
            use(f,q,sheet,x,z);var theirs=all(q,item);h.assertTrue(theirs.size()==1&&KeepsakeKeyItem.mine(theirs.get(0),q)&&CampFittingBlock.is(at(f,sheet)),"there is another under it for the next, who has their own");
            h.assertTrue(HouseKeeping.allowed(mine.get(0)),"nothing keeps it in the House");
        }
        // At home, at a crafting table.
        var home=h.getLevel();for(var who:List.of(p,q)){who.teleportTo(home,h.absolutePos(BlockPos.ZERO).getX()+.5,h.absolutePos(BlockPos.ZERO).getY()+60,h.absolutePos(BlockPos.ZERO).getZ()+.5,0,0);who.hasChangedDimension();}
        for(var plan:Plan.values()){
            boolean range=plan==Plan.ARCHERY;var mine=all(p,CampGamesRegistry.plan(plan)).get(0);var theirs=all(q,CampGamesRegistry.plan(plan)).get(0);Item makes=(range?CampGamesRegistry.TARGET_ITEM:CampGamesRegistry.TABLE_ITEM).get();
            java.util.function.Function<ItemStack,ItemStack[]> laid=s->range?new ItemStack[]{none,hay,none,hay,s,hay,stick,none,stick}:new ItemStack[]{wood,wood,wood,string,s,string,iron,none,iron};
            var menu=grid(p,laid.apply(mine));h.assertTrue(menu.getSlot(0).getItem().is(makes),"their own sheet makes it: "+menu.getSlot(0).getItem());
            menu.clicked(0,0,ClickType.PICKUP,p);h.assertTrue(menu.getCarried().is(makes)&&KeepsakeKeyItem.mine(menu.getSlot(5).getItem(),p)&&menu.getSlot(8).getItem().isEmpty(),"and is still theirs when it is made: "+menu.getSlot(5).getItem());
            h.assertTrue(grid(p,laid.apply(theirs)).getSlot(0).getItem().isEmpty(),"another reader's makes nothing in their hands");
            h.assertTrue(grid(p,laid.apply(new ItemStack(CampGamesRegistry.plan(plan)))).getSlot(0).getItem().isEmpty()&&grid(p,laid.apply(none)).getSlot(0).getItem().isEmpty(),"nor does one nobody was given, or none");
        }
        h.succeed();
    });}

    @GameTest(template="empty",batch="literary_camp_table",timeoutTicks=4800)
    public static void theTableInCabinOneIsPlayedByTwoAndTheManHearsTheServe(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var p=f.player("camp_table_reader",CAMP);var q=f.player("camp_table_peer",CAMP);var w=f.player("camp_table_third",CAMP);for(var who:List.of(p,q,w))who.setInvulnerable(true);
        h.assertTrue(TableTennisBlock.is(at(f,CampGames.TABLE))&&TableTennisBlock.anchor(at(f,CampGames.TABLE),CampGames.TABLE).equals(CampGames.TABLE),"the table stands in Cabin One");
        for(int x:new int[]{-20,-19,-15,-14})for(int z=-28;z<=-27;z++)h.assertTrue(free(f,new BlockPos(x,0,z)),"with room for a player behind each end: "+x+", "+z);
        for(int z:new int[]{-29,-26})for(int x=-19;x<=-14;x++)h.assertTrue(free(f,new BlockPos(x,0,z)),"and a way past it on either side: "+x+", "+z);
        told(p);use(f,p,CampGames.TABLE,-18.7,-27);var words=told(p);
        h.assertTrue(p.getMainHandItem().getItem() instanceof PaddleItem&&words.stream().anyMatch(m->m.startsWith("Look where"))&&words.stream().noneMatch(m->m.contains("by the cubbies")),"whoever takes a paddle hears how it is played, and no more just yet: "+words);
        p.setShiftKeyDown(true);use(f,p,CampGames.TABLE,-18.7,-27);p.setShiftKeyDown(false);use(f,p,CampGames.TABLE,-18.7,-27);told(p);
        h.assertTrue(p.getMainHandItem().getItem() instanceof PaddleItem,"put down, it may be taken up again");var heard=new ArrayList<String>();
        use(f,q,CampGames.TABLE.offset(2,0,1),-14.3,-27);use(f,w,CampGames.TABLE.offset(1,0,1),-17,-25.5);var t=TableTennisTables.at(f.out,b.offset(CampGames.TABLE));
        h.assertTrue(t!=null&&t.pair()&&t.waiting.containsKey(w.getUUID()),"a second reader takes the other end, and a third is down for the next game");
        h.startSequence().thenWaitUntil(()->h.assertTrue(man(f)!=null,"waiting for the camp's man")).thenIdle(TableTennisTables.PAUSE+1).thenExecute(()->{
            var a=man(f);a.setNoGravity(true);a.moveTo(b.getX()-2.5,b.getY(),b.getZ()-30.5);CarcassHunt.divert(a);
            h.assertTrue(TableTennisTables.stroke(p,b.offset(CampGames.TABLE),t.serial,0,.7,0,false),"the first serves");
            h.assertTrue(hunt(a).contains("Point")&&BlockPos.of(hunt(a).getLong("Point")).closerThan(b.offset(CampGames.TABLE),4),"and out in the camp a man turns his head: "+hunt(a));
        }).thenWaitUntil(()->{heard.addAll(told(p));h.assertTrue(heard.stream().anyMatch(m->m.contains("by the cubbies")),"and a little later, where the sheet of it hangs");})
        .thenExecute(()->{
            // The third takes their name off again, so that the paddle put down is there to be taken up.
            use(f,w,CampGames.TABLE.offset(1,0,1),-17,-25.5);p.setShiftKeyDown(true);use(f,p,CampGames.TABLE,-18.7,-27);p.setShiftKeyDown(false);use(f,p,CampGames.TABLE,-18.7,-27);
            h.assertTrue(p.getMainHandItem().getItem() instanceof PaddleItem&&t.placeOf(p.getUUID())==0,"they put it down and take it up once more");
        }).thenIdle(260)
        .thenExecute(()->{heard.addAll(told(p));h.assertTrue(heard.stream().filter(m->m.contains("by the cubbies")).count()==1,"once: "+heard);}).thenIdle(1).thenSucceed();
    });}

    @GameTest(template="empty",batch="literary_camp_range",timeoutTicks=4800)
    public static void theRangeIsShotByTwoAndAnArrowStopsTheMan(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var p=f.player("camp_range_reader",CAMP);var q=f.player("camp_range_peer",CAMP);for(var who:List.of(p,q))who.setInvulnerable(true);
        for(var foot:CampGames.TARGETS){
            h.assertTrue(ArcheryTargetBlock.is(at(f,foot))&&ArcheryTargetBlock.is(at(f,foot.above())),"three targets stand before the bank of hay: "+foot);
            for(int x=-22;x<=-13;x++)for(int y=0;y<=2;y++)h.assertTrue(at(f,new BlockPos(x,y,foot.getZ())).getCollisionShape(f.out,b.offset(x,y,foot.getZ())).isEmpty(),"with nothing between them and the line: "+x+", "+y+", "+foot.getZ());
        }
        var foot=CampGames.TARGETS.get(1);told(p);use(f,p,foot,-22,-41.5);var words=told(p);h.assertTrue(p.getMainHandItem().getItem() instanceof RangeBowItem&&words.stream().anyMatch(m->m.startsWith("Go back to the line")),"whoever takes a bow hears how it is shot: "+words);
        use(f,q,foot,-22,-40.5);var r=ArcheryRanges.at(f.out,b.offset(foot));h.assertTrue(r!=null&&r.pair()&&q.getMainHandItem().getItem() instanceof RangeBowItem,"and a second reader has the other");
        Runnable back=()->{p.moveTo(b.getX()-12.5,b.getY(),b.getZ()-41.5,90,-2);p.setDeltaMovement(Vec3.ZERO);q.moveTo(b.getX()-12.5,b.getY(),b.getZ()-39.5,90,0);};back.run();final Vec3[] stood={null};var heard=new ArrayList<String>();
        h.startSequence().thenWaitUntil(()->h.assertTrue(man(f)!=null,"waiting for the camp's man")).thenIdle(ArcheryRanges.PAUSE+2).thenExecute(()->{
            back.run();told(p);var a=man(f);a.setNoGravity(true);a.moveTo(b.getX()-17.5,b.getY(),b.getZ()-41.5);stood[0]=a.position();float whole=a.getHealth();
            var bow=p.getMainHandItem();bow.releaseUsing(f.out,p,bow.getUseDuration(p)-24);h.assertTrue(a.getHealth()==whole,"loosed");
        }).thenWaitUntil(()->{heard.addAll(told(p));h.assertTrue(heard.stream().anyMatch(m->m.startsWith("He stops.")),"an arrow strikes him: "+heard+", he is at "+man(f).position().subtract(Vec3.atLowerCornerOf(b)));}).thenExecute(()->{var a=man(f);stood[0]=a.position();h.assertTrue(a.getHealth()==a.getMaxHealth()&&r.game.total[0]==0,"it does him no harm, and counts for nothing");})
        .thenIdle(30).thenExecute(()->{var a=man(f);h.assertTrue(a.position().distanceTo(stood[0])<.3,"he stands and looks at it: "+a.position().distanceTo(stood[0]));})
        .thenWaitUntil(()->h.assertTrue(man(f).position().distanceTo(stood[0])>1,"and then he comes")).thenExecute(()->h.assertTrue(p.getUUID().equals(hunt(man(f)).getUUID("Reader")),"for whoever loosed it"))
        .thenWaitUntil(()->{heard.addAll(told(p));h.assertTrue(heard.stream().anyMatch(m->m.contains("board by the line")),"and a while after they took the bow they have been told where its sheet hangs");}).thenSucceed();
    });}

    /** The schedule hangs at the gate and in every cabin. It says where both games are and that a camper may have the sheet of either. */
    @GameTest(template="empty",batch="literary_camp_schedule",timeoutTicks=2400)
    public static void theScheduleNamesBothGamesAndEveryPageOfItIsShownWhole(GameTestHelper h){
        var pages=CampSession.schedule().get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(page->page.raw().getString()).toList();
        h.assertTrue(pages.stream().anyMatch(t->t.contains("Table tennis")&&t.contains("Cabin One")&&t.contains("Archery")&&t.contains("One sheet to a camper")),"it sends campers to both: "+pages);
        for(var t:pages)h.assertTrue(printed(t)<=BookPages.LINES,"the game shows this page whole: "+printed(t)+" lines, "+t);
        h.succeed();
    }
    /** How many lines a book's page needs for this text in the game's own print. */
    private static int printed(String text){
        int lines=0;
        for(var paragraph:text.split("\n",-1)){
            lines++;int used=0;
            for(var word:paragraph.split(" ",-1)){
                int w=word.codePoints().map(CorrespondenceTexts::print).sum();
                if(used>0&&used+w>BookPages.WIDTH){lines++;used=0;}
                used+=w+CorrespondenceTexts.print(' ');
            }
        }
        return lines;
    }

    /** A camp built with 0.4.828 had a table and targets that were only looked at. */
    @GameTest(template="empty",batch="literary_camp_renewed",timeoutTicks=4800)
    public static void aCampBuiltOneVersionBeforeHasItsGamesPutRight(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var p=f.player("camp_renewed_reader",CAMP);p.setInvulnerable(true);
        for(int dx=0;dx<3;dx++)for(int dz=0;dz<2;dz++)f.out.setBlock(b.offset(CampGames.TABLE).offset(dx,0,dz),CampFittingBlock.of(Kind.PINGPONG,Direction.NORTH,dx+3*dz),18);
        f.out.setBlock(b.offset(CampGames.TABLE_SHEET),Blocks.AIR.defaultBlockState(),18);f.out.setBlock(b.offset(CampGames.RANGE_BOARD),Blocks.AIR.defaultBlockState(),18);
        f.out.setBlock(b.offset(-20,0,-27),CampFittingBlock.of(Kind.CHAIR,Direction.WEST,1),18);f.out.setBlock(b.offset(-24,0,-27),Blocks.AIR.defaultBlockState(),18);
        for(var t:CampGames.TARGETS){f.out.setBlock(b.offset(t).above(),Blocks.AIR.defaultBlockState(),18);f.out.setBlock(b.offset(t),CampFittingBlock.of(Kind.TARGET,Direction.EAST,2),18);}
        h.assertTrue(CampFittingBlock.is(at(f,CampGames.TABLE),Kind.PINGPONG)&&CampFittingBlock.is(at(f,CampGames.TARGETS.get(2)),Kind.TARGET),"the camp as it was");
        h.startSequence().thenWaitUntil(()->h.assertTrue(TableTennisBlock.is(at(f,CampGames.TABLE))&&ArcheryTargetBlock.is(at(f,CampGames.TARGETS.get(2))),"with somebody there, its games are put right")).thenExecute(()->{
            for(int dx=0;dx<3;dx++)for(int dz=0;dz<2;dz++)h.assertTrue(TableTennisBlock.is(at(f,CampGames.TABLE.offset(dx,0,dz))),"the whole table");
            for(var t:CampGames.TARGETS)h.assertTrue(ArcheryTargetBlock.is(at(f,t))&&ArcheryTargetBlock.is(at(f,t.above())),"every target: "+t);
            h.assertTrue(CampFittingBlock.is(at(f,CampGames.TABLE_SHEET),Kind.PLAN)&&CampFittingBlock.is(at(f,CampGames.RANGE_BOARD),Kind.RULES)&&at(f,new BlockPos(-20,0,-27)).isAir()&&CampFittingBlock.is(at(f,new BlockPos(-24,0,-27)),Kind.CHAIR),"the sheets are hung, and the chair is out of the player's way");
            told(p);use(f,p,CampGames.TABLE,-18.7,-27);h.assertTrue(p.getMainHandItem().getItem() instanceof PaddleItem,"and it is played like any other");
        }).thenSucceed();
    });}
}
