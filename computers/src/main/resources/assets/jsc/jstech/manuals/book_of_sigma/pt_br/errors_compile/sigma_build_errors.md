---
section: errors_compile
order: 490
---
# Recusas de compilação

O compilador também pode recusar uma compilação por dois motivos que nada têm a ver com os erros do seu texto. O primeiro é um recurso que o compilador ainda não compila. O segundo é uma máquina alvo que roda apenas o conjunto de instruções mais antigo.

Table: Recusas durante a compilação

| Código | Mensagem | O que significa e a correção |
| --- | --- | --- |
| `S4011` | um texto com buracos que nunca foi reduzido ainda não é compilado | O compilador ainda não compila um texto com valores inseridos nele. Escreva o texto de outro jeito. |
| `S4011` | uma lambda dentro de outra que mantém a sua variável ainda não é compilada | O compilador ainda não compila uma lambda aninhada em outra. Escreva-a sem o aninhamento. |
| `S4011` | uma lambda que mantém uma variável declarada por um laço ainda não é compilada | O compilador ainda não compila uma lambda que mantém a variável de um laço. Reescreva a lambda para que ela não mantenha essa variável. |
| `S4012` | IA-16 roda apenas Σ; escreva em Σ, em um projeto Σ | Um programa Sigma# pediu o conjunto de instruções IA-16, o mais antigo. Escreva o programa em Sigma, em um projeto Sigma. |

A mensagem de S4012 aparece na linha 1, coluna 1 do arquivo.

## Um sistema feito de partes

Quando você compila um sistema de partes com `sigma build --os`, a compilação verifica o sistema antes de gravar qualquer coisa, para que uma máquina nunca inicialize um kernel que não pode rodar. Estas recusas nomeiam a parte que está errada.

Table: Recusas ao compilar um sistema de partes

| Código | Mensagem | O que significa e a correção |
| --- | --- | --- |
| `S4101` | <arquivo> ocupa <bytes> bytes, e um setor de boot guarda 512 | A listagem da parte boot é maior que um setor de boot. Faça a parte boot fazer menos: ela só precisa dizer o que carrega. |
| `S4102` | o kernel não tem kmain, onde a máquina o inicia | Escreva um `void kmain(void)` nos arquivos do kernel. |
| `S4103` | o kernel não tem mm_init: escreva o seu gerenciador de memória, que distribui as páginas da máquina | Escreva um `mm_init` que prepare as páginas de memória. |
| `S4104` | o kernel não tem schedule: a interrupção do timer não teria com que escolher a próxima tarefa | Escreva um `schedule` que escolha a próxima tarefa. |
| `S4105` | o kernel não instala handler para a interrupção do timer, IRQ_TIMER: nenhuma tarefa trocaria nunca | Instale um handler com `irq_install(IRQ_TIMER, ...)`. |
| `S4106` | o kernel não instala handler para a interrupção do teclado, IRQ_KEYBOARD: nenhuma tecla seria lida nunca | Instale um handler com `irq_install(IRQ_KEYBOARD, ...)`, normalmente no driver do teclado. |
| `S4107` | o kernel não tem syscall: nenhum programa poderia chamá-lo | Escreva um `syscall` que responda às chamadas que os programas do sistema fazem. |
| `S4108` | nenhum handler para <chamadas>: um programa que faz uma dessas chamadas recebe ENOSYS | Um aviso, não uma recusa: a tabela de chamadas de sistema deixa essas chamadas de fora. Acrescente-as à tabela quando um programa precisar delas. |
| `S4109` | o sistema não tem a pasta <parte>: um sistema é feito de boot, kernel, drivers, fs, init, shell, libstd e setup | Acrescente a pasta. Um sistema precisa pelo menos das partes boot e kernel. |
| `S4110` | <arquivo> é Σ#: o setor de boot e as partes do kernel são escritos em Σ | Escreva esse arquivo em Sigma, como um arquivo .sg. O shell e o setup podem ser Sigma#. |
| `S4111` | <projeto> diz que <chave> é <valor>, que não é nenhum de <escolhas> | O arquivo .osproj dá um valor que não pode dar. Troque-o por uma das escolhas que a mensagem lista. |

## Se algo der errado

> [!PROBLEM] Diz que uma lambda ainda não é compilada, ou que um texto ainda não é compilado.
> O compilador ainda não suporta essa forma. Escreva a lambda ou o texto de outro jeito.

> [!PROBLEM] Diz que IA-16 roda apenas Σ.
> Seu programa Sigma# tem como alvo o conjunto de instruções mais antigo, IA-16, que roda apenas Sigma. Escreva-o em Sigma, dentro de um projeto Sigma.

> [!SEE] jsc:sigma_compile_errors
