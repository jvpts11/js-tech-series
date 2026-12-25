---
section: iql_verbs
order: 368
---
# INSERT, DELETE, MOVE e DROP

Estes quatro verbos levam itens de um lugar para outro, ou acabam com eles. O INSERT coloca itens na rede. O DELETE manda itens para fora dela. O MOVE leva de um lugar para outro. O DROP destrói. Onde vai uma quantidade, você pode colocar um número, ALL ou nada, e nada quer dizer tudo.

Um barramento é um bloco que leva itens entre a rede e o baú ou a máquina que está encostada nele. Esse baú ou essa máquina é o inventário externo do barramento ([](jsc:buses)). Você chama ele pelo nome que deu na janela dele.

A {{table}} mostra os quatro verbos.

Table: Os quatro verbos de item

| Verbo | Como se escreve, e o que faz |
| --- | --- |
| `INSERT` | INSERT [quantidade] item [FROM barramento] ou [FROM INVENTORY]. Coloca na rede o que este computador tem, o que está no barramento, ou o que você está carregando. |
| `DELETE` | DELETE [quantidade] item TO barramento. Manda itens da rede para fora, por um barramento. |
| `MOVE` | MOVE [quantidade] item FROM origem TO destino, ou MOVE [quantidade] item TO INVENTORY. Leva itens entre dois servidores, de um barramento ou para ele, ou deste computador para você. |
| `DROP` | DROP [quantidade] item. Destrói itens que a rede tem. |

Um asterisco no lugar do item quer dizer todos os tipos de item, até 256 tipos por instrução. Ele funciona nos quatro, só que no INSERT precisa vir com um FROM.

## INSERT

Sem FROM, o INSERT pega um item que este computador tem e coloca na rede. Com FROM e o nome de um barramento, ele importa o que está naquele barramento. O que não couber na rede volta para o barramento.

Se nenhum barramento tiver o nome que você digitou, o INSERT é recusado e nada sai do lugar. Depois do FROM também pode ir o nome deste computador: aí ele pega o que está aqui, como se não tivesse FROM. LOCAL quer dizer a mesma coisa. INSERT * FROM LOCAL devolve para a rede tudo o que este computador tem, e com um WHERE vão só os tipos que baterem com ele.

Table: As respostas do INSERT

| Resposta | O que significa |
| --- | --- |
| `INSERT enfileirado: <quantidade> <item> -> rede` | Os itens estão indo para a rede. |
| `INSERT enfileirado: <n> itens de <n> tipos deste computador -> rede` | Tudo o que este computador tem está indo para a rede. |
| `nada para enviar` | O INSERT não tem o que colocar na rede. |
| `este computador não contém <item>` | Este computador não tem esse item. Traga ele para cá primeiro. |
| `MOVE enfileirado: importar de <barramento>` | A importação começou. A resposta fala em MOVE, embora você tenha digitado INSERT, porque é assim que a rede chama isso. |
| `nada para importar de <barramento>` | O barramento não tem nada para importar. |
| `o barramento '<barramento>' não toca em nenhum inventário` | Não tem nenhum baú ou máquina encostada no barramento. |
| `nenhum barramento chamado '<barramento>'` | Nenhum barramento da rede tem esse nome. Confira na janela dele. |

### Do seu inventário

Com FROM INVENTORY, o INSERT pega os itens que você está carregando e coloca na rede. Funciona em qualquer sistema com prompt e cabo de dados, até nos da era Vintage, mas só para você, digitando no prompt. Um script, um job ou um serviço não têm um inventário de onde tirar.

```iql inventory.iql
INSERT 32 "Piston" FROM INVENTORY
INSERT * FROM INVENTORY
INSERT * FROM INVENTORY WHERE item CONTAINS "ore"
QUERY inventory
```

