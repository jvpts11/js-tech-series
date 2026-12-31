---
section: library_basics
order: 439
---
# Console: ler e escrever no terminal

O console é o que liga um programa ao terminal, que é a tela em que ele foi iniciado. Tudo que o programa escreve aparece ali, e tudo que ele lê é uma linha que alguém digitou ali. A maioria dos programas começa assim: faz uma pergunta e lê a resposta.

No Sigma#, o Console fica em System.IO. No Sigma, ele já vem com use standard;, mas lá quase todo mundo usa os nomes curtos: printf, puts e gets ([](jsc:standard_functions)).

```sgs Ingots.sgs
using System.IO.*;
using System.Utils.*;

namespace Garage;

class Ingots
{
    static void Main()
    {
        Console.Print("How many ingots? ");
        int n = Convert.ToInt(Console.ReadLine(), 0);
        if (n > 0)
        {
            Console.PrintLine("You asked for " + n);
        }
        else
        {
            Console.PrintLine("That is no number of ingots");
        }
    }
}
```

Este programa pergunta quantos lingotes você quer, espera uma linha e responde. Se você digitar 16, ele diz "You asked for 16". O que você digita fica logo depois da pergunta, na mesma linha, porque o Print deixou essa linha aberta.

As chamadas do console não custam nada. O Print não termina a linha, e o PrintLine termina. Os dois recebem texto, então, para mostrar um número, junte ele a um texto com +, como em "" + n. Já uma leitura espera até alguém digitar uma linha, e enquanto espera o programa fica parado, sem gastar nada.

A {{table}} mostra os membros do Console.

Table: Os membros do Console

| Membro | O que faz | Linguagem |
| --- | --- | --- |
| `Console.Print(text)` | Escreve o texto e deixa a linha aberta. | Sigma e Sigma# |
| `Console.Print(char)` | Escreve um caractere só. | Sigma e Sigma#, versão 2 |
| `Console.PrintLine(text)` | Escreve o texto e termina a linha. | Sigma e Sigma# |
| `Console.Clear()` | Apaga as linhas que o console guardou. | Sigma e Sigma# |
| `Console.ReadLine()` | Espera uma linha e devolve ela como texto. | Sigma e Sigma# |
| `Console.HasLine()` | Diz se já tem uma linha digitada esperando. Nunca espera. | Só Sigma# |
| `Console.Read()` | O próximo caractere, como número, contando a quebra de linha. | Sigma e Sigma#, versão 2 |
| `Console.Scan(out value)` | Lê um valor do tipo da variável. Devolve 1 se deu certo, e 0 se o que foi digitado não servia. | Só Sigma#, versão 2 |
| `Console.ReadInt()` | Lê a linha toda como um número inteiro. | Sigma e Sigma# |
| `Console.ReadLong()` | Lê a linha toda como um número inteiro long. | Só Sigma# |
| `Console.ReadDouble()` | Lê a linha toda como um número com casas decimais. | Só Sigma# |
| `Console.ReadBool()` | Lê a linha toda como verdadeiro ou falso. | Sigma e Sigma# |

ReadInt, ReadLong, ReadDouble e ReadBool param o programa quando a linha não é o que eles pedem. ReadLine e Scan nunca param.

O Scan lê para um int, um long, um double, uma string ou um char, e pula os espaços antes do valor, menos no char. Para uma string, ele pega uma palavra só. Depois de um Read ou de um Scan, o resto da linha fica esperando a próxima leitura. Mas, quando o Scan não acha um valor, ele joga a linha inteira fora, e a próxima leitura pega a próxima linha digitada. Nesse caso, uma variável string fica com o texto vazio.

O ReadBool aceita true, yes, y, on ou 1 como verdadeiro, e false, no, n, off ou 0 como falso. Maiúsculas e espaços em volta não importam, então Yes e OFF também servem.

O terminal guarda no máximo 16 linhas digitadas esperando a vez. O que o programa escreve também fica guardado: as últimas 200 linhas, com até 4.096 caracteres cada uma, e 64.000 caracteres no total. As mais antigas saem primeiro, e uma linha cortada termina com três pontos.

## Teclas, cores e a tela inteira

Um programa também pode ler uma tecla por vez, e escrever em qualquer lugar do terminal, na cor que quiser. É assim que se faz um jogo no prompt, ou um menu. Tudo isso precisa da versão 3 de uma das duas linguagens.

```sgs Walk.sgs
using System.IO.*;
using System.OS.*;

namespace Garage;

class Walk
{
    static void Main()
    {
        int x = 40;
        Console.CursorVisible = false;
        Console.ForegroundColor = ConsoleColor.Yellow;
        while (true)
        {
            Console.SetCursorPosition(x, 12);
            Console.Print("@");
            int key = Console.ReadKey();
            if (key == Keys.Escape) { return; }
            Console.SetCursorPosition(x, 12);
            Console.Print(" ");
            if (key == Keys.Left && x > 0) { x = x - 1; }
            if (key == Keys.Right && x < Console.WindowWidth - 1) { x = x + 1; }
        }
    }
}
```

Este programa anda com um @ pelo terminal, com as setas, até você apertar [[Esc]].

