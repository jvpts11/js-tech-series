---
section: world_data
order: 1
icon: jsspace:mare_regolith
covers: [jsspace:mare_basalt, jsspace:mare_basalt_stones, jsspace:anorthosite, jsspace:anorthosite_stones, jsspace:mare_regolith, jsspace:highland_regolith, jsspace:icy_regolith]
---
# A Lua

## O que é

É a lua do Overworld: um mundo redondo de rocha e poeira, sem ar nenhum, com o céu preto e as estrelas aparecendo até de dia. O chão é igual ao que você vê lá da órbita: mares escuros nas manchas do mapa, terras altas claras no resto, a cratera Tycho no sul da face visível e, em volta dos polos, crateras com o fundo sempre na sombra. Nada vive lá.

![Vista da órbita](jsspace:gui/guide/moon "96x96")

> [!DEFINE] Regolito
> A poeira solta, misturada com pedra quebrada, que cobre um mundo sem terra. Ela cai como a areia do jogo.

> [!DEFINE] Mar lunar
> Uma das planícies escuras da Lua. Não tem água nenhuma: foi lava que cobriu tudo, há muito tempo.

## Para que serve

É o primeiro mundo depois do céu, a um minuto de viagem, e o melhor lugar para aprender. O chão de lá não existe em mais nenhum canto:

- Regolito dos Mares, a poeira escura dos mares, e Regolito das Terras Altas, a poeira clara do resto.
- Basalto dos Mares, a rocha de lava que fica embaixo do regolito dos mares e aparece nas paredes íngremes.
- Anortosito, a rocha clara das terras altas. Ele é a base da Lua inteira, até embaixo do basalto dos mares.
- Regolito Gelado, endurecido pelo gelo que tem dentro, no fundo das crateras dos polos.
- Pedras de Basalto dos Mares e Pedras de Anortosito, pedrinhas soltas espalhadas pelo chão.

Os minérios ficam em veios dentro dessas rochas. No basalto e no regolito dos mares tem ilmenita, que é o titânio da Lua, junto com armalcolita e tranquilitita. Só no basalto tem merrillita, que traz terras raras. E no regolito das terras altas tem o ferro nativo dos meteoritos.

## Como conseguir

Dá para ir de foguete ou numa [nave](jsspace:flying_a_ship), que precisa ter propulsores para pousar onde não tem ar. Se for de foguete, a página do [módulo lunar](jsspace:lander) já traz um pronto para essa viagem. Faça a contagem no [painel de lançamento](jsspace:launch_panel) e o foguete sobe até a órbita. Na página TRAN do [Computador de Voo](jsspace:flight_computer), escolha a Lua: não tem janela para esperar, então você sai quando quiser. A viagem normal leva {{jsspace:moon_trip}}, e gastar mais delta-v encurta. Como não tem ar para frear, o foguete usa os motores para parar na órbita da Lua.

De lá, marque um ponto na página POUS, e o foguete [desce](jsspace:coming_down) em algum lugar da elipse em volta dele. Escudo térmico não precisa, porque não tem ar. O que ele precisa é de pernas, que podem ser as Pernas de Pouso ou o Estágio de Descida do Módulo Lunar, e de propelente para {{jsspace:moon_landing_delta_v}}, para frear até elas encostarem.

Os blocos desta página você acha e minera lá, e cada um dá ele mesmo: os regolitos com pá, o Basalto dos Mares e o Anortosito com picareta, o Regolito Gelado com qualquer coisa, e as pedras soltas com um toque. Eles também estão no menu criativo, aba J's Space.

Para ir embora, marque uma viagem no Computador de Voo. Na hora certa o foguete acende o estágio mais baixo que sobrou e sobe direto do chão, sem base. O Estágio de Subida do Módulo Lunar deixa o de descida para trás.

## Como usar

### Continuar vivo

1. Saia com o [Traje Lunar](jsspace:lunar_suit) completo, e leve uma [Garrafa de Oxigênio](jsspace:suit_supplies) cheia e um Remendo de Traje.
2. Para fazer uma base, feche uma sala por todos os lados com blocos inteiros de pedra ou rocha. O vidro, as portas, os alçapões e as porteiras do jogo não aguentam o ar de dentro contra o vácuo lá fora, e estouram quando a sala enche.
3. Ponha um [Detector de Atmosfera](jscore:atmosphere_detector) na sala, ou na parede dela. É a partir daí que ela conta como sala selada, e ele ainda mostra por onde o ar escapa.
4. Encha a sala de oxigênio: ponha um [Respiro de Gás](jscore:gas_vent) lá dentro e leve oxigênio até ele com um Cano de Gás de Ferro. A bomba de um [depósito de propelente](jsspace:propellant_depot) com oxigênio líquido fornece ele já em forma de gás. Quando a luz HIPÓXIA do detector apagar, pode tirar o capacete.
5. Ponha uma cama na sala, e é nela que você volta, se morrer lá.

### Números

Table: Os números da Lua

