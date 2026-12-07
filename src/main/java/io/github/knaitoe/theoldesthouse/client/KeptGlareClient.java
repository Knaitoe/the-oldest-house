package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.KeptSite;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 0.4.800, the owner's playtest notes ("try to make those 'blinding' rooms truly dazzling/blinding for the player"): the Kept's cells
 * white out the sight of a reader who looks into one open, the more the nearer and straighter (KeptSite.glare), and the whole of it
 * inside one. A shut door lets a thread of it out, flickering. A reader with their eyes shut (crouched, as the four ask) sees the glare
 * only as red through their eyelids. Nothing for a reader already blind, and less for one who has asked for fewer effects.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class KeptGlareClient {
    private KeptGlareClient(){}
    static final int WHITE=0xFFFBF0,LIDS=0x8A2216;

    /** How much of the local reader's sight the cells take, 0 to 1, or 0 outside the Kept. */
    static double glare(){
        var mc=Minecraft.getInstance();var origin=HouseSightlineState.origin();
        if(mc.player==null||mc.level==null||mc.player.isSpectator()||origin==null||mc.player.hasEffect(MobEffects.BLINDNESS))return 0;
        var camera=mc.gameRenderer.getMainCamera();var eye=camera.getPosition();
        if(LabyrinthPlaces.placeAt(origin,BlockPos.containing(eye))!=LabyrinthPlace.KEPT||!mc.level.dimension().equals(NovelRooms.dimension(LabyrinthPlace.KEPT)))return 0;
        var b=LabyrinthPlaces.base(origin,LabyrinthPlace.KEPT);if(b==null)return 0;
        var r=eye.subtract(b.getX(),b.getY(),b.getZ());
        if(KeptSite.inCell(r))return 1;
        var f=camera.getLookVector();var look=new Vec3(f.x(),f.y(),f.z());double most=0;
        for(int i=0;i<KeptSite.CELL_DOORS.length;i++){
            var at=b.offset(KeptSite.CELL_DOORS[i]);var st=mc.level.getBlockState(at);boolean open=st.hasProperty(DoorBlock.OPEN)&&st.getValue(DoorBlock.OPEN);
            double g=KeptSite.glare(r,look,i,open);if(g<=most)continue;
            // Only what can be seen: nothing stands between the eyes and the doorway.
            var door=new Vec3(at.getX()+.5,at.getY()+1,at.getZ()+.5);
            var ray=mc.level.clip(new ClipContext(eye,door,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,mc.player));
            if(ray.getType()!=HitResult.Type.MISS&&ray.getLocation().distanceToSqr(door)>1.2)continue;
            // A shut door's thread flickers.
            if(!open)g*=.6+.4*Math.sin((mc.level.getGameTime()+i*7)*.9);
            most=g;
        }
        return most;
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post e){
        double g=glare();if(g<=0)return;var mc=Minecraft.getInstance();
        boolean lids=mc.player.isShiftKeyDown();
        int alpha=(int)Math.round((lids?150:248)*g*Comfort.effects());if(alpha<=0)return;
        e.getGuiGraphics().fill(0,0,mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight(),Math.min(255,alpha)<<24|(lids?LIDS:WHITE));
    }
}
