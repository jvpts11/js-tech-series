---
section: library_machine
order: 455
---
# Os blocos do Create em um programa

Com o mod Create instalado, o J's Computers traz blocos para ele ([](jsc:create)), e o seu programa alcança quatro deles: o Rotation é uma Interface Rotacional, o Scanner é um Scanner Rotacional, o Train é um trem que um Monitor de Estação observa, e o Uplink é um Uplink Logístico. Então dá para um programa parar um moinho quando o baú dele enche, avisar antes de uma rede cinética ficar sobrecarregada, ou segurar um trem até ele estar carregado.

Eles chegaram na versão 3, no namespace External.Create, então um arquivo que usa eles começa com `using External.Create.*;`. No Sigma, a linha é use create;. O `Create.Present` diz se o Create está instalado neste mundo. Pergunte isso primeiro, porque mexer em um bloco de um mod que não está lá para o programa.

A Interface Rotacional, o Scanner Rotacional e o Monitor de Estação precisam estar ligados por cabo periférico ao computador em que o programa roda, como uma Interface de Redstone ([](jsc:peripheral_cables)). Já o Uplink Logístico é da rede inteira. Cada bloco é achado pelo nome que está na janela dele, e um trem pelo próprio nome, em maiúsculas ou minúsculas. Um programa em um servidor de rack não alcança nenhum.

```sgs Mill.sgs
using System.*;
using System.IO.*;
using System.Execution.*;
using External.Create.*;

namespace Garage;

class Mill : IScript
{
    int ticks = 0;

    public void OnInit()
    {
        if (!Create.Present || Scanner.Named("Mill") == null)
        {
            Console.PrintLine("There is no scanner called Mill");
            Program.Exit(1);
        }
    }

    public void OnTick()
    {
        ticks++;
        if (ticks % 100 != 0) { return; }
        Scanner mill = Scanner.Named("Mill");
        if (mill != null && mill.Stress * 10 > mill.Capacity * 9)
        {
            Console.PrintLine("The mill is close to its limit: " + mill.Stress + " of " + mill.Capacity);
        }
    }

    public void OnDestroy() { }
}
```

A cada 5 segundos, este programa olha a rede cinética do scanner chamado Mill, e avisa quando ela está usando mais de nove décimos da capacidade.

> [!DEFINE] su
> Unidades de estresse: quanto as máquinas do Create exigem de uma rede cinética, e quanto a rede aguenta, que é a capacidade dela.

A {{table}} mostra os membros do Rotation.

Table: Os membros do Rotation

| Membro | O que faz |
| --- | --- |
| `Rotation.Named(name)` | A Interface Rotacional com esse nome, ou null se nenhuma ligada a esta máquina atende por ele. |
| `Rotation.Name` | O nome da interface. |
| `Rotation.Drive(speed, capacity)` | Coloca a interface para girar o eixo nessa velocidade em RPM, de -256 a 256, com essa capacidade em su. Com sinal de menos, ela gira para o outro lado. |
| `Rotation.Read()` | Coloca a interface só para ler o eixo. Ela para de girar ele. |
| `Rotation.Speed` | A velocidade do eixo, em RPM. |
| `Rotation.Stress` | O estresse da rede cinética dela, em su. |
| `Rotation.Capacity` | A capacidade da rede cinética dela, em su. |
| `Rotation.Overstressed` | Diz se a rede está com mais estresse do que aguenta. |

O Drive e o Read devolvem a própria interface, então dá para emendar uma chamada na outra. Vale a última, e cada ajuste fica marcado com o nome do programa que fez ele. A interface só gira o eixo enquanto a máquina está ligada.

A {{table}} mostra os membros do Scanner.

Table: Os membros do Scanner

| Membro | O que faz |
| --- | --- |
| `Scanner.Named(name)` | O Scanner Rotacional com esse nome, ou null se nenhum ligado a esta máquina atende por ele. |
| `Scanner.Name` | O nome do scanner. |
| `Scanner.Blocks` | Quantos blocos há na rede cinética dele. |
| `Scanner.Speed` | A velocidade do eixo, em RPM. |
| `Scanner.Stress` | O estresse da rede, em su. |
| `Scanner.Capacity` | A capacidade da rede, em su. |
| `Scanner.Overstressed` | Diz se a rede está com mais estresse do que aguenta. |

