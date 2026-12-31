---
section: artificial_intelligence
order: 35
icon: jsc:gpu_tessera_h100
---
# Os modelos nas placas

Um modelo trabalha de dentro da memória de uma placa de vídeo. Quando você carrega um, os pesos dele vão para lá. Cada conversa com um modelo que fala ocupa um espaço ao lado, que vai crescendo. E a placa esquenta enquanto eles respondem. Aqui você vê onde acompanhar tudo isso, e o que acontece quando a placa enche.

## Carregando um modelo

1. Abra o [Neural Manager](jsc:neural_manager) e escolha o modelo na página Modelos. Ou abra a página Este PC e aperte Carregar..
2. Olhe as máquinas. Cada uma mostra a memória dela como uma barra: o que já está lá, e quanto o seu modelo ocuparia.
3. Escolha uma máquina que diga que cabe, e aperte Carregar.

Embaixo da lista aparece quanto tempo o modelo leva para ser lido, e de que disco. Um modelo grande leva segundos num NVMe da Exa, e quase uma hora num disco rígido.

Table: O que uma máquina diz de um modelo

| Ela diz | O que quer dizer |
| --- | --- |
| Cabe. Uma conversa pode usar os ... tokens inteiros | Tem espaço para o modelo e para a maior conversa que ele aguenta. |
| Cabe, com ... tokens para dividir | O modelo cabe. As conversas dividem o que sobrar. |
| ... iriam parar na memória dela | Uma parte do modelo ficaria na memória do computador, onde ele trabalha dez vezes mais devagar. |
| Grande demais | Não cabe na placa e na memória juntas. |

{{table}} explica as barras. Se o modelo for do tipo que conversa, você também pode escolher até onde uma conversa cresce: o quanto ela precisar, ou no máximo tantos tokens.

> [!DEFINE] Pesos
> Tudo o que o modelo aprendeu, em números. Eles ocupam o mesmo espaço desde a hora em que o modelo é carregado até a hora em que ele sai.

## As conversas ocupam espaço

> [!DEFINE] Conversa, numa placa
> O que o modelo já leu de um papo. No começo não ocupa nada, e ocupa mais a cada palavra escrita, sua ou dele.

Com alguns modelos você conversa, como os que um addon traz. Cada conversa ganha um pedaço da placa só para ela. Quando você limpa ou apaga a conversa, todo o espaço volta.

Se a placa encher, a conversa que está parada há mais tempo vai esperar na memória do computador. Ela volta para a placa quando você responde nela, ou quando sobra espaço de novo. Se a memória também encher, o modelo esquece o que tinha lido dela, e lê tudo outra vez na próxima vez que você escrever. Você nunca perde uma palavra: quem guarda o que foi dito é o programa em que você conversa, e não a placa.

Descarregar um modelo é a mesma coisa. As conversas continuam lá, e são lidas de novo quando ele voltar.

Uma conversa em que ninguém escreve por uma hora devolve o espaço dela sozinha. Quando você escrever nela de novo, o modelo lê tudo outra vez, e isso leva um instante. Quem cuida do servidor pode mudar essa hora, com `ai.idle_conversation_minutes` no arquivo jscomputers-server.toml; com 0 ali, nenhuma conversa solta o espaço.

## As telas vêm primeiro

A placa também desenha os seus monitores e as suas janelas, e nenhum deles apaga por causa de um modelo. Quando você liga mais um monitor, ou abre um programa de desenho, ele pega o espaço dele. O que não couber mais na placa vai para a memória do computador: primeiro as conversas, depois os pesos. Feche a janela, e os modelos ganham o espaço de volta.

## Vendo tudo trabalhar

Na página Servidores do Neural Manager, aperte uma máquina. Você vê as placas dela por cima, com a memória de cada uma enchendo de baixo para cima: o modelo na cor dele, e as conversas num tom mais claro, com linhas de texto. As luzinhas na lateral mostram o quanto a placa está trabalhando. Embaixo fica a lista do que está nas placas, com os tokens por segundo, os watts e a temperatura. Enquanto um modelo é lido, você vê ele subindo, com o tempo que falta.

A página Este PC mostra o mesmo do computador em que você está sentado, se ele servir modelos. A memória de vídeo vira uma barra só, e as conversas aparecem com há quanto tempo cada uma foi respondida.

O Gerenciador de Tarefas do seu sistema mostra isso também, na página da GPU: uma linha para os pesos de cada modelo, uma para cada conversa, e o Compute da placa subindo quando alguma responde.

## No prompt

O driver das placas da Envya traz um comando próprio, no Frames, no Linux, no FreeBSD e no Solarix. Ele só existe num computador que tenha uma placa da Envya.

```command
id: jsc:command/linux/envya-smi
```

`envya-smi -l 1` repete tudo a cada segundo. Aperte [[Ctrl]]+[[C]] para parar.

## Se algo der errado

> [!PROBLEM] O modelo responde muito devagar.
> Uma parte dele está na memória do computador, e a página dele avisa em âmbar. Descarregue outro modelo, feche as janelas que desenham em 3D, ou carregue ele numa máquina com uma placa maior.

> [!PROBLEM] Uma conversa diz que espera na memória.
> A placa encheu, e outras conversas foram respondidas depois dela. Escreva nela, e ela volta. Para abrir espaço, limpe as conversas que você já terminou.

> [!PROBLEM] Grande demais para a memória de vídeo e a memória juntas.
> Junte os Servidores de IA de um rack com um GPU Interconnect Switch, que soma as placas deles ([](jsc:ai_racks)), ou use um modelo menor.

> [!PROBLEM] O comando envya-smi não existe aqui.
> O computador não tem uma placa da Envya, ou o sistema dele não é um dos quatro que têm o driver.

> [!SEE] jsc:neural_manager, jsc:ai_racks, jsc:ai_statements, jsc:tallas_hx1
