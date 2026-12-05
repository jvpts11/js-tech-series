---
section: sigma_old_style
order: 425
---
# Sigma, uma linguagem de funções

O Sigma é escrito como as linguagens das primeiras máquinas eram: em funções. Você escreve um programa como um conjunto de arquivos .sg, e o scc os compila em uma listagem. Um arquivo guarda funções, as structs e os outros tipos com que elas trabalham, e as variáveis que elas compartilham, tudo no topo do arquivo e em qualquer ordem: uma função pode chamar outra escrita mais abaixo.

> [!DEFINE] Função
> Uma parte com nome de um programa em Sigma, que recebe valores e pode devolver um, escrita no topo de um arquivo.

```sg Report.sg
use standard;

struct stock {
    char name[32];
    int amount;
};

int count(struct stock *list, int n) {
    int total = 0;
    for (int i = 0; i < n; i++)
        total += list[i].amount;
    return total;
}

int main(void) {
    struct stock list[64];
    int n = bus_items(list, 64);
    printf("%d items\n", count(list, n));
    return 0;
}
```

Este programa lê o que a rede guarda para um array de uma struct sua, e imprime quantos itens há. As partes de que ele é feito estão abaixo.

## use

Uma linha use traz uma biblioteca para o programa. Todo programa que imprime escreve use standard;. As outras bibliotecas alcançam blocos e outros mods, e são trazidas do mesmo jeito.

Table: As bibliotecas que uma linha use traz

| Linha | O que ela traz |
| --- | --- |
| `use standard;` | printf, as funções de texto e de memória, arquivos, a rede e a máquina. |
| `use kernel;` | Aquilo com que as partes de um sistema seu falam: portas, interrupções e chamadas de sistema ([](jsc:player_os_parts)). |
| `use create;` | Os blocos do Create da rede da máquina. |
| `use ae2;` | Uma rede do Applied Energistics 2, por uma Network Bridge. |
| `use refined;` | Uma rede do Refined Storage, por uma Network Bridge. |
| `use cc;` | Os computadores do ComputerCraft que um Gateway alcança. |

## Funções, e onde um programa começa

Uma função diz o que devolve, o seu nome e os valores que recebe: int count(struct stock *list, int n). Uma que não recebe nada diz void entre os parênteses, e uma que não devolve nada diz void antes do nome. Um programa começa em uma função chamada main, que devolve o código de saída do programa. Um programa que fica no ar escreve on_init, on_tick e on_stop no lugar dela, que a máquina chama quando ele começa, a cada tick do jogo e quando ele é parado ([](jsc:sigma_entry_points)).

Uma função ou uma variável escrita no topo de um arquivo é vista por todos os arquivos do programa. Uma escrita com static é do próprio arquivo, e outro arquivo pode ter uma com o mesmo nome.

> [!DEFINE] static
> Escrito antes de uma função ou de uma variável no topo de um arquivo, guarda o nome para esse arquivo.

## Structs, enums e typedefs

Uma struct junta valores sob um nome, e é escrita como struct e o seu nome onde for usada: struct stock *list. Um campo é lido com um ponto em uma struct, e com uma seta no endereço de uma: list[0].amount, ou p->amount. Um campo pode ser um array próprio, como char name[32]; uma struct que tem um vive na memória, em um array dela ou na memória vinda do calloc, e nunca como um valor sozinho.

Um enum dá nomes a números inteiros: enum state { READY, WAITING, ENDED }; faz READY valer 0, WAITING 1 e ENDED 2. Um typedef dá a um tipo um segundo nome. Escrito com uma estrela e parênteses, ele dá nome à forma de uma função, para que uma função possa ser entregue a outra pelo seu nome.

```sg Pick.sg
use standard;

typedef int (*rule)(int value);

int twice(int value) {
    return value * 2;
}

int apply(rule how, int value) {
    return how(value);
}

int main(void) {
    printf("%d\n", apply(twice, 21));
    return 0;
}
```

> [!DEFINE] Ponteiro para função
> Um valor que dá nome a uma função, para que um programa possa chamar a função que recebeu, seja ela qual for.

## O que o Sigma deixa para o Sigma#

O Sigma não tem classes, nem objetos feitos com new, nem um tipo próprio para texto, nem exceções. Uma função diz que falhou com o que devolve, e a função last_error() diz por que a última chamada da biblioteca que respondeu não o fez. A página [texto e memória](jsc:sigma_c_text_memory) mostra como se trabalha com texto e memória.

## Se algo der errado

> [!PROBLEM] O compilador diz "'class' é Σ#, não Σ" e o que escrever no lugar.
> O Sigma tem funções e structs. Escreva uma função, e guarde os dados dela em uma struct, ou escreva o programa em Sigma#.

> [!PROBLEM] O compilador diz que não há biblioteca com esse nome.
> Use uma das bibliotecas da tabela acima, escrita em minúsculas.

> [!PROBLEM] O compilador diz que uma struct tem um array, então vive na memória.
> Declare um array da struct, como struct stock list[4];, ou peça um ao calloc, em vez de um valor sozinho dela.

> [!SEE] jsc:sigma_c_text_memory, jsc:sigma_two_languages, jsc:sigma_pointers
