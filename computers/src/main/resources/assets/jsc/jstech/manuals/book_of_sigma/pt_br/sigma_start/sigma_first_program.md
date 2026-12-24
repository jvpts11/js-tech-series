---
section: sigma_start
order: 407
---
# Seu primeiro programa

Todo programa começa em um único lugar, e o compilador precisa saber onde ele fica. O programa mais simples de todos escreve uma linha e termina. Nesta página você vai escrever, compilar e rodar um desses: primeiro no Virtual Studio, e depois no prompt, que existe em qualquer computador.

Este é ele em Sigma#. O nome Hello aparece três vezes: no namespace, na classe e no texto que o programa escreve.

```sgs Hello.sgs
using System.IO.*;

namespace Hello;

class Hello {
    static void Main() {
        Console.PrintLine("Hello from Hello");
    }
}
```

Em Sigma, o mesmo programa fica assim. Como o Sigma é feito de funções, o programa é uma função chamada main, direto no arquivo. Quem escreve na tela é o printf, e a quebra de linha fica por sua conta: é aquela barra invertida seguida de n no fim do texto. Já a linha use standard; traz a biblioteca.

```sg Hello.sg
use standard;

int main(void) {
    printf("Hello from Hello\n");
    return 0;
}
```

Um programa precisa ter exatamente um ponto de partida. No Sigma#, ele é uma classe que implementa IScript, ou uma classe com um Main estático. Esse Main devolve void ou int, e não recebe nada ou recebe os argumentos em um array de strings. No Sigma, é uma função chamada main, ou então as funções on_init e on_tick, para um programa que fica rodando ([](jsc:sigma_entry_points)). E cada linha using, ou use no Sigma, traz uma biblioteca para o programa, para você poder escrever os nomes dela na forma curta.

> [!DEFINE] Main
> O método em que um programa de console começa.

> [!DEFINE] IScript
> A interface que um script implementa, com os métodos que o runtime chama nele: OnInit, OnTick e OnDestroy.

> [!DEFINE] using
> Uma linha no topo do arquivo-fonte que traz uma biblioteca para o programa.

Para o Main devolver um int ou receber os argumentos, o projeto precisa estar no Sigma# 2 ou mais novo. Cada projeto tem a sua própria versão ([](jsc:sigma_projects)).

## Rodando pela primeira vez no Virtual Studio

O Virtual Studio é a oficina da Midsoft para as duas linguagens. Ele roda no Frames XP ou mais novo, em um computador Legacy ou mais novo, e compila sem precisar de nenhum outro pacote instalado ([](jsc:virtual_studio)). O assistente de Novo Projeto dele já escreve o programa aí de cima para você.

1. No Virtual Studio, abra o assistente de Novo Projeto com [[Ctrl]]+[[Shift]]+[[N]].
2. Escolha o Aplicativo de Console em Sigma#, clique em Avançar e digite um nome, como Hello. Depois clique em Criar.
3. Aperte [[Ctrl]]+[[F5]] para compilar o projeto e rodar. Só [[F5]] roda ele no depurador, que escreve na aba Saída em vez do terminal ([](jsc:sigma_debugging)).
4. Leia a linha que o programa escreveu no terminal, embaixo do código.

O programa escreve Hello from Hello, e acaba assim que o Main retorna.

O assistente tem todo tipo de projeto, quase todos nas duas linguagens. Você escolhe o tipo e a linguagem, e depois dá um nome. A {{table}} mostra os quatro que valem conhecer primeiro. Os outros, como o aplicativo de área de trabalho, o serviço e o app de telefone, estão em [](jsc:sigma_projects).

Table: Os quatro tipos de projeto para conhecer primeiro

| Tipo | O que é |
| --- | --- |
| Aplicativo de Console | Um programa com um Main, que roda no terminal de onde foi iniciado, vai escrevendo enquanto roda e some quando termina. |
| Script | Um programa que fica rodando. Ele é preparado uma vez, chamado de novo e de novo enquanto roda, e avisado quando alguém para ele. |
| Biblioteca de Classes | Classes que outros projetos aproveitam. Ela não começa sozinha: é compilada junto com os projetos que usam ela. |
| Projeto Vazio | Um projeto sem nenhum arquivo, para começar do zero. |

O nome só pode ter letras, dígitos e sublinhado, não pode começar com dígito e não pode ser uma palavra da linguagem, como class. Isso porque ele vira o [namespace](jsc:sigma_namespaces_using), o nome da classe e o texto que o programa escreve.

O assistente grava o arquivo de projeto, que é NAME.sgsproj no Sigma# e NAME.sgproj no Sigma, e também o arquivo-fonte, NAME.sgs ou NAME.sg. Quando você compila, o programa vai para `bin\Debug\NAME.exe`, dentro da pasta do projeto, e roda pelo nome em qualquer computador que aceite ele, sem precisar do runtime.

> [!DEFINE] arquivo de projeto
> O arquivo de texto que fica na pasta do projeto, com o nome dele, a lista dos arquivos-fonte e as configurações.

## Rodando pela primeira vez no prompt

Sem o Virtual Studio, bastam um editor de texto e o compilador, em qualquer sistema.

1. Instale o compilador: o sgsc para o Sigma#, o scc para o Sigma ([](jsc:sigma_installing)).
2. Escreva um dos dois programas aí de cima em um arquivo de texto chamado hello.sgs, ou hello.sg se for o em Sigma. Digitando vim hello.sgs, o arquivo abre no vim ([](jsc:vim)).
3. Digite sgsc hello.sgs, ou scc hello.sg, para compilar. O hello.asm aparece ao lado do arquivo-fonte.
4. Digite o comando que a última linha mostrou, como sigma run hello.asm.

Cada passo tem uma página só dele: [](jsc:sigma_compile) e [](jsc:sigma_run).

## Se algo der errado

> [!PROBLEM] Aparece "um programa precisa de exatamente um ponto de partida", com quantos ele encontrou.
> Deixe só uma classe com um Main estático, ou só uma que implemente IScript, e tire as outras.

> [!PROBLEM] No Sigma, aparece "um programa começa em um main, ou em on_init e on_tick em um arquivo".
> Deixe só uma função main no programa, ou escreva on_init e on_tick em um dos arquivos dele.

> [!PROBLEM] A compilação mostra um erro com o nome de um arquivo e um lugar nele, como hello.sgs(3,5): é a linha 3, no quinto caractere.
> Leia o erro, corrija a linha indicada e compile de novo ([](jsc:sigma_errors)).

> [!PROBLEM] O assistente não aceita o nome do projeto.
> Escreva uma palavra só, com letras, dígitos e sublinhado, sem começar com dígito.

> [!SEE] jsc:sigma_compile, jsc:sigma_projects
