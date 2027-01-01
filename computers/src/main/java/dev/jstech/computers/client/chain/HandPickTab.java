/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.machine.ChainFaces;
import dev.jstech.computers.chain.machine.HandPicks;
import dev.jstech.computers.chain.machine.MaskWriting;
import dev.jstech.computers.chain.machine.MoulderBlockEntity;
import dev.jstech.computers.chain.machine.MouldCutting;
import dev.jstech.computers.chain.machine.WaferMachineBlockEntity;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.machine.IMachineFace;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.client.machine.MachineFaces;
import dev.jstech.core.client.machine.MachineView;
import dev.jstech.core.client.machine.PictureFace;
import dev.jstech.core.machine.FacePicture;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * A tab of a machine's own that picks by hand what the machine makes with no computer, as the series' rule has it for
 * the Vintage, there being no era before it (computers/docs/design/survival.md): the Injection Moulder's Pantograph
 * tab, which cuts the Vintage's tools as a pantograph copies a master, and the Vintage Lithography Station's Masks tab,
 * which writes its masks by photo-reduction. On the steel, the panel every tab of the machine keeps (its plates, lamps,
 * meter, switch and LCD), the blank's slot where the main face has it, the list on a green LCD with its family between
 * two arrows, and the button that sets the machine to work on the row picked.
 */
@TextHolder
public final class HandPickTab implements IMachineFace {

    private final PictureFace face;
    private final Mode mode;
    /* Where the main face has the blank's slot; the column of its bar, word and button; and the list beside it. */
    private final FacePicture.Port blank;
    private final int columnX;
    private final int barY;
    private final int buttonY;
    private final int listX0;
    /* The first row last asked for while the bar is dragged, ahead of the machine's answer. */
    private int asked;

    /** The tabs' names. */
    public static final TextKey PANTOGRAPH = TextKey.of("jsc.hand_pick.pantograph", "Pantograph");
    public static final TextKey MASKS = TextKey.of("jsc.hand_pick.masks", "Masks");
    private static final TextKey VINTAGE_TOOLS = TextKey.of("jsc.hand_pick.vintage_tools", "Vintage tools");
    private static final TextKey VINTAGE_MASKS = TextKey.of("jsc.hand_pick.vintage_masks", "Vintage masks");
    private static final TextKey FAMILY = TextKey.of("jsc.hand_pick.family", "%s  %s/%s");
    private static final TextKey CUT = TextKey.of("jsc.hand_pick.cut", "Cut");
    private static final TextKey WRITE = TextKey.of("jsc.hand_pick.write", "Write");
    private static final TextKey MOULD = TextKey.of("jsc.hand_pick.mould", "Mould");
    private static final TextKey MASK = TextKey.of("jsc.hand_pick.mask", "Mask");
    private static final TextKey READY = TextKey.of("jsc.hand_pick.ready", "Ready");
    private static final TextKey BLANK_IN = TextKey.of("jsc.hand_pick.blank_in", "Blank in");
    private static final TextKey NO_BLANK = TextKey.of("jsc.hand_pick.no_blank", "No blank");
    private static final TextKey CUTTING = TextKey.of("jsc.hand_pick.cutting", "Cutting");
    private static final TextKey WRITING = TextKey.of("jsc.hand_pick.writing", "Writing");
    private static final TextKey REFUSED = TextKey.of("jsc.hand_pick.refused", "Refused");
    private static final TextKey LEFT = TextKey.of("jsc.hand_pick.left", "%s s left");
    /* The list's LCD, its bezel three pixels round it, and how far right of the blank's slot it begins. */
    private static final int LIST_BESIDE = 27;
    private static final int LIST_Y0 = 32;
    private static final int LIST_X1 = 172;
    private static final int LIST_Y1 = 96;
    /* The family's row with its arrows, under the title, and the rows under it, each so tall. */
    private static final int FAMILY_Y = LIST_Y0 + 11;
    private static final int FIRST_ROW_Y = FAMILY_Y + 10;
    private static final int ROW_PITCH = 8;
    private static final int ARROW_WIDTH = 8;
    private static final int SCROLL_WIDTH = 3;
    /* From the top of the blank's slot: the bar of the work over it, its word and the button under it. */
    private static final int BAR_ABOVE = 9;
    private static final int SLOT_WORD_BELOW = 21;
    private static final int BUTTON_BELOW = 28;
    private static final int BUTTON_WIDTH = 28;
    private static final int BUTTON_HEIGHT = 12;
    /* The bar's width and how far into the column it begins. */
    private static final int BAR_WIDTH = 24;
    private static final int BAR_IN = 2;
    /* The colours: the selected row's ink, the bar's track and fill, the button's word. */
    private static final int TRACK = MachineArt.rgb(30, 34, 40);
    private static final int FILLED = MachineArt.rgb(60, 170, 100);
    private static final int WHITE = MachineArt.rgb(255, 255, 255);
    private static final int REFUSAL = MachineArt.rgb(239, 106, 90);
    private static final String ELLIPSIS = "...";
    private static final int TICKS_A_SECOND = 20;

