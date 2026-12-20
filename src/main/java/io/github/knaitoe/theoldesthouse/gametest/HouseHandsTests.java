package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.824, the House's hands (HouseHands): the House's own verbs answer in its plain halls and rooms and stop at every story's door.
 * The owner: "My concern is that we're introducing too many "tutorial" vignettes which wouldn't be as much a problem if the
 * mechanics weren't so sparse throughout the mod", and "Each vignette is its own isolated world. Things can bleed out, but never in".
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HouseHandsTests {
    private HouseHandsTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="house_hands_furniture") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="house_hands_route") public static void done1(ServerLevel l){close();}
    private static final LabyrinthPlace HALL=LabyrinthPlace.STRAIGHT_HALL;

    /** The list is literal and every place on it is the House's own; the halls and rooms with verbs of their own are not on it. */
    @GameTest(template="empty",batch="house_hands_list",timeoutTicks=40)
    public static void theHousesVerbsAnswerOnlyInItsOwnPlainPlaces(GameTestHelper h){
        for(var place:HouseHands.PLAIN){
            h.assertTrue(HouseGround.own(place)&&!place.isVignette()&&place.room()!=null,"a plain place is the House's own and carved: "+place);
        }
        h.assertTrue(HouseHands.PLAIN.size()==42,"the plain places are counted, so one added later is put on one side on purpose: "+HouseHands.PLAIN.size());
        for(var kept:new LabyrinthPlace[]{LabyrinthPlace.LONG_HALLWAY,LabyrinthPlace.SPIRAL_STAIR,LabyrinthPlace.GRAY_CORRIDOR,LabyrinthPlace.FOLDED_MAZE,LabyrinthPlace.FIRE_DOORS,LabyrinthPlace.ROOM_ABOVE,
                LabyrinthPlace.DELIVERY_PASSAGE,LabyrinthPlace.FAMILIAR_KITCHEN,LabyrinthPlace.SPEAK_UP,LabyrinthPlace.HOTEL_HALLWAY,LabyrinthPlace.BEHIND_GARAGES,LabyrinthPlace.GOATMAN})
            h.assertTrue(!HouseHands.PLAIN.contains(kept),"a place with verbs of its own, a story's annex or a story keeps them: "+kept);
        h.succeed();
    }

    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name,double x,double z){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);stand(f,p,x,z);return p;
    }
    private static void stand(LiteraryTests.Fixture f,ServerPlayer p,double x,double z){
        var b=f.base(HALL);p.teleportTo(f.in,b.getX()+x,b.getY(),b.getZ()+z,0,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.setPose(Pose.STANDING);
    }
    /** A bare right hand on a face of a piece at the given height, through the real use path. */
    private static void hand(ServerPlayer p,BlockPos at,Direction face,double y,boolean crouched){
        p.setShiftKeyDown(crouched);
        var hit=Vec3.atBottomCenterOf(at).add(face.getStepX()*.5,y,face.getStepZ()*.5);
        p.gameMode.useItemOn(p,p.serverLevel(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(hit,face,at,false));
        p.setShiftKeyDown(false);
    }
    /** Ground the test decides: a stone floor, the open cells clear to head height and every other cell in the box walled. */
    private static void ground(LiteraryTests.Fixture f,int x0,int x1,int z0,int z1,Set<BlockPos> open){
        var b=f.base(HALL);
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
            f.in.setBlock(b.offset(x,-1,z),Blocks.STONE.defaultBlockState(),3);
            boolean clear=open.contains(new BlockPos(x,0,z));
            for(int y=0;y<=2;y++)f.in.setBlock(b.offset(x,y,z),clear?Blocks.AIR.defaultBlockState():Blocks.STONE.defaultBlockState(),3);
        }
    }
    private static Set<BlockPos> cells(int x0,int x1,int z0,int z1){var all=new HashSet<BlockPos>();for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)all.add(new BlockPos(x,0,z));return all;}
    private static void hold(GameTestHelper h,LiteraryTests.Fixture f,Runnable then){
        var b=f.base(HALL);var r=HALL.room();
        h.startSequence().thenExecute(()->f.chunks.hold(f.in,new AABB(b.getX()+r.minX()-3,b.getY()+r.minY()-2,b.getZ()+r.minZ()-3,b.getX()+r.maxX()+4,b.getY()+r.maxY()+3,b.getZ()+8)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{LabyrinthHalls.build(f.in,b,HALL);then.run();}).thenSucceed();
    }

    /**
     * A chair in the first hall moves the way a chair in the homes moves: a hand on its back brings it closer, a low crouched grip
     * pushes it away, a high one turns it. A table can be got under. Never into another reader, never out from over one, never
     * where the House sets readers down, and never in the strip, a story or anywhere else that is not the House's own plain ground.
     */
    @GameTest(template="empty",batch="house_hands_furniture",timeoutTicks=300)
    public static void aHandMovesTheHallsFurnitureAsItMovesTheHomes(GameTestHelper h){
        var f=fixture(h);var b=f.base(HALL);
        hold(h,f,()->{
            // Where the hands answer.
            h.assertTrue(HouseHands.plain(f.in,b.offset(0,0,-5))==HALL,"inside the first hall is plain ground");
            h.assertTrue(HouseHands.plain(f.in,b.offset(0,0,3))==null,"its strip is not: the House copies it over on every arrival");
            h.assertTrue(HouseHands.plain(f.in,b.offset(12,0,-5))==null,"nor anything outside its room");
            var story=f.base(LabyrinthPlace.GOATMAN);
            h.assertTrue(HouseHands.plain(f.level(LabyrinthPlace.GOATMAN),story.offset(-4,0,-12))==null,"nor anywhere in a story");
            h.assertTrue(HouseHands.kept(f.in,b.offset(0,0,-2))&&HouseHands.kept(f.in,b.offset(1,0,-35)),"the way in and the ground by a door are kept clear");

            ground(f,-7,-1,-15,-5,cells(-6,-2,-14,-6));
            var chair=b.offset(-4,0,-12);var closer=chair.south();var table=b.offset(-2,0,-7);
            f.in.setBlock(chair,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.NORTH),3);
            f.in.setBlock(table,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FORMICA_TABLE,Direction.NORTH),3);
            var original=f.in.getBlockState(chair);
            for(var q:new BlockPos[]{chair,closer,table,table.south()})h.assertTrue(!HouseHands.kept(f.in,q),"open floor is not kept: "+q);
            var p=reader(h,f,"hands_reader",-3.5,-9.5);var peer=reader(h,f,"hands_peer",-3.5,-10.5);
            var data=f.data();var homes=data.state(DomesticLives.STATE);homes.putBoolean("chairs_told:"+peer.getUUID(),true);data.setState(DomesticLives.STATE,homes);
            h.assertTrue(HouseHands.works(p,chair),"a reader standing in the hall can put a hand on it");

            // Not into another reader.
            hand(p,chair,Direction.SOUTH,.8,false);
            h.assertTrue(f.in.getBlockState(chair)==original&&f.in.isEmptyBlock(closer),"a chair is never pulled into somebody");
            h.assertTrue(HouseHands.told(data,p.getUUID(),HouseHands.FURNITURE),"the first hand on any of it is told what a hand can do, once");
            stand(f,peer,-5.5,-7.5);
            hand(p,chair,Direction.SOUTH,.8,false);
            h.assertTrue(f.in.isEmptyBlock(chair)&&f.in.getBlockState(closer)==original,"a hand on its back brings it a square closer");
            hand(p,closer,Direction.SOUTH,.2,true);
            h.assertTrue(f.in.isEmptyBlock(closer)&&f.in.getBlockState(chair)==original,"a low crouched grip pushes it back");
            hand(p,chair,Direction.SOUTH,.8,true);
            var turned=original.setValue(HouseholdFurnitureBlock.FACING,Direction.EAST);
            h.assertTrue(f.in.getBlockState(chair)==turned,"a high crouched grip turns it where it stands");

            // Under the table, and not dragged out from over somebody.
            stand(f,peer,-1.5,-5.5);
            hand(peer,table,Direction.SOUTH,.5,true);
            h.assertTrue(peer.getPose()==Pose.SWIMMING&&peer.blockPosition().equals(table),"crouched at a table's edge, a reader gets under it: "+peer.getPose()+" at "+peer.blockPosition().subtract(b));
            h.assertTrue(!HouseHands.told(data,peer.getUUID(),HouseHands.FURNITURE),"getting under is not a hand on the furniture");
            stand(f,p,-1.5,-8.5);
            hand(p,table,Direction.NORTH,.95,true);
            h.assertTrue(FurnitureCheck.table(f.in.getBlockState(table)),"a table with somebody under it stays where it is");
            stand(f,peer,-5.5,-12.5);
            hand(p,table,Direction.NORTH,.95,true);
            h.assertTrue(f.in.isEmptyBlock(table)&&FurnitureCheck.table(f.in.getBlockState(table.south())),"a table standing on its own is pushed like anything else");
            hand(peer,chair,Direction.SOUTH,.8,true);
            h.assertTrue(f.in.getBlockState(chair)==turned.setValue(HouseholdFurnitureBlock.FACING,Direction.SOUTH)&&HouseHands.told(data,peer.getUUID(),HouseHands.FURNITURE),
                    "a reader told in a home is not told again, and the House remembers they were");

            // Never where readers are set down.
            var door=b.offset(0,0,-2);
            ground(f,-1,1,-4,-1,cells(-1,1,-4,-1));
            f.in.setBlock(door.west(),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.NORTH),3);
            stand(f,p,.5,-.5);
            hand(p,door.west(),Direction.EAST,.8,false);
            h.assertTrue(f.in.getBlockState(door.west()).getBlock() instanceof HouseholdFurnitureBlock&&f.in.isEmptyBlock(door),"nothing is put on the way in, where arrivals are set down");
            // Not in the strip, not from a story.
            var strip=b.offset(0,0,3);
            f.in.setBlock(strip.below(),Blocks.STONE.defaultBlockState(),3);f.in.setBlock(strip,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.NORTH),3);
            f.in.setBlock(strip.east(),Blocks.AIR.defaultBlockState(),3);f.in.setBlock(strip.east().above(),Blocks.AIR.defaultBlockState(),3);f.in.setBlock(strip.east().below(),Blocks.STONE.defaultBlockState(),3);
            stand(f,p,1.5,3.5);
            h.assertTrue(HouseGround.stands(p),"a reader in the strip stands on the House's own ground");
            var in=new BlockHitResult(Vec3.atBottomCenterOf(strip).add(0,.8,.5),Direction.SOUTH,strip,false);
            h.assertTrue(!DomesticChairs.handle(p,in)&&f.in.getBlockState(strip).getBlock() instanceof HouseholdFurnitureBlock,"in the strip a chair is the House's copy, and a hand does nothing to it");
            p.teleportTo(f.level(LabyrinthPlace.GOATMAN),story.getX()+.5,story.getY(),story.getZ()-4.5,0,0);
            h.assertTrue(!HouseHands.works(p,story.offset(-4,0,-12))&&!HouseHands.works(p,chair),"a reader in a story has none of the House's verbs, there or here");
        });
    }

    /** A piece is never put where it would cut a way through: the reader who pushes it is not walled into an alcove behind it. */
    @GameTest(template="empty",batch="house_hands_route",timeoutTicks=300)
    public static void aPieceIsNeverPushedWhereItCutsTheWayThrough(GameTestHelper h){
        var f=fixture(h);var b=f.base(HALL);
        hold(h,f,()->{
            var open=cells(3,3,-16,-12);open.add(new BlockPos(4,0,-14));open.add(new BlockPos(5,0,-14));
            ground(f,2,6,-17,-11,open);
            var chair=b.offset(4,0,-14);var corridor=b.offset(3,0,-14);
            f.in.setBlock(chair,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.WEST),3);
            var p=reader(h,f,"hands_pusher",5.5,-13.5);
            hand(p,chair,Direction.EAST,.2,true);
            h.assertTrue(f.in.getBlockState(chair).getBlock() instanceof HouseholdFurnitureBlock&&f.in.isEmptyBlock(corridor),"pushed into the corridor it would cut it in two and shut the reader in behind it");
            open.addAll(Set.of(new BlockPos(5,0,-13),new BlockPos(5,0,-12),new BlockPos(4,0,-12)));open.addAll(cells(2,2,-16,-12));
            ground(f,2,6,-17,-11,open);
            f.in.setBlock(chair,HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.WEST),3);
            hand(p,chair,Direction.EAST,.2,true);
            h.assertTrue(f.in.isEmptyBlock(chair)&&f.in.getBlockState(corridor).getBlock() instanceof HouseholdFurnitureBlock,"with a way round, it goes");
        });
    }

    private static final class FurnitureCheck{
        static boolean table(BlockState s){return s.getBlock() instanceof HouseholdFurnitureBlock&&s.getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.FORMICA_TABLE;}
    }
}
