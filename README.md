# This House Has Ghosts in It

A horror mod for Minecraft Java Edition 1.21.1 on NeoForge. A house appears near your home. It is larger inside than out, and one morning there is a hallway where there was a wall.

It is in private development; nothing here is a public release.

## Playing it

- **Install.** NeoForge 21.1.251 or later for Minecraft 1.21.1, then the mod jar in `mods/`. On a server, the clients and the server must run the same version of the mod. The day must pass by itself: with the game rule `doDaylightCycle` off, the letter and the House never come.
- **The opening.** Settle in: three days and two nights in your own bed. A letter and a photograph of your home arrive; a dog, Hillary, turns up the morning after; the morning after that the House appears nearby, and she leads you to it.
- **The manor.** Live with it. Things change between mornings. A room appears between two rooms; then a hallway opens where there was a wall.
- **The halls.** Behind the hallway the House deals doors. Most lead to ordinary halls. Some lead to rooms with a story in them, borrowed from books and films and told from inside; each has its own way to end and its own account to read afterwards. Deeper in, the halls turn to stone, and a great staircase goes down.
- **What you bring.** What you carry in from outside is kept for you in the drawers by the front door. Food, light and the House's own things stay with you.
- **Your journal** arrives with the letter. You write in it; now and then the House writes back.
- **Endings.** Three. The hardest is the Witness: an account of a third of the House's stories, across more than one kind.
- **With friends.** Your doors, your progress and your account are your own. Some stories are shared by whoever comes in together; the rest have rooms enough for a reader each.

## What the House keeps about you

What you do in five quiet rooms becomes a guess at your age, your hair, how you dress, who you are drawn to and what home was. The guesses are kept only in the world's save, are not written to the playtest log, and are not sent to any other player's client, with one exception: if your own skin does not look human, the House gives you a body chosen from them while you are inside, and every player there sees it. Your client tells the server only whether your skin's face looks human. Whoever runs the server can read the save. Three options in the config's `read` section turn it off: `readReaders` for all of it, `readDrawnTo` for that one guess, and `houseBodies` for the body.

## Running it for others

`/ghosthouse` (permission level 2) brings the House, moves its days on and opens its doors for testing; every command is listed in [the release log](docs/RELEASE_LOG.md#development-commands). The options are in `the_oldest_house-house-server.toml` in the `config` folder; a copy in a world's `serverconfig` folder takes its place in that world. One of them, `preloadVignettes`, is on for testing: it builds every story as soon as the House stands, which costs time and about 400 MB of disk. Turn it off for ordinary play.

## Building it

Java 21 and Gradle 9.2.1. `gradle build` makes the jar; `gradle runGameTestServer` runs the native cases (over an hour, 6 GB of memory); `gradle runClient -PfontSmoke` draws the client's checks. Textures, models and sounds are made by the tools in `tools/`, and CI runs each with `--check`.

## Where things are written

| | |
| --- | --- |
| [Release log](docs/RELEASE_LOG.md) | What each version changed, newest first, and the development commands |
| [Design document](docs/DESIGN_DOCUMENT.md) | What the House is meant to be |
| [Designs and plans](docs/design) | The larger pieces, before they were built |
| [Project review, December 22](docs/PROJECT_REVIEW_2026_12_22.md) | What was found, what was mended, what is left |
| [Multiplayer audit](docs/MULTIPLAYER_AUDIT.md) | What is shared in each story and what is each reader's own |
| [Neighbors](docs/NEIGHBOURS.md) | Living beside other mods |
| [Release checklist](docs/VIGNETTE_RELEASE_CHECKLIST.md) | What a new story needs before it is dealt |
