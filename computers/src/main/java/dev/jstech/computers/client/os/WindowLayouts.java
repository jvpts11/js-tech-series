/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.client.MachineAt;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.WindowChangesPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.WindowChange;
import dev.jstech.computers.os.WindowCopy;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The windows a machine has open, as the machine has them. They are the machine's, not this client's: they arrive from
 * the server as the desktop opens, everything done to them here is told back, and everything somebody else at the same
 * machine does to them comes in as they do it, what is typed in a window with the rest. They stay with the machine when
 * the desktop closes, for whoever looks next and after the game is closed.
 *
 * <p>What stays in this client is only the programs themselves, kept per machine so a window opened again needs not ask
 * for everything anew: it shows what the machine says of it all the same.
 */
final class WindowLayouts {

    private final DesktopState desktop;
    private final IHostAddress host;
    /* The machine that stood at the address as this desktop was opened: a rack's may turn to another server. */
    @Nullable
    private final NodeUuid machine;
    /** Whether the machine's layout has been applied to this desktop. */
    private boolean restored;
    /* The windows as the machine has them, without what they show, by their number; and the workspace it has up. */
    private final Map<Integer, OpenWindow> told = new LinkedHashMap<>();
    private int toldWorkspace;
    /* What the machine has each of them show, beside which what is done here is weighed. */
    private final Map<Integer, WindowCopy> copies = new HashMap<>();
    /* How the windows stood over one another when that was last told or heard, and only what is done here changes it. */
    private List<Integer> toldOrder = List.of();
    /* When what the programs show is weighed again. */
    private long weighedAgainAt;
    /* When this player last did something at the desktop: until a moment after, the windows keep their order. */
    private long touchedAt;
    /*
     * When each window was last as somebody else left it: what it shows is theirs to tell until this player does
     * something here. A game or a player of music goes on by itself on every desktop showing it, and with every one of
     * them telling where it is, none of them would be right.
     */
    private final Map<Integer, Long> theirs = new HashMap<>();
    /*
     * The windows closed here, once the machine is told of it. What it said before it heard may still be on its way
     * with one of them in it, which would open it again, empty; a window's number is never another's.
     */
    private final Set<Integer> closedHere = new HashSet<>();
    /**
     * Set when this desktop is closing because the player shut the machine down or restarted it, so the layout is
     * not handed back to the machine on the way out: the server has just cleared it, and a late arrival would bring
     * windows back on a machine that is off or rebooting.
     */
    private boolean powerCycling;
    /**
     * Set on a desktop drawn for a monitor's face in the world: it shows the machine's layout as the server describes
     * it and tells the machine nothing back, since nobody is at it.
     */
    private boolean mirroring;

    /** How many machines' programs are kept at once, past which the least recently seen is let go. */
    private static final int MAX_SAVED_DESKTOPS = 16;
    /*
     * How often what the programs show is weighed against what the machine was told, so whoever looks at its monitor
     * sees a page being written or a window being moved; and one more millisecond for each so many letters weighed, so
     * a long text goes less often.
     */
    private static final long WEIGHED_EVERY_MS = 200L;
    private static final int LETTERS_A_MS = 200;
    /* How long after a player's last key or click somebody else's windows may come in front of theirs. */
    private static final long LEFT_ALONE_MS = 2_000L;
    /*
     * The live programs kept per machine while its monitor is left, by the number of their window, so going back finds
     * each as it was. Access-ordered and bounded, so a long session that visits many machines does not grow it without
     * limit. A program let go is closed, so it waits on no answer and listens for nothing.
     */
    private static final Map<IHostAddress, Map<Integer, IDesktopApp>> SAVED_APPS =
            HostMemory.ofLatest(MAX_SAVED_DESKTOPS, WindowLayouts::close);
    /*
     * The welcome a machine's face in the world is drawn with while this client has no program of its own for it: one
     * per machine, so a face shown again as its layout changes keeps the facts the machine already sent.
     */
    private static final Map<IHostAddress, WelcomeApp> FACE_WELCOMES = HostMemory.ofAll();
    /*
     * The programs a machine's face in the world is drawn with while this client has none of the machine's own, by the
     * number of their window: made as the machine's desktop makes them when it is opened, each handed what the machine
     * says of it, and kept per machine so a face shown again as its layout changes keeps them. Access-ordered and
     * bounded as the kept programs are; a program let go is closed, so it waits on no answer.
     */
    private static final Map<IHostAddress, Map<Integer, IDesktopApp>> FACE_PROGRAMS =
            HostMemory.ofLatest(MAX_SAVED_DESKTOPS, WindowLayouts::close);
    /* What each program of a face's own was last handed. */
    private static final Map<IDesktopApp, String> FACED_WITH = new WeakHashMap<>();
    /** Moves on each time the programs this client has for any machine change hands. */
    private static int generation;

