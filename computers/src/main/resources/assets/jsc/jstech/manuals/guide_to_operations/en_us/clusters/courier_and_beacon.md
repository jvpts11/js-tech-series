---
section: clusters
order: 69
icon: jsc:server_rack
---
# Courier, Beacon and Serviceward

## Courier

Courier runs a playbook you write over the machines of an inventory, on every one at once. Both are files on the machine that runs it. The inventory names machines of the network under groups:

```
[web]
web-1
web-2
```

The playbook says, play by play, which group it is for and what to do there:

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

`courier-play site.yml -i machines` gathers each machine's facts, then does each task where it is still needed: it installs a program a machine lacks, through that machine's own installer, and writes a file whose words differ. A handler runs once on each machine a task changed. Each machine ends ok, changed, unreachable (its machine did not answer) or failed.

> [!DEFINE] Courier Tower
> Courier's window: the last job, its machines and its output, the last twenty jobs, and a template run again.

## Beacon

Beacon draws the network on a dashboard, scraping it every fifteen seconds while the window is open: the machines that answer, the items stored, the power the machines draw, the three busiest machines' processors, the network's traffic, every machine as a square, the storage used, and the alerts firing, a machine that stopped or one running hot.

## Serviceward

On PK-UX, Serviceward keeps a cluster's packages running. `cmapplyconf <cluster> <node> <node>` names the cluster and its nodes, `cmmakepkg <service>` adds a package, `cmviewcl` shows how they stand. A package runs on the first node, in the cluster's order, that answers and has its service installed; when that node falls, the next one takes it.

> [!DEFINE] Serviceward Manager
> Serviceward's window: the cluster's nodes and packages, and where each package runs.

> [!DEFINE] OverView Network Node Manager
> Pakard's map of the network's nodes, each coloured by how it stands, with the alarms beside it.

> [!SEE] jsc:containers_and_helmsman, jsc:virtual_machines
