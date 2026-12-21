package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.UncannyFurnitureBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** The world owns the final block throughout. Hide just its baked copy until the slide ends. */
final class FurnitureSlideClient {
    private static final Set<BlockPos> HIDDEN=ConcurrentHashMap.newKeySet();
    private static final List<Slide> moves=new ArrayList<>();
    private static ClientLevel level;
    private static final class Slide {
        final BlockPos from,to;
        final BlockState before;
        BlockState result;
        boolean showing;
        long requested;
        Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> pending;
        void rebuild(Minecraft mc,long now){
            requested=now;
            pending=new HashMap<>(HouseDoorSwingClient.rebuild(mc,to));
            if(!showing&&!net.minecraft.core.SectionPos.of(from).equals(net.minecraft.core.SectionPos.of(to)))
                pending.putAll(HouseDoorSwingClient.rebuild(mc,from));
        }
        long start=System.nanoTime();
        Slide(BlockPos from,BlockPos to){this.from=from;this.to=to;before=level.getBlockState(to);}
    }
    static boolean hidden(BlockPos pos){return !HIDDEN.isEmpty()&&HIDDEN.contains(pos);}
    static void clear(){
        var mc=Minecraft.getInstance();
        if(mc.level!=null&&mc.level==level)for(var at:HIDDEN)HouseDoorSwingClient.dirty(mc,at);
        moves.clear();HIDDEN.clear();level=null;
    }
    static void begin(BlockPos from,BlockPos to){
        var mc=Minecraft.getInstance();
        if(level!=mc.level)clear();
        level=mc.level;
        if(level==null||!level.isLoaded(to)||from.distManhattan(to)>1)return;
        moves.removeIf(m->{
            if(!m.to.equals(from)&&!m.to.equals(to))return false;
            if(HIDDEN.remove(m.to))HouseDoorSwingClient.dirty(mc,m.to);
            return true;
        });
        moves.add(new Slide(from,to));
    }
    static void frame(RenderLevelStageEvent event){
        if(moves.isEmpty())return;
        var mc=Minecraft.getInstance();
        if(level!=mc.level){clear();return;}
        long now=System.nanoTime();
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){
            for(var it=moves.iterator();it.hasNext();){
                var m=it.next();var state=level.getBlockState(m.to);
                if(m.result==null){
                    if(now-m.start>600_000_000L){it.remove();continue;}
                    boolean turn=m.from.equals(m.to);
                    if(turn&&state==m.before&&now-m.start<80_000_000L)continue;
                    if(!turn&&!level.isEmptyBlock(m.from))continue;
                    if(!(state.getBlock() instanceof HouseholdFurnitureBlock)&&!io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.is(state)&&!stool(state)&&
                        !(state.getBlock() instanceof UncannyFurnitureBlock&&state.getValue(UncannyFurnitureBlock.KIND)==UncannyFurnitureBlock.Kind.BOOKCASE))continue;
                    m.result=state;m.start=now;
                    HIDDEN.add(m.to);
                    m.rebuild(mc,now);
                }else if(state!=m.result){
                    HIDDEN.remove(m.to);HouseDoorSwingClient.dirty(mc,m.to);it.remove();
                }else if(m.pending==null&&now-m.start>=duration(m)){
                    HIDDEN.remove(m.to);
                    m.showing=true;
                    m.rebuild(mc,now);
                }
            }
        }else if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_ENTITIES){
            var camera=event.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();
            for(var it=moves.iterator();it.hasNext();){
                var m=it.next();
                if(m.result==null)continue;
                // Wait for the old mesh to disappear. Hold the last pose until its replacement is visible.
                if(m.pending!=null){
                    boolean ready=HouseDoorSwingClient.landed(m.pending);
                    boolean late=now-m.requested>=HouseDoorSwingClient.REBUILD_WAIT_NANOS;
                    if(late&&!ready){HouseDoorSwingClient.dirty(mc,m.to);HouseDoorSwingClient.dirty(mc,m.from);}
                    if(m.showing){
                        if(ready||late){it.remove();continue;}
                    }else{
                        if(!ready&&!late)continue;
                        m.pending=null;
                        m.start=now;
                    }
                }
                double t=Math.clamp((now-m.start)/(double)duration(m),0D,1D);
                double left=1-t*t*(3-2*t);
                var pose=new PoseStack();
                pose.translate(m.to.getX()-camera.x+(m.from.getX()-m.to.getX())*left,
                    m.to.getY()-camera.y,m.to.getZ()-camera.z+(m.from.getZ()-m.to.getZ())*left);
                if(m.from.equals(m.to)){
                    pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees((float)(90*left)));pose.translate(-.5,0,-.5);
                }
                mc.getBlockRenderer().renderSingleBlock(m.result,pose,buffers,
                    LevelRenderer.getLightColor(level,m.result,m.to),OverlayTexture.NO_OVERLAY);
            }
        }
    }
    /** 0.4.824: the laundry's stool, moved by a hand or put aside by a walker, slides as a light piece does. */
    private static boolean stool(BlockState s){
        return io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallBlock.Kind.STOOL);
    }
    private static long duration(Slide m){
        if(m.from.equals(m.to))return 240_000_000L;
        if(stool(m.result))return 310_000_000L;
        if(m.result.getBlock() instanceof UncannyFurnitureBlock)return 680_000_000L;
        // 0.4.824: the halls' own pieces; a heavy one drags slower.
        if(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.is(m.result))
            return m.result.getValue(io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.KIND).moves==io.github.knaitoe.theoldesthouse.labyrinth.HallFurnitureBlock.Moves.HEAVY?600_000_000L:310_000_000L;
        return switch(m.result.getValue(HouseholdFurnitureBlock.KIND)){
            case CANE_CHAIR,KITCHEN_STOOL -> 310_000_000L;
            default -> 460_000_000L;
        };
    }
}
