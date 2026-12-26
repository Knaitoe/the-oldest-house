# What the December review left open

The faults the review of 22 December ([the page](PROJECT_REVIEW_2026_12_22.md)) confirmed and 0.4.826 did not mend. Take a line out when it is mended. Line
numbers are as of the review and will drift. 0.4.827 took 59 lines out ([the furniture](DECOR_0_4_827.md), [the sky](SKY_0_4_827.md)).
0.4.830 took 22 ([the version](TOGETHER_0_4_830.md)), 0.4.832 three ([the cabin](OLD_CABIN_0_4_832.md)), 0.4.834 eight ([the log](RELEASE_LOG.md)),
0.4.835 five ([the building](BUILT_A_LITTLE_AT_A_TIME_0_4_835.md)), 0.4.836 40 ([mistakes in the building](PLAIN_FAULTS_0_4_836.md), [winds and
currents](WINDS_AND_CURRENTS_0_4_836.md)) and 3 that were not faults when they were looked at again, 0.4.837 the last twelve plain faults of the pictures
([what was drawn again](PICTURE_FAULTS_0_4_837.md)), 0.4.838 17, most of them the bare box a door stood in ([what the doors stand in](ARRIVAL_HOUSES_0_4_838.md)).

## In the code and the words

The worst first.

- Twenty-five older stories print their rule or their solution in chat the moment their paper is read. (`labyrinth/LiteraryVignettes.java`, 277) Return null for these places, or keep only the part that points: Lookout "The binder is on the desk."; Work Print "There is a rental card on the counter."; Polybius "The black cabinet keeps no table."; Deer Road "There is a triangle in the trunk."; Vacant "The van is at the curb."; Last Swimmer "The cover is still on its reel."; the other nineteen null (Feet Up, Dare, Lookout, Deer Road, the pool and others already have their rules on a paper in the room).
- Lines in the House's own voice speak in game controls, server words and quest instructions. (`labyrinth/MotherOfStrays.java`, 606) Say what the thing is like and leave the hand to the reader, as "It is light enough to drag" does for a chair; about seventy lines, most of them in the older stories.
- Lines that tell the reader what nobody there could know, or how the story is counted. (`labyrinth/FoyerEncounter.java`, 105) Cut each back to what the reader can see from where they stand: "You left the road." About a dozen lines.
- Small slips of grammar and punctuation, a crossword that does not cross, and a story shown by its internal id. (`labyrinth/HotelVignette.java`, 268) "One place remains" at the hotel's desk; letters that cross in LowryReading's puzzle 31 and five blanks in 32; the story's own title in FinaleController (LiteraryTexts.accountTitle).
- British spelling and words in text that is meant to be American (one list). (`labyrinth/StaircaseProse.java`, 43) One pass over the strings and the language file, with a word list for the quick job; the names of things in en_us.json and the staircase's metres (StaircaseProse) first. The stories that stand in Britain keep theirs.

Waiting for a ruling, not listed here: what crosses into a story ([NEVER_IN_AUDIT.md](NEVER_IN_AUDIT.md)), and the questions at the end of the page.

## In the pictures

Every story was built and photographed. What is listed is what the pictures show and the code confirms, by place. The first group
look unfinished, the second are matters of taste.

### Unfinished

