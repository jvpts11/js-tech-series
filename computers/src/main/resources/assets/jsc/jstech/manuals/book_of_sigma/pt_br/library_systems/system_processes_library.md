---
section: library_systems
order: 477
---
# Processos, memória, discos, serviços e drivers

Estes tipos servem para ler a máquina em que o seu sistema roda, e para abrir e fechar os programas dele. Todos são de System.OS: escreva using System.OS.\*; no topo do arquivo. Processes, Disk, Memory e Drivers funcionam em qualquer programa, em qualquer sistema. Já Services só existe em um sistema que você escreveu ([](jsc:system_os_library)).

A {{table}} mostra os membros de Processes:

Table: Membros de Processes

| Membro | O que faz |
| --- | --- |
| `Processes.Start(path), Processes.Start(path, args)` | Abre um programa do disco e devolve o Process dele. O args é uma List de textos, que o programa lê em Program.Args. |
| `Processes.Stop(pid, signal)` | Encerra o processo com esse número. O sinal é um texto, como "TERM", mas o processo para do mesmo jeito com qualquer um. |
| `Processes.List()` | Todos os processos da máquina, em uma List de records ProcessInfo. |
| `Processes.SetPriority(pid, level)` | Muda a prioridade do processo: high, normal, low ou idle. |
| `Processes.Yield()` | Passa o resto da vez para o próximo programa. |
| `Processes.Current` | O próprio processo que está perguntando. |

Um ProcessInfo tem quatro valores: Id, Name, State e HeldBytes. Se você escrever ele inteiro, com Console.PrintLine(info), sai só o nome do tipo, como em qualquer classe. Escreva o valor que você quer, como info.Name. Tem mais sobre ele e sobre o Process em [](jsc:computer_info) e [](jsc:programs_and_processes).

Para saber quanto espaço tem no disco do sistema e na memória da máquina, use estes membros:

Table: Membros de Disk e Memory

| Membro | O que devolve |
| --- | --- |
| `Disk.FreeMb, Disk.SizeMb` | O espaço livre no disco do sistema e o tamanho dele, em megabytes (MB). |
| `Disk.Mounted()` | Uma List das unidades que a máquina lê, entre discos e mídias, com a do sistema em primeiro lugar. |
| `Memory.TotalMb, Memory.FreeMb` | A memória da máquina e quanto dela está livre, em megabytes (MB). |
| `Memory.HeldBy(pid)` | Quanto um processo ocupa, em megabytes (MB). |
| `Memory.Ledger()` | Uma List de textos, um para cada processo, com o número, o nome e quanto ele ocupa. |
| `Memory.Refuse, Memory.GoDown` | O que o OnOutOfMemory devolve para recusar o pedido, ou para derrubar o sistema. |
| `Memory.Alloc, Memory.AllocZeroed, Memory.Resize, Memory.Free` | A memória crua do próprio programa, que os ponteiros alcançam a partir da versão 3 ([](jsc:sigma_pointers)). |
| `Memory.Copy, Memory.Fill, Memory.Compare` | Copiam, preenchem ou comparam bytes da memória crua, com uma instrução para cada 64 deles. |

Um serviço é um programa que fica rodando enquanto o sistema está no ar, e que você inicia e para pelo nome. Os serviços, e os dispositivos que o sistema controla, ficam nestes membros:

Table: Membros de Services e Drivers

| Membro | O que faz |
| --- | --- |
| `Services.Register(name, path)` | Registra um programa do disco como serviço. Os registrados iniciam junto com o sistema, na ordem em que você registrou, até 64 deles. |
| `Services.Start(name), Services.Stop(name)` | Inicia ou para um serviço. O Start devolve true quando o serviço está rodando, e o Stop quando ele estava rodando e parou. |
| `Services.Status(name)` | running, stopped ou unknown, ou seja, rodando, parado ou desconhecido. |
| `Drivers.Devices()` | Os dispositivos que o sistema controla, em uma List de records Device. |
| `Drivers.Has(class)` | Se a máquina tem um dispositivo dessa classe que o sistema controla. |
| `Device.Name, Device.Class` | O nome do dispositivo e a classe dele: text, graphics, sound, network, disks ou optical. |

O Services.Start também inicia um serviço que você não registrou: uma classe do código do próprio sistema que implementa IScript, pelo nome dela.

Estas linhas, no OnBoot de um sistema, registram um serviço e conferem se tem som antes de uma mensagem:

```sgs Watchman.sgs
Services.Register("watchman", "/Lantern/watchman.asm");
if (Drivers.Has("sound")) {
    Boot.Line("Sound card found");
}
Boot.Done();
```

O Sigma também tem, no Standard, os membros que recebem e devolvem valores simples. Os que devolvem uma lista ou um processo só existem no Sigma#.

## Se algo der errado

> [!PROBLEM] Services.Start devolve false.
> Não tem um programa no caminho que você registrou, ou nenhum com esse nome na pasta do sistema. Compile o serviço para essa pasta.

> [!PROBLEM] O programa para e diz que Services.Register só responde numa máquina que roda um sistema escrito por um jogador.
> Você rodou ele em um dos sistemas do mod. Neles, faça um programa que fica rodando ([](jsc:sigma_entry_points)).

> [!PROBLEM] O programa para e diz que não existe um processo com esse número.
> O processo acabou antes de você parar ele. Leia Processes.List() de novo.

> [!SEE] jsc:system_os_library
