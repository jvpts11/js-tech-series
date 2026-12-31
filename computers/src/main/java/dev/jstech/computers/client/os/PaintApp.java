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
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.fs.ScanFile;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * Paint: a real picture rather than a grid of blocks.
 *
 * <p>A canvas of up to 128 by 128 in a palette of 256 colours, every tool the program it is named after
 * had, and one layer. The file it writes is a {@code .pix}, which is about a kilobyte where a colour per
 * pixel would be twenty-four, and that is what makes keeping pictures on a disk here possible at all.
 *
 * <p>What earns it its place beside the games is the last button: a picture can become the desktop's
 * wallpaper, so something a player drew ends up on every screen of that machine.
 */
@PaletteHolder
public final class PaintApp implements IDesktopApp, CodeFileReplies.IReader {

    /** What the pointer does on the canvas, each carrying the two names it is drawn and read by. */
    private enum Tool {
        PENCIL("P", PaintTexts.PENCIL),
        ERASER("E", PaintTexts.ERASER),
        FILL("F", PaintTexts.FILL),
        DROPPER("D", PaintTexts.DROPPER),
        LINE("L", PaintTexts.LINE),
        RECTANGLE("R", PaintTexts.RECTANGLE),
        ELLIPSE("O", PaintTexts.ELLIPSE);

        private final String mark;
        private final TextKey label;

        Tool(final String mark, final TextKey label) {
            this.mark = mark;
            this.label = label;
        }

        /** The single letter drawn in its button. */
        String mark() {
            return mark;
        }

        /** What it is called, for the bar along the bottom. */
        TextKey label() {
            return label;
        }
    }

    private static final int TOOLBAR_H = 15;
    private static final int PALETTE_H = 24;
    private static final int STATUS_H = 11;
    private static final int MARGIN = 3;
    private static final int TOOL_SIZE = 13;
    private static final int SWATCH = 8;
    private static final int SWATCH_COLS = 16;
    /** How many rows of the strip are on screen at once; the rest are scrolled to. */
    private static final int SWATCH_ROWS = 2;
    /** How many rows the whole palette is, which is every colour a picture may hold. */
    private static final int PALETTE_ROWS = PixImage.COLOURS / SWATCH_COLS;
    /** How big one square of the chequer under the canvas is, in pixels of the screen. */
    private static final int CHECKER_SQUARE = 6;
    /** A dash of the line round a picture chosen whole, in pixels, and how long the line takes to walk one of them. */
    private static final int DASH = 4;
    private static final long DASH_MS = 120L;
    /** How many steps back the program remembers, which is what a drawing hand actually needs. */
    private static final int UNDO_DEPTH = 24;
    /** What a picture not yet saved is called on its printout, and Paint's own id for where it came from. */
    private static final String UNTITLED = "untitled.pix";
    private static final String PROGRAM = "jsc:paint";
    /** Paint's own colours, {@code jsc:app/paint}: the chequer under a transparent pixel, and the canvas edge. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/paint",
            new Colours(0xFFBFBFBF, 0xFFA0A0A0, 0xFF2B2B2B));

    /** The tools in the order the column offers them, read the same way by the drawing and the click. */
    private static final List<Tool> TOOLS = List.of(Tool.values());

    private final IHostAddress host;
    private final FileDialog dialog;
    private final Panel root = new Panel();
    private final Button newButton;
    private final Button openButton;
    private final Button saveButton;
    private final Button undoButton;
    private final Button zoomButton;
    private final Button printButton;
    private final PrintDialog printDialog;
    private final Button wallpaperButton;

    private OsSkin skin = OsSkin.fallback();
    private PixImage image = new PixImage(64, 48);
    private final Deque<PixImage> undo = new ArrayDeque<>();
    private final Deque<PixImage> redo = new ArrayDeque<>();
    /* Whether the whole picture is chosen, to be copied, cut or deleted. */
    private boolean chosen;
    /* The pictures sent to be saved and not yet answered, the oldest first, as they were written. */
    private final Deque<Saving> saving = new ArrayDeque<>();
    /* Which picture is on the canvas, counted from the first: a save's answer is only about the one it was of. */
    private int picture;
    /* The scanned map the canvas shows as it was opened, its file's name and what it holds; empty for none. */
    private String mapName = "";
    private String mapContent = "";
    private String path = "";
    private Text status = PaintTexts.NEW_PICTURE.text();
    private boolean dirty;

