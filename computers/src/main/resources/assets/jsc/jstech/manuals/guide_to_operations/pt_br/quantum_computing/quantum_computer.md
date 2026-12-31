---
section: quantum_computing
order: 10
icon: jsc:quantum_computer
covers: [jsc:quantum_computer, jsc:qpu_chandelier, jsc:qpu_dilution_refrigerator, jsc:qpu_control_electronics]
---
# O computador quântico

Um processador comum testa as escolhas de um problema uma por uma. Um computador quântico testa todas ao mesmo tempo. Na sua rede, ele acha o jeito mais barato de fazer um craft grande, o servidor que entrega os itens mais cedo e a melhor ordem para a fila ([](jsc:quantum_work)), e até a chave de uma carteira ([](jsc:quizkit)). Ele é da era Exa, e tudo funciona sem ele: ele não destrava nada, só deixa uma rede grande melhor.

O seu é uma máquina de blocos, com 3 de largura, 4 de altura e 3 de profundidade: um candelabro dourado dentro de uma caixa de vidro, com o processador da IMB pendurado embaixo e as máquinas que gelam ele em volta.

> [!DEFINE] Qubit lógico
> Um bit quântico em que um programa pode confiar. Cada um é feito de muitos qubits reais que conferem uns aos outros e vão consertando os erros. Quanto mais qubits lógicos um processador tem, maior o problema que ele aceita.

> [!DEFINE] Limite de portas
> Quantos passos um processador dá antes que os erros que ele não conseguiu consertar estraguem a resposta. Um problema que precisa de mais do que isso não cabe nele.

```multiblock
id: jsc:quantum_computer
caption: O computador quântico, montado
height: 180
```

## Montando

Você vai precisar dos blocos dele, de um módulo de processador, de energia, de água fria com um lugar para onde mandar ela quente, de 60 mB de hélio e de um cabo de dados. Os blocos e os módulos são feitos na Bancada de Eletrônica Exa ([](jsc:electronics_workbench)), o console é feito em uma crafting table, e as portas são as mesmas das outras máquinas ([](jsc:building_chain_machines)).

1. Monte ele com os blocos, usando qualquer vidro na caixa, e coloque o bloco Computador Quântico, que é o console, embaixo, na frente. A máquina se forma sozinha quando o último bloco entra no lugar. Na dúvida, o Projetor de Estruturas mostra onde vai cada um ([](jscore:structure_projector)).
2. Ligue as cinco portas, que ficam atrás, como está explicado abaixo.
3. Segure um módulo de processador da IMB e clique com o botão direito no console. O módulo fica pendurado no candelabro.
4. Aperte ENERGIA no console e espere uns seis minutos, até aparecer ONLINE.

Para tirar o módulo, desligue a máquina, agache e clique com o botão direito de mão vazia. Só que abrir o criostato esquenta tudo, então o próximo processador começa da temperatura ambiente.

```table
{"caption": "Os processadores da IMB e quantas escolhas cada um aguenta em um problema", "heads": ["Módulo", "Qubits lógicos", "Escolhas", "Consumo"], "rows": [[{"words": "IMB Kookaburra"}, {"words": "24"}, {"words": "7"}, {"amount": 25000, "unit": "W"}], [{"words": "IMB Cockatoo"}, {"words": "48"}, {"words": "10"}, {"amount": 30000, "unit": "W"}], [{"words": "IMB Starling"}, {"words": "200"}, {"words": "21"}, {"amount": 60000, "unit": "W"}], [{"words": "IMB Kestrel"}, {"words": "630"}, {"words": "38"}, {"amount": 90000, "unit": "W"}], [{"words": "IMB Blue Jay"}, {"words": "2.000"}, {"words": "69"}, {"amount": 150000, "unit": "W"}], [{"words": "IMB Peregrine"}, {"words": "4.000"}, {"words": "92"}, {"amount": 220000, "unit": "W"}], [{"words": "IMB Albatross"}, {"words": "8.000"}, {"words": "124"}, {"amount": 320000, "unit": "W"}]]}
```

## As portas

Todas ficam atrás. Embaixo entram a água fria e a energia e sai a água quente, e um bloco acima ficam o cabo de dados e o hélio.

Table: O que vai em cada porta

