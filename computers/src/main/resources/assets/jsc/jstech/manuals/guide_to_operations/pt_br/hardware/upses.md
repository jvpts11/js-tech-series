---
section: hardware
order: 25
icon: jsc:standard_ups
shows: [jsc:standard_ups, jsc:rack_ups]
covers_family: jsc:upses
---
# Nobreaks

Um nobreak mantém seus computadores funcionando quando a energia cai. O MF PowerGuard é um bloco inteiro: você liga o cabo de energia na tomada no meio das costas ou de qualquer um dos lados, e cada computador encostado nele, em qualquer face, tira energia dele.

```scene
{"blocks": [{"state": "jsc:vintage_ups[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_ups[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_ups[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_ups[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_ups[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_ups[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "Os MF PowerGuard da Vintage, da Legacy, da Transition, da Standard, da Advanced e da Exa, da esquerda para a direita. Arraste-os para girá-los.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.5}}
```

> [!DEFINE] Nobreak
> Fonte de energia ininterrupta (UPS): uma bateria entre a linha e o computador, que mantém o computador funcionando quando a linha cai.

Quando você o coloca, a frente dele fica virada para você, então a tomada fica na face do lado oposto a você e nas faces à sua esquerda e à sua direita. Seus computadores não precisam de cabo próprio: o nobreak alimenta cada um pela face que eles dividem. Um Mainframe também conta, encostado nele por qualquer um dos seus blocos. Um rack não: ele usa o próprio nobreak, montado dentro dele.

Table: Os nobreaks

| Nobreak | Era | Bateria | Aguenta |
| --- | --- | --- | --- |
| MF PowerGuard 300 | Vintage, Legacy | 90 kJ | 300 W |
| MF PowerGuard 500 | Transition | 240 kJ | 500 W |
| MF PowerGuard 800 | Standard | 480 kJ | 800 W |
| MF PowerGuard 1500 | Advanced | 1,35 MJ | 1.500 W |
| MF PowerGuard 1500 Li | Exa | 2,7 MJ | 1.500 W |

Enquanto a linha traz o que os computadores consomem, o nobreak os alimenta e carrega a bateria por cima: uma bateria vazia enche em dez minutos de jogo. Quando a linha cai, ou traz pouco, a bateria os mantém, a lâmpada âmbar acende, e cada sistema avisa do seu jeito: a bateria na área de notificação e um aviso na área de trabalho, duas linhas no MC-DOS, o broadcast do daemon do nobreak num console Unix.

A bateria dura os joules dela divididos pelo consumo: 480 kJ aguentam 800 W por dez minutos. A 10% da bateria os sistemas se desligam corretamente, então nada se perde e a próxima partida não verifica disco nenhum.

Acima do que aguenta, o nobreak entra em bypass, e a lâmpada verde pisca: os computadores rodam direto da linha, e a bateria não protege nada.

Você também o ouve. O relé dele estala quando a bateria assume a carga da linha e quando a devolve, e ele apita enquanto a bateria mantém os seus computadores. O Gerenciador de Dispositivos de um computador que ele alimenta o lista pelo nome, com o estado e a carga dele, e com o Jade instalado, olhar para ele mostra se ele está na linha, na bateria ou em bypass, e a carga dele ([](jsc:jade)).

A lâmpada vermelha pede uma bateria nova quando a bateria está perto do fim, nos 10% em que os sistemas se desligam sozinhos.

Ele também fica entre os computadores e uma linha da classe errada. Uma linha uma classe acima, ou um surto, não chega até eles: o nobreak não tira nada dela e os mantém na bateria. Duas classes acima, nem um nobreak aguenta.

Um rack tem o próprio nobreak, o Nobreak de Rack, que ocupa uma unidade de rack ([](jsc:rack_equipment)).

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_ups
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_ups
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_ups
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_ups
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_ups
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_ups
```

## Se algo der errado

> [!PROBLEM] Os computadores apagaram quando a energia caiu, com o nobreak do lado.
> Eles consumiam mais do que ele aguenta, então ele estava em bypass. Use um nobreak maior, ou menos computadores.

> [!PROBLEM] Os computadores se desligaram sozinhos enquanto a energia estava fora.
> A bateria chegou a 10%. Traga a linha de volta, e a bateria carrega de novo.

> [!PROBLEM] O cabo não encaixa no nobreak.
> Ele só encaixa nas costas e nos lados. Gire o nobreak, ou leve o cabo a um desses lados.

> [!PROBLEM] Um rack encostado no nobreak apaga quando a energia cai.
> Um nobreak não alimenta rack nenhum. Monte um Nobreak de Rack dentro do rack ([](jsc:rack_equipment)).

> [!PROBLEM] O nobreak apita.
> A linha caiu ou traz pouco, e a bateria mantém os seus computadores. Traga a linha de volta, e ele para.

> [!SEE] jsc:power_supplies, jsc:rack_equipment
