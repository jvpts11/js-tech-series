---
section: network_basics
order: 100
icon: jsc:standard_access_point
shows: [jsc:standard_access_point]
covers_family: jsc:wireless
---
# Wi-Fi: access points e placas Wi-Fi

A partir da era Legacy, um computador pequeno não precisa mais de cabo próprio para entrar na rede. Você coloca uma placa Wi-Fi nele e instala um Access Point Sem Fio na rede, perto o bastante. O access point pega a rede que chega pelo cabo dele e distribui para todos os computadores com placa que estiverem por perto, e também para os seus celulares, PDAs e tablets ([](jsc:portables)).

> [!DEFINE] Access Point Sem Fio
> O aparelho que distribui a rede para os computadores com placa Wi-Fi que estiverem ao alcance dele.

> [!DEFINE] Placa Wi-Fi
> Uma placa de expansão que coloca um computador pequeno na rede por um access point, no lugar do cabo.

Resumindo, você deve:

1. Colocar um access point perto do computador e levar até ele o cabo de acesso, a partir de um roteador da rede ([](jsc:routers)). Quando ele entra na rede, as duas luzes de tráfego começam a piscar.
2. Colocar uma placa Wi-Fi em um slot livre do computador.
3. No sistema do computador, abrir a lista de redes Wi-Fi e escolher a sua pelo nome.
4. Olhar o ícone de rede: se ele mostra as barras de sinal, o computador já está na rede.

