# Lighting

*Added 2026-10-16.*

Light in the Core is the game's own light, made to do more: lamps that turn on by redstone or by power, flicker and
break; spotlights and beams that reach far past the game's fifteen blocks; light that falls in a circle about its lamp,
in its colour; a torch held lighting the way; and the glow of bright things, drawn without a shader. The light that
counts is always the game's: what spawns, what grows, a daylight sensor. How it looks is drawn on each player's game,
the same with Sodium, Embeddium and Iris as without them, and is off until the player turns it on.

## Kinds of light

A kind of light says what a lamp gives. It is data: declared in code with what it is when nothing else says, and a
file under `data/<namespace>/jstech/lights/` a data pack can write over, sent to every player.

```java
public static final ResourceLocation ALARM = LightKinds.declare(rl("alarm"), new LightKind(
        0xFF2010,                      // colour
        15,                            // intensity, 1 to 15
        15,                            // reach of a spotlight or beam, in blocks, up to 256
        LightKind.Shape.POINT,         // POINT, SPOT or BEAM
        0,                             // a spotlight's cone, in degrees; 0 for none
        Flicker.PULSE,                 // how it moves in time
        LightKind.Control.REDSTONE,    // ALWAYS, REDSTONE or POWER
        0,                             // watts it draws, for POWER
        false));                       // whether it can break
```

```json
{ "colour": "#FFF6E8", "intensity": 15, "shape": "spot", "reach": 48, "angle": 30, "control": "power", "watts": 200 }
```

Every field but `intensity` may be left out of a file for its plain value. The data run writes a mod's declared kinds
as its files: `generator.addProvider(event.includeServer(), new LightKindProvider(output, MODID))`.

| Flicker | How it moves |
| --- | --- |
| `steady` | always as bright as declared |
| `candle` | a flame's gentle wavering |
| `starting` | a fluorescent tube's stutters as it starts, then steady |
| `failing` | now and then it drops out |
| `pulse` | a slow beat, as a warning light breathes |
| `strobe` | on and off |
| `{ "pattern": "mmamma", "rate": 10, "loops": true }` | its own letters, `a` dark, `m` as declared, `z` about twice, `rate` letters a second |

Each lamp starts its flicker at its own point, so a row of lamps does not flicker as one.

## Lamps

A lamp is a `LampBlock` of one kind and a `LampBlockEntity`. Its light is set through NeoForge's light of block
entities, so it turns on, off and flickers with no block state of its own. Its model and recipe are its mod's.

```java
public static final BlockEntry<LampBlock> ALARM_LAMP = CONTENT.block("alarm_lamp",
        properties -> new LampBlock(properties, MyLights.ALARM, () -> LAMP.get()))
        .named("Alarm Lamp").register();
public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LampBlockEntity>> LAMP =
        CONTENT.blockEntity("lamp", (pos, state) -> new LampBlockEntity(LAMP.get(), pos, state), ALARM_LAMP);
```

- **Control.** `ALWAYS` is always on; `REDSTONE` while it gets a signal; `POWER` while it gets the watts its kind
  draws, a joule an FE, from its energy store (`lamp.energy()`, exposed as the energy capability), which holds ten
  seconds of what it draws.
- **Breaking.** A lamp of a kind that `breaks` is broken by `lamp.breakLamp()` and dark until `lamp.mend()`. What
  breaks it (an explosion, a shot, a surge) is its mod's.
- **Facing.** A lamp faces the way it was placed against; a spotlight shines that way.

## Spotlights and beams

A `SPOT` lamp casts a cone of rays the way it faces, a `BEAM` a narrow one. Each ray goes on through air, water and
what light passes (glass) until it meets what light does not, and the last open place before that is lit, as bright
as the light still is there: its whole level near the lamp, fading to half at its reach. The server lays that light
as light standing in the air (`jscore:light`, `LightBlock`), so it counts for everything light counts for, however
far the lamp reaches. The light it lays is held by the lamp, looked at again every second, and given back when the
lamp goes off, breaks or is taken away; light left standing where no lamp holds it goes by itself within two
seconds, so none is left behind by a world closed with a lamp on. `Beams.lamp(...)` gives the places a lamp of a
kind lights.

