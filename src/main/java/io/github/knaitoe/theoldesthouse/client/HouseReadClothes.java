package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadWardrobe;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Only an actually borrowed garment is drawn (0.4.786: and Gil's coat from Until Evening, worn). No skin pixel, face or later House double is changed. */
public final class HouseReadClothes extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    public static final ModelLayerLocation STANDARD=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"read_coat"),"main"),SLIM=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"read_coat_slim"),"main");
    private final ModelPart cloth;
    private static int registered,registeredSlim;
    public static int registeredSlimSkins(){return registeredSlim;}
    public static int registeredSkins(){return registered;}
    HouseReadClothes(PlayerRenderer parent,EntityModelSet set,boolean slim){super(parent);cloth=set.bakeLayer(slim?SLIM:STANDARD);}
    public static LayerDefinition layer(boolean slim){
        var mesh=new MeshDefinition();var r=mesh.getRoot();float width=slim?3:4;
        r.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-4.35f,-.2f,-2.35f,8.7f,13,4.7f),PartPose.ZERO);
        r.addOrReplaceChild("right_arm",CubeListBuilder.create().texOffs(28,0).addBox(-width+.65f,-2.25f,-2.5f,width+.7f,12.5f,5),PartPose.ZERO);
        r.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(28,0).mirror().addBox(-1.35f,-2.25f,-2.5f,width+.7f,12.5f,5),PartPose.ZERO);
        r.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(0,18).addBox(-2.35f,7.8f,-2.4f,4.7f,4.5f,5),PartPose.ZERO);
        r.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(0,18).addBox(-2.35f,7.82f,-2.38f,4.7f,4.5f,5),PartPose.ZERO);
        // 0.4.166 (owner: "try to better anticipate player movement for the legs of the clothes ... so the clothes move with the
        // legs"): the coat's skirt is two halves, each hung from its own leg's hip, so it swings with the stride instead of
        // standing still while the legs walk through it. Same place and size as the single hem it replaces, in each leg's frame.
        r.addOrReplaceChild("right_hem",CubeListBuilder.create().texOffs(0,18).addBox(-2.6f,.85f,-2.45f,4.5f,5.6f,4.9f),PartPose.ZERO);
        r.addOrReplaceChild("left_hem",CubeListBuilder.create().texOffs(0,18).mirror().addBox(-1.9f,.85f,-2.45f,4.5f,5.6f,4.9f),PartPose.ZERO);
        r.addOrReplaceChild("scarf",CubeListBuilder.create().texOffs(28,18).addBox(-4.45f,-2.2f,-4.55f,8.9f,3.7f,9.1f),PartPose.ZERO);
        r.addOrReplaceChild("belt",CubeListBuilder.create().texOffs(28,18).addBox(-4.5f,8.8f,-2.5f,9,.9f,5),PartPose.ZERO);
        // 0.4.159: reading glasses, and the veil over an obscured face, each with its own small texture.
        r.addOrReplaceChild("glasses",CubeListBuilder.create().texOffs(0,0).addBox(-4,-5,-4.65f,8,2,1).texOffs(20,0).addBox(-4.7f,-4.95f,-3.7f,.5f,.5f,4.4f).addBox(4.2f,-4.95f,-3.7f,.5f,.5f,4.4f),PartPose.ZERO);
        r.addOrReplaceChild("veil",CubeListBuilder.create().texOffs(0,0).addBox(-4,-8,-4.75f,8,8,1,new CubeDeformation(.15f)),PartPose.ZERO);
        // 0.4.172: the everyday outfits, each on its own sheet (tools/house_read_wardrobe_art.py): a top on the body, cut short for
        // the crop top, with short sleeves; jeans or shorts, each leg its own; and the cut-offs' waistband below the crop top.
        var shirt=new CubeDeformation(.3f);var sleeve=new CubeDeformation(.32f);var jeans=new CubeDeformation(.22f);var shorts=new CubeDeformation(.24f);int arm=slim?3:4;
        r.addOrReplaceChild("top",CubeListBuilder.create().texOffs(0,0).addBox(-4,0,-2,8,12,4,shirt),PartPose.ZERO);
        r.addOrReplaceChild("crop",CubeListBuilder.create().texOffs(0,0).addBox(-4,0,-2,8,6,4,shirt),PartPose.ZERO);
        // 0.4.201: the bare midriff between the crop top and the waistband, over the body's own torso, in the skin it is drawn in.
        r.addOrReplaceChild("midriff",CubeListBuilder.create().texOffs(0,0).addBox(-4,6,-2,8,3,4,new CubeDeformation(.28f)),PartPose.ZERO);
        r.addOrReplaceChild("right_sleeve",CubeListBuilder.create().texOffs(24,0).addBox(1-arm,-2,-2,arm,5,4,sleeve),PartPose.ZERO);
        r.addOrReplaceChild("left_sleeve",CubeListBuilder.create().texOffs(24,0).mirror().addBox(-1,-2,-2,arm,5,4,sleeve),PartPose.ZERO);
        r.addOrReplaceChild("right_jeans",CubeListBuilder.create().texOffs(40,0).addBox(-2,0,-2,4,12,4,jeans),PartPose.ZERO);
        r.addOrReplaceChild("left_jeans",CubeListBuilder.create().texOffs(40,16).addBox(-2,0,-2,4,12,4,jeans),PartPose.ZERO);
        r.addOrReplaceChild("right_shorts",CubeListBuilder.create().texOffs(40,0).addBox(-2,0,-2,4,5,4,shorts),PartPose.ZERO);
        r.addOrReplaceChild("left_shorts",CubeListBuilder.create().texOffs(40,16).addBox(-2,0,-2,4,5,4,shorts),PartPose.ZERO);
        r.addOrReplaceChild("waist",CubeListBuilder.create().texOffs(0,16).addBox(-4,9,-2,8,3,4,new CubeDeformation(.26f)),PartPose.ZERO);
        return LayerDefinition.create(mesh,64,32);
    }
    private static void part(ModelPart parent,ModelPart garment,PoseStack pose,MultiBufferSource out,int light,ResourceLocation texture){pose.pushPose();parent.translateAndRotate(pose);garment.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(texture)),light,OverlayTexture.NO_OVERLAY);pose.popPose();}
    public static void glasses(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,PoseStack pose,MultiBufferSource out,int light){part(body.head,cloth.getChild("glasses"),pose,out,light,ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/house_read/specs.png"));}
    public static void veil(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,PoseStack pose,MultiBufferSource out,int light){pose.pushPose();body.head.translateAndRotate(pose);cloth.getChild("veil").render(pose,out.getBuffer(RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/house_read/veil.png"))),light,OverlayTexture.NO_OVERLAY);pose.popPose();}
    public static void coat(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,String type,PoseStack pose,MultiBufferSource out,int light){
        var tex=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/house_read/"+type+".png");
        var worn=HouseReadWardrobe.byId(type);if(worn!=null&&worn.outfit()){outfit(body,cloth,worn.cut(),tex,pose,out,light);return;}
        var garment=HouseReadWardrobe.byId(type);coat(body,cloth,tex,garment==null?HouseReadWardrobe.Cut.LONG:garment.cut(),pose,out,light);
    }
    /** A coat of the given cut on its sheet. */
    static void coat(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,ResourceLocation tex,HouseReadWardrobe.Cut cut,PoseStack pose,MultiBufferSource out,int light){
        part(body.body,cloth.getChild("body"),pose,out,light,tex);part(body.rightArm,cloth.getChild("right_arm"),pose,out,light,tex);part(body.leftArm,cloth.getChild("left_arm"),pose,out,light,tex);
        // 0.4.169: the mesh follows the coat's cut. A short jacket has a collar and no skirt; a long coat a skirt; a belted coat both
        // its skirt and its belt.
        if(cut==HouseReadWardrobe.Cut.SHORT)part(body.body,cloth.getChild("scarf"),pose,out,light,tex);else{part(body.rightLeg,cloth.getChild("right_hem"),pose,out,light,tex);part(body.leftLeg,cloth.getChild("left_hem"),pose,out,light,tex);}
        if(cut==HouseReadWardrobe.Cut.BELTED)part(body.body,cloth.getChild("belt"),pose,out,light,tex);
    }
    /** 0.4.786: Gil's coat from Until Evening, worn (LowryRegistry.Coat). */
    private static final ResourceLocation LOWRY_COAT=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/lowry/coat.png");
    /** 0.4.172: an outfit, the top and its bottoms together, each part on its own limb so it moves with the reader. */
    private static void outfit(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,HouseReadWardrobe.Cut cut,ResourceLocation tex,PoseStack pose,MultiBufferSource out,int light){
        part(body.body,cloth.getChild(cut==HouseReadWardrobe.Cut.CROP?"crop":"top"),pose,out,light,tex);
        if(cut!=HouseReadWardrobe.Cut.TANK){part(body.rightArm,cloth.getChild("right_sleeve"),pose,out,light,tex);part(body.leftArm,cloth.getChild("left_sleeve"),pose,out,light,tex);}
        String legs=cut==HouseReadWardrobe.Cut.TEE?"_jeans":"_shorts";part(body.rightLeg,cloth.getChild("right"+legs),pose,out,light,tex);part(body.leftLeg,cloth.getChild("left"+legs),pose,out,light,tex);
        if(cut==HouseReadWardrobe.Cut.CROP){part(body.body,cloth.getChild("waist"),pose,out,light,tex);midriff(body,cloth,pose,out,light);}
    }
    /** The skin drawn under the clothes, whose own bare skin the midriff matches; null for the local reader's (mirrors, looks). */
    private static ResourceLocation under;
    /** Each skin texture's bare skin colour, worked out once per texture (a reader's new House body is a new texture). */
    private static final java.util.Map<net.minecraft.client.renderer.texture.AbstractTexture,Integer> BARE=new java.util.WeakHashMap<>();
    private static final ResourceLocation MIDRIFF=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/house_read/midriff.png");
    /** A coat or outfit over the given skin (the wardrobe proof's bodies), the midriff matched to that skin. */
    public static void coat(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,String type,ResourceLocation skin,PoseStack pose,MultiBufferSource out,int light){
        var before=under;under=skin;try{coat(body,cloth,type,pose,out,light);}finally{under=before;}
    }
    /**
     * The colour the skin itself is painted in: the commonest skin colour on the lower face, below the eyes, as the House body
     * paints it (its tone plus the painter's shading), so the bare midriff is the same skin as the face and hands beside it.
     */
    static int bare(ResourceLocation skin){
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(skin==null&&mc.player!=null)skin=mc.player.getSkin().texture();
        int fallback=mc.player==null?0xc9966f:HouseBodyClient.tone(mc.player.getUUID());if(skin==null)return fallback;
        var texture=mc.getTextureManager().getTexture(skin);var known=BARE.get(texture);if(known!=null)return known;
        int colour=-1;
        if(texture instanceof net.minecraft.client.renderer.texture.DynamicTexture painted&&painted.getPixels()!=null)colour=HouseBodyClient.base(painted.getPixels());
        else try(var in=mc.getResourceManager().open(skin);var image=com.mojang.blaze3d.platform.NativeImage.read(in)){colour=HouseBodyClient.base(image);}catch(java.io.IOException|RuntimeException e){colour=-1;}
        colour=colour<0?fallback:colour&0xffffff;BARE.put(texture,colour);return colour;
    }
    private static void midriff(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,PoseStack pose,MultiBufferSource out,int light){
        pose.pushPose();body.body.translateAndRotate(pose);cloth.getChild("midriff").render(pose,out.getBuffer(RenderType.entityCutoutNoCull(MIDRIFF)),light,OverlayTexture.NO_OVERLAY,0xff000000|bare(under));pose.popPose();
    }
    public static void boots(net.minecraft.client.model.HumanoidModel<?> body,ModelPart cloth,String type,PoseStack pose,MultiBufferSource out,int light){var tex=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/house_read/"+type+".png");part(body.rightLeg,cloth.getChild("right_leg"),pose,out,light,tex);part(body.leftLeg,cloth.getChild("left_leg"),pose,out,light,tex);}
    public static void draw(PlayerModel<AbstractClientPlayer> body,ModelPart cloth,AbstractClientPlayer player,PoseStack pose,MultiBufferSource out,int light){
        ItemStack chest=player.getItemBySlot(EquipmentSlot.CHEST),feet=player.getItemBySlot(EquipmentSlot.FEET);
        if(chest.getItem() instanceof HouseReadRegistry.Garment garment)coat(body,cloth,garment.cloth,player.getSkin().texture(),pose,out,light);
        else if(chest.getItem() instanceof io.github.knaitoe.theoldesthouse.labyrinth.LowryRegistry.Coat)coat(body,cloth,LOWRY_COAT,HouseReadWardrobe.Cut.LONG,pose,out,light);
        if(feet.getItem() instanceof HouseReadRegistry.Garment boots)boots(body,cloth,boots.cloth,pose,out,light);
    }
    @Override public void render(PoseStack pose,MultiBufferSource out,int light,AbstractClientPlayer p,float walk,float amount,float partial,float age,float yaw,float pitch){if(!p.isInvisible())draw(getParentModel(),cloth,p,pose,out,light);}
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent public static void definitions(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(STANDARD,()->layer(false));e.registerLayerDefinition(SLIM,()->layer(true));}
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){for(var skin:e.getSkins())if(e.getSkin(skin) instanceof PlayerRenderer p){boolean slim=skin.toString().equalsIgnoreCase("slim");p.addLayer(new HouseReadClothes(p,e.getEntityModels(),slim));registered++;if(slim)registeredSlim++;}}
    }
}
