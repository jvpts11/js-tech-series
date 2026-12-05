---
section: sigma_reference_library
order: 197
---
# External.Create

Cada tipo de External.Create e cada uma das suas chamadas, como você as chama: os blocos do Create, do Sigma# com `using External.Create.*;` e do Sigma com `use create;`. Custa é o que uma chamada acrescenta à instrução que a faz, e Desde é a versão da linguagem em que ela chegou.

O namespace é External.Create. Um arquivo que o usa começa com `using External.Create.*;`. `Create.Present` diz se o Create está instalado neste mundo: pergunte isso primeiro, porque uma chamada a um mod que não está lá interrompe o programa. Os tipos dele, Rotation, Scanner, Train e Uplink, ficavam em System e passaram para cá, então um programa escrito antes disso precisa ganhar a linha `using`.

```table
source: jsc:sigma_library_external_create
caption: As chamadas de External.Create
heads: Chamada | Devolve | Custa | Desde
```
