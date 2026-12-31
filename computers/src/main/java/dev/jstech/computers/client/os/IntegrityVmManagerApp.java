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
import dev.jstech.computers.operation.payload.desktop.VmCommandPayload;
import dev.jstech.computers.operation.payload.desktop.VmTablePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Pakard's Integrity VM Manager on PK-UX (computers/docs/design/virtual-machines.md): the server's guests with their
 * state, system, cores, memory and how busy they are; Create VM, Start, Stop, Console and Modify; what the host keeps
 * and gives as two bars, the chosen guest's card, and each running guest's busyness over the last game hour.
 */
@PaletteHolder
@TextHolder
public final class IntegrityVmManagerApp implements IMenuedApp {

    private final IHostAddress host;
    private final ContextMenu context = new ContextMenu(110, 11);
    private final ProgramMenus menus = new ProgramMenus(this, "integrity_vm_manager").file(FILE, List::of)
            .add(VIEW, () -> List.of(ProgramMenus.refresh(this::askTable)))
            .add(ACTIONS, this::actionLines).help(HELP);
    private final Consumer<VmTablePayload> listener = this::onTable;
    /* Each running guest's busyness, a sample a second, the oldest first. */
    private final Map<String, Deque<Integer>> history = new HashMap<>();
    private final Every sampling = new Every(SAMPLE_GAP_MS);
    private VmTablePayload table;
    private int tab;
    private int chosen = -1;
    /* The first guest on the page, for a server with more of them than its list shows at once. */
    private int scroll;
    private final ScrollBar bar = new ScrollBar(this::mostScroll, this::firstShown, v -> this.scroll = v);
    private boolean draggingBar;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    /* What the status line says of a button that had nothing to act on; empty for none. */
    private Text hint = Text.EMPTY;
    /* The Create or Modify dialog while it is open: whether it modifies, and what it holds. */
    private boolean dialog;
    private boolean modifying;
    private final TypedText dialogName = new TypedText(MOST_NAME, IntegrityVmManagerApp::namable);
    private boolean dialogLinux;
    private int dialogCores = 1;
    private int dialogMb = 2_048;
    private int dialogX;
    private int dialogY;
    private final DrawnDialog machineBox = new DrawnDialog(() -> GameText.resolve(this.modifying
            ? DIALOG_MODIFY.with(this.dialogName.text()) : DIALOG_CREATE.text()), () -> this.dialog,
            this::drawDialog, () -> this.dialog = false);
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = 11;
    private static final int TAB_H = 13;
    private static final int BUTTON_H = 13;
    private static final int ROW_H = 11;
    private static final int ROWS = 5;
    private static final int BAR_W = 5;
    /* How many colours the guests' lines have between them. */
    private static final int GUEST_COLOURS = 4;
    private static final int STATUS_H = 11;
    private static final int LABEL_W = 44;
    private static final int CARD_W = 118;
    /* The chosen guest's card: four lines of the small letters, each clear of the next. */
    private static final int CARD_LINE_H = 9;
    private static final int CARD_H = 4 * CARD_LINE_H + 4;
    private static final int SAMPLES = 50;
    /* How soon after a sample the next may be taken: short of the second between two of this window's own. */
    private static final long SAMPLE_GAP_MS = 750L;
    private static final long ASK_EVERY_TICKS = 20L;
    private static final int MB_STEP = 512;
    private static final int DIALOG_W = 190;
    private static final int MOST_NAME = 24;
    private static final int DIALOG_H = 80;
    private static final String CONSOLE = "vm_console";
    /** The manager's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID,
            "program/integrity_vm_manager", new Colours(0xFF7A6E62, 0xFF3C6E9A, 0xFF5E9A4A, 0xFFB0803A, 0xFF8A4A8A,
                    0xFFFAF8EE, 0xFFE0DCCB, 0xFFFFFFFF, 0xFF2E8A3A, 0xFF8A8078, 0xFFA02020));

    private static final TextKey TITLE = TextKey.of("jsc.integrity_vm.title", "Integrity VM Manager: %s");
    private static final TextKey FILE = TextKey.of("jsc.integrity_vm.file", "File");
    private static final TextKey VIEW = TextKey.of("jsc.integrity_vm.view", "View");
    private static final TextKey ACTIONS = TextKey.of("jsc.integrity_vm.actions", "Actions");
    private static final TextKey HELP = TextKey.of("jsc.integrity_vm.help", "Help");
    private static final TextKey TAB_VMS = TextKey.of("jsc.integrity_vm.tab_vms", "Virtual Machines");
    private static final TextKey TAB_HOST = TextKey.of("jsc.integrity_vm.tab_host", "Host Resources");
    private static final TextKey TAB_STORAGE = TextKey.of("jsc.integrity_vm.tab_storage", "Storage");
    private static final TextKey TAB_NETWORK = TextKey.of("jsc.integrity_vm.tab_network", "Network");
    private static final TextKey CREATE = TextKey.of("jsc.integrity_vm.create", "Create VM...");
    private static final TextKey START = TextKey.of("jsc.integrity_vm.start", "Start");
    private static final TextKey STOP = TextKey.of("jsc.integrity_vm.stop", "Stop");
    private static final TextKey CONSOLE_BUTTON = TextKey.of("jsc.integrity_vm.console", "Console");
    private static final TextKey MODIFY = TextKey.of("jsc.integrity_vm.modify", "Modify...");
    private static final TextKey REMOVE = TextKey.of("jsc.integrity_vm.remove", "Remove");
    private static final TextKey NAME = TextKey.of("jsc.integrity_vm.name", "Name");
    private static final TextKey STATE = TextKey.of("jsc.integrity_vm.state", "State");
    private static final TextKey GUEST_OS = TextKey.of("jsc.integrity_vm.guest_os", "Guest OS");
    private static final TextKey VCPUS = TextKey.of("jsc.integrity_vm.vcpus", "VCPUs");
    private static final TextKey MEMORY = TextKey.of("jsc.integrity_vm.memory", "Memory");
    private static final TextKey CPU = TextKey.of("jsc.integrity_vm.cpu", "CPU");
    private static final TextKey ON = TextKey.of("jsc.integrity_vm.on", "On (OS)");
    private static final TextKey OFF = TextKey.of("jsc.integrity_vm.off", "Off");
    private static final TextKey HOST_LINE = TextKey.of("jsc.integrity_vm.host_line",
            "Host %s: what is given, what is free");
    private static final TextKey CORES = TextKey.of("jsc.integrity_vm.cores", "Cores");
    private static final TextKey HOST = TextKey.of("jsc.integrity_vm.host", "host");
    private static final TextKey CORES_FREE = TextKey.of("jsc.integrity_vm.cores_free", "%s free");
    private static final TextKey GB_FREE = TextKey.of("jsc.integrity_vm.gb_free", "%s GB free");
    private static final CountText CARD_CORES = new CountText(
            TextKey.of("jsc.integrity_vm.card_cores.one", "%s: %s VCPU, %s"),
            TextKey.of("jsc.integrity_vm.card_cores.many", "%s: %s VCPUs, %s"));
    private static final TextKey CARD_DISK = TextKey.of("jsc.integrity_vm.card_disk", "Disk: /dev/rdisk/disk%s");
    private static final TextKey CARD_NET = TextKey.of("jsc.integrity_vm.card_net", "Net: vswitch lan0");
    private static final TextKey CARD_PAYS = TextKey.of("jsc.integrity_vm.card_pays", "Pays %s %% to run");
    private static final TextKey GRAPH = TextKey.of("jsc.integrity_vm.graph",
            "CPU of each running guest, the last hour");
    private static final CountText MACHINES = new CountText(
            TextKey.of("jsc.integrity_vm.machines.one", "%s virtual machine, %s running"),
            TextKey.of("jsc.integrity_vm.machines.many", "%s virtual machines, %s running"));
    private static final CountText HOST_KEEPS = new CountText(
            TextKey.of("jsc.integrity_vm.host_keeps.one", "Host keeps %s core and %s"),
            TextKey.of("jsc.integrity_vm.host_keeps.many", "Host keeps %s cores and %s"));
    private static final TextKey CHOOSE_FIRST = TextKey.of("jsc.integrity_vm.choose_first",
            "Choose a virtual machine in the list first.");
    private static final TextKey NO_HYPERVISOR = TextKey.of("jsc.integrity_vm.no_hypervisor",
            "This server runs no Integrity VM.");
    private static final TextKey IN_ALL = TextKey.of("jsc.integrity_vm.in_all", "In all");
    private static final TextKey KEPT = TextKey.of("jsc.integrity_vm.kept", "Kept by the host");
    private static final TextKey GIVEN = TextKey.of("jsc.integrity_vm.given", "Given to running guests");
    private static final TextKey FREE = TextKey.of("jsc.integrity_vm.free", "Free");
    private static final TextKey STORAGE_LINE = TextKey.of("jsc.integrity_vm.storage_line",
            "%s   /dev/rdisk/disk%s   backing store on the host's disk");
    private static final TextKey NETWORK_LINE = TextKey.of("jsc.integrity_vm.network_line",
            "%s   vswitch lan0   one virtual network card");
    private static final TextKey DIALOG_CREATE = TextKey.of("jsc.integrity_vm.dialog_create", "Create Virtual Machine");
    private static final TextKey DIALOG_MODIFY = TextKey.of("jsc.integrity_vm.dialog_modify", "Modify %s");
    private static final TextKey OK = TextKey.of("jsc.integrity_vm.ok", "OK");
    private static final TextKey CANCEL = TextKey.of("jsc.integrity_vm.cancel", "Cancel");
    private static final TextKey LINUX = TextKey.of("jsc.integrity_vm.linux", "Linux");
    private static final TextKey HOST_SYSTEM = TextKey.of("jsc.integrity_vm.host_system", "PK-UX (the host's)");
    private static final TextKey MB = TextKey.of("jsc.integrity_vm.mb", "%s MB");

    public IntegrityVmManagerApp(final IHostAddress host) {
        this.host = host;
        VmTables.listen(listener);
        askTable();
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with(table == null ? "" : table.host()));
    }

    @Override
    public int defaultWidth() {
        return 440;
    }

    @Override
    public int defaultHeight() {
        return 270;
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
        refreshIfDue();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        page(g, font, x, y, width, height, mouseX, mouseY, partialTick);
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        menus.render(g, ctx, x, y, width, height);
        if (dialog) {
            machineBox.show(g, ctx, DIALOG_W, DIALOG_H, x, y, width, height);
        }
        if (context.isOpen()) {
            context.render(g, ctx);
        }
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    /* The tabs and the one in front, with the status line. */
    private void page(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                      final int height, final int mouseX, final int mouseY, final float partialTick) {
        int tx = x + 3;
        final List<TextKey> tabs = List.of(TAB_VMS, TAB_HOST, TAB_STORAGE, TAB_NETWORK);
        for (int i = 0; i < tabs.size(); i++) {
            final String words = GameText.resolve(tabs.get(i));
            final int w = font.width(words) + 12;
            skin.tab(g, font, tx, y + MENU_H + 1, w, TAB_H, words, i == tab);
            tx += w + 1;
        }
        final int body = y + MENU_H + TAB_H + 3;
        if (table == null || table.hypervisor().isEmpty()) {
            Draw.text(g, font, table == null ? "" : GameText.resolve(NO_HYPERVISOR), x + 6, body + 4, skin.dim());
            return;
        }
        if (tab == 0) {
            renderMachines(g, font, x, body, width, y + height - STATUS_H, mouseX, mouseY);
        } else {
            renderOtherTab(g, font, x, body, width);
        }
        placeBar();
        bar.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        renderStatus(g, font, x, y + height - STATUS_H, width);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (dialog) {
            clickDialog(mouseX, mouseY);
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        if (mouseY < lastY + MENU_H + TAB_H + 1) {
            int tx = lastX + 3;
            final List<TextKey> tabs = List.of(TAB_VMS, TAB_HOST, TAB_STORAGE, TAB_NETWORK);
            for (int i = 0; i < tabs.size(); i++) {
                final int w = font.width(GameText.resolve(tabs.get(i))) + 12;
                if (mouseX >= tx && mouseX < tx + w) {
                    tab = i;
                    scroll = firstShown();
                }
                tx += w + 1;
            }
            return;
        }
        if (table == null) {
            return;
        }
        placeBar();
        if (mostScroll() > 0 && bar.contains(mouseX, mouseY)) {
            draggingBar = bar.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (tab != 0) {
            return;
        }
        final int body = lastY + MENU_H + TAB_H + 3;
        if (mouseY >= body && mouseY < body + BUTTON_H) {
            clickButton(font, mouseX);
            return;
        }
        final int rowsTop = body + BUTTON_H + 3 + ROW_H;
        final int index = (int) ((mouseY - rowsTop) / ROW_H);
        if (mouseY >= rowsTop && index >= 0 && index < ROWS && firstShown() + index < table.rows().size()) {
            chosen = firstShown() + index;
            hint = Text.EMPTY;
            if (button == 1) {
                context.open(guestItems(), (int) mouseX, (int) mouseY, lastX, lastY, lastW, lastH);
            }
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (draggingBar) {
            bar.mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        draggingBar = false;
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (dialog || context.isOpen() || mostScroll() == 0) {
            return false;
        }
        scroll = Math.max(0, Math.min(mostScroll(), firstShown() + (delta > 0 ? -1 : 1)));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (context.isOpen()) {
            return context.keyPressed(key, scanCode, modifiers);
        }
        if (!dialog) {
            return menus.keyPressed(key, scanCode, modifiers);
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            dialog = false;
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            confirmDialog();
        } else if (!modifying) {
            dialogName.press(key, modifiers);
        }
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (!dialog || modifying) {
            return false;
        }
        dialogName.type(c);
        return true;
    }

    @Override
    public boolean takesTyping() {
        return dialog;
    }

    @Override
    public boolean wantsEscape() {
        return dialog || context.isOpen() || menus.isOpen();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .number("chosen", () -> this.chosen, told -> this.chosen = told)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told))
                .on("dialog", () -> this.dialog, told -> this.dialog = told)
                .on("modifying", () -> this.modifying, told -> this.modifying = told)
                .text("name", this.dialogName::text, this.dialogName::follow)
                .on("linux", () -> this.dialogLinux, told -> this.dialogLinux = told)
                .number("cores", () -> this.dialogCores, told -> this.dialogCores = Math.max(1, told))
                .number("memory", () -> this.dialogMb, told -> this.dialogMb = Math.max(MB_STEP, told));
    }

    @Override
    public void onClosed() {
        VmTables.forget(listener);
    }

    /* A table came back: the one for this server is kept, and each running guest's busyness sampled. */
    private void onTable(final VmTablePayload payload) {
        if (!payload.hostPos().equals(host) || VmTablePayload.ZONES.equals(payload.hypervisor())) {
            return;
        }
        this.table = payload;
        // One sample a second whoever asked: every window on this server hears each answer.
        final boolean sample = history.isEmpty() || sampling.due();
        for (final VmTablePayload.Row row : sample ? payload.rows() : List.<VmTablePayload.Row>of()) {
            final Deque<Integer> samples = history.computeIfAbsent(row.name(), any -> new ArrayDeque<>());
            samples.addLast(row.running() ? row.cpuPercent() : 0);
            while (samples.size() > SAMPLES) {
                samples.removeFirst();
            }
        }
        if (chosen >= payload.rows().size()) {
            chosen = payload.rows().isEmpty() ? -1 : 0;
        }
    }

    /* Asks for the table again once a second while the window is open, which is what samples the graph. */
    private void refreshIfDue() {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        final long now = mc.level.getGameTime();
        if (now - askedAt >= ASK_EVERY_TICKS) {
            askTable();
        }
    }

    private void askTable() {
        ask(VmCommandPayload.read(host));
    }

    private void ask(final VmCommandPayload payload) {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(payload);
    }

    private VmTablePayload.Row chosenRow() {
        return table == null || chosen < 0 || chosen >= table.rows().size() ? null : table.rows().get(chosen);
    }

    /* How many guests the page shows at once: its other pages have no buttons, and so a row more. */
    private int shownRows() {
        return tab == 0 ? ROWS : ROWS + 1;
    }

    /* How far the list goes down: none on the host's own page, which lists no guest. */
    private int mostScroll() {
        return table == null || tab == 1 ? 0 : Math.max(0, table.rows().size() - shownRows());
    }

    /* The first guest on the page, held to the list as it stands now, which may have grown shorter. */
    private int firstShown() {
        return Math.max(0, Math.min(scroll, mostScroll()));
    }

    /* Where the guests' scroll bar stands: down the right edge of the page's list, under its headings. */
    private void placeBar() {
        final int body = lastY + MENU_H + TAB_H + 3;
        final int listTop = tab == 0 ? body + BUTTON_H + 3 + ROW_H : body;
        final int listH = tab == 0 ? ROW_H * ROWS : ROW_H * (ROWS + 2) - 2;
        bar.setBounds(lastX + lastW - 5 - BAR_W, listTop + 1, BAR_W, listH);
    }

    /* The Virtual Machines page: buttons, the guests, the host's bars and the chosen guest's card, the graph. */
    private void renderMachines(final GuiGraphics g, final Font font, final int x, final int top, final int width,
                                final int bottom, final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        int bx = x + 4;
        for (final TextKey label : List.of(CREATE, START, STOP, CONSOLE_BUTTON, MODIFY)) {
            final String words = GameText.resolve(label);
            final int w = font.width(words) + 12;
            final boolean over = mouseX >= bx && mouseX < bx + w && mouseY >= top && mouseY < top + BUTTON_H;
            skin.button(g, font, bx, top, w, BUTTON_H, words, over, false, label == CONSOLE_BUTTON);
            bx += w + 4;
        }
        final int listTop = top + BUTTON_H + 3;
        final int listH = ROW_H * (ROWS + 1) + 2;
        skin.field(g, x + 4, listTop, width - 8, listH, false);
        final int[] cols = {x + 16, x + 16 + (width - 24) * 22 / 100, x + 16 + (width - 24) * 40 / 100,
            x + 16 + (width - 24) * 66 / 100, x + 16 + (width - 24) * 76 / 100, x + 16 + (width - 24) * 88 / 100};
        final TextKey[] heads = {NAME, STATE, GUEST_OS, VCPUS, MEMORY, CPU};
        g.fill(x + 5, listTop + 1, x + width - 5, listTop + ROW_H, skin.panelBg());
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), cols[i], listTop + 2, skin.text());
        }
        final List<VmTablePayload.Row> rows = table.rows();
        final int first = firstShown();
        final int last = Math.min(first + ROWS, rows.size());
        for (int i = first; i < last; i++) {
            final VmTablePayload.Row row = rows.get(i);
            final int ry = listTop + ROW_H * (i - first + 1) + 1;
            skin.listRow(g, x + 5, ry, width - 10, ROW_H, false, i == chosen);
            final int ink = skin.listRowText(i == chosen);
            g.fill(x + 8, ry + 3, x + 13, ry + 8, row.running() ? c.running() : c.off());
            Draw.text(g, font, Texts.clip(font, row.name(), cols[1] - cols[0] - 4), cols[0], ry + 2, ink);
            Draw.text(g, font, GameText.resolve(row.running() ? ON : OFF), cols[1], ry + 2, ink);
            Draw.text(g, font, Texts.clip(font, row.system(), cols[3] - cols[2] - 4), cols[2], ry + 2, ink);
            Draw.text(g, font, String.valueOf(row.vcpus()), cols[3], ry + 2, ink);
            Draw.text(g, font, memory(row.memoryMb()), cols[4], ry + 2, ink);
            Draw.text(g, font, row.running() ? row.cpuPercent() + " %" : "-", cols[5], ry + 2, ink);
        }
        int y = listTop + listH + 4;
        final String hostLine = GameText.resolve(HOST_LINE.with(table.host()));
        Draw.text(g, font, hostLine, x + 4, y, skin.text());
        g.fill(x + 8 + font.width(hostLine), y + 4, x + width - 4, y + 5, skin.edge());
        y += 11;
        final int barX = x + 4 + LABEL_W;
        final String coresFree = GameText.resolve(CORES_FREE.with(table.freeCores()));
        final String memoryFree = GameText.resolve(GB_FREE.with(String.format(Locale.ROOT, "%.1f",
                table.freeMb() / 1024.0)));
        // The bars give up what the words beside them need, whatever the language, so the card covers neither.
        final int barW = width - LABEL_W - CARD_W - Math.max(font.width(coresFree), font.width(memoryFree)) - 16;
        drawBar(g, font, c, x, y, barX, barW, CORES, table.hostCores(), table.keptCores(), true);
        Draw.text(g, font, coresFree, barX + barW + 4, y + 1, skin.dim());
        drawBar(g, font, c, x, y + 13, barX, barW, MEMORY, table.hostMb(), table.keptMb(), false);
        Draw.text(g, font, memoryFree, barX + barW + 4, y + 14, skin.dim());
        drawCard(g, font, x + width - CARD_W - 4, y - 2);
        y += CARD_H;
        Draw.text(g, font, GameText.resolve(GRAPH), x + 4, y, skin.text());
        // The names of the guests the list shows, as many as fit beside the title; the list scrolled names the others.
        final int titleRight = x + 4 + font.width(GameText.resolve(GRAPH)) + 6;
        int lx = x + width - 6;
        for (int i = last - 1; i >= first; i--) {
            if (!rows.get(i).running()) {
                continue;
            }
            final String name = rows.get(i).name();
            lx -= font.width(name);
            if (lx - 8 < titleRight) {
                break;
            }
            Draw.text(g, font, name, lx, y, skin.text());
            for (int column = 0; column < 6; column++) {
                if (drawnAt(i, column)) {
                    g.fill(lx - 8 + column, y + 1, lx - 7 + column, y + 7, guestColour(c, i));
                }
            }
            lx -= 14;
        }
        drawGraph(g, c, x + 4, y + 10, width - 8, bottom - y - 13);
    }

    /* One of the host's bars: the host's share, then each running guest's, then what is free. */
    private void drawBar(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                         final int barX, final int barW, final TextKey label, final int total, final int kept,
                         final boolean cores) {
        Draw.text(g, font, GameText.resolve(label), x + 4, y + 1, skin.text());
        g.fill(barX, y, barX + barW, y + 10, c.barEmpty());
        Draw.outline(g, barX, y, barW, 10, skin.edge());
        int at = barX + 1;
        final int inner = barW - 2;
        final int keptW = total <= 0 ? 0 : inner * kept / total;
        g.fill(at, y + 1, at + keptW, y + 9, c.host());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(HOST), keptW - 2), at + 2, y + 1, c.barEmpty());
        at += keptW;
        for (int i = 0; i < table.rows().size(); i++) {
            final VmTablePayload.Row row = table.rows().get(i);
            if (!row.running()) {
                continue;
            }
            final int w = total <= 0 ? 0 : inner * (cores ? row.vcpus() : row.memoryMb()) / total;
            g.fill(at, y + 1, at + w, y + 9, guestColour(c, i));
            Draw.text(g, font, Texts.clip(font, row.name(), w - 2), at + 2, y + 1, c.barEmpty());
            at += w;
        }
    }

    /* The chosen guest's card: its cores and memory, its disk, its network, what it pays to run. */
    private void drawCard(final GuiGraphics g, final Font font, final int x, final int y) {
        final VmTablePayload.Row row = chosenRow();
        skin.field(g, x, y, CARD_W, CARD_H, false);
        if (row == null) {
            return;
        }
        final List<String> lines = List.of(GameText.resolve(CARD_CORES.of(row.vcpus(), row.name(), row.vcpus(),
                memory(row.memoryMb()))), GameText.resolve(CARD_DISK.with(10 + row.number())),
                GameText.resolve(CARD_NET), GameText.resolve(CARD_PAYS.with(table.overhead())));
        for (int i = 0; i < lines.size(); i++) {
            Texts.small(g, font, Texts.clip(font, lines.get(i), Texts.smallFits(CARD_W - 6)), x + 3,
                    y + 2 + i * CARD_LINE_H, skin.text());
        }
    }

    /* Each running guest's busyness over the last game hour, a line a guest, on a light grid. */
    private void drawGraph(final GuiGraphics g, final Colours c, final int x, final int y, final int w, final int h) {
        if (h < 8) {
            return;
        }
        g.fill(x, y, x + w, y + h, c.graphBg());
        for (int i = 1; i < 6; i++) {
            g.fill(x + w * i / 6, y, x + w * i / 6 + 1, y + h, c.grid());
        }
        g.fill(x, y + h / 2, x + w, y + h / 2 + 1, c.grid());
        Draw.outline(g, x, y, w, h, skin.edge());
        for (int i = 0; i < table.rows().size(); i++) {
            final VmTablePayload.Row row = table.rows().get(i);
            final Deque<Integer> samples = history.get(row.name());
            if (!row.running() || samples == null || samples.size() < 2) {
                continue;
            }
            final List<Integer> points = new ArrayList<>(samples);
            final int colour = guestColour(c, i);
            for (int s = 1; s < points.size(); s++) {
                final int x0 = x + 1 + (w - 2) * (SAMPLES - points.size() + s - 1) / (SAMPLES - 1);
                final int x1 = x + 1 + (w - 2) * (SAMPLES - points.size() + s) / (SAMPLES - 1);
                final int y0 = y + h - 2 - (h - 4) * points.get(s - 1) / 100;
                final int y1 = y + h - 2 - (h - 4) * points.get(s) / 100;
                for (int px = x0; px <= x1; px++) {
                    if (!drawnAt(i, px - x)) {
                        continue;
                    }
                    final int py = x1 == x0 ? y1 : y0 + (y1 - y0) * (px - x0) / (x1 - x0);
                    g.fill(px, py, px + 1, py + 2, colour);
                }
            }
        }
    }

    /* The other pages: the host's figures, each guest's backing store, each guest's network card. */
    private void renderOtherTab(final GuiGraphics g, final Font font, final int x, final int top, final int width) {
        skin.field(g, x + 4, top, width - 8, ROW_H * (ROWS + 2), false);
        if (tab == 1) {
            renderHost(g, font, x + 8, top + 3, width - 16);
            return;
        }
        final int first = firstShown();
        for (int i = 0; i < Math.min(shownRows(), table.rows().size()); i++) {
            final VmTablePayload.Row row = table.rows().get(first + i);
            final TextKey line = tab == 2 ? STORAGE_LINE : NETWORK_LINE;
            final String words = tab == 2 ? GameText.resolve(line.with(row.name(), 10 + row.number()))
                    : GameText.resolve(line.with(row.name()));
            Draw.text(g, font, Texts.clip(font, words, width - 16), x + 8, top + 3 + i * ROW_H, skin.text());
        }
    }

    /* The host's cores and memory, a column each: what there is, what the host keeps, what is given, what is left. */
    private void renderHost(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        final TextKey[] lines = {IN_ALL, KEPT, GIVEN, FREE};
        final int[] cores = {table.hostCores(), table.keptCores(),
            table.hostCores() - table.keptCores() - table.freeCores(), table.freeCores()};
        final int[] mb = {table.hostMb(), table.keptMb(), table.hostMb() - table.keptMb() - table.freeMb(),
            table.freeMb()};
        int labels = 0;
        for (final TextKey line : lines) {
            labels = Math.max(labels, font.width(GameText.resolve(line)));
        }
        final int first = x + Math.min(labels + 16, width / 2);
        final int second = first + font.width(GameText.resolve(CORES)) + 24;
        Draw.text(g, font, GameText.resolve(CORES), first, y, skin.dim());
        Draw.text(g, font, GameText.resolve(MEMORY), second, y, skin.dim());
        for (int i = 0; i < lines.length; i++) {
            final int row = y + (i + 1) * ROW_H;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(lines[i]), first - x - 6), x, row, skin.text());
            Draw.text(g, font, String.valueOf(Math.max(0, cores[i])), first, row, skin.text());
            Draw.text(g, font, memory(Math.max(0, mb[i])), second, row, skin.text());
        }
    }

    private void renderStatus(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        skin.statusBar(g, x, y, width, STATUS_H);
        int running = 0;
        for (final VmTablePayload.Row row : table.rows()) {
            running += row.running() ? 1 : 0;
        }
        // A button pressed with no guest chosen is answered here, as what the server says is.
        final String said = GameText.resolve(hint.isEmpty() ? table.said() : hint);
        final String words = said.isEmpty() ? GameText.resolve(MACHINES.of(table.rows().size(), table.rows().size(),
                running)) + "   " + GameText.resolve(HOST_KEEPS.of(table.keptCores(), table.keptCores(),
                memory(table.keptMb()))) : said;
        Draw.text(g, font, Texts.clip(font, words, width - 8), x + 4, y + 2,
                said.isEmpty() || hint.isEmpty() && table.saidOk() ? skin.text() : PALETTE.get().error());
    }

    /* What the Create or Modify window holds, drawn where the window stands now; its clicks look there too. */
    private void drawDialog(final GuiGraphics g, final UiContext ctx, final int dx, final int dy, final int width,
                            final int height) {
        final Font font = ctx.font();
        dialogX = dx;
        dialogY = dy;
        final int fx = dx + 64;
        Draw.text(g, font, GameText.resolve(NAME), dx + 6, dy + 6, skin.text());
        skin.field(g, fx, dy + 4, DIALOG_W - 70, 11, !modifying);
        dialogName.draw(g, font, fx + 3, dy + 6, DIALOG_W - 76, skin.text(), !modifying && TypedText.blinks());
        Draw.text(g, font, GameText.resolve(GUEST_OS), dx + 6, dy + 20, skin.text());
        skin.button(g, font, fx, dy + 18, DIALOG_W - 70, 11, GameText.resolve(dialogLinux ? LINUX : HOST_SYSTEM),
                false, false, false);
        Draw.text(g, font, GameText.resolve(VCPUS), dx + 6, dy + 34, skin.text());
        stepper(g, font, fx, dy + 32, String.valueOf(dialogCores));
        Draw.text(g, font, GameText.resolve(MEMORY), dx + 6, dy + 48, skin.text());
        stepper(g, font, fx, dy + 46, GameText.resolve(MB.with(dialogMb)));
        skin.button(g, font, dx + DIALOG_W - 108, dy + DIALOG_H - 16, 48, 12, GameText.resolve(OK),
                false, false, true);
        skin.button(g, font, dx + DIALOG_W - 56, dy + DIALOG_H - 16, 48, 12, GameText.resolve(CANCEL),
                false, false, false);
    }

    private void stepper(final GuiGraphics g, final Font font, final int x, final int y, final String value) {
        skin.button(g, font, x, y, 11, 11, "-", false, false, false);
        Draw.text(g, font, value, x + 16, y + 2, skin.text());
        skin.button(g, font, x + 70, y, 11, 11, "+", false, false, false);
    }

    private void clickDialog(final double mouseX, final double mouseY) {
        final int dx = dialogX;
        final int dy = dialogY;
        final int fx = dx + 64;
        if (hit(mouseX, mouseY, fx, dy + 18, DIALOG_W - 70, 11) && !modifying) {
            dialogLinux = !dialogLinux;
        } else if (hit(mouseX, mouseY, fx, dy + 32, 11, 11)) {
            dialogCores = Math.max(1, dialogCores - 1);
        } else if (hit(mouseX, mouseY, fx + 70, dy + 32, 11, 11)) {
            dialogCores = Math.min(Math.max(1, table.hostCores()), dialogCores + 1);
        } else if (hit(mouseX, mouseY, fx, dy + 46, 11, 11)) {
            dialogMb = Math.max(MB_STEP, dialogMb - MB_STEP);
        } else if (hit(mouseX, mouseY, fx + 70, dy + 46, 11, 11)) {
            dialogMb = Math.min(Math.max(MB_STEP, table.hostMb()), dialogMb + MB_STEP);
        } else if (hit(mouseX, mouseY, dx + DIALOG_W - 108, dy + DIALOG_H - 16, 48, 12)) {
            confirmDialog();
        } else if (hit(mouseX, mouseY, dx + DIALOG_W - 56, dy + DIALOG_H - 16, 48, 12)) {
            dialog = false;
        }
    }

    private void confirmDialog() {
        if (dialogName.isEmpty()) {
            return;
        }
        ask(new VmCommandPayload(host, modifying ? "resize" : "create", dialogName.text(), dialogLinux ? "linux" : "",
                dialogCores, dialogMb));
        dialog = false;
    }

    private static boolean namable(final int letter) {
        return Character.isLetterOrDigit(letter) || letter == '-' || letter == '_';
    }

    /* The buttons over the list: Create VM, Start, Stop, Console, Modify, by where the click fell. */
    private void clickButton(final Font font, final double mouseX) {
        int bx = lastX + 4;
        for (final TextKey label : List.of(CREATE, START, STOP, CONSOLE_BUTTON, MODIFY)) {
            final int w = font.width(GameText.resolve(label)) + 12;
            if (mouseX >= bx && mouseX < bx + w) {
                act(label);
                return;
            }
            bx += w + 4;
        }
    }

    /* What a button or a menu entry does. */
    private void act(final TextKey label) {
        final VmTablePayload.Row row = chosenRow();
        hint = label == CREATE || row != null ? Text.EMPTY : CHOOSE_FIRST.text();
        if (label == CREATE) {
            openDialog(false, "", 1, 2_048);
        } else if (row == null) {
            return;
        } else if (label == START || label == STOP || label == REMOVE) {
            ask(new VmCommandPayload(host, label == START ? "start" : label == STOP ? "stop" : "remove", row.name(),
                    "", row.vcpus(), row.memoryMb()));
        } else if (label == CONSOLE_BUTTON) {
            ProgramArguments.give(CONSOLE, row.name());
            ActiveDesktop.openProgramById(CONSOLE);
        } else if (label == MODIFY) {
            openDialog(true, row.name(), row.vcpus(), row.memoryMb());
        }
    }

    private void openDialog(final boolean modify, final String name, final int cores, final int mb) {
        dialog = true;
        modifying = modify;
        dialogName.set(name);
        dialogLinux = false;
        dialogCores = cores;
        dialogMb = mb;
    }

    private List<ContextMenu.Item> guestItems() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        final VmTablePayload.Row row = chosenRow();
        out.add(new ContextMenu.Item(GameText.resolve(START), row != null && !row.running(), () -> act(START)));
        out.add(new ContextMenu.Item(GameText.resolve(STOP), row != null && row.running(), () -> act(STOP)));
        out.add(new ContextMenu.Item(GameText.resolve(CONSOLE_BUTTON), row != null, () -> act(CONSOLE_BUTTON)));
        out.add(ContextMenu.Item.separator());
        out.add(new ContextMenu.Item(GameText.resolve(MODIFY), row != null && !row.running(), () -> act(MODIFY)));
        out.add(new ContextMenu.Item(GameText.resolve(REMOVE), row != null && !row.running(), () -> act(REMOVE)));
        return out;
    }

    private List<ContextMenu.Item> actionLines() {
        final List<ContextMenu.Item> out = new ArrayList<>(guestItems());
        out.addFirst(new ContextMenu.Item(GameText.resolve(CREATE), true, () -> act(CREATE)));
        return out;
    }

    private static boolean hit(final double mx, final double my, final int x, final int y, final int w, final int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static int guestColour(final Colours c, final int index) {
        final int[] colours = {c.guest1(), c.guest2(), c.guest3(), c.guest4()};
        return colours[index % colours.length];
    }

    /*
     * Whether a guest's line is inked at {@code column}. There are fewer colours than guests, so those past the
     * colours take them again with their line broken: in long dashes, then in short ones, then in dots.
     */
    private static boolean drawnAt(final int index, final int column) {
        return switch (index / GUEST_COLOURS) {
            case 0 -> true;
            case 1 -> column % 6 < 4;
            case 2 -> column % 4 < 2;
            default -> column % 3 == 0;
        };
    }

    /* A guest's memory as the manager shows it: "4 GB", or megabytes below a whole gigabyte. */
    private static String memory(final int mb) {
        return mb % 1_024 == 0 ? mb / 1_024 + " GB" : String.format(Locale.ROOT, "%.1f GB", mb / 1024.0);
    }

    /** The manager's colours. */
    public record Colours(int host, int guest1, int guest2, int guest3, int guest4, int graphBg, int grid,
                          int barEmpty, int running, int off, int error) {
    }
}
