# He Did It: design

December 13. The owner, with the design document "He Did It: imaginary friend vignette design" attached: "can you implement this
next?" That document is the design. This file keeps its decisions in the repository, settles its three open questions, and records
the calls it left to the builder. Where this file and the attached document differ, the attached document wins, except where a ruling
below says otherwise.

## Intent (from the document)

An evening minding a child who has an imaginary friend. The readers are the sitters. The child blames the friend for everything that
goes wrong, and for most of the evening the obvious reading is that she does it herself. The friend is real: the House shows it to one
reader at a time, only when that reader is alone. Readers find out by comparing what each of them saw. The parents' note, on the hall
table from the start, ends it: "She says one of you is bringing a friend."

Goals, non-goals and anti-goals are the document's, unchanged: no threat, no chase, no fail state, no voices, no marker that confirms
a sighting, the friend never vanishes in front of a second reader, the child never comes to harm and is never made frightening.

## Rulings on the document's open questions

1. **A reader who dies while the friend holds a stack** keeps it with him: the stack comes back when they have room. The pocket is on
   the reader's record, not in their pack, so it was never among what the Mother of Strays is given. Cost if wrong: one stack a death
   that the Mother does not get.
2. **Refusals to nuisances.** Each refusal earns the next nuisance, once: the first refusal undoes the chore, the second takes and moves
   things, the third shuts them in, the fourth and later make it personal. A nuisance waits until the reader is next alone. Cost if
   wrong: a firm reader is harassed sooner than the owner wants; the thresholds are four constants.
3. **Credit.** It is a story with a source and an account (WitnessAccount.Story HE_DID_IT, "survival"), after Shirley Jackson's
   "Charles". No text from the story is used.
4. **Earning the other artifact later.** He Did It is dealt once (ONE_SHOT), so a reader gets one of the two. Each artifact is
   given once ever, by its own key, so if the place is ever made recurring, the other one can be earned.

## Calls made in building (the document left these to the builder)

- **Names.** Place id `he_did_it`, slot 276, ONE_SHOT, dealt from return depth 5, four sitters to a copy. The child is Bea, about
  six. The friend stays "he", with no name. The parents sign the note "Mum and Dad".
- **Answering her.** She asks one sitter at a time, by name. A sitter answers by saying yes or no in chat near her (said to her
  alone, never to the server), or by a hand on her (yes) or a crouched hand on her (no). An unanswered request lapses after twenty
  seconds and counts as neither. Each sitter is asked five things over the evening: pudding before supper, no bath, the landing light
  left on, staying up past eight, one more story.
- **The artifact.** More yeses than noes: The Drawing (`let_her_have_her_way`). Otherwise, ties and silence included: Bed by Eight
  (`kept_to_the_note`).
- **Alone.** No other sitter in the same room, and none in line of sight within 32 blocks. The child does not count.
- **Sharing the sightings out.** Each sitter is owed a sighting in each apart beat (chores, what she could not have done, hide and
  seek, leaving). An owed sighting is shown the first time they are alone in that beat; the beat waits a short while for it, and an
  owed sighting not shown carries into the next apart beat. Leaving always gives one, at the kitchen doorway, so every sitter has at
  least two.
- **Mistakable, then clear.** First sightings are partial and far (legs going up the stairs, a hand on the banister, a back in a
  doorway: the renderer draws only that part). Second ones are a whole figure from behind, nearer. Hide and seek and the kitchen chair
  are full, face-on looks. A sighting lasts at most two seconds, and ends when another sitter comes into the room or into view.
- **The friend's look.** Bea's crayon drawing of him brought to life: a big round head, a stick body, arms too long, short legs, a
  wide drawn smile, colored in flat crayon with the outline scribbled past the edges. The drawing on the fridge is the same figure.
- **The house.** Three floors. Ground: the front hall (the House's door is the front door, the hall table with the note beside it),
  the kitchen to the west (table, Bea's chair, the friend's chair, a chair for each sitter, sink, fridge with the drawing), the sitting
  room to the east (sofa, the storybook), the stairs up, and the cupboard under them. Upstairs: the landing (laundry basket, the
  landing light), the bathroom (bath), Bea's room (bed, wardrobe, lamp). The cellar under the stairs (the blanket in a chest, a bulb).
  Doors swing shut behind whoever goes through, after a moment, unless someone is in the doorway.
- **Chores.** In this order, one to a sitter: run the bath (upstairs), wash up (kitchen), fetch the blanket (cellar), find the
  storybook (sitting room). Alone, the sitter has the bath and then the book. The mischief she does through a doorway, one sitter at a
  time: the kitchen tap left running, the laundry tipped out on the landing, the storybook pushed under a cushion, the cellar bulb
  switched off from the top of the stairs.
- **What she could not have done.** While Bea is plainly with another sitter (or, alone, in the room with them): the door of the room
  they are in shuts and bolts for ten seconds (the cellar door, for the sitter in the cellar), the tap they turned off runs again, or
  the lamp in their room goes out. A sitter who has refused her gets the bolt.
- **Bedtime remarks.** True, from the game's own record of the reader: how often they have died and what killed them most often,
  or, for one who has never died, that he hasn't been able to yet. A sitter whose figure he scribbled over gets the unkind version.
- **The Drawing, outside the House.** Hung on a wall in the reader's own world, it carries one stack for them when their pack is
  full (the pocket). Taking it down switches the pocket off. The picture shows his hands full or empty, and the owner's name is under
  their crayon figure. Inside the House, now and then a door the House would have shut behind them is held open.
- **Bed by Eight, outside the House.** Carried, a bed is not refused them for monsters nearby. Inside the House, lamps do not go out
  on them.
- **Content.** No recorded or synthesized voices; written lines only. Bea is never hurt, never frightening, and never in a dark
  room alone.
