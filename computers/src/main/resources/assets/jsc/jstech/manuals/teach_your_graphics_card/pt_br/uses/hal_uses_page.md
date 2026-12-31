---
section: hal_uses_parts
order: 640
---
# Além dos diamantes

Um modelo que faz diamante se paga sozinho. Mas o seu sabe fazer outras quatro coisas, que ninguém conta em vídeo de propaganda.

## Ele prevê

Um modelo de previsão (uma RNN, uma LSTM, um Transformer ou um SSM treinado num estoque) adivinha como vai estar o estoque de um item daqui a alguns dias. Com ele, o job Previsão do Gerenciador de Automação crafta antes de o item acabar: CRAFT n item WHEN forecast(item, days) < n. E o serviço Cache Preditivo, se você der a ele um modelo de previsão nos Serviços do Frames, já deixa prontas as leituras que ele espera, e elas saem 20% mais rápido, em vez de 15% ([](jsc:ai_forecasts)).

## Ele planeja

Um modelo treinado nos planos cronometrados de um banco de dados vira o Plan Coach do NextgreIQL. Enquanto está carregado, ele calcula quanto custa cada passo com base no que aprendeu, e o Nextgre Planner Studio marca esses passos como aprendidos ([](jsc:ai_forecasts)).

## Ele acha parecidos

O Prophet Database busca por vetor. Crie o índice com CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed', e depois QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6 ROWS ONLY acha os itens mais parecidos com aquele, pelas receitas e tags, e ainda diz no que eles se parecem. Sem um modelo carregado, a consulta é recusada ([](jsc:vector_search)).

## Ele vira pedra

A Tallas HX1 é uma placa com um modelo gravado no próprio silício, com até nove bilhões de parâmetros. A aba Modelos do programa de litografia grava as máscaras a partir do arquivo do modelo, numa estação da era Exa. Ela roda esse modelo rápido e gastando pouco, e nunca mais aprende nada nem muda de ideia, como certos tios ([](jsc:tallas_hx1)).

Quando um Rack de IA não basta, um supercomputador também treina: sbatch train, seguido do nome do modelo e do caminho do arquivo do dataset ([](jsc:slurry)).

> [!SEE] jsc:ai_forecasts, jsc:vector_search, jsc:tallas_hx1
