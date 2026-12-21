---
section: artificial_intelligence
order: 60
icon: jsc:ai_rack
---
# Previsões e o Plan Coach

Um modelo de previsão, uma RNN, uma LSTM, um Transformer ou um SSM treinado num dataset de estoque, prevê como o estoque do item vai estar alguns dias à frente; uma RNN vê uma semana à frente, os outros um mês.

O job Previsão do Automation Manager fabrica a quantidade de um item antes que um modelo de previsão carregado preveja que o estoque cai abaixo dela, de um a três dias à frente; em IQL, CRAFT n item WHEN forecast(item, days) < n. Sem um modelo de previsão carregado que conheça o item, o job espera até você carregar um.

O serviço Cache Preditivo, nos Services do Frames, aceita um modelo de previsão nas suas Propriedades: Modelo de previsão. Com um carregado na máquina do cache, ele prepara a próxima meia hora de leituras como previstas, e as leituras chegam 20% mais cedo em vez de 15%.

Um modelo treinado nos planos cronometrados de um banco de dados e carregado na rede é o Plan Coach do NextgreIQL: o planejador calcula cada passo pelos tempos que a rede mediu, errando o que a precisão do modelo deixa; o Nextgre Planner Studio marca esses passos como aprendidos e lista o coach entre as suas estatísticas.
