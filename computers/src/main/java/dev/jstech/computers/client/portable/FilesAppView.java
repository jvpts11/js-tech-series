/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableFilesPayload;
import dev.jstech.computers.operation.payload.portable.PortableFilesPayload.FileRow;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * Droidix's Files (computers/docs/design/wireless.md): the app packages on the device, each opened to install it when
 * its Developer options let it, or deleted; and the computers of its network, whose packages are copied here.
 */
@TextHolder
final class FilesAppView implements IMobileAppView {

    static final TextKey DOWNLOADS = TextKey.of("jsc.mobile.files.downloads", "Downloads");
    static final TextKey NOTHING = TextKey.of("jsc.mobile.files.nothing", "No app packages here yet");
    static final TextKey COMPUTERS = TextKey.of("jsc.mobile.files.computers", "Computers on the network");
    static final TextKey NOTHING_THERE =
            TextKey.of("jsc.mobile.files.nothing_there", "No app packages on this computer");
    static final TextKey INSTALL_ASK = TextKey.of("jsc.mobile.files.install_ask", "Install this app?");
    static final TextKey INSTALL = TextKey.of("jsc.mobile.files.install", "Install");
    static final TextKey DELETE = TextKey.of("jsc.mobile.files.delete", "Delete");
    static final TextKey KILOBYTES = TextKey.of("jsc.mobile.files.kilobytes", "%s KB");

    private static final int ASK_EVERY = 100;
    private static final int KILOBYTE = 1_024;

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.named(device, Action.FILES, PortableViews.session(device).files().computer());
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final FilesState at = page.session().files();
        final PortableFilesPayload view = OwnAppViews.files(page.device());
        final boolean there = !at.computer().isEmpty();
        float y = kit.bar(c, MobileApp.FILES, page.top(), there ? nameOf(view, at.computer())
                : MobileParts.name(MobileApp.FILES), null, there);
        if (there) {
            y = list(page, y + 2, view == null || !view.looked().equals(at.computer()) ? List.of() : view.found(),
                    NOTHING_THERE, true);
        } else {
            y = kit.section(c, y + 2, MobileTexts.say(DOWNLOADS));
            y = list(page, y, view == null ? List.of() : view.downloads(), NOTHING, false);
            y = kit.section(c, y + 6, MobileTexts.say(COMPUTERS));
            final List<PortableGalleryPayload.Target> computers = view == null ? List.of() : view.computers();
            for (final PortableGalleryPayload.Target computer : computers) {
                y = kit.row(c, y, null, computer.name(), "", Tone.DIM, MobileTap.run(() -> {
                    at.look(computer.node());
                    page.send(PortableActionPayload.named(page.device(), Action.FILES, computer.node()));
                }), false);
            }
            if (computers.isEmpty()) {
                kit.note(c, y + 2, MobileTexts.say(AppTexts.NO_COMPUTERS), Tone.DIM);
            }
        }
        if (view != null && !view.note().isEmpty()) {
            float line = page.bottom() - 4;
            final List<String> said = c.wrap(MobileTexts.say(view.note()), c.width() - 12, MobileCanvas.SMALL);
            for (int n = said.size() - 1; n >= 0; n--) {
                line -= 9;
                kit.note(c, line, said.get(n), Tone.ACCENT);
            }
        }
        if (!at.picked().isEmpty()) {
            kit.dialog(c, MobileTexts.say(INSTALL_ASK), at.picked(), new IAppKit.Entry(MobileTexts.say(DELETE),
                    MobileTap.run(() -> did(page, Action.FILES_DELETE, at.picked()))),
                    new IAppKit.Entry(MobileTexts.say(INSTALL), MobileTap.run(() ->
                            did(page, Action.FILES_INSTALL, at.picked()))));
        }
    }

    /* Packages: one on the device is picked to be installed or deleted, one on a computer is copied here. */
    private static float list(final AppPage page, final float top, final List<FileRow> files, final TextKey none,
                              final boolean there) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final FilesState at = page.session().files();
        float y = top;
        for (int n = Math.min(page.frame().scroll(), Math.max(0, files.size() - 1)); n < files.size(); n++) {
            if (y + kit.rowPitch() > page.bottom() - 60 && !there || y + kit.rowPitch() > page.bottom() - 12) {
                break;
            }
            final FileRow file = files.get(n);
            y = kit.row(c, y, null, file.path().substring(file.path().lastIndexOf('/') + 1),
                    MobileTexts.say(KILOBYTES.with(Math.max(1, file.chars() / KILOBYTE))), Tone.DIM,
                    MobileTap.run(() -> {
                        if (there) {
                            page.send(PortableActionPayload.texted(page.device(), Action.FILES_COPY, at.computer(),
                                    file.path(), 0L));
                        } else {
                            at.pick(file.path());
                        }
                    }), false);
        }
        if (files.isEmpty()) {
            kit.note(c, y + 2, MobileTexts.say(none), Tone.DIM);
            y += 12;
        }
        return y;
    }

    private static void did(final AppPage page, final Action action, final String name) {
        page.session().files().pick("");
        page.send(PortableActionPayload.named(page.device(), action, name));
    }

    private static String nameOf(@Nullable final PortableFilesPayload view, final String node) {
        for (final PortableGalleryPayload.Target computer : view == null ? List.<PortableGalleryPayload.Target>of()
                : view.computers()) {
            if (computer.node().equals(node)) {
                return computer.name();
            }
        }
        return "";
    }
}
