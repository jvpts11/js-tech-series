# Changelog of J's Space

Every change to J's Space, newest first, taken from the series' changelog
([CHANGELOG.md](../CHANGELOG.md)), which records each change once with the mods it concerns and keeps
the releases before 0.5.0a. This file is written from it by `./gradlew changelogs`.

## [Unreleased]

J's Computers gains the Exa era, artificial intelligence, quantum computers, databases and websites of your own,
addresses and names for every computer, 95 notebooks and a dozen more operating systems.

Each part below is ordered by subject. "Fixed" lists only what was wrong in 0.6.9a: a fault of something new in this
version, mended before it came out, is not told. The API, for whoever builds on the mods, comes last.

### Changed

#### The world
- The lander's ascent stage carries a tenth more than the trip home from the Moon needs. Two minutes of boil-off
  left it unable to come back.

#### Manuals and languages
- Every page of every manual was read again beside the game and rewritten where it
  was wrong or left something out.
- The Portuguese of the manuals and of the game was written again, in Brazilian
  Portuguese as a player speaks it: crafting, craftar and crafting table.

## [0.6.9a] - 2026-12-23

Codename: Carbon.

## [0.6.8a] - 2026-12-13

Codename: Carbon.

## [0.6.7a] - 2026-12-10 - The Tetric Update

Codename: Carbon.

## [0.6.6a] - 2026-12-08

Codename: Carbon.

## [0.6.5a] - 2026-12-08

Codename: Carbon.

## [0.6.4a] - 2026-12-07

Codename: Carbon.

### Added
- Akashic Tome: every manual of the series, the Technical Reference, the Guide to
  Operations and its seven books, Plant Drawings and the Mission Handbook among them, goes into an Akashic Tome when
  crafted with it, as the tome takes other mods' books, so one tome can hold them all.

### Fixed
- Flight: a ship whose wing reached over land still loading no longer stops dead in the air, as if it had
  flown into a wall, and falls; it waits where it is until the land is loaded, as it already did for the land ahead of
  its nose.
- Shipyard: a ship seated in the dock in the tick its doors were opening no longer leaves the dock open for
  good; the doors close behind it, as they do for any other ship.

## [0.6.3a] - 2026-12-06

Codename: Carbon.

## [0.6.2a] - 2026-12-06

Codename: Carbon.

## [0.6.1a] - 2026-12-05

Codename: Carbon.

## [0.6.0a] - 2026-12-05 - The Cryptobro Update

Codename: Carbon.

### API
- Versions: at this release J's Core's API is at version 113, J's Computers' at
  version 23, J's Industrial's at version 1 and J's Space's at version 19. The entries below say what each version
  brought.
- The promise: J's Space's API is at version 1, in `dev.jstech.space.api`, experimental. For now it holds
  only its number, `JsSpaceApi.VERSION`; each registry an add-on adds to (worlds and their generators and modifiers,
  landmarks, rocket parts, starship sections, kinds of satellite and probe, what can be discovered of a world) joins
  it with the model it holds, raising that number. Its photo is `core/src/test/resources/api/space.txt`.
- The tabs of its advancements: J's Space's API is at version 2. `SpaceAdvancementTab` names the three
  tabs, `LEAVING_THE_EARTH`, `THE_MOON` and `MARS`, with each one's root, which an add-on hangs its own advancements
  under. Experimental.
- The world model: J's Space's API is at version 3. `SpaceWorld` is a world's data (its name, its system,
  its dimension, the generator that shaped its ground, the modifiers laid over it and its width), `SpaceWorlds` the
  worlds by id, declared in code or written by a data pack under `data/<namespace>/jsspace/worlds/`, and
  `WorldGenerators` and `WorldModifiers` the processes that shape them, each `IWorldGenerator` giving a world's ground
  as a density function and its surface as rules, each `IWorldModifier` laid over them. Experimental.
- What can be known of a world: J's Space's API is at version 4. `WorldProperties` registers the
  properties, each a `WorldProperty` with its name and whether a crew needs it known to land. Experimental.
- Landmarks: J's Space's API is at version 5. `SpaceLandmark` is a world's landform of its own with its real
  name, its kind, its place by longitude and latitude and its radius in degrees, and `SpaceLandmarks` registers them,
  a data pack's files in `data/<namespace>/jsspace/landmarks/` winning over a declaration; a world's generator lays
  those declared on it. Experimental.
- Life support: J's Space's API is at version 6. `SpaceSuit` is a pressure suit, its four pieces, the air its
  tanks hold and the cold and heat it stands, registered in `SpaceSuits`, which says the suit a body wears whole;
  `SuitModule`, a suit's module, what it does (more air, radiation stopped, light), the piece it fits and how much,
  registered in `SuitModules`; and `WorldDangers` lists each world's `WorldDanger`s. Each takes a data pack's files,
  `data/<namespace>/jsspace/suits/`, `suit_modules/` and `dangers/`. Experimental.
- Visors: J's Space's API is at version 7. A suit module may be a visor lowered over the helmet's own, worn
  for its look, `SuitModule.Kind.VISOR`, its amount how strongly it tints the view through it. Experimental.
- Rocket parts: J's Space's API is at version 8. `RocketPart` is a part of a rocket, what kind it is (an
  engine, a tank, a separation ring, a capsule and the rest), its diameter of 3, 5, 7 or 9 blocks and the one on its
  top, its height and whether it is built in layers, its mass, the propellant it holds, its engine's thrust and
  specific impulses at sea level and in a vacuum, its seats and its tier; registered in `RocketParts`, which takes a
  data pack's files, `data/<namespace>/jsspace/rocket_parts/`. Experimental.
- Propellants: J's Space's API is at version 9. `Propellant` is what a rocket burns: the materials of J's
  Core's catalogue it is made of, each in the state it is carried in and its share of the mass, the specific impulse a
  good engine gets of it in a vacuum, and whether its halves light on touching; registered in `Propellants`, which
  takes a data pack's files, `data/<namespace>/jsspace/propellants/`. Experimental.
- Rocket kits: J's Space's API is at version 10. `RocketKit` is the kit of blocks a rocket part is built of
  and where each goes, its layers from the bottom drawn in letters with the block each letter stands for, the layer a
  part built in layers repeats, the one layer it is when built a single layer tall, and the foot it stands on over an
  engine; registered in `RocketKits` by the part's id, which takes a data pack's files,
  `data/<namespace>/jsspace/rocket_kits/`. Experimental.
- Starship parts: J's Space's API is at version 12. `ShipPart` is a part or a module of a starship: what kind
  it is (`ShipPartKind`), the class of ship it is for (`ShipClass`, which gives the room its hull has for modules),
  where it goes (`ShipPlace`: the nose, along the spine, the tail only, behind the spine's end, at the wings' root, on
  wings that carry nacelles, along the sides, round the ship or under it), its length along the spine, the room a
  module takes, and whether it holds an airlock or, for wings, carries nacelles; registered in `ShipParts` by id, which
  takes a data pack's files, `data/<namespace>/jsspace/ship_parts/`. Experimental.
- Starship kits: J's Space's API is at version 13. `ShipKit` is the kit of blocks a starship part is built of
  and where each goes on the ship: its pieces, each set from a place on the ship (`ShipKit.Anchor`: the part's own
  section, the joint behind the cockpit, the wings' root or the spine's end), its layers drawn in letters with the
  block each letter stands for, and mirrored to the ship's other side when it is a pair; registered in `ShipKits` by
  the part's id, which takes a data pack's files, `data/<namespace>/jsspace/ship_kits/`. Experimental.
- Starship finishes: J's Space's API is at version 14. `ShipFinish` is a finish a starship is painted in,
  chosen apart from its parts, a part's model in it painted by the finish's own texture of that model; registered in
  `ShipFinishes` by id, which takes a data pack's files, `data/<namespace>/jsspace/ship_finishes/`. Experimental.
- Starship makers: J's Space's API is at version 15. `ShipMaker` is a maker of starship parts, which gives
  each of its parts its shape and, to one a player goes into, its interior; registered in `ShipMakers` by id, which
  takes a data pack's files, `data/<namespace>/jsspace/ship_makers/`. `ShipPart` gains its `maker`, by id, written in
  a part's file as `maker`. Experimental.
- Starship parts' figures: J's Space's API is at version 16. `ShipPart` gains its `figures`, a
  `ShipPart.Figures` of its mass, the thrust of its main engines, the lift of its air engines, the power it makes or
  takes and the crew it seats and beds, written in a part's file as `figures`; `ShipMaker` gains its `mark`, the key of
  three letters a builder shows of it. Experimental.
- Wings' figures: J's Space's API is at version 17. `ShipPart.Figures` gains `wing`, the weight a part's
  wings hold up at `WING_SPEED`, 20 metres a second, in the overworld's air at sea level, more as the square of the
  speed and less in thinner air; written in a part's file as `wing`. Experimental.
- Gear that rolls: J's Space's API is at version 18. `ShipPart` gains `rolls`, whether a part of gear rolls
  on wheels, on the land and a runway, where feet stand where they come down; written in a part's file as `rolls`.
  Experimental.
- A world with no level to ask by: J's Space's API is at version 19. `SpaceWorlds.anywhere` is the world of a
  name wherever it is known, for what has no level at hand, as a manual's figures: the server's data packs, else those
  the player's game was sent, else the declared. Experimental.

### Added
- A ship's floor pulls its crew, however it is turned and out in space too: got up from the helm in flight,
  pitched, rolled or at 120 metres a second in deep space, its crew stands and walks its deck to its helm and its
  doors, carried with it, where they floated weightless and were left behind.
- The Sun is round: a disc in pixels, white at its middle and warmer to its limb, with a faint corona round
  it, in every world's sky, the Overworld's too, and in space, where the game drew a square. In the sky it gives the
  light of the game's square, no larger, and in space it stands at its true size.
- The Starship Design screen lets a ship built whole go: under the dock's lines, which say "Ship whole" in
  green once it stands whole in the closed dock, a Release ship button opens the dock round it as its flight console
  does. While the dock opens or closes, what it does stands in the button's place, and the screen says what the dock
  answered, in green as it opens, in red with the reason when it cannot.
- The Small Shipyard opens round a finished ship and closes round one taken back, so any small ship leaves
  and comes back: started from its flight console, the dock's crane rolls back along its rails to the back of the bay
  in three seconds, its hook drawn up, then a floor of Ship Pad Plates rises from under the pit to the ground's top in
  five, to meet the ship's gear with the cradle still holding the ship, and only then do the cradle's rams sink and
  its jaws fold flat into the floor, in two; then the ship is let go, standing on its own gear, never left in the air:
  on wheels it rolls out of the open front, on legs it lifts off out of the open top. A ship set down on the open
  floor and taken back has the dock close round it the same way back, the cradle holding it before the floor goes
  down. A dock just formed with nothing to build opens by itself and stands open, ready for a ship to come in; a
  design sent to it closes it for the arms to build. Nothing starts that cannot finish: the pilot is told when
  something stands in the crane's or the floor's way, and where, when a ship stands in the bay, and, before the dock
  opens, when the ship could not go, at their limit of moving structures or too big to move; a closing refused is
  tried again once a second till its way is clear. Nothing alive holds the dock: a creature or a player in the pit as
  its floor moves is hurt as by any moving block. A ship
  standing on the open floor is never dropped into the pit. A dock broken while it moves sets its parts down and
  drops its cradle's blocks; a ship that cannot go at the end has the dock close back round it, its plan kept; a
  world closed while the dock moves finishes the move when it opens again, the moving part waited for till its land
  has loaded. The ship in a closed dock has its gear stowed, coming down as the floor rises to meet it.
- The Small Shipyard's Item Port is a store with a screen: a hold of two rows of nine places a player fills
  by hand, and a chest, a hopper or a pipe fills too, which takes only the blocks the ship being built still lacks,
  no more of each than it lacks, and passes them on to the dock's arms. Its screen shows on a display across its top
  the ship, how many of its blocks are laid of how many, and each block it still lacks with what the dock and the port
  have of it, its bar, and ok once there is enough, the list scrolling under the mouse's wheel; a block the ship does
  not need, held over the hold, is refused with the reason. The Starship Design's dock panel counts the blocks brought
  to the ship, where it always said none.
- A small starship sounds as it works: its pressure doors whoosh as they slide, its airlock's outer door
  hisses open and bangs shut, its boarding stair whirs down and up, its console's switch clicks as its pilot moves the
  gear or changes the autopilot, its engines hum while it flies and roar with the throttle open, louder the more it is,
  its boost roars as it lights and its gear clatters as it goes up or comes down. Inside its hull the engines are heard
  muffled; in a vacuum only those aboard, in its air, hear any of it. A ship that meets the land too fast is heard as
  the game's own explosion; one that touches down, and the dock letting a ship go, make no sound. Every sound is a
  recording, found and chosen, each credited in the asset registry.
- A small starship's doors slide open and shut, a pressure door's leaf in half a second and the airlock's
  outer door's in a second and a quarter, where each jumped from shut to open. Its boarding stair comes down in two
  seconds and a half as the approved storyboard draws it: the bay's two doors in the belly open down as the leaf
  slides, the folded stair slides out under the sill, its first flight swings down as the other two unfold, and its
  foot stands on the land, its handrails rising last; it goes up the same way back, the bay shut before the door.
- A pressure door in the bulkhead at the front of each of a small starship's sections: it shuts and opens
  with a click, its leaf sliding into the bulkhead's wall, solid only while it is shut, the lamp over it red shut and
  green open. A ship's sections stand with their pressure doors open as it forms, its airlock's outer door shut.
- The whole of a small starship's cabin holds its crew's air: each section is a room of its own, and the air
  goes through a pressure door while it is open, the rooms either side evening out, and stops at it while it is shut.
  The airlock is a room of its own that cycles: its pump, the Airlock Cycler, draws the chamber's air back into the
  cabin before the outer door opens, all but a little, and fills the chamber again from the cabin as it shuts; an
  airlock with no pump loses its chamber's air on every passage. Its Oxygen Panel fills a worn suit's tanks from the
  cabin's air. The bunks, suit lockers and racks, standing in the blocks the hull passes through, hold the air as the
  hull does; and the flight console's reserve tops the cabin up once a gas has fallen half a kilopascal under the
  sea's air, as a cabin's pressure valve opens.
