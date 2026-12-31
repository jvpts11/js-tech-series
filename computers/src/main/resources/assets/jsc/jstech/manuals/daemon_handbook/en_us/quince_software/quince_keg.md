---
section: quince_software
order: 361
---
# keg, at the Terminal

With keg you install programs from the network's Mirror at the Terminal of Quince OS X, its Server and quinceOS. It does in words what the Quince Store does in a window ([](jsc:quince_programs)). It came with the Standard era: on a computer of an older era, the Terminal has no keg command, and programs come from media.

Your network needs a Mirror with Quince's programs in it, the repository quince ([](jsc:mirror)). keg calls a program a formula.

1. Open the Terminal, and type keg search and a word from the program's name.
2. Type keg install and the name you found.
3. Wait for it to finish. It worked when keg list shows the program.

keg uninstall removes a program, keg outdated lists those with a newer version, and keg upgrade brings them all up to date.

> [!DEFINE] keg
> Quince's package manager, which installs the Mirror's programs at the Terminal.

```command
id: jsc:command/quince/keg
```

## If something goes wrong

> [!PROBLEM] zsh: command not found: keg
> The computer is older than the Standard era. Install the program from its medium ([](jsc:programs)).

> [!PROBLEM] could not resolve mirror://
> The computer is not on a network with a Mirror that is on. Connect it to one.

> [!SEE] jsc:quince_programs, jsc:mirror
