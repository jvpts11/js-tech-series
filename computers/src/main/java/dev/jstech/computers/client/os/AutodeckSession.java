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
import dev.jstech.computers.autodeck.AdkPacked;
import dev.jstech.computers.autodeck.AdkPrompt;
import dev.jstech.computers.autodeck.AdkRequests;
import dev.jstech.computers.autodeck.AdkTexts;
import dev.jstech.computers.autodeck.AdkTools;
import dev.jstech.computers.autodeck.IAdkCommand;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.AutodeckActionPayload;
import dev.jstech.computers.operation.payload.AutodeckPartPayload;
import dev.jstech.computers.operation.payload.AutodeckReplyPayload;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.IViewportTool;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.CellHit;
import dev.jstech.core.gui.viewport.LayerView;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What an AutodeckCAD drawing session holds, whatever face the program wears: the drawing and its file, the tool and
 * the block drawn with, the picked blocks, the command waiting for its points, what the command line said, the
 * network's stock of what the drawing takes, the projectors on the cable and Assist's drafts. It turns clicks and typed
 * lines into the drawing's tools, keeps the 3D view's scene in step with the drawing, and asks the computer for what
 * only the server knows.
 */
public final class AutodeckSession implements IViewportTool {

    private final IHostAddress host;
    private final int window;
    private final ViewportScene scene = new ViewportScene();
    private final AdkPrompt prompt = new AdkPrompt();
    private final List<String> said = new ArrayList<>();
    private final Set<Integer> picked = new LinkedHashSet<>();
    private final Map<String, Long> stock = new LinkedHashMap<>();
    /* The stock answers come a page at a time: the ids asked, what has come in, and how many pages are still out. */
    private final List<String> stockAsked = new ArrayList<>();
    private final Map<String, Long> stockComing = new LinkedHashMap<>();
    private int stockPages;
    /* The number of the last drawing sent in parts, so each transfer is told from the one before. */
    private int transfers;
    private final List<long[]> projectors = new ArrayList<>();
    private final List<String> projectorWhere = new ArrayList<>();
    private final List<AdkDrawing> drafts = new ArrayList<>();
    private final List<Long> draftShort = new ArrayList<>();
    private AdkDrawing drawing;
    /* The drawing a draft took the place of, for Undo to bring back; null when none did. */
    private @Nullable Before before;
    private String path = "";
    private boolean dirty;
    private Tool tool = Tool.BLOCK;
    private @Nullable String block;
    private int drawnRevision = -1;
    private int revision;
    private int standingRevision = -1;
    private String standing = "";
    private Text status = Text.EMPTY;
    private String network = "";
    private @Nullable Consumer<AutodeckSession> onProjectors;
    private @Nullable CellHit hover;

    /** How many lines of what the command line said are kept. */
    public static final int SAID_LINES = 32;
    /** How far the floor reaches past the drawing on each side. */
    public static final int FLOOR_MARGIN = 3;
    /** The least the floor spans. */
    public static final int FLOOR_LEAST = 12;

    private static int nextWindow;

    /** A session of a new drawing, on the computer at {@code host}. */
    public AutodeckSession(final IHostAddress host, final String name) {
        this.host = host;
        this.window = ++nextWindow;
        this.drawing = new AdkDrawing(name);
        this.say(AdkTexts.COMMAND.text());
    }

    /** The number its answers come back by. */
    public int window() {
        return this.window;
    }

    public IHostAddress host() {
        return this.host;
    }

    public AdkDrawing drawing() {
        return this.drawing;
    }

    /** The file it was opened from or last saved to; empty for a new drawing. */
    public String path() {
        return this.path;
    }

    /** The computer's network as its last answer named it; empty off any network, or before any answer. */
    public String network() {
        return this.network;
    }

    public boolean dirty() {
        return this.dirty;
    }

    public Tool tool() {
        return this.tool;
    }

    /** The block it draws with, by id, or null before one is chosen. */
    public @Nullable String block() {
        return this.block;
    }

