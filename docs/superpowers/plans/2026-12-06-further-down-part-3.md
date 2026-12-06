# Further Down, part 3 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The dog's collar tag carries the name of one of the reader's own named pets, read on their own computer from their other
saves, with an off switch, as 0.4.784.

**Architecture:** A plain reader (`labyrinth/PetNames`, no client classes) walks a saves folder's entity region files with
`RegionFile` and returns the names of named, tamed animals owned by one UUID, within a cap. The client runs it once in the background
at login for the local player (`client/PetNameReader`), skipping the save being played, unless the new client setting is off. A hand
on the tag sends the reader `HouseTagPayload(here)`, where `here` is the name of one of their own named pets loaded in this world (or
empty); the client shows the line from its own name first, then `here`, then the blank tag. No name ever goes from a client to a server.

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest (`the_oldest_house_house_read`).

**Spec:** `docs/superpowers/specs/2026-12-06-further-down-design.md` (section "The pet's name on the collar tag", decision 5).
Parts 1 and 2: `docs/FURTHER_DOWN_0_4_782.md`, `docs/FURTHER_DOWN_0_4_783.md`.

## Global Constraints

- The names never leave the reader's computer: nothing read from their saves is sent to any server. The server sends only `here`.
- The reader runs on the reader's computer, in the background, ahead of time, with a cap: at most 8 saves (most recently played
  first), 64 region files a save, 32 MB a file, 3 seconds in all.
- Fallback order: other saves first, then the reader's own named pets in this world, then the tag scratched blank.
- The off switch is a client setting beside the screenshot reader's (`the_oldest_house-client.toml`); off, nothing is read and the
  tag falls back as above.
- The blank tag's line stays `A collar tag. The name has been scratched off.`; with a name it is `A collar tag. It says: <name>.`
- The hall still never writes to `HouseRead.seen`. No voices. American spelling, plain words, they/them.
- Never set "Ready" or call `LiteraryVignettes.ready`.

## Review Focus

1. A save that is corrupt, half-written, locked by another game, or from an old version (no `entities/` folder): the reader skips
   it and goes on; nothing is thrown into the game. (Task 1 test: `aBrokenRegionFileIsSkipped`.)
2. A name with formatting codes, JSON text, or hundreds of characters: the tag shows plain text, at most 24 characters. (Task 1 test:
   `petNamesComeOutPlain`.)
3. Pets owned by someone else, unnamed pets, and named animals nobody tamed are never read. (Task 1 test:
   `onlyTheReadersOwnNamedPetsAreRead`.)
4. The world being played is not one of the "other saves" when the reader is in single player. (Task 1 test:
   `theSaveBeingPlayedIsSkipped`.)
5. A reader on a server with none of their pets loaded and nothing on their computer gets the blank tag, not an empty name. (Task 2
   test: `theTagIsBlankWithNoPetAnywhere`.)

---

### Task 1: Reading named pets from saves

**Files:** Create `labyrinth/PetNames.java`; create `gametest/PetNameTests.java` (namespace `the_oldest_house_house_read`).

**Interfaces:**
- Produces: `PetNames.read(Path saves, @Nullable String skip, UUID owner, Cap cap): List<String>`; `record Cap(int saves, int files,
  long bytes, long millis)` with `Cap.DEFAULT=(8,64,32<<20,3000)`; `PetNames.plain(String customName): @Nullable String`.
- [ ] **Step 1: Write the failing tests** (each writes a temp saves folder with `RegionFile` chunks holding an `Entities` list):
  - `onlyTheReadersOwnNamedPetsAreRead`: a wolf owned by the UUID named `"Biscuit"`, a cat owned by another UUID named `"Tom"`, an
    unnamed wolf owned by the UUID, a named horse with no owner: `read` gives `["Biscuit"]`.
  - `theSaveBeingPlayedIsSkipped`: saves `a` (Rex) and `b` (Biscuit): with `skip="b"`, `["Rex"]`.
  - `theMostRecentlyPlayedSaveComesFirst`: `a` modified before `b`: `["Biscuit","Rex"]`; the cap's `saves=1` gives `["Biscuit"]`.
  - `aBrokenRegionFileIsSkipped`: a save whose `entities/r.0.0.mca` is 100 random bytes beside a good save: the good save's name, no
    exception; a save with no `entities` folder is skipped.
  - `petNamesComeOutPlain`: `plain("{\"text\":\"Bis\",\"extra\":[{\"text\":\"cuit\"}]}")=="Biscuit"`, `plain("\"§cRex\"")=="Rex"`,
    `plain` of a 100-character name has 24 characters, `plain("\"  \"")==null`.
