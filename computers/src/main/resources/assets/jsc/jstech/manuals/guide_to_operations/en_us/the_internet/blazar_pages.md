---
section: the_internet
order: 156
icon: minecraft:writable_book
---
# What a Blazar page can do

Each part of this page adds one thing to a site, with a small page that shows it working. To try one, add a file to the project's Pages folder with Add New Item, type the page, build and open its address. Begin with [](jsc:blazar_sites) if you have no site yet.

## Write a value

`@` writes the value of what follows. Put it in brackets when it is a sum, or when letters come right after it:

```listing
@page "/values"
<p>Items: @Network.Used</p>
<p>Room left:
@(Network.Capacity
  - Network.Used)</p>
<p>Write to steve@@mine</p>
```

`@@` writes a plain `@`.

## Go through a list

```listing
@page "/machines"
<ul>
@foreach (RemoteComputer pc
  in Network.Computers()) {
<li>@pc.Name, @pc.Os</li>
}
</ul>
```

The first word in the brackets is the kind of thing in the list. Write it out, as here: `var` works too, but then a button inside the list cannot know which row it is on.

## Show something only sometimes

```listing
@page "/coal"
@if (Coal() < 64) {
<p>We need coal!</p>
} else {
<p>Coal: @Coal()</p>
}
@code {
  long Coal() {
    return Network
      .Total("coal");
  }
}
```

`@code` holds the page's own Sigma#: its values and what it can do. It writes nothing on the page by itself, and may stand anywhere in the file.

## A button

```listing
@page "/count"
<p>Pressed @times times.</p>
<button @onclick="Press">
Press me</button>
@code {
  int times = 0;
  void Press() {
    times++;
  }
}
```

`@onclick` names what runs when the button is pressed. The press goes to the server, the server runs `Press`, and the page comes back with the new number. Nothing runs in the browser, so this works in the oldest of them.

To tell the method which row a button is on, write the call out: `@onclick="() => Take(row.Item)"`.

## A field to type in

```listing
@page "/hello"
<p>Your name:
<input @bind="name"></p>
<button @onclick="Greet">
Say hello</button>
<p>@said</p>
@code {
  string name = "";
  string said = "";
  void Greet() {
    said = "Hello, "
      + name + "!";
  }
}
```

`@bind` ties the field to `name`. By the time the button's method runs, what was typed is in it. Tie it to an `int` and it arrives as a number, 0 when what was typed is none.

## More pages, and links

Each file with a line `@page` is a page with that address, and an ordinary link takes the visitor there: `<a href="/coal">Coal</a>`.

One page can serve many addresses. What an address says after `?` is read with `Param`:

```listing
@page "/item"
<h1>@Param("name")</h1>
<p>We hold
@Network.Total(
  Param("name"))</p>
```

Open `/item?name=Diamond` and it speaks of diamonds. `Param` gives an empty text when the address says nothing.

## A piece used on many pages

A menu or a card you want on every page goes in a file with no `@page`, such as `Pages/Menu.blz`:

```listing
<div class="bar">
<a href="/">Home</a>
<b>@Here</b>
</div>
@code {
  public string Here = "";
}
```

Any page puts it in by its file's name, and fills in its `public` values: `<Menu Here="Coal" />`. A value worked out goes with an `@`: `<Menu Here="@Title()" />`.

> [!DEFINE] Component
> A .blz file, whether a page of its own or a piece other pages put in.

## Something to do before the page shows

`OnInitialized` runs once for each visitor, before the page is first drawn. It is the place to read a list or count a visit:

```listing
@page "/hits"
<p>You are visitor
number @mine.</p>
@code {
  static int all = 0;
  int mine = 0;
  public override void
    OnInitialized() {
    all++;
    mine = all;
  }
}
```

## Who remembers what

Table: How long a value lasts

| Written | Who has it | Until |
| --- | --- | --- |
| `int mine` | One visitor, on that page | A minute after they leave |
| `static int all` | Every visitor, the same one | The site stops |
| A file, with `File.Write` | Whoever reads it | You delete it |

So a name being typed is an ordinary value, today's visits are `static`, and a guestbook goes in a file ([](jsc:blazar_examples)).

> [!DEFINE] Session
> What the server remembers of one browser: the values of the pages it opened. It is let go a minute after the browser's last request.

You never have to give memory back in a site, as you do with dispose in other Sigma# programs ([](jsc:sigma_dispose)): Blazar lets go of what a page made once it is sent.

## Sigma# of its own

When `@code` grows, move it to a Sigma# file of the project, such as `Shop.sgs`. Every page can use its classes with one line at the top: `@using OurStock`, the project's name ([](jsc:sigma_first_program)).

## If something goes wrong

> [!PROBLEM] The build says a click inside an @foreach cannot keep its row.
> The loop says `var`. Write the kind of thing instead, as in `StockInfo row`.

> [!PROBLEM] The build says @bind takes the name of a field.
> `@bind` takes only a name declared in `@code`, with no brackets, no dot and no sum.

> [!PROBLEM] The build says another component has that name.
> A component goes by its file's name, and two files share it, perhaps in two folders. Rename one.

> [!PROBLEM] What a visitor typed is gone.
> They were away for over a minute, and their session was let go. Keep what matters in a `static` value or in a file.

> [!PROBLEM] The browser says 500 Internal Server Error.
> The page stopped in the middle, for want of an item in a list or a file, say. The site's output says which line ([](jsc:blazar_server)).

> [!SEE] jsc:blazar_sites, jsc:blazar_examples, jsc:sigma_first_program, jsc:styling_a_site
