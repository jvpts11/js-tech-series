---
section: quantum_computing
order: 20
icon: jsc:qpu_chandelier
---
# O que a rede pede para ele

Você nunca escreve um programa para um computador quântico. É só ligar um na rede e deixar ele gelar ([](jsc:quantum_computer)), que o Mainframe passa a mandar para ele, sozinho, as buscas grandes demais para os próprios planejadores. Cada uma vira uma Operação **OPTIMIZE**: ela aparece no log e no terminal como qualquer outra, e não ocupa nenhuma fila do Mainframe.

> [!DEFINE] OPTIMIZE
> Uma Operação que quem responde é o computador quântico: entre muitas escolhas, qual é a melhor.

Table: O que a rede pede

| Problema | O que ele escolhe | Quando a rede pede |
| --- | --- | --- |
| Plano de craft | Qual receita faz cada coisa que entra em um craft | Quando há cinco receitas ou mais para escolher |
| Rotas dos barramentos | De qual servidor sai cada matéria-prima | Quando o que o craft gasta está em cinco servidores ou mais |
| Ordem da fila | Em que ordem as Operações que estão esperando vão rodar | Quando cinco ou mais estão esperando e não há fila para todas |

## O que você ganha

**Crafts que gastam menos.** Sozinho, o planejador da rede pega a primeira receita que acha para cada coisa. Imagine gravetos, que podem sair das tábuas de oito árvores e do bambu: ele usa o padrão que chegou primeiro, mesmo que custe oito vezes mais. O computador quântico pesa todos juntos, até a última matéria-prima, e o craft tira o mínimo possível do seu armazenamento. Se o motor da sua rede é o NextgreIQL, a resposta entra como mais um plano ao lado dos dele, e ele roda o mais rápido ([](jsc:engines)).

**Itens que chegam mais cedo.** Cada matéria-prima sai do servidor que entrega tudo primeiro.

**Uma fila que anda.** As Operações que estão esperando entram na ordem que deixa a espera menor: primeiro as que têm menos para fazer. As suas prioridades continuam mandando, e uma Operação que já esperou muito continua subindo.

## Quanto custa

Uma busca ocupa o processador por três a oito segundos, conforme o tamanho, e só depois o craft começa. Se o problema não cabe no processador, ele fica com o planejador do Mainframe, como sempre foi.

E se a máquina esquentar no meio da busca? Ela espera 20 segundos. Se não der tempo, o craft segue com o plano que a rede fez sozinha. Um computador quântico nunca trava um craft.

> [!TIP]
> Ensine receitas à rede. O computador quântico só escolhe entre os padrões que os seus Computadores de Crafting guardam, e com um padrão só para cada coisa não há o que escolher.

Para ver ele trabalhando, peça um craft que passe por muitas receitas, como um de gravetos com um padrão para cada tipo de tábua, e abra a aba Operations da janela Rede. Aparece um OPTIMIZE junto com o CRAFT ([](jsc:network_interactor)).

## Se algo der errado

> [!PROBLEM] Nunca aparece nenhum OPTIMIZE.
> Ou a máquina não está ONLINE, ou a Porta de Dados não está ligada na rede, ou nenhum craft seu tem cinco receitas para escolher.

> [!PROBLEM] Um OPTIMIZE falhou, dizendo que o computador não ficou frio e calibrado a tempo.
> Ele esquentou no meio da busca. O craft foi feito mesmo assim, mas vale ver o que parou a máquina ([](jsc:quantum_computer)).

> [!SEE] jsc:quantum_computer, jsc:quizkit, jsc:engines
