---
section: iql_verbs
order: 370
---
# UPDATE com as placas

O UPDATE muda um item que está na rede: funde, encanta, repara, junta com outro ou dá um nome. Quem faz o serviço é uma placa, que fica dentro de um Computador Pessoal ([](jsc:personal_computers)), e é desse computador que você roda a instrução. Cada placa está explicada na página delas ([](jsc:workshop)).

Só as placas do próprio Computador Pessoal mudam itens para a rede. A Placa de Fornalha funde, a Placa de Encantamento encanta, e a Placa de Bigorna repara, junta e dá nome.

```iql name.iql
UPDATE 1 diamond_sword SET NAME 'Old Faithful'
```

Coloque sempre a quantidade, mesmo que seja um item só. Um UPDATE com o nome direto, sem número, serve para outra coisa: mudar as linhas de uma tabela sua ([](jsc:databases_tables)).

A {{table}} mostra as cinco ações do UPDATE.

Table: As cinco ações do UPDATE

| Ação | A placa, e do que ela precisa |
| --- | --- |
| `SMELT` | Placa de Fornalha. O item precisa ser um que funde. Não gasta experiência e não usa WITH. |
| `ENCHANT` | Placa de Encantamento. O item precisa aceitar encantamento. Gasta experiência, e o OFFER escolhe uma das ofertas. |
| `REPAIR` | Placa de Bigorna. O item precisa estar gasto. Gasta experiência, e o WITH pode dizer o material. |
| `COMBINE` | Placa de Bigorna. Gasta experiência, e o WITH diz com qual item juntar. |
| `NAME` | Placa de Bigorna. Gasta experiência, e o nome vai entre aspas, com até 50 caracteres. |

A experiência sai do jogador que mandou a instrução, então precisa ter alguém mandando. A Placa de Crafting Table não tem uma ação de UPDATE, porque para encher uma crafting table com itens da rede já existe o CRAFT ([](jsc:iql_craft)).

O UPDATE precisa de um motor rodando no Mainframe, assim como o CRAFT ([](jsc:iql_engines_overview)).

## ENCHANT e as ofertas

Sem OFFER, o ENCHANT só mostra as três ofertas, e não muda nada. Cada uma traz uma pista do encantamento, o nível que você precisa ter e quantos níveis ela cobra. Para aceitar uma, digite OFFER com 1, 2 ou 3.

```iql enchant.iql
UPDATE 1 diamond_sword SET ENCHANT OFFER 2
```

## Qual cópia, e quantas

Do mesmo item podem existir várias cópias, com desgaste, encantamentos ou nomes diferentes. Sem ORDER BY, o REPAIR pega a mais gasta, e as outras ações pegam a que a rede mais tem. Para escolher a cópia, use um WHERE, como em UPDATE 1 iron_sword SET REPAIR WHERE enchant contains 'Looting'.

Um REPAIR sem WITH usa o material que a rede mais tem.

1. Coloque a placa no Computador Pessoal que vai rodar a instrução.
2. Digite UPDATE, uma quantidade, o item, SET e a ação, como UPDATE 1 iron_sword SET REPAIR.
3. Aperte [[Enter]] e leia a resposta.

A {{table}} mostra as respostas do UPDATE.

Table: As respostas do UPDATE

| Resposta | O que significa |
| --- | --- |
| `UPDATE na fila: <quantidade> <item>, SET <AÇÃO>` | A mudança começou. |
| `As ofertas para o <item>:` | A resposta de um ENCHANT sem OFFER. Embaixo vem uma linha para cada oferta. |
| `a rede não guarda nenhum <item>` | Não tem nenhuma cópia desse item na rede. |
| `não foi possível iniciar o UPDATE` | A rede não começou a mudança. |

O item mudado continua na rede. Para trazer ele para o seu computador, use um SELECT ([](jsc:query_and_select)).

## A energia das baias de um rack

A tabela power tem um UPDATE só dela, para as baias dos racks com PDU. SET on = no desliga todas as baias que passarem pelo WHERE, e SET on = yes liga, do mesmo jeito que os interruptores PWR fariam. Não precisa de placa nenhuma. Num job, isso liga e desliga servidores sozinho, conforme a regra que você criar. Um servidor sem energia no rack, ou com a fonte queimada, não liga, e a resposta conta quantos ficaram assim.

```iql power.iql
UPDATE power SET on = no WHERE server = 'VAULT-01'
```

> [!WARNING] Sem WHERE, a instrução mexe em todas as baias dessas na sua rede, então confira antes com QUERY power.

## A velocidade das máquinas do Create

Com o Create instalado, a tabela create_kinetics também aceita um UPDATE ([](jsc:create)). SET target_speed = 64 coloca em 64 RPM todos os Rotation Speed Controllers que passarem pelo WHERE, e um sinal de menos faz girar para o outro lado. Se passar um bloco que não é um Rotation Speed Controller, como um motor, ele fica como está, e a resposta avisa quantos foram.

```iql kinetics.iql
UPDATE create_kinetics SET target_speed = 64
```

## Se algo der errado

> [!PROBLEM] sintaxe: esperava =, encontrou <palavra>
> Faltou a quantidade, então o UPDATE foi lido como uma mudança numa tabela. Escreva UPDATE 1 e depois o item.

> [!PROBLEM] este computador não tem <nome da placa>
> Coloque essa placa neste Computador Pessoal e rode a instrução de novo.

> [!PROBLEM] só as placas do próprio Computador Pessoal mudam itens para a rede
> Rode a instrução num Computador Pessoal que tenha a placa.

> [!PROBLEM] alguém precisa pedir: a placa faz o trabalho para essa pessoa, como ela faria no bloco
> Rode a instrução você mesmo, num terminal, para a placa trabalhar para você.

> [!PROBLEM] o <item> não funde
> Escolha um item que funde.

> [!PROBLEM] o <item> não aceita encantamento
> Escolha um item que aceite encantamento.

> [!PROBLEM] o <item> não está gasto
> O REPAIR precisa de um item gasto, então escolha outra cópia.

> [!PROBLEM] a rede não guarda nada que conserte o <item>
> Coloque na rede um material que conserte ele, ou diga um depois de WITH.

> [!PROBLEM] COMBINE precisa de WITH e do item que acrescenta
> Coloque WITH e o segundo item.

> [!PROBLEM] um nome tem no máximo 50 caracteres
> Encurte o nome para 50 caracteres ou menos.

> [!PROBLEM] ação desconhecida: <palavra> (esperado SMELT, ENCHANT, REPAIR, COMBINE ou NAME)
> Digite uma das cinco ações.

> [!PROBLEM] nenhuma baia de um rack com PDU nesta rede está assim
> Coloque um PDU no rack, e confira o WHERE antes com QUERY power.

> [!PROBLEM] nenhum bloco do Create que os computadores desta rede leem é assim
> Confira o WHERE antes com QUERY create_kinetics.

> [!SEE] jsc:workshop, jsc:clauses_priority_if_with, jsc:personal_computers, jsc:rack_equipment
