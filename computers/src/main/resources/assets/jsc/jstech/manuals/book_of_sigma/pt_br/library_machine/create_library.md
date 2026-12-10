---
section: library_machine
order: 455
---
# Os blocos do Create a partir de um programa

Com o Create instalado, o J's Computers tem blocos para ele, e seu programa alcança quatro deles: Rotation para uma Rotational Interface, Scanner para um Rotational Scanner, Train para um trem que um Station Monitor observa, e Uplink para um Logistics Uplink. Os blocos em si são explicados em [](jsc:create).

Eles ficam no namespace External.Create, então um arquivo que os usa começa com `using External.Create.*;`. `Create.Present` diz se o Create está instalado neste mundo: pergunte isso primeiro, porque usar um bloco de um mod que não está lá interrompe o programa.

Rotation, Scanner, Train e Uplink ficavam em System. Eles passaram para External.Create, então um programa escrito antes disso precisa ganhar a linha `using` do namespace deles.

Uma Rotational Interface, um Rotational Scanner e um Station Monitor são ligados à máquina por cabo, como uma Redstone Interface. Um Logistics Uplink pertence à rede inteira. Cada um é encontrado pelo nome digitado na janela dele, ignorando maiúsculas e minúsculas.

> [!DEFINE] su
> Unidades de estresse: o que as máquinas do Create tiram de uma rede cinética, e o que a rede pode dar, a sua capacidade.

A {{table}} mostra os membros de Rotation.

Table: Membros de Rotation

| Membro | O que faz |
| --- | --- |
| `Rotation.Named(name)` | A Rotational Interface com esse nome, ou null quando nenhuma ligada a esta máquina responde a ele. |
| `Rotation.Name` | O nome da interface. |
| `Rotation.Drive(speed, capacity)` | Define a interface para girar o eixo dela nessa velocidade em RPM, de -256 a 256, dando essa capacidade em su. Um sinal de menos a faz girar para o outro lado. |
| `Rotation.Read()` | Define a interface para ler o eixo dela. Ela para de girá-lo. |
| `Rotation.Speed` | A velocidade do eixo, em RPM. |
| `Rotation.Stress` | O estresse que a rede cinética dela carrega, em su. |
| `Rotation.Capacity` | A capacidade da rede cinética dela, em su. |
| `Rotation.Overstressed` | Se a rede carrega mais estresse do que a sua capacidade. |

Drive e Read devolvem a interface, então as chamadas podem vir uma depois da outra. Vale a última que você chamar, e cada configuração é marcada com o nome do programa que a fez. A interface só gira enquanto a máquina está ligada.

A {{table}} mostra os membros de Scanner.

Table: Membros de Scanner

| Membro | O que faz |
| --- | --- |
| `Scanner.Named(name)` | O Rotational Scanner com esse nome, ou null quando nenhum ligado a esta máquina responde a ele. |
| `Scanner.Name` | O nome do scanner. |
| `Scanner.Blocks` | Quantos blocos a rede cinética dele tem. |
| `Scanner.Speed` | A velocidade do eixo, em RPM. |
| `Scanner.Stress` | O estresse que a rede carrega, em su. |
| `Scanner.Capacity` | A capacidade da rede, em su. |
| `Scanner.Overstressed` | Se a rede carrega mais estresse do que a sua capacidade. |

Um scanner lê a rede dele uma vez por segundo, e não mostra nada enquanto a máquina a que está ligado não está ligada ({{table}}).

A {{table}} mostra os membros de Train:

Table: Membros de Train

| Membro | O que faz |
| --- | --- |
| `Train.Named(name)` | O trem com esse nome que um dos Station Monitors desta máquina observa, ou null. |
| `Train.Name` | O nome do trem. |
| `Train.Hold()` | Segura o trem na plataforma. Devolve o trem. |
| `Train.Release()` | Solta o trem. Devolve o trem. |
| `Train.Send()` | Manda o trem seguir da plataforma agora: true quando ele foi. |
| `Train.Destination(entry, station)` | Aponta a viagem dessa entrada do horário do trem, contada a partir de 1, para essa estação: true quando conseguiu. |
| `Train.AtPlatform` | Se o trem está parado na plataforma. |
| `Train.Held` | Se o trem está sendo segurado lá. |
| `Train.Eta` | Os segundos até o trem chegar, ou -1 quando não se sabe. |
| `Train.Carriages` | Quantos vagões o trem tem. |

Um Logistics Uplink faz pedidos à rede logística do Create por estes membros:

Table: Membros de Uplink

| Membro | O que faz |
| --- | --- |
| `Uplink.Named(name)` | O Logistics Uplink da rede desta máquina com esse nome, ou null. |
| `Uplink.Name` | O nome do uplink. |
| `Uplink.Order(item, count)` | Pede essa quantidade do item à rede de logística do Create, embalada para o endereço do Packager dele: true quando o pedido saiu. |
| `Uplink.Keep(count)` | Define quantos de cada item o uplink guarda e nunca manda embora. Devolve o uplink. |
| `Uplink.Stock(item)` | Quantos do item a rede de logística do Create tem, sem contar os da sua rede. |

Um item é nomeado pelo id, como copper_ingot, ou pelo nome que o jogo mostra para ele, como Copper Ingot, quando o estoque do Create o tem.

Uma interface sem nome próprio responde por Rotational Interface, um scanner por Rotational Scanner e um uplink por Logistics Uplink.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o número não é uma velocidade em que um eixo gira.
> Dê a Drive uma velocidade de -256 a 256.

> [!PROBLEM] O programa para e diz que nenhum bloco com esse nome está ligado a esta máquina.
> Ligue o bloco à máquina com cabo, e confira o nome dele na janela. Um trem precisa ser observado por um dos Station Monitors desta máquina, e um uplink precisa estar na rede desta máquina.

> [!PROBLEM] O programa para e diz que o Create não está instalado neste mundo.
> Pergunte `Create.Present` antes de usar os blocos, e deixe-os de lado quando der false.

> [!PROBLEM] Named devolve null.
> Nenhum bloco da máquina tem esse nome. Confira o nome na janela do bloco.

> [!PROBLEM] Uplink.Order devolve false.
> O uplink não tem um Packager com um Stock Link encostado nele, o pedido não pede nenhum item, ou o item não é um que a rede de logística do Create consegue mandar.

> [!SEE] jsc:create, jsc:redstone_interfaces
