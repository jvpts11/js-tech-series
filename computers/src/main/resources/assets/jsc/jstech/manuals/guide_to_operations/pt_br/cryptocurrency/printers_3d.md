---
section: cryptocurrency
order: 117
icon: jsc:prosa_i3_mk3
covers: [jsc:prosa_i3_mk3, jsc:rattan_lab_x1]
---
# Impressoras 3D: TRC em itens

Uma impressora 3D transforma TRC em itens. Ela imprime o item de verdade, uma fileira de cada vez de baixo para cima, e o tira sozinha. A Prosa i3 MK3 da Standard é uma estrutura aberta que desliza cada item para a sua bandeja; a Rattan Lab X1 da Advanced é fechada, com a mesa numa esteira, e imprime duas vezes mais rápido.

```scene
{"blocks": [{"state": "jsc:prosa_i3_mk3[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:rattan_lab_x1[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "A Prosa i3 MK3 e a Rattan Lab X1. Arraste-as para girá-las.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

Ligue a impressora ao seu computador com um cabo de periférico ([](jsc:peripheral_cables)). A impressora vira a frente para você quando você a coloca, e a porta dela fica no meio da traseira: encoste o cabo na traseira, vindo do computador que guarda a carteira. Um Cabo Periférico de qualquer era serve nessa porta. Um clique na impressora abre a janela dela. As configurações do servidor listam o que se pode imprimir e o preço de cada coisa, e essa lista é tudo o que uma impressora imprime.

1. Abra a Carteira Cripto e a sua aba Imprimir.
2. Escolha a impressora entre as ligadas ao computador.
3. Clique no item e defina quantas cópias.
4. Aperte Imprimir.

Cada item é pago quando começa, pela carteira que mandou o trabalho, na hora. Uma carteira sem o preço faz a impressora esperar até tê-lo; cancele, e nada mais é pago. Os TRC pagos saem do mundo para sempre. Uma impressora não gasta energia nem filamento: os seus carretéis são só a aparência.

A janela da impressora mostra o item em trabalho e a sua camada, a fila com a carteira que paga cada trabalho, e os três espaços da saída. Uma saída cheia a faz esperar.

## Impressão automática

A impressão automática, uma configuração de cada carteira, imprime um item sozinha à medida que o saldo cresce. Você lhe dá o item, a impressora e quanto a carteira guarda: sempre que o saldo passa do que ela guarda pelo preço de um, um é impresso. Ela roda enquanto o computador com o arquivo da carteira estiver ligado, com a janela aberta ou não.

Table: A lista inicial

| Item | TRC |
| --- | --- |
| Esmeralda | 5 |
| Diamante | 10 |
| Disco de música | 15 |
| Casco de shulker | 20 |
| Detritos ancestrais | 30 |
| Totem da imortalidade | 60 |
| Lingote de netherita | 80 |
| Coração do mar | 100 |
| Maçã dourada encantada | 120 |
| Tridente | 150 |
| Élitros | 400 |
| Estrela do Nether | 800 |

## Se algo der errado

> [!PROBLEM] A aba Imprimir diz que nenhuma impressora 3D está ligada a este computador.
> Ligue uma com um cabo de periférico a este computador.

> [!PROBLEM] A impressora espera TRC.
> A carteira tem menos que o preço. Envie TRC a ela, ou cancele o trabalho.

> [!PROBLEM] A impressora espera a carteira.
> O computador que mandou o trabalho está desligado, ou o arquivo da carteira saiu dele.

> [!PROBLEM] A impressora diz que a saída está cheia.
> Tire os itens da saída.

> [!SEE] jsc:teracoin, jsc:peripheral_cables
