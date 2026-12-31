/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.network.HallDrawing;
import dev.jstech.computers.diagram.network.HallDrawing.Row;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload;
import dev.jstech.computers.operation.payload.paradox.RequestParadoxNetworkPayload;
import dev.jstech.computers.rack.IMountableRackUnit;
import dev.jstech.computers.rack.RackThermals;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A drawing of a server room: each rack from its front, what is in it and what it makes in heat, the ones that stand
 * and the ones only thought of, and what these still take to be built.
 */
final class ParadoxHallPage extends ParadoxPage {

    /** The row picked of the picked rack, or -1. */
    private int row = -1;
    /** Whether it is tried with nothing that cools at work. */
    private boolean uncooled;
    private boolean asked;
    private boolean read;
    private static final int EDGE = 7;
    private static final float ROW_H = 14.67F;
    private static final int BELOW = 6;
    private static final int LONG_NAME = 13;
    /** From this height on, what a rack's side panel says has room to spare. */
    private static final int ROOMY = 215;

    ParadoxHallPage(final ParadoxApp app, final Drawing drawing, final String path) {
        super(app, drawing, path);
        this.changed();
    }

    // the network's

    /** Has the racks of the network the computer is on read, and drawn or brought up to date. */
    void read() {
        this.asked = true;
        this.app().session().send(new RequestParadoxNetworkPayload(this.app().session().host()));
    }

    void told(final ParadoxNetworkPayload now) {
        if (!this.asked) {
            return;
        }
        this.asked = false;
        this.read = true;
        if (now.room().racks().isEmpty()) {
            this.app().tell(PagePen.say(ParadoxHallTexts.NO_RACKS));
            return;
        }
        this.change(() -> {
            final Map<String, Shape> known = new LinkedHashMap<>();
            this.drawing().of(HallDrawing.RACK).stream().filter(one -> !HallDrawing.drawn(one))
                    .forEach(one -> known.put(one.says(HallDrawing.PLACE), one));
            final boolean first = this.drawing().of(HallDrawing.RACK).isEmpty();
            int number = 0;
            for (final ParadoxNetworkPayload.Rack rack : now.room().racks()) {
                final Shape kept = known.remove(Long.toString(rack.pos()));
                final Shape shape = kept == null ? this.fresh() : kept;
                this.take(shape, rack, ParadoxNetworkReader.rackName(rack, number));
                number++;
            }
            known.values().forEach(this.drawing()::remove);
            if (this.drawing().title().isBlank()) {
                this.drawing().title(PagePen.say(ParadoxHallTexts.THE_HALL));
            }
            if (first) {
                HallDrawing.arrange(this.drawing(), this.across());
            }
        });
    }

    private void take(final Shape shape, final ParadoxNetworkPayload.Rack rack, final String name) {
        final List<Row> drawn = HallDrawing.rows(shape).stream().filter(Row::drawn).toList();
        final List<Row> rows = new ArrayList<>();
        int cooled = 0;
        for (final ParadoxNetworkPayload.Row one : rack.rows()) {
            rows.add(new Row(one.row(), one.height(), one.watts(), one.sheds(), false, one.item(), one.name()));
            cooled += one.sheds();
        }
        HallDrawing.rows(shape, rows);
        shape.say(HallDrawing.NAME, name).say(HallDrawing.PLACE, Long.toString(rack.pos()))
                .say(HallDrawing.ITEM, rack.item()).say(HallDrawing.BASE, Integer.toString(rack.sheds() - cooled))
                .say(HallDrawing.UPS, Long.toString(rack.ups()));
        drawn.forEach(one -> HallDrawing.mount(shape, one));
    }

    private int across() {
        return Math.max(300, this.board()[2]);
    }

