---
section: sigma_reference_library
order: 197
---
# External.Create

O External.Create são as máquinas do Create dentro do seu programa: Rotation gira ou lê um eixo por uma Interface Rotacional, Scanner lê uma rede cinética por um Scanner Rotacional, Train segura e manda embora um trem que um Monitor de Estação acompanha, e Uplink comanda um Uplink Logístico ([](jsc:create)). O Livro do Sigma ensina a usar ([](jsc:create_library)).

Um arquivo de Sigma# que usa ele começa com `using External.Create.*;`, e um de Sigma, com `use create;`. `Create.Present` diz se o Create está instalado neste mundo. Pergunte isso antes de tudo, porque chamar um mod que não está lá interrompe o programa. Os tipos dele, Rotation, Scanner, Train e Uplink, ficavam em System e se mudaram para cá, então coloque a linha `using` num programa escrito antes disso.

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_external_create
caption: As chamadas de External.Create
heads: Chamada | Devolve | Custa | Desde
```
