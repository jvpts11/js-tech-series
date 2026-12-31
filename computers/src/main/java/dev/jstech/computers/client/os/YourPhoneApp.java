/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.GalleryTextures;
import dev.jstech.computers.client.portable.MirroredPhone;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.desktop.YourPhoneActPayload;
import dev.jstech.computers.operation.payload.desktop.YourPhonePayload;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Droidix for PCs' Your phone (computers/docs/design/operating-systems.md): the Droidix phone the player carries, its
 * own screen live beside it and worked with the mouse and the keys; its battery, the Wi-Fi it is on and a way to have
 * it ring; and what it has: the messages of its player, its pictures, which can be kept on the computer, the files on
 * it and its apps. A file let go over the window goes to the phone.
 */
public final class YourPhoneApp implements IDesktopApp {

    private static final Set<YourPhoneApp> OPEN = new HashSet<>();
    /** The phones last told of, for a desktop that says whose is near without the window open. */
    @Nullable
    private static YourPhonePayload last;

    private final IHostAddress host;
    private final MessengerLink link;
    private final List<DroidixPen.Hit> hits = new ArrayList<>();
    @Nullable
    private YourPhonePayload view;
    @Nullable
    private MirroredPhone phone;
    private YourPhoneTexts.Tab tab = YourPhoneTexts.Tab.MESSAGES;
    /** What came of the last thing asked, and until when it is shown, by the machine's clock. */
    private Text note = Text.EMPTY;
    private long noteUntil;
    private long ringsUntil;
    private long askedAt = Long.MIN_VALUE;
    private long tickedAt = Long.MIN_VALUE;
    private int scroll;
    private int most;
    /** Whether the phone's screen was the last thing pressed, so that what is typed goes to it. */
    private boolean onPhone;

    private static final long ASK_EVERY_TICKS = 40L;
    private static final long NOTE_MS = 5_000L;
    private static final long RINGS_MS = 3_000L;
    private static final int WIDE = 391;
    private static final int TALL = 280;
    /* The place the phone stands in: on a window as tall as it opens, and what it gains on a taller one. */
    private static final int PLACE_W = 96;
    private static final int PLACE_H = 180;
    private static final int PLACE_LYING = 170;
    private static final int CONTENT_H = TALL - DroidixChrome.TITLE;
    private static final int TAB_Y = 44;
    private static final int LIST_Y = 62;
    private static final int ROW_H = 23;
    private static final int ROW_GAP = 3;
    private static final int FACE = 16;
    private static final int PICTURE_W = 84;
    private static final int PICTURE_H = 52;
    private static final int PICTURE_GAP = 6;
    private static final int BOX_H = 28;
    private static final int APP_COLUMNS = 5;
    private static final int APP_H = 43;

    /** The phone's apps the computer has a program of its own for, which open here. */
    private static final Map<MobileApp, String> HERE = Map.of(MobileApp.MESSENGER, "messenger",
            MobileApp.CRYPTO_WALLET, "crypto_wallet", MobileApp.NETWORK, "network", MobileApp.CALCULATOR, "calculator",
            MobileApp.BROWSER, "chromo");
    /** Whose icon each of the others wears: one of Droidix's own pictures, or a program's. */
    private static final Map<MobileApp, String> PICTURES = Map.of(MobileApp.ALERTS, "alerts", MobileApp.CAMERA,
            "camera", MobileApp.GALLERY, "gallery", MobileApp.MAPS, "maps", MobileApp.PROSPECTING, "prospect",
            MobileApp.MUSIC, "music", MobileApp.CLOCK, "clock", MobileApp.FILES, "files", MobileApp.NETWORK,
            "network");
    private static final Map<MobileApp, String> PROGRAMS = Map.of(MobileApp.NOTES, "editor", MobileApp.SOUNDFOUNDRY,
            "soundfoundry", MobileApp.WEATHER, "weather");

    public YourPhoneApp(final IHostAddress host, final IHostAddress monitor) {
        this.host = host;
        this.link = MessengerLink.of(host, monitor);
        this.link.attach(this, List::of);
        OPEN.add(this);
        this.ask();
    }

    /** Has the machine at {@code host} say which phones its player carries. */
    static void askFor(final IHostAddress host) {
        PacketDistributor.sendToServer(new YourPhoneActPayload(host, Util.NIL_UUID, YourPhoneActPayload.Act.ASK, ""));
    }

