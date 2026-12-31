---
section: the_internet
order: 157
icon: minecraft:emerald
---
# Páginas do Blazar para copiar

São três páginas inteiras, cada uma pronta para digitar em um arquivo da pasta Pages do projeto. Elas só usam o que está em [](jsc:blazar_pages), então também servem para ler e para mudar.

## Uma loja com busca

Ela lista o que a sua rede tem, acha um item por um pedaço do nome, e traz 16 dele quando alguém aperta o botão:

```listing
@page "/shop"
<title>The shop</title>
<h1>The shop</h1>
<p><input @bind="wanted">
<button @onclick="Look">
Search</button></p>
<p>@said</p>
<table>
@foreach (StockInfo row
  in found) {
<tr>
<td><img alt="*"
  src="item:@row.Id"></td>
<td>@row.Item</td>
<td>@row.Amount</td>
<td><button @onclick=
  "() => Take(row.Item)">
  Take 16</button></td>
</tr>
}
</table>
@code {
  string wanted = "";
  string said = "";
  List<StockInfo> found =
    new List<StockInfo>();

  public override void
    OnInitialized() {
    Look();
  }
  void Look() {
    found.Clear();
    string w =
      wanted.ToLower();
    foreach (StockInfo s
      in Network.Stock()) {
      string n =
        s.Item.ToLower();
      if (n.IndexOf(w) >= 0
        && found.Count < 40)
      {
        found.Add(s);
      }
    }
    said = found.Count
      + " found.";
  }
  void Take(string item) {
    AskResult r =
      Operations.Pull(
        item, 16);
    said = r.Ok
      ? "16 " + item
        + " on the way."
      : r.Message;
  }
}
```

O `Look` enche a lista e também é a primeira coisa que a página faz, então ela já abre com algo. Ele para em 40 linhas: uma rede pode ter milhares de itens, e uma página desse tamanho demora para ler e para enviar. O `Operations.Pull` é a mesma Operação que um SELECT, e os itens vão para o armazenamento do computador onde o site roda ([](jsc:operations_library)).

> [!WARNING] Quem abrir a página pode apertar o botão, e ele faz o que a sua rede deixa o servidor fazer. Pense bem antes de deixar uma rede federada chegar nela.

## Um painel para a parede

As máquinas da rede e o trabalho em andamento, para uma tela perto da porta:

```listing
@page "/board"
<title>The base</title>
<h1>Machines</h1>
<table>
@foreach (RemoteComputer pc
  in Network.Computers()) {
<tr><td>@pc.Name</td>
<td>@pc.Type</td>
<td>
@if (pc.Online) {
<b>on</b>
} else {
off
}
</td></tr>
}
</table>
<h1>Work</h1>
<ul>
@foreach (OperationInfo op
  in Operations.List()) {
<li>@op.Type @op.Item:
@op.Moved of
@op.Requested</li>
}
</ul>
```

A página diz como as coisas estavam quando foi pedida. Recarregue para olhar de novo.

## Um livro de visitas que fica

O que escrevem aqui vai para um arquivo, então continua lá depois que o site, o servidor ou o mundo reiniciam:

```listing
@page "/guests"
<title>Guestbook</title>
<h1>Guestbook</h1>
<p>Name:
<input @bind="who"></p>
<p>Words:
<input @bind="words"></p>
<button @onclick="Sign">
Sign</button>
<p>@said</p>
<ul>
@foreach (string line
  in Lines()) {
<li>@line</li>
}
</ul>
@code {
  string who = "";
  string words = "";
  string said = "";
  string book =
    "/srv/guests.txt";

  void Sign() {
    if (who == ""
      || words == "") {
      said = "Both, please.";
      return;
    }
    bool kept = File.Append(
      book, who + ": "
      + words + "\n");
    said = kept
      ? "Thank you!"
      : "It was not kept.";
    words = "";
  }
  List<string> Lines() {
    List<string> all =
      new List<string>();
    if (!File.Exists(book)) {
      return all;
    }
    string held =
      File.Read(book);
    foreach (string line
      in held.Split('\n')) {
      if (line != "") {
        all.Insert(0, line);
      }
    }
    return all;
  }
}
```

`book` é onde o arquivo fica guardado. Em um servidor com Frames, escreva um caminho como `"C:/guests.txt"`. O `Insert(0, line)` coloca cada linha no topo, então a mais nova aparece primeiro.

Você não precisa ter medo do que as pessoas escrevem: `@line` escreve tudo como palavras, nunca como HTML, então ninguém consegue colocar um botão próprio na sua página.

## Se algo der errado

> [!PROBLEM] O livro de visitas diz que não guardou.
> A pasta que está em `book` não existe, ou o disco está cheio. Crie a pasta, ou escreva outro caminho.

> [!PROBLEM] O botão diz que a rede não tem esse item, ou que não tem espaço.
> Essas palavras são da própria rede. Olhe o armazenamento do computador onde o site roda: é para lá que os itens vão.

> [!SEE] jsc:blazar_pages, jsc:operations_library, jsc:files_and_file_handles, jsc:styling_a_site
