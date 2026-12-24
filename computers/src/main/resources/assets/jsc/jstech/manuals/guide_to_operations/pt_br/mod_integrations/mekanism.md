---
section: mod_integrations
order: 160
---
# Mekanism

O Mekanism é um mod que tem máquinas próprias e químicos próprios, que são os gases e outras substâncias que essas máquinas usam. Com ele instalado, o J's Computers entende esses químicos e trata eles como dados, do mesmo jeito que faz com os fluidos. Não precisa ligar nada, e se você joga sem o Mekanism, nada muda.

> [!DEFINE] Químico (Mekanism)
> Um gás ou uma substância parecida, que o Mekanism trata como um fluido.

Um químico anda pela rede e fica guardado nos discos, medido em milibaldes (mB), a mesma medida dos fluidos. Então você guarda um químico como guarda um fluido ([](jsc:fluids)): coloque um Barramento de Importação em um tanque de químico, e a rede puxa o que tem dentro, ou coloque um Barramento de Armazenamento Externo, e a rede usa o próprio tanque como armazenamento.

## No autocrafting

O J's Computers não acrescenta nenhuma receita nem máquina ao Mekanism. Mas o autocrafting funciona com qualquer máquina que deixe itens, fluidos, energia e químicos entrarem e saírem, de qualquer mod, então funciona com as dele também ([](jsc:how_autocrafting_works)). Escreva a receita na aba Máquina do Estúdio de Patterns, ou mande ela para lá pelo JEI ou pelo EMI, e o químico entra como mais uma entrada ou saída ([](jsc:pattern_studio)).

## Fora da rede

Os químicos também passam por uma Interface Computacional ME ou por uma Interface Computacional Refined, mas só se os dois lados souberem guardar: o AE2 precisa do Applied Mekanistics, e o Refined Storage, da integração dele com o Mekanism ([](jsc:ae2_and_refined_storage)).

Os gases do J's Core e os do Mekanism também se conversam, porque as linhas de gás do Core enchem e esvaziam os tanques dele. Dos quatro tipos de químico do Mekanism, só os gases andam nessas linhas. As lamas, as infusões e os pigmentos, não ([](jscore:mekanism_and_gas_lines)).

Já um programa do ComputerCraft, que fala com a rede por um Gateway de Rede, chama o químico pelo id de registro dele, com chemical/ na frente. Só que o buffer do Gateway guarda apenas itens, então puxar um químico por ele não traz nada para o buffer ([](jsc:computercraft_peripheral)).

A {{table}} mostra os nomes que um programa do ComputerCraft usa.

Table: Os nomes dos químicos em um programa do ComputerCraft

| Nome | O que ele indica |
| --- | --- |
| `chemical/mekanism:oxygen` | O oxigênio do Mekanism. |
| `chemical/<registry id>` | Qualquer outro químico, pelo id de registro dele, do mod que tiver ele. |

## Se algo der errado

> [!PROBLEM] Um programa do ComputerCraft recebe "produto químico desconhecido:", e um nome.
> O jogo não conhece nenhum químico com esse nome. Veja se o Mekanism está instalado, e se o nome é chemical/ e depois o id de registro do químico.

> [!PROBLEM] Um químico não se move.
> Veja se o Mekanism está instalado e se a rede tem espaço, porque um químico ocupa lugar nos discos como um fluido. Se você tirar o Mekanism, o que a rede guardou continua lá, mas ninguém consegue usar até o mod voltar.

> [!SEE] jsc:items_as_data, jsc:how_autocrafting_works
