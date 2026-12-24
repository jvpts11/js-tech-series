---
section: cluster_tools
order: 156
icon: jsc:cluster_management_computer
---
# The cluster command

The cluster command runs your supercomputers and datacenters from the prompt: it lists them, switches their nodes, and installs on all of them. It does the same work as the Cluster Manager, for when you prefer the prompt or your system has no desktop. Type cluster and one of the words below at the prompt of a system on a Cluster Management Computer ([](jsc:cluster_management_computers)). There is nothing to install.

For example, to bring a supercomputer up from nothing, type:

1. cluster list, to see the name of each cluster, such as SC-1.
2. cluster power SC-1 on, to switch on all of its nodes.
3. cluster install SC-1 system, with the system's disc in a linked drive.
4. cluster status, until it says how the job ended.

> [!DEFINE] R:U
> The address of one node: its rack number in the cluster's order, counted from 1, then its unit row, counted from 1. R2:U5 is unit row 5 of the second rack.

The command needs a Cluster Interface Card in the computer. Without one, the answer is "no cluster interface card installed". The usage line reads: list | nodes <name> | power <name> [R:U] on|off | install <name> system|program | status | cancel.

{{table}} shows the subcommands.

Table: The subcommands

| Command | What it does |
| --- | --- |
| `list` | Lists the supercomputers and datacenter sections the card reaches; ls or no word at all does the same. |
| `nodes <name>` | Lists the nodes of one cluster, with their rack, unit, system and power. |
| `power <name> on\|off` | Switches every node of the cluster on or off, without installing anything. |
| `power <name> R:U on\|off` | Switches one node on or off. |
| `install <name> system\|program` | Starts a bulk install of a system or a program on the cluster ([](jsc:cluster_installs)). |
| `status` | Shows the install running now, or the last one. |
| `cancel` | Stops the running install once the nodes now being written are done. |

Names are matched without regard to capitals. A name with spaces in it goes between double quotes, such as cluster nodes "Router · NORTH". The install command answers with the job it started, how many nodes it writes at once, and a reminder to follow it with cluster status. The status line lists the job, then how many nodes are done, writing, queued and skipped.

Table: The list columns

| Column | What it shows |
| --- | --- |
| `KIND` | Supercomputer or datacenter. |
| `NAME` | The name the Cluster Manager shows for the cluster. |
| `STATE` | Online or offline for a supercomputer; online or empty for a section. |
| `LOAD` | The crafts in use of the supercomputer's parallel crafts, or the number of servers for a section. |

A cluster the card cannot reach ends its row with "(out of this card's reach)".

Table: The nodes columns

| Column | What it shows |
| --- | --- |
| `RACK` | The rack's number, counted from 1 in the cluster's order. |
| `U` | The unit row, counted from 1. |
| `NODE` | The node's name. |
| `SYSTEM` | The system on the node, or none. |
| `POWER` | on or off. |

## If something goes wrong

> [!PROBLEM] It says "this command only exists on a Cluster Management Computer".
> Run it on a Cluster Management Computer, not on another computer.

> [!PROBLEM] It says "no cluster interface card installed".
> Install a Cluster Interface Card in the computer.

> [!PROBLEM] It says "no cluster named" followed by the name you typed.
> Use a name from the list that the command shows.

> [!PROBLEM] It says "no node at" followed by an address.
> Check the R:U address in the nodes listing.

> [!PROBLEM] It shows the usage for power.
> Add the R:U address, then on or off.

> [!PROBLEM] It says "no clusters reached on this network".
> The computer finds no supercomputer and no datacenter section on its network. Check its data cable, and that the racks stand behind a Server Router or on a supercomputer's fabric ([](jsc:cluster_management_computers)).

> [!PROBLEM] It says "already on" or "already off".
> The node is already in that state, or the card does not reach it.

> [!PROBLEM] It says "no job running".
> Start a job with install first, or read status again after it starts.

> [!SEE] jsc:cluster_manager, jsc:cluster_installs
