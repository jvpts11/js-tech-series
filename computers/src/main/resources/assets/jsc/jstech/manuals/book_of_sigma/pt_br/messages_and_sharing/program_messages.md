---
section: messages_and_sharing
order: 484
---
# Programas que conversam entre si

Dois programas seus podem trabalhar juntos: um vigia alguma coisa e conta para o outro o que viu. Eles conversam por mensagens. Uma mensagem é uma linha de texto que um programa manda para o número de outro. O outro pode estar no mesmo computador, em outro computador da rede, ou ser um computador do [ComputerCraft](jsc:computercraft_side), alcançado por um [Gateway de Rede](jsc:network_gateway).

As mensagens só existem no Sigma#. Da versão 3 em diante, programas em computadores diferentes também podem mandar valores, e não só texto, por um canal que os dois conhecem pelo nome. Aí nem precisa descobrir o número de ninguém ([](jsc:messaging_library)).

## No mesmo computador

Para mandar uma mensagem, use o Process.Send com o número do outro programa e o texto. Para receber, o programa liga um manipulador com o Program.OnMessage, que é o método que roda a cada mensagem. Ele recebe o número de quem mandou (From), o texto (Text) e o tick em que a mensagem chegou (Tick).

Quem escuta precisa ficar rodando, então escreva ele como um script ([](jsc:sigma_entry_points)). Este aqui mostra na tela o que ouve:

```sgs Listener.sgs
using System.*;
using System.IO.*;
using System.Execution.*;

namespace Talking;

class Listener : IScript {
    public void OnInit() {
        Program.SetName("listener");
        Program.OnMessage(Heard);
    }

    void Heard(ProcessMessage message) {
        Console.PrintLine(message.From + " says " + message.Text);
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

E este procura o primeiro pelo nome, entre os programas do computador, e diz olá:

```sgs Sender.sgs
using System.IO.*;
using System.Execution.*;
using System.Machine.*;

namespace Talking;

