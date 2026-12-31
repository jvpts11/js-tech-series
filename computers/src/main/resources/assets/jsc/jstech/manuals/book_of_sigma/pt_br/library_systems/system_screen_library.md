---
section: library_systems
order: 476
---
# Boot, Panic, Screen e Input

Com estes tipos você desenha as telas do seu sistema: a que aparece enquanto ele inicia, a que aparece quando ele cai, e a tela de texto dele. Todos são de System.OS e servem para um sistema que você escreveu ([](jsc:system_os_library)): escreva using System.OS.\*; no topo do arquivo. As telas de inicialização e de erro só o próprio sistema, que é o processo 1, pode desenhar. Já na tela de texto os serviços dele também podem escrever.

A {{table}} mostra os membros de Boot:

Table: Membros de Boot

| Membro | O que faz |
| --- | --- |
| `Boot.Logo(path)` | Mostra uma imagem do disco no meio da tela de inicialização. É um arquivo .pix, como o Paint salva. |
| `Boot.Line(text)` | Escreve a linha que fica embaixo da barra de progresso. |
| `Boot.Progress(percent)` | Enche a barra de progresso, de 0 a 100 por cento (%). |
| `Boot.Done()` | Avisa que o sistema está no ar, e fecha a tela de inicialização. Se ninguém chamar, o sistema fica preso nela. |

A tela que aparece quando o sistema cai é feita com estes membros:

Table: Membros de Panic

| Membro | O que faz |
| --- | --- |
| `Panic.Halt(message)` | Derruba a máquina na tela de erro, com essa mensagem no topo. |
| `Panic.Page(kind)` | O estilo da tela de erro: blue, red, console ou own, que é a sua. |
| `Panic.Colours(background, text)` | As cores da sua tela de erro, cada uma escrita como #RRGGBB ou por um dos 16 nomes. A tela de inicialização usa as mesmas. |
| `Panic.RebootAfter(seconds)` | Reinicia a máquina esses segundos depois de ela cair. Sem isso, a tela fica ali até você reiniciar. |

Um erro que o seu código não captura também derruba o sistema nessa tela, com o erro e a linha dele. Por isso, escolha o estilo dela no OnBoot, antes que alguma coisa possa dar errado.

Para escrever na tela de texto, o sistema usa estes membros:

Table: Membros de Screen

| Membro | O que faz |
| --- | --- |
| `Screen.Write(text), Screen.WriteLine(text)` | Escreve na tela de texto do sistema. O segundo também termina a linha. |
| `Screen.Clear()` | Limpa a tela, e põe o cursor no canto de cima, à esquerda. |
| `Screen.Cursor(column, row)` | Move o cursor. As colunas e as linhas são contadas a partir do 0. |
| `Screen.Colours(text, background)` | As cores do que for escrito dali em diante: uma das 16 cores com nome, ou #RRGGBB. |
| `Screen.Columns, Screen.Rows` | O tamanho da tela: 80 colunas por 25 linhas. |

As cores com nome são black, blue, green, cyan, red, magenta, brown, lightgray, darkgray, lightblue, lightgreen, lightcyan, lightred, lightmagenta, yellow e white.

O que a pessoa digita, e por onde o mouse passa, chega no OnInput do seu sistema em um InputEvent. Estes membros leem ele, e entregam o teclado para um programa:

Table: Membros de Input

| Membro | O que faz |
| --- | --- |
| `Input.Focus(process)` | Entrega para esse programa o que for digitado, uma linha por vez. Para pegar de volta, use Processes.Current. |
| `InputEvent.Kind` | key, char, move ou click, ou seja, tecla, letra, movimento ou clique. |
| `InputEvent.Key, InputEvent.Char` | O código da tecla apertada, em um key, e a letra digitada, em um char. Compare o código com os nomes de Keys. |
| `InputEvent.X, InputEvent.Y, InputEvent.Button` | Onde o mouse está, em colunas e linhas, e o botão do clique: 0 é o esquerdo, 1 é o direito. |

A tela de texto só aparece quando o shell do sistema é own e ele não abriu um desktop. Um sistema sem o driver text não tem tela, então o que ele escreve se perde.

Estas linhas, no OnInput de um sistema, escrevem na tela o que a pessoa digita:

```sgs Echo.sgs
if (e.Kind == "char") {
    Screen.Colours("lightgreen", "black");
    Screen.Write(e.Char);
}
```

Uma tecla que escreve uma letra manda dois eventos: um key, com o código dela, e um char, com a letra. Enter, Backspace e as setas não escrevem nada, então só mandam o key. O Keys dá nome aos códigos delas, a partir da versão 3 do Sigma#:

Table: As teclas e os códigos delas

| Nome | Código |
| --- | --- |
| `Keys.Space, Keys.Escape` | 32 e 256. |
| `Keys.Enter, Keys.Tab, Keys.Backspace` | 257, 258 e 259. |
| `Keys.Insert, Keys.Delete` | 260 e 261. |
| `Keys.Right, Keys.Left, Keys.Down, Keys.Up` | De 262 a 265, nessa ordem. |
| `Keys.PageUp, Keys.PageDown, Keys.Home, Keys.End` | De 266 a 269, nessa ordem. |
| `Keys.F1, Keys.F2, Keys.F3, Keys.F4, Keys.F5, Keys.F6` | De 290 a 295, nessa ordem. |
| `Keys.F7, Keys.F8, Keys.F9, Keys.F10, Keys.F11, Keys.F12` | De 296 a 301, nessa ordem. |

Com elas um sistema lê uma linha inteira. Este mostra na última linha da tela o que a pessoa digita, apaga a última letra no Backspace, e responde no Enter:

```sgs Prompt.sgs
string line = "";

public void OnInput(InputEvent e) {
    if (e.Kind == "char") {
        line = line + e.Char;
    } else if (e.Kind == "key" && e.Key == Keys.Backspace && line.Length > 0) {
        line = line.Substring(0, line.Length - 1);
    } else if (e.Kind == "key" && e.Key == Keys.Enter) {
        Screen.Cursor(0, 0);
        Screen.WriteLine("You wrote " + line + ".");
        line = "";
    }
    Show();
}

void Show() {
    Screen.Cursor(0, Screen.Rows - 1);
    Screen.Write("> " + line + " ");
    Screen.Cursor(line.Length + 2, Screen.Rows - 1);
}
```

## Se algo der errado

> [!PROBLEM] O programa para e diz que Boot.Line só responde ao próprio sistema.
> Chame Boot, Panic e Desktop.Start na classe do sistema, e não em um serviço.

> [!PROBLEM] O programa para e diz que uma de duas palavras não é uma cor.
> Escreva um dos dezesseis nomes, ou uma cor no formato #RRGGBB, como "#1B2230".

> [!PROBLEM] O que o sistema escreve na tela nunca aparece.
> O shell dele não é own, tem um desktop aberto, ou o kernel não tem o driver text. Use Shell("own") e coloque text nos Drivers.

> [!SEE] jsc:system_os_library, jsc:system_processes_library
