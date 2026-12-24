---
section: freebsd_software
order: 339
---
# The Neural Manager and passwd on the BSDs and UNIX

The Neural Manager trains and runs your network's artificial-intelligence models ([](jsc:neural_manager)). Type `neuralmgr` at the prompt, once it is installed, and it takes the whole screen: the models stand in a box, each with what it is built on, what it knows, its size and where it is loaded, over the trainings, the machines and the log. The arrows move through the models; [[F4]], [[F5]] and [[F6]] start a TRAIN, a SAMPLE or an INFER line for you to finish and send with [[Enter]]; [[F10]] gives the terminal back.

On a server, `passwd --admin` and a password set the password a Cluster Manager must give to manage it, and `passwd --admin` alone clears it ([](jsc:server_groups)); typed alone, passwd tells you which the server has.

```command
id: jsc:command/freebsd/neuralmgr
```

```command
id: jsc:command/freebsd/passwd
```

## Quantum computers

On a computer of the Exa, once Quizkit is installed from the Mirrors, `quizkit backends` lists your network's quantum computers, `quizkit jobs` says what they are on, and `quizkit shor` and a wallet's address searches for its key ([](jsc:quizkit)).

```command
id: jsc:command/freebsd/quizkit
```

> [!SEE] jsc:neural_manager, jsc:server_groups
