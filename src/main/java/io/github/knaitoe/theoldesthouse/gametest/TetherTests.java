package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.client.TetherHands;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import io.github.knaitoe.theoldesthouse.house.HouseDeathPortraits;
import io.github.knaitoe.theoldesthouse.house.PortraitProfile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.779, Tether, part 1 (docs/TETHER_0_4_779.md, from docs/design/specs/2026-12-06-tether-design.md): the station built whole in
 * the void, a reader coming in through a hallway door into the module in the suit, low gravity, nothing that hurts, and the airlock
 * that commits them. 0.4.780 (docs/TETHER_0_4_780.md): the deal, the walk, the second tether, the reel, waking with the clip, and what
 * the client is told. 0.4.781 (docs/TETHER_0_4_781.md): the Tether Clip's saves.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_tether") @PrefixGameTestTemplate(false)
public final class TetherTests {
    private TetherTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.TETHER;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){SceneInstances.fixtureCap(null);if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+TetherSite.WEST,b.getY()+TetherSite.BOTTOM,b.getZ()+TetherSite.NORTH,b.getX()+TetherSite.EAST+1,b.getY()+TetherSite.TOP+1,b.getZ()+TetherSite.SOUTH+1);}
    private static boolean kind(LiteraryTests.Fixture f,BlockPos rel,TetherBlock.Kind k){return TetherBlock.is(f.level(P).getBlockState(f.base(P).offset(rel)),k);}
    private static boolean kind(LiteraryTests.Fixture f,int x,int y,int z,TetherBlock.Kind k){return kind(f,new BlockPos(x,y,z),k);}
    /** Holds the station's chunks, builds it, and runs {@code then} once it stands. */
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,Runnable then){built(h,f,s->s.thenExecute(then));}
    /** As above, with the rest of the case's steps. */
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the station is resident"))
            .thenExecute(()->{f.build(P);OnwardDoors.install(l,f.base(P),P);})).thenSucceed();
    }
    private static Vec3 rel(LiteraryTests.Fixture f,ServerPlayer p){return p.position().subtract(Vec3.atLowerCornerOf(LiteraryVignettes.base(p,P)));}
    private static boolean suited(ServerPlayer p){
        var g=p.getAttribute(Attributes.GRAVITY).getModifier(Tether.GRAVITY_ID);var j=p.getAttribute(Attributes.JUMP_STRENGTH).getModifier(Tether.JUMP_ID);
        return g!=null&&Math.abs(g.amount()-Tether.GRAVITY)<1e-6&&j!=null&&Math.abs(j.amount()-Tether.JUMP)<1e-6;
    }
    private static boolean unsuited(ServerPlayer p){return p.getAttribute(Attributes.GRAVITY).getModifier(Tether.GRAVITY_ID)==null&&p.getAttribute(Attributes.JUMP_STRENGTH).getModifier(Tether.JUMP_ID)==null;}
    private static void commit(LiteraryTests.Fixture f,ServerPlayer p){f.h.assertTrue(Tether.useHatch(p,LiteraryVignettes.base(p,P).offset(TetherSite.INNER_HATCH)),"the inner hatch takes the reader");
        var ring=LiteraryVignettes.base(p,P).offset(TetherSite.AIRLOCK_CLIP);f.h.assertTrue(Tether.use(p,ring,f.level(P).getBlockState(ring)),"and they clip their line on");}
    // Each case its own batch: a fixture swaps the House's saved data and closes the one before it, so cases run one at a time.
    @AfterBatch(batch="tether_place_is_wired_and_dealt_after_the_growl") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_station_is_built_whole") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_station_stands_in_the_void") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="tether_coming_in_puts_the_reader_in_the_module") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="tether_gravity_only_inside") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="tether_nothing_hurts") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_airlock_commits") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="tether_going_back_before_the_airlock_finishes_nothing") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_tether_holds") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="tether_rejoin_keeps_the_beat") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="tether_two_readers_two_copies") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_silence_keeps_only_breath_and_growl") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="tether_silence_is_keyed_to_the_place") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_breath_is_registered") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="tether_earth_shrinks_along_the_hull") public static void done14(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_gap_is_a_door_ahead") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_committed_reader_comes_back_into_the_airlock") public static void done16(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_gap_is_seen_against_the_stars") public static void done17(ServerLevel l){close();}
    @AfterBatch(batch="tether_reaching_the_far_hatch_ends_the_walk") public static void done18(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_committed_reader_comes_back_where_their_beat_is") public static void done19(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_committed_readers_copy_is_kept_while_away") public static void done20(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_line_pulls_back_from_just_beyond_reach") public static void done21(ServerLevel l){close();}
    @AfterBatch(batch="tether_waking_gives_the_clip_in_hand") public static void done22(ServerLevel l){close();}
    @AfterBatch(batch="tether_with_no_room_the_clip_lies_at_their_feet") public static void done23(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_clip_is_their_own_and_shows_when_spent") public static void done24(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_reel_runs_about_twenty_five_seconds") public static void done25(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_hand_on_the_line_starts_the_reel") public static void done26(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_end_of_the_walk_is_found") public static void doneEnd(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_reader_clips_on_by_hand") public static void doneClipOn(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_suit_comes_in_on_the_line") public static void done27(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_suit_wears_one_who_died_here") public static void done28(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_line_parts_and_they_wake") public static void done29(ServerLevel l){close();}
    @AfterBatch(batch="tether_back_mid_reel_sees_it_from_the_start") public static void done30(ServerLevel l){close();}
    @AfterBatch(batch="tether_taken_out_mid_drift_is_not_left_floating") public static void done31(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_state_payload_round_trips") public static void done32(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_quick_breath_is_registered_and_kept") public static void done33(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_client_finds_every_copy") public static void done34(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_suit_comes_in_out_of_the_dark") public static void done35(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_finished_reader_is_not_committed_again") public static void done36(ServerLevel l){close();}
    @AfterBatch(batch="tether_back_mid_drift_is_held_again") public static void done37(ServerLevel l){close();}
    @AfterBatch(batch="tether_through_the_door_on_the_reel_it_starts_again") public static void done38(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_last_solid_block") public static void done39(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_clip_acts_outside_and_in_the_halls") public static void done40(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_clip_keeps_out_of_rooms_that_catch_falls") public static void done41(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_fall_that_would_kill_is_caught") public static void done42(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_fall_that_would_not_kill_is_not_caught") public static void done43(ServerLevel l){close();}
    @AfterBatch(batch="tether_once_a_house_day") public static void done44(ServerLevel l){close();}
    @AfterBatch(batch="tether_only_the_owner_carrying_it_is_caught") public static void done45(ServerLevel l){close();}
    @AfterBatch(batch="tether_far_from_the_last_block_they_are_set_down_below") public static void done46(ServerLevel l){close();}
    @AfterBatch(batch="tether_below_the_floor_the_line_takes_them_back") public static void done47(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_clip_catches_before_the_strip") public static void done48(ServerLevel l){close();}
    @AfterBatch(batch="tether_in_the_halls_the_house_returns_them") public static void done49(ServerLevel l){close();}
    @AfterBatch(batch="tether_one_day_for_both") public static void done50(ServerLevel l){close();}
    @AfterBatch(batch="tether_with_no_way_back_they_stay") public static void done51(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_save_payload_round_trips") public static void done52(ServerLevel l){close();}
    @AfterBatch(batch="tether_about_one_save_in_four_leaves_the_line_taut") public static void done53(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_clip_shows_todays_save") public static void done54(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_blink_and_the_taut_line_have_their_shape") public static void done55(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_breath_stops_when_the_reader_dies") public static void done56(ServerLevel l){close();}
    @AfterBatch(batch="tether_logging_out_on_the_hull_keeps_their_place") public static void done57(ServerLevel l){close();}
    @AfterBatch(batch="tether_logging_out_at_the_second_clip_keeps_their_place") public static void done58(ServerLevel l){close();}
    @AfterBatch(batch="tether_under_a_ceiling_they_are_not_set_on_the_roof") public static void done59(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_last_block_gone_or_covered_is_passed_over") public static void done60(ServerLevel l){close();}
    @AfterBatch(batch="tether_an_ender_pearls_landing_is_not_a_fall") public static void done61(ServerLevel l){close();}
    @AfterBatch(batch="tether_golden_hearts_are_counted") public static void done62(ServerLevel l){close();}
    @AfterBatch(batch="tether_a_door_for_one") public static void done63(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_miniature_names_no_color") public static void done64(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_far_end_is_framed_and_closed") public static void done65(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_line_waits_for_a_look") public static void done66(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_checklist_is_done_by_hand") public static void done67(ServerLevel l){close();}
    @AfterBatch(batch="tether_something_comes_loose_half_way") public static void done68(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_growl_follows_the_breath") public static void done69(ServerLevel l){close();}
    @AfterBatch(batch="tether_the_station_is_its_own") public static void done70(ServerLevel l){close();}

    /** The place is in the House's lists: a one-shot story outside, each reader in a copy of their own, its paper and end, its door,
     * miniature and name on the stair; dealt from depth 8 to a reader who has heard the growl, and never again once finished. */
    @GameTest(template="empty",batch="tether_place_is_wired_and_dealt_after_the_growl",timeoutTicks=2000)
    public static void placeIsWiredAndDealtFromDepthEightAfterTheGrowl(GameTestHelper h){
        var f=fixture(h);
        h.assertTrue(LabyrinthPlace.byId("tether")==P&&P.slot()==262,"the id names the place, slot 262");
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story outside");
        h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==0,"each reader their own copy");
        h.assertTrue(LiteraryRooms.source(P).equals(TetherSite.CHECKLIST)&&LiteraryRooms.ending(P).equals(TetherSite.ENDING),"its paper and its end");
        var text=String.join(" ",LiteraryTexts.source(P).get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());
        h.assertTrue(text.contains("Do not unclip")&&text.contains("Hand over hand"),"the checklist's lines");
        h.assertTrue(LiteraryTexts.hint(P)!=null&&!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("space"),"a hint that does not name space");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<12;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertTrue(!Tether.dealable(7,1)&&!Tether.dealable(8,0)&&Tether.dealable(8,1),"dealt from depth eight, to a reader who has heard the growl");
        h.assertTrue(d.returnDepth(id)>=Tether.DEPTH,"the reader is deep enough");
        h.assertFalse(Tether.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt before the growl has been heard");
        Growl.GrowlData.get(f.in.getServer()).noteHeard(id);
        h.assertTrue(Tether.dealable(d,id)&&LiteraryVignettes.canDeal(d,id,P),"dealt once it has");
        var done=LiteraryVignettes.personal(d,id,P);done.putBoolean("Completed",true);LiteraryVignettes.save(d,id,P,done);
        h.assertFalse(Tether.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"never dealt again once finished");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.TETHER,"its own door");
        h.assertTrue(MiniatureNotes.flavour(P).contains("thimble"),"its miniature");
        h.assertTrue(StaircaseProse.place("tether").equals("the station above the Earth"),"its name on the stair");
        var b=f.base(P);
        h.assertTrue(SceneClock.time(SceneClock.at(f.origin,b,NovelRooms.dimension(P)),0,13000)==4000,"the sun full on it, and still");
        close();h.succeed();
    }

    /** The station, whole: the module closed round its door, its viewport and its inner hatch; the checklist; the airlock and its two
     * hatches; the hull and its rail the whole way; the bulkhead at the far end with the onward door in it, and the other clip. */
    /**
     * 0.4.787 (client.TetherHands): the hands go over each other along the rail. Beside a rail both hands take hold of it; in a reach
     * the hand furthest behind lets go, comes up off the bar and closes again ahead of the body, while the other holds where it closed
     * however the body comes on; the next reach moves the other hand. A hand left far behind lets go, and away from the rail both let go.
     */
    @GameTest(template="empty",batch="tether_hands_go_over_each_other")
    public static void theHandsGoOverEachOtherAlongTheRail(GameTestHelper h){
        var hands=new TetherHands();double railX=-1.5,railY=.64;double[] rest={0,1,0};
        // Standing beside the west rail (on the reader's left), facing north (-z): the left hand beside them, the right further on.
        hands.tick(false,true,0,-1,-1);
        h.assertTrue(Math.abs(hands.grip[0]+TetherHands.NEAR_HAND)<1e-9&&Math.abs(hands.grip[1]+TetherHands.FAR_HAND)<1e-9,"both hands take hold of the rail: "+hands);
        for(int i=0;i<4;i++)hands.tick(false,true,0,-1,-1);
        var held=hands.at(1,0,rest,railX,railY,1);
        h.assertTrue(Math.abs(held[0]-railX)<1e-9&&Math.abs(held[1]-railY)<1e-9&&Math.abs(held[2]+TetherHands.FAR_HAND)<1e-9,"a hand that has closed is on the bar where it closed");
        // A reach north: the left hand (further behind) moves and closes ahead of where the body ends up.
        h.assertTrue(hands.begin(0,-1,1.5)==-1,"the hand furthest behind moves first");
        double top=0;
        for(int k=1;k<=8;k++){
            float part=k/8F;double body=-1.5*part*part*(3-2*part);
            hands.advance(part);hands.tick(true,true,body,-1,-1);
            var right=hands.at(1,.5F,rest,railX,railY,1);
            h.assertTrue(Math.abs(right[2]+TetherHands.FAR_HAND)<1e-9&&Math.abs(right[1]-railY)<1e-9,"the other hand holds where it closed while the body comes on, step "+k);
            top=Math.max(top,hands.at(-1,.5F,rest,railX,railY,1)[1]-railY);
        }
        h.assertTrue(top>TetherHands.LIFT*.8,"the moving hand comes up off the bar: "+top);
        var closed=hands.at(-1,1,rest,railX,railY,1);
        h.assertTrue(Math.abs(closed[2]+1.5+TetherHands.AHEAD)<1e-6&&Math.abs(closed[1]-railY)<1e-9,"it closes on the bar ahead of the body: "+closed[2]);
        hands.tick(false,true,-1.5,-1,-1);
        h.assertTrue(Math.abs(hands.grip[0]+1.5+TetherHands.AHEAD)<1e-6&&hands.moving<0,"the reach over, the hand holds there: "+hands);
        // The next reach moves the other hand.
        h.assertTrue(hands.begin(-1.5,-1,1.5)==1,"the hands go over each other");
        for(int k=1;k<=8;k++){float part=k/8F;hands.advance(part);hands.tick(true,true,-1.5-1.5*part*part*(3-2*part),-1,-1);}
        hands.tick(false,true,-3,-1,-1);
        h.assertTrue(hands.grip[1]<hands.grip[0],"the right hand now leads: "+hands);
        // Turned round, the hand furthest behind the new way moves.
        h.assertTrue(hands.begin(-3,1,1.5)==1,"walking back, the hand that led is now the one behind");
        for(int k=1;k<=8;k++){float part=k/8F;hands.advance(part);hands.tick(true,true,-3+1.5*part*part*(3-2*part),1,-1);}
        hands.tick(false,true,-1.5,1,-1);
        // A hand left far behind lets go and takes hold again beside the body; the other keeps its hold.
        double ahead=hands.grip[1],body=hands.grip[0]+TetherHands.ALONG+.1;
        h.assertTrue(Math.abs(body-ahead)<TetherHands.ALONG,"the hand ahead is still within reach: "+hands);
        hands.tick(false,true,body,1,-1);
        h.assertTrue(Math.abs(hands.grip[0]-(body+TetherHands.NEAR_HAND))<1e-9&&hands.grip[1]==ahead,"a hand left far behind lets go and takes hold again beside the body: "+hands);
        // Away from the rail, both let go and hang at the reader's sides.
        for(int i=0;i<6;i++)hands.tick(false,false,0,1,-1);
        h.assertTrue(hands.free()&&Double.isNaN(hands.grip[0])&&Double.isNaN(hands.grip[1]),"away from the rail both hands let go: "+hands);
        var hanging=hands.at(-1,1,rest,railX,railY,1);
        h.assertTrue(hanging==rest||java.util.Arrays.equals(hanging,rest),"and hang at the reader's sides");
        h.succeed();
    }
    @GameTest(template="empty",batch="tether_the_station_is_built_whole",timeoutTicks=4000)
    public static void theStationIsBuiltWhole(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var l=f.level(P);var b=f.base(P);
            h.assertTrue(l.getBlockState(b.offset(0,0,1)).getBlock() instanceof DoorBlock,"the House's door in the module's south wall");
            for(int y=1;y<=2;y++)for(int z=-3;z<=-2;z++)h.assertTrue(kind(f,3,y,z,TetherBlock.Kind.VIEWPORT),"the viewport at 3,"+y+","+z);
            h.assertTrue(kind(f,TetherSite.CHECKLIST,TetherBlock.Kind.CHECKLIST),"the checklist by the airlock");
            for(var hatch:List.of(TetherSite.INNER_HATCH,TetherSite.OUTER_HATCH))
                h.assertTrue(kind(f,hatch,TetherBlock.Kind.HATCH)&&kind(f,hatch.above(),TetherBlock.Kind.HATCH_TOP),"a hatch, shut, at "+hatch.toShortString());
            var station=TetherRegistry.STATION.get();
            for(int x=-3;x<=3;x++)for(int y=-1;y<=4;y++)for(int z=-9;z<=1;z++){
                boolean shell=x==-3||x==3||y==-1||y==4||z==-9||z==1;if(!shell)continue;
                boolean door=x==0&&z==1&&(y==0||y==1),window=x==3&&(y==1||y==2)&&(z==-2||z==-3),hatch=x==0&&z==-9&&(y==0||y==1);
                if(door||window)continue;
                h.assertTrue(l.getBlockState(b.offset(x,y,z)).is(station)||hatch,"the module is closed at "+x+","+y+","+z);
            }
            for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++){
                boolean front=x==-2||x==2||y==-1||y==3;if(front)h.assertTrue(l.getBlockState(b.offset(x,y,-13)).is(station),"the airlock is closed at "+x+","+y+",-13");
            }
            for(int z:new int[]{TetherSite.HULL_SOUTH,-74,TetherSite.HULL_NORTH})for(int x=TetherSite.HULL_WEST;x<=TetherSite.HULL_EAST;x++)
                h.assertTrue(l.getBlockState(b.offset(x,-1,z)).equals(TetherSite.hull(x,z)),"a hull plate at "+x+",-1,"+z);
            for(int z:new int[]{TetherSite.HULL_SOUTH,-74,TetherSite.HULL_NORTH+1})h.assertTrue(kind(f,TetherSite.RAIL_X,0,z,TetherBlock.Kind.RAIL),"the rail at z "+z);
            h.assertTrue(kind(f,TetherSite.SECOND_CLIP,TetherBlock.Kind.CLIP),"the other clip on the rail by the far hatch");
            // 0.4.787: the stripes once, along the foot of the bulkhead's row at the hull's height.
            // 0.4.836: under the hatch the hull's own middle plate goes on.
            var step=l.getBlockState(b.offset(TetherSite.FAR_HATCH.below()));h.assertTrue(step.equals(l.getBlockState(b.offset(TetherSite.FAR_HATCH.below().south()))),"the hull goes on under the far hatch: "+step);
            for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++)if(x!=0||y>1)h.assertTrue(kind(f,x,y,TetherSite.FAR_HATCH.getZ(),y==0?TetherBlock.Kind.BULKHEAD_FOOT:TetherBlock.Kind.BULKHEAD),"the bulkhead at "+x+","+y);
            // 0.4.787 (owner: "there's also not a railing to the right?"): a handrail along the east edge as well.
            for(int z:new int[]{TetherSite.HULL_SOUTH,-74,TetherSite.HULL_NORTH+1})h.assertTrue(kind(f,TetherSite.RAIL_EAST_X,0,z,TetherBlock.Kind.RAIL),"the east rail at z "+z);
            // 0.4.787 (owner: "the repeated textures for the walls in tether also look poor"): plates two blocks by two, each block its piece.
            java.util.function.BiFunction<BlockPos,TetherBlock.Piece,Boolean> piece=(rel,want)->l.getBlockState(b.offset(rel)).getValue(TetherBlock.PIECE)==want;
            int north=TetherSite.HULL_NORTH;
            h.assertTrue(piece.apply(new BlockPos(-2,-1,north),TetherBlock.Piece.UPPER_LEFT)&&piece.apply(new BlockPos(-1,-1,north),TetherBlock.Piece.UPPER_RIGHT)
                &&piece.apply(new BlockPos(-2,-1,north+1),TetherBlock.Piece.LOWER_LEFT)&&piece.apply(new BlockPos(-1,-1,north+1),TetherBlock.Piece.LOWER_RIGHT)
                &&piece.apply(new BlockPos(0,-1,north+1),TetherBlock.Piece.WHOLE)&&piece.apply(new BlockPos(1,-1,north+2),TetherBlock.Piece.UPPER_LEFT)&&piece.apply(new BlockPos(2,-1,north+2),TetherBlock.Piece.UPPER_RIGHT),"the hull is laid in plates two by two from its far end, either side of a middle row of single plates");
            int bz=TetherSite.FAR_HATCH.getZ();
            h.assertTrue(piece.apply(new BlockPos(-2,3,bz),TetherBlock.Piece.UPPER_LEFT)&&piece.apply(new BlockPos(-1,2,bz),TetherBlock.Piece.LOWER_RIGHT)
                &&piece.apply(new BlockPos(1,1,bz),TetherBlock.Piece.UPPER_LEFT)&&piece.apply(new BlockPos(2,0,bz),TetherBlock.Piece.LOWER_RIGHT)
                &&piece.apply(new BlockPos(0,2,bz),TetherBlock.Piece.WHOLE),"the bulkhead's plates are two wide either side of the hatch, with single plates over it");
            // The module's east wall, seen from outside (from the east): its left is the south end, its top the ceiling's row.
            h.assertTrue(piece.apply(new BlockPos(3,4,1),TetherBlock.Piece.UPPER_LEFT)&&piece.apply(new BlockPos(3,4,0),TetherBlock.Piece.UPPER_RIGHT)
                &&piece.apply(new BlockPos(3,3,0),TetherBlock.Piece.LOWER_RIGHT),"the module's walls are laid in plates two by two as seen from outside");
            var far=b.offset(TetherSite.FAR_HATCH);
            h.assertTrue(b.offset(TetherSite.FAR_HATCH).equals(OnwardDoors.lower(b,P))&&l.getBlockState(far).getBlock() instanceof DoorBlock,"the far hatch is the way on, set in the bulkhead");
            h.assertTrue(l.getBlockState(b.offset(0,3,-2)).getLightEmission(l,b.offset(0,3,-2))>=10,"the module is lit");
        });
    }

    /** Nothing under the station or round it: below the hull's truss (0.4.813) and beside the hull there is only the void, the whole way along. */
    @GameTest(template="empty",batch="tether_the_station_stands_in_the_void",timeoutTicks=4000)
    public static void theStationStandsInTheVoid(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var l=f.level(P);var b=f.base(P);
            for(int z=TetherSite.HULL_SOUTH;z>=TetherSite.HULL_NORTH;z-=8){
                for(int x=-3;x<=3;x++)h.assertTrue(Math.abs(x)<=2?kind(f,x,-2,z,TetherBlock.Kind.TRUSS):l.getBlockState(b.offset(x,-2,z)).isAir(),"0.4.813: the truss under the hull, and nothing beside it, at "+x+",-2,"+z);
                for(int y=-3;y>=TetherSite.BOTTOM;y--)for(int x=-3;x<=3;x++)h.assertTrue(l.getBlockState(b.offset(x,y,z)).isAir(),"the void under the hull at "+x+","+y+","+z);
                for(int y=-1;y<=TetherSite.TOP;y++)for(int x:new int[]{-4,4,TetherSite.WEST,TetherSite.EAST})h.assertTrue(l.getBlockState(b.offset(x,y,z)).isAir(),"the void beside the hull at "+x+","+y+","+z);
                for(int y=1;y<=TetherSite.TOP;y++)h.assertTrue(l.getBlockState(b.offset(0,y,z)).isAir(),"nothing over the hull at 0,"+y+","+z);
            }
            for(var at:List.of(new BlockPos(0,-2,-4),new BlockPos(5,1,-4),new BlockPos(-5,1,-4),new BlockPos(0,6,-4),new BlockPos(0,0,-140)))
                h.assertTrue(l.getBlockState(b.offset(at)).isAir(),"the void round the station at "+at.toShortString());
        });
    }

    /** A reader through the door stands in the module, on beat one, in the suit: low gravity and a light jump. */
    @GameTest(template="empty",batch="tether_coming_in_puts_the_reader_in_the_module",timeoutTicks=4000)
    public static void comingInPutsTheReaderInTheModule(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_in",P);
                h.assertTrue(Tether.inside(p[0])&&Tether.beat(p[0])==1,"in, on beat one");
                var r=rel(f,p[0]);h.assertTrue(r.x>=-2&&r.x<3&&r.z<=1&&r.z>-8&&r.y>=0&&r.y<4,"in the module: "+r);})
            .thenIdle(2).thenExecute(()->h.assertTrue(suited(p[0]),"the suit's weight is on them")));
    }

    /** The low gravity is Tether's alone: gone the moment the reader is out, back when they come in. */
    @GameTest(template="empty",batch="tether_gravity_only_inside",timeoutTicks=4000)
    public static void gravityOnlyInside(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("tether_out",P)).thenIdle(2).thenExecute(()->{h.assertTrue(suited(p[0]),"in the suit inside");f.leave(p[0]);})
            .thenIdle(2).thenExecute(()->{h.assertTrue(unsuited(p[0])&&!Tether.inside(p[0]),"out of it in the halls");f.arrive(p[0],P);})
            .thenIdle(2).thenExecute(()->h.assertTrue(suited(p[0]),"in it again inside")));
    }

    /** Nothing hurts in Tether; out of it, it does again. */
    @GameTest(template="empty",batch="tether_nothing_hurts",timeoutTicks=4000)
    public static void nothingHurts(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_hurt",P);vulnerable(p[0]);float was=p[0].getHealth();
                p[0].hurt(p[0].damageSources().fall(),40);p[0].hurt(p[0].damageSources().fellOutOfWorld(),8);
                h.assertTrue(p[0].getHealth()==was&&p[0].isAlive(),"nothing hurts inside");f.leave(p[0]);})
            .thenIdle(2).thenExecute(()->{float was=p[0].getHealth();p[0].hurt(p[0].damageSources().fall(),4);h.assertTrue(p[0].getHealth()<was,"a fall hurts in the halls");p[0].setHealth(p[0].getMaxHealth());}));
    }

    /** The owner: "ensure the player can actually manually connect it at the start". In the airlock the reader is told to clip on, and
     *  the outer hatch stays shut until they put their own hand to the ring and clip their line to it. */
    @GameTest(template="empty",batch="tether_the_reader_clips_on_by_hand",timeoutTicks=4000)
    public static void theReaderClipsOnByHand(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_clip_on",P);h.assertTrue(Tether.useHatch(p[0],f.base(P).offset(TetherSite.INNER_HATCH)),"into the airlock");
                h.assertTrue(TetherBlock.is(f.level(P).getBlockState(f.base(P).offset(TetherSite.AIRLOCK_CLIP)),TetherBlock.Kind.CLIP),"a ring for the line in the airlock");})
            .thenIdle(Tether.OUTER_OPENS+20)
            .thenExecute(()->{h.assertTrue(kind(f,TetherSite.OUTER_HATCH,TetherBlock.Kind.HATCH)&&!f.own(p[0],P).getBoolean("Clipped"),"not clipped on, the outer hatch stays shut");
                var ring=f.base(P).offset(TetherSite.AIRLOCK_CLIP);h.assertTrue(Tether.use(p[0],ring,f.level(P).getBlockState(ring))&&f.own(p[0],P).getBoolean("Clipped"),"a hand on the ring: clipped on");
                long open=f.own(p[0],P).getLong("OpenAt");
                h.assertTrue(Tether.use(p[0],ring,f.level(P).getBlockState(ring))&&f.own(p[0],P).getLong("OpenAt")==open&&f.own(p[0],P).getBoolean("Clipped"),"a hand on the ring again tugs the line, and changes nothing");})
            .thenIdle(Tether.OUTER_OPENS+2).thenExecute(()->h.assertTrue(kind(f,TetherSite.OUTER_HATCH,TetherBlock.Kind.HATCH_OPEN),"clipped on, the outer hatch opens")));
    }

    /** A hand on the inner hatch: the reader is in the airlock, the inner hatch shut behind them, committed and held; a little later the
     * outer hatch stands open on the hull. The inner hatch does nothing a second time. */
    @GameTest(template="empty",batch="tether_the_airlock_commits",timeoutTicks=4000)
    public static void theAirlockCommits(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_lock",P);commit(f,p[0]);
                var r=rel(f,p[0]);h.assertTrue(r.x>=-1&&r.x<2&&r.z<=TetherSite.CHAMBER_SOUTH+1&&r.z>TetherSite.CHAMBER_NORTH&&r.y>=0,"in the airlock: "+r);
                h.assertTrue(kind(f,TetherSite.INNER_HATCH,TetherBlock.Kind.HATCH)&&kind(f,TetherSite.OUTER_HATCH,TetherBlock.Kind.HATCH),"both hatches shut");
                h.assertTrue(f.own(p[0],P).getBoolean("Committed")&&Tether.beat(p[0])==2&&Tether.locked(p[0])&&LiteraryVignettes.retreatLocked(p[0]),"committed, on beat two, and held");
                h.assertFalse(Tether.useHatch(p[0],f.base(P).offset(TetherSite.INNER_HATCH)),"the inner hatch does nothing a second time");})
            .thenIdle(Tether.OUTER_OPENS+2).thenExecute(()->h.assertTrue(kind(f,TetherSite.OUTER_HATCH,TetherBlock.Kind.HATCH_OPEN)&&kind(f,TetherSite.OUTER_HATCH.above(),TetherBlock.Kind.HATCH_OPEN),"the outer hatch stands open")));
    }

    /** Back out through the House's door before the airlock: nothing is finished, nothing committed, nothing held. */
    @GameTest(template="empty",batch="tether_going_back_before_the_airlock_finishes_nothing",timeoutTicks=4000)
    public static void goingBackBeforeTheAirlockFinishesNothing(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_back",P);h.assertFalse(Tether.locked(p[0])||LiteraryVignettes.retreatLocked(p[0]),"free to go back");f.leave(p[0]);})
            .thenIdle(2).thenExecute(()->{var own=f.own(p[0],P);h.assertFalse(own.getBoolean("Committed")||own.getBoolean("Completed")||Tether.locked(p[0]),"nothing finished, nothing committed");}));
    }

    /** Out on the hull the line holds: a reader carried far off the side is back within reach of the hull, and never far below it. */
    @GameTest(template="empty",batch="tether_the_tether_holds",timeoutTicks=4000)
    public static void theTetherHolds(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};double[] low={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_line",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->{f.at(p[0],P,8.5,0,-40);low[0]=0;})
            .thenWaitUntil(()->{var r=rel(f,p[0]);low[0]=Math.min(low[0],r.y);h.assertTrue(Math.hypot(r.x-.5,r.y)<=Tether.REACH+.5,"drawn back within reach of the hull: "+r);})
            .thenIdle(20).thenExecute(()->{var r=rel(f,p[0]);h.assertTrue(Math.hypot(r.x-.5,r.y)<=Tether.REACH+.5&&low[0]>-3&&r.z<-13,"still within reach, never far below, still out on the hull: "+r);}));
    }

    /** A reader whose record is saved and loaded again, and whose suit was taken off (as logging out does), is in the suit again on the
     * beat they were on. */
    @GameTest(template="empty",batch="tether_rejoin_keeps_the_beat",timeoutTicks=4000)
    public static void rejoinKeepsTheBeat(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_rejoin",P);commit(f,p[0]);}).thenIdle(2)
            .thenExecute(()->{f.reload();p[0].getAttribute(Attributes.GRAVITY).removeModifier(Tether.GRAVITY_ID);p[0].getAttribute(Attributes.JUMP_STRENGTH).removeModifier(Tether.JUMP_ID);})
            .thenIdle(2).thenExecute(()->h.assertTrue(suited(p[0])&&Tether.beat(p[0])==2&&Tether.locked(p[0]),"in the suit, on beat two, still held")));
    }

    /** Two readers through Tether's door go into two copies of the station, and neither is in the other's. */
    @GameTest(template="empty",batch="tether_two_readers_two_copies",timeoutTicks=12000)
    public static void twoReadersTwoCopies(GameTestHelper h){
        var f=fixture(h);SceneInstances.fixtureCap(2);var server=f.in.getServer();
        h.assertTrue(LabyrinthBuilder.buildOne(server,P),"the House builds the station");f.built.add(P);
        var readers=new ArrayList<ServerPlayer>();int[] copy={-1,-1};LabyrinthData.Door[] door={null,null};
        for(int i=0;i<2;i++){var q=NativeTestPlayers.survival(h,"tether_copy"+i);f.players.add(q);readers.add(q);q.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);q.setNoGravity(true);}
        var seq=h.startSequence();
        for(int i=0;i<2;i++){final int k=i;
            seq=seq.thenWaitUntil(()->{var e=SceneInstances.enter(readers.get(k),P);h.assertTrue(e.door()!=null&&!SceneInstances.building(),"reader "+k+"'s door opens");door[k]=e.door();copy[k]=e.copy();})
                .thenExecute(()->f.chunks.hold(f.out,IndianLakeRooms.bounds(SceneInstances.base(server,P,copy[k]),P))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"copy "+copy[k]+" is resident"))
                .thenExecute(()->{var q=readers.get(k);var at=SceneInstances.base(server,P,copy[k]);q.teleportTo(f.out,at.getX()+.5,at.getY(),at.getZ()-3,180,0);q.setNoGravity(true);LiteraryVignettes.onArrive(q,P);
                    h.assertTrue(at.equals(LiteraryVignettes.base(q,P))&&Tether.inside(q),"reader "+k+" is in the copy they went into: copy "+copy[k]+" at "+at+", base "+LiteraryVignettes.base(q,P)+", at "+q.position()+" in "+q.level().dimension().location());});}
        seq.thenExecute(()->{
            var a=SceneInstances.base(server,P,copy[0]);var b=SceneInstances.base(server,P,copy[1]);
            h.assertTrue(copy[0]!=copy[1]&&a!=null&&b!=null&&!a.equals(b),"two copies: "+copy[0]+" at "+a+", "+copy[1]+" at "+b);
            h.assertFalse(IndianLakeRooms.bounds(a,P).contains(Vec3.atCenterOf(b))||IndianLakeRooms.bounds(b,P).contains(Vec3.atCenterOf(a)),"neither stands in the other");
        }).thenExecute(()->{SceneInstances.fixtureCap(null);SceneInstances.clear();}).thenSucceed();
    }
    /** In Tether the reader hears their own breathing, the near growl and the menu's clicks, and nothing else. */
    @GameTest(template="empty",batch="tether_the_silence_keeps_only_breath_and_growl",timeoutTicks=200)
    public static void theSilenceKeepsOnlyBreathAndGrowl(GameTestHelper h){
        h.assertTrue(TetherSound.kept(id(TheOldestHouse.MOD_ID,"tether.breath"))&&TetherSound.kept(id(TheOldestHouse.MOD_ID,"growl.near"))&&TetherSound.kept(id("minecraft","ui.button.click")),"the breath, the growl and the menu are heard");
        h.assertFalse(TetherSound.kept(id("minecraft","block.stone.step"))||TetherSound.kept(id("minecraft","ambient.cave"))||TetherSound.kept(id(TheOldestHouse.MOD_ID,"lowry.hum")),"feet, the cave and other stories' sounds are not");
        h.succeed();
    }

    /** The silence is the place's: on while the reader is in the station, off the moment they are out of it. */
    @GameTest(template="empty",batch="tether_silence_is_keyed_to_the_place",timeoutTicks=4000)
    public static void silenceIsKeyedToThePlace(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{var p=f.player("tether_quiet",P);h.assertTrue(Tether.inside(p),"in the station, in the silence");f.leave(p);h.assertFalse(Tether.inside(p),"out of it in the halls");});
    }

    /** The breathing is a sound of its own, named for the place. */
    @GameTest(template="empty",batch="tether_the_breath_is_registered",timeoutTicks=200)
    public static void theBreathIsRegistered(GameTestHelper h){
        var breath=TetherRegistry.BREATH.get();
        h.assertTrue(breath!=null&&breath.getLocation().equals(id(TheOldestHouse.MOD_ID,"tether.breath"))&&TetherSound.BREATH.equals(breath.getLocation()),"the breath is the_oldest_house:tether.breath");
        h.succeed();
    }
    /** Earth is seen through the viewport from the middle of the module, and is smaller the farther along the hull the reader is: wide
     * from the module, smaller with every step, and at the far hatch one star among the rest. */
    @GameTest(template="empty",batch="tether_earth_shrinks_along_the_hull",timeoutTicks=200)
    public static void earthShrinksAlongTheHull(GameTestHelper h){
        h.assertTrue(TetherSky.earthDegrees(0)>=8,"wide from the module: "+TetherSky.earthDegrees(0));
        for(int i=1;i<=10;i++)h.assertTrue(TetherSky.earthDegrees(i/10F)<TetherSky.earthDegrees((i-1)/10F),"smaller at "+i/10F);
        h.assertTrue(TetherSky.earthDegrees(1)<=.3F,"a star at the far end: "+TetherSky.earthDegrees(1));
        var b=BlockPos.ZERO;
        h.assertTrue(TetherSky.along(b,new Vec3(.5,1,-4))==0&&TetherSky.along(b,new Vec3(.5,1,-11))==0,"none of the way in the module or the airlock");
        h.assertTrue(Math.abs(TetherSky.along(b,new Vec3(.5,0,-74))-.5F)<1e-4,"half way at z -74: "+TetherSky.along(b,new Vec3(.5,0,-74)));
        h.assertTrue(TetherSky.along(b,Vec3.atLowerCornerOf(TetherSite.FAR_HATCH))==1,"all the way at the far hatch");
        // From the middle of the module at eye height, the line to Earth goes out through the viewport.
        var eye=new Vec3(.5,1.62,-2.5);var e=TetherSky.EARTH;double t=(TetherSite.VIEWPORT_LOW.getX()-eye.x)/e.x;var at=eye.add(e.scale(t));
        h.assertTrue(t>0&&at.y>=TetherSite.VIEWPORT_LOW.getY()&&at.y<=TetherSite.VIEWPORT_HIGH.getY()+1&&at.z>=TetherSite.VIEWPORT_LOW.getZ()&&at.z<=TetherSite.VIEWPORT_HIGH.getZ()+1,"Earth through the viewport: "+at);
        h.succeed();
    }

    /** The gap is a door in the stars ahead along the hull: where the second line runs, not where Earth is, and narrow. */
    @GameTest(template="empty",batch="tether_the_gap_is_a_door_ahead",timeoutTicks=200)
    public static void theGapIsADoorAhead(GameTestHelper h){
        var g=TetherSky.GAP;var e=TetherSky.EARTH;
        h.assertTrue(TetherSky.inGap((float)g.x,(float)g.y,(float)g.z)&&g.z<0,"the gap, ahead along the hull");
        h.assertFalse(TetherSky.inGap((float)e.x,(float)e.y,(float)e.z),"Earth is not in it");
        for(float side:new float[]{8,-8}){var s=g.yRot((float)Math.toRadians(side));h.assertFalse(TetherSky.inGap((float)s.x,(float)s.y,(float)s.z),"not "+side+" degrees to the side");}
        // From the far hatch, the line running out from the second clip goes on into the gap.
        var eye=Vec3.atLowerCornerOf(TetherSite.FAR_HATCH).add(.5,1.62,1.5);var clip=Vec3.atCenterOf(TetherSite.SECOND_CLIP);
        for(int t:new int[]{48,96,192}){var d=clip.add(g.scale(t)).subtract(eye);h.assertTrue(TetherSky.inGap((float)d.x,(float)d.y,(float)d.z),"the line "+t+" blocks out is in the gap");}
        h.succeed();
    }

    /** A reader who was committed and went some other way than the ending (a kill, an operator, the finale) and comes back through the
     * House's door is put in the airlock on the beat they were on, and the outer hatch opens on the hull again: never walled into the
     * module with the inner hatch shut and the House's door held. */
    @GameTest(template="empty",batch="tether_a_committed_reader_comes_back_into_the_airlock",timeoutTicks=4000)
    public static void aCommittedReaderComesBackIntoTheAirlock(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_again",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->f.leave(p[0])).thenIdle(2)
            .thenExecute(()->{f.arrive(p[0],P);var r=rel(f,p[0]);
                h.assertTrue(r.x>=-1&&r.x<2&&r.z<=TetherSite.CHAMBER_SOUTH+1&&r.z>TetherSite.CHAMBER_NORTH&&r.y>=0,"in the airlock, not walled into the module: "+r);
                h.assertTrue(Tether.beat(p[0])==2&&Tether.locked(p[0]),"still on beat two, still held");})
            .thenIdle(Tether.OUTER_OPENS+2).thenExecute(()->h.assertTrue(kind(f,TetherSite.OUTER_HATCH,TetherBlock.Kind.HATCH_OPEN),"the outer hatch stands open on the hull again")));
    }

    /** The gap is seen: Tether's sky has stars enough round it that the door-shaped patch it leaves empty is dark against them, as many
     * just round its edge as it takes away, so its outline reads and it is no ordinary hole in the sky. */
    @GameTest(template="empty",batch="tether_the_gap_is_seen_against_the_stars",timeoutTicks=200)
    public static void theGapIsSeenAgainstTheStars(GameTestHelper h){
        var g=TetherSky.GAP;var right=g.cross(new Vec3(0,1,0)).normalize();var up=right.cross(g).normalize();
        var field=TetherSky.field();int in=0,ring=0;
        for(int i=0;i+TetherSky.STRIDE<=field.length;i+=TetherSky.STRIDE){
            var d=new Vec3(field[i],field[i+1],field[i+2]);double ahead=d.dot(g);if(ahead<=0)continue;
            double a=Math.abs(Math.toDegrees(Math.atan2(d.dot(right),ahead))),e=Math.abs(Math.toDegrees(Math.atan2(d.dot(up),ahead)));
            if(TetherSky.inGap(field[i],field[i+1],field[i+2]))in++;else if(a<=TetherSky.GAP_HALF_WIDE*2&&e<=TetherSky.GAP_HALF_HIGH*1.5)ring++;
        }
        h.assertTrue(in>=60,"the gap takes away a door's worth of stars: "+in);
        h.assertTrue(ring>=2*in*.6,"and there are stars as thick round its edge, so the door's outline reads: "+ring+" round "+in);
        h.succeed();
    }

    /** The walk ends at the far hatch: half way along the reader is still on it; within two blocks of the bulkhead they are on the
     * second tether's beat. The hatch does not open. */
    @GameTest(template="empty",batch="tether_reaching_the_far_hatch_ends_the_walk",timeoutTicks=4000)
    public static void reachingTheFarHatchEndsTheWalk(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_walk",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->f.at(p[0],P,.5,0,-70)).thenIdle(2)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==2,"half way along, still the walk");f.at(p[0],P,.5,0,-132.5);}).thenIdle(2)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==3,"at the far hatch, the second tether's beat");
                var far=f.base(P).offset(TetherSite.FAR_HATCH);var door=f.level(P).getBlockState(far);
                h.assertTrue(door.getBlock() instanceof DoorBlock&&!door.getValue(DoorBlock.OPEN)&&LiteraryVignettes.retreatLocked(p[0]),"the hatch is shut and stays so");}));
    }

    /** A committed reader on the second tether's beat who went some other way and comes back through the House's door is set down by
     * the far hatch, beside the second clip, on that beat. */
    @GameTest(template="empty",batch="tether_a_committed_reader_comes_back_where_their_beat_is",timeoutTicks=4000)
    public static void aCommittedReaderComesBackWhereTheirBeatIs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_beat",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->f.at(p[0],P,.5,0,-132.5)).thenIdle(2)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==3,"on the second tether's beat");f.leave(p[0]);}).thenIdle(2)
            .thenExecute(()->{f.arrive(p[0],P);var r=rel(f,p[0]);
                h.assertTrue(r.distanceTo(Vec3.atBottomCenterOf(TetherSite.HOLD_AT))<=2,"by the far hatch, beside the second clip: "+r);
                h.assertTrue(Tether.beat(p[0])==3&&Tether.locked(p[0]),"still on that beat, still held");}));
    }

    /** A committed reader who is away in the halls keeps their copy: a second reader through Tether's door is given another. */
    @GameTest(template="empty",batch="tether_a_committed_readers_copy_is_kept_while_away",timeoutTicks=12000)
    public static void aCommittedReadersCopyIsKeptForThemWhileAway(GameTestHelper h){
        var f=fixture(h);SceneInstances.fixtureCap(2);var server=f.in.getServer();
        h.assertTrue(LabyrinthBuilder.buildOne(server,P),"the House builds the station");f.built.add(P);
        var a=NativeTestPlayers.survival(h,"tether_keeper");var b=NativeTestPlayers.survival(h,"tether_second");f.players.add(a);f.players.add(b);
        for(var q:List.of(a,b)){q.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);q.setNoGravity(true);}
        int[] copy={-1,-1};
        h.startSequence()
            .thenWaitUntil(()->{var e=SceneInstances.enter(a,P);h.assertTrue(e.door()!=null&&!SceneInstances.building(),"the keeper's door opens");copy[0]=e.copy();})
            .thenExecute(()->f.chunks.hold(f.out,IndianLakeRooms.bounds(SceneInstances.base(server,P,copy[0]),P))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"their copy is resident"))
            .thenExecute(()->{var at=SceneInstances.base(server,P,copy[0]);a.teleportTo(f.out,at.getX()+.5,at.getY(),at.getZ()-3,180,0);a.setNoGravity(true);LiteraryVignettes.onArrive(a,P);
                h.assertTrue(Tether.useHatch(a,at.offset(TetherSite.INNER_HATCH)),"the keeper is committed");f.leave(a);})
            .thenWaitUntil(()->{var e=SceneInstances.enter(b,P);h.assertTrue(e.door()!=null&&!SceneInstances.building(),"the second reader's door opens");copy[1]=e.copy();})
            .thenExecute(()->h.assertTrue(copy[1]!=copy[0],"the second reader is given another copy, not the keeper's: "+copy[0]+" and "+copy[1]))
            .thenExecute(()->{SceneInstances.fixtureCap(null);SceneInstances.clear();}).thenSucceed();
    }

    /** The line draws a reader back from just beyond its reach; it holds beside the airlock's walls too, where only the module's and
     * the airlock's insides let a reader be; and a reader carried far off is set down on the hull, clear of the airlock's wall. */
    @GameTest(template="empty",batch="tether_the_line_pulls_back_from_just_beyond_reach",timeoutTicks=4000)
    public static void theLinePullsBackFromJustBeyondReach(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_pull",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->f.at(p[0],P,4.6,0,-40)).thenIdle(1)
            .thenExecute(()->{h.assertTrue(p[0].getDeltaMovement().x<0,"drawn back toward the hull: "+p[0].getDeltaMovement());f.at(p[0],P,-2.6,0,-11);}).thenIdle(1)
            .thenExecute(()->{var v=p[0].getDeltaMovement();h.assertTrue(v.x>0&&v.z<0,"beside the airlock's wall the line holds too: "+v);f.at(p[0],P,9,1,-13.4);}).thenIdle(1)
            .thenExecute(()->{var r=rel(f,p[0]);h.assertTrue(r.z<=-13.5&&r.x>-2&&r.x<3,"set down on the hull, clear of the airlock's wall: "+r);}));
    }

    /** A reader in the halls, standing ready with nothing in hand. */
    private static ServerPlayer inHalls(LiteraryTests.Fixture f,String name){
        var p=NativeTestPlayers.survival(f.h,name);f.players.add(p);
        p.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);p.setNoGravity(true);return p;
    }
    private static int clips(ServerPlayer p){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(TetherRegistry.CLIP.get()))n+=inv.getItem(i).getCount();return n;}

    /** Waking puts the clip in the reader's empty hand, their own and wound; Tether is finished, for them and the House, and never dealt
     * again however deep they go; a second waking gives nothing. */
    @GameTest(template="empty",batch="tether_waking_gives_the_clip_in_hand",timeoutTicks=2000)
    public static void wakingGivesTheClipInTheReadersHand(GameTestHelper h){
        var f=fixture(h);var p=inHalls(f,"tether_wake");var d=f.data();var id=p.getUUID();
        var own=LiteraryVignettes.personal(d,id,P);own.putBoolean("Committed",true);own.putInt("Beat",4);LiteraryVignettes.save(d,id,P,own);
        p.getInventory().setItem(0,new ItemStack(Items.STICK));p.getInventory().selected=4;
        Tether.wake(p);
        var s=p.getMainHandItem();
        h.assertTrue(s.is(TetherRegistry.CLIP.get())&&s.getCount()==1,"the clip in the reader's hand: "+s);
        h.assertTrue(Keepsakes.mine(s,p,P,"Clip")&&!TetherClipItem.spent(s),"their own, and wound");
        own=LiteraryVignettes.personal(d,id,P);
        h.assertTrue(own.getBoolean("Completed")&&!own.getBoolean("Committed")&&d.isCompleted("tether"),"finished, for them and for the House: "+own);
        for(int i=0;i<12;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        Growl.GrowlData.get(f.in.getServer()).noteHeard(id);
        h.assertFalse(Tether.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"never dealt again, however deep");
        Tether.wake(p);
        h.assertTrue(clips(p)==1,"a second waking gives no second clip: "+clips(p));
        close();h.succeed();
    }

    /** With no room on them, the clip lies at the reader's feet, theirs to pick up. */
    @GameTest(template="empty",batch="tether_with_no_room_the_clip_lies_at_their_feet",timeoutTicks=2400)
    public static void withNoRoomTheClipLiesAtTheReadersFeet(GameTestHelper h){
        var f=fixture(h);var p=inHalls(f,"tether_full");var inv=p.getInventory();
        h.startSequence().thenExecute(()->f.chunks.hold(f.in,p.getBoundingBox().inflate(8))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the reader's ground is resident"))
            .thenExecute(()->{
                for(int i=0;i<inv.items.size();i++)inv.items.set(i,new ItemStack(Items.STONE,64));
                Tether.wake(p);
                var near=f.in.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(2),e->e.getItem().is(TetherRegistry.CLIP.get()));
                h.assertTrue(near.size()==1&&p.getUUID().equals(near.get(0).getTarget()),"one clip at the reader's feet, for them: "+near+", completed "+LiteraryVignettes.personal(f.data(),p.getUUID(),P)+", carried "+clips(p));
                h.assertTrue(Keepsakes.mine(near.get(0).getItem(),p,P,"Clip"),"marked as theirs");
                near.forEach(ItemEntity::discard);}).thenSucceed();
    }

    /** The clip is its reader's alone; spent, it shows it, and says what it does in its own line; the item's model turns to the spent
     * look. */
    @GameTest(template="empty",batch="tether_the_clip_is_their_own_and_shows_when_spent",timeoutTicks=2000)
    public static void theClipIsTheReadersOwnAndShowsWhenSpent(GameTestHelper h){
        var f=fixture(h);var p=inHalls(f,"tether_own");var q=inHalls(f,"tether_other");
        var s=LiteraryVignettes.mark(p,P,"Clip",new ItemStack(TetherRegistry.CLIP.get()));
        h.assertTrue(Keepsakes.mine(s,p,P,"Clip")&&!Keepsakes.mine(s,q,P,"Clip"),"the reader's own, not another's");
        h.assertFalse(TetherClipItem.spent(s),"wound when given");
        TetherClipItem.spend(s,true);h.assertTrue(TetherClipItem.spent(s)&&Keepsakes.mine(s,p,P,"Clip"),"spent, and still theirs");
        TetherClipItem.spend(s,false);h.assertFalse(TetherClipItem.spent(s),"wound again the next day");
        var lore=s.get(net.minecraft.core.component.DataComponents.LORE);
        h.assertTrue(lore!=null&&lore.lines().stream().anyMatch(c->c.getString().toLowerCase(Locale.ROOT).contains("once a day")),"its line says what it does: "+lore);
        try(var in=TetherTests.class.getResourceAsStream("/assets/the_oldest_house/models/item/tether_clip.json")){
            h.assertTrue(in!=null,"the clip has a model");
            var json=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            boolean spent=false;
            if(json.has("overrides"))for(var o:json.getAsJsonArray("overrides")){var pr=o.getAsJsonObject().getAsJsonObject("predicate");
                if(pr!=null&&pr.has("the_oldest_house:spent")&&o.getAsJsonObject().get("model").getAsString().equals("the_oldest_house:item/tether_clip_spent"))spent=true;}
            h.assertTrue(spent,"its model turns to the spent look: "+json);
        }catch(java.io.IOException e){throw new IllegalStateException("the clip's model could not be read",e);}
        close();h.succeed();
    }

    /** Through the airlock, to the far hatch, and a hand on the second clip: the reel begins. */
    private static GameTestSequence reel(LiteraryTests.Fixture f,ServerPlayer[] p,GameTestSequence s,String name){
        return s.thenExecute(()->{p[0]=f.player(name,P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->f.at(p[0],P,.5,0,-132.5)).thenIdle(2)
            .thenExecute(()->lookOut(p[0])).thenIdle(Tether.GAZE_TICKS+2)
            .thenExecute(()->f.h.assertTrue(useClip(f,p[0])&&Tether.beat(p[0])==4,"a hand on the second clip is answered"));
    }
    /** The reader looks out along the second line, to the gap. */
    private static void lookOut(ServerPlayer p){var g=TetherSky.GAP;p.setYRot((float)Math.toDegrees(Math.atan2(-g.x,g.z)));p.setXRot((float)-Math.toDegrees(Math.asin(g.y)));}
    private static boolean useClip(LiteraryTests.Fixture f,ServerPlayer p){var at=LiteraryVignettes.base(p,P).offset(TetherSite.SECOND_CLIP);return Tether.use(p,at,f.level(P).getBlockState(at));}
    private static double gravity(ServerPlayer p){var m=p.getAttribute(Attributes.GRAVITY).getModifier(Tether.GRAVITY_ID);return m==null?0:m.amount();}
    private static int suits(LiteraryTests.Fixture f,ServerPlayer p){return f.level(P).getEntitiesOfClass(LiteraryActor.class,box(f),a->a.role()==LiteraryActor.TETHER_SUIT&&a.owner().equals(Optional.of(p.getUUID()))).size();}
    private static boolean within(Vec3 r,double spare){return r.x>=TetherSite.WEST+spare&&r.x<=TetherSite.EAST+1-spare&&r.y>=TetherSite.BOTTOM+spare&&r.y<=TetherSite.TOP+1-spare&&r.z>=TetherSite.NORTH+spare&&r.z<=TetherSite.SOUTH+1-spare;}

    /** The reel's stages, about twenty-five seconds from the line going slack to the hallway coming up; the suit from far out to arm's
     * length and never back out; the breath; the line leading to the gap; and the suit's start and the drift's end inside the place. */
    @GameTest(template="empty",batch="tether_the_reel_runs_about_twenty_five_seconds",timeoutTicks=200)
    public static void theReelRunsAboutTwentyFiveSeconds(GameTestHelper h){
        int[] s={TetherReel.SLACK,TetherReel.REEL,TetherReel.STILL,TetherReel.GROWL,TetherReel.PART,TetherReel.DARK,TetherReel.WAKE};
        for(int i=1;i<s.length;i++)h.assertTrue(s[i]>s[i-1],"the stages in order: "+Arrays.toString(s));
        h.assertTrue(TetherReel.DARK+TetherReel.DARKEN+TetherReel.HOLD==TetherReel.WAKE,"the hallway comes as the dark is full");
        int end=TetherReel.WAKE+TetherReel.FADE_OUT;h.assertTrue(end>=460&&end<=540,"about twenty-five seconds: "+end);
        h.assertTrue(TetherReel.suitDistance(0)==TetherReel.FAR&&TetherReel.suitDistance(TetherReel.REEL)==TetherReel.FAR&&TetherReel.suitDistance(TetherReel.STILL)==TetherReel.ARM
            &&TetherReel.suitDistance(TetherReel.WAKE)==TetherReel.ARM,"far out, in to arm's length, and kept there");
        for(int t=1;t<=TetherReel.STILL;t++)h.assertTrue(TetherReel.suitDistance(t)<=TetherReel.suitDistance(t-1),"never back out: "+t);
        h.assertTrue(TetherReel.breath(1,0)==TetherReel.Breath.STEADY&&TetherReel.breath(2,0)==TetherReel.Breath.STEADY&&TetherReel.breath(3,0)==TetherReel.Breath.QUICK
            &&TetherReel.breath(4,TetherReel.REEL-1)==TetherReel.Breath.QUICK&&TetherReel.breath(4,TetherReel.REEL)==TetherReel.Breath.NONE&&TetherReel.breath(4,TetherReel.WAKE)==TetherReel.Breath.NONE,
            "the breath steady, then quick, then none");
        h.assertTrue(TetherReel.LINE.dot(TetherSky.GAP)>.999,"the line leads to the gap");
        var eye=Vec3.atBottomCenterOf(TetherSite.HOLD_AT).add(0,1.62,0);
        var far=eye.add(TetherReel.LINE.scale(TetherReel.FAR));h.assertTrue(within(far,2),"the suit starts inside the place: "+far);
        var drifted=eye.add(TetherReel.DRIFT.scale(TetherReel.DRIFT_SPEED*(TetherReel.WAKE-TetherReel.PART)));
        h.assertTrue(within(drifted,4),"the drift ends inside the place, four blocks to spare: "+drifted);
        h.succeed();
    }

    /** On the walk a hand on the second clip does nothing; by the far hatch it is answered: the reel, from now, with someone in the suit,
     * and the reader beside the clip. A second hand does nothing. */
    @GameTest(template="empty",batch="tether_a_hand_on_the_line_starts_the_reel",timeoutTicks=4000)
    public static void aHandOnTheLineStartsTheReel(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};long[] at={0};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_hand",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->{h.assertFalse(useClip(f,p[0]),"on the walk, a hand on the second clip does nothing");h.assertTrue(Tether.beat(p[0])==2,"still on the walk");f.at(p[0],P,.5,0,-132.5);}).thenIdle(2)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==3,"by the far hatch");lookOut(p[0]);}).thenIdle(Tether.GAZE_TICKS+2)
            .thenExecute(()->{at[0]=p[0].serverLevel().getGameTime();
                h.assertTrue(useClip(f,p[0]),"a hand on the second clip is answered");var own=f.own(p[0],P);
                h.assertTrue(own.getInt("Beat")==4&&own.getLong("ReelAt")==at[0]&&!own.getString("Suit").isEmpty(),"the reel, from now, with someone in the suit: "+own);
                h.assertTrue(rel(f,p[0]).distanceTo(Vec3.atBottomCenterOf(TetherSite.HOLD_AT))<.1,"the reader beside the second clip: "+rel(f,p[0]));
                h.assertFalse(useClip(f,p[0]),"a second hand does nothing");h.assertTrue(f.own(p[0],P).getLong("ReelAt")==at[0],"the reel is not begun again");}));
    }

    /** The owner: "Tether doesn't seem to complete properly." The second line was one block on the west rail that nothing pointed to,
     *  and the only thing at the end of the walk to put a hand on was the far hatch, which said it would not open. Now the checklist
     *  says to take the second line, the reader is told where it is when they come to the far hatch, a hand on the rail on either side there takes the line, and a
     *  hand on the far hatch itself finds the line. */
    @GameTest(template="empty",batch="tether_the_end_of_the_walk_is_found",timeoutTicks=4000)
    public static void theEndOfTheWalkIsFound(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{
                var text=TetherTexts.source().toString()+java.util.Objects.toString(TetherTexts.source().get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT));
                h.assertTrue(text.contains("second line"),"the checklist says to take the second line at the far hatch");
                p[0]=f.player("tether_end_a",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->{f.at(p[0],P,1.5,0,-132.5);}).thenIdle(2)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==3,"by the far hatch");h.assertTrue(f.own(p[0],P).getBoolean("ToldLine"),"told where the second line is");lookOut(p[0]);}).thenIdle(Tether.GAZE_TICKS+2)
            .thenExecute(()->{var b=LiteraryVignettes.base(p[0],P);var east=b.offset(TetherSite.RAIL_EAST_X,0,TetherSite.SECOND_CLIP.getZ());
                h.assertTrue(TetherBlock.is(f.level(P).getBlockState(east),TetherBlock.Kind.RAIL),"the east rail runs on plain there, so one line is seen to run out");
                h.assertTrue(Tether.use(p[0],east,f.level(P).getBlockState(east))&&Tether.beat(p[0])==4,"a hand on the east rail there still takes the line");})
            .thenExecute(()->{p[1]=f.player("tether_end_b",P);commit(f,p[1]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->{f.at(p[1],P,.5,0,-133.5);lookOut(p[1]);}).thenIdle(Tether.GAZE_TICKS+2)
            .thenExecute(()->{var b=LiteraryVignettes.base(p[1],P);
                h.assertTrue(Tether.farHatch(p[1],b.offset(TetherSite.FAR_HATCH))&&Tether.beat(p[1])==4,"a hand on the far hatch finds the line");}));
    }

    /** The suit far out on the line at first, then at arm's length on it, facing the reader: theirs, seen by them alone; and its way in
     * is clear of the station. */
    @GameTest(template="empty",batch="tether_the_suit_comes_in_on_the_line",timeoutTicks=4000)
    public static void theSuitComesInOnTheLineToArmsLength(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->reel(f,p,s,"tether_suit").thenIdle(10)
            .thenExecute(()->{var a=Tether.suit(p[0]);h.assertTrue(a!=null&&a.getEyePosition().distanceTo(p[0].getEyePosition())>15,"far out on the line at first: "+(a==null?"none":a.getEyePosition().distanceTo(p[0].getEyePosition())));})
            .thenIdle(TetherReel.STILL-6)
            .thenExecute(()->{var a=Tether.suit(p[0]);var eye=p[0].getEyePosition();
                h.assertTrue(a!=null&&a.role()==LiteraryActor.TETHER_SUIT&&a.owner().equals(Optional.of(p[0].getUUID())),"the suit, the reader's own");
                var q=NativeTestPlayers.survival(h,"tether_suit_other");f.players.add(q);
                h.assertTrue(a.broadcastToPlayer(p[0])&&!a.broadcastToPlayer(q),"seen by the reader alone");
                var want=eye.add(TetherReel.LINE.scale(TetherReel.ARM));h.assertTrue(a.getEyePosition().distanceTo(want)<.3,"at arm's length on the line: "+a.getEyePosition()+" against "+want);
                var facing=Vec3.directionFromRotation(0,a.getYRot());var toward=eye.subtract(a.getEyePosition()).multiply(1,0,1).normalize();
                h.assertTrue(facing.dot(toward)>.95,"facing the reader: "+facing+" against "+toward);
                var l=f.level(P);
                for(double d=TetherReel.ARM;d<=TetherReel.FAR;d+=.25){var c=eye.add(TetherReel.LINE.scale(d));
                    for(var o:new Vec3[]{Vec3.ZERO,new Vec3(.3,0,0),new Vec3(-.3,0,0),new Vec3(0,0,.3),new Vec3(0,0,-.3),new Vec3(0,-1.6,0)}){var at=BlockPos.containing(c.add(o));
                        h.assertTrue(l.getBlockState(at).isAir(),"the suit's way in is clear of the station, "+d+" out: "+at.subtract(f.base(P)));}}
            }));
    }

    /** The suit wears one of the players whose first death the House keeps, at random, never one only previewed; with none, the reader. */
    @GameTest(template="empty",batch="tether_the_suit_wears_one_who_died_here",timeoutTicks=2000)
    public static void theSuitWearsAPlayerWhoDiedInTheHouseOrTheReadersOwn(GameTestHelper h){
        var f=fixture(h);var p=inHalls(f,"tether_wearer");var server=f.in.getServer();var d=f.data();
        h.assertTrue(TetherSuit.pick(server,p,RandomSource.create(1)).owner().equals(p.getUUID()),"with nobody dead on record, the reader's own");
        var a=new PortraitProfile(UUID.randomUUID(),"first_dead","ta","sa");var b=new PortraitProfile(UUID.randomUUID(),"second_dead","tb","sb");var c=new PortraitProfile(UUID.randomUUID(),"only_previewed","tc","sc");
        for(var pr:List.of(a,b)){var t=new CompoundTag();t.putBoolean("FirstDeath",true);t.putString("Profile",pr.encode());d.setStateEntry(HouseDeathPortraits.STATE,pr.owner().toString(),t);}
        var t=new CompoundTag();t.putBoolean("Preview",true);t.putString("Profile",c.encode());d.setStateEntry(HouseDeathPortraits.STATE,c.owner().toString(),t);
        // One source for every pick: the game's random gives the same first draw for neighboring seeds.
        var seen=new HashSet<UUID>();var random=RandomSource.create(779);
        for(int i=0;i<64;i++){var pick=TetherSuit.pick(server,p,random);
            h.assertTrue(pick.owner().equals(a.owner())||pick.owner().equals(b.owner()),"one of the dead, never one previewed: "+pick.name());seen.add(pick.owner());}
        h.assertTrue(seen.size()==2,"each of the dead in turn: "+seen.size());
        close();h.succeed();
    }

    /** The reader's line parts: nothing holds them, and the line no longer draws them back; they wake in the hallway with the clip,
     * finished, their weight their own, the suit gone. */
    @GameTest(template="empty",batch="tether_the_line_parts_and_they_wake",timeoutTicks=4000)
    public static void theLinePartsAndTheReaderWakesInTheHallwayWithTheClip(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->reel(f,p,s,"tether_parts")
            .thenExecute(()->f.data().pushReturn(p[0].getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5),0F,false)))
            .thenIdle(TetherReel.PART+2)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Parted"),"the reader's line has parted");h.assertTrue(gravity(p[0])==-1,"nothing holds them now: "+gravity(p[0]));f.at(p[0],P,9,1,-120);}).thenIdle(2)
            .thenExecute(()->h.assertTrue(rel(f,p[0]).x>8,"the line no longer draws them back: "+rel(f,p[0])))
            .thenIdle(TetherReel.WAKE-TetherReel.PART+10)
            .thenExecute(()->{h.assertFalse(Tether.inside(p[0]),"out of Tether");h.assertTrue(p[0].getMainHandItem().is(TetherRegistry.CLIP.get()),"holding the clip: "+p[0].getMainHandItem());
                h.assertTrue(f.own(p[0],P).getBoolean("Completed"),"finished");h.assertTrue(unsuited(p[0]),"their weight their own again");
                h.assertTrue(Tether.suit(p[0])==null&&suits(f,p[0])==0,"the suit gone");}));
    }

    /** A reader back in the game mid-reel sees it from its start: beside the second clip, one suit far out on the line, nothing finished. */
    @GameTest(template="empty",batch="tether_back_mid_reel_sees_it_from_the_start",timeoutTicks=4000)
    public static void aReaderBackInTheGameMidReelSeesItFromTheStart(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};long[] was={0};
        built(h,f,s->reel(f,p,s,"tether_relog").thenIdle(120)
            .thenExecute(()->{was[0]=f.own(p[0],P).getLong("ReelAt");Tether.forget(p[0]);f.reload();f.at(p[0],P,1,0,-125);}).thenIdle(1)
            .thenExecute(()->{var own=f.own(p[0],P);long now=p[0].serverLevel().getGameTime();
                h.assertTrue(own.getLong("ReelAt")>was[0]&&own.getLong("ReelAt")>=now-2,"the reel from its start: "+own.getLong("ReelAt")+" at "+now+", was "+was[0]);
                h.assertTrue(rel(f,p[0]).distanceTo(Vec3.atBottomCenterOf(TetherSite.HOLD_AT))<.1,"beside the second clip again: "+rel(f,p[0]));
                h.assertTrue(suits(f,p[0])==1,"one suit: "+suits(f,p[0]));var a=Tether.suit(p[0]);
                h.assertTrue(a!=null&&Math.abs(a.getEyePosition().distanceTo(p[0].getEyePosition())-TetherReel.FAR)<.5,"far out on the line again");
                h.assertFalse(own.getBoolean("Completed")||own.getBoolean("Parted"),"nothing finished: "+own);}));
    }

    /** A reader taken out mid-drift has their weight back in the halls; nothing is finished, no clip, no suit, and nothing wakes them later. */
    @GameTest(template="empty",batch="tether_taken_out_mid_drift_is_not_left_floating",timeoutTicks=4000)
    public static void aReaderTakenOutMidDriftIsNotLeftFloating(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->reel(f,p,s,"tether_taken").thenIdle(TetherReel.PART+5)
            .thenExecute(()->{h.assertTrue(gravity(p[0])==-1,"drifting");f.leave(p[0]);}).thenIdle(2)
            .thenExecute(()->{h.assertTrue(unsuited(p[0]),"their weight back in the halls");h.assertFalse(f.own(p[0],P).getBoolean("Completed"),"nothing finished");
                h.assertTrue(clips(p[0])==0,"no clip");h.assertTrue(suits(f,p[0])==0,"the suit gone");})
            .thenIdle(TetherReel.WAKE-TetherReel.PART)
            .thenExecute(()->h.assertFalse(f.own(p[0],P).getBoolean("Completed")||clips(p[0])>0,"nothing wakes them later")));
    }

    /** What the reader's own client is told about their Tether crosses whole, with a reel running and with none. */
    @GameTest(template="empty",batch="tether_the_state_payload_round_trips",timeoutTicks=200)
    public static void theStatePayloadRoundTrips(GameTestHelper h){
        var reeling=new io.github.knaitoe.theoldesthouse.network.TetherPayload(4,true,true,123,new PortraitProfile(UUID.randomUUID(),"someone","texture","signature").encode());
        var none=new io.github.knaitoe.theoldesthouse.network.TetherPayload(0,false,false,-1,"");
        var buf=io.netty.buffer.Unpooled.buffer();
        try{for(var x:List.of(reeling,none)){io.github.knaitoe.theoldesthouse.network.TetherPayload.STREAM_CODEC.encode(buf,x);
            h.assertTrue(io.github.knaitoe.theoldesthouse.network.TetherPayload.STREAM_CODEC.decode(buf).equals(x),"the reader's state crosses whole: "+x);}}
        finally{buf.release();}
        h.succeed();
    }

    /** The quick breath of the second tether is the place's own sound, its own loop, and heard through the silence. */
    @GameTest(template="empty",batch="tether_the_quick_breath_is_registered_and_kept",timeoutTicks=200)
    public static void theQuickBreathIsRegisteredAndKept(GameTestHelper h){
        var quick=TetherRegistry.BREATH_QUICK.get();
        h.assertTrue(quick!=null&&quick.getLocation().equals(id(TheOldestHouse.MOD_ID,"tether.breath_quick"))&&TetherSound.BREATH_QUICK.equals(quick.getLocation()),"the quick breath is the_oldest_house:tether.breath_quick");
        h.assertTrue(TetherSound.kept(TetherSound.BREATH_QUICK)&&!TetherSound.BREATH_QUICK.equals(TetherSound.BREATH),"a loop of its own, heard through the silence");
        h.succeed();
    }

    /** The client finds the station in whichever copy the camera is in, not only the first, and nowhere else. */
    @GameTest(template="empty",batch="tether_the_client_finds_every_copy",timeoutTicks=200)
    public static void theClientFindsTheStationInEveryCopy(GameTestHelper h){
        var o=new BlockPos(57000,80,57000);
        for(int k:new int[]{0,1,2,17,64}){var b=LabyrinthPlaces.base(SceneInstances.shiftedOrigin(o,k),P);
            for(var r:new BlockPos[]{TetherSite.HOLD_AT,new BlockPos(0,1,-60),TetherSite.INNER_HATCH}){var found=TetherSite.baseAt(o,b.offset(r));
                h.assertTrue(b.equals(found),"copy "+k+", at "+r+": the base of the copy the camera is in, "+b+", not "+found);}}
        h.assertTrue(TetherSite.baseAt(o,o)==null,"nowhere near the station, no base");
        h.succeed();
    }

    /** The suit comes in out of the dark: black against the black far out on the line, as the line's far end is, coming into the light as
     * it comes in, and lit at arm's length. */
    @GameTest(template="empty",batch="tether_the_suit_comes_in_out_of_the_dark",timeoutTicks=200)
    public static void theSuitComesInOutOfTheDark(GameTestHelper h){
        float last=-1;boolean between=false;
        for(int t=0;t<=TetherReel.STILL;t++){float s=TetherReel.lit(TetherReel.suitDistance(t));
            h.assertTrue(s>=0&&s<=1&&s>=last,"it only brightens as it comes in, at "+t+": "+s+" after "+last);
            if(t<=TetherReel.REEL)h.assertTrue(s==0,"black until the reel: "+s+" at "+t);
            between|=s>0&&s<1;last=s;}
        h.assertTrue(between,"seen coming into the light");
        h.assertTrue(TetherReel.lit(TetherReel.suitDistance(TetherReel.STILL))==1&&TetherReel.lit(1)==1,"lit at arm's length");
        h.succeed();
    }

    /** A reader whose Tether is finished, still in the station, is not taken by the inner hatch again, and is free to go. */
    @GameTest(template="empty",batch="tether_a_finished_reader_is_not_committed_again",timeoutTicks=4000)
    public static void aFinishedReaderIsNotCommittedAgain(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{var p=f.player("tether_done",P);var own=f.own(p,P);own.putBoolean("Completed",true);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
            h.assertFalse(Tether.useHatch(p,LiteraryVignettes.base(p,P).offset(TetherSite.INNER_HATCH)),"the inner hatch does not take a finished reader");
            h.assertFalse(f.own(p,P).getBoolean("Committed")||Tether.locked(p),"not committed, and free to go back through the House's door: "+f.own(p,P));});
    }

    /** A reader back in the game mid-drift is held beside the second clip again, with the suit's weight on them, not left floating. */
    @GameTest(template="empty",batch="tether_back_mid_drift_is_held_again",timeoutTicks=4000)
    public static void aReaderBackInTheGameMidDriftIsHeldAgain(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->reel(f,p,s,"tether_drift_relog").thenIdle(TetherReel.PART+5)
            .thenExecute(()->{h.assertTrue(gravity(p[0])==Tether.DRIFTING&&f.own(p[0],P).getBoolean("Parted"),"drifting");Tether.forget(p[0]);f.reload();f.at(p[0],P,-8,2,-142);}).thenIdle(2)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(gravity(p[0])==Tether.GRAVITY,"the suit's weight on them again: "+gravity(p[0]));
                h.assertFalse(own.getBoolean("Parted")||own.getBoolean("Completed"),"their line whole again, nothing finished: "+own);
                h.assertTrue(rel(f,p[0]).distanceTo(Vec3.atBottomCenterOf(TetherSite.HOLD_AT))<.1,"held beside the second clip: "+rel(f,p[0]));
                h.assertTrue(suits(f,p[0])==1,"one suit: "+suits(f,p[0]));}));
    }

    /** Out of the station mid-drift and back through the House's door, the reader is beside the second clip and the reel runs from its start. */
    @GameTest(template="empty",batch="tether_through_the_door_on_the_reel_it_starts_again",timeoutTicks=4000)
    public static void throughTheHousesDoorOnTheReelItStartsAgain(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->reel(f,p,s,"tether_door_reel").thenIdle(TetherReel.PART+5)
            .thenExecute(()->f.leave(p[0])).thenIdle(2)
            .thenExecute(()->{h.assertTrue(suits(f,p[0])==0&&unsuited(p[0]),"out, the suit gone, their weight their own");f.arrive(p[0],P);}).thenIdle(2)
            .thenExecute(()->{var own=f.own(p[0],P);long now=p[0].serverLevel().getGameTime();
                h.assertTrue(own.getInt("Beat")==4&&own.getBoolean("Committed")&&!own.getBoolean("Parted")&&!own.getBoolean("Completed"),"on the reel's beat again, nothing finished: "+own);
                h.assertTrue(own.getLong("ReelAt")>=now-3,"the reel from its start: "+own.getLong("ReelAt")+" at "+now);
                h.assertTrue(rel(f,p[0]).distanceTo(Vec3.atBottomCenterOf(TetherSite.HOLD_AT))<.1,"beside the second clip: "+rel(f,p[0]));
                h.assertTrue(gravity(p[0])==Tether.GRAVITY&&suits(f,p[0])==1,"the suit's weight, and one suit: "+gravity(p[0])+", "+suits(f,p[0]));}));
    }

    /** 0.4.781: the last solid block a reader stood on is ground, not water, a ladder or the air; forgotten when they go. */
    @GameTest(template="empty",batch="tether_the_last_solid_block",timeoutTicks=200)
    public static void theLastSolidBlockIsGroundNotWaterLadderOrAir(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"tether_ground");var l=h.getLevel();
        var stone=h.absolutePos(new BlockPos(1,1,1));var water=h.absolutePos(new BlockPos(3,2,1));var ladder=h.absolutePos(new BlockPos(5,2,1));
        var placed=List.of(stone,water,water.below(),ladder,ladder.below(),ladder.north());
        try{
            l.setBlockAndUpdate(stone,Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(water.below(),Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(water,Blocks.WATER.defaultBlockState());
            l.setBlockAndUpdate(ladder.below(),Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(ladder.north(),Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(ladder,Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,net.minecraft.core.Direction.SOUTH));
            TetherClip.forget(p);
            stand(p,stone.above(),true);TetherClip.track(p);var s=TetherClip.stood(p);
            h.assertTrue(s!=null&&s.level().equals(l.dimension())&&s.pos().equals(stone),"the stone they stood on: "+s);
            stand(p,water,true);TetherClip.track(p);h.assertTrue(stone.equals(TetherClip.stood(p).pos()),"not ground in water: "+TetherClip.stood(p));
            stand(p,ladder,true);TetherClip.track(p);h.assertTrue(stone.equals(TetherClip.stood(p).pos()),"not ground on a ladder: "+TetherClip.stood(p));
            stand(p,stone.above(4),false);TetherClip.track(p);h.assertTrue(stone.equals(TetherClip.stood(p).pos()),"not ground in the air: "+TetherClip.stood(p));
            TetherClip.forget(p);h.assertTrue(TetherClip.stood(p)==null,"forgotten");
        }finally{NativeTestPlayers.remove(p);for(var at:placed)l.setBlockAndUpdate(at,Blocks.AIR.defaultBlockState());}
        h.succeed();
    }
    /** A player set down with their feet at a block, on the ground or not, and still. */
    private static void stand(ServerPlayer p,BlockPos feet,boolean ground){stand(p,p.serverLevel(),feet,ground);}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos feet,boolean ground){
        p.teleportTo(l,feet.getX()+.5,feet.getY(),feet.getZ()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(ground);
    }

    /** 0.4.781: the clip acts out in the world and in the House's halls; never within a story, and never for a creative player or a spectator. */
    @GameTest(template="empty",batch="tether_the_clip_acts_outside_and_in_the_halls",timeoutTicks=4000)
    public static void theClipActsOutsideAndInTheHalls(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        var world=NativeTestPlayers.survival(h,"tether_world");f.players.add(world);
        h.assertTrue(TetherClip.acts(world),"out in the world");
        var halls=inHalls(f,"tether_halls");
        h.assertTrue(TetherClip.acts(halls),"in the halls: "+LabyrinthPlaces.placeAt(f.origin,halls.blockPosition()));
        world.setGameMode(net.minecraft.world.level.GameType.CREATIVE);h.assertFalse(TetherClip.acts(world),"never for a creative player");
        halls.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);h.assertFalse(TetherClip.acts(halls),"nor a spectator");
        built(h,f,()->{p[0]=f.player("tether_story",P);h.assertFalse(TetherClip.acts(p[0]),"not within a story");});
    }

    /** 0.4.781: where a scene already catches a fall (the dark halls' edge, the Sphinx stair) or caps it (the hazard rooms), the clip
     * keeps out; the halls catch nothing of their own. 0.4.851: the House's first eight halls of the kind cap theirs as well. */
    @GameTest(template="empty",batch="tether_the_clip_keeps_out_of_rooms_that_catch_falls",timeoutTicks=200)
    public static void theClipKeepsOutOfRoomsThatCatchFalls(GameTestHelper h){
        h.assertTrue(TetherClip.catchesFalls(LabyrinthPlace.DARK_EDGE)&&TetherClip.catchesFalls(LabyrinthPlace.SPHINX_STAIR),"the dark halls' edge and the Sphinx stair catch their own falls");
        int n=0;for(var place:LabyrinthPlace.values())if(HazardVariety.added(place)){n++;h.assertTrue(TetherClip.catchesFalls(place),"a hazard room caps its falls: "+place);}
        h.assertTrue(n>0,"there are hazard rooms");
        int first=0;for(var later:LabyrinthPlace.values())if(HazardVariety.sibling(later)){first++;var place=HazardVariety.original(later);h.assertTrue(!HazardVariety.added(place)&&TetherClip.catchesFalls(place),"so does the one it is made after: "+place);}
        h.assertTrue(first==8,"there are eight of those: "+first);
        h.assertFalse(TetherClip.catchesFalls(null),"the halls catch nothing of their own");
        h.succeed();
    }

    /** A reader out in the world with their own clip, hurtable, standing on a stone the clip has noted. */
    private static ServerPlayer clipped(LiteraryTests.Fixture f,String name,BlockPos ground){
        var p=NativeTestPlayers.survival(f.h,name);f.players.add(p);vulnerable(p);
        p.getInventory().add(LiteraryVignettes.mark(p,P,"Clip",new ItemStack(TetherRegistry.CLIP.get())));
        f.h.getLevel().setBlockAndUpdate(ground,Blocks.STONE.defaultBlockState());stand(p,ground.above(),true);TetherClip.track(p);
        return p;
    }
    /** Whether a fall's damage to the player is caught, as the game's damage would ask. */
    private static boolean caught(ServerPlayer p,float damage){
        var e=new net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre(p,new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().fall(),damage));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);return e.getNewDamage()<damage;
    }
    private static void clear(GameTestHelper h,BlockPos... at){for(var b:at)h.getLevel().setBlockAndUpdate(b,Blocks.AIR.defaultBlockState());}

    /** 0.4.781: a fall that would kill is caught: the reader alive, unhurt, standing on the last solid block, and the day's save spent. */
    @GameTest(template="empty",batch="tether_a_fall_that_would_kill_is_caught",timeoutTicks=200)
    public static void aFallThatWouldKillIsCaught(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(3,1,1));var p=clipped(f,"tether_caught",ground);
        try{
            stand(p,ground.above(11).east(3),false);p.fallDistance=12;
            p.hurt(p.damageSources().fall(),40);
            h.assertTrue(p.isAlive()&&p.getHealth()==p.getMaxHealth(),"alive and unhurt: "+p.getHealth());
            h.assertTrue(p.position().distanceTo(Vec3.atBottomCenterOf(ground.above()))<.01&&p.fallDistance==0,"standing on the block they last stood on: "+p.position()+", falling "+p.fallDistance);
            h.assertTrue(TetherClip.spentToday(p),"the day's save spent");
        }finally{clear(h,ground);}
        close();h.succeed();
    }

    /** 0.4.826: a fall onto a dripstone spike is a fall too, and twice as deadly as one onto flat ground: caught as any other. */
    @GameTest(template="empty",batch="tether_a_fall_onto_a_spike_is_caught",timeoutTicks=200)
    public static void aFallOntoASpikeIsCaught(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(3,1,1));var under=ground.east(3);var spike=under.above();var l=h.getLevel();var p=clipped(f,"tether_spike",ground);
        try{
            l.setBlockAndUpdate(under,Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(spike,Blocks.POINTED_DRIPSTONE.defaultBlockState());
            stand(p,spike,false);var s=l.getBlockState(spike);s.getBlock().fallOn(l,s,spike,p,12);
            h.assertTrue(p.isAlive()&&p.getHealth()==p.getMaxHealth(),"twelve blocks onto a spike: alive and unhurt: "+p.getHealth());
            h.assertTrue(p.position().distanceTo(Vec3.atBottomCenterOf(ground.above()))<.01,"standing on the block they last stood on: "+p.position());
            h.assertTrue(TetherClip.spentToday(p),"the day's save spent");
        }finally{clear(h,spike,under,ground);}
        close();h.succeed();
    }
    @AfterBatch(batch="tether_a_fall_onto_a_spike_is_caught") public static void spikeDone(ServerLevel l){close();}

    /** 0.4.781: an ordinary drop hurts as it would, and spends nothing. */
    @GameTest(template="empty",batch="tether_a_fall_that_would_not_kill_is_not_caught",timeoutTicks=200)
    public static void aFallThatWouldNotKillIsNotCaught(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));var p=clipped(f,"tether_drop",ground);
        try{p.hurt(p.damageSources().fall(),4);h.assertTrue(p.getHealth()<p.getMaxHealth(),"hurt as a drop hurts: "+p.getHealth());h.assertFalse(TetherClip.spentToday(p),"nothing spent");}
        finally{clear(h,ground);}
        close();h.succeed();
    }

    /** 0.4.781: once a House day: a second lethal fall the same day is not caught; the next day's is. */
    @GameTest(template="empty",batch="tether_once_a_house_day",timeoutTicks=200)
    public static void onceAHouseDay(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));var p=clipped(f,"tether_daily",ground);
        try{
            h.assertTrue(caught(p,40),"the first is caught");
            h.assertFalse(caught(p,40),"a second the same day is not");
            var o=p.server.overworld();o.setDayTime(o.getDayTime()+24000);
            h.assertFalse(TetherClip.spentToday(p),"the next day, wound again");
            h.assertTrue(caught(p,40),"and the next day's is caught");
        }finally{clear(h,ground);}
        close();h.succeed();
    }

    /** 0.4.781: only the owner carrying their own clip is caught: not with another's clip, not with none, not in creative. */
    @GameTest(template="empty",batch="tether_only_the_owner_carrying_it_is_caught",timeoutTicks=200)
    public static void onlyTheOwnerCarryingItIsCaught(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));
        try{
            var other=NativeTestPlayers.survival(h,"tether_lender");f.players.add(other);
            var borrower=NativeTestPlayers.survival(h,"tether_borrower");f.players.add(borrower);vulnerable(borrower);
            borrower.getInventory().add(LiteraryVignettes.mark(other,P,"Clip",new ItemStack(TetherRegistry.CLIP.get())));
            h.assertFalse(caught(borrower,40),"another's clip does nothing");
            var bare=NativeTestPlayers.survival(h,"tether_bare");f.players.add(bare);vulnerable(bare);
            h.assertFalse(caught(bare,40),"no clip, nothing");
            var maker=clipped(f,"tether_maker",ground);maker.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            h.assertFalse(caught(maker,40)||TetherClip.spentToday(maker),"never in creative");
            var owner=clipped(f,"tether_owner",ground);h.assertTrue(caught(owner,40),"the owner, carrying it, is caught");
        }finally{clear(h,ground);}
        close();h.succeed();
    }

    /** 0.4.781: farther than 64 blocks from the last solid block, the reader is set down on the first ground below them in their own column. */
    @GameTest(template="empty",batch="tether_far_from_the_last_block_they_are_set_down_below",timeoutTicks=400)
    public static void farFromTheLastBlockTheyAreSetDownBelow(GameTestHelper h){
        var f=fixture(h);var far=h.absolutePos(new BlockPos(3,1,1)).east(TetherClip.REACH+6);var near=h.absolutePos(new BlockPos(3,1,1));
        try{
            var p=clipped(f,"tether_glide",far);h.getLevel().setBlockAndUpdate(near,Blocks.STONE.defaultBlockState());
            stand(p,near.above(11),false);p.hurt(p.damageSources().fall(),40);
            var l=h.getLevel();var feet=BlockPos.containing(p.position());
            h.assertTrue(p.isAlive()&&feet.equals(near.above()),"set down in their own column, on the first ground below them, not far back: "+p.position()+" for "+near);
            h.assertTrue(l.getBlockState(feet.below()).isFaceSturdy(l,feet.below(),net.minecraft.core.Direction.UP)&&l.getBlockState(feet).getCollisionShape(l,feet).isEmpty(),"standing on solid ground: "+l.getBlockState(feet.below())+" under, "+l.getBlockState(feet)+" at their feet");
        }finally{clear(h,far,near);}
        close();h.succeed();
    }

    /** 0.4.781: below the world's floor, the line takes the reader back to their last solid block wherever it is, another dimension too;
     * with none, to where they would wake. */
    @GameTest(template="empty",batch="tether_below_the_floor_the_line_takes_them_back",timeoutTicks=400)
    public static void belowTheFloorTheLineTakesThemBackWherever(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};var hall=f.origin.above();var l=h.getLevel();
        var under=h.absolutePos(new BlockPos(1,1,1)).atY(l.getMinBuildHeight()-6);
        h.startSequence()
            .thenExecute(()->{f.in.setBlockAndUpdate(hall,Blocks.STONE.defaultBlockState());
                p[0]=clipped(f,"tether_void",h.absolutePos(new BlockPos(1,1,1)));TetherClip.forget(p[0]);
                p[0].teleportTo(f.in,hall.getX()+.5,hall.getY()+1,hall.getZ()+.5,0,0);p[0].setOnGround(true);TetherClip.track(p[0]);
                h.assertTrue(TetherClip.stood(p[0])!=null&&TetherClip.stood(p[0]).level().equals(f.in.dimension()),"their last block is in the halls: "+TetherClip.stood(p[0]));
                stand(p[0],l,under,false);
                p[1]=clipped(f,"tether_void_bare",h.absolutePos(new BlockPos(3,1,1)));TetherClip.forget(p[1]);stand(p[1],l,under.east(2),false);})
            .thenIdle(2)
            .thenExecute(()->{
                h.assertTrue(p[0].level()==f.in&&p[0].position().distanceTo(Vec3.atBottomCenterOf(hall.above()))<.01,"back on their last block in the halls: "+p[0].level().dimension().location()+" "+p[0].position());
                h.assertTrue(TetherClip.spentToday(p[0])&&p[0].isAlive(),"saved, and the day spent");
                var o=p[1].server.overworld();var spawn=o.getSharedSpawnPos();int radius=o.getGameRules().getInt(net.minecraft.world.level.GameRules.RULE_SPAWN_RADIUS)+1;
                h.assertTrue(p[1].level()==o&&p[1].getY()>l.getMinBuildHeight()&&Math.abs(p[1].getX()-spawn.getX())<=radius&&Math.abs(p[1].getZ()-spawn.getZ())<=radius,"with none, where they would wake, within the spawn's reach: "+p[1].position()+" for "+spawn+" and "+radius);
                clear(h,h.absolutePos(new BlockPos(1,1,1)),h.absolutePos(new BlockPos(3,1,1)));f.in.setBlockAndUpdate(hall,Blocks.AIR.defaultBlockState());})
            .thenSucceed();
    }

    /** 0.4.781: a reader with both the clip and the Strip: the clip catches the fall, and the Strip's day is left for another death. */
    @GameTest(template="empty",batch="tether_the_clip_catches_before_the_strip",timeoutTicks=200)
    public static void theClipCatchesBeforeTheStrip(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));var p=clipped(f,"tether_strip",ground);
        try{
            p.getInventory().add(LiteraryVignettes.mark(p,LabyrinthPlace.THE_LIST,"Strip",Keepsakes.named(Items.STRING,"A strip of the feed sack")));
            stand(p,ground.above(11),false);p.hurt(p.damageSources().fall(),40);
            h.assertTrue(TetherClip.spentToday(p)&&p.getHealth()==p.getMaxHealth(),"the clip caught it: "+p.getHealth());
            h.assertFalse(Keepsakes.record(p).contains("StripDay"),"the Strip's day is left: "+Keepsakes.record(p));
        }finally{clear(h,ground);}
        close();h.succeed();
    }

    /** A reader in the halls with their own clip, hurtable: the move between dimensions acknowledged, as a client would. */
    private static ServerPlayer clippedInHalls(LiteraryTests.Fixture f,String name){
        var p=inHalls(f,name);p.hasChangedDimension();vulnerable(p);p.getInventory().add(LiteraryVignettes.mark(p,P,"Clip",new ItemStack(TetherRegistry.CLIP.get())));return p;
    }

    /** 0.4.781: in the halls, a fall that would kill is caught and the House takes the reader back to the last door they came through. */
    @GameTest(template="empty",batch="tether_in_the_halls_the_house_returns_them",timeoutTicks=400)
    public static void inTheHallsTheHouseReturnsThemToTheirDoor(GameTestHelper h){
        var f=fixture(h);var p=clippedInHalls(f,"tether_well");
        f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,Vec3.atBottomCenterOf(f.origin.offset(8,0,0)),0F,true));
        p.hurt(p.damageSources().fall(),40);
        h.assertTrue(p.isAlive()&&p.getHealth()==p.getMaxHealth(),"alive and unhurt: "+p.getHealth());
        h.assertTrue(LabyrinthDoors.isBusy(p),"the House is taking them back to their door");
        h.assertTrue(TetherClip.spentToday(p),"the day's save spent");
        close();h.succeed();
    }

    /** 0.4.781: one save a day, inside and outside alike: a save out in the world spends the one in the halls. */
    @GameTest(template="empty",batch="tether_one_day_for_both",timeoutTicks=200)
    public static void oneDayForBoth(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));var p=clipped(f,"tether_both",ground);
        try{
            h.assertTrue(caught(p,40),"caught out in the world");
            p.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);
            h.assertTrue(TetherClip.acts(p)&&!caught(p,40),"in the halls the same day, not caught");
        }finally{clear(h,ground);}
        close();h.succeed();
    }

    /** 0.4.781: in the halls with no way back, the fall is still caught: the reader stays where they landed, unhurt, and the day is spent. */
    @GameTest(template="empty",batch="tether_with_no_way_back_they_stay",timeoutTicks=200)
    public static void withNoWayBackTheyStayWhereTheyFell(GameTestHelper h){
        var f=fixture(h);var p=clippedInHalls(f,"tether_nowhere");var at=p.position();
        p.hurt(p.damageSources().fall(),40);
        h.assertTrue(p.isAlive()&&p.getHealth()==p.getMaxHealth(),"alive and unhurt: "+p.getHealth());
        h.assertTrue(p.level()==f.in&&p.position().distanceTo(at)<.01&&!LabyrinthDoors.isBusy(p),"where they landed: "+p.level().dimension().location()+" "+p.position());
        h.assertTrue(TetherClip.spentToday(p),"the day's save spent");
        close();h.succeed();
    }

    /** 0.4.826: the same in a House whose first hall stands, as it does in every world where the clip has been given: a reader who falls in the manor has come through no door, and was taken into the labyrinth's first hall. */
    @GameTest(template="empty",batch="tether_with_no_way_back_they_are_not_taken_to_the_halls",timeoutTicks=200)
    public static void withNoWayBackTheyAreNotTakenToTheFirstHall(GameTestHelper h){
        var f=fixture(h);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.JUNCTION,f.base(LabyrinthPlace.JUNCTION));
        var p=clippedInHalls(f,"tether_manor");var at=p.position();
        h.assertTrue(f.data().door(LabyrinthPlace.JUNCTION.entryDoorId())!=null&&f.data().peekReturn(p.getUUID())==null,"the first hall has its door, and this reader has come through none");
        p.hurt(p.damageSources().fall(),40);
        h.assertTrue(p.isAlive()&&p.getHealth()==p.getMaxHealth()&&TetherClip.spentToday(p),"caught: "+p.getHealth());
        h.assertTrue(p.level()==f.in&&p.position().distanceTo(at)<.01&&!LabyrinthDoors.isBusy(p),"and left where they landed: "+p.level().dimension().location()+" "+p.position()+", being taken somewhere: "+LabyrinthDoors.isBusy(p));
        close();h.succeed();
    }
    @AfterBatch(batch="tether_with_no_way_back_they_are_not_taken_to_the_halls") public static void manorDone(ServerLevel l){close();}

    /** 0.4.781: what the reader's own client is told of a save crosses whole. */
    @GameTest(template="empty",batch="tether_the_save_payload_round_trips",timeoutTicks=200)
    public static void theSavePayloadRoundTrips(GameTestHelper h){
        var codec=io.github.knaitoe.theoldesthouse.network.TetherClipPayload.STREAM_CODEC;var buf=io.netty.buffer.Unpooled.buffer();
        try{for(boolean taut:new boolean[]{true,false})for(boolean blink:new boolean[]{true,false}){
            var x=new io.github.knaitoe.theoldesthouse.network.TetherClipPayload(taut,blink);codec.encode(buf,x);
            h.assertTrue(codec.decode(buf).equals(x),"a save crosses whole: "+x);}}
        finally{buf.release();}
        h.succeed();
    }

    /** 0.4.781: about one save in four outside leaves the line taut. */
    @GameTest(template="empty",batch="tether_about_one_save_in_four_leaves_the_line_taut",timeoutTicks=200)
    public static void aboutOneSaveInFourLeavesTheLineTaut(GameTestHelper h){
        var r=RandomSource.create(5);int n=0;for(int i=0;i<400;i++)if(TetherClip.taut(r))n++;
        h.assertTrue(n>=70&&n<=130,"about one in four of 400: "+n);
        h.succeed();
    }

    /** 0.4.781: the owner's clip in their inventory shows the day's save: spent after one, wound again the next day. A clip of theirs
     * in another player's inventory keeps its look. */
    @GameTest(template="empty",batch="tether_the_clip_shows_todays_save",timeoutTicks=200)
    public static void theClipShowsTodaysSave(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));var p=clipped(f,"tether_look",ground);
        var other=NativeTestPlayers.survival(h,"tether_holder");f.players.add(other);
        try{
            var own=clipOf(p);look(own,p);h.assertFalse(TetherClipItem.spent(own),"wound before a save");
            h.assertTrue(caught(p,40),"saved");look(own,p);h.assertTrue(TetherClipItem.spent(own),"spent after the save");
            var o=p.server.overworld();o.setDayTime(o.getDayTime()+24000);
            look(own,p);h.assertFalse(TetherClipItem.spent(own),"wound again the next day");
            var theirs=LiteraryVignettes.mark(p,P,"Clip",new ItemStack(TetherRegistry.CLIP.get()));TetherClipItem.spend(theirs,true);other.getInventory().add(theirs);
            var held=clipOf(other);look(held,other);h.assertTrue(TetherClipItem.spent(held),"one in another's inventory keeps its look");
        }finally{clear(h,ground);}
        close();h.succeed();
    }
    private static ItemStack clipOf(ServerPlayer p){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(TetherRegistry.CLIP.get()))return inv.getItem(i);
        throw new IllegalStateException("no clip");
    }
    /** The stack's tick in a player's inventory, on a tick when the once-a-second look is taken. */
    private static void look(ItemStack s,ServerPlayer p){p.tickCount=40;s.inventoryTick(p.level(),p,0,false);}

    /** 0.4.781: the blink comes in over 4 ticks, holds for 6 and goes over 10; the taut line runs 12 blocks the way the reader faces,
     * raised to 50 degrees. */
    @GameTest(template="empty",batch="tether_the_blink_and_the_taut_line_have_their_shape",timeoutTicks=200)
    public static void theBlinkAndTheTautLineHaveTheirShape(GameTestHelper h){
        h.assertTrue(TetherClip.blink(-1)==0&&TetherClip.blink(0)==0&&Math.abs(TetherClip.blink(2)-.5F)<1e-4,"in over 4 ticks: "+TetherClip.blink(2));
        h.assertTrue(TetherClip.blink(4)==1&&TetherClip.blink(9.9F)==1,"held for 6");
        h.assertTrue(Math.abs(TetherClip.blink(15)-.5F)<1e-4&&TetherClip.blink(20)==0&&TetherClip.blink(30)==0,"out over 10: "+TetherClip.blink(15));
        for(float yaw:new float[]{0,90,-135,200}){
            var v=TetherClip.tautLine(yaw);var facing=Vec3.directionFromRotation(0,yaw);
            h.assertTrue(Math.abs(v.length()-12)<1e-6,"12 blocks: "+v);
            double rise=Math.toDegrees(Math.asin(v.y/v.length()));h.assertTrue(Math.abs(rise-50)<1e-6,"raised to 50 degrees: "+rise);
            var flat=new Vec3(v.x,0,v.z).normalize();h.assertTrue(flat.distanceTo(facing)<1e-3,"the way they face: "+flat+" against "+facing);
        }
        h.succeed();
    }

    /** 0.4.781: the breathing inside the helmet stops when the reader dies, on any beat. */
    @GameTest(template="empty",batch="tether_the_breath_stops_when_the_reader_dies",timeoutTicks=200)
    public static void theBreathStopsWhenTheReaderDies(GameTestHelper h){
        h.assertTrue(TetherReel.breathing(true,false,0,-1)==TetherReel.Breath.STEADY,"steady before the walk");
        h.assertTrue(TetherReel.breathing(true,true,3,-1)==TetherReel.Breath.QUICK,"quick at the second tether");
        for(int beat=0;beat<=4;beat++)for(boolean committed:new boolean[]{false,true})
            h.assertTrue(TetherReel.breathing(false,committed,beat,beat==4?10:-1)==TetherReel.Breath.NONE,"none once they are dead: beat "+beat+", committed "+committed);
        h.succeed();
    }

    /** 0.4.781: a committed reader half way along the hull who logs out and comes back stands where they were, on beat two and
     * committed, in the suit's weight and held by the line; their client is told their state again on their first tick back. */
    @GameTest(template="empty",batch="tether_logging_out_on_the_hull_keeps_their_place",timeoutTicks=4000)
    public static void loggingOutOnTheHullKeepsTheirPlace(GameTestHelper h){awayAndBack(h,"tether_away",-70,2);}

    /** 0.4.781: the same on the second tether's beat, beside the second clip. */
    @GameTest(template="empty",batch="tether_logging_out_at_the_second_clip_keeps_their_place",timeoutTicks=4000)
    public static void loggingOutAtTheSecondClipKeepsTheirPlace(GameTestHelper h){awayAndBack(h,"tether_away_clip",-132.5,3);}

    private static void awayAndBack(GameTestHelper h,String name,double z,int beat){
        var f=fixture(h);ServerPlayer[] p={null};UUID[] id={null};Vec3[] was={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player(name,P);id[0]=p[0].getUUID();commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->f.at(p[0],P,.5,0,z)).thenIdle(2)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==beat,"on beat "+beat+" before they go");was[0]=p[0].position();
                // Leaving the player list is the logout: it posts the one PlayerLoggedOutEvent a real disconnect does.
                f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);})
            .thenIdle(20)
            .thenExecute(()->{var q=NativeTestPlayers.survival(h,name,id[0]);f.players.add(q);q.connection.resetPosition();p[0]=q;NativeTestPlayers.flush(q);
                h.assertTrue(told(q)==null,"nothing of Tether told their client before their first tick back");
                h.assertTrue(q.level()==f.level(P)&&q.position().distanceTo(was[0])<.5,"where they were: "+q.level().dimension().location()+" "+q.position()+" against "+was[0]);
                h.assertTrue(Tether.beat(q)==beat&&f.own(q,P).getBoolean("Committed"),"on beat "+beat+", committed");})
            .thenIdle(2)
            .thenExecute(()->{var q=p[0];NativeTestPlayers.flush(q);var t=told(q);
                h.assertTrue(t!=null&&t.beat()==beat&&t.committed(),"their client is told their state again: "+t);
                h.assertTrue(suited(q),"the suit's weight on them");f.at(q,P,8.5,0,z);})
            .thenWaitUntil(()->{var r=rel(f,p[0]);h.assertTrue(Math.hypot(r.x-.5,r.y)<=Tether.REACH+.5,"the line holds them: "+r);}));
    }
    /** The last Tether state sent to the player's client since the last look; null when none was. */
    private static @javax.annotation.Nullable io.github.knaitoe.theoldesthouse.network.TetherPayload told(ServerPlayer p){
        io.github.knaitoe.theoldesthouse.network.TetherPayload last=null;for(var packet:NativeTestPlayers.packets(p))last=told(packet,last);return last;
    }
    private static io.github.knaitoe.theoldesthouse.network.TetherPayload told(net.minecraft.network.protocol.Packet<?> packet,io.github.knaitoe.theoldesthouse.network.TetherPayload last){
        if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket custom&&custom.payload() instanceof io.github.knaitoe.theoldesthouse.network.TetherPayload t)return t;
        if(packet instanceof net.minecraft.network.protocol.BundlePacket<?> bundle)for(var child:bundle.subPackets())last=told(child,last);
        return last;
    }

    /** 0.4.781 (final review): with no last block within reach, the ground below is found down from where the reader is, never at the
     * top of their column: in the Nether that would be the roof. */
    @GameTest(template="empty",batch="tether_under_a_ceiling_they_are_not_set_on_the_roof",timeoutTicks=200)
    public static void underACeilingTheyAreNotSetOnTheRoof(GameTestHelper h){
        var f=fixture(h);var nether=h.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);var floor=new BlockPos(8,40,8);
        var placed=new ArrayList<BlockPos>();var stone=h.absolutePos(new BlockPos(1,1,1));
        try{
            for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){var b=floor.offset(dx,0,dz);nether.setBlockAndUpdate(b,Blocks.STONE.defaultBlockState());placed.add(b);
                for(int y=1;y<=3;y++){nether.setBlockAndUpdate(b.above(y),Blocks.AIR.defaultBlockState());placed.add(b.above(y));}}
            var p=clipped(f,"tether_nether",stone);TetherClip.forget(p);
            p.teleportTo(nether,floor.getX()+.5,floor.getY()+1,floor.getZ()+.5,0,0);p.hasChangedDimension();p.setOnGround(true);
            h.assertTrue(caught(p,40),"caught");
            h.assertTrue(p.level()==nether&&BlockPos.containing(p.position()).equals(floor.above()),"set down where they fell, not on the roof: "+p.level().dimension().location()+" "+p.position());
        }finally{for(var b:placed)nether.setBlockAndUpdate(b,Blocks.AIR.defaultBlockState());clear(h,stone);}
        close();h.succeed();
    }

    /** 0.4.781 (final review): a last block that is gone, or has no room over it now, is passed over: the reader is not set back over the
     * hole they dug, or into a block. */
    @GameTest(template="empty",batch="tether_a_last_block_gone_or_covered_is_passed_over",timeoutTicks=200)
    public static void aLastBlockGoneOrCoveredIsPassedOver(GameTestHelper h){
        var f=fixture(h);var l=h.getLevel();
        var ledge=h.absolutePos(new BlockPos(3,12,1));var floor=h.absolutePos(new BlockPos(3,1,1));
        var covered=h.absolutePos(new BlockPos(6,12,1));var floor2=h.absolutePos(new BlockPos(6,1,1));
        try{
            var p=clipped(f,"tether_dug",ledge);l.setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(ledge,Blocks.AIR.defaultBlockState());stand(p,floor.above(),true);p.fallDistance=11;
            h.assertTrue(caught(p,40),"the one who dug out their own block is caught");
            h.assertTrue(BlockPos.containing(p.position()).equals(floor.above()),"not set back over the hole: "+p.position()+" for "+floor.above());
            var q=clipped(f,"tether_covered",covered);l.setBlockAndUpdate(floor2,Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(covered.above(),Blocks.STONE.defaultBlockState());stand(q,floor2.above(),true);q.fallDistance=11;
            h.assertTrue(caught(q,40),"the one whose block was built over is caught");
            h.assertTrue(BlockPos.containing(q.position()).equals(floor2.above()),"not set down into a block: "+q.position()+" for "+floor2.above());
        }finally{clear(h,ledge,floor,covered,covered.above(),floor2);}
        close();h.succeed();
    }

    /** 0.4.781 (final review): an ender pearl's landing hurts as a fall does, but it is a throw, not a fall: the clip leaves it alone
     * and spends nothing, so a reader pearling away at low health is not pulled back to where they threw from. */
    @GameTest(template="empty",batch="tether_an_ender_pearls_landing_is_not_a_fall",timeoutTicks=200)
    public static void anEnderPearlsLandingIsNotAFall(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));ServerPlayer[] p={null};
        h.startSequence()
            .thenExecute(()->{p[0]=clipped(f,"tether_pearl",ground);var at=p[0].position();
                var pearl=new net.minecraft.world.entity.projectile.ThrownEnderpearl(h.getLevel(),p[0]);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl(p[0],at.x,at.y,at.z,pearl,5,
                    new net.minecraft.world.phys.BlockHitResult(at,net.minecraft.core.Direction.UP,ground,false)));
                h.assertFalse(caught(p[0],40),"a pearl's landing is not caught");h.assertFalse(TetherClip.spentToday(p[0]),"and spends nothing");})
            .thenIdle(1)
            .thenExecute(()->{h.assertTrue(caught(p[0],40),"a fall after it is caught");clear(h,ground);})
            .thenSucceed();
    }

    /** 0.4.781 (final review): golden hearts are counted: a fall they would see the reader through is not caught. */
    @GameTest(template="empty",batch="tether_golden_hearts_are_counted",timeoutTicks=200)
    public static void goldenHeartsAreCounted(GameTestHelper h){
        var f=fixture(h);var ground=h.absolutePos(new BlockPos(1,1,1));var p=clipped(f,"tether_hearts",ground);
        try{
            p.setHealth(p.getMaxHealth());p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION,600,1));
            h.assertTrue(p.getAbsorptionAmount()>=8,"golden hearts: "+p.getAbsorptionAmount());
            h.assertFalse(caught(p,p.getMaxHealth()+4),"a fall their golden hearts would see them through is not caught");
            h.assertFalse(TetherClip.spentToday(p),"and spends nothing");
            h.assertTrue(caught(p,p.getMaxHealth()+p.getAbsorptionAmount()),"one that takes them all is");
        }finally{clear(h,ground);}
        close();h.succeed();
    }

    private static net.minecraft.resources.ResourceLocation id(String space,String path){return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(space,path);}

    /** A mock player is never ticked, so the game's grace after joining never runs out: clear it, as the game would have by now. */
    private static void vulnerable(ServerPlayer p){
        try{var f=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");f.setAccessible(true);f.setInt(p,0);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("the joining grace could not be cleared",e);}
    }

    /** 0.4.782: the writing proof writes a specimen of every story's papers; Tether has its checklist and no account to ask for. */
    @GameTest(template="empty",batch="tether_writing_specimens_skip_the_missing_account",timeoutTicks=100)
    public static void theWritingSpecimensHaveTethersChecklistAndNoAccount(GameTestHelper h){
        var all=LiteraryTexts.specimens();
        h.assertTrue(!all.isEmpty(),"the specimens are written");
        h.assertTrue(all.stream().anyMatch(x->ItemStack.isSameItemSameComponents(x,TetherTexts.source())),"Tether's checklist is among them");
        h.succeed();
    }

    /** Each reader runs Tether alone in their own copy, so its door is one friends are told is for one, not one they are led through. */
    @GameTest(template="empty",batch="tether_a_door_for_one",timeoutTicks=200)
    public static void aDoorForOneIsNotFollowed(GameTestHelper h){
        h.assertTrue(SharedVignettes.privateScene(P)&&!SharedVignettes.followable(P),"a door for one: friends at it are told so, not led in");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        h.assertFalse(GroupCrossings.canJoin(d,id,P,null),"a friend cannot follow a reader into their station");
        h.assertTrue(SharedVignettes.followable(LabyrinthPlace.STARWARD),"the course after it stays shared");
        h.succeed();
    }

    /** The miniatures of the station and of the course name no color. */
    @GameTest(template="empty",batch="tether_the_miniature_names_no_color",timeoutTicks=200)
    public static void theMiniatureNamesNoColor(GameTestHelper h){
        for(var place:List.of(P,LabyrinthPlace.STARWARD)){var words=MiniatureNotes.flavour(place).toLowerCase(Locale.ROOT).split("[^a-z]+");
            for(var w:words)h.assertFalse(Set.of("black","white","red","blue","green","yellow","gray","grey","silver","gold","orange","purple","brown","pink").contains(w),place.id()+"'s miniature names a color: "+w);}
        h.assertTrue(MiniatureNotes.flavour(P).contains("thimble"),"still the tin can the size of a thimble");
        h.succeed();
    }

    /** The far end of the walk: a node behind the bulkhead, so nothing seen from the drift is a wall standing alone; the hull framed on
     * both edges, single plates down its middle; one clip by the far hatch, on the west rail, and the east rail plain beside it. */
    @GameTest(template="empty",batch="tether_the_far_end_is_framed_and_closed",timeoutTicks=4000)
    public static void theFarEndIsFramedAndClosed(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var l=f.level(P);var b=f.base(P);var station=TetherRegistry.STATION.get();int bz=TetherSite.FAR_HATCH.getZ();
            for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++)for(int z=TetherSite.NODE_NORTH;z<bz;z++){
                boolean shell=x==-2||x==2||y==-1||y==3||z==TetherSite.NODE_NORTH;var st=l.getBlockState(b.offset(x,y,z));
                h.assertTrue(shell?st.is(station):st.isAir(),"the node behind the bulkhead at "+x+","+y+","+z+": "+st);}
            h.assertTrue(l.getBlockState(b.offset(0,0,bz)).getBlock() instanceof DoorBlock,"the far hatch still in the bulkhead");
            for(int z:new int[]{TetherSite.HULL_SOUTH,-75,TetherSite.HULL_NORTH}){
                h.assertTrue(TetherSite.frame(z)>0?l.getBlockState(b.offset(0,-1,z)).is(TetherRegistry.material("frame_"+TetherSite.frame(z))):l.getBlockState(b.offset(0,-1,z)).getValue(TetherBlock.PIECE)==TetherBlock.Piece.WHOLE,"single plates down the middle at z "+z);
                for(int x:new int[]{-2,1}){var piece=l.getBlockState(b.offset(x,-1,z)).getValue(TetherBlock.PIECE);h.assertTrue(piece==TetherBlock.Piece.UPPER_LEFT||piece==TetherBlock.Piece.LOWER_LEFT,"a left-hand piece at "+x+","+z+": "+piece);}
                for(int x:new int[]{-1,2}){var piece=l.getBlockState(b.offset(x,-1,z)).getValue(TetherBlock.PIECE);h.assertTrue(piece==TetherBlock.Piece.UPPER_RIGHT||piece==TetherBlock.Piece.LOWER_RIGHT,"a right-hand piece, so the edge is framed, at "+x+","+z+": "+piece);}
            }
            h.assertTrue(kind(f,TetherSite.SECOND_CLIP,TetherBlock.Kind.CLIP)&&kind(f,TetherSite.RAIL_EAST_X,0,TetherSite.SECOND_CLIP.getZ(),TetherBlock.Kind.RAIL),"one clip by the far hatch, the east rail plain beside it");
        });
    }

    /** The second tether's beat is not over in a click: a hand on the line waits, and says so, until the reader has looked out along it
     * to the door-shaped gap for a second; then it takes the line. Coming to the far hatch does not tell them to take hold. */
    @GameTest(template="empty",batch="tether_the_line_waits_for_a_look",timeoutTicks=4000)
    public static void theLineWaitsUntilTheReaderLooksOut(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        h.assertFalse(TetherTexts.FAR_HATCH.toLowerCase(Locale.ROOT).contains("take hold"),"the far hatch's line unsettles rather than instructs");
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_look",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->{f.at(p[0],P,.5,0,-132.5);p[0].setYRot(180);p[0].setXRot(0);}).thenIdle(Tether.GAZE_TICKS+4)
            .thenExecute(()->{h.assertTrue(Tether.beat(p[0])==3&&!Tether.looksAtGap(p[0]),"by the far hatch, looking along the hull");
                NativeTestPlayers.messages(p[0]);
                h.assertTrue(useClip(f,p[0])&&Tether.beat(p[0])==3&&!f.own(p[0],P).contains("ReelAt"),"a hand on the line before a look: answered, and nothing begins");
                NativeTestPlayers.flush(p[0]);var told=NativeTestPlayers.messages(p[0]);h.assertTrue(told.contains(TetherTexts.LOOK),"told to look where it goes: "+told);
                lookOut(p[0]);h.assertTrue(Tether.looksAtGap(p[0]),"now facing the gap");})
            .thenIdle(Tether.GAZE_TICKS/2).thenExecute(()->h.assertFalse(useClip(f,p[0])&&Tether.beat(p[0])==4,"half a look is not enough"))
            .thenIdle(Tether.GAZE_TICKS).thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("SawGap"),"the gap has been seen");
                h.assertTrue(useClip(f,p[0])&&Tether.beat(p[0])==4,"and now the line is taken");}));
    }

    /** The checklist's checks are done by hand in the airlock: a second hand on the ring tugs the line, a hand on a hatch's seal finds it
     * holding. Neither changes anything. */
    @GameTest(template="empty",batch="tether_the_checklist_is_done_by_hand",timeoutTicks=4000)
    public static void theChecklistsChecksAreAnswered(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_checks",P);commit(f,p[0]);var b=f.base(P);var l=f.level(P);
            var ring=b.offset(TetherSite.AIRLOCK_CLIP);NativeTestPlayers.messages(p[0]);long open=f.own(p[0],P).getLong("OpenAt");
            h.assertTrue(Tether.use(p[0],ring,l.getBlockState(ring))&&f.own(p[0],P).getLong("OpenAt")==open,"a tug on the line");
            NativeTestPlayers.flush(p[0]);var told=NativeTestPlayers.messages(p[0]);h.assertTrue(told.contains(TetherTexts.TUG),"it holds: "+told);
            for(var hatch:List.of(TetherSite.INNER_HATCH,TetherSite.OUTER_HATCH.above())){var at=b.offset(hatch);
                h.assertTrue(Tether.use(p[0],at,l.getBlockState(at)),"a hand on the seal at "+hatch.toShortString());
                NativeTestPlayers.flush(p[0]);told=NativeTestPlayers.messages(p[0]);h.assertTrue(told.contains(TetherTexts.SEAL),"the seal holds: "+told);}
            var r=rel(f,p[0]);h.assertTrue(Tether.beat(p[0])==2&&f.own(p[0],P).getBoolean("Clipped")&&r.z<=TetherSite.CHAMBER_SOUTH+1&&r.z>TetherSite.CHAMBER_NORTH,"still in the airlock, on the walk's beat, clipped on: "+r);}));
    }

    /** Half way along the hull something small comes loose and drifts off, out of reach, once. */
    @GameTest(template="empty",batch="tether_something_comes_loose_half_way",timeoutTicks=4000)
    public static void somethingComesLooseHalfWay(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        java.util.function.Supplier<List<ItemEntity>> loose=()->f.level(P).getEntitiesOfClass(ItemEntity.class,box(f),e->e.getItem().is(Items.IRON_NUGGET));
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("tether_washer",P);commit(f,p[0]);}).thenIdle(Tether.OUTER_OPENS+2)
            .thenExecute(()->{f.at(p[0],P,.5,0,-40);}).thenIdle(2)
            .thenExecute(()->{h.assertTrue(loose.get().isEmpty(),"nothing comes loose before half way");f.at(p[0],P,.5,0,TetherSite.WASHER_Z-2);}).thenIdle(2)
            .thenExecute(()->{var l=loose.get();h.assertTrue(l.size()==1&&l.get(0).isNoGravity()&&l.get(0).hasPickUpDelay(),"something drifts off the hull, out of reach: "+l);
                h.assertTrue(f.own(p[0],P).getBoolean("Washer"),"once");f.at(p[0],P,.5,0,-100);}).thenIdle(2)
            .thenExecute(()->{var l=loose.get();h.assertTrue(l.size()==1,"only once: "+l.size());l.forEach(ItemEntity::discard);}));
    }

    /** The growl plays on the breathing's slider, so a reader who has turned hostile creatures down still hears the vignette's one sound. */
    @GameTest(template="empty",batch="tether_the_growl_follows_the_breath",timeoutTicks=200)
    public static void theGrowlFollowsTheBreathsSlider(GameTestHelper h){
        h.assertTrue(TetherSound.SOURCE==net.minecraft.sounds.SoundSource.PLAYERS,"the growl and the breathing on the players' slider: "+TetherSound.SOURCE);
        h.succeed();
    }

    /** 0.4.813: the station in its own parts: its own hatches at both ends, the hull worn, varied and numbered by frame, the module lived
     * in, the airlock kitted, and the outside a station's (truss, radiator, mast, node, solar wings), with no borrowed door left. */
    @GameTest(template="empty",batch="tether_the_station_is_its_own",timeoutTicks=4000)
    public static void theStationIsItsOwn(GameTestHelper h){
        var f=fixture(h);
        built(h,f,()->{
            var l=f.level(P);var b=f.base(P);
            var in=l.getBlockState(b.offset(0,0,1));var far=l.getBlockState(b.offset(TetherSite.FAR_HATCH));
            h.assertTrue(in.is(TetherRegistry.ENTRY_HATCH.get())&&!in.is(Blocks.SPRUCE_DOOR),"the House's door comes in through the station's own hatch: "+in);
            h.assertTrue(far.is(TetherRegistry.FAR_HATCH.get())&&!far.is(OnwardRegistry.SERVICE.get()),"the far hatch is the station's own, not the service door: "+far);
            h.assertTrue(l.getBlockState(b.offset(0,-1,-24)).is(TetherRegistry.material("frame_10"))&&l.getBlockState(b.offset(0,-1,TetherSite.HULL_NORTH)).is(TetherRegistry.material("frame_120")),"F 10 ten blocks out, F 120 at the far end");
            h.assertTrue(kind(f,0,-1,-25,TetherBlock.Kind.PLATE_TREAD)&&!kind(f,0,-1,-25,TetherBlock.Kind.PLATE),"the middle row worn by boots");
            var kinds=EnumSet.noneOf(TetherBlock.Kind.class);
            for(int z=TetherSite.HULL_SOUTH;z>=TetherSite.HULL_NORTH;z--)for(int x:new int[]{-2,1}){var st=l.getBlockState(b.offset(x,-1,z));h.assertTrue(st.equals(TetherSite.hull(x,z)),"the hull as laid at "+x+","+z);kinds.add(st.getValue(TetherBlock.KIND));}
            h.assertTrue(kinds.size()>=3&&kinds.contains(TetherBlock.Kind.PLATE_NO_STEP),"the hull's plates vary, with a stencil now and then: "+kinds);
            h.assertTrue(kind(f,3,0,-6,TetherBlock.Kind.RACK)&&kind(f,3,1,-6,TetherBlock.Kind.RACK_PATCH)&&kind(f,3,2,-6,TetherBlock.Kind.RACK_SCREEN),"the rack by rows");
            h.assertTrue(kind(f,-3,0,-5,TetherBlock.Kind.LOCKER)&&kind(f,3,1,-4,TetherBlock.Kind.GALLEY)&&kind(f,-1,0,1,TetherBlock.Kind.COLLAR_SIDE)&&kind(f,0,2,1,TetherBlock.Kind.COLLAR_TOP),"a locker, the galley and the door's collar");
            h.assertTrue(kind(f,-2,0,-1,TetherBlock.Kind.SLEEP_BAG)&&kind(f,-2,2,-1,TetherBlock.Kind.SLEEP_BAG_TOP)&&kind(f,2,1,-4,TetherBlock.Kind.LAPTOP)&&kind(f,1,-1,-6,TetherBlock.Kind.DECK_BAR),"someone lives here");
            h.assertTrue(kind(f,1,1,-12,TetherBlock.Kind.SUIT_HOOK)&&kind(f,-1,1,-10,TetherBlock.Kind.GAUGE),"the airlock's hooks and gauge");
            h.assertTrue(kind(f,0,-2,-74,TetherBlock.Kind.TRUSS)&&kind(f,-4,1,-4,TetherBlock.Kind.RADIATOR)&&kind(f,0,7,-5,TetherBlock.Kind.ANTENNA_TOP)&&kind(f,3,5,1,TetherBlock.Kind.NAV_LIGHT),"a station's outside");
            h.assertTrue(kind(f,-2,0,-138,TetherBlock.Kind.NODE)&&kind(f,0,3,TetherSite.NODE_NORTH,TetherBlock.Kind.NODE)&&kind(f,5,0,-138,TetherBlock.Kind.SOLAR)&&kind(f,-5,0,-138,TetherBlock.Kind.SOLAR),"the node in its blanket, its solar wings");
        });
    }
}
