---
section: artificial_intelligence
order: 60
icon: jsc:ai_rack
---
# Previsões e o Plan Coach

Um modelo de previsão é uma RNN, uma LSTM, um Transformer ou um SSM treinado com um dataset de estoque. Ele prevê como o estoque de um item vai estar daqui a alguns dias: a RNN enxerga uma semana à frente, e os outros, um mês. Com um desses, a sua rede crafta um item antes de ele acabar.

Para ter um, tire uma amostra do estoque do item com SAMPLE STOCK OF, que não gasta item nenhum, treine com esse arquivo um modelo de uma dessas arquiteturas, e carregue ele numa máquina da rede ([](jsc:ai_statements)). O estoque é lido no registro do Mainframe, então, quanto mais tempo a sua rede tiver o item, mais o modelo tem para aprender.

O job Previsão, do Gerenciador de Automação ([](jsc:automation_manager)), crafta uma quantidade de um item antes que o estoque dele caia abaixo dela, se um modelo de previsão carregado disser que isso vai acontecer nos próximos um a três dias. Em IQL, o mesmo job cabe em uma linha, com o item, os dias e a quantidade que você quiser: `iql CREATE JOB bread_ahead AS CRAFT 64 bread WHEN forecast(bread, 2) < 64` ([](jsc:iql_jobs)). Se nenhum modelo carregado conhecer o item, o job espera até você carregar um.

O serviço Cache Preditivo ([](jsc:network_services)) aceita um modelo de previsão nas Propriedades dele, nos Serviços do Frames, em Modelo de previsão. Com um modelo carregado na mesma máquina do cache, ele deixa pronta a próxima meia hora de leituras previstas, e as leituras ficam 20% mais rápidas em vez de 15%.

## O Plan Coach

Um modelo treinado com os planos que um banco de dados cronometrou, tirados com SAMPLE PLANS OF, vira o Plan Coach do NextgreIQL assim que é carregado na rede. Com ele, o planejador calcula cada passo pelos tempos que a rede mediu de verdade, com a margem de erro que a precisão do modelo deixar. O Nextgre Planner Studio marca esses passos como aprendidos e mostra o coach junto com as estatísticas dele ([](jsc:nextgre_planner_studio)).

## Se algo der errado

> [!PROBLEM] O SAMPLE STOCK OF de um item é recusado.
> A sua rede nunca teve esse item, então não existe estoque para ler. Guarde um pouco dele por alguns dias antes.

> [!PROBLEM] O job Previsão fica esperando.
> Nenhum modelo carregado conhece o estoque desse item. Treine um com ele, e carregue.

> [!SEE] jsc:ai_datasets, jsc:ai_statements, jsc:automation_manager
