---
section: desktop_settings
order: 213
icon: jsc:monitor
---
# Settings and the Control Panel

Settings is where you change how your Frames works: its look, its sound, its network and its disks. It has a left column that lists its pages, and the page you choose appears at the right. The program is called Settings on every edition but Frames 7, where it is called Control Panel. It comes with the system, and each computer keeps settings of its own.

Frames 7 and Frames 10 open Settings on a home page. On Frames 7 the home page is a list of categories, and on Frames 10 it is a grid of tiles. The other editions open on their first page, Personalize.

```drawing jsc:desktop 97 The Control Panel, the home page of Settings on Frames 7.
{"system":"jsc:frames_7","windows":[{"program":"jsc:settings","x":6,"y":6,"w":330,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

```drawing jsc:desktop 97 Settings on Frames 11, open on its Personalize page.
{"system":"jsc:frames_11","windows":[{"program":"jsc:settings","x":6,"y":6,"w":330,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

{{table}} shows the pages of Settings.

Table: The pages of Settings

| Page | What you do there |
| --- | --- |
| Personalize | Choose the wallpaper and the clock, and on some editions the accent, the theme and the light or dark look. |
| System | Name the computer, read its hardware, and restart into the firmware. |
| Network | Set the public share, how much of the items on the system disk the network may take ([](jsc:local_storage)); share folders, allow or refuse remote programs, and, from Frames XP on, open Remote Desktop. |
| Storage | See each disk, its size and how full it is. The system disk is marked with [sys]. |
| Display | Set the brightness, in steps of 10 percent, and the scale the desktop is drawn at, from 100 down to 50 percent: the smaller it is, the more fits. |
| Programs | See the installed programs, uninstall them, and update the ones the Mirror has newer ([](jsc:programs)). |
| Sound | Set the volume, mute the sound, choose the output, and test the sound. |
| Address | See the name and the address the computer has on the network, and give it a fixed one ([](jsc:addresses)). |
| Users | See who is signed in, the accounts of the computer, and who may use its screen from another computer or is on it now. |

[Personalize](jsc:personalize) is explained on its own page, and so is the [Effects page](jsc:effects), which each edition keeps inside another page. The sound has [its page](jsc:system_sounds) too, and so has [sharing folders](jsc:shared_folders).

## The pages of each edition

Frames 95 lists its nine pages at the left, with no home page. Its Effects page is reached from Display.

Frames XP lists the same nine pages. Its Effects page, called Performance Options, is reached from System.

Frames 10 opens on a home page: the heading "Frames Settings", and eight tiles in two rows of four. The tiles are System, Display, Sound, Network, Personalize, Storage, Programs and Users. The Address page is in the list at the left, once a page is open.

Frames 11 and Frames 12 list the same nine pages, with no home page. Their Effects page, called Visual effects, is reached from Personalize.

## The categories of Frames 7

The Control Panel of Frames 7 has seven categories, under the heading "Adjust your computer's settings". Each one is a link, with a line of text under its name that is a link too.

Table: The categories of the Control Panel

| Category | Its line of text | What it opens |
| --- | --- | --- |
| System and Security | Look after the disks | System, through its title; Storage, through its line of text |
| User Accounts | The accounts on this computer | Users |
| Network and Internet | Share folders, allow remote programs | Network |
| Appearance and Personalization | Change the theme | Personalize |
| Hardware and Sound | Adjust the display | Sound, through its title; Display, through its line of text |
| Programs | Uninstall a program | Programs |
| Ease of Access | Optimize visual display | The Effects page, Performance Options |

## Opening a page

1. Open Settings from the Start menu. On Frames 7, open Control Panel.
2. Click a page in the list at the left, or a category or tile on the home page.
3. Change the setting you want on that page. It takes effect at once; only the Effects pages of Frames 95, XP and 7 wait for OK or Apply.

## The System page

The System page has a box for the name of the computer. It shows "(unnamed)" while the name is empty: type a name and press [[Enter]]. On a network the page also shows the full name the others reach it by, and the button "Rename this PC" changes both. On a notebook the page also has the [power mode](jsc:notebooks), which says how the battery is spent.

Below it are the facts of the hardware, under Device specifications: the board, the processor and its speed in megahertz (MHz), the system type, the installed memory in megabytes (MB), the graphics, the power supply and the peripherals. The specifications of the system follow, with its edition.

On Frames 7, the page also shows the [experience rating](jsc:effects), which is a set of scores for the parts. The button "Restart to firmware" restarts the computer into its [firmware](jsc:firmware) setup.

## If something goes wrong

> [!PROBLEM] The Address page says "On no network: no address."
> The computer is on no network. Join it with a cable or by wireless first ([](jsc:first_network)).

> [!PROBLEM] The button "Restart to firmware" is missing.
> The button shows only when a monitor is linked to the computer. Link a monitor, then open the System page again.

> [!PROBLEM] The Sound page says "No speakers linked".
> Link speakers to the computer ([](jsc:speakers)), then look at the page again. Without them the monitor plays the sound.

> [!PROBLEM] The Sound page says "PC speaker: beeps only", or "No sound hardware".
> The computer has no sound card, and its board has no sound of its own. See [Sound cards](jsc:sound_cards).

> [!PROBLEM] The Test button on the Sound page is grey.
> The computer has nothing that plays a recording: only the speaker in its case. Put in a sound card ([](jsc:sound_cards)).

> [!DEFINE] home page
> The first page of Settings on Frames 7 and Frames 10, which lists the categories or the tiles.

> [!DEFINE] experience rating
> Five scores that rate the processor, the memory, the graphics, the gaming and the disk of a computer.

> [!DEFINE] accent
> The highlight colour of the desktop, used for selections and buttons.

> [!DEFINE] theme
> A named preset that sets the accent and the wallpaper together.

> [!SEE] jsc:personalize, jsc:effects, jsc:system_sounds, jsc:shared_folders
