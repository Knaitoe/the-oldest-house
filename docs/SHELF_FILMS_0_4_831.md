# Six films to put on (0.4.831)

Night Owl Video has thirty-six films on its shelves ([the shop](WORK_PRINT_0_4_203.md)), and until now not one of them could be seen.
Six of the cases still have their tapes in them. The owner asked for them on December 24: a handful of horror parodies told with the game's own
people and animals, in the manner of *Teeth of Summer* at the drive-in on the lake ([Movie Night](MOVIE_NIGHT_0_4_102.md)). Of any real film
there is no more in them than a nod.

## Watching one

- A hand on one of the six takes it down from its shelf, one of each at a time. A hand on any other case reads it, as before, and finds it empty.
- With the case in the hand, a use of either deck, the cart or the set puts the tape in. The case stays with the reader. Everybody in the shop
  sees and hears the same moment of it, and whoever comes in later comes in the middle.
- The four chairs stand a step nearer to the set, and one can sit down with the case still in the hand. Whoever looks at the glass from a chair
  leans in: the view narrows until the captions can be read, and the hand and the crosshair keep out of the picture. Looking away ends it.
- An empty hand takes the tape out again. Another case changes the film. At its end the set goes back to its snow.
- The story goes first. Its own tape, and any copy of it, puts a film from the shelf out for everybody, and while one of those runs the deck takes
  nothing else. No count begins with any of the six, and what the shop's snow does it does not do behind a film.
- The case can be carried home. A television cut there at a stonecutter from the story's pieces plays it for whoever is near, and is dark again
  afterward.

## The six

| Case | Seconds | What is in it |
| --- | --- | --- |
| *The Mining*, "All mine and no craft." | 56 | A family has a big hotel to itself for the winter. The boy rides his minecart over boards and carpet, two girls at the end of the hall would like to trade, and somebody has stopped crafting. |
| *A Nightmare on Oak Street*, "Whatever you do, do not stay up." | 52 | One night without sleep, two, three. What comes for those who stay up has claws, and the bed will not have her while it is near. |
| *Him*, "He is down there with the pipes." | 42 | A paper boat goes down a drain in the rain. Whoever lives there would like to give it back. |
| *The Chickens*, "There was one on the fence. Then there were four." | 52 | Nobody knows what the chickens want. |
| *Nosferender*, "A symphony of blocks. Do not look at him." | 61 | Silent, with title cards, on an old print. A guest at the castle has been told where not to look. |
| *A Quiet Cave*, "Stay on the wool." | 52 | A family on a strip of white wool, a chicken that has not been told, and something under the floor with very good ears. |

*The Mining*, *Him* and *A Quiet Cave* are on the lit stand by the door. The four posters, which had been for nothing, are for *The Chickens*,
*Nosferender*, *A Nightmare on Oak Street* and *The Mining*, and a hand on one reads it.

## How they are made

`ShelfFilm` writes each film down: its shots and how long they are, what is said in them, and what is heard. The server plays the sounds by it
(`ShelfFilms`) and tells whoever is near which film is on and since when. The pictures are shot on each reader's own game (`client/film`) by a
small camera that is all arithmetic: the game's own models, blocks and pictures, lit and drawn into 160 by 128 pixels, one picture for every
tick, on a thread beside the game's. A picture takes one to three thousandths of a second. Nothing of the game's art is stored in the mod, and with
another resource pack the actors come in its clothes. The game's *Distortion Effects* setting quiets the flicker of the old print, and *FOV
Effects* the lean toward the glass.

Nothing about a film that is playing is saved. A set that was left playing when a world was closed goes dark within a few seconds of the ground
round it coming in again.

The television is larger for them, in every world: its front is nineteen pixels by seventeen, and the glass fifteen by twelve. A shop that was
furnished by 0.4.830 has its chairs drawn up as soon as nobody is in the back room (`WorkPrintShop.drawUp`).

**One more film** needs a constant in `ShelfFilm`, a class beside the others in `client/film` named in `Films.of`, and, in
`tools/work_print_cases.py`, a title of the same key with its cover, its place on a shelf and its name in `IN_HAND`. The item, its name and its
picture follow from those.

## Tests

`ShelfFilmTests` (literary): each film is written whole, with every line up long enough to be read and every sound inside it; its case is on a
shelf and can be taken, one of each; it plays for everybody in the shop and for whoever comes later, from the same moment; it runs to its end with
every sound once; one sits down with the case in the hand; the story's tape and a copy of it go first; no snow behind it; nothing plays on in an
empty shop or after a stop; and a set at home plays them, is dark afterward and does not stay lit. `WorkPrintTests` adds the posters and the
chairs of an earlier shop.

The client's font check on GitHub also shoots every sixth picture of all six (`FilmCheck`) and fails on one of the wrong size, on more than a
second of nothing, and on any picture of the game's that is missing.
