---
section: library_systems
order: 479
---
# Um sistema feito de partes, em Sigma

Você também pode escrever um sistema como os primeiros sistemas eram escritos: em Sigma, parte por parte, cada parte com trabalho de verdade. A sua pasta guarda um .osproj que diz o que o sistema é, e uma pasta para cada parte. O projeto Sistema Operacional em Sigma do Virtual Studio começa com todas elas já fazendo o seu trabalho, então a sua primeira compilação já inicializa.

A {{table}} mostra as partes de um sistema.

Table: As partes de um sistema

| Parte | O que ela faz | Escrita em |
| --- | --- | --- |
| `boot` | O setor de boot: o primeiro código que a máquina roda, no máximo 512 bytes dele. Diz o que carrega. | Sigma |
| `kernel` | Começa em kmain. Distribui a memória em páginas, escolhe uma tarefa no fim de cada fatia e responde às chamadas de sistema. | Sigma |
| `drivers` | Controlam a tela, o teclado, o disco e a rede pelas portas da máquina. Um dispositivo sem driver não existe para o sistema. | Sigma |
| `fs` | O sistema de arquivos próprio, ou nada, quando o .osproj fica com o fs_fat do mod. | Sigma |
| `init` | A primeira tarefa: inicia o shell e entrega o teclado a ele. | Sigma |
| `shell` | Lê uma linha e a responde. | Sigma ou Sigma# |
| `libstd` | Aquilo com que os programas do sistema são compilados, para chamar o seu kernel. | Sigma |
| `setup` | Diz como o sistema é instalado. | Sigma ou Sigma# |

## A biblioteca do kernel

Uma parte traz a biblioteca do kernel com use kernel;. Ela dá os números em que um kernel fala: as interrupções IRQ_TIMER e IRQ_KEYBOARD, as portas PORT_KBD_DATA, PORT_SCREEN e PORT_TIMER, as chamadas de sistema de SYS_EXIT a SYS_YIELD, e os erros como ENOSYS. Ela dá a struct context, aquilo com que uma tarefa é trocada, e estas chamadas.

A {{table}} mostra as chamadas da biblioteca do kernel.

Table: As chamadas da biblioteca do kernel

| Chamada | O que ela faz |
| --- | --- |
| `inb(port)`, `outb(port, value)` | Leem e escrevem as portas da máquina: 0x60 o próximo código do teclado, 0x64 se há um esperando, 0x40 os ticks do timer, e 0xE9 a tela, um caractere de cada vez. |
| `irq_install(n, handler)` | Faz de handler a função que a interrupção n chama. |
| `save_context(c)`, `load_context(c)` | Guardam em c a tarefa que rodou a fatia que acabou, e escolhem a tarefa em c para rodar a próxima. |
| `tty_push(c)` | Digita um caractere no tty: mostrado na tela, e a linha entregue ao programa em primeiro plano quando ela termina. |
| `task_count()`, `task_pid(i)` | Os programas que a máquina roda, que o escalonador recebe como tarefas. |
| `spawn(path)`, `focus(pid)` | Iniciam um programa do sistema, e entregam o teclado a ele. |
| `mem_kb()`, `disk_mb()`, `disk_label()`, `net_name()` | O que a máquina tem de memória, disco e rede. |
| `sys(n, a, b, c)` | A chamada de sistema de um programa ao kernel, que o seu syscall responde. |

Estas chamadas são o hardware da máquina, a que uma parte escrita em Sigma# chega com `using Kernel.*;` ({{table}}).

Table: As chamadas da biblioteca do kernel no Sigma#

| No Sigma | No Sigma# |
| --- | --- |
| `inb`, `outb` | `Hardware.In`, `Hardware.Out` |
| `tty_push` | `Hardware.TtyPush` |
| `mem_kb`, `disk_mb`, `disk_label`, `net_name` | `Hardware.MemoryKb`, `Hardware.DiskMb`, `Hardware.DiskLabel`, `Hardware.NetName` |
| `task_count`, `task_pid` | `Hardware.TaskCount`, `Hardware.TaskPid` |
| `spawn`, `focus` | `Hardware.Spawn`, `Hardware.Focus` |
| `sys` | `Hardware.Syscall` |
| `boot_progress`, quanto o kernel já subiu, que a barra da página de inicialização mostra | `Hardware.BootProgress` |
| `boot_done`, chamado sozinho assim que kmain retorna | `Hardware.BootDone` |

## Como a máquina o roda

A máquina roda primeiro o setor de boot, e mostra o que ele imprime. Depois inicia o kernel como o seu processo 1, em kmain, e o sistema está no ar quando kmain retorna. No fim de cada fatia a máquina gera a interrupção do timer: o escalonador do kernel roda, e a tarefa que ele carrega com load_context roda em seguida. Cada tecla no monitor põe os seus códigos na porta 0x60, como o teclado de um PC os envia, e gera a interrupção do teclado. Cada sys que um programa chama é respondido pelo syscall do kernel, com os créditos do próprio kernel.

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

O sigma build --os com a pasta do sistema o compila parte por parte, e diz cada parte em uma linha. Ele cobra do kernel o que uma máquina precisa antes de inicializar um: kmain, um gerenciador de memória chamado mm_init, um escalonador chamado schedule, handlers para as interrupções do timer e do teclado, e syscall. Uma chamada de sistema que a sua tabela deixa de fora é um aviso, já que um programa que a faz recebe ENOSYS. Depois a compilação grava boot.bin, kernel.img e as listagens do shell e do setup no obj da pasta, à parte dos códigos-fonte, e a imagem e os arquivos de instalação do sistema no out, como a compilação de qualquer sistema faz ([](jsc:system_os_library)). Instalado, o sistema tem o setor de boot e o kernel na própria raiz.

> [!DEFINE] Interrupção
> Uma chamada que a máquina faz ao kernel quando algo acontece, como uma fatia terminando ou uma tecla sendo pressionada.

> [!DEFINE] Porta
> Um número que o kernel lê ou escreve para alcançar um dispositivo da máquina.

## Se algo der errado

> [!PROBLEM] A compilação diz que o boot.bin ocupa mais bytes do que um setor de boot guarda.
> Um setor de boot guarda 512 bytes de código. Mantenha a parte boot no que ela diz e no que ela carrega.

> [!PROBLEM] A compilação diz que o kernel não tem kmain, mm_init, schedule ou syscall.
> Escreva a função que ela indica: a máquina chama cada uma delas.

> [!PROBLEM] A compilação avisa que uma chamada de sistema não tem handler.
> Acrescente a chamada à tabela em syscall.sg, como [SYS_RENAME] = sys_rename, e escreva o seu handler.

> [!PROBLEM] A tela não diz nada quando uma tecla é pressionada.
> O driver do teclado não instala handler para IRQ_KEYBOARD, ou o seu mapa transforma o código em nada.

> [!SEE] jsc:system_os_library, jsc:sigma_c_programs
