---
section: library_windows
order: 472
---
# Listas, escolhas, tabelas, árvores e menus

Estes widgets guardam várias entradas, e o jogador escolhe uma. Você coloca as entradas uma por uma, e o Selected diz ao seu programa qual está escolhida. Em todos eles, o Selected conta a partir de 1: a primeira entrada é a número 1, e 0 quer dizer que nada foi escolhido. O evento OnSelect roda quando o jogador escolhe outra.

> [!DEFINE] Nó
> Uma entrada de uma árvore. Um nó pode ser filho de outro nó.

> [!DEFINE] Seção
> Uma parte de uma barra de status, com um texto só dela.

A {{table}} mostra as listas e as escolhas.

Table: As listas e as escolhas

| Widget | Cria | Membros |
| --- | --- | --- |
| `ListBox` | `ListBox.new()` | `ListBox.Add(text), ListBox.Add(text, right text), ListBox.Clear, ListBox.Count, ListBox.Selected, ListBox.OnSelect` |
| `RadioGroup` | `RadioGroup.new()` | `RadioGroup.Add, RadioGroup.Clear, RadioGroup.Count, RadioGroup.Selected, RadioGroup.Across, RadioGroup.OnSelect` |
| `ComboBox` | `ComboBox.new()` | `ComboBox.Add, ComboBox.Clear, ComboBox.Count, ComboBox.Selected, ComboBox.OnSelect` |
| `TabView` | `TabView.new()` | `TabView.Add(title, page), TabView.Clear, TabView.Count, TabView.Selected, TabView.OnSelect` |

A ListBox é uma lista de linhas, e cada uma pode ter um segundo texto à direita. O RadioGroup mostra todas as escolhas de uma vez, uma ao lado da outra. Para pôr uma embaixo da outra, mude o RadioGroup.Across para false. O ComboBox é uma lista que abre: ele só mostra a escolhida, até o jogador clicar. Já o TabView tem uma página para cada aba, e uma página é um widget qualquer, como uma linha ou uma coluna. A primeira que você colocar é a que aparece primeiro, e sempre tem uma aparecendo. RadioGroup, ComboBox e TabView são da versão 2.

A {{table}} mostra as tabelas e as árvores.

Table: As tabelas e as árvores

| Widget | Cria | Membros |
| --- | --- | --- |
| `Table` | `Table.new()` | `Table.AddColumn, Table.AddRow, Table.AddItemRow, Table.Clear, Table.ClearColumns, Table.Cell, Table.Count, Table.Selected, Table.OnSelect` |
| `TreeView` | `TreeView.new()` | `TreeView.Add, TreeView.Clear, TreeView.NodeText, TreeView.Count, TreeView.Selected, TreeView.OnSelect` |

Em uma Table, Table.AddColumn(header) cria uma coluna, e Table.AddRow recebe de um a quatro textos, ou uma lista de textos para uma linha maior. O Table.AddItemRow, da versão 3, recebe o id de um item e mais um a três textos, e mostra o ícone do item na primeira célula, ao lado do primeiro texto. Table.Cell(row, column) devolve o texto daquele lugar, com a linha e a coluna contadas a partir de 1. O Table.Clear() tira as linhas e deixa as colunas. O Table.ClearColumns(), da versão 3, tira as duas coisas, para uma tabela que vai mostrar outra resposta, com outras colunas.

Em uma TreeView, TreeView.Add(text) devolve o número do nó que criou, e TreeView.Add(text, parent) põe o nó novo embaixo do nó com esse número. O TreeView.NodeText devolve o texto de um nó pelo número dele. Table e TreeView são da versão 2.

Este programa mostra em uma tabela o que tem na rede e, embaixo dela, o item que o jogador escolher:

