---
section: peripherals
order: 71
icon: jsc:vinyl_rw_drive
shows: [jsc:vinyl_rw_drive]
covers_family: jsc:vinyl_rw_drives
---
# A Unidade de Vinil RW

A Unidade de Vinil RW lê vinil e o corta. Há uma em cada era, e você a liga ao seu computador por um cabo de periférico como qualquer dispositivo. O Soundfoundry a comanda: o botão VNL nos seus visuais Legacy e Transition, e a sua página Vinil do Standard em diante.

Para gravar, ponha um disco de música no prato, do jogo ou de outro mod, e aperte Gravar. A unidade toca a música em voz alta na sala, e o Soundfoundry a grava, no tempo da própria música, num arquivo de áudio em Music/Vinyl. A gravação é guardada quando a música termina; parada antes, ela se perde.

Para cortar, ponha um Disco de Vinil Virgem no prato, escolha uma gravação e aperte Cortar. A unidade a corta, de novo no tempo da música, e o corte é o próprio disco original: discos de música são raros, e são a única coisa que uma cópia pode fazer. Só uma música que veio de um disco vai para um vinil. Discos de Vinil Virgens são feitos na Bancada de Eletrônica, com 2 folhas de PVC e 1 papel.

```scene
{"blocks": [{"state": "jsc:vinyl_rw_drive[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um Vinyl RW Drive. Arraste para girá-lo.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

> [!DEFINE] Prato
> O prato giratório da unidade, onde o disco fica enquanto toca ou é cortado.

O cabo dela se conecta no meio da parte de trás, ou você encosta a unidade no computador. A unidade não tem janela própria: você a comanda pelo Soundfoundry, no computador na outra ponta do cabo dela. Clique na unidade com um disco de música ou um Disco de Vinil Virgem para pô-lo no prato, e clique com a mão vazia para tirar o disco de novo. Enquanto a unidade grava ou corta, ela mantém o disco no prato.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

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
> Clique com o botão direito na unidade segurando um disco de música para pô-lo no prato.

> [!PROBLEM] Coloque um vinil virgem na unidade para cortar nele.
> Clique com o botão direito na unidade segurando um Disco de Vinil Virgem.

> [!PROBLEM] Só uma música que veio de um disco vai para um vinil.
> Corte uma gravação que a unidade fez de um disco, ou uma cópia dela.

> [!PROBLEM] A gravação não pôde ser guardada no disco do computador.
> Libere espaço no disco do computador e grave a música de novo.

> [!PROBLEM] A unidade já está trabalhando.
> Ela ainda está gravando ou cortando uma música. Espere a música terminar antes de começar outra.

> [!SEE] jsc:soundfoundry, jsc:peripheral_cables
