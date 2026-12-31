# Versions, phases and releases

This page is the rule book for version numbers. It says what a version number means, when the number
changes, what the letter at the end stands for, and what a release is.

## The version format

A version is `MAJOR.MINOR.PATCH` followed by one phase letter, for example `0.1.0a` or `1.0.0r`.

- `MAJOR.MINOR.PATCH` follows [Semantic Versioning](https://semver.org/). Before `1.0.0`, `MINOR` goes
  up every time a finished slice of work reaches `main`, and `PATCH` goes up only for releases that
  contain fixes and nothing else.
- The letter is the development phase the mod is in (see below). It changes only when the mod crosses
  from one phase into the next, and the numbers never restart when it does.
- Every mod in the J's Tech Series carries the same version while the series is in lockstep (until the
  core library reaches its own `1.0`).

The version lives in one place, `mod_version` in `gradle.properties`. The jar name, the mod metadata
and the in-game mod list all read it from there.

### Development builds

A jar built from any commit other than the tagged release commit is a snapshot and says so:
`0.2.0a-SNAPSHOT.6a288a7`, where the last part is the commit it was built from. The mod loader orders a
snapshot below its release and above the previous release, so a development jar can never be mistaken
for, or override, a released one. The tagged release is built with `-Prelease`, which drops the suffix.

## Phases

| Phase   | Letter | Begins when                                                                    |
|---------|--------|--------------------------------------------------------------------------------|
| Alpha   | `a`    | Now. The first numbered version, `0.1.0a`, is alpha.                          |
| Beta    | `b`    | Computing is complete, Industrial is at least half done, Space has started.    |
| Delta   | `d`    | Space is at least half done, Transport and Warfare have started.               |
| Gamma   | `g`    | Transport and Warfare are at least half done.                                  |
| Release | `r`    | Computing, Industrial, Warfare, Transport and Space are complete: `1.0.0r`.    |

The remaining modules of the series (Agriculture, Civil Works, Robotics, Geology, Oceanics) come after
`1.0.0r`, in the `1.x.yr` line.

What the words in the table mean, so that a phase change is a checkable fact and not a feeling:

- **Started**: the module exists as its own mod in the series and its first vertical slice is on
  `main`, playable end to end and covered by tests.
- **Half done**: every module keeps a closed list of milestones split into two halves; a module is half
  done when the whole first half is playable. For Industrial the halves are the tier ladder: tiers T0 to
  T4 of T0 to T9.
