---
section: midsoft_installs
order: 197
icon: jsc:personal_computer
---
# Qual Frames vai em qual máquina

O Frames é o sistema com janelas da Midsoft, e ele tem seis edições, lançadas uma atrás da outra ao longo das eras de hardware ([](jsc:eras)). Esta página ajuda você a escolher a certa para o seu computador. Uma edição roda na era para a qual foi feita e em qualquer era mais nova, só que nunca numa máquina mais antiga.

Então quem escolhe a edição é a máquina que você tem. As edições também têm uma posição na família, que vai de 1, no Frames 95, até 6, no Frames 12. São os programas que olham para ela, quando pedem um Frames XP ou mais novo, por exemplo. O instalador não liga para isso.

Cada edição vem na sua própria mídia de instalação, e quem lê a mídia é uma unidade ligada ao computador: o CD vai na Unidade de CD, o DVD na Unidade de DVD, e o pen drive na Dock Station ou numa porta USB da frente do gabinete ([](jsc:drives), [](jsc:case_front)).

Table: As edições e as máquinas delas

| Edição | Era da máquina | Mídia de instalação |
| --- | --- | --- |
| Frames 95 | Legacy | CD |
| Frames XP | Legacy | CD |
| Frames 7 | Transition | DVD |
| Frames 10 | Standard | Pen drive |
| Frames 11 | Advanced | Pen drive |
| Frames 12 | Exa | Pen drive |

Essas mídias aparecem nos baús das construções abandonadas ([](jsc:abandoned_buildings)), e um Programador, o aldeão que vende sistemas e programas, também tem ([](jsc:computer_villagers)).

A Midsoft ainda fez três edições só para computadores com processador Itanic, que não servem em nenhum outro: o Frames XP Edição de 64 Bits, o Frames Server 2003 e o Frames Server 2008 ([](jsc:frames_servers)).

## Quanto cada uma ocupa

RAM própria é a memória que o sistema segura para ele mesmo, antes de você abrir qualquer programa. Já a ocupação é o espaço que ele toma do disco. A {{table}} mostra as duas coisas em cada edição, e a página sobre memória conta o que acontece quando a máquina tem pouca ([](jsc:frames_memory)).

```table
{"caption": "RAM própria e ocupação de cada edição", "heads": ["Edição", "RAM própria (MB)", "Ocupação (MB)"], "rows": [[{"words": "Frames 95"}, {"amount": 32, "unit": "MB"}, {"amount": 48, "unit": "MB"}], [{"words": "Frames XP"}, {"amount": 128, "unit": "MB"}, {"amount": 1536, "unit": "MB"}], [{"words": "Frames 7"}, {"amount": 1024, "unit": "MB"}, {"amount": 16384, "unit": "MB"}], [{"words": "Frames 10"}, {"amount": 3072, "unit": "MB"}, {"amount": 16384, "unit": "MB"}], [{"words": "Frames 11"}, {"amount": 8192, "unit": "MB"}, {"amount": 20480, "unit": "MB"}], [{"words": "Frames 12"}, {"amount": 16384, "unit": "MB"}, {"amount": 32768, "unit": "MB"}]]}
```

O espaço de um disco é contado em itens, e cada item ocupa 1 MB num disco Vintage, 16 MB num disco Legacy e 256 MB num disco da Transition em diante. Por isso o mesmo sistema gasta menos itens num disco mais novo. A conta é sempre em itens inteiros, arredondada para cima ([](jsc:disks)).

A {{table}} mostra quantos itens cada edição gasta.

Table: Itens que cada edição gasta num disco

| Edição | Num disco Legacy | Num disco da Transition em diante |
| --- | --- | --- |
| Frames 95 | 3 itens | 1 item |
| Frames XP | 96 itens | 6 itens |
| Frames 7 | 1.024 itens | 64 itens |
| Frames 10 | 1.024 itens | 64 itens |
| Frames 11 | 1.280 itens | 80 itens |
| Frames 12 | 2.048 itens | 128 itens |

Pegue o menor disco da Legacy, o Vaultis Link IDE-HDD 4G. Ele tem 4.096 MB, então cabe um Frames XP, que pede 1.536 MB, mas não cabe um Frames 7, que pede 16.384 MB.

Deixe também uma folga além da ocupação. Quando o Frames inicia, ele cria no mesmo disco um arquivo de paginação do tamanho da memória do computador, ou uma vez e meia isso ([](jsc:swap)), e os seus programas e itens dividem o que sobrar.

A memória vem dos módulos que você coloca no computador. O menor da era Legacy, o Stratix Layer SDRAM-128, tem 128 MB, que é exatamente o que o Frames XP segura para ele. Com um só o sistema até inicia, só que devagar e sem folga nenhuma, então coloque pelo menos dois ([](jsc:memory)).

## O firmware

A era do computador decide também o firmware, que é o programa que inicia a máquina. Um computador Legacy ou Transition tem a BIOS azul, e um da Standard em diante tem a UEFI, não importa qual edição você instale ([](jsc:firmware)).

> [!DEFINE] Edição
> Uma versão do Frames, com instalador e área de trabalho próprios.

> [!DEFINE] Mídia de instalação
> O disco ou o pen drive de onde um sistema é instalado.

> [!DEFINE] Firmware
> O programa da placa-mãe que liga o computador e testa as peças antes de passar a vez para o sistema.

> [!DEFINE] RAM própria
> A memória que o sistema segura para ele mesmo antes de qualquer programa abrir, em megabytes.

> [!DEFINE] Ocupação
> O espaço que um sistema toma do disco, em megabytes. O disco conta esse espaço em itens.

## Se algo der errado

> [!PROBLEM] A tela diz: "O Frames 10 precisa de hardware da era Standard ou mais recente; esta máquina é da era Legacy."
> Escolha a edição que combina com a era desta máquina, ou use uma máquina mais nova ([](jsc:eras)).

> [!PROBLEM] A tela diz: "O Frames Server 2003 é feito para processadores IA-64; o processador desta máquina é x86."
> IA-64 é a linguagem do Itanic, e o processador deste computador é outro. Use uma das seis edições da primeira tabela. O contrário também vale: um Itanic recusa essas seis e só aceita as três dele ([](jsc:frames_servers)).

> [!PROBLEM] A tela diz: "Nenhum disco está instalado para colocar Frames 7 nele."
> Coloque um disco na máquina e abra o instalador de novo ([](jsc:disks)).

> [!PROBLEM] A tela diz: "O disco de destino não tem espaço para", com o nome do sistema e, entre parênteses, os megabytes que ele pede.
> Escolha um disco maior, ou outro que tenha espaço ([](jsc:disks)).

> [!SEE] jsc:frames_setup_95_xp, jsc:frames_setup_7_10_11, jsc:eras
