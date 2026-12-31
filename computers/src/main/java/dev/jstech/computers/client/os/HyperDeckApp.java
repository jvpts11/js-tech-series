/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.desktop.HyperDeckPayload;
import dev.jstech.computers.os.hyper.HyperScript;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextArea;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * HyperDeck, Quince's stacks of cards (computers/docs/design/programs.md): Home with the stacks and the user level,
 * and the Item Catalog, a card for each item the network holds with its count, a note of the player's own, and the
 * Order more button, whose script reads the count and asks the network to craft what is short. At the Scripting level
 * the button's script opens to be written; it runs in HyperDeck's language.
 */
@PaletteHolder
@TextHolder
public final class HyperDeckApp implements IDesktopApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final Map<String, String> notes = new HashMap<>();
    private List<HyperDeckPayload.Item> items = List.of();
    private boolean home = true;
    private int card;
    private int level = SCRIPTING_LEVEL;
    /* The window a script is written in, and the script on it. */
    private final Panel editor = new Panel();
    private final TextArea script;
    private boolean editing;
    private boolean noting;
    /* The note as it is written on the card in front, and whose card that is. */
    private final TypedText note = new TypedText(MOST_NOTED);
    private String noteOf = "";
    private String answer = "";
    private boolean finding;
    private final TypedText findText = new TypedText(MOST_SOUGHT);
    /* Whether this window asked for a craft and the network has not said what came of it. */
    private boolean ordering;
    /* When the script or a note was last written in and not yet put on the disk, or 0 with nothing to put there. */
    private long changedAt;
    private final Every refresh = new Every(REFRESH_MS);
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("hyperdeck");
    private final ProgramMenus menus = new ProgramMenus(this, "hyperdeck").file(FILE, List::of).add(GO, this::places)
            .add(OBJECTS, () -> List.of(ProgramMenus.item(BUTTON_SCRIPT, true, this::openScript))).help(HELP);
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final Set<HyperDeckApp> OPEN = new HashSet<>();
    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int BAR_H = 16;
    /* The last of the user levels, the one scripts are written at. */
    private static final int SCRIPTING_LEVEL = 4;
    /* How often an open catalog reads the network's stock again, and how long after the last key a stack is saved. */
    private static final long REFRESH_MS = 1000L;
    private static final long SAVE_AFTER_MS = 1000L;
    private static final int ANSWER_W = 208;
    private static final int ANSWER_LINES = 2;
    private static final int MOST_NOTED = 1_024;
    private static final int MOST_SOUGHT = 64;
    private static final String DEFAULT_SCRIPT = String.join("\n",
            "on mouseUp",
            "  put field \"Item\" into what",
            "  put the count of what in the network into n",
            "  if n < 64 then",
            "    craft 64 - n of what",
            "    answer \"Asked the network for \" & 64 - n",
            "  else",
            "    answer \"There is enough \" & what",
            "  end if",
            "  go to next card",
            "end mouseUp");
    /** HyperDeck's one-bit colours: paper, ink, and the dither of the desk. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/hyperdeck",
            new Colours(0xFFFFFFFF, 0xFF000000));

    private static final TextKey TITLE = TextKey.of("jsc.hyperdeck.title", "HyperDeck");
    private static final TextKey FILE = TextKey.of("jsc.hyperdeck.file", "File");
    private static final TextKey GO = TextKey.of("jsc.hyperdeck.go", "Go");
    private static final TextKey PREVIOUS_CARD = TextKey.of("jsc.hyperdeck.previous_card", "Previous Card");
    private static final TextKey NEXT_CARD = TextKey.of("jsc.hyperdeck.next_card", "Next Card");
    private static final TextKey OBJECTS = TextKey.of("jsc.hyperdeck.objects", "Objects");
    private static final TextKey BUTTON_SCRIPT = TextKey.of("jsc.hyperdeck.button_script", "Button Script...");
    private static final TextKey HOME = TextKey.of("jsc.hyperdeck.home", "Home");
    private static final TextKey WELCOME = TextKey.of("jsc.hyperdeck.welcome", "Welcome to HyperDeck");
    private static final TextKey ITEM_CATALOG = TextKey.of("jsc.hyperdeck.item_catalog", "Item Catalog");
    private static final TextKey HELP = TextKey.of("jsc.hyperdeck.help", "Help");
    private static final TextKey USER_LEVEL = TextKey.of("jsc.hyperdeck.user_level", "User Level");
    private static final TextKey BROWSING = TextKey.of("jsc.hyperdeck.browsing", "Browsing");
    private static final TextKey TYPING = TextKey.of("jsc.hyperdeck.typing", "Typing");
    private static final TextKey PAINTING = TextKey.of("jsc.hyperdeck.painting", "Painting");
    private static final TextKey AUTHORING = TextKey.of("jsc.hyperdeck.authoring", "Authoring");
    private static final TextKey SCRIPTING = TextKey.of("jsc.hyperdeck.scripting", "Scripting");
    private static final TextKey SCRIPTING_TOLD = TextKey.of("jsc.hyperdeck.scripting_told",
            "Scripting: write the scripts behind buttons and cards.");
    private static final TextKey BELOW_SCRIPTING = TextKey.of("jsc.hyperdeck.below_scripting",
            "Scripts open to be written at the Scripting level.");
    private static final TextKey CATALOG_HEAD = TextKey.of("jsc.hyperdeck.catalog_head", "ITEM CATALOG");
    private static final TextKey CARD_OF = TextKey.of("jsc.hyperdeck.card_of", "Card %s of %s");
    private static final TextKey ITEM = TextKey.of("jsc.hyperdeck.item", "Item");
    private static final TextKey IN_NETWORK = TextKey.of("jsc.hyperdeck.in_network", "In the network");
    private static final TextKey NOTES = TextKey.of("jsc.hyperdeck.notes", "Notes");
    private static final TextKey FIND = TextKey.of("jsc.hyperdeck.find", "Find...");
    private static final TextKey ORDER = TextKey.of("jsc.hyperdeck.order", "Order more");
    private static final TextKey SCRIPT_OF = TextKey.of("jsc.hyperdeck.script_of",
            "Script of card button \"Order more\"");
    private static final TextKey EMPTY = TextKey.of("jsc.hyperdeck.empty",
            "The network holds nothing yet, or this computer is on no network.");
    private static final TextKey HELP_TEXT = TextKey.of("jsc.hyperdeck.help_text",
            "A script: on mouseUp ... end mouseUp. put <value> into <name>; if <test> then ... else ... end if;"
                    + " craft <count> of <item>; answer <value>; go to next card. Values: numbers, \"words\","
                    + " field \"Item\", the count of <item> in the network, joined with &, + and -.");
    private static final TextKey STOPPED = TextKey.of("jsc.hyperdeck.stopped", "Can't understand: %s");
    private static final TextKey OK = TextKey.of("jsc.hyperdeck.ok", "OK");
    private static final TextKey FIND_PROMPT = TextKey.of("jsc.hyperdeck.find_prompt", "Find:");

    public HyperDeckApp(final IHostAddress host) {
        this.host = host;
        this.script = this.editor.add(new TextArea().setText(DEFAULT_SCRIPT)
                .setOnEdit(() -> this.changedAt = Util.getMillis()));
        OPEN.add(this);
        PacketDistributor.sendToServer(HyperDeckPayload.asking(host, ""));
        if (!OffscreenDesktop.drawingFace()) {
            CodeFileReplies.expectContent(this, HyperDeckStack.FILE);
            PacketDistributor.sendToServer(new RequestFileContentPayload(host, HyperDeckStack.FILE));
        }
    }

    /** The network's stock came back, with what a craft came to: each open HyperDeck of that computer takes it. */
    public static void accept(final HyperDeckPayload payload) {
        for (final HyperDeckApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.take(payload.items());
                // What really came of the craft, a refusal among them, goes over the words the script said meanwhile.
                if (app.ordering && !payload.said().isEmpty()) {
                    app.ordering = false;
                    app.answer = payload.said();
                }
            }
        }
    }

    /* The stack as the computer's disk has it, unless something was written in it before the disk answered. */
    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        if (!exists || changedAt != 0L) {
            return;
        }
        final HyperDeckStack stack = HyperDeckStack.read(content, DEFAULT_SCRIPT);
        script.setText(stack.script());
        notes.clear();
        notes.putAll(stack.notes());
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        if (!ok) {
            answer = GameText.resolve(message);
        }
    }

    @Override
    public String title() {
        return GameText.resolve(home ? HOME : ITEM_CATALOG);
    }

    @Override
    public int defaultWidth() {
        return 330;
    }

    @Override
    public int defaultHeight() {
        return 230;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        // An open catalog follows the network; a stack is put on the disk by itself, once the typing stops.
        if (!OffscreenDesktop.drawingFace()) {
            if (!home && refresh.due()) {
                PacketDistributor.sendToServer(HyperDeckPayload.asking(host, ""));
            }
            if (changedAt != 0L && Util.getMillis() - changedAt >= SAVE_AFTER_MS) {
                save();
            }
        }
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.paper());
        g.fill(x, y + MENU_H, x + width, y + MENU_H + 1, c.ink());
        if (home) {
            renderHome(g, font, c, x, y + MENU_H + 3, width);
        } else if (items.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(EMPTY), width - 12), x + 6, y + MENU_H + 8, c.ink());
        } else {
            renderCard(g, font, c, x, y + MENU_H + 1, width, y + height);
        }
        menus.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
        if (editing) {
            renderEditor(g, font, c, x + 20, y + MENU_H + 18, width - 30, height - MENU_H - 24, mouseX, mouseY);
        }
        if (finding) {
            box(g, c, x + width / 2 - 90, y + height / 2 - 14, 180, 28);
            final String prompt = GameText.resolve(FIND_PROMPT) + " ";
            final int after = font.width(prompt);
            Draw.text(g, font, prompt, x + width / 2 - 84, y + height / 2 - 4, c.ink());
            findText.draw(g, font, x + width / 2 - 84 + after, y + height / 2 - 4, 168 - after, c.ink(),
                    TypedText.blinks());
        }
        if (!answer.isEmpty()) {
            box(g, c, x + width / 2 - 110, y + height / 2 - 22, 220, 44);
            final List<String> lines = TextWrap.lines(font, answer, ANSWER_W);
            for (int i = 0; i < Math.min(ANSWER_LINES, lines.size()); i++) {
                Draw.text(g, font, lines.get(i), x + width / 2 - 104, y + height / 2 - 18 + i * 10, c.ink());
            }
            roundButton(g, font, c, x + width / 2 + 60, y + height / 2 + 6, 40, GameText.resolve(OK));
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (!answer.isEmpty()) {
            answer = "";
            return;
        }
        if (editing) {
            editor.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (finding) {
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        if (home) {
            clickHome(mouseX, mouseY);
        } else {
            clickCard(mouseX, mouseY);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!answer.isEmpty() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_ESCAPE)) {
            answer = "";
            return true;
        }
        if (menus.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (finding) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                find(findText.text());
                finding = false;
            } else if (key == GLFW.GLFW_KEY_ESCAPE) {
                finding = false;
            } else {
                findText.press(key, modifiers);
            }
            return true;
        }
        if (editing) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                editing = false;
            } else {
                editor.focus(script);
                editor.keyPressed(key, scanCode, modifiers);
            }
            return true;
        }
        if (noting && !home && !items.isEmpty()) {
            final TypedText written = noteOnCard();
            final String was = written.text();
            if (written.press(key, modifiers)) {
                if (!was.equals(written.text())) {
                    noted(written);
                }
                return true;
            }
        }
        if (!home && !noting && key == GLFW.GLFW_KEY_RIGHT) {
            go(1);
            return true;
        }
        if (!home && !noting && key == GLFW.GLFW_KEY_LEFT) {
            go(-1);
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(final char c) {
        if (c < ' ') {
            return false;
        }
        if (finding) {
            findText.type(c);
            return true;
        }
        if (editing) {
            editor.focus(script);
            return editor.charTyped(c);
        }
        if (noting && !home && !items.isEmpty()) {
            final TypedText written = noteOnCard();
            if (written.type(c)) {
                noted(written);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean takesTyping() {
        return editing || finding || noting;
    }

    @Override
    public boolean wantsEscape() {
        return editing || finding || !answer.isEmpty() || menus.isOpen();
    }

    /** The card in front, the stack's script and notes as they stand, and what is being looked for. */
    @Override
    public void shares(final SharedFields fields) {
        fields.on("home", () -> this.home, told -> this.home = told)
                .number("card", () -> this.card, told -> this.card = Math.max(0, told))
                .number("level", () -> this.level, told -> this.level = told)
                .on("editing", () -> this.editing, told -> this.editing = told)
                .text("script", this.script::text, this.script.document()::follow)
                .map("notes", this.notes)
                .on("finding", () -> this.finding, told -> this.finding = told)
                .text("find", this.findText::text, this.findText::follow);
    }

    @Override
    public void onClosed() {
        if (changedAt != 0L) {
            save();
        }
        CodeFileReplies.forget(this);
        OPEN.remove(this);
    }

    @Override
    public void onRestored() {
        PacketDistributor.sendToServer(HyperDeckPayload.asking(host, ""));
    }

    /* The note of the card in front, as it is written on it. */
    private TypedText noteOnCard() {
        final String id = items.get(card).id();
        final String kept = notes.getOrDefault(id, "");
        if (id.equals(noteOf)) {
            note.follow(kept);
        } else {
            noteOf = id;
            note.set(kept);
        }
        return note;
    }

    private void noted(final TypedText written) {
        notes.put(noteOf, written.text());
        changedAt = Util.getMillis();
    }

    /* Puts the script and the notes on the computer's disk, which is where a stack lives between two openings. */
    private void save() {
        changedAt = 0L;
        final String text = new HyperDeckStack(script.text(), notes).write();
        if (FileSaves.send(host, HyperDeckStack.FILE, text, this)) {
            FilesApps.diskChanged();
        } else {
            answer = GameText.resolve(FileSaves.tooLong(HyperDeckStack.FILE, text));
        }
    }

    /* The network's stock as it now stands, the card shown staying on its item when others came or went before it. */
    private void take(final List<HyperDeckPayload.Item> stock) {
        final String shown = card < items.size() ? items.get(card).id() : "";
        items = stock;
        for (int i = 0; i < stock.size(); i++) {
            if (stock.get(i).id().equals(shown)) {
                card = i;
                return;
            }
        }
        card = Math.min(card, Math.max(0, stock.size() - 1));
    }

    /* Home: the stacks, and the user level. */
    private void renderHome(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int width) {
        g.pose().pushPose();
        g.pose().translate(x + 8, y + 2, 0);
        g.pose().scale(2F, 2F, 1F);
        Draw.text(g, font, GameText.resolve(HOME), 0, 0, c.ink());
        g.pose().popPose();
        Draw.text(g, font, GameText.resolve(WELCOME), x + 8, y + 22, c.ink());
        g.fill(x + 6, y + 33, x + width - 6, y + 34, c.ink());
        final TextKey[] stacks = {ITEM_CATALOG, HELP};
        for (int i = 0; i < stacks.length; i++) {
            final int sx = x + 18 + i * 80;
            icons.draw(g, "stack", skin.iconSet(), sx + 19, y + 42, 16);
            final String name = GameText.resolve(stacks[i]);
            Draw.text(g, font, name, sx + 24 - font.width(name) / 2, y + 66, c.ink());
        }
        g.fill(x + 6, y + 80, x + width - 6, y + 81, c.ink());
        Draw.text(g, font, GameText.resolve(USER_LEVEL), x + 8, y + 86, c.ink());
        final TextKey[] levels = {BROWSING, TYPING, PAINTING, AUTHORING, SCRIPTING};
        for (int i = 0; i < levels.length; i++) {
            final int lx = x + 8 + (i % 3) * 100;
            final int ly = y + 98 + (i / 3) * 12;
            Draw.outline(g, lx, ly, 7, 7, c.ink());
            if (i == level) {
                g.fill(lx + 1, ly + 1, lx + 6, ly + 6, c.ink());
            }
            Draw.text(g, font, GameText.resolve(levels[i]), lx + 10, ly - 1, c.ink());
        }
        Draw.text(g, font, Texts.clip(font, GameText.resolve(level == SCRIPTING_LEVEL
                ? SCRIPTING_TOLD : BELOW_SCRIPTING), width - 16), x + 8, y + 124, c.ink());
    }

    private void clickHome(final double mouseX, final double mouseY) {
        final int y = lastY + MENU_H + 3;
        if (mouseY >= y + 40 && mouseY < y + 76) {
            final int index = (int) Math.floor((mouseX - lastX - 18) / 80.0);
            if (index == 0) {
                openCatalog();
            } else if (index == 1) {
                answer = GameText.resolve(HELP_TEXT);
            }
            return;
        }
        for (int i = 0; i < 5; i++) {
            final int lx = lastX + 8 + (i % 3) * 100;
            final int ly = y + 98 + (i / 3) * 12;
            if (mouseX >= lx && mouseX < lx + 80 && mouseY >= ly - 2 && mouseY < ly + 9) {
                level = i;
            }
        }
    }

    /* A card of the Item Catalog: its banner, the item, its count, a note, the arrows and the buttons. */
    private void renderCard(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int width, final int bottom) {
        final HyperDeckPayload.Item item = items.get(card);
        g.fill(x, y, x + width, y + BAR_H, c.ink());
        Draw.text(g, font, GameText.resolve(CATALOG_HEAD), x + 6, y + 4, c.paper());
        final String of = GameText.resolve(CARD_OF.with(card + 1, items.size()));
        Draw.text(g, font, of, x + width - 6 - font.width(of), y + 4, c.paper());
        int fy = y + BAR_H + 4;
        fy = field(g, font, c, x + 8, fy, width - 16, ITEM, item.name());
        fy = field(g, font, c, x + 8, fy, 90, IN_NETWORK, String.valueOf(item.count()));
        Draw.text(g, font, GameText.resolve(NOTES), x + 8, fy, c.ink());
        box(g, c, x + 8, fy + 9, width - 16, 30);
        noteOnCard().draw(g, font, x + 12, fy + 13, width - 24, c.ink(), noting && TypedText.blinks());
        final int by = bottom - 18;
        Draw.text(g, font, "<", x + 10, by + 2, c.ink());
        Draw.text(g, font, ">", x + 26, by + 2, c.ink());
        roundButton(g, font, c, x + width - 170, by, 60, GameText.resolve(FIND));
        roundButton(g, font, c, x + width - 100, by, 76, GameText.resolve(ORDER));
        Draw.outline(g, x + width - 18, by + 1, 10, 9, c.ink());
    }

    private void clickCard(final double mouseX, final double mouseY) {
        final int by = lastY + lastH - 18;
        final int notesY = lastY + MENU_H + 1 + BAR_H + 4 + 2 * 24;
        noting = mouseY >= notesY + 9 && mouseY < notesY + 39;
        if (mouseY < by || mouseY >= by + 12) {
            return;
        }
        final double rx = mouseX - lastX;
        // A network with nothing in it shows no card: only Home answers then.
        if (items.isEmpty()) {
            home = rx >= lastW - 18 || home;
            return;
        }
        if (rx >= 6 && rx < 20) {
            go(-1);
        } else if (rx >= 22 && rx < 36) {
            go(1);
        } else if (rx >= lastW - 170 && rx < lastW - 110) {
            askWhat();
        } else if (rx >= lastW - 100 && rx < lastW - 24) {
            runOrder();
        } else if (rx >= lastW - 18) {
            home = true;
        }
    }

    /* Runs the Order more button's script against this card and the network's stock. */
    private void runOrder() {
        if (items.isEmpty()) {
            return;
        }
        final HyperDeckPayload.Item item = items.get(Math.min(card, items.size() - 1));
        final HyperScript.Outcome outcome = HyperScript.run(script.text(), "mouseUp", new HyperScript.IHost() {
            @Override
            public String field(final String name) {
                return name.equalsIgnoreCase("Item") ? item.name() : name.equalsIgnoreCase("Notes")
                        ? notes.getOrDefault(item.id(), "") : "";
            }

            @Override
            public long countInNetwork(final String what) {
                for (final HyperDeckPayload.Item one : items) {
                    if (one.name().equalsIgnoreCase(what)) {
                        return one.count();
                    }
                }
                return 0L;
            }

            @Override
            public void craft(final long count, final String what) {
                String id = what;
                for (final HyperDeckPayload.Item one : items) {
                    if (one.name().equalsIgnoreCase(what)) {
                        id = one.id();
                    }
                }
                ordering = true;
                PacketDistributor.sendToServer(HyperDeckPayload.asking(host, "craft:" + count + ":" + id));
            }

            @Override
            public void answer(final String words) {
                answer = words;
            }

            @Override
            public void go(final int where) {
                if (where == 0) {
                    home = true;
                } else {
                    HyperDeckApp.this.go(where);
                }
            }
        });
        if (!outcome.ran()) {
            answer = GameText.resolve(STOPPED.with(outcome.stoppedAt()));
        }
    }

    private void go(final int step) {
        if (!items.isEmpty()) {
            card = Math.floorMod(card + step, items.size());
            noting = false;
        }
    }

    private void find(final String what) {
        for (int i = 1; i <= items.size(); i++) {
            final int at = (card + i) % items.size();
            if (items.get(at).name().toLowerCase(Locale.ROOT).contains(what.toLowerCase(Locale.ROOT))) {
                card = at;
                return;
            }
        }
    }

    /* The Go menu: between the two stacks, and through the cards of the one in front. */
    private List<ContextMenu.Item> places() {
        final boolean cards = !home && !items.isEmpty();
        return List.of(ProgramMenus.item(HOME, !home, () -> home = true),
                ProgramMenus.item(ITEM_CATALOG, home, this::openCatalog), ContextMenu.Item.separator(),
                ProgramMenus.item(PREVIOUS_CARD, cards, () -> go(-1)),
                ProgramMenus.item(NEXT_CARD, cards, () -> go(1)), ProgramMenus.item(FIND, cards, this::askWhat));
    }

    private void openCatalog() {
        home = false;
        PacketDistributor.sendToServer(HyperDeckPayload.asking(host, ""));
    }

    private void askWhat() {
        finding = true;
        findText.clear();
    }

    /* The script behind the button, to be written; below the Scripting level the stack says why it stays shut. */
    private void openScript() {
        if (level == SCRIPTING_LEVEL) {
            editing = true;
            editor.focus(script);
            script.document().setCursor(Integer.MAX_VALUE, Integer.MAX_VALUE);
        } else {
            answer = GameText.resolve(BELOW_SCRIPTING);
        }
    }

    private void renderEditor(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                              final int w, final int h, final int mouseX, final int mouseY) {
        box(g, c, x, y, w, h);
        g.fill(x, y, x + w, y + 11, c.paper());
        Draw.outline(g, x, y, w, 11, c.ink());
        final String title = GameText.resolve(SCRIPT_OF);
        Draw.text(g, font, Texts.clip(font, title, w - 8), x + w / 2 - Math.min(font.width(title), w - 8) / 2, y + 2,
                c.ink());
        script.setBounds(x + 2, y + 13, w - 4, h - 15);
        editor.render(g, new UiContext(skin, font, mouseX, mouseY, 0F));
    }

    private static int field(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                             final int w, final TextKey label, final String value) {
        Draw.text(g, font, GameText.resolve(label), x, y, c.ink());
        box(g, c, x, y + 9, w, 12);
        Draw.text(g, font, Texts.clip(font, value, w - 8), x + 4, y + 11, c.ink());
        return y + 24;
    }

    private static void box(final GuiGraphics g, final Colours c, final int x, final int y, final int w, final int h) {
        g.fill(x, y, x + w, y + h, c.paper());
        Draw.outline(g, x, y, w, h, c.ink());
    }

    private static void roundButton(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                    final int w, final String label) {
        g.fill(x + 2, y, x + w - 2, y + 12, c.ink());
        g.fill(x, y + 2, x + w, y + 10, c.ink());
        g.fill(x + 2, y + 1, x + w - 2, y + 11, c.paper());
        g.fill(x + 1, y + 2, x + w - 1, y + 10, c.paper());
        Draw.text(g, font, label, x + w / 2 - font.width(label) / 2, y + 2, c.ink());
    }

    /** HyperDeck's colours. */
    public record Colours(int paper, int ink) {
    }
}
