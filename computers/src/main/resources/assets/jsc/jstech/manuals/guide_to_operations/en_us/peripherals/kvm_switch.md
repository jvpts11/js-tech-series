---
section: peripherals
order: 77
icon: jsc:kvm_switch
shows: [jsc:kvm_switch]
---
# The KVM Switch

A KVM Switch lets one monitor reach every computer of a rack. It is a rack unit that you mount in a Server Rack ([](jsc:server_racks)).

> [!DEFINE] Rack unit
> One slot of height in a rack, counted in U. A KVM Switch takes one.

To mount it, hold it and click the front of the rack, as you mount any rack unit. It works from any row of the rack, and it needs no cable of its own. A rack takes the KVM Switch of its own era or of an older one. Then join a monitor to the rack with a peripheral cable, or stand the monitor against the rack: the rack takes the cable on every face of its cabinet. A Supercomputer Rack takes no peripheral cable: stand the monitor against it.

Each computer of the rack is a channel. A rack with one computer needs no KVM Switch: the monitor shows that computer. With two or more, the monitor first shows the channel bar, and you pick the machine you want.

> [!DEFINE] Channel
> One computer of a rack, chosen on the bar of a KVM Switch.

{{table}} shows the channel bar.

Table: The channel bar

| Part | What it shows |
| --- | --- |
| KVM SWITCH | The title of the bar. |
| Count | How many machines the rack holds, for example "2 machines". |
| 1 to 8 | The number of each channel, one row for each computer, and the key that picks it. |
| Name | The name of the machine. A machine with no name shows its place in the rack, such as "bay 3U". |
| Status | ONLINE when the machine runs, and OFF when it does not. |
| Power button | At the end of each row. It starts that machine when it is off, and switches it off when it runs, as the button on its faceplate in the rack does. |

Pick a channel with a click on its row, or with the number keys 1 to 8. The machine's own screen then opens on top. The bar holds 8 channels at most. Each time you sit at the monitor, the bar comes up first, so you can pick another machine.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_kvm_switch
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_kvm_switch
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_kvm_switch
```

```recipes
type: jsc:standard_electronics
making: jsc:kvm_switch
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_kvm_switch
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_kvm_switch
```

## If something goes wrong

> [!PROBLEM] This rack holds several computers - mount a KVM Switch to pick one
> Mount a KVM Switch in a free unit slot of the rack ([](jsc:server_racks)).

> [!PROBLEM] The rack holds no computer to show
> Put a computer in the rack.

> [!PROBLEM] The channel says OFF.
> That machine is not running. Press the power button at the end of its row: it turns on, and the row says ONLINE. The power button beside the monitor's frame starts the machine that is picked, and the one on the machine's faceplate, in the rack, does the same ([](jsc:server_racks)).

> [!SEE] jsc:server_racks, jsc:rack_equipment, jsc:monitors
