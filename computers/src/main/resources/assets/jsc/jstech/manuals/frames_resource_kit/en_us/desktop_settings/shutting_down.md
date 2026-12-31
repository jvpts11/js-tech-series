---
section: desktop_settings
order: 217
icon: jsc:monitor
---
# Signing out, shutting down and restarting

When you have finished, you can log off, shut the machine down, or restart it. Closing the monitor with [[Esc]] does none of these: the computer goes on running. Each edition has its own control for this in the Start menu ([](jsc:start_menus)).

{{table}} shows the power control of each edition.

Table: The power control of each edition

| Edition | Where it is |
| --- | --- |
| Frames 95 | The row Shut Down, under the programs in Start. It opens a dialog of its own, Shut Down Frames. |
| Frames XP | Log Off and Turn Off Computer, in the footer of Start. Each opens a window of its own. |
| Frames 7 | The button Shut down, at the foot of Start, with an arrow beside it. |
| Frames 10 | The power button, at the foot of the rail in Start. |
| Frames 11 and 12 | The power button, in the footer of Start. |

## The power menu

On Frames 7 the button Shut down does what it says: press it, and the machine powers off with nothing asked. The arrow at its side opens a small menu with the rest, which is Log off, Restart and Sleep.

From Frames 10 on, and on Frames Server, the power button opens the menu itself, with Sleep, Shut down and Restart. To log off, right-click the Start button and point at "Shut down or sign out" at the foot of the menu.

{{table}} shows what each row does.

Table: The rows of the power menu

| Row | What it does |
| --- | --- |
| Shut down | The machine powers off. |
| Restart | The machine powers off and starts again. If there is no goodbye message to show, the power-on self-test (POST) screen opens at once. |
| Sleep | The screen goes dark and the machine leaves the network and draws little power, with everything open kept. Only a Personal Computer can do it, so no other machine shows the row. |
| Log off | The open programs close, the screen closes, and the machine keeps running. |

A click outside the menu closes it without doing anything. [[Esc]] closes it too.

## The two windows of Frames XP

Frames XP turns the desktop grey and shows its choices as large buttons in the middle of the screen. "Turn off computer" has three buttons, and "Log Off", with your name in its title, has two.

{{table}} shows the buttons.

Table: The buttons of Frames XP's two windows

| Window | Button | What it does |
| --- | --- | --- |
| Turn off computer | Stand By | What Sleep does on the later editions. On a machine that cannot do it, the button is dead. |
| Turn off computer | Turn Off | The machine powers off. |
| Turn off computer | Restart | The machine powers off and starts again. |
| Log Off | Switch User | The screen closes and everything open goes on running, for whoever comes next. |
| Log Off | Log Off | The open programs close, the screen closes, and the machine keeps running. |

Cancel and [[Esc]] close either window without doing anything.

## Shut Down Frames, on Frames 95

Frames 95 asks "Are you sure you want to:" and lists four choices, one of them marked. Mark one with a click or with the up and down arrows, then press Yes, or [[Enter]]. No and [[Esc]] close the dialog, and Help opens the help.

Table: The choices of Shut Down Frames

| Choice | What it does |
| --- | --- |
| Shut down the computer? | The machine powers off. |
| Restart the computer? | The machine powers off and starts again. |
| Restart the computer in MC-DOS mode? | The machine starts again at a prompt, with no desktop. Type win there to start it again into Frames. |
| Close all programs and log on as a different user? | The open programs close, the screen closes, and the machine keeps running. |

## Shutting down from the desktop

1. Open the Start menu.
2. Click the power control of your edition, as {{table:-4}} shows.
3. Click what you want in the menu or the window that opens. On Frames 7 there is nothing left to choose.

## What the computer does

The desktop closes first. Then the machine acts on your choice: a shutdown turns it off, a restart starts it again, and a log off leaves it running. To open the firmware setup, use the button Restart to firmware on the System page of [Settings](jsc:frames_settings).

## If something goes wrong

> [!PROBLEM] You chose Shut down by accident.
> Nothing is asked again from Frames 7 on, so the choice goes at once. To bring the computer back, press its power button.

> [!PROBLEM] The computer restarts and shows the power-on self-test (POST) again.
> That is a restart, and it is expected. The check runs again at every start.

> [!PROBLEM] The computer still runs after Log off.
> That is expected: Log off closes only the screen. To shut the machine down, open the desktop again and choose Shut down.

> [!PROBLEM] Frames 95 comes up at a prompt, with no desktop.
> It was restarted in MC-DOS mode. Type win and press [[Enter]].

> [!DEFINE] Power menu
> The small menu over the power button of the later Frames, with Shut down, Restart and Sleep.

> [!SEE] jsc:firmware, jsc:frames_settings
