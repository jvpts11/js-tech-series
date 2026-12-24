---
section: buses_and_eras
order: 125
---
# Barramentos por era

Cada era tem os seus próprios barramentos. Quanto mais nova a era, mais coisa o barramento leva e mais ajustes ele tem, então vale passar por esta página antes de fazer um. Quem monta os barramentos de cada era é a bancada dela ([](jsc:electronics_workbench)), e no criativo eles ficam na aba da era.

A {{table}} mostra o nome deles em cada era.

Table: Os barramentos de cada era

| Era | Barramento de Importação | Barramento de Exportação | Barramento de Armazenamento Externo |
| --- | --- | --- | --- |
| Vintage | Barramento de Importação Vintage | Barramento de Exportação Vintage | Barramento de Armazenamento Externo Vintage |
| Legacy | Barramento de Importação Legacy | Barramento de Exportação Legacy | Barramento de Armazenamento Externo Legacy |
| Transition | Barramento de Importação Transition | Barramento de Exportação Transition | Barramento de Armazenamento Externo Transition |
| Standard | Barramento de Importação | Barramento de Exportação | Barramento de Armazenamento Externo |
| Advanced | Barramento de Importação Advanced | Barramento de Exportação Advanced | Barramento de Armazenamento Externo Advanced |
| Exa | Barramento de Importação Exa | Barramento de Exportação Exa | Barramento de Armazenamento Externo Exa |

A próxima tabela mostra a velocidade dos Barramentos de Importação e de Exportação de cada era, em itens por tick (it/t), e o que dá para ajustar na janela deles. O tick é o compasso do jogo, e 20 ticks fazem um segundo.

```table
{"caption": "Velocidade e ajustes por era", "heads": ["Era", "Velocidade", "O que dá para ajustar na janela"], "rows": [[{"words": "Vintage"}, {"amount": 1, "unit": "it/t"}, {"words": "Não tem filtro: o de Exportação envia só o item que estiver na célula dele, e o de Importação leva o que achar primeiro."}], [{"words": "Legacy"}, {"amount": 8, "unit": "it/t"}, {"words": "Um filtro de até 5 itens, SÓ ESTES ou EXCETO ESTES, com um só MANTER e um só MÁX para o barramento inteiro."}], [{"words": "Transition"}, {"amount": 16, "unit": "it/t"}, {"words": "Um filtro de até 5 itens, cada um com o seu MANTER e o seu MÁX."}], [{"words": "Standard"}, {"amount": 32, "unit": "it/t"}, {"words": "Um filtro, um MANTER e um MÁX para o barramento inteiro, prioridade e condições."}], [{"words": "Advanced"}, {"amount": 64, "unit": "it/t"}, {"words": "Tudo o que o Standard tem, e mais até 4 tags e a busca aproximada."}], [{"words": "Exa"}, {"amount": 128, "unit": "it/t"}, {"words": "Tudo o que o Advanced tem."}]]}
```

> [!DEFINE] Filtro
> A lista do que o barramento deve levar, com até cinco itens, fluidos ou substâncias químicas.

> [!DEFINE] Tag
> Um nome que vale para um grupo inteiro de itens, como c:ores para os minérios. O barramento pode listar uma tag em vez de cada item do grupo.

> [!DEFINE] Manter
> Quantos itens ficam no bloco em que o barramento encosta: o de Importação deixa essa quantidade lá, e o de Exportação enche o bloco até chegar nela.

> [!DEFINE] Máximo
> O máximo de itens que o barramento leva de cada vez. Zero quer dizer o quanto a velocidade dele permitir.

Cada ajuste está explicado na sua página: os filtros ([](jsc:bus_filters_and_tags)), as quantidades e a prioridade ([](jsc:bus_keep_max_and_priority)), e as condições ([](jsc:bus_conditions)).

## O cabo também conta

A velocidade de um barramento é a menor entre duas: a da era dele e a do cabo em que ele está. Um Barramento de Importação Standard num cabo de acesso Standard leva 32 itens por tick. O mesmo barramento num cabo de acesso Legacy leva só 16, porque esse cabo não carrega mais do que isso. Já num cabo da própria era, ele sempre trabalha na velocidade máxima.

```table
{"caption": "Quanto cada cabo carrega", "heads": ["Era", "Linha de acesso", "Linha de backbone"], "rows": [[{"words": "Vintage"}, {"amount": 4, "unit": "it/t"}, {"amount": 16, "unit": "it/t"}], [{"words": "Legacy"}, {"amount": 16, "unit": "it/t"}, {"amount": 64, "unit": "it/t"}], [{"words": "Transition"}, {"amount": 64, "unit": "it/t"}, {"amount": 256, "unit": "it/t"}], [{"words": "Standard"}, {"amount": 128, "unit": "it/t"}, {"amount": 512, "unit": "it/t"}], [{"words": "Advanced"}, {"amount": 256, "unit": "it/t"}, {"amount": 2048, "unit": "it/t"}], [{"words": "Exa"}, {"amount": 1024, "unit": "it/t"}, {"amount": 8192, "unit": "it/t"}]]}
```

O barramento só entra nessas duas linhas, a de acesso e a de backbone, e só em cabos da era dele ou de uma mais antiga. Para não precisar fazer a conta, olhe a linha VELOCIDADE da janela dele: ela mostra a velocidade que ele tem ali e quanto o cabo carrega.

O Barramento de Armazenamento Externo não tem velocidade própria, já que ele não leva nada de um lado para o outro. A rede é que alcança o inventário por ele, a um décimo do que o cabo carrega, e nunca a menos de 1 item por tick. Os ajustes dele também são outros, e estão na página dele ([](jsc:external_storage_bus)).

## Se algo der errado

> [!PROBLEM] O barramento leva menos itens do que a tabela diz.
> Olhe a linha VELOCIDADE na janela dele. Se o cabo carrega menos que o barramento, troque por um cabo da mesma era do barramento ([](jsc:data_cables)). Se a velocidade ali está certa, quem está lento é o Mainframe: cada leva de um barramento é uma Operação, e espera a vez dela junto com as outras ([](jsc:states_and_queues)).

> [!PROBLEM] A janela não tem um ajuste de que você leu.
> O barramento é de uma era mais antiga que esse ajuste. Use um barramento da era que tem.

> [!SEE] jsc:buses, jsc:eras