    /* A rack where there is room for one, its heat and its rows under it too. */
    private Shape fresh() {
        final int tall = HallDrawing.HEIGHT + HallDrawing.UNDER_H;
        int x = 12;
        int y = 4;
        while (this.taken(x, y, tall)) {
            x += HallDrawing.WIDTH + HallDrawing.APART;
            if (x + HallDrawing.WIDTH > this.across()) {
                x = 12;
                y += tall + 12;
            }
        }
        final Shape out = this.drawing().add(HallDrawing.RACK, x, y);
        out.size(HallDrawing.WIDTH, HallDrawing.HEIGHT);
        return out;
    }

    private boolean taken(final int x, final int y, final int tall) {
        return this.drawing().of(HallDrawing.RACK).stream().anyMatch(one -> one.x() < x + HallDrawing.WIDTH
                && x < one.x() + HallDrawing.WIDTH && one.y() < y + tall && y < one.y() + tall);
    }

    // drawing it

    private int heat(final Shape rack) {
        return HallDrawing.heat(rack);
    }

    private int sheds(final Shape rack) {
        return this.uncooled ? (int) rack.number(HallDrawing.BASE, 0) : HallDrawing.sheds(rack);
    }

    private boolean tooHot(final Shape rack) {
        return this.heat(rack) > this.sheds(rack);
    }

    @Override
    void shapes(final ParadoxPen pen) {
        for (final Shape shape : this.drawing().shapes()) {
            if (shape.type().equals(HallDrawing.RACK)) {
                this.rack(pen, shape);
            } else {
                pen.note(shape);
                if (this.isPicked(shape)) {
                    pen.picked(shape.x(), shape.y(), shape.w(), shape.h());
                }
            }
        }
        if (this.drawing().shapes().isEmpty()) {
            pen.text(PagePen.say(ParadoxTexts.NOTHING_HERE), 8, 30, pen.colours().dim(), ShellPen.SMALL);
        }
    }

    private static int ground(final ParadoxPalette.Cabinet k, final Row row) {
        return ParadoxThings.stack(row.item()).getItem() instanceof RackUnitItem unit ? switch (unit.face()) {
            case COOLING_UNIT, VENT_PANEL, RACK_CDU -> k.cooling();
            case RACK_UPS, UPS_BATTERY, PDU, POWER_SHELF -> k.power();
            case FIBRE_INTERFACE, KVM_SWITCH, CXL_SWITCH, GPU_SWITCH, HC_SWITCH -> k.network();
            default -> k.server();
        } : k.server();
    }

    private static String named(final Row row) {
        return row.name().isEmpty() ? ParadoxThings.itemName(row.item()) : row.name();
    }

    private void rack(final ParadoxPen pen, final Shape rack) {
        final ParadoxPalette.Colours c = pen.colours();
        final ParadoxPalette.Cabinet k = ParadoxPalette.cabinet();
        final boolean planned = HallDrawing.drawn(rack);
        final float x = rack.x();
        final float y = rack.y() + HallDrawing.NAME_H;
        final float w = HallDrawing.WIDTH;
        final float h = HallDrawing.HEIGHT - HallDrawing.NAME_H;
        final String name = rack.says(HallDrawing.NAME);
        pen.bold(pen.cutBold(planned ? PagePen.say(ParadoxHallTexts.RACK_DRAWN.with(name)) : name, w,
                ShellPen.SMALL), x, rack.y() + 1, planned ? c.good() : c.ink(), ShellPen.SMALL);
        pen.box(x, y, w, h, planned ? k.planned() : k.body());
        pen.frame(x, y, w, h, planned ? c.good() : k.hole(), ShellPen.EDGE);
        for (int i = 0; i < HallDrawing.CAPACITY; i++) {
            pen.rect(x + 5, y + 4 + i * ROW_H, w - 10, ROW_H - 1.33F, planned ? k.gap() : k.hole());
        }
        for (final Row row : HallDrawing.rows(rack)) {
            this.unit(pen, row, x, y + 4 + row.row() * ROW_H, w, planned || row.drawn());
        }
        if (this.isPicked(rack)) {
            pen.picked(x, y, w, h);
            final Row picked = this.row < 0 ? null : HallDrawing.at(rack, this.row);
            if (picked != null) {
                pen.frame(x + 5, y + 4 + picked.row() * ROW_H, w - 10, picked.height() * ROW_H - 1.33F, c.picked(),
                        ShellPen.EDGE);
            }
        }
        this.under(pen, rack, x, y + h + BELOW, w);
    }

