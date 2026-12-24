# Manuals

How a mod on J's Core writes its manual: the book a player opens in the game to learn what each block and item is,
what it is for, how to get it, how to use it, and what can go wrong. The Core draws the book, numbers it, builds its
contents and its index, searches it, and opens it at an item's page when the player holds the manual key over the
item. A mod writes what the pages say.

## The words

- A **manual** is a book with a title, a style it is drawn in, and the chapters it holds.
- A **chapter** is a run of one mod's sections under a title. Every mod has a main chapter, and may write more: each
  is bound into the books that name it, and one chapter can be bound into several books. A **section** groups a
  chapter's entries under a title ("Machines").
- An **entry** is one thing a player can look up, and starts on a page of its own. It is made of **blocks**:
  paragraphs, headings, figures, tables, recipes, numbered steps, warnings, problems and their fixes, words explained,
  links to other entries, and special blocks a mod draws itself.
- A **style** is only data: the colours, one page or two side by side, the size of a page and its columns, the
  fonts, what decorates the pages (a binder's rings, a drawing's grid and frame), the cover, how pages are numbered.

A mod's entries are written once and show in every manual that holds its chapter: its own manual, and the series'
manual that holds every chapter. Everything is numbered as technical manuals are: chapter 3, section 3.2, entry 3.2.6,
Figure 3-9, page 3-14. A set of drawings numbers its entries as drawings instead: JI-102 is the second drawing of the
second section, on as many sheets as it takes.

## The series' manuals

*Added 2026-10-05.*

| Manual | Item | What it holds | How it looks |
| --- | --- | --- | --- |
| Technical Reference | `jscore:technical_reference`, tab J's Core | Every chapter of every mod installed: the series, the Core, J's Computers, J's Industrial. | The navy binder, a tab for each chapter. Handed to each player once, the first time they join a world. |
| Guide to Operations | `jsc:guide_to_operations`, tab J's Computers | J's Computers' chapter. | The beige binder of the early computer manuals, with a cyan band. |
| Plant Drawings | `jsindustrial:plant_drawings`, tab J's Industrial | J's Industrial's chapter. | A slate folder of blueprints: a drawing list, then each machine drawn from three sides on its sheets. |

A chapter opens on two facing pages: its number, its title and what it is about on the left, its sections and the
pages they start on on the right. So it always opens on a left page, a page is left blank before it when it would not.

## Writing a manual in Markdown

*Added 2026-10-22.*

A manual can be written in files of Markdown, the way a README is, one folder for each language, with no Java at
all: the Core's own chapter and the series' are. The files go in your mod's assets:

```
assets/mymod/jstech/manuals/handbook/
    en_us/
        manual.md            the book itself
        chapter.md           the mod's main chapter
        machines.md          a section
        machines/kiln.md     an entry
    pt_br/
        manual.md
        ...
```

`handbook` is the manual's folder: the book `manual.md` declares there is `mymod:handbook`, and any chapter, section
or entry in the folder may be bound into other books too. A player reads the files of their language, and a file their
language lacks in English; changing the game's language reads them again. A resource pack replaces any file by
shipping one at the same place, so a pack rewrites or translates a page with no code. In a development run, saving a
file reads the manuals again at once, as below.

Each file starts with a header between two lines of three dashes, and its title is its first heading of one `#`:

```markdown
---
section: machines
order: 3
icon: mymod:kiln
covers: [mymod:kiln, mymod:kiln_door]
---
# Kiln

## What it is

A machine that fires clay into bricks with energy from [a generator](mymod:generator), with no fuel.

![The kiln, from the front](item:mymod:kiln)

Table: Its numbers

| Property | Value |
| --- | --- |
| Uses | {{mymod:kiln_use}} |
| Model | `KX-1` |

## How to use it

1. Place it.
2. Give it energy.

> [!PROBLEM] It stops halfway.
> It has run out of energy. Give it a generator.

> [!DEFINE] FE
> Forge Energy, the energy every NeoForge mod shares.
```

What the header says depends on what the file is, which its `kind` says (an entry unless it says otherwise):