    private Tool tool = Tool.PENCIL;
    private int colour = 1;
    private int zoom = 3;
    /**
     * The first row of the palette on screen.
     *
     * <p>The strip is two rows of sixteen and the palette is two hundred and fifty-six colours, so without
     * this a player could only ever reach the first thirty-two of them and the rest of the format was
     * unreachable by hand. The wheel moves the strip through the whole palette.
     */
    private int paletteRow;

    /* Where the canvas, the tool column and the colour strip were last drawn, so a click agrees with them. */
    private int canvasX;
    private int canvasY;
    private int canvasW;
    private int canvasH;
    private int toolsX;
    private int toolsY;
    private int paletteX;
    private int paletteY;
    /** Where a shape was started, or -1 while nothing is being dragged. */
    private int dragFromX = -1;
    private int dragFromY = -1;
    /** Where the pencil or the eraser last painted, so a drag is drawn as a line rather than as dots. */
    private int strokeX = -1;
    private int strokeY = -1;
    private int hoverX = -1;
    private int hoverY = -1;

    public PaintApp(final IHostAddress host) {
        this.host = host;
        this.dialog = new FileDialog(host, this);
        newButton = root.add(new Button(GameText.resolve(PaintTexts.NEW), this::newPicture));
        openButton = root.add(new Button(GameText.resolve(PaintTexts.OPEN), this::chooseOpen));
        saveButton = root.add(new Button(GameText.resolve(PaintTexts.SAVE), this::chooseSave));
        undoButton = root.add(new Button(GameText.resolve(PaintTexts.UNDO), this::undo));
        zoomButton = root.add(new Button(() -> GameText.resolve(PaintTexts.ZOOM.with(zoom)), this::cycleZoom));
        this.printDialog = new PrintDialog(host, this);
        printButton = root.add(new Button(GameText.resolve(PrintTexts.PRINT), this::print));
        wallpaperButton = root.add(new Button(GameText.resolve(PaintTexts.WALLPAPER), this::setAsWallpaper));
    }

    /*
     * The picture, one to a page and fitted to the sheet, to the printer, which puts it on paper its own way. A
     * scanned map nobody has drawn on goes with its file, so the printer copies the map itself onto an empty one.
     */
    private void print() {
        if (!mapContent.isEmpty() && !dirty && path.isEmpty()) {
            printDialog.show(PrintDialog.Document.map(mapName, ActiveDesktop.windowName(PROGRAM), mapContent,
                    image.encode()));
            return;
        }
        final String name = path.isEmpty() ? UNTITLED : path.substring(path.lastIndexOf('/') + 1);
        printDialog.show(PrintDialog.Document.picture(name, ActiveDesktop.windowName(PROGRAM), image.encode()));
    }

    /* What the picture is */

    private void newPicture() {
        pushUndo();
        this.image = new PixImage(64, 48);
        this.picture++;
        this.mapContent = "";
        this.path = "";
        this.dirty = false;
        this.status = PaintTexts.NEW_PICTURE.text();
    }

    private void cycleZoom() {
        this.zoom = zoom >= 6 ? 1 : zoom + 1;
    }

    private void pushUndo() {
        remember(undo);
        // What is drawn now is where the picture goes on from, so what was undone before it is gone.
        redo.clear();
    }

    private void undo() {
        goBack(undo, redo, PaintTexts.NOTHING_TO_UNDO);
    }

    private void redo() {
        goBack(redo, undo, PaintTexts.NOTHING_TO_REDO);
    }

    /* The picture as {@code from} last kept it, the one on the canvas kept by {@code other}, for the way back. */
    private void goBack(final Deque<PixImage> from, final Deque<PixImage> other, final TextKey nothing) {
        final PixImage last = from.pollLast();
        if (last == null) {
            this.status = nothing.text();
            return;
        }
        remember(other);
        this.image = last;
        this.dirty = true;
        this.chosen = false;
    }

    private void remember(final Deque<PixImage> pictures) {
        pictures.addLast(image.copy());
        while (pictures.size() > UNDO_DEPTH) {
            pictures.removeFirst();
        }
    }

    /* Files */

    private void chooseOpen() {
        dialog.openFile(PaintTexts.OPEN_PICTURE.text(), "",
                List.of(FileDialog.Filter.of(PaintTexts.PICTURES, PixImage.EXTENSION, FileType.PNG.extension()),
                        FileDialog.Filter.ALL), this::openFile);
    }

