---
section: sigma_reference_library
order: 199
---
# External.AE2

Cada tipo de External.AE2 e cada uma das suas chamadas, como você as chama: as redes do Applied Energistics 2 por uma Network Bridge, do Sigma# com `using External.AE2.*;` e do Sigma com `use ae2;`. Custa é o que uma chamada acrescenta à instrução que a faz, e Desde é a versão da linguagem em que ela chegou.

O namespace é External.AE2. Um arquivo que o usa começa com `using External.AE2.*;`. `MeNetwork.Present` diz se o Applied Energistics 2 está instalado neste mundo: pergunte isso primeiro, porque uma chamada a um mod que não está lá interrompe o programa. `MeNetwork.Nearest()` acha o sistema ME pela Network Bridge mais próxima da máquina, a Interface Computacional ME.

```table
source: jsc:sigma_library_external_ae2
caption: As chamadas de External.AE2
heads: Chamada | Devolve | Custa | Desde
```
