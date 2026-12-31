# Screens

How J's Core helps a mod draw: screens declared in files and laid out by the Core, styles the player picks for every
screen, layouts whose overlaps a test can catch, themes and skins that give every screen of an era or a system the
same look, text drawn one way everywhere, models the Core puts together, screens drawn into the world, and keys.
Three parts have pages of their own: [UI components](UI_COMPONENTS.md) (buttons, lists, fields), [Fonts](FONTS.md)
and [Motion](MOTION.md). [J's Example](../../example/README.md)'s logbook is a screen declared in a file with no
code of its own: its labels show its menu's values by name, and its one button presses the menu's button.

## Screens declared in files

*Added 2026-10-15.*

A screen is a JSON file in a resource pack, `assets/<mod>/jstech/screens/<name>.json`, that says what the screen
holds and where. The Java keeps only what the screen does. There is no style sheet: how the screen looks is the
style the player picked (below).

```json
{
  "width": 176,
  "root": {"type": "column", "gap": 4, "children": [
    {"type": "title"},
    {"type": "row", "gap": 6, "align": "center", "children": [
      {"type": "slot", "slot": 0},
      {"type": "progress", "bind": "progress", "max": 200, "grow": 1, "height": 8},
      {"type": "slot", "slot": 1}
    ]},
    {"type": "label", "bind": "energy", "format": "screen.mymod.press.energy"},
    {"type": "button", "text": "screen.mymod.press.start", "action": "start"},
    {"type": "inventory"}
  ]}
}
```

The screen of a menu is handed to the game from client setup; the last argument says what the file's names do:

```java
modBus.addListener(RegisterMenuScreensEvent.class, event -> DataScreens.register(event, PRESS_MENU.get(),
        rl("press"), menu -> screen -> screen.onAction("start", () -> START.send(true))));
```

A screen with no menu (an instrument's, a block's settings) opens with `DataScreens.open(rl("probe"), title,
logic)`. The file's namespace is the mod whose style the screen follows.

What a file holds:

- **Boxes that lay others out**: `column`, `row`, `grid` (its `columns` written `"auto"`, `"2fr"` or a width),
  `stack` (one over another), and `panel` and `well`, which draw the style's raised or sunken ground under what they
  hold. Each takes `gap`, `padding` (one number, two or four), `align`, `justify` and, for a row, `wrap`.
- **Components**: `title` (the screen's), `label` (a translation key in `text`, or a value of the menu in `bind`,
  written through the key in `format`), `button` (its `action`, or a `menu_button` the menu answers), `slot` (by its
  place among the menu's slots), `slots` (a run of them, `per_row` to a row), `inventory` (the player's, as the game
  lays it), `progress` (a value of the menu against its `max`), `image` (a sprite), `item` (an item the code hands
  over, shown and not held, in a slot's frame unless `"frame": false`, its tooltip under the pointer), `spacer`,
  `separator`, `checkbox` and `text_field`.
- **On every component**: `id` (what the code and the tests find it by), `width`, `height`, the smallest and largest
  sizes, `grow`, `shrink`, `margin`, `align_self`, `span` in a grid, a `tooltip` key, a `narration` key (the name the
  game's narrator calls a component by that has no words of its own, a switch or a slider), and `visible_if` and
  `enabled_if`, each a value's name.

*Added 2026-10-22.* A component hidden by its `visible_if` gives its room back, and so does all it holds: the rest
close up as if it were not there, and the window takes the height of what it shows, in the middle of the game's
screen, when one comes or goes. A line that says something only sometimes ("Contaminated: wash in a shower") leaves no
hole. A label's `colour` sets its colour over its `tone`: a role of the style by its key (`"red"`, `"amber"`), which
every style makes readable on its grounds; a colour written `#RRGGBB` or `#AARRGGBB`; or the name of a value whose
number is the colour, or whose words are a role's key, so the code picks it from its palette or by what it shows.

A `scale` (*added 2026-10-22*) shows a value along a bar coloured in bands, the marks of its scale and their words
under it, from a `ScaleView.Reading` the code hands over under its `bind`: where the value stands, the bands (each
coloured from its left to its right) and the marks, each a share of the bar. With `"pointer": "fill"` (the default)
the bands are drawn up to the value, how much has built up; with `"pointer": "arrow"` the whole bar is drawn and a
pointer stands at the value. A mark's words that would run into the last ones drawn are left out.

```java
screen.value("dose", () -> new ScaleView.Reading(dose / 10, List.of(new ScaleView.Band(0, 1, GREEN, RED)),
        List.of(new ScaleView.Mark(0.1, "I"), new ScaleView.Mark(0.2, "II")), 0));
```

A kind is named by its short name when it is the Core's (`"button"`), by its id when it is another mod's. A mod
declares its own with `ElementTypes.declare(id, propsCodec, holdsOthers)` and registers what draws it with
`ElementBuilders.register` from client setup. The menu's slots are moved under the frames the file placed, so a slot
and its frame never part; the screen is as tall as what it holds needs.

When the file is read again (a resource pack changed, or in a development run the file was saved), the open screen
is built again from it at once, with no restart. A file that cannot be read says what is wrong in the place of the
screen, and in the log.

*Added 2026-10-22.* The Core's data run writes a JSON schema of these files,
`assets/jscore/jstech/schemas/screen.json`, made from the same codecs the game reads them with: every kind with the
names it takes, what each name holds and which kinds hold others. An editor that knows JSON schemas checks a screen
file as it is written and offers the names: point the file's `"$schema"` at the schema, or map
`**/jstech/screens/*.json` to it in the editor's settings. A mod that declares kinds of its own adds a
`ScreenSchemaProvider` to its data run, and its schema holds the Core's kinds and its own.

A screen declared in a file draws less: its window and what never changes (panels, wells, separators, pictures, slot
frames, the title and words from a translation key) are drawn once into a picture the size of the game's window,
which is laid down again each frame, and only what moves (a bar, a value's words, a button under the pointer) is
drawn over it. The picture is drawn again when the screen is built or laid out again, or the window changes size. A
component of your own says it never changes with `still()`; one shown or usable by a value (`visible_if`,
`enabled_if`), or that would cover something that moves, is drawn each frame as before. A file has no style sheet:
it picks a whole style, a label's tone, a button as the primary one and its containers' room, and the style does
the rest.

## The layout engine

*Added 2026-10-15.*

`FlexLayout` lays a tree of `FlexBox`es out: rows and columns that share their room by `grow`, give it up by `shrink`
down to their smallest sizes, wrap when asked, and put what is left where `justify` says; grids whose columns are
fixed, sized by what they hold, or a share of the rest; stacks laid over each other. Every size is a whole pixel, and
a share is cut by largest remainder, so the parts always add up. It has no game types: the screens declared in files
are laid out with it, and a unit test lays out the same tree.

```java
final FlexBox root = FlexBox.column("root").padding(Insets.of(6)).gap(4)
        .add(FlexBox.leaf("title", text.of("Kiln")).role(Role.TEXT))
        .add(FlexBox.row("slots").gap(2)
                .add(FlexBox.leaf("in", IMeasure.fixed(18, 18)).role(Role.SOLID))
                .add(FlexBox.leaf("bar", IMeasure.fixed(24, 8)).grow(1).role(Role.SOLID))
                .add(FlexBox.leaf("out", IMeasure.fixed(18, 18)).role(Role.SOLID)));
final Placed placed = FlexLayout.layout(root, 176, FlexLayout.preferred(root, 176).height());
assertTrue(placed.guiLayout(176, placed.height()).isClean());
```

`placed.overflows()` names the boxes whose contents need more room than they got, even at their smallest.

## Values the menu shows

*Added 2026-10-15.*

A component of a file binds to a value of its menu by name, and no packet is written for it:

```java
progress = value("progress", () -> press.progress());                       // an int
ready = flag("ready", () -> press.isReady());                               // yes or no
energy = synced("energy", ByteBufCodecs.VAR_LONG, 0L, () -> press.energy()); // anything with a codec
```

`synced` carries a value of any kind its codec writes, a number past what the game's own menu data carries (a short)
included; all the synced values of every menu travel in one payload of the Core's, sent as the menu opens and then
only for the values that changed. `menu.bound("energy")` reads one by name, which is what the file's `bind` does.

## Styles

*Added 2026-10-15.*

Everything a screen declared in a file draws comes from a **style**: the sprites its pieces are cut from, its
colours by role, the font, the spacing, the finish (scanlines, bevels, glass, a head-up display's ticked panels) and
the sound of a press. The player picks it under **This player** in the Core's settings: one for every screen and, if
they want, another for a given mod's, changed at once with a preview. The server imposes nothing.

The styles that come with the Core are **Game** (the default: drawn from the game's own widgets, so a resource pack
that repaints them repaints the Core's too), **J's Tech**, **high contrast**, three for **colour blindness**, and the
**era styles**. A mod sets only the default of its own screens, `Styles.setModDefault(modid, style)`; J's Computers'
computing blocks wear their era's.

A style is a file of a resource pack, `assets/<namespace>/jstech/styles/<name>.json`; a pack replaces one by its name
and adds new ones:

```json
{
  "name": "mypack.style.copper",
  "parent": "jscore:game",
  "colours": {"accent": "#FFB87333", "title": "#FF3B2414"},
  "pieces": {"button": "mypack:widget/copper_button", "slot": {"kind": "flat", "fill": "slot_bg", "edge": "line"}},
  "metrics": {"gap": 5},
  "finish": {"double_bevel": true}
}
```

A piece is a sprite of the GUI atlas, a `slice` of a texture cut in nine, a `tile` laid side by side, `flat` colours
(each a role's key or `#AARRGGBB`), `menu` (the game's own ground of a menu: its panorama or the world, blurred), or
`none`. What a style does not set comes from its `parent`, or from a `palette` it names; the rest is drawn flat in its
colours. The overlap and contrast checks run in every style the game has.

**A menu**, a screen over the whole game rather than a window (the Core's settings screen is one), is drawn with the
style's `menu_ground`, `list_ground` and `separator_footer` pieces, and its text takes the menu's roles (*added
2026-10-15*): `menu_text`, `menu_dim`, `heading` (a group's title), `notice` (what waits for a restart),
`info` (what takes hold on a reload, a link) and `warning` (a rule broken). Each falls back to the window's role of the
same kind (`text`, `dim`, `accent`, `amber`, `accent2`, `red`), so a style made before them still reads.
`Styles.menuSkin(style)` is the skin a component draws through on a menu; `Styles.skin(style)` the one in a window.
Text typed in a field takes `field_text` in every style, through `ISkin.fieldText()`.

What a style does not change: the drawing of a machine's face, which is its mod's art, and the inside of a computer,
whose look is the installed system's skin.

## Screens in code

*Added 2026-10-23.*

A screen the files cannot say, one that draws a machine's own art, is a class. It extends one of the Core's, in
`dev.jstech.core.client.gui.screen`, which already does what every screen does:

- **`CoreContainerScreen<M>`**, for a screen on a menu: it draws the tooltips over everything, `drawSlotFrames`
  frames each slot the menu shows where the menu placed it, `hover` tests the pointer against a rectangle given in
  the screen's own space, and `sendButton` presses the menu's button of an id, which the menu answers on the server.
- **`CoreScreen`**, for a screen with no menu: it draws in `renderContent`, and it does not pause a game played alone,
  so a running machine keeps ticking while it is open.
- **`TabbedScreen`**, a `CoreScreen` with a row of tabs: each `IGuiTab` has a title and draws in the room under the
  row, and is told when it is chosen (`onSelected`) and when another takes over (`onDeselected`).
- **`ModalDialog`**, a Confirm or Cancel asked over the screen it was opened from, which hands back the answer;
  Escape is Cancel.

```java
public final class KilnScreen extends CoreContainerScreen<KilnMenu> {

    public KilnScreen(final KilnMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = KilnLayout.WIDTH;
        this.imageHeight = KilnLayout.HEIGHT;
    }

    @Override
    protected void renderBg(final GuiGraphics graphics, final float partialTick, final int mouseX,
                            final int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);   // the screens' ground, from their palette
        drawSlotFrames(graphics, 0xFF373737, 0xFF8B8B8B);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (hover((int) mouseX, (int) mouseY, 150, 6, 18, 12)) {
            sendButton(KilnMenu.EMPTY);                           // the menu empties the kiln on the server
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
```

The ground of a container screen, the dialog's colours and the tabs' are the palette `jscore:gui/screens`
([Text and colour](TEXT_AND_COLOUR.md)), which a resource pack can change; the frames take the colours the screen
hands them. An example that compiles is J's Computers' Printer screen,
`computers/src/main/java/dev/jstech/computers/client/PrinterScreen.java`, which draws from the layout its menu
places its slots from.

### Naming what a screen draws

*Added 2026-11-21.*

The game's widgets and a file's components are read by name from outside the screen: by an agent through the MCP
server (`screen_tree`, `screen_click`, `screen_drag`, in [Developing](DEVELOPING.md)) and by the tests. What a screen
draws itself in code, a tab, a card or a node of a graph, is only pixels to them unless the screen names it. A screen,
or a widget it holds, does so by implementing `IShownParts`: `shownParts()` gives each part it draws now as a
`ShownPart`, its name, the words a player reads on it, its box in the screen's pixels, the point a click on it lands
at and whether it takes a click now.

```java
public final class KilnScreen extends CoreContainerScreen<KilnMenu> implements IShownParts {

    @Override
    public List<ShownPart> shownParts() {
        // "empty" is clicked and dragged from by that name; its words are what the button reads.
        return List.of(ShownPart.of("empty", "Empty", this.leftPos + 150, this.topPos + 6, 18, 12, true));
    }
}
```

- A **name** is the same for the same thing while the screen is open, as `tab:2` or `card:jsspace:small_airlock`,
  so a recorded step or an agent finds it again.
- The **point** is the box's middle with `ShownPart.of`; a part drawn behind others, as a section of a ship in 3D
  behind its wings, gives with `new ShownPart(...)` a point of it that shows.
- A part shown only **for a moment**, as the places a thing carried can be let go on, is named while it shows: a drag
  by name looks its end up once the button is down.
- A `TabbedScreen` names its tabs for you, `tab:0` first, each by its title. J's Space's Starship Design names all
  it draws, its ship's parts, tabs, cards, tools and the joints a held part snaps to
  (`space/src/main/java/dev/jstech/space/client/shipyard/ShipDesignScreen.java`).

## Layouts you can test

*Added 2026-08-26.*

The commonest faults of a screen are a button over a label, text running off the edge, and a slot frame drawn a
pixel away from the slot. They are invisible to the compiler, and a test cannot see a screen. So the positions of
a screen live in a **layout class**: plain Java, with no game types, that a test can run.

```java
public final class KilnLayout {

    public static final int WIDTH = 176;
    public static final int HEIGHT = 166;

    private KilnLayout() {
    }

    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.slot("input", 56, 35);
        l.slot("output", 116, 35);
        l.box("flame", 81, 38, 14, 14);
        l.text("title", 8, 6, 20, 1.0F);          // up to 20 characters at full size
        l.playerInventory(8, 84);
        return l;
    }
}
```

```java
@Test
void layout_isClean() {
    final GuiLayout layout = KilnLayout.layout();
    assertTrue(layout.isClean(), () -> layout.overlaps() + " " + layout.outOfBounds());
}
```

- `box` and `slot` are solid: two solids may touch but not overlap. `text` is only checked against the edges,
  since a caption over a panel is on purpose. A slot is 18 by 18; `playerInventory` lays the 3 by 9 grid and the
  hotbar.
- The **menu** places its slots from `layout.slotAt("input")` and the **screen** draws the frames from the same
  call ([Content](CONTENT.md#menus)), so a slot and its frame cannot drift apart.
- Test at the smallest size the screen can have, and with the longest text it can show.

## Themes and skins

*Added 2026-06-13.*

A screen of a block (a machine's window) paints through a **theme** of its era. `EraThemes.of(era)` gives it:
colours (panel, slots, lines, accent, text) from a palette a resource pack can change, and a style (scanlines on a
Vintage screen, glass bands on a Transition one, a thin accent line under an Advanced one's headers, an Exa one's
panels framed as a head-up display's, with a tick of the accent at each corner). Bind it while
the screen paints, and draw through `JsTechTheme`:

```java
JsTechTheme.bind(EraThemes.of(HardwareEra.LEGACY));
try {
    JsTechTheme.window(g, leftPos, topPos, imageWidth, imageHeight);
    JsTechTheme.slot(g, leftPos + 55, topPos + 34);
    JsTechTheme.text(g, font, title.getString(), leftPos + 8, topPos + 6, JsTechTheme.text());
} finally {
    JsTechTheme.unbind();
}
```

Inside a computer's screen the look is the system's, not the era's: a **skin** (`ISkin`, in
`dev.jstech.core.api.client`) that J's Computers gives each desktop, so the same button looks like a Frames 95
button on one machine and a flat one on another. Components draw through it and never paint their own chrome.

## Drawing text

*Added 2026-09-05.*

```java
Grounds.fill(g, x, y, x + w, y + h, palette.panel());   // paints the ground, and says what colour it is
Draw.text(g, font, "Ready", x + 4, y + 4, palette.text());
```

All text goes through `Draw.text` (and `Texts.small`, `Texts.clip` for text that must fit a width). It draws
without a shadow: a shadow made small text harder to read. Painting the ground with `Grounds` first tells the Core
what the text sits on, which is how a shadow could come back suiting each ground. The series' own code is tested
never to call the game's `drawString` directly.

`ColorContrast.ratio(text, ground)` gives how readable a colour is on another (1 none, 21 black on white); keep
text at 4.5 or more.

## Models

*Added 2026-10-01.*

Models the Core puts together while the game loads, registered from your client setup:

- `CoreModels.connected(block, IJoinRule.sameBlock(), tiles)`: a block whose faces join their neighbours' into one
  picture (glass, panels), from five tiles: alone, across, upright, inner corner, whole.
- `CoreModels.multipart(block)`: a block that holds several parts its block entity places (the Core wires its own cable block itself; register yours, not that one).
- `GeoLook` with `.geo(look)` on a block: drawn by the Core's models from files laid out as GeckoLib lays them,
  `assets/<mod>/geo/<model>.geo.json` with its texture and animations; `KitBlockEntityRenderer.look(look)` is its
  renderer ([Models](MODELS.md#drawing-a-block)).

## Screens in the world

*Added 2026-10-04.*

A monitor in the world can show a picture drawn with the same calls as a screen: `LiveScreens.ask(key, painter,
width, height, scale, tube, distanceSquared)` gives a texture painted by `painter.paint(graphics, width, height,
partialTick)`, and `LiveScreens.draw(...)` puts it on a face. It is drawn again ten times a second up to 16 blocks
away, twice a second up to 32, and not at all beyond. On the server, `LiveFeed` sends the picture's description
only to the players near it and only when it changed.

A screen in the world answers the crosshair as a screen answers the mouse. The block declares, once for both
sides, which of its faces shows a screen, the part of the face it covers and its pixels, and what a press does:

```java
ScreenTouches.declare(PUMP, new ITouchScreen() {
    public Optional<TouchArea> area(BlockState state, Direction face) {
        return face == state.getValue(FACING) ? Optional.of(TouchArea.whole(96, 48)) : Optional.empty();
    }
    public void pressed(ServerPlayer player, BlockPos pos, Direction face, TouchPress press) {
        if (press.on("start")) {
            PumpBlock.start(player.serverLevel(), pos);
        }
    }
});
```

*Added 2026-10-21.* On the player's game, a `TouchPanel` builds the screen of the Core's components, as a screen on
the monitor is built. The components it adds with a name are the parts a press reaches:

```java
TouchPanel pump = new TouchPanel(MODID);                       // drawn on the window of the mod's style
pump.add(new Label(() -> "PUMP 2", Label.Tone.ACCENT)).setBounds(6, 6, 36, 9);
pump.add("start", new Button(() -> "Start", () -> { })).setBounds(6, 26, 40, 16);
pump.add("stop", new Button(() -> "Stop", () -> { })).setBounds(50, 26, 40, 16);
ScreenTouchClient.targets(PUMP, pump);
// In the block's renderer:
LiveScreen picture = LiveScreens.ask(pos, pump.painter(pos), 96, 48, 2, Tube.COLOUR, distanceSquared);
```

The panel hands its components the pixel under the crosshair as the mouse (`ScreenTouchClient.pointerOn(pos)`), so
the button there lights as it would under the pointer. While the crosshair rests on a named part, the action bar says
what a right click does, in the part's own words and with the key the player uses: "Right click: Start". A right
click there presses the screen instead of using the block or the item in hand. The press carries the part's name
(`TouchPress.target`, `press.on("start")`), and the server checks that the player is near and the pixel is on the
screen before `pressed` hears it. The name is what the player's game says, so check that the part may be pressed now,
as you would a click on a menu's button. A screen painted another way declares its parts with an `ITouchTargets` of
its own.

A face is read as seen from in front of it: across from its left, down from its top, so a face looking north has its
left to the east (`ScreenFace`).

## Keys

*Added 2026-10-01.*

A key is declared once for both sides: the player's game makes the key binding, and the server hears the press.

```java
public static final KeyAction SCAN = KeyActions.declare(KeyAction.builder(rl("scan"), MyTexts.SCAN_KEY)
        .key(GLFW.GLFW_KEY_G)                          // unbound unless given
        .onServer((player, shift) -> Scanner.scan(player)));
```

On the client, `KeyActionsClient.sendsWhen(SCAN, () -> holdsScanner())` sends the press only when it means
something, and `onPress(SCAN, ...)` runs client code instead.

A key a pilot uses at the helm of a moving structure says so with `.atTheHelm()`: while the player sits at a helm it
wins over every other key action on the same key, which does nothing then, so a ship's boost on B is not also a
screen's key on B. *Added 2026-11-02.*

## The keyboard, a controller and the narrator

*Added 2026-10-21.*

Everything on a screen declared in a file can be reached without the mouse, as the game's own screens are: Tab
gives the keyboard to the first component and moves it on in the order the file reads, the arrows move it to the
nearest one that way, and Enter or Space presses a button, ticks a box or turns a switch. A field keeps every key but
Tab and Escape while it has the keyboard, so typing an E does not close the screen; Escape first closes a list that
is open. A component the keyboard reaches is drawn as the pointer resting on it draws it.

The components are handed to the game's screen as its own widgets are (`KeyboardFocus.of(panel)`, each entry added
with `addWidget`), so the game moves the keyboard among them, a controller moves among them the way it moves among
the game's buttons (Controlify does), and the game's narrator reads each in the game's words, in the player's
language: "Press button", "Checkbox: Ready: OFF", "Speed: 40 slider", with how it is used after it. A component's
`narration()` says what the narrator reads; one with no words of its own takes a name from its file's `narration`
key or from `setSpoken`. A screen of your own built from the Core's components hands them over the same way.

## The size of the text

*Added 2026-10-21.*

A player can have the text larger than the GUI scale makes it, in the Core's own settings (`text.size` in
`jstech-accessibility.toml`, "Text size": Normal, Larger or Largest). Each step draws a letter's pixels one screen
pixel larger than the GUI scale does (three screen pixels to a font pixel at GUI scale 2, not two), so the letters
stay sharp; the small font is cut to whole pixels too. What holds the text grows with it, and the icons, the frames,
the slots and the game's own buttons keep the GUI scale:

- **screens declared in files**: every text is measured at the larger size, so the boxes laid out from it grow and
  the rest of the window gives them room;
- **the Core's settings screen**: each row grows with its name;
- **notifications**: each grows to its text.

A screen of your own reads the scale with `TextScale.of(scale)` (`TextScale.factor()` for text of the normal size),
measures with `TextScale.width(skin, font, text, scale)` and draws with `TextScale.draw(...)`, which at the normal
size draws just as the skin does. The manuals keep their own size for now.

A text bound to a value grows after the screen is laid out, as the value changes. When it no longer fits its box,
the screen lays itself out again in the same window, so the text does not run past the window's edge.

## Tools for building a screen

*Added 2026-10-21.*

While developer mode is on ([While you build](DEVELOPING.md#developer-mode)), three tools help you build a screen
declared in a file. It is on in a development run (`runClient`) and off in a packed game, until a player turns it on.

**The inspector.** On an open screen, Ctrl+F12 puts a panel beside it, where the recipe book sits. The panel holds:

- the tree of what the screen is built of: a blue square for what only lays others out, a green one for a component,
  each named by its kind and its `id`;
- the problems found: a text with no translation in one of the series' languages, a component with no words for the
  narrator, an `action` nobody handed over, boxes that overlap, a component past the window;
- buttons that draw the screen at the next GUI scale, in the other language and in each state its code offers.

Over the screen, each box is dashed in its colour and each problem is marked where it is. The pointer on a
component shows its card: its box, what it does or is bound to, its style, when it is drawn again, and its file and
line. Ctrl+C copies the file and line, ready for your editor's "go to file". A problem cut short in the panel is read
whole under the pointer.

The states are the ones your screen's code offers, by name, beside its actions:

```java
DataScreens.register(event, MENU.get(), rl("press"), menu -> screen -> screen
        .onAction("start", () -> START.send(true))
        .preview("jammed", () -> menu.showJammed()));
```

**The editor.** Ctrl+E from the inspector opens the editor on the same screen. Click a component to choose it, drag
it to move it (in a stack by its margin, in a row or a column onto a sibling to take its place), drag its bottom
right corner to resize it. Lines show where the chosen component's edges or middle line up with another's, and a
component moved in a stack is pulled onto them when it comes within three pixels. Its card, beside the screen at
its height, holds only what it has: its name, what it is bound to, and the fields its kind declares (a button's text,
action, menu button and whether it is the primary one), up to six; a list or a table is left to the file. Add...
lists every kind of component; Enter or a click adds the first one where the pointer last was over the screen, in
the deepest component there that holds others. Every change is written to the file in your mod's source at once,
two spaces a level, so the file in git is the one you see; Undo and Redo walk back and forth through the changes.
Snap moves in steps of 1, 2, 4 or 8 pixels, and Alt moves by one. Escape or Done closes the editor.

**A new screen.** Look at a block and type `/jstech screen new`. The new screen names the file after the block, at
`assets/<mod>/jstech/screens/<block>.json`, and starts it from one of:

- a machine's screen with the player's inventory below;
- a screen with no inventory;
- a tab of a screen;
- a HUD element;
- a copy of a screen already there.

A preview beside it shows what each start gives. Create writes the file to your mod's source and opens it with the
editor on it. Its empty face says where Add puts the first component, and that line goes when the first component
takes its place.

## What can go wrong

- **Ctrl+F12 does nothing.** Developer mode is off (in a packed game, until it is turned on in the settings, and on a
  server in the world's settings too), or the screen is not declared in a file.
- **The editor says there is no source folder for your mod.** Your mod is loaded from a jar, not from its project's
  `build/resources/main`, so the run cannot find its `src/main/resources`; a change then holds only until the game
  closes. Run the mod from its own project.
- **A screen shows "No resource pack has the screen" or a line of what is wrong.** Its file is not at
  `assets/<mod>/jstech/screens/<name>.json`, or cannot be read; the line and the log say where.
- **A component shows its kind in brackets.** Nothing on this game draws that kind: the mod that declares it is
  missing on the client, or registers its builder late.
- **A button does nothing.** Its `action` was not handed over with `onAction`; the developer's inspector lists the
  names a file used that nobody handed over.
- **A bound value shows `null`.** The menu binds no value of that name, or binds it after the screen was built.
- **A style shows magenta.** It sets a colour role to nothing, and nothing it builds on sets it; the log names the
  roles.
- **A test passes but the screen overlaps in the game.** The screen draws from numbers of its own instead of its
  layout class; draw from the layout.
- **Text runs past a panel.** The font is wider than the layout thought: give the text fewer characters, or clip it
  with `Texts.clip`.
- **A slot and its frame are a pixel apart.** The menu and the screen read different positions; both read the
  layout.
- **A resource pack's colours do not reach the screen.** The screen reads a palette once into a field instead of
  each time it paints ([Text and colour](TEXT_AND_COLOUR.md)).
