---
section: racks
order: 58
icon: jsc:cxl_switch
shows: [jsc:cxl_switch, jsc:cxl_memory_pool, jsc:accelerator_pool]
---
# CXL: memória e placas compartilhadas num rack

Nos racks da Exa, os servidores conseguem compartilhar memória e placas de vídeo por CXL. Em vez de encher cada servidor pensando no pior dia dele, você deixa as peças que sobram num reservatório, e quem ficar apertado pega emprestado dali. Isso é feito por três unidades, montadas no rack como qualquer outra ([](jsc:rack_equipment)).

> [!DEFINE] CXL
> Uma ligação entre os servidores e reservatórios de memória e de placas, para um servidor usar mais do que tem dentro dele.

Table: As unidades CXL

| Unidade | Tamanho | O que ela guarda |
| --- | --- | --- |
| CXL Switch | 1U | Nada: ele liga os servidores do rack aos reservatórios. Sem ele, nada é emprestado. |
| CXL Memory Pool | 2U | Dez bandejas, com um módulo DDR5 ou DDR6 em cada. |
| Accelerator Pool | 2U | Oito gavetas, com uma placa de vídeo ou de computação em cada. |

## Como montar

1. Monte um CXL Switch no rack, e um Memory Pool, um Accelerator Pool ou os dois. O rack precisa ser da Exa: um Rack de Servidores, um de Supercomputador ou um de IA.
2. Abra a tela do rack e coloque os módulos de memória nas bandejas do Memory Pool e as placas nas gavetas do Accelerator Pool. Elas são os slots da frente dele, como as baias de disco de um servidor.
3. Escolha um servidor nessa tela. O cartão dele ganha três linhas: MEMÓRIA, a dele e a emprestada; GPUS EMPRESTADAS, as placas que ele pegou; e RESERVA, o que você deixou fixo para ele.

## Como funciona o empréstimo

Com o switch montado, a memória é emprestada sozinha. Um servidor com mais de nove décimos da memória ocupados pega módulos dos reservatórios do rack, e devolve quando não precisa mais. Já as placas só vão sozinhas para um servidor que tem um modelo de IA carregado, que usa as que estão paradas para responder mais rápido ([](jsc:neural_manager)). Os outros só recebem placas por uma reserva. E o empréstimo nunca sai do rack.

A memória emprestada conta inteira na capacidade do servidor, só que o trabalho que cai nela roda na metade da velocidade, porque pelo CXL leva quase o dobro do tempo para chegar nela do que na memória do próprio servidor. As placas emprestadas passam pelo switch, que é mais lento que um slot da própria placa-mãe.

Você também pode deixar uma reserva fixa para um servidor, que fica com ele precisando ou não, e que é separada antes de tudo. Na linha RESERVA do cartão dele, clique para dar 64 GB a mais, ou com shift para tirar; e clique com o botão direito para dar uma GPU a mais, ou com shift para tirar uma.

## Como fazer

As três unidades são montadas na bancada da Exa ([](jsc:electronics_workbench)).

```recipes
type: jsc:exa_electronics
making: jsc:cxl_switch
```

```recipes
type: jsc:exa_electronics
making: jsc:cxl_memory_pool
```

```recipes
type: jsc:exa_electronics
making: jsc:accelerator_pool
```

## Se algo der errado

> [!PROBLEM] Um reservatório caiu e fechou programas.
> Quando você tira um reservatório do rack, ou um módulo da bandeja, essa memória some na hora. Os programas que não cabem mais são fechados, e o log de eventos da rede diz quanta memória se perdeu.

> [!PROBLEM] Nada é emprestado.
> O rack precisa de um CXL Switch, e o reservatório precisa ter módulos ou placas dentro. Além disso, um servidor só pega memória quando a dele está quase cheia: para dar um pouco já, deixe uma reserva para ele.

> [!PROBLEM] Um servidor não recebe placas emprestadas.
> Só um servidor com um modelo de IA carregado pede por elas. Para os outros, clique com o botão direito na linha RESERVA do cartão.

> [!SEE] jsc:server_racks, jsc:rack_equipment, jsc:ai_racks
