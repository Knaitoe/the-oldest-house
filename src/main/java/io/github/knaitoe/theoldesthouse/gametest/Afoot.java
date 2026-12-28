package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.OnFoot;
import io.github.knaitoe.theoldesthouse.network.NovelScenePayload;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.849: a reader's own body on a way through a place, moved as their game moves it. It walks, steps up, jumps, climbs, stoops and falls against
 * the blocks' real shapes, opens the doors and gates a hand opens, and lies flat only where the story lays it down or nothing else fits. Cases that set a reader down beyond a way
 * had hidden that nobody could go it: the Pitt's ropes home, the trail's scramble, the Repair Visit's stair (docs/ON_FOOT_0_4_849.md).
 * <p>
 * And for as long as the story has them flat, their own game has to be told so: it stands a player up at the end of every tick in which nobody says otherwise. When the story
 * lets go of them, they are not to be stood up inside the rock. A walk notes where either went wrong, and goes on; a case asks for it at its end ({@link #told}), so that a way
 * that is shut is heard of first.
 */
final class Afoot {
    /** A player's pace upright, and stooped or flat, in blocks a tick. */
    static final double WALK=.2158,LOW=.0647;
    /** Where a story first had a reader flat without a word to their own game, or let them up where they did not fit. */
    private static final Map<UUID,String> UNTOLD=new HashMap<>();
    /** Somewhere on the way. {@code low} is gone stooped; {@code search} is looked for as the walking body of the building rules looks for it. */
    private record Leg(double x,double y,double z,boolean low,boolean search){}
    private final ServerPlayer p;private final Vec3 base;private final Deque<Leg> way=new ArrayDeque<>();
    private double low=.16,rise,least=Double.MAX_VALUE;private int idle,lease,silent,ticks;private boolean flat,laid;private String stuck;private BooleanSupplier still=()->false;

    Afoot(ServerPlayer p,BlockPos base){this.p=p;this.base=Vec3.atLowerCornerOf(base);}
    /** Straight there, upright. */
    Afoot to(double x,double y,double z){way.add(new Leg(x,y,z,false,false));return this;}
    /** Straight there, stooped, as a player goes with the key held down: over no edge, and down no ladder. */
    Afoot stooped(double x,double y,double z){way.add(new Leg(x,y,z,true,false));return this;}
    /** There by whatever way there is for somebody upright. */
    Afoot find(double x,double y,double z){way.add(new Leg(x,y,z,false,true));return this;}
    /** Stooped and flat no faster than a player, for a way that is a race. */
    Afoot atAPlayersPace(){low=LOW;return this;}
    /** While this holds they keep still. */
    Afoot stillWhile(BooleanSupplier when){still=when;return this;}
    int ticks(){return ticks;}
    /** Whether the story had them flat anywhere on the way. */
    boolean wasFlat(){return flat;}

    /** Goes a way within a case, and fails it at once with the place where it ends if there is no getting on. The steps after it are not taken then, or the last of them to fail would be the one heard of. */
    static GameTestSequence walk(GameTestHelper h,GameTestSequence seq,String what,Supplier<Afoot> way){
        var on=new Afoot[1];
        return seq.thenExecute(()->on[0]=way.get()).thenWaitUntil(()->h.assertTrue(on[0].go(),"still on the way: "+what)).thenExecute(()->on[0].came(what)).thenWaitUntil(()->on[0].came(what));
    }
    /** Fails the case if this reader was ever laid down on their ways without their own game being told, or let up in a place too low for them. */
    static void told(ServerPlayer p){var where=UNTOLD.remove(p.getUUID());if(where!=null)throw new GameTestAssertException(where);}
    /**
     * Fails the case if the story lays a reader down in the open: where it does, something low is over them, or within two blocks and a half of them with nothing in between. Their own game does as it is told now, and wherever a
     * story had said too much they went on their stomachs through a room, over a lawn, on top of a bed. Every spot in these bounds is asked that has ground to stand on.
     * A child of just under a block's height does not stand up in a crawlspace of one block.
     */
    static void nobodyLiesInTheOpen(GameTestHelper h,ServerPlayer p,BlockPos base,BoundingBox within,BooleanSupplier laid){
        var level=p.level();var was=p.position();float yaw=p.getYRot();boolean ground=p.onGround();var low=new ArrayList<Vec3>();var open=new ArrayList<Vec3>();
        for(var cell:BlockPos.betweenClosed(within.minX(),within.minY(),within.minZ(),within.maxX(),within.maxY(),within.maxZ())){
            var shape=level.getBlockState(cell).getCollisionShape(level,cell);if(shape.isEmpty())continue;
            double top=cell.getY()+shape.max(Direction.Axis.Y);if(top>cell.getY()+.99&&level.getBlockState(cell.above()).isCollisionShapeFullBlock(level,cell.above()))continue;
            for(double x=.25;x<.8;x+=.25)for(double z=.25;z<.8;z+=.25){
                p.setPos(cell.getX()+x,top,cell.getZ()+z);p.setOnGround(true);if(!p.level().noCollision(p,p.getDimensions(Pose.SWIMMING).makeBoundingBox(p.position()).deflate(1e-7)))continue;
                boolean flat=false;for(int turn=0;turn<360&&!flat;turn+=90){p.setYRot(turn);flat=laid.getAsBoolean();}
                if(flat)(p.level().noCollision(p,p.getDimensions(Pose.STANDING).scale(1,1.05F).makeBoundingBox(p.position()).deflate(1e-7))?open:low).add(p.position());
            }
        }
        p.setPos(was);p.setYRot(yaw);p.setOnGround(ground);
        h.assertTrue(!low.isEmpty(),"there is a low way in these bounds");
        open.removeIf(o->low.stream().anyMatch(l->Math.abs(l.y-o.y)<1.3&&Math.hypot(l.x-o.x,l.z-o.z)<2.6&&clear(p,o,l)));
        h.assertTrue(open.isEmpty(),"the story lays its reader down in the open in "+open.size()+" spots: "+open.stream().limit(12).map(o->"["+(o.x-base.getX())+", "+Math.round((o.y-base.getY())*100)/100D+", "+(o.z-base.getZ())+"]").toList());
    }
    /** Up from the lower of the two, across, and down to it again. */
    private static boolean clear(ServerPlayer p,Vec3 from,Vec3 to){
        double top=Math.max(from.y,to.y)+.3;var way=new Vec3[]{from.add(0,.3,0),new Vec3(from.x,top,from.z),new Vec3(to.x,top,to.z),to.add(0,.3,0)};
        for(int i=1;i<way.length;i++)if(p.level().clip(new ClipContext(way[i-1],way[i],ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS)return false;
        return true;
    }
    /** One tick of the way; true once it has ended, wherever. */
    boolean go(){
        if(stuck!=null||way.isEmpty())return true;
        ticks++;hear();
        if(still.getAsBoolean())return false;
        var leg=way.peek();
        if(leg.search){
            way.poll();var found=route(base.add(leg.x,leg.y,leg.z));if(found==null){stuck="there is no way on foot from "+here()+" to ["+leg.x+", "+leg.y+", "+leg.z+"]";return true;}
            for(int i=found.size()-1;i>=0;i--)way.addFirst(found.get(i));
            least=Double.MAX_VALUE;idle=0;return false;
        }
        var aim=base.add(leg.x,leg.y,leg.z);double dx=aim.x-p.getX(),dz=aim.z-p.getZ(),far=Math.hypot(dx,dz),up=aim.y-p.getY();
        if(far<.09&&Math.abs(up)<.27){way.poll();least=Double.MAX_VALUE;idle=0;return way.isEmpty();}
        double left=far+Math.abs(up);if(left<least-.01){least=left;idle=0;}
        else if(++idle>90){stuck="there is no getting on from "+here()+" to ["+leg.x+", "+leg.y+", "+leg.z+"], "+p.getPose().name().toLowerCase(java.util.Locale.ROOT);return true;}
        if(p.getForcedPose()==null){
            var want=leg.low?Pose.CROUCHING:Pose.STANDING;p.setPose(fits(want)?want:fits(Pose.CROUCHING)?Pose.CROUCHING:Pose.SWIMMING);
        }
        p.setShiftKeyDown(leg.low);look(aim);if(far>.02)door(dx/far,dz/far);
        double pace=Math.min(far,p.getPose()==Pose.STANDING?WALK:low);
        if(p.onClimbable())rise=up>.02||p.horizontalCollision?.1176:up<-.02&&!leg.low?-.15:0;
        else if(p.onGround())rise=p.horizontalCollision||far<.4&&up>.6?.42:-.0784;
        else rise=(rise-.08)*.98;
        var step=new Vec3(far<1e-6?0:dx/far*pace,rise,far<1e-6?0:dz/far*pace);
        p.setDeltaMovement(step);p.move(MoverType.SELF,step);p.setDeltaMovement(Vec3.ZERO);
        if(p.verticalCollision)rise=0;
        return false;
    }
    /** Fails the case if the way ended before its end. */
    void came(String what){if(stuck!=null)throw new GameTestAssertException(what+": "+stuck);}

    /** Whoever walks looks where they walk; whoever climbs, where they will go on from there. */
    private void look(Vec3 aim){
        double dx=aim.x-p.getX(),dz=aim.z-p.getZ();
        if(Math.hypot(dx,dz)<=.1)for(var leg:way){dx=base.x+leg.x-p.getX();dz=base.z+leg.z-p.getZ();if(Math.hypot(dx,dz)>.3)break;}
        if(Math.hypot(dx,dz)>.02){float yaw=Mth.wrapDegrees((float)(Mth.atan2(dz,dx)*Mth.RAD_TO_DEG)-90);p.setYRot(yaw);p.setYHeadRot(yaw);}
    }
    private String here(){var r=p.position().subtract(base);return "["+Math.round(r.x*100)/100D+", "+Math.round(r.y*100)/100D+", "+Math.round(r.z*100)/100D+"]";}
    private boolean fits(Pose pose){return p.level().noCollision(p,p.getDimensions(pose).makeBoundingBox(p.position()).deflate(1e-7));}
    /** The story's word to the reader's own game, which holds for thirty ticks. */
    private void hear(){
        NativeTestPlayers.flush(p);
        for(var packet:NativeTestPlayers.packets(p))if(packet instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof NovelScenePayload s){if(s.mode()==16)lease=30;else if(s.mode()==17)lease=0;}
        lease--;if(p.getForcedPose()!=Pose.SWIMMING){
            if(laid&&!fits(p.getPose()))UNTOLD.putIfAbsent(p.getUUID(),"the story lets go of them at "+here()+", "+p.getPose().name().toLowerCase(java.util.Locale.ROOT)+", where they do not fit");
            laid=false;silent=0;return;}
        laid=true;
        flat=true;if(lease>0)silent=0;else if(++silent>10)UNTOLD.putIfAbsent(p.getUUID(),"the story has them flat at "+here()+" and their own game is not told");
    }
    private void door(double x,double z){
        for(double k:new double[]{.1,.7}){
            var at=BlockPos.containing(p.getX()+x*k,p.getY()+.2,p.getZ()+z*k);var s=p.level().getBlockState(at);
            if(s.getBlock() instanceof DoorBlock door&&door.type().canOpenByHand()&&!s.getValue(DoorBlock.OPEN))door.setOpen(null,p.level(),s,at,true);
            else if(s.getBlock() instanceof FenceGateBlock&&!s.getValue(FenceGateBlock.OPEN))p.level().setBlock(at,s.setValue(FenceGateBlock.OPEN,true),10);
        }
    }
    /** From where they are, the shortest way the walking body knows, middle of cell to middle of cell. */
    private List<Leg> route(Vec3 to){
        var from=p.blockPosition();var end=BlockPos.containing(to.x,to.y+.1,to.z);
        var ways=OnFoot.from(p.level(),BoundingBox.fromCorners(from,end).inflatedBy(12),from);OnFoot.Spot last=null;
        for(var s:ways.reached())if(s.x()==end.getX()&&s.z()==end.getZ()&&Math.abs(s.y()-to.y)<.7&&(last==null||Math.abs(s.y()-to.y)<Math.abs(last.y()-to.y)))last=s;
        if(last==null)return null;
        var next=new HashMap<OnFoot.Spot,OnFoot.Spot>();var open=new ArrayDeque<>(List.of(last));next.put(last,last);
        while(!open.isEmpty()){
            var s=open.poll();
            if(s.x()==from.getX()&&s.z()==from.getZ()&&Math.abs(s.y()-p.getY())<.7){
                var out=new ArrayList<Leg>();for(var at=s;;at=next.get(at)){out.add(new Leg(at.x()+.5-base.x,at.y()-base.y,at.z()+.5-base.z,false,false));if(at.equals(last))return out;}
            }
            for(var b:ways.before(s))if(next.putIfAbsent(b,s)==null)open.add(b);
        }
        return null;
    }
}
