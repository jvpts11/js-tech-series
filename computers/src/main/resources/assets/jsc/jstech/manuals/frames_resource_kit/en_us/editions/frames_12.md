---
section: editions
order: 233
---
# Frames 12

Frames 12 is the newest edition, the sixth, for an Exa computer. It runs the programs of Frames 11 with a look of its own, and brings Autopilot: an assistant in the taskbar that you ask in your own words to open a program, change the look of the desktop, tidy your screenshots, say what is inside a file or tell you about the computer.

It takes the most room of the family: 32,768 MB of the disk, which is 128 items on an Exa disk, and 16,384 MB of memory for itself. It installs from a USB stick in the [Dock Station](jsc:dock_station), or in a USB port on the front of the case ([](jsc:case_front)).

You find its stick in a chest of the abandoned datacenters of the Exa ([](jsc:abandoned_buildings)), or buy it from a Master Programmer ([](jsc:computer_villagers)).

> [!DEFINE] Autopilot
> Frames 12's assistant in the taskbar, which does what you ask it in a sentence.

```table
{"caption": "Frames 12 at a glance", "rows": [[{"words": "Minimum era"}, {"words": "Exa"}], [{"words": "Install medium"}, {"words": "USB stick, in the Dock Station"}], [{"words": "Footprint"}, {"amount": 32768, "unit": "MB"}], [{"words": "RAM held"}, {"amount": 16384, "unit": "MB"}], [{"words": "Version line"}, {"words": "Frames NT 10.0"}]]}
```

## Installing Frames 12

1. Put the Frames 12 USB stick in the Dock Station, and start the computer from it. If the computer does not start from it, open the Boot Menu ([](jsc:boot_menu)).
2. Press Next on the page "Hello". It says whether Autopilot will work on this computer.
3. Choose where Frames goes, and press Install.
4. Wait for the copy. You can leave the monitor while it works.
5. Give the computer a name, then take the stick out and press "Restart now".

Each page is explained in [](jsc:frames_setup_7_10_11).

Its splash screen is dark blue: the four panes light up one after another, circles go out from them, and then the computer signs in, as on Frames 10. On a new computer it says "Hi." instead. Frames 12 has no sounds of its own, so it starts in silence.

## Asking Autopilot

Autopilot runs on the neural processor (NPU) inside the computer's processor, and needs one of 40 trillion operations a second (TOPS) or more. Every Exa processor made for a desk computer has that. Most of those made for servers do not, and there the taskbar is the plain one of Frames 11, with no box.

1. Click the box "Ask Autopilot" beside Start. A pane opens at the right of the screen.
2. Type what you want, in English, and press [[Enter]].
3. Read the answer in the pane. If Autopilot would move files, it shows you where first: press "Move them" to agree, or "Show first" to open the file window and look at them.

{{table}} shows what it can do. You can ask for more than one of these in a sentence.

Table: What you can ask Autopilot

| Ask | What it does |
| --- | --- |
| `turn on dark mode` | Turns the dark mode of the Settings on, or off. |
| `open calculator` | Opens a program that is on this computer, by its English name or its command. |
| `move my screenshots to Documents/Shots` | Moves the files whose names start with "screenshot" from Downloads and the Desktop to the folder after the word to. With no folder named, they go to Screenshots, in your Pictures. |
| `make a folder called Rails on the desktop` | Makes the folder at once, on the Desktop or in the folder you name. With no name, it is New folder. |
| `what is notes.txt?` | Finds that file on the computer, reads it, and says what is in it. |
| `how much space is left` | Says what is free on the system disk. |
| `what processor does this PC have` | Names the processor, its cores, the memory and the TOPS of the neural processor. |
| `help` | Says what it can do. |

It does only these things, and it says so when it does not know what you asked. [[Esc]] closes the pane, and the conversation stays in it until you leave the world.

## Files that are described to you

File Explorer opens on icons here, and shows a picture by the picture itself. At the right of the window stands a pane about the file you chose. On a computer that runs Autopilot, the pane says in a sentence what the file is: how many rows a table has and which columns, what a script asks for, the size and the main colour of a picture, how a text begins.

To ask about a file from anywhere, right-click it and choose "Ask about this file". A folder has "Ask about this folder". The button "Ask about it" in the pane does the same.

Autopilot reads the file each time and never writes in it. It does not read recorded photographs, nor a file too long for it, and says so.

## Start and the notices

Start opens in the middle of the screen, over the taskbar. Its box at the top takes a program's name or a question: type, and the programs that match are listed, with "Ask Autopilot" and your words under them. Below the pinned programs stand "Autopilot suggests", with one thing you may want to do now, and "Recommended", with the files you opened last. "All programs" lists the rest.

While files are copied, a small window tells how fast they go, what is left and how long it takes. "Pause" holds the copy, and "Resume" goes on with it.

## If something goes wrong

> [!PROBLEM] There is no "Ask Autopilot" box beside Start.
> The processor's neural processor gives less than 40 TOPS. Put in an Exa processor made for a desk computer ([](jsc:processors)). If the processor is one of those, Autopilot was switched off in the Settings.

> [!PROBLEM] Autopilot says "I can't find a program called", and the name.
> Write open and the name alone, with no other word: open calculator, not open the calculator. It knows a program by its own English name or its command, so File Explorer is files to it ([](jsc:programs_by_name)).

> [!PROBLEM] Autopilot says "I can't read this kind of file."
> It reads texts, tables, programs, IQL scripts, web pages, settings and drawings. A recorded photograph or a program already built is closed to it.

> [!PROBLEM] Autopilot answers only with the list of what it can do.
> It did not understand. Ask in English, with the words of the table.

> [!PROBLEM] The installer says "Frames 12 needs Exa era hardware or newer; this machine is Advanced era."
> An Advanced computer cannot run Frames 12. Frames 11 runs on it ([](jsc:frames_11)).

> [!SEE] jsc:frames_11, jsc:editions_compared, jsc:processors, jsc:notices
