---
section: other_mods
order: 3
icon: minecraft:comparator
---
# Scripts for modpacks: KubeJS and CraftTweaker

## What it is

The calls, the events and the recipe functions that J's Core hands the scripts of a modpack. KubeJS and CraftTweaker are both optional, and each has its own way in.

## What it is for

Teaching a team knowledge, reading its milestones and steps ([what they are](jscore:teams_and_quests)), reacting to what happens in the world, and adding or changing the recipes of the series' machines, from a script rather than from a data pack. This page is for the person who makes the modpack.

## How to get it

Install KubeJS, CraftTweaker or both. The Core is made before KubeJS, so its bindings are there for startup scripts too.

## How to use it

1. Put your script where its mod reads it: a KubeJS recipe or event in `kubejs/server_scripts`, a CraftTweaker script in `scripts`, both in the game's folder. After a change, run `/reload`, and look for the recipe in your recipe viewer.
2. In KubeJS, call the Core as `JsCore`, from any script. Listen to its events as `JsCoreEvents`, in server scripts.
3. In CraftTweaker, import `mods.jscore.Core` for the same calls as `JsCore`, and `mods.jscore.Processing` for recipes. The events are the types of `mods.jscore.event`.
4. To add a recipe to a processing machine of any mod, use the machine kind's id: a function under that id in KubeJS, or the kind's id as the first argument of `Processing.addRecipe` in CraftTweaker.
5. What a recipe can hold beyond these calls (matter of other states, byproducts, the temperature and pressure it runs between) is written as the recipe's file is, with `event.custom` in KubeJS or `addJsonRecipe` in CraftTweaker. CraftTweaker takes recipes away with `remove` and `removeByName` on the same recipe type.

A recipe in KubeJS, as the Core's own example writes it:

```js
ServerEvents.recipes(event => {
  event.recipes.jsindustrial.macerating(['2x jscore:iron_dust'], ['#c:ores/iron']).ticks(200).energyPerTick(40)
  event.recipes.mymod.fusing(['mymod:alloy'], ['mymod:a', 'mymod:b']).knowledge('mymod:fusion')
})
```

Two recipes in CraftTweaker:

```zenscript
import mods.jscore.Processing;
Processing.addRecipe("jsindustrial:macerating", "iron_dust", [<item:jscore:iron_dust> * 2],
    [<tag:items:c:ores/iron> * 1], 200, 40);
Processing.addRecipe("mymod:fusing", "alloy", [<item:mymod:alloy>], [<item:mymod:a>, <item:mymod:b>], 100, 20,
    "mymod:fusion");
```

In KubeJS, a recipe takes what it makes, then what it takes, then the rest by name: `ticks`, `energyPerTick` (or `energy`), `fluidOutputs`, `fluidInputs`, `catalysts` and `knowledge`. In CraftTweaker, `Processing.addRecipe` takes the kind, a name, what it makes, what it takes, then the ticks, the energy each tick and the knowledge, which you may leave out. A recipe must take something and make something, over a tick or more, for no energy or some.

An event in KubeJS:

```js
JsCoreEvents.knowledgeGained(event => {
  if (event.learnt && event.knowledge == 'mymod:fusion') console.info('Fusion is known to ' + event.team)
})
JsCoreEvents.dimensionHazard(event => { if (event.player.creative) event.cancel() })
```

The same in CraftTweaker:

```zenscript
events.register<mods.jscore.event.KnowledgeGained>(event => {
    if (event.learnt) println("The team " + event.team + " knows " + event.knowledge);
});
```

{{table}} shows what a script reaches of the Core:

Table: What a script reaches of the Core

| Call | What it gives |
| --- | --- |
| `teamOf` | The team of a player: their own when they are on none. |
| `knowledge`, `knows`, `share` | The ids of the knowledge there is, whether a team knows a piece, and how much of it. |
| `grant`, `forget` | Have a team know a share of a piece of knowledge, the whole of it unless said, or forget it. |
| `milestones`, `reached`, `reach` | The milestones there are, whether a team passed one, and have it pass one. |
| `axes`, `steps`, `step`, `reachStep` | The progression axes, the steps of one, the step a team is at, and have it reach one. |
| `materials`, `material`, `unified` | The materials, the item of a material in a form, and the id of the item that stands for another in recipes and drops. |
| `properties`, `property` | The properties of materials, and the value of one for a material, as JSON text. |
| `dataKinds`, `dataIds`, `data`, `dataMaps`, `dataMap` | Every kind of data the Core's registries read and every mod's data maps, as JSON text. |

A script can also answer these events:

Table: The events of J's Core

| Event | It fires when |
| --- | --- |
| `knowledgeGained` | A team knows more of a piece of knowledge. |
| `milestoneReached` | A team passes a milestone. |
| `teamStepReached`, `playerStepReached` | A team, or a player, reaches a step along an axis. |
| `roomFormed`, `roomChanged`, `roomFilled`, `roomLeaking`, `roomRemoved` | A sealed room forms, changes, fills, leaks or goes. |
| `structureCollided`, `structureParted`, `structureDocked`, `structureUndocked` | A moving structure strikes, parts, docks or undocks. |
| `dimensionHazard` | A dimension's hazard is about to fall on a player. A script cancels it to spare them. |
| `networkJoined`, `networkLeft` | A machine joins or leaves a data network. |
| `operationCreated`, `operationStarted`, `operationCompleted`, `operationFailed`, `operationDiscarded` | An Operation changes state. |

An event is passed on only while a script listens for it. With an editor that reads typings, the Core's bindings and events are completed as you type.

## What can go wrong

> [!PROBLEM] A script says there is no processing machine kind.
> The kind's id is not one a mod declared. CraftTweaker's message lists the kinds there are; write the id as it lists it.

> [!PROBLEM] CraftTweaker refuses a recipe.
> It must take something and make something, over a tick or more, for no energy or some. Fix the lists and the numbers.

> [!PROBLEM] A listener for `JsCoreEvents` never runs.
> The events are heard in server scripts. Put the listener in a script of `server_scripts`, not in a startup or client script.

> [!SEE] jscore:teams_and_quests, jscore:claims_and_permissions
