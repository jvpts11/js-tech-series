/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload.Stands;
import dev.jstech.computers.operation.payload.program.StudioPhonePayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableClock;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The telephone in Virtual Studio's emulator (computers/docs/design/sigma.md): a model's face with the app the computer
 * runs on its screen, drawn by that model's own system as a real one would draw it, and worked with the mouse and the
 * keys. It is as large as the place it stands in lets it be, up to the real one's size; drawn smaller, its app is laid
 * out on somewhat less than the real one's screen, so its words stay large enough to be read.
 */
public final class EmulatedPhone {

    private final IHostAddress host;
    private final UUID device = UUID.randomUUID();
    private final MobileSession session;
    private PortableModel model = PortableModel.SUNSUNG_NEBULA_S10;
    private String app = "";
    @Nullable
    private UiWindowPayload shown;
    private List<MobileCanvas.Press> presses = List.of();
    /* Where its screen was last drawn, how large it is in its own pixels, and how large one of them is drawn. */
    private float left;
    private float top;
    private int wide;
    private int tall;
    private float zoom = 1.0F;
    /* Where the button went down on its screen, NaN while it is up; and what follows it from there. */
    private double downX = Double.NaN;
    private double downY;
    @Nullable
    private MobileCanvas.Press following;

    /* The least of the model's own size its screen is drawn at, where there is little room. */
    private static final float LEAST = 0.4F;
    /* How much larger than it is drawn its screen is laid out: its words shrink by that much, and no more. */
    private static final float LAID_OUT = 1.4F;
    /* A press that moves less than this is a tap. */
    private static final double TAP_SLOP = 4.0;
    private static final int FULL = 100;
    private static final int BACKSPACE = 259;
    private static final int ENTER = 257;

    /** A telephone on the desktop of the computer at {@code host}. */
    public EmulatedPhone(final IHostAddress host) {
        this.host = host;
        // What is done in the app goes to the computer that runs it, as its own windows' does.
        this.session = new MobileSession(device, event -> {
            if (shown != null) {
                PacketDistributor.sendToServer(new UiEventPayload(host, shown.program(), shown.window(),
                        event.widget(), event.kind(), event.said(), event.number(), event.second()));
            }
        });
    }

    /** Its model, which it draws the app as. */
    public PortableModel model() {
        return model;
    }

    /** It is a {@code picked} from now on. */
    public void become(final PortableModel picked) {
        model = picked;
    }

    /** The app about to run on it, {@code project}, and the pictures it brings, by their files' names. */
    public void bring(final String project, final Map<String, String> pictures) {
        stop();
        app = project;
        OwnPictures.bring(app, pictures);
    }

    /** Whether it shows an app. */
    public boolean showing() {
        return shown != null;
    }

    /** Whether {@code window} is of the app it shows. */
    public boolean shows(final UiWindowPayload window) {
        return shown != null && shown.program() == window.program() && shown.window() == window.window();
    }

    /** Takes the app's window as it stands now, or lets it go when the app closed it. */
    public void take(final UiWindowPayload window) {
        if (!window.open()) {
            shown = null;
            OwnAppViews.forget(device);
            return;
        }
        if (!shows(window)) {
            session.opens(OpenApp.own(app));
        }
        shown = window.addedTo(shown);
        session.own().told(shown);
        OwnAppViews.show(new PortableAppPayload(device, app, Stands.RUNNING, Optional.of(shown), Optional.empty(),
                Text.EMPTY, 0));
    }

    /** The app it runs is ended. */
    public void stop() {
        if (shown != null) {
            PacketDistributor.sendToServer(new StudioPhonePayload(host, StudioPhonePayload.Action.END,
                    String.valueOf(shown.program()), ""));
            shown = null;
            OwnAppViews.forget(device);
        }
    }