    /** The Print window Paint opens over itself. */
    public PrintDialog printDialog() {
        return printDialog;
    }

    /** The system's file window Paint opens over itself to open a picture or save one under a name. */
    public FileDialog fileDialog() {
        return dialog;
    }

    /** The picture on the canvas, for a look at what a stroke put on it. */
    public PixImage image() {
        return image;
    }

    /** The desktop point in the middle of the picture's pixel at {@code px} and {@code py}, from the last frame. */
    public int[] canvasPoint(final int px, final int py) {
        return new int[] {canvasX + px * zoom + zoom / 2, canvasY + py * zoom + zoom / 2};
    }

    /** The desktop point in the middle of the toolbar's New button. */
    public int[] newPoint() {
        return newButton.center();
    }

    /** The desktop point in the middle of the toolbar's Open button. */
    public int[] openPoint() {
        return openButton.center();
    }

    /** The desktop point in the middle of the toolbar's Save button. */
    public int[] savePoint() {
        return saveButton.center();
    }

    @Override
    public void openFile(final String target) {
        if (target == null || target.isEmpty()) {
            return;
        }
        CodeFileReplies.expectContent(this, target);
        PacketDistributor.sendToServer(new RequestFileContentPayload(host, target));
    }

    @Override
    public void onContent(final String target, final String content, final boolean exists) {
        if (!exists) {
            this.status = PaintTexts.NO_SUCH_PICTURE.text();
            return;
        }
        // A scanned map holds its picture under the map it names, and a photo names the one its telephone took: each
        // opens as a new picture, saved as one of Paint's.
        switch (FileType.ofPath(target)) {
            case MAP -> {
                final PixImage map = PixImage.decode(ScanFile.pictureOf(content));
                show(target, "", map);
                if (map != null) {
                    this.mapName = target.substring(target.lastIndexOf('/') + 1);
                    this.mapContent = content;
                }
            }
            case PNG -> PhotoToPaint.open(content, photo -> show(target, "", photo));
            default -> show(target, target, PixImage.decode(content));
        }
    }

    /* Puts the picture the file at {@code target} held on the canvas, saved from now on at {@code saved}. */
    private void show(final String target, final String saved, @Nullable final PixImage loaded) {
        final String file = target.substring(target.lastIndexOf('/') + 1);
        if (loaded == null) {
            this.status = PaintTexts.NOT_A_PICTURE.with(file);
            return;
        }
        pushUndo();
        this.image = loaded;
        this.picture++;
        this.mapContent = "";
        this.path = saved;
        this.dirty = false;
        this.status = EditorTexts.OPENED.with(file);
    }

    private void chooseSave() {
        dialog.saveAs(PaintTexts.SAVE_PICTURE.text(), "", path.isEmpty() ? "picture." + PixImage.EXTENSION : name(),
                List.of(FileDialog.Filter.of(PaintTexts.PICTURES, PixImage.EXTENSION)), this::saveTo);
    }

    private void saveTo(final String target) {
        if (target == null || target.isEmpty()) {
            return;
        }
        final String written = image.encode();
        /*
         * A canvas of this size cannot make a file past the cap, which is why the format compresses; the
         * check stays so that a larger canvas one day fails loudly here rather than at the network.
         */
        if (written.length() > SaveFilePayload.MAX_CONTENT) {
            this.status = PaintTexts.TOO_LARGE_TO_SAVE.text();
            return;
        }
        this.saving.addLast(new Saving(target, written, picture));
        CodeFileReplies.expectSaved(this);
        PacketDistributor.sendToServer(new SaveFilePayload(host, target, written));
        FilesApps.diskChanged();
        this.status = PaintTexts.SAVING.with(target.substring(target.lastIndexOf('/') + 1));
    }

    @Override
    public void onContentTooLarge(final String target) {
        this.status = PaintTexts.TOO_LARGE_TO_OPEN.text();
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        this.status = message;
        final Saving saved = saving.pollFirst();
        if (!ok || saved == null || saved.picture() != picture) {
            return;
        }
        // The picture goes by its new name only once a file of that name is there, or the wallpaper hung nothing.
        this.path = saved.target();
        // Strokes drawn after the save was sent are not in the file, so a picture changed since stays unsaved.
        if (image.encode().equals(saved.written())) {
            this.dirty = false;
        }
    }

    @Override
    public void onClosed() {
        CodeFileReplies.forget(this);
    }

    @Override
    public boolean unsavedWork() {
        return dirty;
    }

