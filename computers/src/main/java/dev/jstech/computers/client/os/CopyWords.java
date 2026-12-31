/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.os.install.SetupTiming;
import dev.jstech.computers.os.parts.SetupPace;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;

/** What a setup says of its copy, the same words on every system: the file, how much of it, how it ended. */
final class CopyWords {

    private static final int PERMILLE = 1_000;

    private CopyWords() {
    }

    /** The file being copied now. */
    static String now(final SetupWizard wizard) {
        final SetupPace pace = wizard.pace();
        if (wizard.permille() >= PERMILLE || pace.part() >= wizard.copied().size()) {
            return GameText.resolve(SetupWizardTexts.REGISTERING);
        }
        return GameText.resolve(pace.file().isEmpty() ? SetupWizardTexts.COPYING_FILES.text()
                : SetupWizardTexts.COPYING_FILE.with(pace.file()));
    }

    /** How much of it is in, and where it comes from. */
    static String amount(final SetupWizard wizard) {
        final int all = Math.max(1, wizard.addedMb());
        return GameText.resolve(SetupWizardTexts.OF_FROM.with(MemorySize.ofMegabytes(
                (double) all * wizard.permille() / PERMILLE), MemorySize.ofMegabytes(all), wizard.offer().source()));
    }

    /** How long the copy takes, in whole seconds. */
    static int seconds(final SetupWizard wizard) {
        return Math.max(1, SetupTiming.ticks(wizard.addedMb(), wizard.offer().mbPerSecond(), false)
                / SetupTiming.TICKS_PER_SECOND);
    }

    /** What it ended on: the program is there, or why it is not. */
    static String end(final SetupWizard wizard) {
        final SetupProgressPayload last = wizard.progress();
        final Text message = last == null ? Text.EMPTY : last.message();
        if (wizard.page() == SetupWizard.Page.DONE) {
            final String done = GameText.resolve(SetupWizardTexts.COMPLETED_WORDS.with(wizard.offer().name()));
            return message.isEmpty() ? done : done + "\n\n" + GameText.resolve(message);
        }
        return GameText.resolve(message);
    }
}
