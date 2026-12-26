package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseConfig;

/**
 * 0.4.473, the owner: "slow dialogue a bit across vignettes, please", and "if you could make a universal handler and then make it
 * configurable via config or settings that would be incredible".
 *
 * <p>How long words stay up is decided here, and nowhere else.
 * <ul>
 * <li><b>A person's line</b> (LiteraryActor.say, drawn as a caption by client.SpeechCaptions) stays up for {@link #ticks}: a
 * moment to find it, and time for each character, never under five seconds and never over twelve at the setting's usual
 * value. The actor takes its own line down when that is over ({@link LiteraryActor#saying}). A scene does not take a line down
 * on a timer of its own: it asks the actor whether it is still saying it.</li>
 * <li><b>A reader's own words</b> over their head (Spoken) stay up as long.</li>
 * <li><b>The action bar</b> (what a reader notices, and a person's line repeated there) stays up for {@link #noticed}: the
 * same, but never under the game's own three seconds (client.mixin.ActionBarWrapMixin).</li>
 * </ul>
 * This is the rule a person's line already had by itself (0.4.398). Before, most scenes cut every line off after three and a
 * half to six seconds however long it was, and the game's action bar gave every line three.
 *
 * <p><b>The setting.</b> {@code readingTimePercent} in the world's settings (HouseConfig; the game's own settings screen for
 * the mod shows it): 100 is the usual time, 150 half as long again, 50 half. It is the world's, so everybody in a world reads
 * at one pace, and a client is sent it with the rest of the world's settings.
 */
public final class Dialogue {
    private Dialogue(){}
    /**
     * At the setting's usual value: the ticks before a reader has found a line; the ticks each character of it takes; the least
     * and the most a person's line stays up; and the least what a reader notices does (the game's own time for the action bar).
     */
    public static final int FIND=40,A_CHARACTER=3,LEAST=100,MOST=240,NOTICED_LEAST=60;
    /** The least anything stays up, whatever the setting. */
    public static final int FLOOR=30;

    /** The setting: how long words stay up, as a percentage of the usual time. */
    public static int percent(){return HouseConfig.setting(HouseConfig.READING_TIME);}
    /** How long a person's line stays up, in ticks, at the world's setting. */
    public static int ticks(String text){return ticks(text,percent());}
    /** How long a person's line stays up, in ticks, at a setting. */
    public static int ticks(String text,int percent){return scaled(Math.min(MOST,Math.max(LEAST,usual(text))),percent);}
    /** How long what a reader notices stays on the action bar, in ticks, at the world's setting. */
    public static int noticed(String text){return noticed(text,percent());}
    public static int noticed(String text,int percent){return scaled(Math.min(MOST,Math.max(NOTICED_LEAST,usual(text))),percent);}

    /** The game's own line for whoever has just sat down on something: how to get up again. */
    private static final String GET_UP="mount.onboard";
    /**
     * 0.4.830: whether a line of the game's own waits until the one that is up has gone. Many a scene says something as a reader sits down in it, and
     * the game's line came a tick later and wrote over it.
     */
    public static boolean waits(String coming,boolean ofTheHouse,int left){return ofTheHouse&&left>20&&GET_UP.equals(coming);}
    /** 0.4.839: and whether it waits until it is true: nobody gets out of the moving car on the deer road, or off Tilly's place while June leads her. */
    public static boolean waits(String coming,net.minecraft.world.entity.@org.jetbrains.annotations.Nullable Entity under){return GET_UP.equals(coming)&&holds(under);}
    private static boolean holds(net.minecraft.world.entity.@org.jetbrains.annotations.Nullable Entity under){return under instanceof DeerRoadSeat seat?seat.moving():under instanceof LiteraryActor who&&who.pellStandIn();}

    /**
     * 0.4.830: how far over the bottom of the screen the line over the hotbar stands. The chat's lines pile up from the lower left corner, and from the
     * third on they were drawn right over it, in a window of ordinary size: whoever was told two things at once could read neither.
     * @param usual where the game has it, over the hearts and the breath
     * @param chat  how high the lines still showing in the chat reach, or nothing where they leave the middle of the screen free
     */
    public static int row(int usual,double chat){return chat<=0?usual:Math.max(usual,(int)Math.ceil(chat)+FOOT);}
    /** How far the line's own foot hangs below where it is counted from: the five lower rows of its letters and the two of the strip behind them. */
    private static final int FOOT=7;

    private static int usual(String text){return FIND+A_CHARACTER*(text==null?0:text.codePointCount(0,text.length()));}
    private static int scaled(int usual,int percent){return Math.max(FLOOR,(int)Math.round(usual*(double)percent/100));}
}
