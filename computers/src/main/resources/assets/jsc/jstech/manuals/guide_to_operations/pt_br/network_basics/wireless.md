---
section: network_basics
order: 100
icon: jsc:standard_access_point
shows: [jsc:standard_access_point]
covers_family: jsc:wireless
---
# Wi-Fi: access points e placas Wi-Fi

A partir da era Legacy, um computador pequeno pode entrar na rede sem cabo próprio. Você põe uma placa Wi-Fi nele e instala um Access Point Sem Fio na rede, ao alcance dele. O access point dá a rede a que está ligado por cabo a todo computador com placa ao seu redor.

> [!DEFINE] Access Point Sem Fio
> Um aparelho de rede que dá a sua rede aos computadores com placa Wi-Fi ao seu alcance.

> [!DEFINE] Placa Wi-Fi
> Uma placa de expansão que liga um computador pequeno à rede por um access point em vez de um cabo.

```scene
{"balloons": [{"detail": "Fica numa mesa; o seu cabo entra por trás.", "number": 1, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 0, "y": 1, "z": 0}, "text": "O da Legacy"}, {"detail": "Preto brilhante, com três antenas.", "number": 2, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 1, "y": 1, "z": 0}, "text": "O da Transition"}, {"detail": "Fica pendurado no teto, na sua placa.", "number": 3, "part": {"box": [3, 13, 3, 13, 16, 13], "x": 2, "y": 1, "z": 0}, "text": "O da Standard"}, {"detail": "Fica numa parede, na sua placa.", "number": 4, "part": {"box": [2, 2, 0, 14, 14, 3], "x": 3, "y": 1, "z": 1}, "text": "O da Advanced"}], "blocks": [{"state": "minecraft:spruce_planks", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_access_point[facing=south,mount=desk]", "x": 0, "y": 1, "z": 0}, {"state": "minecraft:spruce_planks", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_access_point[facing=south,mount=desk]", "x": 1, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 2, "y": 2, "z": 0}, {"state": "jsc:standard_access_point[facing=south,mount=ceiling]", "x": 2, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 3, "y": 1, "z": 0}, {"state": "jsc:advanced_access_point[facing=south,mount=wall]", "x": 3, "y": 1, "z": 1}], "caption": "Os quatro pontos de acesso: o da Legacy e o da Transition nas suas mesas, o da Standard sob um teto e o da Advanced numa parede. Arraste para girá-los.", "height": 120, "view": {"pitch": -12.0, "yaw": -20.0, "zoom": 1.6}}
```

A {{table}} mostra os access points.

Table: Os access points

| Era | Padrão | Alcance | Velocidade |
| --- | --- | --- | --- |
| Legacy | 802.11b/g | 24 blocos | 4 itens por tick |
| Transition | 802.11n | 32 blocos | 16 itens por tick |
| Standard | 802.11ac | 48 blocos | 64 itens por tick |
| Advanced | Wi-Fi 6 | 64 blocos | 128 itens por tick |
| Exa | Wi-Fi 8 | 80 blocos | 256 itens por tick |

## Instalando um access point

Um access point recebe uma linha, o cabo de acesso da sua era ou de uma mais antiga, e não consome energia. O cabo chega por uma face só. O do Legacy e o do Transition ficam sobre uma mesa, virados para você, e recebem os cabos por trás. O do Standard, o do Advanced e o da Exa são presos no teto ou numa parede pela placa de montagem, e recebem os cabos pela face onde estão presos; tire esse bloco e o access point cai junto.

Por isso os cabos de um access point de fixar passam por dentro do teto ou da parede onde ele está preso. Passe-os num bloco de cabo ali: um bloco de cabo que traz ao access point uma linha que ele aceita o segura, nu ou atrás de uma facade do próprio bloco da parede, que parece a parede em volta e deixa os cabos ligados através dela.

As luzes dizem como ele está: a de energia sempre acesa, e as duas de tráfego piscando enquanto está numa rede. Vários access points no mesmo lugar não brigam: cada computador entra pelo mais próximo de um Wi-Fi que ele conhece, e um access point aceita qualquer número de computadores.

## O Wi-Fi da rede

Todos os access points de uma rede levam o mesmo Wi-Fi, que o Network Manager no Mainframe da rede define na aba Sem fio: o nome, uma senha e se ele pede essa senha. Sem mexer, ele é aberto e tem o nome da rede. A aba também lista cada access point da rede, onde ele está, a sua era, o seu alcance, quantos aparelhos estão na rede através dele e se está ligado.