Table: As teclas, o cursor e as cores

| Membro | O que faz | Linguagem |
| --- | --- | --- |
| `Console.ReadKey()` | Espera uma tecla e devolve o número dela: o código da letra, ou um dos nomes de Keys. No Sigma, getch. | Sigma e Sigma# |
| `Console.HasKey()` | Diz se tem uma tecla esperando. Nunca espera. No Sigma, kbhit. | Sigma e Sigma# |
| `Console.KeyAvailable` | O mesmo que HasKey, sem os parênteses. | Só Sigma# |
| `Console.SetCursorPosition(column, row)` | Põe o cursor ali, contando do 0, no canto de cima à esquerda. | Só Sigma# |
| `Console.CursorLeft, Console.CursorTop` | A coluna e a linha em que o cursor está. | Só Sigma# |
| `Console.WindowWidth, Console.WindowHeight` | Quantas colunas e linhas existem: 80 e 25. | Só Sigma# |
| `Console.CursorVisible` | Se o cursor aparece. | Só Sigma# |
| `Console.ForegroundColor, Console.BackgroundColor` | A cor do que for escrito dali em diante, e a cor de trás: uma das de ConsoleColor, ou qualquer cor, como "#12AB34". | Só Sigma# |
| `Console.ResetColor()` | Volta para as cores com que o programa começou. | Sigma e Sigma# |
| `Console.GotoXY(column, row)` | Põe o cursor ali, contando do 1. No Sigma, gotoxy. | Sigma e Sigma# |
| `Console.TextColor(number), Console.TextBackground(number)` | As mesmas duas cores, pelos números antigos, de 0 a 15. No Sigma, textcolor e textbackground. | Sigma e Sigma# |

Os nomes das outras teclas estão em [](jsc:system_screen_library). A {{table}} mostra os nomes das cores, cada uma escura ao lado da clara.

Table: As dezesseis cores de um terminal

| Escura | Clara |
| --- | --- |
| `ConsoleColor.Black` | `ConsoleColor.DarkGray` |
| `ConsoleColor.DarkBlue` | `ConsoleColor.Blue` |
| `ConsoleColor.DarkGreen` | `ConsoleColor.Green` |
| `ConsoleColor.DarkCyan` | `ConsoleColor.Cyan` |
| `ConsoleColor.DarkRed` | `ConsoleColor.Red` |
| `ConsoleColor.DarkMagenta` | `ConsoleColor.Magenta` |
| `ConsoleColor.DarkYellow` | `ConsoleColor.Yellow` |
| `ConsoleColor.Gray` | `ConsoleColor.White` |

Na primeira vez que um programa move o cursor, escolhe uma cor ou esconde o cursor, o terminal inteiro passa a ser dele, até ele acabar. A tela começa com as últimas linhas que ele escreveu, e o que estiver nela no fim fica entre as linhas do terminal. O ReadLine também funciona ali. No máximo 32 teclas ficam esperando o programa, e [[Ctrl+C]] sempre para ele.

## Qual programa ouve você

Só recebe o que você digita o programa que está na frente do terminal, que é o programa de console que você iniciou ali. Um programa residente roda em segundo plano, então ele escreve no terminal mas não ouve nada, e uma leitura dentro dele espera para sempre ([](jsc:sigma_entry_points)). E um programa iniciado por outro programa não tem terminal nenhum: se ele pedir uma linha, o computador para ele, porque ninguém poderia responder.

> [!DEFINE] Terminal
> A tela em que um programa foi iniciado: o prompt da máquina ou uma janela.

> [!DEFINE] Em espera
> O estado de um programa que está esperando algo de fora dele. Enquanto espera, ele não gasta créditos.

## Se algo der errado

> [!PROBLEM] O programa para e diz que 'abc' não é um número.
> A linha digitada não era um número inteiro. Para o programa continuar mesmo assim, leia a linha com ReadLine e converta com Convert.ToInt(text, fallback), como o programa lá de cima faz.

> [!PROBLEM] O programa para e diz que o texto não é verdadeiro ou falso.
> O ReadBool só aceita true, yes, y, on ou 1 como verdadeiro, e false, no, n, off ou 0 como falso. Digite um desses.

> [!PROBLEM] O programa fica esperando e nada aparece.
> Ele está esperando uma linha. Digite uma no terminal em que ele está na frente. Um programa residente nunca vai receber nenhuma: passe o que ele precisa como argumento, na hora de iniciar, ou dê uma janela para ele.

> [!PROBLEM] O compilador diz que não é possível converter 'int' para 'string', em um PrintLine.
> O PrintLine recebe texto. Junte o valor a um texto, como em Console.PrintLine("" + n).

> [!PROBLEM] As linhas antigas sumiram.
> O console só guarda as últimas 200. Escreva menos, ou grave em um arquivo o que você quer guardar ([](jsc:files_and_file_handles)).

> [!PROBLEM] Uma linha termina com três pontos.
> Uma linha guarda até 4.096 caracteres. Divida um texto comprido em várias linhas.

> [!SEE] jsc:standard_functions, jsc:sigma_runtime_stops
