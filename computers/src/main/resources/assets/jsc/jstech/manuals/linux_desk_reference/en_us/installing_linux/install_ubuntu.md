---
section: installing_linux
order: 286
---
# Installing Ubuntu

Ubuntu has its own installer, which asks three things: where the system goes, what the computer is called, and whether a desktop comes with it. You start it from Ubuntu's install medium, the disc or stick a system is installed from ([](jsc:installing)). Put it in a drive joined to the computer, press [[F12]] as the computer starts, and pick the medium ([](jsc:boot_menu)).

You need a Legacy computer or newer, and a disk with 8,192 MB of room. For a desktop, the computer also has to be on a network with a Mirror ([](jsc:mirror_and_packages)).

> [!DEFINE] Install medium
> The disc or stick a system is installed from. The installer is the program on it.

The installer runs in text. A band across the top holds the page's heading and the words "[ Help ]", which is only a label. It goes through its pages in order, and ENTER goes on from each one. {{table}} shows them.

Table: The pages of the Ubuntu installer

| Page | Heading on the page | What you do |
| --- | --- | --- |
| Disk | Guided storage configuration | Choose where the system goes with UP and DOWN, and press ENTER to take the choice. Press ENTER once more to go on. |
| Name | Profile setup | Type the computer's name, then press ENTER. |
| Desktop | Desktop environment | Choose a desktop or none, then press ENTER. |
| Copy | Installing system | Wait while the system is copied. The page shows each step. |
| Done | Installation complete | Take the install medium out, then press ENTER to reboot. |

```drawing jsc:installer 97 The Ubuntu installer's first page.
{"system":"jsc:ubuntu","page":"welcome","zoom":1.6}
```

```text
{"text": "The foot of the screen shows \"[ Done ]\" and \"[ Back ]\" on the pages before the copy, and \"[ Reboot Now ]\" on the copy and done pages. They are written there, not buttons, and no key goes back one page, so check each page before you press ENTER."}
```

## Where the system goes

The first page lists the ways to install:

- "Install alongside" and the name of a system that is on the disk already. The installer shrinks that system's partition and puts Ubuntu in the room it frees. LEFT and RIGHT change how much each one gets, 1 GB a press. Nothing of the other system is lost.
- "Use an entire disk", a line for each disk. It asks before it erases what the disk holds.
- "Custom storage layout". It puts Ubuntu in the largest free space of the disk, and leaves the partitions there as they are.

With two systems on the disk, a menu asks which one to start each time the computer comes on ([](jsc:two_systems_on_a_disk)).

## Step by step

1. Boot the computer from the install medium.
2. Choose where the system goes, and press ENTER to take it and once more to go on.
3. Type the computer's name on the Name page, then press ENTER.
4. On the Desktop page, choose a desktop or none, then press ENTER.
5. Wait until the copy is finished.
6. Take the install medium out, then press ENTER to reboot.

It worked when the computer starts from its own disk and stops at a prompt, or at the desktop you chose ([](jsc:first_boot)).

## If something goes wrong

> [!PROBLEM] The Desktop page says "No Mirror answers, so it comes up at its terminal."
> There is no desktop to choose, and the system starts at its prompt. Connect the computer to a network with a Mirror, then add a desktop after the first boot ([](jsc:install_a_desktop)).

> [!PROBLEM] The first page says "There is not room for Ubuntu here."
> The choice under the cursor has no room for it. Choose another disk, or an entire one.

> [!SEE] jsc:installing_linux_keys, jsc:first_boot