- A small starship's suit locker shows what it holds: the suit stands on its rack piece by piece, the game's own
  suit a little smaller than worn, each piece only while it is there; up to four oxygen bottles lie on the shelf over
  it; and the oxygen panel's hose reaches the suit's pack while a suit hangs there, coiled on its hook while none does.
  The locker is as deep as its wall's block, and has a place for each thing, each taking only its own: the helmet, the
  suit, the trousers, the boots, four bottles and a box for the suit's modules and patches. It opens a screen of its
  own, the locker open on the airlock's wall, an empty place showing its thing faintly and saying what it takes.
  Before, it was a chest's row of nine with the same suit always drawn in it.
- Four blocks of the starship's kit for its workshop and holds, each standing against the hull's wall and
  working as the game's own does: the Ship Crafting Table, the Ship Smithing Table, the Ship Furnace, which gives light
  while it burns, and the Ship Barrel, of 27 stacks. The holds carry their barrels along both walls, one on another
  every other row: the bay and the ramp fifteen each, the side door's hold eleven, small cargo four. A crew's
  furnaces and barrels are its own to use, as its lockers are. The Mission Handbook's page on the ship's fittings
  explains them.
- The mod: J's Space (`jsspace`) is a mod of the series, a jar of its own that requires J's Core alone, at
  the same version as every mod of the series.
- The settings of a world, `jsspace-server.toml`, none of which turns a part of the mod off: fourteen
  consequences, each on unless a server turns it off and saying what happens instead (launch damage, no launch in a
  thunderstorm, falling stages that leave craters, five failures of a rocket, cruise events, dust on Mars, naming
  hidden worlds, flames that need air, debris, and the Laser Satellite as a weapon), and three rules that start off:
  fast travel, landing only once a world's essentials are known, and J's Industrial's chains as the only path. They
  are on J's Core's settings screen, in English and Brazilian Portuguese; each is read by what it governs as that is
  built.
- Its mark and its tab: J's Space's logo, the word in the white of the Apollo rockets with a red livery band
  and a Saturn V beside it, and its square icon, in the mods list and the README; its creative tab, with the Saturn V
  on its button, shown once it holds a thing; and the night sky its advancement tabs will stand on, the Milky Way
  across a 400 by 200 sky drawn once and wide, with a 16-pixel tile of it.
- The Mission Handbook, the mod's own manual and the first thing in its tab, dressed as a crew's flight
  documents were: an off-white ring binder with the mission's emblem and its typed lines on the cover, cream pages
  typed in capitals, a tab at the edge for each section (Launch Operations, Flight, Suits, World Data and Starships)
  in its colour and lettered with its code, and the pages numbered by section (LO 2-3). It is written in Markdown, in
  English and Brazilian Portuguese, and its chapter is in the Technical Reference too.
- Its milestones: the firsts of spaceflight, in the order they happened, from the first suborbital flight,
  satellite, person in orbit, spacewalk and docking to the first starship, star and galaxy, nineteen in all. They
  belong to the team, any mod can read them, and each is knowledge a recipe can ask for; each is reached by what does
  it, as that is built.
- Its advancement tabs, on the night sky: Leaving the Earth, which opens with a player's first rocket; The
  Moon, as they first see the Earth rise over it; and Mars, as they first land there. Each shows its world's picture
  on its tab; their advancements follow with what earns them.
- The universe: twenty-six star systems in three galaxies, eighteen in the Milky Way, real stars at their real
  distances from the Sun, five in Andromeda and three in Triangulum, each with its name and what shines at its heart,
  in English and Brazilian Portuguese. They are written to `data/<namespace>/jsspace/star_systems/`, so a data pack
  changes one or adds its own. Every system has a space of its own, a dimension made the first time someone gets
  there and kept with the world: empty, vacuum and with no gravity, by its rules.
- The worlds of the skeleton: the Overworld, the Moon and Mars, each a world of the Solar System made of its
  generator, its modifiers and its data, at their real widths. The Moon pulls a sixth as hard as the Overworld, has no
  air and a day as long as a month, about ten real hours; Mars pulls two fifths as hard, has a thin air of carbon
  dioxide, a sol barely longer than the Overworld's day and a year of thirteen sols.
- The skies and the light of the worlds, as J's Core's sky files of their dimensions: the Moon's black, with
  no air for clouds and its stars bright; Mars' butterscotch, with blue sunsets, thin clouds, a haze of dust and a sun
  that looks smaller and gives less light from half again as far; and every system's space black and starry, its sun
  always up since nothing turns under it.
- Orbital mechanics, as real ones work at the game's scale: an astronomical unit is 30,000 blocks of a system's
  space and the Earth's year a week of Overworld days, so each planet keeps its real pace and the launch windows come
  round as they really do, Mars about every five real hours; a launch out of the window costs more delta-v, up to
  twice from the worst place; a trip is shortened by the delta-v spent on it; a rocket's delta-v is Tsiolkovsky's and
  it lifts off only when its thrust beats its weight on the world it stands on.
- What a team knows of each world: ten properties, from its orbit and position to its samples, each known by
  a share that only grows; a world's share known is their mean, and a world known whole reaches the milestone. A probe
  goes only where the orbit is known, and a crew lands only where what kills there (the atmosphere, the temperature,
  the radiation, the gravity and the relief) is known, unless the server lets crews land blind. Every team knows the
  Overworld whole and the places of the Moon and Mars from its sky.
- The blocks of a round world lie on its sphere: X is the longitude and Z the latitude, its spawn at the middle
  of its near side. Each world is the Overworld's border wide times its width over the Earth's (the Moon about 27%,
  Mars 53%), fixed as it first loads, and half as tall, its border at the middle of its far side and at its poles.
- Where a player who dies on another world comes back, in this order: their bed there, if it stands in a
  sealed room with air; else the cabin of the module they landed in, if it is still whole and has air: the landing
  marks the place in it each of its crew sat or stood as it touched down, and they come back to that place wherever
  the module stands now; else home, in the Overworld.
- Dust on Mars, a setting of `jsspace-server.toml`, turns Mars' dust storms off: off, none comes, an operator
  cannot start one, and one blowing ends.
- J's Space has no recipes yet in this release: everything in it is taken from the creative menu, J's Space
  tab, so it is played in creative, as the Mission Handbook says on its first page.
- The way home from the Moon costs little: from its orbit to the Overworld about 900 m/s, as Apollo's burn
  home was, braking in the Overworld's air at the end, where the way there costs 4,100. A rocket on the Moon's ground
  goes home with some 2,600 m/s.
- The lunar lander's ascent stage brings its crew home: it carries a heat shield to brake in the Overworld's
  air and parachutes to come down under, as a capsule does, and 2,600 kg of propellant, enough to climb off the Moon
  and burn for home. A rocket can fly from the Overworld to the Moon's ground and back in one launch.
- A stage spent in a system's space, emptied by a transfer or a capture, comes loose with the puff of its
  ring and is gone, having no world under it to fall to. A lander lets go every stage under its descent stage as its
  landing begins and comes down alone on its legs, the landing burning its descent stage.
- The Solar System's space, drawn: the Overworld, the Moon and Mars are round bodies in their places, each
  kept still so whatever is built in its orbit stays over it, drawn at the screen's own resolution with a smooth
  outline and the texels of their maps, read from a smaller copy the farther they are. The Sun lights them smoothly
  from where it stands: relief from their height maps, a soft line of dawn, a warm dusk and a glow of air on the limb
  where there is air, and the night side in the deep tone of its night. A planet's poles stand square to the Sun, its
  north leaning up from the level, so what is over it looks on its northern middle latitudes, with the day towards the
  Sun and the night away from it, and it turns once a day; the Moon keeps its near side to the Overworld a quarter round from the Sun, so it sees the Overworld half lit
  and the Overworld sees it gibbous.
  The Overworld is never the Earth: its continents, biomes, mountain ranges and polar caps come from the world's seed,
  of which the server sends only a number made from it, and the game's own clouds wrap round it in bands that drift at
  their own pace, with their shadows on the ground. The Sun is the game's square, as big as in the Overworld's sky,
  and the stars shine by day, crowding along the Milky Way. The worlds are grand: the Overworld a sphere 3,000 blocks
  in radius, every other in proportion to its width, the Moon 18,900 blocks from it and the Sun 4,500 in radius. A
  planet and its moons make a region of the space round it, from inside which they are seen as spheres; from outside,
  as Mars is from the Overworld and the Overworld from Mars, a planet is a bright point of its colour, larger than any
  star, and it grows out of its point into its sphere as one comes into its region.
- The skies seen from the ground: the Overworld stands still in the Moon's sky, high in the north over the
  middle of the Moon's map, lower the farther one goes, on the horizon a quarter of the way round and hidden on the
  far side, the same sphere as in space, its phases following the Moon's hour, its texels as wide as the game's
  moon's; the Sun's hour follows the longitude on the Moon and on Mars; the Moon's sky is black, its stars shining by
  day; in Mars' butterscotch sky Phobos rises in the west and crosses it twice a sol, at its real size a bright
  oblong a few pixels long, darker on its side away from the Sun; Deimos is a slow point of light like a star; both
  outshine the stars; and the Overworld is an evening star beside the Sun.
- The way up to space with no loading screen, for players and for rockets and ships alike: seven hundred
  blocks over a world's build limit it becomes its system's space. On the way up the loaded land goes on, out to the
  horizon, in a far map of the real ground as the world's own generator makes it, its mountains standing in relief
  block by block, painted in the blocks' own colours as each biome tints them, its coasts and snow lines where its
  heights put them; the game's clouds go on to the horizon, drifting as they do, and a haze like the game's fog
  thickens with the distance, so the loaded land melts into the far one with no seam. The sky turns navy and then
  black, the stars come out, and from halfway up the eye rises faster as the ground bends into the world's sphere,
  then slower again near the top, so the world falls away and settles rather than shooting off; there the real ground
  melts under a veil of haze into the world's painted sphere, never seen through, and the line is crossed with the
  very picture the space shows. Each place of a world arrives at its own
  spot of the low orbit, laid out like a map of the world, so a station built there stands over its base; going down
  through the floor of the low orbits shows the climb's own pictures on the way and comes back down over the same
  place, high over the ground. Every other passage between the Solar System's worlds and its space shows no loading
  screen either, however it is made, a command such as `/execute in jsspace:moon run tp` included: the last picture
  before it stays on the screen until the ground where the player arrives is there, never a world with nothing in it.
  Each world is climbed out of under its own air: the Overworld's haze and veil are blue, Mars' are its butterscotch,
  its sky deepening from its own colour, and the Moon, with no air, has no haze, no veil and no cloud, its ground
  sharp out to the horizon under a black sky; the clouds over the far ground are each world's own, in its colour and
  as thick as its sky has them. On a world whose sky has a haze of its own, the loaded blocks below are drawn under
  the climb's haze rather than lost in a flat fog.
- The ground of the Moon and of Mars, in a row of its own in the mod's tab: the Moon's Highland and Mare
  Regolith, its Anorthosite and Mare Basalt, and the Icy Regolith of its craters of eternal shadow; Mars' Martian and
  Hematite Regolith, its dark Basalt Sand, the Water Ice of its polar caps and the Dry Ice over them. Martian Basalt
  comes in three blocks, faceted, in columns and pocked by gas bubbles, and Mudstone in three, the grey of Gale's
  lakebeds, the buff of Jezero's delta and dusted red, each with a top of its own. The regoliths and sands dig with a
  shovel and fall as sand does, the rocks and the Water Ice, frozen as hard as rock, drop themselves only under a
  pickaxe, and the Dry Ice and the Icy Regolith break with anything.
- The ores of the Moon and of Mars, twelve in the rocks of those worlds: the Moon's ilmenite, its titanium and
  its oxygen, in the Mare Basalt and the Mare Regolith, its armalcolite, tranquillityite and merrillite, the phosphate
  of KREEP's rare earths, in the Mare Basalt, and the native iron of meteorites in the Highland Regolith; Mars'
  hematite in the Martian Regolith and the Mudstone, its magnetite and olivine in the Martian Basalt, and its jarosite
  and gypsum, the proofs of its old water, in the Mudstone, the gypsum in white veins. Each breaks under a pickaxe into
  its raw mineral. Those six rocks are host rocks any mod can lay its own ores in.
- Loose stones, a decoration of a few small stones lying on the ground, never a whole block: Mare Basalt
  Stones of the Moon's maria, Anorthosite Stones of its highlands, and Martian Basalt Stones, the vesicular basalt
  strewn over Mars' plains. They lie in one of four arrangements, turned as chance has it, are walked through, break
  at once to be picked up, and go with the ground under them; none is left floating where a crater or a lava tube's
  skylight cut the ground away after it was laid.
- The ices of Mars off the Earth: Water Ice, warmed, melts into water only in a sealed room full of air, and
  anywhere else, in a vacuum or in Mars' thin air, turns straight to vapour and is gone; Dry Ice, warmed, turns to
  gas wherever it lies, even in a sealed room, giving the room its carbon dioxide share by share, a cubic metre's
  worth, some 35,000 moles, until it is gone; the Icy Regolith never thaws by itself. Ice is warmed by air above
  freezing round it, a sealed room's, or by a bright light beside it.
- The Moon's ground, as its sphere shows it from orbit: the maria low and dark where its map has them, mare
  regolith over mare basalt, and the bright highlands of highland regolith over anorthosite round them; Tycho a great
  crater at its place, its bowl, its rim and its central peak, in its young ejecta; the craters of eternal shadow
  round its poles, their floors of icy regolith. Six biomes of its own: Mare, Highlands, Polar Craters, Rille, Young
  Crater and Lava Tube Skylight, the rilles winding through the maria and the lava tubes running under them, craters
  by the thousand, fresh ones bright, loose stones of basalt and of anorthosite strewn over the ground, and veins of
  ilmenite with armalcolite and tranquillityite, of KREEP's merrillite and of the native iron of meteorites. Tycho is
  the first landmark of the worlds. The far map seen climbing from the Moon is painted in its regoliths. Its maria,
  its highlands, its young craters and its poles lie where they lie on the real Moon, and inside them its biomes vary
  every few thousand blocks: a mare cut by rilles here, holed by skylights there, splashed by a young crater
  elsewhere, the highlands by young craters; `/locate` finds each of its biomes from anywhere on it.
