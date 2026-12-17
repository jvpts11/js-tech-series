---
section: pk_ux_section
order: 380
---
# As edições do PK-UX e o Integrity VM

O PK-UX só roda num processador Itanic. Você o instala a partir do seu disco, ou pela rede a partir de um servidor Ignis-UX; as suas estações de trabalho começam no CDE, nas cores da Pakard.

> [!DEFINE] PK-UX 11i v1.5
> O primeiro PK-UX para o Itanic, da era Legacy.

> [!DEFINE] PK-UX 11i v2
> O segundo PK-UX da era Legacy.

> [!DEFINE] PK-UX 11i v3
> O PK-UX da era Transition.

O Integrity VM divide um servidor Itanic em máquinas virtuais ([](jsc:virtual_machines)). O hpvmstatus lista os convidados e o que o hospedeiro guarda; o hpvmcreate cria um convidado, o hpvmstart e o hpvmstop o iniciam e o param, o hpvmmodify lhe dá outros núcleos ou outra memória, o hpvmremove o tira, e o hpvmconsole abre o seu console.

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