- Diga o item pelo id, como piston ou minecraft:piston, ou pelo nome que o jogo mostra, entre aspas, como "Oak Log".
- Quando você diz qual é o item, ele sai de onde estiver, até da hotbar.
- Com *, o INSERT leva tudo menos a hotbar, a armadura e o que está na segunda mão, então as suas ferramentas ficam com você.
- Um WHERE deixa passar só alguns stacks, pelas mesmas colunas da QUERY items: item, qty, tag, enchant e name.
- QUERY inventory mostra o que você carrega, um stack por linha, com o slot dele. Os slots de 0 a 8 são a hotbar.
- Se você tiver um barramento chamado inventory, escreva o nome entre aspas, FROM "inventory", e ele continua sendo o barramento.

A {{table}} mostra as respostas do INSERT FROM INVENTORY.

Table: As respostas do INSERT FROM INVENTORY

| Resposta | O que significa |
| --- | --- |
| `INSERT enfileirado: <quantidade> <item> -> rede` | Os itens, de um tipo só, estão indo para a rede. |
| `INSERT enfileirado: <n> itens de <n> tipos do seu inventário -> rede` | Itens de vários tipos estão indo para a rede. |
| `você não carrega nenhum <item>` | Você não tem com você o item que pediu. |
| `nada no seu inventário para pôr; o * deixa de fora a hotbar, a armadura e a segunda mão` | O INSERT * não achou nada fora da hotbar. |
| `ninguém está nesta máquina para retirar algo` | Não tem ninguém digitando neste prompt. |
| `só o jogador que digita num prompt tem um inventário de onde tirar ou para onde dar; um script ou um job não tem` | Quem rodou a instrução foi um script, um job ou um estúdio, e não um jogador num prompt. |
| `Só o INSERT aceita FROM INVENTORY: o que você carrega vai para a rede` | Você usou FROM INVENTORY com outro verbo. |

## DELETE

O DELETE manda itens para fora da rede. Ele precisa de TO e do nome de um barramento, e ali não vale o nome de um servidor. Só sai o que a rede tem, então um segundo DELETE não faz nada depois que o estoque acaba. O DELETE até aceita um FROM, mas ignora.

Table: As respostas do DELETE

| Resposta | O que significa |
| --- | --- |
| `DELETE enfileirado: <quantidade> <item>` | Os itens estão saindo pelo barramento. |
| `nada para delete` | A rede não tem nada desse item. |
| `nenhum barramento chamado '<barramento>'` | Nenhum barramento da rede tem esse nome. Confira o nome na janela dele. |

## MOVE

O MOVE precisa dos dois, FROM e TO. Entre dois servidores, ele troca os itens de lugar dentro da rede. Com um barramento depois do TO, os itens saem da rede. Com um barramento depois do FROM, eles entram, e as respostas são as mesmas do INSERT. Com um barramento de cada lado, os itens entram por um e saem pelo outro.

Quando um lado é um barramento, escreva items no outro para falar da rede inteira, como em MOVE 64 coal FROM items TO oven. Se você escrever o nome de um servidor depois do FROM, só sai o que está naquele servidor. E um WHERE, um ORDER BY ou um LIMIT escolhe entre o que a origem tem, seja ela qual for: MOVE * FROM chest TO items WHERE qty > 64 só traz os tipos de item de que o baú tem mais de 64.

Table: As respostas do MOVE

| Resposta | O que significa |
| --- | --- |
| `MOVE enfileirado: <quantidade> <item> <servidor> -> <servidor>` | Os itens estão indo de um servidor para o outro. |
| `MOVE enfileirado: <quantidade> <item> -> <barramento>` | Os itens estão indo para esse barramento. |
| `nada para mover` | A origem não tem nada desse item. |
| `nada para mover para <barramento>` | A origem não tem nada para mandar para esse barramento. |
| `nenhum servidor ou barramento chamado '<nome>'` | Nem um servidor nem um barramento tem esse nome. |
| `o servidor de destino está indisponível` | O destino não pode receber itens agora. |
| `não foi possível iniciar o MOVE` | A rede não começou o movimento. |

O MOVE também mexe nas tabelas de itens dos seus bancos de dados ([](jsc:databases_items)), e manda itens para outra rede com TO NETWORK, do mesmo jeito que o SEND ([](jsc:send_receive)).

### Para o seu inventário