- Mars' ground, as its sphere shows it from orbit: the low smooth north and the old cratered south either side
  of the dichotomy, Tharsis' volcanoes standing and Valles Marineris cut where its height map has them, under a dusty
  sky. Seven biomes of its own: Northern Plains and Southern Highlands of red regolith over basalt, Oxide Plains of
  hematite regolith, Dark Dunes of basalt sand walking in crescents where its map is dark, Chaos Terrain broken into
  flat-topped blocks of mudstone where its canyons open, Lakebeds of mudstone in old craters, and Polar Caps of water
  ice under carbon dioxide frost, cut by spiral troughs. Its basalt lies in columns on the scarps and walls, pocked
  on the tops of flows and faceted below; its mudstone dusted red in the upper layers of every exposure, buff on the
  scarps and grey below. Vesicular basalt's stones lie loose on its plains, and veins of hematite, of magnetite and
  olivine, and of gypsum and jarosite lie in their rocks. Its north, its south, its dark regions, its canyons and its
  caps lie where they lie on the real planet, and inside them its biomes vary every few thousand blocks: the south's
  highlands strewn with hematite here, holding an old lake there, walked by dark dunes elsewhere; the north's plains
  by dark dunes; a dark region opened onto its hemisphere's ground; a canyon's floor an old lake. `/locate` finds each
  of its biomes from anywhere on it. Three biomes more, each at its real places: Lifeless Springs, old hot springs dry
  for three billion years at Gusev round Home Plate, at Nili Patera and in Vernal crater, and rare in the south and
  the volcanic regions, their sinter in terraces, mounds, chimneys and dry channels, Digitate Silica on the nodules as
  Spirit found it; Layered Mounds, Gale's Mount Sharp and Valles Marineris' layered deposits, light sulfate and
  mudstone beds climbing in steps among buttes and yardangs; and Spider Fields, the cryptic region by the south cap,
  its seasonal ice cut by spiders with their dark fans, the ridges of Inca City in it. Their new blocks: Silica
  Sinter, Nodular Silica, Silica Soil, Digitate Silica, Layered Sulfate and Fan Dust.
- The worlds' own ground: every block of the Moon's and Mars' ground is drawn from what the real soil or rock
  looks like, none of the game's own recoloured, in four variants that the game lays one at each block, turned at
  random, each meeting any other without a seam, so the ground is never one stamp repeated. The regoliths are fine soils of many close tones with
  chips of brighter rock and beads of glass; anorthosite is blocky white plagioclase, no longer the diorite; mare
  basalt has its pale laths and round vesicles; Mars' regolith has its dark pebbles and its hematite soil its
  blueberries; its basalt is dusted red in its cracks, its mudstone laid in thin laminae with white veins, and its ices
  cracked and pitted.
- Caves on the Moon and Mars: chambers and winding tunnels under all their ground, many of them open to the
  sky by a crack over the chamber or a mouth where a tunnel comes out, in a slope, a plain or a wall. The Moon's lava
  tubes under the maria are wider, up to twenty blocks, walled in basalt, and Mars has its own in Tharsis and the
  other volcanic regions, each under a row of skylights, the regolith that fell heaped under each in the light. Pits
  open in the Moon's maria, as Mare Tranquillitatis', their rims broken in steps, down to a hollow under the basalt,
  and smaller ones in its highlands and all over Mars; grottos open in the faces of the chaos' blocks, the layered
  mounds and the buttes of Valles Marineris and the other canyons, and tunnels wind through the water ice of Mars'
  caps under the frost, dark deep inside.
- The night skies of the Moon and Mars: the Milky Way crosses them as it does the Earth's, thick and warm
  towards Sagittarius, in clouds of stars split by the Great Rift and spotted with pink nebulae; Venus, Mars, Jupiter
  and Saturn shine from the Moon as points along the ecliptic, and before the Sun rises the zodiacal light stands over
  the east, with no glow round the Sun, there being no air. Meteors streak through Mars' night, and its dust storms
  hide its sky: regional ones now and then, some six kilometres across and some six hours long, and about once a
  Martian year a global one that covers the whole planet for a day and a half, the sky turned brown, the Sun a pale
  disc and the horizon swallowed in dust.
- The Moon's and Mars' pictures on their World Data sheets in the Mission Handbook are photographs now, the
  worlds as the system's space draws them from orbit, where they were paintings: the Moon's near side, and Mars over
  Valles Marineris with Tharsis to the west and its north cap leaning towards the eye, each with its night along the
  east. `WorldPortraits.draw` draws any of the Solar System's worlds so, alone on a clear ground, for a picture of it.
- Life support: a pressure suit worn whole lets its wearer breathe where there is no air for as long as its
  tanks hold, each second of breathing spent from them, the only clock of a walk outside, and stand any cold or heat
  within its range; empty, its wearer suffocates. Three suit modules, fitted by right-clicking them onto the piece
  they go on: Extra Oxygen, half as much air again; the Radiation Vest, which stops half the sky's radiation; and Suit
  Lamps, lighting the way. Every world says its dangers, and the sky's radiation reaches the open ground of the Moon
  at 1.4 millisieverts a day of the game and of Mars at 0.7, a dose that builds up slowly in whoever stays long.
- Sealed rooms on other worlds: on the Moon, on Mars and in space the game's glass and doors, its iron door
  too, do not stand a room's air held against the thin air or the vacuum outside, and burst as the room is filled;
  whole blocks of stone and rock hold it. Torches, lanterns, candles and campfires go out where the air holds too
  little oxygen to burn, in a vacuum, in Mars' air, in a room whose air runs short: a candle or a campfire is left
  unlit, and a torch or a lantern falls as an item with a puff of smoke. A new consequence in `jsspace-server.toml`,
  Flames need air, lets them burn anywhere.
- The lunar suit, after Apollo's A7L: the Lunar Helmet, hard and white with its smoked visor in its frame, its
  hinges, its red stripe and its lock ring closing it under the chin; the Lunar Suit with its bearings, convolutes,
  sleeves and gloves over the wearer's arms and hands, the chest module with its
  connectors and hoses, and the life-support pack on its back with its hatch, vent, lamps, purge unit, antenna and
  bottles; the Lunar Trousers and the Lunar Boots. Worn whole it is a pressure suit with half an hour of air in its
  tanks that stands the cold of the lunar night and the heat of its noon, and armour as leather is. The Gold Visor, a
  module for the helmet worn for its look, is lowered gold over its visor, and the view through it is a little gold.
- A suit's air is breathed for real: worn whole where the air round cannot be breathed, the suit gives its
  wearer the pure oxygen of its tanks at the quarter of a bar the A7L held, and takes nothing from the room; where the air
  can be breathed, the wearer breathes it and the tanks are spared, so the helmet comes off in a room with air. A hole
  leaks the tanks four times faster and thins the suit, two leave too little oxygen to breathe, and the Suit Patch
  mends one. The Oxygen Bottle holds half an hour of breathing and pours it into the suit's tanks, from the hand or
  clicked onto the suit; it fills from a sealed room's air, taking the oxygen out of it, or from any gas tank or line
  of oxygen.
- The suit's controls, its display and control module, on the HUD while a suit's chest piece is worn, drawn
  as the hazard devices are and stacked with the dosimeter: the suit's white case with its red and blue hose stubs,
  the black face with the suit's pressure on a needle from 0 to 5 pounds an inch, the time of air left, the state
  (sealed, oxygen low, holed and leaking, or open), the oxygen and carbon dioxide on bars, the O2, PSI, CO2 and FAN
  lamps, and the purge, fan and light buttons. With little oxygen left the screen's rim turns amber, holed it turns
  red, deepest at the very edge. O, until the player changes it, holds the controls up close, twice the size, over the
  world dimmed as behind an open container and with the HUD and the hand put away until they are put down, where the
  light's button lights the face. The pressure's figure is written the way the game's language writes numbers.
- Rockets of parts and stages: a rocket is a moving structure whose blocks are its parts stacked from the
  bottom up, and its stages are split at its separation rings, each carrying what is above it. Boosters, columns of an
  engine at the foot and tanks of its size over it, hang beside the first stage's engine, one, two or four, their feet
  on the deck with the core's; they come full, burn beside the core and come loose before the first stage, each pushed
  out from the core as a body of its own with a puff and a jolt, a plume under each while it burns, and fall where the
  first stage is set to go, to a fall zone round the pad when that stage comes back to a platform, having no legs; once
  burnt they stay spent. Its delta-v is summed from its
  parts by Tsiolkovsky's equation and its thrust-to-weight from its engines' thrust at sea level, so a rocket that
  lifts off the Moon may not lift off the Overworld. A tank is built in layers, as tall as it is wanted. The parts
  come in diameters of 3 and 5 blocks, all burning methalox: the sea-level and vacuum engines, the tank, the
  separation and instrument rings, the capsule, the landing legs and the two stages of the lunar lander; a part fits
  only on one of its own diameter. A rocket belongs to whoever built it and is flown by their team.
- Propellants and where spent stages go: the skeleton's rockets burn methalox, liquid methane and liquid
  oxygen in Raptor's mixture, and a rocket's delta-v comes from what its tanks really hold; an engine lights only on
  its own propellant, and what it does not burn is carried as dead weight. An engine's thrust and impulse fall from
  their vacuum values with the air's pressure, so on Mars it is nearly as good as in a vacuum. Liquids kept cold boil
  off a rocket's tanks as it stands, liquid hydrogen fastest, oxygen next, methane least, and a liquid that keeps at
  the place's warmth not at all. A stage that comes loose lands on the landing platform set for it when it has legs
  and an engine and the platform is free and wide enough, falls into the fall zone set for it, or falls anywhere in
  the world already loaded. The Landing Platform is a slab of Landing Pads three times as wide as the stages it takes,
  nine blocks for those of three and fifteen for those of five, with its terminal in the middle and its target painted
  across it; built on a structure afloat it is a floating platform, and it holds one stage at a time. A stage that
  strikes the ground leaves a crater and Rocket Wreckage that gives back a third of its blocks; with the server's
  Falling stages do damage off, only the wreckage is left.
- The rocket parts' block kits: every part is built of blocks, a kind for each real thing it has, placed where
  it goes, 44 kinds in all, each showing one detailed face on all six sides so it is known from any side while the
  part is built. The instrument ring of the wall, avionics and battery panels, access door, umbilical plate, telemetry
  antenna, cooling louvres and the guidance platform in its middle; the separation ring of its wall, retro rockets and
  ullage motors; the engine of its mount, combustion chamber, turbopump, gimbal actuators and the nozzle's walls, a
  vacuum engine's extension under them; the tank of its walls, domes, fill port, vent valve and cable raceway, as tall
  as it is built, standing on its skirt over an engine; the legs; the lunar lander's foil, engines, legs, ladder and
  cabin; and the capsule of three, 27 blocks, and of five for three crew, 49, of its heat shield, hull, windows, hatch,
  crew seats, flight computer, thruster quads, parachute bays and docking port. The crews' pressure shell holds an
  atmosphere against the vacuum, its windows and hatch too, and every block weighs its share of its parts.
- The rocket parts' formed models: a formed part is drawn round, as the real one is, each of its blocks a
  panel or piece of its own, hollow where the real part is, and no block of a kit without its piece. A tank is drawn a
  layer at a time, standing on its skirt over an engine; a separation ring raises its black interstage skirt round a
  vacuum engine standing on it; the instrument ring of five closes its adapter's four panels round a lunar lander; the
  legs, and the lunar lander's, are folded on the way up and spread to land. A capsule is drawn with its crew's cabin
  inside, the couches, the panel, the hatch in its recess and the windows at its corners.
- Live cabins: the capsules' panels and the lunar lander's cabin show the flight as it goes. The strips show
  the stage's fuel and oxidiser and how fast the rocket climbs, the attitude ball turns with its pitch, roll and
  heading, the throttle slides to its setting, the heading's tape and the mission clock in seven segments run, the
  gauges show the cabin's air and the propellant left, and the lamps light green, amber or red: the engine burning, the
  stage ready to part, the Flight Computer flying, an abort, the master alarm, the cabin's air, propellant running low,
  the parachutes, the legs and the docking port. The Flight Computer's face shows on the panel, and on the lander's
  front wall, its fail lamp lit with the master alarm. A capsule's crew lie on their couches facing its nose, looking
  up at the panel; in the lander's cabin the crew seat is a chair facing the Flight Computer.
- The Flight Computer: used, it opens its screen, the approved flat display, its keys pressed by clicking them
  or their legends. Its transfer page draws the system round the Sun with the Overworld and Mars where they stand now,
  going round as the game's time goes, the transfer's arc from where the world left will be at the next window, and
  the plan's figures: the phase now and at the window, the delta-v now and in the window, the time of flight and
  whether the rocket brakes in the air or with its engines; under it the windows' tape with now, the next window and
  how long until it opens. To the Moon there is no window. Its landing page draws the map of the world it goes to as
  the game's map item draws a world, from that world's own generator: zoom in and out, mark the spot to land on by
  clicking the map, clear it, lay the grid; the ellipse the rocket comes down in is drawn round the mark, with north,
  the scale and where the spot is. A sixth key along its top, LNCH, opens its launch page while its rocket stands on
  a mobile launcher, and the computer opens on it there: the pad's count from inside, the same count the Launch Panel
  shows, with the pad and the rocket, whether a panel works the count too, the count and the holds, the sequence, the
  go and no-go board (what the pad has none of dark, holding nothing), the tanks and what the count waits for; its
  left keys the MASTER key, the IGNITION switch with its guard, the deluge, the clamps and HOLD, its right keys COUNT,
  RECYCLE, SCRUB and LAUNCH, lit only under its cover lifted from T-10. Off the pad it closes for the transfer.
