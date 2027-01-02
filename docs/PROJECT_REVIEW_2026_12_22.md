# The project as a whole, 22 December

The owner asked for a review of the project. This page says how it was done, what the project is now, what is good about it, what
I think is wrong, in the order I would deal with it, what 0.4.826 mended, and what waits for the owner. It follows
[November's](PROJECT_REVIEW_2026_11_10.md), whose eight points are answered at the end. The faults found and not yet mended are in
[a list of their own](PROJECT_REVIEW_2026_12_22_LEFT.md).

## How it was done

- Everything written since 0.4.768 was read, area by area. That gave 139 faults.
- Then the whole project was read nine times over, each time for one kind of risk: what runs on the reader's own computer, pictures
  and tests, words, the way through the House, how it plays, building, what a careless or unkind player can do, starting and
  stopping, and the standing rules. That gave 115 more.
- All 273 places were built the way play builds them, and a new case looked each one over for things hanging in the air, half a
  door, plants on ground that cannot hold them and whatever changes by itself once nobody touches it.
- All 111 stories, and a good many of the halls, were photographed and looked at: 207 faults, from a wall across the way out to a
  stool set back to front.
- Each fault was checked against the code before it went on the list, and the mends have cases that failed before them.

What was not done: nobody played the House through from the letter to the end, nothing was measured with four readers at once, and
the times below come from the clocks in the code and a reckoning of how doors are dealt, not from play.

## What it is now

| | 10 November | 22 December |
|---|---|---|
| Java | 1,670 files, 243,000 lines | 2,427 files, 434,000 lines, 113,000 of them tests |
| The `labyrinth` folder | 839 files | 1,296 files |
| Places | 234 | 273 |
| Witness stories | about 86, 65 needed | 104, 33 needed |
| Game cases | 1,263 in 22 jobs, 55 minutes | 3,343 in 38 jobs, about an hour |
| Textures and sounds | 4,380 and 524, drawn by 273 tools | 9,056 and 877, drawn by 362 |
| Documents | 505, about 800,000 words | 927, about 1.9 million |
| README | 256 KB | one page; the old one is the [release log](RELEASE_LOG.md) |
| The jar | 32 MB | about 59 MB |

## What is working

- **The stories.** Tether, Whitefall's nineteen days and the evening at the club are the best of the new ones. The pictures found
  nothing wrong with Stillness, the way out, Zampano's courtyard, the cold room, the Night Collection, the lodging house or Your Own
  Light.
- **The newest halls are the best halls.** The Soft Landing, the fire doors, the flooded room and the Rainward Fence each have one
  thing to do with the hands, and it is worth doing. Shaking the wire to call the thing away from a friend is the best verb for two
  readers in the mod.
- **What a reader's computer sends is not trusted.** All 32 kinds of message are checked for place, distance and state. No way was
  found to double a thing or to reach what is somebody else's.
- **The art is the mod's own.** Of 4,096 new files since November, none borrows an older picture.
- **It is light.** One reader in a story costs a server about 1 of the 50 milliseconds in a tick. The dearest, the elk carcasses,
  takes 6.
- **A fault gets a case first.** It is the reason so many mends could be made in a few days without breaking what was there.

## What I think is wrong, in order

### 1. The first story comes too late, and the way to it is thin

The House stands about an hour in at best, and its first hallway opens after about two hours and twenty minutes. By that reckoning the
first story is behind about the 24th door and the tenth somewhere between the 72nd and the 109th, and of every hundred doors sixty to
seventy lead to a plain hall with nothing in it to do. Three hours of play give a new reader one story, or none.

This is the owner's own worry, that the mechanics are too sparse. The House's hands and the hall pieces are the right answer to it.
The next steps I would take:

1. Weigh the eighteen older hazards 3 where they now weigh 1 against 6 or 7 for the newer ones. They are finished work that almost
   nobody meets.
2. Start the count of depth at 4 for a reader who has been through the porch. It saves them about a quarter of an hour, where
   patience is thinnest.
3. Give the halls the verbs the stories already have: where you look (thirteen stories, four halls), standing still, weight on
   boards, a draft that says when, steps to be followed by ear.
4. Play one evening with the playtest log on and see whether the reckoning is right.

### 2. Nobody had ever gone second

Readers were tested coming in together, reading together and staying alive. What the next reader finds after the first has finished
was tested nowhere. In a dozen stories the answer was that it could not be finished: the one key, tape, tube or axe had gone with
whoever was there before, or the room had rebuilt itself over its own way out. One mistake closed seven more for good, and nights
two to four of The List could not be reached at all. The multiplayer audit called fourteen rooms each reader's own that are not.

They are mended, and the audit is put right. `SecondReaderTests` is the start of the missing kind of case. Two kinds are still
missing: a server stopped in the middle of a story, and two readers in one room on different visits.

### 3. The pictures still find what the cases cannot

This was the first point in November. A case now walks every place, and it found some thirty-five faults on its first round. It cannot
tell whether a place looks right. The pictures could: a wall across the elk fan's way out, a cabin with no way in for a reader whose
first bed is underground, land that ends in a cut edge, windows full of blue sky. Many of the 207 have the same few causes, and
those are worth one mend each:

- outdoor land that stops where its fence does;
- a sky that never takes the color of the haze under it, so far hills look cut out of paper;
- the wall behind the front door, filled in with plain blocks and seen from outside;
- the little building a reader arrives in, standing in a field as a bare box.

*Since then:* 0.4.827 took the second of these ([the sky](SKY_0_4_827.md)). The pictures themselves had a hole in them. They were taken
before the rooms got their last pass of dressing, so nothing that pass set down wrong was in them; the owner saw it in the elk fan's
room. All 111 stories have been photographed again as they stand in play, and the case that walks every place has rules now for what
floats, what hangs on nothing and what stands free in the floor ([the furniture](DECOR_0_4_827.md)).

*And what neither of them asks:* in 0.4.830 the owner said the Lake House was glitched, from the tunnel to the dive. It was worse than
that. Since October 13 nobody could have finished it: the way from its front door to the room that every ending needs was walled up. The
cases had set their readers down in that room, and I had photographed the shore and left it at that. It has been played since, with real
keys, by one player and by two, and put right ([the Lake House](LAKE_HOUSE_0_4_830.md)). How a body gets from the door to what a story
needs has been asked since in 108 of the 111 stories, of what their tests click on; in the other three there is nothing a hand has to
come to. In seven more nobody got as far as the story goes: [the God of the Pitt, the Polaroid Trail and the Repair Visit](ON_FOOT_0_4_849.md),
[the Winchester house, and the cave of the preserved dead](HATCHES_0_4_850.md), where there was rock behind the door and nobody got in at
all, and [State Route 9 and Feet Up](FAR_DOORS_0_4_851.md). The far doors of the halls were asked about as well, and several were shut.
Two more things have been asked everywhere since: what becomes of somebody who [quits the game in the middle of a story](LEFT_BEHIND_0_4_852.md)
and comes back, and of everybody who is somewhere in the House [when another brings it down](ONCE_IT_HAS_COME_DOWN_0_4_853.md). The mends of the
first were then gone through once more by somebody else, with [friends in there meanwhile and a server that has stopped](ALREADY_THERE_0_4_854.md),
and so was [what is laid behind a door](LAID_THE_RIGHT_WAY_0_4_855.md), where the gravel of one yard had fallen away under whoever came by it.

### 4. The words still teach

The owner asked for fewer stories that feel like tutorials. After the first paper of 22 of them a gray line gives away the rule or the
answer, mostly in the paper's own words. About forty of the House's own lines name a control or a rule. Taking them out
is the cheapest improvement on this page, and it is next.

### 5. The code is harder to change than it was

`labyrinth` is one folder of 1,296 files. 18,392 lines are longer than 200 characters, and the longest is 13,616. About 4,900 saved
keys are bare strings, and nothing checks that a key somebody reads is a key somebody writes. None of it needs a rewrite. A story's
files can move into a folder of their own when they are next touched, and a check of the keys is a small tool.

### 6. Before anyone else plays it

- `preloadVignettes` builds every story and every hall as soon as the House stands. It was made for testing and is still on by default.
- A world made with an older build gains only the places it lacks. Nobody else should start a world to keep yet.
- The novel's own poems and letters are in the jar word for word, and many stories are named for living authors' work.
- The tests ship inside the jar (569 classes, about a ninth of it), and the mod's own page in the game has no picture and no link.
- No build has a tag. `main` stands at a green commit, and that is the only stable copy.

## What 0.4.826 mended

- **The server no longer stops for seconds** while the House builds ahead. The longest single stop had been seven.
- **All 273 places come out whole.** Things that hung in the air, half plants, fields that dried out and pale seams between blocks
  are gone. At four house heights in ten, four rooms stood inside the great staircase and could not be entered. They stand elsewhere
  now, in old worlds too.
- **The next reader** finds what the last one used up, in some twenty stories.
- **A mistake is not the end of a story.** The List is dealt until its four nights are over, the six uncanny rooms are dealt again,
  and a story stepped back out of stays behind its door.
- **Nobody is there twice.** A room that came back before its people had them made again.
- **Nothing is lost at the front door or at the end.** The drawers in the front hall cannot be broken or burned, and take a reader's
  things only where the manor ends. A lost weapon does not end the last fight, the journal survives it, and nobody is left inside
  when the House comes down.
- **Whitefall, People Lights, He Did It, A Good Night Out and the street stories** say only what happened to the reader they are
  talking to, and a blow, a beating and a death each cost what they should.
- **Three readers can empty the flat together** on Moving Day.
- **On the reader's own screen:** the moon and stars come out as light at dusk, menus fit every window, nothing flashes with
  Distortion Effects at nothing, and every sound, setting and death has its words.
- **The build** runs its cases in five parts at once and asks every drawing tool to check itself.

## For the owner to decide

1. Whether the repository should stay open to everybody while the novel's text is in it. *Decided on December 24: it is to be private.*
2. Whether People Lights is one evening shared by whoever is there, or one each. *Decided on December 24: shared, by up to four (0.4.830).*
3. Whether the manor should also change if nobody sleeps in one of its beds. Karen's letter is the only thing that says so.
4. The steps under point 1: the older hazards' weight, and the count of depth.
5. The crossings in [NEVER_IN_AUDIT.md](NEVER_IN_AUDIT.md), eight more of them now.
6. Whether the Shallows means to call every reader a boy, and whether five stories mean to have a pet called Biscuit.
7. Where the sixth reader of a party of six sits in Until Evening. There is no free chair, and they wake through Ro.
8. Whether somebody who joins after the House has come down should be given anything. They now get no letter.

## November's eight points

| | Then | Now |
|---|---|---|
| 1 | The tests pass and the game is still broken where you look | Partly closed: a case walks every place, and places are built as play builds them. The pictures are still ahead of it. |
| 2 | Breadth is outrunning finish | Worse: 39 more places, 18 more stories. |
| 3 | The Witness ending gets longer with every story | Closed: 33, whatever is added. |
| 4 | "Verified" means little at this pace | Half: runs are named in the documents, and nothing is tagged. |
| 5 | There is no stable copy | Closed, if `main` goes on moving only to a green commit. |
| 6 | The code is hard to change safely | Worse, by the numbers under point 5. |
| 7 | The documents cannot be read any more | Partly: one page for a player and one log. There are still 1.9 million words. |
| 8 | Before anyone else plays it | Open, but for playing alone, which now works. |