    public Set<Integer> picked() {
        return this.picked;
    }

    /** The last lines the command line said, oldest first. */
    public List<String> said() {
        return this.said;
    }

    /** What the command line asks for now, or empty when it waits for a command. */
    public String asking() {
        return this.prompt.active() ? this.prompt.word() + "  " + GameText.resolve(this.prompt.asking()) + ":" : "";
    }

    /** The last thing the computer answered, for a status line. */
    public Text status() {
        return this.status;
    }

    /** The network's count of each block the drawing takes, by id, as last asked. */
    public Map<String, Long> stock() {
        return this.stock;
    }

    /** The projectors on the cable as last asked: each one's place, packed. */
    public List<long[]> projectors() {
        return this.projectors;
    }

    /** Where each projector stands from the computer, as {@code across,deep} blocks. */
    public List<String> projectorWhere() {
        return this.projectorWhere;
    }

    public List<AdkDrawing> drafts() {
        return this.drafts;
    }

    public List<Long> draftShort() {
        return this.draftShort;
    }

    /** The cell under the pointer in the view, for the coordinates a status line shows. */
    public @Nullable CellHit hover() {
        return this.hover;
    }

    /** Changes each time the drawing changes. */
    public int revision() {
        return this.revision;
    }

    /** Opens {@code text}, a drawing file's, as the drawing at {@code at}; false when it is no drawing. */
    public boolean open(final String at, final String text) {
        final Optional<AdkDrawing> read = AdkFile.read(text);
        if (read.isEmpty()) {
            this.say(AdkTexts.UNREADABLE.text());
            return false;
        }
        this.drawing = read.get();
        this.before = null;
        this.path = at;
        this.dirty = false;
        this.picked.clear();
        this.changed();
        this.askStock();
        return true;
    }

    /**
     * Takes {@code other} as the drawing, as Assist's draft chosen. The one it takes the place of is kept, and Undo
     * brings it back whole once there is nothing of the new one left to undo.
     */
    public void replace(final AdkDrawing other) {
        this.before = new Before(this.drawing, this.dirty);
        this.drawing = other.copy();
        this.picked.clear();
        this.dirty = true;
        this.changed();
        this.askStock();
    }

    /** Shows {@code other} as it is, asking nothing of the computer: a draft in its small view. */
    public void replaceQuietly(final AdkDrawing other) {
        this.drawing = other.copy();
        this.changed();
    }

    /** The drawing as it stands, changes not saved and all, as a file's text; written anew only when it changed. */
    String standing() {
        if (this.standingRevision != this.revision) {
            this.standingRevision = this.revision;
            this.standing = AdkFile.write(this.drawing);
        }
        return this.standing;
    }

    /** Takes the drawing as somebody else at the machine has it now, asking nothing of the computer. */
    void follow(final String text) {
        AdkFile.read(text).ifPresent(theirs -> {
            this.drawing = theirs;
            this.before = null;
            this.picked.clear();
            this.changed();
        });
    }

    /** Where the drawing is saved, and whether it changed since, as whoever changes it says. */
    void stands(final String at, final boolean changed) {
        this.path = at;
        this.dirty = changed;
    }

    /** The drawing's file text, its view kept as {@code view}. */
    public String fileText(final String view) {
        this.drawing.view(view);
        return AdkFile.write(this.drawing);
    }

    /**
     * The machine has the drawing at {@code at}, as it stood at {@code sent}, its {@link #revision} when it was sent:
     * one changed since is saved without its last changes, and still has something to lose.
     */
    public void saved(final String at, final int sent) {
        this.path = at;
        if (this.revision == sent) {
            this.dirty = false;
        }
        this.say(AdkTexts.SAVED.with(at));
    }

    /** Draws with another tool, the command it starts waiting for its points. */
    public void tool(final Tool other) {
        this.tool = other;
        this.prompt.cancel();
        switch (other) {
            case FILL -> this.start(new IAdkCommand.Asks("FILL", 2));
            case WALL -> this.start(new IAdkCommand.Asks("WALL", 2));
            default -> {
            }
        }
    }

