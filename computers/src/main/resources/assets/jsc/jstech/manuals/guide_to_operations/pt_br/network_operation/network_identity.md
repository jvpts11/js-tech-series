---
section: network_operation
order: 102
icon: jsc:mainframe
---
# Identidade de rede, conflitos e o fim de uma rede

Toda rede tem uma identidade, que é o que diferencia ela de todas as outras. Você nunca precisa digitar isso, e a rede só mostra uma forma curta dela, em cima das abas do Gerenciador de Rede, no Mainframe ([](jsc:network_manager)). O que importa mesmo é uma regra: para cada rede, um Mainframe comandando.

Um Mainframe que ainda não tem rede cria uma só dele. Já um Mainframe que você liga a um segmento que é de uma rede entra nessa rede. Segmento, aqui, são todos os cabos que se encontram em um Mainframe, porque ele junta todos em um só.

A {{table}} ajuda a entender o que a tela de montagem de um Mainframe está dizendo.

Table: Palavras na tela do Mainframe

| Palavra | O que significa |
| --- | --- |
| `ONLINE` | O Mainframe está funcionando. |
| `OFFLINE` | A montagem não é válida, então ele não pode funcionar. |
| `PRONTO` | A montagem está certa, só que ele ainda não foi ligado. |
| `LIMITADO` | Ele funciona, mas está quente demais e fica mais lento ([](jsc:cooling)). |
| `EM ESPERA` | Ele é um reserva de failover, esperando ([](jsc:failover)). |
| `CONFLITO` | A rede está em conflito. Aparece em vermelho. |
| `VINCULADO` | O Mainframe está em uma rede. |
| `--` | O Mainframe não tem rede. |

## Dois Mainframes na mesma rede

Dois Mainframes funcionando no mesmo segmento são um conflito. A rede para, os dois deixam de comandar, e ela só volta quando você separa um do outro. Só conta como rival um Mainframe ligado e com a função de dono: um desligado não conta, e um reserva ou um Subframe também não.

> [!WARNING] Um conflito custa caro: o que as Operações estavam carregando naquele momento se perde, e um décimo de tudo o que as duas redes guardam se corrompe, nos servidores e na parte pública dos Computadores Pessoais. Rodar o Defrag em cada disco traz a maior parte de volta ([](jsc:corruption_and_the_defrag)).

Então, antes de juntar duas redes com um cabo, ou de ligar um segundo Mainframe na sua, decida o que ele vai ser: um reserva ([](jsc:failover)), um Subframe ([](jsc:subframes)) ou o Mainframe de uma rede separada, que trabalha com a primeira por meio de gateways ([](jsc:wan_gateways)). O dono do servidor pode desligar esse prejuízo no jscomputers-server.toml, com network_conflict, em [item_loss].

Quando um conflito começa, aparece no chat "[J's Computers] NETWORK_CONFLICT: dois Mainframes compartilham uma rede perto de" e a posição do Mainframe. Quando termina, aparece "[J's Computers] Conflito de rede resolvido perto de" e a posição.

Assim que o segundo Mainframe sai do segmento, o que ficou volta a comandar a rede, e o conflito acaba.

## Quando uma rede acaba

Se você quebra o último Mainframe de uma rede, ela acaba: a identidade, o nome, os endereços e os domínios dela ficam livres. O armazenamento não vai a lugar nenhum, e os servidores continuam com os arquivos deles. Quando você coloca um Mainframe novo no lugar, ele cria uma rede nova, que encontra tudo isso. Ela só vem com outro nome e outros endereços, então mude o nome se quiser o antigo de volta. Desligar o Mainframe é diferente: a rede continua existindo, os dados é que param de passar por ele.

## O nome da rede

O nome de uma rede é só dela no servidor inteiro, nunca há duas com o mesmo. Você escolhe o nome em Renomear..., no Gerenciador de Rede, ou com net name "um nome" no prompt do Mainframe, e ele pode ter até 32 letras. Se tentar usar um que já é de outra rede, a caixa Renomear rede avisa e diz qual é.

> [!DEFINE] Failover
> Um Mainframe que cobre o dono da rede e assume quando ele some.

> [!DEFINE] Reserva
> Um Mainframe de failover que espera, ligado e pronto, sem comandar a rede.

## Se algo der errado

> [!PROBLEM] A tela diz CONFLITO, e os dois Mainframes param.
> Dois Mainframes estão no mesmo segmento. Tire o cabo que junta os dois, para cada rede ficar com um Mainframe só. Depois, rode o Defrag nos discos das duas redes ([](jsc:corruption_and_the_defrag)).

> [!PROBLEM] Sumiram itens depois de um conflito.
> Os que estavam a caminho se perderam, e o log de eventos diz quais foram. Já os corrompidos continuam nos discos, esperando o Defrag ([](jsc:network_manager)).

> [!PROBLEM] A rede sumiu depois que você quebrou um Mainframe.
> Ele era o último da rede, então ela acabou. Coloque um Mainframe novo: ele cria uma rede nova, que encontra o armazenamento e os arquivos dos servidores. Mude o nome dela se quiser o antigo de volta.

> [!PROBLEM] Ao mudar o nome da rede, aparece que ele já está em uso.
> Outra rede do servidor tem esse nome. Escolha outro, ou mude o nome daquela primeiro.

> [!SEE] jsc:failover, jsc:network_manager, jsc:corruption_and_the_defrag