    /** The picture on the canvas, saved or not, the file it is of, and the tool in hand's colour and zoom. */
    @Override
    public String saveState() {
        return new KeptFields().put("path", path).put("changed", dirty).put("zoom", zoom).put("colour", colour)
                .put("picture", image.encode()).write();
    }

    @Override
    public void restoreState(final String state) {
        final KeptFields kept = KeptFields.read(state);
        if (!kept.has("path")) {
            return;
        }
        this.zoom = Math.max(1, Math.min(8, kept.number("zoom", zoom)));
        this.colour = Math.max(0, Math.min(PixImage.COLOURS - 1, kept.number("colour", colour)));
        final PixImage drawn = PixImage.decode(kept.get("picture"));
        if (drawn == null) {
            // Too large to be told whole: the file it came from says the rest.
            openFile(kept.get("path"));
            return;
        }
        this.image = drawn;
        this.picture++;
        this.path = kept.get("path");
        this.dirty = kept.on("changed");
        this.undo.clear();
        this.redo.clear();
        this.chosen = false;
    }

    @Override
    public boolean followState(final String state) {
        restoreState(state);
        return true;
    }

    /** Hangs this picture on the desktop, which is what the program is for beyond the drawing of it. */
    private void setAsWallpaper() {
        if (path.isEmpty() || dirty) {
            this.status = PaintTexts.SAVE_FIRST.text();
            return;
        }
        ActiveDesktop.setWallpaperToPicture(path);
        this.status = PaintTexts.NOW_WALLPAPER.with(name());
    }

    private String name() {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }

    /* The window */

    @Override
    public String title() {
        return (dirty ? "*" : "") + (path.isEmpty() ? "untitled." + PixImage.EXTENSION : name()) + " - Paint";
    }

    @Override
    public int defaultWidth() {
        return 260;
    }

    @Override
    public int defaultHeight() {
        return 210;
    }

    @Override
    public int minWidth() {
        return 220;
    }

    @Override
    public int minHeight() {
        return 150;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        layoutToolbar(font, x, y, width);
        root.render(g, ctx);
        drawTools(g, font, x, y + TOOLBAR_H, mouseX, mouseY);

        final int left = x + MARGIN + TOOL_SIZE + 2;
        final int top = y + TOOLBAR_H + 2;
        final int bottom = y + height - STATUS_H - PALETTE_H;
        drawCanvas(g, left, top, x + width - MARGIN, bottom, mouseX, mouseY);
        drawPalette(g, x, bottom, width);
        drawStatus(g, font, x, y + height - STATUS_H, width);
    }

    private void layoutToolbar(final Font font, final int x, final int y, final int width) {
        int bx = x + MARGIN;
        bx = place(newButton, font, newButton.label(), bx, y);
        bx = place(openButton, font, openButton.label(), bx, y);
        bx = place(saveButton, font, saveButton.label(), bx, y);
        bx = place(undoButton, font, undoButton.label(), bx, y);
        // Sized for one digit, so the button keeps its width as the zoom steps through them.
        bx = place(zoomButton, font, GameText.resolve(PaintTexts.ZOOM.with(0)), bx, y);
        bx = place(printButton, font, printButton.label(), bx, y);
        final int w = font.width(wallpaperButton.label()) + 8;
        // Pinned right, never back over the button before it; a narrow window clips rather than overlaps.
        wallpaperButton.setBounds(Math.max(bx, x + width - MARGIN - w), y + 1, w, 12);
    }

    private static int place(final Button button, final Font font, final String label,
                             final int bx, final int y) {
        final int w = font.width(label) + 8;
        button.setBounds(bx, y + 1, w, 12);
        return bx + w + 2;
    }

    private void drawTools(final GuiGraphics g, final Font font, final int x, final int y,
                           final int mouseX, final int mouseY) {
        this.toolsX = x + MARGIN;
        this.toolsY = y + 2;
        for (int i = 0; i < TOOLS.size(); i++) {
            final Tool each = TOOLS.get(i);
            final int ty = toolsY + i * (TOOL_SIZE + 1);
            final boolean on = each == tool;
            final boolean hover = mouseX >= toolsX && mouseX < toolsX + TOOL_SIZE
                    && mouseY >= ty && mouseY < ty + TOOL_SIZE;
            g.fill(toolsX, ty, toolsX + TOOL_SIZE, ty + TOOL_SIZE,
                    on ? skin.accent() : (hover ? skin.listHover() : skin.panelBg()));
            Draw.text(g, font, each.mark(),
                    toolsX + (TOOL_SIZE - font.width(each.mark())) / 2, ty + 3,
                    on ? skin.windowBg() : skin.text());
        }
    }