| Dado | Valor |
| --- | --- |
| Diâmetro | {{jsspace:moon_diameter}} |
| Gravidade | {{jsspace:moon_gravity}} |
| Ar | Nenhum ({{jsspace:moon_pressure}}) |
| Temperatura | {{jsspace:moon_temperature}} |
| Dia | {{jsspace:moon_day}}, metade dele de noite |

A gravidade está em relação à do Overworld. E a hora muda conforme o lugar, como num globo: quanto mais para leste você estiver, mais tarde é.

### Lugares famosos

- Tycho, uma cratera enorme, jovem e clara, no sul da face visível. É uma bacia com a borda alta e um pico no meio, e os raios dela se espalham pelo chão em volta.
- O Overworld, que fica parado no céu da face visível. Ele aparece bem alto perto do meio do mapa, vai baixando conforme você se afasta, encosta no horizonte a um quarto da volta e some na face oculta.
- O céu da noite, mais nítido que o de qualquer mundo com ar. Dá para ver a Via Láctea, mais forte para o lado de Sagitário e cortada pela Grande Fenda, e Vênus, Marte, Júpiter e Saturno como pontos de luz no caminho do Sol. Antes de o Sol nascer, aparece a luz zodiacal, um cone bem fraquinho no leste.

### Biomas

- Mar: planícies de lava antiga, baixas e escuras. Tem Regolito dos Mares em cima de uma camada grossa de Basalto dos Mares, que aparece nas paredes íngremes e nas pedras soltas. As crateras são menores e em menor número que nas terras altas, com a borda do próprio basalto.
- Rima: um mar cortado por canais estreitos e cheios de curvas, que sobraram de rios de lava depois que o teto deles caiu.
- Claraboia de Tubo de Lava: um mar com túneis de lava embaixo, com paredes de basalto dos mares, abertos para o céu onde o teto caiu.
- Terras Altas: o chão claro de todo o resto, cratera em cima de cratera. Tem Regolito das Terras Altas em cima de Anortosito, que aparece nas paredes íngremes e nas pedras soltas.
- Cratera Jovem: uma cratera recente, de borda afiada, com material claro das terras altas jogado por cima de tudo em volta.
- Crateras Polares: crateras em volta dos polos em que o Sol nunca chega ao fundo, onde fica o Regolito Gelado.

### Cavernas

- Tem cavernas embaixo de toda a Lua: uma câmara com túneis saindo dela, uma fenda aberta para o céu em cima, e uma boca por onde um dos túneis sai, numa encosta ou numa planície.
- Embaixo dos mares ficam os tubos de lava, com até vinte blocos de largura e paredes de Basalto dos Mares. O teto tem uma fileira de aberturas, e embaixo de cada uma fica um monte do regolito que caiu, bem na luz.
- Nos mares também tem poços, como o do Mare Tranquillitatis: buracos com a borda quebrada em degraus, que descem até uma cavidade embaixo do basalto. Nas terras altas tem uns menores.

## O que pode dar errado

> [!WARNING]
> Não tem ar. Fora de uma sala selada, o seu fôlego acaba como se você estivesse debaixo d'água, e aí você morre. Do lado de fora, o único ar é o dos tanques do [Traje Lunar](jsspace:lunar_suit), com as quatro peças no corpo.

> [!CAUTION]
> Fogo precisa de ar. Tochas, lanternas, velas e fogueiras só queimam dentro de uma sala selada com ar, e gastam o oxigênio dela. A fornalha também só queima combustível onde um fogo queimaria. Para iluminar a base, use luzes que não queimam nada, como pedra luminosa ou lâmpada de redstone. Nas configurações do J's Space dá para deixar tochas, lanternas, velas e fogueiras queimarem em qualquer lugar.

> [!NOTE]
> Tudo o que é vivo cai devagar lá, com a gravidade da Lua, {{jsspace:moon_gravity}}. Um pulo seu vai bem mais alto, e a descida demora.

> [!NOTE]
> Se você morrer na Lua, volta para a sua cama de lá, desde que ela esteja numa sala selada com ar. Se não tiver, volta para a cabine do módulo em que pousou, se ela ainda estiver inteira e com ar. E se nem isso, volta para casa, no Overworld.

> [!PROBLEM] A radiação vai se acumulando aos poucos.
> A radiação do céu chega em todo lugar aberto. Cada bloco sólido em cima de você barra a maior parte dela, então more embaixo de um teto de rocha ou regolito. O Colete Antirradiação, no traje, barra mais um pouco.

> [!PROBLEM] O pouso fica retido na órbita.
> O foguete está sem pernas, ou com propelente de menos para frear, e o servidor prefere segurar ele lá em cima do que deixar cair. Também pode ser que o servidor só deixe pousar quem já conhece os perigos do mundo, o que nada ensina nesta versão: a página da [descida](jsspace:coming_down) diz qual opção desligar.

> [!PROBLEM] O foguete se espatifa no chão.
> Ele estava sem pernas, ou não tinha propelente para frear os {{jsspace:moon_landing_delta_v}} da descida. Ponha Pernas de Pouso ou um Estágio de Descida do Módulo Lunar, e guarde essa quantia nos tanques.
