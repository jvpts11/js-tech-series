---
section: prompt_programs_and_network
order: 247
---
# Editores e Sigma no prompt

Alguns programas funcionam dentro do Prompt de Comando, em vez de abrir uma janela. Dois editores, o vim e o emacs, tomam o prompt enquanto você muda um arquivo, e as ferramentas do Sigma compilam e rodam os programas que você escreve. Nenhum deles vem com o MC-DOS ou com o Frames, então instale antes os que você quiser ([](jsc:software_verbs)): pelo disco, com install, ou pelo Mirror, com pckmgr install.

Num Frames, para uma anotação rápida você nem precisa deles: o notepad abre o Bloco de Notas numa janela ([](jsc:programs_by_name)).

## vim e emacs

Digite vim ou emacs, um espaço e o nome de um arquivo. O editor toma o prompt inteiro, e devolve quando você sai. O arquivo não precisa existir: ele é criado na primeira vez que você salva.

Table: Como salvar e sair

| Editor | Para salvar | Para sair |
| --- | --- | --- |
| `vim` | Aperte Esc, digite :w e aperte Enter. | Aperte Esc, digite :q e aperte Enter. O :wq salva e sai de uma vez. |
| `emacs` | Aperte Ctrl+X, e depois Ctrl+S. | Aperte Ctrl+X, e depois Ctrl+C. |

O vim começa no modo normal, em que cada letra é um comando. Aperte i para escrever no arquivo, e Esc para parar de escrever. Todas as teclas dos dois editores estão no Guia de Referência do Linux ([](jsc:vim), [](jsc:emacs)).

```command
id: jsc:command/mc_dos/vim
```

```command
id: jsc:command/mc_dos/emacs
```

## Sigma

Sigma e Sigma# são as linguagens de programação destes computadores, e quem ensina as duas é O Livro do Sigma ([](jsc:sigma_two_languages)). Um compilador transforma o arquivo que você escreve numa listagem, e é ela que o computador roda.

A {{table}} mostra os comandos do Sigma.

Table: Os comandos do Sigma

| Comando | Vem no pacote | O que faz |
| --- | --- | --- |
| `scc` | `scc` | Compila um arquivo de Sigma, que termina em .sg, numa listagem que termina em .asm. |
| `sgsc` | `sgsc` | Compila um arquivo de Sigma#, que termina em .sgs, numa listagem. |
| `sigma` | `sigma` | Roda um programa com sigma run, monta um para vários conjuntos de instruções com sigma build, para um com sigma stop, e lista o que está rodando com sigma ps. |
| `sgpack` | `sigma` | Começa um pacote, monta ele, e coloca ele no Mirror ou tira de lá. |
| `sgdb` | `sgsc` | Depura uma listagem feita com sgsc --debug, uma linha de cada vez. |

O compilador de Sigma# e o runtime precisam de um computador da Legacy em diante, e no Frames, do Frames XP em diante. Então o MC-DOS de um computador Vintage e o Frames 95 só aceitam o compilador de Sigma ([](jsc:sigma_installing)).

1. Instale o compilador da sua linguagem, como o sgsc.
2. Escreva o programa num arquivo que termina em .sgs, como hello.sgs.
3. Digite sgsc hello.sgs para compilar. O compilador grava a listagem hello.asm do lado, ou diz o que está errado e em qual linha.
4. Digite hello para rodar ele pelo nome.

Para isso você não precisa do runtime. Mesmo assim, vale a pena ter o pacote sigma: com ele, o sigma run dá mais memória para um programa, e o sigma ps mostra o que está rodando ([](jsc:sigma_run)).

```command
id: jsc:command/mc_dos/scc
```

```command
id: jsc:command/mc_dos/sgsc
```

```command
id: jsc:command/mc_dos/sigma
```

```command
id: jsc:command/mc_dos/sgpack
```

```command
id: jsc:command/mc_dos/sgdb
```

## Se algo der errado

> [!PROBLEM] O prompt diz que não conhece o vim, o emacs ou um comando do Sigma.
> Instale o programa ou o pacote que traz ele, e digite de novo.

> [!PROBLEM] No vim, as teclas fazem coisas estranhas em vez de escrever.
> Ele está no modo normal. Aperte i para escrever. Para sair sem salvar, aperte Esc, digite :q! e aperte Enter.

> [!PROBLEM] O compilador diz quantos erros encontrou e que nada foi gravado.
> O arquivo tem erros. Conserte as linhas que ele mostra e compile de novo ([](jsc:sigma_compile)).

> [!PROBLEM] O pckmgr diz que não foi possível resolver mirror://.
> Coloque o computador numa rede com um Mirror ([](jsc:mirror)).

> [!SEE] jsc:software_verbs, jsc:editors_overview, jsc:sigma_installing, jsc:sigma_compile
