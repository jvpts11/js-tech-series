---
section: sigma_organising
order: 421
---
# Namespaces e using

Em um programa em Sigma#, todo tipo faz parte de um namespace, que é um nome que agrupa tipos. O arquivo declara o dele com uma linha antes dos tipos, como namespace Shop;, e daí em diante tudo que está no arquivo é desse namespace. Assim, dois programas podem ter cada um o seu Till sem dar confusão. São essas primeiras linhas que dizem ao compilador de onde vem cada tipo que você usa.

Um programa em Sigma não tem namespace nem using. Ele escreve use standard; e já alcança a biblioteca do Sigma ([](jsc:sigma_c_programs)).

A biblioteca também é dividida em namespaces. Para usar um tipo dela, coloque uma linha using no topo do arquivo, antes da linha namespace. A linha para um namespace inteiro termina com asterisco, e a linha para um tipo só, não: using System.IO.\*; traz tudo que há em System.IO, e using System.IO.Console; traz só o Console. O asterisco também alcança os namespaces que estão embaixo, então using System.\*; sozinho já traz o System inteiro.

```sgs Ping.sgs
using System.IO.*;

namespace Garage.Tools;

class Ping
{
    static void Main() { Console.PrintLine("up"); }
}
```

A {{table}} mostra os namespaces que você vai encontrar.

Table: Os namespaces que você vai encontrar

| Namespace | O que tem |
| --- | --- |
| `Standard` | A biblioteca do Sigma, que o Sigma# também alcança: Console, File, Math, Script e outros. |
| `System` | Action, Func, IScript e as exceções. |
| `System.IO` | Console, File, Path e Directory. |
| `System.Utils` | Math, Convert, Random, Time, Calendar e Stopwatch. |
| `System.Text` | StringBuilder, Regex, Json e outras ferramentas para texto. |
| `System.Collections` | List, Map, Queue, Stack e Set. |
| `System.Machine` | Computer, Redstone e o que a máquina sabe sobre ela mesma. |
| `System.Network`, `System.Operations` | A rede, os outros computadores dela, os barramentos e as Operações. |
| `System.Execution`, `System.Threading` | Program, Process e Thread. |
| `System.UI`, `System.Sound` | Janelas e widgets; bipes, melodias e músicas. |
| `External.Create` e os outros nomes `External` | O que outros mods acrescentam, cada um só com o mod dele instalado. |

O [capítulo da biblioteca](jsc:sigma_library) explica todos. E não precisa decorar nada: quando falta trazer um tipo, o compilador diz qual linha colocar.

Se o seu programa declarar um tipo com o mesmo nome de um da biblioteca, vale o seu. O nome completo, como System.IO.Console.PrintLine("hi"), funciona no Sigma# sem nenhuma linha using. Já o Sigma recusa nomes completos.

Quando o seu próprio programa tem vários namespaces, um arquivo também traz outro seu com using, como em using Tools.\*;.

Table: O começo de um projeto novo

| Projeto | Primeiras linhas |
| --- | --- |
| Programa de console em Sigma# | `using System.IO.*; depois o namespace, depois a classe` |
| Script em Sigma# | `using System.*; e using System.IO.*; depois o namespace, depois a classe` |
| Programa de console em Sigma | `use standard; depois int main(void)` |
| Script em Sigma | `use standard; depois on_init e on_tick` |

## Um programa em vários arquivos

Quando um programa cresce, divida. Deixe cada classe em um arquivo só dela, com o nome da classe: Map.sgs fica com Map, Player.sgs fica com Player. Não existe import nem include de um arquivo para o outro, porque os arquivos que declaram o mesmo namespace enxergam as classes uns dos outros como se fossem um arquivo só. O que uma classe usa da outra precisa ser public, já que um membro sem nenhuma palavra de acesso é private. E só um dos arquivos tem o Main.

Depois, compile os arquivos juntos. A {{table}} mostra os jeitos.

Table: Como compilar vários arquivos em um programa só

| Comando | O que entra no programa |
| --- | --- |
| `sigma build` | Todos os arquivos da pasta em que você está, ou da pasta src dela. |
| `sgsc Main.sgs Map.sgs Player.sgs` | Os arquivos que você citar. |
| Virtual Studio | Todos os arquivos do projeto ([](jsc:sigma_projects)). |

O comando sigma run compila só o arquivo que você citar. Se o programa tem vários, compile primeiro e rode o que a compilação gerou ([](jsc:sigma_run)). E como o sigma build pega tudo que está na pasta, deixe os seus testes em outra.

## Se algo der errado

> [!PROBLEM] O compilador não conhece uma classe que está em outro arquivo.
> Os arquivos não foram compilados juntos, ou estão em namespaces diferentes. Compile a pasta com sigma build e confira a linha namespace dos dois.

> [!PROBLEM] O compilador diz que 'Console' está em System.IO; adicione 'using System.IO.\*;' ou 'using System.IO.Console;' no topo do arquivo.
> Coloque uma dessas linhas using no topo do arquivo.

> [!PROBLEM] O compilador diz que 'System.IO' nomeia um namespace.
> Escreva 'using System.IO.\*;' para trazer tudo que há nele, ou o nome de um dos tipos.

> [!PROBLEM] O compilador diz que todo tipo está em um namespace.
> Coloque uma linha namespace antes do primeiro tipo, como namespace Shop;.

> [!PROBLEM] O compilador diz que um using precisa vir antes do namespace e dos tipos.
> Passe a linha using para cima da linha namespace.

> [!PROBLEM] O compilador recusa using no Sigma, e chama o arquivo de Σ antigo.
> Escreva use standard; no lugar, que traz tudo que o Sigma tem. Ou, se o arquivo foi escrito com classes, troque o final do nome para .sgs e compile com o sgsc.

> [!SEE] jsc:sigma_entry_points, jsc:sigma_library
