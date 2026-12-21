---
section: artificial_intelligence
order: 40
icon: jsc:ai_slop
covers: [jsc:ai_slop]
---
# Datasets e itens sintéticos

Um dataset é o que o SAMPLE pegou de um servidor, um arquivo com as lições de um modelo; os itens amostrados são gastos. Um dataset de um item ensina um modelo a fazer esse item; um dataset de estoque ensina a um modelo de previsão como um estoque anda, e nada de fazer o item; um dataset de planos ensina o Plan Coach.

Um modelo aprende cada amostra uma vez. Treine-o de novo no mesmo dataset e ele aprende só o que você amostrou no arquivo desde então; um dataset que ele aprendeu inteiro é recusado até crescer. Se um SAMPLE não consegue escrever o seu dataset, os itens que leu voltam ao armazenamento.

> [!DEFINE] Sintético
> Feito por um modelo. Um item sintético é o mesmo item que qualquer outro; a rede conta, para cada um dos seus armazenamentos, quantos dos itens ali foram feitos por modelos.

Mover itens entre os servidores da rede leva essa conta junto; itens que saem da rede a deixam para trás, e voltam contados como minerados. Um dataset amostrado de um armazenamento guarda a parte de itens sintéticos que pegou.

Um modelo treinado com itens sintéticos aprende os erros deles. Passando da metade sintética, ele colapsa, e o que gera daí em diante é AI Slop, uma massa falhando que o compostor aceita. Você ganha o desafio Colapso do Modelo ao treinar um modelo assim.