    /** Draws with {@code id}. */
    public void use(final String id) {
        this.block = id;
        this.say(AdkTexts.USING.with(nameOf(id)));
    }

    /** Works on another layer, counted from 0, kept within the drawing's box. */
    public void layer(final int to) {
        this.drawing.layer(to);
        this.changed();
    }

    public void hideAbove(final boolean hide) {
        this.drawing.hideAbove(hide);
        this.changed();
    }

    public void ghostBelow(final boolean ghost) {
        this.drawing.ghostBelow(ghost);
        this.changed();
    }

    /** The layers the view shows, as the drawing's settings say. */
    public LayerView layers() {
        return LayerView.at(this.drawing.layer(), this.drawing.hideAbove(), this.drawing.ghostBelow());
    }

    /** The 3D view's scene, brought in step with the drawing first. */
    public ViewportScene scene() {
        if (this.drawnRevision != this.revision) {
            this.rebuild();
        }
        return this.scene;
    }

    /** A line typed at the command line: a command, or the point a waiting command asks for. */
    public void typed(final String line) {
        if (this.prompt.active()) {
            this.say(this.asking() + " " + line);
            final IAdkCommand done = this.prompt.typed(line, this.drawing.layer());
            if (done != null) {
                this.run(done);
            }
            return;
        }
        if (line.isBlank()) {
            return;
        }
        this.say(GameText.resolve(AdkTexts.COMMAND) + " " + line.toUpperCase(Locale.ROOT));
        this.run(AdkCommands.parse(line, this.drawing.layer()));
    }

    /** Stops the command waiting for its points. */
    public void cancel() {
        if (this.prompt.active()) {
            this.prompt.cancel();
            this.say(AdkTexts.CANCELLED.text());
        }
    }

    /** Runs a whole command, saying what it did. */
    public void run(final IAdkCommand command) {
        if (needsBlocks(command) && !ActiveDesktop.hasPart(ProgramParts.AUTODECK, ProgramParts.BLOCKS)) {
            this.say(PartSetup.leftOut(ProgramParts.AUTODECK, ProgramParts.BLOCKS));
            return;
        }
        if (!(command instanceof IAdkCommand.Undo)) {
            this.drawing.picking(this.picked);
        }
        switch (command) {
            case IAdkCommand.Asks asks -> this.start(asks);
            case IAdkCommand.Block b -> this.drawn(this.withBlock(id -> AdkTools.block(this.drawing, b.x(), b.y(),
                    b.z(), id)));
            case IAdkCommand.Fill f -> this.drawn(this.withBlock(id -> AdkTools.fill(this.drawing, f.a(), f.b(), id,
                    f.hollow())));
            case IAdkCommand.Wall w -> this.drawn(this.withBlock(id -> AdkTools.wall(this.drawing, w.x0(), w.z0(),
                    w.x1(), w.z1(), this.drawing.layer(), w.tall(), id)));
            case IAdkCommand.Erase e -> this.drawn(e.picked() ? this.onPicked(() -> AdkTools.erase(this.drawing,
                    this.picked)) : AdkTools.eraseBox(this.drawing, e.a(), e.b()));
            case IAdkCommand.Pick p -> this.pick(p);
            case IAdkCommand.Shift s -> this.repick(() -> AdkTools.shift(this.drawing, this.picked, s.dx(), s.dy(),
                    s.dz(), s.copy()));
            case IAdkCommand.Mirror m -> this.repick(() -> AdkTools.mirror(this.drawing, this.picked, m.acrossX()));
            case IAdkCommand.Rotate r -> this.repick(() -> AdkTools.rotate(this.drawing, this.picked, r.quarters()));
            case IAdkCommand.Layer l -> {
                this.layer(l.shown() - 1);
                this.say(AdkTexts.LAYER_NOW.with(this.drawing.layer() + 1, this.drawing.layers()));
            }
            case IAdkCommand.Use u -> this.useNamed(u.block());
            case IAdkCommand.Undo undo -> {
                final boolean undone = this.drawing.undo();
                if (undone) {
                    this.picked.clear();
                    this.picked.addAll(this.drawing.pickedBefore());
                }
                final boolean back = !undone && this.takeBackDrawing();
                this.say(undone || back ? AdkTexts.UNDONE.text() : AdkTexts.NOTHING_TO_UNDO.text());
                if (undone) {
                    this.touched();
                }
            }
            case IAdkCommand.Bom bom -> this.sayBom();
            case IAdkCommand.Request request -> this.requestShort();
            case IAdkCommand.Help help -> this.say(AdkTexts.HELP.text());
            case IAdkCommand.Unknown unknown -> this.say(AdkTexts.UNKNOWN.with(unknown.words()));
            default -> {
                // Project, Save, Export and Fit are the face's to do: it opens a dialog or moves its view.
            }
        }
    }