| Kind | Its header | Its body |
| --- | --- | --- |
| entry | `section` (required), `order`, `icon`, `covers` (the items it is the page of), `covers_family` (a family only your code knows, see below), `shows` (the items on the plate under its title, when they are others), `needs` (the knowledge it needs), and `id` when it is not the mod's id and the file's name | Its blocks |
| `section` | `chapter` (the mod's main chapter unless it says), `order`, `icon`, `code` (the letters a set of drawings numbers it by, or a book numbered by section prints before its folios, below), `tab` (its tab's colour in a book tabbed by section) | Its title alone |
| `chapter` | `order`, `tab` (a palette's id or a colour written `"#AARRGGBB"`), `own_books_only: true` for a chapter the Technical Reference leaves out; the file named `chapter.md` is the mod's main chapter, any other `mymod:<name>` | What it is about, on its opening page |
| `manual` | `style` and `chapters` (required; `[*]` for every chapter), `cover` (its cover's lines), `edition`, `part_number`, `priority`, `icon` | The paragraphs of its "About this manual" |

A name with no namespace (`section: machines`) is your mod's. Lists are written `[a, b]`, and an item holding a comma
is written in double quotes, as a cover's line may be: `cover: ["Frames 95, XP and 7", Second Edition]`. Java still
registers what a player holds: the `ManualItem` that opens the book, and `GuideGifts.giveOnFirstJoin` if it is handed
out. A family of items only your code knows, such as every part a mod adds to a machine, is registered once while the
game loads and named by an entry's `covers_family`:

```java
GuideFamilies.register("mymod:kiln_parts", () -> MyContent.KILN_PARTS.stream()
        .map(part -> BuiltInRegistries.ITEM.getKey(part.asItem()).toString()).toList());
```

A `covers_family` no mod registered covers nothing: the page still reads, and the fault is told with the file's others.

### The blocks in Markdown

Each form of Markdown is a block of the manual:

| Markdown | Block |
| --- | --- |
| A paragraph; its lines are joined | A paragraph. Links `[words](target)`, keys `[[Ctrl]]` and values `{{mymod:value}}` read as in [Links inside a sentence](#links-inside-a-sentence) and [Figures read from your mod](#figures-read-from-your-mod). Bold, emphasis and code marks are taken off: a manual's styles write every word of a sentence alike. |
| `## A heading` (any level but the first `#`) | A heading. The five parts are headings like any other, `## What it is` in English and in another language its own words. |
| `1.` a numbered list | Numbered steps. |
| `-` a list | A paragraph for each item, after a bullet. |
| A list whose first item opens with a box, `- [ ] Rocket ... on pad` | A checklist: each line a box to tick, its number, what to look at and, past a row of dots, what it should be. Three dots or more part the two; a line without them has its words alone. `[!]` in place of `[ ]` marks a line the manual's last revision changed, with a bar in the margin. |
| `Table: caption` on its own line, then a table | A numbered table; its first row is its heads. A cell written as code, `` `KX-1` ``, is kept as it is written; several pieces of code in one cell, `` `inb`, `outb` ``, are kept as one, without their marks. A sentence names it by its number with `{{table}}` or `{{table:-1}}` ([What does not fit floats](#what-does-not-fit-floats)). |
| `![caption](item:mymod:kiln)` alone on its line | The item's figure. |
| `![caption](mymod:gui/guide/cutaway "120x80")` | A picture of a texture, at that size; `"0x80"` takes the column's width, and `"64x32 frames=8 ticks=2"` is a picture that moves. |
| `> a quote` | A note. |
| `> [!WARNING]` (or `IMPORTANT`), `> [!CAUTION]`, `> [!NOTE]` (or `TIP`) | A warning, for what does harm; a caution, in a colour of its own, for what stops a thing from working; a note. |
| `> [!PROBLEM] what goes wrong` and the fix under it | A problem and its fix; problems one after another are one list. |
| `> [!DEFINE] a word` and what it means under it | A word explained, which goes into the glossary. |
| `> [!SEE] mymod:generator, mymod:press` | "See" with those entries. |
| `<!-- column -->`, `<!-- page -->` | The next column, the next page. Any other comment is left out. |
| A fence of a language, ```` ```java Kiln.java ```` | A listing of code, under its file's name. |
| A fence named for a block, its lines a name, a colon and a value | That block, below. |
| A fence named for any block whose body is JSON | The block as a manual's JSON file writes it, for a scene and anything with no shorter form. |

The fences named for a block:

````markdown
```recipes
type: mymod:firing
making: mymod:brick
```

```multiblock
id: mymod:coke_oven
caption: The coke oven, built
height: 120
```

```table
source: mymod:cable_reach
caption: How far each cable reaches
heads: Cable | Reach
```

```session
look: mymod:guide/terminal/dos
title: MC-DOS 6.22
prompt: C:\>
> dir
 Directory of C:\
```

```scene
{"height": 120, "caption": "The kiln in place", "blocks": [{"x": 0, "y": 0, "z": 0, "state": "mymod:kiln"}]}
```

```card
title: Leaving a world 1/2
[ ] On the pad: tower beside, hoses on
[!] Ignition: engines lit, deluge to steam
```
````

A `card` is a card bound on rings, as the checklists a crew wore on their cuff were: a bar with its `title`, then a
step a line, each a box, the step's name, a colon and what it is, ruled one from the next; `[!]` marks a step the
revision changed, with a clip on the card's edge. A card counts its steps on from the cards before it in the entry,
so a run of cards reads 1 to 3, then 4 to 6.

`structure` is as `multiblock`, of a structure saved with the structure block; `command` takes the `id` of a command's
page; `plan` takes a `caption`, then `part: mymod:kiln | The kiln` and `optional: A second one`; `views` takes the
`item`, then `callout: 1 front 8 4 | The display`; `custom kind height` and `drawing kind height caption` hold their
data as JSON. In a session a line after `>` is typed at the prompt and any other is the answer; `yaw`, `pitch` and
`zoom` turn a scene's view. A file that says something wrong is named in the log with its line, and what it says
right still opens.

## Writing a chapter in Java

*Added 2026-10-05.*

A manual can be declared in Java instead, and the data generation writes its files; J's Industrial is written so.

```java
public final class MyGuide {

    private static final ModGuide GUIDE = MyContent.CONTENT.guide();

    static {
        GUIDE.chapter().titled("My Mod").order(40).tab("mymod:guide/tab")
                .about("Kilns and ovens that fire clay with energy.").register();
    }

    public static final ModGuide.SectionRef MACHINES = GUIDE.section("machines").titled("Machines")
            .icon(() -> MyContent.KILN).register();

    static {
        GUIDE.page("kiln", MACHINES).titled("Kiln").icon(() -> MyContent.KILN).covers(() -> MyContent.KILN)
                .whatItIs("A machine that fires clay into bricks with energy.")
                .whatItIsFor("Making bricks faster than a furnace, with no fuel.")
                .figure(() -> MyContent.KILN, "The kiln, from the front")
                .table("Its numbers")
                .amount("Uses", KilnBlockEntity.FE_PER_TICK, "FE/t")
                .amount("Holds", KilnBlockEntity.CAPACITY, "FE")
                .property("Fits", "Anywhere a block fits")
                .howToGetIt("From the creative menu, My Mod tab.")
                .howToUseIt("Place it.", "Give it energy.", "Put clay in its left slot.")
                .recipes("mymod:firing")
                .whatCanGoWrong("It stops halfway.", "It has run out of energy. Give it a generator.")
                .define("FE", "Forge Energy, the energy every NeoForge mod shares.")
                .seeAlso("mymod:generator")
                .register();
    }

    private MyGuide() {
    }

    public static void declare() {
        // Loading the class declares it.
    }
}
```

Call `MyGuide.declare()` from your mod's constructor, before your content registers. The data generation then
writes the files a manual is read from, under `assets/mymod/guide/`, and every sentence to your English language
file, under keys made from the entry and the part (`mymod.guide.kiln.what`). Translate those keys like any other.

A chapter's `about` is the paragraph on its opening page. The series' chapters stand in this order: the series 0,
the Core 10, J's Computers 20, J's Industrial 30; an addon picks an order after them. Sections and entries share one
set of ids, so a section and an entry cannot both be `mymod:kilns`: the declaration stops and says so.

### More chapters, more books

*Added 2026-10-11.*

A mod with a lot to explain writes more than one chapter, and more than one book. The main chapter, declared with
`chapter()`, is named by your mod's id (`mymod`); any other, declared with `chapter("path")`, is `mymod:path`. A
section says which chapter it sits in with `in(...)`; without it, it sits in the main one.

```java
// A chapter written for one book only: the series' Technical Reference leaves it out.
public static final GuideChapter SHELL = GUIDE.chapter("shell").titled("The Shell").order(50)
        .about("Typing commands, and what each one does.").ownBooksOnly().register();

public static final ModGuide.SectionRef COMMANDS = GUIDE.section("commands").titled("Commands")
        .icon(() -> MyContent.TERMINAL).in(SHELL).register();

// Two books bind it, each in its own order; the first also binds the main chapter after it.
GUIDE.manual("handbook").titled("The Handbook").style(CoreGuide.BINDER).chapters(SHELL.id(), "mymod").register();
GUIDE.manual("pocket_guide").titled("Pocket Guide").style(CoreGuide.BINDER).chapters(SHELL.id()).register();
```

A book prints the chapters it names in the order it names them, and numbers them by that order: the same chapter is
chapter 1 of one book and chapter 4 of another, and its entries' numbers follow. A chapter declared with
`ownBooksOnly()` stays out of the manuals that hold every chapter, such as the Technical Reference; leave it out for
a chapter everyone should find there.

### The five parts, or running text

An entry is written in one of two forms. The Core's chapter and J's Industrial's drawings follow the same five
parts, in this order, each with its own method that puts the part's heading before its words:

1. `whatItIs`: what the thing is, from zero.
2. `whatItIsFor`: why a player would want it.
3. `howToGetIt`: where it comes from.
4. `howToUseIt`: numbered steps.
5. `whatCanGoWrong`: each problem as a player sees it, then its fix.

A player who knows the thing skips to the table or to what can go wrong; one who does not reads it from the top.

*Added 2026-10-06.* J's Computers' chapter is a guide instead: it explains the idea before the part, in
`paragraph`s and `subheading`s, the way a person tells it, and ends an entry with
`ifSomethingGoesWrong(problem, fix, ...)`, the same problems and fixes under "If something goes wrong". Pick the
form that suits your chapter and keep to it in every entry.

Explain a word where an entry first uses it, with `define`: the index lists every such word with its page.

*Added 2026-10-11.* Every word explained with `define` also goes into the manual's glossary, printed between its last
chapter and its index on pages numbered GL-1, GL-2: alphabetical under its letter, each word with the page that
explains it and what it means set in under it. A word too long for its line goes on under itself, whole, with its
page on the last line, and what a word means runs on to the next page only with two lines of it at least on either
side. In every other entry, the first time a sentence uses a word the glossary holds, the word is drawn as a link to
the entry that explains it, so a reader meeting it there is one click away from what it means. A word is found whole
and whatever its case, the longest first ("network engine" before "network"); words already in a link and the words
an entry explains itself are left alone. The contents end with a line leading to the glossary. A manual whose
entries explain no word has none.

*Added 2026-10-11.* `GuideProse` holds running text to rules a machine can see, for your mod's tests:
`speaksToTheReader(text)` (an explanation says "you"), `bareNumbers(sentence)` (a number with nothing after it saying
what it measures or counts, such as the 4 of "it holds 4."; numbers in names, brackets, links, keys and figures read
from your mod are left alone), and `usedBeforeExplained(contents, words)` (a word used in an entry printed before the
one that explains it). `wordsOf(entry, words)` gives an entry's running text to check. The series holds each of its
books to all three once the book is written to them.

### Links inside a sentence

*Added 2026-10-06.*

Any sentence of an entry (a paragraph, a step, a note, a warning, a fix, a definition) can lead to another page in
its own words. Write the words in square brackets and the target after them in round ones:

```java
.paragraph("Every disk is counted in items of its era; [the eras](mymod:eras) explain why.")
.paragraph("Give it energy first ([](mymod:generator)).")
```

The first reads "the eras (2.1.4)", the second "(2.3.1)": the words and the number, or the number alone, drawn as a
link the reader clicks. The number is the one the target has in the manual being read, so the same sentence is
right in your own manual and in one holding every chapter. A target that manual does not hold but another book does
reads as its words and that book, "the shell (in The Handbook)", and a click opens that book at the target
(*added 2026-10-11*); a target no book holds reads as its words alone. A target is an entry or a section
(`namespace:path`) or a chapter (its id: the mod's id for the main chapter). A translation keeps the brackets and the
target and translates the words. Read as text, in a help program, a link is written as its words
and number, and the entry lists every page it led to under "See also" at its end.

*Added 2026-10-11.* A key of the keyboard is written between double brackets and drawn as a key, its name never
broken: `"To save, press [[Ctrl]]+[[S]]."` Read as text it is the key's name in single brackets, "[Ctrl]+[S]". A
translation may rename a key as a keyboard of its language names it.

### The plate under the title

*Added 2026-10-06.*

On a binder's page the items an entry talks about stand on a plate under its title, at their own size: the ones it
is the page of, or the ones `shows(item...)` names when they are others, such as every part of a first computer on
the page that builds one. A row holds what fits the column (eight on the Core's binder); a family longer than that
turns over to its next row every two seconds. The pointer on an item shows its tooltip, and a click on one whose
page is another entry goes there. A set of drawings has no plate, since its views show the machine. Read as text, the
plate is a line, "Items: ...", naming the first eight and how many more.

### Pictures

*Added 2026-10-06.*

A picture is numbered with the figures ("Figure 3-2.") and captioned like them, and comes two ways:

- `picture(texture, width, height, caption)`: an image your mod ships, a texture `namespace:path` under
  `textures/`, drawn at that size (a width of 0 takes the column's).
- `drawing(kind, height, json, caption)`: a drawing a renderer of yours makes as the page is shown, registered like a
  special block's (below). The picture then never falls behind what it shows and reads in the reader's language:
  J's Computers draws its firmware's real screens this way, `drawing("jsc:firmware", 97, "{\"look\":\"uefi\"}", ...)`.
- `animation(texture, width, height, frames, frameTicks, caption)` (*added 2026-10-21*): a picture that moves, as an
  animated texture of the game does. The texture holds `frames` pictures one under the other, each `width` by
  `height` as drawn, and each is shown for `frameTicks` ticks in turn, from the first again after the last. A player
  who asked for less movement sees its first frame, still. Its file is a `picture` with `"frames"` and
  `"frame_ticks"`.

### The other blocks

| Method | What it adds |
| --- | --- |
| `paragraph(english)`, `subheading(english)` | Running text, and a heading of the entry's own. |
| `figure(item, caption)` | The item drawn large in a frame, numbered "Figure 3-9." |
| `table(caption)`, then `amount(label, value, unit)`, `property(label, words)`, `fixed(label, data)` | A numbered table of properties, headed "Property" and "Value". An amount is read from your code and written in the reader's way ("12,000 FE"); words are translated; fixed values (a model number) are not. |
| `table(caption, heads...)`, then `row(cells...)` | A numbered table with heads of its own ("Command", "What it does"), a cell a column in each row: `GuideCell.words(english)`, `GuideCell.words(sharedKey)`, `GuideCell.code(text)` or `GuideCell.amount(value, unit)`. See [Tables](#tables). |
| `tableFrom(source, caption, heads...)` | A numbered table whose rows your mod gives as the manual is laid out. See [Figures read from your mod](#figures-read-from-your-mod). |
| `command(source)` | A command's page, read from the command as the manual is laid out. See [Commands](#commands). |
| `scene(caption, height)`, then `place(...)`, `view(...)`, `layers()`, `balloon(...)` | A scene of blocks drawn as the game draws them, which the reader turns and brings nearer, numbered with the figures. See [Scenes](#scenes). |
| `multiblock(caption, id, height)` | A multiblock drawn as a scene peeled layer by layer, laid out from the multiblock in force. See [A multiblock as a scene](#a-multiblock-as-a-scene). |
| `listing(name, lines...)`, `listingIn(language, name, lines...)` | A numbered listing of code ("Listing 3-4."), headed by its file's name, its lines numbered and coloured by its language, with a Copy button. See [Listings of code](#listings-of-code). |
| `session(look, title)`, then `typed(prompt, text)`, `answer(lines...)` | A session at a terminal, in the colours of the terminal's palette, under its name: what was typed after each prompt and what the system answered. See [Sessions at a terminal](#sessions-at-a-terminal). |
| `recipes(type)`, `recipes(type, making)` | Every recipe of a type the world holds, or those making one item, with the time and energy over the arrow. |
| `steps(english...)` | Numbered steps of the entry's own. |
| `warning(english)` | A warning in a box. |
| `caution(english)` | A caution in a box of its own colour: what stops a thing from working, where a warning is for harm. |
| `checklist(lines...)` | A checklist, each line `"Rocket ... on pad"` as in Markdown, `"[!] ..."` for a changed one. |
| `card(title, steps...)` | A card on rings, each step `"Ignition: engines lit"` as in Markdown, counting on from the cards before it. |
| `seeAlso(entries...)` | "See 3.2.2 and 3.4.3", each number a link. |
| `note(english)` | A line set apart in the style's accent: what to read next, a hint. |
| `views(block)`, then `callout(number, view, u, v, english)` | The block from above, the front and the side, with the width of one block under the front. Each callout is a numbered balloon pointing at a place of one face (`u`, `v` in the face's sixteen pixels), and a line of the legend under the views. |
| `plan(caption)`, then `planPart(block, english)`, `planOptional(english)` | Blocks seen from above side by side as they are to be placed, each named under it; an optional place is outlined in dots. |
| `nextColumn()`, `nextPage()` | On a page of two columns, what follows starts in the next column, or on the next page (the next sheet of a drawing). A page of one column runs straight on. |
| `custom(kind, height, json)` | A special block your mod draws (below). |
| `picture(texture, width, height, caption)`, `drawing(kind, height, json, caption)` | A numbered picture: an image, or a drawing your mod's renderer makes (above). |
| `shows(item...)` | The items on the plate under the title, when they are others than those the entry is the page of. |
| `ifSomethingGoesWrong(problem, fix, ...)` | The end of an entry in running text: each problem, then its fix. |

`covers(item)` says which items this entry is the page of: holding the manual key over one of them opens here.
`coversAll(family)` does the same for a whole family, read when the files are written, so a part added to the family
later is the page of the entry with nothing more to write:

```java
.coversAll(() -> MyContent.CONTENT.declaredItems().stream().map(DeferredItem::get)
        .filter(item -> item instanceof KilnPartItem).map(ItemLike.class::cast).toList())
```

A block is drawn in its views and plans from the faces of its model: the top, the side facing north, and the side
facing east. A style that traces blocks draws those faces as line work, an outline and every edge where one shade
meets another; any other draws them as they look.

### Tables

*Added 2026-10-11.*

```java
.table("Commands for files", "Command", "What it does")
.row(GuideCell.code("dir"), GuideCell.words("Lists what is in the folder you are in."))
.row(GuideCell.code("del"), GuideCell.words("Deletes a file."))
```

A table is laid out to fit the page, never the other way round:

- Words are written small and a column of nothing but data (code and amounts) in the style's code font, one cell a
  character, so its figures line up. A cell wraps between words only: every column is at least as wide as its longest
  word, and the room left over goes where it makes the table shortest: a column whose cells wrap most takes from one
  whose cells have room to spare (*changed 2026-12-24*).
- When the columns cannot stand side by side (their longest words are wider together than the page, or a column of
  words would be left narrower than about nine letters), each row is laid out under the one before it instead: its
  first cell in the heading's colour across the whole table, then each further cell set in under it beside its
  column's head (*changed 2026-12-24*; a table of two columns, whose second needs no telling, writes it without the
  head). A table of error codes with what each says, means and how to fix it reads this way. The heads take two
  fifths of the width, or a half, or three fifths, whichever makes the table shortest, and never the room a cell's
  longest word needs.
- A row's words stand as far from the rule over them as from the one under, and so do a head's from the edges of its
  box (*changed 2026-12-24*).
- Before a table is stacked, a column of code may break its words after a dot, a bracket or a comma, as a printed
  reference breaks a long name (*changed 2026-12-10*): `CraftRouter.Named(name)` beside what it does is written
  `CraftRouter.` over `Named(name)`, and both columns stand side by side, as long as every column of words that wraps
  keeps about thirteen letters; narrower, the rows stay stacked. A table that stands side by side with its words
  whole keeps them whole.
- A table that does not fit the room left on its page parts at the foot when three of its rows fit there and three
  go on, or two on either side when it would leave near a third of the column empty (*changed 2026-12-24*), as a
  printed table does: its caption is said again with "(continued)" and its head
  over the rest. A shorter one moves on to the next page whole. A table taller than a page runs on the same way; a row
  taller than a page is cut between two of its lines rather than run past the page's foot.

#### Where a page parts

*Added 2026-12-24.*

- A paragraph never leaves its first line alone at the foot of a page, nor sends its last alone to the next.
- A problem's title goes with the first lines of its answer, and an explained word with the first lines of what it
  means.
- A row of a table is cut between two of its lines when moving it whole would leave more than a third of the column
  empty.
- The names under a recipe's slots are all said or none is, wrapped between words, so a row of them never says one
  thing and leaves out the next.
- A picture has a fine edge round it, as a scene and a listing have, so one that is pale at its sides still ends where
  it ends.

#### What does not fit floats

*Added 2026-12-10.*

A table or a figure (a picture, a scene, a listing, a session, a multiblock) that moves on whole would leave the room
under it empty. When running text comes after it in its entry and fits that room whole, that text fills it instead,
and the table or the figure opens the next column or page, as a printed book floats its figures. Text that would be
cut round the table or the figure stays after it; where near a third of the column would stand empty for it, a
paragraph parts between two of its sentences and numbered steps between two of them, never inside one
(*changed 2026-12-24*). Tables and figures one after another
float together and keep their order. One that a heading heads, or that a sentence ending in a colon introduces,
reads on from it, so it moves on with them and does not float. A set of drawings keeps every view on its sheet.

Since a table may then stand after words that come after it in the file, a sentence never says "the table below":
it names the table by its number. `{{table}}` is written as the entry's next table ("Table 3-7"), `{{table:+2}}` as
the one after that, `{{table:-1}}` as the table before the sentence and `{{table:-2}}` as the one before that, in
the reader's language and in a help program's text alike. A table the entry does not have is printed as written,
braces and all, so the slip is seen.

Keep a table to what a reader looks up. Two or three columns read best; long explanations belong in the text, or in a
table that will stack.

A word wider than any room a table has for it (a stacked row's first cell, or a cell beside its head) is cut where
the room ends, and the laid-out book lists it in `GuideBook.cut()`. The test mod lays every book of every mod and
keeps that list empty, with nothing drawn under a page's foot and no page left empty between two that are not.

### Listings of code

*Added 2026-10-11.*

```java
.listing("Hello.sgs", "using System.IO.*;", "", "namespace Hello;", "", "class Program {",
        "  static void Main() {", "    Console.PrintLine(\"Hello, world!\");", "  }", "}")
```

A listing is printed in the code font on a paper of its own, under a strip with its number, its file's name and a
Copy button that puts the whole code on the clipboard, which the game's editors paste. Its lines are numbered; a line
too long for the page goes on under itself, set in two places, unnumbered, broken after a space or an opening bracket
and never inside a word. A listing that fits on a page moves on whole, unless
that leaves half the column empty (*changed 2026-12-24*); a longer one runs on under its strip, marked
"(continued)". A click on a listing opens it over the whole book with no line broken (the wheel scrolls it down, and
across with Shift), with Copy and Close.

The listing is coloured by its language: the extension of its file's name, or the language `listingIn` names. A
language the game compiles colours itself, as its editors colour it; another registers how it is coloured, while the
game loads, with `GuideHighlighters.register("iql", lines -> GuideCode.runs(lines, spans))`, the spans saying which
characters are keywords, names, quoted text, numbers or comments. Code reads the same in every language and is not
translated.

### Sessions at a terminal

*Added 2026-10-11.*

```java
.session("jsc:guide/terminal/dos", "MC-DOS 6.22")
.typed("C:\\>", "sgsc Hello.sgs").answer("Hello.sgs: 0 errors")
.typed("C:\\>", "sigma run Hello.asm").answer("Hello, world!")
```

A session shows a terminal as the system draws it, so a reader knows the screen when they meet it: the terminal's
name on a strip, then each line in the code font, the prompt, what was typed and what the system said each in the
terminal's own colour. A line too long for the page goes on at the next row's first character, as a terminal wraps
it. The colours are a palette of the `GuidePalettes.Terminal` kind (`ground`, `text`, `prompt`, `typed`) a mod
declares for each of its terminals; J's Computers declares `jsc:guide/terminal/dos`, `bash`, `zsh` and `sh`, and a
session naming no palette the game knows takes the Core's `jscore:guide/terminal`. What a terminal prints is the same
in every language and is not translated.

### Figures read from your mod

*Added 2026-10-11.*

A number written into a sentence by hand goes out of date the day the code changes. Say instead where the manual reads
it, with `GuideFacts`, while the game loads, and name it in the sentence by its id between double braces:

```java
GuideFacts.value("mymod:memory_slots", () -> new GuideBlock.GuideValue.Amount(PcSpec.MEMORY_SLOTS, ""));
GuideFacts.rows("mymod:cable_reach", () -> CableTier.all().stream().map(tier -> new GuideBlock.TableRow(List.of(
        new GuideBlock.GuideValue.Words(tier.nameKey()), new GuideBlock.GuideValue.Amount(tier.reach(), "m"))))
        .toList());

.paragraph("It takes up to " + GuideFacts.token("mymod:memory_slots") + " memory modules.")
.tableFrom("mymod:cable_reach", "How far each cable reaches", "Cable", "Reach")
```

The value is written the reader's way as the page is laid out ("12,000 FE"), and a translation keeps the braces where
its own language puts the figure. A table read from a source holds no rows in its file: its mod gives them each time a
manual is laid out, so a part another mod adds to the family, or a setting the player changed, is in the next book
opened. A row of the wrong number of cells is left out, with a line in the log; a name no mod registered is printed
as written, braces and all, so it is seen and fixed. The answers are asked for in the player's game: register from the
client's setup anything only the client knows.

A cell a source gives may also be `GuideBlock.GuideValue.Said`, words your mod says as a `Text` (a `TextKey`'s
sentence, or a literal): it is put in the reader's language as the page is laid out. Only a source answers with
these; a manual's files never hold one.

### Scenes

*Added 2026-10-11.*

```java
.scene("A furnace and a chest on grass. Drag them to see them from behind.", 90)
.place(0, 0, 0, () -> Blocks.GRASS_BLOCK)
.place(1, 0, 0, () -> Blocks.GRASS_BLOCK)
.place(0, 1, 0, () -> Blocks.FURNACE, "facing=south,lit=true", "")
.place(1, 1, 0, () -> Blocks.CHEST, "facing=south", "{Items:[{Slot:0b,id:\"minecraft:diamond\",count:1}]}")
.view(-30, 25, 1)
.layers()
.balloon(1, GuideBlock.ScenePart.of(0, 1, 0).box(0, 0, 15, 16, 16, 16), "The furnace's front",
        "It glows while it burns")
.balloon(2, GuideBlock.ScenePart.of(1, 1, 0), "A chest")
```

A scene is blocks in a grid (up to 128 each way, room for a whole building), drawn on the page as the game draws them
in a world: each block's model shaded by the blocks round it, and each block entity through its renderer, the Core's
models among them, in full light. The blocks' meshes are built once and kept on the graphics card until another layer
or step is shown, so a scene of thousands of blocks turns as smoothly as a few. `place` puts a block at a place of the grid (across, up, and back towards the north), in the
state its properties give, with what its block entity holds written as a compound tag; both may be empty.

The reader drags the scene to turn it (across turns it round, up and down tilts it), turns the wheel over it to bring
it nearer or send it farther, within limits, and presses Reset on the strip under it to go back to how the book
shows it. `view(yaw, pitch, zoom)` sets that: turned by no degrees the scene is seen from its south side, head on; a
positive tilt looks down on it; a zoom of 1 fits the whole scene, turned any way, in its frame. On the page a scene
always stands whole in its frame, whatever zoom its view asks for, with room round it for its balloons, and the reader
brings it nearer from there (*changed 2026-12-24*). The frame is as tall as the scene needs in the column's width, up
to the height you give, so a low scene has no empty frame over and under it. A scene declared with
`layers()` has two more buttons on its strip, which hide its top layer or show the next, to see inside a multiblock.

Each balloon is numbered and pinned to a part: a whole block (`ScenePart.of(x, y, z)`), or a box inside one in its
sixteen pixels each way (`box(...)`), such as the tray of a drive. It stands at the frame's side nearer its part,
with a line to the part's middle, and its line of the legend under the scene says what the part is. The pointer on a
balloon, or on its line of the legend, outlines the part and lights both, and its tooltip adds the second sentence
given, such as what to do with the part. The legend is set in two columns when every line of it fits half the
column, and it stands on its scene's page.

A scene is drawn into a picture of its own only when it is turned, brought nearer, peeled, or shown at another size,
so a page holding one costs nothing frame to frame. Read as text, in a help program, a scene is its numbered caption
and the list of its balloons. A block's state or data the game cannot read is drawn as air, with a line in the log;
the test mod checks every scene every mod declares for that.

#### A multiblock as a scene

*Added 2026-10-16.*

A multiblock is not placed block by block: its page names it, and the scene is laid out when the manual is read, from
the multiblock in force, so a data pack's change to it shows there, and one declared as data has its scene with no
blocks written:

```java
.multiblock("The coke oven. Peel it to see its inside.", rl("coke_oven"), 120)
```

Every place shows its first block (a tag's place, the tag's first block), and the terminal stands in its place
when its block is known ([Multiblocks](MULTIBLOCKS.md#showing-a-multiblock-before-it-is-built)). The scene may always
be peeled layer by layer and has no balloons. Where the multiblock is not installed, or is bigger than a scene's grid,
the figure is left out and the next one takes its number. Its file is
`{"type": "multiblock", "multiblock": "mymod:coke_oven", "caption": "...", "height": 120}`, with a `view` as a
scene's.

#### A scene step by step

*Added 2026-10-21.*

```java
.scene("A furnace and a chest put on grass in three steps.", 90)
.place(0, 0, 0, () -> Blocks.GRASS_BLOCK)
.step("Put a furnace on the grass")
.place(0, 1, 0, () -> Blocks.FURNACE, "facing=south", "")
.step("Put a chest beside it", 60)
.place(1, 1, 0, () -> Blocks.CHEST, "facing=south", "")
.step("Take the furnace away")
.take(0, 1, 0)
```

A scene with steps explains how something is built, one step at a time. What is placed before the first `step` is
what the scene starts with; each `step` begins a step, the blocks placed after it are put in by that step, and `take`
empties a place in it. The step's sentence stands over the picture ("2 of 3: Put a chest beside it"), and under it
runs a timeline: the step before, play and pause, the next step, and a mark for each step, which goes there when it is
clicked. Played, each step shows for two seconds, or the ticks given. Read as text, each step is a numbered line
under the scene's caption.

Every scene has an **In world** button on its strip, while something shows multiblocks in the world (J's Core's
Structure Projector does): the step shown, or the whole scene, stands as ghosts in front of the reader, and a second
click takes it away. In a scene's file, the steps are `"steps": [{"text": "...", "put": [...], "take": [{"x": 0,
"y": 1, "z": 0}], "ticks": 40}]`, each block put written as a block of `"blocks"` is.

#### A structure saved with the structure block

*Added 2026-10-21.*

```java
.structure("A hut, saved with the structure block.", rl("hut"), 100)
```

A building you saved with the game's structure block is a scene of its own: ship the saved file in your mod's assets
as `assets/<namespace>/jstech/structures/<path>.nbt`, and name it. It is read as the manual is opened, so a resource
pack can change it, and it may be peeled layer by layer. Where its file is missing, or it is bigger than a scene's
grid, the figure is left out. Its file is `{"type": "structure", "structure": "mymod:hut", "caption": "...",
"height": 100}`.

#### A figure drawn more than one way

*Added 2026-10-23.*

```java
.modes("Diagram", "3D")
.drawing("mymod:wiring", 100, wiring, "The kiln's wiring")
.scene("The kiln's wiring, as its blocks", 70)
.place(0, 0, 0, () -> MyContent.GENERATOR)
.place(1, 0, 0, () -> MyContent.KILN, "facing=south", "")
```

One figure can be drawn more than one way: a diagram and the scene of its blocks, a section of the ground in lines
and in colours. `modes` takes the switch's words, and the next as many figures (a figure, a picture or a drawing, a
scene, a multiblock or a structure) are its ways, in the same order. The switch stands over the figure, at the
column's right, the way shown filled in; a click on a word shows that way, and the first is shown first. Every way
stands where the first does, in the room the tallest takes, and the figure keeps one number whichever is shown.
Read as text, it is its number, then each way's word and caption; the search finds the words of every way. Its file
is `{"type": "modes", "labels": ["...", "..."], "ways": [{"type": "picture", ...}, {"type": "scene", ...}]}`, and in
Markdown a `modes` fence holds that JSON.

### Commands

*Added 2026-10-11.*

A mod whose computers run commands writes what each command is once, on the command, and the manual prints the
command's page from it, so the book and the command's own help at a prompt never disagree. Register each command's
page with `GuideFacts.command`, as a `GuideCommand` answered from the command, and print it in an entry with
`command(source)`:

```java
GuideFacts.command("mymod:command/scan", () -> new GuideCommand("scan", Text.literal("list what is near"),
        Text.literal("[radius]"), List.of(MyTexts.SCAN_ABOUT.text()),
        List.of(new GuideCommand.Option("-a", MyTexts.SCAN_ALL.text())),
        List.of(new GuideCommand.Example("scan 16", MyTexts.SCAN_16.text())),
        List.of(Text.literal("ScanOS 2")), List.of("probe")));

.command("mymod:command/scan")
```

The page reads, in this order: what the command is for, as a sentence; "How to type it", its name and what it takes
in the code font; what it does, a paragraph each; "Options" and "Examples", each a table of what is typed beside what
it does, laid out as any table is but with no caption or number of its own; "Runs on" and the systems; and "Read
next", each command named leading to the page of it this manual holds. A source no mod registered prints a line
saying the page is missing, so the gap is seen and mended. Read as text, in a help program, the page is the same
parts as paragraphs, a line of code and two tables.

J's Computers registers a page for every command of every system, under `jsc:command/<family>/<name>` (the family
of systems: `mc_dos`, `mc_net`, `frames`, `linux`, `unix`, `freebsd`), and for every verb of a live install medium
under `jsc:command/live/<name>`; `CommandGuidePages.id(Platform.MC_DOS, "dir")` writes one. Its pages are made of
what the command says about itself, the same words `man`, `help` and `/?` print, and name every system that has the
command, with the package to install first where one is needed. A command an addon registers with `CliCommands`
gets its page the same way.

### What an entry needs

*Added 2026-10-21.*

```java
.needs(rl("steam_power"))
```

An entry about something its reader's team cannot do yet names the knowledge it needs
([Progression](PROGRESSION.md)). Until the team knows it, the contents say "not yet" beside the entry, and the entry
is still there to read: a manual hides nothing. Its file has `"needs": "mymod:steam_power"`.

## Writing a manual

*Added 2026-10-05.*

```java
GUIDE.manual("handbook").titled("My Mod Handbook")
        .cover("My Mod", "Reference Library")
        .edition("First Edition")
        .partNumber("MM-0001")
        .style(CoreGuide.BINDER)
        .chapters("mymod")                      // the chapters' ids, in print order; "*" for every chapter of every mod
        .about("This handbook holds everything My Mod adds.")
        .icon("mymod:gui/guide/cover_mark")      // a 32 by 32 texture printed on the cover
        .priority(5)
        .register();
```

The cover prints the first of its `cover` lines bold and the others small, the title large, and the edition under
it; an edition may hold `%s`, which is the number of sheets the manual has ("Set A - Sheets 1 to %s"). The part
number stands at the foot of a binder's cover as "Part No. MM-0001". The Technical Reference, which holds every
chapter, has priority 100; the series' own manuals 50. A book has a tab for each chapter it holds; a manual holding
every chapter has a tab for each mod instead, which opens the mod's first chapter, so a mod with many chapters does
not crowd the edge.

Give the player an item that opens it: a `ManualItem`, declared like any item,
`CONTENT.item("handbook", props -> new ManualItem(props, "mymod:handbook"))`. To hand it to each player once, the
first time they join a world, call `GuideGifts.giveOnFirstJoin("mymod:handbook", MyContent.HANDBOOK)` while the game
loads: it goes into the first free place above the hotbar, and the world keeps who was given it.

When several manuals hold an item's entry, the manual key opens one that names the item's chapter before one that
holds every chapter, so a mod's item opens in the mod's own manual when it has one, and in the Technical Reference
when it has not. Among manuals alike, it opens the one with the highest `priority`.

*Added 2026-10-11.* Some items stand for different things from stack to stack, such as an installation disc that
holds one system or another. Say which entry a given stack is the page of with `GuidePages.byStack`, while the game
loads; the manual key over that stack opens that entry, in the book that holds it, and a stack you answer nothing
for (an empty id) opens its item's own page:

```java
GuidePages.byStack(MyContent.INSTALL_DISC.get(), stack -> "mymod:install_" + MyDiscs.systemOn(stack));
```

## Styles

*Added 2026-10-05.*

The Core brings one style, `jscore:binder`: two cream pages side by side in navy vinyl covers with three rings
through them, the chapter tabs at the right edge, code and figures in the small terminal font, pages numbered by
chapter. A style is a
file, `assets/<namespace>/guide/styles/<path>.json`, so a resource pack can replace it and a mod can bring its own.
Two helpers make the usual ones in code:

- `CoreGuide.binder(palette, band)`: a binder in your palette. With `band`, its words stand on the cover itself and a
  stripe of the band's colour crosses its foot (J's Computers' beige Guide to Operations); without, they stand on a
  pasted label (the navy Technical Reference).
- `CoreGuide.drawings(palette, prefix)`: a folder of drawings. One wide sheet at a time in two columns, the grid, the
  frame with its zones numbered along the top and lettered down the side, the title block in the corner (the set, the
  drawing's title, its number, which sheet of how many, its revision), headings in capitals, notes lettered small,
  blocks traced as line work, and each entry a drawing numbered after `prefix` (J's Industrial's Plant Drawings).
- `CoreGuide.book(palette, make, parts)`: a bound book with a binder's pages, made as `make` says and with its cover
  drawn from `parts` (see [How a book is made](#how-a-book-is-made) and [A book's cover](#a-books-cover); J's
  Computers' books of the systems and the languages).

```json
{
  "palette": "jsindustrial:guide/drawings",
  "pages": { "spread": false, "width": 340, "height": 201, "margin": 15, "columns": 2 },
  "decor": { "grid": true, "frame": true, "title_block": true, "upper_headings": true, "traced": true,
             "plain_numbers": true, "small_text": true },
  "cover": { "kind": "folder", "label": true, "band": true },
  "code_font": "jscore:fixed_5x8",
  "folios": "drawing",
  "drawing_prefix": "JI"
}
```

- `palette` names a declared palette ([Text and colour](TEXT_AND_COLOUR.md)) of the `GuidePalettes.Binder` kind,
  whose roles colour the book: `cover`, `coverEdge`, `paper`, `gutter`, `ink`, `faint`, `heading`, `link`, `rule`,
  `shade`, `highlight`, `ring`, `label`, `labelInk`, `tab`, `tabInk`, `warning`, `accent` (notes, what can go wrong,
  a link pointed at on a drawing), `number` (the numbers of steps and balloons), `band`, `grid`, `spine`,
  `coverLine` (the cover's first line), and a listing's `codePaper`, `codeHead` (its strip), `codeKeyword`,
  `codeName`, `codeText`, `codeNumber`, `codeComment` and `codeCopied` (its Copy button once it has copied).
  `colours` sets any of them outright, so a style needs no code at all.
- `pages`: two at a time or one, their size, the margin, and how many columns the text runs in.
- `decor`: a binder's `rings`; a drawing's `grid`, `frame` and `title_block`; `upper_headings`; `traced` blocks;
  `plain_numbers` for steps without a full stop; `small_text` for notes lettered small. Three more dress a book as a
  mission's documents were (`GuideStyle.Decor.missionDocument()` turns them on with the rings, capitals and plain
  numbers): `boxed_heads`, a page's head ruled into boxes, the manual and its edition over a left page and the
  section and the folio over a right one, and the folio and the chapter at its foot; `headed_notices`, a warning or
  a caution under a bar of its colour with its word in it, on a pale ground; and `short_figures`, "Fig. 1-1".
- Five roles a palette may leave out are drawn as the role each stands in for when it does: `caution` (the accent),
  `cautionPaper` and `warningPaper` (the highlight), `card` for a card's bar (the heading) and `mark` for its rule
  and a changed step's clip (the warning). A style sets them in `colours`.
- `cover`: a `binder` with its spine, rivets and tabs, or a `folder` with the edges of its sheets showing; on a
  `label` or not; with a `band` or not.
- `body_font` and `code_font`: the fonts the running text, and the code and figures, are written in; empty for the
  game's own. The code font is drawn at its own size, so it should be a small one with lines no taller than eight
  pixels, as `jscore:fixed_5x8` is.
- `folios` is `chapter_page` (3-14), `sequential` (1, 2, 3) or `drawing` (JI-102, with `drawing_prefix`). A set of
  drawings opens with its drawing list in place of contents, each section's drawings under its title, the manual's
  `about` lines as the notes under it, and has no index pages: its search still finds every entry by name. A section
  numbers its drawings by its place, in hundreds, unless it has letters of its own, as a real set numbers each
  discipline's sheets: `GUIDE.section("power").titled("Power").code("EL")` makes its drawings JI-EL-001, JI-EL-002,
  and the drawing list is sheet zero of the first section (JI-GN-000). A section with no drawing yet is not shown.
- `folios` may also be `section_page`, as a mission's book numbered its pages: `LO 2-3` is page three of section 2,
  whose letters are LO. Its sections are then counted through the whole book and its entries by their section
  alone (2.3); a page of no section with letters is numbered by its chapter.
- A chapter's tab takes its colour from the chapter's `tab`: a palette's id whose role `tab` it is, or a colour
  written `#AARRGGBB`.
- `hold_bar` is the bar that fills while the manual key is held over an item this manual opens: `plain` (a thin bar
  in the series' accent, the default), `blocks` (blue blocks lighting one after another in a dark, rimmed track, as
  a desktop of the 2000s loaded; J's Computers) or `hazard` (black and yellow stripes, as a machine's guard is
  marked; J's Industrial). In code, `CoreGuide.binder(...).withHoldBar(GuideStyle.HoldBar.BLOCKS)`. Its colours are
  the palette `jscore:guide/hold_bar`.

### How a book is made

*Added 2026-10-11.*

A binder is one way to hold pages together; a manual can be bound as the books of its time were. `make` says how,
and a style that leaves it out is made the way its `decor` says: rings when `rings` is on, glued pages with tabs when
it is off, so every style written before it keeps its looks.

```json
"make": { "binding": "wire", "board": "kraft", "paper": "graph", "marks": "flags",
          "colours": ["#FFF6E27A", "#FFF2A6C0", "#FF9FDCAE"], "ribbon": false }
```

- `binding`: `rings` (a binder's three rings through the pages), `glued` (a paperback's spine, the pages darkening a
  little into it), `sewn` (a hardback sewn in sections, the pages curving deeper into the gutter) or `wire` (a coil
  down the middle, each loop through its own hole, as a notebook is bound).
- `board`: what the boards are covered in, seen round the pages of the open book in the palette's `cover` colour:
  `plain`, `cloth` (a hardback's fine weave) or `kraft` (a notebook's flecked card).
- `paper`: `plain`, or `graph` (squared paper in the palette's `grid` colour, with a red margin line, the role
  `margin`, down the outer side of each page).
- `marks`: how the reader finds a chapter. `tabs` stand out past the cover, as a binder's do; `thumb` prints a
  block for each chapter down the right page's edge, the open one widest, as a reference book's thumb index; `flags`
  are paper flags stuck under the pages' edge, the open one reaching furthest onto the page; `section_tabs` are a
  binder's tabs, one for each section rather than each chapter, every one lettered with its section's code and in its
  section's colour, `GUIDE.section("launch").code("LO").tab("#FFD52B23")` or `tab: "#FFD52B23"` in a section's
  Markdown file.
- `colours`: the colours of the thumb index's blocks or of the flags, one chapter after another and round again,
  each a role of the palette or a colour written `#AARRGGBB`. Without them each mark takes its chapter's colour; with
  them a chapter bound in several books takes each book's colours.
- `ribbon`: a bookmark ribbon sewn into the spine, in the palette's `ribbon` colour. It lies across the spread the
  reader left the book open at, and hangs out under the book everywhere else.

In code: `CoreGuide.binder(...).withMake(new GuideStyle.Make(GuideStyle.Binding.SEWN, GuideStyle.Board.CLOTH,
GuideStyle.Paper.PLAIN, GuideStyle.Marks.THUMB, List.of(GuideStyle.HEADING, "#FFB23A2A"), true))`.

### A book's cover

A `binder` and a `folder` draw their own covers. A `book` cover is drawn from the parts it lists, each over the ones
before it, on a board in the palette's `cover` colour, so a manual can be dressed as a press of its time dressed
theirs with nothing but data:

```json
"cover": { "kind": "book", "parts": [
  { "kind": "fill", "x": 12, "y": 0, "width": 12, "height": 218, "colour": "spine" },
  { "kind": "image", "x": 26, "y": 26, "width": 20, "height": 20, "image": "mymod:gui/splash/mark" },
  { "kind": "bold", "x": 26, "y": 70, "width": 140, "line": 1, "scale": 2.5, "colour": "heading" },
  { "kind": "stamp", "x": 84, "y": 150, "width": 80, "height": 26, "line": 3, "turn": -6, "colour": "#FFB3261E" }
]}
```

A part's `x` and `y` are counted from the cover's top left corner, in the screen's pixels: the closed book is 180
wide and as tall as its pages. Its `colour` is a role of the style's palette, or a colour written `#AARRGGBB`.

- `fill`, `frame` and `plate`: a rectangle filled, outlined, or raised with a lit and a shaded edge.
- `image`: a texture, `<namespace>:<path>` under `textures/`, stretched over the part.
- `words`, `bold`, `small`, `small_bold`, `centred`, `centred_small` and `code`: one of the manual's `cover` lines,
  `line` from 1, in the reader's language, wrapped in the part's `width` at its `scale`; the centred ones stand on
  the part's middle, and `code` is written in the style's code font.
- `centred_code` and `right_code`: a cover line typed in the style's code font on one line, centred in the part's
  `width` or set against its right edge, as a typed cover lines up its title and its revision.
- `stamp`: a rubber stamp's frame, turned `turn` degrees, with its line in bold inside it.
- `cloth`, `kraft`, `wire` and `holes`: a material over the part. A cloth's weave, kraft card's flecks (scattered
  the same way each time, so the cover does not shimmer), a wire coil's loops down a spine, or the holes punched in
  the board for them, one to each loop.

## A special block

*Added 2026-10-05.*

For a block the ready ones do not cover (a multiblock turning in three dimensions, a chart), register a renderer on
the client through the API, and name its kind in an entry:

```java
// client setup
GuideBlockRenderers.register(ResourceLocation.fromNamespaceAndPath("mymod", "structure"),
        (graphics, font, x, y, width, height, data, mouseX, mouseY) -> drawStructure(graphics, x, y, data));

// the entry
.custom("mymod:structure", 80, "{\"structure\":\"mymod:furnace\"}")
```

The page keeps the room and hands your renderer the JSON as a tag. A game without your mod leaves the room blank, and
the manual still opens. The same renderer draws a `drawing` picture of its kind, given the column's width and the
picture's height.

## Reading a manual as text

*Added 2026-10-06.*

A help program, or a viewer at a terminal, shows a manual as text rather than as pages. `ManualReader` reads one
that way, from the same declarations, so nothing is written twice:

```java
ManualReader reader = new ManualReader(manual, library.contentsOf(manual), words);
reader.tree();                        // chapters, sections and entries, numbered as on paper ("3.2.6")
reader.article("mymod:press");        // the entry: headings, paragraphs, steps, tables, links
reader.find("press");                 // an entry by its id's last part, its number or its title
reader.search("steam pressure");      // the entries holding every word
reader.index();                       // titles and explained words, alphabetically
```

`words` is the `IGuideText` that puts the keys in the reader's language, as the binder's screen does, and names items
with `itemName`. An article's pieces are a sealed set (`Parts`, `Heading`, `Paragraph`, `Item`, `Term`, `Table`,
`Code`, `Picture`, `Recipes`, `Links`), so a viewer handles each one and the compiler says when a new one comes.
Figures and tables keep their chapter's numbers ("Table 3-7"); a block seen from three sides becomes its picture and
its legend, a plan its parts, a scene its caption and the list of its balloons, a listing or a session at a terminal
the lines it holds, a key its name in brackets ("[Ctrl]"), and a page break or a special block is left out. J's
Computers reads the manuals this way in its help programs.

*Added 2026-10-11.* `TextTable.shape(heads, rows, room, gap, least, measure)` lays a table out for a reader that
writes in lines, whatever its letters measure (a terminal's characters, a window's pixels): its columns side by side
when they fit, each as wide as its longest word at least and its cells wrapped between words, or else each row set
out under the one before, each further cell after its column's head. Each line holds cells with where they start and
what they are (a head, the first cell of a row, another cell), and `padded()` writes a line for letters of one
width. `reader.commandPage(source)` names the entry printing a command's page read from that source, which a
system's help shows for the command in place of the page made of its words alone.

## What a player does with it

- Using the manual item opens it at its cover the first time; after that, at the page it was closed at, the game
  closed and opened in between. The page is that copy's own (*changed 2026-12-24*): two copies of one manual keep
  their places apart, and a copy of another world opens at its own cover. A copy is numbered in its reader's hands or
  at a lectern (the component `jscore:manual_copy`, given by the server), and each client keeps where every copy was
  left, by its number, in `jstech/manuals.json` in the game's folder. A click on the cover opens it to its contents.
- The arrows, the arrow keys, Page Up and Page Down and the mouse wheel turn the pages; Home goes to the contents.
- A line of the contents, a number after "See", a link in a sentence, a line of the search and a chapter's tab each
  go to their page; so does an item on the plate under an entry's title whose page is another.
- The top edge holds four buttons: the contents, Back and Forward at its left, the search at its right. Back returns
  to where the reader jumped from (a link, a tab, the contents, a line of the search), and so do the mouse's back
  button and Backspace; Forward comes back again. Turning pages one by one leaves no mark. Each book keeps its own way
  back while the game runs.
- Every control lights and is framed under the pointer, sinks while it is held, and fades when it leads nowhere;
  the pointer turns into a hand over whatever takes a click, a link's paper lights behind it, and the game's tooltip
  says where Back and Forward lead. A button's mark is drawn in whichever of the page's ink and the label's colour
  reads better on the style's cover, which a test checks for every style the series has.
- A manual sounds like a book of the game: its page turns whatever turned it, it is heard opening and laid down when
  it closes, and its buttons and tabs click as the game's buttons do. The sounds are the game's own, played in the
  Manuals channel of the Sound Mixer, so a player can turn the books down apart from everything else.
- The magnifier turns the left page into a search of the whole manual that finds as the player types: the titles and
  explained words of the index first, then every entry whose pages hold the words, with the line they were found on,
  then the recipes the pages show that make what was typed ("Recipe") and those it goes into ("Used in"), each with
  what it makes and what works it; the count says how many are pages, recipes and uses. The right page shows where
  the first thing found stands.
- The ribbon button beside the search opens the list of bookmarks: each with its colour, what it marks and its page,
  a click going there and a right click taking it off; "+ Mark this page" hangs a ribbon of the colour the fewest
  wear over the page shown, up to eight in a book. A right click on a page writes a note in its margin, on yellow
  paper, kept as the player typed it (Enter or a click elsewhere keeps it; nothing written takes it off). Bookmarks,
  notes and the entries seen are the player's own, kept in `jstech/manual_marks.json` in the game's folder, each by
  where its page stands in its entry, so they stay on their words in another language or resource pack. Bookmarks and
  notes belong to the copy they were made in, the entries seen to the manual whatever its copy (*changed
  2026-12-24*).
- The contents say "NEW" beside an entry that came into the book since the player last read it (the first time a
  manual is opened, all it holds is what the player finds there), and "not yet" beside one their team cannot do yet;
  a chapter's tab holding something new has a gold dot.
- With JEI or EMI installed, holding the manual key over an item in the viewer's list, its bookmarks or its recipe
  screen opens the item's page, and a manual opened from the viewer's recipe screen goes back to it when it is
  closed; a click on a recipe in a page opens it in the viewer (on a slot, the recipes of what is in it), and closing
  the viewer comes back to the page.
- Holding **M** (the player can change it, "Open Its Page in the Manual") for a moment over an item in any inventory,
  or with the item in hand, opens the manual at its page. While it is held a bar fills in the item's tooltip, from one
  side to the other, or under the crosshair, in the look of the manual it opens. The key has to be let go before it
  opens a page again.
  An item with a page says so at the foot of its tooltip: "Hold [M] to open its page in the manual".
- On a computer of J's Computers, every system's help reads the same manuals beside its own commands.
- The sheet button beside the ribbon tears a copy of the page on the left out of the book: a Torn Sheet goes into the
  player's inventory, or at their feet, and the manual keeps its page. In an item frame the sheet shows its page,
  filling the frame as a map does, in the reader's language and as their resource packs lay it out; its tooltip says
  which manual and which page it came from. A sheet whose page no manual holds any longer is a plain item in the
  frame, and a scene on a framed page is left out.
- A manual used on an empty lectern is laid on it, as the game's books are, and anyone who uses the lectern then
  reads the manual, with a strip under it saying where the lectern is, Take, which puts the manual in their
  inventory, and Close. Breaking the lectern drops the manual.
- The first time a player picks up an item a manual explains, a quiet notification says the manual has its page
  ("In the manual: ..."), and a click on it while the chat is open opens there. Each item is told of once, the game
  keeping which in `jstech/manual_tips.json`. In the player's own settings (`jstech-manuals.toml`), "Tip when an item
  is first picked up" turns it off, and "Tips in creative too" brings it in creative as well, where items are taken
  from the menu rather than picked up (off at first); the tips are a kind of notification of their own that can be
  silenced like any other.

## Writing while the game runs

*Added 2026-10-21.*

In a development run, saving a file under a namespace's `guide/` or `jstech/manuals/` reads the manuals alone again,
at once, without every resource ([Developing](DEVELOPING.md)); a manual open lays itself out anew and its reader
stays on the page they were reading, found by where it stands in its entry, though the pages before it moved. A file
that cannot be read is named in the log, and the rest of the manuals still open.

## The manual as a website

*Added 2026-10-21.*

`/jstech manual site <manual>`, typed on a player's game, writes the manual as a website of plain files into the
game's folder, under `jstech/manual_sites/`, and the chat names the folder with a link that opens its front page:

- `index.html`, the front page: the manual's title, a search box and the contents, each entry a link to its page.
- `entries/<namespace>/<path>.html`, a page an entry: its number and title, its headings, paragraphs, steps, words
  explained, tables, listings, captions and links, its recipes as lines ("Block of Iron, made from Iron Ingot, Coal
  (Test Press)"), and the entries before and after it.
- `style.css`, a plain page like paper that follows the reader's light or dark setting, and `search.js`, every
  entry's words with its recipes', so the search finds the entries holding every word typed with no server.

It is written in the player's language, with the recipes of the world they are in, so a server's modpack can put its
manual online as it plays. `GuideSite.files(reader, text, recipes, language)` builds the same files from a
`ManualReader`, for a tool of your own; a test builds it with no game at all.

## What can go wrong

- **The manual does not open.** Its file or its style's file is missing or cannot be read: the log names the file.
  Run the data generation.
- **A manual names "air" and the data generation stops.** A block with no item was named as an icon, a figure or an
  item an entry covers. Name the block's item, or another item.
- **An entry is missing from a manual.** Its section is missing, or the manual does not hold its chapter: a book
  holds only the chapters it names, and a section without `in(...)` sits in the mod's main chapter.
- **A chapter shows in the Technical Reference though it was written for one book.** Declare it `ownBooksOnly()`.
- **A "See" link shows a path instead of a number.** The entry it names is in no chapter of this manual, nor of any
  other book.
- **The manual key does nothing over an item.** No entry `covers` it, or the key is bound to something else.
- **A drawing runs on to a sheet with a line or two.** Its text is longer than its column: shorten it, or move a
  `nextColumn` or `nextPage` so each sheet holds what it was written for. A translation that runs longer simply goes
  on to the next sheet.
- **The declaration stops on an id named twice.** A section and an entry share an id; rename one.
- **A Markdown file is left out, or one of its blocks is.** The log names the file and the line: it has no title (a
  first heading of one `#`), an entry names no `section`, a manual no `style` or `chapters`, two files give the same
  id, or a fence or an alert does not say what it needs.
- **A page shows in English in another language.** The language's folder has no file of that page; it is read in
  English until it has.