| Porta | O que ela recebe |
| --- | --- |
| Entrada de Líquido | Água Fria, um millibucket por segundo para cada quilowatt que ele consome. Para começar, use um balde de água nela |
| Saída de Líquido | Devolve essa água como Água Quente. Um Dry Cooler ou uma Torre de Resfriamento esfria ela de novo, e os processadores maiores precisam de mais de um ([](jsc:liquid_cooling)) |
| Entrada de Energia | Energia |
| Entrada de Gás | 60 mB de hélio, uma vez só: é a mistura do refrigerador, e ela fica dentro dele. Quem faz o hélio, devagar, é a Unidade de Separação de Ar ([](jsc:chemistry_machines)). Ele chega por um cano ou num Cilindro de Gás: agachado, use o cilindro na porta para esvaziar ele ali |
| Porta de Dados | Um Cabo HBW ou um cabo de fibra da sua rede |

## Gelando ele

Um processador quântico trabalha a uns 10 milésimos de grau acima do zero absoluto. Quando você aperta ENERGIA, o Refrigerador de Diluição leva cinco minutos para chegar lá, e depois o processador passa mais um minuto sendo calibrado. Enquanto isso não acaba, ele não aceita nenhum problema.

Enquanto resfria, ele gasta quase toda a energia da tabela. Para continuar frio, gasta seis décimos dela, e quando está resolvendo alguma coisa, gasta tudo.

Se faltar energia, água fria ou lugar para a água quente, ele começa a esquentar, e em dez minutos volta à temperatura ambiente. Depois precisa resfriar de novo o tanto que esquentou e ser calibrado do zero: basta um segundo sem uma dessas coisas para perder a calibração inteira. O que já foi pedido a ele fica esperando.

## O console

Clique nele com o botão direito para ver o criostato, com a temperatura de cada prato, os qubits e as portas do processador, quanto hélio há na mistura e quanto a máquina está consumindo. Embaixo ficam os problemas em que ele está trabalhando. CALIBRAR começa a calibração do zero. As luzes acendem para o frio, a eletrônica de controle e a rede. Na própria máquina, a luz ciano quer dizer que ele está pronto, e a âmbar, que está resfriando.

> [!NOTE]
> A chave LINHA HÉLIO fica apagada: o hélio líquido, que resfria mais rápido e com menos energia, vem com o J's Industrial.

## Como fazer

Os três blocos próprios dele são feitos na Bancada de Eletrônica Exa, e o console sai de um deles com um Terminal de Máquina:

```recipes
type: jsc:exa_electronics
making: jsc:qpu_chandelier
```

```recipes
type: jsc:exa_electronics
making: jsc:qpu_dilution_refrigerator
```

```recipes
type: jsc:exa_electronics
making: jsc:qpu_control_electronics
```

```recipes
type: minecraft:crafting
making: jsc:quantum_computer
```

## Se algo der errado

> [!PROBLEM] O console diz SEM HÉLIO.
> A mistura não está completa. Ele precisa receber 60 mB de hélio pela Entrada de Gás, uma vez só. Confira se há um cano de gás trazendo ele da máquina que faz.

> [!PROBLEM] Ele diz SEM ÁGUA, mas a água fria está chegando.
> A água quente não tem para onde ir. Ligue a Saída de Líquido em um Dry Cooler ou em uma Torre de Resfriamento.

> [!PROBLEM] Ele diz NÃO MONTADO ou SEM QPU.
> NÃO MONTADO é um bloco faltando ou fora do lugar: compare com o que o Projetor de Estruturas mostra. SEM QPU quer dizer que não há módulo no candelabro.

> [!PROBLEM] Ele diz TENSÃO, FUSÍVEL, DANIFICADO ou REDSTONE.
> Alguma coisa não deixa a energia chegar nele, e a linha embaixo do título diz o que ele quer: uma linha de baixa tensão, um fusível novo, um kit de reparo, ou que você tire o sinal de redstone que está parando ele.

> [!PROBLEM] Ele nunca chega a ONLINE.
> De vez em quando alguma coisa falha por um instante, e a calibração recomeça. Olhe a energia primeiro: uma linha que não dá conta por um segundo já basta.

> [!SEE] jsc:quantum_work, jsc:quizkit, jsc:liquid_cooling, jsc:chemistry_machines
