---
section: spk_cold_parts
order: 710
---
# O frio, e quanto ele custa

Antes de o botão ENERGIA fazer qualquer coisa, a máquina quer quatro coisas. As entradas dela ficam todas atrás. Se faltar uma, o console avisa qual.

1. **Energia**, na Entrada de Energia. Um Starling puxa 57 kW enquanto gela e 36 kW para continuar gelado. Se você achava que o ar-condicionado pesava na conta, sente-se.
2. **Água Fria**, na Entrada de Líquido: um millibucket por segundo para cada quilowatt. Toda aquela energia vira calor, e é a água que leva ele para fora da sua base.
3. **Uma saída para a Água Quente**, na Saída de Líquido. É a que todo mundo esquece.
4. **Hélio**, 60 mB, na Entrada de Gás. Esse você paga uma vez só, porque ele fica dando voltas no refrigerador e nunca sai de lá. Uma Unidade de Separação de Ar faz um millibucket a cada dez segundos, então são dez minutos de paciência, e nada de encher balão com ele ([](jsc:chemistry_machines)).

E tem uma quinta coisa, que é a que faz ele servir para algo: o cabo da sua rede, na Porta de Dados. Sem isso, o que você tem é uma luminária muito gelada.

Aí é só apertar ENERGIA e ir fazer outra coisa. São cinco minutos até os 10 mK, mais um para calibrar o processador, e a palavra lá no topo vira ONLINE.

## O que esquenta ele

Tudo. Um segundo sem energia, sem água fria ou com a saída da água quente entupida, e ele já começa a esquentar, na metade da velocidade com que gelou. E o pior: o processador tem que ser calibrado de novo, o minuto inteiro, mesmo que ele tenha esquentado só um tiquinho. Uma máquina que fica piscando nunca trabalha.

Então dê a ele uma linha só dele, com baterias. E, para a água, um Dry Cooler, ou dois: cada um leva embora 100 kW, e um Albatross trabalhando solta 320 kW ([](jsc:liquid_cooling)).

O que foi pedido fica esperando ele gelar de novo. Os planejadores da rede esperam 20 segundos, e depois se viram sem ele. Já estão acostumados.

> [!PROBLEM] O console diz SEM ÁGUA, e tem água.
> Tem, mas ela está quente e não tem para onde ir. Esvazie a Saída de Líquido.

> [!PROBLEM] Ele nunca chega a ONLINE.
> Alguma coisa falha por um instante de vez em quando, e a cada vez o minuto recomeça. Olhe primeiro a sua energia.

> [!SEE] jsc:quantum_computer, jsc:liquid_cooling