    /** The name of the phone its player carries, as the machine at {@code host} said last; empty for none. */
    static String near(final IHostAddress host) {
        return last == null || !last.hostPos().equals(host) || last.phones().isEmpty() ? ""
                : last.phones().getFirst().name();
    }

    /** The player's phones came back: each open window takes them. */
    public static void accept(final YourPhonePayload payload) {
        last = payload;
        for (final YourPhoneApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.told(payload);
            }
        }
    }

    @Override
    public String title() {
        return DroidixPen.say(YourPhoneTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return WIDE;
    }

    @Override
    public int defaultHeight() {
        return TALL;
    }

    @Override
    public int minWidth() {
        return 300;
    }

    @Override
    public int minHeight() {
        return 200;
    }

    @Override
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.beat();
        this.hits.clear();
        final DroidixPen pen = new DroidixPen(g, font, this.hits, mouseX, mouseY);
        final DroidixInk.Colours c = pen.colours();
        final YourPhonePayload.Phone shown = this.shown();
        if (shown == null) {
            if (this.view != null) {
                this.middle(pen, YourPhoneTexts.NO_PHONE.text(), x + width / 2.0F, y + height / 2.0F, width - 20);
            }
            return;
        }
        final int more = Math.max(-60, height - CONTENT_H);
        final int placeW = this.phone != null && this.phone.lies() ? PLACE_LYING : PLACE_W + Math.max(0, more / 2);
        final int placeH = Math.min(height - 4, PLACE_H + more);
        if (this.phone != null) {
            this.phone.paint(g, x + 4, y + 2, placeW, placeH, mouseX, mouseY);
        }
        final int left = x + placeW + 10;
        final int right = x + width - 12;
        final int foot = y + height - 11 - BOX_H;
        this.head(pen, shown, left, right, y);
        this.tabs(pen, left, right, y + TAB_Y);
        if (this.phone == null) {
            this.middle(pen, YourPhoneTexts.IS_OFF.text(), (left + right) / 2.0F, y + 120, right - left);
        } else if (this.phone.locked()) {
            this.middle(pen, YourPhoneTexts.LOCKED.text(), (left + right) / 2.0F, y + 120, right - left);
        } else {
            switch (this.tab) {
                case MESSAGES -> this.messages(pen, left, right, y + LIST_Y, foot - 6);
                case PICTURES -> this.pictures(pen, left, right, y + LIST_Y, foot - 6);
                case FILES -> this.files(pen, shown, left, right, y + LIST_Y, foot - 6);
                case APPS -> this.apps(pen, left, right, y + LIST_Y, foot - 6);
            }
        }
        // Where files are let go; a press on it opens Files to pick them from.
        pen.rect(left, foot, right - left, BOX_H, c.card());
        pen.hover(left, foot, right - left, BOX_H);
        final boolean noted = Util.getMillis() < this.noteUntil;
        pen.glyphMid(DroidixMarks.UP, left + 12.5F, foot + BOX_H / 2.0F, c.accent());
        pen.text(pen.cut(noted ? DroidixPen.say(this.note) : DroidixPen.say(YourPhoneTexts.DROP), right - left - 30,
                DroidixPen.SMALL), left + 23, foot + 10.6F, noted ? c.accent() : c.ink(), DroidixPen.SMALL);
        pen.hit("drop", left, foot, right - left, BOX_H, () -> ActiveDesktop.openProgramById("files"));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.onPhone = this.phone != null && this.phone.over(mouseX, mouseY);
        if (this.onPhone) {
            this.phone.press(mouseX, mouseY, button);
            return;
        }
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final DroidixPen.Hit hit = this.hits.get(i);
            if (hit.holds(mouseX, mouseY)) {
                hit.pressed().run();
                return;
            }
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.onPhone && this.phone != null) {
            this.phone.drag(mouseX, mouseY);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        if (this.onPhone && this.phone != null) {
            this.phone.release(mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.onPhone && this.phone != null) {
            this.phone.wheel(delta > 0);
        } else {
            this.scroll = Math.max(0, Math.min(this.most, this.scroll - (int) Math.signum(delta)));
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.onPhone && this.phone != null;
    }

    @Override
    public boolean charTyped(final char letter) {
        return this.takesTyping() && this.phone.typed(letter);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.takesTyping() && this.phone.key(key);
    }

    @Override
    public boolean takesDropped(final DiskFilesPayload.WireFile file, final double mouseX, final double mouseY) {
        if (this.phone == null || file.directory() || file.readOnly()) {
            return this.phone != null;
        }
        this.send(YourPhoneActPayload.Act.GIVE, file.path());
        return true;
    }

    /** Back at the computer: the phone was put down as its desktop was left, and is taken up again. */
    @Override
    public void onRestored() {
        this.link.attach(this, List::of);
        OPEN.add(this);
        this.ask();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("tab", () -> this.tab, this::show, YourPhoneTexts.Tab.values())
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        this.link.detach(this);
        if (this.phone != null) {
            this.phone.putDown();
            this.phone = null;
        }
        PacketDistributor.sendToServer(YourPhoneActPayload.of(this.host, Util.NIL_UUID,
                YourPhoneActPayload.Act.LEAVE));
    }

    /** Shows one of what it has of the phone. */
    void show(final YourPhoneTexts.Tab chosen) {
        this.tab = chosen;
        this.scroll = 0;
        this.most = 0;
    }

    /** The phone on its screen, or null. */
    @Nullable
    public MirroredPhone phone() {
        return this.phone;
    }

    /** The middle of what can be pressed beside the phone that goes by {@code id}, or null when it is not shown. */
    @Nullable
    public int[] point(final String id) {
        return DroidixPen.point(this.hits, id);
    }

    /* As often as each is due: the server is asked, the phone ticks, the Messenger's list is kept fresh. */
    private void beat() {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getGameTime();
        this.link.beat(this, List::of);
        if (now - this.askedAt >= ASK_EVERY_TICKS) {
            this.ask();
        }
        if (this.phone != null && !this.phone.here()) {
            this.phone.putDown();
            this.phone = null;
        }
        if (now != this.tickedAt) {
            this.tickedAt = now;
            if (this.phone != null) {
                this.phone.tick();
            }
        }
    }

    private void ask() {
        final Minecraft game = Minecraft.getInstance();
        this.askedAt = game.level == null ? 0L : game.level.getGameTime();
        this.send(YourPhoneActPayload.Act.ASK, "");
    }

    private void send(final YourPhoneActPayload.Act act, final String named) {
        PacketDistributor.sendToServer(new YourPhoneActPayload(this.host,
                this.phone == null ? Util.NIL_UUID : this.phone.device(), act, named));
    }

    private void told(final YourPhonePayload payload) {
        this.view = payload;
        if (!payload.note().isEmpty()) {
            this.note = payload.note();
            this.noteUntil = Util.getMillis() + NOTE_MS;
        }
        if (this.phone == null && !payload.phones().isEmpty()) {
            this.take(payload.phones().getFirst().device());
        }
    }

    /* The server hears it is used from here before anything is done on it. */
    private void take(final UUID device) {
        if (this.phone != null) {
            this.phone.putDown();
        }
        PacketDistributor.sendToServer(YourPhoneActPayload.of(this.host, device, YourPhoneActPayload.Act.ASK));
        this.phone = MirroredPhone.of(device);
        this.onPhone = false;
    }

    /* The phone shown, as the server last told of it. */
    @Nullable
    private YourPhonePayload.Phone shown() {
        if (this.view == null || this.view.phones().isEmpty()) {
            return null;
        }
        for (final YourPhonePayload.Phone one : this.view.phones()) {
            if (this.phone != null && one.device().equals(this.phone.device())) {
                return one;
            }
        }
        return this.view.phones().getFirst();
    }

    private void head(final DroidixPen pen, final YourPhonePayload.Phone shown, final int left, final int right,
                      final int y) {
        final DroidixInk.Colours c = pen.colours();
        final List<YourPhonePayload.Phone> all = this.view.phones();
        final float room = right - left - 60;
        final float end = pen.text(pen.cut(shown.name(), room - 12, DroidixPen.LARGE), left, y + 11, c.ink(),
                DroidixPen.LARGE);
        if (all.size() > 1) {
            // More than one carried: a press on the name goes to the next.
            pen.glyph(DroidixMarks.DOWN, left + end + 4, y + 15, c.dim());
            pen.hit("next_phone", left, y + 8, end + 12, 14, () ->
                    this.take(all.get((all.indexOf(shown) + 1) % all.size()).device()));
        }
        pen.text(pen.cut(DroidixPen.say(shown.on().isEmpty() ? YourPhoneTexts.OFF_WIFI.with(shown.battery())
                : YourPhoneTexts.ON_WIFI.with(shown.battery(), shown.on())), room, DroidixPen.SMALL), left, y + 25,
                c.dim(), DroidixPen.SMALL);
        final boolean rings = Util.getMillis() < this.ringsUntil;
        pen.button("find", DroidixPen.say(rings ? YourPhoneTexts.RINGING : YourPhoneTexts.FIND_IT), right - 52, y + 12,
                52, 18, rings, this::find);
    }

    private void find() {
        if (this.phone != null) {
            this.phone.ring();
            this.ringsUntil = Util.getMillis() + RINGS_MS;
        }
    }

    private void tabs(final DroidixPen pen, final int left, final int right, final int y) {
        final DroidixInk.Colours c = pen.colours();
        final YourPhoneTexts.Tab[] all = YourPhoneTexts.Tab.values();
        final float wide = (right - left) / (float) all.length;
        pen.rect(left, y + 12.33F, right - left, DroidixPen.THIN, c.line());
        for (int i = 0; i < all.length; i++) {
            final YourPhoneTexts.Tab one = all[i];
            final boolean chosen = one == this.tab;
            final float x = left + i * wide;
            pen.textMid(pen.cut(DroidixPen.say(one.word()), wide - 4, DroidixPen.SMALL), x + wide / 2, y,
                    chosen ? c.accent() : c.dim(), DroidixPen.SMALL);
            if (chosen) {
                pen.rect(x + 4, y + 11, wide - 8, DroidixPen.EDGE, c.accent());
            }
            pen.hit("tab." + one.serializedName(), x, y - 4, wide, 17, () -> this.show(one));
        }
    }

    /* Who wrote last, as the Messenger of this computer has them, and under them the pictures last taken. */
    private void messages(final DroidixPen pen, final int left, final int right, final int top, final int foot) {
        final DroidixInk.Colours c = pen.colours();
        final MessengerStatePayload state = this.link.state();
        int y = top;
        if (state.me().isEmpty()) {
            pen.link("messenger", DroidixPen.say(YourPhoneTexts.SIGN_IN), left + 2, y + 6, () ->
                    ActiveDesktop.openProgramById("messenger"));
            y += ROW_H;
        } else {
            final List<MessengerStatePayload.Talk> talks = state.talks().stream().filter(talk ->
                    talk.last().isPresent()).toList();
            if (talks.isEmpty()) {
                pen.text(DroidixPen.say(YourPhoneTexts.NO_TALKS), left + 2, y + 6, c.dim(), DroidixPen.SMALL);
                y += ROW_H;
            }
            final int rows = Math.max(1, (foot - top - (PICTURE_H + 16)) / (ROW_H + ROW_GAP));
            this.most = Math.max(0, talks.size() - rows);
            for (int i = this.scroll; i < Math.min(talks.size(), this.scroll + rows); i++) {
                this.talk(pen, state, talks.get(i), left, right, y);
                y += ROW_H + ROW_GAP;
            }
        }
        final PortableGalleryPayload gallery = PortableApps.gallery(this.phone.device());
        if (gallery == null || gallery.pictures().isEmpty() || y + 11 + PICTURE_H > foot + 4) {
            return;
        }
        pen.text(DroidixPen.say(YourPhoneTexts.NEW_PICTURES), left, y + 4, c.dim(), DroidixPen.SMALL);
        final List<PortableGalleryPayload.Picture> all = gallery.pictures();
        final int fits = (right - left + PICTURE_GAP) / (PICTURE_W + PICTURE_GAP);
        for (int i = 0; i < Math.min(fits, all.size()); i++) {
            this.picture(pen, all.get(all.size() - 1 - i), left + i * (PICTURE_W + PICTURE_GAP), y + 15);
        }
    }

    private void talk(final DroidixPen pen, final MessengerStatePayload state, final MessengerStatePayload.Talk talk,
                      final int left, final int right, final int y) {
        final DroidixInk.Colours c = pen.colours();
        pen.rect(left, y, right - left, ROW_H, c.card());
        final MessengerStatePayload.Person other = MessengerWords.otherOf(state, talk.room());
        if (other != null) {
            MessengerPictures.face(pen.graphics(), this.link, other.picture(), left + 5, y + 4, FACE);
        } else {
            pen.rect(left + 5, y + 4, FACE, FACE, c.high());
            pen.glyphMid(DroidixMarks.PEOPLE, left + 13, y + 12, c.dim());
        }
        final String when = MessengerWords.when(talk.last().orElseThrow().at(), state.service().clock());
        final float whenW = pen.wide(when, DroidixPen.TINY);
        pen.text(when, right - 6 - whenW, y + 5, c.dim(), DroidixPen.TINY);
        pen.text(pen.cut(this.link.nameOf(talk.room()), right - left - 44 - whenW, DroidixPen.SMALL), left + 28, y + 4,
                c.ink(), DroidixPen.SMALL);
        pen.text(pen.cut(MessengerWords.last(state, talk), right - left - 34, DroidixPen.SMALL), left + 28, y + 13,
                talk.unread() > 0 ? c.ink() : c.dim(), DroidixPen.SMALL);
        pen.hit("talk." + talk.room(), left, y, right - left, ROW_H, () ->
                ActiveDesktop.openFromNotice(MessengerTalkApp.keyOf(talk.room())));
    }

    /* One of the phone's pictures; under the pointer, the way to keep it on this computer. */
    private void picture(final DroidixPen pen, final PortableGalleryPayload.Picture one, final int x, final int y) {
        final DroidixInk.Colours c = pen.colours();
        final ResourceLocation texture = GalleryTextures.of(this.phone.device(), one.number());
        pen.rect(x, y, PICTURE_W, PICTURE_H, c.card());
        if (texture != null) {
            // Its small copy is four by three: its middle fills the wider place.
            final int rows = GalleryTextures.WIDTH * PICTURE_H / PICTURE_W;
            pen.graphics().blit(texture, x, y, PICTURE_W, PICTURE_H, 0.0F, (GalleryTextures.HEIGHT - rows) / 2.0F,
                    GalleryTextures.WIDTH, rows, GalleryTextures.WIDTH, GalleryTextures.HEIGHT);
        }
        final boolean over = pen.over(x, y, PICTURE_W, PICTURE_H);
        if (one.take().video() && !over) {
            pen.rect(x + PICTURE_W / 2.0F - 7, y + PICTURE_H / 2.0F - 7, 14, 14, c.solid());
            pen.glyphMid(DroidixMarks.PLAY, x + PICTURE_W / 2.0F, y + PICTURE_H / 2.0F, c.ink());
        }
        if (over) {
            pen.rect(x, y + PICTURE_H - 14, PICTURE_W, 14, c.solid());
            pen.textMid(pen.cut(DroidixPen.say(YourPhoneTexts.KEEP), PICTURE_W - 4, DroidixPen.SMALL),
                    x + PICTURE_W / 2.0F, y + PICTURE_H - 10, c.accent(), DroidixPen.SMALL);
        }
        pen.hit("picture." + one.number(), x, y, PICTURE_W, PICTURE_H, () ->
                this.send(YourPhoneActPayload.Act.KEEP, String.valueOf(one.number())));
    }

    private void pictures(final DroidixPen pen, final int left, final int right, final int top, final int foot) {
        final PortableGalleryPayload gallery = PortableApps.gallery(this.phone.device());
        if (gallery == null || gallery.pictures().isEmpty()) {
            pen.text(DroidixPen.say(YourPhoneTexts.NO_PICTURES), left + 2, top + 6, pen.colours().dim(),
                    DroidixPen.SMALL);
            return;
        }
        final List<PortableGalleryPayload.Picture> all = gallery.pictures();
        final int across = Math.max(1, (right - left + PICTURE_GAP) / (PICTURE_W + PICTURE_GAP));
        final int down = Math.max(1, (foot - top + PICTURE_GAP) / (PICTURE_H + PICTURE_GAP));
        this.most = Math.max(0, (all.size() + across - 1) / across - down);
        this.scroll = Math.min(this.scroll, this.most);
        for (int i = this.scroll * across; i < Math.min(all.size(), (this.scroll + down) * across); i++) {
            // The newest first.
            this.picture(pen, all.get(all.size() - 1 - i), left + i % across * (PICTURE_W + PICTURE_GAP),
                    top + (i / across - this.scroll) * (PICTURE_H + PICTURE_GAP));
        }
    }

    private void files(final DroidixPen pen, final YourPhonePayload.Phone shown, final int left, final int right,
                       final int top, final int foot) {
        final DroidixInk.Colours c = pen.colours();
        final List<String> all = shown.files();
        if (all.isEmpty()) {
            pen.text(DroidixPen.say(YourPhoneTexts.NO_FILES), left + 2, top + 6, c.dim(), DroidixPen.SMALL);
            return;
        }
        final int step = 18;
        final int down = Math.max(1, (foot - top) / step);
        this.most = Math.max(0, all.size() - down);
        this.scroll = Math.min(this.scroll, this.most);
        for (int i = this.scroll; i < Math.min(all.size(), this.scroll + down); i++) {
            final int y = top + (i - this.scroll) * step;
            final boolean app = FileType.ofPath(all.get(i)) == FileType.APK;
            pen.rect(left, y, right - left, step - 2, c.card());
            pen.picture(app ? "phone" : "music", left + 4, y + 2, 12);
            final String kind = DroidixPen.say(app ? YourPhoneTexts.PACKAGE : YourPhoneTexts.SONG);
            pen.textTo(kind, right - 6, y + 5, c.dim(), DroidixPen.SMALL);
            pen.text(pen.cut(all.get(i), right - left - 34 - pen.wide(kind, DroidixPen.SMALL), DroidixPen.SMALL),
                    left + 22, y + 5, c.ink(), DroidixPen.SMALL);
        }
    }

    /* The phone's apps: those this computer has too open here, the others on the phone's own screen. */
    private void apps(final DroidixPen pen, final int left, final int right, final int top, final int foot) {
        final DroidixInk.Colours c = pen.colours();
        final PortableViewPayload kept = PortableViews.of(this.phone.device());
        if (kept == null) {
            return;
        }
        final List<MobileApp> all = kept.installed().stream().filter(app -> app != MobileApp.PLAYER
                && app != MobileApp.WIFI && app != MobileApp.SETTINGS).toList();
        final float wide = (right - left) / (float) APP_COLUMNS;
        final int down = Math.max(1, (foot - top + 4) / APP_H);
        this.most = Math.max(0, (all.size() + APP_COLUMNS - 1) / APP_COLUMNS - down);
        this.scroll = Math.min(this.scroll, this.most);
        for (int i = this.scroll * APP_COLUMNS; i < Math.min(all.size(), (this.scroll + down) * APP_COLUMNS); i++) {
            final MobileApp app = all.get(i);
            final float x = left + i % APP_COLUMNS * wide;
            final float y = top + (i / APP_COLUMNS - this.scroll) * APP_H;
            final float iconX = x + (wide - DroidixPen.LARGE_ICON) / 2;
            if (pen.over(x, y, wide, APP_H - 2)) {
                pen.rect(x, y, wide, APP_H - 2, c.high());
            }
            final String here = HERE.get(app);
            final String picture = PICTURES.get(app);
            if (picture != null) {
                pen.picture(picture, iconX, y + 2, DroidixPen.LARGE_ICON);
            } else {
                pen.icon(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, here != null ? here
                        : PROGRAMS.getOrDefault(app, "files")), iconX, y + 2, DroidixPen.LARGE_ICON);
            }
            pen.textMid(pen.cut(DroidixPen.say(app.word(MobileFamily.DROIDIX)), wide - 2, DroidixPen.TINY),
                    x + wide / 2, y + 26, c.ink(), DroidixPen.TINY);
            if (here == null) {
                pen.textMid(pen.cut(DroidixPen.say(YourPhoneTexts.ON_THE_PHONE), wide - 2, DroidixPen.TINY),
                        x + wide / 2, y + 33, c.dim(), DroidixPen.TINY);
            }
            pen.hit("app." + app.serializedName(), x, y, wide, APP_H - 2, () -> this.open(app, here));
        }
    }

    private void open(final MobileApp app, @Nullable final String here) {
        if (here != null) {
            ActiveDesktop.openProgramById(here);
        } else if (this.phone != null) {
            this.phone.open(app);
        }
    }

    private void middle(final DroidixPen pen, final Text words, final float cx, final float y, final int room) {
        float at = y;
        for (final String line : TextTable.wrap(DroidixPen.say(words), (int) (room / DroidixPen.SMALL),
                pen.font()::width)) {
            pen.textMid(line, cx, at, pen.colours().dim(), DroidixPen.SMALL);
            at += 10;
        }
    }
}
