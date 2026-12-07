# Playtest notes (0.4.800)

The owner played through the house after Whitefall and sent a page of notes with screenshots. This release answers all ten. The
owner's words are quoted as written.

No network message changed. A 0.4.799 client still joins a 0.4.800 server; it does not draw the mask on a face or the cells' glare,
and it does not hide the bottom of the dark drop.

## The notes and what changed

1. **"Truant should have special reactions to key npcs -- the mother, holloway, etc."** Truant knows of four places and who is in them:
   Holloway's camp, the Mother's den, the wheel of rooms (and the mother in its last room), and the seven rooms of the Masque. The first
   time he talks with a reader who has been to one, he says so, once for each. Told about one of them, he says something of who is
   there, not just its name, and asks his own question about it. The pages he leaves about those places are about them too.
   (`TruantTexts.PEOPLE`, `TruantTexts.remark`, `Truant.open`)
2. **"The user shouldn't be able to see the bottom on this map."** The dark halls' walkway along the drop now closes into black
   10.5 blocks out, nearer than the drop's floor. The walkway ahead stays in sight.
   (`DarkHalls.EDGE_SIGHT`, `DarkHalls.EDGE_NEAR`, `client/DarkEdgeFog`)
3. **"Petra even just mentioning 'What's wrong with the chairs?' would be enough."** Petra's line in the Kept's hall is now that
   question. (`KeptTexts.HALL`)
4. **"Take away the player's ability to speak for the remainder of this vignette, Kept, after releasing the npcs."** From the
   moment the machine takes the reader's mouth, anything they type in chat is not sent. They see "You try to speak. No sound comes."
   This lasts for that visit only, and other readers can still speak. (`Kept.mute`, `Kept.chat`)
5. **"Try to make those 'blinding' rooms truly dazzling/blinding."** Looking into an open cell from the hall whites out the
   reader's sight. The nearer and the straighter they look, the more it takes; near and straight on, it takes all of it. Inside a
   cell, it takes all of it. A shut door lets out a flickering thread of light. A reader with their eyes shut (crouching, as the four
   ask) sees the glare as red through their eyelids. The glare is weaker for a reader who has turned effects down, and a reader who is
   already blind sees none of it. (`KeptSite.glare`, `client/KeptGlareClient`)
6. **"Make the final account of kept easier to locate? I couldn't."** The tray where the account prints now stands in the hall by the
   way out, not back by the first corridor. A minute after the taking, the reader is told "By the way out, paper is feeding into a
   tray." A machine built before 0.4.800 moves its tray the next time it is reset.
   (`KeptSite.TRAY`, `KeptSite.tray`, `KeptTexts.PRINTED`)
7. **"Add more variance, more personality to the npcs"** (the kitchen's visitors). Each visitor speaks from pools of lines in place of
   single lines, and the pools turn over as a reader keeps talking to them. A visitor remembers the last meal by how it went: fondly,
   fairly or sorely. A visitor knows a regular, a reader who has fed them three times or more. Holloway knows a reader who sat at his
   fire three times and took nothing. (`KitchenVisitors.Voice`)
8. **"Make the mask from the red death wearable."** The Masque's mask goes on the head, from the hand with a right click or through
   the inventory. Every viewer sees it worn over the wearer's face, the same picture as on the wall. No other Masque piece is worn.
   (`PieceItem.mask`, `client/MaskLayer`)
9. **"Seems to be a truant map, but truant isn't present?"** There were two causes, and both are fixed:
   - A body that could not be found once its room had loaded was treated as gone for good. Now it is forgotten and he is made again.
     (`TruantBody.forget`)
   - While he is with one reader, his other places are not dealt to anyone, since he would not be in them. (`TruantPlaces.weight`)
10. **"There are far too many hallways looping back onto themselves."** A reader is no longer dealt the halls they have just been
    through. The last four places they visited are held back when at least two other halls are open to them. Two doors dealt at the
    same time do not lead to the same hall. A door now folds back on itself one time in ten, down from one in seven.
    (`LabyrinthDealer.unrepeated`, `LabyrinthDealer.COME_ROUND`, `Folds.FOLD_IN`)

## Calls made without the owner

- The reader is muted from the moment the machine takes their mouth ("NOW YOU CAN'T."), and only for the rest of that visit.
- The mask is drawn as a face layer on players. A mob wearing it shows nothing on its head.
- Folds come one door in ten. One in twelve would have broken the exploration pass's bound on how often folds come.
- Truant does not say anything about the places where he is absent.

## Tests

`TruantPlaytestTests`, `KitchenVoiceTests`, `HallwayLoopTests`, `PlaytestNotesTests` (the drop, the mask, the glare), and
`KeptTests#afterTheTakingNoSoundComes` and `#theTrayIsByTheWayOut`. Each was seen to fail against the code before these changes.
