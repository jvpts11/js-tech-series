---
section: cables
order: 18
icon: jscore:signal_probe
covers: [jscore:signal_probe]
---
# Signal Probe

## What it is

A handheld instrument of the Network Probe's family, for redstone and for signals sent without wire by frequency.

![The Signal Probe](item:jscore:signal_probe)

## What it is for

Reading the redstone on a wire or a block, and finding which frequencies are heard where you stand: whose they are, where they come from, how well they arrive and what they carry. The frequencies are those of radios: transmitters, receivers and relays, which a mod built on J's Core brings. J's Core has none of its own, so without such a mod the probe reads redstone alone.

{{table}} shows its pages:

Table: Its pages

| Property | Value |
| --- | --- |
| Here | The strength on the wire it reads, out of 15, with its peak since you linked it, and the frequencies heard where you stand |
| Radio | The frequencies again, one chosen and told in full: its owner, where it comes from, its bars and its value |

Each frequency the probe lists shows these facts:

Table: What a frequency shows

| Property | Value |
| --- | --- |
| Bars | How well it arrives, from one at the edge of its reach to four close by; the value arrives whole with any bar |
| Clash | Two transmitters of one owner on one frequency: its receivers give nothing until one is taken off |
| Lost | A frequency of your team that is not heard where you stand |

## How to get it

It has no recipe. Take it from the creative tab J's Tech.

## How to use it

1. Use it on a block, a redstone wire or any other, to read the redstone on it: from then on it reads that block, wherever you walk with it.
2. Sneak and use it on a sensor that reads several things, such as a detector, to choose which one its signal tells. The name of the reading appears over the hotbar.
3. Use it in the air to hold it up and read its display. The keys under the display turn its pages.
4. To catch a short pulse, keep the probe in your hand and look at the peak: it is the strongest signal since you clicked the block. Put the probe away, and the peak starts again.
5. Walk with it to find where a receiver or a relay will hear a frequency well: each solid block in the way takes 4 blocks off a transmitter's reach.
6. On the radio's page, choose a frequency with the pad and press OK: where it comes from is outlined in the world, through walls, for ten seconds.
7. HOLD keeps the reading still, SHOW puts it beside the crosshair while you hold the probe, LIGHT lights the display and POWER switches it on and off.

## What can go wrong

> [!PROBLEM] A frequency you expect is not listed.
> Its transmitter is too far, behind too much wall, or its chunk is not loaded. Frequencies of your team show as lost, others are not listed at all.

> [!PROBLEM] It says that the block it reads is out of reach.
> The chunk of that block is not loaded. Go closer, or use the probe on another block.

> [!SEE] jscore:network_probe