```sgs Stock.sgs
using System.*;
using System.UI.*;
using System.Network.*;

namespace Stocking;

class Stock : IScript {
    Table items = new Table();
    Label picked = new Label("Pick an item");

    public void OnInit() {
        items.AddColumn("Item");
        items.AddColumn("Amount");
        foreach (StockInfo one in Network.Stock()) {
            if (items.Count == 1024) break;
            items.AddRow(one.Item, "" + one.Amount);
        }
        items.OnSelect += Show;
        Column page = new Column();
        page.Add(items, 1);
        page.Add(picked);
        Window window = new Window("Stock", 300, 200);
        window.Content = page;
        window.Show();
    }

    void Show() {
        if (items.Selected > 0) {
            picked.Text = items.Cell(items.Selected, 1);
        }
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

A {{table}} mostra os menus e as barras.

Table: Os menus e as barras

| Widget | Cria | Membros |
| --- | --- | --- |
| `MenuBar` | `MenuBar.new()` | `MenuBar.Add(menu, entry), MenuBar.Clear, MenuBar.Picked, MenuBar.PickedMenu, MenuBar.OnPick` |
| `ContextMenu` | `ContextMenu.new(owner)` | `ContextMenu.Add, ContextMenu.Clear, ContextMenu.Picked, ContextMenu.OnPick` |
| `StatusBar` | `StatusBar.new(), StatusBar.new(text)` | `StatusBar.Text, StatusBar.Add, StatusBar.Clear` |
| `ToolBar` | `ToolBar.new()` | `ToolBar.Add(picture, word), ToolBar.Clear, ToolBar.Picked, ToolBar.OnPick` |

A MenuBar é a fileira de menus no topo da janela: MenuBar.Add("File", "Open") põe a entrada Open no menu File, e cria o menu se ele ainda não existir. Quando o jogador escolhe uma entrada, o OnPick roda, o MenuBar.Picked é o texto dela e o MenuBar.PickedMenu é o menu em que ela estava. O ContextMenu é feito para um widget e abre com o outro botão do mouse em cima dele, então você não coloca ele em uma linha ou coluna. A StatusBar é uma linha de texto na parte de baixo, com algumas seções à direita, que você põe com StatusBar.Add.

A ToolBar é uma fileira de botões, cada um com um desenho e uma palavra. O ToolBar.Picked é a palavra do último botão apertado, e o ToolBar.OnPick roda quando o jogador aperta um. Os desenhos são refresh, export, new, open, save, delete, cut, copy, paste, search e settings. A ToolBar é da versão 3, e os outros três são da versão 2.

A {{table}} mostra os outros widgets.

Table: Os outros widgets

| Widget | Cria | Membros |
| --- | --- | --- |
| `TextArea` | `TextArea.new(), TextArea.new(text)` | `TextArea.Text, TextArea.Monospaced, TextArea.OnChange, TextArea.OnFocus` |
| `NumberBox` | `NumberBox.new(), NumberBox.new(least, most)` | `NumberBox.Value, NumberBox.Least, NumberBox.Most, NumberBox.Step, NumberBox.OnChange` |
| `Slider` | `Slider.new(), Slider.new(least, most)` | `Slider.Value, Slider.Least, Slider.Most, Slider.Step, Slider.OnChange` |
| `GroupBox` | `GroupBox.new(), GroupBox.new(text)` | `GroupBox.Text, GroupBox.Content` |
| `ScrollView` | `ScrollView.new()` | `ScrollView.Content` |

A TextArea é uma caixa para digitar várias linhas. A NumberBox e o Slider guardam um número inteiro entre Least e Most, que são 0 e 100 se você não mudar, e andam de Step em Step. A GroupBox é uma moldura com um título em volta do Content dela, e a ScrollView guarda um Content maior do que o espaço, que o jogador rola. Os cinco são da versão 2.

Cada um deles tem um limite. A {{table}} mostra quanto cabe.

Table: Quanto cabe em cada widget

| Widget | Máximo |
| --- | --- |
| Uma lista, uma tabela, uma árvore ou um seletor de itens | 1.024 linhas |
| Uma tabela | 8 colunas |
| Um menu | 64 entradas |
| Um TabView | 64 páginas |
| Uma barra de status | 4 seções |
| Uma TextArea | 4.096 caracteres |

## Se algo der errado

> [!PROBLEM] O programa para e diz que uma lista contém no máximo 1024 linhas.
> Limpe a lista, ou mostre menos linhas.

> [!PROBLEM] O programa para e diz que um menu contém no máximo 64 entradas.
> Use menos entradas, ou divida tudo em dois menus.

> [!PROBLEM] O programa para e diz que uma vista de abas contém no máximo 64 páginas.
> Mostre menos páginas, ou passe algumas para outra janela.

> [!PROBLEM] O programa para e diz que uma tabela tem no máximo 8 colunas.
> Use no máximo 8 colunas.

> [!PROBLEM] O programa para e diz que uma barra de status mostra no máximo 4 seções.
> Use no máximo 4 seções.

> [!PROBLEM] O programa para e diz que não há um nó com esse número nesta árvore.
> Use um número que o TreeView.Add devolveu.

> [!PROBLEM] O programa para e diz que não há uma linha e uma coluna com esses números nesta tabela.
> Linhas e colunas são contadas a partir de 1, e a última linha é o Table.Count. Confira também se o Table.Selected não é 0, que é o valor dele enquanto nada está escolhido.

> [!PROBLEM] O programa para e diz que um ContextMenu não é colocado em uma janela: ele abre sobre uma.
> Não coloque o menu em uma linha, em uma coluna ou na janela. Basta criar ele para o widget.

> [!SEE] jsc:widgets_basic, jsc:windows_and_layout
