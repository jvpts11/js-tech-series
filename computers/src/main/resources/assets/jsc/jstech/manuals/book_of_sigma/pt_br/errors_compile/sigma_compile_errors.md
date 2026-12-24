---
section: errors_compile
order: 487
---
# Como o compilador lê um arquivo

O compilador não confere tudo de uma vez. Ele passa pelo arquivo em etapas, uma depois da outra, e cada etapa pode achar erros. Só que um erro em uma etapa esconde os das seguintes, então é normal corrigir uma linha e aparecerem erros novos: você não estragou nada, eles só não tinham aparecido ainda.

A {{table}} mostra as etapas de uma compilação.

Table: As etapas de uma compilação

| Etapa | O que ela confere | Códigos |
| --- | --- | --- |
| Leitura do texto | Os caracteres e as palavras de cada arquivo, um pedaço por vez, e as linhas que começam com #. | `S1001 a S1012` |
| Gramática | A forma de cada linha: parênteses, chaves, palavras da linguagem e pontuação. | `S2001 a S2015` |
| Regras da linguagem | Se a linguagem e a versão do projeto têm tudo o que o arquivo usa. | `S3052, S3057, S3202` |
| Semântica | O que os nomes e os tipos do arquivo querem dizer. | `S3001 a S3211` |
| Listagem | Aqui não sobrou nada para conferir: a listagem é gravada, a não ser que o programa use uma forma que o compilador ainda não sabe compilar. | `S4011` |

A semântica só é conferida quando as etapas anteriores não acharam erro nenhum, em nenhum arquivo do programa. Por isso, um arquivo com erro de sintaxe mostra primeiro os erros de sintaxe, e os de semântica só aparecem depois que você corrige os primeiros. Os editores rodam esse mesmo compilador enquanto você digita, então funcionam igual: um ponto e vírgula faltando esconde os erros de semântica até você colocar ele de volta.

A {{table}} mostra os dois níveis da linguagem.

Table: Os dois níveis da linguagem

| Nível | Símbolo | O arquivo-fonte termina em | Compilador | O que ele tem |
| --- | --- | --- | --- | --- |
| Sigma | Σ | `sg` | `scc` | A linguagem menor, escrita com funções e structs, que é a que as máquinas mais antigas aceitam. |
| Sigma# | Σ# | `sgs` | `sgsc` | Tudo o que a linguagem tem. |

O compilador também precisa saber para qual processador está compilando. Se você não disser nada, um programa em Sigma sai para IA-16 e um em Sigma# sai para x86, que são os conjuntos de instruções mais antigos que cada um pode usar, assim ele roda no maior número de computadores possível. Para escolher outro, use --arch, ou --isa no sigma build ([](jsc:sigma_compile)).

O compilador lê no máximo 128 níveis de aninhamento, ou seja, blocos dentro de blocos dentro de blocos. Passou disso, ele dá o código S2013 e não lê o resto do arquivo.

> [!DEFINE] erro de sintaxe
> Um erro na forma do texto: falta um parêntese, tem uma palavra onde devia ter um símbolo, ou a linha não foi terminada.

> [!DEFINE] compilação
> Uma passada do compilador por um programa. Dela sai uma listagem ou, se o programa tem erros, as mensagens.

> [!DEFINE] semântica
> O que os nomes e os tipos de um programa querem dizer, conferido depois que a forma dele está certa.

> [!DEFINE] conjunto de instruções
> As instruções que o processador de um computador sabe rodar. Cada computador tem o seu, e um programa é compilado para um deles.

## Se algo der errado

> [!PROBLEM] Você corrigiu uma linha, a lista mudou e apareceram erros novos.
> É assim mesmo: uma etapa esconde os erros da outra. Corrija o primeiro da lista nova e compile de novo.

> [!PROBLEM] O compilador mostra uma lista de erros e nenhuma listagem.
> A listagem só é gravada quando não sobra nenhum erro. Corrija todos os da lista e compile de novo.

> [!SEE] jsc:sigma_syntax_errors, jsc:sigma_semantic_errors, jsc:sigma_build_errors
