/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ChromoMark;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.PowerwashPayload;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The About page of ChromoOS's Settings (computers/docs/design/operating-systems.md): the system and its version, that
 * Verified Boot watches over it, the way to its Linux development environment, and Powerwash, which asks in the
 * page itself before it takes everything of the owner's off the disk.
 *
 * <p>Its colours are {@code jsc:app/chromo_about}, and {@code jsc:app/chromo_about_dark} on dark windows.
 */
@PaletteHolder
@TextHolder
final class ChromoAboutPage {

    private final IHostAddress host;
    private boolean asking;

    private static final TextKey NAME = TextKey.of("jsc.settings.chromo.name", "Doodle ChromoOS");
    private static final TextKey VERSION = TextKey.of("jsc.settings.chromo.version", "Version %s, for this computer");
    private static final TextKey GOOD = TextKey.of("jsc.settings.chromo.good", "The system is as Doodle made it");
    private static final TextKey CHECKED = TextKey.of("jsc.settings.chromo.checked",
            "Verified Boot checked it at the last start.");
    private static final TextKey VERIFIED = TextKey.of("jsc.settings.chromo.verified", "Verified Boot");
    private static final TextKey VERIFIED_LINE = TextKey.of("jsc.settings.chromo.verified_line",
            "Puts a damaged system right at the next start.");
    private static final TextKey ON = TextKey.of("jsc.settings.chromo.on", "On");
    private static final TextKey LINUX = TextKey.of("jsc.settings.chromo.linux", "Linux development environment");
    private static final TextKey LINUX_LINE = TextKey.of("jsc.settings.chromo.linux_line",
            "A Terminal with apt, for programs from the Mirror.");
    private static final TextKey OPEN = TextKey.of("jsc.settings.chromo.open", "Open");
    private static final TextKey POWERWASH = TextKey.of("jsc.settings.chromo.powerwash", "Powerwash");
    private static final TextKey POWERWASH_LINE = TextKey.of("jsc.settings.chromo.powerwash_line",
            "Takes everything off and starts it as new.");
    private static final TextKey RESET = TextKey.of("jsc.settings.chromo.reset", "Reset");
    private static final TextKey ASK = TextKey.of("jsc.settings.chromo.ask", "Powerwash this computer?");
    private static final TextKey ASK_WORDS = TextKey.of("jsc.settings.chromo.ask_words", "Every file, program and"
            + " setting on its disk goes, and it starts over as new. The items stored on the disk stay.");
    private static final TextKey CANCEL = TextKey.of("jsc.settings.chromo.cancel", "Cancel");

    /** The version it says it is, the one of its house's browser in its year. */
    private static final String AT = "120.0";
    private static final int HEAD_H = 34;
    private static final int CARD_H = 30;
    private static final int NAME_X = 40;
    private static final int LIT = 0x80;
    private static final Palette<Colours> LIGHT = Palettes.declare(JsComputers.MODID, "app/chromo_about",
            new Colours(0xFFE6F4EA, 0xFF137333, 0xFF3C4043));
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "app/chromo_about_dark",
            new Colours(0xFF12351F, 0xFF81C995, 0xFFDFE6F2));

    ChromoAboutPage(final IHostAddress host) {
        this.host = host;
    }

    void draw(final SettingsPage page) {
        final PagePen pen = page.pen();
        final Colours c = ((pen.ink() & 0xFF) > LIT ? DARK : LIGHT).get();
        final int head = page.take(HEAD_H);
        ChromoMark.draw(pen.graphics(), page.left(), head, ChromoMark.CELLS);
        pen.title(PagePen.say(NAME), page.left() + NAME_X, head + 6, pen.ink());
        pen.small(PagePen.say(VERSION.with(AT)), page.left() + NAME_X, head + 18, pen.dim());
        final int card = page.take(CARD_H + 8);
        pen.fill(page.left(), card, page.wide(), CARD_H, c.card());
        pen.small(pen.cut(PagePen.say(GOOD), page.wide() - 16), page.left() + 8, card + 6, c.good());
        pen.small(pen.cut(PagePen.say(CHECKED), page.wide() - 16), page.left() + 8, card + 18, c.words());
        if (this.asking) {
            page.head(PagePen.say(ASK));
            page.note(PagePen.say(ASK_WORDS));
            page.buttons(List.of(new SettingsPage.Key("powerwash.cancel", PagePen.say(CANCEL),
                            () -> this.asking = false),
                    new SettingsPage.Key("powerwash.agree", PagePen.say(POWERWASH), true, true, this::powerwash)));
            return;
        }
        // Verified Boot has no switch: it is always on, and the page only says so.
        page.row(PagePen.say(VERIFIED), PagePen.say(VERIFIED_LINE), false, List.of(new SettingsPage.Key("verified",
                PagePen.say(ON), false, false, () -> { })));
        page.act("linux", PagePen.say(LINUX), PagePen.say(LINUX_LINE), PagePen.say(OPEN), true,
                () -> ActiveDesktop.openOrFocus(WindowKeys.of(Programs.COMMAND_PROMPT)));
        page.act("powerwash", PagePen.say(POWERWASH), PagePen.say(POWERWASH_LINE), PagePen.say(RESET), true,
                () -> this.asking = true);
    }

    private void powerwash() {
        this.asking = false;
        PacketDistributor.sendToServer(new PowerwashPayload(this.host));
    }

    /** The card that says how the system is, what is written on it first, and its words. */
    private record Colours(int card, int good, int words) {
    }
}
