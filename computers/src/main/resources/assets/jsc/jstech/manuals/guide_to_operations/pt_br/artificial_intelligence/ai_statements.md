---
section: artificial_intelligence
order: 50
icon: jsc:ai_rack
---
# SAMPLE, TRAIN, INFER e LOAD

As instruções de IA criam datasets, ensinam modelos e fazem itens, tudo em IQL, a linguagem da rede ([](jsc:iql)). Elas fazem o mesmo que os botões do Neural Manager ([](jsc:neural_manager)), e rodam em qualquer prompt de IQL, num script, num job, e também pelo Sigma.

Table: As instruções de IA

| Instrução | O que faz |
| --- | --- |
| SAMPLE n item [FROM servidor] INTO 'caminho' | Tira n de um item da rede, ou de um servidor só, e coloca num dataset. |
| SAMPLE STOCK OF item INTO 'caminho' | Lê o estoque do item, dia por dia, no registro do Mainframe. |
| SAMPLE PLANS OF banco INTO 'caminho' | Lê os planos que um banco de dados cronometrou. |
| TRAIN [MODEL] 'modelo' ON 'dataset' [AT máquina] [CHECKPOINT EVERY 10m] | Ensina um dataset a um modelo, na máquina que você disser, ou na mais rápida. |
| INFER n item [INTO servidor] [USING [MODEL] 'modelo'] | Gera itens com um modelo carregado. |
| LOAD [MODEL] 'modelo' ON máquina [WINDOW tokens] | Coloca um modelo na memória de uma máquina, com a janela de contexto que você disser, ou com a que servir melhor. |
| UNLOAD [MODEL] 'modelo' FROM máquina | Tira o modelo de lá. |

Você pode terminar qualquer uma com PRIORITY LOW, MEDIUM ou HIGH. TRAIN, INFER e LOAD são Operações e aparecem no registro do Mainframe, mas não ocupam lugar nas filas dele. No Sigma, elas são Operations.Sample, Train, Infer, Load e Unload.

Aqui está um modelo do começo ao fim, das amostras até os itens:

```iql forge.iql
SAMPLE 1024 iron_ingot FROM srv-2 INTO 'iron'
TRAIN MODEL 'forge' ON 'iron' AT ai-1
LOAD MODEL 'forge' ON ai-1
INFER 500 iron_ingot INTO srv-3 USING MODEL 'forge'
```

Só que o modelo precisa existir antes, e quem cria ele é o Novo modelo, no Neural Manager. O final dos nomes você não precisa escrever: um dataset termina em .ds, e um modelo, em .mdl.

O LOAD lê o modelo do disco em que o arquivo está. Por isso, um modelo grande carrega bem mais rápido de um NVMe do que de um HD, e a resposta diz mais ou menos quanto vai demorar. A cópia que fica na memória não muda depois de carregada: se você treinar mais o modelo, dê LOAD de novo para usar o que ele aprendeu.

> [!DEFINE] Token
> O pedacinho com que um modelo trabalha. Todo item custa uma quantidade deles: quanto mais valioso o item, mais tokens.

## A janela de contexto

> [!DEFINE] Janela de contexto
> Quanto um modelo consegue trabalhar de uma vez, em tokens. Um item só é feito se os tokens dele couberem nela. E cada token dela ocupa memória, além da que os pesos do modelo já ocupam, e ocupa mais quanto maior for o modelo.

A janela inteira de um modelo grande pode pedir muito mais memória do que os pesos dele. O LOAD usa a janela inteira quando a máquina tem espaço para ela. Quando não tem, ele usa só o que o item mais caro que o modelo faz precisa, dentre os que cabem, e a resposta diz quantos tokens são. Para escolher você mesmo, use WINDOW: `LOAD MODEL 'forge' ON ai-1 WINDOW 600000` basta para o ouro, que custa 600.000 tokens por lingote, e deixa o resto da memória livre para outros modelos. O que não couber na janela que você escolheu não é feito até você carregar o modelo de novo com uma maior. O arquivo do modelo sempre guarda a janela inteira.

## Se algo der errado

> [!PROBLEM] O LOAD diz que o modelo não cabe.
> Não cabe nem o item mais barato dele na memória dessa máquina. Carregue numa máquina com mais memória de vídeo, ou junte os Servidores de IA de um rack com um GPU Interconnect Switch, que soma a memória de todos ([](jsc:ai_racks)).

> [!PROBLEM] O INFER diz que o item pede mais tokens que a janela do modelo.
> Tire o modelo com UNLOAD e carregue de novo com um WINDOW maior, ou numa máquina com mais memória.

> [!PROBLEM] O INFER diz que nenhum modelo carregado conhece o item.
> Carregue numa máquina da rede um modelo que tenha aprendido esse item, ou diga qual usar com USING.

> [!PROBLEM] O INFER é recusado, porque o modelo que você disse "não conhece" o item.
> Faça um SAMPLE do item, um TRAIN do modelo nesse dataset, e carregue ele de novo com LOAD.

> [!PROBLEM] O LOAD diz que o modelo "já está carregando" ali.
> O primeiro LOAD ainda não terminou. A resposta diz quanto já foi e mais ou menos quanto falta.

> [!SEE] jsc:neural_manager, jsc:ai_datasets, jsc:iql
