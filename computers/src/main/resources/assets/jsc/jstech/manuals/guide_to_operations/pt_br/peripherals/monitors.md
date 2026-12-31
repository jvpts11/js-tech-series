---
section: peripherals
order: 67
icon: jsc:monitor
shows: [jsc:monitor, jsc:touch_monitor]
covers_family: jsc:monitors
---
# Monitores

O monitor é a tela do computador. O bloco do computador é só o gabinete com as peças dentro: para ver o sistema dele, abrir programas e digitar alguma coisa, é na frente do monitor que você senta. O monitor é um periférico, então você liga ele ao computador com um cabo periférico, ou simplesmente coloca ele encostado no computador, sem cabo nenhum.

> [!DEFINE] Periférico
> Um aparelho que fica fora do gabinete, como um monitor, uma unidade de disco ou uma impressora, e que o computador alcança por um cabo próprio para isso.

> [!DEFINE] Cabo Periférico
> O cabo que liga um computador aos aparelhos dele. Ele não leva rede: para a rede existem os cabos de dados.

Para ter imagem você precisa de três coisas: um computador ligado ([](jsc:turning_on)), uma saída de vídeo nele, que vem de uma placa de vídeo ou de um processador com gráficos integrados ([](jsc:graphics_cards)), e o monitor conectado a ele.

Quando você coloca o monitor, o vidro já fica virado para você, e a porta do cabo fica no meio da parte de trás. É ali que o cabo periférico encosta. Se preferir não usar cabo, encoste o monitor em qualquer face do computador. O Mainframe e o WAN Gateway Computer são a exceção: você vê eles num Módulo de Console, do lado do gabinete ([](jsc:mainframe_modules)), e só os da Quince, que não aceitam módulos, têm um monitor encostado neles. O monitor não precisa de cabo de energia. Assim que ele encontra o computador, aparece uma linha em cima da sua hotbar com o nome do computador, onde ele está e quantos blocos de cabo existem entre os dois, ou avisando que o monitor está encostado nele.

São treze monitores, espalhados por seis eras. A Vintage tem quatro: o Mono I, que mostra tudo em branco, o Mono II, em verde, o Âmbar e o CGA, com dezesseis cores. O da Legacy é o primeiro monitor de tubo colorido de verdade. Da Transition em diante todos são telas planas coloridas, e a Standard, a Advanced e a Exa também têm um monitor de toque cada. A Exa ainda tem mais um, o Monitor Holográfico, que projeta a imagem no ar, em cima de uma base. Além desses treze, a Quince faz um monitor próprio para cada era, da Legacy à Advanced, que funciona como qualquer monitor da mesma era ([](jsc:quince_computers)).

Table: Os monitores

| Monitor | Era | Imagem | Junta com outros |
| --- | --- | --- | --- |
| Monitor Mono I | Vintage | Branca, mostra todo sistema em branco | Não |
| Monitor Mono II | Vintage | Verde | Não |
| Monitor Âmbar | Vintage | Âmbar | Não |
| Monitor CGA | Vintage | Dezesseis cores | Não |
| Monitor Legacy | Legacy | Tubo colorido | Não |
| Monitor Transition | Transition | Tela plana colorida | Sim |
| Monitor | Standard | Tela plana colorida | Sim |
| Monitor Colorido | Advanced | Tela plana colorida | Sim |
| Monitor de Toque | Standard | Tela plana colorida, com toque | Sim, com monitores de toque |
| Monitor de Toque Advanced | Advanced | Tela plana colorida, com toque | Sim, com monitores de toque |
| Monitor Exa | Exa | Tela plana colorida | Sim |
| Monitor de Toque Exa | Exa | Tela plana colorida, com toque | Sim, com monitores de toque |
| Monitor Holográfico | Exa | Uma projeção em cima da base | Não |

> [!DEFINE] Tela plana
> Um monitor que pode se juntar com outros iguais e virar uma tela grande: os da Transition, da Standard, da Advanced e da Exa.