    WindowLayouts(final DesktopState desktop, final IHostAddress host) {
        this.desktop = desktop;
        this.host = host;
        this.machine = MachineAt.of(host);
    }

    /** Lets go of every machine's kept programs, as the player leaves a world. */
    static void forgetAll() {
        SAVED_APPS.clear();
        FACE_WELCOMES.values().forEach(WelcomeApp::onClosed);
        FACE_WELCOMES.clear();
        FACE_PROGRAMS.values().forEach(WindowLayouts::close);
        FACE_PROGRAMS.clear();
        FACED_WITH.clear();
        BorderLinkApp.forget();
        NetworkInteractorApp.forget();
        NetworkManagerApp.forget();
        DrawingClock.forget();
        generation++;
    }

    /**
     * How many times the programs this client has for any machine have changed hands: a desktop opened or left, a
     * session ended. A monitor's face drawn with them looks again when it moves on.
     */
    static int generation() {
        return generation;
    }

    /**
     * The programs this client has for the machine at {@code host}, by the number of their window: those of the desktop
     * open on the player's screen when it is that machine's, otherwise those kept since its desktop was left; none at
     * all for a machine this client never sat at.
     */
    static Map<Integer, IDesktopApp> programsOf(final IHostAddress host) {
        final DesktopState open = DesktopScreen.current();
        if (open != null && open.hostPos().equals(host)) {
            final Map<Integer, IDesktopApp> apps = new LinkedHashMap<>();
            for (final DesktopWindow w : open.wm().all()) {
                if (!w.dialog()) {
                    apps.put(w.id(), w.app());
                }
            }
            return apps;
        }
        return SAVED_APPS.getOrDefault(host, Map.of());
    }

    /** That the player did something at the desktop just now. */
    void touched() {
        this.touchedAt = Util.getMillis();
    }

    /**
     * Takes the windows the machine says it has: all of them, once, as the desktop opens; and after that whatever
     * somebody else at the machine does to them. Something the player already opened before the first word arrived
     * stays, and is told to the machine with the rest.
     */
    void apply(final DesktopWindowsPayload payload) {
        if (this.mirroring) {
            return;
        }
        if (this.restored) {
            this.follow(payload);
            return;
        }
        this.restored = true;
        // The machine's programs are this desktop's now, which a face of it in the world draws from.
        generation++;
        // Only a desktop that has workspaces comes back on another than the first.
        this.desktop.wm().setWorkspace(this.desktop.hasWorkspaces() ? payload.workspace() : 0);
        this.toldWorkspace = this.desktop.wm().workspace();
        final Map<Integer, IDesktopApp> saved = new HashMap<>(SAVED_APPS.getOrDefault(this.host, Map.of()));
        final List<DesktopWindow> already = List.copyOf(this.desktop.wm().all());
        this.desktop.wm().all().clear();
        final Map<DesktopWindow, Integer> openedAt = new HashMap<>();
        for (final DesktopWindowsPayload.WireWindow wire : payload.windows()) {
            final OpenWindow ow = wire.toOpenWindow();
            final DesktopWindow w = this.bringBack(ow, saved.remove(ow.id()));
            this.know(ow, w, wire.revision());
            if (w != null) {
                this.desktop.wm().all().add(w);
                if (ow.opened() != OpenWindow.NO_ORDER) {
                    openedAt.put(w, ow.opened());
                }
            }
        }
        this.toldOrder = this.order();
        this.desktop.wm().all().addAll(already);
        // A kept program no window came back for is closed, as its window would have closed it.
        close(saved);
        this.backInOrder(openedAt);
    }

