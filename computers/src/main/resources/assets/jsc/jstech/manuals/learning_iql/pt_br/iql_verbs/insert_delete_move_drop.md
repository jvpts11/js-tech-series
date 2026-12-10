---
section: iql_verbs
order: 368
---
# INSERT, DELETE, MOVE e DROP

Estes quatro verbos movem itens ou os destroem. INSERT traz itens para dentro da rede. DELETE os envia para fora da rede. MOVE leva itens de um lugar para outro. DROP os destrói. Onde você digitar uma quantidade, ela é um número, ALL ou nada.

Um barramento é um bloco que move itens entre a rede e um baú ou uma máquina ao lado dele. Esse baú ou essa máquina é o inventário externo do barramento ([](jsc:buses)).

A {{table}} mostra os quatro verbos de item.

Table: Os quatro verbos de item

| Verbo | Forma e o que faz |
| --- | --- |
| `INSERT` | INSERT [quantity] item [FROM bus] ou [FROM INVENTORY]. Traz os itens que este computador tem para dentro da rede, os importa de um barramento, ou os tira do que você carrega. |
| `DELETE` | DELETE [quantity] item TO bus. Envia os itens que a rede tem para fora, para um barramento. |
| `MOVE` | MOVE [quantity] item FROM source TO destination, ou MOVE [quantity] item TO INVENTORY. Leva itens entre dois servidores, de e para um barramento, ou deste computador para você. |
| `DROP` | DROP [quantity] item. Destrói os itens que a rede tem. |

## INSERT

Sem FROM, INSERT empurra o que este computador tem para dentro da rede. Com FROM e o nome de um barramento, ele importa desse barramento. O que a rede não consegue guardar volta para o barramento.

Table: As respostas de INSERT

| Resposta | O que significa |
| --- | --- |
| `INSERT queued: <quantity> <item> -> network` | Os itens estão a caminho da rede. |
| `nothing to push` | Não há nada para INSERT empurrar. |
| `this computer holds no <item>` | Este computador não tem o item. Coloque-o neste computador primeiro. |
| `MOVE queued: import from <bus>` | A importação começou. A resposta diz MOVE, embora você tenha digitado INSERT: essa é a forma de dizer da própria rede. |
| `nothing to import from <bus>` | O barramento não tem nada para importar. |
| `the bus '<bus>' touches no inventory` | O barramento não tem nenhum baú ou máquina ao lado para retirar itens. |

### Do seu inventário

Com FROM INVENTORY, o INSERT tira os itens do que você carrega e os põe na rede. Funciona em todo sistema com prompt e cabo de dados, os Vintage incluídos, e só para você, digitando no prompt: um script, um job ou um serviço não tem o inventário de ninguém para tirar.

```iql inventory.iql
INSERT 32 "Piston" FROM INVENTORY
INSERT * FROM INVENTORY
INSERT * FROM INVENTORY WHERE item CONTAINS "ore"
QUERY inventory
```

- Diga o item pelo id, como piston ou minecraft:piston, ou pelo nome que o jogo mostra, entre aspas, como "Oak Log".
- Um item com nome é tirado de onde quer que você o carregue, a hotbar incluída.
- Com *, o INSERT tira tudo menos a hotbar, a armadura e a segunda mão, para as ferramentas à mão ficarem com você.
- Um WHERE fica só com as pilhas que ele aceita, pelas mesmas colunas do QUERY items: item, qty, tag, enchant e name.
- O QUERY inventory lista o que você carrega, uma linha por pilha, com o slot em que ela está. Os slots de 0 a 8 são a hotbar.
- Um barramento chamado inventory é escrito entre aspas, FROM "inventory", e continua sendo um barramento.

A {{table}} mostra as respostas de INSERT FROM INVENTORY.

Table: As respostas de INSERT FROM INVENTORY

| Resposta | O que significa |
| --- | --- |
| `INSERT queued: <quantity> <item> -> network` | Os itens de um tipo estão a caminho da rede. |
| `INSERT queued: <n> items of <n> kinds from your inventory -> network` | Itens de vários tipos estão a caminho. |
| `you carry no <item>` | Você não carrega nenhum do item que disse. |
| `nothing in your inventory to put in; * leaves out the hotbar, the armour and the off hand` | O INSERT * não achou nada fora da hotbar. |
| `nobody is at this machine to take anything from` | Ninguém está digitando neste prompt. |
| `only the player typing at a prompt has an inventory to take from or hand to; a script or a job has none` | Um script, um job ou um estúdio rodou a declaração, não um jogador num prompt. |
| `Only INSERT takes FROM INVENTORY: what you carry goes into the network` | Outro verbo recebeu FROM INVENTORY. |

## DELETE

DELETE envia itens para fora da rede. Ele precisa de TO e do nome de um barramento, e um nome de servidor não é válido ali. Só são enviados os itens que a rede possui, então um segundo DELETE não faz nada quando o estoque acaba. DELETE aceita FROM, mas o ignora.

