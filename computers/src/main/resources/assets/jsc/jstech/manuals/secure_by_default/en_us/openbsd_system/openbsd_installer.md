---
section: openbsd_install_steps
order: 402
---
# Installing OpenBSD, question by question

OpenBSD's installer asks its questions at the terminal, one under the other, and you answer each one by typing and pressing Enter. The answer in square brackets is the one Enter takes when you type nothing.

Put the OpenBSD CD in a drive joined to the computer and start the computer from it ([](jsc:boot_menu)). The first question is (I)nstall, (U)pgrade, (A)utoinstall or (S)hell?: type i.

```drawing jsc:installer 97 The installer's first question, as the screen shows it.
{"system":"jsc:openbsd","page":"welcome","zoom":1.7}
```

Table: The questions it asks

| Question | What your answer does |
| --- | --- |
| `System hostname?` | Names the computer. |
| `Start sshd(8) by default?` | Lets other computers reach this one, or not. |
| `Do you expect to run the X Window System?` | Says whether a desktop will run here at all. |
| `...started by xenodm(1)?` | Starts the desktop with the computer. No, the default, keeps it at the terminal. |
| `Which disk is the root disk?` | Chooses the disk the system goes on: wd0 for an IDE disk, sd0 for a SATA one. |
| `Use (W)hole disk or (E)dit the MBR?` | w takes the whole disk; e puts OpenBSD in the free room beside what the disk holds. |
| `Location of sets?` | The CD, cd0, or http to fetch them from the network's Mirror. |
| `Set name(s)?` | Which sets to install; done starts the copy. |

The network, the password and the time zone are answered for you: the computer has no account to protect yet and the world keeps one clock. How the disk is laid out is on the next page ([](jsc:openbsd_install_disk)).

## Choosing the sets

At Set name(s)? the installer lists the sets with a mark beside each one it will copy ([](jsc:openbsd_getting_it)). Type -man\* to leave the manual out, and the name of a set to put it back; all puts every set back. bsd and base75.tgz always go. Type done to start the copy.

```drawing jsc:installer 97 The sets being copied, a bar for each.
{"system":"jsc:openbsd","page":"copy","at":60,"zoom":1.5}
```

When the copy ends, answer Exit to (S)hell, (H)alt or (R)eboot? with r, and take the CD out. You know it worked when the computer starts from its own disk and stops at a login prompt ([](jsc:openbsd_first_login)).

## If something goes wrong

> [!PROBLEM] The installer says the disk is too small.
> OpenBSD needs 1,024 MB. Choose a bigger disk, or answer w to take the whole disk.

> [!PROBLEM] The installer says it is not a valid choice.
> Type the disk's name as the question lists it, such as wd0.

> [!PROBLEM] The http sets are not found.
> The computer is not on a network with a Mirror. Answer cd0, and the sets come from the CD.

> [!SEE] jsc:installing, jsc:openbsd_install_disk, jsc:openbsd_boot_prompt