Dá para fazer um telão com as telas planas. Coloque monitores do mesmo tipo lado a lado, encostados, na mesma parede e virados para o mesmo lado, e eles viram uma tela só. Só que juntos eles precisam fechar um retângulo inteiro: se tiver um buraco, um degrau na parede ou um canto faltando, cada um continua sendo um monitor separado. Como diz a descrição do item, "Junta-se aos monitores iguais ao lado numa tela só, de até 8 de largura e 6 de altura", então uma tela tem no máximo 48 monitores. Os monitores da Vintage e da Legacy não se juntam.

A tela grande fica com a forma da parede que você montou. Monitores lado a lado dão uma área de trabalho larga, de até 21:9: cabem mais janelas uma do lado da outra, o terminal tem mais colunas e o papel de parede é pintado nessa largura. Um quadrado de monitores, como dois por dois, só deixa tudo maior, na mesma forma de um. O MC-DOS, o firmware e os instaladores continuam do tamanho deles, no meio, com preto dos lados. Quando você tira um monitor, a área de trabalho volta para a forma do que sobrou.

```scene
{"balloons": [{"detail": "Monitores do mesmo tipo, encostados e virados para o mesmo lado, viram uma tela só.", "number": 1, "part": {"x": 15, "y": 0, "z": 14}, "text": "Um monitor de tela plana"}, {"detail": "Clique nele para ligar ou desligar a tela inteira.", "number": 2, "part": {"box": [13, 1, 15, 15, 3, 16], "x": 16, "y": 0, "z": 14}, "text": "Botão de energia"}], "blocks": [{"state": "jsc:monitor[facing=north,button=false,lit=true]", "x": 14, "y": 0, "z": 14}, {"state": "jsc:monitor[facing=north,button=false,lit=true]", "x": 15, "y": 0, "z": 14}, {"state": "jsc:monitor[facing=north,button=true,lit=true]", "x": 16, "y": 0, "z": 14}], "caption": "Três monitores de tela plana lado a lado na mesma parede, ligados. Só o do canto mostra o botão de energia. Arraste a cena para ver a parte de trás.", "height": 110}
```

Cada monitor ocupa uma saída de vídeo do computador. A saída de vídeo é um conector da placa de vídeo, ou da própria placa-mãe, e cada uma serve para um monitor só ([](jsc:graphics_cards)). Uma tela grande conta como um monitor: ela ocupa uma saída, e um cabo em qualquer um dos monitores dela já basta para todos.

> [!DEFINE] Saída de vídeo
> O conector de uma placa de vídeo, ou de uma placa-mãe, em que um monitor é ligado.

Um monitor aceso também gasta memória de vídeo, uma parte para cada bloco da tela, então uma tela de três monitores de largura gasta três. Quanto mais nova a era do monitor, mais memória cada bloco gasta:

```table
{"caption": "Memória de vídeo por bloco", "heads": ["Monitor", "Memória por bloco"], "rows": [[{"words": "Vintage, uma cor"}, {"amount": 64, "unit": "KB"}], [{"words": "Vintage, dezesseis cores"}, {"amount": 256, "unit": "KB"}], [{"words": "Legacy"}, {"amount": 4, "unit": "MB"}], [{"words": "Transition"}, {"amount": 16, "unit": "MB"}], [{"words": "Standard"}, {"amount": 64, "unit": "MB"}], [{"words": "Advanced"}, {"amount": 256, "unit": "MB"}], [{"words": "Exa"}, {"amount": 1, "unit": "GB"}]]}
```

O computador reserva a memória de vídeo primeiro para as janelas de programas gráficos, e o que sobra vai para os monitores, na ordem em que você ligou cada um. O monitor que não couber fica apagado.

O monitor continua mostrando o computador depois que você sai da frente dele. As janelas que você deixou abertas também continuam funcionando ali: um gerenciador pergunta de novo à rede a cada cinco segundos, para quem estiver vendo a tela, então uma parede de monitores vira uma sala de controle. Já o que é só seu fica como você deixou até você sentar de novo: a carteira, o Messenger, a senha de uma rede Wi-Fi.

Todo monitor tem um botão de energia na moldura. Ele liga e desliga só o monitor: o computador continua funcionando por trás, e para mexer no computador você usa o botão do gabinete. Numa tela grande, o botão do canto liga e desliga a tela inteira. Todo monitor já vem ligado.

