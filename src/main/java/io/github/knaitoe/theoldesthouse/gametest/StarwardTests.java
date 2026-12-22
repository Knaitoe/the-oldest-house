package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.812, Starward (docs/STARWARD_0_4_812.md): the course dealt after Tether, built whole, every jump on it within the suit's reach, a
 * run timed from the ledge to the far deck, the clips and the line back, the drifting wreckage, the board, more than one reader on the
 * same course, and the shooting stars.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_starward") @PrefixGameTestTemplate(false)
public final class StarwardTests {
    private StarwardTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.STARWARD;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){SceneInstances.fixtureCap(null);if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+StarwardCourse.WEST,b.getY()+StarwardCourse.BOTTOM,b.getZ()+StarwardCourse.NORTH,b.getX()+StarwardCourse.EAST+1,b.getY()+StarwardCourse.TOP+1,b.getZ()+StarwardCourse.SOUTH+1);}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the course is resident"))
            .thenExecute(()->{f.build(P);OnwardDoors.install(l,f.base(P),P);})).thenSucceed();
    }
    private static Vec3 rel(ServerPlayer p){return p.position().subtract(Vec3.atLowerCornerOf(LiteraryVignettes.base(p,P)));}
    private static void put(ServerPlayer p,Vec3 r){var b=LiteraryVignettes.base(p,P);p.teleportTo(p.serverLevel(),b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z,180,0);p.setDeltaMovement(Vec3.ZERO);}
    private static CompoundTagView own(ServerPlayer p){return new CompoundTagView(LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),P));}
    private record CompoundTagView(net.minecraft.nbt.CompoundTag t){}
    private static boolean suited(ServerPlayer p){
        var g=p.getAttribute(Attributes.GRAVITY).getModifier(Starward.GRAVITY_ID);var j=p.getAttribute(Attributes.JUMP_STRENGTH).getModifier(Starward.JUMP_ID);
        return g!=null&&Math.abs(g.amount()-Starward.GRAVITY)<1e-6&&j!=null&&Math.abs(j.amount()-Starward.JUMP)<1e-6;
    }
    private static boolean use(ServerPlayer p,BlockPos rel){var at=LiteraryVignettes.base(p,P).offset(rel);return Starward.use(p,at,p.serverLevel().getBlockState(at));}

    @AfterBatch(batch="starward_wired_and_dealt_after_tether") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="starward_every_jump_is_within_reach") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="starward_built_whole") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="starward_a_run_from_ledge_to_deck") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_wreckage_drifts") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="starward_two_readers_one_course") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="starward_shooting_stars") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_record_in_the_stars") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_card_shows_the_board") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_dock_walls_are_whole") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="starward_clip_and_fall_lines_are_read") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="starward_a_fall_is_caught_below_the_last_pad") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_ledge_clip_starts_over") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="starward_after_the_finish_a_fall_is_back_on_the_deck") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="starward_time_away_is_not_counted") public static void done14(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_course_says_reel_and_ledge") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="starward_the_course_is_its_own") public static void done16(ServerLevel l){close();}

    /**
     * The record holder's name, written in stars ahead of the course with their time under it (the owner: "maybe have the highest
     * score player name written in the stars? so players can share that competition"): one star for every lit point of each letter,
     * high in the sky to the north, reading left to right as a reader faces it; none before there is a record. The server tells each
     * reader on the course who holds it, and the message crosses whole.
     */
    @GameTest(template="empty",batch="starward_the_record_in_the_stars",timeoutTicks=200)
    public static void theRecordInTheStars(GameTestHelper h){
        h.assertTrue(StarwardSky.writing("",0).length==0,"no record, nothing written");
        String name="Ab_9";int lit=0;for(char c:name.toCharArray())for(int x=0;x<StarFont.WIDE;x++)for(int y=0;y<StarFont.HIGH;y++)if(StarFont.lit(c,x,y))lit++;
        int time=0;for(char c:StarwardTexts.time(1286).toCharArray())for(int x=0;x<StarFont.WIDE;x++)for(int y=0;y<StarFont.HIGH;y++)if(StarFont.lit(c,x,y))time++;
        var w=StarwardSky.writing(name,1286);
        h.assertTrue(w.length==4*(lit+time),"a star for every lit point of the name and the time: "+w.length/4+" not "+(lit+time));
        for(char c:"ABCXYZ0189_:.".toCharArray())h.assertTrue(StarFont.known(c),"the font has "+c);
        double nameLeft=1e9,nameRight=-1e9;
        for(int i=0;i<w.length;i+=4){h.assertTrue(w[i+1]>.3&&w[i+2]<-.5,"high in the sky, to the north: "+w[i]+","+w[i+1]+","+w[i+2]);
            if(w[i+3]==1){nameLeft=Math.min(nameLeft,w[i]);nameRight=Math.max(nameRight,w[i]);}}
        // The first letter's stars are west of the last letter's: it reads left to right facing north.
        var first=StarwardSky.writing("L",0);var both=StarwardSky.writing("LI",0);
        double firstX=0;int n=0;for(int i=0;i<both.length;i+=4)if(both[i+3]==1&&i/4<countLit('L')){firstX+=both[i];n++;}
        double restX=0;int m=0;for(int i=0;i<both.length;i+=4)if(both[i+3]==1&&i/4>=countLit('L')&&i/4<countLit('L')+countLit('I')){restX+=both[i];m++;}
        h.assertTrue(firstX/n<restX/m,"the first letter is to the left: "+firstX/n+" "+restX/m+" ("+first.length+")");
        var wide=StarwardSky.writing("ABCDEFGHIJKLMNOP",0);int west=-1,east=-1;
        for(int i=0;i<wide.length;i+=4)if(wide[i+3]==1){if(west<0||wide[i]<wide[west])west=i;if(east<0||wide[i]>wide[east])east=i;}
        double across=Math.toDegrees(Math.acos(new Vec3(wide[west],wide[west+1],wide[west+2]).dot(new Vec3(wide[east],wide[east+1],wide[east+2]))));
        h.assertTrue(across<=StarwardSky.WRITTEN_WIDE+2,"a long name still fits across the sky: "+across+" degrees");
        var d=new LabyrinthData();
        h.assertTrue(Starward.record(d).name().isEmpty(),"no record before a run");
        var p=new io.github.knaitoe.theoldesthouse.network.StarwardPayload("Ab_9",1286);var buf=io.netty.buffer.Unpooled.buffer();
        try{io.github.knaitoe.theoldesthouse.network.StarwardPayload.STREAM_CODEC.encode(buf,p);h.assertTrue(io.github.knaitoe.theoldesthouse.network.StarwardPayload.STREAM_CODEC.decode(buf).equals(p),"the record crosses whole");}finally{buf.release();}
        h.succeed();
    }
    private static int countLit(char c){int n=0;for(int x=0;x<StarFont.WIDE;x++)for(int y=0;y<StarFont.HIGH;y++)if(StarFont.lit(c,x,y))n++;return n;}

    /** The place: a course that keeps being dealt, outside, shared; its card and its end; dealt only once Tether is finished. */
    @GameTest(template="empty",batch="starward_wired_and_dealt_after_tether",timeoutTicks=2000)
    public static void wiredAndDealtAfterTether(GameTestHelper h){
        fixture(h);
        h.assertTrue(LabyrinthPlace.byId("starward")==P&&P.slot()==274,"the id names the place, slot 274");
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.RECURRING,"a course outside that keeps being dealt");
        h.assertTrue(!SceneInstances.copyable(P),"one course, shared by everyone who comes through its door");
        h.assertTrue(LiteraryRooms.source(P).equals(StarwardCourse.CARD)&&LiteraryRooms.ending(P).equals(StarwardCourse.AGAIN_CLIP),"its card and its end");
        var pages=LiteraryTexts.source(P).get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT).pages();
        h.assertTrue(pages.size()==2,"the course card is split over two pages");
        var text=String.join(" ",pages.stream().map(pg->pg.raw().getString()).toList());
        h.assertTrue(text.contains("clock starts")&&text.contains("Clip on")&&text.contains("optional")&&text.contains("in order to rank"),"the card's rules: "+text);
        h.assertTrue(LiteraryTexts.hint(P)!=null,"a hint on the door");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        h.assertTrue(!Starward.dealable(d,id),"not dealt before Tether is finished");
        var tether=LiteraryVignettes.personal(d,id,LabyrinthPlace.TETHER);tether.putBoolean("Completed",true);LiteraryVignettes.save(d,id,LabyrinthPlace.TETHER,tether);
        h.assertTrue(Starward.dealable(d,id),"dealt once it is");
        h.succeed();
    }

    /**
     * Every jump on the course is one the suit can make: each gap from one pad to the next within a running jump's reach with room
     * to spare, no step up higher than a jump lifts, and every gap before the long leaps within a standing jump's reach too. The
     * drifting pads are checked wherever they are.
     */
    @GameTest(template="empty",batch="starward_every_jump_is_within_reach",timeoutTicks=200)
    public static void everyJumpIsWithinReach(GameTestHelper h){
        double peak=StarwardCourse.peak();
        h.assertTrue(peak>1.1&&peak<1.5,"a jump lifts a little over a block: "+peak);
        for(long t=0;t<StarwardCourse.DRIFT_TICKS*2L*StarwardCourse.DRIFT_SPAN;t+=StarwardCourse.DRIFT_TICKS){
            var pads=StarwardCourse.pads(t);int leaps=pads.size()-5;
            for(int i=0;i+1<pads.size();i++){
                var a=pads.get(i);var c=pads.get(i+1);double dh=c.y()-a.y(),gap=StarwardCourse.gap(a,c);
                h.assertTrue(dh<=1&&dh<peak-.15,"no step up higher than a jump lifts: "+a+" to "+c);
                h.assertTrue(gap>=2||gap<1e-9&&dh==1,"each gap is a jump, or the girder's bend a block up: "+gap+" from "+a+" to "+c);
                h.assertTrue(gap-.6<=StarwardCourse.reach(dh,true)*.85,"a running jump makes "+gap+" up "+dh+" from "+a+" to "+c+" (reach "+StarwardCourse.reach(dh,true)+")");
                if(i<leaps&&!drifting(a)&&!drifting(c))h.assertTrue(gap-.6<=StarwardCourse.reach(dh,false)*.95,"a standing jump makes "+gap+" up "+dh+" from "+a+" to "+c);
            }
            var last=pads.get(pads.size()-2);
            for(int i=0;i+1<pads.size();i++){var a=pads.get(i);var c=pads.get(i+1);if(!drifting(a)&&!drifting(c))continue;
                boolean standing=false;for(long u=0;u<StarwardCourse.DRIFT_TICKS*2L*StarwardCourse.DRIFT_SPAN;u+=StarwardCourse.DRIFT_TICKS){
                    var q=StarwardCourse.pads(u);if(StarwardCourse.gap(q.get(i),q.get(i+1))-.6<=StarwardCourse.reach(q.get(i+1).y()-q.get(i).y(),false)*.95)standing=true;}
                h.assertTrue(standing,"the wreckage comes near enough for a standing jump at some time: "+i);}
            h.assertTrue(StarwardCourse.gap(last,StarwardCourse.FINISH)-.6>StarwardCourse.reach(0,false),"the last leap needs a run");
        }
        h.succeed();
    }

    private static boolean drifting(StarwardCourse.Pad p){return p.y()==StarwardCourse.DRIFTING_Y&&Arrays.stream(StarwardCourse.DRIFTING_Z).anyMatch(z->z==p.zS())&&p.x1()-p.x0()==1;}

    /** The dock with the House's door and the card, its hatch open; every pad's plates; a clip on every checkpoint and on the deck;
     * the onward door in the bulkhead; nothing under the course. */
    @GameTest(template="empty",batch="starward_built_whole",timeoutTicks=4000)
    public static void builtWhole(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var l=f.level(P);var b=f.base(P);
            h.assertTrue(l.getBlockState(b.offset(0,0,1)).getBlock() instanceof DoorBlock,"the House's door in the dock's south wall");
            h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(StarwardCourse.CARD)),TetherBlock.Kind.COURSE_CARD),"the card on the dock's wall");
            h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(StarwardCourse.HATCH)),TetherBlock.Kind.HATCH_OPEN),"the dock's hatch stands open");
            for(var pad:StarwardCourse.pads(l.getGameTime())){
                boolean drifting=Arrays.stream(StarwardCourse.DRIFTING_Z).anyMatch(z->z==pad.zS())&&pad.y()==StarwardCourse.DRIFTING_Y;if(drifting)continue;
                for(int x=pad.x0();x<=pad.x1();x++)for(int z=pad.zN();z<=pad.zS();z++){var st=l.getBlockState(b.offset(x,pad.y(),z));
                    h.assertTrue(st.equals(StarwardCourse.surface(pad,x,z))||st.is(StarwardCourse.beacon()),"a plate at "+x+","+pad.y()+","+z+": "+st);}
                for(int y=pad.y()-12;y<pad.y();y++)h.assertTrue(l.getBlockState(b.offset(pad.x0(),y,pad.zN())).isAir(),"nothing under the pad at "+pad);
            }
            for(int i=0;i<StarwardCourse.CHECKPOINTS.size();i++)h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(StarwardCourse.clip(i))),TetherBlock.Kind.CLIP),"a clip on checkpoint "+(i+1));
            h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(StarwardCourse.AGAIN_CLIP)),TetherBlock.Kind.CLIP),"the clip on the finish deck");
            h.assertTrue(l.getBlockState(b.offset(StarwardCourse.ONWARD)).getBlock() instanceof DoorBlock,"the onward door in the bulkhead");
        }));
    }

    /**
     * A run: in the suit in the dock; the clock starts off the ledge; a clip on at the second checkpoint; a fall puts the reader back
     * there with the clock still going; the far deck stops it, sets their best and puts them on the board; a slower run leaves their
     * best where it was; the deck's clip takes them back to the ledge with no run going; nothing hurts them.
     */
    @GameTest(template="empty",batch="starward_a_run_from_ledge_to_deck",timeoutTicks=4000)
    public static void aRunFromLedgeToDeck(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};long[] started={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_runner",P);p[0].setNoGravity(true);
                var r=rel(p[0]);h.assertTrue(r.x>-3&&r.x<3&&r.z>-5&&r.z<1,"in the dock: "+r);
                h.assertTrue(!own(p[0]).t().contains("StartAt"),"no run before the ledge");})
            .thenIdle(2).thenExecute(()->{h.assertTrue(suited(p[0]),"the suit's weight is on them");put(p[0],StarwardCourse.spawn(0));})
            .thenIdle(2).thenExecute(()->{h.assertTrue(!own(p[0]).t().contains("StartAt"),"standing on the ledge does not start the clock");put(p[0],new Vec3(-.5,0,-14.5));})
            .thenIdle(2).thenExecute(()->{h.assertTrue(own(p[0]).t().contains("StartAt"),"off the ledge, the clock runs");started[0]=own(p[0]).t().getLong("StartAt");
                h.assertTrue(!p[0].hurt(p[0].damageSources().fall(),4)||p[0].getHealth()==p[0].getMaxHealth(),"nothing hurts on the course");
                put(p[0],StarwardCourse.spawn(1));})
            .thenIdle(2).thenExecute(()->put(p[0],StarwardCourse.spawn(2)))
            .thenIdle(2).thenExecute(()->{h.assertTrue(use(p[0],StarwardCourse.clip(1)),"the second checkpoint's clip answers");
                h.assertTrue(own(p[0]).t().getInt("Checkpoint")==2,"clipped on at checkpoint 2");
                h.assertTrue(!use(p[0],StarwardCourse.clip(0))||own(p[0]).t().getInt("Checkpoint")==2,"an earlier clip does not take them back a checkpoint");
                put(p[0],new Vec3(0,-14,-80));})
            .thenIdle(2).thenExecute(()->{var back=StarwardCourse.spawn(2);var r=rel(p[0]);
                h.assertTrue(r.distanceTo(back)<.6,"a fall puts them back at their last clip: "+r+" not "+back);
                h.assertTrue(own(p[0]).t().getLong("StartAt")==started[0],"and the clock keeps running");
                put(p[0],StarwardCourse.spawn(3));})
            .thenIdle(2).thenExecute(()->put(p[0],StarwardCourse.spawn(4)))
            .thenIdle(2).thenExecute(()->put(p[0],StarwardCourse.FINISH.middle()))
            .thenIdle(2).thenExecute(()->{var o=own(p[0]).t();
                h.assertTrue(!o.contains("StartAt")&&o.getInt("Runs")==1&&o.getInt("Best")>0,"the deck stops the clock: "+o);
                var board=Starward.board(LabyrinthData.get(p[0].server));
                h.assertTrue(board.size()==1&&board.get(0).name().equals("star_runner")&&board.get(0).ticks()==o.getInt("Best"),"and puts them on the board: "+board);
                h.assertTrue(Starward.record(LabyrinthData.get(p[0].server)).name().equals("star_runner"),"and their name is the one written in the stars");
                h.assertTrue(use(p[0],StarwardCourse.AGAIN_CLIP),"the deck's clip answers");
                h.assertTrue(rel(p[0]).distanceTo(StarwardCourse.spawn(0))<.6&&own(p[0]).t().getInt("Checkpoint")==0,"back on the ledge, from the start");
                put(p[0],new Vec3(-.5,0,-14.5));})
            .thenIdle(60).thenExecute(()->put(p[0],StarwardCourse.FINISH.middle()))
            .thenIdle(2).thenExecute(()->{var o=own(p[0]).t();var board=Starward.board(LabyrinthData.get(p[0].server));
                h.assertTrue(o.getInt("Runs")==2&&board.size()==1&&board.get(0).ticks()==o.getInt("Best")&&o.getInt("Best")<60,"a skipped-section practice run leaves the best and the board as they were: "+o+" "+board);}));
    }

    /** The wreckage drifts with the clock, the same on the course for everyone; its lane is clear where it is not. */
    @GameTest(template="empty",batch="starward_the_wreckage_drifts",timeoutTicks=4000)
    public static void theWreckageDrifts(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var seen=new HashSet<Integer>();
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_drift",P);p[0].setNoGravity(true);put(p[0],StarwardCourse.spawn(2));})
            .thenIdle(3).thenExecute(()->check(h,f,seen))
            .thenIdle(StarwardCourse.DRIFT_TICKS*3).thenExecute(()->{check(h,f,seen);h.assertTrue(seen.size()>=2,"the wreckage moved: "+seen);}));
    }
    private static void check(GameTestHelper h,LiteraryTests.Fixture f,Set<Integer> seen){
        var l=f.level(P);var b=f.base(P);long now=l.getGameTime();
        // The pads move after the tick's game tests run, so on a step boundary they may still stand where the last tick put them.
        for(int i=0;i<StarwardCourse.DRIFTING_Z.length;i++){
            int x0=StarwardCourse.driftX(i,now),x1=StarwardCourse.driftX(i,now-1);String row="";boolean atNow=true,atLast=true;
            for(int x=StarwardCourse.DRIFT_WEST;x<=StarwardCourse.DRIFT_WEST+StarwardCourse.DRIFT_SPAN+1;x++){
                var st=l.getBlockState(b.offset(x,StarwardCourse.DRIFTING_Y,StarwardCourse.DRIFTING_Z[i]));boolean plate=st.is(StarwardCourse.wreckage(i));
                atNow&=plate==(x>=x0&&x<=x0+1);atLast&=plate==(x>=x1&&x<=x1+1);row+=plate?"#":".";
            }
            h.assertTrue(atNow||atLast,"pad "+i+" at x "+x0+" (or "+x1+" a tick ago): row is "+row);
            if(i==0)seen.add(atNow?x0:x1);
        }
    }

    /** Three readers come through the same door onto the same course; each has their own run, and each finish is on the one board. */
    @GameTest(template="empty",batch="starward_two_readers_one_course",timeoutTicks=4000)
    public static void twoReadersOneCourse(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_one",P);p[1]=f.player("star_two",P);p[2]=f.player("star_three",P);for(var q:p)q.setNoGravity(true);
                h.assertTrue(LiteraryVignettes.base(p[0],P).equals(LiteraryVignettes.base(p[1],P)),"the same course");
                put(p[0],new Vec3(-.5,0,-14.5));})
            .thenIdle(2).thenExecute(()->{h.assertTrue(own(p[0]).t().contains("StartAt")&&!own(p[1]).t().contains("StartAt"),"one has started, the other has not");
                put(p[1],new Vec3(-.5,0,-14.5));put(p[2],new Vec3(.5,0,-14.5));})
            .thenIdle(2).thenExecute(()->{for(var q:p)put(q,StarwardCourse.spawn(1));})
            .thenIdle(2).thenExecute(()->{for(var q:p)put(q,StarwardCourse.spawn(2));})
            .thenIdle(2).thenExecute(()->{for(var q:p)put(q,StarwardCourse.spawn(3));})
            .thenIdle(2).thenExecute(()->{for(var q:p)put(q,StarwardCourse.spawn(4));})
            .thenIdle(20).thenExecute(()->put(p[0],StarwardCourse.FINISH.middle()))
            .thenIdle(10).thenExecute(()->put(p[1],StarwardCourse.FINISH.middle()))
            .thenIdle(10).thenExecute(()->put(p[2],StarwardCourse.FINISH.middle()))
            .thenIdle(2).thenExecute(()->{var board=Starward.board(LabyrinthData.get(p[0].server));
                h.assertTrue(board.size()==3&&board.get(0).name().equals("star_one")&&board.get(1).name().equals("star_two")&&board.get(2).name().equals("star_three"),"all three on the board, fastest first: "+board);}));
    }

    /** Shooting stars: some windows have one, most of a few hundred do not all; each is high in the sky, crosses part of it, and is the
     * same every time it is asked for, so every reader sees the same one. */
    @GameTest(template="empty",batch="starward_shooting_stars",timeoutTicks=200)
    public static void shootingStars(GameTestHelper h){
        int stars=0;
        for(long w=0;w<400;w++){
            var s=StarwardSky.star(w);if(s==null)continue;stars++;
            h.assertTrue(s.equals(StarwardSky.star(w)),"the same star every time for window "+w);
            h.assertTrue(s.start()>=w*StarwardSky.WINDOW&&s.start()+s.ticks()<=(w+1)*StarwardSky.WINDOW,"inside its window");
            h.assertTrue(s.ticks()>=14&&s.ticks()<30,"a second or so long: "+s.ticks());
            h.assertTrue(s.at(0).y>.3&&s.at(1).y>0,"high in the sky, and above the horizon as it ends: "+s);
            h.assertTrue(s.at(0).distanceTo(s.at(1))>.2,"it crosses some of the sky");
            h.assertTrue(s.equals(StarwardSky.crossing(s.start()+s.ticks()/2.0)),"and it is the one crossing in the middle of its time");
        }
        h.assertTrue(stars>60&&stars<140,"about one window in four has a star: "+stars+" of 400");
        h.succeed();
    }

    @AfterBatch(batch="starward_occupied_wreckage") public static void occupiedWreckageDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="starward_occupied_wreckage",timeoutTicks=4000)
    public static void aDriftingPadWaitsForAnOccupiedDestination(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] old={0},next={0},cell={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_pad_blocker",P);p[0].setNoGravity(true);put(p[0],StarwardCourse.spawn(2));})
            .thenWaitUntil(()->h.assertTrue(f.level(P).getGameTime()%StarwardCourse.DRIFT_TICKS==2,"early in a drift interval"))
            .thenExecute(()->{long now=f.level(P).getGameTime();old[0]=StarwardCourse.driftX(0,now);next[0]=StarwardCourse.driftX(0,now+StarwardCourse.DRIFT_TICKS);
                cell[0]=next[0]>old[0]?next[0]+1:next[0];put(p[0],new Vec3(cell[0]+.5,StarwardCourse.DRIFTING_Y+.2,StarwardCourse.DRIFTING_Z[0]+.5));})
            .thenIdle(StarwardCourse.DRIFT_TICKS)
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);int z=StarwardCourse.DRIFTING_Z[0],y=StarwardCourse.DRIFTING_Y;
                h.assertTrue(!l.getBlockState(b.offset(cell[0],y,z)).is(StarwardCourse.wreckage(0)),"no new plate formed around the reader");
                h.assertTrue(l.getBlockState(b.offset(old[0],y,z)).is(StarwardCourse.wreckage(0)),"the old pad is retained");
                put(p[0],StarwardCourse.spawn(2));})
            .thenWaitUntil(()->{var l=f.level(P);var b=f.base(P);int x=StarwardCourse.driftX(0,l.getGameTime());
                h.assertTrue(l.getBlockState(b.offset(x,StarwardCourse.DRIFTING_Y,StarwardCourse.DRIFTING_Z[0])).is(StarwardCourse.wreckage(0)),"pad resumes when clear");}));
    }

    /**
     * 0.4.826: a pad that takes a step takes its rider with it, and leaves them the way they are looking and the run they have begun, which
     * only their own game knows. The step told them where to stand, which way to face and to hold still, in the middle of lining up a jump.
     */
    @GameTest(template="empty",batch="starward_a_pad_carries_its_rider",timeoutTicks=4000)
    public static void aPadCarriesItsRiderAndTurnsNobody(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double[] was={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_rider",P);p[0].setNoGravity(true);put(p[0],StarwardCourse.spawn(2));})
            .thenWaitUntil(()->h.assertTrue(f.level(P).getGameTime()%StarwardCourse.DRIFT_TICKS==2,"early in a drift interval"))
            .thenExecute(()->{put(p[0],StarwardCourse.drifting(0,f.level(P).getGameTime()).middle());was[0]=rel(p[0]).x;NativeTestPlayers.flush(p[0]);NativeTestPlayers.packets(p[0]);})
            .thenIdle(StarwardCourse.DRIFT_TICKS)
            .thenExecute(()->{NativeTestPlayers.flush(p[0]);var sent=NativeTestPlayers.packets(p[0]).stream().filter(x->x instanceof net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket)
                    .map(x->((net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket)x).getRelativeArguments()).toList();
                h.assertTrue(Math.abs(Math.abs(rel(p[0]).x-was[0])-1)<1e-6,"carried a block with the pad: "+was[0]+" to "+rel(p[0]).x);
                h.assertTrue(sent.equals(List.of(EnumSet.allOf(net.minecraft.world.entity.RelativeMovement.class))),"moved by a block, with their own look and their own speed kept: "+sent);}));
    }
    @AfterBatch(batch="starward_a_pad_carries_its_rider") public static void riderDone(ServerLevel l){close();}

    private static final java.util.regex.Pattern CLOCK=java.util.regex.Pattern.compile("^\\d+:\\d\\d\\.\\d   .*");
    private static List<String> told(ServerPlayer p){NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p);}
    private static boolean clock(List<String> lines){return lines.stream().anyMatch(m->CLOCK.matcher(m).matches());}
    /** A run started off the ledge and taken through every checkpoint deck in order, ready for the finish. */
    private static GameTestSequence ranked(GameTestSequence s,ServerPlayer[] p){
        s=s.thenExecute(()->put(p[0],new Vec3(-.5,0,-14.5))).thenIdle(2);
        for(int i=1;i<=StarwardCourse.CHECKPOINTS.size();i++){final int k=i;s=s.thenExecute(()->put(p[0],StarwardCourse.spawn(k))).thenIdle(2);}
        return s;
    }

    /** A real click on the course card (the event, not a call) opens its book and shows the reader's best and the board beside it. */
    @GameTest(template="empty",batch="starward_the_card_shows_the_board",timeoutTicks=4000)
    public static void theCardShowsTheBoard(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_card",P);put(p[0],new Vec3(.5,0,-2.5));told(p[0]);
            var at=LiteraryVignettes.base(p[0],P).offset(StarwardCourse.CARD);
            var e=new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p[0],net.minecraft.world.InteractionHand.MAIN_HAND,at,new net.minecraft.world.phys.BlockHitResult(at.getCenter(),net.minecraft.core.Direction.EAST,at,false));
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
            var lines=told(p[0]);
            h.assertTrue(e.isCanceled(),"the click is answered");
            h.assertTrue(lines.stream().anyMatch(m->m.startsWith("THE BOARD")),"and the board is shown: "+lines);}));
    }

    /** The dock's walls are whole: the card and the handholds stand a block in from them, as Tether's do, not in place of them. */
    @GameTest(template="empty",batch="starward_the_dock_walls_are_whole",timeoutTicks=4000)
    public static void theDockWallsAreWhole(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{var l=f.level(P);var b=f.base(P);var station=TetherRegistry.STATION.get();
            for(int x:new int[]{-3,3})for(int y=0;y<=3;y++)for(int z=-4;z<=0;z++)h.assertTrue(l.getBlockState(b.offset(x,y,z)).is(station),"the dock's wall is whole at "+x+","+y+","+z);
            h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(StarwardCourse.CARD)),TetherBlock.Kind.COURSE_CARD)&&StarwardCourse.CARD.getX()==-2,"the card a block in from the west wall");
            for(var at:StarwardCourse.HANDHOLDS)h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(at)),TetherBlock.Kind.HANDHOLD)&&at.getX()==2,"a handhold a block in from the east wall at "+at.toShortString());
            h.assertTrue(TetherBlock.is(l.getBlockState(b.offset(StarwardCourse.RESTART_CLIP)),TetherBlock.Kind.CLIP),"a clip on the ledge to start over");}));
    }

    /** The clip's line and the fall's line stay in the action bar long enough to be read; then the clock comes back. */
    @GameTest(template="empty",batch="starward_clip_and_fall_lines_are_read",timeoutTicks=4000)
    public static void clipAndFallLinesAreRead(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_quiet",P);p[0].setNoGravity(true);put(p[0],new Vec3(-.5,0,-14.5));})
            .thenIdle(2).thenExecute(()->put(p[0],StarwardCourse.spawn(1)))
            .thenIdle(4).thenExecute(()->{h.assertTrue(clock(told(p[0])),"the clock runs in the action bar");h.assertTrue(use(p[0],StarwardCourse.clip(0)),"clipped on");})
            .thenIdle(10).thenExecute(()->{var lines=told(p[0]);h.assertTrue(lines.contains(StarwardTexts.clipped(1,StarwardCourse.CHECKPOINTS.size()))&&!clock(lines),"the clip's line is left to be read: "+lines);})
            .thenIdle(Starward.QUIET).thenExecute(()->{h.assertTrue(clock(told(p[0])),"then the clock is back");put(p[0],new Vec3(0,-14,-44));})
            .thenIdle(10).thenExecute(()->{var lines=told(p[0]);h.assertTrue(lines.contains(StarwardTexts.FELL)&&!clock(lines),"the fall's line is left to be read: "+lines);
                h.assertTrue(rel(p[0]).distanceTo(StarwardCourse.spawn(1))<.6,"back at the clip: "+rel(p[0]));}));
    }

    /** A reader who misses a jump high on the course is reeled back once they are a few blocks below the last pad they stood on, not
     * only when they are far below the whole course. */
    @GameTest(template="empty",batch="starward_a_fall_is_caught_below_the_last_pad",timeoutTicks=4000)
    public static void aFallIsCaughtBelowTheLastPad(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_drop",P);p[0].setNoGravity(true);put(p[0],StarwardCourse.spawn(4));})
            .thenIdle(2).thenExecute(()->{h.assertTrue(own(p[0]).t().getInt("PadY")==StarwardCourse.CHECKPOINTS.get(3).y(),"the last pad stood on is known: "+own(p[0]).t());
                var low=new Vec3(0,StarwardCourse.CHECKPOINTS.get(3).y()-StarwardCourse.DROP-.5,-150);h.assertTrue(low.y>StarwardCourse.FALLEN,"well above the course's floor");put(p[0],low);})
            .thenIdle(2).thenExecute(()->h.assertTrue(rel(p[0]).distanceTo(StarwardCourse.spawn(0))<.6&&own(p[0]).t().getInt("Falls")==1,"reeled back already: "+rel(p[0]))));
    }

    /** The clip on the ledge starts a run over: back on the ledge, with no clock and no checkpoint. */
    @GameTest(template="empty",batch="starward_the_ledge_clip_starts_over",timeoutTicks=4000)
    public static void theLedgeClipStartsARunOver(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_restart",P);p[0].setNoGravity(true);put(p[0],new Vec3(-.5,0,-14.5));})
            .thenIdle(2).thenExecute(()->put(p[0],StarwardCourse.spawn(1)))
            .thenIdle(2).thenExecute(()->{h.assertTrue(use(p[0],StarwardCourse.clip(0))&&own(p[0]).t().contains("StartAt"),"a run going, clipped on");
                h.assertTrue(use(p[0],StarwardCourse.RESTART_CLIP),"the ledge's clip answers");var o=own(p[0]).t();
                h.assertTrue(!o.contains("StartAt")&&o.getInt("Checkpoint")==0&&rel(p[0]).distanceTo(StarwardCourse.spawn(0))<.6,"back on the ledge to start over: "+o);}));
    }

    /** After a finish the time is in the middle of the screen, and a reader who steps off the deck is brought back to it. */
    @GameTest(template="empty",batch="starward_after_the_finish_a_fall_is_back_on_the_deck",timeoutTicks=4000)
    public static void afterTheFinishAFallIsBackOnTheDeck(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->ranked(s.thenExecute(()->{p[0]=f.player("star_deck",P);p[0].setNoGravity(true);}),p)
            .thenExecute(()->{NativeTestPlayers.flush(p[0]);NativeTestPlayers.packets(p[0]);put(p[0],StarwardCourse.FINISH.middle());})
            .thenIdle(2).thenExecute(()->{NativeTestPlayers.flush(p[0]);var sent=NativeTestPlayers.packets(p[0]);
                h.assertTrue(own(p[0]).t().getInt("Runs")==1,"finished");
                h.assertTrue(sent.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket),"the time in the middle of the screen");
                put(p[0],new Vec3(0,StarwardCourse.FINISH.y()-StarwardCourse.DROP-1,-174));})
            .thenIdle(2).thenExecute(()->h.assertTrue(rel(p[0]).distanceTo(StarwardCourse.FINISH.middle())<.6,"back on the deck, not at the last checkpoint: "+rel(p[0]))));
    }

    /** 0.4.826: a reader who comes back after a finished run comes into the dock and stays in it. A fall was still measured from the last pad they had stood on, the finish deck, and the dock's floor is six blocks below it. */
    @GameTest(template="empty",batch="starward_back_through_the_door",timeoutTicks=4000)
    public static void backThroughTheDoorIsIntoTheDock(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->ranked(s.thenExecute(()->{p[0]=f.player("star_back",P);p[0].setNoGravity(true);}),p)
            .thenExecute(()->put(p[0],StarwardCourse.FINISH.middle()))
            .thenIdle(2).thenExecute(()->{h.assertTrue(own(p[0]).t().getInt("Runs")==1,"a run finished");f.leave(p[0]);})
            .thenIdle(5).thenExecute(()->{told(p[0]);f.arrive(p[0],P);})
            .thenIdle(5).thenExecute(()->{var lines=told(p[0]);
                h.assertTrue(rel(p[0]).z>-5&&own(p[0]).t().getInt("Falls")==0,"in the dock, where they came in: at "+rel(p[0])+", falls "+own(p[0]).t().getInt("Falls")+", told "+lines);}));
    }
    @AfterBatch(batch="starward_back_through_the_door") public static void backDone(ServerLevel l){close();}

    /** A reader who leaves the game mid-run loses the run, so the time they were away is never counted; their best is kept. */
    @GameTest(template="empty",batch="starward_time_away_is_not_counted",timeoutTicks=4000)
    public static void timeAwayIsNotCounted(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("star_away",P);p[0].setNoGravity(true);var o=own(p[0]).t();o.putInt("Best",900);LiteraryVignettes.save(LabyrinthData.get(p[0].server),p[0].getUUID(),P,o);put(p[0],new Vec3(-.5,0,-14.5));})
            .thenIdle(2).thenExecute(()->{h.assertTrue(own(p[0]).t().contains("StartAt"),"a run going");Starward.forget(p[0]);
                var o=own(p[0]).t();h.assertTrue(!o.contains("StartAt")&&o.getInt("Best")==900,"the run dropped, the best kept: "+o);}));
    }

    /** What the course says agrees with itself: a reel at each checkpoint, not "no line" then "the line"; and the clock reads "from
     * the ledge" before the first checkpoint, not "checkpoint 0". */
    @GameTest(template="empty",batch="starward_the_course_says_reel_and_ledge",timeoutTicks=200)
    public static void theCourseSaysReelAndLedge(GameTestHelper h){
        h.assertTrue(StarwardTexts.FELL.contains("reel")&&!StarwardTexts.FELL.contains("line")&&StarwardTexts.WELCOME.contains("reel at each checkpoint"),"a reel: "+StarwardTexts.FELL);
        var bar=StarwardTexts.running(24,0,4,false);h.assertTrue(bar.contains("from the ledge")&&!bar.contains("checkpoint 0"),"from the ledge: "+bar);
        h.assertTrue(StarwardTexts.running(24,2,4,false).contains("checkpoint 2 of 4"),"then the checkpoint");
        h.succeed();
    }

    /** 0.4.813: the course in its own surfaces, not the station's: the dock's own panels, map, mat, start line, locker, sign, light and
     * mast round the course card; launch plates, the girder, each drifting pad's wreckage, the solar panels, numbered checkpoint decks,
     * the finish line and the bulkhead; beacons where the sea lanterns were. */
    @GameTest(template="empty",batch="starward_the_course_is_its_own",timeoutTicks=4000)
    public static void theCourseIsItsOwn(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var l=f.level(P);var b=f.base(P);
            java.util.function.BiPredicate<BlockPos,TetherBlock.Kind> is=(rel,k)->TetherBlock.is(l.getBlockState(b.offset(rel)),k);
            java.util.function.BiPredicate<BlockPos,String> mat=(rel,name)->l.getBlockState(b.offset(rel)).is(TetherRegistry.starward(name));
            h.assertTrue(is.test(StarwardCourse.CARD,TetherBlock.Kind.COURSE_CARD)&&!is.test(StarwardCourse.CARD,TetherBlock.Kind.CHECKLIST),"the course card, not the station's checklist");
            h.assertTrue(is.test(new BlockPos(-3,2,-1),TetherBlock.Kind.DOCK_WALL)&&is.test(new BlockPos(3,1,-1),TetherBlock.Kind.DOCK_MAP)&&is.test(new BlockPos(-3,0,-4),TetherBlock.Kind.SUIT_LOCKER),"the dock's own walls, its map and its locker");
            h.assertTrue(is.test(new BlockPos(0,-1,-2),TetherBlock.Kind.DOCK_FLOOR)&&is.test(new BlockPos(0,-1,-4),TetherBlock.Kind.DOCK_START)&&is.test(new BlockPos(0,4,-2),TetherBlock.Kind.DOCK_CEILING),"its mat, its start line, its ceiling");
            h.assertTrue(is.test(new BlockPos(0,2,-4),TetherBlock.Kind.DOCK_SIGN)&&is.test(new BlockPos(0,3,-4),TetherBlock.Kind.START_LIGHT)&&is.test(new BlockPos(0,5,-2),TetherBlock.Kind.DOCK_MAST),"its name, the start light and the mast");
            h.assertTrue(mat.test(new BlockPos(3,0,1),"dock_hull_upper_left"),"its hull outside");
            for(int x=-3;x<=3;x++)for(int y=-1;y<=4;y++)for(int z=-5;z<=1;z++)for(var k:List.of(TetherBlock.Kind.PANEL,TetherBlock.Kind.DECK,TetherBlock.Kind.CEILING,TetherBlock.Kind.PLATE))
                h.assertFalse(is.test(new BlockPos(x,y,z),k),"none of the station's "+k+" left in the dock at "+x+","+y+","+z);
            h.assertTrue(mat.test(new BlockPos(0,-1,-8),"launch_1")||mat.test(new BlockPos(0,-1,-8),"launch_2")||mat.test(new BlockPos(0,-1,-8),"launch_3"),"launch plates on the ledge");
            h.assertTrue(mat.test(new BlockPos(0,1,-50),"girder")&&mat.test(new BlockPos(1,2,-57),"girder"),"the bent girder");
            h.assertTrue(mat.test(new BlockPos(-1,3,-105),"solar_upper_left")&&mat.test(new BlockPos(0,3,-104),"solar_lower_right")&&mat.test(new BlockPos(1,3,-105),"solar_upper_left"),"the solar panels, two by two");
            for(int i=0;i<StarwardCourse.CHECKPOINTS.size();i++){var c=StarwardCourse.CHECKPOINTS.get(i);
                h.assertTrue(mat.test(new BlockPos((c.x0()+c.x1())/2,c.y(),(c.zN()+c.zS())/2),"checkpoint_"+(i+1)),"checkpoint "+(i+1)+"'s number");
                for(int x:new int[]{c.x0(),c.x1()})for(int z:new int[]{c.zN(),c.zS()}){var st=l.getBlockState(b.offset(x,c.y(),z));
                    h.assertTrue(st.is(StarwardCourse.beacon())&&!st.is(net.minecraft.world.level.block.Blocks.SEA_LANTERN),"a beacon at checkpoint "+(i+1)+"'s corner "+x+","+z);}}
            var fin=StarwardCourse.FINISH;
            h.assertTrue(mat.test(new BlockPos(0,fin.y(),fin.zS()),"finish_band")&&l.getBlockState(b.offset(fin.x0(),fin.y(),fin.zN())).is(StarwardCourse.beacon()),"the finish line and the deck's beacons");
            h.assertTrue(mat.test(new BlockPos(-3,fin.y()+4,StarwardCourse.BULKHEAD_Z),"bulkhead_upper_left"),"the course's own bulkhead");
            for(var pad:StarwardCourse.pads(l.getGameTime()))if(!drifting(pad))for(int x=pad.x0();x<=pad.x1();x++)for(int z=pad.zN();z<=pad.zS();z++)
                h.assertFalse(l.getBlockState(b.offset(x,pad.y(),z)).getBlock() instanceof TetherBlock,"no station plate on the course at "+x+","+pad.y()+","+z);
            for(int i=0;i<StarwardCourse.DRIFTING_Z.length;i++){int n=0;
                for(int x=StarwardCourse.DRIFT_WEST;x<=StarwardCourse.DRIFT_WEST+StarwardCourse.DRIFT_SPAN+1;x++){var st=l.getBlockState(b.offset(x,StarwardCourse.DRIFTING_Y,StarwardCourse.DRIFTING_Z[i]));
                    if(st.is(StarwardCourse.wreckage(i)))n++;h.assertFalse(st.getBlock() instanceof TetherBlock,"no station plate in drifting lane "+i);}
                h.assertTrue(n==2,"drifting pad "+i+" is its own wreckage, two wide: "+n);}
        }));
    }
}
