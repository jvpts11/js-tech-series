---
section: openbsd_programs
order: 410
---
# A árvore de ports

A árvore de ports é a receita de cada programa, para você compilar no seu próprio computador em vez de baixar pronto. No OpenBSD, você busca a árvore com o cvs e compila um port com o make, que precisa do set comp ([](jsc:openbsd_getting_it)).

1. Digite cvs -q checkout -P ports para montar a árvore em /usr/ports.
2. Vá até a pasta de um port, como cd /usr/ports/sysutils/screenfetch.
3. Digite make install clean para compilar, instalar e limpar a bagunça.
4. Mais tarde, digite cvs -q update -Pd em /usr/ports para atualizar a árvore.

```command
id: jsc:command/openbsd/cvs
```

```command
id: jsc:command/openbsd/make
```

## Se algo der errado

> [!PROBLEM] O prompt diz ksh: make: não encontrado.
> O set comp ficou de fora no instalador. Instale o sistema de novo com ele, ou baixe o pacote pronto com o pkg_add.

> [!SEE] jsc:openbsd_packages