    private void drawCanvas(final GuiGraphics g, final int left, final int top, final int right,
                            final int bottom, final int mouseX, final int mouseY) {
        final int shownW = Math.min(image.width() * zoom, right - left);
        final int shownH = Math.min(image.height() * zoom, bottom - top);
        this.canvasX = left;
        this.canvasY = top;
        g.fill(left - 1, top - 1, left + shownW + 1, top + shownH + 1, PALETTE.get().canvasEdge());
        drawPicture(g, image, left, top, shownW, shownH);
        this.canvasW = shownW;
        this.canvasH = shownH;
        pointAt(mouseX, mouseY);
        drawPreview(g, left, top, shownW, shownH);
    }

    /*
     * Takes the pixel of the picture under the pointer, none off the canvas. A click and a drag say where they are, so
     * they paint there and not where the pointer was when the window was last drawn.
     */
    private void pointAt(final double mouseX, final double mouseY) {
        final boolean on = onCanvas(mouseX, mouseY, canvasW, canvasH);
        this.hoverX = on ? ((int) mouseX - canvasX) / zoom : -1;
        this.hoverY = on ? ((int) mouseY - canvasY) / zoom : -1;
    }

    /**
     * Draws the picture, one run of colour at a time rather than one pixel at a time.
     *
     * <p>A full canvas is sixteen thousand pixels, and a rectangle each would be sixteen thousand draw
     * calls in every single frame. A drawing is mostly flat areas, so collapsing each row into runs of one
     * colour turns that into a few dozen, and the chequerboard under the transparent parts is the same
     * trick with two colours alternating.
     */
    private void drawPicture(final GuiGraphics g, final PixImage image, final int left,
                             final int top, final int shownW, final int shownH) {
        /*
         * The chequer first, in squares of its own size rather than one per pixel of the picture: an empty
         * canvas is otherwise sixteen thousand alternating squares, which is the worst case of the very
         * thing this method exists to avoid.
         */
        g.fill(left, top, left + shownW, top + shownH, PALETTE.get().checkerLight());
        for (int sy = 0; sy < shownH; sy += CHECKER_SQUARE) {
            for (int sx = (sy / CHECKER_SQUARE) % 2 == 0 ? CHECKER_SQUARE : 0;
                    sx < shownW; sx += CHECKER_SQUARE * 2) {
                g.fill(left + sx, top + sy,
                        left + Math.min(sx + CHECKER_SQUARE, shownW),
                        top + Math.min(sy + CHECKER_SQUARE, shownH), PALETTE.get().checkerDark());
            }
        }
        final int columns = Math.min(image.width(), (shownW + zoom - 1) / zoom);
        final int rows = Math.min(image.height(), (shownH + zoom - 1) / zoom);
        for (int py = 0; py < rows; py++) {
            final int sy = top + py * zoom;
            final int h = Math.min(zoom, shownH - py * zoom);
            int runStart = -1;
            int runColour = 0;
            for (int px = 0; px <= columns; px++) {
                final int index = px < columns ? image.get(px, py) : 0;
                final int colour = px < columns && !PixImage.isTransparent(index)
                        ? PixImage.colourOf(index) : 0;
                if (colour == runColour) {
                    continue;
                }
                if (runStart >= 0 && runColour != 0) {
                    final int sx = left + runStart * zoom;
                    final int w = Math.min((px - runStart) * zoom, shownW - runStart * zoom);
                    if (w > 0 && h > 0) {
                        g.fill(sx, sy, sx + w, sy + h, runColour);
                    }
                }
                runStart = px;
                runColour = colour;
            }
        }
    }

