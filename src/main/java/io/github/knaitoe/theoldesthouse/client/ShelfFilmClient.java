package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.client.film.Film;
import io.github.knaitoe.theoldesthouse.client.film.Films;
import io.github.knaitoe.theoldesthouse.client.film.Tex;
import io.github.knaitoe.theoldesthouse.house.SeatEntity;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilms;
import io.github.knaitoe.theoldesthouse.labyrinth.WorkPrintBlock;
import io.github.knaitoe.theoldesthouse.network.ShelfFilmPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 0.4.831: the films from the closed shop's shelves on the sets that play them; which, and since when, the server says ({@link ShelfFilms}). Each is shot anew as it is watched,
 * a picture for every tick of the level's clock (client/film). They are made beside the game, one ahead, so that a slow one comes late and the game does not wait for it.
 * Whoever sits before a set and looks at it leans in, so that what is said can be read from a chair.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class ShelfFilmClient {
    private ShelfFilmClient(){}
    private record Picture(int tick,int[] abgr){}
    private static final class Screen {
        final ShelfFilm reel;final long start,told;
        /** Touched only by the work beside the game, one piece of it at a time. */
        private Film film;
        private CompletableFuture<Picture> work;private Picture next;private int shown=-1;private boolean broken;
        private final DynamicTexture glass=new DynamicTexture(Film.W,Film.H,false);private final ResourceLocation place;
        Screen(ShelfFilm reel,long start,long told){this.reel=reel;this.start=start;this.told=told;place=Minecraft.getInstance().getTextureManager().register("the_oldest_house_shelf_film",glass);}

        private Picture shoot(int tick){
            if(film==null)film=Films.of(reel);var rgb=film.frame(tick);var out=new int[rgb.length];
            for(int i=0;i<out.length;i++){int c=rgb[i];out[i]=0xFF000000|(c&255)<<16|c&0xFF00|c>>16&255;}return new Picture(tick,out);
        }
        /** What is on at a tick of it: lays the picture for it on the glass when that is ready, and has the next one made. */
        void turn(int now){
            if(work!=null&&work.isDone()){
                try{next=work.join();}catch(RuntimeException e){if(!broken)TheOldestHouse.LOGGER.warn("A film from the shop's shelves broke: {}",reel.key,e);broken=true;}
                work=null;
            }
            if(next!=null&&next.tick()<=now){
                var image=glass.getPixels();if(image!=null){for(int y=0;y<Film.H;y++)for(int x=0;x<Film.W;x++)image.setPixelRGBA(x,y,next.abgr()[y*Film.W+x]);glass.upload();}
                shown=next.tick();next=null;
            }
            int want=Math.min(shown<0?now:now+1,reel.length()-1);
            if(work==null&&next==null&&!broken&&want>shown)work=CompletableFuture.supplyAsync(()->shoot(want),Util.backgroundExecutor());
        }
    }
    private static final Map<BlockPos,Screen> SCREENS=new HashMap<>();private static @Nullable ClientLevel where;
    /** How far somebody in a chair has leaned toward the picture, 0 to 1, now and a tick ago. */
    private static float lean,leaned;
    private static final float LEAN=.5F;private static final int LEANING=15;

    public static void accept(ShelfFilmPayload p){
        var mc=Minecraft.getInstance();if(mc.level==null)return;if(mc.level!=where){forget();where=mc.level;}
        var before=SCREENS.remove(p.set());if(before!=null)mc.getTextureManager().release(before.place);
        var reel=p.reel();if(reel!=null)SCREENS.put(p.set(),new Screen(reel,p.start(),mc.level.getGameTime()));
    }
    /** What a set near the player shows, and how much of it: for the native visual proof. */
    public static @Nullable ShelfFilm on(BlockPos set){var s=SCREENS.get(set);return s==null?null:s.reel;}
    public static int shown(BlockPos set){var s=SCREENS.get(set);return s==null?-1:s.shown;}
    private static void forget(){var textures=Minecraft.getInstance().getTextureManager();for(var s:SCREENS.values())textures.release(s.place);SCREENS.clear();lean=leaned=0;}
    /** Another pack: every film is cast and built again out of it. */
    private static void again(){Tex.forget();var before=Map.copyOf(SCREENS);forget();before.forEach((at,s)->SCREENS.put(at,new Screen(s.reel,s.start,s.told)));}

    @SubscribeEvent public static void out(ClientPlayerNetworkEvent.LoggingOut e){Minecraft.getInstance().execute(()->{forget();where=null;Tex.forget();});}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();if(mc.isPaused())return;boolean watches=false;
        if(!SCREENS.isEmpty()&&mc.level!=null&&mc.player!=null){
            if(mc.level!=where){forget();where=mc.level;return;}
            for(var it=SCREENS.entrySet().iterator();it.hasNext();){
                var at=it.next();var s=at.getValue();long now=mc.level.getGameTime();
                // Over, too far off to be told of its end, or no longer playing: the set itself says so to whoever was not told.
                boolean dark=now-s.told>20&&mc.level.hasChunkAt(at.getKey())&&!plays(mc.level,at.getKey());
                if(dark||now-s.start>s.reel.length()+40||mc.player.distanceToSqr(Vec3.atCenterOf(at.getKey()))>Mth.square(ShelfFilms.NEAR+16)){it.remove();mc.getTextureManager().release(s.place);continue;}
                if(mc.player.getVehicle() instanceof SeatEntity&&looksAt(at.getKey()))watches=true;
            }
        }
        leaned=lean;lean=Mth.clamp(lean+(watches?1F:-1F)/LEANING,0,1);
    }
    private static boolean plays(ClientLevel l,BlockPos set){var s=l.getBlockState(set);return WorkPrintBlock.is(s,WorkPrintBlock.Kind.CRT)&&s.getValue(WorkPrintBlock.STAGE)==2;}
    /** Whether the player's look is on the glass or near it, from in front; once they have leaned in it may wander a little further. */
    private static boolean looksAt(BlockPos set){
        var mc=Minecraft.getInstance();if(!plays(mc.level,set))return false;
        var front=mc.level.getBlockState(set).getValue(WorkPrintBlock.FACING);var to=Vec3.atCenterOf(set).add(front.getStepX()*.45,.06,front.getStepZ()*.45).subtract(mc.player.getEyePosition());double off=to.length();
        return off<7&&to.x*front.getStepX()+to.z*front.getStepZ()<0&&mc.player.getViewVector(1).dot(to.scale(1/off))>(lean>0?.88:.94);
    }
    @SubscribeEvent public static void fov(ViewportEvent.ComputeFov e){
        if(lean<=0&&leaned<=0||!e.usedConfiguredFov())return;float k=Mth.lerp((float)e.getPartialTick(),leaned,lean);k=k*k*(3-2*k);
        e.setFOV(Comfort.narrow(e.getFOV(),1-(1-LEAN)*k));
    }
    /** Whoever leans in has nothing before the picture: not the case in their hand, nor the cross in the middle of their sight. */
    @SubscribeEvent public static void hand(RenderHandEvent e){if(lean>.2F)e.setCanceled(true);}
    @SubscribeEvent public static void cross(RenderGuiLayerEvent.Pre e){if(lean>.2F&&e.getName().equals(VanillaGuiLayers.CROSSHAIR))e.setCanceled(true);}
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||SCREENS.isEmpty())return;var mc=Minecraft.getInstance();if(mc.level==null||mc.level!=where)return;
        var eye=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();boolean any=false;
        for(var one:SCREENS.entrySet()){
            var set=one.getKey();var s=one.getValue();if(!mc.level.hasChunkAt(set)||!plays(mc.level,set))continue;var front=mc.level.getBlockState(set).getValue(WorkPrintBlock.FACING);
            var at=Vec3.atLowerCornerOf(set).subtract(eye);
            // Nobody sees it from behind.
            if((at.x+.5)*front.getStepX()+(at.z+.5)*front.getStepZ()>-.4)continue;
            s.turn(Mth.clamp((int)(mc.level.getGameTime()-s.start),0,s.reel.length()-1));if(s.shown<0)continue;
            var pose=new PoseStack();pose.translate(at.x,at.y,at.z);WorkPrintClient.quad(buffers.getBuffer(RenderType.text(s.place)),pose.last().pose(),front,WorkPrintClient.rect(false),0,0,1,1,255);any=true;
        }
        if(any)buffers.endBatch();
    }
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent e){e.registerReloadListener((ResourceManagerReloadListener)m->Minecraft.getInstance().execute(ShelfFilmClient::again));}
    }
}
