---
section: engine_choice
order: 396
icon: jsc:mainframe
---
# NextgreIQL e EXPLAIN

O NextgreIQL é o motor que mostra como pensa. Antes de qualquer trabalho começar, você pode pedir o plano de um CRAFT ou de um SELECT, e ver quais passos ele daria e onde cada um roda. É o motor para quando os seus crafts estão lentos e você quer saber por quê.

> [!DEFINE] Plano de consulta
> Os passos que o motor escolheu para responder a uma instrução, com o lugar em que cada um roda e quanto ele custa em ticks.

Um craft é feito em passos, e cada passo roda numa crafting table ou numa máquina. Os de crafting table rodam no Computador de Crafting, que faz as receitas que você faria à mão. Uma máquina de processamento faz as receitas dela mesma.

> [!DEFINE] Crafting table
> Num plano, o Computador de Crafting, que roda as receitas de crafting table.

> [!DEFINE] Máquina
> Uma máquina de processamento, que faz as próprias receitas.

Você também pode mudar um plano com dicas ([](jsc:nextgre_hints)), que são palavras escritas depois de um CRAFT.

> [!DEFINE] Dica
> Um ajuste escrito depois de um CRAFT, que muda o plano dele, como PREFER MACHINE.

A {{table}} mostra a versão de cada era. Você instala ele no Mainframe, no lugar do Midsoft IQL Server ([](jsc:engine_services)), e ele ocupa 48 MB da memória do Mainframe.

Table: As versões do NextgreIQL por era

| Era do Mainframe | Versão do NextgreIQL |
| --- | --- |
| Legacy | 7.0 |
| Transition | 8.3 |
| Standard | 9.0 |
| Advanced | 16 |
| Exa | 18 |

Ele guarda views e procedimentos ([](jsc:iql_views)), e os seus bancos de dados e os seus jobs funcionam como em qualquer motor ([](jsc:databases_master)).

Quando termina uma instrução, o NextgreIQL responde com uma etiqueta: o nome da própria instrução e quantas linhas ela mudou.

Table: O que o NextgreIQL responde

| Você digita | Ele responde |
| --- | --- |
| `CREATE TABLE orders (id INT)` | `CREATE TABLE` |
| `INSERT INTO orders VALUES (1), (2)` | `INSERT 0 2` |
| `DELETE FROM orders WHERE id = 1` | `DELETE 1` |
| `CREATE VIEW low AS QUERY * FROM items WHERE qty < 64` | `CREATE VIEW` |
| `USE shop` | `Você agora está conectado ao banco de dados "shop".` |

O zero depois do INSERT está sempre lá, e não quer dizer nada. Já uma recusa começa com ERRO.

## Mostrando um plano com EXPLAIN

O EXPLAIN mostra o plano sem começar nada. O lugar de pedir isso é o programa do próprio motor, o Nextgre Planner Studio, em qualquer computador da rede com área de trabalho ([](jsc:nextgre_planner_studio)). Num prompt, o iql não conhece essa palavra.

1. Abra o Nextgre Planner Studio.
2. Digite CRAFT, a quantidade e o nome do item, como CRAFT 64 iron_ingot. Você pode escrever o EXPLAIN na frente, ou deixar que o Studio coloque.
3. Clique em Explain, ou aperte [[F7]].

```iql explain_craft.iql
EXPLAIN CRAFT 64 iron_ingot
```

O Studio desenha o plano em caixas, uma para cada passo. Já um programa em Sigma que rode essa instrução recebe uma tabela, com uma linha para cada passo ([](jsc:iql_library)).

A {{table}} mostra as colunas de um plano explicado:

Table: As colunas de um plano explicado

| Coluna | O que ela mostra |
| --- | --- |
| `step` | O nome do passo e a quantidade, como na tabela de passos logo abaixo. |
| `where` | Se quem roda o passo é uma crafting table ou uma máquina, e em quantas execuções. |
| `estimate` | O custo em ticks, calculado antes de qualquer coisa rodar. |
| `actual` | Fica vazia até o plano rodar. Depois, mostra quanto tempo o passo levou. |
| `hints` | As dicas que mudaram esse passo. |

Cada passo do plano é um destes:

Table: Os passos de um plano

