---
section: other_mods
order: 4
icon: minecraft:comparator
---
# Itens vestidos, mapas, vozes e shaders

## O que é

Como o J's Core encontra os mods que carregam itens vestidos, desenham mapas, carregam vozes e mudam o jeito como o jogo é desenhado: Curios, Accessories, JourneyMap, Xaero's Minimap e World Map, FTB Chunks, Simple Voice Chat, Iris, Oculus, Sodium e Embeddium. Todos são opcionais.

## Para que serve

Jogar a série ao lado dos mods que você já usa, com cada coisa feita uma vez e pelo mod mais bem colocado para fazê-la.

## Como conseguir

Instale o mod. Nada mais é preciso, e nada dele carrega enquanto o mod está ausente.

## Como usar

1. Vista um item da série num slot do Curios ou do Accessories. Ele conta como vestido para todo mod da série. Com os dois instalados, o Accessories é o consultado, porque ele carrega também os slots do Curios, então nada é contado duas vezes.
2. Abra o mapa que você usa. Os marcadores aparecem no JourneyMap, no Xaero's Minimap e World Map, no FTB Chunks e nos mapas próprios da série: os seus e os do seu time, em camadas, com os marcos que você descobriu entre eles.
3. Converse com o Simple Voice Chat. Uma voz de um jogador ou de um lugar chega abafada através de paredes e mais fraca em ar rarefeito, e fica muda através do vácuo, como todo outro som. Uma voz de lugar nenhum, como a de um grupo ou a de um rádio, é deixada como está. O que você ouve é mudado no seu próprio jogo.
4. Jogue com um mod de shaders. A luz colorida fica igual com o Sodium, o Embeddium e o Iris e sem eles. Sob um pacote de shaders no Iris ou no Oculus, as estruturas móveis são entregues ao pacote como entidades, então o pacote as desenha como suas.

A {{table}} mostra como um marcador aparece.

Table: Como um marcador aparece

| Mapa | Como fica |
| --- | --- |
| JourneyMap | Um ponto é uma marca na cor do marcador, com o seu rótulo. Uma área são os seus chunks sombreados na cor dela. Cada camada é um grupo próprio. |
| Xaero's Minimap e World Map | Um waypoint próprio do Core, que você não pode editar nem perder, com as duas primeiras letras do rótulo, na cor do minimapa mais próxima da do marcador. |
| FTB Chunks | Um quadradinho com moldura na cor do marcador, no mapa e no minimapa, com o rótulo na dica de ferramenta. Uma área aparece no meio. |

Alguns sistemas da série saem da frente de um mod que faz a mesma coisa, cada um com o seu interruptor em `jstech-step-aside.toml`: os ecos dos lugares e o abafamento através de paredes para o Sound Physics Remastered e o Dynamic Surroundings, as paisagens sonoras dos lugares para o Dynamic Surroundings e o AmbientSounds, os passos por material para o Presence Footsteps, e o brilho das coisas claras para o Shimmer. A luz dinâmica sai da frente do LambDynamicLights e do Sodium Dynamic Lights. O seletor de receitas sai da frente do Polymorph. O log diz, quando o jogo termina de carregar, qual sistema saiu da frente de qual mod.

## O que pode dar errado

> [!PROBLEM] Um item vestido não conta.
> Confira se ele está num slot do Curios ou do Accessories, e se um deles está instalado.

> [!PROBLEM] Nenhum marcador aparece no mapa.
> Os marcadores são desenhados no seu próprio jogo. O Xaero's Minimap abre o mundo dele um instante depois do seu, então espere um instante e olhe de novo.

> [!PROBLEM] O brilho das lâmpadas parece dobrado.
> O brilho das coisas claras sai da frente do Shimmer, a menos que a sua configuração de iluminação mantenha o do Core ligado também. Desligue essa configuração, ou o interruptor em `jstech-step-aside.toml`.

> [!SEE] jscore:claims_and_permissions, jscore:create_and_sable
