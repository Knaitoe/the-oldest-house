package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.labyrinth.CupboardDoorBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.DomesticRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers;
import io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers.Who;
import io.github.knaitoe.theoldesthouse.labyrinth.HollowayHallTexts;
import io.github.knaitoe.theoldesthouse.labyrinth.HollowayHalls;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseAbilities;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseAbilities.Ability;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseDrawers;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseHiding;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseSets;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData;
import io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthBuilder;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.Talk;
import io.github.knaitoe.theoldesthouse.labyrinth.Truant;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.824, House hands (design 7.4): cover for everyone, and the hall table for the reader who earned it. Each place is built as
 * the House builds it ({@link io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthBuilder#buildOne}). A shut cupboard door, a
 * stone niche and the porter's hood stop the walkers' sight by the game's own ray; Holloway stops counting a reader he cannot see
 * and in the end backs out, and Johnny goes to where he last had them, looks, and goes. Under a hall table only a reader with the
 * hides' lesson is not seen, and it is spent the moment a walker passes close. In the dark, a hand on the wall at a dead end finds
 * what is there.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers") @PrefixGameTestTemplate(false)
public final class HouseCoverTests {
    private HouseCoverTests(){}
    private static LiteraryTests.Fixture open;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();open=new LiteraryTests.Fixture(h);return open;}
    private static void close(){HallWalkers.clearAll();if(open!=null){open.close();open=null;}}
    @AfterBatch(batch="house_cover_cupboard") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_niche") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_hood") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_holloway") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_johnny") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_table") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_dark") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_copy") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="house_cover_lurk") public static void done8(ServerLevel l){close();}

    /** A reader so many doors down, hands empty, standing in the middle of a cell. */
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name,int depth,BlockPos at){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        for(int i=0;i<depth;i++)f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        put(p,at);return p;
    }
    private static void put(ServerPlayer p,BlockPos at){put(p,Vec3.atBottomCenterOf(at));}
    /** Into the House, at a point: a test player starts in the test's own level. */
    private static void put(ServerPlayer p,Vec3 at){p.stopRiding();p.teleportTo(open.in,at.x,at.y,at.z,p.getYRot(),0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.setNoGravity(true);}
    private static void look(ServerPlayer p,Vec3 at){p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,at);}
    /** An onlooker with the walkers' own eyes, standing in a cell; never put in the world. */
    private static LiteraryActor eye(ServerLevel l,BlockPos feet){var a=LiteraryRegistry.ACTOR.get().create(l);a.moveTo(feet.getX()+.5,feet.getY(),feet.getZ()+.5,0,0);return a;}
    private static boolean clear(ServerLevel l,BlockPos feet){
        return l.getBlockState(feet.below()).isCollisionShapeFullBlock(l,feet.below())&&l.getBlockState(feet).getCollisionShape(l,feet).isEmpty()&&l.getBlockState(feet.above()).getCollisionShape(l,feet.above()).isEmpty();
    }
    /** The farthest clear cell from {@code from}, going {@code way}, at least {@code min} and at most {@code max} cells off, with clear floor all the way. */
    private static @Nullable BlockPos farthest(ServerLevel l,BlockPos from,Direction way,int min,int max){
        BlockPos best=null;
        for(int k=1;k<=max;k++){var c=from.relative(way,k);if(!clear(l,c))break;if(k>=min)best=c;}
        return best;
    }
    private static @Nullable BlockPos farthest(ServerLevel l,BlockPos from,Direction a,Direction b,int min,int max){var c=farthest(l,from,a,min,max);return c!=null?c:farthest(l,from,b,min,max);}
    /** A bare right hand on a face of a block at the given height, through the real use path. */
    private static void hand(ServerPlayer p,BlockPos at,Direction face,double y,boolean crouched){
        p.setShiftKeyDown(crouched);
        var hit=Vec3.atBottomCenterOf(at).add(face.getStepX()*.5,y,face.getStepZ()*.5);
        p.gameMode.useItemOn(p,p.serverLevel(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(hit,face,at,false));
        p.setShiftKeyDown(false);
    }
    private static boolean work(ServerLevel l,ServerPlayer p,BlockPos foot,boolean eased){p.setShiftKeyDown(eased);boolean moved=CupboardDoorBlock.work(l,p,foot);p.setShiftKeyDown(false);return moved;}
    private static boolean shut(ServerLevel l,BlockPos foot){return !l.getBlockState(foot).getValue(DoorBlock.OPEN);}
    /**
     * A hand on a cupboard's door through the real use path, crouched or not, with whatever the reader holds: from inside on the
     * door's inner face, from the hall on its outer one.
     */
    private static void press(ServerPlayer p,BlockPos foot,Direction facing,boolean inside,boolean crouched){
        var away=facing.getOpposite();double out=inside?.5-3/16.:.5;
        var at=Vec3.atBottomCenterOf(foot).add(away.getStepX()*out,.9,away.getStepZ()*out);
        p.setShiftKeyDown(crouched);
        p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at,inside?facing:away,foot,false));
        p.setShiftKeyDown(false);
    }

    /**
     * The straight hall's linen cupboard: cut as the House builds it, its door shut. Open, a reader inside is seen from across the
     * hall; eased shut on them, they are not. It will not shut on two, nor on a reader standing in its doorway, and says so.
     */
    @GameTest(template="empty",batch="house_cover_cupboard",timeoutTicks=3000)
    public static void aShutCupboardHidesOneReaderAndShutsOnNobody(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.STRAIGHT_HALL;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);var r=HouseSets.recess(place);
            h.assertTrue(r!=null&&r.cut()==HouseSets.Cut.CUPBOARD,"the straight hall has a cupboard cut into its wall: "+r);
            var foot=b.offset(r.rel());var front=b.offset(r.front());
            h.assertTrue(l.getBlockState(foot).getBlock() instanceof CupboardDoorBlock&&l.getBlockState(foot.above()).getBlock() instanceof CupboardDoorBlock,"both halves of its door are there");
            h.assertTrue(shut(l,foot),"shut, as it was left");
            var across=farthest(l,front,r.facing().getOpposite(),1,3);h.assertTrue(across!=null,"there is floor across the hall from it");
            var p=reader(h,f,"cover_cupboard",0,front);var q=reader(h,f,"cover_second",0,across);
            h.assertTrue(work(l,p,foot,false)&&!shut(l,foot),"a hand opens it");
            put(p,foot);var onlooker=eye(l,across);
            h.assertTrue(onlooker.hasLineOfSight(p),"open, a reader in it is seen from across the hall");
            // Through the real use path from here on: the hand asks whether it works on the House's own ground, and a crouched hand
            // holding anything reaches the door only because the door asks for it.
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.STICK));
            press(p,foot,r.facing(),true,true);
            h.assertTrue(shut(l,foot)&&CupboardDoorBlock.inside(p),"eased shut on themselves, something in the other hand");
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            h.assertFalse(onlooker.hasLineOfSight(p),"shut, nobody in the hall sees them");
            press(p,foot,r.facing(),true,false);
            h.assertFalse(shut(l,foot),"and a hand opens it from inside");
            put(q,foot);NativeTestPlayers.messages(p);
            h.assertFalse(work(l,p,foot,false),"it will not shut on two");
            h.assertTrue(!shut(l,foot)&&NativeTestPlayers.messages(p).contains(CupboardDoorBlock.IN_THE_WAY),"and says so");
            put(p,front);put(q,Vec3.atBottomCenterOf(foot).add(r.facing().getOpposite().getStepX()*.45,0,r.facing().getOpposite().getStepZ()*.45));
            h.assertFalse(work(l,p,foot,false)||shut(l,foot),"nor on a reader standing in its doorway");
            put(q,across);
            h.assertTrue(work(l,p,foot,false)&&shut(l,foot),"empty, it shuts");
            h.succeed();
        });
    }

    /**
     * The stone gallery's niche: cut a reader's height into the stone. A reader standing in it cannot be seen from along the hall,
     * only from straight across; stepped out, they are seen from along it.
     */
    @GameTest(template="empty",batch="house_cover_niche",timeoutTicks=3000)
    public static void aStoneNicheHidesAReaderFromAlongTheHall(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.STONE_GALLERY;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);var r=HouseSets.recess(place);
            h.assertTrue(r!=null&&r.cut()==HouseSets.Cut.NICHE,"the stone gallery has a niche cut into its wall: "+r);
            var in=b.offset(r.rel());var front=b.offset(r.front());
            h.assertTrue(l.getBlockState(in).isAir()&&l.getBlockState(in.above()).isAir()&&!l.getBlockState(in.above(2)).isAir()&&clear(l,in),"cut a reader's height into the stone, with stone under and over it");
            var down=farthest(l,front,r.facing().getClockWise(),r.facing().getCounterClockWise(),2,6);h.assertTrue(down!=null,"the hall runs on past it");
            var across=farthest(l,front,r.facing().getOpposite(),1,3);h.assertTrue(across!=null,"there is floor across the hall from it");
            var p=reader(h,f,"cover_niche",0,in);
            h.assertFalse(eye(l,down).hasLineOfSight(p),"from along the hall, a reader in the niche cannot be seen");
            h.assertTrue(eye(l,across).hasLineOfSight(p),"from straight across, they can");
            put(p,front);
            h.assertTrue(eye(l,down).hasLineOfSight(p),"stepped out, they are seen from along the hall");
            h.succeed();
        });
    }

    /** The offset hall's porter's chair: a reader sat in it cannot be seen from beside it along the wall, only from in front. */
    @GameTest(template="empty",batch="house_cover_hood",timeoutTicks=3000)
    public static void thePortersHoodHidesASittingReaderFromTheSide(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.OFFSET_HALL;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);
            var chair=HouseSets.plan(place).stream().filter(q->q.kind()==Kind.PORTER_CHAIR).findFirst().orElse(null);
            h.assertTrue(chair!=null,"the offset hall has a porter's chair in its plan");
            var foot=b.offset(chair.rel());var s=l.getBlockState(foot);
            h.assertTrue(HallFurnitureBlock.is(s,Kind.PORTER_CHAIR)&&HallFurnitureBlock.is(l.getBlockState(foot.above()),Kind.PORTER_CHAIR_TOP),"it stands where it was planned, hood and all");
            var facing=s.getValue(HallFurnitureBlock.FACING);
            var side=farthest(l,foot,facing.getClockWise(),facing.getCounterClockWise(),2,5);h.assertTrue(side!=null,"there is floor along the wall beside it");
            var ahead=farthest(l,foot,facing,2,4);h.assertTrue(ahead!=null,"and in front of it");
            var p=reader(h,f,"cover_hood",0,foot.relative(facing));
            h.assertTrue(HouseSitting.sit(p,foot)&&p.isPassenger(),"a reader sits in it");
            p.getVehicle().positionRider(p);
            h.assertFalse(eye(l,side).hasLineOfSight(p),"from beside it along the wall, the hood hides them");
            h.assertTrue(eye(l,ahead).hasLineOfSight(p),"from in front, it does not");
            p.stopRiding();
            h.succeed();
        });
    }

    /**
     * Holloway has seen a reader and wants their hands. They step into the cupboard and ease it shut: he does not count hands he
     * cannot see, he stands with the crossbow on where he last had them, and in the end he backs out without having told them
     * anything.
     */
    @GameTest(template="empty",batch="house_cover_holloway",timeoutTicks=3000)
    public static void hollowayStopsCountingAReaderWhoHidesAndBacksOut(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.STRAIGHT_HALL;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);var r=HouseSets.recess(place);var foot=b.offset(r.rel());var front=b.offset(r.front());
            var spot=farthest(l,front,r.facing().getClockWise(),r.facing().getCounterClockWise(),5,6);h.assertTrue(spot!=null,"there is hall for him to stand in");
            var p=reader(h,f,"cover_holloway",HallWalkers.HOLLOWAY_FROM,front);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,place);
            var a=HallWalkers.walker(l,place);h.assertTrue(a!=null,"Holloway is in the hall");
            var d=Vec3.atBottomCenterOf(front).subtract(Vec3.atBottomCenterOf(spot));float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
            a.moveTo(spot.getX()+.5,spot.getY(),spot.getZ()+.5,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);look(p,a.getEyePosition());
            h.runAfterDelay(10,()->{
                h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(m->m.contains(HollowayHallTexts.HANDS)),"he has seen them, and wants their hands");
                press(p,foot,r.facing(),false,false);h.assertFalse(shut(l,foot),"they open the cupboard, the stick in their hand");put(p,foot);
                press(p,foot,r.facing(),true,true);h.assertTrue(shut(l,foot),"and ease it shut on themselves, crouched, the stick still in their hand");
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                h.runAfterDelay(HallWalkers.HANDS+20,()->{
                    h.assertTrue(Talk.lines(p).stream().noneMatch(m->m.contains(HollowayHallTexts.GO_ON)),"hands he cannot see are not counted, however empty");
                    h.assertTrue(a.gesture()==HollowayHalls.AIM,"he holds the crossbow up");
                    var to=Vec3.atBottomCenterOf(front).subtract(a.position());float want=(float)Math.toDegrees(Math.atan2(-to.x,to.z));
                    h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(a.getYRot()-want))<35,"on where he last had them");
                    h.assertFalse(HallWalkers.leaving(place),"and waits a while");
                    h.runAfterDelay(HollowayHalls.LOST+20,()->{
                        h.assertTrue(HallWalkers.leaving(place)||HallWalkers.walker(l,place)==null,"then he backs out");
                        h.assertTrue(Talk.lines(p).stream().noneMatch(m->m.contains(HollowayHallTexts.GO_ON)),"having told them nothing");
                        HallWalkers.clearAll();a.discard();h.succeed();
                    });
                });
            });
        });
    }

    /**
     * Johnny comes for a reader's wrist. They step into the cupboard and ease it shut before he reaches them: he goes to where he
     * last had them, stands looking one way and the other, and goes, and their wrist is never taken.
     */
    @GameTest(template="empty",batch="house_cover_johnny",timeoutTicks=3000)
    public static void johnnyLooksForAReaderWhoHidesAndGoes(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.STRAIGHT_HALL;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);var r=HouseSets.recess(place);var foot=b.offset(r.rel());var front=b.offset(r.front());
            var spot=farthest(l,front,r.facing().getClockWise(),r.facing().getCounterClockWise(),5,6);h.assertTrue(spot!=null,"there is hall for him to come down");
            var p=reader(h,f,"cover_johnny",22,front);
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.COVER;HallWalkers.onArrive(p,place);
            var a=HallWalkers.walker(l,place);h.assertTrue(a!=null&&HallWalkers.mode(place)==HallWalkers.Mode.COVER,"Johnny is in the hall to cover them");
            a.moveTo(spot.getX()+.5,spot.getY(),spot.getZ()+.5,a.getYRot(),0);look(p,a.getEyePosition());
            h.runAfterDelay(3,()->{
                h.assertTrue(work(l,p,foot,true),"they ease the cupboard open");put(p,foot);
                h.assertTrue(work(l,p,foot,true),"and shut on themselves before he is there");
                h.runAfterDelay(60,()->{
                    h.assertTrue(a.position().distanceTo(Vec3.atBottomCenterOf(front))<2.5&&!HallWalkers.leaving(place),"he has come to where he last had them: "+a.position());
                    h.runAfterDelay(HallWalkers.GO+HallWalkers.LOOK,()->{
                        h.assertTrue(HallWalkers.leaving(place)||HallWalkers.walker(l,place)==null,"and, not finding them, he goes");
                        h.assertTrue(!p.hasEffect(MobEffects.BLINDNESS)&&Truant.record(p.server,p.getUUID()).getInt("Covered")==0,"their wrist was never taken");
                        HallWalkers.clearAll();a.discard();h.succeed();
                    });
                });
            });
        });
    }

    /**
     * Johnny following from a corner, leaning out round a pillar to leer at a reader. They step into the cupboard and ease it shut:
     * he gives up his corner, goes to where he last had them, looks, and goes, as he does following in the open.
     */
    @GameTest(template="empty",batch="house_cover_lurk",timeoutTicks=3000)
    public static void johnnyAtHisCornerLosesAReaderWhoHides(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.STRAIGHT_HALL;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);var r=HouseSets.recess(place);var foot=b.offset(r.rel());var front=b.offset(r.front());
            // A pillar down the hall from them to keep behind.
            for(int y=0;y<2;y++)l.setBlock(b.offset(0,y,-19),Blocks.STONE.defaultBlockState(),3);
            // Looking at the cupboard, away from the hall, so he can be simply there.
            var p=reader(h,f,"cover_lurk",22,front);look(p,Vec3.atCenterOf(foot));
            HallWalkers.force=true;HallWalkers.forceWho=Who.TRUANT;HallWalkers.forceMode=HallWalkers.Mode.FOLLOW;HallWalkers.onArrive(p,place);
            var a=HallWalkers.walker(l,place);h.assertTrue(a!=null&&HallWalkers.mode(place)==HallWalkers.Mode.FOLLOW,"Johnny is in the hall, following them");
            GroupSweepTests.until(h,()->a.gesture()==Truant.PEEK&&HallWalkers.corner(place)!=null,600,()->"he keeps behind a corner, leaning out: corner "+HallWalkers.corner(place)+", he is at "+a.position()+", gesture "+a.gesture(),()->{
                h.assertTrue(HallWalkers.sight(l,p.getEyePosition(),HallWalkers.poke(place)),"leaning out, he has them in his sight");
                h.assertTrue(work(l,p,foot,true),"they ease the cupboard open");put(p,foot);
                h.assertTrue(work(l,p,foot,true),"and shut on themselves");
                h.runAfterDelay(20,()->{
                    h.assertTrue(HallWalkers.corner(place)==null,"behind a shut door they are lost to him, and he gives up his corner");
                    h.runAfterDelay(HallWalkers.GO+HallWalkers.LOOK+20,()->{
                        h.assertTrue(HallWalkers.leaving(place)||HallWalkers.walker(l,place)==null,"and, not finding them where he had them, he goes");
                        HallWalkers.clearAll();a.discard();h.succeed();
                    });
                });
            });
        });
    }

    /**
     * The pillar hall's table. Under it without the hides' lesson, a reader is anyone's to see. With it, Holloway coming close does
     * not see them, though nothing else is between them; it is spent there, holds until they get up, and does not hide them again.
     */
    @GameTest(template="empty",batch="house_cover_table",timeoutTicks=3000)
    public static void underTheTableOnlyTheReaderWhoEarnedItIsHidden(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.PILLAR_HALL;
        HouseSetsTests.each(h,f,List.of(place),0,q->{},()->{
            var l=f.in;var b=f.base(place);var table=b.offset(-2,0,-12);
            h.assertTrue(HallFurnitureBlock.is(l.getBlockState(table),Kind.HALL_TABLE),"the pillar hall's table stands where it was planned");
            var p=reader(h,f,"cover_table",HallWalkers.HOLLOWAY_FROM,b.offset(-2,0,-13));
            hand(p,table,Direction.NORTH,.8,true);
            h.assertTrue(p.getPose()==Pose.SWIMMING&&p.blockPosition().equals(table)&&HouseHiding.underTable(p),"a crouched hand on the apron at its side puts the reader under it");
            h.assertFalse(HouseHiding.unseen(p),"without the hides' lesson, under a table is no hiding");
            h.assertTrue(HouseAbilities.earn(l.getServer(),p.getUUID(),Ability.HID_UNDER)&&HouseHiding.unseen(p)&&!HouseHiding.spent(p),"with it, it is");
            HallWalkers.force=true;HallWalkers.forceWho=Who.HOLLOWAY;HallWalkers.onArrive(p,place);
            var a=HallWalkers.walker(l,place);h.assertTrue(a!=null,"Holloway is in the hall");
            // Close, in the open, with nothing between his eyes and theirs.
            BlockPos spot=null;
            for(int dx=-5;dx<=5&&spot==null;dx++)for(int dz=-5;dz<=5&&spot==null;dz++){var c=table.offset(dx,0,dz);double dd=dx*dx+dz*dz;
                if(dd<9||dd>25||!clear(l,c)||!eye(l,c).hasLineOfSight(p))continue;spot=c;}
            h.assertTrue(spot!=null,"there is open floor near the table with a clear sight under it");
            var to=p.getEyePosition().subtract(Vec3.atBottomCenterOf(spot));float yaw=(float)Math.toDegrees(Math.atan2(-to.x,to.z));
            a.moveTo(spot.getX()+.5,spot.getY(),spot.getZ()+.5,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);
            h.assertTrue(a.hasLineOfSight(p),"nothing but the hiding is between them");
            NativeTestPlayers.messages(p);
            for(int i=0;i<5;i++)HallWalkers.tickAll(l.getServer());
            h.assertTrue(NativeTestPlayers.messages(p).stream().noneMatch(m->m.contains(HollowayHallTexts.HANDS)),"he does not see them");
            h.assertTrue(HouseHiding.spent(p)&&HouseAbilities.times(f.data(),p.getUUID(),Ability.HID_UNDER)==1&&HouseAbilities.left(f.data(),p.getUUID(),Ability.HID_UNDER)==0,"passing that close, the lesson is spent, there");
            for(int i=0;i<5;i++)HallWalkers.tickAll(l.getServer());
            h.assertTrue(HouseHiding.unseen(p)&&NativeTestPlayers.messages(p).stream().noneMatch(m->m.contains(HollowayHallTexts.HANDS)),"and holds while they lie still");
            p.setForcedPose(null);p.setPose(Pose.STANDING);put(p,b.offset(-2,0,-13));
            h.assertFalse(HouseHiding.unseen(p),"up, they are anyone's to see");
            hand(p,table,Direction.NORTH,.8,true);
            h.assertTrue(HouseHiding.underTable(p)&&!HouseHiding.unseen(p),"and under it again, it does not hide them twice");
            HallWalkers.clearAll();a.discard();p.setForcedPose(null);
            h.succeed();
        });
    }

    /**
     * The dark fork and the dark maze: each niche is at a real dead end, the way back open behind the reader and the wall solid at
     * its end. A hand on that wall finds what is there; the knotted cord is taken crouched, once, and after that the ledge is bare.
     * Walked up against the wall there and facing it, the reader is told once there is a gap in it.
     */
    @GameTest(template="empty",batch="house_cover_dark",timeoutTicks=6000)
    public static void aHandInTheDarkFindsTheNiches(GameTestHelper h){
        var f=fixture(h);
        HouseSetsTests.each(h,f,List.of(LabyrinthPlace.DARK_FORK,LabyrinthPlace.DARK_MAZE),0,q->{},()->{
            var l=f.in;var p=reader(h,f,"cover_dark",0,f.base(LabyrinthPlace.DARK_FORK));
            var cord=DomesticRegistry.find("knotted_cord");
            for(var n:HouseDrawers.NICHES){
                var b=f.base(n.place());var floor=b.offset(n.floor());var wall=floor.relative(n.wall());
                h.assertTrue(clear(l,floor)&&clear(l,floor.relative(n.wall().getOpposite())),n.place().id()+" "+n.floor().toShortString()+": a dead end, the way back open");
                h.assertTrue(l.getBlockState(wall).isCollisionShapeFullBlock(l,wall)&&l.getBlockState(wall.above()).isCollisionShapeFullBlock(l,wall.above()),n.place().id()+" "+n.floor().toShortString()+": the wall solid at its end");
                put(p,floor);look(p,Vec3.atCenterOf(wall));NativeTestPlayers.messages(p);
                hand(p,wall,n.wall().getOpposite(),.9,false);
                var want=n.find().thing()==null?n.find().line():n.find().line()+HouseDrawers.TAKE;
                h.assertTrue(NativeTestPlayers.messages(p).contains(want),n.place().id()+" "+n.floor().toShortString()+": a hand on the wall finds it: "+want);
                if(n.find().thing()==null)continue;
                hand(p,wall,n.wall().getOpposite(),.9,true);
                h.assertTrue(p.getInventory().countItem(cord)==1&&NativeTestPlayers.messages(p).contains(HouseDrawers.TAKEN),"the cord is taken crouched");
                hand(p,wall,n.wall().getOpposite(),.9,true);
                h.assertTrue(p.getInventory().countItem(cord)==1&&NativeTestPlayers.messages(p).contains(n.find().after()),"once; after that the ledge is bare");
                // The server never sees a walker collide: the reader's own game stops them flush with the wall, and sends that.
                put(p,floor);look(p,Vec3.atCenterOf(wall));HouseDrawers.feel(p);
                h.assertFalse(NativeTestPlayers.messages(p).contains(HouseDrawers.GAP),"a step off the wall, nothing");
                put(p,Vec3.atBottomCenterOf(floor).add(n.wall().getStepX()*.2,0,n.wall().getStepZ()*.2));look(p,Vec3.atCenterOf(wall));
                h.assertFalse(p.horizontalCollision,"nothing is colliding, as far as the server knows");
                HouseDrawers.feel(p);
                h.assertTrue(NativeTestPlayers.messages(p).contains(HouseDrawers.GAP),"walked up against it, facing it, they are told there is a gap");
                HouseDrawers.feel(p);
                h.assertFalse(NativeTestPlayers.messages(p).contains(HouseDrawers.GAP),"once");
            }
            h.succeed();
        });
    }

    /**
     * A hall's cupboard or bench off the House's own ground (as one is when a story's strip copies the vestibule it stands in) answers
     * no hand: the cupboard does not open, and the bench is not sat on.
     */
    @GameTest(template="empty",batch="house_cover_copy",timeoutTicks=200)
    public static void offTheHousesOwnGroundAHallsPiecesAnswerNoHand(GameTestHelper h){
        var f=fixture(h);var l=h.getLevel();var door=h.absolutePos(new BlockPos(1,1,1));var bench=door.east(2);
        for(var at:List.of(door,bench))l.setBlock(at.below(),Blocks.STONE.defaultBlockState(),3);
        LabyrinthBuilder.placeDoor(l,door,Direction.SOUTH,OrdinaryHallRegistry.CUPBOARD_DOOR.get());
        l.setBlock(bench,HallFurnitureBlock.state(Kind.SHOE_BENCH,Direction.SOUTH,0),3);
        var p=NativeTestPlayers.survival(h,"cover_copy");f.players.add(p);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.teleportTo(l,door.getX()+1.5,door.getY(),door.getZ()+1.5,180,0);p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);
        h.assertTrue(l.getBlockState(door).getBlock() instanceof CupboardDoorBlock&&shut(l,door),"a hall's cupboard door, shut, off the House's own ground");
        p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atBottomCenterOf(door).add(0,.5,.5),Direction.SOUTH,door,false));
        h.assertTrue(shut(l,door),"does not open for a hand");
        h.assertFalse(HouseSitting.sit(p,bench)||p.isPassenger(),"and a hall's bench there is not sat on");
        h.succeed();
    }
}
