---
section: sigma_old_style
order: 425
---
# Sigma, uma linguagem de funções

O Sigma é escrito como as linguagens das primeiras máquinas: em funções. Se você já viu C, vai se sentir em casa. Ele é a única linguagem que um computador Vintage compila, e o que sai dele roda em todos os computadores mais novos da linha x86.

O programa é um conjunto de arquivos .sg, que o scc junta em uma listagem só ([](jsc:sigma_compile)). Cada arquivo tem funções, as structs e os outros tipos que elas usam, e as variáveis que elas dividem. Tudo isso fica direto no arquivo, em qualquer ordem: uma função pode chamar outra que só aparece mais embaixo.

> [!DEFINE] Função
> Um pedaço de um programa em Sigma, com nome, escrito direto no arquivo. Ela recebe valores e pode devolver um.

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

Este programa lê o que a rede tem guardado, coloca em um array de uma struct dele mesmo, e mostra quantos itens são. Cada parte dele está explicada a seguir.

## use

A linha use traz uma biblioteca para o programa. Todo programa que escreve alguma coisa na tela usa use standard;. As outras bibliotecas falam com blocos e com outros mods, e entram do mesmo jeito.

Table: As bibliotecas que uma linha use traz

| Linha | O que ela traz |
| --- | --- |
| `use standard;` | printf, as funções de texto e de memória, os arquivos, a rede e a máquina. |
| `use kernel;` | Aquilo com que as partes de um sistema seu conversam: portas, interrupções e chamadas de sistema ([](jsc:player_os_parts)). |
| `use create;` | Os blocos do Create na rede da máquina. |
| `use ae2;` | Uma rede do Applied Energistics 2, por uma Interface Computacional ME ([](jsc:storage_mods_library)). |
| `use refined;` | Uma rede do Refined Storage, por uma Interface Computacional Refined. |
| `use cc;` | Os computadores do ComputerCraft que um Gateway alcança. |

## Funções, e onde um programa começa

Uma função diz o que devolve, como se chama e o que recebe: int count(struct stock *list, int n). Se ela não recebe nada, coloque void entre os parênteses. Se não devolve nada, coloque void antes do nome. O programa começa em uma função chamada main, que devolve o código de saída dele. Já um programa que fica rodando escreve on_init, on_tick e on_stop no lugar da main. A máquina chama a primeira quando ele começa, a segunda a cada tick do jogo e a última quando ele é parado ([](jsc:sigma_entry_points)).

Uma função ou uma variável escrita direto no arquivo vale para todos os arquivos do programa. Com static na frente, ela vale só para o próprio arquivo, e aí outro arquivo pode ter uma com o mesmo nome.

> [!DEFINE] static
> Escrito antes de uma função ou de uma variável fora das funções, faz o nome valer só naquele arquivo.

Um valor que nunca muda leva const, como em const int MAX = 64;, e pode ser usado como tamanho de um array ([](jsc:sigma_constants_goto)).

## Arrays

Um array é uma fila de valores do mesmo tipo, com o tamanho escrito depois do nome: int marks[4]; tem as posições de marks[0] a marks[3]. Dá para já preencher ele na declaração, como em int marks[] = {1, 2, 3};. Um array não sabe o próprio tamanho, então guarde a quantidade em uma variável e passe ela junto com o array, como o count faz com o n.

Ler ou escrever depois do fim de um array para o programa, a não ser que caia dentro de outro array, e aí ele estraga o que estava lá. Por isso, confira você mesmo o índice.

Um array guarda valores int, long, byte ou char, ou structs. Para uma fila de double, float ou bool, faça uma struct com um campo desses e declare um array dela. E um array é uma fila só: não existe array de arrays.

## Structs, enums e typedefs

Uma struct junta valores em um nome só, e aparece como struct mais o nome em todo lugar onde é usada: struct stock *list. Para ler um campo, use um ponto na própria struct, ou uma seta no endereço dela: list[0].amount, ou p->amount. Um campo pode ser um array, como char name[32]. Nesse caso, a struct vive na memória, dentro de um array dela ou em memória pedida ao calloc, e nunca como um valor solto.

Um enum dá nomes a números inteiros: em enum state { READY, WAITING, ENDED };, READY vale 0, WAITING vale 1 e ENDED vale 2. Um typedef dá um segundo nome a um tipo. Escrito com um asterisco e parênteses, ele dá nome ao formato de uma função, e assim você pode passar uma função para outra só pelo nome.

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

Este programa escreve 42.

> [!DEFINE] Ponteiro para função
> Um valor que indica uma função, para o programa poder chamar a que recebeu, seja qual for.

## O que o Sigma deixa para o Sigma#

O Sigma não tem classes, objetos criados com new, um tipo próprio para texto, janelas nem exceções. Uma função avisa que falhou pelo valor que devolve, e last_error() conta por que a última chamada da biblioteca deu errado. Como lidar com texto e com memória está na página [texto e memória](jsc:sigma_c_text_memory).

## Se você já sabe C

Quase tudo que você sabe continua valendo. As diferenças que aparecem primeiro são estas:

Table: O que muda em relação ao C

| No C | No Sigma |
| --- | --- |
| `#include <stdio.h>` | `use standard;` |
| `#define MAX 64` | `const int MAX = 64;` porque aqui um símbolo não guarda valor |
| `int main(int argc, char **argv)` | `int main(void)`, com os argumentos em Program.Args |
| `static int n;` dentro de uma função | Uma variável static fora dela |
| `short`, `long long` e arrays de arrays | `int`, `long` e um array só |
| `double rates[4];` | Um array de uma struct com um double dentro |
| `struct point p = {1, 2};` | Um campo de cada vez: p.x = 1; p.y = 2; |

## Se algo der errado

> [!PROBLEM] O compilador diz "'class' é Σ#, não Σ" e o que escrever no lugar.
> O Sigma tem funções e structs. Escreva uma função, com os dados dela em uma struct, ou escreva o programa em Sigma#.

> [!PROBLEM] O compilador diz que não há biblioteca com esse nome.
> Use uma das bibliotecas da {{table:-2}}, em minúsculas.

> [!PROBLEM] O compilador diz que uma struct tem um array, então vive na memória.
> Em vez de um valor solto, declare um array dela, como struct stock list[4];, ou peça uma ao calloc.

> [!PROBLEM] O compilador diz que '#include <stdio.h>' não é uma diretiva que a linguagem lê.
> Coloque use standard; no lugar.

> [!PROBLEM] O compilador diz que 'ponteiros' precisa do Σ 3; este projeto é Σ 2.
> Arrays e ponteiros chegaram na versão 3. Tire a opção --lang, ou coloque a Versão da linguagem do projeto em Padrão ([](jsc:sigma_projects)).

> [!SEE] jsc:sigma_c_text_memory, jsc:sigma_two_languages, jsc:sigma_pointers
