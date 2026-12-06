# Further Down, part 3 (0.4.784)

The owner's knock hall (`docs/superpowers/specs/2026-12-06-further-down-design.md`), built in three parts. Part 1 is in
[FURTHER_DOWN_0_4_782.md](FURTHER_DOWN_0_4_782.md), part 2 in [FURTHER_DOWN_0_4_783.md](FURTHER_DOWN_0_4_783.md). This is the third:

> *"The dog's collar tag carries the name of one of the reader's own pets."*

**Content note:** as parts 1 and 2. Part 3 adds nothing to it.

It covers:

- what the tag says;
- where the name comes from, and what is never sent;
- the off switch;
- the calls part 3 made.

Protocol 221 adds one message, from the server to the reader: a hand on the tag. Nothing goes the other way.

## What the tag says

In part 1 the dog's door leaves its collar tag on the hall floor, and a hand on it read *"A collar tag. The name has been scratched
off."* Now the tag can carry a name:

- *"A collar tag. It says: Biscuit."*, with the name of one of the reader's own named, tamed animals;
- the scratched-off line as before when there is none.

The name is looked for in this order:

1. one of the reader's named pets in their other saves on their own computer;
2. one of their named pets in this world, alive and loaded, anywhere in it;
3. none: the tag is scratched blank.

A name is shown as plain text: no colors or formatting codes, no control characters, at most 24 characters.

## Where the name comes from

Once each time the reader joins a world or a server, their game reads the other saves on their computer, in the background, for the
names of animals they tamed and named. It reads only:

- the eight most recently played saves, newest first, never the one being played;
- each save's entity files (the overworld's, the Nether's and the End's), at most 64 a save and none over 32 MB;
- for three seconds in all, then it stops wherever it is.

A pet counts when its saved owner is the reader and it has a name. Pets owned by anyone else, unnamed pets and named animals nobody
tamed are not read. A save that is broken, half-written, held open by another game or from before entities were saved apart (no
entity files) is skipped, and the reading goes on. It only reads; it changes nothing on the computer.

**The names stay on the reader's computer.** The tag's line is put together there: the server sends only the name of a pet from the
world being played (or nothing), and the reader's game picks its own name first. No name read from the saves is ever sent to a server,
another player or anywhere else.

On a server, the reader's other saves are the single-player worlds on their own computer.

## The off switch

The client setting `readPetNames` in `config/the_oldest_house-client.toml`, beside the screenshot reader's, is on by default. Off, the
saves are not read and the tag falls back to the world's pets, then to the blank tag. Turned off while playing, the name it had found is
not used.

## Calls part 3 made

- **The other saves come first.** A pet from another world is the name the reader is least ready to see on a stranger's dog.
- **The world's own pets are the loaded ones.** A server never reads unloaded parts of the world for this; a pet far away is not found.
- **The tag's line is written on the reader's computer,** so the server never learns a name from the reader's saves.
- **Only one name is shown,** the first found: the most recently played save's.
- **A file under 8 KB is skipped.** The game's entity files are never smaller; a smaller one is empty or not one.
- **A pet riding something, or carrying a rider, is read.** The game saves such pets inside what they ride.
- **The setting sits in the existing client file,** not a new one.

## Testing

`gametest/PetNameTests` (namespace `the_oldest_house_house_read`, 6 cases) writes small saves folders of its own, with entity files
as the game writes them, and reads them back: only the reader's own named, tamed pets; the save being played skipped; the newest save
first and the cap on saves; a broken file and a save with no entity files skipped; names in parts, with formatting codes, too long or
blank; and the order of the tag's line. `gametest/FurtherDownTests` (now 50 cases) adds the tag carrying a wolf tamed and named in the
test world, and the blank tag with no pet anywhere; part 1's dog case now expects the message in place of the server's line.
