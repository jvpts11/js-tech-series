---
section: library_windows
order: 473
---
# Desenhos, imagens, gráficos, logs, itens e componentes

Alguns widgets servem para mostrar imagens, números e registros. O Canvas é uma área em que você desenha, o Image mostra uma imagem do disco, o Chart faz um gráfico com números, e o LogView lista linhas conforme elas chegam. Outros mostram coisas do próprio jogo: itens e as Operations da rede.

> [!DEFINE] Traço
> Um comando de desenho em um Canvas.

> [!DEFINE] Componente
> Uma parte que um mod acrescenta a uma janela, com o nome de um tipo. Ele guarda valores, e não funções.

A {{table}} mostra as imagens, os gráficos e os logs.

Table: As imagens, os gráficos e os logs

| Widget | Cria | Membros |
| --- | --- | --- |
| `Canvas` | `Canvas.new(), Canvas.new(width, height)` | `Canvas.Clear(colour), Canvas.FillRect, Canvas.DrawLine, Canvas.DrawText, Canvas.SetPixel, Canvas.Present, Canvas.Monospaced, Canvas.ClickX, Canvas.ClickY, Canvas.OnClick` |
| `TextGrid` | `TextGrid.new(columns, rows)` | `TextGrid.Put, TextGrid.Fill, TextGrid.Clear(colour), TextGrid.Scroll(rows), TextGrid.Present, TextGrid.Columns, TextGrid.Rows, TextGrid.ClickX, TextGrid.ClickY, TextGrid.OnClick` |
| `Image` | `Image.new(), Image.new(path)` | `Image.Path` |
| `Chart` | `Chart.new(), Chart.new(least, most)` | `Chart.Text, Chart.Least, Chart.Most, Chart.Add(number), Chart.Clear, Chart.Count` |
| `LogView` | `LogView.new()` | `LogView.Add(text), LogView.Clear, LogView.Count, LogView.Monospaced` |

O Image mostra uma imagem .pix, como as que o Paint salva, do disco da própria máquina. O Chart traça uma linha pelos números que você coloca, com o mais novo à direita, entre Least e Most, que são 0 e 100 se você não mudar. Ele guarda 120 pontos, e quando enche o mais antigo sai. O LogView mostra as linhas uma embaixo da outra, com a mais nova no fim, e destaca as que começam com WARN ou ERROR. Ele guarda 256 linhas, e a mais antiga sai primeiro. Image, Chart, LogView e os widgets mais abaixo são da versão 2.

## Desenhando em um Canvas

O que você desenha continua no Canvas até você limpar, então desenhe uma vez, e de novo só quando alguma coisa mudar. Os lugares são contados em pixels a partir do canto de cima, à esquerda, e a {{table}} mostra as chamadas que desenham.

Table: As chamadas que desenham

| Chamada | O que desenha |
| --- | --- |
| `Canvas.Clear(colour)` | Tira todos os traços, e pinta o Canvas inteiro com a cor. |
| `Canvas.FillRect(x, y, width, height, colour)` | Um retângulo cheio. |
| `Canvas.DrawLine(x, y, toX, toY, colour)` | Uma linha de um lugar até outro. |
| `Canvas.DrawText(text, x, y, colour)` | Um texto que começa naquele lugar. |
| `Canvas.SetPixel(x, y, colour)` | Um pixel. |

Uma cor é um número de 0 a 15:

Table: As cores de um Canvas

| Número | Cor | Número | Cor |
| --- | --- | --- | --- |
| `0` | Branco | `8` | Cinza-claro |
| `1` | Laranja | `9` | Ciano |
| `2` | Magenta | `10` | Roxo |
| `3` | Azul-claro | `11` | Azul |
| `4` | Amarelo | `12` | Marrom |
| `5` | Verde-limão | `13` | Verde |
| `6` | Rosa | `14` | Vermelho |
| `7` | Cinza-escuro | `15` | Preto |

Quando o jogador clica no Canvas, o Canvas.OnClick roda, e o Canvas.ClickX e o Canvas.ClickY dizem onde foi. Este programa põe um quadradinho vermelho em cada clique:

```sgs Dots.sgs
using System.*;
using System.UI.*;

namespace Drawing;

class Dots : IScript {
    Canvas paper = new Canvas(200, 120);

    public void OnInit() {
        paper.Clear(0);
        paper.DrawText("Click me", 4, 4, 15);
        paper.OnClick += Dot;
        Window window = new Window("Dots", 220, 150);
        window.Content = paper;
        window.Show();
    }

    void Dot() {
        paper.FillRect(paper.ClickX - 2, paper.ClickY - 2, 5, 5, 14);
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

## Mostrando só desenhos inteiros

Um programa que desenha bastante leva mais de um tick para isso, e o jogador veria o desenho pela metade. Na versão 3, chame Canvas.Present() quando o desenho estiver inteiro. Depois da primeira vez que você chama, a janela continua mostrando o último desenho inteiro enquanto você faz o próximo, por até cinco segundos.

> [!NOTE]
> Ponha true em Canvas.Monospaced para desenhar textos com letras da mesma largura, como as de um terminal, e as colunas ficarem alinhadas. Label, TextArea e LogView têm o mesmo membro.

## Uma folha de letras

Um TextGrid é uma folha de letras da mesma largura, cada uma com a sua cor e com uma cor atrás dela: serve para um mapa, uma tabela, um jogo desenhado com letras. Ele vai até 106 colunas por 35 linhas, e custa bem menos do que um Canvas cheio de DrawText, porque só as linhas que você muda vão para a tela. Ele é da versão 3.

Table: As chamadas de um TextGrid

| Chamada | O que faz |
| --- | --- |
| `TextGrid.Put(column, row, text, colour)` | Escreve o texto a partir daquele lugar, e não mexe na cor de trás. |
| `TextGrid.Put(column, row, text, colour, behind)` | O mesmo, com a cor que vai atrás das letras. |
| `TextGrid.Fill(column, row, width, height, colour)` | Esvazia um bloco de lugares e pinta ele com uma cor. |
| `TextGrid.Clear(colour)` | Esvazia a folha inteira e pinta ela com uma cor. |
| `TextGrid.Scroll(rows)` | Sobe todas as linhas esse tanto. As novas, embaixo, ficam vazias. |
| `TextGrid.Present()` | Dali em diante, mostra só folhas inteiras, como o de um Canvas. |
| `TextGrid.ClickX, TextGrid.ClickY` | A coluna e a linha do último clique, para o OnClick. |

As colunas e as linhas são contadas do 0, no canto de cima à esquerda, e as cores são as de um Canvas. O que cai fora da folha não é desenhado.

```sgs Sheet.sgs
using System.*;
using System.UI.*;

