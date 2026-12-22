# He Did It (0.4.819)

The owner, with the design document "He Did It: imaginary friend vignette design" attached: "can you implement this next?" The
decisions and the calls left to the builder are in docs/superpowers/specs/2026-12-13-he-did-it-design.md. The source is Shirley
Jackson's "Charles"; no text from the story is used.

## What it is

- **The house.** A hallway door opens onto the front hall of a family house in the evening (`SitterSite`, `HeDidIt`). The parents'
  note is on the hall table: the source, signed "Mum and Dad". Its last line is "She says one of you is bringing a friend." (or, for
  one reader, "She says you are bringing a friend."). Three floors:
  - ground: the hall, the kitchen to the west (table, Bea's chair, his chair, a chair for each sitter, sink, fridge with his
    drawing), the sitting room to the east (sofa, lamp, the storybook), the stairs and the cupboard under them;
  - upstairs: the landing (laundry basket, landing light), the bathroom (bath), Bea's room (bed, wardrobe, lamp);
  - the cellar under the stairs (a chest with the blanket, a bulb).
  Doors swing shut behind whoever goes through after two seconds, unless somebody is standing in the doorway.
- **When it is dealt.** From return depth 5 (`HeDidIt.dealable`). One-shot, slot 276. Up to four sitters to a copy.
- **Bea.** About six, child-sized. She blames him for everything. She is never hurt, never frightening, never alone in a dark room.
- **Him.** Her crayon drawing brought to life: a big round head, arms too long, short legs. No name, no voice, no threat.

## The evening

In order (`HeDidIt.evening`):

1. **Arriving.** Bea is in the kitchen, behind its door, and calls out: "We're in here."
2. **Supper.** At the kitchen table, Bea in her chair and his chair empty beside her. She asks the first thing.
3. **Chores.** One to a sitter, in this order: run the bath, wash up, fetch the blanket from the cellar, find the storybook. Alone, the
   sitter gets the bath and then the book. While they are at it, Bea does something through a doorway: the tap left running, the
   laundry tipped out, the book pushed under a cushion, the cellar bulb switched off.
4. **What she could not have done.** While Bea is plainly with somebody else, the door of the room a sitter is in shuts and bolts for
   ten seconds, the tap they turned off runs again, or their lamp goes out.
5. **Hide and seek.** Bea counts with her hands over her eyes, then hides: the wardrobe, the cupboard under the stairs, the cellar
   chest or the bath. A sitter who opens the wrong one may find him in it instead.
6. **Bedtime.** Bea in bed, the lamp on. She tells each sitter what he says about them, and it is true: how often they have died and
   what killed them most often, or that he hasn't been able to yet. A sitter whose figure he scribbled over gets the unkind version.
7. **Leaving.** He is sitting in his chair in the kitchen. Each sitter sees him from the kitchen doorway, then the evening ends at the
   hall table.

## Asking

Bea asks each sitter five things over the evening, by name: pudding before supper, no bath, the landing light left on, staying up
past eight, one more story. A sitter answers by saying yes or no in chat near her (the message goes to her, not to the server), or
with a hand on her (yes) or a crouched hand on her (no). A line that says anything else as well ("ok i'm going to the cellar") is for
the other sitters and goes to them. After twenty seconds the request lapses and counts as neither.

Each refusal earns the next nuisance, once, and it waits until that sitter is next alone: the chore undone; things taken and moved;
the door shut and bolted on them; their figure scribbled over on the fridge drawing.

## Seeing him

The House shows him to one sitter at a time, and only when they are alone: no other sitter in the room and none in sight within 32
blocks (Bea does not count). Each sitter is owed a sighting in each apart beat (chores, what she could not have done, hide and seek,
leaving); one not shown carries into the next. Early sightings are partial and far: legs going up the stairs, a hand
round a door, a head round a corner (the renderer draws only that part). Later ones are the whole figure from behind, then face on. A
sighting lasts two seconds at most and ends the moment another sitter comes into the room or into view. Nothing confirms it. The
sitters have only what each other says.

## The account and the artifacts

`WitnessAccount.Story.HE_DID_IT`. Each sitter's account is their own (`HeDidItTexts.account`). More yeses than noes earns
**The Drawing** (`let_her_have_her_way`); anything else, ties and silence included, earns **Bed by Eight** (`kept_to_the_note`).

- **The Drawing.** Hung on a wall in the reader's own world, it carries one stack for them when their pack is full. Taking it down
  switches that off; a stack it holds is kept for them, through death, until they have room. The picture shows his hands full or
  empty, with the owner's name under their figure (`HeDidItDrawingRenderer`). Inside the House, now and then a door that would have
  shut behind them is held open.
- **Bed by Eight.** Carried, a bed is not refused them for monsters nearby. Inside the House, lamps do not go out on them.

## More than one

Bea's requests, chores, nuisances, sightings and remarks are per sitter. The friend is bound to one reader at a time, so a second
reader never sees him vanish. Doors, lamps and the tap are shared, as in any house. Each sitter's choice decides only their own
artifact.

## Tests

`gametest/HeDidItTests` (namespace `the_oldest_house_he_did_it`): wiring, the built house, supper, a refusal earning a nuisance,
hide and seek, and the bolted door. The cast, group, together and architecture sweeps carry He Did It batches.

## Review fixes (December 15)

- Each copy of the house keeps its own record (`LiteraryVignettes` per-copy places). A party arriving at a house whose evening is
  over, or that nobody is still playing, finds it put back: refurnished, doors shut, no leftover figures.
- Requests reach latecomers, and so do errands and the game; from bedtime on a new sitter's door waits for a house of their own. Bedtime starts after two minutes with whoever is upstairs; a party leaving together is let go after
  forty seconds in the hall, after "It's eight. Her parents will be back soon."
- A chore done by somebody else counts for its owner. With two sitters, the blanket errand is seeing it is in the chest.
- A yes or no in chat counts only near Bea (eight blocks, or twenty-four in sight of her).
- Bea's mischief is done from the doorway of the sitter's room; she is never left in a dark room. At hide and seek she stops
  covering her eyes once she has counted (he hides, not she). Alone, the cellar door stays open until he is seen going down.
- Bea's door is at the head of the stairs, and the landing is railed along the stairwell.
- American wording: "Mom and Dad", dessert, dishes, living room, babysat.
