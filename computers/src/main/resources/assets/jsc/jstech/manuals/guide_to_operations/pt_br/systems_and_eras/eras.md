---
section: systems_and_eras
order: 10
icon: jsc:vintage_personal_computer
shows: [jsc:vintage_personal_computer, jsc:legacy_personal_computer, jsc:transition_personal_computer, jsc:personal_computer, jsc:advanced_personal_computer, jsc:exa_personal_computer]
---
# As eras

Todo computador e toda peça do J's Computers é de uma era, que é uma geração de hardware. É a era que diz com o que uma peça combina, se ela é rápida ou lenta, e até a cara que ela tem. As eras vão da Vintage à Exa, e cada uma tem o seu tamanho de palavra, o seu conjunto de instruções, o seu firmware e as suas mídias.

Table: A época de cada era

| Era | Anos | Como ela é |
| --- | --- | --- |
| Vintage | Os anos 1980 e 1990 | Gabinetes beges, disquetes e texto verde em tela preta. |
| Legacy | 2000 a 2004 | CDs, e os primeiros Frames com janelas. |
| Transition | 2005 a 2010 | DVDs, e os primeiros processadores de 64 bits. |
| Standard | 2011 a 2016 | Pen drives, SSDs e um firmware em que dá para usar o mouse. |
| Advanced | 2017 a 2026 | Os computadores de hoje. |
| Exa | De 2027 em diante | Os computadores dos próximos anos, todos com um processador neural. |

O tamanho da palavra é quanto dado o processador trata de uma vez. Os computadores antigos tinham palavras menores, e é por isso que o espaço que um item ocupa no disco muda com a era ([](jsc:items_as_data)).

O espaço de um disco é contado em megabytes (MB), e o espaço por item diz quantos megabytes um item gasta em um disco daquela era.

A {{table}} mostra as eras:

```table
{"caption": "As eras", "heads": ["Era", "Tamanho da palavra", "Conjunto de instruções", "Espaço por item"], "rows": [[{"words": "Vintage"}, {"words": "16 bits"}, {"literal": "IA-16"}, {"amount": 1, "unit": "MB"}], [{"words": "Legacy"}, {"words": "32 bits"}, {"literal": "x86"}, {"amount": 16, "unit": "MB"}], [{"words": "Transition"}, {"words": "64 bits"}, {"literal": "x86-64"}, {"amount": 256, "unit": "MB"}], [{"words": "Standard"}, {"words": "64 bits"}, {"literal": "x86-64"}, {"amount": 256, "unit": "MB"}], [{"words": "Advanced"}, {"words": "64 bits"}, {"literal": "x86-64"}, {"amount": 256, "unit": "MB"}], [{"words": "Exa"}, {"words": "64 bits"}, {"literal": "x86-64 APX"}, {"amount": 256, "unit": "MB"}]]}
```

Estes são os conjuntos de instruções dos processadores da Integra e da Velocion, que vão na maioria dos computadores. A Quince, a Sun e a Pakard têm os seus próprios ([](jsc:processors)).

O firmware e as mídias também mudam com a era:

Table: O firmware e a mídia de cada era

| Era | Firmware | Mídia do sistema | Mídia de programas |
| --- | --- | --- | --- |
| Vintage | BIOS de texto | Disquete, em uma Unidade de Disquete | Disquete, em uma Unidade de Disquete |
| Legacy | BIOS azul | CD-ROM, em uma Unidade de CD | CD-ROM, em uma Unidade de CD |
| Transition | BIOS cinza, com abas | DVD-ROM, em uma Unidade de DVD | DVD-ROM, em uma Unidade de DVD |
| Standard | UEFI | Pen drive, em uma Dock Station ou na porta USB de um gabinete | DVD-ROM para programas, pen drive para serviços em segundo plano |
| Advanced | UEFI | Pen drive, em uma Dock Station ou na porta USB de um gabinete | Blu-ray para programas, pen drive para serviços em segundo plano |
| Exa | UEFI | Pen drive, em uma Dock Station ou na porta USB de um gabinete | Blu-ray para programas, pen drive para serviços em segundo plano |

## O que combina com o quê

As peças não se misturam à vontade entre as eras, então confira a era de cada uma antes de colocar: ela está na dica do item. Um Computador Pessoal só aceita uma placa-mãe da própria era. O processador, o módulo de memória e a placa de som também precisam ser da era da placa-mãe. Já a placa de vídeo só precisa caber no barramento.

Algumas coisas passam de uma era para outra. Uma fonte de qualquer era serve em qualquer computador. Um disco vai em um computador da era dele ou de uma mais nova, e um mais antigo recusa, dizendo "Novo demais para este computador:". E um sistema roda em hardware da era dele ou mais novo ([](jsc:the_systems)).

## Como subir de era

Quanto mais nova a era, mais rápido é tudo: as peças têm mais núcleos, clocks mais altos, mais memória e discos mais velozes, e até para ligar o computador leva menos tempo ([](jsc:turning_on)). Para subir, você precisa de um gabinete novo, com placa-mãe, processador e memória da nova era. Os discos e a fonte vão junto, e também as placas que ainda cabem no barramento da placa-mãe nova.

Cada era tem a sua própria Bancada de Eletrônica, onde você faz as peças dela ([](jsc:electronics_workbench)). Também dá para achar peças nas construções abandonadas, em qualquer canto do mundo, só que as da Exa estão apenas nos datacenters de hiperescala dela ([](jsc:abandoned_buildings)). O Técnico de TI também vende peças, até a era Advanced ([](jsc:computer_villagers)). No criativo, cada era tem a sua aba, de J's Computers - Vintage a J's Computers - Exa.

> [!DEFINE] Conjunto de instruções (ISA)
> A língua que um processador entende. Um programa feito para uma roda nela e em todas as mais novas, mas nunca em uma mais antiga: o x86-64 roda programas de x86 e de IA-16.

## Se algo der errado

> [!PROBLEM] Uma peça não entra no slot de uma placa-mãe de outra era.
> O processador, o módulo de memória e a placa de som precisam ser da era da placa-mãe ([](jsc:motherboards)).

> [!PROBLEM] O computador diz que um disco é novo demais para ele.
> O disco é de uma era mais nova. Coloque ele em um computador dessa era ou mais novo, ou use aqui um disco mais antigo ([](jsc:disks)).

> [!SEE] jsc:items_as_data, jsc:motherboards
