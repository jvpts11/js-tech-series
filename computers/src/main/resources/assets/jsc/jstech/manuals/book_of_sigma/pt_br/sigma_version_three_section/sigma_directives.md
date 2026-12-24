---
section: sigma_version_three_section
order: 431
---
# \#if e os símbolos

Uma diretiva é uma linha que começa com # e fala com o compilador, e não com a máquina. Com #if, uma parte do arquivo só é compilada se um símbolo estiver definido. As linhas que ficam de fora nem são lidas, então podem ter qualquer coisa. É assim que o mesmo arquivo serve para duas máquinas, ou guarda linhas que só ajudam enquanto você procura um erro. As diretivas existem no Sigma e no Sigma#, da versão 3 em diante.

Digamos que você quer que o programa conte o que está fazendo, mas só quando for depurar:

1. Escreva uma linha com #if DEBUG antes das linhas que contam.
2. Escreva uma linha com #endif depois delas.
3. Compile com sgsc --debug para o programa ter essas linhas, e sem ele para ficar sem elas ([](jsc:sigma_debugging)).

A {{table}} mostra as diretivas:

Table: As diretivas

| Como escrever | O que faz |
| --- | --- |
| `#if SYMBOL` | Compila as linhas até o próximo #elif, #else ou #endif, se o símbolo estiver definido. A condição pode juntar símbolos, true e false com &&, \|\|, !, == e !=, e usar parênteses. |
| `#elif SYMBOL` | Outra condição, conferida quando as anteriores deram falso. |
| `#else` | As linhas compiladas quando nenhuma condição deu verdadeiro. |
| `#endif` | Termina o #if. |
| `#define SYMBOL, #undef SYMBOL` | Define um símbolo, ou tira ele, daquela linha até o fim do arquivo. |
| `#error text, #warning text` | Para a compilação com esse texto, ou só avisa e continua. |

O próprio compilador define alguns símbolos, para o mesmo arquivo poder ser compilado de um jeito em cada máquina:

Table: Os símbolos que o compilador define

| Símbolo | Quando |
| --- | --- |
| O conjunto de instruções, em maiúsculas, como X86 para jsc:x86 ou X86_64 para jsc:x86_64 | Sempre: é a máquina para a qual a listagem está sendo feita. |
| A era, em maiúsculas, como VINTAGE | Quando a máquina que está compilando sabe a era dela. |
| `SIGMA_3` | Em toda compilação da versão 3. |
| `DEBUG` | Em uma compilação feita para o depurador. |

O seu projeto também pode definir os símbolos dele, com uma linha define: no arquivo de projeto ([](jsc:sigma_projects)). E cada diretiva fica sozinha na linha dela.

Um símbolo só está definido ou não está: ele não guarda valor. Para dar nome a um número, use uma const ([](jsc:sigma_constants_goto)). Também não existe #include. Quem traz uma biblioteca é a linha using, ou use no Sigma.

> [!DEFINE] Diretiva
> Uma linha que começa com # e diz ao compilador quais linhas ele deve ler.

> [!DEFINE] Símbolo
> Um nome que uma diretiva confere, e que está definido ou não está.

## Se algo der errado

> [!PROBLEM] O compilador diz que um #if nunca é fechado com um #endif.
> Coloque o #endif onde acaba a parte que depende do símbolo.

> [!PROBLEM] O compilador diz que uma palavra não é uma diretiva que a linguagem lê.
> Use uma das diretivas da {{table:-2}}, sem nada depois do símbolo.

> [!PROBLEM] Linhas que você queria ficaram de fora do programa.
> O símbolo delas não está definido, ou está escrito de outro jeito: ele vai em maiúsculas, e isso faz diferença.

> [!SEE] jsc:sigma_version_three
