---
section: mint_system
order: 296
---
# The live session and the installer

Linux Mint's medium starts a live session: the whole desktop, running off a disk in the computer's memory. You can try every program in it, and nothing you do is kept on the disk when the computer starts over.

The medium is a USB Flash Drive, which you get as any other system's ([](jsc:installing)). Put it in a Dock Station or in the USB port of the case, press [[F12]] as the computer starts, and pick it ([](jsc:boot_menu)).

> [!DEFINE] Live session
> The system running from its medium and a disk in memory, which writes nothing to the computer's disks.

Open Install Linux Mint on the live desktop to start the installer. It has five screens, and it asks no language, keyboard or time zone: the game already knows them.

> [!DEFINE] Install Linux Mint
> The live desktop's icon that opens the installer over the session.

```drawing jsc:installer 97 Linux Mint's installer, choosing the disk.
{"system":"jsc:linux_mint","page":"disk"}
```

{{table}} shows the installer's screens.

Table: The installer's screens

| Screen | What it asks |
| --- | --- |
| Installation type | To install beside the system on the disk, to erase the disk and install Linux Mint alone, or Something else, where you make the partitions yourself ([](jsc:own_partitions)). |
| Beside another system | Shown only beside one: how the disk is divided between the two. |
| Who are you? | The computer's name. The password waits for accounts. |
| The copy | Nothing: it shows what Linux Mint has while it copies. |
| Installation Complete | Continue Testing, or Restart Now. |

Linux Mint goes on ext4, with a swap as big as the computer's memory beside it.

1. Open Install Linux Mint on the live desktop.
2. Choose the disk and how to use it, and press Install Now. The installer lists what it is about to write, and asks before it writes it.
3. Type the computer's name while the files are copied, and press Continue.
4. At Installation Complete, press Restart Now and take the medium out.

It worked when the computer comes up at Cinnamon from its own disk.

## If something goes wrong

> [!PROBLEM] Install Linux Mint says the computer cannot take the system.
> The computer is older than the Standard era, or no disk has room for 12,288 MB.

> [!PROBLEM] What you installed or saved in the live session is gone.
> The live session keeps nothing. Install Linux Mint first, then set it up.

> [!PROBLEM] The medium was taken out before the system was written.
> Leave the medium in until Installation Complete, then start the installer again.

> [!SEE] jsc:installing, jsc:mint_overview, jsc:own_partitions