Para sentar na frente do monitor, clique com o botão direito no vidro, em qualquer lugar que não seja o botão de energia. A tela do computador abre por cima do jogo, e tudo o que você clicar e digitar vai para ele. Numa tela grande, tanto faz em qual dos monitores você clica.

Da Legacy em diante, um monitor que está ligado mas sem imagem entra em repouso, e a luz dele fica âmbar. Já os da Vintage deixam a luz sempre acesa. Se o monitor estiver desligado, o clique no vidro não abre nada, só avisa "O monitor está desligado".

O monitor mostra o que o computador está fazendo desde o começo: o autoteste de quando ele liga, o Menu de Inicialização, o Setup, o instalador e o andamento de uma instalação. Num rack com um [KVM Switch](jsc:kvm_switch), é nele também que você escolhe qual máquina quer ver.

Só um jogador por vez senta num monitor. Se já tiver alguém nele, a linha em cima da sua hotbar diz quem é.

O som do computador também sai pelo monitor. Se você ligar alto-falantes, os dois tocam, até você escolher um deles nas configurações de som do sistema ([](jsc:speakers)).

Quem estiver por perto enxerga o que está na tela, com as janelas e tudo. As Configurações, o Gerenciador de Tarefas, o Gerenciador de Rede, o BorderLink e a janela Rede mostram no vidro a última resposta que o computador deu, e perguntam de novo a cada poucos segundos enquanto tiver um jogador vendo. Na janela Rede, quem olha de fora vê só os 64 itens que a rede mais tem e a linha de status: a lista inteira é só para quem está sentado no monitor.

> [!DEFINE] KVM
> Teclado, vídeo e mouse: um monitor e um teclado que servem para várias máquinas.

Os monitores de tubo, da Vintage e da Legacy, fazem um barulho quando ligam e quando desligam. As telas planas apagam em silêncio.

O monitor de toque você usa ali mesmo, no mundo, sem precisar sentar. O vidro dele fica rente à moldura, e embaixo tem o símbolo de toque. Mire no vidro e clique com o botão direito para tocar, segure e mova para arrastar, ou segure parado por um segundo para fazer o clique direito. O primeiro toque acorda a tela, e daí em diante cada toque vai direto para o computador. Agache para usar o bloco do jeito normal, e clique na moldura se quiser sentar na frente dele.

Quando você toca em algo que recebe texto, como um campo, um documento ou um prompt, aparece uma linha de digitação no lugar do chat. O que você digita vai para a tela na hora, Enter manda um Enter e Esc fecha a linha. Enquanto ela está aberta, o mouse continua mirando e o botão direito continua tocando. O Frames 10 e o Frames 11 também abrem o teclado virtual deles no vidro: o do Frames 10 fica embaixo, ao longo da área de trabalho, e o do Frames 11 flutua no meio. O botão Ocultar tira o teclado da frente até o próximo campo que você tocar. Nos outros sistemas, o texto entra só pela linha de digitação.

Os monitores de toque só se juntam com outros de toque do mesmo tipo, e viram uma tela de toque grande.

> [!DEFINE] Monitor de toque
> Uma tela plana que você usa tocando no vidro dela, no mundo: o Monitor de Toque, da Standard, o Monitor de Toque Advanced e o Monitor de Toque Exa.

O Monitor Holográfico não tem vidro nenhum: a imagem flutua em cima da base, no ciano da Exa, e por trás ela aparece espelhada. Ela nunca fica parada de todo: uma linha de luz desce por ela, a imagem balança um pouco e de vez em quando uma faixa escapa para o lado. Agache e clique na base para deixar a projeção um bloco mais larga, até quatro blocos, e clique mais uma vez para voltar a um. A linha em cima da sua hotbar diz a largura. Ele não se junta com nenhum outro monitor, e para sentar nele é só usar, como em qualquer monitor.

Se você deixar o Gerenciador de Rede aberto no Mapa, o Monitor Holográfico mostra a rede em 3D em vez de uma imagem chapada. Cada máquina aparece como o bloco que ela é, em um de três andares: em cima, o que leva para fora da rede; no meio, o Mainframe com os Subframes e os servidores; embaixo, os computadores que as pessoas usam. Cada uma tem o nome embaixo e uma linha de luz até onde ela está ligada, com pulsos correndo pelas linhas de quem está trabalhando. Uma máquina ocupada ou fora do ar ganha uma moldura âmbar. Quanto mais larga a projeção, mais cabe de cada nome.

