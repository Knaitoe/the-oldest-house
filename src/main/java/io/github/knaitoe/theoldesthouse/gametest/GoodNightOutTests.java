package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.VignetteDetailBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.810, A Good Night Out (docs/GOOD_NIGHT_OUT_0_4_810.md, from the owner's design document of December 7): the club built whole; the
 * evening beginning with Daniel, Ruth, the bartender and the guests; a drink and a dance; the jacket over his chair and the receipt in
 * it; the change, with nobody able to hurt him through it and the stage torn; the hunt; his stopping for Ruth; killing him; the wall and
 * the woods, and Ruth's line about the coat; getting Ruth out; leaving before it starts; two readers and a companion; the club put back.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration")
@PrefixGameTestTemplate(false)
public final class GoodNightOutTests {
    private GoodNightOutTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.GOOD_NIGHT_OUT;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+ClubSite.WEST,b.getY()+ClubSite.BOTTOM,b.getZ()+ClubSite.NORTH,b.getX()+ClubSite.EAST+1,b.getY()+ClubSite.TOP+1,b.getZ()+ClubSite.SOUTH+1);}
    private static net.minecraft.world.level.block.state.BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.level(P).getBlockState(f.base(P).offset(rel));}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the club is resident"))
            .thenExecute(()->f.build(P))).thenSucceed();
    }
    private static CompoundTag world(LiteraryTests.Fixture f){return GoodNightOut.world(f.in.getServer());}
    private static DanielEntity daniel(LiteraryTests.Fixture f){var all=f.level(P).getEntitiesOfClass(DanielEntity.class,box(f));return all.isEmpty()?null:all.get(0);}
    /** Daniel, who must be there: a test fails, not the server, if he is not. */
    private static DanielEntity dan(LiteraryTests.Fixture f){var d=daniel(f);if(d==null)throw new GameTestAssertException("he is not there: phase "+world(f).getInt("Phase")+" gone "+world(f).getBoolean("Gone")+"; last seen "+seenLast);
        seenLast="mind "+d.mind+"/"+d.mindTicks+" act "+d.act()+" at "+d.position().subtract(Vec3.atLowerCornerOf(f.base(P)))+" heard "+d.heard+"/"+d.heardTicks+" trail "+d.trail.size()+" target "+(d.target!=null)+" clock "+world(f).getInt("Clock");return d;}
    private static String seenLast="";
    /** Ruth, the bartender and the guests who stayed out of the room, so that he has only the reader to go after. */
    private static void alone(LiteraryTests.Fixture f){GoodNightOut.edit(f.in.getServer(),t->{for(int who:new int[]{GoodNightPeople.RUTH,GoodNightPeople.BARMAN})GoodNightPeople.state(t,who,GoodNightPeople.OUT);
            for(int who:GoodNightPeople.STAYING)GoodNightPeople.state(t,who,GoodNightPeople.GONE);});
        for(int who:new int[]{GoodNightPeople.RUTH,GoodNightPeople.BARMAN,GoodNightPeople.GUEST3,GoodNightPeople.GUEST4,GoodNightPeople.GUEST6}){var a=person(f,who);if(a!=null)a.discard();}}
    private static List<DanielFace> faces(LiteraryTests.Fixture f,int kind){return f.level(P).getEntitiesOfClass(DanielFace.class,box(f).inflate(2),e->e.kind()==kind);}
    private static LiteraryActor person(LiteraryTests.Fixture f,int phase){return GoodNightPeople.find(f.level(P),f.base(P),phase);}
    private static void stand(ServerPlayer p,double x,double z){if(p==null)throw new net.minecraft.gametest.framework.GameTestAssertException("no reader to stand there: an earlier step failed");var b=LiteraryVignettes.base(p,P);p.teleportTo(p.serverLevel(),b.getX()+x,b.getY(),b.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);}
    private static void put(LiteraryTests.Fixture f,net.minecraft.world.entity.Entity e,double x,double z){if(e==null)throw new net.minecraft.gametest.framework.GameTestAssertException("nobody to put there");var b=f.base(P);e.teleportTo(b.getX()+x,b.getY(),b.getZ()+z);e.setDeltaMovement(Vec3.ZERO);}
    private static boolean hand(ServerPlayer p,BlockPos rel){var at=LiteraryVignettes.base(p,P).offset(rel);var e=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.UP,at,false));NeoForge.EVENT_BUS.post(e);return e.isCanceled();}
    private static String text(ItemStack book){return String.join(" ",book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}
    private static boolean holds(ServerPlayer p,java.util.function.Predicate<ItemStack> what){for(int i=0;i<p.getInventory().getContainerSize();i++)if(what.test(p.getInventory().getItem(i)))return true;return false;}
    /** The evening moved on to the rampage with him already changed and the bartender's moment passed. */
    private static GameTestSequence rampage(GameTestHelper h,LiteraryTests.Fixture f,GameTestSequence s){
        return s.thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);for(var k:List.of("Gone","Breached","Killed","BreachStage","Daniel"))t.remove(k);});})
            .thenWaitUntil(()->h.assertTrue(daniel(f)!=null,"he is there"))
            .thenExecute(()->{var d=daniel(f);d.form(DanielEntity.BEAST);d.change(1);d.jacket(false);d.setHealth(d.getMaxHealth());d.mind=GoodNightBeast.PROWL;d.recognizeCooldown=GoodNightBeast.COOLDOWN;});
    }

    @AfterBatch(batch="good_night_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="good_night_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="good_night_bar") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="good_night_jacket") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="good_night_change") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="good_night_hunt") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="good_night_known") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="good_night_killed") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="good_night_euphoria") public static void doneEuphoria(ServerLevel l){close();}
    @AfterBatch(batch="good_night_reach") public static void doneReach(ServerLevel l){close();}
    @AfterBatch(batch="good_night_strength") public static void doneStrength(ServerLevel l){close();}
    @AfterBatch(batch="good_night_speakers") public static void doneSpeakers(ServerLevel l){close();}
    @AfterBatch(batch="good_night_turns") public static void doneTurns(ServerLevel l){close();}
    @AfterBatch(batch="good_night_music") public static void musicDone(ServerLevel l){close();}
    @AfterBatch(batch="good_night_order") public static void orderDone(ServerLevel l){close();}
    @AfterBatch(batch="good_night_room") public static void roomDone(ServerLevel l){close();}
    @AfterBatch(batch="good_night_full") public static void fullDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="good_night_dead") public static void deadDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="good_night_escort") public static void doneEscort(ServerLevel l){close();}
    @AfterBatch(batch="good_night_return") public static void doneReturn(ServerLevel l){close();}
    @AfterBatch(batch="good_night_breach") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="good_night_helped") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="good_night_early") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="good_night_two") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="good_night_reset") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="good_night_charge") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="good_night_keep") public static void done16(ServerLevel l){close();}
    @AfterBatch(batch="good_night_coat_full") public static void done17(ServerLevel l){close();}
    @AfterBatch(batch="good_night_armor") public static void done18(ServerLevel l){close();}
    @AfterBatch(batch="good_night_unseen") public static void done19(ServerLevel l){close();}
    @AfterBatch(batch="good_night_behind") public static void done20(ServerLevel l){close();}
    @AfterBatch(batch="good_night_scent") public static void done21(ServerLevel l){close();}
    @AfterBatch(batch="good_night_thrown") public static void done22(ServerLevel l){close();}
    @AfterBatch(batch="good_night_search") public static void done23(ServerLevel l){close();}
    @AfterBatch(batch="good_night_late") public static void done24(ServerLevel l){close();}
    @AfterBatch(batch="good_night_pounce") public static void done25(ServerLevel l){close();}
    @AfterBatch(batch="good_night_torn") public static void done26(ServerLevel l){close();}

    /** The place, its card and its account, its door, the depth it is dealt from, and a hint that gives nothing away. */
    @GameTest(template="empty",batch="good_night_wired",timeoutTicks=400)
    public static void placeIsWiredAndDealtFromDepthFive(GameTestHelper h){
        fixture(h);
        h.assertTrue(LabyrinthPlace.byId("good_night_out")==P&&LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story");
        h.assertTrue(LiteraryRooms.source(P).equals(ClubSite.SOURCE)&&LiteraryRooms.ending(P).equals(ClubSite.ENDING),"the card in the lobby, the account on the back lot");
        var card=text(LiteraryTexts.source(P));h.assertTrue(card.contains("SOCIAL CLUB")&&card.contains("coats"),"the card: "+card);
        var hint=LiteraryTexts.hint(P).toLowerCase(Locale.ROOT);
        for(var word:List.of("wolf","beast","change","moon","monster"))h.assertFalse(hint.contains(word),"a hint that does not say what happens: "+hint);
        var d=new LabyrinthData();UUID deep=UUID.randomUUID(),shallow=UUID.randomUUID();
        for(int i=0;i<5;i++)d.pushReturn(deep,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        for(int i=0;i<4;i++)d.pushReturn(shallow,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertFalse(GoodNightOut.dealable(d,shallow)||LiteraryVignettes.canDeal(d,shallow,P),"not dealt at depth four");
        h.assertTrue(GoodNightOut.dealable(d,deep),"dealt from depth five");
        h.assertTrue(WitnessAccount.Story.of("good_night_out")==WitnessAccount.Story.GOOD_NIGHT_OUT&&WitnessAccount.Story.GOOD_NIGHT_OUT.kind.equals("survival"),"a Witness source of the survival kind");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.GOOD_NIGHT_OUT,"its own door");
        h.assertTrue(NovelRooms.dimension(P)==HouseDimensions.OUTSIDE,"under the sky: the back lot and the woods");
        h.succeed();
    }

    /** The club: its card and account, the dance floor and stage, four speakers, his table with its two chairs, the crates stacked in
     *  front of the service door, the east wall standing, the woods closed off; and the evening begun with all five people and Daniel,
     *  who cannot be hurt as a man. */
    @GameTest(template="empty",batch="good_night_built",timeoutTicks=2400)
    public static void theClubIsBuiltAndTheEveningBegins(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{
            // The owner, December 8, of the notice board on a post out on the back lot: "this is not only not touching the wall but it's
            // not an appropriate item for this vignette". The club's own paper, flat on its own walls: the dance-night poster pasted to
            // the lot's bricks, and the bar's price card on the lobby wall.
            h.assertTrue(ClubBlock.is(at(f,ClubSite.ENDING),ClubBlock.Kind.POSTER),"the dance-night poster on the lot's wall: "+at(f,ClubSite.ENDING));
            h.assertTrue(ClubBlock.is(at(f,ClubSite.SOURCE),ClubBlock.Kind.CARD),"the price card on the lobby wall: "+at(f,ClubSite.SOURCE));
            for(var n:List.of(ClubSite.SOURCE,ClubSite.ENDING)){var st=at(f,n);var back=st.getValue(ClubBlock.FACING).getOpposite();var pos=f.base(P).offset(n);var lv=f.level(P);
                var shape=st.getShape(lv,pos);double touch=back.getAxisDirection()==net.minecraft.core.Direction.AxisDirection.POSITIVE?shape.max(back.getAxis()):1-shape.min(back.getAxis());
                h.assertTrue(touch>=1-1e-6,"flat against the wall behind it at "+n+": "+touch);
                h.assertTrue(lv.getBlockState(pos.relative(back)).isFaceSturdy(lv,pos.relative(back),back.getOpposite()),"and there is a wall behind it at "+n);}
            for(int g:ClubSite.SPEAKERS)h.assertTrue(ClubBlock.is(at(f,ClubSite.GROUPS.get(g).at()),ClubBlock.Kind.SPEAKER)&&ClubBlock.stage(at(f,ClubSite.GROUPS.get(g).at()))==0,"a speaker whole");
            h.assertTrue(ClubBlock.is(at(f,ClubSite.TABLE),ClubBlock.Kind.TABLE)&&ClubBlock.seat(at(f,ClubSite.HIS_CHAIR))&&ClubBlock.seat(at(f,ClubSite.HER_CHAIR)),"his table and their two chairs");
            for(var c:ClubSite.CRATES)h.assertTrue(ClubBlock.is(at(f,c),ClubBlock.Kind.CRATE),"a crate in front of the service door at "+c);
            h.assertTrue(ClubBlock.is(at(f,new BlockPos(13,1,-20)),ClubBlock.Kind.WALL)&&ClubBlock.is(at(f,new BlockPos(14,1,-20)),ClubBlock.Kind.BRICK),"the east wall standing");
            h.assertTrue(at(f,new BlockPos(ClubSite.WOODS_END,1,-20)).is(Blocks.BARRIER),"nobody goes further into the woods than the dark");
            p[0]=f.player("good_night_built",P);}).thenIdle(10)
            .thenExecute(()->{var t=world(f);h.assertTrue(t.getInt("Phase")==GoodNightOut.SOCIAL,"the evening begun");
                var d=daniel(f);h.assertTrue(d!=null&&d.form()==DanielEntity.HUMAN&&d.jacket()&&d.change()==0,"Daniel, a man in his jacket");
                for(int phase:GoodNightPeople.ALL)h.assertTrue(person(f,phase)!=null,"person "+phase+" there");
                float before=d.getHealth();h.assertFalse(d.hurt(f.level(P).damageSources().playerAttack(p[0]),6),"a man cannot be hurt here");h.assertTrue(d.getHealth()==before,"unhurt");})
            .thenExecute(()->{ClubDump.dump(f.level(P),f.base(P),"whole");ClubDump.breakAll(f.level(P),f.base(P));ClubDump.dump(f.level(P),f.base(P),"broken");}));
    }

    /** The owner, December 8: "improve the architecture of the restaurant? give the collapsed/broken objects slightly different
     *  textures so it's not just a pile of replicas. make the divides a little less obvious. make the restaurant look overall more like a
     *  restaurant." The kitchen's wall is a wall to the ceiling, papered on the room's side and tiled on the kitchen's; the east tables
     *  are screened by planters and trellis; the kitchen has a quarry-tiled floor, a counter and a range; the room is lit by pendants
     *  and wall lamps; and what is broken is not all broken the same way. */
    @GameTest(template="empty",batch="good_night_room",timeoutTicks=2400)
    public static void theRestaurantIsDressedAndNoTwoWrecksAlike(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var lv=f.level(P);var b=f.base(P);
            h.assertTrue(ClubBlock.is(at(f,new BlockPos(5,0,-8)),ClubBlock.Kind.PARTITION)&&at(f,new BlockPos(5,0,-8)).getShape(lv,b.offset(5,0,-8)).bounds().getXsize()>.99,"the kitchen's wall a wall's thickness");
            for(int y=3;y<ClubSite.HIGH;y++)h.assertFalse(at(f,new BlockPos(5,y,-8)).isAir(),"the kitchen's wall up to the ceiling at "+y);
            h.assertTrue(ClubBlock.is(at(f,new BlockPos(7,0,-20)),ClubBlock.Kind.SCREEN),"a planter screening the east tables");
            h.assertTrue(ClubBlock.is(at(f,new BlockPos(9,-1,-7)),ClubBlock.Kind.FLOOR),"the kitchen's quarry tiles");
            h.assertTrue(ClubBlock.is(at(f,new BlockPos(12,0,-10)),ClubBlock.Kind.STOVE),"the kitchen's range");
            int lit=0;for(int x=ClubSite.X0-1;x<=ClubSite.X1+1;x++)for(int z=ClubSite.Z0-1;z<=ClubSite.Z1+1;z++)for(int y=0;y<=ClubSite.HIGH;y++){var st=at(f,new BlockPos(x,y,z));
                h.assertFalse(st.is(Blocks.SHROOMLIGHT),"no shroomlights in a restaurant");if(ClubBlock.is(st)&&st.getLightEmission(lv,b.offset(x,y,z))>0)lit++;}
            h.assertTrue(lit>=12,"pendants and wall lamps: "+lit);
            var pass=new BlockPos(6,1,-5);h.assertTrue(ClubBlock.is(at(f,pass),ClubBlock.Kind.KITCHEN),"the kitchen's pass, on its partition: "+at(f,pass));
            for(int g=0;g<ClubSite.GROUPS.size();g++)ClubSite.breakGroup(lv,b,g);
            h.assertTrue(at(f,pass).isAir(),"0.4.836: the pass goes with the partition it hangs on: "+at(f,pass));
            for(var k:List.of(ClubSite.Kind.TABLE,ClubSite.Kind.CHAIR,ClubSite.Kind.PARTITION,ClubSite.Kind.CRATE)){var seen=new HashSet<Integer>();
                for(var g:ClubSite.GROUPS)if(g.kind()==k){var st=at(f,g.at());h.assertTrue(ClubBlock.isBroken(st),"broken: "+g.at());seen.add(st.getValue(ClubBlock.VAR));}
                h.assertTrue(seen.size()>=3,"the wreck of each "+k+" not all alike: "+seen);}
            for(var g:ClubSite.GROUPS)if(g.kind()==ClubSite.Kind.SPEAKER){int cone=at(f,g.at()).getValue(ClubBlock.VAR),horn=at(f,g.at().above()).getValue(ClubBlock.VAR);h.assertTrue(cone==2&&horn%2==1,"smashed as well as whole, a speaker has its horn over its cone at "+g.at()+": "+horn+" over "+cone);}
            for(var g:ClubSite.GROUPS)if(g.kind()!=ClubSite.Kind.SPEAKER&&g.kind()!=ClubSite.Kind.PANS)h.assertTrue(ClubBlock.low(at(f,g.at()))||!ClubBlock.is(at(f,g.at())),"nothing broken stands in the way at "+g.at()+": "+at(f,g.at()));
            ClubSite.put(lv,b);h.assertTrue(ClubBlock.stage(at(f,ClubSite.TABLE))==0&&ClubBlock.is(at(f,pass),ClubBlock.Kind.KITCHEN),"put back whole, the pass too");
            int hoods=0,duct=0;for(int y=0;y<ClubSite.HIGH;y++){var st=at(f,new BlockPos(12,y,-10));if(ClubBlock.is(st,ClubBlock.Kind.KITCHEN)&&st.getValue(ClubBlock.VAR)==3)hoods++;if(ClubBlock.is(st,ClubBlock.Kind.KITCHEN)&&st.getValue(ClubBlock.VAR)==6)duct++;}
            h.assertTrue(hoods==1&&duct==ClubSite.HIGH-3,"one hood over the range, and its duct from there to the ceiling: "+hoods+" and "+duct);}));
    }

    /** The owner, December 8: "design a custom soundtrack for the opening. nothing as severe as what comes after the transformation, but
     *  something that's a little more exciting than what's currently there". The evening's tune is thirty-two seconds long: a reader
     *  hears it from the moment they are in the room, not at the next turn of somebody else's loop, and it runs its whole length
     *  before it starts again. */
    @GameTest(template="empty",batch="good_night_music",timeoutTicks=2400)
    public static void theEveningsTuneStartsForAReaderAndRunsItsLength(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] joined={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_music",P);joined[0]=world(f).getInt("Total");}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(GoodNightOut.SOCIAL==world(f).getInt("Phase"),"the evening");
                h.assertTrue(GoodNightOut.plays(world(f),p[0])==1,"the tune begun for them at once: "+GoodNightOut.plays(world(f),p[0]));})
            .thenIdle(GoodNightOut.HALL_PHRASE-20)
            .thenExecute(()->h.assertTrue(GoodNightOut.plays(world(f),p[0])==1,"not begun again before its end: "+GoodNightOut.plays(world(f),p[0])))
            .thenIdle(30)
            .thenExecute(()->h.assertTrue(world(f).getInt("Phase")>GoodNightOut.TRANSFORM||GoodNightOut.plays(world(f),p[0])==2,"and again once it has run: "+GoodNightOut.plays(world(f),p[0]))));
    }

    /** The owner: "are you sure the npcs in a good night out walk to their seats? Or do they still seat themselves first then slide to
     *  their seats??" A guest walks to their chair on their feet, and sits only once they are at it. */
    @GameTest(template="empty",batch="good_night_walk_to_seat",timeoutTicks=2400)
    public static void guestsWalkToTheirChairsAndOnlyThenSit(GameTestHelper h){
        var f=fixture(h);boolean[] slid={false};String[] how={""};
        built(h,f,s->s.thenExecute(()->f.player("good_night_walk_to_seat",P)).thenIdle(40)
            .thenExecute(()->put(f,person(f,GoodNightPeople.GUEST6),.5,-1.5)).thenIdle(1)
            .thenWaitUntil(()->{var a=person(f,GoodNightPeople.GUEST6);var r=a.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                double far=Math.hypot(r.x-1.5,r.z+6.5);if(far>.5&&a.gesture()==GoodNightPeople.SIT&&!slid[0]){slid[0]=true;how[0]=r+" "+far;}
                h.assertFalse(slid[0],"sat down on the way to the chair: "+how[0]);
                h.assertTrue(far<.3&&a.gesture()==GoodNightPeople.SIT,"walks there and sits: "+r+" "+a.gesture());}));
    }

    /** The owner: "daniel gets stuck at his seat and refuses to sit, continues to dance". When the music stops he goes to his chair
     *  and sits in it. */
    @GameTest(template="empty",batch="good_night_daniel_sits",timeoutTicks=2400)
    public static void danielSitsInHisChairWhenTheMusicStops(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->f.player("good_night_daniel_sits",P)).thenIdle(20)
            .thenExecute(()->{GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",640));put(f,daniel(f),ClubSite.FLOOR_MID.x,ClubSite.FLOOR_MID.z);})
            .thenWaitUntil(()->{var d=daniel(f);var r=d.position().subtract(Vec3.atLowerCornerOf(f.base(P)));var c=ClubSite.HIS_CHAIR;
                double far=Math.hypot(r.x-c.getX()-.5,r.z-c.getZ()-.5);int a=d.act();
                h.assertTrue(far<.6&&(a==DanielEntity.SIT||a==DanielEntity.LAUGH||a==DanielEntity.DRINK),"in his chair, sitting: "+r+" "+far+" act "+a);}));
    }

    /** The owner, December 8: "i would add more npcs to the scene too, to increase immersion". The club is a Friday night's worth full:
     *  a couple dancing on the floor while the music is on, a regular at the bar by the other drinker, a man alone at a table in his
     *  chair; and when it starts, everyone who is still there runs. */
    @GameTest(template="empty",batch="good_night_full",timeoutTicks=2400)
    public static void theClubIsFullOfPeople(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->f.player("good_night_full",P)).thenIdle(200)
            .thenExecute(()->{h.assertTrue(world(f).getInt("Phase")==GoodNightOut.SOCIAL,"still the evening");
                h.assertTrue(GoodNightPeople.ALL.length>=9,"seven people out for the night besides Ruth and the bartender");
                for(int phase:GoodNightPeople.ALL)h.assertTrue(person(f,phase)!=null,"person "+phase+" there");
                for(int phase:new int[]{GoodNightPeople.GUEST3,GoodNightPeople.GUEST4}){var a=person(f,phase);var r=a.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(f.base(P)));
                    h.assertTrue(Math.hypot(r.x-ClubSite.FLOOR_W.x,r.z-ClubSite.FLOOR_W.z)<2.5&&a.gesture()==GoodNightPeople.PARTNER,"a couple dancing on the floor: "+phase+" "+r+" "+a.gesture());}
                var regular=person(f,GoodNightPeople.GUEST5);var rr=regular.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(rr.x>=-7.75&&rr.x<-7&&rr.z<-10.5&&rr.z>-14,"a regular at the bar, on the customers' side of it and not standing in the counter: "+rr);
                var alone=person(f,GoodNightPeople.GUEST6);h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.ActorSeat.of(alone)!=null,"a man in a chair at a table");})
            .thenExecute(()->GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Phase",GoodNightOut.TRANSFORM);t.putInt("Clock",298);}))
            .thenIdle(4).thenExecute(()->{var t=world(f);for(int phase:GoodNightPeople.ALL){if(phase==GoodNightPeople.RUTH||phase==GoodNightPeople.BARMAN)continue;
                var r=GoodNightPeople.rec(t,phase);
                // December 12: the couple and the man alone stay, and hide; everyone else still there runs.
                if(GoodNightPeople.staying(phase))h.assertTrue(GoodNightPeople.stayed(t,phase)&&!r.getBoolean("Fleeing"),"stays and hides: "+phase);
                else h.assertTrue(GoodNightPeople.state(t,phase)==GoodNightPeople.GONE||r.getBoolean("Fleeing"),"everyone left runs: "+phase);}}));
    }

    /** A half of bitter from the bartender; a dance with Ruth; both remembered, and Daniel knows them after it. */
    @GameTest(template="empty",batch="good_night_bar",timeoutTicks=2400)
    public static void aDrinkAndADanceWithRuth(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_bar",P)).thenIdle(10)
            .thenWaitUntil(()->h.assertTrue(person(f,GoodNightPeople.BARMAN)!=null&&person(f,GoodNightPeople.RUTH)!=null,"the bartender and Ruth are in"))
            .thenExecute(()->{var bar=person(f,GoodNightPeople.BARMAN);put(f,bar,-10.5,-14);stand(p[0],-8,-14);LiteraryVignettes.talk(p[0],bar);
                h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_BAR),"the bartender asks");Talk.choose(p[0],GoodNightTexts.B_BITTER);
                h.assertTrue(f.own(p[0],P).getBoolean("Drank")&&holds(p[0],st->st.is(GoodNightRegistry.BITTER.get())&&st.getHoverName().getString().equals(GoodNightTexts.BITTER)),"a half of bitter");
                var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);stand(p[0],.5,-14);LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_RUTH),"Ruth talks");Talk.choose(p[0],GoodNightTexts.R_DANCE);})
            .thenIdle(5).thenExecute(()->{var t=world(f);h.assertTrue(t.getString("DancingWith").equals(p[0].getStringUUID()),"dancing with Ruth");
                h.assertTrue(f.own(p[0],P).getBoolean("Danced")&&f.own(p[0],P).getBoolean("Talked"),"remembered");
                h.assertTrue(GoodNightOut.familiar(t,p[0].getUUID())&&t.getBoolean("Engaged"),"he knows them now, and the evening can go on");
                h.assertTrue(text(GoodNightTexts.account("good_night_bar",f.own(p[0],P))).contains("I danced with Ruth"),"the account");}));
    }

    /** The owner, December 8: "Allow the player to order a drink - one on the house, paid for by the beast before he transforms, make
     *  at least one wolf-themed cocktail". The bartender has a list: bitter, red wine, a gin and tonic, the house's Grey Wolf (Daniel's
     *  own idea), a lemonade. The first one is on Daniel's tab; the tab runs to one each. The Grey Wolf is gin, blackberry, lemon and egg
     *  white, grey as a wolf, and for a minute everything in the dark is a little clearer. */
    @GameTest(template="empty",batch="good_night_order",timeoutTicks=2400)
    public static void aDrinkOnDanielsTabAndTheGreyWolf(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_order",P);p[1]=f.player("good_night_order_two",P);}).thenIdle(10)
            .thenExecute(()->{var bar=person(f,GoodNightPeople.BARMAN);put(f,bar,-10.5,-14);stand(p[0],-8,-14);LiteraryVignettes.talk(p[0],bar);
                h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_BAR),"the bartender asks");
                for(var c:List.of(GoodNightTexts.B_BITTER,GoodNightTexts.B_RED,GoodNightTexts.B_GIN,GoodNightTexts.B_WOLF,GoodNightTexts.B_LEMONADE))h.assertTrue(Talk.replies(p[0]).contains(c),"on the list: "+c);
                Talk.choose(p[0],GoodNightTexts.B_WOLF);
                h.assertTrue(holds(p[0],st->st.is(GoodNightRegistry.WOLF.get())&&st.getHoverName().getString().equals(GoodNightTexts.GREY_WOLF)),"a Grey Wolf");
                h.assertTrue(f.own(p[0],P).getBoolean("Wolf")&&f.own(p[0],P).getBoolean("OnDaniel"),"on Daniel's tab");
                LiteraryVignettes.talk(p[0],bar);h.assertFalse(Talk.replies(p[0]).contains(GoodNightTexts.B_BITTER),"the tab runs to one each");
                stand(p[1],-8,-13);LiteraryVignettes.talk(p[1],bar);Talk.choose(p[1],GoodNightTexts.B_RED);
                h.assertTrue(holds(p[1],st->st.is(GoodNightRegistry.WINE.get())&&st.getHoverName().getString().equals(GoodNightTexts.RED)),"another reader's glass of red, on him too");
                var glass=new ItemStack(GoodNightRegistry.WOLF.get());for(int i=0;i<p[0].getInventory().getContainerSize();i++)if(p[0].getInventory().getItem(i).getHoverName().getString().equals(GoodNightTexts.GREY_WOLF))glass=p[0].getInventory().getItem(i);
                p[0].setItemInHand(InteractionHand.MAIN_HAND,glass.copy());p[0].setItemInHand(InteractionHand.MAIN_HAND,p[0].getMainHandItem().finishUsingItem(f.level(P),p[0]));
                h.assertTrue(p[0].hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION),"the dark a little clearer");
                h.assertTrue(holds(p[0],st->st.is(GoodNightRegistry.GLASS.get())&&GoodNightOut.isClub(st)),"the club's empty glass left, to go back with the club");
                h.assertTrue(text(GoodNightTexts.account("good_night_order",f.own(p[0],P))).contains("Grey Wolf"),"the account remembers it");}));
    }

    /** The turn: hot, he takes his jacket off and it goes over his chair; the jacket taken, the receipt in its pocket. */
    @GameTest(template="empty",batch="good_night_jacket",timeoutTicks=2400)
    public static void theJacketOverHisChairHasTheReceiptInIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_jacket",P);}).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.PRODROME);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",30));put(f,daniel(f),1.5,-9.5);})
            .thenIdle(14).thenExecute(()->{h.assertTrue(world(f).getString("Coat").equals("chair")&&!daniel(f).jacket(),"the jacket off");
                h.assertTrue(ClubBlock.is(at(f,ClubSite.HIS_CHAIR),ClubBlock.Kind.CHAIR)&&ClubBlock.stage(at(f,ClubSite.HIS_CHAIR))==1,"over the back of his chair");
                stand(p[0],1.5,-8);h.assertTrue(hand(p[0],ClubSite.HIS_CHAIR),"a hand on it");
                h.assertTrue(holds(p[0],GoodNightOut::isCoat),"the jacket: "+world(f).getString("Coat")+" "+p[0].getInventory().items);h.assertTrue(holds(p[0],st->GoodNightOut.isCoat(st)&&st.is(GoodNightRegistry.JACKET.get())),"his own jacket, not a leather tunic");h.assertTrue(holds(p[0],st->st.is(Items.WRITTEN_BOOK)&&text(st).contains("Booked us a table for Saturday")),"the receipt");
                h.assertTrue(!f.own(p[0],P).getBoolean("Read")&&world(f).getString("Coat").equals("taken"),"taken, and what is in it not yet read");
                var inv=p[0].getInventory();for(int i=0;i<inv.items.size();i++)if(inv.items.get(i).is(Items.WRITTEN_BOOK)){var book=inv.items.get(i);inv.items.set(i,inv.items.get(0));inv.items.set(0,book);break;}inv.selected=0;
                p[0].gameMode.useItem(p[0],p[0].serverLevel(),p[0].getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue(f.own(p[0],P).getBoolean("Read"),"read, once it is opened");
                h.assertTrue(ClubBlock.stage(at(f,ClubSite.HIS_CHAIR))==0,"the chair bare");}));
    }

    /** The change: no cut, he cannot be hurt through it, the stage's front torn loose as he braces on it, and at its end the beast. */
    @GameTest(template="empty",batch="good_night_change",timeoutTicks=2400)
    public static void theChangeCannotBeInterruptedAndTearsTheStage(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_change",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],-6,-12);GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",150));}).thenIdle(5)
            .thenExecute(()->{var d=daniel(f);h.assertTrue(d.form()==DanielEntity.CHANGING&&d.change()>.15F&&d.change()<.9F,"partway: "+d.change());
                h.assertFalse(d.hurt(f.level(P).damageSources().playerAttack(p[0]),20),"nobody can hurt him through it");
                h.assertTrue(ClubBlock.stage(at(f,new BlockPos(0,0,-23)))==0,"the stage whole yet");
                GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",(int)(GoodNightOut.TRANSFORM_LEN*.72)-2));}).thenIdle(4)
            .thenExecute(()->{h.assertTrue(ClubBlock.stage(at(f,new BlockPos(0,0,-23)))==1&&GoodNightOut.broken(world(f),ClubSite.STAGE_GROUP),"the stage's front torn loose");
                GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",GoodNightOut.TRANSFORM_LEN-2));}).thenIdle(4)
            .thenExecute(()->{var d=daniel(f);h.assertTrue(d.beast()&&d.change()==1&&world(f).getInt("Phase")==GoodNightOut.EUPHORIA,"the beast, glad of itself");
                h.assertTrue(d.masked()&&(d.act()==DanielEntity.UNMASK_SLING||d.act()==DanielEntity.UNMASK_SWALLOW),"the man's face still on it, and about to be rid of it: "+d.act());
                h.assertTrue(faces(f,DanielFace.POOL).size()==1,"blood where he changed");
                h.assertTrue(f.own(p[0],P).getBoolean("SawChange"),"they saw it");}));
    }

    /** His face comes through the change whole and sits on his muzzle; he flings it off, and it flies until it meets the floor or a
     *  wall and stays there in its blood; a club put back takes it and the blood where he changed. */
    @GameTest(template="empty",batch="good_night_face_flung",timeoutTicks=2400)
    public static void heFlingsTheFaceOffAndItLiesWhereItLands(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_face_flung",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],-6,-12);GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);
                GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Clock",GoodNightOut.TRANSFORM_LEN-3);t.putInt("Unmask",GoodNightBeast.SLING);});}).thenIdle(5)
            .thenExecute(()->{var d=daniel(f);h.assertTrue(d.beast()&&d.masked()&&d.act()==DanielEntity.UNMASK_SLING,"the beast wearing his face: "+d.act()+" "+d.masked());
                h.assertTrue(faces(f,DanielFace.POOL).size()==1,"a pool of blood where he changed");h.assertTrue(faces(f,DanielFace.FACE).isEmpty(),"not flung yet");})
            .thenWaitUntil(()->{var fl=faces(f,DanielFace.FACE);h.assertTrue(fl.size()==1&&fl.get(0).stuck()!=null,"flung, and stuck where it landed");})
            .thenExecute(()->{h.assertFalse(daniel(f).masked(),"rid of it");h.assertTrue(world(f).getBoolean("Unmasked"),"and the record knows");})
            .thenIdle(20).thenExecute(()->{var fl=faces(f,DanielFace.FACE);h.assertTrue(fl.size()==1&&fl.get(0).getDeltaMovement().lengthSqr()==0,"it stays where it is");
                GoodNightOut.reset(f.level(P),f.base(P),world(f));
                h.assertTrue(faces(f,DanielFace.FACE).isEmpty()&&faces(f,DanielFace.POOL).isEmpty(),"put back: no face, no blood");}));
    }

    /** Or he tips his head back and swallows it: it is gone when his jaws shut, with nothing left of it, and he goes on. */
    @GameTest(template="empty",batch="good_night_face_swallowed",timeoutTicks=2400)
    public static void heSwallowsTheFace(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_face_swallowed",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],-6,-12);GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);
                GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Clock",GoodNightOut.TRANSFORM_LEN-3);t.putInt("Unmask",GoodNightBeast.SWALLOW);});}).thenIdle(5)
            .thenExecute(()->{var d=daniel(f);h.assertTrue(d.beast()&&d.masked()&&d.act()==DanielEntity.UNMASK_SWALLOW,"the beast wearing his face: "+d.act()+" "+d.masked());})
            .thenWaitUntil(()->h.assertFalse(daniel(f).masked(),"swallowed"))
            .thenExecute(()->{h.assertTrue(daniel(f).actAge()>=DanielEntity.SWALLOW_AT,"when the jaws shut");h.assertTrue(faces(f,DanielFace.FACE).isEmpty(),"nothing left of it");})
            .thenIdle(50).thenExecute(()->h.assertTrue(daniel(f).act()!=DanielEntity.UNMASK_SWALLOW&&faces(f,DanielFace.FACE).isEmpty(),"and he goes on: "+daniel(f).act())));
    }

    /** The hunt: it sees a reader in the hall, goes after them, and hurts them; a pan knocked over is heard from across the room. */
    @GameTest(template="empty",batch="good_night_hunt",timeoutTicks=3000)
    public static void itHuntsAReaderItSeesAndHearsAPanGoOver(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};float[] health={0};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_hunt",P)).thenIdle(10))
            .thenExecute(()->{put(f,daniel(f),.5,-20);stand(p[0],.5,-12);p[0].setNoGravity(false);health[0]=p[0].getHealth();})
            .thenWaitUntil(()->{var d=daniel(f);h.assertTrue(p[0].getUUID().equals(d.target),"after the reader it sees");})
            .thenWaitUntil(()->h.assertTrue(p[0].getHealth()<health[0],"and it hurts them"))
            .thenExecute(()->{p[0].setHealth(p[0].getMaxHealth());stand(p[0],.5,-1.5);var d=daniel(f);d.target=null;d.heardTicks=0;d.mind=GoodNightBeast.PROWL;put(f,d,-6,-20);
                stand(p[0],8.5,-7);h.assertTrue(hand(p[0],ClubSite.PANS[0]),"the pans knocked over");stand(p[0],.5,-1.5);
                h.assertTrue(d.heardTicks>0&&Math.abs(d.heard.x-8.5)<1&&Math.abs(d.heard.z+9.5)<1.5,"it heard them go: "+d.heard);
                h.assertTrue(ClubBlock.stage(at(f,ClubSite.PANS[0]))==1,"the pans down");}));
    }

    /** It stops for Ruth: it looks at her as if it knew her, makes a small noise, and goes on; whoever saw it remembers. */
    @GameTest(template="empty",batch="good_night_known",timeoutTicks=3000)
    public static void itStopsForRuthAsIfItKnewHer(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_known",P)).thenIdle(10))
            .thenExecute(()->{stand(p[0],.5,-1.5);var d=daniel(f);put(f,d,.5,-18);d.setYRot(180);d.recognizeCooldown=0;GoodNightOut.edit(f.in.getServer(),t->GoodNightPeople.state(t,GoodNightPeople.RUTH));
                var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-15.5);stand(p[0],-4,-12);})
            .thenIdle(3).thenExecute(()->h.assertTrue(daniel(f).mind==GoodNightBeast.RECOGNIZE,"it stops for her: "+daniel(f).mind))
            .thenIdle(GoodNightBeast.RECOGNIZE_LEN/2+3).thenExecute(()->h.assertTrue(f.own(p[0],P).getBoolean("Recognized"),"they saw it know her"))
            .thenIdle(GoodNightBeast.RECOGNIZE_LEN/2+2).thenExecute(()->{var d=daniel(f);h.assertTrue(d.mind!=GoodNightBeast.RECOGNIZE&&d.recognizeCooldown>0,"and it goes on");
                h.assertTrue(text(GoodNightTexts.account("good_night_known",f.own(p[0],P))).contains("as if it knew them"),"the account");}));
    }

    /** Killed: it lies where it fell; the evening is over; the reader who hurt it, out on the back lot, killed it; Ruth goes to it. */
    @GameTest(template="empty",batch="good_night_killed",timeoutTicks=3000)
    public static void killedItLiesWhereItFell(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_killed",P)).thenIdle(10))
            .thenExecute(()->{var d=daniel(f);put(f,d,.5,-18);stand(p[0],.5,-16);d.hurt(f.level(P).damageSources().playerAttack(p[0]),30);
                h.assertTrue(d.getHealth()<d.getMaxHealth()&&d.hurtBy.contains(p[0].getUUID()),"it can be hurt now");
                d.hurt(f.level(P).damageSources().playerAttack(p[0]),500);
                h.assertTrue(d.dead()&&d.isAlive(),"it lies there, not gone");})
            .thenIdle(5).thenExecute(()->{var t=world(f);h.assertTrue(t.getBoolean("Killed")&&t.getInt("Phase")==GoodNightOut.AFTER,"over");
                h.assertTrue(daniel(f)!=null&&daniel(f).dead(),"still there");stand(p[0],16.5,-3);})
            .thenIdle(3).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(GoodNightOut.KILLED),"killed it: "+own.getString("Outcome"));
                // December 15: one reader killed it alone, on the dance floor, with Ruth alive to sit by it.
                var said=text(GoodNightTexts.account("good_night_killed",own));
                h.assertTrue(said.contains("I killed it. It lay on the dance floor.")&&!said.contains("We killed it")&&said.contains("Ruth sat down"),"the account: "+said);}));
    }

    /** Long enough: it goes through the east wall, stops at the trees and looks, and runs into them; whoever followed it out saw it go;
     *  Ruth stands in the hole it left and says his coat is still here. */
    @GameTest(template="empty",batch="good_night_breach",timeoutTicks=4000)
    public static void itGoesThroughTheWallIntoTheWoods(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_breach",P)).thenIdle(10))
            .thenExecute(()->{stand(p[0],-10.5,-24);GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Clock",GoodNightOut.RAMPAGE_MAX-2);t.putString("Coat","chair");});put(f,daniel(f),9,-20.5);})
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("Breached"),"the wall gone through"))
            .thenExecute(()->{h.assertTrue(ClubBlock.is(at(f,new BlockPos(13,0,-20)),ClubBlock.Kind.WALL)&&ClubBlock.stage(at(f,new BlockPos(13,0,-20)))==1&&at(f,new BlockPos(14,1,-20)).isAir(),"rubble, and a hole");
                h.assertTrue(f.own(p[0],P).getBoolean("SawBreach"),"they saw it go");})
            .thenWaitUntil(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.AFTER&&daniel(f)==null,"gone into the trees"))
            .thenExecute(()->{stand(p[0],15.5,-17.5);var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,12.5,-20.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean("RuthCoat"),"Ruth: your coat's still here; "+world(f).getInt("AtEdge")+" "+world(f).getString("Coat")+" "+GoodNightPeople.rec(world(f),GoodNightPeople.RUTH)+" at "+person(f,GoodNightPeople.RUTH).position().subtract(Vec3.atLowerCornerOf(f.base(P)))))
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(GoodNightOut.SAW),"saw him go: "+own.getString("Outcome"));
                h.assertTrue(text(GoodNightTexts.account("good_night_breach",own)).contains("Your coat's still here"),"the account");}));
    }

    /** An arm round Ruth: she comes with them, and when she is out they have helped; on the back lot that is their ending. */
    @GameTest(template="empty",batch="good_night_helped",timeoutTicks=3000)
    public static void gettingRuthOut(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_helped",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);t.putBoolean("Gone",true);});
                var d=daniel(f);if(d!=null)d.discard();})
            .thenIdle(3).thenExecute(()->{var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-5.5);stand(p[0],.5,-4.4);LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(p[0].getUUID().equals(GoodNightPeople.helper(world(f),GoodNightPeople.RUTH)),"an arm round her");stand(p[0],.5,-1.6);})
            .thenWaitUntil(()->h.assertTrue(GoodNightPeople.state(world(f),GoodNightPeople.RUTH)==GoodNightPeople.OUT,"she is out"))
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("SavedRuth"),"they got her out");stand(p[0],16.5,-3);})
            .thenIdle(3).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getString("Outcome").equals(GoodNightOut.HELPED),"helped: "+own.getString("Outcome"));
                h.assertTrue(text(GoodNightTexts.account("good_night_helped",own)).contains("I got Ruth out"),"the account");}));
    }

    /** Before anything happens: the crates dragged aside, loudly, and out the service door; they left early. */
    @GameTest(template="empty",batch="good_night_early",timeoutTicks=2400)
    public static void leavingBeforeItStarts(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_early",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],10.5,-6.5);h.assertTrue(hand(p[0],ClubSite.CRATES[0]),"a crate dragged");h.assertTrue(hand(p[0],ClubSite.CRATES[1]),"another");
                h.assertTrue(at(f,ClubSite.CRATES[0]).isAir()&&at(f,ClubSite.CRATES[1]).isAir(),"out of the way");
                h.assertTrue(ClubBlock.is(at(f,ClubSite.ASIDE[0]),ClubBlock.Kind.CRATE),"stacked aside");stand(p[0],15.5,-6.5);})
            .thenIdle(3).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(GoodNightOut.EARLY),"left early: "+own.getString("Outcome"));}));
    }

    /** Two readers in one evening, one with a dog: the dog is never what it goes for; each reader's ending is their own. */
    @GameTest(template="empty",batch="good_night_two",timeoutTicks=3000)
    public static void twoReadersAndADog(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};net.minecraft.world.entity.animal.Wolf[] dog={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->{p[0]=f.player("good_night_one",P);p[1]=f.player("good_night_two",P);}).thenIdle(10))
            .thenExecute(()->{stand(p[0],-6,-12);stand(p[1],.5,-1.5);var w=EntityType.WOLF.create(f.level(P));w.tame(p[0]);put(f,w,.5,-17);f.level(P).addFreshEntity(w);dog[0]=w;
                var d=daniel(f);put(f,d,.5,-19);})
            .thenIdle(40).thenExecute(()->{var d=daniel(f);h.assertFalse(dog[0].getUUID().equals(d.target),"never the dog");
                h.assertTrue(dog[0].getHealth()==dog[0].getMaxHealth(),"the dog unhurt");h.assertTrue(GoodNightOut.companionScene(p[0]),"the dog's reader is in the scene");
                d.hurt(f.level(P).damageSources().playerAttack(p[0]),500);})
            .thenIdle(3).thenExecute(()->{stand(p[0],16.5,-3);stand(p[1],16.5,-2);})
            .thenIdle(3).thenExecute(()->{h.assertTrue(f.own(p[0],P).getString("Outcome").equals(GoodNightOut.KILLED),"the one who killed it");
                h.assertTrue(f.own(p[1],P).getString("Outcome").equals(GoodNightOut.GOT_OUT),"the one who only got out: "+f.own(p[1],P).getString("Outcome"));dog[0].discard();}));
    }

    /** Nobody left in the club for two minutes: it is put back, with nobody in it and everything whole. */
    @GameTest(template="empty",batch="good_night_reset",timeoutTicks=3000)
    public static void theClubIsPutBackWhenEveryoneHasGone(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};ItemStack[] jacket={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_reset",P)).thenIdle(10))
            .thenExecute(()->{GoodNightOut.edit(f.in.getServer(),w->GoodNightBeast.smash(f.level(P),f.base(P),w,List.of(),ClubSite.TABLE_GROUP));f.level(P).setBlock(f.base(P).offset(ClubSite.TABLE),ClubBlock.of(ClubBlock.Kind.TABLE,Direction.NORTH,2),3);
                jacket[0]=GoodNightOut.coat(world(f));f.leave(p[0]);})
            .thenIdle(2).thenExecute(()->GoodNightOut.edit(f.in.getServer(),t->t.putInt("Empty",GoodNightOut.RESET-2)))
            .thenIdle(4).thenExecute(()->{h.assertFalse(world(f).contains("Base"),"the record cleared");h.assertTrue(daniel(f)==null,"nobody there");
                for(int phase:GoodNightPeople.ALL)h.assertTrue(person(f,phase)==null,"person "+phase+" gone");
                h.assertTrue(ClubBlock.stage(at(f,ClubSite.TABLE))==0,"the table whole");f.arrive(p[0],P);})
            .thenIdle(3).thenExecute(()->{h.assertFalse(GoodNightOut.tonight(jacket[0],world(f)),"an actual reset and return cannot revive the previous jacket");h.assertTrue(GoodNightOut.tonight(GoodNightOut.coat(world(f)),world(f)),"the new jacket belongs to this evening");}));
    }

    // ------------------------------------------------------------------------------------------------ 0.4.811, the review's findings
    /** Left to itself, stalking a reader it can see across the room, it winds up and charges: nothing sets its mind for it. */
    @GameTest(template="empty",batch="good_night_charge",timeoutTicks=3000)
    public static void itWindsUpAndChargesOnItsOwn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] charged={false};String[] why={""};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_charge",P)).thenIdle(10))
            // 0.4.813: the reader its only prey, so it does not go after Ruth or the bartender and spring on them instead.
            .thenExecute(()->{alone(f);var d=daniel(f);put(f,d,.5,-21);d.setYRot(0);stand(p[0],.5,-7.5);p[0].setInvulnerable(true);})
            .thenWaitUntil(()->{var d=daniel(f);if(d!=null&&world(f).getInt("Clock")>300&&why[0].isEmpty())why[0]=("mind "+d.mind+" for "+d.mindTicks+" sees "+d.hasLineOfSight(p[0])+" at "+d.distanceTo(p[0])+" prey "+world(f).getInt("Prey")+" target "+d.target+" p "+p[0].position().subtract(Vec3.atLowerCornerOf(f.base(P)))+" d "+d.position().subtract(Vec3.atLowerCornerOf(f.base(P))));if(d==null){var all=f.level(P).getEntitiesOfClass(DanielEntity.class,box(f).inflate(60));var t=world(f);h.assertTrue(false,"he is there: "+all.stream().map(e->e.position().subtract(Vec3.atLowerCornerOf(f.base(P)))+" "+e.form()).toList()+" phase "+t.getInt("Phase")+" D="+t.getString("Daniel")+" killed "+t.getBoolean("Killed")+" gone "+t.getBoolean("Gone")+" at 300: "+why[0]);}if(d.mind==GoodNightBeast.WINDUP||d.mind==GoodNightBeast.CHARGE)charged[0]=true;
                // Run 50627448651: it wandered off round the room out of sight of them and never came back inside the timeout. Out of
                // sight and far off, it is stood back across the room from them; what it does there is still its own doing.
                // About one approach in ten it is on them before it charges, and somebody who neither moves nor is hurt it then strikes at
                // where they stand for good: those two are stood apart again as well.
                if(!charged[0]&&(d.mind==GoodNightBeast.LUNGE||d.distanceTo(p[0])>18&&!d.hasLineOfSight(p[0]))){put(f,d,.5,-21);d.setYRot(0);stand(p[0],.5,-7.5);}
                h.assertTrue(charged[0],"it winds up to charge, unprompted: mind "+d.mind+" for "+d.mindTicks+" sees "+d.hasLineOfSight(p[0])+" at "+d.distanceTo(p[0])+" prey "+world(f).getInt("Prey")+" target "+d.target+" p "+p[0].position().subtract(Vec3.atLowerCornerOf(f.base(P)))+" creative "+p[0].isCreative()+" d "+d.position().subtract(Vec3.atLowerCornerOf(f.base(P))));}));
    }

    // ------------------------------------------------------------------------------------------------ 0.4.813, fast and agile
    /** The owner: "he should be fast, agile. he should stalk and pounce, jump around". Near a reader it can see, it gathers itself and
     *  springs: off the floor at them, and the reader is struck. */
    @GameTest(template="empty",batch="good_night_pounce",timeoutTicks=3000)
    public static void itPouncesOnAReaderNearby(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] sprang={false};float[] health={0};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_pounce",P)).thenIdle(10))
            .thenExecute(()->{var d=dan(f);put(f,d,.5,-19);d.setYRot(0);stand(p[0],.5,-13);health[0]=p[0].getHealth();})
            .thenWaitUntil(()->{var d=dan(f);if(d.mind==GoodNightBeast.POUNCE&&!d.onGround())sprang[0]=true;
                if(d.distanceTo(p[0])<GoodNightBeast.POUNCE_NEAR-.5&&!sprang[0]){put(f,d,.5,-19);stand(p[0],.5,-13);}
                h.assertTrue(sprang[0],"it springs at them: mind "+d.mind+" act "+d.act()+" at "+d.distanceTo(p[0]));})
            .thenWaitUntil(()->h.assertTrue(p[0].getHealth()<health[0],"and they are struck")));
    }

    /** The owner: "Daniel should be able to break the bar itself too". Someone behind the bar is not safe there: it comes at the bar and
     *  tears it up, the glasses on it with it; what is left lies low, and the bar is put back whole with the room. */
    @GameTest(template="empty",batch="good_night_torn",timeoutTicks=3000)
    public static void itTearsUpTheBarToGetAtSomeoneBehindIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_torn",P)).thenIdle(10))
            .thenExecute(()->{var d=dan(f);put(f,d,2.5,-16);d.setYRot(90);stand(p[0],-10.5,-16);p[0].setInvulnerable(true);
                h.assertTrue(ClubBlock.is(at(f,new BlockPos(-9,1,-18)),ClubBlock.Kind.GLASSES),"glasses on the bar");})
            .thenWaitUntil(()->{boolean any=false;for(int g:ClubSite.BAR_GROUPS)any|=GoodNightOut.broken(world(f),g);stand(p[0],-10.5,-16);
                h.assertTrue(any,"the bar torn up: mind "+dan(f).mind+" at "+dan(f).position().subtract(Vec3.atLowerCornerOf(f.base(P))));})
            .thenExecute(()->{int g=-1;for(int k:ClubSite.BAR_GROUPS)if(GoodNightOut.broken(world(f),k))g=k;var at=ClubSite.GROUPS.get(g).at();
                h.assertTrue(ClubBlock.isBroken(at(f,at))&&ClubBlock.low(at(f,at)),"what is left of it lies low: "+at(f,at));
                ClubSite.put(f.level(P),f.base(P));h.assertTrue(ClubBlock.stage(at(f,at))==0,"put back whole");
                h.assertTrue(ClubBlock.is(at(f,new BlockPos(-9,1,-18)),ClubBlock.Kind.GLASSES),"and its glasses with it");}));
    }

    /** The owner: "ensure vanilla minecraft music can't play during the vignette". Every story keeps the game's music out. */
    @GameTest(template="empty",batch="good_night_quiet")
    public static void theGamesMusicIsKeptOutOfEveryStory(GameTestHelper h){
        for(var place:LabyrinthPlace.values())if(LiteraryRooms.isLiterary(place)||LiteraryRooms.outside(place))h.assertTrue(LiteraryRooms.quietsMusic(place),"no game music in "+place);
        h.assertTrue(LiteraryRooms.quietsMusic(LabyrinthPlace.GOOD_NIGHT_OUT)&&LiteraryRooms.quietsMusic(LabyrinthPlace.TETHER)&&LiteraryRooms.quietsMusic(LabyrinthPlace.STARWARD),"the club, the station, the course");
        h.assertFalse(LiteraryRooms.quietsMusic(null),"nowhere in particular: the game's own");h.succeed();
    }

    /** The club put back takes its own things (his jacket, the receipt, the drinks) and nothing a reader dropped there. */
    @GameTest(template="empty",batch="good_night_keep",timeoutTicks=2400)
    public static void aResetKeepsWhatReadersDropped(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_keep",P)).thenIdle(10)
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);
                var sword=new net.minecraft.world.entity.item.ItemEntity(l,b.getX()+.5,b.getY()+.2,b.getZ()-12,new ItemStack(Items.DIAMOND_SWORD));sword.setNoGravity(true);l.addFreshEntity(sword);
                var coat=new net.minecraft.world.entity.item.ItemEntity(l,b.getX()+1.5,b.getY()+.2,b.getZ()-12,GoodNightOut.coat(world(f)));coat.setNoGravity(true);l.addFreshEntity(coat);
                var receipt=new net.minecraft.world.entity.item.ItemEntity(l,b.getX()+2.5,b.getY()+.2,b.getZ()-12,GoodNightOut.club(GoodNightTexts.receipt(),world(f)));receipt.setNoGravity(true);l.addFreshEntity(receipt);})
            .thenIdle(2).thenExecute(()->{var l=f.level(P);GoodNightOut.reset(l,f.base(P),world(f));
                var left=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,box(f));
                h.assertTrue(left.stream().anyMatch(e->e.getItem().is(Items.DIAMOND_SWORD)),"the reader's sword is still there: "+left);
                h.assertFalse(left.stream().anyMatch(e->GoodNightOut.isCoat(e.getItem())||e.getItem().is(Items.WRITTEN_BOOK)),"the club's own things gone: "+left);
                for(var e:left)e.discard();}));
    }

    /** With no room for it, the jacket goes on the floor at their feet, not nowhere; a jacket from an evening before this one is only
     *  a jacket, and nothing in this evening knows it. */
    @GameTest(template="empty",batch="good_night_coat_full",timeoutTicks=2400)
    public static void aFullPocketDoesNotLoseTheJacketAndAnOldOneIsNotHis(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_coat_full",P);}).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.PRODROME);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",30));put(f,daniel(f),1.5,-9.5);})
            .thenIdle(14).thenExecute(()->{h.assertTrue(world(f).getString("Coat").equals("chair"),"the jacket over his chair");
                var inv=p[0].getInventory();for(int i=0;i<inv.items.size();i++)inv.items.set(i,new ItemStack(Items.COBBLESTONE,64));
                stand(p[0],1.5,-8);h.assertTrue(hand(p[0],ClubSite.HIS_CHAIR),"a hand on it");})
            .thenIdle(2).thenExecute(()->{var dropped=f.level(P).getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p[0].getBoundingBox().inflate(3),e->GoodNightOut.isCoat(e.getItem()));
                h.assertTrue(holds(p[0],GoodNightOut::isCoat)||!dropped.isEmpty(),"the jacket is somewhere: at their feet");
                for(var e:dropped)e.discard();p[0].getInventory().clearContent();
                var first=world(f);var old=GoodNightOut.coat(first);
                var next=new CompoundTag();GoodNightOut.beginRound(next);
                h.assertFalse(GoodNightOut.tonight(old,next),"a new record cannot repeat the old evening");
                GoodNightOut.edit(f.in.getServer(),GoodNightOut::beginRound);
                p[0].setItemInHand(InteractionHand.MAIN_HAND,old);
                h.assertFalse(GoodNightOut.withCoat(p[0]),"last evening's jacket is not his tonight");
                p[0].setItemInHand(InteractionHand.MAIN_HAND,GoodNightOut.coat(world(f)));h.assertTrue(GoodNightOut.withCoat(p[0]),"tonight's is");
                p[0].setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);}));
    }

    /** What kills it is what gets through its hide: a blow that would have been enough without its armor is not, and a second blow
     *  inside the first one's moment only counts for what it adds. */
    @GameTest(template="empty",batch="good_night_armor",timeoutTicks=3000)
    public static void aKillingBlowIsWhatGetsThroughItsHide(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_armor",P)).thenIdle(10))
            .thenExecute(()->{var d=daniel(f);put(f,d,.5,-18);stand(p[0],.5,-16);d.invulnerableTime=0;d.setHealth(10);
                d.hurt(f.level(P).damageSources().playerAttack(p[0]),10.2F);
                h.assertFalse(d.dead(),"10.2 against 10 health, less its armor, does not kill it: "+d.getHealth());
                h.assertTrue(d.getHealth()>0&&d.getHealth()<10,"but it is hurt: "+d.getHealth());
                d.setHealth(6);d.hurt(f.level(P).damageSources().playerAttack(p[0]),12F);
                h.assertFalse(d.dead(),"a second blow at once counts only for what it adds: "+d.getHealth());
                d.invulnerableTime=0;d.hurt(f.level(P).damageSources().playerAttack(p[0]),40F);h.assertTrue(d.dead()&&d.isAlive(),"and a real killing blow lays it down");}));
    }

    /** An account holds what its reader could see: in the kitchen behind its door, they did not see him change; come out, they do. */
    @GameTest(template="empty",batch="good_night_unseen",timeoutTicks=2400)
    public static void anAccountOnlyHoldsWhatTheyCouldSee(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_unseen",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],10.5,-6.5);GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",100));})
            .thenIdle(20).thenExecute(()->{h.assertTrue(ClubSite.inKitchen(p[0].position().subtract(Vec3.atLowerCornerOf(f.base(P)))),"in the kitchen");
                h.assertFalse(f.own(p[0],P).getBoolean("SawChange"),"behind the kitchen door, they did not see it");stand(p[0],-6,-12);})
            .thenIdle(5).thenExecute(()->h.assertTrue(f.own(p[0],P).getBoolean("SawChange"),"out in the hall, they did")));
    }

    /** His movements keep their own time: how long he has been at what he is doing is the world's clock, not the age of whichever copy
     *  of him is looking, and it comes through a save. */
    @GameTest(template="empty",batch="good_night_clock",timeoutTicks=200)
    public static void hisMovementsKeepTheirTimeThroughASave(GameTestHelper h){
        var l=h.getLevel();var d=GoodNightRegistry.DANIEL.get().create(l);d.act(DanielEntity.UNMASK_SLING);
        h.startSequence().thenIdle(12).thenExecute(()->{int age=d.actAge();h.assertTrue(age>=10&&age<=14,"twelve ticks into it: "+age);
            var saved=new CompoundTag();d.saveWithoutId(saved);var back=GoodNightRegistry.DANIEL.get().create(l);back.load(saved);
            h.assertTrue(back.act()==DanielEntity.UNMASK_SLING&&Math.abs(back.actAge()-age)<=1,"the same act, as far in, after a save: "+back.actAge());
            back.tickCount+=500;h.assertTrue(Math.abs(back.actAge()-age)<=1,"whatever this copy's own age: "+back.actAge());}).thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.811, how it hunts
    /** It sees ahead of it, not behind: a reader standing still at its back is not seen; in front of it, they are. */
    @GameTest(template="empty",batch="good_night_behind",timeoutTicks=3000)
    public static void itDoesNotSeeSomeoneBehindIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] seen={false};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_behind",P)).thenIdle(10))
            .thenExecute(()->{var d=dan(f);put(f,d,.5,-14);d.setYRot(180);d.setYHeadRot(180);d.setYBodyRot(180);stand(p[0],.5,-8);p[0].setInvulnerable(true);})
            .thenExecuteFor(40,()->{var d=dan(f);if(d!=null&&p[0].getUUID().equals(d.target))seen[0]=true;})
            .thenExecute(()->{h.assertFalse(seen[0],"a reader still at its back is not seen");var d=dan(f);
                var ahead=Vec3.directionFromRotation(0,d.getYHeadRot()).scale(6);var dr=d.position().subtract(Vec3.atLowerCornerOf(f.base(P)));stand(p[0],dr.x+ahead.x,dr.z+ahead.z);})
            .thenWaitUntil(()->h.assertTrue(p[0].getUUID().equals(dan(f).target),"in front of it, they are")));
    }

    /** Blood is followed where it went, mark by mark, not to wherever the bleeding reader is now. */
    @GameTest(template="empty",batch="good_night_scent",timeoutTicks=3000)
    public static void itFollowsTheTrailNotTheReader(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] straight={false};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_scent",P)).thenIdle(10))
            .thenExecute(()->alone(f)).thenExecute(()->{var d=dan(f);put(f,d,-8,-8);d.setYRot(0);d.setYHeadRot(0);d.setYBodyRot(0);d.getNavigation().stop();
                for(int g:ClubSite.SPEAKERS)GoodNightOut.edit(f.in.getServer(),t->{var a=t.getIntArray("Groups");if(a.length<ClubSite.GROUPS.size())a=java.util.Arrays.copyOf(a,ClubSite.GROUPS.size());a[g]=1;t.putIntArray("Groups",a);});
                stand(p[0],-8,-20);p[0].setHealth(6);p[0].setInvulnerable(true);})
            .thenExecuteFor(25,()->{var d=dan(f);put(f,d,-8,-8);d.setYRot(0);d.setYHeadRot(0);d.setYBodyRot(0);d.getNavigation().stop();d.target=null;d.mind=GoodNightBeast.PROWL;})
            .thenExecute(()->{h.assertTrue(dan(f).trail.size()>=2,"a trail laid where they stood: "+dan(f).trail.size());stand(p[0],.5,-1.5);})
            .thenWaitUntil(()->{var d=dan(f);if(p[0].getUUID().equals(d.target))straight[0]=true;var dr=d.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertFalse(straight[0],"it did not go straight to where they are now");
                h.assertTrue(Math.hypot(dr.x+8,dr.z+20)<2.5,"it went where the blood is: "+dr+" trail "+d.trail.size());})
            .thenIdle(1));
    }

    /** Something thrown is heard where it lands; and feet walking close behind it on the boards are heard, though they are not seen. */
    @GameTest(template="empty",batch="good_night_thrown",timeoutTicks=3000)
    public static void itHearsWhatLandsAndFeetOnTheBoards(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_thrown",P)).thenIdle(10))
            .thenExecute(()->alone(f)).thenExecute(()->{var d=dan(f);put(f,d,-6,-20);d.heardTicks=0;d.target=null;stand(p[0],.5,-1.5);p[0].setInvulnerable(true);
                var l=f.level(P);var b=f.base(P);var thrown=new net.minecraft.world.entity.item.ItemEntity(l,b.getX()+6.5,b.getY()+2.5,b.getZ()-13.5,new ItemStack(Items.GLASS_BOTTLE));thrown.setDeltaMovement(0,0,0);l.addFreshEntity(thrown);})
            .thenWaitUntil(()->{var d=dan(f);h.assertTrue(d.heardTicks>0&&Math.abs(d.heard.x-6.5)<1.2&&Math.abs(d.heard.z+13.5)<1.2,"it heard the bottle land: "+d.heard+" "+d.heardTicks);})
            .thenExecute(()->{for(var e:f.level(P).getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,box(f)))e.discard();
                var d=dan(f);put(f,d,-4,-18);d.setYRot(180);d.setYHeadRot(180);d.setYBodyRot(180);d.heardTicks=0;d.mind=GoodNightBeast.PROWL;stand(p[0],-4,-13);})
            .thenExecuteFor(12,()->{var b=f.base(P);p[0].teleportTo(p[0].getX()+.15,b.getY(),p[0].getZ());p[0].setOnGround(true);})
            .thenExecute(()->{var d=dan(f);h.assertTrue(d.heardTicks>0&&Math.hypot(d.heard.x-p[0].getX()+f.base(P).getX(),d.heard.z-p[0].getZ()+f.base(P).getZ())<2.5,"it heard them walk: "+d.heard+" "+d.heardTicks);}));
    }

    /** Where it heard something, it stops and listens, then looks behind the cover near there; and what it tears at when it cannot get
     *  through is what is in its way, not merely what is nearest. */
    @GameTest(template="empty",batch="good_night_search",timeoutTicks=3000)
    public static void itStopsToListenAndSearchesTheCover(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] listened={false};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_search",P)).thenIdle(10))
            .thenExecute(()->alone(f)).thenExecute(()->{var t=world(f);int wall=ClubSite.group(new BlockPos(7,0,-20));
                h.assertTrue(GoodNightBeast.inTheWay(t,new Vec3(4.5,0,-19.5),new Vec3(10.5,0,-19.5))==wall,"the partition between it and where it is going");
                stand(p[0],.5,-1.5);p[0].setInvulnerable(true);var d=dan(f);put(f,d,-6,-20);d.target=null;GoodNightOut.noise(f.level(P),f.base(P),t,new Vec3(-2.5,0,-12.5),30);})
            .thenWaitUntil(()->{var d=dan(f);if(d.mind==GoodNightBeast.LISTEN)listened[0]=true;h.assertTrue(listened[0],"it stops and listens where it heard it: mind "+d.mind);})
            .thenWaitUntil(()->h.assertTrue(dan(f).mind==GoodNightBeast.SEARCH&&!dan(f).searchLeft.isEmpty(),"then it looks behind the cover there: "+dan(f).mind)));
    }

    /** The change over: his first breath, hard and then easy; his hands, looked at; the dance the man danced; and longer at it all. */
    @GameTest(template="empty",batch="good_night_euphoria",timeoutTicks=2400)
    public static void hisFirstBreathHisHandsAndTheMansDance(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_euphoria",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],.5,-1.5);GoodNightOut.skipTo(server,GoodNightOut.EUPHORIA);GoodNightOut.edit(server,t->{t.remove("Gone");t.putInt("Clock",GoodNightBeast.BREATH_AT+8);});})
            .thenWaitUntil(()->{var d=daniel(f);h.assertTrue(d!=null&&d.act()==DanielEntity.BREATHE,"his first breath: "+(d==null?"none":d.act()));})
            .thenExecute(()->GoodNightOut.edit(server,t->t.putInt("Clock",GoodNightBeast.HANDS_AT+10))).thenIdle(2)
            .thenExecute(()->h.assertTrue(dan(f).act()==DanielEntity.EXAMINE,"his hands: "+dan(f).act()))
            .thenExecute(()->GoodNightOut.edit(server,t->t.putInt("Clock",GoodNightBeast.ROAR_AT+20))).thenIdle(2)
            .thenExecute(()->{h.assertTrue(dan(f).act()==DanielEntity.DANCE_STEP,"the man's dance: "+dan(f).act());
                h.assertTrue(GoodNightOut.EUPHORIA_LEN>=480&&GoodNightOut.EUPHORIA_LEN<=560,"about twenty-five seconds of it");}));
    }

    /** Ruth near him when it is over: he comes to her slowly and reaches for her, and she lets him; his claws come too close, she pulls
     *  away, unhurt, and he looks at his hand. */
    @GameTest(template="empty",batch="good_night_reach",timeoutTicks=2400)
    public static void heReachesForRuthAndHisHandIsWrong(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] reached={false};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_reach",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],.5,-1.5);GoodNightOut.skipTo(server,GoodNightOut.EUPHORIA);GoodNightOut.edit(server,t->{t.remove("Gone");t.putInt("Clock",GoodNightBeast.REACH_AT-6);});})
            .thenWaitUntil(()->h.assertTrue(daniel(f)!=null&&person(f,GoodNightPeople.RUTH)!=null,"both there"))
            .thenExecute(()->{put(f,dan(f),-5,-19.5);put(f,person(f,GoodNightPeople.RUTH),-5,-14);})
            .thenWaitUntil(()->{var d=dan(f);if(d.act()==DanielEntity.REACH)reached[0]=true;h.assertTrue(reached[0],"he reaches for her: "+d.act()+" at "+world(f).getInt("Clock"));})
            .thenExecute(()->h.assertTrue(person(f,GoodNightPeople.RUTH).distanceTo(dan(f))<2.6,"she lets him come that close"))
            .thenWaitUntil(()->h.assertTrue(dan(f).act()==DanielEntity.DISTRESS,"he looks at his hand: "+dan(f).act()))
            .thenWaitUntil(()->h.assertTrue(world(f).getBoolean("Reached"),"and then it is done with"))
            .thenExecute(()->{var ruth=person(f,GoodNightPeople.RUTH);h.assertTrue(ruth.distanceTo(dan(f))>3.2,"she pulled away from him: "+ruth.distanceTo(dan(f)));
                h.assertTrue(GoodNightPeople.state(world(f),GoodNightPeople.RUTH)==GoodNightPeople.EVENING&&!GoodNightPeople.rec(world(f),GoodNightPeople.RUTH).getBoolean("Hurt"),"unhurt");}));
    }

    /** The first thing he breaks, he stops over, as if surprised that he could. */
    @GameTest(template="empty",batch="good_night_strength",timeoutTicks=2400)
    public static void theFirstThingHeBreaksSurprisesHim(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] seen={false};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_strength",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],.5,-1.5);GoodNightOut.skipTo(server,GoodNightOut.EUPHORIA);GoodNightOut.edit(server,t->{t.remove("Gone");t.putBoolean("Reached",true);t.putInt("Clock",GoodNightBeast.REACH_AT+4);});})
            .thenWaitUntil(()->h.assertTrue(daniel(f)!=null,"he is there"))
            .thenExecute(()->{alone(f);put(f,dan(f),2.5,-13.5);})
            .thenWaitUntil(()->{var d=dan(f);if(d.act()==DanielEntity.STRENGTH)seen[0]=true;h.assertTrue(seen[0],"stopped over it: "+d.act()+" broke "+world(f).getBoolean("Surprised"));}));
    }

    /** A speaker smashed goes quiet by itself: the others go on where they were in the music; and his breathing keeps its own pattern. */
    @GameTest(template="empty",batch="good_night_speakers",timeoutTicks=2400)
    public static void aSmashedSpeakerStopsAloneAndHisBreathKeepsItsPattern(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_speakers",P)).thenIdle(10))
            .thenExecute(()->{alone(f);stand(p[0],.5,-1.5);
                var each=new java.util.HashSet<Object>();for(int k=0;k<ClubSite.SPEAKERS.length;k++){each.add(GoodNightRegistry.music(k,true));each.add(GoodNightRegistry.music(k,false));}
                h.assertTrue(each.size()==ClubSite.SPEAKERS.length*2,"each speaker its own sound, so it can be stopped by itself");
                GoodNightOut.edit(f.in.getServer(),t->GoodNightBeast.smash(f.level(P),f.base(P),t,List.of(p[0]),ClubSite.SPEAKERS[0]));
                var t=world(f);h.assertTrue(GoodNightOut.speakers(t)==3,"one gone");h.assertFalse(t.getBoolean("Restart"),"the others not started over");
                int n=0;for(int c=0;c<GoodNightBeast.BREATH_CYCLE;c++){if(GoodNightBeast.breath(c)>0)n++;h.assertTrue(GoodNightBeast.breath(c)==GoodNightBeast.breath(c+GoodNightBeast.BREATH_CYCLE),"the same each time");}
                h.assertTrue(n==3,"two short, one long: "+n);}));
    }

    private static void askForDance(ServerPlayer p,LiteraryActor ruth){
        LiteraryVignettes.talk(p,ruth);Talk.choose(p,GoodNightTexts.R_DANCE);
    }
    /** A turn due exactly at the bell is kept. A second person cannot claim the same reservation. */
    @GameTest(template="empty",batch="good_night_turns",timeoutTicks=2400)
    public static void aSecondReaderWaitsTheirTurnWithRuth(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};int[] expires={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_first",P);p[1]=f.player("good_night_second",P);p[2]=f.player("third_dancer",P);}).thenIdle(10)
            .thenExecute(()->{
                var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);
                stand(p[0],.5,-14);stand(p[1],1.5,-14.5);stand(p[2],-.5,-14.5);
                GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Engaged",true);t.putInt("EngagedAt",0);t.putInt("Clock",GoodNightOut.SOCIAL_ENGAGED-GoodNightOut.DANCE_LEN);});
                askForDance(p[0],ruth);expires[0]=world(f).getInt("DanceUntil");
                askForDance(p[1],ruth);askForDance(p[2],ruth);
                h.assertTrue(world(f).getString("DanceNext").equals(p[1].getStringUUID())&&said(p[2]).contains(GoodNightTexts.R_BOOKED),"one waiting place, no double promise");
                h.assertFalse(f.own(p[1],P).getBoolean("Danced"),"the second has not danced");
            }).thenIdle(3).thenExecute(()->{
                var ruth=person(f,GoodNightPeople.RUTH);
                askForDance(p[0],ruth);askForDance(p[1],ruth);
                h.assertTrue(world(f).getInt("DanceUntil")==expires[0]&&world(f).getString("DanceNext").equals(p[1].getStringUUID()),"asking again cannot move the handoff");
            }).thenWaitUntil(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.PRODROME,"the social phase ends"))
            .thenExecute(()->{
                h.assertTrue(world(f).getString("DancingWith").equals(p[1].getStringUUID()),"the handoff happened on the last social tick");
                h.assertTrue(f.own(p[1],P).getBoolean("Danced")&&!f.own(p[2],P).getBoolean("Danced")&&world(f).getString("DanceNext").isEmpty(),"only the promised partner danced");
            }));
    }

    @AfterBatch(batch="good_night_late_dance") public static void lateDanceDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_late_dance",timeoutTicks=2400)
    public static void ruthDeclinesADanceDueOneTickAfterTheBell(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("first_dancer",P);p[1]=f.player("late_dancer",P);}).thenIdle(10)
            .thenExecute(()->{
                var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);
                stand(p[0],.5,-14);stand(p[1],1.5,-14.5);
                GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Engaged",true);t.putInt("EngagedAt",0);t.putInt("Clock",GoodNightOut.SOCIAL_ENGAGED-GoodNightOut.DANCE_LEN+1);});
                askForDance(p[0],ruth);askForDance(p[1],ruth);
                h.assertTrue(said(p[1]).contains(GoodNightTexts.R_LATE)&&world(f).getString("DanceNext").isEmpty(),"an honest answer when the next turn cannot start");
                h.assertTrue(world(f).getString("DancingWith").equals(p[0].getStringUUID())&&!f.own(p[1],P).getBoolean("Danced"),"first partner keeps the dance");
            }));
    }

    /** The owner, December 8: "the individual npcs should have appropriately grotesque death renderings too". Ruth and the bartender,
     *  struck the second time, lie dead where they were killed (laid on the floor and drawn in their wounds, client side), and stay so:
     *  nothing poses them again. */
    @GameTest(template="empty",batch="good_night_dead",timeoutTicks=2400)
    public static void theDeadLieAsTheyWereKilled(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_dead",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);t.putBoolean("Gone",true);});
                var d=daniel(f);if(d!=null)d.discard();})
            .thenIdle(3).thenExecute(()->{
                for(int phase:new int[]{GoodNightPeople.RUTH,GoodNightPeople.BARMAN}){var a=person(f,phase);h.assertTrue(a!=null,"there: "+phase);
                    GoodNightOut.edit(f.in.getServer(),t->{GoodNightPeople.struck(f.level(P),f.base(P),t,phase,a,java.util.List.of(p[0]));GoodNightPeople.struck(f.level(P),f.base(P),t,phase,a,java.util.List.of(p[0]));});
                    h.assertTrue(GoodNightPeople.state(world(f),phase)==GoodNightPeople.DEAD,"killed: "+phase);
                    h.assertTrue(a.gesture()==GoodNightPeople.FALLEN,"and lies as they were killed, not sat up against something: "+phase+" "+a.gesture());}})
            .thenIdle(40).thenExecute(()->{for(int phase:new int[]{GoodNightPeople.RUTH,GoodNightPeople.BARMAN}){var a=person(f,phase);
                h.assertTrue(a!=null&&a.gesture()==GoodNightPeople.FALLEN,"and still lies so: "+phase+" "+(a==null?"gone":a.gesture()));}}));
    }

    /** A reader with an arm round the bartender is killed: he is let go, and goes on by himself as he can. */
    @GameTest(template="empty",batch="good_night_escort",timeoutTicks=2400)
    public static void whoeverHasTheBartenderDiesAndHeIsLetGo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_escort",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);t.putBoolean("Gone",true);});
                var d=daniel(f);if(d!=null)d.discard();})
            .thenIdle(3).thenExecute(()->{var bar=person(f,GoodNightPeople.BARMAN);put(f,bar,-8,-14);stand(p[0],-7,-14);LiteraryVignettes.talk(p[0],bar);
                h.assertTrue(p[0].getUUID().equals(GoodNightPeople.helper(world(f),GoodNightPeople.BARMAN)),"an arm round him");
                p[0].hurt(f.level(P).damageSources().genericKill(),1000);h.assertFalse(p[0].isAlive(),"they are dead");})
            .thenIdle(3).thenExecute(()->{h.assertTrue(GoodNightPeople.helper(world(f),GoodNightPeople.BARMAN)==null,"he is let go");
                int st=GoodNightPeople.state(world(f),GoodNightPeople.BARMAN);h.assertTrue(st!=GoodNightPeople.OUT&&st!=GoodNightPeople.DEAD,"and is neither out nor dead: "+st);}));
    }

    /** A reader who loses their connection partway through the change: the evening waits for them, and goes on where it was when
     *  they are back, with what they saw still theirs. */
    @GameTest(template="empty",batch="good_night_return",timeoutTicks=2400)
    public static void theChangeWaitsForAReaderWhoReconnects(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] at={0};float[] was={0};UUID[] id={null};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_return",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],-6,-12);GoodNightOut.skipTo(server,GoodNightOut.TRANSFORM);GoodNightOut.edit(server,t->t.putInt("Clock",150));}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("SawChange"),"they saw it begin");at[0]=world(f).getInt("Clock");was[0]=dan(f).change();id[0]=p[0].getUUID();
                server.getPlayerList().remove(p[0]);f.players.remove(p[0]);})
            .thenIdle(40).thenExecute(()->{h.assertTrue(world(f).getInt("Clock")==at[0],"the evening waits: "+world(f).getInt("Clock")+" "+at[0]);
                var d=dan(f);h.assertTrue(d.form()==DanielEntity.CHANGING&&d.change()==was[0],"he is where he was in it");
                p[0]=NativeTestPlayers.survival(h,"good_night_return",id[0]);f.players.add(p[0]);})
            .thenIdle(5).thenExecute(()->{h.assertTrue(world(f).getInt("Clock")>at[0],"and goes on with them back");
                h.assertTrue(f.own(p[0],P).getBoolean("SawChange"),"what they saw is still theirs");h.assertTrue(dan(f).change()>was[0],"the change going on");}));
    }

    /** A reply that comes too late does nothing: Ruth's "yes" is not given from across the room, nor once the evening has turned; the
     * bartender pours nothing after it has. */
    @GameTest(template="empty",batch="good_night_late",timeoutTicks=2400)
    public static void aLateReplyDoesNothing(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_late",P)).thenIdle(10)
            .thenExecute(()->{var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);stand(p[0],.5,-14);LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_RUTH),"Ruth asks");
                stand(p[0],.5,8);Talk.choose(p[0],GoodNightTexts.R_DANCE);
                h.assertTrue(world(f).getString("DancingWith").isEmpty()&&!f.own(p[0],P).getBoolean("Danced"),"no dance from across the room");
                stand(p[0],.5,-14);LiteraryVignettes.talk(p[0],person(f,GoodNightPeople.RUTH));
                var bar=person(f,GoodNightPeople.BARMAN);
                GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);Talk.choose(p[0],GoodNightTexts.R_DANCE);
                h.assertTrue(world(f).getString("DancingWith").isEmpty()&&!f.own(p[0],P).getBoolean("Danced"),"none once the evening has turned");})
            .thenExecute(()->{GoodNightOut.edit(f.in.getServer(),t->t.putInt("Phase",GoodNightOut.SOCIAL));
                var bar=person(f,GoodNightPeople.BARMAN);put(f,bar,-8,-14);stand(p[0],-7,-14);LiteraryVignettes.talk(p[0],bar);
                h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_BAR),"the bartender asks");
                GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);Talk.choose(p[0],GoodNightTexts.B_BITTER);
                h.assertTrue(!f.own(p[0],P).getBoolean("Drank"),"and nothing poured after");}));
    }

    @AfterBatch(batch="good_night_cover_contact") public static void coverDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_cover_contact",timeoutTicks=2400)
    public static void aSolidWallProtectsFromContact(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_cover_contact",P)).thenIdle(10)
            .thenExecute(()->{var d=dan(f);var l=f.level(P);var b=f.base(P);
                // Clear a little strip of hall and put a full-height test partition between two nearby bodies.
                for(int x=-2;x<=2;x++)for(int y=0;y<4;y++)l.setBlock(b.offset(x,y,-15),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
                put(f,d,-.25,-14.5);stand(p[0],1.25,-14.5);
                h.assertTrue(GoodNightBeast.canStrike(d,p[0],1.9),"in pounce range with no cover");
                for(int y=0;y<4;y++)l.setBlock(b.offset(0,y,-15),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),3);
                h.assertFalse(GoodNightBeast.canStrike(d,p[0],1.9),"a pounce cannot reach through a solid partition");
                h.assertFalse(GoodNightBeast.canStrike(d,p[0],1.6),"a charge cannot reach through a solid partition");
                ClubSite.put(l,b);}));
    }
    @AfterBatch(batch="good_night_natural_evening") public static void naturalDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_natural_evening",timeoutTicks=12500)
    public static void aWholeEveningWithoutSkippingPhases(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var phases=new java.util.HashSet<Integer>();
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_natural",P);stand(p[0],.5,-1.5);p[0].setInvulnerable(true);})
            .thenWaitUntil(()->{var t=world(f);int phase=t.getInt("Phase");phases.add(phase);
                h.assertTrue(phase==GoodNightOut.AFTER,"the unaccelerated evening reaches its aftermath: "+phase+" clock "+t.getInt("Clock"));})
            .thenExecute(()->{for(int phase=GoodNightOut.SOCIAL;phase<=GoodNightOut.AFTER;phase++)h.assertTrue(phases.contains(phase),"observed natural phase "+phase);
                h.assertTrue(world(f).getBoolean("Breached")&&world(f).getBoolean("Gone"),"the beast leaves through the wall");}));
    }

    @AfterBatch(batch="good_night_crate_destinations") public static void crateDestinationsDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_crate_destinations",timeoutTicks=2400)
    public static void aCrateCannotBeDraggedOntoAnotherReader(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_crate_mover",P);p[1]=f.player("good_night_crate_blocker",P);}).thenIdle(10)
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var cells=ClubSite.ASIDE;
                for(int i=0;i<cells.length;i++)l.setBlock(b.offset(cells[i]),i==0?Blocks.AIR.defaultBlockState():Blocks.STONE.defaultBlockState(),3);
                stand(p[1],cells[0].getX()+.5,cells[0].getZ()+.5);
                var c=ClubSite.CRATES[0];stand(p[0],c.getX()-.5,c.getZ()+.5);
                GoodNightOut.click(p[0],b,c,f.own(p[0],P));
                h.assertTrue(ClubBlock.is(at(f,c),ClubBlock.Kind.CRATE)&&at(f,cells[0]).isAir(),"the crate waits when the only free destination is occupied");
                stand(p[1],.5,-1.5);GoodNightOut.click(p[0],b,c,f.own(p[0],P));
                h.assertTrue(at(f,c).isAir()&&ClubBlock.is(at(f,cells[0]),ClubBlock.Kind.CRATE),"the crate can now be moved");ClubSite.put(l,b);}));
    }

    @AfterBatch(batch="good_night_return_to_floor") public static void returnToFloorDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_return_to_floor",timeoutTicks=2400)
    public static void danielLeavesHisCoatAndWalksBackToTheFloor(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] stood={false};var chair=ClubSite.HIS_CHAIR;
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_return_to_floor",P);stand(p[0],.5,-1.5);}).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.PRODROME);
                GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",30));put(f,dan(f),chair.getX()+.5,chair.getZ()+.5);dan(f).act(DanielEntity.SIT);})
            .thenWaitUntil(()->h.assertTrue(!dan(f).jacket()&&"chair".equals(world(f).getString("Coat")),"he takes off his coat"))
            .thenWaitUntil(()->h.assertTrue(world(f).getInt("Clock")>=125,"he hears the till"))
            .thenExecute(()->h.assertTrue(dan(f).act()==DanielEntity.SIT,"he listens from the chair"))
            .thenWaitUntil(()->h.assertTrue(dan(f).act()==DanielEntity.CATCH,"he catches the glass"))
            .thenWaitUntil(()->h.assertTrue(dan(f).act()==DanielEntity.RISE,"he rises before walking"))
            .thenWaitUntil(()->{var d=dan(f);var r=d.position().subtract(Vec3.atLowerCornerOf(f.base(P)));var floor=ClubSite.FLOOR_MID;
                if(r.z<chair.getZ()-.5&&r.z>floor.z+1.5&&d.act()==DanielEntity.IDLE)stood[0]=true;
                h.assertTrue(Math.hypot(r.x-floor.x,r.z-floor.z)<1.35,"he walks to the floor: "+r+" act "+d.act()+" clock "+world(f).getInt("Clock"));})
            .thenExecute(()->{h.assertTrue(stood[0],"he was upright and walking through the aisle, not teleported");
                h.assertTrue(world(f).getInt("Phase")==GoodNightOut.PRODROME&&world(f).getInt("Clock")<520,"back before his dance dialogue");
                h.assertTrue(!dan(f).jacket()&&ClubBlock.stage(at(f,chair))==1,"his coat remains on the chair");})
            .thenWaitUntil(()->h.assertTrue(dan(f).act()==DanielEntity.PARTNER,"he resumes dancing once there")));
    }

    // ------------------------------------------------------------------------------------------------ December 12, the owner's notes
    /** "keep some of the other bar attendees present ... as sort of fodder for Daniel so he doesn't hone in on the player while they're
     *  trying to escape": a guest who stayed is someone it goes after; one blow kills them, and it stays over them a while, a reader close
     *  by and unhurt, before it hunts again. They are left lying where they fell. */
    @AfterBatch(batch="good_night_fodder") public static void fodderDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_fodder",timeoutTicks=3000)
    public static void aGuestWhoStayedDrawsHimAndHoldsHimThere(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int G=GoodNightPeople.GUEST6;
        built(h,f,s->rampage(h,f,s.thenExecute(()->{p[0]=f.player("good_night_fodder",P);stand(p[0],.5,-1.5);}).thenIdle(10).thenExecute(()->alone(f)))
            .thenExecute(()->{GoodNightOut.edit(f.in.getServer(),t->{for(int ph:GoodNightPeople.STAYING){var r=GoodNightPeople.rec(t,ph);
                    if(ph==G){r.putBoolean("Stay",true);r.putInt("State",GoodNightPeople.HIDING);r.remove("Leaving");}else r.putInt("State",GoodNightPeople.GONE);
                    t.getCompound("People").put(Integer.toString(ph),r);}});
                for(int ph:GoodNightPeople.STAYING)if(ph!=G&&person(f,ph)!=null)person(f,ph).discard();
                h.assertTrue(GoodNightPeople.stayed(world(f),G),"the man alone stayed");})
            // Kept in front of it until it strikes: the reader is in the lobby, out of its reach, so he is the one there is.
            .thenWaitUntil(()->{var d=dan(f);var a=person(f,G);
                if(a!=null&&GoodNightPeople.state(world(f),G)!=GoodNightPeople.DEAD){var ahead=d.position().add(Vec3.directionFromRotation(0,d.getYHeadRot()).scale(1.8));a.moveTo(ahead.x,d.getY(),ahead.z,0,0);}
                h.assertTrue(GoodNightPeople.state(world(f),G)==GoodNightPeople.DEAD,"it gets to him: "+seenLast);})
            .thenExecute(()->{var d=dan(f);h.assertTrue(d.mind==GoodNightBeast.FEED,"and stays over him: mind "+d.mind);
                var at=d.position().add(Vec3.directionFromRotation(0,d.getYHeadRot()+180).scale(4)).subtract(Vec3.atLowerCornerOf(f.base(P)));
                stand(p[0],at.x,at.z);p[0].setSprinting(true);})
            .thenIdle(40).thenExecute(()->{var d=dan(f);h.assertTrue(d.mind==GoodNightBeast.FEED,"a reader close by does not bring it up: mind "+d.mind);
                var a0=person(f,G);h.assertTrue(d.act()==DanielEntity.FEED&&a0!=null&&d.distanceTo(a0)<1.6,"down over the body, eating: act "+d.act()+" at "+(a0==null?-1:d.distanceTo(a0)));
                h.assertTrue(!faces(f,DanielFace.POOL).isEmpty(),"blood pooling under it");
                h.assertTrue(p[0].getHealth()==p[0].getMaxHealth(),"and is not touched");
                var a=person(f,G);h.assertTrue(a!=null&&a.gesture()==GoodNightPeople.FALLEN,"he lies where he fell");stand(p[0],.5,-1.5);})
            .thenWaitUntil(()->h.assertTrue(dan(f).mind!=GoodNightBeast.FEED,"in time, it hunts again"))
            .thenExecute(()->{var a=person(f,G);h.assertTrue(a!=null&&a.gesture()==GoodNightPeople.FALLEN&&GoodNightPeople.state(world(f),G)==GoodNightPeople.DEAD,"still lying there");
                h.assertFalse(GoodNightPeople.stayed(world(f),G),"and no longer someone to go after");}));
    }
    /** Those who hid and lived come out once it has gone, and leave by the front. */
    @AfterBatch(batch="good_night_stayers_leave") public static void stayersLeaveDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_stayers_leave",timeoutTicks=2400)
    public static void theGuestsWhoHidGoOnceItIsOver(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_stayers_leave",P);stand(p[0],.5,-1.5);}).thenIdle(10)
            .thenExecute(()->GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Phase",GoodNightOut.TRANSFORM);t.putInt("Clock",298);}))
            .thenIdle(4).thenExecute(()->{for(int ph:GoodNightPeople.STAYING)h.assertTrue(GoodNightPeople.stayed(world(f),ph),"hiding: "+ph);
                GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Phase",GoodNightOut.AFTER);t.putInt("Clock",0);t.putBoolean("Gone",true);});var d=daniel(f);if(d!=null)d.discard();})
            .thenIdle(2).thenExecute(()->{for(int ph:GoodNightPeople.STAYING){var r=GoodNightPeople.rec(world(f),ph);h.assertTrue(!GoodNightPeople.stayed(world(f),ph)&&r.getBoolean("Fleeing"),"out of hiding and going: "+ph);}})
            .thenWaitUntil(()->{for(int ph:GoodNightPeople.STAYING)h.assertTrue(GoodNightPeople.state(world(f),ph)==GoodNightPeople.GONE,"gone out the front: "+ph);}));
    }
    /** "slow the player's speed while they're helping Daniel's wife or the barkeep so you can't accidentally run away from them. They
     *  should be able to disengage by right clicking": the reader goes at the pace of the one they hold, all but stopped when they get
     *  ahead, and using anything lets go; a second reader who is helping nobody is not slowed. */
    @AfterBatch(batch="good_night_helping_pace") public static void helpingPaceDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_helping_pace",timeoutTicks=2400)
    public static void helpingSomeoneSetsTheReadersPaceAndAnyUseLetsGo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};int R=GoodNightPeople.RUTH;
        java.util.function.Function<ServerPlayer,Double> pace=q->{var m=q.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getModifier(GoodNightPeople.HELPING);return m==null?0:m.amount();};
        Runnable arm=()->{var ruth=person(f,R);put(f,ruth,.5,-10);stand(p[0],.5,-8.9);LiteraryVignettes.talk(p[0],ruth);
            h.assertTrue(p[0].getUUID().equals(GoodNightPeople.helper(world(f),R)),"an arm round her");};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_helper",P);p[1]=f.player("good_night_bystander",P);}).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);t.putBoolean("Gone",true);});
                var d=daniel(f);if(d!=null)d.discard();stand(p[1],3.5,-8.9);})
            .thenIdle(3).thenExecute(arm)
            .thenIdle(2).thenExecute(()->{double a=pace.apply(p[0]);h.assertTrue(a<0&&a>-.2,"at her hurrying pace, a little under their own: "+a);
                h.assertTrue(pace.apply(p[1])==0,"a reader helping nobody goes at their own pace");
                GoodNightOut.edit(f.in.getServer(),t->{var r=GoodNightPeople.rec(t,R);r.putBoolean("Hurt",true);t.getCompound("People").put(Integer.toString(R),r);});})
            .thenIdle(2).thenExecute(()->{double a=pace.apply(p[0]);h.assertTrue(a<-.5&&a>-.7,"hurt and leaning on them, she is slow, and so are they: "+a);
                stand(p[0],.5,-5);})
            .thenIdle(1).thenExecute(()->{h.assertTrue(pace.apply(p[0])<=-.89,"got ahead of her, they are all but held until she catches up: "+pace.apply(p[0]));
                stand(p[0],.5,-8.9);put(f,person(f,R),.5,-10);
                p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));var e=new PlayerInteractEvent.RightClickItem(p[0],InteractionHand.MAIN_HAND);NeoForge.EVENT_BUS.post(e);
                h.assertTrue(e.isCanceled()&&GoodNightPeople.helper(world(f),R)==null,"using what is in their hand lets go");})
            .thenIdle(1).thenExecute(()->{h.assertTrue(pace.apply(p[0])==0,"and their own pace is back");p[0].setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);arm.run();})
            .thenIdle(1).thenExecute(()->{h.assertTrue(hand(p[0],new BlockPos(1,0,-12))&&GoodNightPeople.helper(world(f),R)==null,"so does using a block");arm.run();})
            .thenIdle(1).thenExecute(()->{h.assertTrue(GoodNightPeople.letGo(p[0])&&GoodNightPeople.helper(world(f),R)==null&&pace.apply(p[0])==0,"and an empty hand on nothing (sent from the client)");
                arm.run();LiteraryVignettes.talk(p[0],person(f,R));h.assertTrue(GoodNightPeople.helper(world(f),R)==null,"and using her again");}));
    }

    // ------------------------------------------------------------------------------------------------ December 15, the review's findings
    /** What a test player has been shown since the last look (chat, the action bar, captions in hearing), as one string. */
    private static String said(ServerPlayer p){p.connection.resumeFlushing();return String.join("\n",NativeTestPlayers.messages(p));}

    /** The back lot is closed along the club's east face: no way from it onto the bare ground north of the hall or into the yard
     *  behind the kitchen, both open to the void past the site. */
    @AfterBatch(batch="good_night_closed") public static void closedDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_closed",timeoutTicks=2400)
    public static void theBackLotIsClosedAlongTheClubsEastFace(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            for(int z:new int[]{-29,-2,-1,0})for(int y=0;y<=2;y++){var st=at(f,new BlockPos(ClubSite.X1+2,y,z));
                h.assertFalse(st.getCollisionShape(f.level(P),f.base(P).offset(ClubSite.X1+2,y,z)).isEmpty(),"the lot's west side closed at z "+z+" y "+y+": "+st);}}));
    }

    /** A reader standing in the lobby doorway, where it cannot reach them, cannot wear it down from there; in the hall, they can. */
    @AfterBatch(batch="good_night_lobby") public static void lobbyDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_lobby",timeoutTicks=3000)
    public static void aReaderInTheLobbyCannotHurtItFromThere(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_lobby",P)).thenIdle(10))
            .thenExecute(()->{alone(f);var d=dan(f);put(f,d,.5,-4.2);stand(p[0],.5,-2.6);p[0].setInvulnerable(true);d.invulnerableTime=0;float before=d.getHealth();
                h.assertTrue(ClubSite.inLobby(p[0].position().subtract(Vec3.atLowerCornerOf(f.base(P)))),"in the lobby");
                h.assertFalse(d.hurt(f.level(P).damageSources().playerAttack(p[0]),10),"a blow from the lobby does nothing");
                h.assertTrue(d.getHealth()==before&&!d.hurtBy.contains(p[0].getUUID()),"unhurt, and not hurt by them: "+d.getHealth());
                stand(p[0],.5,-6.5);d.invulnerableTime=0;
                h.assertTrue(d.hurt(f.level(P).damageSources().playerAttack(p[0]),10)&&d.getHealth()<before,"from the hall it can be hurt: "+d.getHealth());}));
    }

    /** A death goes into the account of a reader who saw it and not of one who could not (in the kitchen behind its wall); and the
     *  account of killing it says who, where, and Ruth beside it only if she lived. */
    @AfterBatch(batch="good_night_witness") public static void witnessDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_witness",timeoutTicks=2400)
    public static void aDeathIsInTheAccountsOfThoseWhoSawIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_saw",P);p[1]=f.player("good_night_kitchen",P);}).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);t.putBoolean("Gone",true);});
                var d=daniel(f);if(d!=null)d.discard();})
            .thenIdle(3).thenExecute(()->{stand(p[0],-6,-12);stand(p[1],10.5,-6.5);var ruth=person(f,GoodNightPeople.RUTH);h.assertTrue(ruth!=null,"Ruth there");put(f,ruth,-5,-18);
                GoodNightOut.edit(f.in.getServer(),t->{GoodNightPeople.struck(f.level(P),f.base(P),t,GoodNightPeople.RUTH,ruth,List.of(p[0],p[1]));GoodNightPeople.struck(f.level(P),f.base(P),t,GoodNightPeople.RUTH,ruth,List.of(p[0],p[1]));});
                h.assertTrue(GoodNightPeople.state(world(f),GoodNightPeople.RUTH)==GoodNightPeople.DEAD,"killed");
                h.assertTrue(f.own(p[0],P).getBoolean("SawRuthDie"),"the one in the hall saw it");
                h.assertFalse(f.own(p[1],P).getBoolean("SawRuthDie"),"the one in the kitchen did not");
                h.assertTrue(text(GoodNightTexts.account("good_night_saw",f.own(p[0],P))).contains("It killed Ruth"),"and it is in their account");
                h.assertFalse(text(GoodNightTexts.account("good_night_kitchen",f.own(p[1],P))).contains("It killed Ruth"),"and not in the other's");
                var own=new CompoundTag();own.putString("Outcome",GoodNightOut.KILLED);own.putBoolean("Together",true);own.putString("FellIn","kitchen");own.putBoolean("RuthLived",false);
                var killed=text(GoodNightTexts.account("good_night_saw",own));
                h.assertTrue(killed.contains("We killed it. It lay on the kitchen floor.")&&!killed.contains("Ruth sat"),"together, in the kitchen, and no Ruth beside it: "+killed);
                own.putBoolean("Together",false);own.putString("FellIn","floor");own.putBoolean("RuthLived",true);killed=text(GoodNightTexts.account("good_night_saw",own));
                h.assertTrue(killed.contains("I killed it. It lay on the dance floor. Ruth sat down on the floor next to it."),"alone, on the floor, Ruth by it: "+killed);}));
    }

    /** Through the change Ruth will not be led away from him: no arm round her until he is hunting, so she is never left standing still
     *  with a reader held beside her. */
    @AfterBatch(batch="good_night_change_arm") public static void changeArmDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_change_arm",timeoutTicks=2400)
    public static void ruthCannotBeLedAwayWhileHeChanges(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_change_arm",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",100));})
            .thenIdle(2).thenExecute(()->{var ruth=person(f,GoodNightPeople.RUTH);stand(p[0],-6,-12);put(f,ruth,-6,-13.5);said(p[0]);LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(GoodNightPeople.helper(world(f),GoodNightPeople.RUTH)==null,"no arm round her through the change");
                h.assertTrue(GoodNightPeople.state(world(f),GoodNightPeople.RUTH)==GoodNightPeople.EVENING,"she stays as she was");
                h.assertTrue(said(p[0]).contains(GoodNightTexts.R_STAYS),"and the reader is told why");}));
    }

    /** The dead say nothing; a guest has their own lines before the turn; Ruth dead is not given his jacket. */
    @AfterBatch(batch="good_night_dead_talk") public static void deadTalkDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_dead_talk",timeoutTicks=2400)
    public static void theDeadSayNothingAndTheGuestsHaveTheirOwnLines(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_dead_talk",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.edit(f.in.getServer(),t->GoodNightPeople.state(t,GoodNightPeople.GUEST0,GoodNightPeople.DEAD));
                stand(p[0],-1,-8);var dead=person(f,GoodNightPeople.GUEST0);put(f,dead,-2,-8.5);said(p[0]);LiteraryVignettes.talk(p[0],dead);
                var heard=said(p[0]);h.assertTrue(heard.contains(GoodNightTexts.NOTHING_TO_SAY)&&!heard.contains("Lovely evening"),"nothing from the dead: "+heard);
                var alone=person(f,GoodNightPeople.GUEST6);put(f,alone,0,-8.5);LiteraryVignettes.talk(p[0],alone);
                h.assertTrue(alone.speaking()>0&&dead.speaking()==0,"only the living guest answers");
                heard=said(p[0]);h.assertTrue(heard.contains(GoodNightTexts.GUEST_LINES[6][0]),"the man alone, his own line: "+heard);})
            .thenExecute(()->{GoodNightOut.edit(f.in.getServer(),t->{t.putInt("Phase",GoodNightOut.AFTER);t.putInt("Clock",0);t.putBoolean("Gone",true);GoodNightPeople.state(t,GoodNightPeople.RUTH,GoodNightPeople.DEAD);});
                var d=daniel(f);if(d!=null)d.discard();})
            .thenIdle(2).thenExecute(()->{var ruth=person(f,GoodNightPeople.RUTH);h.assertTrue(ruth!=null,"she lies there");stand(p[0],-1,-8);put(f,ruth,-1,-9.5);
                p[0].setItemInHand(InteractionHand.MAIN_HAND,GoodNightOut.coat(world(f)));LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(GoodNightOut.withCoat(p[0])&&!world(f).getString("Coat").equals("ruth"),"the jacket is not given to the dead");
                p[0].setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);}));
    }

    /** The club put back has its coats on the hook again and no jacket on the floor; and the jacket it carried when it was killed is
     *  left where it lies, for a reader to lay over it. */
    @AfterBatch(batch="good_night_leftovers") public static void leftoversDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_leftovers",timeoutTicks=3000)
    public static void theClubPutBackLeavesNothingOfTheEveningBefore(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->{var l=f.level(P);var b=f.base(P);
                l.setBlock(b.offset(ClubSite.HOOKS),ClubBlock.of(ClubBlock.Kind.HOOKS,Direction.NORTH,1),3);
                for(var c:List.of(ClubSite.COAT_DROP,ClubSite.BREACH_DROP))l.setBlock(b.offset(c),ClubBlock.of(ClubBlock.Kind.COAT,Direction.NORTH),3);
                ClubSite.put(l,b);
                h.assertTrue(ClubBlock.is(at(f,ClubSite.HOOKS),ClubBlock.Kind.HOOKS)&&ClubBlock.stage(at(f,ClubSite.HOOKS))==0,"the coats back on the hook");
                for(var c:List.of(ClubSite.COAT_DROP,ClubSite.BREACH_DROP))h.assertTrue(at(f,c).isAir(),"no jacket left on the floor at "+c);
                p[0]=f.player("good_night_leftovers",P);}).thenIdle(10))
            .thenExecute(()->{alone(f);var d=dan(f);put(f,d,.5,-18);stand(p[0],.5,-16);p[0].setInvulnerable(true);d.holding(true);
                d.hurt(f.level(P).damageSources().playerAttack(p[0]),500);h.assertTrue(d.dead(),"killed");})
            .thenIdle(2).thenExecute(()->{var t=world(f);h.assertTrue(t.getString("Coat").equals("floor")&&t.contains("CoatAt"),"the jacket it carried is on the floor: "+t.getString("Coat"));
                var cell=BlockPos.of(t.getLong("CoatAt"));h.assertTrue(ClubBlock.is(at(f,cell),ClubBlock.Kind.COAT),"where it lies: "+cell);
                stand(p[0],cell.getX()+.5,cell.getZ()+1.8);h.assertTrue(hand(p[0],cell),"picked up");h.assertTrue(holds(p[0],GoodNightOut::isCoat),"the jacket taken");
                var inv=p[0].getInventory();for(int i=0;i<inv.items.size();i++)if(GoodNightOut.isCoat(inv.items.get(i))){var c=inv.items.get(i);inv.items.set(i,inv.items.get(0));inv.items.set(0,c);break;}inv.selected=0;
                h.assertTrue(GoodNightOut.withCoat(p[0]),"held out");GoodNightOut.touchDaniel(p[0],dan(f));
                h.assertTrue(world(f).getString("Coat").equals("over")&&!holds(p[0],GoodNightOut::isCoat)&&f.own(p[0],P).getBoolean("CoatOver"),"laid over him");}));
    }

    /** Once a reader has joined in, the evening does not sag: the bell behind the bar, his toast, and the turn by forty seconds. */
    @AfterBatch(batch="good_night_pacing") public static void pacingDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_pacing",timeoutTicks=2400)
    public static void onceJoinedInTheEveningTurnsSooner(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};String[] heard={""};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_pacing",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],-6,-14);p[0].setInvulnerable(true);said(p[0]);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Engaged",true);t.putInt("Clock",690);});})
            .thenIdle(20).thenExecute(()->{heard[0]=said(p[0]);h.assertTrue(heard[0].contains(GoodNightTexts.B_BELL),"the bell and last call: "+heard[0]);})
            .thenIdle(GoodNightOut.SOCIAL_ENGAGED-690)
            .thenExecute(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.PRODROME,"the turn begun at "+GoodNightOut.SOCIAL_ENGAGED+": phase "+world(f).getInt("Phase")+" clock "+world(f).getInt("Clock"))));
    }

    /** The bookings by the doors can be read, and the coats in the alcove looked at. */
    @AfterBatch(batch="good_night_look") public static void lookDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_look",timeoutTicks=2400)
    public static void theBookingsAndTheCoatsCanBeLookedAt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_look",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],1.5,-5.5);said(p[0]);h.assertTrue(hand(p[0],new BlockPos(2,0,ClubSite.Z1)),"a hand on the bookings");
                var heard=said(p[0]);h.assertTrue(heard.contains("Daniel + Ruth"),"their booking: "+heard);
                stand(p[0],-10.5,-5.5);h.assertTrue(hand(p[0],ClubSite.HOOKS),"a hand on the coats");
                heard=said(p[0]);h.assertTrue(heard.contains("bus ticket"),"somebody else's coat: "+heard);}));
    }

    /** The review of December 15, findings 1, 7, 8, 9, 10, 14: the club in its own things. Its own brick outside with a coping on top, the
     *  back lot in tarmac behind its own lamp, walls, bins and chain-link fence, the woods closing into their own dark, the kitchen's sink,
     *  hood and shelving, its own doors, a stage with a band's things on it and boards underfoot, the paper aged in places, the club's card
     *  in the lobby; and none of what stood in for them. The fire door opens and shuts as the club's own. */
    @AfterBatch(batch="good_night_own") public static void ownDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_own",timeoutTicks=2400)
    public static void theClubIsBuiltOfItsOwnThings(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{
            var lv=f.level(P);var b=f.base(P);
            java.util.function.BiPredicate<BlockPos,ClubBlock.Kind> is=(c,k)->ClubBlock.is(at(f,c),k);
            for(int z:new int[]{-29,-20,-3,0})h.assertTrue(is.test(new BlockPos(14,1,z),ClubBlock.Kind.BRICK),"the club's brick on its east face at z "+z);
            h.assertTrue(is.test(new BlockPos(14,0,-15),ClubBlock.Kind.BRICK)&&at(f,new BlockPos(14,0,-15)).getValue(ClubBlock.VAR)>=4,"the damp course at the foot");
            h.assertTrue(is.test(new BlockPos(14,ClubSite.HIGH+1,-15),ClubBlock.Kind.BRICK)&&at(f,new BlockPos(14,ClubSite.HIGH+1,-15)).getValue(ClubBlock.VAR)>=6,"the coping on top");
            h.assertTrue(at(f,new BlockPos(14,2,-27)).getLightEmission(lv,b.offset(14,2,-27))>0,"the toilets' window lit");
            h.assertTrue(is.test(new BlockPos(8,3,-3),ClubBlock.Kind.OUTWALL),"the kitchen's outer wall brick outside");
            h.assertTrue(is.test(new BlockPos(16,-1,-12),ClubBlock.Kind.YARD)&&is.test(new BlockPos(16,1,ClubSite.NORTH),ClubBlock.Kind.YARD)&&is.test(new BlockPos(18,1,ClubSite.SOUTH-1),ClubBlock.Kind.YARD),"tarmac and the lot's own walls");
            h.assertTrue(is.test(new BlockPos(ClubSite.LOT_X0,3,-6),ClubBlock.Kind.YARD)&&at(f,new BlockPos(ClubSite.LOT_X0,3,-6)).getLightEmission(lv,b.offset(ClubSite.LOT_X0,3,-6))>0,"the caged lamp over the back door");
            h.assertTrue(is.test(new BlockPos(ClubSite.FENCE_X,1,-10),ClubBlock.Kind.FENCE)&&!at(f,new BlockPos(ClubSite.FENCE_X,1,-10)).getCollisionShape(lv,b.offset(ClubSite.FENCE_X,1,-10)).isEmpty(),"the fence two high and it holds");
            for(int z=ClubSite.BREACH_Z0;z<=ClubSite.BREACH_Z1;z++)for(int y=0;y<=1;y++)h.assertTrue(at(f,new BlockPos(ClubSite.FENCE_X,y,z)).getCollisionShape(lv,b.offset(ClubSite.FENCE_X,y,z)).isEmpty(),"the breach in the fence open at z "+z);
            h.assertTrue(is.test(new BlockPos(ClubSite.WOODS_END+1,3,-15),ClubBlock.Kind.YARD)&&is.test(new BlockPos(25,3,ClubSite.NORTH),ClubBlock.Kind.YARD),"the woods close into their own dark");
            h.assertTrue(is.test(new BlockPos(7,0,-10),ClubBlock.Kind.KITCHEN)&&is.test(new BlockPos(12,2,-10),ClubBlock.Kind.KITCHEN)&&is.test(new BlockPos(12,1,-9),ClubBlock.Kind.KITCHEN),"the sink, the hood, the shelving");
            h.assertTrue(is.test(ClubSite.KITCHEN_DOOR_CELL,ClubBlock.Kind.DOOR)&&is.test(ClubSite.SERVICE_DOOR,ClubBlock.Kind.DOOR)&&is.test(ClubSite.SERVICE_DOOR.above(),ClubBlock.Kind.DOOR),"the club's own doors");
            h.assertTrue(is.test(new BlockPos(2,1,-25),ClubBlock.Kind.BAND)&&is.test(new BlockPos(0,2,ClubSite.Z0),ClubBlock.Kind.BAND),"the drum kit and the tinsel");
            var boards=new HashSet<Integer>();for(int x=-8;x<=8;x++)boards.add(at(f,new BlockPos(x,0,-25)).getValue(ClubBlock.VAR));h.assertTrue(boards.size()>=3,"the stage's boards not one tile: "+boards);
            var paper=new HashSet<Integer>();for(int x=ClubSite.X0;x<=ClubSite.X1;x++)paper.add(at(f,new BlockPos(x,3,ClubSite.Z1+1)).getValue(ClubBlock.VAR));h.assertTrue(paper.size()>=3,"the paper aged in places: "+paper);
            h.assertTrue(is.test(ClubSite.SOURCE,ClubBlock.Kind.CARD)&&at(f,ClubSite.SOURCE).getValue(ClubBlock.VAR)==1&&is.test(ClubSite.SOURCE.south(),ClubBlock.Kind.CARD),"the club's card and the price card in the lobby");
            for(int x=ClubSite.X0-2;x<=ClubSite.EAST;x++)for(int y=-1;y<=ClubSite.TOP;y++)for(int z=ClubSite.NORTH;z<=0;z++){var st=at(f,new BlockPos(x,y,z));
                for(var gone:List.of(Blocks.BRICKS,Blocks.POLISHED_BLACKSTONE,Blocks.OCHRE_FROGLIGHT,Blocks.BLACK_CONCRETE,Blocks.IRON_BARS,Blocks.CAULDRON,Blocks.OAK_DOOR))h.assertFalse(st.is(gone),"no "+gone+" left at "+x+" "+y+" "+z);}
            for(int z=ClubSite.NORTH;z<ClubSite.SOUTH;z++)for(int y=0;y<=ClubSite.HIGH+1;y++)h.assertFalse(at(f,new BlockPos(14,y,z)).is(Blocks.WHITE_TERRACOTTA),"no plaster on the face the lot sees at "+y+" "+z);
            p[0]=f.player("good_night_own",P);})
            .thenExecute(()->{stand(p[0],9.5,-6.5);h.assertTrue(hand(p[0],ClubSite.SERVICE_DOOR),"a hand on the fire door");
                h.assertTrue(ClubBlock.stage(at(f,ClubSite.SERVICE_DOOR))==1&&ClubBlock.stage(at(f,ClubSite.SERVICE_DOOR.above()))==1&&at(f,ClubSite.SERVICE_DOOR).getCollisionShape(f.level(P),f.base(P).offset(ClubSite.SERVICE_DOOR)).isEmpty(),"pushed open");
                h.assertTrue(hand(p[0],ClubSite.SERVICE_DOOR.above()),"and pulled shut");h.assertTrue(ClubBlock.stage(at(f,ClubSite.SERVICE_DOOR))==0&&ClubBlock.stage(at(f,ClubSite.SERVICE_DOOR.above()))==0,"shut");
                h.assertTrue(GoodNightPeople.clear(f.level(P),f.base(P),new Vec3(13.1,0,-6.5),ClubSite.SERVICE_OUT),"the way out through it, shut, for those who walk it");
                hand(p[0],ClubSite.SERVICE_DOOR);ClubSite.put(f.level(P),f.base(P));h.assertTrue(ClubBlock.stage(at(f,ClubSite.SERVICE_DOOR))==0,"the club put back shuts it");}));
    }

    // ------------------------------------------------------------------------------------------------ 0.4.826
    /** The rampage with him gone and the bartender's moment passed: for what needs only the room and the people in it. */
    private static GameTestSequence without(LiteraryTests.Fixture f,GameTestSequence s){
        return s.thenExecute(()->{GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.RAMPAGE);GoodNightOut.edit(f.in.getServer(),t->{t.putBoolean("Knocked",true);t.putInt("CallAt",-1);t.putBoolean("Gone",true);});
            var d=daniel(f);if(d!=null)d.discard();}).thenIdle(3);
    }
    /** The crates dragged off the back door and the door pushed open, from the kitchen, as a reader does it. */
    private static void backDoor(GameTestHelper h,ServerPlayer p){stand(p,10.5,-6.5);h.assertTrue(hand(p,ClubSite.CRATES[0])&&hand(p,ClubSite.CRATES[1]),"the crates dragged off the back door");h.assertTrue(hand(p,ClubSite.SERVICE_DOOR),"and it opens");}
    /** The account on the back lot's wall, opened from in front of it, and read through if asked; null while there is none for them. */
    private static String account(ServerPlayer p,boolean through){
        stand(p,15.5,-1.5);hand(p,ClubSite.ENDING);if(!(p.containerMenu instanceof LiteraryVignettes.Pages m)||p.containerMenu==p.inventoryMenu)return null;
        var words=text(m.original());if(through)m.clickMenuButton(p,100+m.original().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()-1);p.closeContainer();return words;
    }

    /** Out by the back door with an arm round Ruth: she is a step behind whoever holds her, and it is still they who got her out. */
    @AfterBatch(batch="good_night_back_door") public static void backDoorDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_back_door",timeoutTicks=2400)
    public static void whoeverIsOnTheirArmCountsByTheBackDoorToo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->without(f,s.thenExecute(()->p[0]=f.player("good_night_back_door",P)).thenIdle(10))
            .thenExecute(()->{backDoor(h,p[0]);var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,11.5,-6.5);stand(p[0],12.6,-6.5);LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(p[0].getUUID().equals(GoodNightPeople.helper(world(f),GoodNightPeople.RUTH)),"an arm round her");})
            .thenExecuteFor(24,()->{var b=f.base(P);p[0].teleportTo(f.level(P),Math.min(p[0].getX()+.15,b.getX()+15.5),b.getY(),b.getZ()-6.5,-90,0);})
            .thenWaitUntil(()->h.assertTrue(GoodNightPeople.state(world(f),GoodNightPeople.RUTH)==GoodNightPeople.OUT,"she is out"))
            .thenIdle(3).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(GoodNightOut.HELPED),"they walked her out of the back door, and that is their ending: "+own.getString("Outcome"));
                h.assertTrue(text(GoodNightTexts.account("good_night_back_door",own)).contains("I got Ruth out"),"the account");}));
    }

    /** A reader who comes back to another evening brings nothing of the last one into it: a first drink is poured for them, and nobody
     *  they got out then has been got out now. */
    @AfterBatch(batch="good_night_new_evening") public static void newEveningDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_new_evening",timeoutTicks=3000)
    public static void anotherEveningStartsWithNothingOfTheLast(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};boolean[] poured={false};var server=f.in.getServer();
        java.util.function.Function<String,Boolean> order=what->{var bar=person(f,GoodNightPeople.BARMAN);put(f,bar,-8,-14);stand(p[0],-7,-14);LiteraryVignettes.talk(p[0],bar);return Talk.choose(p[0],what);};
        built(h,f,s->without(f,s.thenExecute(()->p[0]=f.player("good_night_new_evening",P)).thenIdle(10)
                .thenExecute(()->h.assertTrue(order.apply(GoodNightTexts.B_BITTER)&&f.own(p[0],P).getBoolean("OnDaniel"),"a drink on Daniel")))
            .thenExecute(()->{var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-5.5);stand(p[0],.5,-4.4);LiteraryVignettes.talk(p[0],ruth);stand(p[0],.5,-1.6);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean("SavedRuth"),"Ruth got out by the front"))
            .thenExecute(()->f.leave(p[0])).thenIdle(2).thenExecute(()->GoodNightOut.edit(server,t->t.putInt("Empty",GoodNightOut.RESET-2)))
            .thenWaitUntil(()->h.assertFalse(world(f).contains("Base"),"the club is put back"))
            .thenExecute(()->f.arrive(p[0],P)).thenIdle(10)
            .thenExecute(()->{poured[0]=order.apply(GoodNightTexts.B_RED);stand(p[0],15.5,-1.5);})
            .thenIdle(3).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(poured[0]&&own.getString("Outcome").equals(GoodNightOut.EARLY),"another evening, with nothing of the last in it: their first drink poured "+poured[0]+", and out before anything happened, "+own.getString("Outcome"));
                var words=account(p[0],false);h.assertTrue(words!=null&&!words.contains("Ruth out"),"nor in the account: "+words);}));
    }

    /** A look out of the back door is not the end of it: a reader who goes back in, and has not finished their account, has the ending
     *  of the evening they went back to. Once the account is finished, so are they. */
    @AfterBatch(batch="good_night_second_look") public static void secondLookDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_second_look",timeoutTicks=3000)
    public static void aReaderWhoGoesBackInHasTheEndingTheyWentBackFor(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};java.util.function.Supplier<String> ending=()->f.own(p[0],P).getString("Outcome");
        built(h,f,s->{s.thenExecute(()->p[0]=f.player("good_night_second_look",P)).thenIdle(10)
                .thenExecute(()->{backDoor(h,p[0]);stand(p[0],15.5,-1.5);})
                .thenIdle(3).thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Ready")&&ending.get().equals(GoodNightOut.EARLY),"out of the back door while the evening is still going: "+ending.get());
                    var words=account(p[0],true);h.assertTrue(words!=null&&words.contains("I left before the evening was over"),"an account of that, if they want it: "+words);
                    GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.TRANSFORM);})
                .thenIdle(5).thenExecute(()->h.assertTrue(ending.get().equals(GoodNightOut.EARLY),"it begins without them: they had left before it did: "+ending.get()));
            return rampage(h,f,s.thenExecute(()->stand(p[0],-6,-12)).thenIdle(3))
                .thenExecute(()->{var d=dan(f);put(f,d,.5,-18);stand(p[0],.5,-16);d.hurt(f.level(P).damageSources().playerAttack(p[0]),500);h.assertTrue(d.dead(),"killed");})
                .thenIdle(3).thenExecute(()->stand(p[0],15.5,-1.5)).thenIdle(3)
                .thenExecute(()->{h.assertTrue(ending.get().equals(GoodNightOut.KILLED),"they went back in and killed it, and out again that is their ending: "+ending.get());
                    f.source(p[0],P);var words=account(p[0],true);h.assertTrue(words!=null&&words.contains("I killed it")&&!words.contains("I left before"),"the account is of that now: "+words);
                    h.assertTrue(f.own(p[0],P).getBoolean("Completed"),"and read through, it is finished");
                    GoodNightOut.edit(f.in.getServer(),t->t.remove("Killed"));stand(p[0],-6,-12);})
                .thenIdle(3).thenExecute(()->stand(p[0],15.5,-1.5)).thenIdle(3)
                .thenExecute(()->h.assertTrue(ending.get().equals(GoodNightOut.KILLED),"nothing after that changes it: "+ending.get()));});
    }

    /** A reader who comes in when it is over is not given an account of it. The one who was there keeps their evening round them until
     *  they have finished with it, and then the club is as it was at the start, for whoever came late. */
    @AfterBatch(batch="good_night_late_reader") public static void lateReaderDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_late_reader",timeoutTicks=3000)
    public static void aReaderWhoComesWhenItIsOverGetsAnEveningOfTheirOwn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null,null};String[] run={""};var server=f.in.getServer();
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_in_time",P)).thenIdle(10))
            // One who comes in the middle of it has an account, and it does not begin with an evening they were not there for.
            .thenExecute(()->{var mid=f.player("good_night_mid",P);p[3]=mid;}).thenIdle(3).thenExecute(()->stand(p[3],16.5,-3)).thenIdle(3)
            .thenExecute(()->{var words=account(p[3],false);h.assertTrue(words!=null&&words.contains("I got out")&&words.contains("It had already started when I came in")&&!words.contains("dancing badly"),"whoever comes in the middle of it says so: "+words);f.leave(p[3]);})
            .thenExecute(()->{var d=dan(f);put(f,d,.5,-18);stand(p[0],.5,-16);d.hurt(f.level(P).damageSources().playerAttack(p[0]),500);h.assertTrue(d.dead(),"killed");
                GoodNightOut.edit(server,t->GoodNightBeast.smash(f.level(P),f.base(P),t,List.of(),ClubSite.TABLE_GROUP));})
            .thenIdle(3).thenExecute(()->{stand(p[0],15.5,-1.5);p[1]=f.player("good_night_too_late",P);p[2]=f.player("good_night_later_yet",P);run[0]=world(f).getString("Run");})
            .thenIdle(5).thenExecute(()->{stand(p[1],16.5,-3);stand(p[2],ClubSite.TABLE.getX()+.5,ClubSite.TABLE.getZ()+.5);})
            .thenIdle(5).thenExecute(()->{var own=f.own(p[1],P);h.assertFalse(own.getBoolean("Ready"),"whoever comes when it is over is given no account of it: "+own.getString("Outcome"));
                h.assertTrue(world(f).getString("Run").equals(run[0])&&GoodNightOut.broken(world(f),ClubSite.TABLE_GROUP)&&f.own(p[0],P).getString("Outcome").equals(GoodNightOut.KILLED),"the one who was there still has their evening round them");
                f.source(p[0],P);account(p[0],true);h.assertTrue(f.own(p[0],P).getBoolean("Completed"),"and finishes with it");})
            .thenWaitUntil(()->{var t=world(f);h.assertTrue(!t.getString("Run").equals(run[0])&&t.getInt("Phase")==GoodNightOut.SOCIAL&&daniel(f)!=null&&!daniel(f).dead(),"then another evening begins: phase "+t.getInt("Phase"));})
            .thenExecute(()->{h.assertTrue(ClubBlock.stage(at(f,ClubSite.TABLE))==0,"the table whole again");
                h.assertTrue(f.level(P).noCollision(p[2],p[2].getBoundingBox().deflate(.01)),"and nobody left standing in it: "+p[2].position().subtract(Vec3.atLowerCornerOf(f.base(P))));stand(p[1],.5,-1.5);})
            .thenIdle(5).thenExecute(()->{var own=f.own(p[1],P);h.assertTrue(own.getString("Run").equals(world(f).getString("Run"))&&own.getInt("MetPhase")==GoodNightOut.SOCIAL&&!own.getBoolean("Ready"),"back inside, it is theirs: met in phase "+own.getInt("MetPhase"));
                var first=f.own(p[0],P);h.assertTrue(first.getBoolean("Completed")&&first.getString("Outcome").equals(GoodNightOut.KILLED),"and the first reader's ending is as it was: "+first.getString("Outcome"));
                stand(p[1],16.5,-3);})
            .thenIdle(3).thenExecute(()->{h.assertTrue(f.own(p[1],P).getString("Outcome").equals(GoodNightOut.EARLY),"with an ending of its own: "+f.own(p[1],P).getString("Outcome"));
                // Too late by a moment, and alone: he has just gone.
                for(int k=0;k<3;k++)f.leave(p[k]);GoodNightOut.edit(server,t->{t.putInt("Phase",GoodNightOut.BREACH);t.putInt("Clock",900);t.putBoolean("Gone",true);});daniel(f).discard();run[0]=world(f).getString("Run");
                p[3]=f.player("good_night_alone_after",P);})
            .thenIdle(5).thenExecute(()->{var t=world(f);h.assertTrue(!t.getString("Run").equals(run[0])&&t.getInt("Phase")==GoodNightOut.SOCIAL&&f.own(p[3],P).getInt("MetPhase")==GoodNightOut.SOCIAL,"and one who comes in alone after it has one at once: phase "+t.getInt("Phase"));}));
    }

    /** A reader who logs out in the club and is away long enough for it to be put back: an evening is there for them when they return. */
    @AfterBatch(batch="good_night_back_again") public static void backAgainDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_back_again",timeoutTicks=3000)
    public static void aReaderWhoLogsBackInToAClubPutBackFindsAnEvening(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};UUID[] id={null};var server=f.in.getServer();
        built(h,f,s->without(f,s.thenExecute(()->p[0]=f.player("good_night_back_again",P)).thenIdle(10))
            .thenExecute(()->{stand(p[0],-6,-12);id[0]=p[0].getUUID();server.getPlayerList().remove(p[0]);f.players.remove(p[0]);GoodNightOut.edit(server,t->t.putInt("Empty",GoodNightOut.RESET-2));})
            .thenWaitUntil(()->h.assertFalse(world(f).contains("Base"),"the club is put back"))
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"good_night_back_again",id[0]);f.players.add(p[0]);})
            .thenIdle(80).thenExecute(()->{var t=world(f);h.assertTrue(t.contains("Base")&&t.getInt("Phase")==GoodNightOut.SOCIAL&&daniel(f)!=null,"the evening begins for them: base "+t.contains("Base")+", phase "+t.getInt("Phase")+", Daniel "+(daniel(f)!=null));
                h.assertTrue(f.own(p[0],P).getString("Run").equals(t.getString("Run")),"and it is theirs");}));
    }

    /** The evening turns forty seconds after somebody joins in, whenever that is: a reader who looks round first, and then goes up to
     *  Ruth, still has their answer and their dance. */
    @AfterBatch(batch="good_night_joined_late") public static void joinedLateDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_joined_late",timeoutTicks=2400)
    public static void theTurnIsCountedFromWhenSomebodyJoinsIn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_joined_late",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.edit(server,t->t.putInt("Clock",900));var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);stand(p[0],.5,-14);p[0].setInvulnerable(true);LiteraryVignettes.talk(p[0],ruth);
                h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_RUTH),"Ruth waits for what they will say");})
            .thenIdle(2).thenExecute(()->{Talk.choose(p[0],GoodNightTexts.R_DANCE);var t=world(f);
                h.assertTrue(t.getInt("Phase")==GoodNightOut.SOCIAL&&t.getString("DancingWith").equals(p[0].getStringUUID()),"the first word to Ruth does not end the evening: phase "+t.getInt("Phase")+", dancing with them "+t.getString("DancingWith").equals(p[0].getStringUUID()));
                GoodNightOut.edit(server,w->w.putInt("Clock",900+GoodNightOut.SOCIAL_ENGAGED-20));})
            .thenIdle(10).thenExecute(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.SOCIAL,"not yet: clock "+world(f).getInt("Clock")))
            .thenIdle(16).thenExecute(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.PRODROME,"and forty seconds after, it turns: clock "+world(f).getInt("Clock"))));
    }

    /** A question already asked is answered before the evening turns; one left hanging does not hold the evening up for good. */
    @AfterBatch(batch="good_night_open_talk") public static void openTalkDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_open_talk",timeoutTicks=2400)
    public static void anOpenTalkIsNotCutOffByTheTurn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var server=f.in.getServer();
        Runnable ask=()->{var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);stand(p[0],.5,-14);LiteraryVignettes.talk(p[0],ruth);h.assertTrue(Talk.waiting(p[0],GoodNightOut.TALK_RUTH),"Ruth waits for what they will say");said(p[0]);};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_open_talk",P)).thenIdle(10)
            .thenExecute(()->{p[0].setInvulnerable(true);GoodNightOut.edit(server,t->{t.putBoolean("Engaged",true);t.putInt("EngagedAt",0);t.putInt("Clock",GoodNightOut.SOCIAL_ENGAGED-5);});ask.run();})
            .thenIdle(20).thenExecute(()->{Talk.choose(p[0],GoodNightTexts.R_LONG);var heard=said(p[0]);
                h.assertTrue(heard.contains(GoodNightTexts.R_YEARS)&&world(f).getInt("Phase")==GoodNightOut.SOCIAL,"she answers what she was asked: phase "+world(f).getInt("Phase")+", heard "+heard);})
            .thenIdle(3).thenExecute(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.PRODROME,"and then it turns"))
            // Another, and nothing said back to her.
            .thenExecute(()->{GoodNightOut.edit(server,t->{t.putInt("Phase",GoodNightOut.SOCIAL);t.putInt("Clock",GoodNightOut.SOCIAL_ENGAGED+GoodNightOut.TALK_HOLD-8);});ask.run();})
            .thenIdle(4).thenExecute(()->h.assertTrue(world(f).getInt("Phase")==GoodNightOut.SOCIAL,"held for them: phase "+world(f).getInt("Phase")))
            .thenIdle(12).thenExecute(()->{h.assertTrue(world(f).getInt("Phase")==GoodNightOut.PRODROME,"but not for good: clock "+world(f).getInt("Clock"));
                Talk.choose(p[0],GoodNightTexts.R_LONG);var heard=said(p[0]);h.assertTrue(!heard.contains(GoodNightTexts.TOO_LATE)&&heard.contains(GoodNightTexts.BUSY),"with Ruth there in front of them, nobody says she is not: "+heard);}));
    }

    /** A reader who steps out while he is going through the wall, and comes back once the club has been let go of: he is where he was
     *  in it, and goes on into the woods. */
    @AfterBatch(batch="good_night_breach_return") public static void breachReturnDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_breach_return",timeoutTicks=6000)
    public static void hisWayOutWaitsForAReaderWhoComesBack(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};UUID[] id={null};boolean[] going={false};var l=f.level(P);var server=f.in.getServer();
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_breach_return",P)).thenIdle(10))
            .thenExecute(()->{stand(p[0],.5,-1.5);var d=dan(f);put(f,d,15.5,-20.5);id[0]=d.getUUID();
                GoodNightOut.edit(server,t->{GoodNightBeast.smash(l,f.base(P),t,List.of(),ClubSite.BREACH_GROUP);t.putBoolean("Breached",true);t.putInt("Phase",GoodNightOut.BREACH);t.putInt("Clock",200);t.putInt("BreachStage",3);t.putInt("BreachAt",200);});})
            .thenIdle(3).thenExecute(()->{h.assertTrue(world(f).getInt("Phase")==GoodNightOut.BREACH,"he is out through the wall, looking at the trees");f.leave(p[0]);f.chunks.close();})
            // Pacing for the test host only: the game lets chunks go on threads of its own, and a bare wait here could outrun them.
            .thenWaitUntil(()->{GoodNightOut.edit(server,t->t.putInt("Empty",0));java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);h.assertTrue(l.getEntity(id[0])==null,"the club is let go of, and he with it");})
            .thenExecute(()->f.arrive(p[0],P))
            .thenWaitUntil(()->{var t=world(f);if(t.getInt("Phase")==GoodNightOut.BREACH&&l.getEntity(id[0])!=null)going[0]=true;java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);
                h.assertTrue(t.getInt("Phase")==GoodNightOut.AFTER,"on into the woods: phase "+t.getInt("Phase")+" stage "+t.getInt("BreachStage")+" clock "+t.getInt("Clock")+" there "+(l.getEntity(id[0])!=null));})
            .thenExecute(()->h.assertTrue(going[0],"he was still on his way when they came back, not taken for gone before he had been looked for"))
            .thenIdle(40).thenExecute(()->h.assertTrue(daniel(f)==null,"and nothing of him is left standing on the lot")));
    }

    /** Struck while it stands looking at his jacket, it is done with looking: it goes for whoever struck it. */
    @AfterBatch(batch="good_night_struck_looking") public static void struckLookingDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_struck_looking",timeoutTicks=3000)
    public static void struckWhileItLooksAtSomeoneItTurnsOnThem(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_struck_looking",P)).thenIdle(10))
            .thenExecute(()->{alone(f);var d=dan(f);put(f,d,.5,-18);d.setYRot(0);d.setYHeadRot(0);d.setYBodyRot(0);d.recognizeCooldown=0;stand(p[0],.5,-14);p[0].setInvulnerable(true);p[0].setItemInHand(InteractionHand.OFF_HAND,GoodNightOut.coat(world(f)));})
            .thenWaitUntil(()->h.assertTrue(dan(f).mind==GoodNightBeast.RECOGNIZE,"it stops for his jacket"))
            .thenIdle(5).thenExecute(()->{var d=dan(f);d.invulnerableTime=0;h.assertTrue(d.hurt(f.level(P).damageSources().playerAttack(p[0]),5),"struck");})
            .thenIdle(3).thenExecute(()->{var d=dan(f);h.assertTrue(p[0].getUUID().equals(d.target)&&d.mind!=GoodNightBeast.RECOGNIZE,"it goes for whoever struck it, and not back to looking: mind "+d.mind+", after them "+p[0].getUUID().equals(d.target));}));
    }

    /** Struck from behind by someone it has not seen, it turns on them, whatever it was doing. */
    @AfterBatch(batch="good_night_struck_behind") public static void struckBehindDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_struck_behind",timeoutTicks=3000)
    public static void struckFromBehindItTurnsOnWhoeverDidIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var missed=new ArrayList<String>();
        built(h,f,s->{rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_struck_behind",P)).thenIdle(10)).thenExecute(()->{alone(f);p[0].setInvulnerable(true);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Tearing",ClubSite.SPEAKERS[0]));});
            for(int m:new int[]{GoodNightBeast.PROWL,GoodNightBeast.LISTEN,GoodNightBeast.SEARCH,GoodNightBeast.TEAR,GoodNightBeast.HANDLE})
                s.thenExecute(()->{var d=dan(f);put(f,d,.5,-16);d.setYRot(180);d.setYHeadRot(180);d.setYBodyRot(180);d.getNavigation().stop();d.target=null;d.heardTicks=0;d.trail.clear();d.searchLeft.clear();d.searchLeft.add(ClubSite.TABLE_GROUP);
                        d.mind=m;d.mindTicks=1;d.invulnerableTime=0;d.setHealth(d.getMaxHealth());stand(p[0],.5,-13.5);h.assertTrue(d.hurt(f.level(P).damageSources().playerAttack(p[0]),5),"struck");})
                    .thenIdle(3).thenExecute(()->{if(!p[0].getUUID().equals(dan(f).target))missed.add(switch(m){case GoodNightBeast.PROWL->"prowling";case GoodNightBeast.LISTEN->"listening";case GoodNightBeast.SEARCH->"searching";case GoodNightBeast.TEAR->"tearing at something";default->"at the door";});});
            return s.thenExecute(()->h.assertTrue(missed.isEmpty(),"struck from behind, it turns on whoever did it; it did not while "+missed));});
    }

    /** Shot by someone crouched further off than it can see them, it comes to where the shot came from, and does not stop to listen at
     *  its own feet for what hit it. */
    @AfterBatch(batch="good_night_arrow") public static void arrowDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_arrow",timeoutTicks=3000)
    public static void shotFromTheDarkItComesToWhereTheShotCameFrom(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};float[] was={0};
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_arrow",P)).thenIdle(10))
            .thenExecute(()->{for(int who:GoodNightPeople.ALL){GoodNightOut.edit(f.in.getServer(),t->GoodNightPeople.state(t,who,GoodNightPeople.GONE));var a=person(f,who);if(a!=null)a.discard();}
                var d=dan(f);put(f,d,.5,-21);d.setYRot(0);d.setYHeadRot(0);d.setYBodyRot(0);d.getNavigation().stop();d.target=null;d.heardTicks=0;d.trail.clear();was[0]=d.getHealth();
                stand(p[0],.5,-9.5);p[0].setPose(net.minecraft.world.entity.Pose.CROUCHING);p[0].setInvulnerable(true);
                var arrow=new net.minecraft.world.entity.projectile.Arrow(f.level(P),p[0],new ItemStack(Items.ARROW),null);arrow.setPos(p[0].getX(),p[0].getY()+1.3,p[0].getZ()-.6);arrow.shoot(0,.03,-1,3,0);f.level(P).addFreshEntity(arrow);})
            .thenWaitUntil(()->h.assertTrue(dan(f).getHealth()<was[0],"the arrow finds it: "+seenLast))
            .thenIdle(1).thenExecute(()->{var d=dan(f);var at=p[0].position().subtract(Vec3.atLowerCornerOf(f.base(P)));
                h.assertTrue(p[0].getUUID().equals(d.target)||d.heardTicks>0&&Math.hypot(d.heard.x-at.x,d.heard.z-at.z)<1.5,"it makes for where the shot came from, "+at+": it heard "+d.heard+" for "+d.heardTicks+", mind "+d.mind);}));
    }

    /** A table turned over is cover: it does not see someone crouched behind one, nor behind the bar; crouched in the open, it does. */
    @AfterBatch(batch="good_night_table_cover") public static void tableCoverDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_table_cover",timeoutTicks=3000)
    public static void aTurnedTableHidesSomeoneCrouchedBehindIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var seen=new TreeSet<String>();
        // Held where it stands, looking one way, with nothing else to go after: whether it sees them is all there is to tell.
        class Look{void from(double x,double z,float yaw,String where){var d=dan(f);if(p[0].getUUID().equals(d.target))seen.add(where);
            put(f,d,x,z);d.setYRot(yaw);d.setYHeadRot(yaw);d.setYBodyRot(yaw);d.getNavigation().stop();d.target=null;d.heardTicks=0;d.trail.clear();d.mind=GoodNightBeast.PROWL;d.mindTicks=0;}}
        var look=new Look();
        built(h,f,s->rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_table_cover",P)).thenIdle(10))
            .thenExecute(()->{alone(f);p[0].setInvulnerable(true);stand(p[0],2.5,-8.5);h.assertTrue(hand(p[0],ClubSite.TABLE)&&ClubBlock.stage(at(f,ClubSite.TABLE))==1,"the table turned over");
                stand(p[0],2.5,-9.45);p[0].setPose(net.minecraft.world.entity.Pose.CROUCHING);dan(f).target=null;look.from(2.5,-14.5,0,"");})
            .thenExecuteFor(40,()->look.from(2.5,-14.5,0,"behind the turned table"))
            .thenExecute(()->{stand(p[0],-10.2,-16.5);p[0].setPose(net.minecraft.world.entity.Pose.CROUCHING);dan(f).target=null;look.from(-6,-16.5,90,"");})
            .thenExecuteFor(20,()->look.from(-6,-16.5,90,"behind the bar"))
            .thenExecute(()->{h.assertTrue(seen.isEmpty(),"crouched behind cover, they are not seen; they were "+seen);
                stand(p[0],.5,-9.45);p[0].setPose(net.minecraft.world.entity.Pose.CROUCHING);look.from(.5,-14.5,0,"");})
            .thenIdle(2).thenExecute(()->h.assertTrue(p[0].getUUID().equals(dan(f).target),"crouched with nothing in front of them, they are: mind "+dan(f).mind)));
    }

    /** A sword swung at it catches whoever lies beside it as well. That is no offense against them, and nobody is put out for it. */
    @AfterBatch(batch="good_night_sweep") public static void sweepDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_sweep",timeoutTicks=3000)
    public static void fightingItOverABodyPutsNobodyOut(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int G=GoodNightPeople.GUEST6;int[] touched={0};
        Runnable hold=()->{var d=dan(f);put(f,d,.5,-16);d.setYRot(0);d.setHealth(d.getMaxHealth());d.invulnerableTime=0;d.mind=GoodNightBeast.FEED;d.mindTicks=1;GoodNightOut.edit(f.in.getServer(),t->{t.putDouble("FedX",.5);t.putDouble("FedZ",-15.2);});
            var a=person(f,G);put(f,a,.5,-15.2);if(LiteraryVignettes.inside(p[0],P)){stand(p[0],.5,-13.8);p[0].doTick();stand(p[0],.5,-13.8);p[0].setOnGround(true);}};
        built(h,f,s->{rampage(h,f,s.thenExecute(()->p[0]=f.player("good_night_sweep",P)).thenIdle(10))
                .thenExecute(()->{alone(f);p[0].setInvulnerable(true);p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));
                    // Of everybody taken out of the room, this one stays, to lie at its feet.
                    GoodNightOut.edit(f.in.getServer(),t->GoodNightPeople.state(t,G,GoodNightPeople.HIDING));})
                .thenWaitUntil(()->h.assertTrue(person(f,G)!=null,"a guest in the room with it"))
                .thenExecute(()->{var a=person(f,G);GoodNightOut.edit(f.in.getServer(),t->GoodNightPeople.struck(f.level(P),f.base(P),t,G,a,List.of()));h.assertTrue(GoodNightPeople.state(world(f),G)==GoodNightPeople.DEAD,"a guest dead at its feet");});
            for(int blow=0;blow<4;blow++)s.thenExecuteFor(13,hold).thenExecute(()->{if(!LiteraryVignettes.inside(p[0],P))return;var d=dan(f);float was=d.getHealth();said(p[0]);p[0].attack(d);h.assertTrue(d.getHealth()<was,"a full swing at it lands");touched[0]++;});
            return s.thenIdle(3).thenExecute(()->h.assertTrue(touched[0]==4&&LiteraryVignettes.inside(p[0],P)&&!f.own(p[0],P).getBoolean("Interrupted"),"after four good blows at it they are still in the fight: "+touched[0]+" landed, put out of the club for hitting people "+f.own(p[0],P).getBoolean("Interrupted")));});
    }

    /** Nobody sits down in a chair somebody has: not one of the guests', nor his or Ruth's, whether they are in it or up dancing. In one
     *  that is nobody's, a reader sits the way it faces. */
    @AfterBatch(batch="good_night_chair_taken") public static void chairTakenDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_chair_taken",timeoutTicks=3000)
    public static void aChairSomebodyHasIsNotSatIn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var sat=new ArrayList<String>();
        java.util.function.BiConsumer<BlockPos,String> sit=(c,whose)->{stand(p[0],c.getX()+.5,c.getZ()+1.6);if(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(p[0],f.base(P).offset(c)))sat.add(whose);var on=p[0].getVehicle();if(on!=null){p[0].stopRiding();on.discard();}};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_chair_taken",P);stand(p[0],.5,-1.5);}).thenIdle(20)
            .thenExecute(()->{h.assertTrue(dan(f).position().subtract(Vec3.atLowerCornerOf(f.base(P))).z<-15,"he and Ruth are up dancing");sit.accept(ClubSite.HIS_CHAIR,"his, while he dances");sit.accept(ClubSite.HER_CHAIR,"Ruth's, while she dances");sit.accept(new BlockPos(-4,0,-10),"a guest's, with them in it");
                stand(p[0],.5,-1.5);GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",610));})
            .thenWaitUntil(()->{var d=dan(f);var ruth=person(f,GoodNightPeople.RUTH);h.assertTrue(d.distanceToSqr(Vec3.atBottomCenterOf(f.base(P).offset(ClubSite.HIS_CHAIR)))<.1&&ruth.gesture()==GoodNightPeople.SIT,"he and Ruth sit down: "+seenLast);})
            .thenExecute(()->{sit.accept(ClubSite.HIS_CHAIR,"his, with him in it");sit.accept(ClubSite.HER_CHAIR,"Ruth's, with her in it");
                h.assertTrue(sat.isEmpty(),"nobody sits in a chair somebody has; they sat in "+sat);
                var free=new BlockPos(3,0,-7);stand(p[0],4.5,-8);h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(p[0],f.base(P).offset(free))&&p[0].isPassenger(),"the empty chair across from the man alone is anybody's");
                h.assertTrue(p[0].getYRot()==at(f,free).getValue(ClubBlock.FACING).toYRot(),"and they face the way it does: "+p[0].getYRot());p[0].stopRiding();}));
    }

    /** The couple go up to dance, and back to their table when the music stops, round the other tables and not through them and whoever
     *  sits there; so does Ruth. */
    @AfterBatch(batch="good_night_round_tables") public static void roundTablesDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_round_tables",timeoutTicks=2400)
    public static void peopleGoRoundTheTablesToTheirChairs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var through=new TreeSet<String>();int A=GoodNightPeople.GUEST3,B=GoodNightPeople.GUEST4,R=GoodNightPeople.RUTH;
        var chairs=Map.of(A,new BlockPos(-4,0,-7),B,new BlockPos(-2,0,-7),R,ClubSite.HER_CHAIR);
        java.util.function.Function<LiteraryActor,Vec3> where=a->a.position().subtract(Vec3.atLowerCornerOf(f.base(P)));
        Runnable watch=()->{for(int who:new int[]{A,B,R}){var a=person(f,who);var r=where.apply(a);var cell=BlockPos.containing(r.x,0,r.z);var st=at(f,cell);
            if(!cell.equals(chairs.get(who))&&(ClubBlock.is(st,ClubBlock.Kind.TABLE)||ClubBlock.is(st,ClubBlock.Kind.CHAIR)))through.add(who+" through the "+st.getValue(ClubBlock.KIND)+" at "+cell.getX()+" "+cell.getZ());
            for(int other:new int[]{GoodNightPeople.GUEST0,GoodNightPeople.GUEST1,GoodNightPeople.GUEST6})if(where.apply(person(f,other)).distanceTo(r)<.45)through.add(who+" through "+other+" in their chair");}};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_round_tables",P);stand(p[0],.5,-1.5);}).thenIdle(2)
            .thenExecuteFor(220,watch).thenExecute(()->{for(int who:new int[]{A,B})h.assertTrue(where.apply(person(f,who)).distanceTo(ClubSite.FLOOR_W)<1.2,"the couple on the floor: "+where.apply(person(f,who)));GoodNightOut.edit(f.in.getServer(),t->t.putInt("Clock",596));})
            .thenExecuteFor(260,watch)
            .thenExecute(()->{h.assertTrue(through.isEmpty(),"they go round what is in the way; they went "+through);
                for(int who:new int[]{A,B,R}){var a=person(f,who);h.assertTrue(a.gesture()==GoodNightPeople.SIT&&where.apply(a).distanceTo(Vec3.atBottomCenterOf(chairs.get(who)))<.3,"and sit down in their own: "+who+" at "+where.apply(a)+" gesture "+a.gesture());}}));
    }

    /** An account holds only what its reader saw and heard: no speakers smashed that were still playing, no years nobody told them, no
     *  receipt they never opened. Each is in it once it is so. */
    @AfterBatch(batch="good_night_heard_only") public static void heardOnlyDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_heard_only",timeoutTicks=3000)
    public static void anAccountSaysOnlyWhatTheyWereToldAndShown(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_heard_only",P)).thenIdle(10)
            .thenExecute(()->{stand(p[0],1.5,-16);put(f,dan(f),1.5,-17.5);GoodNightOut.touchDaniel(p[0],dan(f));h.assertTrue(Talk.choose(p[0],GoodNightTexts.D_LEAVE),"a word with Daniel, and no more");
                GoodNightOut.skipTo(server,GoodNightOut.PRODROME);GoodNightOut.edit(server,t->t.putInt("Clock",30));put(f,dan(f),1.5,-9.5);})
            .thenWaitUntil(()->h.assertTrue(world(f).getString("Coat").equals("chair"),"his jacket over the chair"))
            .thenExecute(()->{stand(p[0],1.5,-8);h.assertTrue(hand(p[0],ClubSite.HIS_CHAIR)&&holds(p[0],st->st.is(Items.WRITTEN_BOOK)),"the jacket taken, and the receipt in it not looked at");
                stand(p[0],-6,-12);GoodNightOut.skipTo(server,GoodNightOut.EUPHORIA);GoodNightOut.edit(server,t->t.putInt("Clock",GoodNightBeast.BREATH_AT));})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean("SawRampage"),"a moment's sight of him"))
            .thenExecute(()->stand(p[0],15.5,-1.5)).thenIdle(3)
            .thenExecute(()->{h.assertTrue(GoodNightOut.speakers(world(f))==ClubSite.SPEAKERS.length,"every speaker playing");var words=text(GoodNightTexts.account("good_night_heard_only",f.own(p[0],P)));
                var wrong=new ArrayList<String>();for(var no:List.of("one speaker at a time","broke the tables","thirty-one years","a table for Saturday"))if(words.contains(no))wrong.add(no);
                h.assertTrue(words.contains("it was not a man in the room")&&words.contains("I talked to them")&&wrong.isEmpty(),"nothing in it they did not see or hear; it says "+wrong+" in: "+words);
                var inv=p[0].getInventory();for(int i=0;i<inv.items.size();i++)if(inv.items.get(i).is(Items.WRITTEN_BOOK)){var book=inv.items.get(i);inv.items.set(i,inv.items.get(0));inv.items.set(0,book);break;}inv.selected=0;
                p[0].gameMode.useItem(p[0],p[0].serverLevel(),p[0].getMainHandItem(),InteractionHand.MAIN_HAND);
                words=text(GoodNightTexts.account("good_night_heard_only",f.own(p[0],P)));h.assertTrue(words.contains("a table for Saturday"),"the receipt opened, what it says: "+words);
                stand(p[0],-6,-12);GoodNightOut.edit(server,t->GoodNightBeast.smash(f.level(P),f.base(P),t,List.of(p[0]),ClubSite.SPEAKERS[0]));
                words=text(GoodNightTexts.account("good_night_heard_only",f.own(p[0],P)));h.assertTrue(words.contains("one of the speakers")&&!words.contains("one speaker at a time"),"one of the speakers gone: "+words);
                GoodNightOut.edit(server,t->{GoodNightBeast.smash(f.level(P),f.base(P),t,List.of(p[0]),ClubSite.SPEAKERS[1]);for(int[] at:new int[][]{{-3,-10},{-3,-7}})GoodNightBeast.smash(f.level(P),f.base(P),t,List.of(p[0]),ClubSite.group(new BlockPos(at[0],0,at[1])));});
                words=text(GoodNightTexts.account("good_night_heard_only",f.own(p[0],P)));h.assertTrue(words.contains("It broke the tables and the speakers, and the music stopped one speaker at a time."),"and then more of them, and the tables in front of them: "+words);}));
    }

    /** What has happened in the room is told to those who can see it, not to somebody in the lobby or behind the kitchen wall. */
    @AfterBatch(batch="good_night_warned") public static void warnedDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_warned",timeoutTicks=2400)
    public static void onlyThoseWhoSeeHimAreToldWhatHeIs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null,null};var server=f.in.getServer();
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_warned_hall",P);p[1]=f.player("good_night_warned_lobby",P);p[2]=f.player("good_night_warned_kitchen",P);}).thenIdle(10)
            .thenExecute(()->{stand(p[0],-6,-12);stand(p[1],.5,-1.5);stand(p[2],10.5,-6.5);GoodNightOut.skipTo(server,GoodNightOut.EUPHORIA);GoodNightOut.edit(server,t->t.putInt("Clock",GoodNightBeast.ROAR_AT-6));})
            .thenWaitUntil(()->h.assertTrue(daniel(f)!=null&&world(f).getInt("Clock")<GoodNightBeast.ROAR_AT,"he is there"))
            .thenExecute(()->{put(f,dan(f),.5,-18);for(var q:p)said(q);})
            .thenIdle(12).thenExecute(()->{var told=new ArrayList<Integer>();for(int i=0;i<3;i++)if(said(p[i]).contains(GoodNightTexts.WARNING))told.add(i);
                h.assertTrue(told.equals(List.of(0)),"told to the one in the hall (0), not the one in the lobby (1) nor the one in the kitchen (2): "+told);}));
    }

    /** With the delivery dragged off the back door, the bartender does not go on saying that it is blocked. */
    @AfterBatch(batch="good_night_back_clear") public static void backClearDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_back_clear",timeoutTicks=2400)
    public static void theBartenderKnowsWhetherTheBackDoorIsClear(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        java.util.function.Supplier<String> asked=()->{var bar=person(f,GoodNightPeople.BARMAN);put(f,bar,-8,-14);stand(p[0],-7,-14);LiteraryVignettes.talk(p[0],bar);return String.join("\n",Talk.lines(p[0]));};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_back_clear",P)).thenIdle(10)
            .thenExecute(()->GoodNightOut.skipTo(f.in.getServer(),GoodNightOut.PRODROME)).thenIdle(2)
            .thenExecute(()->{h.assertTrue(asked.get().contains(GoodNightTexts.B_BACK),"with the crates there, it is blocked");
                stand(p[0],10.5,-6.5);h.assertTrue(hand(p[0],ClubSite.CRATES[0])&&hand(p[0],ClubSite.CRATES[1]),"the crates dragged aside");
                var words=asked.get();h.assertTrue(!words.isEmpty()&&!words.contains("blocked"),"and then it is not: "+words);}));
    }

    /** A reader who watched somebody else kill him has it in their account, and his jacket if they laid it over him. */
    @AfterBatch(batch="good_night_saw_it_die") public static void sawItDieDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_saw_it_die",timeoutTicks=3000)
    public static void aReaderWhoSawItKilledSaysSo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->rampage(h,f,s.thenExecute(()->{p[0]=f.player("good_night_killer",P);p[1]=f.player("good_night_onlooker",P);}).thenIdle(10))
            .thenExecute(()->{for(var q:p)q.setInvulnerable(true);var d=dan(f);put(f,d,.5,-18);stand(p[0],.5,-16);stand(p[1],-4,-15);d.hurt(f.level(P).damageSources().playerAttack(p[0]),500);h.assertTrue(d.dead(),"killed by the first reader");})
            .thenIdle(5).thenExecute(()->{p[1].setItemInHand(InteractionHand.MAIN_HAND,GoodNightOut.coat(world(f)));stand(p[1],.5,-16.5);GoodNightOut.touchDaniel(p[1],dan(f));h.assertTrue(world(f).getString("Coat").equals("over"),"his jacket laid over him by the second");
                stand(p[0],16.5,-3);stand(p[1],16.5,-2);})
            .thenIdle(3).thenExecute(()->{h.assertTrue(f.own(p[1],P).getString("Outcome").equals(GoodNightOut.GOT_OUT),"they got out: "+f.own(p[1],P).getString("Outcome"));
                var words=text(GoodNightTexts.account("good_night_onlooker",f.own(p[1],P)));
                h.assertTrue(words.contains("killed it")&&!words.contains("I killed it")&&!words.contains("We killed it")&&words.contains("His jacket was over him"),"and they say that somebody killed it: "+words);
                words=text(GoodNightTexts.account("good_night_killer",f.own(p[0],P)));h.assertTrue(words.contains("I killed it")&&!words.contains("Somebody"),"and the one who did says so, once: "+words);}));
    }

    /** What Ruth and Daniel say to each other as they dance is not said while she dances with the reader and he sits at his table. */
    @AfterBatch(batch="good_night_floor_talk") public static void floorTalkDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_floor_talk",timeoutTicks=3000)
    public static void theirTalkOnTheFloorIsBetweenTheTwoOfThem(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var server=f.in.getServer();var heard=new StringBuilder();
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_floor_talk",P)).thenIdle(10)
            .thenExecute(()->{GoodNightOut.edit(server,t->t.putInt("Clock",150));var ruth=person(f,GoodNightPeople.RUTH);put(f,ruth,.5,-16);stand(p[0],.5,-14);askForDance(p[0],ruth);h.assertTrue(world(f).getString("DancingWith").equals(p[0].getStringUUID()),"Ruth dances with the reader");said(p[0]);})
            .thenWaitUntil(()->h.assertTrue(world(f).getInt("Clock")>=275,"on through it"))
            .thenExecute(()->{var words=said(p[0]);h.assertTrue(!words.contains(GoodNightTexts.FLOOR[0][1])&&!words.contains(GoodNightTexts.FLOOR[1][1]),"nothing meant for Daniel said over the reader's shoulder: "+words);
                GoodNightOut.edit(server,t->{t.putInt("Clock",150);t.putInt("DanceUntil",0);t.remove("DancingWith");t.remove("Engaged");});stand(p[0],.5,-12);})
            .thenWaitUntil(()->{heard.append(said(p[0])).append('\n');h.assertTrue(world(f).getInt("Clock")>=600,"an evening nobody comes between them");})
            .thenExecute(()->{var all=heard.toString();int at=-1;for(var w:GoodNightTexts.FLOOR){int next=all.indexOf(w[1]);h.assertTrue(next>at,"with each other, they say all of it, in order: "+w[1]+" in "+all);at=next;}}));
    }

    /** Dancing with his wife he dances: he does not stand a step short of her with his arms down until the tune is over. */
    @AfterBatch(batch="good_night_floor_dance") public static void floorDanceDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="good_night_floor_dance",timeoutTicks=3000)
    public static void heDancesWithHisWifeAndDoesNotStandThere(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] n={0,0,-1};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_floor_dance",P);stand(p[0],-4.5,-13.5);})
            .thenWaitUntil(()->h.assertTrue(world(f).getInt("Clock")>=60,"the two of them on the floor"))
            .thenWaitUntil(()->{int c=world(f).getInt("Clock");var d=daniel(f);if(c!=n[2]&&d!=null){n[2]=c;n[0]++;if(d.act()==DanielEntity.DANCE||d.act()==DanielEntity.PARTNER)n[1]++;}h.assertTrue(c>=590,"the music on");})
            .thenExecute(()->h.assertTrue(n[1]*10>=n[0]*9,"he dances while the music is on: "+n[1]+" ticks of "+n[0])));
    }

    /** Stopped for someone it knew, it comes up out of its crouch, and stays up as it begins to whimper. */
    @GameTest(template="empty",batch="good_night_quiet")
    public static void itStaysOutOfItsCrouchAsItWhimpers(GameTestHelper h){
        float looking=DanielEntity.softened(DanielEntity.RECOGNIZE,GoodNightBeast.RECOGNIZE_LEN/2F),whimpering=DanielEntity.softened(DanielEntity.WHIMPER,0);
        h.assertTrue(DanielEntity.softened(DanielEntity.RECOGNIZE,0)==0,"it comes up slowly");
        h.assertTrue(looking>.99F&&Math.abs(looking-whimpering)<.01F,"and does not drop back as the sound begins: "+looking+" then "+whimpering);h.succeed();
    }
    /** 0.4.852: strings where the crates are dragged to do not keep them before the service door. */
    @GameTest(template="empty",batch="good_night_left",timeoutTicks=2400)
    public static void aCrateIsDraggedOverAString(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("good_night_after",P)).thenIdle(10).thenExecute(()->{var l=f.level(P);var b=f.base(P);
            for(var cell:ClubSite.ASIDE){l.setBlock(b.offset(cell),Blocks.AIR.defaultBlockState(),3);h.assertTrue(NavigationAids.placeChalk(l,b.offset(cell),Direction.UP,Direction.NORTH),"somebody has drawn at "+cell);}
            stand(p[0],10.5,-6.5);h.assertTrue(hand(p[0],ClubSite.CRATES[0]),"a hand on a crate");h.assertTrue(at(f,ClubSite.CRATES[0]).isAir(),"it is dragged aside: "+at(f,ClubSite.CRATES[0]));ClubSite.put(l,b);}));
    }
    @AfterBatch(batch="good_night_left") public static void aCrateIsDraggedOverAStringDone(ServerLevel l){close();}
    /** 0.4.854: an arrow on a crate goes when the crate is dragged aside, and one on a wall when he has come through it. They had stayed in the air before the service door and in the breach. */
    @GameTest(template="empty",batch="good_night_drawn",timeoutTicks=2400)
    public static void noArrowHangsWhereACrateOrAWallWas(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("good_night_draws",P);p[1]=f.player("good_night_drags",P);}).thenIdle(10).thenExecute(()->{var l=f.level(P);var b=f.base(P);var q=p[0];q.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LabyrinthRegistry.CHALK.get()));
            record Arrow(double x,double z,BlockPos on,Direction side){BlockPos at(){return on.relative(side);}}var wrong=new ArrayList<BlockPos>();var high=ClubSite.CRATES[0].above();
            var drawn=List.of(new Arrow(10.5,-6.5,high,Direction.WEST),new Arrow(10.5,-8.5,high,Direction.NORTH),new Arrow(3.5,-7.5,new BlockPos(5,1,-8),Direction.WEST),new Arrow(10.5,-19.5,new BlockPos(13,1,-20),Direction.WEST),new Arrow(2.5,-8.1,ClubSite.TABLE,Direction.UP));
            for(var a:drawn){stand(q,a.x,a.z);Hand.on(h,q,b.offset(a.on),look->true,hit->hit.getDirection()==a.side,"to draw on "+a.on);h.assertTrue(at(f,a.at()).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.CHALK_MARK.get()),"an arrow on "+a.on);}
            stand(q,.5,-4.5);stand(p[1],10.5,-6.5);Hand.on(h,p[1],b.offset(drawn.get(0).at()),"somebody else's arrow on the crates");h.assertTrue(at(f,high).isAir()&&at(f,ClubSite.CRATES[0]).isAir(),"the crates are dragged aside: "+at(f,high));
            for(var broken:List.of(drawn.get(2),drawn.get(3)))ClubSite.breakGroup(l,b,ClubSite.group(broken.on));ClubSite.overturn(l,b,ClubSite.TABLE_GROUP,Direction.SOUTH);
            for(var a:drawn)if(at(f,a.at()).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.CHALK_MARK.get()))wrong.add(a.at());
            for(var a:drawn)l.setBlock(b.offset(a.at()),Blocks.AIR.defaultBlockState(),3);ClubSite.put(l,b);h.assertTrue(wrong.isEmpty(),"left in the air, at "+wrong);}));
    }
    @AfterBatch(batch="good_night_drawn") public static void noArrowHangsWhereACrateOrAWallWasDone(ServerLevel l){close();}
}
