---
section: frames_machine_tools
order: 222
---
# The Device Manager

The Device Manager lists the hardware of the machine and the port each piece is plugged into. You open it to see whether the computer found a device, which ports are free, and to disable a device, which stops the computer from using it, or enable it again. It is on Frames only, and it comes with every edition.

Its look follows the edition. On Frames 95 it is called System, and its window is System Properties: the views are round buttons at the top, and the actions are buttons under the list. On Frames XP and 7 it is a console window, with the views in its View menu. From Frames 10 on, the views are a switch in its menu row.

{{table}} shows the views:

Table: Views

| View | What the list groups by |
| --- | --- |
| Devices by type | What each device is. |
| Devices by connection | How each device is connected. |
| Devices by port | The port each device is plugged into. The free ports are listed too. |

From Frames XP on, the window has four menus, as {{table}} shows. A right click on a device opens the same entries as the Action menu.

Table: Menus of the window

| Menu | Entries |
| --- | --- |
| File | Exit |
| Action | Enable or Disable, Update Driver... (grey), Uninstall (grey), Properties and Refresh |
| View | The three views, and Show hidden devices (grey) |
| Help | About Device Manager (grey) |

The grey entries are there because the real window has them, and they do nothing. The bar at the foot counts the devices, and says when one needs attention, such as a power supply that is worn out.

## Disabling a device

1. Select the device in the list.
2. Open the Action menu and choose Disable. A device that is already disabled offers Enable. On Frames 95, press the button Disable.
3. Look at the list: a disabled device is drawn crossed out.

A device you disable stays plugged in, and you can enable it again at any time. Only a device on one of this computer's own linked ports can be disabled.

## What a disabled device stops doing

Table: When a device is disabled

| Device | What stops |
| --- | --- |
| Monitor | It goes dark, and its video memory is not counted. |
| Speaker | It is silent. |
| Any Redstone Interface | It neither reads nor gives a signal. |
| Network Gateway | It is not active while its owner is disabled. |
| Dock Station and the drives | The computer does not read what is in them. |

> [!DEFINE] Port
> A socket on the machine, such as a card slot or a link port, that a device is plugged into.

> [!DEFINE] Hub
> A device that adds ports of its own. A device plugged into a hub is listed under it.

A hub is a device too, and disabling a hub disables every device under it. If you unlink a device, its disabled setting is removed, so a device you link again comes back enabled.

## If something goes wrong

> [!PROBLEM] The device you want to disable is missing from the list.
> Only a device on one of this computer's linked ports can be disabled. Link it first ([](jsc:peripheral_cables)).

> [!PROBLEM] You disabled the only monitor of the computer.
> Cut its peripheral cable and lay it again. It comes back enabled ([](jsc:disable_device)).

> [!PROBLEM] Every device under a hub is disabled.
> Enable the hub again. A device disabled by itself stays disabled, so enable it too.

> [!PROBLEM] Update Driver, Uninstall and Show hidden devices are grey.
> They do nothing here. Use Enable and Disable, which are the actions that work.

> [!SEE] jsc:disable_device, jsc:peripheral_cables
