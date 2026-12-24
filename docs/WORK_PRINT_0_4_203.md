# Work print (0.4.203)

The cursed film, approved by the owner on 30 October (`docs/CURSED_FILM_PROPOSAL.md`) with three notes: the costume is found in
the shop, the ghost girl is an Easter egg and no more, and there is both a way to succeed and a way to fail. Slot 129,
`work_print`, literary, multi-visit, indoors. Witness: "Work print", a survival story; the pool grows to 58 sources and the
quota to 44.

## The place

Night Owl Video, a rental shop on a closed street after hours (`WorkPrintShop`). The reader comes in by its front door: carpet
tiles, tape shelves down both walls and two runs back to back, a lit box over each wall's shelves (CULT and NEW), the returns bin
under its slot by the door, four posters for films that can be put on here (0.4.831), and the counter across the back with the till, the rental card (the source), the phone and the
returns ledger (the account) on it. The film's monster stands on a tailor's form at the end of the counter, as tall as whoever
wore it.

Behind the counter is the back room: a TV cart with two decks, one over the other, the CRT on top showing snow, four folding
chairs before it that can be sat on, a box of three blank tapes, and the shop's stock on steel racks. Off it, the sound booth (foam walls, the mixing desk with the sound log, a microphone)
and the edit bay (pegboard, the flatbed with its work print, the splicer, two light tables, the rack of cans, the continuity
photographs, the script and the call sheet). Through the edit bay is the set: a studio with a black ceiling and the film's
hallway built of papered flats, its bulb hanging over a chalk mark, the House's camera on a tripod at the near end, pointed
down it. The way on is the crew's door in the set's far wall.

One `work_print_fitting` block draws every fitting (33 kinds, 528 states), on seven materials; the art, the film and the
costume's sheet are drawn by `tools/draw_work_print_art.py` (84 textures, 116 models and states), and nine wordless cues are
made by `tools/generate_work_print_audio.py`. Both run with `--check` in CI.

The fittings and the rooms were redrawn in 0.4.830 (`tools/work_print_room.py`), sixteen pixels to a block like everything round
them: most had been plain boxes of one speckled color. The edit bay and the booth have their own walls right to their ends, the
two middle racks stand back to back on a frame of their own instead of a piece of wall, every door has a floor under it, and no
two cells of the counter or of a rack need look alike.

The suit, the form under it and the camera are nearly two blocks tall since 0.4.830 (`tools/work_print_figures.py`). Each is drawn
whole by the cell it stands in, and the cell over that one belongs to it (`WorkPrintBlock.upper`): nothing is drawn there, a hand on
it is a hand on the thing, and the House's camera looks out of it without seeing itself. A shop built before gets the cell the next
time somebody is there (`WorkPrintShop.standUp`).

## The films on the shelves (0.4.830)

Every case on the shelves is a film with a name, thirty-six of them, none of which exists: *The Mining* ("All mine and no
craft."), *Him* ("He is down there with the pipes."), *A Quiet Cave* ("Stay on the wool."), *Bedrock Motel*, *Frankengolem*,
*Cat Sematary*. The covers had been squares of any color. Each is five by seven pixels, one thing that can be made out from across
the shop, and stands on the boards as a case of its own with a few more behind it. The new ones are down one wall and at the ends
of the middle racks, the odd ones down the other, and what everybody has seen is in the middle.

A hand on a case reads it: its name, its line, and whether there is a tape in it. In six of them there is since 0.4.831, and they can be
watched in the back room or at home ([the six films](SHELF_FILMS_0_4_831.md)). Which film stands where is one table,
`the_oldest_house/video_cases.json`, written by the tool that lays the cases on the shelves (`tools/work_print_cases.py`) and read
by the game (`VideoCases`), so that what is read is what is drawn there.

The boxes over the shelves are what the covers are seen by; after hours only the lamp over the counter is on.

A shop that stands in a world already is furnished anew when a reader comes into it and nobody else is there
(`WorkPrintShop.renew`). Its doors and the way on stay as they are.

## The film

*Hallstand* is original: the call sheet says Day 19 of 18; the script's last scene, 88, in which the figure on its mark turns
round to face the camera, was never shot, because the actor in the suit would not do the turn. The tape in the returns bin has
no label and no box. Played on the cart's first deck it runs ninety seconds on that reader's screen only (`WorkPrintClient`
composes it frame by frame from the atlas and runs it through a tired tape). Nobody else in the room sees it play. A reader who
looks away from the screen for more than a fifth of it has not watched it.

Watched through, the shop's phone rings. There is no voice, only a count: seven. The count runs on House days (the Overworld's
days, `HouseCalendar`). On each new day the phone rings when the reader comes back in.

From the second viewing on, the House has been filming them. Once in each ordinary hall they stay in for ten seconds, it takes
a frame of them from behind (`HouseLens.fromBehind`, a server-side ray-cast camera through the real blocks). Those frames
replace shots in their own film: a room at the second viewing, the hall at the third, and from the fifth the figure in the
corridor is them.