    @Override
    public boolean pressed(final Optional<CellHit> hit, final int button) {
        return false;
    }

    @Override
    public void clicked(final Optional<CellHit> hit, final int button) {
        if (hit.isEmpty()) {
            return;
        }
        final CellHit at = hit.get();
        if (Screen.hasShiftDown() && !at.floor()) {
            final int key = AdkDrawing.key(at.x(), at.y(), at.z());
            if (!this.picked.remove(key)) {
                this.picked.add(key);
            }
            this.revision++;
            return;
        }
        if (button == 1) {
            if (!at.floor()) {
                this.drawn(AdkTools.eraseBox(this.drawing, new int[] {at.x(), at.y(), at.z()},
                        new int[] {at.x(), at.y(), at.z()}));
            }
            return;
        }
        final int[] place = {at.nextX(), at.nextY(), at.nextZ()};
        if (this.prompt.active()) {
            final boolean erasing = "ERASE".equals(this.prompt.word()) || "MOVE".equals(this.prompt.word())
                    || "COPY".equals(this.prompt.word()) || "SELECT".equals(this.prompt.word());
            final int[] point = erasing && !at.floor() ? new int[] {at.x(), at.y(), at.z()} : place;
            this.say(this.asking() + " " + point[0] + "," + point[1] + "," + point[2]);
            final IAdkCommand done = this.prompt.point(point);
            if (done != null) {
                this.run(done);
                // A tool chosen on the ribbon keeps drawing: it waits for its next points.
                if (this.tool != Tool.BLOCK) {
                    this.tool(this.tool);
                }
            }
            return;
        }
        if (this.tool == Tool.BLOCK) {
            this.drawn(this.withBlock(id -> AdkTools.block(this.drawing, place[0], place[1], place[2], id)));
        }
    }

    @Override
    public void hovered(final Optional<CellHit> hit) {
        this.hover = hit.orElse(null);
    }

    /**
     * Asks the network's stock of every block the drawing takes, as many at a time as an answer carries; the bill of
     * materials is read again once every answer is in, a block no answer named counting as none in stock.
     */
    public void askStock() {
        final List<String> ids = new ArrayList<>(this.drawing.materials().keySet());
        this.stockComing.clear();
        this.stockAsked.clear();
        if (ids.isEmpty()) {
            this.stock.clear();
            this.stockPages = 0;
            return;
        }
        this.stockAsked.addAll(ids);
        this.stockPages = (ids.size() + AutodeckReplyPayload.MAX_ROWS - 1) / AutodeckReplyPayload.MAX_ROWS;
        for (int from = 0; from < ids.size(); from += AutodeckReplyPayload.MAX_ROWS) {
            this.send(AutodeckActionPayload.STOCK, String.join(";",
                    ids.subList(from, Math.min(ids.size(), from + AutodeckReplyPayload.MAX_ROWS))));
        }
    }

