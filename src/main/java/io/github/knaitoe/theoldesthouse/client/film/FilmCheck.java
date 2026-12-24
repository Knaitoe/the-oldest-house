package io.github.knaitoe.theoldesthouse.client.film;

import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;

/** 0.4.831: every film from the shop's shelves drawn from beginning to end in a real client (WritingFontSmoke): nothing in it breaks, every picture it is made of is there, and nowhere does it show nothing. */
public final class FilmCheck {
    private FilmCheck(){}
    private static final int EVERY=6;
    /** How many of their pictures were drawn. */
    public static int verify(){
        int drawn=0;
        for(var reel:ShelfFilm.values()){
            var film=Films.of(reel);int empty=0;
            for(int t=0;t<reel.length();t+=EVERY,drawn++){
                var rgb=film.frame(t);if(rgb.length!=Film.W*Film.H)throw new IllegalStateException(reel.key+" is "+rgb.length+" pixels at "+t);
                int dark=255,light=0;for(int c:rgb){int l=Tex.lum(c);dark=Math.min(dark,l);light=Math.max(light,l);}
                // A cut to black is over within a second.
                empty=light-dark<30?empty+1:0;if(empty*EVERY>20&&t<reel.length()-20)throw new IllegalStateException(reel.key+" shows nothing at "+t);
            }
        }
        if(!Tex.MISSED.isEmpty())throw new IllegalStateException("The films want pictures the game does not have: "+Tex.MISSED);
        return drawn;
    }
}
