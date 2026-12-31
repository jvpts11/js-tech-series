---
section: iql_limits_and_errors
order: 392
---
# Mensagens de erro e como resolver

Uma recusa é uma mensagem de erro que para a instrução antes de ela rodar. Então, quando você lê uma, nada foi mexido ainda. Leia do começo: as primeiras palavras dizem o que deu errado, e o que está entre < e > é onde entra o seu próprio texto. A maioria começa com "sintaxe:", que quer dizer que o motor não entendeu a instrução, e o motivo vem logo depois.

1. Leia o que vem depois de "sintaxe:", ou a linha inteira, se não tiver essa palavra.
2. Procure nas tabelas abaixo. Elas seguem a ordem de uma instrução: a forma, as partes que faltam, o que a rede responde, e depois as instruções de cada tipo.
3. Leia como resolver, corrija aquela parte e digite a instrução de novo.

No estúdio, uma recusa também sublinha a palavra em que o motor parou de entender ([](jsc:studio_queries)).

## A forma de uma instrução

Estas recusas falam do jeito como a instrução está escrita.

Table: Recusas da forma

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `instrução vazia` | A linha está vazia. Digite uma instrução. |
| `verbo desconhecido: <palavra>` | A primeira palavra não é um verbo. Compare com os verbos deste livro. |
| `token inesperado: <texto>` | Tem uma palavra ou um sinal em um lugar em que a instrução não aceita. Tire, ou use um verbo que aceite. |
| `<PALAVRA> foi dito duas vezes` | Alguma parte aparece duas vezes, como dois WHERE. Junte as condições com AND, ou tire uma. |
| `quantidades em porcentagem ainda não são suportadas: <quantidade>` | Use um número inteiro, ou ALL. |
| `LIMIT usa uma contagem de linhas, não uma porcentagem: <quantidade>` | Depois de LIMIT vai um número inteiro de linhas. |
| `nível de prioridade desconhecido: <palavra> (esperado LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH ou HIGH)` | Use um dos cinco níveis. |
| `DELETE exporta para fora da rede e precisa de um destino TO` | Coloque TO e o nome de um barramento. |
| `MOVE é interno e precisa de FROM e TO` | Coloque o FROM e o TO. |
| `<VERBO> não tem destino TO` | Tire o TO. SELECT, INSERT, DROP e UPDATE não usam. |
| `Só o INSERT aceita FROM INVENTORY: o que você carrega vai para a rede` | Use INSERT para guardar o que você está carregando. |
| `Só o MOVE aceita TO INVENTORY: o que este computador tem vem para você` | Traga os itens para o computador com SELECT, e depois use MOVE com TO INVENTORY. |
| `MOVE ... TO INVENTORY tira deste computador, sem FROM: um SELECT traz as coisas para cá antes` | Tire o FROM, e traga os itens com um SELECT antes. |
| `<PALAVRA> não é válido em uma leitura` | Um QUERY não aceita FROM, TO, IF nem PRIORITY. Coloque o servidor no WHERE, ou escreva a consulta por inteiro, como QUERY * FROM items. |
| `UPDATE precisa de SET e do que a placa deve fazer, depois do item` | Coloque SET e a palavra da ação. |
| `ação desconhecida: <palavra> (esperado SMELT, ENCHANT, REPAIR, COMBINE ou NAME)` | Use uma dessas cinco ações. |
| `uma oferta é 1, 2 ou 3, não <n>` | Use 1, 2 ou 3. |
| `um nome tem no máximo 50 caracteres` | O nome novo, da bigorna, tem que ter 50 caracteres ou menos. |
| `<AÇÃO> não aceita WITH` | Só REPAIR e COMBINE usam WITH, então tire. |
| `COMBINE precisa de WITH e do item que acrescenta` | Coloque WITH e o segundo item. |
| `uma condição aninha no máximo 64 NOTs e parênteses` | Tire alguns NOT ou parênteses. |
| `uma condição compara no máximo 256 coisas` | Diminua a condição. |
| `operador desconhecido: <texto>` | Use um dos operadores do WHERE ([](jsc:query_and_select)). |

Se faltar uma parte, a instrução é recusada com uma destas mensagens. Quando tem outra coisa no lugar, a mensagem termina com "encontrou:" e o que você digitou.

