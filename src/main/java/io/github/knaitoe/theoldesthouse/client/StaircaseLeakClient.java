package io.github.knaitoe.theoldesthouse.client;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeakRooms;
import io.github.knaitoe.theoldesthouse.network.StaircaseLeakPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class StaircaseLeakClient {
    private static int lease,glow,glowMax;private static StaircaseLeakRooms.Kind kind=StaircaseLeakRooms.Kind.KITCHEN;private StaircaseLeakClient(){}
    public static void accept(StaircaseLeakPayload p){lease=p.active()?100:0;var all=StaircaseLeakRooms.Kind.values();if(p.active()&&p.kind()>=0&&p.kind()<all.length)kind=all[p.kind()];glow=glowMax=Math.max(0,Math.min(200,p.returnGlow()));}
    public static boolean active(){return lease>0;}
    /** 0.4.848: the air outside at the scene's hour has the color of its sky (tools/draw_household_house.py), so that far things pale into it: red, green, blue, and how near it begins and how far off it hides everything. */
    private static float[] air(){return switch(kind){
        case DINING,YARD->new float[]{.6F,.63F,.67F,8,56};
        case LAYBY->new float[]{.6F,.63F,.67F,3,24};
        case DAWN->new float[]{.34F,.39F,.48F,10,56};
        case DRIVE->new float[]{.045F,.06F,.11F,3,23};
        case LANDING->new float[]{.12F,.095F,.065F,8,36};
        default->new float[]{.045F,.06F,.11F,12,64};};}
    public static float returnLight(){return glowMax==0?0:(float)glow/glowMax;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||!mc.level.dimension().equals(HouseDimensions.INTERIOR)){lease=glow=glowMax=0;return;}if(lease>0)lease--;if(glow>0)glow--;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void color(ViewportEvent.ComputeFogColor e){if(active()){var a=air();e.setRed(a[0]);e.setGreen(a[1]);e.setBlue(a[2]);}else if(glow>0){float f=returnLight()*.055F;e.setRed(f);e.setGreen(f*.8F);e.setBlue(f*.6F);}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void fog(ViewportEvent.RenderFog e){if(active()){var a=air();e.setNearPlaneDistance(a[3]);e.setFarPlaneDistance(a[4]);e.setCanceled(true);}}
}