## The colour of light

The colour of the light a block gives is a data map, `data/<namespace>/data_maps/block/light_colours.json`; the light
an item gives held or lying on the ground, `item/held_lights.json`; and the light a kind of mob gives,
`entity_type/entity_lights.json`. All are sent to every player.

```json
{ "values": { "minecraft:redstone_torch": "#FF3018", "mymod:alarm_lamp": "#FF2010" } }
{ "values": { "mymod:flashlight": { "level": 13, "colour": "#FFF4E0" } } }
```

A block the map says nothing of gives white light; a held block that gives light gives its own level in its colour;
anything on fire gives a fire's. The Core fills the maps for the game's own: the amber of flames, lava and glowstone,
soul fire's blue, redstone's red, the sea lantern's cyan, amethyst's violet, the froglights, a bucket of lava, a blaze
rod, the glowing mobs.

*Added 2026-12-30:* **how strong a light is.** A light is as strong beside itself as its level is out of fifteen. One
that is dimmer than its level says, a wall of small lamps that lights far and burns no eye, says its strength and the
size of its glow beside its colour, 1 for a lamp's and 0 for none:

```json
{ "values": { "mymod:wall_panel": { "colour": "#A0D0FF", "strength": 0.2, "glow": 0.3 } } }
```

## How light falls

*Changed 2026-12-30.*

Each source's light is spread through the blocks from place to place, round walls and never through them, so a lamp
behind a wall lights nothing on the other side but what comes round. It falls by how far its way is, in a circle about
the lamp, where the game's own falls as a diamond, a level less each block. Light of several lamps adds, colour by
colour, and is eased, so a red lamp and a blue one meet in violet and a wall of lamps never burns white. Open sky by day
drowns most of it. Where walls meet, a corner is a little darker. A lamp as big as its block has some of its colour on
its own faces.

The sum is kept place by place (`LightField`), so what draws the world asks once whatever the number of lamps. A
source's light is added when it is found and taken away when it goes. A lake of lava or a wall of lamps counts as a few
sources spread over it.

Every corner of a face carries a block light and a colour that together draw it so in the game's own light table,
whatever the player's brightness setting is (`LightCurve`, `FaceLight`). Light the Core knows no lamp of, another mod's,
stays as the game draws it.

**Machines** and everything else drawn with the Core's models takes the same light: each of its six sides that of the
places before it (`LightCube`), so a machine between a red lamp and a blue one is red on one side and blue on the other.
A renderer that draws with `KitRenderer` does nothing for it.

**Screens.** A block entity that shines a little and lights nothing the game counts, a computer's screen, implements
`FaintLights.IFaintLight` and is handed in while it is loaded. It lights the desk before it in a dark room and keeps no
monster away.

```java
@Override
public void onLoad() {
    super.onLoad();
    FaintLights.show(this);
}
```

*Added 2026-10-22:* **light through coloured glass.** Light that passes a block that tints it takes the block's
colour on the far side: white light through a wall of red glass lights the floor beyond red, and white on the near
side; through two panes it takes both. Daylight does the same under a roof of stained glass, by day, down to the first
wall or sixteen blocks, as the sun through a greenhouse's panes. The colour a block gives the light that passes it is
a data map too, `data/<namespace>/data_maps/block/light_tints.json`; a block the map says nothing of gives its beacon
beam's colour if it colours one, as the game's stained glass and its panes do, and leaves light as it is otherwise.

```json
{ "values": { "mymod:amber_window": "#FFB040" } }
```

The light of every source near is spread away from the main thread, a section looked at when it comes near and again
only when a block changes in it or beside it, and the main thread only hands the work over and lays what comes back, for
a millisecond and a half a tick at the most; `ColouredLights.lastTickMillis()` says what it spent, and `spread()` how
many sources' light is spread.

## Dynamic light