Table: Partes que faltam: esperava

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `esperava um verbo` | Comece com um verbo, como QUERY. |
| `esperava um item` | Depois do verbo vai o id do item, ou o nome dele entre aspas. |
| `esperava um objeto para consultar` | Depois de QUERY vai a tabela, como items. |
| `esperava uma quantidade, encontrou: -5` | Uma quantidade é um número inteiro, de 1 para cima. Para tudo de um item, use ALL. |
| `esperava um local depois de FROM` | Escreva o nome do servidor ou do barramento, entre aspas se tiver espaços. |
| `esperava um local depois de TO` | Escreva o nome do barramento ou do servidor, entre aspas se tiver espaços. |
| `esperava BY` | Depois de ORDER vai BY. |
| `esperava um campo de ordenação depois de ORDER BY` | Depois de ORDER BY vai o nome de um campo. |
| `esperava um nível depois de PRIORITY (LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH, HIGH)` | Depois de PRIORITY vai um dos cinco níveis. |
| `esperava uma contagem de linhas depois de LIMIT` | Depois de LIMIT vai um número inteiro, de 1 para cima. |
| `esperava um nome de campo` | Escreva o nome de um campo, como qty. |
| `esperava um operador de comparação` | Escreva um operador, como = ou >. |
| `esperava um valor` | Depois do operador vai um valor. |
| `esperava uma ação depois de SET (SMELT, ENCHANT, REPAIR, COMBINE, NAME)` | Depois de SET vai uma ação. |
| `esperava uma oferta depois de OFFER (1, 2 ou 3)` | Use 1, 2 ou 3. |
| `esperava um nome entre aspas depois de NAME` | Coloque o nome novo entre aspas. |
| `esperava o nome de um padrão entre aspas depois de PATTERN` | Coloque o nome do padrão entre aspas. |
| `esperava o nome de uma tarefa de backup` | Depois de BACKUP vai o nome da tarefa. |
| `esperava o id de uma operação, como o QUERY operations o mostra, ou *` | Depois de CANCEL, PAUSE, RESUME ou RETRY vai o id. |
| `esperava o nome de uma rede` | Depois de NETWORK vai o nome da outra rede, entre aspas. |
| `esperava o nome de uma trava` | Depois de AS ou de USING LOCK vai o nome da trava. |
| `esperava um tempo, como 30s, 10m ou 2h` | Escreva uma duração. |
| `esperava o nome do padrão` | Escreva o nome do padrão. |
| `esperava uma das entradas do padrão` | Escreva um dos ingredientes do padrão. |
| `esperava o nome do roteador` | Escreva o nome do roteador. |
| `esperava uma lista de itens` | Escreva pelo menos um item ou uma tag. |
| `esperava um número` | Escreva um número inteiro. |

## O que a rede responde

Aqui a instrução está bem escrita, e quem recusa é a própria rede, porque falta alguma coisa que a instrução cita ou de que ela precisa.

