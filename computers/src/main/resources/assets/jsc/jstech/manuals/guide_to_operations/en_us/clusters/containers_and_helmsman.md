---
section: clusters
order: 68
icon: jsc:server_rack
---
# Containers and Helmsman

A container is a program packed with all it needs, which runs apart from the rest of the machine and still shares its system. You pay for no second system, as you would in a virtual machine ([](jsc:virtual_machines)). Harborer runs containers on one machine, and Helmsman keeps copies of them running over several.

> [!DEFINE] Harborer
> The engine that runs programs in containers on Linux, and its command.

> [!DEFINE] Image
> A program ready to run in a container, with all its files, named by its name and version. It comes from the network registry, or you build it.

## Harborer's containers

You need a computer or a server of the Transition or later, with a Linux system. Install the Harborer program on it, from its disc or from the network's Mirror ([](jsc:programs)), then at the prompt:

- `harborer run -d -m 1g -p 8080:80 --name shop webshop:2.1` pulls the image from the network registry and starts a container of it, held to 1 GB and publishing its port 80 on port 8080 of the machine.
- `harborer ps -a` lists the containers, `harborer stats --no-stream` their processors, memory and network, `harborer images` the images pulled, `harborer logs shop` a container's log.
- `harborer stop`, `start` and `rm` with a container's name change it. Stop it before you remove it.

It worked when the answer starts with "Started shop", and `harborer ps` lists it.

The registry has five images ({{table}}). Each keeps its processors and its memory busy, writes its own log, and answers a browser on the port you publish: webshop shows what the network has in stock, beacon which machines are up, and mirror the packages there are to install. None of them moves your items. To run a program of yours in a container, build an image of your own.

Table: The images of the registry

| Image | Its port | Memory it asks |
| --- | --- | --- |
| `webshop:2.1` | 80 | 180 MB |
| `itemindex:5` | none | 1,200 MB |
| `beacon:3.0` | 9090 | 240 MB |
| `mirror:1.4` | 8000 | 300 MB |
| `helmsman-agent:1.30` | 10250 | 120 MB |

A running container holds what its program holds, up to its limit. A program that asks more than its limit is stopped at once, with the code 137. Without -m, it gets what its image asks. The machine keeps 512 MB for itself, the engine takes 64 MB, and the containers share the rest.

Two running containers cannot publish the same port, and a machine keeps 32 containers at most. Containers stop when the machine starts again: start them with `harborer start`.

> [!DEFINE] Harborer Desktop
> Harborer in a window: the containers with their use, the images you have, the ones you built, and a Run button beside each image there is. Run there publishes the image's port by itself, on the same number when it is free.

## An image of your own

Any program or site you built with Sigma can run in a container ([](jsc:blazar_sites)). You say what goes in the image in a file called Harborfile, in the same folder as the program:

```text Harborfile
FROM sigma
COPY Shop .
EXPOSE 80
CMD Shop
```

Table: What a Harborfile says

| Line | What it does |
| --- | --- |
| `FROM sigma` | Starts from an empty container that runs Sigma programs. It is always the first line. Name another image of yours to start from its files. |
| `COPY Shop .` | Brings a file of the folder into the container. The dot is the folder the program runs in. A folder comes with all its files. |
| `WORKDIR /srv/shop` | Changes the folder the program runs in, which is /app when you do not say. |
| `EXPOSE 80` | Says which port the program listens on. |
| `CMD Shop` | The program to run, with its words after it. |

1. Build your program with sigma build, and put it in a folder with its Harborfile.
2. Type `harborer build -t shop:1.0 <folder>`. The image has the name and the version you gave after -t.
3. Type `harborer run -d -p 9090:80 --name shop shop:1.0` to start a container of it.
4. Open `http://<hostname>:9090` in a browser of the network.

It worked when the page of your program opens. If your program asks for more memory in a .config file, copy that file into the image too.

A program in a container has a disk of its own. The files it reads and writes are the container's, and they are gone when you remove it with `harborer rm`. Its ports are its own too: ten containers may all listen on port 80, each published on another port of the machine.

To run the image on another machine, `harborer push shop:1.0` puts it in a player's repository of the network's Mirror Server ([](jsc:mirror_servers)). On the other machine, `harborer run` brings it from there by itself, and `harborer pull shop:1.0` only brings it. `harborer rmi shop:1.0` takes the image off a machine.

## Helmsman's clusters

Helmsman keeps deployments running over a cluster of the network's machines. A deployment is an image and how many copies of it you want; Helmsman decides where each copy, a pod, goes, and moves it when a machine stops.

> [!DEFINE] Control plane
> The machine that keeps a Helmsman cluster: its nodes, its deployments and its events.

1. Install Helmsman on one Linux machine of the Transition or later. Only this one needs it.
2. There, type `helmsman init`. The machine becomes the control plane, and the first node.
3. Type `helmsman join <hostname>` for each other machine of the network you want as a node, up to 16 in all.
4. Type `helmsman create deployment shop --image=webshop:2.1 --replicas=3` to ask three copies. Helmsman spreads its pods over the nodes in turn.
5. Type `helmsman get pods -o wide`: each pod says Running, and the node it is on.

`get nodes` and `top nodes` show the nodes and their load, and `get deployments` the deployments. `scale deployment shop --replicas=5` changes the copies, and `delete deployment shop` ends it. `delete node <hostname>` lets a machine go; the control plane itself stays.

A node is ready while its machine answers. When one stops, its pods move to the next node that answers, and go back home when it is ready again. With no node left to answer, they wait.

> [!DEFINE] Helmsman Dashboard
> Helmsman's window: the deployments, the nodes with their load, and the events as they happened.

## If something goes wrong

> [!PROBLEM] A container stops at once with the code 137.
> Its program asks more memory than its limit: run it again with a bigger `-m`.

> [!PROBLEM] The answer says "Not enough memory".
> The other containers hold the machine's memory. Stop one, or put more memory in the machine ([](jsc:memory)).

> [!PROBLEM] The answer says a port is already allocated.
> Another running container, or a program of the machine, has it. Give this one another, as `-p 8081:80`.

> [!PROBLEM] The build says "CMD names Shop, which no COPY brought into the image".
> The program is not in the image. Add a COPY line with its name, before the CMD.

> [!PROBLEM] The browser says the connection was refused.
> The container runs with no port published, or its program ended. Look at `harborer ps -a`, then at `harborer logs` with its name.

> [!PROBLEM] The push says that no Mirror Server keeps a player's repository.
> Make one on the Mirror Server, with New repository ([](jsc:mirror_servers)).

> [!PROBLEM] helmsman says the connection was refused.
> This machine is no control plane yet: run `helmsman init` on it first.

> [!PROBLEM] helmsman join finds no such machine.
> Type the hostname as the network has it, and see that the machine is on this network and has a system ([](jsc:addresses)).

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon, jsc:websites
