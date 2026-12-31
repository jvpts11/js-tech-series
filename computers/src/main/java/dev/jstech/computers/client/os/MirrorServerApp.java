/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.MirrorServerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorConsoleTexts;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.SourcesLists;
import dev.jstech.computers.operation.payload.network.MirrorPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Mirror Server program (computers/docs/design/internet.md): the repositories this computer's mirror holds, each
 * with a bar of how complete it is and where it came from; a repository opened shows what it still lacks, searchable
 * and by section, with where each missing package can be had, and Sync the N takes the ones another mirror holds. The
 * mirror fills by Upload from media (the disc in this computer's drive, or what a computer installed), by Sync from
 * another mirror on the network or the federation, and by Sync now from the one chosen last.
 */
@TextHolder
@PaletteHolder
public final class MirrorServerApp implements IDesktopApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final TextField search = new TextField(48);
    private final Button section;
    private final Button syncMissing;
    private final Button[] buttons;
    private final Popup upload;
    private final Button into;
    private final Button fromDrive;
    private final Button fromComputer;
    private final Button uploadGo;
    private final Button uploadCancel;
    private final Popup syncFrom;
    private final TextField address = new TextField(96);
    private final Button syncGo;
    private final Button syncCancel;
    private final Button syncNow;
    private final Popup restore;
    private final Button restoreGo;
    private final Button restoreCancel;
    private final Button stop;
    private final Popup newRepository;
    private final TextField repoName = new TextField(24);
    private final TextField publishers = new TextField(96);
    private final Button syncable;
    private final Button createGo;
    private final Button createCancel;
    private boolean othersMaySync = true;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private MirrorPayload.View view;
    @Nullable
    private MirrorPayload.Missing missing;
    @Nullable
    private MirrorPayload.Offers offers;
    private String open = "";
    private int scroll;
    private int missingScroll;
    private int sectionAt;
    private int intoAt;
    private boolean drive = true;
    private int computerAt;
    private long askedAt;
    private int left;
    private int top;
    /** How tall the content is, which the table and the foot follow: less than it asked for on a small desktop. */
    private int tall = MirrorServerLayout.HEIGHT;

    static final TextKey SERVING = TextKey.of("jsc.mirror_server.serving",
            "  -  serving %s repositories  -  on the server %s, %s");
    static final TextKey SERVING_ONE = TextKey.of("jsc.mirror_server.serving_one",
            "  -  serving one repository  -  on the server %s, %s");
    static final TextKey NOT_SERVING = TextKey.of("jsc.mirror_server.not_serving",
            "The Mirror Server is not running on this computer.");
    static final TextKey REPOSITORIES = TextKey.of("jsc.mirror_server.repositories", "Repositories");
    static final TextKey EMPTY = TextKey.of("jsc.mirror_server.empty",
            "This mirror holds nothing yet: upload from media, or sync from another mirror.");
    static final TextKey REPOSITORY = TextKey.of("jsc.mirror_server.repository", "REPOSITORY");
    static final TextKey KIND = TextKey.of("jsc.mirror_server.kind", "KIND");
    static final TextKey COMPLETE = TextKey.of("jsc.mirror_server.complete", "COMPLETE");
    static final TextKey FROM = TextKey.of("jsc.mirror_server.from", "FROM");
    static final TextKey PERCENT = TextKey.of("jsc.mirror_server.percent", "%s%%");
    static final TextKey OWN_PROGRAMS = TextKey.of("jsc.mirror_server.own_programs", "own programs");
    static final TextKey MISSING_OF = TextKey.of("jsc.mirror_server.missing_of", "%s of %s missing:");
    static final TextKey ALSO_ON = TextKey.of("jsc.mirror_server.also_on", "%s also on %s, %s only on media");
    static final TextKey ONLY_MEDIA = TextKey.of("jsc.mirror_server.only_media", "all only on media");
    static final TextKey NOTHING_MISSING = TextKey.of("jsc.mirror_server.nothing_missing",
            "Complete: nothing missing.");
    static final TextKey SEARCH = TextKey.of("jsc.mirror_server.search", "Search the missing");
    static final TextKey ALL_SECTIONS = TextKey.of("jsc.mirror_server.all_sections", "All sections");
    static final TextKey SYNC_THE = TextKey.of("jsc.mirror_server.sync_the", "Sync the %s");
    static final TextKey PACKAGE = TextKey.of("jsc.mirror_server.package", "PACKAGE");
    static final TextKey VERSION = TextKey.of("jsc.mirror_server.version", "VERSION");
    static final TextKey SECTION = TextKey.of("jsc.mirror_server.section", "SECTION");
    static final TextKey SIZE = TextKey.of("jsc.mirror_server.size", "SIZE");
    static final TextKey WHERE = TextKey.of("jsc.mirror_server.where", "WHERE TO GET IT");
    static final TextKey MEDIA_ONLY = TextKey.of("jsc.mirror_server.media_only", "%s media only");
    static final TextKey MB = TextKey.of("jsc.mirror_server.mb", "%s MB");
    static final TextKey ADDRESS = TextKey.of("jsc.mirror_server.address", "Address");
    static final TextKey LAST_CHANGE = TextKey.of("jsc.mirror_server.last_change", "Last change");
    static final TextKey NO_CHANGE = TextKey.of("jsc.mirror_server.no_change", "none yet");
    static final TextKey CHANGE = TextKey.of("jsc.mirror_server.change", "Day %s %s, %s %s from %s");
    static final TextKey FILLING = TextKey.of("jsc.mirror_server.filling", "%s: %s of %s, %s");
    static final TextKey STOPPED = TextKey.of("jsc.mirror_server.stopped",
            "%s: stopped at %s of %s, its disk took no more; make room and start again");
    static final TextKey UPLOAD = TextKey.of("jsc.mirror_server.upload", "Upload from media...");
    static final TextKey SYNC_FROM = TextKey.of("jsc.mirror_server.sync_from", "Sync from...");
    static final TextKey SYNC_NOW = TextKey.of("jsc.mirror_server.sync_now", "Sync now");
    static final TextKey STOP = TextKey.of("jsc.mirror_server.stop", "Stop");
    static final TextKey UPLOAD_TITLE = TextKey.of("jsc.mirror_server.upload_title", "Upload from media");
    static final TextKey INTO = TextKey.of("jsc.mirror_server.into", "Into: %s");
    static final TextKey THE_MEDIUM = TextKey.of("jsc.mirror_server.the_medium", "The medium in this server's drive");
    static final TextKey A_COMPUTER = TextKey.of("jsc.mirror_server.a_computer",
            "What a computer installed from media");
    static final TextKey NO_MEDIUM = TextKey.of("jsc.mirror_server.no_medium",
            "no medium here carries any of this repository");
    static final TextKey NO_COMPUTER = TextKey.of("jsc.mirror_server.no_computer",
            "no computer here installed any of it");
    static final TextKey NEW = TextKey.of("jsc.mirror_server.new", "New to this mirror: %s (%s MB)");
    static final TextKey AFTER = TextKey.of("jsc.mirror_server.after", "After: %s%% complete, %s still missing");
    static final TextKey UPLOAD_NOTE = TextKey.of("jsc.mirror_server.upload_note",
            "A mirror fills with every disc a player finds and every package a computer installs from one, until it is"
                    + " complete. The rest can sync from another mirror that has it.");
    static final TextKey CHOSEN = TextKey.of("jsc.mirror_server.chosen", "(o) %s");
    static final TextKey NOT_CHOSEN = TextKey.of("jsc.mirror_server.not_chosen", "( ) %s");
    static final TextKey UPLOAD_GO = TextKey.of("jsc.mirror_server.upload_go", "Upload");
    static final TextKey CANCEL = TextKey.of("jsc.mirror_server.cancel", "Cancel");
    static final TextKey SYNC_TITLE = TextKey.of("jsc.mirror_server.sync_title", "Sync from another mirror");
    static final TextKey SYNC_HINT = TextKey.of("jsc.mirror_server.sync_hint", "mirror.lighthouse.fed");
    static final TextKey SYNC_GO = TextKey.of("jsc.mirror_server.sync_go", "Sync");
    static final TextKey NEW_REPO = TextKey.of("jsc.mirror_server.new_repo", "New repository...");
    static final TextKey NEW_REPO_TITLE = TextKey.of("jsc.mirror_server.new_repo_title", "New repository");
    static final TextKey REPO_NAME = TextKey.of("jsc.mirror_server.repo_name", "Name");
    static final TextKey REPO_HOLDS = TextKey.of("jsc.mirror_server.repo_holds", "Holds");
    static final TextKey REPO_HOLDS_VALUE = TextKey.of("jsc.mirror_server.repo_holds_value",
            "Programs players publish (Sigma#)");
    static final TextKey REPO_ADDRESS = TextKey.of("jsc.mirror_server.repo_address", "Address");
    static final TextKey REPO_WHO = TextKey.of("jsc.mirror_server.repo_who", "Who may publish");
    static final TextKey SYNCABLE = TextKey.of("jsc.mirror_server.syncable",
            "Others may sync it (other mirrors, and the federation)");
    static final TextKey ADDING = TextKey.of("jsc.mirror_server.adding", "Adding it as a source");
    static final TextKey FOR_DEBIAN = TextKey.of("jsc.mirror_server.for_debian", "Debian, Mint");
    static final TextKey FOR_ARCH = TextKey.of("jsc.mirror_server.for_arch", "Arch");
    static final TextKey FOR_FREEBSD = TextKey.of("jsc.mirror_server.for_freebsd", "FreeBSD");
    static final TextKey FOR_FRAMES = TextKey.of("jsc.mirror_server.for_frames", "Frames");
    static final TextKey PCKMGR_ADD = TextKey.of("jsc.mirror_server.pckmgr_add", "pckmgr source add %s %s");
    static final TextKey NEW_REPO_NOTE = TextKey.of("jsc.mirror_server.new_repo_note",
            "Virtual Studio publishes into it (Build, Publish); a player who adds the source gets the programs and"
                    + " their updates from the package manager.");
    static final TextKey CREATE = TextKey.of("jsc.mirror_server.create", "Create");
    static final TextKey RESTORE = TextKey.of("jsc.mirror_server.restore", "Restore from tape...");
    static final TextKey RESTORE_TITLE = TextKey.of("jsc.mirror_server.restore_title", "Restore from tape");
    static final TextKey RESTORE_GO = TextKey.of("jsc.mirror_server.restore_go", "Restore");
    static final TextKey TAPE_IN = TextKey.of("jsc.mirror_server.tape_in", "%s in the tape library, slot %s");
    static final TextKey TAPE_HOLDS = TextKey.of("jsc.mirror_server.tape_holds", "Complete mirror: %s, %s packages");
    static final TextKey NO_TAPE = TextKey.of("jsc.mirror_server.no_tape",
            "No tape of a complete mirror is in a tape library of this network.");
    static final TextKey TAPE_INTO = TextKey.of("jsc.mirror_server.tape_into", "Into: %s, now %s%%");
    static final TextKey TAPE_AFTER = TextKey.of("jsc.mirror_server.tape_after", "After: 100%%, nothing missing");
    static final TextKey TAPE_KEPT = TextKey.of("jsc.mirror_server.tape_kept",
            "Kept: the %s packages already here are not read again");
    static final TextKey TAPE_NOTE = TextKey.of("jsc.mirror_server.tape_note",
            "A datacenter kept its mirror on tape. Found in the world, the tape restores the whole repository at once:"
                    + " the hunt for the programs ends there.");
    static final TextKey KIND_PACKAGES = TextKey.of("jsc.mirror_server.kind.packages", "packages");
    static final TextKey KIND_UPDATES = TextKey.of("jsc.mirror_server.kind.updates", "updates");
    static final TextKey KIND_STORE = TextKey.of("jsc.mirror_server.kind.store", "store");
    static final TextKey KIND_BOOT = TextKey.of("jsc.mirror_server.kind.boot", "boot images");
    static final TextKey KIND_PLAYER = TextKey.of("jsc.mirror_server.kind.player", "player");
    static final TextKey HOW_UPLOADED = TextKey.of("jsc.mirror_server.how.uploaded", "uploaded");
    static final TextKey HOW_SYNCED = TextKey.of("jsc.mirror_server.how.synced", "synced");
    static final TextKey HOW_RESTORED = TextKey.of("jsc.mirror_server.how.restored", "restored");
    static final TextKey HOW_PUBLISHED = TextKey.of("jsc.mirror_server.how.published", "published");

    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "mirror_server");
    private static final long ASK_EVERY_MS = 1000;
    private static final int UPLOAD_W = 320;
    private static final int UPLOAD_H = 200;
    private static final int SYNC_W = 280;
    private static final int SYNC_H = 74;
    private static final int RESTORE_W = 320;
    private static final int RESTORE_H = 170;
    private static final int NEW_REPO_W = 400;
    private static final int NEW_REPO_H = 220;
    private static final int LABEL_W = 84;
    private static final int POPUP_ROW = 16;
    private static final int POPUP_BUTTON_W = 64;
    private static final int MINUTES_AN_HOUR = 60;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/mirror_server",
            new Colours(0xFF26A0DA, 0xFF2E9E44, 0xFFE6E6E6, 0xFFBCBCBC, 0xFFCCE8FF, 0xFFF0F0F0, 0xFFFFFFFF,
                    0xFF0066CC, 0xFFD9D9D9, 0xFF202020));
    /* The windows open now, which the machine's answers come back to. */
    private static final List<MirrorServerApp> OPEN = new ArrayList<>();

    public MirrorServerApp(final IHostAddress host) {
        this.host = host;
        search.setPlaceholder(GameText.resolve(SEARCH));
        search.setOnEdit(() -> missingScroll = 0);
        root.add(search);
        this.section = root.add(new Button(this::sectionText, this::nextSection));
        this.syncMissing = root.add(new Button(this::syncMissingText, () -> act(MirrorPayload.SYNC_MISSING, open, "")));
        this.buttons = new Button[] {
            root.add(new Button(() -> GameText.resolve(UPLOAD), this::openUpload)),
            root.add(new Button(() -> GameText.resolve(SYNC_FROM), this::openSyncFrom)),
            root.add(new Button(() -> GameText.resolve(NEW_REPO), this::openNewRepository)),
            root.add(new Button(() -> GameText.resolve(RESTORE), this::openRestore))};
        this.stop = root.add(new Button(() -> GameText.resolve(STOP), () -> act(MirrorPayload.CANCEL, "", "")));
        this.newRepository = new Popup(() -> GameText.resolve(NEW_REPO_TITLE), NEW_REPO_W, NEW_REPO_H)
                .setLayouter(this::layoutNewRepository);
        newRepository.add(repoName);
        newRepository.add(publishers);
        this.syncable = newRepository.add(new Button(() -> choice(SYNCABLE, othersMaySync),
                () -> othersMaySync = !othersMaySync));
        this.createGo = newRepository.add(new Button(() -> GameText.resolve(CREATE), this::createRepository)
                .setPrimary(true));
        this.createCancel = newRepository.add(new Button(() -> GameText.resolve(CANCEL), newRepository::close));
        this.restore = new Popup(() -> GameText.resolve(RESTORE_TITLE), RESTORE_W, RESTORE_H)
                .setLayouter(this::layoutRestore);
        this.restoreGo = restore.add(new Button(() -> GameText.resolve(RESTORE_GO),
                () -> act(MirrorPayload.RESTORE, "", "")).setPrimary(true));
        this.restoreCancel = restore.add(new Button(() -> GameText.resolve(CANCEL), restore::close));
        this.upload = new Popup(() -> GameText.resolve(UPLOAD_TITLE), UPLOAD_W, UPLOAD_H)
                .setLayouter(this::layoutUpload);
        this.into = upload.add(new Button(this::intoText, this::nextInto));
        this.fromDrive = upload.add(new Button(() -> choice(THE_MEDIUM, drive), () -> drive = true));
        this.fromComputer = upload.add(new Button(() -> choice(A_COMPUTER, !drive), this::chooseComputer));
        this.uploadGo = upload.add(new Button(() -> GameText.resolve(UPLOAD_GO), this::startUpload)
                .setPrimary(true));
        this.uploadCancel = upload.add(new Button(() -> GameText.resolve(CANCEL), upload::close));
        this.syncFrom = new Popup(() -> GameText.resolve(SYNC_TITLE), SYNC_W, SYNC_H).setLayouter(this::layoutSync);
        address.setPlaceholder(GameText.resolve(SYNC_HINT));
        syncFrom.add(address);
        this.syncGo = syncFrom.add(new Button(() -> GameText.resolve(SYNC_GO), this::startSync).setPrimary(true));
        this.syncCancel = syncFrom.add(new Button(() -> GameText.resolve(CANCEL), syncFrom::close));
        this.syncNow = syncFrom.add(new Button(() -> GameText.resolve(SYNC_NOW), this::startSyncNow));
        OPEN.add(this);
        ask();
    }

    /** The mirror came: the window shows it. */
    public static void acceptView(final MirrorPayload.View payload) {
        for (final MirrorServerApp app : OPEN) {
            if (app.host.equals(payload.hostPos())) {
                app.view = payload;
            }
        }
    }

    /** What the open repository lacks came. */
    public static void acceptMissing(final MirrorPayload.Missing payload) {
        for (final MirrorServerApp app : OPEN) {
            if (app.host.equals(payload.hostPos()) && app.open.equals(payload.repository())) {
                app.missing = payload;
            }
        }
    }

    /** What can be uploaded into the chosen repository came. */
    public static void acceptOffers(final MirrorPayload.Offers payload) {
        for (final MirrorServerApp app : OPEN) {
            if (app.host.equals(payload.hostPos())) {
                app.offers = payload;
            }
        }
    }

    /** The mirror as the window last heard it, for the client tests. */
    @Nullable
    public MirrorPayload.View view() {
        return view;
    }

    /** The middle of the {@code n}th button at the foot (upload, sync, new repository, restore), for the tests. */
    public int[] footPoint(final int n) {
        return buttons[n].center();
    }

    /** The middle of the open dialog's Cancel, or null with none open, for the client tests. */
    @Nullable
    public int[] cancelPoint() {
        final Button[] cancels = {uploadCancel, syncCancel, restoreCancel, createCancel};
        for (int i = 0; i < cancels.length; i++) {
            if (popups().get(i).isOpen()) {
                return cancels[i].center();
            }
        }
        return null;
    }

    /** The middle of the dialog's Upload, or null until it says there is something new to upload. */
    @Nullable
    public int[] uploadGoPoint() {
        return upload.isOpen() && offers != null && chosen(offers).fresh() > 0 ? uploadGo.center() : null;
    }

    /** Opens the repository {@code id} under its row, for the client tests. */
    public void openRepository(final String id) {
        open = id;
        missing = null;
        // Its sections are its own: one picked in another repository would show whichever comes at the same place.
        sectionAt = 0;
        missingScroll = 0;
        search.set("");
        PacketDistributor.sendToServer(new MirrorPayload.Expand(host, id));
    }

    @Override
    public String title() {
        final ProgramSpec spec = OsRegistry.getProgram(PROGRAM);
        return spec == null ? PROGRAM.getPath() : spec.displayName();
    }

    /* The Mirror Server wears the Mirror's icon, the program it grew out of. */
    @Override
    public ResourceLocation iconId() {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mirror_server");
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(MirrorServerLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(MirrorServerLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** The repository open and where it is read, and the dialogs up over it. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("repository", () -> this.open, told -> {
            if (told.isEmpty()) {
                this.open = "";
            } else {
                this.openRepository(told);
            }
        })
                .number("section", () -> this.sectionAt, told -> this.sectionAt = Math.max(0, told))
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told))
                .number("missing", () -> this.missingScroll, told -> this.missingScroll = Math.max(0, told))
                .number("into", () -> this.intoAt,
                        told -> this.intoAt = Math.floorMod(told, MirrorRepositories.ALL.size()))
                .on("drive", () -> this.drive, told -> this.drive = told)
                .number("computer", () -> this.computerAt, told -> this.computerAt = Math.max(0, told))
                .on("others_sync", () -> this.othersMaySync, told -> this.othersMaySync = told)
                .dialog("new", this.newRepository)
                .dialog("restore", this.restore)
                .dialog("upload", this.upload)
                .dialog("sync", this.syncFrom)
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.tall = height;
        if (FaceReach.due(host, askedAt, System.currentTimeMillis(), ASK_EVERY_MS)) {
            ask();
        }
        final Colours c = PALETTE.get();
        skin.panel(g, x, y, width, height);
        final MirrorPayload.View v = view;
        final boolean serving = v != null && v.serving();
        if (!serving) {
            Draw.text(g, font, GameText.resolve(NOT_SERVING), x + MirrorServerLayout.PAD,
                    y + MirrorServerLayout.HEADER_Y, skin.dim());
        } else {
            drawHeader(g, font, v, x, y);
            drawRepositories(g, font, v, c, x, y);
            drawFacts(g, font, v, x, y);
        }
        layoutButtons(serving, v);
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        root.render(g, ctx);
        for (final Popup popup : popups()) {
            if (popup.isOpen()) {
                popup.renderIn(g, ctx, x, y, width, height);
                if (popup == upload) {
                    drawUploadFacts(g, font, popup);
                } else if (popup == restore) {
                    drawRestoreFacts(g, font, popup);
                } else if (popup == newRepository) {
                    drawNewRepositoryFacts(g, font, popup);
                }
            }
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        for (final Popup popup : popups()) {
            if (popup.isOpen()) {
                popup.mouseClicked(mouseX, mouseY, button);
                return;
            }
        }
        if (root.mouseClicked(mouseX, mouseY, button) || view == null) {
            return;
        }
        // A click on a repository's row opens it under the row, or closes the one open.
        int rowY = top + MirrorServerLayout.ROWS_Y;
        final List<MirrorPayload.Repo> repos = shownRepos();
        for (final MirrorPayload.Repo repo : repos) {
            if (mouseY >= rowY - 1 && mouseY < rowY + MirrorServerLayout.ROW - 1 && mouseX >= left
                    && mouseX < left + MirrorServerLayout.WIDTH) {
                if (repo.id().equals(open)) {
                    open = "";
                    missing = null;
                } else {
                    openRepository(repo.id());
                }
                return;
            }
            rowY += MirrorServerLayout.ROW + (repo.id().equals(open) ? MirrorServerLayout.openH(tall) : 0);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (!open.isEmpty() && missing != null) {
            missingScroll = Math.max(0, missingScroll - (int) Math.signum(delta));
        } else {
            scroll = Math.max(0, scroll - (int) Math.signum(delta));
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return syncFrom.isOpen() || newRepository.isOpen() || IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        for (final Popup popup : popups()) {
            if (popup.isOpen()) {
                return popup.charTyped(c);
            }
        }
        return root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        for (final Popup popup : popups()) {
            if (popup.isOpen()) {
                return popup.keyPressed(key, scanCode, modifiers);
            }
        }
        return root.keyPressed(key, scanCode, modifiers);
    }

    private void drawHeader(final GuiGraphics g, final Font font, final MirrorPayload.View v, final int x,
                            final int y) {
        final int hx = x + MirrorServerLayout.PAD;
        Draw.text(g, font, v.address(), hx, y + MirrorServerLayout.HEADER_Y, skin.text());
        final int count = v.repositories().size();
        final String rest = GameText.resolve(count == 1 ? SERVING_ONE.with(v.hostname(), v.ipv4())
                : SERVING.with(count, v.hostname(), v.ipv4()));
        Draw.text(g, font, font.plainSubstrByWidth(rest, MirrorServerLayout.WIDTH - font.width(v.address())
                - 2 * MirrorServerLayout.PAD), hx + font.width(v.address()), y + MirrorServerLayout.HEADER_Y,
                skin.dim());
        Draw.text(g, font, GameText.resolve(REPOSITORIES), hx, y + MirrorServerLayout.SECTION_Y, skin.text());
        final int ruleX = hx + font.width(GameText.resolve(REPOSITORIES)) + 4;
        g.fill(ruleX, y + MirrorServerLayout.SECTION_Y + 4, x + MirrorServerLayout.WIDTH - MirrorServerLayout.PAD,
                y + MirrorServerLayout.SECTION_Y + 5, PALETTE.get().rule());
    }

    private void drawRepositories(final GuiGraphics g, final Font font, final MirrorPayload.View v, final Colours c,
                                  final int x, final int y) {
        final int tableY = y + MirrorServerLayout.TABLE_Y;
        g.fill(x + MirrorServerLayout.PAD, tableY, x + MirrorServerLayout.WIDTH - MirrorServerLayout.PAD,
                tableY + MirrorServerLayout.HEAD_H, c.head());
        final TextKey[] heads = {REPOSITORY, KIND, COMPLETE, FROM};
        final int[] at = {MirrorServerLayout.NAME_X, MirrorServerLayout.KIND_X, MirrorServerLayout.BAR_X,
            MirrorServerLayout.FROM_X};
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), x + at[i], tableY + 2, skin.dim());
        }
        if (v.repositories().isEmpty()) {
            Draw.text(g, font, GameText.resolve(EMPTY), x + MirrorServerLayout.NAME_X,
                    y + MirrorServerLayout.ROWS_Y, skin.dim());
            return;
        }
        int rowY = y + MirrorServerLayout.ROWS_Y;
        for (final MirrorPayload.Repo repo : shownRepos()) {
            final boolean isOpen = repo.id().equals(open);
            if (isOpen) {
                g.fill(x + MirrorServerLayout.PAD, rowY - 2, x + MirrorServerLayout.WIDTH - MirrorServerLayout.PAD,
                        rowY + MirrorServerLayout.ROW - 2, c.selected());
            }
            drawTriangle(g, x + MirrorServerLayout.TRIANGLE_X, rowY + 1, isOpen, isOpen ? skin.text() : skin.dim());
            Draw.text(g, font, font.plainSubstrByWidth(repo.name(), MirrorServerLayout.KIND_X
                    - MirrorServerLayout.NAME_X - 4), x + MirrorServerLayout.NAME_X, rowY, skin.text());
            Draw.text(g, font, GameText.resolve(kindWord(MirrorRepository.Kind.byId(repo.kind()))),
                    x + MirrorServerLayout.KIND_X, rowY, skin.dim());
            final double fraction = repo.total() <= 0 ? 0 : (double) repo.held() / repo.total();
            drawBar(g, x + MirrorServerLayout.BAR_X, rowY + 1, fraction, c);
            Draw.text(g, font, GameText.resolve(PERCENT.with(percent(repo.held(), repo.total()))),
                    x + MirrorServerLayout.PERCENT_X, rowY, skin.text());
            Draw.text(g, font, font.plainSubstrByWidth(fromText(repo), MirrorServerLayout.WIDTH
                    - MirrorServerLayout.FROM_X - MirrorServerLayout.PAD), x + MirrorServerLayout.FROM_X, rowY,
                    skin.dim());
            rowY += MirrorServerLayout.ROW;
            if (isOpen) {
                drawOpen(g, font, repo, c, x, rowY);
                rowY += MirrorServerLayout.openH(tall);
            }
        }
    }

    /* The block under the open repository's row: what it lacks, the search and the section, Sync the N, the list. */
    private void drawOpen(final GuiGraphics g, final Font font, final MirrorPayload.Repo repo, final Colours c,
                          final int x, final int y) {
        final int ox = x + MirrorServerLayout.OPEN_X;
        final MirrorPayload.Missing m = missing;
        if (m == null) {
            return;
        }
        if (m.missing() == 0) {
            Draw.text(g, font, GameText.resolve(NOTHING_MISSING), ox, y + 2, skin.text());
        } else {
            final String head = GameText.resolve(MISSING_OF.with(m.missing(), m.total()));
            Draw.text(g, font, head, ox, y + 2, skin.text());
            final String where = m.syncable() > 0 ? GameText.resolve(ALSO_ON.with(m.syncable(), m.syncFrom(),
                    m.missing() - m.syncable())) : GameText.resolve(ONLY_MEDIA);
            Draw.text(g, font, where, ox + font.width(head) + 6, y + 2, skin.dim());
        }
        final int listY = y + MirrorServerLayout.SUMMARY_H + MirrorServerLayout.CONTROLS_H;
        final int listW = MirrorServerLayout.OPEN_W;
        final int listH = MirrorServerLayout.listH(tall);
        g.fill(ox, listY, ox + listW, listY + listH, c.list());
        frame(g, ox, listY, listW, listH, c.frame());
        g.fill(ox + 1, listY + 1, ox + listW - 1, listY + MirrorServerLayout.LIST_HEAD, c.head());
        final TextKey[] heads = {PACKAGE, VERSION, SECTION, SIZE, WHERE};
        final int[] at = {4, MirrorServerLayout.VERSION_X, MirrorServerLayout.MISSING_SECTION_X,
            MirrorServerLayout.SIZE_X, MirrorServerLayout.WHERE_X};
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), ox + at[i], listY + 2, skin.dim());
        }
        final List<MirrorPayload.Row> rows = filtered(m);
        final int fit = MirrorServerLayout.listRows(tall);
        missingScroll = Math.min(missingScroll, Math.max(0, rows.size() - fit));
        final String system = repo.name().split(" ")[0];
        for (int i = 0; i < fit && missingScroll + i < rows.size(); i++) {
            final MirrorPayload.Row row = rows.get(missingScroll + i);
            final int ry = listY + MirrorServerLayout.LIST_HEAD + 2 + i * MirrorServerLayout.LIST_ROW;
            Draw.text(g, font, font.plainSubstrByWidth(row.name(), MirrorServerLayout.VERSION_X - 8), ox + 4, ry,
                    c.ink());
            Draw.text(g, font, row.version(), ox + MirrorServerLayout.VERSION_X, ry, skin.dim());
            Draw.text(g, font, row.section(), ox + MirrorServerLayout.MISSING_SECTION_X, ry, skin.dim());
            Draw.text(g, font, GameText.resolve(MB.with(row.sizeMb())), ox + MirrorServerLayout.SIZE_X, ry,
                    skin.dim());
            final String where = row.where().isEmpty() ? GameText.resolve(MEDIA_ONLY.with(system)) : row.where();
            Draw.text(g, font, font.plainSubstrByWidth(where, listW - MirrorServerLayout.WHERE_X - 4),
                    ox + MirrorServerLayout.WHERE_X, ry, row.where().isEmpty() ? skin.dim() : c.link());
        }
    }

    private void drawFacts(final GuiGraphics g, final Font font, final MirrorPayload.View v, final int x,
                           final int y) {
        final String repo = open.isEmpty() ? v.repositories().isEmpty() ? "" : v.repositories().getFirst().id()
                : open;
        final String[][] facts = {
            {GameText.resolve(ADDRESS), "http://" + v.address() + "/" + repo},
            {GameText.resolve(LAST_CHANGE), v.job().total() > 0 ? jobText(v.job()) : changeText(v.last())}};
        for (int i = 0; i < facts.length; i++) {
            final int fy = y + MirrorServerLayout.factsY(tall) + i * MirrorServerLayout.FACT;
            Draw.text(g, font, facts[i][0], x + MirrorServerLayout.PAD + 2, fy, skin.dim());
            Draw.text(g, font, font.plainSubstrByWidth(facts[i][1], MirrorServerLayout.WIDTH
                    - MirrorServerLayout.FACT_VALUE_X - MirrorServerLayout.PAD), x + MirrorServerLayout.FACT_VALUE_X,
                    fy, skin.text());
        }
    }

    /* What the upload window says of the chosen source: what is new, and how complete the repository is after. */
    private void drawUploadFacts(final GuiGraphics g, final Font font, final Popup popup) {
        final MirrorPayload.Offers o = offers;
        final int x = popup.x() + 10;
        int y = popup.contentTop() + 4 * POPUP_ROW + 8;
        if (o == null) {
            return;
        }
        final MirrorPayload.Counted chosen = chosen(o);
        if (chosen.label().isEmpty()) {
            Draw.text(g, font, GameText.resolve(drive ? NO_MEDIUM : NO_COMPUTER), x, y, skin.dim());
            return;
        }
        Draw.text(g, font, GameText.resolve(NEW.with(MirrorConsoleTexts.packages(chosen.fresh()),
                chosen.freshMb())), x, y, PALETTE.get().complete());
        y += POPUP_ROW - 4;
        final int after = o.held() + chosen.fresh();
        Draw.text(g, font, GameText.resolve(AFTER.with(percent(after, o.total()), Math.max(0, o.total() - after))),
                x, y, skin.text());
        y += POPUP_ROW - 2;
        final MirrorPayload.View v = view;
        if (v != null && v.job().total() > 0) {
            drawBar(g, x, y, (double) v.job().done() / v.job().total(), PALETTE.get());
            Draw.text(g, font, jobText(v.job()), x, y + 9, skin.text());
            y += POPUP_ROW + 4;
        }
        final List<FormattedCharSequence> note = font.split(GameText.component(UPLOAD_NOTE), popup.width() - 20);
        for (int line = 0; line < note.size(); line++) {
            Draw.text(g, font, note.get(line), x, y + line * 10, skin.dim());
        }
    }

    /* What the restore window says: the tape, what it holds, the repository now and after, and the tape reading. */
    private void drawRestoreFacts(final GuiGraphics g, final Font font, final Popup popup) {
        final MirrorPayload.View v = view;
        final int x = popup.x() + 10;
        int y = popup.contentTop() + 4;
        if (v == null || v.tape().label().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_TAPE), x, y, skin.dim());
            return;
        }
        final MirrorPayload.Tape tape = v.tape();
        Draw.text(g, font, GameText.resolve(TAPE_IN.with(tape.label(), tape.slot())), x, y, skin.text());
        y += POPUP_ROW - 4;
        final boolean everything = MirrorRepositories.EVERYTHING.equals(tape.repository());
        final String name = everything ? GameText.resolve(MirrorConsoleTexts.EVERYTHING) : tape.name();
        Draw.text(g, font, GameText.resolve(TAPE_HOLDS.with(name, tape.packages())), x, y, skin.dim());
        y += POPUP_ROW;
        int held = 0;
        for (final MirrorPayload.Repo repo : v.repositories()) {
            if (repo.id().equals(tape.repository())
                    || everything && MirrorRepositories.ALL.stream().anyMatch(one -> one.id().equals(repo.id()))) {
                held += repo.held();
            }
        }
        Draw.text(g, font, GameText.resolve(TAPE_INTO.with(name, percent(held, tape.packages()))), x, y,
                skin.text());
        y += POPUP_ROW - 4;
        Draw.text(g, font, GameText.resolve(TAPE_AFTER), x, y, PALETTE.get().complete());
        y += POPUP_ROW - 4;
        Draw.text(g, font, GameText.resolve(TAPE_KEPT.with(held)), x, y, skin.dim());
        y += POPUP_ROW;
        if (v.job().total() > 0) {
            drawBar(g, x, y, (double) v.job().done() / v.job().total(), PALETTE.get());
            Draw.text(g, font, jobText(v.job()), x, y + 9, skin.text());
            y += POPUP_ROW + 4;
        }
        final List<FormattedCharSequence> note = font.split(GameText.component(TAPE_NOTE), popup.width() - 20);
        for (int line = 0; line < note.size(); line++) {
            Draw.text(g, font, note.get(line), x, y + line * 10, skin.dim());
        }
    }

    private List<Popup> popups() {
        return List.of(upload, syncFrom, restore, newRepository);
    }

    private void openNewRepository() {
        final String player = Minecraft.getInstance().player == null ? ""
                : Minecraft.getInstance().player.getGameProfile().getName().toLowerCase(Locale.ROOT);
        repoName.set(player);
        publishers.set(player);
        othersMaySync = true;
        newRepository.open();
    }

    private void createRepository() {
        if (repoName.edit().isBlank()) {
            return;
        }
        act(MirrorPayload.NEW_REPO, repoName.edit().strip(), publishers.edit().strip() + "\n"
                + (othersMaySync ? "yes" : "no"));
        newRepository.close();
    }

    private void layoutNewRepository(final Popup p) {
        final int x = p.x() + 10 + LABEL_W;
        final int w = p.width() - 20 - LABEL_W;
        final int y = p.contentTop() + 2;
        repoName.setBounds(x, y, w, MirrorServerLayout.FIELD_H + 1);
        publishers.setBounds(x, y + 3 * POPUP_ROW, w, MirrorServerLayout.FIELD_H + 1);
        syncable.setBounds(p.x() + 10, y + 4 * POPUP_ROW, p.width() - 20, MirrorServerLayout.FIELD_H + 1);
        placeFoot(p, createGo, createCancel);
        createGo.setEnabled(!repoName.edit().isBlank());
    }

    /* The new repository's fixed rows, its address, and how each system adds it as a source. */
    private void drawNewRepositoryFacts(final GuiGraphics g, final Font font, final Popup p) {
        final int x = p.x() + 10;
        final int y = p.contentTop() + 4;
        final String name = MirrorRepositories.player(repoName.edit().isBlank() ? "name" : repoName.edit()).id();
        final String address = (view == null ? "" : view.address()) + "/" + name;
        Draw.text(g, font, GameText.resolve(REPO_NAME), x, y, skin.text());
        Draw.text(g, font, GameText.resolve(REPO_HOLDS), x, y + POPUP_ROW, skin.text());
        Draw.text(g, font, GameText.resolve(REPO_HOLDS_VALUE), x + LABEL_W, y + POPUP_ROW, skin.dim());
        Draw.text(g, font, GameText.resolve(REPO_ADDRESS), x, y + 2 * POPUP_ROW, skin.text());
        Draw.text(g, font, font.plainSubstrByWidth("http://" + address, p.width() - 20 - LABEL_W), x + LABEL_W,
                y + 2 * POPUP_ROW, skin.dim());
        Draw.text(g, font, GameText.resolve(REPO_WHO), x, y + 3 * POPUP_ROW, skin.text());
        int ly = y + 5 * POPUP_ROW + 2;
        Draw.text(g, font, GameText.resolve(ADDING), x, ly, skin.text());
        ly += POPUP_ROW - 4;
        final SourcesLists.Source source = new SourcesLists.Source(view == null ? "" : view.address(), name);
        final String[][] lines = {
            {GameText.resolve(FOR_DEBIAN), SourcesLists.lineOf(PackageManagerKind.APT, Platform.LINUX, "", source)},
            {GameText.resolve(FOR_ARCH), SourcesLists.lineOf(PackageManagerKind.PACMAN, Platform.LINUX, "", source)},
            {GameText.resolve(FOR_FREEBSD), SourcesLists.lineOf(PackageManagerKind.PKG, Platform.FREEBSD,
                    repoName.edit(), source)},
            {GameText.resolve(FOR_FRAMES), GameText.resolve(PCKMGR_ADD.with(repoName.edit(), address))}};
        for (final String[] line : lines) {
            Draw.text(g, font, line[0], x + 4, ly, skin.dim());
            g.fill(x + LABEL_W - 4, ly - 2, x + p.width() - 20, ly + 9, PALETTE.get().head());
            Draw.text(g, font, font.plainSubstrByWidth(line[1], p.width() - 26 - LABEL_W), x + LABEL_W, ly,
                    PALETTE.get().ink());
            ly += POPUP_ROW - 4;
        }
        final List<FormattedCharSequence> note = font.split(GameText.component(NEW_REPO_NOTE), p.width() - 20);
        for (int line = 0; line < note.size() && line < 2; line++) {
            Draw.text(g, font, note.get(line), x, ly + 2 + line * 10, skin.dim());
        }
    }

    private void startSyncNow() {
        act(MirrorPayload.SYNC_NOW, "", "");
        syncFrom.close();
    }

    private void openRestore() {
        restore.open();
    }

    private void layoutRestore(final Popup p) {
        placeFoot(p, restoreGo, restoreCancel);
        restoreGo.setEnabled(view != null && !view.tape().label().isEmpty());
    }

    private void layoutButtons(final boolean serving, @Nullable final MirrorPayload.View v) {
        // A job its disk stopped holds nothing up: starting another one sets it aside.
        final boolean busy = v != null && v.job().total() > 0 && !v.job().stopped();
        for (int n = 0; n < buttons.length; n++) {
            buttons[n].setVisible(serving);
            buttons[n].setBounds(left + MirrorServerLayout.buttonX(n), top + MirrorServerLayout.buttonY(tall),
                    MirrorServerLayout.BUTTON_W, MirrorServerLayout.BUTTON_H);
        }
        buttons[3].setEnabled(v != null && !v.tape().label().isEmpty());
        stop.setVisible(serving && busy);
        stop.setBounds(left + MirrorServerLayout.STOP_X, top + MirrorServerLayout.stopY(tall),
                MirrorServerLayout.STOP_W, MirrorServerLayout.STOP_H);
        final boolean shown = serving && !open.isEmpty() && missing != null && rowOf(open) >= 0;
        search.setVisible(shown);
        section.setVisible(shown);
        syncMissing.setVisible(shown);
        if (!shown) {
            return;
        }
        final int controlsY = openRowY() + MirrorServerLayout.ROW + MirrorServerLayout.SUMMARY_H;
        final int ox = left + MirrorServerLayout.OPEN_X;
        search.setBounds(ox, controlsY, MirrorServerLayout.SEARCH_W, MirrorServerLayout.FIELD_H);
        section.setBounds(ox + MirrorServerLayout.SEARCH_W + 6, controlsY, MirrorServerLayout.SECTION_W,
                MirrorServerLayout.FIELD_H);
        syncMissing.setBounds(ox + MirrorServerLayout.OPEN_W - MirrorServerLayout.SYNC_W, controlsY,
                MirrorServerLayout.SYNC_W, MirrorServerLayout.FIELD_H);
        syncMissing.setEnabled(missing.syncable() > 0 && !busy);
    }

    private void layoutUpload(final Popup p) {
        final int x = p.x() + 10;
        final int w = p.width() - 20;
        int y = p.contentTop() + 2;
        into.setBounds(x, y, w, MirrorServerLayout.FIELD_H + 1);
        y += POPUP_ROW + 2;
        fromDrive.setBounds(x, y, w, MirrorServerLayout.FIELD_H + 1);
        y += POPUP_ROW;
        fromComputer.setBounds(x, y, w, MirrorServerLayout.FIELD_H + 1);
        final MirrorPayload.Offers o = offers;
        uploadGo.setEnabled(o != null && chosen(o).fresh() > 0);
        placeFoot(p, uploadGo, uploadCancel);
    }

    private void layoutSync(final Popup p) {
        address.setBounds(p.x() + 10, p.contentTop() + 4, p.width() - 20, MirrorServerLayout.FIELD_H + 1);
        placeFoot(p, syncGo, syncCancel);
        syncNow.setBounds(p.x() + 10, p.y() + p.height() - MirrorServerLayout.BUTTON_H - 6, POPUP_BUTTON_W,
                MirrorServerLayout.BUTTON_H);
        syncNow.setEnabled(view != null && !view.upstream().isEmpty());
    }

    /* A popup's two buttons at its foot, from the right: the one that does it, then Cancel. */
    private static void placeFoot(final Popup p, final Button go, final Button cancel) {
        final int by = p.y() + p.height() - MirrorServerLayout.BUTTON_H - 6;
        cancel.setBounds(p.x() + p.width() - 10 - POPUP_BUTTON_W, by, POPUP_BUTTON_W, MirrorServerLayout.BUTTON_H);
        go.setBounds(p.x() + p.width() - 16 - 2 * POPUP_BUTTON_W, by, POPUP_BUTTON_W, MirrorServerLayout.BUTTON_H);
    }

    private void ask() {
        askedAt = System.currentTimeMillis();
        PacketDistributor.sendToServer(new MirrorPayload.Ask(host));
        if (!open.isEmpty()) {
            PacketDistributor.sendToServer(new MirrorPayload.Expand(host, open));
        }
        if (upload.isOpen()) {
            PacketDistributor.sendToServer(new MirrorPayload.OffersAsk(host, intoId()));
        }
    }

    private void act(final int action, final String repository, final String argument) {
        PacketDistributor.sendToServer(new MirrorPayload.Act(host, action, repository, argument));
    }

    private void openUpload() {
        intoAt = Math.max(0, indexOf(open.isEmpty() ? MirrorRepositories.DEBIAN.id() : open));
        offers = null;
        upload.open();
        PacketDistributor.sendToServer(new MirrorPayload.OffersAsk(host, intoId()));
    }

    private void openSyncFrom() {
        address.set(view == null ? "" : view.upstream());
        syncFrom.open();
    }

    private void startUpload() {
        final MirrorPayload.Offers o = offers;
        if (o == null) {
            return;
        }
        if (drive) {
            act(MirrorPayload.UPLOAD_MEDIUM, intoId(), "");
        } else {
            act(MirrorPayload.UPLOAD_COMPUTER, intoId(), chosen(o).label());
        }
    }

    private void startSync() {
        if (!address.edit().isBlank()) {
            act(MirrorPayload.SYNC_FROM, "", address.edit().strip());
            syncFrom.close();
        }
    }

    private void nextInto() {
        intoAt = (intoAt + 1) % MirrorRepositories.ALL.size();
        offers = null;
        PacketDistributor.sendToServer(new MirrorPayload.OffersAsk(host, intoId()));
    }

    private void chooseComputer() {
        if (!drive && offers != null && !offers.computers().isEmpty()) {
            computerAt = (computerAt + 1) % offers.computers().size();
        }
        drive = false;
    }

    private void nextSection() {
        sectionAt = (sectionAt + 1) % (sections().size() + 1);
        missingScroll = 0;
    }

    private MirrorPayload.Counted chosen(final MirrorPayload.Offers o) {
        if (drive) {
            return o.drive();
        }
        return o.computers().isEmpty() ? MirrorPayload.Counted.NONE
                : o.computers().get(Math.floorMod(computerAt, o.computers().size()));
    }

    private String intoId() {
        return MirrorRepositories.ALL.get(intoAt).id();
    }

    private String intoText() {
        return GameText.resolve(INTO.with(MirrorRepositories.ALL.get(intoAt).name()));
    }

    private String sectionText() {
        final List<String> all = sections();
        return sectionAt == 0 || sectionAt > all.size() ? GameText.resolve(ALL_SECTIONS) : all.get(sectionAt - 1);
    }

    private String syncMissingText() {
        return GameText.resolve(SYNC_THE.with(missing == null ? 0 : missing.syncable()));
    }

    private List<String> sections() {
        final Set<String> out = new LinkedHashSet<>();
        if (missing != null) {
            for (final MirrorPayload.Row row : missing.rows()) {
                out.add(row.section());
            }
        }
        return new ArrayList<>(out);
    }

    /* The missing packages the search and the section let through. */
    private List<MirrorPayload.Row> filtered(final MirrorPayload.Missing m) {
        final String wanted = search.edit().strip().toLowerCase(Locale.ROOT);
        final List<String> all = sections();
        final String only = sectionAt == 0 || sectionAt > all.size() ? "" : all.get(sectionAt - 1);
        final List<MirrorPayload.Row> out = new ArrayList<>();
        for (final MirrorPayload.Row row : m.rows()) {
            if ((wanted.isEmpty() || row.name().contains(wanted)) && (only.isEmpty() || row.section().equals(only))) {
                out.add(row);
            }
        }
        return out;
    }

    /* The repositories shown from the scroll on, as many as fit, the open one always among them. */
    private List<MirrorPayload.Repo> shownRepos() {
        final MirrorPayload.View v = view;
        if (v == null) {
            return List.of();
        }
        final int fit = MirrorServerLayout.rowsThatFit(tall, !open.isEmpty());
        for (int i = 0; i < v.repositories().size(); i++) {
            if (v.repositories().get(i).id().equals(open)) {
                scroll = Math.max(i - fit + 1, Math.min(scroll, i));
            }
        }
        scroll = Math.min(scroll, Math.max(0, v.repositories().size() - fit));
        return v.repositories().subList(scroll, Math.min(v.repositories().size(), scroll + fit));
    }

    private int rowOf(final String id) {
        final List<MirrorPayload.Repo> shown = shownRepos();
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private int openRowY() {
        return top + MirrorServerLayout.ROWS_Y + Math.max(0, rowOf(open)) * MirrorServerLayout.ROW;
    }

    private String fromText(final MirrorPayload.Repo repo) {
        if (MirrorRepository.Kind.byId(repo.kind()) == MirrorRepository.Kind.PLAYER) {
            return GameText.resolve(OWN_PROGRAMS);
        }
        return repo.from();
    }

    /* What a job says: how far it is, or that a write its disk refused stopped it. */
    private static String jobText(final MirrorPayload.Job job) {
        return GameText.resolve(job.stopped() ? STOPPED.with(job.repository(), job.done(), job.total())
                : FILLING.with(job.repository(), job.done(), job.total(), job.current()));
    }

    private String changeText(final MirrorPayload.Change change) {
        final MirrorChange.How how = MirrorChange.How.byId(change.how());
        if (how == MirrorChange.How.NONE) {
            return GameText.resolve(NO_CHANGE);
        }
        final String time = String.format(Locale.ROOT, "%02d:%02d", change.minutes() / MINUTES_AN_HOUR,
                change.minutes() % MINUTES_AN_HOUR);
        return GameText.resolve(CHANGE.with(change.day(), time, MirrorConsoleTexts.packages(change.count()),
                howWord(how).text(), change.from()));
    }

    /* What a repository of {@code kind} holds, as its KIND column says it. */
    private static TextKey kindWord(final MirrorRepository.Kind kind) {
        return switch (kind) {
            case PACKAGES -> KIND_PACKAGES;
            case UPDATES -> KIND_UPDATES;
            case STORE -> KIND_STORE;
            case BOOT_IMAGES -> KIND_BOOT;
            case PLAYER -> KIND_PLAYER;
        };
    }

    /* How packages came into a mirror, as its last change says it. */
    private static TextKey howWord(final MirrorChange.How how) {
        return switch (how) {
            case NONE -> NO_CHANGE;
            case UPLOADED -> HOW_UPLOADED;
            case SYNCED -> HOW_SYNCED;
            case RESTORED -> HOW_RESTORED;
            case PUBLISHED -> HOW_PUBLISHED;
        };
    }

    private void drawBar(final GuiGraphics g, final int x, final int y, final double fraction, final Colours c) {
        g.fill(x, y, x + MirrorServerLayout.BAR_W, y + MirrorServerLayout.BAR_H, c.track());
        frame(g, x, y, MirrorServerLayout.BAR_W, MirrorServerLayout.BAR_H, c.frame());
        final int filled = (int) Math.round((MirrorServerLayout.BAR_W - 2) * Math.clamp(fraction, 0.0, 1.0));
        if (filled > 0) {
            g.fill(x + 1, y + 1, x + 1 + filled, y + MirrorServerLayout.BAR_H - 1,
                    fraction >= 1.0 ? c.complete() : c.bar());
        }
    }

    private static void frame(final GuiGraphics g, final int x, final int y, final int w, final int h,
                              final int colour) {
        g.fill(x, y, x + w, y + 1, colour);
        g.fill(x, y + h - 1, x + w, y + h, colour);
        g.fill(x, y, x + 1, y + h, colour);
        g.fill(x + w - 1, y, x + w, y + h, colour);
    }

    private static void drawTriangle(final GuiGraphics g, final int x, final int y, final boolean open,
                                     final int colour) {
        for (int i = 0; i < 4; i++) {
            if (open) {
                g.fill(x + i, y + i + 1, x + 7 - i, y + i + 2, colour);
            } else {
                g.fill(x + 1 + i, y + i, x + 2 + i, y + 7 - i, colour);
            }
        }
    }

    private static int percent(final int held, final int total) {
        return total <= 0 ? 0 : (int) Math.round(100.0 * held / total);
    }

    private static int indexOf(final String id) {
        for (int i = 0; i < MirrorRepositories.ALL.size(); i++) {
            if (MirrorRepositories.ALL.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private static String choice(final TextKey label, final boolean on) {
        return GameText.resolve((on ? CHOSEN : NOT_CHOSEN).with(GameText.resolve(label)));
    }

    /**
     * The program's colours: the bar of a repository filling and of one complete, the bar's track and frame, the open
     * row, the table's header, the missing list's ground, the address a missing package is at, and the section rule.
     */
    private record Colours(int bar, int complete, int track, int frame, int selected, int head, int list, int link,
                           int rule, int ink) {
    }
}