A torch held lights the way, a mob on fire lights its surroundings, an item that gives light lights the ground it
lies on, and a model's glowing part that casts light ([Models](MODELS.md): `glowLight(level, colour)` on its
declaration) lights the world as it moves. This is laid as light standing in the air in the player's own copy of the
world, which the game's light engine spreads as any other: on this game only, nothing of the world changed, what stood
there put back as the light moves on. A mod's own moving lights, a vehicle's headlights, are handed in on the player's
game:

```java
DynamicLightsClient.provide(level -> Cars.near(level).stream()
        .map(car -> new IDynamicLightSource.Light(car.front(), 14, 0xFFF4E0)).toList());
```

## Glow

Lamps, blocks that give light and glowing parts that cast it have a soft glow in their colour, and spotlights a shaft
of light through the air, bright at the lamp and fading along its reach, as dust and haze show it. Both are light laid
over what lies behind them; only the nearest are drawn. They are drawn after the clouds, so a cloud lies behind them.

A glow is tight and bright about its lamp with a wide faint one round it (*changed 2026-12-30*), as big as the lamp is:
a lantern's is smaller than a whole block's, and a machine's small lamp glows no farther than a few of its own sizes. It
is laid as light is seen over a picture, taking only what the picture leaves dark, so it never burns a bright wall or a
screen white. **What stands before the lamp hides it**: a post, a machine, a player walking by, softly at the edge. The
floor a lamp stands on and the wall it hangs on do not cut it. It fades too as the lamp itself goes out of sight, while
glass and leaves hide none of it. A block's glow follows its drawing: a whole block glows about its middle, and so do
fire and liquids; a smaller one, a lantern or a torch, about the middle of its shape; a flat one, glow lichen or a
layer, glows in its own drawing alone.

## Under a shader pack

A shader pack lights the world its own way. The Core's colour rides in the corners of the faces, which a pack such as
Complementary multiplies into what it draws, so a lamp's colour still shows on the floor it lights, softened by the
pack's own light; a pack with coloured light of its own colours the light of the blocks its own lists name. The halos
step aside, since a pack glows bright things with a bloom of its own; the shafts of spotlights stay.

## Readings

A sensor reads light as `LightReadings` speaks it ([Redstone and signals](SIGNALS.md)): how bright a place is, block
or sky light, the brighter, from 0 to 15; and the hue of the light there, from 0 (red) round to 360, from the colours
of the lamps, blocks and beams that light it.

```java
public List<Reading> readings() {   // a light sensor
    return LightReadings.of(level, worldPosition.above());
}
```

## Settings and stepping aside

All of this is behind one switch, `lighting.enabled` in the player's `jstech-lighting.toml`, off as the game comes
(*added 2026-12-30*). Off, the world is drawn as the game draws it, no glow is left about a lamp, and nothing is worked
out or kept. With it on, the same file says whether coloured light and dynamic light are drawn, how strong the glow is
(0 for none, up to twice), and how far all of it reaches, from 16 to 128 blocks. A file from before the switch, with
either light on, has it on.

While LambDynamicLights or Sodium Dynamic Lights is installed, dynamic light is left to it; while Shimmer is, coloured
light and glow are left to it. The settings `step_aside.dynamic_light` and `step_aside.coloured_light` in
`jstech-step-aside.toml` keep the Core's own on as well. Light that counts in the game (lamps, spotlights) is never
stepped aside.

## What can go wrong

- **A lamp gives no light.** Its control is not met: no redstone, or no energy for one powered; or it is broken. Its
  kind's id names no declared kind and no file, so it is a plain white lamp: check the id.
- **A spotlight lights nothing.** Its rays meet nothing light does not pass within its reach: the place lit is the
  one before what a ray meets, so a spotlight into the open sky, or onto glass with nothing behind it, lights nothing.
- **No colour shows.** The Core's light is off, as it comes (`lighting.enabled`), or its coloured light is; the block's
  colour is not in the map, so its light is white; the place is under open sky by day; or Shimmer is installed and the
  Core stepped aside.
- **Glass does not tint the light.** The block is in no `light_tints` map and colours no beacon beam, or no light
  passes it: tinted glass, like a wall, lets none through.
- **A model's glowing part casts no light.** Its declaration gives no `glowLight`, or it is drawn in a hand or a
  screen, where it lights nothing.
