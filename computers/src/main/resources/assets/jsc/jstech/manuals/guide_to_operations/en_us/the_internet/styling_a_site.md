---
section: the_internet
order: 158
icon: jsc:advanced_touch_monitor
---
# How a site looks

A page with no style is drawn as its browser draws any page: words, blue links and boxes with thin edges. With a style, your site chooses its own colours, spaces, columns and pictures. This page shows how to write one for a Blazar site ([](jsc:blazar_sites)). The ready-made sites come with theirs, which you can open and change ([](jsc:websites)).

> [!DEFINE] Style sheet
> A file ending in .css that says how the parts of a page look, one rule after another.

## A first style sheet

A new Blazar Web App already has one, called Site.css. A page asks for it with a line of its own, near its top:

```listing
<link rel="stylesheet" href="/Site.css">
<div class="card">
<h1>Our stock</h1>
<p>Straight from the mine.</p>
</div>
```

And this is a sheet for it. Each rule names what it is for, and says how it looks between the braces:

```listing
body {
    margin: 0;
    background: #f5f5f7;
}
.card {
    background: white;
    border: 1px solid #e2e2e7;
    padding: 14px;
    width: 240px;
}
.card h1 {
    font-size: 20px;
    color: #0071e3;
}
```

You can also write rules in the page itself, between `<style>` and `</style>`, or give a single thing its look with `style="color: red"`.

In Virtual Studio, open Site.css from the Solution Explorer. Each line that gives a colour shows a sample of it, and beside the code stands a preview of one of your pages, which changes as you type ([](jsc:virtual_studio)).

## What a rule is for

Table: Who a rule speaks to

| Written | Means |
| --- | --- |
| `p` | Every paragraph. Any tag's name works: `h1`, `td`, `button`. |
| `.card` | Everything written with `class="card"`. |
| `#top` | The one thing written with `id="top"`. |
| `.card h1` | A heading anywhere inside a card. |
| `ul > li` | An item right inside a list. |
| `h1, h2` | Both. |
| `tr:nth-child(even)` | Every other row of a table. `odd` and `first-child` work too. |

When two rules say different things of one part, the one that names it more closely wins: an id over a class, and a class over a tag. Between equals, the later one wins.

## What a rule can say

Table: Colours, text and boxes

| Line | What it does |
| --- | --- |
| `color: #0071e3` | The colour of the text. A name such as `orange` works, and so does `rgb(0, 113, 227)`. |
| `background: #ffffff` | The colour behind it. |
| `background: linear-gradient(#5a7a3a, #3a5a22)` | A gradient, from the top down. Start it with `to right,` to run it across. |
| `background: url(/stars.pix)` | A picture behind it, repeated. Add `background-size: cover` to stretch one over the whole box. |
| `border: 1px solid #cccccc` | A line round it. `border-top` and the others draw one side. |
| `padding: 8px 14px` | The room inside it, round what it holds. |
| `margin: 0 auto` | The room outside it. `auto` on both sides puts it in the middle. |
| `width: 50%`, `max-width: 900px` | How wide it is, its border and its padding counted in. |
| `height: 40px`, `min-height: 40px` | How tall it is. |
| `font-size: 14px`, `font-weight: bold` | The size and the weight of the text. `16px` is the usual size. |
| `text-align: center` | Where the text stands. |
| `text-decoration: none` | Takes the line from under a link. |
| `text-shadow: 1px 1px #333333` | A shadow under the letters. |
| `display: none` | Hides it. |

Boxes stand one under another. These lines put them beside each other:

Table: Things side by side

| Line | What it does |
| --- | --- |
| `display: flex` | Puts what is inside in a row. |
| `flex: 1` | On something in the row: it takes a share of the room left. |
| `gap: 10px` | The room between them. |
| `flex-wrap: wrap` | Goes on in a row below when there is no more room. |
| `justify-content: space-between` | Where they stand along the row. `center` and `flex-end` work too. |
| `align-items: center` | Where they stand up and down in it. |
| `display: grid` and `grid-template-columns: repeat(3, 1fr)` | Three columns as wide as each other. |
| `display: inline-block` | A small box that stands in a line of text. |

A page in a window as wide as the desktop has about a thousand of these pixels. A telephone has about three hundred, so prefer rows that wrap to widths that are fixed.

## Pictures

A picture's address says where it comes from:

Table: Where a picture comes from

| Address | The picture |
| --- | --- |
| `item:minecraft:diamond` | An item, as the inventory shows it. |
| `block:minecraft:bricks` | A block's face. |
| `/logo.pix` | A picture file of your site. |

Draw a .pix file in Paint and save it in the project's folder. In Virtual Studio, add it to the project with Add Existing Item. The site serves its style sheets and its pictures by their names alone, so two files of one site cannot share a name.

## What each browser knows

Browsers learned to draw pages little by little, and each one shows what its time knew. Your page stays readable in all of them.

Table: Browsers and style

| Browser | What it draws |
| --- | --- |
| Mosaik | Words, pictures, sizes and where things stand. No colour, and no style sheet. |
| Netscope Navigator, Internet Expedition | Also the colours of the old tags, coloured tables and a picture repeated behind the page. No style sheet. |
| Fireferret, Chromo, Safaro, Ledge, and telephones | Everything on this page. |

To give colour to a page for the older two, write it in the tags, as people did then. Steve's Home Page, the Overworld Portal and the Miners Board are written so:

Table: Colour in the tags

| Written | What it does |
| --- | --- |
| `<body bgcolor="#000018" background="stars.pix" text="#ffffff" link="#50c0ff">` | The page's colour, its picture, its text and its links. |
| `<font color="#ff5050" size="5">` | Colour and size of the words inside, up to `</font>`. Sizes go from 1 to 7, and 3 is the usual one. |
| `<center>` | Puts what is inside in the middle, up to `</center>`. |
| `<table width="100%" border="1" cellpadding="4">` | How wide a table is, its lines, and the room in its cells. |
| `<td bgcolor="#eef2fa" width="120" align="right">` | A cell's colour, its width and where its words stand. |
| `<hr src="rainbow.pix">`, `<ul src="item:minecraft:redstone">` | A line drawn with a picture, and a list whose marks are one. |

## If something goes wrong

> [!PROBLEM] The page has no style at all.
> Check the `<link>` line and that Site.css is in the project, then build the site again. In Mosaik, Netscope and Internet Expedition that is how it should be: they read no style sheet.

> [!PROBLEM] One rule does nothing.
> Look for a missing `;` on the line above it, or a brace never closed. A line the browser does not know is passed over and the rest is read.

> [!PROBLEM] A picture shows as an empty box with words.
> Its address is wrong, or the file is not in the project. The words are the ones in its `alt`.

> [!PROBLEM] The build says another file of the site is called the same.
> The site serves files by their names alone. Rename one of the two.

> [!PROBLEM] I set up a ready-made site long ago and it is still plain.
> Run its Setup again on the same folder. It writes the site anew with its look, and keeps what your visitors wrote.

> [!SEE] jsc:blazar_sites, jsc:websites, jsc:browsers, jsc:virtual_studio
