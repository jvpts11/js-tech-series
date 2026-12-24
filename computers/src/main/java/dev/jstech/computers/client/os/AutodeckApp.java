/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkCommands;
import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.autodeck.AdkTexts;
import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.computers.autodeck.IAdkCommand;
import dev.jstech.computers.gui.layout.AutodeckLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.integration.create.SchematicTags;
import dev.jstech.computers.operation.payload.AutodeckReplyPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.CommandLine;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.viewport.Viewport3D;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.CellPicker;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.gui.viewport.ViewState;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * AutodeckCAD, Autodeck's drafting program, in a window: a structure drawn block by block in a 3D view, with the blocks
 * of the player's inventory to draw with, the bill of materials against the network's stock and Request what is short,
 * a command line, and Send to projector. It wears its era's face ({@link AutodeckFace}): 2002's menus, 2010's light
 * ribbon, the dark ribbon, Frames 11's flat one and the Exa's with Assist. The drawing is saved as a {@code .adk} file.
 */
public final class AutodeckApp implements IDesktopApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final AutodeckFace face;
    private final AutodeckSession session;
    private final Viewport3D view;
    private final CommandLine command;
    private final Panel root = new Panel();
    private final FileDialog files;
    private final List<Hit> hits = new ArrayList<>();
    private final List<Viewport3D> draftViews = new ArrayList<>();
    private final List<ViewportScene> draftScenes = new ArrayList<>();
    private final AppIcons icons = new AppIcons(ICONS);
    private OsSkin skin = OsSkin.fallback();
    private Tab tab = Tab.HOME;
    private boolean sending;
    private boolean exporting;
    private boolean fileMenu;
    private int turn;
    private boolean mirrored;
    private boolean layerByLayer = true;
    private boolean missingOnly = true;
    private int chosenProjector;
    private int chosenDraft;
    private String sentence = "";
    private boolean straightOn;
    private boolean askedStock;
    private int lastMouseX;
    private int lastMouseY;
    /* The drafts the small views were made of: another answer's are other drawings, though as many. */
    private List<AdkDrawing> draftsDrawn = List.of();
    /* What follows each file sent to be written, the oldest first, once the machine says it is there. */
    private final Deque<Runnable> writing = new ArrayDeque<>();

    private static final List<AutodeckApp> OPEN = new CopyOnWriteArrayList<>();
    private static final int MAX_LINE = 200;
    /* The folder of AutodeckCAD's pictures inside its window, textures/gui/app/autodeck. */
    private static final String ICONS = "autodeck";

    public AutodeckApp(final IHostAddress host, final IHostAddress monitorPos, final ResourceLocation desktop) {
        this.host = host;
        this.face = AutodeckFace.of(desktop.getPath());
        this.session = new AutodeckSession(host, GameText.resolve(AutodeckTexts.UNTITLED));
        this.view = new Viewport3D(this.session.scene(), Viewport3D.DRAFTING).tool(this.session)
                .floorLevel(() -> this.session.drawing().layer()).look(AutodeckPalette.look(this.face));
        this.command = new CommandLine(MAX_LINE, this::submit).setPrompt(() -> this.session.asking().isEmpty()
                ? "> " : this.session.asking() + " ")
                .setIdle(() -> GameText.resolve(this.face == AutodeckFace.EXA ? AutodeckTexts.TELL_ASSIST
                        : AutodeckTexts.TYPE_COMMAND), () -> AutodeckPalette.of(this.face).dim());
        this.root.add(this.view);
        this.root.add(this.command);
        // What is typed goes to the command line from the start, as a drafting program's does.
        this.root.focus(this.command);
        this.files = new FileDialog(host, this);
        OPEN.add(this);
        // The first block of the inventory is the one drawn with, so a click draws at once.
        AutodeckSession.inventoryBlocks().keySet().stream().findFirst().ifPresent(this.session::use);
    }

    /** Hands an answer from the computer to the window that asked. */
    public static void accept(final AutodeckReplyPayload reply) {
        for (final AutodeckApp app : OPEN) {
            if (app.session.window() == reply.window()) {
                app.session.accept(reply);
                return;
            }
        }
        AutodeckKeys.accept(reply);
    }

    /** The drawing session, for a look at what a click or a command did. */
    public AutodeckSession session() {
        return this.session;
    }

    /** The 3D view. */
    public Viewport3D view() {
        return this.view;
    }

    /** The window's own pictures, its tools' icons, looked up once per look. */
    AppIcons icons() {
        return this.icons;
    }

    /** The face it wears. */
    public AutodeckFace face() {
        return this.face;
    }

    /** Whether the Send to projector dialog is open. */
    public boolean sending() {
        return this.sending;
    }

    /** Whether the Export menu is open. */
    public boolean exporting() {
        return this.exporting;
    }

    /** Runs a line as if typed at the command line. */
    public void submit(final String line) {
        if (!this.session.asking().isEmpty()) {
            this.session.typed(line);
            return;
        }
        final IAdkCommand parsed = AdkCommands.parse(line, this.session.drawing().layer());
        switch (parsed) {
            case IAdkCommand.Project p -> this.openSend();
            case IAdkCommand.Save s -> this.save();
            case IAdkCommand.Export e -> this.exporting = true;
            case IAdkCommand.Fit f -> this.view.fit();
            case IAdkCommand.Unknown u when this.face == AutodeckFace.EXA && !line.isBlank() -> this.askAssist(line);
            default -> this.session.typed(line);
        }
    }

    /** Asks Assist for three drafts of {@code said}. */
    public void askAssist(final String said) {
        this.sentence = said;
        this.chosenDraft = 0;
        this.session.assist(said);
    }

    /** Takes the draft chosen as the drawing. */
    public void useDraft() {
        if (this.chosenDraft < this.session.drafts().size()) {
            this.session.replace(this.session.drafts().get(this.chosenDraft));
            this.view.fit();
        }
    }

    /** Opens the Send to projector dialog, asking which projectors the cable reaches. */
    public void openSend() {
        this.sending = true;
        this.chosenProjector = 0;
        this.session.askProjectors(null);
    }

    /** Sends the drawing to the projector chosen, as the dialog stands, and closes the dialog. */
    public void send() {
        if (this.chosenProjector < this.session.projectors().size()) {
            this.session.sendTo(this.session.projectors().get(this.chosenProjector)[0], this.turn, this.mirrored,
                    this.layerByLayer, this.missingOnly, this.view.state().write());
        }
        this.sending = false;
    }

    /** Saves to the drawing's file, asking for one when it has none. */
    public void save() {
        if (this.session.path().isEmpty()) {
            this.files.saveAs(AutodeckTexts.TITLE.text(), "", fileName(),
                    List.of(FileDialog.Filter.of(AutodeckTexts.DRAWINGS, AdkFile.EXTENSION)), this::saveTo);
            return;
        }
        this.saveTo(this.session.path());
    }

    /** Opens a drawing from a file chosen in the file window. */
    public void chooseOpen() {
        this.files.openFile(AutodeckTexts.TITLE.text(), "", List.of(FileDialog.Filter.of(AutodeckTexts.DRAWINGS,
                AdkFile.EXTENSION), FileDialog.Filter.ALL), this::openFile);
    }

    /** Exports the drawing: another drawing file, or a Create schematic printed or saved. */
    public void export(final Export kind) {
        this.exporting = false;
        switch (kind) {
            case DRAWING -> this.files.saveAs(AutodeckTexts.TITLE.text(), "", fileName(),
                    List.of(FileDialog.Filter.of(AutodeckTexts.DRAWINGS, AdkFile.EXTENSION)), this::saveTo);
            case PRINTED -> {
                if (CreateIntegration.isLoaded()) {
                    this.session.printSchematic(this.view.state().write());
                }
            }
            case SAVED -> {
                if (CreateIntegration.isLoaded()) {
                    this.saveSchematic();
                }
            }
        }
    }

    /** Writes the bill of materials to a text file chosen in the file window. */
    public void plot() {
        final String name = this.session.drawing().name().isEmpty() ? "drawing" : this.session.drawing().name();
        this.files.saveAs(AutodeckTexts.PLOT.text(), "", name + " bom.txt",
                List.of(FileDialog.Filter.of(AutodeckTexts.BOM_CASE, "txt")), target -> {
                    final StringBuilder text = new StringBuilder();
                    for (final Map.Entry<String, Integer> material : this.session.drawing().materials().entrySet()) {
                        text.append(material.getValue()).append(' ').append(AutodeckSession.nameOf(material.getKey()))
                                .append('\n');
                    }
                    this.write(target, text.toString(),
                            () -> this.session.say(AutodeckTexts.BOM_FILE.with(target)));
                });
    }

    @Override
    public String title() {
        final String base = GameText.resolve(switch (this.face) {
            case LEGACY -> AutodeckTexts.TITLE_2002;
            case TRANSITION -> AutodeckTexts.TITLE_2010;
            default -> AutodeckTexts.TITLE;
        });
        final String file = this.session.path().isEmpty() ? fileName() : this.session.path()
                .substring(this.session.path().lastIndexOf('/') + 1);
        return base + " - " + file + (this.session.dirty() ? "*" : "");
    }

    @Override
    public int defaultWidth() {
        return AutodeckLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return AutodeckLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return AutodeckLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return AutodeckLayout.MIN_H;
    }

    @Override
    public ResourceLocation iconId() {
        return Programs.AUTODECK;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void openFile(final String target) {
        if (target == null || target.isEmpty()) {
            return;
        }
        CodeFileReplies.expectContent(this, target);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, target));
    }

    @Override
    public void onContent(final String target, final String content, final boolean exists) {
        if (exists && this.session.open(target, content)) {
            final Optional<ViewState> left = ViewState.read(this.session.drawing().view());
            if (left.isPresent()) {
                this.view.camera().restore(left.get().camera());
            } else {
                this.view.fit();
            }
        }
    }

    @Override
    public void onContentTooLarge(final String target) {
        this.session.say(AdkTexts.TOO_LARGE.text());
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        final Runnable then = this.writing.poll();
        if (!ok) {
            this.session.say(message);
        } else if (then != null) {
            then.run();
        }
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        CodeFileReplies.forget(this);
        this.view.dispose();
        this.draftViews.forEach(Viewport3D::dispose);
    }

    @Override
    public boolean unsavedWork() {
        return this.session.dirty();
    }

    @Override
    public void onRestored() {
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
    }

    @Override
    public String saveState() {
        return this.session.path() + "\n" + this.view.state().write();
    }

    @Override
    public void restoreState(final String state) {
        final String[] lines = state.split("\n", 2);
        if (lines.length == 2) {
            ViewState.read(lines[1]).ifPresent(this.view::restore);
        }
        if (!lines[0].isBlank()) {
            this.openFile(lines[0]);
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        if (!this.askedStock) {
            this.askedStock = true;
            this.session.askStock();
        }
        final AutodeckPalette.Colours c = AutodeckPalette.of(this.face);
        final Map<String, AutodeckLayout.Area> areas = AutodeckLayout.areas(this.face, w, h);
        this.hits.clear();
        g.fill(x, y, x + w, y + h, c.window());
        final AutodeckLayout.Area at = areas.get("view");
        this.view.setBounds(x + at.x(), y + at.y(), at.w(), at.h());
        this.view.layers(this.session.layers());
        this.session.scene();
        final AutodeckLayout.Area cmd = areas.get(this.face == AutodeckFace.EXA ? "input" : "command");
        final int inputY = y + cmd.y() + cmd.h() - AutodeckLayout.ROW_H + 1;
        this.command.setBounds(x + cmd.x() + 1, inputY, cmd.w() - 2, AutodeckLayout.ROW_H - 2);
        this.command.setStyle(c.field(), c.text());
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        final AutodeckChrome chrome = new AutodeckChrome(this, g, font, c, x, y, w, h, areas, this.hits);
        // The face first, the view and the command line's input over it, then what stands over the view.
        chrome.draw();
        this.root.render(g, ctx);
        chrome.overlays();
        if (this.face == AutodeckFace.EXA) {
            this.drafts(g, ctx, chrome);
        }
        if (this.sending) {
            chrome.sendDialog(this.turn, this.mirrored, this.layerByLayer, this.missingOnly, this.chosenProjector);
        }
        if (this.exporting) {
            chrome.exportMenu();
        }
        if (this.fileMenu) {
            chrome.fileMenu();
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow win, final double mx, final double my, final int button) {
        // The last drawn on top takes the click: a dialog's or a menu's hits come after the window's.
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final Hit hit = this.hits.get(i);
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return;
            }
        }
        if (this.sending || this.exporting || this.fileMenu) {
            this.sending = false;
            this.exporting = false;
            this.fileMenu = false;
            return;
        }
        final boolean taken = this.root.mouseClicked(mx, my, button);
        // A click in the view picks or draws, and the next command is still typed at the command line.
        this.root.focus(this.command);
        if (taken) {
            return;
        }
        for (final Viewport3D draft : this.draftViews) {
            if (draft.contains(mx, my)) {
                this.chosenDraft = this.draftViews.indexOf(draft);
                return;
            }
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow win, final double mx, final double my, final int button) {
        this.root.mouseDragged(mx, my, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow win, final double mx, final double my, final int button) {
        this.root.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return this.view.mouseScrolled(this.lastMouseX, this.lastMouseY, delta);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE && (this.sending || this.exporting || this.fileMenu
                || !this.session.asking().isEmpty())) {
            this.sending = false;
            this.exporting = false;
            this.fileMenu = false;
            this.session.cancel();
            return true;
        }
        if (this.sending && key == GLFW.GLFW_KEY_ENTER) {
            this.send();
            return true;
        }
        return this.root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.root.charTyped(c);
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    public boolean wantsEscape() {
        return this.sending || this.exporting || this.fileMenu || !this.session.asking().isEmpty();
    }

    @Override
    public boolean modalActive() {
        return this.sending;
    }

    /* Hands */

    /** A place a click lands on and what it does. */
    void hit(final int x, final int y, final int w, final int h, final Runnable action) {
        this.hits.add(new Hit(x, y, w, h, action));
    }

    Tab tab() {
        return this.tab;
    }

    void tab(final Tab to) {
        this.tab = to;
        this.exporting = false;
    }

    void toggleTurn(final int to) {
        this.turn = to;
    }

    void toggleMirrored() {
        this.mirrored = !this.mirrored;
    }

    void showEvery(final boolean every) {
        this.layerByLayer = !every;
    }

    void toggleMissingOnly() {
        this.missingOnly = !this.missingOnly;
    }

    void chooseProjector(final int index) {
        this.chosenProjector = index;
    }

    void closeDialogs() {
        this.sending = false;
        this.exporting = false;
        this.fileMenu = false;
    }

    void openFileMenu() {
        this.fileMenu = !this.fileMenu;
    }

    void openExport() {
        this.exporting = !this.exporting;
    }

    /** Sees the drawing straight on, as a drafting view does, or through the lens again. */
    void toggleOrtho() {
        this.straightOn = !this.straightOn;
        this.view.camera().lens(this.straightOn ? 0.0 : Viewport3D.DRAFTING.fov());
    }

    boolean straightOn() {
        return this.straightOn;
    }

    int chosenDraft() {
        return this.chosenDraft;
    }

    void chooseDraft(final int index) {
        this.chosenDraft = index;
    }

    String sentence() {
        return this.sentence;
    }

    /* Assist's three drafts, each in a small 3D view of its own, the chosen one framed. */
    private void drafts(final GuiGraphics g, final UiContext ctx, final AutodeckChrome chrome) {
        if (!this.draftsDrawn.equals(this.session.drafts())) {
            this.draftViews.forEach(Viewport3D::dispose);
            this.draftViews.clear();
            this.draftScenes.clear();
            for (final AdkDrawing draft : this.session.drafts()) {
                final AutodeckSession shown = new AutodeckSession(this.host, draft.name());
                shown.replaceQuietly(draft);
                final ViewportScene scene = shown.scene();
                final Viewport3D small = new Viewport3D(scene, new Orbit3D.State(0, 0, 0, 35.0, 30.0, 18.0, 50.0))
                        .look(AutodeckPalette.look(this.face).helpers(false, false, false)).showsHover(false);
                this.draftScenes.add(scene);
                this.draftViews.add(small);
            }
            this.draftsDrawn = List.copyOf(this.session.drafts());
        }
        for (int i = 0; i < this.draftViews.size(); i++) {
            final AutodeckLayout.Area slot = chrome.draftArea(i);
            final Viewport3D small = this.draftViews.get(i);
            small.setBounds(slot.x(), slot.y(), slot.w(), slot.h());
            // A draft is framed by its own blocks, the floor running out past the slot, so the building reads large.
            final CellPicker.CellBox box = this.draftScenes.get(i).bounds();
            small.camera().fit(box.minX(), box.minY(), box.minZ(), box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1,
                    slot.w() / (double) Math.max(1, slot.h()));
            small.render(g, ctx);
        }
    }

    private void saveTo(final String target) {
        if (target == null || target.isEmpty()) {
            return;
        }
        final String written = this.session.fileText(this.view.state().write());
        if (written.length() > SaveFilePayload.MAX_CONTENT) {
            this.session.say(AdkTexts.TOO_LARGE.text());
            return;
        }
        final int sent = this.session.revision();
        this.write(target, written, () -> this.session.saved(target, sent));
    }

    /* Sends a file to be written; {@code then} runs once the machine says it is there, and never when it refuses. */
    private void write(final String target, final String text, final Runnable then) {
        if (!FileSaves.send(this.host, target, text, this)) {
            this.session.say(FileSaves.tooLong(target, text));
            return;
        }
        this.writing.add(then);
        FilesApps.diskChanged();
    }

    /* The drawing written into the player's own schematics folder, for Create's Schematic Table to upload. */
    private void saveSchematic() {
        final Path folder = Minecraft.getInstance().gameDirectory.toPath().resolve("schematics");
        final String file = SchematicTags.fileName(this.session.drawing().name());
        try {
            Files.createDirectories(folder);
            NbtIo.writeCompressed(SchematicTags.of(this.session.drawing()), folder.resolve(file));
            this.session.say(AutodeckTexts.SCHEMATIC_SAVED.with(file));
        } catch (final IOException e) {
            this.session.say(AutodeckTexts.SCHEMATIC_FAILED.text());
        }
    }

    private String fileName() {
        final String name = this.session.drawing().name().isEmpty() ? GameText.resolve(AutodeckTexts.UNTITLED)
                : this.session.drawing().name();
        return name + "." + AdkFile.EXTENSION;
    }

    /** A place a click lands on, in the window's coordinates, and what it does. */
    record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** The ribbon's tabs, left to right, each with its name. */
    enum Tab {
        HOME(AutodeckTexts.HOME),
        INSERT(AutodeckTexts.INSERT),
        VIEW(AutodeckTexts.VIEW),
        OUTPUT(AutodeckTexts.OUTPUT),
        PROJECT(AutodeckTexts.PROJECT);

        private final TextKey words;

        Tab(final TextKey words) {
            this.words = words;
        }

        TextKey words() {
            return this.words;
        }
    }

    /** What the Export menu writes. */
    enum Export {
        DRAWING,
        PRINTED,
        SAVED
    }
}
