---
section: sigma_version_three_section
order: 429
---
# const, rótulos e goto

Os dois funcionam no Sigma e no Sigma#, da versão 3 em diante.

## const

const declara um valor que o compilador já conhece e que nunca muda. Use uma para um número que você escreveria em vários lugares, como o tamanho de uma fila: assim você muda uma vez só, e muda em todos.

Escreva const antes do tipo de uma variável local ou de um campo, e já dê o valor: const int Size = 16;. O valor pode ser feito de literais, de outras consts, de valores de enum e de operadores. Um campo const é estático, e todo lugar que lê ele já recebe o próprio valor na compilação. No Sigma, uma const também pode ficar direto no arquivo, fora das funções.

Um valor que o programa só descobre rodando não pode ser uma const. No Sigma#, use um campo readonly para isso ([](jsc:sigma_classes)).

## Rótulos e goto

Um rótulo dá nome a uma instrução. Você escreve o nome e dois-pontos antes dela, como em done:, e aí goto done; pula para lá. Um salto pode sair de blocos e de loops, mas nunca entrar em um bloco, e nada sai de um finally com um salto.

Quase sempre um loop, com break e continue, diz a mesma coisa de um jeito mais claro ([](jsc:sigma_control_flow)). O goto vale a pena quando você quer sair de vários loops de uma vez.

No Sigma#, goto case 3; e goto default; pulam para outra parte do switch em que estão.

```sg Retry.sg
use standard;

int main(void) {
    const int tries = 3;
    int left = tries;
again:
    left--;
    printf("%d left\n", left);
    if (left > 0)
        goto again;
    return 0;
}
```

Este programa escreve 2 left, 1 left e 0 left. Um goto custa o mesmo que o salto de um loop, e uma const não custa nada, porque o valor dela já está na listagem.

> [!DEFINE] Rótulo
> Um nome com dois-pontos antes de uma instrução, para onde um goto pula.

## Se algo der errado

> [!PROBLEM] O compilador diz que o valor da const é um conhecido ao compilar.
> Use só literais, outras consts e operadores no valor dela, sem nenhuma chamada nem variável.

> [!PROBLEM] O compilador diz que um nome é uma const, então o valor dela nunca muda.
> Alguma linha do programa escreve nela. Tire essa linha, ou troque a const por uma variável comum.

> [!PROBLEM] O compilador diz que um salto pode sair de um bloco, nunca entrar num.
> Tire o rótulo de dentro do bloco, e coloque no mesmo bloco do goto ou em um em volta dele.

> [!SEE] jsc:sigma_intercal_words, jsc:sigma_control_flow