namespace Drawing;

class Sheet : IScript {
    TextGrid sheet;
    int ticks = 0;

    public void OnInit() {
        sheet = new TextGrid(30, 8);
        sheet.Clear(15);
        sheet.Put(1, 1, "Bars in the store", 4);
        Window window = new Window("Sheet", 220, 110);
        window.Content = sheet;
        window.Show();
    }

    public void OnTick() {
        ticks = ticks + 1;
        if (ticks % 20 == 0) {
            sheet.Fill(1, 3, ticks / 20 % 28, 1, 13);
        }
    }

    public void OnDestroy() { }
}
```

Este desenha uma barra verde que cresce um lugar por segundo.

## Itens, Operations e componentes

A {{table}} mostra os itens e os componentes.

Table: Os itens e os componentes

| Widget | Cria | Membros |
| --- | --- | --- |
| `ItemSlot` | `ItemSlot.new(), ItemSlot.new(item), ItemSlot.new(item, amount)` | `ItemSlot.Item, ItemSlot.Amount, ItemSlot.OnClick` |
| `ItemPicker` | `ItemPicker.new()` | `ItemPicker.Add(item), ItemPicker.Clear, ItemPicker.Count, ItemPicker.Selected, ItemPicker.Picked, ItemPicker.OnSelect` |
| `OperationView` | `OperationView.new()` | `OperationView.Show(OperationInfo), OperationView.Text, OperationView.State, OperationView.Done, OperationView.Total, OperationView.Computer` |
| `GenericComponent` | `GenericComponent.new(kind)` | `GenericComponent.Kind, GenericComponent.Data, GenericComponent.OnAction` |

O ItemSlot mostra um item como o próprio jogo mostra, pelo id dele, como minecraft:iron_ingot. O ItemPicker mostra uma grade com os itens que você colocar, com uma linha de busca em cima, e o ItemPicker.Picked é o id do que o jogador escolheu. O OperationView mostra como está uma Operation: o texto, o estado, quanto já foi, o total e o computador. Entregue para ele o que o Operations.Get devolve ([](jsc:operations_library)), e entregue de novo quando quiser atualizar.

O GenericComponent é um tipo que um mod acrescenta, e você cria ele pelo id, como em new GenericComponent("somemod:dial"). É o mod que desenha, e que diz que valor ele aceita. O Data é uma cópia do valor que você entrega, e o OnAction traz um ComponentAction, com o ComponentAction.Name e o ComponentAction.Value. O valor de um componente pesa no máximo 32 kilobytes (KB), tem no máximo 16 níveis de profundidade e no máximo 4.096 partes. Em um jogo sem esse mod, aparece no lugar dele um aviso com o nome do tipo.

## Se algo der errado

> [!PROBLEM] O programa para e diz que um canvas contém no máximo 4096 traços.
> Tudo o que você desenhou desde o último Clear ainda está lá. Limpe o Canvas antes de desenhar a imagem inteira de novo.

> [!PROBLEM] O programa para e diz que não existe Canvas, ou outro destes widgets, numa tela de letras.
> O computador não tem área de trabalho, e desenha as janelas com texto. Rode o programa em um que tenha ([](jsc:windows_and_layout)).

> [!PROBLEM] Um Image não mostra nada.
> Confira o caminho: a imagem precisa ser um arquivo .pix na máquina em que o programa roda.

> [!PROBLEM] O programa para e diz que um componente guarda valores, não manipuladores.
> Entregue um valor para o componente, e receba as ações dele pelo OnAction.

> [!PROBLEM] O programa para e diz que o valor do componente pesa demais.
> Fique abaixo de 32 kilobytes (KB), ou divida o valor em vários componentes.

> [!PROBLEM] O programa para e diz que um valor que contém a si mesmo não pode ser entregue a um componente.
> Monte um valor que não tenha ele mesmo dentro.

> [!PROBLEM] O programa para e diz que este servidor mantém desligados os componentes que alcançam fora do jogo.
> Esse tipo mostra alguma coisa de fora do jogo, como um endereço da web. Quem cuida do servidor liga eles em outside_components, dentro de [programs], no jscomputers-server.toml, e cada jogador liga também nas configurações do próprio jogo.

> [!SEE] jsc:monitors, jsc:operations_catalogue
