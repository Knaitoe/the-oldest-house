package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.TableTennisPayload;
import io.github.knaitoe.theoldesthouse.network.TableTennisStrokePayload;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): table tennis on a reader's own screen. With a table's paddle in hand the two mouse buttons strike the ball,
 * where the crosshair is on the far half of the table ({@link TableTennisView}); the ball, the paddles nobody has and the score are drawn at the table
 * for everyone near, and everything the ball does is heard there.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class TableTennisClient {
    private TableTennisClient(){}
    static final Map<BlockPos,TableTennisView> VIEWS=new HashMap<>();
    public static @Nullable TableTennisView view(BlockPos anchor){return VIEWS.get(anchor);}
    public static void state(TableTennisPayload p){VIEWS.computeIfAbsent(p.table().immutable(),k->new TableTennisView()).state(p.info());}
    /** One click is one stroke, however long the button is held. */
    private static boolean driving,pushing;

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null){VIEWS.clear();driving=pushing=false;return;}
        if(!mc.options.keyAttack.isDown())driving=false;if(!mc.options.keyUse.isDown())pushing=false;
        if(mc.isPaused())return;
        VIEWS.keySet().removeIf(at->at.distSqr(mc.player.blockPosition())>80*80||!TableTennisBlock.is(mc.level.getBlockState(at)));
        VIEWS.forEach((at,v)->{
            var f=facing(mc.level,at);
            v.tick(h->{var w=TableTennisBlock.toWorld(at,f,h.where().x,h.where().y,h.where().z);sound(mc.level,h.sound(),w);});
            if(holds(mc.player,at)){int end=v.endOf(mc.player.getUUID());if(end>=0)send(mc.player,at,v.due(end,TableTennisBlock.toTable(at,f,mc.player.position())));}
        });
    }
    private static Direction facing(Level l,BlockPos at){return l.getBlockState(at).getValue(TableTennisBlock.FACING);}
    private static boolean holds(LocalPlayer p,BlockPos at){return p.getMainHandItem().getItem() instanceof PaddleItem&&at.equals(LentThings.home(p.getMainHandItem()));}
    private static void sound(Level l,TableTennis.Sound s,Vec3 at){
        float high=.94F+l.random.nextFloat()*.12F;
        switch(s){
            case HIT->l.playLocalSound(at.x,at.y,at.z,CampGamesRegistry.TENNIS_HIT.get(),SoundSource.PLAYERS,.9F,high,false);
            case TABLE->l.playLocalSound(at.x,at.y,at.z,CampGamesRegistry.TENNIS_TABLE.get(),SoundSource.BLOCKS,.8F,high,false);
            case NET->l.playLocalSound(at.x,at.y,at.z,CampGamesRegistry.TENNIS_NET.get(),SoundSource.BLOCKS,.7F,high,false);
            case FLOOR->l.playLocalSound(at.x,at.y,at.z,CampGamesRegistry.TENNIS_FLOOR.get(),SoundSource.BLOCKS,.6F,high,false);
        }
    }
    @SubscribeEvent public static void click(InputEvent.InteractionKeyMappingTriggered e){
        var mc=Minecraft.getInstance();var p=mc.player;if(p==null||mc.level==null||e.isPickBlock()||!(p.getMainHandItem().getItem() instanceof PaddleItem))return;
        var at=LentThings.home(p.getMainHandItem());var v=at==null?null:VIEWS.get(at);int end=v==null?-1:v.endOf(p.getUUID());if(end<0)return;
        // Crouching at the table, the paddle is being put down; and with no ball to play, a door is still a door.
        boolean onTable=mc.hitResult instanceof BlockHitResult b&&TableTennisBlock.is(mc.level.getBlockState(b.getBlockPos()));
        if(e.isUseItem()&&(onTable?p.isShiftKeyDown():v.flight==null&&!v.turn(end)))return;
        e.setCanceled(true);e.setSwingHand(false);
        boolean drive=e.isAttack();if(drive?driving:pushing)return;if(drive)driving=true;else pushing=true;
        var f=facing(mc.level,at);var aim=aim(at,f,end,p.getEyePosition(),p.getLookAngle());
        p.swing(InteractionHand.MAIN_HAND);send(p,at,v.swing(end,TableTennisBlock.toTable(at,f,p.position()),aim[0],aim[1],drive));
    }
    /** With a paddle in hand the table is where the ball goes, and none of its cells is picked out. */
    @SubscribeEvent public static void outline(RenderHighlightEvent.Block e){
        var mc=Minecraft.getInstance();if(mc.player!=null&&mc.level!=null&&mc.player.getMainHandItem().getItem() instanceof PaddleItem&&TableTennisBlock.is(mc.level.getBlockState(e.getTarget().getBlockPos())))e.setCanceled(true);
    }
    private static void send(LocalPlayer p,BlockPos at,@Nullable TableTennisView.Claim c){
        if(c!=null)PacketDistributor.sendToServer(new TableTennisStrokePayload(at,c.serial(),c.time(),c.depth(),c.across(),c.drive()));
    }
    /** Where on the far half someone is looking: how far past the net, and how far across. Over the table's end, or not down at it, is as deep as it goes. */
    public static double[] aim(BlockPos at,Direction facing,int end,Vec3 eye,Vec3 look){
        var o=TableTennisBlock.toTable(at,facing,eye);var d=TableTennisBlock.toTable(at,facing,eye.add(look)).subtract(o);int far=end==0?1:-1;
        double depth=Double.POSITIVE_INFINITY,across=o.z;
        if(d.y<-.01){double t=(TableTennis.TOP-o.y)/d.y;depth=far*(o.x+d.x*t);across=o.z+d.z*t;}
        if(depth>TableTennis.depth(depth)&&far*d.x>.01){depth=TableTennis.depth(depth);across=o.z+d.z*(far*depth-o.x)/d.x;}
        return new double[]{TableTennis.depth(depth),TableTennis.across(across)};
    }

    private static ResourceLocation art(String name){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/camp_games/"+name+".png");}
    static final ResourceLocation BALL=art("ball"),SHADOW=art("ball_shadow"),AIM=art("aim");
    /** The ball, its shadow, the paddles nobody has, the score, and for whoever is to play, where they are looking. */
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Renderer implements BlockEntityRenderer<TableTennisBlockEntity> {
        private final Font font;private final ItemRenderer items;
        public Renderer(BlockEntityRendererProvider.Context c){font=c.getFont();items=c.getItemRenderer();}
        @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerBlockEntityRenderer(CampGamesRegistry.TABLE_ENTITY.get(),Renderer::new);}
        @Override public void render(TableTennisBlockEntity be,float partial,PoseStack pose,MultiBufferSource out,int light,int overlay){
            var s=be.getBlockState();var l=be.getLevel();if(!TableTennisBlock.is(s)||l==null)return;
            var at=be.getBlockPos();var facing=s.getValue(TableTennisBlock.FACING);var v=VIEWS.get(at);var mc=Minecraft.getInstance();
            var middle=TableTennisBlock.middle(at,facing).subtract(at.getX(),at.getY(),at.getZ());int lit=light(l,TableTennisBlock.middle(at,facing).add(0,1,0));
            pose.pushPose();pose.translate(middle.x,middle.y,middle.z);
            // From here on the table's own measure holds: x along it, z to its right.
            pose.mulPose(Axis.YP.rotationDegrees(-90-facing.toYRot()));
            for(int end=0;end<2;end++)if(v==null||v.who[end]==null)paddle(l,pose,out,end,lit);
            score(pose,out,v,lit);
            var ball=v==null?null:v.ball(partial);
            if(ball==null)ball=resting(l,at,facing,v,partial);
            if(!inside(l,TableTennisBlock.toWorld(at,facing,ball.x,ball.y,ball.z)))ball(pose,out,ball,Math.max(light(l,TableTennisBlock.toWorld(at,facing,ball.x,ball.y,ball.z)),LightTexture.pack(10,0)));
            var me=mc.player;int end=v==null||me==null||!holds(me,at)?-1:v.endOf(me.getUUID());
            if(end>=0&&v.turn(end)&&!mc.options.hideGui){
                var aim=aim(at,facing,end,me.getEyePosition(partial),me.getViewVector(partial));int far=end==0?1:-1;
                flat(out.getBuffer(RenderType.entityTranslucent(AIM)),pose.last(),far*aim[0],TableTennis.TOP+.006,aim[1],.11,0xB0FFFFFF,LightTexture.FULL_BRIGHT);
            }
            pose.popPose();
        }
        /** With no ball in play: in the server's hand, or beside the red paddle. */
        private static Vec3 resting(Level l,BlockPos at,Direction facing,@Nullable TableTennisView v,float partial){
            if(v!=null&&v.hand>=0&&v.who[v.hand]!=null){var p=l.getPlayerByUUID(v.who[v.hand]);if(p!=null)return TableTennis.serveFrom(v.hand,TableTennisBlock.toTable(at,facing,p.getPosition(partial)).z).subtract(0,.1,0);}
            return new Vec3(-1.02,TableTennis.TOP+TableTennis.BALL,.16);
        }
        private static boolean inside(Level l,Vec3 w){var p=BlockPos.containing(w);return l.getBlockState(p).isSolidRender(l,p);}
        private static int light(Level l,Vec3 w){return LevelRenderer.getLightColor(l,BlockPos.containing(w));}
        private void paddle(Level l,PoseStack pose,MultiBufferSource out,int end,int lit){
            pose.pushPose();int side=end==0?-1:1;pose.translate(side*1.1,TableTennis.TOP+.03,-side*.5);
            pose.mulPose(Axis.YP.rotationDegrees(end==0?70:250));pose.mulPose(Axis.XP.rotationDegrees(90));pose.scale(.62F,.62F,.62F);
            items.renderStatic(new ItemStack(end==0?CampGamesRegistry.PADDLE_RED.get():CampGamesRegistry.PADDLE_BLACK.get()),ItemDisplayContext.FIXED,lit,OverlayTexture.NO_OVERLAY,pose,out,l,0);
            pose.popPose();
        }
        /** The counter clipped to the net's post, the same on both its sides: the red end's points on red, the black end's on black. */
        private void score(PoseStack pose,MultiBufferSource out,@Nullable TableTennisView v,int lit){
            for(int side=0;side<2;side++){
                pose.pushPose();pose.translate(0,16.9/16,19.75/16);pose.mulPose(Axis.YP.rotationDegrees(side==0?-90:90));pose.translate(0,0,.034);
                for(int end=0;end<2;end++){
                    var n=Integer.toString(v==null?0:v.points[end]);float s=1/46F;
                    pose.pushPose();pose.translate((end==0)==(side==0)?-1.75/16:1.75/16,0,0);pose.scale(s,-s,s);
                    font.drawInBatch(n,-(font.width(n)-1)/2F,-3.5F,0xFFF4F0E4,false,pose.last().pose(),out,Font.DisplayMode.POLYGON_OFFSET,0,lit);pose.popPose();
                }
                pose.popPose();
            }
        }
        private static void ball(PoseStack pose,MultiBufferSource out,Vec3 c,int lit){
            var m=pose.last();boolean over=Math.abs(c.x)<=TableTennis.HALF_LENGTH&&Math.abs(c.z)<=TableTennis.HALF_WIDTH&&c.y>TableTennis.TOP;
            double floor=over?TableTennis.TOP:0,up=c.y-floor;
            if(up<1.4)flat(out.getBuffer(RenderType.entityTranslucent(SHADOW)),m,c.x,floor+.004,c.z,.075+up*.03,(int)(150*(1-up/1.4))<<24|0xFFFFFF,lit);
            box(out.getBuffer(RenderType.entitySolid(BALL)),m,c,TableTennis.BALL,lit);
        }
        private static void flat(VertexConsumer b,PoseStack.Pose m,double x,double y,double z,double h,int argb,int lit){
            point(b,m,x-h,y,z-h,0,0,0,1,0,argb,lit);point(b,m,x-h,y,z+h,0,1,0,1,0,argb,lit);point(b,m,x+h,y,z+h,1,1,0,1,0,argb,lit);point(b,m,x+h,y,z-h,1,0,0,1,0,argb,lit);
        }
        /** The ball's picture holds its three sides in a row: from above, from the side, from below. */
        private static void box(VertexConsumer b,PoseStack.Pose m,Vec3 c,double h,int lit){
            double x0=c.x-h,x1=c.x+h,y0=c.y-h,y1=c.y+h,z0=c.z-h,z1=c.z+h;float top=.25F,side=.5F,under=.75F;int w=-1;
            quad(b,m,x0,y1,z0,x0,y1,z1,x1,y1,z1,x1,y1,z0,0,1,0,0,top,w,lit);quad(b,m,x0,y0,z1,x0,y0,z0,x1,y0,z0,x1,y0,z1,0,-1,0,side,under,w,lit);
            quad(b,m,x0,y1,z1,x0,y0,z1,x1,y0,z1,x1,y1,z1,0,0,1,top,side,w,lit);quad(b,m,x1,y1,z0,x1,y0,z0,x0,y0,z0,x0,y1,z0,0,0,-1,top,side,w,lit);
            quad(b,m,x0,y1,z0,x0,y0,z0,x0,y0,z1,x0,y1,z1,-1,0,0,top,side,w,lit);quad(b,m,x1,y1,z1,x1,y0,z1,x1,y0,z0,x1,y1,z0,1,0,0,top,side,w,lit);
        }
        private static void quad(VertexConsumer b,PoseStack.Pose m,double ax,double ay,double az,double bx,double by,double bz,double cx,double cy,double cz,double dx,double dy,double dz,float nx,float ny,float nz,float u0,float u1,int argb,int lit){
            point(b,m,ax,ay,az,u0,0,nx,ny,nz,argb,lit);point(b,m,bx,by,bz,u0,1,nx,ny,nz,argb,lit);point(b,m,cx,cy,cz,u1,1,nx,ny,nz,argb,lit);point(b,m,dx,dy,dz,u1,0,nx,ny,nz,argb,lit);
        }
        private static void point(VertexConsumer b,PoseStack.Pose m,double x,double y,double z,float u,float v,float nx,float ny,float nz,int argb,int lit){
            b.addVertex(m,(float)x,(float)y,(float)z).setColor(argb).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit).setNormal(m,nx,ny,nz);
        }
        @Override public AABB getRenderBoundingBox(TableTennisBlockEntity be){return be.renderBox();}
    }
}
