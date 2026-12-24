---
section: sigma_start
order: 405
---
# Duas linguagens, uma família

Sigma e Sigma# são as duas linguagens de programação dos computadores daqui. Você escreve um programa em uma delas quando quer que o computador faça algo que nenhum programa pronto faz: vigiar a rede, contar o que tem guardado nela, ou mandar craftar mais quando um item estiver acabando.

As duas são da mesma família: dividem uma biblioteca e um runtime, e o que sai delas roda nas mesmas máquinas. O que muda é o jeito de escrever. O Sigma é feito de funções: elas ficam direto no arquivo, junto com structs e ponteiros, e o texto mora em arrays de caracteres. Já o Sigma# é feito de classes e objetos, tem um tipo próprio para texto e usa a biblioteca inteira.

> [!DEFINE] Sigma
> A menor das duas linguagens de programação, feita de funções e structs. O arquivo-fonte termina em .sg, e o compilador é o scc.

> [!DEFINE] Sigma#
> A linguagem de programação completa, feita de classes e objetos. O arquivo-fonte termina em .sgs, e o compilador é o sgsc.

Table: As duas linguagens

| Linguagem | Compilador | Final do arquivo-fonte |
| --- | --- | --- |
| Sigma | `scc` | `.sg` |
| Sigma# | `sgsc` | `.sgs` |

Na tela você vai ver os nomes escritos como Σ e Σ#. Essa letra é um sigma maiúsculo, e a linguagem é a mesma.

Cada compilador só compila a própria linguagem: o scc recusa um arquivo .sgs, o sgsc recusa um .sg, e cada um avisa qual é o compilador certo. O Sigma tem o básico: função, struct, array, ponteiro, loop e chamada. O Sigma# traz as classes e tudo que vem com elas, como threads, coleções, interfaces e genéricos. Para ver do que é feito um programa em Sigma, leia [](jsc:sigma_c_programs).

E qual das duas escolher? Quem decide primeiro é o seu computador. Em um Vintage só cabe o compilador do Sigma, então nele não tem escolha. De um Legacy em diante cabe tudo, e aí vale ir de Sigma#, que dá acesso à biblioteca completa. Programas com janela própria, sites e apps de celular também são só no Sigma#.

Um compilador transforma o arquivo-fonte em uma listagem: um texto em assembly, em um arquivo que termina em .asm, e é isso que o computador roda de verdade. Toda listagem é feita para um conjunto de instruções.

> [!DEFINE] compilador
> Um programa que transforma o arquivo-fonte em uma listagem. Se o arquivo tiver algum erro, ele mostra os erros e não grava nada.

> [!DEFINE] listagem
> O texto em assembly que o compilador grava, em um arquivo que termina em .asm.

> [!DEFINE] arquivo-fonte
> Um arquivo de texto com um programa em Sigma ou Sigma#, do jeito que você escreveu, antes de compilar.

> [!DEFINE] projeto
> Uma pasta que guarda os arquivos-fonte de um programa e as configurações usadas para compilar ele.

O runtime é um pacote separado. Com ele instalado, o computador ganha o comando sigma, que roda uma listagem, dá mais memória para ela, mostra o que está rodando e para o que você quiser ([](jsc:sigma_installing)). Só que ele não é obrigatório: sem o runtime, o computador ainda roda uma listagem pelo nome dela. É assim que um Vintage faz, porque o runtime não cabe nele ([](jsc:sigma_run)).

> [!DEFINE] runtime
> O pacote que dá ao computador o comando sigma, usado para rodar listagens, ver as que estão rodando e parar elas.

Todo computador entende um conjunto de instruções (ISA), que são as operações básicas que o processador dele conhece. Uma listagem é feita para um conjunto, e só roda em um processador que conheça esse conjunto. A maioria dos computadores é da linha x86, que tem quatro: IA-16, x86, x86-64 e x86-64 APX. Os da Quince e alguns outros têm linhas próprias, e todas elas estão na página dos processadores ([](jsc:processors)).

> [!DEFINE] Conjunto de instruções (ISA)
> As operações básicas que um processador conhece. Uma listagem é feita para um conjunto, e só roda em um processador que conheça esse conjunto.

A {{table}} mostra os conjuntos de instruções da linha x86.

Table: Os conjuntos de instruções da linha x86

| Nome | Largura | Roda listagens feitas para |
| --- | --- | --- |
| `IA-16` | 16 bits | Só IA-16 |
| `x86` | 32 bits | x86 e IA-16 |
| `x86-64` | 64 bits | x86-64, x86 e IA-16 |
| `x86-64 APX` | 64 bits | x86-64 APX, x86-64, x86 e IA-16 |

Repare que um programa feito para o conjunto mais antigo continua funcionando em todos os mais novos da mesma linha. Por isso uma listagem IA-16 roda em qualquer computador da linha x86, enquanto uma x86-64 só roda nos de 64 bits.

Todo computador também tem uma era, que é a geração do hardware dele: Vintage, Legacy, Transition, Standard, Advanced, Exa ou Singularity. É a era que define o conjunto de instruções do computador e quais programas dá para instalar nele. Veja os detalhes em [](jsc:eras).

> [!DEFINE] era
> A geração de hardware de um computador. É ela que define o conjunto de instruções e quais programas dá para instalar.

Table: O conjunto de instruções de cada era

| Era | Conjunto de instruções |
| --- | --- |
| Vintage | `IA-16` |
| Legacy | `x86` |
| Transition, Standard e Advanced | `x86-64` |
| Exa e Singularity | `x86-64 APX` |

Se você não escolher um conjunto de instruções, o programa é compilado para o mais antigo em que a linguagem roda: IA-16 no Sigma, x86 no Sigma#. Na prática, um programa em Sigma# compilado assim roda de um Legacy para cima, e nunca em um Vintage.

A biblioteca do Sigma é menor que a do Sigma#, e quem traz ela para o programa é a linha `use standard;`. Quase tudo ali são funções de nome curto, como printf, strcpy e calloc; o resto são tipos, como Console e File. O capítulo [](jsc:sigma_library) mostra o que cada coisa faz.

Table: A mesma coisa nas duas linguagens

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

Quer começar? Primeiro instale o compilador da linguagem que você escolheu ([](jsc:sigma_installing)), e depois escreva o seu primeiro programa ([](jsc:sigma_first_program)).

## Se algo der errado

> [!PROBLEM] O scc diz "isto é o Σ antigo, escrito com classes: renomeie o arquivo para .sgs e compile-o com o sgsc, como Σ#".
> O arquivo foi escrito no Sigma de antigamente, com namespaces e classes. Hoje isso é Sigma#: troque o final do nome dele para .sgs e compile com o sgsc.

> [!PROBLEM] O compilador diz que o arquivo é da outra linguagem, e fala qual compilador usar.
> Cada arquivo vai no seu compilador: .sg no scc, .sgs no sgsc.

> [!PROBLEM] A compilação para com "IA-16 só executa Σ; escreva-o em Σ, em um projeto Σ".
> Escreva o programa em Sigma, em um projeto Sigma. Ou então mude a Plataforma de destino do projeto para x86 ou x86-64.

> [!PROBLEM] Uma listagem é recusada com "compilado para x86; esta máquina é IA-16".
> O computador é um Vintage, e ele só roda listagens IA-16. Escreva o programa em Sigma e compile com o scc, que já compila para IA-16, ou rode a listagem em um computador Legacy ou mais novo.

> [!SEE] jsc:sigma_language
