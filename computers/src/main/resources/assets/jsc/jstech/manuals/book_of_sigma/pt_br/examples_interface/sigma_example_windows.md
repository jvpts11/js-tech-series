---
section: examples_interface
order: 513
---
# Janelas

Uma janela é uma caixa na área de trabalho, com um título. Este exemplo abre uma, coloca nela uma linha e uma coluna de widgets, e responde ao que você faz ali. Um widget é um pedaço de uma janela, como um rótulo, um botão ou uma caixa para digitar. Para criar uma janela, você diz o título, a largura e a altura.

Quem desenha os widgets é o sistema da própria máquina, então o mesmo programa fica com a cara do sistema em que está rodando. Este programa é um script, por isso ele continua rodando e responde aos seus cliques. Um programa com Main acabaria na hora, e a janela iria embora junto ([](jsc:windows_and_layout)).

## O programa

```sgs Ui.sgs
using System.*;
using System.IO.*;
using System.UI.*;
namespace Corpus;
class UiCorpus : IScript {
    Window window;
    Label said;
    TextBox box;
    CheckBox check;
    ProgressBar bar;
    ListBox lines;
    Canvas canvas;

    public void OnInit() {
        window = new Window("Corpus", 300, 260);
        said = new Label("name");
        Button more = new Button("Add");
        more.OnClick += Added;
        Button none = new Button("Clear");
        none.Width = 40;
        none.OnClick += Cleared;
        Row row = new Row();
        row.Spacing = 2;
        row.Add(said, 1);
        row.Add(more);
        row.Add(none);

        box = new TextBox("iron");
        box.OnChange += Typed;
        box.OnSubmit += Added;

        check = new CheckBox("say it", true);
        check.OnToggle += Ticked;

        bar = new ProgressBar(0, 10);

        lines = new ListBox();
        lines.Add("one");
        lines.Add("two", "second");
        lines.Selected = 1;
        lines.OnSelect += Picked;
        bar.Value = lines.Count;

        canvas = new Canvas(100, 50);
        canvas.Clear(0);
        canvas.FillRect(0, 0, 10, 10, 1);
        canvas.DrawLine(0, 0, 10, 10, 2);
        canvas.DrawText("hi", 20, 10, 15);
        canvas.SetPixel(50, 25, 4);
        canvas.OnClick += Drawn;

        Column column = new Column();
        column.Spacing = 2;
        column.Add(row);
        column.Add(box);
        column.Add(check);
        column.Add(bar);
        column.Add(lines, 1);
        column.Add(canvas);
        window.Content = column;
        window.OnClose += Closed;
        window.Show();
        MessageBox.Show("Corpus", "The window is open.");
    }

    public void OnTick() {
    }

    public void OnDestroy() {
        window.Close();
    }

    void Typed() {
        said.Text = box.Text;
    }

    void Added() {
        lines.Add(box.Text);
        bar.Value = lines.Count;
        if (check.Checked) {
            Console.PrintLine("added " + box.Text);
        }
    }

    void Cleared() {
        lines.Clear();
        bar.Value = 0;
    }

    void Ticked() {
        said.Enabled = check.Checked;
    }

    void Picked() {
        said.Text = "line " + lines.Selected;
    }

    void Drawn() {
        canvas.SetPixel(canvas.ClickX, canvas.ClickY, 15);
    }

    void Closed() {
        Console.PrintLine("closed");
    }
}
```

