---
section: freebsd_software
order: 337
---
# A árvore de ports: portsnap

O FreeBSD também compila programas a partir do código, no seu próprio computador. Demora mais do que baixar um pacote, mas o que sai dali gasta 10% menos memória e disco ([](jsc:ports_build)). As receitas ficam na árvore de ports, uma pasta no disco do sistema. Quem traz a árvore é o portsnap, e quem entrega é o Mirror da rede, numa cópia só.

> [!DEFINE] Árvore de ports
> A pasta com as receitas, uma por programa, que compila programas neste computador.

> [!DEFINE] Port
> A receita de um programa na árvore de ports.

> [!DEFINE] Snapshot
> A cópia da árvore de ports que o Mirror entrega, baixada de uma vez.

A árvore é feita de arquivos de verdade. Cada port tem uma pasta em /usr/ports/<categoria>/<nome>/, com três arquivos: o Makefile é a receita, o distinfo guarda a soma de verificação e o tamanho do código, e o pkg-descr traz a descrição de uma linha.

## As palavras do portsnap

Table: As palavras do portsnap

| Palavra | O que faz |
| --- | --- |
| `fetch` | Traz o snapshot do Mirror, sem montar a árvore. |
| `extract` | Monta a árvore do zero a partir do snapshot, no lugar da que estiver lá. |
| `update` | Atualiza uma árvore que já está montada. |
| `auto` | Baixa, e depois monta ou atualiza, o que o computador precisar. |

```command
id: jsc:command/freebsd/portsnap
```

1. Na primeira vez, digite portsnap fetch extract.
2. Depois disso, digite portsnap fetch update.

As palavras funcionam na ordem em que você digita. Enquanto trabalha, o portsnap mostra o progresso, e a última linha diz quantos ports vieram e quanto disco eles ocupam. Deu certo quando ls /usr/ports mostra as categorias.

> [!WARNING] O portsnap extract troca a árvore inteira, e as pastas de compilação que estavam dentro dela vão junto.

A pasta de um port tem o mesmo nome que você digitaria depois de pkg install. A tabela mostra em que categoria alguns ficam. Um programa sem categoria própria fica em misc, ou em net, se for um serviço.

Table: Onde alguns programas ficam na árvore

| Programa | Categoria |
| --- | --- |
| screenfetch | `sysutils` |
| vim, emacs, virtualcode | `editors` |
| mines, solitaire, snake, kubiki | `games` |
| scc, sgsc, sigma | `lang` |
| knot, knothub | `devel` |
| paint, exposure | `graphics` |
| soundfoundry, sfserver | `audio` |
| ark | `archivers` |
| opensouk | `www` |
| quizkit | `science` |
| kde-plasma, gnome, cinnamon, cde | `x11` |

## As mensagens do portsnap

```table
{"caption": "As mensagens do portsnap", "heads": ["Mensagem", "O que significa"], "rows": [[{"literal": "portsnap: este computador não tem disco de sistema"}, {"words": "O computador não tem disco para guardar a árvore."}], [{"literal": "Procurando o Mirror pela árvore de ports... nenhum encontrado."}, {"words": "O fetch não achou um Mirror, então não veio snapshot. Em seguida ele escreve Nenhum mirror restante, desistindo."}], [{"literal": "Nenhum snapshot disponível.  Tente executar portsnap fetch"}, {"words": "O extract e o update precisam de um snapshot antes."}], [{"literal": "/usr/ports não foi criado pelo portsnap."}, {"words": "O update só funciona numa árvore que o portsnap montou, então rode portsnap extract uma vez."}], [{"literal": "portsnap: Sem espaço disponível no dispositivo"}, {"words": "O disco está cheio."}]]}
```

## Se algo der errado

> [!PROBLEM] O portsnap diz que não encontrou nenhum Mirror.
> Coloque o computador numa rede com um Mirror ([](jsc:mirror)).

> [!PROBLEM] O portsnap diz que não tem snapshot disponível.
> Digite portsnap fetch primeiro, e depois extract ou update.

> [!PROBLEM] O portsnap diz que /usr/ports não foi criado por ele.
> Digite portsnap extract uma vez. Daí em diante o update funciona.

> [!PROBLEM] O portsnap diz que não tem espaço no dispositivo.
> Libere espaço no disco.

> [!SEE] jsc:ports_build, jsc:pkg, jsc:disks
