package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.CardTables;
import io.github.knaitoe.theoldesthouse.labyrinth.InBetween;
import io.github.knaitoe.theoldesthouse.network.CardActionPayload;
import io.github.knaitoe.theoldesthouse.network.CardTablePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.4.797, cards (labyrinth.CardTables): a game as one seat sees it, looking down at what it is played on. The owner, December 7: "Can you
 * ensure the players play cards on whatever surface is underneath them? You can draft an outline for the layout but it should render
 * what's under them. Playing at a table is optional." The block under the players (the payload's surface) is drawn across the whole
 * screen from its own top texture, tinted as the world tints it, darker toward the edges; a chalk outline marks where the cards lie. The
 * two cards up are drawn as cards, a white face with the rank and suit in black or red, and the third between them face down until it is
 * turned; what was last said under them;
 * for players, the pot and each seat's shells. The buttons are what this seat may do now: a stake each, Pass; Again; Call it when offered;
 * Get up. Asked to a players' table: Sit in, No thanks. Escape gets up.
 * <p>With a snow seed, from {@link CardTables#SNOW_AFTER} ticks into the game flakes drift down behind the cards and the buttons, and snow
 * gathers along the screen's foot below the lowest button and on the top edges of the cards, deepening until {@link CardTables#SNOW_FULL}.
 */
public final class CardTableScreen extends Screen {
    static final int W=300,H=204,CW=38,CH=54,TILE=32,GROUND=0xFF3A3530,OUTLINE=0x90F2EFE6,CHALK=0xFFF2EBD3,PALE=0xFFE6E8E0,
        FACE=0xFFFAF7EE,FACE_EDGE=0xFF6C685E,RED=0xFFB3261E,BLACK=0xFF1D1D22,BACK=0xFF8E2433,BACK_EDGE=0xFF3A1C22,BACK_LACE=0xFFB04656,
        SNOW=0xFFF4F6FA,SNOW_SHADE=0xFFD6DEEA;
    private CardTablePayload view;private int px,py,ticks;private boolean closing;
    /** The surface's top texture and its tint, found once for the surface this screen was given. */
    private @javax.annotation.Nullable net.minecraft.client.renderer.texture.TextureAtlasSprite sprite;private int tint=-1,spriteFor=-1;

    CardTableScreen(CardTablePayload view){super(Component.literal(view.title()));this.view=view;}

    public static void accept(CardTablePayload p){
        var mc=Minecraft.getInstance();
        if(mc.screen instanceof CardTableScreen s&&s.view.table()==p.table()){
            if(p.phase()==CardTables.CLOSED){s.closing=true;mc.setScreen(null);}else s.update(p);
        }else if(p.phase()!=CardTables.CLOSED)mc.setScreen(new CardTableScreen(p));
        if(p.phase()==CardTables.CLOSED&&!p.said().isEmpty())mc.gui.setOverlayMessage(Component.literal(p.said()),false);
    }

    void update(CardTablePayload p){
        boolean turned=view.c()<0&&p.c()>=0;view=p;ticks=0;rebuildWidgets();
        if(turned)Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN,1.1F));
    }

    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){ticks++;}
    @Override public void onClose(){
        if(!closing)PacketDistributor.sendToServer(new CardActionPayload(view.table(),view.phase()==CardTables.ASKED?CardTables.NO:CardTables.LEAVE,0));
        closing=true;super.onClose();
    }
    private void send(int action,int arg){PacketDistributor.sendToServer(new CardActionPayload(view.table(),action,arg));}

    /** Whether this screen's reader is only watching someone else's hand at a dealer's table. */
    private boolean watching(){var me=Minecraft.getInstance().player;return !view.dealer().isEmpty()&&me!=null&&!view.whose().equals(me.getGameProfile().getName());}

    @Override protected void init(){
        px=(width-W)/2;py=Math.max(4,(height-H)/2);
        int y=py+H-26,x=px+10;
        if(view.phase()==CardTables.ASKED){x=button("Sit in",x,y,()->send(CardTables.SIT,0));button("No thanks",x,y,this::onClose);return;}
        if(view.mine()&&view.phase()==CardTables.UP){
            int sx=px+10,sy=py+H-48;
            for(int i=0;i<view.stakes().size();i++){final int k=i;String label=view.stakes().get(i);
                if(sx+font.width(label)+12>px+W-10){sx=px+10;sy-=22;}
                sx=button(label,sx,sy,()->send(CardTables.STAKE,k));}
            x=button("Pass",x,y,()->send(CardTables.PASS,0));
        }
        if(view.phase()==CardTables.SHOWN&&!watching())x=button("Again",x,y,()->send(CardTables.AGAIN,0));
        if(view.canCall())x=button("Call it",x,y,()->send(CardTables.CALL,0));
        button("Get up",x,y,this::onClose);
    }
    private int button(String label,int x,int y,Runnable r){int w=font.width(label)+12;addRenderableWidget(Button.builder(Component.literal(label),b->r.run()).bounds(x,y,w,18).build());return x+w+4;}

    // ---- the cards ----

    int[] cardXs(){int cx=px+W/2;return new int[]{cx-CW/2-CW-14,cx+CW/2+14,cx-CW/2};}
    int cardY(){return py+26;}

    void card(GuiGraphics g,int x,int y,int card){
        g.fill(x+2,y+3,x+CW+2,y+CH+3,0x70000000);
        if(card<0){Cells.draw(g,()->{
            g.fill(x,y,x+CW,y+CH,BACK_EDGE);g.fill(x+1,y+1,x+CW-1,y+CH-1,BACK);g.fill(x+3,y+3,x+CW-3,y+CH-3,BACK_EDGE);g.fill(x+4,y+4,x+CW-4,y+CH-4,BACK);
            for(int i=6;i<CW-6;i+=4)for(int j=6;j<CH-6;j+=4)if((i+j)/4%2==0)g.fill(x+i,y+j,x+i+2,y+j+2,BACK_LACE);
            });return;
        }
        int ink=InBetween.red(card)?RED:BLACK;String r=InBetween.rankName(card),s=InBetween.suitSign(card);
        g.fill(x,y,x+CW,y+CH,FACE_EDGE);g.fill(x+1,y+1,x+CW-1,y+CH-1,FACE);
        g.drawString(font,r,x+3,y+3,ink,false);g.drawString(font,s,x+3,y+12,ink,false);
        g.pose().pushPose();g.pose().translate(x+CW/2F,y+CH/2F,0);g.pose().scale(2,2,1);g.drawString(font,s,-font.width(s)/2,-4,ink,false);g.pose().popPose();
        g.drawString(font,r,x+CW-3-font.width(r),y+CH-11,ink,false);
    }

    // ---- the surface ----

    /** The surface's texture: the top face of its model, or its particle texture; its tint where the world tints it. */
    void find(){
        spriteFor=view.surface();sprite=null;tint=-1;
        var state=net.minecraft.world.level.block.Block.stateById(view.surface());if(state.isAir())return;
        var mc=Minecraft.getInstance();var model=mc.getBlockRenderer().getBlockModel(state);var rnd=net.minecraft.util.RandomSource.create(42L);
        net.minecraft.client.renderer.block.model.BakedQuad top=null;
        var up=model.getQuads(state,net.minecraft.core.Direction.UP,rnd);
        if(!up.isEmpty())top=up.get(0);
        else for(var q:model.getQuads(state,null,rnd))if(q.getDirection()==net.minecraft.core.Direction.UP){top=q;break;}
        sprite=top!=null?top.getSprite():mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
        if(top!=null&&top.isTinted()&&mc.level!=null&&mc.player!=null)tint=mc.getBlockColors().getColor(state,mc.level,mc.player.blockPosition(),top.getTintIndex());
    }
    void surface(GuiGraphics g){
        if(spriteFor!=view.surface())find();
        if(sprite==null){g.fill(0,0,width,height,GROUND);}
        else{
            float r=tint==-1?1:(tint>>16&255)/255F,gr=tint==-1?1:(tint>>8&255)/255F,b=tint==-1?1:(tint&255)/255F;
            for(int y=0;y<height;y+=TILE)for(int x=0;x<width;x+=TILE)g.blit(x,y,0,TILE,TILE,sprite,r*.8F,gr*.8F,b*.8F,1F);
        }
        // Darker toward the edges, as if the light is on the cards.
        int band=Math.max(24,height/4);
        Cells.draw(g,()->{g.fillGradient(0,0,width,band,0x90000000,0x00000000);g.fillGradient(0,height-band,width,height,0x00000000,0x90000000);
        for(int i=0;i<band;i+=4){int a=(int)(0x90*(1-i/(float)band));g.fill(i,0,i+4,height,a<<24);g.fill(width-i-4,0,width-i,height,a<<24);}});
    }
    /** The layout drafted in chalk: a line round where the cards lie and round each card's place. */
    void outline(GuiGraphics g){
        var xs=cardXs();int y=cardY();
        g.renderOutline(xs[0]-8,y-8,xs[1]+CW+8-(xs[0]-8),CH+16,OUTLINE);
        for(int x:xs)g.renderOutline(x-1,y-1,CW+2,CH+2,0x50F2EFE6);
    }

    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float partial){
        surface(g);
        outline(g);
        flakes(g,partial);
        if(view.phase()!=CardTables.WAIT&&view.phase()!=CardTables.ASKED){var xs=cardXs();card(g,xs[0],cardY(),view.a());card(g,xs[1],cardY(),view.b());card(g,xs[2],cardY(),view.c());}
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        super.render(g,mouseX,mouseY,partial);
        g.drawString(font,view.title(),px+10,py+9,CHALK,true);
        var me=Minecraft.getInstance().player;String whose=view.whose().isEmpty()?"":view.mine()?"Your hand.":me!=null&&view.whose().equals(me.getGameProfile().getName())?"":view.whose()+"'s hand.";
        if(!whose.isEmpty())g.drawString(font,whose,px+W-10-font.width(whose),py+9,PALE,true);
        int y=cardY()+CH+10;
        for(var line:font.split(Component.literal(view.said()),W-20)){if(y>py+H-70)break;g.drawString(font,line,px+10,y,PALE,true);y+=10;}
        String info=view.dealer().isEmpty()?"Pot "+view.pot()+"   "+view.seats():view.shells()>0?"Shells: "+view.shells()+(view.seats().isEmpty()?"":"   "+view.seats()):view.seats();
        if(!info.isBlank()){var lines=font.split(Component.literal(info),W-20);int iy=py+H-62;for(var line:lines){g.drawString(font,line,px+10,iy,CHALK,true);iy+=10;if(iy>py+H-50)break;}}
        settled(g,partial);
    }

    // ---- the snow ----

    /** How far into the snow this game is: 0 before it starts, 1 at its deepest; -1 for a game with none. */
    float snow(float partial){
        if(view.snow()==0)return -1;float age=view.age()+ticks+partial;
        return Mth.clamp((age-CardTables.SNOW_AFTER)/(float)(CardTables.SNOW_FULL-CardTables.SNOW_AFTER),0,1);
    }
    static long mix(long z){z=(z^(z>>>30))*0xbf58476d1ce4e5b9L;z=(z^(z>>>27))*0x94d049bb133111ebL;return z^(z>>>31);}
    static float unit(long seed,int i,int k){return (mix(seed+i*0x9E3779B97F4A7C15L+k)>>>40)/(float)(1L<<24);}

    void flakes(GuiGraphics g,float partial){
        float f=snow(partial);float age=view.age()+ticks+partial;if(f<0||age<CardTables.SNOW_AFTER)return;
        int n=8+(int)(72*f);float t=age-CardTables.SNOW_AFTER;
        Cells.draw(g,()->{for(int i=0;i<n;i++){
            float x0=unit(view.snow(),i,1)*width,speed=.25F+.6F*unit(view.snow(),i,2),phase=unit(view.snow(),i,3)*(height+10);
            int size=unit(view.snow(),i,4)<.3F?2:1;
            float y=(phase+t*speed)%(height+10)-5,x=x0+Mth.sin((t+i*13)*.04F)*4;
            g.fill((int)x,(int)y,(int)x+size,(int)y+size,0xE0FFFFFF);
        }});
    }

    /** The lowest edge of any button: the drift along the foot stays below it. */
    int lowestButton(){int low=0;for(GuiEventListener c:children())if(c instanceof LayoutElement e)low=Math.max(low,e.getY()+e.getHeight());return low;}

    void settled(GuiGraphics g,float partial){
        float f=snow(partial);if(f<=0)return;
        int top=lowestButton()+1;float depth=2+14*f;Cells.draw(g,()->{
        for(int x=0;x<width;x+=2){
            float wave=.6F+.25F*Mth.sin(x*.05F+unit(view.snow(),x/16,5)*6)+.15F*unit(view.snow(),x/4,6);
            int y=Math.max(top,height-(int)(depth*wave));if(y>=height)continue;
            g.fill(x,y,x+2,height,SNOW);g.fill(x,y,x+2,y+1,SNOW_SHADE);
        }
        if(view.phase()==CardTables.WAIT||view.phase()==CardTables.ASKED)return;
        float cap=1+4*f;
        for(int cx:cardXs()){int y=cardY();
            for(int i=1;i<CW-1;i++){int h=Math.max(1,(int)(cap*(.55F+.45F*unit(view.snow(),cx+i/3,7))));if(i<3||i>CW-4)h=Math.max(1,h-1);g.fill(cx+i,y-h,cx+i+1,y,SNOW);}
        }
        });
    }
}
