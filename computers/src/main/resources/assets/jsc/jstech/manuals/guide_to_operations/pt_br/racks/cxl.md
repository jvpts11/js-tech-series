---
section: racks
order: 58
icon: jsc:cxl_switch
shows: [jsc:cxl_switch, jsc:cxl_memory_pool, jsc:accelerator_pool]
---
# CXL: memória e placas compartilhadas num rack

Nos racks do Exa, os servidores podem compartilhar memória e placas de vídeo por CXL. Três unidades fazem isso, cada uma montada num rack como qualquer outra ([](jsc:rack_equipment)).

> [!DEFINE] CXL
> Uma ligação entre servidores e reservatórios de memória e de placas, para um servidor usar mais do que tem dentro dele.

Table: As unidades CXL

| Unidade | Tamanho | O que guarda |
| --- | --- | --- |
| CXL Switch | 1U | Nada: liga os servidores do rack aos reservatórios dele. Sem ele, nada é emprestado. |
| CXL Memory Pool | 2U | Dez bandejas, um módulo DDR5 ou DDR6 cada. |
| Accelerator Pool | 2U | Oito gavetas, uma placa de vídeo ou de computação cada. |

Com um switch montado, o empréstimo é automático. Um servidor que fica sem memória pega emprestado dos reservatórios do rack sozinho, e devolve quando termina. O empréstimo fica dentro de um rack.

A memória emprestada conta inteira na capacidade do servidor, mas o trabalho que cai nela roda na metade da velocidade, porque o CXL leva cerca do dobro do tempo para chegar que a memória do próprio servidor. As placas emprestadas passam pelo switch.

Você também pode fixar uma reserva para um servidor, que ele mantém seja qual for a necessidade. Na tela do rack ([](jsc:server_racks)), escolha o servidor: o cartão dele mostra MEMÓRIA (a própria + a emprestada), GPUS EMPRESTADAS e RESERVA. Clique na linha RESERVA para 64 GB a mais, com shift para menos; clique com o botão direito para uma GPU a mais, com shift para uma a menos.

## Se algo der errado

> [!PROBLEM] Um reservatório caiu e programas fecharam.
> Um reservatório que cai, sem energia ou com a unidade retirada, leva a memória dele na hora. Os programas que não cabem mais são fechados, e o registro de eventos da rede diz quanta memória se perdeu.

> [!PROBLEM] Nada é emprestado.
> O rack precisa de um CXL Switch. Monte um, e os reservatórios começam a emprestar.

> [!SEE] jsc:server_racks, jsc:rack_equipment
