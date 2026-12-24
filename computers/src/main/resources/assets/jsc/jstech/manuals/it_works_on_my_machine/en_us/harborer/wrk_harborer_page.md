---
section: wrk_harborer_parts
order: 757
---
# The box

A virtual machine is a whole computer brought along so that one program feels at home. Somebody looked at that one day and asked whether the program could come alone, with its slippers.

That is a container, and Harborer is what runs them. You need Linux, from the Transition era on. Install the program `harborer` from your Mirror or from its disc ([](jsc:programs)), and type:

```text
harborer run -d --name shop -p 8080:80 -m 1g webshop:2.1
harborer ps
```

Read the first line in pieces, since you will be typing it until you retire:

Table: The parts of a harborer run

| Part | What it says |
| --- | --- |
| `-d` | Run it in the background, and give me my prompt back. |
| `--name shop` | Call it shop. Without this it gets a name of its own choosing. |
| `-p 8080:80` | Its port 80 is this machine's port 8080. Outside first, inside second, as everybody gets wrong once. |
| `-m 1g` | It may hold 1 GB, and not a byte more. |
| `webshop:2.1` | What to run, and which version of it. |

It worked if the answer starts with "Started shop", and `harborer ps` lists it. If you like buttons, Harborer Desktop shows the same things in a window.

> [!DEFINE] Image
> What a container is started from: the program, packed and labelled, waiting on the network's registry.

> [!PROBLEM] The prompt does not know the word harborer.
> It is not installed on this machine, or this machine is not running Linux. It works on yours, no doubt.

> [!PROBLEM] The answer says a port is already allocated.
> Another container has it. Change the number before the colon: `-p 8081:80`.

> [!SEE] jsc:containers_and_helmsman, jsc:programs