    /** Takes what somebody at the machine did in one of its windows, this player among them. */
    void take(final WindowChangesPayload payload) {
        final WindowCopy copy = this.copies.get(payload.window());
        if (copy == null || this.mirroring) {
            return;
        }
        if (payload.yours()) {
            copy.taken(payload.changes());
            return;
        }
        this.theirs.put(payload.window(), Util.getMillis());
        final DesktopWindow w = this.byId(payload.window());
        if (payload.anew()) {
            final Map<String, String> fields = WindowChange.applied(Map.of(), payload.changes());
            copy.told(fields, payload.revision());
            if (w != null) {
                this.show(w, KeptFields.stateOf(fields));
            }
            return;
        }
        final Map<String, String> now = w == null ? Map.of() : KeptFields.of(w.app().saveState());
        final Map<String, String> shown = copy.followed(payload.changes(), now);
        if (w != null && !shown.equals(now)) {
            this.show(w, KeptFields.stateOf(shown));
        }
    }

    /**
     * Shows the windows the machine has open on a desktop drawn for a monitor's face: each layout the server describes
     * comes in whole, and nothing is ever told back.
     *
     * <p>A window whose program this client has, on the desktop open on its screen or kept since that desktop was
     * left, is drawn by that very program, brought up to what the machine says of it by now. A window this client has
     * no program for, as after the game was left and joined again, is drawn by a program of the face's own, made as the
     * machine's desktop makes it and handed what the machine says of it; it is let go once a program of the player's
     * draws that window. Only while a desktop is open on the player's screen is none made, since a program made then
     * would take the replies meant for that desktop's: the window is drawn with no program behind it
     * ({@link MirroredWindowApp}) until the screen is closed and the face looks again.
     *
     * <p>The machine's own welcome draws a welcome of its own on the face in the same way, kept apart since it only
     * reads facts the machine hands every welcome open at it.
     */
    void mirror(final List<OpenWindow> windows, final int workspace) {
        this.mirroring = true;
        this.restored = true;
        final DesktopWindows wm = this.desktop.wm();
        wm.all().clear();
        wm.setWorkspace(this.desktop.hasWorkspaces() ? workspace : 0);
        final Map<Integer, IDesktopApp> lives = programsOf(this.host);
        // The desktop open on the player's screen follows its machine by itself; one left is brought up to it here.
        final boolean open = DesktopScreen.current() != null && DesktopScreen.current().hostPos().equals(this.host);
        final Map<Integer, IDesktopApp> before = new HashMap<>(FACE_PROGRAMS.getOrDefault(this.host, Map.of()));
        final Map<Integer, IDesktopApp> own = new LinkedHashMap<>();
        boolean welcomeOnFace = false;
        for (final OpenWindow ow : OpenWindow.numbered(windows)) {
            // A window no launcher or program names (the machine's own welcome) shows no title rather than its key.
            final String name = this.desktop.nameOf(ow.key());
            final IDesktopApp live = lives.get(ow.id());
            IDesktopApp app = live != null && (open || live.saveState().equals(ow.state())
                    || live.followState(ow.state())) ? live : null;
            if (app == null && WelcomeApp.KEY.equals(ow.key())) {
                app = FACE_WELCOMES.computeIfAbsent(this.host, WelcomeApp::new);
                welcomeOnFace = true;
            }
            if (app == null) {
                app = this.ofFace(ow, before.remove(ow.id()));
                if (app != null) {
                    own.put(ow.id(), app);
                }
            }
            if (app == null) {
                app = new MirroredWindowApp(name.equals(ow.key()) ? "" : name, ow.w(), ow.h());
            }
            app.applySkin(this.desktop.prefs().skin());
            final DesktopWindow w = new DesktopWindow(app, ow.key(), ow.x(), ow.y(), ow.w(), ow.h());
            w.known(ow.id());
            this.putBack(w, ow);
            wm.all().add(w);
        }
        if (!welcomeOnFace) {
            final WelcomeApp gone = FACE_WELCOMES.remove(this.host);
            if (gone != null) {
                gone.onClosed();
            }
        }
        // A program of the face's own whose window is gone goes with it.
        close(before);
        if (own.isEmpty()) {
            FACE_PROGRAMS.remove(this.host);
        } else {
            FACE_PROGRAMS.put(this.host, own);
        }
    }

