package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.network.LowryRationPayload;
import io.github.knaitoe.theoldesthouse.network.LowryRationSetPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.4.788, Until Evening, the camp (labyrinth.LowryRation): the morning's ration, set by the reader at the camp's box. A sheet like the
 * count's: a row for each of the six living and each reader, with how they are and their share between a minus and a plus; what is in the
 * box and what is set out, which cannot go over it. "Set it out" sends the shares; "Not now" and Escape close it, and the box opens the
 * panel again until somebody sets it, or Odile does. 0.4.826: with more to feed than the window has room for, the wheel goes down the sheet.
 */
public final class LowryRationScreen extends Screen {
    private static final int W=240,PAPER=0xffece6d2,PENCIL=0xff3a3a40,FAINT=0xff7a7468;
    private final LowryRationPayload panel;private final int[] shares;private int px,first;private ScreenLayouts.Ration sheet;

    public LowryRationScreen(LowryRationPayload panel){super(Component.literal("The morning's share"));this.panel=panel;this.shares=panel.shares().clone();}
    public static void accept(LowryRationPayload panel){Minecraft.getInstance().setScreen(new LowryRationScreen(panel));}
    private int set(){int n=0;for(int s:shares)n+=s;return n;}

    @Override protected void init(){
        sheet=ScreenLayouts.ration(height,shares.length);px=width/2-W/2;first=Math.min(first,shares.length-sheet.shown());
        for(int i=0;i<sheet.shown();i++){
            final int row=first+i;int y=sheet.rowAt(i),tall=sheet.row()-2;
            addRenderableWidget(Button.builder(Component.literal("-"),b->{if(shares[row]>0)shares[row]--;}).bounds(px+W-62,y,14,tall).build());
            addRenderableWidget(Button.builder(Component.literal("+"),b->{if(set()<panel.box())shares[row]++;}).bounds(px+W-24,y,14,tall).build());
        }
        int y=sheet.buttons();
        addRenderableWidget(Button.builder(Component.literal("Set it out"),b->{PacketDistributor.sendToServer(new LowryRationSetPayload(panel.day(),panel.ids().clone(),shares.clone()));onClose();}).bounds(px+10,y,100,18).build());
        addRenderableWidget(Button.builder(Component.literal("Not now"),b->onClose()).bounds(px+W-80,y,70,18).build());
    }
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double scrollX,double scrollY){
        int to=Mth.clamp(first-Mth.sign(scrollY),0,shares.length-sheet.shown());if(to==first)return super.mouseScrolled(mouseX,mouseY,scrollX,scrollY);
        first=to;rebuildWidgets();return true;
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float partial){
        super.renderBackground(g,mouseX,mouseY,partial);
        int py=sheet.top(),h=sheet.tall();g.fill(px,py,px+W,py+h,0xff5a3e26);g.fill(px+2,py+2,px+W-2,py+h-2,PAPER);
        // How far down the sheet these rows are, when they are not all of it.
        int shown=sheet.shown(),rest=shares.length-shown;if(rest<=0)return;
        int tall=shown*sheet.row()-2,part=tall*shown/shares.length,at=sheet.rowAt(0)+(tall-part)*first/rest;
        g.fill(px+W-6,sheet.rowAt(0),px+W-4,sheet.rowAt(0)+tall,0x30000000);g.fill(px+W-6,at,px+W-4,at+part,FAINT);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        super.render(g,mouseX,mouseY,partial);
        g.drawString(font,"The morning's share.",px+10,sheet.top()+10,PENCIL,false);
        for(int i=first;i<first+sheet.shown();i++){
            int y=sheet.rowAt(i-first)+(sheet.row()-10)/2;
            g.drawString(font,i<panel.names().size()?panel.names().get(i):"",px+10,y,PENCIL,false);
            g.drawString(font,i<panel.words().size()?panel.words().get(i):"",px+104,y,FAINT,false);
            var n=Integer.toString(shares[i]);g.drawString(font,n,px+W-36-font.width(n)/2,y,PENCIL,false);
        }
        g.drawString(font,"In the box: "+panel.box()+". Set out: "+set()+".",px+10,sheet.count(),PENCIL,false);
    }
}
