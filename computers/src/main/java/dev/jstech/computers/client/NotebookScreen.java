/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.PowerShown;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Chip;
import dev.jstech.computers.menu.AbstractAssemblyComputerMenu;
import dev.jstech.computers.menu.NotebookMenu;
import dev.jstech.computers.notebook.NotebookBatteryWear;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.notebook.NotebookStorage;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.computers.portable.MobileProcessor;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * A notebook's assembly screen (computers/docs/design/computers.md): its underside with its bottom cover off, a seat
 * for each part that swaps and what is soldered lying on its board, which says so when hovered; on its front panel what
 * it moves a tick, its battery's charge and the time it has left, what it draws against its charger, and its heat; its
 * switches for auto start and its lid; its lamps for power, its battery charging and its disk.
 */
public class NotebookScreen extends AbstractTowerAssemblyScreen<NotebookMenu> {

    /* Where the battery's gauge marks its low charge and its half, and where the draw's marks its charger's limit. */
    private static final double LOW = 0.2;
    private static final double HALF = 0.5;
    private static final double NEAR_LIMIT = 0.8;
    private static final double SECONDS_PER_HOUR = 3600.0;
    private static final int MINUTES_PER_HOUR = 60;
    private static final int PERCENT = 100;
    private static final double MHZ_PER_GHZ = 1000.0;

