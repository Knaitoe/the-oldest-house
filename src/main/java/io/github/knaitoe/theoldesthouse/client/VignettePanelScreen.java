package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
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
 * {@code /ghosthouse test vignette <id>}, which stands a door to that vignette in front of the player. A search box filters the
 * list by name. Vignettes not built yet are dimmed; their door still works and waits for the build.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class VignettePanelScreen extends Screen {
    public static final KeyMapping OPEN=new KeyMapping("key."+TheOldestHouse.MOD_ID+".vignette_panel",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_F6,CompanionKeyClient.CATEGORY);
    private static final int COLUMNS=3,ROW=22,TOP=58,BOTTOM=34;

    private record Entry(String id,String name,String kind,boolean ready){}
    private final List<Entry> all=new ArrayList<>();
    private final List<Button> buttons=new ArrayList<>();
    private EditBox search;
    private int scroll;
    private String filter="";

    private VignettePanelScreen(VignettePanelPayload payload){
        super(Component.literal("Vignettes (testing)"));
        for(int i=0;i<payload.ids().size();i++){var id=payload.ids().get(i);all.add(new Entry(id,name(id),payload.kinds().get(i),payload.ready().get(i)));}
    }

    /** "people_lights" reads as "People lights". */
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
        return all.stream().filter(e->wanted.isEmpty()||e.name().toLowerCase(Locale.ROOT).contains(wanted)||e.id().contains(wanted)).toList();
    }
    private int columnWidth(){return Math.min(150,(width-40)/COLUMNS);}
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
        var list=shown();int cw=columnWidth(),left=(width-cw*COLUMNS)/2,rows=rowsVisible();
        int maxScroll=Math.max(0,(list.size()+COLUMNS-1)/COLUMNS-rows);scroll=Math.max(0,Math.min(scroll,maxScroll));
        for(int i=scroll*COLUMNS;i<list.size()&&i<(scroll+rows)*COLUMNS;i++){
            var e=list.get(i);int slot=i-scroll*COLUMNS;
            var label=Component.literal(e.name()).withStyle(e.ready()?ChatFormatting.WHITE:ChatFormatting.GRAY);
            var b=Button.builder(label,x->go(e)).bounds(left+(slot%COLUMNS)*cw+2,TOP+(slot/COLUMNS)*ROW,cw-4,20)
                .tooltip(Tooltip.create(Component.literal(e.id()+" / "+e.kind()+(e.ready()?"":" / not built yet: the door waits for it")))).build();
            buttons.add(addRenderableWidget(b));
        }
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
        var list=shown();int rows=rowsVisible(),total=(list.size()+COLUMNS-1)/COLUMNS;
        String count=list.size()+" of "+all.size()+(total>rows?"  (scroll for more)":"")+"  /  Enter opens the first match";
        g.drawCenteredString(font,count,width/2,height-BOTTOM+(BOTTOM-26-9)/2-1,0xA0A0A0);
        if(list.isEmpty())g.drawCenteredString(font,"No vignette matches",width/2,TOP+10,0xA0A0A0);
    }

    @Override public boolean isPauseScreen(){return false;}
}
