/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.operation.payload.MachineSoundPayload;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.motion.FadeLayer;
import dev.jstech.core.gui.layout.DesktopZ;
import dev.jstech.core.motion.Motion;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the desktop tells the player, in the two ways it can: a dialog over everything that has to be answered or put
 * away (an error, a question, the Open with chooser), and a notice that says one thing and takes nothing over, going
 * away on its own where the system's do. Each system tells a notice in its own way ({@link NoticeFaces}), and every one
 * is also kept for the systems that list them.
 */
final class DesktopNotices {

    private final DesktopState desktop;
    /** The dialog over the desktop, or null when none is up. */
    @Nullable
    private Popup popup;
    @Nullable
    private Balloon balloon;
    /** The balloon up now coming in, on a system whose balloons fade in. */
    private Motion balloonIn = Motion.FINISHED;
    /** A balloon put away, still drawn while it fades out, and its fading. */
    @Nullable
    private Balloon leaving;
    private Motion balloonOut = Motion.FINISHED;
    /** Every notice raised since the desktop opened, newest first, which Frames 10's Action Center lists. */
    private final List<Notice> history = new ArrayList<>();
    /** How many of those came since the Action Center was last opened. */
    private int unread;
    /** Frames 10's Quiet hours: on, a notice goes to the Action Center without popping up or sounding. */
    private boolean quiet;
    /** What of the notice up now can be pressed, as it was drawn last. */
    private final List<ShellPen.Hit> hits = new ArrayList<>();

    /** How long a balloon stays up before it fades away, in milliseconds. */
    private static final long BALLOON_MS = 9_000L;
    /* How many notices the lists of them keep. */
    private static final int HISTORY_MAX = 12;

