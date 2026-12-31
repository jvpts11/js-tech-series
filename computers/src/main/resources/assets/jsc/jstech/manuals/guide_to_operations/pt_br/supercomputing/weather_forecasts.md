---
section: supercomputing
order: 20
icon: jsc:supercomputer_rack
---
# Previsão do tempo

O programa Weather mostra o tempo do mundo com dias de antecedência: como vai estar o céu em cada dia, a que horas a chuva ou a trovoada começa e termina, e quanta certeza a previsão tem disso. Até onde ele enxerga depende do computador que faz a conta, e ninguém enxerga mais longe do que um supercomputador.

> [!DEFINE] Previsão
> O tempo que o mundo vai ter, calculado antes a partir do que move ele. A previsão está certa: o que muda é quanta certeza ela tem.

> [!DEFINE] Certeza
> A chance de um dia ser como foi previsto. A cada dia, um pouco do que está longe ainda pode mudar, então quanto mais longe o dia, menor a certeza.

Table: Até onde dá para ver

| Quem faz a conta | Alcance |
| --- | --- |
| Um computador sozinho | 6 horas à frente |
| Um servidor | 1 dia à frente |
| Um supercomputador, com 8 nós | 5 dias à frente |
| Um supercomputador, com 48 nós | 10 dias à frente |

Outras quantidades de nós ficam no meio disso, e passar de 48 nós não faz ver mais longe.

## Conseguindo o programa

Nenhum sistema traz o Weather. Procure o DVD dele nas construções abandonadas da era Standard ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)) ou instale pelo Mirror da rede, com o nome weather ([](jsc:programs)). Ele roda no Frames 7 em diante e nas áreas de trabalho dos outros sistemas. É só abrir que ele já mostra o que o seu computador enxerga sozinho, então, para um dia ou menos, você não precisa de mais nada.

## A janela

A aba Previsão mostra um cartão para cada dia: o número dele, o desenho do céu, o que vai acontecer ("Chuva das 09:00 às 16:40") e a certeza. Embaixo, a tabela dos alcances marca quem fez a conta desta previsão, e um supercomputador que usou outra quantidade de nós ganha uma linha só dele. A aba Hoje lista o que o tempo faz hoje e os eventos do mundo que a previsão já vê chegando.

Na aba Configurações, você escolhe como a rede calcula a previsão. Para ver vários dias à frente:

1. Tenha um supercomputador na rede, com os nós ligados ([](jsc:supercomputers)).
2. Nas Configurações, digite quantos nós ele pode usar. Se deixar o nome do supercomputador vazio, vale o primeiro da rede.
3. Aperte Rodar agora. Isso manda um trabalho WEATHER, que leva uns cinco minutos, ou menos se os nós forem rápidos ([](jsc:slurry)). Embaixo dos botões aparece o número do trabalho, ou o motivo de ele não ter sido aceito.
4. Para ter sempre uma previsão nova, ligue Rodar sozinho, escolha de quantos em quantos minutos, e aperte Guardar.

A previsão feita por um supercomputador fica com a rede: todos os computadores dela mostram a mesma, até ela vencer, e um site também pode mostrar o tempo de hoje ([](jsc:top500)).

É na trovoada que os tridentes com Canalização chamam raios e que aparecem creepers carregados, e a previsão diz em que dia isso vai ser.

## Se algo der errado

> [!PROBLEM] A janela diz "O tempo está parado neste mundo".
> O ciclo do tempo do mundo está desligado. O tempo fica como está, e a previsão avisa isso.

> [!PROBLEM] A janela diz "Calculado só neste computador", mas você tem um supercomputador.
> Não há uma previsão dele guardada, ou a última já venceu. Aperte Rodar agora nas Configurações, e não peça mais nós do que a máquina tem.

> [!PROBLEM] Um dia veio diferente da previsão.
> Ele estava longe quando você olhou, e a certeza era baixa. Confira todo dia: quanto mais perto, maior a certeza.

> [!SEE] jsc:slurry, jsc:supercomputers
