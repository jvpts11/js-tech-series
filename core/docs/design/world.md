# The world

What J's Core gives every mod about the world itself: terrain and biomes, ores and where they lie, reservoirs in the
rock, structures, dimensions with their rules, sky, day and weather, other laws of physics, worlds that change, data
kept over areas, and chunks kept loaded. Which ores, structures and worlds exist are each mod's; the kits they are
made with are the Core's.

## What exists today

Everything this page designs is built, as of November 2026, except what *Still to build* at the end lists: terrain and
biomes declared in code down to their noises, density functions and surface rules, with the Core's own kinds of
density function, any mod's world changed as data, landforms, rock in layers, seas of any liquid, veins, their field
manual and prospecting, reservoirs, structures and settlements, any mod's structures tuned by an operator, finding
things, map markers, the sky, the day and the weather of each dimension, the physics kit, worlds that change, large
edits undone and saved as structure files, fields over chunks, chunks kept loaded with a reason each and by the
server's rule while their owner is away, the Space Persistor, and the proof that the same seed makes the same world on
any number of threads. Carbon added structure pieces that choose their template as they are placed, big blocks raised
whole by a structure, cables a structure lays finding their links on the first tick, a mod's own loot tables (a
structure's chests) written beside its blocks', and the network reading the world's events. How a mod uses it, with
code: [The world](../WORLD.md).

## The design

The kits below gather in one place, for any mod, the kind of things TerraBlender, Tectonic and Terralith, Lithostitched
and the planets of Ad Astra and Galacticraft do, and more.

### Terrain and biomes

- **A biome kit**: biomes registered into any dimension, and into the Overworld by weighted regions beside other mods'
  biomes, as TerraBlender does, natively.
- **Terrain declared in code**: builders for noise, density functions and surface rules, which the data generation
  writes, so each world is one readable declaration.
- **A library of landforms**, as data, which any mod adds to: craters with their ejecta, rays and central peaks,
  scattered by size; dunes; canyons and rilles; lava tubes lined with basalt and open to the sky through skylights;
  caves, grottos and pits; ice sheets and glaciers; geysers, vents and cryovolcanoes; sinkholes; salt flats; mesas;
  silica terraces; spider channels; ridges and layered mounds; shield volcanoes and stratovolcanoes. A landform can be
  bound to a region of a world's map, so it lies where the map has it.
- **Biomes in two scales**: a world's real zones where its map has them, and inside each, its biomes in patches a few
  kilometres wide, read off two noises of the terrain as the game's own worlds read theirs.
- **Seas, lakes and rivers of any liquid**: the methane of Titan, the liquid oxygen of Terminus, freezing or boiling
  away by the temperature of the place.
- **Rock strata**: host rocks lie in layers by depth and region, so veins cross real strata; J's Geology adds rocks.
- **Climate per biome, in real values**: temperature in °C and rain in mm a year, with seasons, for J's Agriculture and
  J's Oceanics.
- **More kinds of density function** to build terrain with: terraces, ridges, powers, a value moved from one range to
  another, two shapes joined smoothly, and the distance from a point.
- **Any mod's world changed as data**: a data pack puts a new density function in the place of one of the game's or
  any mod's, wrapping the old one if it likes, and changes a structure set's placement and what it holds; a biome's
  features and a structure's biomes are NeoForge's own modifiers'.

### Veins

Ores don't lie scattered: they form **veins**, zones about 3 by 3 chunks wide, dense at the centre and thinning towards
the edges, so a player finds nothing, or hundreds. The vein system is a kit any mod's ores use.

- **A vein is a deposit type**, declared by a mod as data: the minerals it brings together and the "X ore" of their
  elements ([Materials](materials.md)), its height range, its frequency, its biome preference and its host rocks.
- **A vein crosses rocks**: it can lie in any of its host rocks and extend across more than one, and every ore block
  takes the variant of the rock it replaced.
- **A vein is zoned**, as real deposits are: a mineral may lie only in its upper half (an enriched zone), only in its
  lower half, or only where the biome is of a kind (cryolite where it is cold).
- **A mod's deposits may supersede another's**: J's Industrial's real deposit types take the place of the Core's plain
  veins of the shared metals.
- **An ore generates only when an installed mod declares it uses it.**
- With veins on, vanilla's iron, copper and gold only generate in veins: their scattered placement is removed by
  NeoForge's biome modifiers, as data.
- **A little of each kind lies loose between the veins**, in small knots of a handful of blocks, as vanilla's ores lie
  scattered: as many of a kind a chunk as it is common, at its heights and in its rocks, so a player digging anywhere
  comes on some of every kind; a vein is still where the ore is.
- **Pieces of its ore lie on the surface over a vein**, as a prospector's float: about 8 a vein within its reach, on solid
  ground only, each two to four pieces cut from the ore's own picture, lying one of three ways turned any way. A piece
  breaks at once by hand and gives the ore itself, one of what its ore block gives (never a trace item), as in GregTech;
  it is walked through, and placing a block where it lies replaces it.