    /**
     * Tells the machine what was done to its windows here, whenever something was: a program opened or closed at once,
     * which anything reading its memory ledger (the Task Manager above all) goes by, and where the windows stand and
     * what is in them several times a second, which is what whoever looks at the machine sees of somebody typing.
     */
    void pushIfChanged() {
        if (!this.restored || this.powerCycling || this.mirroring) {
            return;
        }
        final long time = Util.getMillis();
        final boolean others = this.windowsCameOrWent();
        if (!others && time < this.weighedAgainAt) {
            return;
        }
        final int letters = this.tell(false);
        this.weighedAgainAt = time + WEIGHED_EVERY_MS + letters / LETTERS_A_MS;
    }

    /** Marks this desktop as closing because the machine is going down or restarting. */
    void powerCycling() {
        this.powerCycling = true;
    }

    /**
     * Tells the machine the last of what was done as the desktop closes, unless the machine is going down, and keeps
     * the programs in this client. A question left unanswered is not kept, and neither is a window of one of the
     * machine's own programs: the machine sends it again, as it stands, the moment anyone looks.
     */
    void keep() {
        if (this.restored && !this.powerCycling && !this.mirroring) {
            this.tell(true);
        }
        final Map<Integer, IDesktopApp> apps = new LinkedHashMap<>();
        for (final DesktopWindow w : this.desktop.wm().all()) {
            // A remote session in a window is the player's, not the machine's: it ends with the desktop around it.
            if (w.dialog() || w.app() instanceof RemoteSessionApp) {
                w.app().onClosed();
            } else if (kept(w)) {
                apps.put(w.id(), w.app());
            }
        }
        // Kept for the machine this desktop was opened on, whichever server its rack shows by now.
        MachineAt.as(this.host, this.machine, () -> {
            if (apps.isEmpty()) {
                SAVED_APPS.remove(this.host);
            } else {
                SAVED_APPS.put(this.host, apps);
            }
        });
        generation++;
    }

    /* What somebody else at the machine did to its windows, or the machine did itself. */
    private void follow(final DesktopWindowsPayload payload) {
        final DesktopWindows wm = this.desktop.wm();
        for (final int gone : payload.closed()) {
            this.told.remove(gone);
            this.copies.remove(gone);
            this.theirs.remove(gone);
            final DesktopWindow w = this.byId(gone);
            if (w != null) {
                wm.close(w);
            }
        }
        final List<DesktopWindow> order = new ArrayList<>();
        for (final DesktopWindowsPayload.WireWindow wire : payload.windows()) {
            final OpenWindow ow = wire.toOpenWindow();
            final OpenWindow before = this.told.get(ow.id());
            DesktopWindow w = this.byId(ow.id());
            if (w == null) {
                // One the machine knows and this desktop has not was just closed here, told of already or about to be.
                if (before != null || !wire.told() || this.closedHere.contains(ow.id())) {
                    continue;
                }
                w = this.bringBack(ow, null);
                this.know(ow, w, wire.revision());
                if (w == null) {
                    continue;
                }
                wm.all().add(w);
            } else if (before != null && before.equals(this.stands(w))) {
                // Not one being moved here right now, whose place is about to be told.
                w.sizeTo(ow.w(), ow.h());
                w.setMaximized(false);
                this.putBack(w, ow);
                this.told.put(ow.id(), this.stands(w));
            }
            order.add(w);
        }
        final boolean asBefore = this.order().equals(this.toldOrder);
        if (Util.getMillis() - this.touchedAt >= LEFT_ALONE_MS) {
            wm.restack(order);
            if (this.desktop.hasWorkspaces()) {
                wm.setWorkspace(payload.workspace());
            }
            this.toldWorkspace = wm.workspace();
            this.toldOrder = this.order();
        } else if (asBefore) {
            this.toldOrder = this.order();
        }
    }

