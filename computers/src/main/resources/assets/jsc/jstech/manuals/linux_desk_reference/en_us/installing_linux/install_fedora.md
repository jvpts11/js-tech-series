---
section: installing_linux
order: 288
---
# Installing Fedora

Fedora has its own installer, titled "Fedora installer". It does not go page by page. It shows a hub: a list of every question, each with the answer it has so far. A question marked [x] is answered, and one marked [!] is still wanted. You open the ones you want to change, and return to the hub after each.

You start it from the install medium, as you do for Ubuntu ([](jsc:install_ubuntu)). You need a Legacy computer or newer, and a disk with 8,192 MB of room. Fedora also has a build for the Itanic processor.

Open a question with its digit, or move the cursor with UP and DOWN and press ENTER. When the hub lists nothing as wanted, press B to begin the installation. The hub's foot says so: "A letter begins the installation once nothing is still wanted."

Table: The questions of the Fedora installer

| Page | Heading on the page | What you do |
| --- | --- | --- |
| Hub | Installation | Lists every question. Open one, answer it, and come back. |
| Disk | Installation Destination | Choose the disk, then press ENTER. |
| Desktop | Software selection | Choose a desktop or none, then press ENTER. |
| Name | Host name | Type the computer's name, then press ENTER. |
| Copy | Progress | Wait for the steps, from the environment to the host name. |
| Done | Complete! | Take the install medium out, then press ENTER to reboot. |

The installer fills in what it can: the first disk with room for the system, and the name the computer already has. So the hub may have nothing left to ask, and then the one thing to look at is the desktop. They come on the disc, so you can take one with no network.

The hint at the foot of the hub reads "Please make a selection from the above ['b' to begin installation, 'q' to quit, 'r' to refresh]:". Q quits, as F3 does, before anything is written to a disk. R has nothing to do, because the page is always up to date. On the disk and desktop pages, C goes back to the hub, as ENTER does.

```drawing jsc:installer 97 Fedora's Installation Destination, at the terminal.
{"system":"jsc:fedora","page":"disk","zoom":2}
```

1. Boot the computer from the Fedora install medium.
2. Press 1 to open the first question, choose the disk, and press ENTER.
3. Press 2 for the desktop and 3 for the name, and answer them the same way.
4. Press B to begin the installation.
5. When it says Complete!, take the install medium out and press ENTER.

It worked when the computer starts from its own disk ([](jsc:first_boot)).

## If something goes wrong

> [!PROBLEM] B does nothing.
> A question is still marked [!]. Open it with its digit, answer it, and then press B.

> [!PROBLEM] The Software selection page has no desktop on it.
> The computer is older than every desktop, or the installer came over the network, from a Mirror that holds none. Install from the disc, or add one after the first boot with dnf install gnome ([](jsc:dnf)).

> [!PROBLEM] Q does not quit.
> The copy has begun, and it cannot be left half done. Wait for it to finish.

> [!SEE] jsc:installing_linux_keys, jsc:dnf