Ele só precisa de uma área de trabalho. Quando você roda, abre uma janela chamada Corpus, com uma caixa de mensagem por cima. Digite na caixa de texto, e o rótulo ao lado dos botões acompanha. Aperte Add, e o seu texto entra na lista enquanto a barra cresce. Clique no canvas, e aparece um ponto onde você clicou. Quando você fecha a última janela dele, o programa acaba.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `class UiCorpus : IScript` | Faz do programa um script: o OnInit roda uma vez, o OnTick a cada tick, e o OnDestroy quando ele é parado. |
| `Window window; Label said;` | Guardam a janela e os widgets em campos, para os manipuladores alcançarem eles depois. |
| `new Window("Corpus", 300, 260)` | Cria uma janela com o título Corpus, 300 de largura e 260 de altura. |
| `new Row(), new Column(), Spacing` | Uma linha coloca os widgets lado a lado, e uma coluna coloca um embaixo do outro. O Spacing é o espaço entre eles. |
| `new Label("name"), said.Text` | Um rótulo mostra um texto. Escrever no Text muda o que ele mostra. |
| `new Button("Add"), OnClick` | Um botão com um texto. O OnClick diz qual método é chamado quando o jogador clica nele. |
| `none.Width = 40;` | Define a largura do widget. O Width e o Height funcionam em qualquer widget. |
| `new TextBox("iron"), OnChange, OnSubmit` | Uma caixa para digitar. O OnChange roda quando o texto muda, e o OnSubmit quando o jogador aperta Enter nela. |
| `new CheckBox("say it", true), Checked` | Uma caixa de marcar com um texto. O Checked diz se ela está marcada, e o OnToggle roda quando isso muda. |
| `new ProgressBar(0, 10), Value` | Uma barra que mostra um valor entre um mínimo e um máximo. |
| `ListBox: Add, Selected, OnSelect` | Uma lista de linhas, cada uma com um segundo texto à direita, se você der um. O Selected é a linha escolhida, contada a partir de 1, e o OnSelect roda quando uma é escolhida. |
| `new Canvas(100, 50), Clear, FillRect, DrawLine` | Uma área para desenhar, com 100 de largura e 50 de altura. Cada chamada pinta uma forma ou um texto em uma cor de 0 a 15. |
| `DrawText, SetPixel, ClickX, ClickY` | Desenham um texto ou um ponto. O ClickX e o ClickY dizem onde o jogador clicou por último. |
| `row.Add(said, 1)` | Coloca o rótulo com peso 1, que fica com uma parte do espaço que sobra. Os botões ficam no tamanho deles. |
| `window.Content = column;` | Faz da coluna o conteúdo da janela. |
| `window.OnClose` | Diz qual método é chamado quando a janela fecha. |
| `window.Show()` | Abre a janela na área de trabalho e na barra de tarefas. |
| `MessageBox.Show(...)` | Mostra uma caixinha com um título e uma linha de texto. |
| `window.Close()` | Fecha a janela, aqui quando o programa é parado. |
| `said.Enabled = check.Checked;` | Deixa o rótulo apagado, ou traz ele de volta. O Enabled e o Visible funcionam em qualquer widget. |

Só uma coisa não está no programa: o window.Add(widget, x, y, width, height), que coloca um widget em um lugar exato, em vez de usar linhas e colunas.

> [!DEFINE] Janela
> Uma caixa na área de trabalho, com um título e widgets dentro.

> [!DEFINE] Linha
> Uma caixa que coloca os widgets dela lado a lado, um depois do outro.

> [!DEFINE] Coluna
> Uma caixa que coloca os widgets dela um embaixo do outro.

> [!DEFINE] Peso
> Um número que dá a um widget uma parte do espaço que sobra. Só os widgets com peso dividem esse espaço.

> [!DEFINE] Canvas
> Uma área em branco em que o programa desenha formas, linhas e texto.

> [!DEFINE] Manipulador
> Um método que o programa escolhe para ser chamado quando alguma coisa acontece.

## Se algo der errado

> [!PROBLEM] O programa para com "este computador não tem uma área de trabalho para abrir uma janela", ou diz que não existe Canvas numa tela de letras.
> Rode ele em um computador com um sistema que tenha área de trabalho.

> [!PROBLEM] Uma janela tem mais de 256 widgets, contando os de dentro das linhas e colunas, e o programa para com "uma janela contém no máximo 256 widgets, contando os que estão dentro de linhas e colunas".
> Coloque menos widgets na janela. Os que estão dentro de linhas e colunas também contam, então tire alguns deles.

> [!PROBLEM] Uma linha ou uma coluna tem mais de 256 widgets, e o programa para com "uma linha ou uma coluna contém no máximo 256 widgets".
> Divida os widgets em duas linhas ou duas colunas.

> [!PROBLEM] Um widget é colocado dentro dele mesmo, e o programa para com "um widget não pode conter a si mesmo ou um widget dentro do qual está".
> Coloque cada widget em um lugar só, e nunca dentro dele mesmo.

> [!PROBLEM] Um canvas recebe mais de 4.096 traços, e o programa para com "um canvas contém no máximo 4096 traços".
> Limpe o canvas antes de desenhar tudo de novo: os traços que ficaram por baixo dos novos ainda contam.

> [!SEE] jsc:sigma_example_widgets, jsc:sigma_library
