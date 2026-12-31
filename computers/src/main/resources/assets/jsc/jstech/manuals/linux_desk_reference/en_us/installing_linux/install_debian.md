---
section: installing_linux
order: 287
---
# Installing Debian

Debian has its own installer, a grey window with a tab on its top edge that carries the page's heading. You start it from the install medium, as you do for Ubuntu ([](jsc:install_ubuntu)). You need a Legacy computer or newer, and a disk with 4,096 MB of room. Debian also has a build for the Itanic processor.

The line at the bottom shows the keys to use. Read that line with care: some of the keys it names do nothing here.

The installer goes through its pages in order, and ENTER goes on from each page. {{table}} shows them.

Table: The pages of the Debian installer

| Page | Heading on the page | What you do |
| --- | --- | --- |
| Disk | Partition disks | Choose the disk, then press ENTER. |
| Name | Configure the network | Type the computer's name, then press ENTER. |
| Desktop | Software selection | Choose a desktop or none, then press ENTER. |
| Copy | Installing the base system | Wait for the steps: unpacking, the boot entry and the host name. |
| Done | Finish the installation | Take the install medium out, then press ENTER to reboot. |

The disk page lists each disk with its partitions under it, and says below them what the installer is about to do. An empty disk it takes whole. On a disk with something on it, it uses the free space, and leaves the rest as it is. To take that disk whole instead, press E, which erases it ([](jsc:installing_linux_keys)).

The name page has the heading "Configure the network", which is the installer's own text. The field on that page is the computer's name, and the name becomes the host name.

The software page lists the desktops on the disc, so it asks for no network. "None, the terminal only" is among them.

The line at the bottom reads "<Tab> moves; <Space> selects; <Enter> activates buttons". On Debian, Tab and Space do nothing. Use UP and DOWN to move, and ENTER to choose.

```drawing jsc:installer 97 The Debian installer's partitioning page.
{"system":"jsc:debian","page":"disk","zoom":1.2,"zoom_x":50,"zoom_y":30}
```

1. Boot the computer from the install medium.
2. Choose the disk, then press ENTER.
3. Type the computer's name, then press ENTER.
4. Choose a desktop or none, then press ENTER.
5. Wait until the copy is finished.
6. Take the install medium out, then press ENTER to reboot.

It worked when the computer starts from its own disk ([](jsc:first_boot)).

## If something goes wrong

> [!PROBLEM] The software page has no desktop on it.
> The computer is older than every desktop, or the installer came over the network, from a Mirror that holds none. Install from the disc, or add one after the first boot with apt install gnome ([](jsc:apt)).

> [!PROBLEM] The disk page says "There is not room for Debian here."
> The disk has less than 4,096 MB free. Choose another disk, or press E to erase this one.

> [!PROBLEM] The line at the bottom says "<Tab> moves", but Tab does nothing.
> Use UP and DOWN to move between the choices, and ENTER to choose.

> [!SEE] jsc:installing_linux_keys, jsc:first_boot
