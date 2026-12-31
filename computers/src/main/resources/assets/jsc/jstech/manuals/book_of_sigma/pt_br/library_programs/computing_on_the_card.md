---
section: library_programs
order: 445
---
# Calculando na placa de vídeo

Uma placa de vídeo faz a mesma conta pequena para milhares de casas ao mesmo tempo. Quando o seu programa tem um trabalho desse tipo, como a cor de cada ponto de uma imagem ou a altura de cada lugar de um mapa, ele pode passar isso para a placa, e o processador fica livre para o resto.

O trabalho vai como um método que recebe o número de uma casa e faz a conta dela. A placa chama esse método para cada número, de 0 até o último.

```sgs Hills.sgs
using System.IO.*;
using System.Threading.*;

namespace Garage;

class Hills
{
    static int[] heights = new int[10000];

    static void Raise(int cell)
    {
        heights[cell] = cell * 2;
    }

    static void Main()
    {
        if (Gpu.Available)
        {
            Console.PrintLine("On the " + Gpu.Name);
            Gpu.Run(heights.Length, Raise);
        }
        else
        {
            for (int cell = 0; cell < heights.Length; cell++)
            {
                Raise(cell);
            }
        }
        Console.PrintLine("" + heights[10]);
    }
}
```

O programa mostra "20" em qualquer computador, porque cada altura é o dobro do número da casa. Com uma placa que calcula, ele mostra antes o nome da placa e acaba mais cedo.

A {{table}} mostra os membros de Gpu, que fica em System.Threading e só existe no Sigma#, da versão 3 em diante.

Table: Os membros de Gpu

| Membro | O que faz |
| --- | --- |
| `Gpu.Available` | Sim, quando este computador tem uma placa que calcula. |
| `Gpu.Name` | O nome da placa. |
| `Gpu.Api` | Com o que a placa calcula, como CUDA. |
| `Gpu.Cores` | Quantos núcleos a placa tem. |
| `Gpu.Run(cells, method)` | Roda o método uma vez para cada casa, e espera todas acabarem. |
| `Gpu.Start(cells, method)` | Faz o mesmo ao lado do seu programa, e devolve uma Thread para você esperar com Join. |

Pergunte antes ao Gpu.Available, e guarde um laço para os computadores sem placa, como o programa acima faz. As placas que calculam começam na era Transition ([](jsc:graphics_cards)).

## O que pode rodar lá

A placa calcula, e mais nada. O método pode ler e escrever os campos, os arrays e os objetos do seu programa, usar o Math e chamar outros métodos seus. Ele não pode escrever na tela, abrir um arquivo, perguntar à rede nem desenhar numa janela: faça isso antes ou depois.

Cada casa vale por si. A placa pega as casas em qualquer ordem, então uma não pode precisar do que a outra calculou na mesma rodada.

> [!TIP] Passe muitas casas de uma vez
> Colocar trabalho na placa custa mais ou menos o mesmo que iniciar uma thread. Para cem casas, um laço dá na mesma.

Isso combina com uma imagem que muda muitas vezes por segundo: calcule os pontos com Gpu.Run, desenhe num Canvas e mostre com Present ([](jsc:widgets_pictures_and_data)).

## Se algo der errado

> [!PROBLEM] O programa para com "esta máquina não tem uma placa de vídeo que calcule (veja Gpu.Available antes)".
> O computador não tem placa de vídeo, ou tem uma de antes da era Transition. Pergunte ao Gpu.Available, e use um laço quando ele disser que não.

> [!PROBLEM] O programa para com "uma placa de vídeo só calcula", e o nome de uma chamada.
> O método que você passou, ou um que ele chama, faz alguma coisa além da conta. Tire essa chamada dali, e faça ela depois do Gpu.Run.

> [!PROBLEM] Os números saem errados, e de um jeito diferente a cada vez.
> Uma casa lê o que outra escreveu na mesma rodada. Leia de um array e escreva em outro.

> [!SEE] jsc:threads_and_locks, jsc:credits_per_tick, jsc:graphics_cards