    /** What the drawing is short of in the network's stock, by id, the most short first. */
    public Map<String, Long> shortOf() {
        final Map<String, Long> missing = new LinkedHashMap<>();
        for (final Map.Entry<String, Integer> need : this.drawing.materials().entrySet()) {
            final Long have = this.stock.get(need.getKey());
            if (have != null && have < need.getValue()) {
                missing.put(need.getKey(), need.getValue() - have);
            }
        }
        return missing;
    }

    /** Requests what is short as Operations. */
    public void requestShort() {
        final Map<String, Long> missing = this.shortOf();
        if (missing.isEmpty()) {
            this.say(AdkTexts.NOTHING_SHORT.text());
            return;
        }
        // One request carries at most a reply's rows and a payload's text: a long list goes in as many as it takes.
        for (final String request : AdkRequests.batches(missing, AutodeckReplyPayload.MAX_ROWS,
                AutodeckActionPayload.MAX_ARG)) {
            this.send(AutodeckActionPayload.REQUEST, request);
        }
    }

    /** Asks for the projectors on the cable, then tells {@code then}. */
    public void askProjectors(@Nullable final Consumer<AutodeckSession> then) {
        this.onProjectors = then;
        this.send(AutodeckActionPayload.PROJECTORS, "");
    }

    /** Sends the drawing to the projector at {@code place}, as the dialog chose. */
    public void sendTo(final long place, final int turn, final boolean mirrored, final boolean layerByLayer,
                       final boolean missingOnly, final String view) {
        this.drawing.view(view);
        this.sendWithDrawing(AutodeckActionPayload.SEND, place + ";" + turn + ";" + (mirrored ? 1 : 0) + ";"
                + (layerByLayer ? 1 : 0) + ";" + (missingOnly ? 1 : 0));
    }

    /** Asks Assist for three drafts of {@code sentence}. */
    public void assist(final String sentence) {
        this.send(AutodeckActionPayload.ASSIST, sentence);
    }

    /** Has the network's printer print the drawing as a Create schematic. */
    public void printSchematic(final String view) {
        this.drawing.view(view);
        this.sendWithDrawing(AutodeckActionPayload.PRINT_SCHEMATIC, "");
    }

    /** What the computer answered this session. */
    public void accept(final AutodeckReplyPayload reply) {
        this.status = reply.message();
        this.network = reply.network();
        switch (reply.action()) {
            case AutodeckActionPayload.STOCK -> {
                for (int i = 0; i < Math.min(reply.words().size(), reply.numbers().size()); i++) {
                    this.stockComing.put(reply.words().get(i), reply.numbers().get(i));
                }
                this.stockPages = Math.max(0, this.stockPages - 1);
                if (this.stockPages == 0) {
                    // Every answer in: what none of them named is none in stock, never taken as enough.
                    this.stock.clear();
                    for (final String id : this.stockAsked) {
                        this.stock.put(id, this.stockComing.getOrDefault(id, 0L));
                    }
                }
                if (!reply.ok()) {
                    this.say(reply.message());
                }
            }
            case AutodeckActionPayload.PROJECTORS -> {
                this.projectors.clear();
                this.projectorWhere.clear();
                for (int i = 0; i < Math.min(reply.words().size(), reply.numbers().size()); i++) {
                    this.projectors.add(new long[] {reply.numbers().get(i)});
                    this.projectorWhere.add(reply.words().get(i));
                }
                if (this.onProjectors != null) {
                    this.onProjectors.accept(this);
                    this.onProjectors = null;
                }
            }
            case AutodeckActionPayload.ASSIST -> {
                this.drafts.clear();
                this.draftShort.clear();
                for (int i = 0; i < reply.words().size(); i++) {
                    AdkFile.read(reply.words().get(i)).ifPresent(this.drafts::add);
                    this.draftShort.add(i < reply.numbers().size() ? reply.numbers().get(i) : 0L);
                }
                this.say(reply.message());
            }
            default -> {
                this.say(reply.message());
                if (reply.action() == AutodeckActionPayload.REQUEST && reply.ok()) {
                    this.askStock();
                }
            }
        }
    }