    private void unit(final ParadoxPen pen, final Row row, final float x, final float y, final float w,
                      final boolean planned) {
        final ParadoxPalette.Cabinet k = ParadoxPalette.cabinet();
        final float tall = row.height() * ROW_H - 2.67F;
        final int body = planned ? k.ink() : ground(k, row);
        final int ink = planned ? k.leaf() : k.ink();
        pen.rect(x + 6, y + 0.67F, w - 12, tall, body);
        if (planned) {
            pen.frame(x + 6, y + 0.67F, w - 12, tall, pen.colours().good(), ShellPen.THIN);
        } else {
            pen.rect(x + 6, y + 0.67F, w - 12, 1.33F, PagePen.mix(body, k.ink(), 0.25));
            pen.rect(x + w - 13, y + 5, 2, 2, k.lamp());
        }
        final String watts = PagePen.say(ParadoxHallTexts.WATTS.with(ParadoxThings.number(row.watts())));
        final float right = x + w - (planned ? 9 : 16);
        final String name = named(row);
        final float size = name.length() < LONG_NAME ? ShellPen.SMALL : ShellPen.TINY;
        pen.text(pen.cut(name, right - x - 14 - pen.wide(watts, ShellPen.TINY), size), x + 10,
                y + (size == ShellPen.SMALL ? 3.4F : 4), ink, size);
        pen.textTo(watts, right, y + 4, planned ? k.leafDim() : k.watts(), ShellPen.TINY);
    }

    private void under(final ParadoxPen pen, final Shape rack, final float x, final float y, final float w) {
        final ParadoxPalette.Colours c = pen.colours();
        final int heat = this.heat(rack);
        final int can = this.sheds(rack);
        final boolean hot = heat > can;
        this.meter(pen, x, y, w, ParadoxHallTexts.HEAT, PagePen.say(ParadoxHallTexts.WATTS_OF.with(
                ParadoxThings.number(heat), ParadoxThings.number(can))), can == 0 ? heat : heat / (float) can,
                hot ? c.bad() : c.good(), hot);
        final int taken = HallDrawing.taken(rack);
        this.meter(pen, x, y + 16, w, ParadoxHallTexts.ROWS, PagePen.say(ParadoxHallTexts.ROWS_OF.with(taken,
                HallDrawing.CAPACITY)), taken / (float) HallDrawing.CAPACITY, ParadoxPalette.cabinet().rows(), false);
        pen.rect(x, y + 32, 5, 5, hot ? c.bad() : c.good());
        pen.text(PagePen.say(hot ? ParadoxHallTexts.RUNS_AT.with(HallDrawing.runsAt(heat, can) + "%")
                : ParadoxHallTexts.AT_FULL.text()), x + 9, y + 31, hot ? c.bad() : c.good(), ShellPen.SMALL);
    }

    private void meter(final ParadoxPen pen, final float x, final float y, final float w, final TextKey name,
                       final String value, final float share, final int colour, final boolean bad) {
        final ParadoxPalette.Colours c = pen.colours();
        pen.text(PagePen.say(name).toUpperCase(Locale.ROOT), x, y, c.dim(), ShellPen.TINY);
        pen.textTo(value, x + w, y, bad ? c.bad() : c.ink(), ShellPen.TINY);
        pen.rect(x, y + 7, w, 4, c.track());
        pen.rect(x, y + 7, w * Math.min(1.0F, share), 4, colour);
    }

    // picking

