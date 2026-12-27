package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.labyrinth.DomesticChairs;
import io.github.knaitoe.theoldesthouse.labyrinth.DomesticRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.HallChanges;
import io.github.knaitoe.theoldesthouse.labyrinth.HallFaceBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.HallSheetBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseDrawers;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseHands;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseSets;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthBuilder;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHalls;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 0.4.824, House hands (design 7.3): the halls' own pieces. Every place with a plan is built as the House builds it
 * ({@link LabyrinthBuilder#buildOne}), so its pieces go in as they will in a new world, and then the place is held to the content
 * design's rules ({@link HouseSets#problems}): each piece stands where it was planned, on the walked floor, against a wall, four
 * cells from every door, off the entry's way in, clear of what other systems keep, with room before it, a high shelf with something
 * to stand on near it, and nothing cut off.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers") @PrefixGameTestTemplate(false)
public final class HouseSetsTests {
    private HouseSetsTests(){}
    private static LiteraryTests.Fixture open;
    private static void close(){if(open!=null){open.close();open=null;}}

    /** Builds each place in turn as the House does, waits until it is resident, reads it, and goes on to the next. */
    static void each(GameTestHelper h,LiteraryTests.Fixture f,List<LabyrinthPlace> places,int i,Consumer<LabyrinthPlace> read,Runnable done){
        if(i==places.size()){done.run();return;}
        var place=places.get(i);
        h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),place),place+": the House builds it");f.built.add(place);
        f.chunks.hold(f.level(place),HallChanges.area(f.base(place),place).inflate(2));
        GroupSweepTests.until(h,f.chunks::ready,2400,()->place+" is resident",()->{read.accept(place);h.runAfterDelay(1,()->each(h,f,places,i+1,read,done));});
    }

    static final List<LabyrinthPlace> HALLS=List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.STRAIGHT_HALL,LabyrinthPlace.BENT_HALL,LabyrinthPlace.CROSS_HALL,
        LabyrinthPlace.ALCOVE_HALL,LabyrinthPlace.OFFSET_HALL,LabyrinthPlace.SERVICE_LANDING,LabyrinthPlace.JOGGED_HALL,LabyrinthPlace.FORKED_HALL,
        LabyrinthPlace.PILLAR_HALL,LabyrinthPlace.ZIGZAG_HALL,LabyrinthPlace.VAULTED_HALL,LabyrinthPlace.CRUMBLED_HALL,LabyrinthPlace.STONE_LANDING,
        LabyrinthPlace.STONE_ARCADE,LabyrinthPlace.STONE_GALLERY,LabyrinthPlace.STONE_CROSSING,LabyrinthPlace.STONE_BEND,LabyrinthPlace.STONE_DESCENT,
        LabyrinthPlace.CISTERN_HALL,LabyrinthPlace.STACKS_HALL,LabyrinthPlace.PARALLEL_PASSAGE,LabyrinthPlace.BACK_STAIR,LabyrinthPlace.CROSSED_GALLERIES,
        LabyrinthPlace.THREE_VAULTS,LabyrinthPlace.DIVIDING_WALL,LabyrinthPlace.LOW_LINTELS);

    /**
     * Every planned place, built as the House builds it: its pieces stand where they were planned and keep every rule; every part of
     * every piece holds something, no two parts in one place hold the same, and the six things the halls' pieces keep lie in one part
     * each in the world.
     */
    @GameTest(template="empty",batch="house_sets_rules",timeoutTicks=24000)
    public static void everyHallsPiecesKeepTheRules(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;var wrong=new ArrayList<String>();var things=new HashSet<String>();
        each(h,f,new ArrayList<>(HouseSets.places()),0,place->{
            var l=f.level(place);var b=f.base(place);
            for(var w:HouseSets.problems(l,b,place))wrong.add(place.id()+": "+w);
            var lines=new HashSet<String>();
            for(var q:HouseSets.plan(place))for(var at:q.kind().tall()?List.of(b.offset(q.rel()),b.offset(q.rel()).above()):List.of(b.offset(q.rel()))){
                var s=l.getBlockState(at);var piece=HouseDrawers.piece(s);if(piece==null)continue;
                for(var slot:HouseDrawers.slots(piece,s)){
                    var find=HouseDrawers.find(l,at,slot);
                    if(find==null||find.line().isBlank()){wrong.add(place.id()+": "+q+", "+slot+", holds nothing");continue;}
                    if(!lines.add(find.line()))wrong.add(place.id()+": two parts hold the same: "+find.line());
                    if(find.thing()!=null&&!things.add(find.thing()))wrong.add("the "+find.thing()+" lies in two places");
                }
            }
        },()->{
            h.assertTrue(wrong.isEmpty(),"the halls' pieces keep every rule: "+String.join("; ",wrong));
            h.assertTrue(things.equals(Set.of("thimble","shoehorn","lamp_pull","piton","pedometer","lens_cap")),"six things lie in the halls' pieces, one part each: "+things);
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_rules") public static void rulesDone(ServerLevel l){close();}

    private static void stand(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place,double x,double y,double z){
        var b=f.base(place);p.teleportTo(f.level(place),b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);
        p.setPose(Pose.STANDING);
    }
    /** A bare right hand on a face of a piece at the given height, through the real use path. */
    private static void hand(ServerPlayer p,BlockPos at,Direction face,double y,boolean crouched){
        p.setShiftKeyDown(crouched);
        var hit=face==Direction.UP?Vec3.atBottomCenterOf(at).add(0,1,0):face==Direction.DOWN?Vec3.atBottomCenterOf(at)
            :Vec3.atBottomCenterOf(at).add(face.getStepX()*.5,y,face.getStepZ()*.5);
        p.gameMode.useItemOn(p,p.serverLevel(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(hit,face,at,false));
        p.setShiftKeyDown(false);
    }
    private static int count(ServerPlayer p,String thing){
        var item=DomesticRegistry.find(thing);int n=0;
        for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(s.is(item))n+=s.getCount();}
        return n;
    }

    /**
     * The pieces under a hand, in four halls as the House builds them. The hat shelf is out of reach from the floor and the coats'
     * pockets are not; the bench comes a cell toward a standing hand, turns under a crouched high grip, and is sat on. The hall table's
     * drawer holds the thimble, taken crouched, once; a standing hand at its side is told it does not move, and that there is room
     * under it (told on its own, after the bench's weight); a crouched hand on its apron there puts the reader under it, and from
     * there its underside answers. The loose stone comes out a hand's width, gives up the piton, and goes home under a crouched hand.
     * The cistern's chain comes up a pull at a time, and stops at its end.
     */
    @GameTest(template="empty",batch="house_sets_hands",timeoutTicks=6000)
    public static void hallPiecesAnswerAHand(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;
        var places=List.of(LabyrinthPlace.ALCOVE_HALL,LabyrinthPlace.PILLAR_HALL,LabyrinthPlace.STONE_DESCENT,LabyrinthPlace.CISTERN_HALL);
        each(h,f,places,0,place->{},()->{
            var p=NativeTestPlayers.survival(h,"hall_hands");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            // The arrivals in the alcove hall: the coats, and the bench two cells from them.
            var alcove=f.base(LabyrinthPlace.ALCOVE_HALL);var l=f.level(LabyrinthPlace.ALCOVE_HALL);
            var hooks=alcove.offset(4,1,-17);var bench=alcove.offset(4,0,-19);
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(hooks),Kind.COAT_HOOKS)&&HallFurnitureBlock.is(l.getBlockState(bench),Kind.SHOE_BENCH),"the alcove hall's coats and bench stand where they were planned");
            stand(f,p,LabyrinthPlace.ALCOVE_HALL,3.5,0,-16.5);NativeTestPlayers.messages(p);
            hand(p,hooks,Direction.WEST,.8,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(HouseDrawers.HIGH),"from the floor the hat shelf is out of reach");
            hand(p,hooks,Direction.WEST,.3,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(HouseDrawers.find(l,hooks,"pocket").line()),"a coat's pocket answers a hand at its height");
            stand(f,p,LabyrinthPlace.ALCOVE_HALL,4.5,0,-16.5);NativeTestPlayers.messages(p);
            hand(p,bench,Direction.NORTH,.3,false);
            var moved=bench.south();
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(moved),Kind.SHOE_BENCH)&&l.getBlockState(bench).isAir(),"a standing hand on the bench's end brings it a cell toward the reader");
            h.assertTrue(NativeTestPlayers.messages(p).contains(DomesticChairs.HEAVY),"the first piece a hand moves is told once: "+DomesticChairs.HEAVY);
            hand(p,moved,Direction.NORTH,.45,true);
            h.assertTrue(l.getBlockState(moved).getValue(HallFurnitureBlock.FACING)==Direction.NORTH,"a crouched high grip turns it a quarter where it stands");
            h.assertTrue(HouseSitting.sit(p,moved)&&p.isPassenger(),"the bench is sat on");
            p.stopRiding();
            // The hall table in the pillar hall: its drawer, the space under it, and its ends.
            var pillar=f.base(LabyrinthPlace.PILLAR_HALL);var table=pillar.offset(-2,0,-12);var pl=f.level(LabyrinthPlace.PILLAR_HALL);
            stand(f,p,LabyrinthPlace.PILLAR_HALL,-.5,0,-11.5);NativeTestPlayers.messages(p);
            hand(p,table,Direction.EAST,.75,false);
            h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(m->m.startsWith("A thimble with a dent")&&m.endsWith(HouseDrawers.TAKE)),"the hall table's drawer holds the thimble");
            hand(p,table,Direction.EAST,.75,true);
            h.assertTrue(count(p,"thimble")==1&&NativeTestPlayers.messages(p).contains(HouseDrawers.TAKEN),"a crouched hand takes it");
            hand(p,table,Direction.EAST,.75,true);
            h.assertTrue(count(p,"thimble")==1&&NativeTestPlayers.messages(p).contains(HouseDrawers.EMPTIED),"once");
            stand(f,p,LabyrinthPlace.PILLAR_HALL,-1.5,0,-12.5);NativeTestPlayers.messages(p);
            hand(p,table,Direction.NORTH,.8,false);
            var told=NativeTestPlayers.messages(p);
            h.assertTrue(told.contains(DomesticChairs.STAYS)&&HallFurnitureBlock.is(pl.getBlockState(table),Kind.HALL_TABLE),"the hall table does not move for one pair of hands");
            h.assertTrue(told.contains(DomesticChairs.UNDER),"and the room under it is told, though the bench's weight was told first: "+told);
            // A crouched hand where a hand lands at its side: on the apron under its top, from the square beside it.
            hand(p,table,Direction.NORTH,.8,true);
            h.assertTrue(p.getPose()==Pose.SWIMMING&&p.blockPosition().equals(table),"a crouched hand on the apron at the table's side puts the reader under it");
            NativeTestPlayers.messages(p);
            hand(p,table,Direction.DOWN,0,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(HouseDrawers.find(pl,table,"under").line()),"from under it, its underside answers");
            // The first loose stone at the foot of the stone descent.
            var descent=f.base(LabyrinthPlace.STONE_DESCENT);var stone=descent.offset(3,-3,-21);var dl=f.level(LabyrinthPlace.STONE_DESCENT);
            stand(f,p,LabyrinthPlace.STONE_DESCENT,2.5,-4,-20.5);NativeTestPlayers.messages(p);
            hand(p,stone,Direction.WEST,.5,false);
            h.assertTrue(HallFurnitureBlock.is(dl.getBlockState(stone),Kind.LOOSE_STONE_DRAWN),"a hand draws the loose stone out");
            h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(m->m.startsWith("The stone comes out a hand's width. Behind it, a piton")),"behind it, the piton");
            hand(p,stone,Direction.WEST,.5,true);
            h.assertTrue(count(p,"piton")==1,"a crouched hand takes the piton");
            hand(p,stone,Direction.WEST,.5,true);
            h.assertTrue(HallFurnitureBlock.is(dl.getBlockState(stone),Kind.LOOSE_STONE)&&count(p,"piton")==1,"and then pushes the stone home");
            var other=descent.offset(-3,-3,-27);
            h.assertTrue(!HouseDrawers.find(dl,other,"behind").line().contains("piton"),"the other loose stone holds something else");
            // The cistern's chain.
            var chain=f.base(LabyrinthPlace.CISTERN_HALL).offset(-1,0,-13);
            stand(f,p,LabyrinthPlace.CISTERN_HALL,.5,0,-12.5);NativeTestPlayers.messages(p);
            for(int i=0;i<4;i++){
                hand(p,chain,Direction.UP,0,false);
                var said=NativeTestPlayers.messages(p);var want=HouseDrawers.CHAIN.get(Math.min(i,HouseDrawers.CHAIN.size()-1));
                h.assertTrue(said.contains(want),"pull "+(i+1)+" of the chain: "+want+" (said "+said+")");
            }
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_hands") public static void handsDone(ServerLevel l){close();}

    /**
     * Coats with a hat shelf hang only where a reader has something to stand on to reach it (the rules test holds every shelf to
     * that). In the three halls with nothing to stand on, the coats hang from a plain peg rail: no higher than its pegs, nothing on it
     * to search but the pockets, and a hand anywhere on it finds one.
     */
    @GameTest(template="empty",batch="house_sets_rail",timeoutTicks=12000)
    public static void whereThereIsNothingToStandOnTheCoatsHangFromAPlainRail(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;var wrong=new ArrayList<String>();
        var bare=List.of(LabyrinthPlace.BENT_HALL,LabyrinthPlace.FORKED_HALL,LabyrinthPlace.LOW_LINTELS);
        each(h,f,bare,0,place->{
            var l=f.level(place);var b=f.base(place);int coats=0;
            for(var q:HouseSets.plan(place)){var at=b.offset(q.rel());var s=l.getBlockState(at);
                if(q.kind().standOn()>0)wrong.add(place.id()+": there is something to stand on, "+q.kind());
                if(!"hooks".equals(HouseDrawers.piece(s)))continue;coats++;
                double top=s.getShape(l,at).max(Direction.Axis.Y);
                if(top>11/16.+1e-6)wrong.add(place.id()+": its coats reach "+Math.round(top*16)+" sixteenths up, as high as a hat shelf");
                if(HouseDrawers.slots("hooks",s).contains("shelf"))wrong.add(place.id()+": its coats have a shelf to search");
            }
            if(coats!=1)wrong.add(place.id()+": "+coats+" sets of coats");
        },()->{
            h.assertTrue(wrong.isEmpty(),"where there is nothing to stand on, the coats hang from a rail with no shelf: "+String.join("; ",wrong));
            var p=NativeTestPlayers.survival(h,"hall_rail");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            var l=f.level(LabyrinthPlace.BENT_HALL);var rail=f.base(LabyrinthPlace.BENT_HALL).offset(1,1,-19);
            stand(f,p,LabyrinthPlace.BENT_HALL,.5,0,-18.5);NativeTestPlayers.messages(p);
            hand(p,rail,Direction.WEST,.6,false);
            var said=NativeTestPlayers.messages(p);
            h.assertTrue(said.contains(HouseDrawers.find(l,rail,"pocket").line()),"at the top of the rail a hand finds a pocket: "+said);
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_rail") public static void railDone(ServerLevel l){close();}

    /** A part answers where it is drawn: the umbrella stand's mouth is reached by aiming at it, from the floor beside it, and the stand stays where it is. */
    @GameTest(template="empty",batch="house_sets_drawn",timeoutTicks=6000)
    public static void theUmbrellaStandsMouthAnswersWhereItIsDrawn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;
        each(h,f,List.of(LabyrinthPlace.ALCOVE_HALL),0,place->{},()->{
            var p=NativeTestPlayers.survival(h,"hall_drawn");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            // The alcove hall's umbrella stand, its mouth twelve sixteenths up and the umbrellas standing out of it.
            var alcove=f.base(LabyrinthPlace.ALCOVE_HALL);var l=f.level(LabyrinthPlace.ALCOVE_HALL);var stand=alcove.offset(4,0,-14);
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(stand),Kind.UMBRELLA_STAND)&&l.getBlockState(stand).getValue(HallFurnitureBlock.FACING)==Direction.WEST,"the alcove hall's umbrella stand stands where it was planned, facing west");
            stand(f,p,LabyrinthPlace.ALCOVE_HALL,3.5,0,-13.5);NativeTestPlayers.messages(p);
            hand(p,stand,Direction.WEST,.85,false);
            var said=NativeTestPlayers.messages(p);
            h.assertTrue(said.contains(HouseDrawers.find(l,stand,"stand").line())&&HallFurnitureBlock.is(l.getBlockState(stand),Kind.UMBRELLA_STAND),"a hand aimed at the stand's mouth reaches into it: "+said);
            hand(p,stand,Direction.WEST,.3,true);
            h.assertTrue(NativeTestPlayers.messages(p).stream().noneMatch(m->m.equals(HouseDrawers.find(l,stand,"stand").line())),"low on its side it is only the stand");
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_drawn") public static void drawnDone(ServerLevel l){close();}

    /** A part answers where it is drawn: the pack's pocket is drawn on its flank, low, and answers there; its flap is on its front, high. */
    @GameTest(template="empty",batch="house_sets_pack",timeoutTicks=6000)
    public static void thePacksPocketAnswersOnItsFlank(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;
        each(h,f,List.of(LabyrinthPlace.STONE_GALLERY),0,place->{},()->{
            var p=NativeTestPlayers.survival(h,"hall_pack");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            // The stone gallery's pack, facing west: its pocket on its north flank.
            var gallery=f.base(LabyrinthPlace.STONE_GALLERY);var gl=f.level(LabyrinthPlace.STONE_GALLERY);var pack=gallery.offset(3,0,-31);
            var ps=gl.getBlockState(pack);
            h.assertTrue(HallFurnitureBlock.is(ps,Kind.PACK_FRAME)&&ps.getValue(HallFurnitureBlock.FACING)==Direction.WEST,"the stone gallery's pack stands where it was planned, facing west");
            var flank=pack.north();
            h.assertTrue(gl.getBlockState(flank).getCollisionShape(gl,flank).isEmpty()&&gl.getBlockState(flank.above()).getCollisionShape(gl,flank.above()).isEmpty(),"the floor beside its pocket is open");
            stand(f,p,LabyrinthPlace.STONE_GALLERY,3.5,0,-31.5);NativeTestPlayers.messages(p);
            hand(p,pack,Direction.NORTH,.3,false);
            var said=NativeTestPlayers.messages(p);
            h.assertTrue(said.stream().anyMatch(m->m.startsWith(HouseDrawers.find(gl,pack,"pocket").line()))&&HallFurnitureBlock.is(gl.getBlockState(pack),Kind.PACK_FRAME),"a hand on the pocket drawn on its flank opens it: "+said);
            hand(p,pack,Direction.NORTH,.3,true);
            h.assertTrue(count(p,"lens_cap")==1&&HallFurnitureBlock.is(gl.getBlockState(pack),Kind.PACK_FRAME),"and a crouched hand there takes what is in it, the pack staying where it is");
            stand(f,p,LabyrinthPlace.STONE_GALLERY,1.5,0,-30.5);NativeTestPlayers.messages(p);
            hand(p,pack,Direction.WEST,.75,false);
            said=NativeTestPlayers.messages(p);
            h.assertTrue(said.stream().anyMatch(m->m.startsWith(HouseDrawers.find(gl,pack,"flap").line())),"its flap answers on its front, high: "+said);
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_pack") public static void packDone(ServerLevel l){close();}

    /**
     * The stone gallery's slab takes a crouched reader from its open ends: a hand on an end, at its top as well as low, or on its top
     * from the square at its end. A standing hand on its top does nothing of the kind. From under it, its underside answers.
     */
    @GameTest(template="empty",batch="house_sets_slab",timeoutTicks=3000)
    public static void theGallerySlabTakesACrouchedReaderFromItsEnds(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;var place=LabyrinthPlace.STONE_GALLERY;
        each(h,f,List.of(place),0,q->{},()->{
            var l=f.level(place);var slab=f.base(place).offset(-3,0,-8);
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(slab),Kind.SLAB)&&l.getBlockState(slab).getValue(HallFurnitureBlock.FACING).getAxis()==Direction.Axis.X,"the stone gallery's slab stands where it was planned, open east and west");
            var p=NativeTestPlayers.survival(h,"hall_slab");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            stand(f,p,place,-1.5,0,-7.5);
            hand(p,slab,Direction.EAST,.95,true);
            h.assertTrue(p.getPose()==Pose.SWIMMING&&p.blockPosition().equals(slab),"a crouched hand on the slab's end, at its top, puts the reader under it");
            NativeTestPlayers.messages(p);
            hand(p,slab,Direction.DOWN,0,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(HouseDrawers.find(l,slab,"under").line()),"from under it, its underside answers");
            stand(f,p,place,-1.5,0,-7.5);
            hand(p,slab,Direction.UP,0,false);
            h.assertTrue(p.getPose()==Pose.STANDING&&!p.blockPosition().equals(slab),"a standing hand on its top does nothing of the kind");
            hand(p,slab,Direction.UP,0,true);
            h.assertTrue(p.getPose()==Pose.SWIMMING&&p.blockPosition().equals(slab),"crouched at its end, a hand on its top puts the reader under it");
            stand(f,p,place,-1.5,0,-7.5);
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_slab") public static void slabDone(ServerLevel l){close();}

    /**
     * A place's pieces go in once, for good. The alcove hall built as the House builds it, its bench dragged a cell by a reader: the
     * pass that dresses older worlds' places does not run there, and no second bench stands where the first was planned. A place that
     * was never dressed, as in a world built before the pieces, is dressed by that pass, once.
     */
    @GameTest(template="empty",batch="house_sets_settle",timeoutTicks=3000)
    public static void aPieceMovedIsNeverPutBackBesideItself(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;var place=LabyrinthPlace.ALCOVE_HALL;
        each(h,f,List.of(place),0,q->{},()->{
            var l=f.level(place);var b=f.base(place);var bench=b.offset(4,0,-19);var moved=bench.south();
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(bench),Kind.SHOE_BENCH)&&benches(l,b,place)==1,"the alcove hall's bench stands where it was planned");
            var p=NativeTestPlayers.survival(h,"hall_settle");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            stand(f,p,place,4.5,0,-16.5);
            hand(p,bench,Direction.NORTH,.3,false);
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(moved),Kind.SHOE_BENCH)&&l.getBlockState(bench).isAir(),"a reader drags it a cell");
            h.assertFalse(HouseSets.settleOne(l,b,place),"the builder put this place's pieces in, so the pass for older worlds does not run here");
            h.assertTrue(l.getBlockState(bench).isAir()&&benches(l,b,place)==1,"and no second bench stands where the first was planned");
            // A place never dressed: its pieces gone and its mark with them.
            l.setBlock(moved,Blocks.AIR.defaultBlockState(),3);
            for(var q:HouseSets.plan(place)){if(q.kind()==Kind.LOOSE_STONE)continue;var at=b.offset(q.rel());
                l.setBlock(at,Blocks.AIR.defaultBlockState(),3);if(q.kind().tall())l.setBlock(at.above(),Blocks.AIR.defaultBlockState(),3);}
            var d=f.data();var state=d.state(HouseSets.STATE);state.remove(place.id());d.setState(HouseSets.STATE,state);
            h.assertTrue(HouseSets.settleOne(l,b,place)&&HallFurnitureBlock.is(l.getBlockState(bench),Kind.SHOE_BENCH)&&benches(l,b,place)==1,"a place never dressed is dressed by the pass");
            h.assertFalse(HouseSets.settleOne(l,b,place),"once");
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_settle") public static void settleDone(ServerLevel l){close();}
    private static int benches(ServerLevel l,BlockPos b,LabyrinthPlace place){
        var r=place.room();int n=0;
        for(var at:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ())))if(HallFurnitureBlock.is(l.getBlockState(at),Kind.SHOE_BENCH))n++;
        return n;
    }

    /**
     * The themed halls' own hands (content lines 51, 52, 58 and 59), each reader in turn. The stone crossing's dry fountain answers a
     * bare hand once in full and then shortly. A laundry basket answers a standing hand with its folded sheets, as before, and a
     * crouched hand with what is at its bottom. In the stacks the upper rows are bound from the floor; from the library steps they
     * give up their two lines in turn, and the rows below stay bound. A second reader is told each from the start.
     */
    @GameTest(template="empty",batch="house_sets_themed",timeoutTicks=6000)
    public static void theThemedHallsAnswerAHand(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;
        var places=List.of(LabyrinthPlace.STONE_CROSSING,LabyrinthPlace.LAUNDRY_HALL,LabyrinthPlace.STACKS_HALL);
        each(h,f,places,0,place->{},()->{
            var p=NativeTestPlayers.survival(h,"themed_hands");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            var q=NativeTestPlayers.survival(h,"themed_other");f.players.add(q);q.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            // The dry fountain in the stone crossing.
            String dry="Dry. In the dust at the bottom, the marks of fingers that felt around in here before yours.";
            var fountain=f.base(LabyrinthPlace.STONE_CROSSING).offset(0,0,-13);var cl=f.level(LabyrinthPlace.STONE_CROSSING);
            h.assertTrue(cl.getBlockState(fountain).is(net.minecraft.world.level.block.Blocks.CAULDRON),"the crossing's dry fountain stands where it is built");
            stand(f,p,LabyrinthPlace.STONE_CROSSING,.5,0,-9.5);NativeTestPlayers.messages(p);
            hand(p,fountain,Direction.UP,0,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(dry),"a bare hand in the dry fountain: "+dry);
            hand(p,fountain,Direction.UP,0,false);
            var again=NativeTestPlayers.messages(p);
            h.assertTrue(again.contains(HouseDrawers.DRY_AGAIN)&&!again.contains(dry),"the second time, shortly: "+again);
            stand(f,q,LabyrinthPlace.STONE_CROSSING,1.5,0,-9.5);NativeTestPlayers.messages(q);
            hand(q,fountain,Direction.UP,0,false);
            h.assertTrue(NativeTestPlayers.messages(q).contains(dry),"another reader is told it in full");
            // A basket of washing in the laundry corridor.
            String bottom="Under the sheets, at the bottom: one sock, and inside it a second sock, and inside that something small and hard. You leave it.";
            var basket=f.base(LabyrinthPlace.LAUNDRY_HALL).offset(OrdinaryHalls.BASKETS.get(0));
            stand(f,p,LabyrinthPlace.LAUNDRY_HALL,.5,0,-2.5);NativeTestPlayers.messages(p);
            hand(p,basket,Direction.WEST,.4,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(OrdinaryHalls.FOLDED.get(0)),"a standing hand finds the folded sheets");
            hand(p,basket,Direction.WEST,.4,true);
            h.assertTrue(NativeTestPlayers.messages(p).contains(bottom),"a crouched hand goes to the bottom: "+bottom);
            hand(p,basket,Direction.WEST,.4,true);
            h.assertTrue(NativeTestPlayers.messages(p).contains(OrdinaryHalls.BOTTOM.get(1)),"and again, shortly");
            hand(p,basket,Direction.WEST,.4,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(OrdinaryHalls.FOLDED.get(1)),"standing again, the folded sheets go on in turn");
            // Its copy off the House's own ground (in the strip, which the House copies over on every arrival) answers a crouched
            // hand only as a basket always has, and spends nothing a reader finds at the bottom of the real one.
            var ll=f.level(LabyrinthPlace.LAUNDRY_HALL);var copy=f.base(LabyrinthPlace.LAUNDRY_HALL).offset(0,0,3);
            h.assertTrue(HouseHands.plain(ll,copy)==null,"the laundry's strip is not the House's plain ground");
            ll.setBlock(copy.below(),Blocks.STONE.defaultBlockState(),3);ll.setBlock(copy,ll.getBlockState(basket),3);
            stand(f,q,LabyrinthPlace.LAUNDRY_HALL,1.5,0,3.5);NativeTestPlayers.messages(q);
            h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.HouseGround.stands(q),"a reader in the strip stands on the House's own ground");
            hand(q,copy,Direction.EAST,.4,true);
            var strip=NativeTestPlayers.messages(q);
            h.assertTrue(strip.contains(OrdinaryHalls.FOLDED.get(0))&&!strip.contains(bottom),"a crouched hand on the copy finds only the folded sheets: "+strip);
            ll.setBlock(copy,Blocks.AIR.defaultBlockState(),3);
            stand(f,q,LabyrinthPlace.LAUNDRY_HALL,.5,0,-2.5);NativeTestPlayers.messages(q);
            hand(q,basket,Direction.WEST,.4,true);
            h.assertTrue(NativeTestPlayers.messages(q).contains(bottom),"and at the real basket the bottom is told in full");
            // The stacks' upper rows, from the library steps.
            var stacks=f.base(LabyrinthPlace.STACKS_HALL);var sl=f.level(LabyrinthPlace.STACKS_HALL);var steps=stacks.offset(3,0,-13);
            h.assertTrue(HallFurnitureBlock.is(sl.getBlockState(steps),Kind.LIBRARY_STEPS),"the library steps stand where they were planned");
            BlockPos shelf=null;Direction face=null;
            for(var d:Direction.Plane.HORIZONTAL){var s=sl.getBlockState(steps.relative(d).above(2));if(HallFaceBlock.is(s,HallFaceBlock.Kind.SHELF)||HallFaceBlock.is(s,HallFaceBlock.Kind.SHELF_B)){shelf=steps.relative(d).above(2);face=d.getOpposite();break;}}
            h.assertTrue(shelf!=null,"the steps stand against a shelf");
            stand(f,p,LabyrinthPlace.STACKS_HALL,3.5,0,-12.5);NativeTestPlayers.messages(p);
            hand(p,shelf,face,.5,false);
            var floor=NativeTestPlayers.messages(p);
            h.assertTrue(floor.stream().anyMatch(OrdinaryHalls.BOUND::contains)&&floor.stream().noneMatch(OrdinaryHalls.UPPER::contains),"from the floor the upper rows are bound: "+floor);
            stand(f,p,LabyrinthPlace.STACKS_HALL,3.5,.75,-12.5);NativeTestPlayers.messages(p);
            String carved="Up here the books are shelved spine in. You pull one. It is carved from a single block of wood, pages and all.";
            String dome="Behind the top row, lying flat: a dome of glass for reading small print. Under it the grain of the shelf is very large.";
            hand(p,shelf,face,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(carved),"from the steps an upper row: "+carved);
            hand(p,shelf.above(),face,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(dome),"and then: "+dome);
            hand(p,shelf.below(),face,.5,false);
            var low=NativeTestPlayers.messages(p);
            h.assertTrue(low.stream().anyMatch(OrdinaryHalls.BOUND::contains),"the rows below stay bound, even from the steps: "+low);
            stand(f,q,LabyrinthPlace.STACKS_HALL,3.5,.75,-12.5);NativeTestPlayers.messages(q);
            hand(q,shelf,face,.5,false);
            h.assertTrue(NativeTestPlayers.messages(q).contains(carved),"another reader on the steps is told the first line");
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_themed") public static void themedDone(ServerLevel l){close();}

    /**
     * 0.4.824 (content lines 53, 54 and 60): the overalls on the laundry's fifth line, the stool kept to reach the lines, and the gap
     * in the stacks, each reader in turn. The overalls hang with their back to the way in. A hand goes into a pocket at the hips from
     * either side; from the back, the bib pocket over the line is out of reach from the floor and in reach from the stool, which is
     * dragged like any light piece; from the front the bib pocket is in reach. The two ways in to the bib pocket find the same things.
     * Nothing comes away. A copy of the overalls off the House's own ground has no pockets a hand goes into. The gap in the stacks
     * answers a hand on its own face, and the shelf below it stays bound. A second reader is told each from the start.
     */
    @GameTest(template="empty",batch="house_sets_pockets",timeoutTicks=6000)
    public static void theOverallsTheStoolAndTheGapAnswerAHand(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);open=f;
        each(h,f,List.of(LabyrinthPlace.LAUNDRY_HALL,LabyrinthPlace.STACKS_HALL),0,place->{},()->{
            var p=NativeTestPlayers.survival(h,"pockets_one");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            var q=NativeTestPlayers.survival(h,"pockets_two");f.players.add(q);q.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            var laundry=f.base(LabyrinthPlace.LAUNDRY_HALL);var ll=f.level(LabyrinthPlace.LAUNDRY_HALL);
            var hip=laundry.offset(OrdinaryHalls.OVERALLS);var bib=hip.above();
            h.assertTrue(OrdinaryHalls.OVERALLS.getZ()==OrdinaryHalls.LINES[4],"the overalls hang on the fifth line, not on a full one");
            for(var at:List.of(hip,bib)){var s=ll.getBlockState(at);
                h.assertTrue(HallSheetBlock.is(s)&&s.getValue(HallSheetBlock.KIND)==HallSheetBlock.Kind.OVERALLS,"the overalls hang on the line: "+s);
                h.assertTrue(!s.getShape(ll,at).isEmpty()&&s.getCollisionShape(ll,at).isEmpty(),"a hand lands on them, and a body walks through them");}
            var beside=hip.east();
            h.assertTrue(HallSheetBlock.is(ll.getBlockState(beside))&&ll.getBlockState(beside).getShape(ll,beside).isEmpty(),"the sheet beside them has no outline, as before");
            // From the back, on the floor: a pocket at the hips, then the bib pocket out of reach.
            String damp="A pocket, still damp. A clothespin, split along the grain. It went through the wash holding nothing.";
            String far="From up here you can reach the far pocket. A tissue, washed into one hard pellet, and a coin with no face left on it.";
            stand(f,p,LabyrinthPlace.LAUNDRY_HALL,-1.5,0,OrdinaryHalls.LINES[4]+1.5);NativeTestPlayers.messages(p);
            hand(p,hip,Direction.SOUTH,.6,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(damp),"a hand in a pocket at the hips: "+damp);
            hand(p,hip,Direction.SOUTH,.6,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(OrdinaryHalls.NEAR_POCKET.get(1)),"and again, shortly");
            hand(p,bib,Direction.SOUTH,.5,false);
            var reach=NativeTestPlayers.messages(p);
            h.assertTrue(reach.contains(HouseDrawers.HIGH)&&!reach.contains(far),"from the floor the far pocket is out of reach: "+reach);
            // The stool, dragged like any light piece, and stood on.
            var stool=laundry.offset(OrdinaryHalls.STOOL);
            h.assertTrue(OrdinaryHallBlock.is(ll.getBlockState(stool),OrdinaryHallBlock.Kind.STOOL),"the stool stands in the bay before the overalls' line");
            int cells=stool.getZ()-hip.getZ();
            h.assertTrue(cells>=2&&cells<=6,"two to six cells from the line, never next to it: "+cells);
            stand(f,p,LabyrinthPlace.LAUNDRY_HALL,OrdinaryHalls.STOOL.getX()+.5,0,OrdinaryHalls.STOOL.getZ()+1.5);NativeTestPlayers.messages(p);
            hand(p,stool,Direction.SOUTH,.2,true);
            h.assertTrue(OrdinaryHallBlock.is(ll.getBlockState(stool.north()),OrdinaryHallBlock.Kind.STOOL)&&ll.getBlockState(stool).isAir(),"a crouched hand low on the stool pushes it a cell toward the line");
            h.assertTrue(NativeTestPlayers.messages(p).contains(DomesticChairs.LIGHT),"and the reader is told it is light enough to drag");
            stand(f,p,LabyrinthPlace.LAUNDRY_HALL,OrdinaryHalls.STOOL.getX()+.5,11/16.,OrdinaryHalls.STOOL.getZ()-.5);NativeTestPlayers.messages(p);
            hand(p,bib,Direction.SOUTH,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(far),"from the stool, over the line: "+far);
            hand(p,bib,Direction.SOUTH,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(OrdinaryHalls.FAR_POCKET.get(1)),"and again, shortly");
            h.assertTrue(p.getInventory().isEmpty(),"nothing comes away");
            // From the front: the bib pocket is in reach, and holds the same.
            String front="The bib pocket. A tissue, washed into one hard pellet, and a coin with no face left on it.";
            stand(f,q,LabyrinthPlace.LAUNDRY_HALL,-1.5,0,OrdinaryHalls.LINES[4]-.5);NativeTestPlayers.messages(q);
            hand(q,bib,Direction.NORTH,.5,false);
            h.assertTrue(NativeTestPlayers.messages(q).contains(front),"from the front, the bib pocket: "+front);
            hand(q,hip,Direction.NORTH,.6,false);
            h.assertTrue(NativeTestPlayers.messages(q).contains(damp),"another reader is told the pocket at the hips from the start");
            stand(f,p,LabyrinthPlace.LAUNDRY_HALL,-1.5,0,OrdinaryHalls.LINES[4]-.5);NativeTestPlayers.messages(p);
            hand(p,bib,Direction.NORTH,.5,false);
            var known=NativeTestPlayers.messages(p);
            h.assertTrue(known.contains(OrdinaryHalls.BIB_POCKET.get(1))&&!known.contains(front),"a reader who reached it over the line already knows what is in it: "+known);
            // A copy off the House's own ground, in the strip the House copies over on every arrival, has nothing a hand goes into.
            var copy=laundry.offset(0,0,3);
            h.assertTrue(HouseHands.plain(ll,copy)==null,"the laundry's strip is not the House's plain ground");
            ll.setBlock(copy.below(),Blocks.STONE.defaultBlockState(),3);ll.setBlock(copy,ll.getBlockState(hip),3);
            stand(f,q,LabyrinthPlace.LAUNDRY_HALL,1.5,0,3.5);NativeTestPlayers.messages(q);
            h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.HouseGround.stands(q),"a reader in the strip stands on the House's own ground");
            hand(q,copy,Direction.EAST,.6,false);
            var strip=NativeTestPlayers.messages(q);
            h.assertTrue(strip.stream().noneMatch(OrdinaryHalls.NEAR_POCKET::contains),"a hand on the copy finds no pocket: "+strip);
            // The click is taken all the same, as every client takes it (0.4.824's review): a block held in the hand is not set down
            // on the copy behind the client's back.
            q.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Blocks.OAK_PLANKS));
            var used=q.gameMode.useItemOn(q,ll,q.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atBottomCenterOf(copy).add(0,1,0),Direction.UP,copy,false));
            h.assertTrue(used.consumesAction()&&q.getMainHandItem().getCount()==1&&ll.getBlockState(copy.above()).isAir()&&HallSheetBlock.is(ll.getBlockState(copy)),
                    "a hand holding a block on the copy is taken by the overalls, and nothing is set down: "+used+" "+q.getMainHandItem()+" "+ll.getBlockState(copy.above())+" "+ll.getBlockState(copy));
            q.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            ll.setBlock(copy.above(),Blocks.AIR.defaultBlockState(),3);ll.setBlock(copy,Blocks.AIR.defaultBlockState(),3);
            // The gap in the stacks, facing the clearing, at a hand's height.
            String gapLine="A gap the width of one book. Your hand fits. At the back there is another hand's width of shelf, and then more.";
            var stacks=f.base(LabyrinthPlace.STACKS_HALL);var sl=f.level(LabyrinthPlace.STACKS_HALL);var gap=stacks.offset(OrdinaryHalls.GAP);
            var gs=sl.getBlockState(gap);
            h.assertTrue(HallFaceBlock.is(gs,HallFaceBlock.Kind.SHELF_GAP)&&gs.getValue(HallFaceBlock.FACING)==Direction.EAST,"the gap faces the clearing: "+gs);
            h.assertTrue(OrdinaryHalls.clearing(OrdinaryHalls.GAP.getX()+1,OrdinaryHalls.GAP.getZ())&&sl.getBlockState(gap.east()).isAir(),"and the clearing is open before it");
            stand(f,p,LabyrinthPlace.STACKS_HALL,OrdinaryHalls.GAP.getX()+1.5,0,OrdinaryHalls.GAP.getZ()+.5);NativeTestPlayers.messages(p);
            hand(p,gap,Direction.EAST,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(gapLine),"a hand in the gap: "+gapLine);
            hand(p,gap,Direction.EAST,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).contains(OrdinaryHalls.GAP_LINES.get(1)),"and again, shortly");
            hand(p,gap.below(),Direction.EAST,.5,false);
            h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(OrdinaryHalls.BOUND::contains),"the shelf below the gap stays bound");
            stand(f,q,LabyrinthPlace.STACKS_HALL,OrdinaryHalls.GAP.getX()+1.5,0,OrdinaryHalls.GAP.getZ()+.5);NativeTestPlayers.messages(q);
            hand(q,gap,Direction.EAST,.5,false);
            h.assertTrue(NativeTestPlayers.messages(q).contains(gapLine),"another reader is told the gap from the start");
            h.succeed();
        });
    }
    @AfterBatch(batch="house_sets_pockets") public static void pocketsDone(ServerLevel l){close();}

    /**
     * 0.4.824's review: a hand aims at the overalls where they are drawn, at every stage of their swing. Pushed through, they turn
     * about the line and the legs swing out across the cell; after, they shift with the line. A ray straight down through where the
     * cloth is drawn lands on it, and the same ray at rest, where nothing is drawn, does not.
     */
    @GameTest(template="empty",batch="house_sets_overalls_outline",timeoutTicks=40)
    public static void theOverallsAreAimedAtWhereTheyAreDrawnAsTheySwing(GameTestHelper h){
        var l=h.getLevel();var lower=h.absolutePos(new BlockPos(1,2,1));var upper=lower.above();
        java.util.function.BiFunction<Direction.Axis,Integer,BlockPos> hang=(axis,sway)->{
            l.setBlock(lower,HallSheetBlock.of(HallSheetBlock.Kind.OVERALLS,axis,false).setValue(HallSheetBlock.SWAY,sway),2);
            l.setBlock(upper,HallSheetBlock.of(HallSheetBlock.Kind.OVERALLS,axis,true).setValue(HallSheetBlock.SWAY,sway),2);
            return lower;
        };
        // Straight down from the top of the bib, at a point of the block given in pixels.
        java.util.function.BiFunction<Double,Double,net.minecraft.world.phys.BlockHitResult> down=(px,pz)->{
            var from=new Vec3(lower.getX()+px/16,upper.getY()+.999,lower.getZ()+pz/16);var to=new Vec3(from.x,lower.getY()+.001,from.z);
            return l.clip(new net.minecraft.world.level.ClipContext(from,to,net.minecraft.world.level.ClipContext.Block.OUTLINE,
                    net.minecraft.world.level.ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
        };
        java.util.function.Predicate<net.minecraft.world.phys.BlockHitResult> legs=r->r.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&r.getBlockPos().equals(lower);
        java.util.function.Predicate<net.minecraft.world.phys.BlockHitResult> none=r->r.getType()==net.minecraft.world.phys.HitResult.Type.MISS;
        hang.apply(Direction.Axis.X,0);
        h.assertTrue(none.test(down.apply(4.,1.)),"at rest nothing is drawn a pixel in from the north side, and a hand goes past");
        h.assertTrue(none.test(down.apply(4.,15.)),"nor a pixel in from the south side");
        hang.apply(Direction.Axis.X,4);
        var r=down.apply(4.,1.);
        h.assertTrue(legs.test(r),"pushed north, the hips swing out over the north side of the cell, and a hand lands on them: "+r.getType()+" "+r.getBlockPos()+" "+r.getLocation());
        hang.apply(Direction.Axis.X,1);
        r=down.apply(4.,15.);
        h.assertTrue(legs.test(r),"pushed south, over the south side: "+r.getType()+" "+r.getBlockPos()+" "+r.getLocation());
        hang.apply(Direction.Axis.X,5);
        r=down.apply(4.,9.5);
        h.assertTrue(legs.test(r)||r.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&r.getBlockPos().equals(upper),
                "swung back a pixel and a half south, where they are drawn then: "+r.getType()+" "+r.getBlockPos()+" "+r.getLocation());
        hang.apply(Direction.Axis.Z,4);
        r=down.apply(15.,5.);
        h.assertTrue(legs.test(r),"on a line running north and south the same swing goes east: "+r.getType()+" "+r.getBlockPos()+" "+r.getLocation());
        hang.apply(Direction.Axis.Z,0);
        h.assertTrue(none.test(down.apply(15.,5.)),"and at rest a hand goes past there");
        h.succeed();
    }
}