| Nome do passo | O que significa |
| --- | --- |
| `Craftar <item> x<n>` | Crafta o item, na quantidade mostrada. |
| `Processar <item> x<n>` | Processa o item numa máquina. |
| `Puxar <item> x<n>` | Tira itens de um servidor. Tem uma linha para cada servidor. |
| `Index Seek <item> x<n>` | Uma leitura só para a quantidade inteira, nos servidores que aparecem depois de "de". |
| `Falta <item> x<n>` | A rede não tem nada desse item, e também não sabe fazer. |

Os passos que rodam lado a lado aparecem juntos, num grupo. O grupo diz quantos passos ele tem, e quantos rodam ao mesmo tempo.

## Rodando um plano com EXPLAIN ANALYZE

O EXPLAIN ANALYZE também faz o trabalho. O motor começa o craft, e o plano vai se enchendo com o tempo de verdade de cada passo. No Studio, clique em Explain Analyze, ou aperte [[Shift]]+[[F7]].

A resposta diz qual plano o motor escolheu, quantos ele comparou, e os oito primeiros caracteres do id da Operação. O Studio mostra os tempos conforme eles chegam.

## De onde vêm os itens

O EXPLAIN SELECT mostra de onde os itens sairiam, sem mexer em nada. A resposta traz a quantidade, o item, quantos servidores entregariam ele e o custo em ticks.

O EXPLAIN também aceita uma QUERY, e conta o que a consulta leu e onde ([](jsc:near_data)).

## ANALYZE sozinho

Um ANALYZE sem nenhuma instrução depois faz a manutenção do índice da rede, no prompt do Mainframe ([](jsc:maintenance_analyze_vacuum_reindex)). No NextgreIQL, ele ainda colhe estatísticas para o Studio, e a resposta diz quantos tipos de item, servidores e receitas ele mediu. No Studio, o botão Colher Estatísticas faz isso de qualquer computador.

As estatísticas que o Studio mostra são estas: tipos de item indexados, servidores, receitas cronometradas, crafts medidos, e quando foi o último ANALYZE.

## Como o motor escolhe um plano

O motor não chuta. Para cada jeito que ele acha de fazer o item, ele calcula um custo em ticks, e fica com o mais barato. Ele também cronometra cada craft que roda, então os próximos planos já contam com a velocidade da sua rede.

A aba Regras do Studio lista as regras dessa conta: Pesar máquinas contra a crafting table, Pesar cada receita do resultado, Usar os tempos medidos, Contar passos que rodam ao mesmo tempo e Pesar os servidores mais rápidos. Dá para ligar e desligar cada uma ali mesmo.

O Mainframe guarda os últimos 16 planos, e a aba Histórico do Studio mostra eles. Outros mods podem acrescentar regras, dicas e estatísticas ao NextgreIQL.

## Se algo der errado

> [!PROBLEM] A resposta é "sintaxe: verbo desconhecido: EXPLAIN".
> Você digitou depois de iql num prompt, ou a rede usa outro motor. Use o Nextgre Planner Studio, numa rede que rode o NextgreIQL.

> [!PROBLEM] A resposta é "O EXPLAIN mostra os planos de CRAFT, SELECT e QUERY".
> Use EXPLAIN só com uma dessas três.

> [!PROBLEM] A resposta é "EXPLAIN precisa de uma instrução para explicar".
> Escreva o CRAFT ou o SELECT depois do EXPLAIN.

> [!PROBLEM] A resposta é "nenhum item se chama" e o nome que você digitou.
> Confira como o nome se escreve, e use o nome curto, como iron_ingot.

> [!PROBLEM] A resposta diz que nada na rede sabe fazer o item.
> Nenhuma receita faz esse item. Ensine uma para a rede ([](jsc:pattern_encoders)), ou escolha outro.

> [!PROBLEM] A resposta diz que todo plano para o item foi posto de lado.
> As regras do planejador não aceitaram nenhum. Olhe a aba Regras do Nextgre Planner Studio.

> [!PROBLEM] A resposta diz que a rede não conseguiu começar o craft.
> Confira o armazenamento e as máquinas da rede.

> [!SEE] jsc:nextgre_hints, jsc:nextgre_planner_studio