- The Rocket Hangar, where a rocket is stacked standing: one building of one size, as the Vehicle Assembly
  Building's high bay, a multiblock formed from its terminal. Its bay is 29 blocks across, 37 long and 108 high, for
  the tallest rocket it builds, 96 blocks, on its mobile launcher with the tower beside it, and the widest, 17 blocks;
  walls of light grey panels with a dark frame column every six blocks and a band every twelve, lamps up the inner
  faces of the long walls, a concrete floor laid into the ground with the crawler's two lanes of gravel down it. Its
  bay is lit through, as the VAB's floodlights light its high bay: formed, the hangar lays the game's invisible light
  blocks in a grid through the bay wherever it is empty, so the rocket is seen from its foot to its top and no
  creature of the dark is born in it; a block built there takes a light's place, a crawler leaves them behind, they
  come back where the bay is empty again, and they go when the hangar comes apart. In
  its end wall the stepped door, of Bay Door: a lower door 25 wide and 12 high for the crawler and the launcher's
  deck, a slot 17 wide over it up to 106 for the rocket and the tower; it opens by itself for a crawler going through,
  and from the Bay Door Console, pressed high on its screen to open and low to shut. Against a long wall stands the
  control room, as a launch control room: a row of consoles before windows into the bay, the Hangar Terminal among
  them, a chair at each, its back never taking a click meant for the console beyond it; the door's console at the
  row's end; a step at the back with its railing and the Rocket
  Design Table on it; the status board on the end wall; light panels in the ceiling; a personnel door in its outer
  wall and one onto the bay's floor, each opened by using it; and in its outer wall the loading dock the crane's
  blocks come in through. Along the top of the long walls run the crane's rails, its bridge across the bay's middle,
  its hoist under the bridge. As the building forms the consoles light their screens along the row, the status board
  and the table their pictures, and the chairs, the railing, the doors and the lamps turn the way the building has
  them; used, the terminal opens the hangar's design screen once it is formed, or the machine's screen, which says
  what the building still lacks. Formed, the crane and the work platforms set in the bay are drawn whole as the
  approved hangar has them: each rail a yellow box girder with its stiffeners and stencil, its steel rail on top and a
  bracket under it every eight blocks; the bridge's taller girder on the rails, two blocks wide; the hoist's trolley
  of riveted steel plates with its drum; each deck of work platforms a grated plate over an underframe of I-beams,
  hazard stripes round its edge, a hazard band, the yellow posts and rail along the edge it faces, and two struts down
  to the side away from it, the deck at its blocks' tops. Its blocks: the Hangar Terminal, the Hangar Wall Panel, the
  Hangar Frame, the Hangar Roof, the Hangar Window, the Hangar Floor, the Hangar Lamp, the Bay Door, the Control Room
  Floor, the Control Room Step, the Step Railing, the Hangar Console, the Bay Door Console, the Console Chair, the
  Rocket Design Table, the Status Board, the Personnel Door, the Ceiling Light, the Loading Dock, the Crane Rail, the
  Crane Bridge, the Crane Hoist and the Work Platform.
- The Rocket Design, the Rocket Hangar's design screen, opened at its terminal or at its Rocket Design Table:
  the hangar itself seen in 3D through its middle, from its control room's side, the rocket standing on the middle of
  the bay's floor with
  hazard stripes painted round it, and the hangar's own steel plates round it. A part is dragged from its bin, each
  bin showing the part's own model and its label card, to a green node of the rocket, where it snaps, as in Kerbal
  Space Program's editor; a part of the rocket is dragged off with those on its far side from the root, and dropped on
  another node or back on the bins to throw it away. The tools turn a part a quarter turn (R turns one being placed),
  build a tank taller or shorter, and choose the root; an engine from its bin also shows a node beside the first
  stage's engine, where it hangs one, two or four boosters at once as the mirror says, a tank dropped there stacks on
  each, and the boosters are drawn as their parts; and the snap sets how near a node a part must be let go. The right
  mouse button turns the view round the rocket, the
  wheel brings it nearer, the middle button raises and lowers it, never through the hangar's walls; Ctrl+Z and Ctrl+Y
  undo and redo. The bins sort the parts into six tabs, command, tanks, engines, rings, landers and recovery, each
  diameter shown or hidden, and the chosen part's spec sheet gives its figures. The right plate gives each stage's
  delta-v and its thrust against its weight on the world it leaves, the rocket's delta-v on a display, whether it
  lifts off, each destination with its globe, what it asks (from the Overworld: a low orbit 9,400 m/s, the Moon
  15,200, Mars 13,000) and a bar of how far the rocket gets, short in red; and its checks: a stage with propellant and
  no engine or an engine with nothing to burn, a stage's engine not at its foot, a capsule not on top or more than one,
  a lander not on top where it flies the rocket, a lander's ascent stage with no descent stage under it, nothing to
  fly it, no capsule nor lander, boosters hung anywhere but beside the first stage's engine, and a booster that is not
  an engine with tanks of its size over it, each refusing the design with its reason; too weak to lift off, taller
  than the 96 blocks a hangar builds or wider than the 17 of its door's slot, a booster widening it on its side, the
  crew's seats, the heat shield to come home
  through air, the tanks filled at the pad, each wrapped whole onto as many lines as it needs; its sign lit READY or
  NOT READY under them; saving a design with no parts, or sending one with the hangar not whole, says why. Its words
  are in the game's own letters at the interface's size, never smaller: the tools as icons, the one in use named
  after them; on the spec sheet each figure on a line of its own, its name, its value and its inked bar; the view's
  keys on a strip at its foot. The part under the mouse, a tank one layer thin as readily as a tall one, is found by
  its own model's faces and outlined in yellow by its silhouette, its name, its size and its layers beside the mouse
  with its stage and what a click of the tool does. Every change is kept by the hangar; the design is named, saved as
  one of the hangar's sixteen plans, loaded from them, and sent to the bay to be built once it is ready. Each hangar
  takes a number of its own in the world the first time it forms, and its screen's sign reads it: Rocket Hangar 1,
  Rocket Hangar 2.
- The rocket is built by its hangar's plan: once a design is sent to the bay, the hangar lays it out on the
  bay's floor, every block of every part's kit where it goes, and counts each part's blocks as they go down. A part
  forms by itself as its last block goes down, its blocks merging into its own model, round and shaped as it is drawn,
  with no terminal of its own, and comes apart, every block back, as soon as one goes; the other parts stay formed. A
  separation ring's skirt shapes the blocks of the engine standing on it, the instrument ring's adapter those of the
  lunar lander, the folded landing legs those of the tank over them. The hangar draws the formed parts, a capsule's
  cabin at rest; the Flight Computer stays a block of its own and is drawn by its capsule's panel once the capsule
  forms. In a formed capsule the crew seat is a couch. A hangar broken, or a new design sent, gives the rocket's blocks
  back.
- The hologram of the rocket being built: once a design is sent to the bay, every block still to place stands
  where it goes as a see-through ghost of itself, each part's ghosts one pale shell a little of its colour, each
  block's edges in that colour and fine lines across them as a screen has, the layer to build next glowing amber and a
  wrong block outlined in red; each part, a multiblock, has its box drawn round it in the colour of its kind, with its
  name large in that colour over its size and how far it stands (to build, the layer it is at, or formed) on a dark
  plate beside it, a leader to it from the box; and a line across the top of the screen
  names the rocket, the part and layer being built and the block that layer needs most, as "Orbital I - Tank, layer 7
  of 9 - 9 x Tank Wall". A part that forms draws its own model and leaves the hologram, which goes once the rocket is
  whole.
- The Rocket Hangar's crane builds the rocket by itself: once a design is sent to the bay, whatever the hangar
  waits for that comes in through its loading dock (from a chest, a hopper, a pipe, a conveyor or another
  mod's exporter) the crane lays where it goes, block by block at the pace of the multiblock builder, the lowest first,
  layer by layer; the port takes only the blocks the rocket still wants and no more of each, and gives back out what
  it no longer wants, as when a player lays a block by hand. A part forms as its last block goes down. Broken, the
  terminal drops the blocks its crane held.
- The mobile launcher a rocket stands on in its hangar, Apollo's way: where the bay has room for one, the plan
  sent to it lays the launcher under the rocket, sized by it, and the crane builds them together. Its deck, three blocks
  thick, stands on six Pad Pedestals three blocks tall, in two rows along its length so the crawler can come in under
  it; its length points at the bay's door. The exhaust opening through it is as wide as the rocket's foot, its
  boosters' feet with it, lined with
  Exhaust Frames, a Hold-Down Arm at each corner and three Tail Service Masts round it a third of a turn apart; at the
  deck's far end from the door rises the red umbilical tower, a block past the rocket's top, the crane's house on its
  top and the boom on the house, from just past the rocket's far side to a block past the tower's back, the hook
  hanging from it; a Swing Arm reaches out to each tank and each Umbilical Plate, the Crew Access Arm to the hatch with
  the white room at its end, and the Tower Elevator's rails, climbed like a ladder, run up the shaft from the doorway at
  the deck to the doorway onto that arm. Each part forms as its last block goes down, and comes apart as one goes. The
  deck is then drawn whole as the approved launcher is: its top and each side one picture over the whole of it (dark
  plates two blocks square with their seams and bolts, the yellow walkway line round the edge, the hazard band round the
  opening and the cleats at its corners; steel panels under a dark trim band, a stiffener every two blocks, access
  doors, vents, stencils and lamps between them), the scorched lining, the trim lip, the grating at the opening's foot,
  the clamps' housings with their jaws and chrome cylinders, the masts with their hoods and their blue, orange and white
  lines; so is the crane, its red house with its louvres, the boom's girder, the cable and the yellow hook, the aviation
  lamps on the house's corners. The tower is one great truss round its dark shaft, a banded, riveted column at each
  corner, deep girders across each face every two blocks and a dark red diagonal across it each level, leaning the
  other way the next, the grated floor every eight blocks; the shaft's wall shows its two rails, the cable tray with
  its blue, orange and white lines down the middle and a lamp every four blocks. Each arm is drawn whole from its end at
  the rocket: a swing arm's grey beam with its stiffeners and the hazard band by the tower, the hinge's column, its blue
  and orange lines along its top (and the white one to an Umbilical Plate) and the round plug with its yellow face; the
  crew access arm's grated walkway, its yellow rails and posts, and the white room at its end. The pedestals take their
  own shapes. The design screen
  draws the rocket on the launcher's deck, the launcher under it, and says whether the bay has room for one; the
  hologram names the launcher's parts. The deck is always wide enough for the crawler to come between its pedestals.
  New blocks: the Launcher Deck, the Exhaust Frame, the Hold-Down Arm, the Tail Service Mast, the Tower Frame, the
  Swing Arm, the Crew Access Arm, the Tower Elevator and the Pad Pedestal.
- The crawler-transporter that carries a mobile launcher, its tower and its rocket out of the hangar. Built
  of its kit round its Crawler Engine, as the approved crawler is (the hull fifteen blocks long and eleven wide, a
  truck four blocks long under each corner, its tracks on the ground and its leveling jacks over them, a cab two
  blocks square at two opposite corners), it forms and is drawn whole: each truck's two tracks a loop of separate
  shoes round the sprocket and the idler, the road wheels and return rollers, the frame with its guide tube and four
  jacks; the grey hull with its panels, louvres, doors, stencils, lamps and hazard band; the deck with its yellow line,
  the four jack pins in their hazard squares and the railing round it; the cabs with their glass and beacons, the
  exhaust stacks either side and a ladder. Its crawlerway is a lane of gravel under each side's trucks. A cab used, it
  goes along the crawlerway to its farther end: with a launcher centred over it, it lifts the launcher off its
  pedestals, carries it slowly to the end, sets it down there on the grid and comes back by itself; empty, it just goes
  to the other end. It takes the launcher and the rocket on it whole, an engine's nozzle hanging by the rim of its
  bell too, and nothing that only touches them by an edge or a corner. The bay doors in its way open while it passes and close once it is back; it says where the way is
  blocked, and will not take an unfinished rocket. Leaving the hangar, the rocket's plan goes to its flight computer,
  which draws its formed parts from then on. A Structure Projector shows the crawler whole, and a Multiblock Builder
  used on the projector builds it, its engine last. New blocks: the Crawler Track, the Crawler Deck, the Crawler Cab,
  the Leveling Jack and the Crawler Engine.
- The launch pad the crawler sets the launcher down on, with the real pads' rules. Its flame trench runs
  under the launcher's exhaust opening: a row of Flame Deflectors below the ground, a ridge that splits the flame both
  ways along the trench, spanning it from one wall of Trench Lining to the other. Its Pad Service Port takes water by
  pipe and J's Energy by cable, and holding a whole deluge (64 buckets, and 400 kJ for its pumps) pours it over the pad
  at ignition. A pad with neither trench nor deluge is blown apart at ignition, as Starship's first flight tore up its
  pad, unless the launch damage setting is off; and in a thunderstorm the launch panel holds the countdown. Pad
  Pedestals take their shape by themselves when three stand in a column, as on a pad built by hand. The whole pad is
  also one multiblock, which a Structure Projector shows and a Multiblock Builder builds: a square of light gray
  concrete with its corners cut, the trench dug five blocks deep along its middle and lined, a band of deflectors
  nine rows long under the pad's middle, the crawler's two lanes of gravel from its edge to where the crawler stops
  with any rocket's axis over the deflectors, and the service port by its edge. New blocks: the Flame Deflector, the
  Trench Lining and the Pad Service Port.
- The propellant depot that feeds the pad. A sphere built as a cube of Sphere Shell of odd edge from three to
  nine blocks, on a column of Tank Leg under each bottom corner, a Vent Stack on its top and a Transfer Pump on the
  ground against a leg, forms and is drawn whole as the approved one: the welded sphere in rings of white plates, eight
  legs from its equator and their braces, the vent stack. It holds as much liquid oxygen or liquid methane as a ball
  that wide, by pipe through its pump, and lets it boil away when it falls apart. The pad's service port now also takes
  liquid oxygen and liquid methane by pipe and fuels the rocket standing on the launcher over it, each tank to its
  propellant's mix, its pumps spending energy for every kilogram; the rocket's flight computer keeps what its tanks hold
  until it flies. A depot of liquid oxygen fills an Oxygen Bottle held to its pump. A Structure Projector shows the
  approved depot, nine blocks wide on legs two tall, and a Multiblock Builder builds it. New blocks: the Sphere
  Shell, the Tank Leg, the Vent Stack and the Transfer Pump.
- The Launch Panel by the pad, its console the approved LCC-1: the count in seven segments with the mission's
  clock and the holds, the sequence on its screen, the HOLD and ABORT lamps, the go and no-go board (vehicle,
  propellant, tower arms, deluge, weather, crew, range, clamps), the tanks' bars, the DELUGE and CLAMPS toggles, the
  IGNITION toggle under its red guard, the brass MASTER key, the LAUNCH button in its striped well under its cover,
  and the HOLD COUNT, SCRUB, RECYCLE T-10 and COUNT RUNNING buttons; shutting the guard disarms the ignition under it.
  It finds the launcher on its pad and its rocket, and its plate shows the pad: every pad's service port is given a
  number by its world, and a click on the plate names the pad, up to 24 characters, until it is named nothing again;
  with its key and its ignition armed and all go, COUNT RUNNING starts the count at T-60: the tower's arms swing back
  from T-42, the cover lifts at T-10, and with LAUNCH pressed the engines light at T-6, the deluge poured by the pad's
  rules, and the rocket is released at T-0; without it the count holds at T-6. It holds by itself on a no-go or in a
  thunderstorm. The count runs on the rocket's flight computer too. The count is the launcher's, one for its pad: the
  Launch Panel and the launch page of the rocket's Flight Computer both show and work it, what is done on either shows
  on both, either holds it, and a pad needs no panel, its crew counting from the capsule alone; whoever presses
  LAUNCH, at the panel or inside, owns the rocket in flight. A pad with no service port shows its deluge dark, as NONE.
  The count moves the launcher: the tower's arms, its swing arms and its crew access arm, turn on their hinges away
  from the rocket from T-42 to T-10, their blocks giving way while they are away, and swing back when the count is
  scrubbed or the pad stands free; the hold-down arms' jaws open at T-0 and close again once the pad stands free. What
  is no-go on the board holds the count, the deluge too where a service port's deluge is on automatic and not whole;
  what the player turned off, or that the pad has none of, holds nothing; the crew and the range are the player's own
  to see to. Once the rocket released is no more in the world, gone up, landed elsewhere, or taken away or broken up
  before it lifted, the count stands down for the next launch. New block: the Launch Panel.
- The launch. On the pad, the loaded tanks' cold propellant boils off their sides as white vapour. At
  ignition the screen shakes for everyone near, the pad steams and smoke rolls out of the trench. At T-0 the rocket
  becomes one moving structure by the exact places of its plan, each block as it is, its parts still formed and nothing
  checked again; its flight computer goes with it, keeping its plan and the propellant in its tanks. The swing arms'
  hoses drop away and hang from the arms. It then climbs on its engines' thrust, by the air of the world, its mass
  falling as they burn by the rocket equation, each burnt-out stage handing the climb to the next; a rocket with
  thrust to spare climbs fast, one too heavy for its engines sits on the pad burning. The climb is seen by every player
  within sight of the pad, through the clouds and as far as the game draws, its plume following it, and it passes into
  space whole, having paid the climb to the world's low orbit as the hangar counts it (the Overworld's 9,400 m/s, the
  Moon's 1,700, Mars' 4,100): what its engines burnt on the way up counts toward it, the rest burns at the edge of
  space and the engines cut off; a rocket short of it burns all it has there and falls back. The capsule's live panels read the flight: the mission's clock since lift-off, the burning stage's
  propellant and the whole rocket's, the climb, the throttle, the attitude, the cabin's air and the lamps. The parts a
  flight computer draws are now lit as their capsule is, where before they were drawn dark.