    /* Tells the machine what it does not know yet; how many letters the programs' states took to weigh. */
    private int tell(final boolean last) {
        final DesktopWindows wm = this.desktop.wm();
        final List<OpenWindow> now = this.snapshot();
        final Set<Integer> open = new HashSet<>();
        final List<Integer> fresh = new ArrayList<>();
        final List<Integer> order = this.order();
        boolean moved = wm.workspace() != this.toldWorkspace || !order.equals(this.toldOrder);
        int letters = 0;
        for (final OpenWindow window : now) {
            open.add(window.id());
            letters += window.state().length();
            final OpenWindow known = this.told.get(window.id());
            if (known == null) {
                fresh.add(window.id());
            }
            moved |= known == null || !known.equals(asItStands(window));
        }
        final List<Integer> closed = new ArrayList<>(this.told.keySet());
        closed.removeAll(open);
        if (moved || !closed.isEmpty()) {
            PacketDistributor.sendToServer(DesktopWindowsPayload.fromDesktop(this.host, now, wm.workspace(), fresh,
                    closed));
            this.told.clear();
            now.forEach(window -> this.told.put(window.id(), asItStands(window)));
            this.toldWorkspace = wm.workspace();
            this.toldOrder = order;
            closed.forEach(this.copies::remove);
            closed.forEach(this.theirs::remove);
            this.closedHere.addAll(closed);
        }
        for (final OpenWindow window : now) {
            if (this.theirs.getOrDefault(window.id(), Long.MIN_VALUE) > this.touchedAt) {
                continue;
            }
            final Map<String, String> shown = KeptFields.of(window.state());
            if (fresh.contains(window.id())) {
                this.copies.put(window.id(), new WindowCopy(shown, 0));
                continue;
            }
            final WindowCopy copy = this.copies.get(window.id());
            final int madeOn = copy == null ? 0 : last ? copy.lastRevision() : copy.revision();
            final List<WindowChange> changes = copy == null ? List.of() : last ? copy.lastToTell(shown)
                    : copy.toTell(shown);
            if (!changes.isEmpty()) {
                PacketDistributor.sendToServer(new WindowChangesPayload(this.host, window.id(), madeOn, true, false,
                        changes));
            }
        }
        return letters;
    }

    /* Whether a window is open the machine does not know of, or one it knows is not, or one was put away or back. */
    private boolean windowsCameOrWent() {
        int open = 0;
        for (final DesktopWindow w : this.desktop.wm().all()) {
            if (!kept(w)) {
                continue;
            }
            open++;
            final OpenWindow known = this.told.get(w.id());
            if (known == null || known.minimized() != w.minimized()) {
                return true;
            }
        }
        return open != this.told.size();
    }

    /*
     * The machine has the window {@code ow}, showing what it says, as of {@code revision}; {@code w} is that window on
     * this desktop, null when its program is not here to show it: it is the machine's all the same, and this desktop
     * says nothing of it.
     */
    private void know(final OpenWindow ow, @Nullable final DesktopWindow w, final int revision) {
        if (w == null) {
            return;
        }
        // As it stands here, which a glass of another size may have moved, and is nothing done to it.
        this.told.put(ow.id(), this.stands(w));
        this.copies.put(ow.id(), new WindowCopy(KeptFields.of(ow.state()), revision));
        this.theirs.put(ow.id(), Util.getMillis());
    }