Table: Recusas da rede

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `Network Operations Service indisponível` | Não tem nenhum motor rodando no Mainframe. Inicie um ([](jsc:engine_services)). |
| `a rede não tem um Mainframe em execução` | A rede precisa de um Mainframe ligado ([](jsc:mainframes)). |
| `Nenhuma tabela se chama <nome>` | A palavra depois de QUERY não é uma tabela nem uma view. Use uma das tabelas ([](jsc:query_and_select)). |
| `Mais de uma tabela se chama <nome>: escreva o id dela, um de <ids>` | Dois outros mods têm uma tabela com esse nome. Escreva um dos ids da mensagem. |
| `item desconhecido: <nome>` | Esse nome não é um item, ou o WHERE não deixou nenhuma linha dele. Confira os dois. Um ponto e vírgula no fim da linha do prompt também é lido como parte do nome: tire ele. |
| `vários itens usam o nome <nome>: escreva o id do que você quer, um destes: <ids>` | Escreva um dos ids da mensagem. |
| `nada para selecionar` | A rede não tem nada, ou o WHERE não deixou nenhum item. |
| `nenhum servidor chamado '<servidor>'` | Esse servidor não existe. Confira o nome. |
| `nenhum servidor ou barramento chamado '<nome>'` | Nenhum servidor nem barramento tem esse nome. |
| `nenhum barramento chamado '<barramento>'` | Nenhum barramento da rede tem esse nome. |
| `o barramento '<barramento>' não toca em nenhum inventário` | O barramento não está encostado em nenhum baú ou máquina. |
| `só o jogador que digita num prompt tem um inventário de onde tirar ou para onde dar; um script ou um job não tem` | Digite a instrução em um prompt, e não no estúdio, em um arquivo ou em um job. |
| `este computador não contém <item>` | Um INSERT ou um MOVE TO INVENTORY tira do armazenamento deste computador, que não tem esse item. |
| `a rede não guarda nenhum <item>` | A rede não tem nenhum desse item. |
| `nenhum padrão crafta <item>` | Nenhuma receita da rede faz esse item. |
| `este computador não tem <nome da placa>` | Coloque essa placa neste Computador Pessoal. |
| `só as placas do próprio Computador Pessoal mudam itens para a rede` | Rode a instrução em um Computador Pessoal. |
| `alguém precisa pedir: a placa faz o trabalho para essa pessoa, como ela faria no bloco` | Rode a instrução no terminal de um jogador. |
| `o <item> não funde` | Escolha um item que dê para fundir. |
| `o <item> não aceita encantamento` | Escolha um item que aceite encantamento. |
| `o <item> não está gasto` | O REPAIR precisa de um item danificado. |
| `a rede não guarda nada que conserte o <item>` | Coloque o material na rede, ou diga um depois de WITH. |
| `a manutenção só é executada no Mainframe` | Digite o comando no próprio Mainframe. |
| `o motor da rede não guarda views nem procedimentos` | Use um motor que guarde, como o [Midsoft IQL Server](jsc:midsoft_iql_server). |
| `os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe` | Instale o Motor de Automação no Mainframe. |
| `o servidor de destino está indisponível` | O destino não pode receber itens agora. |
| `não foi possível iniciar o SELECT` | A rede não começou o trabalho. Tente de novo, e olhe o histórico dela se continuar ([](jsc:cancelling_and_the_log)). O MOVE e o UPDATE dizem o mesmo, cada um com o seu nome. |
| `nada para travar: a rede não tem <item> livre` | Espere ter algum livre, e então coloque a trava. |
| `<item> já está travado` | A trava já existe. |
| `<item> não está travado` | Não tinha nenhuma trava para tirar. |
| `nenhuma trava chamada <nome> retém algo nesta rede` | O nome depois de USING LOCK está errado, ou essa trava já acabou. O QUERY locks lista todas. |
| `nenhuma operação em andamento combina; o QUERY operations as lista` | O CANCEL não achou nada para parar. A Operação pode já ter terminado. |

## Travas, outras redes e Operações compostas

A {{table}} mostra o que algumas partes dizem quando estão em um verbo que não aceita elas ([](jsc:clauses_priority_if_with), [](jsc:send_receive), [](jsc:composed_operations)).

Table: Recusas de partes e de passos

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `<PALAVRA> só se diz de um LOCK` | AS, FOR e IN MEMORY são do LOCK. Tire a palavra. |
| `<PALAVRA> só se diz de um pedido que pega itens` | WAIT, NOWAIT e SKIP LOCKED precisam de um verbo que pegue itens. CRAFT e RECEIVE não aceitam SKIP LOCKED. |
| `USING LOCK só se diz de um pedido que pega itens` | A mesma coisa, para o USING LOCK. |
| `ON uma máquina e FOR NETWORK só se dizem de um LOCK IN MEMORY` | Coloque IN MEMORY, ou tire os dois. |
| `Para indicar outra rede, escreva ON NETWORK '<nome>'; uma máquina depois de ON só vale para um LOCK IN MEMORY` | Coloque NETWORK antes do nome. |
| `<VERBO> não alcança rede além da sua` | Só SEND, RECEIVE, CRAFT ... ON, QUERY ... ON e COUNT ... ON citam outra rede. |
| `SEND precisa dizer para onde: TO NETWORK 'nome', ou TO AE2, RS ou CREATE` | Coloque TO e a rede. |
| `RECEIVE precisa dizer de onde: FROM NETWORK 'nome', FROM ANY NETWORK, ou FROM AE2, RS ou CREATE` | Coloque FROM e a rede. |
| `a rede de outro mod só aceita SEND, RECEIVE e QUERY` | Leve os itens com SEND ou RECEIVE. |
| `ADDRESS só se diz de um SEND TO CREATE, cujos pacotes levam um endereço na saída` | Tire o ADDRESS. |
| `de uma rede além desta se leem os itens, QUERY items ON ..., e de uma federada também os computadores, QUERY hosts ON NETWORK 'nome'` | De outra rede dá para ler os itens e, se for federada, os computadores. |
| `uma Operação composta aceita no máximo 8 passos` | Divida em duas. |
| `os verbos da frente vão LOCK, FETCH, CRAFT, cada um uma vez, e CRAFT não vai na frente de um CRAFT` | Coloque os verbos nessa ordem. |
| `FETCH traz o que falta para o pedido que vem depois dele, então vai na frente de um: FETCH CRAFT 64 torch` | Escreva o pedido depois do FETCH. Se você só quer trazer itens, use RECEIVE. |
| `<VERBO> não é um passo: ...` | A mensagem lista os verbos que um passo pode ser. |
| `<palavra> não é um tipo de disco: hdd, ssd ou nvme` | Depois de TIER vai um dos três. |

