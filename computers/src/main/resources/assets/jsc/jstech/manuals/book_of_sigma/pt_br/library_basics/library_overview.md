---
section: library_basics
order: 437
---
# A biblioteca e as duas linguagens

É pela biblioteca que um programa mexe com a máquina. Ela é um conjunto de tipos com nome, e cada tipo tem membros que você chama ou lê: o Console escreve no terminal, o File trabalha com os discos, o Time diz que horas são no mundo, e o Network lê o que a sua rede tem guardado. Você não instala nada para ter ela: a biblioteca já vem com a linguagem, e este capítulo explica tudo, página por página.

O Sigma e o Sigma# usam a mesma biblioteca, só que cada um alcança uma parte dela. O Sigma# alcança tudo, separado em namespaces como System.IO e System.Sound, que você traz com uma linha using ([](jsc:sigma_namespaces_using)). Já o Sigma alcança uma parte menor, chamada Standard, que você traz com a linha use standard;. Quase tudo que há no Standard se chama por funções de nome curto, como printf e fopen ([](jsc:standard_functions)).

Todo tipo do Standard também existe no Sigma#, no namespace dele. Por isso Console.PrintLine("hi") é a mesma chamada nas duas linguagens.

## Como chamar um membro

Quase todos os tipos são usados pelo próprio nome: você escreve o tipo, um ponto e o membro, como em Console.PrintLine("hi") ou Time.Tick. Se o membro tem parênteses, ele é uma chamada, e faz alguma coisa. Se não tem, ele é um valor, e você só lê.

Outros membros são de um objeto, como um arquivo que você abriu ou um barramento que você achou. Nesse caso, no lugar do nome do tipo vai o nome da sua variável: file.Close() fecha o arquivo que está na variável file. Nas tabelas deste capítulo, um membro assim aparece com o nome do tipo na frente, como FILE.Close().

A {{table}} mostra onde ler sobre cada parte da biblioteca.

Table: O que há na biblioteca

| Para mexer com | Tipos | Leia |
| --- | --- | --- |
| O terminal | `Console` | [](jsc:sigma_console) |
| Arquivos e pastas | `File, FILE, Path, Directory` | [](jsc:files_and_file_handles), [](jsc:folders_library) |
| Números, sorteios e tempo | `Math, Convert, Random, Time, Calendar, Stopwatch` | [](jsc:numbers_and_time), [](jsc:calendar_library) |
| Texto e dados | `StringBuilder, Regex, Json, Csv, Hash, Base64` | [](jsc:text_tools_library), [](jsc:data_library) |
| Coleções | `List, Map, Queue, Stack, Set` | [](jsc:sigma_list_map), [](jsc:more_collections_library) |
| O próprio computador | `Computer, Power, Thermal, Settings e outros` | [](jsc:computer_info), [](jsc:library_readings) |
| Outros programas, e threads | `Program, Process, Thread` | [](jsc:programs_and_processes), [](jsc:threads_and_locks) |
| A rede | `Network, Operations, Iql, Mainframe, RemoteComputer, Port, Http` | [](jsc:library_network) |
| Dispositivos e outros mods | `Redstone, Speaker, Bus, CraftInterface, Gateway e outros` | [](jsc:library_machine) |
| Janelas | `Window, Button, Table e outros` | [](jsc:library_windows) |
| Mensagens, voo e Teracoin | `EventLog, Channel, Navigation, Wallet, Miner` | [](jsc:library_reach) |

## Como trazer os nomes para um programa

1. No Sigma, escreva use standard; no topo do arquivo. No Sigma#, escreva uma linha using para cada namespace, como using System.IO.\*;.
2. No Sigma#, embaixo das linhas using, escreva namespace, depois um nome seu e um ponto e vírgula, como namespace MyProgram;.
3. Escreva o ponto de entrada do seu tipo de programa, como mostra a {{table}}.

A {{table}} mostra onde um programa começa:

Table: Onde um programa começa

| Tipo de programa | No Sigma | No Sigma# |
| --- | --- | --- |
| Um programa de console | `int main(void)` | `static void Main()` |
| Um programa residente | As funções on_init, on_tick e on_stop | Uma classe que implementa IScript, com OnInit, OnTick e OnDestroy. |

Se você não sabe qual dos dois quer, leia [](jsc:sigma_entry_points). E cada linguagem alcança os próprios nomes e tem o próprio compilador:

