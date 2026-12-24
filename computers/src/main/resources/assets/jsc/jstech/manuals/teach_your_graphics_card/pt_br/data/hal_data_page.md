---
section: hal_data_parts
order: 620
---
# O que um modelo comeu

Um modelo é aquilo que ele comeu no treino. O SAMPLE pega itens de um servidor e transforma eles num dataset, e esses itens são gastos: para ensinar diamante a um modelo, você paga em diamantes. Já o SAMPLE STOCK OF um item só lê como o estoque dele andou, dia a dia, no log do Mainframe, para um modelo de previsão, e o SAMPLE PLANS OF um banco de dados lê os planos que ele cronometrou, para o Plan Coach. Esses dois não custam item nenhum, mas também não ensinam ninguém a fazer item.

> [!DEFINE] Dataset
> O arquivo de exemplos com que um modelo aprende. Ele cresce conforme você amostra mais, e cada exemplo é aprendido uma vez só.

O item que um modelo faz é sintético. Nada nele mostra isso: um diamante gerado é um diamante, empilha com os minerados, e qualquer outro mod vê os dois do mesmo jeito. Quem sabe a verdade é a rede, que guarda a conta de quantos itens de cada servidor foram feitos por modelos, e leva essa conta junto quando eles passam de um servidor para outro.

E não adianta tentar lavar diamante. Se você tira os sintéticos da rede, o mundo lembra de quantos saíram, e os próximos diamantes que entrarem em qualquer rede contam como sintéticos até fechar essa conta, mesmo que tenham virado bloco e voltado no meio do caminho.

Se você treina um modelo com o que outros modelos fizeram, ele aprende os erros deles, como um grupo de família aprendendo com outro. Com um quarto das amostras sintético, ele piora um pouco. A partir da metade, ele colapsa, não importa quanto estoque ou quantos planos tenha aprendido também, e passa a errar a maior parte do que gera. O que ele erra vira AI Slop, uma gosma derretida e cheia de defeitos que pelo menos a composteira aceita. Então separe as coisas: amostre de servidores com itens minerados, e mande o que o INFER faz para outros.

> [!PROBLEM] O meu modelo só faz AI Slop.
> Ele colapsou: metade das amostras dele, ou mais, foi feita por modelos. A página Modelos mostra isso. Comece outro, com um dataset de itens minerados.

> [!SEE] jsc:ai_datasets, jsc:ai_statements
