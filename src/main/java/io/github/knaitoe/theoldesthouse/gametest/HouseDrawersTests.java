package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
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
    @GameTest(template="empty",batch="house_drawers_hub",timeoutTicks=300)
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

    /** Every case good the House has put on its plain ground holds something, no two in a place the same, four things in all. */
    @GameTest(template="empty",batch="house_drawers_every_piece",timeoutTicks=600)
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
}