- **BARN_WELL**: The wood on the bank is not mixed, as its comment says it is; its front rows repeat. (`Landscapes.java`, 138) Take each from its own higher bits: the kind from (seed >> 7) % 4, the height from (seed >> 10) % 4 and the step from (seed >> 13) % 4.
- **BLY_ROUTE**: A slot one block high and four blocks wide is open over each of the two middle linen cupboards. (`BlyManor.java`, 78) Carry the partition's cornice across x 5..8 on both sides at y 4, z -20.
- **BORRASCA**: From the grass behind the street the shops' backs are blank boxes with flat, bare plank roofs, plain beside their careful fronts. (`BorrascaShops.java`, 100-118) Add a back door, a small window, a stove pipe or a few crates to each shop's back.
- **CLOSING_HALL**: A flat, blacker square one block big shows at eye height in the west ash wall, right over the squeeze that is meant to stay hidden until the hall closes. (`ClosingHallSite.java`, 82) Lay that ceiling only for x -9..-5, so the wall's face stays ash.
- **DEER_ROAD**: The field's wire fence is a row of loose iron rods and lone wooden posts with nothing strung between them. (`DeerRoadSite.java`, 93-95) Set the bars and posts joined north and south, or use a proper field-fence block.
- **DEER_ROAD**: Behind the drainage gate's headwall a bare, square box of raw dirt two blocks high stands on the shoulder, hard against the road. (`DeerRoadSite.java`, 86) Start it east of the shoulder, step its sides down, and put grass and brush on it.
- **DEER_ROAD**: From the driver's seat the steering wheel has no spokes. (`DeerCarMesh.java`, 127) Run the hub back to the dashboard (as BackseatCarMesh.java:108 does) and add two spokes to the ring.
- **DEER_ROAD**: Rain falls through the car's roof onto the seats and floor for the whole drive. (`DeerRoadClient.java`, 27) Draw no rain in the columns under the car's roof while the reader is seated in it.
- **ELK_CARCASSES**: The rest of the crew's site is plain blocks. (`ElkCarcassMap.java`, 760-763) Use real pipe and toilet fittings, and set the step at y 3 or leave it out.
- **FALLOW**: At both ends of the scene the two telephone wires stop in the middle of the sky, eight blocks past the last pole, and the road and wheat stop at a cut edge a reader can walk up to. (`FallowSite.java`, 153-163) Shift the poles so the last ones stand at x -56 and 56 (or stop the wires at the last pole), and raise a low bank across the road's two ends.
- **GRAVITY_DRIFT**: Bare and repeated. (`LabyrinthHazards.java`, 42-44) Finish them the way HazardMaps.java:38 finishes its rooms: add them to PaintFinish.shellOf with their terracotta and stone, and call PaintFinish.finish at the end of each builder.
- **GROWING_THINGS**: The upstairs hall is a big bare box, seven by fifteen, with blank walls and nothing in it but the stair rail, between rooms that are furnished. (`GrowingThingsSite.java`, 217-237) A runner on the floor, a hall table or linen chest, and a few pictures.
- **HOLY_RABBIT**: From the woods the drag trench is a sheer, straight, bare white wall four blocks high and about 85 long. (`LiteraryRooms.java`, 238) Slope snow blocks and layers down from the outer faces so they read as drifts.
- **LAST_ORDERS**: The wall of bottles behind the bar reads as bookcases. (`generate_last_stop_assets.py`, 226-248) Redraw the shelf picture with fewer bottles, a clear neck on each and dark back showing between them, or stand separate bottles as the club's bar in GOOD_NIGHT_OUT does.
- **LAST_ORDERS**: The dark paneling along the bottom of the walls runs round three sides and stops at both corners of the door wall, which is bare planks from floor to ceiling. (`LastOrdersSite.java`, 90-91) The same two rows on the door wall, leaving out the doorway.
- **LAST_ORDERS**: The cue rack by the pool table is two bare fence posts on end, alone in the middle of the floor, with no cues. (`LastOrdersSite.java`, 151-152) Hang a drawn cue rack on the wall or on the end of a booth, or take the posts out.
- **LAST_SWIMMER**: The sign over the way to the pool, the first thing a reader sees, should say LAST SWIM and reads "LAST SHIM" or "LAST SHIN". (`draw_swimmer_art.py`, 66) Draw this sign at 32 by 32 with a W and an M five dots wide.
- **LINE**: The opening words say a line is knotted round the doorframe and runs off into the dark, but there is no frame, no knot and no line. (`LineSite.java`, 70) Two dark wood posts and a lintel at z -7, and a short length of line knotted round the post by the tag and running a block or so into the dark.
- **LINE**: From the hall a reader can make out the floor and pale columns far into the space, while the words on the screen say there is nothing to see at all. (`Line.java`, 135) A close black fog for a reader in the hall as well.
- **LISTING_HALL**: The ship's handrails do not run along the hall. (`HazardMaps.java`, 47) Give the rail's unused second stage the same model turned a quarter, with the matching shape at HazardBlock.java:51, and set that stage on line 47.
- **LITTLE_LONGER**: The shop's front door is a solid plank door with iron bands, though trying it says "Through its glass the street goes on in the rain" and Rowan looks out through the door's glass. (`LongerSite.java`, 139) A shop door with glass in it.
- **NOT_YET**: In the mending room three walls have the ward's dado and paint, and the fourth, the one with the doorway, is bare riveted machine casing. (`NotYetSite.java`, 192-193) Line x -11 (MEND_E+1) the same way before the doorway is cut at 194.
- **OFF_SEASON**: The painted horizon and far sea stop dead at the corners; the side walls are plain night sky right down to the sand. (`GuestSite.java`, 80-81) Carry the horizon row (y -1) and the far-sea rows (y -3..-2) along both side walls.
- **OTHER_PLATFORM**: At each end the tunnel is a solid wall with a black hole three wide and three high, while the train that comes out of it is five wide and five high. (`PlatformSite.java`, 105-106) Open y -2..3, z -10..-6 at x -23 and 23, and lay the black tunnel_mouth the same size at x -24 and 24.
- **PEOPLE_LIGHTS**: The driveway has no way in. (`PeopleLightsSite.java`, 161) Leave the hedge out at x 9..14 and set a wide shut wooden gate there.
- **PINEHOOK**: Small: in the woodshed by the door one piece of chain stands on end on the firewood, with a gap of a block between it and the roof. (`PinehookSite.java`, 181) Add a second chain at (-3, 3, -1).
- **PITT**: The rocky rim round the moor is a straight wall with regular teeth every three blocks. (`PittCave.java`, 86) Take the heights from Landscapes.noise and let the inner line wander by a block or two.
- **PRESERVED_CAVE**: The hanging stones are strings of up to four separate small tips, one under another, instead of one long stone that narrows to a point. (`VignetteArchitecture.java`, 253-255) Set the thickness down the run: base, middle, frustum, tip.
- **ROOM_ABOVE**: The bed upstairs is two pillow ends set corner to corner, with two headboards and no foot, so the two holes in the ceiling show two halves of a bed that do not belong together. (`RoomAbove.java`, 211-212) Make it one double bed: head pieces (stage 0) at (1,3,-30) and (2,3,-30), foot pieces (stage 1) at (1,3,-31) and (2,3,-31).
- **SECOND_PERSON**: The long east wall of the flat's hall and sitting room is bare outside brick, while every other wall is papered. (`SecondPersonSite.java`, 129) Lay the paper at x 3 for the flat's floor as well.
- **SLEEPING_KING**: The hearthrug is six small identical rugs, each with its own gold border. (`KingSite.java`, 389-390) Draw the rug as six pieces of one rug, and take the square out from under the chessmen.
- **STATE_ROUTE**: The padlocked gate does not stand in line with the fence. (`StateRouteSite.java`, 92-94) Give the gate a model of its own in the fence's line, or set a post on each side of it.
- **THE_LIST**: Pale cubes of wall siding stand in the dark shingles at both gable ends of every pitched roof in town, one on every second course, like missing teeth. (`TheListSite.java`, 380) Set a double shingle slab there, as the same line already does over the long walls.
- **THE_LIST**: Single clumps of leaves hang loose beside the mesquite trees, touching neither the trunk nor the rest of the crown on any side. (`TheListSite.java`, 1161) Keep an outer clump only when a side neighbor nearer the trunk is kept too.
- **VACANT_POSSESSION**: The street is a box. (`VacantSite.java`, 95) A low wall or a hoarding across each end with the black of the evening above it, or a house front with windows like the one on the far side.
- **VACANT_POSSESSION**: In the downstairs hall the ceiling is bare floorboards over most of its length, with a patch of the paler new boards round the bulb. (`VacantSite.java`, 101) Give the hall its own plaster ceiling one row lower (y -2) with the bulb one lower, and line the two stairwell cells with plaster again.
- **WHISTLERS**: The cab's stovepipe leaves through an open hole in the roof. (`LookoutTower.java`, 239) End the pipe at y 24 under the roof and start it again at y 27 above it, leaving both roof blocks in place.
- **WHISTLERS**: The broken fence round the clearing is a ring of single posts. (`LookoutTower.java`, 141-146) Fill the corner cell between neighboring posts in each run, or lay short straight runs of three or four posts.

