---
section: hardware
order: 25
icon: jsc:standard_ups
shows: [jsc:standard_ups, jsc:rack_ups]
covers_family: jsc:upses
---
# UPSes

A UPS keeps your computers running when the power goes, and shuts them down cleanly before its battery is empty. A computer that goes dark suddenly loses what its Operations were carrying ([](jsc:power_supplies)), so a UPS is worth most beside a Mainframe.

The MF PowerGuard is a whole block: you plug the energy cable into the inlet in the middle of its back or of either side, and every computer standing against it on any face draws from it.

```scene
{"blocks": [{"state": "jsc:vintage_ups[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_ups[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_ups[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_ups[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_ups[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_ups[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "The MF PowerGuards of the Vintage, the Legacy, the Transition, the Standard, the Advanced and the Exa, from left to right. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.5}}
```

> [!DEFINE] UPS
> Uninterruptible power supply: a battery between the line and the computer, which carries the computer when the line goes.

## Placing it

1. Place the UPS with a face against the computer. Its front turns to you, so the inlet is on the face away from you and on the faces to your left and right.
2. Bring the energy cable to one of those three faces.
3. Right-click the UPS, and check that its window lists the computer under PROTECTS.

Your computers need no cable of their own: the UPS feeds each one through the face they share. A Mainframe counts too, standing against it with any of its blocks. A rack does not: it takes its own UPS, mounted inside it ([](jsc:rack_equipment)).

Pick a UPS that carries at least what your computers take from the line, which the DRAW readout of each tells you in its tooltip. {{table}} shows what each one gives.

Table: The UPSes

| UPS | Era | Battery | Carries | Lasts at that load |
| --- | --- | --- | --- | --- |
| MF PowerGuard 300 | Vintage, Legacy | 90 kJ | 300 W | 5 minutes |
| MF PowerGuard 500 | Transition | 240 kJ | 500 W | 8 minutes |
| MF PowerGuard 800 | Standard | 480 kJ | 800 W | 10 minutes |
| MF PowerGuard 1500 | Advanced | 1.35 MJ | 1,500 W | 15 minutes |
| MF PowerGuard 1500 Li | Exa | 2.7 MJ | 1,500 W | 30 minutes |

While the line brings what the computers draw, the UPS feeds them and charges its battery on top: an empty battery is full in ten minutes. When the line goes, or brings too little, the battery carries them, the amber lamp lights, and each system says so in its own way: the battery in the notification area and a notice on a desktop, two lines on MC-DOS, the UPS daemon's broadcast on a Unix console.

The battery lasts its joules over the draw, so half the load lasts twice as long: 480 kJ carry 800 W for ten minutes, and 400 W for twenty. At 10% of the battery the systems shut themselves down cleanly, so nothing is lost and the next start checks no disk.

Above what it carries the UPS goes into bypass, and the green lamp blinks: the computers run straight from the line, and the battery protects nothing.

## Its front and its window

Its front shows how full the battery is: a needle on the Vintage's meter, a column or a row of lights on the others, with the percent written on the glass from the Standard on. The next light blinks while the battery charges.

Right-click a UPS to open its window. It shows the battery, where the power comes from and where it goes, what the computers draw of the most it carries, how long the battery would last at that draw, what comes in from the line and what goes into the battery. Under PROTECTS it lists every computer it feeds and what each draws.

- **ALARM** is its beeper: switched off, it stays silent on the battery, and everything else goes on as before.
- **Test battery** runs your computers on the battery for five seconds with the line there to take them back, and says whether it passed. Test it now and then: that way you learn that a UPS is too small, or empty, on a day when the line is up.

## What it tells you

You also hear it. Its relay clicks as the battery takes the load from the line and as it gives it back, and it beeps for as long as the battery carries your computers, unless you switch its alarm off. The Device Manager of a computer it feeds lists it by name, with its state and its charge, and with Jade installed, looking at it shows whether it is on the line, on its battery or in bypass, and its charge ([](jsc:jade)).

The red lamp means that the battery is at its end: at 10% or less, where the systems shut themselves down. It goes out as the battery charges again.

It also stands between the computers and a line of the wrong class. A line one class too high, or a surge, does not reach them: the UPS takes nothing from it and carries them on its battery. Two classes too high, not even a UPS holds.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_ups
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_ups
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_ups
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_ups
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_ups
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_ups
```

## If something goes wrong

> [!PROBLEM] The computers went dark when the power went, with the UPS beside them.
> They drew more than it carries, so it was in bypass; or its battery was empty, or they do not touch it. Look at its window, then use a bigger UPS, or fewer computers.

> [!PROBLEM] The computers shut themselves down while the power was out.
> The battery fell to 10%. Bring the line back, and the battery charges again.

> [!PROBLEM] The cable does not plug into the UPS.
> It plugs in on the back and the sides only. Turn the UPS, or bring the cable to one of those.

> [!PROBLEM] A rack standing against the UPS goes dark when the power goes.
> A UPS feeds no rack. Mount a Rack UPS in the rack instead ([](jsc:rack_equipment)).

> [!PROBLEM] The UPS beeps.
> The line is gone or brings too little, and the battery carries your computers. Bring the line back, and it stops. To silence it until then, switch ALARM off in its window.

> [!PROBLEM] The battery's test failed.
> It could not carry the computers for five seconds: the battery is too low, or they draw more than it carries. Let it charge, or use a bigger UPS.

> [!SEE] jsc:power_supplies, jsc:rack_equipment
