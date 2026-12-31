---
section: shell_commands
order: 255
---
# Hardware lists: lspci, lsusb, pciconf and usbconfig

These commands list the parts of a computer and the devices plugged into it, without opening its case. Use them to see which graphics card or network card a computer has, or whether it noticed the printer you plugged in. They come with the system.

A computer has two places where hardware sits. The Peripheral Component Interconnect (PCI) bus holds what is on the motherboard: the expansion cards and the parts built into it. The Universal Serial Bus (USB) holds what you plug into its ports.

> [!DEFINE] PCI
> Peripheral Component Interconnect: the bus on the board that expansion cards and built-in parts sit on.

> [!DEFINE] USB
> Universal Serial Bus: the bus for plugged-in devices.

{{table}} shows which command lists each, on the two systems that have them.

Table: The hardware lists

| To list | Linux | FreeBSD |
| --- | --- | --- |
| The motherboard and its cards | `lspci` | `pciconf -lv` |
| The devices in the ports | `lsusb` | `usbconfig` |

Each line of lspci starts with the place of the part, a slot written as bus:device.function, then says what kind of part it is and its name: 01:00.0 VGA compatible controller, for example, and the name of the graphics card. lsusb gives each device a number, and lsusb -t draws the ports as a tree, the free ones too. A device you switched off carries the mark [disabled].

```command
id: jsc:command/linux/lspci
```

```command
id: jsc:command/linux/lsusb
```

```command
id: jsc:command/freebsd/pciconf
```

```command
id: jsc:command/freebsd/usbconfig
```

The devices command is a shorter list, and every system has it. It names the peripherals linked to your computer and nothing else ([](jsc:system_commands)).

## What an Envya card is doing

A computer with an Envya graphics card has envya-smi too, on Linux, FreeBSD and Solarix, since it comes with the card's driver. It shows how hot each card is, what it draws, how much of its memory is taken, how hard it works, and what is on it: the monitors, the windows and the models of an AI ([](jsc:models_on_the_cards)). envya-smi -l 1 shows it again each second, until you press [[Ctrl+C]].

```command
id: jsc:command/linux/envya-smi
```

## If something goes wrong

> [!PROBLEM] The shell says lspci is not found.
> lspci and lsusb belong to Linux. On FreeBSD type pciconf -lv and usbconfig; on the other systems type devices.

> [!PROBLEM] lsusb or usbconfig prints nothing.
> The motherboard is from before USB: its ports are serial and parallel ones, which these lists leave out. Type devices.

> [!PROBLEM] pciconf answers with a line that starts with usage.
> It wants -l, or -lv to see the names of the parts too.

> [!SEE] jsc:system_commands, jsc:expansion_cards
