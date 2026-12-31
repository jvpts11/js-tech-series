---
section: library_windows
order: 470
---
# Janelas, linhas e colunas

Uma janela é uma caixa na área de trabalho, com um título e um widget dentro. O programa cria uma Window, coloca um widget nela e mostra. Quem desenha é o sistema do próprio computador, então o mesmo programa fica com cara de Frames no Frames, e de Linux no Linux. As janelas abertas aparecem na barra de tarefas. As telas em que elas aparecem estão em [](jsc:monitors) e [](jsc:desktops).

Janelas e widgets ficam em System.UI: escreva using System.UI.\*; no topo do arquivo. Só existem no Sigma#.

> [!DEFINE] Widget
> Uma parte de uma janela, como um botão, um texto ou uma lista.

> [!DEFINE] Peso
> A regra que uma linha ou coluna usa para dividir entre os widgets o espaço que sobra.

Este programa abre uma janela com um texto e um botão, e conta os cliques:

```sgs Counter.sgs
using System.*;
using System.UI.*;

namespace Counting;

class Counter : IScript {
    Window window;
    Label said;
    int clicks = 0;

    public void OnInit() {
        said = new Label("Not pressed yet");
        Button press = new Button("Press me");
        press.OnClick += Pressed;
        Row row = new Row();
        row.Add(said, 1);
        row.Add(press);
        window = new Window("Counter", 240, 100);
        window.Content = row;
        window.Show();
    }

    void Pressed() {
        clicks = clicks + 1;
        said.Text = "Pressed " + clicks + " times";
    }

    public void OnTick() { }

    public void OnDestroy() {
        window.Close();
    }
}
```

Ele é um script, ou seja, uma classe que implementa IScript, porque uma janela só responde a um clique se o programa dela estiver rodando ([](jsc:sigma_entry_points)). Um programa com Main acaba quando o Main retorna, e as janelas vão embora junto. Já um script continua até o jogador fechar a última janela dele, ou até você parar ele.

A {{table}} mostra os membros da Window.

Table: Os membros da Window

| Membro | O que faz |
| --- | --- |
| `Window.new(title, width, height)` | Cria uma janela com esse título e esse tamanho. Você escreve new Window("Counter", 240, 100). |
| `Window.Title` | O título da janela. |
| `Window.Content` | O widget que fica dentro da janela. |
| `Window.Open` | True enquanto a janela está aberta. |
| `Window.Show()` | Mostra a janela na área de trabalho e na barra de tarefas. |
| `Window.Close()` | Fecha a janela. |
| `Window.Add(widget, x, y, width, height)` | Coloca um widget em um lugar exato da janela. |
| `Window.OnClose` | O evento que roda quando a janela fecha. |
| `Window.RoomWidth, Window.RoomHeight` | Quanto espaço existe dentro da janela, do jeito que ela está agora. Versão 3. |
| `Window.OnResize` | O evento que roda quando o jogador muda o tamanho da janela. Versão 3. |
| `Window.OnKey(method)` | Roda o método a cada tecla apertada na janela, com o número dela. Versão 3. |
| `Window.IsDown(key)` | Diz se aquela tecla está apertada agora. Versão 3. |

Um evento chama um método seu quando alguma coisa acontece. Você liga o método a ele com +=, como em press.OnClick += Pressed; ([](jsc:sigma_delegates_events)).

## As teclas em uma janela

O OnKey entrega ao seu método o número de cada tecla: o código da letra, ou um dos nomes de Keys, como Keys.Left ([](jsc:system_screen_library)). O método vai entre parênteses, e não com +=.

```listing
window.OnKey(Pressed);

void Pressed(int key) {
    if (key == Keys.Left) { x = x - 1; }
}
```

Em um jogo, em que uma tecla segurada tem de continuar valendo, pergunte a cada tick com Window.IsDown. Uma caixa de texto que está com o teclado fica com as teclas para ela. O [[Esc]] e as teclas apertadas junto com [[Ctrl]] ou [[Alt]] são da área de trabalho, e nunca chegam ao programa.

## A janela e o espaço dela

A tela pode ter menos espaço do que você pediu: uma área de trabalho tem uns 512 por 280 no tamanho normal, e o jogador pode diminuir a janela. Uma janela mais alta que a área de trabalho abre com a altura que der, e rola. Se o programa preferir caber, ele lê Window.RoomWidth e Window.RoomHeight, e lê de novo no OnResize.

Quando um erro para o programa, a janela dele continua aberta e avisa, com o erro, nas palavras do sistema do computador. O botão dela fecha a janela.

## Linhas e colunas