Um SELECT traz itens da rede para o armazenamento deste computador. Já o MOVE com TO INVENTORY, sem FROM, entrega para você o que este computador tem. Usando os dois, um depois do outro, as coisas saem da rede e chegam na sua mão. Funciona em qualquer sistema com prompt e cabo de dados, até nos da era Vintage, mas só para você, digitando no prompt.

```iql to_inventory.iql
SELECT 32 oak_planks
MOVE 32 "Oak Planks" TO INVENTORY
MOVE * TO INVENTORY
MOVE * TO INVENTORY WHERE qty > 100
```

- Diga o item pelo id ou pelo nome que o jogo mostra, entre aspas, como no INSERT FROM INVENTORY.
- Com *, o MOVE entrega tudo o que este computador tem.
- Um WHERE deixa passar só alguns tipos, pelas colunas da QUERY items.
- Só sai do computador o que cabe no seu inventário. O resto fica no computador, então nada cai no chão.
- Acontece na hora, como na janela do terminal. A rede nem fica sabendo, então não tem espera nas filas do Mainframe.
- Os itens da rede nunca vêm direto para você: MOVE ... FROM um servidor TO INVENTORY é recusado. Faça um SELECT antes.
- Fluidos ficam no computador, porque no inventário só cabem stacks.
- Se você tiver um barramento chamado inventory, escreva o nome entre aspas, TO "inventory", e ele continua sendo o barramento.

A {{table}} mostra as respostas do MOVE TO INVENTORY.

Table: As respostas do MOVE TO INVENTORY

| Resposta | O que significa |
| --- | --- |
| `MOVE: <quantidade> <item> deste computador -> seu inventário` | Os itens estão no seu inventário. |
| `MOVE: <n> itens de <n> tipos deste computador -> seu inventário` | Itens de vários tipos estão no seu inventário. |
| `...; o resto fica aqui, por falta de espaço` | O seu inventário encheu antes de sair tudo. |
| `seu inventário não tem espaço: fica neste computador` | Não coube nada no seu inventário. |
| `este computador não contém <item>` | Este computador não tem o item que você pediu. Faça um SELECT antes. |
| `este computador não tem nada para te dar; um SELECT traz as coisas da rede para cá` | O MOVE * não achou nada neste computador. |
| `ninguém está nesta máquina para receber alguma coisa` | Não tem ninguém digitando neste prompt. |
| `Só o MOVE aceita TO INVENTORY: o que este computador tem vem para você` | Você usou TO INVENTORY com outro verbo. |
| `MOVE ... TO INVENTORY tira deste computador, sem FROM: um SELECT traz as coisas para cá antes` | Você colocou um FROM no MOVE. |

## DROP

> [!WARNING] Um DROP destrói os itens de vez. Eles saem da rede e não ficam guardados em lugar nenhum.

O DROP não aceita TO. Ele só destrói o que está na rede, então não dá para jogar fora o que você não guardou nela. E ele roda assim que você digita, sem perguntar nada, como num banco de dados de verdade: um DROP * acaba com todos os tipos de item que a rede tem. O Management Studio só pergunta antes de um DELETE com ALL.

Table: As respostas do DROP

| Resposta | O que significa |
| --- | --- |
| `DROP enfileirado: <quantidade> <item>` | Os itens estão sendo destruídos. |
| `nada para drop` | A rede não tem nada desse item. |

## Se algo der errado

> [!PROBLEM] DELETE exporta para fora da rede e precisa de um destino TO
> Coloque TO e o nome de um barramento.

> [!PROBLEM] MOVE é interno e precisa de FROM e TO
> Depois do FROM vai o lugar de onde os itens saem, e depois do TO, o lugar para onde eles vão.

> [!PROBLEM] DROP não tem destino TO
> Tire o TO. O DROP só destrói.

> [!PROBLEM] item desconhecido: \*
> O INSERT só aceita o asterisco junto com um FROM. Diga qual é o item, ou escreva INSERT * FROM LOCAL, FROM INVENTORY, ou FROM e um barramento.

> [!PROBLEM] token inesperado: <palavra>
> Um nome de duas palavras precisa de aspas, como em FROM 'Main Storage'.

> [!SEE] jsc:buses, jsc:set_bus, jsc:query_and_select
