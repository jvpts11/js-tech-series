---
section: openbsd_updates
order: 411
---
# O syspatch, os patches do próprio sistema

O OpenBSD fica sempre na versão 7.5. O que muda são os patches, as correções que a Blowfish Project faz nessa versão, e que o syspatch busca no Mirror da rede e instala para você. Ela tem dois, o 001_ksh e o 002_sshd.

Table: O que o syspatch faz

| Comando | O que ele faz |
| --- | --- |
| `syspatch -c` | Lista os patches que ainda não foram instalados. |
| `syspatch` | Instala todos, e monta o kernel de novo com eles. |
| `syspatch -l` | Lista os patches instalados. |
| `syspatch -r` | Desfaz o último patch instalado. |

1. Digite syspatch -c para ver o que está esperando.
2. Digite syspatch para instalar tudo.
3. Digite syspatch -l para conferir.

Um patch conserta o sistema. Já os programas que você instalou com o pkg_add se atualizam com o pkg_add -u ([](jsc:openbsd_packages)).

```command
id: jsc:command/openbsd/syspatch
```

## Se algo der errado

> [!PROBLEM] O syspatch diz que não há rota até o Mirror.
> O computador não está numa rede com um Mirror ([](jsc:mirror)).

> [!PROBLEM] O syspatch não diz nada.
> Não falta instalar nada: todos os patches já estão no sistema.

> [!SEE] jsc:openbsd_packages
