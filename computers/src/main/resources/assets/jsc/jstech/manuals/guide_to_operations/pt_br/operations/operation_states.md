---
section: operations
order: 134
icon: jsc:mainframe
---
# Os oito estados de uma Operação

Toda Operação está sempre em um de oito estados, e é por ele que você sabe se é só esperar, se precisa fazer alguma coisa, ou se tem que pedir de novo. A página Operations do [Gerenciador de Rede](jsc:network_manager) mostra o estado de cada uma, com as palavras da {{table}}. Nos outros computadores, quem mostra é a aba Operations do programa Rede ([](jsc:network_interactor)).

Em três desses estados a Operação ainda está em andamento: na fila, em execução e aguardando. Os outros cinco são o fim da linha: ela terminou, e fica guardada no log ([](jsc:cancelling_and_the_log)).

> [!DEFINE] log
> A lista que o Mainframe guarda das últimas 256 Operações que terminaram, com a mais nova em cima.

> [!DEFINE] retenção
> Uma reserva de itens. Enquanto ela durar, as outras Operações que precisam desses itens esperam.

A {{table}} mostra os oito estados.

Table: Os oito estados

| Estado | O Gerenciador de Rede diz | O que significa |
| --- | --- | --- |
| `PENDING` | na fila | Está pronta, e espera uma fila livre. |
| `PROCESSING` | em execução | Está em uma fila, movendo itens. |
| `WAITING` | aguardando | Está presa pela retenção de outra Operação. Enquanto espera, não ocupa fila. |
| `COMPLETED` | concluída | Moveu tudo o que foi pedido. |
| `COMPLETED_PARTIAL` | parcial | Moveu uma parte, menos do que foi pedido. |
| `FAILED` | falhou | Não moveu nada, e não foi feita. |
| `RESOURCE_LOCKED` | bloqueada | Cansou de esperar uma retenção: o tempo de espera acabou. |
| `DISCARDED` | descartada | Foi interrompida antes do fim, por alguém ou pela própria máquina. |

Também dá para pausar uma Operação, mas isso não é um estado à parte: ela continua em andamento, só que larga a fila e fica com o que já tinha pegado, até você mandar continuar ([](jsc:operation_life)).

A cor de cada linha da lista também conta a história: uma cor para o que anda ou terminou, outra para o que está preso, outra para o que parou. Clique na linha, e, se algo atrapalhou a Operação, ela diz o quê, com uma frase como estas:

Table: As frases de motivo

| A frase | O que significa |
| --- | --- |
| `entregou 40 de 64` | Foi só uma parte. Os números são o que foi movido e o que foi pedido. |
| `tempo esgotado esperando por um recurso travado` | Os itens ficaram reservados por tempo demais. |
| `falhou` | Nada foi movido, e a Operação não foi feita. |
| `a rede não tinha Carvão suficiente armazenado` | Um SELECT pediu mais do que a rede tem. |
| `a rede não tinha mais espaço para Carvão` | Um INSERT não achou mais lugar no armazenamento da rede. |
| `faltam 12 de Carvão, que nada na rede faz` | Um craft precisa de um item que a rede não tem, e que ela também não sabe fazer. |

Um craft tem mais motivos do que esses, porque nele mais coisa pode dar errado ([](jsc:when_a_craft_goes_wrong)).

## Se algo der errado

> [!PROBLEM] Uma Operação não sai da fila.
> Todas as filas estão ocupadas. Com mais placas de vídeo, o Mainframe tem mais filas ([](jsc:expansion_cards)), e com um processador mais rápido ele libera cada uma antes ([](jsc:mainframes)).

> [!PROBLEM] Ela termina bloqueada.
> Os itens ficaram reservados por mais tempo do que ela podia esperar, que são 60 segundos se ninguém mexeu na configuração. Espere um pouco e peça de novo, ou solte o item com UNLOCK ([](jsc:lock_unlock)).

> [!PROBLEM] Ela termina parcial.
> A rede tinha menos do que você pediu, ou só tinha espaço para uma parte. O que foi movido já é seu. Guarde mais daquele item ([](jsc:storage_servers)), ou peça menos.

> [!PROBLEM] Ela termina com falha.
> A rede não tinha nada daquele item, ou um dos passos foi recusado. Confira o nome do item, e se ele está mesmo guardado na rede.

> [!SEE] jsc:states_and_queues, jsc:cancelling_and_the_log
