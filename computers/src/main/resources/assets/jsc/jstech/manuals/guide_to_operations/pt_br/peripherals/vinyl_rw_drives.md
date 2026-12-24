---
section: peripherals
order: 71
icon: jsc:vinyl_rw_drive
shows: [jsc:vinyl_rw_drive]
covers_family: jsc:vinyl_rw_drives
---
# A Unidade de Vinil RW

A Unidade de Vinil RW serve para copiar discos de música. Ela grava o disco num arquivo do computador, e depois passa essa gravação para um vinil virgem, que vira o mesmo disco de música. Tem uma em cada era, e você liga ela ao computador com um cabo periférico, como qualquer aparelho ([](jsc:peripheral_cables)).

Ela não tem tela própria: quem manda nela é o Soundfoundry, o programa de música, no computador do outro lado do cabo ([](jsc:soundfoundry)). No visual dele da Legacy e da Transition é o botão VNL, e da Standard em diante é a página Vinil. O Soundfoundry só roda num computador da Legacy ou mais novo, então uma unidade da Vintage também precisa de um desses, ligada com o cabo dele. Ele é instalado como qualquer outro programa ([](jsc:programs)).

Para gravar, coloque um disco de música no prato, do próprio jogo ou de outro mod, e aperte GRAV, ou Gravar o disco na página Vinil. A unidade toca a música em voz alta, e o Soundfoundry vai gravando no tempo da própria música, num arquivo de áudio que fica na pasta Vinyl, dentro da pasta de músicas do computador. A gravação só é guardada quando a música acaba, então se você parar antes, ela se perde.

Para passar a gravação para um vinil, o que no mundo dos discos se chama de cortar, coloque um Disco de Vinil Virgem no prato, escolha a gravação e aperte CORT, ou Cortar no vinil na página Vinil. Isso também leva o tempo da música, e no fim o vinil vira o disco original mesmo. Discos de música são raros, e essa é a única coisa do jogo que uma cópia consegue fazer. Só que vale apenas para músicas que vieram de um disco. O Disco de Vinil Virgem é feito na Bancada de Eletrônica, com 2 Chapas Finas de PVC e 1 papel.

```scene
{"blocks": [{"state": "jsc:vinyl_rw_drive[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Uma Unidade de Vinil RW. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

> [!DEFINE] Prato
> A parte giratória da unidade, em que o disco fica enquanto toca ou é cortado.

O cabo dela encaixa no meio da parte de trás, ou você encosta a unidade no computador. Clique nela com um disco de música ou com um Disco de Vinil Virgem para colocar ele no prato, e clique com a mão vazia para tirar. Enquanto ela está gravando ou cortando, o disco fica preso no prato.

## Como fazer

A bancada de cada era monta a unidade dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_vinyl_rw_drive
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_vinyl_rw_drive
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_vinyl_rw_drive
```

```recipes
type: jsc:standard_electronics
making: jsc:vinyl_rw_drive
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_vinyl_rw_drive
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_vinyl_rw_drive
```

## Se algo der errado

> [!PROBLEM] Coloque um disco de música na unidade para gravá-lo.
> O prato está vazio. Clique com o botão direito na unidade, com um disco de música na mão.

> [!PROBLEM] Coloque um vinil virgem na unidade para cortar nele.
> Clique com o botão direito na unidade, com um Disco de Vinil Virgem na mão.

> [!PROBLEM] Só uma música que veio de um disco vai para um vinil.
> Escolha uma gravação que a unidade fez de um disco, ou uma cópia dela.

> [!PROBLEM] A gravação não pôde ser guardada no disco do computador.
> Libere espaço no disco do computador e grave a música de novo.

> [!PROBLEM] A unidade já está trabalhando.
> Ela ainda está gravando ou cortando outra música. Espere essa acabar para começar a próxima.

> [!SEE] jsc:soundfoundry, jsc:peripheral_cables
