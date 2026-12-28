package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.783, Further Down (docs/FURTHER_DOWN_0_4_783.md): what the television behind the door shows between its two spells of snow.
 * This hall, seen from behind down its length (its panels, its carpet, its ceiling tiles and its lamps, no runner), and standing in it a
 * third of the screen high, back turned, a figure in the reader's own skin. It is drawn full bright on the set's screen while the set is
 * turned on snow's channel; turned on any other channel the set is off.
 */
public final class HouseReadHallTelevision {
    private HouseReadHallTelevision(){}
    /** The screen on the set's model, in sixteenths, its front face toward the model's south: left, bottom, right, top, and how far out. */
    static final float X0=2,Y0=11,X1=12,Y1=21,FRONT=14.22F;
    /** Where the figure's feet fall on the screen, as a share of its height, and how much of the screen's height they stand. */
    static final float FEET=.2F,TALL=1/3F;
    private static final ResourceLocation LAMP=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"block/house_read/hall_glass");

    /** Whether this fitting is the hall's set showing its picture. */
    public static boolean showing(BlockState s){
        return s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.CRT&&s.getValue(HouseReadPropBlock.TURNED)&&s.getValue(HouseReadPropBlock.LIFTED)==3;
    }
    /** Draws the picture on the set's screen, the pose at the set's block corner; in the local reader's skin, or the default one with none. */
    public static void draw(BlockState s,PoseStack pose,MultiBufferSource out,PlayerModel<net.minecraft.client.player.AbstractClientPlayer> standard,PlayerModel<net.minecraft.client.player.AbstractClientPlayer> slim){
        var mc=Minecraft.getInstance();
        PlayerSkin skin=mc.player!=null?mc.player.getSkin():DefaultPlayerSkin.get(java.util.UUID.nameUUIDFromBytes(new byte[]{7,8,3}));
        draw(s.getValue(HorizontalDirectionalBlock.FACING),skin.texture(),skin.model()==PlayerSkin.Model.SLIM?slim:standard,pose,out);
    }
    static void draw(Direction facing,ResourceLocation skin,PlayerModel<net.minecraft.client.player.AbstractClientPlayer> body,PoseStack pose,MultiBufferSource out){
        pose.pushPose();pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));pose.translate(-.5,0,-.5);
        float w=(X1-X0)/16F,h=(Y1-Y0)/16F,z=FRONT/16F;
        var lamp=mc().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(LAMP);
        HallwayPainting.paint(pose.last(),out,new Vec3(X0/16F,Y0/16F,z),new Vec3(w,0,0),new Vec3(0,h,0),new Vec3(0,0,1),.0004F,
            HouseReadRegistry.PANELS.get().defaultBlockState(),HouseReadRegistry.CARPET.get().defaultBlockState(),HouseReadRegistry.CEILING_TILE.get().defaultBlockState(),false,lamp);
        // The figure, as the mirror draws a reader pressed flat into its glass: here a little in front of the painted hall, its back to
        // whoever looks, its feet on the painted carpet a little way down the hall.
        body.setAllVisible(true);body.young=false;body.crouching=false;body.riding=false;body.attackTime=0;
        for(var part:new net.minecraft.client.model.geom.ModelPart[]{body.head,body.hat,body.body,body.jacket,body.leftArm,body.rightArm,body.leftSleeve,body.rightSleeve,body.leftLeg,body.rightLeg,body.leftPants,body.rightPants})part.resetPose();
        float scale=TALL*h/(2*HouseReadMirror.HALF);
        pose.pushPose();pose.translate((X0+X1)/32F-.5F,0,z+.009F-HouseReadMirror.GLASS);
        HouseReadMirror.reflect(body,null,skin,null,false,0,Y0/16F+FEET*h,0,scale,false,pose,out,LightTexture.FULL_BRIGHT);
        pose.popPose();
        pose.popPose();
    }
    private static Minecraft mc(){return Minecraft.getInstance();}
}
