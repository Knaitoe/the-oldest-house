package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.852: what readers leave behind them (docs/LEFT_BEHIND_0_4_852.md). Nobody can take up a string again, and a chalk mark is only rubbed out by whoever drew it. Neither may hold up whoever comes after: a hand on one is a hand
 * on what it lies on.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class StringAndChalkTests {
    private StringAndChalkTests(){}
    private static LiteraryTests.Fixture active;
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="left_mark") public static void markDone(ServerLevel l){close();}
    @AfterBatch(batch="left_string") public static void stringDone(ServerLevel l){close();}
    @AfterBatch(batch="left_flame") public static void flameDone(ServerLevel l){close();}
    private static LiteraryTests.Fixture fixture(GameTestHelper h,LabyrinthPlace place){
        var f=new LiteraryTests.Fixture(h);active=f;var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));return f;
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name,ItemStack held){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.getInventory().clearContent();p.setItemInHand(InteractionHand.MAIN_HAND,held);return p;
    }
    private static void at(LiteraryTests.Fixture f,ServerPlayer p,BlockPos b,double x,double y,double z){
        p.setNoGravity(false);p.teleportTo(f.in,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.fallDistance=0;
    }

    /** Whoever tries the loose board with the chalk still in their hand draws on it instead. Everybody else was only told that it is not their mark, and nobody but the one who drew it could ever have that board up. */
    @GameTest(template="empty",batch="left_mark",timeoutTicks=2400)
    public static void aHandOnSomebodyElsesMarkIsAHandOnWhatItIsDrawnOn(GameTestHelper h){
        var place=LabyrinthPlace.FLOORBOARDS;var f=fixture(h,place);var b=f.base(place);var l=f.in;var board=b.offset(TellTaleFloorboards.LOOSE_BOARD);var mark=board.above();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            TellTaleFloorboards.build(l,b,true);f.data().setCompleted(TellTaleFloorboards.ID,false);
            var draws=reader(h,f,"mark_draws",new ItemStack(LabyrinthRegistry.CHALK.get()));at(f,draws,b,2.5,0,-4.2);Hand.on(h,draws,board,"the loose board");
            h.assertTrue(l.getBlockState(mark).is(HouseBlocks.CHALK_MARK.get()),"with chalk in their hand they draw on it, not "+l.getBlockState(mark));
            at(f,draws,b,-1.5,0,-2.5);var pries=reader(h,f,"mark_pries",ItemStack.EMPTY);at(f,pries,b,2.5,0,-4.2);NativeTestPlayers.flush(pries);NativeTestPlayers.messages(pries);
            h.assertTrue(!Hand.reaches(pries,board),"the mark covers the board for whoever comes after");Hand.on(h,pries,mark,"the mark on the board");NativeTestPlayers.flush(pries);
            h.assertTrue(l.getBlockState(mark).is(HouseBlocks.CHALK_MARK.get())&&NativeTestPlayers.messages(pries).contains("You can only rub out your own chalk mark."),"an empty hand moves nothing there and is told whose mark it is, as before");
            pries.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));Hand.on(h,pries,mark,"the mark on the board");
            h.assertTrue(l.getBlockState(board).isAir()&&f.data().isCompleted(TellTaleFloorboards.ID),"the board comes up under a hand with an axe, not "+l.getBlockState(board));
            h.assertTrue(l.getBlockState(mark).isAir(),"and no mark is left hanging over the hole");
            TellTaleFloorboards.build(l,b,true);f.data().setCompleted(TellTaleFloorboards.ID,false);at(f,pries,b,-1.5,0,-2.5);at(f,draws,b,2.5,0,-4.2);Hand.on(h,draws,board,"the loose board");
            draws.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));Hand.on(h,draws,mark,"their own mark");
            h.assertTrue(l.getBlockState(mark).isAir()&&l.getBlockState(board).is(HouseBlocks.LOOSE_FLOORBOARD.get()),"whoever drew it rubs it out first, whatever they hold, as before");
        }).thenSucceed();
    }

    /** A reader who has knotted their string lays it over the loose board as they cross it, and it stays there. An axe on the string is an axe on the board. */
    @GameTest(template="empty",batch="left_string",timeoutTicks=2400)
    public static void aStringOverTheLooseBoardKeepsNoAxeOffIt(GameTestHelper h){
        var place=LabyrinthPlace.FLOORBOARDS;var f=fixture(h,place);var b=f.base(place);var l=f.in;var board=b.offset(TellTaleFloorboards.LOOSE_BOARD);var over=board.above();ServerPlayer[] p={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            TellTaleFloorboards.build(l,b,true);f.data().setCompleted(TellTaleFloorboards.ID,false);
            var walks=p[0]=reader(h,f,"string_walks",new ItemStack(LabyrinthRegistry.TRAIL_SPOOL.get()));at(f,walks,b,1.5,0,-5.5);NavigationAids.toggle(walks);
        }).thenExecuteFor(20,()->Leap.keys(p[0],-90,p[0].getX()<b.getX()+2.5,false)).thenExecute(()->{
            h.assertTrue(l.getBlockState(over).is(HouseBlocks.TRAIL_LINE.get()),"their string lies over the loose board: they stand at "+p[0].position().subtract(Vec3.atLowerCornerOf(b)));
            at(f,p[0],b,-1.5,0,-2.5);var pries=reader(h,f,"string_pries",new ItemStack(Items.IRON_AXE));at(f,pries,b,2.5,0,-4.2);
            Hand.on(h,pries,over,"the string over the loose board");
            h.assertTrue(l.getBlockState(board).isAir()&&f.data().isCompleted(TellTaleFloorboards.ID),"the board comes up under a hand with an axe, not "+l.getBlockState(board));
            h.assertTrue(l.getBlockState(over).isAir(),"and no string is left hanging over the hole");
            TellTaleFloorboards.build(l,b,true);f.data().setCompleted(TellTaleFloorboards.ID,false);h.assertTrue(NavigationAids.placeLine(l,over),"the board and the string are there once more");
            pries.gameMode.handleBlockBreakAction(over,ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,Direction.UP,l.getMaxBuildHeight(),1);
            h.assertTrue(l.getBlockState(board).isAir()&&f.data().isCompleted(TellTaleFloorboards.ID),"and under a blow with one, not "+l.getBlockState(board));
        }).thenSucceed();
    }

    /** 0.4.854: on the way out a reader burns loose paper for light. Right at a wall with a mark at the height of their head nothing burned and nothing was said. The light has room beside the mark, and the mark stays. */
    @GameTest(template="empty",batch="left_flame",timeoutTicks=2400)
    public static void paperBurnsBesideAMarkOnTheWall(GameTestHelper h){
        var place=LabyrinthPlace.FLOORBOARDS;var f=fixture(h,place);var b=f.base(place);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            TellTaleFloorboards.build(l,b,true);
            // A spot right at a bare wall, with two steps of free floor before it to draw from.
            BlockPos at=null;var way=Direction.WEST;
            for(var q:BlockPos.betweenClosed(b.offset(-6,0,-12),b.offset(6,0,-1)))for(var d:Direction.Plane.HORIZONTAL){
                if(at!=null||!l.getBlockState(q.above().relative(d)).isCollisionShapeFullBlock(l,q.above().relative(d)))continue;
                boolean free=true;for(int i=0;i<=2;i++)for(int y=0;y<=1;y++)free&=l.getBlockState(q.relative(d.getOpposite(),i).above(y)).isAir()&&l.getBlockState(q.relative(d.getOpposite(),i).below()).isCollisionShapeFullBlock(l,q.relative(d.getOpposite(),i).below());
                if(free){at=q.immutable();way=d;}
            }
            h.assertTrue(at!=null,"a bare wall to draw on");var head=at.above();var wall=head.relative(way);var from=at.relative(way.getOpposite(),2).subtract(b);
            var draws=reader(h,f,"flame_draws",new ItemStack(LabyrinthRegistry.CHALK.get()));at(f,draws,b,from.getX()+.5,0,from.getZ()+.5);Hand.on(h,draws,wall,"the wall");
            h.assertTrue(l.getBlockState(head).is(HouseBlocks.CHALK_MARK.get()),"a mark on the wall at the height of a head, not "+l.getBlockState(head));
            var burns=reader(h,f,"flame_burns",new ItemStack(Items.FLINT_AND_STEEL));burns.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.PAPER,4));var id=burns.getUUID();
            var record=FinaleProgress.player(l.getServer(),id);record.putString("Phase",FinaleProgress.Phase.ESCAPE.name());FinaleProgress.save(l.getServer(),id,record);
            at(f,burns,b,at.getX()-b.getX()+.5,0,at.getZ()-b.getZ()+.5);burns.gameMode.useItem(burns,l,burns.getMainHandItem(),InteractionHand.MAIN_HAND);
            record=FinaleProgress.player(l.getServer(),id);var light=record.contains("Light")?BlockPos.of(record.getLong("Light")):null;int left=burns.getOffhandItem().getCount();
            record.putString("Phase",FinaleProgress.Phase.UNSEEN.name());FinaleProgress.save(l.getServer(),id,record);
            h.assertTrue(left==3&&light!=null&&l.getBlockState(light).is(Blocks.LIGHT)&&light.distManhattan(head)<=1,"a sheet burns, and its light is beside the mark: "+left+" sheets left, the light "+(light==null?"nowhere":"at "+light.subtract(head)));
            h.assertTrue(l.getBlockState(head).is(HouseBlocks.CHALK_MARK.get()),"and the mark stays");l.setBlock(light,Blocks.AIR.defaultBlockState(),2);
        }).thenSucceed();
    }
    /** 0.4.854: an arrow on the side of a bed hung in the air once somebody had pushed that bed aside, and nobody could take it away again but whoever had drawn it. It is gone within a second; those on a floor and on a wall stay, and so does a string on a floor. In a reader's own world an arrow hangs where it hung, for a hand to knock off. */
    @GameTest(template="empty",batch="left_hanging",timeoutTicks=2400)
    public static void noArrowHangsWhereABedHasBeen(GameTestHelper h){
        var place=LabyrinthPlace.CHILD_ROOM;var f=fixture(h,place);var b=f.base(place);var l=f.in;var arrow=HouseBlocks.CHALK_MARK.get();var side=b.offset(ChildRoom.BED_FOOT).east();var floor=b.offset(3,0,-20);var string=b.offset(4,0,-20);
        var draws=new ServerPlayer[1];var pushes=new ServerPlayer[1];var home=h.getLevel();var post=h.absolutePos(new BlockPos(1,2,1));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            f.build(place);draws[0]=reader(h,f,"bed_draws",new ItemStack(LabyrinthRegistry.CHALK.get()));at(f,draws[0],b,2.5,0,-21.5);
            Hand.on(h,draws[0],b.offset(ChildRoom.BED_FOOT),look->true,hit->hit.getDirection()==Direction.EAST,"the side of the bed");Hand.on(h,draws[0],floor.below(),"the floor");
            h.assertTrue(l.getBlockState(side).is(arrow)&&l.getBlockState(floor).is(arrow)&&NavigationAids.placeLine(l,string),"an arrow on the bed's side and one on the floor, and a string");
            pushes[0]=reader(h,f,"bed_pushes",ItemStack.EMPTY);at(f,pushes[0],b,-1.5,0,-21.5);Hand.on(h,pushes[0],b.offset(ChildRoom.BED_FOOT),"the bed");h.assertTrue(l.getBlockState(b.offset(ChildRoom.BED_FOOT)).isAir(),"the bed is pushed aside");
        }).thenExecuteFor(25,()->Leap.keys(draws[0],90,false,false)).thenExecute(()->{
            h.assertTrue(l.getBlockState(side).isAir(),"an arrow hangs in the air where the side of the bed was");h.assertTrue(l.getBlockState(floor).is(arrow)&&l.getBlockState(string).is(HouseBlocks.TRAIL_LINE.get()),"and what lies on the floor stays there");
            home.setBlock(post,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);h.assertTrue(NavigationAids.placeChalk(home,post.east(),Direction.EAST,Direction.NORTH),"an arrow on a stone at home");home.setBlock(post,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
            draws[0].teleportTo(home,post.getX()+2.5,post.getY()-1,post.getZ()+.5,90,0);draws[0].hasChangedDimension();
        }).thenExecuteFor(25,()->Leap.keys(draws[0],90,false,false)).thenExecute(()->h.assertTrue(home.getBlockState(post.east()).is(arrow),"at home it is left to the reader")).thenSucceed();
    }
    @AfterBatch(batch="left_hanging") public static void noArrowHangsWhereABedHasBeenDone(ServerLevel l){close();}
    /** A mark is a plate a whole block high, and the chessboard by the cottage's fire is four sixteenths of one: whoever looked at the board from the side on which somebody had drawn looked at the arrow, and no pawn moved for them. */
    @GameTest(template="empty",batch="left_chess",timeoutTicks=2400)
    public static void aPawnIsMovedPastAnArrowOnTheBoard(GameTestHelper h){
        var place=LabyrinthPlace.THREE_FINGERS;var f=fixture(h,place);var b=f.base(place);var l=f.in;var board=b.offset(-6,1,-11);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the cottage is resident")).thenExecute(()->f.build(place)).thenIdle(10).thenExecute(()->{
            var draws=reader(h,f,"chess_draws",new ItemStack(LabyrinthRegistry.CHALK.get()));var plays=reader(h,f,"chess_plays",ItemStack.EMPTY);int asked=0;
            for(var side:Direction.Plane.HORIZONTAL){
                var mark=board.relative(side);if(!l.getBlockState(mark).isAir())continue;double x=-5.5+side.getStepX()*1.7,z=-10.5+side.getStepZ()*1.7;
                at(f,draws,b,x,0,z);if(Hand.aim(draws,board,look->true,hit->hit.getDirection()==side)==null)continue;
                Hand.on(h,draws,board,look->true,hit->hit.getDirection()==side,"the side of the board");if(!l.getBlockState(mark).is(HouseBlocks.CHALK_MARK.get()))continue;
                asked++;at(f,draws,b,.5,0,-2.5);at(f,plays,b,x,0,z);
                for(int i=0;i<2;i++){int before=l.getBlockState(board).getValue(CottageBlock.STAGE);Hand.on(h,plays,mark,"the arrow on the board");
                    h.assertTrue(l.getBlockState(board).getValue(CottageBlock.STAGE)!=before,"from the "+side.getName()+", with an arrow on that side, the pawn stays where it is");}
                h.assertTrue(l.getBlockState(mark).is(HouseBlocks.CHALK_MARK.get()),"and the arrow is still whoever's it is");at(f,plays,b,.5,0,-3.5);l.setBlock(mark,Blocks.AIR.defaultBlockState(),18);
            }
            h.assertTrue(asked>0,"somebody can draw on a side of the board");
        }).thenSucceed();
    }
    @AfterBatch(batch="left_chess") public static void chessDone(ServerLevel l){close();}
}
