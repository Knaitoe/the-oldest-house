package io.github.knaitoe.theoldesthouse.client.film;

import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;

/** 0.4.831: the films that can be shot. */
public final class Films {
    private Films(){}
    public static Film of(ShelfFilm reel){return switch(reel){case MINING->new TheMining();case OAK_STREET->new OakStreet();case HIM->new Him();case CHICKENS->new Chickens();case NOSFERENDER->new Nosferender();case QUIET->new QuietCave();default->new TheMining();};}
}
