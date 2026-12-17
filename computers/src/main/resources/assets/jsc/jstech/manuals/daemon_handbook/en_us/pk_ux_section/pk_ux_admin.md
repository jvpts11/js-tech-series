---
section: pk_ux_section
order: 381
---
# Depots, packages and clusters on PK-UX

Ignis-UX installs PK-UX over the network. make_depots makes this machine an install server, add_new_client names a machine to install, and remove_client forgets one.

```command
id: jsc:command/pk_ux/make_depots
```

```command
id: jsc:command/pk_ux/add_new_client
```

```command
id: jsc:command/pk_ux/remove_client
```

You add programs as Software Distributor packages: swinstall installs one from the network's depot, swremove removes it, and swlist lists what is installed.

```command
id: jsc:command/pk_ux/swinstall
```

```command
id: jsc:command/pk_ux/swremove
```

```command
id: jsc:command/pk_ux/swlist
```

glance shows how busy the processors, the disk and the memory are, then every process. Serviceward keeps a cluster's packages running ([](jsc:courier_and_beacon)): cmapplyconf names the cluster and its nodes, cmmakepkg adds a package, cmviewcl shows how they stand, and cmdeleteconf takes the cluster apart.

```command
id: jsc:command/pk_ux/glance
```

```command
id: jsc:command/pk_ux/cmapplyconf
```

```command
id: jsc:command/pk_ux/cmmakepkg
```

```command
id: jsc:command/pk_ux/cmviewcl
```

```command
id: jsc:command/pk_ux/cmdeleteconf
```
