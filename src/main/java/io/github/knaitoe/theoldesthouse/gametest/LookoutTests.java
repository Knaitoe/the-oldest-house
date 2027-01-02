package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.202, the Whistlers in the Pines: the fire lookout's four nights, driven through the tower's own controller with a real
 * reader in the cab. The rule (a look toward the whistling wall while its blind is up raises the tier; looking down is safe)
 * and each night's own task are played through.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class LookoutTests {
    private LookoutTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.WHISTLERS;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}

    /** A reader standing in the cab beside the fire finder, eyes on the boards. */
    private static ServerPlayer reader(LiteraryTests.Fixture f,String name,int visit){
        var p=f.player(name,P);var own=f.own(p,P);own.putInt("Visit",visit);own.putInt("Beat",visit-1);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
        var b=f.base(P);var at=b.offset(LookoutTower.FINDER);p.moveTo(at.getX()+1.7,at.getY(),at.getZ()+.5,0,60);p.setDeltaMovement(Vec3.ZERO);
        return p;
    }
    /** A right click on a cell of the tower, from where the reader stands. */
    private static void use(ServerPlayer p,BlockPos rel){var at=LiteraryVignettes.base(p,P).offset(rel);
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false)));}
    private static CompoundTag tower(LiteraryTests.Fixture f){return LookoutNight.tower(f.in.getServer(),f.base(P));}
    private static void tower(LiteraryTests.Fixture f,CompoundTag t){f.data().setStateEntry(LookoutNight.STATE,Long.toString(f.base(P).asLong()),t);}
    /** Takes what is in an inventory slot into the main hand (it may be there already: a picked-up thing lands in the selected slot). */
    private static void take(ServerPlayer p,int slot){var inv=p.getInventory();if(slot==inv.selected)return;var stack=inv.getItem(slot).copy();inv.setItem(slot,net.minecraft.world.item.ItemStack.EMPTY);p.setItemInHand(InteractionHand.MAIN_HAND,stack);}
    private static void hold(ServerPlayer p,float bearing){p.setYRot(bearing-180);p.setYHeadRot(bearing-180);p.setXRot(60);}

    @GameTest(template="empty",batch="lookout_first",timeoutTicks=2400)
    public static void theFirstNightChecksInLogsThreeFlaresByBearingAndLooksDownThroughTheWhistles(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_first",1);
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==1&&tower(f).getBoolean("Started")&&tower(f).getInt("Step")==1,"the reader's first night begins in the cab, and the welcome comes off the tape"))
            .thenExecute(()->{use(p,LookoutTower.RADIO);h.assertTrue(tower(f).getBoolean("CheckedIn"),"the handset checks tower four in");use(p,LookoutTower.FINDER);h.assertTrue(f.own(p,P).getBoolean("Alidade202"),"the reader takes the alidade");})
            .thenWaitUntil(()->{var t=tower(f);int flare=t.getInt("Flare");if(flare>=0)hold(p,LookoutNight.FLARES[flare]);else p.setXRot(60);
                h.assertTrue(f.own(p,P).getList("Flares202",3).size()==3&&f.own(p,P).getBoolean("Logged202"),"three flares go up in turn and each is logged at its bearing");})
            .thenExecute(()->{var own=f.own(p,P);var t=tower(f);
                for(int i=0;i<3;i++)h.assertTrue(Math.abs(own.getList("Flares202",3).getInt(i)-LookoutNight.FLARES[i])<=2,"flare "+i+" is logged at its own bearing");
                h.assertTrue(own.getInt("Looked202")==0&&t.getInt("Tier")==0,"eyes on the boards through both whistles: nothing came any nearer");
                h.assertTrue(own.getList("Tape202",8).size()>=5,"the tape kept the welcome, the check-in and each flare on the reader's record");})
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_first") public static void firstDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="lookout_look",timeoutTicks=2400)
    public static void eachLookTowardTheWhistlingWallBringsItNearerAndTheFourthBreaksTheGlass(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_look",1);var b=f.base(P);
        Runnable whistle=()->{var t=tower(f);t.putInt("Wall",0);t.putInt("LastWall",0);t.putInt("WhistleEnd",t.getInt("Clock")+400);t.putInt("WhistleNext",t.getInt("Clock"));t.putBoolean("Failed",false);tower(f,t);p.setYRot(180);p.setYHeadRot(180);p.setXRot(0);};
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getBoolean("Started"),"the night begins with the reader in the cab"))
            .thenExecute(()->{var t=tower(f);t.putInt("Wall",0);t.putInt("WhistleEnd",t.getInt("Clock")+400);tower(f,t);p.setXRot(60);})
            .thenIdle(20)
            .thenExecute(()->h.assertTrue(tower(f).getInt("Tier")==0,"looking down at the boards while it whistles from the north is safe"))
            .thenExecute(whistle).thenWaitUntil(()->h.assertTrue(tower(f).getInt("Tier")==1,"a look north while the north blind is up brings it to the shed roof"))
            .thenExecute(whistle).thenWaitUntil(()->h.assertTrue(tower(f).getInt("Tier")==2,"a second look brings it to the frame under the cab"))
            .thenExecute(whistle).thenWaitUntil(()->h.assertTrue(tower(f).getInt("Tier")==3,"a third brings it to the glass"))
            .thenExecute(()->{use(p,LookoutTower.cord(0,LookoutTower.CZ));h.assertTrue(LookoutTower.wall(f.out,b,0,LookoutTower.CZ)==LookoutBlock.Kind.SHUTTER,"the north cord brings the blind down");})
            .thenExecute(whistle).thenIdle(20)
            .thenExecute(()->h.assertTrue(tower(f).getInt("Tier")==3&&!tower(f).getBoolean("Over"),"with the blind down a look at the north wall sees canvas, and nothing comes"))
            .thenExecute(()->{use(p,LookoutTower.cord(0,LookoutTower.CZ));whistle.run();})
            .thenWaitUntil(()->h.assertTrue(tower(f).getBoolean("Over")&&LookoutTower.wall(f.out,b,0,LookoutTower.CZ)==LookoutBlock.Kind.BROKEN,"the fourth look, at the glass, breaks it and ends the night"))
            .thenExecute(()->{var own=f.own(p,P);h.assertTrue(own.getInt("Broke202")==1&&own.getInt("Looked202")==4,"the reader's record keeps every look and the broken glass");
                h.assertTrue(p.getY()-b.getY()<2,"the reader comes to at the foot of the tower");})
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_look") public static void lookDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="lookout_crank",timeoutTicks=2400)
    public static void theSecondNightTheCrankAndFourTurnsStartTheDieselAndTheCabIsWarm(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_crank",2);
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==2&&tower(f).getBoolean("Started")&&!tower(f).getBoolean("Power"),"the second night starts in a dark, cold cab"))
            .thenExecute(()->{use(p,LookoutTower.CRANK_HOOK);h.assertTrue(tower(f).getBoolean("Crank"),"the crank comes down from its hook");
                int slot=-1;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(LookoutRegistry.CRANK_ITEM.get()))slot=i;h.assertTrue(slot>=0,"the reader carries the crank");
                take(p,slot);
                // Down the stair to the shed beside the generator, then back up to the cab once it runs.
                var b=f.base(P);var g=b.offset(LookoutTower.GENERATOR);p.moveTo(g.getX()+2.5,g.getY(),g.getZ()+.5,90,30);p.setDeltaMovement(Vec3.ZERO);
                use(p,LookoutTower.GENERATOR);h.assertTrue(tower(f).getBoolean("Primed")&&!tower(f).getBoolean("Power"),"the primer first");
                for(int i=0;i<LookoutNight.TURNS;i++)use(p,LookoutTower.GENERATOR);
                h.assertTrue(tower(f).getBoolean("Power")&&f.own(p,P).getBoolean("Cranked202"),"four turns of the crank close together and the diesel catches");
                var at=b.offset(LookoutTower.FINDER);p.moveTo(at.getX()+1.7,at.getY(),at.getZ()+.5,0,60);p.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Powered202"),"back in a warm cab the night is done"))
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("Looked202")==0,"eyes down whenever it whistled at the dark glass"))
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_crank") public static void crankDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="lookout_tarps",timeoutTicks=2600)
    public static void theThirdNightTornBlindsTwoTarpsSixWhistlesAndThreeKnocksOnTheHatch(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_tarps",3);var b=f.base(P);
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==3&&tower(f).getBoolean("Started"),"the third night starts with the reader in the cab"))
            .thenExecute(()->{for(int w:new int[]{0,1,3})h.assertTrue(LookoutTower.wall(f.out,b,w,LookoutTower.CZ)==LookoutBlock.Kind.TORN,"the gale has torn the blind on wall "+w);
                h.assertTrue(LookoutTower.wall(f.out,b,2,LookoutTower.CZ)==LookoutBlock.Kind.PANE,"the south blind held");
                use(p,LookoutTower.TARPS.get(0));h.assertTrue(p.getInventory().countItem(LookoutRegistry.TARP_ITEM.get())==1,"a folded tarp picked up");
                int slot=-1;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(LookoutRegistry.TARP_ITEM.get()))slot=i;
                take(p,slot);
                use(p,LookoutTower.cord(0,LookoutTower.CZ));h.assertTrue(LookoutTower.wall(f.out,b,0,LookoutTower.CZ)==LookoutBlock.Kind.TARP,"the tarp is lashed over the north frame");
                h.assertTrue(f.own(p,P).getBoolean("Tarped202"),"and it is this reader's doing");
                h.assertTrue(f.own(p,P).getInt("Watched202")>=1,"the tape prints what the reader did");p.setXRot(60);})
            .thenWaitUntil(()->{p.setXRot(60);h.assertTrue(f.own(p,P).getBoolean("Tarps202"),"six whistles round the walls with eyes down, three knocks on the hatch, and dawn");})
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("Looked202")==0&&!tower(f).getBoolean("Over"),"nothing came near and no glass went"))
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_tarps") public static void tarpsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="lookout_north",timeoutTicks=2400)
    public static void theFourthNightLockingTheNorthTowerOpensTheHatchToTheFireLog(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_north",4);var b=f.base(P);
        var seq=h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==4&&p.getZ()-b.getZ()<LookoutTower.VZ+60,"on the fourth night the reader comes to in tower four over nothing"))
            // 0.4.849: they had come to in the fire finder's own cell.
            .thenExecute(()->h.assertTrue(p.level().noCollision(p),"with nothing about them they stand in: "+p.position().subtract(Vec3.atLowerCornerOf(b))));
        seq=Afoot.walk(h,seq,"to the fire finder",()->new Afoot(p,b).find(LookoutTower.VOID_FINDER.getX()+1.5,LookoutTower.VOID_FINDER.getY(),LookoutTower.VOID_FINDER.getZ()+.5));
        seq.thenExecute(()->{var at=b.offset(LookoutTower.VOID_FINDER);p.moveTo(at.getX()+1.7,at.getY(),at.getZ()+.5,180,60);p.setDeltaMovement(Vec3.ZERO);
                use(p,LookoutTower.VOID_FINDER);h.assertTrue(f.own(p,P).getBoolean("Alidade202"),"the reader takes the alidade in the forest's tower four");hold(p,0);})
            .thenWaitUntil(()->{hold(p,0);h.assertTrue(tower(f).getBoolean("Locked"),"bearing 000, the north tower, held steady: the hatch opens");})
            .thenExecute(()->{h.assertTrue(f.own(p,P).getBoolean("Sighted202"),"it was this reader who had the finder on it");
                for(var c:LookoutTower.TRAPDOORS)h.assertTrue(f.out.getBlockState(b.offset(c.getX(),c.getY(),LookoutTower.VZ+(c.getZ()-LookoutTower.CZ))).isAir(),"the hatch is open");
                var c=LookoutTower.TRAPDOORS.get(0);p.moveTo(b.getX()+c.getX()+.5,b.getY()+LookoutTower.FLOOR-1,b.getZ()+LookoutTower.VZ+(c.getZ()-LookoutTower.CZ)+.5);p.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("North202")&&f.own(p,P).getBoolean("Ready"),"down through the hatch into tower four's own cab, with the fire log waiting"))
            .thenExecute(()->h.assertTrue(LookoutTower.inCab(p.position().subtract(Vec3.atLowerCornerOf(b)),LookoutTower.CZ),"the reader is back in the real cab"))
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_north") public static void northDone(ServerLevel l){close();}

    /**
     * Owner, November 2: "players still aren't able to enter; the platform is too low". A reader walks from the foot of the stair
     * up every tread, round the four landings and in through the opening onto the cab floor, with ordinary steps, gravity and
     * collision (no jumping, no teleport), and ends standing on the boards inside the cab.
     */
    @GameTest(template="empty",batch="lookout_climb",timeoutTicks=2400)
    public static void aReaderWalksUpTheStairIntoTheCab(GameTestHelper h){
        var f=fixture(h);var p=f.player("lookout_climb",P);var b=f.base(P);var l=f.out;
        var route=new java.util.ArrayList<Vec3>();for(var t:LookoutTower.STAIR)route.add(new Vec3(b.getX()+t.x()+.5,0,b.getZ()+t.z()+.5));
        var top=LookoutTower.STAIR.get(LookoutTower.STAIR.size()-1);
        route.add(new Vec3(b.getX()+top.x()+.5,0,b.getZ()+top.z()-1.5));route.add(new Vec3(b.getX()+LookoutTower.CX+2.5,0,b.getZ()+LookoutTower.CZ+1.5));
        int[] at={1,0,0};
        h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-12,b.getY()-4,b.getZ()+LookoutTower.CZ-12,b.getX()+12,b.getY()+30,b.getZ()+LookoutTower.CZ+12)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the tower is resident"))
            .thenExecute(()->{
                // Every banister and rail joins whatever stands beside it: another post or a solid face. Owner: "banisters are still disconnected".
                var loose=new java.util.ArrayList<String>();
                for(var cell:BlockPos.betweenClosed(b.offset(LookoutTower.CX-6,0,LookoutTower.CZ-6),b.offset(LookoutTower.CX+6,LookoutTower.FLOOR+2,LookoutTower.CZ+6))){var s=l.getBlockState(cell);if(!(s.getBlock() instanceof net.minecraft.world.level.block.FenceBlock))continue;
                    for(var d:Direction.Plane.HORIZONTAL){var n=cell.relative(d);var ns=l.getBlockState(n);boolean should=ns.getBlock() instanceof net.minecraft.world.level.block.FenceBlock||ns.isFaceSturdy(l,n,d.getOpposite());
                        var side=switch(d){case NORTH->net.minecraft.world.level.block.CrossCollisionBlock.NORTH;case SOUTH->net.minecraft.world.level.block.CrossCollisionBlock.SOUTH;case EAST->net.minecraft.world.level.block.CrossCollisionBlock.EAST;default->net.minecraft.world.level.block.CrossCollisionBlock.WEST;};
                        if(should&&!s.getValue(side))loose.add(cell.subtract(b).toShortString()+" "+d);}
                    // A rail that meets another only corner to corner reads as broken: some post must join them along a side.
                    for(int dx:new int[]{-1,1})for(int dz:new int[]{-1,1}){if(!(l.getBlockState(cell.offset(dx,0,dz)).getBlock() instanceof net.minecraft.world.level.block.FenceBlock))continue;
                        var a1=l.getBlockState(cell.offset(dx,0,0));var a2=l.getBlockState(cell.offset(0,0,dz));
                        if(!(a1.getBlock() instanceof net.minecraft.world.level.block.FenceBlock)&&!(a2.getBlock() instanceof net.minecraft.world.level.block.FenceBlock)&&!a1.isSolid()&&!a2.isSolid())loose.add(cell.subtract(b).toShortString()+" diagonal "+dx+","+dz);}}
                h.assertTrue(loose.isEmpty(),"every banister joins its neighbours; loose: "+loose);
                var foot=LookoutTower.STAIR.get(0);p.stopRiding();p.setNoGravity(false);p.teleportTo(l,b.getX()+foot.x()+.5,b.getY(),b.getZ()+foot.z()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->{
                var target=route.get(Math.min(at[0],route.size()-1));var d=target.subtract(p.position()).multiply(1,0,1);
                if(d.lengthSqr()<.02&&at[0]<route.size()){at[0]++;at[1]=0;}else at[1]++;
                if(at[0]<route.size()){var aim=route.get(at[0]).subtract(p.position()).multiply(1,0,1);var step=aim.lengthSqr()<.0256?aim:aim.normalize().scale(.16);
                    double vertical=p.onGround()?0:(p.getDeltaMovement().y-.08)*.98;var v=new Vec3(step.x,vertical,step.z);p.setDeltaMovement(v);p.move(MoverType.SELF,v);if(p.verticalCollision)p.setDeltaMovement(step.x,0,step.z);}
                var rel=p.position().subtract(b.getX(),b.getY(),b.getZ());
                h.assertTrue(at[1]<120,"stuck on the way up at step "+at[0]+" of "+route.size()+" at "+rel+(at[0]<LookoutTower.STAIR.size()?" (tread "+LookoutTower.STAIR.get(at[0])+")":" (the cab floor)"));
                h.assertTrue(at[0]>=route.size()&&LookoutTower.inCab(rel,LookoutTower.CZ)&&Math.abs(rel.y-(LookoutTower.FLOOR+1))<.01,"walking up: step "+at[0]+" of "+route.size()+" at "+rel);})
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_climb") public static void climbDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.830: friends on one watch
    private static int slot(ServerPlayer p,net.minecraft.world.item.Item thing){for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(thing))return i;return -1;}
    private static int carried(ServerPlayer p,net.minecraft.world.item.Item thing){return p.getInventory().countItem(thing);}
    private static int stage(LiteraryTests.Fixture f,BlockPos rel){return f.out.getBlockState(f.base(P).offset(rel)).getValue(LookoutBlock.STAGE);}
    private static int piles(LiteraryTests.Fixture f){int n=0;for(var at:LookoutTower.TARPS)if(LookoutBlock.is(f.out.getBlockState(f.base(P).offset(at)),LookoutBlock.Kind.TARP_PILE))n++;return n;}
    private static LookoutBlock.Kind wall(LiteraryTests.Fixture f,int wall){return LookoutTower.wall(f.out,f.base(P),wall,LookoutTower.CZ);}
    private static void look(ServerPlayer p,float yaw,float pitch){p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(pitch);}

    /** The crank stays in the tower: it is taken out of the pack of whoever leaves with it. The friends still up there had been left without one, in the dark, for the rest of the night. */
    @GameTest(template="empty",batch="lookout_left",timeoutTicks=2400)
    public static void theCrankAFriendWentOffWithHangsOnItsHookAgain(GameTestHelper h){
        var f=fixture(h);var gone=reader(f,"lookout_gone",2);var stays=reader(f,"lookout_stays",2);var b=f.base(P);var crank=LookoutRegistry.CRANK_ITEM.get();
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==2&&tower(f).getBoolean("Started"),"the second night begins for both of them"))
            .thenExecute(()->{use(gone,LookoutTower.CRANK_HOOK);h.assertTrue(carried(gone,crank)==1&&stage(f,LookoutTower.CRANK_HOOK)==1,"one of them takes the crank down from its hook");}).thenIdle(50)
            .thenExecute(()->{h.assertTrue(stage(f,LookoutTower.CRANK_HOOK)==1,"there is one crank: the hook is empty while they have it");f.leave(gone);})
            .thenWaitUntil(()->h.assertTrue(stage(f,LookoutTower.CRANK_HOOK)==0&&carried(gone,crank)==0,"when they have gone it hangs on its hook again, and is not in their pack"))
            .thenExecute(()->{use(stays,LookoutTower.CRANK_HOOK);h.assertTrue(carried(stays,crank)==1,"whoever stayed can take it");take(stays,slot(stays,crank));
                var g=b.offset(LookoutTower.GENERATOR);stays.moveTo(g.getX()+2.5,g.getY(),g.getZ()+.5,90,30);stays.setDeltaMovement(Vec3.ZERO);
                for(int i=0;i<=LookoutNight.TURNS;i++)use(stays,LookoutTower.GENERATOR);h.assertTrue(tower(f).getBoolean("Power"),"and start the diesel with it");
                var at=b.offset(LookoutTower.FINDER);stays.moveTo(at.getX()+1.7,at.getY(),at.getZ()+.5,0,60);stays.setDeltaMovement(Vec3.ZERO);}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(f.own(stays,P).getBoolean("Powered202"),"and the night is theirs"))
            .thenExecute(()->h.assertTrue(!f.own(gone,P).getBoolean("Powered202"),"the one who left has it still to keep")).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_left") public static void leftDone(ServerLevel l){close();}

    /** "There are two. There are not three." And not one either, when a friend has gone off with the other. */
    @GameTest(template="empty",batch="lookout_two_tarps",timeoutTicks=2400)
    public static void thereAreTwoTarpsWhoeverGoesOffWithOne(GameTestHelper h){
        var f=fixture(h);var gone=reader(f,"lookout_tarp_gone",3);reader(f,"lookout_tarp_stays",3);var tarp=LookoutRegistry.TARP_ITEM.get();
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==3&&tower(f).getBoolean("Started")&&piles(f)==2,"the third night begins, with two tarps folded by the stove"))
            .thenExecute(()->{for(var at:LookoutTower.TARPS)use(gone,at);h.assertTrue(carried(gone,tarp)==2&&piles(f)==0,"one of them picks up both");
                take(gone,slot(gone,tarp));use(gone,LookoutTower.cord(0,LookoutTower.CZ));h.assertTrue(wall(f,0)==LookoutBlock.Kind.TARP&&carried(gone,tarp)==1,"and lashes one over the north frame");}).thenIdle(50)
            .thenExecute(()->{h.assertTrue(piles(f)==0,"one on the frame and one in a hand are two");f.leave(gone);})
            .thenWaitUntil(()->h.assertTrue(piles(f)==1,"the one they went off with lies folded by the stove again")).thenIdle(50)
            .thenExecute(()->h.assertTrue(piles(f)==1&&wall(f,0)==LookoutBlock.Kind.TARP,"one by the stove, one on the frame, and no third: "+piles(f))).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_two_tarps") public static void twoTarpsDone(ServerLevel l){close();}

    /** Nobody can tell from which side it will whistle next. With four in the cab somebody is always looking that way, and had drawn it in before the sound was out. */
    @GameTest(template="empty",batch="lookout_heard",timeoutTicks=2400)
    public static void itIsHeardBeforeALookCounts(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_heard",1);var by=reader(f,"lookout_heard_by",1);
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==1&&tower(f).getInt("Step")==1,"the first night begins"))
            .thenExecute(()->{var t=tower(f);t.putInt("Step",4);t.putInt("StepAt",t.getInt("Clock")-80);tower(f,t);look(p,180,0);})
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Wall")==0,"it whistles from the north, where this reader happens to be looking")).thenIdle(12)
            .thenExecute(()->{h.assertTrue(tower(f).getInt("Tier")==0,"there is a moment to hear where it comes from, and look down");look(p,180,60);
                use(p,LookoutTower.cord(0,LookoutTower.CZ));h.assertTrue(wall(f,0)==LookoutBlock.Kind.SHUTTER&&f.own(p,P).getBoolean("Corded202")&&!f.own(by,P).getBoolean("Corded202"),"and to pull the cord on it: one pair of hands did");}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Wall")<0,"it stops"))
            .thenExecute(()->{h.assertTrue(tower(f).getInt("Tier")==0&&f.own(p,P).getInt("Looked202")==0,"and whoever looked down in time has not drawn it in");
                var t=tower(f);t.putInt("Step",7);t.putInt("StepAt",t.getInt("Clock")-80);tower(f,t);look(p,90,0);}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Wall")==3&&tower(f).getInt("Tier")==1,"whoever goes on looking to where it whistles does"))
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_heard") public static void heardDone(ServerLevel l){close();}

    /** The lanterns burned cold, and a quarter of a second later whoever was not lying down already had been seen. */
    @GameTest(template="empty",batch="lookout_lanterns",timeoutTicks=2400)
    public static void whoeverIsOnTheStairHasAMomentToGetDown(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"lookout_lanterns",2);var b=f.base(P);
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==2&&tower(f).getBoolean("Started"),"the second night begins"))
            .thenExecute(()->{use(p,LookoutTower.CRANK_HOOK);var at=LookoutTower.LANDINGS.get(1);p.moveTo(b.getX()+at.x()+.5,b.getY()+at.h(),b.getZ()+at.z()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);})
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Stair")>=0,"it whistles beside the stair and the lanterns burn cold")).thenIdle(12)
            .thenExecute(()->{h.assertTrue(tower(f).getInt("Tier")==0,"there is a moment to get down");p.setPose(net.minecraft.world.entity.Pose.CROUCHING);}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Stair")<0,"they burn yellow again"))
            .thenExecute(()->{h.assertTrue(tower(f).getInt("Tier")==0,"and whoever was down behind the rail has not drawn it in");p.setPose(net.minecraft.world.entity.Pose.STANDING);}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Stair")>=0&&tower(f).getInt("Tier")==1,"whoever stays standing the next time does"))
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_lanterns") public static void lanternsDone(ServerLevel l){close();}

    /**
     * A night is for those whose own it is. A friend who has kept all four and goes up first, or one whose night it was and who has gone home, had left the others in a
     * tower where nothing was to come any more.
     */
    @GameTest(template="empty",batch="lookout_own",timeoutTicks=2400)
    public static void whoeverIsLeftInTheTowerComesToANightOfTheirOwn(GameTestHelper h){
        var f=fixture(h);var done=reader(f,"lookout_done",4);var own=f.own(done,P);own.putInt("Beat",4);own.putBoolean("Ready",true);own.putBoolean("Completed",true);LiteraryVignettes.save(f.data(),done.getUUID(),P,own);
        var third=new ServerPlayer[1];var early=new ServerPlayer[1];var crank=LookoutRegistry.CRANK_ITEM.get();
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")<0,"somebody who has kept all four has no night to come"))
            .thenExecute(()->third[0]=reader(f,"lookout_third",3)).thenIdle(45)
            .thenExecute(()->h.assertTrue(tower(f).getInt("Night")==3&&wall(f,0)==LookoutBlock.Kind.TORN,"the next to come up has, and it begins at once: it is their third")).thenIdle(1)
            .thenExecute(()->{early[0]=reader(f,"lookout_early",1);f.leave(third[0]);}).thenIdle(310).thenExecute(()->{use(early[0],LookoutTower.CRANK_HOOK);h.assertTrue(carried(early[0],crank)==1,"the one who is left takes the crank down");}).thenIdle(50)
            .thenExecute(()->{var t=tower(f);h.assertTrue(t.getInt("Night")==3,"somebody who has only stepped out finds their night as it was");t.putInt("Unkept",LookoutNight.UNKEPT);tower(f,t);}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==1&&wall(f,0)==LookoutBlock.Kind.PANE&&piles(f)==0,"when they stay away it is the first night of the one who is left, in a tower put in order"))
            .thenExecute(()->h.assertTrue(carried(early[0],crank)==0&&stage(f,LookoutTower.CRANK_HOOK)==0,"its crank on its hook, and nowhere else: "+carried(early[0],crank)))
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_own") public static void ownDone(ServerLevel l){close();}
    /** The fourth night takes everybody in the cab with it, to a tower four over nothing. When the one whose night it was has gone, whoever kept them company there is not left in it. */
    @GameTest(template="empty",batch="lookout_forest",timeoutTicks=2400)
    public static void whoeverIsLeftInTheForestIsBroughtBackToTheCab(GameTestHelper h){
        var f=fixture(h);var fourth=reader(f,"lookout_fourth",4);var by=reader(f,"lookout_company",1);var b=f.base(P);
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==4&&by.getZ()-b.getZ()<LookoutTower.VZ+60,"the fourth night takes both of them to the tower over nothing"))
            .thenExecute(()->f.leave(fourth)).thenIdle(25)
            .thenExecute(()->{var t=tower(f);h.assertTrue(t.getInt("Night")==4,"it is still theirs for a while");t.putInt("Unkept",LookoutNight.UNKEPT);tower(f,t);}).thenIdle(45)
            .thenExecute(()->h.assertTrue(tower(f).getInt("Night")==1&&LookoutTower.inCab(by.position().subtract(Vec3.atLowerCornerOf(b)),LookoutTower.CZ),
                "the one who is left is back in the cab, on a first night of their own: "+by.position().subtract(Vec3.atLowerCornerOf(b))+", "+tower(f).getInt("Night"))).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_forest") public static void forestDone(ServerLevel l){close();}

    /** What is saved of a night outlasts a stop of the server; who was up there was only remembered. A stranger who came into that tower next had the rest of somebody else's night. */
    @GameTest(template="empty",batch="lookout_stop",timeoutTicks=2400)
    public static void aNightLeftAtAStopIsForWhoeverComesBackToIt(GameTestHelper h){
        var f=fixture(h);var was=reader(f,"lookout_was",2);int[] clock={0};
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==2&&tower(f).getInt("Clock")>=20,"a second night is under way"))
            .thenExecute(()->{clock[0]=tower(f).getInt("Clock");LookoutNight.clearAll();}).thenIdle(10)
            .thenExecute(()->{h.assertTrue(tower(f).getInt("Night")==2&&tower(f).getInt("Clock")>clock[0],"whoever comes back to it after a stop goes on where they were");LookoutNight.clearAll();f.leave(was);}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(tower(f).getInt("Night")==2,"a server that has just started knows of nobody who has left a tower, and sets none again");reader(f,"lookout_stranger",1);}).thenIdle(45)
            .thenExecute(()->h.assertTrue(tower(f).getInt("Night")==1&&tower(f).getBoolean("Power"),"somebody else who comes up comes to their own first night, and not to the end of that one: "+tower(f).getInt("Night"))).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="lookout_stop") public static void stopDone(ServerLevel l){close();}

    /** Four can keep a night and one hand is on the crank. The log had said of each of them that they had turned it. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void theFireLogSaysWhatThisReaderDid(GameTestHelper h){
        var kept=new CompoundTag();for(var night:new String[]{"Logged202","Powered202","Tarps202","North202"})kept.putBoolean(night,true);kept.put("Flares202",ints(47,158,291));
        var log=LookoutTexts.account(kept);
        for(var mine:new String[]{"I pulled the cords","Took the crank down","I moved them around","I put the finder on it"})h.assertTrue(!log.contains(mine),"somebody who only kept them company did not say \""+mine+"\": "+log);
        for(var night:new String[]{"First night.","Second night.","Third night.","Fourth night."})h.assertTrue(log.contains(night),"but was there: "+night);
        for(var did:new String[]{"Corded202","Cranked202","Tarped202","Sighted202"})kept.putBoolean(did,true);log=LookoutTexts.account(kept);
        for(var mine:new String[]{"I pulled the cords","Took the crank down","I moved them around","I put the finder on it"})h.assertTrue(log.contains(mine),"whoever did it says so: \""+mine+"\": "+log);
        h.succeed();
    }
    private static net.minecraft.nbt.ListTag ints(int... each){var out=new net.minecraft.nbt.ListTag();for(int i:each)out.add(net.minecraft.nbt.IntTag.valueOf(i));return out;}
    /** 0.4.852: a guest is taken along to the forest of towers on a friend's fourth night. Back in the game there by themselves, their own night is another, and only the fourth opens the hatch: they are in the cab, before the finder. So is one who has kept all four. */
    @AfterBatch(batch="lookout_void") public static void voidDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="lookout_void",timeoutTicks=3000)
    public static void nobodyIsLeftInTheForestOfTowersOnAnotherNight(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);ServerPlayer[] g={null};ServerPlayer[] k={null};
        var seq=h.startSequence();
        for(int own:new int[]{2,5}){
            seq=seq.thenExecute(()->{k[0]=reader(f,"lookout_keeper_"+own,4);g[0]=reader(f,"lookout_guest_"+own,own);if(own==5){var o=f.own(g[0],P);o.putInt("Beat",4);o.putBoolean("Completed",true);LiteraryVignettes.save(f.data(),g[0].getUUID(),P,o);}})
                .thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==4&&g[0].getZ()-b.getZ()<LookoutTower.VZ+60,"both come to in tower four over nothing"))
                .thenIdle(10).thenExecute(()->{CameBackTests.quits(f,k[0]);CameBackTests.quits(f,g[0]);}).thenIdle(30).thenExecute(()->g[0]=CameBackTests.back(f,g[0]))
                .thenIdle(80).thenExecute(()->{h.assertTrue(tower(f).getInt("Night")!=4&&LookoutTower.inCab(g[0].position().subtract(Vec3.atLowerCornerOf(b)),LookoutTower.CZ)&&g[0].level().noCollision(g[0]),"back alone, night "+tower(f).getInt("Night")+", they are in the cab: "+CameBackTests.where(g[0],b));CameBackTests.quits(f,g[0]);}).thenIdle(30);
        }
        seq.thenSucceed();
    }
    /** 0.4.854: what lies by the stove again after a friend has gone off with it lies there over whatever somebody has strung or drawn on those boards since. */
    @GameTest(template="empty",batch="lookout_tarps_string",timeoutTicks=3000)
    public static void theTarpsLieByTheStoveAgainOverAStringAndAChalkMark(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var gone=reader(f,"lookout_string_gone",3);var stays=reader(f,"lookout_string_stays",3);var tarp=LookoutRegistry.TARP_ITEM.get();
        var one=LookoutTower.TARPS.get(0);var two=LookoutTower.TARPS.get(1);int[] n={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==3&&tower(f).getBoolean("Started")&&piles(f)==2,"the third night begins, with two tarps folded by the stove"))
            .thenExecute(()->{for(var at:LookoutTower.TARPS)use(gone,at);h.assertTrue(carried(gone,tarp)==2&&piles(f)==0,"a friend picks up both");
                stays.setItemInHand(InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(LabyrinthRegistry.TRAIL_SPOOL.get()));f.at(stays,P,one.getX()-.5,one.getY(),one.getZ()+.5);stays.setOnGround(true);NavigationAids.toggle(stays);})
            .thenExecuteFor(40,()->Leap.keys(stays,-90,n[0]++<30,false))
            .thenExecute(()->{NavigationAids.toggle(stays);stays.setItemInHand(InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);f.out.setBlock(b.offset(two),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
                h.assertTrue(f.out.getBlockState(b.offset(one)).is(HouseBlocks.TRAIL_LINE.get())&&NavigationAids.placeChalk(f.out,b.offset(two),Direction.UP,Direction.NORTH),
                    "whoever stays walks over the one spot with their string tied and draws on the other: "+f.out.getBlockState(b.offset(one))+", "+f.out.getBlockState(b.offset(two)));CameBackTests.quits(f,gone);})
            .thenIdle(60).thenExecute(()->{h.assertTrue(piles(f)==2,"the friend has quit with both, and both lie by the stove again: "+f.out.getBlockState(b.offset(one))+", "+f.out.getBlockState(b.offset(two)));
                for(var at:LookoutTower.TARPS)use(stays,at);h.assertTrue(carried(stays,tarp)==2,"and can be taken: "+carried(stays,tarp));}).thenSucceed();
    }
    @AfterBatch(batch="lookout_tarps_string") public static void tarpsStringDone(ServerLevel l){close();}

    /** 0.4.854: who quits with the crank or the tarps in their pack comes back with them, and the tower has laid others out since. A night that waits for the crank to be taken from its hook had waited on beside a diesel that ran. */
    @GameTest(template="empty",batch="lookout_back_crank",timeoutTicks=3000)
    public static void whoeverComesBackWithTheCrankHasTheNightStillToKeep(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={reader(f,"lookout_back_crank",2)};var b=f.base(P);var crank=LookoutRegistry.CRANK_ITEM.get();
        h.startSequence().thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==2&&tower(f).getInt("Step")==1,"the second night begins"))
            .thenExecute(()->{use(p[0],LookoutTower.CRANK_HOOK);h.assertTrue(carried(p[0],crank)==1,"they take the crank down from its hook");}).thenIdle(10).thenExecute(()->CameBackTests.quits(f,p[0]))
            .thenIdle(40).thenExecute(()->{p[0]=CameBackTests.back(f,p[0]);h.assertTrue(carried(p[0],crank)==1,"who quits with it in their pack has it there when they come back");})
            .thenIdle(60).thenExecute(()->{h.assertTrue(tower(f).getInt("Night")==2&&!tower(f).getBoolean("Power"),"it is their second night, and it is dark");
                if(carried(p[0],crank)==0)use(p[0],LookoutTower.CRANK_HOOK);h.assertTrue(carried(p[0],crank)==1,"there is a crank to be had");take(p[0],slot(p[0],crank));
                var g=b.offset(LookoutTower.GENERATOR);p[0].moveTo(g.getX()+2.5,g.getY(),g.getZ()+.5,90,30);p[0].setDeltaMovement(Vec3.ZERO);
                for(int i=0;i<=LookoutNight.TURNS;i++)use(p[0],LookoutTower.GENERATOR);h.assertTrue(tower(f).getBoolean("Power"),"the diesel catches");
                var at=b.offset(LookoutTower.FINDER);p[0].moveTo(at.getX()+1.7,at.getY(),at.getZ()+.5,0,60);p[0].setDeltaMovement(Vec3.ZERO);})
            .thenIdle(60).thenExecute(()->h.assertTrue(f.own(p[0],P).getBoolean("Powered202")&&carried(p[0],crank)==1&&stage(f,LookoutTower.CRANK_HOOK)==1,
                "back in the warm cab the night is done, with the one crank there is: step "+tower(f).getInt("Step")+", in the pack "+carried(p[0],crank)+", on the hook "+(1-stage(f,LookoutTower.CRANK_HOOK)))).thenSucceed();
    }
    @AfterBatch(batch="lookout_back_crank") public static void backCrankDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="lookout_back_tarps",timeoutTicks=3000)
    public static void whoeverComesBackWithTheTarpsBringsNoThird(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={reader(f,"lookout_back_tarps",3)};var stays=reader(f,"lookout_back_friend",3);var tarp=LookoutRegistry.TARP_ITEM.get();
        h.startSequence().thenWaitUntil(()->h.assertTrue(tower(f).getInt("Night")==3&&tower(f).getBoolean("Started")&&piles(f)==2,"the third night begins, with two tarps folded by the stove"))
            .thenExecute(()->{for(var at:LookoutTower.TARPS)use(p[0],at);h.assertTrue(carried(p[0],tarp)==2&&piles(f)==0,"one of them picks up both");CameBackTests.quits(f,p[0]);})
            .thenWaitUntil(()->h.assertTrue(piles(f)==2,"both lie by the stove again")).thenIdle(300)
            .thenExecute(()->{use(stays,LookoutTower.TARPS.get(0));take(stays,slot(stays,tarp));use(stays,LookoutTower.cord(0,LookoutTower.CZ));h.assertTrue(wall(f,0)==LookoutBlock.Kind.TARP,"the friend lashes one over the north frame");use(stays,LookoutTower.TARPS.get(1));p[0]=CameBackTests.back(f,p[0]);})
            .thenIdle(60).thenExecute(()->h.assertTrue(wall(f,0)==LookoutBlock.Kind.TARP&&carried(stays,tarp)==1&&carried(p[0],tarp)==0&&piles(f)==0,
                "there are two, and there are not three: one on the frame, with the friend "+carried(stays,tarp)+", with whoever is back "+carried(p[0],tarp)+", by the stove "+piles(f))).thenSucceed();
    }
    @AfterBatch(batch="lookout_back_tarps") public static void backTarpsDone(ServerLevel l){close();}
}
