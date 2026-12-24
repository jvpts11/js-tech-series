---
section: library_windows
order: 474
---
# Diálogos: escolher um arquivo para abrir ou salvar

Um diálogo é uma janelinha que pergunta alguma coisa ao jogador. Ele abre sobre outra janela, que é a janela dona dele, e fecha quando o jogador responde.

Estes dois são os diálogos do próprio sistema, os mesmos que os programas dele usam para abrir arquivos. O seu programa cria o diálogo, mostra sobre uma janela que está aberta e segue em frente. Quando o jogador escolhe um arquivo, o OnChoose roda, e é ali que você lê o caminho. O diálogo só escolhe o arquivo: ler ou gravar é com você ([](jsc:files_and_file_handles)).

> [!DEFINE] Diálogo
> Uma janelinha que pergunta alguma coisa ao jogador, e que abre sobre outra janela.

> [!DEFINE] Janela dona
> A janela sobre a qual um diálogo abre.

A {{table}} mostra os membros dos diálogos.

Table: Os membros dos diálogos

| Membro | O que faz |
| --- | --- |
| `OpenFileDialog.new(), OpenFileDialog.new(title)` | Cria um diálogo que pede um arquivo para abrir. Versão 2. |
| `SaveFileDialog.new(), SaveFileDialog.new(title)` | Cria um diálogo que pergunta onde salvar um arquivo. Versão 2. |
| `OpenFileDialog.Title, SaveFileDialog.Title` | O título do diálogo. |
| `OpenFileDialog.Path, SaveFileDialog.Path` | O caminho que o jogador escolheu. Se você preencher antes de mostrar o diálogo, ele começa ali. |
| `OpenFileDialog.Filter, SaveFileDialog.Filter` | Os tipos de arquivo que ele lista, como "\*.txt;\*.log". Vazio, ele lista todos. |
| `OpenFileDialog.Show(owner), SaveFileDialog.Show(owner)` | Mostra o diálogo sobre a janela dona. |
| `SaveFileDialog.Name` | O nome de arquivo que o diálogo sugere. |
| `OpenFileDialog.OnChoose, SaveFileDialog.OnChoose` | O evento que roda quando o jogador escolhe um arquivo. |
| `OpenFileDialog.OnCancel, SaveFileDialog.OnCancel` | O evento que roda quando o jogador cancela. |
| `MessageBox.Show(title, text)` | Uma janela com um título e uma linha de texto. Ela não pergunta nada, então não precisa de janela dona. |

Uma janela só pode ter um diálogo por vez.

Este programa abre um arquivo de texto que o jogador escolhe, e mostra o tamanho dele:

```sgs Opener.sgs
using System.*;
using System.IO.*;
using System.UI.*;

namespace Opening;

class Opener : IScript {
    Window window = new Window("Opener", 240, 90);
    OpenFileDialog dialog = new OpenFileDialog("Pick a text");
    Label said = new Label("No file yet");

    public void OnInit() {
        Button open = new Button("Open...");
        open.OnClick += Ask;
        dialog.Filter = "*.txt";
        dialog.OnChoose += Read;
        Row row = new Row();
        row.Add(said, 1);
        row.Add(open);
        window.Content = row;
        window.Show();
    }

    void Ask() { dialog.Show(window); }

    void Read() {
        string text;
        said.Text = File.TryRead(dialog.Path, out text) ? dialog.Path + ": " + text.Length : "Cannot read it";
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

## Se algo der errado

> [!PROBLEM] O programa para e diz "um diálogo abre sobre uma janela que está aberta", porque a janela dona não está aberta.
> Mostre a janela dona primeiro, e só depois abra o diálogo sobre ela.

> [!PROBLEM] O programa para e diz que esta janela já tem um diálogo aberto sobre ela.
> Feche o diálogo que está aberto, e então abra o próximo.

> [!PROBLEM] O Path está vazio logo depois do Show.
> O Show não espera a resposta. Leia o Path no método que você ligou ao OnChoose.

> [!SEE] jsc:monitors, jsc:windows_and_layout