- **Complete**: every milestone of the module's current design is implemented, with its entries in the
  in-game manuals (its own manual and its chapter of the series' Technical Reference) and its test
  battery. For Computing this means the network, the operating systems and programs, storage,
  autocrafting and the servers, in the three hardware eras that exist today (Vintage,
  Legacy, Standard); the later eras are milestones of later phases, because they only make sense once
  Industrial and Space feed them.

The phase letter is decided at the release that satisfies the gate, and the changelog entry for that
release says which phase begins.

## When a version starts and ends

- A version starts when the branch for its slice opens: `mod_version` is bumped on that branch right
  away, so every jar built from it is a snapshot of the coming version, and the cycle takes its codename
  (see below).
- In the same commit, what the last release brought to each mod's API stops being new: the `stable` line
  of each file in `core/src/test/resources/api/` moves up to the API version that release shipped, and the
  `@ApiStatus.Experimental` marks on those parts come off. The API test names every mark to take off
  (`docs/API.md` says why the marks are there).
- A version ends when the branch merges into `main` (a recorded merge) and the merge is tagged
  `v<version>`. That tag is the release.
- Fixes made on `main` between slices are `PATCH` releases, tagged the same way.

## Names and codenames

Every development cycle has a codename, and every release that brings more than fixes has a name.

- The codename belongs to the cycle. It is the chemical element whose atomic number is the cycle's place
  in line, so the codename alone says which cycle it was: the first was Hydrogen, the third Lithium. A
  cycle takes its codename when its branch opens, and no codename is ever used twice.
- The name is the title of the release, given when the cycle ends and what it brings is known, such as
  The Programming Update. It heads the version's section of `CHANGELOG.md` and titles the GitHub release.
- A `PATCH` release belongs to the cycle of the version it fixes: it keeps that codename and has no name
  of its own.

| Cycle | Codename  | Version | Name                   |
|------:|-----------|---------|------------------------|
| 1     | Hydrogen  | 0.1.0a  |                        |
| 2     | Helium    | 0.2.0a  |                        |
| 3     | Lithium   | 0.3.0a  | The Programming Update |
| 4     | Beryllium | 0.4.0a  | The Booting Update     |
| 5     | Boron     | 0.5.0a  | The Start Me Up Update |
| 6     | Carbon    | 0.6.0a  | The Cryptobro Update   |
| 6     | Carbon    | 0.6.7a  | The Tetric Update      |
| 7     | Nitrogen  | 0.7.0a  |                        |

## Cutting a release

1. Merge the slice into `main` with a merge commit, once the Build workflow is green on the branch.
2. Confirm `mod_version` in `gradle.properties` is the version being released, and run the Nightly
   workflow by hand on that commit, every set of mods: a release goes out only when it is green.
3. Move the `Unreleased` entries of `CHANGELOG.md` under the new version and date, followed by the
   release's name when it has one (`## [0.3.0a] - 2026-09-13 - The Programming Update`). The section
   opens with the cycle's codename, and notes a phase change if the release crosses a gate. A long part is
   parted by subject, each under a `####` heading. `Fixed` lists only faults the release before it had. The
   API part comes last and says the version each mod's API reached. Add the name to the table above. Then run
   `./gradlew changelogs`, which writes each mod's own changelog (`core/`, `computers/`, `industrial/` and
   `space/CHANGELOG.md`) from the series' one, and commit what it writes.
4. Tag the commit `v<version>` (for example `v0.1.0a`) and push the tag.
5. The tag starts the Release workflow. It checks that the tag and `mod_version` agree, builds the jars
   with `./gradlew build -Prelease`, takes the version's section of `CHANGELOG.md` as the notes and drafts
   a GitHub release, titled with the version and the release's name when the section heading gives one,
   with each mod's jar attached, named `<mod id>-<minecraft version>-<version>.jar`
   (`jscore-…`, `jsc-…`, `jsindustrial-…`, `jsspace-…`). The `tests` subproject's jar is a development
   tool, never a release: it is not attached, not offered, and not to be installed by anyone.
6. Keep a copy of the jars in a local `releases/` folder (ignored by git); every version stays there.
7. Review the draft and publish it.

## Checks

Every push runs the Build workflow: it compiles every mod, runs the unit tests, checks that each mod's
changelog is what the series' changelog makes of it, regenerates the data of every mod and fails if the
result differs from what is committed, and runs the GameTests twice: beside the mods every development
run carries (JEI, Mekanism, AE2, Refined Storage, CC: Tweaked) and with no other mod at all, since each of
those is optional. A short client smoke test opens what players open most (a machine's screen, the recipe
viewers, the manual, a computer's desktop and prompt, a monitor in the world) with EMI and the
performance mods beside the series.

The Nightly workflow runs every night on `main` and on demand from the Actions tab, on any commit: the
GameTests beside every mod at once, and the client tests, which open real game windows, once for each
set of mods a player may have beside the series: the usual ones, EMI, REI, the performance mods
(Sodium, Lithium, FerriteCore, ModernFix, ImmediatelyFast, EntityCulling), a modpack's usual mods
(JourneyMap, Xaero's maps, FTB Chunks, Sophisticated Backpacks, Curios, Waystones, Simple Voice Chat,
Distant Horizons) with Akashic Tome, a shader pack through Iris, and all of them together. Each shard
keeps its report, screenshots and logs on the run.
