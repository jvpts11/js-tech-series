---
section: clusters
order: 68
icon: jsc:server_rack
---
# Containers and Helmsman

## Harborer's containers

Harborer runs programs from images in containers on Linux, from the Transition era. A container shares the machine's own system, so you pay for no second system. Install the Harborer program, then at the prompt:

- `harborer run -d -m 1g -p 8080:80 --name shop webshop:2.1` pulls the image from the network registry and starts a container of it, held to 1 GB and publishing its port 80 on port 8080 of the machine.
- `harborer ps -a` lists the containers, `harborer stats --no-stream` their processors, memory and network, `harborer images` the images pulled, `harborer logs shop` a container's log.
- `harborer stop`, `start` and `rm` change a container.

A running container holds what its program holds, up to its limit. A program that asks more than its limit is stopped at once, with the code 137. Two running containers cannot publish the same port. Containers stop when the machine starts again.

> [!DEFINE] Harborer
> The engine that runs programs in containers on Linux, and its command.

> [!DEFINE] Harborer Desktop
> Harborer in a window: the containers with their use, the images pulled, and a new container of any image on the registry.

> [!DEFINE] Image
> A program ready to run in a container, pulled from the network registry by its name and version.

## Helmsman's clusters

Helmsman keeps deployments running over a cluster of the network's machines. Install it on each machine; on one of them, `helmsman init` makes it the control plane, and `helmsman join <machine>` takes in each other machine as a node.

`helmsman create deployment shop --image=webshop:2.1 --replicas=3` asks three copies; Helmsman spreads its pods over the nodes in turn. `helmsman get nodes`, `get pods -o wide` and `top nodes` show the cluster, `scale deployment shop --replicas=5` changes the copies, `delete deployment shop` ends it.

A node is ready while its machine answers. When one stops, its pods move to the next node that answers, and go back home when it is ready again.

> [!DEFINE] Helmsman Dashboard
> Helmsman's window: the deployments, the nodes with their load, and the events as they happened.

## If something goes wrong

> [!PROBLEM] A container stops at once with the code 137.
> Its program asks more memory than its limit: run it again with a bigger `-m`.

> [!PROBLEM] helmsman says the connection was refused.
> This machine is no control plane yet: run `helmsman init` on it first.

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon
