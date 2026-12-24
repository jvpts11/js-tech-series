---
section: mod_integrations
order: 162
covers_family: jsc:ae2_and_refined_storage
---
# AE2 e Refined Storage

O Applied Energistics 2 e o Refined Storage têm as próprias redes de armazenamento. Se você joga com um deles, não precisa escolher entre a rede dele e a sua: um bloco de interface junta as duas, e aí cada uma lista o que a outra tem e pede para ela craftar coisas. Para o AE2, o bloco é a Interface Computacional ME, e para o Refined Storage, a Interface Computacional Refined. Cada um só existe no jogo se o mod dele estiver instalado.

Os dois são feitos na Bancada de Eletrônica Vintage ([](jsc:electronics_workbench)), com a interface do próprio mod (a ME Interface do AE2 ou a Interface do Refined Storage), uma chapa de aço, uma placa gravada e um chip controlador.

## Juntando as duas redes

1. Colocar a interface encostada em um cabo do outro mod. A face que toca nele é a face daquele mod, e já fica ligada na hora.
2. Levar um cabo de dados da sua rede até a face oposta, que é uma porta de dados. Ela aceita cabos de acesso e de backbone de qualquer era ([](jsc:data_cables)).
3. Abrir um terminal do outro mod, ou a janela Rede da sua ([](jsc:network_interactor)): o que a outra rede tem já aparece na lista.

Também dá para fazer ao contrário. Se você colocar a interface encostada no cabo da sua rede, é a porta de dados que vira para ele, e a face do outro mod fica do lado oposto. Nas outras quatro faces ficam as lâmpadas da interface, e nenhum cabo entra por elas.

No AE2, ela ocupa um canal e gasta um pouco de energia, como uma ME Interface. No Refined Storage, gasta um pouco de energia, como os aparelhos dele.

## Nos dois sentidos

As duas redes dividem o armazenamento e os crafts.

- Armazenamento: os terminais do outro mod listam o que a sua rede tem, tiram e colocam coisas nela. A sua rede também lista o que o outro mod tem, e as Operações dela tiram e guardam coisas lá, depois do seu próprio armazenamento. Cada rede enche primeiro o que é dela, e só usa o da outra quando o dela está cheio. Na hora de tirar, o AE2 gasta primeiro o que está na sua rede, e o Refined Storage gasta primeiro o que é dele.
- Crafts: o outro mod pode pedir para a sua rede tudo o que os seus padrões e as suas receitas de máquina fazem. E a sua rede, quando falta alguma coisa para um pedido, manda o outro mod fazer. Você também pode pedir na sua rede algo que só o outro mod sabe fazer: ele faz, e o item vem para o seu armazenamento.

Cada rede só enxerga o que é da outra mesmo, então nada é contado duas vezes. Itens e fluidos passam de uma para a outra. Os químicos do Mekanism, inclusive os gases, também passam, se os dois lados souberem guardar: o AE2 com o Applied Mekanistics, e o Refined Storage com a integração dele com o Mekanism.

## Por um programa

As páginas de programação chamam os dois blocos de Network Bridge, e `MeNetwork.Nearest()` e `RsNetwork.Nearest()` acham o que estiver mais perto da máquina ([](jsc:storage_mods_library)).

Por ele, um programa pergunta o que a outra rede tem e move itens entre as duas. Para conseguir algo que só o outro mod faz, o programa chama `MeNetwork.Craft` ou `RsNetwork.Craft`: o outro mod faz, e o item vem para o armazenamento da sua rede, igual a quando é você que pede. As chamadas ficam em `External.AE2` e `External.RefinedStorage`, e `MeNetwork.Present` e `RsNetwork.Present` dizem se o mod está instalado.

> [!DEFINE] Rede ME
> A rede de armazenamento do AE2: os drives, os terminais e as CPUs de crafting dele, ligados pelos cabos dele.

## Se algo der errado

> [!PROBLEM] Os terminais do outro mod não mostram nada da sua rede.
> No AE2, a interface precisa de um canal e de energia da rede ME. Nos dois mods, ela precisa de um cabo de dados atrás, de uma rede com um Mainframe ligado.

> [!PROBLEM] Um pedido da sua rede fica esperando algo que o outro mod faz.
> Ou ele ainda está fazendo, ou falta alguma coisa para ele conseguir. As telas de crafting dele dizem qual é o caso.

> [!PROBLEM] Um pedido falha e diz que o Refined Storage não tem espaço próprio.
> O que o Refined Storage faz para a sua rede passa primeiro pelos discos dele. Coloque um disco com espaço lá e peça de novo.

> [!SEE] jsc:create, jsc:mekanism
