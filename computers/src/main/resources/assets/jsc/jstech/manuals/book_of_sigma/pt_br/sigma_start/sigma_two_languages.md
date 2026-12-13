---
section: sigma_start
order: 405
---
# Duas linguagens, uma família

Sigma e Sigma# são as duas linguagens de programação dos computadores daqui. Elas formam uma só família: compartilham uma biblioteca e um runtime, e as suas listagens rodam nas mesmas máquinas. Mas são escritas de dois jeitos. O Sigma é escrito em funções: funções no topo do arquivo, structs, ponteiros e texto guardado em arrays de caracteres. O Sigma# é escrito em classes: classes, objetos, um tipo próprio para texto e a biblioteca inteira.

> [!DEFINE] Sigma
> A menor das duas linguagens de programação, escrita em funções e structs. Seus arquivos-fonte terminam em .sg, e seu compilador é scc.

> [!DEFINE] Sigma#
> A linguagem de programação completa, escrita em classes e objetos. Seus arquivos-fonte terminam em .sgs, e seu compilador é sgsc.

Table: As duas linguagens

| Linguagem | Compilador | Terminação do arquivo-fonte |
| --- | --- | --- |
| Sigma | `scc` | `.sg` |
| Sigma# | `sgsc` | `.sgs` |

Cada compilador compila a sua própria linguagem e nada mais: o scc recusa um arquivo .sgs, o sgsc recusa um arquivo .sg, e cada um diz qual compilador compila o arquivo. O Sigma mantém função, struct, array, ponteiro, laço e chamada. O Sigma# acrescenta as classes e o que vem com elas, como threads, coleções, interfaces e genéricos. A página [](jsc:sigma_c_programs) mostra do que é feito um programa em Sigma.

Qual delas escolher? Primeiro, o seu computador decide. Um computador Vintage só comporta o compilador Sigma, então o Sigma é a sua única linguagem. Um computador Legacy ou superior comporta toda a cadeia de ferramentas, e aí o Sigma# lhe dá a biblioteca completa.

Um compilador transforma um arquivo-fonte em uma listagem: o texto em assembly que um computador executa, em um arquivo que termina em .asm. Cada listagem é feita para um conjunto de instruções.

> [!DEFINE] compilador
> Um programa que transforma o texto de um arquivo-fonte em uma listagem. Quando o arquivo-fonte tem um erro, ele mostra os erros e não grava nada.

> [!DEFINE] listagem
> O texto em assembly que um compilador grava, em um arquivo que termina em .asm.

> [!DEFINE] arquivo-fonte
> Um arquivo de texto que contém um programa em Sigma ou Sigma#, escrito antes de ser compilado.

> [!DEFINE] projeto
> Uma pasta que guarda os arquivos-fonte de um programa e as configurações da sua compilação.

O runtime executa as listagens. Ele é um pacote próprio, e, depois de instalado, dá ao computador o comando sigma ([](jsc:sigma_installing)).

> [!DEFINE] runtime
> O programa que executa listagens em um computador, e que dá ao computador o comando sigma.

Cada computador executa um conjunto de instruções (ISA): as operações básicas que o seu processador conhece. Uma listagem é feita para um conjunto, e um computador só a executa se o seu processador conhecer esse conjunto. Este mod tem três: IA-16, x86 e x86-64.

> [!DEFINE] Conjunto de instruções (ISA)
> As operações básicas que um processador conhece. Uma listagem é feita para um conjunto, e um computador só a executa se o seu processador conhecer esse conjunto.

A {{table}} mostra os três conjuntos de instruções.

Table: Os três conjuntos de instruções

| Nome | Largura | Executa listagens compiladas para |
| --- | --- | --- |
| `IA-16` | 16 bits | Somente IA-16 |
| `x86` | 32 bits | x86 e IA-16 |
| `x86-64` | 64 bits | x86-64, x86 e IA-16 |

Um programa feito para o conjunto de instruções mais antigo continua funcionando em todos os mais novos. Por isso as listagens IA-16 rodam em qualquer lugar, e as listagens x86-64 rodam só em máquinas x86-64.

Todo computador também tem uma era, a sua geração de hardware: Vintage, Legacy, Transition, Standard, Advanced, Exa ou Singularity. A era define qual conjunto de instruções o computador tem e quais softwares ele pode instalar. As eras são explicadas em [](jsc:eras).

> [!DEFINE] era
> A geração de hardware de um computador. A era define o seu conjunto de instruções e quais softwares ele pode instalar.

Table: O conjunto de instruções de cada era

| Era | Conjunto de instruções |
| --- | --- |
| Vintage | `IA-16` |
| Legacy | `x86` |
| Transition, Standard, Advanced, Exa e Singularity | `x86-64` |

Quando você não escolhe um conjunto de instruções, a compilação usa o mais antigo em que a linguagem roda: IA-16 para o Sigma, e x86 para o Sigma#. Assim, um programa Sigma# compilado por padrão roda de um computador Legacy para cima, e nunca em um Vintage.

O Sigma tem uma biblioteca menor que a do Sigma#, trazida com `use standard;`. Quase toda ela são funções de nomes curtos, como printf, strcpy e calloc, e o resto são os tipos da própria biblioteca, como Console e File. O capítulo [](jsc:sigma_library) lista o que cada uma faz.

Table: As mesmas coisas nas duas linguagens

| Em Sigma | Em Sigma# |
| --- | --- |
| `use standard;` | `using System.IO.*;` |
| `int main(void) { ... }` | `class Tool { static void Main() { ... } }` |
| `void on_tick(void) { ... }` | `class Tool : IScript { public void OnTick() { ... } }` |
| `struct stock { char name[32]; int amount; };` | `class Stock { public string Name; public int Amount; }` |
| `char name[32]; strcpy(name, "iron");` | `string name = "iron";` |
| `struct stock *list = calloc(64, sizeof(struct stock));` | `List<Stock> list = new List<Stock>();` |
| `typedef int (*counter)(int n);` | `delegate int Counter(int n);` |
| `return -1;` e `last_error()` | `throw new Exception("why");` |

## Se algo der errado

> [!PROBLEM] O scc diz "isto é o Σ antigo, escrito com classes: renomeie o arquivo para .sgs e compile-o com o sgsc, como Σ#".
> O arquivo foi escrito no Sigma de antes, com namespaces e classes. Isso agora é Sigma#: renomeie o arquivo para terminar em .sgs e compile-o com o sgsc.

> [!PROBLEM] O compilador diz que um arquivo é da outra linguagem, e diz qual compilador o compila.
> Compile cada arquivo com o seu compilador: um arquivo .sg com o scc, e um arquivo .sgs com o sgsc.

> [!PROBLEM] A compilação para com a mensagem "IA-16 roda apenas Σ; escreva em Σ, em um projeto Σ".
> Escreva o programa em Sigma, em um projeto Sigma. Ou defina o alvo da plataforma como x86 ou x86-64.

> [!PROBLEM] Uma listagem é recusada: "compilado para x86; esta máquina é IA-16".
> O computador é um Vintage, que executa apenas listagens IA-16. Compile com scc, que compila para IA-16, ou execute a listagem em um computador Legacy ou superior.

> [!SEE] jsc:sigma_language
