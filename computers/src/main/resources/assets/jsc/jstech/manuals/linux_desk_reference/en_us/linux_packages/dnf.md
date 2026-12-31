---
section: linux_packages
order: 292
---
# dnf, verb by verb

dnf is the package manager of Fedora: the command that installs, removes and updates programs by their names. It works the way apt does: you type dnf, a verb, then the name of what it works on, and it fetches from the network's Mirror ([](jsc:mirror_and_packages)). On Ubuntu and Debian the word is not a command, and the shell answers "command not found: dnf".

The verbs are the same as apt's, with one difference. On dnf, update is the upgrade: it brings installed packages up to date. Upgrade does the same job, so either word works.

Table: The dnf verbs

| Command | What it does |
| --- | --- |
| `dnf install <package>` | Installs the program from the Mirror. |
| `dnf remove <package>` | Removes it. purge and erase do the same. |
| `dnf search [term]` | Lists the matching packages. |
| `dnf list` | Lists the installed packages. |
| `dnf update` | Brings the installed packages up to date. |
| `dnf upgrade` | Brings the installed packages up to date, as dnf update does; full-upgrade and dist-upgrade are the same. |
| `dnf check-update` | Lists the installed packages the Mirror has a newer version of, each with the new version. It installs nothing. |

```command
id: jsc:command/linux/dnf
```

To install a program, type dnf search and a word of its name, find the command name in the first column, and type dnf install and that name. The program is ready when the last line says Complete!

An install on Fedora prints its own lines, in this order ({{table}}).

```table
{"caption": "What dnf prints for an install", "heads": ["Line", "What it means"], "rows": [[{"literal": "Last metadata expiration check: <time> ago."}, {"words": "When the package lists were last read."}], [{"literal": "Dependencies resolved."}, {"words": "The packages the program needs are worked out."}], [{"literal": "Installing:  <package>  x86_64  <version>  mirror  <MB> MB"}, {"words": "The program, its version and its size."}], [{"literal": "Downloading Packages:"}, {"words": "The download from the Mirror starts, with a line for its speed and progress."}], [{"literal": "Running transaction"}, {"words": "The program is written to the computer."}], [{"literal": "Installed:"}, {"words": "Followed by the name of the installed program."}], [{"literal": "Complete!"}, {"words": "The install has finished."}]]}
```

```text
{"text": "A remove prints \"Removing:  <package>\" in place of the install lines. Every refusal says what apt's says ([](jsc:apt)), and begins with \"Error: \"."}
```

## If something goes wrong

> [!PROBLEM] bash: dnf: command not found
> This is not Fedora. Ubuntu, Debian, Linux Mint and ChromoOS use apt. Type apt in its place ([](jsc:apt)).

> [!PROBLEM] Error: could not resolve mirror:// - connect this computer to a network with a Mirror
> The computer is not on a network with a Mirror that is on. Connect it, as [](jsc:mirror_and_packages) explains.

> [!PROBLEM] Error: unable to locate package <name>
> The name is wrong, or the Mirror does not hold the program yet. Find the right name with dnf search. If it is not listed, take the disc it comes on to the Mirror.

> [!PROBLEM] <name> is already the newest version
> Nothing to do. dnf update brings every installed package up to date.

> [!SEE] jsc:apt, jsc:mirror_and_packages