    private HandPickTab(final PictureFace face, final Mode mode) {
        this.face = face;
        this.mode = mode;
        this.blank = mode.blank();
        this.columnX = blank.x() + (MachineScreenLayout.SLOT - BUTTON_WIDTH) / 2;
        this.barY = blank.y() - BAR_ABOVE;
        this.buttonY = blank.y() + BUTTON_BELOW;
        this.listX0 = blank.x() + LIST_BESIDE;
    }

    /** The Injection Moulder's Pantograph tab, its icon the first Vintage mould, over its main face's panel. */
    public static MachineFaces.OwnTab pantograph(final PictureFace face) {
        return new MachineFaces.OwnTab(new ItemStack(MouldCutting.byHand().getFirst().getFirst().mould()), PANTOGRAPH,
                machine -> new HandPickTab(face, Mode.MOULDS));
    }

    /** The Vintage Lithography Station's Masks tab, its icon a Vintage mask, over its main face's panel. */
    public static MachineFaces.OwnTab masks(final PictureFace face) {
        return new MachineFaces.OwnTab(new ItemStack(ChainParts.CONTROLLER_MASKS.getFirst().get()), MASKS,
                machine -> new HandPickTab(face, Mode.MASKS));
    }

    /* It draws the plates itself, with the panel the main face keeps. */
    @Override
    public boolean drawsPlates() {
        return true;
    }

    @Override
    public void draw(final MachineView v) {
        final MachineBlockEntity machine = v.machine();
        final List<List<Text>> lists = mode.names(machine);
        final HandPicks picks = mode.picks(machine);
        final GuiGraphics g = v.g();
        final Font font = v.font();
        face.drawPanel(v, lcd(machine, picks));
        // The blank's slot where the main face has it, its word under it; the work's bar over it while it works.
        MachineArt.slot(g, v.x(blank.x()), v.y(blank.y()));
        MachineArt.engrave(g, font, say(mode.slotWord), v.x(columnX + BUTTON_WIDTH / 2),
                v.y(blank.y() + SLOT_WORD_BELOW), true);
        final float share = working(machine) ? share(machine) : 0F;
        if (share > 0F) {
            final int x = v.x(columnX + BAR_IN);
            MachineArt.fill(g, x, v.y(barY), x + BAR_WIDTH, v.y(barY + 6), TRACK);
            MachineArt.fill(g, x + 1, v.y(barY + 1), x + 1 + (int) ((BAR_WIDTH - 2) * share), v.y(barY + 5), FILLED);
        }
        list(v, lists, picks);
        final boolean lit = onButton(v.faceMouseX(), v.faceMouseY());
        final int left = v.x(columnX);
        final int top = v.y(buttonY);
        MachineArt.drop(g, left, top, left + BUTTON_WIDTH, top + BUTTON_HEIGHT);
        MachineArt.shade(g, left, top, left + BUTTON_WIDTH, top + BUTTON_HEIGHT,
                lit ? MachineArt.mix(mode.colour, WHITE, 0.15) : mode.colour);
        MachineArt.textCentred(g, font, say(mode.act), left + BUTTON_WIDTH / 2, top + 3, WHITE);
        if (!picks.refusal().isEmpty()) {
            MachineArt.text(g, font, "!", left + BUTTON_WIDTH - 3, v.y(blank.y() + SLOT_WORD_BELOW), REFUSAL);
        }
    }

