---
section: installing_linux
order: 289
---
# The installers' keys, disks and desktop choice

The installers of Ubuntu, Debian and Fedora share one set of keys. The pages before this one say which key each step needs; this one lists them all, with what each one does. A click on a row of a list chooses it too.

{{table}} shows the keys in the Linux installers.

Table: Keys in the Linux installers

| Key | What it does |
| --- | --- |
| `UP and DOWN` | Move the cursor through the disk list, the desktop list and the Fedora hub. |
| `LEFT and RIGHT` | On Ubuntu's disk page, change how much room the system beside it keeps, 1 GB a press. |
| `ENTER` | Goes on from the page. On the done page it reboots. On the Fedora hub it opens the question under the cursor. On Ubuntu's disk page it first takes the choice under the cursor. |
| `1 to 9` | On the Fedora hub, opens the question with that number. |
| `Letters` | On the name page, type the computer's name, up to 256 letters. |
| `BACKSPACE` | Deletes the last letter of the name. |
| `E` | On the disk page of Debian and Fedora, asks to erase the chosen disk. |
| `Y` | In the erase prompt, erases the disk. ENTER erases too; any other key cancels. |
| `B` | On the Fedora hub, begins the installation. |
| `C` | On Fedora's disk and desktop pages, goes back to the hub. |
| `Q` | On Fedora, quits the installation, as F3 does. |
| `F3` | Quits the installation, but only before anything is written to a disk. |
| `ESC` | Closes the monitor the installer is shown on. The installation keeps running. |

## The disk

On Debian and Fedora, the disk page lists each disk with what it holds and what it has free, and its partitions under it. Below the list is what the system needs, and then what the installer does with the disk you chose:

- a disk that holds nothing is taken whole;
- a disk with free space takes the system there, and keeps its other partitions;
- a disk that has the same system already gets it again on the same partition.

Beside the system goes a swap partition as big as the memory, when there is room for one ([](jsc:swap)). Ubuntu asks the same things in its own way ([](jsc:install_ubuntu)).

To erase a disk, press E on the disk page. The prompt reads "Erase Disk N?", where N is the disk's number. It says every file on the disk will be deleted and that "This cannot be undone." Below it, "Y = erase" and "N = cancel" show the keys. A disk marked for erasing counts as empty, so its whole size counts.

> [!WARNING] Erasing deletes every file on the disk, and that cannot be undone.

> [!DEFINE] Erase
> Delete every file on a disk, so that the disk is empty before a system goes on it. An erase cannot be undone.

## The name

The name page says "This name identifies the computer at the prompt and on the network." The name becomes the host name and the name shown in the prompt. The field starts with the name the computer already has.

## The desktop

The desktop page lists the desktops this computer can run: KDE Plasma, GNOME and CDE from the Legacy on, and Cinnamon from the Standard on. They come on the system's own disc, so you need no network for one. "None, the terminal only" leaves the system at its terminal. A system you install over the network brings only the desktops the network's Mirror holds.

## The copy

The copy page shows its steps or a bar, and "About <n> seconds left". Leave the medium in until it ends. Then the installer says the system is installed, and "You can take the installation medium out: the machine now starts from its disk." To run the installer again, pick the medium at the boot menu ([](jsc:boot_menu)).

## If something goes wrong

> [!PROBLEM] The disk page says "There is not room for" and the system's name.
> Choose a disk with enough free room, put in a bigger one, or press E to erase the one you have chosen.

> [!PROBLEM] The page says "The disk's partition table has no room for another partition."
> The disk is on the old kind of table, which holds four. Delete a partition you do not need, or use another disk ([](jsc:partitions)).

> [!PROBLEM] The monitor closed in the middle of the copy.
> Nothing is lost: the copy goes on by itself. Click the monitor to see it again.

> [!SEE] jsc:install_ubuntu, jsc:install_debian, jsc:install_fedora
