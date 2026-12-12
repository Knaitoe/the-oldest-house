package io.github.knaitoe.theoldesthouse.client.mixin;

import io.github.knaitoe.theoldesthouse.client.OffSeasonClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.4.814, Off Season (OffSeasonClient): the view from above. After the camera is set up for the frame, while the reader is watching,
 * it is moved over their bed and turned to look straight down, and counted as detached so their own body is drawn under it.
 */
@Mixin(Camera.class)
public abstract class OffSeasonCameraMixin {
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow private boolean detached;
    @Inject(method="setup",at=@At("TAIL"))
    private void offSeason$fromAbove(BlockGetter level,Entity entity,boolean detached,boolean reverse,float partial,CallbackInfo ci){
        var mc=Minecraft.getInstance();
        if(entity!=mc.player||(Object)this!=mc.gameRenderer.getMainCamera()||!OffSeasonClient.watching())return;
        this.detached=true;
        setRotation(OffSeasonClient.yaw(),90F);
        setPosition(OffSeasonClient.x(),OffSeasonClient.y(),OffSeasonClient.z());
    }
}
