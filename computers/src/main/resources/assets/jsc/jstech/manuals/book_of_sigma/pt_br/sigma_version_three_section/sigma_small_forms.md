---
section: sigma_version_three_section
order: 432
---
# sealed, classes estáticas, params, funções locais e nameof

A versão 3 traz para o Sigma# cinco formas pequenas do C#. Cada uma poupa um pouco de escrita, ou faz o compilador pegar um deslize seu, e nenhuma muda o jeito como o programa roda. O Sigma não tem nenhuma delas.

Table: As formas pequenas

| Como escrever | O que significa |
| --- | --- |
| `sealed class Tool` | Nenhuma classe pode ser construída em cima de Tool. Em um override, sealed diz que nenhuma classe mais abaixo substitui o método de novo. |
| `static class Tools` | Uma classe só com membros estáticos, que nunca é criada com new. |
| `int Sum(params int[] values)` | O último parâmetro recebe os valores um por um, como em Sum(1, 2, 3), ou um array inteiro. |
| `int Twice(int n) => n * 2;` | Uma função local: um método escrito dentro de outro, que usa as variáveis locais dele, como uma lambda. |
| `nameof(count)` | O texto do último nome escrito, neste caso count, que já se sabe ao compilar. Se você mudar o nome da variável e esquecer aqui, o compilador avisa. |

Uma classe estática é o lugar para umas poucas ferramentas que não precisam de objeto, como algumas contas. O params serve para um método que aceita quantos valores você quiser. E uma função local serve para um trecho de trabalho que só um método usa.

```sgs Small.sgs
using System.*;

namespace Tools;

static class Small
{
    static int Sum(params int[] values)
    {
        int total = 0;
        for (int i = 0; i < values.Length; i++)
        {
            total += values[i];
        }
        return total;
    }

    static void Main()
    {
        int Twice(int n) => n * 2;
        int sum = Sum(1, 2, 3);
        Console.PrintLine(nameof(sum) + " = " + Twice(sum));
    }
}
```

Este programa escreve sum = 12.

A forma curta com => vale para funções locais e lambdas. Um método de uma classe tem o corpo entre chaves.

> [!DEFINE] Função local
> Um método escrito dentro de outro método, e que só ele chama.

## Se algo der errado

> [!PROBLEM] O compilador diz que params vai no último parâmetro.
> Passe o parâmetro com params para o fim da lista.

> [!PROBLEM] O compilador diz que um membro de uma classe estática também tem de ser estático.
> Coloque static no membro, ou tire o static da classe.

> [!PROBLEM] O compilador diz que uma classe é sealed, então nada pode se apoiar nela nem substituí-la.
> Se a classe for sua, tire o sealed dela. Se não for, guarde um objeto dela em um campo, em vez de herdar.

> [!SEE] jsc:sigma_methods_out_ref, jsc:sigma_classes
