---
section: openbsd_running
order: 408
---
# Uma área de trabalho no OpenBSD

O OpenBSD aceita as mesmas áreas de trabalho que o FreeBSD: o KDE Plasma, o GNOME e o Cinnamon, que vêm do Mirror com o pkg_add ([](jsc:openbsd_packages)), e o CDE. Em todas elas, o papel de parede é o mesmo mar, com o Puffy nadando.

```drawing jsc:desktop 97 O KDE Plasma no OpenBSD.
{"system":"jsc:openbsd","desktop":"jsc:kde_plasma"}
```

Mesmo com uma área de trabalho instalada, o computador continua abrindo no terminal. Quem abre ela é o gerenciador de exibição, o xenodm, que é um daemon e vem desligado.

1. Digite pkg_add kde-plasma, ou o nome da área de trabalho que você quiser.
2. Digite rcctl enable xenodm, para ela abrir junto com o computador.
3. Digite rcctl start xenodm para abrir ela agora, ou reinicie.

Os programas, as janelas e o wi-fi são os da própria área de trabalho ([](jsc:unix_desktops)).

## Se algo der errado

> [!PROBLEM] Tem uma área de trabalho instalada, e o computador ainda abre no terminal.
> O xenodm está desligado, que é como o OpenBSD vem. Digite rcctl enable xenodm e, para abrir ela já, rcctl start xenodm.

> [!SEE] jsc:openbsd_daemons, jsc:unix_desktops
