---
section: hal_uses_parts
order: 640
---
# Além de diamantes

Um modelo de previsão (uma RNN, uma LSTM, um Transformer ou um SSM treinado num estoque) prevê o estoque de um item dias à frente. O job Forecast do Automation Manager fabrica antes de um estoque acabar: CRAFT n item WHEN forecast(item, days) < n. O serviço Predictive Cache, com um modelo de previsão escolhido nos Services do Frames, prepara as leituras que prevê, um quinto mais cedo em vez de 15%.

Um modelo treinado nos planos cronometrados de um banco de dados vira o Plan Coach do NextgreIQL: carregado, ele calcula o custo de cada passo pelo que aprendeu, e o Nextgre Planner Studio marca esses passos como aprendidos.

O Prophet Database busca por vetor: CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed', e depois QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6 acha os itens mais parecidos com um pelas receitas e tags, com o que os fez parecidos. Sem modelo carregado, a consulta espera.

A Tallas HX1 é uma placa com um modelo fundido no silício, até nove bilhões de parâmetros: a aba Modelos do programa de litografia escreve o conjunto de máscaras a partir do arquivo do modelo numa estação do Exa. Ela serve a você esse modelo rápido e com pouca energia, e nunca treina nem muda. Um supercomputador também treina: sbatch train modelo dataset.
