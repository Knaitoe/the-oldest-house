package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** 0.4.803, the Room Above: the steps overhead ahead of a reader, a knock, standing still, crouching, the cracks and the holes. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class RoomAboveTests {
    private RoomAboveTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.ROOM_ABOVE;
    private static RoomAbove.Event run(RoomAbove.Occupant o,int reader,boolean crouch,boolean still,int ticks,List<RoomAbove.Event> seen){
        var r=RandomSource.create(7);RoomAbove.Event last=RoomAbove.Event.NONE;
        for(int i=0;i<ticks;i++){last=RoomAbove.step(o,reader,crouch,still,r);if(seen!=null)seen.add(last);}
        return last;
    }

    /** "Footsteps cross", "chair legs scrape overhead": the steps keep ahead of a reader, and a chair scrapes where they stop. */
    @GameTest(template="empty",batch="above_rules")
    public static void theStepsKeepAhead(GameTestHelper h){
        for(int i=1;i<RoomAbove.PATH.size();i++){var a=RoomAbove.PATH.get(i-1);var b=RoomAbove.PATH.get(i);
            h.assertTrue(Math.abs(a[0]-b[0])+Math.abs(a[1]-b[1])==1,"the line goes a cell at a time: "+i);}
        h.assertTrue(HallwayVariants.deep(P)&&!HallwayVariants.hazard(P)&&HallwayVariants.firstDepth(P)==16&&LabyrinthPacing.ordinary(P),"a deep hall, not a hazard");
        var o=new RoomAbove.Occupant(0);var seen=new ArrayList<RoomAbove.Event>();
        run(o,5,false,false,(RoomAbove.LEAD+5)*RoomAbove.WALK+4,seen);
        h.assertTrue(o.at==5+RoomAbove.LEAD,"the steps keep "+RoomAbove.LEAD+" ahead: "+o.at);
        int steps=Collections.frequency(seen,RoomAbove.Event.STEP),scrape=seen.indexOf(RoomAbove.Event.SCRAPE);
        h.assertTrue(steps==5+RoomAbove.LEAD&&scrape>seen.lastIndexOf(RoomAbove.Event.STEP),"each cell a step, then a chair scrapes: "+steps+" "+scrape);
        h.assertTrue(run(o,5,false,false,3,null)==RoomAbove.Event.STAND,"and then it stands");
        h.succeed();
    }

    /** A knock stops the steps; after a while they come, faster, to stand right over the reader, and stay until the reader moves on. */
    @GameTest(template="empty",batch="above_rules")
    public static void aKnockBringsThem(GameTestHelper h){
        var o=new RoomAbove.Occupant(12);o.knock=RoomAbove.PAUSE;
        run(o,2,false,false,RoomAbove.PAUSE-1,null);
        h.assertTrue(o.at==12&&!o.summoned,"stopped while the knock is answered with nothing");
        run(o,2,false,false,1+10*RoomAbove.HURRY+2,null);
        h.assertTrue(o.at==2&&o.summoned&&o.arrived,"then straight over the reader: "+o.at);
        run(o,4,false,false,40,null);
        h.assertTrue(o.at==4,"it stays over them as they shuffle: "+o.at);
        run(o,12,false,false,(RoomAbove.LEAD+12)*RoomAbove.WALK,null);
        h.assertTrue(!o.summoned&&o.at==12+RoomAbove.LEAD,"once they move on it goes back to keeping ahead: "+o.at);
        h.succeed();
    }

    /** Standing still a long while brings the chair over; crouching, the reader is not followed. */
    @GameTest(template="empty",batch="above_rules")
    public static void stillnessAndQuiet(GameTestHelper h){
        var o=new RoomAbove.Occupant(13);var seen=new ArrayList<RoomAbove.Event>();
        run(o,10,false,true,4*RoomAbove.WALK+2,seen);
        h.assertTrue(o.at==10&&seen.contains(RoomAbove.Event.SCRAPE),"the chair is drawn up right over a reader who stands still: "+o.at);
        var q=new RoomAbove.Occupant(13);
        int over=0;
        for(int t=0;t<600;t++){var e=RoomAbove.step(q,10,true,false,RandomSource.create(t));h.assertTrue(Math.abs(q.wanderTo-10)>RoomAbove.LEAD,"the steps wander off from a crouching reader: "+q.wanderTo);
            if(e==RoomAbove.Event.STAND&&Math.abs(q.at-10)<=RoomAbove.LEAD)over++;}
        h.assertTrue(over==0,"and never stop over them: "+over);
        h.succeed();
    }

    /** In the world: the ceiling over the corridor is lath that can be knocked on; it cracks where they stand; the holes show the
     * underside of furniture resting on the floor above; and two readers each have their own. */
    @GameTest(template="empty",batch="above_world",timeoutTicks=2400)
    public static void theCeilingAndTheHoles(GameTestHelper h){
        var server=h.getLevel().getServer();var level=HouseTestLevel.get(server,NovelRooms.dimension(P));
        var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);var origin=new BlockPos(140000,80,140000);
        var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
        var store=server.overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
        var b=LabyrinthPlaces.base(origin,P);var r=P.room();var chunks=new NativeTestChunks();var readers=new ArrayList<ServerPlayer>();
        chunks.hold(level,new AABB(b.getX()+r.minX()-2,b.getY()+r.minY()-2,b.getZ()+r.minZ()-2,b.getX()+r.maxX()+3,b.getY()+r.maxY()+3,b.getZ()+18));
        Runnable close=()->{for(var p:readers)NativeTestPlayers.remove(p);chunks.close();RoomAbove.forget();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);};
        h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"resident")).thenExecute(()->{
            try{
                HallwayVariants.build(level,b,P);RoomAbove.forget();
                for(var c:RoomAbove.PATH)h.assertTrue(LathCeilingBlock.is(level.getBlockState(b.offset(c[0],RoomAbove.CEILING,c[1])))||RoomAbove.HOLES.stream().anyMatch(o->o[0]==c[0]&&o[1]==c[1]),"lath over the corridor: "+c[0]+","+c[1]);
                for(var o:RoomAbove.HOLES){
                    h.assertTrue(level.getBlockState(b.offset(o[0],RoomAbove.CEILING,o[1])).isAir(),"a hole in the ceiling");
                    h.assertTrue(!level.getBlockState(b.offset(o[0],RoomAbove.CEILING+1,o[1])).isAir(),"furniture rests right over it: "+o[0]+","+o[1]);
                }
                var p=NativeTestPlayers.survival(h,"above_reader");readers.add(p);p.teleportTo(level,b.getX()+.5,b.getY(),b.getZ()-3.5,180,0);p.setNoGravity(true);
                var q=NativeTestPlayers.survival(h,"above_other");readers.add(q);q.teleportTo(level,b.getX()-4.5,b.getY(),b.getZ()-17.5,180,0);q.setNoGravity(true);
                RoomAbove.update(server);
                var op=RoomAbove.occupant(p.getUUID());var oq=RoomAbove.occupant(q.getUUID());
                h.assertTrue(op!=null&&oq!=null&&op!=oq&&op.at!=oq.at,"each reader has their own overhead");
                h.assertTrue(!RoomAbove.knock(level,b.offset(-6,RoomAbove.CEILING,-30),p),"the room above's floor away from the corridor is not knocked on");
                h.assertTrue(RoomAbove.knock(level,b.offset(0,RoomAbove.CEILING,-3),p)&&op.knock==RoomAbove.PAUSE,"a knock on the ceiling is heard");
                var c=RoomAbove.PATH.get(op.at);op.stood=RoomAbove.CRACK;RoomAbove.act(level,b,op,p,RoomAbove.Event.STAND);
                var cracked=level.getBlockState(b.offset(c[0],RoomAbove.CEILING,c[1]));
                h.assertTrue(LathCeilingBlock.is(cracked)&&cracked.getValue(LathCeilingBlock.CRACKED),"the ceiling cracks where they have stood");
                p.teleportTo(level,b.getX()+RoomAbove.CUP[0]+.5,b.getY()+RoomAbove.CEILING+1,b.getZ()+RoomAbove.CUP[1]+2.5,180,0);
                h.assertTrue(RoomAbove.steam(level,b,30)&&!RoomAbove.steam(level,b,31),"up in the room above, nobody, and the cup still steams");
            }finally{close.run();}
        }).thenSucceed();
    }

    /** Crouching keeps them off a reader however long they keep still; only a knock still brings them over. */
    @GameTest(template="empty",batch="above_rules")
    public static void crouchingKeepsThemOffEvenWhenStill(GameTestHelper h){
        var o=new RoomAbove.Occupant(13);
        for(int t=0;t<900;t++){var e=RoomAbove.step(o,10,true,true,RandomSource.create(t));
            h.assertTrue(e!=RoomAbove.Event.STAND&&e!=RoomAbove.Event.SCRAPE||Math.abs(o.at-10)>RoomAbove.LEAD,"crouched and still, they do not come to stand over the reader: at "+o.at+" tick "+t);}
        h.assertTrue(Math.abs(o.wanderTo-10)>RoomAbove.LEAD,"they wander");
        o.knock=RoomAbove.PAUSE;
        for(int t=0;t<RoomAbove.PAUSE+RoomAbove.HURRY*30;t++)RoomAbove.step(o,10,true,true,RandomSource.create(t));
        h.assertTrue(o.at==10,"a knock still brings them: "+o.at);
        h.succeed();
    }
    /** Four readers in the corridor, four sets of steps overhead: steps together in one place are heard as one, and never more than
     *  {@link RoomAbove#LOUDEST} sounds at once, wherever they are; each occupant still keeps to its own reader. */
    @GameTest(template="empty",batch="above_sounds",timeoutTicks=2400)
    public static void manyStepsOverheadStayBounded(GameTestHelper h){
        var server=h.getLevel().getServer();var level=HouseTestLevel.get(server,NovelRooms.dimension(P));
        var origin=new BlockPos(141000,80,141000);var b=LabyrinthPlaces.base(origin,P);var r=P.room();var chunks=new NativeTestChunks();var readers=new ArrayList<ServerPlayer>();
        chunks.hold(level,new AABB(b.getX()+r.minX()-2,b.getY()+r.minY()-2,b.getZ()+r.minZ()-2,b.getX()+r.maxX()+3,b.getY()+r.maxY()+3,b.getZ()+18));
        h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"resident")).thenExecute(()->{
            try{
                HallwayVariants.build(level,b,P);RoomAbove.forget();
                for(int i=0;i<4;i++){var p=NativeTestPlayers.survival(h,"above_four_"+i);readers.add(p);p.teleportTo(level,b.getX()+.5,b.getY(),b.getZ()-3.5,180,0);p.setNoGravity(true);}
                int sounded=0;for(var p:readers){var o=new RoomAbove.Occupant(5);if(RoomAbove.act(level,b,o,p,RoomAbove.Event.STEP))sounded++;}
                h.assertTrue(sounded==1,"four steps in one place at once are heard as one: "+sounded);
            }finally{for(var p:readers)NativeTestPlayers.remove(p);readers.clear();}
        }).thenIdle(1).thenExecute(()->{
            try{
                for(int i=0;i<4;i++){var p=NativeTestPlayers.survival(h,"above_spread_"+i);readers.add(p);p.teleportTo(level,b.getX()+.5,b.getY(),b.getZ()-3.5,180,0);p.setNoGravity(true);}
                int sounded=0;for(int i=0;i<readers.size();i++){var o=new RoomAbove.Occupant(Math.min(RoomAbove.PATH.size()-1,i*6));if(RoomAbove.act(level,b,o,readers.get(i),RoomAbove.Event.STEP))sounded++;}
                h.assertTrue(sounded>=2&&sounded<=RoomAbove.LOUDEST,"apart, more than one, but bounded: "+sounded);
            }finally{for(var p:readers)NativeTestPlayers.remove(p);chunks.close();RoomAbove.forget();}
        }).thenSucceed();
    }
    /** "Without predicting every step": each occupant keeps its own distance ahead and now and then stops a moment, but always comes to
     *  keep ahead of its reader; a knock still brings it over them. */
    @GameTest(template="empty",batch="above_rules")
    public static void eachOccupantKeepsAheadInItsOwnWay(GameTestHelper h){
        var leads=new HashSet<Integer>();
        for(int seed=0;seed<40;seed++){var r=RandomSource.create(seed);var o=RoomAbove.Occupant.of(20,r);leads.add(o.lead);
            h.assertTrue(Math.abs(o.lead-RoomAbove.LEAD)<=1,"a step nearer or further at most: "+o.lead);
            for(int i=0;i<600;i++)RoomAbove.step(o,10,false,false,r);
            h.assertTrue(o.at==10+o.lead,"it comes to keep ahead of them: "+o.at+" lead "+o.lead);
            o.knock=RoomAbove.PAUSE;for(int i=0;i<600;i++)RoomAbove.step(o,10,false,false,r);
            h.assertTrue(o.at==10,"a knock brings it over them");}
        h.assertTrue(leads.size()>1,"not every occupant the same: "+leads);
        h.succeed();
    }
}
