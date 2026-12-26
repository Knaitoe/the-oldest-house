# What the December review left open

The faults the review of 22 December ([the page](PROJECT_REVIEW_2026_12_22.md)) confirmed and 0.4.826 did not mend. Take a line out when it is mended. Line
numbers are as of the review and will drift. 0.4.827 took 59 lines out ([the furniture](DECOR_0_4_827.md), [the sky](SKY_0_4_827.md)).
0.4.830 took 22 ([the version](TOGETHER_0_4_830.md)), 0.4.832 three ([the cabin](OLD_CABIN_0_4_832.md)), 0.4.834 eight ([the log](RELEASE_LOG.md)),
0.4.835 five ([the building](BUILT_A_LITTLE_AT_A_TIME_0_4_835.md)), 0.4.836 40 ([mistakes in the building](PLAIN_FAULTS_0_4_836.md), [winds and
currents](WINDS_AND_CURRENTS_0_4_836.md)) and 3 that were not faults when they were looked at again, 0.4.837 the last twelve plain faults of the pictures
([what was drawn again](PICTURE_FAULTS_0_4_837.md)), 0.4.838 17, most of them the bare box a door stood in ([what the doors stand in](ARRIVAL_HOUSES_0_4_838.md)),
0.4.839 the last 59 that the pictures had shown ([the corners](UNFINISHED_CORNERS_0_4_839.md)).

## In the code and the words

The worst first.

- Twenty-five older stories print their rule or their solution in chat the moment their paper is read. (`labyrinth/LiteraryVignettes.java`, 277) Return null for these places, or keep only the part that points: Lookout "The binder is on the desk."; Work Print "There is a rental card on the counter."; Polybius "The black cabinet keeps no table."; Deer Road "There is a triangle in the trunk."; Vacant "The van is at the curb."; Last Swimmer "The cover is still on its reel."; the other nineteen null (Feet Up, Dare, Lookout, Deer Road, the pool and others already have their rules on a paper in the room).
- Lines in the House's own voice speak in game controls, server words and quest instructions. (`labyrinth/MotherOfStrays.java`, 606) Say what the thing is like and leave the hand to the reader, as "It is light enough to drag" does for a chair; about seventy lines, most of them in the older stories.
- Lines that tell the reader what nobody there could know, or how the story is counted. (`labyrinth/FoyerEncounter.java`, 105) Cut each back to what the reader can see from where they stand: "You left the road." About a dozen lines.
- Small slips of grammar and punctuation, a crossword that does not cross, and a story shown by its internal id. (`labyrinth/HotelVignette.java`, 268) "One place remains" at the hotel's desk; letters that cross in LowryReading's puzzle 31 and five blanks in 32; the story's own title in FinaleController (LiteraryTexts.accountTitle).
- British spelling and words in text that is meant to be American (one list). (`labyrinth/StaircaseProse.java`, 43) One pass over the strings and the language file, with a word list for the quick job; the names of things in en_us.json and the staircase's metres (StaircaseProse) first. The stories that stand in Britain keep theirs.

Waiting for a ruling, not listed here: what crosses into a story ([NEVER_IN_AUDIT.md](NEVER_IN_AUDIT.md)), and the questions at the end of the page.
