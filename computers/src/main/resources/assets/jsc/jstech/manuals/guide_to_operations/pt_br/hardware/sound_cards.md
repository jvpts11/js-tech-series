---
section: hardware
order: 28
icon: jsc:sound_card_tone_blaster
covers_family: jsc:sound_cards
---
# Placas de som

O som de um computador vem da placa-mãe ou de uma placa de som. As placas-mãe da Vintage e da Legacy não têm som próprio, então, sem uma placa de som, tudo o que sai delas é um bipe. Com ela, você ouve os sons do sistema, as notas dos programas e as músicas do Reprodutor de Mídia ([](jsc:media_player)). Da Transition em diante a placa-mãe já vem com som, e a placa de som deixa de ser necessária.

A dica do gabinete diz em qual caso você está: "Som na placa: toca tudo", da Transition em diante, ou "PC speaker: só bipes", antes dela.

> [!DEFINE] PC speaker
> O alto-falantezinho que apita dentro do computador. Numa placa-mãe Vintage ou Legacy sem placa de som, é o único som que existe.

As placas de som são da família Artisan Tone Blaster, cada uma de uma era e de um barramento.

Elas estão na {{table}}.

Table: As placas de som

| Placa de som | Era | Barramento | Gravações |
| --- | --- | --- | --- |
| Artisan Tone Blaster | Vintage | ISA | 8 bits, mono, 22 kHz |
| Artisan Tone Blaster 128 | Vintage | PCI | 8 bits, mono, 22 kHz |
| Artisan Tone Blaster Live | Legacy | PCI | 16 bits, estéreo, 44,1 kHz |
| Artisan Tone Blaster Audigy | Legacy | PCI | 16 bits, estéreo, 44,1 kHz |
| Artisan Tone Blaster Hi-Fi | Transition | PCI-e 1.0 | 16 bits, estéreo, 44,1 kHz |

As placas de uma mesma era soam igual, e só muda o slot em que elas entram. As da Vintage têm aquele som abafado de computador antigo, e as da Legacy já tocam com qualidade de CD.

## Colocando uma

Para ter som, você deve:

1. Montar a placa na Bancada de Eletrônica da era dela ([](jsc:electronics_workbench)), ou achar uma numa construção abandonada ([](jsc:abandoned_buildings)).
2. Encaixar a placa num slot de expansão do barramento dela. Cada computador aceita uma só, e da era da placa-mãe ([a família de barramento](jsc:build_refusals)).
3. Ligar um monitor ou um alto-falante ao computador, porque é por eles que o som sai.

O som sai pelos monitores ligados ao computador e também pelos alto-falantes ligados a ele por cabo periférico ([os alto-falantes](jsc:speakers)). Se não houver nem um nem outro, só sobra o PC speaker. Havendo algum, quem toca é a placa de som; se não tiver uma, o som da própria placa-mãe; e se ela também não tiver, o PC speaker.

## Se algo der errado

> [!PROBLEM] A placa não entra, e a janela diz "Uma placa de som só vai numa placa-mãe da sua própria era".
> Use uma placa de som da era da placa-mãe. Da Standard em diante não existe nenhuma, porque as placas-mãe já têm som.

> [!PROBLEM] A janela diz "A máquina já tem uma placa de som".
> Cada computador aceita uma só. Tire a que está lá primeiro.

> [!PROBLEM] Um computador Vintage ou Legacy só faz bipe.
> Ele está sem placa de som, ou sem um monitor ou alto-falante por onde o som saia. Coloque uma placa de som da era da placa-mãe, e ligue um monitor ou alto-falantes.

> [!SEE] jsc:speakers, jsc:monitors, jsc:motherboards
