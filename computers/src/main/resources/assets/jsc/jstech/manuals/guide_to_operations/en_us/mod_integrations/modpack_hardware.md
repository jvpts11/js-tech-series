---
section: mod_integrations
order: 163
---
# KubeJS: scripts for J's Computers

With KubeJS installed, the scripts of a modpack reach J's Computers as `JsComputers`. This page is for you, if you make the modpack. KubeJS is optional: without it, nothing of this loads. For the scripts that reach J's Core, such as recipes and events, read the page on scripts in the Technical Reference ([](jscore:modpack_scripts)).

## Stacks only a script can name

Some items exist only made, such as an installer with its software written on it. A script asks for them by the id of what they hold. An id without a namespace is J's Computers' own: `'frames_95'` is `'jsc:frames_95'`. An id nothing is registered under gives an empty stack, which a recipe refuses with the script's line in the log.

```js
ServerEvents.recipes(event => {
  event.shapeless(JsComputers.installer('frames_95'), ['minecraft:paper', 'jsc:floppy_disk'])
})
```

{{table}} shows what a script asks of JsComputers.

Table: What a script asks of JsComputers

| Call | What it gives |
| --- | --- |
| `JsComputers.installer(system)` | The installer of a system: the medium of the era it first runs in, with the system written on it. |
| `JsComputers.programInstaller(program)` | The installer of a program a player installs, with the program on it. |
| `JsComputers.readyDisk(system)` | A disk of the system's own era with the system already on it, which brings a machine straight up. |
| `JsComputers.systems(era)` | The ids of the systems that first run in that era, such as `'legacy'`. |
| `JsComputers.programs(era)` | The ids of the programs of that era that a player installs from a medium. |
| `JsComputers.eras()` | The eras that have things in the game, oldest first, by the names the other calls take. |

## Hardware of the modpack's own

A script in `kubejs/startup_scripts/` makes an item a part. The item is one KubeJS or another mod registers. Write the item first, then its sheet as an object of fields. J's Computers reads the sheet once the game sets up, so a field written wrong stops the loading and says what is wrong and of which part.

```js
JsComputers.memory('mypack:scripted_ram', { era: 'advanced', generation: 'ddr5', buffer_items: 4096, tdp_watts: 3 })
```

{{table}} shows the parts and the kinds a startup script declares.

Table: Parts and kinds a startup script declares

| Call | Declares | Fields of its sheet |
| --- | --- | --- |
| `JsComputers.processor(item, sheet)` | A processor | `era`, `isa`, `socket`, `cores`, `freq_mhz`, `tdp_watts`, and `alien`, `design` |
| `JsComputers.graphicsCard(item, sheet)` | A graphics card | `era`, `bus`, `cores`, `vram_mb`, `tdp_watts`, `clock_mhz`, `arch`, and `chip` |
| `JsComputers.memory(item, sheet)` | A memory module | `era`, `generation`, `buffer_items`, `tdp_watts` |
| `JsComputers.disk(item, sheet)` | A disk | `tier` (`hdd`, `ssd` or `nvme`), `era`, `capacity_items`, `tdp_watts` |
| `JsComputers.motherboard(item, sheet)` | A board | `form_factor`, `era`, `socket`, `cpu_slots`, `memory`, `ram_slots`, `bus`, `slots`, `disk_slots` |
| `JsComputers.powerSupply(item, sheet, era)` | A supply, shown with that era | `wattage`, `efficiency_percent`, and `auto_scaling`, `life_days`, `units` |
| `JsComputers.expansionCard(item, sheet)` | A card | `kind`, `era`, `bus`, `tdp_watts` |
| `JsComputers.cooler(item, sheet)` | A processor's cooler | `era`, `kind` (`stock`, `tower` or `water`), `takes_away_watts` |
| `JsComputers.caseFan(item, sheet)` | A case fan | `era`, `size_mm`, `takes_away_watts` |
| `JsComputers.memoryGeneration(sheet)` | A generation of memory | `id`, `label`, `latency_ticks` |
| `JsComputers.slotGeneration(sheet)` | A generation of expansion slot | `id`, `generation`, `label`, `slot_name`, `family` |
| `JsComputers.formFactor(sheet)` | A form factor of board | `id`, `label` |
| `JsComputers.cardKind(sheet)` | A kind of expansion card | `id` |

A kind that is already declared is named by its id, and a bare name is J's Computers' own: `era: 'legacy'`, `generation: 'ddr4'`, `bus: 'pcie_4_0'`, `form_factor: 'atx'`, `socket: 'lga_1150'`. The kinds a script declares come before the parts that use them, whatever order the script writes them in. The tooltip of a part is written from its sheet, and the part fits by the same rules as every other part.

## If something goes wrong

> [!PROBLEM] The game stops loading and names a part and a field.
> A field of that part's sheet is written wrong. Fix the field the message names and start the game again.

> [!PROBLEM] A recipe with `JsComputers.installer` is refused.
> The id names no system. Check it with `JsComputers.systems(era)`, and look for the script's line in the log.

> [!SEE] jsc:other_mods_intro
