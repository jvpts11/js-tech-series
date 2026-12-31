/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.blockentity.PowerShown;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.client.assembly.RigFrame;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Face;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.CaseFanSpec;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.ExpansionBus;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.GpuLink;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.LinkedGraphics;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.hardware.PsuWear;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.SlotWidth;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.item.GpuBridgeItem;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An assembly screen drawn as the machine it assembles: the open case on the left with every part's seat where the part
 * sits, the front panel on the right with the power button over the readouts, the inventory under them and the service
 * switches and lamps beside it. Where everything stands is the {@link AssemblyGeometry}'s, which the menu seats its
 * slots from too; what each machine shows in its readouts, switches and lamps is its own screen's.
 */
@PaletteHolder
public abstract class AbstractMachineAssemblyScreen<T extends AbstractContainerMenu> extends AbstractAssemblyScreen<T> {

    /**
     * One instrument of the front panel.
     *
     * @param label   its label, small, over the value
     * @param value   its value
     * @param colour  the value's colour
     * @param tooltip what it says when the mouse rests on it, empty for nothing
     * @param gauge   the small gauge beside its label, or none
     */
    protected record Readout(String label, String value, int colour, List<Component> tooltip, @Nullable Gauge gauge) {

        public Readout(final String label, final String value, final int colour, final List<Component> tooltip) {
            this(label, value, colour, tooltip, null);
        }

        public Readout(final String label, final String value, final int colour) {
            this(label, value, colour, List.of(), null);
        }
    }

    /**
     * A small gauge beside a readout's label.
     *
     * @param fraction how full, from 0 to 1
     * @param colour   what it fills with
     * @param marks    where along it a mark stands, each from 0 to 1
     */
    protected record Gauge(double fraction, int colour, double... marks) {
    }

    /**
     * One rocker of the service panel.
     *
     * @param caption its caption
     * @param on      whether it is thrown on
     * @param button  the menu button a click on it presses
     */
    protected record ServiceSwitch(String caption, boolean on, int button) {
    }

    /**
     * A row of the service panel that shows lamps where another has a rocker: the WAN Gateway's lines.
     *
     * @param caption its caption
     * @param lamps   each lamp, numbered from 1 by its place
     */
    protected record LampRow(String caption, List<RowLamp> lamps) {
    }

    /**
     * One lamp of a {@link LampRow}.
     *
     * @param colour its colour when lit
     * @param lit    whether it is lit; a dark one is drawn dim
     */
    protected record RowLamp(int colour, boolean lit) {
    }

    /**
     * The machine's name in its header, which the player edits there.
     *
     * @param hint      what the empty field says
     * @param value     the name now
     * @param maxLength the longest name it takes
     * @param rename    what a change to it sends
     */
    protected record NameField(Component hint, String value, int maxLength, Consumer<String> rename) {
    }

    /**
     * The Mainframe's operations strip, its three counts.
     *
     * @param queued  how many wait
     * @param running how many run
     * @param done    how many are done
     */
    protected record Operations(String queued, String running, String done) {
    }

    private final Map<Seat, Slot> seatSlots = new HashMap<>();
    @Nullable
    private AssemblyGeometry geometry;

    /** The board's silkscreen, white ink on each era's board. */
    private static final Palette<Silk> SILK = Palettes.declare(JsComputers.MODID, "screen/assembly_silk",
            new Silk(0xFFA3AEAB, 0xFFACC6B8, 0xFFA8B3C5, 0xFFA7AAAE, 0xFFA6A9AD));
    /* The bus printed on each era's board: ISA on the Vintage's, PCI on the Legacy's, PCIe from the Transition on. */
    private static final EraTable<TextKey> BUS_LABELS = EraTable.of(AssemblyTexts.BUS_ISA)
            .from(HardwareEra.LEGACY, AssemblyTexts.BUS_PCI)
            .from(HardwareEra.TRANSITION, AssemblyTexts.PCIE);
    /* The memory that came on SIMMs, whose boards print that over their seats. */
    private static final Set<RamGeneration> ON_SIMMS = Set.of(RamGeneration.SIMM, RamGeneration.EDO);
    /* Past this load a supply's gauge turns amber; its marks stand where a supply's wear slows and quickens. */
    private static final double HIGH_LOAD = 0.8;
    private static final double[] LOAD_MARKS = {0.5, HIGH_LOAD};
    private static final int PERCENT = 100;
    private static final int TICKS_A_SECOND = 20;
    /* Between an operations label and its count. */
    private static final int OPERATIONS_GAP = 4;
    /* The temperature gauge starts at the plains' surroundings. */
    private static final double GAUGE_FROM = 20.0;
    /* How the cooling face dims the board behind it, and the depth it is drawn at, over the board's parts. */
    private static final int DIM_ALPHA = 178;
    private static final float COOLING_Z = 200f;

    protected AbstractMachineAssemblyScreen(final T menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        // A part held over a slot that keeps it out says which rule does, rather than the slot refusing in silence.
        final ItemStack carried = menu.getCarried();
        final Slot over = hoveredSlot != null ? hoveredSlot : seatBeforeABoard(mouseX, mouseY);
        if (!carried.isEmpty() && over != null && !over.mayPlace(carried)) {
            final List<Component> why = refusal(over, carried);
            if (!why.isEmpty()) {
                // The seat that keeps it out is framed in red, over whichever face shows it.
                g.pose().pushPose();
                g.pose().translate(0, 0, COOLING_Z + 1);
                Draw.outline(g, leftPos + over.x - 1, topPos + over.y - 1, 18, 18, JsTechTheme.red());
                g.pose().popPose();
                RefusalTooltip.render(g, font, why, mouseX, mouseY);
            }
            return;
        }
        final AssemblyGeometry geo = geometry();
        final Box power = geo.power();
        if (hover(mouseX, mouseY, power.x(), power.y(), power.w(), power.h())) {
            tooltip(g, powerTooltip(), mouseX, mouseY);
            return;
        }
        final List<Readout> rows = shownReadouts();
        for (int i = 0; i < rows.size(); i++) {
            final Box r = geo.readout(i);
            if (hover(mouseX, mouseY, r.x(), r.y(), r.w(), r.h())) {
                tooltip(g, rows.get(i).tooltip(), mouseX, mouseY);
                return;
            }
        }
    }

