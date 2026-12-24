---
section: library_systems
order: 479
---
# Um sistema feito em partes, em Sigma

Dá para escrever um sistema operacional como os primeiros foram escritos: em Sigma, parte por parte, com cada uma fazendo um trabalho de verdade. É o caminho comprido, porque um sistema escrito como uma classe só, em Sigma#, dá bem menos trabalho ([](jsc:system_os_library)). Escolha este se você quer ver por dentro como funcionam um kernel, um escalonador e um driver de teclado, em uma máquina que roda o que você escreveu.

A pasta do sistema tem um arquivo .osproj, que diz o que ele é, e uma pasta para cada parte. Você não começa do zero: no Novo Projeto do Virtual Studio, escolha Sistema operacional em Sigma ([](jsc:virtual_studio)). Todas as partes já vêm prontas e funcionando, então a primeira compilação já dá boot.

A {{table}} mostra as partes de um sistema.

Table: As partes de um sistema

| Parte | O que faz | Escrita em |
| --- | --- | --- |
| `boot` | O setor de boot: o primeiro código que a máquina roda, com no máximo 512 bytes. Ele diz o que está carregando. | Sigma |
| `kernel` | Começa no kmain. Distribui a memória em páginas, escolhe uma tarefa no fim de cada fatia e responde às chamadas de sistema. | Sigma |
| `drivers` | Comandam a tela, o teclado, o disco e a rede pelas portas da máquina. Para o sistema, um dispositivo sem driver não existe. | Sigma |
| `fs` | Um sistema de arquivos só seu. Fica vazia quando o .osproj usa o fs_fat, que é o do mod. | Sigma |
| `init` | A primeira tarefa: abre o shell e entrega o teclado para ele. | Sigma |
| `shell` | Lê uma linha e responde. | Sigma ou Sigma# |
| `libstd` | A biblioteca com que os programas do sistema são compilados, para chamar o kernel. | Sigma |
| `setup` | Diz como o sistema é instalado. | Sigma ou Sigma# |

Só boot e kernel são obrigatórias. Já os drivers são reconhecidos pelo nome do arquivo: screen, vga ou graphics, sound, net, disk, cd, usb e printer.

O .osproj é um arquivo de texto com uma chave e um valor por linha ({{table}}). Uma linha que começa com \# é ignorada, e uma chave que você não escreve fica com o valor da última coluna.

Table: O que o .osproj diz

| Chave | O que diz | Se você não escrever |
| --- | --- | --- |
| `name` | O nome do sistema. | A compilação para: todo sistema precisa de um nome. |
| `version` | A versão dele. | `1.0` |
| `author` | Quem escreveu. | O nome do computador em que ele é compilado |
| `era` | A era de hardware mais antiga em que ele instala: Vintage, Legacy, Transition, Standard ou Advanced. | `Standard` |
| `isa` | O conjunto de instruções para o qual ele é compilado: IA16, IA32, X86_64, M68K, PowerPC ou ARM64. | `X86_64` |
| `memory` | A memória que ele reserva para si, em megabytes (MB). | `64` |
| `fs` | fs_fat para usar o sistema de arquivos do mod, ou own para usar o da parte fs. | `fs_fat` |

## A biblioteca do kernel

Para trazer a biblioteca do kernel, uma parte escreve use kernel; no topo do arquivo. Nela estão os números que um kernel usa: as interrupções IRQ_TIMER e IRQ_KEYBOARD, as portas PORT_KBD_DATA, PORT_KBD_STATUS, PORT_SCREEN e PORT_TIMER, as chamadas de sistema, de SYS_EXIT a SYS_YIELD, e os erros, como ENOSYS. Tem também a struct context, que guarda o que é preciso para trocar de tarefa, e as chamadas abaixo.

A {{table}} mostra as chamadas da biblioteca do kernel.

Table: As chamadas da biblioteca do kernel

| Chamada | O que faz |
| --- | --- |
| `inb(port)`, `outb(port, value)` | Leem e escrevem nas portas da máquina: em 0x60 está o próximo código do teclado, em 0x64 se tem algum esperando, em 0x40 os ticks do timer, e em 0xE9 a tela, um caractere por vez. |
| `irq_install(n, handler)` | Faz a interrupção n chamar a função handler. |
| `save_context(c)`, `load_context(c)` | A primeira guarda em c a tarefa que rodou na fatia que acabou. A segunda escolhe a tarefa em c para rodar na próxima. |
| `tty_push(c)` | Digita um caractere no tty: ele aparece na tela e, no fim da linha, ela vai inteira para o programa que está na frente. |
| `task_count()`, `task_pid(i)` | Os programas que a máquina está rodando, que o escalonador trata como tarefas. |
| `spawn(path)`, `focus(pid)` | Abrem um programa do sistema e entregam o teclado para ele. |
| `mem_kb()`, `disk_mb()`, `disk_label()`, `net_name()` | O que a máquina tem de memória, de disco e de rede. |
| `sys(n, a, b, c)` | A chamada de sistema que um programa faz ao kernel, e que o syscall dele responde. |

Estas chamadas são o hardware da máquina. Uma parte escrita em Sigma# chega nele com `using Kernel.*;` ({{table}}).

Table: As chamadas da biblioteca do kernel em Sigma#

| Em Sigma | Em Sigma# |
| --- | --- |
| `inb`, `outb` | `Hardware.In`, `Hardware.Out` |
| `tty_push` | `Hardware.TtyPush` |
| `mem_kb`, `disk_mb`, `disk_label`, `net_name` | `Hardware.MemoryKb`, `Hardware.DiskMb`, `Hardware.DiskLabel`, `Hardware.NetName` |
| `task_count`, `task_pid` | `Hardware.TaskCount`, `Hardware.TaskPid` |
| `spawn`, `focus` | `Hardware.Spawn`, `Hardware.Focus` |
| `sys` | `Hardware.Syscall` |
| `boot_progress`, quanto falta para o kernel subir, que aparece na barra da tela de inicialização | `Hardware.BootProgress` |
| `boot_done`, chamada sozinha quando o kmain retorna | `Hardware.BootDone` |

## Como a máquina roda o sistema

Primeiro a máquina roda o setor de boot e mostra o que ele escreve. Depois ela começa o kernel, no kmain, como o processo 1, e o sistema está no ar quando o kmain retorna. No fim de cada fatia, a máquina dispara a interrupção do timer: o escalonador do kernel roda, e a tarefa que ele carregar com load_context é a próxima. Cada tecla apertada no monitor põe os códigos dela na porta 0x60, como o teclado de um PC faz, e dispara a interrupção do teclado. E cada sys que um programa chama é respondido pelo syscall do kernel, com os créditos do próprio kernel.

Este é o miolo de um driver de teclado: ele lê o código, transforma em um caractere pelo mapa dele, e digita.

```sg kbd.sg
use kernel;

static char keymap[64] = "\0\01234567890-=\0\tqwertyuiop[]\n\0asdfghjkl;'`\0\\zxcvbnm,./\0*\0 ";

void kbd_irq(void) {
    int code = inb(PORT_KBD_DATA);
    if (code & 0x80)
        return;
    if (code < 64)
        tty_push(keymap[code]);
}

void kbd_init(void) {
    irq_install(IRQ_KEYBOARD, kbd_irq);
}
```

## Compilando

Digite sigma build --os e a pasta do sistema, como em sigma build --os Lantern. O sistema é compilado parte por parte, com uma linha para cada uma. O kernel só passa se tiver o que a máquina precisa para dar boot nele: kmain, um gerenciador de memória chamado mm_init, um escalonador chamado schedule, funções para as interrupções do timer e do teclado, e syscall. Uma chamada de sistema que ficou fora da tabela dele é só um aviso, mas o programa que usar ela vai receber ENOSYS.

No fim, boot.bin, kernel.img e as listagens do shell e do setup vão para a pasta obj, separadas do código-fonte, e a imagem do sistema e os arquivos de instalação vão para a pasta out, como em qualquer sistema. Se tiver uma mídia virgem em alguma unidade da máquina, o instalador também é gravado nela. Como instalar a partir daí está em [](jsc:system_os_library). Depois de instalado, o sistema tem o setor de boot e o kernel na raiz dele.

> [!DEFINE] Interrupção
> Uma chamada que a máquina faz ao kernel quando alguma coisa acontece, como o fim de uma fatia ou uma tecla apertada.

> [!DEFINE] Porta
> Um número que o kernel lê ou escreve para falar com um dispositivo da máquina.

## Se algo der errado

> [!PROBLEM] A compilação diz que o boot.bin ocupa mais bytes do que cabem em um setor de boot.
> Só cabem 512 bytes de código. Deixe na parte boot só o que ela mostra e o que ela carrega.

> [!PROBLEM] A compilação diz que o kernel não tem kmain, mm_init, schedule ou syscall.
> Escreva a função que ela pediu: a máquina chama todas elas.

> [!PROBLEM] A compilação diz que um arquivo é Σ#, e que as partes do kernel são escritas em Σ.
> Tem um arquivo .sgs em uma das partes que só aceitam Sigma. Só o shell e o setup podem ser em Sigma#.

> [!PROBLEM] A compilação avisa que uma chamada de sistema não tem handler.
> Acrescente a chamada na tabela do syscall.sg, como [SYS_RENAME] = sys_rename, e escreva a função que responde a ela.

> [!PROBLEM] Você aperta uma tecla e nada aparece na tela.
> O driver do teclado não instalou uma função para IRQ_KEYBOARD, ou o mapa dele não tem um caractere para esse código.

> [!SEE] jsc:system_os_library, jsc:sigma_c_programs
