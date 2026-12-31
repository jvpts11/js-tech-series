---
section: network_operation
order: 103
icon: jsc:mainframe
---
# Failover

Quando o Mainframe de uma rede apaga, a rede para junto: nada entra, nada sai e nada é craftado. O failover resolve isso com um segundo Mainframe, que fica ligado e de prontidão. Enquanto o dono da rede está lá, o reserva só espera. Se o dono sumir, ele assume a rede no lugar.

```scene
{"balloons": [{"detail": "A tela dele mostra ONLINE.", "number": 1, "part": {"x": 1, "y": 0, "z": 1}, "text": "O Mainframe que comanda a rede"}, {"detail": "Os dois Mainframes ficam ligados ao mesmo segmento.", "number": 2, "part": {"x": 4, "y": 0, "z": 1}, "text": "O cabo do segmento"}, {"detail": "A chave FAILOVER dele está ligada, e a tela mostra EM ESPERA.", "number": 3, "part": {"x": 8, "y": 0, "z": 1}, "text": "O Mainframe reserva"}], "blocks": [{"data": "{VisualFlags:7}", "state": "jsc:mainframe[facing=south,optical=true]", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 5, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 1}, {"data": "{VisualFlags:7}", "state": "jsc:mainframe[facing=south,optical=true]", "x": 8, "y": 0, "z": 1}], "caption": "Dois Mainframes na mesma rede: um comanda, e o outro fica de reserva para assumir. Arraste para ver por trás.", "height": 110}
```

## Montando um reserva

O reserva é um Mainframe completo, então ele precisa de peças, energia e sistema, como o primeiro ([](jsc:mainframes)). Quando assume, ele comanda a rede com o que tem instalado nele. Por isso, instale nele também o motor e o Motor de Automação que você quer usar, e salve nele uma cópia das tarefas, views e procedures que a rede não pode ficar sem ([](jsc:mainframe_services)). Depois, você deve:

1. Clicar no gabinete dele, longe do botão de energia, para abrir a tela de montagem, e ligar a chave FAILOVER. Faça isso antes de passar o cabo: dois Mainframes com a chave desligada na mesma rede são um conflito, e conflito dá prejuízo ([](jsc:network_identity)).
2. Ligar ele por cabo ao mesmo segmento do dono.
3. Ligar o Mainframe e conferir se a tela mostra EM ESPERA.

Só tenha em mente que ligar o FAILOVER acaba com a rede que esse Mainframe tinha, do mesmo jeito que quebrar ele. Uma máquina que vai cobrir a rede de outra não pode ter a sua, senão as duas entrariam em conflito assim que o cabo as juntasse.

A {{table}} mostra os papéis dos Mainframes.

Table: Os papéis dos Mainframes

| Papel | O que faz |
| --- | --- |
| Dono, com o failover desligado | Comanda a rede no segmento dele. |
| `EM ESPERA` | Está ligado e em dia, mas não comanda a rede. |
| Ativo, depois de assumir | Assumiu a rede e agora é ele que comanda. |

## Como a troca acontece

O reserva só assume quando não há nenhum dono funcionando no segmento dele. Mesmo assim, ele espera 60 ticks, que são 3 segundos de jogo, para ter certeza de que o dono sumiu mesmo e dar tempo de ele voltar.

A rede continua com o mesmo nome, o mesmo armazenamento e os mesmos endereços. Já as Operações que o dono estava fazendo quando caiu são descartadas, então peça de novo.

Se houver vários reservas, só um assume: o que está mais a oeste, com o menor X na posição. Os outros continuam esperando. E se a rede não tiver nenhum, um Subframe dela ainda pode assumir ([](jsc:subframes)).

Quando o dono volta, a rede volta para ele, e o reserva retorna à espera. Isso não é conflito: um reserva nunca causa um, só um segundo dono causa. Aliás, a contagem fica salva com o mundo, então fechar e abrir o mundo no meio dela não faz a espera começar do zero.

Quer ver funcionando? Desligue o dono pelo botão de energia. Em 3 segundos, a tela do reserva passa a mostrar ONLINE, e os seus computadores encontram a rede de novo.

O Pakard Hyperdome não tem a chave FAILOVER, porque ele já vem com tudo no mesmo gabinete: um Mainframe e um reserva, em duas partições. Se o sistema dele cair, a segunda partição põe tudo de pé em 5 segundos. Para isso, ela precisa ter um processador e memória só dela.

## Se algo der errado

> [!PROBLEM] O reserva nunca assume.
> Ou existe outro reserva mais a oeste, que vem antes na fila, ou ele não está no segmento do dono, e aí não tem rede nenhuma para cobrir. Veja também se ele está ligado, com energia própria.

> [!PROBLEM] O reserva assumiu, mas as tarefas não rodam mais.
> As tarefas ficam no Mainframe em que foram salvas. Instale o Motor de Automação no reserva também, e salve nele as tarefas que ele tem que rodar ([](jsc:automation_engine)).

> [!PROBLEM] A tela mostra CONFLITO.
> Há dois donos funcionando no mesmo segmento. O reserva não causa isso. Separe os donos ([](jsc:network_identity)).

> [!SEE] jsc:mainframes, jsc:subframes, jsc:network_identity