    DesktopNotices(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The dialog up over the desktop, or null when none is. */
    @Nullable
    Popup popup() {
        return popup;
    }

    /** Puts a dialog over the desktop, in place of any that was up. */
    void show(final Popup dialog) {
        dismissPopup();
        this.popup = dialog;
    }

    /** Puts the dialog away. */
    void dismissPopup() {
        final Popup was = this.popup;
        this.popup = null;
        if (was != null) {
            was.close();
        }
    }

    /** Whether a dialog is up; while one is, it takes every click, key and wheel turn. */
    boolean popupUp() {
        return popup != null && popup.isOpen();
    }

    /** Whether the dialog up has a window of the desktop's, which is moved and closed as any other. */
    boolean inWindow() {
        return popupUp() && desktop.wm().windowOf(popup) != null;
    }

    /**
     * A click at a desktop-local point while a dialog is up: only the dialog answers it, and a click beside it rings
     * the bell. Returns whether it was taken here; one on the window the dialog has is that window's to take.
     */
    boolean clickPopup(final double x, final double y, final int button) {
        if (!popupUp()) {
            return false;
        }
        final DesktopWindow window = desktop.wm().windowOf(popup);
        if (window != null && x >= window.x() && x < window.x() + window.width() && y >= window.y()
                && y < window.y() + window.height()) {
            return false;
        }
        if (window != null || !popup.contains(x, y)) {
            PacketDistributor.sendToServer(new MachineSoundPayload(desktop.hostPos(), SystemSound.BEEP));
        }
        if (window != null) {
            return true;
        }
        popup.mouseClicked(x, y, button);
        if (!popup.isOpen()) {
            popup = null;
        }
        return true;
    }

    /** A button let go at a desktop-local point while a dialog is up; whether it was taken here, as above. */
    boolean releasePopup(final double x, final double y, final int button) {
        if (!popupUp() || inWindow()) {
            return false;
        }
        popup.mouseReleased(x, y, button);
        return true;
    }

    /** A key while a dialog is up: Enter or Escape answers it, and nothing leaks behind it. */
    boolean keyPopup(final int key, final int scanCode, final int modifiers) {
        if (!popupUp()) {
            return false;
        }
        popup.keyPressed(key, scanCode, modifiers);
        if (!popup.isOpen()) {
            popup = null;
        }
        return true;
    }

    /** Opens a modal error dialog with that title and message over the desktop, and the machine sounds it. */
    void showError(final String title, final String message) {
        show(new DesktopPopup(title, message, desktop.textFont()));
        PacketDistributor.sendToServer(new MachineSoundPayload(desktop.hostPos(), SystemSound.ERROR));
    }

    /**
     * The error for a {@code .dat} touched by hand. A {@code .dat} is a read-only projection of the computer's stored
     * items, so the only sanctioned way to move those items is the Network Interactor.
     */
    void datLocked() {
        showError(GameText.resolve(DesktopTexts.ERROR), GameText.resolve(DesktopTexts.DAT_LOCKED));
    }

    /**
     * Asks a question over the whole desktop, running {@code yes} only when the answer is Yes; on a classic Quince
     * system, as its own alert.
     */
    void ask(final String title, final String message, @Nullable final Runnable yes) {
        final QuinceLook look = desktop.quince() ? desktop.quinceShell().look() : null;
        show(new QuestionPopup(title, message, desktop.textFont(), yes,
                look != null && look.classic() ? look : null));
    }

    /** The question or note up over the desktop, or null while none is. */
    @Nullable
    QuestionPopup question() {
        return popup instanceof QuestionPopup q && q.isOpen() ? q : null;
    }

    /** The Open with chooser up over the desktop, or null while none is. */
    @Nullable
    OpenWithPopup chooser() {
        return popup instanceof OpenWithPopup chooser && chooser.isOpen() ? chooser : null;
    }

    /**
     * Has the desktop give the dialog a window; the classic Quince systems' alerts, which had no bar to be moved by,
     * are drawn at the height every dialog rides at, over a desktop {@code sw} by {@code sh}. One that closed by its
     * own choice rather than by a click the desktop saw, as Open with can, is put away first.
     */
    void renderPopup(final GuiGraphics g, final OsSkin skin, final int mouseX, final int mouseY, final int sw,
                     final int sh) {
        if (popup != null && !popup.isOpen()) {
            popup = null;
        }
        if (popup == null) {
            return;
        }
        final UiContext ctx = new UiContext(skin, desktop.textFont(), mouseX, mouseY, 0f);
        if (!popup.title().isEmpty()) {
            Popup.hosted((dialog, drawn) -> desktop.wm().showPopup(null, dialog, drawn),
                    () -> popup.renderIn(g, ctx, 0, 0, sw, sh));
            return;
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.POPUP);
        popup.renderIn(g, ctx, 0, 0, sw, sh);
        g.pose().popPose();
    }

    /**
     * Raises a balloon. Unlike an error, it takes nothing over: the machine is telling the player something, not
     * asking them to answer, so the desktop stays usable underneath it.
     */
    void showBalloon(final String title, final String body) {
        showBalloon(title, body, "");
    }

    /** The heading of the balloon up now, or empty when there is none or it has gone. */
    String balloonTitle() {
        return balloon == null || System.currentTimeMillis() > balloon.until() ? "" : balloon.title();
    }

    /** The words of the balloon up now, or empty when there is none or it has gone. */
    String balloonBody() {
        return balloon == null || System.currentTimeMillis() > balloon.until() ? "" : balloon.body();
    }

    /**
     * The same, for a notice that is also an invitation: clicking it opens the program it is about. Which is how a
     * machine of one edition said hello on its first start: one sentence from the corner, and the offer left open for
     * as long as the sentence was up.
     *
     * @param opens the window key of the program a click on it opens, or empty
     */
    void showBalloon(final String title, final String body, final String opens) {
        showBalloon(title, body, opens, null);
    }

    /** The same, from the machine's UPS: {@code battery} is shown under the words, as the desktop shows it. */
    void showBalloon(final String title, final String body, final String opens, @Nullable final Battery battery) {
        showBalloon(new Said("", title, body, opens, ""), battery);
    }

    /** The same, for a notice that may say what it comes from and offer its action as a button. */
    void showBalloon(final Said said, @Nullable final Battery battery) {
        history.add(0, new Notice(said.title(), said.body(), said.opens(), desktop.prefs().clockText()));
        if (history.size() > HISTORY_MAX) {
            history.remove(history.size() - 1);
        }
        unread++;
        if (quiet) {
            return;
        }
        // A box with a button waits for it, on the systems that told things in one.
        final long until = NoticeFaces.of(desktop).waits() ? Long.MAX_VALUE : System.currentTimeMillis() + BALLOON_MS;
        this.balloon = new Balloon(said.from(), said.title(), said.body(), until, said.opens(), said.action(), battery);
        this.balloonIn = desktop.motion().start(MotionKinds.NOTICE_SHOW);
        this.leaving = null;
        PacketDistributor.sendToServer(new MachineSoundPayload(desktop.hostPos(), SystemSound.NOTIFY));
    }

    /** The notices raised since the desktop opened, newest first. */
    List<Notice> history() {
        return Collections.unmodifiableList(history);
    }

    /** How many notices came since the Action Center was last opened. */
    int unread() {
        return unread;
    }

    /** The Action Center was opened: what it lists has been seen. */
    void markRead() {
        unread = 0;
    }

    /** Clears the Action Center's list, and the one up in the corner with it. */
    void clearAll() {
        history.clear();
        unread = 0;
        letGo();
    }

    /** Takes one notice off the Action Center's list. */
    void forget(final Notice notice) {
        history.remove(notice);
    }

    /** Whether Quiet hours is on. */
    boolean quiet() {
        return quiet;
    }

    /** Turns Quiet hours on or off. */
    void toggleQuiet() {
        quiet = !quiet;
    }

    /** Whether a balloon is up. */
    boolean balloonUp() {
        return balloon != null;
    }

    /** Whether a balloon is on the glass: one up, or one still fading out. */
    boolean balloonDrawn() {
        return balloon != null || leaving != null;
    }

    /** Puts the balloon away. */
    void dismissBalloon() {
        letGo();
    }

    /** Draws the notice up now as this system draws one, faded in and out on a system whose notices fade. */
    void renderBalloon(final GuiGraphics g, final int tbY, final int sw) {
        if (balloon != null && System.currentTimeMillis() > balloon.until()) {
            letGo();
        }
        hits.clear();
        final double now = DesktopMotion.now();
        if (balloon != null) {
            final Balloon up = balloon;
            FadeLayer.draw(g, (float) balloonIn.opacity(now), () -> paint(g, up, tbY, sw, hits));
            return;
        }
        if (leaving != null) {
            if (balloonOut.done(now)) {
                leaving = null;
                return;
            }
            final Balloon going = leaving;
            FadeLayer.draw(g, (float) balloonOut.opacity(now), () -> paint(g, going, tbY, sw, new ArrayList<>()));
        }
    }

    /**
     * A click on the desktop, asked of the balloon first. What puts it away only does that; anywhere else on a balloon
     * that carries an offer takes it up, which is what made those balloons worth clicking rather than dismissing.
     *
     * @return null when the click missed the balloon; else the key of the program to open, or empty for none
     */
    @Nullable
    String clickBalloon(final double mx, final double my) {
        if (balloon == null) {
            return null;
        }
        final String on = pressed(mx, my);
        if (on == null) {
            return null;
        }
        final String opens = balloon.opens();
        letGo();
        return "close".equals(on) || "later".equals(on) ? "" : opens;
    }

    /**
     * Where the button of the notice up now is: 0 what takes it up, 1 what only puts it away; zeros when no notice
     * with an action is up.
     */
    int[] offerButtonCenter(final int index) {
        final int[] later = ShellPen.point(hits, "later");
        final int[] at = index == 0 ? ShellPen.point(hits, "act") : later != null ? later
                : ShellPen.point(hits, "close");
        return balloon == null || balloon.action().isEmpty() || at == null ? new int[] {0, 0} : at;
    }

    /* What of the notice is at a point, the last drawn on top; null where there is none of it. */
    @Nullable
    private String pressed(final double mx, final double my) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            if (hits.get(i).holds(mx, my)) {
                return hits.get(i).id();
            }
        }
        return null;
    }

    private void paint(final GuiGraphics g, final Balloon shown, final int tbY, final int sw,
                       final List<ShellPen.Hit> to) {
        final NoticeFace face = NoticeFaces.of(desktop);
        face.paint(face.pen(g, to), shown, face.box(shown, tbY, sw));
    }

    /* The balloon put away: gone at once, or drawn fading out where the system fades its balloons away. */
    private void letGo() {
        if (balloon != null) {
            final Motion going = desktop.motion().start(MotionKinds.NOTICE_HIDE);
            if (!going.done(DesktopMotion.now())) {
                leaving = balloon;
                balloonOut = going;
            }
        }
        balloon = null;
    }

    /**
     * A notice from the system itself, which takes nothing over.
     *
     * @param from   what it comes from, shown where the desktop names it, or empty
     * @param until  when it goes by itself
     * @param opens  the program a click on it opens, or empty when clicking it only puts it away
     * @param action the label of its button that opens {@code opens}, or empty for one with no words of its own
     */
    record Balloon(String from, String title, String body, long until, String opens, String action,
                   @Nullable Battery battery) {

        /** How much of its time is still to go, from one down to nought. */
        double left(final long now) {
            return Math.clamp((this.until - now) / (double) BALLOON_MS, 0.0, 1.0);
        }
    }

    /**
     * What a notice says, as the machine raises it: what it comes from, its title and words, the program it opens and
     * the label of the button that opens it, each empty when the notice has none.
     */
    record Said(String from, String title, String body, String opens, String action) {
    }

    /**
     * The battery of the machine's UPS, under a notice the UPS raised.
     *
     * @param percent how full it is
     * @param minutes how long it lasts at the load, in whole minutes
     */
    record Battery(int percent, long minutes) {
    }

    /**
     * A notice as the Action Center keeps it: what it said, the program a click on it opens, and the time on the
     * clock when it came.
     */
    record Notice(String title, String body, String opens, String time) {
    }
}
