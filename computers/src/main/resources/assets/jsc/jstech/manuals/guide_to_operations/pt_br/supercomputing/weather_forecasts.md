---
section: supercomputing
order: 20
icon: jsc:supercomputer_rack
---
# Previsões do tempo

O programa Weather mostra o tempo do mundo vários dias à frente: o céu de cada dia, quando a chuva ou a trovoada chega e vai embora, e qual a certeza da previsão. Até onde vê depende do computador que a calcula.

> [!DEFINE] Previsão
> O tempo que o mundo vai ter, calculado à frente a partir do que o move. Está certa: o que muda é a sua certeza.

> [!DEFINE] Certeza
> A probabilidade de um dia chegar como previsto. A cada dia, um pouco do que está longe ainda pode mudar; por isso, quanto mais longe o dia, menor a certeza.

Table: Até onde vê

| Calculada em | Alcance |
| --- | --- |
| Um computador sozinho | 6 horas à frente |
| Um servidor | 1 dia à frente |
| Um supercomputador, 8 nós | 5 dias à frente |
| Um supercomputador, 48 nós | 10 dias à frente |

A aba Previsão mostra um cartão por dia: o seu número, o desenho do céu, o que ele faz ("Chuva das 09:00 às 16:40") e a certeza. Por baixo, a tabela de alcance marca o que você tem agora. A aba Hoje lista os períodos de hoje e os eventos do mundo que a previsão vê chegar. A aba Configurações diz que supercomputador a calcula, com quantos nós, e se corre sozinho de tantos em tantos minutos; "Correr agora" envia logo um trabalho WEATHER.

Uma previsão feita por um supercomputador fica guardada na rede: todos os computadores dela mostram a mesma previsão até ela acabar, e um site pode mostrar o tempo de hoje a partir dela ([](jsc:top500)).

A trovoada é quando os tridentes com Canalização chamam raios e os creepers ficam carregados: a previsão diz-lhe o dia.

> [!PROBLEM] A janela diz "O tempo está parado".
> O ciclo do tempo do mundo está desligado: o tempo fica como está, e a previsão diz isso.

> [!SEE] jsc:slurry, jsc:supercomputers
