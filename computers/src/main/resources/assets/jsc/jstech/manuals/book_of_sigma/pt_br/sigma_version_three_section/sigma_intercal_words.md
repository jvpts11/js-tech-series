---
section: sigma_version_three_section
order: 430
---
# comefrom, abstainfrom, reinstate, ignore e remember

Estas cinco palavras vêm do INTERCAL, uma linguagem criada para ser esquisita. Você nunca vai precisar delas: são uma curiosidade, e o comefrom é um goto visto do outro lado. Elas existem no Sigma e no Sigma#, da versão 3 em diante, e cada uma custa uma instrução. Um rótulo é um nome com dois-pontos antes de uma instrução ([](jsc:sigma_constants_goto)).

A {{table}} mostra as cinco palavras.

Table: As cinco palavras

| Como escrever | O que faz |
| --- | --- |
| `comefrom label;` | Quando a instrução marcada pelo rótulo acaba, o programa continua depois do comefrom. Cada rótulo aceita um comefrom só. |
| `abstainfrom label;` | Desliga o código, da instrução marcada pelo rótulo até o fim do bloco dela: daí em diante, ele é pulado. Desligar duas vezes dá na mesma. |
| `reinstate label;` | Liga esse código de novo. |
| `ignore x;` | Daí em diante, tudo que você escrever em x some, mas as instruções são cobradas do mesmo jeito. O x é uma variável local, um campo ou um campo estático. |
| `remember x;` | O que você escrever em x volta a valer. |

O que está desligado e o que está sendo ignorado é do programa que está rodando, e é salvo junto com ele quando o mundo é guardado. Toda vez que o programa começa, os dois começam limpos.

O abstainfrom até tem um uso sério: desligar a parte barulhenta de um programa que fica rodando, e ligar de novo depois com reinstate.

```sg Odd.sg
use standard;

int main(void) {
    int count = 1;
    ignore count;
    count = 99;
    remember count;
    abstainfrom loud;
    {
    loud:
        printf("never printed\n");
    }
    printf("%d\n", count);
    return 0;
}
```

Este programa escreve "1". O 99 sumiu, e o bloco, do rótulo loud até o fim, foi desligado antes de o programa chegar nele.

## Se algo der errado

> [!PROBLEM] O compilador diz que o rótulo já tem um comefrom.
> Deixe só um comefrom para cada rótulo.

> [!PROBLEM] O compilador diz que um comefrom fica num bloco que contém o seu rótulo.
> Coloque o comefrom no mesmo bloco do rótulo, ou em um em volta dele.

> [!PROBLEM] O compilador diz que só uma variável local, um campo ou um campo estático podem ser ignorados.
> Use ignore em uma variável ou em um campo, e não em um elemento de um array nem em um valor.

> [!SEE] jsc:sigma_constants_goto