    @Override
    @Nullable
    Shape at(final double x, final double y) {
        final Shape found = super.at(x, y);
        final int at = found == null ? -1 : (int) Math.floor((y - found.y() - HallDrawing.NAME_H - 4) / ROW_H);
        this.row = at >= 0 && at < HallDrawing.CAPACITY ? at : -1;
        return found;
    }

    @Nullable
    private Row pickedRow() {
        final Shape rack = this.picked();
        return rack == null || !rack.type().equals(HallDrawing.RACK) || this.row < 0 ? null
                : HallDrawing.at(rack, this.row);
    }

    @Override
    List<ContextMenu.Item> itemsOf(final Shape shape) {
        if (!shape.type().equals(HallDrawing.RACK)) {
            return List.of();
        }
        final Row row = this.pickedRow();
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(ParadoxApp.item(ParadoxHallTexts.MOUNT, "", true, this::ask));
        out.add(ParadoxApp.item(ParadoxHallTexts.ADD_COOLING, "", true, () -> this.cool(shape)));
        if (row != null) {
            out.add(new ContextMenu.Item(PagePen.say(ParadoxHallTexts.UNMOUNT.with(named(row))), true, () ->
                    this.change(() -> HallDrawing.unmount(shape, row))));
        }
        return out;
    }

    @Override
    void opened(final Shape shape) {
        if (shape.type().equals(HallDrawing.RACK) && this.pickedRow() == null) {
            this.ask();
        }
    }

    // mounting

    private String ageOf(final Shape rack) {
        return ParadoxMachines.ageOf(rack.says(HallDrawing.ITEM));
    }

    private void ask() {
        this.app().show(new ParadoxThingDialog(this.app(), ParadoxHallTexts.MOUNT, thing ->
                ParadoxThings.item(thing).getItem() instanceof IMountableRackUnit, false, thing ->
                this.mount(ParadoxThings.idOf(ParadoxThings.item(thing)))));
    }

    /* Puts it in the picked rack: what stands there of the same tells what it would draw. */
    private void mount(final String item) {
        final Shape rack = this.picked();
        if (rack == null || !rack.type().equals(HallDrawing.RACK)) {
            this.app().tell(PagePen.say(ParadoxHallTexts.PICK_RACK));
            return;
        }
        final ItemStack stack = ParadoxThings.stack(item);
        final IMountableRackUnit unit = IMountableRackUnit.of(stack);
        if (unit == null) {
            return;
        }
        final int watts = (int) this.drawing().of(HallDrawing.RACK).stream().flatMap(one ->
                        HallDrawing.rows(one).stream()).filter(one -> !one.drawn() && one.item().equals(item)
                        && one.watts() > 0).mapToInt(Row::watts).average().orElse(ParadoxMachines.watts(item));
        final int sheds = RackUnitItem.is(stack, RackUnitItem.Kind.COOLING_UNIT) ? this.coolingOf(item)
                : RackUnitItem.coolingWattsOf(stack);
        final Row row = new Row(0, unit.heightU(), watts, sheds, true, item, "");
        this.change(() -> {
            if (!HallDrawing.mount(rack, row)) {
                this.app().tell(PagePen.say(ParadoxHallTexts.NO_ROOM));
            }
        });
        this.row = -1;
    }

    private int coolingOf(final String item) {
        return ParadoxThings.stack(item).getItem() instanceof RackUnitItem unit
                ? RackThermals.coolingUnitWatts(unit.era()) : 0;
    }

    private void cool(final Shape rack) {
        this.pick(rack);
        this.mount(ParadoxMachines.item(ParadoxMachines.COOLING_UNIT, this.ageOf(rack)));
    }