    public NotebookScreen(final NotebookMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected AssemblyGeometry makeGeometry() {
        return NotebookMenu.geometry(menu.model());
    }

    @Override
    protected String machineTitle() {
        return GameText.resolve(NotebookTexts.SCREEN_TITLE);
    }

    @Override
    protected TextKey nameHint() {
        return AssemblyTexts.NAME_THIS_COMPUTER;
    }

    @Override
    protected String caseCaption() {
        return GameText.resolve(NotebookTexts.UNDERSIDE.with(menu.model().name().toUpperCase(Locale.ROOT)));
    }

    @Override
    protected List<Readout> readouts() {
        return List.of(capacity(List.of()), battery(), draw(), temp());
    }

    /* The draw against what its charger gives, which its parts may take at most. */
    @Override
    protected Readout draw() {
        final PowerShown power = menu.powerShown();
        final int charger = menu.chargerWatts();
        final double load = charger <= 0 ? 0.0 : power.lineWatts() / (double) charger;
        final int colour = load < NEAR_LIMIT ? JsTechTheme.green() : load < 1.0 ? JsTechTheme.amber()
                : JsTechTheme.red();
        return new Readout(GameText.resolve(AssemblyTexts.DRAW),
                GameText.resolve(NotebookTexts.DRAW_OF_CHARGER.with(power.lineWatts(), charger)), JsTechTheme.text(),
                List.of(), new Gauge(Math.min(1.0, load), colour, HALF, NEAR_LIMIT));
    }

    @Override
    protected List<ServiceSwitch> serviceSwitches() {
        return List.of(
                new ServiceSwitch(GameText.resolve(AssemblyTexts.AUTO_START), menu.isAutoStart(),
                        AbstractAssemblyComputerMenu.BUTTON_AUTOSTART),
                new ServiceSwitch(GameText.resolve(NotebookTexts.LID_OPEN), menu.lidOpen(), NotebookMenu.BUTTON_LID));
    }

    /* Its power, its battery charging from its line, and its disk. */
    @Override
    protected boolean[] lampsLit() {
        return new boolean[] {menu.poweredUp(), charging(), menu.diskBusy()};
    }

    @Override
    protected String[] lampCaptions() {
        return new String[] {GameText.resolve(AssemblyTexts.LAMP_POWER), GameText.resolve(NotebookTexts.LAMP_BATTERY),
                GameText.resolve(AssemblyTexts.LAMP_DISK)};
    }

    @Override
    protected int[] lampColours() {
        return new int[] {JsTechTheme.green(), JsTechTheme.amber(), JsTechTheme.accent()};
    }

    /* A part soldered to the board says what it is, and that it came with the notebook and stays. */
    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        if (menu.getCarried().isEmpty() && hoveredSlot == null) {
            for (final Chip chip : geometry().notebookChips()) {
                if (chip.box().contains(mouseX - leftPos, mouseY - topPos)) {
                    g.renderComponentTooltip(font, chipLines(chip), mouseX, mouseY);
                    return;
                }
            }
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    /* The battery's charge and the time it has left at this draw, coloured by how much is left. */
    private Readout battery() {
        final String label = GameText.resolve(NotebookTexts.BATTERY_READOUT);
        final ItemStack stack = menu.battery();
        if (menu.model().mainsOnly() || stack.isEmpty()) {
            return new Readout(label, "--", JsTechTheme.dim(), List.of(GameText.component(menu.model().mainsOnly()
                    ? NotebookTexts.MAINS_ONLY : NotebookTexts.BATTERY_NONE)));
        }
        final double share = menu.batteryShare();
        final int colour = share >= HALF ? JsTechTheme.green() : share >= LOW ? JsTechTheme.amber()
                : JsTechTheme.red();
        final String left = timeLeft(stack, share);
        final String value = GameText.resolve(NotebookTexts.BATTERY_LEFT.with(Math.round(share * PERCENT), left));
        final List<Component> tooltip = List.of(GameText.component(menu.onLine() ? NotebookTexts.BATTERY_ON_MAINS
                .with() : NotebookTexts.BATTERY_ON_ITSELF.with(left)));
        return new Readout(label, value.trim(), JsTechTheme.text(), tooltip, new Gauge(share, colour, LOW, HALF));
    }

    /* How long its charge lasts at what it draws now, hours and minutes; nothing while it draws nothing. */
    private String timeLeft(final ItemStack stack, final double share) {
        final int watts = menu.powerShown().lineWatts();
        if (watts <= 0) {
            return "";
        }
        final long capacity = NotebookBatteryWear.capacityJoules(menu.model().batteryWh(),
                stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 0));
        final long minutes = Math.round(share * capacity / watts / SECONDS_PER_HOUR * MINUTES_PER_HOUR);
        return String.format(Locale.ROOT, "%d:%02d", minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR);
    }

    /* Whether its battery charges now: its line brings it energy and the battery is not full. */
    private boolean charging() {
        return menu.onLine() && !menu.battery().isEmpty() && menu.batteryShare() < 1.0;
    }

    /* What a soldered part says when hovered: what it is, then that it came soldered with the notebook. */
    private List<Component> chipLines(final Chip chip) {
        final NotebookModel model = menu.model();
        final Component what = switch (chip.kind()) {
            case PROCESSOR -> Component.literal(model.processor().name());
            case GRAPHICS -> Component.literal(model.graphics().name());
            case MEMORY -> GameText.component(NotebookTexts.SOLDERED_MEMORY.with(memoryName(model)));
            case STORAGE -> GameText.component(NotebookTexts.SOLDERED_STORAGE.with(PortableModel.size(
                    solderedStorageMb(model))));
        };
        final Component detail = chip.kind() == AssemblyGeometry.ChipKind.PROCESSOR
                ? GameText.component(processorDetail(model.processor())) : null;
        final Component soldered = GameText.component(NotebookTexts.SOLDERED).copy().withStyle(ChatFormatting.GOLD);
        final Component came = GameText.component(NotebookTexts.CAME_WITH_IT).copy().withStyle(ChatFormatting.GOLD);
        return detail == null ? List.of(what, soldered, came)
                : List.of(what, detail.copy().withStyle(ChatFormatting.GRAY), soldered, came);
    }

    /* The memory soldered round the processor: its size and its kind, "8 GB DDR3". */
    private static Text memoryName(final NotebookModel model) {
        return Text.literal(GameText.resolve(PortableModel.size(model.memory().shippedMb())) + " "
                + GameText.resolve(NotebookParts.memoryGeneration(model.year()).label()));
    }

    /* The storage soldered to the board, every chip of it together, in megabytes. */
    private static int solderedStorageMb(final NotebookModel model) {
        return (int) Math.min(Integer.MAX_VALUE, model.storage().stream()
                .filter(s -> s.kind() == NotebookStorage.Kind.SOLDERED).mapToLong(s -> s.shippedMb() * s.count())
                .sum());
    }

    /* The processor's design, cores and clock: "Centrion, 1 core, 1.6 GHz". */
    private static Text processorDetail(final MobileProcessor p) {
        final int cores = p.performanceCores() + p.efficiencyCores();
        final String ghz = String.format(Locale.ROOT, "%.1f", p.mhz() / MHZ_PER_GHZ);
        return cores == 1 ? NotebookTexts.PROCESSOR_ONE_CORE.with(p.design(), ghz)
                : NotebookTexts.PROCESSOR_CORES.with(p.design(), cores, ghz);
    }
}
