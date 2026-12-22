package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 0.4.826: a reader drawn as somebody else (Tilly at the Pell house, the diver's partner at the lake). The figure stands where the reader
 * stands and turns as they turn, and what they say aloud is over its head. A body that is refused is never reported drawn, so until now
 * their words went with it: nobody saw Tilly answer.
 */
final class StandInLook {
    private StandInLook(){}
    /** The figure in place of the reader's own body, {@code down} blocks lower than they are. */
    static void draw(RenderPlayerEvent.Pre e,LiteraryActor figure,double down){
        e.setCanceled(true);var player=e.getEntity();float partial=e.getPartialTick();
        figure.yBodyRot=player.yBodyRot;figure.yBodyRotO=player.yBodyRotO;figure.yHeadRot=player.yHeadRot;figure.yHeadRotO=player.yHeadRotO;
        figure.setXRot(player.getXRot());figure.xRotO=player.xRotO;figure.setYRot(player.getYRot());figure.yRotO=player.yRotO;
        var pose=e.getPoseStack();pose.pushPose();pose.translate(0,-down,0);
        var renderer=Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(figure);
        renderer.render(figure,Mth.lerp(partial,player.yRotO,player.getYRot()),partial,pose,e.getMultiBufferSource(),e.getPackedLight());
        SpokenClient.draw(player,partial,pose,e.getMultiBufferSource(),e.getPackedLight());
        pose.popPose();
    }
}