- Stages. As a rocket climbs, each stage whose engines have burnt out below the one burning is let go: its
  blocks and its separation ring part off with a jolt and a puff round the ring, the ring's retro rockets pushing it
  away, and it goes on as a body of its own, its formed parts still drawn whole; the rocket climbs on as it was. The
  Flight Computer's STG page, as the approved one: the stack drawn with its stages bracketed, the chosen stage's
  figures (its dry mass, legs, engine, whether it can come back, where it goes) and where every stage goes along the
  bottom. Its left keys choose a stage and its right keys set where it goes before launch: anywhere, a fall zone round
  the pad with its radius, or a landing platform of the world, the nearest first, for a stage with legs and an engine.
  A stage set to a platform flies back over it and comes straight down on its engine, landing on its middle; one
  falling near where it came loose falls by its physics and strikes the ground where it meets it, its blast and its
  wreckage; one sent to its fall zone or anywhere round a player falls out of sight and strikes its column there. A
  stage's wreckage now holds the blocks its formed parts were made of.
- In orbit. Seen from a world's orbit, the world slides by below, a whole turn a game day, its clouds going
  round with it; coming down out of the orbit it stops sliding, and the way down carries it on, never back, to the
  place below. In the system's space there is no air and no gravity: no sound carries, and a loose thing floats where it
  is let go. The world keeps everything in its worlds' orbits: the rockets that pass into one are told there as they
  arrive, whose they are, kept loaded when a Space Persistor stands aboard, and forgotten as they go back down; a
  satellite or a probe let go by its owner works no more and any team may take it; a destroyed one becomes debris in
  its orbit, in pieces, unless the server turns debris off. The kinds of satellite (communication, relay, navigation,
  mapping, weather, observation, the space telescope, solar power, antiproton and debris collectors, the laser and the
  planetary climate satellite) and of probe (flyby, orbiter, lander, rover, drone, sample return, aeroprobe, mining
  probe, impactor, solar, interstellar and solar gravitational lens probes), and how a satellite or a probe is built:
  its size, a CubeSat, medium or large; its bus, its power, solar panels or an RTG, its battery, its antenna, its
  propulsion, cold gas, hydrazine or ion, its onboard computer, and the mission module that sets its kind.
- Planning a transfer on the Flight Computer's XFER page: its keys now choose the window to leave in (now, the
  next or one up to four ahead, the countdown to it written over the windows' tape and the chosen window lit on it),
  the delta-v to spend (more than the least, up to twice, shortens the cruise), a gravity assist (it spends less and
  takes longer) and aerobraking where the destination has air and the rocket a heat shield (it saves the capture
  burn); EXEC sets the plan for the rocket to fly, and choosing another destination lets it go. The page now tells
  whether the rocket carries a heat shield and what delta-v it has for the transfer, less the climb to orbit while it
  stands on the ground, on its pad or landed on another world, and says when that is not enough. It plans from a
  world's orbit too, to the other worlds, so a rocket in the Moon's orbit goes on to Mars without landing; a transfer
  whose window comes with too little delta-v for it is let go, its crew told by how much. With the server's fast
  travel on, the plan set skips its cruise.
- API 11: the kinds of satellite and of probe, by id, declared in code or by a data pack's files
  (`SatelliteTypes`, `ProbeTypes`), each with its orbits or whether it lands, and the orbits and sizes they come in
  (`OrbitKind`, `SpacecraftSize`).
- Damage in flight: a rocket's formed parts hold when a block of theirs is lost, in flight and in the hangar
  alike, the hole torn round it, and its flight computer counts what each part has lost; its mobile launcher's still
  come apart into their kit. A holed tank leaks what it
  holds, two hundredths each second for each block it lost; a holed engine does not light, giving no thrust and none
  of its delta-v; a holed capsule's heat shield is breached and it cannot aerobrake. Putting the right block back in
  its place mends the part wherever the rocket is.
- The cruise between worlds: a rocket resting in a world's orbit in its system's space, its transfer set and
  its window come, burns its transfer burn, its stages' propellant spent as the rocket equation says, and sets out, its
  crew told where it goes and for how long. It flies a gentle arc, slow to leave and slow to arrive, the world left
  behind shrinking in the window and the one ahead growing, and keeps the space ahead loading before it gets there;
  space not loaded yet it waits for, its cruise a little longer. It comes to rest at the spot of the other world's low
  orbit, told as a thing in that orbit, its plan flown and its crew told. When everyone aboard sleeps, the cruise
  passes at once: in a bed, or in a capsule's or lander's crew seat with the sleep key of its own (Z until changed),
  which works seated there while the rocket is in space. Asleep in the seat, the view darkens as in a bed, a line
  under it saying which key wakes; pressing it again, leaving the seat or the cruise passing wakes the player. With
  nobody aboard and no chunk loader, it freezes with its space as any moving structure does. On
  the way, unless the server turns them off: a micrometeoroid holes the hull now and then, and the air of the room
  behind rushes out, a twentieth each second through each hole, till a suit patch put on the hole mends it; a solar
  storm is told twenty seconds ahead and fills the open space with radiation for half a minute, the crew sheltering
  behind the water and the cargo; a part burns through and loses a block. The climb to orbit now spends the propellant
  it burnt from the rocket's tanks.
- Arriving and choosing where to land: at the end of its cruise a rocket is captured into the other world's
  orbit by its capture burn, or by aerobraking where its plan meant to and its heat shield is still whole (one breached
  on the way burns the capture instead); short of the delta-v it burns what it has and stays in a wide orbit of the
  world instead of a low one, its crew told. From a wide orbit no landing begins: LAND says to capture first, and the
  XFER page offers the capture as its first key, CAPT, with its burn and what the rocket has, EXEC burning it at once
  or dipping into the air with AERO and a whole heat shield, the keys of a transfer's window, delta-v and assist blank
  while it is chosen; short of it, the capture is let go and the crew told. A
  transfer to another world plans from the wide orbit as from the low one. A transfer sets out only with the delta-v
  for its capture too. A rocket
  bound for an orbit where another rests or is bound comes to rest beside it, never inside it. Arriving, and on every
  pass of the orbit
  after, the crew photographs a strip of the ground under the orbit for its team, the world turning a little under it
  each pass, and a team knows the ground round where its players have stood on a world. The landing map shows only what
  the team knows, from its instruments, those passes and its visits, the rest under the grey of the unknown; the known
  ground too steep to land on is marked in red (HAZARD shows or hides it), with how many such places lie in the
  ellipse; in its corner, the whole world's small map with what is known of it, and how much. The ellipse comes from
  the guidance: an instrument ring's guidance platform, formed and not let go, lands within Perseverance's 7.7 by 6.6
  km, the flight computer alone within twice that. SET fixes the landing where the spot is marked, for the descent; in
  an orbit the map is of the world the rocket orbits, and a landing set on another world before it flew is held and
  let go, its crew told.
- Coming down to a world: a rocket resting in the orbit of the world its landing is set on leaves its orbit
  for the spot over the landing, sinks into the world's sky and comes down somewhere in its guidance's ellipse round
  the spot marked. Where there is air it glows as it enters, its heat shield taking the heat, and opens its three
  orange and white parachutes; in thick air they set the capsule down, in thin air (Mars) its engines brake it the last
  of the way to its legs, and where there is none (the Moon) its engines brake it all the way down, the dust rising at
  touchdown, the propellant spent. With no legs, or no propellant left to brake, it crashes; with no heat shield for
  the air it burns up as it enters. Off, those rules hold the landing instead, the rocket staying in its orbit, and a
  crew whose team does not know what kills there may not land. Landed with a transfer set and its window come, a rocket
  lifts off from the ground with no pad; a lunar lander's ascent stage leaves its descent stage standing on the ground
  as its launch platform, and a rocket with no stage left that has an engine and propellant stays, its transfer let
  go and its crew told. A lander's descent stage is kept for its landing: the climb off the pad, the transfer and the
  capture burn the stages under it alone, and the transfer page plans with those, so a rocket short of what its own
  stages give is told so rather than spending its landing; a lander sent up alone climbs on its descent stage.
- The rocket's effects as approved: its engines burn with a bright flame and pouring smoke in air, leaving a
  white trail that thins as the air does on the way up; where the air is nearly gone, any engine shows the short hot
  core and the wide pale blue plume of a nozzle in a vacuum; a stage let go fires its retro rockets; the Moon's dust
  flies out flat in rays all round a touchdown, and the dust a lander or a ship raises stops at its hull, never
  coming up through its floor. The plume burns for the whole climb now, and while the engines brake a
  landing, where before it showed only at lift-off.
- The telemetry line's model, for the devices and satellites to come: a line of the series' cable block that
  carries data only, every connected stretch of it one ground system of the antennas, receivers, decoders, data
  recorders and ground stations it joins. A ground system works with an antenna, a receiver, a decoder and a ground
  station, keeps what comes down with a data recorder, and its antennas add up. An antenna is small (the low orbits),
  medium (the geostationary orbit and the Moon) or large (the other worlds). A geostationary satellite is heard by an
  antenna under it that hears that far; one in a low or polar orbit only while it passes over one, the world turning
  under its orbit pass by pass; a relay satellite passes the signal on all the time.
- The starship's section model: every ship is built of modules, a spine of sections from the nose to the tail
  joined by its class's standard joint, with the wings at the second section, nacelles on wings that carry them, the
  fins and the tail engine at the spine's end (never behind a ramp opening there), side intakes, thrusters round it
  and the gear under it. A small ship's hull has room for one medium module or two or three small ones. A design
  flies with a cockpit, an airlock, a reactor, a main engine, the gear and a whole spine, its parts all where they go
  and of one class; what keeps one down is named.
- The small starship's catalogue of 25 parts: the Orbiter, Cab and Greenhouse cockpits; the Airlock, the
  Docking Module (its dorsal collar is an airlock too) and the Corridor; the Bay Doors, Ramp and Side Door holds, each
  filling the small hull's room; the reactor with flush radiators or with radiator fins; the Twin Bells and the
  four-bell Cluster at the tail, and the Magnetic Nozzle in a nacelle; the Side Intakes and the Nacelle Intake, both
  turning their nozzles down to take off vertically; the Blended Delta, the Stub Wings that carry the nacelles and the
  Swept Wings; the Twin Canted Fins and the Single Fin; the thruster Blisters and Quads; Wheels and Legs.
- The starship's block kit: 65 blocks, the same for every maker, in a row of their own in the J's Space tab.
  The structure's 14 (hull frame and plating, access panel, livery and thermal plating, carbon edge, deck plate and
  grating, bulkhead, pressure door, conduit, cable tray, viewport, light panel), the cockpit's 6, the airlock's and
  docking port's 6, the reactor's 5, the main engines' 5 (the Ship Engine Mount among them), the air-breathing
  engines' 5, the wings' and fins' 5, the thrusters' and landing gear's 6, and the modules' 13. Every part of the
  catalogue is built of its kit: the sections of the spine as rings of the hull four blocks wide and three high, the
  other parts set from their places on the ship, wings, nacelles, intakes and gear on both sides. The light panel is
  a ceiling light at a lamp's full light, lighting the ship's inside on the ground and in flight, and every section's
  ceiling has one: the docking module's either side of its collar's hatch, the hold's under its caged lamps, and the
  reactors' in place of two radiators of the front row. Ironside's caged lamp hangs over the light panels of its
  sections, and the docking module's two domes are drawn either side of its hatch.
