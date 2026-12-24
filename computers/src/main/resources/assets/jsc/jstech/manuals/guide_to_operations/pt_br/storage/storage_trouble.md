---
section: storage
order: 123
icon: jsc:vaultis_array_pcie3
---
# Quando o armazenamento dá problema

O armazenamento só dá problema de alguns jeitos, e o jogo sempre diz qual foi. Quando uma [Operação](jsc:what_operations_are) não consegue terminar o trabalho todo, o status dela aparece no Gerenciador de Rede ([](jsc:network_manager)): "parcial" se ela fez uma parte, "falhou" se não fez nada, e "bloqueada" se cansou de esperar.

Cada Operação reserva os itens que vai pegar, e se outra precisar dos mesmos itens, ela espera a vez. Nas mensagens abaixo, onde está escrito <item> aparece o nome do item.

## Operações na rede

Table: Mensagens de uma Operação

| Mensagem | O que significa, e o que fazer |
| --- | --- |
| "a rede não tinha mais espaço para <item>" | Não coube tudo. Coloque mais discos ou servidores na rede. |
| "não havia mais espaço para <item> no destino" | O lugar para onde você mandou os itens está cheio: o seu inventário, o armazenamento local de um computador ou um baú. Abra espaço lá. |
| "a rede não tem armazenamento ligado para <item>: os servidores dela estão apagados ou saíram" | Não tem nenhum servidor com discos na rede. Leve energia ao rack, ligue a baia do servidor e confira o cabo ([](jsc:storage_servers)). |
| "a rede não tinha <item> suficiente armazenado" | A rede tinha menos do que você pediu. Guarde mais desse item, ou peça menos. |
| "outra Operação estava segurando o <item> de que ela precisava" | Outra Operação reservou os itens que esta precisa. Espere ela acabar, ou cancele ([](jsc:cancelling_and_the_log)). |
| "pegou os <número> <item> que estavam livres; outras Operações retinham o resto" | Uma parte dos itens estava reservada. Peça o resto de novo quando as outras Operações terminarem. |

## Barramentos e inventários

Table: Mensagens de um barramento e de um inventário

| Mensagem | O que significa, e o que fazer |
| --- | --- |
| "o baú está cheio" | O inventário está sem espaço. Tire alguns itens dele. |
| "em nenhuma rede" | O cabo do barramento não está numa rede. Ligue ele a uma ([](jsc:data_cables)). |
| "nenhum inventário à frente" | O barramento não está encostado em nada. Coloque ele num cabo de dados ao lado de um inventário. |
| SOB DEMANDA, com "Só se move enquanto o seu cabo tiver sinal de redstone" | O barramento só trabalha quando o cabo dele tem sinal. Leve um sinal de redstone até o cabo, ou mude o modo do barramento. |

## Discos e racks

Table: Mensagens sobre discos e RAID

| Mensagem | O que significa, e o que fazer |
| --- | --- |
| "precisa de <número> discos" | O servidor tem menos discos do que esse modo RAID precisa, então o Setup dele não aceita o modo. Coloque mais discos e escolha o modo de novo ([](jsc:raid_arrays)). |
| "<modo> DEGRADADO" | O array perdeu discos, mas continua entregando os itens. Coloque um disco novo na baia ([](jsc:raid_arrays)). |
| "<modo> COM FALHA" | Faltam mais discos do que esse modo aguenta perder, então o array não oferece espaço nenhum. Coloque os discos que faltam de volta. |
| "RECONSTR. <número>%" | Um disco novo está entrando no array. Enquanto isso o array continua entregando os itens, um quarto mais devagar. |
| "Bloqueado - o chassi não fornece cabeamento para este slot" | Nesse slot não vai disco. Use outro. |

> [!WARNING] Tirar qualquer disco de um array RAID 0 apaga os dados de todos os discos dele. O RAID 0 não guarda uma segunda cópia de nada.

Já se você tirar um disco de um array RAID 1 ou RAID 5, os itens dele ficam nos outros discos, até onde couberem. O array continua funcionando enquanto espera um disco novo, e se reconstrói quando esse disco entra na baia ([](jsc:raid_arrays)).

## O espaço de um disco

A descrição de um disco diz quanto cabe nele, na linha "Contém", em itens ou em milibaldes de fluido. Quando ele já guarda alguma coisa, aparece uma linha que começa com "Usado", com quanto está ocupado e quantos tipos de coisa tem ali. A quantidade de itens que cabe depende da era do disco, além do tamanho ([](jsc:items_as_data)). Para ver a rede inteira, olhe o medidor ARMAZENAMENTO do programa Rede ([](jsc:network_interactor)).

## Se algo der errado

> [!PROBLEM] Uma Operação diz "a rede não tinha mais espaço para <item>".
> Coloque mais discos ou servidores. Num disco maior cabem mais itens, e os discos das eras mais novas têm mais megabytes.

> [!PROBLEM] Itens que você guardou sumiram da rede.
> Os itens de um disco só aparecem enquanto o servidor dele está na rede, então veja primeiro se o rack tem energia, se a baia do servidor está ligada e se o cabo está inteiro. Se só uma parte sumiu, pode ser que um disco esteja corrompido: Este Computador e a Análise de Armazenamento mostram quanto, e o Defrag traz de volta o que conseguir ([](jsc:corruption_and_the_defrag)).

> [!PROBLEM] Um barramento não move nada.
> Ou o filtro dele não deixa nada passar, ou ele está em SOB DEMANDA sem sinal de redstone no cabo, ou não está em rede nenhuma. Confira um por um.

> [!PROBLEM] Um arquivo não cabe, e o computador diz "Espaço livre insuficiente".
> Apague arquivos que você não usa, ou coloque um disco maior.

> [!PROBLEM] Ao instalar um sistema, aparece "O disco de destino não tem espaço para <sistema> (<número> MB necessários)."
> Use um disco maior. O número é o espaço que o sistema precisa, em megabytes (MB).

> [!SEE] jsc:local_storage, jsc:external_storage_bus, jsc:raid_arrays, jsc:disks