Um celular, um PDA ou um tablet só entra num Wi-Fi que você escolheu para ele, como um de verdade. Abra as configurações dele e a página de Wi-Fi: ela lista as redes ao alcance pelo nome, a mais forte primeiro, com um cadeado nas que pedem senha. Toque numa para entrar, digitando a senha quando ela pedir. Daí em diante o aparelho entra sozinho sempre que ela está ao alcance, até a senha da rede mudar; as configurações dele dizem o nome do Wi-Fi em que ele está.

Um computador com placa Wi-Fi faz o mesmo: só entra num Wi-Fi que você escolheu no sistema dele. Num desktop, clique no ícone de rede do painel, e o sistema mostra a sua própria lista, como o de verdade: a janela Conexão de rede sem fio do Frames XP, a lista sobre a bandeja do Frames 7, os painéis do Frames 10 e do Frames 11, os menus e applets de rede do GNOME, do KDE e do Cinnamon. No Quince OS X e no quinceOS, o leque da barra de menus abre o menu AirPort, que as caras mais novas chamam de Wi-Fi; no Quince OS 9, o AirPort fica no menu da maçã. Cada um pede a senha onde o seu sistema pedia. Uma caixa como Conectar automaticamente ou Lembrar esta rede, deixada desmarcada, entra na rede só desta vez. Quando o computador está num Wi-Fi, o ícone de rede mostra o sinal em barras.

No prompt, as ferramentas do próprio sistema fazem isso: o nmcli no Linux ([](jsc:wifi_commands)), as wireless tools e o wpa_supplicant no Linux do Legacy, o ifconfig e o serviço netif no FreeBSD ([](jsc:freebsd_wifi)), e o netsh no Frames a partir do 7 ([](jsc:wifi_verbs)). O Frames 95, o KDE 2, o GNOME 1, o CDE, o MC-DOS e o Quince System não tinham Wi-Fi próprio, por isso uma placa num computador com eles fica sem uso.

## As placas

Cada era tem a sua placa Wi-Fi: PCI no Legacy, PCI Express depois. Ela vai num Computador Pessoal, num Computador de Crafting ou num Computador de Gerenciamento de Cluster; o Mainframe e os racks ficam no backbone, por cabo. A placa não consome nada. Um computador que tem cabo continua a usar o cabo, com placa ou sem. Os all-in-ones da Quince, a partir do qRusset G3, não têm slot para placa: a placa-mãe deles leva o Wi-Fi da sua era, e eles entram num Wi-Fi sem placa, como os de verdade.

Uma ligação anda na velocidade do mais velho dos dois lados, como no Wi-Fi de verdade: uma placa Standard por um access point Legacy anda a 4 itens por tick. As cópias de arquivos e de músicas pela rede não vão mais rápido que isso. O Network Manager mostra cada access point como um nó ACCESS POINT no seu cabo, e a ligação do computador como Wi-Fi; escolha o computador na lista Devices para ler qual lado dita a velocidade ([](jsc:network_manager)).

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_access_point
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_access_point
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_access_point
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_access_point
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_access_point
```

## Se algo der errado

> [!PROBLEM] Um computador com placa não entra na rede.
> Ele só entra num Wi-Fi que você escolheu: clique no ícone de rede do painel dele e escolha a rede. Se ela está na lista mas ele não entra, ponha-o ao alcance do access point, ou confira se o access point tem cabo: as luzes de tráfego piscando.

> [!PROBLEM] O painel de um computador não mostra lista de Wi-Fi.
> O sistema dele não tinha Wi-Fi próprio (Frames 95, KDE 2, GNOME 1, CDE, MC-DOS, o Quince System). Instale um mais novo, ou dê um cabo ao computador.

> [!PROBLEM] Um celular ao alcance de um access point não está em rede nenhuma.
> Ele só entra num Wi-Fi que você escolheu para ele: abra as configurações dele, depois a página de Wi-Fi, e toque na rede. Se ele já entrava e parou, a senha da rede mudou: escolha a rede de novo e digite a senha nova.

> [!PROBLEM] Um access point de fixar não vai para onde você clica.
> Ele diz o porquê acima da sua barra de itens. Ele vai no teto ou numa parede, nunca no chão: para uma mesa, use o do Legacy ou o do Transition. Onde ele se prende tem de ser uma face sólida, ou um bloco de cabo que traz a ele uma linha que ele aceita.

O Manual da Rede Sem Fio trata de tudo isso a fundo, com a lista de cada sistema desenhada como ele a mostra ([](jsc:wifi_handbook_overview)).

> [!SEE] jsc:routers, jsc:data_cables, jsc:network_manager
