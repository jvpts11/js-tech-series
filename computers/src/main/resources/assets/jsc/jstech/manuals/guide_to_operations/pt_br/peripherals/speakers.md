---
section: peripherals
order: 75
icon: jsc:speaker
covers_family: jsc:speakers
---
# Alto-falantes e o subwoofer

O alto-falante toca o som do computador em outro lugar que não o monitor. A Vintage não tem alto-falante, só da Legacy em diante. Para usar, ligue ele ao computador com um cabo periférico, mas não por um hub, porque um hub não leva som ([](jsc:peripheral_cables)).

O computador precisa ter uma saída de áudio, e cada saída serve para dois alto-falantes. Uma placa de som tem uma, e toda placa-mãe da Transition em diante também. As placas-mãe da Vintage e da Legacy não têm nenhuma, então nelas você precisa colocar uma placa de som antes ([](jsc:sound_cards)).

```scene
{"blocks": [{"state": "jsc:speaker[facing=south,lit=false]", "x": 0, "y": 0, "z": 0}], "caption": "Um alto-falante. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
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

Quando você coloca um alto-falante, a frente dele vira para você e o cabo encaixa no meio da parte de trás, ou você encosta ele no computador. Cabo de energia ele não usa, e a luzinha dele fica acesa enquanto o computador está ligado. Clique nele para abrir a janela.

> [!DEFINE] Estéreo
> Uma gravação com dois canais: o lado esquerdo e o lado direito.

Com dois alto-falantes, um de cada lado do monitor, a música toca em estéreo: olhando para o monitor, o da esquerda toca o lado esquerdo e o da direita, o direito. Um alto-falante sozinho toca os dois lados, e um que esteja bem na frente ou bem atrás do monitor também. Se você tiver vários monitores, os lados são medidos a partir de um só, o mais baixo, então coloque o par um de cada lado do conjunto todo.

Você não precisa configurar nada disso. O alto-falante descobre o lado dele pela posição, e a janela mostra qual é, em CANAL:

Table: O canal de um alto-falante

| Canal | O que ele toca |
| --- | --- |
| Mono, sozinho | Os dois lados, porque é o único alto-falante do computador. |
| Mono | Os dois lados, sendo um entre vários alto-falantes. |
| Esquerdo, pela posição | O lado esquerdo, por causa da posição dele em relação ao monitor. |
| Direito, pela posição | O lado direito, por causa da posição dele em relação ao monitor. |
| Inativo: só monitor | Nada: o som do computador está saindo só pelo monitor. |
| Nenhum | Nada: o alto-falante não está ligado ao computador, ou o computador desativou ele. |

Por onde o som sai é uma escolha do sistema do computador. Nas Configurações, na página Som, a Saída pode ser Monitor, Alto-falantes ou Ambos. Se só um dos dois estiver ligado, o som vai para ele, não importa o que esteja escolhido.

A janela também diz o que ele TOCA. O da Legacy toca "22 kHz, graves e agudos cortados", ou seja, perde os graves e os agudos. O satélite da Transition toca "Graves cortados: sem subwoofer". Os da Standard em diante tocam "A faixa inteira".

> [!DEFINE] Satélite
> O alto-falante pequeno do conjunto da Transition, que toca tudo menos os graves.

> [!DEFINE] Subwoofer
> Uma caixa que toca os graves que faltam nos satélites. Ela não tem cabo próprio.

Para usar o subwoofer, encoste ele em um dos alto-falantes da Transition ligados ao computador, em qualquer uma das seis faces. A partir daí, todos os alto-falantes da Transition desse computador passam a tocar os graves também. Um subwoofer por computador já basta, o segundo não muda nada.

Dê um nome a cada alto-falante, de até 32 caracteres. É pelo nome que os programas encontram ele, então dois alto-falantes do mesmo computador não podem ter nomes iguais. Digite o nome no campo NOME da janela: ele vale assim que você fecha a janela, sem botão nenhum para apertar. Se outro alto-falante já tiver aquele nome, ele não é aceito e fica o que estava antes.

## Como fazer

A bancada de cada era monta os alto-falantes dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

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

O subwoofer é feito na bancada da Transition:

```recipes
type: jsc:transition_electronics
making: jsc:transition_subwoofer
```

## Se algo der errado

> [!PROBLEM] Não sai som nenhum do alto-falante.
> Olhe o CANAL dele. "Nenhum" quer dizer que ele não está ligado, ou foi desativado. "Inativo: só monitor" quer dizer que o sistema está mandando o som só para o monitor: mude a Saída na página Som das Configurações. Se o canal estiver certo, aumente o volume e veja se o computador tem mais do que o PC speaker, que só faz bipes ([](jsc:sound_cards)).

> [!PROBLEM] Os sons do sistema saem, mas a música não.
> Aumente Jukebox/Blocos Musicais nas opções de Música e sons do Minecraft. A música do Soundfoundry, dos outros tocadores e dos jogos segue esse controle, e não o que se chama Música, que é o da trilha do próprio jogo.

> [!PROBLEM] A música está sem graves.
> Encoste um subwoofer da Transition em um dos alto-falantes da Transition ligados ao computador.

> [!PROBLEM] A janela do alto-falante diz "Sem ligação".
> Ligue ele ao computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] Outro alto-falante já tem esse nome.
> Escolha outro nome para este.

> [!SEE] jsc:sound_cards, jsc:peripheral_cables, jsc:monitors