    private void addRack(final String base) {
        this.change(() -> {
            final List<Shape> all = this.drawing().of(HallDrawing.RACK);
            int number = all.size();
            String name = PagePen.say(ParadoxNetworkTexts.NEW_RACK.with(ParadoxNetworkPage.letter(number)));
            while (this.called(name)) {
                name = PagePen.say(ParadoxNetworkTexts.NEW_RACK.with(ParadoxNetworkPage.letter(++number)));
            }
            final String age = all.isEmpty() ? "standard" : this.ageOf(all.getFirst());
            final Shape made = this.fresh().say(HallDrawing.NAME, name).say(HallDrawing.DRAWN, "1")
                    .say(HallDrawing.ITEM, ParadoxMachines.item(base, age))
                    .say(HallDrawing.BASE, Integer.toString(RackThermals.budgetWatts(
                            base.equals(ParadoxMachines.AI_RACK), 0)));
            this.pick(made);
        });
    }

    private boolean called(final String name) {
        return this.drawing().of(HallDrawing.RACK).stream().anyMatch(one -> one.says(HallDrawing.NAME).equals(name));
    }

    // the panel

    @Override
    int sideWidth() {
        return 118;
    }

    @Override
    void side(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final Shape picked = this.picked();
        final int left = x + EDGE;
        final int wide = w - 2 * EDGE;
        if (picked != null && picked.type().equals(HallDrawing.NOTE)) {
            this.noteSide(pen, ctx, picked, left, y, wide);
            return;
        }
        // With none picked, the one that wants a look is told of.
        final Shape rack = picked != null ? picked : this.drawing().of(HallDrawing.RACK).stream()
                .filter(this::tooHot).findFirst().orElse(null);
        final PagePen page = pen.page();
        pen.bold(pen.cutBold(rack == null ? PagePen.say(ParadoxHallTexts.THE_HALL) : rack.says(HallDrawing.NAME),
                wide, ShellPen.WORDS), left, y + 6, page.ink(), ShellPen.WORDS);
        int at = y + 21;
        final Row row = this.pickedRow();
        if (row != null) {
            at = this.rowSide(pen, ctx, rack, row, left, at, wide);
        } else if (rack != null && this.tooHot(rack)) {
            at = this.hotSide(pen, rack, left, at, wide, h >= ROOMY);
        } else if (rack != null) {
            pen.section(left, at, wide, PagePen.say(ParadoxTexts.NAME), null);
            this.app().field(pen, ctx, "rack.name", rack.says(HallDrawing.NAME), left, at + 8, wide, words ->
                    this.change(() -> rack.say(HallDrawing.NAME, words.strip())));
            page.button("mount", left, at + 26, wide, PagePen.say(ParadoxHallTexts.MOUNT), false, this::ask);
            at += 48;
        }
        // In a low window the hall's own figures give way first, and what is to be made ends over the buttons.
        final int buttons = y + h - 41;
        final int hall = Math.min(buttons - 30, Math.max(y + 143, at + 60));
        final boolean told = hall >= at + 24;
        at = this.making(pen, left, told ? Math.max(at, Math.min(hall - 24, y + (rack == null ? 21 : 91))) : at, wide,
                told ? hall - 2 : buttons);
        if (told) {
            at = Math.max(at + 5, hall);
            pen.section(left, at, wide, PagePen.say(ParadoxHallTexts.THE_HALL), null);
            final int minutes = HallDrawing.minutes(this.drawing());
            this.pair(pen, left, at + 9, wide, ParadoxHallTexts.ENERGY, ParadoxThings.watts(HallDrawing.watts(
                    this.drawing())));
            this.pair(pen, left, at + 20, wide, ParadoxHallTexts.UPS_LASTS, PagePen.say(minutes == 0
                    ? ParadoxHallTexts.NO_UPS.text() : ParadoxHallTexts.MINUTES.with(minutes)));
        }
        final Map<String, Integer> needs = this.needs();
        if (needs.isEmpty()) {
            page.buttonOff(left, y + h - 37, wide, PagePen.say(ParadoxHallTexts.FOR_PROJECTOR));
            page.buttonOff(left, y + h - 20, wide, PagePen.say(ParadoxNetworkTexts.BUILD_IT));
        } else {
            page.button("projector", left, y + h - 37, wide, PagePen.say(ParadoxHallTexts.FOR_PROJECTOR), false,
                    this::project);
            page.button("build.it", left, y + h - 20, wide, PagePen.say(ParadoxNetworkTexts.BUILD_IT), true,
                    this::build);
        }
    }

