---
section: sigma_reference_library
order: 200
---
# External.RefinedStorage

Cada tipo de External.RefinedStorage e cada uma das suas chamadas, como você as chama: as redes do Refined Storage por uma Network Bridge, do Sigma# com `using External.RefinedStorage.*;` e do Sigma com `use refined;`. Custa é o que uma chamada acrescenta à instrução que a faz, e Desde é a versão da linguagem em que ela chegou.

O namespace é External.RefinedStorage. Um arquivo que o usa começa com `using External.RefinedStorage.*;`. `RsNetwork.Present` diz se o Refined Storage está instalado neste mundo: pergunte isso primeiro, porque uma chamada a um mod que não está lá interrompe o programa. `RsNetwork.Nearest()` acha a rede pela Network Bridge mais próxima da máquina, a Interface Computacional Refined.

```table
source: jsc:sigma_library_external_refinedstorage
caption: As chamadas de External.RefinedStorage
heads: Chamada | Devolve | Custa | Desde
```
