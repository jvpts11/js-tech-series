---
section: solarix_section
order: 370
---
# The Solarix editions

Solarix is a Unix for servers and workstations: Sun Mesosystems made it, and Prophet does from Solarix 11 on, after it bought Sun. It comes up at a desktop with a prompt a click away. You take it for what the others do not have: it splits one server into zones ([](jsc:solarix_zones)), it installs other machines with nobody at them ([](jsc:solarix_network)), and it gives a desk to every player through Sun Ray units.

There is an edition for each era ({{table}}). Each needs a machine of its era or newer, with one of the processors named. Solarix runs on Sun's SPARC processors, and on x86 too, so an ordinary computer takes it.

```table
{"caption": "The Solarix editions", "heads": ["Edition", "From the era", "Processors", "Disk it takes", "Memory while it runs", "Desktop"], "rows": [[{"words": "Solarix 2"}, {"words": "Vintage"}, {"words": "SPARC, x86"}, {"amount": 150, "unit": "MB"}, {"amount": 16, "unit": "MB"}, {"words": "OpenWindows"}], [{"words": "Solarix 8"}, {"words": "Legacy"}, {"words": "SPARC, x86"}, {"amount": 2048, "unit": "MB"}, {"amount": 64, "unit": "MB"}, {"words": "CDE"}], [{"words": "Solarix 9"}, {"words": "Legacy"}, {"words": "SPARC V9, x86"}, {"amount": 3072, "unit": "MB"}, {"amount": 96, "unit": "MB"}, {"words": "CDE"}], [{"words": "Solarix 10"}, {"words": "Transition"}, {"words": "SPARC V9, x86"}, {"amount": 5120, "unit": "MB"}, {"amount": 384, "unit": "MB"}, {"words": "GNOME"}], [{"words": "Prophet Solarix 11"}, {"words": "Standard"}, {"words": "SPARC V9, x86-64"}, {"amount": 8192, "unit": "MB"}, {"amount": 1024, "unit": "MB"}, {"words": "GNOME"}], [{"words": "Prophet Solarix 11.4"}, {"words": "Advanced"}, {"words": "SPARC V9, x86-64"}, {"amount": 12288, "unit": "MB"}, {"amount": 2048, "unit": "MB"}, {"words": "GNOME"}]]}
```

> [!DEFINE] Solarix 2
> The first Solarix, of the Vintage era, with OpenWindows for its desktop.

> [!DEFINE] Solarix 8
> The Solarix of the Legacy era, with CDE.

> [!DEFINE] Solarix 9
> The second Solarix of the Legacy era, with CDE too.

> [!DEFINE] Solarix 10
> The Solarix of the Transition era: GNOME, zones, ZFS and DTrace came with it.

> [!DEFINE] Prophet Solarix 11
> Solarix of the Standard era, Prophet's after it bought Sun.

> [!DEFINE] Prophet Solarix 11.4
> The last Solarix, of the Advanced era.

> [!DEFINE] OpenWindows
> Solarix 2's desktop, OPEN LOOK's: menus on the right button, pins that keep a menu open, and Sun's DeskSet of programs.

## Installing it

You get the disc as you get any other system's ([](jsc:installing)). Its installer runs in text, and asks everything on one page.

1. Start the computer from the disc. Press [[F12]] as it comes on, and pick it ([](jsc:boot_menu)).
2. Choose the disk with UP and DOWN. If it holds another system, press 1 to erase it, or 2 to install beside it.
3. Type the computer's name, and press [[Enter]].
4. Wait for the copy, take the disc out, and press [[Enter]] to restart.

It worked when the desktop of the table comes up. [[F3]] leaves the installer, as long as the copy has not begun.

## Serving Sun Ray units

From Solarix 8 on, a machine can serve its desktop to Sun Ray units on its network, once Sun Ray Server Software is installed on it. Each player carries a smart card, and the card shows its session on any unit ([](jsc:sun_ray)). utwho lists the session of each card.

```command
id: jsc:command/solarix/utwho
```

## If something goes wrong

> [!PROBLEM] The installer says the system needs other hardware.
> The computer is older than the edition, or its processor is not one of those in the table. Take an edition of your era ([](jsc:processors)).

> [!PROBLEM] utwho says "No Sun Ray sessions on this server."
> No card has been put into a unit yet, or no unit reaches this server: it has to run Sun Ray Server Software, on the network the units are cabled to.

> [!SEE] jsc:cde, jsc:gnome, jsc:solarix_packages, jsc:the_systems
