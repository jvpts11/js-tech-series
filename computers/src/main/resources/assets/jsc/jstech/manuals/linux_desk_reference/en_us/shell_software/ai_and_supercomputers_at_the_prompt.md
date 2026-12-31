---
section: shell_software
order: 262
---
# The Neural Manager, Slurry and passwd at the prompt

Three kinds of big machine can be worked from a terminal: the ones that run your network's artificial intelligence, a supercomputer, and a quantum computer. Each has a program you install first, by its name from the Mirror or from its disc ([](jsc:software_commands)). The last command here, passwd, is for a server you share with others, and comes with the system.

## The Neural Manager

Type `neuralmgr` at the prompt and the Neural Manager takes the whole screen ([](jsc:neural_manager)): your network's models stand in a box, each with what it is built on, what it knows, its size and where it is loaded, over the trainings, the machines and the log. The arrows move through the models; [[F4]], [[F5]] and [[F6]] start a TRAIN, a SAMPLE or an INFER line for you to finish and send with [[Enter]]; [[F10]] gives the terminal back.

```command
id: jsc:command/linux/neuralmgr
```

## A supercomputer's jobs

On a network with a supercomputer, Slurry takes its jobs from your prompt ([](jsc:slurry)). It needs Linux and the package slurry on the computer you type at. `sbatch` sends one, as sbatch weather does for a forecast, `squeue` lists the queue, and `scancel` and the job's number call one off.

```command
id: jsc:command/linux/sbatch
```

```command
id: jsc:command/linux/squeue
```

```command
id: jsc:command/linux/scancel
```

## A server's password

On a server, `passwd --admin` and a password set the password a Cluster Manager must give to manage it, and `passwd --admin` alone clears it ([](jsc:server_groups)). Typed alone, passwd tells you whether the server has one. Without a password, anyone on the network may manage the server.

```command
id: jsc:command/linux/passwd
```

## Quantum computers

On a computer of the Exa, once Quizkit is installed, `quizkit backends` lists your network's quantum computers, `quizkit jobs` says what they are on, and `quizkit shor` and a wallet's address searches for its key ([](jsc:quizkit)).

```command
id: jsc:command/linux/quizkit
```

## If something goes wrong

> [!PROBLEM] The shell does not find one of these commands.
> Its program is not installed here, or it does not run on this computer: sbatch and its kin need Linux, and quizkit a computer of the Exa.

> [!PROBLEM] sbatch says "Batch job submission failed".
> The rest of the line says why: how many servers the work needs and how many the supercomputer has, or a model or a dataset that is not there. Turn more servers on or ask for less, and look at the queue with squeue.

> [!PROBLEM] passwd says only a server has an admin password to set.
> You typed it at a computer that is no server. Open the server's own prompt first, with ssh ([](jsc:remote_access)).

> [!SEE] jsc:neural_manager, jsc:slurry, jsc:server_groups