## Ajustes de barramentos, interfaces e redstone

Cada uma destas instruções tem a página dela: [SET BUS](jsc:set_bus), [SET INTERFACE](jsc:set_interface) e [SET REDSTONE](jsc:set_redstone).

Table: Recusas dos ajustes

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `SET BUS precisa do nome do barramento, entre aspas quando tem espaços` | Depois de BUS vai o nome do barramento. |
| `SET BUS precisa de um ajuste: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS ou ACCESS` | Depois do nome vai uma dessas palavras. |
| `um barramento não tem o ajuste <palavra>` | Use um ajuste da tabela do SET BUS. |
| `o barramento <nome> não pode ser ajustado assim: a era ou o tipo dele não tem esse ajuste` | Use um barramento de uma era mais nova, ou ajuste de outro jeito. |
| `não é uma hora do dia: <texto>` | Use uma hora cheia, de 0 a 23. |
| `SET INTERFACE precisa do nome da interface, entre aspas quando tem espaços` | Depois de INTERFACE vai o nome da interface. |
| `SET ROUTER precisa do nome do roteador, entre aspas quando tem espaços` | Depois de ROUTER vai o nome do roteador. |
| `SET INTERFACE precisa de um ajuste: EXCLUSIVE, MAX JOBS ou ROUTE` | Depois do nome vai um desses três. |
| `uma interface não tem o ajuste <palavra>` | Use EXCLUSIVE, MAX JOBS ou ROUTE. |
| `RENAME precisa de TO e do novo nome` | Escreva TO e o nome novo depois do antigo. |
| `SET REDSTONE precisa do nome da interface, entre aspas quando tem espaços` | Depois de REDSTONE vai o nome da interface. |
| `SET REDSTONE precisa de IN, ou de OUT e uma força de 0 a 15` | Coloque IN, ou OUT e um número. |
| `não é uma força de redstone, que vai de 0 a 15: <texto>` | Use um número inteiro de 0 a 15. |

## Instruções salvas, durações e arquivos

Uma view, um procedimento ou um job podem ser recusados na hora de salvar ou na hora de rodar. Já um arquivo é recusado quando o run lê ele.

