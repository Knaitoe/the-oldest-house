package io.github.knaitoe.theoldesthouse.client.mixin;

import io.github.knaitoe.theoldesthouse.client.HeldViewClient;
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
 * A view held away from the reader's body (HeldViewClient): after the camera is set up for the frame, while one is held, it is moved
 * and turned as the payload said, and counted as detached so the reader's own body is drawn where it is.
 */
@Mixin(Camera.class)
public abstract class HeldViewCameraMixin {
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow private boolean detached;
    @Inject(method="setup",at=@At("TAIL"))
    private void held$view(BlockGetter level,Entity entity,boolean detached,boolean reverse,float partial,CallbackInfo ci){
        var mc=Minecraft.getInstance();
        if(entity!=mc.player||(Object)this!=mc.gameRenderer.getMainCamera()||!HeldViewClient.watching())return;
        this.detached=true;
        setRotation(HeldViewClient.yaw(),HeldViewClient.pitch());
        setPosition(HeldViewClient.x(),HeldViewClient.y(),HeldViewClient.z());
    }
}
