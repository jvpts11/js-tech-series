---
section: assembly
order: 17
---
# Quando a montagem é recusada

Uma montagem é recusada quando as peças dela não formam um computador: falta alguma, duas não combinam entre si, ou juntas elas pedem mais energia do que a fonte tem para dar. Quando isso acontece, o computador não liga. Esta página traz todos os motivos e o que fazer em cada caso.

O motivo aparece de dois jeitos. O primeiro é na hora de colocar a peça: se ela não pode entrar num slot, ela continua na sua mão e a janela explica por quê ({{table:+2}}). O segundo vale para a montagem inteira, mas só nos servidores: no lugar do botão de energia, a tela de montagem deles tem o TESTES. Passe o mouse em cima e cada problema aparece numa linha ({{table}}).

As torres e o Mainframe não têm essa lista. A dica do botão ENERGIA deles mostra só as três linhas de sempre, explicadas em [A tela de montagem](jsc:assembly_screen), então é nas tabelas desta página que você vai achar a causa.

Quando está tudo certo, a lista diz "Todas as verificações passaram", em verde. Se ainda faltar a placa-mãe ou a fonte, ela diz "Insira uma placa-mãe e uma fonte para começar" (PSU é a fonte).

> [!DEFINE] Consumo de energia
> A soma dos watts que as peças pedem: os processadores, a memória, os discos e as placas de expansão. O que a própria placa-mãe gasta não entra na conta.

> [!DEFINE] Slot de expansão
> Um slot da placa-mãe para uma placa de expansão. Os barramentos são, do mais antigo ao mais novo, ISA, PCI, AGP (Accelerated Graphics Port) e PCI-e (PCI Express), e as placas-mãe mais antigas da Sun têm ainda o SBus.

> [!DEFINE] Família de barramento
> O grupo a que um barramento pertence: ISA, PCI, AGP, PCI-e ou SBus. Uma placa só entra num slot da própria família. As exceções são as placas do Workshop e a Placa de Crafting PCI, que entram num slot PCI, AGP ou PCI-e. ISA também é o nome do barramento mais antigo.

A {{table}} mostra as linhas do TESTES.

Table: As linhas do TESTES

| A linha | O que significa | Como resolver |
| --- | --- | --- |
| `nenhuma CPU instalada` | A montagem não tem processador. | Coloque um processador do soquete que a placa-mãe tem. |
| `nenhuma RAM instalada` | A montagem não tem nenhum pente de memória. | Coloque um pente de uma geração que a placa-mãe aceite, da era dela. |
| `CPUs demais: <n> instaladas, <n> soquetes` | Há mais processadores do que soquetes na placa-mãe. | Tire processadores, ou use uma placa-mãe com mais soquetes. |
| `o soquete de CPU <a> não encaixa no soquete <b> da placa-mãe` | O soquete do processador não é o da placa-mãe. | Use um processador do soquete da placa-mãe. |
| `O conjunto de instruções da CPU <a> não corresponde ao <b> dos outros processadores` | Dois processadores falam conjuntos de instruções diferentes. | Use só processadores do mesmo conjunto de instruções. |
| `placas PCI-e demais: <n> instaladas, <n> slots PCI-e` | Há mais placas de expansão do que slots para elas. | Tire placas, ou use uma placa-mãe com mais slots PCI-e. |
| `a família de barramento <a> da placa de expansão não é compatível com o barramento <b> da placa-mãe` | A placa é de uma família de barramento que a placa-mãe não tem. | Use uma placa da família de barramento da placa-mãe. |
| `uma placa <a> não entra num slot <b>` | A placa é mais larga que o slot, como uma x16 num slot x1. | Passe a placa para um slot da largura dela, ou use uma placa-mãe que tenha um. |
| `uma placa de som da era <a> não encaixa numa placa-mãe da era <b>` | A placa de som é de uma era, e a placa-mãe é de outra. | Use uma placa de som da era da placa-mãe. |
| `uma placa de som por máquina: <n> instaladas` | O computador está com duas placas de som. | Tire uma delas. |
| `módulos de RAM demais: <n> instalados, <n> slots` | Há mais pentes de memória do que slots na placa-mãe. | Tire pentes, ou use uma placa-mãe com mais slots de RAM. |
| `geração de RAM <a> não aceita pela placa-mãe` | A geração desse pente não está na lista da placa-mãe. | Use um pente de uma geração que a placa-mãe aceite. |
| `discos demais: <n> instalados, <n> slots de disco` | Há mais discos nos slots da placa-mãe do que ela tem. | Passe discos para a Baia Hot-Swap de Disco, ou use uma placa-mãe com mais slots de disco. |
| `PSU insuficiente: consumo de <a>W excede <b>W` | As peças pedem mais energia do que a fonte dá. | Use uma fonte de mais watts. O indicador CONSUMO mostra os dois números. |
| `<placa> não faz nada: nenhum slot livre da placa-mãe a aceita` | A montagem é válida, mas essa placa está parada: nenhum slot serve para o barramento ou para a largura dela. | Use uma placa-mãe com um slot para ela, ou tire a placa. |

