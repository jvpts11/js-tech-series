---
section: quantum_computing
order: 20
icon: jsc:qpu_chandelier
---
# O que uma rede pede a ele

Você nunca escreve um programa para um computador quântico. Ligue um à sua rede, leve-o ao frio, e o Mainframe manda para ele, sozinho, as buscas grandes demais para os seus próprios planejadores. Cada uma é uma Operação **OPTIMIZE**: você a vê no registro e no terminal como qualquer outra, e ela não ocupa nenhuma fila do Mainframe.

> [!DEFINE] OPTIMIZE
> Uma Operação respondida por um computador quântico: entre muitas escolhas, a melhor.

Table: O que é pedido a ele

| Problema | O que ele escolhe | Quando é pedido |
| --- | --- | --- |
| Plano de craft | Que receita faz cada coisa por que um craft passa | Quando há cinco receitas ou mais para escolher |
| Rotas dos barramentos | De que servidor sai cada matéria-prima | Quando o que o craft consome está em cinco servidores ou mais |
| Ordem da fila | A ordem em que as Operações que esperam vão rodar | Quando cinco ou mais esperam e não há filas para todas |

## O que você ganha com isso

**Um craft que gasta menos.** O planejador da rede pega a primeira receita de cada coisa. Com tábuas de oito árvores e bambu, todos fazendo gravetos, ele pega o padrão que veio primeiro, mesmo que custe oito vezes mais. O computador quântico pesa todos juntos, até o fim da árvore, e o craft tira o mínimo do seu armazenamento. Com o NextgreIQL como motor da rede, a resposta é mais um plano ao lado dos dele, e ele roda o mais rápido ([](jsc:engines)).

**Itens de onde chegam primeiro.** Cada matéria-prima sai do servidor que entrega tudo mais cedo.

**Uma fila que anda.** As Operações que esperam são postas na ordem que deixa a menor espera: as que têm menos a fazer vão primeiro. As suas prioridades continuam acima disso, e uma Operação que esperou muito ainda sobe.

## O que isso custa

Uma busca ocupa o processador de dois a dez segundos, conforme o tamanho, e o craft começa depois dela. Um problema que não cabe no processador fica com o planejador do Mainframe, como sempre foi.

Se a máquina esquenta no meio, a busca espera por ela 20 segundos. Depois o craft segue sem a resposta, com o plano que a rede faz sozinha. Um computador quântico nunca para um craft.

> [!TIP]
> Dê as receitas à rede. Um computador quântico só escolhe entre os padrões que os seus Computadores de Crafting guardam: com um padrão para cada coisa, não há o que escolher.

## Se algo der errado

> [!PROBLEM] Nenhum OPTIMIZE aparece.
> A máquina não está ONLINE, a Porta de Dados não está ligada à rede, ou nenhum craft seu tem cinco receitas para escolher.

> [!PROBLEM] Um OPTIMIZE falhou, dizendo que o computador não ficou frio e calibrado a tempo.
> Ele esquentou durante a busca. O craft foi feito mesmo assim; veja o que parou a máquina ([](jsc:quantum_computer)).

> [!SEE] jsc:quantum_computer, jsc:quizkit, jsc:engines