    /** The blocks of the player's inventory the drawing can use, by id, with how many the player holds. */
    public static Map<String, Integer> inventoryBlocks() {
        final Map<String, Integer> blocks = new LinkedHashMap<>();
        final Minecraft game = Minecraft.getInstance();
        if (game.player == null) {
            return blocks;
        }
        for (final ItemStack stack : game.player.getInventory().items) {
            if (stack.getItem() instanceof BlockItem item && item.getBlock() != Blocks.AIR) {
                blocks.merge(BuiltInRegistries.BLOCK.getKey(item.getBlock()).toString(), stack.getCount(),
                        Integer::sum);
            }
        }
        return blocks;
    }

    /** A block's name as the player knows it. */
    public static String nameOf(final String id) {
        return blockOf(id).getName().getString();
    }

    /** A block by its id; air for one the game does not know. */
    public static Block blockOf(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(key);
    }

    /** Says a line at the command line. */
    public void say(final Text text) {
        this.say(GameText.resolve(text));
    }

    /* FILL and WALL, whole or still waiting for their points, take their blocks from the Block Library. */
    private static boolean needsBlocks(final IAdkCommand command) {
        return command instanceof IAdkCommand.Fill || command instanceof IAdkCommand.Wall
                || command instanceof IAdkCommand.Asks asks
                && (asks.word().startsWith("FILL") || asks.word().startsWith("WALL"));
    }

    private void say(final String line) {
        this.said.add(line);
        while (this.said.size() > SAID_LINES) {
            this.said.removeFirst();
        }
    }

    private void start(final IAdkCommand.Asks asks) {
        if (asks.points() == 0) {
            // What the command alone wants, rather than every command there is.
            final Text wanted = switch (asks.word()) {
                case "ROTATE" -> AdkTexts.ASK_ROTATE.text();
                case "MIRROR" -> AdkTexts.ASK_MIRROR.text();
                case "LAYER" -> AdkTexts.ASK_LAYER.with(this.drawing.layer() + 1, AdkDrawing.SIDE);
                case "USE" -> AdkTexts.ASK_USE.text();
                default -> AdkTexts.HELP.text();
            };
            this.say(wanted);
            return;
        }
        this.prompt.start(asks);
    }

    /* Brings back the drawing a draft took the place of; false when none did. */
    private boolean takeBackDrawing() {
        if (this.before == null) {
            return false;
        }
        this.drawing = this.before.drawing();
        this.dirty = this.before.dirty();
        this.before = null;
        this.picked.clear();
        this.changed();
        this.askStock();
        return true;
    }

    private int withBlock(final ToIntFunction<String> draw) {
        if (this.block == null) {
            this.say(AdkTexts.NO_BLOCK.text());
            return 0;
        }
        return draw.applyAsInt(this.block);
    }

    private int onPicked(final IntSupplier act) {
        if (this.picked.isEmpty()) {
            this.say(AdkTexts.NOTHING_PICKED.text());
            return 0;
        }
        final int changed = act.getAsInt();
        this.picked.clear();
        return changed;
    }

