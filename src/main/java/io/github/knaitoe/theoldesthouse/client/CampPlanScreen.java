package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.CampGamesRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.CampPlanItem.Plan;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): a plan out of the camp's crafts binder, held up to read: the thing it makes drawn at the top, what goes where at
 * a crafting table under it, and what somebody wrote beside it. What goes where is read from the game's own recipe, so it is right whatever a
 * world has changed.
 */
public final class CampPlanScreen extends Screen {
    /** The sheet, in the interface's own pixels, and where the first of the nine squares is on it. */
    public static final int W=196,H=214,GRID_X=30,GRID_Y=98,CELL=20,MADE_X=134,MADE_Y=118;
    private static final int PENCIL=0xFF35353B,FAINT=0xFF7A7468;
    private final Plan plan;private final List<Ingredient> squares=new ArrayList<>();private ItemStack made=ItemStack.EMPTY;private int age;
    public CampPlanScreen(Plan plan){super(Component.translatable("item."+TheOldestHouse.MOD_ID+(plan==Plan.ARCHERY?".archery_plan":".table_tennis_plan")));this.plan=plan;}
    public static void open(Plan plan){Minecraft.getInstance().setScreen(new CampPlanScreen(plan));}
    /** The sheet a reader has just taken down (CampGames). */
    public static void open(int plan){if(plan>=0&&plan<Plan.values().length)open(Plan.values()[plan]);}
    private int x(){return (width-W)/2;}
    private int y(){return Math.max(4,(height-H)/2);}
    @Override protected void init(){
        squares.clear();for(int i=0;i<9;i++)squares.add(Ingredient.EMPTY);made=ItemStack.EMPTY;
        var l=Minecraft.getInstance().level;if(l==null)return;
        l.getRecipeManager().byKey(CampGamesRegistry.recipe(plan)).ifPresent(r->{
            if(!(r.value() instanceof CraftingRecipe c))return;made=c.getResultItem(l.registryAccess());
            int wide=c instanceof ShapedRecipe s?s.getWidth():3;var in=c.getIngredients();
            for(int i=0;i<in.size()&&i/wide<3;i++)squares.set(i/wide*3+i%wide,in.get(i));
        });
    }
    /** What stands in a square just now: one that takes several kinds of thing shows them by turns. */
    public ItemStack shown(int square){var of=squares.get(square).getItems();return of.length==0?ItemStack.EMPTY:of[age/24%of.length];}
    public ItemStack made(){return made;}
    @Override public void tick(){age++;}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        super.renderBackground(g,mx,my,partial);
        g.blit(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/gui/camp_plan_"+(plan==Plan.ARCHERY?"archery":"table_tennis")+".png"),x(),y(),0,0,W,H,256,256);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        super.render(g,mx,my,partial);int x=x(),y=y();ItemStack over=ItemStack.EMPTY;
        g.drawString(font,getTitle(),x+W/2-font.width(getTitle())/2,y+10,PENCIL,false);
        for(int i=0;i<9;i++){var s=shown(i);if(s.isEmpty())continue;int cx=x+GRID_X+i%3*CELL+2,cy=y+GRID_Y+i/3*CELL+2;g.renderItem(s,cx,cy);if(in(mx,my,cx,cy))over=s;}
        if(!made.isEmpty()){g.renderItem(made,x+MADE_X+2,y+MADE_Y+2);if(in(mx,my,x+MADE_X+2,y+MADE_Y+2))over=made;}
        int line=y+GRID_Y+3*CELL+8;for(var part:font.split(Component.translatable("gui."+TheOldestHouse.MOD_ID+(plan==Plan.ARCHERY?".archery_plan":".table_tennis_plan")),W-32)){g.drawString(font,part,x+16,line,FAINT,false);line+=10;}
        if(!over.isEmpty())g.renderTooltip(font,over,mx,my);
    }
    private static boolean in(int mx,int my,int x,int y){return mx>=x-1&&my>=y-1&&mx<x+17&&my<y+17;}
}
