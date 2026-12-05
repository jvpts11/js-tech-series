# Multiblocks

A **multiblock** is a machine built from many blocks placed in a shape: a furnace of nine blocks, a reactor of a
hundred. One block of the shape is the **terminal**, the one the player works it from, which holds the machine's state
and runs it; the others are its **parts**. J's Core says what the shape is, checks whether the blocks in the world make
it, and lets pipes reach the machine through the parts you mark as **ports**, or through the **entries** a player puts
where the multiblock lets them stand.

A block bigger than one block that is placed whole and builds nothing, as J's Computers' Mainframe, is no multiblock:
it is a [big block](#big-blocks).

## A pattern

*Added 2026-04-30. What was called its controller is its terminal since 2026-10-24.*

A pattern is the shape, drawn in letters, one layer at a time from the bottom:

```java
public static final MultiblockPattern FURNACE = MultiblockPatterns.declare(rl("furnace"),
        MultiblockPattern.builder("furnace")
                .layer("PIP",
                       "E#P",
                       "POP")
                .where('P', BlockMatch.blocks("mymod:furnace_casing"))
                .where('I', BlockMatch.blocks("mymod:furnace_casing"))
                .where('O', BlockMatch.blocks("mymod:furnace_casing"))
                .where('E', BlockMatch.blocks("mymod:furnace_casing"))
                .port('I', PortKind.ITEM_INPUT)
                .port('O', PortKind.ITEM_OUTPUT)
                .port('E', PortKind.ENERGY_INPUT)
                .build());
```

- Each `layer` is one height, each string one row of it. Call `layer` again for the layer above.
- `#` is the terminal. A space is any block at all.
- `where` says what a letter stands for: `BlockMatch.blocks(...)` one of those blocks, `BlockMatch.tag("...")` any
  block of a tag.
- `port` marks a letter as a port of a kind: `ITEM_INPUT`, `ITEM_OUTPUT`, `FLUID_INPUT`, `FLUID_OUTPUT`,
  `ENERGY_INPUT`, `ENERGY_OUTPUT`.
- `terminal("mymod:furnace_terminal")` names the block that stands at `#`. Matching never needs it, since the
  terminal is the one matching, but the views that show a multiblock before it is built draw it there and list it
  (its file holds it as `"terminal"`). A pattern read from a structure file names it by itself.
- The shape is found facing any of the four horizontal ways, so a player can build it turned.

### Patterns are data

`declare` keeps the pattern under its id, and the data generation writes it to
`data/<namespace>/multiblock/<path>.json`. When the game loads, the file is what counts: a data pack can ship its
own copy and change the shape, the blocks, or the ports, with no code. `MultiblockPatterns.get(id)` gives the
pattern in force.

A pattern can also be read from a structure block's file, built in the game:
`MultiblockPatterns.fromStructure(name, structureTag, "mymod:furnace_terminal", Map.of("mymod:furnace_hatch",
PortKind.ITEM_INPUT))`: the named block is the terminal, the blocks of the map are ports, air is free, and every
other block must be there as it was saved.

*Added 2026-10-22.* Or recorded off one built in the world, in the studio ([Developing](DEVELOPING.md)): on the page
of structures, catch its two corners, open the studio looking at its terminal and press **Make it a multiblock**.
The page lists the letters the recorder gave each kind of block, the first of its name where that is free (`B` for
bricks), a port block `I` or `O` by its kind, the terminal at `#` and air left free, with how many of each and its
layers as the file writes them; it may be mirrored or lie down; and beside it is the page the recipe viewers will show
of it. **Write the pattern** writes `data/<mod>/multiblock/<name>.json` in the mod's source in this run, or, with no
source of the mod here, in a data pack of the world's own, in force once its data is reloaded; **Show with the
projector** shows the pattern where it was built. In code, `MultiblockRecorder.record(level, corner, otherCorner,
terminal, name, mirrors, liesDown)` reads the same pattern.

## Places that count and give

*Added 2026-10-16.*

A letter can stand for more than "these blocks fit". `where` also takes a `Place`, which says what fits and,
besides, what a block there **counts** and what number it **gives** the formed machine:

```java
.where('H', Place.of(BlockMatch.blocks("mymod:casing", "mymod:energy_hatch"))
        .counting("energy_hatch", BlockMatch.blocks("mymod:energy_hatch")))
.where('K', Place.of(BlockMatch.tag("mymod:coils"))
        .valued("temperature", Map.of("mymod:copper_coil", 1800.0, "mymod:nichrome_coil", 2700.0,
                "#mymod:exotic_coils", 9000.0), Place.Gather.LEAST))
.limit("energy_hatch", 1, 4)
```

- **A count** gives how many of the place's blocks are of a kind, under a name. Here every `H` is casing or an
  energy hatch, and the structure counts the hatches.
- **A limit** keeps a count between a least and a most, both counted in: from one to four energy hatches. A
  structure outside a limit does not form, and its failure names the count. A limit must name a count some place
  keeps, so a misspelt name is caught when the pattern is built.
- **A number** gives each block of the place a value, by block id or by tag (written `#namespace:path`), and
  gathers the values of every such place into one: `LEAST` (a blast furnace is as hot as its coolest coil),
  `MOST`, `SUM` or `MEAN`. One key is gathered one way only.

## Entries

*Added 2026-10-24.*

An **entry** is one of the multiblock's own blocks through which something comes in or goes out: a power entry, a
coolant inlet, the socket of a data link. The multiblock says **where** entries may go, by declaring them on those
places, and the player puts each where it suits, as a real plant's connections go where its lines arrive:

```java
MultiblockPattern.builder("computer")
        .layer("RRR",
               "C#C")
        .where('R', BlockMatch.blocks("mymod:casing"))      // the rear row: casing, or an entry
        .where('C', BlockMatch.blocks("mymod:casing"))      // the front: casing only
        .entry('R', "mymod:power_entry", BlockMatch.blocks("mymod:power_entry"), PortKind.ENERGY_INPUT)
        .entry('R', "mymod:coolant_inlet", BlockMatch.blocks("mymod:coolant_inlet"), PortKind.FLUID_INPUT)
        .entry('R', "mymod:coolant_outlet", BlockMatch.blocks("mymod:coolant_outlet"), PortKind.FLUID_OUTPUT)
        .limit("mymod:power_entry", 1, 1)
        .limit("mymod:coolant_inlet", 0, 1)
        .together("mymod:coolant_inlet", "mymod:coolant_outlet")
        .build();
```

- `entry(letter, name, block, port)` lets the entry stand at any of the letter's places in place of its own block.
  Declare the place with `where` first; what fits there widens to take the entry too. A place that declares no entry
  refuses one: an entry put there fails as a wrong block, as any other would.
- An entry standing at a place is **counted** under its name, so `limit` says how many of each the multiblock takes:
  exactly one power entry, at most one inlet. A count named by a block's id, as here, is told to the player by that
  block's name ("Needs from 1 to 1 of Power Entry").
- It makes its place a **port** of its kind, as `port` does for a letter, so pipes and cables reach the terminal
  through it. An entry onto a line of a mod's own takes `null` for its port and reaches the machine by
  `MultiblockPorts.registerOther`.
- `together(first, second)` forms the structure only when the two counts are the same: a coolant's inlet never
  without its outlet. A structure whose pair differs fails as `APART`, naming both ("Takes Coolant Inlet and Coolant
  Outlet together, as many of one as of the other").
- A limit or a pair naming a count that no place, entry or inside part keeps is refused when the pattern is built.

In a pattern's file, a place lists its entries and the pattern its pairs:

```json
"key": {"R": {"blocks": ["mymod:casing", "mymod:coolant_inlet", "mymod:coolant_outlet", "mymod:power_entry"],
              "entries": [{"name": "mymod:power_entry", "which": {"blocks": ["mymod:power_entry"]},
                           "port": "energy_input"},
                          {"name": "mymod:coolant_inlet", "which": {"blocks": ["mymod:coolant_inlet"]},
                           "port": "fluid_input"},
                          {"name": "mymod:coolant_outlet", "which": {"blocks": ["mymod:coolant_outlet"]},
                           "port": "fluid_output"}]}},
"together": [{"first": "mymod:coolant_inlet", "second": "mymod:coolant_outlet"}]
```

## Turning, mirroring and lying down

*Added 2026-10-16.*

Every pattern is found in its four horizontal turns. Two more calls widen that:

- `mirrors()`: it is also found mirrored, for a shape that is not the same both ways round (eight ways in all).
- `liesDown()`: it is also found lying on its side, the terminal facing up or down (twenty-four ways; forty-eight
  with `mirrors()` too).

The formed structure's `orientation()` says which way it stands. The four turns are tried first, so a symmetric
shape reads as the turn you would expect.

A shape sunk into the ground, as a dry dock with its pit, says which layer stands on it: `ground(layer)`, from 0 at
the bottom as drawn. The layers under it are dug in, and the Structure Projector shows them under itself, the layer on
the ground level with it ([Showing a multiblock](#showing-a-multiblock-before-it-is-built)); a shape that says nothing
stands on the ground by its bottom.

A terminal that does not face the way the shape does, as a control booth's console facing the booth's back, says
which way it faces as drawn: `terminalFaces(Orientation.EAST)`, the turn that brings north round to it
(`"terminal_faces": "east"` in a file; `IStructureShape.terminalFaces()` for any shape). The Multiblock Builder reads
from a terminal's facing how the whole stands, and turns a terminal it places so; a shape that says nothing has its
terminal facing the way it does.

## Shapes that grow

*Added 2026-10-16.*

A pattern can repeat one **slice** a number of times, for a structure the player makes as long or as tall as they
want within limits: the middle layer of a tower, one oven of a battery.

```java
MultiblockPattern.builder("distillation_tower")
        .layer("CCC", "C#C", "CCC")     // the base, with the terminal
        .layer("GGG", "G G", "GGG")     // one storey, repeated
        .layer("CCC", "CCC", "CCC")     // the top
        .where('C', BlockMatch.blocks("mymod:casing"))
        .where('G', BlockMatch.blocks("mymod:tower_glass"))
        .repeatLayer(1, 2, 12)          // from two to twelve storeys
        .build();
```

`repeatLayer` repeats a layer (counted from the bottom), `repeatRow` a row (from the north) and `repeatColumn` a
column (from the west). A pattern repeats one slice at most, never the terminal's own, and no more than 512
times. The formed structure's `repeats()` says how many times the slice stands, which is what the size gives: more
storeys, more ovens, more at once. The world is read once along the slice to find how many there are, so a
structure that grows costs one check, not one per size.

## The inside

*Added 2026-10-16.*

A reactor, a boiler or a battery is worked out from **what stands inside it**. A pattern marks its inside with a
letter and an `InsideRule`; the shapes by rule below take one too:

```java
InsideRule core = InsideRule.empty()
        .with(InsidePart.of("cell", BlockMatch.blocks("mymod:fuel_cell"))
                .gives("heat", 10)
                .bonus("heat", InsidePart.Neighbour.block(BlockMatch.blocks("mymod:moderator")), 5))
        .with(InsidePart.of("moderator", BlockMatch.blocks("mymod:moderator")))
        .with(InsidePart.of("cooler", BlockMatch.blocks("mymod:water_cooler"))
                .gives("cooling", 20)
                .needs(InsidePart.Neighbour.part("cell"), 1));

builder.inside('x', core);
```

- `InsideRule.empty()` allows air and nothing else; `InsideRule.of(matcher)` allows other blocks that give nothing.
  The parts are allowed too. A block inside that is neither keeps the structure from forming.
- A **part** has a name, which is also its count: how many of it **work**. Each working block adds what it `gives`
  to a number, summed over every one.
- `bonus` gives more for each of the six neighbours of a kind: here a cell gives 5 heat more for each moderator
  beside it.
- `needs` makes a part work only with enough neighbours of a kind: a cooler works only beside a working cell. A
  neighbour is a block of a kind (`Neighbour.block`), wherever it stands, the casing included, or a working block of
  another part (`Neighbour.part`).
- Needs settle from the parts that need nothing outwards, so a chain works (a relay beside a cooler beside a cell),
  and two parts that only need each other never work.

The inside's counts and numbers come out with the rest: `formed.count("cell")`, `formed.value("heat", 0)`, and
`formed.inside()` lists every place inside, the empty ones too, which is the volume of a tank.

## Shapes by rule

*Added 2026-10-16.*

Some structures have no fixed drawing: the player builds them to any size within limits. Three shapes come by rule;
each is checked from its terminal, which stands anywhere on the shape.

| Shape | What it is | Like |
|---|---|---|
| `BoxShape.of(frame, face, inside, sides, height)` | any box, a frame on its twelve edges, faces between them, an inside | a dynamic tank |
| `WallsShape.of(floor, wall, inside, area, height)` | a floor of any outline, walls round it as high as they run | a smeltery |
| `CuboidShape.of(unit, sides)` | any cuboid filled with units | a crafting processor |

```java
BoxShape TANK = BoxShape.of(
                Place.of(BlockMatch.blocks("mymod:tank_casing")),
                Place.of(BlockMatch.blocks("mymod:tank_casing", "mymod:tank_glass", "mymod:tank_valve"))
                        .counting("valve", BlockMatch.blocks("mymod:tank_valve")),
                InsideRule.empty(), new Limit(3, 18), new Limit(3, 18))
        .limit("valve", 1, 8);
```

- **A box** is found by walking along its shell from the terminal to its edges, then along an edge for its depth:
  it is whatever size the player built. A box larger than its most fails as too large rather than forming smaller.
  `sides` limits both horizontal sides, `height` its height; each side is counted with its shell, so a 3 by 3 by 3
  box has one place inside.
- **A floor and walls** start from the place behind the terminal (which stands in a wall), go down to the floor,
  fill out the floor's outline at that level, and rise layer by layer while the walls run unbroken. The corners
  where two walls meet are not needed. `area` limits how many places the floor has, `height` how high the walls are,
  the floor not counted. A gap in a wall lets the inside run out, which reads as a floor too large.
- **A cuboid** runs from the terminal along each axis as far as its units go, and every place of it must hold a
  unit. Count the kinds of unit through the unit's place ("at least one storage unit").

No side of a shape by rule is longer than 64 blocks, and no floor larger than 4,096 places.

## Checking the shape

*Added 2026-04-30. The full result, for every shape, added 2026-10-16.*

Every shape, drawn or by rule, is an `IStructureShape`, checked against the world from its terminal. Read the
world through `MultiblockPatterns.provider(level)`, with places packed by `PatternMatcher.encodePosition`:

```java
ShapeMatch result = MyContent.TANK.check(MultiblockPatterns.provider(level),
        PatternMatcher.encodePosition(pos.getX(), pos.getY(), pos.getZ()));
switch (result) {
    case ShapeMatch.Formed formed -> {
        // formed.parts(): the shell but the terminal; formed.inside(): the places inside
        // formed.sizeX(), sizeY(), sizeZ(), repeats(); formed.count("valve"), formed.value("heat", 0)
        // formed.orientation(), formed.ports() (for a pattern, its entries' places among them)
    }
    case ShapeMatch.Failure failure -> {
        // failure.wrong(): BLOCK, COUNT, APART or SIZE
        // failure.at(), relX(), relY(), relZ(): the place, and its offset from the terminal
        // failure.wanted(): the letter, the part of the shape (frame, face, inside, floor, wall, unit),
        //                   the count's name (the first of a pair that goes together), or the size (x, y, z, area)
        // failure.found(): the block found there, the number found, or the second of the pair
    }
}
```

When no way of standing forms, the failure told is the one of the way that went furthest before failing: the way
the player most likely meant, so the place it names is one they can see is wrong.

The older form, for a pattern in its four turns, still works:

```java
IMatchResult result = MultiblockPatterns.match(MyContent.FURNACE, level, terminalPos);
if (result instanceof IMatchResult.Success formed) {
    // formed.rotation(): which way it was built
    // formed.slavePositions(): every part's place
    MultiblockPorts.stamp(level, formed);
} else if (result instanceof IMatchResult.Failure failure) {
    // failure.expectedChar() and failure.actualBlockId(): what was wanted where, and what is there
}
```

Check when the terminal is placed or used, and when a part next to it changes; a failure says which place is
wrong, which is what a player needs to be told.

### In a pattern's file

*Added 2026-10-16.*

Everything above is written to the pattern's file, so a data pack changes it as freely as the drawing:

```json
{"layers": [["CHC", "C#C", "CCC"], ["GGG", "GxG", "GGG"], ["CCC", "CCC", "CCC"]],
 "key": {"C": {"blocks": ["mymod:casing"],
               "value": {"key": "heat", "by": {"mymod:casing": 2.0, "#mymod:hot": 5.0}, "gather": "least"}},
         "H": {"blocks": ["mymod:casing", "mymod:hatch"],
               "count": {"name": "hatch", "which": {"blocks": ["mymod:hatch"]}}},
         "G": {"blocks": ["mymod:glass"]}},
 "limits": {"hatch": {"least": 1, "most": 4}},
 "mirrors": true, "lies_down": false, "ground": 0, "terminal_faces": "north",
 "repeat": {"axis": "y", "index": 1, "least": 1, "most": 6},
 "inside": {"letter": "x", "rule": {"allows": {"blocks": ["minecraft:air"]}, "parts": [
     {"name": "cell", "which": {"blocks": ["mymod:cell"]}, "gives": {"power": 5},
      "bonuses": [{"key": "power", "of": {"tags": ["mymod:moderators"]}, "each": 1}]},
     {"name": "cooler", "which": {"blocks": ["mymod:cooler"]}, "needs": [{"of": {"part": "cell"}, "least": 1}]}]}}}
```

A count with no `which` counts every block of its place, and a limit with no `most` has none. Only matchers made
with `BlockMatch` can be written: a pattern that fits a place, counts, takes an entry or reads its inside with code
of its own cannot go to a file, and the data generation says which.

## A machine that is a multiblock

*Added 2026-10-16.*

A machine of the Core's kit ([Machines](MACHINES.md)) becomes a multiblock's terminal with one call in its
constructor. The player builds the structure block by block, in any order; it forms when it stands whole:

```java
public TankBlockEntity(BlockPos pos, BlockState state) {
    super(MyContent.TANK_ENTITY.get(), pos, state, 0, MachineEnergy.fe(10_000, 1_000, 0));
    formsWith(MachineStructure.of(MyContent.TANK_SHAPE)
            .parallel(formed -> Math.max(1, formed.count("valve"))));
}
```

- Until the structure stands whole the machine is **Not formed** (its screen and its face say so, `UNBUILT` on the
  LCD) and does no work. Once it forms, `structure().formed()` is true, its parts are bound to it, and
  `size()`, `repeats()` and `structure().get()` (the whole result, its counts and numbers) say what was built.
- `parallel` says how many recipes it runs at once from what was built: by its size, by its parts, by what is inside.
  `structure().parallel()` gives the number, none while it is not formed.
- Its screen is the machine's screen, with the same tabs as every machine.
- **Jade** shows whether it is formed, its size when Shift is held, and how many it runs at once; or, while it is not
  formed, what it needs and where: "Needs Block of Iron at 1, 1, 1 from the terminal; found Dirt", "Needs from 1
  to 4 of valve; has 0".
- **Only its owner and those its owner lets break it** break the blocks of a formed structure, whatever blocks they
  are, as with every owned block ([Ownership](OWNERSHIP.md)).
- Breaking any block of it undoes the structure; the terminal keeps what it holds.

It is checked again only when a block changes in the box it watches (everything its shape can reach while it is not
formed, its structure and the places beside it once formed), a few ticks after the change, and once a minute besides,
never every tick. It is never checked while a chunk it reaches is not loaded, and a chunk that unloads never undoes
it: it stays as it was until it can be read again. `LevelStructures.of(level).terminalHolding(pos)` says which
formed structure a place belongs to. A terminal that shows what stands in its places, as an entry drawn where the
player put it, overrides `structureChecked(level)`, which runs each time the structure was checked again, formed or
not, so it reads them at once (*added 2026-10-24*).

### Formed into one model

*Added 2026-10-16.*

A structure can turn into one detailed model once it forms, a boiler's riveted drum, a turbine's casing with its
rotor turning, in place of the blocks it was built of:

```java
formsWith(MachineStructure.of(MyContent.TURBINE_SHAPE)
        .merges()                                // its plain blocks merge into the model once formed
        .formingSound(MySounds.TURBINE_FORMS)    // heard as it forms
        .formingAnimation("form"));              // played once on the model as it forms

// On the player's game, the terminal's renderer draws the model over the whole structure:
event.registerBlockEntityRenderer(MyContent.TURBINE_ENTITY.get(), context -> KitBlockEntityRenderer
        .<TurbineEntity>formedOnly(rl("turbine")).build());
```

- **Only plain blocks merge**: a block with no block entity and no liquid in it. Each turns into a formed part
  (`jscore:formed_part`) that draws nothing, remembers the block it was and stands in for it: it breaks as slowly,
  sounds and lights as it did, a pick block gives the block, and breaking it drops that block. The terminal, the
  ports and every block with a block entity stay as they are, so pipes and cables still meet them.
- **Breaking a block of it undoes the structure**, and every formed part turns back into the block it was, with a
  puff where each stood. Breaking the terminal gives them all back in the same tick (*changed 2026-10-24*); a formed
  part whose terminal is gone some other way, or no longer holds it, turns back by itself within five seconds.
- **Its whole front is the terminal's face** (*added 2026-10-24*): a formed part standing in the plane of the
  terminal's front, clicked on that front, works the terminal as a click on the terminal does, so a click anywhere
  on the front of a formed multiblock opens its screen. Its other faces are left to what the multiblock declares.
- **The model** is the one of the Core's ([Models](MODELS.md)) the terminal's renderer names, made as the structure
  stands facing north, as its pattern is drawn, its origin on the middle of the terminal's floor; it is turned,
  mirrored or laid down as the structure was built. While it is not formed the terminal's own model shows
  (`formed(model)` keeps a model for that, `formedOnly(model)` draws nothing then). A damaged machine's cracks show
  across the whole model.
- A structure is checked through its formed parts as through the blocks they were.

### Shaped as the model

*Added 2026-10-29.*

A formed part is a whole block unless its model says otherwise. Declare the model formed from the structure's
pattern, and that it adapts to its mesh, and each formed part takes the shape of its own part of the model: what walks
on it stands on the model's floor, a ray or an arrow stops at the model's wall, a gap in the model is a gap to look
through, and the player aims at the model's faces and sees each block outlined by the model's own edges.

```java
public static final DeclaredModel TURBINE = CONTENT.model("turbine")
        .file("jsmodels/turbine.bbmodel")
        .texture("textures/model/turbine.png")
        .formedFrom(rl("turbine"))          // the pattern it is the formed model of
        .adaptToMesh(true)                  // its blocks stand as the model is drawn
        .register();
```

- **Whole unless asked** (*added 2026-11-29*): `adaptToMesh` is false by default, and a formed model without it keeps
  its blocks whole to collide with, outline and aim at, while the model is still drawn over them. A processing
  machine wants that: a block to stand on and click, whatever its model's curves. Ask for the mesh when the structure
  is walked through or worked by its pieces, as a ship, a landing pad, a dock or a research centre with doors to open.
  Models a plan lays ([Built by a plan](#built-by-a-plan)) always adapt. (Until 2026-11-29 every formed model shaped its
  blocks by its mesh.)

- **The data run works the shapes out**, since a server has no models: it reads the model at rest, shares its faces
  out among the blocks of the pattern, as the structure stands facing north round its terminal, and writes
  `data/<mod>/formed_shape/<model>.json`, each block's boxes in sixteenths of a block. A block whose faces would make
  more than 32 boxes is worked out in eighths, that block alone. The file is sent to the players, whose own collisions
  read it. (Until 2026-10-29 a block worked out in eighths was written twice its size, and its file did not read.)
- **Solid through, not a shell** (*added 2026-11-03*): a block takes the sixteenths its faces pass through and those
  within the solid the model's faces close, so a seat, a console or a thick wall is solid through and through, and a
  player or a thing pushed against it never ends up inside it. A point is within when every line through it along the
  three axes, followed from either end, has gone in through the model's faces more often than out, a face's way out
  being its front; asking all six ways keeps a model that is not closed everywhere, a lone panel or a window's edge,
  from filling the room beside it. Make the model's solids closed, their faces facing out, and they are filled.
  (Until 2026-11-03 only the sixteenths the faces passed through were taken: a shell.)
- **The run stops when model and pattern have drifted apart**: a block of the pattern with no face of the model in
  it, or faces more than a block outside the pattern, each named by its place from the terminal. A block with no face
  in it whose middle lies within the model's solid, as the middle of a thick body does, is not drifted: it is solid
  where it lies within (*added 2026-11-09*). Faces less than a
  block outside, a lip or a rotor's tip, are carried by the nearest block of the pattern, pressed onto its side.
- **A face on the wall between two blocks** belongs to the block whose solid it closes, the one it faces away from,
  as a floor closes the block under it; or to the one it faces, when the other is not the structure's.
- **Turned as the structure stands**: each formed part knows which block of the model it is and how its structure
  stands, and takes that block's shape turned so; each shape is worked out once for each block and way of standing,
  and shared by every structure of the model. A structure aboard a moving structure keeps its shapes, turned as it
  turns.
- **On the player's game the model is aimed at, not the boxes**: a look that finds a formed part is followed again
  against the faces of the model, so the crosshair rests on a curved wall where it is drawn, and a gap the boxes
  close is looked through. The block aimed at is outlined by the model's sharp edges, and where the block's walls cut
  its faces.
- A model formed from a pattern that repeats has no one size, and is refused. The terminal, which draws the model,
  keeps its own block's shape.
- **What its blocks do aboard** (*added 2026-10-29*): the model may say that a kind of its blocks does aboard a moving
  structure something else than the block does alone, written into its shape file, so the same seat is a couch in a
  capsule and a chair in a lander's cabin. A merged block reads it before its own block's data
  (`BlockAboard.at(level, pos)`).

```java
CONTENT.model("capsule").file("jsmodels/capsule.gltf").formedFrom(rl("capsule"))
        .aboard(CREW_SEAT.getId(), new BlockAboard(Optional.of(new BlockAboard.Seat(0.1, false, true)),
                Optional.empty(), Optional.empty(), Optional.empty()))
        .register();
```

- **Pieces outlined whole** (*added 2026-11-03*): a model may name pieces a player takes for one thing each, a door,
  a seat, a console, however many blocks they stand in. Each piece is a few convex solids round it, in the model's
  space, faces facing out; aimed at from any block it stands in, the whole piece is outlined by its solids' sharp
  edges, in place of the part of the model in the block aimed at, and the rest of the block is outlined as before.
  A program making the model writes them beside its file, `<file>.pieces.json`, which the data run reads into the
  shape file; or a mod declares them, `FormedShapes.declarePieces(model, pieces)`. A piece may name the block of the
  model it works by, `uses`: used from any other block it stands in, it is used through that one, aimed where the
  player aimed, so a seat whose back stands in the block over it is sat in from its back.

```json
{"pieces": [{"name": "seat", "solids": [[-0.2, 0.95, 3.87, ...], [-0.48, 1.28, 3.75, ...]], "uses": [-1, 1, 4]}]}
```

- **Doors** (*added 2026-11-03*): a piece with a leaf, `shut`, is a door. Used from any block it stands in, it shuts
  if it is open and opens if it is shut (`FormedDoors.use`); while it is shut, the sixteenths of its blocks whose
  middles its leaf's solids hold are solid, so a leaf a sixteenth thick is enough. It needs `uses`, the block that
  keeps, with the blocks its leaf stands in, whether it is shut (`FormedPartBlockEntity.movedDoors`), so the state
  goes wherever the structure goes and reaches the players. It stands open as its structure forms, or shut with
  `"starts_shut": true`. Its `moves` name the bones of the model that move with it, its leaf first, which no block
  takes a shape from: the mod drawing the model moves them as the door stands (`FormedDoors.shut(level, uses, name,
  startsShut)`). Before a player moves a door the Core posts `FormedDoorEvent`; cancelled, the door stays as it is,
  as an airlock keeps one of its doors shut while the other is open, and the mod tells the player why.
- **Doors hold air** (*added 2026-11-03*): a block a door's leaf stands in seals a sealed room as a door
  (`FormedPartBlockEntity.holdsLeaf`): as the block it was while the leaf is shut, letting the whole face through
  while it is open (`leavesShut`), and always keeping the rooms on its two sides apart, so their pressures even out
  through it only while it is open. A piece may ask for rooms, `rooms`, the blocks of the model a room is looked for
  at, as an air vent asks: the block it works by asks for them while it stands, wherever its structure goes. A door
  asking for the rooms on both its sides makes each section of a ship its own room. A door or a crack that opens
  onto a wall lets nothing through.

```json
{"name": "pressure_door", "solids": [[...]], "uses": [-1, 1, 0], "shut": [[...]], "moves": ["door_leaf"],
 "rooms": [[-1, 1, -1], [-1, 1, 1]]}
```

- **A block that keeps itself stands as the model too** (*added 2026-11-03*): a block of a plan that keeps something
  of its own (`IPlanMember`), a locker that keeps its stores and its click, is told which block of its part's model it
  stands for as its part forms (`partFormed(level, pos, formed, place)`). Kept by its block entity, which says so
  with `IFormedPlaced`, the place is aimed at and outlined from the model as a merged block is; and the block may take
  that block's shape, `FormedShapes.get(level, place.model()).map(shape -> shape.shape(place))`, its block declaring
  `dynamicShape()`, since its shape is no longer its state's alone.

### Damaged where struck

*Added 2026-10-30.*

A formed model shaped as above can be struck: a hole, a crater, a burn or a dent is laid on its faces where the
damage happened, and the blocks it reaches collide, are aimed at, are outlined and are drawn as the damage left them,
on the ground and aboard a moving structure alike. The model's file never changes; the damage is a record kept by the
blocks, and taking it away mends the model.

```java
// A grain from space holes the hull where it hit, a tenth of a block across.
FormedDamage.strike(level, hit.getBlockPos(), DamageStamps.MICROMETEOROID, hit.getLocation(),
        Vec3.atLowerCornerOf(hit.getDirection().getNormal()), 0.1, level.random.nextLong());

// The hull mended: every strike on that model let go of.
FormedDamage.erase(level, pos);
```

- **A stamp is a kind of damage made once as geometry** (`DamageStamp`): how far out its hole's rim is and how rough,
  the field that pushes the faces round it (petals bent in or out, a crater, a sagging melt, a dent with folds or a
  plain one), and the pixels its edge is drawn with (torn bare metal, soot, a ring of spall, char and the last of a
  burn's glow, a few scrapes). The Core declares six in `DamageStamps`: `IMPACT`, `EXPLOSION`, `MICROMETEOROID`,
  `BURN`, `COLLISION` and `DENT`. A mod declares more from its constructor with `DamageStamps.declare`.
- **A strike lays a stamp where it struck**, turned by the way the surface faced there, at the damage's size, by a
  seed that gives its rough rim and its petals. Every block of the model the stamp reaches keeps its record
  (`CellMark`: the stamp's name, the point and the way in the model's space, the size, the seed), saved with the block,
  carried with it aboard a moving structure and sent to the players who see it.
- **Only the hull is struck**: a stamp moves and cuts the faces lying no more than `MeshDamage.SKIN`, 0.22 of a block,
  under the outermost face right over them, looking down the way the surface faced; the skins of a hull, not what
  stands behind them. A hole in a cabin's wall never cuts the seats inside, and a solid thing standing out of the hull,
  a hub or a bracket, is holed round and keeps its own body.
- **The same damage everywhere**: the server and every player's game work the reached blocks' faces out from the
  model's own file as its mod ships it, so the same records make the same faces. Round each strike, and only within its
  reach (1.8 times its size), the faces are cut finer, pushed by the stamp's field and cut away within its rim. Each
  reached block then takes its boxes from its faces as they were left, by the same count as the shape file's, and is
  aimed at and outlined by them.
- **Drawn damaged**: the player's game draws the model with the struck faces as they were left and the pixels of each
  strike's edge over them, sixteen to a block, dithered where they shade. The model's faces far from every strike stay
  as they are, and its animations go on.
- **Erasing** (`FormedDamage.erase`) lets every block of the model go of its strikes; `FormedDamage.marks` reads the
  strikes laid on a model, gathered from all its blocks.
- **A lost block** (*added 2026-10-30*): a merged block broken or blown away, not carried with its structure nor given
  back as the block it was, is lost from a model that stays whole: its place leaves the model and its shape, every
  face within it goes, and a stamp tears the edges round it in the blocks beside it, which keep the record of the
  loss and of the block that stood there. The stamp is the cause's: a mod about to break a merged block says what
  breaks it with `FormedDamage.blame`, and explosions already do (an explosion from inside the model tears it outward,
  one from outside like an impact); a loss nothing is blamed for is a plain impact. A block of the kind lost put back
  there merges again and mends it: by a player's hand at once, by any other means with `FormedDamage.mend`.
  `FormedDamage.lost` counts what a model has lost. A pattern's structure still comes apart when a block goes, and so
  does a plan's part unless the plan holds (`PlannedBuild.holed()`, below).
- **Blows of moving structures** dent them (*added 2026-10-30*): a moving structure that strikes something at 4 metres
  a second or more is dented where they met, its folds deeper past 10, the dent bigger the harder the blow.

```java
// A rocket's parts hold when a block of theirs is broken, as a hull does; the launcher's, after them, come apart.
PlannedBuild build = new PlannedBuild(plan, origin).holed(part -> part < rocketParts);

// About to break a merged block by a laser: its hole is the laser's.
FormedDamage.blame(level, pos, LASER, 0.6);
level.destroyBlock(pos, false);
```

### Worked by hand

*Added 2026-10-25.*

A formed model can have parts the player works in the world, without opening the screen: a glazed door that swings
open, the places behind it where a part is set by hand, a green button that starts the machine. They are named by
the model's bones:

```java
public static final InteractiveModel HANDS = InteractiveModel.of(MyContent.CABINET_MODEL)
        .door("door_0", Hinge.vertical(-23, 92).turns(-90))         // swings out a quarter turn on its hinge
        .places(9, place -> "place_" + place,                       // the bone of each place,
                place -> place,                                     // the slot of the terminal it shows,
                place -> "door_0")                                  // and the door it lies behind
        .control("button_start", IHandControl.START)
        .control("button_stop", IHandControl.STOP);

// In the terminal's constructor:
formsWith(MachineStructure.of(MyContent.CABINET_SHAPE).merges().handsOn(HANDS));
```

- **A part is its bone and every bone whose name starts with the bone's and an underscore**, so `place_0` is
  `place_0_sink`, `place_0_cooler` and the rest: a place drawn by a bone for each thing it may hold is one part. A
  part whose bones draw nothing, or a bone the model lacks, is refused when the model is first used.
- **The player sees what they look at outlined**, by one box round the part, in place of the block's outline, and
  works it with a use click. The click goes to the server, which works it only for a player who may open the
  terminal's screen ([Ownership](OWNERSHIP.md)), is no spectator, and whose own line of sight meets the part.
- **A door** opens or shuts with a click. Its hinge is a vertical line, given in the model's pixels as the model is
  read (`x`, `z`), with the angle it opens to and how long it takes, a quarter turn in eight ticks unless
  `turns` and `inTicks` say otherwise. Whether it is open is saved with the terminal and sent to everyone who sees
  it, and it is drawn swinging.
- **A place behind a door** is reached only once its door is wholly open, and only through its doorway, never
  through the structure's walls. A click with something in hand sets one of it in the place's slot, if the slot is
  empty and takes it; a click with an empty hand takes out what the slot holds. The slot is the terminal's inventory,
  so the screen shows the same thing. A place behind no door (`place(bone, slot, null)`) is always reached.
- **A control** does its action when clicked: `IHandControl.START` and `STOP` turn the machine on and off, as its
  screen's switch does; any other is a lambda given the terminal and the player.
- The model's places are worked out round the terminal, so they keep their precision however far from the world's
  origin the structure stands.

## Ports

*Added 2026-10-05.*

A part block entity extends `MultiblockPartBlockEntity`; register its capabilities once, and the parts that are
ports pass pipes and cables through to the terminal:

```java
// In your mod's constructor:
modBus.addListener(RegisterCapabilitiesEvent.class,
        event -> MultiblockPorts.register(event, MyContent.FURNACE_PART_BE.get()));
```

`MultiblockPorts.stamp(level, formed)` marks each part with the port the pattern gives it, or as a plain part. A
pipe against an item input port then reaches the terminal's items; against a plain part, nothing. The
terminal says what each port opens onto by implementing `IMultiblockPortHost`.

Ports come for items, fluid and energy, and for each other state of matter (`GAS_INPUT`, `SLURRY_OUTPUT`,
`PLASMA_INPUT` and the rest); the terminal answers the matter ports in `matterPort(kind, part, side)` with the
store of the port's state.

### Ports as blocks of their own

*Added 2026-10-16.*

A port can also be a block the player places **anywhere on the shell**, as the valves and hatches of a real plant,
so the connection goes where the line arrives. A mod registers one block for each kind, with its own look, on the
Core's `MultiblockPortBlock` and `MultiblockPortBlockEntity`, and puts the blocks in the tag
`MultiblockPorts.PORTS` (`jscore:multiblock_ports`):

```java
public static final BlockEntry<MultiblockPortBlock> ITEM_HATCH = CONTENT.block("item_hatch",
        properties -> new MultiblockPortBlock(properties, () -> MyContent.HATCH_ENTITY.get())).register();

public static final class HatchBlockEntity extends MultiblockPortBlockEntity {
    public HatchBlockEntity(BlockPos pos, BlockState state) {
        super(MyContent.HATCH_ENTITY.get(), pos, state, PortKind.ITEM_INPUT);
    }
}

// In the capabilities event, once for the type:
MultiblockPorts.register(event, MyContent.HATCH_ENTITY.get());
```

- A shape lets ports stand on its shell by taking the tag where they may stand:
  `Place.of(new BlockMatch(List.of("mymod:casing"), List.of(MultiblockPorts.PORTS_TAG)))`. Counting them is a
  `counting` of their blocks, as for any place, so a limit says "from one to four". For a drawn pattern whose
  connections are blocks of its own and go only on some of its places, declare them as [entries](#entries).
- There is a kind for each resource: items, liquid, energy, each other state of matter (gas, supercritical fluid,
  slurry, plasma, exotic matter), in and out, and `HEAT`, which flows both ways. An energy port meets a cable of
  J's Energy with its terminal's voltage class, and FE as FE.
- A line of a mod's own (J's Industrial's compressed air) reaches the terminal through
  `MultiblockPorts.registerOther(event, capability, partType)` and the host's `otherPort`.
- **The redstone port**, `RedstonePortBlock` with `RedstonePortBlockEntity`, reads the signal round it for its
  terminal, as a lever beside the machine would; used with an empty hand it switches to giving out its terminal's
  signal, what a comparator reads of it. It never reads what it gives.

A machine of the kit that `formsWith` a structure is the host of its ports already: an input port puts items, liquid
or matter into its inputs and an output port takes from its outputs, and nothing goes the wrong way through a port.

### Groups by colour

*Added 2026-10-16.*

A dye used on a port gives it that colour, and the same dye again takes it off. **Ports of one colour are one group**,
and a recipe takes its inputs from one group at a time, so two processes never mix. The groups are numbered from 0:
the ports with no colour first, when there are any, then each colour in the dyes' order. `structure().groups()`,
`structure().groupOf(pos)` and `structure().ports()` say which is which, and Jade shows a port's kind and group.

A `ProcessingMachineBlockEntity` of more than one lane gives each group a lane of its own: the item ports of group
`n` feed lane `n`'s inputs and take from its outputs, and a group past the last lane takes nothing. Its lanes are
never evened out between them, as a one-block machine's are. Liquid and matter tanks are shared by every lane.

### Recipes at once

*Added 2026-10-16.*

`MachineStructure.parallel(formed -> ...)` says how many recipes the structure runs at once, from what was built.
A processing machine works that many at once in each lane, more with its upgrades; `recipesAtOnce()` gives the exact
number, and Jade shows it ("Runs 4 at once").

## Built by a plan

*Added 2026-10-29.*

A pattern finds a structure round its terminal. A plan says ahead what goes where, part by part, as a hangar keeps the
rocket it builds or a dock the ship: no part has a terminal of its own, and each forms by itself once every block of
it is down. A `BuildPlan` is its places, each a `PlanSpot`: where it is from the plan's origin, the block wanted there,
the part it belongs to, and which block of that part's formed model it merges as.

```java
final BuildPlan plan = new BuildPlan(2, List.of(
        new PlanSpot(new BlockPos(0, 0, 0), IRON, 0, Optional.of(place(0, 0, 0)), List.of()),
        new PlanSpot(new BlockPos(0, 1, 0), GOLD, 1, Optional.of(place(0, 1, 0)), List.of())));
final PlannedBuild build = new PlannedBuild(plan, origin);
build.start(serverLevel, ownerPos, () -> tellMyPlayers(build));   // counts once, then watches
```

- **Counted once, then one block at a time**: `start` counts what is in place; after that the world's index of
  structures tells the plan of each of its places that changes, so a block put down or taken away changes its part's
  count by one, in the same short time however large the plan. `missing(part)`, `present(spot)` and `formed(part)`
  are there for whatever shows or builds the plan, a hologram of what is missing or a crane laying the next block.
- **A part forms on its last block** and comes apart as soon as one goes, every block back as it was; the other parts
  stay as they are. A plan that holds (`holed()` for every part, `holed(which)` for some, *added 2026-10-30*) keeps
  a formed part formed when one of its blocks goes, holed there ("Damaged where struck", above), still counting the
  block missing; the block of the right kind put back in its place merges and mends it. A part's blocks merge as a structure's do, but they never look for
  an owner: the plan gives them
  back itself, when one goes or when its owner `stop(true)`s it. A block that keeps something of its own, a block
  entity, does not merge; an `IPlanMember`, with a block entity or without (changed 2026-10-30), never merges and is
  told as its part forms, to stop drawing itself, say, or to take a formed shape of its own.
- **The owner draws the formed parts**, since a merged block draws nothing; it keeps the plan and its origin, starts it
  again when its chunk loads (`stop(false)` as it unloads leaves the parts formed), and may hand it on
  (`handTo(newOwner)`), as a rocket takes its own plan when it leaves its hangar.
- **A part no owner draws** (added 2026-10-30), a piece gone its own way as a rocket's spent stage, is drawn whole
  from one of its own merged blocks: `FormedParts.drawFrom(level, pos)` tells that block to draw its part's model
  from then on, wherever it goes, standing where its shape file and its place in the model put it, turned as the part
  stands. One block of each part is enough; more draws the model again over itself.
- **Models that reach into their neighbours**: declare a part's model laid, with its own blocks and the blocks of the
  parts beside it its faces may reach into, from the block whose lowest corner is at `origin`, in blocks
  (`FormedShapes.declareLaid(model, origin, own, reach, hollow)`). The data run writes its shape file as for a
  pattern's model, its faces shared among all those blocks; it stops when one of its own blocks has no face of it, or
  faces lie more than a block outside them all. The plan says, at each place, the blocks of other parts' models
  reaching into it (`PlanReach`); a merged block takes those shapes too, only while those parts are formed, as an
  engine's blocks take the skirt rising round them from the ring under it.
- **Hollow blocks**: a round part on a square of blocks may leave the corners of a layer outside its hull. Declared
  hollow, those blocks merge with no shape at all, as the model shows nothing there; any other block with no face
  still stops the run.
- **Its hologram** (on the player's game): `PlanHologram.show(() -> holograms)` draws, each frame, what the owner says
  of its plans near the player, as the Structure Projector draws its multiblock: every block still missing as a ghost
  of itself (`Look.MISSING`), the layer to build next glowing amber (`Look.NEXT`), a wrong block outlined in red
  (`Look.WRONG`); each part's box in its own colour, with its name and its size and state written beside it, facing
  the player; and, for the nearest plan, a line across the top of the screen saying what is being built and what it
  needs.

### Laid by a machine

*Added 2026-10-30.*

A machine may lay a plan's blocks by itself, as a hangar's crane builds its rocket: a `PlanAssembler`, declared among
the owner's fields so what it holds is saved, ticked on the server and told which build to lay.

```java
private final PlanAssembler crane = new PlanAssembler(pos, this::setChanged);

public CraneBlockEntity(final BlockPos pos, final BlockState state) {
    super(TYPE.get(), pos, state);
    fields().part(PlanAssembler.KEY, this.crane).save();
}

// when its build starts or stops
this.crane.build(planned);          // or null

// in its server tick
this.crane.tick(serverLevel);

// a port of its multiblock passes the inbox on
public IItemHandler itemPort(final PortKind kind, final BlockPos part, final Direction side) {
    return kind == PortKind.ITEM_INPUT ? this.crane.inbox() : null;
}
```

- **What goes in**: its `inbox()` takes only the blocks the plan still wants, and no more of each than it wants
  (`PlannedBuild.wanted`), from whatever puts items in: a hopper, a pipe, another mod's exporter, a network. What the
  plan stops wanting, as a player lays a block by hand or a new plan takes the old one's place, comes back out of the
  same inbox to whatever pulls from it; without a build, everything it holds does. `needs()` says what it waits for,
  the blocks laid first first.
- **What it lays**: at the pace of the multiblock builder (`multiblock.blocks_per_second`), the lowest missing block it
  holds, layer by layer and in a layer in the plan's order (`PlannedBuild.next`), where the place is free, nothing
  stands in the way and no protection stops the world's own machine; each is heard as a player placing it, and the
  plan counts it as any block put down, its part forming with its last block.
- **Waiting**: with nothing it can lay, it says so (`waiting()`) and sleeps until blocks come in or the plan's counts
  change (`wake()`, which an owner calls from the plan's `onChange`), looking again once a second for a place
  something stood in.
- **Broken**: `spill` drops what it holds where its machine stood.

On a network, the kind of Operation `jscore:assemble` sets such a machine building
([Operations](OPERATIONS.md#machines-that-build-and-machines-that-wait-on-items)).

### Laid by robot arms

*Added 2026-10-30.*

A `PlanAssembler` may lay its blocks through robot arms, as a shipyard's welding robots build a ship: `PlanArms`, a
field part of the owner, saved and sent to its players, and handed to the assembler with `arms(...)`. Each arm runs on
a rail, between two points, and has a feeder its blocks wait in and two links of its own lengths; the owner says where
they stand with `layout(...)`, in the world, as its multiblock stands.

```java
private final PlanArms arms = new PlanArms(this::armsChanged);   // armsChanged calls the PartField's changed()
private final PartField armsField = fields().part("Arms", this.arms).save().toClient();
private final PlanAssembler assembler = new PlanAssembler(pos, this::setChanged).arms(this.arms);

// once its multiblock forms, or a build starts
this.arms.layout(List.of(new PlanArms.Arm(railFrom, railTo, feeder, rest, 5.0, 4.6)), job -> { });

// on the player's game, in its block entity renderer, its arms with a model of the bones turret, upper, fore, tool
PlanArmsRenderer.draw(entity, entity.arms(), ARM_MODEL, poses, buffers, overlay, partialTick);
```

- **Which arm**: each block goes to the free arm whose rail comes nearest its place, among those that reach it
  (`free`); an arm is free again once it has welded its last block.
- **In its own time** (`ArmMotion`): the arm runs along its rail to its feeder while it reaches into it, grips the
  block, swings it over to its place running on along its rail, sets it down as the swing ends, and welds it; it waits
  there with its tool lifted, then folds up to rest. The server sets the block down at that moment, and only if the
  plan still wants it there and nothing stands in the way; otherwise the block goes back to what the assembler holds.
  A block an arm carries counts as held: the assembler waits for no more of it.
- **Drawn** (`PlanArmsRenderer`): the arm's model stands straight up at rest; its bones turn to put its tool's grip on
  the block, elbow up (`ArmReach`), the block carried in its grip or waiting in its feeder, the weld throwing the
  Core's sparks.
- **Heard** (`armSounds(move, weld)`, *added 2026-11-21*): given two declared sounds of the world, the assembler plays
  `move` at an arm's shoulder, where its servos are, each time the arm sets off (for a block, swinging it over, and
  folding back to rest) and `weld` at each block an arm sets down, in place of the block's own sound of being placed;
  while an arm welds, only the weld is heard of it. Without them its arms set their blocks down as a player placing
  them would be heard.

```java
private final PlanAssembler assembler = new PlanAssembler(pos, this::setChanged).arms(this.arms)
        .armSounds(MySounds.ARM, MySounds.WELD);
```

## Showing a multiblock before it is built

*Added 2026-10-16.*

The **Structure Projector**, a block of the Core's shared content, shows any multiblock of any installed mod in the
world, beyond itself from whoever placed it, so in front of them: its near side a block away, its middle across from
the projector, the layer that stands on the ground level with it (its bottom, unless the shape is sunk into the
ground). The places still empty are drawn as ghosts, the block that goes there pale and see-through; a block that is
wrong is outlined in red, seen through whatever stands between, and so is one standing where the multiblock must be
left empty, as a dock's pit dug into the land; the terminal is a ghost too when its block is known, and its place is
outlined in cyan until it is built when it is not; and above the structure float its name, its mod, its size, how
much is in place, what is missing, what is wrong and how many blocks are to be cleared. Looking at a ghost, near or
up to 32 blocks away, outlines it and says beside the crosshair what goes there and on which layer: the look meets a
ghost by the shape of its block, so a ghost slab is looked over, and it goes past what a player walks through, as
plants, and past the projector itself. A block merged into a formed multiblock's model counts as the block it was, so
a formed multiblock shows as whole.

Its screen has no inventory, since a projector holds nothing: the multiblock in 3D (the layer shown whole, those below
as ghosts, turned by dragging), the list of the multiblocks, what is placed, missing and wrong in the world, and the
turn, the mirror (for a pattern that mirrors), "only what is missing", the layer, and the switch.

**Every multiblock can be shown, with nothing more to write**: every pattern declared or in a file, and every machine
declared as data whose shape is its own. A mod that does not want one shown declares it so:

```java
MultiblockPatterns.declare(rl("secret_core"), pattern, false);   // projectable: false
```

- A multiblock is called by the key `multiblock.<namespace>.<path>`, which its mod's language files give it; with
  none, its id's path is shown with its words capitalised ("coke_oven" as "Coke Oven").
- Every shape lays itself out to be shown: `shape.preview(grow)` gives the places at its least size (a pattern's
  slice its least times, a box its least sides) grown by `grow`, each with its offset from the terminal, its layer
  and the blocks and tags that go there; the places that must be left empty, a place that takes air alone, are kept
  apart in `preview.clears()`, and `preview.ground()` is the height that stands on the ground;
  `preview.turned(orientation)` stands it another way, and `preview.materials()` counts what it takes.
- A kit of its own that has multiblocks to show adds them with `Projectables.addSource(...)`, and the terminals it
  knows with `Projectables.addTerminals(...)`. A multiblock's terminal is the block its pattern names, else the
  block built on `DataMachineBlock` for its file (or for a machine whose shape is that pattern);
  `Projectables.preview(id, grow)` lays it out with the terminal at its place.
- What the projector sees, `ProjectorView.of(level, projector)`, is worked out on whichever side asks, from the world
  that side holds: the projector does no work on the server. A place that must be left empty is right when any air
  is there, a cave's included, as it is when the structure forms.

### In the recipe viewers

With JEI or EMI installed, every multiblock that can be shown has a page in their category **Multiblocks**, with
nothing to write: the multiblock in 3D (dragged round in JEI, turned a step by a click in EMI), a button for each
layer (or, past five layers, buttons that step through them), the blocks that will do at a place that takes more
than one, how it may stand, its materials with how many of each and its terminal last, how many blocks it has and
its size. Its materials are what it takes, so looking up the uses of a block finds the multiblocks built of it; its
terminal is what it makes, so looking up the terminal finds how to build it. The Structure Projector stands
beside the category.

- **Show in world** shows its ghosts in front of the player, as a projector at their feet would, until it is built or
  they walk away; pressed again, it hides them.
- **Open the page** opens its terminal's page in the manuals, and closing the manual goes back to the viewer.
- What both viewers show is in `MultiblockRecipeViews`, laid out by `MultiblockViewLayout` and drawn by
  `MultiblockCard`, so the two show it alike. An item of a mod's own that shows multiblocks is listed beside them with
  `MultiblockShows.addTool(...)`.

## Building a multiblock for the player

*Added 2026-10-16.*

The **Multiblock Builder**, a handheld instrument of the probes' family, builds a multiblock around its terminal.
The player places the terminal and uses the builder on it: it is aimed at it, and works out the multiblock from the
terminal itself, the shape its machine forms with at its least size, standing as the terminal's facing says (the
pattern's `terminalFaces`). Or the player uses it on a Structure Projector showing a multiblock: it builds the
multiblock where and as the projector shows it, its terminal too, placed last and turned as the multiblock stands,
which suits a terminal that stands off the ground, as a dock's booth up on its walkway. Its display has three pages:

- **Build**: the multiblock's name, size and facing; how many blocks it will place and how many are already there;
  each block it needs, how many, and how many the player has (green when enough, red when not); the first place that
  takes several blocks, the chosen one framed; where the blocks come from; and whether it is ready, or what it lacks,
  or how the building goes.
- **Choices**: every group of places that take several blocks, its chosen block between arrows; left and right
  change it. Whatever is chosen, the builder puts in the least of each count the pattern limits, each in the first
  place that takes it (a structure's one power entry, though casing was chosen for its places), and never more than
  its most (*added 2026-10-24*): what it builds forms. A shape gives its counts with `IStructureShape.quotas()`, which
  a pattern works out from its `limit`s.
- **Source**: where the blocks come from, the player's inventory first; a source the player may not use now is
  dimmed, such as J's Computers' network storage while no portable joined to the network is carried.

OK builds: a block at a time, at the pace the settings give. First it takes out, from the top down, whatever stands
where the multiblock must be left empty (a dock's pit is dug) and any other block standing in one of its places, as
the player would break each, and gives each block back to the source; then it places each block, taken from the
source and placed as the player would place it, so it is the player's and the claims round it have their say. HOLD
holds the building and carries it on; SHOW shows the multiblock's ghosts as a projector would while the builder is
held (a projector it is aimed at shows them itself); LIGHT lights the display; POWER turns it off, which stops it. It
stops, and says why, when it is built, when the player walks too far away, when a place is protected, when something
it cannot move stands in the way (a block no one can break, or something where a block goes), or when the source runs
out; a player without the permission `jscore.multiblock.build` may not start it. A player in creative takes from the
inventory without using it up, and what it takes out is not given back.

- How fast it builds and how far the player may walk are server settings: `multiblock.blocks_per_second` (5) and
  `multiblock.build_reach` (32 blocks), in the balance file.
- What it plans is a `BuildOrder`, pure: for each missing place its block, the player's choice first and then the
  first the source has, with what it uses and what the source lacks; `BuilderPlan.of(...)` works it out from the
  world, alike on either side.
- A mod with a store of blocks of its own, such as a network's, declares it as a source with
  `BuildSources.declare(id, source)` (in `dev.jstech.core.tool`, the same hook the building tools take from;
  *changed 2026-11-09*): what it is called, whether the player may use it now, how many of an item it holds, and
  taking one out and putting one back. Only the inventory is counted on the player's game; any other source is
  counted on the server, which tells the display what it holds for the blocks it shows, twice a second
  ([Tools](TOOLS.md#building-tools)).

## Machines entirely as data

*Added 2026-10-16.*

A multiblock machine can be declared with no code at all: its shape, its slots, its energy, the kind of recipe it
works and how many at once, in a file under `data/<namespace>/multiblock_machine/`. A data pack adds one, or changes
a mod's:

```json
{"shape": {"box": {"frame": {"blocks": ["minecraft:iron_block"]},
                   "face": {"blocks": ["minecraft:glass"], "tags": ["jscore:multiblock_ports"]},
                   "sides": {"least": 3, "most": 7}, "height": {"least": 3, "most": 7}}},
 "recipes": "mymod:baking",
 "layout": {"inputs": 1, "outputs": 1, "lanes": 2},
 "energy": {"capacity": 10000, "receive": 1000, "per_tick": 10},
 "parallel": {"by": "count", "name": "unit"}}
```

- `shape` is one of `pattern` (a pattern's id, read when it is checked, so a pack's own copy counts), `drawn` (a
  pattern written in the file, as above), `box`, `walls` or `cuboid`, each with the fields of its shape.
- `recipes` is the recipe type of a kind of processing machine some mod declared (`ModContent.processing`); its
  recipes are data as any other.
- `layout` gives `inputs`, `outputs`, `upgrades`, `lanes`, `input_tanks`, `output_tanks`, `tank_capacity` and
  `matter` tanks (`state`, `inputs`, `outputs`, `volume`, `pressure`); what is left out it has none of, and one lane.
- `energy` is in FE; `per_tick` is what a recipe that names no energy spends.
- `parallel` is read `by` `fixed` (with a `value`), `count` or `value` (with a `name`), or `repeats`.

The terminal is one block for each machine, with its own look, built on `DataMachineBlock` with a
`DataMachineBlockEntity`, which names the file:

```java
public static final BlockEntry<DataMachineBlock> OVEN = CONTENT.block("coke_oven",
        properties -> new DataMachineBlock(properties, Device.of(() -> MyContent.OVEN_ENTITY.get())
                .ticks(MachineBlockEntity::serverTick).opensMenu(MachineMenu::new), rl("coke_oven"))).register();
public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DataMachineBlockEntity>> OVEN_ENTITY =
        CONTENT.blockEntity("coke_oven",
                (pos, state) -> new DataMachineBlockEntity(MyContent.OVEN_ENTITY.get(), pos, state), OVEN);
```

The files are sent to every player, so the terminal has the same slots on both sides. A machine's slots are made as
its terminal is placed or loaded: a change to a file's layout reaches the terminals placed or loaded after the
reload. A terminal whose block names a file there is not never forms, and Jade names the file it lacks.

## Big blocks

*Added 2026-10-24.*

A **big block** is one block bigger than a block, placed whole: a cabinet three blocks wide, a rack three tall. The
player places it at its **origin** and it raises its other cells round it at once; breaking any cell takes the whole
of it down and gives back what it held. Nothing in it is built block by block and it forms nothing, which is what
tells it from a multiblock. Its kit is in `dev.jstech.core.bigblock`:

```java
public final class CabinetBlock extends AbstractBigBlock {
    private static final BigBlockFootprint FOOTPRINT = new BigBlockFootprint(MultiblockPattern.builder("cabinet")
            .layer("P#P").layer("PPP")
            .where('P', BlockMatch.blocks("mymod:cabinet_part"))
            .build());

    public CabinetBlock(Properties properties) { super(properties); }

    // As for any block facing a way: its codec(), its newBlockEntity(...) at the origin, its state's FACING.
    @Override protected IBigBlockGeometry geometry() { return FOOTPRINT; }
    @Override protected boolean isOwnOrigin(BlockState state) { return state.is(this); }
    @Override protected boolean isOwnPart(BlockState state) { return state.is(MyContent.CABINET_PART.get()); }
    @Override protected BlockState partStateFor(BlockPos origin, Direction facing, BlockPos part, BlockState state) {
        return MyContent.CABINET_PART.get().defaultBlockState().setValue(FACING, facing);
    }
    @Override protected void dropContents(ServerLevel level, BlockPos origin) { /* what the cabinet held */ }
}
```

- `BigBlockFootprint` reads the cells from a drawing in letters, `#` its origin; `IBigBlockGeometry` is the way for
  a footprint of its own.
- The cells' block entities extend `BigBlockPartBlockEntity`, which remembers the origin (`originPos()`), so a cable
  touching any cell reaches the block entity at the origin.
- `getObstructedBlocks(level, origin, facing)` gives the cells that would land on something, and
  `spawnMisplaceParticles` outlines them, for the block's `getStateForPlacement` to refuse the place and show why.

## What can go wrong

- **The shape never forms.** Read the `Failure`: the letter wanted, the place (counted from the terminal), and
  the block found there. Layers go bottom first.
- **It forms, but a count or a size is wrong.** A `COUNT` failure names the count and how many were found; a
  `SIZE` failure names the side and how long it is. Check the limits you declared.
- **An entry is refused where the player put it.** The place is not one its multiblock declared the entry on: it
  fails as a wrong block there. Or there are more of it than its limit, which fails as a `COUNT`.
- **It will not form with one of a pair.** An `APART` failure names two counts that go together, such as an inlet
  with no outlet: add the other, or take the first away.
- **A box or a floor never forms though every block looks right.** For a box, every edge must be frame and every
  face between them face; for a floor and walls, a gap in a wall (or a missing floor block under the inside) is
  enough. A part inside that may not stand there fails as `inside`.
- **A part inside never works.** Its needs are not met: count its neighbours of the kind it needs, and remember a
  part needed must itself be working.
- **A data pack's change is ignored.** Its file is not at `data/<namespace>/multiblock/<path>.json` with the
  pattern's own id, or it does not parse (the log says why).
- **Pipes do not reach the machine.** The part is not a port, its kind does not match (an item pipe on an energy
  port), `stamp` was not called after the match, or `MultiblockPorts.register` was not called for the part type.
- **A part worked by hand is never outlined.** The structure is not formed and merged, the terminal's renderer is
  not the Core's (it is what tells the game the structure is drawn), or the part lies deeper than a block and a half
  behind the block the crosshair is on. A place behind a door is outlined only once the door is wholly open.
- **The game refuses the model on its first use.** A part names a bone the model has not got, a bone that draws
  nothing, or a place lies behind a door that is no door of the model: the error names which.