Os números de cada linha mudam conforme a sua montagem.

Na prática, muitos desses problemas nem chegam a acontecer, porque o slot barra a peça antes. Você ainda vai encontrar eles quando trocar a placa-mãe e deixar no computador as peças que combinavam com a antiga.

## Peças que não entram no slot

Quando você segura uma peça em cima de um slot que não aceita ela, a janela diz qual regra está impedindo. A {{table}} traz todas as mensagens.

Table: O que a janela diz de uma peça que não entra

| A janela diz | O que fazer |
| --- | --- |
| `Essa peça não vai neste slot` | O slot é de outro tipo de peça. Uma baia, por exemplo, só aceita uma unidade. |
| `Coloque primeiro uma placa-mãe: os soquetes dela recebem as peças` | Coloque a placa-mãe antes das outras peças. |
| `A placa-mãe não tem soquete aqui: uma placa-mãe com mais slots o abre` | Essa placa-mãe tem menos slots desse tipo do que cabem no gabinete. Use uma com mais. |
| `Este gabinete só aceita uma placa-mãe do seu tamanho e da sua era` | Use uma placa-mãe de um fator de forma que o gabinete aceite, da era dele ([](jsc:motherboards)). |
| `Este processador precisa de uma placa-mãe do seu soquete e da sua era` | Combine o processador com o soquete e a era da placa-mãe ([](jsc:processors)). |
| `A placa-mãe não aceita memória desta geração e era` | Use um pente de uma geração que a placa-mãe liste, da era dela ([](jsc:memory)). |
| `O barramento desta placa não serve nos slots da placa-mãe` | Use uma placa de um barramento que a placa-mãe tenha ([](jsc:expansion_cards)). |
| `Uma placa x16 precisa de um slot de pelo menos x16` | Passe a placa para um slot mais largo. As placas x4 e x8 dizem o mesmo, com a largura delas. |
| `Uma placa de som só vai numa placa-mãe da sua própria era` | Use uma placa de som da era da placa-mãe ([](jsc:sound_cards)). |
| `A máquina já tem uma placa de som` | Um computador aceita uma placa de som só. |
| `Só um Computador Pessoal usa as placas de uso pessoal` | Coloque a placa do Workshop num Computador Pessoal. |
| `Só um Computador de Gerenciamento de Cluster aceita uma placa de cluster` | Coloque a Placa de Interface de Cluster num Computador de Gerenciamento de Cluster. |
| `A máquina já tem uma placa de interface de cluster` | Um Computador de Gerenciamento de Cluster aceita uma só. |
| `Uma Placa de Interface WAN só entra num Computador Gateway WAN` | Coloque a placa num gateway, que aceita quatro, uma para cada porta. |
| `Uma placa Wi-Fi só vai num Computador Pessoal, de Crafting ou de Gerenciamento de Cluster` | Ligue os outros computadores à rede por cabo. |
| `Um modem só entra em um Computador Pessoal` | Coloque o modem num Computador Pessoal ([](jsc:dial_up)). |
| `Os slots de um servidor aceitam placas de vídeo, de armazenamento e a Placa de Ancoragem de Rede` | Um servidor não aceita nenhum outro tipo de placa ([](jsc:server_racks)). |
| `Só um nó de supercomputador aceita um coprocessador Phi` | Coloque o Integra Phi num nó de supercomputador, um por nó. |
| `Novo demais para este computador:` | O disco é de uma era mais nova que a do computador. Use um da mesma era, ou de uma mais antiga ([](jsc:disks)). |
| `Este cooler é de uma era posterior à do gabinete: a fixação não tem onde prender` | Use um cooler da era do gabinete, ou de uma mais antiga ([](jsc:cooling)). |
| `O radiador precisa de dois encaixes de ventoinha livres, no topo ou na frente` | Tire duas ventoinhas, ou use um cooler sem radiador. |
| `O processador aqui traz o próprio dissipador: nenhum cooler vai por cima dele` | Deixe o encaixe vazio: esse processador não precisa de cooler. |
| `Esta ventoinha é de uma era posterior à do gabinete` | Use uma ventoinha da era do gabinete, ou de uma mais antiga. |

## Se algo der errado

> [!PROBLEM] Uma peça não entra no slot dela.
> Segure a peça em cima do slot para ler o motivo, e procure essa mensagem na {{table:-1}}.

> [!PROBLEM] Uma torre não liga, e nada diz por quê.
> Confira as peças uma por uma com a {{table:-2}}: o processador, a memória, uma fonte que dê conta dos watts, e uma placa-mãe da era do gabinete.

> [!PROBLEM] O servidor diz "Insira uma placa-mãe e uma fonte para começar".
> Coloque uma placa-mãe que o servidor aceite, e uma fonte.

> [!SEE] jsc:assembly_screen, jsc:motherboards, jsc:power_supplies