    /**
     * Draws it in the middle of the place {@code w} by {@code h} at {@code (x, y)}, the pointer at
     * {@code (mouseX, mouseY)}.
     */
    public void paint(final GuiGraphics g, final int x, final int y, final int w, final int h, final double mouseX,
                      final double mouseY) {
        final PortableFace face = PortableFace.of(model);
        final float scale = Math.max(LEAST, Math.min(1.0F, Math.min((float) w / face.width(),
                (float) h / face.height())));
        final float faceX = x + (w - face.width() * scale) / 2;
        final float laid = Math.min(1.0F, scale * LAID_OUT);
        left = faceX + face.screenX() * scale;
        top = y + face.screenY() * scale;
        zoom = scale / laid;
        wide = Math.max(1, Math.round(model.screenWidth() * laid));
        tall = Math.max(1, Math.round(model.screenHeight() * laid));
        g.pose().pushPose();
        g.pose().translate(left, top, 0.0F);
        g.pose().scale(zoom, zoom, 1.0F);
        final MobileCanvas canvas = new MobileCanvas(g, Minecraft.getInstance().font, wide, tall);
        canvas.clipped(0, 0, wide, tall, () -> {
            if (shown == null) {
                canvas.rect(0, 0, wide, tall, MobileParts.colours().black());
            } else {
                IMobileLook.of(model.system(), MobileStyle.AS_IT_COMES).paint(canvas,
                        frame(acrossOf(mouseX), downOf(mouseY)));
            }
        });
        presses = canvas.presses();
        g.pose().popPose();
        g.pose().pushPose();
        g.pose().translate(faceX, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.blit(MobileArt.face(model), 0, 0, face.width(), face.height(), 0.0F, 0.0F, face.width() * 2,
                face.height() * 2, face.width() * 2, face.height() * 2);
        g.pose().popPose();
    }

    /** The button goes down on it at {@code (x, y)}; false when that is not on its screen. */
    public boolean down(final double x, final double y) {
        if (shown == null || x < left || y < top || acrossOf(x) >= wide || downOf(y) >= tall) {
            return false;
        }
        downX = acrossOf(x);
        downY = downOf(y);
        following = null;
        for (final MobileCanvas.Press press : presses) {
            if (press.has(downX, downY)) {
                following = press.tap().action() == MobileTap.Action.DRAG ? press : null;
                break;
            }
        }
        if (following != null) {
            follow(downX, downY, false);
        } else {
            session.scrolling().hold(downY, MotionClock.now());
        }
        return true;
    }

    /** The pointer is drawn to {@code (x, y)} with the button down. */
    public void move(final double x, final double y) {
        if (Double.isNaN(downX)) {
            return;
        }
        if (following != null) {
            follow(acrossOf(x), downOf(y), false);
        } else {
            session.scrolling().drag(downOf(y), MotionClock.now());
        }
    }

    /** The button goes up at {@code (x, y)}: what it went down on is done when it did not move. */
    public void up(final double x, final double y) {
        if (Double.isNaN(downX)) {
            return;
        }
        final boolean still = Math.abs(acrossOf(x) - downX) < TAP_SLOP && Math.abs(downOf(y) - downY) < TAP_SLOP;
        if (following != null) {
            follow(acrossOf(x), downOf(y), true);
        } else {
            session.scrolling().letGo(MotionClock.now(), !still && !MotionClock.reduced());
            if (still) {
                tap();
            }
        }
        following = null;
        downX = Double.NaN;
    }

    /** The wheel turned over it. */
    public void wheel(final boolean up) {
        session.scrollBy(up ? -1 : 1);
    }

    /** Whether one of the app's fields takes what is typed. */
    public boolean typing() {
        return shown != null && session.own().focused();
    }

    /** Types {@code letter} in the field touched; false when none is. */
    public boolean type(final char letter) {
        return shown != null && session.own().type(letter);
    }

    /** The key {@code key} was pressed: it takes a letter back, or says the field is done. */
    public boolean key(final int key) {
        return shown != null && (key == BACKSPACE ? session.own().erase()
                : key == ENTER && session.own().enter());
    }

    /** What the app's window says and holds now, or null while it shows none; for tests. */
    @Nullable
    public UiWindowPayload window() {
        return shown;
    }

    /** The middle of the place on the desktop that does something when pressed, the {@code n}th drawn; for tests. */
    public double[] pressPoint(final int n) {
        final MobileCanvas.Press press = presses.reversed().get(n);
        return new double[] {left + (press.x() + press.w() / 2) * zoom, top + (press.y() + press.h() / 2) * zoom};
    }

    /* How far across its screen the point {@code x} of the desktop is, in the screen's own pixels; and how far down. */
    private double acrossOf(final double x) {
        return (x - left) / zoom;
    }

    private double downOf(final double y) {
        return (y - top) / zoom;
    }

    private void tap() {
        for (final MobileCanvas.Press press : presses) {
            if (press.has(downX, downY)) {
                switch (press.tap().action()) {
                    case RUN -> {
                        if (press.tap().run() != null) {
                            press.tap().run().run();
                        }
                    }
                    case BACK, HOME -> session.own().back();
                    // Nothing else of its system is there to be opened: it runs the one app.
                    default -> {
                    }
                }
                return;
            }
        }
    }

    private void follow(final double x, final double y, final boolean done) {
        if (following != null && following.tap().drag() != null) {
            following.tap().drag().to((float) ((x - following.x()) / following.w()),
                    (float) ((y - following.y()) / following.h()), done);
        }
    }

    /* What its screen shows this frame: the app, on a model set up as it comes. */
    private MobileFrame frame(final double mouseX, final double mouseY) {
        final Minecraft minecraft = Minecraft.getInstance();
        final long dayTime = minecraft.level == null ? 0L : minecraft.level.getDayTime();
        return new MobileFrame(model, MobilePage.APP, MobileApp.PLAYER, Set.of(), List.of(), false, FULL, null,
                PortableClock.time(dayTime, true), PortableClock.day(dayTime), "", mouseX, mouseY, null, 0.0F,
                MobileSession.ALL_TAB, session.scroll(), minecraft.level == null ? 0L
                : minecraft.level.getGameTime(), session, PortableStorage.Room.EMPTY, MobileSystem.NEVER,
                MobileSetup.AS_IT_COMES, app, List.of());
    }
}
