---
section: library_machine
order: 452
---
# Interfaces de Redstone em um programa

A Interface de Redstone é o bloco que liga os seus programas à redstone do Minecraft: pela lente, ela lê o sinal que chega ali, ou emite um ([](jsc:redstone_interfaces)). Com uma, um programa abre uma porta, liga uma máquina, ou percebe que alguém puxou uma alavanca. É pelo Redstone que o seu programa lê e ajusta ela.

O Redstone chegou na versão 2, e existe tanto no Sigma quanto no Sigma#. No Sigma#, ele fica em System.Machine. A interface precisa estar ligada por cabo periférico ao computador em que o programa roda, e não a outro da mesma rede: um programa só acha as da própria máquina. Um servidor em um rack não tem nenhuma.

```sgs Door.sgs
using System.*;
using System.IO.*;
using System.Machine.*;
using System.Utils.*;
using System.Execution.*;

namespace Garage;

class Door : IScript
{
    Redstone gate;
    bool open = false;

    public void OnInit()
    {
        gate = Redstone.Named("Gate");
        if (gate == null)
        {
            Console.PrintLine("No interface is called Gate");
            Program.Exit(1);
        }
    }

    public void OnTick()
    {
        bool day = Time.DayTime < 12000;
        if (day != open)
        {
            open = day;
            gate.Out(day ? 15 : 0);
        }
    }

    public void OnDestroy() { }
}
```

Este programa abre, ao nascer do sol, a porta que está na frente da interface chamada Gate, e fecha ela no pôr do sol. A interface guarda o que você ajustou, então o programa lembra em open o que fez por último, e só mexe nela quando isso precisa mudar.

> [!DEFINE] Sinal de redstone
> Uma força de 0 a 15: 0 é desligado, e 15 é a mais forte.

> [!DEFINE] Ativa
> Uma interface com energia e ligada à máquina. Só uma interface ativa mostra a força do sinal: uma que não está mostra 0.

A {{table}} mostra os membros do Redstone.

Table: Os membros do Redstone

| Membro | O que faz |
| --- | --- |
| `Redstone.Named(name)` | A interface com esse nome, em maiúsculas ou minúsculas, ou null se nenhuma ligada a esta máquina atende por ele. O nome antigo redstone faz a mesma coisa. |
| `Redstone.Name` | O nome da interface. |
| `Redstone.In()` | Coloca a interface para ler o sinal. Ela para de emitir. |
| `Redstone.Out(strength)` | Coloca a interface para emitir essa força, de 0 a 15. |
| `Redstone.Level()` | A força que a interface mostra agora. |

Cada um custa 5 instruções. O In e o Out devolvem a própria interface, então dá para escrever redstone("Gate").Out(15); em uma linha só.

O In coloca a interface para ler, e o Out coloca para emitir. Vale o último que for chamado, por qualquer programa, e um jogador também pode mudar na mão. Na janela da interface, cada ajuste mostra o programa que fez ele: o nome da classe em que ele começa, ou Sigma se ele não tem uma.

O Level mostra a força que a interface está emitindo, ou a que ela está lendo quando não emite. Se ela não estiver ativa, ele devolve 0.

Uma interface sem nome próprio atende por Redstone Interface. O nome pode ter até 32 caracteres, e duas interfaces da mesma máquina não podem ter nomes iguais.

Ninguém avisa o seu programa quando um sinal muda. Então um programa que espera uma alavanca olha o Level no OnTick, e compara com o que ele era no tick anterior.

Quando há um sensor ou um rádio desta série na frente da lente, a versão 3 também lê o que ele mede ([](jsc:sensors_library), [](jsc:signals_library)).

## Se algo der errado

> [!PROBLEM] O programa para e diz que o número não é uma força de redstone.
> Passe para o Out um número inteiro de 0 a 15.

> [!PROBLEM] O programa para e diz que nenhuma Interface de Redstone com esse nome está ligada a esta máquina.
> Ligue a interface à máquina com um cabo, e confira o nome na janela dela. Ela estava lá quando o Named achou, então alguém quebrou o cabo, trocou o nome ou desativou ela.

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar.
> O Redstone.Named devolveu null, e o programa usou assim mesmo. Teste se é null antes, como o programa do exemplo faz.

> [!PROBLEM] O Redstone.Named devolve null.
> Nenhuma interface ativada e ligada a esta máquina tem esse nome. Confira o nome na janela dela.

> [!PROBLEM] O Redstone.Level devolve 0.
> Não chega nenhum sinal na lente, ou a interface não está ativa. Confira se ela tem energia, se está ligada a esta máquina, e se a lente está virada para o sinal.

> [!PROBLEM] O programa para e diz que esta máquina não consegue alcançar Redstone.
> O programa está rodando em um servidor de rack, que não tem Interfaces de Redstone. Rode ele em um computador.

> [!SEE] jsc:redstone_interfaces, jsc:disable_device, jsc:redstone_programs