class Sender {
    static void Main() {
        foreach (ProcessInfo one in Computer.Processes()) {
            if (one.Name == "listener" && Process.Send(one.Id, "hello")) {
                Console.PrintLine("Told process " + one.Id);
            }
        }
    }
}
```

Rode o Listener primeiro, e depois o Sender. A {{table}} mostra as chamadas, com o custo de cada uma em instruções ([](jsc:call_costs)):

Table: As mensagens

| Chamada | Custo | O que faz |
| --- | --- | --- |
| `Process.Send(number, text)` | 10 | Manda o texto para o programa com esse número, neste computador. |
| `Program.OnMessage(handler)` | grátis | Roda o manipulador a cada mensagem que chega. |
| `Gateway.Send(number, text)` | 20 | Manda o texto para o computador do ComputerCraft com esse número. |
| `Gateway.OnMessage(handler)` | grátis | Roda o manipulador a cada mensagem que chega por um Gateway de Rede. |

Se o outro programa não tiver um manipulador, ele recebe a mensagem e joga fora, então o Process.Send devolve true do mesmo jeito. Ele só devolve false quando nenhum programa rodando tem esse número.

Uma mensagem também é recusada quando o outro programa já terminou ou parou, ou quando a fila de espera dele está cheia, com 256 chamadas ou 64 KB de texto. Nesses casos, o Process.Send devolve false.

Uma mensagem que chega por um Gateway de Rede vai para todos os programas do computador que estiverem escutando. Se nenhum estiver, ela se perde.

## Em outros computadores da rede

O Network.Computers lista os computadores da rede, e o Network.Computer(name) devolve um deles pelo nome. Cada um tem um nome de host, um nome, um tipo, um sistema operacional e se está ligado ou não ([](jsc:remote_computers)).

Para alcançar um programa em outro computador, use as chamadas abaixo. Antes disso, o outro computador precisa estar na rede, ligado, e aceitar programas de fora. Ele aceita, a não ser que alguém tenha digitado config remote off no prompt dele. Para voltar a aceitar, digite config remote on. Além disso, o Start só funciona em um computador que roda programas.

A {{table}} mostra as chamadas em outro computador, com o custo em instruções.

Table: As chamadas em outro computador

| Chamada | Custo | O que faz |
| --- | --- | --- |
| `RemoteComputer.Start(path)` | 200 | Abre um programa lá, como o Program.Start faz aqui. |
| `RemoteComputer.Shell(line)` | 200 | Roda uma linha no prompt daquele computador, e devolve o que ele escreveu. |
| `RemoteComputer.Send(number, text)` | 10 | Manda o texto para o programa com esse número, lá. |
| `RemoteComputer.Processes()` | 50, mais 1 por linha | Lista os programas que estão rodando lá. |

Um programa aberto em outro computador guarda quem abriu ele, e avisa quando termina. Quem abriu lê o que ele escreveu e o código de saída com Process.Output e Process.ExitCode, enquanto ele ainda estiver lá para ser lido.

O Process de um programa remoto traz o nome do outro computador no Process.Host, e tudo o que você chamar nele vai para lá. Se esse computador não existir ou estiver desligado, o Process.Running devolve false e o Process.Kill não faz nada.

## Pastas compartilhadas

Programas também dividem o trabalho por arquivos: um grava em uma pasta compartilhada, e o outro lê do computador dele. Quem compartilha uma pasta é o próprio computador, pelo prompt, com o comando config. O compartilhamento fica com o nome da pasta, e só dá para ler, a não ser que você escreva write.

A {{table}} mostra os comandos de compartilhar.

Table: Os comandos de compartilhar

| Comando | O que faz |
| --- | --- |
| `config share <pasta> [read\|write]` | Abre a pasta para a rede, que só pode ler, a não ser que você coloque write. |
| `config unshare <nome>` | Fecha o compartilhamento com esse nome. |

O prompt responde com o endereço, como \\\\host\\nome, e diz se é só de leitura ou de leitura e gravação. Um caminho em outro computador começa com duas barras invertidas, depois vem o nome de host, o compartilhamento e o resto: \\\\host\\compartilhamento\\pasta\\arquivo. Em um programa, é mais fácil escrever o mesmo caminho com barras comuns: File.Read("//lab/pub/note.txt"). Quem responde pelos discos é sempre o computador dono deles.

Você pode copiar de uma pasta compartilhada ou para ela. O arquivo é lido onde está, e gravado onde vai ficar. Veja mais sobre isso em [Pastas compartilhadas](jsc:shared_folders).

## Se algo der errado

> [!PROBLEM] Process.Send devolve false.
> O outro programa terminou ou parou, ou a fila de espera dele está cheia. Tente de novo mais tarde, ou mande menos texto.

> [!PROBLEM] A mensagem chega e nada acontece.
> O programa que recebeu não tem um manipulador. Chame o Program.OnMessage no OnInit dele.

> [!PROBLEM] O prompt diz que um computador está desligado.
> Ligue esse computador e tente de novo.

> [!PROBLEM] O prompt diz que um computador não aceita programas de outros computadores.
> A opção remote dele está desligada. Digite config remote on naquele computador.

> [!PROBLEM] O prompt diz que um computador não pode executar programas.
> Aquele computador não roda programas, então nada começa lá. Use um que rode.

> [!PROBLEM] O prompt diz que o computador é inexistente nesta rede.
> O nome está errado, ou ele não está nesta rede. O Network.Computers lista os que estão.

> [!PROBLEM] O prompt diz que um nome de host corresponde a mais de uma máquina.
> Use o nome de host de uma delas, ou o id do nó, que é a [identidade de rede](jsc:network_identity) dela.

> [!PROBLEM] O prompt diz que uma pasta está compartilhada como somente leitura.
> Ela foi compartilhada sem write. O dono precisa rodar config unshare nela, e depois config share com write.

> [!PROBLEM] O prompt diz que este computador já compartilha 16 pastas.
> Feche um compartilhamento com config unshare, para abrir espaço para outro.

> [!PROBLEM] O prompt diz que outra pasta já está compartilhada com esse nome.
> O compartilhamento usa o nome da pasta, então só uma pode ter cada nome. Feche a outra primeiro.

> [!PROBLEM] O prompt diz que um host não foi encontrado nesta rede.
> Confira o nome de host. O Network.Computers lista os computadores da rede.

> [!PROBLEM] O prompt diz que a máquina de um caminho está desligada.
> Ligue esse computador.

> [!PROBLEM] O prompt diz que o compartilhamento é inexistente naquele host.
> Aquele computador não compartilha nenhuma pasta com esse nome. Pergunte o nome certo para o dono.

> [!PROBLEM] O prompt diz que um compartilhamento precisa de um nome.
> Escreva o host, depois o compartilhamento, e então o resto do caminho: \\\\host\\compartilhamento\\pasta.

> [!SEE] jsc:network_gateway, jsc:shared_folders, jsc:remote_access, jsc:messaging_library
