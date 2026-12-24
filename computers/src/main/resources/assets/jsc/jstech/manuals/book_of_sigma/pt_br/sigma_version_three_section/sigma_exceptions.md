---
section: sigma_version_three_section
order: 435
---
# Exceções: try, catch, finally e throw

Às vezes um passo do programa falha longe de quem sabe o que fazer: um método lê um arquivo, mas só quem chamou ele sabe se aquele arquivo fazia falta. Para isso, da versão 3 em diante, o Sigma# tem exceções. O Sigma não tem: lá, uma função avisa que falhou pelo valor que devolve ([](jsc:sigma_no_exceptions)).

O throw interrompe o que está acontecendo e lança uma exceção, que é um objeto do tipo Exception ou de uma classe construída em cima dele. O programa então procura um catch que aceite ela, primeiro no método que lançou, e depois em cada método que chamou ele.

O try protege um bloco. Cada catch depois dele diz um tipo de exceção, e aceita as desse tipo ou de um tipo construído em cima dele. Roda o primeiro que servir. O finally roda de qualquer jeito, não importa como o bloco terminou: no fim normal, com um return, um break ou um salto, ou por uma exceção. E um throw sozinho dentro de um catch lança de novo a exceção que ele recebeu.

```sgs Parse.sgs
using System.*;

namespace Tools;

class Parse
{
    static void Main()
    {
        try
        {
            int n = Convert.ToInt("seven");
            Console.PrintLine("" + n);
        }
        catch (FormatException failed)
        {
            Console.PrintLine("not a number: " + failed.Message);
        }
        finally
        {
            Console.PrintLine("done");
        }
    }
}
```

Este programa escreve "not a number: " com a mensagem da exceção, que diz que 'seven' não é um número, e depois "done".

A {{table}} mostra as exceções que a linguagem tem.

Table: As exceções que a linguagem tem

| Tipo | Quando é lançada |
| --- | --- |
| `NullReferenceException` | Uma variável vazia foi usada como se guardasse um objeto. |
| `ObjectDisposedException` | Um objeto foi usado depois do dispose dele. |
| `DivideByZeroException` | Um número foi dividido por zero. |
| `IndexOutOfRangeException` | Um índice está fora do array. |
| `ArgumentException, ArgumentOutOfRangeException` | Uma chamada recebeu um valor que ela não aceita. |
| `InvalidOperationException` | Um passo que o programa não pode dar agora, como um cast para um tipo que o objeto não é. |
| `FormatException` | O texto não é o número que se tentou ler. |
| `IOException, FileNotFoundException` | Não deu para ler ou escrever um arquivo, ou ele não existe. |
| `NetworkException` | O computador não está em uma rede. |
| `AccessViolationException` | Um ponteiro leu ou escreveu fora de qualquer bloco de memória crua. |

Todas são construídas em cima de Exception, então catch (Exception e) aceita qualquer uma. Em um programa que usa exceções, uma parada da linguagem, como uma divisão por zero, também é lançada como a exceção dela. Só ficar sem memória e fazer chamadas fundo demais não são lançadas: param o programa ali mesmo, sem catch e sem finally.

## O que uma exceção conta

Table: Os membros de uma exceção

| Membro | O que guarda |
| --- | --- |
| `Message` | O que deu errado, em uma frase. |
| `File`, `Line` | O arquivo-fonte e a linha em que ela foi lançada. |
| `Trace` | As chamadas por onde ela passou, em um array de textos. |
| `Inner` | A exceção que veio junto quando ela foi criada, ou null. |

## Lançando as suas

Escreva throw com uma exceção nova e a mensagem dela, como em throw new ArgumentException("no such bus");. Para separar as falhas do seu programa das outras, escreva uma classe em cima de Exception que passe a mensagem adiante: class NoIron : Exception { public NoIron(string why) : base(why) { } }. E, para lançar uma mais clara de dentro de um catch, passe a antiga junto: throw new InvalidOperationException("no plan", failed);.

## Quando ninguém captura

Uma exceção que ninguém captura para o programa, que escreve no console a mensagem dela e o caminho das chamadas. Quando você para um programa com sigma stop, com o Gerenciador de Tarefas ou com kill, os blocos finally rodam antes. Já com kill -9, ou quando a máquina fica sem energia, nada roda. Um throw custa 50 instruções, e mais 5 para cada chamada de onde ele sai.

> [!DEFINE] Exceção
> Um objeto lançado quando um passo falha, que um catch em algum ponto das chamadas pode receber e resolver.

> [!DEFINE] Finally
> Um bloco que roda sempre, não importa como o bloco antes dele terminou.

## Se algo der errado

> [!PROBLEM] O compilador diz que um catch antes deste já recebe toda exceção desse tipo.
> Coloque primeiro o catch do tipo mais específico, e deixe o de Exception por último.

> [!PROBLEM] O compilador diz que nada sai de um finally a não ser o seu próprio fim.
> Tire o return, o break ou o salto de dentro do finally, e faça isso depois do try.

> [!PROBLEM] O programa para, e embaixo da mensagem aparecem linhas que começam com "em".
> Uma exceção foi lançada e ninguém capturou. As linhas dizem onde: capture ela em um lugar em que o programa possa continuar, ou confira o valor antes do passo.

> [!PROBLEM] O compilador diz que 'try' fica guardada para uma versão futura da linguagem.
> A compilação está presa à versão 1 ou 2. Coloque o projeto na versão 3 ([](jsc:sigma_projects)).

> [!SEE] jsc:sigma_no_exceptions, jsc:sigma_runtime_stops
