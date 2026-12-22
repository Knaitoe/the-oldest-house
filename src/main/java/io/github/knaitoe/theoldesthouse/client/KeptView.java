package io.github.knaitoe.theoldesthouse.client;

/**
 * The reader's own choice of camera and of interface (F1), kept while a scene holds their view and given back after it. {@code C} is
 * the game's kind of camera; only plain values are looked at here, so that it can be checked outside the game.
 * 0.4.826: each is kept only by what holds it. The labyrinth holds the camera and no more, so F1 pressed in there stands when the reader
 * is out again; it used to be undone.
 */
public final class KeptView<C> {
    /** Which camera the reader looks through, and whether their interface is hidden. */
    public record View<C>(C camera,boolean hidden){}
    private C camera;
    private Boolean hidden;

    /** The view as it should be now: {@code held}, through the scene's own camera; {@code cloth}, something over the reader's eyes, which
     * is drawn as part of the interface and so has to have it shown. */
    public View<C> next(boolean held,boolean cloth,C scene,View<C> now){
        var looks=now.camera();boolean hides=now.hidden();
        if(held||cloth){if(camera==null)camera=looks;looks=scene;}else if(camera!=null){looks=camera;camera=null;}
        if(cloth){if(hidden==null)hidden=hides;hides=false;}else if(hidden!=null){hides=hidden;hidden=null;}
        return new View<>(looks,hides);
    }
}
