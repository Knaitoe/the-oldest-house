package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.Kind;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.828 (the owner: "With the camp - do you see how much unused space the architecture has? There should be bunk beds and more camp
 * paraphernalia"): Camp Blood's cabins are full of two-tier bunks and the things a summer camp is full of, and all of it can be used.
 * Nothing of it stands in the way of the reader, or of the man who walks the camp's rounds.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary")
@PrefixGameTestTemplate(false)
public final class CampCabinTests {
    private static final LabyrinthPlace CAMP=LabyrinthPlace.CAMP_BLOOD;
    /** The two-tier bunks of Cabins One to Six. */
    private static final int[] BUNKS={6,8,6,4,6,8};
    private static LiteraryTests.Fixture active;
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="literary_camp_cabins") public static void cabinsDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_shell") public static void shellDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_grounds") public static void groundsDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_bunk") public static void bunkDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_trunks") public static void trunksDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_rounds") public static void roundsDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_order") public static void orderDone(ServerLevel l){close();}
    @AfterBatch(batch="literary_camp_lures") public static void luresDone(ServerLevel l){close();}

    private static BlockPos center(int cabin){return new BlockPos(cabin<3?-20:20,0,new int[]{-26,-57,-83}[cabin%3]);}
    /** The first cell inside a cabin's door, and the spot its rounds bring him to. */
    private static BlockPos threshold(int cabin){return center(cabin).offset(cabin<3?7:-7,0,0);}
    private static BlockPos stop(int cabin){return CampSession.PERIODS.get(cabin<3?2:3).walk().stream().filter(p->CampThings.cabin(p)==cabin).findFirst().orElseThrow();}
    private static void camp(GameTestHelper h,Consumer<LiteraryTests.Fixture> check){
        var f=new LiteraryTests.Fixture(h);active=f;f.build(CAMP);f.chunks.hold(f.out,IndianLakeRooms.bounds(f.base(CAMP),CAMP));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp is resident")).thenExecute(()->check.accept(f));}
    private static BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.out.getBlockState(f.base(CAMP).offset(rel));}
    /** Every cell inside a cabin's walls, three high. */
    private static List<BlockPos> inside(int cabin){var out=new ArrayList<BlockPos>();var c=center(cabin);for(var p:BlockPos.betweenClosed(c.offset(-7,0,-6),c.offset(7,2,6)))out.add(p.immutable());return out;}
    private static List<BlockPos> all(LiteraryTests.Fixture f,int cabin,Kind kind){return inside(cabin).stream().filter(p->CampFittingBlock.is(at(f,p),kind)).toList();}
    private static BlockPos anywhere(LiteraryTests.Fixture f,Kind kind){var r=CAMP.room();for(var p:BlockPos.betweenClosed(r.minX(),0,r.minZ(),r.maxX(),3,0))if(CampFittingBlock.is(at(f,p),kind))return p.immutable();return null;}
    private static String say(BlockPos p){return p==null?"nowhere":p.toShortString();}
    /** Whether a standing reader fits in this cell of the ground floor. */
    private static boolean free(LiteraryTests.Fixture f,BlockPos rel){var foot=Vec3.atBottomCenterOf(f.base(CAMP).offset(rel));
        return !at(f,rel.below()).getCollisionShape(f.out,f.base(CAMP).offset(rel.below())).isEmpty()&&f.out.noCollision(new AABB(foot.x-.3,foot.y+.001,foot.z-.3,foot.x+.3,foot.y+1.8,foot.z+.3));}
    /** Where one can walk to from here without leaving this box. */
    private static Set<BlockPos> walked(LiteraryTests.Fixture f,BlockPos from,BlockPos lo,BlockPos hi){var out=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();if(free(f,from)){out.add(from);next.add(from);}
        while(!next.isEmpty()){var n=next.remove();for(var d:Direction.Plane.HORIZONTAL){var to=n.relative(d);
            if(to.getX()<lo.getX()||to.getX()>hi.getX()||to.getZ()<lo.getZ()||to.getZ()>hi.getZ()||out.contains(to)||!free(f,to))continue;out.add(to);next.add(to);}}return out;}
    /** Whether one can still get from here to there over these cells when somebody stands in this one. */
    private static boolean past(Set<BlockPos> floor,BlockPos from,BlockPos to,BlockPos barred){var seen=new HashSet<>(List.of(from));var next=new ArrayDeque<>(List.of(from));
        while(!next.isEmpty()){var n=next.remove();if(n.equals(to))return true;for(var d:Direction.Plane.HORIZONTAL){var q=n.relative(d);if(!q.equals(barred)&&floor.contains(q)&&seen.add(q))next.add(q);}}return false;}
    private static void use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel,BlockPos stand){var b=f.base(CAMP);p.moveTo(b.getX()+stand.getX()+.5,b.getY()+stand.getY(),b.getZ()+stand.getZ()+.5);p.setDeltaMovement(Vec3.ZERO);
        var at=b.offset(rel);f.look(p,at);p.gameMode.useItemOn(p,f.out,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.UP,at,false));}
    /** A free cell of this cabin's floor within a hand's reach of the thing. */
    private static BlockPos beside(LiteraryTests.Fixture f,int cabin,BlockPos rel){var c=center(cabin);return walked(f,threshold(cabin),c.offset(-7,0,-6),c.offset(7,0,6)).stream().min(Comparator.comparingDouble(p->p.distSqr(rel))).orElse(c);}
    private static LiteraryActor man(LiteraryTests.Fixture f){var w=LiteraryVignettes.shared(f.data(),CAMP);return w.hasUUID("Killer")&&f.out.getEntity(w.getUUID("Killer")) instanceof LiteraryActor a?a:null;}
    private static void stand(LiteraryTests.Fixture f,LiteraryActor a,BlockPos rel){var b=f.base(CAMP);a.moveTo(b.getX()+rel.getX()+.5,b.getY()+rel.getY(),b.getZ()+rel.getZ()+.5);a.setDeltaMovement(Vec3.ZERO);}
    private static double away(LiteraryTests.Fixture f,LiteraryActor a,BlockPos rel){var to=Vec3.atBottomCenterOf(f.base(CAMP).offset(rel));return Math.hypot(a.getX()-to.x,a.getZ()-to.z);}
    /** Crouched under a bough at the gate, still: neither seen nor heard by him. */
    private static void hide(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(CAMP);p.closeContainer();p.stopRiding();p.setShiftKeyDown(true);p.setForcedPose(Pose.CROUCHING);p.setPose(Pose.CROUCHING);p.refreshDimensions();
        p.moveTo(b.getX()-29.5,b.getY(),b.getZ()-5.5);p.setDeltaMovement(Vec3.ZERO);f.out.setBlock(p.blockPosition().above(),HouseBlocks.FOREST_COVER.get().defaultBlockState(),3);}

    @GameTest(template="empty",batch="literary_camp_cabins",timeoutTicks=4800)
    public static void everyCabinIsFullOfBunksAndLeavesNoGreatEmptyFloor(GameTestHelper h){camp(h,f->{
        var faults=new ArrayList<String>();
        for(int n=0;n<6;n++){var c=center(n);String who="Cabin "+(n+1);var heads=all(f,n,Kind.LOW_HEAD);
            if(heads.size()!=BUNKS[n])faults.add(who+" has "+heads.size()+" bunks of "+BUNKS[n]);
            var in0=threshold(n);var floor=walked(f,in0,c.offset(-7,0,-6),c.offset(7,0,6));
            for(var head:heads){var s=at(f,head);var in=s.getValue(CampFittingBlock.FACING);var foot=head.relative(in.getOpposite());
                if(!CampFittingBlock.is(at(f,foot),Kind.LOW_FOOT)||!CampFittingBlock.is(at(f,head.above()),Kind.TOP_HEAD)||!CampFittingBlock.is(at(f,foot.above()),Kind.TOP_FOOT)
                        ||at(f,foot).getValue(CampFittingBlock.FACING)!=in||at(f,head.above()).getValue(CampFittingBlock.FACING)!=in||at(f,foot.above()).getValue(CampFittingBlock.FACING)!=in)faults.add(who+": half a bunk at "+say(head));
                if(at(f,head.relative(in)).getCollisionShape(f.out,f.base(CAMP).offset(head.relative(in))).isEmpty())faults.add(who+": a pillow against nothing at "+say(head));
                var ladder=List.of(in.getClockWise(),in.getCounterClockWise()).stream().filter(d->CampFittingBlock.is(at(f,foot.relative(d)),Kind.LADDER)).toList();
                if(ladder.size()!=1)faults.add(who+": "+ladder.size()+" ladders to the bunk at "+say(head));
                else{var side=foot.relative(ladder.get(0));if(!CampFittingBlock.is(at(f,side.above()),Kind.LADDER)||at(f,side).getValue(CampFittingBlock.FACING)!=ladder.get(0)||!floor.contains(side))faults.add(who+": a ladder nobody can climb at "+say(side));}
                if(List.of(in.getClockWise(),in.getCounterClockWise()).stream().noneMatch(d->floor.contains(head.relative(d))))faults.add(who+": no way under the bunk at "+say(head));
            }
            // Nothing is walled in: whatever floor is free can be walked to from the door.
            for(var p:BlockPos.betweenClosed(c.offset(-7,0,-6),c.offset(7,0,6)))if(free(f,p)&&!floor.contains(p))faults.add(who+": a pocket nobody can walk to at "+say(p));
            if(!floor.contains(stop(n)))faults.add(who+": he cannot walk in to where he inspects it from, "+say(stop(n)));
            // And nobody is cornered by furniture: wherever in the cabin he stands, there is another way from its far end to the door.
            var far=floor.stream().min(Comparator.<BlockPos>comparingDouble(p->p.distSqr(c.offset(c.getX()<0?-6:6,0,0)))).orElse(in0);
            var barred=floor.stream().filter(p->!p.equals(in0)&&!p.equals(far)&&!past(floor,far,in0,p)).sorted().toList();if(!barred.isEmpty())faults.add(who+": one way only from "+say(far)+" to the door, past "+barred);
            // The rooms are lived in: no bare square of floor more than three blocks wide.
            var bare=new HashSet<BlockPos>();for(var p:BlockPos.betweenClosed(c.offset(-7,0,-6),c.offset(7,0,6)))if(at(f,p).isAir()&&at(f,p.above()).isAir())bare.add(p.immutable());int widest=0;BlockPos corner=null;
            for(var p:bare)for(int w=1;w<=13;w++){boolean whole=true;for(int dx=0;dx<w&&whole;dx++)for(int dz=0;dz<w&&whole;dz++)whole=bare.contains(p.offset(dx,0,dz));if(!whole)break;if(w>widest){widest=w;corner=p;}}
            if(widest>3)faults.add(who+": an empty floor "+widest+" blocks square from "+say(corner)+" (from its middle "+say(corner.subtract(c))+")");
        }
        h.assertTrue(faults.isEmpty(),faults.size()+" faults: "+String.join("; ",faults));h.succeed();
    });}

    /** Seen from the road or from inside: a gable's boards had shown through the roof in rows of squares, the windows stood in a block's width of raw timber, and the wall posts wore planks for a head. */
    @GameTest(template="empty",batch="literary_camp_shell",timeoutTicks=4800)
    public static void theCabinsAreRoofedInOnePieceAndTheirWindowsAreFramed(GameTestHelper h){camp(h,f->{
        ScenePolish.polishOnce(f.out,f.origin,CAMP);var faults=new ArrayList<String>();var b=f.base(CAMP);
        for(int n=0;n<6;n++){var c=center(n);String who="Cabin "+(n+1);var through=new ArrayList<String>();Block cover=null;
            for(int dx=-9;dx<=9;dx++)for(int dz=-8;dz<=8;dz++){int y=16;while(y>4&&(at(f,c.offset(dx,y,dz)).isAir()||at(f,c.offset(dx,y,dz)).is(net.minecraft.tags.BlockTags.LEAVES)))y--;var top=at(f,c.offset(dx,y,dz));
                if(top.is(Blocks.BRICKS)||top.is(Blocks.BRICK_WALL)||dx==0&&top.is(Blocks.STRIPPED_SPRUCE_LOG)||top.is(net.minecraft.tags.BlockTags.LOGS)&&y>12)continue;
                if(cover==null)cover=top.getBlock();if(!top.is(cover)||!(cover instanceof SlabBlock))through.add(say(c.offset(dx,y,dz))+" "+top.getBlock().getDescriptionId());}
            if(!through.isEmpty())faults.add(who+": its roof is broken by "+through.size()+" others, "+through.subList(0,Math.min(3,through.size())));
            for(int y=0;y<5;y++){for(int dx=-8;dx<=8;dx++)for(int dz:new int[]{-7,7})wall(f,c.offset(dx,y,dz),who,faults);for(int dz=-6;dz<=6;dz++)for(int dx:new int[]{-8,8})wall(f,c.offset(dx,y,dz),who,faults);}
            for(int dx=-2;dx<=2;dx++)for(int y=1;y<=4;y++){var s=at(f,c.offset(dx,y,-7));boolean pane=Math.abs(dx)<2&&(y==2||y==3),corner=Math.abs(dx)==2&&(y==1||y==4);
                if(pane?!s.is(Blocks.GLASS_PANE):corner?!s.is(LiteraryRegistry.CAMP_DECOR.get()):!CampFittingBlock.is(s,Kind.CASING))faults.add(who+": its window is not framed at "+say(c.offset(dx,y,-7))+", "+s);}
        }
        h.assertTrue(faults.isEmpty(),faults.size()+" faults: "+String.join("; ",faults.subList(0,Math.min(24,faults.size()))));h.succeed();
    });}
    /** Boards, posts, the casing and the panes of a window, the door in its frame: nothing else is in a cabin's walls. */
    private static void wall(LiteraryTests.Fixture f,BlockPos rel,String who,List<String> faults){var s=at(f,rel);
        if(!(s.is(LiteraryRegistry.CAMP_DECOR.get())||s.is(Blocks.STRIPPED_DARK_OAK_LOG)||s.is(Blocks.SPRUCE_LOG)||CampFittingBlock.is(s,Kind.CASING)||s.is(Blocks.GLASS_PANE)||s.getBlock() instanceof DoorBlock))faults.add(who+": "+s.getBlock().getDescriptionId()+" in the wall at "+say(rel));}

    /** The clotheslines had ended a hand short of their posts, no porch had the light it was meant to have, and ferns grew in the fire ring, on the ways to the doors and, in single squares of moss, everywhere. */
    @GameTest(template="empty",batch="literary_camp_grounds",timeoutTicks=4800)
    public static void thePorchesAreLitTheLinesAreTiedAndTheGroundIsTrodden(GameTestHelper h){camp(h,f->{
        ScenePolish.polishOnce(f.out,f.origin,CAMP);var faults=new ArrayList<String>();var b=f.base(CAMP);var r=CAMP.room();int lines=0,moss=0;
        for(int n=0;n<6;n++){var light=center(n).offset(n<3?10:-10,2,0);if(!at(f,light).is(Blocks.LANTERN))faults.add("no light over the porch of Cabin "+(n+1));}
        for(var cell:BlockPos.betweenClosed(r.minX()+1,0,r.minZ()+1,r.maxX()-1,5,-2)){var rel=cell.immutable();var s=at(f,rel);
            if(CampFittingBlock.is(s,Kind.LINE)){lines++;var axis=s.getValue(CampFittingBlock.FACING).getClockWise().getAxis();
                for(var way:Direction.values()){if(way.getAxis()!=axis)continue;var on=rel.relative(way);var next=at(f,on);if(CampFittingBlock.is(next,Kind.LINE)||next.isFaceSturdy(f.out,b.offset(on),way.getOpposite()))continue;
                    var post=next.getCollisionShape(f.out,b.offset(on)).toAabbs();boolean tied=DrawnShapes.of(s).orElseThrow().stream().anyMatch(rope->post.stream().anyMatch(a->a.move(way.getStepX(),0,way.getStepZ()).inflate(.03).intersects(rope)));
                    if(!tied)faults.add("a line that ends in the air at "+say(rel)+", beside "+next.getBlock().getDescriptionId());}}
            boolean carpet=s.is(Blocks.MOSS_CARPET);if(!carpet&&!s.is(Blocks.SHORT_GRASS)&&!s.is(Blocks.FERN)&&!s.is(Blocks.DEAD_BUSH))continue;int x=rel.getX(),z=rel.getZ();var under=at(f,rel.below());
            if(under.is(Blocks.SAND)&&Math.abs(x)>2&&Math.abs(x)<=10)faults.add("a plant on the way to a door at "+say(rel));
            if(x>=4&&x<=8&&z>=-47&&z<=-43)faults.add("a plant in the fire ring at "+say(rel));
            if(carpet&&(under.is(Blocks.PODZOL)||under.is(Blocks.COARSE_DIRT)||under.is(Blocks.SAND))){moss++;boolean alone=true;for(var d:Direction.Plane.HORIZONTAL)alone&=!at(f,rel.relative(d)).is(Blocks.MOSS_CARPET);if(alone)faults.add("one square of moss like a doormat at "+say(rel));}}
        for(int x=5;x<=7;x++)for(int z=-46;z<=-44;z++)if(x!=6||z!=-45){if(!at(f,new BlockPos(x,-1,z)).is(at(f,new BlockPos(6,-1,-46)).getBlock()))faults.add("the fire's floor is laid in squares of two kinds at "+x+", "+z);if(!CampFittingBlock.is(at(f,new BlockPos(x,0,z)),Kind.FIRESTONE))faults.add("the fire has no ring at "+x+", "+z);}
        for(int y=0;y<5;y++)for(int x=5;x<=11;x++)for(int z=-74;z<=-66;z++)if((x==5||x==11||z==-74||z==-66)&&at(f,new BlockPos(x,y,z)).is(Blocks.DARK_OAK_PLANKS))faults.add("a dark board in the mess hall's wall at "+x+", "+y+", "+z);
        h.assertTrue(faults.isEmpty(),faults.size()+" faults: "+String.join("; ",faults.subList(0,Math.min(60,faults.size()))));
        h.assertTrue(lines>=60&&moss>=12,"there are lines and moss to look at: "+lines+", "+moss);h.succeed();
    });}

    @GameTest(template="empty",batch="literary_camp_bunk",timeoutTicks=4800)
    public static void aReaderClimbsToTheTopBunkAndLiesUnderTheLowerOne(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var heads=all(f,0,Kind.LOW_HEAD);h.assertTrue(!heads.isEmpty(),"there is a bunk to climb");
        var head=heads.get(0);var in=at(f,head).getValue(CampFittingBlock.FACING);var foot=head.relative(in.getOpposite());
        var side=List.of(in.getClockWise(),in.getCounterClockWise()).stream().filter(d->CampFittingBlock.is(at(f,foot.relative(d)),Kind.LADDER)).findFirst().orElseThrow();
        var p=f.player("camp_bunk_reader",CAMP);p.setInvulnerable(true);var start=foot.relative(side);p.setNoGravity(false);
        p.moveTo(b.getX()+start.getX()+.5,b.getY(),b.getZ()+start.getZ()+.5);p.setYRot(side.getOpposite().toYRot());p.setDeltaMovement(Vec3.ZERO);
        final boolean[] going={true};h.onEachTick(()->{if(active==f&&going[0])p.travel(new Vec3(0,0,1));});
        h.startSequence().thenWaitUntil(()->h.assertTrue(p.getY()>=b.getY()+1.98&&foot.equals(BlockPos.containing(p.getX()-b.getX(),0,p.getZ()-b.getZ())),"climbing the ladder brings the reader onto the upper tier: "+p.position().subtract(Vec3.atLowerCornerOf(b))+" for "+say(foot)))
        .thenExecute(()->{going[0]=false;p.setDeltaMovement(Vec3.ZERO);h.assertTrue(f.out.noCollision(p,p.getBoundingBox()),"with room to stand up there");
            // On the lower mattress, under the upper tier: that hides nobody.
            p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);p.refreshDimensions();p.moveTo(b.getX()+foot.getX()+.5,b.getY()+1,b.getZ()+foot.getZ()+.5);
            h.assertTrue(!CampBedCrawl.under(p),"the upper tier is nobody's hiding place");p.setForcedPose(null);p.setPose(Pose.STANDING);p.refreshDimensions();
            // Beside the pillow end, where the side is open: a hand on the bunk, and the reader is down and can go in under it.
            var open=List.of(in.getClockWise(),in.getCounterClockWise()).stream().map(head::relative).filter(q->free(f,q)).findFirst().orElseThrow();
            use(f,p,head,open);h.assertTrue(p.getForcedPose()==Pose.SWIMMING&&p.getBbHeight()<.7,"a hand on the lower tier and the reader is down on the floor");
            p.setYRot((float)Math.toDegrees(Math.atan2(-(head.getX()-open.getX()),head.getZ()-open.getZ())));going[0]=true;})
        .thenWaitUntil(()->h.assertTrue(CampBedCrawl.under(p)&&head.equals(BlockPos.containing(p.getX()-b.getX(),0,p.getZ()-b.getZ())),"and crawls in under the mattress: "+p.position().subtract(Vec3.atLowerCornerOf(b))))
        .thenExecute(()->{going[0]=false;p.setDeltaMovement(Vec3.ZERO);h.assertTrue(f.out.noCollision(p,p.getBoundingBox()),"the low body fits there");
            CampBedCrawl.clear(p);
            // And whatever is made to be sat on is sat on.
            var bench=all(f,0,Kind.BENCH);h.assertTrue(!bench.isEmpty(),"there is a bench in the cabin");use(f,p,bench.get(0),beside(f,0,bench.get(0)));
            h.assertTrue(p.getVehicle() instanceof SeatEntity,"a reader sits down on the bench");p.stopRiding();h.succeed();});
    });}

    @GameTest(template="empty",batch="literary_camp_trunks",timeoutTicks=4800)
    public static void everyTrunkOpensAndOneInEachCabinHoldsTheLetterHome(GameTestHelper h){camp(h,f->{
        var p=f.player("camp_trunk_reader",CAMP);p.setInvulnerable(true);var b=f.base(CAMP);var faults=new ArrayList<String>();
        for(int n=0;n<6;n++){int letters=0;var trunks=all(f,n,Kind.TRUNK);String who="Cabin "+(n+1);if(trunks.size()<3)faults.add(who+" has "+trunks.size()+" trunks");
            for(var t:trunks){var stand=beside(f,n,t);if(stand.distSqr(t)>5)faults.add(who+": nobody can get at the trunk at "+say(t));
                NativeTestPlayers.messages(p);use(f,p,t,stand);NativeTestPlayers.flush(p);
                if(!at(f,t).getValue(CampFittingBlock.ON))faults.add(who+": the lid stays down at "+say(t));
                boolean letter=p.containerMenu instanceof LiteraryVignettes.Pages;var said=NativeTestPlayers.messages(p);
                if(letter){letters++;var title=((LiteraryVignettes.Pages)p.containerMenu).original().getHoverName().getString();if(!title.equals("Letter home")||!f.own(p,CAMP).contains("Original_Letter"+n))faults.add(who+": its trunk holds "+title);p.closeContainer();}
                else if(said.stream().allMatch(String::isBlank))faults.add(who+": an open trunk with nothing to be seen in it at "+say(t));
                use(f,p,t,stand);if(at(f,t).getValue(CampFittingBlock.ON))faults.add(who+": the lid does not come down at "+say(t));p.closeContainer();}
            if(letters!=1)faults.add(who+": "+letters+" letters home");}
        // The ping-pong table, from whichever end: the ball is off it, and stays off. A chair is for sitting in.
        var ball=all(f,0,Kind.PINGPONG).stream().filter(q->at(f,q).getValue(CampFittingBlock.STAGE)==1).findFirst().orElse(null);if(ball==null)faults.add("Cabin 1 has no ping-pong table");
        else for(int stage:new int[]{5,0}){var hand=all(f,0,Kind.PINGPONG).stream().filter(q->at(f,q).getValue(CampFittingBlock.STAGE)==stage).findFirst().orElseThrow();NativeTestPlayers.messages(p);use(f,p,hand,beside(f,0,hand));NativeTestPlayers.flush(p);
            if(!at(f,ball).getValue(CampFittingBlock.ON)||NativeTestPlayers.messages(p).stream().allMatch(String::isBlank))faults.add("the ball stays where it is for a hand on the table's cell "+stage);}
        var chair=all(f,0,Kind.CHAIR);if(chair.isEmpty())faults.add("Cabin 1 has no chair");else{use(f,p,chair.get(0),beside(f,0,chair.get(0)));if(!(p.getVehicle() instanceof SeatEntity))faults.add("nobody can sit in the chair at "+say(chair.get(0)));p.stopRiding();}
        // The three journals: one of them on the floor beside a bunk with its blanket let down, where it was written.
        int i=0;for(int n:new int[]{0,4,2}){var c=center(n);BlockPos found=null;for(var q:inside(n))if(CampFittingBlock.is(at(f,q),Kind.NOTEBOOK)||at(f,q).is(LiteraryRegistry.CAMP_SESSION.get())&&at(f,q).getValue(CampSessionBlock.KIND)==CampSessionBlock.Kind.JOURNAL)found=q;
            if(found==null)faults.add("no journal in Cabin "+(n+1));else{use(f,p,found,beside(f,n,found));if(!(p.containerMenu instanceof LiteraryVignettes.Pages)||!f.own(p,CAMP).contains("Original_Journal"+i))faults.add("the journal of Cabin "+(n+1)+" does not open");p.closeContainer();}
            // Where a camp built before has its crate, by the wall across from the window, it still opens.
            var old=c.offset(0,0,5);var was=at(f,old);f.out.setBlock(b.offset(old),CampSessionBlock.of(CampSessionBlock.Kind.JOURNAL,Direction.NORTH),2);
            var own=f.own(p,CAMP);own.remove("Original_Journal"+i);LiteraryVignettes.save(f.data(),p.getUUID(),CAMP,own);use(f,p,old,c.offset(0,0,1));
            if(!f.own(p,CAMP).contains("Original_Journal"+i))faults.add("the old crate of Cabin "+(n+1)+" no longer opens");p.closeContainer();f.out.setBlock(b.offset(old),was,2);i++;}
        h.assertTrue(faults.isEmpty(),faults.size()+" faults: "+String.join("; ",faults));h.succeed();
    });}

    /** Until 0.4.828 he had time for the first cabin of each row and most of the way to the second, and a shut door kept him out for good. */
    @GameTest(template="empty",batch="literary_camp_rounds",timeoutTicks=9000)
    public static void hisRoundsTakeInEveryCabinOfTheRowThroughAShutDoorToo(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var p=f.player("camp_rounds_reader",CAMP);p.setInvulnerable(true);hide(f,p);
        var been=new LinkedHashSet<Integer>();final int[] period={-1};final String[] late={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(man(f)!=null,"waiting for the camp's man"))
        .thenExecute(()->{var a=man(f);a.setNoGravity(true);stand(f,a,new BlockPos(3,0,-66));CampSession.clock(a,start(2)-1);
            for(int n:new int[]{1,4}){var door=door(f,n);((DoorBlock)f.out.getBlockState(door).getBlock()).setOpen(null,f.out,f.out.getBlockState(door),door,false);}
            h.onEachTick(()->{var m=active==f?man(f):null;if(m==null)return;int now=CampSession.period(m);for(int n=0;n<6;n++)if(away(f,m,stop(n))<1.4&&been.add(n)&&now!=(n<3?2:3)&&late[0]==null)late[0]="Cabin "+(n+1)+" during period "+now;period[0]=now;});})
        .thenWaitUntil(()->h.assertTrue(been.containsAll(List.of(0,1,2)),"the inspection takes in the whole west row: "+been+" in period "+period[0]))
        .thenExecute(()->{h.assertTrue(late[0]==null,"in its own period: "+late[0]);h.assertTrue(f.out.getBlockState(door(f,1)).getValue(DoorBlock.OPEN),"a cabin's shut door is only a door to him");CampSession.clock(man(f),start(3)-1);})
        .thenWaitUntil(()->h.assertTrue(been.containsAll(List.of(3,4,5)),"and crafts the whole east row: "+been+" in period "+period[0]))
        .thenExecute(()->{h.assertTrue(late[0]==null,"in its own period: "+late[0]);h.succeed();});
    });}
    private static BlockPos door(LiteraryTests.Fixture f,int cabin){return f.base(CAMP).offset(center(cabin)).east(cabin<3?8:-8);}

    @GameTest(template="empty",batch="literary_camp_order",timeoutTicks=6000)
    public static void hePutsRightWhatStandsOpenOrLitInACabinHeInspects(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var p=f.player("camp_order_reader",CAMP);p.setInvulnerable(true);hide(f,p);
        var trunks=all(f,0,Kind.TRUNK);var lamps=all(f,0,Kind.LAMP);var balls=all(f,0,Kind.PINGPONG).stream().filter(q->at(f,q).getValue(CampFittingBlock.STAGE)==1).toList();
        h.assertTrue(trunks.size()>=2&&!lamps.isEmpty()&&!balls.isEmpty(),"Cabin One has its trunks, its lamp and its ping-pong ball: "+trunks+", "+lamps+", "+balls);
        var open=List.of(trunks.get(0),trunks.get(trunks.size()-1),lamps.get(0),balls.get(0));final Vec3[] last={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(man(f)!=null,"waiting for the camp's man"))
        .thenExecute(()->{var a=man(f);a.setNoGravity(true);stand(f,a,new BlockPos(-8,0,-26));CampSession.clock(a,start(2));
            for(var o:open)f.out.setBlock(b.offset(o),at(f,o).setValue(CampFittingBlock.ON,true),3);last[0]=a.position();
            h.onEachTick(()->{var m=active==f?man(f):null;if(m==null)return;h.assertTrue(m.position().distanceTo(last[0])<.4,"he walks to each of them");last[0]=m.position();});})
        .thenWaitUntil(()->{for(var o:open)h.assertTrue(!at(f,o).getValue(CampFittingBlock.ON),"beds made, trunks shut: waiting for him to put right "+at(f,o).getValue(CampFittingBlock.KIND)+" at "+say(o));})
        .thenExecute(()->{for(var o:open)h.assertTrue(CampFittingBlock.is(at(f,o)),"and nothing is taken away");
            // While he is after somebody he lets everything stand as it is.
            var a=man(f);stand(f,a,stop(0));last[0]=a.position();f.out.setBlock(b.offset(open.get(0)),at(f,open.get(0)).setValue(CampFittingBlock.ON,true),3);var s=a.getPersistentData().getCompound("CarcassSearch0455");s.putUUID("Reader",p.getUUID());s.putLong("Point",b.offset(stop(0)).asLong());s.putInt("Memory",60);a.getPersistentData().put("CarcassSearch0455",s);})
        .thenIdle(30).thenExecute(()->{h.assertTrue(at(f,open.get(0)).getValue(CampFittingBlock.ON),"a man on somebody's track shuts no lids");h.succeed();});
    });}
    /** The tick of the session's clock at which a period begins. */
    private static int start(int period){for(int t=0;t<20000;t++)if(CampSession.periodAt(t)==period)return t;throw new IllegalStateException("no period "+period);}

    @GameTest(template="empty",batch="literary_camp_lures",timeoutTicks=12000)
    public static void aRadioOrARunningTapDrawsHimOnceForEachReader(GameTestHelper h){camp(h,f->{
        var b=f.base(CAMP);var p=f.player("camp_lure_reader",CAMP);p.setInvulnerable(true);hide(f,p);var peer=f.player("camp_lure_peer",CAMP);peer.setInvulnerable(true);hide(f,peer);
        var radio=anywhere(f,Kind.TRANSISTOR);var tap=anywhere(f,Kind.TROUGH);h.assertTrue(radio!=null&&tap!=null,"the camp has its small radio and its wash trough: "+say(radio)+", "+say(tap));
        final int[] cabin={-1};for(int n=0;n<6;n++)if(inside(n).contains(radio))cabin[0]=n;h.assertTrue(cabin[0]>=0,"the radio is in one of the cabins");
        h.startSequence().thenWaitUntil(()->h.assertTrue(man(f)!=null,"waiting for the camp's man"))
        .thenExecute(()->{var a=man(f);a.setNoGravity(true);stand(f,a,new BlockPos(0,0,-88));CampSession.clock(a,start(5));
            use(f,p,radio,beside(f,cabin[0],radio));hide(f,p);h.assertTrue(at(f,radio).getValue(CampFittingBlock.ON),"a hand turns the radio on");
            h.assertTrue(!CampSession.walk(a).equals(CampSession.PERIODS.get(5).walk()),"and he hears it across the camp, off his rounds");}).thenIdle(1)
        .thenWaitUntil(()->h.assertTrue(!at(f,radio).getValue(CampFittingBlock.ON),"waiting for him to come and turn it off"))
        .thenExecute(()->{var a=man(f);h.assertTrue(away(f,a,radio)<3.5,"he turned it off with his own hand: "+away(f,a,radio)+" blocks away");
            h.assertTrue(CampSession.walk(a).equals(CampSession.PERIODS.get(CampSession.period(a)).walk()),"and goes back to his rounds");
            stand(f,a,new BlockPos(0,0,-88));use(f,p,radio,beside(f,cabin[0],radio));hide(f,p);
            h.assertTrue(at(f,radio).getValue(CampFittingBlock.ON)&&CampSession.walk(a).equals(CampSession.PERIODS.get(CampSession.period(a)).walk()),"the same reader does not draw him with it again");
            f.out.setBlock(b.offset(radio),at(f,radio).setValue(CampFittingBlock.ON,false),3);
            use(f,peer,radio,beside(f,cabin[0],radio));hide(f,peer);h.assertTrue(!CampSession.walk(a).equals(CampSession.PERIODS.get(CampSession.period(a)).walk()),"but another reader does, once");
            f.out.setBlock(b.offset(radio),at(f,radio).setValue(CampFittingBlock.ON,false),3);
            // The tap, outdoors, carries less far.
            var near=tap.offset(0,0,-12);stand(f,a,new BlockPos(0,0,near.getZ()));CampSession.clock(a,start(0));
            var stand=BlockPos.betweenClosedStream(tap.offset(-2,0,-2),tap.offset(2,0,2)).map(BlockPos::immutable).filter(q->free(f,q)).min(Comparator.comparingDouble(q->q.distSqr(tap))).orElseThrow();
            use(f,p,tap,stand);hide(f,p);h.assertTrue(at(f,tap).getValue(CampFittingBlock.ON),"the tap runs");}).thenIdle(1)
        .thenWaitUntil(()->h.assertTrue(!at(f,tap).getValue(CampFittingBlock.ON),"waiting for him to turn the tap off"))
        .thenExecute(()->{h.assertTrue(away(f,man(f),tap)<4.5,"with his own hand: "+away(f,man(f),tap)+" blocks away");h.succeed();});
    });}
}
