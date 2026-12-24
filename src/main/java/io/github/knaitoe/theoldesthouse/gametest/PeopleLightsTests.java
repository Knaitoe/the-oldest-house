package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.EndingKeepsakePayload;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 0.4.817, After the People Lights Have Gone Off, the reader as Mark (docs/PEOPLE_LIGHTS_0_4_817.md), played with real readers: the
 * house built finished and unfinished for the prologue; the spare chair that rolls where its rider walks; the prologue's count of
 * seconds to the stair; the first pull heard at the desk; the night round, the bite and the blood gone by morning; the lip that hauls
 * a rider back; the window the crawl leaves by; the phone that sells; and two readers sharing one Mark.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class PeopleLightsTests {
    private PeopleLightsTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.PEOPLE_LIGHTS;
    private static LiteraryTests.Fixture active;
    static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);PeopleLights.clearAll();return active;}
    static void close(){if(active!=null){active.close();active=null;}PeopleLights.clearAll();}
    static void at(LiteraryTests.Fixture f,ServerPlayer p,double x,double y,double z,float yaw,float pitch){var b=f.base(P);p.teleportTo(f.level(P),b.getX()+x,b.getY()+y,b.getZ()+z,yaw,pitch);}
    static boolean click(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel){var own=f.own(p,P);boolean handled=PeopleLights.click(p,f.base(P),rel,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);return handled;}
    /** Picks a slot in whatever choice the reader has open. */
    private static void choose(GameTestHelper h,ServerPlayer p,int slot,String what){h.assertTrue(p.containerMenu instanceof LiteraryChoiceMenu,"a choice is open: "+what);p.containerMenu.clicked(slot,0,ClickType.PICKUP,p);}
    static String book(ServerPlayer p,String needle){for(var s:p.getInventory().items)if(s.is(Items.WRITTEN_BOOK)){var c=s.get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null){var all=String.join(" ",c.pages().stream().map(pg->pg.raw().getString()).toList());if(all.contains(needle))return all;}}return "";}
    static AABB lot(BlockPos b){return new AABB(b.getX()-17,b.getY()-4,b.getZ()-32,b.getX()+19,b.getY()+17,b.getZ()+2);}

    @GameTest(template="empty",batch="people_site",timeoutTicks=2400)
    public static void theHouseStandsFinishedAndCanBeUnfinishedAndFinishedAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_site",P);var b=f.base(P);var l=f.level(P);
        at(f,p,.5,0,2.5,180,0); // off the lot before the story's first tick, which would unfinish the house as built
        h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lot is resident"))
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(0,PeopleLightsSite.LOFT,-12)),PeopleLightsBlock.Kind.RAILING)&&l.getBlockState(b.offset(PeopleLightsSite.NEWEL)).getValue(PeopleLightsBlock.STAGE)==0&&!PeopleLightsSite.windowOpen(l,b)&&!PeopleLightsSite.checkThere(l,b),"built finished: tile, rail, finial, window shut, no check");
                PeopleLightsSite.unfinish(l,b);
                h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("sawdust")),"unfinished: sawdust");
                h.assertTrue(l.getBlockState(b.offset(3,PeopleLightsSite.LOFT,-12)).isAir(),"unfinished: no rail");
                h.assertTrue(l.getBlockState(b.offset(-3,1,-15)).is(PeopleLightsRegistry.material("plywood")),"unfinished: plywood");
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.BEDROOM_DOOR)).isAir(),"unfinished: no bedroom door");
                h.assertTrue(l.getBlockState(b.offset(1,1,-22)).isAir(),"unfinished: walless toilet");
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.NEWEL)).getValue(PeopleLightsBlock.STAGE)==1,"unfinished: the finial");
                h.assertTrue(PeopleLightsSite.bucketStage(l,b)==1,"unfinished: the bucket at the edge");
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.CUPS.get(0))).isAir(),"unfinished: the cups gone");
                h.assertTrue(PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)),PeopleLightsBlock.Kind.CAR_FRONT),"unfinished: the car");
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).getValue(PeopleLightsBlock.STAGE)==1,"unfinished: its lights on");
                PeopleLightsSite.bucket(l,b,1);h.assertTrue(PeopleLightsSite.bucketStage(l,b)==1&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.BUCKET_EDGE)),PeopleLightsBlock.Kind.BUCKET)&&l.getBlockState(b.offset(PeopleLightsSite.BUCKET_AT)).isAir(),"the bucket at the edge");
                PeopleLightsSite.finish(l,b);
                h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(0,PeopleLightsSite.LOFT,-12)),PeopleLightsBlock.Kind.RAILING)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CHAIR_BY_SOFA)),PeopleLightsBlock.Kind.CHAIR)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)),PeopleLightsBlock.Kind.CHAIR)&&PeopleLightsSite.bucketStage(l,b)==-1&&!l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).is(Blocks.BLACK_CONCRETE)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.PHONE_AT)),PeopleLightsBlock.Kind.PHONE),"finished again: two wheelchairs, no bucket, no car, the phone");
                h.assertTrue(PeopleLightsSite.floor(l,b,new Vec3(-.5,0,-15.5))==PeopleLightsSite.Floor.RUNNER,"the runner laid is the quiet stretch");PeopleLightsSite.runner(l,b,false);h.assertTrue(PeopleLightsSite.floor(l,b,new Vec3(-.5,0,-15.5))==PeopleLightsSite.Floor.WOOD,"rolled up, the hall is boards");PeopleLightsSite.runner(l,b,true);
                PeopleLightsSite.streak(l,b,PeopleLightsSite.STREAKS.get(0),0);PeopleLightsSite.streak(l,b,PeopleLightsSite.STREAKS.get(0),1);h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==1,"a streak, rubbed larger");
                PeopleLightsSite.clearStreaks(l,b);h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==-1,"gone by morning");
                PeopleLightsSite.window(l,b,true);h.assertTrue(PeopleLightsSite.windowOpen(l,b)&&l.getBlockState(b.offset(-8,0,-22)).isAir(),"the window opened onto the yard");
                PeopleLightsSite.truck(l,b,true);PeopleLightsSite.check(l,b,true);h.assertTrue(PeopleLightsSite.checkThere(l,b)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)),PeopleLightsBlock.Kind.TRUCK_FRONT),"Stan's truck and his check");
                PeopleLightsSite.reset(l,b);h.assertTrue(!PeopleLightsSite.checkThere(l,b)&&!PeopleLightsSite.windowOpen(l,b)&&l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).isAir(),"reset: finished, bare drive, no check");
                // The review of 0.4.817: the way out to the garage is open at every point; a reset puts away every chair the evening set out and shuts the front door.
                for(var w:PeopleLights.TO_GARAGE){var c=b.offset(BlockPos.containing(w));var s=l.getBlockState(c);var shape=s.getCollisionShape(l,c);h.assertTrue(shape.isEmpty()||s.getBlock() instanceof DoorBlock&&s.getValue(DoorBlock.OPEN)||shape.max(Direction.Axis.Y)<=.5,"the way to the garage is open at "+w+" (air, an open door or a step): "+s);}
                var stray=new BlockPos(0,PeopleLightsSite.STUDY,-14);PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,true);PeopleLightsSite.chair(l,b,stray,Direction.SOUTH,true);
                var front=b.offset(0,0,-4);l.setBlock(front,l.getBlockState(front).setValue(DoorBlock.OPEN,true),3);l.setBlock(front.above(),l.getBlockState(front.above()).setValue(DoorBlock.OPEN,true),3);
                PeopleLightsSite.reset(l,b);
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.BED_CHAIR)).isAir()&&l.getBlockState(b.offset(stray)).isAir()&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)),PeopleLightsBlock.Kind.CHAIR)&&!l.getBlockState(front).getValue(DoorBlock.OPEN),"reset: her chairs put away, the spare chair at its spot, the front door shut");
                // The words: a guest of the first build keeps a guest's lines; Mark's account says only what happened.
                h.assertTrue(!PeopleLightsTexts.witness("left_together").contains("I was Mark")&&!PeopleLightsTexts.witness("one_more_night").contains("I was Mark"),"a guest's old Witness line is still the guest's");
                var old=new CompoundTag();old.putString("Outcome","left_together");old.putBoolean("Ready",true);
                h.assertTrue(!PeopleLightsTexts.afterwards("guest",old).contains(PeopleLightsTexts.N_FAULT),"a guest's old account is still the guest's: "+PeopleLightsTexts.afterwards("guest",old));
                var early=new CompoundTag();early.putString("Role","mark");early.putString("Outcome","sold");early.putBoolean("SoldBeforeThePull",true);early.putBoolean("SoldBeforeTheOffer",true);
                var t=PeopleLightsTexts.afterwards("m",early);h.assertTrue(!t.contains("I stayed at the desk")&&!t.contains("runner")&&!t.contains("her chair")&&!t.contains("say the word"),"sold before anything: no desk, no runner, no chair, no word: "+t);
                var quiet=new CompoundTag();quiet.putString("Role","mark");quiet.putString("Outcome","stayed");quiet.putString("OfferReply","generous");quiet.putBoolean("SecondDay",true);
                t=PeopleLightsTexts.afterwards("m",quiet);h.assertTrue(!t.contains("told her the truth")&&!t.contains("lied")&&t.contains("never sat in her chair"),"breakfast unanswered is neither the lie nor the truth: "+t);
                var friend=new CompoundTag();friend.putString("Role","companion");friend.putString("Outcome","sold");friend.putBoolean("SawTheOther",true);
                t=PeopleLightsTexts.afterwards("c",friend);h.assertTrue(!t.contains("behind his chair")&&t.contains("saw her"),"a companion who saw her at the rail does not say the chair: "+t);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_site") public static void siteDone(ServerLevel l){close();}

    /**
     * 0.4.823, the owner's notes on the build: a pitched roof under the night, spruce down both sides of the lot, drywall ceilings, the
     * desk turned to its chair, no kitchen window into the garage, closets that are rooms with doors, every maintenance job on something
     * that is there, a sill under the bedroom window; and the prologue's house bare of the finished one's things, furnished again after.
     */
    @GameTest(template="empty",batch="people_build",timeoutTicks=2400)
    public static void theHouseIsBuiltWholeAndThePrologueHouseIsBare(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_build",P);var b=f.base(P);var l=f.level(P);
        at(f,p,.5,0,2.5,180,0); // off the lot before the story's first tick, which would unfinish the house as built
        h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lot is resident"))
            .thenExecute(()->{
                for(int z=-4;z>=-27;z-=3)for(int x:new int[]{-15,16})h.assertTrue(l.getBlockState(b.offset(x,-1,z)).is(Blocks.SPRUCE_LEAVES),"spruce down the side of the lot at "+x+","+z);
                var shingle=PeopleLightsRegistry.material("shingle");var ceiling=PeopleLightsRegistry.material("ceiling");
                h.assertTrue(l.getBlockState(b.offset(0,14,-15)).is(shingle)&&l.getBlockState(b.offset(8,11,-15)).is(PeopleLightsRegistry.SHINGLE_STAIRS.get())&&l.getBlockState(b.offset(9,11,-15)).is(PeopleLightsRegistry.SHINGLE_SLAB.get())&&l.getBlockState(b.offset(0,15,-15)).is(Blocks.BLACK_CONCRETE),"a pitched roof: the eaves low at the sides, the ridge under the night, no flat lid set into it");
                h.assertTrue(l.getBlockState(b.offset(0,3,-15)).is(ceiling)&&l.getBlockState(b.offset(0,4,-15)).is(PeopleLightsRegistry.material("floor_carpet"))&&l.getBlockState(b.offset(0,PeopleLightsSite.STUDY+3,-15)).is(ceiling)&&l.getBlockState(b.offset(0,PeopleLightsSite.LOFT-1,-15)).is(PeopleLightsRegistry.material("floor_boards")),"drywall ceilings under the study's carpet and the loft's boards");
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.DESK)).getValue(PeopleLightsBlock.FACING)==Direction.NORTH&&l.getBlockState(b.offset(PeopleLightsSite.DESK_CHAIR)).getValue(PeopleLightsBlock.FACING)==Direction.SOUTH,"the desk's drawers toward its chair, the chair facing the desk and the rail");
                h.assertTrue(!l.getBlockState(b.offset(7,1,-14)).is(Blocks.GLASS_PANE)&&!l.getBlockState(b.offset(8,1,-15)).is(Blocks.GLASS_PANE),"no kitchen window into the garage");
                h.assertTrue(l.getBlockState(b.offset(-4,PeopleLightsSite.STUDY,-24)).isAir()&&PeopleLightsBlock.is(l.getBlockState(b.offset(-4,PeopleLightsSite.STUDY,-23)),PeopleLightsBlock.Kind.CLOSET_DOOR)&&l.getBlockState(b.offset(-3,0,-16)).getBlock() instanceof DoorBlock,"the closets are rooms with doors, not blocks of wall");
                for(var job:PeopleLightsSite.MAINTENANCE)h.assertTrue(!l.getBlockState(b.offset(job)).isAir(),"the maintenance at "+job+" is on something there");
                h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.WINDOW)).is(PeopleLightsRegistry.material("trim"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.WINDOW.above())),PeopleLightsBlock.Kind.WINDOW_INNER),"the bedroom window has a sill, and reads as a window");
                PeopleLightsSite.unfinish(l,b);
                h.assertTrue(PeopleLightsBlock.kind(l.getBlockState(b.offset(PeopleLightsSite.SOFA)))==null&&PeopleLightsBlock.kind(l.getBlockState(b.offset(PeopleLightsSite.BED)))==null&&PeopleLightsBlock.kind(l.getBlockState(b.offset(PeopleLightsSite.DESK)))==null&&PeopleLightsBlock.kind(l.getBlockState(b.offset(6,0,-18)))==null,"the prologue's house has no sofa, bed, desk or fridge");
                h.assertTrue(PeopleLightsBlock.is(l.getBlockState(b.offset(2,0,-24)),PeopleLightsBlock.Kind.TOILET)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.MATTRESS)),PeopleLightsBlock.Kind.MATTRESS)&&l.getBlockState(b.offset(0,4,-15)).is(PeopleLightsRegistry.material("plywood")),"only Kelly's toilet, the mattress, and a plywood subfloor");
                PeopleLightsSite.lights(l,b,false);
                h.assertTrue(PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.LOFT_LAMP)),PeopleLightsBlock.Kind.FLOOR_LAMP)&&l.getBlockState(b.offset(PeopleLightsSite.LOFT_LAMP)).getValue(PeopleLightsBlock.STAGE)==1,"one window lit, high up under the roof, with every other light out");
                PeopleLightsSite.finish(l,b);
                h.assertTrue(PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SOFA)),PeopleLightsBlock.Kind.SOFA)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.BED)),PeopleLightsBlock.Kind.BED)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.DESK)),PeopleLightsBlock.Kind.DESK)&&l.getBlockState(b.offset(0,4,-15)).is(PeopleLightsRegistry.material("floor_carpet"))&&l.getBlockState(b.offset(0,3,-15)).is(ceiling)&&l.getBlockState(b.offset(PeopleLightsSite.LOFT_LAMP)).isAir(),"finished again: every room furnished, the floors laid, the loft's lamp gone");
                h.assertTrue(PeopleLightsTexts.ended("stayed",true).contains("hands")&&!PeopleLightsTexts.ended("stayed",false).contains("hands"),"only Mark gets out on his hands");
            })
            .thenSucceed();
    }
    @AfterBatch(batch="people_build") public static void buildDone(ServerLevel l){close();}

    /**
     * The review's art pass, placed: the house in its own drawn materials where it had borrowed ones (the shell's foundation, corners,
     * fascia and gutters, real sashes for every pane, the porch lantern; ceilings, baseboards, both baths' own floors, tile and
     * fixtures; the bedroom's things; the garage's drywall, joists, poured ramp, bulb and door), the prologue taking them away and the
     * finished house laying them again, and the other and the deer in their own skins.
     */
    @GameTest(template="empty",batch="people_dressed",timeoutTicks=2400)
    public static void theHouseIsDressedInItsOwnMaterialsAndNothingBorrowedRemains(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_dressed",P);var b=f.base(P);var l=f.level(P);
        at(f,p,.5,0,2.5,180,0); // off the lot before the story's first tick, which would unfinish the house as built
        h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lot is resident"))
            .thenExecute(()->{
                java.util.function.BiPredicate<BlockPos,String> made=(at,name)->l.getBlockState(b.offset(at)).is(PeopleLightsRegistry.material(name));
                java.util.function.BiPredicate<BlockPos,PeopleLightsBlock.Kind> fitted=(at,kind)->PeopleLightsBlock.is(l.getBlockState(b.offset(at)),kind);
                // Outside: foundation, corner boards, fascia, the gutter and its downspout, the lantern lit by the door.
                h.assertTrue(made.test(new BlockPos(0,-1,-27),"foundation")&&made.test(new BlockPos(-8,-1,-15),"foundation")&&made.test(new BlockPos(8,5,-3),"corner")&&made.test(new BlockPos(-8,10,-15),"fascia"),"the shell stands on its foundation, with corner boards and fascia");
                h.assertTrue(fitted.test(new BlockPos(9,10,-15),PeopleLightsBlock.Kind.GUTTER)&&fitted.test(new BlockPos(-9,3,-27),PeopleLightsBlock.Kind.GUTTER)&&fitted.test(new BlockPos(2,1,-2),PeopleLightsBlock.Kind.PORCH_LIGHT)&&l.getBlockState(b.offset(2,1,-2)).getValue(PeopleLightsBlock.STAGE)==1,"gutters, a downspout, the porch lantern lit");
                // Every window a sash and its casing, the study's front ones shuttered; no bare pane left anywhere in the walls.
                h.assertTrue(fitted.test(new BlockPos(4,1,-3),PeopleLightsBlock.Kind.WINDOW)&&fitted.test(new BlockPos(4,1,-4),PeopleLightsBlock.Kind.WINDOW_INNER)&&fitted.test(new BlockPos(-4,6,-3),PeopleLightsBlock.Kind.SHUTTERS)&&fitted.test(new BlockPos(8,1,-23),PeopleLightsBlock.Kind.WINDOW),"sashes, casings and shutters");
                for(int x=-8;x<=8;x++)for(int y=0;y<=12;y++)for(int z=-27;z<=-3;z++)h.assertTrue(!l.getBlockState(b.offset(x,y,z)).is(Blocks.GLASS_PANE),"no bare pane at "+x+","+y+","+z);
                // Inside: the loft's ceiling, a baseboard along the hall, Mark's bath his own, Kelly's bath hers.
                h.assertTrue(made.test(new BlockPos(0,13,-15),"ceiling")&&made.test(new BlockPos(-3,0,-15),"plaster_base")&&made.test(new BlockPos(7,PeopleLightsSite.LOFT,-15),"plaster_base"),"the loft's ceiling and the baseboards");
                h.assertTrue(fitted.test(PeopleLightsSite.MARK_TUB,PeopleLightsBlock.Kind.TUB_SHOWER)&&fitted.test(new BlockPos(-2,PeopleLightsSite.STUDY,-22),PeopleLightsBlock.Kind.TOILET_B)&&fitted.test(new BlockPos(-2,PeopleLightsSite.STUDY+1,-20),PeopleLightsBlock.Kind.MED_CABINET)&&fitted.test(new BlockPos(-6,PeopleLightsSite.STUDY,-21),PeopleLightsBlock.Kind.SHOWER_CURTAIN),"Mark's bath has his own tub, toilet, cabinet and curtain");
                h.assertTrue(made.test(new BlockPos(-4,4,-20),"bath_floor")&&made.test(new BlockPos(-7,PeopleLightsSite.STUDY,-22),"wall_tile")&&made.test(new BlockPos(-7,PeopleLightsSite.STUDY+2,-22),"wall_tile_cap"),"his hex floor and the tile round his tub");
                h.assertTrue(fitted.test(new BlockPos(6,0,-24),PeopleLightsBlock.Kind.TUB_BENCH)&&fitted.test(new BlockPos(2,0,-23),PeopleLightsBlock.Kind.TP_HOLDER)&&made.test(new BlockPos(4,-1,-22),"bath_tile_b")&&made.test(new BlockPos(7,0,-24),"wall_tile")&&PeopleLightsSite.floor(l,b,new Vec3(4.5,0,-21.5))==PeopleLightsSite.Floor.KITCHEN,"Kelly's bench, her paper, her own floor (still a hard floor under her wheels) and her tile");
                h.assertTrue(fitted.test(new BlockPos(-2,0,-25),PeopleLightsBlock.Kind.NIGHTSTAND_B)&&fitted.test(new BlockPos(-5,0,-25),PeopleLightsBlock.Kind.NIGHTSTAND_C)&&l.getBlockState(b.offset(-4,2,-25)).getValue(PeopleLightsBlock.STAGE)==1&&fitted.test(new BlockPos(-4,0,-23),PeopleLightsBlock.Kind.RUG)&&fitted.test(new BlockPos(-6,2,-22),PeopleLightsBlock.Kind.CURTAINS),"the bedroom: his clock, her pills, the wedding, the rug, the curtains");
                // The garage: no stone slabs left for a ramp, no siding inside, no dining pendant for its light.
                for(var at:new BlockPos[]{new BlockPos(9,-1,-16),new BlockPos(9,-1,-17),new BlockPos(10,-1,-16),new BlockPos(10,-1,-17)}){var kind=PeopleLightsBlock.kind(l.getBlockState(b.offset(at)));h.assertTrue(!l.getBlockState(b.offset(at)).is(Blocks.SMOOTH_STONE_SLAB)&&(kind==PeopleLightsBlock.Kind.RAMP||kind==PeopleLightsBlock.Kind.RAMP_RAIL),"Stan's poured ramp at "+at);}
                h.assertTrue(fitted.test(new BlockPos(9,-1,-17),PeopleLightsBlock.Kind.RAMP_RAIL)&&made.test(new BlockPos(8,1,-12),"drywall_raw")&&made.test(new BlockPos(11,4,-15),"joists")&&fitted.test(new BlockPos(12,3,-14),PeopleLightsBlock.Kind.SHOP_LIGHT)&&fitted.test(new BlockPos(11,3,-11),PeopleLightsBlock.Kind.GARAGE_DOOR)&&l.getBlockState(b.offset(10,0,-9)).isAir(),"the garage's drywall, joists, bulb, and its door rolled up out of the way");
                PeopleLightsSite.lights(l,b,false);
                h.assertTrue(l.getBlockState(b.offset(-2,0,-25)).getValue(PeopleLightsBlock.STAGE)==1&&l.getBlockState(b.offset(12,3,-14)).getValue(PeopleLightsBlock.STAGE)==0,"the night puts out his lamp and the garage's bulb");
                PeopleLightsSite.lights(l,b,true);
                PeopleLightsSite.window(l,b,true);h.assertTrue(PeopleLightsSite.windowOpen(l,b)&&l.getBlockState(b.offset(-6,1,-22)).isAir()&&l.getBlockState(b.offset(-6,2,-22)).getValue(PeopleLightsBlock.STAGE)==2,"the last morning: the window open, her curtains pulled back clear of the sill");
                PeopleLightsSite.window(l,b,false);
                // The prologue strips the finishes to plywood and keeps the sashes; the finished house lays every one again.
                PeopleLightsSite.unfinish(l,b);
                h.assertTrue(made.test(new BlockPos(-3,0,-15),"plywood")&&made.test(new BlockPos(0,3,-15),"plywood")&&made.test(new BlockPos(-7,PeopleLightsSite.STUDY,-22),"plywood")&&fitted.test(new BlockPos(4,1,-4),PeopleLightsBlock.Kind.WINDOW_INNER)&&PeopleLightsBlock.kind(l.getBlockState(b.offset(-2,0,-25)))==null,"unfinished: plywood for every finish, the sashes in, no nightstands");
                PeopleLightsSite.finish(l,b);
                h.assertTrue(made.test(new BlockPos(-3,0,-15),"plaster_base")&&made.test(new BlockPos(0,3,-15),"ceiling")&&made.test(new BlockPos(0,13,-15),"ceiling")&&made.test(new BlockPos(-7,PeopleLightsSite.STUDY,-22),"wall_tile")&&fitted.test(new BlockPos(-2,0,-25),PeopleLightsBlock.Kind.NIGHTSTAND_B)&&fitted.test(new BlockPos(-4,PeopleLightsSite.STUDY,-23),PeopleLightsBlock.Kind.CLOSET_DOOR)&&!l.getBlockState(b.offset(0,3,-15)).is(PeopleLightsRegistry.material("plaster")),"finished again: baseboards, ceilings, tile and the bedroom's things back");
                // The other in its own skin, not Kelly's; the deer the House's elk body in a mule deer's coat, not a goat.
                h.assertTrue("people_likeness".equals(PeopleLights.dressed(PeopleLights.LIKENESS,0))&&"people_likeness_m".equals(PeopleLights.dressed(PeopleLights.LIKENESS,1))&&PeopleLights.dressed(PeopleLights.KELLY,0)==null,"the other is dressed as itself");
                var deer=LiteraryRegistry.ELK.get().create(l);var elk=LiteraryRegistry.ELK.get().create(l);
                h.assertTrue(deer!=null&&elk!=null,"elk bodies");deer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(PeopleLights.DEER_SCALE);
                h.assertTrue(PeopleLights.deer(deer)&&!PeopleLights.deer(elk),"the deer is drawn as the deer, the elk as the elk");
            })
            .thenSucceed();
    }
    @AfterBatch(batch="people_dressed") public static void dressedDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_chair",timeoutTicks=2400)
    public static void theSpareChairRollsWhereItsRiderWalksAndNeverOffTheStudy(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_rider",P);var b=f.base(P);var l=f.level(P);
        // 0.4.826: moved by the keys its rider holds, as the game sends them. It was pushed and set down by the test itself, and so it was not seen that no key rocked it.
        float[] keys={0,0};Vec3[] lip={null};h.onEachTick(()->{if(p.getVehicle() instanceof PeopleLightsChair)p.connection.handlePlayerInput(new ServerboundPlayerInputPacket(keys[0],keys[1],false,false));});
        Supplier<Vec3> chair=()->p.getVehicle() instanceof PeopleLightsChair c?c.position().subtract(b.getX(),b.getY(),b.getZ()):Vec3.ZERO;java.util.function.IntSupplier pushes=()->p.getVehicle() instanceof PeopleLightsChair c?c.pushes():-1;
        // The chair is hers to sit in from the second day; before an evening begins, its first tick clears the lot.
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)),PeopleLightsBlock.Kind.CHAIR),"the second day, her chair in the study"))
            .thenExecute(()->{at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,0,0);
                h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR)&&p.getVehicle() instanceof PeopleLightsChair&&l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)).isAir(),"the reader sits in the spare chair and the block is gone");
                keys[1]=1F;p.setYRot(0);p.setXRot(0);})
            .thenIdle(18)
            .thenExecute(()->{var r=chair.get();h.assertTrue(pushes.getAsInt()==0&&r.z>-12.2&&r.z<=-11.6+1e-6&&r.y>=PeopleLightsSite.STUDY-.01,"rolled south toward the stair by walking, and stopped short of the lip: "+r);p.setYRot(180);})
            // The review of 0.4.817: no push away from the lip; never over the rail's end; sat in again where it stands; a rider who logs out stands.
            .thenIdle(8).thenExecute(()->p.setYRot(-90))
            .thenWaitUntil(()->h.assertTrue(chair.get().x>.2,"rolled along to the rail: "+chair.get())).thenExecute(()->p.setYRot(0)).thenIdle(60)
            .thenExecute(()->{var byRail=chair.get();h.assertTrue(pushes.getAsInt()==0&&byRail.z<-12.0&&floored(l,(PeopleLightsChair)p.getVehicle()),"held against the rail it does nothing, and the chair stays over the floor: "+byRail);p.setYRot(180);})
            .thenIdle(8).thenExecute(()->p.setYRot(90))
            .thenWaitUntil(()->h.assertTrue(chair.get().x<-2.1,"back along to the rail's end: "+chair.get())).thenExecute(()->p.setYRot(0))
            .thenWaitUntil(()->h.assertTrue(p.getVehicle() instanceof PeopleLightsChair c&&c.atLip(),"and south to the lip: "+chair.get())).thenIdle(5)
            .thenExecute(()->{var end=chair.get();h.assertTrue(end.z<=PeopleLightsChair.LIP_Z+1e-6&&floored(l,(PeopleLightsChair)p.getVehicle()),"at the rail's end the chair stops at the lip like anywhere over the stair: "+end);p.setYRot(90);})
            .thenWaitUntil(()->h.assertTrue(chair.get().x<-3,"along the lip: "+chair.get())).thenExecute(()->p.setYRot(0))
            .thenWaitUntil(()->h.assertTrue(pushes.getAsInt()==3,"held against the lip, it is pushed: "+pushes.getAsInt()))
            .thenExecute(()->{lip[0]=chair.get();h.assertTrue(lip[0].z>-11.6&&lip[0].z<=-10.9+1e-6&&lip[0].y>=PeopleLightsSite.STUDY-.01,"three pushes bring it to the lip and no further: "+lip[0]);})
            .thenWaitUntil(()->h.assertTrue(pushes.getAsInt()==0,"the push that would go over"))
            .thenExecute(()->{var back=chair.get();h.assertTrue(back.z<lip[0].z-.9,"hauled back a block: "+back);keys[1]=0F;keys[0]=1F;p.setYRot(180);})
            .thenIdle(40)
            .thenExecute(()->{var r=chair.get();h.assertTrue(PeopleLightsSite.onStudy(r),"strafing toward the rail's end never leaves the study floor: "+r);keys[0]=0F;
                var c=(PeopleLightsChair)p.getVehicle();c.stand(p);h.assertTrue(p.getVehicle()==null&&!c.isAlive()&&PeopleLightsBlock.is(l.getBlockState(b.offset(BlockPos.containing(r.x,PeopleLightsSite.STUDY,r.z))),PeopleLightsBlock.Kind.CHAIR),"standing up leaves the chair where it stood");
                h.assertTrue(click(f,p,BlockPos.containing(r.x,PeopleLightsSite.STUDY,r.z))&&p.getVehicle() instanceof PeopleLightsChair,"sat in it again where it stood");
                lip[0]=chair.get();p.setYRot(-90);p.setXRot(0);keys[1]=1F;})
            .thenIdle(20)
            .thenExecute(()->{var again=(PeopleLightsChair)p.getVehicle();var on=chair.get();keys[1]=0F;h.assertTrue(on.x>lip[0].x+1&&floored(l,again),"and it rolls on from there: from "+lip[0]+" to "+on);
                PeopleLights.logout(new PlayerEvent.PlayerLoggedOutEvent(p));h.assertTrue(p.getVehicle()==null&&!again.isAlive(),"a rider who logs out stands, and the chair is put down");})
            .thenSucceed();
    }
    @AfterBatch(batch="people_chair") public static void chairDone(ServerLevel l){close();}

    /** Solid floor under all four wheels. */
    private static boolean floored(ServerLevel l,PeopleLightsChair c){for(double dx:new double[]{-.3,.3})for(double dz:new double[]{-.3,.3}){var at=BlockPos.containing(c.getX()+dx,c.getY()-.5,c.getZ()+dz);if(l.getBlockState(at).getCollisionShape(l,at).isEmpty())return false;}return true;}
    /** The lot resident, every reader on the walk, then in through the gate, and up on the loft when the dark lifts; the first one in is Mark. */
    static GameTestSequence walkIn(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer... readers){
        var b=f.base(P);
        return stepIn(h,f,readers)
            .thenWaitUntil(()->h.assertTrue(!PeopleLights.asleep(readers[0])&&PeopleLightsSite.onLoft(readers[0].position().subtract(b.getX(),b.getY(),b.getZ())),"the dark lifts on the loft, the two of them up in the rafters"));
    }
    /** As far as the dark coming down. */
    static GameTestSequence stepIn(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer... readers){
        var b=f.base(P);var l=f.level(P);
        for(var r:readers)at(f,r,.5,0,2.5,180,0); // off the lot before the story's first tick: a reader joins wherever the fixture spawns them
        return h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.entityTicking(l,b,b.offset(0,0,-20)),"the house is resident"))
            .thenExecute(()->{for(int i=0;i<readers.length;i++)at(f,readers[i],.5,0,-1.2+.8*i,180,0);}) // apart in the gate, so one is not pushed over the threshold by the other
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.WALK_IN&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("sawdust")),"the walk in, the house unfinished: "+PeopleLights.debug(b)+" floor="+l.getBlockState(b.offset(0,-1,-8))))
            .thenExecute(()->{for(var r:readers)at(f,r,.5,0,-6.5,180,0);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE&&readers[0].getUUID().equals(PeopleLights.mark(b)),"a step in through the gate: the prologue, and the first one in is Mark"));
    }

    @GameTest(template="empty",batch="people_prologue",timeoutTicks=4000)
    public static void thePrologueCountsTheSecondsToTheStair(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_mark",P);var b=f.base(P);var l=f.level(P);
        boolean[] falling={false};h.onEachTick(()->{if(falling[0])p.travel(Vec3.ZERO);});
        walkIn(h,f,p)
            .thenExecute(()->{h.assertTrue("mark".equals(f.own(p,P).getString("Role")),"his record says so");
                at(f,p,.5,PeopleLightsSite.LOFT,-14.5,180,0);
                var k=PeopleLights.kellyActor(l,b);
                h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_BED&&k.marks()==0&&"woman".equals(f.own(p,P).getString(PeopleLightsTexts.PARTNER)),"an unread reader's Kelly is a woman, in bed on the mattress beside them");
                h.assertTrue(click(f,p,PeopleLightsSite.MATTRESS)&&PeopleLights.stage(b)==PeopleLights.PROLOGUE&&!PeopleLights.asleep(p),"no sleep before the moment between them");
                h.assertTrue(PeopleLightsSite.bucketStage(l,b)==1,"the bucket already stands at the edge for a railing");
                h.assertTrue(PeopleLights.talk(p,k)&&f.own(p,P).getBoolean("KissedOnTheLoft")&&!PeopleLights.asleep(p),"a kiss, and our house");
                // Over the open edge: unharmed, counted once. A server-side reader has no client to move them, so the test drives the fall.
                at(f,p,.5,PeopleLightsSite.LOFT,-10.5,180,0);p.setNoGravity(false);p.setDeltaMovement(0,-.5,.2);falling[0]=true;})
            .thenWaitUntil(()->h.assertTrue(p.onGround()&&p.position().subtract(b.getX(),b.getY(),b.getZ()).y<1,"landed in the sawdust"))
            .thenIdle(5)
            .thenExecute(()->{falling[0]=false;h.assertTrue(p.getHealth()>=20F-1e-3&&f.own(p,P).getBoolean("WentOverTheEdge"),"no harm, and counted");p.setNoGravity(true);
                at(f,p,.5,PeopleLightsSite.LOFT,-14.5,180,0);h.assertTrue(click(f,p,PeopleLightsSite.MATTRESS)&&PeopleLights.asleep(p),"bed, on the left, asleep");})
            .thenWaitUntil(()->h.assertTrue(!PeopleLights.asleep(p)&&PeopleLights.stage(b)==PeopleLights.MORNING_AFTER,"the morning after"))
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_FLOOR&&PeopleLightsSite.bucketStage(l,b)==2&&f.own(p,P).getInt("GotUpAfter")==-1,"Kelly face down in the sawdust, the bucket on its side, the seconds not yet counted");})
            .thenIdle(60)
            .thenExecute(()->at(f,p,-3.5,3,-7.5,0,0))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("GotUpAfter")>=3,"the first step onto the stair counts the seconds: "+f.own(p,P).getInt("GotUpAfter")))
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.STAN_COMES))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stanActor(l,b)!=null,"Stan comes through the front door"))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"the hospital is a dark"))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p)&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)),PeopleLightsBlock.Kind.CHAIR),"the house finished around them in the dark"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_prologue") public static void prologueDone(ServerLevel l){close();}

    /** 0.4.822: Kelly follows Mark's settled read: a man for a reader drawn to men, and for a reader drawn to no one the same night without the kiss. */
    private static void drawn(LiteraryTests.Fixture f,ServerPlayer p,String value){
        var read=new CompoundTag();var trait=new CompoundTag();trait.putString("Value",value);trait.putString("Strength","SETTLED");read.put("DRAWN_TO",trait);
        LabyrinthData.get(f.level(P).getServer()).setStateEntry(HouseRead.STATE,p.getUUID().toString(),read);
    }
    @GameTest(template="empty",batch="people_partner",timeoutTicks=3000)
    public static void kellyFollowsMarksReadAndTheCompanionHearsTheSameKelly(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_partner_mark",P);var q=f.player("people_partner_friend",P);var b=f.base(P);var l=f.level(P);
        drawn(f,p,"MEN");drawn(f,q,"WOMEN");
        walkIn(h,f,p,q)
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);
                h.assertTrue("man".equals(f.own(p,P).getString(PeopleLightsTexts.PARTNER))&&"man".equals(f.own(q,P).getString(PeopleLightsTexts.PARTNER)),"Mark's read decides Kelly for the whole house: "+f.own(q,P).getString(PeopleLightsTexts.PARTNER));
                h.assertTrue(k!=null&&k.marks()==1&&"people_kelly_m".equals(PeopleLights.dressed(k.phase(),k.marks())),"Kelly is a man, in his own skin");
                h.assertTrue(PeopleLightsTexts.as(PeopleLightsTexts.N_WOKE_FALLING,"man").equals("My husband says he woke falling.")&&PeopleLightsTexts.as(PeopleLightsTexts.N_KNELT,"woman").startsWith("Her teeth had gone through her lip"),"the lines are told for him, and for her");
                h.assertTrue(PeopleLights.talk(p,k)&&f.own(p,P).getBoolean("KissedOnTheLoft"),"a kiss");
                var told=new CompoundTag();told.putString("Role","mark");told.putString("Outcome","stayed");told.putString(PeopleLightsTexts.PARTNER,"man");told.putBoolean("KissedOnTheLoft",true);
                var t=PeopleLightsTexts.afterwards("m",told);h.assertTrue(t.contains("I kissed him")&&!t.contains("{")&&!t.contains(" her "),"his account is about him: "+t);
                PeopleLights.clearAll();})
            .thenSucceed();
    }
    @AfterBatch(batch="people_partner") public static void partnerDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="people_noone",timeoutTicks=3000)
    public static void aReaderDrawnToNoOneHasTheNightWithoutTheKiss(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_noone",P);var b=f.base(P);var l=f.level(P);
        drawn(f,p,"NO_ONE");
        walkIn(h,f,p)
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);
                h.assertTrue("friend".equals(f.own(p,P).getString(PeopleLightsTexts.PARTNER))&&k!=null&&k.marks()==0,"Kelly is a woman");
                h.assertTrue(PeopleLights.talk(p,k)&&f.own(p,P).getBoolean("HeldOnTheLoft")&&!f.own(p,P).getBoolean("KissedOnTheLoft"),"her head on his shoulder, no kiss");})
            .thenSucceed();
    }
    @AfterBatch(batch="people_noone") public static void nooneDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_day",timeoutTicks=6000)
    public static void theFirstPullIsHeardAtTheDeskAndTheRecordSaysWhetherMarkWentDown(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_desk",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&k!=null&&k.phase()==PeopleLights.KELLY_CHAIR&&PeopleLightsSite.runnerLaid(l,b)&&!PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CHAIR_BY_SOFA)),PeopleLightsBlock.Kind.CHAIR),"the first finished day: Kelly on the couch, the runner down, and her one chair under her, not a second beside her");})
            // On the stair, looking east over its rail and down into the well (yaw 270 faces east; a positive pitch looks down).
            .thenExecute(()->{at(f,p,-3.5,3,-7.5,270,25);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("LookedOverTheRail"),"looking down the well on the way up is counted: r="+p.position().subtract(b.getX(),b.getY(),b.getZ())+" yaw="+p.getYRot()+" pitch="+p.getXRot()+" head="+p.getYHeadRot()+" look="+p.getViewVector(1F)+" alive="+p.isAlive()+" "+PeopleLights.debug(b)))
            .thenExecute(()->{at(f,p,2.5,PeopleLightsSite.STUDY,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.DESK_CHAIR),"Mark sits down to work: "+PeopleLights.debug(b)+" study="+PeopleLightsSite.onStudy(p.position().subtract(b.getX(),b.getY(),b.getZ())));
                h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(p.getYRot()-Direction.SOUTH.toYRot()))<1,"he works facing the desk and the rail past it, not his back to them: yaw "+p.getYRot());})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_DRAG&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CHAIR_BY_SOFA)),PeopleLightsBlock.Kind.CHAIR),"her wheels stop; the pull starts; her chair left by the couch");})
            .thenExecute(()->{at(f,p,-.5,0,-10.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("WentDownForTheFirstPull"),"down for the first pull: I didn't want to wake you"))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"back on the couch");})
            .thenExecute(()->{h.assertTrue(click(f,p,PeopleLightsSite.RUNNER_CELLS.get(3))&&!PeopleLightsSite.runnerLaid(l,b)&&p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())&&f.own(p,P).getBoolean("RolledTheRunner"),"the runner rolled and on his shoulder");
                at(f,p,11.5,PeopleLightsSite.YARD,-15.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())&&PeopleLightsSite.runnerStoredThere(l,b),"set down in the garage, and it lies there"))
            .thenExecute(()->{PeopleLights.skip(b,PeopleLights.BEAT);at(f,p,.5,0,-8.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_NIGHT&&f.own(p,P).getBoolean("CameWhenCalled"),"lunch, when called"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_day") public static void dayDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_night",timeoutTicks=6000)
    public static void theNightRoundBitesAndTheBloodIsGoneByMorning(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_night",P);var b=f.base(P);var l=f.level(P);
        // A server-side reader cannot walk after her, so while this is set the test keeps them at her side each tick.
        boolean[] following={false};var trace=new StringBuilder();int[] n={0};
        h.onEachTick(()->{var k=PeopleLights.kellyActor(l,b);if(following[0]&&k!=null){at(f,p,k.getX()-b.getX()+.8,0,k.getZ()-b.getZ(),0,0);if(n[0]++%100==0)trace.append(String.format(java.util.Locale.ROOT," %d:(%.1f,%.1f,%.1f)y%.0f",n[0]-1,k.getX()-b.getX(),k.getY()-b.getY(),k.getZ()-b.getZ(),k.getYRot()));}});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"wine; bed; dark"))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(!PeopleLights.asleep(p)&&k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"woken to her side empty and the pull from the kitchen");})
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);at(f,p,k.getX()-b.getX()+.8,0,k.getZ()-b.getZ(),0,0);following[0]=true;})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("FollowedHer"),"following her is counted"))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))>=0,"on the second pass her thighs leave streaks: kelly="+(k==null?"gone":k.position().subtract(b.getX(),b.getY(),b.getZ())+" phase "+k.phase()+" yaw "+k.getYRot())+" "+PeopleLights.debug(b)+" trace:"+trace);})
            .thenExecute(()->{following[0]=false;var s=PeopleLightsSite.STREAKS.get(0);at(f,p,s.getX()+.5,0,s.getZ()+.5,0,0);p.setShiftKeyDown(true);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("RubbedTheBlood")&&PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==1,"sat by a streak: rubbed larger"))
            .thenExecute(()->{p.setShiftKeyDown(false);p.setHealth(1.5F);var k=PeopleLights.kellyActor(l,b);at(f,p,k.getX()-b.getX(),0,k.getZ()-b.getZ()+1,0,0);
                h.assertTrue(PeopleLights.talk(p,k)&&f.own(p,P).getBoolean("WasBitten")&&p.getHealth()>=1F&&p.isAlive(),"touched, she bites: one heart, never the last one");
                PeopleLights.skip(b,PeopleLights.ROUND_LENGTH);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_NIGHT&&PeopleLights.asleep(p),"the round over, the night ends in the dark, not cut to morning in front of them"))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.STAN_MORNING,"she pulls herself back into bed; morning"))
            .thenExecute(()->h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==-1&&!f.own(p,P).getBoolean("LayThere"),"the tile is clean; he did not lie there"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_night") public static void nightDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_lip",timeoutTicks=6000)
    public static void theLipHaulsBackAndNeverLetsAReaderOver(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_lip",P);var b=f.base(P);var l=f.level(P);float[] key={0};double[] y={0};
        h.onEachTick(()->{if(p.getVehicle() instanceof PeopleLightsChair)forward(p,key[0]);});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.STAN_MORNING))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stanActor(l,b)!=null&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)),PeopleLightsBlock.Kind.TRUCK_FRONT),"Stan on the porch, his truck on the drive"))
            .thenExecute(()->{at(f,p,.5,0,-1.5,0,0);h.assertTrue(PeopleLights.talk(p,PeopleLights.stanActor(l,b)),"the porch");var stan=PeopleLights.stanActor(l,b);var kelly=PeopleLights.kellyActor(l,b);
                stan.silent();kelly.silent();choose(h,p,6,"Sleepwalking");
                h.assertTrue(stan.speaking()>0&&kelly.speaking()==0,"Stan makes his offer, Kelly stays quiet");
                h.assertTrue(f.own(p,P).getBoolean("SaidSleepwalking"),"he can say the word");
                choose(h,p,4,"buy her back");h.assertTrue("buy_her_back".equals(f.own(p,P).getString("OfferReply")),"his reply to the offer is recorded");})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR&&k.position().subtract(b.getX(),b.getY(),b.getZ()).z>-6.5,"Kelly at the open door");})
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);at(f,p,k.getX()-b.getX(),0,k.getZ()-b.getZ()+1,0,0);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stanActor(l,b)==null&&!PeopleLightsSite.checkThere(l,b),"the deer is hit; Stan waves him in and goes"))
            .thenExecute(()->{at(f,p,3.5,0,-14.5,0,0);PeopleLights.talk(p,PeopleLights.kellyActor(l,b));var k=PeopleLights.kellyActor(l,b);k.silent();choose(h,p,2,"the lie");
                h.assertTrue(k.speaking()==0,"Mark's reply does not animate Kelly");
                h.assertTrue(f.own(p,P).getBoolean("LiedAtBreakfast")&&PeopleLightsSite.checkThere(l,b),"the lie, and Stan's check on the table");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY,"the second day"))
            .thenExecute(()->{at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,180,0);h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR)&&p.getVehicle() instanceof PeopleLightsChair&&f.own(p,P).getBoolean("SatInHerChair"),"in her chair");
                var chair=(PeopleLightsChair)p.getVehicle();p.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(chair,false,InteractionHand.MAIN_HAND));h.assertTrue(chair.pushes()==0&&!f.own(p,P).getBoolean("RockedAtTheLip"),"no push from the chair's spot: the lip is where it rocks");
                p.setYRot(0);p.setXRot(0);key[0]=1;})
            .thenWaitUntil(()->h.assertTrue(p.getVehicle() instanceof PeopleLightsChair c&&c.pushes()==2,"held forward at the lip, it rocks"))
            .thenExecute(()->{y[0]=p.getVehicle().getY();h.assertTrue(f.own(p,P).getBoolean("RockedAtTheLip")&&!f.own(p,P).getBoolean("PushedPast"),"rocking is counted; not yet over");})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("PushedPast"),"and is pushed on"))
            .thenExecute(()->{key[0]=0;var chair=(PeopleLightsChair)p.getVehicle();
                h.assertTrue(chair.pushes()==0&&chair.getY()>=y[0]-.01&&chair.position().subtract(b.getX(),b.getY(),b.getZ()).z<-11.6&&p.hasEffect(MobEffects.CONFUSION),"the push that would go over is hauled back; he throws up");
                PeopleLights.skip(b,PeopleLights.BEAT*2);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_EVENING&&p.getVehicle()==null,"late lunch: just one more night; out of the chair"))
            .thenExecute(()->{h.assertTrue(l.getBlockState(b.offset(PeopleLightsSite.MAINTENANCE.get(0))).is(Blocks.OAK_DOOR)&&click(f,p,PeopleLightsSite.MAINTENANCE.get(0))&&f.own(p,P).getBoolean("DidTheMaintenance"),"the hinge screws, on a door that is there");
                h.assertTrue(click(f,p,PeopleLightsSite.MIRROR)&&PeopleLightsSite.mirrorLowered(l,b)&&f.own(p,P).getBoolean("LoweredTheMirror"),"her mirror, lowered where she can see herself");at(f,p,5.5,0,-8.5,0,0);click(f,p,PeopleLightsSite.SOFA);
                p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,Vec3.atBottomCenterOf(b.offset(PeopleLightsSite.LIKENESS_AT)).add(0,1.6,0));})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("LookedUp"),"up at the loft rail: the other, for one second"))
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT*2))
            .thenWaitUntil(()->h.assertTrue(p.containerMenu instanceof LiteraryChoiceMenu||PeopleLights.stage(b)==PeopleLights.LAST_NIGHT,"bedtime"))
            .thenExecute(()->{if(p.containerMenu instanceof LiteraryChoiceMenu)choose(h,p,2,"You.");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT,"the last night"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_lip") public static void lipDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_stayed",timeoutTicks=6000)
    public static void stayedEndsInACrawlAndTheWindowOpens(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_stayed",P);var b=f.base(P);var l=f.level(P);var wall=new BlockPos[1];
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT&&p.position().subtract(b.getX(),b.getY(),b.getZ()).z<-20,"lain down in the bedroom"))
            .thenExecute(()->{h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.LAST_NIGHT,"the phone is dead once he has lain down");
                PeopleLights.skip(b,PeopleLights.DOOR_CUE_AFTER);at(f,p,-.5,0,-19.5,180,0);})
            .thenIdle(70)
            .thenExecute(()->{h.assertTrue(click(f,p,new BlockPos(-1,0,-18))&&f.own(p,P).getBoolean("LickedTheDrop"),"a drop caught and licked");
                h.assertTrue(click(f,p,PeopleLightsSite.BEDROOM_DOOR)&&!l.getBlockState(b.offset(PeopleLightsSite.BEDROOM_DOOR)).getValue(DoorBlock.OPEN),"the door shut and locked");
                h.assertTrue(click(f,p,PeopleLightsSite.BEDROOM_DOOR)&&!l.getBlockState(b.offset(PeopleLightsSite.BEDROOM_DOOR)).getValue(DoorBlock.OPEN),"locked: a hand on it does not open it");})
            .thenWaitUntil(()->{if(!PeopleLights.asleep(p)){var feet=p.blockPosition();var door=b.offset(PeopleLightsSite.BEDROOM_DOOR);
                    for(var c:new BlockPos[]{feet,feet.above()})if(!c.equals(door)&&!c.equals(door.above())&&!l.getBlockState(c).getCollisionShape(l,c).isEmpty())wall[0]=c.subtract(b);}
                h.assertTrue(PeopleLights.asleep(p),"walked backward to the bed, and the dream");})
            .thenExecute(()->h.assertTrue(wall[0]==null,"the backward walk kept to the doorway and never crossed the wall: "+wall[0]))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_MORNING&&PeopleLights.crawling(p)&&p.getForcedPose()==Pose.SWIMMING,"the morning in the bed: his legs are gone"))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&"stayed".equals(f.own(p,P).getString("Outcome"))&&PeopleLightsSite.windowOpen(l,b),"of course; the window opened onto the yard"))
            .thenExecute(()->{h.assertTrue(PeopleLights.crawling(p)&&f.data().isCompleted(P.id()),"still on his hands inside the house");
                var text=book(p,"It's my fault");h.assertTrue(text.contains("I never sat in her chair")&&text.contains("love really can last forever")&&!text.contains("I sold"),"the confession, from the flags: "+text);f.leave(p);})
            .thenIdle(5)
            .thenExecute(()->h.assertTrue(!PeopleLights.crawling(p)&&p.getForcedPose()==null,"out of the house, on his feet again"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_stayed") public static void stayedDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_done",timeoutTicks=2400)
    public static void aReaderWhoHasFinishedWalksIntoAQuietHouse(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_done",P);var b=f.base(P);var l=f.level(P);
        h.startSequence().thenExecute(()->{f.chunks.hold(l,lot(b));var own=f.own(p,P);own.putBoolean("Completed",true);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.entityTicking(l,b,b.offset(0,0,-20)),"the house is resident"))
            .thenExecute(()->at(f,p,.5,0,-1.5,180,0))
            .thenIdle(40)
            .thenExecute(()->{h.assertTrue(PeopleLights.stage(b)==-1&&PeopleLights.mark(b)==null,"a reader who has finished starts no evening: stage "+PeopleLights.stage(b));
                h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large")),"the house stays finished for them");at(f,p,.5,0,-6.5,180,0);})
            .thenIdle(40)
            .thenExecute(()->{h.assertTrue(PeopleLights.stage(b)==-1&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large")),"in through the door: still a quiet, finished house");f.leave(p);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_done") public static void doneDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_sold",timeoutTicks=6000)
    public static void thePhoneSellsFromTheFirstMorningAndNotAfterLyingDown(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_sold",P);var q=f.player("people_sold_friend",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p,q)
            .thenExecute(()->{at(f,q,.5,PeopleLightsSite.LOFT,-14.5,180,0);h.assertTrue(PeopleLights.talk(q,PeopleLights.kellyActor(l,b))&&!f.own(q,P).getBoolean("KissedOnTheLoft")&&!f.own(p,P).getBoolean("KissedOnTheLoft"),"the moment on the loft is not a companion's");
                h.assertTrue("woman".equals(f.own(q,P).getString(PeopleLightsTexts.PARTNER)),"the companion is told the same Kelly");PeopleLights.skip(b,2*PeopleLights.BEAT);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p)&&PeopleLights.asleep(q),"the night comes on its own"))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.MORNING_AFTER&&!PeopleLights.asleep(p),"the morning after"))
            .thenExecute(()->{at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.MORNING_AFTER,"no phone before the finished house");})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("GotUpAfter")>=0,"coming down any way counts the seconds: "+f.own(p,P).getInt("GotUpAfter")))
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning"))
            .thenExecute(()->{at(f,q,3.5,0,-13.5,0,0);h.assertTrue(click(f,q,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.FIRST_DAY,"a companion cannot sell");
                at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&f.own(p,P).getBoolean("SoldBeforeTheOffer")&&f.own(p,P).getBoolean("SoldBeforeThePull"),"Mark rings Stan before the offer, before the pull");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&!PeopleLights.asleep(p)&&!PeopleLights.asleep(q),"the morning Stan's truck comes"))
            .thenIdle(300)
            .thenExecute(()->{var r=p.position().subtract(b.getX(),b.getY(),b.getZ());
                h.assertTrue(PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&!f.own(p,P).getBoolean("Completed"),"nothing is over while they are still in the house: "+PeopleLights.debug(b));
                h.assertTrue(r.x>1&&r.x<7&&r.z<-12&&r.z>-19&&r.y<1,"woken in the kitchen by the side door, not the bedroom: "+r);
                at(f,p,10.5,PeopleLightsSite.YARD,-2.5,180,0);at(f,q,11.5,PeopleLightsSite.YARD,-2.5,180,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&f.own(q,P).getBoolean("Completed")&&"sold".equals(f.own(p,P).getString("Outcome"))&&"sold".equals(f.own(q,P).getString("Outcome")),"out past the truck: the three leave by the garage; both readers resolved"))
            .thenExecute(()->{h.assertTrue(!PeopleLights.crawling(p)&&p.getForcedPose()==null,"legs intact");h.assertTrue(PeopleLightsSite.checkThere(l,b),"Stan's check on the table in both endings");
                var mine=book(p,"I sold before I'd heard anything");h.assertTrue(mine.contains("I don't know what I was afraid of")&&mine.contains("Her foot never curled"),"Mark's account of selling early: "+mine);
                var theirs=book(q,"I was in the house with Mark");h.assertTrue(!theirs.isEmpty()&&!theirs.contains("I sold"),"the companion's account is the companion's: "+theirs);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_sold") public static void soldDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_two",timeoutTicks=6000)
    public static void twoReadersTheSecondSeesTheOtherAndIsNotAddressed(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_two_mark",P);var q=f.player("people_two_friend",P);var b=f.base(P);var l=f.level(P);float[] key={1};
        h.onEachTick(()->{if(p.getVehicle() instanceof PeopleLightsChair)forward(p,key[0]);});
        walkIn(h,f,p,q)
            .thenExecute(()->{h.assertTrue("companion".equals(f.own(q,P).getString("Role")),"the second one in is a companion");PeopleLights.advance(l,b,PeopleLights.SECOND_DAY);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p)&&!PeopleLights.asleep(q),"the second day, both awake"))
            .thenExecute(()->{at(f,q,2.5,PeopleLightsSite.STUDY,-15.5,0,0);at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,180,0);h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR),"Mark in the chair");p.setYRot(0);p.setXRot(0);})
            .thenWaitUntil(()->h.assertTrue(p.getVehicle() instanceof PeopleLightsChair c&&c.pushes()>0,"rolled to the lip, and rocked there")).thenExecute(()->key[0]=0)
            .thenWaitUntil(()->h.assertTrue(PeopleLights.likenessActor(l,b)!=null&&PeopleLights.seesTheOther(q)&&!PeopleLights.seesTheOther(p)&&f.own(q,P).getBoolean("SawTheOther")&&f.own(q,P).getBoolean("SawBehindTheChair"),"the other behind his chair: plain to the companion, not to Mark"))
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.LAST_EVENING);at(f,q,5.5,0,-9.5,0,0);})
            .thenWaitUntil(()->{var o=PeopleLights.likenessActor(l,b);h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_EVENING&&o!=null&&o.position().subtract(b.getX(),b.getY(),b.getZ()).distanceTo(Vec3.atBottomCenterOf(PeopleLightsSite.LIKENESS_AT))<1&&PeopleLights.seesTheOther(q)&&!PeopleLights.seesTheOther(p),"the other at the loft rail all the last evening, plain to the companion, not to Mark");})
            .thenExecute(()->{at(f,q,3.5,0,-14.5,0,0);h.assertTrue(click(f,q,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.LAST_EVENING,"the phone is his");
                var k=PeopleLights.kellyActor(l,b);h.assertTrue(PeopleLights.talk(q,k)&&!(q.containerMenu instanceof LiteraryChoiceMenu),"Kelly's menus are Mark's");})
            .thenSucceed();
    }
    @AfterBatch(batch="people_two") public static void twoDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="people_pass",timeoutTicks=4000)
    public static void markPassesToTheNextReaderAndTheEveningResetsEmpty(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_pass_mark",P);var q=f.player("people_pass_next",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p,q)
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.FIRST_DAY);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(q)&&!PeopleLights.asleep(p),"the first day"))
            .thenExecute(()->at(f,p,-3.5,3,-7.5,270,25))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("LookedOverTheRail"),"he looks down the well on the way up"))
            .thenExecute(()->f.leave(p))
            .thenWaitUntil(()->h.assertTrue(q.getUUID().equals(PeopleLights.mark(b))&&"mark".equals(f.own(q,P).getString("Role"))&&"mark".equals(f.own(p,P).getString("Role")),"Mark left; the next reader is Mark; the first keeps their record"))
            .thenExecute(()->f.leave(q))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==-1&&PeopleLights.kellyActor(l,b)==null&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsSite.runnerLaid(l,b),"empty five seconds: the evening is gone and the house stands finished and whole"))
            // The review of 0.4.817: a reader who starts over starts clean; the old Mark coming in second is a companion with nothing counted.
            .thenExecute(()->at(f,p,.5,0,-6.5,180,0))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE&&p.getUUID().equals(PeopleLights.mark(b)),"a new evening, and the first one in is Mark again"))
            .thenIdle(5)
            .thenExecute(()->{var own=f.own(p,P);h.assertTrue("mark".equals(own.getString("Role"))&&!own.getBoolean("LookedOverTheRail"),"and nothing of his last evening is in his record of this one: "+own);at(f,q,.5,0,-6.5,180,0);})
            .thenWaitUntil(()->h.assertTrue("companion".equals(f.own(q,P).getString("Role"))&&f.own(q,P).getInt("GotUpAfter")==-1,"the old Mark starts over as a companion, with nothing counted: "+f.own(q,P)))
            .thenSucceed();
    }
    @AfterBatch(batch="people_pass") public static void passDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.826, the review's findings
    /** Everything sent to one reader's screen, by the tick: the chat, the line in the corner, and when it was dark. */
    static final class Screen{
        final ServerPlayer p;final List<String> chat=new ArrayList<>();record Line(int tick,String text){}
        final List<Line> corner=new ArrayList<>();int tick,darkFrom=-1,darkTo=-1;
        /** Whether they have been told that they lie; and how often a dark has come down from the top over one that had not lifted, which is a moment of light. */
        boolean lies;int flashed;
        Screen(ServerPlayer p){this.p=p;}
        void tick(){tick++;for(var packet:NativeTestPlayers.packets(p)){
            if(packet instanceof ClientboundSystemChatPacket c){if(c.overlay())corner.add(new Line(tick,c.content().getString()));else chat.add(c.content().getString());}
            else if(packet instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof HouseFadePayload fade){if(fade.fadeIn()>0&&dark())flashed++;darkFrom=tick+fade.fadeIn()-2;darkTo=tick+fade.fadeIn()+fade.hold()+2;}
            else if(packet instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof EndingKeepsakePayload k&&k.what()==EndingKeepsakePayload.LIE)lies=k.value()>0;}}
        boolean dark(){return tick>=darkFrom&&tick<=darkTo;}
        /** How long a line stood in the corner before another took its place, or that it was never there. */
        String wiped(String text){for(int i=0;i<corner.size();i++)if(corner.get(i).text().equals(text)){
                for(var next:corner.subList(i+1,corner.size()))if(!next.text().equals(text)){int stood=next.tick()-corner.get(i).tick();return stood<60?"\""+text+"\" stood "+stood+" ticks, then \""+next.text()+"\". ":"";}
                return "";}
            return "\""+text+"\" never stood. ";}
    }
    private record Thing(Vec3 at,int shape){}
    /** A reader's eyes on somebody of the household, or on the truck: each time it is gone, somewhere else or in another shape from one tick to the next, in plain sight. */
    private static final class Eyes{
        final Screen screen;final BlockPos b;final String who;final Supplier<Thing> what;final List<String> jumps=new ArrayList<>();Thing was;Vec3 stood;boolean seen,begun;
        Eyes(Screen screen,BlockPos b,String who,Supplier<Thing> what){this.screen=screen;this.b=b;this.who=who;this.what=what;}
        private String rel(Vec3 at){return String.format(Locale.ROOT,"(%.1f,%.1f,%.1f)",at.x-b.getX(),at.y-b.getY(),at.z-b.getZ());}
        void tick(){
            var p=screen.p;var is=what.get();boolean still=stood!=null&&p.position().distanceTo(stood)<1;stood=p.position();boolean now=is!=null&&HouseWatchers.sees(p,is.at());
            if(begun&&still&&!screen.dark()){
                if(was!=null&&is==null&&seen)jumps.add(who+" gone from "+rel(was.at()));
                else if(was==null&&is!=null&&now)jumps.add(who+" out of nothing at "+rel(is.at()));
                else if(was!=null&&is!=null&&(is.at().distanceTo(was.at())>1||is.shape()!=was.shape())&&(seen||now))jumps.add(who+" from "+rel(was.at())+" as "+was.shape()+" to "+rel(is.at())+" as "+is.shape());}
            was=is;seen=now;begun=true;
        }
    }
    private static Supplier<Thing> body(Supplier<LiteraryActor> cast){return ()->{var a=cast.get();return a==null?null:new Thing(a.position().add(0,.6,0),a.phase());};}
    private static Supplier<Thing> kelly(LiteraryTests.Fixture f){return body(()->PeopleLights.kellyActor(f.level(P),f.base(P)));}
    /** Everybody of the cast in the lot, whether the evening knows them or not. */
    private static List<LiteraryActor> cast(LiteraryTests.Fixture f){return RoomActors.all(f.level(P),lot(f.base(P)),a->P.id().equals(a.scene())&&PeopleLights.cast(a.phase()));}
    /** The key a rider holds, as the game sends it. */
    static void forward(ServerPlayer p,float how){p.connection.handlePlayerInput(new ServerboundPlayerInputPacket(0,how,false,false));}

    /** A reader quits in the evening's second day, the house is put away with Kelly at the table, and they come back into the game: the evening begins again, and only its own Kelly is there. */
    @GameTest(template="empty",batch="people_restart",timeoutTicks=20000)
    public static void aReaderWhoQuitsAndComesBackFindsNobodyFromTheEveningBefore(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={f.player("people_restart",P)};var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p[0])
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p[0])&&k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"the second day, Kelly at the table");})
            .thenExecute(()->at(f,p[0],.5,0,-6.5,180,0)).thenIdle(5)
            .thenExecute(()->{NativeTestPlayers.remove(p[0]);f.players.remove(p[0]);PeopleLights.clearAll();f.chunks.close();})
            .thenWaitUntil(()->{LockSupport.parkNanos(1_000_000L);h.assertTrue(!l.areEntitiesLoaded(ChunkPos.asLong(b.offset(PeopleLightsSite.KELLY_PLACE))),"the house is put away with her in it");})
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"people_restart",p[0].getUUID());f.players.add(p[0]);h.assertTrue(p[0].level()==l,"back in the house");})
            .thenWaitUntil(()->{LockSupport.parkNanos(1_000_000L);h.assertTrue(RoomActors.ready(l,lot(b))&&PeopleLights.stage(b)==PeopleLights.PROLOGUE&&!PeopleLights.asleep(p[0]),"the evening begins again, up on the loft");})
            .thenIdle(40)
            .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);var all=cast(f);h.assertTrue(k!=null&&all.size()==1&&all.get(0)==k,"nobody but the Kelly lying beside them: "+all.stream().map(a->a.phase()+" at "+a.position().subtract(b.getX(),b.getY(),b.getZ())).toList());})
            .thenSucceed();
    }
    @AfterBatch(batch="people_restart") public static void restartDone(ServerLevel l){close();}

    /** Quit inside and back in after the house has been reset: nothing of the evening before is in the record of this one. */
    @GameTest(template="empty",batch="people_relog",timeoutTicks=6000)
    public static void aReaderWhoComesBackStartsTheirRecordAgain(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={f.player("people_relog",P)};var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p[0])
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.MORNING_AFTER);at(f,p[0],-3.5,3,-7.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt("GotUpAfter")>=0,"down the stair, and the seconds counted"))
            .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.FIRST_DAY);at(f,p[0],-3.5,3,-7.5,270,25);})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean("LookedOverTheRail"),"a look down the well"))
            .thenExecute(()->{at(f,p[0],3.5,0,-13.5,0,0);NativeTestPlayers.remove(p[0]);f.players.remove(p[0]);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==-1,"the house resets with nobody in it"))
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"people_relog",p[0].getUUID());f.players.add(p[0]);h.assertTrue(p[0].level()==l,"back in the house");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE,"the evening begins again")).thenIdle(5)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("GotUpAfter")==-1&&!own.getBoolean("LookedOverTheRail"),"nothing counted yet this evening: "+own);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_relog") public static void relogDone(ServerLevel l){close();}

    /** Sold, and out of the house by one of its other doors: the ending is theirs, as it is out past the truck; and it is not over for a friend still in the house. */
    @GameTest(template="empty",batch="people_sold_door",timeoutTicks=4000)
    public static void soldAndOutByAnotherDoorIsSoldAllTheSame(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_sold_door",P);var q=f.player("people_sold_inside",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p,q)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning"))
            .thenExecute(()->{at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT),"Mark rings Stan");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&!PeopleLights.asleep(p)&&!PeopleLights.asleep(q),"the morning Stan's truck comes"))
            .thenIdle(10)
            .thenExecute(()->{h.assertFalse(f.own(p,P).getBoolean("Completed"),"not over while he is in the house");f.leave(p);})
            .thenIdle(20)
            .thenExecute(()->{var own=f.own(p,P);h.assertTrue(own.getBoolean("Completed")&&"sold".equals(own.getString("Outcome")),"out by another door, and it is sold: "+own);
                h.assertTrue(book(p,"Her foot never curled").contains("I sold before I'd heard anything")&&WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.of(P.id())),"the account in his hands, and the Witness has it");
                h.assertTrue(PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&!f.own(q,P).getBoolean("Completed"),"and not over for a friend still in the kitchen");at(f,q,10.5,PeopleLightsSite.YARD,-2.5,180,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(q,P).getBoolean("Completed")&&"sold".equals(f.own(q,P).getString("Outcome")),"out past the truck"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_sold_door") public static void soldDoorDone(ServerLevel l){close();}

    /** The bedroom door shuts itself with Mark somewhere else in the house: he is never taken through a floor or a wall, nor moved while he can see it, except backward to the bed. */
    private static void theDoorShutsWithoutHim(GameTestHelper h,String name,double x,double y,double z){
        var f=fixture(h);var p=f.player(name,P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);boolean[] on={false};Vec3[] last={null};var wrong=new ArrayList<String>();
        h.onEachTick(()->{screen.tick();if(!on[0]||PeopleLights.asleep(p))return;var at=p.position();var feet=p.blockPosition();
            for(var c:new BlockPos[]{feet,feet.above()})if(wrong.isEmpty()&&l.getBlockState(c).isCollisionShapeFullBlock(l,c))wrong.add("inside "+l.getBlockState(c).getBlock()+" at "+c.subtract(b).toShortString());
            if(wrong.isEmpty()&&last[0]!=null&&at.distanceTo(last[0])>1&&!screen.dark())wrong.add("set down at "+feet.subtract(b).toShortString()+" in plain sight");last[0]=at;});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT&&!PeopleLights.asleep(p),"lain down in the bedroom"))
            .thenExecute(()->{at(f,p,x,y,z,180,0);last[0]=p.position();on[0]=true;PeopleLights.skip(b,PeopleLights.BEAT);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"the door shut on its own, the walk backward to the bed, and the dream"))
            .thenExecute(()->h.assertTrue(wrong.isEmpty(),"the way back to the bed: "+wrong))
            .thenSucceed();
    }
    @GameTest(template="empty",batch="people_shut_loft",timeoutTicks=4000)
    public static void theDoorShutsWhileMarkIsUpInTheLoft(GameTestHelper h){theDoorShutsWithoutHim(h,"people_shut_loft",.5,PeopleLightsSite.LOFT,-14.5);}
    @AfterBatch(batch="people_shut_loft") public static void shutLoftDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="people_shut_bath",timeoutTicks=4000)
    public static void theDoorShutsWhileMarkIsInKellysBathroom(GameTestHelper h){theDoorShutsWithoutHim(h,"people_shut_bath",4.5,0,-21.5);}
    @AfterBatch(batch="people_shut_bath") public static void shutBathDone(ServerLevel l){close();}
    /** On the last night Mark goes out of the house, and a friend shuts the bedroom door: he is not brought back to the bed. */
    @GameTest(template="empty",batch="people_shut_gone",timeoutTicks=4000)
    public static void theDoorShutByAFriendDoesNotBringMarkBack(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_shut_gone",P);var q=f.player("people_shut_friend",P);var b=f.base(P);var l=f.level(P);Vec3[] out={null};
        walkIn(h,f,p,q)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT&&!PeopleLights.asleep(p)&&!PeopleLights.asleep(q),"lain down in the bedroom"))
            .thenExecute(()->{f.leave(p);out[0]=p.position();at(f,q,-.5,0,-19.5,180,0);h.assertTrue(click(f,q,PeopleLightsSite.BEDROOM_DOOR),"the door shut by a friend");})
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(LiteraryVignettes.current(p)!=P&&p.position().distanceTo(out[0])<2,"he went out, and stays where he went: "+p.position().subtract(out[0])+" from there"))
            .thenSucceed();
    }
    @AfterBatch(batch="people_shut_gone") public static void shutGoneDone(ServerLevel l){close();}

    /** Rolled to the lip and held forward against it, with nothing in his hand: the chair rocks, and in the end is hauled back. */
    @GameTest(template="empty",batch="people_push",timeoutTicks=4000)
    public static void heldForwardAtTheLipTheChairRocks(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_push",P);var b=f.base(P);var l=f.level(P);float[] key={0};
        h.onEachTick(()->{if(p.getVehicle() instanceof PeopleLightsChair)forward(p,key[0]);});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p),"the second day"))
            .thenExecute(()->{at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR)&&p.getVehicle() instanceof PeopleLightsChair,"in her chair");p.setYRot(0);p.setXRot(0);key[0]=1;})
            .thenIdle(90)
            .thenExecute(()->{var chair=(PeopleLightsChair)p.getVehicle();h.assertTrue(chair.pushes()>0&&f.own(p,P).getBoolean("RockedAtTheLip"),"held forward at the lip: "+chair.pushes()+" pushes, z "+(chair.getZ()-b.getZ()));})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("PushedPast"),"the push that would go over"))
            .thenIdle(10)
            .thenExecute(()->{var r=p.getVehicle().position().subtract(b.getX(),b.getY(),b.getZ());h.assertTrue(r.z<PeopleLightsChair.LIP_Z-.2,"hauled back, and it stays back until he lets go of the key: "+r);key[0]=0;})
            .thenIdle(3).thenExecute(()->key[0]=1).thenIdle(60)
            .thenExecute(()->{var chair=(PeopleLightsChair)p.getVehicle();h.assertTrue(chair.pushes()>0,"forward again, and it rocks again");key[0]=-1;})
            .thenIdle(30)
            .thenExecute(()->{var chair=(PeopleLightsChair)p.getVehicle();h.assertTrue(chair.pushes()==0&&chair.getZ()-b.getZ()<PeopleLightsChair.LIP_Z-.2,"back from the edge, by the back key: z "+(chair.getZ()-b.getZ())+", "+chair.pushes()+" pushes");})
            .thenSucceed();
    }
    @AfterBatch(batch="people_push") public static void pushDone(ServerLevel l){close();}
    /** At the lip, looking level out over the well with nothing in his hand: a right click is on the chair he sits in, and it is a push. */
    @GameTest(template="empty",batch="people_hand",timeoutTicks=4000)
    public static void anEmptyHandAtTheLipIsAPush(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_hand",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p),"the second day"))
            .thenExecute(()->{at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR)&&p.getVehicle() instanceof PeopleLightsChair,"in her chair");p.setYRot(0);p.setXRot(0);})
            .thenWaitUntil(()->{var there=p.getVehicle() instanceof PeopleLightsChair c&&c.atLip();forward(p,there?0:1);h.assertTrue(there,"rolled to the lip");})
            .thenIdle(3)
            .thenExecute(()->{var chair=(PeopleLightsChair)p.getVehicle();h.assertTrue(p.getMainHandItem().isEmpty()&&p.pick(p.blockInteractionRange(),1F,false).getType()==net.minecraft.world.phys.HitResult.Type.MISS,"an empty hand, and nothing but the well in front of him");
                // What the game's client looks for under a right click; with nothing found, and nothing in the hand, it sends nothing.
                double reach=p.entityInteractionRange();var eye=p.getEyePosition(1F);var way=p.getViewVector(1F).scale(reach);
                var hit=ProjectileUtil.getEntityHitResult(p,eye,eye.add(way),p.getBoundingBox().expandTowards(way).inflate(1),x->!x.isSpectator()&&x.isPickable(),reach*reach);
                h.assertTrue(hit!=null&&hit.getEntity()==chair,"the chair is under his hand: "+(hit==null?"nothing is":hit.getEntity()));
                int before=chair.pushes();p.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(chair,false,InteractionHand.MAIN_HAND));h.assertTrue(chair.pushes()==before+1,"one push: "+chair.pushes());})
            .thenSucceed();
    }
    @AfterBatch(batch="people_hand") public static void handDone(ServerLevel l){close();}

    /** The mattress, the hospital, the phone: whoever has moved has moved while it was dark, not as it lifts; and Stan is not in the doorway out of nothing in front of a reader who stands at it. */
    @GameTest(template="empty",batch="people_eyes_dark",timeoutTicks=6000)
    public static void nobodyIsMovedAsTheDarkLifts(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_eyes_dark",P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);var eyes=new Eyes(screen,b,"Kelly",kelly(f));var stan=new Eyes(screen,b,"Stan",body(()->PeopleLights.stanActor(l,b)));boolean[] on={false};
        h.onEachTick(()->{screen.tick();if(on[0]){eyes.tick();stan.tick();}});
        walkIn(h,f,p)
            .thenExecute(()->{at(f,p,.5,PeopleLightsSite.LOFT,-14.5,180,0);h.assertTrue(PeopleLights.talk(p,PeopleLights.kellyActor(l,b))&&click(f,p,PeopleLightsSite.MATTRESS)&&PeopleLights.asleep(p),"the first night, asleep");on[0]=true;})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.MORNING_AFTER&&!PeopleLights.asleep(p),"the morning after")).thenIdle(3)
            .thenExecute(()->at(f,p,.5,0,-1.2,180,0)).thenIdle(3)
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.STAN_COMES))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"the hospital is a dark"))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning")).thenIdle(3)
            .thenExecute(()->{at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT),"Mark rings Stan");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&!PeopleLights.asleep(p),"the morning Stan's truck comes")).thenIdle(3)
            .thenExecute(()->h.assertTrue(eyes.jumps.isEmpty()&&stan.jumps.isEmpty(),"in front of him: "+eyes.jumps+" "+stan.jumps))
            .thenSucceed();
    }
    @AfterBatch(batch="people_eyes_dark") public static void eyesDarkDone(ServerLevel l){close();}
    /** Mark keeps by Kelly through the first day's pull, from the wheels stopping to the couch: she is never in one place and then in another in front of him. */
    @GameTest(template="empty",batch="people_eyes_day",timeoutTicks=6000)
    public static void theFirstPullBeginsAndEndsOutOfSight(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_eyes_day",P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);var eyes=new Eyes(screen,b,"Kelly",kelly(f));boolean[] on={false};
        h.onEachTick(()->{screen.tick();if(!on[0])return;eyes.tick();beside(f,p,PeopleLights.kellyActor(l,b));});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning"))
            .thenExecute(()->{beside(f,p,PeopleLights.kellyActor(l,b));on[0]=true;}).thenIdle(3)
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"her wheels stop; something else starts");})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"back on the couch");}).thenIdle(3)
            .thenExecute(()->h.assertTrue(eyes.jumps.isEmpty(),"in front of him: "+eyes.jumps))
            .thenSucceed();
    }
    @AfterBatch(batch="people_eyes_day") public static void eyesDayDone(ServerLevel l){close();}
    /** Two blocks south of somebody, or north of them where that is out of the house, and looking at them. */
    private static void beside(LiteraryTests.Fixture f,ServerPlayer p,LiteraryActor a){if(a==null)return;var r=a.position().subtract(f.base(P).getX(),f.base(P).getY(),f.base(P).getZ());at(f,p,r.x,r.y,r.z+2,180,25);}
    /** Woken beside her, and after her until the round is over: the bed is empty when the dark lifts, and she is not in it from one tick to the next. */
    @GameTest(template="empty",batch="people_eyes_night",timeoutTicks=6000)
    public static void theNightRoundBeginsAndEndsInTheDark(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_eyes_night",P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);var eyes=new Eyes(screen,b,"Kelly",kelly(f));boolean[] on={false,false};
        h.onEachTick(()->{screen.tick();if(!on[0])return;eyes.tick();if(on[1]&&!PeopleLights.asleep(p))beside(f,p,PeopleLights.kellyActor(l,b));});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"wine; bed; dark")).thenExecute(()->on[0]=true)
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(!PeopleLights.asleep(p)&&k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"woken to her side empty and the pull from the kitchen");}).thenIdle(3)
            .thenExecute(()->on[1]=true).thenIdle(100)
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.ROUND_LENGTH))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.STAN_MORNING&&!PeopleLights.asleep(p),"morning")).thenIdle(3)
            .thenExecute(()->h.assertTrue(eyes.jumps.isEmpty(),"in front of him: "+eyes.jumps))
            .thenSucceed();
    }
    @AfterBatch(batch="people_eyes_night") public static void eyesNightDone(ServerLevel l){close();}
    /** Stan's morning with two readers in the house: a friend by the bed Kelly is asleep in, then after Stan to his truck; Mark at the door with her. Nobody, and no truck, is gone or somewhere else in front of either. */
    @GameTest(template="empty",batch="people_eyes_porch",timeoutTicks=6000)
    public static void stanAndKellyAreNotGoneInFrontOfAnybody(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_eyes_mark",P);var q=f.player("people_eyes_friend",P);var b=f.base(P);var l=f.level(P);var his=new Screen(p);var theirs=new Screen(q);int[] part={0};
        Supplier<LiteraryActor> stan=()->PeopleLights.stanActor(l,b);var truck=b.offset(PeopleLightsSite.CAR_AT);
        var eyes=List.of(new Eyes(his,b,"Kelly, to Mark,",kelly(f)),new Eyes(theirs,b,"Kelly, to a friend,",kelly(f)),new Eyes(theirs,b,"Stan",body(stan)),new Eyes(theirs,b,"The truck",()->PeopleLightsBlock.is(l.getBlockState(truck),PeopleLightsBlock.Kind.TRUCK_FRONT)?new Thing(Vec3.atCenterOf(truck),0):null));
        h.onEachTick(()->{his.tick();theirs.tick();if(part[0]==0)return;for(var e:eyes)e.tick();var s=stan.get();if(part[0]==2&&s!=null)at(f,q,s.getX()-b.getX()-2,s.getY()-b.getY(),s.getZ()-b.getZ(),270,0);});
        walkIn(h,f,p,q)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.STAN_MORNING))
            .thenWaitUntil(()->h.assertTrue(stan.get()!=null&&!PeopleLights.asleep(p)&&!PeopleLights.asleep(q),"Stan on the porch"))
            .thenExecute(()->{at(f,q,-2.5,0,-22.5,180,20);at(f,p,.5,0,-1.5,0,0);part[0]=1;}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(PeopleLights.talk(p,stan.get()),"the porch");choose(h,p,6,"Sleepwalking");choose(h,p,4,"buy her back");})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR&&k.getZ()-b.getZ()>-6.5,"Kelly at the open door");})
            .thenExecute(()->{part[0]=2;at(f,p,.5,0,-2.5,180,20);}).thenIdle(3)
            .thenExecute(()->at(f,p,.5,0,-4.2,180,20))
            .thenWaitUntil(()->h.assertTrue(stan.get()==null,"the deer is hit; Stan waves him in and goes")).thenIdle(3)
            .thenExecute(()->{var jumps=new ArrayList<String>();for(var e:eyes)jumps.addAll(e.jumps);h.assertTrue(jumps.isEmpty(),"in front of them: "+jumps);
                var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.position().subtract(b.getX(),b.getY(),b.getZ()).distanceTo(Vec3.atBottomCenterOf(PeopleLightsSite.KELLY_PLACE))<1,"Kelly at the table");})
            .thenSucceed();
    }
    @AfterBatch(batch="people_eyes_porch") public static void eyesPorchDone(ServerLevel l){close();}
    /** Mark in the kitchen with her when the second day is over; then on the couch, with bedtime come round while she is off in the kitchen again. */
    @GameTest(template="empty",batch="people_eyes_lunch",timeoutTicks=6000)
    public static void kellyIsNotGoneFromTheTableInFrontOfHim(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_eyes_lunch",P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);var eyes=new Eyes(screen,b,"Kelly",kelly(f));boolean[] on={false};
        h.onEachTick(()->{screen.tick();if(on[0])eyes.tick();});
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p),"the second day"))
            .thenExecute(()->{at(f,p,5.5,0,-15.5,90,20);on[0]=true;}).thenIdle(3)
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.LONG_WAIT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_EVENING,"just one more night")).thenIdle(3)
            .thenExecute(()->h.assertTrue(click(f,p,PeopleLightsSite.SOFA),"down beside her"))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.getZ()-b.getZ()<-13,"she wheels off to the kitchen");})
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.LONG_WAIT))
            .thenWaitUntil(()->h.assertTrue(p.containerMenu instanceof LiteraryChoiceMenu,"what's with you tonight")).thenIdle(3)
            .thenExecute(()->h.assertTrue(eyes.jumps.isEmpty(),"in front of him: "+eyes.jumps))
            .thenSucceed();
    }
    @AfterBatch(batch="people_eyes_lunch") public static void eyesLunchDone(ServerLevel l){close();}

    /** Up on the loft the story tells four lines and more in the chat, which then reaches as high as the line over the hotbar: what to do next is said once they have gone, ten seconds on. */
    @GameTest(template="empty",batch="people_cues_loft",timeoutTicks=4000)
    public static void whatToDoOnTheLoftIsNotWrittenOverWhatIsTold(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_cues_loft",P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);
        // When something was last told in the chat, and every line over the hotbar that came too soon after it.
        int[] told={-1000,0};var over=new ArrayList<String>();
        h.onEachTick(()->{int was=screen.chat.size(),lines=screen.corner.size();screen.tick();int now=p.server.getTickCount();if(screen.chat.size()>was)told[0]=now;
            for(int i=lines;i<screen.corner.size();i++){var line=screen.corner.get(i).text();if((line.equals(PeopleLightsTexts.C_LIE_DOWN)||line.equals(PeopleLightsTexts.C_SLEEP))&&now-told[0]<200)over.add("\""+line+"\" "+(now-told[0])+" ticks after "+screen.chat.get(screen.chat.size()-1));}});
        walkIn(h,f,p).thenIdle(230)
            .thenExecute(()->{h.assertTrue(screen.corner.stream().anyMatch(s->s.text().equals(PeopleLightsTexts.C_LIE_DOWN)),"and then it does say what there is to do: "+screen.corner.stream().map(Screen.Line::text).toList());
                h.assertTrue(PeopleLights.talk(p,PeopleLights.kellyActor(l,b)),"the moment between them");}).thenIdle(230)
            .thenExecute(()->{h.assertTrue(screen.corner.stream().anyMatch(s->s.text().equals(PeopleLightsTexts.C_SLEEP)),"and what comes after it: "+screen.corner.stream().map(Screen.Line::text).toList());
                h.assertTrue(over.isEmpty(),"written over what is told: "+over);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_cues_loft") public static void cuesLoftDone(ServerLevel l){close();}

    /** A line that says where to go next is there long enough to be read: three seconds, whatever else there is to say. */
    @GameTest(template="empty",batch="people_cues",timeoutTicks=8000)
    public static void aLineThatSaysWhatIsNextIsNotWipedByAnother(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_cues",P);var b=f.base(P);var l=f.level(P);var screen=new Screen(p);h.onEachTick(screen::tick);
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY)).thenIdle(140)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT&&!PeopleLights.asleep(p),"lain down in the bedroom"))
            .thenExecute(()->{at(f,p,-.5,0,-19.5,180,0);PeopleLights.skip(b,PeopleLights.DOOR_CUE_AFTER);}).thenIdle(140)
            .thenExecute(()->h.assertTrue(click(f,p,PeopleLightsSite.BEDROOM_DOOR),"the door shut"))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed"),"the morning in the bed, and the closing lines")).thenIdle(140)
            .thenExecute(()->{var wiped=screen.wiped(PeopleLightsTexts.C_SHOWER)+screen.wiped(PeopleLightsTexts.C_THE_DOOR)+screen.wiped(PeopleLightsTexts.C_WINDOW);h.assertTrue(wiped.isEmpty(),wiped);
                var said=screen.corner.stream().map(Screen.Line::text).toList();h.assertTrue(said.contains(PeopleLightsTexts.C_HEARTBEAT)&&said.contains(PeopleLightsTexts.C_CATCH_ONE)&&said.contains(PeopleLightsTexts.ended("stayed",true)),"and what waited for them is said after: "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_cues") public static void cuesDone(ServerLevel l){close();}

    /** Mark never went up to the desk, lay still through the night, and picked up the phone with Stan on the porch and nobody having asked him anything: the account says that, and the Witness no more than is so of everyone who sold. */
    @GameTest(template="empty",batch="people_account",timeoutTicks=8000)
    public static void theAccountSaysOnlyWhatMarkDid(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_account",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning"))
            .thenExecute(()->{at(f,p,5.5,0,-6.5,0,0);PeopleLights.skip(b,PeopleLights.BEAT);})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"the first pull, heard from the living room");})
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"back on the couch");})
            .thenExecute(()->{PeopleLights.skip(b,1200);at(f,p,.5,0,-8.5,0,0);})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_NIGHT&&PeopleLights.asleep(p),"lunch, and the night"))
            .thenWaitUntil(()->h.assertTrue(!PeopleLights.asleep(p),"woken to her side of the bed empty")).thenIdle(20)
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.ROUND_LENGTH))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.STAN_MORNING&&!PeopleLights.asleep(p)&&f.own(p,P).getBoolean("LayThere"),"he lay there through all of it; morning"))
            .thenExecute(()->{at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT),"Mark rings Stan, who is on the porch");})
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&!PeopleLights.asleep(p),"the morning Stan's truck comes"))
            .thenExecute(()->at(f,p,10.5,PeopleLightsSite.YARD,-2.5,180,0))
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed"),"out past the truck"))
            .thenExecute(()->{var text=book(p,"It's my fault");var untrue=new ArrayList<String>();for(var s:List.of("I got up, and","couldn't say the word","never answered","I stayed at the desk"))if(text.contains(s))untrue.add(s);
                if(PeopleLightsTexts.witness("sold").contains("I got up"))untrue.add("(the Witness) "+PeopleLightsTexts.witness("sold"));
                h.assertTrue(text.contains("The second night I lay there and listened.")&&untrue.isEmpty(),"he did none of this: "+untrue+" in: "+text);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_account") public static void accountDone(ServerLevel l){close();}

    /** Stan's check on the kitchen table, read to its end in the morning: the line about the window lit at night is the gate's. */
    @GameTest(template="empty",batch="people_check",timeoutTicks=3000)
    public static void readingTheCheckSaysNothingOfTheLitWindow(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_check",P);var b=f.base(P);var l=f.level(P);
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.SECOND_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p)&&PeopleLightsSite.checkThere(l,b),"the second day, the check on the table"))
            .thenExecute(()->{NativeTestPlayers.messages(p);f.read(p,P,PeopleLightsSite.OFFER_AT);}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(f.own(p,P).getBoolean("Read_Source"),"the check read to its end");var said=NativeTestPlayers.messages(p);h.assertTrue(said.stream().noneMatch(s->s.contains("window")),"indoors, by day: "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_check") public static void checkDone(ServerLevel l){close();}

    /** The rug is only a rug until there has been something to hide; carried, it is on his shoulder and nowhere else; let go of, it lies at the hall's end, and the account does not have it in the garage. */
    @GameTest(template="empty",batch="people_rug",timeoutTicks=6000)
    public static void theRugIsRolledUpAfterThePullAndIsInOnePlace(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_rug",P);var b=f.base(P);var l=f.level(P);var cells=PeopleLightsSite.RUNNER_CELLS;var end=cells.get(cells.size()-1);
        java.util.function.Predicate<BlockPos> rug=c->PeopleLightsBlock.is(l.getBlockState(b.offset(c)),PeopleLightsBlock.Kind.RUNNER);var wrong=new ArrayList<String>();
        walkIn(h,f,p)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning"))
            .thenExecute(()->{at(f,p,-.5,0,-13.5,180,30);if(click(f,p,cells.get(3))||!PeopleLightsSite.runnerLaid(l,b))wrong.add("rolled up before anything has happened");
                if(!PeopleLightsSite.runnerLaid(l,b)){PeopleLightsSite.runner(l,b,true);p.getInventory().clearContent();}PeopleLights.skip(b,PeopleLights.BEAT);at(f,p,2.5,PeopleLightsSite.STUDY,-14.5,0,0);})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"the first pull");})
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"back on the couch");})
            .thenExecute(()->{at(f,p,-.5,0,-13.5,180,30);h.assertTrue(click(f,p,cells.get(3))&&p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get()),"the rug rolled and on his shoulder");}).thenIdle(5)
            .thenExecute(()->{for(var c:cells)if(rug.test(c))wrong.add("on his shoulder, and at "+c.toShortString()+" too");
                if(PeopleLightsTexts.afterwards("m",f.own(p,P)).contains("carried it out to the garage"))wrong.add("the account has it in the garage");
                PeopleLights.skip(b,PeopleLights.BEAT);})
            .thenWaitUntil(()->h.assertTrue(!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get()),"two minutes, and he lets it go")).thenIdle(3)
            .thenExecute(()->{if(!rug.test(end)||PeopleLightsSite.runnerStoredThere(l,b))wrong.add("let go of, and not at the hall's end");
                if(!click(f,p,end)||!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())||rug.test(end))wrong.add("and cannot be picked up again");p.drop(false);})
            .thenIdle(5)
            .thenExecute(()->{var loose=loose(f);if(!loose.isEmpty()||!rug.test(end))wrong.add("thrown down, and "+(rug.test(end)?"":"not ")+"at the hall's end, and on the floor: "+loose);
                if(!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())&&(!click(f,p,end)||!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())))wrong.add("and cannot be picked up after that");
                at(f,p,11.5,PeopleLightsSite.YARD,-15.5,0,0);})
            .thenIdle(5)
            .thenExecute(()->{h.assertTrue(wrong.isEmpty(),"the rug: "+wrong);
                h.assertTrue(!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())&&PeopleLightsSite.runnerStoredThere(l,b)&&!rug.test(end)&&PeopleLightsTexts.afterwards("m",f.own(p,P)).contains("carried it out to the garage"),"put down in the garage, and now it is so");})
            .thenSucceed();
    }
    @AfterBatch(batch="people_rug") public static void rugDone(ServerLevel l){close();}
    /** What lies on the floor of the lot and could be picked up. */
    private static List<String> loose(LiteraryTests.Fixture f){return f.level(P).getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,lot(f.base(P)),i->i.getItem().is(PeopleLightsRegistry.CARRIED.get())).stream().map(i->i.getItem().getHoverName().getString()).toList();}
    /** Mark quits with the rug on his shoulder and a friend in the house, and comes back; then the friend dies carrying it. It is at the hall's end each time, and nowhere else. */
    @GameTest(template="empty",batch="people_rug_quit",timeoutTicks=6000)
    public static void theRugOfAReaderWhoQuitsOrDiesIsAtTheHallsEnd(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={f.player("people_rug_quit",P)};var q=f.player("people_rug_friend",P);var b=f.base(P);var l=f.level(P);var cells=PeopleLightsSite.RUNNER_CELLS;var end=cells.get(cells.size()-1);
        java.util.function.BooleanSupplier laid=()->PeopleLightsBlock.is(l.getBlockState(b.offset(end)),PeopleLightsBlock.Kind.RUNNER);
        walkIn(h,f,p[0],q)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p[0])&&!PeopleLights.asleep(q),"the first finished morning"))
            .thenExecute(()->{at(f,p[0],2.5,PeopleLightsSite.STUDY,-14.5,180,0);at(f,q,2.5,PeopleLightsSite.STUDY,-16.5,180,0);PeopleLights.skip(b,PeopleLights.BEAT);})
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"the first pull");})
            .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"back on the couch");})
            .thenExecute(()->{p[0].getInventory().setItem(p[0].getInventory().selected,new net.minecraft.world.item.ItemStack(Items.BREAD));at(f,p[0],-.5,0,-13.5,180,30);
                h.assertTrue(click(f,p[0],cells.get(3))&&p[0].getMainHandItem().is(PeopleLightsRegistry.CARRIED.get()),"the rug on his shoulder");}).thenIdle(5)
            .thenExecute(()->{NativeTestPlayers.remove(p[0]);f.players.remove(p[0]);}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(laid.getAsBoolean(),"he quit with it: it lies at the hall's end");p[0]=NativeTestPlayers.survival(h,"people_rug_quit",p[0].getUUID());f.players.add(p[0]);h.assertTrue(p[0].level()==l,"back in the house");})
            .thenIdle(5)
            .thenExecute(()->{h.assertTrue(laid.getAsBoolean()&&p[0].getMainHandItem().is(Items.BREAD),"one rug, at the hall's end, and in his hand what was in it before: "+p[0].getMainHandItem()+" "+laid.getAsBoolean());
                h.assertTrue(click(f,q,end)&&q.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get()),"a friend takes it up");}).thenIdle(5)
            .thenExecute(()->{h.assertFalse(laid.getAsBoolean(),"on the friend's shoulder, and not at the hall's end");q.kill();h.assertTrue(q.isDeadOrDying(),"dead with it");}).thenIdle(5)
            .thenExecute(()->h.assertTrue(laid.getAsBoolean()&&loose(f).isEmpty(),"at the hall's end again, and nowhere else: "+laid.getAsBoolean()+" "+loose(f)))
            .thenSucceed();
    }
    @AfterBatch(batch="people_rug_quit") public static void rugQuitDone(ServerLevel l){close();}

    /** The streaks are told to whoever sees one, not to a reader lying in the dark bedroom; and the bed is on the ground floor. */
    @GameTest(template="empty",batch="people_streaks",timeoutTicks=8000)
    public static void theStreaksAreToldToWhoeverSeesThem(GameTestHelper h){
        var f=fixture(h);var p=f.player("people_streaks",P);var q=f.player("people_streaks_friend",P);var b=f.base(P);var l=f.level(P);var his=new Screen(p);var theirs=new Screen(q);boolean[] on={false};
        h.onEachTick(()->{his.tick();theirs.tick();var k=PeopleLights.kellyActor(l,b);if(on[0]&&k!=null)at(f,q,k.getX()-b.getX(),0,k.getZ()-b.getZ()-2,0,45);});
        walkIn(h,f,p,q)
            .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT))
            .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"wine; bed; dark"))
            .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(!PeopleLights.asleep(p)&&!PeopleLights.asleep(q)&&k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"woken to the pull from the kitchen");})
            .thenExecute(()->on[0]=true)
            .thenWaitUntil(()->h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))>=0,"on the second pass her thighs leave streaks: "+PeopleLights.debug(b)))
            .thenIdle(40)
            .thenExecute(()->{var streaks=PeopleLightsTexts.as(PeopleLightsTexts.N_STREAKS,"woman");var wrong=new ArrayList<String>();
                if(his.chat.contains(streaks))wrong.add("in bed: "+streaks);for(var s:his.chat)if(s.contains("up to bed"))wrong.add("into a bed on the ground floor: "+s);if(!theirs.chat.contains(streaks))wrong.add("by the streak, and not told");
                h.assertTrue(wrong.isEmpty(),"the first night: "+wrong);})
            .thenSucceed();
    }
    @AfterBatch(batch="people_streaks") public static void streaksDone(ServerLevel l){close();}
}
