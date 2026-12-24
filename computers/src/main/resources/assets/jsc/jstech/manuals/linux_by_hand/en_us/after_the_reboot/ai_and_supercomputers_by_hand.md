---
section: after_the_reboot
order: 333
---
# The Neural Manager, Slurry and passwd on a system built by hand

From the prompt of the system you built you can command the big machines of your network: the ones that run its AI, a supercomputer, a quantum computer. Each has a program you install first. With a Mirror that holds it, that is pacman -S and its name on Arch Linux, or emerge and its name on Gentoo: neuralmgr, slurry or quizkit. Without one, install it from its own disc ([](jsc:programs)). passwd comes with the system.

Type `neuralmgr` at the prompt and the Neural Manager takes the whole screen ([](jsc:neural_manager)): your network's models stand in a box, each with what it is built on, what it knows, its size and where it is loaded, over the trainings, the machines and the log. The arrows move through the models; [[F4]], [[F5]] and [[F6]] start a TRAIN, a SAMPLE or an INFER line for you to finish and send with [[Enter]]; [[F10]] gives the terminal back.

On a network with a supercomputer, Slurry takes its jobs from your prompt ([](jsc:slurry)): `sbatch` sends one, such as sbatch weather for a forecast, `squeue` lists the queue and `scancel` and the job's number call one off.

On a server, `passwd --admin` and a password set the password a Cluster Manager must give to manage it, and `passwd --admin` alone clears it ([](jsc:server_groups)); typed alone, passwd tells you whether the server has one.

```command
id: jsc:command/linux/neuralmgr
```

```command
id: jsc:command/linux/sbatch
```

```command
id: jsc:command/linux/squeue
```

```command
id: jsc:command/linux/scancel
```

```command
id: jsc:command/linux/passwd
```

## Quantum computers

On a computer of the Exa, once Quizkit is installed from the Mirrors, `quizkit backends` lists your network's quantum computers, `quizkit jobs` says what they are on, and `quizkit shor` and a wallet's address searches for its key ([](jsc:quizkit)).

```command
id: jsc:command/linux/quizkit
```

> [!SEE] jsc:neural_manager, jsc:slurry, jsc:server_groups