Table: Mensagens de instruções salvas, durações e arquivos

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `CREATE cria um DATABASE, uma TABLE, uma VIEW, ...` | A palavra depois de CREATE não é nenhuma das que a mensagem lista. Um modelo é criado no Neural Manager, ou treinado. |
| `CREATE <TIPO> precisa de um nome e de um corpo AS` | Escreva o nome, depois AS e a instrução, nessa ordem. O tipo é VIEW, PROCEDURE ou JOB. |
| `esperava AS depois do nome de <TIPO>` | Depois do nome vai AS. |
| `CREATE <TIPO> precisa de um corpo depois de AS` | Depois de AS vai a instrução. |
| `um nome tem no máximo 64 caracteres` | Use um nome mais curto. |
| `CREATE JOB precisa de um gatilho: EVERY <duração> ou WHEN <condição>` | Coloque EVERY e uma duração, ou WHEN e uma condição. |
| `CREATE JOB precisa de um corpo antes do seu gatilho` | A instrução vai antes de EVERY ou WHEN. |
| `o gatilho do CREATE JOB precisa de um valor` | Depois da palavra do gatilho vai a duração ou a condição. |
| `DROP <TIPO> precisa de um nome` | Depois do tipo vai o nome. |
| `EXEC precisa de um nome de procedimento` | Depois de EXEC vai o nome. |
| `não é possível ler o parâmetro <texto>: escreva @nome e o seu tipo, como @min INT` | Cada parâmetro leva uma arroba, um nome e um tipo. |
| `o parâmetro <nome> foi declarado duas vezes` | Dê um nome diferente a cada parâmetro. |
| `o procedimento precisa de um valor para <nome>` | Dê o valor depois de EXEC. |
| `o procedimento não tem o parâmetro <nome>` | Confira o nome depois da arroba. |
| `o procedimento aceita <n> valores, não mais` | Dê menos valores. |
| `<texto> não é um valor do tipo <TIPO> para <nome>` | Dê um valor que sirva para o tipo, como um número inteiro para INT. |
| `WAIT precisa de quanto tempo, como WAIT 30 (segundos), WAIT 100t (ticks) ou WAIT 5m` | Depois de WAIT vai o tempo. |
| `WAIT pausa um procedimento, um gatilho ou um job: aqui não tem nada para pausar` | Coloque o WAIT dentro de um procedimento. |
| `já há procedimentos demais esperando neste Mainframe` | São 256 procedimentos esperando ali. Deixe alguns terminarem antes. |
| `duração vazia` | Escreva uma duração, como 30s. |
| `não é uma duração: <texto>` | Use um número inteiro, com t, s, m ou h depois. Um decimal, como 1.5s, é recusado. |
| `unidade de duração desconhecida '<unidade>' em: <texto>` | As unidades são t, s, m e h. Sem nenhuma, conta em segundos. |
| `a duração precisa ser >= 0: <texto>` | A duração não pode ser negativa. |
| `nenhum view chamado <nome>` | Nenhuma view tem esse nome. |
| `nenhum procedimento chamado <nome>` | Nenhum procedimento tem esse nome. |
| `nenhum job chamado <nome>` | Nenhum job tem esse nome. |
| `o procedimento <nome> parou no comando <n>: <erro>` | Corrija a instrução que falhou e rode o EXEC de novo. |
| `recursão do IQL funda demais (um procedimento, uma view ou um gatilho que roda a si mesmo?)` | Uma instrução salva está rodando a si mesma. Desfaça essa volta. |
| `o IQL parou depois de 4096 instruções num só pedido (procedimentos rodando outros vezes demais?)` | Diminua a quantidade de instruções dos procedimentos. |
| `o IF não se cumpriu, então o <VERBO> não foi executado` | Isso não é uma falha: a condição do IF era falsa. Confira o valor do campo que ela compara. |
| `<arquivo>: erro de sintaxe em '<instrução>': <motivo>` | Uma instrução do arquivo está escrita errado. Nada roda até você corrigir. |
| `<arquivo>: só é possível executar arquivos .iql (recebido .<ext>)` | Só roda arquivo que termina em .iql. Mude o nome dele. |
| `<arquivo>: nada para executar` | O arquivo não tem nenhuma instrução. |

O comando run lê um arquivo como o ISMS lê: o ponto e vírgula termina uma instrução, e se o arquivo não tiver nenhum, cada linha é uma. Linhas vazias, e o que vem depois de dois traços, são puladas. O arquivo para na primeira instrução que falhar, e as de cima já rodaram. Mas ele é lido inteiro antes: um erro de sintaxe em qualquer lugar faz com que nada rode.

## Consultas escritas por inteiro

Uma consulta com FROM, como QUERY item, price FROM prices, tem regras próprias ([](jsc:databases_tables)). A {{table}} mostra o que elas recusam.

Table: Recusas de uma consulta por inteiro

