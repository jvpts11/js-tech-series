---
section: racks
order: 63
icon: jsc:pakard_ns16200
covers: [jsc:pakard_ns16200, jsc:pakard_ns16200_case]
---
# Neverstop: the Pakard NS16200

The Pakard NS16200 is a 2U rack server of the Transition era built never to stop. Two of them in one rack run as one, in step: every process runs on both, and when one goes down the other carries on and you lose nothing. It takes Pakard's zx2 board alone, with two processors, two expansion cards and two drives, and it runs NonStop OS J06.14, which runs on no other machine.

> [!DEFINE] NonStop OS J06.14
> Pakard's system for the NS16200, which runs every process twice, on the server and on its partner.

## Making a pair

1. Make two NS16200 at the Transition bench, the case first and then the server from it ([](jsc:electronics_workbench)), and fit each with its parts, as any rack server ([](jsc:server_racks)): the Pakard zx2 Board, an Integra Itanic 2 of the Transition such as the Itanic 9050, DDR2 memory and a power supply. The zx2 drives no monitor by itself, so put a graphics card in as well. A board made at a bench needs its firmware first ([](jsc:computer_making_machines)).
2. Put both in the same rack, with a disk in a bay of each. They take four of its eight units. The first two NS16200 from the top of the rack are the pair, and a KVM Switch lets your monitor choose between them ([](jsc:kvm_switch)).
3. Install NonStop OS J06.14 on each, from its DVD, as any server's system ([](jsc:installing)).
4. Switch both on. On the rack's screen, each server's card shows NEVERSTOP, with the partner it is paired with, and PAIR, which says "in step". The PAIR lamp under its power button is green.

```recipes
type: jsc:transition_electronics
making: jsc:pakard_ns16200_case
```

```recipes
type: jsc:transition_electronics
making: jsc:pakard_ns16200
```

## When one goes down

Each process of NonStop OS has its primary on one server and its backup on the partner, and the primary sends its backup checkpoints as it works. When a server of a pair goes down, switched off or failed, each backup on the other takes over where its primary stopped: no transaction is lost.

The network's event log records the failover. The card of the server left says "running alone", LAST FAILOVER keeps its day and hour, and the PAIR lamp turns amber. Switch the other server back on, and the two run in step again.

## At the TACL prompt

NonStop OS speaks TACL; its prompt is `TACL>`. There, status lists the processes, each with its backup, and `status pair` tells you how the pair stands, without the rack's screen.

```command
id: jsc:command/nonstop/status
```

```command
id: jsc:command/nonstop/peek
```

The same prompt has fetch. It takes the whole terminal and turns the system's logo in three dimensions, shaded with characters, beside a summary of the machine. Any key gives the terminal back.

```command
id: jsc:command/nonstop/fetch
```

## If something goes wrong

> [!PROBLEM] The card says "no partner".
> Only one NS16200 stands in the rack. Put the second in the same rack.

> [!PROBLEM] The card says "running alone" with both in the rack.
> The other one is off, or its system is not up yet. Switch its bay on, and wait for NonStop OS to start.

> [!PROBLEM] NonStop OS will not install on a server.
> It runs only on the Pakard NS16200, and the NS16200 runs nothing else.

> [!PROBLEM] The NS16200 refuses a board.
> It takes Pakard's zx2 board alone.

> [!SEE] jsc:server_types, jsc:server_racks, jsc:failover