Uma janela só tem um widget dentro. Por isso, para mostrar mais de um, coloque todos em uma linha ou em uma coluna, e entregue ela para a janela. Uma linha põe os widgets lado a lado, e uma coluna põe um embaixo do outro. E elas podem ter outras linhas e colunas dentro: é assim que se monta uma janela inteira.

A {{table}} mostra os membros de Row, a linha, e de Column, a coluna.

Table: Os membros de Row e Column

| Membro | O que faz |
| --- | --- |
| `Row.new()` | Cria uma linha vazia. Column.new() cria uma coluna vazia. |
| `Row.Add(widget)` | Coloca um widget no tamanho natural dele. |
| `Row.Add(widget, weight)` | Coloca um widget que divide o espaço que sobra, conforme o peso dele (1 ou mais). |
| `Row.Spacing` | O espaço entre os widgets, 4 se você não mudar. |
| `Row.Clear()` | Tira todos os widgets da linha. |
| `Column.Add` | O mesmo que Row.Add, em uma coluna. |
| `Column.Spacing` | O mesmo que Row.Spacing, em uma coluna. |
| `Column.Clear()` | Tira todos os widgets da coluna. |

No programa aí de cima, o texto tem peso 1 e o botão não tem peso. Então o botão fica no tamanho dele, e o texto ocupa o resto da linha.

MessageBox.Show(title, text) abre uma janela pronta, feita pela máquina, com um título e uma linha de texto.

## Os widgets em geral

Todo widget tem Widget.Visible e Widget.Enabled, que são true ou false e dizem se ele aparece e se responde, e também Widget.Width e Widget.Height, a largura e a altura, que são números inteiros. Com 0, ele ocupa só o que precisa. Qualquer outro valor fica entre 8 e o máximo que a janela permite.

A {{table}} mostra quanto um programa pode abrir e guardar:

Table: Os limites das janelas e dos widgets

| O quê | Máximo |
| --- | --- |
| Janelas abertas por programa | 8 |
| Widgets em uma janela, contando os de dentro das linhas e colunas | 256 |
| Widgets em uma linha ou coluna | 256 |
| Largura da janela | 60 a 640, e 240 se você não escolher |
| Altura da janela | 60 a 360, e 160 se você não escolher |

## Em um computador sem área de trabalho

Um computador que só tem o terminal, como um com MC-DOS, desenha as janelas do programa ali mesmo, com letras: a janela fica em uma moldura dupla, com a barra de menus no topo. Use [[Tab]] para ir de um widget para outro, as setas para andar dentro de um, [[Enter]] ou [[Space]] para apertar, [[F10]] para a barra de menus e [[Esc]] para fechar o que estiver aberto. Imagens, gráficos, itens e áreas de desenho não dá para fazer com letras, então um programa que cria um desses ali para e avisa.

## Se algo der errado

> [!PROBLEM] A janela pisca e some, ou parece que nem abriu.
> O programa tem um Main, e já acabou. Escreva ele como um script, igual ao programa aí de cima.

> [!PROBLEM] O programa para e diz que este computador não tem uma área de trabalho para abrir uma janela.
> Ele está rodando em um servidor de rack, ou o computador ainda não tem sistema. Rode em um computador com área de trabalho.

> [!PROBLEM] O programa para e diz que um programa pode ter 8 janelas abertas ao mesmo tempo.
> Antes de abrir outra, feche uma que você não usa mais, com Window.Close().

> [!PROBLEM] O programa para e diz que uma janela contém no máximo 256 widgets.
> Use menos widgets. Os que ficam dentro de linhas e colunas também contam.

> [!PROBLEM] O programa para e diz que uma linha ou uma coluna não pode conter a si mesma.
> Não coloque uma linha ou coluna dentro dela mesma, nem dentro de uma que está dentro dela.

> [!PROBLEM] O programa para e diz que um widget não pode conter a si mesmo.
> Cada widget tem um lugar só na janela, e nunca vai dentro dele mesmo.

> [!PROBLEM] O programa para e diz que um diálogo abre sobre uma janela que está aberta.
> Mostre a janela primeiro, e só depois abra o diálogo sobre ela.

> [!PROBLEM] O programa para e diz que esta janela já tem um diálogo aberto sobre ela.
> Feche o diálogo que está aberto, e então abra o próximo.

> [!PROBLEM] O programa para e diz que um programa não pode escrever em um valor.
> Alguns valores só servem para ler, como o Window.Open, o Count de uma lista e o Picked de um menu. Leia eles, e mude o widget pelos outros membros.

> [!PROBLEM] O programa para e diz "um componente <kind> não aceita esse valor".
> Confira o tipo do widget. Cada tipo só aceita os valores dele.

> [!SEE] jsc:monitors, jsc:desktops, jsc:widgets_basic
