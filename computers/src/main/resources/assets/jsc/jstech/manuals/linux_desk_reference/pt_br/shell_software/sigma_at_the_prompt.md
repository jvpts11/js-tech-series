---
section: shell_software
order: 261
---
# O Sigma no prompt

Sigma e Sigma# são as linguagens de programação destes computadores. Com elas você escreve os seus próprios programas, que vigiam a rede, movem itens ou desenham janelas. As ferramentas delas são comandos do prompt, depois que você instala os pacotes. Quem ensina as linguagens é O Livro do Sigma ([](jsc:sigma_two_languages)).

Você precisa dos pacotes da tabela abaixo e de um editor de texto ([](jsc:editors_overview)). Um pacote você instala pelo nome, a partir do Mirror, com o gerenciador de pacotes do seu sistema, ou pelo disco dele, com o install ([](jsc:software_commands)). Todos pedem um computador da era Legacy ou mais novo, menos o scc, que roda até num da Vintage.

Table: Os comandos do Sigma

| Comando | Vem com o pacote | O que faz |
| --- | --- | --- |
| `scc` | `scc` | Compila um arquivo Sigma, que termina em .sg, e gera uma listagem, que termina em .asm. |
| `sgsc` | `sgsc` | Compila um arquivo Sigma#, que termina em .sgs, e gera uma listagem. |
| `sigma` | `sigma` | Roda uma listagem com sigma run, monta um programa a partir do código com sigma build, para um com sigma stop, e lista o que está rodando com sigma ps. |
| `sgpack` | `sigma` | Começa um pacote, monta ele, e coloca no Mirror ou tira de lá. |
| `sgdb` | `sgsc` | Depura uma listagem compilada com sgsc --debug, uma linha de cada vez. |

1. Instale os pacotes de que precisa, como sgsc e sigma.
2. Escreva o seu programa num arquivo que termine em .sgs, como hello.sgs.
3. Digite sgsc hello.sgs para compilar. O compilador escreve hello.asm do lado dele, e diz como rodar.
4. Digite sigma run hello.asm para rodar a listagem.

Se o programa continua rodando sozinho, o sigma ps mostra o número dele, e sigma stop com esse número acaba com ele. Num computador Vintage com o UNIX System V, que não tem o Sigma Runtime, um programa compilado com o scc roda pelo próprio nome: ./hello.

```command
id: jsc:command/linux/scc
```

```command
id: jsc:command/linux/sgsc
```

```command
id: jsc:command/linux/sigma
```

```command
id: jsc:command/linux/sgpack
```

```command
id: jsc:command/linux/sgdb
```

## Se algo der errado

> [!PROBLEM] O prompt diz que não conhece o sgsc, o scc, o sigma ou o sgpack.
> Instale o pacote que traz o comando, como mostra a tabela, e digite ele de novo.

> [!PROBLEM] O gerenciador de pacotes diz que não foi possível resolver mirror://.
> Coloque o computador numa rede que tenha um Mirror ([](jsc:mirror)), ou instale pelo disco.

> [!PROBLEM] O compilador diz quantos erros há, e que nada foi escrito.
> Cada linha acima disso diz um lugar do seu arquivo e o que está errado ali. Corrija e compile de novo. O Livro do Sigma explica cada erro ([](jsc:sigma_compile_errors)).

> [!SEE] jsc:sigma_installing, jsc:sigma_compile, jsc:sigma_run
