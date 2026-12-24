---
section: artificial_intelligence
order: 40
icon: jsc:ai_slop
covers: [jsc:ai_slop]
---
# Datasets e itens sintéticos

Um dataset é um arquivo de exemplos com que um modelo aprende. Quem cria ele é o SAMPLE, pelo botão Amostrar... do Neural Manager ([](jsc:neural_manager)) ou num prompt ([](jsc:ai_statements)): ele tira itens do seu armazenamento, lê esses itens para dentro do arquivo, e os itens são gastos. Um dataset de um item ensina o modelo a fazer aquele item. Um dataset de estoque ensina um modelo de previsão como o estoque sobe e desce, mas não ensina nada sobre como fazer o item. E um dataset de planos ensina o Plan Coach. Um item que a sua rede nunca teve não tem estoque para ensinar, então um SAMPLE STOCK OF dele é recusado.

O modelo aprende cada amostra uma vez só. Se você treinar de novo com o mesmo dataset, ele aprende apenas o que foi colocado no arquivo desde a última vez, e um dataset que ele já aprendeu inteiro é recusado até crescer. Se um SAMPLE não conseguir gravar o dataset, os itens que ele leu voltam para o armazenamento, e o que não couber mais lá volta sozinho quando você abrir espaço.

> [!DEFINE] Sintético
> Feito por um modelo. Um item sintético é igual a qualquer outro. Só a rede sabe a diferença: em cada armazenamento, ela conta quantos daqueles itens foram feitos por modelos.

Quando os itens mudam de servidor dentro da rede, essa conta vai junto, e quando eles viram ingrediente, passa para o que foi craftado. Tirar os itens da rede não limpa nada: o mundo lembra quantos itens sintéticos de cada tipo saíram, e essa mesma quantidade dos próximos que entrarem em qualquer rede conta como sintética, mesmo que você tenha feito blocos com eles e desfeito depois. Um dataset também guarda qual parte das amostras dele era sintética.

## Quando um modelo colapsa

Um modelo treinado com itens sintéticos aprende os erros de quem fez esses itens. Quanto maior a parte sintética das amostras, menos ele acerta: com um quarto, ele chega só a 85% do que alcançaria, e com metade, a 70%. Da metade em diante ele colapsou, e o Neural Manager marca ele assim. Só contam as amostras de itens: um estoque ou planos que ele tenha aprendido também não melhoram essa conta. Treinar um modelo desses rende o desafio Colapso do Modelo.

Por isso, deixe as duas coisas separadas. Mande o que o INFER faz para um servidor só dele, com INTO, e tire as amostras de um servidor que guarda itens minerados.

> [!DEFINE] AI Slop
> O que sai de um modelo no lugar de um item que ele errou: uma gosma cheia de falhas, que receita nenhuma aceita. A composteira aceita.

Todo modelo erra um pouco, e cada erro vira um AI Slop no seu armazenamento, que gastou tanta energia quanto um item certo. Quanto melhor o modelo, menos disso aparece: com 90% de acerto, é um a cada dez. O servidor pode desligar isso na seção [ai] do arquivo jscomputers-server.toml, com slop = false, e aí um item errado não deixa nada.

## Se algo der errado

> [!PROBLEM] Um modelo diz que colapsou.
> Metade das amostras dele, ou mais, foi feita por modelos. Crie outro, com um dataset de itens minerados.

> [!PROBLEM] O armazenamento está enchendo de AI Slop.
> O modelo aprendeu com amostras de menos, ou colapsou. Tire mais amostras do item e treine de novo, e jogue o que sobrou numa composteira.

> [!PROBLEM] O treino diz que o modelo já aprendeu o dataset inteiro.
> Coloque mais amostras no mesmo arquivo antes: um modelo aprende cada amostra uma vez só.

> [!SEE] jsc:neural_manager, jsc:ai_statements
