---
section: sigma_reference_library
order: 200
---
# External.RefinedStorage

O External.RefinedStorage são as redes do Refined Storage dentro do seu programa: RsNetwork diz o que uma delas guarda, leva itens dela para a sua rede e de volta, e pede crafts a ela. Ele chega numa rede dessas por uma Network Bridge, que aqui é a Interface Computacional Refined ([](jsc:ae2_and_refined_storage)). O Livro do Sigma ensina a usar ([](jsc:storage_mods_library)).

Um arquivo de Sigma# que usa ele começa com `using External.RefinedStorage.*;`, e um de Sigma, com `use refined;`. `RsNetwork.Present` diz se o Refined Storage está instalado neste mundo. Pergunte isso antes de tudo, porque chamar um mod que não está lá interrompe o programa. `RsNetwork.Nearest()` acha a rede pela Network Bridge mais perto da máquina.

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_external_refinedstorage
caption: As chamadas de External.RefinedStorage
heads: Chamada | Devolve | Custa | Desde
```