    /** The shape being dragged, drawn over the picture but not into it until the button is let go. */
    private void drawPreview(final GuiGraphics g, final int left, final int top,
                             final int shownW, final int shownH) {
        if (chosen) {
            drawChosen(g, left, top, shownW, shownH);
        }
        if (dragFromX < 0 || hoverX < 0 || !isShape(tool)) {
            return;
        }
        /*
         * Only the pixels the shape would change are drawn, so a preview costs what the outline costs
         * rather than what the whole canvas costs.
         */
        final PixImage preview = image.copy();
        paintShape(preview, tool, dragFromX, dragFromY, hoverX, hoverY, colour);
        final int columns = Math.min(image.width(), (shownW + zoom - 1) / zoom);
        final int rows = Math.min(image.height(), (shownH + zoom - 1) / zoom);
        for (int py = 0; py < rows; py++) {
            for (int px = 0; px < columns; px++) {
                final int index = preview.get(px, py);
                if (index != image.get(px, py)) {
                    final int sx = left + px * zoom;
                    final int sy = top + py * zoom;
                    g.fill(sx, sy, sx + Math.min(zoom, shownW - px * zoom),
                            sy + Math.min(zoom, shownH - py * zoom), PixImage.colourOf(index));
                }
            }
        }
    }

    private void drawPalette(final GuiGraphics g, final int x, final int y, final int width) {
        g.fill(x, y, x + width, y + PALETTE_H, skin.windowBg());
        // The colour in hand, big enough to be read at a glance beside the strip it came from.
        g.fill(x + MARGIN, y + 3, x + MARGIN + 18, y + 21, PALETTE.get().canvasEdge());
        if (PixImage.isTransparent(colour)) {
            g.fill(x + MARGIN + 1, y + 4, x + MARGIN + 17, y + 20, PALETTE.get().checkerLight());
        } else {
            g.fill(x + MARGIN + 1, y + 4, x + MARGIN + 17, y + 20, PixImage.colourOf(colour));
        }
        final int stripX = x + MARGIN + 22;
        this.paletteX = stripX;
        this.paletteY = y + 3;
        for (int row = 0; row < SWATCH_ROWS; row++) {
            for (int col = 0; col < SWATCH_COLS; col++) {
                final int index = (paletteRow + row) * SWATCH_COLS + col;
                final int sx = stripX + col * SWATCH;
                final int sy = y + 3 + row * SWATCH;
                if (sx + SWATCH > x + width - MARGIN) {
                    continue;
                }
                if (PixImage.isTransparent(index)) {
                    g.fill(sx, sy, sx + SWATCH - 1, sy + SWATCH - 1, PALETTE.get().checkerLight());
                } else {
                    g.fill(sx, sy, sx + SWATCH - 1, sy + SWATCH - 1, PixImage.colourOf(index));
                }
                if (index == colour) {
                    g.fill(sx - 1, sy - 1, sx + SWATCH, sy, skin.accent());
                    g.fill(sx - 1, sy + SWATCH - 1, sx + SWATCH, sy + SWATCH, skin.accent());
                    g.fill(sx - 1, sy - 1, sx, sy + SWATCH, skin.accent());
                    g.fill(sx + SWATCH - 1, sy - 1, sx + SWATCH, sy + SWATCH, skin.accent());
                }
            }
        }
        drawStripPosition(g, stripX + SWATCH_COLS * SWATCH + 2, y + 3, x + width - MARGIN);
    }

    /**
     * How far down the palette the strip is, as a bar beside it.
     *
     * <p>Two rows of a sixteen row palette show nothing of where the other fourteen are, so a player who
     * never turned the wheel would not know there was anything else to reach.
     */
    private void drawStripPosition(final GuiGraphics g, final int x, final int y, final int right) {
        final int width = 3;
        if (x + width > right) {
            return; // a window too narrow for the strip has no room to say where it is either
        }
        final int height = SWATCH_ROWS * SWATCH;
        g.fill(x, y, x + width, y + height, skin.fieldBg());
        final int shown = Math.max(1, height * SWATCH_ROWS / PALETTE_ROWS);
        final int most = PALETTE_ROWS - SWATCH_ROWS;
        final int at = most <= 0 ? 0 : (height - shown) * paletteRow / most;
        g.fill(x, y + at, x + width, y + at + shown, skin.accent());
    }