- [ ] **Step 2: Run them; they fail** (no `PetNames`).
- [ ] **Step 3: Implement.** Saves are the folders of `saves` by `level.dat` last-modified, newest first, minus `skip`; region files
  are `entities/*.mca`, `DIM-1/entities/*.mca`, `DIM1/entities/*.mca` by name; each chunk read through
  `RegionFile.getChunkDataInputStream` and `NbtIo.read`; an entity counts when it has an `Owner` int-array UUID equal to `owner` and a
  `CustomName` whose `plain` is not null (`Component.Serializer.fromJson` with `RegistryAccess.EMPTY`, then `getString()`, then
  `ChatFormatting.stripFormatting`, trimmed, cut to 24). Every `IOException` or `RuntimeException` skips that file. Stop at the cap.
  Names are kept once each, in the order found.
- [ ] **Step 4: Run them; they pass.**
- [ ] **Step 5: Commit** "Further Down: reading the reader's named pets from their saves".

### Task 2: The tag says the name

**Files:** Modify `labyrinth/HouseReadHall.java` (`use` for `COLLAR_TAG`; `ownPet`; `tagLine`), create
`network/HouseTagPayload.java`, modify `network/HouseNetwork.java` (protocol `"221"`), create `client/PetNameReader.java`, modify
`opening/KarenClientConfig.java` (`PET_NAMES`), `gametest/FurtherDownTests.java` (the dog's test follows), `gametest/PetNameTests.java`.

**Interfaces:**
- Consumes: Task 1's `PetNames.read`, `Cap.DEFAULT`.
- Produces: `HouseTagPayload(String here)` (play to client); `HouseReadHall.ownPet(ServerPlayer): String` (a named, tamed animal
  owned by the reader in any loaded level, alive, by `plain` of its name; "" for none); `HouseReadHall.tagLine(@Nullable String mine,
  String here): String`; `PetNameReader.name(): @Nullable String`; `KarenClientConfig.PET_NAMES` (`readPetNames`, default true).
- [ ] **Step 1: Write the failing tests.**
  - `theTagLineTakesTheReadersOwnNameFirst`: `tagLine("Biscuit","Rex")=="A collar tag. It says: Biscuit."`,
    `tagLine(null,"Rex")=="A collar tag. It says: Rex."`, `tagLine(null,"")=="A collar tag. The name has been scratched off."`.
  - `theTagCarriesAPetFromThisWorld`: a wolf tamed by the test player and named `Rex` in the test level; the tag out (as the dog's
    test brings it) and clicked: a `HouseTagPayload("Rex")` in the reader's packets and no chat line from the server.
  - `theTagIsBlankWithNoPetAnywhere`: no pet: `HouseTagPayload("")`.
  - Part 1's `theDogBarksScratchesAndWhines` (the click at line ~470) expects `HouseTagPayload("")` instead of the server's line.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.** `use` sends the payload for `COLLAR_TAG` (the ball and the card unchanged). The client handler shows
  `tagLine(PetNameReader.name(),here)` on the action bar. `PetNameReader` starts once per login (`ClientPlayerNetworkEvent.LoggingIn`)
  on a daemon thread when `PET_NAMES` is on, reading `gameDirectory/saves` for the local player's UUID, skipping the integrated
  server's save folder name; `name()` is the first name, or null while reading, when off, or with none. Turning the setting off
  clears the kept name.
- [ ] **Step 4: Run every `FurtherDownTests` and `PetNameTests` method and the quiet rooms' methods; then `compileJava`.**
- [ ] **Step 5: Commit** "Further Down: the collar tag says a name".

### Task 3: The docs and the build's counts

**Files:** Create `docs/FURTHER_DOWN_0_4_784.md`; modify `README.md` (0.4.784 candidate, 0.4.783 previous, 0.4.782 earlier),
`docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`, `gradle.properties` (`0.4.784`), `.github/workflows/build.yml`
(`PetNameTests.java` in the quiet-room job's count).
- [ ] **Step 1:** Write the doc (what part 3 adds, where it reads and what it never sends, the off switch, its calls, its testing)
  and the entries.
- [ ] **Step 2:** Run the quick gate, every `FurtherDownTests`, `PetNameTests` and quiet-room method, and the architecture case at 6g;
  all pass.
- [ ] **Step 3: Commit** "Further Down: the docs for part 3" and push.