Um scanner lê a rede dele uma vez por segundo, e não mostra nada enquanto o computador em que está ligado estiver desligado.

A {{table}} mostra os membros do Train:

Table: Os membros do Train

| Membro | O que faz |
| --- | --- |
| `Train.Named(name)` | O trem com esse nome que um dos Monitores de Estação desta máquina observa, ou null. |
| `Train.Name` | O nome do trem. |
| `Train.Hold()` | Segura o trem na plataforma. Devolve o próprio trem. |
| `Train.Release()` | Solta o trem. Devolve o próprio trem. |
| `Train.Send()` | Manda o trem seguir viagem agora. Devolve verdadeiro se ele foi. |
| `Train.Destination(entry, station)` | Aponta a viagem dessa entrada da programação do trem, contando de 1, para essa estação. Devolve verdadeiro se deu certo. |
| `Train.AtPlatform` | Diz se o trem está na plataforma. |
| `Train.Held` | Diz se o trem está preso ali. |
| `Train.Eta` | Quantos segundos faltam para o trem chegar, ou -1 se não dá para saber. |
| `Train.Carriages` | Quantos vagões o trem tem. |

E um Uplink Logístico faz pedidos à rede logística do Create com estes membros:

Table: Os membros do Uplink

| Membro | O que faz |
| --- | --- |
| `Uplink.Named(name)` | O Uplink Logístico com esse nome na rede desta máquina, ou null. |
| `Uplink.Name` | O nome do uplink. |
| `Uplink.Order(item, count)` | Pede essa quantidade do item à rede logística do Create, embalada para o endereço do Packager dele. Devolve verdadeiro se o pedido saiu. |
| `Uplink.Keep(count)` | Ajusta quantos de cada item o uplink guarda e nunca manda embora. Devolve o próprio uplink. |
| `Uplink.Stock(item)` | Quantos desse item a rede logística do Create tem, sem contar os da sua rede. |

Um item vai com o id dele, como copper_ingot, ou com o nome em inglês que o jogo mostra, como Copper Ingot, se o estoque do Create tiver ele.

Uma interface sem nome próprio atende por Rotational Interface, um scanner por Rotational Scanner, e um uplink por Logistics Uplink.

Os nomes antigos acham os blocos com uma palavra só: rotation("North lift"), scanner("Mill"), train("Ore Express") e uplink("Depot uplink"). Um pedido custa 100 instruções, e qualquer outro membro custa 5.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o número não é uma velocidade a que um eixo gire.
> Passe para o Drive uma velocidade de -256 a 256.

> [!PROBLEM] O programa para e diz que nenhum bloco com esse nome está ligado a esta máquina.
> Ligue o bloco à máquina com um cabo, e confira o nome na janela dele. Um trem precisa ser observado por um dos Monitores de Estação desta máquina, e um uplink precisa estar na rede dela.

> [!PROBLEM] O programa para e diz que o Create não está instalado neste mundo.
> Pergunte ao `Create.Present` antes de mexer nos blocos, e não mexa se ele for falso.

> [!PROBLEM] O Named devolve null.
> Nenhum bloco da máquina tem esse nome. Confira o nome na janela dele.

> [!PROBLEM] O Drive roda, mas o eixo não gira.
> O computador está desligado, ou a rede está sobrecarregada. Confira o Overstressed, e passe uma capacidade maior para o Drive.

> [!PROBLEM] O Uplink.Order devolve falso.
> O uplink não tem um Packager com um Stock Link encostado nele, o pedido é de zero itens, ou o item não é um que a rede logística do Create consiga mandar.

> [!PROBLEM] O compilador diz que 'Rotation' está em External.Create.
> O arquivo é antigo, de quando esses tipos ficavam em System. Coloque using External.Create.\*; no topo.

> [!SEE] jsc:create, jsc:redstone_interfaces
