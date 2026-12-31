/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Making an account of the Messenger, a page at a time: a name, a picture, a password and whom to ask to be friends;
 * and the one page the same things are changed on later.
 */
final class MessengerAccountApp extends AbstractMessengerWindow implements CodeFileReplies.IReader {

    private final TextField name;
    private final TextField address;
    private final TextField password;
    private final TextField again;
    private final TextField friend;
    private final boolean making;
    private final FileDialog pictures;
    private final List<String> friends = new ArrayList<>();
    private Step step;
    /* What they are known by: a player's face, an item, or a drawing's own text, which is shown from here. */
    private String picture;
    private String drawn = "";
    private boolean filled;
    /* Whether the address follows the name, until it is typed by hand. */
    private boolean follows = true;
    private Text refused = Text.EMPTY;

    private static final int SIDE_W = 98;
    private static final int FOOT_H = 26;
    private static final int CELL = 22;
    private static final int PITCH = 25;
    /* The items somebody may be known by, each one a player knows at a glance. */
    private static final List<String> ITEMS = List.of("diamond", "golden_apple", "ender_pearl", "emerald",
            "nether_star", "blaze_powder", "cake", "compass", "music_disc_cat", "heart_of_the_sea", "amethyst_shard");

    /** The pages of making an account, as its side names them. */
    private enum Step {

        NAME(MessengerTexts.STEP_NAME, MessengerTexts.NAME_TITLE, MessengerTexts.NAME_ABOUT),
        PICTURE(MessengerTexts.STEP_PICTURE, MessengerTexts.PICTURE_TITLE, MessengerTexts.PICTURE_ABOUT),
        PASSWORD(MessengerTexts.STEP_PASSWORD, MessengerTexts.PASSWORD_TITLE, MessengerTexts.PASSWORD_ABOUT),
        FRIENDS(MessengerTexts.STEP_FRIENDS, MessengerTexts.FRIENDS_TITLE, MessengerTexts.FRIENDS_ABOUT);

        private final TextKey side;
        private final TextKey title;
        private final TextKey about;

        Step(final TextKey side, final TextKey title, final TextKey about) {
            this.side = side;
            this.title = title;
            this.about = about;
        }

        /** The page {@code by} from this one, held at the first and the last. */
        Step to(final int by) {
            final List<Step> all = List.of(values());
            return all.get(Math.max(0, Math.min(all.size() - 1, all.indexOf(this) + by)));
        }
    }

    private MessengerAccountApp(final MessengerLink link, final boolean making) {
        super(link);
        this.making = making;
        this.step = making ? Step.NAME : Step.PICTURE;
        this.name = this.field(MessengerBook.MOST_NAME).setOnEdit(this::named).setOnEnter(typed -> this.next());
        this.address = this.field(MessengerAddress.MOST).setOnEdit(() -> this.follows = false)
                .setOnEnter(typed -> this.next());
        this.password = this.field(MessengerAddress.MOST_PASSWORD).setMasked(() -> true)
                .setOnEnter(typed -> this.next());
        this.again = this.field(MessengerAddress.MOST_PASSWORD).setMasked(() -> true)
                .setOnEnter(typed -> this.next());
        this.friend = this.field(MessengerAddress.MOST * 2).setOnEnter(this::addFriend);
        this.pictures = new FileDialog(link.host(), this);
        this.picture = MessengerBook.SKIN + Minecraft.getInstance().getUser().getName();
    }

    static MessengerAccountApp making(final MessengerLink link) {
        return new MessengerAccountApp(link, true);
    }

    static MessengerAccountApp changing(final MessengerLink link) {
        return new MessengerAccountApp(link, false);
    }

    @Override
    public String title() {
        return PagePen.say(this.making ? MessengerTexts.MAKE_ACCOUNT : MessengerTexts.ACCOUNT_TITLE);
    }

    @Override
    public int defaultWidth() {
        return this.making ? 336 : 240;
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(this.making ? 220 : 232);
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        final MessengerStatePayload.Me me = this.link.me();
        if (this.making == (me != null)) {
            // The account is made, and its owner in; or whoever was changing theirs went out.
            ActiveDesktop.closeDialog(this);
            return;
        }
        if (!this.filled) {
            this.filled = true;
            this.name.set(me == null ? Minecraft.getInstance().getUser().getName() : me.name());
            this.picture = me == null ? this.picture : me.picture();
            this.named();
        }
        if (this.making) {
            this.wizard(pen, x, y, w, h);
        } else {
            this.account(pen, me, x, y, w, h);
        }
    }

