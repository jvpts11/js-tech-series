---
section: sigma_reference_library
order: 199
---
# External.AE2

O External.AE2 são as redes do Applied Energistics 2 dentro do seu programa: MeNetwork diz o que um sistema ME guarda, leva itens dele para a sua rede e de volta, e pede crafts a ele. Ele chega num sistema desses por uma Network Bridge, que aqui é a Interface Computacional ME ([](jsc:ae2_and_refined_storage)). O Livro do Sigma ensina a usar ([](jsc:storage_mods_library)).

Um arquivo de Sigma# que usa ele começa com `using External.AE2.*;`, e um de Sigma, com `use ae2;`. `MeNetwork.Present` diz se o Applied Energistics 2 está instalado neste mundo. Pergunte isso antes de tudo, porque chamar um mod que não está lá interrompe o programa. `MeNetwork.Nearest()` acha o sistema ME pela Network Bridge mais perto da máquina.

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_external_ae2
caption: As chamadas de External.AE2
heads: Chamada | Devolve | Custa | Desde
```
