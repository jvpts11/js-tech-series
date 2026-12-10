---
section: mod_integrations
order: 160
---
# Mekanism

O Mekanism é um mod com máquinas e substâncias químicas próprias: gases e outras substâncias que as máquinas dele manipulam. Quando o Mekanism está instalado, o J's Computers lê essas substâncias químicas e as trata como dados, do mesmo jeito que trata os fluidos.

Uma substância química circula pela rede e fica nos discos, contada em milibaldes (mB), a mesma unidade de um fluido. Assim, você guarda uma substância química como guarda um fluido, e a linha de uso do disco a mostra como um número de mB de substância química.

A rede nomeia uma substância química pelo seu id de registro, com o prefixo chemical/. O oxigênio do Mekanism, por exemplo, se chama chemical/mekanism:oxygen.

A {{table}} mostra os nomes de substâncias químicas.

Table: Nomes de substâncias químicas

| Nome | O que nomeia |
| --- | --- |
| `chemical/mekanism:oxygen` | A substância de oxigênio do Mekanism. |
| `chemical/<registry id>` | Qualquer outra substância química, pelo seu id de registro, do mod que a adiciona. |

> [!DEFINE] Químico (Mekanism)
> Um gás ou substância semelhante que o Mekanism trata como um fluido.

O Computers não adiciona nenhuma receita nem máquina própria do Mekanism. A autofabricação funciona com qualquer máquina que ofereça o acesso usual a itens, fluidos, energia e substâncias químicas, de qualquer mod ([](jsc:how_autocrafting_works)).

As substâncias químicas também atravessam uma Interface Computacional ME ou uma Interface Computacional Refined, mas só quando os dois lados as guardam: o AE2 precisa do Applied Mekanistics, e o Refined Storage precisa da integração dele com o Mekanism ([](jsc:ae2_and_refined_storage)).

Os gases do J's Core e as linhas de gás se encontram com o Mekanism também: as linhas enchem e esvaziam os tanques do Mekanism. Dos quatro tipos de substância química do Mekanism, só os gases e as lamas viajam nas linhas de gás do Core; as infusões e os pigmentos não viajam ([](jscore:mekanism_and_gas_lines)).

O buffer de um Gateway de Rede aceita somente itens, então uma substância química puxada por um Gateway não move nada para dentro do seu buffer ([](jsc:computercraft_peripheral)).

## Se algo der errado

> [!PROBLEM] A rede diz "substância química desconhecida:" seguido de um nome.
> O nome não é uma substância química que o jogo conhece. Confira se o Mekanism está instalado e se o nome é chemical/ seguido do id de registro da substância.

> [!PROBLEM] Uma substância química não se move.
> Confira se o Mekanism está instalado. Sem ele, as substâncias químicas são guardadas pelo seu id, mas toda consulta responde que a substância é desconhecida.

> [!SEE] jsc:items_as_data, jsc:how_autocrafting_works
