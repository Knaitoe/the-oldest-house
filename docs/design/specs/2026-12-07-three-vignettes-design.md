# The Night Collection, The Repair Visit, The Other Platform: design

These are the three larger vignettes on the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`). The owner asked to
*"focus on interactivity"*. Each one is a place the reader works through with their hands. There is no explanatory note in any of
them.

## What all three share

- Each is a `LabyrinthPlace` of `Kind.ONE_SHOT` with `literaryEntry()`, built through `LiteraryRooms` from a `*Site` class. It is run
  by its own class, with its words in a `*Texts` class, like the storeroom.
- Each is dealt through `LiteraryVignettes.canDeal` at its tier:
  - The Night Collection is a yard place, from depth 6, outside.
  - The Repair Visit is early or mid, from depth 4.
  - The Other Platform is deep, from depth 16.
- Each reader's progress is their own, kept under `personal`. The world state (water, cages, the truck, the train) is shared by
  everyone in the place, and it is kept under `"World"`.
- Each ends with an Ending book entry and a Witness resolution (`WitnessAccount`), plus an advancement under `account/`. There is no
  sentence of explanation anywhere.
- Each has an outcome the reader chooses, and each choice is recorded and told in the account.
- Nobody dies outright. Damage stops at the last heart, as in the halls.

---

## 1. The Night Collection (yard)

### What the owner asked for

A dark street. Every porch has something put out. A refuse truck works its way down. A tired voice from an upstairs window asks the
reader to bring the bins back after collection. Something inside the truck answers the houses. The reader can do the favor and
leave, or follow the truck, open its panels while the collectors are busy, and decide whether to let out something they cannot
properly see. *"Keep the collectors ordinary in their movements. The frightening moment is one returning an empty bin to a porch and
carefully closing its gate."*

### The place

- One side of a residential street, seven houses long, at night, under sodium lamps. Each house has a low front wall, a gate, a path,
  a porch and a wheeled bin.
- Each porch has something put out beside it:
  - a black bag;
  - a broken microwave;
  - a bundled carpet tied with string;
  - a standard lamp;
  - a child's car seat;
  - a box of plates;
  - a fan heater.
- The houses are real fronts with lit and dark windows. Only the upstairs window of number 4 opens.
- The road runs east to west. The way in is the end of the street. The way out is a lit alley at the far end, past number 7.

### The truck and the collectors

- The truck is a moving server object built from display entities: cab, body, hopper and two side access panels. It moves at a
  walking pace from house to house and stops at each one.
- It has two collectors: ordinary people in high-visibility jackets, made with the house's existing person puppets. At each stop,
  each in turn:
  1. walks to a porch;
  2. opens the gate;
  3. wheels the bin to the hopper and tips it, with the lift's whine;
  4. carries the put-out thing to the hopper and throws it in;
  5. walks the empty bin back up the path;
  6. sets it in its place;
  7. comes back out;
  8. closes the gate carefully, both hands, and checks the latch.

  They never hurry, never look at the reader for long, and never speak to the reader beyond "Mind your back" when the reader is in
  their way. That last gate, closed with care, is the moment the owner named. It happens at every stop, the same every time.

### The favor

- When the reader first passes number 4, its upstairs window opens.
  - A tired, irritated voice asks them to bring the bins back in after the truck has been. They say they are up at five. The window
    shuts.
  - The reader can answer, with three choices: "All right." / "Which ones?" / walk on.
- After the truck has passed, the reader can wheel each emptied bin from the pavement edge back up its path. Right-click a bin to take
  its handle; the bin follows the reader. Right-click again by the porch to set it down.
- The collectors put number 4's bin back themselves, but they leave numbers 5, 6 and 7 at the kerb, because the truck is running late.
  Those are the favor.
- With the three bins back, number 4's window lights and goes dark again. The reader may leave by the alley. This is the
  ending **done the favor**.

### Something answering

As the reader moves the bins, they begin to hear the truck. At each house, when the hopper closes, something inside answers the
house:

- a cough;
- a dog's scratching behind the second panel;
- someone asking, quietly, whether their porch light is still on;
- a kettle's click;
- a child asking if it is morning;
- a cat;
- someone saying "Thank you."

The answers come from where the reader is standing relative to the truck, from the hopper or one of the two panels. They are heard
only by a reader within eight blocks. A porch light goes off at the house it answered.

### Investigating

- **Following the truck.** The reader can walk beside the truck from stop to stop. A collector who sees the reader closer than two
  blocks during a stop says "Mind your back" and waits. The next time, he only waits.
- **The panels.** Each of the two access panels on the body has a latch. While both collectors are up a path (one bin there, one
  back), the reader can open a panel with a right-click. Behind it is a dark space. A light in there would show nothing: the
  reader's own torch is dimmed to nothing there. From the space comes the answer that house gave.
  - A panel left open when a collector comes back gets closed by him, without a word. He looks at the reader for a full second. That
    is the only time either looks at the reader. The next stop takes twice as long.
- **Releasing.** Behind a panel, a second right-click reaches in. There is a hand, or a collar, or a sleeve: something the reader
  cannot properly see. The reader can then choose:
  - *"Pull."* Something comes out past them, into the dark of the street, and a porch light comes on at the house it answered. The
    reader is left holding a thing from it: a dog's lead, a slipper, a child's mitten, or a mug.
  - *"Let go."*
  - Each panel can be released once per stop. Releasing anything makes the truck stop for good after that stop. The collectors stand
    by the cab, not looking. The engine runs.
- **The endings.**
  - **done the favor**: the bins put back, nothing released.
  - **let something out**: one or more released. The account counts how many porch lights came on.
  - **walked away**: neither. The reader left by the alley while the truck was still working.

### Multiplayer

- The truck and the collectors are shared. The favor is shared: each bin is put back once, by anyone, and number 4's voice speaks to
  whichever reader passes first.
- The panels are shared, but whoever pulls keeps the thing. Two readers can watch both collectors' paths and call out to each other.

---

## 2. The Repair Visit (early or mid)

### What the owner asked for

A modest occupied house, water dripping through the kitchen ceiling. The resident takes the reader for the repair person. Each repair
moves the problem elsewhere. The house gets harder to cross. The resident keeps up the routine. The real job is the outside stopcock,
under the house. *"Once the water stops, you hear someone upstairs continue wringing out a towel."* *"Strong environmental
interaction without a single explanatory note."*

### The place

- A two-story row house built inside a room of the vignette's own:
  - kitchen and front room downstairs;
  - landing, bathroom and two bedrooms up a straight stair;
  - a back yard with a coal hole;
  - a crawl space under the floor.
- **The resident** is a person puppet in a cardigan with a tea towel over one shoulder: polite, tired, apologetic.

### The resident's routine

- At the door: "Oh, thank goodness. Come in, come in." They move a chair out of the reader's way, offer a towel (an item the reader is
  given), and apologize for the mess.
- They are making dinner. As the water spreads, they move dinner:
  1. from the kitchen table to the front room;
  2. then to the landing, on a tray;
  3. then to a bedroom, on the bed.

  Each time, they carry the plates, set them out and lay a place for the reader. They never say anything about the water but "Sorry
  about all this."
- Talking to them gives one of their lines about the evening, the neighbors and the weather. None of it is about the leak.

### The water

The water is a chain of leaks. Each fix moves it to the next one. Each fix is a thing the reader does with their hands:

1. **The kitchen ceiling drips** onto the table, into a pan the resident has put out. The water is real: drip particles, a puddle
   block that spreads one block every ten seconds, and the sound.
2. **Upstairs, the bathroom tap is running** into an overflowing basin. Turn it off with a right-click. The kitchen drip stops, and
   water starts coming through the bedroom wall: a dark stain that spreads, and wet plaster.
3. **The bedroom wall.** Under the stain is a skirting board. Pull it off (right-click) to find a pipe with a split. Wrap it with the
   towel the resident gave the reader. The wall stops. Water comes down the stairs under the carpet: the treads squelch, and they are
   slippery (a reader running on them slides down).
4. **The stairs.** Lift the carpet at the top tread. A pipe runs under the landing boards; the stop valve on it is seized. Hitting it
   frees it and turns it, and the stairs dry. Then the front room ceiling sags, bulging lower each ten seconds.
5. **The front room ceiling.** Poke it with anything long (right-click while holding a stick or a broom from the kitchen). It bursts,
   the room floods ankle-deep, and the resident carries dinner to the bedroom.

There is no sixth repair indoors. Each fix still moves the water.

### Getting harder

As the repairs go on, the house gets harder to cross:

- the doors swell and stick, so they take two right-clicks to open;
- the plaster sags, so ceilings come lower and the reader must crouch in places;
- carpet water slows the reader;
- the front room floods.

The way to the back door stays open, though it gets harder.

### The stopcock

The real job is outside.

- In the back yard is the coal hole hatch. Open it to drop into the crawl space under the house: dark, one and a half high, joists and
  pipes, and water dripping.
- The stopcock is at the far end under the front step, its handle stiff.
  - Turning it takes four right-clicks, each with a groan of metal. The water stops everywhere at once. The drips stop, the puddles
    begin to dry, and the noise stops.
  - Then, overhead, through the floor, someone wrings out a towel: water pattering into a bucket, twice, then once more.
- The reader can turn the stopcock at any point, without doing any of the repairs. A reader who goes straight to it finds the house
  still dry upstairs. They still hear the towel.

### Endings

- **turned it off at the main**: the stopcock was turned.
- **kept mending**: the reader left by the front door with the water still running, after one or more repairs.
- The account lists the repairs in the order they were made, and where dinner was served last.

### Multiplayer

- The house and the water are shared. The resident takes whoever came in first for the repair person, and the next one for "your
  helper".
- Any reader's repair moves the water for everyone. The stopcock is turned once, by anyone. The towel is heard by everyone in the
  house.

---

## 3. The Other Platform (deep)

### What the owner asked for

An empty underground platform. Across the tracks, a player-shaped figure under a broken light, moving on its own. A train enters
slowly and stops between. Through its windows the reader sometimes sees the figure boarding, walking along a carriage or sitting.
The reader must go through the train to the exit stairs on the far platform. As the lights fail, doors open in different places. The
challenge is remembering which carriage goes through and which doors open onto the track. The figure never chases. At some point it
holds open the door the reader needs; the reader can accept or find a longer way. *"In multiplayer, distribute players between the
platforms so an actual friend can be mistaken for the figure."*

### The place

- Two platforms with the tracks between them, in a tiled tunnel. The reader arrives on the near platform by a stair from the hall.
- The exit stairs are on the far platform, behind a gate. A fall onto the tracks costs two hearts, never the last one. The rails are
  dead, so it is not a death, but the far platform's edge is too high to climb up onto.
- **The figure** is a player-shaped puppet wearing the reader's own skin. It stands under a broken, flickering light on the far
  platform. It moves on its own: it walks along the platform, checks the timetable, sits on the bench and stands again. It does not
  copy the reader.

### The train

- After the reader has stood on the platform for twenty seconds, a train enters slowly from the tunnel and stops between the
  platforms. It has five carriages, built of blocks.
  - Each carriage has doors on both sides and end doors through to the next carriage.
  - The reader must go through: in at a door on the near side, along through the carriages, and out at a door on the far side, onto
    the far platform.
- **The lights fail** in a sequence. Every eight seconds a carriage's lights go out. When they do, some of its doors change:
  - a door that was shut opens;
  - a door that was open shuts;
  - one of the end doors locks.

  One far-side door in each arrangement opens onto the far platform. Another opens onto the track, between the train and the tunnel
  wall, where a reader drops to the track bed.
  - The sequence repeats every forty seconds, so a reader who watches can learn it.
  - There are visible tells. A door onto the platform has the platform's light coming through it. A door onto the track has only dark
    and the sound of water.
- **The figure on the train.** Through the windows the reader sometimes sees the figure: boarding at the far end, walking along a
  carriage, sitting down. It is always a carriage or two away, and gone when the reader gets there.

### The figure's help

- Once the reader has been on the train for twenty seconds, or after their first fall to the track, the figure is found holding open
  a door: the far-side door they need, in the carriage they are in. It stands half in the doorway, holding the door with one arm,
  facing the platform, not the reader.
  - **"Accept."** The reader walks through past it. They are on the far platform at the exit stairs. The figure is gone. This is the
    ending **let it hold the door**.
  - **Find a longer route.** The reader goes back and around: through the end doors to the last carriage, whose far door opens on the
    timetable's next turn. The figure stays holding the door until the reader is out of the carriage, then lets it close. This is the
    ending **went the long way**.

### Multiplayer

- With two or more readers, they are split between the platforms on arrival. The first reader goes to the near platform. The second
  is brought down a different stair to the far platform, under the broken light.
- While a reader stands on the far platform, no figure is made. The reader on the near side sees their friend there, under the broken
  light, and cannot tell them from the figure. Both readers must go through the train, towards each other's platforms.
- The figure still appears on the train for each, and can be mistaken for the other reader.
- Holding the door: a real friend can hold a door open for the other, using the same right-click, and the ending is the same.

### Endings

- **let it hold the door**
- **went the long way**
- **held it for someone**: in multiplayer, one reader held a door for the other.

---

## Approaches

- **Each vignette in its own package of classes** (`*Site`, the runner, `*Texts`), following the storeroom and the camp (chosen).
- **The truck and the train as real moving block structures.** Rejected: moving blocks on the server cause rubber-banding and broken
  lighting. The truck is display entities moved on the server. The train stands still while it is boarded, so it is built of blocks;
  its arrival and leaving are display entities.
- **Puppets for the collectors, resident and figure.** These use the existing person puppet with its walking (`SceneFootpaths`), as
  the kitchen's visitors and the camp do.

## Order of building

The Repair Visit first: it is the most self-contained. Then The Other Platform. Then The Night Collection, which has the most moving
parts.

## Left to the builder

The coordinates, the textures, the timings past the rules above, and the voices' lines past those written here. Every line the
reader reads is new writing, in plain words.