### Taste

- **FLOORBOARDS**: The washstand is shut in behind the writing desk. (`VignetteInteriors.java`, 46) Give the washstand a spot with open floor in front of it, for instance (-5,0,-1) if that is free.
- **GOOD_NIGHT_OUT**: The wall of dark trunks that closes the woods reads from the back lot as a flat-topped black slab standing over the trees. (`ClubSite.java`, 268-269) Break up the top edge and put leaves in front of it.
- **GROWING_THINGS**: The gatepost with the Saturday list is smooth gray-brown under a warm spruce picket, so one post changes wood halfway up. (`GrowingThingsSite.java`, 126) Draw it with the spruce plank texture.
- **HOTEL**: The laundry is mostly bare floor and blank wall beside the richly dressed guest corridor: three washing machines at one end, two linen shelves and two barrels at the other, and one small table alone in the middle. (`HotelRooms.java`, 300-305) A drying line with sheets across the room, a wash trough, and a basket or two by the machines.
- **KAREN_ROOM**: The dark paneling on the side walls stops one block short of each corner. (`KarenRoom.java`, 40-41) A corner piece with both panels.
- **LAST_ORDERS**: The far end of the counter turns toward the wall and stops one block short of the back bar. (`LastOrdersSite.java`, 116-118) One more counter piece at (10,0,-18).
- **LEFT_RIGHT**: The woods round the salt are a flat-topped, ruler-straight box of leaves six blocks high, unlike the ragged woods along the road. (`LeftRightRoad.java`, 121-126) Vary the tops as forest() does along the road.
- **MARSH_SUPPER**: The dining room and kitchen walls are the same white siding as the outside of the house. (`MarshSupperSite.java`, 256) Line the inside of the outer walls with the same wallpaper.
- **MINIATURES**: The long window at the end of the room, where the eye goes first, looks onto a flat gray sheet right behind the glass. (`LiteraryRooms.java`, 190) Set the backing deeper and darker, or use panes that glow.
- **MINIATURES**: The long workbenches have legs under every block, so each one stands on a thicket of legs. (`VignetteInteriors.java`, 68) Corner, edge and middle pieces, as the farm table in MARSH_SUPPER has.
- **OTHER_PLATFORM**: The notices and the timetable hang with their bottom edge on the floor, at shin height. (`PlatformSite.java`, 39-41) Hang them at y 1.
- **PELL_HOUSE**: Three blocks of straw-colored lawn are left like a hole in the paving by the letterbox. (`PellSite.java`, 165-171) Pave the three blocks.
- **PINEHOOK**: The "bags" on the porch are a bare cube of brown wool and a square of green carpet. (`PinehookSite.java`, 269) Use the scene's own duffel, bag or suitcase pieces instead.
- **PLAIN**: Woodland ferns, brown mushrooms, mossy and gray boulders and fallen spruce trunks lie on the desert's baked earth and look out of place among the thorn trees. (`SceneDressing.java`, 308-309) Leave PLAIN out of the general ground cover, or give it dead bushes and red stone.
- **POLAROID_TRAIL**: From outside, the cinema is a huge bare dark box with nothing to say what it is. (`PolaroidSite.java`, 173) Add a marquee, a few poster frames or a stepped top to the south front.
- **SECOND_PERSON**: From the door, the street tree's crown covers the end of the launderette's sign, so it reads "LAUNDERET". (`SecondPersonSite.java`, 136) Set the sign one block farther west, at x -6.-4.
- **STOREROOM**: The first line of the scene says "you can see the line of light under it" of the door at the far end, but the door shows no light at all. (`Storeroom.java`, 99) Lay a thin glowing strip at the foot of the door on the hall's side, or drop that half of the sentence.
- **USHER**: One of the dead trunks in the tarn stands a single block in front of the east corner tower and covers its lower window from top to bottom, so it reads as a post leaned on the wall. (`UsherHouse.java`, 143) Move that trunk to about (12,-3,-8), clear of the windows.
- **WHALE**: The mail slot, which the scene needs, is half hidden from the door behind its own OUTGOING MAIL sign. (`WhaleInstitute.java`, 79-80) Move the post and the sign to the far side of the slot, (6,0..1,-8), and draw the sign's stub in the rail's enamel.
- **WHEEL**: The hall's front door, the first thing the reader looks at, has one plain dark block over it set flush in the striped paper and no posts beside it, while every numbered door in the house has a full white frame. (`WheelHouse.java`, 161) Dark oak posts at (-1,0..2,-7) and (1,0..2,-7).
- **WHISTLERS**: The cords that let the blinds down are one block long, stand at knee height and hang from nothing, a bare stretch of wall above each one. (`LookoutTower.java`, 93) Carry a thin cord up the wall to y 23 and draw a rolled blind on the top panes.
