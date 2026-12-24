---
section: network_operation
order: 104
icon: jsc:monitor
---
# O Gerenciador de Rede

O Gerenciador de Rede é a sala de controle da rede: ele mostra todas as máquinas dela, o que a rede está fazendo e o que deu errado. É um programa de área de trabalho, e só roda no Mainframe, então é nele que você abre. Em nenhum outro computador ele funciona.

Não precisa instalar nada. Ele já vem no Frames, do XP em diante, nas áreas de trabalho do Linux (KDE Plasma, GNOME e Cinnamon), no CDE e no Quince OS X e nos sistemas depois dele. O MC-NET e os outros sistemas sem área de trabalho não têm. Coloque no Mainframe um dos que têm, e clique no ícone do Gerenciador de Rede no monitor ligado à placa de vídeo dele ([](jsc:monitors)).

Em cima das abas fica a linha da rede, com o nome, o id e quantos nós ela tem. Em Renomear... você escolhe o nome, que é como o Interator de Rede, o BorderLink e o Wi-Fi chamam ela. Digitar net name "um nome" no prompt do Mainframe dá no mesmo ([](jsc:network_identity)).

A {{table}} mostra as nove abas. Se a janela for estreita demais para todas, as setas no fim da fileira trazem as outras.

Table: As nove abas

| Aba | O que mostra |
| --- | --- |
| Dispositivos | Todos os nós que a rede conhece, com o tipo, a ligação, se estão online ou offline e há quanto tempo estão ligados. |
| Endereçamento | Os endereços e hostnames dos computadores ([](jsc:addresses)), os nomes e domínios ([](jsc:names_and_domains)), as portas abertas para outras redes ([](jsc:ports_and_forwarding)) e os certificados ([](jsc:web_and_certificates)). |
| Processos | As Operações em andamento, uma por linha. Clicar em uma abre os estágios dela, a prioridade, que você pode mudar, e os botões Fechar e Cancelar. |
| Hardware | A capacidade de orquestração, as filas paralelas, o buffer de RAM e o armazenamento da rede; quantos computadores de cada tipo existem, contando os nós dos seus supercomputadores; e as ligações, com a mais lenta em uso. |
| Mapa | A rede desenhada: as máquinas como ícones, com um anel que mostra o estado, e os cabos com o tráfego deles, em Hierarquia ou em Planta. |
| Log | Duas visões, escolhidas no alto. Em Operations, as Operações registradas, com filtros por tipo, por quem pediu e por período. Em Eventos, o que aconteceu com cada máquina da rede, do mais novo para o mais antigo. |
| Estatísticas | Quantas Operações de cada tipo terminaram na última hora, no último dia ou nos últimos 7 dias, quanto esperaram e quanto levaram, o pico do dia e a capacidade usada. |
| Serviços | Os motores e serviços do Mainframe, e os passos para trocar de motor ([](jsc:mainframe_services)). |
| Sem fio | O Wi-Fi da rede, com o nome, a senha e se ele pede a senha, e todos os access points dela ([](jsc:wireless)). |

```drawing jsc:desktop 97 O Gerenciador de Rede na aba Sem fio.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":360,"h":220,"example":"wireless"}],"zoom":1.25}
```

## Quando uma máquina fica sem ligação

Um nó que perdeu a ligação aparece destacado na aba Dispositivos, e a linha embaixo da lista explica o motivo: ou o trecho de cabo passou do alcance, e ela diz de quanto, ou a fibra dobra, e ela diz em que bloco. Para um computador no Wi-Fi, a mesma linha conta qual das duas pontas está segurando a velocidade. Sumiu uma máquina da rede? É aqui que você olha primeiro ([](jsc:data_cables)).

## O Mapa

No Mapa, cada máquina é um ícone com um anel em volta, e a cor do anel diz como ela está: verde no ar, âmbar ocupada, vermelho fora do ar, cinza desligada. Um anel vermelho com CONFLITO DE NOME avisa de dois computadores com o mesmo nome. Cada uma aparece pendurada, pelo cabo, no que liga ela à rede: o Mainframe, um roteador óptico ou a seção de datacenter do rack dela. Os cabos têm a cor da linha deles, e os pontinhos que andam por eles são o tráfego, que vai do verde ao vermelho conforme a máquina fica ocupada.

Em Hierarquia, a rede vira uma árvore que começa no Mainframe. Em Planta, cada máquina fica onde ela está no mundo, vista de cima. As seções de datacenter e os roteadores são grupos: um clique abre, outro fecha. As redes federadas aparecem como nuvens, depois dos gateways WAN delas. Arraste para andar pelo Mapa, use a roda do mouse para o zoom e aperte Enquadrar para ver a rede inteira. O minimapa no canto mostra em que parte você está.

