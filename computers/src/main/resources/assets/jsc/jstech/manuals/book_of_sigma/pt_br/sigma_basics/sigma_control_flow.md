---
section: sigma_basics
order: 415
---
# Instruções: if, loops, switch, break e return

Algumas instruções têm outras instruções dentro delas, e decidem se o que está dentro vai rodar, ou quantas vezes. Quase todas testam uma condição, que é uma expressão que dá verdadeiro ou falso. No Sigma, a condição também pode ser um número ou um ponteiro: 0 e NULL valem falso, e qualquer outra coisa vale verdadeiro.

Onde cabe uma instrução, cabe um bloco. E uma variável declarada dentro de um bloco só existe até a chave que fecha ele.

Table: Instruções de controle

| Instrução | Forma | Linguagem |
| --- | --- | --- |
| `if` | `if (condition) statement else statement` | Sigma e Sigma# |
| `while` | `while (condition) statement` | Sigma e Sigma# |
| `do` | `do statement while (condition);` | Sigma e Sigma# |
| `for` | `for (start; condition; step) statement` | Sigma e Sigma# |
| `foreach` | `foreach (Type name in array) statement` | Só Sigma# |
| `switch` | `switch (value) with case and default labels` | Sigma e Sigma# |
| `lock` | `lock (object) statement` | Só Sigma# |

O if roda a instrução dele quando a condição é verdadeira. O else, que é opcional, roda a dele quando é falsa. Já um loop repete uma instrução: o while confere a condição antes de cada volta, e o do confere depois. O for ainda cuida de um contador. Por exemplo, for (int i = 0; i < 3; i++) dá três voltas, com i valendo 0, 1 e 2.

Um loop que nunca acaba não trava o jogo. O computador só dá ao seu programa uma certa quantidade de instruções por tick, então ele continua para sempre, mas nesse ritmo ([](jsc:credits_per_tick)). Para parar um programa assim, use [[Ctrl]]+[[C]] ou sigma stop.

O foreach roda uma vez para cada item de um array ou de uma lista, na ordem, e coloca o item em uma variável que você escolhe. Mudar essa variável não muda o array: para isso, use um for e o índice. O Sigma não tem foreach, então lá você percorre o array com um for.

O switch compara um valor com cada case e roda a seção do que for igual. Se nenhum for, ele roda a seção default, quando existe uma. No Sigma#, o valor também pode ser um texto. Mas atenção: uma seção não para sozinha. Sem um break ou um return no fim, o programa continua direto na seção de baixo. Então coloque um break no fim de cada uma, a não ser que você queira isso mesmo. E dois rótulos seguidos, como case 1: case 2:, dividem a mesma seção.

```sg Counting.sg
for (int i = 0; i < 3; i++)
{
    switch (i)
    {
        case 0:
            printf("zero");
            break;
        default:
            printf("%d", i);
            break;
    }
}
```

Dentro de um main, essas linhas escrevem zero12: a palavra para o 0, e os números para o 1 e o 2.

O break sai do loop ou do switch mais próximo. O continue pula para a próxima volta do loop mais próximo. E o return termina o método. Um método que devolve um valor precisa ter um return com valor em todos os caminhos, sem nenhum que chegue ao fim sem passar por um.

O lock, que é só do Sigma#, recebe um objeto, e um número não serve. O uso dele com threads está explicado em [Threads e locks](jsc:threads_and_locks).

> [!DEFINE] Bloco
> Um grupo de instruções entre chaves, que vale como uma instrução só.

> [!DEFINE] Loop
> Uma instrução que repete outra, como while, do ou for.

> [!DEFINE] Condição
> Uma expressão que dá verdadeiro ou falso, como count > 0.

> [!DEFINE] Array
> Uma fila de tamanho fixo, com valores do mesmo tipo, numerados a partir de 0. O tipo dela leva colchetes, como int[].

> [!DEFINE] Lista
> Uma fila que cresce, com valores do mesmo tipo, feita com o tipo List do Sigma#. Os itens dela também são numerados a partir de 0.

## Se algo der errado

> [!PROBLEM] O compilador diz que 'break' só significa algo dentro de um loop ou de um switch.
> Coloque o break dentro de um loop ou de um switch, ou tire ele.

> [!PROBLEM] O compilador diz que 'continue' só significa algo dentro de um loop.
> Coloque o continue dentro de um loop, ou tire ele.

> [!PROBLEM] O compilador diz que um método que devolve 'int' precisa retornar um valor.
> Termine o método com um return que dê um valor, como return total;

> [!PROBLEM] O compilador diz que um método que não devolve nada não pode retornar um valor.
> Tire o valor depois do return, ou mude o método para devolver um tipo, como int.

> [!PROBLEM] Um switch roda mais seções do que a que combina com o valor.
> Falta um break no fim de uma seção, e o programa continuou na de baixo. Coloque o break.

> [!SEE] jsc:sigma_methods_out_ref, jsc:sigma_list_map
