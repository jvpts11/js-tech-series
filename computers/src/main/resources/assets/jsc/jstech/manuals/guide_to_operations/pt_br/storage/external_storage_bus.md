---
section: storage
order: 121
icon: jsc:external_storage_bus
shows: [jsc:external_storage_bus]
---
# O Barramento de Armazenamento Externo

O Barramento de Armazenamento Externo faz a rede usar um baú, um tanque ou uma máquina como se fosse armazenamento dela, sem precisar de disco nenhum. Você coloca ele num cabo de dados, ao lado do inventário, e pronto: tudo o que está lá dentro passa a contar como guardado na rede. É o jeito mais rápido de colocar na rede os baús que você já tem ([](jsc:first_network)), porque nada sai do lugar e você continua podendo abrir eles na mão.

> [!DEFINE] Inventário
> Qualquer baú, tanque ou máquina que guarda itens ou fluidos, e em que um barramento pode encostar.

Como diz a descrição do item, "Clique com o botão direito em um cabo de dados ao lado de um inventário; a rede usa o inventário como armazenamento seu". O barramento vai em cabos da era dele ou de uma mais antiga.

1. Leve um cabo de dados da sua rede até o baú, o tanque ou a máquina.
2. Com o barramento na mão, clique com o botão direito no cabo, na face que encosta no inventário ([](jsc:buses)).
3. Clique com o botão direito no barramento para abrir a janela dele e escolher o acesso e o filtro ([](jsc:bus_window)).

Deu certo quando os itens do inventário aparecem no programa Rede, junto com os da própria rede ([](jsc:network_interactor)).

O barramento só vê o que o inventário entrega pela face em que ele encosta. Um baú entrega tudo por qualquer face, mas uma máquina pode reservar alguns slots para outras faces. E se você colocar dois barramentos no mesmo inventário, ele conta uma vez só.

Só que esse armazenamento é bem mais lento que os discos da rede. Mais abaixo, em Velocidade, dá para ver quanto.

Os da Vintage, Legacy, Transition, Advanced e Exa levam a era no nome, como "Barramento de Armazenamento Externo Vintage". O da Standard não leva nada.

## O que cada era consegue fazer

Table: O Barramento de Armazenamento Externo por era

| Era | Filtro e acesso | Prioridade | Tags e busca aproximada |
| --- | --- | --- | --- |
| Vintage | não | não | não |
| Legacy e Transition | sim | não | não |
| Standard | sim | sim | não |
| Advanced e Exa | sim | sim | sim |

Em nenhuma era ele tem condições. Isso é coisa do Barramento de Importação e do Barramento de Exportação ([](jsc:bus_conditions)).

## Acesso e filtro

O acesso diz o que a rede pode fazer com o inventário. Ele existe da Legacy em diante: um barramento da Vintage sempre lê e escreve.

A {{table}} mostra as opções de acesso.

Table: As opções de acesso

| Opção | O que a rede faz |
| --- | --- |
| LER E ESCREVER | Tira itens do inventário e também coloca (é a opção padrão). |
| SÓ LER | Só tira itens, nunca coloca nada. |
| SÓ ESCREVER | Só coloca itens. O que já está lá dentro ela não tira, e nem enxerga. |

Para trocar, clique na opção que você quer, na linha ACESSO da janela do barramento.

Já o filtro escolhe quais itens passam. Com a lista vazia, passa tudo. Com itens na lista, passam só eles, ou, se você marcar "EXCETO ESTES", tudo menos eles. A lista é montada como nos outros barramentos ([](jsc:bus_filters_and_tags)).

A linha GUARDA da janela mostra quantos espaços o inventário tem e quantos estão usados. Um barramento da Vintage não tem nada para ajustar, e a janela dele avisa: "A rede vê e usa tudo. 10x mais lento que o armazenamento dela."

## Velocidade

A cada tick, o barramento passa um décimo do que o cabo dele leva, e no mínimo um item. A latência de leitura, que é o tempo que ele demora para responder, é de 100 ticks, ou 5 segundos: dez vezes os 10 ticks de um disco rígido (HDD). Um SSD responde umas 33 vezes mais rápido que ele, e um NVMe, 100 vezes.

A janela diz "10x mais lento que o armazenamento da própria rede.", mas essa conta é em cima de um disco rígido. Comparado com um servidor de SSDs ou NVMes, a diferença é ainda maior.

A rede confere o inventário a cada 10 ticks. Por isso, quando você mexe no baú, a mudança pode levar até 10 ticks para aparecer na lista de itens da rede.

## Espaço e recusas

O espaço que ele oferece à rede é o espaço livre do inventário, e em SÓ LER ele não oferece nenhum. Um INSERT pula o barramento quando ele está em SÓ LER, ou quando o filtro não deixa aquele item passar.

## Como fazer

A bancada de cada era monta o barramento dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_external_storage_bus
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_external_storage_bus
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_external_storage_bus
```

```recipes
type: jsc:standard_electronics
making: jsc:external_storage_bus
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_external_storage_bus
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_external_storage_bus
```

## Se algo der errado

> [!PROBLEM] A janela diz "nenhum inventário à frente".
> O barramento não está encostado em nada. Coloque ele num cabo de dados ao lado de um inventário.

> [!PROBLEM] A janela diz "em nenhuma rede".
> Ligue o cabo do barramento a uma rede ([](jsc:data_cables)).

> [!PROBLEM] A janela diz "o baú está cheio".
> Não tem mais espaço livre no inventário. Tire alguns itens dele.

> [!PROBLEM] A rede nunca coloca itens no barramento.
> Ele está em SÓ LER, ou o filtro dele não tem esses itens. Mude para LER E ESCREVER, ou ajuste o filtro. Lembre também que, enquanto os discos da rede tiverem espaço, um barramento de prioridade 0 fica esperando a vez, porque os discos são mais rápidos e enchem primeiro ([](jsc:storage_priority)).

> [!PROBLEM] A rede nunca tira itens do barramento, e nem enxerga eles.
> Ele está em SÓ ESCREVER. Mude para LER E ESCREVER ou SÓ LER.

> [!PROBLEM] O barramento não tem a opção SÓ LER.
> O acesso só existe da Legacy em diante. Use um Barramento de Armazenamento Externo da Legacy ou mais novo.

> [!SEE] jsc:buses, jsc:storage_priority, jsc:storage_trouble