| A mensagem | O que significa, e como resolver |
| --- | --- |
| `esperava <o quê>, encontrou <texto>` | A consulta para de fazer sentido nesse texto. Olhe logo antes dele: falta uma vírgula ou uma palavra, ou ficou um parêntese aberto. |
| `um texto entre aspas ficou aberto` | Feche as aspas. |
| `não há tabela <nome>` | O banco que você está usando não tem nenhuma tabela nem view com esse nome. |
| `a view <nome> roda uma instrução que não lê linhas, então não pode ir depois de FROM` | Ali só vai a view de um QUERY. Uma view que faz craft ou move itens não devolve tabela nenhuma. |
| `não há coluna <nome>` | Confira o nome da coluna. Um texto precisa de aspas, senão é lido como coluna. |
| `a coluna <nome> está em mais de uma tabela: nomeie-a com a sua tabela, como t.<nome>` | Coloque antes da coluna o nome da tabela, ou a letra que você deu a ela. |
| `não há função <nome>` | Use uma das funções de um QUERY. |
| `<FUNÇÃO> soma um grupo: vai nas colunas ou no HAVING, não no WHERE` | Passe essa condição do WHERE para o HAVING. |
| `TOP é do Midsoft IQL Server; este motor limita com LIMIT` | Escreva LIMIT e o número no fim. |
| `FETCH FIRST é do Prophet Database; este motor limita com LIMIT` | Escreva LIMIT e o número no fim. |
| `uma subconsulta usada como valor deu mais de uma linha` | Coloque LIMIT 1 na subconsulta, ou use IN. |
| `uma divisão por zero` | Alguma linha tem zero no número por que você divide. Tire ela com WHERE. |
| `a consulta lê mais de <n> linhas: restrinja-a com WHERE` | As tabelas que você juntou formam linhas demais. Filtre antes, ou junte por uma coluna que diferencie as linhas. |
| `a consulta compara demais, parou depois de <n> passos: restrinja com WHERE, ou junte menos linhas` | A mesma coisa, contada em comparações. |
| `as subconsultas não vão mais fundo do que 16` | Coloque menos consultas uma dentro da outra. |

Os outros tamanhos que uma consulta não pode passar estão em [Limites](jsc:iql_limits).

## Bancos de dados, tabelas e linhas

As recusas sobre bancos de dados vêm com um número, do jeito que o motor que está rodando numera: Msg 208 no Midsoft IQL Server, ERRO 1146 no Prophet YourIQL, ORA-00942 no Prophet Database, e só ERRO no NextgreIQL. A {{table}} mostra os três números nessa ordem.

Table: Recusas de bancos de dados

