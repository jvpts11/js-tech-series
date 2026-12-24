---
section: errors_compile
order: 490
---
# Quando a compilação é recusada

Às vezes o seu código está certo e mesmo assim o compilador recusa ele. Isso acontece por dois motivos. O primeiro é uma forma que a linguagem tem, mas que o compilador ainda não sabe compilar: são dois tipos de lambda. O segundo é pedir um processador que só roda Sigma. A {{table}} mostra os dois.

Table: Recusas na compilação

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S4011` | o compilador ainda não sabe compilar uma lambda que mantém uma variável que um loop declara | A lambda usa uma variável que um for ou um foreach declara, ou que foi declarada dentro do loop. Escreva um método que recebe o valor e devolve a lambda, e chame ele dentro do loop. |
| `S4011` | o compilador ainda não sabe compilar uma lambda dentro de outra que mantém sua variável | A lambda de dentro usa uma variável ou um parâmetro da de fora. Escreva um método que recebe esse valor e devolve a lambda de dentro. |
| `S4011` | o compilador ainda não sabe compilar uma string com buracos que nunca foi reduzida | Esta não deve aparecer para você, porque strings interpoladas funcionam. Se aparecer, junte os pedaços com +. |
| `S4012` | IA-16 só executa Σ; escreva-o em Σ, em um projeto Σ | Um programa em Sigma# pediu o IA-16, o conjunto de instruções mais antigo. Escreva ele em Sigma, ou compile para x86 ou mais novo. |

O lugar que o S4011 indica é o método em que a lambda está, e não a própria lambda. Já a mensagem do S4012 aparece na linha 1, coluna 1 do arquivo.

É assim que se escreve uma lambda dentro de um loop para ela compilar. O método Printer recebe o número, então cada lambda fica com um valor só dela, e o programa mostra 0, 1 e 2, um número por linha:

```sgs Printers.sgs
using System.*;
using System.IO.*;
using System.Collections.*;

namespace Printers;

class Program
{
    static Action Printer(int n)
    {
        return () => { Console.PrintLine("" + n); };
    }

    static void Main()
    {
        List<Action> all = new List<Action>();
        for (int i = 0; i < 3; i++)
        {
            all.Add(Printer(i));
        }
        foreach (Action one in all)
        {
            one();
        }
    }
}
```

## Um sistema feito de partes

Quando você compila um sistema feito de partes com `sigma build --os` ([](jsc:player_os_parts)), ele é conferido antes de qualquer coisa ser gravada, assim nenhuma máquina liga com um kernel que não funciona. Essas recusas não dizem arquivo nem linha, e aparecem assim: "S4102 erro: o kernel não tem kmain, onde a máquina o inicia". Aqui, kernel quer dizer tudo o que está nas pastas kernel, drivers, fs e init, que são compiladas juntas.

Table: Recusas em um sistema feito de partes

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S4101` | boot.bin ocupa <bytes> bytes, e um setor de boot guarda 512 | A parte boot está grande demais: cada instrução da listagem dela conta como 4 bytes, então cabem 128. Faça ela trabalhar menos: ela só precisa dizer o que vai carregar. |
| `S4102` | o kernel não tem kmain, onde a máquina o inicia | Escreva um `void kmain(void)` nos arquivos do kernel. |
| `S4103` | o kernel não tem mm_init: escreva o seu gerenciador de memória, que distribui as páginas da máquina | Escreva um `mm_init` que prepara as páginas de memória. |
| `S4104` | o kernel não tem schedule: a interrupção do timer não teria com que escolher a próxima tarefa | Escreva um `schedule` que escolhe a próxima tarefa. |
| `S4105` | o kernel não instala handler para a interrupção do timer, IRQ_TIMER: nenhuma tarefa trocaria nunca | Instale um handler com `irq_install(IRQ_TIMER, ...)`. |
| `S4106` | o kernel não instala handler para a interrupção do teclado, IRQ_KEYBOARD: nenhuma tecla seria lida nunca | Instale um handler com `irq_install(IRQ_KEYBOARD, ...)`, normalmente no driver do teclado. |
| `S4107` | o kernel não tem syscall: nenhum programa poderia chamá-lo | Escreva um `syscall` que responde às chamadas dos programas do sistema. |
| `S4108` | nenhum handler para <chamadas>: um programa que faz uma dessas chamadas recebe ENOSYS | Isto é um aviso, e não uma recusa: a tabela de chamadas de sistema deixou essas de fora. Coloque elas na tabela quando algum programa precisar. |
| `S4109` | o sistema não tem a pasta <parte>: um sistema é feito de boot, kernel, drivers, fs, init, shell, libstd e setup | A pasta não existe, ou não tem nenhum arquivo-fonte. Um sistema precisa pelo menos das partes boot e kernel. |
| `S4110` | <arquivo> é Σ#: o setor de boot e as partes do kernel são escritos em Σ | Escreva esse arquivo em Sigma, terminando em .sg. Só o shell e o setup podem ser em Sigma#. |
| `S4111` | <projeto> diz que <chave> é <valor>, que não é nenhum de <opções> | O arquivo .osproj tem um valor que não existe. Troque por um dos que a mensagem lista. |

## Se algo der errado

> [!PROBLEM] O compilador diz que ainda não sabe compilar uma lambda.
> Leve a lambda para um método só dela, que recebe o valor que ela guarda, como no exemplo acima.

> [!PROBLEM] Aparece que IA-16 só executa Σ.
> O seu programa em Sigma# foi compilado para o IA-16, o conjunto de instruções mais antigo, que só roda Sigma. Escreva ele em Sigma, em um projeto Sigma, ou escolha x86, que serve para computadores da era Legacy em diante.

> [!SEE] jsc:sigma_compile_errors
