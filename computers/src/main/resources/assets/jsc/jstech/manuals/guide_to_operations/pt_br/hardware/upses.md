---
section: hardware
order: 25
icon: jsc:standard_ups
shows: [jsc:standard_ups, jsc:rack_ups]
covers_family: jsc:upses
---
# Nobreaks

Um nobreak mantém os seus computadores ligados quando a energia cai, e desliga eles direito antes de a bateria acabar. Isso importa porque um computador que apaga de repente perde tudo o que as Operations dele estavam carregando ([](jsc:power_supplies)). Por isso, se você só puder ter um, coloque ele ao lado do Mainframe.

O MF PowerGuard é um bloco inteiro. O cabo de energia vai na tomada dele, que fica no meio das costas e de cada lado, e qualquer computador encostado nele, por qualquer face, puxa energia dali.

```scene
{"blocks": [{"state": "jsc:vintage_ups[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_ups[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_ups[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_ups[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_ups[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_ups[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "Os MF PowerGuard da Vintage, da Legacy, da Transition, da Standard, da Advanced e da Exa, da esquerda para a direita. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.5}}
```

> [!DEFINE] Nobreak
> Uma bateria entre a linha de energia e o computador, que segura o computador ligado quando a linha cai. Em inglês, a sigla é UPS.

## Como colocar

Para proteger um computador, você deve:

1. Colocar o nobreak encostado nele. A frente fica virada para você, então as tomadas ficam na face de trás e nas laterais.
2. Levar o cabo de energia até uma dessas três faces.
3. Clicar com o botão direito no nobreak e conferir se o computador aparece na lista PROTEGE.

Os computadores não precisam de cabo próprio, porque a energia passa pela face em que eles encostam no nobreak. Com um Mainframe também funciona, por qualquer bloco dele. Já com um rack, não: ele usa um nobreak próprio, montado dentro dele ([](jsc:rack_equipment)).

Escolha um nobreak que aguente pelo menos o que os seus computadores puxam da linha, que é o número na dica do indicador CONSUMO de cada um. A {{table}} compara todos.

Table: Os nobreaks

| Nobreak | Era | Bateria | Aguenta | Com essa carga, dura |
| --- | --- | --- | --- | --- |
| MF PowerGuard 300 | Vintage, Legacy | 90 kJ | 300 W | 5 minutos |
| MF PowerGuard 500 | Transition | 240 kJ | 500 W | 8 minutos |
| MF PowerGuard 800 | Standard | 480 kJ | 800 W | 10 minutos |
| MF PowerGuard 1500 | Advanced | 1,35 MJ | 1.500 W | 15 minutos |
| MF PowerGuard 1500 Li | Exa | 2,7 MJ | 1.500 W | 30 minutos |

Com a linha normal, o nobreak passa a energia para os computadores e ainda carrega a bateria, que enche do zero em dez minutos. Se a linha cair, ou trouxer pouco, a bateria assume, a luz âmbar acende e cada sistema avisa do jeito dele: a bateria na área de notificação e um aviso na tela, num desktop; duas linhas de texto, no MC-DOS; uma mensagem do serviço do nobreak, num console Unix.

Quanto a bateria dura depende do consumo, e metade da carga dura o dobro do tempo: 480 kJ seguram 800 W por dez minutos, ou 400 W por vinte. Quando ela chega a 10%, os sistemas se desligam sozinhos, do jeito certo. Assim nada se perde, e na próxima vez eles nem precisam verificar os discos.

Só que o nobreak tem um limite. Se os computadores puxarem mais do que ele aguenta, ele entra em bypass e a luz verde pisca: a energia passa direto da linha para eles, e a bateria não protege mais nada.

## A frente e a janela dele

A frente mostra quanta carga a bateria tem. No da Vintage é um ponteiro, nos outros é uma coluna ou uma fileira de luzes, e da Standard em diante a porcentagem também aparece escrita no vidro. A próxima luz pisca enquanto a bateria carrega.

Com o botão direito você abre a janela dele. Ela mostra a bateria, de onde a energia vem e para onde vai, quanto os computadores puxam do máximo que ele aguenta, quanto tempo a bateria duraria assim, quanto entra da linha e quanto vai para a bateria. Em PROTEGE fica a lista dos computadores que ele alimenta, com o consumo de cada um.

- **ALARME** é o apito. Desligado, o nobreak fica quieto quando está na bateria, mas continua funcionando igual.
- **Testar bateria** deixa os seus computadores na bateria por cinco segundos, com a linha pronta para assumir de volta, e diz se ela foi aprovada. Faça isso de vez em quando: é bem melhor descobrir que o nobreak é pequeno, ou está vazio, num dia em que não falta energia.

## Como ele avisa

Você também escuta o nobreak. O relé dele estala quando a bateria assume e quando devolve a carga para a linha, e ele apita o tempo todo em que a bateria estiver segurando os computadores, a menos que você desligue o alarme. No Gerenciador de Dispositivos de um computador que ele alimenta, ele aparece pelo nome, com o estado e a carga. E se você usa o Jade, basta olhar para ele para saber se está na linha, na bateria ou em bypass, e com quanta carga ([](jsc:jade)).

A luz vermelha acende quando a bateria está no fim, com 10% ou menos, que é quando os sistemas se desligam. Ela apaga assim que a bateria volta a carregar.

Ele ainda protege os computadores de uma linha de tensão errada. Se ela for uma classe acima da certa, ou der um surto, nada disso passa: o nobreak deixa de puxar da linha e segura os computadores na bateria. Com duas classes acima, nem ele aguenta.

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

> [!PROBLEM] A energia caiu, e os computadores apagaram mesmo com o nobreak do lado.
> Eles puxavam mais do que ele aguenta, então ele estava em bypass; ou a bateria estava vazia; ou eles não estão encostados nele. Confira na janela dele, e depois use um nobreak maior ou menos computadores.

> [!PROBLEM] Os computadores se desligaram sozinhos durante a queda de energia.
> A bateria chegou a 10%. Quando a linha voltar, ela carrega de novo.

> [!PROBLEM] O cabo não encaixa no nobreak.
> A tomada só existe atrás e nas laterais. Gire o nobreak, ou leve o cabo até uma dessas faces.

> [!PROBLEM] Um rack encostado no nobreak apaga quando a energia cai.
> Um nobreak não alimenta racks. Monte um Nobreak de Rack dentro dele ([](jsc:rack_equipment)).

> [!PROBLEM] O nobreak não para de apitar.
> A linha caiu ou está trazendo pouca energia, e é a bateria que está segurando tudo. Ele para quando a linha voltar. Se quiser silêncio até lá, desligue o ALARME na janela dele.

> [!PROBLEM] O teste da bateria falhou.
> Ela não segurou os computadores por cinco segundos: ou está com pouca carga, ou eles puxam mais do que o nobreak aguenta. Deixe carregar, ou use um maior.

> [!SEE] jsc:power_supplies, jsc:rack_equipment
