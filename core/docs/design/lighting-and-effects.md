# Lighting and effects

Light that has a colour and moves with what makes it, and the smoke, steam, sparks, beams and trails that show a world
at work. Both are kits any mod uses, written natively.

## What exists today

Everything this page designs is built, as of October 2026, except what *Still to build* at the end lists. How a mod
uses it, with code: [Lighting](../LIGHTING.md) and [Particles and effects](../EFFECTS.md).

## The design

The kits gather what Shimmer, the dynamic-light mods, Immersive Engineering's floodlight and the particle mods do, in
one place, for any mod.

### Lighting

- **One switch for all of it**, off as the game comes. Off, the world is drawn as the game draws it, no glow is left
  about a lamp, and none of this costs anything. The light that counts in the game (monsters, plants, sensors) is the
  same either way.
- **Coloured light**: every light source has a colour, a flame's amber among them, and light falls in a circle about its
  lamp, losing strength with distance, where the game's falls as a diamond. A red alarm reaches the walls and the floor
  of its room and leaves the corners darker. Colours meet as light does, and many lamps never burn white.
- **Each lamp its own strength**: a wall of small lamps lights little; a computer's screen lights the desk before it and
  nothing the game counts.
- **Machines take the light of the blocks around them**, each side its own: one between a red lamp and a blue one is red
  on one side and blue on the other.
- **Without shaders**, and with them where they allow.
- **Dynamic light**: what is held lights the way (a torch, a flashlight); mobs that glow and things on fire; vehicles'
  headlights and fired flares; a moving structure's lamps light the world it passes.
- **Spotlights and directional light**: a cone or a beam that reaches far, past the game's fifteen levels, as Immersive
  Engineering's floodlight does.
- **Light through coloured glass**: light that passes a stained or tinted block takes its colour, so a glass-walled
  laboratory is lit in the glass's hue beyond it; and daylight under a roof of stained glass, so a greenhouse is.
- **Glow**: what shines glows, tight and bright about the lamp with a wide faint glow round it, as big as the lamp is,
  with no shader mod needed. What stands before the lamp hides the glow. It never burns a screen or a bright wall
  white. Under a shader pack the glow is the pack's own.
- **Light as data**: a light declares its colour, intensity, reach and **flicker** (a fluorescent tube starting, a lamp
  failing); it turns on and off by redstone or power, and a lamp can break.
- **The glowing parts of models** feed the bloom and can cast real light ([Models](models.md)).
- **Light counts in the game**: mobs appear and plants grow by its intensity, whatever its colour; grow lights for J's
  Agriculture.
- **Light sensors** read the intensity and the colour, for redstone and the network.
- **The sun's colour tints a world's day**: the reddish day under a red dwarf, the darkening of an eclipse
  ([The world](world.md)).
- **Cost**: light updates in batches and away from the main thread, many dynamic lights cheaply, within a distance.
- **Works with Sodium, Embeddium, Iris and Oculus**, and without them. Under a deferred shader pack the colour rides in
  the faces, which the pack multiplies into what it draws, and the halos step aside for the pack's own bloom.
- **Each player's settings**: the switch, coloured and dynamic light on or off behind it, how strong the glow is, and
  how far light is drawn.

### Particles and effects

- **Particle systems as data**: emitters with shapes (from meshes too), a rate and bursts; particles with a speed, **the
  gravity of the dimension, drag by the density of the air, the wind**, colour, size and rotation over their life,
  animated sprites, collision with blocks, light of their own, and emitters inside particles.
- **An effects editor in the world**, for development, a tool of the studio ([For those who make mods](developers.md)):
  the effect plays on the real block, where it will play, with the world's wind and air. The game's debug lines show
  what it costs (its particles against the budget, its time a frame) and what acts on it. A card beside it turns each
  emitter on and off and changes the chosen one's numbers; the motion comes from the physics above, not from curves
  drawn by hand. Saving writes the effect's file.
- **A new effect from nothing**: at the block looked at, from one of its faces or a locator of its model, from a
  starting point (smoke, steam, sparks, a beam, a trail, nothing) that plays there at once as it starts. Create writes
  the file and opens it in the editor.
- **Trails**: contrails, tracers; and particles stretched along their speed, for sparks and tracers.
- **Beams and arcs**: lasers (J's Space's Laser Satellite), electric arcs between points (the arc flash of overvoltage,
  Tesla coils), lightning.
- **Smoke, steam and gas with volume**: plumes that rise and drift with the wind (cooling towers, the chimneys of
  pollution), clouds of gas from a leak in the gas's own colour (chlorine's green), the haze of a dust storm.
- **Effects that follow physics**: a rocket's plume that widens as the air thins and is huge in a vacuum, the plasma of
  a re-entry, bubbles under water.
- **Screen effects**: heat haze near hot things, the shockwave of an explosion, a flash, the screen shaking (with a
  setting), and a vignette for hazards (radiation, too little oxygen).
- **Marks on the world**: scorch after an explosion, soot on walls near chimneys, fading over time.
- **Effects held at a model's locators** and fired by its keyframes, and on the engines of moving structures.
- **Sent compactly**: the server fires an effect for whoever can see it, culled by distance.
- **Cost**: thousands of particles drawn by instancing on the graphics card, a budget per player, and the game's own
  particle setting (all, decreased, minimal) respected.
- **Works with Iris and Oculus**, and without them.

## Still to build

- **Shimmer** has no build for this version of the game, so stepping aside for it waits for one.
- **Light in real units**: a lamp's light in lumens from its watts, and the lux it gives at a distance, so a room is lit
  as bright as its lamps' power; lamps flicker when J's Energy's voltage sags. A light sensor that returns a spectrum
  comes later, when someone needs it.
