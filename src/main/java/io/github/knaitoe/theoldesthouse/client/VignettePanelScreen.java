package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.VignetteSources;
import io.github.knaitoe.theoldesthouse.network.VignettePanelPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * TEMPORARY testing aid: a panel with a button for every vignette. Opened with F6 (rebindable, under Controls) or
 * {@code /ghosthouse test panel}; both ask the server, which answers operators only. A button runs
 * {@code /ghosthouse test vignette <id>}, which stands a door to that vignette in front of the player. Each button is named after
 * the vignette's source ({@link VignetteSources}), in order by title. A search box filters by title, author or id, and a scroll
 * bar on the right can be dragged. Vignettes not built yet are dimmed; their door still works and waits for the build.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class VignettePanelScreen extends Screen {
    public static final KeyMapping OPEN=new KeyMapping("key."+TheOldestHouse.MOD_ID+".vignette_panel",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_F6,CompanionKeyClient.CATEGORY);
    private static final int COLUMNS=2,ROW=22,TOP=58,BOTTOM=34,BAR=6;

    private record Entry(String id,String name,String by,String kind,boolean ready){}
    private final List<Entry> all=new ArrayList<>();
    private final List<Button> buttons=new ArrayList<>();
    private EditBox search;
    private int scroll;
    private boolean dragging;
    private String filter="";

    private VignettePanelScreen(VignettePanelPayload payload){
        super(Component.literal("Vignettes (testing)"));
        for(int i=0;i<payload.ids().size();i++){
            var id=payload.ids().get(i);var source=VignetteSources.of(id);
            all.add(new Entry(id,source==null?name(id):source.title(),source==null?"":source.by(),payload.kinds().get(i),payload.ready().get(i)));
        }
        all.sort(java.util.Comparator.comparing(e->sortKey(e.name())));
    }

    /** Sorted as a shelf is: "The Lottery" under L. */
    static String sortKey(String title){var t=title.toLowerCase(Locale.ROOT);for(var a:new String[]{"the ","a ","an "})if(t.startsWith(a))return t.substring(a.length());return t;}

    /** "people_lights" reads as "People lights": only for a vignette with no source written down. */
    static String name(String id){var words=id.replace('_',' ');return words.isEmpty()?words:Character.toUpperCase(words.charAt(0))+words.substring(1);}

    public static void accept(VignettePanelPayload payload){Minecraft.getInstance().setScreen(new VignettePanelScreen(payload));}

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        while(OPEN.consumeClick())if(mc.screen==null&&mc.player!=null&&mc.getConnection()!=null)mc.getConnection().sendCommand("ghosthouse test panel");
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Keys {
        private Keys(){}
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(OPEN);}
    }

    private List<Entry> shown(){
        var wanted=filter.toLowerCase(Locale.ROOT).trim();
        return all.stream().filter(e->wanted.isEmpty()||e.name().toLowerCase(Locale.ROOT).contains(wanted)||e.by().toLowerCase(Locale.ROOT).contains(wanted)||e.id().contains(wanted)).toList();
    }
    private int columnWidth(){return Math.min(220,(width-40-BAR-4)/COLUMNS);}
    private int gridLeft(){return (width-columnWidth()*COLUMNS-BAR-4)/2;}
    private int totalRows(){return (shown().size()+COLUMNS-1)/COLUMNS;}
    private int maxScroll(){return Math.max(0,totalRows()-rowsVisible());}
    private int rowsVisible(){return Math.max(1,(height-TOP-BOTTOM)/ROW);}

    @Override protected void init(){
        search=new EditBox(font,width/2-100,30,200,18,Component.literal("Search"));
        search.setHint(Component.literal("Search vignettes").withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(filter);search.setResponder(text->{filter=text;scroll=0;layout();});
        addRenderableWidget(search);setInitialFocus(search);
        addRenderableWidget(Button.builder(Component.literal("Close"),b->onClose()).bounds(width/2-50,height-26,100,20).build());
        layout();
    }

    private void layout(){
        for(var b:buttons)removeWidget(b);buttons.clear();
        var list=shown();int cw=columnWidth(),left=gridLeft(),rows=rowsVisible();
        scroll=Math.max(0,Math.min(scroll,maxScroll()));
        for(int i=scroll*COLUMNS;i<list.size()&&i<(scroll+rows)*COLUMNS;i++){
            var e=list.get(i);int slot=i-scroll*COLUMNS;
            var label=Component.literal(fit(e.name(),cw-12)).withStyle(e.ready()?ChatFormatting.WHITE:ChatFormatting.GRAY);
            var tip=Component.literal(e.name()).append(Component.literal((e.by().isEmpty()?"":"\n"+e.by())+"\n"+e.id()+" / "+e.kind()+(e.ready()?"":"\nnot built yet: the door waits for it")).withStyle(ChatFormatting.GRAY));
            var b=Button.builder(label,x->go(e)).bounds(left+(slot%COLUMNS)*cw+2,TOP+(slot/COLUMNS)*ROW,cw-4,20).tooltip(Tooltip.create(tip)).build();
            buttons.add(addRenderableWidget(b));
        }
    }

    /** The title cut to fit the button, with an ellipsis; the tooltip has it whole. */
    private String fit(String text,int room){
        if(font.width(text)<=room)return text;
        return font.plainSubstrByWidth(text,room-font.width("\u2026")).stripTrailing()+"\u2026";
    }

    // The scroll bar: a track the height of the grid at its right, with a thumb sized to the share of rows on screen.
    private int barX(){return gridLeft()+columnWidth()*COLUMNS+4;}
    private int trackHeight(){return rowsVisible()*ROW-2;}
    private int thumbHeight(){return Math.max(12,trackHeight()*rowsVisible()/Math.max(1,totalRows()));}
    private int thumbY(){int max=maxScroll();return TOP+(max==0?0:(trackHeight()-thumbHeight())*scroll/max);}
    private boolean onBar(double x,double y){return maxScroll()>0&&x>=barX()&&x<barX()+BAR&&y>=TOP&&y<TOP+trackHeight();}
    private void dragTo(double y){
        int room=trackHeight()-thumbHeight();if(room<=0)return;
        int to=(int)Math.round((y-TOP-thumbHeight()/2.0)*maxScroll()/room);
        if(to!=scroll){scroll=to;layout();}
    }

    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0&&onBar(x,y)){dragging=true;dragTo(y);return true;}
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(dragging){dragTo(y);return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(dragging&&button==0){dragging=false;return true;}
        return super.mouseReleased(x,y,button);
    }

    private void go(Entry e){
        var mc=Minecraft.getInstance();onClose();
        if(mc.getConnection()!=null)mc.getConnection().sendCommand("ghosthouse test vignette "+e.id());
    }

    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        scroll-=(int)Math.signum(dy);layout();return true;
    }

    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==GLFW.GLFW_KEY_ENTER&&!shown().isEmpty()){go(shown().get(0));return true;}
        return super.keyPressed(key,scan,mods);
    }

    @Override public void render(GuiGraphics g,int x,int y,float delta){
        super.render(g,x,y,delta);
        g.drawCenteredString(font,title,width/2,12,0xFFFFFF);
        var list=shown();
        if(maxScroll()>0){
            int bx=barX(),hover=onBar(x,y)||dragging?0xFFE0E0E0:0xFFA0A0A0;
            g.fill(bx,TOP,bx+BAR,TOP+trackHeight(),0x80000000);
            g.fill(bx,thumbY(),bx+BAR,thumbY()+thumbHeight(),hover);
            g.fill(bx+BAR-1,thumbY(),bx+BAR,thumbY()+thumbHeight(),0xFF606060);
        }
        String count=list.size()+" of "+all.size()+"  /  Enter opens the first match";
        g.drawCenteredString(font,count,width/2,height-BOTTOM+(BOTTOM-26-9)/2-1,0xA0A0A0);
        if(list.isEmpty())g.drawCenteredString(font,"No vignette matches",width/2,TOP+10,0xA0A0A0);
    }

    @Override public boolean isPauseScreen(){return false;}
}
