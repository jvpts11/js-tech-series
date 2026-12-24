---
section: examples_interface
order: 514
---
# Widgets

Este exemplo mostra o resto dos widgets: áreas de texto e caixas de número, escolhas, abas, tabelas, árvores, menus, barras de status, imagens, gráficos, logs, diálogos de arquivo, slots de item, operações e os componentes que um mod adiciona. Ele monta uma janela com quatro abas, e todos os widgets respondem quando você usa.

Os widgets têm eventos, como OnChange, OnSelect e OnPick. Cada um diz qual método seu, o manipulador, é chamado quando o jogador faz alguma coisa. Aqui, os manipuladores contam o que aconteceu na barra de status, embaixo.

## O programa

```sgs Widgets.sgs
using System.*;
using System.IO.*;
using System.UI.*;
using System.Network.*;
using System.Operations.*;
namespace Corpus;
class WidgetsCorpus : IScript {
    Window window;
    MenuBar bar;
    StatusBar status;
    TextArea notes;
    NumberBox copies;
    Slider speed;
    RadioGroup radios;
    ComboBox combo;
    Table table;
    ContextMenu menu;
    TreeView tree;
    Chart chart;
    LogView log;
    ItemPicker picker;
    ItemSlot slot;
    OpenFileDialog opener;
    SaveFileDialog saver;

    public void OnInit() {
        window = new Window("Widgets", 360, 260);
        bar = new MenuBar();
        bar.Add("File", "Open");
        bar.Add("File", "Save");
        bar.OnPick += MenuPicked;
        status = new StatusBar("Ready");
        status.Add("12:30");

        TabView tabs = new TabView();
        tabs.Add("Controls", Controls());
        tabs.Add("Lists", Lists());
        tabs.Add("Pictures", Pictures());
        tabs.Add("Items", Items());
        tabs.Selected = 1;

        opener = new OpenFileDialog("Open");
        opener.Path = "/";
        opener.Filter = "*.txt";
        opener.OnChoose += Opened;
        opener.OnCancel += Cancelled;
        saver = new SaveFileDialog("Save");
        saver.Path = "/";
        saver.Filter = "*.txt";
        saver.Name = "a.txt";
        saver.OnChoose += Saved;
        saver.OnCancel += Cancelled;

        Column column = new Column();
        column.Add(bar);
        column.Add(tabs, 1);
        column.Add(status);
        window.Content = column;
        window.Show();
    }

    public void OnTick() {
    }

    public void OnDestroy() {
        window.Close();
    }

    Widget Controls() {
        copies = new NumberBox(1, 9);
        copies.Value = 3;
        copies.Step = 1;
        copies.OnChange += Changed;
        speed = new Slider(0, 100);
        speed.Value = 50;
        speed.Step = 5;
        speed.OnChange += Changed;
        radios = new RadioGroup();
        radios.Add("Fast");
        radios.Add("Slow");
        radios.Selected = 1;
        radios.Across = true;
        radios.OnSelect += Changed;
        combo = new ComboBox();
        combo.Add("Legacy");
        combo.Add("Standard");
        combo.Selected = 1;
        combo.OnSelect += Changed;
        notes = new TextArea("notes");
        GroupBox group = new GroupBox("Notes");
        group.Content = notes;
        Column page = new Column();
        page.Add(copies);
        page.Add(speed);
        page.Add(radios);
        page.Add(combo);
        page.Add(group, 1);
        return page;
    }

    Widget Lists() {
        table = new Table();
        table.AddColumn("Name");
        table.AddColumn("Count");
        table.AddRow("iron", "64");
        table.AddRow("coal", "12");
        table.OnSelect += RowPicked;
        menu = new ContextMenu(table);
        menu.Add("Rename");
        menu.OnPick += Renamed;
        tree = new TreeView();
        int top = tree.Add("This PC");
        int disk = tree.Add("C:", top);
        tree.Selected = disk;
        tree.OnSelect += NodePicked;
        Column page = new Column();
        page.Add(table, 1);
        page.Add(tree, 1);
        return page;
    }

    Widget Pictures() {
        Image photo = new Image("/photo.pix");
        chart = new Chart(0, 100);
        chart.Text = "Speed";
        log = new LogView();
        log.Add("10:14 INFO started");
        Column page = new Column();
        page.Add(photo);
        page.Add(chart, 1);
        page.Add(log, 1);
        ScrollView scroll = new ScrollView();
        scroll.Content = page;
        return scroll;
    }

    Widget Items() {
        slot = new ItemSlot("minecraft:diamond", 64);
        picker = new ItemPicker();
        picker.Add("minecraft:diamond");
        picker.Add("minecraft:iron_ingot");
        picker.OnSelect += ItemPicked;
        OperationView view = new OperationView();
        view.Text = "SELECT 64 diamond";
        view.State = "PROCESSING";
        view.Done = 3;
        view.Total = 5;
        if (Network.Online) {
            foreach (OperationInfo running in Operations.List()) {
                view.Show(running);
            }
        }
        GenericComponent dial = new GenericComponent("corpus:dial");
        dial.Data = 5;
        dial.OnAction(Acted);
        Column page = new Column();
        page.Add(slot);
        page.Add(picker, 1);
        page.Add(view);
        page.Add(dial);
        return page;
    }

    void MenuPicked() {
        status.Text = bar.PickedMenu + ", " + bar.Picked;
        if (bar.Picked == "Open") {
            opener.Show(window);
        } else {
            saver.Show(window);
        }
    }

    void Opened() {
        notes.Text = File.Read(opener.Path);
    }

    void Saved() {
        File.Write(saver.Path, notes.Text);
    }

    void Cancelled() {
        status.Text = "No file chosen";
    }

    void Changed() {
        chart.Add(speed.Value);
        status.Text = "" + copies.Value + ", " + speed.Value + ", " + radios.Selected + ", " + combo.Selected;
    }

    void RowPicked() {
        if (table.Selected > 0) {
            status.Text = table.Cell(table.Selected, 1);
        }
    }

    void Renamed() {
        log.Add("10:15 INFO " + menu.Picked);
    }

    void NodePicked() {
        if (tree.Selected > 0) {
            status.Text = tree.NodeText(tree.Selected);
        }
    }

    void ItemPicked() {
        slot.Item = picker.Picked;
        slot.Amount = 1;
    }

    void Acted(ComponentAction action) {
        status.Text = action.Name + ": " + action.Value;
    }
}
```

