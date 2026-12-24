---
section: iql_verbs
order: 369
---
# CRAFT

O CRAFT pede para a rede craftar um item. Você não crafta nada à mão: a rede usa os padrões que aprendeu ([](jsc:patterns)) e as máquinas que sabem fazer cada um.

```iql torches.iql
CRAFT 64 torch
```

Para o CRAFT funcionar, precisa ter um motor rodando no Mainframe, porque é o motor que descobre como fazer o craft. Sem motor, a rede recusa a instrução. O que é um [motor](jsc:iql_engines_overview), e como iniciar um, está explicado lá. Também precisa ter um Computador de Crafting com o padrão do que você quer ([](jsc:how_autocrafting_works)).

1. Digite CRAFT, uma quantidade e o item, como CRAFT 64 torch.
2. Aperte [[Enter]] e leia a resposta.
3. Acompanhe o craft com QUERY operations, ou na aba Operações do programa Rede ([](jsc:network_interactor)).
4. Pegue o resultado com SELECT 64 torch: ele vai para o armazenamento da rede, e não para a sua mão.

A {{table}} mostra as respostas do CRAFT.

Table: As respostas do CRAFT

| Resposta | O que significa |
| --- | --- |
| `CRAFT enfileirado: <quantidade> <item>` | O craft começou. |
| `Network Operations Service indisponível` | Nenhum motor está rodando no Mainframe. |
| `a rede não tem um Mainframe em execução` | A rede está sem Mainframe, ou ele está desligado. |
| `nenhum padrão crafta <item>` | Nenhuma receita da rede faz esse item. |
| `item desconhecido: <nome>` | Esse nome não é de um item. |

Sem quantidade, a rede faz o máximo que o estoque dela permitir, e a resposta mostra "tudo" no lugar do número. Se faltar alguma coisa para a quantidade que você pediu, ela faz o que dá, e a Operação termina parcial ou com falha e diz o que faltou ([](jsc:when_a_craft_goes_wrong)).

PRIORITY e IF valem no CRAFT como nas outras ações. Então CRAFT 64 torch IF qty < 64, por exemplo, só faz mais tochas quando você está com poucas ([](jsc:clauses_priority_if_with)). O CRAFT até aceita FROM e TO, mas não usa nenhum dos dois.

## Craftar pelo nome do padrão

Alguns itens têm mais de uma versão com o mesmo id. Um servidor, por exemplo, pode estar vazio, montado, ou já com o firmware. Só com o id, o CRAFT não sabe qual você quer, então dê o nome do padrão, entre aspas, depois da quantidade.

`CRAFT n PATTERN 'name'` pede o que o padrão da rede com aquele nome faz, com maiúsculas ou sem. Se nenhum padrão tiver esse nome, ou se dois padrões com o mesmo nome fizerem coisas diferentes, a rede recusa e diz por quê. Isso funciona em procedimentos também, e com qualquer motor.

## Outros jeitos de pedir

Com CHECK CRAFT você vê o que um craft gastaria antes de pedir, e com FETCH CRAFT a rede vai buscar o que falta ([](jsc:composed_operations)). Já o CRAFT ... ON NETWORK pede para outra rede craftar ([](jsc:send_receive)).

## Se algo der errado

> [!PROBLEM] Network Operations Service indisponível
> Inicie um motor no Mainframe ([](jsc:iql_engines_overview)).

> [!PROBLEM] nenhum padrão crafta <item>
> Ensine a receita para a rede com um Codificador de Padrões ([](jsc:pattern_encoders)) e peça de novo.

> [!PROBLEM] item desconhecido: <nome>
> Confira como o nome se escreve, e use o id do item, como iron_ingot.

> [!PROBLEM] nenhum padrão da rede se chama <nome>
> Confira o nome do padrão no Gerenciador de Crafting ([](jsc:crafting_manager)).

> [!SEE] jsc:asking_for_a_craft, jsc:crafting_interfaces
