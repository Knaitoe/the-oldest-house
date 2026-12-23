# Until Evening: the camp (design, December 7)

The owner's notes on Until Evening (docs/UNTIL_EVENING_PROPOSAL.md, built in 0.4.770 to 0.4.778), December 7:

> "I would add more dialogue to each npc in the whitefall vignette. make each npc a character with its own pool of lines for each
> series of days. allow the player to play cards with some of the npcs. show the npcs dying, starving, and being carried - either
> outside or to a back room by other npcs. show the violent retribution when one npc is perceived as stealing from another npc, or
> when one npc refuses to be eaten. make the cannibalism less ambiguous. it wasn't ambiguous in the core story. in the same vein,
> make sure the player realizes it's their responsibility to keep their 'tribe' warm and fed. let the player have more agency -
> attacking npcs, stealing from npcs, or even wondering out into the endless snow outside. venturing far into the snow is an end of
> its own"

> "Also let the player read the books and letter in the Whitefall vignette"

Asked where the line on screen is (the killing shown and the cutting not; all of it; or heard behind a door and the body seen
after), the owner chose **all of it**. Asked how to build it, the owner chose the story's spine with scenes played on screen, and
said:

> "The player party should be simulated. The other parties should be scripted. Cannibalism can be shown, it doesn't just have to
> be implied. As characters grow more desperate. The consent/lack of consent is important too."

## Intent

As built, Until Evening tells its worst things. The dead are gone at dawn, and someone says one line about it. A theft costs three
thuds and a fade. The meat reaches the reader only through what people say. Nothing makes the reader the one their camp depends
on. This design turns the reader's camp into people who get hungry and cold by the hour. What happens to them follows from what
the reader does. Who eats whom, and whether they said yes, is shown on screen, getting worse as the camp gets more desperate. The
other camps play out the same slide on a fixed schedule, in plain view.

What the owner wants a reader to come away having seen and done:

- that each person in the terminal is somebody, with things of their own to say as the days go;
- people starving by stages, dying where they lie, and being carried out to the cut or into a back room by the living;
- people beaten for taking what was not theirs, or for refusing to be eaten;
- people eaten, first by their own leave, then without it, then killed for it;
- that keeping their own camp warm and fed was theirs to do, and what came of how they did it;
- that they could have hit anyone, robbed anyone, or walked out into the snow and kept going.

## Goals

1. **The reader's camp is simulated.** Walt, Odile, Benny, Ro, Mrs. Tran and Daniel each have food, warmth, a temperament and a
   regard for each other and for each reader. What they do comes from that: eat, give, ask, steal, punish, fail, die, carry, cut,
   eat the dead, kill.
2. **The other three camps are scripted.** Their slide happens on set days at set times, and it is shown, not said.
3. **A ladder of consent** in the reader's camp, climbed only as the camp gets desperate: the dead eaten by their own leave; the
   dead eaten without it; the living killed after refusing.
4. **All of it on screen:** dying, carrying, beatings, killings, the cutting, the cooking and the eating.
5. **The reader is the camp's keeper,** told so in words and made so in play. They set the ration and keep the fire, and the camp
   comes to them.
6. **Each named person has their own lines** for each stretch of days, and for how they are and how they stand with the reader.
7. **Cards:** a real game with stakes, with Ro, Lyle and Rudd, and with Ro on the bus in.
8. **Agency:** the reader can hit anyone and kill, rob anyone of what they carry, and walk out into the snow. Walking far enough is
   an ending.
9. **Reading:** Walt's letter, the break room's paperbacks, the passenger list and the camp's count can be read.

## Non-goals

- Simulating the other three camps. They are scripted.
- Changing the board's eight days, the loudspeaker, the bus in, the commitment, the receipt, the one night, or Rudd's candy bar.
- A health bar, or any number on screen. Everything the reader learns about their people, they learn by looking and listening.
- Anything sexual.
- New camps or new people. The cast stays the twenty-five of 0.4.771.