No painel lateral do Mapa, "As peças dele, num holograma" mostra a máquina escolhida no meio, com as peças para fora dos dois lados, em grupos (a placa-mãe, os processadores, a memória, as placas de expansão, os discos e a fonte), cada grupo com nome e quantidade. "O Mapa num holograma" abre o Mapa e traz a rede de volta ([](jsc:network_manager)).

Dá para sentar no computador clicando na própria imagem, como se fosse na base.

Uma projeção dessas pesa para o computador. Ela guarda uma imagem para cada ângulo de onde pode ser vista, o que dá a memória de vídeo de quatro monitores para cada bloco de largura: 4 GB com um bloco, 16 GB com quatro. E enquanto está acesa ela mantém o computador trabalhando, com pelo menos quinze centésimos de tudo o que ele consegue fazer para cada bloco de largura. Na prática, ele gasta mais energia e esquenta mais, como em qualquer outro trabalho.

> [!DEFINE] Monitor Holográfico
> O monitor da Exa que não tem vidro: uma imagem projetada em cima de uma base, de um a quatro blocos de largura.

## Como fazer

A bancada de cada era monta os monitores dela ([](jsc:electronics_workbench)). Aqui está um monitor de cada era, do mais antigo ao mais novo. Os outros, como os de toque e o Holográfico, também saem da bancada da era deles, cada um com a sua receita.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_monitor
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_monitor
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_monitor
```

```recipes
type: jsc:standard_electronics
making: jsc:monitor
```

```recipes
type: jsc:advanced_electronics
making: jsc:color_monitor
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_monitor
```

## Se algo der errado

> [!PROBLEM] Nenhum computador encontrado ao alcance por um Cabo Periférico
> Leve o cabo periférico até o computador, sem passar do alcance da era dele ([](jsc:peripheral_cables)), ou encoste o monitor direto no computador.

> [!PROBLEM] O computador não tem saída de vídeo: instale uma placa de vídeo
> Coloque uma placa de vídeo no computador, ou use um processador com gráficos integrados ([](jsc:graphics_cards)).

> [!PROBLEM] As saídas de vídeo do computador estão todas em uso
> Cada placa de vídeo tem um número próprio de saídas. Coloque mais uma placa, ou tire um monitor.

> [!PROBLEM] O monitor diz "Memória de vídeo insuficiente" e mostra de quanto ele precisa.
> Use uma placa de vídeo com mais memória, menos monitores ou uma tela grande com menos blocos.

> [!PROBLEM] Sem sinal - o computador está desligado
> Ligue o computador no botão do gabinete.

> [!PROBLEM] Sem sinal - o computador está ligado, mas as peças dele não formam um computador: olhe a tela de montagem dele
> Abra o computador e corrija o que a lista TESTES dele aponta ([](jsc:build_refusals)).

> [!PROBLEM] Sem sinal - o computador está ligado, mas a placa-mãe dele não tem firmware: uma Pré-Instaladora o grava
> Grave o firmware na placa-mãe com uma Pré-Instaladora ([](jsc:firmware)).

> [!PROBLEM] O jogo diz que o monitor "não aceita este cabo deste lado".
> Encoste o cabo na parte de trás do monitor, do lado oposto ao vidro.

> [!PROBLEM] Sem sinal - o computador desativou este monitor
> Ative o monitor de novo ([](jsc:disable_device)).

> [!PROBLEM] O monitor está desligado
> Clique no botão de energia da moldura dele.

> [!PROBLEM] Este rack contém vários computadores - instale um KVM Switch para escolher um
> Instale um KVM Switch no rack ([](jsc:kvm_switch)).

> [!PROBLEM] O rack não contém nenhum computador para mostrar
> Coloque um computador no rack.

> [!PROBLEM] Nenhum computador vinculado
> Ligue o monitor a um computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] O monitor diz que outro jogador está usando ele.
> A tela é de quem sentou primeiro. Espere o outro jogador sair.

> [!SEE] jsc:peripheral_cables, jsc:graphics_cards, jsc:kvm_switch
