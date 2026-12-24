---
section: other_mods
order: 4
icon: minecraft:comparator
---
# Itens vestidos, mapas, vozes e shaders

## O que é

Esta página fala de como o J's Core se entende com os mods que dão slots para vestir itens, desenham mapas, levam a sua voz e mudam o visual do jogo: Curios, Accessories, JourneyMap, Xaero's Minimap e World Map, FTB Chunks, Simple Voice Chat, Iris, Oculus, Sodium e Embeddium. Todos são opcionais.

## Para que serve

Para jogar a série junto com os mods que você já usa, sem nada aparecer duas vezes: cada coisa fica com o mod que faz ela melhor.

## Como conseguir

Instale o mod que você quiser. A série encontra ele quando o jogo abre, então não tem nada para configurar.

## Como usar

1. Vista um item da série, como os óculos AR do J's Computers ([a página deles](jsc:ar_glasses)), num slot do Curios ou do Accessories. Ele conta como vestido para todos os mods da série. Se você tem os dois instalados, quem responde é o Accessories, que também cuida dos slots do Curios, então nada conta em dobro.
2. Abra o mapa que você costuma usar. Os marcadores aparecem no JourneyMap, no Xaero's Minimap e World Map, no FTB Chunks e nos mapas da própria série: os seus e os da sua equipe, em camadas, junto com os lugares marcantes que você já descobriu.
3. Converse pelo Simple Voice Chat. A voz de um jogador ou de um lugar chega abafada atrás de uma parede, mais fraca onde o ar é rarefeito e muda no vácuo, como qualquer outro som. Já a voz que não vem de lugar nenhum, como a de um grupo ou a de um rádio, fica como está. Isso só muda o que você ouve, no seu jogo.
4. Use um mod de shaders. A luz colorida fica igual com ou sem Sodium, Embeddium e Iris. Com um pacote de shaders no Iris ou no Oculus, as estruturas móveis vão para o pacote como entidades, e ele desenha todas do jeito dele.

A {{table}} mostra como cada mapa desenha um marcador.

Table: Como um marcador aparece

| Mapa | Como fica |
| --- | --- |
| JourneyMap | Um ponto vira uma marca na cor do marcador, com o nome. Uma área vira os chunks dela pintados na cor. Cada camada é um grupo separado. |
| Xaero's Minimap e World Map | Um waypoint do próprio Core, que você não edita nem perde, com as duas primeiras letras do nome, na cor do minimapa mais parecida com a do marcador. |
| FTB Chunks | Um quadradinho com moldura na cor do marcador, no mapa e no minimapa, com o nome na dica. Uma área aparece no meio dela. |

Alguns sistemas da série dão a vez para um mod que já faz a mesma coisa, e cada um tem o seu interruptor nas configurações do J's Core (`jstech-step-aside.toml`, na pasta config). Os ecos e o som abafado por paredes ficam com o Sound Physics Remastered e o Dynamic Surroundings. Os sons ambientes, com o Dynamic Surroundings e o AmbientSounds. Os passos por material, com o Presence Footsteps. As texturas que se emendam de um bloco no outro, com o Continuity e o CTM. A luz colorida e o brilho das coisas claras, com o Shimmer. A luz dinâmica fica com o LambDynamicLights e o Sodium Dynamic Lights, e a escolha entre receitas, com o Polymorph. Quando o jogo termina de carregar, o log diz qual sistema deu a vez para qual mod.

## O que pode dar errado

> [!PROBLEM] Um item vestido não conta.
> Veja se ele está mesmo num slot do Curios ou do Accessories, e se um dos dois está instalado.

> [!PROBLEM] Não aparece marcador nenhum no mapa.
> Quem desenha os marcadores é o seu jogo. O Xaero's Minimap abre o mundo um instante depois, então espere um pouco e olhe de novo.

> [!PROBLEM] O brilho das lâmpadas parece dobrado.
> O brilho das coisas claras dá a vez para o Shimmer, a não ser que a sua configuração de iluminação mande manter o do Core também. Desligue essa opção, ou mude o interruptor no `jstech-step-aside.toml`.

> [!SEE] jscore:claims_and_permissions, jscore:create_and_sable