## Anti-goals

These would make it a failure even if it worked:

- **It plays like a management game.** Meters, percentages, a menu of the camp. The count is a paper in Odile's hand, in words.
- **Shock without people.** A killing that comes from nowhere, or by a person whose temperament says they would not. Every scene
  must follow from who these people are and what has been done to them.
- **Consent blurred.** Who said yes, who never said, and who said no must always be plain on screen, and kept for the account.
- **A camp the reader cannot save anyone in.** Feeding and warming the camp must visibly hold off the ladder.
- **A camp the reader can save everyone in.** Walt still dies and is still the plate, and the other camps still go the way they go.
- **The story slipping:** Benny without the plate on day 19, or Rudd's camp not fed.

## Constraints

- NeoForge 1.21.1; the existing Until Evening code (`UntilEvening`, `Lowry*`), its saved `Run`, its per-reader keys and its
  seventeen test classes. What is built stays built unless this design changes it.
- Everyone in Lowry is a `LiteraryActor` drawn by `client.LiteraryRenderers`. New poses go in the same place, beside the
  existing Lowry gestures (`SIT, DOZE, PAD, CARDS, STAND, DRIVE, DOWN, STRIKE`).
- People change, move and vanish only while unwatched, except during a scene, which is played in view on purpose.
- **Multiplayer compatible** (the owner, December 7). Readers who came in together are one camp: one shared simulation, scenes seen
  by all at once, regard kept for each reader apart. See "More than one reader".
- Protocol bumps for new messages and new block states, as usual.
- House writing style: American spelling, plain words, they/them for the reader, never say how the reader feels.
- Every new behavior has a gametest. The simulation's arithmetic is plain code testable outside the game, as `client.TetherHands`.

## Approaches

1. **The story's spine with a scene player (chosen).** The eight days and the story's fixed beats stay. People act scenes out on
   screen, set off by what has happened. The reader's camp is simulated and the other camps are scripted. This keeps the
   seventeen test classes and the story's shape, and every scene can be tested.