Table: As duas linguagens

| Linguagem | Nomes que alcança | Compilador | Arquivo-fonte |
| --- | --- | --- | --- |
| Sigma | Standard | `scc` | `.sg` |
| Sigma# | Todos os namespaces System e External | `sgsc` | `.sgs` |

Além do Standard, o Sigma tem uma biblioteca para cada mod que ele alcança, que você traz com use create;, use ae2;, use refined; e use cc;. E tem mais uma, para quem quer escrever o próprio sistema operacional: use kernel; ([](jsc:sigma_c_programs)). No Sigma#, esses mods ficam nos namespaces External.

## Versões

A versão é o nível da linguagem que uma compilação segue. São três, 1, 2 e 3, e a 3 é a mais nova. Se você não pedir nenhuma, vale a do compilador instalado, que é a mais nova, a não ser que o seu compilador seja antigo.

A biblioteca foi crescendo junto com as versões, então este capítulo diz quais nomes chegaram na versão 2 e quais chegaram na 3. Um nome sem nenhum aviso existe desde a versão 1. Se a compilação estiver presa a uma versão antiga, ela recusa um nome mais novo bem na linha em que ele está. Para escolher a versão de um projeto, veja [](jsc:sigma_projects).

## Nomes que o Sigma recusa

O Sigma recusa alguns nomes que o Sigma# tem, e o compilador já diz o que escrever no lugar.

Table: Nomes que o Sigma recusa

| Nome | O que usar no lugar |
| --- | --- |
| `List` | Um array, e uma contagem sua ao lado dele. |
| `Map` | Dois arrays, ou um só, em que você procura a chave. |
| `Thread` | Nada: essas máquinas rodam uma coisa de cada vez. |

Ele também recusa um membro que não tem. Nesse caso, o compilador lista os membros que o tipo tem no Sigma, em ordem alfabética, e aí é só escolher um deles.

Um membro que preenche uma variável sua se escreve com a palavra out, como em Convert.TryInt(text, out n). Só o Sigma# tem essa palavra, então nenhum membro que precise dela pode ser chamado no Sigma.

> [!DEFINE] Namespace
> Um grupo de tipos com um nome separado por pontos, como System.IO. Uma linha using traz ele para o programa, e aí você escreve os tipos dele só pelo nome.

> [!DEFINE] Biblioteca
> O conjunto de tipos, com os membros deles, que um programa pode chamar, como Console, File e Network.

> [!DEFINE] Membro
> Um método, valor ou evento que faz parte de um tipo.

> [!DEFINE] Versão
> O nível da linguagem que uma compilação segue: 1 é o primeiro, e 3 é o mais novo.

> [!DEFINE] Standard
> A parte da biblioteca que o Sigma alcança. Ela tem menos nomes do que o Sigma# tem.

## Se algo der errado

> [!PROBLEM] O compilador diz que um nome está em um namespace que você não trouxe, e pede uma linha using.
> Coloque no topo do arquivo a linha que ele indica: using System.IO.\*; para trazer tudo do namespace, ou using System.IO.Console; para um tipo só. Se o arquivo for em Sigma, esse tipo só existe no Sigma#.

> [!PROBLEM] O compilador diz que 'System.IO' nomeia um namespace.
> Escreva .\* depois do namespace, para trazer tudo que há nele.

> [!PROBLEM] O compilador diz que Sigma não tem a biblioteca 'System', e que tudo o que Sigma tem está em Standard.
> Escreva o tipo só pelo nome, como em Console.PrintLine("hi"), com use standard; no topo. Ou escreva o programa em Sigma#.

> [!PROBLEM] O compilador recusa List, Map ou Thread.
> Use o que a {{table:-1}} indica no lugar, ou escreva o programa em Sigma#, que tem os três. As threads têm uma página só delas ([](jsc:threads_and_locks)).

> [!PROBLEM] O compilador recusa um membro que o Sigma não tem.
> Use um dos membros que ele lista na própria mensagem.

> [!PROBLEM] O compilador diz que um nome precisa do Σ# 2, ou do Σ# 3, e que este projeto é de uma versão mais antiga.
> Coloque o projeto na versão mais nova, nas configurações dele, ou escreva o programa sem esse nome. Se o próprio compilador for antigo, atualize o pacote dele ([](jsc:sigma_installing)).

> [!SEE] jsc:sigma_first_program, jsc:sigma_reading_an_error
