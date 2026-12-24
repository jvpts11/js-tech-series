---
section: clusters
order: 69
icon: jsc:server_rack
---
# Courier, Beacon and Serviceward

These are three tools for looking after many machines. Courier sets them up alike from one file, Beacon watches them, and Serviceward keeps a service running when a server falls. Courier and Beacon run on Linux, from the Transition era; Serviceward runs on PK-UX, from the Legacy. Install each as any program ([](jsc:programs)).

## Courier

Courier runs a playbook you write over the machines of an inventory, on every one at once. Only the machine you run it from needs Courier.

First write both files on that machine, in any text editor. The inventory names machines of the network under groups, by their hostnames ([](jsc:addresses)):

```
[web]
web-1
web-2
```

The playbook says, play by play, which group it is for and what to do there. `hosts: all` means every machine of the inventory:

```
- name: web servers
  hosts: web
  tasks:
    - name: install the engine
      install: harborer
    - name: write the settings
      file: /etc/shop.conf
      content: port=80
      notify: restart the shop
  handlers:
    - name: restart the shop
```

Then type `courier-play site.yml -i machines`, with the names you gave the two files. Courier gathers each machine's facts, then does each task where it is still needed ({{table}}). Run it again, and a machine already as you want it is left alone.

Table: What a task can do

| Line of the task | What it does |
| --- | --- |
| `install:` | Installs the program of that name on a machine that lacks it. Its disc must be in a drive joined to that machine. |
| `file:` with `content:` | Writes a file whose words differ from those you give. |
| `notify:` | Names a handler, which the output counts once for each machine a task changed. |

It ends with a recap, a line for each machine ({{table}}).

Table: How a machine ends

| Result | What it means |
| --- | --- |
| ok | The machine already was as the playbook asks. |
| changed | A task changed something there. |
| unreachable | It is off, refuses other computers with `config remote off` ([](jsc:remote_access)), or has a firewall that closes port 22 ([](jsc:firewalls)). |
| failed | A task could not be done there, such as an install with no disc. |

> [!DEFINE] Courier Tower
> Courier's window: the last job, its machines and its output, the last twenty jobs, and a template run again.

## Beacon

Beacon draws the network on a dashboard, scraping it every fifteen seconds while the window is open. It needs no setting up: install it, open it, and every computer and server of the network is there.

It shows the machines that answer, the items stored, the power the computers draw, the three busiest machines' processors, the network's traffic, every machine as a square, the storage used, and the alerts firing. An alert is a machine that stopped, or a computer running hot, at 85 °C or more. The servers in racks are not counted in the power or the heat; their rack's own screen shows both ([](jsc:server_racks)).

## Serviceward

On PK-UX, Serviceward keeps a cluster's services running. Each service it looks after is a package, which runs on the first node, in the cluster's order, that answers and has the service installed. When that node falls, the next one takes it.

1. Install the same service on two servers or more of the network ([](jsc:network_services)).
2. On a PK-UX machine with Serviceward, type `cmapplyconf web pk-1 pk-2`: the cluster's name, then the hostnames of its nodes in the order you want, up to 16 nodes.
3. Type `cmmakepkg backup_service` to add a package. Write the service's full name, in small letters with underscores.
4. Type `cmviewcl`. Each package says up, running, and the node it is on.

`cmdeleteconf` forgets the cluster. The services stay installed.

> [!DEFINE] Serviceward Manager
> Serviceward's window: the cluster's nodes and packages, and where each package runs.

> [!DEFINE] OverView Network Node Manager
> Pakard's map of the network's nodes, each coloured by how it stands, with the alarms beside it.

## If something goes wrong

> [!PROBLEM] courier-play says a file could not be read.
> It looks for both files from the folder you are in. Go to their folder, or type their whole paths.

> [!PROBLEM] An install task ends in failed.
> The machine has no drive with that program's disc, or does not meet what the program asks. Put the disc in a drive joined to it, and run the playbook again.

> [!PROBLEM] cmviewcl shows a package down, halted.
> No node that answers has that service. Check the name you gave cmmakepkg, as `load_balancer`, and that the service is installed on the nodes.

> [!SEE] jsc:containers_and_helmsman, jsc:virtual_machines, jsc:network_services
