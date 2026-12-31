---
section: library_windows
order: 471
---
# Textos, botões, caixas e barras

Um widget é uma parte de uma janela. Os mais simples só mostram um texto, e os outros recebem o que o jogador digita ou clica. Você cria um com new, como em new Button("Start"), ajusta os valores dele e coloca em uma linha, em uma coluna ou em uma janela ([](jsc:windows_and_layout)). Criar um widget não custa nada. Já mudar um valor que o jogador vê custa créditos, veja quanto em [](jsc:call_costs).

A {{table}} mostra os widgets básicos.

Table: Os widgets básicos

| Widget | Cria | Valores | Eventos |
| --- | --- | --- | --- |
| `Label` | `Label.new(), Label.new(text)` | `Label.Text, Label.Monospaced` | nenhum |
| `Button` | `Button.new(), Button.new(text)` | `Button.Text` | `Button.OnClick` |
| `TextBox` | `TextBox.new(), TextBox.new(text)` | `TextBox.Text` | `TextBox.OnChange, TextBox.OnSubmit, TextBox.OnFocus` |
| `CheckBox` | `CheckBox.new(), CheckBox.new(text), CheckBox.new(text, checked)` | `CheckBox.Text, CheckBox.Checked` | `CheckBox.OnToggle` |
| `ProgressBar` | `ProgressBar.new(), ProgressBar.new(least, most)` | `ProgressBar.Value, ProgressBar.Least, ProgressBar.Most` | nenhum |

O Label é uma linha de texto, e o TextBox é uma linha em que o jogador digita. O TextBox.OnFocus, da versão 3, roda quando o jogador entra na caixa, com um clique ou com Tab, e assim a janela pode dizer para que ela serve. A TextArea também tem ele. O CheckBox é uma caixinha de marcar, e o Checked é true enquanto ela está marcada. A ProgressBar é uma barra que enche conforme o Value vai de Least até Most, que são 0 e 100 se você não mudar.

Um evento avisa o seu programa de que alguma coisa aconteceu, mas não traz nenhum argumento: para saber o que mudou, o seu método lê o widget. O OnChange roda enquanto o jogador digita, no máximo uma vez por tick, e o OnSubmit quando ele aperta [[Enter]] na caixa.

Este script pede um nome e cumprimenta o jogador:

```sgs Greeter.sgs
using System.*;
using System.UI.*;

namespace Greeting;

class Greeter : IScript {
    TextBox name = new TextBox();
    CheckBox loud = new CheckBox("Out loud");
    Label said = new Label("Type your name and press Enter");

    public void OnInit() {
        name.OnSubmit += Greet;
        Column page = new Column();
        page.Add(name);
        page.Add(loud);
        page.Add(said);
        Window window = new Window("Greeter", 240, 120);
        window.Content = page;
        window.Show();
    }

    void Greet() {
        said.Text = "Hello, " + name.Text + (loud.Checked ? "!" : "");
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

Uma caixa de texto guarda no máximo 256 caracteres.

## Se algo der errado

> [!PROBLEM] A caixa de texto para de aceitar letras.
> Ela já tem 256 caracteres. Encurte o texto, ou use uma TextArea, que guarda mais ([](jsc:widgets_lists)).

> [!PROBLEM] O programa não faz nada quando o jogador aperta Enter.
> Ligue um método ao OnSubmit, que é o evento do Enter na caixa.

> [!PROBLEM] Você clica e nada acontece.
> O evento ainda não tem um método. Ligue o seu com +=, como em press.OnClick += Pressed;.

> [!SEE] jsc:windows_and_layout, jsc:widgets_lists