    private void pair(final ParadoxPen pen, final int x, final int y, final int w, final TextKey name,
                      final String value) {
        pen.text(PagePen.say(name), x, y, pen.page().ink(), ShellPen.SMALL);
        pen.textTo(value, x + w, y, pen.page().ink(), ShellPen.SMALL);
    }

    private int hotSide(final ParadoxPen pen, final Shape rack, final int x, final int y, final int w,
                        final boolean roomy) {
        final ParadoxPalette.Colours c = pen.colours();
        final List<String> said = pen.lines(PagePen.say(ParadoxHallTexts.TOO_HOT_SAYS.with(ParadoxThings.number(
                this.heat(rack)), ParadoxThings.number(this.sheds(rack)))), w - 10);
        final int rows = Math.min(4, said.size());
        final int link = roomy ? 48 : 6 + rows * 9;
        pen.rect(x, y, w, link + 14, c.badSoft());
        pen.frame(x, y, w, link + 14, c.bad(), ShellPen.THIN);
        for (int i = 0; i < rows; i++) {
            pen.text(said.get(i), x + 5, y + 5 + i * (roomy ? 10 : 9), c.ink(), ShellPen.SMALL);
        }
        final String add = PagePen.say(ParadoxHallTexts.ADD_COOLING);
        pen.text(add, x + 5, y + link, pen.page().accent(), ShellPen.SMALL);
        pen.spot("cool", x + 4, y + link - 2, pen.wide(add, ShellPen.SMALL) + 2, 11, () -> this.cool(rack));
        return y + link + (roomy ? 22 : 18);
    }

    private int rowSide(final ParadoxPen pen, final UiContext ctx, final Shape rack, final Row row, final int x,
                        final int y, final int w) {
        pen.item(ParadoxThings.stack(row.item()), x, y - 1, ParadoxThings.SIDE);
        pen.text(pen.cut(named(row), w - 14, ShellPen.SMALL), x + 14, y + 2, pen.page().ink(), ShellPen.SMALL);
        pen.section(x, y + 16, w, PagePen.say(ParadoxHallTexts.DRAWS), null);
        this.app().field(pen, ctx, "row.watts", Integer.toString(row.watts()), x, y + 24, w, words -> {
            final double typed = ParadoxThings.typed(words);
            if (typed >= 0.0) {
                this.change(() -> HallDrawing.rows(rack, HallDrawing.rows(rack).stream().map(one ->
                        one.row() == row.row() ? one.drawing((int) typed) : one).toList()));
            }
        });
        pen.page().button("unmount", x, y + 42, w, pen.page().cut(PagePen.say(ParadoxHallTexts.UNMOUNT.with(
                named(row))), w - 8), false, () -> this.change(() -> HallDrawing.unmount(rack, row)));
        return y + 64;
    }

    private int making(final ParadoxPen pen, final int x, final int y, final int w, final int foot) {
        if (y + 19 >= foot) {
            return y;
        }
        pen.section(x, y, w, PagePen.say(ParadoxNetworkTexts.TO_MAKE), null);
        final Map<String, Integer> needs = this.needs();
        float at = y + 7;
        for (final Map.Entry<String, Integer> one : needs.entrySet()) {
            if (at + 12 < foot) {
                final String many = Integer.toString(one.getValue());
                pen.item(ParadoxThings.stack(one.getKey()), x, at, ParadoxThings.SIDE);
                pen.text(pen.cut(ParadoxThings.itemName(one.getKey()), w - 17 - pen.wide(many, ShellPen.SMALL),
                        ShellPen.SMALL), x + 14, at + 2.6F, pen.page().ink(), ShellPen.SMALL);
                pen.textTo(many, x + w, at + 2.6F, pen.page().ink(), ShellPen.SMALL);
                at += 12.4F;
            }
        }
        if (needs.isEmpty()) {
            pen.text(pen.cut(PagePen.say(ParadoxNetworkTexts.ALL_BUILT), w, ShellPen.SMALL), x, at + 2,
                    pen.page().dim(), ShellPen.SMALL);
            at += 12;
        }
        return Math.round(at);
    }

