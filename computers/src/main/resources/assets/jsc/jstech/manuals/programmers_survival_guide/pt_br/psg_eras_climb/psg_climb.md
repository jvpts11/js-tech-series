---
section: psg_eras_climb
order: 1
icon: jsc:legacy_electronics_workbench
---
# Uma era acima

A sua bancada Vintage só faz peça Vintage. Para ter um computador mais novo, você sobe para a próxima era, depois para a outra, e assim por diante. A boa notícia é que toda subida é igual: são sempre os mesmos cinco passos. Fez uma vez para a Legacy, já sabe o caminho até a Exa.

## Por que não dá para pular uma era

A bancada da próxima era é feita na que você já tem, só que ela pede um chip controlador da era dela. Esse chip só sai da Estação de Litografia daquela era. E, da Legacy em diante, a estação só trabalha ligada a um computador da era anterior. Ou seja, cada era precisa de três coisas da era de baixo: a bancada, a luz e o computador.

> [!DEFINE] A luz
> A lâmpada ou o laser com que a Estação de Litografia desenha. A de cada era desenha linhas mais finas que a da anterior, e é isso que deixa os chips mais modernos.

## Os cinco passos

1. **A estação.** Na bancada que você tem, faça a luz da próxima estação e construa a estação com ela ([](jsc:building_chain_machines)).
2. **O computador.** Passe um cabo periférico da Porta Periférica da estação até um computador da era em que você está, com o Midsoft Lithography instalado ([](jsc:psg_litho)).
3. **Os desenhos.** Com esse programa, grave a Máscara de Controlador da próxima era numa Máscara Virgem e imprima a fotoferramenta dela num Filme Virgem.
4. **O chip e a placa.** Passe um wafer pela estação e pela fábrica de chips para fazer os chips controladores ([](jsc:psg_silicon)), e grave uma placa com a fotoferramenta.
5. **A bancada.** O chip controlador, a placa gravada e a sua bancada antiga viram a Bancada de Eletrônica da próxima era.

Daí é partir para os computadores dela. A memória e os processadores têm as máscaras deles, e os soquetes, slots e molduras têm os moldes deles, tudo pelo mesmo programa.

## A subida inteira

A {{table}} mostra o que cada passo pede. O computador precisa estar ligado e com essa memória livre.

Table: O que cada passo pede

| Para chegar na | A luz, e a bancada que faz ela | O computador ligado | A memória dele |
| --- | --- | --- | --- |
| Legacy | Laser de KrF, na bancada Vintage | um Vintage | 2 MB |
| Transition | Laser de ArF, na bancada Legacy | um Legacy | 32 MB |
| Standard | a estação ArF que você já tem | um Transition | 256 MB |
| Advanced | Fonte de EUV, na bancada Standard | um Standard | 2.048 MB |
| Exa | Fonte de EUV, com a Óptica High-NA | um Advanced | 16.384 MB |

## Bom saber

- A bancada nova também faz as peças de todas as eras anteriores, então você não perde nada quando ela leva a antiga.
- Não desmonte as estações antigas. Cada uma só expõe os wafers da era dela, e de vez em quando uma peça nova ainda pede um chip antigo.
- O computador pode ser mais novo do que a tabela pede. Um que você achou numa construção abandonada ou comprou de um aldeão pode servir para vários passos, e um que seja duas eras mais novo faz tudo na metade do tempo ([](jsc:psg_shortcuts)).
- Cada estação gasta mais energia que a anterior: 9.000 W na Legacy, 120.000 W na Exa. Um Cabo de Cobre Isolado leva 10.000 W, então da Transition em diante puxe várias linhas ([](jsc:psg_power)).

## Se algo der errado

> [!PROBLEM] A próxima bancada pede um chip que nenhuma máquina minha faz.
> É o chip controlador da era dela. Construa primeiro a estação dessa era, com a bancada que você já tem.

> [!PROBLEM] A estação nova está montada e não expõe nada.
> Comece pelo computador: ele precisa estar ligado, ser da era que a tabela diz ou mais novo, estar no cabo da Porta Periférica e ter a memória livre. Depois olhe o que falta dentro da estação ([](jsc:lithography_stations)).

> [!SEE] jsc:psg_litho, jsc:psg_era_legacy, jsc:electronics_workbench
