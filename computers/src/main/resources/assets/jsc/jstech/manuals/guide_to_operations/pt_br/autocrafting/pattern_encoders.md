---
section: autocrafting
order: 144
icon: jsc:pattern_encoder
shows: [jsc:pattern_encoder]
covers_family: jsc:pattern_encoders
---
# O Codificador de Padrões

Um padrão que está em um computador não serve de nada para outro, então ele precisa viajar. O Codificador de Padrões é o aparelho que grava os padrões em mídias, como disquetes, discos e pen drives, para você levar de um computador a outro. Se você escreve os padrões no próprio Computador de Crafting, nem precisa dele: o botão Carregar do Estúdio de Patterns já coloca tudo no lugar ([](jsc:pattern_studio)).

Ligue o codificador ao computador que roda o Estúdio de Patterns com um Cabo Periférico, que entra no meio da parte de trás dele, ou deixe os dois encostados ([](jsc:peripheral_cables)). Para colocar uma mídia no compartimento, clique com o botão direito no codificador com ela na mão. Para tirar, agache e clique com o botão direito. E com a mão vazia, o botão direito abre um pequeno painel, que mostra o que o codificador está fazendo.

1. Escrever o padrão no Estúdio de Patterns.
2. Colocar no codificador uma mídia que possa ser gravada. Você faz as mídias na Bancada de Eletrônica da era delas ([](jsc:electronics_workbench)).
3. Apertar Gravar no Estúdio e esperar o painel do codificador dizer "Concluído".
4. Tirar a mídia e colocar em uma unidade ligada ao Computador de Crafting, que leia aquele tipo de mídia ([](jsc:drives)).
5. No Computador de Crafting, abrir o Gerenciador de Crafting e carregar o padrão que está na mídia ([](jsc:crafting_manager)).

Um padrão de crafting table vai para uma placa, e um de máquina vai para a interface da máquina dele. O arquivo continua na mídia, então a mesma mídia serve para ensinar vários computadores.

Cada era tem o seu codificador, e o que se chama só Codificador de Padrões é o da Standard. A {{table}} mostra o que cada um grava:

Table: As mídias que cada codificador grava

| Era do codificador | Mídias que ele grava |
| --- | --- |
| Vintage | Disquete |
| Legacy | CD-RW |
| Transition | DVD-RW e CD-RW |
| Standard | DVD-RW, CD-RW e pen drive |
| Advanced e Exa | BD-RE e pen drive |

E nem toda mídia aceita um padrão. Estas são as que um codificador consegue gravar:

Table: As mídias dos padrões

| Mídia | Era | Dá para gravar? |
| --- | --- | --- |
| Disquete | Vintage | sim |
| CD-RW | Legacy | sim |
| CD-ROM | Legacy | não |
| DVD-RW | Transition | sim |
| DVD-ROM | Transition | não |
| Pen drive | Standard | sim |
| BD-RE | Advanced | sim |
| BD-ROM | Advanced | não |

As que estão marcadas com não são só de leitura, por isso o codificador recusa. Já os pen drives são da Vaultis, e no jogo o nome deles é Vaultis Pocket.

## A bandeja de disco

Da Legacy em diante, o codificador grava discos, e o disco vai em uma bandeja. Aperte o botão de ejetar para ela sair, coloque o disco e aperte de novo, ou empurre a bandeja com a mão vazia. Com a bandeja para fora nada é gravado, e durante uma gravação ela não abre. Disquete e pen drive não usam a bandeja: eles entram no encaixe próprio, esteja ela aberta ou fechada.

```scene
{"balloons": [{"number": 1, "part": {"x": 1, "y": 0, "z": 1}, "text": "O Codificador de Padrões"}, {"detail": "Aperte o botão de ejetar para ela sair ou entrar.", "number": 2, "part": {"box": [2, 11, 12, 12, 13, 16], "x": 1, "y": 0, "z": 1}, "text": "A bandeja de disco"}, {"number": 3, "part": {"box": [12, 9, 15, 14, 11, 16], "x": 1, "y": 0, "z": 1}, "text": "O botão de ejetar"}], "blocks": [{"data": "{Media:{Size:1,Items:[{Slot:0,id:\"jsc:dvd_rw\",count:1}]},TrayOpen:1b}", "state": "jsc:pattern_encoder[facing=south]", "x": 1, "y": 0, "z": 1}], "caption": "Um Codificador de Padrões com a bandeja para fora e um DVD-RW em cima dela. Arraste para ver os outros lados.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.2}}
```

## Uma gravação, do começo ao fim

A gravação tem três fases: buscar o lugar na mídia, gravar e verificar. O visor mostra "Buscando", depois "Gravando" e o nome do arquivo, depois "Verificando" e o nome, e no fim "Concluído:" e o nome.

Table: O tempo de cada mídia

