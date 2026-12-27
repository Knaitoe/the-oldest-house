package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.StoryPieces;
import io.github.knaitoe.theoldesthouse.labyrinth.PieceItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 0.4.758 (docs/BUILDING_OUTSIDE_0_4_758.md): a story piece in the hand and the inventory is drawn as the block it places, in the kind
 * it carries (its item model is the shared item/story_piece, a block's display without a model of its own). The local reader's recipe
 * book decides what a stonecutter shows them.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class PieceClient {
    private PieceClient(){}
    private static BlockEntityWithoutLevelRenderer renderer;
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){
        StoryPieces.clientKnows=(p,id)->p instanceof LocalPlayer local&&local.getRecipeBook().contains(id);
    }
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent e){
        var items=StoryPieces.items();if(items.isEmpty())return;
        e.registerItem(new IClientItemExtensions(){
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer(){
                if(renderer==null){
                    var mc=Minecraft.getInstance();
                    renderer=new BlockEntityWithoutLevelRenderer(mc.getBlockEntityRenderDispatcher(),mc.getEntityModels()){
                        @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
                            // 0.4.800: the mask worn is drawn on the face (MaskLayer), not as its block on top of the head.
                            if(context==ItemDisplayContext.HEAD&&PieceItem.mask(stack))return;
                            var state=StoryPieces.state(stack);pose.pushPose();
                            if(context==ItemDisplayContext.GUI)inSlot(state,pose);
                            drawModel(state,pose,buffers,light,overlay);pose.popPose();
                        }
                    };
                }
                return renderer;
            }
        },items.toArray(Item[]::new));
    }
    /** How a piece stands in its slot: this much smaller, and this point of it in the slot's middle; the model it was worked out from. */
    private record Placed(BakedModel model,float scale,Vector3f middle){}
    private static final java.util.Map<BlockState,Placed> PLACED=new java.util.HashMap<>();
    /**
     * 0.4.846: a piece larger than its own cell (a windmill's wheel, a double bed, a door in its frame) lay over the slots around it, in the inventory
     * and in the stonecutter's list. It is drawn as much smaller as it must be to stay in its own, its middle in the slot's. Whatever fits is drawn as
     * before, the size of a block.
     */
    private static void inSlot(BlockState state,PoseStack pose){
        var model=Minecraft.getInstance().getBlockRenderer().getBlockModel(state);var at=PLACED.get(state);
        if(at==null||at.model!=model)PLACED.put(state,at=placed(state,model));
        if(at.scale==1)return;
        pose.translate(.5F,.5F,.5F);pose.scale(at.scale,at.scale,at.scale);pose.translate(-at.middle.x,-at.middle.y,-at.middle.z);
    }
    private static Placed placed(BlockState state,BakedModel model){
        // The turn and the size item/story_piece gives a piece in a slot: the game's own for a block.
        var turn=new Quaternionf().rotationXYZ(30*Mth.DEG_TO_RAD,225*Mth.DEG_TO_RAD,0);float size=.625F,x0=0,y0=0,x1=0,y1=0;
        var sides=new java.util.ArrayList<>(java.util.Arrays.asList(Direction.values()));sides.add(null);
        for(var side:sides)for(var quad:model.getQuads(state,side,RandomSource.create(42L),ModelData.EMPTY,null)){
            int[] v=quad.getVertices();
            for(int i=0;i<4;i++){
                var p=new Vector3f(Float.intBitsToFloat(v[i*8])-.5F,Float.intBitsToFloat(v[i*8+1])-.5F,Float.intBitsToFloat(v[i*8+2])-.5F).rotate(turn).mul(size);
                x0=Math.min(x0,p.x);x1=Math.max(x1,p.x);y0=Math.min(y0,p.y);y1=Math.max(y1,p.y);
            }
        }
        if(Math.max(Math.max(-x0,x1),Math.max(-y0,y1))<=.5F)return new Placed(model,1,new Vector3f());
        var middle=new Vector3f((x0+x1)/2,(y0+y1)/2,0).div(size).rotate(turn.conjugate(new Quaternionf())).add(.5F,.5F,.5F);
        return new Placed(model,Math.min(.999F,15F/16/Math.max(x1-x0,y1-y0)),middle);
    }
    /**
     * The block's baked model only. renderSingleBlock would hand a block drawn by its block entity back to the item renderer of
     * block.asItem(), which is this piece, and recurse until the stack overflows (run 1792, the Backseat clients). Such a block draws
     * whatever its baked model holds here.
     */
    static void drawModel(BlockState state,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(state.getRenderShape()==RenderShape.INVISIBLE)return;
        var mc=Minecraft.getInstance();var blocks=mc.getBlockRenderer();
        BakedModel model=blocks.getBlockModel(state);
        int color=mc.getBlockColors().getColor(state,null,null,0);
        float r=(color>>16&255)/255F,g=(color>>8&255)/255F,b=(color&255)/255F;
        for(RenderType type:model.getRenderTypes(state,RandomSource.create(42L),ModelData.EMPTY))
            blocks.getModelRenderer().renderModel(pose.last(),buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type,false)),state,model,r,g,b,light,overlay,ModelData.EMPTY,type);
        drawBlockEntity(state,pose,buffers,light,overlay);
    }
    /** A block drawn by its block entity: a loose one of its own, drawn by its renderer the way a chest item is. One that will not draw is left to its model. */
    private static final java.util.Map<BlockState,BlockEntity> LOOSE=new java.util.HashMap<>();
    private static final java.util.Set<BlockState> BROKEN=new java.util.HashSet<>();
    static void drawBlockEntity(BlockState state,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(!(state.getBlock() instanceof EntityBlock entity)||BROKEN.contains(state))return;
        try{
            var be=LOOSE.computeIfAbsent(state,s->entity.newBlockEntity(BlockPos.ZERO,s));
            if(be==null){BROKEN.add(state);return;}
            if(Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be)==null)return;
            Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(be,pose,buffers,light,overlay);
        }catch(RuntimeException ex){BROKEN.add(state);LOOSE.remove(state);}
    }
}