- **Prospecting** asks the kit for the direction and strength of nearby veins, never their coordinates, and for a vein's
  composition and size; the tools that ask are a mod's (J's Industrial's prospecting pick and scanner).
- **A field manual of the veins** for players, in the Technical Reference, written in Markdown ([Manuals](manuals.md)):
  how veins lie, how to follow and find them, and the series' veins in a table.

**Settings**, in the Core's files: turn the vein system on; it is **off by default**, and then the series' ores lie
scattered as other mods' do, with rarity by height, as plentifully as Mekanism's: knots of about nine blocks, some
thirty-five blocks of each common metal a chunk, rarer and deeper for the later ones. Each deposit type's rarity,
spread and density; how much ore lies loose between the veins (0 none); per
material, do not generate its ore; and **try brute-force
oregen**, which moves other mods' ores into veins by their common tags, works with mods that generate ores as data and
can fail with mods that generate them their own way, hence the "try".

### Reservoirs

Oil, natural gas and brines are **physical** things in the ground: they fill **reservoir rock**, porous blocks soaked in
them, under a **cap rock** that holds them in. Each block holds an amount; a well drains them one by one, and an empty
block turns back into plain rock. Nothing floods a mine, and digging into a reservoir shows it. Reservoirs are kept in
the data over areas, so every mod reads the same ones: J's Industrial's oil, J's Geology's natural gas, the lithium and
bromine brines of desert salt flats.

### Structures

A **structure generation kit**, built on vanilla's data-driven structures and their jigsaw pieces, going past them:

- **placement rules per world**: density, spacing, a minimum distance from the world's origin, terrain filters by slope,
  height and flatness, buried and half-buried placement;
- **fitting the terrain**: foundations that reach down to the ground, and carving where the ground is in the way;
- **large layouts** of many pieces, including **settlements that grow over time** up to a size set when they generate;
- **pieces that choose their template** as they are placed (`jscore:chosen`): by the distance from the world's origin,
  by a setting, by anything the world says there, the same answer for the same place in every chunk the piece reaches;
- **big blocks raised whole** where a structure places one, and **cables a structure lays** finding their links on the
  first tick;
- **weathered variants made by rule** (rusted metal, dead panels, cracked glass) instead of drawn by hand;
- **loot that adds another mod's items only when that mod is installed**;
- **structures as discoverable targets**: instruments and maps find them, imprecisely at first;
- **state kept per structure**: chambers sealed behind a team's knowledge ([Progression](progression.md)), terminals
  woken by power;
- **no overlap** with landmarks or other mods' structures;
- **any mod's structures tuned by an operator**, in a settings file: turned off, spaced out, or moved to other biomes,
  with a dump of them all.

J's Space's ruins, Enigmatic sites and cities come first, then J's Overworld's, J's Geology's and the rest.

### Places and finding them

- **Landmarks**: unique, named features of a world (Olympus Mons), with a known place, which players discover.
- **Finding things**: the nearest structure, landmark, biome or vein of a kind, answered with **levels of imprecision**,
  so an instrument can point roughly at first and exactly later. On a round world the game's search for a biome goes on
  over the whole world, coarse and then fine, where the game's own stops short.
- **Markers on maps**: an API of markers and layers, points (structures found, machines, veins found) and areas
  (satellite coverage, pollution, radiation, claims), shown through guarded adapters in JourneyMap, Xaero's Minimap and
  World Map, and FTB Chunks; with no map mod, in the maps mods on the Core have, such as J's Space's Atlas; each player
  sees what they found, and a team what it shares.

### Dimension rules by altitude

A dimension's pressure, temperature and air may **change with height in bands**, not only be one value for the whole
dimension. J's Space's Venus is one dimension: 92 atmospheres and 464 °C at the ground, falling with height to about one
atmosphere and 30 °C high in the clouds, where floating bases sit.

### Sky, time and weather

- **Each dimension keeps its own day**: its length (21 hours on Terminus), and a world locked to its star keeps the sun
  still in its sky. The Overworld's day is never touched.
- **A sky kit**: several suns, each sized and coloured by its kind of star; planets and moons drawn in the sky with
  their phases and their surfaces turning, which a telescope can look at; rings; square stars, the band of the galaxy
  and nebulae; auroras; eclipses worked out from the real geometry; the colour of the sky and of the sunset from the
  air (the blue sunsets of Mars); clouds with their own height, colour and density; haze; the colour of each world's
  air for its fog, its veil and its sky, never the Earth's blue where it has none; a veil a storm draws over the sky.
- **Sunlight by distance**: the farther the star, the dimmer the day; on Pluto the day is dark.
- **A weather kit**: kinds of weather per dimension (dust storms, acid rain, methane rain, snow of other ices, electric
  storms), with what they do to sight and to a body, registered by any mod.

### The physics kit

Areas or whole dimensions **with laws of their own**, for J's Industrial's Aleph first and J's Space's worlds next, as
visual effects and as mechanics:

- **gravity fields**: strength and direction, zero, or towards a point, applied to entities and falling things; where
  the ground pulls less, every creature's arms and legs swing slower, at the pace of the square root of the pull (0.4
  on the Moon, 0.62 on Mars), never under a quarter, and as wide as at home;
