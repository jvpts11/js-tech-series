---
section: sigma_reference_library
order: 202
---
# Phone

É com o Phone que você faz um app para um portátil ([](jsc:phone_apps_made)). As páginas, as telas e a área de desenho dele são escritas em Sigma#, em cima dos widgets do System.UI, e a página [Apps de telefone](jsc:sigma_phone_apps) lista todas: comece por ela.

A tabela traz a parte que quem responde é o próprio portátil, e que serve de base para o resto. Handset é o aparelho, com o lugar em que ele está, a câmera e os alertas, e você raramente vai escrever essas chamadas ([](jsc:sigma_handset)). PhotoInfo é uma foto que ele tirou, e VeinInfo, um veio que ele achou.

Um arquivo de Sigma# que usa ele começa com `using Phone.*;`, que traz as duas partes. Apps só podem ser escritos em Sigma#.

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_phone
caption: As chamadas de Phone
heads: Chamada | Devolve | Custa | Desde
```
