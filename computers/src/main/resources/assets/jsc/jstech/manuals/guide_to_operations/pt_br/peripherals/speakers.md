---
section: peripherals
order: 75
icon: jsc:speaker
covers_family: jsc:speakers
---
# Alto-falantes e o subwoofer

Um alto-falante toca o som do computador em outro lugar que não o monitor. O Vintage não tem alto-falante; o Legacy e as eras seguintes têm. Conecte um alto-falante ao computador com um Cabo Periférico. Ele usa uma saída de áudio da placa de som, ou da placa-mãe a partir do Transition, e cada saída de áudio alimenta dois alto-falantes.

```scene
{"blocks": [{"state": "jsc:speaker[facing=south,lit=false]", "x": 0, "y": 0, "z": 0}], "caption": "Uma caixa de som. Arraste para girá-la.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

Table: Os alto-falantes

| Alto-falante | Era |
| --- | --- |
| Artisan ToneWorks | Legacy |
| Artisan Inspira 2.1 | Transition, um satélite |
| Subwoofer Artisan Inspira 2.1 | Transition, o subwoofer |
| Artisan WattWorks T20 | Standard |
| Artisan Cobble | Advanced |
| Artisan Cobble X | Exa |

Um alto-falante vira a frente para você quando você o coloca, e o cabo dele se conecta no meio da parte de trás; ou você o encosta no computador. Ele não recebe cabo de energia próprio, e a luz dele fica acesa enquanto o seu computador funciona. Clique num alto-falante para abrir a janela dele.

> [!DEFINE] Estéreo
> Uma gravação com dois canais: um lado esquerdo e um lado direito.

Dois alto-falantes ao lado de um monitor tocam uma gravação estéreo: o da esquerda, para quem olha o monitor, toca o lado esquerdo, e o da direita toca o lado direito. Um alto-falante sozinho, ou um que não fica ao lado de um monitor, toca os dois lados.

A janela do alto-falante tem um CANAL, com uma destas opções:

Table: O canal de um alto-falante

| Canal | O que toca |
| --- | --- |
| Mono, sozinho | Os dois lados, como o único alto-falante do computador. |
| Mono | Os dois lados, como um de vários alto-falantes. |
| Esquerda, pela posição | O lado esquerdo, pela sua posição ao lado do monitor. |
| Direita, pela posição | O lado direito, pela sua posição ao lado do monitor. |
| Desligado: só o monitor | Nenhum som deste alto-falante: o som do computador toca apenas pelo monitor. |
| Nenhum | Nenhum som, para um alto-falante que não está conectado ao computador. |

A janela do alto-falante também mostra o que ele TOCA. Um alto-falante Legacy toca "22 kHz, graves e agudos cortados", então os graves e os agudos são cortados. Um satélite Transition toca "Graves cortados: sem subwoofer". Um alto-falante do Standard em diante toca "A faixa inteira".

> [!DEFINE] Satélite
> O alto-falante pequeno do conjunto Transition, que toca tudo menos os graves.

> [!DEFINE] Subwoofer
> Uma caixa, sem cabo próprio, que toca os graves que os satélites deixam de fora.

Encoste um subwoofer em um dos alto-falantes Transition conectados ao computador, em qualquer uma das seis faces desse alto-falante. Então os alto-falantes Transition do computador também tocam os graves. Um computador precisa de apenas um subwoofer: um segundo não acrescenta nada.

Dê a cada alto-falante um nome de até 32 caracteres. Os programas encontram um alto-falante pelo nome, então dois alto-falantes de um mesmo computador não podem ter o mesmo nome. Digite o nome no campo NOME da janela do alto-falante: ele fica guardado enquanto você digita, sem botão para apertar.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_speaker
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_speaker
```

```recipes
type: jsc:standard_electronics
making: jsc:speaker
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_speaker
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_speaker
```

## Se algo der errado

> [!PROBLEM] A música não tem graves.
> Encoste um subwoofer Transition em um dos alto-falantes Transition conectados.

> [!PROBLEM] A janela do alto-falante diz "Sem ligação".
> Conecte o alto-falante ao computador com um Cabo Periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] Outro alto-falante já tem esse nome
> Escolha outro nome para este alto-falante.

> [!SEE] jsc:sound_cards, jsc:peripheral_cables, jsc:monitors
