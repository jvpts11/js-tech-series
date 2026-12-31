---
section: midsoft_installs
order: 199
icon: jsc:dvd_rom
---
# Setting up Frames 7, 10, 11 and 12

From Frames 7 on, Setup is a window you use with the mouse: it asks where the system goes and what to call the computer, and copies the files. Every edition asks for the same things, in a look and with words of its own.

Frames 7 comes on a DVD, which goes in a DVD Drive. Frames 10, 11 and 12 come on a USB stick, which goes in the USB port of a Dock Station joined to the computer, or in a USB port on the front of a case of the Transition or newer ([](jsc:drives), [](jsc:dock_station), [](jsc:case_front)).

## Starting the setup

1. Put the DVD in its drive, or plug the stick in.
2. Turn the computer on, and press [[F12]] while it tests itself. The Boot Menu opens ([](jsc:boot_menu)).
3. Choose the installer of your edition, such as "Frames 10 installer".
4. Follow its pages, as the tables below give them. [[Enter]] does what the Next button does.
5. When the page says "Setup is finished.", take the medium out and press Restart.

A computer with no system goes to its firmware by itself, and you start the installer from there ([](jsc:setup_utility)). [[F3]] leaves the setup as long as the copy has not begun. [[Esc]] only closes the monitor: Setup stays where it was, and a copy goes on without you.

## Frames 7

The setup of Frames 7 is a glass window titled "Install Frames". It asks for the name after the copy, and shows the two phases of the install along the foot of the screen: "Collecting information" and "Installing Frames".

Table: The pages of Frames 7

| Page | What it shows |
| --- | --- |
| Welcome | One large "Install now" button, and the disk Setup found for the system. |
| Disk | "Where do you want to install Frames?" |
| Copy | "Installing Frames...", with the steps Copying Frames files, Expanding Frames files, Installing features, Installing updates and Completing installation. |
| Name | "Choose a name for your computer to distinguish it on the network." |
| Done | "Setup is finished." |

## Frames 10

The window of Frames 10 is white, titled "Frames Setup". Once the files are copied, the name page takes the whole screen in blue.

Table: The pages of Frames 10

| Page | What it shows |
| --- | --- |
| Welcome | One large "Install now" button, and the disk Setup found for the system. |
| Disk | "Where do you want to install Frames?" |
| Copy | "Installing Frames", with the steps Copying Frames files, Getting files ready for installation, Installing features, Installing updates and Finishing up. |
| Name | "Name your PC": the name the computer goes by on the network. |
| Done | "Setup is finished." |

## Frames 11

Frames 11 uses pale cards, in a window titled "Frames 11 Setup", with the buttons Next and Back on each card. Here the name comes before the copy, so once the copy starts you have nothing more to answer.

Table: The pages of Frames 11

| Page | What it shows |
| --- | --- |
| Welcome | "Install Frames 11", and the disk Setup found for the system. Next goes on. |
| Disk | "Where do you want to install Frames 11?" |
| Name | "Name this PC". |
| Copy | "Installing Frames 11", with the steps Copying files, Creating the system folders, Adding the built-in programs and Setting up the boot entry. |
| Done | "Setup is finished." The button on this card is Restart. |

```drawing jsc:installer 97 Frames 11 installing, its steps ticked off as they end.
{"system":"jsc:frames_11","page":"copy","at":50}
```

## Frames 12

Frames 12 has a setup of its own, one card on a dark screen, with its four steps written along it: Language, Where it goes, Putting it there and Your name.

Table: The pages of Frames 12

| Page | What it shows |
| --- | --- |
| Hello | The language, which is that of your game, how much of a disk Frames takes, and whether the neural processor (NPU) of this computer is enough for Autopilot. |
| Where should Frames go? | Each disk as a bar, cut where its partitions are. Click a part of the bar to choose it: a line under it says what happens to what is there. |
| Putting Frames 12 there | How far the copy is. You can leave the monitor meanwhile. |
| What is this PC called? | The name the other computers of the network see. |
| Frames 12 is ready | "Restart now" starts it. |

On a new disk, leave the free space chosen and press Install. To change the partitions first, click Change: Delete, Format, New and Extend come up for the part you chose, and those that lose files ask before.

```drawing jsc:installer 97 Frames 12 asks where it goes, each disk drawn as a bar.
{"system":"jsc:frames_12","page":"disk"}
```

## The disk page of Frames 7, 10 and 11

On a new disk there is one row, "Disk 0, Unallocated space". Leave it chosen and press Next: Setup makes the partitions it needs and installs there. That is all most computers ask for.

On a disk with something on it already, the page lets you say exactly where the system goes. It lists the disks and the partitions of each ([](jsc:partitions)) in a table with the columns Disk, Size, Free and Holds. A line under the table says what Next will do with the row you picked, and it is worth reading before you press it.

Between the table and that line are five links, {{table}}. Each has a key of its own too.

Table: The links under the list of partitions

| Link | Key | When it works |
| --- | --- | --- |
| Refresh | `R` | Always. It reads the disks again. |
| Delete | `D` | On a partition. It asks first, because every file and item on it is lost. |
| Format | `F` | On a partition. It asks first, for the same reason. |
| New | `N` | On free space, while the disk can take another partition. It opens a size box. |
| Extend | `X` | On a partition with free space after it, when its file system can grow. |

New opens a row with a size box, the unit MB, and the buttons Apply and Cancel. Type how much of the free space the new partition takes. The rest stays unallocated, for another partition later. While the size box is open, only Refresh and that New stay lit, and Next waits for Apply or Cancel.

A small partition that Holds "The boot entries" is the one the UEFI starts the computer from. Setup makes it when the disk has none. Leave it alone: every system on the disk starts through it.

```drawing jsc:installer 97 Frames 10's disk page, the links under its list.
{"system":"jsc:frames_10","page":"disk"}
```

## If something goes wrong

> [!PROBLEM] The firmware does not offer the installer, and says: "No installation medium is in a drive linked to this machine."
> The DVD Drive or the Dock Station is not joined to the computer, or the medium is not in it. Plug it in, and join the drive ([](jsc:peripheral_cables)).

> [!PROBLEM] The disk page says: "There is not room for Frames 10 here."
> Pick a bigger partition or free space. If the disk is full of partitions you do not need, delete them with the Delete link, and pick the free space they leave.

> [!PROBLEM] The disk page says that Frames cannot be installed on this partition as it is: format it first.
> The partition holds another system, or uses a file system Frames does not run from. Pick another row to keep what is on it, or press Format to lose it all and install there.

> [!PROBLEM] The copy stops and says: "The medium was taken out before the system was written."
> Put the medium back, start the setup again, and leave it in until the copy ends.

> [!SEE] jsc:frames_setup_95_xp, jsc:two_systems, jsc:dock_station, jsc:drives
