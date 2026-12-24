---
section: sharing_packages
order: 493
---
# What a package says about itself

A package is one program packed up for somebody else: with it, any computer of the network installs your program by name, as it installs any other. It holds the program's files and a short description of them, called the manifest. This page is about the manifest. Next you build the package ([](jsc:sigma_build_package)), and publish it to [the Mirror](jsc:mirror), the package service of the network ([](jsc:sigma_publish_mirror)).

You pack at the prompt with sgpack, which comes with the Sigma Runtime ([](jsc:sigma_installing)), or let Virtual Studio do it: Package, in its Build menu, builds the startup project and packs what it made ([](jsc:virtual_studio)).

The manifest is a plain text file named package.cpk, in your project's folder. It has one thing on each line: a key, a colon, then the value, such as name: shop. You can write one by hand, and the game reads it the same way whoever wrote it. It reads the keys without regard to capitals. It skips a line with no colon, and any line that starts with a hash sign (#).

A whole manifest looks like this:

```conf package.cpk
name: shop
version: 1.0.0
house: Alex
entry: shop.asm
icon: box
ram: 1
about: Lists what the network sells
file: shop.asm
file: prices.csv
```

A key the game does not know is passed over, not refused. So a manifest written for a later version is still read here, without the newer ideas. The ram line is only recorded: the game does not refuse a package on a small computer.

{{table}} shows the keys of a manifest.

Table: Keys of a manifest

| Key | What it holds |
| --- | --- |
| `name` | The package's name: lower case letters, digits and dashes, at most 32 characters. |
| `version` | Three numbers with dots between them, such as 1.0.0. Each number has 1 to 4 digits. |
| `house` | Who made it: your name, or your software house's. The Mirror lists it beside the package, and a players' repository goes by it to say who may publish. |
| `entry` | The program the package runs: a listing that ends in .asm, or what a project's build made, such as bin/Release/shop.exe. It must also be named on a file line. |
| `icon` | One of the eight icons below. Without this line the icon is gear. |
| `ram` | The memory the package asks for, in megabytes: a whole number of at least 1. |
| `about` | An optional line about the package. The Mirror shows it in place of the name and version. |
| `kind` | What the package is: program when you leave the line out. The builds of a system, a desktop and a phone app write system, desktop or app for you. |
| `file` | One line for each file the package carries, with its path inside the package. |

The icon is one of eight pictures the game already has: gear, chart, box, bell, wrench, flask, eye and clock. A package cannot bring its own artwork.

## Starting a manifest with sgpack init

In the folder you work in, type sgpack init and a name. The game makes the name lower case. If you type no name, the package is called program. The command writes package.cpk into that folder.

1. Type sgpack init shop and press [[Enter]].
2. Edit package.cpk and change the lines you need: your name on the house line, and a file line for each file your program reads.

Table: What sgpack init writes

| Key | Value written |
| --- | --- |
| `name` | The name you typed, in lower case, or program. |
| `version` | `1.0.0` |
| `house` | The computer's name, or unsigned when it has none. |
| `entry` | The program you named after the name, or else the name with .asm added, such as shop.asm. |
| `icon` | `gear` |
| `ram` | `1` |
| `file` | The entry file, as the only file. |

After the name you can name the program to run, such as sgpack init shop bin\\Release\\shop.exe. A program built into an .exe or an .app is the better choice: it runs on a computer with no Sigma Runtime, and a listing does not install without it.

The command refuses to write over a manifest that is already there. It answers "package.cpk is already here; edit it, or delete it to start over". Given a program to run, it keeps the manifest and puts that program in place of the one it named.

> [!DEFINE] Package
> One program packed into a single text file, with its manifest and every file it carries.

> [!DEFINE] Manifest
> The package.cpk text file that describes a package: its name, version, entry and files.

> [!DEFINE] Listing
> The compiled .asm file that the compiler writes from a source file.

## If something goes wrong

> [!PROBLEM] The prompt does not know sgpack.
> The Sigma Runtime is not installed on this computer. Install it first ([](jsc:sigma_installing)).

> [!PROBLEM] The build says package.cpk: name: must be lowercase letters, digits or dashes; got "My Shop".
> Write the name in lower case, with only letters, digits and dashes, such as my-shop.

> [!PROBLEM] The build says package.cpk: version: must look like 1.0.0; got "1.0".
> Write three numbers with dots, such as 1.0.0.

> [!PROBLEM] The build says package.cpk: entry: name the listing the package runs.
> Write the file name of the listing on the entry line, such as shop.asm.

> [!PROBLEM] The build says package.cpk: entry: must be a compiled listing; got "shop.sgs".
> Compile the source with the compiler ([](jsc:sigma_compile)), then name the .asm file it writes, or build the project and name the program in its bin folder.

> [!PROBLEM] The build says package.cpk: files: must include the entry, "shop.asm".
> Add a file line with the same name as the entry.

> [!PROBLEM] The build says package.cpk: icon: must be one of gear, chart, box, bell, wrench, flask, eye, clock; got "star".
> Pick one of the eight icons: gear, chart, box, bell, wrench, flask, eye or clock.

> [!PROBLEM] The build says package.cpk: ram: a package needs at least a megabyte to run in.
> Write 1 or a larger whole number on the ram line.

> [!PROBLEM] The build says package.cpk: files: a package with no files in it is not a package.
> Add a file line for each file the package carries.

> [!SEE] jsc:sigma_build_package, jsc:sigma_sharing_errors