Ele só precisa de uma área de trabalho. Como é um script, a janela fica aberta até você fechar. Mexa no controle deslizante, e o valor dele aparece na barra de status e entra no gráfico da aba Pictures. Escolha Save no menu File, e um diálogo pergunta onde gravar as notas. A imagem só aparece se existir um /photo.pix no disco, uma imagem salva pelo programa de desenho do sistema, e a Operação é de mentira até a rede ter uma de verdade rodando.

Alguns widgets desenham imagens, gráficos, itens ou componentes. Uma máquina que só tem o terminal não consegue desenhar esses, então criar um deles lá para o programa, e a mensagem diz isso.

## Os widgets

Table: O que cada widget faz

| Widget | O que faz |
| --- | --- |
| `TextArea` | Uma caixa para várias linhas de texto. O OnChange roda quando o texto muda. |
| `NumberBox, Slider` | Um número inteiro entre um mínimo e um máximo, que anda um passo por vez. |
| `RadioGroup` | Um grupo de escolhas, com uma marcada. O Selected é a escolha marcada, contada a partir de 1, e 0 quando não tem nenhuma. |
| `ComboBox` | Uma caixa com uma lista de escolhas. O Selected é a que foi escolhida. |
| `GroupBox` | Uma moldura com uma legenda e um widget dentro. |
| `TabView` | Abas, cada uma com um título e um widget. A primeira que você coloca é a que aparece primeiro. |
| `ScrollView` | Mostra um widget mais alto do que o espaço dele, e o jogador rola. |
| `Table` | Linhas e colunas de texto. O Cell devolve o texto de uma célula, com a linha e a coluna contadas a partir de 1. Uma tabela tem no máximo 8 colunas. |
| `TreeView` | Uma árvore de textos. O Add devolve o número do nó novo, que você passa para o próximo Add para pendurar outro embaixo dele. O NodeText devolve o texto de um nó. |
| `MenuBar` | Uma barra de menus com entradas. O Picked e o PickedMenu dizem o que o jogador escolheu. |
| `ContextMenu` | Um menu que abre em cima do widget dele quando o jogador clica com o outro botão. |
| `StatusBar` | Uma linha de texto, com algumas seções à direita. |
| `Image` | Uma imagem do disco da máquina, no formato em que o programa de desenho salva. |
| `Chart` | Uma linha que passa pelos números que você coloca, entre um mínimo e um máximo. Ele guarda os 120 mais novos. |
| `LogView` | Linhas uma embaixo da outra, com a mais nova no fim. Uma linha com WARN ou ERROR fica destacada. |
| `OpenFileDialog, SaveFileDialog` | Um diálogo em que o jogador escolhe um arquivo. O Show abre ele sobre uma janela aberta, e o Path tem a resposta quando o OnChoose roda. |
| `ItemSlot` | Um slot com um item, mostrado pelo id e pela quantidade. |
| `ItemPicker` | Uma grade de itens com uma busca em cima. O jogador escolhe um, e o Picked devolve o id dele. |
| `OperationView` | Mostra uma Operação: o texto, o estado, quanto já foi feito e o computador. |
| `GenericComponent` | Um widget que um mod adiciona, com um id como corpus:dial. O OnAction roda quando ele faz alguma coisa. Sem esse mod, aparece no lugar um aviso com o id. |

> [!DEFINE] Evento
> Algo que acontece, como um clique ou uma mudança, e que um método pode responder.

> [!DEFINE] Componente genérico
> Um widget que um mod adiciona, identificado pelo próprio id, como mod:name.

> [!DEFINE] Id de item
> O nome de um item no jogo, como minecraft:diamond.

## Se algo der errado

> [!PROBLEM] Uma imagem, um gráfico, um slot de item ou um componente é criado em uma máquina que só tem o terminal, e o programa para.
> Rode o programa em uma máquina que tenha área de trabalho, e não só o terminal.

> [!PROBLEM] Um segundo diálogo é aberto com outro ainda na tela, e o programa para com "esta janela já tem um diálogo aberto sobre ela".
> Abra o diálogo a partir de um manipulador, como o de um botão ou de um menu, e não dois seguidos.

> [!PROBLEM] Uma janela tem mais de 256 widgets, e o programa para com "uma janela contém no máximo 256 widgets, contando os que estão dentro de linhas e colunas".
> Coloque menos widgets na janela, contando os que estão dentro de linhas e colunas.

> [!PROBLEM] Uma tabela recebe mais de 8 colunas, e o programa para com "uma tabela tem no máximo 8 colunas".
> Use no máximo 8 colunas em uma tabela.

> [!PROBLEM] Um menu recebe mais de 64 entradas, e o programa para com "um menu contém no máximo 64 entradas".
> Deixe cada menu com 64 entradas ou menos.

> [!PROBLEM] Uma lista recebe mais de 1024 linhas, e o programa para com "uma lista contém no máximo 1024 linhas".
> Deixe cada lista com 1024 linhas ou menos.

> [!SEE] jsc:sigma_example_windows, jsc:operations, jsc:soundfoundry, jsc:sigma_library
