---
section: the_internet
order: 157
icon: minecraft:emerald
---
# Blazar pages to copy

Three whole pages, each ready to type into a file of its own in the project's Pages folder. They use only what [](jsc:blazar_pages) teaches, so they are good to read too, and to change.

## A shop with a search

It lists what your network holds, finds an item by a piece of its name, and brings 16 of it when somebody presses the button:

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

`Look` fills the list and is also what the page does first, so it opens with something on it. It stops at 40 rows: a network may hold thousands, and a page that long is slow to read and to send. `Operations.Pull` is the same Operation as a SELECT, and its items go to the storage of the computer the site runs on ([](jsc:operations_library)).

> [!WARNING] Whoever opens the page can press the button, and it does what your network lets the server do. Think twice before a federated network can reach it.

## A board for the wall

The machines of the network and the work under way, for a screen by the door:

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

A page says how things stood when it was asked for. Reload it to look again.

## A guestbook that lasts

What is written here goes in a file, so it is still there after the site, the server or the world starts again:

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

`book` is where the file is kept. On a server with Frames, write a path such as `"C:/guests.txt"`. `Insert(0, line)` puts each line at the top, so the newest comes first.

You need not fear what people write: `@line` writes it as words, never as HTML, so nobody can put a button of their own on your page.

## If something goes wrong

> [!PROBLEM] The guestbook says it was not kept.
> The folder in `book` is not there, or the disk is full. Make the folder, or write another path.

> [!PROBLEM] The button says the network has no such item, or no room.
> Those are the network's own words. Look at the storage of the computer the site runs on: the items go there.

> [!SEE] jsc:blazar_pages, jsc:operations_library, jsc:files_and_file_handles, jsc:styling_a_site
