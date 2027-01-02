package io.github.knaitoe.theoldesthouse.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.RugFloorBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.opening.CompanionOrders;
import io.github.knaitoe.theoldesthouse.opening.HillaryTag;
import io.github.knaitoe.theoldesthouse.opening.OpeningRegistry;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.854 (docs/ALREADY_THERE_0_4_854.md): where somebody is set down on the other side of a door, and on their way back from it. They come to stand as they had stood before the door they opened; but of the hall they left only what
 * lies from a block under the door's foot upward is laid behind the next one, and a floor is laid there where theirs had none.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers") @PrefixGameTestTemplate(false)
public final class DoorstepTests {
    private DoorstepTests(){}
    private static LiteraryTests.Fixture fx;
    private static void done(){if(fx!=null){fx.close();fx=null;}LabyrinthDoors.clearAll();GroupCrossings.forget();}
    @AfterBatch(batch="doorstep_below") public static void belowDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_half") public static void halfDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_thin") public static void thinDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_both") public static void bothDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_hillary") public static void hillaryDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_back") public static void backDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_over") public static void overDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_well") public static void wellDone(ServerLevel l){done();}
    @AfterBatch(batch="doorstep_gravel") public static void gravelDone(ServerLevel l){done();}

    private static LiteraryTests.Fixture fixture(GameTestHelper h,List<LabyrinthPlace> places){
        done();var f=new LiteraryTests.Fixture(h);fx=f;
        for(var place:places){var s=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.level(place),new AABB(s.minX(),s.minY(),s.minZ(),s.maxX()+1,s.maxY()+1,s.maxZ()+1));}
        return f;
    }
    private static LabyrinthPlace of(String door){return LabyrinthPlace.byId(door.substring(0,door.lastIndexOf('/')));}
    private static String from(Vec3 at,BlockPos b){var r=at.subtract(Vec3.atLowerCornerOf(b));return String.format(Locale.ROOT,"[%.2f %.2f %.2f]",r.x,r.y,r.z);}
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.setNoGravity(true);return p;}
    private static void gone(LiteraryTests.Fixture f,ServerPlayer... who){for(var p:who)if(p!=null){f.players.remove(p);NativeTestPlayers.remove(p);}}
    /** One tick of a body that only stands there, and their own game's word that they have come to another dimension. */
    private static void stand(ServerPlayer p){if(!p.isAlive())return;if(p.isChangingDimension())p.hasChangedDimension();Leap.keys(p,0,false,false);}
    private static BlockPos handle(ServerPlayer p,LabyrinthData.Door d){return Hand.reaches(p,d.lower)?d.lower:Hand.reaches(p,d.lower.above())?d.lower.above():null;}
    /** For each height under a door's foot, in halves of a block, a spot somebody stands on from which their hand gets to it. */
    private static TreeMap<Double,Vec3> below(ServerPlayer p,ServerLevel l,LabyrinthData.Door d){
        var out=new TreeMap<Double,Vec3>();
        for(double up:new double[]{-.5,-1,-1.5,-2,-2.5})for(double away=.9;away<4.6&&!out.containsKey(up);away+=.25)for(double aside=-3.5;aside<3.6&&!out.containsKey(up);aside+=.25){
            var at=Vec3.atBottomCenterOf(d.lower).relative(d.facing,away).relative(d.facing.getClockWise(),aside).add(0,up,0);var box=new AABB(at.x-.3,at.y,at.z-.3,at.x+.3,at.y+1.8,at.z+.3).deflate(1e-4);
            if(!l.noCollision(box)||l.noCollision(box.move(0,-.02,0)))continue;
            SharedDoorTests.put(p,l,at);if(handle(p,d)!=null)out.put(up,at);
        }
        return out;
    }
    /** What is wrong with where somebody stands behind the way in to a place. */
    private static void judge(ServerLevel l,BlockPos b,LivingEntity p,String who,List<String> wrong){
        if(!p.isAlive()||p.level()!=l||p.getY()<b.getY()-1.01)wrong.add(who+" falls out of the hall, "+(p.isAlive()?"alive":"dead")+" at "+from(p.position(),b));
        else if(!l.noCollision(p,p.getBoundingBox().deflate(1e-4)))wrong.add(who+(p.isInWall()?" stands in a wall at ":" stands in a block at ")+from(p.position(),b));
        else if(!SharedDoorTests.toTheDoor(l,b,p))wrong.add(who+" does not get to the door from "+from(p.position(),b));
    }

    private record Crossing(String door,Vec3 at,double below,LabyrinthPlace to){}
    /** A stair leads up to these doors, or a channel runs past, and a hand gets to them from a step farther down. Whoever opened one from there was set into the floor behind the next, or under it, and out of doors nothing is under that. */
    @GameTest(template="empty",batch="doorstep_below",timeoutTicks=16000) public static void whoeverOpensADoorFromBelowItsFootStandsBehindTheNext(GameTestHelper h){
        var doors=List.of("spiral_stair/far","rising_stair/far","truant_lift/far","flooded_passage/far","truant_chalk/far","yard_survey/far");var to=List.of(LabyrinthPlace.YARD_DITCH,LabyrinthPlace.SERVICE_LIFT);
        var places=new ArrayList<>(to);for(var d:doors)places.add(of(d));var f=fixture(h,places);var server=f.in.getServer();var wrong=new ArrayList<String>();
        var all=new ArrayDeque<Crossing>();ServerPlayer[] p={null};Crossing[] now={null};int[] n={0,0};boolean[] built={false};
        h.onEachTick(()->{
            if(!f.chunks.ready())return;
            if(!built[0]){built[0]=true;for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                p[0]=reader(h,f,"below_looks");for(var id:doors){var d=f.data().door(id);var spots=below(p[0],f.level(of(id)),d);if(spots.isEmpty())h.fail("nobody gets to "+id+" from below its foot");
                    for(var at:new java.util.TreeSet<>(List.of(spots.firstKey(),spots.lastKey())))for(var place:to)all.add(new Crossing(id,spots.get(at),at,place));}
                gone(f,p[0]);p[0]=null;return;}
            if(now[0]==null){
                if(all.isEmpty()){h.assertTrue(n[0]>=14,"they came by these doors: "+n[0]);h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong of "+n[0]+": "+String.join("; ",wrong));h.succeed();return;}
                var c=now[0]=all.poll();n[0]++;n[1]=0;var d=SharedDoorTests.sends(f,c.door,c.to);p[0]=reader(h,f,"below_"+n[0]);SharedDoorTests.put(p[0],f.level(of(c.door)),c.at);Hand.on(h,p[0],handle(p[0],d),c.door+" from "+c.below);return;}
            stand(p[0]);
            if(++n[1]<40&&p[0].isAlive())return;
            judge(f.level(now[0].to),f.base(now[0].to),p[0],now[0].door+" from "+now[0].below+" to "+now[0].to.id()+": whoever opened it",wrong);gone(f,p[0]);p[0]=null;now[0]=null;
        });
    }

    /** The same from half a step down, with somebody a few steps behind the door: the floor on that one's way is kept, and it is a whole block there. */
    @GameTest(template="empty",batch="doorstep_half",timeoutTicks=4000) public static void aFriendFromHalfAStepBelowStandsOnTheFloor(GameTestHelper h){
        var id="spiral_stair/far";var to=List.of(LabyrinthPlace.YARD_DITCH,LabyrinthPlace.SERVICE_LIFT);var places=new ArrayList<>(to);places.addAll(List.of(of(id),LabyrinthPlace.JUNCTION));var f=fixture(h,places);var server=f.in.getServer();var wrong=new ArrayList<String>();
        ServerPlayer[] a={null},b={null};Vec3[] half={null};
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
            a[0]=reader(h,f,"half_looks");half[0]=below(a[0],f.level(of(id)),f.data().door(id)).get(-.5);h.assertTrue(half[0]!=null,"a hand gets to "+id+" from half a step down");gone(f,a[0]);});
        for(var place:to)for(double back:new double[]{3,5.4})seq=seq
            .thenExecute(()->{var d=SharedDoorTests.sends(f,"junction/west",place);a[0]=reader(h,f,"half_first_"+place.id()+(int)back);SharedDoorTests.put(a[0],f.in,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,"the door of the wide hall");})
            .thenExecuteFor(10,()->stand(a[0]))
            .thenExecute(()->{var l=f.level(place);SharedDoorTests.put(a[0],l,Vec3.atBottomCenterOf(f.base(place).offset(0,0,1)).add(0,0,back));judge(l,f.base(place),a[0],"the first",wrong);
                var d=SharedDoorTests.sends(f,id,place);b[0]=reader(h,f,"half_friend_"+place.id()+(int)back);SharedDoorTests.put(b[0],f.level(of(id)),half[0]);Hand.on(h,b[0],handle(b[0],d),id+" from half a step down");})
            .thenExecuteFor(40,()->{stand(a[0]);stand(b[0]);})
            .thenExecute(()->{String where=place.id()+", the first "+back+" behind the door: ";judge(f.level(place),f.base(place),b[0],where+"the friend",wrong);judge(f.level(place),f.base(place),a[0],where+"the first",wrong);gone(f,a[0],b[0]);});
        seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong))).thenSucceed();
    }

    /** Whoever stands against something thin in their own hall, a pipe or a rail, was given the other one's wall in that cell. */
    @GameTest(template="empty",batch="doorstep_thin",timeoutTicks=4000) public static void aFriendBesideSomethingThinIsNotSetIntoAWall(GameTestHelper h){
        var to=LabyrinthPlace.SERVICE_LIFT;var places=List.of(LabyrinthPlace.TRUANT_LIFT,LabyrinthPlace.CLOCKWORK_ATTIC,to);var f=fixture(h,places);var l=f.level(to);var tb=f.base(to);var server=f.in.getServer();var wrong=new ArrayList<String>();
        ServerPlayer[] a={null},b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                var d=SharedDoorTests.sends(f,"truant_lift/far",to);a[0]=reader(h,f,"thin_first");SharedDoorTests.put(a[0],f.level(LabyrinthPlace.TRUANT_LIFT),Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,"the door of the lift");})
            .thenExecuteFor(10,()->stand(a[0]))
            .thenExecute(()->{SharedDoorTests.put(a[0],l,Vec3.atLowerCornerOf(tb).add(1.62,0,2.38));judge(l,tb,a[0],"the first",wrong);
                var d=SharedDoorTests.sends(f,"clockwork_attic/far",to);var entry=f.data().door(to.entryDoorId());b[0]=reader(h,f,"thin_friend");
                SharedDoorTests.put(b[0],f.level(LabyrinthPlace.CLOCKWORK_ATTIC),LabyrinthDoors.shifted(Vec3.atLowerCornerOf(tb).add(2,0,3.2),entry.lower,d.lower,LabyrinthDoors.rotationFrom(entry.facing,d.facing)));
                h.assertTrue(b[0].serverLevel().noCollision(b[0])&&handle(b[0],d)!=null,"the friend stands in the attic with the door in reach");Hand.on(h,b[0],handle(b[0],d),"the door of the attic");
                if(b[0].isInWall()||!l.noCollision(b[0],b[0].getBoundingBox().deflate(1e-4)))wrong.add("the friend is set into a wall at "+from(b[0].position(),tb));
                if(b[0].position().distanceTo(Vec3.atLowerCornerOf(tb).add(2,0,3.2))>.1)wrong.add("the friend does not come to stand as they stood before their own door, but at "+from(b[0].position(),tb));})
            .thenExecuteFor(20,()->{stand(a[0]);stand(b[0]);})
            .thenExecute(()->{judge(l,tb,b[0],"the friend",wrong);judge(l,tb,a[0],"the first",wrong);h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));}).thenSucceed();
    }

    /** Two friends who open two halls' doors at once: the one is not there yet as the other's hall is laid, and theirs is narrower. */
    @GameTest(template="empty",batch="doorstep_both",timeoutTicks=4000) public static void twoWhoOpenTwoDoorsAtOnceBothStandInTheOpen(GameTestHelper h){
        var to=LabyrinthPlace.YARD_DITCH;var places=List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.STRAIGHT_HALL,to);var f=fixture(h,places);var l=f.level(to);var tb=f.base(to);var server=f.in.getServer();var wrong=new ArrayList<String>();
        ServerPlayer[] p={null,null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                var wide=SharedDoorTests.sends(f,"junction/west",to);var narrow=SharedDoorTests.sends(f,"straight_hall/far",to);p[0]=reader(h,f,"both_wide");p[1]=reader(h,f,"both_narrow");
                boolean ok=false;for(double away=1;away<3.3&&!ok;away+=.2){SharedDoorTests.put(p[0],f.in,Vec3.atBottomCenterOf(wide.lower).relative(wide.facing,away).relative(wide.facing.getClockWise(),2.8));ok=f.in.noCollision(p[0])&&Hand.reaches(p[0],wide.lower);}
                h.assertTrue(ok,"a spot well aside of the wide hall's door");SharedDoorTests.put(p[1],f.in,Vec3.atBottomCenterOf(narrow.lower.relative(narrow.facing)));
                Hand.on(h,p[0],wide.lower,"the wide hall's door");Hand.on(h,p[1],narrow.lower,"the narrow hall's door");})
            .thenExecuteFor(20,()->{for(var q:p)stand(q);})
            .thenExecute(()->{judge(l,tb,p[0],"the one from the wide hall",wrong);judge(l,tb,p[1],"the one from the narrow hall",wrong);h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));}).thenSucceed();
    }

    /** Hillary is her reader's dog from the first pat on, and only a bone makes her a tamed one. Told to stay behind a door, she is somebody too. */
    @GameTest(template="empty",batch="doorstep_hillary",timeoutTicks=4000) public static void hillaryToldToStayBehindASharedDoorIsNotWalledIn(GameTestHelper h){
        var to=LabyrinthPlace.SERVICE_LIFT;var places=List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.STRAIGHT_HALL,to);var f=fixture(h,places);var l=f.in;var tb=f.base(to);var server=l.getServer();var wrong=new ArrayList<String>();
        ServerPlayer[] a={null},b={null};Wolf[] dog={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                var d=SharedDoorTests.sends(f,"junction/west",to);a[0]=reader(h,f,"hillary_reader");SharedDoorTests.put(a[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,"the door of the wide hall");})
            .thenIdle(20).thenExecuteFor(60,()->Leap.keys(a[0],90,true,false))
            .thenExecute(()->{h.assertTrue(a[0].getX()-tb.getX()-.5<-3.3,"her reader is well aside of the door: "+from(a[0].position(),tb));
                dog[0]=EntityType.WOLF.create(l);dog[0].setData(OpeningRegistry.HILLARY,new HillaryTag(a[0].getUUID(),a[0].blockPosition(),true));dog[0].setPersistenceRequired();dog[0].moveTo(a[0].position());l.addFreshEntity(dog[0]);f.extras.add(dog[0]);
                h.assertTrue(!dog[0].isTame()&&CompanionOrders.command(a[0],dog[0].getId(),CompanionOrders.Order.STAY.ordinal()),"Hillary, patted and never given a bone, stays where she is told to");
                SharedDoorTests.put(a[0],l,Vec3.atBottomCenterOf(tb.offset(0,0,-3)));})
            .thenIdle(40).thenExecute(()->{var d=SharedDoorTests.sends(f,"straight_hall/far",to);b[0]=reader(h,f,"hillary_friend");SharedDoorTests.put(b[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,b[0],d.lower,"the door of the narrow hall");})
            .thenIdle(5).thenExecute(()->{judge(l,tb,dog[0],"Hillary",wrong);if(dog[0].getHealth()<dog[0].getMaxHealth())wrong.add("she is hurt, "+dog[0].getHealth()+" of "+dog[0].getMaxHealth());h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));}).thenSucceed();
    }

    /**
     * The hall behind a door is turned with the door, and every piece in it has to turn too. Nineteen of the House's own kept looking where they had looked: behind the kitchen's side door its counters stood crosswise, and behind the side doors
     * of the hall with the washing the sheets hung across their lines. And a rug is laid of pieces that each name the sides its border runs along: in the rooms that are laid twice it was in pieces.
     */
    @GameTest(template="empty",batch="doorstep_turn") public static void everyPieceTurnsWithTheHallItStandsIn(GameTestHelper h){
        var quarter=Rotation.CLOCKWISE_90;var wrong=new ArrayList<String>();int asked=0;
        for(var block:BuiltInRegistries.BLOCK){var id=BuiltInRegistries.BLOCK.getKey(block);if(!id.getNamespace().equals(TheOldestHouse.MOD_ID))continue;var first=block.defaultBlockState();
            for(var q:first.getProperties()){
                if(q instanceof DirectionProperty side&&side.getPossibleValues().contains(Direction.NORTH)){asked++;var now=first.setValue(side,Direction.NORTH).rotate(quarter);if(!now.is(block)||now.getValue(side)!=Direction.EAST)wrong.add(id.getPath()+" by its "+q.getName());}
                else if(q.getValueClass()==Direction.Axis.class&&q.getPossibleValues().containsAll(List.of(Direction.Axis.X,Direction.Axis.Z))){@SuppressWarnings("unchecked") var axis=(Property<Direction.Axis>)q;
                    asked++;if(first.setValue(axis,Direction.Axis.X).rotate(quarter).getValue(axis)!=Direction.Axis.Z)wrong.add(id.getPath()+" by its "+q.getName());}
                else if(q instanceof BooleanProperty north&&q.getName().equals("north")&&first.hasProperty(BlockStateProperties.EAST)){asked++;
                    var was=first;for(var side:PipeBlock.PROPERTY_BY_DIRECTION.values())if(was.hasProperty(side))was=was.setValue(side,side==north);if(!was.rotate(quarter).getValue(BlockStateProperties.EAST))wrong.add(id.getPath()+" by its sides");}
                else if(q.getValueClass().isEnum()&&!sides(q,quarter).isEmpty()&&!STAY.contains(id.getPath())){asked++;for(var s:sides(q,quarter).entrySet())if(!named(q,set(first,q,s.getKey()).rotate(quarter)).equals(s.getValue())){wrong.add(id.getPath()+" by its "+q.getName());break;}}
            }
        }
        h.assertTrue(asked>200,"the House has more pieces with a front than that: "+asked);
        // The fours on the counting stair hang flat on the wall the doors are in, and that is another wall behind a door that looks south.
        var four=HazardBlock.of(HazardBlock.Kind.NUMBER_FOUR).rotate(LabyrinthDoors.rotationFrom(Direction.WEST,Direction.SOUTH)).getShape(h.getLevel(),BlockPos.ZERO).bounds();
        if(four.maxZ>.13||four.maxX-four.minX<.9)wrong.add("the four beside a landing's door, which hangs at "+four);
        h.assertTrue(wrong.isEmpty(),wrong.size()+" do not turn: "+String.join("; ",wrong));h.succeed();
    }
    /** These stand before doors whose hall is laid behind the next one as it stands, and have no states for any other way round: fire doors and two tables. */
    private static final Set<String> STAY=Set.of("fire_door","seance_table","trailer_supper_table");
    private static final List<String> SIDES=List.of("north","east","south","west");
    /** Of the values that name one side or two (north_east), what each is after the turn. */
    private static TreeMap<String,Set<String>> sides(Property<?> q,Rotation by){
        var out=new TreeMap<String,Set<String>>();for(var v:q.getPossibleValues()){var of=List.of(((StringRepresentable)v).getSerializedName().split("_"));if(SIDES.containsAll(of)){var now=new TreeSet<String>();for(var side:of)now.add(by.rotate(Direction.byName(side)).getName());out.put(String.join("_",of),now);}}
        return out;
    }
    private static <V extends Comparable<V>> BlockState set(BlockState s,Property<V> q,String value){return s.setValue(q,q.getValue(value).orElseThrow());}
    private static Set<String> named(Property<?> q,BlockState s){return new TreeSet<>(List.of(((StringRepresentable)s.getValue(q)).getSerializedName().split("_")));}

    /** Floors and ceilings that are whole blocks of one picture, and that picture runs one way: a runner between its borders, the partitions' tracks, the lines of a road, the halls' own boards and beams. */
    private static final List<String> ONE_WAY=List.of("life_hall_runner","hall_bedroom_runner","off_season_runner","longer_runner","waxworks_runner","vacant_stair_carpet","fold_track","fold_track_worn","fold_ceiling_track",
        "state_route_edge_white_s","state_route_edge_white_n","state_route_dash_n","state_route_edge_yellow_n","state_route_edge_yellow_s","hall_floor","hall_floor_x","hall_floor_worn","hall_floor_worn_x","hall_stair_worn",
        "hall_bedroom_floor","hall_stacks_floor","hall_stacks_ceiling","hall_atrium_deck","hall_laundry_ceiling");
    /** A runner laid along its hall lay in stripes across it behind a door that looks another way, the partitions' tracks in dashes, and a road had its lines a lane's edge off. */
    @GameTest(template="empty",batch="doorstep_turn") public static void whatRunsOneWayRunsThatWayBehindADoor(GameTestHelper h){
        var wrong=new ArrayList<String>();
        for(var name:ONE_WAY){var first=BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,name)).defaultBlockState();
            for(var by:List.of(Rotation.CLOCKWISE_90,Rotation.CLOCKWISE_180,Rotation.COUNTERCLOCKWISE_90)){int is=Math.floorMod(drawn(first.rotate(by))-drawn(first),360),want=by.ordinal()*90;if(is!=want){wrong.add(name+" lies turned by "+is+" where its hall is by "+want);break;}}}
        // A rug's ends are woven otherwise than its sides. Turned with its hall it is the same rug: each piece shows the picture it had, turned.
        for(var tone:RugFloorBlock.Tone.values()){var not=new ArrayList<String>();for(var rim:RugFloorBlock.Rim.values()){var piece=HouseBlocks.RUG_FLOOR.get().defaultBlockState().setValue(RugFloorBlock.TONE,tone).setValue(RugFloorBlock.RIM,rim);
                for(var by:List.of(Rotation.CLOCKWISE_90,Rotation.CLOCKWISE_180,Rotation.COUNTERCLOCKWISE_90)){var now=piece.rotate(by);if(!picture(now).equals(picture(piece))||Math.floorMod(drawn(now)-drawn(piece),360)!=by.ordinal()*90){not.add(rim.getSerializedName());break;}}}
            if(!not.isEmpty())wrong.add("the "+tone.getSerializedName()+" rug, its pieces "+not);}
        // Which row of the workshop's tall window a pane is in is kept as a side; behind a door the sky had come out at the bottom of it.
        for(var side:Direction.Plane.HORIZONTAL){var pane=VignetteInteriorBlock.of(VignetteInteriorBlock.Kind.WORKSHOP_PANES,side);if(pane.rotate(Rotation.CLOCKWISE_90)!=pane)wrong.add("the workshop's window, a pane of its "+side+" row");}
        // The candle stands at the wall's end of its table, not in the middle of it.
        var candle=BarBoothBlock.of(BarBoothBlock.Kind.CANDLE,Direction.NORTH,0);var there=candle.rotate(Rotation.CLOCKWISE_90);var box=there.getShape(h.getLevel(),BlockPos.ZERO).bounds();
        if(drawn(there)!=90||Math.abs(box.minZ-1/16D)>.01||Math.abs(box.minX-6/16D)>.01)wrong.add("the candle on a booth's table, drawn turned by "+drawn(there)+", at "+box);
        h.assertTrue(wrong.isEmpty(),wrong.size()+" lie as they lay at home: "+String.join("; ",wrong));h.succeed();
    }
    /** By how much the picture of this state is turned, as its file says. */
    private static int drawn(BlockState s){var one=look(s);return one.has("y")?one.get("y").getAsInt():0;}
    private static String picture(BlockState s){return look(s).get("model").getAsString();}
    private static JsonObject look(BlockState s){
        var id=BuiltInRegistries.BLOCK.getKey(s.getBlock());var key=new ArrayList<String>();for(var q:s.getProperties())key.add(q.getName()+"="+named(q,s,0));key.sort(Comparator.naturalOrder());
        try(var in=TheOldestHouse.class.getResourceAsStream("/assets/"+id.getNamespace()+"/blockstates/"+id.getPath()+".json")){
            var one=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("variants").get(String.join(",",key));
            return (one.isJsonArray()?one.getAsJsonArray().get(0):one).getAsJsonObject();
        }catch(java.io.IOException e){throw new IllegalStateException(id.toString(),e);}
    }
    private static <V extends Comparable<V>> String named(Property<V> q,BlockState s,int none){return q.getName(s.getValue(q));}

    /**
     * Whoever turns back without having gone in is before the door they came by again after six blocks, where they would be had they walked there. Where that hall has a hole they had walked on a floor that is only laid behind the next door,
     * and were set over the drop. (Behind a story's way on one goes back to the door that led into the story.)
     */
    @GameTest(template="empty",batch="doorstep_back",timeoutTicks=12000) public static void whoeverTurnsBackIsNotSetOverADrop(GameTestHelper h){
        var doors=List.of("spiral_walkway/far","fractured_walkway/far","rising_stair/far","turning_stair/far","clockwork_attic/far","truant_ledge/far","atrium_hall/balcony");var to=LabyrinthPlace.SERVICE_LIFT;var places=new ArrayList<LabyrinthPlace>();places.add(to);for(var d:doors)places.add(of(d));
        var f=fixture(h,places);var server=f.in.getServer();var l=f.level(to);var tb=f.base(to);var wrong=new ArrayList<String>();var left=new ArrayDeque<>(doors);ServerPlayer[] p={null};String[] now={null};int[] n={0,0,0};boolean[] built={false};
        h.onEachTick(()->{
            if(!f.chunks.ready())return;
            if(!built[0]){built[0]=true;for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);return;}
            if(now[0]==null){
                if(left.isEmpty()){h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));h.succeed();return;}
                var id=now[0]=left.poll();n[0]++;n[1]=n[2]=0;var d=f.data().door(id);var entry=f.data().door(to.entryDoorId());var from=f.level(of(id));LabyrinthDoors.layBehind(from,d,l,entry,to,null);
                // The nearest spot to the middle, six blocks back, that is over a drop in the hall they came from.
                var back=LabyrinthDoors.rotationFrom(entry.facing,d.facing);var box=new BoundingBox(tb.getX()-7,tb.getY()-1,tb.getZ()+2,tb.getX()+7,tb.getY()+7,tb.getZ()+17);var reached=OnFoot.from(l,box,entry.lower.relative(entry.facing)).reached();
                var spot=reached.stream().filter(s->s.z()==entry.lower.getZ()+6&&reached.contains(new OnFoot.Spot(s.x(),s.z()-1,s.y()))&&drop(from,LabyrinthDoors.shifted(new Vec3(s.x()+.5,s.y(),s.z()+.5),entry.lower,d.lower,back))>3.3)
                    .min(Comparator.comparingInt(s->Math.abs(s.x()-entry.lower.getX()))).orElse(null);
                if(spot==null){h.fail(id+": nobody gets over a drop there");return;}
                p[0]=reader(h,f,"back_"+n[0]);f.data().pushReturn(p[0].getUUID(),new LabyrinthData.Waypoint(from.dimension(),Vec3.atBottomCenterOf(d.lower),d.facing.toYRot(),true));
                SharedDoorTests.put(p[0],l,new Vec3(spot.x()+.5,spot.y(),spot.z()-.5));return;}
            var id=now[0];var d=f.data().door(id);var there=f.level(of(id));boolean home=p[0].level()==there&&p[0].position().distanceToSqr(Vec3.atCenterOf(d.lower))<400;
            if(p[0].isChangingDimension())p[0].hasChangedDimension();
            if(!home&&n[2]==0){if(++n[1]>60){wrong.add(id+": whoever walks back is never before the door again, at "+from(p[0].position(),tb));gone(f,p[0]);p[0]=null;now[0]=null;return;}Leap.keys(p[0],0,true,false);return;}
            if(p[0].isAlive())Leap.keys(p[0],0,false,false);
            if(++n[2]<40&&p[0].isAlive())return;
            if(!p[0].isAlive()||p[0].getY()<d.lower.getY()-3.3)wrong.add(id+": set over a drop, "+(p[0].isAlive()?"alive":"dead")+" at "+from(p[0].position(),d.lower)+" from the door");
            gone(f,p[0]);p[0]=null;now[0]=null;
        });
    }
    /**
     * 0.4.855: whoever steps back out through the doorway is right before the door they had come by. Behind the deep header tanks that is over a pit, and a friend on the landing may have let its platform down meanwhile: they were set
     * over a drop of five. They come out on the near side of it.
     */
    @GameTest(template="empty",batch="doorstep_over",timeoutTicks=4000) public static void whoeverStepsBackOutHasGroundUnderThemWhereThePlatformIsDown(GameTestHelper h){
        var id="header_tanks/far";var to=LabyrinthPlace.SERVICE_LIFT;var f=fixture(h,List.of(to,of(id)));var server=f.in.getServer();var l=f.level(to);var tb=f.base(to);ServerPlayer[] p={null};int[] n={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{for(var place:List.of(to,of(id)))h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                var d=f.data().door(id);var from=f.level(of(id));h.assertTrue(drop(from,Vec3.atBottomCenterOf(d.lower.relative(d.facing)))>4,"the far platform is down");LabyrinthDoors.layBehind(from,d,l,f.data().door(to.entryDoorId()),to,null);
                p[0]=reader(h,f,"over_the_pit");f.data().pushReturn(p[0].getUUID(),new LabyrinthData.Waypoint(from.dimension(),Vec3.atBottomCenterOf(d.lower),d.facing.toYRot(),true));SharedDoorTests.put(p[0],l,Vec3.atBottomCenterOf(tb.offset(0,0,-1)));})
            .thenExecuteFor(10,()->stand(p[0])).thenExecute(()->Hand.on(h,p[0],f.data().door(to.entryDoorId()).lower,"the door they have come in by"))
            .thenWaitUntil(()->{var d=f.data().door(id);boolean home=p[0].position().distanceToSqr(Vec3.atCenterOf(d.lower))<200;if(!home){h.assertTrue(++n[0]<80,"they are never back in the tanks: "+from(p[0].position(),tb));Leap.keys(p[0],0,true,false);}h.assertTrue(home,"on their way out through the doorway");})
            .thenExecuteFor(40,()->stand(p[0])).thenExecute(()->{var d=f.data().door(id);h.assertTrue(p[0].isAlive()&&p[0].getY()>d.lower.getY()-1,"back from the door they stand on solid ground: "+from(p[0].position(),d.lower)+" from it");}).thenSucceed();
    }
    /**
     * 0.4.855: nothing is laid farther down than the floor, and where a hall has a well, a ditch or an edge before its door, whatever lay there already was left: squares of the floors of other halls. What is laid there is a floor of that
     * hall's own, whichever had been laid there before it.
     */
    @GameTest(template="empty",batch="doorstep_well",timeoutTicks=6000) public static void noOtherHallsFloorShowsWhereOneHasAWell(GameTestHelper h){
        var doors=List.of("atrium_hall/balcony","state_route/onward","tall_grass/onward","spiral_walkway/far","counting_stair/landing_7","tether/onward","flooded_passage/far","plain/onward");var before=List.of("folding_room/far","turning_stair/far");
        var into=List.of(LabyrinthPlace.SERVICE_LIFT,LabyrinthPlace.YARD_DITCH);var places=new ArrayList<>(into);for(var d:before)places.add(of(d));for(var d:doors)places.add(of(d));
        var f=fixture(h,places);var server=f.in.getServer();var wrong=new ArrayList<String>();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);}).thenExecute(()->{
            for(var to:into)for(var id:doors){
                var entry=f.data().door(to.entryDoorId());var l=f.level(to);var laid=new ArrayList<List<BlockState>>();
                for(var other:before){
                    for(var one:List.of(other,id))LabyrinthDoors.layBehind(f.level(of(one)),f.data().door(one),l,entry,to,null);
                    var rows=new ArrayList<BlockState>();for(int k=0;k<=16;k++)for(int s=-7;s<=7;s++)rows.add(l.getBlockState(entry.lower.offset(s,-1,k)));
                    laid.add(rows);
                }
                int differ=0,strange=0;var kinds=new TreeSet<String>();
                // All that stands in that hall, and as far under its floor as somebody sees.
                var own=new java.util.HashSet<net.minecraft.world.level.block.Block>();var d=f.data().door(id);var from=f.level(of(id));var side=d.facing.getClockWise();
                for(int k=0;k<=16;k++)for(int s=-7;s<=7;s++)for(int y=-9;y<=0;y++)own.add(from.getBlockState(d.lower.relative(d.facing,k).relative(side,s).above(y)).getBlock());
                for(int i=0;i<laid.get(0).size();i++){
                    if(laid.get(0).get(i)!=laid.get(1).get(i)){differ++;for(var rows:laid)kinds.add(BuiltInRegistries.BLOCK.getKey(rows.get(i).getBlock()).getPath());}
                    else if(to==LabyrinthPlace.SERVICE_LIFT&&!own.contains(laid.get(0).get(i).getBlock())){strange++;kinds.add(BuiltInRegistries.BLOCK.getKey(laid.get(0).get(i).getBlock()).getPath());}
                }
                if(differ+strange>0)wrong.add(id+" behind "+to.id()+"'s door: "+differ+" squares of another hall's floor, "+strange+" of what that hall has nowhere, "+kinds);
            }
            h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));
        }).thenSucceed();
    }
    /**
     * 0.4.855: gravel and sand lie on the ground they have at home. Behind the way in to many places out of doors there is none, and it fell away a moment after it had been laid there, with whoever had come by that hall.
     */
    @GameTest(template="empty",batch="doorstep_gravel",timeoutTicks=12000) public static void nobodyFallsWithAFloorOfGravel(GameTestHelper h){
        var doors=List.of("yard_flood/far","yard_storm_field/far","yard_turnaround/far","yard_long_drive/far");var stories=List.of("camp_blood/onward","state_route/onward","growing_things/onward","plain/onward","shallows/onward","preserved_cave/onward");
        var to=LabyrinthPlace.YARD_DITCH;var places=new ArrayList<LabyrinthPlace>(List.of(to));for(var d:doors)places.add(of(d));for(var d:stories)places.add(of(d));
        var f=fixture(h,places);var server=f.in.getServer();var l=f.level(to);var b=f.base(to);var wrong=new ArrayList<String>();var all=new ArrayDeque<Crossing>();var left=new ArrayDeque<>(stories);
        ServerPlayer[] p={null};Crossing[] now={null};String[] laid={null};int[] n={0,0,0};boolean[] built={false};var floor=new ArrayList<BlockPos>();
        h.onEachTick(()->{
            if(!f.chunks.ready())return;
            if(!built[0]){built[0]=true;for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                // Right before the door, and on the gravel nearest to it from which a hand gets to the door.
                p[0]=reader(h,f,"gravel_looks");for(var id:doors){var d=f.data().door(id);var from=f.level(of(id));all.add(new Crossing(id,Vec3.atBottomCenterOf(d.lower.relative(d.facing)),0,to));Vec3 on=null;
                    for(int away=1;away<=4&&on==null;away++)for(int aside:new int[]{0,1,-1,2,-2,3,-3})if(on==null){var at=d.lower.relative(d.facing,away).relative(d.facing.getClockWise(),aside);if(!(from.getBlockState(at.below()).getBlock() instanceof Fallable)||!from.noCollision(p[0].getDimensions(p[0].getPose()).makeBoundingBox(Vec3.atBottomCenterOf(at))))continue;
                        SharedDoorTests.put(p[0],from,Vec3.atBottomCenterOf(at));if(handle(p[0],d)!=null)on=Vec3.atBottomCenterOf(at);}
                    if(on!=null){all.add(new Crossing(id,on,0,to));n[2]++;}}
                h.assertTrue(n[2]>=2,"doors that somebody opens from the gravel: "+n[2]);gone(f,p[0]);p[0]=null;return;}
            if(now[0]==null&&laid[0]==null){
                if(all.isEmpty()&&left.isEmpty()){h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong of "+n[0]+": "+String.join("; ",wrong));h.succeed();return;}
                n[0]++;n[1]=0;floor.clear();
                if(!all.isEmpty()){var c=now[0]=all.poll();var d=SharedDoorTests.sends(f,c.door,to);p[0]=reader(h,f,"gravel_"+n[0]);SharedDoorTests.put(p[0],f.level(of(c.door)),c.at);Hand.on(h,p[0],handle(p[0],d),c.door);}
                else{var id=laid[0]=left.poll();LabyrinthDoors.layBehind(f.level(of(id)),f.data().door(id),l,f.data().door(to.entryDoorId()),to,null);}
                for(int x=-7;x<=7;x++)for(int z=1;z<=17;z++)if(l.getBlockState(b.offset(x,-1,z)).isCollisionShapeFullBlock(l,b.offset(x,-1,z)))floor.add(b.offset(x,-1,z));
                return;}
            if(p[0]!=null)stand(p[0]);
            if(++n[1]<60&&(p[0]==null||p[0].isAlive()))return;
            var what=now[0]==null?laid[0]:now[0].door+", opened from "+from(now[0].at,f.data().door(now[0].door).lower);
            if(p[0]!=null){judge(l,b,p[0],what+": whoever opened it",wrong);gone(f,p[0]);p[0]=null;}
            long fell=floor.stream().filter(at->l.getBlockState(at).getCollisionShape(l,at).isEmpty()).count();if(fell>0)wrong.add(what+": "+fell+" squares of the floor fell away");
            now[0]=null;laid[0]=null;
        });
    }
    private static double drop(ServerLevel l,Vec3 at){return -Entity.collideBoundingBox(null,new Vec3(0,-100,0),new AABB(at.x-.3,at.y,at.z-.3,at.x+.3,at.y+1.8,at.z+.3),l,List.of()).y;}
}