- The starship parts' formed models, as the approved catalogue drew them, the joints drawn on the hull where a
  section meets the next: the cockpits with their windows, the airlock's door, the docking collar, the holds' doors and
  the ramp lowered at the tail, the reactors' radiators, the tail engines' bells, the nacelles with their swivelling
  nozzles and magnetic nozzles, the wings, fins, thrusters and gear. Each in three finishes chosen apart from the
  parts: the Orbiter's white blankets over black heat tiles with the red band, Bare Metal's patched plates with the
  crimson band and hazard stripes, and Enamel's crimson over cream with a gold line. The gear reaches down two blocks
  to the ground, the kits' gear and thrusters set where the models draw them.
- Three makers of starship parts, each owning a family of the catalogue: Meridian Orbital (the Orbiter line),
  Ironside Yards (the working line) and Kosmozavod (the glazed navigator's nose, the docking module, the side door
  hold). A ship mixes makers from module to module, and every part a player goes into has its maker's interior:
  Meridian's padded white panels with a red line at hand height, Ironside's bare plates on ribs over grating floors,
  Kosmozavod's turquoise panels over beige quilted padding on a wooden floor; each module's bulkhead with its doorway,
  and in the cockpits the flight deck with its displays and switch panels. The windows are glass the world is seen
  through, from inside and out.
- The small ship's functional modules, a third of its hull's room each: the Workshop, whose crafting table,
  smithing table, furnace and barrel, blocks of the ship's kit, stand in it and work aboard; the Laboratory, with its
  bench, sample racks, microscope and analyser; the Quarters, whose bunk is a respawn point in a sealed cabin of
  breathable air and wakes no one where the air is gone; Computing, with its desk and server rack; and Small Cargo, its
  racks and a barrel. The airlock's oxygen panel fills a worn suit's tanks from the cabin's air, and its suit locker
  keeps a crew's suits; the holds keep their cargo in the ship's own barrels, by the hoist rail and the manifest
  terminal; the reactor room has its fusion drum. Fixtures the models draw stop drawing themselves once their part is
  formed.
- The starship cockpits come alive: each maker's rich pilot's seat, and the flight shown as it goes. Meridian
  Orbital's three displays follow the ship, the horizon banking and pitching, the map turning under the track, the
  engines' bars taking their load, and its master caution lights amber with the master alarm; Ironside Yards' green
  CRT runs and its needles move; Kosmozavod's black-faced needles move, its lamps light green, amber and red, its
  guards lift while the engines run and its navigation globe turns with the heading. The side stick leans with the
  pilot's hand and the throttle slides forward.
- The small ship's cabin is pressurised: every block of its kit holds a crew's air against the vacuum, and
  with no life support section its flight console keeps a small air reserve, two hours of one crew member's oxygen,
  topping the cabin back up to the sea's air as the crew breathe and the hull leaks, and scrubbing the carbon dioxide
  they breathe out, so the cabin's air never goes stale; an oxygen bottle used on the console pours into it. Inside,
  the helmet comes off.
- The Small Shipyard, the dry dock a small starship is built in: a pit sixteen blocks wide and twenty-four
  long dug three deep into the ground, its rim of hazard concrete and a cradle of hydraulic clamps rising from its floor
  at four stations; down both sides four lattice towers, eleven blocks to the rails of a gantry crane, with walkways at
  two heights and a stair up to both; a floodlight on each corner tower; at the back the control booth on the first
  walkway, entered by its door: the Shipyard Terminal is the first half of its console under the windows on the bay,
  its screen showing the Starship Design, the parts list on the other half, and behind them a bench a computer can
  stand on with a socket in the wall beside it; at the booth's foot the Item Port, and a block feeder on each first
  walkway. Built whole with the pit clear, it forms into the approved dock's model, and its blocks take
  its shapes: the walkways their gratings, the towers their lattice, the stair its steps. The Multiblock Builder used on
  a Structure Projector showing it digs the pit and builds it, whichever way it is turned.
