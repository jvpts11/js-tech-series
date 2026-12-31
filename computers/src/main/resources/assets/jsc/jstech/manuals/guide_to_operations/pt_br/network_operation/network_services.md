---
section: network_operation
order: 106
icon: jsc:server
---
# Serviços em um servidor

O que um servidor de rack faz pela rede depende dos serviços instalados nele. O hardware decide quanto ele consegue guardar, e os serviços decidem a função dele. É você que escolhe quais cada servidor roda, e um servidor sem nenhum continua guardando os itens da rede nos discos.

Um serviço só responde com a máquina dele ligada: desligou o servidor, os serviços param junto. E cada servidor tem a sua própria lista ([](jsc:server_racks)).

A {{table}} mostra os serviços que existem.

Table: Os serviços de um servidor

| Serviço | O que faz | Era |
| --- | --- | --- |
| Balanceador de Carga | Espalha o que é gravado pelos discos do servidor, em vez de encher um depois do outro. | Legacy |
| Serviço de Backup | Faz o backup da rede em uma Biblioteca de Fitas ou no disco de outro servidor, e devolve o que se perdeu ([](jsc:backups)). | Legacy |
| Pool de Mineração | Minera Teracoin com os mineradores da rede juntos, e divide cada bloco conforme o trabalho de cada um ([](jsc:mining_pools)). | Transition |
| Pool de Staking | Junta o Ethera de quem tem menos de 32 ETA em validadores, e divide as recompensas ([](jsc:staking)). | Transition |
| Cache Preditivo | Deixa na memória os itens mais procurados do servidor e reduz a latência de leitura em 15%, ou em 20% com um modelo de previsão carregado. | Standard |
| Monitor de Integridade | Lê tudo de novo depois que um disco é trocado com o servidor ligado, para o índice da rede não ficar na dúvida. | Standard |
| Compressor de Dados | Aperta os itens: cabe um quinto a mais nos discos, mas cada leitura demora dois ticks a mais. | Standard |
| Serviço de Mensagens | Guarda as contas, as salas e as conversas do Messenger ([](jsc:messenger)). | Standard |
| KnotHub | Guarda o código em que a rede está trabalhando, revisão por revisão ([](jsc:knot_and_knothub)). | Standard |
| Soundfoundry Server | Transmite o catálogo de músicas para todos os Soundfoundry da rede ([](jsc:soundfoundry)). | Standard |
| OpenSouk | Um site de compra e venda, com itens e arquivos por Teracoin ([](jsc:opensouk)). | Standard |

Outros serviços rodam em um servidor como rodariam em qualquer computador com o sistema deles. É o caso do Mirror Server ([](jsc:mirror)), dos sites ([](jsc:websites)) e dos contêineres ([](jsc:containers_and_helmsman)).

## Instalando um serviço

Os serviços da tabela só podem ser instalados em um servidor montado em um rack, nunca em um Computador Pessoal ou no Mainframe. E, como qualquer computador, o servidor precisa ter um sistema antes ([](jsc:installing)). Depois, você deve:

1. Chegar na tela do servidor. Pode ser por um monitor ligado ao rack, usando o KVM Switch para escolher o servidor quando houver vários ([](jsc:kvm_switch)), ou pelo Controle Remoto, de qualquer computador da rede com área de trabalho ([](jsc:remote_control)).
2. Instalar o serviço ali como qualquer outro programa ([](jsc:programs)): pelo disco, em uma unidade ligada ao rack, ou pelo nome, se a rede tiver um Mirror.
3. Deixar o servidor ligado. Daí em diante, o serviço roda sempre que o servidor estiver funcionando.

Table: Quem faz cada serviço, e o nome dele no prompt

| Serviço | Quem faz | Nome |
| --- | --- | --- |
| Balanceador de Carga | JSC Technologies | `loadbal` |
| Serviço de Backup | Vaultis | `backupsvc` |
| Pool de Mineração | Blockwright | `miningpool` |
| Pool de Staking | Blockwright | `stakingpool` |
| Cache Preditivo | Vaultis | `predcache` |
| Monitor de Integridade | Vaultis | `integrity` |
| Compressor de Dados | Vaultis | `datacomp` |
| Serviço de Mensagens | Midsoft | `msgsvc` |
| KnotHub | Daylight Foundation | `knothub` |
| Soundfoundry Server | Voidsoft | `sfserver` |
| OpenSouk | nenhum | `opensouk` |

## Os serviços do armazenamento

Quatro deles mudam o jeito como o servidor guarda os seus itens.

O Cache Preditivo reduz a latência de leitura do servidor em 15%. Com um modelo de previsão escolhido nas Propriedades dele e carregado na máquina, passa a 20% ([](jsc:ai_forecasts)). Uma leitura nunca leva menos de um tick, e se o servidor tiver também uma placa de cache de leitura, os dois cortes se somam.

> [!DEFINE] Cache Preditivo
> O serviço que deixa prontos na memória os itens mais procurados de um servidor, para você ler 15% mais rápido.

O Monitor de Integridade faz diferença quando você tira um disco com o servidor ligado. Sem ele, o índice da rede deixa de confiar no que aquele servidor tem, até alguém reconstruir o índice com o comando reindex. Com ele, tudo é lido de novo depois da troca, e o índice não fica na dúvida.

> [!DEFINE] Monitor de Integridade
> O serviço que lê de novo os discos de um servidor depois que você troca um, para o índice da rede continuar confiando nele.

O Balanceador de Carga decide em que disco os itens novos vão parar. Normalmente, o servidor enche um disco e só depois passa para o próximo. Com o serviço, cada gravação vai para o disco mais vazio, então nenhum fica lotado enquanto os outros estão sem nada.

> [!DEFINE] Balanceador de Carga
> O serviço que manda cada gravação para o disco mais vazio do servidor, em vez de encher um disco de cada vez.

O Compressor de Dados aperta os itens, e com isso cabe um quinto a mais nos discos. O preço é a demora: cada leitura espera dois ticks a mais. Em um disco rígido, que já é lento, isso quase não aparece e vale a pena. Em um NVMe, que é rápido, a espera triplica. A etiqueta dos discos continua a mesma, porque o espaço vem do tamanho de cada item, então não estranhe se um disco comprimido, fora do servidor, aparecer com mais do que cabe nele.

> [!DEFINE] Compressor de Dados
> O serviço que faz caber um quinto a mais de itens nos discos de um servidor, em troca de dois ticks a mais em cada leitura.

## Se algo der errado

> [!PROBLEM] Um serviço não responde.
> O servidor dele está desligado. Ligue.

> [!PROBLEM] O índice diz que um servidor não está confirmado depois que você trocou um disco com ele ligado.
> Esse servidor não tem o Monitor de Integridade. Instale nele, ou reconstrua o índice com o comando reindex.

> [!PROBLEM] A instalação diz que o serviço só instala em um servidor em um rack.
> Você está em outro tipo de computador. Assuma um servidor do rack pelo Controle Remoto, ou chegue nele pelo monitor do rack, e instale ali.

> [!SEE] jsc:server_racks, jsc:mainframe_services, jsc:programs
