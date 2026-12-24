---
section: cryptocurrency
order: 117
icon: jsc:prosa_i3_mk3
covers: [jsc:prosa_i3_mk3, jsc:rattan_lab_x1]
---
# Impressoras 3D: TRC virando itens

Uma impressora 3D transforma TRC em itens, dentre os que o seu servidor lista. Para usar uma, você precisa de uma carteira com TRC ([](jsc:teracoin)) e de um computador da era Transition em diante com a Carteira Cripto. Ela imprime o item de verdade, uma camada de cada vez, de baixo para cima, e tira ele da mesa sozinha. A Prosa i3 MK3, da era Standard, é uma impressora aberta, que empurra cada item para a bandeja. Já a Rattan Lab X1, da era Advanced, é fechada, a mesa dela é uma esteira, e ela é duas vezes mais rápida: 15 segundos por item, contra 30 da Prosa.

```scene
{"blocks": [{"state": "jsc:prosa_i3_mk3[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:rattan_lab_x1[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "A Prosa i3 MK3 e a Rattan Lab X1. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

Ligue a impressora com um cabo periférico no computador que guarda a sua carteira ([](jsc:peripheral_cables)). Quando você coloca a impressora, a frente dela fica virada para você, e a porta fica no meio da traseira, então é ali que o cabo encosta. Serve um cabo periférico de qualquer era. Clicando na impressora, você abre a janela dela. O que dá para imprimir, e por quanto, está numa lista nas configurações do servidor, e ela não imprime nada fora dessa lista.

1. Abra a Carteira Cripto e vá na aba Imprimir.
2. Escolha a impressora entre as que estão ligadas ao computador.
3. Clique no item e defina quantas cópias você quer.
4. Aperte Imprimir. O trabalho aparece na fila da janela da impressora, e o item começa a subir da mesa.

Cada item é pago na hora em que começa, pela carteira que mandou o trabalho. Se a carteira não tiver o preço dele, a impressora espera até ela ter. Se você cancelar, não paga mais nada. Os TRC que você paga somem do mundo para sempre. A impressora não gasta energia nem filamento: os carretéis dela são só enfeite.

A janela da impressora mostra o item que está sendo feito e a camada em que ele está, a fila, com a carteira que paga cada trabalho, e os três slots de saída. Com a saída cheia, ela para e espera. A fila aguenta 8 trabalhos, de até 64 cópias cada.

Só o arquivo de uma carteira paga uma impressão, então um Coldkey não serve: mande os TRC para uma carteira do computador antes.

## Impressão automática

A impressão automática é uma configuração de cada carteira, que vai imprimindo um item sozinha conforme o saldo cresce. Você escolhe o item, a impressora e quanto a carteira deve guardar. Sempre que o saldo passar desse valor pelo preço de um item, ela imprime um. Ela funciona enquanto o computador com o arquivo da carteira estiver ligado, com a janela aberta ou não.

## O que ela imprime, e os preços

A {{table}} mostra a lista que vem com o mod. O operador do servidor pode mudar ela na seção [teracoin.printer] do arquivo jscomputers-server.toml, com um item e o preço dele por linha, assim: minecraft:diamond=10.

Table: A lista inicial

| Item | TRC |
| --- | --- |
| Esmeralda | 5 |
| Diamante | 10 |
| Disco musical | 15 |
| Casco de shulker | 20 |
| Detritos ancestrais | 30 |
| Totem da imortalidade | 60 |
| Lingote de netherita | 80 |
| Coração do mar | 100 |
| Maçã dourada encantada | 120 |
| Tridente | 150 |
| Élitros | 400 |
| Estrela do Nether | 800 |

## Como fazer

A bancada Standard monta a Prosa, e a Advanced monta a Rattan ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:prosa_i3_mk3
```

```recipes
type: jsc:advanced_electronics
making: jsc:rattan_lab_x1
```

## Se algo der errado

> [!PROBLEM] A aba Imprimir diz que nenhuma impressora 3D está ligada a este computador.
> Ligue uma a ele com um cabo periférico.

> [!PROBLEM] A aba Imprimir diz que o arquivo desta carteira não guarda mais a sua chave.
> Você está tentando imprimir com um Coldkey, ou o arquivo da carteira sumiu. Abra uma carteira do computador na aba Carteiras e imprima com ela.

> [!PROBLEM] A impressora diz ESPERANDO TRC.
> A carteira tem menos do que o preço. Mande TRC para ela, ou cancele o trabalho.

> [!PROBLEM] A impressora diz ESPERANDO A CARTEIRA.
> O computador que mandou o trabalho está desligado, ou o arquivo da carteira não está mais nele.

> [!PROBLEM] A impressora diz SAÍDA CHEIA.
> Tire os itens da saída dela.

> [!SEE] jsc:teracoin, jsc:peripheral_cables
