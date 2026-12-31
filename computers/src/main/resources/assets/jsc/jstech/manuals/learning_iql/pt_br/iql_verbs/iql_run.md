---
section: iql_verbs
order: 373
---
# RUN: as máquinas de outros mods

Máquinas de outros mods também podem entrar na sua rede, e algumas delas trabalham a pedido dela. O RUN é o que faz esse pedido. Escreva RUN e o id do trabalho: o nome do mod, dois-pontos e o nome do tipo. Quais tipos existem, quem diz é o manual do próprio mod. Nos exemplos daqui, mymod está no lugar do nome dele.

> [!DEFINE] tipo de Operação
> Um tipo de trabalho que a rede sabe pedir. Outros mods acrescentam os seus, e só as máquinas deles fazem esse trabalho.

```iql beam.iql
RUN mymod:accel_run ON 'Cyclotron-3fa2c1' WITH beam = 'proton', energy = 20 PRIORITY HIGH
```

A {{table}} mostra as partes do RUN.

Table: As partes do RUN

| Parte | O que ela faz |
| --- | --- |
| `ON 'name'` | Diz qual máquina faz o trabalho. Sem ON, a rede escolhe a que tem menos trabalho desses na mão. |
| `WITH field = value` | Preenche os campos que aquele tipo de trabalho pede, com uma vírgula entre um e outro. Palavras vão entre aspas; números, true e false, não. |
| `PRIORITY HIGH` | Diz o lugar do trabalho na fila, como em qualquer outra instrução. |

## Dizendo qual é a máquina

Uma máquina atende pelo nome que você deu para ela na tela dela. Se você não deu nome nenhum, ela atende pelo nome do bloco, um hífen e seis letras e números, como Cyclotron-3fa2c1. Tanto faz maiúscula ou minúscula.

Também dá para dizer a máquina pelo lugar em que ela está, como no exemplo. Essa posição aparece na coluna at da tabela da máquina ([](jsc:query_and_select)).

```iql by_place.iql
RUN mymod:accel_run ON '12, 64, -3'
```

## O que acontece depois

O trabalho espera numa fila do Mainframe, como qualquer outro. Quando chega a vez dele, o Mainframe passa para a máquina e já libera a fila. A máquina leva o tempo que precisar, e enquanto isso o Mainframe cuida do resto.

Até a máquina terminar, o trabalho aparece na página Operations do Gerenciador de Rede. Se você parar ele ali, a máquina também para. Quando termina, ele vai para o log como RUN, com o tipo, a máquina e o que você pediu.

Um job também pode dar trabalho para uma máquina, por exemplo quando um evento do mundo está chegando:

```iql shield.iql
CREATE JOB shield AS RUN mymod:shield_up WHEN EVENT mymod:solar_storm COMING
```

A {{table}} mostra as respostas do RUN.

Table: As respostas do RUN

| Resposta | O que significa |
| --- | --- |
| `<tipo> na fila para <máquina>` | O trabalho espera a vez dele e depois vai para essa máquina. |
| `nenhuma máquina da rede executa <tipo>` | Nenhuma máquina da rede faz esse tipo de trabalho. |
| `nenhuma máquina chamada <nome> está na rede` | Nenhuma máquina da rede tem esse nome nem fica nesse lugar. |

A própria máquina também pode recusar o trabalho, e aí a resposta é o motivo que ela dá.

## Se algo der errado

> [!PROBLEM] RUN precisa do id de um tipo de Operação, como mod:tipo
> Digite o id depois de RUN, com o nome do mod e os dois-pontos antes do nome do tipo.

> [!PROBLEM] nenhum mod registrou um tipo de Operação <id>
> Confira o id. O mod que traz esse tipo precisa estar instalado.

> [!PROBLEM] <máquina> não executa <tipo>
> Escolha uma máquina que faça esse trabalho, ou tire o ON.

> [!PROBLEM] <tipo> não tem o campo <campo>; os campos dele são <campos>
> Use um dos campos que a resposta mostra.

> [!PROBLEM] os campos não servem para <tipo>: <motivo>
> Dê a cada campo um valor do tipo certo, como um número onde se espera um número.

> [!PROBLEM] <tipo> é pedido pela tela da própria máquina, nunca na linguagem da rede
> Peça esse trabalho na tela da máquina.

> [!SEE] jsc:iql_jobs, jsc:query_and_select, jsc:clauses_priority_if_with
