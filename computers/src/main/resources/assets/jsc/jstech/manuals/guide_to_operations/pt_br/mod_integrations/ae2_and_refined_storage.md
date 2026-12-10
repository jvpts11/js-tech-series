---
section: mod_integrations
order: 162
covers_family: jsc:ae2_and_refined_storage
---
# AE2 e Refined Storage

O Applied Energistics 2 e o Refined Storage têm as suas próprias redes de armazenamento. Um bloco de interface une uma delas à sua: a Interface Computacional ME para o AE2, e a Interface Computacional Refined para o Refined Storage. Cada uma só entra na aba criativa quando o mod dela está instalado, da era Vintage em diante. Você faz cada uma na Electronics Workbench Vintage ([](jsc:electronics_workbench)), com a interface do próprio mod (a ME Interface do AE2, a Interface do Refined Storage), uma chapa de aço, uma placa gravada e um chip controlador.

## Colocando uma

Uma face da interface pertence ao outro mod: o cabo dele encosta ali. A face oposta é uma porta de dados, onde encosta um cabo de dados da sua rede. As outras quatro faces têm as lâmpadas da interface. Coloque-a encostada no cabo do outro mod e essa face se liga na hora. Se a colocar encostada num cabo da sua própria rede, é a porta de dados que encosta nesse cabo, e a face do outro mod fica virada para o lado oposto.

No AE2 a interface ocupa um canal e um pouco de energia, como uma ME Interface. No Refined Storage ela ocupa um pouco de energia, como os aparelhos dele.

## Nos dois sentidos

As duas redes compartilham o armazenamento e os crafts.

- Armazenamento: os terminais do outro mod listam o que a sua rede tem, tiram coisas dela e guardam coisas nela. A sua rede lista o que o outro mod tem, e as Operations dela tiram dele e guardam nele depois do seu próprio armazenamento. Cada rede enche primeiro o próprio armazenamento, e só usa o da outra quando o dela fica cheio.
- Crafts: o outro mod pode pedir à sua rede tudo o que os seus padrões e receitas de máquina fazem. A sua rede, quando falta algo para um pedido, pede ao outro mod que o faça. Você também pode pedir à sua rede algo que só o outro mod faz: ele é feito lá e trazido para o armazenamento da sua rede.

Cada rede vê só o que a outra tem de seu, então nada é contado duas vezes. Itens e fluidos passam. Os químicos do Mekanism, os gases entre eles, passam também quando os dois lados os guardam: o AE2 com o Applied Mekanistics, o Refined Storage com a integração com o Mekanism dele.

## Por um programa

Os dois blocos de interface são a Network Bridge que um programa alcança: a Interface Computacional ME para o AE2, e a Interface Computacional Refined para o Refined Storage. As páginas de programação chamam o par de Network Bridge, e `MeNetwork.Nearest()` e `RsNetwork.Nearest()` acham a mais próxima da máquina ([](jsc:storage_mods_library)).

Um programa pergunta à ponte o que a outra rede tem, e move itens entre as duas redes. Para obter o que só o outro mod faz, um programa chama `MeNetwork.Craft` ou `RsNetwork.Craft`: o outro mod o faz, e ele chega ao armazenamento da sua rede, como chega quando você mesmo o pede. As chamadas ficam em `External.AE2` e `External.RefinedStorage`, e `MeNetwork.Present` e `RsNetwork.Present` dizem se o mod está instalado.

> [!DEFINE] Rede ME
> A rede de armazenamento do AE2: os drives, os terminais e as CPUs de crafting dele, unidos pelos cabos dele.

## Se algo der errado

> [!PROBLEM] Os terminais do AE2 não mostram nada da sua rede.
> A interface precisa de um canal e de energia da rede ME, e de um cabo de dados de uma rede com Mainframe nas costas.

> [!PROBLEM] Um pedido da sua rede espera por algo que o outro mod faz.
> O outro mod está fazendo, ou falta algo para fazer. As telas de crafting dele dizem qual.

> [!PROBLEM] Um pedido falha dizendo que o Refined Storage não tem espaço próprio.
> O que o Refined Storage faz para a sua rede fica primeiro nos discos dele. Dê a ele um disco com espaço e peça de novo.

> [!SEE] jsc:create, jsc:mekanism
