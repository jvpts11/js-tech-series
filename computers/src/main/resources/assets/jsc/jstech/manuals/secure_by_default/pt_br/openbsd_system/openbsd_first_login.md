---
section: openbsd_boot_steps
order: 406
---
# O primeiro login

O prompt de login mostra o sistema, o nome da máquina e o console, ttyC0. Você entra como player, e a mensagem de boas-vindas mostra os dois caminhos para você se achar.

```session
{"lines": [{"text": "OpenBSD/IA-32 (<hostname>.my.domain) (ttyC0)"}, {"text": ""}, {"text": "login: player"}, {"text": "OpenBSD 7.5 (GENERIC) #79"}, {"text": ""}, {"text": "Welcome to OpenBSD: The proactively secure Unix-like operating system."}, {"text": "  Find a command by what it does:"}, {"text": "    apropos <word>"}, {"text": "  Learn the system:"}, {"text": "    man afterboot"}, {"text": ""}, {"text": "Tip: rcctl ls on lists every service switched on here."}], "look": "jsc:guide/terminal/sh", "title": "OpenBSD"}
```

O prompt é o nome do computador e um cifrão, $, que é como o ksh escreve o prompt de uma conta que não é root. O apropos e o man afterboot só existem se o set man foi instalado.

1. Digite man afterboot para ler o que fazer numa máquina OpenBSD nova.
2. Digite apropos e uma palavra, como apropos disk, para achar os comandos que têm a ver com ela.
3. Digite rcctl ls on para ver o que o sistema está rodando ([](jsc:openbsd_daemons)).

O [[Tab]] completa a palavra que você está digitando: um comando, uma pasta depois do cd, um daemon depois de rcctl enable, um pacote depois de pkg_add. Se vários nomes servem, ele passa por eles, um a cada toque, com a lista embaixo da linha e o escolhido marcado. [[Shift]]+[[Tab]] volta, e [[Esc]] devolve o que você tinha digitado ([](jsc:shell_prompt)).

## Se algo der errado

> [!PROBLEM] O prompt diz ksh: man: não encontrado.
> O set man ficou de fora no instalador. Instale o sistema de novo com ele.

> [!SEE] jsc:openbsd_daemons, jsc:finding_help