```scene
{"balloons": [{"detail": "Fica em cima da mesa, e o cabo entra por trás.", "number": 1, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 0, "y": 1, "z": 0}, "text": "O da Legacy"}, {"detail": "Preto brilhante, com três antenas.", "number": 2, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 1, "y": 1, "z": 0}, "text": "O da Transition"}, {"detail": "Fica preso no teto, pela placa de montagem.", "number": 3, "part": {"box": [3, 13, 3, 13, 16, 13], "x": 2, "y": 1, "z": 0}, "text": "O da Standard"}, {"detail": "Fica preso na parede, pela placa de montagem.", "number": 4, "part": {"box": [2, 2, 0, 14, 14, 3], "x": 3, "y": 1, "z": 1}, "text": "O da Advanced"}], "blocks": [{"state": "minecraft:spruce_planks", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_access_point[facing=south,mount=desk]", "x": 0, "y": 1, "z": 0}, {"state": "minecraft:spruce_planks", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_access_point[facing=south,mount=desk]", "x": 1, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 2, "y": 2, "z": 0}, {"state": "jsc:standard_access_point[facing=south,mount=ceiling]", "x": 2, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 3, "y": 1, "z": 0}, {"state": "jsc:advanced_access_point[facing=south,mount=wall]", "x": 3, "y": 1, "z": 1}], "caption": "Quatro dos access points: o da Legacy e o da Transition em cima da mesa, o da Standard no teto e o da Advanced na parede. Arraste para girar.", "height": 120, "view": {"pitch": -12.0, "yaw": -20.0, "zoom": 1.6}}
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

O alcance é medido em linha reta, e parede nenhuma atrapalha. A distância também não deixa a conexão mais lenta: as barras do sinal caem conforme você se afasta, mas a velocidade é a mesma até o limite do alcance.

## Instalando um access point

Um access point só precisa de um cabo, o de acesso, da era dele ou de uma mais antiga. Energia ele não gasta. Esse cabo entra por uma face só, e qual delas depende do modelo. O da Legacy e o da Transition ficam em cima de uma mesa, virados para você, e o cabo entra por trás. O da Standard, o da Advanced e o da Exa são presos no teto ou na parede por uma placa de montagem, e o cabo entra justamente pela face em que estão presos. Se você tirar o bloco que segura um deles, ele cai junto.

Por isso, o cabo de um access point desses passa por dentro do teto ou da parede. Coloque um bloco de cabos ali, com o cabo que ele aceita, e isso já basta para segurar o access point. Se quiser esconder o cabo, cubra ele com uma facade feita do mesmo bloco da parede: ela fica com cara de parede, e o cabo continua ligado por trás ([](jscore:saw)).

As luzes contam como ele está: a de energia fica sempre acesa, e as duas de tráfego piscam enquanto ele está em uma rede. Pode colocar vários no mesmo lugar sem medo, porque eles não brigam. Cada computador entra pelo mais próximo que seja de um Wi-Fi conhecido, e não existe limite de computadores por access point.

## O Wi-Fi da rede

Todos os access points de uma rede transmitem o mesmo Wi-Fi. Quem define como ele é, com nome, senha e se a senha é exigida, é a aba Sem fio do Gerenciador de Rede, no Mainframe ([](jsc:network_manager)). Enquanto ninguém mexe nisso, ele é aberto e leva o nome da rede, ou seja, qualquer um que estiver ao alcance entra. A mesma aba lista os access points da rede, com a posição, a era, o alcance, quantos aparelhos estão usando cada um e se ele está ligado.

Um celular, um PDA ou um tablet só entra em um Wi-Fi que você escolheu, como um de verdade. Abra os Ajustes dele e vá na página de Wi-Fi: lá aparecem as redes ao alcance, a de sinal mais forte primeiro, com um cadeado nas que pedem senha. Toque na sua e digite a senha, se ela pedir. Depois disso, ele entra sozinho sempre que ela estiver por perto, até alguém trocar a senha da rede. Os Ajustes também dizem em qual Wi-Fi ele está.

Com um computador é igual: ele só entra no Wi-Fi que você escolher no sistema dele. Em um sistema com área de trabalho, a lista fica no mesmo lugar em que ficava no sistema de verdade:

Table: Onde cada área de trabalho mostra o Wi-Fi

| Área de trabalho | Onde fica |
| --- | --- |
| Frames XP | O ícone de rede da barra de tarefas abre a janela Conexão de rede sem fio |
| Frames 7 | O ícone de rede abre uma lista em cima da barra de tarefas |
| Frames 10 e Frames 11 | O ícone de rede abre um painel |
| GNOME, KDE e Cinnamon | No menu ou no applet de rede do painel |
| Quince OS X e quinceOS | O leque na barra de menus abre o menu AirPort, que nos sistemas mais novos se chama Wi-Fi |
| Quince OS 9 | Em AirPort, no menu da fruta |

Cada um pede a senha onde o sistema original pedia. Se aparecer uma opção como Conectar automaticamente ou Lembrar esta rede e você deixar desmarcada, a conexão vale só para aquela vez. E quando o computador está em um Wi-Fi, o ícone de rede mostra o sinal em barras.

No prompt, você usa as ferramentas do próprio sistema: o nmcli no Linux ([](jsc:wifi_commands)), as wireless tools e o wpa_supplicant no Linux da Legacy, o ifconfig e o serviço netif no FreeBSD ([](jsc:freebsd_wifi)), e o netsh no Frames, do 7 em diante ([](jsc:wifi_verbs)). Já o Frames 95, o KDE 2, o GNOME 1, o CDE, o MC-DOS e o Quince System nunca tiveram Wi-Fi, então uma placa em um computador com um deles não serve para nada.

## As placas

Cada era tem a sua placa Wi-Fi: a da Legacy é PCI, e as seguintes são PCI Express. Ela serve em um Computador Pessoal, em um Computador de Crafting ou em um Computador de Gerenciamento de Cluster. O Mainframe e os racks ficam de fora, porque usam o backbone, por cabo. A placa não consome energia, e se o computador já tiver um cabo ligado, é o cabo que ele usa, com placa ou sem.

Dois tipos de computador dispensam a placa. Os all-in-ones da Quince, do qRusset G3 em diante, nem têm slot para ela: o Wi-Fi da era deles já vem na placa lógica, como nos de verdade. E os notebooks também já vêm com Wi-Fi, a partir da Legacy ([](jsc:notebooks)).

A velocidade da conexão é a da ponta mais antiga, como acontece com Wi-Fi na vida real. Uma placa Standard em um access point Legacy, por exemplo, anda a 4 itens por tick, e copiar arquivos ou músicas pela rede também não passa disso. No Gerenciador de Rede, cada access point aparece como um nó ACCESS POINT, e a ligação do computador aparece como Wi-Fi. Escolha o computador na aba Dispositivos para ver qual das duas pontas está segurando a velocidade.

## Como fazer

Cada era monta o seu na bancada dela ([](jsc:electronics_workbench)). Aqui está a receita do access point de cada era, do mais antigo ao mais novo. A placa Wi-Fi também é feita na bancada da era dela.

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
> Ele só entra em um Wi-Fi que você escolheu: clique no ícone de rede do painel e escolha a sua. Se ela está na lista mas ele não entra, chegue mais perto do access point ou veja se o cabo dele está ligado, com as luzes de tráfego piscando.

> [!PROBLEM] As luzes de tráfego do access point não piscam.
> Nenhuma rede está chegando nele. Leve até ele o cabo de acesso da era dele ou de uma mais antiga, na face certa, e siga esse cabo até um roteador ([](jsc:data_cables)).

> [!PROBLEM] O painel do computador não mostra lista de Wi-Fi nenhuma.
> O sistema dele nunca teve Wi-Fi (Frames 95, KDE 2, GNOME 1, CDE, MC-DOS, o Quince System). Instale um mais novo, ou ligue o computador por cabo.

> [!PROBLEM] Um celular está perto do access point, mas não está em rede nenhuma.
> Ele só entra em um Wi-Fi que você escolheu: abra os Ajustes, vá na página de Wi-Fi e toque na rede. Se ele entrava e parou, a senha da rede mudou: escolha a rede de novo e digite a nova.

> [!PROBLEM] A placa Wi-Fi não entra no computador.
> Ela só serve em um Computador Pessoal, de Crafting ou de Gerenciamento de Cluster, em um slot livre do tipo dela: PCI para a da Legacy, PCI Express para as outras.

> [!PROBLEM] Um access point de teto ou parede não vai para onde você clica.
> A linha acima da hotbar diz o motivo. Ele vai no teto ou na parede, nunca no chão, então para uma mesa use o da Legacy ou o da Transition. E o lugar em que ele fica preso tem que ser uma face sólida, ou um bloco de cabos com um cabo que ele aceite.

Quer ir mais fundo? O Manual do Wi-Fi explica tudo isso em detalhes, com a lista de cada sistema desenhada como ela aparece na tela ([](jsc:wifi_handbook_overview)).

> [!SEE] jsc:routers, jsc:data_cables, jsc:network_manager
