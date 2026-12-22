---
section: sharing_packages
order: 495
---
# Publishing a package to the Mirror

Publishing puts a built package on [the Mirror](jsc:mirror), the network's package service: it goes into a players' repository on one of its Mirror Servers ([](jsc:mirror_servers)). Once it is there, any computer on the network can install it by name.

A players' repository says who may publish to it, and your package goes into the first one of the network that lets you. If the network has none, make one on the mirror: type mirror new and a name. The Mirror serves your package while the computer it is on is running.

Table: The sgpack verbs

| Verb | What it does |
| --- | --- |
| `init [name]` | Writes a package.cpk to fill in. |
| `build` | Makes the package the manifest describes. |
| `publish [file]` | Puts it on the network's Mirror. |
| `unpublish <name>` | Takes it back off the Mirror. |

## Publishing a built package

1. Build the package, so that its .cpk file is in the folder.
2. Type sgpack publish and press [[Enter]]. The command publishes the package the manifest describes.
3. To publish another file, type sgpack publish and its file name, such as mypkg-1.0.0.cpk.

A successful publish answers published mypkg 1.0.0 in web01/ppa/alex, with the name, the version, the mirror and the repository. Publishing a name that is already there answers replaced mypkg 1.0.0 in web01/ppa/alex, and the new copy takes the old one's place in a single step.

The Mirror keeps the whole text of each package, on the disk of its computer. A successful publish also earns the achievement Ship It ([](jsc:achievements_sigma)), which asks you to pack a program with sgpack and publish it to the Mirror.

Publish checks the package before it sends it. It names only the first problem it finds, so fix that line and publish again.

## If something goes wrong

> [!PROBLEM] Publish says could not resolve mirror:// - connect this computer to a network with a Mirror.
> Connect this computer to a network with a Mirror, and switch on the computer it runs on ([](jsc:mirror)).

> [!PROBLEM] Publish says mypkg-1.0.0.cpk: this is not a package (build one with 'sgpack build').
> Run sgpack build first, then publish the .cpk file it makes.

> [!PROBLEM] Publish says no Mirror Server of this network keeps a player's repository you may publish to.
> Type mirror new and a name on the mirror, or ask whoever made its repositories to let you publish ([](jsc:mirror_servers)).

> [!PROBLEM] Publish says name the package to publish, or run this beside a package.cpk.
> Name the file, such as sgpack publish mypkg-1.0.0.cpk, or run the command in the folder that holds the manifest.

> [!SEE] jsc:sigma_unpublish, jsc:sigma_sharing_errors, jsc:mainframe_services