| Mídia | Velocidade de gravação | Busca | Verificação |
| --- | --- | --- | --- |
| Disquete | 250 bytes por tick | 20 ticks | 10 ticks |
| CD | 1.024 bytes por tick | 30 ticks | 10 ticks |
| DVD | 4.096 bytes por tick | 15 ticks | 5 ticks |
| Blu-ray | 16.384 bytes por tick | 12 ticks | 4 ticks |
| Pen drive | sem limite | 4 ticks | 2 ticks |

A busca é o tempo de achar o lugar na mídia, e a verificação é a releitura que confere se ficou tudo certo. Um segundo tem 20 ticks.

Na fila cabem até 8 gravações, e com ela cheia o codificador recusa a próxima. O arquivo leva o nome do padrão, com .craft no fim, e se já houver um igual na mídia, o nome muda um pouco para não apagar o outro. Se a conferência não bater, aparece "Falha na verificação" e o nome do arquivo.

Durante a gravação o compartimento fica travado, então o disco só sai quando ela termina. O painel também diz a qual computador o codificador está ligado, com "Conectado a" e o nome dele, ou "Não conectado" se não houver nenhum.

A {{table}} explica cada linha do painel:

Table: O painel do codificador

| Linha do painel | O que ela quer dizer |
| --- | --- |
| Pronto | O codificador está esperando um trabalho. |
| Insira uma mídia | O compartimento está sem nenhuma mídia para gravar. |
| Bandeja aberta | A bandeja está para fora, então nada é gravado até ela fechar. |
| Buscando | O codificador está procurando o lugar na mídia. |
| Gravando, e o nome do arquivo | O arquivo do padrão está sendo gravado. |
| Verificando, e o nome do arquivo | O arquivo gravado está sendo relido e comparado. |
| Concluído, e o nome do arquivo | O arquivo já está na mídia. |
| Cancelado | A gravação foi parada antes do fim. |
| Falha na gravação, e o motivo | A gravação não terminou: a mídia está cheia, ou está sem mídia. |

E quando você tenta uma coisa que ele não aceita, ele responde com uma destas mensagens:

Table: As mensagens do codificador

| Mensagem | O que ela quer dizer |
| --- | --- |
| A bandeja está fechada - aperte o botão de ejetar para abri-la. | A bandeja só abre e só recebe um disco depois que você aperta o botão de ejetar. |
| O compartimento já contém um disco - agache e clique para ejetá-lo. | Só cabe um disco, então tire o que está lá primeiro. |
| O codificador está gravando - aguarde até terminar. | Tem uma gravação rodando, e até ela acabar o compartimento e o botão de ejetar ficam travados. |

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_pattern_encoder
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_pattern_encoder
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_pattern_encoder
```

```recipes
type: jsc:standard_electronics
making: jsc:pattern_encoder
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_pattern_encoder
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_pattern_encoder
```

## Se algo der errado

> [!PROBLEM] O Estúdio de Patterns não enxerga o codificador.
> Ele não está ligado àquele computador. Ligue com um Cabo Periférico, no meio da parte de trás do codificador.

> [!PROBLEM] O Estúdio de Patterns diz "O compartimento do codificador está vazio".
> Coloque nele uma mídia que ele grave, e aperte Gravar de novo.

> [!PROBLEM] O painel diz "Falha na gravação: mídia cheia".
> O arquivo não cabe mais ali. Coloque uma mídia vazia e grave o padrão de novo.

> [!PROBLEM] A gravação não começa, e o painel diz "Bandeja aberta".
> O disco está em cima da bandeja aberta. Feche com o botão de ejetar, ou empurre a bandeja com a mão vazia.

> [!PROBLEM] O codificador diz "Um codificador Vintage grava apenas disquetes."
> Use uma das mídias que a {{table:-5}} lista para esse codificador.

> [!PROBLEM] O codificador diz "Um codificador Legacy grava apenas CDs."
> Use uma das mídias que a {{table:-5}} lista para esse codificador.

> [!PROBLEM] O codificador diz "Um codificador Transition grava apenas DVDs e CDs."
> Use uma das mídias que a {{table:-5}} lista para esse codificador.

> [!PROBLEM] O codificador diz "Este codificador grava DVDs, CDs e pen drives, não isso."
> Use uma das mídias que a {{table:-5}} lista para esse codificador.

> [!PROBLEM] O codificador diz "Um codificador Advanced grava apenas discos Blu-ray e pen drives."
> Use uma das mídias que a {{table:-5}} lista para esse codificador. O da Exa diz a mesma coisa.

> [!PROBLEM] O codificador diz "Esse disco é somente leitura e não pode ser gravado."
> Use um disco que aceite gravação, como mostra a {{table:-4}}.

> [!SEE] jsc:peripheral_cables, jsc:drives, jsc:pattern_studio, jsc:crafting_manager
