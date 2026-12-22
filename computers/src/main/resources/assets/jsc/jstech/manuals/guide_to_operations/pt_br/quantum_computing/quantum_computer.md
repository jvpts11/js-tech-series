---
section: quantum_computing
order: 10
icon: jsc:quantum_computer
covers: [jsc:quantum_computer, jsc:qpu_chandelier, jsc:qpu_dilution_refrigerator, jsc:qpu_control_electronics]
---
# O computador quântico

Um computador quântico experimenta todas as escolhas de um problema ao mesmo tempo, enquanto um processador as experimenta uma depois da outra. O seu é uma máquina de blocos, com 3 de largura, 4 de altura e 3 de profundidade: um candelabro dourado numa caixa de vidro, com o processador da IMB pendurado no pé e a maquinaria do frio em volta.

> [!DEFINE] Qubit lógico
> Um bit quântico com que um programa pode contar. Cada um é feito de muitos qubits reais que conferem uns aos outros, e assim os erros são consertados enquanto ele trabalha. Os qubits lógicos de um processador dizem o tamanho do problema que ele aceita.

> [!DEFINE] Limite de portas
> Quantos passos um processador dá antes que os erros que ele não conseguiu consertar estraguem a resposta. Um problema que precisa de mais do que isso não cabe.

```multiblock
id: jsc:quantum_computer
caption: O computador quântico, montado
height: 180
```

## Como montar

Monte-o com os blocos dele, qualquer vidro na caixa, e ponha o bloco Computador Quântico, o console, no pé da frente. Ele se forma sozinho quando todos os blocos estão no lugar. O Projetor de Estruturas mostra onde vai cada um.

Segure um módulo de processador da IMB e clique com o botão direito no console para pendurá-lo no candelabro. Com a máquina desligada, agache-se e clique com o botão direito de mão vazia para tirá-lo de volta.

```table
{"caption": "Os processadores da IMB e o máximo de escolhas que cada um pesa num problema", "heads": ["Módulo", "Qubits lógicos", "Escolhas", "Consumo"], "rows": [[{"words": "IMB Kookaburra"}, {"words": "24"}, {"words": "7"}, {"amount": 25000, "unit": "W"}], [{"words": "IMB Cockatoo"}, {"words": "48"}, {"words": "10"}, {"amount": 30000, "unit": "W"}], [{"words": "IMB Starling"}, {"words": "200"}, {"words": "21"}, {"amount": 60000, "unit": "W"}], [{"words": "IMB Kestrel"}, {"words": "630"}, {"words": "38"}, {"amount": 90000, "unit": "W"}], [{"words": "IMB Blue Jay"}, {"words": "2.000"}, {"words": "69"}, {"amount": 150000, "unit": "W"}], [{"words": "IMB Peregrine"}, {"words": "4.000"}, {"words": "92"}, {"amount": 220000, "unit": "W"}], [{"words": "IMB Albatross"}, {"words": "8.000"}, {"words": "124"}, {"amount": 320000, "unit": "W"}]]}
```

## As portas

Ficam todas atrás: água fria entrando, energia e água quente saindo ao longo do pé, o cabo de dados e o hélio um bloco acima.

Table: O que vai em cada porta

| Porta | O que ela recebe |
| --- | --- |
| Entrada de Líquido | Água Fria, um millibucket por segundo para cada quilowatt que ele consome |
| Saída de Líquido | Devolve essa água como Água Quente: um Dry Cooler ou uma Torre de Resfriamento a esfria de novo, e os processadores maiores pedem mais de um ([](jsc:liquid_cooling)) |
| Entrada de Energia | Energia |
| Entrada de Gás | 60 mB de hélio, uma vez só: a mistura do refrigerador, que fica nele. A Unidade de Separação de Ar o produz, devagar ([](jsc:chemistry_machines)) |
| Porta de Dados | Um Cabo HBW ou um cabo de fibra da sua rede |

## Chegar ao frio

Um processador quântico trabalha a uns 10 milésimos de grau acima do zero absoluto. Aperte ENERGIA e o Refrigerador de Diluição o leva até lá em cinco minutos; depois o processador é calibrado por mais um. Até as duas coisas acabarem, ele não aceita nenhum problema.

Ele consome quase toda a energia enquanto resfria, seis décimos dela para continuar frio, e toda ela enquanto resolve alguma coisa.

Sem energia, sem água fria ou sem lugar para mandar a água quente, ele esquenta: dez minutos do frio até a temperatura ambiente. Depois tem de resfriar de novo o tanto que esquentou, e ser calibrado do começo. O que foi pedido a ele espera enquanto isso.

## O console

Clique nele com o botão direito para ver o criostato com a temperatura de cada prato, os qubits e as portas do processador, quanto hélio a mistura tem e quanto a máquina consome. Embaixo ficam os problemas em que ele trabalha. CALIBRAR recomeça a calibração. As luzes acendem para o frio, a eletrônica de controle e a rede; na própria máquina, uma luz ciano quer dizer pronto e uma âmbar, resfriando.

> [!NOTE]
> A chave LINHA HÉLIO fica apagada: o hélio líquido, para resfriar mais rápido com menos energia, chega com o J's Industrial.

## Se algo der errado

> [!PROBLEM] O console diz SEM HÉLIO.
> A mistura não está completa. Ele recebe 60 mB de hélio pela Entrada de Gás uma vez só; confira se um cano de gás o traz da máquina que o produz.

> [!PROBLEM] Ele diz SEM ÁGUA, embora a água fria chegue.
> A água quente não tem para onde ir. Ligue a Saída de Líquido a um Dry Cooler ou a uma Torre de Resfriamento.

> [!PROBLEM] Ele nunca chega a ONLINE.
> Alguma coisa o interrompe por um instante de vez em quando, e a cada vez ele é calibrado de novo. Olhe primeiro a energia: uma linha que falha por um segundo já basta.

> [!SEE] jsc:quantum_work, jsc:quizkit, jsc:liquid_cooling, jsc:chemistry_machines
