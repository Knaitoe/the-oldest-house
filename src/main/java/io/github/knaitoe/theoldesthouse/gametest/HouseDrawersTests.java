package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseFurnishings;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

import static io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace.*;

/**
 * 0.4.824, the House's hands, slice 3 (HouseDrawers): the drawers of what already stands on the House's plain ground open. The
 * owner: "My concern is that we're introducing too many "tutorial" vignettes which wouldn't be as much a problem if the mechanics
 * weren't so sparse throughout the mod".
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HouseDrawersTests {
    private HouseDrawersTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="house_drawers_hub") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="house_drawers_every_piece") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="house_drawers_sheets") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="house_drawers_tug") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="house_drawers_stores") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="house_drawers_ball") public static void done5(ServerLevel l){close();}

    private static void hold(GameTestHelper h,LiteraryTests.Fixture f,List<LabyrinthPlace> places,Runnable then){
        h.startSequence().thenExecute(()->{for(var place:places){var b=f.base(place);var r=place.room();
                f.chunks.hold(f.level(place),new AABB(b.getX()+r.minX()-3,b.getY()+r.minY()-2,b.getZ()+r.minZ()-3,b.getX()+r.maxX()+4,b.getY()+r.maxY()+3,b.getZ()+8));}})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the places are resident"))
            .thenExecute(then::run).thenSucceed();
    }
    /** As the House builds them: the room, then what HouseFurnishings puts in it. */
    private static void build(LiteraryTests.Fixture f,LabyrinthPlace place){
        var l=f.level(place);var b=f.base(place);
        switch(place){
            case JUNCTION -> LabyrinthBuilder.buildJunction(l,b);
            case QUIET_READING -> QuietRooms.buildReading(l,b);
            case QUIET_BOOTROOM -> QuietRooms.buildBootRoom(l,b);
            case QUIET_SPARE -> QuietRooms.buildSpare(l,b);
            default -> LabyrinthHalls.build(l,b,place);
        }
        HouseFurnishings.decorate(l,b,place);
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name,LabyrinthPlace place,double x,double z){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);stand(f,p,place,x,0,z);return p;
    }
    private static void stand(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place,double x,double y,double z){
        var b=f.base(place);p.teleportTo(f.level(place),b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);
    }
    /** A bare right hand on a face of a piece at the given height, through the real use path. */
    private static void hand(ServerPlayer p,BlockPos at,Direction face,double y,boolean crouched){
        p.setShiftKeyDown(crouched);
        var hit=face==Direction.UP?Vec3.atBottomCenterOf(at).add(0,1,0):Vec3.atBottomCenterOf(at).add(face.getStepX()*.5,y,face.getStepZ()*.5);
        p.gameMode.useItemOn(p,p.serverLevel(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(hit,face,at,false));
        p.setShiftKeyDown(false);
    }
    private static int count(ServerPlayer p,Item item){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(s.is(item))n+=s.getCount();}return n;}
    private static boolean shown(List<String> said,String start){return said.stream().anyMatch(m->m.startsWith(start));}

    /**
     * The hub's chest of drawers: what is in the upper drawer is shown to the reader whose hand opened it, and may be taken,
     * crouched, once each, into the pack; the room keeps its copy for every other reader. A desk's top is left to its papers.
     * Nothing in a place's strip opens.
     */
    @GameTest(template="empty",batch="house_drawers_hub",timeoutTicks=2400)
    public static void theHubsDrawersOpenAndWhatIsTakenIsEachReadersOwn(GameTestHelper h){
        var f=fixture(h);var b=f.base(JUNCTION);
        hold(h,f,List.of(JUNCTION),()->{
            build(f,JUNCTION);
            var chest=b.offset(-2,0,-12);var desk=b.offset(4,0,-3);
            h.assertTrue(HouseDrawers.piece(f.in.getBlockState(chest))!=null&&HouseDrawers.piece(f.in.getBlockState(desk))!=null,"the hub's chest of drawers and desk stand where they were built");
            var p=reader(h,f,"drawer_reader",JUNCTION,-1.5,-10.5);var q=reader(h,f,"drawer_other",JUNCTION,-2.5,-10.5);
            NativeTestPlayers.messages(p);NativeTestPlayers.messages(q);
            hand(p,chest,Direction.SOUTH,.75,false);
            var said=NativeTestPlayers.messages(p);
            h.assertTrue(said.stream().anyMatch(m->m.startsWith("A number off a door")&&m.endsWith(HouseDrawers.TAKE)),"the upper drawer shows what is in it, and that it may be taken: "+said);
            for(var slot:List.of("upper","lower"))h.assertTrue(!HouseDrawers.find(f.in,chest,slot).sticks()&&HouseDrawers.find(f.in,chest,slot).paper()==null,
                    "a drawer written for its place neither sticks nor holds a sheet: "+slot);
            h.assertTrue(!shown(NativeTestPlayers.messages(q),"A number off a door"),"what one reader finds is shown to them alone");
            var thing=DomesticRegistry.find("door_number");
            hand(p,chest,Direction.SOUTH,.75,true);
            h.assertTrue(count(p,thing)==1&&p.getMainHandItem().isEmpty(),"crouched, it is taken, into the pack and not the hand");
            h.assertTrue(NativeTestPlayers.messages(p).contains("You take it with you."),"and the reader is told so");
            hand(p,chest,Direction.SOUTH,.75,true);
            h.assertTrue(count(p,thing)==1&&NativeTestPlayers.messages(p).contains("You have already emptied this one."),"once each, for good");
            hand(q,chest,Direction.SOUTH,.75,false);
            h.assertTrue(NativeTestPlayers.messages(q).stream().anyMatch(m->m.startsWith("A number off a door")&&m.endsWith(HouseDrawers.TAKE)),"the room keeps its copy for the next reader");
            hand(q,chest,Direction.SOUTH,.75,true);
            h.assertTrue(count(q,thing)==1,"who may take their own");
            hand(p,chest,Direction.SOUTH,.25,true);
            h.assertTrue(NativeTestPlayers.messages(p).contains("Gloves, all for the same hand.")&&count(p,thing)==1
                    &&p.getInventory().items.stream().filter(s->!s.isEmpty()).count()==1,"the lower drawer holds something else, and nothing to take");
            // From as far off as a hand reaches, not only from beside it.
            stand(f,q,JUNCTION,-1.5,0,-7.0);NativeTestPlayers.messages(q);
            hand(q,chest,Direction.SOUTH,.25,false);
            h.assertTrue(NativeTestPlayers.messages(q).contains("Gloves, all for the same hand."),"a drawer opens from as far off as a hand reaches");
            // A desk's top is for papers; its drawer opens.
            stand(f,p,JUNCTION,2.5,0,-2.5);
            h.assertTrue(!HouseDrawers.handle(p,new BlockHitResult(Vec3.atBottomCenterOf(desk).add(0,1,0),Direction.UP,desk,false)),"the top of a desk is left to its papers");
            hand(p,desk,Direction.WEST,.75,false);
            h.assertTrue(shown(NativeTestPlayers.messages(p),"A bell from a counter"),"the desk by the way in has its own drawer");
            // In the strip before the door nothing opens: the House copies it over on every arrival.
            var strip=b.offset(1,0,3);
            for(var at:List.of(strip,strip.south())){f.in.setBlock(at.below(),Blocks.STONE.defaultBlockState(),3);f.in.setBlock(at,Blocks.AIR.defaultBlockState(),3);f.in.setBlock(at.above(),Blocks.AIR.defaultBlockState(),3);}
            f.in.setBlock(strip,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.SOUTH),3);
            stand(f,p,JUNCTION,1.5,0,4.5);
            h.assertTrue(HouseGround.stands(p)&&!HouseDrawers.handle(p,new BlockHitResult(Vec3.atBottomCenterOf(strip).add(0,.75,.5),Direction.SOUTH,strip,false)),"a chest in the strip opens nothing");
        });
    }

    /**
     * 0.4.829: Camp Blood is not dealt again. A reader who came away from it without the sheets of its two games finds them in the drawers of
     * the House, one after the other, as their own; nobody else does, nor whoever took theirs from its nail.
     */
    @AfterBatch(batch="house_drawers_plans") public static void done6(ServerLevel l){close();}
    @GameTest(template="empty",batch="house_drawers_plans",timeoutTicks=2400)
    public static void theSheetsLeftBehindAtTheCampTurnUpInTheHousesDrawers(GameTestHelper h){
        var f=fixture(h);var b=f.base(JUNCTION);
        hold(h,f,List.of(JUNCTION),()->{
            build(f,JUNCTION);var chest=b.offset(-2,0,-12);String gloves="Gloves, all for the same hand.";var d=f.data();
            var p=reader(h,f,"plans_left_behind",JUNCTION,-1.5,-10.5);var q=reader(h,f,"plans_not_there_yet",JUNCTION,-2.5,-10.5);var r=reader(h,f,"plans_taken",JUNCTION,-2,-9.5);
            for(var who:List.of(p,r)){var own=LiteraryVignettes.personal(d,who.getUUID(),CAMP_BLOOD);own.putBoolean("Completed",true);LiteraryVignettes.save(d,who.getUUID(),CAMP_BLOOD,own);}
            for(var plan:CampPlanItem.Plan.values())r.getInventory().setItem(9+plan.ordinal(),LiteraryVignettes.mark(r,CAMP_BLOOD,plan.key,new ItemStack(CampGamesRegistry.plan(plan))));
            for(var who:List.of(p,q,r))NativeTestPlayers.messages(who);
            hand(q,chest,Direction.SOUTH,.25,false);h.assertTrue(NativeTestPlayers.messages(q).contains(gloves),"a reader who has yet to see the camp finds what is always in there");
            hand(r,chest,Direction.SOUTH,.25,false);h.assertTrue(NativeTestPlayers.messages(r).contains(gloves),"and so does one who has both sheets");
            for(var plan:CampPlanItem.Plan.values()){
                var item=CampGamesRegistry.plan(plan);String makes=plan==CampPlanItem.Plan.ARCHERY?"an archery target":"table tennis";
                hand(p,chest,Direction.SOUTH,.25,false);var said=NativeTestPlayers.messages(p);
                h.assertTrue(said.stream().anyMatch(m->m.startsWith(gloves)&&m.contains(makes)&&m.endsWith(HouseDrawers.TAKE))&&count(p,item)==0,"one who left it behind sees it folded in with the rest: "+said);
                hand(p,chest,Direction.SOUTH,.25,true);var mine=p.getInventory().items.stream().filter(s->s.is(item)).toList();
                h.assertTrue(mine.size()==1&&KeepsakeKeyItem.mine(mine.get(0),p)&&p.getRecipeBook().contains(CampGamesRegistry.recipe(plan)),"crouched, it is theirs, and they know how to build from it: "+plan+", "+mine);
                NativeTestPlayers.messages(p);
            }
            p.getInventory().clearContent();hand(p,chest,Direction.SOUTH,.25,true);h.assertTrue(NativeTestPlayers.messages(p).contains(gloves)&&p.getInventory().isEmpty(),"once each: what they do with it after is their own affair");
        });
    }

    /**
     * Which drawers stick and which hold a sheet. About one upper drawer in five sticks, and nothing else does; about one drawer in
     * four holds a sheet, read on a desk's or a table's drawer as a message left and elsewhere as the household's; never a shelf, a
     * kneehole, a wardrobe's doors or top; and nothing sticks and no sheet lies in a rest room.
     */
    @GameTest(template="empty",batch="house_drawers_rules",timeoutTicks=100)
    public static void stuckDrawersAndSheetsKeepTheirRules(GameTestHelper h){
        var origin=new BlockPos(4096,80,-8192);int uppers=0,stuck=0,drawers=0,sheets=0;
        var drawerParts=List.of(List.of("chest","upper"),List.of("chest","lower"),List.of("bedside","drawer"),List.of("desk","drawer"),
                List.of("reading_desk","drawer"),List.of("dresser","drawer"),List.of("table","drawer"));
        var otherParts=List.of(List.of("bedside","shelf"),List.of("desk","kneehole"),List.of("wardrobe","doors"),List.of("wardrobe","top"),
                List.of("table","under"),List.of("bench","lid"),List.of("hooks","pocket"),List.of("crate","lid"));
        for(int x=-12;x<=12;x++)for(int z=-48;z<=0;z++){
            var rel=new BlockPos(x,0,z);
            for(var part:drawerParts){
                String piece=part.get(0),slot=part.get(1);boolean upper=!slot.equals("lower");drawers++;if(upper)uppers++;
                boolean sticks=HouseDrawers.sticks(origin,STRAIGHT_HALL,rel,piece,slot);var sheet=HouseDrawers.sheet(origin,STRAIGHT_HALL,rel,piece,slot);
                if(sticks)stuck++;if(sheet!=null)sheets++;
                h.assertTrue(upper||!sticks,"a lower drawer never sticks");
                if(sheet!=null)h.assertTrue(sheet==(Set.of("desk","reading_desk","table").contains(piece)?io.github.knaitoe.theoldesthouse.house.HouseMarginalia.Thread.CALLS
                        :io.github.knaitoe.theoldesthouse.house.HouseMarginalia.Thread.HOUSEKEEPING),"a sheet is read as what its piece would keep: "+piece+" "+sheet);
                for(var rest:List.of(QUIET_ROOM,QUIET_READING,QUIET_BOOTROOM,QUIET_SUNROOM,QUIET_SPARE))
                    h.assertTrue(!HouseDrawers.sticks(origin,rest,rel,piece,slot)&&HouseDrawers.sheet(origin,rest,rel,piece,slot)==null,"nothing sticks and no sheet lies in a rest room");
            }
            for(var part:otherParts)h.assertTrue(!HouseDrawers.sticks(origin,STRAIGHT_HALL,rel,part.get(0),part.get(1))
                    &&HouseDrawers.sheet(origin,STRAIGHT_HALL,rel,part.get(0),part.get(1))==null,"only a drawer sticks or holds a sheet: "+part);
        }
        double stuckRate=stuck/(double)uppers,sheetRate=sheets/(double)drawers;
        h.assertTrue(stuckRate>.15&&stuckRate<.25,"about one upper drawer in five sticks: "+stuckRate);
        h.assertTrue(sheetRate>.2&&sheetRate<.3,"about one drawer in four holds a sheet: "+sheetRate);
        h.succeed();
    }

    /** A drawer stood on the corridor's west side at the first cell where one of its parts passes the test, or null. */
    private static @javax.annotation.Nullable BlockPos chestWhere(LiteraryTests.Fixture f,LabyrinthPlace place,java.util.function.Predicate<HouseDrawers.Find> upper){
        var l=f.level(place);var b=f.base(place);
        for(int z=-30;z<=-4;z++){
            var at=b.offset(-1,0,z);
            if(!l.getBlockState(at).isAir()||!l.getBlockState(at.east()).isAir())continue;
            l.setBlock(at,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.EAST),3);
            var find=HouseDrawers.find(l,at,"upper");
            if(find!=null&&upper.test(find))return at;
            l.setBlock(at,Blocks.AIR.defaultBlockState(),3);
        }
        return null;
    }

    /**
     * Now and then a drawer holds a folded sheet. Opening it opens the reader's own note, as a paper on a table does: bound to that
     * drawer for that reader, kept open while they stand by it. Another reader at the same drawer opens their own. A reader taken out
     * of the House with it open loses it, and nothing is read in the world they were taken to.
     */
    @GameTest(template="empty",batch="house_drawers_sheets",timeoutTicks=2400)
    public static void aDrawerMayHoldASheetAndEachReaderReadsTheirOwn(GameTestHelper h){
        var f=fixture(h);
        hold(h,f,List.of(STRAIGHT_HALL),()->{
            build(f,STRAIGHT_HALL);var l=f.level(STRAIGHT_HALL);var b=f.base(STRAIGHT_HALL);
            var chest=chestWhere(f,STRAIGHT_HALL,find->find.paper()!=null&&!find.sticks());
            h.assertTrue(chest!=null,"somewhere along the corridor a chest's upper drawer holds a sheet");
            var find=HouseDrawers.find(l,chest,"upper");var rel=chest.subtract(b);
            var p=reader(h,f,"sheet_reader",STRAIGHT_HALL,.5,rel.getZ()+.5);var q=reader(h,f,"sheet_other",STRAIGHT_HALL,1.5,rel.getZ()+.5);
            NativeTestPlayers.messages(p);NativeTestPlayers.messages(q);
            hand(p,chest,Direction.EAST,.75,false);
            var said=NativeTestPlayers.messages(p);
            h.assertTrue(said.contains(find.line()+HouseDrawers.SHEET),"the reader is told what is in the drawer, and the sheet: "+said);
            h.assertTrue(p.containerMenu instanceof io.github.knaitoe.theoldesthouse.house.HouseMarginalia.NotebookMenu,"the sheet opens to be read: "+p.containerMenu);
            var menu=(io.github.knaitoe.theoldesthouse.house.HouseMarginalia.NotebookMenu)p.containerMenu;
            var content=menu.book().get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);
            h.assertTrue(content!=null&&!content.pages().isEmpty(),"there is writing on it");
            h.assertTrue(menu.stillValid(p),"it stays open while the reader stands by the drawer");
            var bindings=io.github.knaitoe.theoldesthouse.house.HouseCorrespondence.record(f.data(),p.getUUID()).getCompound("Bindings");
            h.assertTrue(bindings.getAllKeys().stream().anyMatch(k->k.startsWith(chest.asLong()+":")),"the note is bound to this drawer for this reader: "+bindings.getAllKeys());
            hand(q,chest,Direction.EAST,.75,false);
            h.assertTrue(q.containerMenu instanceof io.github.knaitoe.theoldesthouse.house.HouseMarginalia.NotebookMenu&&q.containerMenu!=p.containerMenu,"another reader at the drawer opens their own");
            p.closeContainer();q.closeContainer();
            // Its lower drawer, if it holds no sheet, opens to its line and nothing more.
            var lower=HouseDrawers.find(l,chest,"lower");
            if(lower.paper()==null&&!lower.sticks()){
                hand(p,chest,Direction.EAST,.25,false);
                h.assertTrue(!(p.containerMenu instanceof io.github.knaitoe.theoldesthouse.house.HouseMarginalia.NotebookMenu),"a drawer with no sheet opens nothing to read");
            }
            // Taken out of the House with the sheet still open, the sheet no longer holds, and the drawer is never looked for at
            // its place in the world the reader was taken to (0.4.824's review: it was, and that loaded the ground there).
            p.closeContainer();hand(p,chest,Direction.EAST,.75,false);
            h.assertTrue(p.containerMenu instanceof io.github.knaitoe.theoldesthouse.house.HouseMarginalia.NotebookMenu,"the sheet opens again: "+p.containerMenu);
            var open=(io.github.knaitoe.theoldesthouse.house.HouseMarginalia.NotebookMenu)p.containerMenu;
            var away=p.server.overworld();var home=p.position();
            h.assertTrue(away.getChunkSource().getChunkNow(chest.getX()>>4,chest.getZ()>>4)==null,"the outside world's ground at the drawer's place starts unloaded");
            p.teleportTo(away,.5,away.getMaxBuildHeight()-2,.5,0,0);
            boolean holds=open.stillValid(p);
            p.teleportTo(l,home.x,home.y,home.z,0,0);p.closeContainer();
            h.assertTrue(!holds,"out of the House the sheet no longer holds");
            h.assertTrue(away.getChunkSource().getChunkNow(chest.getX()>>4,chest.getZ()>>4)==null,"and the ground at the drawer's place out there was never loaded to look for it");
        });
    }

    /** A pull on a stuck drawer is remembered for three seconds: a second hard pull after that is only another tug. */
    @GameTest(template="empty",batch="house_drawers_tug",timeoutTicks=2400)
    public static void aTugOnAStuckDrawerIsForgottenAfterThreeSeconds(GameTestHelper h){
        var f=fixture(h);BlockPos[] chest={null};ServerPlayer[] p={null};String[] line={null};
        h.startSequence().thenExecute(()->{var b=f.base(STRAIGHT_HALL);var r=STRAIGHT_HALL.room();
                f.chunks.hold(f.level(STRAIGHT_HALL),new AABB(b.getX()+r.minX()-3,b.getY()+r.minY()-2,b.getZ()+r.minZ()-3,b.getX()+r.maxX()+4,b.getY()+r.maxY()+3,b.getZ()+8));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{
                build(f,STRAIGHT_HALL);
                chest[0]=chestWhere(f,STRAIGHT_HALL,HouseDrawers.Find::sticks);
                h.assertTrue(chest[0]!=null,"somewhere along the corridor a chest's upper drawer sticks");
                line[0]=HouseDrawers.find(f.in,chest[0],"upper").line();
                p[0]=reader(h,f,"tug_reader",STRAIGHT_HALL,.5,chest[0].subtract(f.base(STRAIGHT_HALL)).getZ()+.5);NativeTestPlayers.messages(p[0]);
                hand(p[0],chest[0],Direction.EAST,.75,false);
                h.assertTrue(NativeTestPlayers.messages(p[0]).contains(HouseDrawers.STUCK),"a standing pull is told it sticks");
            })
            .thenIdle(HouseDrawers.TUG+1)
            .thenExecute(()->{
                // A later tick: the test connection holds what it is sent until the tick ends, so it is sent on before it is read.
                hand(p[0],chest[0],Direction.EAST,.75,false);NativeTestPlayers.flush(p[0]);
                var said=NativeTestPlayers.messages(p[0]);
                h.assertTrue(said.contains(HouseDrawers.STUCK)&&!said.contains(line[0]),"long after the last, a pull is another tug: "+said);
                hand(p[0],chest[0],Direction.EAST,.75,false);NativeTestPlayers.flush(p[0]);
                h.assertTrue(NativeTestPlayers.messages(p[0]).stream().anyMatch(m->m.startsWith(line[0])),"and one straight after it opens the drawer");
            })
            .thenSucceed();
    }

    /** Every case good the House has put on its plain ground holds something, no two in a place the same, four things in all. */
    @GameTest(template="empty",batch="house_drawers_every_piece",timeoutTicks=2400)
    public static void everyCaseGoodOnThePlainGroundHoldsSomething(GameTestHelper h){
        var f=fixture(h);
        var places=List.of(JUNCTION,STRAIGHT_HALL,BENT_HALL,CROSS_HALL,QUIET_ROOM,QUIET_READING,QUIET_BOOTROOM,QUIET_SPARE);
        hold(h,f,places,()->{
            int pieces=0;var things=new HashSet<String>();
            for(var place:places){
                build(f,place);var l=f.level(place);var b=f.base(place);var r=place.room();var lines=new HashSet<String>();
                for(int x=r.minX();x<=r.maxX();x++)for(int y=r.minY();y<=r.maxY();y++)for(int z=r.minZ();z<=r.maxZ();z++){
                    var at=b.offset(x,y,z);var s=l.getBlockState(at);var piece=HouseDrawers.piece(s);if(piece==null)continue;
                    pieces++;
                    for(var slot:HouseDrawers.slots(piece,s)){
                        var find=HouseDrawers.find(l,at,slot);
                        h.assertTrue(find!=null&&!find.line().isBlank(),"every drawer on the plain ground holds something: "+place+" "+piece+" "+slot+" at "+new BlockPos(x,y,z));
                        h.assertTrue(lines.add(find.line()),"no two in one place hold the same: "+place+" "+find.line());
                        if(find.thing()!=null)h.assertTrue(things.add(find.thing()),"each thing lies in one drawer in the world: "+find.thing());
                    }
                }
            }
            h.assertTrue(pieces>=15,"the hub, the first halls' corners and the rest rooms are furnished: "+pieces);
            h.assertTrue(things.equals(Set.of("door_number","eyeglass_case","boot_brush","blanket_pin")),"four things may be taken: "+things);
            // The spare room's wardrobe top is out of reach from the floor.
            var top=f.base(QUIET_SPARE).offset(3,1,-8);
            var p=reader(h,f,"drawer_climber",QUIET_SPARE,1.5,-7.5);NativeTestPlayers.messages(p);
            hand(p,top,Direction.UP,1,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(HouseDrawers.HIGH),"from the floor a hand reaches the top's edge and no farther");
            stand(f,p,QUIET_SPARE,1.5,.6,-7.5);
            hand(p,top,Direction.UP,1,false);
            h.assertTrue(shown(NativeTestPlayers.messages(p),"On top, a suitcase"),"standing on something, it is reached");
        });
    }

    // ------------------------------------------------------------------ the House's stores (the owner, December 21: "Yes to house's stores")
    /**
     * Which parts hold one of the House's stores, a stub of chalk or a ball of string: about one drawer in eight of those with no sheet
     * in them, and every crate the stone halls keep; never a drawer with a sheet, a shelf, a kneehole, a wardrobe or any other part, and
     * never in a rest room. Chalk about as often as string. A property of the part, the same for every reader, every time.
     */
    @GameTest(template="empty",batch="house_drawers_rules",timeoutTicks=100)
    public static void theHousesStoresKeepTheirRules(GameTestHelper h){
        var origin=new BlockPos(4096,80,-8192);int open=0,stored=0,chalk=0;
        var drawerParts=List.of(List.of("chest","upper"),List.of("chest","lower"),List.of("bedside","drawer"),List.of("desk","drawer"),
                List.of("reading_desk","drawer"),List.of("dresser","drawer"),List.of("table","drawer"));
        var otherParts=List.of(List.of("bedside","shelf"),List.of("desk","kneehole"),List.of("wardrobe","doors"),List.of("wardrobe","top"),
                List.of("table","under"),List.of("bench","lid"),List.of("hooks","pocket"),List.of("hooks","shelf"),List.of("stand","stand"),
                List.of("cabinet","upper"),List.of("cabinet","lower"),List.of("cabinet","top"),List.of("pack","flap"),List.of("pack","pocket"),
                List.of("slab","under"),List.of("stone","behind"),List.of("chain","pull"));
        var rests=List.of(QUIET_ROOM,QUIET_READING,QUIET_BOOTROOM,QUIET_SUNROOM,QUIET_SPARE);
        for(int x=-12;x<=12;x++)for(int z=-48;z<=0;z++){
            var rel=new BlockPos(x,0,z);
            for(var part:drawerParts){
                String piece=part.get(0),slot=part.get(1);var store=HouseDrawers.store(origin,STRAIGHT_HALL,rel,piece,slot);
                h.assertTrue(store==HouseDrawers.store(origin,STRAIGHT_HALL,rel,piece,slot),"the same drawer holds the same, every time");
                for(var rest:rests)h.assertTrue(HouseDrawers.store(origin,rest,rel,piece,slot)==null,"no store lies in a rest room");
                if(HouseDrawers.sheet(origin,STRAIGHT_HALL,rel,piece,slot)!=null){h.assertTrue(store==null,"a drawer with a sheet in it holds no store");continue;}
                open++;if(store!=null)stored++;if(store==HouseDrawers.Store.CHALK)chalk++;
            }
            for(var part:otherParts)h.assertTrue(HouseDrawers.store(origin,STRAIGHT_HALL,rel,part.get(0),part.get(1))==null,"only a drawer or a crate holds a store: "+part);
            for(var place:List.of(STONE_LANDING,STONE_ARCADE,STONE_BEND,THREE_VAULTS))
                h.assertTrue(HouseDrawers.store(origin,place,rel,"crate","lid")!=null,"every crate the stone halls keep holds a store: "+place);
        }
        double rate=stored/(double)open,chalks=chalk/(double)Math.max(1,stored);
        h.assertTrue(rate>.09&&rate<.16,"about one drawer in eight with no sheet in it holds a store: "+rate);
        h.assertTrue(chalks>.4&&chalks<.6,"chalk about as often as string: "+chalks);
        var stub=HouseDrawers.Store.CHALK.stack();var ball=HouseDrawers.Store.STRING.stack();
        h.assertTrue(stub.is(LabyrinthRegistry.CHALK.get())&&stub.getMaxDamage()-stub.getDamageValue()==16,"a stub of chalk has sixteen marks left in it: "+stub.getDamageValue());
        h.assertTrue(ball.is(LabyrinthRegistry.BALL_OF_STRING.get())&&ball.getCount()==1,"the string is a ball of string, one");
        h.succeed();
    }

    /**
     * A store is shown, after the part's own line, to the reader whose hand opened it, and taken crouched into the pack, once by each
     * reader; another reader at the same part takes their own. Once taken, the part shows its own line and nothing more. The stone
     * landing's crate holds one; the crossing's, written for its place, holds its own thing and no store; and somewhere along the
     * corridor a chest's drawer holds one.
     */
    @GameTest(template="empty",batch="house_drawers_stores",timeoutTicks=2400)
    public static void aStoreIsTakenOnceByEachReader(GameTestHelper h){
        var f=fixture(h);
        hold(h,f,List.of(STRAIGHT_HALL,STONE_LANDING,STONE_CROSSING),()->{
            build(f,STRAIGHT_HALL);
            for(var place:List.of(STONE_LANDING,STONE_CROSSING)){h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),place),place+": the House builds it");f.built.add(place);}
            var crossing=HouseDrawers.find(f.level(STONE_CROSSING),f.base(STONE_CROSSING).offset(-4,0,-7),"lid");
            h.assertTrue(crossing!=null&&"pedometer".equals(crossing.thing())&&crossing.store()==null,"the crossing's crate holds its own thing and no store: "+crossing);
            var crate=f.base(STONE_LANDING).offset(10,0,-9);var lid=HouseDrawers.find(f.level(STONE_LANDING),crate,"lid");
            h.assertTrue(lid!=null&&lid.thing()==null&&lid.store()!=null,"the stone landing's crate holds a store: "+lid);
            var p=reader(h,f,"store_reader",STONE_LANDING,8.5,-9.5);var q=reader(h,f,"store_other",STONE_LANDING,8.5,-10.5);
            took(h,p,q,crate,Direction.UP,1,lid);
            // What is in a crate goes with it. Dragged a cell, it holds the same store, and nothing new for a reader who took theirs.
            var landing=f.level(STONE_LANDING);
            hand(p,crate,Direction.WEST,.3,false);
            var dragged=crate.west();
            h.assertTrue(HallFurnitureBlock.is(landing.getBlockState(dragged),HallFurnitureBlock.Kind.SUPPLY_CRATE)&&landing.getBlockState(crate).isAir(),"a reader drags the crate a cell");
            var moved=HouseDrawers.find(landing,dragged,"lid");
            h.assertTrue(moved!=null&&moved.store()==lid.store(),"dragged, the crate holds the same store: "+moved);
            var item=lid.store().stack().getItem();
            for(var who:List.of(p,q)){
                int had=count(who,item);NativeTestPlayers.messages(who);
                hand(who,dragged,Direction.UP,1,true);
                var said=NativeTestPlayers.messages(who);
                h.assertTrue(count(who,item)==had&&said.contains(lid.line())&&said.stream().noneMatch(m->m.contains(lid.store().line().trim())),
                        "a reader who took theirs finds only the crate's line, wherever it is dragged: "+said);
            }
            var chest=chestWhere(f,STRAIGHT_HALL,find->find.store()!=null&&!find.sticks());
            h.assertTrue(chest!=null,"somewhere along the corridor a chest's upper drawer holds a store");
            var drawer=HouseDrawers.find(f.in,chest,"upper");double z=chest.subtract(f.base(STRAIGHT_HALL)).getZ()+.5;
            stand(f,p,STRAIGHT_HALL,.5,0,z);stand(f,q,STRAIGHT_HALL,1.5,0,z);
            took(h,p,q,chest,Direction.EAST,.75,drawer);
        });
    }
    /** One reader opens a part that holds a store, standing and then crouched, and it is theirs once; another reader takes their own. */
    private static void took(GameTestHelper h,ServerPlayer p,ServerPlayer q,BlockPos at,Direction face,double y,HouseDrawers.Find find){
        var store=find.store();var stack=store.stack();var item=stack.getItem();String offered=find.line()+store.line()+HouseDrawers.TAKE;
        int mine=count(p,item),theirs=count(q,item);NativeTestPlayers.messages(p);NativeTestPlayers.messages(q);
        hand(p,at,face,y,false);
        var said=NativeTestPlayers.messages(p);
        h.assertTrue(said.contains(offered),"the reader is shown the part's line, the store, and that it may be taken: "+said);
        h.assertTrue(NativeTestPlayers.messages(q).stream().noneMatch(m->m.contains(store.line().trim())),"what one reader finds is shown to them alone");
        h.assertTrue(count(p,item)==mine,"opened standing, nothing is taken");
        hand(p,at,face,y,true);
        h.assertTrue(count(p,item)==mine+1&&NativeTestPlayers.messages(p).contains(HouseDrawers.TAKEN),"crouched, it is taken, and the reader told so");
        h.assertTrue(p.getMainHandItem().isEmpty()&&p.getInventory().items.stream().anyMatch(s->ItemStack.isSameItemSameComponents(s,stack)),"into the pack, as it lay: "+store);
        hand(p,at,face,y,true);
        said=NativeTestPlayers.messages(p);
        h.assertTrue(count(p,item)==mine+1&&said.contains(find.line())&&!said.contains(offered),"once each: taken, the part shows its own line and nothing more: "+said);
        hand(q,at,face,y,false);
        h.assertTrue(NativeTestPlayers.messages(q).contains(offered),"the part keeps its store for the next reader");
        hand(q,at,face,y,true);
        h.assertTrue(count(q,item)==theirs+1,"who takes their own");
    }

    /**
     * A ball of string winds onto a trail spool the reader carries: sixty-four steps of trail back onto the first spool that has run
     * down, never past full, and one ball is used up. With no spool, or only a full one, the ball is kept, and the reader is told why;
     * the hand is answered either way, so a spool in the other hand is not knotted or cut in its place. It winds in the reader's own
     * world and on the House's own ground, never in a story: there the ball is kept and the spool left as it was.
     */
    @GameTest(template="empty",batch="house_drawers_ball",timeoutTicks=100)
    public static void aBallOfStringWindsOntoTheTrailSpool(GameTestHelper h){
        var f=fixture(h);var p=NativeTestPlayers.survival(h,"string_winder");f.players.add(p);
        var ball=LabyrinthRegistry.BALL_OF_STRING.get();var spool=LabyrinthRegistry.TRAIL_SPOOL.get();
        java.util.function.Supplier<InteractionResult> use=()->p.gameMode.useItem(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ball));NativeTestPlayers.messages(p);
        h.assertTrue(HouseDimensions.ownWorld(p.level()),"the reader starts in their own world");
        var answer=use.get();
        h.assertTrue(count(p,ball)==1&&NativeTestPlayers.messages(p).contains(NavigationItems.Ball.NO_SPOOL),"with no spool the ball is kept, and the reader told why");
        h.assertTrue(answer.consumesAction(),"and the hand is answered, so nothing in the other hand is used in its place: "+answer);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(spool));
        answer=use.get();
        h.assertTrue(count(p,ball)==1&&p.getOffhandItem().getDamageValue()==0&&NativeTestPlayers.messages(p).contains(NavigationItems.Ball.FULL),"a full spool takes no more, and the ball is kept");
        h.assertTrue(answer.consumesAction(),"the hand is answered, so the full spool in the other hand is not knotted in its place: "+answer);
        var worn=new ItemStack(spool);worn.setDamageValue(100);p.getInventory().setItem(10,worn);
        var later=new ItemStack(spool);later.setDamageValue(150);p.getInventory().setItem(11,later);
        use.get();
        h.assertTrue(p.getInventory().getItem(10).getDamageValue()==100-NavigationItems.Ball.WINDS&&NavigationItems.Ball.WINDS==64,"sixty-four steps of trail go back onto the first spool that has run down: "+p.getInventory().getItem(10).getDamageValue());
        h.assertTrue(p.getOffhandItem().getDamageValue()==0&&p.getInventory().getItem(11).getDamageValue()==150,"and onto no other");
        h.assertTrue(count(p,ball)==0&&p.getMainHandItem().isEmpty()&&NativeTestPlayers.messages(p).contains(NavigationItems.Ball.WOUND),"the ball is used up, and the reader told so");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ball,2));p.getInventory().getItem(10).setDamageValue(30);
        use.get();
        h.assertTrue(p.getInventory().getItem(10).getDamageValue()==0&&count(p,ball)==1,"never past full, and one ball of two is used");
        // In a story the House's string does not take: the ball is kept and the spool left as it is.
        var story=f.base(GOATMAN);p.teleportTo(f.level(GOATMAN),story.getX()+.5,story.getY(),story.getZ()-4.5,0,0);
        p.getInventory().getItem(10).setDamageValue(80);NativeTestPlayers.messages(p);
        answer=use.get();
        h.assertTrue(!HouseGround.stands(p)&&!HouseDimensions.ownWorld(p.level()),"the reader stands in a story");
        h.assertTrue(count(p,ball)==1&&p.getInventory().getItem(10).getDamageValue()==80&&NativeTestPlayers.messages(p).contains(NavigationItems.Ball.NOT_HERE)&&answer.consumesAction(),
                "in a story the string will not wind: the ball is kept, the spool left as it was, and the reader told so");
        var hall=f.base(STRAIGHT_HALL);p.teleportTo(f.in,hall.getX()+.5,hall.getY(),hall.getZ()-4.5,0,0);
        use.get();
        h.assertTrue(HouseGround.stands(p)&&count(p,ball)==0&&p.getInventory().getItem(10).getDamageValue()==16,"on the House's own ground it winds, as in the reader's own world");
        h.succeed();
    }
}
