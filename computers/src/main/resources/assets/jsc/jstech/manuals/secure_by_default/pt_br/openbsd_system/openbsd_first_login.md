---
section: openbsd_boot_steps
order: 406
---
# O primeiro login

O prompt de login diz o nome do sistema, da máquina e do seu console, ttyC0. Você entra como player, e a saudação diz os dois caminhos para se achar.

```session
{"lines": [{"text": "OpenBSD/IA-32 (<hostname>.my.domain) (ttyC0)"}, {"text": ""}, {"text": "login: player"}, {"text": "OpenBSD 7.5 (GENERIC) #79"}, {"text": ""}, {"text": "Welcome to OpenBSD: The proactively secure Unix-like operating system."}, {"text": "  Find a command by what it does:"}, {"text": "    apropos <word>"}, {"text": "  Learn the system:"}, {"text": "    man afterboot"}, {"text": ""}, {"text": "Tip: rcctl ls on lists every service switched on here."}], "look": "jsc:guide/terminal/sh", "title": "OpenBSD"}
```

O prompt é o nome do computador e uma cerquilha, #, porque o sistema ainda não tem contas e você é root: todo comando roda com todos os direitos. O apropos e o man afterboot só aparecem quando o set man está instalado.

1. Digite man afterboot para ler o que fazer numa máquina OpenBSD nova.
2. Digite apropos e uma palavra, como apropos disk, para achar os comandos que têm a ver com ela.
3. Digite rcctl ls on para ver o que o sistema roda ([](jsc:openbsd_daemons)).

## Se algo der errado

> [!PROBLEM] O prompt diz ksh: man: not found.
> O set man foi deixado de fora no instalador. Instale o sistema de novo com ele.

> [!SEE] jsc:openbsd_daemons, jsc:finding_help
