---
section: frames_machine_tools
order: 249
---
# System Properties

System Properties is the window where Frames keeps the facts of the machine: which system it runs, what is installed in it, and the name the network knows it by. From Frames XP on it is also where you let other computers reach this screen, on its tab Remote.

You open it in a different place on each edition, as {{table}} shows.

Table: Where System Properties opens

| Edition | Where |
| --- | --- |
| Frames 95 | The Help menu of the file window, About this computer ([](jsc:file_explorer)). |
| Frames XP | The same Help menu, or View system information in the task pane of My Computer. |
| Frames 7 and newer | Settings, on the page Network, with the button Remote Desktop.... It opens on the tab Remote. |

From Frames 7 on, the button System properties of the file window opens the page System of Settings instead, which tells the same facts ([](jsc:frames_settings)).

## The tabs

Frames 95 shows four tabs: General, Device Manager, Hardware Profiles and Performance. Frames XP shows seven in two rows: System Restore, Automatic Updates and Remote on the back row, then General, Computer Name, Hardware and Advanced on the front row. The later editions keep four: Computer Name, Hardware, Advanced and Remote.

Table: What each tab shows

| Tab | Edition | What it shows |
| --- | --- | --- |
| General | Frames 95 and XP | The system and its year, the name the machine is registered to, then the processor, the memory, the board, the power supply and the linked peripherals. The last line, Build, says whether the machine comes up or is not valid. |
| Computer Name | Frames XP and newer | A field for the computer's name. Type the name and press [[Enter]] to keep it. The field takes 24 characters at most. |
| Hardware | Frames XP and newer | The parts installed in the computer: board, processor, memory, graphics and power supply. |
| Device Manager | Frames 95 | The same list of parts. |
| Hardware Profiles | Frames 95 | The profile "Original Configuration (Current)". The computer starts with the parts it has, so a change of part is a change of profile. |
| Advanced | Frames XP and newer | A Settings... button, because the visual effects and the screen are set in Settings. On a machine with a monitor it also has a Restart... button, which restarts into the firmware setup. |
| Performance | Frames 95 | A Settings... button, for the visual effects and the screen. |
| System Restore | Frames XP | A Backup Console... button: system images and backups are kept on the Backup Console's tapes ([](jsc:backups)). |
| Automatic Updates | Frames XP | A Programs... button: what the Mirror has newer for this computer is listed with its programs. |
| Remote | Frames XP and newer | Whether other computers may connect to this one's screen, and who. |

## The Remote tab

Remote Desktop lets you use this computer from the monitor of another ([](jsc:remote_desktop)). A Personal Computer and a notebook let nobody in until you allow it here. The servers and the other computers let others in from the start.

1. Tick "Allow remote connections to this computer".
2. Under "Who may connect:", keep anyone on the network, or write the names of the players who may, with commas between.
3. Press OK.

Under it, "Share this screen" opens the same screen to a VNC viewer: both people see it and use it together. The last line says who is connected now.

## If something goes wrong

> [!PROBLEM] The computer name does not change.
> Type the name in the Computer Name tab and press [[Enter]]. The field stops at 24 characters, so use a shorter name.

> [!PROBLEM] The window shows a line that says none.
> The machine has no such part. Seat the part in the computer, then open the window again.

> [!PROBLEM] The Remote tab says "Type at least one name, or choose Anyone."
> You chose to let only some players in, and named none. Write their names, or let anyone on the network connect.

> [!SEE] jsc:file_explorer, jsc:this_pc, jsc:device_manager, jsc:backups