    /*
     * The window {@code ow} of the machine on this desktop, with {@code saved} in it, its program kept since the desktop
     * was left, or a fresh one when none was; null for a program that is no longer installed, which simply does not
     * come back.
     */
    @Nullable
    private DesktopWindow bringBack(final OpenWindow ow, @Nullable final IDesktopApp saved) {
        IDesktopApp app = saved;
        if (app != null) {
            app.applySkin(this.desktop.prefs().skin());
            // A kept program asks the machine again for what may have changed meanwhile.
            app.onRestored();
            if (!ow.state().isEmpty() && !app.saveState().equals(ow.state()) && !app.followState(ow.state())) {
                app.onClosed();
                app = null;
            }
        }
        if (app == null) {
            app = this.desktop.opener().factoryFor(ow.key());
            if (app == null) {
                return null;
            }
            app.applySkin(this.desktop.prefs().skin());
            if (!ow.state().isEmpty()) {
                app.restoreState(ow.state());
            }
        }
        final DesktopWindow w = new DesktopWindow(app, ow.key(), ow.x(), ow.y(), ow.w(), ow.h());
        w.known(ow.id());
        /*
         * Clamped into the current work area: the monitor may be a different size from the one the layout was
         * left on, and a title bar off-screen is a window nobody can reach.
         */
        this.putBack(w, ow);
        return w;
    }

    /* Has the program in {@code w} show {@code state}, or one made afresh when it cannot change what it shows. */
    private void show(final DesktopWindow w, final String state) {
        if (w.app().followState(state)) {
            return;
        }
        final IDesktopApp fresh = this.desktop.opener().factoryFor(w.appKey());
        if (fresh == null) {
            return;
        }
        fresh.applySkin(this.desktop.prefs().skin());
        fresh.restoreState(state);
        w.app().onClosed();
        w.takeOver(fresh);
    }

    /*
     * The face's own program for the window {@code ow}: the one it had, {@code had}, brought up to what the machine says
     * of the window by now, or one made as the machine's desktop makes it when it is opened. None is made while a
     * desktop is open on the player's screen, so the one there was stays as it is until the face looks again; null
     * when there is none then, and for a program no longer installed.
     */
    @Nullable
    private IDesktopApp ofFace(final OpenWindow ow, @Nullable final IDesktopApp had) {
        if (had != null) {
            if (ow.state().equals(FACED_WITH.get(had)) || had.followState(ow.state())) {
                FACED_WITH.put(had, ow.state());
                return had;
            }
            if (DesktopScreen.current() != null) {
                return had;
            }
            had.onClosed();
        }
        if (DesktopScreen.current() != null || WelcomeApp.KEY.equals(ow.key())) {
            return null;
        }
        final IDesktopApp app = this.desktop.opener().factoryFor(ow.key());
        if (app == null) {
            return null;
        }
        app.applySkin(this.desktop.prefs().skin());
        if (!ow.state().isEmpty()) {
            app.restoreState(ow.state());
        }
        FACED_WITH.put(app, ow.state());
        return app;
    }

    /*
     * Puts {@code w} where and as {@code kept} was left, on this work area: one too big for it is made as big as it
     * is, and one whose program needs more than there is comes back maximised, as it would open, since its buttons
     * past the glass's edge are buttons nobody can press.
     */
    private void putBack(final DesktopWindow w, final OpenWindow kept) {
        final DesktopViewport view = this.desktop.view();
        final int workH = view.workAreaBottom() - view.workAreaTop();
        w.titled(this.desktop.prefs().skin());
        w.shrinkTo(view.width(), workH);
        w.moveTo(kept.x(), kept.y(), view.workAreaTop(), view.width(), view.workAreaBottom());
        w.setMinimized(kept.minimized());
        w.setMaximized(kept.maximized() || w.app().minWidth() > view.width() || w.app().minHeight() > workH);
        w.setWorkspaces(this.desktop.hasWorkspaces() ? kept.workspaces() : WorkspaceSet.only(0));
    }