    /* Picks the blocks a Select names, over the ones picked already, or none at all. */
    private void pick(final IAdkCommand.Pick what) {
        if (what.none()) {
            this.picked.clear();
        }
        for (final int key : this.drawing.cells().keySet()) {
            if (what.holds(AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key))) {
                this.picked.add(key);
            }
        }
        this.revision++;
        this.say(AdkTexts.PICKED.with(this.picked.size()));
    }

    private void repick(final Supplier<Set<Integer>> act) {
        if (this.picked.isEmpty()) {
            this.say(AdkTexts.NOTHING_PICKED.text());
            return;
        }
        final Set<Integer> landed = act.get();
        this.picked.clear();
        this.picked.addAll(landed);
        this.drawn(landed.size());
    }

    private void drawn(final int changed) {
        if (changed > 0) {
            this.say(AdkTexts.BLOCKS.with(changed));
            this.touched();
        } else if (this.drawing.count() >= AdkDrawing.MOST_BLOCKS) {
            this.say(AdkTexts.FULL.text());
        }
    }

    private void touched() {
        this.dirty = true;
        this.changed();
        this.askStock();
    }

    private void changed() {
        this.revision++;
    }

    private void useNamed(final String typed) {
        final String wanted = typed.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        final ResourceLocation key = ResourceLocation.tryParse(wanted.contains(":") ? wanted : "minecraft:" + wanted);
        if (key != null && BuiltInRegistries.BLOCK.containsKey(key)) {
            this.use(key.toString());
            return;
        }
        for (final String id : inventoryBlocks().keySet()) {
            if (nameOf(id).equalsIgnoreCase(typed.trim())) {
                this.use(id);
                return;
            }
        }
        this.say(AdkTexts.NO_SUCH_BLOCK.with(typed));
    }

    private void sayBom() {
        final List<String> parts = new ArrayList<>();
        for (final Map.Entry<String, Integer> material : this.drawing.materials().entrySet()) {
            parts.add(material.getValue() + " " + nameOf(material.getKey()));
        }
        this.say(AdkTexts.BOM_LINE.with(String.join(", ", parts)));
        final Map<String, Long> missing = this.shortOf();
        if (missing.isEmpty()) {
            this.say(AdkTexts.NOTHING_SHORT.text());
            return;
        }
        final List<String> lacking = new ArrayList<>();
        missing.forEach((id, amount) -> lacking.add(amount + " " + nameOf(id)));
        this.say(AdkTexts.SHORT_LINE.with(String.join(", ", lacking)));
    }

    /* The scene again from the drawing: its blocks, the picked ones, and a floor past its edges. */
    private void rebuild() {
        this.scene.clear();
        for (final Map.Entry<Integer, Integer> cell : this.drawing.cells().entrySet()) {
            final int key = cell.getKey();
            this.scene.put(AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key),
                    blockOf(this.drawing.blocks().get(cell.getValue())).defaultBlockState(), CellLook.NORMAL);
        }
        for (final int key : this.picked) {
            this.scene.pick(AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key), true);
        }
        final int[] box = this.drawing.bounds();
        final int spanX = Math.max(FLOOR_LEAST, box[3] - box[0] + 1 + 2 * FLOOR_MARGIN);
        final int spanZ = Math.max(FLOOR_LEAST, box[5] - box[2] + 1 + 2 * FLOOR_MARGIN);
        final int middleX = (box[0] + box[3]) / 2;
        final int middleZ = (box[2] + box[5]) / 2;
        this.scene.floor(new ViewportScene.Floor(middleX - spanX / 2, middleZ - spanZ / 2,
                middleX - spanX / 2 + spanX - 1, middleZ - spanZ / 2 + spanZ - 1, 0));
        this.drawnRevision = this.revision;
    }

    private void send(final int action, final String arg) {
        PacketDistributor.sendToServer(new AutodeckActionPayload(this.host, this.window, action, arg));
    }

    /*
     * An action that takes the drawing: the drawing packed and sent in its parts first, then the action naming that
     * transfer and how many cells it holds, which the computer checks before it uses it.
     */
    private void sendWithDrawing(final int action, final String arg) {
        final int transfer = ++this.transfers;
        final List<byte[]> parts = AdkPacked.parts(AdkPacked.pack(this.drawing));
        for (int i = 0; i < parts.size(); i++) {
            PacketDistributor.sendToServer(new AutodeckPartPayload(this.host, this.window, transfer, i, parts.size(),
                    parts.get(i)));
        }
        PacketDistributor.sendToServer(new AutodeckActionPayload(this.host, this.window, action, arg, transfer,
                this.drawing.count()));
    }

    /* The drawing a draft took the place of, and whether it had changes not saved. */
    private record Before(AdkDrawing drawing, boolean dirty) {
    }

    /** The tool a click on the drawing uses. */
    public enum Tool {
        BLOCK,
        FILL,
        WALL
    }
}