## Succeeding

Either stops the count, readies the account and makes the costume the reader's own (NOT FOR HIRE crossed out, their name
under it).

- **Pass it on** (`passed_it_on`). A blank in the second deck and the tape in the first dub a copy. Another reader who plays the
  copy and watches it through takes the count on; it is theirs from that moment. Alone, a reader may carry their copy out into
  the Overworld and give it to a villager, who stands and watches nothing. Seven House days later the villager is gone from its
  bed and the tape lies there. A count passed while its reader is offline is waiting for them when they come back.
- **Finish the film** (`finished_the_film`). Wearing the costume, on the mark under the bulb, back to the camera and still for
  three seconds, then turned round to face it: the tripod's camera films the turn. Another reader can lift the House's camera off
  the tripod and film it instead, and both are named in the credits. The exposed reel (Scene 88) is spliced into the work print
  at the splicer, and the whole film is run once on the flatbed, watched through to the end of 88.

## Failing

The count runs out. The next time the reader is in one of the House's ordinary halls, the film takes them: the grain and
tracking lines come over their sight and they come to at the far end of the set's hallway, under the bulb. They walk out of it.
After that the film follows them, privately and harmlessly, until they come back and stop it properly: now and then a frame of
their own footage flashes over their sight, the grain comes back, or a phone rings somewhere near them. The account remembers
it.

## The rest

- **The costume's gift.** While its wearer stands still for two seconds, nothing that hunts by sight takes them for prey (the
  carcass ridge's killer is the first to honor it; `WorkPrint.unseen`).
- **The stained tape.** After the second viewing, once, there is a second tape in the returns bin with nothing on it but a
  ring-shaped water stain. Watched, it is snow, and once a well in a clearing. That is the Easter egg; it changes nothing.
- **Handprints.** A reader who has heard the last call and stays watching the snow sees hands pressed to the inside of the
  glass.
- **The dealer.** While a reader's count runs, the shop is dealt to them far more often (three times the begun weight).

## Multiplayer

The shop is one for a party of up to four; a fifth goes to a shop of their own. (That is so since 0.4.830. Until then the House's
door gave each of them their own, whatever this page said.) Each reader's count, footage, viewings and phone calls are their own;
one screen plays one viewing at a time. Two readers can finish one film together (one in the suit, one on the camera), and a copy
passed between two readers is the only way for the count to leave one of them without a villager.

What stands in the shop follows from whoever is in it (`WorkPrint.settle`, once a second):

- *The suit.* The mannequin is dressed again, unseen, for as long as somebody there has no suit of their own. There had been one
  suit for everybody, and a lost one was the last.
- *The camera* is the shop's. It is back on its tripod when a friend has gone off with it and nobody is looking.
- *The decks.* A friend's tape that has run out leaves the blank beside it where it is. Whoever leaves the game in the middle of a
  tape has tape and blank with them when they come back, and no tape goes on playing in the next world opened.
- *The phone* rings for each of those whose day it is, and goes on until all of them have picked up. Whoever it is not ringing for
  is told so. After a tape it goes on ringing as well; it had been heard once.
- *The film two of them made* is seen by both when it is spliced and run, and signed for by both: the ledger says who was in the suit
  and who had the camera.

## Literature

The rental card is printed by the shop with the reader's own name on the borrower's line; on its back, in the shop's biro,
"Do not watch it in the shop", and under that, in another hand, "Too late". The film's papers (the call sheet, the script's
blue pages, the continuity photographs, the cans, the sound log) are original. The account is the shop's returns ledger,
written from the reader's record (how many times they watched, which papers they read, whether the count ran out, how they
stopped it, who held the camera or took the copy), with a note from W. Darrow, who wore the suit, folded into it in a careful
old hand. The Witness line, the co-op lines, the miniature note and the House of Leaves place name ("the video shop") follow.
House writing never names the reader's gender, a color of theirs or an age.

## Tests

`WorkPrintTests` (literary): the shop is a literary survival source and the card has the reader's own name; the tape watched
through starts the seven-day count, the phone rings and is answered with the count, and the dealer brings the shop back; a copy
dubbed on the two decks and watched by another reader passes the count on and gives the dubber the costume; the turn shot on the
set in the costume and spliced into the work print finishes the film, and the ledger resolves it; a count run out in an ordinary
hall takes the reader onto the set. 0.4.830 adds friends in one shop: the suit, the camera, the decks, the phone, the film two of
them made, and what a stop of the server left behind; that the suit and the camera answer a hand on their upper halves and are
not put back while those are seen; that each room has its own walls; that a hand on a case reads the film drawn there, every film is
on a shelf and every shelf has light to read it by; that four can sit down before the set; and that an older shop is furnished anew,
though never round somebody who stands in it. The architecture case holds the shop's carpet, the card, the CRT and the mark, and exports
the shop under its ceiling.
