# Camp Blood's cabins (0.4.828)

The owner, with a picture of a cabin: "With the camp - do you see how much unused space the architecture has? There should be bunk beds
and more camp paraphernalia."

Each of the six cabins is fifteen blocks by thirteen inside. Each held two cots, two footlockers, two dressers and a pair of boots, and
the rest was floor. The mess hall was a table between two benches. Between the cabins there was grass.

Now the camp sleeps the children its letters speak of: 38 two-tier bunks and three counselors' cots, 51 trunks, and in the middle of every
floor something that cabin was doing when the session was closed. It is still the story of the third session: every paper, door and carved
plank is where it was, and nobody new is in it.

## The cabins

| | Name | Whose, and what for |
|---|---|---|
| One | Owls | Dana's. The wood stove, the long table with J.'s paper on it, a ping-pong table, the chore wheel. |
| Two | Otters | The waterfront's. One canoe keel up on its horses to be painted, another hung from the timbers, vests, paddles, the buddy board with one tag that has not been turned back. |
| Three | Pines | Pat's, on inspection day. Army blankets, every lid down, slickers and boots in a row. The journal lies on the floor beside the bunk it was written under, the only one whose blanket is not tucked in. |
| Four | Foxes | Crafts. Two stained tables, four easels, a wall of supplies, the stove still lit. On the end wall everybody's hand in paint, and one grown hand with a line across the palm. |
| Five | Moths | Ray's, for whoever is homesick. A lending library, jars and stones from the lake, cocoa, a small radio. |
| Six | Wolves | Packed. Mattresses rolled, benches up on the table, fifteen bags in two lines for the bus. There are sixteen beds, and one is still made. Its banner was never finished. |

Dana, Pat and Ray each have a corner with a cot, a lamp and a blanket hung across it. Every cabin has its banner on the wall that faces
the door, timbers under the ceiling, cubbies, pegs and a bench for boots.

**The mess hall** has its kitchen: a range, counters, a sink, bread sliced for sixty, letters tied for the post. The photographs by the
door show the whole camp in its rows, one for every session.

**Outside:** sand trodden to every door, chairs and shoes on the porches, a lantern over each, a wash trough, an archery range, two more
canoes, a picnic table, a clothesline, a ring of ironstone round the fire, and by the road's end the latrine that Molly's letter names.
Three boards of its back wall have been pushed out from the inside.

## What a reader can do

- **Bunks.** The ladder goes up to the upper tier, where there is room to stand. A hand on the lower tier and the reader is down on the
  floor and can crawl in under it, where he does not see them; the rules are the camp cots' own (`CampBedCrawl`).
- **Trunks** open. One in each cabin holds the letter home, the rest whatever its owner thought worth a trunk.
- Lamps, stoves, the latrine's doors, the taps and the small radio go on and off. The wheel turns, the tags turn, and the guitar has four
  strings left.
- **The table tennis and the archery range** are games for two since 0.4.829 ([their page](CAMP_GAMES_0_4_829.md)).
- Benches, stools and chairs are seats. Nearly everything else has a line for an empty hand.

All of it stands in the one camp its readers share, up to six. The letters and the journals are each reader's own.

## What he does about it

R. Hale keeps the last day still. Whatever stands open, lit or running in a cabin he walks through he goes to and puts right with his own
hand. A lid left up holds him for a moment.

- **The radio and a running tap** he hears from farther off (48 and 24 blocks) and leaves his rounds for, once for each reader, as with
  the mess hall's bell.
- **A shut cabin door** holds him while he lifts the latch. It had stopped him for good.
- **His rounds take in all six cabins.** A row was given the time of one period, 45 seconds, and in that time he saw the first cabin and
  part of the way to the second. Nobody in Cabins Three and Six ever had him at the door. The two periods that take him down a row last
  90 seconds now.
- **An upper bunk is within his reach.** It would have been the one safe place in the camp.

The posted schedule had also lost its last line off the foot of the page. It shows all six periods.

## The buildings

- The roofs showed squares of gable board in their slopes. Each is one material from eaves to ridge. The cabin at the end of the world has
  the same roof and the same mend.
- Raw, muddy timber stood round every window. The walls run up to a painted casing now, inside and out.
- The posts in the walls run up to the ceiling. Half a block had been missing over each, and showed the night.
- No porch had ever had its lantern: the rule that keeps doorways clear refused it each time.
- Moss lay about in single squares like doormats. It grows in patches, out in the woods, and nothing grows on trodden ground. Costume
  Night, Movie Night, Holy Rabbit and the great tree in Borrasca had the same squares.

## What nothing may stand on

For whoever changes a cabin next. `CampCabinTests` asks for all of it.

- Two ways round whatever is in the middle of the floor, for a reader with him behind them.
- The cells he inspects each cabin from (`CampSession.PERIODS`).
- An open side to every bunk, for getting under it, and the foot of every ladder.
- The carved planks, the notice, the first-aid box, and J.'s paper at (-20, 1, -23).

## How it is made

- `CampCabins` lays it out, after the older pieces and before the general passes. `CampFittingBlock` is one block with 59 kinds, six looks
  to a kind and one switch (open, lit, running). `CampThings` is what a hand does with them and what he does about it.
- `tools/draw_camp_fittings.py` draws the gear, `tools/draw_camp_boards.py` the cabins' walls and floors, sixteen pixels to a block as the
  game's own are. `tools/generate_camp_audio.py` makes the radio's tune.
- Tests: the eight of `CampCabinTests`, and `SlasherTests#aReaderOnAnUpperBunkIsStillWithinTheSlashersReach`.

## Worlds that already have a camp

They keep the one they have; the mod ships new builds only. His longer rounds, his way with doors, the schedule's page and the redrawn
wall and floor boards reach old camps too.