Table: As respostas de DELETE

| Resposta | O que significa |
| --- | --- |
| `DELETE queued: <quantity> <item>` | Os itens estão a caminho do barramento. |
| `nothing to delete` | A rede não tem nada desse item. |
| `no bus named '<bus>'` | Nenhum barramento tem esse nome na rede. Confira o nome na janela do barramento. |

## MOVE

MOVE precisa de FROM e TO. Entre dois servidores, ele move itens dentro da rede. Um barramento depois de TO envia itens para fora, e um barramento depois de FROM os traz para dentro.

Table: As respostas de MOVE

| Resposta | O que significa |
| --- | --- |
| `MOVE queued: <quantity> <item> -> <bus>` | Os itens estão a caminho desse barramento. |
| `nothing to move` | A origem não tem nada desse item. |
| `nothing to move to <bus>` | A origem não tem nada para enviar a esse barramento. |
| `no server or bus named '<name>'` | Nem um servidor nem um barramento têm esse nome. |
| `the destination server is unavailable` | O destino não pode receber itens agora. |
| `could not start the MOVE` | A rede não iniciou a movimentação. |

### Para o seu inventário

Um SELECT traz itens da rede para o armazenamento próprio deste computador. O MOVE com TO INVENTORY e sem FROM te dá o que este computador tem, então os dois juntos tiram coisas da rede e as põem nas suas mãos. Funciona em todo sistema com prompt e cabo de dados, os Vintage incluídos, e só para você, digitando no prompt.

```iql to_inventory.iql
SELECT 32 oak_planks
MOVE 32 "Oak Planks" TO INVENTORY
MOVE * TO INVENTORY
MOVE * TO INVENTORY WHERE qty > 100
```

- Diga o item pelo id ou pelo nome que o jogo mostra, entre aspas, como no INSERT FROM INVENTORY.
- Com *, o MOVE te dá tudo o que este computador tem.
- Um WHERE fica só com os tipos que ele aceita, pelas colunas do QUERY items.
- Só sai do computador o que cabe no seu inventário. O resto fica no computador, então nada cai no chão.
- É feito na hora, como a janela do terminal faz. A rede não é consultada, então não espera nas filas do Mainframe.
- Os itens da rede nunca vêm direto para você: MOVE ... FROM um servidor TO INVENTORY é recusado. Faça o SELECT antes.
- Fluidos ficam no computador, porque um inventário guarda pilhas.
- Um barramento chamado inventory é escrito entre aspas, TO "inventory", e continua sendo um barramento.

A {{table}} mostra as respostas de MOVE TO INVENTORY.

Table: As respostas de MOVE TO INVENTORY

| Resposta | O que significa |
| --- | --- |
| `MOVE: <quantity> <item> from this computer -> your inventory` | Os itens estão no seu inventário. |
| `MOVE: <n> items of <n> kinds from this computer -> your inventory` | Itens de vários tipos estão no seu inventário. |
| `...; the rest stays here, for want of room` | Seu inventário encheu antes de tudo sair. |
| `your inventory has no room: it stays in this computer` | Seu inventário não tinha espaço para nada. |
| `this computer holds no <item>` | Este computador não tem o item que você disse. Faça o SELECT antes. |
| `this computer holds nothing to hand you; a SELECT brings things here from the network` | O MOVE * não achou nada neste computador. |
| `nobody is at this machine to hand anything to` | Ninguém está digitando neste prompt. |
| `Only MOVE takes TO INVENTORY: what this computer holds comes to you` | Outro verbo recebeu TO INVENTORY. |
| `MOVE ... TO INVENTORY takes from this computer, with no FROM: a SELECT brings things here first` | O MOVE disse um FROM. |

## DROP

> [!WARNING] Um DROP destrói os itens para sempre. Eles saem da rede e não são guardados.

DROP não aceita TO. Ele destrói apenas os itens que a rede tem, então você não pode descartar o que não tem na rede. Ele roda assim que você o digita, sem pergunta, como num banco de dados de verdade. O Management Studio só pergunta antes de um DELETE com ALL.

Table: As respostas de DROP

| Resposta | O que significa |
| --- | --- |
| `DROP queued: <quantity> <item>` | Os itens estão sendo destruídos. |
| `nothing to drop` | A rede não tem nada desse item. |

## Se algo der errado

> [!PROBLEM] DELETE exporta para fora da rede e precisa de um destino TO
> Adicione TO e o nome de um barramento.

> [!PROBLEM] MOVE é interno e precisa de FROM e TO
> Informe a posição de origem depois de FROM, e a posição de destino depois de TO.

> [!PROBLEM] DROP não tem destino TO
> Remova o TO. DROP apenas destrói itens.

> [!PROBLEM] esperava uma posição depois de FROM, recebeu: <text>
> Digite o nome como uma palavra só, sem espaço.

> [!SEE] jsc:buses, jsc:set_bus, jsc:query_and_select
