package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.gametest.PeopleLightsTests.Screen;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.830, the People Lights house with company (docs/PEOPLE_LIGHTS_0_4_817.md, "Multiplayer"): up to four spend the nights in one house,
 * the first through the gate as Mark. Each of them has a place of their own to lie down in, and is set there once it is dark and not
 * before. Whoever comes in while the others are asleep sleeps till they wake; whoever comes in while the two are up on the loft wakes up
 * there. The last night takes nobody new, whoever is only passing through gets no ending out of it, and everybody's account says who they were.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class PeopleLightsTogetherTests {
    private PeopleLightsTogetherTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.PEOPLE_LIGHTS;

    // ------------------------------------------------------------------------------------------------ what is looked at
    private static String name(ServerPlayer p){return p.getGameProfile().getName();}
    private static Vec3 rel(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(P);return p.position().subtract(b.getX(),b.getY(),b.getZ());}
    private static String spot(Vec3 r){return String.format(Locale.ROOT,"(%.2f,%.2f,%.2f)",r.x,r.y,r.z);}
    private static void at(LiteraryTests.Fixture f,ServerPlayer p,double x,double y,double z){PeopleLightsTests.at(f,p,x,y,z,180,0);}
    private static String witness(LiteraryTests.Fixture f,ServerPlayer p){return String.join(" ",WitnessAccount.book(f.data(),p.getUUID(),name(p),false).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList()).replaceAll("\\s+"," ");}
    /**
     * Of somebody lying down at a spot, the space the game draws them in: their head at the spot and the rest of them 1.52 blocks behind it,
     * by the way their bed lies; with no bed, their feet at the spot and the rest of them toward the west (LivingEntityRenderer).
     */
    private static AABB lying(Vec3 at){
        var head=PeopleLightsRest.head(at);if(head==null)return new AABB(at.x-1.82,at.y+.02,at.z-.47,at.x,at.y+.3,at.z+.47);
        double x=head.getStepX(),z=head.getStepZ();var top=at.add(x*.3,0,z*.3);var feet=at.add(-x*1.52,0,-z*1.52);
        return new AABB(Math.min(top.x,feet.x)-Math.abs(z)*.47,at.y+.02,Math.min(top.z,feet.z)-Math.abs(x)*.47,Math.max(top.x,feet.x)+Math.abs(z)*.47,at.y+.3,Math.max(top.z,feet.z)+Math.abs(x)*.47);
    }
    private static AABB standing(Vec3 at){return new AABB(at.x-.3,at.y+.02,at.z-.3,at.x+.3,at.y+1.78,at.z+.3);}
    /** What is wrong with where somebody lies or stands: something of the house in the same space, or nothing under them. */
    private static String wrong(ServerLevel l,BlockPos b,Vec3 at,boolean lying){
        var body=(lying?lying(at):standing(at)).move(b.getX(),b.getY(),b.getZ());
        for(var shape:l.getBlockCollisions(null,body))if(!shape.isEmpty())return "in the "+l.getBlockState(BlockPos.containing(shape.bounds().getCenter())).getBlock()+" at "+BlockPos.containing(shape.bounds().getCenter()).subtract(b).toShortString();
        var under=new AABB(at.x-.1,at.y-.04,at.z-.1,at.x+.1,at.y+.001,at.z+.1).move(b.getX(),b.getY(),b.getZ());
        return l.getBlockCollisions(null,under).iterator().hasNext()?"":"over nothing";
    }
    /** Where everybody is in the middle of a dark: each in a pose the dark is for, clear of the house and of one another. */
    private static void look(GameTestHelper h,LiteraryTests.Fixture f,String when,boolean lying,ServerPlayer... p){
        var bodies=new ArrayList<AABB>();var wrong=new ArrayList<String>();
        for(var r:p){
            var at=rel(f,r);var pose=lying?Pose.SLEEPING:Pose.STANDING;if(r.getPose()!=pose)wrong.add(name(r)+" is "+r.getPose()+", not "+pose);
            var fault=wrong(f.level(P),f.base(P),at,lying);if(!fault.isEmpty())wrong.add(name(r)+" at "+spot(at)+" is "+fault);
            var body=lying?lying(at):standing(at);for(int i=0;i<bodies.size();i++)if(bodies.get(i).intersects(body))wrong.add(name(r)+" at "+spot(at)+" is inside "+name(p[i])+" at "+spot(rel(f,p[i])));
            bodies.add(body);
        }
        h.assertTrue(wrong.isEmpty(),when+": "+wrong);
    }
    private static GameTestSequence dark(GameTestSequence s,GameTestHelper h,LiteraryTests.Fixture f,String when,boolean lying,int middle,ServerPlayer... p){
        return s.thenWaitUntil(()->{for(var r:p)h.assertTrue(PeopleLights.asleep(r),when+": dark for "+name(r)+": "+PeopleLights.debug(f.base(P)));}).thenIdle(middle).thenExecute(()->look(h,f,when,lying,p)).thenIdle(1);
    }
    private static GameTestSequence awake(GameTestSequence s,GameTestHelper h,LiteraryTests.Fixture f,String when,int stage,ServerPlayer... p){
        return s.thenWaitUntil(()->{h.assertTrue(PeopleLights.stage(f.base(P))==stage,when+": "+PeopleLights.debug(f.base(P)));for(var r:p)h.assertTrue(!PeopleLights.asleep(r)&&r.getPose()==Pose.STANDING,when+": "+name(r)+" is up");}).thenIdle(2);
    }
    /**
     * Every time somebody is somewhere else from one tick to the next while they can see it, other than by getting up out of the bed they lay in; that a dark lifts for a
     * moment and comes down again; and that somebody lies there for the others and stands on their own screen, or the other way about.
     */
    private static final class Moves{
        final LiteraryTests.Fixture f;final ServerPlayer[] p;final Screen[] screens;final Vec3[] last;final int[] untold;final List<String> seen=new ArrayList<>();
        Moves(LiteraryTests.Fixture f,ServerPlayer... p){this.f=f;this.p=p;screens=new Screen[p.length];last=new Vec3[p.length];untold=new int[p.length];for(int i=0;i<p.length;i++)screens[i]=new Screen(p[i]);}
        void tick(){for(int i=0;i<p.length;i++){screens[i].tick();var at=rel(f,p[i]);
            if(last[i]!=null&&screens[i].flashed>0)seen.add(name(p[i])+" at "+spot(at)+" sees the dark lift and come down again");screens[i].flashed=0;
            if(screens[i].lies==(p[i].getPose()==Pose.SLEEPING))untold[i]=0;else if(++untold[i]==3)seen.add(name(p[i])+" at "+spot(at)+(screens[i].lies?" is up, and still lies":" lies, and does not")+" on their own screen");
            if(last[i]!=null&&at.distanceTo(last[i])>1&&!screens[i].dark()&&!gotUp(last[i],at))seen.add(name(p[i])+" from "+spot(last[i])+" to "+spot(at));last[i]=at;}}
        private static boolean gotUp(Vec3 from,Vec3 to){for(var places:List.of(PeopleLightsRest.LOFT,PeopleLightsRest.BEDROOM))for(var place:places)if(place.up()!=null&&place.at().distanceTo(from)<.05&&place.up().at().distanceTo(to)<.05)return true;return false;}
        /** Moved by the case itself, as a reader walks. */
        void put(int i,double x,double y,double z){at(f,p[i],x,y,z);last[i]=rel(f,p[i]);}
    }
    private static void kiss(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer mark){
        h.assertTrue(PeopleLights.talk(mark,PeopleLights.kellyActor(f.level(P),f.base(P)))&&PeopleLightsTests.click(f,mark,PeopleLightsSite.MATTRESS)&&PeopleLights.asleep(mark),"a kiss, and to bed");
    }

    // ------------------------------------------------------------------------------------------------ one house
    /** Through the House's door, which decides whose house it opens onto, and as far as the walk. */
    private static void through(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        var e=SceneInstances.enter(p,P);h.assertTrue(e.door()!=null&&e.copy()==0,name(p)+" goes into the house the others are in: "+e);f.arrive(p,P);VignetteThreads.arrived(p,P);at(f,p,.5,0,-.5);
    }
    /**
     * Four who come through its door are in one house, and a fifth in another. The first through the gate is Mark, whoever was on the server
     * first; the others, who follow him in while the dark is coming down, wake up on the loft with him. He has his own side of the bed.
     * When he sells, they all go out by the garage, and each of them has the account of who they were.
     */
    @GameTest(template="empty",batch="people_party",timeoutTicks=8000)
    public static void fourWhoComeInTogetherShareTheNights(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var b=f.base(P);var l=f.level(P);SceneInstances.fixtureCap(1);
        h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),P),"the House builds the house");f.built.add(P);
        var all=new ServerPlayer[5];for(int i=0;i<5;i++){all[i]=NativeTestPlayers.survival(h,"people_party"+i);f.players.add(all[i]);f.leave(all[i]);}
        var p=List.of(all).subList(0,4).toArray(ServerPlayer[]::new);var mark=p[1];
        var s=h.startSequence().thenExecute(()->f.chunks.hold(l,PeopleLightsTests.lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.entityTicking(l,b,b.offset(0,0,-20)),"the house is resident"))
            .thenExecute(()->{for(var r:p)through(h,f,r);var fifth=SceneInstances.enter(all[4],P);h.assertTrue(fifth.copy()!=0,"a fifth goes to another house: "+fifth);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.WALK_IN&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("sawdust")),"on the walk, the house unfinished"))
            .thenExecute(()->at(f,mark,.5,0,-6.5))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE&&mark.getUUID().equals(PeopleLights.mark(b)),"the first in through the gate is Mark"))
            .thenExecute(()->{for(var r:p)if(r!=mark)at(f,r,.5,0,-6.5);});
        s=awake(s,h,f,"the dark lifts",PeopleLights.PROLOGUE,p)
            .thenExecute(()->{for(var r:p){var own=f.own(r,P);h.assertTrue(PeopleLightsSite.onLoft(rel(f,r)),name(r)+" wakes on the loft with him, not at "+spot(rel(f,r)));
                h.assertTrue((r==mark?"mark":"companion").equals(own.getString("Role"))&&"woman".equals(own.getString(PeopleLightsTexts.PARTNER)),"who "+name(r)+" is: "+own);}})
            .thenIdle(1).thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT));
        s=dark(s,h,f,"the second night",true,60,p)
            .thenExecute(()->{var at=rel(f,mark);h.assertTrue(at.distanceTo(new Vec3(-2.5,.65,-24.5))<.1,"Mark has his own side of the bed, though he was not the first on the server: "+spot(at));}).thenIdle(1);
        s=awake(s,h,f,"in the night",PeopleLights.FIRST_NIGHT,p)
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.STAN_MORNING);at(f,mark,3.5,0,-14.5);h.assertTrue(PeopleLightsTests.click(f,mark,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.SOLD_MORNING,"Mark rings Stan");});
        s=dark(s,h,f,"the morning Stan's truck comes",false,60,p);
        awake(s,h,f,"by the side door",PeopleLights.SOLD_MORNING,p)
            .thenExecute(()->{for(var r:p){var at=rel(f,r);h.assertTrue(at.x>1&&at.x<7&&at.z<-12&&at.z>-19&&at.y<1,name(r)+" wakes in the kitchen, not at "+spot(at));}
                for(int i=0;i<4;i++)at(f,p[i],9.5+i,PeopleLightsSite.YARD,-2.5);})
            .thenWaitUntil(()->{for(var r:p)h.assertTrue(f.own(r,P).getBoolean("Completed")&&"sold".equals(f.own(r,P).getString("Outcome")),"out past the truck: it is over for "+name(r));})
            .thenExecute(()->{
                var his=witness(f,mark);h.assertTrue(his.contains("I was Mark.")&&his.contains("people_party0, people_party2 and people_party3 were in the house with me")&&!his.contains("behind the chair"),"Mark's: who was there with him, and nothing they never saw: "+his);
                for(var r:p)if(r!=mark){var theirs=witness(f,r);h.assertTrue(!theirs.contains("I was Mark")&&theirs.contains("I was in the house with Mark.")&&theirs.contains("people_party1 was Mark."),"a friend's: who they were, and who was Mark: "+theirs);
                    for(var other:p)h.assertTrue(other==r||theirs.contains(name(other)),"and everybody else who was there: "+theirs);
                    var account=PeopleLightsTests.book(r,"I was in the house with Mark.");h.assertTrue(!account.isEmpty()&&!account.contains("I sold"),"and so says the account in their hand: "+account);}})
            .thenSucceed();
    }
    @AfterBatch(batch="people_party") public static void partyDone(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();PeopleLightsTests.close();}

    /**
     * Four in the house through every one of its darks: the two nights and the dream lying down, the hospital and what comes after it on
     * their feet, each of them in a place of their own; and nobody is anywhere else from one moment to the next while they can see it.
     */
    @GameTest(template="empty",batch="people_lie",timeoutTicks=16000)
    public static void everybodyHasAPlaceOfTheirOwnToLieDown(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=new ServerPlayer[4];for(int i=0;i<4;i++)p[i]=f.player("people_lie"+i,P);var b=f.base(P);var l=f.level(P);
        var moves=new Moves(f,p);boolean[] on={false};h.onEachTick(()->{if(on[0])moves.tick();});
        var s=PeopleLightsTests.stepIn(h,f,p).thenExecute(()->on[0]=true);
        s=dark(s,h,f,"up to the loft",true,40,p);
        s=awake(s,h,f,"up in the rafters",PeopleLights.PROLOGUE,p).thenExecute(()->{h.assertTrue(moves.seen.isEmpty(),"up to the loft, in plain sight: "+moves.seen);kiss(h,f,p[0]);});
        s=dark(s,h,f,"the first night",true,60,p);
        s=awake(s,h,f,"the morning after",PeopleLights.MORNING_AFTER,p)
            .thenExecute(()->{h.assertTrue(moves.seen.isEmpty(),"to bed, in plain sight: "+moves.seen);PeopleLights.skip(b,PeopleLights.STAN_COMES);});
        s=dark(s,h,f,"the hospital",false,60,p);
        s=awake(s,h,f,"the first finished morning",PeopleLights.FIRST_DAY,p)
            .thenExecute(()->{look(h,f,"the house finished round them",false,p);h.assertTrue(moves.seen.isEmpty(),"to the hospital, in plain sight: "+moves.seen);PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT);});
        s=dark(s,h,f,"the second night",true,60,p);
        s=awake(s,h,f,"in the night",PeopleLights.FIRST_NIGHT,p).thenExecute(()->PeopleLights.skip(b,PeopleLights.ROUND_LENGTH));
        s=dark(s,h,f,"till morning",true,60,p);
        s=awake(s,h,f,"Stan's morning",PeopleLights.STAN_MORNING,p)
            .thenExecute(()->{h.assertTrue(moves.seen.isEmpty(),"the second night, in plain sight: "+moves.seen);PeopleLights.advance(l,b,PeopleLights.LAST_EVENING);
                for(int i=0;i<4;i++){var down=PeopleLightsRest.FOYER.get(i).at();moves.put(i,down.x,down.y,down.z);}PeopleLights.skip(b,PeopleLights.LONG_WAIT);}).thenIdle(5)
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT));
        s=awake(s,h,f,"up to bed",PeopleLights.LAST_NIGHT,p)
            .thenExecute(()->{look(h,f,"in the bedroom on the last night",false,p);h.assertTrue(moves.seen.isEmpty(),"up to bed, in plain sight: "+moves.seen);PeopleLights.skip(b,PeopleLights.BEAT);});
        s=dark(s,h,f,"the dream",true,100,p);
        s.thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_MORNING,"the last morning")).thenIdle(2)
            .thenExecute(()->h.assertTrue(moves.seen.isEmpty(),"on the last night, in plain sight: "+moves.seen))
            .thenSucceed();
    }
    @AfterBatch(batch="people_lie") public static void lieDone(ServerLevel l){PeopleLightsTests.close();}

    /** Every place of every dark, in the house as it stands while somebody is in it: the hospital's in the unfinished house and in the finished one, for it is finished round them. */
    @GameTest(template="empty",batch="people_places",timeoutTicks=2400)
    public static void everyPlaceToLieDownIsClear(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_places",P);var b=f.base(P);var l=f.level(P);at(f,p,.5,0,2.5);
        h.startSequence().thenExecute(()->f.chunks.hold(l,PeopleLightsTests.lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lot is resident"))
            .thenExecute(()->{
                var faults=new ArrayList<String>();
                PeopleLightsSite.unfinish(l,b);clear(l,b,"the loft",PeopleLightsRest.LOFT,faults);clear(l,b,"the foyer, unfinished",PeopleLightsRest.FOYER,faults);
                PeopleLightsSite.finish(l,b);PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,net.minecraft.core.Direction.NORTH,true);
                clear(l,b,"the foyer",PeopleLightsRest.FOYER,faults);clear(l,b,"the bedroom",PeopleLightsRest.BEDROOM,faults);clear(l,b,"the kitchen",PeopleLightsRest.KITCHEN,faults);
                PeopleLightsSite.reset(l,b);h.assertTrue(faults.isEmpty(),"places: "+faults);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_places") public static void placesDone(ServerLevel l){PeopleLightsTests.close();}
    private static void clear(ServerLevel l,BlockPos b,String where,List<PeopleLightsRest.Place> places,List<String> faults){
        if(places.size()<PeopleLights.PARTY)faults.add(where+" has places for "+places.size());
        for(int i=0;i<places.size();i++){
            var place=places.get(i);boolean lies=place.head()!=null;var fault=lies?wrong(l,b,place.at(),true):"";if(fault.isEmpty())fault=wrong(l,b,place.at(),false);
            if(!fault.isEmpty())faults.add(where+", place "+(i+1)+" is "+fault);
            if(lies&&place.head()!=PeopleLightsRest.head(place.at()))faults.add(where+", place "+(i+1)+": drawn with the head to the "+PeopleLightsRest.head(place.at())+", not to the "+place.head());
            var body=lies?lying(place.at()):standing(place.at());
            for(int j=0;j<i;j++)if((lies?lying(places.get(j).at()):standing(places.get(j).at())).intersects(body))faults.add(where+", place "+(i+1)+" is inside place "+(j+1));
            // Where they get up to, with the others lying there still or up already.
            var up=place.up();if(up==null)continue;fault=wrong(l,b,up.at(),false);if(!fault.isEmpty())faults.add(where+", up from place "+(i+1)+" is "+fault);
            for(int j=0;j<places.size();j++)if(j!=i)for(var other:List.of(lying(places.get(j).at()),standing(places.get(j).at())))if(other.intersects(standing(up.at())))faults.add(where+", up from place "+(i+1)+" is inside place "+(j+1));
        }
    }

    /**
     * Mark gets up beside the bed, not on top of it, and what he looks at then is her side of it, with her in it or without: on the first evening, the morning she has fallen,
     * the night she is out of it, the morning of Stan's offer. On the last morning he does not get up.
     */
    @GameTest(template="empty",batch="people_up",timeoutTicks=6000)
    public static void whoeverGetsUpIsBesideTheBedAndLooksAtHerSide(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_up",P);var b=f.base(P);var l=f.level(P);var wrong=new ArrayList<String>();
        var loft=new Vec3(.4,PeopleLightsSite.LOFT+.3,-13.5);var bed=new Vec3(-3.5,.8,-24.6);
        var s=PeopleLightsTests.walkIn(h,f,p).thenExecute(()->{up(f,p,"the first evening",loft,PeopleLightsSite.LOFT,wrong);kiss(h,f,p);});
        s=awake(s,h,f,"the morning after",PeopleLights.MORNING_AFTER,p).thenExecute(()->{up(f,p,"the morning after",loft,PeopleLightsSite.LOFT,wrong);PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT);});
        s=awake(s,h,f,"the first night",PeopleLights.FIRST_NIGHT,p).thenExecute(()->{up(f,p,"the first night",bed,0,wrong);PeopleLights.skip(b,PeopleLights.ROUND_LENGTH);}).thenIdle(2);
        s=awake(s,h,f,"Stan's morning",PeopleLights.STAN_MORNING,p).thenExecute(()->{up(f,p,"Stan's morning",bed,0,wrong);PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT);}).thenIdle(2)
            .thenExecute(()->{up(f,p,"the last night",bed,0,wrong);PeopleLights.skip(b,PeopleLights.BEAT);});
        s.thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_MORNING,"the last morning: "+PeopleLights.debug(b))).thenIdle(1)
            .thenExecute(()->{var at=rel(f,p);if(!PeopleLights.crawling(p)||at.distanceTo(PeopleLightsRest.BEDROOM.get(0).at())>.1)wrong.add("the last morning: he is at "+spot(at)+", not still in the bed");h.assertTrue(wrong.isEmpty(),"getting up: "+wrong);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_up") public static void upDone(ServerLevel l){PeopleLightsTests.close();}
    private static void up(LiteraryTests.Fixture f,ServerPlayer p,String when,Vec3 side,double floor,List<String> wrong){
        var at=rel(f,p);var fault=wrong(f.level(P),f.base(P),at,false);if(Math.abs(at.y-floor)>.01)fault+=" not on the floor";
        double off=Math.toDegrees(Math.acos(Math.clamp(side.subtract(at.add(0,p.getEyeHeight(Pose.STANDING),0)).normalize().dot(Vec3.directionFromRotation(p.getXRot(),p.getYRot())),-1,1)));if(off>20)fault+=" "+Math.round(off)+" degrees off her side";
        if(!fault.isEmpty())wrong.add(when+", at "+spot(at)+":"+(fault.startsWith(" ")?"":" ")+fault);
    }

    // ------------------------------------------------------------------------------------------------ latecomers
    /** Mark is alone, and asleep on the first night, when a friend walks in: the friend sleeps too, in a place of their own, and wakes when he does. */
    @GameTest(template="empty",batch="people_late_dark",timeoutTicks=4000)
    public static void aFriendWhoWalksInWhileHeSleepsSleepsTillHeWakes(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_sleeper",P);var q=f.player("people_late",P);var b=f.base(P);at(f,q,.5,0,2.5);
        var moves=new Moves(f,p,q);boolean[] on={false};int[] up={0,0};
        h.onEachTick(()->{if(!on[0])return;moves.tick();if(!PeopleLights.asleep(p))up[0]++;if(!PeopleLights.asleep(q))up[1]++;});
        var s=PeopleLightsTests.walkIn(h,f,p).thenExecute(()->kiss(h,f,p)).thenIdle(60)
            .thenExecute(()->{on[0]=true;moves.put(1,.5,0,-2.5);}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(PeopleLights.asleep(q),"the friend's eyes close as well");up[0]=up[1]=0;});
        s=dark(s,h,f,"the first night",true,40,p,q);
        awake(s,h,f,"the morning after",PeopleLights.MORNING_AFTER,p,q)
            .thenExecute(()->{h.assertTrue(PeopleLightsSite.onLoft(rel(f,q))&&"companion".equals(f.own(q,P).getString("Role")),"up on the loft with him, not at "+spot(rel(f,q)));
                h.assertTrue(Math.abs(up[0]-up[1])<=2,"they wake together: "+(up[1]-up[0])+" ticks apart");h.assertTrue(moves.seen.isEmpty(),"in plain sight: "+moves.seen);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_late_dark") public static void lateDarkDone(ServerLevel l){PeopleLightsTests.close();}

    /**
     * Mark and Kelly are up on the loft, awake, when a friend comes in at the gate. The dark comes down for the friend alone, and they wake
     * up there. That is once an evening: down again, they stay down.
     */
    @GameTest(template="empty",batch="people_late_loft",timeoutTicks=4000)
    public static void aFriendWhoWalksInOnTheFirstEveningWakesOnTheLoft(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_rafters",P);var q=f.player("people_gate",P);var b=f.base(P);at(f,q,.5,0,2.5);
        var moves=new Moves(f,p,q);boolean[] on={false,false};var wrong=new ArrayList<String>();
        h.onEachTick(()->{if(!on[0])return;moves.tick();if(PeopleLights.asleep(p)&&wrong.isEmpty())wrong.add("Mark is put to sleep as well");if(on[1]&&PeopleLights.asleep(q)&&wrong.isEmpty())wrong.add("the friend is put to sleep at "+spot(rel(f,q)));});
        PeopleLightsTests.walkIn(h,f,p)
            .thenExecute(()->{for(var r:List.of(p,q)){NativeTestPlayers.flush(r);NativeTestPlayers.packets(r);}on[0]=on[1]=true;moves.put(1,.5,0,-1.1);}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(wrong.isEmpty()&&PeopleLights.stage(b)==PeopleLights.PROLOGUE,"at the gate, nothing happens yet: "+wrong);on[1]=false;moves.put(1,.5,0,-2.5);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(q),"in through the gate, and the dark comes down"))
            .thenWaitUntil(()->h.assertTrue(!PeopleLights.asleep(q),"and lifts")).thenIdle(2)
            .thenExecute(()->{h.assertTrue(PeopleLightsSite.onLoft(rel(f,q)),"up on the loft with them, not at "+spot(rel(f,q)));look(h,f,"in the rafters",false,p,q);
                h.assertTrue(moves.screens[1].chat.contains(PeopleLightsTexts.N_LOFT),"and is told where they are: "+moves.screens[1].chat);
                h.assertTrue(wrong.isEmpty()&&moves.seen.isEmpty()&&moves.screens[0].darkTo<0&&PeopleLights.stage(b)==PeopleLights.PROLOGUE,"for Mark nothing has happened: "+wrong+" "+moves.seen+(moves.screens[0].darkTo<0?"":" a dark")+", "+PeopleLights.debug(b));
                on[1]=true;moves.put(1,.5,0,-6.5);}).thenIdle(60)
            .thenExecute(()->h.assertTrue(wrong.isEmpty()&&rel(f,q).y<1,"down again, and left there: "+wrong+" at "+spot(rel(f,q))))
            .thenSucceed();
    }
    @AfterBatch(batch="people_late_loft") public static void lateLoftDone(ServerLevel l){PeopleLightsTests.close();}

    /** The morning after, a friend walks in at the front door on their own feet. They were not up there in the night: nobody counts how long they took to come down. */
    @GameTest(template="empty",batch="people_late_morning",timeoutTicks=4000)
    public static void aFriendWhoWalksInTheMorningAfterWasNotUpThere(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_morning",P);var q=f.player("people_walks_in",P);var b=f.base(P);var l=f.level(P);at(f,q,.5,0,2.5);
        var screen=new Screen(q);h.onEachTick(screen::tick);
        PeopleLightsTests.walkIn(h,f,p)
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.MORNING_AFTER);at(f,q,.5,0,-6.5);}).thenIdle(20)
            .thenExecute(()->{var own=f.own(q,P);h.assertTrue(rel(f,q).distanceTo(new Vec3(.5,0,-6.5))<.5&&!PeopleLights.asleep(q)&&"companion".equals(own.getString("Role")),"in the foyer, where they walked to: "+spot(rel(f,q)));
                h.assertTrue(own.getInt("GotUpAfter")==-1&&!screen.chat.contains(PeopleLightsTexts.N_THREE_SECONDS),"nobody counts their seconds: "+own.getInt("GotUpAfter")+" "+screen.chat);
                at(f,p,.5,0,-7.5);}).thenIdle(3)
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("GotUpAfter")>=0,"Mark's are counted"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_late_morning") public static void lateMorningDone(ServerLevel l){PeopleLightsTests.close();}

    // ------------------------------------------------------------------------------------------------ the last night, and after it
    /** The last night has begun: whoever comes through the door now goes to another house, but one of the evening's own, who had stepped out, goes back in. */
    @GameTest(template="empty",batch="people_closed",timeoutTicks=4000)
    public static void theLastNightTakesNobodyNew(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var b=f.base(P);var l=f.level(P);SceneInstances.fixtureCap(1);
        h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),P),"the House builds the house");f.built.add(P);
        var p=new ServerPlayer[4];for(int i=0;i<4;i++){p[i]=NativeTestPlayers.survival(h,"people_closed"+i);f.players.add(p[i]);f.leave(p[i]);}
        h.startSequence().thenExecute(()->f.chunks.hold(l,PeopleLightsTests.lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.entityTicking(l,b,b.offset(0,0,-20)),"the house is resident"))
            .thenExecute(()->{for(int i=0;i<2;i++){through(h,f,p[i]);at(f,p[i],.5,0,-6.5);}})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE&&!PeopleLights.asleep(p[0])&&!PeopleLights.asleep(p[1]),"the two of them up on the loft"))
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.LAST_EVENING);var third=SceneInstances.enter(p[2],P);h.assertTrue(third.copy()==0&&third.door()!=null,"on the last evening there is still room: "+third);f.leave(p[1]);})
            .thenIdle(3).thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT);
                var late=SceneInstances.enter(p[3],P);h.assertTrue(late.copy()!=0,"on the last night a stranger goes to another house: "+late);
                var back=SceneInstances.enter(p[1],P);h.assertTrue(back.copy()==0&&back.door()!=null,"one of the evening's own goes back in: "+back);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_closed") public static void closedDone(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();PeopleLightsTests.close();}

    /**
     * Somebody who stood outside the gate until the last night had begun, and walks in on it: they see how it goes, but it is not theirs. They have no part
     * in it, and no ending out of it. When the others have gone and the house is put back, which they do not see happen, an evening begins of their own.
     */
    @GameTest(template="empty",batch="people_guest",timeoutTicks=6000)
    public static void whoeverWalksInOnTheLastNightHasAnEveningOfTheirOwnAfterIt(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_host",P);var q=f.player("people_guest",P);var b=f.base(P);var l=f.level(P);at(f,q,.5,0,2.5);
        var screen=new Screen(q);var wrong=new ArrayList<String>();boolean[] on={false};net.minecraft.world.level.block.state.BlockState[] floor={null};
        h.onEachTick(()->{screen.tick();var is=l.getBlockState(b.offset(0,-1,-8));if(on[0]&&floor[0]!=null&&floor[0]!=is&&!screen.dark()&&wrong.isEmpty())wrong.add("from "+floor[0].getBlock()+" to "+is.getBlock());floor[0]=is;});
        PeopleLightsTests.walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT)).thenIdle(3)
            .thenExecute(()->{on[0]=true;at(f,q,-.5,0,-18.5);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(!PeopleLightsTests.click(f,q,PeopleLightsSite.BEDROOM_DOOR)&&!f.own(q,P).contains("Role"),"the night is not theirs: "+f.own(q,P));PeopleLights.skip(b,PeopleLights.BEAT);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed"),"it ends for Mark: "+PeopleLights.debug(b)))
            .thenIdle(3).thenExecute(()->{h.assertTrue(!f.own(q,P).getBoolean("Completed")&&PeopleLightsTests.book(q,"I was in the house").isEmpty(),"and not for somebody who only walked in on it: "+f.own(q,P));at(f,q,.5,0,-6.5);f.leave(p);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE&&q.getUUID().equals(PeopleLights.mark(b))&&!PeopleLights.asleep(q),"their own evening, as Mark, up on the loft: "+PeopleLights.debug(b)))
            .thenExecute(()->h.assertTrue(wrong.isEmpty()&&screen.flashed==0&&PeopleLightsSite.onLoft(rel(f,q)),"the house is not put back in front of them: "+wrong+(screen.flashed==0?"":", and the dark lifts in the middle of it")))
            .thenSucceed();
    }
    @AfterBatch(batch="people_guest") public static void guestDone(ServerLevel l){PeopleLightsTests.close();}

    /**
     * A friend steps out on the last night, and is back when it is over: they are told how it ended, as whoever goes out on the morning it is sold is. They are not Mark for
     * having stayed longer in the house than he did, either.
     */
    @GameTest(template="empty",batch="people_back_over",timeoutTicks=6000)
    public static void whoeverComesBackWhenItIsOverIsToldHowItEnded(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_stays",P);var q=f.player("people_returns",P);var b=f.base(P);var l=f.level(P);
        PeopleLightsTests.walkIn(h,f,p,q)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT)).thenIdle(3)
            .thenExecute(()->{f.leave(q);PeopleLights.skip(b,PeopleLights.BEAT);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&PeopleLights.stage(b)==PeopleLights.OVER,"it ends for Mark: "+PeopleLights.debug(b)))
            .thenExecute(()->{h.assertTrue(!f.own(q,P).getBoolean("Completed"),"not for somebody who is not there");at(f,q,.5,0,-6.5);}).thenIdle(5)
            .thenExecute(()->{var own=f.own(q,P);h.assertTrue(own.getBoolean("Completed")&&"stayed".equals(own.getString("Outcome"))&&!PeopleLightsTests.book(q,"I was in the house with Mark.").isEmpty(),"back in the house, and it is over for them too: "+own);
                var theirs=witness(f,q);h.assertTrue(theirs.contains("I was in the house with Mark.")&&!theirs.contains("I was Mark"),"as who they were: "+theirs);f.leave(p);}).thenIdle(PeopleLights.EMPTY_RESET+20)
            .thenExecute(()->{var theirs=witness(f,q);h.assertTrue(PeopleLights.stage(b)==PeopleLights.OVER&&"companion".equals(f.own(q,P).getString("Role"))&&!theirs.contains("I was Mark"),"and still are when he has gone: "+f.own(q,P).getString("Role")+", "+theirs);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_back_over") public static void backOverDone(ServerLevel l){PeopleLightsTests.close();}

    // ------------------------------------------------------------------------------------------------ who stood behind his chair
    /**
     * She stands behind Mark's chair at the lip, and he is not shown her. A friend who sees her there is why his account can say that he was told. Somebody who has been through the
     * house before, and only looks in, tells him nothing, and nothing of this evening is put down in their own account.
     */
    @GameTest(template="empty",batch="people_told",timeoutTicks=8000)
    public static void markIsToldWhoStandsBehindHimByAFriendOfTheEvening(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_rocks",P);var q=f.player("people_tells",P);var s=f.player("people_before",P);var b=f.base(P);var l=f.level(P);float[] key={1};
        // In play the door counts whoever comes through it among the readers of that house; the fixture sets them down without one.
        VignetteThreads.arrived(p,P);VignetteThreads.arrived(q,P);
        var before=f.own(s,P);before.putBoolean("Completed",true);before.putString("Outcome","sold");LiteraryVignettes.save(f.data(),s.getUUID(),P,before);at(f,s,.5,0,3.5);
        h.onEachTick(()->{if(p.getVehicle() instanceof PeopleLightsChair)PeopleLightsTests.forward(p,key[0]);});
        var seq=PeopleLightsTests.walkIn(h,f,p,q).thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY));
        seq=awake(seq,h,f,"the second day",PeopleLights.SECOND_DAY,p,q)
            .thenExecute(()->{at(f,q,.5,0,-6.5);PeopleLightsTests.at(f,s,2.5,PeopleLightsSite.STUDY,-15.5,0,0);PeopleLightsTests.at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,180,0);
                h.assertTrue(PeopleLightsTests.click(f,p,PeopleLightsSite.SPARE_CHAIR),"Mark in her chair");p.setYRot(0);p.setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(p.getVehicle() instanceof PeopleLightsChair c&&c.pushes()>0,"rolled to the lip, and rocked there")).thenExecute(()->key[0]=0)
            .thenWaitUntil(()->{var other=PeopleLights.likenessActor(l,b);h.assertTrue(other!=null&&s.hasLineOfSight(other),"she stands behind him, in sight of whoever only looks in");}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(!f.own(p,P).getBoolean("SeenBehindHim")&&!f.own(q,P).getBoolean("SawTheOther"),"nobody of the evening has seen her yet: "+f.own(p,P)+" "+f.own(q,P));
                h.assertTrue(!f.own(s,P).getBoolean("SawTheOther")&&!f.own(s,P).getBoolean("SawBehindTheChair")&&!f.own(s,P).contains("Role"),"and nothing of it is put down for whoever has been through the house before: "+f.own(s,P));
                f.leave(s);PeopleLightsTests.at(f,q,2.5,PeopleLightsSite.STUDY,-15.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(q,P).getBoolean("SawBehindTheChair")&&f.own(p,P).getBoolean("SeenBehindHim"),"the friend comes up, and sees her, and says so"))
            .thenExecute(()->{if(p.getVehicle() instanceof PeopleLightsChair c)c.stand(p);at(f,p,3.5,0,-14.5);h.assertTrue(PeopleLightsTests.click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.SOLD_MORNING,"Mark rings Stan");});
        awake(seq,h,f,"by the side door",PeopleLights.SOLD_MORNING,p,q)
            .thenExecute(()->{at(f,p,10.5,PeopleLightsSite.YARD,-2.5);at(f,q,11.5,PeopleLightsSite.YARD,-2.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&f.own(q,P).getBoolean("Completed"),"out past the truck: it is over"))
            .thenExecute(()->{var his=witness(f,p);h.assertTrue(his.contains("people_tells was in the house with me those nights. I was told she was standing behind the chair. I didn't turn around."),"his account: he was told, and who was there: "+his);
                var theirs=witness(f,q);h.assertTrue(theirs.contains("people_rocks was Mark.")&&!theirs.contains("I was told she was standing"),"the friend's: who was Mark, and not his line: "+theirs);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_told") public static void toldDone(ServerLevel l){PeopleLightsTests.close();}

    // ------------------------------------------------------------------------------------------------ the bed on the loft
    /** Kelly lies on the air mattress, all of her, and Mark's side of it is beside hers; it bears whoever is on it. In a house built before, too, from its first evening on. */
    @GameTest(template="empty",batch="people_mattress",timeoutTicks=4000)
    public static void theTwoOfThemLieOnTheMattress(GameTestHelper h){
        var f=PeopleLightsTests.fixture(h);var p=f.player("people_mattress",P);var b=f.base(P);var l=f.level(P);
        // As a house from before has it: two cells, one behind the other.
        for(int x=0;x<=1;x++)l.setBlock(b.offset(x,PeopleLightsSite.LOFT,-15),Blocks.AIR.defaultBlockState(),2);
        PeopleLightsTests.walkIn(h,f,p)
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_BED&&Math.abs(k.getYRot()-90)<1,"Kelly lies with her head to the west");
                var at=k.position().subtract(b.getX(),b.getY(),b.getZ());var off=new ArrayList<String>();
                for(var who:List.of(at,PeopleLightsRest.LOFT.get(0).at()))for(double back:new double[]{-.2,.4,1,1.4}){var under=BlockPos.containing(who.x+back,PeopleLightsSite.LOFT,who.z);
                    if(!PeopleLightsBlock.is(l.getBlockState(b.offset(under)),PeopleLightsBlock.Kind.MATTRESS))off.add(spot(who)+" is on "+l.getBlockState(b.offset(under)).getBlock()+" at "+under.toShortString());}
                h.assertTrue(off.isEmpty(),"the two of them on the mattress: "+off);
                var shape=l.getBlockState(b.offset(PeopleLightsSite.MATTRESS)).getCollisionShape(l,b.offset(PeopleLightsSite.MATTRESS));
                h.assertTrue(!shape.isEmpty()&&Math.abs(shape.max(net.minecraft.core.Direction.Axis.Y)-3/16D)<1e-6&&Math.abs(PeopleLightsRest.LOFT.get(0).at().y-PeopleLightsSite.LOFT-3/16D)<1e-6,"which bears them: "+shape);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_mattress") public static void mattressDone(ServerLevel l){PeopleLightsTests.close();}
}
