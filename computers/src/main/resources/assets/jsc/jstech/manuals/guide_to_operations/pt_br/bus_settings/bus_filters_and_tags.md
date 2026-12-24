---
section: bus_settings
order: 126
icon: jsc:export_bus
---
# Filtros, tags e busca

O filtro é a lista do que o barramento deve levar. Sem filtro nenhum, um Barramento de Importação leva tudo o que houver no baú, por isso ele é a primeira coisa a ajustar em quase todo barramento. São cinco células, e cada uma lista um item, um fluido, um gás ou uma substância química. Para listar um fluido, use um recipiente cheio dele, e para listar um gás, um Cilindro de Gás cheio ([](jscore:gas_cylinder)).

Os filtros começam na era Legacy. O Barramento de Exportação Vintage tem uma célula só, para o único item que ele envia, e o de Importação Vintage não tem nenhuma: ele leva o que achar primeiro ([](jsc:buses_by_era)).

A lista funciona de dois jeitos. Em SÓ ESTES, o barramento leva apenas o que está nela. Em EXCETO ESTES, é o contrário: ele leva tudo, menos o que está nela.

## O que passa

Table: O que passa por um filtro

| Filtro | O que passa |
| --- | --- |
| Vazio, em SÓ ESTES, num Barramento de Importação | Tudo, porque para ele uma lista vazia não barra nada. |
| Vazio, em SÓ ESTES, num Barramento de Exportação | Nada. Ele só envia o que estiver na lista. |
| Vazio, em EXCETO ESTES | Tudo. |
| Com itens, em SÓ ESTES | Só os itens da lista. |
| Com itens, em EXCETO ESTES | Tudo, menos os itens da lista. |

## Montando o filtro na janela

1. Clique com o botão direito no barramento para abrir a janela dele, na aba CONFIGURAR ([](jsc:bus_window)).
2. Pegue um item com o mouse no seu inventário, que fica embaixo na janela.
3. Clique com ele em uma célula do filtro. A célula lista o item, e o item continua seu: o barramento só guarda o nome dele.
4. Para limpar uma célula, clique nela sem nada no mouse.
5. Escolha SÓ ESTES ou EXCETO ESTES.

No barramento Transition é um pouco diferente: você clica com o item no botão + item. Isso cria uma linha para aquele item, com um manter e um máximo só dele ([](jsc:bus_keep_max_and_priority)).

## Tags

Listar minério por minério cansa. Por isso, os barramentos Advanced e Exa também aceitam tags: uma tag é o nome de um grupo de itens, como c:ores para os minérios de todos os mods, e vale por todos eles de uma vez. Cabem até 4 tags. Clique em + tag, digite a tag, com ou sem o # na frente, e aperte [[Enter]] ou clique em ADICIONAR. Para tirar uma tag, clique nela.

Para SÓ ESTES e EXCETO ESTES, uma tag conta do mesmo jeito que um item da lista.

## Busca aproximada

Normalmente o filtro só reconhece o item exatamente como você listou: uma espada com um arranhão já não é a espada nova da lista. Nos barramentos Advanced e Exa, dá para relaxar isso. Na janela, troque BUSCA de EXATO para APROXIMADO.

> [!DEFINE] Busca aproximada
> Reconhecer um item só pelo tipo dele, sem se importar com o desgaste, os encantamentos e o resto que ele carrega.

Em APROXIMADO, uma ferramenta gasta ou encantada passa como se fosse a ferramenta comum. Um fluido continua sendo reconhecido pelo fluido, e não pelo balde. A própria janela explica: "Aproximado: um item serve seja qual for o seu dano e os seus componentes."

## Se algo der errado

> [!PROBLEM] O Barramento de Exportação não envia nada.
> O filtro dele está vazio e em SÓ ESTES, então não há nada para enviar. Liste os itens, ou escolha EXCETO ESTES.

> [!PROBLEM] O Barramento de Importação leva mais do que você queria.
> O filtro dele está vazio, e aí ele leva tudo. Liste os itens que você quer e deixe em SÓ ESTES.

> [!PROBLEM] Uma ferramenta gasta ou encantada não passa.
> Troque BUSCA para APROXIMADO, num barramento Advanced ou Exa. Assim ela passa como a ferramenta comum.

> [!PROBLEM] Acima da hotbar aparece que o que você digitou não é uma tag.
> Uma tag se escreve como c:ores, em minúsculas e sem espaços. Corrija ali mesmo, porque o campo continua aberto.

> [!SEE] jsc:bus_keep_max_and_priority