    private void wizard(final PagePen pen, final int x, final int y, final int w, final int h) {
        final boolean blue = MessengerLook.of(pen.skin()) == MessengerLook.Style.BUDDY;
        final MessengerList.Buddy c = MessengerList.buddy(pen.skin());
        final int foot = y + h - FOOT_H;
        final int accent = blue ? c.link() : pen.accent();
        pen.graphics().fillGradient(x, y, x + SIDE_W, foot, accent, PagePen.mix(accent, pen.page(), 0.45));
        final int light = MessengerLook.colours().light();
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x + 33, y + 16, 0);
        pen.graphics().pose().scale(2.0F, 2.0F, 1.0F);
        ProgramIcons.draw(pen.graphics(), 0, 0, 16, 16, MessengerApp.ID, pen.skin().iconSet());
        pen.graphics().pose().popPose();
        int at = y + 66;
        for (final Step each : Step.values()) {
            final boolean now = each == this.step;
            final boolean done = each.compareTo(this.step) < 0;
            if (done) {
                pen.glyph(MessengerLook.TICK, x + 9, at + 1, light);
            } else {
                pen.fill(x + 10, at + 1, 6, 6, now ? light : PagePen.mix(accent, light, 0.45));
            }
            final String said = PagePen.say(each.side);
            if (now) {
                pen.strong(said, x + 21, at, light);
            } else {
                pen.small(said, x + 21, at, done ? light : PagePen.mix(accent, light, 0.7));
            }
            at += 16;
        }
        final int cx = x + SIDE_W + 10;
        final int cw = w - SIDE_W - 20;
        pen.title(PagePen.say(this.step.title), cx, y + 9, blue ? c.ink() : pen.ink());
        final int under = pen.wrap(PagePen.say(this.step.about), cx, y + 21, cw, pen.dim()) + 6;
        this.fields(this.step);
        switch (this.step) {
            case NAME -> this.namePage(pen, cx, under, cw);
            case PICTURE -> this.picturePage(pen, cx, under, cw);
            case PASSWORD -> this.passwordPage(pen, cx, under, cw);
            default -> this.friendsPage(pen, cx, under, cw, foot);
        }
        final Text note = this.refused.isEmpty() ? this.link.note() : this.refused;
        pen.small(pen.cut(PagePen.say(note), cw), cx, foot - 12, MessengerLook.colours().bad());
        pen.fill(x, foot, w, 1, pen.line());
        pen.fill(x, foot + 1, w, FOOT_H - 1, pen.soft());
        final boolean last = this.step == Step.FRIENDS;
        final int each = 50;
        if (this.step == Step.NAME) {
            pen.buttonOff(x + w - 172, foot + 7, each, PagePen.say(MessengerTexts.BACK));
        } else {
            pen.button("back", x + w - 172, foot + 7, each, PagePen.say(MessengerTexts.BACK), false, this::back);
        }
        pen.button("next", x + w - 120, foot + 7, each, PagePen.say(last ? MessengerTexts.FINISH : MessengerTexts.NEXT),
                true, this::next);
        pen.button("cancel", x + w - 60, foot + 7, each, PagePen.say(MessengerTexts.CANCEL), false,
                () -> ActiveDesktop.closeDialog(this));
    }

    /* Everything about oneself on one page: the picture, the name, and a new password. */
    private void account(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y, final int w,
                         final int h) {
        this.fields(null);
        final int cx = x + 12;
        pen.title(pen.cut(me.name(), w - 24), cx, y + 8, pen.ink());
        pen.small(MessengerAddress.at(me.address(), this.link.state().service().domain()), cx, y + 19, pen.dim());
        this.pictureBox(pen, cx, y + 32, w - 24);
        int at = y + 118;
        pen.small(PagePen.say(MessengerTexts.SHOWN_AS), cx, at + 3, pen.ink());
        place(this.name, true, cx + 74, at, w - 98);
        at += 18;
        pen.small(PagePen.say(MessengerTexts.NEW_PASSWORD), cx, at + 3, pen.ink());
        place(this.password, true, cx + 74, at, w - 98);
        at += 18;
        pen.small(PagePen.say(MessengerTexts.ONCE_MORE), cx, at + 3, pen.ink());
        place(this.again, true, cx + 74, at, w - 98);
        at += 17;
        pen.wrap(PagePen.say(this.refused.isEmpty() ? MessengerTexts.KEEP_PASSWORD.text() : this.refused), cx, at,
                w - 24, this.refused.isEmpty() ? pen.dim() : MessengerLook.colours().bad());
        final int foot = y + h - 19;
        pen.button("cancel", x + w - 110, foot, 46, PagePen.say(MessengerTexts.CANCEL), false,
                () -> ActiveDesktop.closeDialog(this));
        pen.button("save", x + w - 60, foot, 48, PagePen.say(MessengerTexts.SAVE), true, this::save);
    }

    private void namePage(final PagePen pen, final int x, final int y, final int w) {
        pen.small(PagePen.say(MessengerTexts.SHOWN_AS), x, y + 7, pen.ink());
        place(this.name, true, x + 50, y + 4, 104);
        this.addressRow(pen, x, y + 24, w);
    }

    private void addressRow(final PagePen pen, final int x, final int y, final int w) {
        pen.small(PagePen.say(MessengerTexts.ADDRESS), x, y + 3, pen.ink());
        place(this.address, true, x + 50, y, 84);
        pen.small(pen.cut(PagePen.say(MessengerTexts.AT_DOMAIN.with(this.link.state().service().domain())), w - 140),
                x + 138, y + 3, pen.dim());
    }

    private void picturePage(final PagePen pen, final int x, final int y, final int w) {
        this.pictureBox(pen, x, y, w);
        pen.small(PagePen.say(MessengerTexts.SHOWN_AS), x, y + 87, pen.ink());
        place(this.name, true, x + 50, y + 84, 104);
        this.addressRow(pen, x, y + 100, w);
    }

    /* A player's own face, the items, and the way to a picture file. */
    private void pictureBox(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, 80, pen.page());
        pen.outline(x, y, w, 80, pen.line());
        final String skin = MessengerBook.SKIN + Minecraft.getInstance().getUser().getName();
        final boolean own = this.picture.equals(skin);
        if (own) {
            pen.fill(x + 5, y + 5, 38, 38, pen.accent());
        }
        MessengerPaint.face(pen, this.link, skin, x + 8, y + 8, 32);
        pen.spot("picture.skin", x + 5, y + 5, 38, 50, () -> this.pick(skin));
        pen.smallMid(pen.cut(PagePen.say(MessengerTexts.YOUR_SKIN), 48), x + 24, y + 46, pen.ink());
        final int across = Math.max(1, (w - 58) / PITCH);
        int i = 0;
        for (final String item : ITEMS) {
            if (i >= across * 2) {
                break;
            }
            final String known = MessengerBook.ITEM + "minecraft:" + item;
            final int px = x + 54 + i % across * PITCH;
            final int py = y + 6 + i / across * PITCH;
            final boolean on = this.picture.equals(known);
            pen.fill(px, py, CELL, CELL, on ? pen.skin().listSelect() : pen.soft());
            pen.outline(px, py, CELL, CELL, on ? pen.accent() : pen.line());
            MessengerPaint.face(pen, this.link, known, px + 3, py + 3, 16);
            pen.spot("picture." + item, px, py, CELL, CELL, () -> this.pick(known));
            i++;
        }
        if (!this.drawn.isEmpty()) {
            final MessengerPictures.Drawn shown = MessengerPictures.own(this.drawn);
            pen.fill(x + 9, y + 56, 20, 20, pen.accent());
            MessengerPictures.draw(pen.graphics(), shown, x + 11, y + 58, 16, 16);
        }
        final String from = PagePen.say(MessengerTexts.FROM_PICTURES);
        pen.small(from, x + 54, y + 58, pen.accent());
        pen.spot("picture.file", x + 52, y + 56, pen.smallW(from) + 4, 11, this::choosePicture);
        pen.small(pen.cut(PagePen.say(MessengerTexts.FROM_PICTURES_ABOUT), w - 60), x + 54, y + 68, pen.dim());
    }

    private void passwordPage(final PagePen pen, final int x, final int y, final int w) {
        pen.small(PagePen.say(MessengerTexts.PASSWORD), x, y + 7, pen.ink());
        place(this.password, true, x + 58, y + 4, Math.min(130, w - 58));
        pen.small(PagePen.say(MessengerTexts.ONCE_MORE), x, y + 27, pen.ink());
        place(this.again, true, x + 58, y + 24, Math.min(130, w - 58));
    }

    private void friendsPage(final PagePen pen, final int x, final int y, final int w, final int foot) {
        place(this.friend, true, x, y + 2, w);
        int at = y + 20;
        for (final String each : List.copyOf(this.friends)) {
            if (at + 12 > foot - 14) {
                break;
            }
            pen.small(pen.cut(each, w - 60), x + 2, at + 2, pen.ink());
            final String remove = PagePen.say(MessengerTexts.REMOVE);
            pen.smallTo(remove, x + w - 2, at + 2, MessengerLook.colours().bad());
            pen.spot("friend." + each, x + w - 4 - pen.smallW(remove), at, pen.smallW(remove) + 6, 12,
                    () -> this.friends.remove(each));
            pen.fill(x, at + 12, w, 1, pen.line());
            at += 14;
        }
    }

    /* Only the fields of the page shown are on it. */
    private void fields(@Nullable final Step on) {
        this.name.setVisible(on == null || on == Step.NAME || on == Step.PICTURE);
        this.address.setVisible(on == Step.NAME || on == Step.PICTURE);
        this.password.setVisible(on == null || on == Step.PASSWORD);
        this.again.setVisible(on == null || on == Step.PASSWORD);
        this.friend.setVisible(on == Step.FRIENDS);
    }

    private void named() {
        if (this.follows) {
            this.address.set(MessengerAddress.of(this.name.edit()));
        }
    }

    private void addFriend(final String typed) {
        final String who = typed.strip();
        if (!who.isEmpty() && !this.friends.contains(who)) {
            this.friends.add(who);
        }
        this.friend.set("");
    }

    private void back() {
        this.refused = Text.EMPTY;
        this.link.clearNote();
        this.step = this.step.to(-1);
    }

    private void next() {
        this.refused = Text.EMPTY;
        if (!this.making) {
            this.save();
            return;
        }
        if (this.step == Step.PASSWORD && !this.password.edit().equals(this.again.edit())) {
            this.refused = MessengerTexts.NOT_THE_SAME.text();
            return;
        }
        if (this.step != Step.FRIENDS) {
            this.step = this.step.to(1);
            return;
        }
        this.addFriend(this.friend.edit());
        final List<String> words = new ArrayList<>(List.of(this.address.edit().strip(), this.name.edit(),
                this.drawn.isEmpty() ? this.picture : this.drawn,
                MessengerAddress.lock(this.address.edit(), this.password.edit()), "free"));
        words.addAll(this.friends);
        this.link.send(MessengerAct.MAKE, "", words);
    }

    private void save() {
        final MessengerStatePayload.Me me = this.link.me();
        if (!this.password.edit().equals(this.again.edit())) {
            this.refused = MessengerTexts.NOT_THE_SAME.text();
            return;
        }
        if (me != null) {
            this.link.send(MessengerAct.SHOW, "", this.name.edit(), this.drawn.isEmpty() ? this.picture : this.drawn);
            if (!this.password.edit().isEmpty()) {
                this.link.send(MessengerAct.LOCK, "", MessengerAddress.lock(me.address(), this.password.edit()));
            }
        }
        ActiveDesktop.closeDialog(this);
    }

    private void pick(final String known) {
        this.picture = known;
        this.drawn = "";
    }

    private void choosePicture() {
        this.pictures.openFile(MessengerTexts.PICTURE_TITLE.text(), "", List.of(FileDialog.Filter.of(
                MessengerTexts.PICTURES, FileType.PIX.extension(), FileType.PNG.extension())), path -> {
            CodeFileReplies.expectContent(this, path);
            PacketDistributor.sendToServer(new RequestFileContentPayload(this.link.host(), path));
        });
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        if (ColourPicture.is(content)) {
            this.draws(PixImage.decode(content));
        } else {
            PhotoToPaint.open(content, this::draws);
        }
    }

    /* The middle of a picture, brought down to the few dots somebody is known by. */
    private void draws(@Nullable final PixImage whole) {
        if (whole == null) {
            return;
        }
        final int side = Math.min(whole.width(), whole.height());
        final int left = (whole.width() - side) / 2;
        final int top = (whole.height() - side) / 2;
        final PixImage small = new PixImage(MessengerPictures.SIDE, MessengerPictures.SIDE);
        for (int y = 0; y < MessengerPictures.SIDE; y++) {
            for (int x = 0; x < MessengerPictures.SIDE; x++) {
                small.set(x, y, whole.get(left + x * side / MessengerPictures.SIDE, top + y * side
                        / MessengerPictures.SIDE));
            }
        }
        this.drawn = small.encode();
        this.picture = "";
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.one("step", () -> this.step, told -> this.step = told, Step.values())
                .on("filled", () -> this.filled, told -> this.filled = told)
                .on("follows", () -> this.follows, told -> this.follows = told)
                .text("picture", () -> this.picture, told -> this.picture = told)
                .text("drawn", () -> this.drawn, told -> this.drawn = told);
    }

    @Override
    public void onClosed() {
        CodeFileReplies.forget(this);
    }

    /** Where the fields are, for a test to press. */
    int[] namePoint() {
        return this.name.center();
    }

    int[] passwordPoint() {
        return this.password.center();
    }

    int[] againPoint() {
        return this.again.center();
    }
}