2. **Everyone simulated.** Every person runs on their own state. It would be freer, but it cannot promise the story's beats
   (Walt as the plate, Rudd's camp rising), is hard to test and more likely to produce odd moments.
3. **A second, harsher stay** dealt after the first. It doubles what has to be kept up, and leaves the first stay as it is.

The owner chose 1, with the reader's camp simulated and the other camps scripted.

## The reader's camp, simulated

### What each person has

- **Food,** 0 to 20, as `Run.need` is now. It now falls through the day as well as at dawn, a quarter of the day's fall each
  quarter of the day, so the reader sees people get hungrier. It rises by eating.
- **Warmth,** 0 to 20. It is full until the power goes (the night after day 14). After that it falls with the cold away from a
  lit fire, and rises within a few blocks of a lit fire.
- **How they are,** from the lower of food and warmth:

  | State | From the lower of the two |
  | --- | --- |
  | well | above 12 |
  | hungry, or cold | 7 to 12 |
  | weak | 3 to 6 |
  | failing | 1 to 2 |
  | dying | 0 |

  Each state is shown. Hungry: thinner, and they ask. Weak: thinner still, slow, lying across the chairs. Failing: shivering,
  breath that hangs in the cold, not getting up. Dying: their last words, then still.

  The thin paintings follow how they are, not the day. A fed camp on day 17 looks better than a starved one on day 10.
- **A temperament,** fixed. It says what they will and will not do, and when:

  | Who | Temperament |
  | --- | --- |
  | **Walt** | Sick, and dying whatever is done. Gives what he has to the boy. Gives his leave on day 17. Never eats anyone, and never strikes anyone. |
  | **Odile** | Gives her own share away first, then her warmth: her coat, her place by the fire. Never kills, and eats the dead only by their leave. Objects aloud when there was none. |
  | **Benny** | Practical, and goes along. Let in at the staff door from day 10, fed there. The first in the camp to say what the dead are for, and the first to cut. Always lives to day 19 and brings the plate. |
  | **Ro** | Hard, and says what the camp will not. Steals when hungry and is good at not being seen. Cheats at cards when desperate. Will hold someone down. |
  | **Mrs. Tran** | Everything for Daniel. Steals for him, and fights anyone who takes from him. Will kill for him, and for no other reason. Eats only to keep feeding him. |
  | **Daniel** | A child. Does what his mother does. Asks the reader for food by name. Hides his face when people are hurt. |

- **Regard,** -10 to 10, for each of the others and for each reader. It rises when they are given food, warmth or a stand, and
  falls when they are stolen from, hit, or left to go without. It decides who they turn to, who they suspect, and who they punish.
- **Leave:** none, given, or refused. A person gives or refuses it aloud.

### How desperate the camp is

The camp as a whole is at one of five stages, worked out at each dawn and at midday. The day it is (a floor) and how the camp is
(food in the box, and the food and warmth of the living) together decide the stage. A well-kept camp stays lower longer; a
neglected one climbs early.

| Stage | Earliest | What the camp will do |
| --- | --- | --- |
| **0 Waiting** | day 1 | Share, joke, play cards. A theft is a word. |
| **1 Counting** | day 4 | Watch the box. A theft seen is a shove and shouting. |
| **2 Hungry** | day 7 | Beg, hoard, steal. A theft seen is a beating that leaves the thief down. |
| **3 Starving** | day 10 | Let the dying go. Talk about what the dead are for. Eat the dead who gave leave. |
| **4 Past it** | day 14 | Eat the dead without leave. Settle on a living one, and kill them if they refuse. |

Nothing above a camp's stage happens in it, however hungry one person is. Each act also needs someone in the camp whose
temperament allows it, strong enough to do it (weak or better).

### What the simulation does, and how it is shown

Each act is a scene: a few people moving and posing on screen, with their lines. A reader in sight of it sees it. Unwatched, the
outcome simply happens, and the camp speaks of it afterwards.

- **Eat.** At the meal times, from their share, the item in hand.
- **Give.** Odile and Mrs. Tran set their own share on Daniel's chair; Odile puts her coat over Walt.
- **Ask.** A hungry person comes to the reader and asks: for food, for the fire, for a coat for the boy.
- **Steal.** From stage 2, a hungry person takes from the box or from a lap when they think nobody in the camp sees them (by the
  same seeing rule as now).
- **Punish.** A theft seen by someone in the camp sets off a scene by the stage:
  - stage 1: a shove, and the thief named aloud;
  - stage 2: a beating, two or three on one, leaving the thief down and hurt (food lost) until the next morning;
  - stage 3 and 4: a beating that kills a thief who was already weak.

  The thief's regard falls with everyone who saw.
- **Fail and die.** A dying person says their last words where they are, and is still. The body stays where it fell, among the
  living, until it is carried. Death comes at any hour, not only at dawn.
- **Carry.** Two of the living carry the dead, one at the shoulders and one at the feet:
  - out through the front leaf into the cut, where they set them down and come back without them. This happens below stage 3, for
    anyone who refused leave below stage 4, and always for Daniel;
  - or across the waiting room into the north washroom, the camp's back room. This happens from stage 3 for anyone who gave leave,
    and at stage 4 for anyone. Walt always goes there, whatever the stage (builder's call 2).
- **Use the dead.** In the washroom: the cutter kneels at the body with the box cutter from the ticket office drawer. There is
  blood on the tiles, and the meat is taken off. Then at the camp's bin: the meat on a grate over the fire, the smell, and the
  camp eating it, the item in hand. Some refuse, by temperament. The body stays in the washroom, cut, under a coat, and is taken
  from again on later days. The reader is offered meat by name: "This is Odile."
- **The dead without leave.** From stage 4. Before it, a scene of argument: Odile (or Mrs. Tran, or a reader in the camp) objects
  that the dead never said yes. The cutter answers. It is done anyway, and the regard of those who objected falls toward the cutter.
- **A living one.** From stage 4 only. The camp settles on someone: the most disliked among the failing, or a thief caught that
  day. They are asked:
  - one who gives leave ("Do it. I'm done.") dies quietly, held;
  - one who refuses is held down by two and killed by a third with the slat of a broken chair, in view, and carried to the washroom.

  Nobody settles on Daniel, ever (the owner's answer 1).

### What the reader can do

Everything the reader does reaches the camp's food, warmth, regard or stage:

- feed the camp: the ration, their own share, trades, cards won, things stolen from other camps;
- keep them warm: fuel for the fire, a coat taken from the dead and put on the living;
- **stand in front** of any punishment or killing. The reader takes the blows. The camp stops if its regard for the reader is high
  enough, and otherwise beats the reader down and goes on;
- **join** one: hold the thief or the refuser, or strike;
- **give or refuse** any meat;
- hit, rob or kill anyone (below).

### The keeper

On day 2, as the camps form, Odile gives the reader the count:

> "I can't keep it. I'll give it all to the boy, I know I will. You do it."

The count is a paper (the back of a route map) listing the camp's people with a word for each: fine, hungry, cold, weak, bad. Odile
writes it each dawn while she lives; after that it is in the reader's own hand.

**The ration.** From day 4, each morning, the reader sets the ration: a panel with the living and the box, and the reader sets
down a share on each chair. If no reader has set it by the time the camp wakes fully (a sixth of the day), Odile sets it as she
does now, giving her own away. Without Odile, the hungriest take from the box.

**The fire.** From the night the power goes, the camp's bin burns down: a set amount of fuel a quarter of the day. Its flame
shrinks to embers, then it goes out, and the camp's warmth falls. Fuel is what burns now (slats, paperbacks, maps, coats, journal
pages, the letter), plus the slats of chairs a reader breaks. The people fetch fuel only while they are well. After that it is the
reader's to do.

**Being told.** People come to the reader as they get hungry and cold:
- Daniel by name ("Is there any more?");
- Odile with the count;
- Mrs. Tran for the boy;
- anyone for the fire when it is low.

## The other camps, scripted

Their days are set. Each scene plays at its time in view of any reader who looks, and happens anyway if nobody does.

| Day | What is shown |
| --- | --- |
| **2** | The walker goes down the cut (as now). |
| **4** | At first light, in the open: Gil beaten at Corliss's machine for opening it. Cope strikes; Rudd and Dena watch; Marnie pulls at them. This is the one beating: it moves here from the watch night after day 4, keeping its join and stand (see the builder's calls). |
| **7** | Trade (as now). A Sumner Falls man takes a candy bar from a Gannett lap, is seen, and is beaten by two of Gannett. |
| **10** | Ruth dies in Gannett's corner in the cold before dawn. Ada and one of Gannett's men carry her out through the front leaf into the cut, and come back without her. |
| **14** | Cope breaks in the staff door with a fire extinguisher, in view. Corliss carry their things in. The power goes that night. If Gil dies today, Cope and Dena carry his body through the staff door while Marnie and Lyle try to hold on to it: dead without leave. |
| **17** | Corliss raid Gannett for its books. Ada gives her leave aloud and dies in the afternoon. Her people carry her to their corner and cut her there in the open, and one of them refuses to eat. |
| **The night of 17** | On a watch, the reader sees Cope and Dena come for Gannett. One of Gannett's men refuses, and is killed at his chair. The rest are taken through the staff door one by one. Unwatched, Gannett's chairs are simply empty on day 19. |
| **19** | Rudd comes for Lyle (as now), but Lyle refuses and is dragged, struggling, not walked. The same for Ro if the reader stood. Behind the staff door, once the bay doors open: the grill with meat on it, the stockpot, the coats and shoes, and on the break room table one of Gannett's dead being cut, Dena at it. |

## Agency

### Hitting

Everyone in Lowry can be hit. Nobody has a health bar:

- A blow is a blow. The person cries out, staggers, and answers by temperament: backs away, pleads, hits back, or calls their camp.
- Enough blows put them down. More, while they are down, kill them.
- A weak or failing person goes down sooner and dies sooner.
- A killing by the reader is a death like any other in the camp. The body is carried by the stage, and the account says who killed
  them.
- Hitting someone in another camp brings that camp: Cope beats the reader down.
- Inside Lowry, no number of blows sends the reader back to the House. The commitment holds; today the fourth blow does send them
  back, even after the coach door has shut.

### Robbing

What a person carries can be taken from them: their share, their quarters, their cigarettes, Benny's pad, Walt's letter, a coat.
Shift and use on them, as with a lap share today. It works on anyone, in any camp.

- Taking from someone asleep, or with their back turned, is seen or not by the usual rule.
- Seen, it is a theft, and is punished by the thief's camp's stage (reader's camp) or by the other camp's script (a beating).
- A coat taken from the dead and put on someone living keeps them warm.

### The snow

The cut goes on. Past the bend the reader is in white:

- the ground underfoot is snow, with nothing in it but the reader's own tracks, filling in behind them;
- the terminal's light shows behind them for about a hundred blocks;
- turning back while it shows finds the cut, and the camp: *"Nobody comes back up it."*;
- past that the light is gone and there is no way back;
- the cold closes the view in, the reader slows, and their breath shows;
- at about two hundred and fifty blocks they lie down in the snow.

That is the ending **Walked into the snow**:
- the reader wakes in the hall they came from;
- their food bar is put back;
- the world is one night on, as at the bus out;
- the account says the day they walked out and who was alive in their camp when they went;
- there is no bus and no candy bar.

Past the bend, the snow is walked in place: the reader is kept on a stretch of snow while the distance walked is counted. It
replaces 0.4.770's walked the cut, which sent the reader home a few seconds past the bend.

## Words

Each named person (the thirteen, the driver and the clerk) has their own pool of lines for each stretch of days:

| Stretch | Days |
| --- | --- |
| **Arrival** | the bus in, days 1 and 2 |
| **Counting** | days 4 and 7 |
| **Hunger** | days 10 and 14 |
| **The end** | days 17 and 19 |
| **The road out** | the bus out |

Each person gives a line from their pool when spoken to, in turn and without repeats until the pool is spent.

For the reader's six, each stretch also has lines:
- for how they are (hungry, cold, weak, failing);
- for how they stand with the reader (grateful, wary, afraid);
- for what they have just seen (a death, a beating, a meal, a killing).

The line chosen fits the moment before it fits the turn.

Room talk grows the same way, and on the bus in the six talk among themselves. The bus out gives the survivors lines of their own
(today they repeat day 17's).

**How many:**
- the reader's six: about ten general lines a stretch, plus two or three for each state, standing and event;
- the other named seven: about eight a stretch;
- the crowd keeps its own five a day.

All new and original; nothing from the story.

## Cards

A real game: **In-Between** (acey-deucey).

- Two cards are dealt face up. The reader stakes, or passes, on whether the third falls between them. It is one choice a hand, on a
  screen with the cards drawn.
- **Stakes by the day:** peanut shells on the bus and on days 1 and 2; after that food, quarters, cigarettes, a coat.
- **Ro** plays from the bus on, fair at first. Once he is weak or worse he deals himself a spread. A reader who has watched three
  hands can call it. Called, he laughs at stage 0 and 1, and it comes to blows from stage 2.
- **Lyle** plays on day 7 with the trade, staking what Sumner Falls has, and loses more than he wins.
- **Rudd** plays from day 4 to day 14, lets the reader win small, then asks for a big stake.

## Reading

Each of these is read by using it in hand, in the House's book view:

- **Walt's letter,** to his daughter. What he has written so far: a part for each waking day to 17. Its last part is his leave and
  what he wants her told. The reader can take it from his lap while he dozes (a theft from a person), or he gives it to them on day
  17. The keepsake can be read back in the House. The owner's word overrides 0.4.778's "sealed; it never opens."
- **The paperbacks,** six on the break room shelf and one in each camp, each a few pages:
  - a western;
  - a nurse romance;
  - a spy story;
  - a field guide to birds;
  - a book of crosswords, half done in pen;
  - a book of hymns.

  Each has a name written inside its cover. Burned, they are gone.
- **The passenger list** in the office, with every name on it, the reader's among them. Someone crosses the dead off as they go.
- **The count,** in Odile's hand, then the reader's.

## Endings

| Outcome | How |
| --- | --- |
| **Ate at Lowry** | The plate, Rudd's table, or any meat. The account says whose, and whether they gave leave. |
| **Went out hungry** | Reached the doors having eaten nobody. |
| **Walked into the snow** | Above. |
| **Eaten at Lowry** | The camp killed the reader (the owner's answer 2). |

Kept for the account, beside what is kept now:
- who died and how;
- who carried them, and where;
- who was eaten, and whether by leave, without it, or after refusing;
- whom the reader killed;
- the stands, and the joinings;
- what the reader read;
- the cards.

## More than one reader

The owner, December 7: "Remember to keep it multiplayer compatible." Readers who came through the door together came on the same
bus and are one camp, as in 0.4.778. Everything here works with one reader or several, and with readers joining late, logging out
and coming back.

**The camp.**
- One camp, one simulation, kept with the camp's saved run. Each reader counts as a member of the camp for the box and the ration,
  as now, but readers have no food or warmth in the simulation: their own food bar is their gauge, as now.
- The camp's stage counts what every reader has done: food any of them gave or took, fuel any of them burned.
- Each of the six keeps a regard for each reader apart. One reader can be trusted and another suspected; a camp that settles on
  someone weighs readers' regard the same way it weighs each other's.

**The keeper.**
- Odile gives the count to the reader nearest her on day 2. Every reader in the camp can read the camp's count from it, and any
  reader can pick it up. It is one paper, as Walt's letter is one letter.
- Any reader can set the ration; the first to set it each morning sets it, and the others see the shares on the chairs.
- Any reader can feed the fire, and every reader near it sees it burn down.

**Scenes.**
- A scene plays once for the camp. Every reader in sight of it sees the same scene at the same time.
- A scene starts if any reader of the camp can see where it happens, or plays unwatched if none can. It never waits for a reader.
- Any reader can stand in front of a punishment or killing, or join it. Stands by several readers count together: the camp stops if
  its regard for those standing, taken together, is high enough; otherwise it beats every reader who stood down, and goes on.
- A reader who logs out mid-scene is out of it. The scene goes on with whoever is there. A reader who comes back finds its outcome,
  as with any change made while they were away.

**Readers and each other.**
- A reader can rob another reader of what they carry in the same way as anyone, and be seen or not. The camp punishes a reader by
  the same stage as anyone else, and the reader robbed is told by the camp, not by a message from the game.
- Hitting another reader is the game's own fighting between players; the camp reacts to it as to any blow among them.
- The camp can settle on a reader at stage 4 and kill them (the owner's answer 2): the ending Eaten at Lowry.

**What is each reader's own.**
- Each reader is offered meat apart, and what one does with theirs settles nothing for the others (as the plate does now).
- Cards are played one reader at a time at a table: a second reader waits, or watches. Watching counts toward calling Ro's dealing.
- Every paper (the letter, a paperback, the count, the list) is one real item, read by whoever holds it. The passenger list on the
  office desk is a fixture, read by any reader who uses it.
- A reader who walks into the snow is gone from the others' terminal, and the camp speaks of it. Their ending is theirs; the others
  stay.
- Endings, the account and Witness are each reader's own, as now.

**Joining late and coming back.** A reader who comes back wakes on their own chair on whatever day the camp has reached (as now),
and the camp's regard for them is as they left it. A reader who first joins the camp late (another reader's stay already under way)
is not possible: the stay is a copy for the group that came through the door, as now.

## How it would be built

Ten parts, each playable and checked before the next:

1. **The camp's state and the keeper:**
   - food and warmth through the day;
   - how they are, and the paintings by state;
   - the fire burning down;
   - the count, and the ration set by the reader;
   - deaths at any hour, with the body left where it falls.
2. **Poses and the scene player.** Carry (two bearers and a body), drag, pin, strike with a slat, kneel and cut, cook, eat, shiver,
   lie dead. A body that stays, and a cut body. Blood on the tiles. The north washroom as the back room.
3. **The dead.** Carrying in the reader's camp by stage and leave. The other camps' deaths and carrying as scripted.
4. **Theft and punishment:**
   - the camp stealing and punishing by stage;
   - the reader robbing anyone;
   - the other camps' scripted beatings shown.
5. **The ladder.** Leave, the dead without it, the living who refuse; the cutting, cooking and eating. The other camps' scripted
   cannibalism shown.
6. **Hitting and the snow.** Blows, going down, killing, other camps answering. The endless snow and its ending.
7. **Words.** The pools for every named person and stretch, by state, standing and event. The bus in and out. Room talk.
8. **Cards.**
9. **Reading.** The letter by day, the paperbacks, the list, the count.
10. **The account, Witness, keepsakes, more than one reader, and the docs.**

## Builder's calls (December 7)

A reader of this document, asked to plan from it, raised what it leaves open. These are settled here, for the owner to correct.

1. **Who can die before their part in the story.**
   - The other camps are scripted (the owner's word), so their named people cannot be killed by the reader: Rudd, Dena, Cope, Gil,
     Marnie, Lyle and Ada.
     - Struck, they go down and get up again, and their camp answers.
     - Each dies only as the script has it.
     - Their unnamed people (the crowd) can be killed like anyone; their camp beats the reader down for it.
   - In the reader's camp, Walt cannot die before the night after day 17, and Benny cannot die at all. Both go down and get up
     again. Everyone else in the camp can die.
   - If Ro is dead when a reader stands for Lyle on day 19, Rudd takes the strongest living adult of the reader's camp other than
     Walt and Benny.
   - With none such, the stand fails: the readers are beaten down and Lyle is taken.
2. **Walt is always the plate.** He gave his leave and asked them to feed the boy with him, so he goes to the washroom whatever the
   camp's stage. This is the one exception to the stage rule.
   - Benny carries and cuts him in the night after day 17.
   - On day 19 the washroom shows him, cut, under his own coat, for any reader who goes to look.
3. **Time.**
   - Each board day is one waking day in the simulation.
   - The days the board skips are passed over at dawn: food falls for each skipped day, and a death in them leaves a body where the
     person lay, found in the morning.
   - The scenes of the ladder (carrying, cutting, eating, a killing) play only while readers are awake, at set times in the day:
     - the dead carried in the morning;
     - the cutting and the meal in the afternoon;
     - a killing toward evening.
   - The camp does not bed down while a scene is due. A reader can lie down, but the day does not end until the due scenes have
     played or the two-minute limit after evening runs out.
4. **The other camps' scenes do not branch** beyond what is built now: a reader can still stop Gil's beating (deciding whether he
   dies on day 14) and stand for Lyle (costing Ro).
   - In the new scenes, a reader who stands or strikes is beaten down by that camp while the scene goes on, and the account says
     they stood.
5. **Leave, in the reader's camp,** is said aloud, and asked for. A reader can ask a failing person for it, and they answer by
   temperament and their regard for that reader:

   | Who | Leave |
   | --- | --- |
   | **Walt** | Gives it on day 17 (as now). |
   | **Odile** | Gives it once she is failing: "If it comes to that, feed the boy with me." |
   | **Mrs. Tran** | Gives it only for Daniel: "Him first. Then me, if you have to." |
   | **Ro** | Refuses: "Nobody eats me." Picked, he fights. |
   | **Benny** | Is never asked. He lives. |
   | **Daniel** | Never asked. He is never taken (the owner's answer 1). |

   The camp asks a failing person for their leave once, at stage 3 or above. Whoever never said is "never said", and the camp does
   not take them below stage 4.
6. **Walked into the snow finishes the story.** It is "an end of its own" (the owner's word): a third Witness outcome,
   `walked_into_the_snow`, which completes the story, writes its account, gives the ticket stub and the quarter as keepsakes, and is
   never dealt again.
7. **Gil is beaten once,** at first light on day 4, in the open. Join and stand are as on the watch night now. The watch night
   after day 4 keeps its watch, and the night's one thing moves on to Ro's hand in the box.
8. **Rudd's big stake is the camp's box.**
   - A reader who loses it and pays sees it carried to Corliss, as if sold for his table, but with no seat at it.
   - A reader who loses it and will not pay is beaten down by Cope, and the box is taken anyway.
9. **Names:** Gannett's man who carries Ruth, and the one killed for refusing the night of day 17, is one of Gannett's crowd, not the
   day-2 walker.
10. **What one reader can take from another:** only Lowry's own things. That means:
    - their share, quarters, cigarettes and a coat;
    - the count, the letter and a paperback;
    - the plate and the meat.

    Nothing a reader brought in can be taken, nor their journal.
11. **Stands by several readers:** the highest regard among the readers standing counts, and each other reader standing with them
    adds one. More readers help a little, but a group cannot stop every punishment in the camp.
12. **Two readers walking into the snow:** each walks their own white. While the terminal's light shows they see each other; past
    it the white takes them apart, and each lies down alone.
13. **Fights between readers:** inside Lowry a reader's blows on another reader put them down, as anyone's do, and never kill
    them. The game's own damage between players is held at down while they are in the stay, so nobody's things are scattered.

## The owner's answers (December 7)

Asked two questions, the owner answered "Yes" to the builder's proposals for both.

1. **Daniel.**
   - He can starve or freeze, and it is shown: thinner, failing, dying where he lies.
   - His mother carries him out to the cut, or Odile if his mother is dead, or any of the living if both are.
   - Nobody strikes him, picks him, kills him or eats him.
   - A reader's blows on him do not hurt him: he cries out and runs to his mother.
   - The camp does not punish him as a thief.

   Lyle (fifteen) is dragged, struggling, through the staff door on day 19, but is not killed or cut on screen. The body on the
   break room table is one of Gannett's adults.
2. **The camp can kill a reader.** This is a fourth ending, **Eaten at Lowry**.
   - **Who.** At stage 4 only, the camp settles on a reader instead of one of its own if any of these holds:
     - the reader was caught stealing from the camp that day;
     - the reader killed one of the camp;
     - the camp's regard for the reader is the lowest of anyone's, and below -5.
   - **Leave.** The reader is asked, on the panel: give leave or refuse. Either way they are held down by two and killed by a third
     with a slat, on screen. Other readers can stand, by the usual rule.
   - **Afterwards:**
     - the screen goes dark;
     - the reader wakes in the hall they came from, with their food bar put back and the world one night on;
     - the account says the day, and whether they gave leave;
     - it finishes the story, as a fourth Witness outcome, `eaten_at_lowry`, with the ticket stub as a keepsake;
     - the other readers are offered the meat by name: "This is <name>."
   - **Logging out.** A reader who logs out while settled on is passed over; the camp settles on someone else that day.

## What is left to the builder

- Exact numbers: the fall of food and warmth, the fire's burn, the stage thresholds, how many blows put someone down. All are tuned
  so a camp kept well reaches day 19 at stage 2 or 3, and a neglected one reaches stage 4 by day 14. Tests pin the shape, not the
  numbers.
- The words of every line, the letter and the paperbacks, in the house style.
- The art: poses, the cut body, blood on tile, the cards, the count, the box cutter, the meat (raw and cooked), the paperbacks'
  covers.
- How scenes are queued so two never play on the same person at once.
