---
section: hal_iql_parts
order: 630
---
# Os comandos

O IQL, a linguagem de consultas da rede, também fala IA, em qualquer prompt de IQL e a partir do Sigma ([](jsc:what_iql_is)). A {{table}} mostra uma linha de cada tipo, do jeito que você digitaria.

Table: Os comandos de IA, com um exemplo de cada

| Comando | O que ele faz |
| --- | --- |
| `SAMPLE 64 diamond FROM srv-2 INTO 'C:/data/diamonds.ds'` | Tira 64 diamantes do servidor srv-2 e faz um dataset com eles. |
| `SAMPLE STOCK OF iron_ingot INTO 'iron.ds'` | Lê como o estoque de ferro andou. |
| `SAMPLE PLANS OF sales INTO 'plans.ds'` | Lê os planos que o banco de dados sales cronometrou. |
| `TRAIN MODEL 'diamond-forge' ON 'diamonds.ds' AT ai-1 CHECKPOINT EVERY 10m` | Treina um modelo na máquina ai-1, ou na mais rápida, se você não disser qual. |
| `LOAD MODEL 'diamond-forge' ON ai-1` | Coloca o modelo na memória de uma máquina. |
| `INFER 16 diamond INTO srv-3 USING MODEL 'diamond-forge'` | Gera 16 diamantes com um modelo que já está carregado. |
| `UNLOAD MODEL 'diamond-forge' FROM ai-1` | Tira o modelo da memória. |

Com WINDOW 600000 depois do nome da máquina, o modelo é carregado com uma janela de contexto menor, que gasta menos memória e ainda faz tudo que cabe nela. E qualquer uma dessas linhas pode terminar com PRIORITY LOW, MEDIUM ou HIGH.

> [!DEFINE] Janela de contexto
> Quantos tokens um modelo consegue trabalhar de uma vez. Se um item custa mais tokens do que cabe na janela, ele não sai.

Você não precisa escrever o final do nome dos arquivos. O SAMPLE grava o dataset com .ds, e o TRAIN procura um com .ds, então INTO 'iron' e ON 'iron' falam do mesmo iron.ds. Já um modelo criado no Neural Manager ganha .mdl do mesmo jeito. Arquivo com qualquer outro final não é lido nem como dataset, nem como modelo.

TRAIN, INFER e LOAD são Operations próprias, que aparecem no log e no terminal do Mainframe, mas não ocupam as filas dele, porque quem trabalha são as outras máquinas. No Sigma, Operations.Sample, Train, Infer, Load e Unload fazem o mesmo dentro dos seus programas.

> [!PROBLEM] O INFER diz que o item gasta mais tokens do que a janela do modelo.
> Tire o modelo da memória com UNLOAD e carregue de novo com um WINDOW maior, ou numa máquina com mais memória.

> [!SEE] jsc:ai_statements