| A mensagem | Números | O que significa, e como resolver |
| --- | --- | --- |
| `O banco de dados '<nome>' não existe. Verifique se o nome foi escrito corretamente.` | 911, 1049, 1918 | Confira o nome. O QUERY tables mostra os bancos e as tabelas deles. |
| `O banco de dados '<nome>' já existe. Escolha outro nome de banco de dados.` | 1801, 1007, 1543 | Use outro nome. |
| `<servidor> não é um servidor desta rede em execução.` | 5009, 1105, 1119 | Confira o nome, e ligue o servidor. |
| `<servidor> é o último servidor em que o master escreve: não pode ser dado a um banco de dados.` | 5014, 1105, 1119 | Coloque mais um servidor na rede antes. |
| `O banco de dados '<nome>' não conseguiu escrever os seus arquivos: <servidor> <motivo>.` | nenhum | Ela cita cada servidor que falhou e o que falta nele. Resolva isso, ou escolha outros servidores depois do ON. |
| `<servidor> não tem sistema instalado, então não guarda arquivos: instale um nele ou escolha outro servidor.` | nenhum | Um servidor sem sistema não guarda nada novo, nem itens nem arquivos. Faça o que ela diz. |
| `Nenhum servidor desta rede tem um sistema instalado para guardar os arquivos do banco de dados: instale um em algum servidor.` | nenhum | Instale um sistema em um dos servidores. |
| `O banco de dados '<nome>' não pode ser aberto: o seu arquivo em <servidor> está ausente, e fica Recovery Pending até ele voltar.` | 945, 1812, 1157 | Ligue esse servidor, ou coloque ele de volta. |
| `Não é possível descartar o banco de dados 'master' porque é um banco de dados de sistema.` | 3708, 1044, 1031 | O master fica, e as tabelas do sistema dele também. |
| `<nome> guarda <n> itens em <tabelas>. ...` | 3730, 3730, 2449 | Tire os itens do jeito que a mensagem mostra, ou coloque WITH ITEMS para destruir tudo. |
| `Nome de objeto inválido '<tabela>'.` | 208, 1146, 942 | Confira o nome, e o banco que você está usando. |
| `Já existe um objeto chamado '<nome>' no banco de dados.` | 2714, 1050, 955 | Use outro nome, ou apague o antigo com DROP. |
| `<tabela> é uma tabela de sistema: só muda pelo mundo.` | 4405, 1288, 1031 | Ninguém escreve nela. Crie uma tabela sua. |
| `<tabela> guarda itens: as suas linhas só mudam por INSERT, MOVE, SELECT e DROP de itens.` | 4406, 1471, 1732 | Use os verbos de itens ([](jsc:databases_items)). |
| `Nome de coluna inválido '<coluna>'.` | 207, 1054, 904 | Confira o nome da coluna. |
| `<coluna> faz parte da chave primária e não pode ser removida.` | 5074, 1829, 12992 | Deixe a coluna, ou crie a tabela de novo. |
| `O nome da coluna ou o número de valores fornecidos não corresponde às <n> colunas da tabela.` | 213, 1136, 947 | Dê um valor para cada coluna, ou diga quais está preenchendo. |
| `A conversão falhou para um valor dado à coluna <coluna>.` | 245, 1366, 1722 | Dê um valor do tipo da coluna. |
| `Não é possível inserir o valor NULL na coluna '<coluna>'; a coluna não admite nulos.` | 515, 1048, 1400 | Dê um valor para essa coluna. |
| `Violação da restrição PRIMARY KEY (<valor>). Não é possível inserir uma chave duplicada.` | 2627, 1062, 1 | Já tem uma linha com essa chave. Use UPDATE nela. |
| `Violação da restrição UNIQUE KEY (<valor>). Não é possível inserir uma chave duplicada.` | 2627, 1062, 1 | Outra linha já tem esse valor. Use outro. |
| `SELECT tira itens da rede; para ler linhas, use QUERY.` | 4100, 1064, 900 | Troque SELECT por QUERY. |
| `A solicitação não tem um BEGIN TRANSACTION correspondente.` | 3902, 1399, 1086 | Digite BEGIN TRANSACTION antes. |
| `Já há uma transação aberta: faça COMMIT ou ROLLBACK dela primeiro.` | 3903, 1400, 1453 | Termine a que está aberta. |
| `<VERBO> move itens de verdade e não pode ser desfeito: nenhum verbo de itens dentro de uma transação.` | 3910, 1568, 1453 | Digite COMMIT ou ROLLBACK, e só então peça os itens. |
| `A instrução <INSTRUÇÃO> não é permitida dentro de uma transação: faça COMMIT ou ROLLBACK dela primeiro.` | 226, 1568, 1453 | A mesma coisa, para essa instrução. |
| `Não é possível descartar o gatilho '<nome>' porque ele não existe.` | 3701, 1360, 4080 | Confira o nome do gatilho. |
| `A instrução foi desfeita, porque <motivo>` | 3609, 1442, 4088 | Um gatilho da tabela falhou. Corrija ele, ou apague. |

## Instruções que mostram o próprio formato

Algumas instruções têm um formato só delas, e a recusa já mostra como ele é: digite de novo do jeito que a mensagem ensina. São elas o RUN, para Operações de outros mods ([](jsc:iql_run)), o UPDATE power, para as baias de um rack, o SET ROTATION, o SET UPLINK, o ORDER e o UPDATE de create_trains, create_schedule e create_kinetics, para o mod Create ([](jsc:create)), e SAMPLE, TRAIN, INFER, LOAD e UNLOAD, para inteligência artificial ([](jsc:ai_statements)).

## Se algo der errado

> [!PROBLEM] A mensagem que apareceu não está nestas tabelas.
> Olhe só a parte antes das primeiras aspas ou dos dois-pontos, porque o resto é o seu próprio texto. Se ela vier de uma Operação que terminou, e não do prompt, veja como um craft ou outra Operação pode falhar ([](jsc:when_a_craft_goes_wrong), [](jsc:operation_states)).

> [!PROBLEM] item desconhecido: <nome>
> Confira como o nome está escrito, e depois se o WHERE deixa passar a linha que você quer.

> [!SEE] jsc:iql_limits, jsc:query_and_select, jsc:iql_engines_overview