    /** The desktop has another size: whatever would now stand past its edges comes back inside it. */
    void refit() {
        final DesktopViewport view = this.desktop.view();
        final int workH = view.workAreaBottom() - view.workAreaTop();
        for (final DesktopWindow w : this.desktop.wm().all()) {
            if (!w.maximized()) {
                w.shrinkTo(view.width(), workH);
                w.moveTo(w.x(), w.y(), view.workAreaTop(), view.width(), view.workAreaBottom());
            }
        }
    }

    /* Puts each window back at its place in the order they were opened, before any opened from now on. */
    private void backInOrder(final Map<DesktopWindow, Integer> openedAt) {
        if (openedAt.isEmpty()) {
            return;
        }
        int first = Integer.MAX_VALUE;
        for (final DesktopWindow w : openedAt.keySet()) {
            first = Math.min(first, w.serial());
        }
        // From the first serial they were given, so a window opened afterwards still comes after all of them.
        for (final Map.Entry<DesktopWindow, Integer> e : openedAt.entrySet()) {
            e.getKey().restoreOpenedOrder(first + e.getValue());
        }
    }

    /**
     * The windows as the machine should have them: their floating bounds and what they show. A dialog is a question
     * in flight, not something a machine has open, and a window of the machine's own program is the program's.
     */
    private List<OpenWindow> snapshot() {
        final List<DesktopWindow> kept = new ArrayList<>();
        for (final DesktopWindow w : this.desktop.wm().all()) {
            if (kept(w)) {
                kept.add(w);
            }
        }
        // Front-most last, as they stack; each with its place in the order they were opened, which the panel keeps.
        final List<DesktopWindow> opened = new ArrayList<>(kept);
        opened.sort(Comparator.comparingInt(DesktopWindow::openedOrder));
        final List<OpenWindow> out = new ArrayList<>(kept.size());
        for (final DesktopWindow w : kept) {
            out.add(this.stands(w).openedAt(opened.indexOf(w)).withState(w.app().saveState()));
        }
        return out;
    }

    /* The numbers of the windows the machine has, as they stand over one another here, front-most last. */
    private List<Integer> order() {
        final List<Integer> out = new ArrayList<>();
        for (final DesktopWindow w : this.desktop.wm().all()) {
            if (kept(w)) {
                out.add(w.id());
            }
        }
        return out;
    }

    /* Where and as {@code w} stands on this desktop, nothing said of what it shows nor of when it was opened. */
    private OpenWindow stands(final DesktopWindow w) {
        return new OpenWindow(w.appKey(), w.floatX(), w.floatY(), w.floatW(), w.floatH(), w.minimized(),
                w.maximized(), "", w.workspaces(), OpenWindow.NO_ORDER, w.id());
    }

    private static OpenWindow asItStands(final OpenWindow window) {
        return window.withoutState().openedAt(OpenWindow.NO_ORDER);
    }

    @Nullable
    private DesktopWindow byId(final int id) {
        for (final DesktopWindow w : this.desktop.wm().all()) {
            if (w.id() == id) {
                return w;
            }
        }
        return null;
    }

    /*
     * Whether a window is one the machine has open: not a dialog, a question in flight; not a copy window, the
     * desktop's own while a copy runs; not a remote session in a window, the player's way to another computer; and not
     * one of a program of the player's making, which is the program's own.
     */
    private static boolean kept(final DesktopWindow w) {
        return !w.dialog() && !(w.app() instanceof CopyProgressApp) && !(w.app() instanceof RemoteSessionApp)
                && !(w.app() instanceof SigmaWindowApp);
    }

    /* Closes a machine's kept programs as they are let go, so none waits on an answer. */
    private static void close(final Map<Integer, IDesktopApp> programs) {
        programs.values().forEach(IDesktopApp::onClosed);
    }
}
