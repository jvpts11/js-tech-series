---
section: operations
order: 137
icon: jsc:mainframe
---
# Cancelar e ver o log

Pediu o craft do item errado, ou um SELECT de um milhão de pedregulhos? Dá para parar uma Operação enquanto ela trabalha ou espera. E, depois que ela termina, o log guarda o que ela fez, então você sempre consegue descobrir para onde foram os seus itens. A página Operations do Gerenciador de Rede mostra as que estão em andamento ([](jsc:network_manager)). Clique em uma linha, e abre uma janelinha com o tipo, o item, a quantidade, o tempo, as partes do trabalho e o botão Cancelar.

1. Abra o Gerenciador de Rede, na página Operations.
2. Clique na linha da Operação que você quer parar.
3. Clique em Cancelar na janelinha.

O que a Operação estava segurando é devolvido. No tick seguinte ela termina como DISCARDED, e vai para o log.

O Gerenciador de Rede só roda no Mainframe. Em qualquer outro computador da rede, use a aba Operations do programa Rede, em que Pausar e Cancelar são botões da Operação que você abrir ([](jsc:network_interactor)), ou use o prompt.

```table
{"caption": "Os comandos no prompt", "rows": [[{"words": "Lista as Operações em andamento, com o identificador (ID) de cada uma"}, {"literal": "interac ops"}], [{"words": "Cancela uma, pelo começo do ID dela"}, {"literal": "interac cancel <id>"}], [{"words": "Faz o mesmo em IQL, que também pausa e tenta de novo"}, {"literal": "iql CANCEL OPERATION <id>"}]]}
```

O que mais dá para fazer com uma Operação em IQL, como pausar, está no livro Aprendendo IQL ([](jsc:operation_life)).

## O log

O Mainframe guarda um log das últimas 256 Operações que terminaram, com a mais nova em cima. Elas ficam na página Log do Gerenciador de Rede, no meio do que aconteceu com as máquinas. Aperte Operations, em cima da lista, para ver só elas, e digite em Procurar no log para achar um item ou um jogador.

Table: O que o log mostra

| Parte | O que ela diz |
| --- | --- |
| Hora | Quando a Operação terminou. |
| ID | O começo do id dela, que é o que os comandos pedem. |
| O QUÊ | O tipo da Operação, como SELECT ou MOVE, e o item em que ela trabalhou. |
| STATUS | O estado dela, como concluída, parcial ou descartada ([](jsc:operation_states)). |
| POR | Quem pediu, ou de que máquina ela veio, quando não foi ninguém. |

Clique em uma linha para ver quanto foi movido do que foi pedido, o motivo, quando tem um, quanto tempo ela esperou e trabalhou, e as partes do trabalho.

O programa Rede mostra as mesmas Operações na aba Operations, em qualquer computador. Abra uma ali para ler, em QUERY, a instrução exata que começou tudo, se foi uma instrução. Copiar consulta coloca ela na sua área de transferência, e Abrir no estúdio abre ela em uma aba do ISMS, para você rodar de novo ou mudar. Em IQL, QUERY operations também lista todas, com quem pediu, o dia e a instrução.

Já a página Estatísticas do Gerenciador de Rede soma o log, tipo por tipo, na última hora, no último dia ou nos últimos 7 dias. Se nada rodou nesse tempo, ela diz "Nenhuma Operation rodou nesse tempo."

## Quando o Mainframe para

Se você desliga o Mainframe, ou se ele fica sem sistema, tudo o que estava em andamento acaba ali. Cada Operação termina como DISCARDED e vai para o log, e o que ela segurava volta para o armazenamento.

> [!WARNING] Uma parada de repente é outra história. Se o Mainframe fica sem energia, ou se dois Mainframes disputam a mesma rede, o que as Operações estavam carregando naquele momento se perde ([](jsc:network_identity)). O log de eventos diz o que foi, e quanto. Um servidor pode desligar isso nas configurações.

Sair do mundo não conta como parada. O jogo salva as Operações em andamento, e elas continuam quando o mundo volta. Só que, se o Mainframe ficar fora da parte carregada enquanto o mundo roda por 24 horas, elas são descartadas e vão para o log, e o que seguravam é devolvido. Esse tempo pode ser mudado na configuração do mod.

## Se algo der errado

> [!PROBLEM] Cancelei a Operação, e ela ainda está na lista.
> Ela só termina, como DISCARDED, no tick seguinte. Espere um instante, que a lista se atualiza.

> [!PROBLEM] Minha Operação sumiu quando voltei para o mundo.
> O Mainframe ficou mais de 24 horas de jogo fora da parte carregada do mundo, então descartou ela e anotou no log. Procure lá.

> [!PROBLEM] Itens que estavam no caminho sumiram.
> O Mainframe ficou sem energia, ou encontrou outro Mainframe, enquanto uma Operação carregava eles. A visão Eventos da aba Log diz o que se perdeu. Para não acontecer de novo, dê uma energia mais firme para ele ([](jsc:power_supplies)).

> [!PROBLEM] O log diz "Nenhuma Operação registrada ainda."
> Ele fica vazio até a primeira Operação terminar. Espere uma acabar.

> [!SEE] jsc:operation_states, jsc:network_identity
