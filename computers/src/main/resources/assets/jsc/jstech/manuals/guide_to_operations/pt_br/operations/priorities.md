---
section: operations
order: 136
icon: jsc:mainframe
---
# Prioridades

Toda Operação tem uma prioridade, que decide quem pega a próxima fila livre. Ela só faz diferença quando há mais trabalho do que filas ([](jsc:states_and_queues)): aí o pedido de que você precisa agora passa na frente daquele enorme que pode esperar. São cinco níveis, e uma Operação nova começa no do meio, MEDIUM, se você não escolher outro.

> [!DEFINE] prioridade
> O nível, de LOW a HIGH, que decide qual das Operações em espera pega primeiro uma fila livre.

Se duas têm o mesmo nível, passa a que chegou antes.

Table: Os cinco níveis

| Nível | Palavra no IQL | Como aparece nas listas |
| --- | --- | --- |
| `LOW` | `low` | BAIXA |
| `MEDIUM_LOW` | `medium_low` | MÉD- |
| `MEDIUM` | `medium` | MÉD |
| `MEDIUM_HIGH` | `medium_high` | MÉD+ |
| `HIGH` | `high` | ALTA |

No IQL, tanto faz escrever o nível com letra maiúscula ou minúscula, e medium-low e medium-high também podem levar hífen. A palavra normal vale o mesmo que MEDIUM.

> [!DEFINE] envelhecimento
> A subida de nível de uma Operação que está esperando: um nível a cada tanto tempo sem conseguir uma fila.

E o que é menos importante, fica esperando para sempre? Não. Uma Operação que já está pronta, mas não consegue uma fila, sobe um nível a cada 30 segundos de espera, ou 600 ticks, até chegar em HIGH. Assim ela atrasa, mas a vez dela chega. Esse tempo está na configuração do mod, e em 0 ninguém mais sobe.

O envelhecimento não mexe no nível que você escolheu. A cada tick, o Mainframe faz a conta de novo: o nível escolhido, mais o que a espera acrescentou.

## Mudando a prioridade

1. Abra a página Operations do Gerenciador de Rede e clique na linha da Operação.
2. Clique em > para subir um nível, ou em < para descer.

Isso é no Mainframe, que é onde o Gerenciador de Rede roda. Em qualquer outro computador, digite iql SET PRIORITY HIGH FOR OPERATION e o começo do id dela ([](jsc:operation_life)).

Você também pode escolher o nível já na hora de pedir. No IQL, termine a instrução com PRIORITY e o nível, como em SELECT 64 iron_ingot PRIORITY HIGH. No programa Rede, a janelinha do pedido tem o ajuste PRIORIDADE, que sobe ou desce um nível de cada vez. Um CRAFT fica com o nível da instrução ou do pedido que criou ele ([](jsc:asking_for_a_craft)).

## Se algo der errado

> [!PROBLEM] Uma Operação está aguardando, e aumentar o nível dela não muda nada.
> O que ela espera não é uma fila, e sim itens que estão reservados. Espere a reserva acabar, ou solte o item com UNLOCK ([](jsc:lock_unlock)).

> [!PROBLEM] A resposta diz que PRIORITY não é válido em uma leitura.
> Tire o PRIORITY da QUERY. Ele serve para Operações, e uma QUERY só lê ([](jsc:clauses_priority_if_with)).

> [!PROBLEM] A resposta diz "nível de prioridade desconhecido", e lista os cinco nomes.
> Escreva um dos cinco nomes da tabela, como HIGH.

> [!PROBLEM] Um pedido grande está lento, e a prioridade maior não acelera ele.
> A prioridade decide quem começa antes, e não a velocidade. A velocidade vem do hardware do Mainframe ([](jsc:states_and_queues)).

> [!SEE] jsc:states_and_queues, jsc:iql