    /* What is drawn and not there, and the cooling its drawn racks lack to run at full. */
    private Map<String, Integer> needs() {
        final Map<String, Integer> out = new LinkedHashMap<>(HallDrawing.toMake(this.drawing()));
        for (final Shape rack : this.drawing().of(HallDrawing.RACK)) {
            if (HallDrawing.drawn(rack)) {
                final String unit = ParadoxMachines.item(ParadoxMachines.COOLING_UNIT, this.ageOf(rack));
                final int lacks = HallDrawing.cooling(rack, this.coolingOf(unit), ParadoxMachines.watts(unit));
                if (lacks > 0) {
                    out.merge(unit, lacks, Integer::sum);
                }
            }
        }
        return out;
    }

    private Map<String, Integer> drawnRacks() {
        final Map<String, Integer> out = new LinkedHashMap<>();
        this.drawing().of(HallDrawing.RACK).stream().filter(HallDrawing::drawn).forEach(one ->
                out.merge(one.says(HallDrawing.ITEM), 1, Integer::sum));
        return out;
    }

    private void build() {
        final Map<String, Integer> racks = this.drawnRacks();
        final Map<String, Integer> needs = new LinkedHashMap<>(ParadoxStructures.blocks(racks));
        this.needs().forEach((item, many) -> {
            if (!racks.containsKey(item)) {
                needs.merge(item, many, Integer::sum);
            }
        });
        this.app().show(new ParadoxMissingDialog(this.app(), this.title(), needs, racks));
    }

    private void project() {
        this.app().files().saveAs(ParadoxHallTexts.FOR_PROJECTOR, ParadoxTexts.BLUEPRINT, AdkFile.EXTENSION,
                ParadoxApp.plain(this.title()) + "." + AdkFile.EXTENSION, AdkFile.write(ParadoxStructures.drawn(
                        this.title(), this.drawnRacks())), path -> this.app().tell(PagePen.say(
                                ParadoxTexts.SAVED.with(path))));
    }

    // what its tools do

    @Override
    String[] sign() {
        return ParadoxSigns.RACK;
    }