- The Starship Design, the Small Shipyard's builder, opened at its terminal once the dock is formed: the ship
  on a dotted floor in a dark void, turned with the right mouse button and brought nearer with the wheel, panels of
  dark glass round it. A part is dragged from its card, or off the ship, to the green node of a joint and snaps there,
  the green nodes shown only while a part is held and only at the joints it snaps to (the nose for a cockpit, the
  spine's joints behind it for a section, its own place for a part hung on the hull). Held, a part is a hologram of
  itself under the mouse in cyan, standing where it would be set in green over a joint it snaps to, and red over one
  it does not fit, the words by the mouse saying so and why (only a cockpit fits the nose); a section taken off the
  spine leaves its gap till it is set down. With nothing held, the part under the mouse is outlined in cyan by its
  own silhouette, its name, its maker and what a click with the tool does to it beside the mouse; a click takes the
  part whose own faces are under the mouse, never one whose box only is, as round the empty corners of a wing. Its
  words are in the game's own letters at the interface's size, never smaller, the panels laid out round them: the
  tools as icons, the one in use named after them; the parts by kind, each card with its own model, its name and its
  maker's, the search finding a part by its maker too; the chosen part's length, mass, blocks, power and note; the
  flight check, the room left in the hull among its lines; the ship's mass, thrust, vertical take-off thrust against
  weight, power and crew; the blocks the dock needs and the Item Port holds; the ship's footprint on the floor with
  its length and span, kept clear of the panels. F, or the Finish tool on the ship, changes its finish; Flip turns a
  section's door and fittings to the other side. S saves it among the dock's plans by its name, E sends it to the
  dock once it is ready to fly and fits the bay, what is done said over the keys a while.
- A ship sent to the Small Shipyard is built by hand from its hologram: laid out over the pit as the dock
  stands, every block still to place shows where it goes, the layer being built glowing amber, and each part still to
  form has its box with a tag lifted over it, its name, its size, how many of its blocks are in place and whether it is
  the one being built. Each part of the ship forms by itself into its model as its last block goes in, and its blocks
  take the model's shapes, the hull's floor and ceiling leaving room to walk inside; a block taken away undoes it. The
  terminal draws the parts formed, and breaking it gives their blocks back.
- The Small Shipyard's robot arms build the ship sent to it: four orange arms, two on each side of the bay,
  each running on its rail along the bay's edge. What the ship wants goes in through the dock's item port, and no more;
  each arm takes a block from the feeder of its side, swings it over to its place, sets it down and welds it with
  sparks, and a part glows round its box for a moment as it forms. The arms' blocks are handed back when another ship
  is sent, and dropped when the terminal is broken.
- A ship built whole in the Small Shipyard leaves the dock's hold when its pilot uses its flight console with
  an empty hand: it becomes one moving structure, once, of the blocks at the places of its plan and no others, the
  dock's left where they stand, each block and what it keeps as it was. It stays a structure from then on, standing
  still or flying, its flight console keeping its plan and drawing its parts aboard; the dock is free for the next.
- A ship is changed only in a dock: its pilot using the flight console of a ship come into a free dock's bay
  has the dock take it back onto the grid, set down where its plan goes as the dock stands, the dock keeping its plan
  again to change by its arms or by hand and let it go once more. A block broken from a ship's formed part, in the
  dock or aboard wherever the ship is, leaves a hole the part holds round, drawn as that block of its model gone and
  shown in the dock's hologram; the right block put back merges and mends it.
- A ship let go from its dock flies: its cockpit's pilot seat is its helm, and the pilot sitting in it sends
  it on along its nose with the key they walk forward with, slows it with the one they walk back with and turns it
  with left and right. With nobody at the helm its throttle closes and, at rest on the land, it stays where it is,
  parked; its blocks fly as they stand, what works on the ground works aboard, and its crew walks about inside in
  flight. A pilot at the helm uses what is before them, its flight console among it, their aim passing through the
  back of the seat their head stands in.
- A ship flies in the spirit of No Man's Sky: it goes where its nose points, with no drift. Its pilot opens
  and closes its throttle, which stays where they leave it, turns it, and pitches its nose up and down with the jump
  key and C, as far as they hold it, over the top and round; let go upside down in the air, it rights itself. In the
  air its air engines push, and in the thin air of the climb and in space its bells;
  its wings hold it up, more the faster it goes and less in thinner air, and flying too slowly it sinks. In space it
  flies free, faster. Its weight counts: it is what its parts weigh, and a heavier ship gathers speed more slowly and
  needs more of it to stay up. Its boost, held on left Ctrl until changed, takes it faster across an empty stretch,
  well clear of the land, for as long as it is held, its one cost that the ship turns and pitches at four tenths of
  its rate while it lasts; with no deuterium left it cannot boost. It rests on the land under it, steps up what
  is low, and is stopped by the land it would fly into or that is not loaded yet.
- A ship takes off straight up and comes down where it means to: its air engines' nozzles turn down just as
  far as its wings leave weight to hold, so below flying speed it hovers on them, its nose kept level, and its pilot
  takes it up and down with the keys they pitch with, as fast as its engines can lift it; too heavy for them, it only
  sinks. With nobody at the helm it comes down gently and settles. On the land its gear decides: on wheels it rolls
  on as down a runway, and on feet it stands where it comes down. Its gear is down on the land, hovering and near the
  ground, and goes up, drawn stowed, once it flies on its wings well clear. Hovering, each nozzle blows a jet of flame
  down and the dust under it is blown out round the ship. Where the air does not reach, on the Moon and in Mars' thin
  air, its thrusters hold it up with a force of their own (240 kN the blisters, 210 kN the quads, enough for a small
  ship there but never under the Overworld's pull), each firing down a jet of cold gas, the Moon's dust flying out flat
  under them; a ship with no thrusters lands only where there is air, and LAND tells its pilot so where it cannot hover.
  Its flight console keeps its readings, shown on every player's game: speed, climb, throttle, boost, its nozzles'
  angle, whether its thrusters fire, and whether its gear is down.
- A ship climbs to space without stopping, through the same passage as a rocket: over the build limit it
  flies on through the open sky, the land ahead of it loading as it goes, and over the line it crosses into the Solar
  System's space whole, with no loading screen, its pilot still at its helm and its flight going on as it went. Fast,
  its nose stays where its pilot points it in any air, so it climbs out of thin air on its bells; slow, it hovers.
- A ship's HUD, projected on its canopy for the pilot at its helm, green, flat and in pixels: the heading tape
  across the top, the pitch ladder with the flight path marker in the middle, the speed and the boost's bar on the
  left, how far into the boost's speed the ship is, amber with TURN SLOW under it while it boosts, the altitude and the
  climb on the right, the reactor's power and its deuterium above,
  the nozzles' angle and the gear below, amber with the gear down, and the autopilot's three modes along the bottom.
  The flight path marker stands for the crosshair. Seen from behind, the camera stands back round the ship, the whole
  ship in view, and the HUD spreads over the screen. On a small window its words and figures keep at least a screen
  pixel to each pixel of the font, so no row or column of their letters is lost.
- A ship's fusion reactor burns its deuterium as the ship flies, a full load lasting four hours aloft; with
  none left it makes nothing, and the ship can neither boost nor pulse jump. A dock fills it again as it takes the ship
  back.
- A ship's pulse jump, in the spirit of No Man's Sky: in the Solar System's space, over no world's low orbit
  nor the Sun, B held at the helm spools its pulse drive a second and a half, and it jumps at 3,000 metres a second,
  level along its nose, barely turning, its reactor burning six times as fast: the Moon a few seconds away, Mars a few
  tens. Holding back drops it out; it drops out by itself the moment its way comes over a world's low orbit, ready to
  go down, at the edge of the Sun, near another ship, or with its deuterium spent. The ship stands still while its jump
  goes on, the worlds, the Sun and the streaking stars drawn moving round it, and dropping out it is set where the jump
  took it, its flight going on as it was, the sky never jumping. Its HUD shows the drive spooling in an amber ring
  round the flight path marker, PULSE lit with the way out and the nearest world bracketed with how far and how long,
  and PULSE OFF a moment after, with why. The drive is heard spooling up like a heavy motor gathering strength,
  roaring through the jump over the engines and falling away as the ship drops out.
- A small ship's cabin is a sealed room wherever it flies, in space too: its flight console asks for it, and
  the furniture standing in it, its seats, consoles, bunks, suit lockers and racks, lets its air round them, so its
  crew breathes it, kept warm, with the vacuum outside.
- A ship's autopilots, changed at its helm by their key, J: LAND flies it to the nearest ship landing pad its
  pilot may use and sets it down on it, high enough on its way, slowing as it nears and coming down hovering over it,
  and lets go once it stands there; ORBIT opens its throttle, pitches its nose up to the climb's 55 degrees and boosts,
  up and over the line into its system's space, and lets go there, and in space takes the ship back level onto the
  plane of the low orbits, whatever its height and pitch, and lets go there; DOCK, in space, turns it to face the
  nearest ship
  with a docking collar, collar to collar and nose by nose, slows it, and drifts it on its thrusters till its collar
  stands off the other's, in line with it, then closes slowly till they touch, and holds there. Its pilot taking the
  helm, holding any of its keys, lets the autopilot go, and a ship docking rolled over rights itself as it flies on.
  The HUD lights the mode engaged and draws its symbol where its target stands in the world: LAND's diamond on the
  spot, with how far off it is; ORBIT's caret on the climb ahead, with how high the climb tops out and how long till
  then; DOCK's cross on the other ship's collar, with the range, how fast it closes and, in line, ALIGNED.
- Ships dock collar to collar: once DOCK brings a ship's collar to touch another's, in line, the two are made
  one, the ship docking held by the other where it stands and going wherever it goes. Whoever is inside either uses
  the collar over their head and goes through it into the other ship, standing under its collar, neither cabin's air
  let out. The docking ship's autopilot key lets it go, set a block clear of the other and flying by its own flight.
- The Ship Landing Pad, where a starship sets down at a base, built raised (below) or flat: an octagon of Ship
  Pad Plates on the ground twenty-one blocks across, its terminal on the plates where the raised deck has it, the same
  terminal forming either. Formed flat, its plates merge into the octagon drawn whole: plates in rows with their seams
  and bolts, the paint worn and sooted toward the middle, the hazard band round its edge with flush cyan lights in it,
  the white touchdown ring with four lines out, and the yellow circle and cross in the middle. Its owner's ships and
  their team's find it from 512 blocks away: LAND sets a ship down on the nearest, passing one another ship already
  stands on.
- The Runway Beacon, put down at the start of a flat stretch facing the way it runs: a yellow post with a
  green lens to the ship coming in and a white lamp on top. A ship on wheels may land on its runway: LAND flies it to a
  gate a hundred metres back along the runway's line, down a six-degree glide lined up on its middle, flares low over
  it and settles past the beacon, then rolls on along it, its throttle shut, till it stops. LAND takes a runway only
  when its stretch is long and free, sixty-four blocks of firm level land thirteen wide with six of headroom and no
  other ship on it, looked at as the ship comes near when its land is not loaded yet; its pilot is told when it is not.
  Ships on wheels set down on landing pads too.
- A starship's crew: a ship started from its dock is its pilot's, who flies it, and the pilot's team works
  aboard; everyone else stays outside till the owner names them. A pilot flies it from its helm and changes its blocks;
  its crew works its fittings and the machines aboard; a passenger comes aboard, sits and sleeps. The owner sets the
  roles of the team, shown by its name, of everyone else and of each player named on the crew page of the ship's
  flight console, drawn as the flight computer's display; everyone else aboard reads it there. The airlock door takes
  whoever may come aboard in and out, and a player refused is told whose the ship is; a docking collar asks for a place
  aboard the other ship too.
- Landing gear that moves: a small ship's gear folds flat into its floor as it climbs away, in about two
  seconds, the struts first and the bays' doors shutting after them, and comes down the same way back as it nears the
  land; its wheels turn as it rolls. Each leg has one wheel on a fork, which turns the wheel flat as it folds, and a
  leg's foot stays flat as it folds; the main legs and the rear feet stand a block from the ship's middle, where the
  belly is flat.
- The ship landing pad raised: a round deck of Ship Pad Plates twenty-one blocks across, three blocks up on a
  truss of Ship Pad Truss blocks, a stair of Ship Pad Steps down its south side and four Ship Pad Light Masts six blocks
  tall at its corners, its terminal a pedestal on the deck by the stair's head, its screen turned to the middle. Formed,
  its blocks merge into the pad drawn whole: the deck's plates in rings, the white touchdown ring, the hazard band, the
  lines and the yellow cross in the middle, the rim with its flush cyan lights, the truss with its braces, the stair's
  railings and the masts' floodlights and red lamps, the lamps lit in the dark. Ships set down on the deck's middle,
  whichever way the pad was built.
- The Mission Handbook's pages: every one of J's Space's items has its entry, in English and Brazilian
  Portuguese, each in the five parts. Launch Operations holds the rocket hangar, the tanks, the engines, the capsule,
  the lander, the mobile launcher, the crawler, the launch pad, the propellant depot and the launch panel; Flight the
  flight computer, coming down, the landing platform and rocket wreckage; Suits the Lunar Suit, its modules and its
  supplies; and a new section, Starships, the Small Shipyard, the hull, the engines, the wings and gear, the fittings,
  flying a ship, the crew, the ship landing pad and the runway beacon. Each drill is on cuff cards, three steps a card.
  Every multiblock of the mod is drawn on its page as a scene to turn and peel: the Rocket Hangar whole, the launch
  pad with its trench dug in, the crawler, the propellant depot, both landing platforms, the ship landing pad and the
  Small Shipyard.
- The world sheets: World Data has a sheet for the Moon and one for Mars, each painted as seen from orbit, with
  its ground, its ores, how a crew gets there and back, its landmarks, its biomes and what kills there. Its figures,
  the diameter, gravity, air, temperature, day and year, the usual trip and the delta-v to land, are read from the
  world's own data as the manual is read, so a data pack's change shows on the page.
- The advancements of the firsts, each earned where it happens and reaching its milestone for the team: The
  Overworld Is Blue, for the team's first crew in orbit; Enterprise, for its first starship out of the shipyard; A Small
  Step for a Player, a Giant Leap for Players, for the first landing on the Moon; and Seven Minutes of Terror, for the
  first landing on Mars, which is also the first person on another planet. A launch, the arrival at the Moon and a
  landing on a world earn their events of the tabs as they happen.
- A rocket too heavy for its engines, where the server's "Too heavy to lift" is off, has its launch scrubbed at
  ignition: its engines never light and nothing is spent. With it on, as it is by default, the rocket stays on the pad
  burning its propellant.
- Suit modules come back off: a suit's piece right-clicked in the inventory with nothing in the hand gives its
  last fitted module back, as a bundle gives back what it holds; taking the Extra Oxygen off leaves the tanks no more
  air than they hold without it.
- A holed part of a starship does only the share of its blocks still in it: a holed engine pushes less, a holed
  wing holds less up, a holed reactor makes less power, until the right block is put back.
- DOCK aims only at a ship that would let its pilot aboard, at least as a passenger.
- "Landing needs the essentials" is off by default, while nothing in the game teaches a team a world's
  atmosphere, temperature, radiation, gravity and relief yet.
- A small starship's pilot seat, its flight console and the airlock's suit locker are outlined whole from any
  block they stand in, and used from any part of them; and the ship's fixtures, the suit locker, the flight console, the oxygen panel and the bunk,
  once their part is formed, stand, are aimed at and are outlined as the ship's model draws them there, no longer as
  whole blocks.
- The Small Shipyard is heard at work: a servo each time one of its robot arms sets off, for a block, swinging
  it over and folding back to rest, a burst of arc welding at each block an arm sets down on the ship, heard welded
  on rather than placed, and nothing else of that arm while it welds; and its floor's hydraulic lift running from the
  middle of the bay while the floor rises under the ship or goes down from under it.
- A starship's engines are seen running. The mouths of its bells glow, faintly in thick air, where the bells
  are cold, and brightly where they push, in the thin air of the climb and in space; there a jet grows out of each
  with the throttle, longer and hotter boosting, leaving a heat trail in thin air and clean and blue in space. Its air
  engines blow their exhaust back out of their nozzles where they breathe. The jets go with the ship however fast it
  flies, and come out of the mouths and nozzles where its model draws them.
- The Starship Design opens the dock's plans on L, over the middle of the screen: each plan with its length
  and mass, the one sent to the dock marked, and its Load and Delete. Load puts the plan in the designer, Delete
  forgets it and leaves the ship in the dock as it is; the list scrolls past six.
- The Starship Design undoes and redoes its changes, a plan loaded too, with Ctrl and Z and Ctrl and Y (Shift
  with Z redoes too), sixty-four changes back, as the Rocket Design does.
- The Starship Design names all it draws to an agent reading the screen: the ship's sections along the spine
  and its hung parts, each at a point of it that shows, the search line, the ship's name, the tools, the kinds' tabs,
  each card by its part, the Release or Take In button, each plan's Load and Delete, and, while a part is held, the
  joints it snaps to by their places along the spine; so a part is dragged from its card onto a joint by name.
- A ship tells an agent its flight as its HUD shows it: its name, speed and climb, throttle, boost and
  nozzles, what holds it up, its gear, whether it stalls or stands on the land, how high it flies, its autopilot, its
  pulse jump, and the world it flies in or over.
- An agent is told where J's Space's places are: in the Solar System's space each world's low orbit, over its
  middle on the space's floor, the floor under the player and how deep under it a ship goes down into the world below;
  in a world the landing pads the player may use, the runways from their beacons and the shipyards round them.
- The Ramp hold's ramp is a door: its tail opens from the deck to the roof between yellow and black stripes,
  and the ramp, shut across it, swings down over two and a half seconds when a crew member who may come aboard uses
  it, its toe unfolding past level, till its foot rests on the land and it is walked up, a step every quarter block. In
  the air it swings down to its full angle, nothing to climb; lifting off, a ship shuts it; open in space, the hold
  loses its air. It was drawn always down, its opening only painted.
- The Bay Doors hold's roof opens: its two leaves, each half of its flat roof and painted as the hull, swing up
  and over about the roof's edges to lie along the hull's upper flanks, as the Space Shuttle's, over two and a half
  seconds, used from under them or over them by a crew member who may come aboard; the hold under them opens to the
  sky, its hoist rail left out and its lamps at its walls. Lifting off, a ship shuts them. Its roof was only seamed.
- The Side Door hold opens its right flank: an opening from the deck to the roof's edge between yellow and
  black stripes, shut by a roller door of seventeen slats that runs up the wall and over the chamfer into a drum under
  the roof over two and a half seconds, used from either side by a crew member who may come aboard. Lifting off, a
  ship shuts it. Where swept or stub wings run along its door, their roots a block over the deck, the hold is built
  with two steps inside up to the wing's root; along a blended delta, its floor runs level to the door. A wing runs
  along it at the wings' roots, and past a short section there too, its trailing part reaching on.
- The swept wings, the stub wings and the blended delta each carry a stair folded flat under them, one under
  each wing: as the Side Door hold along them opens on the land, the stair on its side swings down from the wing's
  trailing edge to the land behind it, its treads staying level and its handrails standing once it is down, and a crew
  member walks out of the hold onto the wing and down it. It goes up as the door shuts, and lifting off, the ship
  shuts the door and the stair with it; in the air or in space it stays folded.
- Away from the wings, the Side Door hold carries the airlock's boarding stair under its door, on its right
  flank: on the land it unfolds from its bay under the sill as the door opens, a crew member walking out of the hold
  and down it, and folds away as the door shuts or the ship lifts off.
- The Rocket Hangar's bay door moves as the Vehicle Assembly Building's: over five seconds its lower door's
  halves slide apart and its slot's leaves fold up, and back as it shuts, from its console or as a crawler comes
  through. Its way is clear only once it is all the way open, and a crawler waits for it before setting off. It
  flipped open and shut at once before.
- The Rocket Hangar's personnel doors swing: used, a door's leaf turns a quarter turn about its hinge into the
  room in under a second, easing out of rest and into it, and back as it shuts. They flipped before.
- A capsule's side hatch is a door: used, it swings out a hundred degrees about its hinge along the cone's
  face, as Apollo's did, the cone open behind it and its frame kept round the opening, letting the cabin's air out
  while it stands open; used again it swings shut, and the rocket shuts it as it lifts off. It was only drawn before.
- The lunar lander's forward hatch is a door: used, it swings into the cabin a hundred degrees about its edge
  away from the handle, as the Apollo lunar module's did (the cabin's pressure held it shut), standing beside the
  seat, the cabin's front wall open behind it and its frame a ring round the opening; used again it swings shut, and
  the lander shuts it as it lifts off. Its cabin is drawn hollow now, each wall lined inside. It was only drawn before.
- The way home on a ship's HUD: the game keeps, for each player and each world, where their ship last left
  the ground, and the HUD at the top right shows its pilot the way back there by hand. In the world's sky, LIFT-OFF
  with how far the place is and its bearing, the home mark (a little house) on the heading tape at that bearing and
  over the place itself; in the system's space over a world, BELOW and the place of the map under the ship, where it
  comes down if it goes down now, then LIFT-OFF with how far the place is from there in kilometres, its mark over the
  spot of the orbit to come down from. Only the ship's HUD shows it, never on foot.
- Choosing where a ship comes down: the ship console's DEST page, beside CREW, lists in orbit over a world the
  places of it its pilot may come down onto (the dock the ship last left, the landing pads they may use, their bed and
  where they last took off from), each with how far it is from where the ship comes down now. A pilot chooses one by
  its left key; the ship's next way down into that world comes out over it, at the height every way down arrives at,
  and the choice is spent. CLEAR, or choosing under the ship, lets it go; away from a world's low orbit the page says
  a place is picked there.

### Changed
- A starship holding itself up on its thrusters while it stands on the land, its throttle shut, is heard and
  seen running.
- The Rocket Design screen counts each stage's delta-v in a vacuum, as the rocket's flight counts it, the
  climb to the low orbit asking for the air and the pull climbed through: a rocket shown reaching a destination
  reaches it, and the screen and the flight computer on the pad give the same delta-v. It counted the first stage's
  in the air it leaves, less than the rocket had. The thrust against weight at lift-off is still in that air.
- A small ship on feet lands and takes off by set sequences it flies by itself: hovering within about thirty
  metres of the land, DOWN held brings it down onto the land under it in about four seconds, touching it at under a
  metre a second; standing, UP held lifts it straight up twelve metres in three seconds and hands the helm back
  hovering. The helm's keys do nothing while either runs, nothing is holed by it, and LAND to a pad ends with the
  landing one.
- A small ship's gear is down on the land and within ten metres of it, and folds away higher up, hovering or
  flying: it stayed down at any height while the ship hovered.
- A rocket let go that burns out on its pad, or falls back onto it, stays there as it is, and its launcher's
  count takes it again: the board shows it down, the pad's service port fills it, RECYCLE counts it anew from T-60,
  and at T-0 the same rocket goes. The count stayed at its release for good.
- Two docked ships do not pulse jump: they undock first, and B held docked shows PULSE OFF with DOCKED: UNDOCK
  FIRST, where nothing said why the drive would not spool.
- A Small Shipyard takes a ship back only when asked: Take ship in, on the Starship Design screen in the place
  of Release ship while the dock stands open, has it take the ship in its bay and close round it, and only a pilot of
  that ship may ask. A pilot's hand on the flight console of a ship let go near a dock had the dock take it straight
  back, so a ship released from the screen was taken in again by the first use of its console.

### Fixed
- The Small Shipyard forms only with its bay clear over the pit up to the crane, the ship planned in it apart:
  a dock built too low, the ground standing in its bay, formed all the same and could build no ship.
- The Cab cockpit is walked into: its flight deck stands lower, its pilot's seat on a plinth as high as before,
  so a player stands beside the seat under the cabin's roof, and the slab hidden where the cabin sits on the chin, which
  a player struck their head on 0.75 over the deck, is gone. The pipes overhead start behind the deck; the copper one
  turns down the cockpit's back. Its outside is unchanged.
- A ship's reactor room is walked through: its fusion drum stands against the right wall, an aisle beside it
  from door to door, and its left shield, an invisible wall before, is a lead-grey cabinet against the left wall. The
  drum stood in the middle of the room and a player stopped at its door.
- A ship's cockpit is walked into: each ends in a straight block behind its flight deck, a free row to come
  in by, and the Orbiter's and the Greenhouse's raised decks keep to the middle under the seat, an aisle either side
  of it up to where the console stands before a player; the Orbiter's side consoles, which stood in those aisles,
  are gone. The pilot's seat blocked the way in and a player stopped in the doorway. The Cab's low cabin is still
  climbed into from behind its seat. A cockpit is a block longer, the parts hung at its back with it; its nose gear
  stays under the flight deck.
- A ship landing on a runway in thin air sets down on it: slowing to its hover there takes it further along
  than in the Overworld's air, and past its float it came round again a hand's breadth over the runway. It now
  settles on while the stretch left would still stop it rolling.
- The quarters' bunk is a bed: at night, or in a storm, a click lays the player down in it to pass the night,
  docked, landed or in flight, as long as no monster is near and no one lies in it already; by day it says it is no
  time to sleep. It only set where the player woke. In space, where no night falls, it lays them down at any time.
- Aiming at the quarters' bunk outlines the bunk, not a whole block over its mattress, and a click on its
  mattress works it.
- A small ship let go to its physics, as when the physics tool grabs it or it falls, weighs what its parts
  weigh, as it does in flight: its blocks had no weight of their own and weighed as stone, a small ship of 40 tonnes
  nearly 500 under the grip, falling and striking as hard. Each block of a starship's kit now carries its share of its
  parts' weight, as a rocket's do.
- A rocket's live cabin, drawn by its flight computer on the pad and in flight, shows its panels as near as it
  is to the eye: its distance was measured from where the rocket's foot is from the computer, as though from the
  world's middle, so far from it the panels were left blank.
- ORBIT settles a ship come out into space just over the plane of the low orbits: one come over the line
  level and a few metres off the plane held its nose inside the band ORBIT keeps it in, flew on level for good, and
  never handed the helm back. It now pitches toward the plane until it is on it.
- A starship's engines no longer buzz as it turns: heard inside it from its engines, their sound swung round
  its crew's heads a step a tick, as the game moves a sound, while their view turned smoothly. Inside, its engines and
  its pulse drive are heard all round, through the hull; from outside, still from its engines.
- A starship banks into its turns, as No Man's Sky's ships do: the whole ship and whoever is aboard lean up to
  thirty-five degrees at its fastest turn flying the air's cruise or faster, less the slower it turns and the slower
  it flies, not at all hovering, and come level again as the turn falls away; on the land it stands level.
- A starship crash hard enough to hurt its crew bursts where the ship is seen, the game's explosion growing
  with the speed, seen and heard, breaking and hurting nothing of itself; it was only heard before.
- A starship coming down on a world slows as its land comes near, as in No Man's Sky's planetary approach:
  its full speeds from a thousand blocks over the land, falling away below that to the air's own near a hundred, the
  ship braking hard to them; climbing away it is not held back. It came down on the Moon from its space as fast as it
  flew there, the land loading too late to be seen, the game falling behind, and it went into the ground with no
  time to pull up. Over land not loaded yet it is taken to be as near as the world's top, not far off.
- A starship's pulse jump spools as soon as the ship is in space, over a world's low orbit too as long as its
  nose points away from that world, where it had to fly some 4,000 blocks clear of the Overworld first, B held doing
  nothing and saying nothing. B held where it may not jump shows PULSE OFF on the HUD with why: near the world its nose
  points back over, near the Sun, a ship near, or alone in a world's air.
- A starship turns and pitches the way a craft does: its turn and pitch gather over a quarter of a second as
  its pilot holds and fall away as they let go, up to eighty and fifty degrees a second, where they jumped to forty-five
  and thirty at once and stopped dead, stiff and slow.
- A ship let go from a dock keeps its plan aboard however soon its blocks come into it: where they came in at
  once, the plan was given to its flight console's block as it stood in the dock, left behind, and the ship flew with
  none, its parts not drawn and no dock able to take it back.
- A ship that runs into something is holed where it met it, its top going up and its nose going on, no longer
  always at its feet; and one that rises into what is over it stops climbing, where it ran into it again at once on
  every tick, as hard, and was holed away from the bottom up while its pilot held up.
- A ship meets the land with the whole of each of its blocks: it met it only at their middles, so a beam or a
  slab thinner than a block could pass into its hull between two of them, and a ship rising off its cradle in the
  Small Shipyard was caught on the crane's bridge that way, unable to move.
- A ship built in its dock is drawn round a player standing in it: it vanished from inside, looking away from
  the dock's terminal, its walls hiding the terminal from the game's culling.
- The Starship Design's keys along the bottom stay inside their panel: closer together where they must, and
  in the small letters where a language's longer words need it.
- A pad's service port fuels the launcher nearest it, and a launch panel works the nearest: of two launchers
  in reach, each took the first it came to.
- A crawler sets off with the launcher it lifted only once it holds it: a launcher not ready to go aboard was
  left lifted where it stood as the crawler drove off.
- A rocket burnt out at the edge of space falls back with no plume under it.
- A ship started from its flight console that cannot go tells its pilot why: not whole yet, or past their
  limit of moving structures. Nothing was told.
- A ship taken back by its dock with its boarding stair down takes the stair up first: its blocks were left
  on the grid when the ship went again.
- LAND looks at its pad again as the ship comes near, as it looks at a runway: a pad another ship has set down
  on meanwhile lets LAND go, its pilot told, where it set the ship down on the other. What a ship holds, docked or
  carried, takes no pad from it.
- A small ship's docking collar and the blocks it stands on are read again whenever one of its blocks
  changes: one block swapped for another, the count the same, left it docking at a collar no longer there or standing
  on a block that was gone.
- A small ship hovering down at its pilot's hand comes down no faster than DOWN asks, and on wheels at five
  metres a second at most, gentle enough for its gear: its nozzles turning to hold it let it sink faster on top, and
  it met the land fast enough to be holed.
- The keys of the XFER page plan nothing while a rocket flies its transfer: a world chosen on the way dropped
  the plan being flown, and the rocket came to the end of its cruise with no capture burn and out of the world's
  orbit, unable to land there.
- A lunar lander lands on its descent stage alone: the landing counts and burns only what its descent stage
  holds, the ascent stage kept whole to go back, and a descent stage short of it holds the landing in orbit with
  nothing let go. The landing burnt the ascent stage too when the descent stage fell short, and a landing held had
  already let go the stages under the lander. Landed, the XFER page counts what the ascent stage gives over the climb
  back, where it showed none.
- From ignition at T-6 only SCRUB calls a launch off; HOLD, RECYCLE and the other controls do nothing then. A
  recycle after ignition lit the engines and poured the deluge again.
- A rocket whose engines push nothing where it stands, holed or made for a vacuum, stays down on its pad, its
  climb over: it waited there for a thrust that never came, for good.
- A stage let go as the rocket climbs strikes where it comes to rest on the ground: it struck in the air at the
  top of its arc, slow there for a moment, its wreckage falling as loose items.
- A rocket arriving at the Moon is told it arrived, not that it aerobraked: the Moon's capture is in its
  transfer burn.
- A solar storm coming to one game's space no longer carries on into the next world opened.
- A structure on its way between a world and its space, waiting for the land it goes to, is not sent again: a
  little later the crossing was asked for again, refused as under way, and everyone aboard was told it was off while it
  went on. Climbing out, it is counted in orbit, and its crew get the advancement, only once its crossing is accepted;
  coming down, it is forgotten from its orbit only then.
- ORBIT is offered only over a world whose sky goes up into its space, and in a system's space: in the Nether
  or the End a ship climbed into the roof.
- A starship whose flight console is broken has no deuterium left: it went on boosting and jumping as if its
  reactor were full.
- A crawlerway is measured to its end however far it runs: one longer than the land loaded round its engine
  ended where that land did, and the launcher was set down short of the pad.
- LAND brings a ship down on its pad in thin air and in space as in the Overworld's air: the throttle it held
  for a speed was that speed's share of the cruise in the Overworld's air, so in a vacuum, three times as fast for the
  same throttle and turning no faster, it came over the pad too fast to turn onto it and circled it.
- The Rocket Design screen names the heat shield of a rocket with a lunar lander on top and no capsule, the
  lander's ascent stage's, where it warned of none though the flight computer counted it.
- A launch from a pad with a Pad Service Port runs on past ignition to T-0: once the deluge was poured at T-6,
  the empty port read no-go on the board and the count held with the engines lit. From ignition on, the deluge shows
  as go, its water poured over the pad, till the count is recycled, scrubbed or stood down.
- A rocket climbing into a low orbit where another rests takes the nearest spot with room beside it, as one
  coming in from its cruise does: it used to come out inside the other, and both broke. Where each rocket rests in
  its orbit is kept with it, so one whose part of space is not loaded is kept clear of all the same, and a rocket
  taken away or set down is forgotten there.
- A small starship's faces no longer fight as the eye moves: only its windows' glass is drawn see-through,
  the rest of it solid, where the whole ship was drawn see-through and faces in one plane swapped places from frame to
  frame; and no two of its faces lie on one another any more: a doorway's frame on the bulkhead's wall, the raised
  cab's grating on its base, the Orbiter's glare shield, the suit locker's panels and the bunks' boards.
- The Flight Computer's fail lamp reads dark while nothing fails, where its unlit glass and word were bright
  enough to read as lit.
- A small starship's wings meet its hull cleanly: the blended delta's leading edge meets the hull 1.2 further
  aft, so the airlock's boarding stair comes down clear of the wing, where it came down through it and the wing stood
  over the door's sill, and the wedge between its root and the hull's cut corner is closed; the stub wings' root stands
  at the hull's side, where it reached 0.3 into the cabin.
- A small starship is boarded through its airlock's door: its outer door, as high as the passages, its leaf
  and frame bent with the hull's corners at its top and its foot as an aircraft's door follows its fuselage, opens and
  shuts with a click, in its dock, on the land and in flight; opening on the land, it lets its boarding stair down
  from a bay under the airlock's floor, a player walking up it and in; in the air and in space it opens with no
  stair. An airlock never stands open inside and out at once: it cycles, its outer door opening shutting the doors at
  its ends and either of those opening shutting it, so a ship just built is boarded from outside with one use. Before,
  the door was a block high and, used, put the player inside or outside at once.
- A player walks a small starship from its cockpit's doorway to its tail: the workshop's crafting table,
  smithing table, furnace and barrel and the holds' barrels stand against the hull's walls, on the floor, the walkway
  between them clear, where they stood in it a block over the floor; small cargo's barrels too, in their racks; the
  computing module's stool tucks under its desk; and the Orbiter's flight deck steps back from its doorway, its
  threshold flush with the airlock's floor, where its half step stood across the doorway and a player's head met the
  door's frame.
- A starship's furniture shows the game's own blocks without the mod shipping any of the game's art: the
  workshop's and the holds' pieces and the quarters' bunk's wool are drawn into their models' textures from the game's
  own files as the game loads.
- Climbing over a world of the Solar System, the ground stays drawn under the climber from as high as the
  game's sight reaches down to the top of the world: over the Moon, between about 250 and 320 high, it went black, out
  of the game's sight and with no air to haze it, till the far map's picture took over at the top.
- A space suit worn whole keeps the cold of a vacuum out, whatever the vacuum reads, as no air is there to
  carry the wearer's warmth away: out in space, frost crept over the view of a player sealed in a lunar suit, held just
  short of hurting them.
- A starship nobody owns lets anyone through its airlock door, as it lets anyone fly it: before, its door did
  nothing, used from outside or from inside.
- At a ship's helm, the helm's keys win over any other on the same key, so the boost boosts the ship and J
  changes its autopilot, as their keys say; before, the boost's key, then B, also opened the Core's screen of the body
  over the helm, and no boost came. Up from the helm, B opens the body's screen as before.
- A ship meeting the land too fast is harmed: over 5 blocks a second, the blocks it meets the land with are
  holed, one more for every 5 blocks a second past that, its feet, wheels and underside first, each a hole its part
  holds round; over 30, its crew are hurt too. Before, a ship stopped dead on the land at any speed, unharmed. The
  figures are estimates.
- A ship's ORBIT autopilot, over the line in space, levels the ship out on the plane of the low orbits, keeping
  its heading, and only then lets go; before, it let go at the line with the nose still up at 55 degrees and the
  throttle open, and the ship climbed on through space for good.
- A system's space has no bottom: a ship flown down where no world lies under it, or a player there, is no
  longer taken away 128 blocks down as fallen out of the world, a ship lost with its pilot left floating; going down
  is as free as going up. Coming down over a world still passes into it.
- A landing platform is free again a few seconds after the stage it holds is taken away or moved off it;
  before, it held that stage for good, and no other stage could land on it.
- The Overworld's clouds seen from space drift on smoothly as the world turns; every second they jumped back
  a little, as their cover was drawn anew, and the world turned a tick at a time.
- The Moon has no air to fade its land: coming down onto it, its ground no longer turns black from a couple of
  hundred blocks up, nor shows as a dome of loaded land ringed in black, the fog the black of its sky closing it in;
  from its ground up, as on the way up past the build limit, the far map goes on from the loaded land to the
  horizon, and nothing fades the land short of it.
- An airlock's boarding stair, and the Side Door hold's own, keep their climber between their rails, as they
  are drawn: the outer door's opening, a block wide, lets a player through only near its middle, and one who went up
  the stair along its edge, the rails nothing to the touch, stopped at the top against the door's frame.
- ORBIT hands a ship back level and steady on the plane of the low orbits, not as its nose still swings up
  to level: let go turning, the nose went on up to three degrees past it.
- A ship waiting for the land ahead of it to load waits as it was, its turn, pitch and speed held: they went on
  gathering while it stood, unseen, to swing it all at once as it went on.
- Blocks aboard moving structures, a Create train's among them, work as on the ground: a
  click on one reaches it, where the train took the click for its own carriage behind the block; a menu or a desktop
  shown on a monitor aboard stays open, where it closed as it opened; a monitor's or a case's screen aboard shows its
  machine's picture, and a ship's cabin its readings in flight, where they stayed dark; a model of the Core's aboard
  moves as it does on the ground; and a part standing in the world, a structure's hands or a zipline behind a block
  aboard no longer take the click meant for it.

## [0.5.3a] - 2026-11-04

Codename: Boron.

## [0.5.2a] - 2026-10-14

Codename: Boron.

## [0.5.1a] - 2026-10-14

Codename: Boron.

## [0.5.0a] - 2026-10-13 - The Start Me Up Update

Codename: Boron.

### Added
- Design: The design of J's Space, in `space/docs/design`, before any of its code: one page per subject, from
  the universe, its twenty-six star systems and every world to minerals, travel, propellants, rockets, energy, life
  support, satellites, exploration, starships, ruins and Enigmatic sites, mining, cargo, terraforming and
  megastructures, and what it does with J's Computers; each page says how its system works, and the first page gives
  the order of building. J's Core's design follows it where they meet: its basic cable, pipes and battery, which any
  mod uses on its own, its containment of exotic matter, the dead stars that give exotic matter, and the space module
  of the closed exo-suits.
