---
section: openbsd_running
order: 408
---
# Uma área de trabalho no OpenBSD

O OpenBSD aceita as mesmas áreas de trabalho que o FreeBSD: KDE Plasma, GNOME e Cinnamon, do Mirror com o pkg_add ([](jsc:openbsd_packages)), e o CDE. Toda área de trabalho pendura a mesma imagem do mar, com o Puffy nadando nela.

```drawing jsc:desktop 97 O KDE Plasma no OpenBSD.
{"system":"jsc:openbsd","desktop":"jsc:kde_plasma"}
```

Uma área de trabalho instalada ainda sobe no terminal: o seu gerenciador de exibição, o xenodm, a inicia, e o xenodm é um daemon que vem desligado.

1. Digite pkg_add kde-plasma, ou a área de trabalho que você quiser.
2. Digite rcctl enable xenodm, para a área de trabalho iniciar com o computador.
3. Digite rcctl start xenodm para subi-la agora, ou reinicie.

Os programas da área de trabalho, as suas janelas e o seu Wi-Fi são os da própria área de trabalho ([](jsc:unix_desktops)).

## Se algo der errado

> [!PROBLEM] Há uma área de trabalho instalada e o computador ainda inicia no terminal.
> O xenodm está desligado, que é como o OpenBSD vem. Digite rcctl enable xenodm, e rcctl start xenodm para subi-la agora.

> [!SEE] jsc:openbsd_daemons, jsc:unix_desktops