    private List<ContextMenu.Item> units() {
        final Shape rack = this.picked();
        final String age = rack == null || !rack.type().equals(HallDrawing.RACK) ? "standard" : this.ageOf(rack);
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final String base : List.of(ParadoxMachines.SERVER, ParadoxMachines.COMPUTE_SERVER,
                ParadoxMachines.STORAGE_SERVER, ParadoxMachines.AI_SERVER, ParadoxMachines.COOLING_UNIT)) {
            final String item = ParadoxMachines.item(base, age);
            out.add(new ContextMenu.Item(ParadoxThings.itemName(item), true, () -> this.mount(item)));
        }
        out.add(ContextMenu.Item.separator());
        out.add(ParadoxApp.item(ParadoxHallTexts.MOUNT, "", true, this::ask));
        return out;
    }

    private List<ContextMenu.Item> racks() {
        return List.of(ParadoxMachines.SERVER_RACK, ParadoxMachines.AI_RACK).stream().map(base ->
                new ContextMenu.Item(ParadoxThings.itemName(ParadoxMachines.item(base, "standard")), true,
                        () -> this.addRack(base))).toList();
    }

    @Override
    List<Tool> tools() {
        return List.of(
                new Tool("computer", ParadoxSigns.COMPUTER, ParadoxNetworkTexts.COMPUTER, false, false, () ->
                        this.app().dropAt("tool.computer", this.units())),
                new Tool("rack", ParadoxSigns.RACK, ParadoxNetworkTexts.RACK, false, false, () ->
                        this.app().dropAt("tool.rack", this.racks())),
                new Tool("cable", ParadoxSigns.CABLE, ParadoxNetworkTexts.CABLE, false, false, () -> {
                    final Shape rack = this.picked();
                    this.mount(ParadoxMachines.item(ParadoxMachines.FIBRE_INTERFACE, rack == null ? "standard"
                            : this.ageOf(rack)));
                }),
                new Tool("note", ParadoxSigns.NOTE, ParadoxTexts.NOTE, false, false, this::addNote),
                Tool.APART,
                new Tool("read", ParadoxSigns.READ, ParadoxNetworkTexts.READ_NETWORK, false, false, this::read),
                new Tool("whatif", ParadoxSigns.CUT, ParadoxNetworkTexts.WHAT_IF, false, this.uncooled, () ->
                        this.uncooled = !this.uncooled),
                new Tool("build", ParadoxSigns.BUILD, ParadoxTexts.BUILD, false, false, this::build));
    }

    @Override
    void arranged() {
        this.change(() -> HallDrawing.arrange(this.drawing(), (int) (this.across() / this.zoom())));
    }

    @Override
    String says() {
        if (this.uncooled) {
            return PagePen.say(ParadoxHallTexts.UNCOOLED);
        }
        return this.drawing().of(HallDrawing.RACK).stream().filter(this::tooHot).findFirst().map(one ->
                PagePen.say(ParadoxHallTexts.TOO_HOT.with(one.says(HallDrawing.NAME)))).orElse(
                        PagePen.say(ParadoxHallTexts.KEEPS_COOL));
    }

    @Override
    boolean troubled() {
        return this.drawing().of(HallDrawing.RACK).stream().anyMatch(this::tooHot);
    }

    @Override
    String unit() {
        final int all = this.drawing().of(HallDrawing.RACK).size();
        final int drawn = (int) this.drawing().of(HallDrawing.RACK).stream().filter(HallDrawing::drawn).count();
        if (!this.read && drawn == all) {
            return PagePen.say(ParadoxNetworkTexts.BY_HAND);
        }
        final String stand = PagePen.say(ParadoxHallTexts.RACKS_STAND.of(all - drawn));
        return drawn == 0 ? stand : PagePen.say(ParadoxHallTexts.ARE_DRAWN.of(drawn, stand, drawn));
    }

    @Override
    List<ContextMenu.Item> planItems() {
        return List.of(ParadoxApp.item(ParadoxHallTexts.MOUNT, "", this.picked() != null, this::ask),
                ParadoxApp.item(ParadoxNetworkTexts.BUILD_IT, "", !this.needs().isEmpty(), this::build));
    }

    @Override
    List<ContextMenu.Item> serverItems() {
        return List.of(ParadoxApp.item(ParadoxNetworkTexts.READ_NETWORK, "", true, this::read));
    }

    @Override
    List<ContextMenu.Item> exports() {
        return List.of(ParadoxApp.item(ParadoxTexts.BLUEPRINT, "", !this.drawnRacks().isEmpty(), this::project));
    }

    @Override
    String listed() {
        final StringBuilder out = new StringBuilder();
        for (final Shape rack : this.drawing().of(HallDrawing.RACK)) {
            out.append(rack.says(HallDrawing.NAME)).append('\n');
            HallDrawing.rows(rack).forEach(row -> out.append("  ").append(row.row() + 1).append("  ")
                    .append(named(row)).append("  ").append(PagePen.say(ParadoxHallTexts.WATTS.with(
                            ParadoxThings.number(row.watts())))).append('\n'));
        }
        return out.toString();
    }
}
