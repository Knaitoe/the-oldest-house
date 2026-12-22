package io.github.knaitoe.theoldesthouse.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 0.4.826: a picture made of many small fills, sent to the screen as one drawing. By itself each fill is a drawing of its own: a screen
 * of static was some twenty thousand of them a frame, and a worn journal, open, some two thousand.
 */
public final class Cells {
    private static boolean open;
    private Cells(){}
    /** Everything {@code squares} fills, in one drawing. Words may stand among the squares; textures (blit) are drawn at once, under them. */
    @SuppressWarnings("deprecation") public static void draw(GuiGraphics g,Runnable squares){
        // Within another picture's squares, these are part of it.
        if(open){squares.run();return;}
        open=true;
        try{g.drawManaged(squares);}finally{open=false;}
    }
}