Clique em uma máquina para ver os detalhes no painel do lado: endereço, estado, carga do processador, memória e ligação. Se você tiver óculos AR com você, a opção Levar meus óculos AR até aqui, logo abaixo, faz eles mostrarem o caminho até ela ([](jsc:ar_glasses)). A busca apaga um pouco as máquinas cujo nome não combina com o que você digitou, a legenda lista os cabos em uso e as cores do tráfego, e a linha de baixo conta as máquinas e os grupos fechados. Em um Monitor Holográfico, o Mapa vira um volume no ar, e uma máquina pode ser vista peça por peça.

Quando há Subframes emprestando memória, o botão Índice, em cima do Mapa, mostra como o índice da rede está dividido entre eles e o Mainframe. Cada parte diz de que letra a que letra vão os tipos de item dela e quantas linhas tem, e cada ligação mostra o salto que uma consulta paga por ali, em milissegundos do mundo. Clique em uma parte para ver, à direita, as linhas, a memória, os núcleos que ela acrescenta, a ligação e a fatia das consultas que cai nela. Se alguma estiver no cabo mais lento, o nome aparece em âmbar ([](jsc:databases_weight)).

## Os eventos da rede

A visão Eventos, na aba Log, é o diário da rede, separado das Operações. Cada linha traz a hora, um nível, a máquina e o que aconteceu.

Table: Os níveis do log de eventos

| Nível | O que significa |
| --- | --- |
| `INFO` | Algo que aconteceu, como uma máquina ligada ou desligada. |
| `WARN` | Algo que merece atenção, como um evento do mundo previsto ou em curso. |
| `ERROR` | Algo que deu errado, como dois Mainframes na mesma rede ou uma máquina que ficou sem energia. |

Você pode filtrar por três listas: o nível, a máquina (ou a própria rede) e o período, da última hora até tudo o que existe. Imprimir manda o que está na tela para a impressora do computador, e Exportar grava em um arquivo de texto em um disco do Mainframe, um evento por linha.

Ficam guardados os últimos sete dias, até 2.000 eventos. Passando disso, os mais antigos dão lugar aos novos.

## As Operações e as estatísticas

A aba Processos lista o que a rede está fazendo agora. Cada Operação tem a prioridade dela e mostra quanto já moveu ([](jsc:what_operations_are)).

Na aba Log, a visão Operations lista as que o Mainframe já registrou, com a hora em que cada uma terminou, o id, o que era, o estado e quem pediu. Dá para filtrar pelo tipo (com CRAFT, você tem o histórico dos seus crafts), por quem pediu e pelo período, e Imprimir também funciona aqui.

A aba Estatísticas mostra o período que você escolher: a última hora, o último dia ou os últimos 7 dias do jogo. Para cada tipo de Operação, ela traz quantas houve por hora, quanto esperaram e quanto levaram em média, e quantas falharam. Embaixo da tabela ficam o pico de Operações ao mesmo tempo hoje, com a hora em que foi, e um gráfico da capacidade de orquestração usada nas últimas 2 horas. Já o tempo que cada máquina está ligada, em dias e horas do jogo, você vê em Dispositivos.

> [!DEFINE] Nó
> Qualquer bloco que a rede conhece: um Mainframe, um servidor, um Subframe ou um computador.

> [!DEFINE] Serviço
> Um programa instalado em um servidor, ou no Mainframe, que dá uma função para aquela máquina. É você que escolhe os serviços de cada uma.

## Se algo der errado

> [!PROBLEM] O Gerenciador de Rede não aparece nos seus programas.
> Ele só roda no Mainframe, então procure lá, e não em um Computador Pessoal. Se o Mainframe não tem área de trabalho, instale nele um sistema que tenha, como o Frames XP ou um Linux com área de trabalho.

> [!PROBLEM] O Mainframe roda o Frames 95, e o Gerenciador de Rede não está lá.
> Ele precisa do Frames XP ou de um mais novo. Instale no Mainframe um Frames mais novo, ou um Linux com área de trabalho ([](jsc:installing)).

> [!PROBLEM] Um nó aparece como offline na aba Dispositivos.
> Ligue ele, e confira se o trecho de cabo chega até o Mainframe ([](jsc:data_cables)).

> [!SEE] jsc:network_identity, jsc:mainframe_services, jsc:addresses, jsc:cancelling_and_the_log