    private void drawStatus(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        g.fill(x, y, x + width, y + STATUS_H, skin.windowBg());
        final String left = GameText.resolve(hoverX >= 0 ? PaintTexts.POSITION.with(hoverX, hoverY)
                : tool.label().text());
        Draw.text(g, font, left, x + MARGIN, y + 2, skin.text());
        final String right = GameText.resolve(PaintTexts.SIZE.with(image.width(), image.height()));
        Draw.text(g, font, right, x + width - MARGIN - font.width(right), y + 2, skin.dim());
        final int room = width - MARGIN * 2 - font.width(left) - font.width(right) - 10;
        if (room > 20) {
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(status), room),
                    x + MARGIN + font.width(left) + 6, y + 2, skin.dim());
        }
    }

    private boolean onCanvas(final double mouseX, final double mouseY,
                             final int shownW, final int shownH) {
        return mouseX >= canvasX && mouseX < canvasX + shownW
                && mouseY >= canvasY && mouseY < canvasY + shownH;
    }

    /* The dashes round a picture chosen whole, walking slowly round it as a selection's do. */
    private void drawChosen(final GuiGraphics g, final int left, final int top, final int shownW, final int shownH) {
        final int turn = (int) (Util.getMillis() / DASH_MS % (2 * DASH));
        for (int i = -turn; i < shownW; i += 2 * DASH) {
            final int from = left + Math.max(0, i);
            final int to = left + Math.clamp(i + DASH, 0, shownW);
            g.fill(from, top, to, top + 1, skin.accent());
            g.fill(from, top + shownH - 1, to, top + shownH, skin.accent());
        }
        for (int i = -turn; i < shownH; i += 2 * DASH) {
            final int from = top + Math.max(0, i);
            final int to = top + Math.clamp(i + DASH, 0, shownH);
            g.fill(left, from, left + 1, to, skin.accent());
            g.fill(left + shownW - 1, from, left + shownW, to, skin.accent());
        }
    }

    private static boolean isShape(final Tool what) {
        return what == Tool.LINE || what == Tool.RECTANGLE || what == Tool.ELLIPSE;
    }

    /** Draws whichever of the three shapes is in hand, which is what both the preview and the drop use. */
    private static void paintShape(final PixImage target, final Tool what, final int x0, final int y0,
                                   final int x1, final int y1, final int ink) {
        switch (what) {
            case LINE -> target.line(x0, y0, x1, y1, ink);
            case RECTANGLE -> target.rectangle(x0, y0, x1, y1, ink);
            case ELLIPSE -> target.ellipse(x0, y0, x1, y1, ink);
            default -> { }
        }
    }

    /* Input */

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        this.chosen = false;
        if (root.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (clickedTool(mouseX, mouseY) || clickedSwatch(mouseX, mouseY)) {
            return;
        }
        pointAt(mouseX, mouseY);
        if (hoverX < 0 || hoverX >= image.width() || hoverY < 0 || hoverY >= image.height()) {
            return;
        }
        if (tool == Tool.DROPPER) {
            this.colour = image.get(hoverX, hoverY);
            showColourOnStrip(); // so the swatch it came from is the one marked in the strip
            return;
        }
        pushUndo();
        this.dirty = true;
        this.strokeX = hoverX; // where a drag of the pencil or the eraser is drawn from
        this.strokeY = hoverY;
        switch (tool) {
            case PENCIL -> image.set(hoverX, hoverY, button == 1 ? 0 : colour);
            case ERASER -> image.set(hoverX, hoverY, 0);
            case FILL -> image.fill(hoverX, hoverY, button == 1 ? 0 : colour);
            case LINE, RECTANGLE, ELLIPSE -> {
                this.dragFromX = hoverX;
                this.dragFromY = hoverY;
            }
            case DROPPER -> { }
        }
    }

    private boolean clickedTool(final double mouseX, final double mouseY) {
        if (mouseX < toolsX || mouseX >= toolsX + TOOL_SIZE) {
            return false;
        }
        for (int i = 0; i < TOOLS.size(); i++) {
            final int ty = toolsY + i * (TOOL_SIZE + 1);
            if (mouseY >= ty && mouseY < ty + TOOL_SIZE) {
                this.tool = TOOLS.get(i);
                return true;
            }
        }
        return false;
    }

    private boolean clickedSwatch(final double mouseX, final double mouseY) {
        final int index = swatchAt(mouseX, mouseY);
        if (index < 0) {
            return false;
        }
        this.colour = index;
        return true;
    }

    /** Which swatch a pixel is on, or -1 for none; the strip's own geometry, read the same way it is drawn. */
    private int swatchAt(final double mouseX, final double mouseY) {
        if (paletteX <= 0 || mouseX < paletteX || mouseY < paletteY) {
            return -1;
        }
        final int col = (int) ((mouseX - paletteX) / SWATCH);
        final int row = (int) ((mouseY - paletteY) / SWATCH);
        if (col < 0 || col >= SWATCH_COLS || row < 0 || row >= SWATCH_ROWS) {
            return -1;
        }
        return (paletteRow + row) * SWATCH_COLS + col;
    }

    /**
     * Turns the wheel over the colour strip, which is how the rest of the palette is reached.
     *
     * <p>The wheel is free here: the zoom has a button of its own, and the canvas is drawn whole rather
     * than scrolled, so nothing else on this window wants it.
     */
    @Override
    public boolean mouseScrolled(final double delta) {
        final int most = PALETTE_ROWS - SWATCH_ROWS;
        this.paletteRow = Math.max(0, Math.min(most, paletteRow - (int) Math.signum(delta)));
        return true;
    }

    /** Brings the colour in hand onto the strip, for one picked with the dropper from further down it. */
    private void showColourOnStrip() {
        final int row = colour / SWATCH_COLS;
        final int most = PALETTE_ROWS - SWATCH_ROWS;
        this.paletteRow = Math.max(0, Math.min(most,
                Math.max(row - SWATCH_ROWS + 1, Math.min(paletteRow, row))));
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        pointAt(mouseX, mouseY);
        if (dragFromX >= 0 || hoverX < 0) {
            this.strokeX = -1;
            return;
        }
        if (tool != Tool.PENCIL && tool != Tool.ERASER) {
            return;
        }
        this.dirty = true;
        final int ink = tool == Tool.ERASER || button == 1 ? 0 : colour;
        /*
         * Drawn from where the hand was to where it is, not on the one pixel under it. A window is drawn
         * sixty times a second and a hand crosses a zoomed canvas faster than that, so painting only the
         * pixel the cursor is on left a dotted line whenever anybody drew at speed.
         */
        if (strokeX >= 0) {
            image.line(strokeX, strokeY, hoverX, hoverY, ink);
        } else {
            image.set(hoverX, hoverY, ink);
        }
        this.strokeX = hoverX;
        this.strokeY = hoverY;
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        root.mouseReleased(mouseX, mouseY, button);
        pointAt(mouseX, mouseY);
        this.strokeX = -1; // the next stroke starts where it starts, not where the last one ended
        this.strokeY = -1;
        if (dragFromX < 0) {
            return;
        }
        if (hoverX >= 0) {
            paintShape(image, tool, dragFromX, dragFromY, hoverX, hoverY, button == 1 ? 0 : colour);
            this.dirty = true;
        }
        this.dragFromX = -1;
        this.dragFromY = -1;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (chosen && (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE)) {
            wipe();
            return true;
        }
        if (chosen && key == GLFW.GLFW_KEY_ESCAPE) {
            this.chosen = false;
            return true;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) == 0) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_Z -> undo();
            case GLFW.GLFW_KEY_Y -> redo();
            case GLFW.GLFW_KEY_N -> newPicture();
            case GLFW.GLFW_KEY_O -> chooseOpen();
            case GLFW.GLFW_KEY_S -> chooseSave();
            case GLFW.GLFW_KEY_P -> print();
            case GLFW.GLFW_KEY_A -> this.chosen = true;
            case GLFW.GLFW_KEY_C -> copy();
            case GLFW.GLFW_KEY_X -> {
                copy();
                wipe();
            }
            case GLFW.GLFW_KEY_V -> paste();
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Escape lets go of the picture chosen whole before it leaves the computer. */
    @Override
    public boolean wantsEscape() {
        return chosen;
    }

    /* The whole picture, for Paint, the terminal of an agent and whatever else pastes one. */
    private void copy() {
        CopiedThings.picture(PhotoToPaint.png(image));
        this.status = PaintTexts.COPIED.text();
    }

    /* Everything on the canvas taken off it, its size kept. */
    private void wipe() {
        pushUndo();
        this.image = new PixImage(image.width(), image.height());
        this.dirty = true;
        this.chosen = false;
    }

    /* The picture copied last, as the key that prints the screen copies one, on a canvas of its own shape. */
    private void paste() {
        final Optional<byte[]> copied = CopiedThings.picture();
        if (copied.isEmpty()) {
            this.status = PaintTexts.NOTHING_TO_PASTE.text();
            return;
        }
        PhotoToPaint.of(copied.get(), pasted -> {
            if (pasted != null) {
                pushUndo();
                this.image = pasted;
                this.dirty = true;
                this.status = PaintTexts.PASTED.text();
            }
        });
    }

    /** A save on its way: the file it goes to, what was written, and which picture it is of. */
    private record Saving(String target, String written, int picture) {
    }

    /** The chequer under a transparent pixel, and the canvas edge. */
    private record Colours(int checkerLight, int checkerDark, int canvasEdge) {
    }
}