- **a rate of time**: entities and block entities, machines included, tick slower or faster;
- **light**: colour shifted as by the Doppler effect, bent as by gravity (lensing, mirages), darkness or glow with no
  source;
- **non-Euclidean space**: bigger inside than outside, regions that wrap around, shortcuts between far points, seamless
  portals;
- **space curved around masses**, such as a micro black hole;
- **rules of matter**: fluids flowing up, slow explosions.

Where the laws depart from the normal ones, **dissonance** builds up ([Hazards](hazards.md)).

### Worlds that change

- **Generating in old chunks**: when a mod or a setting brings new veins, ores or structures, they are generated in
  chunks that already exist, each chunk marked when done, away from the game's tick and within a budget.
- **Living changes**: terrain already generated changes slowly near players, by rule: water gathers in basins, ice
  melts, the surface turns into something else; an area's biome can be changed and sent to players. This is what J's
  Space's terraforming asks for.
- **Large edits** (the crater of an impact, the blast of a reactor) are planned away from the game's thread and placed
  within a budget, so the server never stalls; one can be undone, a box saved as a structure file, and a structure
  file read back as a large edit, turned.

### Travelling between dimensions

A player goes from one dimension to another **with what they ride**, a vehicle or a moving structure and everyone in
it, and arrives at a safe place. A mod groups its dimensions: a passage between two of one group, by any means (a
climb, a portal, a command), opens no screen at all, the last picture held until the ground where one arrives is in
view, never the game's "loading terrain".

### World events

In the spirit of Lodestone's world events:

- **Events on a schedule or by chance**, declared by any mod: a meteor shower, a solar storm (J's Space), an earthquake
  (J's Geology), a heat wave.
- **A warning first**: whoever has the right instrument (an observatory, a seismograph, a satellite) is warned ahead,
  as J's Space's solar storms are.
- **Effects in step for everyone**, from the sky and the sound to the screen shaking, and what the event does to the
  world (craters, radiation, cracks), within a budget.
- **Only where they make sense**: a solar storm strikes whoever is unsheltered in the inner Solar System, an earthquake
  a region.
- **Commands for operators** to start, delay or cancel an event, and a consequence setting per event.
- **Read by the network**: J's Computers warns, and can react (putting machines in safety): its QUERY lists the
  events, the network's log writes them, and a job starts WHEN an EVENT is COMING, UNDER WAY or ENDED.

### Fields over chunks

Values kept per chunk that **spread and fade** (pollution, fallout, a magnetic field, heat) are one kit: worked out away
from the tick in batches, and sent to the players nearby for the overlays that show them. The hazards stand on it
([Hazards](hazards.md)).

### Keeping chunks loaded

- **Tickets with a reason**: every chunk kept loaded says which owner keeps it, and why.
- **A budget for the server** across every owner, besides each owner's own number.
- **A map** of the chunks kept loaded, for players and operators.
- **Chunks kept with their owner away** by a rule of the server's: always (the default), never, or for so many hours of
  its running, after which they wait, still the owner's, until the owner comes back.

**The Space Persistor** is the series' chunk loader, a block of the Core's shared content, in a technological look (as
Chicken Chunks' loader). It serves any mod: a quarry far away, a station, a starship left in orbit.

- **The area is the player's**, set on the block: a shape (a square, a circle, a line, or free) with its radius, and on
  top of it chunks added or taken away with a click on the block's map. It reaches **as far as the player wants**: the
  radius has no ceiling of its own and the map zooms out; the only limits are the owner's number of chunks and the
  server's budget.
- **Energy**: whether it costs energy, and how much, is a setting of the Core's, which can also **turn its energy use
  off entirely**; then it has no port and no Protection tab.
- **Its screen** has no inventory, since it holds no items: the window is the face, with a display showing the land
  around from above in the game's map colours, chunk by chunk (the chunks it keeps outlined, another owner's hatched,
  the chunk under the pointer named in a tooltip), and beside it the counts (its own, the owner's against their
  number, the server's against its budget, the power), the shape keys, the radius, the ON/OFF switch and two lamps,
  keeping and full.

### Generation that never waits

Everything the Core generates is **safe across threads and always the same for the same seed**, so it works with mods
that generate on many threads or draw distant terrain, such as C2ME and Distant Horizons; a test proves it, making the
same land on one thread and on eight, and the same chunks all at once and one at a time.

### The experimental-settings warning

A world whose extra dimensions are the series' own, declared ahead (as J's Space's Moon), should open without the
game's warning about experimental settings; this needs reaching into the game ([Low level](low-level.md)).

## Still to build

- **Biomes added to the Overworld by region**, with their surface rules merged, belong to J's Overworld, a mod of its
  own on the Core.
- **A dimension tag, "no interdimensional link here"**, the Core's, for any mod to read: a dimension that carries it
  takes no link between networks of different dimensions. J's Space tags its dimensions; J's Computers only reads the
  tag for its Interdimensional Communication Interface; a modpack may tag others. No mod depends on another for it.