    /*
     * Over a cooler's or a fan's seat, what it is and what it takes away, as the cooling face names them; over a blank
     * board in its seat, what a board with no firmware means and where its firmware comes from.
     */
    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        final Slot slot = hoveredSlot;
        if (menu.getCarried().isEmpty() && slot != null && !(slot.container instanceof Inventory)
                && BoardFirmware.blank(slot.getItem())) {
            g.renderComponentTooltip(font, List.of(
                    GameText.component(BoardFirmware.BLANK).withStyle(ChatFormatting.WHITE),
                    GameText.component(BoardFirmware.FANS_ONLY).withStyle(ChatFormatting.GOLD),
                    GameText.component(BoardFirmware.WRITTEN_BY).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            return;
        }
        // A board its case does not take, kept in its seat from an earlier version, says why the machine stays dark.
        if (menu.getCarried().isEmpty() && slot != null && slot.hasItem() && refusedBoard(slot)) {
            g.renderComponentTooltip(font, List.of(slot.getItem().getHoverName().copy().withStyle(ChatFormatting.WHITE),
                    GameText.component(PartRefusals.BOARD_NOT_TAKEN).withStyle(ChatFormatting.GOLD)), mouseX, mouseY);
            return;
        }
        if (menu.getCarried().isEmpty() && slot != null && slot.hasItem() && coolingSlot(slot)) {
            final List<Component> lines = coolingPartTooltip(slot);
            if (!lines.isEmpty()) {
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }
        final Seat hoveredSeat = slot == null ? null : seatOf(slot);
        if (menu.getCarried().isEmpty() && hoveredSeat != null && hoveredSeat.kind() == SeatKind.BRIDGE
                && slot.hasItem()) {
            g.renderComponentTooltip(font, bridgeTooltip(slot.getItem()), mouseX, mouseY);
            return;
        }
        final List<Component> slotLines = slot == null || slot.hasItem() || !menu.getCarried().isEmpty()
                ? List.of() : expansionSlotTooltip(slot);
        if (!slotLines.isEmpty()) {
            g.renderComponentTooltip(font, slotLines, mouseX, mouseY);
            return;
        }
        final Seat bare = slot == null || slot.hasItem() || !menu.getCarried().isEmpty() ? null : bareSeat(slot);
        if (bare != null) {
            g.renderComponentTooltip(font, List.of(
                    GameText.component(AssemblyTexts.BARE_SEAT.with(bare.index() + 1)).withStyle(ChatFormatting.WHITE),
                    GameText.component(AssemblyTexts.BARE_HEATS).withStyle(ChatFormatting.GRAY),
                    GameText.component(AssemblyTexts.BARE_WHATEVER).withStyle(ChatFormatting.GRAY),
                    GameText.component(AssemblyTexts.BARE_LIMITS).withStyle(ChatFormatting.GRAY),
                    GameText.component(AssemblyTexts.BARE_STOPS).withStyle(ChatFormatting.GRAY),
                    GameText.component(AssemblyTexts.SEAT_COOLER).withStyle(ChatFormatting.GOLD)), mouseX, mouseY);
            return;
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    /* The bridge is drawn as it clips on across its cards, not as an icon in its seat. */
    @Override
    protected void renderSlot(final GuiGraphics g, final Slot slot) {
        final Seat seat = seatOf(slot);
        if (seat != null && seat.kind() == SeatKind.BRIDGE && slot.hasItem()) {
            return;
        }
        super.renderSlot(g, slot);
    }

    /**
     * With two graphics cards or more, the row that takes the place of NETWORK on the front panel
     * (computers/docs/design/hardware.md): the link's name and its gain once they link, "SLX X2" and "1.8x", and
     * otherwise each card's lanes, "x8 + x8"; null with fewer cards.
     */
    @Nullable
    protected Readout graphicsReadout() {
        final SeatedCards seated = seatedCards();
        if (seated == null || seated.gpus().size() < 2) {
            return null;
        }
        final LinkedGraphics linked = LinkedGraphics.of(seated.cards(), seated.lanes(),
                GpuBridgeItem.of(bridgeStack()));
        if (linked != null) {
            return new Readout(GameText.resolve(AssemblyTexts.LINK_ROW.with(linked.link().label(),
                    linked.cards().size())), String.format(Locale.ROOT, "%.1fx", linked.gain()),
                    JsTechTheme.accent());
        }
        final List<String> lanes = new ArrayList<>();
        for (final int at : seated.gpus()) {
            lanes.add(seated.lanes().get(at).word());
        }
        return new Readout(GameText.resolve(AssemblyTexts.GRAPHICS), String.join(" + ", lanes), JsTechTheme.text());
    }

    /**
     * What runs each of the machine's graphics queues, in the order the machine counts them: each graphics card on its
     * own by its name, and the cards a bridge links into one, which take one queue between them, by the first one's
     * name and their link. Cards that link with no bridge keep a queue each, and a card of any other kind runs none.
     */
    protected List<Component> graphicsQueues() {
        final SeatedCards seated = seatedCards();
        if (seated == null) {
            return List.of();
        }
        final LinkedGraphics linked = LinkedGraphics.of(seated.cards(), seated.lanes(),
                GpuBridgeItem.of(bridgeStack()));
        final List<Component> out = new ArrayList<>();
        for (final int at : seated.gpus()) {
            final Component name = seated.stacks().get(at).getHoverName();
            if (linked == null || !linked.link().bridged() || !linked.joins(at)) {
                out.add(name);
            } else if (at == linked.cards().getFirst()) {
                out.add(name.copy().append(" (").append(GameText.component(AssemblyTexts.LINK_ROW.with(
                        linked.link().label(), linked.cards().size()))).append(")"));
            }
        }
        return out;
    }

    /*
     * Over an empty PCI Express slot of a seated board: its bus and physical length, the lanes wired to it when they
     * are fewer, and the slot it shares its lanes with, if any. Nothing for any other slot.
     */
    private List<Component> expansionSlotTooltip(final Slot slot) {
        final Seat seat = seatOf(slot);
        final MotherboardSpec board = seatedBoard();
        if (seat == null || seat.kind() != SeatKind.CARD || board == null) {
            return List.of();
        }
        final ExpansionSlotGroup group = board.slotAt(seat.index());
        if (group == null || group.bus().family() != ExpansionBus.PCIE) {
            return List.of();
        }
        final List<Component> lines = new ArrayList<>();
        lines.add(GameText.component(AssemblyTexts.SLOT_LONG.with(group.bus().label(), group.width().word()))
                .withStyle(ChatFormatting.WHITE));
        if (group.wired() != group.width()) {
            lines.add(GameText.component(AssemblyTexts.SLOT_WIRED.with(group.wired().word()))
                    .withStyle(ChatFormatting.GRAY));
        }
        final int partner = pairedSeat(board, group);
        if (partner >= 0) {
            // The two share the wider one's lanes, and a card in each halves them.
            final SlotWidth other = Objects.requireNonNull(board.slotAt(partner)).wired();
            final SlotWidth wider = other.lanes() > group.wired().lanes() ? other : group.wired();
            lines.add(GameText.component(AssemblyTexts.SLOT_SHARES.with(partner + 1)).withStyle(ChatFormatting.GOLD));
            lines.add(GameText.component(AssemblyTexts.SLOT_SHARES_BOTH.with(wider.halved().word()))
                    .withStyle(ChatFormatting.GOLD));
        }
        if (group.riser()) {
            lines.add(GameText.component(AssemblyTexts.SLOT_RISER).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    /* The first slot of another group sharing {@code group}'s lanes, counted from 0, or -1 when none does. */
    private static int pairedSeat(final MotherboardSpec board, final ExpansionSlotGroup group) {
        if (group.pair() == 0) {
            return -1;
        }
        int first = 0;
        for (final ExpansionSlotGroup other : board.slotGroups()) {
            if (other != group && other.pair() == group.pair()) {
                return first;
            }
            first += other.count();
        }
        return -1;
    }

    /*
     * The cooler seat {@code slot} is, when it is empty over a processor that heats by itself for want of it; null
     * for any other slot, and on a machine whose maker built its processors' cooling in.
     */
    @Nullable
    private Seat bareSeat(final Slot slot) {
        final Seat seat = seatOf(slot);
        if (seat == null || seat.kind() != SeatKind.COOLER || thermal().bareProcessors() == 0) {
            return null;
        }
        for (final Map.Entry<Seat, Slot> entry : seatSlots.entrySet()) {
            if (entry.getKey().kind() == SeatKind.CPU && entry.getKey().index() == seat.index()) {
                return entry.getValue().hasItem() ? seat : null;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (clickNameBox(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0) {
            final AssemblyGeometry geo = geometry();
            final Box power = geo.power();
            if (powerButton() >= 0 && powerActive()
                    && hover((int) mouseX, (int) mouseY, power.x(), power.y(), power.w(), power.h())) {
                sendButton(powerButton());
                return true;
            }
            final List<ServiceSwitch> switches = serviceSwitches();
            for (int i = 0; i < switches.size(); i++) {
                final Box s = geo.serviceSwitch(i);
                if (hover((int) mouseX, (int) mouseY, s.x(), s.y(), s.w(), s.h())) {
                    sendButton(switches.get(i).button());
                    return true;
                }
            }
            if (geo.cooled()) {
                for (final Face face : Face.values()) {
                    final Box tab = geo.tab(face);
                    if (hover((int) mouseX, (int) mouseY, tab.x(), tab.y(), tab.w(), tab.h())) {
                        // Turned here at once, and on the server, whose slots follow the same face.
                        showFace(face);
                        sendButton(faceButton(face));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** What the header calls the machine: "PC", "RUSSET", "MAINFRAME". */
    public final String headerTitle() {
        return machineTitle();
    }

    /** Where everything stands on this machine's screen, worked out once for the machine's era. */
    public final AssemblyGeometry geometry() {
        if (geometry == null) {
            geometry = makeGeometry();
        }
        return geometry;
    }

    @Override
    protected void init() {
        final AssemblyGeometry geo = geometry();
        this.imageWidth = geo.width();
        this.imageHeight = geo.height();
        super.init();
        seatSlots.clear();
        for (final Seat seat : geo.seats()) {
            // The two faces seat parts in the same places (a cooler where its processor sits), so each seat takes its
            // own face's slot.
            for (final Slot slot : menu.slots) {
                if (slot.x == seat.x() && slot.y == seat.y() && coolingSlot(slot) == (seat.face() == Face.COOLING)) {
                    seatSlots.put(seat, slot);
                    break;
                }
            }
        }
        final NameField name = nameField();
        if (name != null) {
            final int left = wellLeft();
            setupNameBox(left + 3, AssemblyGeometry.WELL_TOP + 3, geo.wellRight() - left - 6, name.maxLength(),
                    name.hint(), name.value(), name.rename());
        }
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final AssemblyGeometry geo = geometry();
        final int x = leftPos;
        final int y = topPos;
        final Era era = caseEra();
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        drawHeader(g, geo, x, y);
        // The case, the board over its tray, and each card along its slot with its bracket on the back panel.
        final boolean boardIn = boardIn();
        drawMachine(g, geo, x, y, era, boardIn);
        if (geo.kind() == AssemblyGeometry.Kind.TOWER) {
            drawSlots(g, geo, x, y, era);
            for (final Seat seat : geo.seats(SeatKind.CARD)) {
                final Slot slot = seatSlots.get(seat);
                if (slot == null || !slot.hasItem()) {
                    continue;
                }
                AssemblyPainter.drawCard(g, x, y, seat, slot.getItem());
                if (!geo.bracketHidden(seat)) {
                    AssemblyPainter.drawBracket(g, x, y, seat, slot.getItem(), era);
                }
            }
        }
        if (shownFace() == Face.BOARD) {
            for (final Seat seat : geo.seats(Face.BOARD)) {
                final Slot slot = seatSlots.get(seat);
                if (seat.kind() == SeatKind.BRIDGE) {
                    // No seat of its own: a dotted outline across the cards it would link, or the bridge itself.
                    if (slot != null && slot.isActive()) {
                        final int[] span = bridgeSpan(geo);
                        AssemblyPainter.drawBridge(g, x, y, geo, slot.getItem(), span[0], span[1]);
                    }
                    continue;
                }
                /*
                 * Once a board is seated, a seat that neither it nor the chassis wires is not drawn at all: dimmed, it
                 * looked like a slot only waiting for its part, and took none. Before a board, every seat shows dimmed
                 * where its part will go.
                 */
                if (boardIn && slot != null && !slot.isActive()) {
                    continue;
                }
                // A tower's second row is a two-socket board's alone: it shows only while one is in.
                if (geo.inSecondRow(seat) && (slot == null || !slot.isActive())) {
                    continue;
                }
                AssemblyPainter.drawSeat(g, x, y, seat, slot != null && slot.isActive(),
                        slot == null || !slot.hasItem());
                final PsuSpec psu = seat.kind() == SeatKind.PSU && slot != null ? PsuConditions.spec(slot.getItem())
                        : null;
                if (psu != null) {
                    AssemblyPainter.drawPsuEdge(g, x, y, seat, psu, PsuConditions.of(slot.getItem()));
                }
            }
            drawCaptions(g, geo, x, y, era, boardIn);
            drawOnCase(g, x, y);
        } else {
            drawCoolingFace(g, geo, x, y, era);
        }
        // The front panel.
        final Box power = geo.power();
        AssemblyPainter.drawPower(g, font, x, y, power, powerWord(),
                hover(mouseX, mouseY, power.x(), power.y(), power.w(), power.h()), powerActive(), powerLamp());
        final List<Readout> rows = shownReadouts();
        final boolean blank = readingsBlank();
        for (int i = 0; i < rows.size() && i < geo.readouts(); i++) {
            final Readout r = rows.get(i);
            AssemblyPainter.drawReadout(g, font, x, y, geo.readout(i), r.label(), blank ? "--" : r.value(),
                    blank ? JsTechTheme.dim() : r.colour());
            if (r.gauge() != null && !blank) {
                AssemblyPainter.drawGauge(g, font, x, y, geo.readout(i), r.label(), r.gauge().fraction(),
                        r.gauge().colour(), r.gauge().marks());
            }
        }
        // A notice the machine has for the player, under its readouts where the column leaves room for one.
        final Readout notice = shownFace() == Face.BOARD ? notice() : null;
        final Box below = geo.readout(geo.readouts());
        if (notice != null && below.y() + below.h() <= geo.inventoryY() - 2) {
            AssemblyPainter.drawNotice(g, font, x, y, below, notice.label(), notice.value(), notice.colour());
        }
        drawOperations(g, geo, x, y);
        // The inventory, the service switches and the lamps.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                JsTechTheme.slot(g, x + AssemblyGeometry.INVENTORY_X + col * 18, y + geo.inventoryY() + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            JsTechTheme.slot(g, x + AssemblyGeometry.INVENTORY_X + col * 18, y + geo.inventoryY() + 58);
        }
        final List<ServiceSwitch> switches = serviceSwitches();
        for (int i = 0; i < switches.size(); i++) {
            AssemblyPainter.drawSwitch(g, font, x, y, geo.serviceSwitch(i), switches.get(i).caption(),
                    switches.get(i).on());
        }
        final List<LampRow> lampRows = lampRows();
        for (int i = 0; i < lampRows.size(); i++) {
            final List<RowLamp> lamps = lampRows.get(i).lamps();
            final int[] colours = new int[lamps.size()];
            final boolean[] on = new boolean[lamps.size()];
            for (int k = 0; k < lamps.size(); k++) {
                colours[k] = lamps.get(k).colour();
                on[k] = lamps.get(k).lit();
            }
            AssemblyPainter.drawLampRow(g, font, x, y, geo.serviceSwitch(switches.size() + i),
                    lampRows.get(i).caption(), colours, on);
        }
        final boolean[] lit = lampsLit();
        AssemblyPainter.drawLamps(g, font, x, y, geo.lamps(), lampCaptions(), lit, lampColours());
        if (geo.cooled()) {
            drawTabs(g, geo, x, y, mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        // Every word is drawn with the machine in renderBg; the game's own title and inventory caption are not shown.
        // The supply's wear goes over its icon, as an item's durability does, so it is drawn once the items are.
        if (!ComputersServerConfig.psuFailures() || shownFace() != Face.BOARD) {
            return;
        }
        for (final Seat seat : geometry().seats(SeatKind.PSU)) {
            final Slot slot = seatSlots.get(seat);
            final PsuSpec spec = slot == null || !slot.isActive() ? null : PsuConditions.spec(slot.getItem());
            if (spec != null) {
                AssemblyPainter.drawPsuWear(g, seat.x(), seat.y(), spec, PsuConditions.of(slot.getItem()));
            }
        }
    }

    /**
     * What the power button says of a machine whose supply has failed: why it does not start and what to do; nothing
     * for any other.
     */
    protected static List<Component> psuFailure(final ItemStack psu) {
        if (!PsuConditions.failed(psu)) {
            return List.of();
        }
        return List.of(GameText.component(PsuTexts.PSU_FAILURE).withColor(JsTechTheme.red()),
                GameText.component(PsuTexts.SUPPLY_FAILED.with(psu.getHoverName().getString()))
                        .withColor(JsTechTheme.dim()),
                GameText.component(PsuTexts.REPLACE).withColor(JsTechTheme.dim()));
    }

    @Override
    protected Era screenEra() {
        return caseEra();
    }

    /** The menu's slot at that seat, or null when the menu seats nothing there. */
    @Nullable
    protected Slot seatSlot(final Seat seat) {
        return seatSlots.get(seat);
    }

    /** The machine's era, whose case and theme the screen wears. */
    /**
     * The DRAW readout: what the parts take against the supply's rating, its gauge the supply's load (green, amber past
     * 80%, red past the rating), and its tooltip what that takes from the line and the supply it goes through; NO POWER
     * while no energy reaches a machine that has a supply.
     *
     * @param power what the machine's power draws
     * @param psu   its supply, named in the tooltip
     */
    protected static Readout drawReadout(final PowerShown power, final ItemStack psu) {
        final String label = GameText.resolve(AssemblyTexts.DRAW);
        if (power.psuWatts() == 0) {
            return new Readout(label, GameText.resolve(AssemblyTexts.NO_WATTS), JsTechTheme.dim());
        }
        final double load = power.load();
        final List<Component> tooltip = new ArrayList<>();
        tooltip.add(GameText.component(AssemblyTexts.DRAW_PARTS.with(power.partsWatts(), power.psuWatts(),
                (int) Math.round(load * PERCENT))));
        tooltip.add(GameText.component(AssemblyTexts.DRAW_LINE.with(power.lineWatts(),
                JsEnergy.ENERGY.toFe(Math.round(power.lineWatts() / (double) TICKS_A_SECOND))))
                .withColor(JsTechTheme.accent()));
        final PsuSpec spec = HardwareRegistry.psu(psu);
        final PsuCondition condition = PsuConditions.of(psu);
        if (spec != null) {
            tooltip.add(GameText.component(AssemblyTexts.DRAW_SUPPLY.with(psu.getHoverName().getString(),
                    spec.efficiencyPercent())).withColor(JsTechTheme.dim()));
            if (ComputersServerConfig.psuFailures()) {
                final int colour = condition.failed(spec) ? JsTechTheme.red()
                        : condition.degraded(spec) ? JsTechTheme.amber() : JsTechTheme.dim();
                for (final Text line : PsuTexts.state(spec, condition)) {
                    tooltip.add(GameText.component(line).withColor(colour));
                }
                if (!condition.failed(spec)) {
                    tooltip.add(GameText.component(PsuTexts.pace(PsuWear.unitLoad(spec, condition,
                            power.partsWatts()))).withColor(JsTechTheme.dim()));
                }
            }
            if (condition.failed(spec)) {
                return new Readout(label, GameText.resolve(AssemblyTexts.DRAW_FAILED), JsTechTheme.red(), tooltip,
                        new Gauge(0.0, JsTechTheme.red(), LOAD_MARKS));
            }
        }
        if (!power.energized()) {
            tooltip.add(GameText.component(AssemblyTexts.DRAW_NONE).withColor(JsTechTheme.red()));
            return new Readout(label, GameText.resolve(AssemblyTexts.NO_POWER), JsTechTheme.red(), tooltip,
                    new Gauge(0.0, JsTechTheme.red(), LOAD_MARKS));
        }
        final int gauge = load > 1.0 ? JsTechTheme.red() : load > HIGH_LOAD ? JsTechTheme.amber() : JsTechTheme.green();
        final int value = spec != null && condition.degraded(spec) ? JsTechTheme.amber() : JsTechTheme.text();
        return new Readout(label, GameText.resolve(AssemblyTexts.DRAW_OF.with(power.partsWatts(),
                power.psuWatts())), value, tooltip, new Gauge(load, gauge, LOAD_MARKS));
    }

    /**
     * The TEMP readout of the board's face (computers/docs/design/temperature.md): the degrees, green up to 80, amber
     * to 90, red past, with a gauge from 20 to 100 °C marked at 80 and 90; its tooltip what the heat costs the machine
     * and, when its cooling falls short of what it holds, what is missing and where to fit it. None for a machine with
     * no temperature.
     */
    protected static Readout tempReadout(final ThermalState thermal) {
        final String label = GameText.resolve(AssemblyTexts.TEMP);
        if (!thermal.known()) {
            return new Readout(label, "--", JsTechTheme.dim());
        }
        final List<Component> tooltip = new ArrayList<>();
        tooltip.add(GameText.component(thermal.throttled()
                ? AssemblyTexts.TEMP_THROTTLED.with(thermal.celsius(), thermal.clockPercent())
                : thermal.clockPercent() < PERCENT ? AssemblyTexts.TEMP_FADING.with(thermal.celsius(),
                thermal.clockPercent()) : AssemblyTexts.TEMP_FULL.with(thermal.celsius()))
                .withColor(tempColour(thermal.celsius())));
        tooltip.add(GameText.component(AssemblyTexts.TEMP_LOAD.with(thermal.heatWatts(), thermal.budgetWatts()))
                .withColor(JsTechTheme.dim()));
        final boolean bare = thermal.bareProcessors() > 0;
        final boolean noFans = thermal.fans() == 0 && thermal.fanSeats() > 0;
        if (bare) {
            tooltip.add(GameText.component(thermal.bareProcessors() == 1 ? AssemblyTexts.NO_COOLER.text()
                    : AssemblyTexts.NO_COOLERS.with(thermal.bareProcessors())).withColor(JsTechTheme.red()));
        }
        if (noFans) {
            tooltip.add(GameText.component(AssemblyTexts.NO_FANS).withColor(JsTechTheme.red()));
        }
        if (bare || noFans) {
            tooltip.add(GameText.component(AssemblyTexts.OPEN_COOLING).withColor(JsTechTheme.dim()));
        }
        return new Readout(label, GameText.resolve(AssemblyTexts.DEGREES.with(thermal.celsius())),
                tempColour(thermal.celsius()), tooltip, tempGauge(thermal.celsius()));
    }

    /**
     * What the power button says of a machine still too hot to start after a thermal trip: why, and how cool it has to
     * be; nothing for any other.
     */
    protected static List<Component> tooHot(final ThermalState thermal) {
        if (!thermal.cooling()) {
            return List.of();
        }
        final int restart = ThermalModel.shown(ThermalModel.restartBelow(ComputersServerConfig.restartBelow(),
                thermal.ambient()), ThermalState.MOST_SHOWN);
        return List.of(GameText.component(AssemblyTexts.TOO_HOT).withColor(JsTechTheme.red()),
                GameText.component(AssemblyTexts.COOLS_TO.with(restart, thermal.celsius()))
                        .withColor(JsTechTheme.dim()));
    }

    /**
     * The cooling face's readouts: the temperature, the heat the parts make against the budget, the budget, the
     * surroundings and the clock its heat leaves it.
     */
    protected List<Readout> coolingReadouts() {
        final ThermalState thermal = thermal();
        return List.of(tempReadout(thermal), heatReadout(thermal),
                new Readout(GameText.resolve(AssemblyTexts.BUDGET),
                        GameText.resolve(AssemblyTexts.WATTS.with(JsTechTheme.fmt(thermal.budgetWatts()))),
                        JsTechTheme.text()),
                ambientReadout(thermal), clockReadout(thermal));
    }

    /** The HEAT readout: the parts' watts, its gauge how near the budget they come. */
    protected static Readout heatReadout(final ThermalState thermal) {
        final double share = thermal.budgetWatts() <= 0 ? 1.0 : thermal.heatWatts() / (double) thermal.budgetWatts();
        return new Readout(GameText.resolve(AssemblyTexts.HEAT),
                GameText.resolve(AssemblyTexts.WATTS.with(JsTechTheme.fmt(thermal.heatWatts()))), JsTechTheme.text(),
                List.of(), new Gauge(Math.min(1.0, share), tempColour(thermal.celsius()), 1.0));
    }

    /** The AMBIENT readout: the surroundings the machine stands in. */
    protected static Readout ambientReadout(final ThermalState thermal) {
        return new Readout(GameText.resolve(AssemblyTexts.AMBIENT),
                GameText.resolve(AssemblyTexts.DEGREES.with(thermal.ambient())), JsTechTheme.text());
    }

    /** The CLOCK readout: amber below its full clock, red at the floor. */
    protected static Readout clockReadout(final ThermalState thermal) {
        final int clock = thermal.clockPercent();
        final int colour = clock >= PERCENT ? JsTechTheme.text()
                : clock <= (int) Math.round(ThermalModel.FLOOR * PERCENT) ? JsTechTheme.red() : JsTechTheme.amber();
        return new Readout(GameText.resolve(AssemblyTexts.CLOCK), GameText.resolve(AssemblyTexts.PERCENT.with(clock)),
                colour);
    }

    /** The colour of a temperature: green up to 80 °C, amber to 90, red from there. */
    protected static int tempColour(final int celsius) {
        return celsius >= ThermalModel.THROTTLE_AT ? JsTechTheme.red()
                : celsius >= ThermalModel.FULL_UP_TO ? JsTechTheme.amber() : JsTechTheme.green();
    }

    /** The face the screen shows: its board's, or its cooling; a machine whose case does not cool shows its board. */
    protected Face face() {
        return Face.BOARD;
    }

    /** Turns the screen to {@code face}, at once on this side. */
    protected void showFace(final Face face) {
    }

    /** The menu button the tab of {@code face} presses. */
    protected int faceButton(final Face face) {
        return -1;
    }

    /** Whether {@code slot} is one of the cooling face's: a cooler's or a fan's. */
    protected boolean coolingSlot(final Slot slot) {
        return false;
    }

    /** How the machine's heat stands, as the server last told the screen; none for a machine with no temperature. */
    protected ThermalState thermal() {
        return ThermalState.NONE;
    }

    protected abstract Era caseEra();

    /** Where everything stands on this machine's screen. */
    protected abstract AssemblyGeometry makeGeometry();

    /** What the machine has to tell the player under its readouts (its anchor card refused chunks), or null. */
    @Nullable
    protected Readout notice() {
        return null;
    }

    /** The machine's short name in the header. */
    protected abstract String machineTitle();

    /** The machine's state in the header, and its colour. */
    protected abstract String stateWord();

    protected abstract int stateColour();

    /** The front panel's readouts, top to bottom. */
    protected abstract List<Readout> readouts();

    /** The service panel's switches, top to bottom. */
    protected abstract List<ServiceSwitch> serviceSwitches();

    /** Whether the power, disk and network lamps are lit. */
    protected abstract boolean[] lampsLit();

    /** Whether a board is in the machine, which puts it over the tray. */
    protected abstract boolean boardIn();

    /*
     * Each PCI Express slot of the seated board at its card seat, its physical length and electrical width as the
     * board has them, under the cards that lie along them. A board of an older bus keeps the slots its texture has.
     */
    private void drawSlots(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y, final Era era) {
        final MotherboardSpec board = seatedBoard();
        if (board == null) {
            return;
        }
        for (final Seat seat : geo.seats(SeatKind.CARD)) {
            final Slot slot = seatSlots.get(seat);
            final ExpansionSlotGroup group = board.slotAt(seat.index());
            if (slot != null && slot.isActive() && group != null && group.bus().family() == ExpansionBus.PCIE) {
                AssemblyPainter.drawSlot(g, x, y, seat, group, era, SILK.get().of(era));
            }
        }
    }

    /*
     * Over the bridge in its seat: what it is, the cards it links, what they give the machine together, and their video
     * memory, mirrored or pooled, as the approved panel says it.
     */
    private List<Component> bridgeTooltip(final ItemStack bridge) {
        final List<Component> lines = new ArrayList<>();
        lines.add(bridge.getHoverName().copy().withStyle(ChatFormatting.WHITE));
        final SeatedCards seated = seatedCards();
        final LinkedGraphics linked = seated == null ? null
                : LinkedGraphics.of(seated.cards(), seated.lanes(), GpuBridgeItem.of(bridge));
        if (seated == null || linked == null) {
            lines.add(GameText.component(AssemblyTexts.BRIDGE_IDLE).withStyle(ChatFormatting.GRAY));
            return lines;
        }
        final int count = linked.cards().size();
        final Component card = seated.stacks().get(linked.cards().getFirst()).getHoverName();
        final String gain = String.format(Locale.ROOT, "%.1fx", linked.gain());
        if (linked.link() == GpuLink.SLI) {
            // The Voodoos add only 3D: each draws half the lines, and the 2D card hands the picture through them.
            lines.add(GameText.component(AssemblyTexts.BRIDGE_SLI_LINES.with(card.getString(), gain))
                    .withStyle(ChatFormatting.AQUA));
            lines.add(GameText.component(AssemblyTexts.BRIDGE_SLI_PASSTHROUGH).withStyle(ChatFormatting.GRAY));
            return lines;
        }
        final TextKey links = count == 2 ? AssemblyTexts.BRIDGE_LINKS_TWO
                : count == 3 ? AssemblyTexts.BRIDGE_LINKS_THREE : AssemblyTexts.BRIDGE_LINKS_FOUR;
        lines.add(GameText.component(links.with(card.getString())).withStyle(ChatFormatting.GRAY));
        lines.add(GameText.component(AssemblyTexts.BRIDGE_GAIN.with(gain)).withStyle(ChatFormatting.AQUA));
        int sum = 0;
        for (final int at : linked.cards()) {
            sum += ((GpuSpec) seated.cards().get(at)).vramMb();
        }
        lines.add(linked.link().pooled()
                ? GameText.component(AssemblyTexts.VRAM_POOLED.with(gigabytes(linked.vramMb())))
                        .withStyle(ChatFormatting.GREEN)
                : GameText.component(AssemblyTexts.VRAM_MIRRORED.with(gigabytes(linked.vramMb()), gigabytes(sum)))
                        .withStyle(ChatFormatting.GOLD));
        lines.add(GameText.component(AssemblyTexts.BRIDGE_DRAW).withStyle(ChatFormatting.GRAY));
        return lines;
    }

    /* {@code mb} in gigabytes as a panel writes them, whole when they are. */
    private static String gigabytes(final int mb) {
        final double gb = mb / 1024.0;
        return gb == Math.rint(gb) ? Long.toString(Math.round(gb)) : String.format(Locale.ROOT, "%.1f", gb);
    }

    /* The cards in the seated board's slots, in the order they sit, with their seats and lanes; null with no board. */
    @Nullable
    private SeatedCards seatedCards() {
        final MotherboardSpec board = seatedBoard();
        if (board == null) {
            return null;
        }
        final List<Seat> seats = new ArrayList<>(geometry().seats(SeatKind.CARD));
        seats.sort(Comparator.comparingInt(Seat::index));
        final List<IExpansionCardSpec> cards = new ArrayList<>();
        final List<ItemStack> stacks = new ArrayList<>();
        final List<Integer> at = new ArrayList<>();
        final List<Integer> gpus = new ArrayList<>();
        for (final Seat seat : seats) {
            final Slot slot = seatSlots.get(seat);
            final IExpansionCardSpec card = slot == null ? null : HardwareRegistry.card(slot.getItem());
            if (card != null) {
                if (card instanceof GpuSpec) {
                    gpus.add(cards.size());
                }
                cards.add(card);
                stacks.add(slot.getItem());
                at.add(seat.index());
            }
        }
        return new SeatedCards(cards, stacks, gpus, at, ComputerBuild.lanes(board, at));
    }

    /*
     * The first and the last card seat the bridge spans: those of the cards it links, or before they link those of the
     * first two cards that link by some link, where it would go; the first and the third card on a tower, the first two
     * risers on a Mainframe, with fewer.
     */
    private int[] bridgeSpan(final AssemblyGeometry geo) {
        final SeatedCards seated = seatedCards();
        if (seated != null) {
            final LinkedGraphics linked = LinkedGraphics.of(seated.cards(), seated.lanes(),
                    GpuBridgeItem.of(bridgeStack()));
            if (linked != null) {
                return new int[] {seated.seats().get(linked.cards().getFirst()),
                        seated.seats().get(linked.cards().getLast())};
            }
            final List<Integer> linking = new ArrayList<>();
            for (final int at : seated.gpus()) {
                if (((GpuSpec) seated.cards().get(at)).link() != GpuLink.NONE) {
                    linking.add(seated.seats().get(at));
                }
            }
            if (linking.size() >= 2) {
                return new int[] {linking.get(0), linking.get(1)};
            }
        }
        return geo.kind() == AssemblyGeometry.Kind.MAINFRAME ? new int[] {0, 1} : new int[] {0, 2};
    }

    /* Whether a Mainframe shows its bridge, or the outline of where it goes, over its risers. */
    private boolean bridgeShown() {
        if (geometry().kind() != AssemblyGeometry.Kind.MAINFRAME) {
            return false;
        }
        for (final Map.Entry<Seat, Slot> entry : seatSlots.entrySet()) {
            if (entry.getKey().kind() == SeatKind.BRIDGE && entry.getValue().isActive()) {
                return true;
            }
        }
        return false;
    }

    /* The bridge in its seat, or an empty stack. */
    private ItemStack bridgeStack() {
        for (final Map.Entry<Seat, Slot> entry : seatSlots.entrySet()) {
            if (entry.getKey().kind() == SeatKind.BRIDGE) {
                return entry.getValue().getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    /** The board in the machine's board seat, or null before there is one. */
    @Nullable
    protected MotherboardSpec seatedBoard() {
        for (final Map.Entry<Seat, Slot> entry : seatSlots.entrySet()) {
            if (entry.getKey().kind() == SeatKind.BOARD && entry.getValue().hasItem()) {
                return HardwareRegistry.board(entry.getValue().getItem());
            }
        }
        return null;
    }

    /** The name field in the header, or null for a machine named nowhere here. */
    @Nullable
    protected NameField nameField() {
        return null;
    }

    /**
     * Draws the machine its seats lie on: its case, and the board over its tray once one is in. A rig, which has no
     * case, draws its frame.
     */
    protected void drawMachine(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y,
                               final Era era, final boolean boardIn) {
        AssemblyPainter.drawCase(g, x, y, geo, era, boardIn);
    }

    /**
     * What a machine draws over its case once the seats and captions are, on the board's face: the cards a rig carries
     * standing on its risers. Nothing by default.
     */
    protected void drawOnCase(final GuiGraphics g, final int x, final int y) {
    }

    /** The power button's word. */
    protected String powerWord() {
        return GameText.resolve(AssemblyTexts.POWER);
    }

    /** The menu button the power button presses, or -1 when it presses none. */
    protected int powerButton() {
        return -1;
    }

    /** Whether the power button answers a click now. */
    protected boolean powerActive() {
        return true;
    }

    /** The power button's lamp. */
    protected abstract int powerLamp();

    /** Whether every readout shows nothing to read: a board with no firmware brings nothing up. */
    protected boolean readingsBlank() {
        return false;
    }

    /** Why {@code carried} stays out of {@code slot}, said over the slot; nothing when the machine names no rule. */
    protected List<Component> refusal(final Slot slot, final ItemStack carried) {
        return List.of();
    }

    /** What the power button says when the mouse rests on it. */
    protected List<Component> powerTooltip() {
        return List.of();
    }

    /** Whether {@code slot} holds the machine's board and its case does not take it: none does on most machines. */
    protected boolean refusedBoard(final Slot slot) {
        return false;
    }

    /** The operations strip's counts, or null for a machine with no strip. */
    @Nullable
    protected Operations operations() {
        return null;
    }

    /** The service panel's rows of lamps, under its switches and in the places they leave: none on most machines. */
    protected List<LampRow> lampRows() {
        return List.of();
    }

    /** The three lamps' captions, as {@link #lampsLit} lights them: power, disk and network on most machines. */
    protected String[] lampCaptions() {
        return new String[] {GameText.resolve(AssemblyTexts.LAMP_POWER), GameText.resolve(AssemblyTexts.LAMP_DISK),
                GameText.resolve(AssemblyTexts.LAMP_NETWORK)};
    }

    /** The three lamps' colours when lit: green, amber and the accent on most machines. */
    protected int[] lampColours() {
        return new int[] {JsTechTheme.green(), JsTechTheme.amber(), JsTechTheme.accent()};
    }

    /** What the case's caption says, over the case: a notebook names its underside; nothing on any other. */
    protected String caseCaption() {
        return "";
    }

    /* The face drawn: the board's on a machine whose case does not cool. */
    private Face shownFace() {
        return geometry().cooled() ? face() : Face.BOARD;
    }

    /* The readouts of the face shown. */
    private List<Readout> shownReadouts() {
        return shownFace() == Face.COOLING ? coolingReadouts() : readouts();
    }

    /* The gauge of a temperature, from 20 °C to 100 °C, marked at 80 and 90. */
    private static Gauge tempGauge(final int celsius) {
        final double span = ThermalModel.TRIP_AT - GAUGE_FROM;
        return new Gauge((celsius - GAUGE_FROM) / span, tempColour(celsius),
                (ThermalModel.FULL_UP_TO - GAUGE_FROM) / span, (ThermalModel.THROTTLE_AT - GAUGE_FROM) / span);
    }

    /*
     * The cooling face (computers/docs/design/temperature.md): the board and what is on it dim behind the cooling
     * parts, a cooler seat over every processor and the case's fan seats, a water cooler's radiator over the pair of
     * fan seats it takes with its hoses to its pump, and the captions over them. The dim and what is drawn over it go
     * above the board's parts, which the items of the cooling seats then go above.
     */
    private void drawCoolingFace(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y,
                                 final Era era) {
        for (final Seat seat : geo.seats(Face.BOARD)) {
            final Slot slot = seatSlots.get(seat);
            if (slot != null && slot.hasItem()) {
                g.renderItem(slot.getItem(), x + seat.x(), y + seat.y());
            }
        }
        final Box box = geo.caseBox();
        g.pose().pushPose();
        g.pose().translate(0, 0, COOLING_Z);
        g.fill(x + box.x() + 1, y + box.y() + 1, x + box.x() + box.w() - 1, y + box.y() + box.h() - 1,
                AssemblyPainter.withAlpha(JsTechTheme.screen(), DIM_ALPHA));
        g.pose().translate(0, 0, 1);
        final List<CoolerSpec> coolers = new ArrayList<>();
        for (final Seat seat : geo.seats(SeatKind.COOLER)) {
            final Slot slot = seatSlots.get(seat);
            coolers.add(slot == null ? null : HardwareRegistry.cooler(slot.getItem()));
            if (slot != null && (slot.isActive() || !geo.inSecondRow(seat))) {
                AssemblyPainter.drawSeat(g, x, y, seat, slot.isActive(), !slot.hasItem());
            }
        }
        final Set<Integer> radiators = geo.cooling().radiatorSeats(coolers);
        for (final Seat seat : geo.seats(SeatKind.FAN)) {
            final Slot slot = seatSlots.get(seat);
            if (!radiators.contains(seat.index()) && slot != null) {
                AssemblyPainter.drawSeat(g, x, y, seat, slot.isActive(), !slot.hasItem());
            }
        }
        drawRadiators(g, geo, x, y, era, coolers);
        drawCoolingCaptions(g, geo, x, y);
        g.pose().popPose();
    }

    /* Each water cooler's radiator over the pair of fan seats it takes, and the two hoses from its pump to it. */
    private void drawRadiators(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y,
                               final Era era, final List<CoolerSpec> coolers) {
        final List<Integer> pairs = geo.cooling().radiatorPairs();
        final List<Seat> fans = geo.seats(SeatKind.FAN);
        final List<Seat> pumps = geo.seats(SeatKind.COOLER);
        int pair = 0;
        for (int i = 0; i < coolers.size() && pair < pairs.size(); i++) {
            final CoolerSpec cooler = coolers.get(i);
            if (cooler == null || cooler.radiatorFans() == 0) {
                continue;
            }
            final Seat first = fans.get(pairs.get(pair));
            final Seat second = fans.get(pairs.get(pair) + 1);
            AssemblyPainter.drawRadiator(g, x + first.x(), y + first.y(), first.y() == second.y(), era,
                    x + pumps.get(i).x(), y + pumps.get(i).y());
            pair++;
        }
    }

    private void drawCoolingCaptions(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y) {
        final int dim = JsTechTheme.dim();
        final int rail = y + AssemblyGeometry.RAIL_Y;
        if (geo.cooling().rearFans() > 0) {
            JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.REAR), x + AssemblyGeometry.REAR_X, rail, dim);
        }
        final boolean many = geo.seats(SeatKind.COOLER).size() > 1;
        JsTechTheme.textS(g, font, GameText.resolve(many ? AssemblyTexts.COOLERS : AssemblyTexts.COOLER),
                x + AssemblyGeometry.CPU_X, rail, dim);
        if (geo.topCaptionX() >= 0) {
            JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.TOP), x + geo.topCaptionX(), rail, dim);
        }
        if (geo.cooling().frontFans() > 0) {
            JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.FRONT), x + geo.frontX() - 2, rail, dim);
        }
    }

    /*
     * The tabs of the case's two faces under the lamps, the shown one lit; the cooling tab's lamp lights amber when the
     * machine's cooling falls short of what it holds, red when a processor has no cooler or it would trip.
     */
    private void drawTabs(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y, final int mouseX,
                          final int mouseY) {
        for (final Face face : Face.values()) {
            final Box tab = geo.tab(face);
            final boolean on = face == shownFace();
            if (on) {
                JsTechTheme.selectedTab(g, x + tab.x(), y + tab.y(), tab.w(), tab.h());
            } else {
                JsTechTheme.panel(g, x + tab.x(), y + tab.y(), tab.w(), tab.h());
                if (hover(mouseX, mouseY, tab.x(), tab.y(), tab.w(), tab.h())) {
                    g.fill(x + tab.x() + 1, y + tab.y() + 1, x + tab.x() + tab.w() - 1, y + tab.y() + tab.h() - 1,
                            JsTechTheme.hover());
                }
            }
            JsTechTheme.textSCenter(g, font, GameText.resolve(face == Face.BOARD ? AssemblyTexts.FACE_BOARD
                    : AssemblyTexts.FACE_COOLING), x + tab.x() + tab.w() / 2, y + tab.y() + 3,
                    on ? JsTechTheme.tabLabelOn() : JsTechTheme.dim());
        }
        final ThermalState.Lack lack = thermal().lack();
        if (lack != ThermalState.Lack.NONE) {
            final Box cooling = geo.tab(Face.COOLING);
            g.fill(x + cooling.x() + cooling.w() - 5, y + cooling.y() + 2, x + cooling.x() + cooling.w() - 2,
                    y + cooling.y() + 5, lack == ThermalState.Lack.BARE ? JsTechTheme.red() : JsTechTheme.amber());
        }
    }

    /* What the cooling face says of the cooler or the fan in {@code slot}: its name, where it sits, what it takes. */
    private List<Component> coolingPartTooltip(final Slot slot) {
        final ItemStack stack = slot.getItem();
        final List<Component> lines = new ArrayList<>();
        lines.add(stack.getHoverName());
        final CoolerSpec cooler = HardwareRegistry.cooler(stack);
        final CaseFanSpec fan = HardwareRegistry.caseFan(stack);
        if (cooler != null) {
            final Seat seat = seatOf(slot);
            if (cooler.radiatorFans() > 0 && seat != null) {
                lines.add(GameText.component(radiatorSide(seat.index()) == CaseCooling.Side.TOP
                        ? AssemblyTexts.RADIATOR_TOP : AssemblyTexts.RADIATOR_FRONT).withColor(JsTechTheme.dim()));
            }
            lines.add(GameText.component(AssemblyTexts.TAKES_AWAY.with(cooler.takesAwayWatts()))
                    .withColor(JsTechTheme.accent()));
        } else if (fan != null) {
            final Seat seat = seatOf(slot);
            if (seat != null) {
                final CaseCooling.Side side = geometry().fanSide(seat.index());
                lines.add(GameText.component(side == CaseCooling.Side.REAR ? AssemblyTexts.SEAT_REAR
                        : side == CaseCooling.Side.TOP ? AssemblyTexts.SEAT_TOP : AssemblyTexts.SEAT_FRONT)
                        .withColor(JsTechTheme.dim()));
            }
            lines.add(GameText.component(AssemblyTexts.TAKES_AWAY.with(fan.takesAwayWatts()))
                    .withColor(JsTechTheme.accent()));
        }
        return lines;
    }

    /*
     * Where the radiator of the water cooler over processor {@code index} sits: the pair the water coolers before it
     * leave, the top's first and the front's after.
     */
    private CaseCooling.Side radiatorSide(final int index) {
        int before = 0;
        for (final Seat seat : geometry().seats(SeatKind.COOLER)) {
            final Slot slot = seatSlots.get(seat);
            final CoolerSpec cooler = slot == null ? null : HardwareRegistry.cooler(slot.getItem());
            if (seat.index() < index && cooler != null && cooler.radiatorFans() > 0) {
                before++;
            }
        }
        final List<Integer> pairs = geometry().cooling().radiatorPairs();
        return before < pairs.size() ? geometry().fanSide(pairs.get(before)) : CaseCooling.Side.FRONT;
    }

    /*
     * The slot of the dimmed seat under the mouse while the machine has no board. No socket is wired then, so the game
     * points at no slot there, and the seat is found by where it is drawn; null over none, and once a board is in.
     */
    @Nullable
    private Slot seatBeforeABoard(final int mouseX, final int mouseY) {
        if (boardIn()) {
            return null;
        }
        final Seat seat = geometry().seatBeforeABoard(shownFace(), mouseX - leftPos, mouseY - topPos);
        return seat == null ? null : seatSlots.get(seat);
    }

    /* The seat {@code slot} sits in, or null. */
    @Nullable
    private Seat seatOf(final Slot slot) {
        for (final Map.Entry<Seat, Slot> entry : seatSlots.entrySet()) {
            if (entry.getValue() == slot) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void drawHeader(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y) {
        final Box header = geo.header();
        JsTechTheme.headerBar(g, x + header.x(), y + header.y(), header.w());
        final String title = machineTitle();
        JsTechTheme.text(g, font, title, x + AssemblyGeometry.TITLE_X, y + AssemblyGeometry.TITLE_Y,
                JsTechTheme.accent());
        if (nameField() != null) {
            final int left = x + wellLeft();
            final int right = x + geo.wellRight();
            g.fill(left, y + AssemblyGeometry.WELL_TOP, right, y + AssemblyGeometry.WELL_BOTTOM, JsTechTheme.track());
            AssemblyPainter.frame(g, left, y + AssemblyGeometry.WELL_TOP, right, y + AssemblyGeometry.WELL_BOTTOM,
                    JsTechTheme.line());
        }
        final String state = stateWord();
        final int stateX = x + geo.width() - AssemblyGeometry.TITLE_X - font.width(state);
        JsTechTheme.text(g, font, state, stateX, y + AssemblyGeometry.TITLE_Y, stateColour());
        AssemblyPainter.drawLamp(g, stateX - 7, y + AssemblyGeometry.TITLE_Y + 3, stateColour(), true);
    }

    private void drawCaptions(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y,
                              final Era era, final boolean boardIn) {
        final int dim = JsTechTheme.dim();
        if (geo.kind() == AssemblyGeometry.Kind.NOTEBOOK) {
            JsTechTheme.textS(g, font, caseCaption(), x + AssemblyGeometry.CASE_LEFT, y + AssemblyGeometry.RAIL_Y,
                    dim);
            return;
        }
        if (geo.kind() == AssemblyGeometry.Kind.RIG) {
            // Its cables run past the word, which stands on a plate of its own over them.
            final int[] at = geo.rigDiskCaption();
            RigFrame.caption(g, font, GameText.resolve(AssemblyTexts.DISK), x + at[0], y + at[1], era);
            return;
        }
        final int rail = y + AssemblyGeometry.RAIL_Y;
        JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.REAR), x + AssemblyGeometry.REAR_X, rail, dim);
        JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.CPU), x + AssemblyGeometry.CPU_X, rail, dim);
        JsTechTheme.textS(g, font, GameText.resolve(modulesOf(seatedBoard())), x + geo.dimmX(), rail, dim);
        if (geo.hasFront()) {
            JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.FRONT), x + geo.frontX() - 2, rail, dim);
        }
        if (geo.serverBays() > 0) {
            JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.FRONT), x + geo.serverDrivesX(), rail, dim);
        }
        if (geo.bays() > 0) {
            JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.DISK), x + geo.frontX(),
                    y + geo.diskCaptionY(), dim);
        }
        // The bus, printed on the board in its silkscreen once there is one, and in the case's own grey before. A
        // tower's PCI Express board prints each slot's own width beside it instead, and a Mainframe's bridge over its
        // risers takes the bus's place.
        final MotherboardSpec board = seatedBoard();
        if ((geo.kind() == AssemblyGeometry.Kind.TOWER && board != null
                && board.pcieGeneration().family() == ExpansionBus.PCIE) || bridgeShown()
                || board == null && takesOneBoard()) {
            return;
        }
        // An AI Server's cards sit on its GPU baseboard, which the board names where a server's bus is printed.
        final String bus = GameText.resolve(geo.baseboard() ? AssemblyTexts.GPU_BASEBOARD : busOf(board, era));
        JsTechTheme.textS(g, font, bus, x + geo.busX(), y + geo.busY(), boardIn ? SILK.get().of(era) : dim);
    }

    /**
     * Whether the machine takes the one board made for it, as a house's workstation does, so that nothing is said of
     * its slots before that board is in: they are the board's own, and not what its era's boards have.
     */
    protected boolean takesOneBoard() {
        return false;
    }

    /* What the seated board's memory comes on: SIMMs before SDRAM, DIMMs from it on and before there is a board. */
    private static TextKey modulesOf(@Nullable final MotherboardSpec board) {
        return board != null && !board.acceptedRam().isEmpty() && ON_SIMMS.containsAll(board.acceptedRam())
                ? AssemblyTexts.SIMM : AssemblyTexts.DIMM;
    }

    /* The bus the seated board's slots are, as its silkscreen says it; the era's own before there is a board. */
    private static TextKey busOf(@Nullable final MotherboardSpec board, final Era era) {
        if (board != null && board.pcieGeneration().family() == ExpansionBus.SBUS) {
            return AssemblyTexts.BUS_SBUS;
        }
        return board != null && board.pcieGeneration().family() == ExpansionBus.PCI ? AssemblyTexts.BUS_PCI
                : BUS_LABELS.get(era);
    }

    private void drawOperations(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y) {
        final Box box = geo.operations();
        final Operations ops = operations();
        if (box == null || ops == null) {
            return;
        }
        final int left = x + box.x();
        final int top = y + box.y();
        JsTechTheme.panel(g, left, top, box.w(), box.h());
        JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.OPERATIONS), left + 4, top + 6, JsTechTheme.dim());
        final String[] keys = {GameText.resolve(AssemblyTexts.QUEUED), GameText.resolve(AssemblyTexts.RUNNING),
                GameText.resolve(AssemblyTexts.DONE)};
        final String[] values = {ops.queued(), ops.running(), ops.done()};
        // Each column as wide as its label and its count need, the room left shared out: a count in the thousands
        // ran into its label when the three were cut equal.
        final int[] need = new int[keys.length];
        int used = 0;
        for (int i = 0; i < keys.length; i++) {
            need[i] = JsTechTheme.widthS(font, keys[i]) + OPERATIONS_GAP + font.width(values[i]);
            used += need[i];
        }
        final int spare = Math.max(0, box.w() - 60 - 6 - used) / keys.length;
        int cx = left + 60;
        for (int i = 0; i < keys.length; i++) {
            JsTechTheme.textS(g, font, keys[i], cx, top + 6, JsTechTheme.dim());
            JsTechTheme.textRight(g, font, values[i], cx + need[i] + spare - OPERATIONS_GAP, top + 5,
                    JsTechTheme.text());
            cx += need[i] + spare;
        }
    }

    /* The name well starts after the machine's title in the header. */
    private int wellLeft() {
        return AssemblyGeometry.TITLE_X + 6 + font.width(machineTitle());
    }

    private void tooltip(final GuiGraphics g, final List<Component> lines, final int mouseX, final int mouseY) {
        if (!lines.isEmpty() && menu.getCarried().isEmpty()) {
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    /*
     * The cards in a board's slots and their stacks, the places of the graphics cards among them, the card seat each
     * sits in, and each card's lanes.
     */
    private record SeatedCards(List<IExpansionCardSpec> cards, List<ItemStack> stacks, List<Integer> gpus,
                               List<Integer> seats, List<SlotWidth> lanes) {
    }

    /** The silkscreen's ink on each era's board. */
    private record Silk(int vintage, int legacy, int transition, int standard, int advanced) {

        int of(final Era era) {
            return HardwareEra.pick(era, vintage, legacy, transition, standard, advanced);
        }
    }
}
