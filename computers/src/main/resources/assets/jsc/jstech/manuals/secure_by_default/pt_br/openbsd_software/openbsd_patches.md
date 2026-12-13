---
section: openbsd_updates
order: 411
---
# O syspatch, os patches do próprio sistema

O OpenBSD fica na versão 7.5: o que muda são os seus patches, as correções que a Blowfish Project faz na versão, que o syspatch busca para você no Mirror da rede e instala. A versão tem dois, 001_ksh e 002_sshd.

Table: O que o syspatch faz

| Comando | O que faz |
| --- | --- |
| `syspatch -c` | Lista os patches ainda não instalados. |
| `syspatch` | Os instala, e liga o kernel de novo. |
| `syspatch -l` | Lista os patches instalados. |
| `syspatch -r` | Desfaz o último patch instalado. |

1. Digite syspatch -c para ver o que está esperando.
2. Digite syspatch para instalar tudo.
3. Digite syspatch -l para conferir.

Um patch corrige o sistema; os programas que você acrescentou com o pkg_add ficam em dia com o pkg_add -u ([](jsc:openbsd_packages)).

```command
id: jsc:command/openbsd/syspatch
```

## Se algo der errado

> [!PROBLEM] O syspatch diz que não há rota para o Mirror.
> O computador não está numa rede cujo Mainframe roda o Mirror ([](jsc:mirror)).

> [!SEE] jsc:openbsd_packages
