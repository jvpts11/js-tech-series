---
section: pk_ux_section
order: 380
---
# The PK-UX editions and Integrity VM

PK-UX runs on an Itanic processor alone. You install it from its disc, or over the network from an Ignis-UX server; its workstations start in CDE, in Pakard's colours.

> [!DEFINE] PK-UX 11i v1.5
> The first PK-UX for the Itanic, of the Legacy era.

> [!DEFINE] PK-UX 11i v2
> The second PK-UX of the Legacy era.

> [!DEFINE] PK-UX 11i v3
> The PK-UX of the Transition era.

Integrity VM splits an Itanic server into virtual machines ([](jsc:virtual_machines)). hpvmstatus lists the guests and what the host keeps; hpvmcreate makes a guest, hpvmstart and hpvmstop start and stop it, hpvmmodify gives it other cores or memory, hpvmremove takes it away, and hpvmconsole opens its console.

```command
id: jsc:command/pk_ux/hpvmstatus
```

```command
id: jsc:command/pk_ux/hpvmcreate
```

```command
id: jsc:command/pk_ux/hpvmstart
```

```command
id: jsc:command/pk_ux/hpvmstop
```

```command
id: jsc:command/pk_ux/hpvmmodify
```

```command
id: jsc:command/pk_ux/hpvmremove
```

```command
id: jsc:command/pk_ux/hpvmconsole
```