    @Override
    public boolean clicked(final MachineView v, final double x, final double y, final int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return face.panelClicked(v, x, y, button);
        }
        final int pressed = buttonAt(x, y);
        if (pressed >= 0) {
            v.press().accept(MachineMenu.FIRST_OWN + pressed);
            return true;
        }
        return face.panelClicked(v, x, y, button);
    }

    @Override
    public boolean scrolled(final MachineView v, final double x, final double y, final double amount) {
        if (!MachineScreenLayout.on(x, y, listX0, LIST_Y0, LIST_X1 - listX0, LIST_Y1 - LIST_Y0) || amount == 0) {
            return false;
        }
        v.press().accept(MachineMenu.FIRST_OWN + (amount > 0 ? HandPicks.UP : HandPicks.DOWN));
        return true;
    }

    @Override
    public List<Component> tooltip(final MachineView v, final double x, final double y) {
        final String refusal = mode.picks(v.machine()).refusal();
        if (onButton(x, y) && !refusal.isEmpty()) {
            return List.of(GameText.component(new TextKey(refusal, refusal).text()));
        }
        return face.panelTooltip(v, x, y);
    }

    /* The LCD's two lines: what it does now, and whether it holds a blank, how long is left, or that it refused. */
    private List<String> lcd(final MachineBlockEntity machine, final HandPicks picks) {
        if (working(machine)) {
            final int seconds = (int) Math.ceil((1F - share(machine)) * seconds(machine));
            return List.of(say(mode.doing), say(LEFT.with(seconds)));
        }
        if (!picks.refusal().isEmpty()) {
            return List.of(say(REFUSED), say(mode.holdsBlank(machine) ? BLANK_IN : NO_BLANK));
        }
        return List.of(say(READY), say(mode.holdsBlank(machine) ? BLANK_IN : NO_BLANK));
    }

    /* The list on its LCD: its title, the family between its arrows, the rows shown, the one picked inverse. */
    private void list(final MachineView v, final List<List<Text>> lists, final HandPicks picks) {
        final GuiGraphics g = v.g();
        final Font font = v.font();
        final MachineArt.Colours c = MachineArt.PALETTE.get();
        MachineArt.bezel(g, v.x(listX0 - 3), v.y(LIST_Y0 - 3), v.x(LIST_X1 + 3), v.y(LIST_Y1 + 3), false);
        MachineArt.fill(g, v.x(listX0), v.y(LIST_Y0), v.x(LIST_X1), v.y(LIST_Y1), c.lcdGround());
        final int dim = MachineArt.mix(c.lcdGlow(), c.lcdGround(), 0.45);
        MachineArt.text(g, font, say(mode.title), v.x(listX0 + 2), v.y(LIST_Y0 + 2), dim);
        if (lists.isEmpty()) {
            return;
        }
        final int family = picks.family(lists);
        MachineArt.fill(g, v.x(listX0 + 1), v.y(FAMILY_Y - 1), v.x(LIST_X1 - 1), v.y(FAMILY_Y + 7),
                MachineArt.mix(c.lcdGround(), c.lcdGlow(), 0.12));
        MachineArt.text(g, font, "<", v.x(listX0 + 3), v.y(FAMILY_Y), c.lcdGlow());
        MachineArt.text(g, font, ">", v.x(LIST_X1 - 7), v.y(FAMILY_Y), c.lcdGlow());
        MachineArt.textCentred(g, font, clip(font, say(FAMILY.with(mode.familyTitle(v.machine(), family), family + 1,
                lists.size())), LIST_X1 - listX0 - 2 * ARROW_WIDTH), v.x((listX0 + LIST_X1) / 2), v.y(FAMILY_Y),
                c.lcdGlow());
        final List<Text> rows = lists.get(family);
        final int top = picks.top(lists);
        final int picked = picks.picked(lists);
        final int room = LIST_X1 - listX0 - SCROLL_WIDTH - 8;
        for (int i = 0; i < HandPicks.ROWS && top + i < rows.size(); i++) {
            final int y = FIRST_ROW_Y + i * ROW_PITCH;
            final String row = clip(font, GameText.resolve(rows.get(top + i)), room);
            if (top + i == picked) {
                MachineArt.fill(g, v.x(listX0 + 1), v.y(y - 1), v.x(LIST_X1 - SCROLL_WIDTH - 2), v.y(y + 7),
                        c.lcdGlow());
                MachineArt.text(g, font, row, v.x(listX0 + 4), v.y(y), c.lcdGround());
            } else {
                MachineArt.text(g, font, row, v.x(listX0 + 4), v.y(y), c.lcdGlow());
            }
        }
        if (rows.size() > HandPicks.ROWS) {
            final int trackTop = FIRST_ROW_Y - 1;
            final int trackHeight = LIST_Y1 - 1 - trackTop;
            MachineArt.fill(g, v.x(LIST_X1 - SCROLL_WIDTH), v.y(trackTop), v.x(LIST_X1 - 1), v.y(LIST_Y1 - 1),
                    MachineArt.mix(c.lcdGround(), c.lcdGlow(), 0.15));
            final int thumb = Math.max(3, trackHeight * HandPicks.ROWS / rows.size());
            final int at = trackTop + (trackHeight - thumb) * top / Math.max(1, rows.size() - HandPicks.ROWS);
            MachineArt.fill(g, v.x(LIST_X1 - SCROLL_WIDTH), v.y(at), v.x(LIST_X1 - 1), v.y(at + thumb),
                    c.lcdGlow());
            if (!ScrollGrips.holding()) {
                asked = top;
            }
            ScrollGrips.upright(g, v.x(LIST_X1 - SCROLL_WIDTH), v.y(trackTop), SCROLL_WIDTH - 1, trackHeight, v.y(at),
                    thumb, rows.size() - HandPicks.ROWS, to -> bringTo(v, to));
        }
    }

    /* The machine's list goes a row at a time, so a drag of the bar asks for as many as it passed since the last. */
    private void bringTo(final MachineView v, final int row) {
        while (asked != row) {
            v.press().accept(MachineMenu.FIRST_OWN + (row > asked ? HandPicks.DOWN : HandPicks.UP));
            asked += row > asked ? 1 : -1;
        }
    }

    /* The own button under ({@code x}, {@code y}): an arrow, a row, the act; -1 for none. */
    private int buttonAt(final double x, final double y) {
        if (onButton(x, y)) {
            return HandPicks.ACT;
        }
        if (MachineScreenLayout.on(x, y, listX0, FAMILY_Y - 1, ARROW_WIDTH, ROW_PITCH)) {
            return HandPicks.PREVIOUS;
        }
        if (MachineScreenLayout.on(x, y, LIST_X1 - ARROW_WIDTH, FAMILY_Y - 1, ARROW_WIDTH, ROW_PITCH)) {
            return HandPicks.NEXT;
        }
        for (int i = 0; i < HandPicks.ROWS; i++) {
            if (MachineScreenLayout.on(x, y, listX0, FIRST_ROW_Y + i * ROW_PITCH - 1,
                    LIST_X1 - listX0 - SCROLL_WIDTH, ROW_PITCH)) {
                return HandPicks.FIRST_ROW + i;
            }
        }
        return -1;
    }

    private boolean onButton(final double x, final double y) {
        return MachineScreenLayout.on(x, y, columnX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    /* Whether the machine is at work on what its tab asked for: a mould it cuts, a mask it writes. */
    private boolean working(final MachineBlockEntity machine) {
        return mode.asked(machine) && machine instanceof ProcessingMachineBlockEntity processing
                && processing.getProgress() > 0;
    }

    private static float share(final MachineBlockEntity machine) {
        return machine instanceof ProcessingMachineBlockEntity processing && processing.getMaxProgress() > 0
                ? Math.min(1F, processing.getProgress() / (float) processing.getMaxProgress()) : 0F;
    }

    private static int seconds(final MachineBlockEntity machine) {
        return machine instanceof ProcessingMachineBlockEntity processing
                ? Math.max(1, processing.getMaxProgress() / TICKS_A_SECOND) : 1;
    }

    /* A line as the tab's stencils and LCD write it: in capitals. */
    private static String say(final TextKey key) {
        return say(key.text());
    }

    private static String say(final Text text) {
        return GameText.resolve(text).toUpperCase(Locale.ROOT);
    }

    /* A small line cut to {@code room} pixels, with an ellipsis. */
    private static String clip(final Font font, final String text, final int room) {
        if (MachineArt.width(font, text) <= room) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty() && MachineArt.width(font, cut + ELLIPSIS) > room) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + ELLIPSIS;
    }

    /* What the two tabs differ in: what they list, where the blank goes, and what their button does. */
    private enum Mode {
        MOULDS(VINTAGE_TOOLS, MOULD, CUT, CUTTING, "injection_moulder", 0, MachineArt.rgb(40, 150, 110)),
        MASKS(VINTAGE_MASKS, MASK, WRITE, WRITING, "lithography_vintage", 1, MachineArt.rgb(60, 120, 200));

        private final TextKey title;
        private final TextKey slotWord;
        private final TextKey act;
        private final TextKey doing;
        /* The machine whose tab it is, and the slot of its that takes the blank. */
        private final String machine;
        private final int slot;
        private final int colour;

        Mode(final TextKey title, final TextKey slotWord, final TextKey act, final TextKey doing,
             final String machine, final int slot, final int colour) {
            this.title = title;
            this.slotWord = slotWord;
            this.act = act;
            this.doing = doing;
            this.machine = machine;
            this.slot = slot;
            this.colour = colour;
        }

        /* Where its machine's main face has the blank's slot, and so the menu. */
        FacePicture.Port blank() {
            return ChainFaces.of(machine).orElseThrow().ports().stream().filter(port -> port.slot() == slot)
                    .findFirst().orElseThrow();
        }

        /* The rows' names, a list a family. */
        List<List<Text>> names(final MachineBlockEntity machine) {
            if (this == MOULDS) {
                return MouldCutting.byHand().stream().map(family -> family.stream().map(MouldCutting.Offer::name)
                        .toList()).toList();
            }
            return machine instanceof WaferMachineBlockEntity station ? MaskWriting.byHand(station.machine())
                    .stream().map(family -> family.stream().map(MaskWriting.Offer::name).toList()).toList()
                    : List.of();
        }

        /* The family's name, as the computer's lithography program calls the list. */
        Text familyTitle(final MachineBlockEntity machine, final int family) {
            if (this == MOULDS) {
                return MouldCutting.title(MouldCutting.byHand().get(family).getFirst().kind());
            }
            final WaferMachineBlockEntity station = (WaferMachineBlockEntity) machine;
            return MaskWriting.title(MaskWriting.byHand(station.machine()).get(family).getFirst().kind());
        }

        HandPicks picks(final MachineBlockEntity machine) {
            return this == MOULDS ? ((MoulderBlockEntity) machine).picks() : ((WaferMachineBlockEntity) machine).picks();
        }

        boolean holdsBlank(final MachineBlockEntity machine) {
            return this == MOULDS ? ((MoulderBlockEntity) machine).holdsBlank()
                    : ((WaferMachineBlockEntity) machine).holdsBlank();
        }

        /* Whether a mould or a mask was asked for and is not made yet. */
        boolean asked(final MachineBlockEntity machine) {
            return this == MOULDS ? ((MoulderBlockEntity) machine).cuts() != null
                    : ((WaferMachineBlockEntity) machine).writes() != null;
        }
    }
}
