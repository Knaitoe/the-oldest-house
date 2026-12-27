package io.github.knaitoe.theoldesthouse.gametest;

import static io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseFittingBlock.Kind.*;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.client.HouseWaters;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseFittingBlock.Kind;
import java.util.*;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/** 0.4.830 (docs/LAKE_HOUSE_0_4_830.md): the rooms of the drowned house, furnished as the rooms of a house are, and what a hand does to the furniture. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_lake_house") @PrefixGameTestTemplate(false)
public final class LakeHouseRoomsTests {
    private LakeHouseRoomsTests(){}
    private static final int GROUND=-25,UPSTAIRS=-19;
    /** The lower half of what stands two high, and its upper one. */
    private static final Map<Kind,Kind> TALL=Map.of(WARDROBE,WARDROBE_HIGH,CLOCK_LOW,CLOCK_HIGH,BOOKS_LOW_A,BOOKS_HIGH_A,BOOKS_LOW_B,BOOKS_HIGH_B,ICEBOX_LOW,ICEBOX_HIGH,CURTAIN_LOW_LEFT,CURTAIN_HIGH_LEFT,CURTAIN_LOW_RIGHT,CURTAIN_HIGH_RIGHT);
    /** What is longer than a cell, from its left end to its right one as whoever stands before it sees it. */
    private static final List<List<Kind>> LONG=List.of(List.of(SIDEBOARD_LEFT,SIDEBOARD,SIDEBOARD_RIGHT),List.of(DESK_LEFT,DESK,DESK_RIGHT),List.of(SOFA_LEFT,SOFA_MID,SOFA_RIGHT),List.of(MANTEL_LEFT,MANTEL,MANTEL_RIGHT),
        List.of(ISLAND_LEFT,ISLAND_MID,ISLAND_RIGHT),List.of(RANGE_LEFT,RANGE_RIGHT),List.of(BED_HEAD_LEFT,BED_HEAD_RIGHT),List.of(BED_FOOT_LEFT,BED_FOOT_RIGHT),List.of(CURTAIN_LOW_LEFT,CURTAIN_LOW_RIGHT),List.of(CURTAIN_HIGH_LEFT,CURTAIN_HIGH_RIGHT));
    private static final Map<Kind,Kind> HEAD_TO_FOOT=Map.of(BED_HEAD_LEFT,BED_FOOT_LEFT,BED_HEAD_RIGHT,BED_FOOT_RIGHT,SMALL_BED_HEAD,SMALL_BED_FOOT,LOUNGER_HEAD,LOUNGER_FOOT);
    private static final Set<Kind> CURTAINS=EnumSet.of(CURTAIN_LOW_LEFT,CURTAIN_LOW_RIGHT,CURTAIN_HIGH_LEFT,CURTAIN_HIGH_RIGHT),
        /** What has its back to a wall, or hangs on one. */
        BACKED=EnumSet.of(HALL_TABLE,CLOCK_LOW,CLOCK_HIGH,MIRROR,PICTURE_A,PICTURE_B,PICTURE_C,PAINTING,SIDEBOARD_LEFT,SIDEBOARD,SIDEBOARD_RIGHT,BOOKS_LOW_A,BOOKS_LOW_B,BOOKS_HIGH_A,BOOKS_HIGH_B,SOFA_LEFT,SOFA_MID,SOFA_RIGHT,MANTEL_LEFT,MANTEL,MANTEL_RIGHT,CUE_RACK,
            COUNTER_DOOR,COUNTER_DRAWERS,SINK,CUPBOARD,RANGE_LEFT,RANGE_RIGHT,ICEBOX_LOW,ICEBOX_HIGH,BED_HEAD_LEFT,BED_HEAD_RIGHT,SMALL_BED_HEAD,WARDROBE,WARDROBE_HIGH,TOY_SHELF,TOY_CHEST,FRAMES,MARKS_A,MARKS_B,MARKS_C,SAUNA_BENCH,LAMP),
        /** What does not stand on what is under it. */
        HUNG=EnumSet.of(BULB,LAMP,MIRROR,PICTURE_A,PICTURE_B,PICTURE_C,PAINTING,MANTEL_LEFT,MANTEL,MANTEL_RIGHT,CUE_RACK,CUPBOARD,MARKS_A,MARKS_B,MARKS_C,POOL_LADDER,DRESS);
    private static LakeHouseTests.Fixture rooms;
    @AfterBatch(batch="lake_house_rooms0830") public static void roomsDone(ServerLevel ignored){if(rooms!=null){rooms.close();rooms=null;}}

    /** Every fitting between the roof and the bottom of the pool, by its cell from the base. */
    private static Map<BlockPos,BlockState> fittings(LakeHouseTests.Fixture f){
        var out=new LinkedHashMap<BlockPos,BlockState>();var b=f.base();
        for(var rel:BlockPos.betweenClosed(-LakeHouse.HX,LakeHouse.MIN_Y,LakeHouse.HZ_BACK,LakeHouse.HX,-4,LakeHouse.HZ_FRONT)){var s=f.out.getBlockState(b.offset(rel));if(s.is(LakeHouseRegistry.FITTING.get()))out.put(rel.immutable(),s);}
        return out;
    }
    private static Kind kind(@Nullable BlockState s){return s==null?null:s.getValue(LakeHouseFittingBlock.KIND);}
    private static Direction facing(BlockState s){return s.getValue(LakeHouseFittingBlock.FACING);}
    private static boolean beside(Map<BlockPos,BlockState> all,BlockPos at,Kind kind,Direction facing){var s=all.get(at);return s!=null&&kind(s)==kind&&facing(s)==facing;}

    /**
     * What is made of two halves or of ends is whole, a bed has its foot, a chair stands to its table, and whatever belongs against a wall has one behind it. They were
     * tables with four legs in every cell, a kitchen of bookcases, and a stove of green stone in the middle of a wall.
     */
    @GameTest(template="empty",batch="lake_house_rooms0830",timeoutTicks=2400)
    public static void theRoomsUnderTheLakeAreFurnishedAsRoomsAre(GameTestHelper h){
        rooms=new LakeHouseTests.Fixture(h);var f=rooms;var b=f.base();
        f.ready(()->{
            var all=fittings(f);var wrong=new ArrayList<String>();var there=EnumSet.noneOf(Kind.class);
            all.forEach((at,s)->{
                var k=kind(s);var way=facing(s);there.add(k);
                TALL.forEach((low,high)->{if(k==low&&!beside(all,at.above(),high,way)||k==high&&!beside(all,at.below(),low,way))wrong.add(k+" at "+at+" is half of a piece");});
                for(var row:LONG){int i=row.indexOf(k);if(i<0)continue;var on=way.getCounterClockWise();
                    if(i+1<row.size()&&!beside(all,at.relative(on),row.get(i+1),way)||i>0&&!beside(all,at.relative(on.getOpposite()),row.get(i-1),way))wrong.add(k+" at "+at+" is cut off");}
                HEAD_TO_FOOT.forEach((head,foot)->{if(k==head&&!beside(all,at.relative(way),foot,way)||k==foot&&!beside(all,at.relative(way.getOpposite()),head,way))wrong.add(k+" at "+at+" is half a bed");});
                var before=kind(all.get(at.relative(way)));
                if(k==CHAIR&&before!=DINING_LAID)wrong.add("the chair at "+at+" has no place laid before it, but "+before);
                if(k==DESK_CHAIR&&before!=DESK)wrong.add("the desk chair at "+at+" does not stand to the desk");
                var behind=b.offset(at.relative(way.getOpposite()));var back=f.out.getBlockState(behind);
                // But for the wardrobe in the study: there is a doorway behind it.
                if(BACKED.contains(k)&&!LakeHouseInterior.WARDROBE_CELLS.contains(at)&&!back.isFaceSturdy(f.out,behind,way))wrong.add(k+" at "+at+" has "+back.getBlock()+" behind it");
                if(CURTAINS.contains(k)&&!back.is(Blocks.GLASS_PANE))wrong.add(k+" at "+at+" hangs before no window");
                var under=b.offset(at.below());
                if(!HUNG.contains(k)&&!CURTAINS.contains(k)&&k!=HALF_DOOR&&f.out.getBlockState(under).getCollisionShape(f.out,under).isEmpty())wrong.add(k+" at "+at+" stands on nothing");
            });
            for(var k:List.of(TABLE,HALL_TABLE,DINING_LAID,SIDEBOARD,DESK,BOOKS_LOW_A,SOFA_MID,POOL_CUE,HEARTH,MANTEL,ISLAND_MID,SINK,RANGE_LEFT,ICEBOX_LOW,BED_HEAD_LEFT,SMALL_BED_HEAD,WARDROBE,CURTAIN_LOW_LEFT,SAUNA_STOVE,LOUNGER_HEAD))if(!there.contains(k))wrong.add("there is no "+k);
            h.assertTrue(wrong.isEmpty(),wrong.size()+" pieces of the drowned house are out of place: "+String.join("; ",wrong.subList(0,Math.min(6,wrong.size()))));
            // Every window has its curtains, and no wall of a room shows the brick the house is built of.
            int bare=0,windows=0;BlockPos first=null;var wall=LakeHouseRegistry.WALL.get();
            for(int floor:new int[]{GROUND,UPSTAIRS})for(int y=floor;y<=floor+4;y++)for(int x=-LakeHouse.HX;x<=LakeHouse.HX;x++)for(int z=LakeHouse.HZ_BACK;z<=LakeHouse.HZ_FRONT;z++){
                boolean side=Math.abs(x)==LakeHouse.HX,end=z==LakeHouse.HZ_BACK||z==LakeHouse.HZ_FRONT;if(side==end)continue;
                var into=side?x<0?Direction.EAST:Direction.WEST:z==LakeHouse.HZ_BACK?Direction.SOUTH:Direction.NORTH;var rel=new BlockPos(x,y,z);
                var here=f.out.getBlockState(b.offset(rel));var room=f.out.getBlockState(b.offset(rel.relative(into)));if(room.is(wall)||room.is(LakeHouseRegistry.DROWNED_BRICK.get())||!here.isSolidRender(f.out,b.offset(rel))&&!here.is(Blocks.GLASS_PANE))continue;
                if(here.is(Blocks.GLASS_PANE)){windows++;if(!CURTAINS.contains(kind(all.get(rel.relative(into)))))h.fail("the window at "+rel+" has no curtain");}
                else if(!here.is(LakeHouseRegistry.LINED_BRICK.get())||here.getValue(LakeWallBlock.Lined.FACING)!=into){bare++;if(first==null)first=rel;}
            }
            h.assertTrue(windows==64&&bare==0,"the outer walls are papered on the side of the rooms: "+bare+" bare, first at "+first+"; panes "+windows);
            h.succeed();
        });
    }
    private static LakeHouseTests.Fixture fire;
    @AfterBatch(batch="lake_house_fire0830") public static void fireDone(ServerLevel ignored){if(fire!=null){fire.close();fire=null;}}
    /** The raft is tied to a chimney. The fire it belongs to was a floor and a room away from it, and nothing led from one to the other. */
    @GameTest(template="empty",batch="lake_house_fire0830",timeoutTicks=2400)
    public static void theChimneyTheRaftIsTiedToComesUpFromTheFire(GameTestHelper h){
        fire=new LakeHouseTests.Fixture(h);var f=fire;var b=f.base();
        f.ready(()->{
            BlockPos hearth=null;for(var e:fittings(f).entrySet())if(kind(e.getValue())==HEARTH)hearth=e.getKey();
            h.assertTrue(hearth!=null,"there is a fire in the house");
            Predicate<BlockPos> brick=at->f.out.getBlockState(b.offset(at)).is(LakeHouseRegistry.DROWNED_BRICK.get());
            var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>(List.of(hearth.above()));
            // Not round by the outer walls: they are brick as well.
            while(!next.isEmpty()){var at=next.poll();if(Math.abs(at.getX())>=LakeHouse.HX||at.getZ()<=LakeHouse.HZ_BACK||at.getZ()>=LakeHouse.HZ_FRONT||!brick.test(at)||!seen.add(at))continue;for(var way:Direction.values())next.add(at.relative(way));}
            h.assertTrue(seen.contains(LakeHouse.CHIMNEY),"its flue goes up through the house to the chimney the raft is tied to; it ends at "+seen.stream().max(Comparator.comparingInt(BlockPos::getY)).orElse(null));
            h.succeed();
        });
    }
    private static LakeHouseTests.Fixture marks;
    @AfterBatch(batch="lake_house_marks0830") public static void marksDone(ServerLevel ignored){if(marks!=null){marks.close();marks=null;}}
    /** "Marks run down the stair behind it." There were none. */
    @GameTest(template="empty",batch="lake_house_marks0830",timeoutTicks=2400)
    public static void marksRunDownTheStairBehindTheWardrobe(GameTestHelper h){
        marks=new LakeHouseTests.Fixture(h);var f=marks;var b=f.base();
        f.ready(()->{
            int treads=0;var without=new ArrayList<Integer>();
            for(int y=-27;y>=-39;y--){
                BlockPos tread=null;for(int z=LakeHouse.HZ_BACK+1;z<LakeHouse.HZ_FRONT;z++)if(f.out.getBlockState(b.offset(-1,y,z)).getBlock() instanceof StairBlock)tread=new BlockPos(-1,y,z);
                if(tread==null)continue;treads++;var to=tread;
                if(Set.of(1,2,3).stream().noneMatch(up->{var s=f.out.getBlockState(b.offset(to.above(up)));return s.is(LakeHouseRegistry.FITTING.get())&&EnumSet.of(MARKS_A,MARKS_B,MARKS_C).contains(kind(s));}))without.add(y);
            }
            h.assertTrue(treads==13&&without.isEmpty(),"a mark stands on the wall beside every tread; "+treads+" treads, none beside those at "+without);
            h.succeed();
        });
    }

    private static LakeHouseTests.Fixture touched;
    @AfterBatch(batch="lake_house_touched0830") public static void touchedDone(ServerLevel ignored){if(touched!=null){touched.close();touched=null;}}
    /** Which cells were shown to this reader as just touched, by what is in them. */
    private static Map<BlockPos,Kind> shown(LakeHouseTests.Fixture f,ServerPlayer p){
        NativeTestPlayers.flush(p);var out=new HashMap<BlockPos,Kind>();
        for(var sent:NativeTestPlayers.packets(p))if(sent instanceof ClientboundBlockUpdatePacket u&&u.getBlockState().is(LakeHouseRegistry.FITTING.get())&&u.getBlockState().getValue(LakeHouseFittingBlock.LIT))out.put(u.getPos().subtract(f.base()),kind(u.getBlockState()));
        return out;
    }
    /** A pool table takes eight cells and a wardrobe two: a hand on any of them does to the whole piece what it did to the one. */
    @GameTest(template="empty",batch="lake_house_touched0830",timeoutTicks=2400)
    public static void aHandOnAnyPartOfAPieceMovesTheWholeOfIt(GameTestHelper h){
        touched=new LakeHouseTests.Fixture(h);var f=touched;var b=f.base();
        f.ready(()->{
            var p=f.player("lake_hand");var own=LiteraryVignettes.personal(f.data(),p.getUUID(),LabyrinthPlace.LAKE_HOUSE);own.putInt("Visit",2);
            p.moveTo(b.getX()+4.5,b.getY()-24,b.getZ()-165.5);int table=0;
            for(var e:fittings(f).entrySet()){var k=kind(e.getValue());if(!k.name().startsWith("POOL_")||k==POOL_LADDER)continue;table++;
                shown(f,p);h.assertTrue(LakeHouseStory.click(p,b,e.getKey(),own),"the pool table answers at "+e.getKey());var moved=shown(f,p);
                h.assertTrue(moved.equals(Map.of(LakeHouseInterior.CUE_BALL,POOL_CUE)),"the hand on "+k+" nudges the ball, and not "+moved);}
            h.assertTrue(table==8,"the table is two by four: "+table);
            p.moveTo(b.getX()-5.5,b.getY()-18,b.getZ()-166.5);int halves=0;
            for(var e:fittings(f).entrySet()){var k=kind(e.getValue());var at=e.getKey();if(k!=WARDROBE&&k!=WARDROBE_HIGH||at.getY()<UPSTAIRS)continue;halves++;
                shown(f,p);h.assertTrue(LakeHouseStory.click(p,b,at,own),"the wardrobe answers at "+at);var moved=shown(f,p);var low=k==WARDROBE?at:at.below();
                h.assertTrue(moved.equals(Map.of(low,WARDROBE,low.above(),WARDROBE_HIGH)),"the hand on "+k+" opens the doors above and below, and not "+moved);}
            h.assertTrue(halves>=8,"there are wardrobes upstairs: "+halves);
            h.succeed();
        });
    }

    /** The game draws a wall of water toward every cell beside it that holds none: a dry chair stood there as a block of blue glass. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void noWallOfWaterStandsRoundADryChair(GameTestHelper h){
        var chair=LakeHouseFittingBlock.of(CHAIR,Direction.EAST);
        h.assertTrue(chair.getFluidState().isEmpty(),"the chair is dry");
        for(var way:Direction.values())h.assertTrue(chair.shouldHideAdjacentFluidFace(way,Fluids.WATER.getSource(false)),"the water "+way+" of it draws no wall toward it");
        h.succeed();
    }

    private static LakeHouseTests.Fixture before;
    @AfterBatch(batch="lake_house_before0830") public static void beforeDone(ServerLevel ignored){if(before!=null){before.close();before=null;}}
    /** A house that stands with its old furniture is furnished anew once nobody is in it; the one furnished already is left alone. */
    @GameTest(template="empty",batch="lake_house_before0830",timeoutTicks=2400)
    public static void aHouseWithItsOldFurnitureIsFurnishedAnew(GameTestHelper h){
        before=new LakeHouseTests.Fixture(h);var f=before;var b=f.base();var sofa=new BlockPos(6,-25,-162);
        f.ready(()->{
            var p=f.player("lake_before");p.setNoGravity(true);p.moveTo(b.getX()+7.5,b.getY(),b.getZ()-173.5);
            f.out.setBlock(b.offset(sofa),LakeHouseFittingBlock.of(BEAVER,Direction.NORTH),2);
            h.runAfterDelay(100,()->{
                h.assertTrue(kind(f.out.getBlockState(b.offset(sofa)))==BEAVER,"a house furnished as it is now is not laid again and again");
                f.out.setBlock(b.offset(sofa),LakeHouseFittingBlock.of(SOFA,Direction.NORTH),2);for(int z=-167;z<=-164;z++)for(int x=-7;x<=-6;x++)f.out.setBlock(b.offset(x,-25,z),LakeHouseFittingBlock.of(TABLE,Direction.NORTH),2);
                int[] waited={0};Runnable[] look=new Runnable[1];
                look[0]=()->{if(kind(f.out.getBlockState(b.offset(sofa)))==SOFA_MID&&kind(f.out.getBlockState(b.offset(-7,-25,-166)))==DINING_LAID){h.succeed();return;}h.assertTrue(++waited[0]<20,"with nobody in it, it has the sofa and the table it should");h.runAfterDelay(20,()->look[0].run());};look[0].run();
            });
        });
    }

    private static LakeHouseTests.Fixture gone;
    @AfterBatch(batch="lake_house_gone0839") public static void goneDone(ServerLevel ignored){if(gone!=null){gone.close();gone=null;}}
    /** 0.4.839: and where no house stands there is none to furnish anew: one was laid in the empty air, and the water of its rooms ran out from under it. */
    @GameTest(template="empty",batch="lake_house_gone0839",timeoutTicks=2400)
    public static void whereNoHouseStandsNoneIsLaid(GameTestHelper h){
        gone=new LakeHouseTests.Fixture(h);var f=gone;var b=f.base();
        var ground=BoundingBox.fromCorners(b.offset(-LakeHouse.HX-1,LakeHouse.MIN_Y,LakeHouse.HZ_BACK-1),b.offset(LakeHouse.HX+1,-1,LakeHouse.HZ_FRONT+1));
        f.ready(()->{
            BlockPos.betweenClosedStream(ground).forEach(at->f.out.setBlock(at,Blocks.AIR.defaultBlockState(),18));
            h.runAfterDelay(100,()->{
                // The lake runs back into the pit from its rim, sooner or later by how the server's ground came in; whatever else lies there only a house can have brought.
                var laid=BlockPos.betweenClosedStream(ground).filter(at->!f.out.getBlockState(at).isAir()&&!f.out.getBlockState(at).is(Blocks.WATER))
                    .map(at->at.subtract(b).toShortString()+" "+f.out.getBlockState(at).getBlock().getDescriptionId()).limit(4).toList();
                h.assertTrue(laid.isEmpty(),"nothing is laid where the house was taken away: "+laid);h.succeed();
            });
        });
    }

    /** One lake is clear over its sand and the other brown and green with what has rotted in it, and the one runs into the other in the dark under the drive. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void eachLakeHasAWaterOfItsOwnColor(GameTestHelper h){
        var place=LabyrinthPlace.LAKE_HOUSE;int clear=HouseWaters.color(place,-40),murky=HouseWaters.color(place,-170);
        h.assertTrue(clear!=HouseWaters.OWN&&murky!=HouseWaters.OWN&&(clear&255)>(clear>>8&255)&&(murky&255)<(murky>>8&255),"the clear lake is bluer than it is green and the third greener than it is blue: "+Integer.toHexString(clear)+", "+Integer.toHexString(murky));
        h.assertTrue(HouseWaters.color(place,LakeHouse.COVER_SOUTH+1)==clear&&HouseWaters.color(place,LakeHouse.COVER_NORTH-1)==murky,"what lies in the open is all of one color; it turns under the drive");
        int last=clear&255;for(int z=LakeHouse.COVER_SOUTH;z>=LakeHouse.COVER_NORTH;z--){int blue=HouseWaters.color(place,z)&255;h.assertTrue(blue<=last,"and turns little by little: "+z);last=blue;}
        h.assertTrue(HouseWaters.color(LabyrinthPlace.LAKE_HOUSE_EMPTY,-170)==murky&&HouseWaters.color(LabyrinthPlace.WINTER_LAKE,-40)==HouseWaters.OWN&&HouseWaters.color(null,0)==HouseWaters.OWN,"the empty lake is the same water, and no other place's is touched");
        h.succeed();
    }

    /**
     * A client that comes into a world whose House does not stand yet, or does not stand any more, is told so as a House at the world's middle: before the House was
     * known to be anywhere else, the first drop of water drawn out of doors threw, and the game with it.
     */
    @GameTest(template="empty",timeoutTicks=100)
    public static void waterIsDrawnBeforeTheHouseIsKnownToStandAnywhere(GameTestHelper h){
        var at=LabyrinthPlaces.base(BlockPos.ZERO,LabyrinthPlace.LAKE_HOUSE).offset(0,-1,-40);
        h.assertTrue(HouseWaters.at(BlockPos.ZERO,at)==HouseWaters.color(LabyrinthPlace.LAKE_HOUSE,-40),"the clear lake's, for a House at the middle of the world");
        h.assertTrue(HouseWaters.at(BlockPos.ZERO,new BlockPos(-30000,60,30000))==HouseWaters.OWN,"and the game's own where nothing of the House stands");
        h.assertTrue(HouseWaters.at(new BlockPos(6000,80,6000),at)==HouseWaters.OWN&&HouseWaters.at(BlockPos.ZERO,at)!=HouseWaters.OWN,"a House that comes to stand somewhere else takes its lakes with it, there and back");
        // 0.4.842: among the rooms every reader has a lake at the boat shelter, and that alone is dark.
        for(int reader:new int[]{0,1,7}){
            var shelter=new BlockPos(8192+reader*4096,80,-HouseReadSites.Room.SHELTER.offsetZ);int dusk=HouseWaters.inside(BlockPos.ZERO,shelter.offset(0,-2,-19));
            h.assertTrue(dusk!=HouseWaters.OWN&&dusk==HouseWaters.inside(BlockPos.ZERO,shelter.offset(-30,-2,-45))&&(dusk>>16&255)+(dusk>>8&255)+(dusk&255)<(0x3F+0x76+0xE4)*2/3,"the shelter's lake is a dark one for reader "+reader+": "+Integer.toHexString(dusk));
            h.assertTrue(HouseWaters.inside(BlockPos.ZERO,shelter.offset(40,-2,-19))==HouseWaters.OWN&&HouseWaters.inside(BlockPos.ZERO,shelter.offset(0,-2,40))==HouseWaters.OWN&&HouseWaters.inside(BlockPos.ZERO,new BlockPos(shelter.getX(),80,-HouseReadSites.Room.BATHROOM.offsetZ))==HouseWaters.OWN,"and what lies beside it, or in the next room, is not");
        }
        h.assertTrue(HouseWaters.inside(BlockPos.ZERO,new BlockPos(0,78,-HouseReadSites.Room.SHELTER.offsetZ-19))==HouseWaters.OWN,"nor is anything where no reader has a room");
        h.succeed();
    }

    private static LakeHouseTests.Fixture boathouse;
    @AfterBatch(batch="lake_house_boathouse0830") public static void boathouseDone(ServerLevel ignored){if(boathouse!=null){boathouse.close();boathouse=null;}}
    /** The account lies on the counter now. In a boathouse that has stood since before it lies on the floor, and is read there. */
    @GameTest(template="empty",batch="lake_house_boathouse0830",timeoutTicks=2400)
    public static void theAccountIsReadWhereItLies(GameTestHelper h){
        boathouse=new LakeHouseTests.Fixture(h);var f=boathouse;var b=f.base();var floor=new BlockPos(4,0,-5);
        f.ready(()->{
            var p=f.player("lake_ledger");f.read(p,LakeHouse.SOURCE);
            var own=LiteraryVignettes.personal(f.data(),p.getUUID(),LabyrinthPlace.LAKE_HOUSE);own.putBoolean("Ready",true);own.putString("Outcome",LakeHouse.STAYED);LiteraryVignettes.save(f.data(),p.getUUID(),LabyrinthPlace.LAKE_HOUSE,own);
            var ledger=f.out.getBlockState(b.offset(LakeHouse.ACCOUNT));h.assertTrue(ledger.is(LiteraryRegistry.PROP.get()),"the account lies on the counter: "+ledger);
            f.out.setBlock(b.offset(LakeHouse.ACCOUNT),Blocks.AIR.defaultBlockState(),2);f.out.setBlock(b.offset(floor),ledger,2);
            f.read(p,floor);
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.LAKE_HOUSE),"it is read where it lies");
            h.succeed();
        });
    }

    private static LakeHouseTests.Fixture onward;
    @AfterBatch(batch="lake_house_onward0830") public static void onwardDone(ServerLevel ignored){if(onward!=null){onward.close();onward=null;}}
    /** The House's way on is a door in the boathouse's side wall, and one can walk up to it from the middle of the floor: a window had been put where it goes, and then the lake has no way on. */
    @GameTest(template="empty",batch="lake_house_onward0830",timeoutTicks=2400)
    public static void theBoathouseHasRoomForTheHousesWayOn(GameTestHelper h){
        onward=new LakeHouseTests.Fixture(h);var f=onward;var b=f.base();
        f.ready(()->{
            var at=OnwardDoors.lower(b,LabyrinthPlace.LAKE_HOUSE);
            h.assertTrue(OnwardDoors.install(f.out,b,LabyrinthPlace.LAKE_HOUSE),"the way on goes into the wall at "+at.subtract(b)+", where there is "+f.out.getBlockState(at)+" and over it "+f.out.getBlockState(at.above()));
            for(int side:new int[]{-1,1}){var wall=at.offset(0,1,side);h.assertTrue(f.out.getBlockState(wall).isFaceSturdy(f.out,wall,side<0?Direction.SOUTH:Direction.NORTH),"the wall closes up to the door on both sides: "+f.out.getBlockState(wall)+" at "+wall.subtract(b));}
            for(double x=-4.5;x<=.5;x+=.25){var body=new AABB(x-.3,.01,-1.8,x+.3,1.8,-1.2).move(b);h.assertTrue(f.out.noCollision(body),"one can walk up to it from the middle of the floor; something is in the way at x "+x);}
            h.succeed();
        });
    }

    /** A reader who has finished the story can cut its pieces and build with them at home: three rugs side by side are one rug there too, and a wall has its wainscot below and its cornice under the ceiling. */
    @GameTest(template="empty",batch="lake_house_home0830",timeoutTicks=200)
    public static void whatIsBuiltOfTheHouseAtHomeIsWholeThereToo(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"lake_home");var l=h.getLevel();var floor=h.absolutePos(new BlockPos(3,1,2));var laid=new ArrayList<BlockPos>();
        try{
            for(int x=-1;x<=1;x++)for(int y=0;y<=4;y++)l.setBlockAndUpdate(floor.offset(x,y,0),(y==0||y==4?Blocks.STONE:Blocks.AIR).defaultBlockState());
            for(int x=-1;x<=1;x++)laid.add(build(h,p,LakeHouseRegistry.RUG.get(),"red",floor.offset(x,0,0)));
            for(int x=-1;x<=1;x++){var s=l.getBlockState(floor.offset(x,1,0));
                h.assertTrue(s.is(LakeHouseRegistry.RUG.get())&&s.getValue(LakeRugBlock.TONE)==LakeRugBlock.Tone.RED,"a red rug lies there: "+s);
                h.assertTrue(s.getValue(LakeRugBlock.NORTH)&&s.getValue(LakeRugBlock.SOUTH)&&s.getValue(LakeRugBlock.WEST)==(x==-1)&&s.getValue(LakeRugBlock.EAST)==(x==1),"three in a row have a border round all three: "+s);}
            for(var at:laid)l.setBlockAndUpdate(at,Blocks.AIR.defaultBlockState());
            for(int y=0;y<3;y++)laid.add(build(h,p,LakeHouseRegistry.WALL.get(),null,floor.above(y)));
            var rows=new ArrayList<LakeWallBlock.Row>();for(int y=1;y<=3;y++)rows.add(l.getBlockState(floor.above(y)).getValue(LakeWallBlock.ROW));
            h.assertTrue(rows.equals(List.of(LakeWallBlock.Row.LOW,LakeWallBlock.Row.MIDDLE,LakeWallBlock.Row.HIGH)),"wainscot, paper, cornice: "+rows);
            h.succeed();
        }finally{for(var at:laid)l.setBlockAndUpdate(at,Blocks.AIR.defaultBlockState());NativeTestPlayers.remove(p);}
    }
    /** Set down by hand on top of a block; where it stands. */
    private static BlockPos build(GameTestHelper h,ServerPlayer p,Block block,@Nullable String kind,BlockPos on){
        ItemStack stack=null;for(var piece:StoryPieces.pieces(WitnessAccount.Story.LAKE_HOUSE)){var s=piece.stack();if(s.getItem()==block.asItem()&&Objects.equals(StoryPieces.kind(s),kind))stack=s;}
        h.assertTrue(stack!=null,"the story teaches "+block+" "+kind);p.setItemInHand(InteractionHand.MAIN_HAND,stack);
        var done=stack.useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(on).add(0,.5,0),Direction.UP,on,false)));
        h.assertTrue(done.consumesAction(),"it can be set down: "+done);return on.above();
    }
}
